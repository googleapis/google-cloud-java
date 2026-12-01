/*
 * Copyright 2026 Google LLC
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.google.cloud.bigquery.jdbc;

import com.google.api.MonitoredResource;
import com.google.api.core.ApiFuture;
import com.google.api.core.ApiFutureCallback;
import com.google.api.core.ApiFutures;
import com.google.api.gax.batching.FlowController;
import com.google.api.gax.core.FixedCredentialsProvider;
import com.google.api.gax.rpc.HeaderProvider;
import com.google.auth.Credentials;
import com.google.auth.oauth2.ServiceAccountCredentials;
import com.google.cloud.ServiceOptions;
import com.google.cloud.bigquery.exception.BigQueryJdbcException;
import com.google.cloud.logging.MonitoredResourceUtil;
import com.google.cloud.logging.v2.LoggingClient;
import com.google.cloud.logging.v2.LoggingSettings;
import com.google.common.annotations.VisibleForTesting;
import com.google.common.util.concurrent.MoreExecutors;
import com.google.logging.type.LogSeverity;
import com.google.logging.v2.LogEntry;
import com.google.logging.v2.LogName;
import com.google.logging.v2.WriteLogEntriesRequest;
import com.google.logging.v2.WriteLogEntriesResponse;
import com.google.protobuf.Timestamp;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * Package-private direct Google Cloud Logging writer backed by the GAPIC {@link LoggingClient}.
 *
 * <p>Uses non-blocking flow control so a slow Cloud Logging endpoint drops overflow entries rather
 * than stalling JDBC threads, and enforces a bounded flush on close.
 */
class GcpLogWriter implements AutoCloseable {

  static final String LOGGING_WRITE_SCOPE = "https://www.googleapis.com/auth/logging.write";
  private static final long DEFAULT_FLUSH_TIMEOUT_MILLIS = 6_000L;
  private static final BigQueryJdbcCustomLogger LOG =
      new BigQueryJdbcCustomLogger(GcpLogWriter.class.getName());
  private static final Object MONITORED_RESOURCE_LOCK = new Object();
  // MonitoredResourceUtil.getResource(projectId, null) caches in an unsynchronized HashMap and
  // misses on null resource type, re-probing metadata servers for every new connection/project.
  // Detect the host environment once lazily per JVM and stamp project_id per project.
  private static volatile MonitoredResource detectedEnvironmentResource;
  private static final ThreadLocal<Boolean> IN_WRITE = new ThreadLocal<>();

  private final LoggingClient loggingClient;
  private final String projectId;
  private final MonitoredResource resource;
  private final long flushTimeoutMillis;
  private final ConcurrentHashMap<Object, ApiFuture<WriteLogEntriesResponse>> pendingWrites =
      new ConcurrentHashMap<>();
  private final AtomicBoolean closed = new AtomicBoolean(false);
  private final AtomicBoolean failureLogged = new AtomicBoolean(false);
  private final AtomicInteger failedWrites = new AtomicInteger(0);

  GcpLogWriter(
      LoggingClient loggingClient,
      String projectId,
      MonitoredResource resource,
      long flushTimeoutMillis) {
    this.loggingClient = loggingClient;
    this.projectId = projectId;
    this.resource = resource;
    this.flushTimeoutMillis = flushTimeoutMillis;
  }

  static GcpLogWriter create(
      HeaderProvider headerProvider, TelemetryTransportConfig transportConfig)
      throws BigQueryJdbcException {
    return create(
        headerProvider,
        transportConfig,
        GcpLogWriter::detectMonitoredResource,
        DEFAULT_FLUSH_TIMEOUT_MILLIS);
  }

  @VisibleForTesting
  static GcpLogWriter create(
      HeaderProvider headerProvider,
      TelemetryTransportConfig transportConfig,
      Function<String, MonitoredResource> monitoredResourceProvider,
      long flushTimeoutMillis)
      throws BigQueryJdbcException {
    try {
      String targetUniverseDomain = transportConfig.targetUniverseDomain();
      Credentials credentials = transportConfig.resolveCredentials(LOGGING_WRITE_SCOPE);

      String resolvedProjectId = resolveLoggingProjectId(transportConfig.projectId, credentials);
      MonitoredResource monitoredResource = monitoredResourceProvider.apply(resolvedProjectId);

      LoggingSettings.Builder settingsBuilder =
          LoggingSettings.newBuilder().setUniverseDomain(targetUniverseDomain);
      if (credentials != null) {
        settingsBuilder.setCredentialsProvider(FixedCredentialsProvider.create(credentials));
      }
      if (headerProvider != null) {
        settingsBuilder.setHeaderProvider(headerProvider);
      }
      if (transportConfig.transportChannelProvider != null) {
        settingsBuilder.setTransportChannelProvider(transportConfig.transportChannelProvider);
      }

      LoggingClient loggingClient = LoggingClient.create(settingsBuilder.build());
      return new GcpLogWriter(
          loggingClient, resolvedProjectId, monitoredResource, flushTimeoutMillis);
    } catch (BigQueryJdbcException e) {
      throw e;
    } catch (Exception e) {
      throw new BigQueryJdbcException("Failed to initialize Logging client", e);
    }
  }

  private static MonitoredResource detectMonitoredResource(String projectId) {
    return resolveMonitoredResource(
        projectId, () -> MonitoredResourceUtil.getResource(projectId, null).toPb());
  }

  @VisibleForTesting
  static MonitoredResource resolveMonitoredResource(
      String projectId, Supplier<MonitoredResource> environmentDetector) {
    MonitoredResource base = detectedEnvironmentResource;
    if (base == null) {
      synchronized (MONITORED_RESOURCE_LOCK) {
        base = detectedEnvironmentResource;
        if (base == null) {
          base = environmentDetector.get();
          detectedEnvironmentResource = base;
        }
      }
    }
    if (projectId.equals(base.getLabelsMap().get("project_id"))) {
      return base;
    }
    return base.toBuilder().putLabels("project_id", projectId).build();
  }

  @VisibleForTesting
  static void clearMonitoredResourceCacheForTest() {
    synchronized (MONITORED_RESOURCE_LOCK) {
      detectedEnvironmentResource = null;
    }
  }

  private static String resolveLoggingProjectId(String effectiveProjectId, Credentials credentials)
      throws BigQueryJdbcException {
    return resolveLoggingProjectId(
        effectiveProjectId, credentials, ServiceOptions::getDefaultProjectId);
  }

  @VisibleForTesting
  static String resolveLoggingProjectId(
      String effectiveProjectId, Credentials credentials, Supplier<String> defaultProjectIdSupplier)
      throws BigQueryJdbcException {
    if (effectiveProjectId != null) {
      return effectiveProjectId;
    }
    if (credentials instanceof ServiceAccountCredentials) {
      String saProjectId = ((ServiceAccountCredentials) credentials).getProjectId();
      if (saProjectId != null && !saProjectId.trim().isEmpty()) {
        return saProjectId.trim();
      }
    }
    String defaultProjectId = defaultProjectIdSupplier.get();
    if (defaultProjectId != null && !defaultProjectId.trim().isEmpty()) {
      return defaultProjectId.trim();
    }
    throw new BigQueryJdbcException("A GCP project ID is required for Cloud Logging export.");
  }

  @VisibleForTesting
  LoggingClient getLoggingClient() {
    return loggingClient;
  }

  void write(
      String logId,
      LogSeverity severity,
      Instant timestamp,
      String message,
      String traceId,
      String spanId,
      boolean traceSampled,
      String connectionId) {
    if (closed.get() || Boolean.TRUE.equals(IN_WRITE.get())) {
      return;
    }
    IN_WRITE.set(true);
    try {
      LogEntry.Builder entryBuilder =
          LogEntry.newBuilder()
              .setLogName(LogName.ofProjectLogName(projectId, logId).toString())
              .setResource(resource)
              .setSeverity(severity)
              .setTimestamp(
                  Timestamp.newBuilder()
                      .setSeconds(timestamp.getEpochSecond())
                      .setNanos(timestamp.getNano())
                      .build())
              .setTextPayload(message)
              .putLabels(BigQueryJdbcOpenTelemetry.CONNECTION_ID_BAGGAGE_KEY, connectionId);

      if (traceId != null) {
        entryBuilder.setTrace(String.format("projects/%s/traces/%s", projectId, traceId));
        entryBuilder.setTraceSampled(traceSampled);
      }
      if (spanId != null) {
        entryBuilder.setSpanId(spanId);
      }

      WriteLogEntriesRequest request =
          WriteLogEntriesRequest.newBuilder()
              .setPartialSuccess(true)
              .addEntries(entryBuilder.build())
              .build();

      final Object pendingKey = new Object();
      ApiFuture<WriteLogEntriesResponse> future =
          loggingClient.writeLogEntriesCallable().futureCall(request);
      pendingWrites.put(pendingKey, future);
      ApiFutures.addCallback(
          future,
          new ApiFutureCallback<WriteLogEntriesResponse>() {
            @Override
            public void onSuccess(WriteLogEntriesResponse result) {
              pendingWrites.remove(pendingKey);
            }

            @Override
            public void onFailure(Throwable t) {
              pendingWrites.remove(pendingKey);
              recordFailedWrite(t);
            }
          },
          MoreExecutors.directExecutor());
    } catch (FlowController.FlowControlRuntimeException e) {
      recordFailedWrite(e);
    } catch (RejectedExecutionException e) {
      if (!closed.get()) {
        recordFailedWrite(e);
      }
    } finally {
      IN_WRITE.remove();
    }
  }

  private void recordFailedWrite(Throwable t) {
    failedWrites.incrementAndGet();
    if (failureLogged.compareAndSet(false, true)) {
      LOG.warning(
          "Failed to export log entry to Cloud Logging (further failures will be summarized on"
              + " close): %s",
          t.getMessage());
    }
  }

  static void flushAll(Collection<GcpLogWriter> writers) {
    flushAll(writers, DEFAULT_FLUSH_TIMEOUT_MILLIS);
  }

  @VisibleForTesting
  static void flushAll(Collection<GcpLogWriter> writers, long timeoutMillis) {
    List<ApiFuture<WriteLogEntriesResponse>> allPending = new ArrayList<>();
    for (GcpLogWriter writer : writers) {
      allPending.addAll(writer.pendingWrites.values());
    }
    awaitWrites(allPending, timeoutMillis);
  }

  private static boolean awaitWrites(
      List<ApiFuture<WriteLogEntriesResponse>> writesToFlush, long timeoutMillis) {
    if (writesToFlush.isEmpty()) {
      return true;
    }
    try {
      ApiFutures.successfulAsList(writesToFlush).get(timeoutMillis, TimeUnit.MILLISECONDS);
      return true;
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      return false;
    } catch (ExecutionException | TimeoutException e) {
      return false;
    }
  }

  @Override
  public void close() {
    if (!closed.compareAndSet(false, true)) {
      return;
    }
    List<ApiFuture<WriteLogEntriesResponse>> writesToFlush =
        new ArrayList<>(pendingWrites.values());
    boolean flushed = awaitWrites(writesToFlush, flushTimeoutMillis);
    int remainingPending = pendingWrites.size();
    pendingWrites.clear();
    if (flushed) {
      loggingClient.close();
      logDroppedWritesSummary();
    } else {
      logDroppedWritesSummary();
      // Suppress post-close per-write warnings triggered by shutdownNow() cancelling in-flight
      // RPCs and report the aborted pending count directly.
      failureLogged.set(true);
      loggingClient.shutdownNow();
      if (remainingPending > 0) {
        LOG.warning(
            "Cloud Logging flush did not complete before close; aborting %d pending write(s).",
            remainingPending);
      }
    }
  }

  private void logDroppedWritesSummary() {
    int dropped = failedWrites.get();
    if (dropped > 1) {
      LOG.warning("Cloud Logging export dropped %d log write(s) before close.", dropped);
    }
  }
}

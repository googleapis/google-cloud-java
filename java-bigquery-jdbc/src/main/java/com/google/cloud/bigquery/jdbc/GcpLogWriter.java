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
import com.google.api.gax.batching.BatchingSettings;
import com.google.api.gax.batching.FlowController;
import com.google.api.gax.core.FixedCredentialsProvider;
import com.google.api.gax.rpc.HeaderProvider;
import com.google.auth.Credentials;
import com.google.auth.oauth2.ServiceAccountCredentials;
import com.google.cloud.ServiceOptions;
import com.google.cloud.bigquery.exception.BigQueryJdbcRuntimeException;
import com.google.cloud.bigquery.jdbc.BigQueryJdbcOpenTelemetry.TelemetryTransportConfig;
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
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * Package-private direct Google Cloud Logging writer backed by the GAPIC {@link LoggingClient}.
 *
 * <p>Coordinates concurrent JUL log writes with connection teardown and enforces a bounded flush on
 * close.
 */
class GcpLogWriter implements AutoCloseable {

  static final String LOGGING_WRITE_SCOPE = "https://www.googleapis.com/auth/logging.write";
  private static final long DEFAULT_FLUSH_TIMEOUT_MILLIS = 6_000L;
  private static final BigQueryJdbcCustomLogger LOG =
      new BigQueryJdbcCustomLogger(GcpLogWriter.class.getName());
  private static final Object MONITORED_RESOURCE_LOCK = new Object();
  private static final ConcurrentHashMap<String, MonitoredResource> MONITORED_RESOURCE_CACHE =
      new ConcurrentHashMap<>();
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
  private final ReentrantReadWriteLock lifecycleLock = new ReentrantReadWriteLock();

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
      String effectiveCredentials,
      String effectiveProjectId,
      Credentials fallbackCredentials,
      HeaderProvider headerProvider,
      TelemetryTransportConfig transportConfig) {
    return create(
        effectiveCredentials,
        effectiveProjectId,
        fallbackCredentials,
        headerProvider,
        transportConfig,
        GcpLogWriter::detectMonitoredResource,
        DEFAULT_FLUSH_TIMEOUT_MILLIS);
  }

  @VisibleForTesting
  static GcpLogWriter create(
      String effectiveCredentials,
      String effectiveProjectId,
      Credentials fallbackCredentials,
      HeaderProvider headerProvider,
      TelemetryTransportConfig transportConfig,
      Function<String, MonitoredResource> monitoredResourceProvider,
      long flushTimeoutMillis) {
    try {
      String validatedUniverse =
          BigQueryJdbcOpenTelemetry.validateNormalizedUniverseDomain(
              transportConfig.universeDomain);
      String targetUniverseDomain =
          BigQueryJdbcOpenTelemetry.resolveTargetUniverseDomain(validatedUniverse);
      Credentials credentials =
          BigQueryJdbcOpenTelemetry.resolveTelemetryCredentials(
              effectiveCredentials,
              fallbackCredentials,
              transportConfig,
              targetUniverseDomain,
              LOGGING_WRITE_SCOPE);

      String resolvedProjectId = resolveLoggingProjectId(effectiveProjectId, credentials);
      MonitoredResource monitoredResource = monitoredResourceProvider.apply(resolvedProjectId);

      LoggingSettings.Builder settingsBuilder = LoggingSettings.newBuilder();
      if (credentials != null) {
        settingsBuilder.setCredentialsProvider(FixedCredentialsProvider.create(credentials));
      }
      if (headerProvider != null) {
        settingsBuilder.setHeaderProvider(headerProvider);
      }
      if (validatedUniverse != null) {
        settingsBuilder.setUniverseDomain(validatedUniverse);
      }
      if (transportConfig.transportChannelProvider != null) {
        settingsBuilder.setTransportChannelProvider(transportConfig.transportChannelProvider);
      }

      BatchingSettings defaultBatchSettings =
          settingsBuilder.writeLogEntriesSettings().getBatchingSettings();
      settingsBuilder
          .writeLogEntriesSettings()
          .setBatchingSettings(
              defaultBatchSettings.toBuilder()
                  .setFlowControlSettings(
                      defaultBatchSettings.getFlowControlSettings().toBuilder()
                          .setLimitExceededBehavior(FlowController.LimitExceededBehavior.Block)
                          .build())
                  .build());

      LoggingClient loggingClient = LoggingClient.create(settingsBuilder.build());
      return new GcpLogWriter(
          loggingClient, resolvedProjectId, monitoredResource, flushTimeoutMillis);
    } catch (BigQueryJdbcRuntimeException e) {
      throw e;
    } catch (Exception e) {
      throw new BigQueryJdbcRuntimeException("Failed to initialize Logging client", e);
    }
  }

  private static MonitoredResource detectMonitoredResource(String projectId) {
    return getOrDetectMonitoredResource(
        projectId,
        id -> {
          synchronized (MONITORED_RESOURCE_LOCK) {
            return MonitoredResourceUtil.getResource(id, null).toPb();
          }
        });
  }

  @VisibleForTesting
  static MonitoredResource getOrDetectMonitoredResource(
      String projectId, Function<String, MonitoredResource> detector) {
    return MONITORED_RESOURCE_CACHE.computeIfAbsent(projectId, detector);
  }

  @VisibleForTesting
  static void clearMonitoredResourceCacheForTest() {
    MONITORED_RESOURCE_CACHE.clear();
  }

  private static String resolveLoggingProjectId(
      String effectiveProjectId, Credentials credentials) {
    return resolveLoggingProjectId(
        effectiveProjectId, credentials, ServiceOptions::getDefaultProjectId);
  }

  @VisibleForTesting
  static String resolveLoggingProjectId(
      String effectiveProjectId,
      Credentials credentials,
      Supplier<String> defaultProjectIdSupplier) {
    if (effectiveProjectId != null && !effectiveProjectId.trim().isEmpty()) {
      return effectiveProjectId.trim();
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
    throw new BigQueryJdbcRuntimeException(
        "A GCP project ID is required for Cloud Logging export.");
  }

  @VisibleForTesting
  LoggingClient getLoggingClient() {
    return loggingClient;
  }

  @VisibleForTesting
  MonitoredResource getResource() {
    return resource;
  }

  void write(
      String logId,
      LogSeverity severity,
      Instant timestamp,
      String message,
      String traceId,
      String spanId,
      String connectionId) {
    if (closed.get() || Boolean.TRUE.equals(IN_WRITE.get())) {
      return;
    }
    IN_WRITE.set(true);
    try {
      lifecycleLock.readLock().lock();
      try {
        if (closed.get()) {
          return;
        }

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
                failedWrites.incrementAndGet();
                if (failureLogged.compareAndSet(false, true)) {
                  LOG.warning(
                      "Failed to export log entry to Cloud Logging (further failures will be"
                          + " summarized on close): %s",
                      t.getMessage());
                }
              }
            },
            MoreExecutors.directExecutor());
      } catch (RejectedExecutionException | IllegalStateException e) {
        if (!closed.get()) {
          throw e;
        }
      } finally {
        lifecycleLock.readLock().unlock();
      }
    } finally {
      IN_WRITE.remove();
    }
  }

  void flush() {
    flushInternal();
  }

  private boolean flushInternal() {
    List<ApiFuture<WriteLogEntriesResponse>> writesToFlush =
        new ArrayList<>(pendingWrites.values());
    if (writesToFlush.isEmpty()) {
      return true;
    }
    try {
      ApiFutures.successfulAsList(writesToFlush).get(flushTimeoutMillis, TimeUnit.MILLISECONDS);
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
    boolean lockAcquired = false;
    try {
      lockAcquired = lifecycleLock.writeLock().tryLock(flushTimeoutMillis, TimeUnit.MILLISECONDS);
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
    }
    if (!lockAcquired) {
      pendingWrites.clear();
      loggingClient.shutdownNow();
      logDroppedWritesSummary();
      return;
    }
    try {
      boolean flushed = flushInternal();
      pendingWrites.clear();
      if (flushed) {
        loggingClient.close();
      } else {
        loggingClient.shutdownNow();
      }
    } finally {
      lifecycleLock.writeLock().unlock();
    }
    logDroppedWritesSummary();
  }

  private void logDroppedWritesSummary() {
    int dropped = failedWrites.get();
    if (dropped > 1) {
      LOG.warning("Cloud Logging export dropped %d log write(s) before close.", dropped);
    }
  }
}

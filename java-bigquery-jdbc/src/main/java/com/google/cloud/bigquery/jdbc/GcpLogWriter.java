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
import com.google.api.gax.core.FixedExecutorProvider;
import com.google.api.gax.rpc.HeaderProvider;
import com.google.auth.CredentialTypeForMetrics;
import com.google.auth.Credentials;
import com.google.auth.RequestMetadataCallback;
import com.google.auth.oauth2.AccessToken;
import com.google.auth.oauth2.GoogleCredentials;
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
import java.io.IOException;
import java.net.URI;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executor;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.ThreadFactory;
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
 * <p>Uses non-blocking flow control so a slow Cloud Logging endpoint drops overflow entries rather
 * than stalling JDBC threads, detects the host {@link MonitoredResource} asynchronously off the
 * connect path with immediate {@code global} fallback, and enforces a bounded flush on close.
 */
class GcpLogWriter implements AutoCloseable {

  static final String LOGGING_WRITE_SCOPE = "https://www.googleapis.com/auth/logging.write";
  static final long DEFAULT_FLUSH_TIMEOUT_MILLIS = 6_000L;
  private static final long EXECUTOR_KEEP_ALIVE_SECONDS = 60L;
  private static final AtomicInteger EXECUTOR_THREAD_COUNTER = new AtomicInteger(1);
  private static final ThreadFactory LOGGING_EXECUTOR_THREAD_FACTORY =
      runnable -> {
        try (BigQueryJdbcMdc.MdcCloseable ignored = BigQueryJdbcMdc.withContext(null)) {
          Thread thread =
              new Thread(
                  () -> {
                    BigQueryJdbcMdc.clear();
                    runnable.run();
                  },
                  "bigquery-jdbc-gcp-logging-" + EXECUTOR_THREAD_COUNTER.getAndIncrement());
          thread.setDaemon(true);
          return thread;
        }
      };
  private static final BigQueryJdbcCustomLogger LOG =
      new BigQueryJdbcCustomLogger(GcpLogWriter.class.getName());
  private static final AtomicBoolean DETECTION_STARTED = new AtomicBoolean(false);
  // MonitoredResourceUtil.getResource(projectId, null) probes the GCE metadata server synchronously
  // with a 5 s HTTP timeout. Run detection once lazily on a daemon thread so connection startup
  // never blocks on non-GCP or firewalled hosts; stamp project_id per writer once detected.
  private static volatile MonitoredResource detectedEnvironmentResource;
  private static final ThreadLocal<Boolean> IN_WRITE = new ThreadLocal<>();

  private final LoggingClient loggingClient;
  private final String projectId;
  private final MonitoredResource fixedResource;
  private final MonitoredResource fallbackGlobalResource;
  private volatile MonitoredResource resolvedEnvironmentResource;
  private final long flushTimeoutMillis;
  private final UniverseValidatingCredentials deferredUniverseValidator;
  private final ReentrantReadWriteLock closeLock = new ReentrantReadWriteLock();
  private final Set<ApiFuture<WriteLogEntriesResponse>> pendingWrites =
      ConcurrentHashMap.newKeySet();
  private final AtomicBoolean closed = new AtomicBoolean(false);
  private final AtomicBoolean failureLogged = new AtomicBoolean(false);
  private final AtomicInteger failedWrites = new AtomicInteger(0);

  @VisibleForTesting
  GcpLogWriter(
      LoggingClient loggingClient,
      String projectId,
      MonitoredResource fixedResource,
      long flushTimeoutMillis) {
    this(loggingClient, projectId, fixedResource, flushTimeoutMillis, null);
  }

  private GcpLogWriter(
      LoggingClient loggingClient,
      String projectId,
      MonitoredResource fixedResource,
      long flushTimeoutMillis,
      UniverseValidatingCredentials deferredUniverseValidator) {
    this.loggingClient = loggingClient;
    this.projectId = projectId;
    this.fixedResource = fixedResource;
    this.fallbackGlobalResource = buildGlobalResource(projectId);
    this.flushTimeoutMillis = flushTimeoutMillis;
    this.deferredUniverseValidator = deferredUniverseValidator;
  }

  static GcpLogWriter create(
      HeaderProvider headerProvider, TelemetryTransportConfig transportConfig)
      throws BigQueryJdbcException {
    return create(headerProvider, transportConfig, null, DEFAULT_FLUSH_TIMEOUT_MILLIS);
  }

  @VisibleForTesting
  static GcpLogWriter create(
      HeaderProvider headerProvider,
      TelemetryTransportConfig transportConfig,
      Function<String, MonitoredResource> monitoredResourceProvider,
      long flushTimeoutMillis)
      throws BigQueryJdbcException {
    ScheduledExecutorService backgroundExecutor = null;
    boolean clientCreated = false;
    try {
      String targetUniverseDomain = transportConfig.targetUniverseDomain();
      Credentials credentials = transportConfig.resolveCredentials(LOGGING_WRITE_SCOPE);

      String resolvedProjectId = transportConfig.resolveProjectId(credentials);
      if (resolvedProjectId == null) {
        throw new BigQueryJdbcException("A GCP project ID is required for Cloud Logging export.");
      }

      MonitoredResource fixedResource = null;
      if (monitoredResourceProvider != null) {
        fixedResource = monitoredResourceProvider.apply(resolvedProjectId);
      } else {
        startAsyncEnvironmentDetection(
            () -> MonitoredResourceUtil.getResource(resolvedProjectId, null).toPb());
      }

      UniverseValidatingCredentials deferredUniverseValidator = null;
      Credentials effectiveCredentials = credentials;
      if (credentials instanceof GoogleCredentials
          && TelemetryTransportConfig.isComputeEngineBacked(credentials)) {
        deferredUniverseValidator =
            new UniverseValidatingCredentials(
                (GoogleCredentials) credentials, targetUniverseDomain);
        effectiveCredentials = deferredUniverseValidator;
      }

      backgroundExecutor = createBackgroundExecutor();
      LoggingSettings.Builder settingsBuilder =
          LoggingSettings.newBuilder()
              .setUniverseDomain(targetUniverseDomain)
              .setBackgroundExecutorProvider(FixedExecutorProvider.create(backgroundExecutor, true))
              .setWatchdogProvider(null);
      if (effectiveCredentials != null) {
        settingsBuilder.setCredentialsProvider(
            FixedCredentialsProvider.create(effectiveCredentials));
      }
      if (headerProvider != null) {
        settingsBuilder.setHeaderProvider(headerProvider);
      }
      if (transportConfig.transportChannelProvider != null) {
        settingsBuilder.setTransportChannelProvider(transportConfig.transportChannelProvider);
      }

      LoggingClient loggingClient = LoggingClient.create(settingsBuilder.build());
      clientCreated = true;
      return new GcpLogWriter(
          loggingClient,
          resolvedProjectId,
          fixedResource,
          flushTimeoutMillis,
          deferredUniverseValidator);
    } catch (BigQueryJdbcException e) {
      throw e;
    } catch (Exception e) {
      throw new BigQueryJdbcException("Failed to initialize Logging client", e);
    } finally {
      if (!clientCreated && backgroundExecutor != null) {
        backgroundExecutor.shutdownNow();
      }
    }
  }

  private static ScheduledExecutorService createBackgroundExecutor() {
    ScheduledThreadPoolExecutor executor =
        new ScheduledThreadPoolExecutor(1, LOGGING_EXECUTOR_THREAD_FACTORY);
    executor.setKeepAliveTime(EXECUTOR_KEEP_ALIVE_SECONDS, TimeUnit.SECONDS);
    executor.allowCoreThreadTimeOut(true);
    executor.setRemoveOnCancelPolicy(true);
    return executor;
  }

  @VisibleForTesting
  static void startAsyncEnvironmentDetection(Supplier<MonitoredResource> environmentDetector) {
    if (!DETECTION_STARTED.compareAndSet(false, true)) {
      return;
    }
    Thread detectorThread =
        new Thread(
            () -> {
              try {
                MonitoredResource detected = environmentDetector.get();
                if (detected != null) {
                  detectedEnvironmentResource = detected;
                }
              } catch (Throwable t) {
                LOG.fine("Failed to detect Cloud Logging monitored resource: %s", t.getMessage());
              }
            },
            "bigquery-jdbc-gcp-resource-detector");
    detectorThread.setDaemon(true);
    detectorThread.start();
  }

  @VisibleForTesting
  static void clearMonitoredResourceCacheForTest() {
    detectedEnvironmentResource = null;
    DETECTION_STARTED.set(false);
  }

  private static MonitoredResource buildGlobalResource(String projectId) {
    return MonitoredResource.newBuilder()
        .setType("global")
        .putLabels("project_id", projectId)
        .build();
  }

  private MonitoredResource resolveResourceForWrite() {
    if (fixedResource != null) {
      return fixedResource;
    }
    MonitoredResource cached = resolvedEnvironmentResource;
    if (cached != null) {
      return cached;
    }
    MonitoredResource base = detectedEnvironmentResource;
    if (base == null) {
      return fallbackGlobalResource;
    }
    MonitoredResource stamped =
        projectId.equals(base.getLabelsMap().get("project_id"))
            ? base
            : base.toBuilder().putLabels("project_id", projectId).build();
    resolvedEnvironmentResource = stamped;
    return stamped;
  }

  @VisibleForTesting
  LoggingClient getLoggingClient() {
    return loggingClient;
  }

  @VisibleForTesting
  int getPendingWriteCount() {
    return pendingWrites.size();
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
    if (deferredUniverseValidator != null && deferredUniverseValidator.isMismatchLatched()) {
      failedWrites.incrementAndGet();
      return;
    }
    IN_WRITE.set(true);
    try {
      LogEntry.Builder entryBuilder =
          LogEntry.newBuilder()
              .setLogName(LogName.ofProjectLogName(projectId, logId).toString())
              .setResource(resolveResourceForWrite())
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

      closeLock.readLock().lock();
      try {
        if (closed.get()) {
          return;
        }
        ApiFuture<WriteLogEntriesResponse> future =
            loggingClient.writeLogEntriesCallable().futureCall(request);
        pendingWrites.add(future);
        ApiFutures.addCallback(
            future,
            new ApiFutureCallback<WriteLogEntriesResponse>() {
              @Override
              public void onSuccess(WriteLogEntriesResponse result) {
                pendingWrites.remove(future);
              }

              @Override
              public void onFailure(Throwable t) {
                pendingWrites.remove(future);
                recordFailedWrite(t);
              }
            },
            MoreExecutors.directExecutor());
      } finally {
        closeLock.readLock().unlock();
      }
    } catch (FlowController.FlowControlRuntimeException e) {
      recordFailedWrite(e);
    } catch (RuntimeException e) {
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

  static boolean flushAll(Collection<GcpLogWriter> writers) {
    return flushAll(writers, DEFAULT_FLUSH_TIMEOUT_MILLIS);
  }

  @VisibleForTesting
  static boolean flushAll(Collection<GcpLogWriter> writers, long timeoutMillis) {
    List<ApiFuture<WriteLogEntriesResponse>> allPending = new ArrayList<>();
    for (GcpLogWriter writer : writers) {
      allPending.addAll(writer.pendingWrites);
    }
    return awaitWrites(allPending, timeoutMillis);
  }

  private static boolean awaitWrites(
      List<ApiFuture<WriteLogEntriesResponse>> writesToFlush, long timeoutMillis) {
    return awaitWritesNanos(
        writesToFlush, TimeUnit.MILLISECONDS.toNanos(Math.max(0L, timeoutMillis)));
  }

  private static boolean awaitWritesNanos(
      List<ApiFuture<WriteLogEntriesResponse>> writesToFlush, long timeoutNanos) {
    if (writesToFlush.isEmpty()) {
      return true;
    }
    if (timeoutNanos <= 0L) {
      return false;
    }
    try {
      ApiFutures.successfulAsList(writesToFlush).get(timeoutNanos, TimeUnit.NANOSECONDS);
      return true;
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      return false;
    } catch (ExecutionException | TimeoutException e) {
      return false;
    }
  }

  static void closeAll(Collection<GcpLogWriter> writers, long totalTimeoutMillis) {
    if (writers.isEmpty()) {
      return;
    }
    List<GcpLogWriter> claimed = new ArrayList<>();
    for (GcpLogWriter writer : writers) {
      if (writer.closed.compareAndSet(false, true)) {
        claimed.add(writer);
      }
    }
    if (claimed.isEmpty()) {
      return;
    }

    long boundedTimeoutMillis = Math.max(0L, totalTimeoutMillis);
    long deadlineNanos = System.nanoTime() + TimeUnit.MILLISECONDS.toNanos(boundedTimeoutMillis);
    List<PendingClose> pendingCloses = new ArrayList<>(claimed.size());
    List<ApiFuture<WriteLogEntriesResponse>> allPending = new ArrayList<>();
    for (GcpLogWriter writer : claimed) {
      long remainingNanos = Math.max(0L, deadlineNanos - System.nanoTime());
      boolean barrierAcquired = false;
      if (!Thread.currentThread().isInterrupted()) {
        try {
          barrierAcquired =
              writer.closeLock.writeLock().tryLock(remainingNanos, TimeUnit.NANOSECONDS);
        } catch (InterruptedException e) {
          Thread.currentThread().interrupt();
        }
      }
      if (barrierAcquired) {
        writer.closeLock.writeLock().unlock();
      }
      List<ApiFuture<WriteLogEntriesResponse>> writesToFlush =
          new ArrayList<>(writer.pendingWrites);
      pendingCloses.add(new PendingClose(writer, barrierAcquired, writesToFlush));
      if (barrierAcquired) {
        allPending.addAll(writesToFlush);
      }
    }

    long remainingNanos = Math.max(0L, deadlineNanos - System.nanoTime());
    boolean allFlushed = awaitWritesNanos(allPending, remainingNanos);
    for (PendingClose pending : pendingCloses) {
      boolean flushed =
          pending.barrierAcquired && (allFlushed || areAllDone(pending.writesToFlush));
      try {
        pending.writer.finishClose(flushed);
      } catch (Exception e) {
        LOG.warning("Failed to close Logging client: %s", e.getMessage());
      }
    }
  }

  private static boolean areAllDone(List<ApiFuture<WriteLogEntriesResponse>> futures) {
    for (ApiFuture<WriteLogEntriesResponse> future : futures) {
      if (!future.isDone()) {
        return false;
      }
    }
    return true;
  }

  @Override
  public void close() {
    closeAll(Collections.singletonList(this), flushTimeoutMillis);
  }

  private void finishClose(boolean flushed) {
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

  private static final class PendingClose {
    final GcpLogWriter writer;
    final boolean barrierAcquired;
    final List<ApiFuture<WriteLogEntriesResponse>> writesToFlush;

    PendingClose(
        GcpLogWriter writer,
        boolean barrierAcquired,
        List<ApiFuture<WriteLogEntriesResponse>> writesToFlush) {
      this.writer = writer;
      this.barrierAcquired = barrierAcquired;
      this.writesToFlush = writesToFlush;
    }
  }

  private void logDroppedWritesSummary() {
    int dropped = failedWrites.get();
    if (dropped > 1) {
      LOG.warning("Cloud Logging export dropped %d log write(s) before close.", dropped);
    }
  }

  /**
   * Delegating {@link GoogleCredentials} wrapper for Compute Engine-backed credentials.
   *
   * <p>GAX's {@code EndpointContext.validateUniverseDomain} skips plain {@code
   * ComputeEngineCredentials}, so wrapping Compute Engine-backed credentials ensures GAX validates
   * the credential universe lazily on the first flushed batch before opening a gRPC call, without
   * blocking {@code connect()} on metadata-server I/O and without dropping early logs on healthy
   * VMs. Extending {@link GoogleCredentials} preserves gRPC's TLS privacy enforcement.
   */
  private static final class UniverseValidatingCredentials extends GoogleCredentials {
    private final GoogleCredentials delegate;
    private final String targetUniverseDomain;
    private volatile String resolvedUniverseDomain;

    private UniverseValidatingCredentials(GoogleCredentials delegate, String targetUniverseDomain) {
      this.delegate = delegate;
      this.targetUniverseDomain = targetUniverseDomain;
    }

    boolean isMismatchLatched() {
      String resolved = resolvedUniverseDomain;
      return resolved != null && !targetUniverseDomain.equals(resolved);
    }

    @Override
    public String getUniverseDomain() throws IOException {
      String cached = resolvedUniverseDomain;
      if (cached != null) {
        return cached;
      }
      synchronized (this) {
        if (resolvedUniverseDomain != null) {
          return resolvedUniverseDomain;
        }
        String resolved = TelemetryTransportConfig.resolveCredentialUniverseDomain(delegate);
        resolvedUniverseDomain = resolved;
        return resolved;
      }
    }

    @Override
    public String getAuthenticationType() {
      return delegate.getAuthenticationType();
    }

    @Override
    public CredentialTypeForMetrics getMetricsCredentialType() {
      return delegate.getMetricsCredentialType();
    }

    @Override
    public String getQuotaProjectId() {
      return delegate.getQuotaProjectId();
    }

    @Override
    public boolean hasRequestMetadata() {
      return delegate.hasRequestMetadata();
    }

    @Override
    public boolean hasRequestMetadataOnly() {
      return delegate.hasRequestMetadataOnly();
    }

    @Override
    public Map<String, List<String>> getRequestMetadata() throws IOException {
      return delegate.getRequestMetadata();
    }

    @Override
    public Map<String, List<String>> getRequestMetadata(URI uri) throws IOException {
      return delegate.getRequestMetadata(uri);
    }

    @Override
    public void getRequestMetadata(URI uri, Executor executor, RequestMetadataCallback callback) {
      delegate.getRequestMetadata(uri, executor, callback);
    }

    @Override
    public void refresh() throws IOException {
      delegate.refresh();
    }

    @Override
    public void refreshIfExpired() throws IOException {
      delegate.refreshIfExpired();
    }

    @Override
    public AccessToken refreshAccessToken() throws IOException {
      return delegate.refreshAccessToken();
    }
  }
}

/*
 * Copyright 2026 Google LLC
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.google.cloud.bigquery.jdbc.telemetry.v1;

import com.google.cloud.bigquery.jdbc.BigQueryJdbcCustomLogger;
import com.google.common.annotations.VisibleForTesting;
import com.google.protobuf.Message;
import com.google.protobuf.Timestamp;
import java.time.Instant;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.LongAdder;
import java.util.concurrent.locks.ReentrantLock;
import java.util.logging.Level;
import java.util.logging.Logger;

/** High-performance, non-blocking telemetry event batcher and periodic dispatcher. */
final class TelemetryBatcher implements AutoCloseable {
  private static final Logger logger =
      new BigQueryJdbcCustomLogger(TelemetryBatcher.class.getName());
  private static final int PROFILE_CAP_MULTIPLIER = 2;

  /** Cap used when no usable threshold is configured. */
  private static final int FALLBACK_PROFILE_CAP = 3000;

  /** Maximum time {@link #close()} waits for the final flush. */
  private static final long CLOSE_TIMEOUT_MS = 2_000;

  private final TelemetryConfiguration config;
  private final ClearcutTransport transport;
  private final DriverEnvironment driverEnvironment;
  private final ScheduledExecutorService executorService;
  private final boolean ownsExecutor;
  private final ReentrantLock flushLock = new ReentrantLock();

  // Live telemetry accumulator. Lock-free to eliminate object allocation and GC overhead.
  private volatile ConcurrentHashMap<TelemetryKey, TelemetryAccumulator> metricsMap =
      new ConcurrentHashMap<>();

  /** Derived from {@code batchSizeThreshold}; see {@link #PROFILE_CAP_MULTIPLIER}. */
  private final int maxUniqueProfiles;

  /** Set while the last flush failed, to stop the size trigger hammering a failing endpoint. */
  private volatile boolean backoffActive;

  private final AtomicBoolean isClosed = new AtomicBoolean(false);
  // Set concurrently by close(false) without acquiring flushLock so opt-out or suppression
  // teardown never blocks on an in-flight upload and aborts or skips requeue on the batcher
  // thread.
  private volatile boolean discardPending = false;
  private final AtomicBoolean flushPending = new AtomicBoolean();
  private final AtomicLong currentScheduleDelayMs = new AtomicLong(-1);
  private volatile ScheduledFuture<?> scheduledTask;

  // Constructors & Lifecycle
  TelemetryBatcher(TelemetryConfiguration config, ClearcutTransport transport) {
    this(
        config,
        transport,
        (config != null && config.isEnabled()) ? createDefaultExecutor() : null,
        config != null && config.isEnabled());
  }

  TelemetryBatcher(
      TelemetryConfiguration config,
      ClearcutTransport transport,
      ScheduledExecutorService executorService,
      boolean ownsExecutor) {
    this.config = config;
    this.transport = transport;
    this.driverEnvironment = config != null ? config.getDriverEnvironment() : null;
    this.executorService = executorService;
    this.ownsExecutor = ownsExecutor;
    this.maxUniqueProfiles = computeProfileCap(config);

    if (this.config != null && this.config.isEnabled()) {
      reschedule(this.config.getUploadIntervalMs());
    }
  }

  /**
   * Derives the hard profile cap from the configured queue-size threshold. Package-private so that
   * the invariant {@code threshold < cap} can be asserted directly in tests.
   */
  static int computeProfileCap(TelemetryConfiguration config) {
    if (config == null) {
      return FALLBACK_PROFILE_CAP;
    }
    int threshold = config.getBatchSizeThreshold();
    if (threshold <= 0) {
      return FALLBACK_PROFILE_CAP;
    }
    return (int) Math.min((long) threshold * PROFILE_CAP_MULTIPLIER, Integer.MAX_VALUE);
  }

  private static ScheduledExecutorService createDefaultExecutor() {
    return Executors.newSingleThreadScheduledExecutor(
        r -> {
          Thread t = new Thread(r, "jdbc-telemetry-batcher");
          t.setDaemon(true);
          return t;
        });
  }

  TelemetryConfiguration getConfig() {
    return config;
  }

  @VisibleForTesting
  ClearcutTransport getTransport() {
    return transport;
  }

  private boolean isConfigured() {
    return config != null && config.isEnabled() && transport != null;
  }

  @Override
  public void close() {
    close(true);
  }

  /**
   * Stops background flushing.
   *
   * <p>Called with {@code flush = false} on opt-out, suppression, or race-loser teardown so
   * buffered metrics are discarded immediately without attempting an outbound upload or blocking on
   * an in-flight flush.
   */
  void close(boolean flush) {
    if (!flush) {
      discardPending = true;
    }
    if (isClosed.compareAndSet(false, true)) {
      if (scheduledTask != null) {
        scheduledTask.cancel(false);
      }
      boolean flushed = false;
      if (flush) {
        flushed = flushOnClose();
      } else {
        metricsMap = new ConcurrentHashMap<>();
      }
      if (ownsExecutor && executorService != null) {
        if (flushed) {
          executorService.shutdown();
        } else {
          executorService.shutdownNow();
        }
      }
      if (transport != null) {
        transport.close();
      }
    }
  }

  // Ingestion Methods
  void offer(Message metric) {
    offer(metric, 0);
  }

  void offer(Message metric, long durationMs) {
    if (isClosed.get() || !isConfigured()) {
      return;
    }
    TelemetryKey key = TelemetryKey.from(metric);
    TelemetryAccumulator acc = getOrAddAccumulator(key);
    if (acc != null) {
      acc.accumulate(durationMs);
    }
    maybeFlushOnSize();
  }

  /**
   * Flushes out of band once the pending queue reaches {@code batchSizeThreshold} entries, so a
   * batch is dispatched on size as well as on the scheduled interval. Always dispatched to the
   * batcher thread so that no JDBC caller thread performs network I/O.
   */
  private void maybeFlushOnSize() {
    if (backoffActive) {
      return;
    }
    int threshold = config != null ? config.getBatchSizeThreshold() : 0;
    if (threshold <= 0 || metricsMap.size() < threshold) {
      return;
    }
    if (executorService == null || executorService.isShutdown()) {
      return;
    }
    if (flushPending.compareAndSet(false, true)) {
      executorService.execute(
          () -> {
            try {
              flush();
            } finally {
              flushPending.set(false);
            }
          });
    }
  }

  private <A extends TelemetryAccumulator> A getOrAddAccumulator(TelemetryKey key) {
    if (isClosed.get() || !isConfigured()) {
      return null;
    }
    if (metricsMap.size() >= maxUniqueProfiles && !metricsMap.containsKey(key)) {
      return null;
    }
    return (A) metricsMap.computeIfAbsent(key, TelemetryKey::createAccumulator);
  }

  // Dispatch & Flushing Methods
  TransportResult flush() {
    flushLock.lock();
    try {
      if (!isConfigured() || discardPending) {
        if (discardPending) {
          this.metricsMap = new ConcurrentHashMap<>();
        }
        return TransportResult.disabled();
      }
      if (this.metricsMap.isEmpty()) {
        return TransportResult.disabled();
      }
      Boolean universeAllowed = TelemetryManager.evaluateDeferredUniverseCheck();
      if (Boolean.FALSE.equals(universeAllowed)) {
        discardPending = true;
        this.metricsMap = new ConcurrentHashMap<>();
        return TransportResult.disabled();
      }
      if (universeAllowed == null) {
        return TransportResult.disabled();
      }

      // Atomic Map Swap: Freeze current counts for flushing and start fresh lock-free maps.
      ConcurrentHashMap<TelemetryKey, TelemetryAccumulator> snapMetrics = this.metricsMap;
      this.metricsMap = new ConcurrentHashMap<>();

      if (snapMetrics.isEmpty()) {
        return TransportResult.disabled();
      }

      Instant now = Instant.now();
      Timestamp timestamp =
          Timestamp.newBuilder().setSeconds(now.getEpochSecond()).setNanos(now.getNano()).build();
      TelemetryPayload.Builder payloadBuilder =
          TelemetryPayload.newBuilder().setEventTime(timestamp);

      if (driverEnvironment != null) {
        payloadBuilder.setDriverEnvironment(driverEnvironment);
      }

      for (TelemetryAccumulator accumulator : snapMetrics.values()) {
        accumulator.addToPayload(payloadBuilder);
      }

      // Re-check before sending: close(false) may set discardPending concurrently without
      // flushLock.
      if (discardPending) {
        return TransportResult.disabled();
      }

      TransportResult result;
      try {
        result = transport.send(payloadBuilder.build());
      } catch (Throwable t) {
        logger.log(Level.WARNING, "Unexpected exception during telemetry flush", t);
        result = new TransportResult(false, -1);
      }

      if (!result.isSuccess()) {
        // Re-check after send: close(false) may have fired (or interrupted send) while in flight;
        // skip re-merging discarded metrics back into metricsMap.
        if (discardPending) {
          return result;
        }
        // Suppress the size trigger until a flush succeeds; reschedule() below spaces the retries.
        backoffActive = true;
        // Simple requeue logic for failed requests
        remergeFailedMetrics(snapMetrics);
      } else {
        backoffActive = false;
      }

      long uploadIntervalMs = config != null ? config.getUploadIntervalMs() : 300_000L;
      long newDelayMs =
          result.getNextRequestWaitMillis() > 0
              ? Math.max(uploadIntervalMs, result.getNextRequestWaitMillis())
              : uploadIntervalMs;
      reschedule(newDelayMs);

      return result;
    } finally {
      flushLock.unlock();
    }
  }

  /**
   * Runs the final flush on the batcher thread and waits at most {@link #CLOSE_TIMEOUT_MS}, so a
   * slow or unreachable endpoint cannot delay close() or JVM shutdown.
   */
  private boolean flushOnClose() {
    if (executorService == null || executorService.isShutdown()) {
      flush();
      return true;
    }
    Future<?> finalFlush = executorService.submit(this::flush);
    try {
      finalFlush.get(CLOSE_TIMEOUT_MS, TimeUnit.MILLISECONDS);
      return true;
    } catch (TimeoutException e) {
      logger.log(Level.FINE, "Final telemetry flush did not complete within the close timeout");
    } catch (ExecutionException e) {
      logger.log(Level.FINE, "Final telemetry flush failed", e.getCause());
      return true;
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
    }
    return false;
  }

  /**
   * Re-queues metrics from a failed flush. Counts for profiles already in the live map are always
   * merged; new profiles are subject to the same {@link #maxUniqueProfiles} cap as {@link
   * #getOrAddAccumulator}, so a persistently failing endpoint cannot grow the map past the cap.
   */
  private void remergeFailedMetrics(Map<TelemetryKey, TelemetryAccumulator> snapshot) {
    int dropped = 0;
    for (Map.Entry<TelemetryKey, TelemetryAccumulator> entry : snapshot.entrySet()) {
      TelemetryAccumulator failed = entry.getValue();

      TelemetryAccumulator merged =
          metricsMap.computeIfPresent(
              entry.getKey(),
              (k, v) -> {
                v.merge(failed);
                return v;
              });
      if (merged != null) {
        continue;
      }

      if (metricsMap.size() >= maxUniqueProfiles) {
        dropped++;
        continue;
      }
      // A caller thread may have added the same key since computeIfPresent; merge into theirs.
      TelemetryAccumulator raced = metricsMap.putIfAbsent(entry.getKey(), failed);
      if (raced != null) {
        raced.merge(failed);
      }
    }
    if (dropped > 0) {
      logger.log(
          Level.FINE,
          String.format("Dropped %d telemetry profiles on re-queue; profile cap reached", dropped));
    }
  }

  private void reschedule(long delayMs) {
    if (isClosed.get() || discardPending) {
      return;
    }
    long current = currentScheduleDelayMs.get();
    if (current == delayMs && scheduledTask != null && !scheduledTask.isDone()) {
      return;
    }
    if (scheduledTask != null) {
      scheduledTask.cancel(false);
    }
    if (executorService != null && !executorService.isShutdown()) {
      currentScheduleDelayMs.set(delayMs);
      scheduledTask = executorService.schedule(this::flush, delayMs, TimeUnit.MILLISECONDS);
    }
  }

  // Telemetry Interfaces
  interface TelemetryKey {
    TelemetryAccumulator createAccumulator();

    static TelemetryKey from(Message message) {
      if (message instanceof StatementExecution) {
        return new StatementKey((StatementExecution) message);
      } else if (message instanceof ConnectionAttempt) {
        return new ConnectionKey((ConnectionAttempt) message);
      } else if (message instanceof ErrorMetric) {
        return new ErrorKey((ErrorMetric) message);
      } else if (message instanceof FeatureUsage) {
        return new FeatureKey((FeatureUsage) message);
      }
      throw new IllegalArgumentException("Unsupported metric type: " + message.getClass());
    }
  }

  interface TelemetryAccumulator {
    void accumulate(long value);

    void merge(TelemetryAccumulator other);

    void addToPayload(TelemetryPayload.Builder payloadBuilder);
  }

  // Telemetry Keys
  static final class StatementKey implements TelemetryKey {
    final StatementType type;
    final QueryApiType api;
    final Status status;
    final int errorCode;

    StatementKey(StatementExecution statementExecution) {
      this.type = statementExecution.getStatementType();
      this.api = statementExecution.getQueryApiType();
      this.status = statementExecution.getStatus();
      this.errorCode = statementExecution.getErrorCode();
    }

    @Override
    public boolean equals(Object o) {
      if (this == o) {
        return true;
      }
      if (!(o instanceof StatementKey)) {
        return false;
      }
      StatementKey that = (StatementKey) o;
      return errorCode == that.errorCode
          && type == that.type
          && api == that.api
          && status == that.status;
    }

    @Override
    public int hashCode() {
      return Objects.hash(type, api, status, errorCode);
    }

    @Override
    public TelemetryAccumulator createAccumulator() {
      return new StatementAccumulator(this);
    }

    StatementExecution.Builder toBuilder() {
      return StatementExecution.newBuilder()
          .setStatementType(type)
          .setQueryApiType(api)
          .setStatus(status)
          .setErrorCode(errorCode);
    }
  }

  static final class ConnectionKey implements TelemetryKey {
    final AuthenticationType authType;
    final Status status;
    final int errorCode;

    ConnectionKey(ConnectionAttempt connectionAttempt) {
      this.authType = connectionAttempt.getAuthType();
      this.status = connectionAttempt.getStatus();
      this.errorCode = connectionAttempt.getErrorCode();
    }

    @Override
    public boolean equals(Object o) {
      if (this == o) {
        return true;
      }
      if (!(o instanceof ConnectionKey)) {
        return false;
      }
      ConnectionKey that = (ConnectionKey) o;
      return errorCode == that.errorCode && authType == that.authType && status == that.status;
    }

    @Override
    public int hashCode() {
      return Objects.hash(authType, status, errorCode);
    }

    @Override
    public TelemetryAccumulator createAccumulator() {
      return new ConnectionAccumulator(this);
    }

    ConnectionAttempt.Builder toBuilder() {
      return ConnectionAttempt.newBuilder()
          .setAuthType(authType)
          .setStatus(status)
          .setErrorCode(errorCode);
    }
  }

  static final class ErrorKey implements TelemetryKey {
    final int errorCode;
    final int errorXdbcCode;
    final String errorSqlState;
    final String methodName;

    ErrorKey(ErrorMetric errorMetric) {
      this.errorCode = errorMetric.getErrorCode();
      this.errorXdbcCode = errorMetric.getErrorXdbcCode();
      this.errorSqlState = errorMetric.getErrorSqlState();
      this.methodName = errorMetric.getMethodName();
    }

    @Override
    public boolean equals(Object o) {
      if (this == o) {
        return true;
      }
      if (!(o instanceof ErrorKey)) {
        return false;
      }
      ErrorKey errorKey = (ErrorKey) o;
      return errorCode == errorKey.errorCode
          && errorXdbcCode == errorKey.errorXdbcCode
          && Objects.equals(errorSqlState, errorKey.errorSqlState)
          && Objects.equals(methodName, errorKey.methodName);
    }

    @Override
    public int hashCode() {
      return Objects.hash(errorCode, errorXdbcCode, errorSqlState, methodName);
    }

    @Override
    public TelemetryAccumulator createAccumulator() {
      return new ErrorAccumulator(this);
    }

    ErrorMetric.Builder toBuilder() {
      return ErrorMetric.newBuilder()
          .setErrorCode(errorCode)
          .setErrorXdbcCode(errorXdbcCode)
          .setErrorSqlState(errorSqlState == null ? "" : errorSqlState)
          .setMethodName(methodName);
    }
  }

  static final class FeatureKey implements TelemetryKey {
    final DriverFeature driverFeature;
    final String customFeatureName;

    FeatureKey(FeatureUsage featureUsage) {
      this.driverFeature = featureUsage.getDriverFeature();
      this.customFeatureName = featureUsage.getCustomFeatureName();
    }

    @Override
    public boolean equals(Object o) {
      if (this == o) {
        return true;
      }
      if (!(o instanceof FeatureKey)) {
        return false;
      }
      FeatureKey that = (FeatureKey) o;
      return driverFeature == that.driverFeature
          && Objects.equals(customFeatureName, that.customFeatureName);
    }

    @Override
    public int hashCode() {
      return Objects.hash(driverFeature, customFeatureName);
    }

    @Override
    public TelemetryAccumulator createAccumulator() {
      return new FeatureAccumulator(this);
    }

    FeatureUsage.Builder toBuilder() {
      return FeatureUsage.newBuilder()
          .setDriverFeature(driverFeature)
          .setCustomFeatureName(customFeatureName == null ? "" : customFeatureName);
    }
  }

  // Telemetry Accumulators
  abstract static class CountAccumulator implements TelemetryAccumulator {
    protected final LongAdder count = new LongAdder();

    @Override
    public void accumulate(long unused) {
      count.increment();
    }

    @Override
    public void merge(TelemetryAccumulator other) {
      this.count.add(((CountAccumulator) other).count.sum());
    }
  }

  static final class StatementAccumulator implements TelemetryAccumulator {
    @VisibleForTesting
    static final double[] HISTOGRAM_BOUNDS = {
      50.0, 100.0, 250.0, 500.0, 750.0, 1000.0, 2500.0, 5000.0, 10000.0, 30000.0, 60000.0, 120000.0,
      300000.0, 600000.0, 1200000.0, 1800000.0, 3600000.0
    };

    private final StatementKey key;
    private final LongAdder count = new LongAdder();
    private final LongAdder durationSum = new LongAdder();
    private final LongAdder[] bucketCounts = new LongAdder[HISTOGRAM_BOUNDS.length + 1];

    StatementAccumulator(StatementKey key) {
      this.key = key;
      for (int i = 0; i < bucketCounts.length; i++) {
        bucketCounts[i] = new LongAdder();
      }
    }

    @Override
    public void accumulate(long durationMs) {
      count.increment();
      durationSum.add(durationMs);
      int bucket = calculateBucket(durationMs);
      bucketCounts[bucket].increment();
    }

    @VisibleForTesting
    static int calculateBucket(long durationMs) {
      for (int i = 0; i < HISTOGRAM_BOUNDS.length; i++) {
        if (durationMs < HISTOGRAM_BOUNDS[i]) {
          return i;
        }
      }
      return HISTOGRAM_BOUNDS.length;
    }

    @Override
    public void merge(TelemetryAccumulator other) {
      StatementAccumulator o = (StatementAccumulator) other;
      count.add(o.count.sum());
      durationSum.add(o.durationSum.sum());
      for (int i = 0; i < bucketCounts.length; i++) {
        bucketCounts[i].add(o.bucketCounts[i].sum());
      }
    }

    @Override
    public void addToPayload(TelemetryPayload.Builder payloadBuilder) {
      long totalCount = count.sum();
      DurationHistogram.Builder durBuilder =
          DurationHistogram.newBuilder().setCount(totalCount).setSum(durationSum.sum());

      for (double bound : HISTOGRAM_BOUNDS) {
        durBuilder.addExplicitBounds(bound);
      }
      for (LongAdder bucket : bucketCounts) {
        durBuilder.addBucketCounts(bucket.sum());
      }

      payloadBuilder.addStatementExecutions(
          key.toBuilder().setCount(totalCount).setDuration(durBuilder).build());
    }
  }

  static final class ConnectionAccumulator extends CountAccumulator {
    final ConnectionKey key;

    ConnectionAccumulator(ConnectionKey key) {
      this.key = key;
    }

    @Override
    public void addToPayload(TelemetryPayload.Builder payloadBuilder) {
      payloadBuilder.addConnectionAttempts(key.toBuilder().setCount(count.sum()).build());
    }
  }

  static final class ErrorAccumulator extends CountAccumulator {
    final ErrorKey key;

    ErrorAccumulator(ErrorKey key) {
      this.key = key;
    }

    @Override
    public void addToPayload(TelemetryPayload.Builder payloadBuilder) {
      payloadBuilder.addErrors(key.toBuilder().setCount(count.sum()).build());
    }
  }

  static final class FeatureAccumulator extends CountAccumulator {
    final FeatureKey key;

    FeatureAccumulator(FeatureKey key) {
      this.key = key;
    }

    @Override
    public void addToPayload(TelemetryPayload.Builder payloadBuilder) {
      payloadBuilder.addFeatureUsages(key.toBuilder().setCount(count.sum()).build());
    }
  }
}

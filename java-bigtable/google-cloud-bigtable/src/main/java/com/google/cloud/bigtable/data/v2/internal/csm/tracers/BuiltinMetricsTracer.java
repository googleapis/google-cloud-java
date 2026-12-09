/*
 * Copyright 2022 Google LLC
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.google.cloud.bigtable.data.v2.internal.csm.tracers;

import static com.google.api.gax.util.TimeConversionUtils.toJavaTimeDuration;
import static com.google.cloud.bigtable.data.v2.internal.csm.attributes.Util.extractStatus;

import com.google.api.core.ObsoleteApi;
import com.google.api.gax.retrying.ServerStreamingAttemptException;
import com.google.bigtable.v2.ClusterInformation;
import com.google.bigtable.v2.PeerInfo;
import com.google.cloud.bigtable.data.v2.internal.csm.MetricRegistry.InternalRecorderRegistry;
import com.google.cloud.bigtable.data.v2.internal.csm.MetricRegistry.PublicRecorderRegistry;
import com.google.cloud.bigtable.data.v2.internal.csm.attributes.ClientInfo;
import com.google.cloud.bigtable.data.v2.internal.csm.attributes.MethodInfo;
import com.google.cloud.bigtable.data.v2.internal.csm.attributes.Util;
import com.google.cloud.bigtable.data.v2.internal.csm.metrics.MetricAttributesCache;
import com.google.cloud.bigtable.data.v2.stub.MetadataExtractorInterceptor;
import com.google.cloud.bigtable.data.v2.stub.MetadataExtractorInterceptor.SidebandData;
import com.google.cloud.bigtable.data.v2.stub.metrics.BigtableTracer;
import com.google.common.base.Stopwatch;
import com.google.common.math.IntMath;
import io.grpc.Deadline;
import io.grpc.Status;
import io.opentelemetry.api.common.Attributes;
import java.time.Duration;
import java.util.Objects;
import java.util.concurrent.CancellationException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import javax.annotation.Nullable;

/**
 * A {@link BigtableTracer} that records built-in metrics and publish under the
 * bigtable.googleapis.com/client namespace
 */
class BuiltinMetricsTracer extends BigtableTracer {
  private static final MethodInfo READ_ROWS =
      MethodInfo.builder().setName("Bigtable.ReadRows").setStreaming(true).build();
  private static final Scope NOOP_SCOPE = () -> {};
  private static final SidebandData EMPTY_SIDEBAND_DATA = new SidebandData();

  private final PublicRecorderRegistry recorder;
  @Nullable private final InternalRecorderRegistry internalRecorder;
  private final ClientInfo clientInfo;
  private final MethodInfo methodInfo;
  private final boolean isReadRows;

  // Operation level metrics
  private final AtomicBoolean operationFinishedEarly = new AtomicBoolean();
  private final AtomicBoolean opFinished = new AtomicBoolean();
  private final Stopwatch operationTimer = Stopwatch.createStarted();
  private final Stopwatch firstResponsePerOpTimer = Stopwatch.createStarted();

  // Attempt level metrics
  private int attemptCount = 0;
  private final Stopwatch attemptTimer = Stopwatch.createUnstarted();
  private volatile int attempt = 0;

  // Total server latency needs to be atomic because it's accessed from different threads. E.g.
  // request() from user thread and attempt failed from grpc thread. We're only measuring the extra
  // time application spent blocking grpc buffer, which will be operationLatency - serverLatency.
  private final AtomicLong totalServerLatencyNano = new AtomicLong(0);
  // Stopwatch is not thread safe so this is a workaround to check if the stopwatch changes is
  // flushed to memory.
  private final Stopwatch serverLatencyTimer = Stopwatch.createUnstarted();
  private final Object timerLock = new Object();

  private boolean flowControlIsDisabled = false;

  private final AtomicInteger requestLeft = new AtomicInteger(0);

  private String tableId = "<unspecified>";

  private final AtomicLong totalClientBlockingTime = new AtomicLong(0);

  private final AtomicLong grpcMessageSentDelay = new AtomicLong(0);

  private Deadline operationDeadline = null;
  private volatile long remainingDeadlineAtAttemptStartNanos = 0L;

  private volatile SidebandData sidebandData = EMPTY_SIDEBAND_DATA;
  @Nullable private volatile AttemptAttrs lastAttemptAttrs;

  BuiltinMetricsTracer(
      PublicRecorderRegistry recorder, ClientInfo clientInfo, MethodInfo methodInfo) {

    this.recorder = recorder;
    this.internalRecorder =
        recorder instanceof InternalRecorderRegistry ? (InternalRecorderRegistry) recorder : null;
    this.clientInfo = clientInfo;
    this.methodInfo = methodInfo;
    this.isReadRows = READ_ROWS.equals(methodInfo);
  }

  @Override
  public Scope inScope() {
    return NOOP_SCOPE;
  }

  @Override
  public void operationFinishEarly() {
    operationFinishedEarly.set(true);
    if (attemptTimer.isRunning()) {
      attemptTimer.stop();
    }
    if (operationTimer.isRunning()) {
      operationTimer.stop();
    }
  }

  @Override
  public void operationSucceeded() {
    recordOperationCompletion(null);
  }

  @Override
  public void operationCancelled() {
    recordOperationCompletion(new CancellationException());
  }

  @Override
  public void operationFailed(Throwable error) {
    recordOperationCompletion(error);
  }

  @Override
  public void attemptStarted(int attemptNumber) {
    attemptStarted(null, attemptNumber);
  }

  @Override
  public void attemptStarted(Object request, int attemptNumber) {
    this.attempt = attemptNumber;
    attemptCount++;
    attemptTimer.reset().start();
    if (operationDeadline != null) {
      remainingDeadlineAtAttemptStartNanos =
          TimeUnit.MILLISECONDS.toNanos(operationDeadline.timeRemaining(TimeUnit.MILLISECONDS));
    }
    if (request != null) {
      this.tableId = Util.extractTableId(request);
    }
    if (!flowControlIsDisabled) {
      synchronized (timerLock) {
        if (!serverLatencyTimer.isRunning()) {
          serverLatencyTimer.start();
        }
      }
    }
  }

  @Override
  public void attemptSucceeded() {
    recordAttemptCompletion(null);
  }

  @Override
  public void attemptCancelled() {
    recordAttemptCompletion(new CancellationException());
  }

  /**
   * This method is obsolete. Use {@link #attemptFailedDuration(Throwable, java.time.Duration)}
   * instead.
   */
  @ObsoleteApi("Use attemptFailedDuration(Throwable, java.time.Duration) instead")
  @Override
  public void attemptFailed(Throwable error, org.threeten.bp.Duration delay) {
    attemptFailedDuration(error, toJavaTimeDuration(delay));
  }

  @Override
  public void attemptFailedDuration(Throwable error, Duration delay) {
    recordAttemptCompletion(error);
  }

  @Override
  public void attemptPermanentFailure(Throwable throwable) {
    recordAttemptCompletion(throwable);
  }

  @Override
  public void onRequest(int requestCount) {
    requestLeft.accumulateAndGet(requestCount, IntMath::saturatedAdd);

    if (operationFinishedEarly.get()) {
      return;
    }

    if (flowControlIsDisabled) {
      // On request is only called when auto flow control is disabled. When auto flow control is
      // disabled, server latency is measured between onRequest and onResponse.
      synchronized (timerLock) {
        if (!serverLatencyTimer.isRunning()) {
          serverLatencyTimer.start();
        }
      }
    }
  }

  @Override
  public void responseReceived() {
    if (operationFinishedEarly.get()) {
      return;
    }

    if (firstResponsePerOpTimer.isRunning()) {
      firstResponsePerOpTimer.stop();
    }
    // When auto flow control is enabled, server latency is measured between afterResponse and
    // responseReceived.
    // When auto flow control is disabled, server latency is measured between onRequest and
    // responseReceived.
    // When auto flow control is disabled and application requested multiple responses, server
    // latency is measured between afterResponse and responseReceived.
    // In all the cases, we want to stop the serverLatencyTimer here.
    synchronized (timerLock) {
      if (serverLatencyTimer.isRunning()) {
        totalServerLatencyNano.addAndGet(serverLatencyTimer.elapsed(TimeUnit.NANOSECONDS));
        serverLatencyTimer.reset();
      }
    }
  }

  @Override
  public void afterResponse(long applicationLatency) {
    if (!flowControlIsDisabled || requestLeft.decrementAndGet() > 0) {
      if (operationFinishedEarly.get()) {
        return;
      }
      // When auto flow control is enabled, request will never be called, so server latency is
      // measured between after the last response is processed and before the next response is
      // received. If flow control is disabled but requestLeft is greater than 0,
      // also start the timer to count the time between afterResponse and responseReceived.
      synchronized (timerLock) {
        if (!serverLatencyTimer.isRunning()) {
          serverLatencyTimer.start();
        }
      }
    }
  }

  @Override
  public int getAttempt() {
    return attempt;
  }

  @Override
  public void setSidebandData(MetadataExtractorInterceptor.SidebandData sidebandData) {
    this.sidebandData = sidebandData;
  }

  @Override
  public void batchRequestThrottled(long throttledTimeNanos) {
    totalClientBlockingTime.addAndGet(Duration.ofNanos(throttledTimeNanos).toMillis());
  }

  @Override
  public void grpcMessageSent() {
    grpcMessageSentDelay.set(attemptTimer.elapsed(TimeUnit.NANOSECONDS));
  }

  @Override
  public void setTotalTimeoutDuration(Duration totalTimeoutDuration) {
    // This method is called by BigtableTracerStreamingCallable and
    // BigtableTracerUnaryCallable which is called per attempt. We only set
    // the operationDeadline on the first attempt and when totalTimeout is set.
    if (operationDeadline == null && !totalTimeoutDuration.isZero()) {
      this.operationDeadline =
          Deadline.after(totalTimeoutDuration.toMillis(), TimeUnit.MILLISECONDS);
      this.remainingDeadlineAtAttemptStartNanos = totalTimeoutDuration.toNanos();
    }
  }

  @Override
  public void disableFlowControl() {
    flowControlIsDisabled = true;
  }

  private void recordOperationCompletion(@Nullable Throwable throwable) {
    if (operationFinishedEarly.get()) {
      throwable = null; // force an ok
    }

    if (!opFinished.compareAndSet(false, true)) {
      return;
    }
    long operationLatencyNano = operationTimer.elapsed(TimeUnit.NANOSECONDS);

    Status.Code code = extractStatus(throwable);

    ClusterInformation clusterInfo = sidebandData.getClusterInfo();
    String clusterId = Util.formatClusterIdMetricLabel(clusterInfo);
    String zoneId = Util.formatZoneIdMetricLabel(clusterInfo);
    String currentTableId = this.tableId;

    AttemptAttrs cached = this.lastAttemptAttrs;
    Attributes baseAttrs;
    Attributes statusAttrs;
    Attributes statusStreamingAttrs;
    if (cached != null && cached.matchesBase(currentTableId, clusterId, zoneId)) {
      baseAttrs = cached.baseAttrs;
      if (cached.code == code) {
        statusAttrs = cached.statusAttrs;
        statusStreamingAttrs = cached.statusStreamingAttrs;
      } else {
        MetricAttributesCache attrCache = recorder.getAttributesCache();
        statusStreamingAttrs =
            attrCache.getTableStatusStreaming(
                clientInfo, currentTableId, clusterId, zoneId, methodInfo, code);
        statusAttrs = null;
      }
    } else {
      MetricAttributesCache attrCache = recorder.getAttributesCache();
      baseAttrs = attrCache.getTableBase(clientInfo, currentTableId, clusterId, zoneId, methodInfo);
      statusStreamingAttrs =
          attrCache.getTableStatusStreaming(
              clientInfo, currentTableId, clusterId, zoneId, methodInfo, code);
      statusAttrs = null;
    }

    boolean recordRetry = attemptCount > 1;
    if ((recordRetry || isReadRows) && statusAttrs == null) {
      statusAttrs =
          recorder
              .getAttributesCache()
              .getTableStatus(clientInfo, currentTableId, clusterId, zoneId, methodInfo, code);
    }

    // Only record when retry count is greater than 0 so the retry
    // graph will be less confusing
    if (recordRetry) {
      recorder.retryCount.record(statusAttrs, attemptCount - 1);
    }

    recorder.operationLatency.record(statusStreamingAttrs, operationLatencyNano);

    // serverLatencyTimer should already be stopped in recordAttemptCompletion
    long applicationLatencyNano = operationLatencyNano - totalServerLatencyNano.get();
    recorder.applicationBlockingLatency.record(baseAttrs, applicationLatencyNano);

    if (isReadRows) {
      recorder.firstResponseLantency.record(
          statusAttrs, firstResponsePerOpTimer.elapsed(TimeUnit.NANOSECONDS));
    }
  }

  private void recordAttemptCompletion(@Nullable Throwable throwable) {
    if (operationFinishedEarly.get()) {
      throwable = null; // force an ok
    }
    // If the attempt failed, the time spent in retry should be counted in application latency.
    // Stop the stopwatch and decrement requestLeft.
    synchronized (timerLock) {
      if (serverLatencyTimer.isRunning()) {
        requestLeft.decrementAndGet();
        totalServerLatencyNano.addAndGet(serverLatencyTimer.elapsed(TimeUnit.NANOSECONDS));
        serverLatencyTimer.reset();
      }
    }

    // Patch the throwable until it's fixed in gax. When an attempt failed,
    // it'll throw a ServerStreamingAttemptException. Unwrap the exception
    // so it could get processed by extractStatus
    if (throwable instanceof ServerStreamingAttemptException) {
      throwable = throwable.getCause();
    }

    Status.Code code = extractStatus(throwable);
    SidebandData currentSideband = this.sidebandData;
    ClusterInformation clusterInfo = currentSideband.getClusterInfo();
    String clusterId = Util.formatClusterIdMetricLabel(clusterInfo);
    String zoneId = Util.formatZoneIdMetricLabel(clusterInfo);
    String currentTableId = this.tableId;
    long attemptLatencyNanos = attemptTimer.elapsed(TimeUnit.NANOSECONDS);

    MetricAttributesCache attrCache = recorder.getAttributesCache();
    Attributes baseAttrs =
        attrCache.getTableBase(clientInfo, currentTableId, clusterId, zoneId, methodInfo);
    Attributes statusStreamingAttrs =
        attrCache.getTableStatusStreaming(
            clientInfo, currentTableId, clusterId, zoneId, methodInfo, code);
    Attributes statusAttrs =
        attrCache.getTableStatus(clientInfo, currentTableId, clusterId, zoneId, methodInfo, code);

    lastAttemptAttrs =
        new AttemptAttrs(
            currentTableId, clusterId, zoneId, code, baseAttrs, statusAttrs, statusStreamingAttrs);

    totalClientBlockingTime.addAndGet(grpcMessageSentDelay.get());
    recorder.clientBlockingLatency.record(baseAttrs, totalClientBlockingTime.get());

    recorder.attemptLatency.record(statusStreamingAttrs, attemptLatencyNanos);

    PeerInfo peerInfo = currentSideband.getPeerInfo();
    if (internalRecorder != null) {
      Attributes attemptLatency2Attrs =
          attrCache.getTableStatusStreamingTransport(
              clientInfo, currentTableId, clusterId, zoneId, peerInfo, methodInfo, code);
      internalRecorder.attemptLatency2.record(attemptLatency2Attrs, attemptLatencyNanos);

      // When operationDeadline is set, it's possible that the deadline is passed by the time we
      // send a new attempt. In this case we'll record 0.
      if (operationDeadline != null) {
        internalRecorder.remainingDeadline.record(
            statusStreamingAttrs, Math.max(remainingDeadlineAtAttemptStartNanos, 0L));
      }
    }

    Duration gfeTiming = currentSideband.getGfeTiming();
    if (gfeTiming != null) {
      recorder.serverLatency.record(statusStreamingAttrs, gfeTiming.toNanos());
    }

    boolean seenServer =
        gfeTiming != null
            || (peerInfo != null
                && (peerInfo.getApplicationFrontendId() != 0
                    || !PeerInfo.getDefaultInstance().equals(peerInfo)));

    recorder.connectivityErrorCount.record(statusAttrs, seenServer ? 0 : 1);
  }

  private static final class AttemptAttrs {
    final String tableId;
    final String clusterId;
    final String zoneId;
    final Status.Code code;
    final Attributes baseAttrs;
    final Attributes statusAttrs;
    final Attributes statusStreamingAttrs;

    AttemptAttrs(
        String tableId,
        String clusterId,
        String zoneId,
        Status.Code code,
        Attributes baseAttrs,
        Attributes statusAttrs,
        Attributes statusStreamingAttrs) {
      this.tableId = tableId;
      this.clusterId = clusterId;
      this.zoneId = zoneId;
      this.code = code;
      this.baseAttrs = baseAttrs;
      this.statusAttrs = statusAttrs;
      this.statusStreamingAttrs = statusStreamingAttrs;
    }

    boolean matchesBase(String tableId, String clusterId, String zoneId) {
      return (this.tableId == tableId || Objects.equals(this.tableId, tableId))
          && (this.clusterId == clusterId || Objects.equals(this.clusterId, clusterId))
          && (this.zoneId == zoneId || Objects.equals(this.zoneId, zoneId));
    }
  }

  @Override
  public void setBatchWriteFlowControlTargetQps(double targetQps) {
    if (internalRecorder != null) {
      internalRecorder.batchWriteFlowControlTargetQps.record(clientInfo, methodInfo, targetQps);
    }
  }

  @Override
  public void addBatchWriteFlowControlFactor(
      double factor, @Nullable Throwable throwable, boolean applied) {
    if (internalRecorder != null) {
      internalRecorder.batchWriteFlowControlFactor.record(
          clientInfo, extractStatus(throwable), applied, methodInfo, factor);
    }
  }
}

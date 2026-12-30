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
import com.google.bigtable.v2.PeerInfo;
import com.google.cloud.bigtable.data.v2.internal.csm.MetricRegistry.BuiltinRecorderRegistry;
import com.google.cloud.bigtable.data.v2.internal.csm.MetricRegistry.PublicRecorderRegistry;
import com.google.cloud.bigtable.data.v2.internal.csm.attributes.ClientInfo;
import com.google.cloud.bigtable.data.v2.internal.csm.attributes.MethodInfo;
import com.google.cloud.bigtable.data.v2.internal.csm.attributes.Util;
import com.google.cloud.bigtable.data.v2.internal.csm.metrics.MetricAttributes;
import com.google.cloud.bigtable.data.v2.internal.csm.metrics.MetricAttributes.TransportInfo;
import com.google.cloud.bigtable.data.v2.stub.MetadataExtractorInterceptor;
import com.google.cloud.bigtable.data.v2.stub.MetadataExtractorInterceptor.SidebandData;
import com.google.cloud.bigtable.data.v2.stub.metrics.BigtableTracer;
import com.google.common.base.Stopwatch;
import com.google.common.collect.Comparators;
import com.google.common.math.IntMath;
import io.grpc.Deadline;
import java.time.Duration;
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

  private final PublicRecorderRegistry recorder;
  @Nullable private final BuiltinRecorderRegistry builtinRecorder;
  private final ClientInfo clientInfo;
  private final MethodInfo methodInfo;
  private final MetricAttributes metricAttributes;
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
  @Nullable private volatile MetricAttributes tableAttrs;

  private final AtomicLong totalClientBlockingTime = new AtomicLong(0);

  private final AtomicLong grpcMessageSentDelay = new AtomicLong(0);

  private Deadline operationDeadline = null;
  private volatile Duration remainingDeadlineAtAttemptStart = Duration.ZERO;

  private volatile MetadataExtractorInterceptor.SidebandData sidebandData = new SidebandData();

  BuiltinMetricsTracer(
      PublicRecorderRegistry recorder,
      ClientInfo clientInfo,
      MethodInfo methodInfo,
      MetricAttributes metricAttributes) {
    this.recorder = recorder;
    this.builtinRecorder =
        recorder instanceof BuiltinRecorderRegistry ? (BuiltinRecorderRegistry) recorder : null;
    this.clientInfo = clientInfo;
    this.methodInfo = methodInfo;
    this.metricAttributes = metricAttributes;
    this.isReadRows = READ_ROWS.equals(methodInfo);
  }

  private MetricAttributes getTableAttrs() {
    MetricAttributes current = tableAttrs;
    if (current == null) {
      current = metricAttributes.forTable(clientInfo, methodInfo, tableId);
      tableAttrs = current;
    }
    return current;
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
      remainingDeadlineAtAttemptStart =
          Duration.ofMillis(operationDeadline.timeRemaining(TimeUnit.MILLISECONDS));
    }
    if (request != null) {
      String extracted = Util.extractTableId(request);
      if (tableAttrs == null || !extracted.equals(this.tableId)) {
        this.tableId = extracted;
        this.tableAttrs = metricAttributes.forTable(clientInfo, methodInfo, extracted);
      }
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
      this.remainingDeadlineAtAttemptStart = totalTimeoutDuration;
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
    MetricAttributes clusterAttrs =
        getTableAttrs().with(MetricAttributes.CLUSTER, sidebandData.getClusterInfo());
    MetricAttributes statusAttrs =
        clusterAttrs.with(MetricAttributes.STATUS, extractStatus(throwable));

    // Only record when retry count is greater than 0 so the retry
    // graph will be less confusing
    if (attemptCount > 1) {
      recorder.retryCount.record(statusAttrs.get(), attemptCount - 1);
    }

    recorder.operationLatency.record(
        statusAttrs.with(MetricAttributes.STREAMING, methodInfo.getStreaming()).get(),
        operationLatencyNano);

    // serverLatencyTimer should already be stopped in recordAttemptCompletion
    long applicationLatencyNano = operationLatencyNano - totalServerLatencyNano.get();
    recorder.applicationBlockingLatency.record(clusterAttrs.get(), applicationLatencyNano);

    if (isReadRows) {
      recorder.firstResponseLantency.record(
          statusAttrs.get(), firstResponsePerOpTimer.elapsed(TimeUnit.NANOSECONDS));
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

    SidebandData currentSideband = this.sidebandData;
    MetricAttributes clusterAttrs =
        getTableAttrs().with(MetricAttributes.CLUSTER, currentSideband.getClusterInfo());
    MetricAttributes statusAttrs =
        clusterAttrs.with(MetricAttributes.STATUS, extractStatus(throwable));
    MetricAttributes statusStreamingAttrs =
        statusAttrs.with(MetricAttributes.STREAMING, methodInfo.getStreaming());
    long attemptLatencyNanos = attemptTimer.elapsed(TimeUnit.NANOSECONDS);

    totalClientBlockingTime.addAndGet(grpcMessageSentDelay.get());
    recorder.clientBlockingLatency.record(clusterAttrs.get(), totalClientBlockingTime.get());

    recorder.attemptLatency.record(statusStreamingAttrs.get(), attemptLatencyNanos);

    PeerInfo peerInfo = currentSideband.getPeerInfo();
    if (builtinRecorder != null) {
      builtinRecorder.attemptLatency2.record(
          statusStreamingAttrs.with(MetricAttributes.TRANSPORT, TransportInfo.from(peerInfo)).get(),
          attemptLatencyNanos);

      // When operationDeadline is set, it's possible that the deadline is passed by the time we
      // send a new attempt. In this case we'll record 0.
      if (operationDeadline != null) {
        builtinRecorder.remainingDeadline.record(
            statusStreamingAttrs.get(),
            Comparators.max(remainingDeadlineAtAttemptStart, Duration.ZERO).toNanos());
      }
    }

    Duration gfeTiming = currentSideband.getGfeTiming();
    if (gfeTiming != null) {
      recorder.serverLatency.record(statusStreamingAttrs.get(), gfeTiming.toNanos());
    }

    boolean seenServer =
        gfeTiming != null
            || (peerInfo != null
                && (peerInfo.getApplicationFrontendId() != 0
                    || !PeerInfo.getDefaultInstance().equals(peerInfo)));

    recorder.connectivityErrorCount.record(statusAttrs.get(), seenServer ? 0 : 1);
  }

  @Override
  public void setBatchWriteFlowControlTargetQps(double targetQps) {
    if (builtinRecorder != null) {
      builtinRecorder.batchWriteFlowControlTargetQps.record(clientInfo, methodInfo, targetQps);
    }
  }

  @Override
  public void addBatchWriteFlowControlFactor(
      double factor, @Nullable Throwable throwable, boolean applied) {
    if (builtinRecorder != null) {
      builtinRecorder.batchWriteFlowControlFactor.record(
          clientInfo, extractStatus(throwable), applied, methodInfo, factor);
    }
  }
}

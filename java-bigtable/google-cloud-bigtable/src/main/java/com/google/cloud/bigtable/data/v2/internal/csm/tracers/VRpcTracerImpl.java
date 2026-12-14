/*
 * Copyright 2026 Google LLC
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

import com.google.bigtable.v2.ClusterInformation;
import com.google.bigtable.v2.PeerInfo;
import com.google.cloud.bigtable.data.v2.internal.channels.SessionStream;
import com.google.cloud.bigtable.data.v2.internal.csm.MetricRegistry.InternalRecorderRegistry;
import com.google.cloud.bigtable.data.v2.internal.csm.MetricRegistry.PublicRecorderRegistry;
import com.google.cloud.bigtable.data.v2.internal.csm.attributes.MethodInfo;
import com.google.cloud.bigtable.data.v2.internal.csm.metrics.MetricAttributes;
import com.google.cloud.bigtable.data.v2.internal.csm.metrics.MetricAttributes.TransportInfo;
import com.google.cloud.bigtable.data.v2.internal.middleware.VRpc.VRpcResult;
import com.google.cloud.bigtable.data.v2.internal.middleware.VRpc.VRpcResult.State;
import com.google.cloud.bigtable.data.v2.internal.session.SessionPoolInfo;
import com.google.common.base.Stopwatch;
import io.grpc.Deadline;
import io.grpc.Status;
import java.time.Duration;
import java.util.concurrent.TimeUnit;
import javax.annotation.Nullable;

/**
 *
 *
 * <pre>
 * The following events happen in an operation:
 * operation
 *   attempt start
 *     attempt waiting for session / channel
 *     rpc sent from client
 *     rpc waiting for grpc buffer to be ready
 *     receive response from server and calls back app's listener
 *   attempt finish
 *   retry wait
 *   attempt start again
 *   ...
 *   attempt finish
 * operation finish
 * </pre>
 */
public class VRpcTracerImpl implements VRpcTracer {
  private final PublicRecorderRegistry metricRegistry;
  @Nullable private final InternalRecorderRegistry internalMetricRegistry;
  private final SessionPoolInfo poolInfo;
  private final MethodInfo methodInfo;
  private final MetricAttributes tableAttrs;
  @Nullable private final MetricAttributes transportAttrs;
  private final Deadline originalDeadline;

  private final Stopwatch attemptTimer = Stopwatch.createStarted(); // per attempt
  private final Stopwatch operationTimer = Stopwatch.createStarted(); // per operation
  private final Stopwatch clientBlockingTimer = Stopwatch.createStarted(); // per attempt
  private final Stopwatch firstResponsePerOpTimer = Stopwatch.createStarted(); // per operation
  private long applicationBlockingNanos = 0L; // per operation
  private long remainingDeadline; // per attempt

  @Nullable private MetricAttributes lastClusterAttrs;
  private PeerInfo lastPeerInfo = SessionStream.DISCONNECTED_PEER_INFO;

  private int numAttempts = 0;

  private final boolean enableCustomMetric;

  public VRpcTracerImpl(
      PublicRecorderRegistry metricRegistry,
      SessionPoolInfo poolInfo,
      MethodInfo methodInfo,
      Deadline deadline) {
    this(metricRegistry, poolInfo, methodInfo, deadline, false);
  }

  public VRpcTracerImpl(
      PublicRecorderRegistry metricRegistry,
      SessionPoolInfo poolInfo,
      MethodInfo methodInfo,
      Deadline deadline,
      boolean enableCustomMetric) {
    this(
        metricRegistry,
        poolInfo,
        methodInfo,
        new MetricAttributes()
            .with(MetricAttributes.CLIENT, poolInfo.getClientInfo())
            .with(MetricAttributes.METHOD, methodInfo)
            .with(MetricAttributes.TABLE, poolInfo.getName()),
        metricRegistry instanceof InternalRecorderRegistry
            ? new MetricAttributes()
                .with(MetricAttributes.SESSION_POOL, poolInfo)
                .with(MetricAttributes.METHOD, methodInfo)
            : null,
        deadline,
        enableCustomMetric);
  }

  public VRpcTracerImpl(
      PublicRecorderRegistry metricRegistry,
      SessionPoolInfo poolInfo,
      MethodInfo methodInfo,
      MetricAttributes tableAttrs,
      @Nullable MetricAttributes transportAttrs,
      Deadline deadline,
      boolean enableCustomMetric) {
    this.metricRegistry = metricRegistry;
    this.internalMetricRegistry =
        metricRegistry instanceof InternalRecorderRegistry
            ? (InternalRecorderRegistry) metricRegistry
            : null;
    this.poolInfo = poolInfo;
    this.methodInfo = methodInfo;
    this.tableAttrs = tableAttrs;
    this.transportAttrs = transportAttrs;
    this.originalDeadline = deadline;
    this.enableCustomMetric = enableCustomMetric;
  }

  @Override
  public void onOperationStart() {}

  @Override
  public void onAttemptStart(Object req) {
    if (!attemptTimer.isRunning()) {
      attemptTimer.reset().start();
    }
    if (!clientBlockingTimer.isRunning()) {
      clientBlockingTimer.reset().start();
    }
    remainingDeadline = originalDeadline.timeRemaining(TimeUnit.MILLISECONDS);
    numAttempts++;
  }

  @Override
  public void onRequestSent(PeerInfo peerInfo) {
    this.lastPeerInfo = peerInfo;
    if (clientBlockingTimer.isRunning()) {
      clientBlockingTimer.stop();
    }
  }

  @Override
  public void onResponseReceived() {
    if (firstResponsePerOpTimer.isRunning()) {
      firstResponsePerOpTimer.stop();
    }
  }

  @Override
  public void recordApplicationBlockingLatencies(Duration elapsed) {
    applicationBlockingNanos += elapsed.toNanos();
  }

  @Override
  public void onAttemptFinish(VRpcResult result) {
    attemptTimer.stop();

    ClusterInformation clusterInfo = result.getClusterInfo();
    MetricAttributes clusterAttrs = tableAttrs.with(MetricAttributes.CLUSTER, clusterInfo);
    lastClusterAttrs = clusterAttrs;
    Status.Code code = result.getStatus().getCode();
    MetricAttributes statusAttrs = clusterAttrs.with(MetricAttributes.STATUS, code);
    MetricAttributes statusStreamingAttrs =
        statusAttrs.with(MetricAttributes.STREAMING, methodInfo.getStreaming());

    long attemptLatencyNanos = attemptTimer.elapsed(TimeUnit.NANOSECONDS);
    long clientBlockingNanos = clientBlockingTimer.elapsed(TimeUnit.NANOSECONDS);

    metricRegistry.attemptLatency.record(statusStreamingAttrs.get(), attemptLatencyNanos);

    if (internalMetricRegistry != null) {
      TransportInfo transportInfo = TransportInfo.from(lastPeerInfo);
      internalMetricRegistry.attemptLatency2.record(
          statusStreamingAttrs.with(MetricAttributes.TRANSPORT, transportInfo).get(),
          attemptLatencyNanos);

      if (enableCustomMetric) {
        internalMetricRegistry.customAttemptLatency.record(
            poolInfo.getClientInfo(),
            poolInfo.getName(),
            lastPeerInfo,
            clusterInfo,
            methodInfo,
            code,
            Duration.ofNanos(attemptLatencyNanos));
      }

      internalMetricRegistry.remainingDeadline.record(
          statusStreamingAttrs.get(), TimeUnit.MILLISECONDS.toNanos(remainingDeadline));

      internalMetricRegistry.transportLatency.record(
          transportAttrs.with(MetricAttributes.SESSION_TRANSPORT, transportInfo).get(),
          attemptLatencyNanos - result.getBackendLatency().toNanos());
    }

    // TODO: what should be server latency?
    //    metricRegistry.serverLatency.record(
    //        poolInfo, methodInfo, clusterInfo, result.getStatus(), result.getServerLatency());

    // If the result state is not SERVER_RESULT that means the vrpc failed before
    // reaching the AFE and we increment the connectivity error counter.
    metricRegistry.connectivityErrorCount.record(
        statusAttrs.get(), (result.getState() != State.SERVER_RESULT) ? 1 : 0);

    metricRegistry.clientBlockingLatency.record(clusterAttrs.get(), clientBlockingNanos);
  }

  @Override
  public void onOperationFinish(VRpcResult result) {
    MetricAttributes clusterAttrs =
        lastClusterAttrs != null
            ? lastClusterAttrs
            : tableAttrs.with(MetricAttributes.CLUSTER, null);
    MetricAttributes statusAttrs =
        clusterAttrs.with(MetricAttributes.STATUS, result.getStatus().getCode());

    metricRegistry.operationLatency.record(
        statusAttrs.with(MetricAttributes.STREAMING, methodInfo.getStreaming()).get(),
        operationTimer.elapsed(TimeUnit.NANOSECONDS));
    metricRegistry.applicationBlockingLatency.record(clusterAttrs.get(), applicationBlockingNanos);
    metricRegistry.firstResponseLantency.record(
        statusAttrs.get(), firstResponsePerOpTimer.elapsed(TimeUnit.NANOSECONDS));
    metricRegistry.retryCount.record(statusAttrs.get(), numAttempts - 1);
  }
}

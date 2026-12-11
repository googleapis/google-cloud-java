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
import com.google.cloud.bigtable.data.v2.internal.channels.SessionStream;
import com.google.cloud.bigtable.data.v2.internal.csm.MetricRegistry.RecorderRegistry;
import com.google.cloud.bigtable.data.v2.internal.csm.attributes.MethodInfo;
import com.google.cloud.bigtable.data.v2.internal.csm.attributes.TransportInfo;
import com.google.cloud.bigtable.data.v2.internal.csm.metrics.MetricAttributes;
import com.google.cloud.bigtable.data.v2.internal.csm.metrics.MetricAttributes.ClusterAttributes;
import com.google.cloud.bigtable.data.v2.internal.csm.metrics.MetricAttributes.SessionTransportAttributes;
import com.google.cloud.bigtable.data.v2.internal.csm.metrics.MetricAttributes.TableAttributes;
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
  private final RecorderRegistry metricRegistry;
  private final SessionPoolInfo poolInfo;
  private final MethodInfo methodInfo;
  private final TableAttributes tableAttrs;
  private final SessionTransportAttributes transportAttrs;
  private final Deadline originalDeadline;

  private final Stopwatch attemptTimer = Stopwatch.createStarted(); // per attempt
  private final Stopwatch operationTimer = Stopwatch.createStarted(); // per operation
  private final Stopwatch clientBlockingTimer = Stopwatch.createStarted(); // per attempt
  private final Stopwatch firstResponsePerOpTimer = Stopwatch.createStarted(); // per operation
  private Duration applicationBlockingLatency = Duration.ZERO; // per operation
  private long remainingDeadline; // per attempt

  private final Stopwatch applicationBlockingTimer = Stopwatch.createUnstarted();
  @Nullable private ClusterAttributes lastClusterAttrs;
  private TransportInfo lastTransportInfo = SessionStream.DISCONNECTED_TRANSPORT_INFO;
  private long lastAfeId = 0L;

  private int numAttempts = 0;

  private final boolean enableCustomMetric;

  public VRpcTracerImpl(
      RecorderRegistry metricRegistry,
      SessionPoolInfo poolInfo,
      MethodInfo methodInfo,
      Deadline deadline) {
    this(metricRegistry, poolInfo, methodInfo, deadline, false);
  }

  public VRpcTracerImpl(
      RecorderRegistry metricRegistry,
      SessionPoolInfo poolInfo,
      MethodInfo methodInfo,
      Deadline deadline,
      boolean enableCustomMetric) {
    this(
        metricRegistry,
        poolInfo,
        methodInfo,
        MetricAttributes.forTable(poolInfo.getClientInfo(), methodInfo, poolInfo.getName()),
        MetricAttributes.forSessionTransport(poolInfo, methodInfo),
        deadline,
        enableCustomMetric);
  }

  public VRpcTracerImpl(
      RecorderRegistry metricRegistry,
      SessionPoolInfo poolInfo,
      MethodInfo methodInfo,
      TableAttributes tableAttrs,
      SessionTransportAttributes transportAttrs,
      Deadline deadline,
      boolean enableCustomMetric) {
    this.metricRegistry = metricRegistry;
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
  public void onRequestSent(TransportInfo transportInfo, long afeId) {
    this.lastTransportInfo = transportInfo;
    this.lastAfeId = afeId;
    if (clientBlockingTimer.isRunning()) {
      clientBlockingTimer.stop();
    }
  }

  @Override
  public void onResponseReceived() {
    if (firstResponsePerOpTimer.isRunning()) {
      firstResponsePerOpTimer.stop();
    }
    if (!applicationBlockingTimer.isRunning()) {
      applicationBlockingTimer.reset().start();
    }
  }

  @Override
  public void recordApplicationBlockingLatencies(Duration elapsed) {
    applicationBlockingLatency = applicationBlockingLatency.plus(elapsed);
  }

  @Override
  public void onAttemptFinish(VRpcResult result) {
    attemptTimer.stop();

    ClusterInformation clusterInfo = result.getClusterInfo();
    ClusterAttributes clusterAttrs = tableAttrs.forCluster(clusterInfo);
    lastClusterAttrs = clusterAttrs;
    Status.Code code = result.getStatus().getCode();

    long attemptLatencyNanos = attemptTimer.elapsed(TimeUnit.NANOSECONDS);
    long clientBlockingNanos = clientBlockingTimer.elapsed(TimeUnit.NANOSECONDS);

    metricRegistry.attemptLatency.record(clusterAttrs.statusStreaming(code), attemptLatencyNanos);
    metricRegistry.attemptLatency2.record(
        clusterAttrs.forTransport(lastTransportInfo).status(code), attemptLatencyNanos);

    if (enableCustomMetric) {
      metricRegistry.customAttemptLatency.record(
          poolInfo.getClientInfo(),
          poolInfo.getName(),
          lastAfeId,
          clusterInfo,
          methodInfo,
          code,
          Duration.ofNanos(attemptLatencyNanos));
    }

    // TODO: what should be server latency?
    //    metricRegistry.serverLatency.record(
    //        poolInfo, methodInfo, clusterInfo, result.getStatus(), result.getServerLatency());

    // If the result state is not SERVER_RESULT that means the vrpc failed before
    // reaching the AFE and we increment the connectivity error counter.
    metricRegistry.connectivityErrorCount.record(
        clusterAttrs.status(code), (result.getState() != State.SERVER_RESULT) ? 1 : 0);

    metricRegistry.clientBlockingLatency.record(clusterAttrs.base(), clientBlockingNanos);

    metricRegistry.remainingDeadline.record(
        clusterAttrs.statusStreaming(code), TimeUnit.MILLISECONDS.toNanos(remainingDeadline));

    metricRegistry.transportLatency.record(
        transportAttrs.forTransport(lastTransportInfo),
        attemptLatencyNanos - result.getBackendLatency().toNanos());
  }

  @Override
  public void onOperationFinish(VRpcResult result) {
    ClusterAttributes clusterAttrs =
        lastClusterAttrs != null
            ? lastClusterAttrs
            : tableAttrs.forCluster(VRpcResult.UNKNOWN_CLUSTER);
    Status.Code code = result.getStatus().getCode();

    metricRegistry.operationLatency.record(
        clusterAttrs.statusStreaming(code), operationTimer.elapsed(TimeUnit.NANOSECONDS));
    metricRegistry.applicationBlockingLatency.record(
        clusterAttrs.base(), applicationBlockingLatency.toNanos());
    metricRegistry.firstResponseLantency.record(
        clusterAttrs.status(code), firstResponsePerOpTimer.elapsed(TimeUnit.NANOSECONDS));
    metricRegistry.retryCount.record(clusterAttrs.status(code), numAttempts - 1);
  }
}

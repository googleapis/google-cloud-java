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
import com.google.cloud.bigtable.data.v2.internal.csm.attributes.ClientInfo;
import com.google.cloud.bigtable.data.v2.internal.csm.attributes.MethodInfo;
import com.google.cloud.bigtable.data.v2.internal.csm.attributes.Util;
import com.google.cloud.bigtable.data.v2.internal.csm.metrics.MetricAttributesCache;
import com.google.cloud.bigtable.data.v2.internal.middleware.VRpc.VRpcResult;
import com.google.cloud.bigtable.data.v2.internal.middleware.VRpc.VRpcResult.State;
import com.google.cloud.bigtable.data.v2.internal.session.SessionPoolInfo;
import com.google.common.base.Stopwatch;
import io.grpc.Deadline;
import io.grpc.Status;
import io.opentelemetry.api.common.Attributes;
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
  private static final ClusterInformation UNKNOWN_CLUSTER =
      ClusterInformation.newBuilder().setZoneId("global").setClusterId("<unspecified>").build();

  private final PublicRecorderRegistry metricRegistry;
  @Nullable private final InternalRecorderRegistry internalMetricRegistry;
  private final SessionPoolInfo poolInfo;
  private final MethodInfo methodInfo;
  private final Deadline originalDeadline;

  private final Stopwatch attemptTimer = Stopwatch.createStarted(); // per attempt
  private final Stopwatch operationTimer = Stopwatch.createStarted(); // per operation
  private final Stopwatch clientBlockingTimer = Stopwatch.createStarted(); // per attempt
  private final Stopwatch firstResponsePerOpTimer = Stopwatch.createStarted(); // per operation
  private long applicationBlockingNanos = 0L; // per operation
  private long remainingDeadline; // per attempt

  private String lastClusterId = "<unspecified>";
  private String lastZoneId = "global";
  @Nullable private Status.Code lastAttemptCode;
  @Nullable private Attributes lastBaseAttrs;
  @Nullable private Attributes lastStatusAttrs;
  @Nullable private Attributes lastStatusStreamingAttrs;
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
    this.metricRegistry = metricRegistry;
    this.internalMetricRegistry =
        metricRegistry instanceof InternalRecorderRegistry
            ? (InternalRecorderRegistry) metricRegistry
            : null;
    this.poolInfo = poolInfo;
    this.methodInfo = methodInfo;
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

    ClusterInformation clusterInfo =
        result.getClusterInfo() != null ? result.getClusterInfo() : UNKNOWN_CLUSTER;
    String clusterId = Util.formatClusterIdMetricLabel(clusterInfo);
    String zoneId = Util.formatZoneIdMetricLabel(clusterInfo);
    Status.Code code = result.getStatus().getCode();

    long attemptLatencyNanos = attemptTimer.elapsed(TimeUnit.NANOSECONDS);
    long clientBlockingNanos = clientBlockingTimer.elapsed(TimeUnit.NANOSECONDS);

    MetricAttributesCache attrCache = metricRegistry.getAttributesCache();
    ClientInfo clientInfo = poolInfo.getClientInfo();
    String tableId = poolInfo.getName();

    Attributes baseAttrs =
        attrCache.getTableBase(clientInfo, tableId, clusterId, zoneId, methodInfo);
    Attributes statusAttrs =
        attrCache.getTableStatus(clientInfo, tableId, clusterId, zoneId, methodInfo, code);
    Attributes statusStreamingAttrs =
        attrCache.getTableStatusStreaming(clientInfo, tableId, clusterId, zoneId, methodInfo, code);

    lastClusterId = clusterId;
    lastZoneId = zoneId;
    lastAttemptCode = code;
    lastBaseAttrs = baseAttrs;
    lastStatusAttrs = statusAttrs;
    lastStatusStreamingAttrs = statusStreamingAttrs;

    metricRegistry.attemptLatency.record(statusStreamingAttrs, attemptLatencyNanos);

    if (internalMetricRegistry != null) {
      Attributes attemptLatency2Attrs =
          attrCache.getTableStatusStreamingTransport(
              clientInfo, tableId, clusterId, zoneId, lastPeerInfo, methodInfo, code);
      internalMetricRegistry.attemptLatency2.record(attemptLatency2Attrs, attemptLatencyNanos);

      if (enableCustomMetric) {
        internalMetricRegistry.customAttemptLatency.record(
            clientInfo,
            tableId,
            lastPeerInfo,
            clusterInfo,
            methodInfo,
            code,
            Duration.ofNanos(attemptLatencyNanos));
      }

      internalMetricRegistry.remainingDeadline.record(
          statusStreamingAttrs, TimeUnit.MILLISECONDS.toNanos(remainingDeadline));

      Attributes transportAttrs = attrCache.getClientTransport(poolInfo, lastPeerInfo, methodInfo);
      internalMetricRegistry.transportLatency.record(
          transportAttrs, attemptLatencyNanos - result.getBackendLatency().toNanos());
    }

    // TODO: what should be server latency?
    //    metricRegistry.serverLatency.record(
    //        poolInfo, methodInfo, clusterInfo, result.getStatus(), result.getServerLatency());

    // If the result state is not SERVER_RESULT that means the vrpc failed before
    // reaching the AFE and we increment the connectivity error counter.
    metricRegistry.connectivityErrorCount.record(
        statusAttrs, (result.getState() != State.SERVER_RESULT) ? 1 : 0);

    metricRegistry.clientBlockingLatency.record(baseAttrs, clientBlockingNanos);
  }

  @Override
  public void onOperationFinish(VRpcResult result) {
    Status.Code code = result.getStatus().getCode();
    Attributes baseAttrs;
    Attributes statusAttrs;
    Attributes statusStreamingAttrs;
    if (lastBaseAttrs != null && code == lastAttemptCode) {
      baseAttrs = lastBaseAttrs;
      statusAttrs = lastStatusAttrs;
      statusStreamingAttrs = lastStatusStreamingAttrs;
    } else {
      MetricAttributesCache attrCache = metricRegistry.getAttributesCache();
      ClientInfo clientInfo = poolInfo.getClientInfo();
      String tableId = poolInfo.getName();
      baseAttrs =
          lastBaseAttrs != null
              ? lastBaseAttrs
              : attrCache.getTableBase(clientInfo, tableId, lastClusterId, lastZoneId, methodInfo);
      statusAttrs =
          attrCache.getTableStatus(
              clientInfo, tableId, lastClusterId, lastZoneId, methodInfo, code);
      statusStreamingAttrs =
          attrCache.getTableStatusStreaming(
              clientInfo, tableId, lastClusterId, lastZoneId, methodInfo, code);
    }

    metricRegistry.operationLatency.record(
        statusStreamingAttrs, operationTimer.elapsed(TimeUnit.NANOSECONDS));
    metricRegistry.applicationBlockingLatency.record(baseAttrs, applicationBlockingNanos);
    metricRegistry.firstResponseLantency.record(
        statusAttrs, firstResponsePerOpTimer.elapsed(TimeUnit.NANOSECONDS));
    metricRegistry.retryCount.record(statusAttrs, numAttempts - 1);
  }
}

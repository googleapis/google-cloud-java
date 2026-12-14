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
package com.google.cloud.bigtable.data.v2.internal.csm.metrics;

import static com.google.cloud.bigtable.data.v2.internal.csm.metrics.MetricAttributes.CLIENT;
import static com.google.cloud.bigtable.data.v2.internal.csm.metrics.MetricAttributes.CLUSTER;
import static com.google.cloud.bigtable.data.v2.internal.csm.metrics.MetricAttributes.METHOD;
import static com.google.cloud.bigtable.data.v2.internal.csm.metrics.MetricAttributes.SESSION_POOL;
import static com.google.cloud.bigtable.data.v2.internal.csm.metrics.MetricAttributes.SESSION_TRANSPORT;
import static com.google.cloud.bigtable.data.v2.internal.csm.metrics.MetricAttributes.STATUS;
import static com.google.cloud.bigtable.data.v2.internal.csm.metrics.MetricAttributes.STREAMING;
import static com.google.cloud.bigtable.data.v2.internal.csm.metrics.MetricAttributes.TABLE;
import static com.google.cloud.bigtable.data.v2.internal.csm.metrics.MetricAttributes.TRANSPORT;
import static com.google.common.truth.Truth.assertThat;

import com.google.bigtable.v2.ClusterInformation;
import com.google.bigtable.v2.PeerInfo;
import com.google.bigtable.v2.PeerInfo.TransportType;
import com.google.cloud.bigtable.data.v2.internal.api.InstanceName;
import com.google.cloud.bigtable.data.v2.internal.csm.attributes.ClientInfo;
import com.google.cloud.bigtable.data.v2.internal.csm.attributes.MethodInfo;
import com.google.cloud.bigtable.data.v2.internal.csm.metrics.MetricAttributes.TransportInfo;
import com.google.cloud.bigtable.data.v2.internal.session.SessionPoolInfo;
import com.google.cloud.bigtable.data.v2.internal.session.VRpcDescriptor;
import io.grpc.Status;
import io.opentelemetry.api.common.Attributes;
import io.opentelemetry.api.metrics.Meter;
import io.opentelemetry.sdk.metrics.SdkMeterProvider;
import io.opentelemetry.sdk.metrics.data.MetricData;
import io.opentelemetry.sdk.metrics.data.MetricDataType;
import io.opentelemetry.sdk.testing.exporter.InMemoryMetricReader;
import java.time.Duration;
import org.junit.jupiter.api.Test;

class MetricAttributesTest {
  private final ClientInfo clientInfo =
      ClientInfo.builder()
          .setInstanceName(InstanceName.of("test-project", "test-instance"))
          .setAppProfileId("default")
          .build();
  private final MethodInfo readRow = MethodInfo.of("Bigtable.ReadRow", false);
  private final ClusterInformation cluster =
      ClusterInformation.newBuilder().setClusterId("cluster-1").setZoneId("us-east4-a").build();
  private final PeerInfo peer =
      PeerInfo.newBuilder()
          .setApplicationFrontendId(100L)
          .setTransportType(TransportType.TRANSPORT_TYPE_SESSION_DIRECT_ACCESS)
          .setApplicationFrontendRegion("us-east4")
          .setApplicationFrontendZone("us-east4-a")
          .setApplicationFrontendSubzone("us-east4-a-1")
          .build();
  private final SessionPoolInfo poolInfo =
      SessionPoolInfo.create(clientInfo, VRpcDescriptor.TABLE_SESSION, "orders");

  private MetricAttributes clusterNode(MetricAttributes root) {
    return root.with(CLIENT, clientInfo)
        .with(METHOD, readRow)
        .with(TABLE, "orders")
        .with(CLUSTER, cluster);
  }

  @Test
  void reusesNodesAtEveryLayer() {
    MetricAttributes root = new MetricAttributes();
    TransportInfo transport = TransportInfo.from(peer);

    MetricAttributes tableLeaf =
        clusterNode(root)
            .with(STATUS, Status.Code.OK)
            .with(STREAMING, false)
            .with(TRANSPORT, transport);
    assertThat(
            clusterNode(root)
                .with(STATUS, Status.Code.OK)
                .with(STREAMING, false)
                .with(TRANSPORT, transport))
        .isSameInstanceAs(tableLeaf);

    MetricAttributes sessionLeaf =
        root.with(SESSION_POOL, poolInfo).with(METHOD, readRow).with(SESSION_TRANSPORT, transport);
    assertThat(
            root.with(SESSION_POOL, poolInfo)
                .with(METHOD, readRow)
                .with(SESSION_TRANSPORT, transport))
        .isSameInstanceAs(sessionLeaf);
  }

  @Test
  void normalizesClusterDefaultsAndExcludesAfeId() {
    MetricAttributes table =
        new MetricAttributes().with(CLIENT, clientInfo).with(METHOD, readRow).with(TABLE, "orders");
    MetricAttributes unknown = table.with(CLUSTER, null);
    assertThat(table.with(CLUSTER, ClusterInformation.getDefaultInstance()))
        .isSameInstanceAs(unknown);
    assertThat(table.with(CLUSTER, MetricAttributes.UNKNOWN_CLUSTER)).isSameInstanceAs(unknown);

    ClusterInformation partial =
        MetricAttributes.normalizeClusterInfo(
            ClusterInformation.newBuilder().setClusterId("cluster-1").build());
    assertThat(partial.getClusterId()).isEqualTo("cluster-1");
    assertThat(partial.getZoneId()).isEqualTo("global");

    assertThat(TransportInfo.from(null)).isSameInstanceAs(TransportInfo.UNKNOWN);
    assertThat(TransportInfo.from(PeerInfo.getDefaultInstance()))
        .isSameInstanceAs(TransportInfo.UNKNOWN);
    TransportInfo otherAfe =
        TransportInfo.from(peer.toBuilder().setApplicationFrontendId(999L).build());
    assertThat(TransportInfo.from(peer)).isEqualTo(otherAfe);
  }

  @Test
  void isolatesDistinctClients() {
    MetricAttributes root = new MetricAttributes();
    ClientInfo otherClient = clientInfo.toBuilder().setAppProfileId("batch").build();

    assertThat(root.with(CLIENT, clientInfo).with(METHOD, readRow).get())
        .isNotEqualTo(root.with(CLIENT, otherClient).with(METHOD, readRow).get());
  }

  @Test
  void keepsLabelsWithTheSameKeyTypeApart() {
    MetricAttributes method =
        new MetricAttributes().with(SESSION_POOL, poolInfo).with(METHOD, readRow);
    TransportInfo transport = TransportInfo.from(peer);

    Attributes sessionTransport = method.with(SESSION_TRANSPORT, transport).get();
    Attributes tableTransport = method.with(TRANSPORT, transport).get();

    assertThat(sessionTransport).isNotEqualTo(tableTransport);
    assertThat(method.with(SESSION_TRANSPORT, transport).get()).isEqualTo(sessionTransport);
    assertThat(method.with(TRANSPORT, transport).get()).isEqualTo(tableTransport);
  }

  @Test
  void sharesOneBudgetAndReturnsUncachedNodesPastIt() {
    // Client, method and table use up the whole budget.
    MetricAttributes root = new MetricAttributes(3);
    MetricAttributes table =
        root.with(CLIENT, clientInfo).with(METHOD, readRow).with(TABLE, "orders");

    MetricAttributes overflowA = table.with(CLUSTER, cluster);
    MetricAttributes overflowB = table.with(CLUSTER, cluster);
    assertThat(overflowA).isNotSameInstanceAs(overflowB);
    assertThat(overflowA.get()).isEqualTo(overflowB.get());
    assertThat(overflowA.with(STATUS, Status.Code.OK).get())
        .isEqualTo(
            new MetricAttributes()
                .with(CLIENT, clientInfo)
                .with(METHOD, readRow)
                .with(TABLE, "orders")
                .with(CLUSTER, cluster)
                .with(STATUS, Status.Code.OK)
                .get());

    // Entries cached before the budget ran out are still served from the cache.
    assertThat(root.with(CLIENT, clientInfo).with(METHOD, readRow).with(TABLE, "orders"))
        .isSameInstanceAs(table);
    // The budget is shared by the whole tree, so an unrelated branch is uncached too.
    assertThat(root.with(SESSION_POOL, poolInfo))
        .isNotSameInstanceAs(root.with(SESSION_POOL, poolInfo));
  }

  @Test
  void matchesDirectRecorderAttributesAcrossAllShapes() {
    InMemoryMetricReader reader = InMemoryMetricReader.create();
    try (SdkMeterProvider provider =
        SdkMeterProvider.builder().registerMetricReader(reader).build()) {
      Meter meter = provider.get("test");
      MetricAttributes root = new MetricAttributes();
      MetricAttributes clusterAttrs = clusterNode(root);
      MetricAttributes statusAttrs = clusterAttrs.with(STATUS, Status.Code.OK);
      MetricAttributes statusStreamingAttrs = statusAttrs.with(STREAMING, readRow.getStreaming());
      TransportInfo transport = TransportInfo.from(peer);

      new TableClientBlockingLatency()
          .newRecorder(meter)
          .record(clientInfo, "orders", readRow, cluster, Duration.ofMillis(1));
      new TableConnectivityErrorCount()
          .newRecorder(meter)
          .record(clientInfo, "orders", readRow, cluster, Status.Code.OK, 1);
      new TableAttemptLatency()
          .newRecorder(meter)
          .record(clientInfo, "orders", cluster, readRow, Status.Code.OK, Duration.ofMillis(2));
      new TableAttemptLatency2()
          .newRecorder(meter)
          .record(
              clientInfo, "orders", peer, cluster, readRow, Status.Code.OK, Duration.ofMillis(5));
      new ClientTransportLatency()
          .newRecorder(meter)
          .record(poolInfo, peer, readRow, Duration.ofMillis(3));

      assertThat(clusterAttrs.get())
          .isEqualTo(attributesByMetric(reader, TableClientBlockingLatency.NAME));
      assertThat(statusAttrs.get())
          .isEqualTo(attributesByMetric(reader, TableConnectivityErrorCount.NAME));
      assertThat(statusStreamingAttrs.get())
          .isEqualTo(attributesByMetric(reader, TableAttemptLatency.NAME));
      assertThat(statusStreamingAttrs.with(TRANSPORT, transport).get())
          .isEqualTo(attributesByMetric(reader, TableAttemptLatency2.NAME));
      assertThat(
              root.with(SESSION_POOL, poolInfo)
                  .with(METHOD, readRow)
                  .with(SESSION_TRANSPORT, transport)
                  .get())
          .isEqualTo(attributesByMetric(reader, ClientTransportLatency.NAME));
    }
  }

  private static Attributes attributesByMetric(InMemoryMetricReader reader, String name) {
    MetricData data =
        reader.collectAllMetrics().stream()
            .filter(m -> m.getName().equals(name))
            .findFirst()
            .orElseThrow(() -> new AssertionError("Missing metric " + name));
    if (data.getType() == MetricDataType.LONG_SUM) {
      return data.getLongSumData().getPoints().iterator().next().getAttributes();
    }
    return data.getHistogramData().getPoints().iterator().next().getAttributes();
  }
}

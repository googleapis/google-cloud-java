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

import static com.google.common.truth.Truth.assertThat;

import com.google.bigtable.v2.ClusterInformation;
import com.google.bigtable.v2.PeerInfo;
import com.google.bigtable.v2.PeerInfo.TransportType;
import com.google.cloud.bigtable.data.v2.internal.api.InstanceName;
import com.google.cloud.bigtable.data.v2.internal.csm.attributes.ClientInfo;
import com.google.cloud.bigtable.data.v2.internal.csm.attributes.MethodInfo;
import com.google.cloud.bigtable.data.v2.internal.csm.attributes.TransportInfo;
import com.google.cloud.bigtable.data.v2.internal.csm.metrics.MetricAttributes.ClientAttributes;
import com.google.cloud.bigtable.data.v2.internal.csm.metrics.MetricAttributes.ClusterAttributes;
import com.google.cloud.bigtable.data.v2.internal.csm.metrics.MetricAttributes.SessionTransportAttributes;
import com.google.cloud.bigtable.data.v2.internal.csm.metrics.MetricAttributes.TableAttributes;
import com.google.cloud.bigtable.data.v2.internal.session.SessionPoolInfo;
import com.google.cloud.bigtable.data.v2.internal.session.VRpcDescriptor;
import io.grpc.Status;
import io.opentelemetry.api.common.Attributes;
import io.opentelemetry.sdk.metrics.SdkMeterProvider;
import io.opentelemetry.sdk.metrics.data.MetricData;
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
  private final TransportInfo transport =
      TransportInfo.from(
          PeerInfo.newBuilder()
              .setApplicationFrontendId(100L)
              .setTransportType(TransportType.TRANSPORT_TYPE_SESSION_DIRECT_ACCESS)
              .setApplicationFrontendRegion("us-east4")
              .setApplicationFrontendZone("us-east4-a")
              .setApplicationFrontendSubzone("us-east4-a-1")
              .build());

  @Test
  void reusesInstancesAcrossLayersAndNormalizesClusterDefaults() {
    ClientAttributes clientAttrs = MetricAttributes.forClient(clientInfo);
    TableAttributes tableAttrs = clientAttrs.forMethod(readRow).forTable("orders");
    assertThat(clientAttrs.forMethod(readRow).forTable("orders")).isSameInstanceAs(tableAttrs);

    ClusterAttributes clusterAttrs = tableAttrs.forCluster(cluster);
    assertThat(tableAttrs.forCluster(cluster)).isSameInstanceAs(clusterAttrs);
    assertThat(clusterAttrs.status(Status.Code.OK))
        .isSameInstanceAs(clusterAttrs.status(Status.Code.OK));
    assertThat(clusterAttrs.statusStreaming(Status.Code.OK))
        .isSameInstanceAs(clusterAttrs.statusStreaming(Status.Code.OK));
    assertThat(clusterAttrs.forTransport(transport).status(Status.Code.OK))
        .isSameInstanceAs(clusterAttrs.forTransport(transport).status(Status.Code.OK));

    ClusterAttributes unknown = tableAttrs.forCluster(null);
    assertThat(tableAttrs.forCluster(ClusterInformation.getDefaultInstance()))
        .isSameInstanceAs(unknown);
  }

  @Test
  void returnsUncachedEntriesPastCapWithoutDroppingValues() {
    TableAttributes tableAttrs = MetricAttributes.forTable(clientInfo, readRow, "orders", 1, 1);
    ClusterAttributes first = tableAttrs.forCluster(cluster);
    ClusterInformation secondCluster =
        ClusterInformation.newBuilder().setClusterId("cluster-2").setZoneId("us-east4-b").build();

    ClusterAttributes overflowA = tableAttrs.forCluster(secondCluster);
    ClusterAttributes overflowB = tableAttrs.forCluster(secondCluster);

    assertThat(tableAttrs.forCluster(cluster)).isSameInstanceAs(first);
    assertThat(overflowA).isNotSameInstanceAs(overflowB);
    assertThat(overflowA.base()).isEqualTo(overflowB.base());
  }

  @Test
  void matchesUnpackedRecorderAttributesExactly() {
    InMemoryMetricReader directReader = InMemoryMetricReader.create();
    InMemoryMetricReader layeredReader = InMemoryMetricReader.create();
    try (SdkMeterProvider directProvider =
            SdkMeterProvider.builder().registerMetricReader(directReader).build();
        SdkMeterProvider layeredProvider =
            SdkMeterProvider.builder().registerMetricReader(layeredReader).build()) {
      SessionPoolInfo poolInfo =
          SessionPoolInfo.create(clientInfo, VRpcDescriptor.TABLE_SESSION, "orders");
      ClusterAttributes clusterAttrs =
          MetricAttributes.forTable(clientInfo, readRow, "orders").forCluster(cluster);
      SessionTransportAttributes sessionTransportAttrs =
          MetricAttributes.forSessionTransport(poolInfo, readRow);

      new TableAttemptLatency2()
          .newRecorder(directProvider.get("test"))
          .record(
              clientInfo,
              "orders",
              transport,
              cluster,
              readRow,
              Status.Code.OK,
              Duration.ofMillis(5));
      new TableAttemptLatency2()
          .newRecorder(layeredProvider.get("test"))
          .record(clusterAttrs.forTransport(transport).status(Status.Code.OK), 5_000_000L);

      new ClientTransportLatency()
          .newRecorder(directProvider.get("test"))
          .record(poolInfo, transport, readRow, Duration.ofMillis(3));
      new ClientTransportLatency()
          .newRecorder(layeredProvider.get("test"))
          .record(sessionTransportAttrs.forTransport(transport), 3_000_000L);

      assertThat(attributesByMetric(layeredReader, TableAttemptLatency2.NAME))
          .isEqualTo(attributesByMetric(directReader, TableAttemptLatency2.NAME));
      assertThat(attributesByMetric(layeredReader, ClientTransportLatency.NAME))
          .isEqualTo(attributesByMetric(directReader, ClientTransportLatency.NAME));
    }
  }

  private static Attributes attributesByMetric(InMemoryMetricReader reader, String name) {
    MetricData data =
        reader.collectAllMetrics().stream()
            .filter(m -> m.getName().equals(name))
            .findFirst()
            .orElseThrow(() -> new AssertionError("Missing metric " + name));
    return data.getHistogramData().getPoints().iterator().next().getAttributes();
  }
}

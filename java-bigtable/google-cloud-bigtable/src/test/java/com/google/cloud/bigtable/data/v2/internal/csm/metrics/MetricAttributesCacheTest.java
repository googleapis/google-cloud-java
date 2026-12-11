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
import com.google.cloud.bigtable.data.v2.internal.csm.MetricRegistry;
import com.google.cloud.bigtable.data.v2.internal.csm.MetricRegistry.InternalRecorderRegistry;
import com.google.cloud.bigtable.data.v2.internal.csm.MetricRegistry.PublicRecorderRegistry;
import com.google.cloud.bigtable.data.v2.internal.csm.attributes.ClientInfo;
import com.google.cloud.bigtable.data.v2.internal.csm.attributes.MethodInfo;
import com.google.cloud.bigtable.data.v2.internal.csm.metrics.Constants.MetricLabels;
import com.google.cloud.bigtable.data.v2.internal.csm.schema.ClientSchema;
import com.google.cloud.bigtable.data.v2.internal.csm.schema.TableSchema;
import com.google.cloud.bigtable.data.v2.internal.session.SessionPoolInfo;
import com.google.cloud.bigtable.data.v2.internal.session.VRpcDescriptor;
import io.grpc.Status;
import io.opentelemetry.api.common.Attributes;
import io.opentelemetry.sdk.metrics.SdkMeterProvider;
import io.opentelemetry.sdk.metrics.data.MetricData;
import io.opentelemetry.sdk.testing.exporter.InMemoryMetricReader;
import java.time.Duration;
import java.util.Collection;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class MetricAttributesCacheTest {

  private ClientInfo clientInfo;
  private MethodInfo readRowMethod;
  private ClusterInformation clusterInfo;
  private PeerInfo peerInfo;

  @BeforeEach
  void setUp() {
    clientInfo =
        ClientInfo.builder()
            .setInstanceName(InstanceName.of("test-project", "test-instance"))
            .setAppProfileId("default")
            .build();
    readRowMethod = MethodInfo.of("Bigtable.ReadRow", false);
    clusterInfo =
        ClusterInformation.newBuilder().setClusterId("cluster-1").setZoneId("us-east4-a").build();
    peerInfo =
        PeerInfo.newBuilder()
            .setApplicationFrontendId(1001L)
            .setApplicationFrontendRegion("us-east4")
            .setApplicationFrontendZone("us-east4-a")
            .setApplicationFrontendSubzone("us-east4-a-1")
            .setTransportType(TransportType.TRANSPORT_TYPE_SESSION_DIRECT_ACCESS)
            .build();
  }

  @Test
  void tableShapesShareSingleCacheEntryAcrossMetrics() {
    MetricAttributesCache cache = new MetricAttributesCache();
    InMemoryMetricReader reader = InMemoryMetricReader.create();
    try (SdkMeterProvider meterProvider =
        SdkMeterProvider.builder().registerMetricReader(reader).build()) {
      MetricRegistry registry = new MetricRegistry(cache);
      InternalRecorderRegistry recorder = registry.newInternalRecorderRegistry(meterProvider);

      // STATUS_STREAMING shared across 4 metrics -> 1 cache entry
      recorder.attemptLatency.record(
          clientInfo, "my-table", clusterInfo, readRowMethod, Status.Code.OK, Duration.ofMillis(1));
      recorder.operationLatency.record(
          clientInfo, "my-table", readRowMethod, clusterInfo, Status.Code.OK, Duration.ofMillis(2));
      recorder.remainingDeadline.record(
          clientInfo,
          "my-table",
          readRowMethod,
          clusterInfo,
          Status.Code.OK,
          Duration.ofMillis(10));
      recorder.serverLatency.record(
          clientInfo, "my-table", readRowMethod, clusterInfo, Status.Code.OK, Duration.ofMillis(1));
      assertThat(cache.getTableCacheSize()).isEqualTo(1);

      // STATUS shared across 3 metrics -> 1 additional cache entry
      recorder.connectivityErrorCount.record(
          clientInfo, "my-table", readRowMethod, clusterInfo, Status.Code.OK, 0);
      recorder.firstResponseLantency.record(
          clientInfo, "my-table", readRowMethod, clusterInfo, Status.Code.OK, Duration.ofMillis(1));
      recorder.retryCount.record(
          clientInfo, "my-table", readRowMethod, clusterInfo, Status.Code.OK, 0);
      assertThat(cache.getTableCacheSize()).isEqualTo(2);

      // BASE shared across 2 metrics -> 1 additional cache entry
      recorder.clientBlockingLatency.record(
          clientInfo, "my-table", readRowMethod, clusterInfo, Duration.ofMillis(1));
      recorder.applicationBlockingLatency.record(
          clientInfo, "my-table", readRowMethod, clusterInfo, Duration.ofMillis(1));
      assertThat(cache.getTableCacheSize()).isEqualTo(3);

      // STATUS_STREAMING_TRANSPORT -> 1 additional cache entry, ignoring afe_id differences
      recorder.attemptLatency2.record(
          clientInfo,
          "my-table",
          peerInfo,
          clusterInfo,
          readRowMethod,
          Status.Code.OK,
          Duration.ofMillis(1));
      PeerInfo differentAfeIdPeer = peerInfo.toBuilder().setApplicationFrontendId(9999L).build();
      Attributes first =
          cache.getTableStatusStreamingTransport(
              clientInfo, "my-table", clusterInfo, peerInfo, readRowMethod, Status.Code.OK);
      Attributes second =
          cache.getTableStatusStreamingTransport(
              clientInfo,
              "my-table",
              clusterInfo,
              differentAfeIdPeer,
              readRowMethod,
              Status.Code.OK);
      assertThat(second).isSameInstanceAs(first);
      assertThat(cache.getTableCacheSize()).isEqualTo(4);
    }
  }

  @Test
  void nullAndDefaultClusterInfoNormalizeToSameCacheEntry() {
    MetricAttributesCache cache = new MetricAttributesCache();
    ClusterInformation explicitUnknown =
        ClusterInformation.newBuilder().setClusterId("<unspecified>").setZoneId("global").build();

    Attributes fromNull = cache.getTableBase(clientInfo, "my-table", null, readRowMethod);
    Attributes fromDefault =
        cache.getTableBase(
            clientInfo, "my-table", ClusterInformation.getDefaultInstance(), readRowMethod);
    Attributes fromExplicit =
        cache.getTableBase(clientInfo, "my-table", explicitUnknown, readRowMethod);

    assertThat(fromDefault).isSameInstanceAs(fromNull);
    assertThat(fromExplicit).isSameInstanceAs(fromNull);
    assertThat(cache.getTableCacheSize()).isEqualTo(1);
  }

  @Test
  void clientInfoIsolationAcrossSharedRegistry() {
    MetricAttributesCache cache = new MetricAttributesCache();
    ClientInfo otherClientInfo =
        ClientInfo.builder()
            .setInstanceName(InstanceName.of("other-project", "other-instance"))
            .setAppProfileId("analytics")
            .build();

    Attributes attrs1 =
        cache.getTableStatusStreaming(
            clientInfo, "shared-table", clusterInfo, readRowMethod, Status.Code.OK);
    Attributes attrs2 =
        cache.getTableStatusStreaming(
            otherClientInfo, "shared-table", clusterInfo, readRowMethod, Status.Code.OK);

    assertThat(attrs1).isNotEqualTo(attrs2);
    assertThat(attrs1.get(TableSchema.BIGTABLE_PROJECT_ID_KEY)).isEqualTo("test-project");
    assertThat(attrs1.get(MetricLabels.APP_PROFILE_KEY)).isEqualTo("default");
    assertThat(attrs2.get(TableSchema.BIGTABLE_PROJECT_ID_KEY)).isEqualTo("other-project");
    assertThat(attrs2.get(MetricLabels.APP_PROFILE_KEY)).isEqualTo("analytics");

    SessionPoolInfo pool1 =
        SessionPoolInfo.create(clientInfo, VRpcDescriptor.TABLE_SESSION, "shared-table");
    SessionPoolInfo pool2 =
        SessionPoolInfo.create(otherClientInfo, VRpcDescriptor.TABLE_SESSION, "shared-table");
    Attributes transport1 = cache.getClientTransport(pool1, peerInfo, readRowMethod);
    Attributes transport2 = cache.getClientTransport(pool2, peerInfo, readRowMethod);

    assertThat(transport1).isNotEqualTo(transport2);
    assertThat(transport1.get(ClientSchema.BIGTABLE_PROJECT_ID_KEY)).isEqualTo("test-project");
    assertThat(transport2.get(ClientSchema.BIGTABLE_PROJECT_ID_KEY)).isEqualTo("other-project");
  }

  @Test
  void tableCacheCapFallsBackToUncachedWithoutDroppingMetrics() {
    MetricAttributesCache cache = new MetricAttributesCache(4, 4);
    InMemoryMetricReader reader = InMemoryMetricReader.create();
    try (SdkMeterProvider meterProvider =
        SdkMeterProvider.builder().registerMetricReader(reader).build()) {
      MetricRegistry registry = new MetricRegistry(cache);
      InternalRecorderRegistry recorder = registry.newInternalRecorderRegistry(meterProvider);

      for (int i = 0; i < 10; i++) {
        recorder.attemptLatency.record(
            clientInfo,
            "table-" + i,
            clusterInfo,
            readRowMethod,
            Status.Code.OK,
            Duration.ofMillis(1));
      }

      assertThat(cache.getTableCacheSize()).isEqualTo(4);
      assertThat(cache.isTableCacheFull()).isTrue();

      // Cached entry still returns the exact same instance; overflow entry returns a fresh one.
      Attributes hitA =
          cache.getTableStatusStreaming(
              clientInfo, "table-0", clusterInfo, readRowMethod, Status.Code.OK);
      Attributes hitB =
          cache.getTableStatusStreaming(
              clientInfo, "table-0", clusterInfo, readRowMethod, Status.Code.OK);
      assertThat(hitB).isSameInstanceAs(hitA);

      Attributes overflowA =
          cache.getTableStatusStreaming(
              clientInfo, "table-9", clusterInfo, readRowMethod, Status.Code.OK);
      Attributes overflowB =
          cache.getTableStatusStreaming(
              clientInfo, "table-9", clusterInfo, readRowMethod, Status.Code.OK);
      assertThat(overflowB).isEqualTo(overflowA);
      assertThat(overflowB).isNotSameInstanceAs(overflowA);

      // Every single table (including all 6 overflow tables) must have its datapoint recorded.
      Collection<MetricData> metrics = reader.collectAllMetrics();
      MetricData attemptLatency =
          metrics.stream()
              .filter(m -> m.getName().equals(TableAttemptLatency.NAME))
              .findFirst()
              .orElseThrow(AssertionError::new);
      Set<String> recordedTables =
          attemptLatency.getHistogramData().getPoints().stream()
              .map(p -> p.getAttributes().get(TableSchema.TABLE_ID_KEY))
              .collect(Collectors.toSet());
      assertThat(recordedTables)
          .containsExactly(
              "table-0", "table-1", "table-2", "table-3", "table-4", "table-5", "table-6",
              "table-7", "table-8", "table-9");
    }
  }

  @Test
  void transportCacheCapFallsBackToUncachedWithoutDroppingMetrics() {
    MetricAttributesCache cache = new MetricAttributesCache(4, 3);
    InMemoryMetricReader reader = InMemoryMetricReader.create();
    try (SdkMeterProvider meterProvider =
        SdkMeterProvider.builder().registerMetricReader(reader).build()) {
      MetricRegistry registry = new MetricRegistry(cache);
      InternalRecorderRegistry recorder = registry.newInternalRecorderRegistry(meterProvider);

      for (int i = 0; i < 8; i++) {
        SessionPoolInfo poolInfo =
            SessionPoolInfo.create(clientInfo, VRpcDescriptor.TABLE_SESSION, "table-" + i);
        recorder.transportLatency.record(poolInfo, peerInfo, readRowMethod, Duration.ofMillis(1));
      }

      assertThat(cache.getTransportCacheSize()).isEqualTo(3);
      assertThat(cache.isTransportCacheFull()).isTrue();

      // Varying afe_id on a cached entry still hits the same Attributes instance.
      SessionPoolInfo cachedPool =
          SessionPoolInfo.create(clientInfo, VRpcDescriptor.TABLE_SESSION, "table-0");
      PeerInfo differentAfePeer = peerInfo.toBuilder().setApplicationFrontendId(42L).build();
      assertThat(cache.getClientTransport(cachedPool, differentAfePeer, readRowMethod))
          .isSameInstanceAs(cache.getClientTransport(cachedPool, peerInfo, readRowMethod));

      Collection<MetricData> metrics = reader.collectAllMetrics();
      MetricData transportLatency =
          metrics.stream()
              .filter(m -> m.getName().equals(ClientTransportLatency.NAME))
              .findFirst()
              .orElseThrow(AssertionError::new);
      Set<String> recordedSessions =
          transportLatency.getHistogramData().getPoints().stream()
              .map(p -> p.getAttributes().get(MetricLabels.SESSION_NAME))
              .collect(Collectors.toSet());
      assertThat(recordedSessions)
          .containsExactly(
              "table-0", "table-1", "table-2", "table-3", "table-4", "table-5", "table-6",
              "table-7");
    }
  }

  @Test
  void overflowMissesDoNotAcquireWriteLockOnceFull() throws Exception {
    MetricAttributesCache cache = new MetricAttributesCache(2, 2);
    for (int i = 0; i < 2; i++) {
      cache.getTableStatusStreaming(
          clientInfo, "table-" + i, clusterInfo, readRowMethod, Status.Code.OK);
      SessionPoolInfo poolInfo =
          SessionPoolInfo.create(clientInfo, VRpcDescriptor.TABLE_SESSION, "table-" + i);
      cache.getClientTransport(poolInfo, peerInfo, readRowMethod);
    }
    assertThat(cache.isTableCacheFull()).isTrue();
    assertThat(cache.isTransportCacheFull()).isTrue();

    CountDownLatch locksHeld = new CountDownLatch(1);
    CountDownLatch releaseLocks = new CountDownLatch(1);
    ExecutorService executor = Executors.newSingleThreadExecutor();
    try {
      Future<?> lockHolder =
          executor.submit(
              () -> {
                synchronized (cache.tableCache) {
                  synchronized (cache.transportCache) {
                    locksHeld.countDown();
                    try {
                      releaseLocks.await(5, TimeUnit.SECONDS);
                    } catch (InterruptedException e) {
                      Thread.currentThread().interrupt();
                    }
                  }
                }
              });

      assertThat(locksHeld.await(5, TimeUnit.SECONDS)).isTrue();

      // While both write monitors are held on another thread, both cache hits and overflow misses
      // must complete immediately without blocking.
      Attributes tableOverflow =
          cache.getTableStatusStreaming(
              clientInfo, "overflow-table", clusterInfo, readRowMethod, Status.Code.OK);
      assertThat(tableOverflow.get(TableSchema.TABLE_ID_KEY)).isEqualTo("overflow-table");

      SessionPoolInfo overflowPool =
          SessionPoolInfo.create(clientInfo, VRpcDescriptor.TABLE_SESSION, "overflow-table");
      Attributes transportOverflow =
          cache.getClientTransport(overflowPool, peerInfo, readRowMethod);
      assertThat(transportOverflow.get(MetricLabels.SESSION_NAME)).isEqualTo("overflow-table");

      releaseLocks.countDown();
      lockHolder.get(5, TimeUnit.SECONDS);
    } finally {
      releaseLocks.countDown();
      executor.shutdownNow();
    }
  }

  @Test
  void concurrentWritesNeverExceedCap() throws Exception {
    int cap = 16;
    MetricAttributesCache cache = new MetricAttributesCache(cap, cap);
    int threads = 8;
    ExecutorService executor = Executors.newFixedThreadPool(threads);
    CountDownLatch startGate = new CountDownLatch(1);
    try {
      Future<?>[] futures = new Future<?>[threads];
      for (int t = 0; t < threads; t++) {
        final int threadId = t;
        futures[t] =
            executor.submit(
                () -> {
                  try {
                    startGate.await(5, TimeUnit.SECONDS);
                  } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return;
                  }
                  for (int i = 0; i < 100; i++) {
                    String table = "t-" + threadId + "-" + i;
                    Attributes tableAttrs =
                        cache.getTableStatusStreaming(
                            clientInfo, table, clusterInfo, readRowMethod, Status.Code.OK);
                    assertThat(tableAttrs.get(TableSchema.TABLE_ID_KEY)).isEqualTo(table);

                    SessionPoolInfo poolInfo =
                        SessionPoolInfo.create(clientInfo, VRpcDescriptor.TABLE_SESSION, table);
                    Attributes transportAttrs =
                        cache.getClientTransport(poolInfo, peerInfo, readRowMethod);
                    assertThat(transportAttrs.get(MetricLabels.SESSION_NAME)).isEqualTo(table);
                  }
                });
      }
      startGate.countDown();
      for (Future<?> f : futures) {
        f.get(10, TimeUnit.SECONDS);
      }
    } finally {
      executor.shutdownNow();
    }

    assertThat(cache.getTableCacheSize()).isEqualTo(cap);
    assertThat(cache.isTableCacheFull()).isTrue();
    assertThat(cache.getTransportCacheSize()).isEqualTo(cap);
    assertThat(cache.isTransportCacheFull()).isTrue();
  }

  @Test
  void userRecorderRegistryIsNotInternal() {
    MetricAttributesCache cache = new MetricAttributesCache();
    InMemoryMetricReader userReader = InMemoryMetricReader.create();
    try (SdkMeterProvider meterProvider =
        SdkMeterProvider.builder().registerMetricReader(userReader).build()) {
      MetricRegistry registry = new MetricRegistry(cache);
      PublicRecorderRegistry userRecorder = registry.newUserRecorderRegistry(meterProvider);

      assertThat(userRecorder).isNotInstanceOf(InternalRecorderRegistry.class);
      assertThat(userRecorder.getAttributesCache()).isSameInstanceAs(cache);
    }
  }
}

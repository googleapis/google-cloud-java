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
import com.google.cloud.bigtable.data.v2.internal.csm.metrics.Constants.MetricLabels;
import com.google.cloud.bigtable.data.v2.internal.csm.schema.ClientSchema;
import com.google.cloud.bigtable.data.v2.internal.csm.schema.TableSchema;
import com.google.cloud.bigtable.data.v2.internal.session.SessionPoolInfo;
import com.google.cloud.bigtable.data.v2.internal.session.VRpcDescriptor;
import io.grpc.Status;
import io.opentelemetry.api.common.Attributes;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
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
  void tableShapesReuseCachedInstancesAndIgnoreAfeId() {
    MetricAttributesCache cache = new MetricAttributesCache();

    Attributes base1 = cache.getTableBase(clientInfo, "my-table", clusterInfo, readRowMethod);
    Attributes base2 = cache.getTableBase(clientInfo, "my-table", clusterInfo, readRowMethod);
    assertThat(base2).isSameInstanceAs(base1);
    assertThat(cache.getTableCacheSize()).isEqualTo(1);

    Attributes status1 =
        cache.getTableStatus(clientInfo, "my-table", clusterInfo, readRowMethod, Status.Code.OK);
    Attributes status2 =
        cache.getTableStatus(clientInfo, "my-table", clusterInfo, readRowMethod, Status.Code.OK);
    assertThat(status2).isSameInstanceAs(status1);
    assertThat(status1.get(MetricLabels.STATUS_KEY)).isEqualTo("OK");
    assertThat(cache.getTableCacheSize()).isEqualTo(2);

    Attributes streaming1 =
        cache.getTableStatusStreaming(
            clientInfo, "my-table", clusterInfo, readRowMethod, Status.Code.OK);
    Attributes streaming2 =
        cache.getTableStatusStreaming(
            clientInfo, "my-table", clusterInfo, readRowMethod, Status.Code.OK);
    assertThat(streaming2).isSameInstanceAs(streaming1);
    assertThat(streaming1.get(MetricLabels.STREAMING_KEY)).isFalse();
    assertThat(cache.getTableCacheSize()).isEqualTo(3);

    PeerInfo differentAfeIdPeer = peerInfo.toBuilder().setApplicationFrontendId(9999L).build();
    Attributes transport1 =
        cache.getTableStatusStreamingTransport(
            clientInfo, "my-table", clusterInfo, peerInfo, readRowMethod, Status.Code.OK);
    Attributes transport2 =
        cache.getTableStatusStreamingTransport(
            clientInfo, "my-table", clusterInfo, differentAfeIdPeer, readRowMethod, Status.Code.OK);
    assertThat(transport2).isSameInstanceAs(transport1);
    assertThat(transport1.get(MetricLabels.TRANSPORT_SUBZONE)).isEqualTo("us-east4-a-1");
    assertThat(cache.getTableCacheSize()).isEqualTo(4);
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
  void tableCacheCapFallsBackToUncached() {
    MetricAttributesCache cache = new MetricAttributesCache(4, 4);

    for (int i = 0; i < 10; i++) {
      Attributes attrs =
          cache.getTableStatusStreaming(
              clientInfo, "table-" + i, clusterInfo, readRowMethod, Status.Code.OK);
      assertThat(attrs.get(TableSchema.TABLE_ID_KEY)).isEqualTo("table-" + i);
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
  }

  @Test
  void transportCacheCapFallsBackToUncached() {
    MetricAttributesCache cache = new MetricAttributesCache(4, 3);

    for (int i = 0; i < 8; i++) {
      SessionPoolInfo poolInfo =
          SessionPoolInfo.create(clientInfo, VRpcDescriptor.TABLE_SESSION, "table-" + i);
      Attributes attrs = cache.getClientTransport(poolInfo, peerInfo, readRowMethod);
      assertThat(attrs.get(MetricLabels.SESSION_NAME)).isEqualTo("table-" + i);
    }

    assertThat(cache.getTransportCacheSize()).isEqualTo(3);
    assertThat(cache.isTransportCacheFull()).isTrue();

    // Varying afe_id on a cached entry still hits the same Attributes instance.
    SessionPoolInfo cachedPool =
        SessionPoolInfo.create(clientInfo, VRpcDescriptor.TABLE_SESSION, "table-0");
    PeerInfo differentAfePeer = peerInfo.toBuilder().setApplicationFrontendId(42L).build();
    assertThat(cache.getClientTransport(cachedPool, differentAfePeer, readRowMethod))
        .isSameInstanceAs(cache.getClientTransport(cachedPool, peerInfo, readRowMethod));

    SessionPoolInfo overflowPool =
        SessionPoolInfo.create(clientInfo, VRpcDescriptor.TABLE_SESSION, "table-7");
    Attributes overflowA = cache.getClientTransport(overflowPool, peerInfo, readRowMethod);
    Attributes overflowB = cache.getClientTransport(overflowPool, peerInfo, readRowMethod);
    assertThat(overflowB).isEqualTo(overflowA);
    assertThat(overflowB).isNotSameInstanceAs(overflowA);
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

      // While both write monitors are held on another thread, overflow misses must complete
      // immediately without blocking.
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
}

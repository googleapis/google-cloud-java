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
package com.google.cloud.bigtable.data.v2.internal.csm.attributes;

import static com.google.common.truth.Truth.assertThat;

import com.google.bigtable.v2.ClusterInformation;
import com.google.bigtable.v2.PeerInfo;
import com.google.bigtable.v2.PeerInfo.TransportType;
import org.junit.jupiter.api.Test;

class TransportAndClusterInfoTest {

  @Test
  void transportInfoNormalizesNullAndDefaultToUnknownSingleton() {
    assertThat(TransportInfo.from(null)).isSameInstanceAs(TransportInfo.UNKNOWN);
    assertThat(TransportInfo.from(PeerInfo.getDefaultInstance()))
        .isSameInstanceAs(TransportInfo.UNKNOWN);
    assertThat(TransportInfo.UNKNOWN.getType()).isEqualTo("unknown");
    assertThat(TransportInfo.UNKNOWN.getRegion()).isEmpty();
    assertThat(TransportInfo.UNKNOWN.getZone()).isEmpty();
    assertThat(TransportInfo.UNKNOWN.getSubzone()).isEmpty();
  }

  @Test
  void transportInfoExcludesAfeIdFromEquality() {
    PeerInfo base =
        PeerInfo.newBuilder()
            .setTransportType(TransportType.TRANSPORT_TYPE_SESSION_DIRECT_ACCESS)
            .setApplicationFrontendRegion("us-east4")
            .setApplicationFrontendZone("us-east4-a")
            .setApplicationFrontendSubzone("us-east4-a-1")
            .build();
    TransportInfo first = TransportInfo.from(base.toBuilder().setApplicationFrontendId(1L).build());
    TransportInfo second =
        TransportInfo.from(base.toBuilder().setApplicationFrontendId(2L).build());

    assertThat(first).isEqualTo(second);
    assertThat(first.hashCode()).isEqualTo(second.hashCode());
    assertThat(first.getType()).isEqualTo("session_directpath");
    assertThat(first.getSubzone()).isEqualTo("us-east4-a-1");
  }

  @Test
  void clusterInfoNormalizesNullAndEmptyFieldsToUnknownDefaults() {
    assertThat(ClusterInfo.from(null)).isSameInstanceAs(ClusterInfo.UNKNOWN);
    assertThat(ClusterInfo.from(ClusterInformation.getDefaultInstance()))
        .isSameInstanceAs(ClusterInfo.UNKNOWN);
    assertThat(ClusterInfo.UNKNOWN.getClusterId()).isEqualTo("<unspecified>");
    assertThat(ClusterInfo.UNKNOWN.getZoneId()).isEqualTo("global");

    ClusterInfo partial =
        ClusterInfo.from(ClusterInformation.newBuilder().setClusterId("c1").build());
    assertThat(partial).isEqualTo(ClusterInfo.of("c1", "global"));
  }
}

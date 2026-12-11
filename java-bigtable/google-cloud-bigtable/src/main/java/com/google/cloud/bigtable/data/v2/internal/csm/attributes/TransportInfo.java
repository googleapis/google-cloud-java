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

import com.google.auto.value.AutoValue;
import com.google.bigtable.v2.PeerInfo;
import javax.annotation.Nullable;

/** Normalized, low-cardinality transport topology extracted from {@link PeerInfo} without afeId. */
@AutoValue
public abstract class TransportInfo {
  public static final TransportInfo UNKNOWN = new AutoValue_TransportInfo("unknown", "", "", "");

  public abstract String getType();

  public abstract String getRegion();

  public abstract String getZone();

  public abstract String getSubzone();

  public static TransportInfo from(@Nullable PeerInfo peerInfo) {
    if (peerInfo == null) {
      return UNKNOWN;
    }
    String type = Util.formatTransportType(peerInfo);
    String region = Util.formatTransportRegion(peerInfo);
    String zone = Util.formatTransportZone(peerInfo);
    String subzone = Util.formatTransportSubzone(peerInfo);
    if (UNKNOWN.getType().equals(type) && region.isEmpty() && zone.isEmpty() && subzone.isEmpty()) {
      return UNKNOWN;
    }
    return new AutoValue_TransportInfo(type, region, zone, subzone);
  }
}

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
import com.google.bigtable.v2.ClusterInformation;
import javax.annotation.Nullable;

/** Normalized cluster and zone metric labels extracted from {@link ClusterInformation}. */
@AutoValue
public abstract class ClusterInfo {
  public static final ClusterInfo UNKNOWN = new AutoValue_ClusterInfo("<unspecified>", "global");

  public abstract String getClusterId();

  public abstract String getZoneId();

  public static ClusterInfo of(String clusterId, String zoneId) {
    return new AutoValue_ClusterInfo(clusterId, zoneId);
  }

  public static ClusterInfo from(@Nullable ClusterInformation clusterInfo) {
    if (clusterInfo == null) {
      return UNKNOWN;
    }
    String clusterId = Util.formatClusterIdMetricLabel(clusterInfo);
    String zoneId = Util.formatZoneIdMetricLabel(clusterInfo);
    if (UNKNOWN.getClusterId().equals(clusterId) && UNKNOWN.getZoneId().equals(zoneId)) {
      return UNKNOWN;
    }
    return new AutoValue_ClusterInfo(clusterId, zoneId);
  }
}

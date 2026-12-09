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

import com.google.bigtable.v2.ClusterInformation;
import com.google.cloud.bigtable.data.v2.internal.csm.attributes.ClientInfo;
import com.google.cloud.bigtable.data.v2.internal.csm.attributes.EnvInfo;
import com.google.cloud.bigtable.data.v2.internal.csm.attributes.MethodInfo;
import com.google.cloud.bigtable.data.v2.internal.csm.metrics.Constants.MetricLabels;
import com.google.cloud.bigtable.data.v2.internal.csm.metrics.Constants.Units;
import com.google.cloud.bigtable.data.v2.internal.csm.schema.TableSchema;
import com.google.common.collect.ImmutableMap;
import io.grpc.Status;
import io.opentelemetry.api.common.Attributes;
import io.opentelemetry.api.metrics.LongCounter;
import io.opentelemetry.api.metrics.Meter;
import javax.annotation.Nullable;

public class TableConnectivityErrorCount extends MetricWrapper<TableSchema> {
  public static final String NAME =
      "bigtable.googleapis.com/internal/client/connectivity_error_count";

  public TableConnectivityErrorCount() {
    super(TableSchema.INSTANCE, NAME);
  }

  @Override
  public ImmutableMap<String, String> extractMetricLabels(
      Attributes metricAttrs, EnvInfo envInfo, ClientInfo clientInfo) {
    return ImmutableMap.<String, String>builder()
        .putAll(super.extractMetricLabels(metricAttrs, envInfo, clientInfo))
        .put(MetricLabels.CLIENT_UID.getKey(), envInfo.getUid())
        .build();
  }

  public Recorder newRecorder(Meter meter) {
    return newRecorder(meter, new MetricAttributesCache());
  }

  public Recorder newRecorder(Meter meter, MetricAttributesCache attrCache) {
    return new Recorder(meter, attrCache);
  }

  public class Recorder {
    private final LongCounter instrument;
    private final MetricAttributesCache attrCache;

    private Recorder(Meter meter, MetricAttributesCache attrCache) {
      this.attrCache = attrCache;
      instrument =
          meter
              .counterBuilder(NAME)
              .setDescription(
                  "Number of requests that failed to reach the Google datacenter. (Requests without"
                      + " google response headers)")
              .setUnit(Units.COUNT)
              .build();
    }

    public void record(
        ClientInfo clientInfo,
        String tableId,
        MethodInfo methodInfo,
        @Nullable ClusterInformation clusterInfo,
        Status.Code code,
        long count) {
      Attributes attributes =
          attrCache.getTableStatus(clientInfo, tableId, clusterInfo, methodInfo, code);
      instrument.add(count, attributes);
    }

    public void record(Attributes attributes, long count) {
      instrument.add(count, attributes);
    }
  }
}

/*
 * Copyright 2024 Google LLC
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
package com.google.cloud.bigtable.data.v2.stub.metrics;

import com.google.cloud.bigtable.data.v2.internal.csm.attributes.Util;
import com.google.cloud.bigtable.data.v2.internal.csm.tracers.DirectPathCompatibleTracer;
import com.google.cloud.bigtable.data.v2.internal.dp.DirectAccessInvestigator;
import com.google.common.base.MoreObjects;

/**
 * A {@link MetricsProvider} that disables caller-owned <a
 * href="https://cloud.google.com/bigtable/docs/client-side-metrics">client-side metrics</a> export
 * (for example, to override a previously configured {@link CustomOpenTelemetryMetricsProvider} when
 * using {@link com.google.cloud.bigtable.data.v2.BigtableDataSettings#toBuilder()}).
 *
 * <p>Setting {@link
 * com.google.cloud.bigtable.data.v2.BigtableDataSettings.Builder#setMetricsProvider(MetricsProvider)}
 * or {@link
 * com.google.cloud.bigtable.data.v2.stub.EnhancedBigtableStubSettings.Builder#setMetricsProvider(MetricsProvider)}
 * to {@link NoopMetricsProvider#INSTANCE} does <strong>not</strong> disable built-in Cloud
 * Monitoring export ({@code bigtable.googleapis.com/internal/client/*}). To disable built-in Cloud
 * Monitoring export, call {@link
 * com.google.cloud.bigtable.data.v2.BigtableDataSettings.Builder#disableInternalMetrics()} or
 * {@link
 * com.google.cloud.bigtable.data.v2.stub.EnhancedBigtableStubSettings.Builder#disableInternalMetrics()}.
 */
public final class NoopMetricsProvider implements MetricsProvider {

  public static NoopMetricsProvider INSTANCE = new NoopMetricsProvider();

  private NoopMetricsProvider() {}

  @Override
  public String toString() {
    return MoreObjects.toStringHelper(this).toString();
  }

  /** A no-op implementation of {@link DirectPathCompatibleTracer}. */
  public static final class NoopDirectPathCompatibleTracer implements DirectPathCompatibleTracer {

    public static final NoopDirectPathCompatibleTracer INSTANCE =
        new NoopDirectPathCompatibleTracer();

    private NoopDirectPathCompatibleTracer() {}

    @Override
    public void recordSuccess(Util.IpProtocol ipProtocol) {
      // No-op
    }

    @Override
    public void recordFailure(DirectAccessInvestigator.FailureReason reason) {
      // No-op
    }
  }
}

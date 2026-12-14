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

/**
 * The default {@link MetricsProvider}: no caller-owned OpenTelemetry destination is configured.
 *
 * <p>This is the default setting for {@link
 * com.google.cloud.bigtable.data.v2.BigtableDataSettings.Builder#setMetricsProvider(MetricsProvider)}
 * and {@link
 * com.google.cloud.bigtable.data.v2.stub.EnhancedBigtableStubSettings.Builder#setMetricsProvider(MetricsProvider)}.
 * To export client-side metrics to a caller-owned OpenTelemetry instance, configure {@link
 * CustomOpenTelemetryMetricsProvider}.
 *
 * <p>Built-in Cloud Monitoring export ({@code bigtable.googleapis.com/internal/client/*}) is
 * enabled by default and controlled separately by {@link
 * com.google.cloud.bigtable.data.v2.BigtableDataSettings.Builder#disableInternalMetrics()} and
 * {@link
 * com.google.cloud.bigtable.data.v2.stub.EnhancedBigtableStubSettings.Builder#disableInternalMetrics()};
 * this provider does not control built-in Cloud Monitoring export.
 */
public final class DefaultMetricsProvider implements MetricsProvider {

  public static DefaultMetricsProvider INSTANCE = new DefaultMetricsProvider();

  private DefaultMetricsProvider() {}

  @Override
  public String toString() {
    return "DefaultMetricsProvider";
  }
}

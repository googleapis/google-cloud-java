/*
 * Copyright 2026 Google LLC
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *       http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.google.cloud.storage;

import static com.google.common.truth.Truth.assertThat;

import com.google.api.core.ApiClock;
import com.google.api.core.CurrentMillisClock;
import com.google.api.core.NanoClock;
import com.google.auth.Credentials;
import com.google.auth.oauth2.AccessToken;
import com.google.auth.oauth2.GoogleCredentials;
import com.google.common.collect.ImmutableList;
import io.opentelemetry.api.common.AttributeKey;
import io.opentelemetry.api.common.Attributes;
import io.opentelemetry.sdk.common.CompletableResultCode;
import io.opentelemetry.sdk.metrics.Aggregation;
import io.opentelemetry.sdk.metrics.InstrumentType;
import io.opentelemetry.sdk.metrics.SdkMeterProvider;
import io.opentelemetry.sdk.metrics.SdkMeterProviderBuilder;
import io.opentelemetry.sdk.metrics.data.AggregationTemporality;
import io.opentelemetry.sdk.metrics.data.HistogramPointData;
import io.opentelemetry.sdk.metrics.data.MetricData;
import io.opentelemetry.sdk.metrics.export.CollectionRegistration;
import io.opentelemetry.sdk.metrics.export.MetricReader;
import io.opentelemetry.sdk.testing.exporter.InMemoryMetricReader;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.junit.Before;
import org.junit.Test;

public final class StorageClientMetricsTest {

  private static final List<Function<StorageClientMetrics, Object>> STANDARD_INSTRUMENTS =
      ImmutableList.of(
          StorageClientMetrics::getRpcClientCallDuration,
          StorageClientMetrics::getHttpClientRequestDuration,
          StorageClientMetrics::getGcpClientRequestDuration,
          StorageClientMetrics::getOperations,
          StorageClientMetrics::getAttempts,
          StorageClientMetrics::getRetries,
          StorageClientMetrics::getErrors,
          StorageClientMetrics::getTtfb,
          StorageClientMetrics::getRequestBodySize,
          StorageClientMetrics::getResponseBodySize,
          StorageClientMetrics::getServerUnreached);

  private static final List<Function<StorageClientMetrics, Object>> DEBUG_INSTRUMENTS =
      ImmutableList.of(
          StorageClientMetrics::getRequestActive,
          StorageClientMetrics::getServerDuration,
          StorageClientMetrics::getStallDuration,
          StorageClientMetrics::getNetworkIo,
          StorageClientMetrics::getCredentialRefreshDuration);

  private InMemoryMetricReader reader;

  @Before
  public void setUp() {
    reader = InMemoryMetricReader.create();
  }

  @Test
  public void standardMetrics_initializedWithoutDebug() {
    SdkMeterProvider provider = SdkMeterProvider.builder().registerMetricReader(reader).build();

    StorageClientMetrics metrics = StorageClientMetrics.create(provider, true, false);

    assertInstruments(metrics, STANDARD_INSTRUMENTS, /* isNull= */ false);

    assertThat(metrics.getClientAttributes()).isNotNull();
    assertThat(metrics.getClientAttributes().get(StorageClientMetrics.KEY_GCP_CLIENT_SERVICE))
        .isEqualTo("storage");
    assertThat(metrics.getClientAttributes().get(StorageClientMetrics.KEY_GCP_CLIENT_VERSION))
        .isEqualTo(StorageOptions.version());
    assertThat(metrics.getClientAttributes().get(StorageClientMetrics.KEY_GCP_CLIENT_ARTIFACT))
        .isEqualTo("com.google.cloud:google-cloud-storage");

    assertInstruments(metrics, DEBUG_INSTRUMENTS, /* isNull= */ true);
  }

  @Test
  public void debugMetrics_initializedWhenEnabled() {
    SdkMeterProvider provider = SdkMeterProvider.builder().registerMetricReader(reader).build();

    StorageClientMetrics metrics = StorageClientMetrics.create(provider, true, true);

    assertInstruments(metrics, STANDARD_INSTRUMENTS, /* isNull= */ false);
    assertInstruments(metrics, DEBUG_INSTRUMENTS, /* isNull= */ false);
  }

  @Test
  public void debugOnly_standardMetricsNull() {
    SdkMeterProvider provider = SdkMeterProvider.builder().registerMetricReader(reader).build();

    StorageClientMetrics metrics = StorageClientMetrics.create(provider, false, true);

    assertInstruments(metrics, STANDARD_INSTRUMENTS, /* isNull= */ true);
    assertInstruments(metrics, DEBUG_INSTRUMENTS, /* isNull= */ false);
  }

  @Test
  public void neitherEnabled_allInstrumentsNull() {
    SdkMeterProvider provider = SdkMeterProvider.builder().registerMetricReader(reader).build();

    StorageClientMetrics metrics = StorageClientMetrics.create(provider, false, false);

    assertInstruments(metrics, STANDARD_INSTRUMENTS, /* isNull= */ true);
    assertInstruments(metrics, DEBUG_INSTRUMENTS, /* isNull= */ true);
  }

  @Test
  public void inMemoryMetricReader_verifiesViewsAndBoundaries() {
    SdkMeterProviderBuilder providerBuilder =
        SdkMeterProvider.builder().registerMetricReader(reader);
    OpenTelemetryBootstrappingUtils.registerClientViews(providerBuilder);
    SdkMeterProvider provider = providerBuilder.build();

    StorageClientMetrics metrics = StorageClientMetrics.create(provider, true, true);

    // Record data for each instrument
    metrics.getRpcClientCallDuration().record(0.123);
    metrics.getHttpClientRequestDuration().record(0.234);
    metrics.getGcpClientRequestDuration().record(0.345);
    metrics.getTtfb().record(0.045);
    metrics.getServerDuration().record(0.012);
    metrics.getStallDuration().record(0.010);
    metrics.getNetworkIo().add(1024 * 256);
    metrics.getCredentialRefreshDuration().record(0.080);

    metrics.getRequestBodySize().record(1024 * 512);
    metrics.getResponseBodySize().record(1024 * 1024);

    metrics.getOperations().add(1);
    metrics.getAttempts().add(2);
    metrics.getRetries().add(1);
    metrics.getErrors().add(1);
    metrics.getRequestActive().add(1);
    metrics.getServerUnreached().add(1);

    Collection<MetricData> collectedMetrics = reader.collectAllMetrics();
    Map<String, MetricData> metricsMap =
        collectedMetrics.stream()
            .collect(Collectors.toMap(MetricData::getName, Function.identity()));

    List<Double> expectedLatencyBoundaries =
        OpenTelemetryBootstrappingUtils.latencyHistogramBoundaries();
    List<Double> expectedSizeBoundaries = OpenTelemetryBootstrappingUtils.sizeHistogramBoundaries();

    // Verify standard latency histograms have custom latency boundaries and Cloud Monitoring names
    assertHistogramBoundaries(metricsMap, "rpc/client/call/duration", expectedLatencyBoundaries);
    assertHistogramBoundaries(
        metricsMap, "http/client/request/duration", expectedLatencyBoundaries);
    assertHistogramBoundaries(metricsMap, "request_duration", expectedLatencyBoundaries);
    assertHistogramBoundaries(metricsMap, "ttfb", expectedLatencyBoundaries);

    // Verify debug latency histograms have custom latency boundaries and Cloud Monitoring names
    assertHistogramBoundaries(metricsMap, "server_duration", expectedLatencyBoundaries);
    assertHistogramBoundaries(metricsMap, "stall_duration", expectedLatencyBoundaries);
    assertHistogramBoundaries(
        metricsMap, "auth_credential_refresh_duration", expectedLatencyBoundaries);

    // Verify size histograms have custom size boundaries and Cloud Monitoring names
    assertHistogramBoundaries(metricsMap, "request_body_size", expectedSizeBoundaries);
    assertHistogramBoundaries(metricsMap, "response_body_size", expectedSizeBoundaries);

    // Verify counter metrics and units
    assertThat(metricsMap).containsKey("operations");
    assertThat(metricsMap.get("operations").getUnit()).isEqualTo("{operation}");

    assertThat(metricsMap).containsKey("attempts");
    assertThat(metricsMap.get("attempts").getUnit()).isEqualTo("{attempt}");

    assertThat(metricsMap).containsKey("retries");
    assertThat(metricsMap.get("retries").getUnit()).isEqualTo("{retry}");

    assertThat(metricsMap).containsKey("errors");
    assertThat(metricsMap.get("errors").getUnit()).isEqualTo("{error}");

    assertThat(metricsMap).containsKey("request_active");
    assertThat(metricsMap.get("request_active").getUnit()).isEqualTo("{request}");
    assertThat(metricsMap.get("request_active").getLongSumData().isMonotonic()).isFalse();

    assertThat(metricsMap).containsKey("server_unreached");
    assertThat(metricsMap.get("server_unreached").getUnit()).isEqualTo("{request}");

    assertThat(metricsMap).containsKey("network_io");
  }

  @Test
  public void latencyHistogram_recordsSecondsScaleValuesIntoExpectedBuckets() {
    SdkMeterProviderBuilder providerBuilder =
        SdkMeterProvider.builder().registerMetricReader(reader);
    OpenTelemetryBootstrappingUtils.registerClientViews(providerBuilder);
    SdkMeterProvider provider = providerBuilder.build();

    StorageClientMetrics metrics = StorageClientMetrics.create(provider, true, false);
    metrics.getGcpClientRequestDuration().record(0.003);
    metrics.getGcpClientRequestDuration().record(1.2);
    metrics.getGcpClientRequestDuration().record(45.0);

    Collection<MetricData> collectedMetrics = reader.collectAllMetrics();
    Map<String, MetricData> metricsMap =
        collectedMetrics.stream()
            .collect(Collectors.toMap(MetricData::getName, Function.identity()));

    String metricViewName = "request_duration";
    assertThat(metricsMap).containsKey(metricViewName);

    MetricData metricData = metricsMap.get(metricViewName);
    HistogramPointData pointData = metricData.getHistogramData().getPoints().iterator().next();

    List<Double> boundaries = pointData.getBoundaries();
    List<Long> counts = pointData.getCounts();

    int index003 = findBucketIndex(boundaries, 0.003);
    int index12 = findBucketIndex(boundaries, 1.2);
    int index45 = findBucketIndex(boundaries, 45.0);

    // Verify bucket index for 0.003s is 2 (between 0.002s and 0.004s)
    assertThat(index003).isEqualTo(2);
    assertThat(boundaries.get(index003 - 1)).isEqualTo(0.002);
    assertThat(boundaries.get(index003)).isEqualTo(0.004);
    assertThat(counts.get(index003)).isEqualTo(1L);

    // Verify 1.2s lands in its expected bucket
    assertThat(boundaries.get(index12)).isEqualTo(1.2);
    assertThat(boundaries.get(index12 - 1)).isLessThan(1.2);
    assertThat(counts.get(index12)).isEqualTo(1L);

    // Verify 45.0s lands in its expected bucket
    assertThat(boundaries.get(index45)).isAtLeast(45.0);
    assertThat(boundaries.get(index45 - 1)).isLessThan(45.0);
    assertThat(counts.get(index45)).isEqualTo(1L);

    // Total count across all buckets must be 3
    long totalRecorded = counts.stream().mapToLong(Long::longValue).sum();
    assertThat(totalRecorded).isEqualTo(3L);
  }

  @Test
  public void attachClientAttributes_mergesAdditionalAttributes() {
    SdkMeterProvider provider = SdkMeterProvider.builder().registerMetricReader(reader).build();
    StorageClientMetrics metrics = StorageClientMetrics.create(provider, true, false);

    Attributes extra =
        Attributes.of(
            AttributeKey.stringKey("custom.key"),
            "custom.value",
            StorageClientMetrics.KEY_GCP_CLIENT_SERVICE,
            "override-service");

    Attributes merged = metrics.attachClientAttributes(extra);

    assertThat(merged.get(StorageClientMetrics.KEY_GCP_CLIENT_VERSION))
        .isEqualTo(StorageOptions.version());
    assertThat(merged.get(StorageClientMetrics.KEY_GCP_CLIENT_ARTIFACT))
        .isEqualTo("com.google.cloud:google-cloud-storage");
    assertThat(merged.get(AttributeKey.stringKey("custom.key"))).isEqualTo("custom.value");
    assertThat(merged.get(StorageClientMetrics.KEY_GCP_CLIENT_SERVICE))
        .isEqualTo("override-service");

    // Null or empty handling
    assertThat(metrics.attachClientAttributes(null))
        .isSameInstanceAs(metrics.getClientAttributes());
    assertThat(metrics.attachClientAttributes(Attributes.empty()))
        .isSameInstanceAs(metrics.getClientAttributes());
  }

  @Test
  public void clientAttributesBuilder_containsBaseClientAttributes() {
    SdkMeterProvider provider = SdkMeterProvider.builder().registerMetricReader(reader).build();
    StorageClientMetrics metrics = StorageClientMetrics.create(provider, true, false);

    Attributes built = metrics.clientAttributesBuilder().build();
    assertThat(built).isEqualTo(metrics.getClientAttributes());
  }

  @Test
  public void attributeKeys_haveExpectedNames() {
    assertThat(StorageClientMetrics.KEY_URL_TEMPLATE.getKey()).isEqualTo("url.template");
    assertThat(StorageClientMetrics.KEY_HTTP_REQUEST_METHOD.getKey())
        .isEqualTo("http.request.method");
    assertThat(StorageClientMetrics.KEY_HTTP_RESPONSE_STATUS_CODE.getKey())
        .isEqualTo("http.response.status_code");
  }

  @Test
  public void close_closesOwnedMeterProvider() {
    TestMetricReader reader = new TestMetricReader();
    SdkMeterProvider provider = SdkMeterProvider.builder().registerMetricReader(reader).build();
    StorageClientMetrics metrics = StorageClientMetrics.create(provider, provider, true, false);
    metrics.close();
    assertThat(reader.shutdownCalled.get()).isTrue();
  }

  @Test
  public void close_doesNotThrowWhenOwnedMeterProviderIsNull() {
    TestMetricReader reader = new TestMetricReader();
    SdkMeterProvider provider = SdkMeterProvider.builder().registerMetricReader(reader).build();
    StorageClientMetrics metrics =
        StorageClientMetrics.create(provider, (SdkMeterProvider) null, true, false);
    metrics.close();
    assertThat(reader.shutdownCalled.get()).isFalse();
  }

  @Test
  public void createContext_httpOptions_populatesRpcSystemNameAndServerAddress() {
    SdkMeterProvider meterProvider = SdkMeterProvider.builder().build();
    HttpStorageOptions httpOptions =
        StorageOptions.http()
            .setEnableOtelMetrics(true)
            .setMeterProvider(meterProvider)
            .setHost("https://storage.googleapis.com")
            .build();
    StorageClientMetrics httpMetrics = httpOptions.getStorageClientMetrics();
    assertThat(httpMetrics).isNotNull();

    StorageMetricsContext httpContext = httpMetrics.createContext("GetObject");

    assertThat(httpContext).isNotNull();
    assertThat(httpContext.getBaseAttributes().get(StorageClientMetrics.KEY_RPC_SYSTEM_NAME))
        .isEqualTo("http");
    assertThat(httpContext.getBaseAttributes().get(StorageClientMetrics.KEY_SERVER_ADDRESS))
        .isEqualTo("storage.googleapis.com");
    assertThat(httpContext.shouldRecordOperationOnRetrierExit()).isTrue();
  }

  @Test
  public void createMultiStepContext_disablesRecordOperationOnRetrierExit() {
    SdkMeterProvider meterProvider = SdkMeterProvider.builder().build();
    HttpStorageOptions httpOptions =
        StorageOptions.http()
            .setEnableOtelMetrics(true)
            .setMeterProvider(meterProvider)
            .setHost("https://storage.googleapis.com")
            .build();
    StorageClientMetrics httpMetrics = httpOptions.getStorageClientMetrics();

    StorageMetricsContext httpMultiStep =
        StorageClientMetrics.createMultiStepContext(httpMetrics, "WriteObject");

    assertThat(httpMultiStep).isNotNull();
    assertThat(httpMultiStep.getBaseAttributes().get(StorageClientMetrics.KEY_RPC_SYSTEM_NAME))
        .isEqualTo("http");
    assertThat(httpMultiStep.shouldRecordOperationOnRetrierExit()).isFalse();
  }

  @Test
  public void createContext_grpcOptions_extractsServerAddressFromC2pUri() {
    SdkMeterProvider meterProvider = SdkMeterProvider.builder().build();
    GrpcStorageOptions grpcOptions =
        StorageOptions.grpc()
            .setEnableOtelMetrics(true)
            .setMeterProvider(meterProvider)
            .setHost("google-c2p:///storage.googleapis.com")
            .build();
    StorageClientMetrics grpcMetrics = grpcOptions.getStorageClientMetrics();
    assertThat(grpcMetrics).isNotNull();

    StorageMetricsContext grpcContext =
        StorageClientMetrics.createContext(grpcMetrics, "GetObject");

    assertThat(grpcContext).isNotNull();
    assertThat(grpcContext.getBaseAttributes().get(StorageClientMetrics.KEY_RPC_SYSTEM_NAME))
        .isEqualTo("grpc");
    assertThat(grpcContext.getBaseAttributes().get(StorageClientMetrics.KEY_SERVER_ADDRESS))
        .isEqualTo("storage.googleapis.com");
  }

  @Test
  public void fromOptions_defaultMeterProvider_tagsTransportApi() {
    Credentials credentials =
        GoogleCredentials.newBuilder()
            .setAccessToken(new AccessToken("token", null))
            .setUniverseDomain("googleapis.com")
            .build();

    GrpcStorageOptions grpcOptions =
        StorageOptions.grpc()
            .setEnableOtelMetrics(true)
            .setProjectId("test-project")
            .setHost("https://storage.googleapis.com")
            .setCredentials(credentials)
            .build();
    try (StorageClientMetrics grpcMetrics = StorageClientMetrics.fromOptions(grpcOptions)) {
      assertThat(grpcMetrics).isNotNull();
      assertThat(grpcMetrics.getOwnedMeterProvider()).isNotNull();
      assertThat(grpcMetrics.getOwnedMeterProvider().toString()).contains("api=\"GRPC\"");
    }

    HttpStorageOptions httpOptions =
        StorageOptions.http()
            .setEnableOtelMetrics(true)
            .setProjectId("test-project")
            .setHost("https://storage.googleapis.com")
            .setCredentials(credentials)
            .build();
    try (StorageClientMetrics httpMetrics = StorageClientMetrics.fromOptions(httpOptions)) {
      assertThat(httpMetrics).isNotNull();
      assertThat(httpMetrics.getOwnedMeterProvider()).isNotNull();
      assertThat(httpMetrics.getOwnedMeterProvider().toString()).contains("api=\"JSON\"");
    }
  }

  @Test
  public void createContext_nullMetrics_returnsNull() {
    assertThat(StorageClientMetrics.createContext(null, "GetObject")).isNull();
    assertThat(StorageClientMetrics.createMultiStepContext(null, "WriteObject")).isNull();
  }

  @Test
  public void monotonicClock_currentMillisClock_fallsBackToNanoClock() {
    assertThat(StorageClientMetrics.monotonicClock(CurrentMillisClock.getDefaultClock()))
        .isSameInstanceAs(NanoClock.getDefaultClock());
  }

  @Test
  public void monotonicClock_nonMillisClock_returnsSameInstance() {
    ApiClock clock = TestApiClock.of();
    assertThat(StorageClientMetrics.monotonicClock(clock)).isSameInstanceAs(clock);
  }

  static final class TestMetricReader implements MetricReader {
    private final MetricReader delegate = InMemoryMetricReader.create();
    final AtomicBoolean shutdownCalled = new AtomicBoolean(false);

    @Override
    public void register(CollectionRegistration registration) {
      delegate.register(registration);
    }

    @Override
    public AggregationTemporality getAggregationTemporality(InstrumentType instrumentType) {
      return delegate.getAggregationTemporality(instrumentType);
    }

    @Override
    public Aggregation getDefaultAggregation(InstrumentType instrumentType) {
      return delegate.getDefaultAggregation(instrumentType);
    }

    @Override
    public CompletableResultCode forceFlush() {
      return delegate.forceFlush();
    }

    @Override
    public CompletableResultCode shutdown() {
      shutdownCalled.set(true);
      return delegate.shutdown();
    }
  }

  private static int findBucketIndex(List<Double> boundaries, double value) {
    for (int i = 0; i < boundaries.size(); i++) {
      if (value <= boundaries.get(i)) {
        return i;
      }
    }
    return boundaries.size();
  }

  private static void assertHistogramBoundaries(
      Map<String, MetricData> metricsMap, String viewName, List<Double> expectedBoundaries) {
    assertThat(metricsMap).containsKey(viewName);
    MetricData metricData = metricsMap.get(viewName);
    HistogramPointData pointData = metricData.getHistogramData().getPoints().iterator().next();
    assertThat(pointData.getBoundaries()).isEqualTo(expectedBoundaries);
  }

  private static void assertInstruments(
      StorageClientMetrics metrics,
      List<Function<StorageClientMetrics, Object>> instruments,
      boolean isNull) {
    for (Function<StorageClientMetrics, Object> getter : instruments) {
      if (isNull) {
        assertThat(getter.apply(metrics)).isNull();
      } else {
        assertThat(getter.apply(metrics)).isNotNull();
      }
    }
  }
}

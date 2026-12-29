/*
 * Copyright 2025 Google LLC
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
import static org.junit.Assert.assertThrows;
import static org.junit.Assume.assumeFalse;
import static org.mockito.Mockito.mock;

import com.google.api.client.http.LowLevelHttpRequest;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.testing.http.MockHttpTransport;
import com.google.api.client.testing.http.MockLowLevelHttpRequest;
import com.google.api.client.testing.http.MockLowLevelHttpResponse;
import com.google.auth.ApiKeyCredentials;
import com.google.auth.Credentials;
import com.google.auth.oauth2.AccessToken;
import com.google.auth.oauth2.ComputeEngineCredentials;
import com.google.auth.oauth2.GdchCredentials;
import com.google.auth.oauth2.GoogleCredentials;
import com.google.auth.oauth2.OAuth2Credentials;
import com.google.cloud.NoCredentials;
import com.google.cloud.monitoring.v3.MetricServiceSettings;
import com.google.cloud.opentelemetry.metric.MetricConfiguration;
import com.google.cloud.storage.OpenTelemetryBootstrappingUtils.ChannelConfigurator;
import io.grpc.ManagedChannelBuilder;
import io.opentelemetry.api.common.AttributeKey;
import io.opentelemetry.api.common.Attributes;
import io.opentelemetry.api.metrics.Meter;
import io.opentelemetry.sdk.common.CompletableResultCode;
import io.opentelemetry.sdk.metrics.SdkMeterProvider;
import io.opentelemetry.sdk.metrics.SdkMeterProviderBuilder;
import io.opentelemetry.sdk.metrics.data.MetricData;
import io.opentelemetry.sdk.testing.exporter.InMemoryMetricExporter;
import java.io.IOException;
import java.net.URI;
import java.security.PrivateKey;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.junit.Test;

public final class OpenTelemetryBootstrappingUtilsTest {

  private static final Credentials CREDENTIALS = credentials("googleapis.com");
  private static final Credentials MY_UNIVERSE_CREDENTIALS = credentials("my-universe.com");
  private static final MetricServiceSettings METRIC_SERVICE_SETTINGS =
      OpenTelemetryBootstrappingUtils.createMetricServiceSettings(
          "storage.googleapis.com:443", "googleapis.com", null, CREDENTIALS);

  @Test
  public void noErrorIfNotRunningOnGcp() {
    assumeFalse("Skipping because running on GCP", TestUtils.isOnComputeEngine());

    ChannelConfigurator cc = ChannelConfigurator.identity();

    String endpoint = "storage.googleapis.com:443";
    String projectId = null;
    String universeDomain = "googleapis.com";
    ChannelConfigurator actual =
        OpenTelemetryBootstrappingUtils.enableGrpcMetrics(
            cc, endpoint, projectId, universeDomain, CREDENTIALS, true);

    assertThat(actual).isSameInstanceAs(cc);
  }

  @SuppressWarnings("rawtypes") // ManagedChannelBuilder
  @Test
  public void channelConfigurator_andThen() {
    ManagedChannelBuilder b1 = mock(ManagedChannelBuilder.class, "b1");
    ManagedChannelBuilder b2 = mock(ManagedChannelBuilder.class, "b2");
    ManagedChannelBuilder b3 = mock(ManagedChannelBuilder.class, "b2");

    ChannelConfigurator cc1 =
        b -> {
          assertThat(b).isSameInstanceAs(b1);
          return b2;
        };
    ChannelConfigurator cc2 =
        b -> {
          assertThat(b).isSameInstanceAs(b2);
          return b3;
        };

    ChannelConfigurator cc3 = cc1.andThen(cc2);

    ManagedChannelBuilder apply = cc3.apply(b1);
    assertThat(apply).isSameInstanceAs(b3);
  }

  @Test
  public void channelConfigurator_lift_nullToIdentity() {
    ChannelConfigurator actual = ChannelConfigurator.lift(null);
    assertThat(actual).isSameInstanceAs(ChannelConfigurator.identity());
  }

  @SuppressWarnings("rawtypes") // ManagedChannelBuilder
  @Test
  public void channelConfigurator_lift_plumbingWorks() {
    ManagedChannelBuilder b1 = mock(ManagedChannelBuilder.class, "b1");
    AtomicBoolean called = new AtomicBoolean(false);
    ChannelConfigurator lifted =
        ChannelConfigurator.lift(
            b -> {
              called.compareAndSet(false, true);
              return b;
            });
    ManagedChannelBuilder actual = lifted.apply(b1);
    assertThat(actual).isSameInstanceAs(b1);
    assertThat(called.get()).isTrue();
  }

  @Test
  public void channelConfigurator_andThen_nullsafe() {
    ChannelConfigurator actual = ChannelConfigurator.identity().andThen(null);
    assertThat(actual).isSameInstanceAs(ChannelConfigurator.identity());
  }

  @Test
  public void histogramBoundaries_areValidAndIncreasing() {
    List<Double> latencyBoundaries = OpenTelemetryBootstrappingUtils.latencyHistogramBoundaries();
    assertThat(latencyBoundaries).isNotEmpty();
    assertThat(latencyBoundaries).isInStrictOrder();

    List<Double> sizeBoundaries = OpenTelemetryBootstrappingUtils.sizeHistogramBoundaries();
    assertThat(sizeBoundaries).isNotEmpty();
    assertThat(sizeBoundaries).isInStrictOrder();

    List<Long> sizeLongBoundaries = OpenTelemetryBootstrappingUtils.sizeHistogramLongBoundaries();
    assertThat(sizeLongBoundaries).hasSize(sizeBoundaries.size());
    assertThat(sizeLongBoundaries).isInStrictOrder();
  }

  @Test
  public void registerClientViews_doesNotThrow() {
    SdkMeterProviderBuilder builder = SdkMeterProvider.builder();
    SdkMeterProviderBuilder returned = OpenTelemetryBootstrappingUtils.registerClientViews(builder);
    assertThat(returned).isSameInstanceAs(builder);
  }

  @Test
  public void createStorageMetricConfiguration_targetsStorageServiceTimeSeries() {
    MetricConfiguration config =
        OpenTelemetryBootstrappingUtils.createStorageMetricConfiguration(
            METRIC_SERVICE_SETTINGS, "test-project");

    assertThat(config.getPrefix()).isEqualTo("storage.googleapis.com/client");
    assertThat(config.getUseServiceTimeSeries()).isTrue();
    assertThat(config.getInstrumentationLibraryLabelsEnabled()).isFalse();
    assertThat(config.getResourceAttributesFilter())
        .isSameInstanceAs(MetricConfiguration.NO_RESOURCE_ATTRIBUTES);
    assertThat(config.getProjectId()).isEqualTo("test-project");
    assertThat(config.getMetricServiceSettings()).isSameInstanceAs(METRIC_SERVICE_SETTINGS);
    assertThat(config.getMonitoredResourceDescription().getMonitoredResourceType())
        .isEqualTo("storage.googleapis.com/Client");
    assertThat(config.getMonitoredResourceDescription().getMonitoredResourceLabels())
        .containsExactly(
            "project_id", "location", "cloud_platform", "host_id", "instance_id", "api");
  }

  @Test
  public void formatClientMetricName_mapsAllClientMetrics() {
    assertThat(
            OpenTelemetryBootstrappingUtils.formatClientMetricName(
                StorageClientMetrics.METRIC_GCP_CLIENT_REQUEST_DURATION))
        .isEqualTo("request_duration");
    assertThat(
            OpenTelemetryBootstrappingUtils.formatClientMetricName(
                StorageClientMetrics.METRIC_RPC_CLIENT_CALL_DURATION))
        .isEqualTo("rpc/client/call/duration");
    assertThat(
            OpenTelemetryBootstrappingUtils.formatClientMetricName(
                StorageClientMetrics.METRIC_HTTP_CLIENT_REQUEST_DURATION))
        .isEqualTo("http/client/request/duration");
    assertThat(
            OpenTelemetryBootstrappingUtils.formatClientMetricName(
                StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_OPERATIONS))
        .isEqualTo("operations");
    assertThat(
            OpenTelemetryBootstrappingUtils.formatClientMetricName(
                StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_ATTEMPTS))
        .isEqualTo("attempts");
    assertThat(OpenTelemetryBootstrappingUtils.formatClientMetricName("gcp.storage.client.retries"))
        .isEqualTo("retries");
    assertThat(
            OpenTelemetryBootstrappingUtils.formatClientMetricName(
                StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_ERRORS))
        .isEqualTo("errors");
    assertThat(
            OpenTelemetryBootstrappingUtils.formatClientMetricName(
                StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_TTFB))
        .isEqualTo("ttfb");
    assertThat(
            OpenTelemetryBootstrappingUtils.formatClientMetricName(
                StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_REQUEST_BODY_SIZE))
        .isEqualTo("request_body_size");
    assertThat(
            OpenTelemetryBootstrappingUtils.formatClientMetricName(
                StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_RESPONSE_BODY_SIZE))
        .isEqualTo("response_body_size");
    assertThat(
            OpenTelemetryBootstrappingUtils.formatClientMetricName(
                StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_REQUEST_ACTIVE))
        .isEqualTo("request_active");
    assertThat(
            OpenTelemetryBootstrappingUtils.formatClientMetricName(
                StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_SERVER_DURATION))
        .isEqualTo("server_duration");
    assertThat(
            OpenTelemetryBootstrappingUtils.formatClientMetricName(
                StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_SERVER_UNREACHED))
        .isEqualTo("server_unreached");
    assertThat(
            OpenTelemetryBootstrappingUtils.formatClientMetricName(
                StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_STALL_DURATION))
        .isEqualTo("stall_duration");
    assertThat(
            OpenTelemetryBootstrappingUtils.formatClientMetricName(
                StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_NETWORK_IO))
        .isEqualTo("network_io");
    assertThat(
            OpenTelemetryBootstrappingUtils.formatClientMetricName(
                StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_AUTH_CREDENTIAL_REFRESH_DURATION))
        .isEqualTo("auth_credential_refresh_duration");
  }

  @Test
  public void registerClientViews_renamesMetricsAndAppliesHistogramBuckets() {
    InMemoryMetricExporter exporter = InMemoryMetricExporter.create();
    SdkMeterProviderBuilder builder =
        OpenTelemetryBootstrappingUtils.registerClientViews(SdkMeterProvider.builder());
    try (SdkMeterProvider provider =
        OpenTelemetryBootstrappingUtils.buildMeterProvider(
            exporter,
            builder,
            "test-project",
            "test-instance",
            "JSON",
            "storage.googleapis.com/Client",
            Attributes.empty(),
            Duration.ofHours(1),
            /* shouldSuppressExceptions= */ false)) {
      Meter meter = provider.get(StorageClientMetrics.METER_NAME);
      meter
          .counterBuilder(StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_OPERATIONS)
          .build()
          .add(1L);
      meter
          .histogramBuilder(StorageClientMetrics.METRIC_GCP_CLIENT_REQUEST_DURATION)
          .build()
          .record(0.003);
      meter
          .histogramBuilder(StorageClientMetrics.METRIC_RPC_CLIENT_CALL_DURATION)
          .build()
          .record(0.05);
      meter
          .histogramBuilder(StorageClientMetrics.METRIC_HTTP_CLIENT_REQUEST_DURATION)
          .build()
          .record(0.1);
      meter
          .histogramBuilder(StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_REQUEST_BODY_SIZE)
          .ofLongs()
          .build()
          .record(2048L);

      assertThat(provider.forceFlush().join(10, TimeUnit.SECONDS).isSuccess()).isTrue();

      Map<String, MetricData> byName =
          exporter.getFinishedMetricItems().stream()
              .collect(Collectors.toMap(MetricData::getName, Function.identity()));

      assertThat(byName.keySet())
          .containsExactly(
              "operations",
              "request_duration",
              "rpc/client/call/duration",
              "http/client/request/duration",
              "request_body_size");
      List<Double> expectedLatencyBoundaries =
          OpenTelemetryBootstrappingUtils.latencyHistogramBoundaries();
      assertThat(
              byName
                  .get("request_duration")
                  .getHistogramData()
                  .getPoints()
                  .iterator()
                  .next()
                  .getBoundaries())
          .isEqualTo(expectedLatencyBoundaries);
      assertThat(
              byName
                  .get("rpc/client/call/duration")
                  .getHistogramData()
                  .getPoints()
                  .iterator()
                  .next()
                  .getBoundaries())
          .isEqualTo(expectedLatencyBoundaries);
      assertThat(
              byName
                  .get("http/client/request/duration")
                  .getHistogramData()
                  .getPoints()
                  .iterator()
                  .next()
                  .getBoundaries())
          .isEqualTo(expectedLatencyBoundaries);
      assertThat(
              byName
                  .get("request_body_size")
                  .getHistogramData()
                  .getPoints()
                  .iterator()
                  .next()
                  .getBoundaries())
          .isEqualTo(OpenTelemetryBootstrappingUtils.sizeHistogramBoundaries());
      assertThat(
              byName
                  .get("operations")
                  .getResource()
                  .getAttribute(AttributeKey.stringKey("gcp.resource_type")))
          .isEqualTo("storage.googleapis.com/Client");
    }
  }

  @Test
  public void buildMeterProvider_resolvesHostIdFromHostOrFaasAttributes() {
    assertHostId(
        Attributes.builder().put("host.id", "vm-123").put("faas.instance", "cr-456").build(),
        "vm-123");
    assertHostId(
        Attributes.builder().put("host.id", "").put("faas.instance", "cr-456").build(), "cr-456");
    assertHostId(
        Attributes.builder().put("faas.instance", "cr-456").put("faas.id", "fn-789").build(),
        "cr-456");
    assertHostId(Attributes.builder().put("faas.id", "fn-789").build(), "fn-789");
    assertHostId(Attributes.empty(), "unknown");
    assertHostId(null, "unknown");
  }

  @Test
  public void createClientMeterProvider_attachesApiAttribute() {
    Attributes detectedAttributes = Attributes.empty();

    try (SdkMeterProvider grpcProvider =
        OpenTelemetryBootstrappingUtils.createClientMeterProvider(
            METRIC_SERVICE_SETTINGS,
            "test-project",
            detectedAttributes,
            Duration.ofSeconds(60),
            true,
            "GRPC")) {
      assertThat(grpcProvider.toString()).contains("api=\"GRPC\"");
      assertThat(grpcProvider.toString())
          .contains("gcp.resource_type=\"storage.googleapis.com/Client\"");
    }

    try (SdkMeterProvider jsonProvider =
        OpenTelemetryBootstrappingUtils.createClientMeterProvider(
            METRIC_SERVICE_SETTINGS,
            "test-project",
            detectedAttributes,
            Duration.ofSeconds(60),
            true,
            "JSON")) {
      assertThat(jsonProvider.toString()).contains("api=\"JSON\"");
      assertThat(jsonProvider.toString())
          .contains("gcp.resource_type=\"storage.googleapis.com/Client\"");
    }

    assertThrows(
        NullPointerException.class,
        () ->
            OpenTelemetryBootstrappingUtils.createClientMeterProvider(
                METRIC_SERVICE_SETTINGS,
                "test-project",
                detectedAttributes,
                Duration.ofSeconds(60),
                true,
                null));

    try (SdkMeterProvider legacyProvider =
        OpenTelemetryBootstrappingUtils.createMeterProvider(
            METRIC_SERVICE_SETTINGS, "test-project", detectedAttributes, true)) {
      assertThat(legacyProvider.toString()).contains("api=\"grpc\"");
      assertThat(legacyProvider.toString())
          .contains("gcp.resource_type=\"storage.googleapis.com/Client\"");
    }
  }

  @Test
  public void createClientMeterProvider_customInstanceId_attachesInstanceIdAttribute() {
    Attributes detectedAttributes = Attributes.empty();
    String customInstanceId = "custom-instance-12345";

    try (SdkMeterProvider provider =
        OpenTelemetryBootstrappingUtils.createClientMeterProvider(
            METRIC_SERVICE_SETTINGS,
            "test-project",
            customInstanceId,
            detectedAttributes,
            Duration.ofSeconds(60),
            true,
            "grpc")) {
      assertThat(provider.toString()).contains("instance_id=\"" + customInstanceId + "\"");
    }
  }

  @Test
  public void createClientMeterProvider_preservesDetectedAttributes() {
    Attributes detectedAttributes =
        Attributes.builder()
            .put("cloud.platform", "gcp_kubernetes_engine")
            .put("cloud.availability_zone", "us-central1-a")
            .put("host.id", "test-host-123")
            .build();

    try (SdkMeterProvider provider =
        OpenTelemetryBootstrappingUtils.createClientMeterProvider(
            METRIC_SERVICE_SETTINGS,
            "test-project",
            "test-instance",
            detectedAttributes,
            Duration.ofSeconds(60),
            true,
            "grpc")) {
      assertThat(provider.toString()).contains("cloud.platform=\"gcp_kubernetes_engine\"");
      assertThat(provider.toString()).contains("cloud.availability_zone=\"us-central1-a\"");
      assertThat(provider.toString()).contains("host.id=\"test-host-123\"");
    }
  }

  @Test
  public void extractServerAddress_parsesVariousHostFormats() {
    assertThat(
            OpenTelemetryBootstrappingUtils.extractServerAddress("https://storage.googleapis.com"))
        .isEqualTo("storage.googleapis.com");
    assertThat(OpenTelemetryBootstrappingUtils.extractServerAddress("http://localhost:8080"))
        .isEqualTo("localhost");
    assertThat(
            OpenTelemetryBootstrappingUtils.extractServerAddress(
                "google-c2p:///storage.googleapis.com"))
        .isEqualTo("storage.googleapis.com");
    assertThat(
            OpenTelemetryBootstrappingUtils.extractServerAddress(
                "https://storage.googleapis.com/path"))
        .isEqualTo("storage.googleapis.com");
    assertThat(OpenTelemetryBootstrappingUtils.extractServerAddress("http://[::1]:8080"))
        .isEqualTo("::1");
    assertThat(OpenTelemetryBootstrappingUtils.extractServerAddress("[::1]")).isEqualTo("::1");
    assertThat(
            OpenTelemetryBootstrappingUtils.extractServerAddress(
                "https://storage.googleapis.com?query"))
        .isEqualTo("storage.googleapis.com");
    assertThat(
            OpenTelemetryBootstrappingUtils.extractServerAddress(
                "https://storage.googleapis.com#fragment"))
        .isEqualTo("storage.googleapis.com");
    assertThat(OpenTelemetryBootstrappingUtils.extractServerAddress("http://host:invalid"))
        .isNull();
    assertThat(OpenTelemetryBootstrappingUtils.extractServerAddress(null)).isNull();
    assertThat(OpenTelemetryBootstrappingUtils.extractServerAddress("   ")).isNull();
  }

  @Test
  public void metricServiceEndpoint_keepsPortOfStorageEndpoint() {
    assertThat(metricServiceEndpoint("storage.googleapis.com:443", "googleapis.com", null))
        .isEqualTo("monitoring.googleapis.com:443");
    assertThat(metricServiceEndpoint("[::1]:8080", "googleapis.com", null))
        .isEqualTo("monitoring.googleapis.com:8080");
    assertThat(metricServiceEndpoint("storage.my-universe.com:8443", "my-universe.com", null))
        .isEqualTo("monitoring.my-universe.com:8443");
  }

  @Test
  public void metricServiceEndpoint_configuredUniverseDomain_anyStorageHost() {
    for (String storageEndpoint :
        new String[] {
          "https://storage.my-universe.com",
          "storage.us-east1.rep.my-universe.com:443",
          "storage.internal.example.com:443",
          "storage.googleapis.com:443",
          "private.googleapis.com:443"
        }) {
      assertThat(metricServiceEndpoint(storageEndpoint, "my-universe.com", null))
          .isEqualTo("monitoring.my-universe.com:443");
      assertThat(metricServiceEndpoint(storageEndpoint, null, "my-universe.com"))
          .isEqualTo("monitoring.my-universe.com:443");
    }
  }

  @Test
  public void metricServiceEndpoint_privateGoogleAccess() {
    assertThat(metricServiceEndpoint("private.googleapis.com:443", null, null))
        .isEqualTo("private.googleapis.com:443");
    assertThat(metricServiceEndpoint("restricted.googleapis.com:443", null, null))
        .isEqualTo("restricted.googleapis.com:443");
    assertThat(metricServiceEndpoint("private.my-universe.com:443", "my-universe.com", null))
        .isEqualTo("private.my-universe.com:443");
    assertThat(metricServiceEndpoint("restricted.my-universe.com:443", null, "my-universe.com"))
        .isEqualTo("restricted.my-universe.com:443");
  }

  @Test
  public void metricServiceEndpoint_noUniverseDomain_googleapisStorageHost() {
    for (String storageEndpoint :
        new String[] {
          "storage.googleapis.com:443",
          "google-c2p:///storage.googleapis.com",
          "Storage.US-East1.rep.GoogleAPIs.com:443"
        }) {
      assertThat(metricServiceEndpoint(storageEndpoint, null, null))
          .isEqualTo("monitoring.googleapis.com:443");
      assertThat(metricServiceEndpoint(storageEndpoint, "", ""))
          .isEqualTo("monitoring.googleapis.com:443");
    }
  }

  @Test
  public void noMetrics_noUniverseDomain_otherStorageHost() {
    for (String storageEndpoint :
        new String[] {
          "storage.my-universe.com:443",
          "storage.googleapis.com.example.com:443",
          "storagegoogleapis.com:443",
          "localhost:9000",
          "[::1]:8080",
          "http://host:invalid",
          "   ",
          null
        }) {
      assertThat(metricServiceEndpoint(storageEndpoint, null, null)).isNull();
    }
  }

  @Test
  public void createMetricServiceSettings_universeDomainOnClientWinsOverEnvironment() {
    MetricServiceSettings settings =
        OpenTelemetryBootstrappingUtils.createMetricServiceSettings(
            "storage.googleapis.com:443",
            "client-universe.com",
            "env-universe.com",
            credentials("client-universe.com"));

    assertThat(settings.getUniverseDomain()).isEqualTo("client-universe.com");
    assertThat(settings.getEndpoint()).isEqualTo("monitoring.client-universe.com:443");
  }

  @Test
  public void createMetricServiceSettings_usesClientCredentialsAndUniverseDomain()
      throws IOException {
    MetricServiceSettings settings =
        OpenTelemetryBootstrappingUtils.createMetricServiceSettings(
            "storage.us-east1.rep.my-universe.com:443",
            null,
            "my-universe.com",
            MY_UNIVERSE_CREDENTIALS);

    assertThat(settings.getEndpoint()).isEqualTo("monitoring.my-universe.com:443");
    assertThat(settings.getUniverseDomain()).isEqualTo("my-universe.com");
    assertThat(settings.getCredentialsProvider().getCredentials())
        .isSameInstanceAs(MY_UNIVERSE_CREDENTIALS);
  }

  @Test
  public void noMetrics_credentialsOfAnotherUniverseDomain() {
    assertThat(
            OpenTelemetryBootstrappingUtils.createMetricServiceSettings(
                "storage.googleapis.com:443", null, null, MY_UNIVERSE_CREDENTIALS))
        .isNull();
    assertThat(
            OpenTelemetryBootstrappingUtils.createMetricServiceSettings(
                "storage.my-universe.com:443", "my-universe.com", null, CREDENTIALS))
        .isNull();
  }

  @Test
  public void noMetrics_universeDomainOfCredentialsUnavailable() {
    AtomicBoolean universeDomainRequested = new AtomicBoolean(false);
    Credentials credentials =
        new GoogleCredentials() {
          @Override
          public String getUniverseDomain() throws IOException {
            universeDomainRequested.set(true);
            throw new IOException("metadata server unavailable");
          }
        };

    assertThat(
            OpenTelemetryBootstrappingUtils.createMetricServiceSettings(
                "storage.googleapis.com:443", null, null, credentials))
        .isNull();
    assertThat(universeDomainRequested.get()).isTrue();
  }

  @Test
  public void noMetrics_computeEngineCredentialsOfAnotherUniverseDomain() {
    List<String> requestedUrls = new ArrayList<>();
    Credentials credentials = computeEngineCredentials(200, "my-universe.com", requestedUrls);

    assertThat(
            OpenTelemetryBootstrappingUtils.createMetricServiceSettings(
                "storage.googleapis.com:443", null, null, credentials))
        .isNull();
    assertThat(requestedUrls).containsExactly(ComputeEngineCredentials.getUniverseDomainUrl());
  }

  @Test
  public void createMetricServiceSettings_computeEngineCredentials_metadataServerNotFound()
      throws IOException {
    List<String> requestedUrls = new ArrayList<>();
    Credentials credentials = computeEngineCredentials(404, "", requestedUrls);

    MetricServiceSettings settings =
        OpenTelemetryBootstrappingUtils.createMetricServiceSettings(
            "storage.googleapis.com:443", null, null, credentials);

    assertThat(settings).isNotNull();
    assertThat(settings.getUniverseDomain()).isEqualTo("googleapis.com");
    assertThat(settings.getEndpoint()).isEqualTo("monitoring.googleapis.com:443");
    assertThat(settings.getCredentialsProvider().getCredentials()).isSameInstanceAs(credentials);
    assertThat(requestedUrls).containsExactly(ComputeEngineCredentials.getUniverseDomainUrl());
  }

  @Test
  public void noMetrics_computeEngineCredentials_metadataServerError() {
    for (int statusCode : new int[] {500, 503}) {
      List<String> requestedUrls = new ArrayList<>();
      Credentials credentials = computeEngineCredentials(statusCode, "error", requestedUrls);

      assertThat(
              OpenTelemetryBootstrappingUtils.createMetricServiceSettings(
                  "storage.googleapis.com:443", null, null, credentials))
          .isNull();
      assertThat(requestedUrls).containsExactly(ComputeEngineCredentials.getUniverseDomainUrl());
    }
  }

  @Test
  public void createMetricServiceSettings_credentialsSubclassWithoutAccessToken() {
    Credentials credentials = new GoogleCredentials() {};

    assertThat(
            OpenTelemetryBootstrappingUtils.createMetricServiceSettings(
                "storage.googleapis.com:443", null, null, credentials))
        .isNotNull();
  }

  @Test
  public void noMetrics_credentialsNotUsableWithCloudMonitoring() {
    for (Credentials credentials :
        new Credentials[] {
          null,
          NoCredentials.getInstance(),
          ApiKeyCredentials.create("key"),
          gdchCredentials(),
          OAuth2Credentials.create(null),
          GoogleCredentials.create(null)
        }) {
      assertThat(
              OpenTelemetryBootstrappingUtils.createMetricServiceSettings(
                  "storage.googleapis.com:443", "googleapis.com", null, credentials))
          .isNull();

      ChannelConfigurator cc = b -> b;
      assertThat(
              OpenTelemetryBootstrappingUtils.enableGrpcMetrics(
                  cc, "storage.googleapis.com:443", "project", "googleapis.com", credentials, true))
          .isSameInstanceAs(cc);

      assertThat(
              OpenTelemetryBootstrappingUtils.createDefaultClientMeterProvider(
                  "https://storage.googleapis.com",
                  "project",
                  "googleapis.com",
                  credentials,
                  Duration.ofSeconds(60),
                  "json"))
          .isNull();
    }
  }

  @Test
  public void createDefaultClientMeterProvider_detectedProjectIdTakesPrecedence() {
    Attributes detectedWithProject =
        Attributes.builder().put("cloud.account.id", "detected-project").build();

    try (SdkMeterProvider provider =
        OpenTelemetryBootstrappingUtils.createDefaultClientMeterProvider(
            METRIC_SERVICE_SETTINGS,
            "configured-project",
            Duration.ofSeconds(60),
            "JSON",
            detectedWithProject)) {
      assertThat(provider).isNotNull();
      assertThat(provider.toString()).contains("project_id=\"detected-project\"");
      assertThat(provider.toString()).contains("cloud.account.id=\"detected-project\"");
      assertThat(provider.toString()).contains("api=\"JSON\"");
    }
  }

  @Test
  public void createDefaultClientMeterProvider_fallsBackToConfiguredProjectId() {
    try (SdkMeterProvider fallbackProvider =
        OpenTelemetryBootstrappingUtils.createDefaultClientMeterProvider(
            METRIC_SERVICE_SETTINGS,
            "configured-project",
            Duration.ofSeconds(60),
            "GRPC",
            Attributes.empty())) {
      assertThat(fallbackProvider).isNotNull();
      assertThat(fallbackProvider.toString()).contains("project_id=\"configured-project\"");
      assertThat(fallbackProvider.toString()).contains("api=\"GRPC\"");
    }
  }

  @Test
  public void createDefaultClientMeterProvider_returnsNullWhenProjectIdCannotBeDetermined() {
    SdkMeterProvider nullProvider =
        OpenTelemetryBootstrappingUtils.createDefaultClientMeterProvider(
            METRIC_SERVICE_SETTINGS, null, Duration.ofSeconds(60), "json", Attributes.empty());
    assertThat(nullProvider).isNull();
  }

  @Test
  public void buildMeterProvider_dropsOtelSdkInternalMetricsAcrossRepeatedFlushes() {
    InMemoryMetricExporter exporter = InMemoryMetricExporter.create();

    SdkMeterProviderBuilder builder =
        OpenTelemetryBootstrappingUtils.registerClientViews(SdkMeterProvider.builder());
    try (SdkMeterProvider provider =
        OpenTelemetryBootstrappingUtils.buildMeterProvider(
            exporter,
            builder,
            "test-project",
            "test-instance",
            "grpc",
            /* customResourceType= */ null,
            Attributes.empty(),
            Duration.ofHours(1),
            /* shouldSuppressExceptions= */ false)) {
      provider
          .get(StorageClientMetrics.METER_NAME)
          .counterBuilder(StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_OPERATIONS)
          .build()
          .add(1L);

      CompletableResultCode firstFlush = provider.forceFlush().join(10, TimeUnit.SECONDS);
      CompletableResultCode secondFlush = provider.forceFlush().join(10, TimeUnit.SECONDS);
      assertThat(firstFlush.isSuccess()).isTrue();
      assertThat(secondFlush.isSuccess()).isTrue();

      // Assert before the provider closes; InMemoryMetricExporter clears its items on shutdown.
      List<MetricData> items = exporter.getFinishedMetricItems();
      assertThat(items).hasSize(2);
      for (MetricData item : items) {
        assertThat(item.getName()).isEqualTo("operations");
        assertThat(item.getInstrumentationScopeInfo().getName())
            .isEqualTo(StorageClientMetrics.METER_NAME);
      }
    }
  }

  private static void assertHostId(Attributes detectedAttributes, String expectedHostId) {
    InMemoryMetricExporter exporter = InMemoryMetricExporter.create();
    SdkMeterProviderBuilder builder =
        OpenTelemetryBootstrappingUtils.registerClientViews(SdkMeterProvider.builder());
    try (SdkMeterProvider provider =
        OpenTelemetryBootstrappingUtils.buildMeterProvider(
            exporter,
            builder,
            "test-project",
            "test-instance",
            "GRPC",
            "storage.googleapis.com/Client",
            detectedAttributes,
            Duration.ofHours(1),
            /* shouldSuppressExceptions= */ false)) {
      provider
          .get(StorageClientMetrics.METER_NAME)
          .counterBuilder(StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_OPERATIONS)
          .build()
          .add(1L);
      assertThat(provider.forceFlush().join(10, TimeUnit.SECONDS).isSuccess()).isTrue();
      assertThat(
              exporter
                  .getFinishedMetricItems()
                  .get(0)
                  .getResource()
                  .getAttribute(AttributeKey.stringKey("host_id")))
          .isEqualTo(expectedHostId);
    }
  }

  private static String metricServiceEndpoint(
      String storageEndpoint, String universeDomain, String envUniverseDomain) {
    boolean myUniverse =
        "my-universe.com".equals(universeDomain) || "my-universe.com".equals(envUniverseDomain);
    MetricServiceSettings settings =
        OpenTelemetryBootstrappingUtils.createMetricServiceSettings(
            storageEndpoint,
            universeDomain,
            envUniverseDomain,
            myUniverse ? MY_UNIVERSE_CREDENTIALS : CREDENTIALS);
    return settings != null ? settings.getEndpoint() : null;
  }

  private static Credentials credentials(String universeDomain) {
    return GoogleCredentials.newBuilder()
        .setAccessToken(new AccessToken("token", null))
        .setUniverseDomain(universeDomain)
        .build();
  }

  /**
   * Returns Compute Engine credentials that use a metadata server which answers each request with
   * the status code and content, and records the URL of the request.
   */
  private static ComputeEngineCredentials computeEngineCredentials(
      int statusCode, String content, List<String> requestedUrls) {
    MockHttpTransport transport =
        new MockHttpTransport() {
          @Override
          public LowLevelHttpRequest buildRequest(String method, String url) {
            requestedUrls.add(url);
            return new MockLowLevelHttpRequest(url)
                .setResponse(
                    new MockLowLevelHttpResponse().setStatusCode(statusCode).setContent(content));
          }
        };
    return ComputeEngineCredentials.newBuilder().setHttpTransportFactory(() -> transport).build();
  }

  private static GdchCredentials gdchCredentials() {
    return GdchCredentials.newBuilder()
        .setProjectId("project")
        .setPrivateKeyId("key-id")
        .setPrivateKey(mock(PrivateKey.class))
        .setServiceIdentityName("service-identity")
        .setTokenServerUri(URI.create("https://localhost/token"))
        .setHttpTransportFactory(NetHttpTransport::new)
        .build();
  }
}

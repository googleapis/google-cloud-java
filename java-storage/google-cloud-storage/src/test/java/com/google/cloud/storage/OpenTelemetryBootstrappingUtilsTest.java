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
import com.google.api.gax.core.NoCredentialsProvider;
import com.google.api.gax.grpc.GrpcTransportChannel;
import com.google.api.gax.rpc.FixedTransportChannelProvider;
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
import com.google.protobuf.Descriptors.FieldDescriptor;
import com.google.protobuf.Empty;
import com.google.protobuf.Message;
import io.grpc.CallOptions;
import io.grpc.ClientCall;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import io.grpc.Metadata;
import io.grpc.MethodDescriptor;
import io.grpc.Status;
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
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.checkerframework.checker.nullness.qual.Nullable;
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
  public void createClientMeterProvider_exportsServiceTimeSeriesToStorageMonitoredResource()
      throws IOException {
    CapturingManagedChannel channel = new CapturingManagedChannel();
    MetricServiceSettings settings =
        MetricServiceSettings.newBuilder()
            .setTransportChannelProvider(
                FixedTransportChannelProvider.create(GrpcTransportChannel.create(channel)))
            .setCredentialsProvider(NoCredentialsProvider.create())
            .build();
    Attributes detectedAttributes =
        Attributes.builder()
            .put("cloud.platform", "gcp_kubernetes_engine")
            .put("cloud.availability_zone", "us-central1-a")
            .put("host.id", "gke-node-1")
            .put("service.name", "should-not-be-promoted")
            .build();

    try (SdkMeterProvider provider =
        OpenTelemetryBootstrappingUtils.createClientMeterProvider(
            settings,
            "test-project",
            "test-instance",
            detectedAttributes,
            Duration.ofHours(1),
            /* shouldSuppressExceptions= */ false,
            "GRPC")) {
      Attributes clientAttributes =
          Attributes.builder()
              .put(
                  StorageClientMetrics.KEY_GCP_CLIENT_SERVICE, StorageClientMetrics.SERVICE_STORAGE)
              .put(StorageClientMetrics.KEY_GCP_CLIENT_VERSION, "1.2.3")
              .put(
                  StorageClientMetrics.KEY_GCP_CLIENT_ARTIFACT,
                  StorageClientMetrics.ARTIFACT_STORAGE)
              .build();
      Meter meter = provider.get(StorageClientMetrics.METER_NAME);
      meter
          .counterBuilder(StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_OPERATIONS)
          .build()
          .add(1L, clientAttributes);
      meter
          .histogramBuilder(StorageClientMetrics.METRIC_GCP_CLIENT_REQUEST_DURATION)
          .build()
          .record(0.05, clientAttributes);
      meter
          .histogramBuilder(StorageClientMetrics.METRIC_RPC_CLIENT_CALL_DURATION)
          .build()
          .record(0.01, clientAttributes);

      assertThat(provider.forceFlush().join(10, TimeUnit.SECONDS).isSuccess()).isTrue();

      // Assert before closing; provider.close() triggers a final shutdown flush.
      assertThat(channel.methodNames)
          .containsExactly("google.monitoring.v3.MetricService/CreateServiceTimeSeries");
      assertThat(channel.requests).hasSize(1);

      Message request = channel.requests.get(0);
      FieldDescriptor timeSeriesField =
          request.getDescriptorForType().findFieldByName("time_series");
      @SuppressWarnings("unchecked")
      List<Message> timeSeriesList = (List<Message>) request.getField(timeSeriesField);
      assertThat(timeSeriesList).hasSize(3);

      List<String> exportedMetricTypes = new ArrayList<>();
      for (Message ts : timeSeriesList) {
        Message resource =
            (Message) ts.getField(ts.getDescriptorForType().findFieldByName("resource"));
        assertThat(resource.getField(resource.getDescriptorForType().findFieldByName("type")))
            .isEqualTo("storage.googleapis.com/Client");
        assertThat(extractProtoStringMap(resource, "labels"))
            .containsExactly(
                "project_id", "test-project",
                "location", "us-central1-a",
                "cloud_platform", "gcp_kubernetes_engine",
                "host_id", "gke-node-1",
                "instance_id", "test-instance",
                "api", "GRPC");

        Message metric = (Message) ts.getField(ts.getDescriptorForType().findFieldByName("metric"));
        exportedMetricTypes.add(
            (String) metric.getField(metric.getDescriptorForType().findFieldByName("type")));
        Map<String, String> metricLabels = extractProtoStringMap(metric, "labels");
        assertThat(metricLabels)
            .containsExactly(
                "gcp_client_service",
                StorageClientMetrics.SERVICE_STORAGE,
                "gcp_client_version",
                "1.2.3",
                "gcp_client_artifact",
                StorageClientMetrics.ARTIFACT_STORAGE);
      }

      assertThat(exportedMetricTypes)
          .containsExactly(
              "storage.googleapis.com/client/operations",
              "storage.googleapis.com/client/request_duration",
              "storage.googleapis.com/client/rpc/client/call/duration");
    }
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
    assertThat(
            OpenTelemetryBootstrappingUtils.formatClientMetricName(
                StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_RETRIES))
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
    assertThat(
            OpenTelemetryBootstrappingUtils.formatClientMetricName(
                "gcp.storage.client.network.dns.lookup.duration"))
        .isEqualTo("network_dns_lookup_duration");
    assertThat(
            OpenTelemetryBootstrappingUtils.formatClientMetricName(
                "gcp.storage.client.network.tcp.connect.duration"))
        .isEqualTo("network_tcp_connect_duration");
    assertThat(
            OpenTelemetryBootstrappingUtils.formatClientMetricName(
                "gcp.storage.client.network.tls.handshake.duration"))
        .isEqualTo("network_tls_handshake_duration");
  }

  @Test
  public void registerClientViews_renamesMetricsAndAppliesHistogramBuckets() {
    InMemoryMetricExporter exporter = InMemoryMetricExporter.create();
    SdkMeterProviderBuilder builder =
        OpenTelemetryBootstrappingUtils.registerClientViews(SdkMeterProvider.builder());
    try (SdkMeterProvider provider =
        OpenTelemetryBootstrappingUtils.buildClientMeterProvider(
            exporter,
            builder,
            "test-project",
            "test-instance",
            "JSON",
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
      assertHistogramBoundaries(byName, "request_duration", expectedLatencyBoundaries);
      assertHistogramBoundaries(byName, "rpc/client/call/duration", expectedLatencyBoundaries);
      assertHistogramBoundaries(byName, "http/client/request/duration", expectedLatencyBoundaries);
      assertHistogramBoundaries(
          byName, "request_body_size", OpenTelemetryBootstrappingUtils.sizeHistogramBoundaries());
      assertThat(
              byName
                  .get("operations")
                  .getResource()
                  .getAttribute(AttributeKey.stringKey("gcp.resource_type")))
          .isEqualTo("storage.googleapis.com/Client");
    }
  }

  @Test
  public void buildClientMeterProvider_resolvesHostIdFromHostOrFaasAttributes() {
    assertResourceAttribute(
        Attributes.builder().put("host.id", "vm-123").put("faas.instance", "cr-456").build(),
        "host_id",
        "vm-123");
    assertResourceAttribute(
        Attributes.builder().put("host.id", "").put("faas.instance", "cr-456").build(),
        "host_id",
        "cr-456");
    assertResourceAttribute(
        Attributes.builder().put("faas.instance", "cr-456").put("faas.id", "fn-789").build(),
        "host_id",
        "cr-456");
    assertResourceAttribute(
        Attributes.builder().put("faas.instance", "").put("faas.id", "fn-789").build(),
        "host_id",
        "fn-789");
    assertResourceAttribute(
        Attributes.builder().put("faas.id", "fn-789").build(), "host_id", "fn-789");
    assertResourceAttribute(Attributes.builder().put("faas.id", "").build(), "host_id", "unknown");
    assertResourceAttribute(Attributes.empty(), "host_id", "unknown");
    assertResourceAttribute(null, "host_id", "unknown");
  }

  @Test
  public void buildClientMeterProvider_resolvesLocationAndCloudPlatformWithFallbacks() {
    assertResourceAttribute(
        Attributes.builder()
            .put("cloud.region", "us-east1")
            .put("cloud.availability_zone", "us-east1-b")
            .build(),
        "location",
        "us-east1");
    assertResourceAttribute(
        Attributes.builder()
            .put("cloud.region", "")
            .put("cloud.availability_zone", "us-central1-a")
            .build(),
        "location",
        "us-central1-a");
    assertResourceAttribute(
        Attributes.builder().put("cloud.availability_zone", "us-central1-a").build(),
        "location",
        "us-central1-a");
    assertResourceAttribute(
        Attributes.builder().put("cloud.availability_zone", "").build(), "location", "global");
    assertResourceAttribute(Attributes.empty(), "location", "global");
    assertResourceAttribute(null, "location", "global");

    assertResourceAttribute(
        Attributes.builder().put("cloud.platform", "gcp_compute_engine").build(),
        "cloud_platform",
        "gcp_compute_engine");
    assertResourceAttribute(
        Attributes.builder().put("cloud.platform", "").build(), "cloud_platform", "unknown");
    assertResourceAttribute(null, "cloud_platform", "unknown");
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
            "GRPC")) {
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
            "GRPC")) {
      assertThat(provider.toString()).contains("cloud.platform=\"gcp_kubernetes_engine\"");
      assertThat(provider.toString()).contains("cloud.availability_zone=\"us-central1-a\"");
      assertThat(provider.toString()).contains("location=\"us-central1-a\"");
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
                  "JSON"))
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
            METRIC_SERVICE_SETTINGS, null, Duration.ofSeconds(60), "JSON", Attributes.empty());
    assertThat(nullProvider).isNull();
  }

  @Test
  public void buildClientMeterProvider_dropsOtelSdkInternalMetricsAcrossRepeatedFlushes() {
    InMemoryMetricExporter exporter = InMemoryMetricExporter.create();

    SdkMeterProviderBuilder builder =
        OpenTelemetryBootstrappingUtils.registerClientViews(SdkMeterProvider.builder());
    try (SdkMeterProvider provider =
        OpenTelemetryBootstrappingUtils.buildClientMeterProvider(
            exporter,
            builder,
            "test-project",
            "test-instance",
            "GRPC",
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

  private static void assertHistogramBoundaries(
      Map<String, MetricData> byName, String viewName, List<Double> expectedBoundaries) {
    assertThat(
            byName.get(viewName).getHistogramData().getPoints().iterator().next().getBoundaries())
        .isEqualTo(expectedBoundaries);
  }

  private static void assertResourceAttribute(
      @Nullable Attributes detectedAttributes, String attributeKey, String expectedValue) {
    InMemoryMetricExporter exporter = InMemoryMetricExporter.create();
    SdkMeterProviderBuilder builder =
        OpenTelemetryBootstrappingUtils.registerClientViews(SdkMeterProvider.builder());
    try (SdkMeterProvider provider =
        OpenTelemetryBootstrappingUtils.buildClientMeterProvider(
            exporter,
            builder,
            "test-project",
            "test-instance",
            "GRPC",
            detectedAttributes,
            Duration.ofHours(1),
            /* shouldSuppressExceptions= */ false)) {
      provider
          .get(StorageClientMetrics.METER_NAME)
          .counterBuilder(StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_OPERATIONS)
          .build()
          .add(1L);
      assertThat(provider.forceFlush().join(10, TimeUnit.SECONDS).isSuccess()).isTrue();
      List<MetricData> items = exporter.getFinishedMetricItems();
      assertThat(items).hasSize(1);
      assertThat(items.get(0).getResource().getAttribute(AttributeKey.stringKey(attributeKey)))
          .isEqualTo(expectedValue);
    }
  }

  private static Map<String, String> extractProtoStringMap(Message message, String fieldName) {
    FieldDescriptor field = message.getDescriptorForType().findFieldByName(fieldName);
    @SuppressWarnings("unchecked")
    List<Message> entries = (List<Message>) message.getField(field);
    Map<String, String> map = new HashMap<>();
    for (Message entry : entries) {
      String key = (String) entry.getField(entry.getDescriptorForType().findFieldByName("key"));
      String value = (String) entry.getField(entry.getDescriptorForType().findFieldByName("value"));
      map.put(key, value);
    }
    return map;
  }

  private static final class CapturingManagedChannel extends ManagedChannel {
    final List<String> methodNames = new CopyOnWriteArrayList<>();
    final List<Message> requests = new CopyOnWriteArrayList<>();
    private final AtomicBoolean shutdown = new AtomicBoolean(false);

    @Override
    public <RequestT, ResponseT> ClientCall<RequestT, ResponseT> newCall(
        MethodDescriptor<RequestT, ResponseT> methodDescriptor, CallOptions callOptions) {
      methodNames.add(methodDescriptor.getFullMethodName());
      return new ClientCall<RequestT, ResponseT>() {
        private Listener<ResponseT> listener;

        @Override
        public void start(Listener<ResponseT> responseListener, Metadata headers) {
          this.listener = responseListener;
        }

        @Override
        public void request(int numMessages) {}

        @Override
        public void cancel(@Nullable String message, @Nullable Throwable cause) {}

        @Override
        public void halfClose() {
          listener.onHeaders(new Metadata());
          @SuppressWarnings("unchecked")
          ResponseT emptyResponse = (ResponseT) Empty.getDefaultInstance();
          listener.onMessage(emptyResponse);
          listener.onClose(Status.OK, new Metadata());
        }

        @Override
        public void sendMessage(RequestT message) {
          if (message instanceof Message) {
            requests.add((Message) message);
          }
        }
      };
    }

    @Override
    public String authority() {
      return "monitoring.googleapis.com:443";
    }

    @Override
    public ManagedChannel shutdown() {
      shutdown.set(true);
      return this;
    }

    @Override
    public boolean isShutdown() {
      return shutdown.get();
    }

    @Override
    public boolean isTerminated() {
      return shutdown.get();
    }

    @Override
    public ManagedChannel shutdownNow() {
      shutdown.set(true);
      return this;
    }

    @Override
    public boolean awaitTermination(long timeout, TimeUnit unit) {
      return true;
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

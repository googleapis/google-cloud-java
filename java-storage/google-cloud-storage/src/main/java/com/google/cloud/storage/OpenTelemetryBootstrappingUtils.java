/*
 * Copyright 2024 Google LLC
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

import com.google.api.core.ApiFunction;
import com.google.api.gax.core.FixedCredentialsProvider;
import com.google.api.gax.rpc.PermissionDeniedException;
import com.google.api.gax.rpc.UnavailableException;
import com.google.auth.ApiKeyCredentials;
import com.google.auth.Credentials;
import com.google.auth.oauth2.GdchCredentials;
import com.google.auth.oauth2.GoogleCredentials;
import com.google.auth.oauth2.OAuth2Credentials;
import com.google.cloud.NoCredentials;
import com.google.cloud.monitoring.v3.MetricServiceSettings;
import com.google.cloud.opentelemetry.metric.GoogleCloudMetricExporter;
import com.google.cloud.opentelemetry.metric.MetricConfiguration;
import com.google.cloud.opentelemetry.metric.MonitoredResourceDescription;
import com.google.common.annotations.VisibleForTesting;
import com.google.common.base.Ascii;
import com.google.common.base.CharMatcher;
import com.google.common.base.Strings;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Iterables;
import com.google.common.net.HostAndPort;
import io.grpc.ManagedChannelBuilder;
import io.grpc.opentelemetry.GrpcOpenTelemetry;
import io.opentelemetry.api.common.AttributeKey;
import io.opentelemetry.api.common.Attributes;
import io.opentelemetry.api.common.AttributesBuilder;
import io.opentelemetry.contrib.gcp.resource.GCPResourceProvider;
import io.opentelemetry.sdk.OpenTelemetrySdk;
import io.opentelemetry.sdk.common.CompletableResultCode;
import io.opentelemetry.sdk.common.export.MemoryMode;
import io.opentelemetry.sdk.metrics.Aggregation;
import io.opentelemetry.sdk.metrics.InstrumentSelector;
import io.opentelemetry.sdk.metrics.InstrumentSelectorBuilder;
import io.opentelemetry.sdk.metrics.InstrumentType;
import io.opentelemetry.sdk.metrics.SdkMeterProvider;
import io.opentelemetry.sdk.metrics.SdkMeterProviderBuilder;
import io.opentelemetry.sdk.metrics.View;
import io.opentelemetry.sdk.metrics.ViewBuilder;
import io.opentelemetry.sdk.metrics.data.AggregationTemporality;
import io.opentelemetry.sdk.metrics.data.MetricData;
import io.opentelemetry.sdk.metrics.export.DefaultAggregationSelector;
import io.opentelemetry.sdk.metrics.export.MetricExporter;
import io.opentelemetry.sdk.metrics.export.PeriodicMetricReader;
import io.opentelemetry.sdk.resources.Resource;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.MathContext;
import java.net.NoRouteToHostException;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.logging.Logger;
import java.util.stream.Collectors;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;

final class OpenTelemetryBootstrappingUtils {
  private static final String OTEL_SDK_METRICS_METER_NAME = "io.opentelemetry.sdk.metrics";
  private static final String STORAGE_MONITORED_RESOURCE_TYPE = "storage.googleapis.com/Client";
  private static final String STORAGE_METRIC_PREFIX = "storage.googleapis.com/client";
  private static final MonitoredResourceDescription STORAGE_MONITORED_RESOURCE_DESCRIPTION =
      new MonitoredResourceDescription(
          STORAGE_MONITORED_RESOURCE_TYPE,
          ImmutableSet.of(
              "project_id", "location", "cloud_platform", "host_id", "instance_id", "api"));
  private static final String GCP_STORAGE_CLIENT_PREFIX = "gcp.storage.client.";
  private static final String GCP_CLIENT_PREFIX = "gcp.client.";

  private static final Collection<String> METRICS_TO_ENABLE =
      ImmutableList.of(
          "grpc.lb.wrr.rr_fallback",
          "grpc.lb.wrr.endpoint_weight_not_yet_usable",
          "grpc.lb.wrr.endpoint_weight_stale",
          "grpc.lb.wrr.endpoint_weights",
          "grpc.lb.rls.cache_entries",
          "grpc.lb.rls.cache_size",
          "grpc.lb.rls.default_target_picks",
          "grpc.lb.rls.target_picks",
          "grpc.lb.rls.failed_picks",
          "grpc.xds_client.connected",
          "grpc.xds_client.server_failure",
          "grpc.xds_client.resource_updates_valid",
          "grpc.xds_client.resource_updates_invalid",
          "grpc.xds_client.resources");

  private static final Collection<String> METRICS_ENABLED_BY_DEFAULT =
      ImmutableList.of(
          "grpc.client.attempt.sent_total_compressed_message_size",
          "grpc.client.attempt.rcvd_total_compressed_message_size",
          "grpc.client.attempt.started",
          "grpc.client.attempt.duration",
          "grpc.client.call.duration");

  static final Logger log = Logger.getLogger(OpenTelemetryBootstrappingUtils.class.getName());

  private static final String UNIVERSE_DOMAIN_ENV_VAR = "GOOGLE_CLOUD_UNIVERSE_DOMAIN";

  @NonNull
  static ChannelConfigurator enableGrpcMetrics(
      @Nullable ChannelConfigurator channelConfigurator,
      String endpoint,
      @Nullable String projectId,
      @Nullable String universeDomain,
      @Nullable Credentials credentials,
      boolean shouldSuppressExceptions) {
    ChannelConfigurator unchanged =
        channelConfigurator != null ? channelConfigurator : ChannelConfigurator.identity();
    MetricServiceSettings metricServiceSettings =
        createMetricServiceSettings(endpoint, universeDomain, credentials);
    if (metricServiceSettings == null) {
      return unchanged;
    }
    GCPResourceProvider resourceProvider = new GCPResourceProvider();
    Attributes detectedAttributes = resourceProvider.getAttributes();

    String projectIdToUse =
        resolveProjectIdForMetrics(detectedAttributes, projectId, "gRPC client metrics");
    if (projectIdToUse == null) {
      return unchanged;
    }

    SdkMeterProvider provider =
        createMeterProvider(
            metricServiceSettings, projectIdToUse, detectedAttributes, shouldSuppressExceptions);

    OpenTelemetrySdk openTelemetrySdk =
        OpenTelemetrySdk.builder().setMeterProvider(provider).build();
    GrpcOpenTelemetry grpcOpenTelemetry =
        GrpcOpenTelemetry.newBuilder()
            .sdk(openTelemetrySdk)
            .addOptionalLabel("grpc.lb.locality")
            .enableMetrics(METRICS_TO_ENABLE)
            .build();
    ChannelConfigurator otelConfigurator =
        b -> {
          grpcOpenTelemetry.configureChannelBuilder(b);
          return b;
        };
    return otelConfigurator.andThen(channelConfigurator);
  }

  @SuppressWarnings("rawtypes") // ManagedChannelBuilder
  @FunctionalInterface
  interface ChannelConfigurator extends ApiFunction<ManagedChannelBuilder, ManagedChannelBuilder> {
    @NonNull
    default ChannelConfigurator andThen(@Nullable ChannelConfigurator then) {
      if (then == null) {
        return this;
      }
      return b -> then.apply(this.apply(b));
    }

    static ChannelConfigurator identity() {
      return IdentityChannelConfigurator.INSTANCE;
    }

    static ChannelConfigurator lift(
        @Nullable ApiFunction<ManagedChannelBuilder, ManagedChannelBuilder> f) {
      if (f == null) {
        return identity();
      }
      return f::apply;
    }
  }

  @SuppressWarnings("rawtypes") // ManagedChannelBuilder
  private static final class IdentityChannelConfigurator implements ChannelConfigurator {
    private static final IdentityChannelConfigurator INSTANCE = new IdentityChannelConfigurator();

    private IdentityChannelConfigurator() {}

    @Override
    public ManagedChannelBuilder apply(ManagedChannelBuilder input) {
      return input;
    }
  }

  /**
   * Creates the settings of the Cloud Monitoring client that exports metrics, so that it uses the
   * same credentials and universe domain as the storage client.
   *
   * @return null if metrics are not exported, because the credentials of the storage client can't
   *     be used with Cloud Monitoring or are for another universe domain, or because its universe
   *     domain can't be determined
   */
  @Nullable
  static MetricServiceSettings createMetricServiceSettings(
      @Nullable String storageEndpoint,
      @Nullable String universeDomain,
      @Nullable Credentials credentials) {
    return createMetricServiceSettings(
        storageEndpoint, universeDomain, System.getenv(UNIVERSE_DOMAIN_ENV_VAR), credentials);
  }

  @VisibleForTesting
  @Nullable
  static MetricServiceSettings createMetricServiceSettings(
      @Nullable String storageEndpoint,
      @Nullable String universeDomain,
      @Nullable String envUniverseDomain,
      @Nullable Credentials credentials) {
    if (!canAuthenticate(credentials)) {
      log.fine(
          "The credentials of the storage client can't be used to report metrics. No metrics"
              + " will be reported.");
      return null;
    }
    HostAndPort storage = parseHostAndPort(storageEndpoint);
    String resolvedUniverseDomain =
        storage != null ? resolveUniverseDomain(storage, universeDomain, envUniverseDomain) : null;
    if (resolvedUniverseDomain == null) {
      log.warning(
          "Unable to determine the universe domain of "
              + storageEndpoint
              + ". No metrics will be reported. Set the universe domain of the storage client to"
              + " report metrics.");
      return null;
    }
    if (!hasUniverseDomain(credentials, resolvedUniverseDomain)) {
      return null;
    }
    try {
      MetricServiceSettings.Builder builder =
          MetricServiceSettings.newBuilder()
              .setCredentialsProvider(FixedCredentialsProvider.create(credentials))
              .setUniverseDomain(resolvedUniverseDomain)
              .setEndpoint(getCloudMonitoringEndpoint(storage, resolvedUniverseDomain));
      // same deadline the exporter applies when it creates the settings itself
      builder
          .createMetricDescriptorSettings()
          .setSimpleTimeoutNoRetriesDuration(MetricConfiguration.DEFAULT_DEADLINE);
      return builder.build();
    } catch (IOException e) {
      log.warning("Unable to configure metrics reporting: " + e.getMessage());
      return null;
    }
  }

  /**
   * Returns the universe domain of the storage client, resolved in the same order gax resolves it:
   * the value set on the client, then the environment, then the default universe.
   *
   * @return null if nothing is configured and the storage host isn't in the default universe, as
   *     such a host could be in any universe
   */
  @Nullable
  private static String resolveUniverseDomain(
      HostAndPort storage, @Nullable String universeDomain, @Nullable String envUniverseDomain) {
    if (!Strings.isNullOrEmpty(universeDomain)) {
      return universeDomain;
    }
    if (!Strings.isNullOrEmpty(envUniverseDomain)) {
      return envUniverseDomain;
    }
    String host = Ascii.toLowerCase(storage.getHost());
    return host.endsWith("." + Credentials.GOOGLE_DEFAULT_UNIVERSE)
        ? Credentials.GOOGLE_DEFAULT_UNIVERSE
        : null;
  }

  /** Returns whether the credentials can authenticate requests to Cloud Monitoring. */
  private static boolean canAuthenticate(@Nullable Credentials credentials) {
    if (credentials == null
        || credentials instanceof NoCredentials
        || credentials instanceof ApiKeyCredentials
        || credentials instanceof GdchCredentials) {
      return false;
    }
    // these two classes can't refresh, so they need to be created with an access token
    boolean notRefreshable =
        credentials.getClass() == OAuth2Credentials.class
            || credentials.getClass() == GoogleCredentials.class;
    return !notRefreshable || ((OAuth2Credentials) credentials).getAccessToken() != null;
  }

  /**
   * Returns whether the credentials are for the universe domain, and logs the reason if they are
   * not. For Compute Engine credentials this takes a request to the metadata server.
   */
  private static boolean hasUniverseDomain(Credentials credentials, String universeDomain) {
    try {
      if (Ascii.equalsIgnoreCase(universeDomain, credentials.getUniverseDomain())) {
        return true;
      }
      log.warning(
          "The credentials of the storage client are not for the universe domain "
              + universeDomain
              + ". No metrics will be reported.");
    } catch (IOException | RuntimeException e) {
      log.warning(
          "Unable to determine the universe domain of the credentials of the storage client: "
              + e.getMessage()
              + ". No metrics will be reported.");
    }
    return false;
  }

  private static String getCloudMonitoringEndpoint(HostAndPort storage, String universeDomain) {
    String host = Ascii.toLowerCase(storage.getHost());
    String universeSuffix = "." + Ascii.toLowerCase(universeDomain);
    // Private Google Access hosts serve every API of their universe
    boolean privateAccess =
        host.equals("private" + universeSuffix) || host.equals("restricted" + universeSuffix);
    String metricServiceHost = privateAccess ? host : "monitoring" + universeSuffix;
    return metricServiceHost + ":" + storage.getPortOrDefault(443);
  }

  @Nullable
  private static HostAndPort parseHostAndPort(@Nullable String host) {
    if (host == null || host.trim().isEmpty()) {
      return null;
    }
    String s = host.trim();
    if (s.startsWith("google-c2p:///")) {
      s = s.substring("google-c2p:///".length());
    } else if (s.startsWith("https://")) {
      s = s.substring("https://".length());
    } else if (s.startsWith("http://")) {
      s = s.substring("http://".length());
    }
    int hostEnd = CharMatcher.anyOf("/?#").indexIn(s);
    if (hostEnd >= 0) {
      s = s.substring(0, hostEnd);
    }
    if (s.isEmpty()) {
      return null;
    }
    try {
      return HostAndPort.fromString(s);
    } catch (IllegalArgumentException e) {
      return null;
    }
  }

  @Nullable
  static String extractServerAddress(@Nullable String host) {
    HostAndPort parsed = parseHostAndPort(host);
    return parsed != null ? parsed.getHost() : null;
  }

  @Nullable
  private static String resolveProjectIdForMetrics(
      Attributes detectedAttributes,
      @Nullable String configuredProjectId,
      String metricsTypeLabel) {
    @Nullable String detectedProjectId =
        detectedAttributes.get(AttributeKey.stringKey("cloud.account.id"));
    if (detectedProjectId != null && detectedProjectId.trim().isEmpty()) {
      detectedProjectId = null;
    }
    @Nullable String cleanConfiguredProjectId =
        (configuredProjectId != null && !configuredProjectId.trim().isEmpty())
            ? configuredProjectId.trim()
            : null;
    if (cleanConfiguredProjectId == null && detectedProjectId == null) {
      log.warning(
          "Unable to determine the Project ID in order to report metrics. No "
              + metricsTypeLabel
              + " will be reported.");
      return null;
    }
    String projectIdToUse =
        detectedProjectId != null ? detectedProjectId : cleanConfiguredProjectId;
    if (cleanConfiguredProjectId != null && !projectIdToUse.equals(cleanConfiguredProjectId)) {
      log.warning(
          "The Project ID configured for "
              + metricsTypeLabel
              + " is "
              + projectIdToUse
              + ", but the Project ID of the storage client is "
              + cleanConfiguredProjectId
              + ". Make sure that the service account in use has the required metric writing"
              + " role (roles/monitoring.metricWriter) in the project "
              + projectIdToUse
              + ", or metrics will not be written.");
    }
    return projectIdToUse;
  }

  @Nullable
  static SdkMeterProvider createDefaultClientMeterProvider(
      @Nullable String host,
      @Nullable String configuredProjectId,
      @Nullable String universeDomain,
      @Nullable Credentials credentials,
      @Nullable Duration metricInterval,
      String api) {
    try {
      MetricServiceSettings metricServiceSettings =
          createMetricServiceSettings(host, universeDomain, credentials);
      if (metricServiceSettings == null) {
        return null;
      }
      GCPResourceProvider resourceProvider = new GCPResourceProvider();
      Attributes detectedAttributes = resourceProvider.getAttributes();
      return createDefaultClientMeterProvider(
          metricServiceSettings, configuredProjectId, metricInterval, api, detectedAttributes);
    } catch (Exception e) {
      log.warning("Failed to create default client MeterProvider: " + e.getMessage());
      return null;
    }
  }

  @VisibleForTesting
  @Nullable
  static SdkMeterProvider createDefaultClientMeterProvider(
      MetricServiceSettings metricServiceSettings,
      @Nullable String configuredProjectId,
      @Nullable Duration metricInterval,
      String api,
      Attributes detectedAttributes) {
    try {
      String projectIdToUse =
          resolveProjectIdForMetrics(
              detectedAttributes, configuredProjectId, "storage client metrics");
      if (projectIdToUse == null) {
        return null;
      }
      Attributes attributesToUse =
          Attributes.builder()
              .putAll(detectedAttributes)
              .put(AttributeKey.stringKey("cloud.account.id"), projectIdToUse)
              .build();
      return createClientMeterProvider(
          metricServiceSettings,
          projectIdToUse,
          attributesToUse,
          metricInterval,
          /* shouldSuppressExceptions= */ true,
          api);
    } catch (Exception e) {
      log.warning("Failed to create default client MeterProvider: " + e.getMessage());
      return null;
    }
  }

  static final ImmutableList<String> CLIENT_LATENCY_HISTOGRAMS =
      ImmutableList.of(
          StorageClientMetrics.METRIC_RPC_CLIENT_CALL_DURATION,
          StorageClientMetrics.METRIC_HTTP_CLIENT_REQUEST_DURATION,
          StorageClientMetrics.METRIC_GCP_CLIENT_REQUEST_DURATION,
          StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_TTFB,
          StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_SERVER_DURATION,
          StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_STALL_DURATION,
          StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_AUTH_CREDENTIAL_REFRESH_DURATION);

  static final ImmutableList<String> CLIENT_SIZE_HISTOGRAMS =
      ImmutableList.of(
          StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_REQUEST_BODY_SIZE,
          StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_RESPONSE_BODY_SIZE);

  static final ImmutableList<String> CLIENT_COUNTERS =
      ImmutableList.of(
          StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_OPERATIONS,
          StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_ATTEMPTS,
          StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_RETRIES,
          StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_ERRORS,
          StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_REQUEST_ACTIVE,
          StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_SERVER_UNREACHED,
          StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_NETWORK_IO);

  @VisibleForTesting
  static SdkMeterProvider createMeterProvider(
      MetricServiceSettings metricServiceSettings,
      String projectIdToUse,
      Attributes detectedAttributes,
      boolean shouldSuppressExceptions) {

    MonitoredResourceDescription monitoredResourceDescription =
        new MonitoredResourceDescription(
            "storage.googleapis.com/Client",
            ImmutableSet.of(
                "project_id", "location", "cloud_platform", "host_id", "instance_id", "api"));

    MetricExporter cloudMonitoringExporter =
        GoogleCloudMetricExporter.createWithConfiguration(
            MetricConfiguration.builder()
                .setMonitoredResourceDescription(monitoredResourceDescription)
                .setInstrumentationLibraryLabelsEnabled(false)
                .setMetricServiceSettings(metricServiceSettings)
                .setPrefix("storage.googleapis.com/client")
                .setUseServiceTimeSeries(true)
                .setProjectId(projectIdToUse)
                .build());

    SdkMeterProviderBuilder providerBuilder = SdkMeterProvider.builder();

    // This replaces the dots with slashes in each metric, which is the format needed for this
    // monitored resource
    for (String metric :
        ImmutableList.copyOf(Iterables.concat(METRICS_TO_ENABLE, METRICS_ENABLED_BY_DEFAULT))) {
      providerBuilder.registerView(
          InstrumentSelector.builder().setName(metric).build(),
          View.builder().setName(metric.replace(".", "/")).build());
    }
    addHistogramView(
        providerBuilder,
        latencyHistogramBoundaries(),
        "grpc/client/attempt/duration",
        "grpc/client/attempt/duration",
        "grpc-java",
        "s",
        "A view of grpc/client/attempt/duration with histogram boundaries more appropriate for"
            + " Google Cloud Storage RPCs");
    addHistogramView(
        providerBuilder,
        sizeHistogramBoundaries(),
        "grpc/client/attempt/rcvd_total_compressed_message_size",
        "grpc/client/attempt/rcvd_total_compressed_message_size",
        "grpc-java",
        "By",
        "A view of grpc/client/attempt/rcvd_total_compressed_message_size with histogram boundaries"
            + " more appropriate for Google Cloud Storage RPCs");
    addHistogramView(
        providerBuilder,
        sizeHistogramBoundaries(),
        "grpc/client/attempt/sent_total_compressed_message_size",
        "grpc/client/attempt/sent_total_compressed_message_size",
        "grpc-java",
        "By",
        "A view of grpc/client/attempt/sent_total_compressed_message_size with histogram boundaries"
            + " more appropriate for Google Cloud Storage RPCs");

    return buildMeterProvider(
        cloudMonitoringExporter,
        providerBuilder,
        projectIdToUse,
        null,
        "grpc",
        "storage.googleapis.com/Client",
        detectedAttributes,
        Duration.ofSeconds(60),
        shouldSuppressExceptions);
  }

  @VisibleForTesting
  static SdkMeterProvider createClientMeterProvider(
      MetricServiceSettings metricServiceSettings,
      String projectIdToUse,
      Attributes detectedAttributes,
      boolean shouldSuppressExceptions,
      String api) {
    return createClientMeterProvider(
        metricServiceSettings,
        projectIdToUse,
        null,
        detectedAttributes,
        Duration.ofSeconds(60),
        shouldSuppressExceptions,
        api);
  }

  @VisibleForTesting
  static SdkMeterProvider createClientMeterProvider(
      MetricServiceSettings metricServiceSettings,
      String projectIdToUse,
      Attributes detectedAttributes,
      Duration metricInterval,
      boolean shouldSuppressExceptions,
      String api) {
    return createClientMeterProvider(
        metricServiceSettings,
        projectIdToUse,
        null,
        detectedAttributes,
        metricInterval,
        shouldSuppressExceptions,
        api);
  }

  /**
   * Creates an {@link SdkMeterProvider} configured for Cloud Storage client metrics with the {@code
   * storage.googleapis.com/client} prefix and {@code storage.googleapis.com/Client} monitored
   * resource, registering client metric views and a Cloud Monitoring service time series exporter.
   *
   * @param metricServiceSettings the settings of the Cloud Monitoring client to export metrics with
   * @param projectIdToUse the GCP project ID to associate with the monitored resource
   * @param instanceId the client instance ID to associate with the monitored resource, or null to
   *     generate a random UUID
   * @param detectedAttributes environment-detected resource attributes
   * @param metricInterval export interval for the periodic metric reader
   * @param shouldSuppressExceptions whether exporter exceptions should be suppressed
   * @param api the transport/API protocol distinguishing the client in Cloud Monitoring (e.g.,
   *     {@code "GRPC"} for gRPC transport or {@code "JSON"} for HTTP/JSON transport)
   * @return the configured {@link SdkMeterProvider}
   */
  @VisibleForTesting
  static SdkMeterProvider createClientMeterProvider(
      MetricServiceSettings metricServiceSettings,
      String projectIdToUse,
      @Nullable String instanceId,
      Attributes detectedAttributes,
      @Nullable Duration metricInterval,
      boolean shouldSuppressExceptions,
      String api) {
    Objects.requireNonNull(api, "api must not be null");

    MetricExporter cloudMonitoringExporter =
        GoogleCloudMetricExporter.createWithConfiguration(
            createStorageMetricConfiguration(metricServiceSettings, projectIdToUse));

    SdkMeterProviderBuilder providerBuilder = SdkMeterProvider.builder();

    // Register views for client histograms and counters
    registerClientViews(providerBuilder);

    return buildClientMeterProvider(
        cloudMonitoringExporter,
        providerBuilder,
        projectIdToUse,
        instanceId,
        api,
        detectedAttributes,
        metricInterval,
        shouldSuppressExceptions);
  }

  @VisibleForTesting
  static MetricConfiguration createStorageMetricConfiguration(
      MetricServiceSettings metricServiceSettings, String projectIdToUse) {
    return MetricConfiguration.builder()
        .setMonitoredResourceDescription(STORAGE_MONITORED_RESOURCE_DESCRIPTION)
        .setResourceAttributesFilter(MetricConfiguration.NO_RESOURCE_ATTRIBUTES)
        .setInstrumentationLibraryLabelsEnabled(false)
        .setMetricServiceSettings(metricServiceSettings)
        .setPrefix(STORAGE_METRIC_PREFIX)
        .setUseServiceTimeSeries(true)
        .setProjectId(projectIdToUse)
        .build();
  }

  @VisibleForTesting
  static SdkMeterProvider buildClientMeterProvider(
      MetricExporter cloudMonitoringExporter,
      SdkMeterProviderBuilder providerBuilder,
      String projectIdToUse,
      @Nullable String instanceId,
      String api,
      @Nullable Attributes detectedAttributes,
      @Nullable Duration metricInterval,
      boolean shouldSuppressExceptions) {
    AttributesBuilder attributesBuilder = Attributes.builder();
    if (detectedAttributes != null) {
      attributesBuilder.putAll(detectedAttributes);
    }
    attributesBuilder
        .put("project_id", projectIdToUse)
        .put(
            "instance_id",
            !Strings.isNullOrEmpty(instanceId) ? instanceId : UUID.randomUUID().toString())
        .put("api", api)
        .put("gcp.resource_type", STORAGE_MONITORED_RESOURCE_TYPE)
        .put("location", resolveLocation(detectedAttributes));
    String detectedCloudPlatform =
        detectedAttributes != null
            ? detectedAttributes.get(AttributeKey.stringKey("cloud.platform"))
            : null;
    attributesBuilder
        .put(
            "cloud_platform",
            !Strings.isNullOrEmpty(detectedCloudPlatform) ? detectedCloudPlatform : "unknown")
        .put("host_id", resolveHostId(detectedAttributes));

    return buildMeterProvider(
        cloudMonitoringExporter,
        providerBuilder,
        Resource.create(attributesBuilder.build()),
        metricInterval,
        shouldSuppressExceptions);
  }

  @VisibleForTesting
  static SdkMeterProvider buildMeterProvider(
      MetricExporter cloudMonitoringExporter,
      SdkMeterProviderBuilder providerBuilder,
      String projectIdToUse,
      @Nullable String instanceId,
      String api,
      @Nullable String customResourceType,
      Attributes detectedAttributes,
      @Nullable Duration metricInterval,
      boolean shouldSuppressExceptions) {
    AttributesBuilder attributesBuilder = Attributes.builder();
    if (detectedAttributes != null) {
      attributesBuilder.putAll(detectedAttributes);
    }
    attributesBuilder
        .put("project_id", projectIdToUse)
        .put("instance_id", instanceId != null ? instanceId : UUID.randomUUID().toString())
        .put("api", api);
    if (customResourceType != null) {
      attributesBuilder.put("gcp.resource_type", customResourceType);
    }
    String detectedLocation =
        detectedAttributes != null
            ? detectedAttributes.get(AttributeKey.stringKey("cloud.region"))
            : null;
    attributesBuilder.put("location", detectedLocation != null ? detectedLocation : "global");
    String detectedCloudPlatform =
        detectedAttributes != null
            ? detectedAttributes.get(AttributeKey.stringKey("cloud.platform"))
            : null;
    attributesBuilder.put(
        "cloud_platform", detectedCloudPlatform != null ? detectedCloudPlatform : "unknown");
    String detectedHostId =
        detectedAttributes != null
            ? detectedAttributes.get(AttributeKey.stringKey("host.id"))
            : null;
    attributesBuilder.put("host_id", detectedHostId != null ? detectedHostId : "unknown");

    return buildMeterProvider(
        cloudMonitoringExporter,
        providerBuilder,
        Resource.create(attributesBuilder.build()),
        metricInterval,
        shouldSuppressExceptions);
  }

  private static SdkMeterProvider buildMeterProvider(
      MetricExporter cloudMonitoringExporter,
      SdkMeterProviderBuilder providerBuilder,
      Resource resource,
      @Nullable Duration metricInterval,
      boolean shouldSuppressExceptions) {
    MetricExporter exporter =
        shouldSuppressExceptions
            ? new PermissionDeniedSingleReportMetricsExporter(cloudMonitoringExporter)
            : cloudMonitoringExporter;

    // Drop OpenTelemetry SDK internal self-telemetry (opentelemetry-sdk-metrics records
    // otel.sdk.metric_reader.collection.duration with empty explicit bucket boundaries, which
    // Cloud Monitoring rejects starting on the second periodic export).
    providerBuilder
        .registerView(
            InstrumentSelector.builder().setMeterName(OTEL_SDK_METRICS_METER_NAME).build(),
            View.builder().setAggregation(Aggregation.drop()).build())
        .registerMetricReader(
            PeriodicMetricReader.builder(exporter)
                .setInterval(metricInterval != null ? metricInterval : Duration.ofSeconds(60))
                .build())
        .setResource(resource);

    return providerBuilder.build();
  }

  private static String resolveLocation(@Nullable Attributes detectedAttributes) {
    if (detectedAttributes == null) {
      return "global";
    }
    String region = detectedAttributes.get(AttributeKey.stringKey("cloud.region"));
    if (!Strings.isNullOrEmpty(region)) {
      return region;
    }
    // Zonal GKE clusters report cloud.availability_zone instead of cloud.region.
    String zone = detectedAttributes.get(AttributeKey.stringKey("cloud.availability_zone"));
    if (!Strings.isNullOrEmpty(zone)) {
      return zone;
    }
    return "global";
  }

  private static String resolveHostId(@Nullable Attributes detectedAttributes) {
    if (detectedAttributes == null) {
      return "unknown";
    }
    String hostId = detectedAttributes.get(AttributeKey.stringKey("host.id"));
    if (!Strings.isNullOrEmpty(hostId)) {
      return hostId;
    }
    String faasInstance = detectedAttributes.get(AttributeKey.stringKey("faas.instance"));
    if (!Strings.isNullOrEmpty(faasInstance)) {
      return faasInstance;
    }
    String faasId = detectedAttributes.get(AttributeKey.stringKey("faas.id"));
    if (!Strings.isNullOrEmpty(faasId)) {
      return faasId;
    }
    return "unknown";
  }

  @VisibleForTesting
  static SdkMeterProviderBuilder registerClientViews(SdkMeterProviderBuilder providerBuilder) {
    for (String metric : CLIENT_COUNTERS) {
      providerBuilder.registerView(
          InstrumentSelector.builder()
              .setMeterName(StorageClientMetrics.METER_NAME)
              .setName(metric)
              .build(),
          View.builder().setName(formatClientMetricName(metric)).build());
    }
    for (String metric : CLIENT_LATENCY_HISTOGRAMS) {
      addHistogramView(
          providerBuilder,
          latencyHistogramBoundaries(),
          metric,
          formatClientMetricName(metric),
          StorageClientMetrics.METER_NAME,
          null,
          null);
    }
    for (String metric : CLIENT_SIZE_HISTOGRAMS) {
      addHistogramView(
          providerBuilder,
          sizeHistogramBoundaries(),
          metric,
          formatClientMetricName(metric),
          StorageClientMetrics.METER_NAME,
          null,
          null);
    }
    return providerBuilder;
  }

  /**
   * Maps OpenTelemetry instrument names to Cloud Monitoring metric suffixes under {@code
   * storage.googleapis.com/client/}. Instruments prefixed with {@code gcp.storage.client.} or
   * {@code gcp.client.} strip the prefix and convert dots to underscores (for example, {@code
   * gcp.client.request.duration} becomes {@code request_duration}), while transport metrics ({@code
   * rpc.client.call.duration}, {@code http.client.request.duration}) convert dots to slashes.
   */
  @VisibleForTesting
  static String formatClientMetricName(String metricName) {
    if (metricName.startsWith(GCP_STORAGE_CLIENT_PREFIX)) {
      return metricName.substring(GCP_STORAGE_CLIENT_PREFIX.length()).replace('.', '_');
    }
    if (metricName.startsWith(GCP_CLIENT_PREFIX)) {
      return metricName.substring(GCP_CLIENT_PREFIX.length()).replace('.', '_');
    }
    return metricName.replace('.', '/');
  }

  private static void addHistogramView(
      SdkMeterProviderBuilder provider,
      List<Double> boundaries,
      String instrumentName,
      String viewName,
      String meterName,
      @Nullable String unit,
      @Nullable String description) {
    InstrumentSelectorBuilder selector =
        InstrumentSelector.builder()
            .setType(InstrumentType.HISTOGRAM)
            .setMeterName(meterName)
            .setName(instrumentName);
    if (unit != null) {
      selector.setUnit(unit);
    }
    ViewBuilder view =
        View.builder()
            .setName(viewName)
            .setAggregation(Aggregation.explicitBucketHistogram(boundaries));
    if (description != null) {
      view.setDescription(description);
    }
    provider.registerView(selector.build(), view.build());
  }

  static List<Double> latencyHistogramBoundaries() {
    List<Double> boundaries = new ArrayList<>();
    BigDecimal boundary = new BigDecimal(0, MathContext.UNLIMITED);
    BigDecimal increment = new BigDecimal("0.002", MathContext.UNLIMITED); // 2ms

    // 2ms buckets for the first 100ms, so we can have higher resolution for uploads and downloads
    // in the 100 KiB range
    for (int i = 0; i != 50; i++) {
      boundaries.add(boundary.doubleValue());
      boundary = boundary.add(increment);
    }

    // For the remaining buckets do 10 10ms, 10 20ms, and so on, up until 5 minutes
    increment = new BigDecimal("0.01", MathContext.UNLIMITED); // 10 ms
    for (int i = 0; i != 150 && boundary.compareTo(new BigDecimal(300)) < 1; i++) {
      boundaries.add(boundary.doubleValue());
      if (i != 0 && i % 10 == 0) {
        increment = increment.multiply(new BigDecimal(2));
      }
      boundary = boundary.add(increment);
    }

    return boundaries;
  }

  static List<Double> sizeHistogramBoundaries() {
    long kb = 1024;
    long mb = 1024 * kb;
    long gb = 1024 * mb;

    List<Double> boundaries = new ArrayList<>();
    long boundary = 0;
    long increment = 128 * kb;

    // 128 KiB increments up to 4MiB, then exponential growth
    while (boundaries.size() < 200 && boundary <= 16 * gb) {
      boundaries.add((double) boundary);
      boundary += increment;
      if (boundary >= 4 * mb) {
        increment *= 2;
      }
    }
    return boundaries;
  }

  static List<Long> sizeHistogramLongBoundaries() {
    return sizeHistogramBoundaries().stream().map(Double::longValue).collect(Collectors.toList());
  }

  private static final class PermissionDeniedSingleReportMetricsExporter implements MetricExporter {
    private final MetricExporter delegate;
    private final AtomicBoolean seenPermissionDenied = new AtomicBoolean(false);
    private final AtomicBoolean seenNoRouteToHost = new AtomicBoolean(false);

    private PermissionDeniedSingleReportMetricsExporter(MetricExporter delegate) {
      this.delegate = delegate;
    }

    @Override
    public CompletableResultCode export(Collection<MetricData> metrics) {
      if (seenPermissionDenied.get() && seenNoRouteToHost.get()) {
        return CompletableResultCode.ofFailure();
      }

      try {
        return delegate.export(metrics);
      } catch (PermissionDeniedException e) {
        if (!seenPermissionDenied.get()) {
          seenPermissionDenied.set(true);
          throw e;
        }
        return CompletableResultCode.ofFailure();
      } catch (UnavailableException e) {
        if (seenPermissionDenied.get()
            && !seenNoRouteToHost.get()
            && ultimateCause(e, NoRouteToHostException.class)) {
          seenNoRouteToHost.set(true);
          throw e;
        }
        return CompletableResultCode.ofFailure();
      }
    }

    @Override
    public Aggregation getDefaultAggregation(InstrumentType instrumentType) {
      return delegate.getDefaultAggregation(instrumentType);
    }

    @Override
    public MemoryMode getMemoryMode() {
      return delegate.getMemoryMode();
    }

    @Override
    public CompletableResultCode flush() {
      return delegate.flush();
    }

    @Override
    public CompletableResultCode shutdown() {
      return delegate.shutdown();
    }

    @Override
    public void close() {
      delegate.close();
    }

    @Override
    public AggregationTemporality getAggregationTemporality(InstrumentType instrumentType) {
      return delegate.getAggregationTemporality(instrumentType);
    }

    @Override
    public DefaultAggregationSelector with(InstrumentType instrumentType, Aggregation aggregation) {
      return delegate.with(instrumentType, aggregation);
    }

    private static boolean ultimateCause(Throwable t, Class<? extends Throwable> c) {
      if (t == null) {
        return false;
      }

      Throwable cause = t.getCause();
      if (cause != null && c.isAssignableFrom(cause.getClass())) {
        return true;
      } else {
        return ultimateCause(cause, c);
      }
    }
  }
}

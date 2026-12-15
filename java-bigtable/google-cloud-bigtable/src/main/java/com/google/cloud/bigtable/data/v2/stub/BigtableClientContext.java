/*
 * Copyright 2025 Google LLC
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
package com.google.cloud.bigtable.data.v2.stub;

import com.google.api.core.ApiFunction;
import com.google.api.core.InternalApi;
import com.google.api.gax.core.BackgroundResource;
import com.google.api.gax.core.ExecutorProvider;
import com.google.api.gax.core.FixedCredentialsProvider;
import com.google.api.gax.core.FixedExecutorProvider;
import com.google.api.gax.grpc.GrpcCallContext;
import com.google.api.gax.grpc.InstantiatingGrpcChannelProvider;
import com.google.api.gax.rpc.ClientContext;
import com.google.api.gax.rpc.EndpointContext;
import com.google.auth.Credentials;
import com.google.auth.oauth2.GdchCredentials;
import com.google.auth.oauth2.ServiceAccountJwtAccessCredentials;
import com.google.cloud.bigtable.data.v2.BigtableDataSettings;
import com.google.cloud.bigtable.data.v2.internal.JwtCredentialsWithAudience;
import com.google.cloud.bigtable.data.v2.internal.api.InstanceName;
import com.google.cloud.bigtable.data.v2.internal.compat.DisabledShim;
import com.google.cloud.bigtable.data.v2.internal.compat.Shim;
import com.google.cloud.bigtable.data.v2.internal.compat.ShimImpl;
import com.google.cloud.bigtable.data.v2.internal.csm.MetricRegistry;
import com.google.cloud.bigtable.data.v2.internal.csm.Metrics;
import com.google.cloud.bigtable.data.v2.internal.csm.MetricsImpl;
import com.google.cloud.bigtable.data.v2.internal.csm.attributes.ClientInfo;
import com.google.cloud.bigtable.data.v2.internal.csm.exporter.BigtableCloudMonitoringExporter;
import com.google.cloud.bigtable.data.v2.internal.dp.AlwaysEnabledDirectAccessChecker;
import com.google.cloud.bigtable.data.v2.internal.dp.ClassicDirectAccessChecker;
import com.google.cloud.bigtable.data.v2.internal.dp.DirectAccessChecker;
import com.google.cloud.bigtable.data.v2.internal.dp.NoopDirectAccessChecker;
import com.google.cloud.bigtable.data.v2.stub.metrics.CustomOpenTelemetryMetricsProvider;
import com.google.cloud.bigtable.gaxx.grpc.BigtableTransportChannelProvider;
import com.google.cloud.bigtable.gaxx.grpc.ChannelPrimer;
import com.google.common.annotations.VisibleForTesting;
import com.google.common.base.Ascii;
import com.google.common.net.InternetDomainName;
import io.grpc.ManagedChannelBuilder;
import io.opencensus.stats.Stats;
import io.opencensus.stats.StatsRecorder;
import io.opencensus.tags.Tagger;
import io.opencensus.tags.Tags;
import io.opentelemetry.api.OpenTelemetry;
import io.opentelemetry.sdk.OpenTelemetrySdk;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ScheduledExecutorService;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Stream;
import javax.annotation.Nullable;

/**
 * This class wraps all state needed during the lifetime of the Bigtable client. This includes gax's
 * {@link ClientContext} plus any additional state that Bigtable Client needs.
 */
@InternalApi
public class BigtableClientContext {

  private static final Logger logger = Logger.getLogger(BigtableClientContext.class.getName());

  private final boolean isChild;
  private final ClientInfo clientInfo;
  private final Metrics metrics;
  private final ClientContext clientContext;
  // the background executor shared for OTEL instances and monitoring client and all other
  // background tasks
  private final ExecutorProvider backgroundExecutorProvider;
  private final Shim sessionShim;

  @InternalApi("Visible for testing")
  @VisibleForTesting
  @FunctionalInterface
  public interface BuiltinOtelFactory {
    @Nullable
    OpenTelemetrySdk create(
        MetricRegistry metricRegistry,
        ClientInfo clientInfo,
        @Nullable Credentials defaultCredentials,
        @Nullable String metricsEndpoint,
        String universeDomain,
        ScheduledExecutorService executor)
        throws IOException;
  }

  public static BigtableClientContext create(EnhancedBigtableStubSettings settings)
      throws IOException {
    return create(
        settings, Tags.getTagger(), Stats.getStatsRecorder(), MetricsImpl::createBuiltinOtel);
  }

  /**
   * @deprecated This method was only intended for internal testing and was accidentally exposed.
   *     Use {@link #create(EnhancedBigtableStubSettings)} instead.
   */
  @Deprecated
  public static BigtableClientContext create(
      EnhancedBigtableStubSettings settings, Tagger ocTagger, StatsRecorder ocRecorder)
      throws IOException {
    return create(settings, ocTagger, ocRecorder, MetricsImpl::createBuiltinOtel);
  }

  @InternalApi("Visible for testing")
  @VisibleForTesting
  public static BigtableClientContext create(
      EnhancedBigtableStubSettings settings,
      Tagger ocTagger,
      StatsRecorder ocRecorder,
      BuiltinOtelFactory builtinOtelFactory)
      throws IOException {
    ClientInfo clientInfo =
        ClientInfo.builder()
            .setInstanceName(InstanceName.of(settings.getProjectId(), settings.getInstanceId()))
            .setAppProfileId(settings.getAppProfileId())
            .build();

    EnhancedBigtableStubSettings.Builder builder = settings.toBuilder();

    // Fix the credentials so that they can be shared
    @Nullable Credentials credentials = null;
    if (builder.getCredentialsProvider() != null) {
      credentials = builder.getCredentialsProvider().getCredentials();
    }
    @Nullable
    Credentials dataCredentials = patchCredentials(settings.getJwtAudience(), credentials);
    builder.setCredentialsProvider(FixedCredentialsProvider.create(dataCredentials));

    String universeDomain = settings.getUniverseDomain();
    validateUniverseDomain(universeDomain, dataCredentials);

    boolean shouldAutoClose = settings.getBackgroundExecutorProvider().shouldAutoClose();
    ScheduledExecutorService backgroundExecutor =
        settings.getBackgroundExecutorProvider().getExecutor();
    FixedExecutorProvider executorProvider =
        FixedExecutorProvider.create(backgroundExecutor, shouldAutoClose);
    builder.setBackgroundExecutorProvider(executorProvider);

    MetricRegistry metricRegistry = new MetricRegistry();
    // Set up OpenTelemetry
    @Nullable OpenTelemetry userOtel = null;
    if (settings.getMetricsProvider() instanceof CustomOpenTelemetryMetricsProvider) {
      userOtel =
          ((CustomOpenTelemetryMetricsProvider) settings.getMetricsProvider()).getOpenTelemetry();
    }

    @Nullable OpenTelemetrySdk builtinOtel = null;
    try {
      if (shouldEnableBuiltinMetrics(settings, credentials)) {
        builtinOtel =
            builtinOtelFactory.create(
                metricRegistry,
                clientInfo,
                credentials,
                settings.getMetricsEndpoint(),
                universeDomain,
                backgroundExecutor);
      }
    } catch (Throwable t) {
      logger.log(Level.WARNING, "Failed to get OTEL, will skip exporting client side metrics", t);
    }

    Metrics metrics =
        new MetricsImpl(
            metricRegistry,
            clientInfo,
            settings.getTracerFactory(),
            builtinOtel,
            userOtel,
            ocTagger,
            ocRecorder,
            backgroundExecutor);

    // Set up channel
    InstantiatingGrpcChannelProvider.Builder transportProvider =
        builder.getTransportChannelProvider() instanceof InstantiatingGrpcChannelProvider
            ? ((InstantiatingGrpcChannelProvider) builder.getTransportChannelProvider()).toBuilder()
            : null;

    if (transportProvider != null) {
      configureGrpcOtel(transportProvider, metrics);

      setupCookieHolder(transportProvider);

      ChannelPrimer channelPrimer = NoOpChannelPrimer.create();

      // Inject channel priming if enabled
      if (isRefreshingEnabled(builder)) {
        channelPrimer =
            BigtableChannelPrimer.create(
                builder.getProjectId(),
                builder.getInstanceId(),
                builder.getAppProfileId(),
                dataCredentials,
                builder.getHeaderProvider().getHeaders());
      }

      DirectAccessChecker directAccessChecker = null;
      switch (settings.getDirectPathConfig()) {
        case FORCED_ON:
          directAccessChecker = AlwaysEnabledDirectAccessChecker.INSTANCE;
          break;
        case FORCED_OFF:
          directAccessChecker = NoopDirectAccessChecker.INSTANCE;
          break;
        case DEFAULT:
        default:
          directAccessChecker =
              new ClassicDirectAccessChecker(
                  metrics.getDirectPathCompatibleTracer(), channelPrimer, backgroundExecutor);
          break;
      }

      BigtableTransportChannelProvider btTransportProvider =
          BigtableTransportChannelProvider.create(
              transportProvider.build(),
              channelPrimer,
              metrics.getChannelPoolMetricsTracer(),
              backgroundExecutor,
              directAccessChecker);

      builder.setTransportChannelProvider(btTransportProvider);
    }

    ClientContext clientContext = ClientContext.create(builder.build());

    metrics.start();

    Shim shim =
        settings.isSessionsEnabled()
            ? ShimImpl.create(clientInfo, dataCredentials, metrics, backgroundExecutor, settings)
            : new DisabledShim();

    try {
      return new BigtableClientContext(
          false, shim, clientInfo, clientContext, metrics, executorProvider);
    } catch (IOException | RuntimeException t) {
      metrics.close();
      throw t;
    }
  }

  @VisibleForTesting
  static boolean shouldEnableBuiltinMetrics(
      EnhancedBigtableStubSettings settings, @Nullable Credentials credentials) {
    if (!settings.areInternalMetricsEnabled()) {
      return false;
    }

    Optional<String> effectiveMetricsEndpoint =
        Stream.of(
                settings.getMetricsEndpoint(),
                BigtableCloudMonitoringExporter.getMonitoringEndpointOverride())
            .filter(s -> !isBlank(s))
            .findFirst();
    if (effectiveMetricsEndpoint.isPresent()) {
      return true;
    }

    Optional<Credentials> effectiveMetricsCredentials =
        Stream.of(BigtableDataSettings.getMetricsCredentials(), credentials)
            .filter(Objects::nonNull)
            .findFirst();
    if (!effectiveMetricsCredentials.isPresent()) {
      logger.log(
          Level.FINE,
          "Disabling built-in Cloud Monitoring metrics because no credentials are configured.");
      return false;
    }

    // settings.getEndpoint() reflects explicit endpoints on InstantiatingGrpcChannelProvider, but
    // opaque providers (e.g. FixedTransportChannelProvider / prebuilt channels) hide the real
    // target, so built-in metrics remain enabled in that case.
    String endpoint = settings.getEndpoint();
    String universeDomain = settings.getUniverseDomain();
    switch (classifyEndpoint(endpoint, universeDomain)) {
      case SUPPORTED:
        return true;
      case UNSUPPORTED_IN_UNIVERSE:
        logger.log(
            Level.WARNING,
            String.format(
                "Disabling built-in Cloud Monitoring metrics because default Cloud Monitoring"
                    + " export is not supported for endpoint '%s' (regional, named PSC, or"
                    + " private/restricted VIP). To enable built-in metrics, explicitly set a"
                    + " Cloud Monitoring endpoint via setMetricsEndpoint().",
                endpoint));
        return false;
      case OUTSIDE_UNIVERSE:
      default:
        logger.log(
            Level.WARNING,
            String.format(
                "Disabling built-in Cloud Monitoring metrics because endpoint '%s' is not in"
                    + " universe domain '%s'. To enable built-in metrics, configure the universe"
                    + " domain via setUniverseDomain() or GOOGLE_CLOUD_UNIVERSE_DOMAIN, or"
                    + " explicitly set a Cloud Monitoring endpoint via setMetricsEndpoint().",
                endpoint, universeDomain));
        return false;
    }
  }

  @VisibleForTesting
  enum EndpointStatus {
    // Valid port-443 subdomain of the configured universe; default Cloud Monitoring export is safe.
    SUPPORTED,
    // Different universe, custom proxy/emulator, non-443 port, or malformed endpoint.
    OUTSIDE_UNIVERSE,
    // Same universe, but REP (*.rep.*), named PSC (*.p.*), or private/restricted VIP with no
    // derived monitoring endpoint.
    UNSUPPORTED_IN_UNIVERSE
  }

  @VisibleForTesting
  static EndpointStatus classifyEndpoint(
      @Nullable String endpoint, @Nullable String universeDomain) {
    if (isBlank(endpoint) || isBlank(universeDomain)) {
      return EndpointStatus.OUTSIDE_UNIVERSE;
    }

    // Deliberately do not trim endpoint (unlike metricsEndpoint): surrounding whitespace on the
    // data endpoint is treated as malformed rather than normalized away.
    String normalizedEndpoint = Ascii.toLowerCase(endpoint);
    if (normalizedEndpoint.endsWith(":443")) {
      normalizedEndpoint = normalizedEndpoint.substring(0, normalizedEndpoint.length() - 4);
    }
    if (!InternetDomainName.isValid(normalizedEndpoint)) {
      return EndpointStatus.OUTSIDE_UNIVERSE;
    }

    String universeSuffix = "." + Ascii.toLowerCase(universeDomain);
    if (!normalizedEndpoint.endsWith(universeSuffix)) {
      return EndpointStatus.OUTSIDE_UNIVERSE;
    }

    // Strip the universe suffix and optional ".mtls" segment so mTLS variants (e.g.
    // *.rep.mtls.<universe>, *.p.mtls.<universe>, private.mtls.<universe>) are classified the same
    // as their non-mTLS counterparts.
    String hostPrefix =
        normalizedEndpoint.substring(0, normalizedEndpoint.length() - universeSuffix.length());
    if (hostPrefix.equals("mtls")) {
      return EndpointStatus.OUTSIDE_UNIVERSE;
    }
    if (hostPrefix.endsWith(".mtls")) {
      hostPrefix = hostPrefix.substring(0, hostPrefix.length() - ".mtls".length());
    }

    // Built-in Cloud Monitoring has no endpoint derivation for REP, named PSC, or
    // Private/Restricted Google Access VIPs within the universe and would otherwise silently
    // dial global monitoring.<universeDomain>:443.
    if (hostPrefix.equals("private")
        || hostPrefix.equals("restricted")
        || hostPrefix.endsWith(".rep")
        || hostPrefix.endsWith(".p")) {
      return EndpointStatus.UNSUPPORTED_IN_UNIVERSE;
    }

    return EndpointStatus.SUPPORTED;
  }

  private static boolean isBlank(@Nullable String value) {
    return value == null || value.trim().isEmpty();
  }

  @SuppressWarnings("deprecation")
  private static boolean isRefreshingEnabled(EnhancedBigtableStubSettings.Builder b) {
    return b.isRefreshingChannel();
  }

  private static void configureGrpcOtel(
      InstantiatingGrpcChannelProvider.Builder transportProvider, Metrics metrics) {
    @SuppressWarnings("rawtypes")
    ApiFunction<ManagedChannelBuilder, ManagedChannelBuilder> oldConfigurator =
        transportProvider.getChannelConfigurator();

    transportProvider.setChannelConfigurator(
        b -> {
          if (oldConfigurator != null) {
            b = oldConfigurator.apply(b);
          }
          return metrics.configureGrpcChannel(b);
        });
  }

  private BigtableClientContext(
      boolean isChild,
      Shim shim,
      ClientInfo clientInfo,
      ClientContext clientContext,
      Metrics metrics,
      ExecutorProvider backgroundExecutorProvider)
      throws IOException {
    this.isChild = isChild;
    this.sessionShim = shim;
    this.clientInfo = clientInfo;

    this.metrics = metrics;
    this.backgroundExecutorProvider = backgroundExecutorProvider;

    this.clientContext =
        clientContext.toBuilder().setTracerFactory(metrics.createTracerFactory(clientInfo)).build();
  }

  public ClientInfo getClientInfo() {
    return clientInfo;
  }

  public Metrics getMetrics() {
    return metrics;
  }

  public ClientContext getClientContext() {
    return this.clientContext;
  }

  public BigtableClientContext createChild(InstanceName instanceName, String appProfileId)
      throws IOException {
    ClientInfo childInfo =
        clientInfo.toBuilder().setInstanceName(instanceName).setAppProfileId(appProfileId).build();

    Shim childShim = sessionShim;
    if (sessionShim instanceof ShimImpl) {
      ShimImpl parentShim = (ShimImpl) sessionShim;
      childShim =
          ShimImpl.createForFactoryChild(
              childInfo,
              metrics,
              backgroundExecutorProvider.getExecutor(),
              parentShim.getUserCallbackExecutor(),
              parentShim.getChannelPool(),
              parentShim.getConfigManager(),
              parentShim.getFeatureFlags());
    }

    return new BigtableClientContext(
        true, childShim, childInfo, clientContext, metrics, backgroundExecutorProvider);
  }

  public void close() throws Exception {
    // Always close the shim: no-op for DisabledShim, closes session pools for factory children.
    sessionShim.close();

    if (isChild) {
      // Shared resources (metrics, executor, transport) are owned by the parent context.
      return;
    }

    for (BackgroundResource resource : clientContext.getBackgroundResources()) {
      resource.close();
    }
    metrics.close();

    if (backgroundExecutorProvider.shouldAutoClose()) {
      backgroundExecutorProvider.getExecutor().shutdown();
    }
  }

  @Nullable
  private static Credentials patchCredentials(String audience, @Nullable Credentials credentials) {
    URI audienceUri;
    try {
      audienceUri = new URI(audience);
    } catch (URISyntaxException e) {
      throw new IllegalStateException("invalid JWT audience", e);
    }

    if (!(credentials instanceof ServiceAccountJwtAccessCredentials)) {
      return credentials;
    }

    ServiceAccountJwtAccessCredentials jwtCreds = (ServiceAccountJwtAccessCredentials) credentials;
    return new JwtCredentialsWithAudience(jwtCreds, audienceUri);
  }

  private static void setupCookieHolder(
      InstantiatingGrpcChannelProvider.Builder transportProvider) {
    ApiFunction<ManagedChannelBuilder, ManagedChannelBuilder> oldChannelConfigurator =
        transportProvider.getChannelConfigurator();
    transportProvider.setChannelConfigurator(
        managedChannelBuilder -> {
          managedChannelBuilder.intercept(new CookiesInterceptor());

          if (oldChannelConfigurator != null) {
            managedChannelBuilder = oldChannelConfigurator.apply(managedChannelBuilder);
          }
          return managedChannelBuilder;
        });
  }

  // Validate up front so startup RPCs that bypass GrpcClientCalls (channel priming, DirectAccess
  // checks, and ShimImpl) cannot send credentials to a mismatched universe.
  @VisibleForTesting
  static void validateUniverseDomain(
      String configuredUniverseDomain, @Nullable Credentials credentials) throws IOException {
    // GDC-H has no universe domain; GAX skips validation for it.
    if (credentials instanceof GdchCredentials) {
      return;
    }
    // StubSettings.getEndpointContext() is package-private in GAX, and ClientContext's default call
    // context is only available after ClientContext.create() has already primed channels.
    EndpointContext endpointContext =
        EndpointContext.newBuilder()
            .setServiceName("bigtable")
            .setUniverseDomain(configuredUniverseDomain)
            .build();
    GrpcCallContext callContext =
        GrpcCallContext.createDefault().withEndpointContext(endpointContext);
    // withCredentials() rejects null; leaving it unset tells GAX to treat credentials as GDU.
    if (credentials != null) {
      callContext = callContext.withCredentials(credentials);
    }
    callContext.validateUniverseDomain();
  }

  public Shim getSessionShim() {
    return sessionShim;
  }
}

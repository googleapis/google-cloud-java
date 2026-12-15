/*
 * Copyright 2015 Google LLC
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

import static com.google.common.base.Preconditions.checkArgument;

import com.google.api.core.BetaApi;
import com.google.api.core.InternalApi;
import com.google.api.gax.rpc.EndpointContext;
import com.google.auth.Credentials;
import com.google.cloud.NoCredentials;
import com.google.cloud.ServiceDefaults;
import com.google.cloud.ServiceOptions;
import com.google.cloud.http.HttpTransportOptions;
import com.google.cloud.storage.GrpcStorageOptions.GrpcStorageDefaults;
import com.google.cloud.storage.HttpStorageOptions.HttpStorageDefaults;
import com.google.cloud.storage.HttpStorageOptions.HttpStorageFactory;
import com.google.cloud.storage.HttpStorageOptions.HttpStorageRpcFactory;
import com.google.cloud.storage.Retrying.DefaultRetrier;
import com.google.cloud.storage.Retrying.Retrier;
import com.google.cloud.storage.Retrying.RetryingDependencies;
import com.google.cloud.storage.Storage.BlobWriteOption;
import com.google.cloud.storage.TransportCompatibility.Transport;
import com.google.cloud.storage.spi.StorageRpcFactory;
import com.google.common.annotations.VisibleForTesting;
import com.google.common.base.MoreObjects;
import io.opentelemetry.api.OpenTelemetry;
import io.opentelemetry.api.metrics.MeterProvider;
import java.io.IOException;
import java.io.InputStream;
import java.io.ObjectInputStream;
import java.time.Duration;
import java.util.Locale;
import java.util.Properties;
import java.util.function.Function;
import java.util.logging.Logger;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;

public abstract class StorageOptions extends ServiceOptions<Storage, StorageOptions> {

  private static final long serialVersionUID = -7295846567928013233L;
  private static final String VERSION;
  private static volatile Function<String, String> envResolver = System::getenv;

  static {
    String tmp = "unresolved";
    final Properties props = new Properties();
    try {
      String resourcePath =
          String.format(
              Locale.US,
              "/META-INF/maven/%s/%s/pom.properties",
              "com.google.cloud",
              "google-cloud-storage");
      InputStream resourceAsStream = StorageOptions.class.getResourceAsStream(resourcePath);
      if (resourceAsStream == null) {
        // some classloaders don't like a leading slash
        resourceAsStream = StorageOptions.class.getResourceAsStream(resourcePath.substring(1));
      }
      if (resourceAsStream != null) {
        props.load(resourceAsStream);
        resourceAsStream.close();

        tmp = props.getProperty("version", "unknown-version");
      }
    } catch (IOException ignore) {
      // ignored
    }
    VERSION = tmp;
  }

  Retrier createRetrier() {
    return new DefaultRetrier(
        OtelStorageDecorator.retryContextDecorator(getOpenTelemetry()),
        RetryingDependencies.simple(getClock(), getRetrySettings()),
        getStorageClientMetrics());
  }

  /**
   * @deprecated Use {@link HttpStorageFactory}
   */
  @Deprecated
  public static class DefaultStorageFactory extends HttpStorageFactory {
    private static final long serialVersionUID = -7856840922014956661L;

    /**
     * @deprecated Use {@link HttpStorageDefaults#getDefaultServiceFactory()}
     */
    @Deprecated
    public DefaultStorageFactory() {
      super();
    }
  }

  /**
   * @deprecated Use {@link HttpStorageRpcFactory}
   */
  @Deprecated
  public static class DefaultStorageRpcFactory extends HttpStorageRpcFactory {
    private static final long serialVersionUID = -7856840922014956661L;

    /**
     * @deprecated Use {@link HttpStorageDefaults#getDefaultRpcFactory()}
     */
    @Deprecated
    public DefaultStorageRpcFactory() {
      super();
    }
  }

  public abstract static class Builder
      extends ServiceOptions.Builder<Storage, StorageOptions, Builder> {

    private @Nullable Boolean enableOtelMetrics = null;
    private @Nullable Boolean enableOtelDebugMetrics = null;
    private @Nullable MeterProvider meterProvider = null;
    private Duration metricInterval = Duration.ofSeconds(60);
    private boolean customOpenTelemetryConfigured = false;
    private boolean customMeterProviderConfigured = false;
    private boolean hostManuallySet = false;
    private @Nullable String explicitUniverseDomain = null;

    Builder() {
      setUseJwtAccessWithScope(false);
    }

    Builder(StorageOptions options) {
      super(options);
      this.hostManuallySet = !options.usesDefaultHost();
      this.explicitUniverseDomain = options.getUniverseDomain();
      this.enableOtelMetrics = options.getRawEnableOtelMetrics();
      this.enableOtelDebugMetrics = options.getRawEnableOtelDebugMetrics();
      this.meterProvider = options.getMeterProvider();
      this.metricInterval = options.metricInterval;
      this.customMeterProviderConfigured = options.isCustomMeterProviderConfigured();
      this.customOpenTelemetryConfigured = options.isCustomOpenTelemetryConfigured();
    }

    @Override
    public Builder setHost(String host) {
      this.hostManuallySet = host != null;
      return super.setHost(host);
    }

    @Override
    public Builder setUniverseDomain(String universeDomain) {
      super.setUniverseDomain(universeDomain);
      this.explicitUniverseDomain = universeDomain;
      return this;
    }

    /** Whether the host was set with {@link #setHost(String)}. */
    boolean isHostManuallySet() {
      return hostManuallySet;
    }

    /** Sets a host resolved by the builder itself, leaving {@link #isHostManuallySet()} as is. */
    Builder setResolvedHostInternal(@Nullable String host) {
      return super.setHost(host);
    }

    /** The universe domain set on this builder, or else the configured one, if any. */
    @Nullable String resolveBuilderUniverseDomain() {
      return StorageOptions.resolveConfiguredUniverseDomain(explicitUniverseDomain);
    }

    @Nullable Boolean getEnableOtelMetrics() {
      return enableOtelMetrics;
    }

    @Nullable Boolean getEnableOtelDebugMetrics() {
      return enableOtelDebugMetrics;
    }

    @Nullable MeterProvider getMeterProvider() {
      return meterProvider;
    }

    Duration getMetricInterval() {
      return metricInterval;
    }

    boolean isCustomOpenTelemetryConfigured() {
      return customOpenTelemetryConfigured;
    }

    void setCustomOpenTelemetryConfigured(boolean customOpenTelemetryConfigured) {
      this.customOpenTelemetryConfigured = customOpenTelemetryConfigured;
    }

    boolean isCustomMeterProviderConfigured() {
      return customMeterProviderConfigured;
    }

    public abstract Builder setStorageRetryStrategy(StorageRetryStrategy storageRetryStrategy);

    /**
     * @see BlobWriteSessionConfig
     * @see BlobWriteSessionConfigs
     * @see Storage#blobWriteSession(BlobInfo, BlobWriteOption...)
     * @see HttpStorageDefaults#getDefaultStorageWriterConfig()
     * @see GrpcStorageDefaults#getDefaultStorageWriterConfig()
     * @since 2.37.0 This new api is in preview and is subject to breaking changes.
     */
    @BetaApi
    public abstract StorageOptions.Builder setBlobWriteSessionConfig(
        @NonNull BlobWriteSessionConfig blobWriteSessionConfig);

    /**
     * Enable OpenTelemetry Tracing and provide an instance for the client to use.
     *
     * @param openTelemetry User defined instance of OpenTelemetry to be used by the library
     * @since 2.47.0 This new api is in preview and is subject to breaking changes.
     */
    @BetaApi
    public abstract StorageOptions.Builder setOpenTelemetry(OpenTelemetry openTelemetry);

    /**
     * Enable or disable OpenTelemetry client metrics.
     *
     * @param enableOtelMetrics whether OpenTelemetry client metrics should be enabled
     * @since 2.76.0 This new api is in preview and is subject to breaking changes.
     */
    @BetaApi
    public StorageOptions.Builder setEnableOtelMetrics(boolean enableOtelMetrics) {
      this.enableOtelMetrics = enableOtelMetrics;
      return this;
    }

    /**
     * Enable or disable OpenTelemetry debug client metrics.
     *
     * @param enableOtelDebugMetrics whether OpenTelemetry debug client metrics should be enabled
     * @since 2.76.0 This new api is in preview and is subject to breaking changes.
     */
    @BetaApi
    public StorageOptions.Builder setEnableOtelDebugMetrics(boolean enableOtelDebugMetrics) {
      this.enableOtelDebugMetrics = enableOtelDebugMetrics;
      return this;
    }

    /**
     * Set a custom {@link MeterProvider} for recording client metrics.
     *
     * @param meterProvider custom MeterProvider to use, or null to use the default
     * @since 2.76.0 This new api is in preview and is subject to breaking changes.
     */
    @BetaApi
    public StorageOptions.Builder setMeterProvider(@Nullable MeterProvider meterProvider) {
      this.meterProvider = meterProvider;
      this.customMeterProviderConfigured = meterProvider != null;
      return this;
    }

    /**
     * Set the metric export interval for periodic metric reading.
     *
     * <p>When using the default Cloud Monitoring exporter, the interval must be at least 60 seconds
     * (1 minute). Intervals less than 60 seconds are permitted only when a custom {@link
     * MeterProvider} is configured via {@link #setMeterProvider(MeterProvider)} or explicit
     * OpenTelemetry is configured via {@link #setOpenTelemetry(OpenTelemetry)}.
     *
     * @param metricInterval interval duration
     * @since 2.76.0 This new api is in preview and is subject to breaking changes.
     */
    @BetaApi
    public StorageOptions.Builder setMetricInterval(Duration metricInterval) {
      checkArgument(
          metricInterval != null && !metricInterval.isNegative() && !metricInterval.isZero(),
          "metricInterval must be positive");
      this.metricInterval = metricInterval;
      return this;
    }

    @Override
    public abstract StorageOptions build();
  }

  private static final Logger LOGGER = Logger.getLogger(StorageOptions.class.getName());

  private final boolean enableOtelMetrics;
  private final boolean enableOtelDebugMetrics;
  @Nullable private final Boolean rawEnableOtelMetrics;
  @Nullable private final Boolean rawEnableOtelDebugMetrics;
  private transient MeterProvider meterProvider;
  private final Duration metricInterval;
  private final boolean customMeterProviderConfigured;
  private final boolean customOpenTelemetryConfigured;
  @Nullable private transient StorageClientMetrics storageClientMetrics;
  private transient boolean storageClientMetricsInitialized;
  private transient boolean storageClientMetricsClosed;
  private transient int storageClientMetricsUsers;
  private transient boolean storageClientMetricsPinned;

  StorageOptions(Builder builder, StorageDefaults serviceDefaults) {
    super(StorageFactory.class, StorageRpcFactory.class, builder, serviceDefaults);
    this.rawEnableOtelMetrics = builder.getEnableOtelMetrics();
    this.rawEnableOtelDebugMetrics = builder.getEnableOtelDebugMetrics();
    this.enableOtelMetrics =
        StorageMetricsConfig.isEnableOtelMetrics(builder.getEnableOtelMetrics());
    this.enableOtelDebugMetrics =
        this.enableOtelMetrics
            && StorageMetricsConfig.isEnableOtelDebugMetrics(builder.getEnableOtelDebugMetrics());
    this.meterProvider = builder.getMeterProvider();
    this.customMeterProviderConfigured =
        builder.isCustomMeterProviderConfigured() || builder.getMeterProvider() != null;
    this.customOpenTelemetryConfigured = builder.isCustomOpenTelemetryConfigured();
    this.metricInterval =
        builder.getMetricInterval() != null ? builder.getMetricInterval() : Duration.ofSeconds(60);
    boolean hasCustomOtelOrMeterProvider =
        this.customMeterProviderConfigured || this.customOpenTelemetryConfigured;
    if (!hasCustomOtelOrMeterProvider && this.metricInterval != null) {
      checkArgument(
          this.metricInterval.compareTo(Duration.ofSeconds(60)) >= 0,
          "Metric export interval cannot be less than 60 seconds when using Cloud Monitoring"
              + " exporter");
    }
  }

  @VisibleForTesting
  static void setEnvResolverForTesting(Function<String, String> testEnv) {
    envResolver = testEnv != null ? testEnv : System::getenv;
  }

  @VisibleForTesting
  static void resetEnvResolverForTesting() {
    envResolver = System::getenv;
  }

  /**
   * Returns the explicitly configured or environment universe domain, or {@code null} if unset.
   *
   * @throws IllegalArgumentException if the resolved universe domain is empty
   */
  private static @Nullable String resolveConfiguredUniverseDomain(
      @Nullable String explicitUniverseDomain) {
    String resolved =
        explicitUniverseDomain != null
            ? explicitUniverseDomain
            : envResolver.apply(EndpointContext.GOOGLE_CLOUD_UNIVERSE_DOMAIN);
    if (resolved != null && resolved.isEmpty()) {
      throw new IllegalArgumentException("The universe domain cannot be empty");
    }
    return resolved;
  }

  @Nullable String getConfiguredUniverseDomain() {
    return resolveConfiguredUniverseDomain(getUniverseDomain());
  }

  @NonNull String getResolvedUniverseDomain() {
    return MoreObjects.firstNonNull(
        getConfiguredUniverseDomain(), Credentials.GOOGLE_DEFAULT_UNIVERSE);
  }

  @Override
  @InternalApi
  public String resolveUniverseDomain() {
    return getResolvedUniverseDomain();
  }

  /**
   * Whether {@link #getHost()} is the host this transport derives from {@link
   * #getResolvedUniverseDomain()} when no host is set with {@link Builder#setHost(String)}.
   */
  boolean usesDefaultHost() {
    return false;
  }

  @Nullable Boolean getRawEnableOtelMetrics() {
    return rawEnableOtelMetrics;
  }

  @Nullable Boolean getRawEnableOtelDebugMetrics() {
    return rawEnableOtelDebugMetrics;
  }

  boolean isCustomMeterProviderConfigured() {
    return customMeterProviderConfigured;
  }

  boolean isCustomOpenTelemetryConfigured() {
    return customOpenTelemetryConfigured;
  }

  private void readObject(ObjectInputStream in) throws IOException, ClassNotFoundException {
    in.defaultReadObject();
    if (this.customMeterProviderConfigured || this.meterProvider != null) {
      LOGGER.warning(
          "Custom MeterProvider is transient and cannot be serialized across workers; falling back"
              + " to default provider.");
    }
  }

  abstract static class StorageDefaults implements ServiceDefaults<Storage, StorageOptions> {}

  /**
   * @deprecated Use {@link HttpStorageDefaults#getDefaultTransportOptions()}
   */
  @Deprecated
  public static HttpTransportOptions getDefaultHttpTransportOptions() {
    return HttpStorageOptions.defaults().getDefaultTransportOptions();
  }

  // Project ID is only required for creating buckets, so we don't require it for creating the
  // service.
  @Override
  protected boolean projectIdRequired() {
    return false;
  }

  @Override
  public String getLibraryVersion() {
    return VERSION;
  }

  /* This can break at any time, the value produce is intended to be informative not authoritative */
  @InternalApi
  public static String version() {
    return VERSION;
  }

  /**
   * @since 2.47.0 This new api is in preview and is subject to breaking changes.
   */
  @BetaApi
  public abstract OpenTelemetry getOpenTelemetry();

  /**
   * Whether OpenTelemetry client metrics are enabled.
   *
   * @since 2.76.0 This new api is in preview and is subject to breaking changes.
   */
  @BetaApi
  public boolean isEnableOtelMetrics() {
    return enableOtelMetrics;
  }

  /**
   * Whether OpenTelemetry debug client metrics are enabled.
   *
   * @since 2.76.0 This new api is in preview and is subject to breaking changes.
   */
  @BetaApi
  public boolean isEnableOtelDebugMetrics() {
    return enableOtelDebugMetrics;
  }

  /**
   * The {@link MeterProvider} configured for recording client metrics.
   *
   * @since 2.76.0 This new api is in preview and is subject to breaking changes.
   */
  @BetaApi
  public @Nullable MeterProvider getMeterProvider() {
    return meterProvider;
  }

  @Nullable
  synchronized StorageClientMetrics getStorageClientMetrics() {
    // Callers outside acquire/release hold no lease, so pin the instance to keep a failing
    // acquirer from closing it.
    StorageClientMetrics metrics = getOrInitStorageClientMetrics();
    if (metrics != null) {
      storageClientMetricsPinned = true;
    }
    return metrics;
  }

  /**
   * Acquires {@link #storageClientMetrics} for client initialization, creating it if needed.
   * Callers that fail before returning a live client must pass the returned instance to {@link
   * #releaseStorageClientMetrics(StorageClientMetrics)} so metrics are only closed and cleared when
   * no concurrent caller or live client is still using them.
   */
  @Nullable
  synchronized StorageClientMetrics acquireStorageClientMetrics() {
    StorageClientMetrics metrics = getOrInitStorageClientMetrics();
    if (metrics != null) {
      storageClientMetricsUsers++;
    }
    return metrics;
  }

  @Nullable
  private StorageClientMetrics getOrInitStorageClientMetrics() {
    if (!isEnableOtelMetrics() || storageClientMetricsClosed) {
      return null;
    }
    if (storageClientMetrics == null && !storageClientMetricsInitialized) {
      storageClientMetrics = StorageClientMetrics.fromOptions(this);
      storageClientMetricsInitialized = true;
    }
    return storageClientMetrics;
  }

  @VisibleForTesting
  synchronized boolean hasInitializedStorageClientMetrics() {
    return storageClientMetrics != null;
  }

  synchronized void releaseStorageClientMetrics(@Nullable StorageClientMetrics expected) {
    if (expected == null || storageClientMetrics != expected) {
      return;
    }
    storageClientMetricsUsers--;
    if (storageClientMetricsPinned || storageClientMetricsUsers > 0) {
      return;
    }
    try {
      expected.close();
    } finally {
      storageClientMetrics = null;
      storageClientMetricsInitialized = false;
    }
  }

  synchronized void closeStorageClientMetrics() {
    storageClientMetricsClosed = true;
    if (storageClientMetrics != null) {
      try {
        storageClientMetrics.close();
      } finally {
        storageClientMetrics = null;
      }
    }
  }

  /**
   * The metric export interval configured for periodic metric reading.
   *
   * @since 2.76.0 This new api is in preview and is subject to breaking changes.
   */
  @BetaApi
  public Duration getMetricInterval() {
    Duration interval = metricInterval != null ? metricInterval : Duration.ofSeconds(60);
    if (meterProvider == null && !customOpenTelemetryConfigured) {
      if (interval.compareTo(Duration.ofSeconds(60)) < 0) {
        return Duration.ofSeconds(60);
      }
    }
    return interval;
  }

  @SuppressWarnings("unchecked")
  @Override
  public abstract StorageOptions.Builder toBuilder();

  @Override
  public abstract int hashCode();

  @Override
  public abstract boolean equals(Object obj);

  /**
   * Returns a default {@code StorageOptions} instance. The default instance will use JSON over HTTP
   * for its transport.
   */
  @TransportCompatibility(Transport.HTTP)
  public static StorageOptions getDefaultInstance() {
    return HttpStorageOptions.newBuilder().build();
  }

  /**
   * Returns a unauthenticated {@code StorageOptions} instance. The returned instance will use JSON
   * over HTTP for its transport.
   */
  @TransportCompatibility(Transport.HTTP)
  public static StorageOptions getUnauthenticatedInstance() {
    return HttpStorageOptions.newBuilder().setCredentials(NoCredentials.getInstance()).build();
  }

  /** The returned instance will use JSON over HTTP for its transport. */
  @TransportCompatibility(Transport.HTTP)
  public static StorageOptions.Builder newBuilder() {
    return http();
  }

  /**
   * Builder factory method which will create a JSON over HTTP specific instance of storage options.
   *
   * @since 2.14.0
   */
  @TransportCompatibility(Transport.HTTP)
  public static HttpStorageOptions.Builder http() {
    return HttpStorageOptions.newBuilder();
  }

  /**
   * Builder factory method which will create a gRPC specific instance of storage options.
   *
   * <p>Google Cloud Storage is in Private Preview for a gRPC centric transport.
   *
   * @since 2.14.0
   */
  @TransportCompatibility(Transport.GRPC)
  public static GrpcStorageOptions.Builder grpc() {
    return GrpcStorageOptions.newBuilder();
  }
}

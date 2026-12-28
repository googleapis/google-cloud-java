/*
 * Copyright 2017 Google LLC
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

package com.google.cloud.firestore;

import com.google.api.core.ApiFunction;
import com.google.api.core.BetaApi;
import com.google.api.core.InternalApi;
import com.google.api.gax.core.CredentialsProvider;
import com.google.api.gax.core.FixedCredentialsProvider;
import com.google.api.gax.core.GoogleCredentialsProvider;
import com.google.api.gax.grpc.InstantiatingGrpcChannelProvider;
import com.google.api.gax.rpc.TransportChannelProvider;
import com.google.api.gax.tracing.ApiTracerFactory;
import com.google.auth.Credentials;
import com.google.cloud.ServiceDefaults;
import com.google.cloud.ServiceOptions;
import com.google.cloud.TransportOptions;
import com.google.cloud.firestore.spi.v1.FirestoreRpc;
import com.google.cloud.firestore.spi.v1.GrpcFirestoreRpc;
import com.google.cloud.firestore.telemetry.CompositeApiTracerFactory;
import com.google.cloud.firestore.telemetry.MetricsUtil;
import com.google.cloud.firestore.v1.FirestoreSettings;
import com.google.cloud.grpc.GrpcTransportOptions;
import com.google.common.base.Preconditions;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import io.grpc.ManagedChannelBuilder;
import java.io.IOException;
import java.net.URI;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/** A Factory class to create new Firestore instances. */
public final class FirestoreOptions extends ServiceOptions<Firestore, FirestoreOptions> {

  private static final String API_SHORT_NAME = "Firestore";
  private static final Set<String> SCOPES =
      ImmutableSet.<String>builder()
          .add("https://www.googleapis.com/auth/cloud-platform")
          .add("https://www.googleapis.com/auth/datastore")
          .build();
  private static final long serialVersionUID = -5853552236134770090L;

  private static final String FIRESTORE_EMULATOR_SYSTEM_VARIABLE = "FIRESTORE_EMULATOR_HOST";

  private final String databaseId;
  private final TransportChannelProvider channelProvider;
  private final boolean hasCustomChannelProvider;
  private final CredentialsProvider credentialsProvider;
  private final String emulatorHost;
  private final boolean alwaysUseImplicitOrderBy;
  private final transient @Nonnull FirestoreOpenTelemetryOptions openTelemetryOptions;
  private final transient @Nonnull com.google.cloud.firestore.telemetry.TraceUtil traceUtil;
  private final transient @Nonnull com.google.cloud.firestore.telemetry.MetricsUtil metricsUtil;
  private final ImmutableList<String> requestTags;

  public static class DefaultFirestoreFactory implements FirestoreFactory {

    private static final FirestoreFactory INSTANCE = new DefaultFirestoreFactory();

    @Nonnull
    @Override
    public Firestore create(@Nonnull FirestoreOptions options) {
      return new FirestoreImpl(options);
    }
  }

  /** Returns a default {@code FirestoreOptions} instance. */
  public static FirestoreOptions getDefaultInstance() {
    return newBuilder().build();
  }

  public static class DefaultFirestoreRpcFactory implements FirestoreRpcFactory {

    private static final FirestoreRpcFactory INSTANCE = new DefaultFirestoreRpcFactory();

    @Nonnull
    @Override
    public FirestoreRpc create(@Nonnull FirestoreOptions options) {
      try {
        return new GrpcFirestoreRpc(options);
      } catch (IOException e) {
        throw FirestoreException.forIOException(e, false);
      }
    }
  }

  @Override
  protected boolean projectIdRequired() {
    return false;
  }

  @Override
  protected String getDefaultHost() {
    return FirestoreDefaults.INSTANCE.getHost();
  }

  @InternalApi
  @Override
  public ApiTracerFactory getApiTracerFactory() {
    List<ApiTracerFactory> apiTracerFactories = new ArrayList<>();
    // Prefer any direct ApiTracerFactory that might have been set on the builder.
    if (super.getApiTracerFactory() != null) {
      apiTracerFactories.add(super.getApiTracerFactory());
    }
    // Add Metrics Tracer factory if built-in metrics are enabled.
    metricsUtil.addMetricsTracerFactory(apiTracerFactories);

    if (apiTracerFactories.isEmpty()) {
      return null;
    }
    return new CompositeApiTracerFactory(apiTracerFactories);
  }

  public String getDatabaseId() {
    return databaseId;
  }

  public CredentialsProvider getCredentialsProvider() {
    return credentialsProvider;
  }

  public TransportChannelProvider getTransportChannelProvider() {
    return channelProvider;
  }

  public String getEmulatorHost() {
    return emulatorHost;
  }

  public boolean isAlwaysUseImplicitOrderBy() {
    return alwaysUseImplicitOrderBy;
  }

  @Nonnull
  com.google.cloud.firestore.telemetry.TraceUtil getTraceUtil() {
    return traceUtil;
  }

  @Nonnull
  com.google.cloud.firestore.telemetry.MetricsUtil getMetricsUtil() {
    return metricsUtil;
  }

  /**
   * Returns the request tags that are attached to every request sent by the Firestore client
   * created from these options, except for real-time listener streams.
   *
   * @see Builder#setRequestTags(List)
   */
  @BetaApi
  @Nonnull
  public List<String> getRequestTags() {
    return requestTags;
  }

  @Nonnull
  public FirestoreOpenTelemetryOptions getOpenTelemetryOptions() {
    return openTelemetryOptions;
  }

  public static class Builder extends ServiceOptions.Builder<Firestore, FirestoreOptions, Builder> {

    @Nullable private String databaseId = null;
    @Nullable private TransportChannelProvider channelProvider = null;
    private boolean hasCustomChannelProvider = false;
    @Nullable private CredentialsProvider credentialsProvider = null;
    @Nullable private String emulatorHost = null;
    private boolean alwaysUseImplicitOrderBy = false;
    @Nullable private FirestoreOpenTelemetryOptions openTelemetryOptions = null;
    @Nonnull private ImmutableList<String> requestTags = ImmutableList.of();

    private Builder() {}

    private Builder(FirestoreOptions options) {
      super(options);
      this.databaseId = options.databaseId;
      this.channelProvider = options.channelProvider;
      this.hasCustomChannelProvider = options.hasCustomChannelProvider;
      this.credentialsProvider = options.credentialsProvider;
      this.emulatorHost = options.emulatorHost;
      this.alwaysUseImplicitOrderBy = options.alwaysUseImplicitOrderBy;
      this.openTelemetryOptions = options.openTelemetryOptions;
      this.requestTags = options.requestTags;
    }

    /**
     * Sets the service host. Setting {@code null} or the default endpoint ({@link
     * FirestoreSettings#getDefaultEndpoint()}) resets an auto-generated channel provider so the
     * endpoint is resolved from the configured universe domain.
     *
     * @param host The service host, or {@code null} to use the default host.
     * @return the builder
     */
    @Nonnull
    @Override
    public Builder setHost(@Nullable String host) {
      if (!this.hasCustomChannelProvider) {
        this.channelProvider = null;
      }
      return super.setHost(host);
    }

    /**
     * Sets the {@link TransportOptions} to use with this Firestore client.
     *
     * @param transportOptions A GrpcTransportOptions object that defines the transport options for
     *     this client.
     */
    @Nonnull
    @Override
    public Builder setTransportOptions(@Nonnull TransportOptions transportOptions) {
      if (!(transportOptions instanceof GrpcTransportOptions)) {
        throw new IllegalArgumentException(
            "Only GRPC transport is allowed for " + API_SHORT_NAME + ".");
      }
      super.setTransportOptions(transportOptions);
      return this;
    }

    /**
     * Sets the {@link TransportChannelProvider} to use with this Firestore client.
     *
     * @param channelProvider A InstantiatingGrpcChannelProvider object that defines the transport
     *     provider for this client.
     */
    @Nonnull
    public Builder setChannelProvider(@Nonnull TransportChannelProvider channelProvider) {
      if (!(channelProvider instanceof InstantiatingGrpcChannelProvider)) {
        throw new IllegalArgumentException(
            "Only GRPC channels are allowed for " + API_SHORT_NAME + ".");
      }
      this.channelProvider = channelProvider;
      this.hasCustomChannelProvider = true;
      return this;
    }

    /**
     * Sets the {@link CredentialsProvider} to use with this Firestore client.
     *
     * @param credentialsProvider A CredentialsProvider object that defines the credential provider
     *     for this client.
     */
    @Nonnull
    public Builder setCredentialsProvider(@Nonnull CredentialsProvider credentialsProvider) {
      this.credentialsProvider = credentialsProvider;
      return this;
    }

    /**
     * Sets the emulator host to use with this Firestore client. The value passed to this method
     * will take precedent if the {@code FIRESTORE_EMULATOR_HOST} environment variable is also set.
     *
     * @param emulatorHost The Firestore emulator host to use with this client.
     */
    public Builder setEmulatorHost(@Nonnull String emulatorHost) {
      this.emulatorHost = emulatorHost;
      return this;
    }

    /**
     * Sets whether to always include implicit order by clauses in the query request (e.g., for
     * inequality queries).
     *
     * <p>By default, the SDK only sends explicit order by clauses and relies on the backend to
     * append implicit ones (unless cursors are used). Firestore Enterprise edition, however, does
     * not automatically append these clauses because it does not require an index for every query.
     * This option allows users to opt-in to having the SDK always append the implicit order by
     * clauses, ensuring behavior consistent with standard edition.
     *
     * <p>Setting this option to true against Standard Edition is essentially a no-op as Standard
     * Edition automatically apply implicit orderby from the backend.
     *
     * @param alwaysUseImplicitOrderBy Whether to always include implicit order by clauses.
     */
    public Builder setAlwaysUseImplicitOrderBy(boolean alwaysUseImplicitOrderBy) {
      this.alwaysUseImplicitOrderBy = alwaysUseImplicitOrderBy;
      return this;
    }

    /**
     * Sets the database ID to use with this Firestore client.
     *
     * @param databaseId The Firestore database ID to use with this client.
     */
    public Builder setDatabaseId(@Nonnull String databaseId) {
      this.databaseId = databaseId;
      return this;
    }

    /**
     * Sets the request tags to attach to every request sent by the Firestore client created from
     * these options.
     *
     * <p>Request tags are free-form strings (for example, {@code "service=checkout"}) that can be
     * used to break down usage in Firestore Usage Insights. They are sent in addition to any
     * request-level tags passed through {@link FirestoreExecutionOptions}; request-level tags are
     * sent first.
     *
     * <p>Request tags are not sent on the streams used by real-time listeners (for example, {@link
     * DocumentReference#addSnapshotListener}).
     *
     * @param requestTags the request tags to set
     * @return this builder
     */
    @BetaApi
    @Nonnull
    public Builder setRequestTags(@Nonnull List<String> requestTags) {
      Preconditions.checkNotNull(requestTags, "requestTags");
      this.requestTags = ImmutableList.copyOf(requestTags);
      return this;
    }

    /**
     * Sets the {@link FirestoreOpenTelemetryOptions} to be used for this Firestore instance.
     *
     * @param openTelemetryOptions The `FirestoreOpenTelemetryOptions` to use.
     */
    @Nonnull
    public Builder setOpenTelemetryOptions(
        @Nonnull FirestoreOpenTelemetryOptions openTelemetryOptions) {
      if (!this.hasCustomChannelProvider) {
        this.channelProvider = null;
      }
      this.openTelemetryOptions = openTelemetryOptions;
      return this;
    }

    @Override
    @Nonnull
    public FirestoreOptions build() {
      if (this.credentials == null && this.credentialsProvider != null) {
        try {
          this.setCredentials(credentialsProvider.getCredentials());
        } catch (IOException e) {
          throw new RuntimeException("Failed to obtain credentials", e);
        }
      }

      if (this.openTelemetryOptions == null) {
        this.setOpenTelemetryOptions(FirestoreOpenTelemetryOptions.newBuilder().build());
      }

      // Override credentials and channel provider if we are using the emulator.
      if (emulatorHost == null) {
        emulatorHost = System.getenv(FIRESTORE_EMULATOR_SYSTEM_VARIABLE);
      }
      if (emulatorHost != null) {
        // Try creating a host in order to validate that the host name is valid.
        try {
          String hostUrlString = "http://" + emulatorHost;
          URI.create(hostUrlString);
        } catch (Exception e) {
          throw new IllegalArgumentException(
              "Value: '"
                  + emulatorHost
                  + "' for property "
                  + FIRESTORE_EMULATOR_SYSTEM_VARIABLE
                  + " is not a valid host",
              e);
        }

        // Setting the channel provider to use plaintext turns off SSL.
        this.setChannelProvider(
            InstantiatingGrpcChannelProvider.newBuilder()
                .setEndpoint(emulatorHost)
                .setChannelConfigurator(ManagedChannelBuilder::usePlaintext)
                .build());
        // Use a `CredentialProvider` to match the Firebase Admin SDK, which prevents the Admin SDK
        // from overwriting the Emulator credentials.
        this.setCredentialsProvider(FixedCredentialsProvider.create(new EmulatorCredentials()));
      }

      return new FirestoreOptions(this);
    }
  }

  public static class EmulatorCredentials extends Credentials {
    private final Map<String, List<String>> HEADERS =
        ImmutableMap.of("Authorization", Collections.singletonList("Bearer owner"));

    @Override
    public String getAuthenticationType() {
      return "Unauthenticated";
    }

    @Override
    public Map<String, List<String>> getRequestMetadata(URI uri) {
      return HEADERS;
    }

    @Override
    public boolean hasRequestMetadata() {
      return true;
    }

    @Override
    public boolean hasRequestMetadataOnly() {
      return true;
    }

    @Override
    public void refresh() {}
  }

  @InternalApi("This class should only be extended within google-cloud-java")
  protected FirestoreOptions(Builder builder) {
    super(FirestoreFactory.class, FirestoreRpcFactory.class, builder, new FirestoreDefaults());

    // FirestoreOptions must contain non-null open-telemetry options.
    // If the builder doesn't have any open-telemetry options, use a default (disabled) one.
    this.openTelemetryOptions =
        builder.openTelemetryOptions != null
            ? builder.openTelemetryOptions
            : FirestoreOpenTelemetryOptions.newBuilder().build();
    this.traceUtil = com.google.cloud.firestore.telemetry.TraceUtil.getInstance(this);

    this.databaseId =
        builder.databaseId != null
            ? builder.databaseId
            : FirestoreDefaults.INSTANCE.getDatabaseId();

    // Set up the `MetricsUtil` instance after the database ID has been set.
    this.metricsUtil = MetricsUtil.getInstance(this);
    this.requestTags = builder.requestTags;

    this.hasCustomChannelProvider = builder.hasCustomChannelProvider;
    if (builder.channelProvider == null) {
      InstantiatingGrpcChannelProvider.Builder channelProviderBuilder =
          FirestoreSettings.defaultGrpcTransportProviderBuilder();
      // Only pin the endpoint when a custom host is configured; otherwise leave it unset
      // so GAX resolves firestore.<universeDomain>:443 automatically.
      if (getHost() != null && !FirestoreSettings.getDefaultEndpoint().equals(getHost())) {
        channelProviderBuilder.setEndpoint(getHost());
      }
      ApiFunction<ManagedChannelBuilder, ManagedChannelBuilder> channelConfigurator =
          this.traceUtil.getChannelConfigurator();
      if (channelConfigurator != null) {
        // Intercept the grpc channel calls to add telemetry info.
        channelProviderBuilder.setChannelConfigurator(channelConfigurator);
      }
      this.channelProvider = channelProviderBuilder.build();
    } else {
      this.channelProvider = builder.channelProvider;
    }

    this.credentialsProvider =
        builder.credentialsProvider != null
            ? builder.credentialsProvider
            : GrpcTransportOptions.setUpCredentialsProvider(this);

    this.emulatorHost = builder.emulatorHost;
    this.alwaysUseImplicitOrderBy = builder.alwaysUseImplicitOrderBy;
  }

  private static class FirestoreDefaults implements ServiceDefaults<Firestore, FirestoreOptions> {
    private static final FirestoreDefaults INSTANCE = new FirestoreDefaults();

    private final String HOST = FirestoreSettings.getDefaultEndpoint();
    private final String DATABASE_ID = "(default)";
    private final TransportOptions TRANSPORT_OPTIONS = getDefaultTransportOptionsBuilder().build();

    @Nonnull
    String getHost() {
      return HOST;
    }

    @Nonnull
    String getDatabaseId() {
      return DATABASE_ID;
    }

    @Nonnull
    @Override
    public FirestoreFactory getDefaultServiceFactory() {
      return DefaultFirestoreFactory.INSTANCE;
    }

    @Nonnull
    @Override
    public FirestoreRpcFactory getDefaultRpcFactory() {
      return DefaultFirestoreRpcFactory.INSTANCE;
    }

    @Nonnull
    @Override
    public TransportOptions getDefaultTransportOptions() {
      return TRANSPORT_OPTIONS;
    }
  }

  @Nonnull
  public static GrpcTransportOptions.Builder getDefaultTransportOptionsBuilder() {
    return GrpcTransportOptions.newBuilder();
  }

  @Nonnull
  public static InstantiatingGrpcChannelProvider.Builder
      getDefaultTransportChannelProviderBuilder() {
    return FirestoreSettings.defaultGrpcTransportProviderBuilder();
  }

  @Nonnull
  public static GoogleCredentialsProvider.Builder getDefaultCredentialsProviderBuilder() {
    return FirestoreSettings.defaultCredentialsProviderBuilder();
  }

  @Override
  protected Set<String> getScopes() {
    return SCOPES;
  }

  FirestoreRpc getFirestoreRpc() {
    return (FirestoreRpc) getRpc();
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    FirestoreOptions that = (FirestoreOptions) o;
    return Objects.equals(databaseId, that.databaseId)
        && Objects.equals(channelProvider, that.channelProvider)
        && Objects.equals(getUniverseDomain(), that.getUniverseDomain())
        && Objects.equals(requestTags, that.requestTags)
        && baseEquals(that);
  }

  @Override
  public int hashCode() {
    return Objects.hash(
        databaseId, channelProvider, getUniverseDomain(), requestTags, baseHashCode());
  }

  @Nonnull
  @SuppressWarnings("unchecked")
  @Override
  public Builder toBuilder() {
    return new Builder(this);
  }

  @Nonnull
  public static Builder newBuilder() {
    return new Builder();
  }
}

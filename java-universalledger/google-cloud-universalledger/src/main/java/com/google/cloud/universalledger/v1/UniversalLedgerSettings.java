/*
 * Copyright 2026 Google LLC
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.google.cloud.universalledger.v1;

import static com.google.cloud.universalledger.v1.UniversalLedgerClient.ListEndpointsPagedResponse;

import com.google.api.core.ApiFunction;
import com.google.api.core.BetaApi;
import com.google.api.gax.core.GoogleCredentialsProvider;
import com.google.api.gax.core.InstantiatingExecutorProvider;
import com.google.api.gax.grpc.InstantiatingGrpcChannelProvider;
import com.google.api.gax.httpjson.InstantiatingHttpJsonChannelProvider;
import com.google.api.gax.rpc.ApiClientHeaderProvider;
import com.google.api.gax.rpc.ClientContext;
import com.google.api.gax.rpc.ClientSettings;
import com.google.api.gax.rpc.PagedCallSettings;
import com.google.api.gax.rpc.TransportChannelProvider;
import com.google.api.gax.rpc.UnaryCallSettings;
import com.google.cloud.universalledger.v1.stub.UniversalLedgerStubSettings;
import java.io.IOException;
import java.util.List;
import javax.annotation.Generated;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

// AUTO-GENERATED DOCUMENTATION AND CLASS.
/**
 * Settings class to configure an instance of {@link UniversalLedgerClient}.
 *
 * <p>The default instance has everything set to sensible defaults:
 *
 * <ul>
 *   <li>The default service address (universalledger.googleapis.com) and default port (443) are
 *       used.
 *   <li>Credentials are acquired automatically through Application Default Credentials.
 *   <li>Retries are configured for idempotent methods but not for non-idempotent methods.
 * </ul>
 *
 * <p>The builder of this class is recursive, so contained classes are themselves builders. When
 * build() is called, the tree of builders is called to create the complete settings object.
 *
 * <p>For example, to set the <a
 * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.retrying.RetrySettings">RetrySettings</a>
 * of submitTransaction:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * UniversalLedgerSettings.Builder universalLedgerSettingsBuilder =
 *     UniversalLedgerSettings.newBuilder();
 * universalLedgerSettingsBuilder
 *     .submitTransactionSettings()
 *     .setRetrySettings(
 *         universalLedgerSettingsBuilder
 *             .submitTransactionSettings()
 *             .getRetrySettings()
 *             .toBuilder()
 *             .setInitialRetryDelayDuration(Duration.ofSeconds(1))
 *             .setInitialRpcTimeoutDuration(Duration.ofSeconds(5))
 *             .setMaxAttempts(5)
 *             .setMaxRetryDelayDuration(Duration.ofSeconds(30))
 *             .setMaxRpcTimeoutDuration(Duration.ofSeconds(60))
 *             .setRetryDelayMultiplier(1.3)
 *             .setRpcTimeoutMultiplier(1.5)
 *             .setTotalTimeoutDuration(Duration.ofSeconds(300))
 *             .build());
 * UniversalLedgerSettings universalLedgerSettings = universalLedgerSettingsBuilder.build();
 * }</pre>
 *
 * <p>Please refer to the <a href="https://docs.cloud.google.com/java/docs/client-retries">Client
 * Side Retry Guide</a> for additional support in setting retries.
 */
@NullMarked
@Generated("by gapic-generator-java")
public class UniversalLedgerSettings extends ClientSettings<UniversalLedgerSettings> {

  /** Returns the object with the settings used for calls to submitTransaction. */
  public UnaryCallSettings<SubmitTransactionRequest, SubmitTransactionResponse>
      submitTransactionSettings() {
    return ((UniversalLedgerStubSettings) getStubSettings()).submitTransactionSettings();
  }

  /** Returns the object with the settings used for calls to listEndpoints. */
  public PagedCallSettings<ListEndpointsRequest, ListEndpointsResponse, ListEndpointsPagedResponse>
      listEndpointsSettings() {
    return ((UniversalLedgerStubSettings) getStubSettings()).listEndpointsSettings();
  }

  /** Returns the object with the settings used for calls to getEndpoint. */
  public UnaryCallSettings<GetEndpointRequest, Endpoint> getEndpointSettings() {
    return ((UniversalLedgerStubSettings) getStubSettings()).getEndpointSettings();
  }

  /** Returns the object with the settings used for calls to submitOperationalTransaction. */
  public UnaryCallSettings<
          SubmitOperationalTransactionRequest, SubmitOperationalTransactionResponse>
      submitOperationalTransactionSettings() {
    return ((UniversalLedgerStubSettings) getStubSettings()).submitOperationalTransactionSettings();
  }

  /**
   * Returns the object with the settings used for calls to queryTransactionState.
   *
   * @deprecated This method is deprecated and will be removed in the next major version update.
   */
  @Deprecated
  public UnaryCallSettings<QueryTransactionStateRequest, QueryTransactionStateResponse>
      queryTransactionStateSettings() {
    return ((UniversalLedgerStubSettings) getStubSettings()).queryTransactionStateSettings();
  }

  /**
   * Returns the object with the settings used for calls to queryAccount.
   *
   * @deprecated This method is deprecated and will be removed in the next major version update.
   */
  @Deprecated
  public UnaryCallSettings<QueryAccountRequest, QueryAccountResponse> queryAccountSettings() {
    return ((UniversalLedgerStubSettings) getStubSettings()).queryAccountSettings();
  }

  /** Returns the object with the settings used for calls to queryData. */
  public UnaryCallSettings<QueryDataRequest, QueryDataResponse> queryDataSettings() {
    return ((UniversalLedgerStubSettings) getStubSettings()).queryDataSettings();
  }

  public static final UniversalLedgerSettings create(UniversalLedgerStubSettings stub)
      throws IOException {
    return new UniversalLedgerSettings.Builder(stub.toBuilder()).build();
  }

  /** Returns a builder for the default ExecutorProvider for this service. */
  public static InstantiatingExecutorProvider.Builder defaultExecutorProviderBuilder() {
    return UniversalLedgerStubSettings.defaultExecutorProviderBuilder();
  }

  /** Returns the default service endpoint. */
  public static String getDefaultEndpoint() {
    return UniversalLedgerStubSettings.getDefaultEndpoint();
  }

  /** Returns the default service scopes. */
  public static List<String> getDefaultServiceScopes() {
    return UniversalLedgerStubSettings.getDefaultServiceScopes();
  }

  /** Returns a builder for the default credentials for this service. */
  public static GoogleCredentialsProvider.Builder defaultCredentialsProviderBuilder() {
    return UniversalLedgerStubSettings.defaultCredentialsProviderBuilder();
  }

  /** Returns a builder for the default gRPC ChannelProvider for this service. */
  public static InstantiatingGrpcChannelProvider.Builder defaultGrpcTransportProviderBuilder() {
    return UniversalLedgerStubSettings.defaultGrpcTransportProviderBuilder();
  }

  /** Returns a builder for the default REST ChannelProvider for this service. */
  @BetaApi
  public static InstantiatingHttpJsonChannelProvider.Builder
      defaultHttpJsonTransportProviderBuilder() {
    return UniversalLedgerStubSettings.defaultHttpJsonTransportProviderBuilder();
  }

  public static TransportChannelProvider defaultTransportChannelProvider() {
    return UniversalLedgerStubSettings.defaultTransportChannelProvider();
  }

  public static ApiClientHeaderProvider.Builder defaultApiClientHeaderProviderBuilder() {
    return UniversalLedgerStubSettings.defaultApiClientHeaderProviderBuilder();
  }

  /** Returns a new gRPC builder for this class. */
  public static Builder newBuilder() {
    return Builder.createDefault();
  }

  /** Returns a new REST builder for this class. */
  public static Builder newHttpJsonBuilder() {
    return Builder.createHttpJsonDefault();
  }

  /** Returns a new builder for this class. */
  public static Builder newBuilder(@Nullable ClientContext clientContext) {
    return new Builder(clientContext);
  }

  /** Returns a builder containing all the values of this settings class. */
  public Builder toBuilder() {
    return new Builder(this);
  }

  protected UniversalLedgerSettings(Builder settingsBuilder) throws IOException {
    super(settingsBuilder);
  }

  /** Builder for UniversalLedgerSettings. */
  public static class Builder extends ClientSettings.Builder<UniversalLedgerSettings, Builder> {

    protected Builder() throws IOException {
      this(((ClientContext) null));
    }

    protected Builder(@Nullable ClientContext clientContext) {
      super(UniversalLedgerStubSettings.newBuilder(clientContext));
    }

    protected Builder(UniversalLedgerSettings settings) {
      super(settings.getStubSettings().toBuilder());
    }

    protected Builder(UniversalLedgerStubSettings.Builder stubSettings) {
      super(stubSettings);
    }

    private static Builder createDefault() {
      return new Builder(UniversalLedgerStubSettings.newBuilder());
    }

    private static Builder createHttpJsonDefault() {
      return new Builder(UniversalLedgerStubSettings.newHttpJsonBuilder());
    }

    public UniversalLedgerStubSettings.Builder getStubSettingsBuilder() {
      return ((UniversalLedgerStubSettings.Builder) getStubSettings());
    }

    /**
     * Applies the given settings updater function to all of the unary API methods in this service.
     *
     * <p>Note: This method does not support applying settings to streaming methods.
     */
    public Builder applyToAllUnaryMethods(
        ApiFunction<UnaryCallSettings.Builder<?, ?>, Void> settingsUpdater) {
      super.applyToAllUnaryMethods(
          getStubSettingsBuilder().unaryMethodSettingsBuilders(), settingsUpdater);
      return this;
    }

    /** Returns the builder for the settings used for calls to submitTransaction. */
    public UnaryCallSettings.Builder<SubmitTransactionRequest, SubmitTransactionResponse>
        submitTransactionSettings() {
      return getStubSettingsBuilder().submitTransactionSettings();
    }

    /** Returns the builder for the settings used for calls to listEndpoints. */
    public PagedCallSettings.Builder<
            ListEndpointsRequest, ListEndpointsResponse, ListEndpointsPagedResponse>
        listEndpointsSettings() {
      return getStubSettingsBuilder().listEndpointsSettings();
    }

    /** Returns the builder for the settings used for calls to getEndpoint. */
    public UnaryCallSettings.Builder<GetEndpointRequest, Endpoint> getEndpointSettings() {
      return getStubSettingsBuilder().getEndpointSettings();
    }

    /** Returns the builder for the settings used for calls to submitOperationalTransaction. */
    public UnaryCallSettings.Builder<
            SubmitOperationalTransactionRequest, SubmitOperationalTransactionResponse>
        submitOperationalTransactionSettings() {
      return getStubSettingsBuilder().submitOperationalTransactionSettings();
    }

    /**
     * Returns the builder for the settings used for calls to queryTransactionState.
     *
     * @deprecated This method is deprecated and will be removed in the next major version update.
     */
    @Deprecated
    public UnaryCallSettings.Builder<QueryTransactionStateRequest, QueryTransactionStateResponse>
        queryTransactionStateSettings() {
      return getStubSettingsBuilder().queryTransactionStateSettings();
    }

    /**
     * Returns the builder for the settings used for calls to queryAccount.
     *
     * @deprecated This method is deprecated and will be removed in the next major version update.
     */
    @Deprecated
    public UnaryCallSettings.Builder<QueryAccountRequest, QueryAccountResponse>
        queryAccountSettings() {
      return getStubSettingsBuilder().queryAccountSettings();
    }

    /** Returns the builder for the settings used for calls to queryData. */
    public UnaryCallSettings.Builder<QueryDataRequest, QueryDataResponse> queryDataSettings() {
      return getStubSettingsBuilder().queryDataSettings();
    }

    @Override
    public UniversalLedgerSettings build() throws IOException {
      return new UniversalLedgerSettings(this);
    }
  }
}

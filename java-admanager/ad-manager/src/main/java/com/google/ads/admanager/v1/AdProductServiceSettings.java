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

package com.google.ads.admanager.v1;

import static com.google.ads.admanager.v1.AdProductServiceClient.ListAdProductsPagedResponse;

import com.google.ads.admanager.v1.stub.AdProductServiceStubSettings;
import com.google.api.core.ApiFunction;
import com.google.api.gax.core.GoogleCredentialsProvider;
import com.google.api.gax.core.InstantiatingExecutorProvider;
import com.google.api.gax.httpjson.InstantiatingHttpJsonChannelProvider;
import com.google.api.gax.rpc.ApiClientHeaderProvider;
import com.google.api.gax.rpc.ClientContext;
import com.google.api.gax.rpc.ClientSettings;
import com.google.api.gax.rpc.PagedCallSettings;
import com.google.api.gax.rpc.TransportChannelProvider;
import com.google.api.gax.rpc.UnaryCallSettings;
import java.io.IOException;
import java.util.List;
import javax.annotation.Generated;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

// AUTO-GENERATED DOCUMENTATION AND CLASS.
/**
 * Settings class to configure an instance of {@link AdProductServiceClient}.
 *
 * <p>The default instance has everything set to sensible defaults:
 *
 * <ul>
 *   <li>The default service address (admanager.googleapis.com) and default port (443) are used.
 *   <li>Credentials are acquired automatically through Application Default Credentials.
 *   <li>Retries are configured for idempotent methods but not for non-idempotent methods.
 * </ul>
 *
 * <p>The builder of this class is recursive, so contained classes are themselves builders. When
 * build() is called, the tree of builders is called to create the complete settings object.
 *
 * <p>For example, to set the <a
 * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.retrying.RetrySettings">RetrySettings</a>
 * of getAdProduct:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * AdProductServiceSettings.Builder adProductServiceSettingsBuilder =
 *     AdProductServiceSettings.newBuilder();
 * adProductServiceSettingsBuilder
 *     .getAdProductSettings()
 *     .setRetrySettings(
 *         adProductServiceSettingsBuilder
 *             .getAdProductSettings()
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
 * AdProductServiceSettings adProductServiceSettings = adProductServiceSettingsBuilder.build();
 * }</pre>
 *
 * <p>Please refer to the <a href="https://docs.cloud.google.com/java/docs/client-retries">Client
 * Side Retry Guide</a> for additional support in setting retries.
 */
@NullMarked
@Generated("by gapic-generator-java")
public class AdProductServiceSettings extends ClientSettings<AdProductServiceSettings> {

  /** Returns the object with the settings used for calls to getAdProduct. */
  public UnaryCallSettings<GetAdProductRequest, AdProduct> getAdProductSettings() {
    return ((AdProductServiceStubSettings) getStubSettings()).getAdProductSettings();
  }

  /** Returns the object with the settings used for calls to listAdProducts. */
  public PagedCallSettings<
          ListAdProductsRequest, ListAdProductsResponse, ListAdProductsPagedResponse>
      listAdProductsSettings() {
    return ((AdProductServiceStubSettings) getStubSettings()).listAdProductsSettings();
  }

  /** Returns the object with the settings used for calls to createAdProduct. */
  public UnaryCallSettings<CreateAdProductRequest, AdProduct> createAdProductSettings() {
    return ((AdProductServiceStubSettings) getStubSettings()).createAdProductSettings();
  }

  /** Returns the object with the settings used for calls to batchCreateAdProducts. */
  public UnaryCallSettings<BatchCreateAdProductsRequest, BatchCreateAdProductsResponse>
      batchCreateAdProductsSettings() {
    return ((AdProductServiceStubSettings) getStubSettings()).batchCreateAdProductsSettings();
  }

  /** Returns the object with the settings used for calls to updateAdProduct. */
  public UnaryCallSettings<UpdateAdProductRequest, AdProduct> updateAdProductSettings() {
    return ((AdProductServiceStubSettings) getStubSettings()).updateAdProductSettings();
  }

  /** Returns the object with the settings used for calls to batchUpdateAdProducts. */
  public UnaryCallSettings<BatchUpdateAdProductsRequest, BatchUpdateAdProductsResponse>
      batchUpdateAdProductsSettings() {
    return ((AdProductServiceStubSettings) getStubSettings()).batchUpdateAdProductsSettings();
  }

  /** Returns the object with the settings used for calls to batchArchiveAdProducts. */
  public UnaryCallSettings<BatchArchiveAdProductsRequest, BatchArchiveAdProductsResponse>
      batchArchiveAdProductsSettings() {
    return ((AdProductServiceStubSettings) getStubSettings()).batchArchiveAdProductsSettings();
  }

  /** Returns the object with the settings used for calls to batchUnarchiveAdProducts. */
  public UnaryCallSettings<BatchUnarchiveAdProductsRequest, BatchUnarchiveAdProductsResponse>
      batchUnarchiveAdProductsSettings() {
    return ((AdProductServiceStubSettings) getStubSettings()).batchUnarchiveAdProductsSettings();
  }

  public static final AdProductServiceSettings create(AdProductServiceStubSettings stub)
      throws IOException {
    return new AdProductServiceSettings.Builder(stub.toBuilder()).build();
  }

  /** Returns a builder for the default ExecutorProvider for this service. */
  public static InstantiatingExecutorProvider.Builder defaultExecutorProviderBuilder() {
    return AdProductServiceStubSettings.defaultExecutorProviderBuilder();
  }

  /** Returns the default service endpoint. */
  public static String getDefaultEndpoint() {
    return AdProductServiceStubSettings.getDefaultEndpoint();
  }

  /** Returns the default service scopes. */
  public static List<String> getDefaultServiceScopes() {
    return AdProductServiceStubSettings.getDefaultServiceScopes();
  }

  /** Returns a builder for the default credentials for this service. */
  public static GoogleCredentialsProvider.Builder defaultCredentialsProviderBuilder() {
    return AdProductServiceStubSettings.defaultCredentialsProviderBuilder();
  }

  /** Returns a builder for the default ChannelProvider for this service. */
  public static InstantiatingHttpJsonChannelProvider.Builder
      defaultHttpJsonTransportProviderBuilder() {
    return AdProductServiceStubSettings.defaultHttpJsonTransportProviderBuilder();
  }

  public static TransportChannelProvider defaultTransportChannelProvider() {
    return AdProductServiceStubSettings.defaultTransportChannelProvider();
  }

  public static ApiClientHeaderProvider.Builder defaultApiClientHeaderProviderBuilder() {
    return AdProductServiceStubSettings.defaultApiClientHeaderProviderBuilder();
  }

  /** Returns a new builder for this class. */
  public static Builder newBuilder() {
    return Builder.createDefault();
  }

  /** Returns a new builder for this class. */
  public static Builder newBuilder(@Nullable ClientContext clientContext) {
    return new Builder(clientContext);
  }

  /** Returns a builder containing all the values of this settings class. */
  public Builder toBuilder() {
    return new Builder(this);
  }

  protected AdProductServiceSettings(Builder settingsBuilder) throws IOException {
    super(settingsBuilder);
  }

  /** Builder for AdProductServiceSettings. */
  public static class Builder extends ClientSettings.Builder<AdProductServiceSettings, Builder> {

    protected Builder() throws IOException {
      this(((ClientContext) null));
    }

    protected Builder(@Nullable ClientContext clientContext) {
      super(AdProductServiceStubSettings.newBuilder(clientContext));
    }

    protected Builder(AdProductServiceSettings settings) {
      super(settings.getStubSettings().toBuilder());
    }

    protected Builder(AdProductServiceStubSettings.Builder stubSettings) {
      super(stubSettings);
    }

    private static Builder createDefault() {
      return new Builder(AdProductServiceStubSettings.newBuilder());
    }

    public AdProductServiceStubSettings.Builder getStubSettingsBuilder() {
      return ((AdProductServiceStubSettings.Builder) getStubSettings());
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

    /** Returns the builder for the settings used for calls to getAdProduct. */
    public UnaryCallSettings.Builder<GetAdProductRequest, AdProduct> getAdProductSettings() {
      return getStubSettingsBuilder().getAdProductSettings();
    }

    /** Returns the builder for the settings used for calls to listAdProducts. */
    public PagedCallSettings.Builder<
            ListAdProductsRequest, ListAdProductsResponse, ListAdProductsPagedResponse>
        listAdProductsSettings() {
      return getStubSettingsBuilder().listAdProductsSettings();
    }

    /** Returns the builder for the settings used for calls to createAdProduct. */
    public UnaryCallSettings.Builder<CreateAdProductRequest, AdProduct> createAdProductSettings() {
      return getStubSettingsBuilder().createAdProductSettings();
    }

    /** Returns the builder for the settings used for calls to batchCreateAdProducts. */
    public UnaryCallSettings.Builder<BatchCreateAdProductsRequest, BatchCreateAdProductsResponse>
        batchCreateAdProductsSettings() {
      return getStubSettingsBuilder().batchCreateAdProductsSettings();
    }

    /** Returns the builder for the settings used for calls to updateAdProduct. */
    public UnaryCallSettings.Builder<UpdateAdProductRequest, AdProduct> updateAdProductSettings() {
      return getStubSettingsBuilder().updateAdProductSettings();
    }

    /** Returns the builder for the settings used for calls to batchUpdateAdProducts. */
    public UnaryCallSettings.Builder<BatchUpdateAdProductsRequest, BatchUpdateAdProductsResponse>
        batchUpdateAdProductsSettings() {
      return getStubSettingsBuilder().batchUpdateAdProductsSettings();
    }

    /** Returns the builder for the settings used for calls to batchArchiveAdProducts. */
    public UnaryCallSettings.Builder<BatchArchiveAdProductsRequest, BatchArchiveAdProductsResponse>
        batchArchiveAdProductsSettings() {
      return getStubSettingsBuilder().batchArchiveAdProductsSettings();
    }

    /** Returns the builder for the settings used for calls to batchUnarchiveAdProducts. */
    public UnaryCallSettings.Builder<
            BatchUnarchiveAdProductsRequest, BatchUnarchiveAdProductsResponse>
        batchUnarchiveAdProductsSettings() {
      return getStubSettingsBuilder().batchUnarchiveAdProductsSettings();
    }

    @Override
    public AdProductServiceSettings build() throws IOException {
      return new AdProductServiceSettings(this);
    }
  }
}

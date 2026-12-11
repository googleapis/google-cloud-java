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

import static com.google.ads.admanager.v1.AdUnitServiceClient.ListAdUnitSizesPagedResponse;
import static com.google.ads.admanager.v1.AdUnitServiceClient.ListAdUnitsPagedResponse;

import com.google.ads.admanager.v1.stub.AdUnitServiceStubSettings;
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
 * Settings class to configure an instance of {@link AdUnitServiceClient}.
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
 * of getAdUnit:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * AdUnitServiceSettings.Builder adUnitServiceSettingsBuilder = AdUnitServiceSettings.newBuilder();
 * adUnitServiceSettingsBuilder
 *     .getAdUnitSettings()
 *     .setRetrySettings(
 *         adUnitServiceSettingsBuilder
 *             .getAdUnitSettings()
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
 * AdUnitServiceSettings adUnitServiceSettings = adUnitServiceSettingsBuilder.build();
 * }</pre>
 *
 * <p>Please refer to the <a href="https://docs.cloud.google.com/java/docs/client-retries">Client
 * Side Retry Guide</a> for additional support in setting retries.
 */
@NullMarked
@Generated("by gapic-generator-java")
public class AdUnitServiceSettings extends ClientSettings<AdUnitServiceSettings> {

  /** Returns the object with the settings used for calls to getAdUnit. */
  public UnaryCallSettings<GetAdUnitRequest, AdUnit> getAdUnitSettings() {
    return ((AdUnitServiceStubSettings) getStubSettings()).getAdUnitSettings();
  }

  /** Returns the object with the settings used for calls to listAdUnits. */
  public PagedCallSettings<ListAdUnitsRequest, ListAdUnitsResponse, ListAdUnitsPagedResponse>
      listAdUnitsSettings() {
    return ((AdUnitServiceStubSettings) getStubSettings()).listAdUnitsSettings();
  }

  /** Returns the object with the settings used for calls to listAdUnitSizes. */
  public PagedCallSettings<
          ListAdUnitSizesRequest, ListAdUnitSizesResponse, ListAdUnitSizesPagedResponse>
      listAdUnitSizesSettings() {
    return ((AdUnitServiceStubSettings) getStubSettings()).listAdUnitSizesSettings();
  }

  /** Returns the object with the settings used for calls to createAdUnit. */
  public UnaryCallSettings<CreateAdUnitRequest, AdUnit> createAdUnitSettings() {
    return ((AdUnitServiceStubSettings) getStubSettings()).createAdUnitSettings();
  }

  /** Returns the object with the settings used for calls to updateAdUnit. */
  public UnaryCallSettings<UpdateAdUnitRequest, AdUnit> updateAdUnitSettings() {
    return ((AdUnitServiceStubSettings) getStubSettings()).updateAdUnitSettings();
  }

  /** Returns the object with the settings used for calls to batchCreateAdUnits. */
  public UnaryCallSettings<BatchCreateAdUnitsRequest, BatchCreateAdUnitsResponse>
      batchCreateAdUnitsSettings() {
    return ((AdUnitServiceStubSettings) getStubSettings()).batchCreateAdUnitsSettings();
  }

  /** Returns the object with the settings used for calls to batchUpdateAdUnits. */
  public UnaryCallSettings<BatchUpdateAdUnitsRequest, BatchUpdateAdUnitsResponse>
      batchUpdateAdUnitsSettings() {
    return ((AdUnitServiceStubSettings) getStubSettings()).batchUpdateAdUnitsSettings();
  }

  /** Returns the object with the settings used for calls to batchActivateAdUnits. */
  public UnaryCallSettings<BatchActivateAdUnitsRequest, BatchActivateAdUnitsResponse>
      batchActivateAdUnitsSettings() {
    return ((AdUnitServiceStubSettings) getStubSettings()).batchActivateAdUnitsSettings();
  }

  /** Returns the object with the settings used for calls to batchDeactivateAdUnits. */
  public UnaryCallSettings<BatchDeactivateAdUnitsRequest, BatchDeactivateAdUnitsResponse>
      batchDeactivateAdUnitsSettings() {
    return ((AdUnitServiceStubSettings) getStubSettings()).batchDeactivateAdUnitsSettings();
  }

  /** Returns the object with the settings used for calls to batchArchiveAdUnits. */
  public UnaryCallSettings<BatchArchiveAdUnitsRequest, BatchArchiveAdUnitsResponse>
      batchArchiveAdUnitsSettings() {
    return ((AdUnitServiceStubSettings) getStubSettings()).batchArchiveAdUnitsSettings();
  }

  public static final AdUnitServiceSettings create(AdUnitServiceStubSettings stub)
      throws IOException {
    return new AdUnitServiceSettings.Builder(stub.toBuilder()).build();
  }

  /** Returns a builder for the default ExecutorProvider for this service. */
  public static InstantiatingExecutorProvider.Builder defaultExecutorProviderBuilder() {
    return AdUnitServiceStubSettings.defaultExecutorProviderBuilder();
  }

  /** Returns the default service endpoint. */
  public static String getDefaultEndpoint() {
    return AdUnitServiceStubSettings.getDefaultEndpoint();
  }

  /** Returns the default service scopes. */
  public static List<String> getDefaultServiceScopes() {
    return AdUnitServiceStubSettings.getDefaultServiceScopes();
  }

  /** Returns a builder for the default credentials for this service. */
  public static GoogleCredentialsProvider.Builder defaultCredentialsProviderBuilder() {
    return AdUnitServiceStubSettings.defaultCredentialsProviderBuilder();
  }

  /** Returns a builder for the default ChannelProvider for this service. */
  public static InstantiatingHttpJsonChannelProvider.Builder
      defaultHttpJsonTransportProviderBuilder() {
    return AdUnitServiceStubSettings.defaultHttpJsonTransportProviderBuilder();
  }

  public static TransportChannelProvider defaultTransportChannelProvider() {
    return AdUnitServiceStubSettings.defaultTransportChannelProvider();
  }

  public static ApiClientHeaderProvider.Builder defaultApiClientHeaderProviderBuilder() {
    return AdUnitServiceStubSettings.defaultApiClientHeaderProviderBuilder();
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

  protected AdUnitServiceSettings(Builder settingsBuilder) throws IOException {
    super(settingsBuilder);
  }

  /** Builder for AdUnitServiceSettings. */
  public static class Builder extends ClientSettings.Builder<AdUnitServiceSettings, Builder> {

    protected Builder() throws IOException {
      this(((ClientContext) null));
    }

    protected Builder(@Nullable ClientContext clientContext) {
      super(AdUnitServiceStubSettings.newBuilder(clientContext));
    }

    protected Builder(AdUnitServiceSettings settings) {
      super(settings.getStubSettings().toBuilder());
    }

    protected Builder(AdUnitServiceStubSettings.Builder stubSettings) {
      super(stubSettings);
    }

    private static Builder createDefault() {
      return new Builder(AdUnitServiceStubSettings.newBuilder());
    }

    public AdUnitServiceStubSettings.Builder getStubSettingsBuilder() {
      return ((AdUnitServiceStubSettings.Builder) getStubSettings());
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

    /** Returns the builder for the settings used for calls to getAdUnit. */
    public UnaryCallSettings.Builder<GetAdUnitRequest, AdUnit> getAdUnitSettings() {
      return getStubSettingsBuilder().getAdUnitSettings();
    }

    /** Returns the builder for the settings used for calls to listAdUnits. */
    public PagedCallSettings.Builder<
            ListAdUnitsRequest, ListAdUnitsResponse, ListAdUnitsPagedResponse>
        listAdUnitsSettings() {
      return getStubSettingsBuilder().listAdUnitsSettings();
    }

    /** Returns the builder for the settings used for calls to listAdUnitSizes. */
    public PagedCallSettings.Builder<
            ListAdUnitSizesRequest, ListAdUnitSizesResponse, ListAdUnitSizesPagedResponse>
        listAdUnitSizesSettings() {
      return getStubSettingsBuilder().listAdUnitSizesSettings();
    }

    /** Returns the builder for the settings used for calls to createAdUnit. */
    public UnaryCallSettings.Builder<CreateAdUnitRequest, AdUnit> createAdUnitSettings() {
      return getStubSettingsBuilder().createAdUnitSettings();
    }

    /** Returns the builder for the settings used for calls to updateAdUnit. */
    public UnaryCallSettings.Builder<UpdateAdUnitRequest, AdUnit> updateAdUnitSettings() {
      return getStubSettingsBuilder().updateAdUnitSettings();
    }

    /** Returns the builder for the settings used for calls to batchCreateAdUnits. */
    public UnaryCallSettings.Builder<BatchCreateAdUnitsRequest, BatchCreateAdUnitsResponse>
        batchCreateAdUnitsSettings() {
      return getStubSettingsBuilder().batchCreateAdUnitsSettings();
    }

    /** Returns the builder for the settings used for calls to batchUpdateAdUnits. */
    public UnaryCallSettings.Builder<BatchUpdateAdUnitsRequest, BatchUpdateAdUnitsResponse>
        batchUpdateAdUnitsSettings() {
      return getStubSettingsBuilder().batchUpdateAdUnitsSettings();
    }

    /** Returns the builder for the settings used for calls to batchActivateAdUnits. */
    public UnaryCallSettings.Builder<BatchActivateAdUnitsRequest, BatchActivateAdUnitsResponse>
        batchActivateAdUnitsSettings() {
      return getStubSettingsBuilder().batchActivateAdUnitsSettings();
    }

    /** Returns the builder for the settings used for calls to batchDeactivateAdUnits. */
    public UnaryCallSettings.Builder<BatchDeactivateAdUnitsRequest, BatchDeactivateAdUnitsResponse>
        batchDeactivateAdUnitsSettings() {
      return getStubSettingsBuilder().batchDeactivateAdUnitsSettings();
    }

    /** Returns the builder for the settings used for calls to batchArchiveAdUnits. */
    public UnaryCallSettings.Builder<BatchArchiveAdUnitsRequest, BatchArchiveAdUnitsResponse>
        batchArchiveAdUnitsSettings() {
      return getStubSettingsBuilder().batchArchiveAdUnitsSettings();
    }

    @Override
    public AdUnitServiceSettings build() throws IOException {
      return new AdUnitServiceSettings(this);
    }
  }
}

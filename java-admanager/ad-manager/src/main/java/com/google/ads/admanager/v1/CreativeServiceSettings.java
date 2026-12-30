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

import static com.google.ads.admanager.v1.CreativeServiceClient.ListCreativesPagedResponse;

import com.google.ads.admanager.v1.stub.CreativeServiceStubSettings;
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
 * Settings class to configure an instance of {@link CreativeServiceClient}.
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
 * of getCreative:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * CreativeServiceSettings.Builder creativeServiceSettingsBuilder =
 *     CreativeServiceSettings.newBuilder();
 * creativeServiceSettingsBuilder
 *     .getCreativeSettings()
 *     .setRetrySettings(
 *         creativeServiceSettingsBuilder
 *             .getCreativeSettings()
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
 * CreativeServiceSettings creativeServiceSettings = creativeServiceSettingsBuilder.build();
 * }</pre>
 *
 * <p>Please refer to the <a href="https://docs.cloud.google.com/java/docs/client-retries">Client
 * Side Retry Guide</a> for additional support in setting retries.
 */
@NullMarked
@Generated("by gapic-generator-java")
public class CreativeServiceSettings extends ClientSettings<CreativeServiceSettings> {

  /** Returns the object with the settings used for calls to getCreative. */
  public UnaryCallSettings<GetCreativeRequest, Creative> getCreativeSettings() {
    return ((CreativeServiceStubSettings) getStubSettings()).getCreativeSettings();
  }

  /** Returns the object with the settings used for calls to listCreatives. */
  public PagedCallSettings<ListCreativesRequest, ListCreativesResponse, ListCreativesPagedResponse>
      listCreativesSettings() {
    return ((CreativeServiceStubSettings) getStubSettings()).listCreativesSettings();
  }

  /** Returns the object with the settings used for calls to createCreative. */
  public UnaryCallSettings<CreateCreativeRequest, Creative> createCreativeSettings() {
    return ((CreativeServiceStubSettings) getStubSettings()).createCreativeSettings();
  }

  /** Returns the object with the settings used for calls to updateCreative. */
  public UnaryCallSettings<UpdateCreativeRequest, Creative> updateCreativeSettings() {
    return ((CreativeServiceStubSettings) getStubSettings()).updateCreativeSettings();
  }

  /** Returns the object with the settings used for calls to batchCreateCreatives. */
  public UnaryCallSettings<BatchCreateCreativesRequest, BatchCreateCreativesResponse>
      batchCreateCreativesSettings() {
    return ((CreativeServiceStubSettings) getStubSettings()).batchCreateCreativesSettings();
  }

  /** Returns the object with the settings used for calls to batchUpdateCreatives. */
  public UnaryCallSettings<BatchUpdateCreativesRequest, BatchUpdateCreativesResponse>
      batchUpdateCreativesSettings() {
    return ((CreativeServiceStubSettings) getStubSettings()).batchUpdateCreativesSettings();
  }

  /** Returns the object with the settings used for calls to batchActivateCreatives. */
  public UnaryCallSettings<BatchActivateCreativesRequest, BatchActivateCreativesResponse>
      batchActivateCreativesSettings() {
    return ((CreativeServiceStubSettings) getStubSettings()).batchActivateCreativesSettings();
  }

  /** Returns the object with the settings used for calls to batchDeactivateCreatives. */
  public UnaryCallSettings<BatchDeactivateCreativesRequest, BatchDeactivateCreativesResponse>
      batchDeactivateCreativesSettings() {
    return ((CreativeServiceStubSettings) getStubSettings()).batchDeactivateCreativesSettings();
  }

  public static final CreativeServiceSettings create(CreativeServiceStubSettings stub)
      throws IOException {
    return new CreativeServiceSettings.Builder(stub.toBuilder()).build();
  }

  /** Returns a builder for the default ExecutorProvider for this service. */
  public static InstantiatingExecutorProvider.Builder defaultExecutorProviderBuilder() {
    return CreativeServiceStubSettings.defaultExecutorProviderBuilder();
  }

  /** Returns the default service endpoint. */
  public static String getDefaultEndpoint() {
    return CreativeServiceStubSettings.getDefaultEndpoint();
  }

  /** Returns the default service scopes. */
  public static List<String> getDefaultServiceScopes() {
    return CreativeServiceStubSettings.getDefaultServiceScopes();
  }

  /** Returns a builder for the default credentials for this service. */
  public static GoogleCredentialsProvider.Builder defaultCredentialsProviderBuilder() {
    return CreativeServiceStubSettings.defaultCredentialsProviderBuilder();
  }

  /** Returns a builder for the default ChannelProvider for this service. */
  public static InstantiatingHttpJsonChannelProvider.Builder
      defaultHttpJsonTransportProviderBuilder() {
    return CreativeServiceStubSettings.defaultHttpJsonTransportProviderBuilder();
  }

  public static TransportChannelProvider defaultTransportChannelProvider() {
    return CreativeServiceStubSettings.defaultTransportChannelProvider();
  }

  public static ApiClientHeaderProvider.Builder defaultApiClientHeaderProviderBuilder() {
    return CreativeServiceStubSettings.defaultApiClientHeaderProviderBuilder();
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

  protected CreativeServiceSettings(Builder settingsBuilder) throws IOException {
    super(settingsBuilder);
  }

  /** Builder for CreativeServiceSettings. */
  public static class Builder extends ClientSettings.Builder<CreativeServiceSettings, Builder> {

    protected Builder() throws IOException {
      this(((ClientContext) null));
    }

    protected Builder(@Nullable ClientContext clientContext) {
      super(CreativeServiceStubSettings.newBuilder(clientContext));
    }

    protected Builder(CreativeServiceSettings settings) {
      super(settings.getStubSettings().toBuilder());
    }

    protected Builder(CreativeServiceStubSettings.Builder stubSettings) {
      super(stubSettings);
    }

    private static Builder createDefault() {
      return new Builder(CreativeServiceStubSettings.newBuilder());
    }

    public CreativeServiceStubSettings.Builder getStubSettingsBuilder() {
      return ((CreativeServiceStubSettings.Builder) getStubSettings());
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

    /** Returns the builder for the settings used for calls to getCreative. */
    public UnaryCallSettings.Builder<GetCreativeRequest, Creative> getCreativeSettings() {
      return getStubSettingsBuilder().getCreativeSettings();
    }

    /** Returns the builder for the settings used for calls to listCreatives. */
    public PagedCallSettings.Builder<
            ListCreativesRequest, ListCreativesResponse, ListCreativesPagedResponse>
        listCreativesSettings() {
      return getStubSettingsBuilder().listCreativesSettings();
    }

    /** Returns the builder for the settings used for calls to createCreative. */
    public UnaryCallSettings.Builder<CreateCreativeRequest, Creative> createCreativeSettings() {
      return getStubSettingsBuilder().createCreativeSettings();
    }

    /** Returns the builder for the settings used for calls to updateCreative. */
    public UnaryCallSettings.Builder<UpdateCreativeRequest, Creative> updateCreativeSettings() {
      return getStubSettingsBuilder().updateCreativeSettings();
    }

    /** Returns the builder for the settings used for calls to batchCreateCreatives. */
    public UnaryCallSettings.Builder<BatchCreateCreativesRequest, BatchCreateCreativesResponse>
        batchCreateCreativesSettings() {
      return getStubSettingsBuilder().batchCreateCreativesSettings();
    }

    /** Returns the builder for the settings used for calls to batchUpdateCreatives. */
    public UnaryCallSettings.Builder<BatchUpdateCreativesRequest, BatchUpdateCreativesResponse>
        batchUpdateCreativesSettings() {
      return getStubSettingsBuilder().batchUpdateCreativesSettings();
    }

    /** Returns the builder for the settings used for calls to batchActivateCreatives. */
    public UnaryCallSettings.Builder<BatchActivateCreativesRequest, BatchActivateCreativesResponse>
        batchActivateCreativesSettings() {
      return getStubSettingsBuilder().batchActivateCreativesSettings();
    }

    /** Returns the builder for the settings used for calls to batchDeactivateCreatives. */
    public UnaryCallSettings.Builder<
            BatchDeactivateCreativesRequest, BatchDeactivateCreativesResponse>
        batchDeactivateCreativesSettings() {
      return getStubSettingsBuilder().batchDeactivateCreativesSettings();
    }

    @Override
    public CreativeServiceSettings build() throws IOException {
      return new CreativeServiceSettings(this);
    }
  }
}

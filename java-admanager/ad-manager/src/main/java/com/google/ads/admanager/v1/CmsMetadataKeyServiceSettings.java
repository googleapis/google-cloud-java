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

import static com.google.ads.admanager.v1.CmsMetadataKeyServiceClient.ListCmsMetadataKeysPagedResponse;

import com.google.ads.admanager.v1.stub.CmsMetadataKeyServiceStubSettings;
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
 * Settings class to configure an instance of {@link CmsMetadataKeyServiceClient}.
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
 * of getCmsMetadataKey:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * CmsMetadataKeyServiceSettings.Builder cmsMetadataKeyServiceSettingsBuilder =
 *     CmsMetadataKeyServiceSettings.newBuilder();
 * cmsMetadataKeyServiceSettingsBuilder
 *     .getCmsMetadataKeySettings()
 *     .setRetrySettings(
 *         cmsMetadataKeyServiceSettingsBuilder
 *             .getCmsMetadataKeySettings()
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
 * CmsMetadataKeyServiceSettings cmsMetadataKeyServiceSettings =
 *     cmsMetadataKeyServiceSettingsBuilder.build();
 * }</pre>
 *
 * <p>Please refer to the <a href="https://docs.cloud.google.com/java/docs/client-retries">Client
 * Side Retry Guide</a> for additional support in setting retries.
 */
@NullMarked
@Generated("by gapic-generator-java")
public class CmsMetadataKeyServiceSettings extends ClientSettings<CmsMetadataKeyServiceSettings> {

  /** Returns the object with the settings used for calls to getCmsMetadataKey. */
  public UnaryCallSettings<GetCmsMetadataKeyRequest, CmsMetadataKey> getCmsMetadataKeySettings() {
    return ((CmsMetadataKeyServiceStubSettings) getStubSettings()).getCmsMetadataKeySettings();
  }

  /** Returns the object with the settings used for calls to listCmsMetadataKeys. */
  public PagedCallSettings<
          ListCmsMetadataKeysRequest, ListCmsMetadataKeysResponse, ListCmsMetadataKeysPagedResponse>
      listCmsMetadataKeysSettings() {
    return ((CmsMetadataKeyServiceStubSettings) getStubSettings()).listCmsMetadataKeysSettings();
  }

  /** Returns the object with the settings used for calls to batchActivateCmsMetadataKeys. */
  public UnaryCallSettings<
          BatchActivateCmsMetadataKeysRequest, BatchActivateCmsMetadataKeysResponse>
      batchActivateCmsMetadataKeysSettings() {
    return ((CmsMetadataKeyServiceStubSettings) getStubSettings())
        .batchActivateCmsMetadataKeysSettings();
  }

  /** Returns the object with the settings used for calls to batchDeactivateCmsMetadataKeys. */
  public UnaryCallSettings<
          BatchDeactivateCmsMetadataKeysRequest, BatchDeactivateCmsMetadataKeysResponse>
      batchDeactivateCmsMetadataKeysSettings() {
    return ((CmsMetadataKeyServiceStubSettings) getStubSettings())
        .batchDeactivateCmsMetadataKeysSettings();
  }

  public static final CmsMetadataKeyServiceSettings create(CmsMetadataKeyServiceStubSettings stub)
      throws IOException {
    return new CmsMetadataKeyServiceSettings.Builder(stub.toBuilder()).build();
  }

  /** Returns a builder for the default ExecutorProvider for this service. */
  public static InstantiatingExecutorProvider.Builder defaultExecutorProviderBuilder() {
    return CmsMetadataKeyServiceStubSettings.defaultExecutorProviderBuilder();
  }

  /** Returns the default service endpoint. */
  public static String getDefaultEndpoint() {
    return CmsMetadataKeyServiceStubSettings.getDefaultEndpoint();
  }

  /** Returns the default service scopes. */
  public static List<String> getDefaultServiceScopes() {
    return CmsMetadataKeyServiceStubSettings.getDefaultServiceScopes();
  }

  /** Returns a builder for the default credentials for this service. */
  public static GoogleCredentialsProvider.Builder defaultCredentialsProviderBuilder() {
    return CmsMetadataKeyServiceStubSettings.defaultCredentialsProviderBuilder();
  }

  /** Returns a builder for the default ChannelProvider for this service. */
  public static InstantiatingHttpJsonChannelProvider.Builder
      defaultHttpJsonTransportProviderBuilder() {
    return CmsMetadataKeyServiceStubSettings.defaultHttpJsonTransportProviderBuilder();
  }

  public static TransportChannelProvider defaultTransportChannelProvider() {
    return CmsMetadataKeyServiceStubSettings.defaultTransportChannelProvider();
  }

  public static ApiClientHeaderProvider.Builder defaultApiClientHeaderProviderBuilder() {
    return CmsMetadataKeyServiceStubSettings.defaultApiClientHeaderProviderBuilder();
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

  protected CmsMetadataKeyServiceSettings(Builder settingsBuilder) throws IOException {
    super(settingsBuilder);
  }

  /** Builder for CmsMetadataKeyServiceSettings. */
  public static class Builder
      extends ClientSettings.Builder<CmsMetadataKeyServiceSettings, Builder> {

    protected Builder() throws IOException {
      this(((ClientContext) null));
    }

    protected Builder(@Nullable ClientContext clientContext) {
      super(CmsMetadataKeyServiceStubSettings.newBuilder(clientContext));
    }

    protected Builder(CmsMetadataKeyServiceSettings settings) {
      super(settings.getStubSettings().toBuilder());
    }

    protected Builder(CmsMetadataKeyServiceStubSettings.Builder stubSettings) {
      super(stubSettings);
    }

    private static Builder createDefault() {
      return new Builder(CmsMetadataKeyServiceStubSettings.newBuilder());
    }

    public CmsMetadataKeyServiceStubSettings.Builder getStubSettingsBuilder() {
      return ((CmsMetadataKeyServiceStubSettings.Builder) getStubSettings());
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

    /** Returns the builder for the settings used for calls to getCmsMetadataKey. */
    public UnaryCallSettings.Builder<GetCmsMetadataKeyRequest, CmsMetadataKey>
        getCmsMetadataKeySettings() {
      return getStubSettingsBuilder().getCmsMetadataKeySettings();
    }

    /** Returns the builder for the settings used for calls to listCmsMetadataKeys. */
    public PagedCallSettings.Builder<
            ListCmsMetadataKeysRequest,
            ListCmsMetadataKeysResponse,
            ListCmsMetadataKeysPagedResponse>
        listCmsMetadataKeysSettings() {
      return getStubSettingsBuilder().listCmsMetadataKeysSettings();
    }

    /** Returns the builder for the settings used for calls to batchActivateCmsMetadataKeys. */
    public UnaryCallSettings.Builder<
            BatchActivateCmsMetadataKeysRequest, BatchActivateCmsMetadataKeysResponse>
        batchActivateCmsMetadataKeysSettings() {
      return getStubSettingsBuilder().batchActivateCmsMetadataKeysSettings();
    }

    /** Returns the builder for the settings used for calls to batchDeactivateCmsMetadataKeys. */
    public UnaryCallSettings.Builder<
            BatchDeactivateCmsMetadataKeysRequest, BatchDeactivateCmsMetadataKeysResponse>
        batchDeactivateCmsMetadataKeysSettings() {
      return getStubSettingsBuilder().batchDeactivateCmsMetadataKeysSettings();
    }

    @Override
    public CmsMetadataKeyServiceSettings build() throws IOException {
      return new CmsMetadataKeyServiceSettings(this);
    }
  }
}

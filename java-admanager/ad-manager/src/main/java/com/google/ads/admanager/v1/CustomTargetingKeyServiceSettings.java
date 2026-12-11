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

import static com.google.ads.admanager.v1.CustomTargetingKeyServiceClient.ListCustomTargetingKeysPagedResponse;

import com.google.ads.admanager.v1.stub.CustomTargetingKeyServiceStubSettings;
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
 * Settings class to configure an instance of {@link CustomTargetingKeyServiceClient}.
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
 * of getCustomTargetingKey:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * CustomTargetingKeyServiceSettings.Builder customTargetingKeyServiceSettingsBuilder =
 *     CustomTargetingKeyServiceSettings.newBuilder();
 * customTargetingKeyServiceSettingsBuilder
 *     .getCustomTargetingKeySettings()
 *     .setRetrySettings(
 *         customTargetingKeyServiceSettingsBuilder
 *             .getCustomTargetingKeySettings()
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
 * CustomTargetingKeyServiceSettings customTargetingKeyServiceSettings =
 *     customTargetingKeyServiceSettingsBuilder.build();
 * }</pre>
 *
 * <p>Please refer to the <a href="https://docs.cloud.google.com/java/docs/client-retries">Client
 * Side Retry Guide</a> for additional support in setting retries.
 */
@NullMarked
@Generated("by gapic-generator-java")
public class CustomTargetingKeyServiceSettings
    extends ClientSettings<CustomTargetingKeyServiceSettings> {

  /** Returns the object with the settings used for calls to getCustomTargetingKey. */
  public UnaryCallSettings<GetCustomTargetingKeyRequest, CustomTargetingKey>
      getCustomTargetingKeySettings() {
    return ((CustomTargetingKeyServiceStubSettings) getStubSettings())
        .getCustomTargetingKeySettings();
  }

  /** Returns the object with the settings used for calls to listCustomTargetingKeys. */
  public PagedCallSettings<
          ListCustomTargetingKeysRequest,
          ListCustomTargetingKeysResponse,
          ListCustomTargetingKeysPagedResponse>
      listCustomTargetingKeysSettings() {
    return ((CustomTargetingKeyServiceStubSettings) getStubSettings())
        .listCustomTargetingKeysSettings();
  }

  /** Returns the object with the settings used for calls to createCustomTargetingKey. */
  public UnaryCallSettings<CreateCustomTargetingKeyRequest, CustomTargetingKey>
      createCustomTargetingKeySettings() {
    return ((CustomTargetingKeyServiceStubSettings) getStubSettings())
        .createCustomTargetingKeySettings();
  }

  /** Returns the object with the settings used for calls to batchCreateCustomTargetingKeys. */
  public UnaryCallSettings<
          BatchCreateCustomTargetingKeysRequest, BatchCreateCustomTargetingKeysResponse>
      batchCreateCustomTargetingKeysSettings() {
    return ((CustomTargetingKeyServiceStubSettings) getStubSettings())
        .batchCreateCustomTargetingKeysSettings();
  }

  /** Returns the object with the settings used for calls to updateCustomTargetingKey. */
  public UnaryCallSettings<UpdateCustomTargetingKeyRequest, CustomTargetingKey>
      updateCustomTargetingKeySettings() {
    return ((CustomTargetingKeyServiceStubSettings) getStubSettings())
        .updateCustomTargetingKeySettings();
  }

  /** Returns the object with the settings used for calls to batchUpdateCustomTargetingKeys. */
  public UnaryCallSettings<
          BatchUpdateCustomTargetingKeysRequest, BatchUpdateCustomTargetingKeysResponse>
      batchUpdateCustomTargetingKeysSettings() {
    return ((CustomTargetingKeyServiceStubSettings) getStubSettings())
        .batchUpdateCustomTargetingKeysSettings();
  }

  /** Returns the object with the settings used for calls to batchActivateCustomTargetingKeys. */
  public UnaryCallSettings<
          BatchActivateCustomTargetingKeysRequest, BatchActivateCustomTargetingKeysResponse>
      batchActivateCustomTargetingKeysSettings() {
    return ((CustomTargetingKeyServiceStubSettings) getStubSettings())
        .batchActivateCustomTargetingKeysSettings();
  }

  /** Returns the object with the settings used for calls to batchDeactivateCustomTargetingKeys. */
  public UnaryCallSettings<
          BatchDeactivateCustomTargetingKeysRequest, BatchDeactivateCustomTargetingKeysResponse>
      batchDeactivateCustomTargetingKeysSettings() {
    return ((CustomTargetingKeyServiceStubSettings) getStubSettings())
        .batchDeactivateCustomTargetingKeysSettings();
  }

  public static final CustomTargetingKeyServiceSettings create(
      CustomTargetingKeyServiceStubSettings stub) throws IOException {
    return new CustomTargetingKeyServiceSettings.Builder(stub.toBuilder()).build();
  }

  /** Returns a builder for the default ExecutorProvider for this service. */
  public static InstantiatingExecutorProvider.Builder defaultExecutorProviderBuilder() {
    return CustomTargetingKeyServiceStubSettings.defaultExecutorProviderBuilder();
  }

  /** Returns the default service endpoint. */
  public static String getDefaultEndpoint() {
    return CustomTargetingKeyServiceStubSettings.getDefaultEndpoint();
  }

  /** Returns the default service scopes. */
  public static List<String> getDefaultServiceScopes() {
    return CustomTargetingKeyServiceStubSettings.getDefaultServiceScopes();
  }

  /** Returns a builder for the default credentials for this service. */
  public static GoogleCredentialsProvider.Builder defaultCredentialsProviderBuilder() {
    return CustomTargetingKeyServiceStubSettings.defaultCredentialsProviderBuilder();
  }

  /** Returns a builder for the default ChannelProvider for this service. */
  public static InstantiatingHttpJsonChannelProvider.Builder
      defaultHttpJsonTransportProviderBuilder() {
    return CustomTargetingKeyServiceStubSettings.defaultHttpJsonTransportProviderBuilder();
  }

  public static TransportChannelProvider defaultTransportChannelProvider() {
    return CustomTargetingKeyServiceStubSettings.defaultTransportChannelProvider();
  }

  public static ApiClientHeaderProvider.Builder defaultApiClientHeaderProviderBuilder() {
    return CustomTargetingKeyServiceStubSettings.defaultApiClientHeaderProviderBuilder();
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

  protected CustomTargetingKeyServiceSettings(Builder settingsBuilder) throws IOException {
    super(settingsBuilder);
  }

  /** Builder for CustomTargetingKeyServiceSettings. */
  public static class Builder
      extends ClientSettings.Builder<CustomTargetingKeyServiceSettings, Builder> {

    protected Builder() throws IOException {
      this(((ClientContext) null));
    }

    protected Builder(@Nullable ClientContext clientContext) {
      super(CustomTargetingKeyServiceStubSettings.newBuilder(clientContext));
    }

    protected Builder(CustomTargetingKeyServiceSettings settings) {
      super(settings.getStubSettings().toBuilder());
    }

    protected Builder(CustomTargetingKeyServiceStubSettings.Builder stubSettings) {
      super(stubSettings);
    }

    private static Builder createDefault() {
      return new Builder(CustomTargetingKeyServiceStubSettings.newBuilder());
    }

    public CustomTargetingKeyServiceStubSettings.Builder getStubSettingsBuilder() {
      return ((CustomTargetingKeyServiceStubSettings.Builder) getStubSettings());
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

    /** Returns the builder for the settings used for calls to getCustomTargetingKey. */
    public UnaryCallSettings.Builder<GetCustomTargetingKeyRequest, CustomTargetingKey>
        getCustomTargetingKeySettings() {
      return getStubSettingsBuilder().getCustomTargetingKeySettings();
    }

    /** Returns the builder for the settings used for calls to listCustomTargetingKeys. */
    public PagedCallSettings.Builder<
            ListCustomTargetingKeysRequest,
            ListCustomTargetingKeysResponse,
            ListCustomTargetingKeysPagedResponse>
        listCustomTargetingKeysSettings() {
      return getStubSettingsBuilder().listCustomTargetingKeysSettings();
    }

    /** Returns the builder for the settings used for calls to createCustomTargetingKey. */
    public UnaryCallSettings.Builder<CreateCustomTargetingKeyRequest, CustomTargetingKey>
        createCustomTargetingKeySettings() {
      return getStubSettingsBuilder().createCustomTargetingKeySettings();
    }

    /** Returns the builder for the settings used for calls to batchCreateCustomTargetingKeys. */
    public UnaryCallSettings.Builder<
            BatchCreateCustomTargetingKeysRequest, BatchCreateCustomTargetingKeysResponse>
        batchCreateCustomTargetingKeysSettings() {
      return getStubSettingsBuilder().batchCreateCustomTargetingKeysSettings();
    }

    /** Returns the builder for the settings used for calls to updateCustomTargetingKey. */
    public UnaryCallSettings.Builder<UpdateCustomTargetingKeyRequest, CustomTargetingKey>
        updateCustomTargetingKeySettings() {
      return getStubSettingsBuilder().updateCustomTargetingKeySettings();
    }

    /** Returns the builder for the settings used for calls to batchUpdateCustomTargetingKeys. */
    public UnaryCallSettings.Builder<
            BatchUpdateCustomTargetingKeysRequest, BatchUpdateCustomTargetingKeysResponse>
        batchUpdateCustomTargetingKeysSettings() {
      return getStubSettingsBuilder().batchUpdateCustomTargetingKeysSettings();
    }

    /** Returns the builder for the settings used for calls to batchActivateCustomTargetingKeys. */
    public UnaryCallSettings.Builder<
            BatchActivateCustomTargetingKeysRequest, BatchActivateCustomTargetingKeysResponse>
        batchActivateCustomTargetingKeysSettings() {
      return getStubSettingsBuilder().batchActivateCustomTargetingKeysSettings();
    }

    /**
     * Returns the builder for the settings used for calls to batchDeactivateCustomTargetingKeys.
     */
    public UnaryCallSettings.Builder<
            BatchDeactivateCustomTargetingKeysRequest, BatchDeactivateCustomTargetingKeysResponse>
        batchDeactivateCustomTargetingKeysSettings() {
      return getStubSettingsBuilder().batchDeactivateCustomTargetingKeysSettings();
    }

    @Override
    public CustomTargetingKeyServiceSettings build() throws IOException {
      return new CustomTargetingKeyServiceSettings(this);
    }
  }
}

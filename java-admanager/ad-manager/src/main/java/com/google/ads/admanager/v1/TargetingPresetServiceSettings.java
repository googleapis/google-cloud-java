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

import static com.google.ads.admanager.v1.TargetingPresetServiceClient.ListTargetingPresetsPagedResponse;

import com.google.ads.admanager.v1.stub.TargetingPresetServiceStubSettings;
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
 * Settings class to configure an instance of {@link TargetingPresetServiceClient}.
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
 * of getTargetingPreset:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * TargetingPresetServiceSettings.Builder targetingPresetServiceSettingsBuilder =
 *     TargetingPresetServiceSettings.newBuilder();
 * targetingPresetServiceSettingsBuilder
 *     .getTargetingPresetSettings()
 *     .setRetrySettings(
 *         targetingPresetServiceSettingsBuilder
 *             .getTargetingPresetSettings()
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
 * TargetingPresetServiceSettings targetingPresetServiceSettings =
 *     targetingPresetServiceSettingsBuilder.build();
 * }</pre>
 *
 * <p>Please refer to the <a href="https://docs.cloud.google.com/java/docs/client-retries">Client
 * Side Retry Guide</a> for additional support in setting retries.
 */
@NullMarked
@Generated("by gapic-generator-java")
public class TargetingPresetServiceSettings extends ClientSettings<TargetingPresetServiceSettings> {

  /** Returns the object with the settings used for calls to getTargetingPreset. */
  public UnaryCallSettings<GetTargetingPresetRequest, TargetingPreset>
      getTargetingPresetSettings() {
    return ((TargetingPresetServiceStubSettings) getStubSettings()).getTargetingPresetSettings();
  }

  /** Returns the object with the settings used for calls to listTargetingPresets. */
  public PagedCallSettings<
          ListTargetingPresetsRequest,
          ListTargetingPresetsResponse,
          ListTargetingPresetsPagedResponse>
      listTargetingPresetsSettings() {
    return ((TargetingPresetServiceStubSettings) getStubSettings()).listTargetingPresetsSettings();
  }

  /** Returns the object with the settings used for calls to createTargetingPreset. */
  public UnaryCallSettings<CreateTargetingPresetRequest, TargetingPreset>
      createTargetingPresetSettings() {
    return ((TargetingPresetServiceStubSettings) getStubSettings()).createTargetingPresetSettings();
  }

  /** Returns the object with the settings used for calls to batchCreateTargetingPresets. */
  public UnaryCallSettings<BatchCreateTargetingPresetsRequest, BatchCreateTargetingPresetsResponse>
      batchCreateTargetingPresetsSettings() {
    return ((TargetingPresetServiceStubSettings) getStubSettings())
        .batchCreateTargetingPresetsSettings();
  }

  /** Returns the object with the settings used for calls to updateTargetingPreset. */
  public UnaryCallSettings<UpdateTargetingPresetRequest, TargetingPreset>
      updateTargetingPresetSettings() {
    return ((TargetingPresetServiceStubSettings) getStubSettings()).updateTargetingPresetSettings();
  }

  /** Returns the object with the settings used for calls to batchUpdateTargetingPresets. */
  public UnaryCallSettings<BatchUpdateTargetingPresetsRequest, BatchUpdateTargetingPresetsResponse>
      batchUpdateTargetingPresetsSettings() {
    return ((TargetingPresetServiceStubSettings) getStubSettings())
        .batchUpdateTargetingPresetsSettings();
  }

  /** Returns the object with the settings used for calls to batchDeactivateTargetingPresets. */
  public UnaryCallSettings<
          BatchDeactivateTargetingPresetsRequest, BatchDeactivateTargetingPresetsResponse>
      batchDeactivateTargetingPresetsSettings() {
    return ((TargetingPresetServiceStubSettings) getStubSettings())
        .batchDeactivateTargetingPresetsSettings();
  }

  public static final TargetingPresetServiceSettings create(TargetingPresetServiceStubSettings stub)
      throws IOException {
    return new TargetingPresetServiceSettings.Builder(stub.toBuilder()).build();
  }

  /** Returns a builder for the default ExecutorProvider for this service. */
  public static InstantiatingExecutorProvider.Builder defaultExecutorProviderBuilder() {
    return TargetingPresetServiceStubSettings.defaultExecutorProviderBuilder();
  }

  /** Returns the default service endpoint. */
  public static String getDefaultEndpoint() {
    return TargetingPresetServiceStubSettings.getDefaultEndpoint();
  }

  /** Returns the default service scopes. */
  public static List<String> getDefaultServiceScopes() {
    return TargetingPresetServiceStubSettings.getDefaultServiceScopes();
  }

  /** Returns a builder for the default credentials for this service. */
  public static GoogleCredentialsProvider.Builder defaultCredentialsProviderBuilder() {
    return TargetingPresetServiceStubSettings.defaultCredentialsProviderBuilder();
  }

  /** Returns a builder for the default ChannelProvider for this service. */
  public static InstantiatingHttpJsonChannelProvider.Builder
      defaultHttpJsonTransportProviderBuilder() {
    return TargetingPresetServiceStubSettings.defaultHttpJsonTransportProviderBuilder();
  }

  public static TransportChannelProvider defaultTransportChannelProvider() {
    return TargetingPresetServiceStubSettings.defaultTransportChannelProvider();
  }

  public static ApiClientHeaderProvider.Builder defaultApiClientHeaderProviderBuilder() {
    return TargetingPresetServiceStubSettings.defaultApiClientHeaderProviderBuilder();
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

  protected TargetingPresetServiceSettings(Builder settingsBuilder) throws IOException {
    super(settingsBuilder);
  }

  /** Builder for TargetingPresetServiceSettings. */
  public static class Builder
      extends ClientSettings.Builder<TargetingPresetServiceSettings, Builder> {

    protected Builder() throws IOException {
      this(((ClientContext) null));
    }

    protected Builder(@Nullable ClientContext clientContext) {
      super(TargetingPresetServiceStubSettings.newBuilder(clientContext));
    }

    protected Builder(TargetingPresetServiceSettings settings) {
      super(settings.getStubSettings().toBuilder());
    }

    protected Builder(TargetingPresetServiceStubSettings.Builder stubSettings) {
      super(stubSettings);
    }

    private static Builder createDefault() {
      return new Builder(TargetingPresetServiceStubSettings.newBuilder());
    }

    public TargetingPresetServiceStubSettings.Builder getStubSettingsBuilder() {
      return ((TargetingPresetServiceStubSettings.Builder) getStubSettings());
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

    /** Returns the builder for the settings used for calls to getTargetingPreset. */
    public UnaryCallSettings.Builder<GetTargetingPresetRequest, TargetingPreset>
        getTargetingPresetSettings() {
      return getStubSettingsBuilder().getTargetingPresetSettings();
    }

    /** Returns the builder for the settings used for calls to listTargetingPresets. */
    public PagedCallSettings.Builder<
            ListTargetingPresetsRequest,
            ListTargetingPresetsResponse,
            ListTargetingPresetsPagedResponse>
        listTargetingPresetsSettings() {
      return getStubSettingsBuilder().listTargetingPresetsSettings();
    }

    /** Returns the builder for the settings used for calls to createTargetingPreset. */
    public UnaryCallSettings.Builder<CreateTargetingPresetRequest, TargetingPreset>
        createTargetingPresetSettings() {
      return getStubSettingsBuilder().createTargetingPresetSettings();
    }

    /** Returns the builder for the settings used for calls to batchCreateTargetingPresets. */
    public UnaryCallSettings.Builder<
            BatchCreateTargetingPresetsRequest, BatchCreateTargetingPresetsResponse>
        batchCreateTargetingPresetsSettings() {
      return getStubSettingsBuilder().batchCreateTargetingPresetsSettings();
    }

    /** Returns the builder for the settings used for calls to updateTargetingPreset. */
    public UnaryCallSettings.Builder<UpdateTargetingPresetRequest, TargetingPreset>
        updateTargetingPresetSettings() {
      return getStubSettingsBuilder().updateTargetingPresetSettings();
    }

    /** Returns the builder for the settings used for calls to batchUpdateTargetingPresets. */
    public UnaryCallSettings.Builder<
            BatchUpdateTargetingPresetsRequest, BatchUpdateTargetingPresetsResponse>
        batchUpdateTargetingPresetsSettings() {
      return getStubSettingsBuilder().batchUpdateTargetingPresetsSettings();
    }

    /** Returns the builder for the settings used for calls to batchDeactivateTargetingPresets. */
    public UnaryCallSettings.Builder<
            BatchDeactivateTargetingPresetsRequest, BatchDeactivateTargetingPresetsResponse>
        batchDeactivateTargetingPresetsSettings() {
      return getStubSettingsBuilder().batchDeactivateTargetingPresetsSettings();
    }

    @Override
    public TargetingPresetServiceSettings build() throws IOException {
      return new TargetingPresetServiceSettings(this);
    }
  }
}

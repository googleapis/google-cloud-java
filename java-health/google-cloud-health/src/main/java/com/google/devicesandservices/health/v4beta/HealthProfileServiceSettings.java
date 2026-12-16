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

package com.google.devicesandservices.health.v4beta;

import static com.google.devicesandservices.health.v4beta.HealthProfileServiceClient.ListPairedDevicesPagedResponse;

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
import com.google.devicesandservices.health.v4beta.stub.HealthProfileServiceStubSettings;
import java.io.IOException;
import java.util.List;
import javax.annotation.Generated;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

// AUTO-GENERATED DOCUMENTATION AND CLASS.
/**
 * Settings class to configure an instance of {@link HealthProfileServiceClient}.
 *
 * <p>The default instance has everything set to sensible defaults:
 *
 * <ul>
 *   <li>The default service address (health.googleapis.com) and default port (443) are used.
 *   <li>Credentials are acquired automatically through Application Default Credentials.
 *   <li>Retries are configured for idempotent methods but not for non-idempotent methods.
 * </ul>
 *
 * <p>The builder of this class is recursive, so contained classes are themselves builders. When
 * build() is called, the tree of builders is called to create the complete settings object.
 *
 * <p>For example, to set the <a
 * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.retrying.RetrySettings">RetrySettings</a>
 * of getProfile:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * HealthProfileServiceSettings.Builder healthProfileServiceSettingsBuilder =
 *     HealthProfileServiceSettings.newBuilder();
 * healthProfileServiceSettingsBuilder
 *     .getProfileSettings()
 *     .setRetrySettings(
 *         healthProfileServiceSettingsBuilder
 *             .getProfileSettings()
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
 * HealthProfileServiceSettings healthProfileServiceSettings =
 *     healthProfileServiceSettingsBuilder.build();
 * }</pre>
 *
 * <p>Please refer to the <a href="https://docs.cloud.google.com/java/docs/client-retries">Client
 * Side Retry Guide</a> for additional support in setting retries.
 */
@NullMarked
@BetaApi
@Generated("by gapic-generator-java")
public class HealthProfileServiceSettings extends ClientSettings<HealthProfileServiceSettings> {

  /** Returns the object with the settings used for calls to getProfile. */
  public UnaryCallSettings<GetProfileRequest, Profile> getProfileSettings() {
    return ((HealthProfileServiceStubSettings) getStubSettings()).getProfileSettings();
  }

  /** Returns the object with the settings used for calls to updateProfile. */
  public UnaryCallSettings<UpdateProfileRequest, Profile> updateProfileSettings() {
    return ((HealthProfileServiceStubSettings) getStubSettings()).updateProfileSettings();
  }

  /** Returns the object with the settings used for calls to getSettings. */
  public UnaryCallSettings<GetSettingsRequest, Settings> getSettingsSettings() {
    return ((HealthProfileServiceStubSettings) getStubSettings()).getSettingsSettings();
  }

  /** Returns the object with the settings used for calls to updateSettings. */
  public UnaryCallSettings<UpdateSettingsRequest, Settings> updateSettingsSettings() {
    return ((HealthProfileServiceStubSettings) getStubSettings()).updateSettingsSettings();
  }

  /** Returns the object with the settings used for calls to getIdentity. */
  public UnaryCallSettings<GetIdentityRequest, Identity> getIdentitySettings() {
    return ((HealthProfileServiceStubSettings) getStubSettings()).getIdentitySettings();
  }

  /** Returns the object with the settings used for calls to getIrnProfile. */
  public UnaryCallSettings<GetIrnProfileRequest, IrnProfile> getIrnProfileSettings() {
    return ((HealthProfileServiceStubSettings) getStubSettings()).getIrnProfileSettings();
  }

  /** Returns the object with the settings used for calls to getPairedDevice. */
  public UnaryCallSettings<GetPairedDeviceRequest, PairedDevice> getPairedDeviceSettings() {
    return ((HealthProfileServiceStubSettings) getStubSettings()).getPairedDeviceSettings();
  }

  /** Returns the object with the settings used for calls to listPairedDevices. */
  public PagedCallSettings<
          ListPairedDevicesRequest, ListPairedDevicesResponse, ListPairedDevicesPagedResponse>
      listPairedDevicesSettings() {
    return ((HealthProfileServiceStubSettings) getStubSettings()).listPairedDevicesSettings();
  }

  public static final HealthProfileServiceSettings create(HealthProfileServiceStubSettings stub)
      throws IOException {
    return new HealthProfileServiceSettings.Builder(stub.toBuilder()).build();
  }

  /** Returns a builder for the default ExecutorProvider for this service. */
  public static InstantiatingExecutorProvider.Builder defaultExecutorProviderBuilder() {
    return HealthProfileServiceStubSettings.defaultExecutorProviderBuilder();
  }

  /** Returns the default service endpoint. */
  public static String getDefaultEndpoint() {
    return HealthProfileServiceStubSettings.getDefaultEndpoint();
  }

  /** Returns the default service scopes. */
  public static List<String> getDefaultServiceScopes() {
    return HealthProfileServiceStubSettings.getDefaultServiceScopes();
  }

  /** Returns a builder for the default credentials for this service. */
  public static GoogleCredentialsProvider.Builder defaultCredentialsProviderBuilder() {
    return HealthProfileServiceStubSettings.defaultCredentialsProviderBuilder();
  }

  /** Returns a builder for the default gRPC ChannelProvider for this service. */
  public static InstantiatingGrpcChannelProvider.Builder defaultGrpcTransportProviderBuilder() {
    return HealthProfileServiceStubSettings.defaultGrpcTransportProviderBuilder();
  }

  /** Returns a builder for the default REST ChannelProvider for this service. */
  @BetaApi
  public static InstantiatingHttpJsonChannelProvider.Builder
      defaultHttpJsonTransportProviderBuilder() {
    return HealthProfileServiceStubSettings.defaultHttpJsonTransportProviderBuilder();
  }

  public static TransportChannelProvider defaultTransportChannelProvider() {
    return HealthProfileServiceStubSettings.defaultTransportChannelProvider();
  }

  public static ApiClientHeaderProvider.Builder defaultApiClientHeaderProviderBuilder() {
    return HealthProfileServiceStubSettings.defaultApiClientHeaderProviderBuilder();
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

  protected HealthProfileServiceSettings(Builder settingsBuilder) throws IOException {
    super(settingsBuilder);
  }

  /** Builder for HealthProfileServiceSettings. */
  public static class Builder
      extends ClientSettings.Builder<HealthProfileServiceSettings, Builder> {

    protected Builder() throws IOException {
      this(((ClientContext) null));
    }

    protected Builder(@Nullable ClientContext clientContext) {
      super(HealthProfileServiceStubSettings.newBuilder(clientContext));
    }

    protected Builder(HealthProfileServiceSettings settings) {
      super(settings.getStubSettings().toBuilder());
    }

    protected Builder(HealthProfileServiceStubSettings.Builder stubSettings) {
      super(stubSettings);
    }

    private static Builder createDefault() {
      return new Builder(HealthProfileServiceStubSettings.newBuilder());
    }

    private static Builder createHttpJsonDefault() {
      return new Builder(HealthProfileServiceStubSettings.newHttpJsonBuilder());
    }

    public HealthProfileServiceStubSettings.Builder getStubSettingsBuilder() {
      return ((HealthProfileServiceStubSettings.Builder) getStubSettings());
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

    /** Returns the builder for the settings used for calls to getProfile. */
    public UnaryCallSettings.Builder<GetProfileRequest, Profile> getProfileSettings() {
      return getStubSettingsBuilder().getProfileSettings();
    }

    /** Returns the builder for the settings used for calls to updateProfile. */
    public UnaryCallSettings.Builder<UpdateProfileRequest, Profile> updateProfileSettings() {
      return getStubSettingsBuilder().updateProfileSettings();
    }

    /** Returns the builder for the settings used for calls to getSettings. */
    public UnaryCallSettings.Builder<GetSettingsRequest, Settings> getSettingsSettings() {
      return getStubSettingsBuilder().getSettingsSettings();
    }

    /** Returns the builder for the settings used for calls to updateSettings. */
    public UnaryCallSettings.Builder<UpdateSettingsRequest, Settings> updateSettingsSettings() {
      return getStubSettingsBuilder().updateSettingsSettings();
    }

    /** Returns the builder for the settings used for calls to getIdentity. */
    public UnaryCallSettings.Builder<GetIdentityRequest, Identity> getIdentitySettings() {
      return getStubSettingsBuilder().getIdentitySettings();
    }

    /** Returns the builder for the settings used for calls to getIrnProfile. */
    public UnaryCallSettings.Builder<GetIrnProfileRequest, IrnProfile> getIrnProfileSettings() {
      return getStubSettingsBuilder().getIrnProfileSettings();
    }

    /** Returns the builder for the settings used for calls to getPairedDevice. */
    public UnaryCallSettings.Builder<GetPairedDeviceRequest, PairedDevice>
        getPairedDeviceSettings() {
      return getStubSettingsBuilder().getPairedDeviceSettings();
    }

    /** Returns the builder for the settings used for calls to listPairedDevices. */
    public PagedCallSettings.Builder<
            ListPairedDevicesRequest, ListPairedDevicesResponse, ListPairedDevicesPagedResponse>
        listPairedDevicesSettings() {
      return getStubSettingsBuilder().listPairedDevicesSettings();
    }

    @Override
    public HealthProfileServiceSettings build() throws IOException {
      return new HealthProfileServiceSettings(this);
    }
  }
}

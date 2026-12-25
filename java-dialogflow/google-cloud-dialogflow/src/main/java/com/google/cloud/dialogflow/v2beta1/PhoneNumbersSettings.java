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

package com.google.cloud.dialogflow.v2beta1;

import static com.google.cloud.dialogflow.v2beta1.PhoneNumbersClient.ListLocationsPagedResponse;
import static com.google.cloud.dialogflow.v2beta1.PhoneNumbersClient.ListPhoneNumbersPagedResponse;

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
import com.google.cloud.dialogflow.v2beta1.stub.PhoneNumbersStubSettings;
import com.google.cloud.location.GetLocationRequest;
import com.google.cloud.location.ListLocationsRequest;
import com.google.cloud.location.ListLocationsResponse;
import com.google.cloud.location.Location;
import java.io.IOException;
import java.util.List;
import javax.annotation.Generated;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

// AUTO-GENERATED DOCUMENTATION AND CLASS.
/**
 * Settings class to configure an instance of {@link PhoneNumbersClient}.
 *
 * <p>The default instance has everything set to sensible defaults:
 *
 * <ul>
 *   <li>The default service address (dialogflow.googleapis.com) and default port (443) are used.
 *   <li>Credentials are acquired automatically through Application Default Credentials.
 *   <li>Retries are configured for idempotent methods but not for non-idempotent methods.
 * </ul>
 *
 * <p>The builder of this class is recursive, so contained classes are themselves builders. When
 * build() is called, the tree of builders is called to create the complete settings object.
 *
 * <p>For example, to set the <a
 * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.retrying.RetrySettings">RetrySettings</a>
 * of updatePhoneNumber:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * PhoneNumbersSettings.Builder phoneNumbersSettingsBuilder = PhoneNumbersSettings.newBuilder();
 * phoneNumbersSettingsBuilder
 *     .updatePhoneNumberSettings()
 *     .setRetrySettings(
 *         phoneNumbersSettingsBuilder
 *             .updatePhoneNumberSettings()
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
 * PhoneNumbersSettings phoneNumbersSettings = phoneNumbersSettingsBuilder.build();
 * }</pre>
 *
 * <p>Please refer to the <a href="https://docs.cloud.google.com/java/docs/client-retries">Client
 * Side Retry Guide</a> for additional support in setting retries.
 */
@NullMarked
@BetaApi
@Generated("by gapic-generator-java")
public class PhoneNumbersSettings extends ClientSettings<PhoneNumbersSettings> {

  /** Returns the object with the settings used for calls to listPhoneNumbers. */
  public PagedCallSettings<
          ListPhoneNumbersRequest, ListPhoneNumbersResponse, ListPhoneNumbersPagedResponse>
      listPhoneNumbersSettings() {
    return ((PhoneNumbersStubSettings) getStubSettings()).listPhoneNumbersSettings();
  }

  /** Returns the object with the settings used for calls to updatePhoneNumber. */
  public UnaryCallSettings<UpdatePhoneNumberRequest, PhoneNumber> updatePhoneNumberSettings() {
    return ((PhoneNumbersStubSettings) getStubSettings()).updatePhoneNumberSettings();
  }

  /** Returns the object with the settings used for calls to deletePhoneNumber. */
  public UnaryCallSettings<DeletePhoneNumberRequest, PhoneNumber> deletePhoneNumberSettings() {
    return ((PhoneNumbersStubSettings) getStubSettings()).deletePhoneNumberSettings();
  }

  /** Returns the object with the settings used for calls to undeletePhoneNumber. */
  public UnaryCallSettings<UndeletePhoneNumberRequest, PhoneNumber> undeletePhoneNumberSettings() {
    return ((PhoneNumbersStubSettings) getStubSettings()).undeletePhoneNumberSettings();
  }

  /** Returns the object with the settings used for calls to listLocations. */
  public PagedCallSettings<ListLocationsRequest, ListLocationsResponse, ListLocationsPagedResponse>
      listLocationsSettings() {
    return ((PhoneNumbersStubSettings) getStubSettings()).listLocationsSettings();
  }

  /** Returns the object with the settings used for calls to getLocation. */
  public UnaryCallSettings<GetLocationRequest, Location> getLocationSettings() {
    return ((PhoneNumbersStubSettings) getStubSettings()).getLocationSettings();
  }

  public static final PhoneNumbersSettings create(PhoneNumbersStubSettings stub)
      throws IOException {
    return new PhoneNumbersSettings.Builder(stub.toBuilder()).build();
  }

  /** Returns a builder for the default ExecutorProvider for this service. */
  public static InstantiatingExecutorProvider.Builder defaultExecutorProviderBuilder() {
    return PhoneNumbersStubSettings.defaultExecutorProviderBuilder();
  }

  /** Returns the default service endpoint. */
  public static String getDefaultEndpoint() {
    return PhoneNumbersStubSettings.getDefaultEndpoint();
  }

  /** Returns the default service scopes. */
  public static List<String> getDefaultServiceScopes() {
    return PhoneNumbersStubSettings.getDefaultServiceScopes();
  }

  /** Returns a builder for the default credentials for this service. */
  public static GoogleCredentialsProvider.Builder defaultCredentialsProviderBuilder() {
    return PhoneNumbersStubSettings.defaultCredentialsProviderBuilder();
  }

  /** Returns a builder for the default gRPC ChannelProvider for this service. */
  public static InstantiatingGrpcChannelProvider.Builder defaultGrpcTransportProviderBuilder() {
    return PhoneNumbersStubSettings.defaultGrpcTransportProviderBuilder();
  }

  /** Returns a builder for the default REST ChannelProvider for this service. */
  @BetaApi
  public static InstantiatingHttpJsonChannelProvider.Builder
      defaultHttpJsonTransportProviderBuilder() {
    return PhoneNumbersStubSettings.defaultHttpJsonTransportProviderBuilder();
  }

  public static TransportChannelProvider defaultTransportChannelProvider() {
    return PhoneNumbersStubSettings.defaultTransportChannelProvider();
  }

  public static ApiClientHeaderProvider.Builder defaultApiClientHeaderProviderBuilder() {
    return PhoneNumbersStubSettings.defaultApiClientHeaderProviderBuilder();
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

  protected PhoneNumbersSettings(Builder settingsBuilder) throws IOException {
    super(settingsBuilder);
  }

  /** Builder for PhoneNumbersSettings. */
  public static class Builder extends ClientSettings.Builder<PhoneNumbersSettings, Builder> {

    protected Builder() throws IOException {
      this(((ClientContext) null));
    }

    protected Builder(@Nullable ClientContext clientContext) {
      super(PhoneNumbersStubSettings.newBuilder(clientContext));
    }

    protected Builder(PhoneNumbersSettings settings) {
      super(settings.getStubSettings().toBuilder());
    }

    protected Builder(PhoneNumbersStubSettings.Builder stubSettings) {
      super(stubSettings);
    }

    private static Builder createDefault() {
      return new Builder(PhoneNumbersStubSettings.newBuilder());
    }

    private static Builder createHttpJsonDefault() {
      return new Builder(PhoneNumbersStubSettings.newHttpJsonBuilder());
    }

    public PhoneNumbersStubSettings.Builder getStubSettingsBuilder() {
      return ((PhoneNumbersStubSettings.Builder) getStubSettings());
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

    /** Returns the builder for the settings used for calls to listPhoneNumbers. */
    public PagedCallSettings.Builder<
            ListPhoneNumbersRequest, ListPhoneNumbersResponse, ListPhoneNumbersPagedResponse>
        listPhoneNumbersSettings() {
      return getStubSettingsBuilder().listPhoneNumbersSettings();
    }

    /** Returns the builder for the settings used for calls to updatePhoneNumber. */
    public UnaryCallSettings.Builder<UpdatePhoneNumberRequest, PhoneNumber>
        updatePhoneNumberSettings() {
      return getStubSettingsBuilder().updatePhoneNumberSettings();
    }

    /** Returns the builder for the settings used for calls to deletePhoneNumber. */
    public UnaryCallSettings.Builder<DeletePhoneNumberRequest, PhoneNumber>
        deletePhoneNumberSettings() {
      return getStubSettingsBuilder().deletePhoneNumberSettings();
    }

    /** Returns the builder for the settings used for calls to undeletePhoneNumber. */
    public UnaryCallSettings.Builder<UndeletePhoneNumberRequest, PhoneNumber>
        undeletePhoneNumberSettings() {
      return getStubSettingsBuilder().undeletePhoneNumberSettings();
    }

    /** Returns the builder for the settings used for calls to listLocations. */
    public PagedCallSettings.Builder<
            ListLocationsRequest, ListLocationsResponse, ListLocationsPagedResponse>
        listLocationsSettings() {
      return getStubSettingsBuilder().listLocationsSettings();
    }

    /** Returns the builder for the settings used for calls to getLocation. */
    public UnaryCallSettings.Builder<GetLocationRequest, Location> getLocationSettings() {
      return getStubSettingsBuilder().getLocationSettings();
    }

    @Override
    public PhoneNumbersSettings build() throws IOException {
      return new PhoneNumbersSettings(this);
    }
  }
}

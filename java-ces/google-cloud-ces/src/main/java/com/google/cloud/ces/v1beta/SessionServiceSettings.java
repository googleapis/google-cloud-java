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

package com.google.cloud.ces.v1beta;

import static com.google.cloud.ces.v1beta.SessionServiceClient.ListLocationsPagedResponse;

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
import com.google.api.gax.rpc.ServerStreamingCallSettings;
import com.google.api.gax.rpc.StreamingCallSettings;
import com.google.api.gax.rpc.TransportChannelProvider;
import com.google.api.gax.rpc.UnaryCallSettings;
import com.google.cloud.ces.v1beta.stub.SessionServiceStubSettings;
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
 * Settings class to configure an instance of {@link SessionServiceClient}.
 *
 * <p>The default instance has everything set to sensible defaults:
 *
 * <ul>
 *   <li>The default service address (ces.googleapis.com) and default port (443) are used.
 *   <li>Credentials are acquired automatically through Application Default Credentials.
 *   <li>Retries are configured for idempotent methods but not for non-idempotent methods.
 * </ul>
 *
 * <p>The builder of this class is recursive, so contained classes are themselves builders. When
 * build() is called, the tree of builders is called to create the complete settings object.
 *
 * <p>For example, to set the <a
 * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.retrying.RetrySettings">RetrySettings</a>
 * of runSession:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * SessionServiceSettings.Builder sessionServiceSettingsBuilder =
 *     SessionServiceSettings.newBuilder();
 * sessionServiceSettingsBuilder
 *     .runSessionSettings()
 *     .setRetrySettings(
 *         sessionServiceSettingsBuilder
 *             .runSessionSettings()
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
 * SessionServiceSettings sessionServiceSettings = sessionServiceSettingsBuilder.build();
 * }</pre>
 *
 * <p>Please refer to the <a href="https://docs.cloud.google.com/java/docs/client-retries">Client
 * Side Retry Guide</a> for additional support in setting retries.
 */
@NullMarked
@BetaApi
@Generated("by gapic-generator-java")
public class SessionServiceSettings extends ClientSettings<SessionServiceSettings> {

  /** Returns the object with the settings used for calls to runSession. */
  public UnaryCallSettings<RunSessionRequest, RunSessionResponse> runSessionSettings() {
    return ((SessionServiceStubSettings) getStubSettings()).runSessionSettings();
  }

  /** Returns the object with the settings used for calls to streamRunSession. */
  public ServerStreamingCallSettings<RunSessionRequest, RunSessionResponse>
      streamRunSessionSettings() {
    return ((SessionServiceStubSettings) getStubSettings()).streamRunSessionSettings();
  }

  /** Returns the object with the settings used for calls to bidiRunSession. */
  public StreamingCallSettings<BidiSessionClientMessage, BidiSessionServerMessage>
      bidiRunSessionSettings() {
    return ((SessionServiceStubSettings) getStubSettings()).bidiRunSessionSettings();
  }

  /** Returns the object with the settings used for calls to streamChatAiAssistant. */
  public ServerStreamingCallSettings<StreamChatAiAssistantRequest, StreamChatAiAssistantResponse>
      streamChatAiAssistantSettings() {
    return ((SessionServiceStubSettings) getStubSettings()).streamChatAiAssistantSettings();
  }

  /** Returns the object with the settings used for calls to cancelAssistantTurn. */
  public UnaryCallSettings<CancelAssistantTurnRequest, CancelAssistantTurnResponse>
      cancelAssistantTurnSettings() {
    return ((SessionServiceStubSettings) getStubSettings()).cancelAssistantTurnSettings();
  }

  /** Returns the object with the settings used for calls to generateOnboardingSuggestions. */
  public UnaryCallSettings<
          GenerateOnboardingSuggestionsRequest, GenerateOnboardingSuggestionsResponse>
      generateOnboardingSuggestionsSettings() {
    return ((SessionServiceStubSettings) getStubSettings()).generateOnboardingSuggestionsSettings();
  }

  /** Returns the object with the settings used for calls to listLocations. */
  public PagedCallSettings<ListLocationsRequest, ListLocationsResponse, ListLocationsPagedResponse>
      listLocationsSettings() {
    return ((SessionServiceStubSettings) getStubSettings()).listLocationsSettings();
  }

  /** Returns the object with the settings used for calls to getLocation. */
  public UnaryCallSettings<GetLocationRequest, Location> getLocationSettings() {
    return ((SessionServiceStubSettings) getStubSettings()).getLocationSettings();
  }

  public static final SessionServiceSettings create(SessionServiceStubSettings stub)
      throws IOException {
    return new SessionServiceSettings.Builder(stub.toBuilder()).build();
  }

  /** Returns a builder for the default ExecutorProvider for this service. */
  public static InstantiatingExecutorProvider.Builder defaultExecutorProviderBuilder() {
    return SessionServiceStubSettings.defaultExecutorProviderBuilder();
  }

  /** Returns the default service endpoint. */
  public static String getDefaultEndpoint() {
    return SessionServiceStubSettings.getDefaultEndpoint();
  }

  /** Returns the default service scopes. */
  public static List<String> getDefaultServiceScopes() {
    return SessionServiceStubSettings.getDefaultServiceScopes();
  }

  /** Returns a builder for the default credentials for this service. */
  public static GoogleCredentialsProvider.Builder defaultCredentialsProviderBuilder() {
    return SessionServiceStubSettings.defaultCredentialsProviderBuilder();
  }

  /** Returns a builder for the default gRPC ChannelProvider for this service. */
  public static InstantiatingGrpcChannelProvider.Builder defaultGrpcTransportProviderBuilder() {
    return SessionServiceStubSettings.defaultGrpcTransportProviderBuilder();
  }

  /** Returns a builder for the default REST ChannelProvider for this service. */
  @BetaApi
  public static InstantiatingHttpJsonChannelProvider.Builder
      defaultHttpJsonTransportProviderBuilder() {
    return SessionServiceStubSettings.defaultHttpJsonTransportProviderBuilder();
  }

  public static TransportChannelProvider defaultTransportChannelProvider() {
    return SessionServiceStubSettings.defaultTransportChannelProvider();
  }

  public static ApiClientHeaderProvider.Builder defaultApiClientHeaderProviderBuilder() {
    return SessionServiceStubSettings.defaultApiClientHeaderProviderBuilder();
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

  protected SessionServiceSettings(Builder settingsBuilder) throws IOException {
    super(settingsBuilder);
  }

  /** Builder for SessionServiceSettings. */
  public static class Builder extends ClientSettings.Builder<SessionServiceSettings, Builder> {

    protected Builder() throws IOException {
      this(((ClientContext) null));
    }

    protected Builder(@Nullable ClientContext clientContext) {
      super(SessionServiceStubSettings.newBuilder(clientContext));
    }

    protected Builder(SessionServiceSettings settings) {
      super(settings.getStubSettings().toBuilder());
    }

    protected Builder(SessionServiceStubSettings.Builder stubSettings) {
      super(stubSettings);
    }

    private static Builder createDefault() {
      return new Builder(SessionServiceStubSettings.newBuilder());
    }

    private static Builder createHttpJsonDefault() {
      return new Builder(SessionServiceStubSettings.newHttpJsonBuilder());
    }

    public SessionServiceStubSettings.Builder getStubSettingsBuilder() {
      return ((SessionServiceStubSettings.Builder) getStubSettings());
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

    /** Returns the builder for the settings used for calls to runSession. */
    public UnaryCallSettings.Builder<RunSessionRequest, RunSessionResponse> runSessionSettings() {
      return getStubSettingsBuilder().runSessionSettings();
    }

    /** Returns the builder for the settings used for calls to streamRunSession. */
    public ServerStreamingCallSettings.Builder<RunSessionRequest, RunSessionResponse>
        streamRunSessionSettings() {
      return getStubSettingsBuilder().streamRunSessionSettings();
    }

    /** Returns the builder for the settings used for calls to bidiRunSession. */
    public StreamingCallSettings.Builder<BidiSessionClientMessage, BidiSessionServerMessage>
        bidiRunSessionSettings() {
      return getStubSettingsBuilder().bidiRunSessionSettings();
    }

    /** Returns the builder for the settings used for calls to streamChatAiAssistant. */
    public ServerStreamingCallSettings.Builder<
            StreamChatAiAssistantRequest, StreamChatAiAssistantResponse>
        streamChatAiAssistantSettings() {
      return getStubSettingsBuilder().streamChatAiAssistantSettings();
    }

    /** Returns the builder for the settings used for calls to cancelAssistantTurn. */
    public UnaryCallSettings.Builder<CancelAssistantTurnRequest, CancelAssistantTurnResponse>
        cancelAssistantTurnSettings() {
      return getStubSettingsBuilder().cancelAssistantTurnSettings();
    }

    /** Returns the builder for the settings used for calls to generateOnboardingSuggestions. */
    public UnaryCallSettings.Builder<
            GenerateOnboardingSuggestionsRequest, GenerateOnboardingSuggestionsResponse>
        generateOnboardingSuggestionsSettings() {
      return getStubSettingsBuilder().generateOnboardingSuggestionsSettings();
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
    public SessionServiceSettings build() throws IOException {
      return new SessionServiceSettings(this);
    }
  }
}

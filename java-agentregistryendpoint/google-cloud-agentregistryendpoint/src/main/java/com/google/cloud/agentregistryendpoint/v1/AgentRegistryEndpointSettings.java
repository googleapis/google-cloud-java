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

package com.google.cloud.agentregistryendpoint.v1;

import static com.google.cloud.agentregistryendpoint.v1.AgentRegistryEndpointClient.ListAiApplicationAgentsPagedResponse;
import static com.google.cloud.agentregistryendpoint.v1.AgentRegistryEndpointClient.ListAiApplicationEndpointsPagedResponse;
import static com.google.cloud.agentregistryendpoint.v1.AgentRegistryEndpointClient.ListAiApplicationMcpServersPagedResponse;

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
import com.google.cloud.agentregistry.v1.Endpoint;
import com.google.cloud.agentregistry.v1.McpServer;
import com.google.cloud.agentregistryendpoint.v1.stub.AgentRegistryEndpointStubSettings;
import java.io.IOException;
import java.util.List;
import javax.annotation.Generated;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

// AUTO-GENERATED DOCUMENTATION AND CLASS.
/**
 * Settings class to configure an instance of {@link AgentRegistryEndpointClient}.
 *
 * <p>The default instance has everything set to sensible defaults:
 *
 * <ul>
 *   <li>The default service address (agentregistryendpoint.googleapis.com) and default port (443)
 *       are used.
 *   <li>Credentials are acquired automatically through Application Default Credentials.
 *   <li>Retries are configured for idempotent methods but not for non-idempotent methods.
 * </ul>
 *
 * <p>The builder of this class is recursive, so contained classes are themselves builders. When
 * build() is called, the tree of builders is called to create the complete settings object.
 *
 * <p>For example, to set the <a
 * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.retrying.RetrySettings">RetrySettings</a>
 * of getAiApplicationMcpServer:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * AgentRegistryEndpointSettings.Builder agentRegistryEndpointSettingsBuilder =
 *     AgentRegistryEndpointSettings.newBuilder();
 * agentRegistryEndpointSettingsBuilder
 *     .getAiApplicationMcpServerSettings()
 *     .setRetrySettings(
 *         agentRegistryEndpointSettingsBuilder
 *             .getAiApplicationMcpServerSettings()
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
 * AgentRegistryEndpointSettings agentRegistryEndpointSettings =
 *     agentRegistryEndpointSettingsBuilder.build();
 * }</pre>
 *
 * <p>Please refer to the <a href="https://docs.cloud.google.com/java/docs/client-retries">Client
 * Side Retry Guide</a> for additional support in setting retries.
 */
@NullMarked
@Generated("by gapic-generator-java")
public class AgentRegistryEndpointSettings extends ClientSettings<AgentRegistryEndpointSettings> {

  /** Returns the object with the settings used for calls to getAiApplicationMcpServer. */
  public UnaryCallSettings<GetAiApplicationMcpServerRequest, McpServer>
      getAiApplicationMcpServerSettings() {
    return ((AgentRegistryEndpointStubSettings) getStubSettings())
        .getAiApplicationMcpServerSettings();
  }

  /** Returns the object with the settings used for calls to getAiApplicationEndpoint. */
  public UnaryCallSettings<GetAiApplicationEndpointRequest, Endpoint>
      getAiApplicationEndpointSettings() {
    return ((AgentRegistryEndpointStubSettings) getStubSettings())
        .getAiApplicationEndpointSettings();
  }

  /** Returns the object with the settings used for calls to listAiApplicationAgents. */
  public PagedCallSettings<
          ListAiApplicationAgentsRequest,
          ListAiApplicationAgentsResponse,
          ListAiApplicationAgentsPagedResponse>
      listAiApplicationAgentsSettings() {
    return ((AgentRegistryEndpointStubSettings) getStubSettings())
        .listAiApplicationAgentsSettings();
  }

  /** Returns the object with the settings used for calls to listAiApplicationMcpServers. */
  public PagedCallSettings<
          ListAiApplicationMcpServersRequest,
          ListAiApplicationMcpServersResponse,
          ListAiApplicationMcpServersPagedResponse>
      listAiApplicationMcpServersSettings() {
    return ((AgentRegistryEndpointStubSettings) getStubSettings())
        .listAiApplicationMcpServersSettings();
  }

  /** Returns the object with the settings used for calls to listAiApplicationEndpoints. */
  public PagedCallSettings<
          ListAiApplicationEndpointsRequest,
          ListAiApplicationEndpointsResponse,
          ListAiApplicationEndpointsPagedResponse>
      listAiApplicationEndpointsSettings() {
    return ((AgentRegistryEndpointStubSettings) getStubSettings())
        .listAiApplicationEndpointsSettings();
  }

  public static final AgentRegistryEndpointSettings create(AgentRegistryEndpointStubSettings stub)
      throws IOException {
    return new AgentRegistryEndpointSettings.Builder(stub.toBuilder()).build();
  }

  /** Returns a builder for the default ExecutorProvider for this service. */
  public static InstantiatingExecutorProvider.Builder defaultExecutorProviderBuilder() {
    return AgentRegistryEndpointStubSettings.defaultExecutorProviderBuilder();
  }

  /** Returns the default service endpoint. */
  public static String getDefaultEndpoint() {
    return AgentRegistryEndpointStubSettings.getDefaultEndpoint();
  }

  /** Returns the default service scopes. */
  public static List<String> getDefaultServiceScopes() {
    return AgentRegistryEndpointStubSettings.getDefaultServiceScopes();
  }

  /** Returns a builder for the default credentials for this service. */
  public static GoogleCredentialsProvider.Builder defaultCredentialsProviderBuilder() {
    return AgentRegistryEndpointStubSettings.defaultCredentialsProviderBuilder();
  }

  /** Returns a builder for the default gRPC ChannelProvider for this service. */
  public static InstantiatingGrpcChannelProvider.Builder defaultGrpcTransportProviderBuilder() {
    return AgentRegistryEndpointStubSettings.defaultGrpcTransportProviderBuilder();
  }

  /** Returns a builder for the default REST ChannelProvider for this service. */
  @BetaApi
  public static InstantiatingHttpJsonChannelProvider.Builder
      defaultHttpJsonTransportProviderBuilder() {
    return AgentRegistryEndpointStubSettings.defaultHttpJsonTransportProviderBuilder();
  }

  public static TransportChannelProvider defaultTransportChannelProvider() {
    return AgentRegistryEndpointStubSettings.defaultTransportChannelProvider();
  }

  public static ApiClientHeaderProvider.Builder defaultApiClientHeaderProviderBuilder() {
    return AgentRegistryEndpointStubSettings.defaultApiClientHeaderProviderBuilder();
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

  protected AgentRegistryEndpointSettings(Builder settingsBuilder) throws IOException {
    super(settingsBuilder);
  }

  /** Builder for AgentRegistryEndpointSettings. */
  public static class Builder
      extends ClientSettings.Builder<AgentRegistryEndpointSettings, Builder> {

    protected Builder() throws IOException {
      this(((ClientContext) null));
    }

    protected Builder(@Nullable ClientContext clientContext) {
      super(AgentRegistryEndpointStubSettings.newBuilder(clientContext));
    }

    protected Builder(AgentRegistryEndpointSettings settings) {
      super(settings.getStubSettings().toBuilder());
    }

    protected Builder(AgentRegistryEndpointStubSettings.Builder stubSettings) {
      super(stubSettings);
    }

    private static Builder createDefault() {
      return new Builder(AgentRegistryEndpointStubSettings.newBuilder());
    }

    private static Builder createHttpJsonDefault() {
      return new Builder(AgentRegistryEndpointStubSettings.newHttpJsonBuilder());
    }

    public AgentRegistryEndpointStubSettings.Builder getStubSettingsBuilder() {
      return ((AgentRegistryEndpointStubSettings.Builder) getStubSettings());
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

    /** Returns the builder for the settings used for calls to getAiApplicationMcpServer. */
    public UnaryCallSettings.Builder<GetAiApplicationMcpServerRequest, McpServer>
        getAiApplicationMcpServerSettings() {
      return getStubSettingsBuilder().getAiApplicationMcpServerSettings();
    }

    /** Returns the builder for the settings used for calls to getAiApplicationEndpoint. */
    public UnaryCallSettings.Builder<GetAiApplicationEndpointRequest, Endpoint>
        getAiApplicationEndpointSettings() {
      return getStubSettingsBuilder().getAiApplicationEndpointSettings();
    }

    /** Returns the builder for the settings used for calls to listAiApplicationAgents. */
    public PagedCallSettings.Builder<
            ListAiApplicationAgentsRequest,
            ListAiApplicationAgentsResponse,
            ListAiApplicationAgentsPagedResponse>
        listAiApplicationAgentsSettings() {
      return getStubSettingsBuilder().listAiApplicationAgentsSettings();
    }

    /** Returns the builder for the settings used for calls to listAiApplicationMcpServers. */
    public PagedCallSettings.Builder<
            ListAiApplicationMcpServersRequest,
            ListAiApplicationMcpServersResponse,
            ListAiApplicationMcpServersPagedResponse>
        listAiApplicationMcpServersSettings() {
      return getStubSettingsBuilder().listAiApplicationMcpServersSettings();
    }

    /** Returns the builder for the settings used for calls to listAiApplicationEndpoints. */
    public PagedCallSettings.Builder<
            ListAiApplicationEndpointsRequest,
            ListAiApplicationEndpointsResponse,
            ListAiApplicationEndpointsPagedResponse>
        listAiApplicationEndpointsSettings() {
      return getStubSettingsBuilder().listAiApplicationEndpointsSettings();
    }

    @Override
    public AgentRegistryEndpointSettings build() throws IOException {
      return new AgentRegistryEndpointSettings(this);
    }
  }
}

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

package com.google.cloud.agentregistryendpoint.v1.stub;

import static com.google.cloud.agentregistryendpoint.v1.AgentRegistryEndpointClient.ListAiApplicationAgentsPagedResponse;
import static com.google.cloud.agentregistryendpoint.v1.AgentRegistryEndpointClient.ListAiApplicationEndpointsPagedResponse;
import static com.google.cloud.agentregistryendpoint.v1.AgentRegistryEndpointClient.ListAiApplicationMcpServersPagedResponse;

import com.google.api.core.ApiFunction;
import com.google.api.core.ApiFuture;
import com.google.api.core.BetaApi;
import com.google.api.core.ObsoleteApi;
import com.google.api.gax.core.GaxProperties;
import com.google.api.gax.core.GoogleCredentialsProvider;
import com.google.api.gax.core.InstantiatingExecutorProvider;
import com.google.api.gax.grpc.GaxGrpcProperties;
import com.google.api.gax.grpc.GrpcTransportChannel;
import com.google.api.gax.grpc.InstantiatingGrpcChannelProvider;
import com.google.api.gax.httpjson.GaxHttpJsonProperties;
import com.google.api.gax.httpjson.HttpJsonTransportChannel;
import com.google.api.gax.httpjson.InstantiatingHttpJsonChannelProvider;
import com.google.api.gax.retrying.RetrySettings;
import com.google.api.gax.rpc.ApiCallContext;
import com.google.api.gax.rpc.ApiClientHeaderProvider;
import com.google.api.gax.rpc.ClientContext;
import com.google.api.gax.rpc.LibraryMetadata;
import com.google.api.gax.rpc.PageContext;
import com.google.api.gax.rpc.PagedCallSettings;
import com.google.api.gax.rpc.PagedListDescriptor;
import com.google.api.gax.rpc.PagedListResponseFactory;
import com.google.api.gax.rpc.StatusCode;
import com.google.api.gax.rpc.StubSettings;
import com.google.api.gax.rpc.TransportChannelProvider;
import com.google.api.gax.rpc.UnaryCallSettings;
import com.google.api.gax.rpc.UnaryCallable;
import com.google.cloud.agentregistry.v1.Agent;
import com.google.cloud.agentregistry.v1.Endpoint;
import com.google.cloud.agentregistry.v1.McpServer;
import com.google.cloud.agentregistryendpoint.v1.GetAiApplicationEndpointRequest;
import com.google.cloud.agentregistryendpoint.v1.GetAiApplicationMcpServerRequest;
import com.google.cloud.agentregistryendpoint.v1.ListAiApplicationAgentsRequest;
import com.google.cloud.agentregistryendpoint.v1.ListAiApplicationAgentsResponse;
import com.google.cloud.agentregistryendpoint.v1.ListAiApplicationEndpointsRequest;
import com.google.cloud.agentregistryendpoint.v1.ListAiApplicationEndpointsResponse;
import com.google.cloud.agentregistryendpoint.v1.ListAiApplicationMcpServersRequest;
import com.google.cloud.agentregistryendpoint.v1.ListAiApplicationMcpServersResponse;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Lists;
import java.io.IOException;
import java.time.Duration;
import java.util.List;
import javax.annotation.Generated;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

// AUTO-GENERATED DOCUMENTATION AND CLASS.
/**
 * Settings class to configure an instance of {@link AgentRegistryEndpointStub}.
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
 * AgentRegistryEndpointStubSettings.Builder agentRegistryEndpointSettingsBuilder =
 *     AgentRegistryEndpointStubSettings.newBuilder();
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
 * AgentRegistryEndpointStubSettings agentRegistryEndpointSettings =
 *     agentRegistryEndpointSettingsBuilder.build();
 * }</pre>
 *
 * <p>Please refer to the <a href="https://docs.cloud.google.com/java/docs/client-retries">Client
 * Side Retry Guide</a> for additional support in setting retries.
 */
@NullMarked
@Generated("by gapic-generator-java")
@SuppressWarnings("CanonicalDuration")
public class AgentRegistryEndpointStubSettings
    extends StubSettings<AgentRegistryEndpointStubSettings> {
  /** The default scopes of the service. */
  private static final ImmutableList<String> DEFAULT_SERVICE_SCOPES =
      ImmutableList.<String>builder()
          .add("https://www.googleapis.com/auth/agentregistry.read-only")
          .add("https://www.googleapis.com/auth/agentregistry.read-write")
          .add("https://www.googleapis.com/auth/cloud-platform")
          .add("https://www.googleapis.com/auth/cloud-platform.read-only")
          .build();

  private final UnaryCallSettings<GetAiApplicationMcpServerRequest, McpServer>
      getAiApplicationMcpServerSettings;
  private final UnaryCallSettings<GetAiApplicationEndpointRequest, Endpoint>
      getAiApplicationEndpointSettings;
  private final PagedCallSettings<
          ListAiApplicationAgentsRequest,
          ListAiApplicationAgentsResponse,
          ListAiApplicationAgentsPagedResponse>
      listAiApplicationAgentsSettings;
  private final PagedCallSettings<
          ListAiApplicationMcpServersRequest,
          ListAiApplicationMcpServersResponse,
          ListAiApplicationMcpServersPagedResponse>
      listAiApplicationMcpServersSettings;
  private final PagedCallSettings<
          ListAiApplicationEndpointsRequest,
          ListAiApplicationEndpointsResponse,
          ListAiApplicationEndpointsPagedResponse>
      listAiApplicationEndpointsSettings;

  private static final PagedListDescriptor<
          ListAiApplicationAgentsRequest, ListAiApplicationAgentsResponse, Agent>
      LIST_AI_APPLICATION_AGENTS_PAGE_STR_DESC =
          new PagedListDescriptor<
              ListAiApplicationAgentsRequest, ListAiApplicationAgentsResponse, Agent>() {
            @Override
            public String emptyToken() {
              return "";
            }

            @Override
            public ListAiApplicationAgentsRequest injectToken(
                ListAiApplicationAgentsRequest payload, String token) {
              return ListAiApplicationAgentsRequest.newBuilder(payload).setPageToken(token).build();
            }

            @Override
            public ListAiApplicationAgentsRequest injectPageSize(
                ListAiApplicationAgentsRequest payload, int pageSize) {
              return ListAiApplicationAgentsRequest.newBuilder(payload)
                  .setPageSize(pageSize)
                  .build();
            }

            @Override
            public Integer extractPageSize(ListAiApplicationAgentsRequest payload) {
              return payload.getPageSize();
            }

            @Override
            public String extractNextToken(ListAiApplicationAgentsResponse payload) {
              return payload.getNextPageToken();
            }

            @Override
            public Iterable<Agent> extractResources(ListAiApplicationAgentsResponse payload) {
              return payload.getAgentsList();
            }
          };

  private static final PagedListDescriptor<
          ListAiApplicationMcpServersRequest, ListAiApplicationMcpServersResponse, McpServer>
      LIST_AI_APPLICATION_MCP_SERVERS_PAGE_STR_DESC =
          new PagedListDescriptor<
              ListAiApplicationMcpServersRequest,
              ListAiApplicationMcpServersResponse,
              McpServer>() {
            @Override
            public String emptyToken() {
              return "";
            }

            @Override
            public ListAiApplicationMcpServersRequest injectToken(
                ListAiApplicationMcpServersRequest payload, String token) {
              return ListAiApplicationMcpServersRequest.newBuilder(payload)
                  .setPageToken(token)
                  .build();
            }

            @Override
            public ListAiApplicationMcpServersRequest injectPageSize(
                ListAiApplicationMcpServersRequest payload, int pageSize) {
              return ListAiApplicationMcpServersRequest.newBuilder(payload)
                  .setPageSize(pageSize)
                  .build();
            }

            @Override
            public Integer extractPageSize(ListAiApplicationMcpServersRequest payload) {
              return payload.getPageSize();
            }

            @Override
            public String extractNextToken(ListAiApplicationMcpServersResponse payload) {
              return payload.getNextPageToken();
            }

            @Override
            public Iterable<McpServer> extractResources(
                ListAiApplicationMcpServersResponse payload) {
              return payload.getMcpServersList();
            }
          };

  private static final PagedListDescriptor<
          ListAiApplicationEndpointsRequest, ListAiApplicationEndpointsResponse, Endpoint>
      LIST_AI_APPLICATION_ENDPOINTS_PAGE_STR_DESC =
          new PagedListDescriptor<
              ListAiApplicationEndpointsRequest, ListAiApplicationEndpointsResponse, Endpoint>() {
            @Override
            public String emptyToken() {
              return "";
            }

            @Override
            public ListAiApplicationEndpointsRequest injectToken(
                ListAiApplicationEndpointsRequest payload, String token) {
              return ListAiApplicationEndpointsRequest.newBuilder(payload)
                  .setPageToken(token)
                  .build();
            }

            @Override
            public ListAiApplicationEndpointsRequest injectPageSize(
                ListAiApplicationEndpointsRequest payload, int pageSize) {
              return ListAiApplicationEndpointsRequest.newBuilder(payload)
                  .setPageSize(pageSize)
                  .build();
            }

            @Override
            public Integer extractPageSize(ListAiApplicationEndpointsRequest payload) {
              return payload.getPageSize();
            }

            @Override
            public String extractNextToken(ListAiApplicationEndpointsResponse payload) {
              return payload.getNextPageToken();
            }

            @Override
            public Iterable<Endpoint> extractResources(ListAiApplicationEndpointsResponse payload) {
              return payload.getEndpointsList();
            }
          };

  private static final PagedListResponseFactory<
          ListAiApplicationAgentsRequest,
          ListAiApplicationAgentsResponse,
          ListAiApplicationAgentsPagedResponse>
      LIST_AI_APPLICATION_AGENTS_PAGE_STR_FACT =
          new PagedListResponseFactory<
              ListAiApplicationAgentsRequest,
              ListAiApplicationAgentsResponse,
              ListAiApplicationAgentsPagedResponse>() {
            @Override
            public ApiFuture<ListAiApplicationAgentsPagedResponse> getFuturePagedResponse(
                UnaryCallable<ListAiApplicationAgentsRequest, ListAiApplicationAgentsResponse>
                    callable,
                ListAiApplicationAgentsRequest request,
                ApiCallContext context,
                ApiFuture<ListAiApplicationAgentsResponse> futureResponse) {
              PageContext<ListAiApplicationAgentsRequest, ListAiApplicationAgentsResponse, Agent>
                  pageContext =
                      PageContext.create(
                          callable, LIST_AI_APPLICATION_AGENTS_PAGE_STR_DESC, request, context);
              return ListAiApplicationAgentsPagedResponse.createAsync(pageContext, futureResponse);
            }
          };

  private static final PagedListResponseFactory<
          ListAiApplicationMcpServersRequest,
          ListAiApplicationMcpServersResponse,
          ListAiApplicationMcpServersPagedResponse>
      LIST_AI_APPLICATION_MCP_SERVERS_PAGE_STR_FACT =
          new PagedListResponseFactory<
              ListAiApplicationMcpServersRequest,
              ListAiApplicationMcpServersResponse,
              ListAiApplicationMcpServersPagedResponse>() {
            @Override
            public ApiFuture<ListAiApplicationMcpServersPagedResponse> getFuturePagedResponse(
                UnaryCallable<
                        ListAiApplicationMcpServersRequest, ListAiApplicationMcpServersResponse>
                    callable,
                ListAiApplicationMcpServersRequest request,
                ApiCallContext context,
                ApiFuture<ListAiApplicationMcpServersResponse> futureResponse) {
              PageContext<
                      ListAiApplicationMcpServersRequest,
                      ListAiApplicationMcpServersResponse,
                      McpServer>
                  pageContext =
                      PageContext.create(
                          callable,
                          LIST_AI_APPLICATION_MCP_SERVERS_PAGE_STR_DESC,
                          request,
                          context);
              return ListAiApplicationMcpServersPagedResponse.createAsync(
                  pageContext, futureResponse);
            }
          };

  private static final PagedListResponseFactory<
          ListAiApplicationEndpointsRequest,
          ListAiApplicationEndpointsResponse,
          ListAiApplicationEndpointsPagedResponse>
      LIST_AI_APPLICATION_ENDPOINTS_PAGE_STR_FACT =
          new PagedListResponseFactory<
              ListAiApplicationEndpointsRequest,
              ListAiApplicationEndpointsResponse,
              ListAiApplicationEndpointsPagedResponse>() {
            @Override
            public ApiFuture<ListAiApplicationEndpointsPagedResponse> getFuturePagedResponse(
                UnaryCallable<ListAiApplicationEndpointsRequest, ListAiApplicationEndpointsResponse>
                    callable,
                ListAiApplicationEndpointsRequest request,
                ApiCallContext context,
                ApiFuture<ListAiApplicationEndpointsResponse> futureResponse) {
              PageContext<
                      ListAiApplicationEndpointsRequest,
                      ListAiApplicationEndpointsResponse,
                      Endpoint>
                  pageContext =
                      PageContext.create(
                          callable, LIST_AI_APPLICATION_ENDPOINTS_PAGE_STR_DESC, request, context);
              return ListAiApplicationEndpointsPagedResponse.createAsync(
                  pageContext, futureResponse);
            }
          };

  /** Returns the object with the settings used for calls to getAiApplicationMcpServer. */
  public UnaryCallSettings<GetAiApplicationMcpServerRequest, McpServer>
      getAiApplicationMcpServerSettings() {
    return getAiApplicationMcpServerSettings;
  }

  /** Returns the object with the settings used for calls to getAiApplicationEndpoint. */
  public UnaryCallSettings<GetAiApplicationEndpointRequest, Endpoint>
      getAiApplicationEndpointSettings() {
    return getAiApplicationEndpointSettings;
  }

  /** Returns the object with the settings used for calls to listAiApplicationAgents. */
  public PagedCallSettings<
          ListAiApplicationAgentsRequest,
          ListAiApplicationAgentsResponse,
          ListAiApplicationAgentsPagedResponse>
      listAiApplicationAgentsSettings() {
    return listAiApplicationAgentsSettings;
  }

  /** Returns the object with the settings used for calls to listAiApplicationMcpServers. */
  public PagedCallSettings<
          ListAiApplicationMcpServersRequest,
          ListAiApplicationMcpServersResponse,
          ListAiApplicationMcpServersPagedResponse>
      listAiApplicationMcpServersSettings() {
    return listAiApplicationMcpServersSettings;
  }

  /** Returns the object with the settings used for calls to listAiApplicationEndpoints. */
  public PagedCallSettings<
          ListAiApplicationEndpointsRequest,
          ListAiApplicationEndpointsResponse,
          ListAiApplicationEndpointsPagedResponse>
      listAiApplicationEndpointsSettings() {
    return listAiApplicationEndpointsSettings;
  }

  public AgentRegistryEndpointStub createStub() throws IOException {
    if (getTransportChannelProvider()
        .getTransportName()
        .equals(GrpcTransportChannel.getGrpcTransportName())) {
      return GrpcAgentRegistryEndpointStub.create(this);
    }
    if (getTransportChannelProvider()
        .getTransportName()
        .equals(HttpJsonTransportChannel.getHttpJsonTransportName())) {
      return HttpJsonAgentRegistryEndpointStub.create(this);
    }
    throw new UnsupportedOperationException(
        String.format(
            "Transport not supported: %s", getTransportChannelProvider().getTransportName()));
  }

  /** Returns the default service name. */
  @Override
  public String getServiceName() {
    return "agentregistryendpoint";
  }

  /** Returns a builder for the default ExecutorProvider for this service. */
  public static InstantiatingExecutorProvider.Builder defaultExecutorProviderBuilder() {
    return InstantiatingExecutorProvider.newBuilder();
  }

  /** Returns the default service endpoint. */
  @ObsoleteApi("Use getEndpoint() instead")
  public static String getDefaultEndpoint() {
    return "agentregistryendpoint.googleapis.com:443";
  }

  /** Returns the default mTLS service endpoint. */
  public static String getDefaultMtlsEndpoint() {
    return "agentregistryendpoint.mtls.googleapis.com:443";
  }

  /** Returns the default service scopes. */
  public static List<String> getDefaultServiceScopes() {
    return DEFAULT_SERVICE_SCOPES;
  }

  /** Returns a builder for the default credentials for this service. */
  public static GoogleCredentialsProvider.Builder defaultCredentialsProviderBuilder() {
    return GoogleCredentialsProvider.newBuilder()
        .setScopesToApply(DEFAULT_SERVICE_SCOPES)
        .setUseJwtAccessWithScope(true);
  }

  /** Returns a builder for the default gRPC ChannelProvider for this service. */
  public static InstantiatingGrpcChannelProvider.Builder defaultGrpcTransportProviderBuilder() {
    return InstantiatingGrpcChannelProvider.newBuilder()
        .setMaxInboundMessageSize(Integer.MAX_VALUE);
  }

  /** Returns a builder for the default REST ChannelProvider for this service. */
  @BetaApi
  public static InstantiatingHttpJsonChannelProvider.Builder
      defaultHttpJsonTransportProviderBuilder() {
    return InstantiatingHttpJsonChannelProvider.newBuilder();
  }

  public static TransportChannelProvider defaultTransportChannelProvider() {
    return defaultGrpcTransportProviderBuilder().build();
  }

  public static ApiClientHeaderProvider.Builder defaultGrpcApiClientHeaderProviderBuilder() {
    return ApiClientHeaderProvider.newBuilder()
        .setGeneratedLibToken(
            "gapic", GaxProperties.getLibraryVersion(AgentRegistryEndpointStubSettings.class))
        .setTransportToken(
            GaxGrpcProperties.getGrpcTokenName(), GaxGrpcProperties.getGrpcVersion());
  }

  public static ApiClientHeaderProvider.Builder defaultHttpJsonApiClientHeaderProviderBuilder() {
    return ApiClientHeaderProvider.newBuilder()
        .setGeneratedLibToken(
            "gapic", GaxProperties.getLibraryVersion(AgentRegistryEndpointStubSettings.class))
        .setTransportToken(
            GaxHttpJsonProperties.getHttpJsonTokenName(),
            GaxHttpJsonProperties.getHttpJsonVersion());
  }

  public static ApiClientHeaderProvider.Builder defaultApiClientHeaderProviderBuilder() {
    return AgentRegistryEndpointStubSettings.defaultGrpcApiClientHeaderProviderBuilder();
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

  protected AgentRegistryEndpointStubSettings(Builder settingsBuilder) throws IOException {
    super(settingsBuilder);

    getAiApplicationMcpServerSettings = settingsBuilder.getAiApplicationMcpServerSettings().build();
    getAiApplicationEndpointSettings = settingsBuilder.getAiApplicationEndpointSettings().build();
    listAiApplicationAgentsSettings = settingsBuilder.listAiApplicationAgentsSettings().build();
    listAiApplicationMcpServersSettings =
        settingsBuilder.listAiApplicationMcpServersSettings().build();
    listAiApplicationEndpointsSettings =
        settingsBuilder.listAiApplicationEndpointsSettings().build();
  }

  @Override
  protected LibraryMetadata getLibraryMetadata() {
    return LibraryMetadata.newBuilder()
        .setArtifactName("com.google.cloud:google-cloud-agentregistryendpoint")
        .setRepository("googleapis/google-cloud-java")
        .setVersion(Version.VERSION)
        .build();
  }

  /** Builder for AgentRegistryEndpointStubSettings. */
  public static class Builder
      extends StubSettings.Builder<AgentRegistryEndpointStubSettings, Builder> {
    private final ImmutableList<UnaryCallSettings.Builder<?, ?>> unaryMethodSettingsBuilders;
    private final UnaryCallSettings.Builder<GetAiApplicationMcpServerRequest, McpServer>
        getAiApplicationMcpServerSettings;
    private final UnaryCallSettings.Builder<GetAiApplicationEndpointRequest, Endpoint>
        getAiApplicationEndpointSettings;
    private final PagedCallSettings.Builder<
            ListAiApplicationAgentsRequest,
            ListAiApplicationAgentsResponse,
            ListAiApplicationAgentsPagedResponse>
        listAiApplicationAgentsSettings;
    private final PagedCallSettings.Builder<
            ListAiApplicationMcpServersRequest,
            ListAiApplicationMcpServersResponse,
            ListAiApplicationMcpServersPagedResponse>
        listAiApplicationMcpServersSettings;
    private final PagedCallSettings.Builder<
            ListAiApplicationEndpointsRequest,
            ListAiApplicationEndpointsResponse,
            ListAiApplicationEndpointsPagedResponse>
        listAiApplicationEndpointsSettings;
    private static final ImmutableMap<String, ImmutableSet<StatusCode.Code>>
        RETRYABLE_CODE_DEFINITIONS;

    static {
      ImmutableMap.Builder<String, ImmutableSet<StatusCode.Code>> definitions =
          ImmutableMap.builder();
      definitions.put(
          "retry_policy_0_codes",
          ImmutableSet.copyOf(Lists.<StatusCode.Code>newArrayList(StatusCode.Code.UNAVAILABLE)));
      RETRYABLE_CODE_DEFINITIONS = definitions.build();
    }

    private static final ImmutableMap<String, RetrySettings> RETRY_PARAM_DEFINITIONS;

    static {
      ImmutableMap.Builder<String, RetrySettings> definitions = ImmutableMap.builder();
      RetrySettings settings = null;
      settings =
          RetrySettings.newBuilder()
              .setInitialRetryDelayDuration(Duration.ofMillis(1000L))
              .setRetryDelayMultiplier(1.3)
              .setMaxRetryDelayDuration(Duration.ofMillis(10000L))
              .setInitialRpcTimeoutDuration(Duration.ofMillis(60000L))
              .setRpcTimeoutMultiplier(1.0)
              .setMaxRpcTimeoutDuration(Duration.ofMillis(60000L))
              .setTotalTimeoutDuration(Duration.ofMillis(60000L))
              .build();
      definitions.put("retry_policy_0_params", settings);
      RETRY_PARAM_DEFINITIONS = definitions.build();
    }

    protected Builder() {
      this(((ClientContext) null));
    }

    protected Builder(@Nullable ClientContext clientContext) {
      super(clientContext);

      getAiApplicationMcpServerSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      getAiApplicationEndpointSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      listAiApplicationAgentsSettings =
          PagedCallSettings.newBuilder(LIST_AI_APPLICATION_AGENTS_PAGE_STR_FACT);
      listAiApplicationMcpServersSettings =
          PagedCallSettings.newBuilder(LIST_AI_APPLICATION_MCP_SERVERS_PAGE_STR_FACT);
      listAiApplicationEndpointsSettings =
          PagedCallSettings.newBuilder(LIST_AI_APPLICATION_ENDPOINTS_PAGE_STR_FACT);

      unaryMethodSettingsBuilders =
          ImmutableList.<UnaryCallSettings.Builder<?, ?>>of(
              getAiApplicationMcpServerSettings,
              getAiApplicationEndpointSettings,
              listAiApplicationAgentsSettings,
              listAiApplicationMcpServersSettings,
              listAiApplicationEndpointsSettings);
      initDefaults(this);
    }

    protected Builder(AgentRegistryEndpointStubSettings settings) {
      super(settings);

      getAiApplicationMcpServerSettings = settings.getAiApplicationMcpServerSettings.toBuilder();
      getAiApplicationEndpointSettings = settings.getAiApplicationEndpointSettings.toBuilder();
      listAiApplicationAgentsSettings = settings.listAiApplicationAgentsSettings.toBuilder();
      listAiApplicationMcpServersSettings =
          settings.listAiApplicationMcpServersSettings.toBuilder();
      listAiApplicationEndpointsSettings = settings.listAiApplicationEndpointsSettings.toBuilder();

      unaryMethodSettingsBuilders =
          ImmutableList.<UnaryCallSettings.Builder<?, ?>>of(
              getAiApplicationMcpServerSettings,
              getAiApplicationEndpointSettings,
              listAiApplicationAgentsSettings,
              listAiApplicationMcpServersSettings,
              listAiApplicationEndpointsSettings);
    }

    private static Builder createDefault() {
      Builder builder = new Builder(((ClientContext) null));

      builder.setTransportChannelProvider(defaultTransportChannelProvider());
      builder.setCredentialsProvider(defaultCredentialsProviderBuilder().build());
      builder.setInternalHeaderProvider(defaultApiClientHeaderProviderBuilder().build());
      builder.setMtlsEndpoint(getDefaultMtlsEndpoint());
      builder.setSwitchToMtlsEndpointAllowed(true);

      return initDefaults(builder);
    }

    private static Builder createHttpJsonDefault() {
      Builder builder = new Builder(((ClientContext) null));

      builder.setTransportChannelProvider(defaultHttpJsonTransportProviderBuilder().build());
      builder.setCredentialsProvider(defaultCredentialsProviderBuilder().build());
      builder.setInternalHeaderProvider(defaultHttpJsonApiClientHeaderProviderBuilder().build());
      builder.setMtlsEndpoint(getDefaultMtlsEndpoint());
      builder.setSwitchToMtlsEndpointAllowed(true);

      return initDefaults(builder);
    }

    private static Builder initDefaults(Builder builder) {
      builder
          .getAiApplicationMcpServerSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_0_params"));

      builder
          .getAiApplicationEndpointSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_0_params"));

      builder
          .listAiApplicationAgentsSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_0_params"));

      builder
          .listAiApplicationMcpServersSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_0_params"));

      builder
          .listAiApplicationEndpointsSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_0_params"));

      return builder;
    }

    /**
     * Applies the given settings updater function to all of the unary API methods in this service.
     *
     * <p>Note: This method does not support applying settings to streaming methods.
     */
    public Builder applyToAllUnaryMethods(
        ApiFunction<UnaryCallSettings.Builder<?, ?>, Void> settingsUpdater) {
      super.applyToAllUnaryMethods(unaryMethodSettingsBuilders, settingsUpdater);
      return this;
    }

    public ImmutableList<UnaryCallSettings.Builder<?, ?>> unaryMethodSettingsBuilders() {
      return unaryMethodSettingsBuilders;
    }

    /** Returns the builder for the settings used for calls to getAiApplicationMcpServer. */
    public UnaryCallSettings.Builder<GetAiApplicationMcpServerRequest, McpServer>
        getAiApplicationMcpServerSettings() {
      return getAiApplicationMcpServerSettings;
    }

    /** Returns the builder for the settings used for calls to getAiApplicationEndpoint. */
    public UnaryCallSettings.Builder<GetAiApplicationEndpointRequest, Endpoint>
        getAiApplicationEndpointSettings() {
      return getAiApplicationEndpointSettings;
    }

    /** Returns the builder for the settings used for calls to listAiApplicationAgents. */
    public PagedCallSettings.Builder<
            ListAiApplicationAgentsRequest,
            ListAiApplicationAgentsResponse,
            ListAiApplicationAgentsPagedResponse>
        listAiApplicationAgentsSettings() {
      return listAiApplicationAgentsSettings;
    }

    /** Returns the builder for the settings used for calls to listAiApplicationMcpServers. */
    public PagedCallSettings.Builder<
            ListAiApplicationMcpServersRequest,
            ListAiApplicationMcpServersResponse,
            ListAiApplicationMcpServersPagedResponse>
        listAiApplicationMcpServersSettings() {
      return listAiApplicationMcpServersSettings;
    }

    /** Returns the builder for the settings used for calls to listAiApplicationEndpoints. */
    public PagedCallSettings.Builder<
            ListAiApplicationEndpointsRequest,
            ListAiApplicationEndpointsResponse,
            ListAiApplicationEndpointsPagedResponse>
        listAiApplicationEndpointsSettings() {
      return listAiApplicationEndpointsSettings;
    }

    @Override
    public AgentRegistryEndpointStubSettings build() throws IOException {
      return new AgentRegistryEndpointStubSettings(this);
    }
  }
}

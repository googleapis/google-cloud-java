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

package com.google.cloud.ces.v1beta.stub;

import static com.google.cloud.ces.v1beta.AssistantServiceClient.ListAssistantSessionsPagedResponse;
import static com.google.cloud.ces.v1beta.AssistantServiceClient.ListLocationsPagedResponse;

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
import com.google.cloud.ces.v1beta.AssistantSession;
import com.google.cloud.ces.v1beta.ChatAiAssistantRequest;
import com.google.cloud.ces.v1beta.ChatAiAssistantResponse;
import com.google.cloud.ces.v1beta.CreateAssistantSessionRequest;
import com.google.cloud.ces.v1beta.DeleteAssistantSessionRequest;
import com.google.cloud.ces.v1beta.GetAssistantSessionRequest;
import com.google.cloud.ces.v1beta.ListAssistantSessionsRequest;
import com.google.cloud.ces.v1beta.ListAssistantSessionsResponse;
import com.google.cloud.ces.v1beta.RunAssistantRequest;
import com.google.cloud.ces.v1beta.RunAssistantResponse;
import com.google.cloud.location.GetLocationRequest;
import com.google.cloud.location.ListLocationsRequest;
import com.google.cloud.location.ListLocationsResponse;
import com.google.cloud.location.Location;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Lists;
import com.google.protobuf.Empty;
import java.io.IOException;
import java.time.Duration;
import java.util.List;
import javax.annotation.Generated;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

// AUTO-GENERATED DOCUMENTATION AND CLASS.
/**
 * Settings class to configure an instance of {@link AssistantServiceStub}.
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
 * of getAssistantSession:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * AssistantServiceStubSettings.Builder assistantServiceSettingsBuilder =
 *     AssistantServiceStubSettings.newBuilder();
 * assistantServiceSettingsBuilder
 *     .getAssistantSessionSettings()
 *     .setRetrySettings(
 *         assistantServiceSettingsBuilder
 *             .getAssistantSessionSettings()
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
 * AssistantServiceStubSettings assistantServiceSettings = assistantServiceSettingsBuilder.build();
 * }</pre>
 *
 * <p>Please refer to the <a href="https://docs.cloud.google.com/java/docs/client-retries">Client
 * Side Retry Guide</a> for additional support in setting retries.
 */
@NullMarked
@BetaApi
@Generated("by gapic-generator-java")
@SuppressWarnings("CanonicalDuration")
public class AssistantServiceStubSettings extends StubSettings<AssistantServiceStubSettings> {
  /** The default scopes of the service. */
  private static final ImmutableList<String> DEFAULT_SERVICE_SCOPES =
      ImmutableList.<String>builder()
          .add("https://www.googleapis.com/auth/ces")
          .add("https://www.googleapis.com/auth/cloud-platform")
          .build();

  private final PagedCallSettings<
          ListAssistantSessionsRequest,
          ListAssistantSessionsResponse,
          ListAssistantSessionsPagedResponse>
      listAssistantSessionsSettings;
  private final UnaryCallSettings<GetAssistantSessionRequest, AssistantSession>
      getAssistantSessionSettings;
  private final UnaryCallSettings<CreateAssistantSessionRequest, AssistantSession>
      createAssistantSessionSettings;
  private final UnaryCallSettings<DeleteAssistantSessionRequest, Empty>
      deleteAssistantSessionSettings;
  private final UnaryCallSettings<RunAssistantRequest, RunAssistantResponse> runAssistantSettings;
  private final UnaryCallSettings<ChatAiAssistantRequest, ChatAiAssistantResponse>
      chatAiAssistantSettings;
  private final PagedCallSettings<
          ListLocationsRequest, ListLocationsResponse, ListLocationsPagedResponse>
      listLocationsSettings;
  private final UnaryCallSettings<GetLocationRequest, Location> getLocationSettings;

  private static final PagedListDescriptor<
          ListAssistantSessionsRequest, ListAssistantSessionsResponse, AssistantSession>
      LIST_ASSISTANT_SESSIONS_PAGE_STR_DESC =
          new PagedListDescriptor<
              ListAssistantSessionsRequest, ListAssistantSessionsResponse, AssistantSession>() {
            @Override
            public String emptyToken() {
              return "";
            }

            @Override
            public ListAssistantSessionsRequest injectToken(
                ListAssistantSessionsRequest payload, String token) {
              return ListAssistantSessionsRequest.newBuilder(payload).setPageToken(token).build();
            }

            @Override
            public ListAssistantSessionsRequest injectPageSize(
                ListAssistantSessionsRequest payload, int pageSize) {
              return ListAssistantSessionsRequest.newBuilder(payload).setPageSize(pageSize).build();
            }

            @Override
            public Integer extractPageSize(ListAssistantSessionsRequest payload) {
              return payload.getPageSize();
            }

            @Override
            public String extractNextToken(ListAssistantSessionsResponse payload) {
              return payload.getNextPageToken();
            }

            @Override
            public Iterable<AssistantSession> extractResources(
                ListAssistantSessionsResponse payload) {
              return payload.getAssistantSessionsList();
            }
          };

  private static final PagedListDescriptor<ListLocationsRequest, ListLocationsResponse, Location>
      LIST_LOCATIONS_PAGE_STR_DESC =
          new PagedListDescriptor<ListLocationsRequest, ListLocationsResponse, Location>() {
            @Override
            public String emptyToken() {
              return "";
            }

            @Override
            public ListLocationsRequest injectToken(ListLocationsRequest payload, String token) {
              return ListLocationsRequest.newBuilder(payload).setPageToken(token).build();
            }

            @Override
            public ListLocationsRequest injectPageSize(ListLocationsRequest payload, int pageSize) {
              return ListLocationsRequest.newBuilder(payload).setPageSize(pageSize).build();
            }

            @Override
            public Integer extractPageSize(ListLocationsRequest payload) {
              return payload.getPageSize();
            }

            @Override
            public String extractNextToken(ListLocationsResponse payload) {
              return payload.getNextPageToken();
            }

            @Override
            public Iterable<Location> extractResources(ListLocationsResponse payload) {
              return payload.getLocationsList();
            }
          };

  private static final PagedListResponseFactory<
          ListAssistantSessionsRequest,
          ListAssistantSessionsResponse,
          ListAssistantSessionsPagedResponse>
      LIST_ASSISTANT_SESSIONS_PAGE_STR_FACT =
          new PagedListResponseFactory<
              ListAssistantSessionsRequest,
              ListAssistantSessionsResponse,
              ListAssistantSessionsPagedResponse>() {
            @Override
            public ApiFuture<ListAssistantSessionsPagedResponse> getFuturePagedResponse(
                UnaryCallable<ListAssistantSessionsRequest, ListAssistantSessionsResponse> callable,
                ListAssistantSessionsRequest request,
                ApiCallContext context,
                ApiFuture<ListAssistantSessionsResponse> futureResponse) {
              PageContext<
                      ListAssistantSessionsRequest, ListAssistantSessionsResponse, AssistantSession>
                  pageContext =
                      PageContext.create(
                          callable, LIST_ASSISTANT_SESSIONS_PAGE_STR_DESC, request, context);
              return ListAssistantSessionsPagedResponse.createAsync(pageContext, futureResponse);
            }
          };

  private static final PagedListResponseFactory<
          ListLocationsRequest, ListLocationsResponse, ListLocationsPagedResponse>
      LIST_LOCATIONS_PAGE_STR_FACT =
          new PagedListResponseFactory<
              ListLocationsRequest, ListLocationsResponse, ListLocationsPagedResponse>() {
            @Override
            public ApiFuture<ListLocationsPagedResponse> getFuturePagedResponse(
                UnaryCallable<ListLocationsRequest, ListLocationsResponse> callable,
                ListLocationsRequest request,
                ApiCallContext context,
                ApiFuture<ListLocationsResponse> futureResponse) {
              PageContext<ListLocationsRequest, ListLocationsResponse, Location> pageContext =
                  PageContext.create(callable, LIST_LOCATIONS_PAGE_STR_DESC, request, context);
              return ListLocationsPagedResponse.createAsync(pageContext, futureResponse);
            }
          };

  /** Returns the object with the settings used for calls to listAssistantSessions. */
  public PagedCallSettings<
          ListAssistantSessionsRequest,
          ListAssistantSessionsResponse,
          ListAssistantSessionsPagedResponse>
      listAssistantSessionsSettings() {
    return listAssistantSessionsSettings;
  }

  /** Returns the object with the settings used for calls to getAssistantSession. */
  public UnaryCallSettings<GetAssistantSessionRequest, AssistantSession>
      getAssistantSessionSettings() {
    return getAssistantSessionSettings;
  }

  /** Returns the object with the settings used for calls to createAssistantSession. */
  public UnaryCallSettings<CreateAssistantSessionRequest, AssistantSession>
      createAssistantSessionSettings() {
    return createAssistantSessionSettings;
  }

  /** Returns the object with the settings used for calls to deleteAssistantSession. */
  public UnaryCallSettings<DeleteAssistantSessionRequest, Empty> deleteAssistantSessionSettings() {
    return deleteAssistantSessionSettings;
  }

  /** Returns the object with the settings used for calls to runAssistant. */
  public UnaryCallSettings<RunAssistantRequest, RunAssistantResponse> runAssistantSettings() {
    return runAssistantSettings;
  }

  /** Returns the object with the settings used for calls to chatAiAssistant. */
  public UnaryCallSettings<ChatAiAssistantRequest, ChatAiAssistantResponse>
      chatAiAssistantSettings() {
    return chatAiAssistantSettings;
  }

  /** Returns the object with the settings used for calls to listLocations. */
  public PagedCallSettings<ListLocationsRequest, ListLocationsResponse, ListLocationsPagedResponse>
      listLocationsSettings() {
    return listLocationsSettings;
  }

  /** Returns the object with the settings used for calls to getLocation. */
  public UnaryCallSettings<GetLocationRequest, Location> getLocationSettings() {
    return getLocationSettings;
  }

  public AssistantServiceStub createStub() throws IOException {
    if (getTransportChannelProvider()
        .getTransportName()
        .equals(GrpcTransportChannel.getGrpcTransportName())) {
      return GrpcAssistantServiceStub.create(this);
    }
    if (getTransportChannelProvider()
        .getTransportName()
        .equals(HttpJsonTransportChannel.getHttpJsonTransportName())) {
      return HttpJsonAssistantServiceStub.create(this);
    }
    throw new UnsupportedOperationException(
        String.format(
            "Transport not supported: %s", getTransportChannelProvider().getTransportName()));
  }

  /** Returns the default service name. */
  @Override
  public String getServiceName() {
    return "ces";
  }

  /** Returns a builder for the default ExecutorProvider for this service. */
  public static InstantiatingExecutorProvider.Builder defaultExecutorProviderBuilder() {
    return InstantiatingExecutorProvider.newBuilder();
  }

  /** Returns the default service endpoint. */
  @ObsoleteApi("Use getEndpoint() instead")
  public static String getDefaultEndpoint() {
    return "ces.googleapis.com:443";
  }

  /** Returns the default mTLS service endpoint. */
  public static String getDefaultMtlsEndpoint() {
    return "ces.mtls.googleapis.com:443";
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
            "gapic", GaxProperties.getLibraryVersion(AssistantServiceStubSettings.class))
        .setTransportToken(
            GaxGrpcProperties.getGrpcTokenName(), GaxGrpcProperties.getGrpcVersion());
  }

  public static ApiClientHeaderProvider.Builder defaultHttpJsonApiClientHeaderProviderBuilder() {
    return ApiClientHeaderProvider.newBuilder()
        .setGeneratedLibToken(
            "gapic", GaxProperties.getLibraryVersion(AssistantServiceStubSettings.class))
        .setTransportToken(
            GaxHttpJsonProperties.getHttpJsonTokenName(),
            GaxHttpJsonProperties.getHttpJsonVersion());
  }

  public static ApiClientHeaderProvider.Builder defaultApiClientHeaderProviderBuilder() {
    return AssistantServiceStubSettings.defaultGrpcApiClientHeaderProviderBuilder();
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

  protected AssistantServiceStubSettings(Builder settingsBuilder) throws IOException {
    super(settingsBuilder);

    listAssistantSessionsSettings = settingsBuilder.listAssistantSessionsSettings().build();
    getAssistantSessionSettings = settingsBuilder.getAssistantSessionSettings().build();
    createAssistantSessionSettings = settingsBuilder.createAssistantSessionSettings().build();
    deleteAssistantSessionSettings = settingsBuilder.deleteAssistantSessionSettings().build();
    runAssistantSettings = settingsBuilder.runAssistantSettings().build();
    chatAiAssistantSettings = settingsBuilder.chatAiAssistantSettings().build();
    listLocationsSettings = settingsBuilder.listLocationsSettings().build();
    getLocationSettings = settingsBuilder.getLocationSettings().build();
  }

  @Override
  protected LibraryMetadata getLibraryMetadata() {
    return LibraryMetadata.newBuilder()
        .setArtifactName("com.google.cloud:google-cloud-ces")
        .setRepository("googleapis/google-cloud-java")
        .setVersion(Version.VERSION)
        .build();
  }

  /** Builder for AssistantServiceStubSettings. */
  public static class Builder extends StubSettings.Builder<AssistantServiceStubSettings, Builder> {
    private final ImmutableList<UnaryCallSettings.Builder<?, ?>> unaryMethodSettingsBuilders;
    private final PagedCallSettings.Builder<
            ListAssistantSessionsRequest,
            ListAssistantSessionsResponse,
            ListAssistantSessionsPagedResponse>
        listAssistantSessionsSettings;
    private final UnaryCallSettings.Builder<GetAssistantSessionRequest, AssistantSession>
        getAssistantSessionSettings;
    private final UnaryCallSettings.Builder<CreateAssistantSessionRequest, AssistantSession>
        createAssistantSessionSettings;
    private final UnaryCallSettings.Builder<DeleteAssistantSessionRequest, Empty>
        deleteAssistantSessionSettings;
    private final UnaryCallSettings.Builder<RunAssistantRequest, RunAssistantResponse>
        runAssistantSettings;
    private final UnaryCallSettings.Builder<ChatAiAssistantRequest, ChatAiAssistantResponse>
        chatAiAssistantSettings;
    private final PagedCallSettings.Builder<
            ListLocationsRequest, ListLocationsResponse, ListLocationsPagedResponse>
        listLocationsSettings;
    private final UnaryCallSettings.Builder<GetLocationRequest, Location> getLocationSettings;
    private static final ImmutableMap<String, ImmutableSet<StatusCode.Code>>
        RETRYABLE_CODE_DEFINITIONS;

    static {
      ImmutableMap.Builder<String, ImmutableSet<StatusCode.Code>> definitions =
          ImmutableMap.builder();
      definitions.put(
          "retry_policy_0_codes",
          ImmutableSet.copyOf(
              Lists.<StatusCode.Code>newArrayList(
                  StatusCode.Code.DEADLINE_EXCEEDED, StatusCode.Code.UNAVAILABLE)));
      definitions.put(
          "retry_policy_3_codes",
          ImmutableSet.copyOf(
              Lists.<StatusCode.Code>newArrayList(
                  StatusCode.Code.DEADLINE_EXCEEDED, StatusCode.Code.UNAVAILABLE)));
      RETRYABLE_CODE_DEFINITIONS = definitions.build();
    }

    private static final ImmutableMap<String, RetrySettings> RETRY_PARAM_DEFINITIONS;

    static {
      ImmutableMap.Builder<String, RetrySettings> definitions = ImmutableMap.builder();
      RetrySettings settings = null;
      settings =
          RetrySettings.newBuilder()
              .setInitialRetryDelayDuration(Duration.ofMillis(100L))
              .setRetryDelayMultiplier(1.3)
              .setMaxRetryDelayDuration(Duration.ofMillis(60000L))
              .setInitialRpcTimeoutDuration(Duration.ofMillis(60000L))
              .setRpcTimeoutMultiplier(1.0)
              .setMaxRpcTimeoutDuration(Duration.ofMillis(60000L))
              .setTotalTimeoutDuration(Duration.ofMillis(60000L))
              .build();
      definitions.put("retry_policy_0_params", settings);
      settings =
          RetrySettings.newBuilder()
              .setInitialRetryDelayDuration(Duration.ofMillis(100L))
              .setRetryDelayMultiplier(1.3)
              .setMaxRetryDelayDuration(Duration.ofMillis(60000L))
              .setInitialRpcTimeoutDuration(Duration.ofMillis(300000L))
              .setRpcTimeoutMultiplier(1.0)
              .setMaxRpcTimeoutDuration(Duration.ofMillis(300000L))
              .setTotalTimeoutDuration(Duration.ofMillis(300000L))
              .build();
      definitions.put("retry_policy_3_params", settings);
      RETRY_PARAM_DEFINITIONS = definitions.build();
    }

    protected Builder() {
      this(((ClientContext) null));
    }

    protected Builder(@Nullable ClientContext clientContext) {
      super(clientContext);

      listAssistantSessionsSettings =
          PagedCallSettings.newBuilder(LIST_ASSISTANT_SESSIONS_PAGE_STR_FACT);
      getAssistantSessionSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      createAssistantSessionSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      deleteAssistantSessionSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      runAssistantSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      chatAiAssistantSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      listLocationsSettings = PagedCallSettings.newBuilder(LIST_LOCATIONS_PAGE_STR_FACT);
      getLocationSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();

      unaryMethodSettingsBuilders =
          ImmutableList.<UnaryCallSettings.Builder<?, ?>>of(
              listAssistantSessionsSettings,
              getAssistantSessionSettings,
              createAssistantSessionSettings,
              deleteAssistantSessionSettings,
              runAssistantSettings,
              chatAiAssistantSettings,
              listLocationsSettings,
              getLocationSettings);
      initDefaults(this);
    }

    protected Builder(AssistantServiceStubSettings settings) {
      super(settings);

      listAssistantSessionsSettings = settings.listAssistantSessionsSettings.toBuilder();
      getAssistantSessionSettings = settings.getAssistantSessionSettings.toBuilder();
      createAssistantSessionSettings = settings.createAssistantSessionSettings.toBuilder();
      deleteAssistantSessionSettings = settings.deleteAssistantSessionSettings.toBuilder();
      runAssistantSettings = settings.runAssistantSettings.toBuilder();
      chatAiAssistantSettings = settings.chatAiAssistantSettings.toBuilder();
      listLocationsSettings = settings.listLocationsSettings.toBuilder();
      getLocationSettings = settings.getLocationSettings.toBuilder();

      unaryMethodSettingsBuilders =
          ImmutableList.<UnaryCallSettings.Builder<?, ?>>of(
              listAssistantSessionsSettings,
              getAssistantSessionSettings,
              createAssistantSessionSettings,
              deleteAssistantSessionSettings,
              runAssistantSettings,
              chatAiAssistantSettings,
              listLocationsSettings,
              getLocationSettings);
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
          .listAssistantSessionsSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_0_params"));

      builder
          .getAssistantSessionSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_0_params"));

      builder
          .createAssistantSessionSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_0_params"));

      builder
          .deleteAssistantSessionSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_0_params"));

      builder
          .runAssistantSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_0_params"));

      builder
          .chatAiAssistantSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_3_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_3_params"));

      builder
          .listLocationsSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_0_params"));

      builder
          .getLocationSettings()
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

    /** Returns the builder for the settings used for calls to listAssistantSessions. */
    public PagedCallSettings.Builder<
            ListAssistantSessionsRequest,
            ListAssistantSessionsResponse,
            ListAssistantSessionsPagedResponse>
        listAssistantSessionsSettings() {
      return listAssistantSessionsSettings;
    }

    /** Returns the builder for the settings used for calls to getAssistantSession. */
    public UnaryCallSettings.Builder<GetAssistantSessionRequest, AssistantSession>
        getAssistantSessionSettings() {
      return getAssistantSessionSettings;
    }

    /** Returns the builder for the settings used for calls to createAssistantSession. */
    public UnaryCallSettings.Builder<CreateAssistantSessionRequest, AssistantSession>
        createAssistantSessionSettings() {
      return createAssistantSessionSettings;
    }

    /** Returns the builder for the settings used for calls to deleteAssistantSession. */
    public UnaryCallSettings.Builder<DeleteAssistantSessionRequest, Empty>
        deleteAssistantSessionSettings() {
      return deleteAssistantSessionSettings;
    }

    /** Returns the builder for the settings used for calls to runAssistant. */
    public UnaryCallSettings.Builder<RunAssistantRequest, RunAssistantResponse>
        runAssistantSettings() {
      return runAssistantSettings;
    }

    /** Returns the builder for the settings used for calls to chatAiAssistant. */
    public UnaryCallSettings.Builder<ChatAiAssistantRequest, ChatAiAssistantResponse>
        chatAiAssistantSettings() {
      return chatAiAssistantSettings;
    }

    /** Returns the builder for the settings used for calls to listLocations. */
    public PagedCallSettings.Builder<
            ListLocationsRequest, ListLocationsResponse, ListLocationsPagedResponse>
        listLocationsSettings() {
      return listLocationsSettings;
    }

    /** Returns the builder for the settings used for calls to getLocation. */
    public UnaryCallSettings.Builder<GetLocationRequest, Location> getLocationSettings() {
      return getLocationSettings;
    }

    @Override
    public AssistantServiceStubSettings build() throws IOException {
      return new AssistantServiceStubSettings(this);
    }
  }
}

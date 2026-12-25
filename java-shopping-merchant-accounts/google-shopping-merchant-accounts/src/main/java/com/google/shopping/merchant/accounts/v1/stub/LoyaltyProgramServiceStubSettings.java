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

package com.google.shopping.merchant.accounts.v1.stub;

import static com.google.shopping.merchant.accounts.v1.LoyaltyProgramServiceClient.ListLoyaltyProgramsPagedResponse;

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
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Lists;
import com.google.protobuf.Empty;
import com.google.shopping.merchant.accounts.v1.CreateLoyaltyProgramRequest;
import com.google.shopping.merchant.accounts.v1.DeleteLoyaltyProgramRequest;
import com.google.shopping.merchant.accounts.v1.GetLoyaltyProgramRequest;
import com.google.shopping.merchant.accounts.v1.ListLoyaltyProgramsRequest;
import com.google.shopping.merchant.accounts.v1.ListLoyaltyProgramsResponse;
import com.google.shopping.merchant.accounts.v1.LoyaltyProgram;
import com.google.shopping.merchant.accounts.v1.UpdateLoyaltyProgramRequest;
import java.io.IOException;
import java.time.Duration;
import java.util.List;
import javax.annotation.Generated;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

// AUTO-GENERATED DOCUMENTATION AND CLASS.
/**
 * Settings class to configure an instance of {@link LoyaltyProgramServiceStub}.
 *
 * <p>The default instance has everything set to sensible defaults:
 *
 * <ul>
 *   <li>The default service address (merchantapi.googleapis.com) and default port (443) are used.
 *   <li>Credentials are acquired automatically through Application Default Credentials.
 *   <li>Retries are configured for idempotent methods but not for non-idempotent methods.
 * </ul>
 *
 * <p>The builder of this class is recursive, so contained classes are themselves builders. When
 * build() is called, the tree of builders is called to create the complete settings object.
 *
 * <p>For example, to set the <a
 * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.retrying.RetrySettings">RetrySettings</a>
 * of createLoyaltyProgram:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * LoyaltyProgramServiceStubSettings.Builder loyaltyProgramServiceSettingsBuilder =
 *     LoyaltyProgramServiceStubSettings.newBuilder();
 * loyaltyProgramServiceSettingsBuilder
 *     .createLoyaltyProgramSettings()
 *     .setRetrySettings(
 *         loyaltyProgramServiceSettingsBuilder
 *             .createLoyaltyProgramSettings()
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
 * LoyaltyProgramServiceStubSettings loyaltyProgramServiceSettings =
 *     loyaltyProgramServiceSettingsBuilder.build();
 * }</pre>
 *
 * <p>Please refer to the <a href="https://docs.cloud.google.com/java/docs/client-retries">Client
 * Side Retry Guide</a> for additional support in setting retries.
 */
@NullMarked
@Generated("by gapic-generator-java")
@SuppressWarnings("CanonicalDuration")
public class LoyaltyProgramServiceStubSettings
    extends StubSettings<LoyaltyProgramServiceStubSettings> {
  /** The default scopes of the service. */
  private static final ImmutableList<String> DEFAULT_SERVICE_SCOPES =
      ImmutableList.<String>builder().add("https://www.googleapis.com/auth/content").build();

  private final UnaryCallSettings<CreateLoyaltyProgramRequest, LoyaltyProgram>
      createLoyaltyProgramSettings;
  private final UnaryCallSettings<GetLoyaltyProgramRequest, LoyaltyProgram>
      getLoyaltyProgramSettings;
  private final PagedCallSettings<
          ListLoyaltyProgramsRequest, ListLoyaltyProgramsResponse, ListLoyaltyProgramsPagedResponse>
      listLoyaltyProgramsSettings;
  private final UnaryCallSettings<UpdateLoyaltyProgramRequest, LoyaltyProgram>
      updateLoyaltyProgramSettings;
  private final UnaryCallSettings<DeleteLoyaltyProgramRequest, Empty> deleteLoyaltyProgramSettings;

  private static final PagedListDescriptor<
          ListLoyaltyProgramsRequest, ListLoyaltyProgramsResponse, LoyaltyProgram>
      LIST_LOYALTY_PROGRAMS_PAGE_STR_DESC =
          new PagedListDescriptor<
              ListLoyaltyProgramsRequest, ListLoyaltyProgramsResponse, LoyaltyProgram>() {
            @Override
            public String emptyToken() {
              return "";
            }

            @Override
            public ListLoyaltyProgramsRequest injectToken(
                ListLoyaltyProgramsRequest payload, String token) {
              return ListLoyaltyProgramsRequest.newBuilder(payload).setPageToken(token).build();
            }

            @Override
            public ListLoyaltyProgramsRequest injectPageSize(
                ListLoyaltyProgramsRequest payload, int pageSize) {
              return ListLoyaltyProgramsRequest.newBuilder(payload).setPageSize(pageSize).build();
            }

            @Override
            public Integer extractPageSize(ListLoyaltyProgramsRequest payload) {
              return payload.getPageSize();
            }

            @Override
            public String extractNextToken(ListLoyaltyProgramsResponse payload) {
              return payload.getNextPageToken();
            }

            @Override
            public Iterable<LoyaltyProgram> extractResources(ListLoyaltyProgramsResponse payload) {
              return payload.getLoyaltyProgramsList();
            }
          };

  private static final PagedListResponseFactory<
          ListLoyaltyProgramsRequest, ListLoyaltyProgramsResponse, ListLoyaltyProgramsPagedResponse>
      LIST_LOYALTY_PROGRAMS_PAGE_STR_FACT =
          new PagedListResponseFactory<
              ListLoyaltyProgramsRequest,
              ListLoyaltyProgramsResponse,
              ListLoyaltyProgramsPagedResponse>() {
            @Override
            public ApiFuture<ListLoyaltyProgramsPagedResponse> getFuturePagedResponse(
                UnaryCallable<ListLoyaltyProgramsRequest, ListLoyaltyProgramsResponse> callable,
                ListLoyaltyProgramsRequest request,
                ApiCallContext context,
                ApiFuture<ListLoyaltyProgramsResponse> futureResponse) {
              PageContext<ListLoyaltyProgramsRequest, ListLoyaltyProgramsResponse, LoyaltyProgram>
                  pageContext =
                      PageContext.create(
                          callable, LIST_LOYALTY_PROGRAMS_PAGE_STR_DESC, request, context);
              return ListLoyaltyProgramsPagedResponse.createAsync(pageContext, futureResponse);
            }
          };

  /** Returns the object with the settings used for calls to createLoyaltyProgram. */
  public UnaryCallSettings<CreateLoyaltyProgramRequest, LoyaltyProgram>
      createLoyaltyProgramSettings() {
    return createLoyaltyProgramSettings;
  }

  /** Returns the object with the settings used for calls to getLoyaltyProgram. */
  public UnaryCallSettings<GetLoyaltyProgramRequest, LoyaltyProgram> getLoyaltyProgramSettings() {
    return getLoyaltyProgramSettings;
  }

  /** Returns the object with the settings used for calls to listLoyaltyPrograms. */
  public PagedCallSettings<
          ListLoyaltyProgramsRequest, ListLoyaltyProgramsResponse, ListLoyaltyProgramsPagedResponse>
      listLoyaltyProgramsSettings() {
    return listLoyaltyProgramsSettings;
  }

  /** Returns the object with the settings used for calls to updateLoyaltyProgram. */
  public UnaryCallSettings<UpdateLoyaltyProgramRequest, LoyaltyProgram>
      updateLoyaltyProgramSettings() {
    return updateLoyaltyProgramSettings;
  }

  /** Returns the object with the settings used for calls to deleteLoyaltyProgram. */
  public UnaryCallSettings<DeleteLoyaltyProgramRequest, Empty> deleteLoyaltyProgramSettings() {
    return deleteLoyaltyProgramSettings;
  }

  public LoyaltyProgramServiceStub createStub() throws IOException {
    if (getTransportChannelProvider()
        .getTransportName()
        .equals(GrpcTransportChannel.getGrpcTransportName())) {
      return GrpcLoyaltyProgramServiceStub.create(this);
    }
    if (getTransportChannelProvider()
        .getTransportName()
        .equals(HttpJsonTransportChannel.getHttpJsonTransportName())) {
      return HttpJsonLoyaltyProgramServiceStub.create(this);
    }
    throw new UnsupportedOperationException(
        String.format(
            "Transport not supported: %s", getTransportChannelProvider().getTransportName()));
  }

  /** Returns the default service name. */
  @Override
  public String getServiceName() {
    return "merchantapi";
  }

  /** Returns a builder for the default ExecutorProvider for this service. */
  public static InstantiatingExecutorProvider.Builder defaultExecutorProviderBuilder() {
    return InstantiatingExecutorProvider.newBuilder();
  }

  /** Returns the default service endpoint. */
  @ObsoleteApi("Use getEndpoint() instead")
  public static String getDefaultEndpoint() {
    return "merchantapi.googleapis.com:443";
  }

  /** Returns the default mTLS service endpoint. */
  public static String getDefaultMtlsEndpoint() {
    return "merchantapi.mtls.googleapis.com:443";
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
            "gapic", GaxProperties.getLibraryVersion(LoyaltyProgramServiceStubSettings.class))
        .setTransportToken(
            GaxGrpcProperties.getGrpcTokenName(), GaxGrpcProperties.getGrpcVersion());
  }

  public static ApiClientHeaderProvider.Builder defaultHttpJsonApiClientHeaderProviderBuilder() {
    return ApiClientHeaderProvider.newBuilder()
        .setGeneratedLibToken(
            "gapic", GaxProperties.getLibraryVersion(LoyaltyProgramServiceStubSettings.class))
        .setTransportToken(
            GaxHttpJsonProperties.getHttpJsonTokenName(),
            GaxHttpJsonProperties.getHttpJsonVersion());
  }

  public static ApiClientHeaderProvider.Builder defaultApiClientHeaderProviderBuilder() {
    return LoyaltyProgramServiceStubSettings.defaultGrpcApiClientHeaderProviderBuilder();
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

  protected LoyaltyProgramServiceStubSettings(Builder settingsBuilder) throws IOException {
    super(settingsBuilder);

    createLoyaltyProgramSettings = settingsBuilder.createLoyaltyProgramSettings().build();
    getLoyaltyProgramSettings = settingsBuilder.getLoyaltyProgramSettings().build();
    listLoyaltyProgramsSettings = settingsBuilder.listLoyaltyProgramsSettings().build();
    updateLoyaltyProgramSettings = settingsBuilder.updateLoyaltyProgramSettings().build();
    deleteLoyaltyProgramSettings = settingsBuilder.deleteLoyaltyProgramSettings().build();
  }

  @Override
  protected LibraryMetadata getLibraryMetadata() {
    return LibraryMetadata.newBuilder()
        .setArtifactName("com.google.shopping:google-shopping-merchant-accounts")
        .setRepository("googleapis/google-cloud-java")
        .setVersion(Version.VERSION)
        .build();
  }

  /** Builder for LoyaltyProgramServiceStubSettings. */
  public static class Builder
      extends StubSettings.Builder<LoyaltyProgramServiceStubSettings, Builder> {
    private final ImmutableList<UnaryCallSettings.Builder<?, ?>> unaryMethodSettingsBuilders;
    private final UnaryCallSettings.Builder<CreateLoyaltyProgramRequest, LoyaltyProgram>
        createLoyaltyProgramSettings;
    private final UnaryCallSettings.Builder<GetLoyaltyProgramRequest, LoyaltyProgram>
        getLoyaltyProgramSettings;
    private final PagedCallSettings.Builder<
            ListLoyaltyProgramsRequest,
            ListLoyaltyProgramsResponse,
            ListLoyaltyProgramsPagedResponse>
        listLoyaltyProgramsSettings;
    private final UnaryCallSettings.Builder<UpdateLoyaltyProgramRequest, LoyaltyProgram>
        updateLoyaltyProgramSettings;
    private final UnaryCallSettings.Builder<DeleteLoyaltyProgramRequest, Empty>
        deleteLoyaltyProgramSettings;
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

      createLoyaltyProgramSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      getLoyaltyProgramSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      listLoyaltyProgramsSettings =
          PagedCallSettings.newBuilder(LIST_LOYALTY_PROGRAMS_PAGE_STR_FACT);
      updateLoyaltyProgramSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      deleteLoyaltyProgramSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();

      unaryMethodSettingsBuilders =
          ImmutableList.<UnaryCallSettings.Builder<?, ?>>of(
              createLoyaltyProgramSettings,
              getLoyaltyProgramSettings,
              listLoyaltyProgramsSettings,
              updateLoyaltyProgramSettings,
              deleteLoyaltyProgramSettings);
      initDefaults(this);
    }

    protected Builder(LoyaltyProgramServiceStubSettings settings) {
      super(settings);

      createLoyaltyProgramSettings = settings.createLoyaltyProgramSettings.toBuilder();
      getLoyaltyProgramSettings = settings.getLoyaltyProgramSettings.toBuilder();
      listLoyaltyProgramsSettings = settings.listLoyaltyProgramsSettings.toBuilder();
      updateLoyaltyProgramSettings = settings.updateLoyaltyProgramSettings.toBuilder();
      deleteLoyaltyProgramSettings = settings.deleteLoyaltyProgramSettings.toBuilder();

      unaryMethodSettingsBuilders =
          ImmutableList.<UnaryCallSettings.Builder<?, ?>>of(
              createLoyaltyProgramSettings,
              getLoyaltyProgramSettings,
              listLoyaltyProgramsSettings,
              updateLoyaltyProgramSettings,
              deleteLoyaltyProgramSettings);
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
          .createLoyaltyProgramSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_0_params"));

      builder
          .getLoyaltyProgramSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_0_params"));

      builder
          .listLoyaltyProgramsSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_0_params"));

      builder
          .updateLoyaltyProgramSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_0_params"));

      builder
          .deleteLoyaltyProgramSettings()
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

    /** Returns the builder for the settings used for calls to createLoyaltyProgram. */
    public UnaryCallSettings.Builder<CreateLoyaltyProgramRequest, LoyaltyProgram>
        createLoyaltyProgramSettings() {
      return createLoyaltyProgramSettings;
    }

    /** Returns the builder for the settings used for calls to getLoyaltyProgram. */
    public UnaryCallSettings.Builder<GetLoyaltyProgramRequest, LoyaltyProgram>
        getLoyaltyProgramSettings() {
      return getLoyaltyProgramSettings;
    }

    /** Returns the builder for the settings used for calls to listLoyaltyPrograms. */
    public PagedCallSettings.Builder<
            ListLoyaltyProgramsRequest,
            ListLoyaltyProgramsResponse,
            ListLoyaltyProgramsPagedResponse>
        listLoyaltyProgramsSettings() {
      return listLoyaltyProgramsSettings;
    }

    /** Returns the builder for the settings used for calls to updateLoyaltyProgram. */
    public UnaryCallSettings.Builder<UpdateLoyaltyProgramRequest, LoyaltyProgram>
        updateLoyaltyProgramSettings() {
      return updateLoyaltyProgramSettings;
    }

    /** Returns the builder for the settings used for calls to deleteLoyaltyProgram. */
    public UnaryCallSettings.Builder<DeleteLoyaltyProgramRequest, Empty>
        deleteLoyaltyProgramSettings() {
      return deleteLoyaltyProgramSettings;
    }

    @Override
    public LoyaltyProgramServiceStubSettings build() throws IOException {
      return new LoyaltyProgramServiceStubSettings(this);
    }
  }
}

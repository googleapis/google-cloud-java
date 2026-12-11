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

package com.google.ads.datamanager.v1.stub;

import static com.google.ads.datamanager.v1.PartnerLinkServiceClient.SearchPartnerLinksPagedResponse;

import com.google.ads.datamanager.v1.CreatePartnerLinkRequest;
import com.google.ads.datamanager.v1.DeletePartnerLinkRequest;
import com.google.ads.datamanager.v1.PartnerLink;
import com.google.ads.datamanager.v1.SearchPartnerLinksRequest;
import com.google.ads.datamanager.v1.SearchPartnerLinksResponse;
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
import java.io.IOException;
import java.util.List;
import javax.annotation.Generated;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

// AUTO-GENERATED DOCUMENTATION AND CLASS.
/**
 * Settings class to configure an instance of {@link PartnerLinkServiceStub}.
 *
 * <p>The default instance has everything set to sensible defaults:
 *
 * <ul>
 *   <li>The default service address (datamanager.googleapis.com) and default port (443) are used.
 *   <li>Credentials are acquired automatically through Application Default Credentials.
 *   <li>Retries are configured for idempotent methods but not for non-idempotent methods.
 * </ul>
 *
 * <p>The builder of this class is recursive, so contained classes are themselves builders. When
 * build() is called, the tree of builders is called to create the complete settings object.
 *
 * <p>For example, to set the <a
 * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.retrying.RetrySettings">RetrySettings</a>
 * of createPartnerLink:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * PartnerLinkServiceStubSettings.Builder partnerLinkServiceSettingsBuilder =
 *     PartnerLinkServiceStubSettings.newBuilder();
 * partnerLinkServiceSettingsBuilder
 *     .createPartnerLinkSettings()
 *     .setRetrySettings(
 *         partnerLinkServiceSettingsBuilder
 *             .createPartnerLinkSettings()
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
 * PartnerLinkServiceStubSettings partnerLinkServiceSettings =
 *     partnerLinkServiceSettingsBuilder.build();
 * }</pre>
 *
 * <p>Please refer to the <a href="https://docs.cloud.google.com/java/docs/client-retries">Client
 * Side Retry Guide</a> for additional support in setting retries.
 */
@NullMarked
@Generated("by gapic-generator-java")
@SuppressWarnings("CanonicalDuration")
public class PartnerLinkServiceStubSettings extends StubSettings<PartnerLinkServiceStubSettings> {
  /** The default scopes of the service. */
  private static final ImmutableList<String> DEFAULT_SERVICE_SCOPES =
      ImmutableList.<String>builder()
          .add("https://www.googleapis.com/auth/datamanager")
          .add("https://www.googleapis.com/auth/datamanager.partnerlink")
          .build();

  private final UnaryCallSettings<CreatePartnerLinkRequest, PartnerLink> createPartnerLinkSettings;
  private final UnaryCallSettings<DeletePartnerLinkRequest, Empty> deletePartnerLinkSettings;
  private final PagedCallSettings<
          SearchPartnerLinksRequest, SearchPartnerLinksResponse, SearchPartnerLinksPagedResponse>
      searchPartnerLinksSettings;

  private static final PagedListDescriptor<
          SearchPartnerLinksRequest, SearchPartnerLinksResponse, PartnerLink>
      SEARCH_PARTNER_LINKS_PAGE_STR_DESC =
          new PagedListDescriptor<
              SearchPartnerLinksRequest, SearchPartnerLinksResponse, PartnerLink>() {
            @Override
            public String emptyToken() {
              return "";
            }

            @Override
            public SearchPartnerLinksRequest injectToken(
                SearchPartnerLinksRequest payload, String token) {
              return SearchPartnerLinksRequest.newBuilder(payload).setPageToken(token).build();
            }

            @Override
            public SearchPartnerLinksRequest injectPageSize(
                SearchPartnerLinksRequest payload, int pageSize) {
              return SearchPartnerLinksRequest.newBuilder(payload).setPageSize(pageSize).build();
            }

            @Override
            public Integer extractPageSize(SearchPartnerLinksRequest payload) {
              return payload.getPageSize();
            }

            @Override
            public String extractNextToken(SearchPartnerLinksResponse payload) {
              return payload.getNextPageToken();
            }

            @Override
            public Iterable<PartnerLink> extractResources(SearchPartnerLinksResponse payload) {
              return payload.getPartnerLinksList();
            }
          };

  private static final PagedListResponseFactory<
          SearchPartnerLinksRequest, SearchPartnerLinksResponse, SearchPartnerLinksPagedResponse>
      SEARCH_PARTNER_LINKS_PAGE_STR_FACT =
          new PagedListResponseFactory<
              SearchPartnerLinksRequest,
              SearchPartnerLinksResponse,
              SearchPartnerLinksPagedResponse>() {
            @Override
            public ApiFuture<SearchPartnerLinksPagedResponse> getFuturePagedResponse(
                UnaryCallable<SearchPartnerLinksRequest, SearchPartnerLinksResponse> callable,
                SearchPartnerLinksRequest request,
                ApiCallContext context,
                ApiFuture<SearchPartnerLinksResponse> futureResponse) {
              PageContext<SearchPartnerLinksRequest, SearchPartnerLinksResponse, PartnerLink>
                  pageContext =
                      PageContext.create(
                          callable, SEARCH_PARTNER_LINKS_PAGE_STR_DESC, request, context);
              return SearchPartnerLinksPagedResponse.createAsync(pageContext, futureResponse);
            }
          };

  /** Returns the object with the settings used for calls to createPartnerLink. */
  public UnaryCallSettings<CreatePartnerLinkRequest, PartnerLink> createPartnerLinkSettings() {
    return createPartnerLinkSettings;
  }

  /** Returns the object with the settings used for calls to deletePartnerLink. */
  public UnaryCallSettings<DeletePartnerLinkRequest, Empty> deletePartnerLinkSettings() {
    return deletePartnerLinkSettings;
  }

  /** Returns the object with the settings used for calls to searchPartnerLinks. */
  public PagedCallSettings<
          SearchPartnerLinksRequest, SearchPartnerLinksResponse, SearchPartnerLinksPagedResponse>
      searchPartnerLinksSettings() {
    return searchPartnerLinksSettings;
  }

  public PartnerLinkServiceStub createStub() throws IOException {
    if (getTransportChannelProvider()
        .getTransportName()
        .equals(GrpcTransportChannel.getGrpcTransportName())) {
      return GrpcPartnerLinkServiceStub.create(this);
    }
    if (getTransportChannelProvider()
        .getTransportName()
        .equals(HttpJsonTransportChannel.getHttpJsonTransportName())) {
      return HttpJsonPartnerLinkServiceStub.create(this);
    }
    throw new UnsupportedOperationException(
        String.format(
            "Transport not supported: %s", getTransportChannelProvider().getTransportName()));
  }

  /** Returns the default service name. */
  @Override
  public String getServiceName() {
    return "datamanager";
  }

  /** Returns a builder for the default ExecutorProvider for this service. */
  public static InstantiatingExecutorProvider.Builder defaultExecutorProviderBuilder() {
    return InstantiatingExecutorProvider.newBuilder();
  }

  /** Returns the default service endpoint. */
  @ObsoleteApi("Use getEndpoint() instead")
  public static String getDefaultEndpoint() {
    return "datamanager.googleapis.com:443";
  }

  /** Returns the default mTLS service endpoint. */
  public static String getDefaultMtlsEndpoint() {
    return "datamanager.mtls.googleapis.com:443";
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
            "gapic", GaxProperties.getLibraryVersion(PartnerLinkServiceStubSettings.class))
        .setTransportToken(
            GaxGrpcProperties.getGrpcTokenName(), GaxGrpcProperties.getGrpcVersion());
  }

  public static ApiClientHeaderProvider.Builder defaultHttpJsonApiClientHeaderProviderBuilder() {
    return ApiClientHeaderProvider.newBuilder()
        .setGeneratedLibToken(
            "gapic", GaxProperties.getLibraryVersion(PartnerLinkServiceStubSettings.class))
        .setTransportToken(
            GaxHttpJsonProperties.getHttpJsonTokenName(),
            GaxHttpJsonProperties.getHttpJsonVersion());
  }

  public static ApiClientHeaderProvider.Builder defaultApiClientHeaderProviderBuilder() {
    return PartnerLinkServiceStubSettings.defaultGrpcApiClientHeaderProviderBuilder();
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

  protected PartnerLinkServiceStubSettings(Builder settingsBuilder) throws IOException {
    super(settingsBuilder);

    createPartnerLinkSettings = settingsBuilder.createPartnerLinkSettings().build();
    deletePartnerLinkSettings = settingsBuilder.deletePartnerLinkSettings().build();
    searchPartnerLinksSettings = settingsBuilder.searchPartnerLinksSettings().build();
  }

  @Override
  protected LibraryMetadata getLibraryMetadata() {
    return LibraryMetadata.newBuilder()
        .setArtifactName("com.google.api-ads:data-manager")
        .setRepository("googleapis/google-cloud-java")
        .setVersion(Version.VERSION)
        .build();
  }

  /** Builder for PartnerLinkServiceStubSettings. */
  public static class Builder
      extends StubSettings.Builder<PartnerLinkServiceStubSettings, Builder> {
    private final ImmutableList<UnaryCallSettings.Builder<?, ?>> unaryMethodSettingsBuilders;
    private final UnaryCallSettings.Builder<CreatePartnerLinkRequest, PartnerLink>
        createPartnerLinkSettings;
    private final UnaryCallSettings.Builder<DeletePartnerLinkRequest, Empty>
        deletePartnerLinkSettings;
    private final PagedCallSettings.Builder<
            SearchPartnerLinksRequest, SearchPartnerLinksResponse, SearchPartnerLinksPagedResponse>
        searchPartnerLinksSettings;
    private static final ImmutableMap<String, ImmutableSet<StatusCode.Code>>
        RETRYABLE_CODE_DEFINITIONS;

    static {
      ImmutableMap.Builder<String, ImmutableSet<StatusCode.Code>> definitions =
          ImmutableMap.builder();
      definitions.put("no_retry_codes", ImmutableSet.copyOf(Lists.<StatusCode.Code>newArrayList()));
      RETRYABLE_CODE_DEFINITIONS = definitions.build();
    }

    private static final ImmutableMap<String, RetrySettings> RETRY_PARAM_DEFINITIONS;

    static {
      ImmutableMap.Builder<String, RetrySettings> definitions = ImmutableMap.builder();
      RetrySettings settings = null;
      settings = RetrySettings.newBuilder().setRpcTimeoutMultiplier(1.0).build();
      definitions.put("no_retry_params", settings);
      RETRY_PARAM_DEFINITIONS = definitions.build();
    }

    protected Builder() {
      this(((ClientContext) null));
    }

    protected Builder(@Nullable ClientContext clientContext) {
      super(clientContext);

      createPartnerLinkSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      deletePartnerLinkSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      searchPartnerLinksSettings = PagedCallSettings.newBuilder(SEARCH_PARTNER_LINKS_PAGE_STR_FACT);

      unaryMethodSettingsBuilders =
          ImmutableList.<UnaryCallSettings.Builder<?, ?>>of(
              createPartnerLinkSettings, deletePartnerLinkSettings, searchPartnerLinksSettings);
      initDefaults(this);
    }

    protected Builder(PartnerLinkServiceStubSettings settings) {
      super(settings);

      createPartnerLinkSettings = settings.createPartnerLinkSettings.toBuilder();
      deletePartnerLinkSettings = settings.deletePartnerLinkSettings.toBuilder();
      searchPartnerLinksSettings = settings.searchPartnerLinksSettings.toBuilder();

      unaryMethodSettingsBuilders =
          ImmutableList.<UnaryCallSettings.Builder<?, ?>>of(
              createPartnerLinkSettings, deletePartnerLinkSettings, searchPartnerLinksSettings);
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
          .createPartnerLinkSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .deletePartnerLinkSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .searchPartnerLinksSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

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

    /** Returns the builder for the settings used for calls to createPartnerLink. */
    public UnaryCallSettings.Builder<CreatePartnerLinkRequest, PartnerLink>
        createPartnerLinkSettings() {
      return createPartnerLinkSettings;
    }

    /** Returns the builder for the settings used for calls to deletePartnerLink. */
    public UnaryCallSettings.Builder<DeletePartnerLinkRequest, Empty> deletePartnerLinkSettings() {
      return deletePartnerLinkSettings;
    }

    /** Returns the builder for the settings used for calls to searchPartnerLinks. */
    public PagedCallSettings.Builder<
            SearchPartnerLinksRequest, SearchPartnerLinksResponse, SearchPartnerLinksPagedResponse>
        searchPartnerLinksSettings() {
      return searchPartnerLinksSettings;
    }

    @Override
    public PartnerLinkServiceStubSettings build() throws IOException {
      return new PartnerLinkServiceStubSettings(this);
    }
  }
}

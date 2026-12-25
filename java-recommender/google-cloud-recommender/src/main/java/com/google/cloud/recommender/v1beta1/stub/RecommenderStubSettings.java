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

package com.google.cloud.recommender.v1beta1.stub;

import static com.google.cloud.recommender.v1beta1.RecommenderClient.ListInsightTypesPagedResponse;
import static com.google.cloud.recommender.v1beta1.RecommenderClient.ListInsightsPagedResponse;
import static com.google.cloud.recommender.v1beta1.RecommenderClient.ListRecommendationsPagedResponse;
import static com.google.cloud.recommender.v1beta1.RecommenderClient.ListRecommendersPagedResponse;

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
import com.google.cloud.recommender.v1beta1.GetInsightRequest;
import com.google.cloud.recommender.v1beta1.GetInsightTypeConfigRequest;
import com.google.cloud.recommender.v1beta1.GetRecommendationRequest;
import com.google.cloud.recommender.v1beta1.GetRecommenderConfigRequest;
import com.google.cloud.recommender.v1beta1.Insight;
import com.google.cloud.recommender.v1beta1.InsightType;
import com.google.cloud.recommender.v1beta1.InsightTypeConfig;
import com.google.cloud.recommender.v1beta1.ListInsightTypesRequest;
import com.google.cloud.recommender.v1beta1.ListInsightTypesResponse;
import com.google.cloud.recommender.v1beta1.ListInsightsRequest;
import com.google.cloud.recommender.v1beta1.ListInsightsResponse;
import com.google.cloud.recommender.v1beta1.ListRecommendationsRequest;
import com.google.cloud.recommender.v1beta1.ListRecommendationsResponse;
import com.google.cloud.recommender.v1beta1.ListRecommendersRequest;
import com.google.cloud.recommender.v1beta1.ListRecommendersResponse;
import com.google.cloud.recommender.v1beta1.MarkInsightAcceptedRequest;
import com.google.cloud.recommender.v1beta1.MarkRecommendationClaimedRequest;
import com.google.cloud.recommender.v1beta1.MarkRecommendationFailedRequest;
import com.google.cloud.recommender.v1beta1.MarkRecommendationSucceededRequest;
import com.google.cloud.recommender.v1beta1.Recommendation;
import com.google.cloud.recommender.v1beta1.RecommenderConfig;
import com.google.cloud.recommender.v1beta1.RecommenderType;
import com.google.cloud.recommender.v1beta1.UpdateInsightTypeConfigRequest;
import com.google.cloud.recommender.v1beta1.UpdateRecommenderConfigRequest;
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
 * Settings class to configure an instance of {@link RecommenderStub}.
 *
 * <p>The default instance has everything set to sensible defaults:
 *
 * <ul>
 *   <li>The default service address (recommender.googleapis.com) and default port (443) are used.
 *   <li>Credentials are acquired automatically through Application Default Credentials.
 *   <li>Retries are configured for idempotent methods but not for non-idempotent methods.
 * </ul>
 *
 * <p>The builder of this class is recursive, so contained classes are themselves builders. When
 * build() is called, the tree of builders is called to create the complete settings object.
 *
 * <p>For example, to set the <a
 * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.retrying.RetrySettings">RetrySettings</a>
 * of getInsight:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * RecommenderStubSettings.Builder recommenderSettingsBuilder =
 *     RecommenderStubSettings.newBuilder();
 * recommenderSettingsBuilder
 *     .getInsightSettings()
 *     .setRetrySettings(
 *         recommenderSettingsBuilder
 *             .getInsightSettings()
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
 * RecommenderStubSettings recommenderSettings = recommenderSettingsBuilder.build();
 * }</pre>
 *
 * <p>Please refer to the <a href="https://docs.cloud.google.com/java/docs/client-retries">Client
 * Side Retry Guide</a> for additional support in setting retries.
 */
@NullMarked
@BetaApi
@Generated("by gapic-generator-java")
@SuppressWarnings("CanonicalDuration")
public class RecommenderStubSettings extends StubSettings<RecommenderStubSettings> {
  /** The default scopes of the service. */
  private static final ImmutableList<String> DEFAULT_SERVICE_SCOPES =
      ImmutableList.<String>builder().add("https://www.googleapis.com/auth/cloud-platform").build();

  private final PagedCallSettings<
          ListInsightsRequest, ListInsightsResponse, ListInsightsPagedResponse>
      listInsightsSettings;
  private final UnaryCallSettings<GetInsightRequest, Insight> getInsightSettings;
  private final UnaryCallSettings<MarkInsightAcceptedRequest, Insight> markInsightAcceptedSettings;
  private final PagedCallSettings<
          ListRecommendationsRequest, ListRecommendationsResponse, ListRecommendationsPagedResponse>
      listRecommendationsSettings;
  private final UnaryCallSettings<GetRecommendationRequest, Recommendation>
      getRecommendationSettings;
  private final UnaryCallSettings<MarkRecommendationClaimedRequest, Recommendation>
      markRecommendationClaimedSettings;
  private final UnaryCallSettings<MarkRecommendationSucceededRequest, Recommendation>
      markRecommendationSucceededSettings;
  private final UnaryCallSettings<MarkRecommendationFailedRequest, Recommendation>
      markRecommendationFailedSettings;
  private final UnaryCallSettings<GetRecommenderConfigRequest, RecommenderConfig>
      getRecommenderConfigSettings;
  private final UnaryCallSettings<UpdateRecommenderConfigRequest, RecommenderConfig>
      updateRecommenderConfigSettings;
  private final UnaryCallSettings<GetInsightTypeConfigRequest, InsightTypeConfig>
      getInsightTypeConfigSettings;
  private final UnaryCallSettings<UpdateInsightTypeConfigRequest, InsightTypeConfig>
      updateInsightTypeConfigSettings;
  private final PagedCallSettings<
          ListRecommendersRequest, ListRecommendersResponse, ListRecommendersPagedResponse>
      listRecommendersSettings;
  private final PagedCallSettings<
          ListInsightTypesRequest, ListInsightTypesResponse, ListInsightTypesPagedResponse>
      listInsightTypesSettings;

  private static final PagedListDescriptor<ListInsightsRequest, ListInsightsResponse, Insight>
      LIST_INSIGHTS_PAGE_STR_DESC =
          new PagedListDescriptor<ListInsightsRequest, ListInsightsResponse, Insight>() {
            @Override
            public String emptyToken() {
              return "";
            }

            @Override
            public ListInsightsRequest injectToken(ListInsightsRequest payload, String token) {
              return ListInsightsRequest.newBuilder(payload).setPageToken(token).build();
            }

            @Override
            public ListInsightsRequest injectPageSize(ListInsightsRequest payload, int pageSize) {
              return ListInsightsRequest.newBuilder(payload).setPageSize(pageSize).build();
            }

            @Override
            public Integer extractPageSize(ListInsightsRequest payload) {
              return payload.getPageSize();
            }

            @Override
            public String extractNextToken(ListInsightsResponse payload) {
              return payload.getNextPageToken();
            }

            @Override
            public Iterable<Insight> extractResources(ListInsightsResponse payload) {
              return payload.getInsightsList();
            }
          };

  private static final PagedListDescriptor<
          ListRecommendationsRequest, ListRecommendationsResponse, Recommendation>
      LIST_RECOMMENDATIONS_PAGE_STR_DESC =
          new PagedListDescriptor<
              ListRecommendationsRequest, ListRecommendationsResponse, Recommendation>() {
            @Override
            public String emptyToken() {
              return "";
            }

            @Override
            public ListRecommendationsRequest injectToken(
                ListRecommendationsRequest payload, String token) {
              return ListRecommendationsRequest.newBuilder(payload).setPageToken(token).build();
            }

            @Override
            public ListRecommendationsRequest injectPageSize(
                ListRecommendationsRequest payload, int pageSize) {
              return ListRecommendationsRequest.newBuilder(payload).setPageSize(pageSize).build();
            }

            @Override
            public Integer extractPageSize(ListRecommendationsRequest payload) {
              return payload.getPageSize();
            }

            @Override
            public String extractNextToken(ListRecommendationsResponse payload) {
              return payload.getNextPageToken();
            }

            @Override
            public Iterable<Recommendation> extractResources(ListRecommendationsResponse payload) {
              return payload.getRecommendationsList();
            }
          };

  private static final PagedListDescriptor<
          ListRecommendersRequest, ListRecommendersResponse, RecommenderType>
      LIST_RECOMMENDERS_PAGE_STR_DESC =
          new PagedListDescriptor<
              ListRecommendersRequest, ListRecommendersResponse, RecommenderType>() {
            @Override
            public String emptyToken() {
              return "";
            }

            @Override
            public ListRecommendersRequest injectToken(
                ListRecommendersRequest payload, String token) {
              return ListRecommendersRequest.newBuilder(payload).setPageToken(token).build();
            }

            @Override
            public ListRecommendersRequest injectPageSize(
                ListRecommendersRequest payload, int pageSize) {
              return ListRecommendersRequest.newBuilder(payload).setPageSize(pageSize).build();
            }

            @Override
            public Integer extractPageSize(ListRecommendersRequest payload) {
              return payload.getPageSize();
            }

            @Override
            public String extractNextToken(ListRecommendersResponse payload) {
              return payload.getNextPageToken();
            }

            @Override
            public Iterable<RecommenderType> extractResources(ListRecommendersResponse payload) {
              return payload.getRecommendersList();
            }
          };

  private static final PagedListDescriptor<
          ListInsightTypesRequest, ListInsightTypesResponse, InsightType>
      LIST_INSIGHT_TYPES_PAGE_STR_DESC =
          new PagedListDescriptor<
              ListInsightTypesRequest, ListInsightTypesResponse, InsightType>() {
            @Override
            public String emptyToken() {
              return "";
            }

            @Override
            public ListInsightTypesRequest injectToken(
                ListInsightTypesRequest payload, String token) {
              return ListInsightTypesRequest.newBuilder(payload).setPageToken(token).build();
            }

            @Override
            public ListInsightTypesRequest injectPageSize(
                ListInsightTypesRequest payload, int pageSize) {
              return ListInsightTypesRequest.newBuilder(payload).setPageSize(pageSize).build();
            }

            @Override
            public Integer extractPageSize(ListInsightTypesRequest payload) {
              return payload.getPageSize();
            }

            @Override
            public String extractNextToken(ListInsightTypesResponse payload) {
              return payload.getNextPageToken();
            }

            @Override
            public Iterable<InsightType> extractResources(ListInsightTypesResponse payload) {
              return payload.getInsightTypesList();
            }
          };

  private static final PagedListResponseFactory<
          ListInsightsRequest, ListInsightsResponse, ListInsightsPagedResponse>
      LIST_INSIGHTS_PAGE_STR_FACT =
          new PagedListResponseFactory<
              ListInsightsRequest, ListInsightsResponse, ListInsightsPagedResponse>() {
            @Override
            public ApiFuture<ListInsightsPagedResponse> getFuturePagedResponse(
                UnaryCallable<ListInsightsRequest, ListInsightsResponse> callable,
                ListInsightsRequest request,
                ApiCallContext context,
                ApiFuture<ListInsightsResponse> futureResponse) {
              PageContext<ListInsightsRequest, ListInsightsResponse, Insight> pageContext =
                  PageContext.create(callable, LIST_INSIGHTS_PAGE_STR_DESC, request, context);
              return ListInsightsPagedResponse.createAsync(pageContext, futureResponse);
            }
          };

  private static final PagedListResponseFactory<
          ListRecommendationsRequest, ListRecommendationsResponse, ListRecommendationsPagedResponse>
      LIST_RECOMMENDATIONS_PAGE_STR_FACT =
          new PagedListResponseFactory<
              ListRecommendationsRequest,
              ListRecommendationsResponse,
              ListRecommendationsPagedResponse>() {
            @Override
            public ApiFuture<ListRecommendationsPagedResponse> getFuturePagedResponse(
                UnaryCallable<ListRecommendationsRequest, ListRecommendationsResponse> callable,
                ListRecommendationsRequest request,
                ApiCallContext context,
                ApiFuture<ListRecommendationsResponse> futureResponse) {
              PageContext<ListRecommendationsRequest, ListRecommendationsResponse, Recommendation>
                  pageContext =
                      PageContext.create(
                          callable, LIST_RECOMMENDATIONS_PAGE_STR_DESC, request, context);
              return ListRecommendationsPagedResponse.createAsync(pageContext, futureResponse);
            }
          };

  private static final PagedListResponseFactory<
          ListRecommendersRequest, ListRecommendersResponse, ListRecommendersPagedResponse>
      LIST_RECOMMENDERS_PAGE_STR_FACT =
          new PagedListResponseFactory<
              ListRecommendersRequest, ListRecommendersResponse, ListRecommendersPagedResponse>() {
            @Override
            public ApiFuture<ListRecommendersPagedResponse> getFuturePagedResponse(
                UnaryCallable<ListRecommendersRequest, ListRecommendersResponse> callable,
                ListRecommendersRequest request,
                ApiCallContext context,
                ApiFuture<ListRecommendersResponse> futureResponse) {
              PageContext<ListRecommendersRequest, ListRecommendersResponse, RecommenderType>
                  pageContext =
                      PageContext.create(
                          callable, LIST_RECOMMENDERS_PAGE_STR_DESC, request, context);
              return ListRecommendersPagedResponse.createAsync(pageContext, futureResponse);
            }
          };

  private static final PagedListResponseFactory<
          ListInsightTypesRequest, ListInsightTypesResponse, ListInsightTypesPagedResponse>
      LIST_INSIGHT_TYPES_PAGE_STR_FACT =
          new PagedListResponseFactory<
              ListInsightTypesRequest, ListInsightTypesResponse, ListInsightTypesPagedResponse>() {
            @Override
            public ApiFuture<ListInsightTypesPagedResponse> getFuturePagedResponse(
                UnaryCallable<ListInsightTypesRequest, ListInsightTypesResponse> callable,
                ListInsightTypesRequest request,
                ApiCallContext context,
                ApiFuture<ListInsightTypesResponse> futureResponse) {
              PageContext<ListInsightTypesRequest, ListInsightTypesResponse, InsightType>
                  pageContext =
                      PageContext.create(
                          callable, LIST_INSIGHT_TYPES_PAGE_STR_DESC, request, context);
              return ListInsightTypesPagedResponse.createAsync(pageContext, futureResponse);
            }
          };

  /** Returns the object with the settings used for calls to listInsights. */
  public PagedCallSettings<ListInsightsRequest, ListInsightsResponse, ListInsightsPagedResponse>
      listInsightsSettings() {
    return listInsightsSettings;
  }

  /** Returns the object with the settings used for calls to getInsight. */
  public UnaryCallSettings<GetInsightRequest, Insight> getInsightSettings() {
    return getInsightSettings;
  }

  /** Returns the object with the settings used for calls to markInsightAccepted. */
  public UnaryCallSettings<MarkInsightAcceptedRequest, Insight> markInsightAcceptedSettings() {
    return markInsightAcceptedSettings;
  }

  /** Returns the object with the settings used for calls to listRecommendations. */
  public PagedCallSettings<
          ListRecommendationsRequest, ListRecommendationsResponse, ListRecommendationsPagedResponse>
      listRecommendationsSettings() {
    return listRecommendationsSettings;
  }

  /** Returns the object with the settings used for calls to getRecommendation. */
  public UnaryCallSettings<GetRecommendationRequest, Recommendation> getRecommendationSettings() {
    return getRecommendationSettings;
  }

  /** Returns the object with the settings used for calls to markRecommendationClaimed. */
  public UnaryCallSettings<MarkRecommendationClaimedRequest, Recommendation>
      markRecommendationClaimedSettings() {
    return markRecommendationClaimedSettings;
  }

  /** Returns the object with the settings used for calls to markRecommendationSucceeded. */
  public UnaryCallSettings<MarkRecommendationSucceededRequest, Recommendation>
      markRecommendationSucceededSettings() {
    return markRecommendationSucceededSettings;
  }

  /** Returns the object with the settings used for calls to markRecommendationFailed. */
  public UnaryCallSettings<MarkRecommendationFailedRequest, Recommendation>
      markRecommendationFailedSettings() {
    return markRecommendationFailedSettings;
  }

  /** Returns the object with the settings used for calls to getRecommenderConfig. */
  public UnaryCallSettings<GetRecommenderConfigRequest, RecommenderConfig>
      getRecommenderConfigSettings() {
    return getRecommenderConfigSettings;
  }

  /** Returns the object with the settings used for calls to updateRecommenderConfig. */
  public UnaryCallSettings<UpdateRecommenderConfigRequest, RecommenderConfig>
      updateRecommenderConfigSettings() {
    return updateRecommenderConfigSettings;
  }

  /** Returns the object with the settings used for calls to getInsightTypeConfig. */
  public UnaryCallSettings<GetInsightTypeConfigRequest, InsightTypeConfig>
      getInsightTypeConfigSettings() {
    return getInsightTypeConfigSettings;
  }

  /** Returns the object with the settings used for calls to updateInsightTypeConfig. */
  public UnaryCallSettings<UpdateInsightTypeConfigRequest, InsightTypeConfig>
      updateInsightTypeConfigSettings() {
    return updateInsightTypeConfigSettings;
  }

  /** Returns the object with the settings used for calls to listRecommenders. */
  public PagedCallSettings<
          ListRecommendersRequest, ListRecommendersResponse, ListRecommendersPagedResponse>
      listRecommendersSettings() {
    return listRecommendersSettings;
  }

  /** Returns the object with the settings used for calls to listInsightTypes. */
  public PagedCallSettings<
          ListInsightTypesRequest, ListInsightTypesResponse, ListInsightTypesPagedResponse>
      listInsightTypesSettings() {
    return listInsightTypesSettings;
  }

  public RecommenderStub createStub() throws IOException {
    if (getTransportChannelProvider()
        .getTransportName()
        .equals(GrpcTransportChannel.getGrpcTransportName())) {
      return GrpcRecommenderStub.create(this);
    }
    if (getTransportChannelProvider()
        .getTransportName()
        .equals(HttpJsonTransportChannel.getHttpJsonTransportName())) {
      return HttpJsonRecommenderStub.create(this);
    }
    throw new UnsupportedOperationException(
        String.format(
            "Transport not supported: %s", getTransportChannelProvider().getTransportName()));
  }

  /** Returns the default service name. */
  @Override
  public String getServiceName() {
    return "recommender";
  }

  /** Returns a builder for the default ExecutorProvider for this service. */
  public static InstantiatingExecutorProvider.Builder defaultExecutorProviderBuilder() {
    return InstantiatingExecutorProvider.newBuilder();
  }

  /** Returns the default service endpoint. */
  @ObsoleteApi("Use getEndpoint() instead")
  public static String getDefaultEndpoint() {
    return "recommender.googleapis.com:443";
  }

  /** Returns the default mTLS service endpoint. */
  public static String getDefaultMtlsEndpoint() {
    return "recommender.mtls.googleapis.com:443";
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
            "gapic", GaxProperties.getLibraryVersion(RecommenderStubSettings.class))
        .setTransportToken(
            GaxGrpcProperties.getGrpcTokenName(), GaxGrpcProperties.getGrpcVersion());
  }

  public static ApiClientHeaderProvider.Builder defaultHttpJsonApiClientHeaderProviderBuilder() {
    return ApiClientHeaderProvider.newBuilder()
        .setGeneratedLibToken(
            "gapic", GaxProperties.getLibraryVersion(RecommenderStubSettings.class))
        .setTransportToken(
            GaxHttpJsonProperties.getHttpJsonTokenName(),
            GaxHttpJsonProperties.getHttpJsonVersion());
  }

  public static ApiClientHeaderProvider.Builder defaultApiClientHeaderProviderBuilder() {
    return RecommenderStubSettings.defaultGrpcApiClientHeaderProviderBuilder();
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

  protected RecommenderStubSettings(Builder settingsBuilder) throws IOException {
    super(settingsBuilder);

    listInsightsSettings = settingsBuilder.listInsightsSettings().build();
    getInsightSettings = settingsBuilder.getInsightSettings().build();
    markInsightAcceptedSettings = settingsBuilder.markInsightAcceptedSettings().build();
    listRecommendationsSettings = settingsBuilder.listRecommendationsSettings().build();
    getRecommendationSettings = settingsBuilder.getRecommendationSettings().build();
    markRecommendationClaimedSettings = settingsBuilder.markRecommendationClaimedSettings().build();
    markRecommendationSucceededSettings =
        settingsBuilder.markRecommendationSucceededSettings().build();
    markRecommendationFailedSettings = settingsBuilder.markRecommendationFailedSettings().build();
    getRecommenderConfigSettings = settingsBuilder.getRecommenderConfigSettings().build();
    updateRecommenderConfigSettings = settingsBuilder.updateRecommenderConfigSettings().build();
    getInsightTypeConfigSettings = settingsBuilder.getInsightTypeConfigSettings().build();
    updateInsightTypeConfigSettings = settingsBuilder.updateInsightTypeConfigSettings().build();
    listRecommendersSettings = settingsBuilder.listRecommendersSettings().build();
    listInsightTypesSettings = settingsBuilder.listInsightTypesSettings().build();
  }

  @Override
  protected LibraryMetadata getLibraryMetadata() {
    return LibraryMetadata.newBuilder()
        .setArtifactName("com.google.cloud:google-cloud-recommender")
        .setRepository("googleapis/google-cloud-java")
        .setVersion(Version.VERSION)
        .build();
  }

  /** Builder for RecommenderStubSettings. */
  public static class Builder extends StubSettings.Builder<RecommenderStubSettings, Builder> {
    private final ImmutableList<UnaryCallSettings.Builder<?, ?>> unaryMethodSettingsBuilders;
    private final PagedCallSettings.Builder<
            ListInsightsRequest, ListInsightsResponse, ListInsightsPagedResponse>
        listInsightsSettings;
    private final UnaryCallSettings.Builder<GetInsightRequest, Insight> getInsightSettings;
    private final UnaryCallSettings.Builder<MarkInsightAcceptedRequest, Insight>
        markInsightAcceptedSettings;
    private final PagedCallSettings.Builder<
            ListRecommendationsRequest,
            ListRecommendationsResponse,
            ListRecommendationsPagedResponse>
        listRecommendationsSettings;
    private final UnaryCallSettings.Builder<GetRecommendationRequest, Recommendation>
        getRecommendationSettings;
    private final UnaryCallSettings.Builder<MarkRecommendationClaimedRequest, Recommendation>
        markRecommendationClaimedSettings;
    private final UnaryCallSettings.Builder<MarkRecommendationSucceededRequest, Recommendation>
        markRecommendationSucceededSettings;
    private final UnaryCallSettings.Builder<MarkRecommendationFailedRequest, Recommendation>
        markRecommendationFailedSettings;
    private final UnaryCallSettings.Builder<GetRecommenderConfigRequest, RecommenderConfig>
        getRecommenderConfigSettings;
    private final UnaryCallSettings.Builder<UpdateRecommenderConfigRequest, RecommenderConfig>
        updateRecommenderConfigSettings;
    private final UnaryCallSettings.Builder<GetInsightTypeConfigRequest, InsightTypeConfig>
        getInsightTypeConfigSettings;
    private final UnaryCallSettings.Builder<UpdateInsightTypeConfigRequest, InsightTypeConfig>
        updateInsightTypeConfigSettings;
    private final PagedCallSettings.Builder<
            ListRecommendersRequest, ListRecommendersResponse, ListRecommendersPagedResponse>
        listRecommendersSettings;
    private final PagedCallSettings.Builder<
            ListInsightTypesRequest, ListInsightTypesResponse, ListInsightTypesPagedResponse>
        listInsightTypesSettings;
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
          "no_retry_1_codes", ImmutableSet.copyOf(Lists.<StatusCode.Code>newArrayList()));
      definitions.put("no_retry_codes", ImmutableSet.copyOf(Lists.<StatusCode.Code>newArrayList()));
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
              .setInitialRpcTimeoutDuration(Duration.ofMillis(60000L))
              .setRpcTimeoutMultiplier(1.0)
              .setMaxRpcTimeoutDuration(Duration.ofMillis(60000L))
              .setTotalTimeoutDuration(Duration.ofMillis(60000L))
              .build();
      definitions.put("no_retry_1_params", settings);
      settings = RetrySettings.newBuilder().setRpcTimeoutMultiplier(1.0).build();
      definitions.put("no_retry_params", settings);
      RETRY_PARAM_DEFINITIONS = definitions.build();
    }

    protected Builder() {
      this(((ClientContext) null));
    }

    protected Builder(@Nullable ClientContext clientContext) {
      super(clientContext);

      listInsightsSettings = PagedCallSettings.newBuilder(LIST_INSIGHTS_PAGE_STR_FACT);
      getInsightSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      markInsightAcceptedSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      listRecommendationsSettings =
          PagedCallSettings.newBuilder(LIST_RECOMMENDATIONS_PAGE_STR_FACT);
      getRecommendationSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      markRecommendationClaimedSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      markRecommendationSucceededSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      markRecommendationFailedSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      getRecommenderConfigSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      updateRecommenderConfigSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      getInsightTypeConfigSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      updateInsightTypeConfigSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      listRecommendersSettings = PagedCallSettings.newBuilder(LIST_RECOMMENDERS_PAGE_STR_FACT);
      listInsightTypesSettings = PagedCallSettings.newBuilder(LIST_INSIGHT_TYPES_PAGE_STR_FACT);

      unaryMethodSettingsBuilders =
          ImmutableList.<UnaryCallSettings.Builder<?, ?>>of(
              listInsightsSettings,
              getInsightSettings,
              markInsightAcceptedSettings,
              listRecommendationsSettings,
              getRecommendationSettings,
              markRecommendationClaimedSettings,
              markRecommendationSucceededSettings,
              markRecommendationFailedSettings,
              getRecommenderConfigSettings,
              updateRecommenderConfigSettings,
              getInsightTypeConfigSettings,
              updateInsightTypeConfigSettings,
              listRecommendersSettings,
              listInsightTypesSettings);
      initDefaults(this);
    }

    protected Builder(RecommenderStubSettings settings) {
      super(settings);

      listInsightsSettings = settings.listInsightsSettings.toBuilder();
      getInsightSettings = settings.getInsightSettings.toBuilder();
      markInsightAcceptedSettings = settings.markInsightAcceptedSettings.toBuilder();
      listRecommendationsSettings = settings.listRecommendationsSettings.toBuilder();
      getRecommendationSettings = settings.getRecommendationSettings.toBuilder();
      markRecommendationClaimedSettings = settings.markRecommendationClaimedSettings.toBuilder();
      markRecommendationSucceededSettings =
          settings.markRecommendationSucceededSettings.toBuilder();
      markRecommendationFailedSettings = settings.markRecommendationFailedSettings.toBuilder();
      getRecommenderConfigSettings = settings.getRecommenderConfigSettings.toBuilder();
      updateRecommenderConfigSettings = settings.updateRecommenderConfigSettings.toBuilder();
      getInsightTypeConfigSettings = settings.getInsightTypeConfigSettings.toBuilder();
      updateInsightTypeConfigSettings = settings.updateInsightTypeConfigSettings.toBuilder();
      listRecommendersSettings = settings.listRecommendersSettings.toBuilder();
      listInsightTypesSettings = settings.listInsightTypesSettings.toBuilder();

      unaryMethodSettingsBuilders =
          ImmutableList.<UnaryCallSettings.Builder<?, ?>>of(
              listInsightsSettings,
              getInsightSettings,
              markInsightAcceptedSettings,
              listRecommendationsSettings,
              getRecommendationSettings,
              markRecommendationClaimedSettings,
              markRecommendationSucceededSettings,
              markRecommendationFailedSettings,
              getRecommenderConfigSettings,
              updateRecommenderConfigSettings,
              getInsightTypeConfigSettings,
              updateInsightTypeConfigSettings,
              listRecommendersSettings,
              listInsightTypesSettings);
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
          .listInsightsSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_0_params"));

      builder
          .getInsightSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_0_params"));

      builder
          .markInsightAcceptedSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_1_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_1_params"));

      builder
          .listRecommendationsSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_0_params"));

      builder
          .getRecommendationSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_0_params"));

      builder
          .markRecommendationClaimedSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_1_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_1_params"));

      builder
          .markRecommendationSucceededSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_1_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_1_params"));

      builder
          .markRecommendationFailedSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_1_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_1_params"));

      builder
          .getRecommenderConfigSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .updateRecommenderConfigSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .getInsightTypeConfigSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .updateInsightTypeConfigSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .listRecommendersSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .listInsightTypesSettings()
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

    /** Returns the builder for the settings used for calls to listInsights. */
    public PagedCallSettings.Builder<
            ListInsightsRequest, ListInsightsResponse, ListInsightsPagedResponse>
        listInsightsSettings() {
      return listInsightsSettings;
    }

    /** Returns the builder for the settings used for calls to getInsight. */
    public UnaryCallSettings.Builder<GetInsightRequest, Insight> getInsightSettings() {
      return getInsightSettings;
    }

    /** Returns the builder for the settings used for calls to markInsightAccepted. */
    public UnaryCallSettings.Builder<MarkInsightAcceptedRequest, Insight>
        markInsightAcceptedSettings() {
      return markInsightAcceptedSettings;
    }

    /** Returns the builder for the settings used for calls to listRecommendations. */
    public PagedCallSettings.Builder<
            ListRecommendationsRequest,
            ListRecommendationsResponse,
            ListRecommendationsPagedResponse>
        listRecommendationsSettings() {
      return listRecommendationsSettings;
    }

    /** Returns the builder for the settings used for calls to getRecommendation. */
    public UnaryCallSettings.Builder<GetRecommendationRequest, Recommendation>
        getRecommendationSettings() {
      return getRecommendationSettings;
    }

    /** Returns the builder for the settings used for calls to markRecommendationClaimed. */
    public UnaryCallSettings.Builder<MarkRecommendationClaimedRequest, Recommendation>
        markRecommendationClaimedSettings() {
      return markRecommendationClaimedSettings;
    }

    /** Returns the builder for the settings used for calls to markRecommendationSucceeded. */
    public UnaryCallSettings.Builder<MarkRecommendationSucceededRequest, Recommendation>
        markRecommendationSucceededSettings() {
      return markRecommendationSucceededSettings;
    }

    /** Returns the builder for the settings used for calls to markRecommendationFailed. */
    public UnaryCallSettings.Builder<MarkRecommendationFailedRequest, Recommendation>
        markRecommendationFailedSettings() {
      return markRecommendationFailedSettings;
    }

    /** Returns the builder for the settings used for calls to getRecommenderConfig. */
    public UnaryCallSettings.Builder<GetRecommenderConfigRequest, RecommenderConfig>
        getRecommenderConfigSettings() {
      return getRecommenderConfigSettings;
    }

    /** Returns the builder for the settings used for calls to updateRecommenderConfig. */
    public UnaryCallSettings.Builder<UpdateRecommenderConfigRequest, RecommenderConfig>
        updateRecommenderConfigSettings() {
      return updateRecommenderConfigSettings;
    }

    /** Returns the builder for the settings used for calls to getInsightTypeConfig. */
    public UnaryCallSettings.Builder<GetInsightTypeConfigRequest, InsightTypeConfig>
        getInsightTypeConfigSettings() {
      return getInsightTypeConfigSettings;
    }

    /** Returns the builder for the settings used for calls to updateInsightTypeConfig. */
    public UnaryCallSettings.Builder<UpdateInsightTypeConfigRequest, InsightTypeConfig>
        updateInsightTypeConfigSettings() {
      return updateInsightTypeConfigSettings;
    }

    /** Returns the builder for the settings used for calls to listRecommenders. */
    public PagedCallSettings.Builder<
            ListRecommendersRequest, ListRecommendersResponse, ListRecommendersPagedResponse>
        listRecommendersSettings() {
      return listRecommendersSettings;
    }

    /** Returns the builder for the settings used for calls to listInsightTypes. */
    public PagedCallSettings.Builder<
            ListInsightTypesRequest, ListInsightTypesResponse, ListInsightTypesPagedResponse>
        listInsightTypesSettings() {
      return listInsightTypesSettings;
    }

    @Override
    public RecommenderStubSettings build() throws IOException {
      return new RecommenderStubSettings(this);
    }
  }
}

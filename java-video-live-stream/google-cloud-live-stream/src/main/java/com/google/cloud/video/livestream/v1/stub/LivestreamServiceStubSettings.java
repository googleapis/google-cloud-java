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

package com.google.cloud.video.livestream.v1.stub;

import static com.google.cloud.video.livestream.v1.LivestreamServiceClient.ListAssetsPagedResponse;
import static com.google.cloud.video.livestream.v1.LivestreamServiceClient.ListChannelsPagedResponse;
import static com.google.cloud.video.livestream.v1.LivestreamServiceClient.ListClipsPagedResponse;
import static com.google.cloud.video.livestream.v1.LivestreamServiceClient.ListDvrSessionsPagedResponse;
import static com.google.cloud.video.livestream.v1.LivestreamServiceClient.ListEventsPagedResponse;
import static com.google.cloud.video.livestream.v1.LivestreamServiceClient.ListInputsPagedResponse;
import static com.google.cloud.video.livestream.v1.LivestreamServiceClient.ListLocationsPagedResponse;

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
import com.google.api.gax.grpc.ProtoOperationTransformers;
import com.google.api.gax.httpjson.GaxHttpJsonProperties;
import com.google.api.gax.httpjson.HttpJsonTransportChannel;
import com.google.api.gax.httpjson.InstantiatingHttpJsonChannelProvider;
import com.google.api.gax.longrunning.OperationSnapshot;
import com.google.api.gax.longrunning.OperationTimedPollAlgorithm;
import com.google.api.gax.retrying.RetrySettings;
import com.google.api.gax.rpc.ApiCallContext;
import com.google.api.gax.rpc.ApiClientHeaderProvider;
import com.google.api.gax.rpc.ClientContext;
import com.google.api.gax.rpc.LibraryMetadata;
import com.google.api.gax.rpc.OperationCallSettings;
import com.google.api.gax.rpc.PageContext;
import com.google.api.gax.rpc.PagedCallSettings;
import com.google.api.gax.rpc.PagedListDescriptor;
import com.google.api.gax.rpc.PagedListResponseFactory;
import com.google.api.gax.rpc.StatusCode;
import com.google.api.gax.rpc.StubSettings;
import com.google.api.gax.rpc.TransportChannelProvider;
import com.google.api.gax.rpc.UnaryCallSettings;
import com.google.api.gax.rpc.UnaryCallable;
import com.google.cloud.location.GetLocationRequest;
import com.google.cloud.location.ListLocationsRequest;
import com.google.cloud.location.ListLocationsResponse;
import com.google.cloud.location.Location;
import com.google.cloud.video.livestream.v1.Asset;
import com.google.cloud.video.livestream.v1.Channel;
import com.google.cloud.video.livestream.v1.ChannelOperationResponse;
import com.google.cloud.video.livestream.v1.Clip;
import com.google.cloud.video.livestream.v1.CreateAssetRequest;
import com.google.cloud.video.livestream.v1.CreateChannelRequest;
import com.google.cloud.video.livestream.v1.CreateClipRequest;
import com.google.cloud.video.livestream.v1.CreateDvrSessionRequest;
import com.google.cloud.video.livestream.v1.CreateEventRequest;
import com.google.cloud.video.livestream.v1.CreateInputRequest;
import com.google.cloud.video.livestream.v1.DeleteAssetRequest;
import com.google.cloud.video.livestream.v1.DeleteChannelRequest;
import com.google.cloud.video.livestream.v1.DeleteClipRequest;
import com.google.cloud.video.livestream.v1.DeleteDvrSessionRequest;
import com.google.cloud.video.livestream.v1.DeleteEventRequest;
import com.google.cloud.video.livestream.v1.DeleteInputRequest;
import com.google.cloud.video.livestream.v1.DvrSession;
import com.google.cloud.video.livestream.v1.Event;
import com.google.cloud.video.livestream.v1.GetAssetRequest;
import com.google.cloud.video.livestream.v1.GetChannelRequest;
import com.google.cloud.video.livestream.v1.GetClipRequest;
import com.google.cloud.video.livestream.v1.GetDvrSessionRequest;
import com.google.cloud.video.livestream.v1.GetEventRequest;
import com.google.cloud.video.livestream.v1.GetInputRequest;
import com.google.cloud.video.livestream.v1.GetPoolRequest;
import com.google.cloud.video.livestream.v1.Input;
import com.google.cloud.video.livestream.v1.ListAssetsRequest;
import com.google.cloud.video.livestream.v1.ListAssetsResponse;
import com.google.cloud.video.livestream.v1.ListChannelsRequest;
import com.google.cloud.video.livestream.v1.ListChannelsResponse;
import com.google.cloud.video.livestream.v1.ListClipsRequest;
import com.google.cloud.video.livestream.v1.ListClipsResponse;
import com.google.cloud.video.livestream.v1.ListDvrSessionsRequest;
import com.google.cloud.video.livestream.v1.ListDvrSessionsResponse;
import com.google.cloud.video.livestream.v1.ListEventsRequest;
import com.google.cloud.video.livestream.v1.ListEventsResponse;
import com.google.cloud.video.livestream.v1.ListInputsRequest;
import com.google.cloud.video.livestream.v1.ListInputsResponse;
import com.google.cloud.video.livestream.v1.OperationMetadata;
import com.google.cloud.video.livestream.v1.Pool;
import com.google.cloud.video.livestream.v1.PreviewInputRequest;
import com.google.cloud.video.livestream.v1.PreviewInputResponse;
import com.google.cloud.video.livestream.v1.StartChannelRequest;
import com.google.cloud.video.livestream.v1.StartDistributionRequest;
import com.google.cloud.video.livestream.v1.StopChannelRequest;
import com.google.cloud.video.livestream.v1.StopDistributionRequest;
import com.google.cloud.video.livestream.v1.UpdateChannelRequest;
import com.google.cloud.video.livestream.v1.UpdateDvrSessionRequest;
import com.google.cloud.video.livestream.v1.UpdateInputRequest;
import com.google.cloud.video.livestream.v1.UpdatePoolRequest;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Lists;
import com.google.longrunning.Operation;
import com.google.protobuf.Empty;
import java.io.IOException;
import java.time.Duration;
import java.util.List;
import javax.annotation.Generated;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

// AUTO-GENERATED DOCUMENTATION AND CLASS.
/**
 * Settings class to configure an instance of {@link LivestreamServiceStub}.
 *
 * <p>The default instance has everything set to sensible defaults:
 *
 * <ul>
 *   <li>The default service address (livestream.googleapis.com) and default port (443) are used.
 *   <li>Credentials are acquired automatically through Application Default Credentials.
 *   <li>Retries are configured for idempotent methods but not for non-idempotent methods.
 * </ul>
 *
 * <p>The builder of this class is recursive, so contained classes are themselves builders. When
 * build() is called, the tree of builders is called to create the complete settings object.
 *
 * <p>For example, to set the <a
 * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.retrying.RetrySettings">RetrySettings</a>
 * of getChannel:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * LivestreamServiceStubSettings.Builder livestreamServiceSettingsBuilder =
 *     LivestreamServiceStubSettings.newBuilder();
 * livestreamServiceSettingsBuilder
 *     .getChannelSettings()
 *     .setRetrySettings(
 *         livestreamServiceSettingsBuilder
 *             .getChannelSettings()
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
 * LivestreamServiceStubSettings livestreamServiceSettings =
 *     livestreamServiceSettingsBuilder.build();
 * }</pre>
 *
 * <p>Please refer to the <a href="https://docs.cloud.google.com/java/docs/client-retries">Client
 * Side Retry Guide</a> for additional support in setting retries.
 *
 * <p>To configure the <a
 * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.retrying.RetrySettings">RetrySettings</a>
 * of a Long Running Operation method, create an <a
 * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationTimedPollAlgorithm">OperationTimedPollAlgorithm</a>
 * object and update the RPC's polling algorithm. For example, to configure the RetrySettings for
 * createChannel:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * LivestreamServiceStubSettings.Builder livestreamServiceSettingsBuilder =
 *     LivestreamServiceStubSettings.newBuilder();
 * TimedRetryAlgorithm timedRetryAlgorithm =
 *     OperationalTimedPollAlgorithm.create(
 *         RetrySettings.newBuilder()
 *             .setInitialRetryDelayDuration(Duration.ofMillis(500))
 *             .setRetryDelayMultiplier(1.5)
 *             .setMaxRetryDelayDuration(Duration.ofMillis(5000))
 *             .setTotalTimeoutDuration(Duration.ofHours(24))
 *             .build());
 * livestreamServiceSettingsBuilder
 *     .createClusterOperationSettings()
 *     .setPollingAlgorithm(timedRetryAlgorithm)
 *     .build();
 * }</pre>
 */
@NullMarked
@Generated("by gapic-generator-java")
@SuppressWarnings("CanonicalDuration")
public class LivestreamServiceStubSettings extends StubSettings<LivestreamServiceStubSettings> {
  /** The default scopes of the service. */
  private static final ImmutableList<String> DEFAULT_SERVICE_SCOPES =
      ImmutableList.<String>builder().add("https://www.googleapis.com/auth/cloud-platform").build();

  private final UnaryCallSettings<CreateChannelRequest, Operation> createChannelSettings;
  private final OperationCallSettings<CreateChannelRequest, Channel, OperationMetadata>
      createChannelOperationSettings;
  private final PagedCallSettings<
          ListChannelsRequest, ListChannelsResponse, ListChannelsPagedResponse>
      listChannelsSettings;
  private final UnaryCallSettings<GetChannelRequest, Channel> getChannelSettings;
  private final UnaryCallSettings<DeleteChannelRequest, Operation> deleteChannelSettings;
  private final OperationCallSettings<DeleteChannelRequest, Empty, OperationMetadata>
      deleteChannelOperationSettings;
  private final UnaryCallSettings<UpdateChannelRequest, Operation> updateChannelSettings;
  private final OperationCallSettings<UpdateChannelRequest, Channel, OperationMetadata>
      updateChannelOperationSettings;
  private final UnaryCallSettings<StartChannelRequest, Operation> startChannelSettings;
  private final OperationCallSettings<
          StartChannelRequest, ChannelOperationResponse, OperationMetadata>
      startChannelOperationSettings;
  private final UnaryCallSettings<StopChannelRequest, Operation> stopChannelSettings;
  private final OperationCallSettings<
          StopChannelRequest, ChannelOperationResponse, OperationMetadata>
      stopChannelOperationSettings;
  private final UnaryCallSettings<StartDistributionRequest, Operation> startDistributionSettings;
  private final OperationCallSettings<
          StartDistributionRequest, ChannelOperationResponse, OperationMetadata>
      startDistributionOperationSettings;
  private final UnaryCallSettings<StopDistributionRequest, Operation> stopDistributionSettings;
  private final OperationCallSettings<
          StopDistributionRequest, ChannelOperationResponse, OperationMetadata>
      stopDistributionOperationSettings;
  private final UnaryCallSettings<CreateInputRequest, Operation> createInputSettings;
  private final OperationCallSettings<CreateInputRequest, Input, OperationMetadata>
      createInputOperationSettings;
  private final PagedCallSettings<ListInputsRequest, ListInputsResponse, ListInputsPagedResponse>
      listInputsSettings;
  private final UnaryCallSettings<GetInputRequest, Input> getInputSettings;
  private final UnaryCallSettings<DeleteInputRequest, Operation> deleteInputSettings;
  private final OperationCallSettings<DeleteInputRequest, Empty, OperationMetadata>
      deleteInputOperationSettings;
  private final UnaryCallSettings<UpdateInputRequest, Operation> updateInputSettings;
  private final OperationCallSettings<UpdateInputRequest, Input, OperationMetadata>
      updateInputOperationSettings;
  private final UnaryCallSettings<PreviewInputRequest, PreviewInputResponse> previewInputSettings;
  private final UnaryCallSettings<CreateEventRequest, Event> createEventSettings;
  private final PagedCallSettings<ListEventsRequest, ListEventsResponse, ListEventsPagedResponse>
      listEventsSettings;
  private final UnaryCallSettings<GetEventRequest, Event> getEventSettings;
  private final UnaryCallSettings<DeleteEventRequest, Empty> deleteEventSettings;
  private final PagedCallSettings<ListClipsRequest, ListClipsResponse, ListClipsPagedResponse>
      listClipsSettings;
  private final UnaryCallSettings<GetClipRequest, Clip> getClipSettings;
  private final UnaryCallSettings<CreateClipRequest, Operation> createClipSettings;
  private final OperationCallSettings<CreateClipRequest, Clip, OperationMetadata>
      createClipOperationSettings;
  private final UnaryCallSettings<DeleteClipRequest, Operation> deleteClipSettings;
  private final OperationCallSettings<DeleteClipRequest, Empty, OperationMetadata>
      deleteClipOperationSettings;
  private final UnaryCallSettings<CreateDvrSessionRequest, Operation> createDvrSessionSettings;
  private final OperationCallSettings<CreateDvrSessionRequest, DvrSession, OperationMetadata>
      createDvrSessionOperationSettings;
  private final PagedCallSettings<
          ListDvrSessionsRequest, ListDvrSessionsResponse, ListDvrSessionsPagedResponse>
      listDvrSessionsSettings;
  private final UnaryCallSettings<GetDvrSessionRequest, DvrSession> getDvrSessionSettings;
  private final UnaryCallSettings<DeleteDvrSessionRequest, Operation> deleteDvrSessionSettings;
  private final OperationCallSettings<DeleteDvrSessionRequest, Empty, OperationMetadata>
      deleteDvrSessionOperationSettings;
  private final UnaryCallSettings<UpdateDvrSessionRequest, Operation> updateDvrSessionSettings;
  private final OperationCallSettings<UpdateDvrSessionRequest, DvrSession, OperationMetadata>
      updateDvrSessionOperationSettings;
  private final UnaryCallSettings<CreateAssetRequest, Operation> createAssetSettings;
  private final OperationCallSettings<CreateAssetRequest, Asset, OperationMetadata>
      createAssetOperationSettings;
  private final UnaryCallSettings<DeleteAssetRequest, Operation> deleteAssetSettings;
  private final OperationCallSettings<DeleteAssetRequest, Empty, OperationMetadata>
      deleteAssetOperationSettings;
  private final UnaryCallSettings<GetAssetRequest, Asset> getAssetSettings;
  private final PagedCallSettings<ListAssetsRequest, ListAssetsResponse, ListAssetsPagedResponse>
      listAssetsSettings;
  private final UnaryCallSettings<GetPoolRequest, Pool> getPoolSettings;
  private final UnaryCallSettings<UpdatePoolRequest, Operation> updatePoolSettings;
  private final OperationCallSettings<UpdatePoolRequest, Pool, OperationMetadata>
      updatePoolOperationSettings;
  private final PagedCallSettings<
          ListLocationsRequest, ListLocationsResponse, ListLocationsPagedResponse>
      listLocationsSettings;
  private final UnaryCallSettings<GetLocationRequest, Location> getLocationSettings;

  private static final PagedListDescriptor<ListChannelsRequest, ListChannelsResponse, Channel>
      LIST_CHANNELS_PAGE_STR_DESC =
          new PagedListDescriptor<ListChannelsRequest, ListChannelsResponse, Channel>() {
            @Override
            public String emptyToken() {
              return "";
            }

            @Override
            public ListChannelsRequest injectToken(ListChannelsRequest payload, String token) {
              return ListChannelsRequest.newBuilder(payload).setPageToken(token).build();
            }

            @Override
            public ListChannelsRequest injectPageSize(ListChannelsRequest payload, int pageSize) {
              return ListChannelsRequest.newBuilder(payload).setPageSize(pageSize).build();
            }

            @Override
            public Integer extractPageSize(ListChannelsRequest payload) {
              return payload.getPageSize();
            }

            @Override
            public String extractNextToken(ListChannelsResponse payload) {
              return payload.getNextPageToken();
            }

            @Override
            public Iterable<Channel> extractResources(ListChannelsResponse payload) {
              return payload.getChannelsList();
            }
          };

  private static final PagedListDescriptor<ListInputsRequest, ListInputsResponse, Input>
      LIST_INPUTS_PAGE_STR_DESC =
          new PagedListDescriptor<ListInputsRequest, ListInputsResponse, Input>() {
            @Override
            public String emptyToken() {
              return "";
            }

            @Override
            public ListInputsRequest injectToken(ListInputsRequest payload, String token) {
              return ListInputsRequest.newBuilder(payload).setPageToken(token).build();
            }

            @Override
            public ListInputsRequest injectPageSize(ListInputsRequest payload, int pageSize) {
              return ListInputsRequest.newBuilder(payload).setPageSize(pageSize).build();
            }

            @Override
            public Integer extractPageSize(ListInputsRequest payload) {
              return payload.getPageSize();
            }

            @Override
            public String extractNextToken(ListInputsResponse payload) {
              return payload.getNextPageToken();
            }

            @Override
            public Iterable<Input> extractResources(ListInputsResponse payload) {
              return payload.getInputsList();
            }
          };

  private static final PagedListDescriptor<ListEventsRequest, ListEventsResponse, Event>
      LIST_EVENTS_PAGE_STR_DESC =
          new PagedListDescriptor<ListEventsRequest, ListEventsResponse, Event>() {
            @Override
            public String emptyToken() {
              return "";
            }

            @Override
            public ListEventsRequest injectToken(ListEventsRequest payload, String token) {
              return ListEventsRequest.newBuilder(payload).setPageToken(token).build();
            }

            @Override
            public ListEventsRequest injectPageSize(ListEventsRequest payload, int pageSize) {
              return ListEventsRequest.newBuilder(payload).setPageSize(pageSize).build();
            }

            @Override
            public Integer extractPageSize(ListEventsRequest payload) {
              return payload.getPageSize();
            }

            @Override
            public String extractNextToken(ListEventsResponse payload) {
              return payload.getNextPageToken();
            }

            @Override
            public Iterable<Event> extractResources(ListEventsResponse payload) {
              return payload.getEventsList();
            }
          };

  private static final PagedListDescriptor<ListClipsRequest, ListClipsResponse, Clip>
      LIST_CLIPS_PAGE_STR_DESC =
          new PagedListDescriptor<ListClipsRequest, ListClipsResponse, Clip>() {
            @Override
            public String emptyToken() {
              return "";
            }

            @Override
            public ListClipsRequest injectToken(ListClipsRequest payload, String token) {
              return ListClipsRequest.newBuilder(payload).setPageToken(token).build();
            }

            @Override
            public ListClipsRequest injectPageSize(ListClipsRequest payload, int pageSize) {
              return ListClipsRequest.newBuilder(payload).setPageSize(pageSize).build();
            }

            @Override
            public Integer extractPageSize(ListClipsRequest payload) {
              return payload.getPageSize();
            }

            @Override
            public String extractNextToken(ListClipsResponse payload) {
              return payload.getNextPageToken();
            }

            @Override
            public Iterable<Clip> extractResources(ListClipsResponse payload) {
              return payload.getClipsList();
            }
          };

  private static final PagedListDescriptor<
          ListDvrSessionsRequest, ListDvrSessionsResponse, DvrSession>
      LIST_DVR_SESSIONS_PAGE_STR_DESC =
          new PagedListDescriptor<ListDvrSessionsRequest, ListDvrSessionsResponse, DvrSession>() {
            @Override
            public String emptyToken() {
              return "";
            }

            @Override
            public ListDvrSessionsRequest injectToken(
                ListDvrSessionsRequest payload, String token) {
              return ListDvrSessionsRequest.newBuilder(payload).setPageToken(token).build();
            }

            @Override
            public ListDvrSessionsRequest injectPageSize(
                ListDvrSessionsRequest payload, int pageSize) {
              return ListDvrSessionsRequest.newBuilder(payload).setPageSize(pageSize).build();
            }

            @Override
            public Integer extractPageSize(ListDvrSessionsRequest payload) {
              return payload.getPageSize();
            }

            @Override
            public String extractNextToken(ListDvrSessionsResponse payload) {
              return payload.getNextPageToken();
            }

            @Override
            public Iterable<DvrSession> extractResources(ListDvrSessionsResponse payload) {
              return payload.getDvrSessionsList();
            }
          };

  private static final PagedListDescriptor<ListAssetsRequest, ListAssetsResponse, Asset>
      LIST_ASSETS_PAGE_STR_DESC =
          new PagedListDescriptor<ListAssetsRequest, ListAssetsResponse, Asset>() {
            @Override
            public String emptyToken() {
              return "";
            }

            @Override
            public ListAssetsRequest injectToken(ListAssetsRequest payload, String token) {
              return ListAssetsRequest.newBuilder(payload).setPageToken(token).build();
            }

            @Override
            public ListAssetsRequest injectPageSize(ListAssetsRequest payload, int pageSize) {
              return ListAssetsRequest.newBuilder(payload).setPageSize(pageSize).build();
            }

            @Override
            public Integer extractPageSize(ListAssetsRequest payload) {
              return payload.getPageSize();
            }

            @Override
            public String extractNextToken(ListAssetsResponse payload) {
              return payload.getNextPageToken();
            }

            @Override
            public Iterable<Asset> extractResources(ListAssetsResponse payload) {
              return payload.getAssetsList();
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
          ListChannelsRequest, ListChannelsResponse, ListChannelsPagedResponse>
      LIST_CHANNELS_PAGE_STR_FACT =
          new PagedListResponseFactory<
              ListChannelsRequest, ListChannelsResponse, ListChannelsPagedResponse>() {
            @Override
            public ApiFuture<ListChannelsPagedResponse> getFuturePagedResponse(
                UnaryCallable<ListChannelsRequest, ListChannelsResponse> callable,
                ListChannelsRequest request,
                ApiCallContext context,
                ApiFuture<ListChannelsResponse> futureResponse) {
              PageContext<ListChannelsRequest, ListChannelsResponse, Channel> pageContext =
                  PageContext.create(callable, LIST_CHANNELS_PAGE_STR_DESC, request, context);
              return ListChannelsPagedResponse.createAsync(pageContext, futureResponse);
            }
          };

  private static final PagedListResponseFactory<
          ListInputsRequest, ListInputsResponse, ListInputsPagedResponse>
      LIST_INPUTS_PAGE_STR_FACT =
          new PagedListResponseFactory<
              ListInputsRequest, ListInputsResponse, ListInputsPagedResponse>() {
            @Override
            public ApiFuture<ListInputsPagedResponse> getFuturePagedResponse(
                UnaryCallable<ListInputsRequest, ListInputsResponse> callable,
                ListInputsRequest request,
                ApiCallContext context,
                ApiFuture<ListInputsResponse> futureResponse) {
              PageContext<ListInputsRequest, ListInputsResponse, Input> pageContext =
                  PageContext.create(callable, LIST_INPUTS_PAGE_STR_DESC, request, context);
              return ListInputsPagedResponse.createAsync(pageContext, futureResponse);
            }
          };

  private static final PagedListResponseFactory<
          ListEventsRequest, ListEventsResponse, ListEventsPagedResponse>
      LIST_EVENTS_PAGE_STR_FACT =
          new PagedListResponseFactory<
              ListEventsRequest, ListEventsResponse, ListEventsPagedResponse>() {
            @Override
            public ApiFuture<ListEventsPagedResponse> getFuturePagedResponse(
                UnaryCallable<ListEventsRequest, ListEventsResponse> callable,
                ListEventsRequest request,
                ApiCallContext context,
                ApiFuture<ListEventsResponse> futureResponse) {
              PageContext<ListEventsRequest, ListEventsResponse, Event> pageContext =
                  PageContext.create(callable, LIST_EVENTS_PAGE_STR_DESC, request, context);
              return ListEventsPagedResponse.createAsync(pageContext, futureResponse);
            }
          };

  private static final PagedListResponseFactory<
          ListClipsRequest, ListClipsResponse, ListClipsPagedResponse>
      LIST_CLIPS_PAGE_STR_FACT =
          new PagedListResponseFactory<
              ListClipsRequest, ListClipsResponse, ListClipsPagedResponse>() {
            @Override
            public ApiFuture<ListClipsPagedResponse> getFuturePagedResponse(
                UnaryCallable<ListClipsRequest, ListClipsResponse> callable,
                ListClipsRequest request,
                ApiCallContext context,
                ApiFuture<ListClipsResponse> futureResponse) {
              PageContext<ListClipsRequest, ListClipsResponse, Clip> pageContext =
                  PageContext.create(callable, LIST_CLIPS_PAGE_STR_DESC, request, context);
              return ListClipsPagedResponse.createAsync(pageContext, futureResponse);
            }
          };

  private static final PagedListResponseFactory<
          ListDvrSessionsRequest, ListDvrSessionsResponse, ListDvrSessionsPagedResponse>
      LIST_DVR_SESSIONS_PAGE_STR_FACT =
          new PagedListResponseFactory<
              ListDvrSessionsRequest, ListDvrSessionsResponse, ListDvrSessionsPagedResponse>() {
            @Override
            public ApiFuture<ListDvrSessionsPagedResponse> getFuturePagedResponse(
                UnaryCallable<ListDvrSessionsRequest, ListDvrSessionsResponse> callable,
                ListDvrSessionsRequest request,
                ApiCallContext context,
                ApiFuture<ListDvrSessionsResponse> futureResponse) {
              PageContext<ListDvrSessionsRequest, ListDvrSessionsResponse, DvrSession> pageContext =
                  PageContext.create(callable, LIST_DVR_SESSIONS_PAGE_STR_DESC, request, context);
              return ListDvrSessionsPagedResponse.createAsync(pageContext, futureResponse);
            }
          };

  private static final PagedListResponseFactory<
          ListAssetsRequest, ListAssetsResponse, ListAssetsPagedResponse>
      LIST_ASSETS_PAGE_STR_FACT =
          new PagedListResponseFactory<
              ListAssetsRequest, ListAssetsResponse, ListAssetsPagedResponse>() {
            @Override
            public ApiFuture<ListAssetsPagedResponse> getFuturePagedResponse(
                UnaryCallable<ListAssetsRequest, ListAssetsResponse> callable,
                ListAssetsRequest request,
                ApiCallContext context,
                ApiFuture<ListAssetsResponse> futureResponse) {
              PageContext<ListAssetsRequest, ListAssetsResponse, Asset> pageContext =
                  PageContext.create(callable, LIST_ASSETS_PAGE_STR_DESC, request, context);
              return ListAssetsPagedResponse.createAsync(pageContext, futureResponse);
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

  /** Returns the object with the settings used for calls to createChannel. */
  public UnaryCallSettings<CreateChannelRequest, Operation> createChannelSettings() {
    return createChannelSettings;
  }

  /** Returns the object with the settings used for calls to createChannel. */
  public OperationCallSettings<CreateChannelRequest, Channel, OperationMetadata>
      createChannelOperationSettings() {
    return createChannelOperationSettings;
  }

  /** Returns the object with the settings used for calls to listChannels. */
  public PagedCallSettings<ListChannelsRequest, ListChannelsResponse, ListChannelsPagedResponse>
      listChannelsSettings() {
    return listChannelsSettings;
  }

  /** Returns the object with the settings used for calls to getChannel. */
  public UnaryCallSettings<GetChannelRequest, Channel> getChannelSettings() {
    return getChannelSettings;
  }

  /** Returns the object with the settings used for calls to deleteChannel. */
  public UnaryCallSettings<DeleteChannelRequest, Operation> deleteChannelSettings() {
    return deleteChannelSettings;
  }

  /** Returns the object with the settings used for calls to deleteChannel. */
  public OperationCallSettings<DeleteChannelRequest, Empty, OperationMetadata>
      deleteChannelOperationSettings() {
    return deleteChannelOperationSettings;
  }

  /** Returns the object with the settings used for calls to updateChannel. */
  public UnaryCallSettings<UpdateChannelRequest, Operation> updateChannelSettings() {
    return updateChannelSettings;
  }

  /** Returns the object with the settings used for calls to updateChannel. */
  public OperationCallSettings<UpdateChannelRequest, Channel, OperationMetadata>
      updateChannelOperationSettings() {
    return updateChannelOperationSettings;
  }

  /** Returns the object with the settings used for calls to startChannel. */
  public UnaryCallSettings<StartChannelRequest, Operation> startChannelSettings() {
    return startChannelSettings;
  }

  /** Returns the object with the settings used for calls to startChannel. */
  public OperationCallSettings<StartChannelRequest, ChannelOperationResponse, OperationMetadata>
      startChannelOperationSettings() {
    return startChannelOperationSettings;
  }

  /** Returns the object with the settings used for calls to stopChannel. */
  public UnaryCallSettings<StopChannelRequest, Operation> stopChannelSettings() {
    return stopChannelSettings;
  }

  /** Returns the object with the settings used for calls to stopChannel. */
  public OperationCallSettings<StopChannelRequest, ChannelOperationResponse, OperationMetadata>
      stopChannelOperationSettings() {
    return stopChannelOperationSettings;
  }

  /** Returns the object with the settings used for calls to startDistribution. */
  public UnaryCallSettings<StartDistributionRequest, Operation> startDistributionSettings() {
    return startDistributionSettings;
  }

  /** Returns the object with the settings used for calls to startDistribution. */
  public OperationCallSettings<
          StartDistributionRequest, ChannelOperationResponse, OperationMetadata>
      startDistributionOperationSettings() {
    return startDistributionOperationSettings;
  }

  /** Returns the object with the settings used for calls to stopDistribution. */
  public UnaryCallSettings<StopDistributionRequest, Operation> stopDistributionSettings() {
    return stopDistributionSettings;
  }

  /** Returns the object with the settings used for calls to stopDistribution. */
  public OperationCallSettings<StopDistributionRequest, ChannelOperationResponse, OperationMetadata>
      stopDistributionOperationSettings() {
    return stopDistributionOperationSettings;
  }

  /** Returns the object with the settings used for calls to createInput. */
  public UnaryCallSettings<CreateInputRequest, Operation> createInputSettings() {
    return createInputSettings;
  }

  /** Returns the object with the settings used for calls to createInput. */
  public OperationCallSettings<CreateInputRequest, Input, OperationMetadata>
      createInputOperationSettings() {
    return createInputOperationSettings;
  }

  /** Returns the object with the settings used for calls to listInputs. */
  public PagedCallSettings<ListInputsRequest, ListInputsResponse, ListInputsPagedResponse>
      listInputsSettings() {
    return listInputsSettings;
  }

  /** Returns the object with the settings used for calls to getInput. */
  public UnaryCallSettings<GetInputRequest, Input> getInputSettings() {
    return getInputSettings;
  }

  /** Returns the object with the settings used for calls to deleteInput. */
  public UnaryCallSettings<DeleteInputRequest, Operation> deleteInputSettings() {
    return deleteInputSettings;
  }

  /** Returns the object with the settings used for calls to deleteInput. */
  public OperationCallSettings<DeleteInputRequest, Empty, OperationMetadata>
      deleteInputOperationSettings() {
    return deleteInputOperationSettings;
  }

  /** Returns the object with the settings used for calls to updateInput. */
  public UnaryCallSettings<UpdateInputRequest, Operation> updateInputSettings() {
    return updateInputSettings;
  }

  /** Returns the object with the settings used for calls to updateInput. */
  public OperationCallSettings<UpdateInputRequest, Input, OperationMetadata>
      updateInputOperationSettings() {
    return updateInputOperationSettings;
  }

  /** Returns the object with the settings used for calls to previewInput. */
  public UnaryCallSettings<PreviewInputRequest, PreviewInputResponse> previewInputSettings() {
    return previewInputSettings;
  }

  /** Returns the object with the settings used for calls to createEvent. */
  public UnaryCallSettings<CreateEventRequest, Event> createEventSettings() {
    return createEventSettings;
  }

  /** Returns the object with the settings used for calls to listEvents. */
  public PagedCallSettings<ListEventsRequest, ListEventsResponse, ListEventsPagedResponse>
      listEventsSettings() {
    return listEventsSettings;
  }

  /** Returns the object with the settings used for calls to getEvent. */
  public UnaryCallSettings<GetEventRequest, Event> getEventSettings() {
    return getEventSettings;
  }

  /** Returns the object with the settings used for calls to deleteEvent. */
  public UnaryCallSettings<DeleteEventRequest, Empty> deleteEventSettings() {
    return deleteEventSettings;
  }

  /** Returns the object with the settings used for calls to listClips. */
  public PagedCallSettings<ListClipsRequest, ListClipsResponse, ListClipsPagedResponse>
      listClipsSettings() {
    return listClipsSettings;
  }

  /** Returns the object with the settings used for calls to getClip. */
  public UnaryCallSettings<GetClipRequest, Clip> getClipSettings() {
    return getClipSettings;
  }

  /** Returns the object with the settings used for calls to createClip. */
  public UnaryCallSettings<CreateClipRequest, Operation> createClipSettings() {
    return createClipSettings;
  }

  /** Returns the object with the settings used for calls to createClip. */
  public OperationCallSettings<CreateClipRequest, Clip, OperationMetadata>
      createClipOperationSettings() {
    return createClipOperationSettings;
  }

  /** Returns the object with the settings used for calls to deleteClip. */
  public UnaryCallSettings<DeleteClipRequest, Operation> deleteClipSettings() {
    return deleteClipSettings;
  }

  /** Returns the object with the settings used for calls to deleteClip. */
  public OperationCallSettings<DeleteClipRequest, Empty, OperationMetadata>
      deleteClipOperationSettings() {
    return deleteClipOperationSettings;
  }

  /** Returns the object with the settings used for calls to createDvrSession. */
  public UnaryCallSettings<CreateDvrSessionRequest, Operation> createDvrSessionSettings() {
    return createDvrSessionSettings;
  }

  /** Returns the object with the settings used for calls to createDvrSession. */
  public OperationCallSettings<CreateDvrSessionRequest, DvrSession, OperationMetadata>
      createDvrSessionOperationSettings() {
    return createDvrSessionOperationSettings;
  }

  /** Returns the object with the settings used for calls to listDvrSessions. */
  public PagedCallSettings<
          ListDvrSessionsRequest, ListDvrSessionsResponse, ListDvrSessionsPagedResponse>
      listDvrSessionsSettings() {
    return listDvrSessionsSettings;
  }

  /** Returns the object with the settings used for calls to getDvrSession. */
  public UnaryCallSettings<GetDvrSessionRequest, DvrSession> getDvrSessionSettings() {
    return getDvrSessionSettings;
  }

  /** Returns the object with the settings used for calls to deleteDvrSession. */
  public UnaryCallSettings<DeleteDvrSessionRequest, Operation> deleteDvrSessionSettings() {
    return deleteDvrSessionSettings;
  }

  /** Returns the object with the settings used for calls to deleteDvrSession. */
  public OperationCallSettings<DeleteDvrSessionRequest, Empty, OperationMetadata>
      deleteDvrSessionOperationSettings() {
    return deleteDvrSessionOperationSettings;
  }

  /** Returns the object with the settings used for calls to updateDvrSession. */
  public UnaryCallSettings<UpdateDvrSessionRequest, Operation> updateDvrSessionSettings() {
    return updateDvrSessionSettings;
  }

  /** Returns the object with the settings used for calls to updateDvrSession. */
  public OperationCallSettings<UpdateDvrSessionRequest, DvrSession, OperationMetadata>
      updateDvrSessionOperationSettings() {
    return updateDvrSessionOperationSettings;
  }

  /** Returns the object with the settings used for calls to createAsset. */
  public UnaryCallSettings<CreateAssetRequest, Operation> createAssetSettings() {
    return createAssetSettings;
  }

  /** Returns the object with the settings used for calls to createAsset. */
  public OperationCallSettings<CreateAssetRequest, Asset, OperationMetadata>
      createAssetOperationSettings() {
    return createAssetOperationSettings;
  }

  /** Returns the object with the settings used for calls to deleteAsset. */
  public UnaryCallSettings<DeleteAssetRequest, Operation> deleteAssetSettings() {
    return deleteAssetSettings;
  }

  /** Returns the object with the settings used for calls to deleteAsset. */
  public OperationCallSettings<DeleteAssetRequest, Empty, OperationMetadata>
      deleteAssetOperationSettings() {
    return deleteAssetOperationSettings;
  }

  /** Returns the object with the settings used for calls to getAsset. */
  public UnaryCallSettings<GetAssetRequest, Asset> getAssetSettings() {
    return getAssetSettings;
  }

  /** Returns the object with the settings used for calls to listAssets. */
  public PagedCallSettings<ListAssetsRequest, ListAssetsResponse, ListAssetsPagedResponse>
      listAssetsSettings() {
    return listAssetsSettings;
  }

  /** Returns the object with the settings used for calls to getPool. */
  public UnaryCallSettings<GetPoolRequest, Pool> getPoolSettings() {
    return getPoolSettings;
  }

  /** Returns the object with the settings used for calls to updatePool. */
  public UnaryCallSettings<UpdatePoolRequest, Operation> updatePoolSettings() {
    return updatePoolSettings;
  }

  /** Returns the object with the settings used for calls to updatePool. */
  public OperationCallSettings<UpdatePoolRequest, Pool, OperationMetadata>
      updatePoolOperationSettings() {
    return updatePoolOperationSettings;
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

  public LivestreamServiceStub createStub() throws IOException {
    if (getTransportChannelProvider()
        .getTransportName()
        .equals(GrpcTransportChannel.getGrpcTransportName())) {
      return GrpcLivestreamServiceStub.create(this);
    }
    if (getTransportChannelProvider()
        .getTransportName()
        .equals(HttpJsonTransportChannel.getHttpJsonTransportName())) {
      return HttpJsonLivestreamServiceStub.create(this);
    }
    throw new UnsupportedOperationException(
        String.format(
            "Transport not supported: %s", getTransportChannelProvider().getTransportName()));
  }

  /** Returns the default service name. */
  @Override
  public String getServiceName() {
    return "livestream";
  }

  /** Returns a builder for the default ExecutorProvider for this service. */
  public static InstantiatingExecutorProvider.Builder defaultExecutorProviderBuilder() {
    return InstantiatingExecutorProvider.newBuilder();
  }

  /** Returns the default service endpoint. */
  @ObsoleteApi("Use getEndpoint() instead")
  public static String getDefaultEndpoint() {
    return "livestream.googleapis.com:443";
  }

  /** Returns the default mTLS service endpoint. */
  public static String getDefaultMtlsEndpoint() {
    return "livestream.mtls.googleapis.com:443";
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
            "gapic", GaxProperties.getLibraryVersion(LivestreamServiceStubSettings.class))
        .setTransportToken(
            GaxGrpcProperties.getGrpcTokenName(), GaxGrpcProperties.getGrpcVersion());
  }

  public static ApiClientHeaderProvider.Builder defaultHttpJsonApiClientHeaderProviderBuilder() {
    return ApiClientHeaderProvider.newBuilder()
        .setGeneratedLibToken(
            "gapic", GaxProperties.getLibraryVersion(LivestreamServiceStubSettings.class))
        .setTransportToken(
            GaxHttpJsonProperties.getHttpJsonTokenName(),
            GaxHttpJsonProperties.getHttpJsonVersion());
  }

  public static ApiClientHeaderProvider.Builder defaultApiClientHeaderProviderBuilder() {
    return LivestreamServiceStubSettings.defaultGrpcApiClientHeaderProviderBuilder();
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

  protected LivestreamServiceStubSettings(Builder settingsBuilder) throws IOException {
    super(settingsBuilder);

    createChannelSettings = settingsBuilder.createChannelSettings().build();
    createChannelOperationSettings = settingsBuilder.createChannelOperationSettings().build();
    listChannelsSettings = settingsBuilder.listChannelsSettings().build();
    getChannelSettings = settingsBuilder.getChannelSettings().build();
    deleteChannelSettings = settingsBuilder.deleteChannelSettings().build();
    deleteChannelOperationSettings = settingsBuilder.deleteChannelOperationSettings().build();
    updateChannelSettings = settingsBuilder.updateChannelSettings().build();
    updateChannelOperationSettings = settingsBuilder.updateChannelOperationSettings().build();
    startChannelSettings = settingsBuilder.startChannelSettings().build();
    startChannelOperationSettings = settingsBuilder.startChannelOperationSettings().build();
    stopChannelSettings = settingsBuilder.stopChannelSettings().build();
    stopChannelOperationSettings = settingsBuilder.stopChannelOperationSettings().build();
    startDistributionSettings = settingsBuilder.startDistributionSettings().build();
    startDistributionOperationSettings =
        settingsBuilder.startDistributionOperationSettings().build();
    stopDistributionSettings = settingsBuilder.stopDistributionSettings().build();
    stopDistributionOperationSettings = settingsBuilder.stopDistributionOperationSettings().build();
    createInputSettings = settingsBuilder.createInputSettings().build();
    createInputOperationSettings = settingsBuilder.createInputOperationSettings().build();
    listInputsSettings = settingsBuilder.listInputsSettings().build();
    getInputSettings = settingsBuilder.getInputSettings().build();
    deleteInputSettings = settingsBuilder.deleteInputSettings().build();
    deleteInputOperationSettings = settingsBuilder.deleteInputOperationSettings().build();
    updateInputSettings = settingsBuilder.updateInputSettings().build();
    updateInputOperationSettings = settingsBuilder.updateInputOperationSettings().build();
    previewInputSettings = settingsBuilder.previewInputSettings().build();
    createEventSettings = settingsBuilder.createEventSettings().build();
    listEventsSettings = settingsBuilder.listEventsSettings().build();
    getEventSettings = settingsBuilder.getEventSettings().build();
    deleteEventSettings = settingsBuilder.deleteEventSettings().build();
    listClipsSettings = settingsBuilder.listClipsSettings().build();
    getClipSettings = settingsBuilder.getClipSettings().build();
    createClipSettings = settingsBuilder.createClipSettings().build();
    createClipOperationSettings = settingsBuilder.createClipOperationSettings().build();
    deleteClipSettings = settingsBuilder.deleteClipSettings().build();
    deleteClipOperationSettings = settingsBuilder.deleteClipOperationSettings().build();
    createDvrSessionSettings = settingsBuilder.createDvrSessionSettings().build();
    createDvrSessionOperationSettings = settingsBuilder.createDvrSessionOperationSettings().build();
    listDvrSessionsSettings = settingsBuilder.listDvrSessionsSettings().build();
    getDvrSessionSettings = settingsBuilder.getDvrSessionSettings().build();
    deleteDvrSessionSettings = settingsBuilder.deleteDvrSessionSettings().build();
    deleteDvrSessionOperationSettings = settingsBuilder.deleteDvrSessionOperationSettings().build();
    updateDvrSessionSettings = settingsBuilder.updateDvrSessionSettings().build();
    updateDvrSessionOperationSettings = settingsBuilder.updateDvrSessionOperationSettings().build();
    createAssetSettings = settingsBuilder.createAssetSettings().build();
    createAssetOperationSettings = settingsBuilder.createAssetOperationSettings().build();
    deleteAssetSettings = settingsBuilder.deleteAssetSettings().build();
    deleteAssetOperationSettings = settingsBuilder.deleteAssetOperationSettings().build();
    getAssetSettings = settingsBuilder.getAssetSettings().build();
    listAssetsSettings = settingsBuilder.listAssetsSettings().build();
    getPoolSettings = settingsBuilder.getPoolSettings().build();
    updatePoolSettings = settingsBuilder.updatePoolSettings().build();
    updatePoolOperationSettings = settingsBuilder.updatePoolOperationSettings().build();
    listLocationsSettings = settingsBuilder.listLocationsSettings().build();
    getLocationSettings = settingsBuilder.getLocationSettings().build();
  }

  @Override
  protected LibraryMetadata getLibraryMetadata() {
    return LibraryMetadata.newBuilder()
        .setArtifactName("com.google.cloud:google-cloud-live-stream")
        .setRepository("googleapis/google-cloud-java")
        .setVersion(Version.VERSION)
        .build();
  }

  /** Builder for LivestreamServiceStubSettings. */
  public static class Builder extends StubSettings.Builder<LivestreamServiceStubSettings, Builder> {
    private final ImmutableList<UnaryCallSettings.Builder<?, ?>> unaryMethodSettingsBuilders;
    private final UnaryCallSettings.Builder<CreateChannelRequest, Operation> createChannelSettings;
    private final OperationCallSettings.Builder<CreateChannelRequest, Channel, OperationMetadata>
        createChannelOperationSettings;
    private final PagedCallSettings.Builder<
            ListChannelsRequest, ListChannelsResponse, ListChannelsPagedResponse>
        listChannelsSettings;
    private final UnaryCallSettings.Builder<GetChannelRequest, Channel> getChannelSettings;
    private final UnaryCallSettings.Builder<DeleteChannelRequest, Operation> deleteChannelSettings;
    private final OperationCallSettings.Builder<DeleteChannelRequest, Empty, OperationMetadata>
        deleteChannelOperationSettings;
    private final UnaryCallSettings.Builder<UpdateChannelRequest, Operation> updateChannelSettings;
    private final OperationCallSettings.Builder<UpdateChannelRequest, Channel, OperationMetadata>
        updateChannelOperationSettings;
    private final UnaryCallSettings.Builder<StartChannelRequest, Operation> startChannelSettings;
    private final OperationCallSettings.Builder<
            StartChannelRequest, ChannelOperationResponse, OperationMetadata>
        startChannelOperationSettings;
    private final UnaryCallSettings.Builder<StopChannelRequest, Operation> stopChannelSettings;
    private final OperationCallSettings.Builder<
            StopChannelRequest, ChannelOperationResponse, OperationMetadata>
        stopChannelOperationSettings;
    private final UnaryCallSettings.Builder<StartDistributionRequest, Operation>
        startDistributionSettings;
    private final OperationCallSettings.Builder<
            StartDistributionRequest, ChannelOperationResponse, OperationMetadata>
        startDistributionOperationSettings;
    private final UnaryCallSettings.Builder<StopDistributionRequest, Operation>
        stopDistributionSettings;
    private final OperationCallSettings.Builder<
            StopDistributionRequest, ChannelOperationResponse, OperationMetadata>
        stopDistributionOperationSettings;
    private final UnaryCallSettings.Builder<CreateInputRequest, Operation> createInputSettings;
    private final OperationCallSettings.Builder<CreateInputRequest, Input, OperationMetadata>
        createInputOperationSettings;
    private final PagedCallSettings.Builder<
            ListInputsRequest, ListInputsResponse, ListInputsPagedResponse>
        listInputsSettings;
    private final UnaryCallSettings.Builder<GetInputRequest, Input> getInputSettings;
    private final UnaryCallSettings.Builder<DeleteInputRequest, Operation> deleteInputSettings;
    private final OperationCallSettings.Builder<DeleteInputRequest, Empty, OperationMetadata>
        deleteInputOperationSettings;
    private final UnaryCallSettings.Builder<UpdateInputRequest, Operation> updateInputSettings;
    private final OperationCallSettings.Builder<UpdateInputRequest, Input, OperationMetadata>
        updateInputOperationSettings;
    private final UnaryCallSettings.Builder<PreviewInputRequest, PreviewInputResponse>
        previewInputSettings;
    private final UnaryCallSettings.Builder<CreateEventRequest, Event> createEventSettings;
    private final PagedCallSettings.Builder<
            ListEventsRequest, ListEventsResponse, ListEventsPagedResponse>
        listEventsSettings;
    private final UnaryCallSettings.Builder<GetEventRequest, Event> getEventSettings;
    private final UnaryCallSettings.Builder<DeleteEventRequest, Empty> deleteEventSettings;
    private final PagedCallSettings.Builder<
            ListClipsRequest, ListClipsResponse, ListClipsPagedResponse>
        listClipsSettings;
    private final UnaryCallSettings.Builder<GetClipRequest, Clip> getClipSettings;
    private final UnaryCallSettings.Builder<CreateClipRequest, Operation> createClipSettings;
    private final OperationCallSettings.Builder<CreateClipRequest, Clip, OperationMetadata>
        createClipOperationSettings;
    private final UnaryCallSettings.Builder<DeleteClipRequest, Operation> deleteClipSettings;
    private final OperationCallSettings.Builder<DeleteClipRequest, Empty, OperationMetadata>
        deleteClipOperationSettings;
    private final UnaryCallSettings.Builder<CreateDvrSessionRequest, Operation>
        createDvrSessionSettings;
    private final OperationCallSettings.Builder<
            CreateDvrSessionRequest, DvrSession, OperationMetadata>
        createDvrSessionOperationSettings;
    private final PagedCallSettings.Builder<
            ListDvrSessionsRequest, ListDvrSessionsResponse, ListDvrSessionsPagedResponse>
        listDvrSessionsSettings;
    private final UnaryCallSettings.Builder<GetDvrSessionRequest, DvrSession> getDvrSessionSettings;
    private final UnaryCallSettings.Builder<DeleteDvrSessionRequest, Operation>
        deleteDvrSessionSettings;
    private final OperationCallSettings.Builder<DeleteDvrSessionRequest, Empty, OperationMetadata>
        deleteDvrSessionOperationSettings;
    private final UnaryCallSettings.Builder<UpdateDvrSessionRequest, Operation>
        updateDvrSessionSettings;
    private final OperationCallSettings.Builder<
            UpdateDvrSessionRequest, DvrSession, OperationMetadata>
        updateDvrSessionOperationSettings;
    private final UnaryCallSettings.Builder<CreateAssetRequest, Operation> createAssetSettings;
    private final OperationCallSettings.Builder<CreateAssetRequest, Asset, OperationMetadata>
        createAssetOperationSettings;
    private final UnaryCallSettings.Builder<DeleteAssetRequest, Operation> deleteAssetSettings;
    private final OperationCallSettings.Builder<DeleteAssetRequest, Empty, OperationMetadata>
        deleteAssetOperationSettings;
    private final UnaryCallSettings.Builder<GetAssetRequest, Asset> getAssetSettings;
    private final PagedCallSettings.Builder<
            ListAssetsRequest, ListAssetsResponse, ListAssetsPagedResponse>
        listAssetsSettings;
    private final UnaryCallSettings.Builder<GetPoolRequest, Pool> getPoolSettings;
    private final UnaryCallSettings.Builder<UpdatePoolRequest, Operation> updatePoolSettings;
    private final OperationCallSettings.Builder<UpdatePoolRequest, Pool, OperationMetadata>
        updatePoolOperationSettings;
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
          "no_retry_1_codes", ImmutableSet.copyOf(Lists.<StatusCode.Code>newArrayList()));
      definitions.put(
          "retry_policy_0_codes",
          ImmutableSet.copyOf(Lists.<StatusCode.Code>newArrayList(StatusCode.Code.UNAVAILABLE)));
      definitions.put("no_retry_codes", ImmutableSet.copyOf(Lists.<StatusCode.Code>newArrayList()));
      RETRYABLE_CODE_DEFINITIONS = definitions.build();
    }

    private static final ImmutableMap<String, RetrySettings> RETRY_PARAM_DEFINITIONS;

    static {
      ImmutableMap.Builder<String, RetrySettings> definitions = ImmutableMap.builder();
      RetrySettings settings = null;
      settings =
          RetrySettings.newBuilder()
              .setInitialRpcTimeoutDuration(Duration.ofMillis(60000L))
              .setRpcTimeoutMultiplier(1.0)
              .setMaxRpcTimeoutDuration(Duration.ofMillis(60000L))
              .setTotalTimeoutDuration(Duration.ofMillis(60000L))
              .build();
      definitions.put("no_retry_1_params", settings);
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
      settings = RetrySettings.newBuilder().setRpcTimeoutMultiplier(1.0).build();
      definitions.put("no_retry_params", settings);
      RETRY_PARAM_DEFINITIONS = definitions.build();
    }

    protected Builder() {
      this(((ClientContext) null));
    }

    protected Builder(@Nullable ClientContext clientContext) {
      super(clientContext);

      createChannelSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      createChannelOperationSettings = OperationCallSettings.newBuilder();
      listChannelsSettings = PagedCallSettings.newBuilder(LIST_CHANNELS_PAGE_STR_FACT);
      getChannelSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      deleteChannelSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      deleteChannelOperationSettings = OperationCallSettings.newBuilder();
      updateChannelSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      updateChannelOperationSettings = OperationCallSettings.newBuilder();
      startChannelSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      startChannelOperationSettings = OperationCallSettings.newBuilder();
      stopChannelSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      stopChannelOperationSettings = OperationCallSettings.newBuilder();
      startDistributionSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      startDistributionOperationSettings = OperationCallSettings.newBuilder();
      stopDistributionSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      stopDistributionOperationSettings = OperationCallSettings.newBuilder();
      createInputSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      createInputOperationSettings = OperationCallSettings.newBuilder();
      listInputsSettings = PagedCallSettings.newBuilder(LIST_INPUTS_PAGE_STR_FACT);
      getInputSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      deleteInputSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      deleteInputOperationSettings = OperationCallSettings.newBuilder();
      updateInputSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      updateInputOperationSettings = OperationCallSettings.newBuilder();
      previewInputSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      createEventSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      listEventsSettings = PagedCallSettings.newBuilder(LIST_EVENTS_PAGE_STR_FACT);
      getEventSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      deleteEventSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      listClipsSettings = PagedCallSettings.newBuilder(LIST_CLIPS_PAGE_STR_FACT);
      getClipSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      createClipSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      createClipOperationSettings = OperationCallSettings.newBuilder();
      deleteClipSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      deleteClipOperationSettings = OperationCallSettings.newBuilder();
      createDvrSessionSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      createDvrSessionOperationSettings = OperationCallSettings.newBuilder();
      listDvrSessionsSettings = PagedCallSettings.newBuilder(LIST_DVR_SESSIONS_PAGE_STR_FACT);
      getDvrSessionSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      deleteDvrSessionSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      deleteDvrSessionOperationSettings = OperationCallSettings.newBuilder();
      updateDvrSessionSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      updateDvrSessionOperationSettings = OperationCallSettings.newBuilder();
      createAssetSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      createAssetOperationSettings = OperationCallSettings.newBuilder();
      deleteAssetSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      deleteAssetOperationSettings = OperationCallSettings.newBuilder();
      getAssetSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      listAssetsSettings = PagedCallSettings.newBuilder(LIST_ASSETS_PAGE_STR_FACT);
      getPoolSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      updatePoolSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      updatePoolOperationSettings = OperationCallSettings.newBuilder();
      listLocationsSettings = PagedCallSettings.newBuilder(LIST_LOCATIONS_PAGE_STR_FACT);
      getLocationSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();

      unaryMethodSettingsBuilders =
          ImmutableList.<UnaryCallSettings.Builder<?, ?>>of(
              createChannelSettings,
              listChannelsSettings,
              getChannelSettings,
              deleteChannelSettings,
              updateChannelSettings,
              startChannelSettings,
              stopChannelSettings,
              startDistributionSettings,
              stopDistributionSettings,
              createInputSettings,
              listInputsSettings,
              getInputSettings,
              deleteInputSettings,
              updateInputSettings,
              previewInputSettings,
              createEventSettings,
              listEventsSettings,
              getEventSettings,
              deleteEventSettings,
              listClipsSettings,
              getClipSettings,
              createClipSettings,
              deleteClipSettings,
              createDvrSessionSettings,
              listDvrSessionsSettings,
              getDvrSessionSettings,
              deleteDvrSessionSettings,
              updateDvrSessionSettings,
              createAssetSettings,
              deleteAssetSettings,
              getAssetSettings,
              listAssetsSettings,
              getPoolSettings,
              updatePoolSettings,
              listLocationsSettings,
              getLocationSettings);
      initDefaults(this);
    }

    protected Builder(LivestreamServiceStubSettings settings) {
      super(settings);

      createChannelSettings = settings.createChannelSettings.toBuilder();
      createChannelOperationSettings = settings.createChannelOperationSettings.toBuilder();
      listChannelsSettings = settings.listChannelsSettings.toBuilder();
      getChannelSettings = settings.getChannelSettings.toBuilder();
      deleteChannelSettings = settings.deleteChannelSettings.toBuilder();
      deleteChannelOperationSettings = settings.deleteChannelOperationSettings.toBuilder();
      updateChannelSettings = settings.updateChannelSettings.toBuilder();
      updateChannelOperationSettings = settings.updateChannelOperationSettings.toBuilder();
      startChannelSettings = settings.startChannelSettings.toBuilder();
      startChannelOperationSettings = settings.startChannelOperationSettings.toBuilder();
      stopChannelSettings = settings.stopChannelSettings.toBuilder();
      stopChannelOperationSettings = settings.stopChannelOperationSettings.toBuilder();
      startDistributionSettings = settings.startDistributionSettings.toBuilder();
      startDistributionOperationSettings = settings.startDistributionOperationSettings.toBuilder();
      stopDistributionSettings = settings.stopDistributionSettings.toBuilder();
      stopDistributionOperationSettings = settings.stopDistributionOperationSettings.toBuilder();
      createInputSettings = settings.createInputSettings.toBuilder();
      createInputOperationSettings = settings.createInputOperationSettings.toBuilder();
      listInputsSettings = settings.listInputsSettings.toBuilder();
      getInputSettings = settings.getInputSettings.toBuilder();
      deleteInputSettings = settings.deleteInputSettings.toBuilder();
      deleteInputOperationSettings = settings.deleteInputOperationSettings.toBuilder();
      updateInputSettings = settings.updateInputSettings.toBuilder();
      updateInputOperationSettings = settings.updateInputOperationSettings.toBuilder();
      previewInputSettings = settings.previewInputSettings.toBuilder();
      createEventSettings = settings.createEventSettings.toBuilder();
      listEventsSettings = settings.listEventsSettings.toBuilder();
      getEventSettings = settings.getEventSettings.toBuilder();
      deleteEventSettings = settings.deleteEventSettings.toBuilder();
      listClipsSettings = settings.listClipsSettings.toBuilder();
      getClipSettings = settings.getClipSettings.toBuilder();
      createClipSettings = settings.createClipSettings.toBuilder();
      createClipOperationSettings = settings.createClipOperationSettings.toBuilder();
      deleteClipSettings = settings.deleteClipSettings.toBuilder();
      deleteClipOperationSettings = settings.deleteClipOperationSettings.toBuilder();
      createDvrSessionSettings = settings.createDvrSessionSettings.toBuilder();
      createDvrSessionOperationSettings = settings.createDvrSessionOperationSettings.toBuilder();
      listDvrSessionsSettings = settings.listDvrSessionsSettings.toBuilder();
      getDvrSessionSettings = settings.getDvrSessionSettings.toBuilder();
      deleteDvrSessionSettings = settings.deleteDvrSessionSettings.toBuilder();
      deleteDvrSessionOperationSettings = settings.deleteDvrSessionOperationSettings.toBuilder();
      updateDvrSessionSettings = settings.updateDvrSessionSettings.toBuilder();
      updateDvrSessionOperationSettings = settings.updateDvrSessionOperationSettings.toBuilder();
      createAssetSettings = settings.createAssetSettings.toBuilder();
      createAssetOperationSettings = settings.createAssetOperationSettings.toBuilder();
      deleteAssetSettings = settings.deleteAssetSettings.toBuilder();
      deleteAssetOperationSettings = settings.deleteAssetOperationSettings.toBuilder();
      getAssetSettings = settings.getAssetSettings.toBuilder();
      listAssetsSettings = settings.listAssetsSettings.toBuilder();
      getPoolSettings = settings.getPoolSettings.toBuilder();
      updatePoolSettings = settings.updatePoolSettings.toBuilder();
      updatePoolOperationSettings = settings.updatePoolOperationSettings.toBuilder();
      listLocationsSettings = settings.listLocationsSettings.toBuilder();
      getLocationSettings = settings.getLocationSettings.toBuilder();

      unaryMethodSettingsBuilders =
          ImmutableList.<UnaryCallSettings.Builder<?, ?>>of(
              createChannelSettings,
              listChannelsSettings,
              getChannelSettings,
              deleteChannelSettings,
              updateChannelSettings,
              startChannelSettings,
              stopChannelSettings,
              startDistributionSettings,
              stopDistributionSettings,
              createInputSettings,
              listInputsSettings,
              getInputSettings,
              deleteInputSettings,
              updateInputSettings,
              previewInputSettings,
              createEventSettings,
              listEventsSettings,
              getEventSettings,
              deleteEventSettings,
              listClipsSettings,
              getClipSettings,
              createClipSettings,
              deleteClipSettings,
              createDvrSessionSettings,
              listDvrSessionsSettings,
              getDvrSessionSettings,
              deleteDvrSessionSettings,
              updateDvrSessionSettings,
              createAssetSettings,
              deleteAssetSettings,
              getAssetSettings,
              listAssetsSettings,
              getPoolSettings,
              updatePoolSettings,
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
          .createChannelSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_1_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_1_params"));

      builder
          .listChannelsSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_0_params"));

      builder
          .getChannelSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_0_params"));

      builder
          .deleteChannelSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_1_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_1_params"));

      builder
          .updateChannelSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_1_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_1_params"));

      builder
          .startChannelSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_1_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_1_params"));

      builder
          .stopChannelSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_1_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_1_params"));

      builder
          .startDistributionSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_1_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_1_params"));

      builder
          .stopDistributionSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_1_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_1_params"));

      builder
          .createInputSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_1_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_1_params"));

      builder
          .listInputsSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_0_params"));

      builder
          .getInputSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_0_params"));

      builder
          .deleteInputSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_1_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_1_params"));

      builder
          .updateInputSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_1_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_1_params"));

      builder
          .previewInputSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_1_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_1_params"));

      builder
          .createEventSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_1_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_1_params"));

      builder
          .listEventsSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_0_params"));

      builder
          .getEventSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_0_params"));

      builder
          .deleteEventSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_1_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_1_params"));

      builder
          .listClipsSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_0_params"));

      builder
          .getClipSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_0_params"));

      builder
          .createClipSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_1_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_1_params"));

      builder
          .deleteClipSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_1_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_1_params"));

      builder
          .createDvrSessionSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_1_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_1_params"));

      builder
          .listDvrSessionsSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_0_params"));

      builder
          .getDvrSessionSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_0_params"));

      builder
          .deleteDvrSessionSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_1_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_1_params"));

      builder
          .updateDvrSessionSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_1_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_1_params"));

      builder
          .createAssetSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_1_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_1_params"));

      builder
          .deleteAssetSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_1_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_1_params"));

      builder
          .getAssetSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_0_params"));

      builder
          .listAssetsSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_0_params"));

      builder
          .getPoolSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_0_params"));

      builder
          .updatePoolSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_1_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_1_params"));

      builder
          .listLocationsSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .getLocationSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .createChannelOperationSettings()
          .setInitialCallSettings(
              UnaryCallSettings
                  .<CreateChannelRequest, OperationSnapshot>newUnaryCallSettingsBuilder()
                  .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_1_codes"))
                  .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_1_params"))
                  .build())
          .setResponseTransformer(
              ProtoOperationTransformers.ResponseTransformer.create(Channel.class))
          .setMetadataTransformer(
              ProtoOperationTransformers.MetadataTransformer.create(OperationMetadata.class))
          .setPollingAlgorithm(
              OperationTimedPollAlgorithm.create(
                  RetrySettings.newBuilder()
                      .setInitialRetryDelayDuration(Duration.ofMillis(5000L))
                      .setRetryDelayMultiplier(1.5)
                      .setMaxRetryDelayDuration(Duration.ofMillis(45000L))
                      .setInitialRpcTimeoutDuration(Duration.ZERO)
                      .setRpcTimeoutMultiplier(1.0)
                      .setMaxRpcTimeoutDuration(Duration.ZERO)
                      .setTotalTimeoutDuration(Duration.ofMillis(300000L))
                      .build()));

      builder
          .deleteChannelOperationSettings()
          .setInitialCallSettings(
              UnaryCallSettings
                  .<DeleteChannelRequest, OperationSnapshot>newUnaryCallSettingsBuilder()
                  .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_1_codes"))
                  .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_1_params"))
                  .build())
          .setResponseTransformer(
              ProtoOperationTransformers.ResponseTransformer.create(Empty.class))
          .setMetadataTransformer(
              ProtoOperationTransformers.MetadataTransformer.create(OperationMetadata.class))
          .setPollingAlgorithm(
              OperationTimedPollAlgorithm.create(
                  RetrySettings.newBuilder()
                      .setInitialRetryDelayDuration(Duration.ofMillis(5000L))
                      .setRetryDelayMultiplier(1.5)
                      .setMaxRetryDelayDuration(Duration.ofMillis(45000L))
                      .setInitialRpcTimeoutDuration(Duration.ZERO)
                      .setRpcTimeoutMultiplier(1.0)
                      .setMaxRpcTimeoutDuration(Duration.ZERO)
                      .setTotalTimeoutDuration(Duration.ofMillis(300000L))
                      .build()));

      builder
          .updateChannelOperationSettings()
          .setInitialCallSettings(
              UnaryCallSettings
                  .<UpdateChannelRequest, OperationSnapshot>newUnaryCallSettingsBuilder()
                  .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_1_codes"))
                  .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_1_params"))
                  .build())
          .setResponseTransformer(
              ProtoOperationTransformers.ResponseTransformer.create(Channel.class))
          .setMetadataTransformer(
              ProtoOperationTransformers.MetadataTransformer.create(OperationMetadata.class))
          .setPollingAlgorithm(
              OperationTimedPollAlgorithm.create(
                  RetrySettings.newBuilder()
                      .setInitialRetryDelayDuration(Duration.ofMillis(5000L))
                      .setRetryDelayMultiplier(1.5)
                      .setMaxRetryDelayDuration(Duration.ofMillis(45000L))
                      .setInitialRpcTimeoutDuration(Duration.ZERO)
                      .setRpcTimeoutMultiplier(1.0)
                      .setMaxRpcTimeoutDuration(Duration.ZERO)
                      .setTotalTimeoutDuration(Duration.ofMillis(300000L))
                      .build()));

      builder
          .startChannelOperationSettings()
          .setInitialCallSettings(
              UnaryCallSettings
                  .<StartChannelRequest, OperationSnapshot>newUnaryCallSettingsBuilder()
                  .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_1_codes"))
                  .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_1_params"))
                  .build())
          .setResponseTransformer(
              ProtoOperationTransformers.ResponseTransformer.create(ChannelOperationResponse.class))
          .setMetadataTransformer(
              ProtoOperationTransformers.MetadataTransformer.create(OperationMetadata.class))
          .setPollingAlgorithm(
              OperationTimedPollAlgorithm.create(
                  RetrySettings.newBuilder()
                      .setInitialRetryDelayDuration(Duration.ofMillis(5000L))
                      .setRetryDelayMultiplier(1.5)
                      .setMaxRetryDelayDuration(Duration.ofMillis(45000L))
                      .setInitialRpcTimeoutDuration(Duration.ZERO)
                      .setRpcTimeoutMultiplier(1.0)
                      .setMaxRpcTimeoutDuration(Duration.ZERO)
                      .setTotalTimeoutDuration(Duration.ofMillis(300000L))
                      .build()));

      builder
          .stopChannelOperationSettings()
          .setInitialCallSettings(
              UnaryCallSettings.<StopChannelRequest, OperationSnapshot>newUnaryCallSettingsBuilder()
                  .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_1_codes"))
                  .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_1_params"))
                  .build())
          .setResponseTransformer(
              ProtoOperationTransformers.ResponseTransformer.create(ChannelOperationResponse.class))
          .setMetadataTransformer(
              ProtoOperationTransformers.MetadataTransformer.create(OperationMetadata.class))
          .setPollingAlgorithm(
              OperationTimedPollAlgorithm.create(
                  RetrySettings.newBuilder()
                      .setInitialRetryDelayDuration(Duration.ofMillis(5000L))
                      .setRetryDelayMultiplier(1.5)
                      .setMaxRetryDelayDuration(Duration.ofMillis(45000L))
                      .setInitialRpcTimeoutDuration(Duration.ZERO)
                      .setRpcTimeoutMultiplier(1.0)
                      .setMaxRpcTimeoutDuration(Duration.ZERO)
                      .setTotalTimeoutDuration(Duration.ofMillis(300000L))
                      .build()));

      builder
          .startDistributionOperationSettings()
          .setInitialCallSettings(
              UnaryCallSettings
                  .<StartDistributionRequest, OperationSnapshot>newUnaryCallSettingsBuilder()
                  .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_1_codes"))
                  .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_1_params"))
                  .build())
          .setResponseTransformer(
              ProtoOperationTransformers.ResponseTransformer.create(ChannelOperationResponse.class))
          .setMetadataTransformer(
              ProtoOperationTransformers.MetadataTransformer.create(OperationMetadata.class))
          .setPollingAlgorithm(
              OperationTimedPollAlgorithm.create(
                  RetrySettings.newBuilder()
                      .setInitialRetryDelayDuration(Duration.ofMillis(5000L))
                      .setRetryDelayMultiplier(1.5)
                      .setMaxRetryDelayDuration(Duration.ofMillis(45000L))
                      .setInitialRpcTimeoutDuration(Duration.ZERO)
                      .setRpcTimeoutMultiplier(1.0)
                      .setMaxRpcTimeoutDuration(Duration.ZERO)
                      .setTotalTimeoutDuration(Duration.ofMillis(300000L))
                      .build()));

      builder
          .stopDistributionOperationSettings()
          .setInitialCallSettings(
              UnaryCallSettings
                  .<StopDistributionRequest, OperationSnapshot>newUnaryCallSettingsBuilder()
                  .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_1_codes"))
                  .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_1_params"))
                  .build())
          .setResponseTransformer(
              ProtoOperationTransformers.ResponseTransformer.create(ChannelOperationResponse.class))
          .setMetadataTransformer(
              ProtoOperationTransformers.MetadataTransformer.create(OperationMetadata.class))
          .setPollingAlgorithm(
              OperationTimedPollAlgorithm.create(
                  RetrySettings.newBuilder()
                      .setInitialRetryDelayDuration(Duration.ofMillis(5000L))
                      .setRetryDelayMultiplier(1.5)
                      .setMaxRetryDelayDuration(Duration.ofMillis(45000L))
                      .setInitialRpcTimeoutDuration(Duration.ZERO)
                      .setRpcTimeoutMultiplier(1.0)
                      .setMaxRpcTimeoutDuration(Duration.ZERO)
                      .setTotalTimeoutDuration(Duration.ofMillis(300000L))
                      .build()));

      builder
          .createInputOperationSettings()
          .setInitialCallSettings(
              UnaryCallSettings.<CreateInputRequest, OperationSnapshot>newUnaryCallSettingsBuilder()
                  .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_1_codes"))
                  .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_1_params"))
                  .build())
          .setResponseTransformer(
              ProtoOperationTransformers.ResponseTransformer.create(Input.class))
          .setMetadataTransformer(
              ProtoOperationTransformers.MetadataTransformer.create(OperationMetadata.class))
          .setPollingAlgorithm(
              OperationTimedPollAlgorithm.create(
                  RetrySettings.newBuilder()
                      .setInitialRetryDelayDuration(Duration.ofMillis(5000L))
                      .setRetryDelayMultiplier(1.5)
                      .setMaxRetryDelayDuration(Duration.ofMillis(45000L))
                      .setInitialRpcTimeoutDuration(Duration.ZERO)
                      .setRpcTimeoutMultiplier(1.0)
                      .setMaxRpcTimeoutDuration(Duration.ZERO)
                      .setTotalTimeoutDuration(Duration.ofMillis(300000L))
                      .build()));

      builder
          .deleteInputOperationSettings()
          .setInitialCallSettings(
              UnaryCallSettings.<DeleteInputRequest, OperationSnapshot>newUnaryCallSettingsBuilder()
                  .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_1_codes"))
                  .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_1_params"))
                  .build())
          .setResponseTransformer(
              ProtoOperationTransformers.ResponseTransformer.create(Empty.class))
          .setMetadataTransformer(
              ProtoOperationTransformers.MetadataTransformer.create(OperationMetadata.class))
          .setPollingAlgorithm(
              OperationTimedPollAlgorithm.create(
                  RetrySettings.newBuilder()
                      .setInitialRetryDelayDuration(Duration.ofMillis(5000L))
                      .setRetryDelayMultiplier(1.5)
                      .setMaxRetryDelayDuration(Duration.ofMillis(45000L))
                      .setInitialRpcTimeoutDuration(Duration.ZERO)
                      .setRpcTimeoutMultiplier(1.0)
                      .setMaxRpcTimeoutDuration(Duration.ZERO)
                      .setTotalTimeoutDuration(Duration.ofMillis(300000L))
                      .build()));

      builder
          .updateInputOperationSettings()
          .setInitialCallSettings(
              UnaryCallSettings.<UpdateInputRequest, OperationSnapshot>newUnaryCallSettingsBuilder()
                  .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_1_codes"))
                  .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_1_params"))
                  .build())
          .setResponseTransformer(
              ProtoOperationTransformers.ResponseTransformer.create(Input.class))
          .setMetadataTransformer(
              ProtoOperationTransformers.MetadataTransformer.create(OperationMetadata.class))
          .setPollingAlgorithm(
              OperationTimedPollAlgorithm.create(
                  RetrySettings.newBuilder()
                      .setInitialRetryDelayDuration(Duration.ofMillis(5000L))
                      .setRetryDelayMultiplier(1.5)
                      .setMaxRetryDelayDuration(Duration.ofMillis(45000L))
                      .setInitialRpcTimeoutDuration(Duration.ZERO)
                      .setRpcTimeoutMultiplier(1.0)
                      .setMaxRpcTimeoutDuration(Duration.ZERO)
                      .setTotalTimeoutDuration(Duration.ofMillis(300000L))
                      .build()));

      builder
          .createClipOperationSettings()
          .setInitialCallSettings(
              UnaryCallSettings.<CreateClipRequest, OperationSnapshot>newUnaryCallSettingsBuilder()
                  .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_1_codes"))
                  .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_1_params"))
                  .build())
          .setResponseTransformer(ProtoOperationTransformers.ResponseTransformer.create(Clip.class))
          .setMetadataTransformer(
              ProtoOperationTransformers.MetadataTransformer.create(OperationMetadata.class))
          .setPollingAlgorithm(
              OperationTimedPollAlgorithm.create(
                  RetrySettings.newBuilder()
                      .setInitialRetryDelayDuration(Duration.ofMillis(5000L))
                      .setRetryDelayMultiplier(1.5)
                      .setMaxRetryDelayDuration(Duration.ofMillis(45000L))
                      .setInitialRpcTimeoutDuration(Duration.ZERO)
                      .setRpcTimeoutMultiplier(1.0)
                      .setMaxRpcTimeoutDuration(Duration.ZERO)
                      .setTotalTimeoutDuration(Duration.ofMillis(300000L))
                      .build()));

      builder
          .deleteClipOperationSettings()
          .setInitialCallSettings(
              UnaryCallSettings.<DeleteClipRequest, OperationSnapshot>newUnaryCallSettingsBuilder()
                  .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_1_codes"))
                  .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_1_params"))
                  .build())
          .setResponseTransformer(
              ProtoOperationTransformers.ResponseTransformer.create(Empty.class))
          .setMetadataTransformer(
              ProtoOperationTransformers.MetadataTransformer.create(OperationMetadata.class))
          .setPollingAlgorithm(
              OperationTimedPollAlgorithm.create(
                  RetrySettings.newBuilder()
                      .setInitialRetryDelayDuration(Duration.ofMillis(5000L))
                      .setRetryDelayMultiplier(1.5)
                      .setMaxRetryDelayDuration(Duration.ofMillis(45000L))
                      .setInitialRpcTimeoutDuration(Duration.ZERO)
                      .setRpcTimeoutMultiplier(1.0)
                      .setMaxRpcTimeoutDuration(Duration.ZERO)
                      .setTotalTimeoutDuration(Duration.ofMillis(300000L))
                      .build()));

      builder
          .createDvrSessionOperationSettings()
          .setInitialCallSettings(
              UnaryCallSettings
                  .<CreateDvrSessionRequest, OperationSnapshot>newUnaryCallSettingsBuilder()
                  .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_1_codes"))
                  .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_1_params"))
                  .build())
          .setResponseTransformer(
              ProtoOperationTransformers.ResponseTransformer.create(DvrSession.class))
          .setMetadataTransformer(
              ProtoOperationTransformers.MetadataTransformer.create(OperationMetadata.class))
          .setPollingAlgorithm(
              OperationTimedPollAlgorithm.create(
                  RetrySettings.newBuilder()
                      .setInitialRetryDelayDuration(Duration.ofMillis(5000L))
                      .setRetryDelayMultiplier(1.5)
                      .setMaxRetryDelayDuration(Duration.ofMillis(45000L))
                      .setInitialRpcTimeoutDuration(Duration.ZERO)
                      .setRpcTimeoutMultiplier(1.0)
                      .setMaxRpcTimeoutDuration(Duration.ZERO)
                      .setTotalTimeoutDuration(Duration.ofMillis(300000L))
                      .build()));

      builder
          .deleteDvrSessionOperationSettings()
          .setInitialCallSettings(
              UnaryCallSettings
                  .<DeleteDvrSessionRequest, OperationSnapshot>newUnaryCallSettingsBuilder()
                  .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_1_codes"))
                  .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_1_params"))
                  .build())
          .setResponseTransformer(
              ProtoOperationTransformers.ResponseTransformer.create(Empty.class))
          .setMetadataTransformer(
              ProtoOperationTransformers.MetadataTransformer.create(OperationMetadata.class))
          .setPollingAlgorithm(
              OperationTimedPollAlgorithm.create(
                  RetrySettings.newBuilder()
                      .setInitialRetryDelayDuration(Duration.ofMillis(5000L))
                      .setRetryDelayMultiplier(1.5)
                      .setMaxRetryDelayDuration(Duration.ofMillis(45000L))
                      .setInitialRpcTimeoutDuration(Duration.ZERO)
                      .setRpcTimeoutMultiplier(1.0)
                      .setMaxRpcTimeoutDuration(Duration.ZERO)
                      .setTotalTimeoutDuration(Duration.ofMillis(300000L))
                      .build()));

      builder
          .updateDvrSessionOperationSettings()
          .setInitialCallSettings(
              UnaryCallSettings
                  .<UpdateDvrSessionRequest, OperationSnapshot>newUnaryCallSettingsBuilder()
                  .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_1_codes"))
                  .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_1_params"))
                  .build())
          .setResponseTransformer(
              ProtoOperationTransformers.ResponseTransformer.create(DvrSession.class))
          .setMetadataTransformer(
              ProtoOperationTransformers.MetadataTransformer.create(OperationMetadata.class))
          .setPollingAlgorithm(
              OperationTimedPollAlgorithm.create(
                  RetrySettings.newBuilder()
                      .setInitialRetryDelayDuration(Duration.ofMillis(5000L))
                      .setRetryDelayMultiplier(1.5)
                      .setMaxRetryDelayDuration(Duration.ofMillis(45000L))
                      .setInitialRpcTimeoutDuration(Duration.ZERO)
                      .setRpcTimeoutMultiplier(1.0)
                      .setMaxRpcTimeoutDuration(Duration.ZERO)
                      .setTotalTimeoutDuration(Duration.ofMillis(300000L))
                      .build()));

      builder
          .createAssetOperationSettings()
          .setInitialCallSettings(
              UnaryCallSettings.<CreateAssetRequest, OperationSnapshot>newUnaryCallSettingsBuilder()
                  .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_1_codes"))
                  .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_1_params"))
                  .build())
          .setResponseTransformer(
              ProtoOperationTransformers.ResponseTransformer.create(Asset.class))
          .setMetadataTransformer(
              ProtoOperationTransformers.MetadataTransformer.create(OperationMetadata.class))
          .setPollingAlgorithm(
              OperationTimedPollAlgorithm.create(
                  RetrySettings.newBuilder()
                      .setInitialRetryDelayDuration(Duration.ofMillis(5000L))
                      .setRetryDelayMultiplier(1.5)
                      .setMaxRetryDelayDuration(Duration.ofMillis(45000L))
                      .setInitialRpcTimeoutDuration(Duration.ZERO)
                      .setRpcTimeoutMultiplier(1.0)
                      .setMaxRpcTimeoutDuration(Duration.ZERO)
                      .setTotalTimeoutDuration(Duration.ofMillis(300000L))
                      .build()));

      builder
          .deleteAssetOperationSettings()
          .setInitialCallSettings(
              UnaryCallSettings.<DeleteAssetRequest, OperationSnapshot>newUnaryCallSettingsBuilder()
                  .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_1_codes"))
                  .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_1_params"))
                  .build())
          .setResponseTransformer(
              ProtoOperationTransformers.ResponseTransformer.create(Empty.class))
          .setMetadataTransformer(
              ProtoOperationTransformers.MetadataTransformer.create(OperationMetadata.class))
          .setPollingAlgorithm(
              OperationTimedPollAlgorithm.create(
                  RetrySettings.newBuilder()
                      .setInitialRetryDelayDuration(Duration.ofMillis(5000L))
                      .setRetryDelayMultiplier(1.5)
                      .setMaxRetryDelayDuration(Duration.ofMillis(45000L))
                      .setInitialRpcTimeoutDuration(Duration.ZERO)
                      .setRpcTimeoutMultiplier(1.0)
                      .setMaxRpcTimeoutDuration(Duration.ZERO)
                      .setTotalTimeoutDuration(Duration.ofMillis(300000L))
                      .build()));

      builder
          .updatePoolOperationSettings()
          .setInitialCallSettings(
              UnaryCallSettings.<UpdatePoolRequest, OperationSnapshot>newUnaryCallSettingsBuilder()
                  .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_1_codes"))
                  .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_1_params"))
                  .build())
          .setResponseTransformer(ProtoOperationTransformers.ResponseTransformer.create(Pool.class))
          .setMetadataTransformer(
              ProtoOperationTransformers.MetadataTransformer.create(OperationMetadata.class))
          .setPollingAlgorithm(
              OperationTimedPollAlgorithm.create(
                  RetrySettings.newBuilder()
                      .setInitialRetryDelayDuration(Duration.ofMillis(5000L))
                      .setRetryDelayMultiplier(1.5)
                      .setMaxRetryDelayDuration(Duration.ofMillis(45000L))
                      .setInitialRpcTimeoutDuration(Duration.ZERO)
                      .setRpcTimeoutMultiplier(1.0)
                      .setMaxRpcTimeoutDuration(Duration.ZERO)
                      .setTotalTimeoutDuration(Duration.ofMillis(300000L))
                      .build()));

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

    /** Returns the builder for the settings used for calls to createChannel. */
    public UnaryCallSettings.Builder<CreateChannelRequest, Operation> createChannelSettings() {
      return createChannelSettings;
    }

    /** Returns the builder for the settings used for calls to createChannel. */
    public OperationCallSettings.Builder<CreateChannelRequest, Channel, OperationMetadata>
        createChannelOperationSettings() {
      return createChannelOperationSettings;
    }

    /** Returns the builder for the settings used for calls to listChannels. */
    public PagedCallSettings.Builder<
            ListChannelsRequest, ListChannelsResponse, ListChannelsPagedResponse>
        listChannelsSettings() {
      return listChannelsSettings;
    }

    /** Returns the builder for the settings used for calls to getChannel. */
    public UnaryCallSettings.Builder<GetChannelRequest, Channel> getChannelSettings() {
      return getChannelSettings;
    }

    /** Returns the builder for the settings used for calls to deleteChannel. */
    public UnaryCallSettings.Builder<DeleteChannelRequest, Operation> deleteChannelSettings() {
      return deleteChannelSettings;
    }

    /** Returns the builder for the settings used for calls to deleteChannel. */
    public OperationCallSettings.Builder<DeleteChannelRequest, Empty, OperationMetadata>
        deleteChannelOperationSettings() {
      return deleteChannelOperationSettings;
    }

    /** Returns the builder for the settings used for calls to updateChannel. */
    public UnaryCallSettings.Builder<UpdateChannelRequest, Operation> updateChannelSettings() {
      return updateChannelSettings;
    }

    /** Returns the builder for the settings used for calls to updateChannel. */
    public OperationCallSettings.Builder<UpdateChannelRequest, Channel, OperationMetadata>
        updateChannelOperationSettings() {
      return updateChannelOperationSettings;
    }

    /** Returns the builder for the settings used for calls to startChannel. */
    public UnaryCallSettings.Builder<StartChannelRequest, Operation> startChannelSettings() {
      return startChannelSettings;
    }

    /** Returns the builder for the settings used for calls to startChannel. */
    public OperationCallSettings.Builder<
            StartChannelRequest, ChannelOperationResponse, OperationMetadata>
        startChannelOperationSettings() {
      return startChannelOperationSettings;
    }

    /** Returns the builder for the settings used for calls to stopChannel. */
    public UnaryCallSettings.Builder<StopChannelRequest, Operation> stopChannelSettings() {
      return stopChannelSettings;
    }

    /** Returns the builder for the settings used for calls to stopChannel. */
    public OperationCallSettings.Builder<
            StopChannelRequest, ChannelOperationResponse, OperationMetadata>
        stopChannelOperationSettings() {
      return stopChannelOperationSettings;
    }

    /** Returns the builder for the settings used for calls to startDistribution. */
    public UnaryCallSettings.Builder<StartDistributionRequest, Operation>
        startDistributionSettings() {
      return startDistributionSettings;
    }

    /** Returns the builder for the settings used for calls to startDistribution. */
    public OperationCallSettings.Builder<
            StartDistributionRequest, ChannelOperationResponse, OperationMetadata>
        startDistributionOperationSettings() {
      return startDistributionOperationSettings;
    }

    /** Returns the builder for the settings used for calls to stopDistribution. */
    public UnaryCallSettings.Builder<StopDistributionRequest, Operation>
        stopDistributionSettings() {
      return stopDistributionSettings;
    }

    /** Returns the builder for the settings used for calls to stopDistribution. */
    public OperationCallSettings.Builder<
            StopDistributionRequest, ChannelOperationResponse, OperationMetadata>
        stopDistributionOperationSettings() {
      return stopDistributionOperationSettings;
    }

    /** Returns the builder for the settings used for calls to createInput. */
    public UnaryCallSettings.Builder<CreateInputRequest, Operation> createInputSettings() {
      return createInputSettings;
    }

    /** Returns the builder for the settings used for calls to createInput. */
    public OperationCallSettings.Builder<CreateInputRequest, Input, OperationMetadata>
        createInputOperationSettings() {
      return createInputOperationSettings;
    }

    /** Returns the builder for the settings used for calls to listInputs. */
    public PagedCallSettings.Builder<ListInputsRequest, ListInputsResponse, ListInputsPagedResponse>
        listInputsSettings() {
      return listInputsSettings;
    }

    /** Returns the builder for the settings used for calls to getInput. */
    public UnaryCallSettings.Builder<GetInputRequest, Input> getInputSettings() {
      return getInputSettings;
    }

    /** Returns the builder for the settings used for calls to deleteInput. */
    public UnaryCallSettings.Builder<DeleteInputRequest, Operation> deleteInputSettings() {
      return deleteInputSettings;
    }

    /** Returns the builder for the settings used for calls to deleteInput. */
    public OperationCallSettings.Builder<DeleteInputRequest, Empty, OperationMetadata>
        deleteInputOperationSettings() {
      return deleteInputOperationSettings;
    }

    /** Returns the builder for the settings used for calls to updateInput. */
    public UnaryCallSettings.Builder<UpdateInputRequest, Operation> updateInputSettings() {
      return updateInputSettings;
    }

    /** Returns the builder for the settings used for calls to updateInput. */
    public OperationCallSettings.Builder<UpdateInputRequest, Input, OperationMetadata>
        updateInputOperationSettings() {
      return updateInputOperationSettings;
    }

    /** Returns the builder for the settings used for calls to previewInput. */
    public UnaryCallSettings.Builder<PreviewInputRequest, PreviewInputResponse>
        previewInputSettings() {
      return previewInputSettings;
    }

    /** Returns the builder for the settings used for calls to createEvent. */
    public UnaryCallSettings.Builder<CreateEventRequest, Event> createEventSettings() {
      return createEventSettings;
    }

    /** Returns the builder for the settings used for calls to listEvents. */
    public PagedCallSettings.Builder<ListEventsRequest, ListEventsResponse, ListEventsPagedResponse>
        listEventsSettings() {
      return listEventsSettings;
    }

    /** Returns the builder for the settings used for calls to getEvent. */
    public UnaryCallSettings.Builder<GetEventRequest, Event> getEventSettings() {
      return getEventSettings;
    }

    /** Returns the builder for the settings used for calls to deleteEvent. */
    public UnaryCallSettings.Builder<DeleteEventRequest, Empty> deleteEventSettings() {
      return deleteEventSettings;
    }

    /** Returns the builder for the settings used for calls to listClips. */
    public PagedCallSettings.Builder<ListClipsRequest, ListClipsResponse, ListClipsPagedResponse>
        listClipsSettings() {
      return listClipsSettings;
    }

    /** Returns the builder for the settings used for calls to getClip. */
    public UnaryCallSettings.Builder<GetClipRequest, Clip> getClipSettings() {
      return getClipSettings;
    }

    /** Returns the builder for the settings used for calls to createClip. */
    public UnaryCallSettings.Builder<CreateClipRequest, Operation> createClipSettings() {
      return createClipSettings;
    }

    /** Returns the builder for the settings used for calls to createClip. */
    public OperationCallSettings.Builder<CreateClipRequest, Clip, OperationMetadata>
        createClipOperationSettings() {
      return createClipOperationSettings;
    }

    /** Returns the builder for the settings used for calls to deleteClip. */
    public UnaryCallSettings.Builder<DeleteClipRequest, Operation> deleteClipSettings() {
      return deleteClipSettings;
    }

    /** Returns the builder for the settings used for calls to deleteClip. */
    public OperationCallSettings.Builder<DeleteClipRequest, Empty, OperationMetadata>
        deleteClipOperationSettings() {
      return deleteClipOperationSettings;
    }

    /** Returns the builder for the settings used for calls to createDvrSession. */
    public UnaryCallSettings.Builder<CreateDvrSessionRequest, Operation>
        createDvrSessionSettings() {
      return createDvrSessionSettings;
    }

    /** Returns the builder for the settings used for calls to createDvrSession. */
    public OperationCallSettings.Builder<CreateDvrSessionRequest, DvrSession, OperationMetadata>
        createDvrSessionOperationSettings() {
      return createDvrSessionOperationSettings;
    }

    /** Returns the builder for the settings used for calls to listDvrSessions. */
    public PagedCallSettings.Builder<
            ListDvrSessionsRequest, ListDvrSessionsResponse, ListDvrSessionsPagedResponse>
        listDvrSessionsSettings() {
      return listDvrSessionsSettings;
    }

    /** Returns the builder for the settings used for calls to getDvrSession. */
    public UnaryCallSettings.Builder<GetDvrSessionRequest, DvrSession> getDvrSessionSettings() {
      return getDvrSessionSettings;
    }

    /** Returns the builder for the settings used for calls to deleteDvrSession. */
    public UnaryCallSettings.Builder<DeleteDvrSessionRequest, Operation>
        deleteDvrSessionSettings() {
      return deleteDvrSessionSettings;
    }

    /** Returns the builder for the settings used for calls to deleteDvrSession. */
    public OperationCallSettings.Builder<DeleteDvrSessionRequest, Empty, OperationMetadata>
        deleteDvrSessionOperationSettings() {
      return deleteDvrSessionOperationSettings;
    }

    /** Returns the builder for the settings used for calls to updateDvrSession. */
    public UnaryCallSettings.Builder<UpdateDvrSessionRequest, Operation>
        updateDvrSessionSettings() {
      return updateDvrSessionSettings;
    }

    /** Returns the builder for the settings used for calls to updateDvrSession. */
    public OperationCallSettings.Builder<UpdateDvrSessionRequest, DvrSession, OperationMetadata>
        updateDvrSessionOperationSettings() {
      return updateDvrSessionOperationSettings;
    }

    /** Returns the builder for the settings used for calls to createAsset. */
    public UnaryCallSettings.Builder<CreateAssetRequest, Operation> createAssetSettings() {
      return createAssetSettings;
    }

    /** Returns the builder for the settings used for calls to createAsset. */
    public OperationCallSettings.Builder<CreateAssetRequest, Asset, OperationMetadata>
        createAssetOperationSettings() {
      return createAssetOperationSettings;
    }

    /** Returns the builder for the settings used for calls to deleteAsset. */
    public UnaryCallSettings.Builder<DeleteAssetRequest, Operation> deleteAssetSettings() {
      return deleteAssetSettings;
    }

    /** Returns the builder for the settings used for calls to deleteAsset. */
    public OperationCallSettings.Builder<DeleteAssetRequest, Empty, OperationMetadata>
        deleteAssetOperationSettings() {
      return deleteAssetOperationSettings;
    }

    /** Returns the builder for the settings used for calls to getAsset. */
    public UnaryCallSettings.Builder<GetAssetRequest, Asset> getAssetSettings() {
      return getAssetSettings;
    }

    /** Returns the builder for the settings used for calls to listAssets. */
    public PagedCallSettings.Builder<ListAssetsRequest, ListAssetsResponse, ListAssetsPagedResponse>
        listAssetsSettings() {
      return listAssetsSettings;
    }

    /** Returns the builder for the settings used for calls to getPool. */
    public UnaryCallSettings.Builder<GetPoolRequest, Pool> getPoolSettings() {
      return getPoolSettings;
    }

    /** Returns the builder for the settings used for calls to updatePool. */
    public UnaryCallSettings.Builder<UpdatePoolRequest, Operation> updatePoolSettings() {
      return updatePoolSettings;
    }

    /** Returns the builder for the settings used for calls to updatePool. */
    public OperationCallSettings.Builder<UpdatePoolRequest, Pool, OperationMetadata>
        updatePoolOperationSettings() {
      return updatePoolOperationSettings;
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
    public LivestreamServiceStubSettings build() throws IOException {
      return new LivestreamServiceStubSettings(this);
    }
  }
}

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

package com.google.chat.v1.stub;

import static com.google.chat.v1.ChatServiceClient.FindGroupChatsPagedResponse;
import static com.google.chat.v1.ChatServiceClient.ListCustomEmojisPagedResponse;
import static com.google.chat.v1.ChatServiceClient.ListMembershipsPagedResponse;
import static com.google.chat.v1.ChatServiceClient.ListMessagePinsPagedResponse;
import static com.google.chat.v1.ChatServiceClient.ListMessagesPagedResponse;
import static com.google.chat.v1.ChatServiceClient.ListReactionsPagedResponse;
import static com.google.chat.v1.ChatServiceClient.ListSectionItemsPagedResponse;
import static com.google.chat.v1.ChatServiceClient.ListSectionsPagedResponse;
import static com.google.chat.v1.ChatServiceClient.ListSpaceEventsPagedResponse;
import static com.google.chat.v1.ChatServiceClient.ListSpacesPagedResponse;
import static com.google.chat.v1.ChatServiceClient.ListThreadsPagedResponse;
import static com.google.chat.v1.ChatServiceClient.SearchMessagesPagedResponse;
import static com.google.chat.v1.ChatServiceClient.SearchSpacesPagedResponse;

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
import com.google.chat.v1.AppendStreamMessageContentRequest;
import com.google.chat.v1.Attachment;
import com.google.chat.v1.Availability;
import com.google.chat.v1.CommitStreamMessageRequest;
import com.google.chat.v1.CommitStreamMessageResponse;
import com.google.chat.v1.CompleteImportSpaceRequest;
import com.google.chat.v1.CompleteImportSpaceResponse;
import com.google.chat.v1.CreateCustomEmojiRequest;
import com.google.chat.v1.CreateMembershipRequest;
import com.google.chat.v1.CreateMessagePinRequest;
import com.google.chat.v1.CreateMessageRequest;
import com.google.chat.v1.CreateReactionRequest;
import com.google.chat.v1.CreateSectionRequest;
import com.google.chat.v1.CreateSpaceRequest;
import com.google.chat.v1.CreateStreamMessageRequest;
import com.google.chat.v1.CustomEmoji;
import com.google.chat.v1.DeleteCustomEmojiRequest;
import com.google.chat.v1.DeleteMembershipRequest;
import com.google.chat.v1.DeleteMessagePinRequest;
import com.google.chat.v1.DeleteMessageRequest;
import com.google.chat.v1.DeleteReactionRequest;
import com.google.chat.v1.DeleteSectionRequest;
import com.google.chat.v1.DeleteSpaceRequest;
import com.google.chat.v1.DeleteStreamMessageRequest;
import com.google.chat.v1.FindDirectMessageRequest;
import com.google.chat.v1.FindGroupChatsRequest;
import com.google.chat.v1.FindGroupChatsResponse;
import com.google.chat.v1.GetAttachmentRequest;
import com.google.chat.v1.GetAvailabilityRequest;
import com.google.chat.v1.GetCustomEmojiRequest;
import com.google.chat.v1.GetMembershipRequest;
import com.google.chat.v1.GetMessageRequest;
import com.google.chat.v1.GetSpaceEventRequest;
import com.google.chat.v1.GetSpaceNotificationSettingRequest;
import com.google.chat.v1.GetSpaceReadStateRequest;
import com.google.chat.v1.GetSpaceRequest;
import com.google.chat.v1.GetThreadReadStateRequest;
import com.google.chat.v1.GetThreadRequest;
import com.google.chat.v1.ListCustomEmojisRequest;
import com.google.chat.v1.ListCustomEmojisResponse;
import com.google.chat.v1.ListMembershipsRequest;
import com.google.chat.v1.ListMembershipsResponse;
import com.google.chat.v1.ListMessagePinsRequest;
import com.google.chat.v1.ListMessagePinsResponse;
import com.google.chat.v1.ListMessagesRequest;
import com.google.chat.v1.ListMessagesResponse;
import com.google.chat.v1.ListReactionsRequest;
import com.google.chat.v1.ListReactionsResponse;
import com.google.chat.v1.ListSectionItemsRequest;
import com.google.chat.v1.ListSectionItemsResponse;
import com.google.chat.v1.ListSectionsRequest;
import com.google.chat.v1.ListSectionsResponse;
import com.google.chat.v1.ListSpaceEventsRequest;
import com.google.chat.v1.ListSpaceEventsResponse;
import com.google.chat.v1.ListSpacesRequest;
import com.google.chat.v1.ListSpacesResponse;
import com.google.chat.v1.ListThreadsRequest;
import com.google.chat.v1.ListThreadsResponse;
import com.google.chat.v1.MarkAsActiveRequest;
import com.google.chat.v1.MarkAsAwayRequest;
import com.google.chat.v1.MarkAsDoNotDisturbRequest;
import com.google.chat.v1.Membership;
import com.google.chat.v1.Message;
import com.google.chat.v1.MessagePin;
import com.google.chat.v1.MoveSectionItemRequest;
import com.google.chat.v1.MoveSectionItemResponse;
import com.google.chat.v1.PositionSectionRequest;
import com.google.chat.v1.PositionSectionResponse;
import com.google.chat.v1.Reaction;
import com.google.chat.v1.ReplaceMessageCardsRequest;
import com.google.chat.v1.ReplaceMessageCardsResponse;
import com.google.chat.v1.SearchMessageResult;
import com.google.chat.v1.SearchMessagesRequest;
import com.google.chat.v1.SearchMessagesResponse;
import com.google.chat.v1.SearchSpacesRequest;
import com.google.chat.v1.SearchSpacesResponse;
import com.google.chat.v1.Section;
import com.google.chat.v1.SectionItem;
import com.google.chat.v1.SetUpSpaceRequest;
import com.google.chat.v1.Space;
import com.google.chat.v1.SpaceEvent;
import com.google.chat.v1.SpaceNotificationSetting;
import com.google.chat.v1.SpaceReadState;
import com.google.chat.v1.StreamMessage;
import com.google.chat.v1.Thread;
import com.google.chat.v1.ThreadReadState;
import com.google.chat.v1.UpdateAvailabilityRequest;
import com.google.chat.v1.UpdateMembershipRequest;
import com.google.chat.v1.UpdateMessageRequest;
import com.google.chat.v1.UpdateSectionRequest;
import com.google.chat.v1.UpdateSpaceNotificationSettingRequest;
import com.google.chat.v1.UpdateSpaceReadStateRequest;
import com.google.chat.v1.UpdateSpaceRequest;
import com.google.chat.v1.UpdateStreamMessageRequest;
import com.google.chat.v1.UpdateThreadReadStateRequest;
import com.google.chat.v1.UpdateThreadRequest;
import com.google.chat.v1.UploadAttachmentRequest;
import com.google.chat.v1.UploadAttachmentResponse;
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
 * Settings class to configure an instance of {@link ChatServiceStub}.
 *
 * <p>The default instance has everything set to sensible defaults:
 *
 * <ul>
 *   <li>The default service address (chat.googleapis.com) and default port (443) are used.
 *   <li>Credentials are acquired automatically through Application Default Credentials.
 *   <li>Retries are configured for idempotent methods but not for non-idempotent methods.
 * </ul>
 *
 * <p>The builder of this class is recursive, so contained classes are themselves builders. When
 * build() is called, the tree of builders is called to create the complete settings object.
 *
 * <p>For example, to set the <a
 * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.retrying.RetrySettings">RetrySettings</a>
 * of createMessage:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * ChatServiceStubSettings.Builder chatServiceSettingsBuilder =
 *     ChatServiceStubSettings.newBuilder();
 * chatServiceSettingsBuilder
 *     .createMessageSettings()
 *     .setRetrySettings(
 *         chatServiceSettingsBuilder
 *             .createMessageSettings()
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
 * ChatServiceStubSettings chatServiceSettings = chatServiceSettingsBuilder.build();
 * }</pre>
 *
 * <p>Please refer to the <a href="https://docs.cloud.google.com/java/docs/client-retries">Client
 * Side Retry Guide</a> for additional support in setting retries.
 */
@NullMarked
@Generated("by gapic-generator-java")
@SuppressWarnings("CanonicalDuration")
public class ChatServiceStubSettings extends StubSettings<ChatServiceStubSettings> {
  /** The default scopes of the service. */
  private static final ImmutableList<String> DEFAULT_SERVICE_SCOPES =
      ImmutableList.<String>builder()
          .add("https://www.googleapis.com/auth/chat.admin.delete")
          .add("https://www.googleapis.com/auth/chat.admin.memberships")
          .add("https://www.googleapis.com/auth/chat.admin.memberships.readonly")
          .add("https://www.googleapis.com/auth/chat.admin.spaces")
          .add("https://www.googleapis.com/auth/chat.admin.spaces.readonly")
          .add("https://www.googleapis.com/auth/chat.app.all.memberships.readonly")
          .add("https://www.googleapis.com/auth/chat.app.all.messages.readonly")
          .add("https://www.googleapis.com/auth/chat.app.all.spaces.readonly")
          .add("https://www.googleapis.com/auth/chat.app.delete")
          .add("https://www.googleapis.com/auth/chat.app.memberships")
          .add("https://www.googleapis.com/auth/chat.app.memberships.readonly")
          .add("https://www.googleapis.com/auth/chat.app.messages.readonly")
          .add("https://www.googleapis.com/auth/chat.app.spaces")
          .add("https://www.googleapis.com/auth/chat.app.spaces.create")
          .add("https://www.googleapis.com/auth/chat.app.spaces.readonly")
          .add("https://www.googleapis.com/auth/chat.bot")
          .add("https://www.googleapis.com/auth/chat.customemojis")
          .add("https://www.googleapis.com/auth/chat.customemojis.readonly")
          .add("https://www.googleapis.com/auth/chat.delete")
          .add("https://www.googleapis.com/auth/chat.import")
          .add("https://www.googleapis.com/auth/chat.memberships")
          .add("https://www.googleapis.com/auth/chat.memberships.app")
          .add("https://www.googleapis.com/auth/chat.memberships.readonly")
          .add("https://www.googleapis.com/auth/chat.messages")
          .add("https://www.googleapis.com/auth/chat.messages.create")
          .add("https://www.googleapis.com/auth/chat.messages.reactions")
          .add("https://www.googleapis.com/auth/chat.messages.reactions.create")
          .add("https://www.googleapis.com/auth/chat.messages.reactions.readonly")
          .add("https://www.googleapis.com/auth/chat.messages.readonly")
          .add("https://www.googleapis.com/auth/chat.spaces")
          .add("https://www.googleapis.com/auth/chat.spaces.create")
          .add("https://www.googleapis.com/auth/chat.spaces.pins")
          .add("https://www.googleapis.com/auth/chat.spaces.pins.readonly")
          .add("https://www.googleapis.com/auth/chat.spaces.readonly")
          .add("https://www.googleapis.com/auth/chat.users.availability")
          .add("https://www.googleapis.com/auth/chat.users.availability.readonly")
          .add("https://www.googleapis.com/auth/chat.users.readstate")
          .add("https://www.googleapis.com/auth/chat.users.readstate.readonly")
          .add("https://www.googleapis.com/auth/chat.users.sections")
          .add("https://www.googleapis.com/auth/chat.users.sections.readonly")
          .add("https://www.googleapis.com/auth/chat.users.spacesettings")
          .build();

  private final UnaryCallSettings<CreateMessageRequest, Message> createMessageSettings;
  private final PagedCallSettings<
          ListMessagesRequest, ListMessagesResponse, ListMessagesPagedResponse>
      listMessagesSettings;
  private final PagedCallSettings<
          ListMembershipsRequest, ListMembershipsResponse, ListMembershipsPagedResponse>
      listMembershipsSettings;
  private final UnaryCallSettings<GetMembershipRequest, Membership> getMembershipSettings;
  private final UnaryCallSettings<GetMessageRequest, Message> getMessageSettings;
  private final UnaryCallSettings<UpdateMessageRequest, Message> updateMessageSettings;
  private final UnaryCallSettings<DeleteMessageRequest, Empty> deleteMessageSettings;
  private final PagedCallSettings<
          SearchMessagesRequest, SearchMessagesResponse, SearchMessagesPagedResponse>
      searchMessagesSettings;
  private final UnaryCallSettings<CreateStreamMessageRequest, StreamMessage>
      createStreamMessageSettings;
  private final UnaryCallSettings<AppendStreamMessageContentRequest, StreamMessage>
      appendStreamMessageContentSettings;
  private final UnaryCallSettings<UpdateStreamMessageRequest, StreamMessage>
      updateStreamMessageSettings;
  private final UnaryCallSettings<CommitStreamMessageRequest, CommitStreamMessageResponse>
      commitStreamMessageSettings;
  private final UnaryCallSettings<DeleteStreamMessageRequest, Empty> deleteStreamMessageSettings;
  private final UnaryCallSettings<GetAttachmentRequest, Attachment> getAttachmentSettings;
  private final UnaryCallSettings<UploadAttachmentRequest, UploadAttachmentResponse>
      uploadAttachmentSettings;
  private final PagedCallSettings<ListSpacesRequest, ListSpacesResponse, ListSpacesPagedResponse>
      listSpacesSettings;
  private final PagedCallSettings<
          SearchSpacesRequest, SearchSpacesResponse, SearchSpacesPagedResponse>
      searchSpacesSettings;
  private final UnaryCallSettings<GetSpaceRequest, Space> getSpaceSettings;
  private final UnaryCallSettings<CreateSpaceRequest, Space> createSpaceSettings;
  private final UnaryCallSettings<SetUpSpaceRequest, Space> setUpSpaceSettings;
  private final UnaryCallSettings<UpdateSpaceRequest, Space> updateSpaceSettings;
  private final UnaryCallSettings<DeleteSpaceRequest, Empty> deleteSpaceSettings;
  private final UnaryCallSettings<CompleteImportSpaceRequest, CompleteImportSpaceResponse>
      completeImportSpaceSettings;
  private final UnaryCallSettings<FindDirectMessageRequest, Space> findDirectMessageSettings;
  private final PagedCallSettings<
          FindGroupChatsRequest, FindGroupChatsResponse, FindGroupChatsPagedResponse>
      findGroupChatsSettings;
  private final UnaryCallSettings<CreateMembershipRequest, Membership> createMembershipSettings;
  private final UnaryCallSettings<UpdateMembershipRequest, Membership> updateMembershipSettings;
  private final UnaryCallSettings<DeleteMembershipRequest, Membership> deleteMembershipSettings;
  private final UnaryCallSettings<CreateReactionRequest, Reaction> createReactionSettings;
  private final PagedCallSettings<
          ListReactionsRequest, ListReactionsResponse, ListReactionsPagedResponse>
      listReactionsSettings;
  private final UnaryCallSettings<DeleteReactionRequest, Empty> deleteReactionSettings;
  private final PagedCallSettings<
          ListMessagePinsRequest, ListMessagePinsResponse, ListMessagePinsPagedResponse>
      listMessagePinsSettings;
  private final UnaryCallSettings<CreateMessagePinRequest, MessagePin> createMessagePinSettings;
  private final UnaryCallSettings<DeleteMessagePinRequest, Empty> deleteMessagePinSettings;
  private final UnaryCallSettings<CreateCustomEmojiRequest, CustomEmoji> createCustomEmojiSettings;
  private final UnaryCallSettings<GetCustomEmojiRequest, CustomEmoji> getCustomEmojiSettings;
  private final PagedCallSettings<
          ListCustomEmojisRequest, ListCustomEmojisResponse, ListCustomEmojisPagedResponse>
      listCustomEmojisSettings;
  private final UnaryCallSettings<DeleteCustomEmojiRequest, Empty> deleteCustomEmojiSettings;
  private final UnaryCallSettings<GetSpaceReadStateRequest, SpaceReadState>
      getSpaceReadStateSettings;
  private final UnaryCallSettings<UpdateSpaceReadStateRequest, SpaceReadState>
      updateSpaceReadStateSettings;
  private final UnaryCallSettings<UpdateThreadReadStateRequest, ThreadReadState>
      updateThreadReadStateSettings;
  private final UnaryCallSettings<GetThreadReadStateRequest, ThreadReadState>
      getThreadReadStateSettings;
  private final UnaryCallSettings<GetThreadRequest, Thread> getThreadSettings;
  private final UnaryCallSettings<UpdateThreadRequest, Thread> updateThreadSettings;
  private final PagedCallSettings<ListThreadsRequest, ListThreadsResponse, ListThreadsPagedResponse>
      listThreadsSettings;
  private final UnaryCallSettings<GetAvailabilityRequest, Availability> getAvailabilitySettings;
  private final UnaryCallSettings<MarkAsActiveRequest, Availability> markAsActiveSettings;
  private final UnaryCallSettings<MarkAsAwayRequest, Availability> markAsAwaySettings;
  private final UnaryCallSettings<MarkAsDoNotDisturbRequest, Availability>
      markAsDoNotDisturbSettings;
  private final UnaryCallSettings<UpdateAvailabilityRequest, Availability>
      updateAvailabilitySettings;
  private final UnaryCallSettings<GetSpaceEventRequest, SpaceEvent> getSpaceEventSettings;
  private final PagedCallSettings<
          ListSpaceEventsRequest, ListSpaceEventsResponse, ListSpaceEventsPagedResponse>
      listSpaceEventsSettings;
  private final UnaryCallSettings<GetSpaceNotificationSettingRequest, SpaceNotificationSetting>
      getSpaceNotificationSettingSettings;
  private final UnaryCallSettings<UpdateSpaceNotificationSettingRequest, SpaceNotificationSetting>
      updateSpaceNotificationSettingSettings;
  private final UnaryCallSettings<CreateSectionRequest, Section> createSectionSettings;
  private final UnaryCallSettings<DeleteSectionRequest, Empty> deleteSectionSettings;
  private final UnaryCallSettings<UpdateSectionRequest, Section> updateSectionSettings;
  private final PagedCallSettings<
          ListSectionsRequest, ListSectionsResponse, ListSectionsPagedResponse>
      listSectionsSettings;
  private final UnaryCallSettings<PositionSectionRequest, PositionSectionResponse>
      positionSectionSettings;
  private final PagedCallSettings<
          ListSectionItemsRequest, ListSectionItemsResponse, ListSectionItemsPagedResponse>
      listSectionItemsSettings;
  private final UnaryCallSettings<MoveSectionItemRequest, MoveSectionItemResponse>
      moveSectionItemSettings;
  private final UnaryCallSettings<ReplaceMessageCardsRequest, ReplaceMessageCardsResponse>
      replaceMessageCardsSettings;

  private static final PagedListDescriptor<ListMessagesRequest, ListMessagesResponse, Message>
      LIST_MESSAGES_PAGE_STR_DESC =
          new PagedListDescriptor<ListMessagesRequest, ListMessagesResponse, Message>() {
            @Override
            public String emptyToken() {
              return "";
            }

            @Override
            public ListMessagesRequest injectToken(ListMessagesRequest payload, String token) {
              return ListMessagesRequest.newBuilder(payload).setPageToken(token).build();
            }

            @Override
            public ListMessagesRequest injectPageSize(ListMessagesRequest payload, int pageSize) {
              return ListMessagesRequest.newBuilder(payload).setPageSize(pageSize).build();
            }

            @Override
            public Integer extractPageSize(ListMessagesRequest payload) {
              return payload.getPageSize();
            }

            @Override
            public String extractNextToken(ListMessagesResponse payload) {
              return payload.getNextPageToken();
            }

            @Override
            public Iterable<Message> extractResources(ListMessagesResponse payload) {
              return payload.getMessagesList();
            }
          };

  private static final PagedListDescriptor<
          ListMembershipsRequest, ListMembershipsResponse, Membership>
      LIST_MEMBERSHIPS_PAGE_STR_DESC =
          new PagedListDescriptor<ListMembershipsRequest, ListMembershipsResponse, Membership>() {
            @Override
            public String emptyToken() {
              return "";
            }

            @Override
            public ListMembershipsRequest injectToken(
                ListMembershipsRequest payload, String token) {
              return ListMembershipsRequest.newBuilder(payload).setPageToken(token).build();
            }

            @Override
            public ListMembershipsRequest injectPageSize(
                ListMembershipsRequest payload, int pageSize) {
              return ListMembershipsRequest.newBuilder(payload).setPageSize(pageSize).build();
            }

            @Override
            public Integer extractPageSize(ListMembershipsRequest payload) {
              return payload.getPageSize();
            }

            @Override
            public String extractNextToken(ListMembershipsResponse payload) {
              return payload.getNextPageToken();
            }

            @Override
            public Iterable<Membership> extractResources(ListMembershipsResponse payload) {
              return payload.getMembershipsList();
            }
          };

  private static final PagedListDescriptor<
          SearchMessagesRequest, SearchMessagesResponse, SearchMessageResult>
      SEARCH_MESSAGES_PAGE_STR_DESC =
          new PagedListDescriptor<
              SearchMessagesRequest, SearchMessagesResponse, SearchMessageResult>() {
            @Override
            public String emptyToken() {
              return "";
            }

            @Override
            public SearchMessagesRequest injectToken(SearchMessagesRequest payload, String token) {
              return SearchMessagesRequest.newBuilder(payload).setPageToken(token).build();
            }

            @Override
            public SearchMessagesRequest injectPageSize(
                SearchMessagesRequest payload, int pageSize) {
              return SearchMessagesRequest.newBuilder(payload).setPageSize(pageSize).build();
            }

            @Override
            public Integer extractPageSize(SearchMessagesRequest payload) {
              return payload.getPageSize();
            }

            @Override
            public String extractNextToken(SearchMessagesResponse payload) {
              return payload.getNextPageToken();
            }

            @Override
            public Iterable<SearchMessageResult> extractResources(SearchMessagesResponse payload) {
              return payload.getResultsList();
            }
          };

  private static final PagedListDescriptor<ListSpacesRequest, ListSpacesResponse, Space>
      LIST_SPACES_PAGE_STR_DESC =
          new PagedListDescriptor<ListSpacesRequest, ListSpacesResponse, Space>() {
            @Override
            public String emptyToken() {
              return "";
            }

            @Override
            public ListSpacesRequest injectToken(ListSpacesRequest payload, String token) {
              return ListSpacesRequest.newBuilder(payload).setPageToken(token).build();
            }

            @Override
            public ListSpacesRequest injectPageSize(ListSpacesRequest payload, int pageSize) {
              return ListSpacesRequest.newBuilder(payload).setPageSize(pageSize).build();
            }

            @Override
            public Integer extractPageSize(ListSpacesRequest payload) {
              return payload.getPageSize();
            }

            @Override
            public String extractNextToken(ListSpacesResponse payload) {
              return payload.getNextPageToken();
            }

            @Override
            public Iterable<Space> extractResources(ListSpacesResponse payload) {
              return payload.getSpacesList();
            }
          };

  private static final PagedListDescriptor<SearchSpacesRequest, SearchSpacesResponse, Space>
      SEARCH_SPACES_PAGE_STR_DESC =
          new PagedListDescriptor<SearchSpacesRequest, SearchSpacesResponse, Space>() {
            @Override
            public String emptyToken() {
              return "";
            }

            @Override
            public SearchSpacesRequest injectToken(SearchSpacesRequest payload, String token) {
              return SearchSpacesRequest.newBuilder(payload).setPageToken(token).build();
            }

            @Override
            public SearchSpacesRequest injectPageSize(SearchSpacesRequest payload, int pageSize) {
              return SearchSpacesRequest.newBuilder(payload).setPageSize(pageSize).build();
            }

            @Override
            public Integer extractPageSize(SearchSpacesRequest payload) {
              return payload.getPageSize();
            }

            @Override
            public String extractNextToken(SearchSpacesResponse payload) {
              return payload.getNextPageToken();
            }

            @Override
            public Iterable<Space> extractResources(SearchSpacesResponse payload) {
              return payload.getSpacesList();
            }
          };

  private static final PagedListDescriptor<FindGroupChatsRequest, FindGroupChatsResponse, Space>
      FIND_GROUP_CHATS_PAGE_STR_DESC =
          new PagedListDescriptor<FindGroupChatsRequest, FindGroupChatsResponse, Space>() {
            @Override
            public String emptyToken() {
              return "";
            }

            @Override
            public FindGroupChatsRequest injectToken(FindGroupChatsRequest payload, String token) {
              return FindGroupChatsRequest.newBuilder(payload).setPageToken(token).build();
            }

            @Override
            public FindGroupChatsRequest injectPageSize(
                FindGroupChatsRequest payload, int pageSize) {
              return FindGroupChatsRequest.newBuilder(payload).setPageSize(pageSize).build();
            }

            @Override
            public Integer extractPageSize(FindGroupChatsRequest payload) {
              return payload.getPageSize();
            }

            @Override
            public String extractNextToken(FindGroupChatsResponse payload) {
              return payload.getNextPageToken();
            }

            @Override
            public Iterable<Space> extractResources(FindGroupChatsResponse payload) {
              return payload.getSpacesList();
            }
          };

  private static final PagedListDescriptor<ListReactionsRequest, ListReactionsResponse, Reaction>
      LIST_REACTIONS_PAGE_STR_DESC =
          new PagedListDescriptor<ListReactionsRequest, ListReactionsResponse, Reaction>() {
            @Override
            public String emptyToken() {
              return "";
            }

            @Override
            public ListReactionsRequest injectToken(ListReactionsRequest payload, String token) {
              return ListReactionsRequest.newBuilder(payload).setPageToken(token).build();
            }

            @Override
            public ListReactionsRequest injectPageSize(ListReactionsRequest payload, int pageSize) {
              return ListReactionsRequest.newBuilder(payload).setPageSize(pageSize).build();
            }

            @Override
            public Integer extractPageSize(ListReactionsRequest payload) {
              return payload.getPageSize();
            }

            @Override
            public String extractNextToken(ListReactionsResponse payload) {
              return payload.getNextPageToken();
            }

            @Override
            public Iterable<Reaction> extractResources(ListReactionsResponse payload) {
              return payload.getReactionsList();
            }
          };

  private static final PagedListDescriptor<
          ListMessagePinsRequest, ListMessagePinsResponse, MessagePin>
      LIST_MESSAGE_PINS_PAGE_STR_DESC =
          new PagedListDescriptor<ListMessagePinsRequest, ListMessagePinsResponse, MessagePin>() {
            @Override
            public String emptyToken() {
              return "";
            }

            @Override
            public ListMessagePinsRequest injectToken(
                ListMessagePinsRequest payload, String token) {
              return ListMessagePinsRequest.newBuilder(payload).setPageToken(token).build();
            }

            @Override
            public ListMessagePinsRequest injectPageSize(
                ListMessagePinsRequest payload, int pageSize) {
              return ListMessagePinsRequest.newBuilder(payload).setPageSize(pageSize).build();
            }

            @Override
            public Integer extractPageSize(ListMessagePinsRequest payload) {
              return payload.getPageSize();
            }

            @Override
            public String extractNextToken(ListMessagePinsResponse payload) {
              return payload.getNextPageToken();
            }

            @Override
            public Iterable<MessagePin> extractResources(ListMessagePinsResponse payload) {
              return payload.getMessagePinsList();
            }
          };

  private static final PagedListDescriptor<
          ListCustomEmojisRequest, ListCustomEmojisResponse, CustomEmoji>
      LIST_CUSTOM_EMOJIS_PAGE_STR_DESC =
          new PagedListDescriptor<
              ListCustomEmojisRequest, ListCustomEmojisResponse, CustomEmoji>() {
            @Override
            public String emptyToken() {
              return "";
            }

            @Override
            public ListCustomEmojisRequest injectToken(
                ListCustomEmojisRequest payload, String token) {
              return ListCustomEmojisRequest.newBuilder(payload).setPageToken(token).build();
            }

            @Override
            public ListCustomEmojisRequest injectPageSize(
                ListCustomEmojisRequest payload, int pageSize) {
              return ListCustomEmojisRequest.newBuilder(payload).setPageSize(pageSize).build();
            }

            @Override
            public Integer extractPageSize(ListCustomEmojisRequest payload) {
              return payload.getPageSize();
            }

            @Override
            public String extractNextToken(ListCustomEmojisResponse payload) {
              return payload.getNextPageToken();
            }

            @Override
            public Iterable<CustomEmoji> extractResources(ListCustomEmojisResponse payload) {
              return payload.getCustomEmojisList();
            }
          };

  private static final PagedListDescriptor<ListThreadsRequest, ListThreadsResponse, Thread>
      LIST_THREADS_PAGE_STR_DESC =
          new PagedListDescriptor<ListThreadsRequest, ListThreadsResponse, Thread>() {
            @Override
            public String emptyToken() {
              return "";
            }

            @Override
            public ListThreadsRequest injectToken(ListThreadsRequest payload, String token) {
              return ListThreadsRequest.newBuilder(payload).setPageToken(token).build();
            }

            @Override
            public ListThreadsRequest injectPageSize(ListThreadsRequest payload, int pageSize) {
              return ListThreadsRequest.newBuilder(payload).setPageSize(pageSize).build();
            }

            @Override
            public Integer extractPageSize(ListThreadsRequest payload) {
              return payload.getPageSize();
            }

            @Override
            public String extractNextToken(ListThreadsResponse payload) {
              return payload.getNextPageToken();
            }

            @Override
            public Iterable<Thread> extractResources(ListThreadsResponse payload) {
              return payload.getThreadsList();
            }
          };

  private static final PagedListDescriptor<
          ListSpaceEventsRequest, ListSpaceEventsResponse, SpaceEvent>
      LIST_SPACE_EVENTS_PAGE_STR_DESC =
          new PagedListDescriptor<ListSpaceEventsRequest, ListSpaceEventsResponse, SpaceEvent>() {
            @Override
            public String emptyToken() {
              return "";
            }

            @Override
            public ListSpaceEventsRequest injectToken(
                ListSpaceEventsRequest payload, String token) {
              return ListSpaceEventsRequest.newBuilder(payload).setPageToken(token).build();
            }

            @Override
            public ListSpaceEventsRequest injectPageSize(
                ListSpaceEventsRequest payload, int pageSize) {
              return ListSpaceEventsRequest.newBuilder(payload).setPageSize(pageSize).build();
            }

            @Override
            public Integer extractPageSize(ListSpaceEventsRequest payload) {
              return payload.getPageSize();
            }

            @Override
            public String extractNextToken(ListSpaceEventsResponse payload) {
              return payload.getNextPageToken();
            }

            @Override
            public Iterable<SpaceEvent> extractResources(ListSpaceEventsResponse payload) {
              return payload.getSpaceEventsList();
            }
          };

  private static final PagedListDescriptor<ListSectionsRequest, ListSectionsResponse, Section>
      LIST_SECTIONS_PAGE_STR_DESC =
          new PagedListDescriptor<ListSectionsRequest, ListSectionsResponse, Section>() {
            @Override
            public String emptyToken() {
              return "";
            }

            @Override
            public ListSectionsRequest injectToken(ListSectionsRequest payload, String token) {
              return ListSectionsRequest.newBuilder(payload).setPageToken(token).build();
            }

            @Override
            public ListSectionsRequest injectPageSize(ListSectionsRequest payload, int pageSize) {
              return ListSectionsRequest.newBuilder(payload).setPageSize(pageSize).build();
            }

            @Override
            public Integer extractPageSize(ListSectionsRequest payload) {
              return payload.getPageSize();
            }

            @Override
            public String extractNextToken(ListSectionsResponse payload) {
              return payload.getNextPageToken();
            }

            @Override
            public Iterable<Section> extractResources(ListSectionsResponse payload) {
              return payload.getSectionsList();
            }
          };

  private static final PagedListDescriptor<
          ListSectionItemsRequest, ListSectionItemsResponse, SectionItem>
      LIST_SECTION_ITEMS_PAGE_STR_DESC =
          new PagedListDescriptor<
              ListSectionItemsRequest, ListSectionItemsResponse, SectionItem>() {
            @Override
            public String emptyToken() {
              return "";
            }

            @Override
            public ListSectionItemsRequest injectToken(
                ListSectionItemsRequest payload, String token) {
              return ListSectionItemsRequest.newBuilder(payload).setPageToken(token).build();
            }

            @Override
            public ListSectionItemsRequest injectPageSize(
                ListSectionItemsRequest payload, int pageSize) {
              return ListSectionItemsRequest.newBuilder(payload).setPageSize(pageSize).build();
            }

            @Override
            public Integer extractPageSize(ListSectionItemsRequest payload) {
              return payload.getPageSize();
            }

            @Override
            public String extractNextToken(ListSectionItemsResponse payload) {
              return payload.getNextPageToken();
            }

            @Override
            public Iterable<SectionItem> extractResources(ListSectionItemsResponse payload) {
              return payload.getSectionItemsList();
            }
          };

  private static final PagedListResponseFactory<
          ListMessagesRequest, ListMessagesResponse, ListMessagesPagedResponse>
      LIST_MESSAGES_PAGE_STR_FACT =
          new PagedListResponseFactory<
              ListMessagesRequest, ListMessagesResponse, ListMessagesPagedResponse>() {
            @Override
            public ApiFuture<ListMessagesPagedResponse> getFuturePagedResponse(
                UnaryCallable<ListMessagesRequest, ListMessagesResponse> callable,
                ListMessagesRequest request,
                ApiCallContext context,
                ApiFuture<ListMessagesResponse> futureResponse) {
              PageContext<ListMessagesRequest, ListMessagesResponse, Message> pageContext =
                  PageContext.create(callable, LIST_MESSAGES_PAGE_STR_DESC, request, context);
              return ListMessagesPagedResponse.createAsync(pageContext, futureResponse);
            }
          };

  private static final PagedListResponseFactory<
          ListMembershipsRequest, ListMembershipsResponse, ListMembershipsPagedResponse>
      LIST_MEMBERSHIPS_PAGE_STR_FACT =
          new PagedListResponseFactory<
              ListMembershipsRequest, ListMembershipsResponse, ListMembershipsPagedResponse>() {
            @Override
            public ApiFuture<ListMembershipsPagedResponse> getFuturePagedResponse(
                UnaryCallable<ListMembershipsRequest, ListMembershipsResponse> callable,
                ListMembershipsRequest request,
                ApiCallContext context,
                ApiFuture<ListMembershipsResponse> futureResponse) {
              PageContext<ListMembershipsRequest, ListMembershipsResponse, Membership> pageContext =
                  PageContext.create(callable, LIST_MEMBERSHIPS_PAGE_STR_DESC, request, context);
              return ListMembershipsPagedResponse.createAsync(pageContext, futureResponse);
            }
          };

  private static final PagedListResponseFactory<
          SearchMessagesRequest, SearchMessagesResponse, SearchMessagesPagedResponse>
      SEARCH_MESSAGES_PAGE_STR_FACT =
          new PagedListResponseFactory<
              SearchMessagesRequest, SearchMessagesResponse, SearchMessagesPagedResponse>() {
            @Override
            public ApiFuture<SearchMessagesPagedResponse> getFuturePagedResponse(
                UnaryCallable<SearchMessagesRequest, SearchMessagesResponse> callable,
                SearchMessagesRequest request,
                ApiCallContext context,
                ApiFuture<SearchMessagesResponse> futureResponse) {
              PageContext<SearchMessagesRequest, SearchMessagesResponse, SearchMessageResult>
                  pageContext =
                      PageContext.create(callable, SEARCH_MESSAGES_PAGE_STR_DESC, request, context);
              return SearchMessagesPagedResponse.createAsync(pageContext, futureResponse);
            }
          };

  private static final PagedListResponseFactory<
          ListSpacesRequest, ListSpacesResponse, ListSpacesPagedResponse>
      LIST_SPACES_PAGE_STR_FACT =
          new PagedListResponseFactory<
              ListSpacesRequest, ListSpacesResponse, ListSpacesPagedResponse>() {
            @Override
            public ApiFuture<ListSpacesPagedResponse> getFuturePagedResponse(
                UnaryCallable<ListSpacesRequest, ListSpacesResponse> callable,
                ListSpacesRequest request,
                ApiCallContext context,
                ApiFuture<ListSpacesResponse> futureResponse) {
              PageContext<ListSpacesRequest, ListSpacesResponse, Space> pageContext =
                  PageContext.create(callable, LIST_SPACES_PAGE_STR_DESC, request, context);
              return ListSpacesPagedResponse.createAsync(pageContext, futureResponse);
            }
          };

  private static final PagedListResponseFactory<
          SearchSpacesRequest, SearchSpacesResponse, SearchSpacesPagedResponse>
      SEARCH_SPACES_PAGE_STR_FACT =
          new PagedListResponseFactory<
              SearchSpacesRequest, SearchSpacesResponse, SearchSpacesPagedResponse>() {
            @Override
            public ApiFuture<SearchSpacesPagedResponse> getFuturePagedResponse(
                UnaryCallable<SearchSpacesRequest, SearchSpacesResponse> callable,
                SearchSpacesRequest request,
                ApiCallContext context,
                ApiFuture<SearchSpacesResponse> futureResponse) {
              PageContext<SearchSpacesRequest, SearchSpacesResponse, Space> pageContext =
                  PageContext.create(callable, SEARCH_SPACES_PAGE_STR_DESC, request, context);
              return SearchSpacesPagedResponse.createAsync(pageContext, futureResponse);
            }
          };

  private static final PagedListResponseFactory<
          FindGroupChatsRequest, FindGroupChatsResponse, FindGroupChatsPagedResponse>
      FIND_GROUP_CHATS_PAGE_STR_FACT =
          new PagedListResponseFactory<
              FindGroupChatsRequest, FindGroupChatsResponse, FindGroupChatsPagedResponse>() {
            @Override
            public ApiFuture<FindGroupChatsPagedResponse> getFuturePagedResponse(
                UnaryCallable<FindGroupChatsRequest, FindGroupChatsResponse> callable,
                FindGroupChatsRequest request,
                ApiCallContext context,
                ApiFuture<FindGroupChatsResponse> futureResponse) {
              PageContext<FindGroupChatsRequest, FindGroupChatsResponse, Space> pageContext =
                  PageContext.create(callable, FIND_GROUP_CHATS_PAGE_STR_DESC, request, context);
              return FindGroupChatsPagedResponse.createAsync(pageContext, futureResponse);
            }
          };

  private static final PagedListResponseFactory<
          ListReactionsRequest, ListReactionsResponse, ListReactionsPagedResponse>
      LIST_REACTIONS_PAGE_STR_FACT =
          new PagedListResponseFactory<
              ListReactionsRequest, ListReactionsResponse, ListReactionsPagedResponse>() {
            @Override
            public ApiFuture<ListReactionsPagedResponse> getFuturePagedResponse(
                UnaryCallable<ListReactionsRequest, ListReactionsResponse> callable,
                ListReactionsRequest request,
                ApiCallContext context,
                ApiFuture<ListReactionsResponse> futureResponse) {
              PageContext<ListReactionsRequest, ListReactionsResponse, Reaction> pageContext =
                  PageContext.create(callable, LIST_REACTIONS_PAGE_STR_DESC, request, context);
              return ListReactionsPagedResponse.createAsync(pageContext, futureResponse);
            }
          };

  private static final PagedListResponseFactory<
          ListMessagePinsRequest, ListMessagePinsResponse, ListMessagePinsPagedResponse>
      LIST_MESSAGE_PINS_PAGE_STR_FACT =
          new PagedListResponseFactory<
              ListMessagePinsRequest, ListMessagePinsResponse, ListMessagePinsPagedResponse>() {
            @Override
            public ApiFuture<ListMessagePinsPagedResponse> getFuturePagedResponse(
                UnaryCallable<ListMessagePinsRequest, ListMessagePinsResponse> callable,
                ListMessagePinsRequest request,
                ApiCallContext context,
                ApiFuture<ListMessagePinsResponse> futureResponse) {
              PageContext<ListMessagePinsRequest, ListMessagePinsResponse, MessagePin> pageContext =
                  PageContext.create(callable, LIST_MESSAGE_PINS_PAGE_STR_DESC, request, context);
              return ListMessagePinsPagedResponse.createAsync(pageContext, futureResponse);
            }
          };

  private static final PagedListResponseFactory<
          ListCustomEmojisRequest, ListCustomEmojisResponse, ListCustomEmojisPagedResponse>
      LIST_CUSTOM_EMOJIS_PAGE_STR_FACT =
          new PagedListResponseFactory<
              ListCustomEmojisRequest, ListCustomEmojisResponse, ListCustomEmojisPagedResponse>() {
            @Override
            public ApiFuture<ListCustomEmojisPagedResponse> getFuturePagedResponse(
                UnaryCallable<ListCustomEmojisRequest, ListCustomEmojisResponse> callable,
                ListCustomEmojisRequest request,
                ApiCallContext context,
                ApiFuture<ListCustomEmojisResponse> futureResponse) {
              PageContext<ListCustomEmojisRequest, ListCustomEmojisResponse, CustomEmoji>
                  pageContext =
                      PageContext.create(
                          callable, LIST_CUSTOM_EMOJIS_PAGE_STR_DESC, request, context);
              return ListCustomEmojisPagedResponse.createAsync(pageContext, futureResponse);
            }
          };

  private static final PagedListResponseFactory<
          ListThreadsRequest, ListThreadsResponse, ListThreadsPagedResponse>
      LIST_THREADS_PAGE_STR_FACT =
          new PagedListResponseFactory<
              ListThreadsRequest, ListThreadsResponse, ListThreadsPagedResponse>() {
            @Override
            public ApiFuture<ListThreadsPagedResponse> getFuturePagedResponse(
                UnaryCallable<ListThreadsRequest, ListThreadsResponse> callable,
                ListThreadsRequest request,
                ApiCallContext context,
                ApiFuture<ListThreadsResponse> futureResponse) {
              PageContext<ListThreadsRequest, ListThreadsResponse, Thread> pageContext =
                  PageContext.create(callable, LIST_THREADS_PAGE_STR_DESC, request, context);
              return ListThreadsPagedResponse.createAsync(pageContext, futureResponse);
            }
          };

  private static final PagedListResponseFactory<
          ListSpaceEventsRequest, ListSpaceEventsResponse, ListSpaceEventsPagedResponse>
      LIST_SPACE_EVENTS_PAGE_STR_FACT =
          new PagedListResponseFactory<
              ListSpaceEventsRequest, ListSpaceEventsResponse, ListSpaceEventsPagedResponse>() {
            @Override
            public ApiFuture<ListSpaceEventsPagedResponse> getFuturePagedResponse(
                UnaryCallable<ListSpaceEventsRequest, ListSpaceEventsResponse> callable,
                ListSpaceEventsRequest request,
                ApiCallContext context,
                ApiFuture<ListSpaceEventsResponse> futureResponse) {
              PageContext<ListSpaceEventsRequest, ListSpaceEventsResponse, SpaceEvent> pageContext =
                  PageContext.create(callable, LIST_SPACE_EVENTS_PAGE_STR_DESC, request, context);
              return ListSpaceEventsPagedResponse.createAsync(pageContext, futureResponse);
            }
          };

  private static final PagedListResponseFactory<
          ListSectionsRequest, ListSectionsResponse, ListSectionsPagedResponse>
      LIST_SECTIONS_PAGE_STR_FACT =
          new PagedListResponseFactory<
              ListSectionsRequest, ListSectionsResponse, ListSectionsPagedResponse>() {
            @Override
            public ApiFuture<ListSectionsPagedResponse> getFuturePagedResponse(
                UnaryCallable<ListSectionsRequest, ListSectionsResponse> callable,
                ListSectionsRequest request,
                ApiCallContext context,
                ApiFuture<ListSectionsResponse> futureResponse) {
              PageContext<ListSectionsRequest, ListSectionsResponse, Section> pageContext =
                  PageContext.create(callable, LIST_SECTIONS_PAGE_STR_DESC, request, context);
              return ListSectionsPagedResponse.createAsync(pageContext, futureResponse);
            }
          };

  private static final PagedListResponseFactory<
          ListSectionItemsRequest, ListSectionItemsResponse, ListSectionItemsPagedResponse>
      LIST_SECTION_ITEMS_PAGE_STR_FACT =
          new PagedListResponseFactory<
              ListSectionItemsRequest, ListSectionItemsResponse, ListSectionItemsPagedResponse>() {
            @Override
            public ApiFuture<ListSectionItemsPagedResponse> getFuturePagedResponse(
                UnaryCallable<ListSectionItemsRequest, ListSectionItemsResponse> callable,
                ListSectionItemsRequest request,
                ApiCallContext context,
                ApiFuture<ListSectionItemsResponse> futureResponse) {
              PageContext<ListSectionItemsRequest, ListSectionItemsResponse, SectionItem>
                  pageContext =
                      PageContext.create(
                          callable, LIST_SECTION_ITEMS_PAGE_STR_DESC, request, context);
              return ListSectionItemsPagedResponse.createAsync(pageContext, futureResponse);
            }
          };

  /** Returns the object with the settings used for calls to createMessage. */
  public UnaryCallSettings<CreateMessageRequest, Message> createMessageSettings() {
    return createMessageSettings;
  }

  /** Returns the object with the settings used for calls to listMessages. */
  public PagedCallSettings<ListMessagesRequest, ListMessagesResponse, ListMessagesPagedResponse>
      listMessagesSettings() {
    return listMessagesSettings;
  }

  /** Returns the object with the settings used for calls to listMemberships. */
  public PagedCallSettings<
          ListMembershipsRequest, ListMembershipsResponse, ListMembershipsPagedResponse>
      listMembershipsSettings() {
    return listMembershipsSettings;
  }

  /** Returns the object with the settings used for calls to getMembership. */
  public UnaryCallSettings<GetMembershipRequest, Membership> getMembershipSettings() {
    return getMembershipSettings;
  }

  /** Returns the object with the settings used for calls to getMessage. */
  public UnaryCallSettings<GetMessageRequest, Message> getMessageSettings() {
    return getMessageSettings;
  }

  /** Returns the object with the settings used for calls to updateMessage. */
  public UnaryCallSettings<UpdateMessageRequest, Message> updateMessageSettings() {
    return updateMessageSettings;
  }

  /** Returns the object with the settings used for calls to deleteMessage. */
  public UnaryCallSettings<DeleteMessageRequest, Empty> deleteMessageSettings() {
    return deleteMessageSettings;
  }

  /** Returns the object with the settings used for calls to searchMessages. */
  public PagedCallSettings<
          SearchMessagesRequest, SearchMessagesResponse, SearchMessagesPagedResponse>
      searchMessagesSettings() {
    return searchMessagesSettings;
  }

  /** Returns the object with the settings used for calls to createStreamMessage. */
  public UnaryCallSettings<CreateStreamMessageRequest, StreamMessage>
      createStreamMessageSettings() {
    return createStreamMessageSettings;
  }

  /** Returns the object with the settings used for calls to appendStreamMessageContent. */
  public UnaryCallSettings<AppendStreamMessageContentRequest, StreamMessage>
      appendStreamMessageContentSettings() {
    return appendStreamMessageContentSettings;
  }

  /** Returns the object with the settings used for calls to updateStreamMessage. */
  public UnaryCallSettings<UpdateStreamMessageRequest, StreamMessage>
      updateStreamMessageSettings() {
    return updateStreamMessageSettings;
  }

  /** Returns the object with the settings used for calls to commitStreamMessage. */
  public UnaryCallSettings<CommitStreamMessageRequest, CommitStreamMessageResponse>
      commitStreamMessageSettings() {
    return commitStreamMessageSettings;
  }

  /** Returns the object with the settings used for calls to deleteStreamMessage. */
  public UnaryCallSettings<DeleteStreamMessageRequest, Empty> deleteStreamMessageSettings() {
    return deleteStreamMessageSettings;
  }

  /** Returns the object with the settings used for calls to getAttachment. */
  public UnaryCallSettings<GetAttachmentRequest, Attachment> getAttachmentSettings() {
    return getAttachmentSettings;
  }

  /** Returns the object with the settings used for calls to uploadAttachment. */
  public UnaryCallSettings<UploadAttachmentRequest, UploadAttachmentResponse>
      uploadAttachmentSettings() {
    return uploadAttachmentSettings;
  }

  /** Returns the object with the settings used for calls to listSpaces. */
  public PagedCallSettings<ListSpacesRequest, ListSpacesResponse, ListSpacesPagedResponse>
      listSpacesSettings() {
    return listSpacesSettings;
  }

  /** Returns the object with the settings used for calls to searchSpaces. */
  public PagedCallSettings<SearchSpacesRequest, SearchSpacesResponse, SearchSpacesPagedResponse>
      searchSpacesSettings() {
    return searchSpacesSettings;
  }

  /** Returns the object with the settings used for calls to getSpace. */
  public UnaryCallSettings<GetSpaceRequest, Space> getSpaceSettings() {
    return getSpaceSettings;
  }

  /** Returns the object with the settings used for calls to createSpace. */
  public UnaryCallSettings<CreateSpaceRequest, Space> createSpaceSettings() {
    return createSpaceSettings;
  }

  /** Returns the object with the settings used for calls to setUpSpace. */
  public UnaryCallSettings<SetUpSpaceRequest, Space> setUpSpaceSettings() {
    return setUpSpaceSettings;
  }

  /** Returns the object with the settings used for calls to updateSpace. */
  public UnaryCallSettings<UpdateSpaceRequest, Space> updateSpaceSettings() {
    return updateSpaceSettings;
  }

  /** Returns the object with the settings used for calls to deleteSpace. */
  public UnaryCallSettings<DeleteSpaceRequest, Empty> deleteSpaceSettings() {
    return deleteSpaceSettings;
  }

  /** Returns the object with the settings used for calls to completeImportSpace. */
  public UnaryCallSettings<CompleteImportSpaceRequest, CompleteImportSpaceResponse>
      completeImportSpaceSettings() {
    return completeImportSpaceSettings;
  }

  /** Returns the object with the settings used for calls to findDirectMessage. */
  public UnaryCallSettings<FindDirectMessageRequest, Space> findDirectMessageSettings() {
    return findDirectMessageSettings;
  }

  /** Returns the object with the settings used for calls to findGroupChats. */
  public PagedCallSettings<
          FindGroupChatsRequest, FindGroupChatsResponse, FindGroupChatsPagedResponse>
      findGroupChatsSettings() {
    return findGroupChatsSettings;
  }

  /** Returns the object with the settings used for calls to createMembership. */
  public UnaryCallSettings<CreateMembershipRequest, Membership> createMembershipSettings() {
    return createMembershipSettings;
  }

  /** Returns the object with the settings used for calls to updateMembership. */
  public UnaryCallSettings<UpdateMembershipRequest, Membership> updateMembershipSettings() {
    return updateMembershipSettings;
  }

  /** Returns the object with the settings used for calls to deleteMembership. */
  public UnaryCallSettings<DeleteMembershipRequest, Membership> deleteMembershipSettings() {
    return deleteMembershipSettings;
  }

  /** Returns the object with the settings used for calls to createReaction. */
  public UnaryCallSettings<CreateReactionRequest, Reaction> createReactionSettings() {
    return createReactionSettings;
  }

  /** Returns the object with the settings used for calls to listReactions. */
  public PagedCallSettings<ListReactionsRequest, ListReactionsResponse, ListReactionsPagedResponse>
      listReactionsSettings() {
    return listReactionsSettings;
  }

  /** Returns the object with the settings used for calls to deleteReaction. */
  public UnaryCallSettings<DeleteReactionRequest, Empty> deleteReactionSettings() {
    return deleteReactionSettings;
  }

  /** Returns the object with the settings used for calls to listMessagePins. */
  public PagedCallSettings<
          ListMessagePinsRequest, ListMessagePinsResponse, ListMessagePinsPagedResponse>
      listMessagePinsSettings() {
    return listMessagePinsSettings;
  }

  /** Returns the object with the settings used for calls to createMessagePin. */
  public UnaryCallSettings<CreateMessagePinRequest, MessagePin> createMessagePinSettings() {
    return createMessagePinSettings;
  }

  /** Returns the object with the settings used for calls to deleteMessagePin. */
  public UnaryCallSettings<DeleteMessagePinRequest, Empty> deleteMessagePinSettings() {
    return deleteMessagePinSettings;
  }

  /** Returns the object with the settings used for calls to createCustomEmoji. */
  public UnaryCallSettings<CreateCustomEmojiRequest, CustomEmoji> createCustomEmojiSettings() {
    return createCustomEmojiSettings;
  }

  /** Returns the object with the settings used for calls to getCustomEmoji. */
  public UnaryCallSettings<GetCustomEmojiRequest, CustomEmoji> getCustomEmojiSettings() {
    return getCustomEmojiSettings;
  }

  /** Returns the object with the settings used for calls to listCustomEmojis. */
  public PagedCallSettings<
          ListCustomEmojisRequest, ListCustomEmojisResponse, ListCustomEmojisPagedResponse>
      listCustomEmojisSettings() {
    return listCustomEmojisSettings;
  }

  /** Returns the object with the settings used for calls to deleteCustomEmoji. */
  public UnaryCallSettings<DeleteCustomEmojiRequest, Empty> deleteCustomEmojiSettings() {
    return deleteCustomEmojiSettings;
  }

  /** Returns the object with the settings used for calls to getSpaceReadState. */
  public UnaryCallSettings<GetSpaceReadStateRequest, SpaceReadState> getSpaceReadStateSettings() {
    return getSpaceReadStateSettings;
  }

  /** Returns the object with the settings used for calls to updateSpaceReadState. */
  public UnaryCallSettings<UpdateSpaceReadStateRequest, SpaceReadState>
      updateSpaceReadStateSettings() {
    return updateSpaceReadStateSettings;
  }

  /** Returns the object with the settings used for calls to updateThreadReadState. */
  public UnaryCallSettings<UpdateThreadReadStateRequest, ThreadReadState>
      updateThreadReadStateSettings() {
    return updateThreadReadStateSettings;
  }

  /** Returns the object with the settings used for calls to getThreadReadState. */
  public UnaryCallSettings<GetThreadReadStateRequest, ThreadReadState>
      getThreadReadStateSettings() {
    return getThreadReadStateSettings;
  }

  /** Returns the object with the settings used for calls to getThread. */
  public UnaryCallSettings<GetThreadRequest, Thread> getThreadSettings() {
    return getThreadSettings;
  }

  /** Returns the object with the settings used for calls to updateThread. */
  public UnaryCallSettings<UpdateThreadRequest, Thread> updateThreadSettings() {
    return updateThreadSettings;
  }

  /** Returns the object with the settings used for calls to listThreads. */
  public PagedCallSettings<ListThreadsRequest, ListThreadsResponse, ListThreadsPagedResponse>
      listThreadsSettings() {
    return listThreadsSettings;
  }

  /** Returns the object with the settings used for calls to getAvailability. */
  public UnaryCallSettings<GetAvailabilityRequest, Availability> getAvailabilitySettings() {
    return getAvailabilitySettings;
  }

  /** Returns the object with the settings used for calls to markAsActive. */
  public UnaryCallSettings<MarkAsActiveRequest, Availability> markAsActiveSettings() {
    return markAsActiveSettings;
  }

  /** Returns the object with the settings used for calls to markAsAway. */
  public UnaryCallSettings<MarkAsAwayRequest, Availability> markAsAwaySettings() {
    return markAsAwaySettings;
  }

  /** Returns the object with the settings used for calls to markAsDoNotDisturb. */
  public UnaryCallSettings<MarkAsDoNotDisturbRequest, Availability> markAsDoNotDisturbSettings() {
    return markAsDoNotDisturbSettings;
  }

  /** Returns the object with the settings used for calls to updateAvailability. */
  public UnaryCallSettings<UpdateAvailabilityRequest, Availability> updateAvailabilitySettings() {
    return updateAvailabilitySettings;
  }

  /** Returns the object with the settings used for calls to getSpaceEvent. */
  public UnaryCallSettings<GetSpaceEventRequest, SpaceEvent> getSpaceEventSettings() {
    return getSpaceEventSettings;
  }

  /** Returns the object with the settings used for calls to listSpaceEvents. */
  public PagedCallSettings<
          ListSpaceEventsRequest, ListSpaceEventsResponse, ListSpaceEventsPagedResponse>
      listSpaceEventsSettings() {
    return listSpaceEventsSettings;
  }

  /** Returns the object with the settings used for calls to getSpaceNotificationSetting. */
  public UnaryCallSettings<GetSpaceNotificationSettingRequest, SpaceNotificationSetting>
      getSpaceNotificationSettingSettings() {
    return getSpaceNotificationSettingSettings;
  }

  /** Returns the object with the settings used for calls to updateSpaceNotificationSetting. */
  public UnaryCallSettings<UpdateSpaceNotificationSettingRequest, SpaceNotificationSetting>
      updateSpaceNotificationSettingSettings() {
    return updateSpaceNotificationSettingSettings;
  }

  /** Returns the object with the settings used for calls to createSection. */
  public UnaryCallSettings<CreateSectionRequest, Section> createSectionSettings() {
    return createSectionSettings;
  }

  /** Returns the object with the settings used for calls to deleteSection. */
  public UnaryCallSettings<DeleteSectionRequest, Empty> deleteSectionSettings() {
    return deleteSectionSettings;
  }

  /** Returns the object with the settings used for calls to updateSection. */
  public UnaryCallSettings<UpdateSectionRequest, Section> updateSectionSettings() {
    return updateSectionSettings;
  }

  /** Returns the object with the settings used for calls to listSections. */
  public PagedCallSettings<ListSectionsRequest, ListSectionsResponse, ListSectionsPagedResponse>
      listSectionsSettings() {
    return listSectionsSettings;
  }

  /** Returns the object with the settings used for calls to positionSection. */
  public UnaryCallSettings<PositionSectionRequest, PositionSectionResponse>
      positionSectionSettings() {
    return positionSectionSettings;
  }

  /** Returns the object with the settings used for calls to listSectionItems. */
  public PagedCallSettings<
          ListSectionItemsRequest, ListSectionItemsResponse, ListSectionItemsPagedResponse>
      listSectionItemsSettings() {
    return listSectionItemsSettings;
  }

  /** Returns the object with the settings used for calls to moveSectionItem. */
  public UnaryCallSettings<MoveSectionItemRequest, MoveSectionItemResponse>
      moveSectionItemSettings() {
    return moveSectionItemSettings;
  }

  /** Returns the object with the settings used for calls to replaceMessageCards. */
  public UnaryCallSettings<ReplaceMessageCardsRequest, ReplaceMessageCardsResponse>
      replaceMessageCardsSettings() {
    return replaceMessageCardsSettings;
  }

  public ChatServiceStub createStub() throws IOException {
    if (getTransportChannelProvider()
        .getTransportName()
        .equals(GrpcTransportChannel.getGrpcTransportName())) {
      return GrpcChatServiceStub.create(this);
    }
    if (getTransportChannelProvider()
        .getTransportName()
        .equals(HttpJsonTransportChannel.getHttpJsonTransportName())) {
      return HttpJsonChatServiceStub.create(this);
    }
    throw new UnsupportedOperationException(
        String.format(
            "Transport not supported: %s", getTransportChannelProvider().getTransportName()));
  }

  /** Returns the default service name. */
  @Override
  public String getServiceName() {
    return "chat";
  }

  /** Returns a builder for the default ExecutorProvider for this service. */
  public static InstantiatingExecutorProvider.Builder defaultExecutorProviderBuilder() {
    return InstantiatingExecutorProvider.newBuilder();
  }

  /** Returns the default service endpoint. */
  @ObsoleteApi("Use getEndpoint() instead")
  public static String getDefaultEndpoint() {
    return "chat.googleapis.com:443";
  }

  /** Returns the default mTLS service endpoint. */
  public static String getDefaultMtlsEndpoint() {
    return "chat.mtls.googleapis.com:443";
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
            "gapic", GaxProperties.getLibraryVersion(ChatServiceStubSettings.class))
        .setTransportToken(
            GaxGrpcProperties.getGrpcTokenName(), GaxGrpcProperties.getGrpcVersion());
  }

  public static ApiClientHeaderProvider.Builder defaultHttpJsonApiClientHeaderProviderBuilder() {
    return ApiClientHeaderProvider.newBuilder()
        .setGeneratedLibToken(
            "gapic", GaxProperties.getLibraryVersion(ChatServiceStubSettings.class))
        .setTransportToken(
            GaxHttpJsonProperties.getHttpJsonTokenName(),
            GaxHttpJsonProperties.getHttpJsonVersion());
  }

  public static ApiClientHeaderProvider.Builder defaultApiClientHeaderProviderBuilder() {
    return ChatServiceStubSettings.defaultGrpcApiClientHeaderProviderBuilder();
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

  protected ChatServiceStubSettings(Builder settingsBuilder) throws IOException {
    super(settingsBuilder);

    createMessageSettings = settingsBuilder.createMessageSettings().build();
    listMessagesSettings = settingsBuilder.listMessagesSettings().build();
    listMembershipsSettings = settingsBuilder.listMembershipsSettings().build();
    getMembershipSettings = settingsBuilder.getMembershipSettings().build();
    getMessageSettings = settingsBuilder.getMessageSettings().build();
    updateMessageSettings = settingsBuilder.updateMessageSettings().build();
    deleteMessageSettings = settingsBuilder.deleteMessageSettings().build();
    searchMessagesSettings = settingsBuilder.searchMessagesSettings().build();
    createStreamMessageSettings = settingsBuilder.createStreamMessageSettings().build();
    appendStreamMessageContentSettings =
        settingsBuilder.appendStreamMessageContentSettings().build();
    updateStreamMessageSettings = settingsBuilder.updateStreamMessageSettings().build();
    commitStreamMessageSettings = settingsBuilder.commitStreamMessageSettings().build();
    deleteStreamMessageSettings = settingsBuilder.deleteStreamMessageSettings().build();
    getAttachmentSettings = settingsBuilder.getAttachmentSettings().build();
    uploadAttachmentSettings = settingsBuilder.uploadAttachmentSettings().build();
    listSpacesSettings = settingsBuilder.listSpacesSettings().build();
    searchSpacesSettings = settingsBuilder.searchSpacesSettings().build();
    getSpaceSettings = settingsBuilder.getSpaceSettings().build();
    createSpaceSettings = settingsBuilder.createSpaceSettings().build();
    setUpSpaceSettings = settingsBuilder.setUpSpaceSettings().build();
    updateSpaceSettings = settingsBuilder.updateSpaceSettings().build();
    deleteSpaceSettings = settingsBuilder.deleteSpaceSettings().build();
    completeImportSpaceSettings = settingsBuilder.completeImportSpaceSettings().build();
    findDirectMessageSettings = settingsBuilder.findDirectMessageSettings().build();
    findGroupChatsSettings = settingsBuilder.findGroupChatsSettings().build();
    createMembershipSettings = settingsBuilder.createMembershipSettings().build();
    updateMembershipSettings = settingsBuilder.updateMembershipSettings().build();
    deleteMembershipSettings = settingsBuilder.deleteMembershipSettings().build();
    createReactionSettings = settingsBuilder.createReactionSettings().build();
    listReactionsSettings = settingsBuilder.listReactionsSettings().build();
    deleteReactionSettings = settingsBuilder.deleteReactionSettings().build();
    listMessagePinsSettings = settingsBuilder.listMessagePinsSettings().build();
    createMessagePinSettings = settingsBuilder.createMessagePinSettings().build();
    deleteMessagePinSettings = settingsBuilder.deleteMessagePinSettings().build();
    createCustomEmojiSettings = settingsBuilder.createCustomEmojiSettings().build();
    getCustomEmojiSettings = settingsBuilder.getCustomEmojiSettings().build();
    listCustomEmojisSettings = settingsBuilder.listCustomEmojisSettings().build();
    deleteCustomEmojiSettings = settingsBuilder.deleteCustomEmojiSettings().build();
    getSpaceReadStateSettings = settingsBuilder.getSpaceReadStateSettings().build();
    updateSpaceReadStateSettings = settingsBuilder.updateSpaceReadStateSettings().build();
    updateThreadReadStateSettings = settingsBuilder.updateThreadReadStateSettings().build();
    getThreadReadStateSettings = settingsBuilder.getThreadReadStateSettings().build();
    getThreadSettings = settingsBuilder.getThreadSettings().build();
    updateThreadSettings = settingsBuilder.updateThreadSettings().build();
    listThreadsSettings = settingsBuilder.listThreadsSettings().build();
    getAvailabilitySettings = settingsBuilder.getAvailabilitySettings().build();
    markAsActiveSettings = settingsBuilder.markAsActiveSettings().build();
    markAsAwaySettings = settingsBuilder.markAsAwaySettings().build();
    markAsDoNotDisturbSettings = settingsBuilder.markAsDoNotDisturbSettings().build();
    updateAvailabilitySettings = settingsBuilder.updateAvailabilitySettings().build();
    getSpaceEventSettings = settingsBuilder.getSpaceEventSettings().build();
    listSpaceEventsSettings = settingsBuilder.listSpaceEventsSettings().build();
    getSpaceNotificationSettingSettings =
        settingsBuilder.getSpaceNotificationSettingSettings().build();
    updateSpaceNotificationSettingSettings =
        settingsBuilder.updateSpaceNotificationSettingSettings().build();
    createSectionSettings = settingsBuilder.createSectionSettings().build();
    deleteSectionSettings = settingsBuilder.deleteSectionSettings().build();
    updateSectionSettings = settingsBuilder.updateSectionSettings().build();
    listSectionsSettings = settingsBuilder.listSectionsSettings().build();
    positionSectionSettings = settingsBuilder.positionSectionSettings().build();
    listSectionItemsSettings = settingsBuilder.listSectionItemsSettings().build();
    moveSectionItemSettings = settingsBuilder.moveSectionItemSettings().build();
    replaceMessageCardsSettings = settingsBuilder.replaceMessageCardsSettings().build();
  }

  @Override
  protected LibraryMetadata getLibraryMetadata() {
    return LibraryMetadata.newBuilder()
        .setArtifactName("com.google.cloud:google-cloud-chat")
        .setRepository("googleapis/google-cloud-java")
        .setVersion(Version.VERSION)
        .build();
  }

  /** Builder for ChatServiceStubSettings. */
  public static class Builder extends StubSettings.Builder<ChatServiceStubSettings, Builder> {
    private final ImmutableList<UnaryCallSettings.Builder<?, ?>> unaryMethodSettingsBuilders;
    private final UnaryCallSettings.Builder<CreateMessageRequest, Message> createMessageSettings;
    private final PagedCallSettings.Builder<
            ListMessagesRequest, ListMessagesResponse, ListMessagesPagedResponse>
        listMessagesSettings;
    private final PagedCallSettings.Builder<
            ListMembershipsRequest, ListMembershipsResponse, ListMembershipsPagedResponse>
        listMembershipsSettings;
    private final UnaryCallSettings.Builder<GetMembershipRequest, Membership> getMembershipSettings;
    private final UnaryCallSettings.Builder<GetMessageRequest, Message> getMessageSettings;
    private final UnaryCallSettings.Builder<UpdateMessageRequest, Message> updateMessageSettings;
    private final UnaryCallSettings.Builder<DeleteMessageRequest, Empty> deleteMessageSettings;
    private final PagedCallSettings.Builder<
            SearchMessagesRequest, SearchMessagesResponse, SearchMessagesPagedResponse>
        searchMessagesSettings;
    private final UnaryCallSettings.Builder<CreateStreamMessageRequest, StreamMessage>
        createStreamMessageSettings;
    private final UnaryCallSettings.Builder<AppendStreamMessageContentRequest, StreamMessage>
        appendStreamMessageContentSettings;
    private final UnaryCallSettings.Builder<UpdateStreamMessageRequest, StreamMessage>
        updateStreamMessageSettings;
    private final UnaryCallSettings.Builder<CommitStreamMessageRequest, CommitStreamMessageResponse>
        commitStreamMessageSettings;
    private final UnaryCallSettings.Builder<DeleteStreamMessageRequest, Empty>
        deleteStreamMessageSettings;
    private final UnaryCallSettings.Builder<GetAttachmentRequest, Attachment> getAttachmentSettings;
    private final UnaryCallSettings.Builder<UploadAttachmentRequest, UploadAttachmentResponse>
        uploadAttachmentSettings;
    private final PagedCallSettings.Builder<
            ListSpacesRequest, ListSpacesResponse, ListSpacesPagedResponse>
        listSpacesSettings;
    private final PagedCallSettings.Builder<
            SearchSpacesRequest, SearchSpacesResponse, SearchSpacesPagedResponse>
        searchSpacesSettings;
    private final UnaryCallSettings.Builder<GetSpaceRequest, Space> getSpaceSettings;
    private final UnaryCallSettings.Builder<CreateSpaceRequest, Space> createSpaceSettings;
    private final UnaryCallSettings.Builder<SetUpSpaceRequest, Space> setUpSpaceSettings;
    private final UnaryCallSettings.Builder<UpdateSpaceRequest, Space> updateSpaceSettings;
    private final UnaryCallSettings.Builder<DeleteSpaceRequest, Empty> deleteSpaceSettings;
    private final UnaryCallSettings.Builder<CompleteImportSpaceRequest, CompleteImportSpaceResponse>
        completeImportSpaceSettings;
    private final UnaryCallSettings.Builder<FindDirectMessageRequest, Space>
        findDirectMessageSettings;
    private final PagedCallSettings.Builder<
            FindGroupChatsRequest, FindGroupChatsResponse, FindGroupChatsPagedResponse>
        findGroupChatsSettings;
    private final UnaryCallSettings.Builder<CreateMembershipRequest, Membership>
        createMembershipSettings;
    private final UnaryCallSettings.Builder<UpdateMembershipRequest, Membership>
        updateMembershipSettings;
    private final UnaryCallSettings.Builder<DeleteMembershipRequest, Membership>
        deleteMembershipSettings;
    private final UnaryCallSettings.Builder<CreateReactionRequest, Reaction> createReactionSettings;
    private final PagedCallSettings.Builder<
            ListReactionsRequest, ListReactionsResponse, ListReactionsPagedResponse>
        listReactionsSettings;
    private final UnaryCallSettings.Builder<DeleteReactionRequest, Empty> deleteReactionSettings;
    private final PagedCallSettings.Builder<
            ListMessagePinsRequest, ListMessagePinsResponse, ListMessagePinsPagedResponse>
        listMessagePinsSettings;
    private final UnaryCallSettings.Builder<CreateMessagePinRequest, MessagePin>
        createMessagePinSettings;
    private final UnaryCallSettings.Builder<DeleteMessagePinRequest, Empty>
        deleteMessagePinSettings;
    private final UnaryCallSettings.Builder<CreateCustomEmojiRequest, CustomEmoji>
        createCustomEmojiSettings;
    private final UnaryCallSettings.Builder<GetCustomEmojiRequest, CustomEmoji>
        getCustomEmojiSettings;
    private final PagedCallSettings.Builder<
            ListCustomEmojisRequest, ListCustomEmojisResponse, ListCustomEmojisPagedResponse>
        listCustomEmojisSettings;
    private final UnaryCallSettings.Builder<DeleteCustomEmojiRequest, Empty>
        deleteCustomEmojiSettings;
    private final UnaryCallSettings.Builder<GetSpaceReadStateRequest, SpaceReadState>
        getSpaceReadStateSettings;
    private final UnaryCallSettings.Builder<UpdateSpaceReadStateRequest, SpaceReadState>
        updateSpaceReadStateSettings;
    private final UnaryCallSettings.Builder<UpdateThreadReadStateRequest, ThreadReadState>
        updateThreadReadStateSettings;
    private final UnaryCallSettings.Builder<GetThreadReadStateRequest, ThreadReadState>
        getThreadReadStateSettings;
    private final UnaryCallSettings.Builder<GetThreadRequest, Thread> getThreadSettings;
    private final UnaryCallSettings.Builder<UpdateThreadRequest, Thread> updateThreadSettings;
    private final PagedCallSettings.Builder<
            ListThreadsRequest, ListThreadsResponse, ListThreadsPagedResponse>
        listThreadsSettings;
    private final UnaryCallSettings.Builder<GetAvailabilityRequest, Availability>
        getAvailabilitySettings;
    private final UnaryCallSettings.Builder<MarkAsActiveRequest, Availability> markAsActiveSettings;
    private final UnaryCallSettings.Builder<MarkAsAwayRequest, Availability> markAsAwaySettings;
    private final UnaryCallSettings.Builder<MarkAsDoNotDisturbRequest, Availability>
        markAsDoNotDisturbSettings;
    private final UnaryCallSettings.Builder<UpdateAvailabilityRequest, Availability>
        updateAvailabilitySettings;
    private final UnaryCallSettings.Builder<GetSpaceEventRequest, SpaceEvent> getSpaceEventSettings;
    private final PagedCallSettings.Builder<
            ListSpaceEventsRequest, ListSpaceEventsResponse, ListSpaceEventsPagedResponse>
        listSpaceEventsSettings;
    private final UnaryCallSettings.Builder<
            GetSpaceNotificationSettingRequest, SpaceNotificationSetting>
        getSpaceNotificationSettingSettings;
    private final UnaryCallSettings.Builder<
            UpdateSpaceNotificationSettingRequest, SpaceNotificationSetting>
        updateSpaceNotificationSettingSettings;
    private final UnaryCallSettings.Builder<CreateSectionRequest, Section> createSectionSettings;
    private final UnaryCallSettings.Builder<DeleteSectionRequest, Empty> deleteSectionSettings;
    private final UnaryCallSettings.Builder<UpdateSectionRequest, Section> updateSectionSettings;
    private final PagedCallSettings.Builder<
            ListSectionsRequest, ListSectionsResponse, ListSectionsPagedResponse>
        listSectionsSettings;
    private final UnaryCallSettings.Builder<PositionSectionRequest, PositionSectionResponse>
        positionSectionSettings;
    private final PagedCallSettings.Builder<
            ListSectionItemsRequest, ListSectionItemsResponse, ListSectionItemsPagedResponse>
        listSectionItemsSettings;
    private final UnaryCallSettings.Builder<MoveSectionItemRequest, MoveSectionItemResponse>
        moveSectionItemSettings;
    private final UnaryCallSettings.Builder<ReplaceMessageCardsRequest, ReplaceMessageCardsResponse>
        replaceMessageCardsSettings;
    private static final ImmutableMap<String, ImmutableSet<StatusCode.Code>>
        RETRYABLE_CODE_DEFINITIONS;

    static {
      ImmutableMap.Builder<String, ImmutableSet<StatusCode.Code>> definitions =
          ImmutableMap.builder();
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
              .setInitialRetryDelayDuration(Duration.ofMillis(1000L))
              .setRetryDelayMultiplier(1.3)
              .setMaxRetryDelayDuration(Duration.ofMillis(10000L))
              .setInitialRpcTimeoutDuration(Duration.ofMillis(30000L))
              .setRpcTimeoutMultiplier(1.0)
              .setMaxRpcTimeoutDuration(Duration.ofMillis(30000L))
              .setTotalTimeoutDuration(Duration.ofMillis(30000L))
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

      createMessageSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      listMessagesSettings = PagedCallSettings.newBuilder(LIST_MESSAGES_PAGE_STR_FACT);
      listMembershipsSettings = PagedCallSettings.newBuilder(LIST_MEMBERSHIPS_PAGE_STR_FACT);
      getMembershipSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      getMessageSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      updateMessageSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      deleteMessageSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      searchMessagesSettings = PagedCallSettings.newBuilder(SEARCH_MESSAGES_PAGE_STR_FACT);
      createStreamMessageSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      appendStreamMessageContentSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      updateStreamMessageSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      commitStreamMessageSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      deleteStreamMessageSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      getAttachmentSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      uploadAttachmentSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      listSpacesSettings = PagedCallSettings.newBuilder(LIST_SPACES_PAGE_STR_FACT);
      searchSpacesSettings = PagedCallSettings.newBuilder(SEARCH_SPACES_PAGE_STR_FACT);
      getSpaceSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      createSpaceSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      setUpSpaceSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      updateSpaceSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      deleteSpaceSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      completeImportSpaceSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      findDirectMessageSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      findGroupChatsSettings = PagedCallSettings.newBuilder(FIND_GROUP_CHATS_PAGE_STR_FACT);
      createMembershipSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      updateMembershipSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      deleteMembershipSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      createReactionSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      listReactionsSettings = PagedCallSettings.newBuilder(LIST_REACTIONS_PAGE_STR_FACT);
      deleteReactionSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      listMessagePinsSettings = PagedCallSettings.newBuilder(LIST_MESSAGE_PINS_PAGE_STR_FACT);
      createMessagePinSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      deleteMessagePinSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      createCustomEmojiSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      getCustomEmojiSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      listCustomEmojisSettings = PagedCallSettings.newBuilder(LIST_CUSTOM_EMOJIS_PAGE_STR_FACT);
      deleteCustomEmojiSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      getSpaceReadStateSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      updateSpaceReadStateSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      updateThreadReadStateSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      getThreadReadStateSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      getThreadSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      updateThreadSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      listThreadsSettings = PagedCallSettings.newBuilder(LIST_THREADS_PAGE_STR_FACT);
      getAvailabilitySettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      markAsActiveSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      markAsAwaySettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      markAsDoNotDisturbSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      updateAvailabilitySettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      getSpaceEventSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      listSpaceEventsSettings = PagedCallSettings.newBuilder(LIST_SPACE_EVENTS_PAGE_STR_FACT);
      getSpaceNotificationSettingSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      updateSpaceNotificationSettingSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      createSectionSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      deleteSectionSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      updateSectionSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      listSectionsSettings = PagedCallSettings.newBuilder(LIST_SECTIONS_PAGE_STR_FACT);
      positionSectionSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      listSectionItemsSettings = PagedCallSettings.newBuilder(LIST_SECTION_ITEMS_PAGE_STR_FACT);
      moveSectionItemSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      replaceMessageCardsSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();

      unaryMethodSettingsBuilders =
          ImmutableList.<UnaryCallSettings.Builder<?, ?>>of(
              createMessageSettings,
              listMessagesSettings,
              listMembershipsSettings,
              getMembershipSettings,
              getMessageSettings,
              updateMessageSettings,
              deleteMessageSettings,
              searchMessagesSettings,
              createStreamMessageSettings,
              appendStreamMessageContentSettings,
              updateStreamMessageSettings,
              commitStreamMessageSettings,
              deleteStreamMessageSettings,
              getAttachmentSettings,
              uploadAttachmentSettings,
              listSpacesSettings,
              searchSpacesSettings,
              getSpaceSettings,
              createSpaceSettings,
              setUpSpaceSettings,
              updateSpaceSettings,
              deleteSpaceSettings,
              completeImportSpaceSettings,
              findDirectMessageSettings,
              findGroupChatsSettings,
              createMembershipSettings,
              updateMembershipSettings,
              deleteMembershipSettings,
              createReactionSettings,
              listReactionsSettings,
              deleteReactionSettings,
              listMessagePinsSettings,
              createMessagePinSettings,
              deleteMessagePinSettings,
              createCustomEmojiSettings,
              getCustomEmojiSettings,
              listCustomEmojisSettings,
              deleteCustomEmojiSettings,
              getSpaceReadStateSettings,
              updateSpaceReadStateSettings,
              updateThreadReadStateSettings,
              getThreadReadStateSettings,
              getThreadSettings,
              updateThreadSettings,
              listThreadsSettings,
              getAvailabilitySettings,
              markAsActiveSettings,
              markAsAwaySettings,
              markAsDoNotDisturbSettings,
              updateAvailabilitySettings,
              getSpaceEventSettings,
              listSpaceEventsSettings,
              getSpaceNotificationSettingSettings,
              updateSpaceNotificationSettingSettings,
              createSectionSettings,
              deleteSectionSettings,
              updateSectionSettings,
              listSectionsSettings,
              positionSectionSettings,
              listSectionItemsSettings,
              moveSectionItemSettings,
              replaceMessageCardsSettings);
      initDefaults(this);
    }

    protected Builder(ChatServiceStubSettings settings) {
      super(settings);

      createMessageSettings = settings.createMessageSettings.toBuilder();
      listMessagesSettings = settings.listMessagesSettings.toBuilder();
      listMembershipsSettings = settings.listMembershipsSettings.toBuilder();
      getMembershipSettings = settings.getMembershipSettings.toBuilder();
      getMessageSettings = settings.getMessageSettings.toBuilder();
      updateMessageSettings = settings.updateMessageSettings.toBuilder();
      deleteMessageSettings = settings.deleteMessageSettings.toBuilder();
      searchMessagesSettings = settings.searchMessagesSettings.toBuilder();
      createStreamMessageSettings = settings.createStreamMessageSettings.toBuilder();
      appendStreamMessageContentSettings = settings.appendStreamMessageContentSettings.toBuilder();
      updateStreamMessageSettings = settings.updateStreamMessageSettings.toBuilder();
      commitStreamMessageSettings = settings.commitStreamMessageSettings.toBuilder();
      deleteStreamMessageSettings = settings.deleteStreamMessageSettings.toBuilder();
      getAttachmentSettings = settings.getAttachmentSettings.toBuilder();
      uploadAttachmentSettings = settings.uploadAttachmentSettings.toBuilder();
      listSpacesSettings = settings.listSpacesSettings.toBuilder();
      searchSpacesSettings = settings.searchSpacesSettings.toBuilder();
      getSpaceSettings = settings.getSpaceSettings.toBuilder();
      createSpaceSettings = settings.createSpaceSettings.toBuilder();
      setUpSpaceSettings = settings.setUpSpaceSettings.toBuilder();
      updateSpaceSettings = settings.updateSpaceSettings.toBuilder();
      deleteSpaceSettings = settings.deleteSpaceSettings.toBuilder();
      completeImportSpaceSettings = settings.completeImportSpaceSettings.toBuilder();
      findDirectMessageSettings = settings.findDirectMessageSettings.toBuilder();
      findGroupChatsSettings = settings.findGroupChatsSettings.toBuilder();
      createMembershipSettings = settings.createMembershipSettings.toBuilder();
      updateMembershipSettings = settings.updateMembershipSettings.toBuilder();
      deleteMembershipSettings = settings.deleteMembershipSettings.toBuilder();
      createReactionSettings = settings.createReactionSettings.toBuilder();
      listReactionsSettings = settings.listReactionsSettings.toBuilder();
      deleteReactionSettings = settings.deleteReactionSettings.toBuilder();
      listMessagePinsSettings = settings.listMessagePinsSettings.toBuilder();
      createMessagePinSettings = settings.createMessagePinSettings.toBuilder();
      deleteMessagePinSettings = settings.deleteMessagePinSettings.toBuilder();
      createCustomEmojiSettings = settings.createCustomEmojiSettings.toBuilder();
      getCustomEmojiSettings = settings.getCustomEmojiSettings.toBuilder();
      listCustomEmojisSettings = settings.listCustomEmojisSettings.toBuilder();
      deleteCustomEmojiSettings = settings.deleteCustomEmojiSettings.toBuilder();
      getSpaceReadStateSettings = settings.getSpaceReadStateSettings.toBuilder();
      updateSpaceReadStateSettings = settings.updateSpaceReadStateSettings.toBuilder();
      updateThreadReadStateSettings = settings.updateThreadReadStateSettings.toBuilder();
      getThreadReadStateSettings = settings.getThreadReadStateSettings.toBuilder();
      getThreadSettings = settings.getThreadSettings.toBuilder();
      updateThreadSettings = settings.updateThreadSettings.toBuilder();
      listThreadsSettings = settings.listThreadsSettings.toBuilder();
      getAvailabilitySettings = settings.getAvailabilitySettings.toBuilder();
      markAsActiveSettings = settings.markAsActiveSettings.toBuilder();
      markAsAwaySettings = settings.markAsAwaySettings.toBuilder();
      markAsDoNotDisturbSettings = settings.markAsDoNotDisturbSettings.toBuilder();
      updateAvailabilitySettings = settings.updateAvailabilitySettings.toBuilder();
      getSpaceEventSettings = settings.getSpaceEventSettings.toBuilder();
      listSpaceEventsSettings = settings.listSpaceEventsSettings.toBuilder();
      getSpaceNotificationSettingSettings =
          settings.getSpaceNotificationSettingSettings.toBuilder();
      updateSpaceNotificationSettingSettings =
          settings.updateSpaceNotificationSettingSettings.toBuilder();
      createSectionSettings = settings.createSectionSettings.toBuilder();
      deleteSectionSettings = settings.deleteSectionSettings.toBuilder();
      updateSectionSettings = settings.updateSectionSettings.toBuilder();
      listSectionsSettings = settings.listSectionsSettings.toBuilder();
      positionSectionSettings = settings.positionSectionSettings.toBuilder();
      listSectionItemsSettings = settings.listSectionItemsSettings.toBuilder();
      moveSectionItemSettings = settings.moveSectionItemSettings.toBuilder();
      replaceMessageCardsSettings = settings.replaceMessageCardsSettings.toBuilder();

      unaryMethodSettingsBuilders =
          ImmutableList.<UnaryCallSettings.Builder<?, ?>>of(
              createMessageSettings,
              listMessagesSettings,
              listMembershipsSettings,
              getMembershipSettings,
              getMessageSettings,
              updateMessageSettings,
              deleteMessageSettings,
              searchMessagesSettings,
              createStreamMessageSettings,
              appendStreamMessageContentSettings,
              updateStreamMessageSettings,
              commitStreamMessageSettings,
              deleteStreamMessageSettings,
              getAttachmentSettings,
              uploadAttachmentSettings,
              listSpacesSettings,
              searchSpacesSettings,
              getSpaceSettings,
              createSpaceSettings,
              setUpSpaceSettings,
              updateSpaceSettings,
              deleteSpaceSettings,
              completeImportSpaceSettings,
              findDirectMessageSettings,
              findGroupChatsSettings,
              createMembershipSettings,
              updateMembershipSettings,
              deleteMembershipSettings,
              createReactionSettings,
              listReactionsSettings,
              deleteReactionSettings,
              listMessagePinsSettings,
              createMessagePinSettings,
              deleteMessagePinSettings,
              createCustomEmojiSettings,
              getCustomEmojiSettings,
              listCustomEmojisSettings,
              deleteCustomEmojiSettings,
              getSpaceReadStateSettings,
              updateSpaceReadStateSettings,
              updateThreadReadStateSettings,
              getThreadReadStateSettings,
              getThreadSettings,
              updateThreadSettings,
              listThreadsSettings,
              getAvailabilitySettings,
              markAsActiveSettings,
              markAsAwaySettings,
              markAsDoNotDisturbSettings,
              updateAvailabilitySettings,
              getSpaceEventSettings,
              listSpaceEventsSettings,
              getSpaceNotificationSettingSettings,
              updateSpaceNotificationSettingSettings,
              createSectionSettings,
              deleteSectionSettings,
              updateSectionSettings,
              listSectionsSettings,
              positionSectionSettings,
              listSectionItemsSettings,
              moveSectionItemSettings,
              replaceMessageCardsSettings);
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
          .createMessageSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_0_params"));

      builder
          .listMessagesSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_0_params"));

      builder
          .listMembershipsSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_0_params"));

      builder
          .getMembershipSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_0_params"));

      builder
          .getMessageSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_0_params"));

      builder
          .updateMessageSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_0_params"));

      builder
          .deleteMessageSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_0_params"));

      builder
          .searchMessagesSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_0_params"));

      builder
          .createStreamMessageSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_0_params"));

      builder
          .appendStreamMessageContentSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_0_params"));

      builder
          .updateStreamMessageSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_0_params"));

      builder
          .commitStreamMessageSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_0_params"));

      builder
          .deleteStreamMessageSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_0_params"));

      builder
          .getAttachmentSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_0_params"));

      builder
          .uploadAttachmentSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_0_params"));

      builder
          .listSpacesSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_0_params"));

      builder
          .searchSpacesSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_0_params"));

      builder
          .getSpaceSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_0_params"));

      builder
          .createSpaceSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_0_params"));

      builder
          .setUpSpaceSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_0_params"));

      builder
          .updateSpaceSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_0_params"));

      builder
          .deleteSpaceSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_0_params"));

      builder
          .completeImportSpaceSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_0_params"));

      builder
          .findDirectMessageSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_0_params"));

      builder
          .findGroupChatsSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_0_params"));

      builder
          .createMembershipSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_0_params"));

      builder
          .updateMembershipSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_0_params"));

      builder
          .deleteMembershipSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_0_params"));

      builder
          .createReactionSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_0_params"));

      builder
          .listReactionsSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_0_params"));

      builder
          .deleteReactionSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_0_params"));

      builder
          .listMessagePinsSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .createMessagePinSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .deleteMessagePinSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .createCustomEmojiSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_0_params"));

      builder
          .getCustomEmojiSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_0_params"));

      builder
          .listCustomEmojisSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_0_params"));

      builder
          .deleteCustomEmojiSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_0_params"));

      builder
          .getSpaceReadStateSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_0_params"));

      builder
          .updateSpaceReadStateSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_0_params"));

      builder
          .updateThreadReadStateSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_0_params"));

      builder
          .getThreadReadStateSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_0_params"));

      builder
          .getThreadSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_0_params"));

      builder
          .updateThreadSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_0_params"));

      builder
          .listThreadsSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_0_params"));

      builder
          .getAvailabilitySettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_0_params"));

      builder
          .markAsActiveSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_0_params"));

      builder
          .markAsAwaySettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_0_params"));

      builder
          .markAsDoNotDisturbSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_0_params"));

      builder
          .updateAvailabilitySettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_0_params"));

      builder
          .getSpaceEventSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_0_params"));

      builder
          .listSpaceEventsSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_0_params"));

      builder
          .getSpaceNotificationSettingSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_0_params"));

      builder
          .updateSpaceNotificationSettingSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_0_params"));

      builder
          .createSectionSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_0_params"));

      builder
          .deleteSectionSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_0_params"));

      builder
          .updateSectionSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_0_params"));

      builder
          .listSectionsSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_0_params"));

      builder
          .positionSectionSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_0_params"));

      builder
          .listSectionItemsSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_0_params"));

      builder
          .moveSectionItemSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_0_params"));

      builder
          .replaceMessageCardsSettings()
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

    /** Returns the builder for the settings used for calls to createMessage. */
    public UnaryCallSettings.Builder<CreateMessageRequest, Message> createMessageSettings() {
      return createMessageSettings;
    }

    /** Returns the builder for the settings used for calls to listMessages. */
    public PagedCallSettings.Builder<
            ListMessagesRequest, ListMessagesResponse, ListMessagesPagedResponse>
        listMessagesSettings() {
      return listMessagesSettings;
    }

    /** Returns the builder for the settings used for calls to listMemberships. */
    public PagedCallSettings.Builder<
            ListMembershipsRequest, ListMembershipsResponse, ListMembershipsPagedResponse>
        listMembershipsSettings() {
      return listMembershipsSettings;
    }

    /** Returns the builder for the settings used for calls to getMembership. */
    public UnaryCallSettings.Builder<GetMembershipRequest, Membership> getMembershipSettings() {
      return getMembershipSettings;
    }

    /** Returns the builder for the settings used for calls to getMessage. */
    public UnaryCallSettings.Builder<GetMessageRequest, Message> getMessageSettings() {
      return getMessageSettings;
    }

    /** Returns the builder for the settings used for calls to updateMessage. */
    public UnaryCallSettings.Builder<UpdateMessageRequest, Message> updateMessageSettings() {
      return updateMessageSettings;
    }

    /** Returns the builder for the settings used for calls to deleteMessage. */
    public UnaryCallSettings.Builder<DeleteMessageRequest, Empty> deleteMessageSettings() {
      return deleteMessageSettings;
    }

    /** Returns the builder for the settings used for calls to searchMessages. */
    public PagedCallSettings.Builder<
            SearchMessagesRequest, SearchMessagesResponse, SearchMessagesPagedResponse>
        searchMessagesSettings() {
      return searchMessagesSettings;
    }

    /** Returns the builder for the settings used for calls to createStreamMessage. */
    public UnaryCallSettings.Builder<CreateStreamMessageRequest, StreamMessage>
        createStreamMessageSettings() {
      return createStreamMessageSettings;
    }

    /** Returns the builder for the settings used for calls to appendStreamMessageContent. */
    public UnaryCallSettings.Builder<AppendStreamMessageContentRequest, StreamMessage>
        appendStreamMessageContentSettings() {
      return appendStreamMessageContentSettings;
    }

    /** Returns the builder for the settings used for calls to updateStreamMessage. */
    public UnaryCallSettings.Builder<UpdateStreamMessageRequest, StreamMessage>
        updateStreamMessageSettings() {
      return updateStreamMessageSettings;
    }

    /** Returns the builder for the settings used for calls to commitStreamMessage. */
    public UnaryCallSettings.Builder<CommitStreamMessageRequest, CommitStreamMessageResponse>
        commitStreamMessageSettings() {
      return commitStreamMessageSettings;
    }

    /** Returns the builder for the settings used for calls to deleteStreamMessage. */
    public UnaryCallSettings.Builder<DeleteStreamMessageRequest, Empty>
        deleteStreamMessageSettings() {
      return deleteStreamMessageSettings;
    }

    /** Returns the builder for the settings used for calls to getAttachment. */
    public UnaryCallSettings.Builder<GetAttachmentRequest, Attachment> getAttachmentSettings() {
      return getAttachmentSettings;
    }

    /** Returns the builder for the settings used for calls to uploadAttachment. */
    public UnaryCallSettings.Builder<UploadAttachmentRequest, UploadAttachmentResponse>
        uploadAttachmentSettings() {
      return uploadAttachmentSettings;
    }

    /** Returns the builder for the settings used for calls to listSpaces. */
    public PagedCallSettings.Builder<ListSpacesRequest, ListSpacesResponse, ListSpacesPagedResponse>
        listSpacesSettings() {
      return listSpacesSettings;
    }

    /** Returns the builder for the settings used for calls to searchSpaces. */
    public PagedCallSettings.Builder<
            SearchSpacesRequest, SearchSpacesResponse, SearchSpacesPagedResponse>
        searchSpacesSettings() {
      return searchSpacesSettings;
    }

    /** Returns the builder for the settings used for calls to getSpace. */
    public UnaryCallSettings.Builder<GetSpaceRequest, Space> getSpaceSettings() {
      return getSpaceSettings;
    }

    /** Returns the builder for the settings used for calls to createSpace. */
    public UnaryCallSettings.Builder<CreateSpaceRequest, Space> createSpaceSettings() {
      return createSpaceSettings;
    }

    /** Returns the builder for the settings used for calls to setUpSpace. */
    public UnaryCallSettings.Builder<SetUpSpaceRequest, Space> setUpSpaceSettings() {
      return setUpSpaceSettings;
    }

    /** Returns the builder for the settings used for calls to updateSpace. */
    public UnaryCallSettings.Builder<UpdateSpaceRequest, Space> updateSpaceSettings() {
      return updateSpaceSettings;
    }

    /** Returns the builder for the settings used for calls to deleteSpace. */
    public UnaryCallSettings.Builder<DeleteSpaceRequest, Empty> deleteSpaceSettings() {
      return deleteSpaceSettings;
    }

    /** Returns the builder for the settings used for calls to completeImportSpace. */
    public UnaryCallSettings.Builder<CompleteImportSpaceRequest, CompleteImportSpaceResponse>
        completeImportSpaceSettings() {
      return completeImportSpaceSettings;
    }

    /** Returns the builder for the settings used for calls to findDirectMessage. */
    public UnaryCallSettings.Builder<FindDirectMessageRequest, Space> findDirectMessageSettings() {
      return findDirectMessageSettings;
    }

    /** Returns the builder for the settings used for calls to findGroupChats. */
    public PagedCallSettings.Builder<
            FindGroupChatsRequest, FindGroupChatsResponse, FindGroupChatsPagedResponse>
        findGroupChatsSettings() {
      return findGroupChatsSettings;
    }

    /** Returns the builder for the settings used for calls to createMembership. */
    public UnaryCallSettings.Builder<CreateMembershipRequest, Membership>
        createMembershipSettings() {
      return createMembershipSettings;
    }

    /** Returns the builder for the settings used for calls to updateMembership. */
    public UnaryCallSettings.Builder<UpdateMembershipRequest, Membership>
        updateMembershipSettings() {
      return updateMembershipSettings;
    }

    /** Returns the builder for the settings used for calls to deleteMembership. */
    public UnaryCallSettings.Builder<DeleteMembershipRequest, Membership>
        deleteMembershipSettings() {
      return deleteMembershipSettings;
    }

    /** Returns the builder for the settings used for calls to createReaction. */
    public UnaryCallSettings.Builder<CreateReactionRequest, Reaction> createReactionSettings() {
      return createReactionSettings;
    }

    /** Returns the builder for the settings used for calls to listReactions. */
    public PagedCallSettings.Builder<
            ListReactionsRequest, ListReactionsResponse, ListReactionsPagedResponse>
        listReactionsSettings() {
      return listReactionsSettings;
    }

    /** Returns the builder for the settings used for calls to deleteReaction. */
    public UnaryCallSettings.Builder<DeleteReactionRequest, Empty> deleteReactionSettings() {
      return deleteReactionSettings;
    }

    /** Returns the builder for the settings used for calls to listMessagePins. */
    public PagedCallSettings.Builder<
            ListMessagePinsRequest, ListMessagePinsResponse, ListMessagePinsPagedResponse>
        listMessagePinsSettings() {
      return listMessagePinsSettings;
    }

    /** Returns the builder for the settings used for calls to createMessagePin. */
    public UnaryCallSettings.Builder<CreateMessagePinRequest, MessagePin>
        createMessagePinSettings() {
      return createMessagePinSettings;
    }

    /** Returns the builder for the settings used for calls to deleteMessagePin. */
    public UnaryCallSettings.Builder<DeleteMessagePinRequest, Empty> deleteMessagePinSettings() {
      return deleteMessagePinSettings;
    }

    /** Returns the builder for the settings used for calls to createCustomEmoji. */
    public UnaryCallSettings.Builder<CreateCustomEmojiRequest, CustomEmoji>
        createCustomEmojiSettings() {
      return createCustomEmojiSettings;
    }

    /** Returns the builder for the settings used for calls to getCustomEmoji. */
    public UnaryCallSettings.Builder<GetCustomEmojiRequest, CustomEmoji> getCustomEmojiSettings() {
      return getCustomEmojiSettings;
    }

    /** Returns the builder for the settings used for calls to listCustomEmojis. */
    public PagedCallSettings.Builder<
            ListCustomEmojisRequest, ListCustomEmojisResponse, ListCustomEmojisPagedResponse>
        listCustomEmojisSettings() {
      return listCustomEmojisSettings;
    }

    /** Returns the builder for the settings used for calls to deleteCustomEmoji. */
    public UnaryCallSettings.Builder<DeleteCustomEmojiRequest, Empty> deleteCustomEmojiSettings() {
      return deleteCustomEmojiSettings;
    }

    /** Returns the builder for the settings used for calls to getSpaceReadState. */
    public UnaryCallSettings.Builder<GetSpaceReadStateRequest, SpaceReadState>
        getSpaceReadStateSettings() {
      return getSpaceReadStateSettings;
    }

    /** Returns the builder for the settings used for calls to updateSpaceReadState. */
    public UnaryCallSettings.Builder<UpdateSpaceReadStateRequest, SpaceReadState>
        updateSpaceReadStateSettings() {
      return updateSpaceReadStateSettings;
    }

    /** Returns the builder for the settings used for calls to updateThreadReadState. */
    public UnaryCallSettings.Builder<UpdateThreadReadStateRequest, ThreadReadState>
        updateThreadReadStateSettings() {
      return updateThreadReadStateSettings;
    }

    /** Returns the builder for the settings used for calls to getThreadReadState. */
    public UnaryCallSettings.Builder<GetThreadReadStateRequest, ThreadReadState>
        getThreadReadStateSettings() {
      return getThreadReadStateSettings;
    }

    /** Returns the builder for the settings used for calls to getThread. */
    public UnaryCallSettings.Builder<GetThreadRequest, Thread> getThreadSettings() {
      return getThreadSettings;
    }

    /** Returns the builder for the settings used for calls to updateThread. */
    public UnaryCallSettings.Builder<UpdateThreadRequest, Thread> updateThreadSettings() {
      return updateThreadSettings;
    }

    /** Returns the builder for the settings used for calls to listThreads. */
    public PagedCallSettings.Builder<
            ListThreadsRequest, ListThreadsResponse, ListThreadsPagedResponse>
        listThreadsSettings() {
      return listThreadsSettings;
    }

    /** Returns the builder for the settings used for calls to getAvailability. */
    public UnaryCallSettings.Builder<GetAvailabilityRequest, Availability>
        getAvailabilitySettings() {
      return getAvailabilitySettings;
    }

    /** Returns the builder for the settings used for calls to markAsActive. */
    public UnaryCallSettings.Builder<MarkAsActiveRequest, Availability> markAsActiveSettings() {
      return markAsActiveSettings;
    }

    /** Returns the builder for the settings used for calls to markAsAway. */
    public UnaryCallSettings.Builder<MarkAsAwayRequest, Availability> markAsAwaySettings() {
      return markAsAwaySettings;
    }

    /** Returns the builder for the settings used for calls to markAsDoNotDisturb. */
    public UnaryCallSettings.Builder<MarkAsDoNotDisturbRequest, Availability>
        markAsDoNotDisturbSettings() {
      return markAsDoNotDisturbSettings;
    }

    /** Returns the builder for the settings used for calls to updateAvailability. */
    public UnaryCallSettings.Builder<UpdateAvailabilityRequest, Availability>
        updateAvailabilitySettings() {
      return updateAvailabilitySettings;
    }

    /** Returns the builder for the settings used for calls to getSpaceEvent. */
    public UnaryCallSettings.Builder<GetSpaceEventRequest, SpaceEvent> getSpaceEventSettings() {
      return getSpaceEventSettings;
    }

    /** Returns the builder for the settings used for calls to listSpaceEvents. */
    public PagedCallSettings.Builder<
            ListSpaceEventsRequest, ListSpaceEventsResponse, ListSpaceEventsPagedResponse>
        listSpaceEventsSettings() {
      return listSpaceEventsSettings;
    }

    /** Returns the builder for the settings used for calls to getSpaceNotificationSetting. */
    public UnaryCallSettings.Builder<GetSpaceNotificationSettingRequest, SpaceNotificationSetting>
        getSpaceNotificationSettingSettings() {
      return getSpaceNotificationSettingSettings;
    }

    /** Returns the builder for the settings used for calls to updateSpaceNotificationSetting. */
    public UnaryCallSettings.Builder<
            UpdateSpaceNotificationSettingRequest, SpaceNotificationSetting>
        updateSpaceNotificationSettingSettings() {
      return updateSpaceNotificationSettingSettings;
    }

    /** Returns the builder for the settings used for calls to createSection. */
    public UnaryCallSettings.Builder<CreateSectionRequest, Section> createSectionSettings() {
      return createSectionSettings;
    }

    /** Returns the builder for the settings used for calls to deleteSection. */
    public UnaryCallSettings.Builder<DeleteSectionRequest, Empty> deleteSectionSettings() {
      return deleteSectionSettings;
    }

    /** Returns the builder for the settings used for calls to updateSection. */
    public UnaryCallSettings.Builder<UpdateSectionRequest, Section> updateSectionSettings() {
      return updateSectionSettings;
    }

    /** Returns the builder for the settings used for calls to listSections. */
    public PagedCallSettings.Builder<
            ListSectionsRequest, ListSectionsResponse, ListSectionsPagedResponse>
        listSectionsSettings() {
      return listSectionsSettings;
    }

    /** Returns the builder for the settings used for calls to positionSection. */
    public UnaryCallSettings.Builder<PositionSectionRequest, PositionSectionResponse>
        positionSectionSettings() {
      return positionSectionSettings;
    }

    /** Returns the builder for the settings used for calls to listSectionItems. */
    public PagedCallSettings.Builder<
            ListSectionItemsRequest, ListSectionItemsResponse, ListSectionItemsPagedResponse>
        listSectionItemsSettings() {
      return listSectionItemsSettings;
    }

    /** Returns the builder for the settings used for calls to moveSectionItem. */
    public UnaryCallSettings.Builder<MoveSectionItemRequest, MoveSectionItemResponse>
        moveSectionItemSettings() {
      return moveSectionItemSettings;
    }

    /** Returns the builder for the settings used for calls to replaceMessageCards. */
    public UnaryCallSettings.Builder<ReplaceMessageCardsRequest, ReplaceMessageCardsResponse>
        replaceMessageCardsSettings() {
      return replaceMessageCardsSettings;
    }

    @Override
    public ChatServiceStubSettings build() throws IOException {
      return new ChatServiceStubSettings(this);
    }
  }
}

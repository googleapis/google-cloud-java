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

package com.google.chat.v1;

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
import com.google.chat.v1.stub.ChatServiceStubSettings;
import com.google.protobuf.Empty;
import java.io.IOException;
import java.util.List;
import javax.annotation.Generated;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

// AUTO-GENERATED DOCUMENTATION AND CLASS.
/**
 * Settings class to configure an instance of {@link ChatServiceClient}.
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
 * ChatServiceSettings.Builder chatServiceSettingsBuilder = ChatServiceSettings.newBuilder();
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
 * ChatServiceSettings chatServiceSettings = chatServiceSettingsBuilder.build();
 * }</pre>
 *
 * <p>Please refer to the <a href="https://docs.cloud.google.com/java/docs/client-retries">Client
 * Side Retry Guide</a> for additional support in setting retries.
 */
@NullMarked
@Generated("by gapic-generator-java")
public class ChatServiceSettings extends ClientSettings<ChatServiceSettings> {

  /** Returns the object with the settings used for calls to createMessage. */
  public UnaryCallSettings<CreateMessageRequest, Message> createMessageSettings() {
    return ((ChatServiceStubSettings) getStubSettings()).createMessageSettings();
  }

  /** Returns the object with the settings used for calls to listMessages. */
  public PagedCallSettings<ListMessagesRequest, ListMessagesResponse, ListMessagesPagedResponse>
      listMessagesSettings() {
    return ((ChatServiceStubSettings) getStubSettings()).listMessagesSettings();
  }

  /** Returns the object with the settings used for calls to listMemberships. */
  public PagedCallSettings<
          ListMembershipsRequest, ListMembershipsResponse, ListMembershipsPagedResponse>
      listMembershipsSettings() {
    return ((ChatServiceStubSettings) getStubSettings()).listMembershipsSettings();
  }

  /** Returns the object with the settings used for calls to getMembership. */
  public UnaryCallSettings<GetMembershipRequest, Membership> getMembershipSettings() {
    return ((ChatServiceStubSettings) getStubSettings()).getMembershipSettings();
  }

  /** Returns the object with the settings used for calls to getMessage. */
  public UnaryCallSettings<GetMessageRequest, Message> getMessageSettings() {
    return ((ChatServiceStubSettings) getStubSettings()).getMessageSettings();
  }

  /** Returns the object with the settings used for calls to updateMessage. */
  public UnaryCallSettings<UpdateMessageRequest, Message> updateMessageSettings() {
    return ((ChatServiceStubSettings) getStubSettings()).updateMessageSettings();
  }

  /** Returns the object with the settings used for calls to deleteMessage. */
  public UnaryCallSettings<DeleteMessageRequest, Empty> deleteMessageSettings() {
    return ((ChatServiceStubSettings) getStubSettings()).deleteMessageSettings();
  }

  /** Returns the object with the settings used for calls to searchMessages. */
  public PagedCallSettings<
          SearchMessagesRequest, SearchMessagesResponse, SearchMessagesPagedResponse>
      searchMessagesSettings() {
    return ((ChatServiceStubSettings) getStubSettings()).searchMessagesSettings();
  }

  /** Returns the object with the settings used for calls to createStreamMessage. */
  public UnaryCallSettings<CreateStreamMessageRequest, StreamMessage>
      createStreamMessageSettings() {
    return ((ChatServiceStubSettings) getStubSettings()).createStreamMessageSettings();
  }

  /** Returns the object with the settings used for calls to appendStreamMessageContent. */
  public UnaryCallSettings<AppendStreamMessageContentRequest, StreamMessage>
      appendStreamMessageContentSettings() {
    return ((ChatServiceStubSettings) getStubSettings()).appendStreamMessageContentSettings();
  }

  /** Returns the object with the settings used for calls to updateStreamMessage. */
  public UnaryCallSettings<UpdateStreamMessageRequest, StreamMessage>
      updateStreamMessageSettings() {
    return ((ChatServiceStubSettings) getStubSettings()).updateStreamMessageSettings();
  }

  /** Returns the object with the settings used for calls to commitStreamMessage. */
  public UnaryCallSettings<CommitStreamMessageRequest, CommitStreamMessageResponse>
      commitStreamMessageSettings() {
    return ((ChatServiceStubSettings) getStubSettings()).commitStreamMessageSettings();
  }

  /** Returns the object with the settings used for calls to deleteStreamMessage. */
  public UnaryCallSettings<DeleteStreamMessageRequest, Empty> deleteStreamMessageSettings() {
    return ((ChatServiceStubSettings) getStubSettings()).deleteStreamMessageSettings();
  }

  /** Returns the object with the settings used for calls to getAttachment. */
  public UnaryCallSettings<GetAttachmentRequest, Attachment> getAttachmentSettings() {
    return ((ChatServiceStubSettings) getStubSettings()).getAttachmentSettings();
  }

  /** Returns the object with the settings used for calls to uploadAttachment. */
  public UnaryCallSettings<UploadAttachmentRequest, UploadAttachmentResponse>
      uploadAttachmentSettings() {
    return ((ChatServiceStubSettings) getStubSettings()).uploadAttachmentSettings();
  }

  /** Returns the object with the settings used for calls to listSpaces. */
  public PagedCallSettings<ListSpacesRequest, ListSpacesResponse, ListSpacesPagedResponse>
      listSpacesSettings() {
    return ((ChatServiceStubSettings) getStubSettings()).listSpacesSettings();
  }

  /** Returns the object with the settings used for calls to searchSpaces. */
  public PagedCallSettings<SearchSpacesRequest, SearchSpacesResponse, SearchSpacesPagedResponse>
      searchSpacesSettings() {
    return ((ChatServiceStubSettings) getStubSettings()).searchSpacesSettings();
  }

  /** Returns the object with the settings used for calls to getSpace. */
  public UnaryCallSettings<GetSpaceRequest, Space> getSpaceSettings() {
    return ((ChatServiceStubSettings) getStubSettings()).getSpaceSettings();
  }

  /** Returns the object with the settings used for calls to createSpace. */
  public UnaryCallSettings<CreateSpaceRequest, Space> createSpaceSettings() {
    return ((ChatServiceStubSettings) getStubSettings()).createSpaceSettings();
  }

  /** Returns the object with the settings used for calls to setUpSpace. */
  public UnaryCallSettings<SetUpSpaceRequest, Space> setUpSpaceSettings() {
    return ((ChatServiceStubSettings) getStubSettings()).setUpSpaceSettings();
  }

  /** Returns the object with the settings used for calls to updateSpace. */
  public UnaryCallSettings<UpdateSpaceRequest, Space> updateSpaceSettings() {
    return ((ChatServiceStubSettings) getStubSettings()).updateSpaceSettings();
  }

  /** Returns the object with the settings used for calls to deleteSpace. */
  public UnaryCallSettings<DeleteSpaceRequest, Empty> deleteSpaceSettings() {
    return ((ChatServiceStubSettings) getStubSettings()).deleteSpaceSettings();
  }

  /** Returns the object with the settings used for calls to completeImportSpace. */
  public UnaryCallSettings<CompleteImportSpaceRequest, CompleteImportSpaceResponse>
      completeImportSpaceSettings() {
    return ((ChatServiceStubSettings) getStubSettings()).completeImportSpaceSettings();
  }

  /** Returns the object with the settings used for calls to findDirectMessage. */
  public UnaryCallSettings<FindDirectMessageRequest, Space> findDirectMessageSettings() {
    return ((ChatServiceStubSettings) getStubSettings()).findDirectMessageSettings();
  }

  /** Returns the object with the settings used for calls to findGroupChats. */
  public PagedCallSettings<
          FindGroupChatsRequest, FindGroupChatsResponse, FindGroupChatsPagedResponse>
      findGroupChatsSettings() {
    return ((ChatServiceStubSettings) getStubSettings()).findGroupChatsSettings();
  }

  /** Returns the object with the settings used for calls to createMembership. */
  public UnaryCallSettings<CreateMembershipRequest, Membership> createMembershipSettings() {
    return ((ChatServiceStubSettings) getStubSettings()).createMembershipSettings();
  }

  /** Returns the object with the settings used for calls to updateMembership. */
  public UnaryCallSettings<UpdateMembershipRequest, Membership> updateMembershipSettings() {
    return ((ChatServiceStubSettings) getStubSettings()).updateMembershipSettings();
  }

  /** Returns the object with the settings used for calls to deleteMembership. */
  public UnaryCallSettings<DeleteMembershipRequest, Membership> deleteMembershipSettings() {
    return ((ChatServiceStubSettings) getStubSettings()).deleteMembershipSettings();
  }

  /** Returns the object with the settings used for calls to createReaction. */
  public UnaryCallSettings<CreateReactionRequest, Reaction> createReactionSettings() {
    return ((ChatServiceStubSettings) getStubSettings()).createReactionSettings();
  }

  /** Returns the object with the settings used for calls to listReactions. */
  public PagedCallSettings<ListReactionsRequest, ListReactionsResponse, ListReactionsPagedResponse>
      listReactionsSettings() {
    return ((ChatServiceStubSettings) getStubSettings()).listReactionsSettings();
  }

  /** Returns the object with the settings used for calls to deleteReaction. */
  public UnaryCallSettings<DeleteReactionRequest, Empty> deleteReactionSettings() {
    return ((ChatServiceStubSettings) getStubSettings()).deleteReactionSettings();
  }

  /** Returns the object with the settings used for calls to listMessagePins. */
  public PagedCallSettings<
          ListMessagePinsRequest, ListMessagePinsResponse, ListMessagePinsPagedResponse>
      listMessagePinsSettings() {
    return ((ChatServiceStubSettings) getStubSettings()).listMessagePinsSettings();
  }

  /** Returns the object with the settings used for calls to createMessagePin. */
  public UnaryCallSettings<CreateMessagePinRequest, MessagePin> createMessagePinSettings() {
    return ((ChatServiceStubSettings) getStubSettings()).createMessagePinSettings();
  }

  /** Returns the object with the settings used for calls to deleteMessagePin. */
  public UnaryCallSettings<DeleteMessagePinRequest, Empty> deleteMessagePinSettings() {
    return ((ChatServiceStubSettings) getStubSettings()).deleteMessagePinSettings();
  }

  /** Returns the object with the settings used for calls to createCustomEmoji. */
  public UnaryCallSettings<CreateCustomEmojiRequest, CustomEmoji> createCustomEmojiSettings() {
    return ((ChatServiceStubSettings) getStubSettings()).createCustomEmojiSettings();
  }

  /** Returns the object with the settings used for calls to getCustomEmoji. */
  public UnaryCallSettings<GetCustomEmojiRequest, CustomEmoji> getCustomEmojiSettings() {
    return ((ChatServiceStubSettings) getStubSettings()).getCustomEmojiSettings();
  }

  /** Returns the object with the settings used for calls to listCustomEmojis. */
  public PagedCallSettings<
          ListCustomEmojisRequest, ListCustomEmojisResponse, ListCustomEmojisPagedResponse>
      listCustomEmojisSettings() {
    return ((ChatServiceStubSettings) getStubSettings()).listCustomEmojisSettings();
  }

  /** Returns the object with the settings used for calls to deleteCustomEmoji. */
  public UnaryCallSettings<DeleteCustomEmojiRequest, Empty> deleteCustomEmojiSettings() {
    return ((ChatServiceStubSettings) getStubSettings()).deleteCustomEmojiSettings();
  }

  /** Returns the object with the settings used for calls to getSpaceReadState. */
  public UnaryCallSettings<GetSpaceReadStateRequest, SpaceReadState> getSpaceReadStateSettings() {
    return ((ChatServiceStubSettings) getStubSettings()).getSpaceReadStateSettings();
  }

  /** Returns the object with the settings used for calls to updateSpaceReadState. */
  public UnaryCallSettings<UpdateSpaceReadStateRequest, SpaceReadState>
      updateSpaceReadStateSettings() {
    return ((ChatServiceStubSettings) getStubSettings()).updateSpaceReadStateSettings();
  }

  /** Returns the object with the settings used for calls to updateThreadReadState. */
  public UnaryCallSettings<UpdateThreadReadStateRequest, ThreadReadState>
      updateThreadReadStateSettings() {
    return ((ChatServiceStubSettings) getStubSettings()).updateThreadReadStateSettings();
  }

  /** Returns the object with the settings used for calls to getThreadReadState. */
  public UnaryCallSettings<GetThreadReadStateRequest, ThreadReadState>
      getThreadReadStateSettings() {
    return ((ChatServiceStubSettings) getStubSettings()).getThreadReadStateSettings();
  }

  /** Returns the object with the settings used for calls to getThread. */
  public UnaryCallSettings<GetThreadRequest, Thread> getThreadSettings() {
    return ((ChatServiceStubSettings) getStubSettings()).getThreadSettings();
  }

  /** Returns the object with the settings used for calls to updateThread. */
  public UnaryCallSettings<UpdateThreadRequest, Thread> updateThreadSettings() {
    return ((ChatServiceStubSettings) getStubSettings()).updateThreadSettings();
  }

  /** Returns the object with the settings used for calls to listThreads. */
  public PagedCallSettings<ListThreadsRequest, ListThreadsResponse, ListThreadsPagedResponse>
      listThreadsSettings() {
    return ((ChatServiceStubSettings) getStubSettings()).listThreadsSettings();
  }

  /** Returns the object with the settings used for calls to getAvailability. */
  public UnaryCallSettings<GetAvailabilityRequest, Availability> getAvailabilitySettings() {
    return ((ChatServiceStubSettings) getStubSettings()).getAvailabilitySettings();
  }

  /** Returns the object with the settings used for calls to markAsActive. */
  public UnaryCallSettings<MarkAsActiveRequest, Availability> markAsActiveSettings() {
    return ((ChatServiceStubSettings) getStubSettings()).markAsActiveSettings();
  }

  /** Returns the object with the settings used for calls to markAsAway. */
  public UnaryCallSettings<MarkAsAwayRequest, Availability> markAsAwaySettings() {
    return ((ChatServiceStubSettings) getStubSettings()).markAsAwaySettings();
  }

  /** Returns the object with the settings used for calls to markAsDoNotDisturb. */
  public UnaryCallSettings<MarkAsDoNotDisturbRequest, Availability> markAsDoNotDisturbSettings() {
    return ((ChatServiceStubSettings) getStubSettings()).markAsDoNotDisturbSettings();
  }

  /** Returns the object with the settings used for calls to updateAvailability. */
  public UnaryCallSettings<UpdateAvailabilityRequest, Availability> updateAvailabilitySettings() {
    return ((ChatServiceStubSettings) getStubSettings()).updateAvailabilitySettings();
  }

  /** Returns the object with the settings used for calls to getSpaceEvent. */
  public UnaryCallSettings<GetSpaceEventRequest, SpaceEvent> getSpaceEventSettings() {
    return ((ChatServiceStubSettings) getStubSettings()).getSpaceEventSettings();
  }

  /** Returns the object with the settings used for calls to listSpaceEvents. */
  public PagedCallSettings<
          ListSpaceEventsRequest, ListSpaceEventsResponse, ListSpaceEventsPagedResponse>
      listSpaceEventsSettings() {
    return ((ChatServiceStubSettings) getStubSettings()).listSpaceEventsSettings();
  }

  /** Returns the object with the settings used for calls to getSpaceNotificationSetting. */
  public UnaryCallSettings<GetSpaceNotificationSettingRequest, SpaceNotificationSetting>
      getSpaceNotificationSettingSettings() {
    return ((ChatServiceStubSettings) getStubSettings()).getSpaceNotificationSettingSettings();
  }

  /** Returns the object with the settings used for calls to updateSpaceNotificationSetting. */
  public UnaryCallSettings<UpdateSpaceNotificationSettingRequest, SpaceNotificationSetting>
      updateSpaceNotificationSettingSettings() {
    return ((ChatServiceStubSettings) getStubSettings()).updateSpaceNotificationSettingSettings();
  }

  /** Returns the object with the settings used for calls to createSection. */
  public UnaryCallSettings<CreateSectionRequest, Section> createSectionSettings() {
    return ((ChatServiceStubSettings) getStubSettings()).createSectionSettings();
  }

  /** Returns the object with the settings used for calls to deleteSection. */
  public UnaryCallSettings<DeleteSectionRequest, Empty> deleteSectionSettings() {
    return ((ChatServiceStubSettings) getStubSettings()).deleteSectionSettings();
  }

  /** Returns the object with the settings used for calls to updateSection. */
  public UnaryCallSettings<UpdateSectionRequest, Section> updateSectionSettings() {
    return ((ChatServiceStubSettings) getStubSettings()).updateSectionSettings();
  }

  /** Returns the object with the settings used for calls to listSections. */
  public PagedCallSettings<ListSectionsRequest, ListSectionsResponse, ListSectionsPagedResponse>
      listSectionsSettings() {
    return ((ChatServiceStubSettings) getStubSettings()).listSectionsSettings();
  }

  /** Returns the object with the settings used for calls to positionSection. */
  public UnaryCallSettings<PositionSectionRequest, PositionSectionResponse>
      positionSectionSettings() {
    return ((ChatServiceStubSettings) getStubSettings()).positionSectionSettings();
  }

  /** Returns the object with the settings used for calls to listSectionItems. */
  public PagedCallSettings<
          ListSectionItemsRequest, ListSectionItemsResponse, ListSectionItemsPagedResponse>
      listSectionItemsSettings() {
    return ((ChatServiceStubSettings) getStubSettings()).listSectionItemsSettings();
  }

  /** Returns the object with the settings used for calls to moveSectionItem. */
  public UnaryCallSettings<MoveSectionItemRequest, MoveSectionItemResponse>
      moveSectionItemSettings() {
    return ((ChatServiceStubSettings) getStubSettings()).moveSectionItemSettings();
  }

  /** Returns the object with the settings used for calls to replaceMessageCards. */
  public UnaryCallSettings<ReplaceMessageCardsRequest, ReplaceMessageCardsResponse>
      replaceMessageCardsSettings() {
    return ((ChatServiceStubSettings) getStubSettings()).replaceMessageCardsSettings();
  }

  public static final ChatServiceSettings create(ChatServiceStubSettings stub) throws IOException {
    return new ChatServiceSettings.Builder(stub.toBuilder()).build();
  }

  /** Returns a builder for the default ExecutorProvider for this service. */
  public static InstantiatingExecutorProvider.Builder defaultExecutorProviderBuilder() {
    return ChatServiceStubSettings.defaultExecutorProviderBuilder();
  }

  /** Returns the default service endpoint. */
  public static String getDefaultEndpoint() {
    return ChatServiceStubSettings.getDefaultEndpoint();
  }

  /** Returns the default service scopes. */
  public static List<String> getDefaultServiceScopes() {
    return ChatServiceStubSettings.getDefaultServiceScopes();
  }

  /** Returns a builder for the default credentials for this service. */
  public static GoogleCredentialsProvider.Builder defaultCredentialsProviderBuilder() {
    return ChatServiceStubSettings.defaultCredentialsProviderBuilder();
  }

  /** Returns a builder for the default gRPC ChannelProvider for this service. */
  public static InstantiatingGrpcChannelProvider.Builder defaultGrpcTransportProviderBuilder() {
    return ChatServiceStubSettings.defaultGrpcTransportProviderBuilder();
  }

  /** Returns a builder for the default REST ChannelProvider for this service. */
  @BetaApi
  public static InstantiatingHttpJsonChannelProvider.Builder
      defaultHttpJsonTransportProviderBuilder() {
    return ChatServiceStubSettings.defaultHttpJsonTransportProviderBuilder();
  }

  public static TransportChannelProvider defaultTransportChannelProvider() {
    return ChatServiceStubSettings.defaultTransportChannelProvider();
  }

  public static ApiClientHeaderProvider.Builder defaultApiClientHeaderProviderBuilder() {
    return ChatServiceStubSettings.defaultApiClientHeaderProviderBuilder();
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

  protected ChatServiceSettings(Builder settingsBuilder) throws IOException {
    super(settingsBuilder);
  }

  /** Builder for ChatServiceSettings. */
  public static class Builder extends ClientSettings.Builder<ChatServiceSettings, Builder> {

    protected Builder() throws IOException {
      this(((ClientContext) null));
    }

    protected Builder(@Nullable ClientContext clientContext) {
      super(ChatServiceStubSettings.newBuilder(clientContext));
    }

    protected Builder(ChatServiceSettings settings) {
      super(settings.getStubSettings().toBuilder());
    }

    protected Builder(ChatServiceStubSettings.Builder stubSettings) {
      super(stubSettings);
    }

    private static Builder createDefault() {
      return new Builder(ChatServiceStubSettings.newBuilder());
    }

    private static Builder createHttpJsonDefault() {
      return new Builder(ChatServiceStubSettings.newHttpJsonBuilder());
    }

    public ChatServiceStubSettings.Builder getStubSettingsBuilder() {
      return ((ChatServiceStubSettings.Builder) getStubSettings());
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

    /** Returns the builder for the settings used for calls to createMessage. */
    public UnaryCallSettings.Builder<CreateMessageRequest, Message> createMessageSettings() {
      return getStubSettingsBuilder().createMessageSettings();
    }

    /** Returns the builder for the settings used for calls to listMessages. */
    public PagedCallSettings.Builder<
            ListMessagesRequest, ListMessagesResponse, ListMessagesPagedResponse>
        listMessagesSettings() {
      return getStubSettingsBuilder().listMessagesSettings();
    }

    /** Returns the builder for the settings used for calls to listMemberships. */
    public PagedCallSettings.Builder<
            ListMembershipsRequest, ListMembershipsResponse, ListMembershipsPagedResponse>
        listMembershipsSettings() {
      return getStubSettingsBuilder().listMembershipsSettings();
    }

    /** Returns the builder for the settings used for calls to getMembership. */
    public UnaryCallSettings.Builder<GetMembershipRequest, Membership> getMembershipSettings() {
      return getStubSettingsBuilder().getMembershipSettings();
    }

    /** Returns the builder for the settings used for calls to getMessage. */
    public UnaryCallSettings.Builder<GetMessageRequest, Message> getMessageSettings() {
      return getStubSettingsBuilder().getMessageSettings();
    }

    /** Returns the builder for the settings used for calls to updateMessage. */
    public UnaryCallSettings.Builder<UpdateMessageRequest, Message> updateMessageSettings() {
      return getStubSettingsBuilder().updateMessageSettings();
    }

    /** Returns the builder for the settings used for calls to deleteMessage. */
    public UnaryCallSettings.Builder<DeleteMessageRequest, Empty> deleteMessageSettings() {
      return getStubSettingsBuilder().deleteMessageSettings();
    }

    /** Returns the builder for the settings used for calls to searchMessages. */
    public PagedCallSettings.Builder<
            SearchMessagesRequest, SearchMessagesResponse, SearchMessagesPagedResponse>
        searchMessagesSettings() {
      return getStubSettingsBuilder().searchMessagesSettings();
    }

    /** Returns the builder for the settings used for calls to createStreamMessage. */
    public UnaryCallSettings.Builder<CreateStreamMessageRequest, StreamMessage>
        createStreamMessageSettings() {
      return getStubSettingsBuilder().createStreamMessageSettings();
    }

    /** Returns the builder for the settings used for calls to appendStreamMessageContent. */
    public UnaryCallSettings.Builder<AppendStreamMessageContentRequest, StreamMessage>
        appendStreamMessageContentSettings() {
      return getStubSettingsBuilder().appendStreamMessageContentSettings();
    }

    /** Returns the builder for the settings used for calls to updateStreamMessage. */
    public UnaryCallSettings.Builder<UpdateStreamMessageRequest, StreamMessage>
        updateStreamMessageSettings() {
      return getStubSettingsBuilder().updateStreamMessageSettings();
    }

    /** Returns the builder for the settings used for calls to commitStreamMessage. */
    public UnaryCallSettings.Builder<CommitStreamMessageRequest, CommitStreamMessageResponse>
        commitStreamMessageSettings() {
      return getStubSettingsBuilder().commitStreamMessageSettings();
    }

    /** Returns the builder for the settings used for calls to deleteStreamMessage. */
    public UnaryCallSettings.Builder<DeleteStreamMessageRequest, Empty>
        deleteStreamMessageSettings() {
      return getStubSettingsBuilder().deleteStreamMessageSettings();
    }

    /** Returns the builder for the settings used for calls to getAttachment. */
    public UnaryCallSettings.Builder<GetAttachmentRequest, Attachment> getAttachmentSettings() {
      return getStubSettingsBuilder().getAttachmentSettings();
    }

    /** Returns the builder for the settings used for calls to uploadAttachment. */
    public UnaryCallSettings.Builder<UploadAttachmentRequest, UploadAttachmentResponse>
        uploadAttachmentSettings() {
      return getStubSettingsBuilder().uploadAttachmentSettings();
    }

    /** Returns the builder for the settings used for calls to listSpaces. */
    public PagedCallSettings.Builder<ListSpacesRequest, ListSpacesResponse, ListSpacesPagedResponse>
        listSpacesSettings() {
      return getStubSettingsBuilder().listSpacesSettings();
    }

    /** Returns the builder for the settings used for calls to searchSpaces. */
    public PagedCallSettings.Builder<
            SearchSpacesRequest, SearchSpacesResponse, SearchSpacesPagedResponse>
        searchSpacesSettings() {
      return getStubSettingsBuilder().searchSpacesSettings();
    }

    /** Returns the builder for the settings used for calls to getSpace. */
    public UnaryCallSettings.Builder<GetSpaceRequest, Space> getSpaceSettings() {
      return getStubSettingsBuilder().getSpaceSettings();
    }

    /** Returns the builder for the settings used for calls to createSpace. */
    public UnaryCallSettings.Builder<CreateSpaceRequest, Space> createSpaceSettings() {
      return getStubSettingsBuilder().createSpaceSettings();
    }

    /** Returns the builder for the settings used for calls to setUpSpace. */
    public UnaryCallSettings.Builder<SetUpSpaceRequest, Space> setUpSpaceSettings() {
      return getStubSettingsBuilder().setUpSpaceSettings();
    }

    /** Returns the builder for the settings used for calls to updateSpace. */
    public UnaryCallSettings.Builder<UpdateSpaceRequest, Space> updateSpaceSettings() {
      return getStubSettingsBuilder().updateSpaceSettings();
    }

    /** Returns the builder for the settings used for calls to deleteSpace. */
    public UnaryCallSettings.Builder<DeleteSpaceRequest, Empty> deleteSpaceSettings() {
      return getStubSettingsBuilder().deleteSpaceSettings();
    }

    /** Returns the builder for the settings used for calls to completeImportSpace. */
    public UnaryCallSettings.Builder<CompleteImportSpaceRequest, CompleteImportSpaceResponse>
        completeImportSpaceSettings() {
      return getStubSettingsBuilder().completeImportSpaceSettings();
    }

    /** Returns the builder for the settings used for calls to findDirectMessage. */
    public UnaryCallSettings.Builder<FindDirectMessageRequest, Space> findDirectMessageSettings() {
      return getStubSettingsBuilder().findDirectMessageSettings();
    }

    /** Returns the builder for the settings used for calls to findGroupChats. */
    public PagedCallSettings.Builder<
            FindGroupChatsRequest, FindGroupChatsResponse, FindGroupChatsPagedResponse>
        findGroupChatsSettings() {
      return getStubSettingsBuilder().findGroupChatsSettings();
    }

    /** Returns the builder for the settings used for calls to createMembership. */
    public UnaryCallSettings.Builder<CreateMembershipRequest, Membership>
        createMembershipSettings() {
      return getStubSettingsBuilder().createMembershipSettings();
    }

    /** Returns the builder for the settings used for calls to updateMembership. */
    public UnaryCallSettings.Builder<UpdateMembershipRequest, Membership>
        updateMembershipSettings() {
      return getStubSettingsBuilder().updateMembershipSettings();
    }

    /** Returns the builder for the settings used for calls to deleteMembership. */
    public UnaryCallSettings.Builder<DeleteMembershipRequest, Membership>
        deleteMembershipSettings() {
      return getStubSettingsBuilder().deleteMembershipSettings();
    }

    /** Returns the builder for the settings used for calls to createReaction. */
    public UnaryCallSettings.Builder<CreateReactionRequest, Reaction> createReactionSettings() {
      return getStubSettingsBuilder().createReactionSettings();
    }

    /** Returns the builder for the settings used for calls to listReactions. */
    public PagedCallSettings.Builder<
            ListReactionsRequest, ListReactionsResponse, ListReactionsPagedResponse>
        listReactionsSettings() {
      return getStubSettingsBuilder().listReactionsSettings();
    }

    /** Returns the builder for the settings used for calls to deleteReaction. */
    public UnaryCallSettings.Builder<DeleteReactionRequest, Empty> deleteReactionSettings() {
      return getStubSettingsBuilder().deleteReactionSettings();
    }

    /** Returns the builder for the settings used for calls to listMessagePins. */
    public PagedCallSettings.Builder<
            ListMessagePinsRequest, ListMessagePinsResponse, ListMessagePinsPagedResponse>
        listMessagePinsSettings() {
      return getStubSettingsBuilder().listMessagePinsSettings();
    }

    /** Returns the builder for the settings used for calls to createMessagePin. */
    public UnaryCallSettings.Builder<CreateMessagePinRequest, MessagePin>
        createMessagePinSettings() {
      return getStubSettingsBuilder().createMessagePinSettings();
    }

    /** Returns the builder for the settings used for calls to deleteMessagePin. */
    public UnaryCallSettings.Builder<DeleteMessagePinRequest, Empty> deleteMessagePinSettings() {
      return getStubSettingsBuilder().deleteMessagePinSettings();
    }

    /** Returns the builder for the settings used for calls to createCustomEmoji. */
    public UnaryCallSettings.Builder<CreateCustomEmojiRequest, CustomEmoji>
        createCustomEmojiSettings() {
      return getStubSettingsBuilder().createCustomEmojiSettings();
    }

    /** Returns the builder for the settings used for calls to getCustomEmoji. */
    public UnaryCallSettings.Builder<GetCustomEmojiRequest, CustomEmoji> getCustomEmojiSettings() {
      return getStubSettingsBuilder().getCustomEmojiSettings();
    }

    /** Returns the builder for the settings used for calls to listCustomEmojis. */
    public PagedCallSettings.Builder<
            ListCustomEmojisRequest, ListCustomEmojisResponse, ListCustomEmojisPagedResponse>
        listCustomEmojisSettings() {
      return getStubSettingsBuilder().listCustomEmojisSettings();
    }

    /** Returns the builder for the settings used for calls to deleteCustomEmoji. */
    public UnaryCallSettings.Builder<DeleteCustomEmojiRequest, Empty> deleteCustomEmojiSettings() {
      return getStubSettingsBuilder().deleteCustomEmojiSettings();
    }

    /** Returns the builder for the settings used for calls to getSpaceReadState. */
    public UnaryCallSettings.Builder<GetSpaceReadStateRequest, SpaceReadState>
        getSpaceReadStateSettings() {
      return getStubSettingsBuilder().getSpaceReadStateSettings();
    }

    /** Returns the builder for the settings used for calls to updateSpaceReadState. */
    public UnaryCallSettings.Builder<UpdateSpaceReadStateRequest, SpaceReadState>
        updateSpaceReadStateSettings() {
      return getStubSettingsBuilder().updateSpaceReadStateSettings();
    }

    /** Returns the builder for the settings used for calls to updateThreadReadState. */
    public UnaryCallSettings.Builder<UpdateThreadReadStateRequest, ThreadReadState>
        updateThreadReadStateSettings() {
      return getStubSettingsBuilder().updateThreadReadStateSettings();
    }

    /** Returns the builder for the settings used for calls to getThreadReadState. */
    public UnaryCallSettings.Builder<GetThreadReadStateRequest, ThreadReadState>
        getThreadReadStateSettings() {
      return getStubSettingsBuilder().getThreadReadStateSettings();
    }

    /** Returns the builder for the settings used for calls to getThread. */
    public UnaryCallSettings.Builder<GetThreadRequest, Thread> getThreadSettings() {
      return getStubSettingsBuilder().getThreadSettings();
    }

    /** Returns the builder for the settings used for calls to updateThread. */
    public UnaryCallSettings.Builder<UpdateThreadRequest, Thread> updateThreadSettings() {
      return getStubSettingsBuilder().updateThreadSettings();
    }

    /** Returns the builder for the settings used for calls to listThreads. */
    public PagedCallSettings.Builder<
            ListThreadsRequest, ListThreadsResponse, ListThreadsPagedResponse>
        listThreadsSettings() {
      return getStubSettingsBuilder().listThreadsSettings();
    }

    /** Returns the builder for the settings used for calls to getAvailability. */
    public UnaryCallSettings.Builder<GetAvailabilityRequest, Availability>
        getAvailabilitySettings() {
      return getStubSettingsBuilder().getAvailabilitySettings();
    }

    /** Returns the builder for the settings used for calls to markAsActive. */
    public UnaryCallSettings.Builder<MarkAsActiveRequest, Availability> markAsActiveSettings() {
      return getStubSettingsBuilder().markAsActiveSettings();
    }

    /** Returns the builder for the settings used for calls to markAsAway. */
    public UnaryCallSettings.Builder<MarkAsAwayRequest, Availability> markAsAwaySettings() {
      return getStubSettingsBuilder().markAsAwaySettings();
    }

    /** Returns the builder for the settings used for calls to markAsDoNotDisturb. */
    public UnaryCallSettings.Builder<MarkAsDoNotDisturbRequest, Availability>
        markAsDoNotDisturbSettings() {
      return getStubSettingsBuilder().markAsDoNotDisturbSettings();
    }

    /** Returns the builder for the settings used for calls to updateAvailability. */
    public UnaryCallSettings.Builder<UpdateAvailabilityRequest, Availability>
        updateAvailabilitySettings() {
      return getStubSettingsBuilder().updateAvailabilitySettings();
    }

    /** Returns the builder for the settings used for calls to getSpaceEvent. */
    public UnaryCallSettings.Builder<GetSpaceEventRequest, SpaceEvent> getSpaceEventSettings() {
      return getStubSettingsBuilder().getSpaceEventSettings();
    }

    /** Returns the builder for the settings used for calls to listSpaceEvents. */
    public PagedCallSettings.Builder<
            ListSpaceEventsRequest, ListSpaceEventsResponse, ListSpaceEventsPagedResponse>
        listSpaceEventsSettings() {
      return getStubSettingsBuilder().listSpaceEventsSettings();
    }

    /** Returns the builder for the settings used for calls to getSpaceNotificationSetting. */
    public UnaryCallSettings.Builder<GetSpaceNotificationSettingRequest, SpaceNotificationSetting>
        getSpaceNotificationSettingSettings() {
      return getStubSettingsBuilder().getSpaceNotificationSettingSettings();
    }

    /** Returns the builder for the settings used for calls to updateSpaceNotificationSetting. */
    public UnaryCallSettings.Builder<
            UpdateSpaceNotificationSettingRequest, SpaceNotificationSetting>
        updateSpaceNotificationSettingSettings() {
      return getStubSettingsBuilder().updateSpaceNotificationSettingSettings();
    }

    /** Returns the builder for the settings used for calls to createSection. */
    public UnaryCallSettings.Builder<CreateSectionRequest, Section> createSectionSettings() {
      return getStubSettingsBuilder().createSectionSettings();
    }

    /** Returns the builder for the settings used for calls to deleteSection. */
    public UnaryCallSettings.Builder<DeleteSectionRequest, Empty> deleteSectionSettings() {
      return getStubSettingsBuilder().deleteSectionSettings();
    }

    /** Returns the builder for the settings used for calls to updateSection. */
    public UnaryCallSettings.Builder<UpdateSectionRequest, Section> updateSectionSettings() {
      return getStubSettingsBuilder().updateSectionSettings();
    }

    /** Returns the builder for the settings used for calls to listSections. */
    public PagedCallSettings.Builder<
            ListSectionsRequest, ListSectionsResponse, ListSectionsPagedResponse>
        listSectionsSettings() {
      return getStubSettingsBuilder().listSectionsSettings();
    }

    /** Returns the builder for the settings used for calls to positionSection. */
    public UnaryCallSettings.Builder<PositionSectionRequest, PositionSectionResponse>
        positionSectionSettings() {
      return getStubSettingsBuilder().positionSectionSettings();
    }

    /** Returns the builder for the settings used for calls to listSectionItems. */
    public PagedCallSettings.Builder<
            ListSectionItemsRequest, ListSectionItemsResponse, ListSectionItemsPagedResponse>
        listSectionItemsSettings() {
      return getStubSettingsBuilder().listSectionItemsSettings();
    }

    /** Returns the builder for the settings used for calls to moveSectionItem. */
    public UnaryCallSettings.Builder<MoveSectionItemRequest, MoveSectionItemResponse>
        moveSectionItemSettings() {
      return getStubSettingsBuilder().moveSectionItemSettings();
    }

    /** Returns the builder for the settings used for calls to replaceMessageCards. */
    public UnaryCallSettings.Builder<ReplaceMessageCardsRequest, ReplaceMessageCardsResponse>
        replaceMessageCardsSettings() {
      return getStubSettingsBuilder().replaceMessageCardsSettings();
    }

    @Override
    public ChatServiceSettings build() throws IOException {
      return new ChatServiceSettings(this);
    }
  }
}

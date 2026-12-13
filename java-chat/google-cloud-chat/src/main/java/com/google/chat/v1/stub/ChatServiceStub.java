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

import com.google.api.gax.core.BackgroundResource;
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
import com.google.chat.v1.SearchMessagesRequest;
import com.google.chat.v1.SearchMessagesResponse;
import com.google.chat.v1.SearchSpacesRequest;
import com.google.chat.v1.SearchSpacesResponse;
import com.google.chat.v1.Section;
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
import com.google.protobuf.Empty;
import javax.annotation.Generated;
import org.jspecify.annotations.NullMarked;

// AUTO-GENERATED DOCUMENTATION AND CLASS.
/**
 * Base stub class for the ChatService service API.
 *
 * <p>This class is for advanced usage and reflects the underlying API directly.
 */
@NullMarked
@Generated("by gapic-generator-java")
public abstract class ChatServiceStub implements BackgroundResource {

  public UnaryCallable<CreateMessageRequest, Message> createMessageCallable() {
    throw new UnsupportedOperationException("Not implemented: createMessageCallable()");
  }

  public UnaryCallable<ListMessagesRequest, ListMessagesPagedResponse> listMessagesPagedCallable() {
    throw new UnsupportedOperationException("Not implemented: listMessagesPagedCallable()");
  }

  public UnaryCallable<ListMessagesRequest, ListMessagesResponse> listMessagesCallable() {
    throw new UnsupportedOperationException("Not implemented: listMessagesCallable()");
  }

  public UnaryCallable<ListMembershipsRequest, ListMembershipsPagedResponse>
      listMembershipsPagedCallable() {
    throw new UnsupportedOperationException("Not implemented: listMembershipsPagedCallable()");
  }

  public UnaryCallable<ListMembershipsRequest, ListMembershipsResponse> listMembershipsCallable() {
    throw new UnsupportedOperationException("Not implemented: listMembershipsCallable()");
  }

  public UnaryCallable<GetMembershipRequest, Membership> getMembershipCallable() {
    throw new UnsupportedOperationException("Not implemented: getMembershipCallable()");
  }

  public UnaryCallable<GetMessageRequest, Message> getMessageCallable() {
    throw new UnsupportedOperationException("Not implemented: getMessageCallable()");
  }

  public UnaryCallable<UpdateMessageRequest, Message> updateMessageCallable() {
    throw new UnsupportedOperationException("Not implemented: updateMessageCallable()");
  }

  public UnaryCallable<DeleteMessageRequest, Empty> deleteMessageCallable() {
    throw new UnsupportedOperationException("Not implemented: deleteMessageCallable()");
  }

  public UnaryCallable<SearchMessagesRequest, SearchMessagesPagedResponse>
      searchMessagesPagedCallable() {
    throw new UnsupportedOperationException("Not implemented: searchMessagesPagedCallable()");
  }

  public UnaryCallable<SearchMessagesRequest, SearchMessagesResponse> searchMessagesCallable() {
    throw new UnsupportedOperationException("Not implemented: searchMessagesCallable()");
  }

  public UnaryCallable<CreateStreamMessageRequest, StreamMessage> createStreamMessageCallable() {
    throw new UnsupportedOperationException("Not implemented: createStreamMessageCallable()");
  }

  public UnaryCallable<AppendStreamMessageContentRequest, StreamMessage>
      appendStreamMessageContentCallable() {
    throw new UnsupportedOperationException(
        "Not implemented: appendStreamMessageContentCallable()");
  }

  public UnaryCallable<UpdateStreamMessageRequest, StreamMessage> updateStreamMessageCallable() {
    throw new UnsupportedOperationException("Not implemented: updateStreamMessageCallable()");
  }

  public UnaryCallable<CommitStreamMessageRequest, CommitStreamMessageResponse>
      commitStreamMessageCallable() {
    throw new UnsupportedOperationException("Not implemented: commitStreamMessageCallable()");
  }

  public UnaryCallable<DeleteStreamMessageRequest, Empty> deleteStreamMessageCallable() {
    throw new UnsupportedOperationException("Not implemented: deleteStreamMessageCallable()");
  }

  public UnaryCallable<GetAttachmentRequest, Attachment> getAttachmentCallable() {
    throw new UnsupportedOperationException("Not implemented: getAttachmentCallable()");
  }

  public UnaryCallable<UploadAttachmentRequest, UploadAttachmentResponse>
      uploadAttachmentCallable() {
    throw new UnsupportedOperationException("Not implemented: uploadAttachmentCallable()");
  }

  public UnaryCallable<ListSpacesRequest, ListSpacesPagedResponse> listSpacesPagedCallable() {
    throw new UnsupportedOperationException("Not implemented: listSpacesPagedCallable()");
  }

  public UnaryCallable<ListSpacesRequest, ListSpacesResponse> listSpacesCallable() {
    throw new UnsupportedOperationException("Not implemented: listSpacesCallable()");
  }

  public UnaryCallable<SearchSpacesRequest, SearchSpacesPagedResponse> searchSpacesPagedCallable() {
    throw new UnsupportedOperationException("Not implemented: searchSpacesPagedCallable()");
  }

  public UnaryCallable<SearchSpacesRequest, SearchSpacesResponse> searchSpacesCallable() {
    throw new UnsupportedOperationException("Not implemented: searchSpacesCallable()");
  }

  public UnaryCallable<GetSpaceRequest, Space> getSpaceCallable() {
    throw new UnsupportedOperationException("Not implemented: getSpaceCallable()");
  }

  public UnaryCallable<CreateSpaceRequest, Space> createSpaceCallable() {
    throw new UnsupportedOperationException("Not implemented: createSpaceCallable()");
  }

  public UnaryCallable<SetUpSpaceRequest, Space> setUpSpaceCallable() {
    throw new UnsupportedOperationException("Not implemented: setUpSpaceCallable()");
  }

  public UnaryCallable<UpdateSpaceRequest, Space> updateSpaceCallable() {
    throw new UnsupportedOperationException("Not implemented: updateSpaceCallable()");
  }

  public UnaryCallable<DeleteSpaceRequest, Empty> deleteSpaceCallable() {
    throw new UnsupportedOperationException("Not implemented: deleteSpaceCallable()");
  }

  public UnaryCallable<CompleteImportSpaceRequest, CompleteImportSpaceResponse>
      completeImportSpaceCallable() {
    throw new UnsupportedOperationException("Not implemented: completeImportSpaceCallable()");
  }

  public UnaryCallable<FindDirectMessageRequest, Space> findDirectMessageCallable() {
    throw new UnsupportedOperationException("Not implemented: findDirectMessageCallable()");
  }

  public UnaryCallable<FindGroupChatsRequest, FindGroupChatsPagedResponse>
      findGroupChatsPagedCallable() {
    throw new UnsupportedOperationException("Not implemented: findGroupChatsPagedCallable()");
  }

  public UnaryCallable<FindGroupChatsRequest, FindGroupChatsResponse> findGroupChatsCallable() {
    throw new UnsupportedOperationException("Not implemented: findGroupChatsCallable()");
  }

  public UnaryCallable<CreateMembershipRequest, Membership> createMembershipCallable() {
    throw new UnsupportedOperationException("Not implemented: createMembershipCallable()");
  }

  public UnaryCallable<UpdateMembershipRequest, Membership> updateMembershipCallable() {
    throw new UnsupportedOperationException("Not implemented: updateMembershipCallable()");
  }

  public UnaryCallable<DeleteMembershipRequest, Membership> deleteMembershipCallable() {
    throw new UnsupportedOperationException("Not implemented: deleteMembershipCallable()");
  }

  public UnaryCallable<CreateReactionRequest, Reaction> createReactionCallable() {
    throw new UnsupportedOperationException("Not implemented: createReactionCallable()");
  }

  public UnaryCallable<ListReactionsRequest, ListReactionsPagedResponse>
      listReactionsPagedCallable() {
    throw new UnsupportedOperationException("Not implemented: listReactionsPagedCallable()");
  }

  public UnaryCallable<ListReactionsRequest, ListReactionsResponse> listReactionsCallable() {
    throw new UnsupportedOperationException("Not implemented: listReactionsCallable()");
  }

  public UnaryCallable<DeleteReactionRequest, Empty> deleteReactionCallable() {
    throw new UnsupportedOperationException("Not implemented: deleteReactionCallable()");
  }

  public UnaryCallable<ListMessagePinsRequest, ListMessagePinsPagedResponse>
      listMessagePinsPagedCallable() {
    throw new UnsupportedOperationException("Not implemented: listMessagePinsPagedCallable()");
  }

  public UnaryCallable<ListMessagePinsRequest, ListMessagePinsResponse> listMessagePinsCallable() {
    throw new UnsupportedOperationException("Not implemented: listMessagePinsCallable()");
  }

  public UnaryCallable<CreateMessagePinRequest, MessagePin> createMessagePinCallable() {
    throw new UnsupportedOperationException("Not implemented: createMessagePinCallable()");
  }

  public UnaryCallable<DeleteMessagePinRequest, Empty> deleteMessagePinCallable() {
    throw new UnsupportedOperationException("Not implemented: deleteMessagePinCallable()");
  }

  public UnaryCallable<CreateCustomEmojiRequest, CustomEmoji> createCustomEmojiCallable() {
    throw new UnsupportedOperationException("Not implemented: createCustomEmojiCallable()");
  }

  public UnaryCallable<GetCustomEmojiRequest, CustomEmoji> getCustomEmojiCallable() {
    throw new UnsupportedOperationException("Not implemented: getCustomEmojiCallable()");
  }

  public UnaryCallable<ListCustomEmojisRequest, ListCustomEmojisPagedResponse>
      listCustomEmojisPagedCallable() {
    throw new UnsupportedOperationException("Not implemented: listCustomEmojisPagedCallable()");
  }

  public UnaryCallable<ListCustomEmojisRequest, ListCustomEmojisResponse>
      listCustomEmojisCallable() {
    throw new UnsupportedOperationException("Not implemented: listCustomEmojisCallable()");
  }

  public UnaryCallable<DeleteCustomEmojiRequest, Empty> deleteCustomEmojiCallable() {
    throw new UnsupportedOperationException("Not implemented: deleteCustomEmojiCallable()");
  }

  public UnaryCallable<GetSpaceReadStateRequest, SpaceReadState> getSpaceReadStateCallable() {
    throw new UnsupportedOperationException("Not implemented: getSpaceReadStateCallable()");
  }

  public UnaryCallable<UpdateSpaceReadStateRequest, SpaceReadState> updateSpaceReadStateCallable() {
    throw new UnsupportedOperationException("Not implemented: updateSpaceReadStateCallable()");
  }

  public UnaryCallable<UpdateThreadReadStateRequest, ThreadReadState>
      updateThreadReadStateCallable() {
    throw new UnsupportedOperationException("Not implemented: updateThreadReadStateCallable()");
  }

  public UnaryCallable<GetThreadReadStateRequest, ThreadReadState> getThreadReadStateCallable() {
    throw new UnsupportedOperationException("Not implemented: getThreadReadStateCallable()");
  }

  public UnaryCallable<GetThreadRequest, Thread> getThreadCallable() {
    throw new UnsupportedOperationException("Not implemented: getThreadCallable()");
  }

  public UnaryCallable<UpdateThreadRequest, Thread> updateThreadCallable() {
    throw new UnsupportedOperationException("Not implemented: updateThreadCallable()");
  }

  public UnaryCallable<ListThreadsRequest, ListThreadsPagedResponse> listThreadsPagedCallable() {
    throw new UnsupportedOperationException("Not implemented: listThreadsPagedCallable()");
  }

  public UnaryCallable<ListThreadsRequest, ListThreadsResponse> listThreadsCallable() {
    throw new UnsupportedOperationException("Not implemented: listThreadsCallable()");
  }

  public UnaryCallable<GetAvailabilityRequest, Availability> getAvailabilityCallable() {
    throw new UnsupportedOperationException("Not implemented: getAvailabilityCallable()");
  }

  public UnaryCallable<MarkAsActiveRequest, Availability> markAsActiveCallable() {
    throw new UnsupportedOperationException("Not implemented: markAsActiveCallable()");
  }

  public UnaryCallable<MarkAsAwayRequest, Availability> markAsAwayCallable() {
    throw new UnsupportedOperationException("Not implemented: markAsAwayCallable()");
  }

  public UnaryCallable<MarkAsDoNotDisturbRequest, Availability> markAsDoNotDisturbCallable() {
    throw new UnsupportedOperationException("Not implemented: markAsDoNotDisturbCallable()");
  }

  public UnaryCallable<UpdateAvailabilityRequest, Availability> updateAvailabilityCallable() {
    throw new UnsupportedOperationException("Not implemented: updateAvailabilityCallable()");
  }

  public UnaryCallable<GetSpaceEventRequest, SpaceEvent> getSpaceEventCallable() {
    throw new UnsupportedOperationException("Not implemented: getSpaceEventCallable()");
  }

  public UnaryCallable<ListSpaceEventsRequest, ListSpaceEventsPagedResponse>
      listSpaceEventsPagedCallable() {
    throw new UnsupportedOperationException("Not implemented: listSpaceEventsPagedCallable()");
  }

  public UnaryCallable<ListSpaceEventsRequest, ListSpaceEventsResponse> listSpaceEventsCallable() {
    throw new UnsupportedOperationException("Not implemented: listSpaceEventsCallable()");
  }

  public UnaryCallable<GetSpaceNotificationSettingRequest, SpaceNotificationSetting>
      getSpaceNotificationSettingCallable() {
    throw new UnsupportedOperationException(
        "Not implemented: getSpaceNotificationSettingCallable()");
  }

  public UnaryCallable<UpdateSpaceNotificationSettingRequest, SpaceNotificationSetting>
      updateSpaceNotificationSettingCallable() {
    throw new UnsupportedOperationException(
        "Not implemented: updateSpaceNotificationSettingCallable()");
  }

  public UnaryCallable<CreateSectionRequest, Section> createSectionCallable() {
    throw new UnsupportedOperationException("Not implemented: createSectionCallable()");
  }

  public UnaryCallable<DeleteSectionRequest, Empty> deleteSectionCallable() {
    throw new UnsupportedOperationException("Not implemented: deleteSectionCallable()");
  }

  public UnaryCallable<UpdateSectionRequest, Section> updateSectionCallable() {
    throw new UnsupportedOperationException("Not implemented: updateSectionCallable()");
  }

  public UnaryCallable<ListSectionsRequest, ListSectionsPagedResponse> listSectionsPagedCallable() {
    throw new UnsupportedOperationException("Not implemented: listSectionsPagedCallable()");
  }

  public UnaryCallable<ListSectionsRequest, ListSectionsResponse> listSectionsCallable() {
    throw new UnsupportedOperationException("Not implemented: listSectionsCallable()");
  }

  public UnaryCallable<PositionSectionRequest, PositionSectionResponse> positionSectionCallable() {
    throw new UnsupportedOperationException("Not implemented: positionSectionCallable()");
  }

  public UnaryCallable<ListSectionItemsRequest, ListSectionItemsPagedResponse>
      listSectionItemsPagedCallable() {
    throw new UnsupportedOperationException("Not implemented: listSectionItemsPagedCallable()");
  }

  public UnaryCallable<ListSectionItemsRequest, ListSectionItemsResponse>
      listSectionItemsCallable() {
    throw new UnsupportedOperationException("Not implemented: listSectionItemsCallable()");
  }

  public UnaryCallable<MoveSectionItemRequest, MoveSectionItemResponse> moveSectionItemCallable() {
    throw new UnsupportedOperationException("Not implemented: moveSectionItemCallable()");
  }

  public UnaryCallable<ReplaceMessageCardsRequest, ReplaceMessageCardsResponse>
      replaceMessageCardsCallable() {
    throw new UnsupportedOperationException("Not implemented: replaceMessageCardsCallable()");
  }

  @Override
  public abstract void close();
}

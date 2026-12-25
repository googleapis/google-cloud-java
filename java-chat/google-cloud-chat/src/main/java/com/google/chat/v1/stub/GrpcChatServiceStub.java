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
import com.google.api.gax.core.BackgroundResourceAggregation;
import com.google.api.gax.grpc.GrpcCallSettings;
import com.google.api.gax.grpc.GrpcStubCallableFactory;
import com.google.api.gax.rpc.ClientContext;
import com.google.api.gax.rpc.RequestParamsBuilder;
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
import com.google.longrunning.stub.GrpcOperationsStub;
import com.google.protobuf.Empty;
import io.grpc.MethodDescriptor;
import io.grpc.protobuf.ProtoUtils;
import java.io.IOException;
import java.util.concurrent.TimeUnit;
import javax.annotation.Generated;
import org.jspecify.annotations.NullMarked;

// AUTO-GENERATED DOCUMENTATION AND CLASS.
/**
 * gRPC stub implementation for the ChatService service API.
 *
 * <p>This class is for advanced usage and reflects the underlying API directly.
 */
@NullMarked
@Generated("by gapic-generator-java")
public class GrpcChatServiceStub extends ChatServiceStub {
  private static final MethodDescriptor<CreateMessageRequest, Message>
      createMessageMethodDescriptor =
          MethodDescriptor.<CreateMessageRequest, Message>newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName("google.chat.v1.ChatService/CreateMessage")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(CreateMessageRequest.getDefaultInstance()))
              .setResponseMarshaller(ProtoUtils.marshaller(Message.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<ListMessagesRequest, ListMessagesResponse>
      listMessagesMethodDescriptor =
          MethodDescriptor.<ListMessagesRequest, ListMessagesResponse>newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName("google.chat.v1.ChatService/ListMessages")
              .setRequestMarshaller(ProtoUtils.marshaller(ListMessagesRequest.getDefaultInstance()))
              .setResponseMarshaller(
                  ProtoUtils.marshaller(ListMessagesResponse.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<ListMembershipsRequest, ListMembershipsResponse>
      listMembershipsMethodDescriptor =
          MethodDescriptor.<ListMembershipsRequest, ListMembershipsResponse>newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName("google.chat.v1.ChatService/ListMemberships")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(ListMembershipsRequest.getDefaultInstance()))
              .setResponseMarshaller(
                  ProtoUtils.marshaller(ListMembershipsResponse.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<GetMembershipRequest, Membership>
      getMembershipMethodDescriptor =
          MethodDescriptor.<GetMembershipRequest, Membership>newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName("google.chat.v1.ChatService/GetMembership")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(GetMembershipRequest.getDefaultInstance()))
              .setResponseMarshaller(ProtoUtils.marshaller(Membership.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<GetMessageRequest, Message> getMessageMethodDescriptor =
      MethodDescriptor.<GetMessageRequest, Message>newBuilder()
          .setType(MethodDescriptor.MethodType.UNARY)
          .setFullMethodName("google.chat.v1.ChatService/GetMessage")
          .setRequestMarshaller(ProtoUtils.marshaller(GetMessageRequest.getDefaultInstance()))
          .setResponseMarshaller(ProtoUtils.marshaller(Message.getDefaultInstance()))
          .setSampledToLocalTracing(true)
          .build();

  private static final MethodDescriptor<UpdateMessageRequest, Message>
      updateMessageMethodDescriptor =
          MethodDescriptor.<UpdateMessageRequest, Message>newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName("google.chat.v1.ChatService/UpdateMessage")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(UpdateMessageRequest.getDefaultInstance()))
              .setResponseMarshaller(ProtoUtils.marshaller(Message.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<DeleteMessageRequest, Empty> deleteMessageMethodDescriptor =
      MethodDescriptor.<DeleteMessageRequest, Empty>newBuilder()
          .setType(MethodDescriptor.MethodType.UNARY)
          .setFullMethodName("google.chat.v1.ChatService/DeleteMessage")
          .setRequestMarshaller(ProtoUtils.marshaller(DeleteMessageRequest.getDefaultInstance()))
          .setResponseMarshaller(ProtoUtils.marshaller(Empty.getDefaultInstance()))
          .setSampledToLocalTracing(true)
          .build();

  private static final MethodDescriptor<SearchMessagesRequest, SearchMessagesResponse>
      searchMessagesMethodDescriptor =
          MethodDescriptor.<SearchMessagesRequest, SearchMessagesResponse>newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName("google.chat.v1.ChatService/SearchMessages")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(SearchMessagesRequest.getDefaultInstance()))
              .setResponseMarshaller(
                  ProtoUtils.marshaller(SearchMessagesResponse.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<CreateStreamMessageRequest, StreamMessage>
      createStreamMessageMethodDescriptor =
          MethodDescriptor.<CreateStreamMessageRequest, StreamMessage>newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName("google.chat.v1.ChatService/CreateStreamMessage")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(CreateStreamMessageRequest.getDefaultInstance()))
              .setResponseMarshaller(ProtoUtils.marshaller(StreamMessage.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<AppendStreamMessageContentRequest, StreamMessage>
      appendStreamMessageContentMethodDescriptor =
          MethodDescriptor.<AppendStreamMessageContentRequest, StreamMessage>newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName("google.chat.v1.ChatService/AppendStreamMessageContent")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(AppendStreamMessageContentRequest.getDefaultInstance()))
              .setResponseMarshaller(ProtoUtils.marshaller(StreamMessage.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<UpdateStreamMessageRequest, StreamMessage>
      updateStreamMessageMethodDescriptor =
          MethodDescriptor.<UpdateStreamMessageRequest, StreamMessage>newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName("google.chat.v1.ChatService/UpdateStreamMessage")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(UpdateStreamMessageRequest.getDefaultInstance()))
              .setResponseMarshaller(ProtoUtils.marshaller(StreamMessage.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<CommitStreamMessageRequest, CommitStreamMessageResponse>
      commitStreamMessageMethodDescriptor =
          MethodDescriptor.<CommitStreamMessageRequest, CommitStreamMessageResponse>newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName("google.chat.v1.ChatService/CommitStreamMessage")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(CommitStreamMessageRequest.getDefaultInstance()))
              .setResponseMarshaller(
                  ProtoUtils.marshaller(CommitStreamMessageResponse.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<DeleteStreamMessageRequest, Empty>
      deleteStreamMessageMethodDescriptor =
          MethodDescriptor.<DeleteStreamMessageRequest, Empty>newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName("google.chat.v1.ChatService/DeleteStreamMessage")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(DeleteStreamMessageRequest.getDefaultInstance()))
              .setResponseMarshaller(ProtoUtils.marshaller(Empty.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<GetAttachmentRequest, Attachment>
      getAttachmentMethodDescriptor =
          MethodDescriptor.<GetAttachmentRequest, Attachment>newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName("google.chat.v1.ChatService/GetAttachment")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(GetAttachmentRequest.getDefaultInstance()))
              .setResponseMarshaller(ProtoUtils.marshaller(Attachment.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<UploadAttachmentRequest, UploadAttachmentResponse>
      uploadAttachmentMethodDescriptor =
          MethodDescriptor.<UploadAttachmentRequest, UploadAttachmentResponse>newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName("google.chat.v1.ChatService/UploadAttachment")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(UploadAttachmentRequest.getDefaultInstance()))
              .setResponseMarshaller(
                  ProtoUtils.marshaller(UploadAttachmentResponse.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<ListSpacesRequest, ListSpacesResponse>
      listSpacesMethodDescriptor =
          MethodDescriptor.<ListSpacesRequest, ListSpacesResponse>newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName("google.chat.v1.ChatService/ListSpaces")
              .setRequestMarshaller(ProtoUtils.marshaller(ListSpacesRequest.getDefaultInstance()))
              .setResponseMarshaller(ProtoUtils.marshaller(ListSpacesResponse.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<SearchSpacesRequest, SearchSpacesResponse>
      searchSpacesMethodDescriptor =
          MethodDescriptor.<SearchSpacesRequest, SearchSpacesResponse>newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName("google.chat.v1.ChatService/SearchSpaces")
              .setRequestMarshaller(ProtoUtils.marshaller(SearchSpacesRequest.getDefaultInstance()))
              .setResponseMarshaller(
                  ProtoUtils.marshaller(SearchSpacesResponse.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<GetSpaceRequest, Space> getSpaceMethodDescriptor =
      MethodDescriptor.<GetSpaceRequest, Space>newBuilder()
          .setType(MethodDescriptor.MethodType.UNARY)
          .setFullMethodName("google.chat.v1.ChatService/GetSpace")
          .setRequestMarshaller(ProtoUtils.marshaller(GetSpaceRequest.getDefaultInstance()))
          .setResponseMarshaller(ProtoUtils.marshaller(Space.getDefaultInstance()))
          .setSampledToLocalTracing(true)
          .build();

  private static final MethodDescriptor<CreateSpaceRequest, Space> createSpaceMethodDescriptor =
      MethodDescriptor.<CreateSpaceRequest, Space>newBuilder()
          .setType(MethodDescriptor.MethodType.UNARY)
          .setFullMethodName("google.chat.v1.ChatService/CreateSpace")
          .setRequestMarshaller(ProtoUtils.marshaller(CreateSpaceRequest.getDefaultInstance()))
          .setResponseMarshaller(ProtoUtils.marshaller(Space.getDefaultInstance()))
          .setSampledToLocalTracing(true)
          .build();

  private static final MethodDescriptor<SetUpSpaceRequest, Space> setUpSpaceMethodDescriptor =
      MethodDescriptor.<SetUpSpaceRequest, Space>newBuilder()
          .setType(MethodDescriptor.MethodType.UNARY)
          .setFullMethodName("google.chat.v1.ChatService/SetUpSpace")
          .setRequestMarshaller(ProtoUtils.marshaller(SetUpSpaceRequest.getDefaultInstance()))
          .setResponseMarshaller(ProtoUtils.marshaller(Space.getDefaultInstance()))
          .setSampledToLocalTracing(true)
          .build();

  private static final MethodDescriptor<UpdateSpaceRequest, Space> updateSpaceMethodDescriptor =
      MethodDescriptor.<UpdateSpaceRequest, Space>newBuilder()
          .setType(MethodDescriptor.MethodType.UNARY)
          .setFullMethodName("google.chat.v1.ChatService/UpdateSpace")
          .setRequestMarshaller(ProtoUtils.marshaller(UpdateSpaceRequest.getDefaultInstance()))
          .setResponseMarshaller(ProtoUtils.marshaller(Space.getDefaultInstance()))
          .setSampledToLocalTracing(true)
          .build();

  private static final MethodDescriptor<DeleteSpaceRequest, Empty> deleteSpaceMethodDescriptor =
      MethodDescriptor.<DeleteSpaceRequest, Empty>newBuilder()
          .setType(MethodDescriptor.MethodType.UNARY)
          .setFullMethodName("google.chat.v1.ChatService/DeleteSpace")
          .setRequestMarshaller(ProtoUtils.marshaller(DeleteSpaceRequest.getDefaultInstance()))
          .setResponseMarshaller(ProtoUtils.marshaller(Empty.getDefaultInstance()))
          .setSampledToLocalTracing(true)
          .build();

  private static final MethodDescriptor<CompleteImportSpaceRequest, CompleteImportSpaceResponse>
      completeImportSpaceMethodDescriptor =
          MethodDescriptor.<CompleteImportSpaceRequest, CompleteImportSpaceResponse>newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName("google.chat.v1.ChatService/CompleteImportSpace")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(CompleteImportSpaceRequest.getDefaultInstance()))
              .setResponseMarshaller(
                  ProtoUtils.marshaller(CompleteImportSpaceResponse.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<FindDirectMessageRequest, Space>
      findDirectMessageMethodDescriptor =
          MethodDescriptor.<FindDirectMessageRequest, Space>newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName("google.chat.v1.ChatService/FindDirectMessage")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(FindDirectMessageRequest.getDefaultInstance()))
              .setResponseMarshaller(ProtoUtils.marshaller(Space.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<FindGroupChatsRequest, FindGroupChatsResponse>
      findGroupChatsMethodDescriptor =
          MethodDescriptor.<FindGroupChatsRequest, FindGroupChatsResponse>newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName("google.chat.v1.ChatService/FindGroupChats")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(FindGroupChatsRequest.getDefaultInstance()))
              .setResponseMarshaller(
                  ProtoUtils.marshaller(FindGroupChatsResponse.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<CreateMembershipRequest, Membership>
      createMembershipMethodDescriptor =
          MethodDescriptor.<CreateMembershipRequest, Membership>newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName("google.chat.v1.ChatService/CreateMembership")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(CreateMembershipRequest.getDefaultInstance()))
              .setResponseMarshaller(ProtoUtils.marshaller(Membership.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<UpdateMembershipRequest, Membership>
      updateMembershipMethodDescriptor =
          MethodDescriptor.<UpdateMembershipRequest, Membership>newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName("google.chat.v1.ChatService/UpdateMembership")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(UpdateMembershipRequest.getDefaultInstance()))
              .setResponseMarshaller(ProtoUtils.marshaller(Membership.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<DeleteMembershipRequest, Membership>
      deleteMembershipMethodDescriptor =
          MethodDescriptor.<DeleteMembershipRequest, Membership>newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName("google.chat.v1.ChatService/DeleteMembership")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(DeleteMembershipRequest.getDefaultInstance()))
              .setResponseMarshaller(ProtoUtils.marshaller(Membership.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<CreateReactionRequest, Reaction>
      createReactionMethodDescriptor =
          MethodDescriptor.<CreateReactionRequest, Reaction>newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName("google.chat.v1.ChatService/CreateReaction")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(CreateReactionRequest.getDefaultInstance()))
              .setResponseMarshaller(ProtoUtils.marshaller(Reaction.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<ListReactionsRequest, ListReactionsResponse>
      listReactionsMethodDescriptor =
          MethodDescriptor.<ListReactionsRequest, ListReactionsResponse>newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName("google.chat.v1.ChatService/ListReactions")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(ListReactionsRequest.getDefaultInstance()))
              .setResponseMarshaller(
                  ProtoUtils.marshaller(ListReactionsResponse.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<DeleteReactionRequest, Empty>
      deleteReactionMethodDescriptor =
          MethodDescriptor.<DeleteReactionRequest, Empty>newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName("google.chat.v1.ChatService/DeleteReaction")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(DeleteReactionRequest.getDefaultInstance()))
              .setResponseMarshaller(ProtoUtils.marshaller(Empty.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<ListMessagePinsRequest, ListMessagePinsResponse>
      listMessagePinsMethodDescriptor =
          MethodDescriptor.<ListMessagePinsRequest, ListMessagePinsResponse>newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName("google.chat.v1.ChatService/ListMessagePins")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(ListMessagePinsRequest.getDefaultInstance()))
              .setResponseMarshaller(
                  ProtoUtils.marshaller(ListMessagePinsResponse.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<CreateMessagePinRequest, MessagePin>
      createMessagePinMethodDescriptor =
          MethodDescriptor.<CreateMessagePinRequest, MessagePin>newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName("google.chat.v1.ChatService/CreateMessagePin")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(CreateMessagePinRequest.getDefaultInstance()))
              .setResponseMarshaller(ProtoUtils.marshaller(MessagePin.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<DeleteMessagePinRequest, Empty>
      deleteMessagePinMethodDescriptor =
          MethodDescriptor.<DeleteMessagePinRequest, Empty>newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName("google.chat.v1.ChatService/DeleteMessagePin")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(DeleteMessagePinRequest.getDefaultInstance()))
              .setResponseMarshaller(ProtoUtils.marshaller(Empty.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<CreateCustomEmojiRequest, CustomEmoji>
      createCustomEmojiMethodDescriptor =
          MethodDescriptor.<CreateCustomEmojiRequest, CustomEmoji>newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName("google.chat.v1.ChatService/CreateCustomEmoji")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(CreateCustomEmojiRequest.getDefaultInstance()))
              .setResponseMarshaller(ProtoUtils.marshaller(CustomEmoji.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<GetCustomEmojiRequest, CustomEmoji>
      getCustomEmojiMethodDescriptor =
          MethodDescriptor.<GetCustomEmojiRequest, CustomEmoji>newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName("google.chat.v1.ChatService/GetCustomEmoji")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(GetCustomEmojiRequest.getDefaultInstance()))
              .setResponseMarshaller(ProtoUtils.marshaller(CustomEmoji.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<ListCustomEmojisRequest, ListCustomEmojisResponse>
      listCustomEmojisMethodDescriptor =
          MethodDescriptor.<ListCustomEmojisRequest, ListCustomEmojisResponse>newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName("google.chat.v1.ChatService/ListCustomEmojis")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(ListCustomEmojisRequest.getDefaultInstance()))
              .setResponseMarshaller(
                  ProtoUtils.marshaller(ListCustomEmojisResponse.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<DeleteCustomEmojiRequest, Empty>
      deleteCustomEmojiMethodDescriptor =
          MethodDescriptor.<DeleteCustomEmojiRequest, Empty>newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName("google.chat.v1.ChatService/DeleteCustomEmoji")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(DeleteCustomEmojiRequest.getDefaultInstance()))
              .setResponseMarshaller(ProtoUtils.marshaller(Empty.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<GetSpaceReadStateRequest, SpaceReadState>
      getSpaceReadStateMethodDescriptor =
          MethodDescriptor.<GetSpaceReadStateRequest, SpaceReadState>newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName("google.chat.v1.ChatService/GetSpaceReadState")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(GetSpaceReadStateRequest.getDefaultInstance()))
              .setResponseMarshaller(ProtoUtils.marshaller(SpaceReadState.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<UpdateSpaceReadStateRequest, SpaceReadState>
      updateSpaceReadStateMethodDescriptor =
          MethodDescriptor.<UpdateSpaceReadStateRequest, SpaceReadState>newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName("google.chat.v1.ChatService/UpdateSpaceReadState")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(UpdateSpaceReadStateRequest.getDefaultInstance()))
              .setResponseMarshaller(ProtoUtils.marshaller(SpaceReadState.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<UpdateThreadReadStateRequest, ThreadReadState>
      updateThreadReadStateMethodDescriptor =
          MethodDescriptor.<UpdateThreadReadStateRequest, ThreadReadState>newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName("google.chat.v1.ChatService/UpdateThreadReadState")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(UpdateThreadReadStateRequest.getDefaultInstance()))
              .setResponseMarshaller(ProtoUtils.marshaller(ThreadReadState.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<GetThreadReadStateRequest, ThreadReadState>
      getThreadReadStateMethodDescriptor =
          MethodDescriptor.<GetThreadReadStateRequest, ThreadReadState>newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName("google.chat.v1.ChatService/GetThreadReadState")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(GetThreadReadStateRequest.getDefaultInstance()))
              .setResponseMarshaller(ProtoUtils.marshaller(ThreadReadState.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<GetThreadRequest, Thread> getThreadMethodDescriptor =
      MethodDescriptor.<GetThreadRequest, Thread>newBuilder()
          .setType(MethodDescriptor.MethodType.UNARY)
          .setFullMethodName("google.chat.v1.ChatService/GetThread")
          .setRequestMarshaller(ProtoUtils.marshaller(GetThreadRequest.getDefaultInstance()))
          .setResponseMarshaller(ProtoUtils.marshaller(Thread.getDefaultInstance()))
          .setSampledToLocalTracing(true)
          .build();

  private static final MethodDescriptor<UpdateThreadRequest, Thread> updateThreadMethodDescriptor =
      MethodDescriptor.<UpdateThreadRequest, Thread>newBuilder()
          .setType(MethodDescriptor.MethodType.UNARY)
          .setFullMethodName("google.chat.v1.ChatService/UpdateThread")
          .setRequestMarshaller(ProtoUtils.marshaller(UpdateThreadRequest.getDefaultInstance()))
          .setResponseMarshaller(ProtoUtils.marshaller(Thread.getDefaultInstance()))
          .setSampledToLocalTracing(true)
          .build();

  private static final MethodDescriptor<ListThreadsRequest, ListThreadsResponse>
      listThreadsMethodDescriptor =
          MethodDescriptor.<ListThreadsRequest, ListThreadsResponse>newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName("google.chat.v1.ChatService/ListThreads")
              .setRequestMarshaller(ProtoUtils.marshaller(ListThreadsRequest.getDefaultInstance()))
              .setResponseMarshaller(
                  ProtoUtils.marshaller(ListThreadsResponse.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<GetAvailabilityRequest, Availability>
      getAvailabilityMethodDescriptor =
          MethodDescriptor.<GetAvailabilityRequest, Availability>newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName("google.chat.v1.ChatService/GetAvailability")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(GetAvailabilityRequest.getDefaultInstance()))
              .setResponseMarshaller(ProtoUtils.marshaller(Availability.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<MarkAsActiveRequest, Availability>
      markAsActiveMethodDescriptor =
          MethodDescriptor.<MarkAsActiveRequest, Availability>newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName("google.chat.v1.ChatService/MarkAsActive")
              .setRequestMarshaller(ProtoUtils.marshaller(MarkAsActiveRequest.getDefaultInstance()))
              .setResponseMarshaller(ProtoUtils.marshaller(Availability.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<MarkAsAwayRequest, Availability>
      markAsAwayMethodDescriptor =
          MethodDescriptor.<MarkAsAwayRequest, Availability>newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName("google.chat.v1.ChatService/MarkAsAway")
              .setRequestMarshaller(ProtoUtils.marshaller(MarkAsAwayRequest.getDefaultInstance()))
              .setResponseMarshaller(ProtoUtils.marshaller(Availability.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<MarkAsDoNotDisturbRequest, Availability>
      markAsDoNotDisturbMethodDescriptor =
          MethodDescriptor.<MarkAsDoNotDisturbRequest, Availability>newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName("google.chat.v1.ChatService/MarkAsDoNotDisturb")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(MarkAsDoNotDisturbRequest.getDefaultInstance()))
              .setResponseMarshaller(ProtoUtils.marshaller(Availability.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<UpdateAvailabilityRequest, Availability>
      updateAvailabilityMethodDescriptor =
          MethodDescriptor.<UpdateAvailabilityRequest, Availability>newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName("google.chat.v1.ChatService/UpdateAvailability")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(UpdateAvailabilityRequest.getDefaultInstance()))
              .setResponseMarshaller(ProtoUtils.marshaller(Availability.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<GetSpaceEventRequest, SpaceEvent>
      getSpaceEventMethodDescriptor =
          MethodDescriptor.<GetSpaceEventRequest, SpaceEvent>newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName("google.chat.v1.ChatService/GetSpaceEvent")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(GetSpaceEventRequest.getDefaultInstance()))
              .setResponseMarshaller(ProtoUtils.marshaller(SpaceEvent.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<ListSpaceEventsRequest, ListSpaceEventsResponse>
      listSpaceEventsMethodDescriptor =
          MethodDescriptor.<ListSpaceEventsRequest, ListSpaceEventsResponse>newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName("google.chat.v1.ChatService/ListSpaceEvents")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(ListSpaceEventsRequest.getDefaultInstance()))
              .setResponseMarshaller(
                  ProtoUtils.marshaller(ListSpaceEventsResponse.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<
          GetSpaceNotificationSettingRequest, SpaceNotificationSetting>
      getSpaceNotificationSettingMethodDescriptor =
          MethodDescriptor
              .<GetSpaceNotificationSettingRequest, SpaceNotificationSetting>newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName("google.chat.v1.ChatService/GetSpaceNotificationSetting")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(GetSpaceNotificationSettingRequest.getDefaultInstance()))
              .setResponseMarshaller(
                  ProtoUtils.marshaller(SpaceNotificationSetting.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<
          UpdateSpaceNotificationSettingRequest, SpaceNotificationSetting>
      updateSpaceNotificationSettingMethodDescriptor =
          MethodDescriptor
              .<UpdateSpaceNotificationSettingRequest, SpaceNotificationSetting>newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName("google.chat.v1.ChatService/UpdateSpaceNotificationSetting")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(UpdateSpaceNotificationSettingRequest.getDefaultInstance()))
              .setResponseMarshaller(
                  ProtoUtils.marshaller(SpaceNotificationSetting.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<CreateSectionRequest, Section>
      createSectionMethodDescriptor =
          MethodDescriptor.<CreateSectionRequest, Section>newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName("google.chat.v1.ChatService/CreateSection")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(CreateSectionRequest.getDefaultInstance()))
              .setResponseMarshaller(ProtoUtils.marshaller(Section.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<DeleteSectionRequest, Empty> deleteSectionMethodDescriptor =
      MethodDescriptor.<DeleteSectionRequest, Empty>newBuilder()
          .setType(MethodDescriptor.MethodType.UNARY)
          .setFullMethodName("google.chat.v1.ChatService/DeleteSection")
          .setRequestMarshaller(ProtoUtils.marshaller(DeleteSectionRequest.getDefaultInstance()))
          .setResponseMarshaller(ProtoUtils.marshaller(Empty.getDefaultInstance()))
          .setSampledToLocalTracing(true)
          .build();

  private static final MethodDescriptor<UpdateSectionRequest, Section>
      updateSectionMethodDescriptor =
          MethodDescriptor.<UpdateSectionRequest, Section>newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName("google.chat.v1.ChatService/UpdateSection")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(UpdateSectionRequest.getDefaultInstance()))
              .setResponseMarshaller(ProtoUtils.marshaller(Section.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<ListSectionsRequest, ListSectionsResponse>
      listSectionsMethodDescriptor =
          MethodDescriptor.<ListSectionsRequest, ListSectionsResponse>newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName("google.chat.v1.ChatService/ListSections")
              .setRequestMarshaller(ProtoUtils.marshaller(ListSectionsRequest.getDefaultInstance()))
              .setResponseMarshaller(
                  ProtoUtils.marshaller(ListSectionsResponse.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<PositionSectionRequest, PositionSectionResponse>
      positionSectionMethodDescriptor =
          MethodDescriptor.<PositionSectionRequest, PositionSectionResponse>newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName("google.chat.v1.ChatService/PositionSection")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(PositionSectionRequest.getDefaultInstance()))
              .setResponseMarshaller(
                  ProtoUtils.marshaller(PositionSectionResponse.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<ListSectionItemsRequest, ListSectionItemsResponse>
      listSectionItemsMethodDescriptor =
          MethodDescriptor.<ListSectionItemsRequest, ListSectionItemsResponse>newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName("google.chat.v1.ChatService/ListSectionItems")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(ListSectionItemsRequest.getDefaultInstance()))
              .setResponseMarshaller(
                  ProtoUtils.marshaller(ListSectionItemsResponse.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<MoveSectionItemRequest, MoveSectionItemResponse>
      moveSectionItemMethodDescriptor =
          MethodDescriptor.<MoveSectionItemRequest, MoveSectionItemResponse>newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName("google.chat.v1.ChatService/MoveSectionItem")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(MoveSectionItemRequest.getDefaultInstance()))
              .setResponseMarshaller(
                  ProtoUtils.marshaller(MoveSectionItemResponse.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<ReplaceMessageCardsRequest, ReplaceMessageCardsResponse>
      replaceMessageCardsMethodDescriptor =
          MethodDescriptor.<ReplaceMessageCardsRequest, ReplaceMessageCardsResponse>newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName("google.chat.v1.ChatService/ReplaceMessageCards")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(ReplaceMessageCardsRequest.getDefaultInstance()))
              .setResponseMarshaller(
                  ProtoUtils.marshaller(ReplaceMessageCardsResponse.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private final UnaryCallable<CreateMessageRequest, Message> createMessageCallable;
  private final UnaryCallable<ListMessagesRequest, ListMessagesResponse> listMessagesCallable;
  private final UnaryCallable<ListMessagesRequest, ListMessagesPagedResponse>
      listMessagesPagedCallable;
  private final UnaryCallable<ListMembershipsRequest, ListMembershipsResponse>
      listMembershipsCallable;
  private final UnaryCallable<ListMembershipsRequest, ListMembershipsPagedResponse>
      listMembershipsPagedCallable;
  private final UnaryCallable<GetMembershipRequest, Membership> getMembershipCallable;
  private final UnaryCallable<GetMessageRequest, Message> getMessageCallable;
  private final UnaryCallable<UpdateMessageRequest, Message> updateMessageCallable;
  private final UnaryCallable<DeleteMessageRequest, Empty> deleteMessageCallable;
  private final UnaryCallable<SearchMessagesRequest, SearchMessagesResponse> searchMessagesCallable;
  private final UnaryCallable<SearchMessagesRequest, SearchMessagesPagedResponse>
      searchMessagesPagedCallable;
  private final UnaryCallable<CreateStreamMessageRequest, StreamMessage>
      createStreamMessageCallable;
  private final UnaryCallable<AppendStreamMessageContentRequest, StreamMessage>
      appendStreamMessageContentCallable;
  private final UnaryCallable<UpdateStreamMessageRequest, StreamMessage>
      updateStreamMessageCallable;
  private final UnaryCallable<CommitStreamMessageRequest, CommitStreamMessageResponse>
      commitStreamMessageCallable;
  private final UnaryCallable<DeleteStreamMessageRequest, Empty> deleteStreamMessageCallable;
  private final UnaryCallable<GetAttachmentRequest, Attachment> getAttachmentCallable;
  private final UnaryCallable<UploadAttachmentRequest, UploadAttachmentResponse>
      uploadAttachmentCallable;
  private final UnaryCallable<ListSpacesRequest, ListSpacesResponse> listSpacesCallable;
  private final UnaryCallable<ListSpacesRequest, ListSpacesPagedResponse> listSpacesPagedCallable;
  private final UnaryCallable<SearchSpacesRequest, SearchSpacesResponse> searchSpacesCallable;
  private final UnaryCallable<SearchSpacesRequest, SearchSpacesPagedResponse>
      searchSpacesPagedCallable;
  private final UnaryCallable<GetSpaceRequest, Space> getSpaceCallable;
  private final UnaryCallable<CreateSpaceRequest, Space> createSpaceCallable;
  private final UnaryCallable<SetUpSpaceRequest, Space> setUpSpaceCallable;
  private final UnaryCallable<UpdateSpaceRequest, Space> updateSpaceCallable;
  private final UnaryCallable<DeleteSpaceRequest, Empty> deleteSpaceCallable;
  private final UnaryCallable<CompleteImportSpaceRequest, CompleteImportSpaceResponse>
      completeImportSpaceCallable;
  private final UnaryCallable<FindDirectMessageRequest, Space> findDirectMessageCallable;
  private final UnaryCallable<FindGroupChatsRequest, FindGroupChatsResponse> findGroupChatsCallable;
  private final UnaryCallable<FindGroupChatsRequest, FindGroupChatsPagedResponse>
      findGroupChatsPagedCallable;
  private final UnaryCallable<CreateMembershipRequest, Membership> createMembershipCallable;
  private final UnaryCallable<UpdateMembershipRequest, Membership> updateMembershipCallable;
  private final UnaryCallable<DeleteMembershipRequest, Membership> deleteMembershipCallable;
  private final UnaryCallable<CreateReactionRequest, Reaction> createReactionCallable;
  private final UnaryCallable<ListReactionsRequest, ListReactionsResponse> listReactionsCallable;
  private final UnaryCallable<ListReactionsRequest, ListReactionsPagedResponse>
      listReactionsPagedCallable;
  private final UnaryCallable<DeleteReactionRequest, Empty> deleteReactionCallable;
  private final UnaryCallable<ListMessagePinsRequest, ListMessagePinsResponse>
      listMessagePinsCallable;
  private final UnaryCallable<ListMessagePinsRequest, ListMessagePinsPagedResponse>
      listMessagePinsPagedCallable;
  private final UnaryCallable<CreateMessagePinRequest, MessagePin> createMessagePinCallable;
  private final UnaryCallable<DeleteMessagePinRequest, Empty> deleteMessagePinCallable;
  private final UnaryCallable<CreateCustomEmojiRequest, CustomEmoji> createCustomEmojiCallable;
  private final UnaryCallable<GetCustomEmojiRequest, CustomEmoji> getCustomEmojiCallable;
  private final UnaryCallable<ListCustomEmojisRequest, ListCustomEmojisResponse>
      listCustomEmojisCallable;
  private final UnaryCallable<ListCustomEmojisRequest, ListCustomEmojisPagedResponse>
      listCustomEmojisPagedCallable;
  private final UnaryCallable<DeleteCustomEmojiRequest, Empty> deleteCustomEmojiCallable;
  private final UnaryCallable<GetSpaceReadStateRequest, SpaceReadState> getSpaceReadStateCallable;
  private final UnaryCallable<UpdateSpaceReadStateRequest, SpaceReadState>
      updateSpaceReadStateCallable;
  private final UnaryCallable<UpdateThreadReadStateRequest, ThreadReadState>
      updateThreadReadStateCallable;
  private final UnaryCallable<GetThreadReadStateRequest, ThreadReadState>
      getThreadReadStateCallable;
  private final UnaryCallable<GetThreadRequest, Thread> getThreadCallable;
  private final UnaryCallable<UpdateThreadRequest, Thread> updateThreadCallable;
  private final UnaryCallable<ListThreadsRequest, ListThreadsResponse> listThreadsCallable;
  private final UnaryCallable<ListThreadsRequest, ListThreadsPagedResponse>
      listThreadsPagedCallable;
  private final UnaryCallable<GetAvailabilityRequest, Availability> getAvailabilityCallable;
  private final UnaryCallable<MarkAsActiveRequest, Availability> markAsActiveCallable;
  private final UnaryCallable<MarkAsAwayRequest, Availability> markAsAwayCallable;
  private final UnaryCallable<MarkAsDoNotDisturbRequest, Availability> markAsDoNotDisturbCallable;
  private final UnaryCallable<UpdateAvailabilityRequest, Availability> updateAvailabilityCallable;
  private final UnaryCallable<GetSpaceEventRequest, SpaceEvent> getSpaceEventCallable;
  private final UnaryCallable<ListSpaceEventsRequest, ListSpaceEventsResponse>
      listSpaceEventsCallable;
  private final UnaryCallable<ListSpaceEventsRequest, ListSpaceEventsPagedResponse>
      listSpaceEventsPagedCallable;
  private final UnaryCallable<GetSpaceNotificationSettingRequest, SpaceNotificationSetting>
      getSpaceNotificationSettingCallable;
  private final UnaryCallable<UpdateSpaceNotificationSettingRequest, SpaceNotificationSetting>
      updateSpaceNotificationSettingCallable;
  private final UnaryCallable<CreateSectionRequest, Section> createSectionCallable;
  private final UnaryCallable<DeleteSectionRequest, Empty> deleteSectionCallable;
  private final UnaryCallable<UpdateSectionRequest, Section> updateSectionCallable;
  private final UnaryCallable<ListSectionsRequest, ListSectionsResponse> listSectionsCallable;
  private final UnaryCallable<ListSectionsRequest, ListSectionsPagedResponse>
      listSectionsPagedCallable;
  private final UnaryCallable<PositionSectionRequest, PositionSectionResponse>
      positionSectionCallable;
  private final UnaryCallable<ListSectionItemsRequest, ListSectionItemsResponse>
      listSectionItemsCallable;
  private final UnaryCallable<ListSectionItemsRequest, ListSectionItemsPagedResponse>
      listSectionItemsPagedCallable;
  private final UnaryCallable<MoveSectionItemRequest, MoveSectionItemResponse>
      moveSectionItemCallable;
  private final UnaryCallable<ReplaceMessageCardsRequest, ReplaceMessageCardsResponse>
      replaceMessageCardsCallable;

  private final BackgroundResource backgroundResources;
  private final GrpcOperationsStub operationsStub;
  private final GrpcStubCallableFactory callableFactory;

  public static final GrpcChatServiceStub create(ChatServiceStubSettings settings)
      throws IOException {
    return new GrpcChatServiceStub(settings, ClientContext.create(settings));
  }

  public static final GrpcChatServiceStub create(ClientContext clientContext) throws IOException {
    return new GrpcChatServiceStub(ChatServiceStubSettings.newBuilder().build(), clientContext);
  }

  public static final GrpcChatServiceStub create(
      ClientContext clientContext, GrpcStubCallableFactory callableFactory) throws IOException {
    return new GrpcChatServiceStub(
        ChatServiceStubSettings.newBuilder().build(), clientContext, callableFactory);
  }

  /**
   * Constructs an instance of GrpcChatServiceStub, using the given settings. This is protected so
   * that it is easy to make a subclass, but otherwise, the static factory methods should be
   * preferred.
   */
  protected GrpcChatServiceStub(ChatServiceStubSettings settings, ClientContext clientContext)
      throws IOException {
    this(settings, clientContext, new GrpcChatServiceCallableFactory());
  }

  /**
   * Constructs an instance of GrpcChatServiceStub, using the given settings. This is protected so
   * that it is easy to make a subclass, but otherwise, the static factory methods should be
   * preferred.
   */
  protected GrpcChatServiceStub(
      ChatServiceStubSettings settings,
      ClientContext clientContext,
      GrpcStubCallableFactory callableFactory)
      throws IOException {
    this.callableFactory = callableFactory;
    this.operationsStub = GrpcOperationsStub.create(clientContext, callableFactory);

    GrpcCallSettings<CreateMessageRequest, Message> createMessageTransportSettings =
        GrpcCallSettings.<CreateMessageRequest, Message>newBuilder()
            .setMethodDescriptor(createMessageMethodDescriptor)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  builder.add("parent", String.valueOf(request.getParent()));
                  return builder.build();
                })
            .setResourceNameExtractor(request -> request.getParent())
            .build();
    GrpcCallSettings<ListMessagesRequest, ListMessagesResponse> listMessagesTransportSettings =
        GrpcCallSettings.<ListMessagesRequest, ListMessagesResponse>newBuilder()
            .setMethodDescriptor(listMessagesMethodDescriptor)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  builder.add("parent", String.valueOf(request.getParent()));
                  return builder.build();
                })
            .setResourceNameExtractor(request -> request.getParent())
            .build();
    GrpcCallSettings<ListMembershipsRequest, ListMembershipsResponse>
        listMembershipsTransportSettings =
            GrpcCallSettings.<ListMembershipsRequest, ListMembershipsResponse>newBuilder()
                .setMethodDescriptor(listMembershipsMethodDescriptor)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("parent", String.valueOf(request.getParent()));
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getParent())
                .build();
    GrpcCallSettings<GetMembershipRequest, Membership> getMembershipTransportSettings =
        GrpcCallSettings.<GetMembershipRequest, Membership>newBuilder()
            .setMethodDescriptor(getMembershipMethodDescriptor)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  builder.add("name", String.valueOf(request.getName()));
                  return builder.build();
                })
            .setResourceNameExtractor(request -> request.getName())
            .build();
    GrpcCallSettings<GetMessageRequest, Message> getMessageTransportSettings =
        GrpcCallSettings.<GetMessageRequest, Message>newBuilder()
            .setMethodDescriptor(getMessageMethodDescriptor)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  builder.add("name", String.valueOf(request.getName()));
                  return builder.build();
                })
            .setResourceNameExtractor(request -> request.getName())
            .build();
    GrpcCallSettings<UpdateMessageRequest, Message> updateMessageTransportSettings =
        GrpcCallSettings.<UpdateMessageRequest, Message>newBuilder()
            .setMethodDescriptor(updateMessageMethodDescriptor)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  builder.add("message.name", String.valueOf(request.getMessage().getName()));
                  return builder.build();
                })
            .build();
    GrpcCallSettings<DeleteMessageRequest, Empty> deleteMessageTransportSettings =
        GrpcCallSettings.<DeleteMessageRequest, Empty>newBuilder()
            .setMethodDescriptor(deleteMessageMethodDescriptor)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  builder.add("name", String.valueOf(request.getName()));
                  return builder.build();
                })
            .setResourceNameExtractor(request -> request.getName())
            .build();
    GrpcCallSettings<SearchMessagesRequest, SearchMessagesResponse>
        searchMessagesTransportSettings =
            GrpcCallSettings.<SearchMessagesRequest, SearchMessagesResponse>newBuilder()
                .setMethodDescriptor(searchMessagesMethodDescriptor)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("parent", String.valueOf(request.getParent()));
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getParent())
                .build();
    GrpcCallSettings<CreateStreamMessageRequest, StreamMessage>
        createStreamMessageTransportSettings =
            GrpcCallSettings.<CreateStreamMessageRequest, StreamMessage>newBuilder()
                .setMethodDescriptor(createStreamMessageMethodDescriptor)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("parent", String.valueOf(request.getParent()));
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getParent())
                .build();
    GrpcCallSettings<AppendStreamMessageContentRequest, StreamMessage>
        appendStreamMessageContentTransportSettings =
            GrpcCallSettings.<AppendStreamMessageContentRequest, StreamMessage>newBuilder()
                .setMethodDescriptor(appendStreamMessageContentMethodDescriptor)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("name", String.valueOf(request.getName()));
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getName())
                .build();
    GrpcCallSettings<UpdateStreamMessageRequest, StreamMessage>
        updateStreamMessageTransportSettings =
            GrpcCallSettings.<UpdateStreamMessageRequest, StreamMessage>newBuilder()
                .setMethodDescriptor(updateStreamMessageMethodDescriptor)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add(
                          "stream_message.name",
                          String.valueOf(request.getStreamMessage().getName()));
                      return builder.build();
                    })
                .build();
    GrpcCallSettings<CommitStreamMessageRequest, CommitStreamMessageResponse>
        commitStreamMessageTransportSettings =
            GrpcCallSettings.<CommitStreamMessageRequest, CommitStreamMessageResponse>newBuilder()
                .setMethodDescriptor(commitStreamMessageMethodDescriptor)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("name", String.valueOf(request.getName()));
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getName())
                .build();
    GrpcCallSettings<DeleteStreamMessageRequest, Empty> deleteStreamMessageTransportSettings =
        GrpcCallSettings.<DeleteStreamMessageRequest, Empty>newBuilder()
            .setMethodDescriptor(deleteStreamMessageMethodDescriptor)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  builder.add("name", String.valueOf(request.getName()));
                  return builder.build();
                })
            .setResourceNameExtractor(request -> request.getName())
            .build();
    GrpcCallSettings<GetAttachmentRequest, Attachment> getAttachmentTransportSettings =
        GrpcCallSettings.<GetAttachmentRequest, Attachment>newBuilder()
            .setMethodDescriptor(getAttachmentMethodDescriptor)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  builder.add("name", String.valueOf(request.getName()));
                  return builder.build();
                })
            .setResourceNameExtractor(request -> request.getName())
            .build();
    GrpcCallSettings<UploadAttachmentRequest, UploadAttachmentResponse>
        uploadAttachmentTransportSettings =
            GrpcCallSettings.<UploadAttachmentRequest, UploadAttachmentResponse>newBuilder()
                .setMethodDescriptor(uploadAttachmentMethodDescriptor)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("parent", String.valueOf(request.getParent()));
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getParent())
                .build();
    GrpcCallSettings<ListSpacesRequest, ListSpacesResponse> listSpacesTransportSettings =
        GrpcCallSettings.<ListSpacesRequest, ListSpacesResponse>newBuilder()
            .setMethodDescriptor(listSpacesMethodDescriptor)
            .build();
    GrpcCallSettings<SearchSpacesRequest, SearchSpacesResponse> searchSpacesTransportSettings =
        GrpcCallSettings.<SearchSpacesRequest, SearchSpacesResponse>newBuilder()
            .setMethodDescriptor(searchSpacesMethodDescriptor)
            .build();
    GrpcCallSettings<GetSpaceRequest, Space> getSpaceTransportSettings =
        GrpcCallSettings.<GetSpaceRequest, Space>newBuilder()
            .setMethodDescriptor(getSpaceMethodDescriptor)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  builder.add("name", String.valueOf(request.getName()));
                  return builder.build();
                })
            .setResourceNameExtractor(request -> request.getName())
            .build();
    GrpcCallSettings<CreateSpaceRequest, Space> createSpaceTransportSettings =
        GrpcCallSettings.<CreateSpaceRequest, Space>newBuilder()
            .setMethodDescriptor(createSpaceMethodDescriptor)
            .build();
    GrpcCallSettings<SetUpSpaceRequest, Space> setUpSpaceTransportSettings =
        GrpcCallSettings.<SetUpSpaceRequest, Space>newBuilder()
            .setMethodDescriptor(setUpSpaceMethodDescriptor)
            .build();
    GrpcCallSettings<UpdateSpaceRequest, Space> updateSpaceTransportSettings =
        GrpcCallSettings.<UpdateSpaceRequest, Space>newBuilder()
            .setMethodDescriptor(updateSpaceMethodDescriptor)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  builder.add("space.name", String.valueOf(request.getSpace().getName()));
                  return builder.build();
                })
            .build();
    GrpcCallSettings<DeleteSpaceRequest, Empty> deleteSpaceTransportSettings =
        GrpcCallSettings.<DeleteSpaceRequest, Empty>newBuilder()
            .setMethodDescriptor(deleteSpaceMethodDescriptor)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  builder.add("name", String.valueOf(request.getName()));
                  return builder.build();
                })
            .setResourceNameExtractor(request -> request.getName())
            .build();
    GrpcCallSettings<CompleteImportSpaceRequest, CompleteImportSpaceResponse>
        completeImportSpaceTransportSettings =
            GrpcCallSettings.<CompleteImportSpaceRequest, CompleteImportSpaceResponse>newBuilder()
                .setMethodDescriptor(completeImportSpaceMethodDescriptor)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("name", String.valueOf(request.getName()));
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getName())
                .build();
    GrpcCallSettings<FindDirectMessageRequest, Space> findDirectMessageTransportSettings =
        GrpcCallSettings.<FindDirectMessageRequest, Space>newBuilder()
            .setMethodDescriptor(findDirectMessageMethodDescriptor)
            .build();
    GrpcCallSettings<FindGroupChatsRequest, FindGroupChatsResponse>
        findGroupChatsTransportSettings =
            GrpcCallSettings.<FindGroupChatsRequest, FindGroupChatsResponse>newBuilder()
                .setMethodDescriptor(findGroupChatsMethodDescriptor)
                .build();
    GrpcCallSettings<CreateMembershipRequest, Membership> createMembershipTransportSettings =
        GrpcCallSettings.<CreateMembershipRequest, Membership>newBuilder()
            .setMethodDescriptor(createMembershipMethodDescriptor)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  builder.add("parent", String.valueOf(request.getParent()));
                  return builder.build();
                })
            .setResourceNameExtractor(request -> request.getParent())
            .build();
    GrpcCallSettings<UpdateMembershipRequest, Membership> updateMembershipTransportSettings =
        GrpcCallSettings.<UpdateMembershipRequest, Membership>newBuilder()
            .setMethodDescriptor(updateMembershipMethodDescriptor)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  builder.add("membership.name", String.valueOf(request.getMembership().getName()));
                  return builder.build();
                })
            .build();
    GrpcCallSettings<DeleteMembershipRequest, Membership> deleteMembershipTransportSettings =
        GrpcCallSettings.<DeleteMembershipRequest, Membership>newBuilder()
            .setMethodDescriptor(deleteMembershipMethodDescriptor)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  builder.add("name", String.valueOf(request.getName()));
                  return builder.build();
                })
            .setResourceNameExtractor(request -> request.getName())
            .build();
    GrpcCallSettings<CreateReactionRequest, Reaction> createReactionTransportSettings =
        GrpcCallSettings.<CreateReactionRequest, Reaction>newBuilder()
            .setMethodDescriptor(createReactionMethodDescriptor)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  builder.add("parent", String.valueOf(request.getParent()));
                  return builder.build();
                })
            .setResourceNameExtractor(request -> request.getParent())
            .build();
    GrpcCallSettings<ListReactionsRequest, ListReactionsResponse> listReactionsTransportSettings =
        GrpcCallSettings.<ListReactionsRequest, ListReactionsResponse>newBuilder()
            .setMethodDescriptor(listReactionsMethodDescriptor)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  builder.add("parent", String.valueOf(request.getParent()));
                  return builder.build();
                })
            .setResourceNameExtractor(request -> request.getParent())
            .build();
    GrpcCallSettings<DeleteReactionRequest, Empty> deleteReactionTransportSettings =
        GrpcCallSettings.<DeleteReactionRequest, Empty>newBuilder()
            .setMethodDescriptor(deleteReactionMethodDescriptor)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  builder.add("name", String.valueOf(request.getName()));
                  return builder.build();
                })
            .setResourceNameExtractor(request -> request.getName())
            .build();
    GrpcCallSettings<ListMessagePinsRequest, ListMessagePinsResponse>
        listMessagePinsTransportSettings =
            GrpcCallSettings.<ListMessagePinsRequest, ListMessagePinsResponse>newBuilder()
                .setMethodDescriptor(listMessagePinsMethodDescriptor)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("parent", String.valueOf(request.getParent()));
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getParent())
                .build();
    GrpcCallSettings<CreateMessagePinRequest, MessagePin> createMessagePinTransportSettings =
        GrpcCallSettings.<CreateMessagePinRequest, MessagePin>newBuilder()
            .setMethodDescriptor(createMessagePinMethodDescriptor)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  builder.add("parent", String.valueOf(request.getParent()));
                  return builder.build();
                })
            .setResourceNameExtractor(request -> request.getParent())
            .build();
    GrpcCallSettings<DeleteMessagePinRequest, Empty> deleteMessagePinTransportSettings =
        GrpcCallSettings.<DeleteMessagePinRequest, Empty>newBuilder()
            .setMethodDescriptor(deleteMessagePinMethodDescriptor)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  builder.add("name", String.valueOf(request.getName()));
                  return builder.build();
                })
            .setResourceNameExtractor(request -> request.getName())
            .build();
    GrpcCallSettings<CreateCustomEmojiRequest, CustomEmoji> createCustomEmojiTransportSettings =
        GrpcCallSettings.<CreateCustomEmojiRequest, CustomEmoji>newBuilder()
            .setMethodDescriptor(createCustomEmojiMethodDescriptor)
            .build();
    GrpcCallSettings<GetCustomEmojiRequest, CustomEmoji> getCustomEmojiTransportSettings =
        GrpcCallSettings.<GetCustomEmojiRequest, CustomEmoji>newBuilder()
            .setMethodDescriptor(getCustomEmojiMethodDescriptor)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  builder.add("name", String.valueOf(request.getName()));
                  return builder.build();
                })
            .setResourceNameExtractor(request -> request.getName())
            .build();
    GrpcCallSettings<ListCustomEmojisRequest, ListCustomEmojisResponse>
        listCustomEmojisTransportSettings =
            GrpcCallSettings.<ListCustomEmojisRequest, ListCustomEmojisResponse>newBuilder()
                .setMethodDescriptor(listCustomEmojisMethodDescriptor)
                .build();
    GrpcCallSettings<DeleteCustomEmojiRequest, Empty> deleteCustomEmojiTransportSettings =
        GrpcCallSettings.<DeleteCustomEmojiRequest, Empty>newBuilder()
            .setMethodDescriptor(deleteCustomEmojiMethodDescriptor)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  builder.add("name", String.valueOf(request.getName()));
                  return builder.build();
                })
            .setResourceNameExtractor(request -> request.getName())
            .build();
    GrpcCallSettings<GetSpaceReadStateRequest, SpaceReadState> getSpaceReadStateTransportSettings =
        GrpcCallSettings.<GetSpaceReadStateRequest, SpaceReadState>newBuilder()
            .setMethodDescriptor(getSpaceReadStateMethodDescriptor)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  builder.add("name", String.valueOf(request.getName()));
                  return builder.build();
                })
            .setResourceNameExtractor(request -> request.getName())
            .build();
    GrpcCallSettings<UpdateSpaceReadStateRequest, SpaceReadState>
        updateSpaceReadStateTransportSettings =
            GrpcCallSettings.<UpdateSpaceReadStateRequest, SpaceReadState>newBuilder()
                .setMethodDescriptor(updateSpaceReadStateMethodDescriptor)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add(
                          "space_read_state.name",
                          String.valueOf(request.getSpaceReadState().getName()));
                      return builder.build();
                    })
                .build();
    GrpcCallSettings<UpdateThreadReadStateRequest, ThreadReadState>
        updateThreadReadStateTransportSettings =
            GrpcCallSettings.<UpdateThreadReadStateRequest, ThreadReadState>newBuilder()
                .setMethodDescriptor(updateThreadReadStateMethodDescriptor)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add(
                          "thread_read_state.name",
                          String.valueOf(request.getThreadReadState().getName()));
                      return builder.build();
                    })
                .build();
    GrpcCallSettings<GetThreadReadStateRequest, ThreadReadState>
        getThreadReadStateTransportSettings =
            GrpcCallSettings.<GetThreadReadStateRequest, ThreadReadState>newBuilder()
                .setMethodDescriptor(getThreadReadStateMethodDescriptor)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("name", String.valueOf(request.getName()));
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getName())
                .build();
    GrpcCallSettings<GetThreadRequest, Thread> getThreadTransportSettings =
        GrpcCallSettings.<GetThreadRequest, Thread>newBuilder()
            .setMethodDescriptor(getThreadMethodDescriptor)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  builder.add("name", String.valueOf(request.getName()));
                  return builder.build();
                })
            .setResourceNameExtractor(request -> request.getName())
            .build();
    GrpcCallSettings<UpdateThreadRequest, Thread> updateThreadTransportSettings =
        GrpcCallSettings.<UpdateThreadRequest, Thread>newBuilder()
            .setMethodDescriptor(updateThreadMethodDescriptor)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  builder.add("thread.name", String.valueOf(request.getThread().getName()));
                  return builder.build();
                })
            .build();
    GrpcCallSettings<ListThreadsRequest, ListThreadsResponse> listThreadsTransportSettings =
        GrpcCallSettings.<ListThreadsRequest, ListThreadsResponse>newBuilder()
            .setMethodDescriptor(listThreadsMethodDescriptor)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  builder.add("parent", String.valueOf(request.getParent()));
                  return builder.build();
                })
            .setResourceNameExtractor(request -> request.getParent())
            .build();
    GrpcCallSettings<GetAvailabilityRequest, Availability> getAvailabilityTransportSettings =
        GrpcCallSettings.<GetAvailabilityRequest, Availability>newBuilder()
            .setMethodDescriptor(getAvailabilityMethodDescriptor)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  builder.add("name", String.valueOf(request.getName()));
                  return builder.build();
                })
            .setResourceNameExtractor(request -> request.getName())
            .build();
    GrpcCallSettings<MarkAsActiveRequest, Availability> markAsActiveTransportSettings =
        GrpcCallSettings.<MarkAsActiveRequest, Availability>newBuilder()
            .setMethodDescriptor(markAsActiveMethodDescriptor)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  builder.add("name", String.valueOf(request.getName()));
                  return builder.build();
                })
            .setResourceNameExtractor(request -> request.getName())
            .build();
    GrpcCallSettings<MarkAsAwayRequest, Availability> markAsAwayTransportSettings =
        GrpcCallSettings.<MarkAsAwayRequest, Availability>newBuilder()
            .setMethodDescriptor(markAsAwayMethodDescriptor)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  builder.add("name", String.valueOf(request.getName()));
                  return builder.build();
                })
            .setResourceNameExtractor(request -> request.getName())
            .build();
    GrpcCallSettings<MarkAsDoNotDisturbRequest, Availability> markAsDoNotDisturbTransportSettings =
        GrpcCallSettings.<MarkAsDoNotDisturbRequest, Availability>newBuilder()
            .setMethodDescriptor(markAsDoNotDisturbMethodDescriptor)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  builder.add("name", String.valueOf(request.getName()));
                  return builder.build();
                })
            .setResourceNameExtractor(request -> request.getName())
            .build();
    GrpcCallSettings<UpdateAvailabilityRequest, Availability> updateAvailabilityTransportSettings =
        GrpcCallSettings.<UpdateAvailabilityRequest, Availability>newBuilder()
            .setMethodDescriptor(updateAvailabilityMethodDescriptor)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  builder.add(
                      "availability.name", String.valueOf(request.getAvailability().getName()));
                  return builder.build();
                })
            .build();
    GrpcCallSettings<GetSpaceEventRequest, SpaceEvent> getSpaceEventTransportSettings =
        GrpcCallSettings.<GetSpaceEventRequest, SpaceEvent>newBuilder()
            .setMethodDescriptor(getSpaceEventMethodDescriptor)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  builder.add("name", String.valueOf(request.getName()));
                  return builder.build();
                })
            .setResourceNameExtractor(request -> request.getName())
            .build();
    GrpcCallSettings<ListSpaceEventsRequest, ListSpaceEventsResponse>
        listSpaceEventsTransportSettings =
            GrpcCallSettings.<ListSpaceEventsRequest, ListSpaceEventsResponse>newBuilder()
                .setMethodDescriptor(listSpaceEventsMethodDescriptor)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("parent", String.valueOf(request.getParent()));
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getParent())
                .build();
    GrpcCallSettings<GetSpaceNotificationSettingRequest, SpaceNotificationSetting>
        getSpaceNotificationSettingTransportSettings =
            GrpcCallSettings
                .<GetSpaceNotificationSettingRequest, SpaceNotificationSetting>newBuilder()
                .setMethodDescriptor(getSpaceNotificationSettingMethodDescriptor)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("name", String.valueOf(request.getName()));
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getName())
                .build();
    GrpcCallSettings<UpdateSpaceNotificationSettingRequest, SpaceNotificationSetting>
        updateSpaceNotificationSettingTransportSettings =
            GrpcCallSettings
                .<UpdateSpaceNotificationSettingRequest, SpaceNotificationSetting>newBuilder()
                .setMethodDescriptor(updateSpaceNotificationSettingMethodDescriptor)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add(
                          "space_notification_setting.name",
                          String.valueOf(request.getSpaceNotificationSetting().getName()));
                      return builder.build();
                    })
                .build();
    GrpcCallSettings<CreateSectionRequest, Section> createSectionTransportSettings =
        GrpcCallSettings.<CreateSectionRequest, Section>newBuilder()
            .setMethodDescriptor(createSectionMethodDescriptor)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  builder.add("parent", String.valueOf(request.getParent()));
                  return builder.build();
                })
            .setResourceNameExtractor(request -> request.getParent())
            .build();
    GrpcCallSettings<DeleteSectionRequest, Empty> deleteSectionTransportSettings =
        GrpcCallSettings.<DeleteSectionRequest, Empty>newBuilder()
            .setMethodDescriptor(deleteSectionMethodDescriptor)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  builder.add("name", String.valueOf(request.getName()));
                  return builder.build();
                })
            .setResourceNameExtractor(request -> request.getName())
            .build();
    GrpcCallSettings<UpdateSectionRequest, Section> updateSectionTransportSettings =
        GrpcCallSettings.<UpdateSectionRequest, Section>newBuilder()
            .setMethodDescriptor(updateSectionMethodDescriptor)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  builder.add("section.name", String.valueOf(request.getSection().getName()));
                  return builder.build();
                })
            .build();
    GrpcCallSettings<ListSectionsRequest, ListSectionsResponse> listSectionsTransportSettings =
        GrpcCallSettings.<ListSectionsRequest, ListSectionsResponse>newBuilder()
            .setMethodDescriptor(listSectionsMethodDescriptor)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  builder.add("parent", String.valueOf(request.getParent()));
                  return builder.build();
                })
            .setResourceNameExtractor(request -> request.getParent())
            .build();
    GrpcCallSettings<PositionSectionRequest, PositionSectionResponse>
        positionSectionTransportSettings =
            GrpcCallSettings.<PositionSectionRequest, PositionSectionResponse>newBuilder()
                .setMethodDescriptor(positionSectionMethodDescriptor)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("name", String.valueOf(request.getName()));
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getName())
                .build();
    GrpcCallSettings<ListSectionItemsRequest, ListSectionItemsResponse>
        listSectionItemsTransportSettings =
            GrpcCallSettings.<ListSectionItemsRequest, ListSectionItemsResponse>newBuilder()
                .setMethodDescriptor(listSectionItemsMethodDescriptor)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("parent", String.valueOf(request.getParent()));
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getParent())
                .build();
    GrpcCallSettings<MoveSectionItemRequest, MoveSectionItemResponse>
        moveSectionItemTransportSettings =
            GrpcCallSettings.<MoveSectionItemRequest, MoveSectionItemResponse>newBuilder()
                .setMethodDescriptor(moveSectionItemMethodDescriptor)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("name", String.valueOf(request.getName()));
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getName())
                .build();
    GrpcCallSettings<ReplaceMessageCardsRequest, ReplaceMessageCardsResponse>
        replaceMessageCardsTransportSettings =
            GrpcCallSettings.<ReplaceMessageCardsRequest, ReplaceMessageCardsResponse>newBuilder()
                .setMethodDescriptor(replaceMessageCardsMethodDescriptor)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("name", String.valueOf(request.getName()));
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getName())
                .build();

    this.createMessageCallable =
        callableFactory.createUnaryCallable(
            createMessageTransportSettings, settings.createMessageSettings(), clientContext);
    this.listMessagesCallable =
        callableFactory.createUnaryCallable(
            listMessagesTransportSettings, settings.listMessagesSettings(), clientContext);
    this.listMessagesPagedCallable =
        callableFactory.createPagedCallable(
            listMessagesTransportSettings, settings.listMessagesSettings(), clientContext);
    this.listMembershipsCallable =
        callableFactory.createUnaryCallable(
            listMembershipsTransportSettings, settings.listMembershipsSettings(), clientContext);
    this.listMembershipsPagedCallable =
        callableFactory.createPagedCallable(
            listMembershipsTransportSettings, settings.listMembershipsSettings(), clientContext);
    this.getMembershipCallable =
        callableFactory.createUnaryCallable(
            getMembershipTransportSettings, settings.getMembershipSettings(), clientContext);
    this.getMessageCallable =
        callableFactory.createUnaryCallable(
            getMessageTransportSettings, settings.getMessageSettings(), clientContext);
    this.updateMessageCallable =
        callableFactory.createUnaryCallable(
            updateMessageTransportSettings, settings.updateMessageSettings(), clientContext);
    this.deleteMessageCallable =
        callableFactory.createUnaryCallable(
            deleteMessageTransportSettings, settings.deleteMessageSettings(), clientContext);
    this.searchMessagesCallable =
        callableFactory.createUnaryCallable(
            searchMessagesTransportSettings, settings.searchMessagesSettings(), clientContext);
    this.searchMessagesPagedCallable =
        callableFactory.createPagedCallable(
            searchMessagesTransportSettings, settings.searchMessagesSettings(), clientContext);
    this.createStreamMessageCallable =
        callableFactory.createUnaryCallable(
            createStreamMessageTransportSettings,
            settings.createStreamMessageSettings(),
            clientContext);
    this.appendStreamMessageContentCallable =
        callableFactory.createUnaryCallable(
            appendStreamMessageContentTransportSettings,
            settings.appendStreamMessageContentSettings(),
            clientContext);
    this.updateStreamMessageCallable =
        callableFactory.createUnaryCallable(
            updateStreamMessageTransportSettings,
            settings.updateStreamMessageSettings(),
            clientContext);
    this.commitStreamMessageCallable =
        callableFactory.createUnaryCallable(
            commitStreamMessageTransportSettings,
            settings.commitStreamMessageSettings(),
            clientContext);
    this.deleteStreamMessageCallable =
        callableFactory.createUnaryCallable(
            deleteStreamMessageTransportSettings,
            settings.deleteStreamMessageSettings(),
            clientContext);
    this.getAttachmentCallable =
        callableFactory.createUnaryCallable(
            getAttachmentTransportSettings, settings.getAttachmentSettings(), clientContext);
    this.uploadAttachmentCallable =
        callableFactory.createUnaryCallable(
            uploadAttachmentTransportSettings, settings.uploadAttachmentSettings(), clientContext);
    this.listSpacesCallable =
        callableFactory.createUnaryCallable(
            listSpacesTransportSettings, settings.listSpacesSettings(), clientContext);
    this.listSpacesPagedCallable =
        callableFactory.createPagedCallable(
            listSpacesTransportSettings, settings.listSpacesSettings(), clientContext);
    this.searchSpacesCallable =
        callableFactory.createUnaryCallable(
            searchSpacesTransportSettings, settings.searchSpacesSettings(), clientContext);
    this.searchSpacesPagedCallable =
        callableFactory.createPagedCallable(
            searchSpacesTransportSettings, settings.searchSpacesSettings(), clientContext);
    this.getSpaceCallable =
        callableFactory.createUnaryCallable(
            getSpaceTransportSettings, settings.getSpaceSettings(), clientContext);
    this.createSpaceCallable =
        callableFactory.createUnaryCallable(
            createSpaceTransportSettings, settings.createSpaceSettings(), clientContext);
    this.setUpSpaceCallable =
        callableFactory.createUnaryCallable(
            setUpSpaceTransportSettings, settings.setUpSpaceSettings(), clientContext);
    this.updateSpaceCallable =
        callableFactory.createUnaryCallable(
            updateSpaceTransportSettings, settings.updateSpaceSettings(), clientContext);
    this.deleteSpaceCallable =
        callableFactory.createUnaryCallable(
            deleteSpaceTransportSettings, settings.deleteSpaceSettings(), clientContext);
    this.completeImportSpaceCallable =
        callableFactory.createUnaryCallable(
            completeImportSpaceTransportSettings,
            settings.completeImportSpaceSettings(),
            clientContext);
    this.findDirectMessageCallable =
        callableFactory.createUnaryCallable(
            findDirectMessageTransportSettings,
            settings.findDirectMessageSettings(),
            clientContext);
    this.findGroupChatsCallable =
        callableFactory.createUnaryCallable(
            findGroupChatsTransportSettings, settings.findGroupChatsSettings(), clientContext);
    this.findGroupChatsPagedCallable =
        callableFactory.createPagedCallable(
            findGroupChatsTransportSettings, settings.findGroupChatsSettings(), clientContext);
    this.createMembershipCallable =
        callableFactory.createUnaryCallable(
            createMembershipTransportSettings, settings.createMembershipSettings(), clientContext);
    this.updateMembershipCallable =
        callableFactory.createUnaryCallable(
            updateMembershipTransportSettings, settings.updateMembershipSettings(), clientContext);
    this.deleteMembershipCallable =
        callableFactory.createUnaryCallable(
            deleteMembershipTransportSettings, settings.deleteMembershipSettings(), clientContext);
    this.createReactionCallable =
        callableFactory.createUnaryCallable(
            createReactionTransportSettings, settings.createReactionSettings(), clientContext);
    this.listReactionsCallable =
        callableFactory.createUnaryCallable(
            listReactionsTransportSettings, settings.listReactionsSettings(), clientContext);
    this.listReactionsPagedCallable =
        callableFactory.createPagedCallable(
            listReactionsTransportSettings, settings.listReactionsSettings(), clientContext);
    this.deleteReactionCallable =
        callableFactory.createUnaryCallable(
            deleteReactionTransportSettings, settings.deleteReactionSettings(), clientContext);
    this.listMessagePinsCallable =
        callableFactory.createUnaryCallable(
            listMessagePinsTransportSettings, settings.listMessagePinsSettings(), clientContext);
    this.listMessagePinsPagedCallable =
        callableFactory.createPagedCallable(
            listMessagePinsTransportSettings, settings.listMessagePinsSettings(), clientContext);
    this.createMessagePinCallable =
        callableFactory.createUnaryCallable(
            createMessagePinTransportSettings, settings.createMessagePinSettings(), clientContext);
    this.deleteMessagePinCallable =
        callableFactory.createUnaryCallable(
            deleteMessagePinTransportSettings, settings.deleteMessagePinSettings(), clientContext);
    this.createCustomEmojiCallable =
        callableFactory.createUnaryCallable(
            createCustomEmojiTransportSettings,
            settings.createCustomEmojiSettings(),
            clientContext);
    this.getCustomEmojiCallable =
        callableFactory.createUnaryCallable(
            getCustomEmojiTransportSettings, settings.getCustomEmojiSettings(), clientContext);
    this.listCustomEmojisCallable =
        callableFactory.createUnaryCallable(
            listCustomEmojisTransportSettings, settings.listCustomEmojisSettings(), clientContext);
    this.listCustomEmojisPagedCallable =
        callableFactory.createPagedCallable(
            listCustomEmojisTransportSettings, settings.listCustomEmojisSettings(), clientContext);
    this.deleteCustomEmojiCallable =
        callableFactory.createUnaryCallable(
            deleteCustomEmojiTransportSettings,
            settings.deleteCustomEmojiSettings(),
            clientContext);
    this.getSpaceReadStateCallable =
        callableFactory.createUnaryCallable(
            getSpaceReadStateTransportSettings,
            settings.getSpaceReadStateSettings(),
            clientContext);
    this.updateSpaceReadStateCallable =
        callableFactory.createUnaryCallable(
            updateSpaceReadStateTransportSettings,
            settings.updateSpaceReadStateSettings(),
            clientContext);
    this.updateThreadReadStateCallable =
        callableFactory.createUnaryCallable(
            updateThreadReadStateTransportSettings,
            settings.updateThreadReadStateSettings(),
            clientContext);
    this.getThreadReadStateCallable =
        callableFactory.createUnaryCallable(
            getThreadReadStateTransportSettings,
            settings.getThreadReadStateSettings(),
            clientContext);
    this.getThreadCallable =
        callableFactory.createUnaryCallable(
            getThreadTransportSettings, settings.getThreadSettings(), clientContext);
    this.updateThreadCallable =
        callableFactory.createUnaryCallable(
            updateThreadTransportSettings, settings.updateThreadSettings(), clientContext);
    this.listThreadsCallable =
        callableFactory.createUnaryCallable(
            listThreadsTransportSettings, settings.listThreadsSettings(), clientContext);
    this.listThreadsPagedCallable =
        callableFactory.createPagedCallable(
            listThreadsTransportSettings, settings.listThreadsSettings(), clientContext);
    this.getAvailabilityCallable =
        callableFactory.createUnaryCallable(
            getAvailabilityTransportSettings, settings.getAvailabilitySettings(), clientContext);
    this.markAsActiveCallable =
        callableFactory.createUnaryCallable(
            markAsActiveTransportSettings, settings.markAsActiveSettings(), clientContext);
    this.markAsAwayCallable =
        callableFactory.createUnaryCallable(
            markAsAwayTransportSettings, settings.markAsAwaySettings(), clientContext);
    this.markAsDoNotDisturbCallable =
        callableFactory.createUnaryCallable(
            markAsDoNotDisturbTransportSettings,
            settings.markAsDoNotDisturbSettings(),
            clientContext);
    this.updateAvailabilityCallable =
        callableFactory.createUnaryCallable(
            updateAvailabilityTransportSettings,
            settings.updateAvailabilitySettings(),
            clientContext);
    this.getSpaceEventCallable =
        callableFactory.createUnaryCallable(
            getSpaceEventTransportSettings, settings.getSpaceEventSettings(), clientContext);
    this.listSpaceEventsCallable =
        callableFactory.createUnaryCallable(
            listSpaceEventsTransportSettings, settings.listSpaceEventsSettings(), clientContext);
    this.listSpaceEventsPagedCallable =
        callableFactory.createPagedCallable(
            listSpaceEventsTransportSettings, settings.listSpaceEventsSettings(), clientContext);
    this.getSpaceNotificationSettingCallable =
        callableFactory.createUnaryCallable(
            getSpaceNotificationSettingTransportSettings,
            settings.getSpaceNotificationSettingSettings(),
            clientContext);
    this.updateSpaceNotificationSettingCallable =
        callableFactory.createUnaryCallable(
            updateSpaceNotificationSettingTransportSettings,
            settings.updateSpaceNotificationSettingSettings(),
            clientContext);
    this.createSectionCallable =
        callableFactory.createUnaryCallable(
            createSectionTransportSettings, settings.createSectionSettings(), clientContext);
    this.deleteSectionCallable =
        callableFactory.createUnaryCallable(
            deleteSectionTransportSettings, settings.deleteSectionSettings(), clientContext);
    this.updateSectionCallable =
        callableFactory.createUnaryCallable(
            updateSectionTransportSettings, settings.updateSectionSettings(), clientContext);
    this.listSectionsCallable =
        callableFactory.createUnaryCallable(
            listSectionsTransportSettings, settings.listSectionsSettings(), clientContext);
    this.listSectionsPagedCallable =
        callableFactory.createPagedCallable(
            listSectionsTransportSettings, settings.listSectionsSettings(), clientContext);
    this.positionSectionCallable =
        callableFactory.createUnaryCallable(
            positionSectionTransportSettings, settings.positionSectionSettings(), clientContext);
    this.listSectionItemsCallable =
        callableFactory.createUnaryCallable(
            listSectionItemsTransportSettings, settings.listSectionItemsSettings(), clientContext);
    this.listSectionItemsPagedCallable =
        callableFactory.createPagedCallable(
            listSectionItemsTransportSettings, settings.listSectionItemsSettings(), clientContext);
    this.moveSectionItemCallable =
        callableFactory.createUnaryCallable(
            moveSectionItemTransportSettings, settings.moveSectionItemSettings(), clientContext);
    this.replaceMessageCardsCallable =
        callableFactory.createUnaryCallable(
            replaceMessageCardsTransportSettings,
            settings.replaceMessageCardsSettings(),
            clientContext);

    this.backgroundResources =
        new BackgroundResourceAggregation(clientContext.getBackgroundResources());
  }

  public GrpcOperationsStub getOperationsStub() {
    return operationsStub;
  }

  @Override
  public UnaryCallable<CreateMessageRequest, Message> createMessageCallable() {
    return createMessageCallable;
  }

  @Override
  public UnaryCallable<ListMessagesRequest, ListMessagesResponse> listMessagesCallable() {
    return listMessagesCallable;
  }

  @Override
  public UnaryCallable<ListMessagesRequest, ListMessagesPagedResponse> listMessagesPagedCallable() {
    return listMessagesPagedCallable;
  }

  @Override
  public UnaryCallable<ListMembershipsRequest, ListMembershipsResponse> listMembershipsCallable() {
    return listMembershipsCallable;
  }

  @Override
  public UnaryCallable<ListMembershipsRequest, ListMembershipsPagedResponse>
      listMembershipsPagedCallable() {
    return listMembershipsPagedCallable;
  }

  @Override
  public UnaryCallable<GetMembershipRequest, Membership> getMembershipCallable() {
    return getMembershipCallable;
  }

  @Override
  public UnaryCallable<GetMessageRequest, Message> getMessageCallable() {
    return getMessageCallable;
  }

  @Override
  public UnaryCallable<UpdateMessageRequest, Message> updateMessageCallable() {
    return updateMessageCallable;
  }

  @Override
  public UnaryCallable<DeleteMessageRequest, Empty> deleteMessageCallable() {
    return deleteMessageCallable;
  }

  @Override
  public UnaryCallable<SearchMessagesRequest, SearchMessagesResponse> searchMessagesCallable() {
    return searchMessagesCallable;
  }

  @Override
  public UnaryCallable<SearchMessagesRequest, SearchMessagesPagedResponse>
      searchMessagesPagedCallable() {
    return searchMessagesPagedCallable;
  }

  @Override
  public UnaryCallable<CreateStreamMessageRequest, StreamMessage> createStreamMessageCallable() {
    return createStreamMessageCallable;
  }

  @Override
  public UnaryCallable<AppendStreamMessageContentRequest, StreamMessage>
      appendStreamMessageContentCallable() {
    return appendStreamMessageContentCallable;
  }

  @Override
  public UnaryCallable<UpdateStreamMessageRequest, StreamMessage> updateStreamMessageCallable() {
    return updateStreamMessageCallable;
  }

  @Override
  public UnaryCallable<CommitStreamMessageRequest, CommitStreamMessageResponse>
      commitStreamMessageCallable() {
    return commitStreamMessageCallable;
  }

  @Override
  public UnaryCallable<DeleteStreamMessageRequest, Empty> deleteStreamMessageCallable() {
    return deleteStreamMessageCallable;
  }

  @Override
  public UnaryCallable<GetAttachmentRequest, Attachment> getAttachmentCallable() {
    return getAttachmentCallable;
  }

  @Override
  public UnaryCallable<UploadAttachmentRequest, UploadAttachmentResponse>
      uploadAttachmentCallable() {
    return uploadAttachmentCallable;
  }

  @Override
  public UnaryCallable<ListSpacesRequest, ListSpacesResponse> listSpacesCallable() {
    return listSpacesCallable;
  }

  @Override
  public UnaryCallable<ListSpacesRequest, ListSpacesPagedResponse> listSpacesPagedCallable() {
    return listSpacesPagedCallable;
  }

  @Override
  public UnaryCallable<SearchSpacesRequest, SearchSpacesResponse> searchSpacesCallable() {
    return searchSpacesCallable;
  }

  @Override
  public UnaryCallable<SearchSpacesRequest, SearchSpacesPagedResponse> searchSpacesPagedCallable() {
    return searchSpacesPagedCallable;
  }

  @Override
  public UnaryCallable<GetSpaceRequest, Space> getSpaceCallable() {
    return getSpaceCallable;
  }

  @Override
  public UnaryCallable<CreateSpaceRequest, Space> createSpaceCallable() {
    return createSpaceCallable;
  }

  @Override
  public UnaryCallable<SetUpSpaceRequest, Space> setUpSpaceCallable() {
    return setUpSpaceCallable;
  }

  @Override
  public UnaryCallable<UpdateSpaceRequest, Space> updateSpaceCallable() {
    return updateSpaceCallable;
  }

  @Override
  public UnaryCallable<DeleteSpaceRequest, Empty> deleteSpaceCallable() {
    return deleteSpaceCallable;
  }

  @Override
  public UnaryCallable<CompleteImportSpaceRequest, CompleteImportSpaceResponse>
      completeImportSpaceCallable() {
    return completeImportSpaceCallable;
  }

  @Override
  public UnaryCallable<FindDirectMessageRequest, Space> findDirectMessageCallable() {
    return findDirectMessageCallable;
  }

  @Override
  public UnaryCallable<FindGroupChatsRequest, FindGroupChatsResponse> findGroupChatsCallable() {
    return findGroupChatsCallable;
  }

  @Override
  public UnaryCallable<FindGroupChatsRequest, FindGroupChatsPagedResponse>
      findGroupChatsPagedCallable() {
    return findGroupChatsPagedCallable;
  }

  @Override
  public UnaryCallable<CreateMembershipRequest, Membership> createMembershipCallable() {
    return createMembershipCallable;
  }

  @Override
  public UnaryCallable<UpdateMembershipRequest, Membership> updateMembershipCallable() {
    return updateMembershipCallable;
  }

  @Override
  public UnaryCallable<DeleteMembershipRequest, Membership> deleteMembershipCallable() {
    return deleteMembershipCallable;
  }

  @Override
  public UnaryCallable<CreateReactionRequest, Reaction> createReactionCallable() {
    return createReactionCallable;
  }

  @Override
  public UnaryCallable<ListReactionsRequest, ListReactionsResponse> listReactionsCallable() {
    return listReactionsCallable;
  }

  @Override
  public UnaryCallable<ListReactionsRequest, ListReactionsPagedResponse>
      listReactionsPagedCallable() {
    return listReactionsPagedCallable;
  }

  @Override
  public UnaryCallable<DeleteReactionRequest, Empty> deleteReactionCallable() {
    return deleteReactionCallable;
  }

  @Override
  public UnaryCallable<ListMessagePinsRequest, ListMessagePinsResponse> listMessagePinsCallable() {
    return listMessagePinsCallable;
  }

  @Override
  public UnaryCallable<ListMessagePinsRequest, ListMessagePinsPagedResponse>
      listMessagePinsPagedCallable() {
    return listMessagePinsPagedCallable;
  }

  @Override
  public UnaryCallable<CreateMessagePinRequest, MessagePin> createMessagePinCallable() {
    return createMessagePinCallable;
  }

  @Override
  public UnaryCallable<DeleteMessagePinRequest, Empty> deleteMessagePinCallable() {
    return deleteMessagePinCallable;
  }

  @Override
  public UnaryCallable<CreateCustomEmojiRequest, CustomEmoji> createCustomEmojiCallable() {
    return createCustomEmojiCallable;
  }

  @Override
  public UnaryCallable<GetCustomEmojiRequest, CustomEmoji> getCustomEmojiCallable() {
    return getCustomEmojiCallable;
  }

  @Override
  public UnaryCallable<ListCustomEmojisRequest, ListCustomEmojisResponse>
      listCustomEmojisCallable() {
    return listCustomEmojisCallable;
  }

  @Override
  public UnaryCallable<ListCustomEmojisRequest, ListCustomEmojisPagedResponse>
      listCustomEmojisPagedCallable() {
    return listCustomEmojisPagedCallable;
  }

  @Override
  public UnaryCallable<DeleteCustomEmojiRequest, Empty> deleteCustomEmojiCallable() {
    return deleteCustomEmojiCallable;
  }

  @Override
  public UnaryCallable<GetSpaceReadStateRequest, SpaceReadState> getSpaceReadStateCallable() {
    return getSpaceReadStateCallable;
  }

  @Override
  public UnaryCallable<UpdateSpaceReadStateRequest, SpaceReadState> updateSpaceReadStateCallable() {
    return updateSpaceReadStateCallable;
  }

  @Override
  public UnaryCallable<UpdateThreadReadStateRequest, ThreadReadState>
      updateThreadReadStateCallable() {
    return updateThreadReadStateCallable;
  }

  @Override
  public UnaryCallable<GetThreadReadStateRequest, ThreadReadState> getThreadReadStateCallable() {
    return getThreadReadStateCallable;
  }

  @Override
  public UnaryCallable<GetThreadRequest, Thread> getThreadCallable() {
    return getThreadCallable;
  }

  @Override
  public UnaryCallable<UpdateThreadRequest, Thread> updateThreadCallable() {
    return updateThreadCallable;
  }

  @Override
  public UnaryCallable<ListThreadsRequest, ListThreadsResponse> listThreadsCallable() {
    return listThreadsCallable;
  }

  @Override
  public UnaryCallable<ListThreadsRequest, ListThreadsPagedResponse> listThreadsPagedCallable() {
    return listThreadsPagedCallable;
  }

  @Override
  public UnaryCallable<GetAvailabilityRequest, Availability> getAvailabilityCallable() {
    return getAvailabilityCallable;
  }

  @Override
  public UnaryCallable<MarkAsActiveRequest, Availability> markAsActiveCallable() {
    return markAsActiveCallable;
  }

  @Override
  public UnaryCallable<MarkAsAwayRequest, Availability> markAsAwayCallable() {
    return markAsAwayCallable;
  }

  @Override
  public UnaryCallable<MarkAsDoNotDisturbRequest, Availability> markAsDoNotDisturbCallable() {
    return markAsDoNotDisturbCallable;
  }

  @Override
  public UnaryCallable<UpdateAvailabilityRequest, Availability> updateAvailabilityCallable() {
    return updateAvailabilityCallable;
  }

  @Override
  public UnaryCallable<GetSpaceEventRequest, SpaceEvent> getSpaceEventCallable() {
    return getSpaceEventCallable;
  }

  @Override
  public UnaryCallable<ListSpaceEventsRequest, ListSpaceEventsResponse> listSpaceEventsCallable() {
    return listSpaceEventsCallable;
  }

  @Override
  public UnaryCallable<ListSpaceEventsRequest, ListSpaceEventsPagedResponse>
      listSpaceEventsPagedCallable() {
    return listSpaceEventsPagedCallable;
  }

  @Override
  public UnaryCallable<GetSpaceNotificationSettingRequest, SpaceNotificationSetting>
      getSpaceNotificationSettingCallable() {
    return getSpaceNotificationSettingCallable;
  }

  @Override
  public UnaryCallable<UpdateSpaceNotificationSettingRequest, SpaceNotificationSetting>
      updateSpaceNotificationSettingCallable() {
    return updateSpaceNotificationSettingCallable;
  }

  @Override
  public UnaryCallable<CreateSectionRequest, Section> createSectionCallable() {
    return createSectionCallable;
  }

  @Override
  public UnaryCallable<DeleteSectionRequest, Empty> deleteSectionCallable() {
    return deleteSectionCallable;
  }

  @Override
  public UnaryCallable<UpdateSectionRequest, Section> updateSectionCallable() {
    return updateSectionCallable;
  }

  @Override
  public UnaryCallable<ListSectionsRequest, ListSectionsResponse> listSectionsCallable() {
    return listSectionsCallable;
  }

  @Override
  public UnaryCallable<ListSectionsRequest, ListSectionsPagedResponse> listSectionsPagedCallable() {
    return listSectionsPagedCallable;
  }

  @Override
  public UnaryCallable<PositionSectionRequest, PositionSectionResponse> positionSectionCallable() {
    return positionSectionCallable;
  }

  @Override
  public UnaryCallable<ListSectionItemsRequest, ListSectionItemsResponse>
      listSectionItemsCallable() {
    return listSectionItemsCallable;
  }

  @Override
  public UnaryCallable<ListSectionItemsRequest, ListSectionItemsPagedResponse>
      listSectionItemsPagedCallable() {
    return listSectionItemsPagedCallable;
  }

  @Override
  public UnaryCallable<MoveSectionItemRequest, MoveSectionItemResponse> moveSectionItemCallable() {
    return moveSectionItemCallable;
  }

  @Override
  public UnaryCallable<ReplaceMessageCardsRequest, ReplaceMessageCardsResponse>
      replaceMessageCardsCallable() {
    return replaceMessageCardsCallable;
  }

  @Override
  public final void close() {
    try {
      backgroundResources.close();
    } catch (RuntimeException e) {
      throw e;
    } catch (Exception e) {
      throw new IllegalStateException("Failed to close resource", e);
    }
  }

  @Override
  public void shutdown() {
    backgroundResources.shutdown();
  }

  @Override
  public boolean isShutdown() {
    return backgroundResources.isShutdown();
  }

  @Override
  public boolean isTerminated() {
    return backgroundResources.isTerminated();
  }

  @Override
  public void shutdownNow() {
    backgroundResources.shutdownNow();
  }

  @Override
  public boolean awaitTermination(long duration, TimeUnit unit) throws InterruptedException {
    return backgroundResources.awaitTermination(duration, unit);
  }
}

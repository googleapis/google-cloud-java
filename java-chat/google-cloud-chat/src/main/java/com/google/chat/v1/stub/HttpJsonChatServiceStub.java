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

import com.google.api.core.InternalApi;
import com.google.api.gax.core.BackgroundResource;
import com.google.api.gax.core.BackgroundResourceAggregation;
import com.google.api.gax.httpjson.ApiMethodDescriptor;
import com.google.api.gax.httpjson.HttpJsonCallSettings;
import com.google.api.gax.httpjson.HttpJsonStubCallableFactory;
import com.google.api.gax.httpjson.ProtoMessageRequestFormatter;
import com.google.api.gax.httpjson.ProtoMessageResponseParser;
import com.google.api.gax.httpjson.ProtoRestSerializer;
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
import com.google.protobuf.Empty;
import com.google.protobuf.TypeRegistry;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import javax.annotation.Generated;
import org.jspecify.annotations.NullMarked;

// AUTO-GENERATED DOCUMENTATION AND CLASS.
/**
 * REST stub implementation for the ChatService service API.
 *
 * <p>This class is for advanced usage and reflects the underlying API directly.
 */
@NullMarked
@Generated("by gapic-generator-java")
public class HttpJsonChatServiceStub extends ChatServiceStub {
  private static final TypeRegistry typeRegistry = TypeRegistry.newBuilder().build();

  private static final ApiMethodDescriptor<CreateMessageRequest, Message>
      createMessageMethodDescriptor =
          ApiMethodDescriptor.<CreateMessageRequest, Message>newBuilder()
              .setFullMethodName("google.chat.v1.ChatService/CreateMessage")
              .setHttpMethod("POST")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<CreateMessageRequest>newBuilder()
                      .setPath(
                          "/v1/{parent=spaces/*}/messages",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<CreateMessageRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "parent", request.getParent());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<CreateMessageRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putQueryParam(
                                fields,
                                "createMessageNotificationOptions",
                                request.getCreateMessageNotificationOptions());
                            serializer.putQueryParam(fields, "messageId", request.getMessageId());
                            serializer.putQueryParam(
                                fields, "messageReplyOption", request.getMessageReplyOptionValue());
                            serializer.putQueryParam(fields, "requestId", request.getRequestId());
                            serializer.putQueryParam(fields, "threadKey", request.getThreadKey());
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(
                          request ->
                              ProtoRestSerializer.create()
                                  .toBody("message", request.getMessage(), true))
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<Message>newBuilder()
                      .setDefaultInstance(Message.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<ListMessagesRequest, ListMessagesResponse>
      listMessagesMethodDescriptor =
          ApiMethodDescriptor.<ListMessagesRequest, ListMessagesResponse>newBuilder()
              .setFullMethodName("google.chat.v1.ChatService/ListMessages")
              .setHttpMethod("GET")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<ListMessagesRequest>newBuilder()
                      .setPath(
                          "/v1/{parent=spaces/*}/messages",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<ListMessagesRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "parent", request.getParent());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<ListMessagesRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "filter", request.getFilter());
                            serializer.putQueryParam(
                                fields, "markupSyntax", request.getMarkupSyntaxValue());
                            serializer.putQueryParam(fields, "orderBy", request.getOrderBy());
                            serializer.putQueryParam(fields, "pageSize", request.getPageSize());
                            serializer.putQueryParam(fields, "pageToken", request.getPageToken());
                            serializer.putQueryParam(
                                fields, "showDeleted", request.getShowDeleted());
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(request -> null)
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<ListMessagesResponse>newBuilder()
                      .setDefaultInstance(ListMessagesResponse.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<ListMembershipsRequest, ListMembershipsResponse>
      listMembershipsMethodDescriptor =
          ApiMethodDescriptor.<ListMembershipsRequest, ListMembershipsResponse>newBuilder()
              .setFullMethodName("google.chat.v1.ChatService/ListMemberships")
              .setHttpMethod("GET")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<ListMembershipsRequest>newBuilder()
                      .setPath(
                          "/v1/{parent=spaces/*}/members",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<ListMembershipsRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "parent", request.getParent());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<ListMembershipsRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "filter", request.getFilter());
                            serializer.putQueryParam(fields, "pageSize", request.getPageSize());
                            serializer.putQueryParam(fields, "pageToken", request.getPageToken());
                            serializer.putQueryParam(fields, "showGroups", request.getShowGroups());
                            serializer.putQueryParam(
                                fields, "showInvited", request.getShowInvited());
                            serializer.putQueryParam(
                                fields, "useAdminAccess", request.getUseAdminAccess());
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(request -> null)
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<ListMembershipsResponse>newBuilder()
                      .setDefaultInstance(ListMembershipsResponse.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<GetMembershipRequest, Membership>
      getMembershipMethodDescriptor =
          ApiMethodDescriptor.<GetMembershipRequest, Membership>newBuilder()
              .setFullMethodName("google.chat.v1.ChatService/GetMembership")
              .setHttpMethod("GET")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<GetMembershipRequest>newBuilder()
                      .setPath(
                          "/v1/{name=spaces/*/members/*}",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<GetMembershipRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "name", request.getName());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<GetMembershipRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putQueryParam(
                                fields, "useAdminAccess", request.getUseAdminAccess());
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(request -> null)
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<Membership>newBuilder()
                      .setDefaultInstance(Membership.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<GetMessageRequest, Message> getMessageMethodDescriptor =
      ApiMethodDescriptor.<GetMessageRequest, Message>newBuilder()
          .setFullMethodName("google.chat.v1.ChatService/GetMessage")
          .setHttpMethod("GET")
          .setType(ApiMethodDescriptor.MethodType.UNARY)
          .setRequestFormatter(
              ProtoMessageRequestFormatter.<GetMessageRequest>newBuilder()
                  .setPath(
                      "/v1/{name=spaces/*/messages/*}",
                      request -> {
                        Map<String, String> fields = new HashMap<>();
                        ProtoRestSerializer<GetMessageRequest> serializer =
                            ProtoRestSerializer.create();
                        serializer.putPathParam(fields, "name", request.getName());
                        return fields;
                      })
                  .setQueryParamsExtractor(
                      request -> {
                        Map<String, List<String>> fields = new HashMap<>();
                        ProtoRestSerializer<GetMessageRequest> serializer =
                            ProtoRestSerializer.create();
                        serializer.putQueryParam(
                            fields, "markupSyntax", request.getMarkupSyntaxValue());
                        serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                        return fields;
                      })
                  .setRequestBodyExtractor(request -> null)
                  .build())
          .setResponseParser(
              ProtoMessageResponseParser.<Message>newBuilder()
                  .setDefaultInstance(Message.getDefaultInstance())
                  .setDefaultTypeRegistry(typeRegistry)
                  .build())
          .build();

  private static final ApiMethodDescriptor<UpdateMessageRequest, Message>
      updateMessageMethodDescriptor =
          ApiMethodDescriptor.<UpdateMessageRequest, Message>newBuilder()
              .setFullMethodName("google.chat.v1.ChatService/UpdateMessage")
              .setHttpMethod("PUT")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<UpdateMessageRequest>newBuilder()
                      .setPath(
                          "/v1/{message.name=spaces/*/messages/*}",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<UpdateMessageRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(
                                fields, "message.name", request.getMessage().getName());
                            return fields;
                          })
                      .setAdditionalPaths("/v1/{message.name=spaces/*/messages/*}")
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<UpdateMessageRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putQueryParam(
                                fields, "allowMissing", request.getAllowMissing());
                            serializer.putQueryParam(fields, "updateMask", request.getUpdateMask());
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(
                          request ->
                              ProtoRestSerializer.create()
                                  .toBody("message", request.getMessage(), true))
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<Message>newBuilder()
                      .setDefaultInstance(Message.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<DeleteMessageRequest, Empty>
      deleteMessageMethodDescriptor =
          ApiMethodDescriptor.<DeleteMessageRequest, Empty>newBuilder()
              .setFullMethodName("google.chat.v1.ChatService/DeleteMessage")
              .setHttpMethod("DELETE")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<DeleteMessageRequest>newBuilder()
                      .setPath(
                          "/v1/{name=spaces/*/messages/*}",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<DeleteMessageRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "name", request.getName());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<DeleteMessageRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "force", request.getForce());
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(request -> null)
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<Empty>newBuilder()
                      .setDefaultInstance(Empty.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<SearchMessagesRequest, SearchMessagesResponse>
      searchMessagesMethodDescriptor =
          ApiMethodDescriptor.<SearchMessagesRequest, SearchMessagesResponse>newBuilder()
              .setFullMethodName("google.chat.v1.ChatService/SearchMessages")
              .setHttpMethod("POST")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<SearchMessagesRequest>newBuilder()
                      .setPath(
                          "/v1/{parent=spaces/*}/messages:search",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<SearchMessagesRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "parent", request.getParent());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<SearchMessagesRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(
                          request ->
                              ProtoRestSerializer.create()
                                  .toBody("*", request.toBuilder().clearParent().build(), true))
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<SearchMessagesResponse>newBuilder()
                      .setDefaultInstance(SearchMessagesResponse.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<CreateStreamMessageRequest, StreamMessage>
      createStreamMessageMethodDescriptor =
          ApiMethodDescriptor.<CreateStreamMessageRequest, StreamMessage>newBuilder()
              .setFullMethodName("google.chat.v1.ChatService/CreateStreamMessage")
              .setHttpMethod("POST")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<CreateStreamMessageRequest>newBuilder()
                      .setPath(
                          "/v1/{parent=spaces/*}/streamMessages",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<CreateStreamMessageRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "parent", request.getParent());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<CreateStreamMessageRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(
                          request ->
                              ProtoRestSerializer.create()
                                  .toBody("streamMessage", request.getStreamMessage(), true))
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<StreamMessage>newBuilder()
                      .setDefaultInstance(StreamMessage.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<AppendStreamMessageContentRequest, StreamMessage>
      appendStreamMessageContentMethodDescriptor =
          ApiMethodDescriptor.<AppendStreamMessageContentRequest, StreamMessage>newBuilder()
              .setFullMethodName("google.chat.v1.ChatService/AppendStreamMessageContent")
              .setHttpMethod("POST")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<AppendStreamMessageContentRequest>newBuilder()
                      .setPath(
                          "/v1/{name=spaces/*/streamMessages/*}:appendStreamMessageContent",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<AppendStreamMessageContentRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "name", request.getName());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<AppendStreamMessageContentRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(
                          request ->
                              ProtoRestSerializer.create()
                                  .toBody("*", request.toBuilder().clearName().build(), true))
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<StreamMessage>newBuilder()
                      .setDefaultInstance(StreamMessage.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<UpdateStreamMessageRequest, StreamMessage>
      updateStreamMessageMethodDescriptor =
          ApiMethodDescriptor.<UpdateStreamMessageRequest, StreamMessage>newBuilder()
              .setFullMethodName("google.chat.v1.ChatService/UpdateStreamMessage")
              .setHttpMethod("PATCH")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<UpdateStreamMessageRequest>newBuilder()
                      .setPath(
                          "/v1/{streamMessage.name=spaces/*/streamMessages/*}",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<UpdateStreamMessageRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(
                                fields, "streamMessage.name", request.getStreamMessage().getName());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<UpdateStreamMessageRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "updateMask", request.getUpdateMask());
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(
                          request ->
                              ProtoRestSerializer.create()
                                  .toBody("streamMessage", request.getStreamMessage(), true))
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<StreamMessage>newBuilder()
                      .setDefaultInstance(StreamMessage.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<CommitStreamMessageRequest, CommitStreamMessageResponse>
      commitStreamMessageMethodDescriptor =
          ApiMethodDescriptor.<CommitStreamMessageRequest, CommitStreamMessageResponse>newBuilder()
              .setFullMethodName("google.chat.v1.ChatService/CommitStreamMessage")
              .setHttpMethod("POST")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<CommitStreamMessageRequest>newBuilder()
                      .setPath(
                          "/v1/{name=spaces/*/streamMessages/*}:commit",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<CommitStreamMessageRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "name", request.getName());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<CommitStreamMessageRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(
                          request ->
                              ProtoRestSerializer.create()
                                  .toBody("*", request.toBuilder().clearName().build(), true))
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<CommitStreamMessageResponse>newBuilder()
                      .setDefaultInstance(CommitStreamMessageResponse.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<DeleteStreamMessageRequest, Empty>
      deleteStreamMessageMethodDescriptor =
          ApiMethodDescriptor.<DeleteStreamMessageRequest, Empty>newBuilder()
              .setFullMethodName("google.chat.v1.ChatService/DeleteStreamMessage")
              .setHttpMethod("DELETE")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<DeleteStreamMessageRequest>newBuilder()
                      .setPath(
                          "/v1/{name=spaces/*/streamMessages/*}",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<DeleteStreamMessageRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "name", request.getName());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<DeleteStreamMessageRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(request -> null)
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<Empty>newBuilder()
                      .setDefaultInstance(Empty.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<GetAttachmentRequest, Attachment>
      getAttachmentMethodDescriptor =
          ApiMethodDescriptor.<GetAttachmentRequest, Attachment>newBuilder()
              .setFullMethodName("google.chat.v1.ChatService/GetAttachment")
              .setHttpMethod("GET")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<GetAttachmentRequest>newBuilder()
                      .setPath(
                          "/v1/{name=spaces/*/messages/*/attachments/*}",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<GetAttachmentRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "name", request.getName());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<GetAttachmentRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(request -> null)
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<Attachment>newBuilder()
                      .setDefaultInstance(Attachment.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<UploadAttachmentRequest, UploadAttachmentResponse>
      uploadAttachmentMethodDescriptor =
          ApiMethodDescriptor.<UploadAttachmentRequest, UploadAttachmentResponse>newBuilder()
              .setFullMethodName("google.chat.v1.ChatService/UploadAttachment")
              .setHttpMethod("POST")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<UploadAttachmentRequest>newBuilder()
                      .setPath(
                          "/v1/{parent=spaces/*}/attachments:upload",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<UploadAttachmentRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "parent", request.getParent());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<UploadAttachmentRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(
                          request ->
                              ProtoRestSerializer.create()
                                  .toBody("*", request.toBuilder().clearParent().build(), true))
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<UploadAttachmentResponse>newBuilder()
                      .setDefaultInstance(UploadAttachmentResponse.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<ListSpacesRequest, ListSpacesResponse>
      listSpacesMethodDescriptor =
          ApiMethodDescriptor.<ListSpacesRequest, ListSpacesResponse>newBuilder()
              .setFullMethodName("google.chat.v1.ChatService/ListSpaces")
              .setHttpMethod("GET")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<ListSpacesRequest>newBuilder()
                      .setPath(
                          "/v1/spaces",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<ListSpacesRequest> serializer =
                                ProtoRestSerializer.create();
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<ListSpacesRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "filter", request.getFilter());
                            serializer.putQueryParam(fields, "pageSize", request.getPageSize());
                            serializer.putQueryParam(fields, "pageToken", request.getPageToken());
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(request -> null)
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<ListSpacesResponse>newBuilder()
                      .setDefaultInstance(ListSpacesResponse.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<SearchSpacesRequest, SearchSpacesResponse>
      searchSpacesMethodDescriptor =
          ApiMethodDescriptor.<SearchSpacesRequest, SearchSpacesResponse>newBuilder()
              .setFullMethodName("google.chat.v1.ChatService/SearchSpaces")
              .setHttpMethod("GET")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<SearchSpacesRequest>newBuilder()
                      .setPath(
                          "/v1/spaces:search",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<SearchSpacesRequest> serializer =
                                ProtoRestSerializer.create();
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<SearchSpacesRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "orderBy", request.getOrderBy());
                            serializer.putQueryParam(fields, "pageSize", request.getPageSize());
                            serializer.putQueryParam(fields, "pageToken", request.getPageToken());
                            serializer.putQueryParam(fields, "query", request.getQuery());
                            serializer.putQueryParam(
                                fields, "useAdminAccess", request.getUseAdminAccess());
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(request -> null)
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<SearchSpacesResponse>newBuilder()
                      .setDefaultInstance(SearchSpacesResponse.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<GetSpaceRequest, Space> getSpaceMethodDescriptor =
      ApiMethodDescriptor.<GetSpaceRequest, Space>newBuilder()
          .setFullMethodName("google.chat.v1.ChatService/GetSpace")
          .setHttpMethod("GET")
          .setType(ApiMethodDescriptor.MethodType.UNARY)
          .setRequestFormatter(
              ProtoMessageRequestFormatter.<GetSpaceRequest>newBuilder()
                  .setPath(
                      "/v1/{name=spaces/*}",
                      request -> {
                        Map<String, String> fields = new HashMap<>();
                        ProtoRestSerializer<GetSpaceRequest> serializer =
                            ProtoRestSerializer.create();
                        serializer.putPathParam(fields, "name", request.getName());
                        return fields;
                      })
                  .setQueryParamsExtractor(
                      request -> {
                        Map<String, List<String>> fields = new HashMap<>();
                        ProtoRestSerializer<GetSpaceRequest> serializer =
                            ProtoRestSerializer.create();
                        serializer.putQueryParam(
                            fields, "useAdminAccess", request.getUseAdminAccess());
                        serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                        return fields;
                      })
                  .setRequestBodyExtractor(request -> null)
                  .build())
          .setResponseParser(
              ProtoMessageResponseParser.<Space>newBuilder()
                  .setDefaultInstance(Space.getDefaultInstance())
                  .setDefaultTypeRegistry(typeRegistry)
                  .build())
          .build();

  private static final ApiMethodDescriptor<CreateSpaceRequest, Space> createSpaceMethodDescriptor =
      ApiMethodDescriptor.<CreateSpaceRequest, Space>newBuilder()
          .setFullMethodName("google.chat.v1.ChatService/CreateSpace")
          .setHttpMethod("POST")
          .setType(ApiMethodDescriptor.MethodType.UNARY)
          .setRequestFormatter(
              ProtoMessageRequestFormatter.<CreateSpaceRequest>newBuilder()
                  .setPath(
                      "/v1/spaces",
                      request -> {
                        Map<String, String> fields = new HashMap<>();
                        ProtoRestSerializer<CreateSpaceRequest> serializer =
                            ProtoRestSerializer.create();
                        return fields;
                      })
                  .setQueryParamsExtractor(
                      request -> {
                        Map<String, List<String>> fields = new HashMap<>();
                        ProtoRestSerializer<CreateSpaceRequest> serializer =
                            ProtoRestSerializer.create();
                        serializer.putQueryParam(fields, "requestId", request.getRequestId());
                        serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                        return fields;
                      })
                  .setRequestBodyExtractor(
                      request ->
                          ProtoRestSerializer.create().toBody("space", request.getSpace(), true))
                  .build())
          .setResponseParser(
              ProtoMessageResponseParser.<Space>newBuilder()
                  .setDefaultInstance(Space.getDefaultInstance())
                  .setDefaultTypeRegistry(typeRegistry)
                  .build())
          .build();

  private static final ApiMethodDescriptor<SetUpSpaceRequest, Space> setUpSpaceMethodDescriptor =
      ApiMethodDescriptor.<SetUpSpaceRequest, Space>newBuilder()
          .setFullMethodName("google.chat.v1.ChatService/SetUpSpace")
          .setHttpMethod("POST")
          .setType(ApiMethodDescriptor.MethodType.UNARY)
          .setRequestFormatter(
              ProtoMessageRequestFormatter.<SetUpSpaceRequest>newBuilder()
                  .setPath(
                      "/v1/spaces:setup",
                      request -> {
                        Map<String, String> fields = new HashMap<>();
                        ProtoRestSerializer<SetUpSpaceRequest> serializer =
                            ProtoRestSerializer.create();
                        return fields;
                      })
                  .setQueryParamsExtractor(
                      request -> {
                        Map<String, List<String>> fields = new HashMap<>();
                        ProtoRestSerializer<SetUpSpaceRequest> serializer =
                            ProtoRestSerializer.create();
                        serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                        return fields;
                      })
                  .setRequestBodyExtractor(
                      request ->
                          ProtoRestSerializer.create()
                              .toBody("*", request.toBuilder().build(), true))
                  .build())
          .setResponseParser(
              ProtoMessageResponseParser.<Space>newBuilder()
                  .setDefaultInstance(Space.getDefaultInstance())
                  .setDefaultTypeRegistry(typeRegistry)
                  .build())
          .build();

  private static final ApiMethodDescriptor<UpdateSpaceRequest, Space> updateSpaceMethodDescriptor =
      ApiMethodDescriptor.<UpdateSpaceRequest, Space>newBuilder()
          .setFullMethodName("google.chat.v1.ChatService/UpdateSpace")
          .setHttpMethod("PATCH")
          .setType(ApiMethodDescriptor.MethodType.UNARY)
          .setRequestFormatter(
              ProtoMessageRequestFormatter.<UpdateSpaceRequest>newBuilder()
                  .setPath(
                      "/v1/{space.name=spaces/*}",
                      request -> {
                        Map<String, String> fields = new HashMap<>();
                        ProtoRestSerializer<UpdateSpaceRequest> serializer =
                            ProtoRestSerializer.create();
                        serializer.putPathParam(fields, "space.name", request.getSpace().getName());
                        return fields;
                      })
                  .setQueryParamsExtractor(
                      request -> {
                        Map<String, List<String>> fields = new HashMap<>();
                        ProtoRestSerializer<UpdateSpaceRequest> serializer =
                            ProtoRestSerializer.create();
                        serializer.putQueryParam(fields, "updateMask", request.getUpdateMask());
                        serializer.putQueryParam(
                            fields, "useAdminAccess", request.getUseAdminAccess());
                        serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                        return fields;
                      })
                  .setRequestBodyExtractor(
                      request ->
                          ProtoRestSerializer.create().toBody("space", request.getSpace(), true))
                  .build())
          .setResponseParser(
              ProtoMessageResponseParser.<Space>newBuilder()
                  .setDefaultInstance(Space.getDefaultInstance())
                  .setDefaultTypeRegistry(typeRegistry)
                  .build())
          .build();

  private static final ApiMethodDescriptor<DeleteSpaceRequest, Empty> deleteSpaceMethodDescriptor =
      ApiMethodDescriptor.<DeleteSpaceRequest, Empty>newBuilder()
          .setFullMethodName("google.chat.v1.ChatService/DeleteSpace")
          .setHttpMethod("DELETE")
          .setType(ApiMethodDescriptor.MethodType.UNARY)
          .setRequestFormatter(
              ProtoMessageRequestFormatter.<DeleteSpaceRequest>newBuilder()
                  .setPath(
                      "/v1/{name=spaces/*}",
                      request -> {
                        Map<String, String> fields = new HashMap<>();
                        ProtoRestSerializer<DeleteSpaceRequest> serializer =
                            ProtoRestSerializer.create();
                        serializer.putPathParam(fields, "name", request.getName());
                        return fields;
                      })
                  .setQueryParamsExtractor(
                      request -> {
                        Map<String, List<String>> fields = new HashMap<>();
                        ProtoRestSerializer<DeleteSpaceRequest> serializer =
                            ProtoRestSerializer.create();
                        serializer.putQueryParam(
                            fields, "useAdminAccess", request.getUseAdminAccess());
                        serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                        return fields;
                      })
                  .setRequestBodyExtractor(request -> null)
                  .build())
          .setResponseParser(
              ProtoMessageResponseParser.<Empty>newBuilder()
                  .setDefaultInstance(Empty.getDefaultInstance())
                  .setDefaultTypeRegistry(typeRegistry)
                  .build())
          .build();

  private static final ApiMethodDescriptor<CompleteImportSpaceRequest, CompleteImportSpaceResponse>
      completeImportSpaceMethodDescriptor =
          ApiMethodDescriptor.<CompleteImportSpaceRequest, CompleteImportSpaceResponse>newBuilder()
              .setFullMethodName("google.chat.v1.ChatService/CompleteImportSpace")
              .setHttpMethod("POST")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<CompleteImportSpaceRequest>newBuilder()
                      .setPath(
                          "/v1/{name=spaces/*}:completeImport",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<CompleteImportSpaceRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "name", request.getName());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<CompleteImportSpaceRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(
                          request ->
                              ProtoRestSerializer.create()
                                  .toBody("*", request.toBuilder().clearName().build(), true))
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<CompleteImportSpaceResponse>newBuilder()
                      .setDefaultInstance(CompleteImportSpaceResponse.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<FindDirectMessageRequest, Space>
      findDirectMessageMethodDescriptor =
          ApiMethodDescriptor.<FindDirectMessageRequest, Space>newBuilder()
              .setFullMethodName("google.chat.v1.ChatService/FindDirectMessage")
              .setHttpMethod("GET")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<FindDirectMessageRequest>newBuilder()
                      .setPath(
                          "/v1/spaces:findDirectMessage",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<FindDirectMessageRequest> serializer =
                                ProtoRestSerializer.create();
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<FindDirectMessageRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "name", request.getName());
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(request -> null)
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<Space>newBuilder()
                      .setDefaultInstance(Space.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<FindGroupChatsRequest, FindGroupChatsResponse>
      findGroupChatsMethodDescriptor =
          ApiMethodDescriptor.<FindGroupChatsRequest, FindGroupChatsResponse>newBuilder()
              .setFullMethodName("google.chat.v1.ChatService/FindGroupChats")
              .setHttpMethod("GET")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<FindGroupChatsRequest>newBuilder()
                      .setPath(
                          "/v1/spaces:findGroupChats",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<FindGroupChatsRequest> serializer =
                                ProtoRestSerializer.create();
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<FindGroupChatsRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "pageSize", request.getPageSize());
                            serializer.putQueryParam(fields, "pageToken", request.getPageToken());
                            serializer.putQueryParam(
                                fields, "spaceView", request.getSpaceViewValue());
                            serializer.putQueryParam(fields, "users", request.getUsersList());
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(request -> null)
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<FindGroupChatsResponse>newBuilder()
                      .setDefaultInstance(FindGroupChatsResponse.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<CreateMembershipRequest, Membership>
      createMembershipMethodDescriptor =
          ApiMethodDescriptor.<CreateMembershipRequest, Membership>newBuilder()
              .setFullMethodName("google.chat.v1.ChatService/CreateMembership")
              .setHttpMethod("POST")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<CreateMembershipRequest>newBuilder()
                      .setPath(
                          "/v1/{parent=spaces/*}/members",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<CreateMembershipRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "parent", request.getParent());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<CreateMembershipRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putQueryParam(
                                fields, "useAdminAccess", request.getUseAdminAccess());
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(
                          request ->
                              ProtoRestSerializer.create()
                                  .toBody("membership", request.getMembership(), true))
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<Membership>newBuilder()
                      .setDefaultInstance(Membership.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<UpdateMembershipRequest, Membership>
      updateMembershipMethodDescriptor =
          ApiMethodDescriptor.<UpdateMembershipRequest, Membership>newBuilder()
              .setFullMethodName("google.chat.v1.ChatService/UpdateMembership")
              .setHttpMethod("PATCH")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<UpdateMembershipRequest>newBuilder()
                      .setPath(
                          "/v1/{membership.name=spaces/*/members/*}",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<UpdateMembershipRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(
                                fields, "membership.name", request.getMembership().getName());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<UpdateMembershipRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "updateMask", request.getUpdateMask());
                            serializer.putQueryParam(
                                fields, "useAdminAccess", request.getUseAdminAccess());
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(
                          request ->
                              ProtoRestSerializer.create()
                                  .toBody("membership", request.getMembership(), true))
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<Membership>newBuilder()
                      .setDefaultInstance(Membership.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<DeleteMembershipRequest, Membership>
      deleteMembershipMethodDescriptor =
          ApiMethodDescriptor.<DeleteMembershipRequest, Membership>newBuilder()
              .setFullMethodName("google.chat.v1.ChatService/DeleteMembership")
              .setHttpMethod("DELETE")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<DeleteMembershipRequest>newBuilder()
                      .setPath(
                          "/v1/{name=spaces/*/members/*}",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<DeleteMembershipRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "name", request.getName());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<DeleteMembershipRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putQueryParam(
                                fields, "useAdminAccess", request.getUseAdminAccess());
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(request -> null)
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<Membership>newBuilder()
                      .setDefaultInstance(Membership.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<CreateReactionRequest, Reaction>
      createReactionMethodDescriptor =
          ApiMethodDescriptor.<CreateReactionRequest, Reaction>newBuilder()
              .setFullMethodName("google.chat.v1.ChatService/CreateReaction")
              .setHttpMethod("POST")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<CreateReactionRequest>newBuilder()
                      .setPath(
                          "/v1/{parent=spaces/*/messages/*}/reactions",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<CreateReactionRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "parent", request.getParent());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<CreateReactionRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(
                          request ->
                              ProtoRestSerializer.create()
                                  .toBody("reaction", request.getReaction(), true))
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<Reaction>newBuilder()
                      .setDefaultInstance(Reaction.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<ListReactionsRequest, ListReactionsResponse>
      listReactionsMethodDescriptor =
          ApiMethodDescriptor.<ListReactionsRequest, ListReactionsResponse>newBuilder()
              .setFullMethodName("google.chat.v1.ChatService/ListReactions")
              .setHttpMethod("GET")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<ListReactionsRequest>newBuilder()
                      .setPath(
                          "/v1/{parent=spaces/*/messages/*}/reactions",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<ListReactionsRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "parent", request.getParent());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<ListReactionsRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "filter", request.getFilter());
                            serializer.putQueryParam(fields, "pageSize", request.getPageSize());
                            serializer.putQueryParam(fields, "pageToken", request.getPageToken());
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(request -> null)
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<ListReactionsResponse>newBuilder()
                      .setDefaultInstance(ListReactionsResponse.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<DeleteReactionRequest, Empty>
      deleteReactionMethodDescriptor =
          ApiMethodDescriptor.<DeleteReactionRequest, Empty>newBuilder()
              .setFullMethodName("google.chat.v1.ChatService/DeleteReaction")
              .setHttpMethod("DELETE")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<DeleteReactionRequest>newBuilder()
                      .setPath(
                          "/v1/{name=spaces/*/messages/*/reactions/*}",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<DeleteReactionRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "name", request.getName());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<DeleteReactionRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(request -> null)
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<Empty>newBuilder()
                      .setDefaultInstance(Empty.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<ListMessagePinsRequest, ListMessagePinsResponse>
      listMessagePinsMethodDescriptor =
          ApiMethodDescriptor.<ListMessagePinsRequest, ListMessagePinsResponse>newBuilder()
              .setFullMethodName("google.chat.v1.ChatService/ListMessagePins")
              .setHttpMethod("GET")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<ListMessagePinsRequest>newBuilder()
                      .setPath(
                          "/v1/{parent=spaces/*}/messagePins",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<ListMessagePinsRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "parent", request.getParent());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<ListMessagePinsRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "pageSize", request.getPageSize());
                            serializer.putQueryParam(fields, "pageToken", request.getPageToken());
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(request -> null)
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<ListMessagePinsResponse>newBuilder()
                      .setDefaultInstance(ListMessagePinsResponse.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<CreateMessagePinRequest, MessagePin>
      createMessagePinMethodDescriptor =
          ApiMethodDescriptor.<CreateMessagePinRequest, MessagePin>newBuilder()
              .setFullMethodName("google.chat.v1.ChatService/CreateMessagePin")
              .setHttpMethod("POST")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<CreateMessagePinRequest>newBuilder()
                      .setPath(
                          "/v1/{parent=spaces/*}/messagePins",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<CreateMessagePinRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "parent", request.getParent());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<CreateMessagePinRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(
                          request ->
                              ProtoRestSerializer.create()
                                  .toBody("messagePin", request.getMessagePin(), true))
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<MessagePin>newBuilder()
                      .setDefaultInstance(MessagePin.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<DeleteMessagePinRequest, Empty>
      deleteMessagePinMethodDescriptor =
          ApiMethodDescriptor.<DeleteMessagePinRequest, Empty>newBuilder()
              .setFullMethodName("google.chat.v1.ChatService/DeleteMessagePin")
              .setHttpMethod("DELETE")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<DeleteMessagePinRequest>newBuilder()
                      .setPath(
                          "/v1/{name=spaces/*/messagePins/*}",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<DeleteMessagePinRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "name", request.getName());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<DeleteMessagePinRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(request -> null)
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<Empty>newBuilder()
                      .setDefaultInstance(Empty.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<CreateCustomEmojiRequest, CustomEmoji>
      createCustomEmojiMethodDescriptor =
          ApiMethodDescriptor.<CreateCustomEmojiRequest, CustomEmoji>newBuilder()
              .setFullMethodName("google.chat.v1.ChatService/CreateCustomEmoji")
              .setHttpMethod("POST")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<CreateCustomEmojiRequest>newBuilder()
                      .setPath(
                          "/v1/customEmojis",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<CreateCustomEmojiRequest> serializer =
                                ProtoRestSerializer.create();
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<CreateCustomEmojiRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(
                          request ->
                              ProtoRestSerializer.create()
                                  .toBody("customEmoji", request.getCustomEmoji(), true))
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<CustomEmoji>newBuilder()
                      .setDefaultInstance(CustomEmoji.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<GetCustomEmojiRequest, CustomEmoji>
      getCustomEmojiMethodDescriptor =
          ApiMethodDescriptor.<GetCustomEmojiRequest, CustomEmoji>newBuilder()
              .setFullMethodName("google.chat.v1.ChatService/GetCustomEmoji")
              .setHttpMethod("GET")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<GetCustomEmojiRequest>newBuilder()
                      .setPath(
                          "/v1/{name=customEmojis/*}",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<GetCustomEmojiRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "name", request.getName());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<GetCustomEmojiRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(request -> null)
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<CustomEmoji>newBuilder()
                      .setDefaultInstance(CustomEmoji.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<ListCustomEmojisRequest, ListCustomEmojisResponse>
      listCustomEmojisMethodDescriptor =
          ApiMethodDescriptor.<ListCustomEmojisRequest, ListCustomEmojisResponse>newBuilder()
              .setFullMethodName("google.chat.v1.ChatService/ListCustomEmojis")
              .setHttpMethod("GET")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<ListCustomEmojisRequest>newBuilder()
                      .setPath(
                          "/v1/customEmojis",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<ListCustomEmojisRequest> serializer =
                                ProtoRestSerializer.create();
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<ListCustomEmojisRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "filter", request.getFilter());
                            serializer.putQueryParam(fields, "pageSize", request.getPageSize());
                            serializer.putQueryParam(fields, "pageToken", request.getPageToken());
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(request -> null)
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<ListCustomEmojisResponse>newBuilder()
                      .setDefaultInstance(ListCustomEmojisResponse.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<DeleteCustomEmojiRequest, Empty>
      deleteCustomEmojiMethodDescriptor =
          ApiMethodDescriptor.<DeleteCustomEmojiRequest, Empty>newBuilder()
              .setFullMethodName("google.chat.v1.ChatService/DeleteCustomEmoji")
              .setHttpMethod("DELETE")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<DeleteCustomEmojiRequest>newBuilder()
                      .setPath(
                          "/v1/{name=customEmojis/*}",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<DeleteCustomEmojiRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "name", request.getName());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<DeleteCustomEmojiRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(request -> null)
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<Empty>newBuilder()
                      .setDefaultInstance(Empty.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<GetSpaceReadStateRequest, SpaceReadState>
      getSpaceReadStateMethodDescriptor =
          ApiMethodDescriptor.<GetSpaceReadStateRequest, SpaceReadState>newBuilder()
              .setFullMethodName("google.chat.v1.ChatService/GetSpaceReadState")
              .setHttpMethod("GET")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<GetSpaceReadStateRequest>newBuilder()
                      .setPath(
                          "/v1/{name=users/*/spaces/*/spaceReadState}",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<GetSpaceReadStateRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "name", request.getName());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<GetSpaceReadStateRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(request -> null)
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<SpaceReadState>newBuilder()
                      .setDefaultInstance(SpaceReadState.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<UpdateSpaceReadStateRequest, SpaceReadState>
      updateSpaceReadStateMethodDescriptor =
          ApiMethodDescriptor.<UpdateSpaceReadStateRequest, SpaceReadState>newBuilder()
              .setFullMethodName("google.chat.v1.ChatService/UpdateSpaceReadState")
              .setHttpMethod("PATCH")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<UpdateSpaceReadStateRequest>newBuilder()
                      .setPath(
                          "/v1/{spaceReadState.name=users/*/spaces/*/spaceReadState}",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<UpdateSpaceReadStateRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(
                                fields,
                                "spaceReadState.name",
                                request.getSpaceReadState().getName());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<UpdateSpaceReadStateRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "updateMask", request.getUpdateMask());
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(
                          request ->
                              ProtoRestSerializer.create()
                                  .toBody("spaceReadState", request.getSpaceReadState(), true))
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<SpaceReadState>newBuilder()
                      .setDefaultInstance(SpaceReadState.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<UpdateThreadReadStateRequest, ThreadReadState>
      updateThreadReadStateMethodDescriptor =
          ApiMethodDescriptor.<UpdateThreadReadStateRequest, ThreadReadState>newBuilder()
              .setFullMethodName("google.chat.v1.ChatService/UpdateThreadReadState")
              .setHttpMethod("PATCH")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<UpdateThreadReadStateRequest>newBuilder()
                      .setPath(
                          "/v1/{threadReadState.name=users/*/spaces/*/threads/*/threadReadState}",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<UpdateThreadReadStateRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(
                                fields,
                                "threadReadState.name",
                                request.getThreadReadState().getName());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<UpdateThreadReadStateRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "updateMask", request.getUpdateMask());
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(
                          request ->
                              ProtoRestSerializer.create()
                                  .toBody("threadReadState", request.getThreadReadState(), true))
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<ThreadReadState>newBuilder()
                      .setDefaultInstance(ThreadReadState.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<GetThreadReadStateRequest, ThreadReadState>
      getThreadReadStateMethodDescriptor =
          ApiMethodDescriptor.<GetThreadReadStateRequest, ThreadReadState>newBuilder()
              .setFullMethodName("google.chat.v1.ChatService/GetThreadReadState")
              .setHttpMethod("GET")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<GetThreadReadStateRequest>newBuilder()
                      .setPath(
                          "/v1/{name=users/*/spaces/*/threads/*/threadReadState}",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<GetThreadReadStateRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "name", request.getName());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<GetThreadReadStateRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(request -> null)
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<ThreadReadState>newBuilder()
                      .setDefaultInstance(ThreadReadState.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<GetThreadRequest, Thread> getThreadMethodDescriptor =
      ApiMethodDescriptor.<GetThreadRequest, Thread>newBuilder()
          .setFullMethodName("google.chat.v1.ChatService/GetThread")
          .setHttpMethod("GET")
          .setType(ApiMethodDescriptor.MethodType.UNARY)
          .setRequestFormatter(
              ProtoMessageRequestFormatter.<GetThreadRequest>newBuilder()
                  .setPath(
                      "/v1/{name=spaces/*/threads/*}",
                      request -> {
                        Map<String, String> fields = new HashMap<>();
                        ProtoRestSerializer<GetThreadRequest> serializer =
                            ProtoRestSerializer.create();
                        serializer.putPathParam(fields, "name", request.getName());
                        return fields;
                      })
                  .setQueryParamsExtractor(
                      request -> {
                        Map<String, List<String>> fields = new HashMap<>();
                        ProtoRestSerializer<GetThreadRequest> serializer =
                            ProtoRestSerializer.create();
                        serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                        return fields;
                      })
                  .setRequestBodyExtractor(request -> null)
                  .build())
          .setResponseParser(
              ProtoMessageResponseParser.<Thread>newBuilder()
                  .setDefaultInstance(Thread.getDefaultInstance())
                  .setDefaultTypeRegistry(typeRegistry)
                  .build())
          .build();

  private static final ApiMethodDescriptor<UpdateThreadRequest, Thread>
      updateThreadMethodDescriptor =
          ApiMethodDescriptor.<UpdateThreadRequest, Thread>newBuilder()
              .setFullMethodName("google.chat.v1.ChatService/UpdateThread")
              .setHttpMethod("PATCH")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<UpdateThreadRequest>newBuilder()
                      .setPath(
                          "/v1/{thread.name=spaces/*/threads/*}",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<UpdateThreadRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(
                                fields, "thread.name", request.getThread().getName());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<UpdateThreadRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "updateMask", request.getUpdateMask());
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(
                          request ->
                              ProtoRestSerializer.create()
                                  .toBody("thread", request.getThread(), true))
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<Thread>newBuilder()
                      .setDefaultInstance(Thread.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<ListThreadsRequest, ListThreadsResponse>
      listThreadsMethodDescriptor =
          ApiMethodDescriptor.<ListThreadsRequest, ListThreadsResponse>newBuilder()
              .setFullMethodName("google.chat.v1.ChatService/ListThreads")
              .setHttpMethod("GET")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<ListThreadsRequest>newBuilder()
                      .setPath(
                          "/v1/{parent=spaces/*}/threads",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<ListThreadsRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "parent", request.getParent());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<ListThreadsRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "pageSize", request.getPageSize());
                            serializer.putQueryParam(fields, "pageToken", request.getPageToken());
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(request -> null)
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<ListThreadsResponse>newBuilder()
                      .setDefaultInstance(ListThreadsResponse.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<GetAvailabilityRequest, Availability>
      getAvailabilityMethodDescriptor =
          ApiMethodDescriptor.<GetAvailabilityRequest, Availability>newBuilder()
              .setFullMethodName("google.chat.v1.ChatService/GetAvailability")
              .setHttpMethod("GET")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<GetAvailabilityRequest>newBuilder()
                      .setPath(
                          "/v1/{name=users/*/availability}",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<GetAvailabilityRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "name", request.getName());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<GetAvailabilityRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(request -> null)
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<Availability>newBuilder()
                      .setDefaultInstance(Availability.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<MarkAsActiveRequest, Availability>
      markAsActiveMethodDescriptor =
          ApiMethodDescriptor.<MarkAsActiveRequest, Availability>newBuilder()
              .setFullMethodName("google.chat.v1.ChatService/MarkAsActive")
              .setHttpMethod("POST")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<MarkAsActiveRequest>newBuilder()
                      .setPath(
                          "/v1/{name=users/*/availability}:markAsActive",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<MarkAsActiveRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "name", request.getName());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<MarkAsActiveRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(
                          request ->
                              ProtoRestSerializer.create()
                                  .toBody("*", request.toBuilder().clearName().build(), true))
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<Availability>newBuilder()
                      .setDefaultInstance(Availability.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<MarkAsAwayRequest, Availability>
      markAsAwayMethodDescriptor =
          ApiMethodDescriptor.<MarkAsAwayRequest, Availability>newBuilder()
              .setFullMethodName("google.chat.v1.ChatService/MarkAsAway")
              .setHttpMethod("POST")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<MarkAsAwayRequest>newBuilder()
                      .setPath(
                          "/v1/{name=users/*/availability}:markAsAway",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<MarkAsAwayRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "name", request.getName());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<MarkAsAwayRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(
                          request ->
                              ProtoRestSerializer.create()
                                  .toBody("*", request.toBuilder().clearName().build(), true))
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<Availability>newBuilder()
                      .setDefaultInstance(Availability.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<MarkAsDoNotDisturbRequest, Availability>
      markAsDoNotDisturbMethodDescriptor =
          ApiMethodDescriptor.<MarkAsDoNotDisturbRequest, Availability>newBuilder()
              .setFullMethodName("google.chat.v1.ChatService/MarkAsDoNotDisturb")
              .setHttpMethod("POST")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<MarkAsDoNotDisturbRequest>newBuilder()
                      .setPath(
                          "/v1/{name=users/*/availability}:markAsDoNotDisturb",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<MarkAsDoNotDisturbRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "name", request.getName());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<MarkAsDoNotDisturbRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(
                          request ->
                              ProtoRestSerializer.create()
                                  .toBody("*", request.toBuilder().clearName().build(), true))
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<Availability>newBuilder()
                      .setDefaultInstance(Availability.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<UpdateAvailabilityRequest, Availability>
      updateAvailabilityMethodDescriptor =
          ApiMethodDescriptor.<UpdateAvailabilityRequest, Availability>newBuilder()
              .setFullMethodName("google.chat.v1.ChatService/UpdateAvailability")
              .setHttpMethod("PATCH")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<UpdateAvailabilityRequest>newBuilder()
                      .setPath(
                          "/v1/{availability.name=users/*/availability}",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<UpdateAvailabilityRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(
                                fields, "availability.name", request.getAvailability().getName());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<UpdateAvailabilityRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "updateMask", request.getUpdateMask());
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(
                          request ->
                              ProtoRestSerializer.create()
                                  .toBody("availability", request.getAvailability(), true))
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<Availability>newBuilder()
                      .setDefaultInstance(Availability.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<GetSpaceEventRequest, SpaceEvent>
      getSpaceEventMethodDescriptor =
          ApiMethodDescriptor.<GetSpaceEventRequest, SpaceEvent>newBuilder()
              .setFullMethodName("google.chat.v1.ChatService/GetSpaceEvent")
              .setHttpMethod("GET")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<GetSpaceEventRequest>newBuilder()
                      .setPath(
                          "/v1/{name=spaces/*/spaceEvents/*}",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<GetSpaceEventRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "name", request.getName());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<GetSpaceEventRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(request -> null)
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<SpaceEvent>newBuilder()
                      .setDefaultInstance(SpaceEvent.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<ListSpaceEventsRequest, ListSpaceEventsResponse>
      listSpaceEventsMethodDescriptor =
          ApiMethodDescriptor.<ListSpaceEventsRequest, ListSpaceEventsResponse>newBuilder()
              .setFullMethodName("google.chat.v1.ChatService/ListSpaceEvents")
              .setHttpMethod("GET")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<ListSpaceEventsRequest>newBuilder()
                      .setPath(
                          "/v1/{parent=spaces/*}/spaceEvents",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<ListSpaceEventsRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "parent", request.getParent());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<ListSpaceEventsRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "filter", request.getFilter());
                            serializer.putQueryParam(fields, "pageSize", request.getPageSize());
                            serializer.putQueryParam(fields, "pageToken", request.getPageToken());
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(request -> null)
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<ListSpaceEventsResponse>newBuilder()
                      .setDefaultInstance(ListSpaceEventsResponse.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<
          GetSpaceNotificationSettingRequest, SpaceNotificationSetting>
      getSpaceNotificationSettingMethodDescriptor =
          ApiMethodDescriptor
              .<GetSpaceNotificationSettingRequest, SpaceNotificationSetting>newBuilder()
              .setFullMethodName("google.chat.v1.ChatService/GetSpaceNotificationSetting")
              .setHttpMethod("GET")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<GetSpaceNotificationSettingRequest>newBuilder()
                      .setPath(
                          "/v1/{name=users/*/spaces/*/spaceNotificationSetting}",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<GetSpaceNotificationSettingRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "name", request.getName());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<GetSpaceNotificationSettingRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(request -> null)
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<SpaceNotificationSetting>newBuilder()
                      .setDefaultInstance(SpaceNotificationSetting.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<
          UpdateSpaceNotificationSettingRequest, SpaceNotificationSetting>
      updateSpaceNotificationSettingMethodDescriptor =
          ApiMethodDescriptor
              .<UpdateSpaceNotificationSettingRequest, SpaceNotificationSetting>newBuilder()
              .setFullMethodName("google.chat.v1.ChatService/UpdateSpaceNotificationSetting")
              .setHttpMethod("PATCH")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<UpdateSpaceNotificationSettingRequest>newBuilder()
                      .setPath(
                          "/v1/{spaceNotificationSetting.name=users/*/spaces/*/spaceNotificationSetting}",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<UpdateSpaceNotificationSettingRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(
                                fields,
                                "spaceNotificationSetting.name",
                                request.getSpaceNotificationSetting().getName());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<UpdateSpaceNotificationSettingRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "updateMask", request.getUpdateMask());
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(
                          request ->
                              ProtoRestSerializer.create()
                                  .toBody(
                                      "spaceNotificationSetting",
                                      request.getSpaceNotificationSetting(),
                                      true))
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<SpaceNotificationSetting>newBuilder()
                      .setDefaultInstance(SpaceNotificationSetting.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<CreateSectionRequest, Section>
      createSectionMethodDescriptor =
          ApiMethodDescriptor.<CreateSectionRequest, Section>newBuilder()
              .setFullMethodName("google.chat.v1.ChatService/CreateSection")
              .setHttpMethod("POST")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<CreateSectionRequest>newBuilder()
                      .setPath(
                          "/v1/{parent=users/*}/sections",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<CreateSectionRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "parent", request.getParent());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<CreateSectionRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(
                          request ->
                              ProtoRestSerializer.create()
                                  .toBody("section", request.getSection(), true))
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<Section>newBuilder()
                      .setDefaultInstance(Section.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<DeleteSectionRequest, Empty>
      deleteSectionMethodDescriptor =
          ApiMethodDescriptor.<DeleteSectionRequest, Empty>newBuilder()
              .setFullMethodName("google.chat.v1.ChatService/DeleteSection")
              .setHttpMethod("DELETE")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<DeleteSectionRequest>newBuilder()
                      .setPath(
                          "/v1/{name=users/*/sections/*}",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<DeleteSectionRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "name", request.getName());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<DeleteSectionRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(request -> null)
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<Empty>newBuilder()
                      .setDefaultInstance(Empty.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<UpdateSectionRequest, Section>
      updateSectionMethodDescriptor =
          ApiMethodDescriptor.<UpdateSectionRequest, Section>newBuilder()
              .setFullMethodName("google.chat.v1.ChatService/UpdateSection")
              .setHttpMethod("PATCH")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<UpdateSectionRequest>newBuilder()
                      .setPath(
                          "/v1/{section.name=users/*/sections/*}",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<UpdateSectionRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(
                                fields, "section.name", request.getSection().getName());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<UpdateSectionRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "updateMask", request.getUpdateMask());
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(
                          request ->
                              ProtoRestSerializer.create()
                                  .toBody("section", request.getSection(), true))
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<Section>newBuilder()
                      .setDefaultInstance(Section.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<ListSectionsRequest, ListSectionsResponse>
      listSectionsMethodDescriptor =
          ApiMethodDescriptor.<ListSectionsRequest, ListSectionsResponse>newBuilder()
              .setFullMethodName("google.chat.v1.ChatService/ListSections")
              .setHttpMethod("GET")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<ListSectionsRequest>newBuilder()
                      .setPath(
                          "/v1/{parent=users/*}/sections",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<ListSectionsRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "parent", request.getParent());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<ListSectionsRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "pageSize", request.getPageSize());
                            serializer.putQueryParam(fields, "pageToken", request.getPageToken());
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(request -> null)
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<ListSectionsResponse>newBuilder()
                      .setDefaultInstance(ListSectionsResponse.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<PositionSectionRequest, PositionSectionResponse>
      positionSectionMethodDescriptor =
          ApiMethodDescriptor.<PositionSectionRequest, PositionSectionResponse>newBuilder()
              .setFullMethodName("google.chat.v1.ChatService/PositionSection")
              .setHttpMethod("POST")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<PositionSectionRequest>newBuilder()
                      .setPath(
                          "/v1/{name=users/*/sections/*}:position",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<PositionSectionRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "name", request.getName());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<PositionSectionRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(
                          request ->
                              ProtoRestSerializer.create()
                                  .toBody("*", request.toBuilder().clearName().build(), true))
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<PositionSectionResponse>newBuilder()
                      .setDefaultInstance(PositionSectionResponse.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<ListSectionItemsRequest, ListSectionItemsResponse>
      listSectionItemsMethodDescriptor =
          ApiMethodDescriptor.<ListSectionItemsRequest, ListSectionItemsResponse>newBuilder()
              .setFullMethodName("google.chat.v1.ChatService/ListSectionItems")
              .setHttpMethod("GET")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<ListSectionItemsRequest>newBuilder()
                      .setPath(
                          "/v1/{parent=users/*/sections/*}/items",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<ListSectionItemsRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "parent", request.getParent());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<ListSectionItemsRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "filter", request.getFilter());
                            serializer.putQueryParam(fields, "pageSize", request.getPageSize());
                            serializer.putQueryParam(fields, "pageToken", request.getPageToken());
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(request -> null)
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<ListSectionItemsResponse>newBuilder()
                      .setDefaultInstance(ListSectionItemsResponse.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<MoveSectionItemRequest, MoveSectionItemResponse>
      moveSectionItemMethodDescriptor =
          ApiMethodDescriptor.<MoveSectionItemRequest, MoveSectionItemResponse>newBuilder()
              .setFullMethodName("google.chat.v1.ChatService/MoveSectionItem")
              .setHttpMethod("POST")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<MoveSectionItemRequest>newBuilder()
                      .setPath(
                          "/v1/{name=users/*/sections/*/items/*}:move",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<MoveSectionItemRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "name", request.getName());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<MoveSectionItemRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(
                          request ->
                              ProtoRestSerializer.create()
                                  .toBody("*", request.toBuilder().clearName().build(), true))
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<MoveSectionItemResponse>newBuilder()
                      .setDefaultInstance(MoveSectionItemResponse.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<ReplaceMessageCardsRequest, ReplaceMessageCardsResponse>
      replaceMessageCardsMethodDescriptor =
          ApiMethodDescriptor.<ReplaceMessageCardsRequest, ReplaceMessageCardsResponse>newBuilder()
              .setFullMethodName("google.chat.v1.ChatService/ReplaceMessageCards")
              .setHttpMethod("POST")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<ReplaceMessageCardsRequest>newBuilder()
                      .setPath(
                          "/v1/{name=spaces/*/messages/*}:replaceCards",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<ReplaceMessageCardsRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "name", request.getName());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<ReplaceMessageCardsRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(
                          request ->
                              ProtoRestSerializer.create()
                                  .toBody("*", request.toBuilder().clearName().build(), true))
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<ReplaceMessageCardsResponse>newBuilder()
                      .setDefaultInstance(ReplaceMessageCardsResponse.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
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
  private final HttpJsonStubCallableFactory callableFactory;

  public static final HttpJsonChatServiceStub create(ChatServiceStubSettings settings)
      throws IOException {
    return new HttpJsonChatServiceStub(settings, ClientContext.create(settings));
  }

  public static final HttpJsonChatServiceStub create(ClientContext clientContext)
      throws IOException {
    return new HttpJsonChatServiceStub(
        ChatServiceStubSettings.newHttpJsonBuilder().build(), clientContext);
  }

  public static final HttpJsonChatServiceStub create(
      ClientContext clientContext, HttpJsonStubCallableFactory callableFactory) throws IOException {
    return new HttpJsonChatServiceStub(
        ChatServiceStubSettings.newHttpJsonBuilder().build(), clientContext, callableFactory);
  }

  /**
   * Constructs an instance of HttpJsonChatServiceStub, using the given settings. This is protected
   * so that it is easy to make a subclass, but otherwise, the static factory methods should be
   * preferred.
   */
  protected HttpJsonChatServiceStub(ChatServiceStubSettings settings, ClientContext clientContext)
      throws IOException {
    this(settings, clientContext, new HttpJsonChatServiceCallableFactory());
  }

  /**
   * Constructs an instance of HttpJsonChatServiceStub, using the given settings. This is protected
   * so that it is easy to make a subclass, but otherwise, the static factory methods should be
   * preferred.
   */
  protected HttpJsonChatServiceStub(
      ChatServiceStubSettings settings,
      ClientContext clientContext,
      HttpJsonStubCallableFactory callableFactory)
      throws IOException {
    this.callableFactory = callableFactory;

    HttpJsonCallSettings<CreateMessageRequest, Message> createMessageTransportSettings =
        HttpJsonCallSettings.<CreateMessageRequest, Message>newBuilder()
            .setMethodDescriptor(createMessageMethodDescriptor)
            .setTypeRegistry(typeRegistry)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  builder.add("parent", String.valueOf(request.getParent()));
                  return builder.build();
                })
            .setResourceNameExtractor(request -> request.getParent())
            .build();
    HttpJsonCallSettings<ListMessagesRequest, ListMessagesResponse> listMessagesTransportSettings =
        HttpJsonCallSettings.<ListMessagesRequest, ListMessagesResponse>newBuilder()
            .setMethodDescriptor(listMessagesMethodDescriptor)
            .setTypeRegistry(typeRegistry)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  builder.add("parent", String.valueOf(request.getParent()));
                  return builder.build();
                })
            .setResourceNameExtractor(request -> request.getParent())
            .build();
    HttpJsonCallSettings<ListMembershipsRequest, ListMembershipsResponse>
        listMembershipsTransportSettings =
            HttpJsonCallSettings.<ListMembershipsRequest, ListMembershipsResponse>newBuilder()
                .setMethodDescriptor(listMembershipsMethodDescriptor)
                .setTypeRegistry(typeRegistry)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("parent", String.valueOf(request.getParent()));
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getParent())
                .build();
    HttpJsonCallSettings<GetMembershipRequest, Membership> getMembershipTransportSettings =
        HttpJsonCallSettings.<GetMembershipRequest, Membership>newBuilder()
            .setMethodDescriptor(getMembershipMethodDescriptor)
            .setTypeRegistry(typeRegistry)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  builder.add("name", String.valueOf(request.getName()));
                  return builder.build();
                })
            .setResourceNameExtractor(request -> request.getName())
            .build();
    HttpJsonCallSettings<GetMessageRequest, Message> getMessageTransportSettings =
        HttpJsonCallSettings.<GetMessageRequest, Message>newBuilder()
            .setMethodDescriptor(getMessageMethodDescriptor)
            .setTypeRegistry(typeRegistry)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  builder.add("name", String.valueOf(request.getName()));
                  return builder.build();
                })
            .setResourceNameExtractor(request -> request.getName())
            .build();
    HttpJsonCallSettings<UpdateMessageRequest, Message> updateMessageTransportSettings =
        HttpJsonCallSettings.<UpdateMessageRequest, Message>newBuilder()
            .setMethodDescriptor(updateMessageMethodDescriptor)
            .setTypeRegistry(typeRegistry)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  builder.add("message.name", String.valueOf(request.getMessage().getName()));
                  return builder.build();
                })
            .build();
    HttpJsonCallSettings<DeleteMessageRequest, Empty> deleteMessageTransportSettings =
        HttpJsonCallSettings.<DeleteMessageRequest, Empty>newBuilder()
            .setMethodDescriptor(deleteMessageMethodDescriptor)
            .setTypeRegistry(typeRegistry)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  builder.add("name", String.valueOf(request.getName()));
                  return builder.build();
                })
            .setResourceNameExtractor(request -> request.getName())
            .build();
    HttpJsonCallSettings<SearchMessagesRequest, SearchMessagesResponse>
        searchMessagesTransportSettings =
            HttpJsonCallSettings.<SearchMessagesRequest, SearchMessagesResponse>newBuilder()
                .setMethodDescriptor(searchMessagesMethodDescriptor)
                .setTypeRegistry(typeRegistry)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("parent", String.valueOf(request.getParent()));
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getParent())
                .build();
    HttpJsonCallSettings<CreateStreamMessageRequest, StreamMessage>
        createStreamMessageTransportSettings =
            HttpJsonCallSettings.<CreateStreamMessageRequest, StreamMessage>newBuilder()
                .setMethodDescriptor(createStreamMessageMethodDescriptor)
                .setTypeRegistry(typeRegistry)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("parent", String.valueOf(request.getParent()));
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getParent())
                .build();
    HttpJsonCallSettings<AppendStreamMessageContentRequest, StreamMessage>
        appendStreamMessageContentTransportSettings =
            HttpJsonCallSettings.<AppendStreamMessageContentRequest, StreamMessage>newBuilder()
                .setMethodDescriptor(appendStreamMessageContentMethodDescriptor)
                .setTypeRegistry(typeRegistry)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("name", String.valueOf(request.getName()));
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getName())
                .build();
    HttpJsonCallSettings<UpdateStreamMessageRequest, StreamMessage>
        updateStreamMessageTransportSettings =
            HttpJsonCallSettings.<UpdateStreamMessageRequest, StreamMessage>newBuilder()
                .setMethodDescriptor(updateStreamMessageMethodDescriptor)
                .setTypeRegistry(typeRegistry)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add(
                          "stream_message.name",
                          String.valueOf(request.getStreamMessage().getName()));
                      return builder.build();
                    })
                .build();
    HttpJsonCallSettings<CommitStreamMessageRequest, CommitStreamMessageResponse>
        commitStreamMessageTransportSettings =
            HttpJsonCallSettings
                .<CommitStreamMessageRequest, CommitStreamMessageResponse>newBuilder()
                .setMethodDescriptor(commitStreamMessageMethodDescriptor)
                .setTypeRegistry(typeRegistry)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("name", String.valueOf(request.getName()));
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getName())
                .build();
    HttpJsonCallSettings<DeleteStreamMessageRequest, Empty> deleteStreamMessageTransportSettings =
        HttpJsonCallSettings.<DeleteStreamMessageRequest, Empty>newBuilder()
            .setMethodDescriptor(deleteStreamMessageMethodDescriptor)
            .setTypeRegistry(typeRegistry)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  builder.add("name", String.valueOf(request.getName()));
                  return builder.build();
                })
            .setResourceNameExtractor(request -> request.getName())
            .build();
    HttpJsonCallSettings<GetAttachmentRequest, Attachment> getAttachmentTransportSettings =
        HttpJsonCallSettings.<GetAttachmentRequest, Attachment>newBuilder()
            .setMethodDescriptor(getAttachmentMethodDescriptor)
            .setTypeRegistry(typeRegistry)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  builder.add("name", String.valueOf(request.getName()));
                  return builder.build();
                })
            .setResourceNameExtractor(request -> request.getName())
            .build();
    HttpJsonCallSettings<UploadAttachmentRequest, UploadAttachmentResponse>
        uploadAttachmentTransportSettings =
            HttpJsonCallSettings.<UploadAttachmentRequest, UploadAttachmentResponse>newBuilder()
                .setMethodDescriptor(uploadAttachmentMethodDescriptor)
                .setTypeRegistry(typeRegistry)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("parent", String.valueOf(request.getParent()));
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getParent())
                .build();
    HttpJsonCallSettings<ListSpacesRequest, ListSpacesResponse> listSpacesTransportSettings =
        HttpJsonCallSettings.<ListSpacesRequest, ListSpacesResponse>newBuilder()
            .setMethodDescriptor(listSpacesMethodDescriptor)
            .setTypeRegistry(typeRegistry)
            .build();
    HttpJsonCallSettings<SearchSpacesRequest, SearchSpacesResponse> searchSpacesTransportSettings =
        HttpJsonCallSettings.<SearchSpacesRequest, SearchSpacesResponse>newBuilder()
            .setMethodDescriptor(searchSpacesMethodDescriptor)
            .setTypeRegistry(typeRegistry)
            .build();
    HttpJsonCallSettings<GetSpaceRequest, Space> getSpaceTransportSettings =
        HttpJsonCallSettings.<GetSpaceRequest, Space>newBuilder()
            .setMethodDescriptor(getSpaceMethodDescriptor)
            .setTypeRegistry(typeRegistry)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  builder.add("name", String.valueOf(request.getName()));
                  return builder.build();
                })
            .setResourceNameExtractor(request -> request.getName())
            .build();
    HttpJsonCallSettings<CreateSpaceRequest, Space> createSpaceTransportSettings =
        HttpJsonCallSettings.<CreateSpaceRequest, Space>newBuilder()
            .setMethodDescriptor(createSpaceMethodDescriptor)
            .setTypeRegistry(typeRegistry)
            .build();
    HttpJsonCallSettings<SetUpSpaceRequest, Space> setUpSpaceTransportSettings =
        HttpJsonCallSettings.<SetUpSpaceRequest, Space>newBuilder()
            .setMethodDescriptor(setUpSpaceMethodDescriptor)
            .setTypeRegistry(typeRegistry)
            .build();
    HttpJsonCallSettings<UpdateSpaceRequest, Space> updateSpaceTransportSettings =
        HttpJsonCallSettings.<UpdateSpaceRequest, Space>newBuilder()
            .setMethodDescriptor(updateSpaceMethodDescriptor)
            .setTypeRegistry(typeRegistry)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  builder.add("space.name", String.valueOf(request.getSpace().getName()));
                  return builder.build();
                })
            .build();
    HttpJsonCallSettings<DeleteSpaceRequest, Empty> deleteSpaceTransportSettings =
        HttpJsonCallSettings.<DeleteSpaceRequest, Empty>newBuilder()
            .setMethodDescriptor(deleteSpaceMethodDescriptor)
            .setTypeRegistry(typeRegistry)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  builder.add("name", String.valueOf(request.getName()));
                  return builder.build();
                })
            .setResourceNameExtractor(request -> request.getName())
            .build();
    HttpJsonCallSettings<CompleteImportSpaceRequest, CompleteImportSpaceResponse>
        completeImportSpaceTransportSettings =
            HttpJsonCallSettings
                .<CompleteImportSpaceRequest, CompleteImportSpaceResponse>newBuilder()
                .setMethodDescriptor(completeImportSpaceMethodDescriptor)
                .setTypeRegistry(typeRegistry)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("name", String.valueOf(request.getName()));
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getName())
                .build();
    HttpJsonCallSettings<FindDirectMessageRequest, Space> findDirectMessageTransportSettings =
        HttpJsonCallSettings.<FindDirectMessageRequest, Space>newBuilder()
            .setMethodDescriptor(findDirectMessageMethodDescriptor)
            .setTypeRegistry(typeRegistry)
            .build();
    HttpJsonCallSettings<FindGroupChatsRequest, FindGroupChatsResponse>
        findGroupChatsTransportSettings =
            HttpJsonCallSettings.<FindGroupChatsRequest, FindGroupChatsResponse>newBuilder()
                .setMethodDescriptor(findGroupChatsMethodDescriptor)
                .setTypeRegistry(typeRegistry)
                .build();
    HttpJsonCallSettings<CreateMembershipRequest, Membership> createMembershipTransportSettings =
        HttpJsonCallSettings.<CreateMembershipRequest, Membership>newBuilder()
            .setMethodDescriptor(createMembershipMethodDescriptor)
            .setTypeRegistry(typeRegistry)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  builder.add("parent", String.valueOf(request.getParent()));
                  return builder.build();
                })
            .setResourceNameExtractor(request -> request.getParent())
            .build();
    HttpJsonCallSettings<UpdateMembershipRequest, Membership> updateMembershipTransportSettings =
        HttpJsonCallSettings.<UpdateMembershipRequest, Membership>newBuilder()
            .setMethodDescriptor(updateMembershipMethodDescriptor)
            .setTypeRegistry(typeRegistry)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  builder.add("membership.name", String.valueOf(request.getMembership().getName()));
                  return builder.build();
                })
            .build();
    HttpJsonCallSettings<DeleteMembershipRequest, Membership> deleteMembershipTransportSettings =
        HttpJsonCallSettings.<DeleteMembershipRequest, Membership>newBuilder()
            .setMethodDescriptor(deleteMembershipMethodDescriptor)
            .setTypeRegistry(typeRegistry)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  builder.add("name", String.valueOf(request.getName()));
                  return builder.build();
                })
            .setResourceNameExtractor(request -> request.getName())
            .build();
    HttpJsonCallSettings<CreateReactionRequest, Reaction> createReactionTransportSettings =
        HttpJsonCallSettings.<CreateReactionRequest, Reaction>newBuilder()
            .setMethodDescriptor(createReactionMethodDescriptor)
            .setTypeRegistry(typeRegistry)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  builder.add("parent", String.valueOf(request.getParent()));
                  return builder.build();
                })
            .setResourceNameExtractor(request -> request.getParent())
            .build();
    HttpJsonCallSettings<ListReactionsRequest, ListReactionsResponse>
        listReactionsTransportSettings =
            HttpJsonCallSettings.<ListReactionsRequest, ListReactionsResponse>newBuilder()
                .setMethodDescriptor(listReactionsMethodDescriptor)
                .setTypeRegistry(typeRegistry)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("parent", String.valueOf(request.getParent()));
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getParent())
                .build();
    HttpJsonCallSettings<DeleteReactionRequest, Empty> deleteReactionTransportSettings =
        HttpJsonCallSettings.<DeleteReactionRequest, Empty>newBuilder()
            .setMethodDescriptor(deleteReactionMethodDescriptor)
            .setTypeRegistry(typeRegistry)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  builder.add("name", String.valueOf(request.getName()));
                  return builder.build();
                })
            .setResourceNameExtractor(request -> request.getName())
            .build();
    HttpJsonCallSettings<ListMessagePinsRequest, ListMessagePinsResponse>
        listMessagePinsTransportSettings =
            HttpJsonCallSettings.<ListMessagePinsRequest, ListMessagePinsResponse>newBuilder()
                .setMethodDescriptor(listMessagePinsMethodDescriptor)
                .setTypeRegistry(typeRegistry)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("parent", String.valueOf(request.getParent()));
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getParent())
                .build();
    HttpJsonCallSettings<CreateMessagePinRequest, MessagePin> createMessagePinTransportSettings =
        HttpJsonCallSettings.<CreateMessagePinRequest, MessagePin>newBuilder()
            .setMethodDescriptor(createMessagePinMethodDescriptor)
            .setTypeRegistry(typeRegistry)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  builder.add("parent", String.valueOf(request.getParent()));
                  return builder.build();
                })
            .setResourceNameExtractor(request -> request.getParent())
            .build();
    HttpJsonCallSettings<DeleteMessagePinRequest, Empty> deleteMessagePinTransportSettings =
        HttpJsonCallSettings.<DeleteMessagePinRequest, Empty>newBuilder()
            .setMethodDescriptor(deleteMessagePinMethodDescriptor)
            .setTypeRegistry(typeRegistry)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  builder.add("name", String.valueOf(request.getName()));
                  return builder.build();
                })
            .setResourceNameExtractor(request -> request.getName())
            .build();
    HttpJsonCallSettings<CreateCustomEmojiRequest, CustomEmoji> createCustomEmojiTransportSettings =
        HttpJsonCallSettings.<CreateCustomEmojiRequest, CustomEmoji>newBuilder()
            .setMethodDescriptor(createCustomEmojiMethodDescriptor)
            .setTypeRegistry(typeRegistry)
            .build();
    HttpJsonCallSettings<GetCustomEmojiRequest, CustomEmoji> getCustomEmojiTransportSettings =
        HttpJsonCallSettings.<GetCustomEmojiRequest, CustomEmoji>newBuilder()
            .setMethodDescriptor(getCustomEmojiMethodDescriptor)
            .setTypeRegistry(typeRegistry)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  builder.add("name", String.valueOf(request.getName()));
                  return builder.build();
                })
            .setResourceNameExtractor(request -> request.getName())
            .build();
    HttpJsonCallSettings<ListCustomEmojisRequest, ListCustomEmojisResponse>
        listCustomEmojisTransportSettings =
            HttpJsonCallSettings.<ListCustomEmojisRequest, ListCustomEmojisResponse>newBuilder()
                .setMethodDescriptor(listCustomEmojisMethodDescriptor)
                .setTypeRegistry(typeRegistry)
                .build();
    HttpJsonCallSettings<DeleteCustomEmojiRequest, Empty> deleteCustomEmojiTransportSettings =
        HttpJsonCallSettings.<DeleteCustomEmojiRequest, Empty>newBuilder()
            .setMethodDescriptor(deleteCustomEmojiMethodDescriptor)
            .setTypeRegistry(typeRegistry)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  builder.add("name", String.valueOf(request.getName()));
                  return builder.build();
                })
            .setResourceNameExtractor(request -> request.getName())
            .build();
    HttpJsonCallSettings<GetSpaceReadStateRequest, SpaceReadState>
        getSpaceReadStateTransportSettings =
            HttpJsonCallSettings.<GetSpaceReadStateRequest, SpaceReadState>newBuilder()
                .setMethodDescriptor(getSpaceReadStateMethodDescriptor)
                .setTypeRegistry(typeRegistry)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("name", String.valueOf(request.getName()));
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getName())
                .build();
    HttpJsonCallSettings<UpdateSpaceReadStateRequest, SpaceReadState>
        updateSpaceReadStateTransportSettings =
            HttpJsonCallSettings.<UpdateSpaceReadStateRequest, SpaceReadState>newBuilder()
                .setMethodDescriptor(updateSpaceReadStateMethodDescriptor)
                .setTypeRegistry(typeRegistry)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add(
                          "space_read_state.name",
                          String.valueOf(request.getSpaceReadState().getName()));
                      return builder.build();
                    })
                .build();
    HttpJsonCallSettings<UpdateThreadReadStateRequest, ThreadReadState>
        updateThreadReadStateTransportSettings =
            HttpJsonCallSettings.<UpdateThreadReadStateRequest, ThreadReadState>newBuilder()
                .setMethodDescriptor(updateThreadReadStateMethodDescriptor)
                .setTypeRegistry(typeRegistry)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add(
                          "thread_read_state.name",
                          String.valueOf(request.getThreadReadState().getName()));
                      return builder.build();
                    })
                .build();
    HttpJsonCallSettings<GetThreadReadStateRequest, ThreadReadState>
        getThreadReadStateTransportSettings =
            HttpJsonCallSettings.<GetThreadReadStateRequest, ThreadReadState>newBuilder()
                .setMethodDescriptor(getThreadReadStateMethodDescriptor)
                .setTypeRegistry(typeRegistry)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("name", String.valueOf(request.getName()));
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getName())
                .build();
    HttpJsonCallSettings<GetThreadRequest, Thread> getThreadTransportSettings =
        HttpJsonCallSettings.<GetThreadRequest, Thread>newBuilder()
            .setMethodDescriptor(getThreadMethodDescriptor)
            .setTypeRegistry(typeRegistry)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  builder.add("name", String.valueOf(request.getName()));
                  return builder.build();
                })
            .setResourceNameExtractor(request -> request.getName())
            .build();
    HttpJsonCallSettings<UpdateThreadRequest, Thread> updateThreadTransportSettings =
        HttpJsonCallSettings.<UpdateThreadRequest, Thread>newBuilder()
            .setMethodDescriptor(updateThreadMethodDescriptor)
            .setTypeRegistry(typeRegistry)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  builder.add("thread.name", String.valueOf(request.getThread().getName()));
                  return builder.build();
                })
            .build();
    HttpJsonCallSettings<ListThreadsRequest, ListThreadsResponse> listThreadsTransportSettings =
        HttpJsonCallSettings.<ListThreadsRequest, ListThreadsResponse>newBuilder()
            .setMethodDescriptor(listThreadsMethodDescriptor)
            .setTypeRegistry(typeRegistry)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  builder.add("parent", String.valueOf(request.getParent()));
                  return builder.build();
                })
            .setResourceNameExtractor(request -> request.getParent())
            .build();
    HttpJsonCallSettings<GetAvailabilityRequest, Availability> getAvailabilityTransportSettings =
        HttpJsonCallSettings.<GetAvailabilityRequest, Availability>newBuilder()
            .setMethodDescriptor(getAvailabilityMethodDescriptor)
            .setTypeRegistry(typeRegistry)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  builder.add("name", String.valueOf(request.getName()));
                  return builder.build();
                })
            .setResourceNameExtractor(request -> request.getName())
            .build();
    HttpJsonCallSettings<MarkAsActiveRequest, Availability> markAsActiveTransportSettings =
        HttpJsonCallSettings.<MarkAsActiveRequest, Availability>newBuilder()
            .setMethodDescriptor(markAsActiveMethodDescriptor)
            .setTypeRegistry(typeRegistry)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  builder.add("name", String.valueOf(request.getName()));
                  return builder.build();
                })
            .setResourceNameExtractor(request -> request.getName())
            .build();
    HttpJsonCallSettings<MarkAsAwayRequest, Availability> markAsAwayTransportSettings =
        HttpJsonCallSettings.<MarkAsAwayRequest, Availability>newBuilder()
            .setMethodDescriptor(markAsAwayMethodDescriptor)
            .setTypeRegistry(typeRegistry)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  builder.add("name", String.valueOf(request.getName()));
                  return builder.build();
                })
            .setResourceNameExtractor(request -> request.getName())
            .build();
    HttpJsonCallSettings<MarkAsDoNotDisturbRequest, Availability>
        markAsDoNotDisturbTransportSettings =
            HttpJsonCallSettings.<MarkAsDoNotDisturbRequest, Availability>newBuilder()
                .setMethodDescriptor(markAsDoNotDisturbMethodDescriptor)
                .setTypeRegistry(typeRegistry)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("name", String.valueOf(request.getName()));
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getName())
                .build();
    HttpJsonCallSettings<UpdateAvailabilityRequest, Availability>
        updateAvailabilityTransportSettings =
            HttpJsonCallSettings.<UpdateAvailabilityRequest, Availability>newBuilder()
                .setMethodDescriptor(updateAvailabilityMethodDescriptor)
                .setTypeRegistry(typeRegistry)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add(
                          "availability.name", String.valueOf(request.getAvailability().getName()));
                      return builder.build();
                    })
                .build();
    HttpJsonCallSettings<GetSpaceEventRequest, SpaceEvent> getSpaceEventTransportSettings =
        HttpJsonCallSettings.<GetSpaceEventRequest, SpaceEvent>newBuilder()
            .setMethodDescriptor(getSpaceEventMethodDescriptor)
            .setTypeRegistry(typeRegistry)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  builder.add("name", String.valueOf(request.getName()));
                  return builder.build();
                })
            .setResourceNameExtractor(request -> request.getName())
            .build();
    HttpJsonCallSettings<ListSpaceEventsRequest, ListSpaceEventsResponse>
        listSpaceEventsTransportSettings =
            HttpJsonCallSettings.<ListSpaceEventsRequest, ListSpaceEventsResponse>newBuilder()
                .setMethodDescriptor(listSpaceEventsMethodDescriptor)
                .setTypeRegistry(typeRegistry)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("parent", String.valueOf(request.getParent()));
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getParent())
                .build();
    HttpJsonCallSettings<GetSpaceNotificationSettingRequest, SpaceNotificationSetting>
        getSpaceNotificationSettingTransportSettings =
            HttpJsonCallSettings
                .<GetSpaceNotificationSettingRequest, SpaceNotificationSetting>newBuilder()
                .setMethodDescriptor(getSpaceNotificationSettingMethodDescriptor)
                .setTypeRegistry(typeRegistry)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("name", String.valueOf(request.getName()));
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getName())
                .build();
    HttpJsonCallSettings<UpdateSpaceNotificationSettingRequest, SpaceNotificationSetting>
        updateSpaceNotificationSettingTransportSettings =
            HttpJsonCallSettings
                .<UpdateSpaceNotificationSettingRequest, SpaceNotificationSetting>newBuilder()
                .setMethodDescriptor(updateSpaceNotificationSettingMethodDescriptor)
                .setTypeRegistry(typeRegistry)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add(
                          "space_notification_setting.name",
                          String.valueOf(request.getSpaceNotificationSetting().getName()));
                      return builder.build();
                    })
                .build();
    HttpJsonCallSettings<CreateSectionRequest, Section> createSectionTransportSettings =
        HttpJsonCallSettings.<CreateSectionRequest, Section>newBuilder()
            .setMethodDescriptor(createSectionMethodDescriptor)
            .setTypeRegistry(typeRegistry)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  builder.add("parent", String.valueOf(request.getParent()));
                  return builder.build();
                })
            .setResourceNameExtractor(request -> request.getParent())
            .build();
    HttpJsonCallSettings<DeleteSectionRequest, Empty> deleteSectionTransportSettings =
        HttpJsonCallSettings.<DeleteSectionRequest, Empty>newBuilder()
            .setMethodDescriptor(deleteSectionMethodDescriptor)
            .setTypeRegistry(typeRegistry)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  builder.add("name", String.valueOf(request.getName()));
                  return builder.build();
                })
            .setResourceNameExtractor(request -> request.getName())
            .build();
    HttpJsonCallSettings<UpdateSectionRequest, Section> updateSectionTransportSettings =
        HttpJsonCallSettings.<UpdateSectionRequest, Section>newBuilder()
            .setMethodDescriptor(updateSectionMethodDescriptor)
            .setTypeRegistry(typeRegistry)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  builder.add("section.name", String.valueOf(request.getSection().getName()));
                  return builder.build();
                })
            .build();
    HttpJsonCallSettings<ListSectionsRequest, ListSectionsResponse> listSectionsTransportSettings =
        HttpJsonCallSettings.<ListSectionsRequest, ListSectionsResponse>newBuilder()
            .setMethodDescriptor(listSectionsMethodDescriptor)
            .setTypeRegistry(typeRegistry)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  builder.add("parent", String.valueOf(request.getParent()));
                  return builder.build();
                })
            .setResourceNameExtractor(request -> request.getParent())
            .build();
    HttpJsonCallSettings<PositionSectionRequest, PositionSectionResponse>
        positionSectionTransportSettings =
            HttpJsonCallSettings.<PositionSectionRequest, PositionSectionResponse>newBuilder()
                .setMethodDescriptor(positionSectionMethodDescriptor)
                .setTypeRegistry(typeRegistry)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("name", String.valueOf(request.getName()));
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getName())
                .build();
    HttpJsonCallSettings<ListSectionItemsRequest, ListSectionItemsResponse>
        listSectionItemsTransportSettings =
            HttpJsonCallSettings.<ListSectionItemsRequest, ListSectionItemsResponse>newBuilder()
                .setMethodDescriptor(listSectionItemsMethodDescriptor)
                .setTypeRegistry(typeRegistry)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("parent", String.valueOf(request.getParent()));
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getParent())
                .build();
    HttpJsonCallSettings<MoveSectionItemRequest, MoveSectionItemResponse>
        moveSectionItemTransportSettings =
            HttpJsonCallSettings.<MoveSectionItemRequest, MoveSectionItemResponse>newBuilder()
                .setMethodDescriptor(moveSectionItemMethodDescriptor)
                .setTypeRegistry(typeRegistry)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("name", String.valueOf(request.getName()));
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getName())
                .build();
    HttpJsonCallSettings<ReplaceMessageCardsRequest, ReplaceMessageCardsResponse>
        replaceMessageCardsTransportSettings =
            HttpJsonCallSettings
                .<ReplaceMessageCardsRequest, ReplaceMessageCardsResponse>newBuilder()
                .setMethodDescriptor(replaceMessageCardsMethodDescriptor)
                .setTypeRegistry(typeRegistry)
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

  @InternalApi
  public static List<ApiMethodDescriptor> getMethodDescriptors() {
    List<ApiMethodDescriptor> methodDescriptors = new ArrayList<>();
    methodDescriptors.add(createMessageMethodDescriptor);
    methodDescriptors.add(listMessagesMethodDescriptor);
    methodDescriptors.add(listMembershipsMethodDescriptor);
    methodDescriptors.add(getMembershipMethodDescriptor);
    methodDescriptors.add(getMessageMethodDescriptor);
    methodDescriptors.add(updateMessageMethodDescriptor);
    methodDescriptors.add(deleteMessageMethodDescriptor);
    methodDescriptors.add(searchMessagesMethodDescriptor);
    methodDescriptors.add(createStreamMessageMethodDescriptor);
    methodDescriptors.add(appendStreamMessageContentMethodDescriptor);
    methodDescriptors.add(updateStreamMessageMethodDescriptor);
    methodDescriptors.add(commitStreamMessageMethodDescriptor);
    methodDescriptors.add(deleteStreamMessageMethodDescriptor);
    methodDescriptors.add(getAttachmentMethodDescriptor);
    methodDescriptors.add(uploadAttachmentMethodDescriptor);
    methodDescriptors.add(listSpacesMethodDescriptor);
    methodDescriptors.add(searchSpacesMethodDescriptor);
    methodDescriptors.add(getSpaceMethodDescriptor);
    methodDescriptors.add(createSpaceMethodDescriptor);
    methodDescriptors.add(setUpSpaceMethodDescriptor);
    methodDescriptors.add(updateSpaceMethodDescriptor);
    methodDescriptors.add(deleteSpaceMethodDescriptor);
    methodDescriptors.add(completeImportSpaceMethodDescriptor);
    methodDescriptors.add(findDirectMessageMethodDescriptor);
    methodDescriptors.add(findGroupChatsMethodDescriptor);
    methodDescriptors.add(createMembershipMethodDescriptor);
    methodDescriptors.add(updateMembershipMethodDescriptor);
    methodDescriptors.add(deleteMembershipMethodDescriptor);
    methodDescriptors.add(createReactionMethodDescriptor);
    methodDescriptors.add(listReactionsMethodDescriptor);
    methodDescriptors.add(deleteReactionMethodDescriptor);
    methodDescriptors.add(listMessagePinsMethodDescriptor);
    methodDescriptors.add(createMessagePinMethodDescriptor);
    methodDescriptors.add(deleteMessagePinMethodDescriptor);
    methodDescriptors.add(createCustomEmojiMethodDescriptor);
    methodDescriptors.add(getCustomEmojiMethodDescriptor);
    methodDescriptors.add(listCustomEmojisMethodDescriptor);
    methodDescriptors.add(deleteCustomEmojiMethodDescriptor);
    methodDescriptors.add(getSpaceReadStateMethodDescriptor);
    methodDescriptors.add(updateSpaceReadStateMethodDescriptor);
    methodDescriptors.add(updateThreadReadStateMethodDescriptor);
    methodDescriptors.add(getThreadReadStateMethodDescriptor);
    methodDescriptors.add(getThreadMethodDescriptor);
    methodDescriptors.add(updateThreadMethodDescriptor);
    methodDescriptors.add(listThreadsMethodDescriptor);
    methodDescriptors.add(getAvailabilityMethodDescriptor);
    methodDescriptors.add(markAsActiveMethodDescriptor);
    methodDescriptors.add(markAsAwayMethodDescriptor);
    methodDescriptors.add(markAsDoNotDisturbMethodDescriptor);
    methodDescriptors.add(updateAvailabilityMethodDescriptor);
    methodDescriptors.add(getSpaceEventMethodDescriptor);
    methodDescriptors.add(listSpaceEventsMethodDescriptor);
    methodDescriptors.add(getSpaceNotificationSettingMethodDescriptor);
    methodDescriptors.add(updateSpaceNotificationSettingMethodDescriptor);
    methodDescriptors.add(createSectionMethodDescriptor);
    methodDescriptors.add(deleteSectionMethodDescriptor);
    methodDescriptors.add(updateSectionMethodDescriptor);
    methodDescriptors.add(listSectionsMethodDescriptor);
    methodDescriptors.add(positionSectionMethodDescriptor);
    methodDescriptors.add(listSectionItemsMethodDescriptor);
    methodDescriptors.add(moveSectionItemMethodDescriptor);
    methodDescriptors.add(replaceMessageCardsMethodDescriptor);
    return methodDescriptors;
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

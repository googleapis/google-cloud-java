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

import com.google.api.gax.core.NoCredentialsProvider;
import com.google.api.gax.grpc.GaxGrpcProperties;
import com.google.api.gax.grpc.testing.LocalChannelProvider;
import com.google.api.gax.grpc.testing.MockGrpcService;
import com.google.api.gax.grpc.testing.MockServiceHelper;
import com.google.api.gax.rpc.ApiClientHeaderProvider;
import com.google.api.gax.rpc.InvalidArgumentException;
import com.google.common.collect.Lists;
import com.google.protobuf.AbstractMessage;
import com.google.protobuf.Empty;
import com.google.protobuf.FieldMask;
import com.google.protobuf.Timestamp;
import io.grpc.StatusRuntimeException;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import javax.annotation.Generated;
import org.junit.After;
import org.junit.AfterClass;
import org.junit.Assert;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;

@Generated("by gapic-generator-java")
public class ChatServiceClientTest {
  private static MockChatService mockChatService;
  private static MockServiceHelper mockServiceHelper;
  private LocalChannelProvider channelProvider;
  private ChatServiceClient client;

  @BeforeClass
  public static void startStaticServer() {
    mockChatService = new MockChatService();
    mockServiceHelper =
        new MockServiceHelper(
            UUID.randomUUID().toString(), Arrays.<MockGrpcService>asList(mockChatService));
    mockServiceHelper.start();
  }

  @AfterClass
  public static void stopServer() {
    mockServiceHelper.stop();
  }

  @Before
  public void setUp() throws IOException {
    mockServiceHelper.reset();
    channelProvider = mockServiceHelper.createChannelProvider();
    ChatServiceSettings settings =
        ChatServiceSettings.newBuilder()
            .setTransportChannelProvider(channelProvider)
            .setCredentialsProvider(NoCredentialsProvider.create())
            .build();
    client = ChatServiceClient.create(settings);
  }

  @After
  public void tearDown() throws Exception {
    client.close();
  }

  @Test
  public void createMessageTest() throws Exception {
    Message expectedResponse =
        Message.newBuilder()
            .setName(MessageName.of("[SPACE]", "[MESSAGE]").toString())
            .setSender(User.newBuilder().build())
            .setCreateTime(Timestamp.newBuilder().build())
            .setLastUpdateTime(Timestamp.newBuilder().build())
            .setDeleteTime(Timestamp.newBuilder().build())
            .setText("text3556653")
            .setFormattedText("formattedText-1717326839")
            .addAllCards(new ArrayList<ContextualAddOnMarkup.Card>())
            .addAllCardsV2(new ArrayList<CardWithId>())
            .addAllAnnotations(new ArrayList<Annotation>())
            .setThread(Thread.newBuilder().build())
            .setSpace(Space.newBuilder().build())
            .setFallbackText("fallbackText-1783292113")
            .setActionResponse(ActionResponse.newBuilder().build())
            .setArgumentText("argumentText552563082")
            .setSlashCommand(SlashCommand.newBuilder().build())
            .addAllAttachment(new ArrayList<Attachment>())
            .setMatchedUrl(MatchedUrl.newBuilder().build())
            .setThreadReply(true)
            .setSilent(true)
            .setClientAssignedMessageId("clientAssignedMessageId-750462775")
            .addAllEmojiReactionSummaries(new ArrayList<EmojiReactionSummary>())
            .setPrivateMessageViewer(User.newBuilder().build())
            .setDeletionMetadata(DeletionMetadata.newBuilder().build())
            .setQuotedMessageMetadata(QuotedMessageMetadata.newBuilder().build())
            .addAllAttachedGifs(new ArrayList<AttachedGif>())
            .addAllAccessoryWidgets(new ArrayList<AccessoryWidget>())
            .setElements(Elements.newBuilder().build())
            .setMarkupSyntax(MarkupSyntax.forNumber(0))
            .build();
    mockChatService.addResponse(expectedResponse);

    SpaceName parent = SpaceName.of("[SPACE]");
    Message message = Message.newBuilder().build();
    String messageId = "messageId-1440013438";

    Message actualResponse = client.createMessage(parent, message, messageId);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockChatService.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    CreateMessageRequest actualRequest = ((CreateMessageRequest) actualRequests.get(0));

    Assert.assertEquals(parent.toString(), actualRequest.getParent());
    Assert.assertEquals(message, actualRequest.getMessage());
    Assert.assertEquals(messageId, actualRequest.getMessageId());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void createMessageExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockChatService.addException(exception);

    try {
      SpaceName parent = SpaceName.of("[SPACE]");
      Message message = Message.newBuilder().build();
      String messageId = "messageId-1440013438";
      client.createMessage(parent, message, messageId);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void createMessageTest2() throws Exception {
    Message expectedResponse =
        Message.newBuilder()
            .setName(MessageName.of("[SPACE]", "[MESSAGE]").toString())
            .setSender(User.newBuilder().build())
            .setCreateTime(Timestamp.newBuilder().build())
            .setLastUpdateTime(Timestamp.newBuilder().build())
            .setDeleteTime(Timestamp.newBuilder().build())
            .setText("text3556653")
            .setFormattedText("formattedText-1717326839")
            .addAllCards(new ArrayList<ContextualAddOnMarkup.Card>())
            .addAllCardsV2(new ArrayList<CardWithId>())
            .addAllAnnotations(new ArrayList<Annotation>())
            .setThread(Thread.newBuilder().build())
            .setSpace(Space.newBuilder().build())
            .setFallbackText("fallbackText-1783292113")
            .setActionResponse(ActionResponse.newBuilder().build())
            .setArgumentText("argumentText552563082")
            .setSlashCommand(SlashCommand.newBuilder().build())
            .addAllAttachment(new ArrayList<Attachment>())
            .setMatchedUrl(MatchedUrl.newBuilder().build())
            .setThreadReply(true)
            .setSilent(true)
            .setClientAssignedMessageId("clientAssignedMessageId-750462775")
            .addAllEmojiReactionSummaries(new ArrayList<EmojiReactionSummary>())
            .setPrivateMessageViewer(User.newBuilder().build())
            .setDeletionMetadata(DeletionMetadata.newBuilder().build())
            .setQuotedMessageMetadata(QuotedMessageMetadata.newBuilder().build())
            .addAllAttachedGifs(new ArrayList<AttachedGif>())
            .addAllAccessoryWidgets(new ArrayList<AccessoryWidget>())
            .setElements(Elements.newBuilder().build())
            .setMarkupSyntax(MarkupSyntax.forNumber(0))
            .build();
    mockChatService.addResponse(expectedResponse);

    String parent = "parent-995424086";
    Message message = Message.newBuilder().build();
    String messageId = "messageId-1440013438";

    Message actualResponse = client.createMessage(parent, message, messageId);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockChatService.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    CreateMessageRequest actualRequest = ((CreateMessageRequest) actualRequests.get(0));

    Assert.assertEquals(parent, actualRequest.getParent());
    Assert.assertEquals(message, actualRequest.getMessage());
    Assert.assertEquals(messageId, actualRequest.getMessageId());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void createMessageExceptionTest2() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockChatService.addException(exception);

    try {
      String parent = "parent-995424086";
      Message message = Message.newBuilder().build();
      String messageId = "messageId-1440013438";
      client.createMessage(parent, message, messageId);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void listMessagesTest() throws Exception {
    Message responsesElement = Message.newBuilder().build();
    ListMessagesResponse expectedResponse =
        ListMessagesResponse.newBuilder()
            .setNextPageToken("")
            .addAllMessages(Arrays.asList(responsesElement))
            .build();
    mockChatService.addResponse(expectedResponse);

    SpaceName parent = SpaceName.of("[SPACE]");

    ListMessagesPagedResponse pagedListResponse = client.listMessages(parent);

    List<Message> resources = Lists.newArrayList(pagedListResponse.iterateAll());

    Assert.assertEquals(1, resources.size());
    Assert.assertEquals(expectedResponse.getMessagesList().get(0), resources.get(0));

    List<AbstractMessage> actualRequests = mockChatService.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    ListMessagesRequest actualRequest = ((ListMessagesRequest) actualRequests.get(0));

    Assert.assertEquals(parent.toString(), actualRequest.getParent());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void listMessagesExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockChatService.addException(exception);

    try {
      SpaceName parent = SpaceName.of("[SPACE]");
      client.listMessages(parent);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void listMessagesTest2() throws Exception {
    Message responsesElement = Message.newBuilder().build();
    ListMessagesResponse expectedResponse =
        ListMessagesResponse.newBuilder()
            .setNextPageToken("")
            .addAllMessages(Arrays.asList(responsesElement))
            .build();
    mockChatService.addResponse(expectedResponse);

    String parent = "parent-995424086";

    ListMessagesPagedResponse pagedListResponse = client.listMessages(parent);

    List<Message> resources = Lists.newArrayList(pagedListResponse.iterateAll());

    Assert.assertEquals(1, resources.size());
    Assert.assertEquals(expectedResponse.getMessagesList().get(0), resources.get(0));

    List<AbstractMessage> actualRequests = mockChatService.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    ListMessagesRequest actualRequest = ((ListMessagesRequest) actualRequests.get(0));

    Assert.assertEquals(parent, actualRequest.getParent());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void listMessagesExceptionTest2() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockChatService.addException(exception);

    try {
      String parent = "parent-995424086";
      client.listMessages(parent);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void listMembershipsTest() throws Exception {
    Membership responsesElement = Membership.newBuilder().build();
    ListMembershipsResponse expectedResponse =
        ListMembershipsResponse.newBuilder()
            .setNextPageToken("")
            .addAllMemberships(Arrays.asList(responsesElement))
            .build();
    mockChatService.addResponse(expectedResponse);

    SpaceName parent = SpaceName.of("[SPACE]");

    ListMembershipsPagedResponse pagedListResponse = client.listMemberships(parent);

    List<Membership> resources = Lists.newArrayList(pagedListResponse.iterateAll());

    Assert.assertEquals(1, resources.size());
    Assert.assertEquals(expectedResponse.getMembershipsList().get(0), resources.get(0));

    List<AbstractMessage> actualRequests = mockChatService.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    ListMembershipsRequest actualRequest = ((ListMembershipsRequest) actualRequests.get(0));

    Assert.assertEquals(parent.toString(), actualRequest.getParent());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void listMembershipsExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockChatService.addException(exception);

    try {
      SpaceName parent = SpaceName.of("[SPACE]");
      client.listMemberships(parent);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void listMembershipsTest2() throws Exception {
    Membership responsesElement = Membership.newBuilder().build();
    ListMembershipsResponse expectedResponse =
        ListMembershipsResponse.newBuilder()
            .setNextPageToken("")
            .addAllMemberships(Arrays.asList(responsesElement))
            .build();
    mockChatService.addResponse(expectedResponse);

    String parent = "parent-995424086";

    ListMembershipsPagedResponse pagedListResponse = client.listMemberships(parent);

    List<Membership> resources = Lists.newArrayList(pagedListResponse.iterateAll());

    Assert.assertEquals(1, resources.size());
    Assert.assertEquals(expectedResponse.getMembershipsList().get(0), resources.get(0));

    List<AbstractMessage> actualRequests = mockChatService.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    ListMembershipsRequest actualRequest = ((ListMembershipsRequest) actualRequests.get(0));

    Assert.assertEquals(parent, actualRequest.getParent());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void listMembershipsExceptionTest2() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockChatService.addException(exception);

    try {
      String parent = "parent-995424086";
      client.listMemberships(parent);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void getMembershipTest() throws Exception {
    Membership expectedResponse =
        Membership.newBuilder()
            .setName(MembershipName.of("[SPACE]", "[MEMBER]").toString())
            .setCreateTime(Timestamp.newBuilder().build())
            .setDeleteTime(Timestamp.newBuilder().build())
            .build();
    mockChatService.addResponse(expectedResponse);

    MembershipName name = MembershipName.of("[SPACE]", "[MEMBER]");

    Membership actualResponse = client.getMembership(name);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockChatService.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    GetMembershipRequest actualRequest = ((GetMembershipRequest) actualRequests.get(0));

    Assert.assertEquals(name.toString(), actualRequest.getName());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void getMembershipExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockChatService.addException(exception);

    try {
      MembershipName name = MembershipName.of("[SPACE]", "[MEMBER]");
      client.getMembership(name);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void getMembershipTest2() throws Exception {
    Membership expectedResponse =
        Membership.newBuilder()
            .setName(MembershipName.of("[SPACE]", "[MEMBER]").toString())
            .setCreateTime(Timestamp.newBuilder().build())
            .setDeleteTime(Timestamp.newBuilder().build())
            .build();
    mockChatService.addResponse(expectedResponse);

    String name = "name3373707";

    Membership actualResponse = client.getMembership(name);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockChatService.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    GetMembershipRequest actualRequest = ((GetMembershipRequest) actualRequests.get(0));

    Assert.assertEquals(name, actualRequest.getName());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void getMembershipExceptionTest2() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockChatService.addException(exception);

    try {
      String name = "name3373707";
      client.getMembership(name);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void getMessageTest() throws Exception {
    Message expectedResponse =
        Message.newBuilder()
            .setName(MessageName.of("[SPACE]", "[MESSAGE]").toString())
            .setSender(User.newBuilder().build())
            .setCreateTime(Timestamp.newBuilder().build())
            .setLastUpdateTime(Timestamp.newBuilder().build())
            .setDeleteTime(Timestamp.newBuilder().build())
            .setText("text3556653")
            .setFormattedText("formattedText-1717326839")
            .addAllCards(new ArrayList<ContextualAddOnMarkup.Card>())
            .addAllCardsV2(new ArrayList<CardWithId>())
            .addAllAnnotations(new ArrayList<Annotation>())
            .setThread(Thread.newBuilder().build())
            .setSpace(Space.newBuilder().build())
            .setFallbackText("fallbackText-1783292113")
            .setActionResponse(ActionResponse.newBuilder().build())
            .setArgumentText("argumentText552563082")
            .setSlashCommand(SlashCommand.newBuilder().build())
            .addAllAttachment(new ArrayList<Attachment>())
            .setMatchedUrl(MatchedUrl.newBuilder().build())
            .setThreadReply(true)
            .setSilent(true)
            .setClientAssignedMessageId("clientAssignedMessageId-750462775")
            .addAllEmojiReactionSummaries(new ArrayList<EmojiReactionSummary>())
            .setPrivateMessageViewer(User.newBuilder().build())
            .setDeletionMetadata(DeletionMetadata.newBuilder().build())
            .setQuotedMessageMetadata(QuotedMessageMetadata.newBuilder().build())
            .addAllAttachedGifs(new ArrayList<AttachedGif>())
            .addAllAccessoryWidgets(new ArrayList<AccessoryWidget>())
            .setElements(Elements.newBuilder().build())
            .setMarkupSyntax(MarkupSyntax.forNumber(0))
            .build();
    mockChatService.addResponse(expectedResponse);

    MessageName name = MessageName.of("[SPACE]", "[MESSAGE]");

    Message actualResponse = client.getMessage(name);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockChatService.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    GetMessageRequest actualRequest = ((GetMessageRequest) actualRequests.get(0));

    Assert.assertEquals(name.toString(), actualRequest.getName());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void getMessageExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockChatService.addException(exception);

    try {
      MessageName name = MessageName.of("[SPACE]", "[MESSAGE]");
      client.getMessage(name);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void getMessageTest2() throws Exception {
    Message expectedResponse =
        Message.newBuilder()
            .setName(MessageName.of("[SPACE]", "[MESSAGE]").toString())
            .setSender(User.newBuilder().build())
            .setCreateTime(Timestamp.newBuilder().build())
            .setLastUpdateTime(Timestamp.newBuilder().build())
            .setDeleteTime(Timestamp.newBuilder().build())
            .setText("text3556653")
            .setFormattedText("formattedText-1717326839")
            .addAllCards(new ArrayList<ContextualAddOnMarkup.Card>())
            .addAllCardsV2(new ArrayList<CardWithId>())
            .addAllAnnotations(new ArrayList<Annotation>())
            .setThread(Thread.newBuilder().build())
            .setSpace(Space.newBuilder().build())
            .setFallbackText("fallbackText-1783292113")
            .setActionResponse(ActionResponse.newBuilder().build())
            .setArgumentText("argumentText552563082")
            .setSlashCommand(SlashCommand.newBuilder().build())
            .addAllAttachment(new ArrayList<Attachment>())
            .setMatchedUrl(MatchedUrl.newBuilder().build())
            .setThreadReply(true)
            .setSilent(true)
            .setClientAssignedMessageId("clientAssignedMessageId-750462775")
            .addAllEmojiReactionSummaries(new ArrayList<EmojiReactionSummary>())
            .setPrivateMessageViewer(User.newBuilder().build())
            .setDeletionMetadata(DeletionMetadata.newBuilder().build())
            .setQuotedMessageMetadata(QuotedMessageMetadata.newBuilder().build())
            .addAllAttachedGifs(new ArrayList<AttachedGif>())
            .addAllAccessoryWidgets(new ArrayList<AccessoryWidget>())
            .setElements(Elements.newBuilder().build())
            .setMarkupSyntax(MarkupSyntax.forNumber(0))
            .build();
    mockChatService.addResponse(expectedResponse);

    String name = "name3373707";

    Message actualResponse = client.getMessage(name);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockChatService.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    GetMessageRequest actualRequest = ((GetMessageRequest) actualRequests.get(0));

    Assert.assertEquals(name, actualRequest.getName());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void getMessageExceptionTest2() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockChatService.addException(exception);

    try {
      String name = "name3373707";
      client.getMessage(name);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void updateMessageTest() throws Exception {
    Message expectedResponse =
        Message.newBuilder()
            .setName(MessageName.of("[SPACE]", "[MESSAGE]").toString())
            .setSender(User.newBuilder().build())
            .setCreateTime(Timestamp.newBuilder().build())
            .setLastUpdateTime(Timestamp.newBuilder().build())
            .setDeleteTime(Timestamp.newBuilder().build())
            .setText("text3556653")
            .setFormattedText("formattedText-1717326839")
            .addAllCards(new ArrayList<ContextualAddOnMarkup.Card>())
            .addAllCardsV2(new ArrayList<CardWithId>())
            .addAllAnnotations(new ArrayList<Annotation>())
            .setThread(Thread.newBuilder().build())
            .setSpace(Space.newBuilder().build())
            .setFallbackText("fallbackText-1783292113")
            .setActionResponse(ActionResponse.newBuilder().build())
            .setArgumentText("argumentText552563082")
            .setSlashCommand(SlashCommand.newBuilder().build())
            .addAllAttachment(new ArrayList<Attachment>())
            .setMatchedUrl(MatchedUrl.newBuilder().build())
            .setThreadReply(true)
            .setSilent(true)
            .setClientAssignedMessageId("clientAssignedMessageId-750462775")
            .addAllEmojiReactionSummaries(new ArrayList<EmojiReactionSummary>())
            .setPrivateMessageViewer(User.newBuilder().build())
            .setDeletionMetadata(DeletionMetadata.newBuilder().build())
            .setQuotedMessageMetadata(QuotedMessageMetadata.newBuilder().build())
            .addAllAttachedGifs(new ArrayList<AttachedGif>())
            .addAllAccessoryWidgets(new ArrayList<AccessoryWidget>())
            .setElements(Elements.newBuilder().build())
            .setMarkupSyntax(MarkupSyntax.forNumber(0))
            .build();
    mockChatService.addResponse(expectedResponse);

    Message message = Message.newBuilder().build();
    FieldMask updateMask = FieldMask.newBuilder().build();

    Message actualResponse = client.updateMessage(message, updateMask);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockChatService.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    UpdateMessageRequest actualRequest = ((UpdateMessageRequest) actualRequests.get(0));

    Assert.assertEquals(message, actualRequest.getMessage());
    Assert.assertEquals(updateMask, actualRequest.getUpdateMask());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void updateMessageExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockChatService.addException(exception);

    try {
      Message message = Message.newBuilder().build();
      FieldMask updateMask = FieldMask.newBuilder().build();
      client.updateMessage(message, updateMask);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void deleteMessageTest() throws Exception {
    Empty expectedResponse = Empty.newBuilder().build();
    mockChatService.addResponse(expectedResponse);

    MessageName name = MessageName.of("[SPACE]", "[MESSAGE]");

    client.deleteMessage(name);

    List<AbstractMessage> actualRequests = mockChatService.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    DeleteMessageRequest actualRequest = ((DeleteMessageRequest) actualRequests.get(0));

    Assert.assertEquals(name.toString(), actualRequest.getName());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void deleteMessageExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockChatService.addException(exception);

    try {
      MessageName name = MessageName.of("[SPACE]", "[MESSAGE]");
      client.deleteMessage(name);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void deleteMessageTest2() throws Exception {
    Empty expectedResponse = Empty.newBuilder().build();
    mockChatService.addResponse(expectedResponse);

    String name = "name3373707";

    client.deleteMessage(name);

    List<AbstractMessage> actualRequests = mockChatService.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    DeleteMessageRequest actualRequest = ((DeleteMessageRequest) actualRequests.get(0));

    Assert.assertEquals(name, actualRequest.getName());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void deleteMessageExceptionTest2() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockChatService.addException(exception);

    try {
      String name = "name3373707";
      client.deleteMessage(name);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void searchMessagesTest() throws Exception {
    SearchMessageResult responsesElement = SearchMessageResult.newBuilder().build();
    SearchMessagesResponse expectedResponse =
        SearchMessagesResponse.newBuilder()
            .setNextPageToken("")
            .addAllResults(Arrays.asList(responsesElement))
            .build();
    mockChatService.addResponse(expectedResponse);

    SpaceName parent = SpaceName.of("[SPACE]");
    String filter = "filter-1274492040";

    SearchMessagesPagedResponse pagedListResponse = client.searchMessages(parent, filter);

    List<SearchMessageResult> resources = Lists.newArrayList(pagedListResponse.iterateAll());

    Assert.assertEquals(1, resources.size());
    Assert.assertEquals(expectedResponse.getResultsList().get(0), resources.get(0));

    List<AbstractMessage> actualRequests = mockChatService.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    SearchMessagesRequest actualRequest = ((SearchMessagesRequest) actualRequests.get(0));

    Assert.assertEquals(parent.toString(), actualRequest.getParent());
    Assert.assertEquals(filter, actualRequest.getFilter());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void searchMessagesExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockChatService.addException(exception);

    try {
      SpaceName parent = SpaceName.of("[SPACE]");
      String filter = "filter-1274492040";
      client.searchMessages(parent, filter);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void searchMessagesTest2() throws Exception {
    SearchMessageResult responsesElement = SearchMessageResult.newBuilder().build();
    SearchMessagesResponse expectedResponse =
        SearchMessagesResponse.newBuilder()
            .setNextPageToken("")
            .addAllResults(Arrays.asList(responsesElement))
            .build();
    mockChatService.addResponse(expectedResponse);

    String parent = "parent-995424086";
    String filter = "filter-1274492040";

    SearchMessagesPagedResponse pagedListResponse = client.searchMessages(parent, filter);

    List<SearchMessageResult> resources = Lists.newArrayList(pagedListResponse.iterateAll());

    Assert.assertEquals(1, resources.size());
    Assert.assertEquals(expectedResponse.getResultsList().get(0), resources.get(0));

    List<AbstractMessage> actualRequests = mockChatService.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    SearchMessagesRequest actualRequest = ((SearchMessagesRequest) actualRequests.get(0));

    Assert.assertEquals(parent, actualRequest.getParent());
    Assert.assertEquals(filter, actualRequest.getFilter());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void searchMessagesExceptionTest2() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockChatService.addException(exception);

    try {
      String parent = "parent-995424086";
      String filter = "filter-1274492040";
      client.searchMessages(parent, filter);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void createStreamMessageTest() throws Exception {
    StreamMessage expectedResponse =
        StreamMessage.newBuilder()
            .setName(StreamMessageName.of("[SPACE]", "[STREAM_MESSAGE]").toString())
            .setProgressText("progressText717593850")
            .addAllStreamContentChunks(new ArrayList<StreamContentChunk>())
            .setMarkupSyntax(MarkupSyntax.forNumber(0))
            .setNextChunkToken("nextChunkToken1428928223")
            .build();
    mockChatService.addResponse(expectedResponse);

    SpaceName parent = SpaceName.of("[SPACE]");
    StreamMessage streamMessage = StreamMessage.newBuilder().build();

    StreamMessage actualResponse = client.createStreamMessage(parent, streamMessage);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockChatService.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    CreateStreamMessageRequest actualRequest = ((CreateStreamMessageRequest) actualRequests.get(0));

    Assert.assertEquals(parent.toString(), actualRequest.getParent());
    Assert.assertEquals(streamMessage, actualRequest.getStreamMessage());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void createStreamMessageExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockChatService.addException(exception);

    try {
      SpaceName parent = SpaceName.of("[SPACE]");
      StreamMessage streamMessage = StreamMessage.newBuilder().build();
      client.createStreamMessage(parent, streamMessage);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void createStreamMessageTest2() throws Exception {
    StreamMessage expectedResponse =
        StreamMessage.newBuilder()
            .setName(StreamMessageName.of("[SPACE]", "[STREAM_MESSAGE]").toString())
            .setProgressText("progressText717593850")
            .addAllStreamContentChunks(new ArrayList<StreamContentChunk>())
            .setMarkupSyntax(MarkupSyntax.forNumber(0))
            .setNextChunkToken("nextChunkToken1428928223")
            .build();
    mockChatService.addResponse(expectedResponse);

    String parent = "parent-995424086";
    StreamMessage streamMessage = StreamMessage.newBuilder().build();

    StreamMessage actualResponse = client.createStreamMessage(parent, streamMessage);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockChatService.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    CreateStreamMessageRequest actualRequest = ((CreateStreamMessageRequest) actualRequests.get(0));

    Assert.assertEquals(parent, actualRequest.getParent());
    Assert.assertEquals(streamMessage, actualRequest.getStreamMessage());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void createStreamMessageExceptionTest2() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockChatService.addException(exception);

    try {
      String parent = "parent-995424086";
      StreamMessage streamMessage = StreamMessage.newBuilder().build();
      client.createStreamMessage(parent, streamMessage);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void appendStreamMessageContentTest() throws Exception {
    StreamMessage expectedResponse =
        StreamMessage.newBuilder()
            .setName(StreamMessageName.of("[SPACE]", "[STREAM_MESSAGE]").toString())
            .setProgressText("progressText717593850")
            .addAllStreamContentChunks(new ArrayList<StreamContentChunk>())
            .setMarkupSyntax(MarkupSyntax.forNumber(0))
            .setNextChunkToken("nextChunkToken1428928223")
            .build();
    mockChatService.addResponse(expectedResponse);

    AppendStreamMessageContentRequest request =
        AppendStreamMessageContentRequest.newBuilder()
            .setName(StreamMessageName.of("[SPACE]", "[STREAM_MESSAGE]").toString())
            .setChunkToken("chunkToken-1535827060")
            .setProgressText("progressText717593850")
            .addAllStreamContentChunks(new ArrayList<StreamContentChunk>())
            .build();

    StreamMessage actualResponse = client.appendStreamMessageContent(request);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockChatService.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    AppendStreamMessageContentRequest actualRequest =
        ((AppendStreamMessageContentRequest) actualRequests.get(0));

    Assert.assertEquals(request.getName(), actualRequest.getName());
    Assert.assertEquals(request.getChunkToken(), actualRequest.getChunkToken());
    Assert.assertEquals(request.getProgressText(), actualRequest.getProgressText());
    Assert.assertEquals(
        request.getStreamContentChunksList(), actualRequest.getStreamContentChunksList());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void appendStreamMessageContentExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockChatService.addException(exception);

    try {
      AppendStreamMessageContentRequest request =
          AppendStreamMessageContentRequest.newBuilder()
              .setName(StreamMessageName.of("[SPACE]", "[STREAM_MESSAGE]").toString())
              .setChunkToken("chunkToken-1535827060")
              .setProgressText("progressText717593850")
              .addAllStreamContentChunks(new ArrayList<StreamContentChunk>())
              .build();
      client.appendStreamMessageContent(request);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void updateStreamMessageTest() throws Exception {
    StreamMessage expectedResponse =
        StreamMessage.newBuilder()
            .setName(StreamMessageName.of("[SPACE]", "[STREAM_MESSAGE]").toString())
            .setProgressText("progressText717593850")
            .addAllStreamContentChunks(new ArrayList<StreamContentChunk>())
            .setMarkupSyntax(MarkupSyntax.forNumber(0))
            .setNextChunkToken("nextChunkToken1428928223")
            .build();
    mockChatService.addResponse(expectedResponse);

    StreamMessage streamMessage = StreamMessage.newBuilder().build();
    FieldMask updateMask = FieldMask.newBuilder().build();

    StreamMessage actualResponse = client.updateStreamMessage(streamMessage, updateMask);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockChatService.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    UpdateStreamMessageRequest actualRequest = ((UpdateStreamMessageRequest) actualRequests.get(0));

    Assert.assertEquals(streamMessage, actualRequest.getStreamMessage());
    Assert.assertEquals(updateMask, actualRequest.getUpdateMask());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void updateStreamMessageExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockChatService.addException(exception);

    try {
      StreamMessage streamMessage = StreamMessage.newBuilder().build();
      FieldMask updateMask = FieldMask.newBuilder().build();
      client.updateStreamMessage(streamMessage, updateMask);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void commitStreamMessageTest() throws Exception {
    CommitStreamMessageResponse expectedResponse =
        CommitStreamMessageResponse.newBuilder().setMessage(Message.newBuilder().build()).build();
    mockChatService.addResponse(expectedResponse);

    CommitStreamMessageRequest request =
        CommitStreamMessageRequest.newBuilder()
            .setName(StreamMessageName.of("[SPACE]", "[STREAM_MESSAGE]").toString())
            .setChunkToken("chunkToken-1535827060")
            .addAllStreamContentChunks(new ArrayList<StreamContentChunk>())
            .build();

    CommitStreamMessageResponse actualResponse = client.commitStreamMessage(request);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockChatService.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    CommitStreamMessageRequest actualRequest = ((CommitStreamMessageRequest) actualRequests.get(0));

    Assert.assertEquals(request.getName(), actualRequest.getName());
    Assert.assertEquals(request.getChunkToken(), actualRequest.getChunkToken());
    Assert.assertEquals(
        request.getStreamContentChunksList(), actualRequest.getStreamContentChunksList());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void commitStreamMessageExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockChatService.addException(exception);

    try {
      CommitStreamMessageRequest request =
          CommitStreamMessageRequest.newBuilder()
              .setName(StreamMessageName.of("[SPACE]", "[STREAM_MESSAGE]").toString())
              .setChunkToken("chunkToken-1535827060")
              .addAllStreamContentChunks(new ArrayList<StreamContentChunk>())
              .build();
      client.commitStreamMessage(request);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void deleteStreamMessageTest() throws Exception {
    Empty expectedResponse = Empty.newBuilder().build();
    mockChatService.addResponse(expectedResponse);

    StreamMessageName name = StreamMessageName.of("[SPACE]", "[STREAM_MESSAGE]");

    client.deleteStreamMessage(name);

    List<AbstractMessage> actualRequests = mockChatService.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    DeleteStreamMessageRequest actualRequest = ((DeleteStreamMessageRequest) actualRequests.get(0));

    Assert.assertEquals(name.toString(), actualRequest.getName());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void deleteStreamMessageExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockChatService.addException(exception);

    try {
      StreamMessageName name = StreamMessageName.of("[SPACE]", "[STREAM_MESSAGE]");
      client.deleteStreamMessage(name);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void deleteStreamMessageTest2() throws Exception {
    Empty expectedResponse = Empty.newBuilder().build();
    mockChatService.addResponse(expectedResponse);

    String name = "name3373707";

    client.deleteStreamMessage(name);

    List<AbstractMessage> actualRequests = mockChatService.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    DeleteStreamMessageRequest actualRequest = ((DeleteStreamMessageRequest) actualRequests.get(0));

    Assert.assertEquals(name, actualRequest.getName());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void deleteStreamMessageExceptionTest2() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockChatService.addException(exception);

    try {
      String name = "name3373707";
      client.deleteStreamMessage(name);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void getAttachmentTest() throws Exception {
    Attachment expectedResponse =
        Attachment.newBuilder()
            .setName(AttachmentName.of("[SPACE]", "[MESSAGE]", "[ATTACHMENT]").toString())
            .setContentName("contentName-389333340")
            .setContentType("contentType-389131437")
            .setThumbnailUri("thumbnailUri-356760352")
            .setDownloadUri("downloadUri-1211148348")
            .build();
    mockChatService.addResponse(expectedResponse);

    AttachmentName name = AttachmentName.of("[SPACE]", "[MESSAGE]", "[ATTACHMENT]");

    Attachment actualResponse = client.getAttachment(name);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockChatService.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    GetAttachmentRequest actualRequest = ((GetAttachmentRequest) actualRequests.get(0));

    Assert.assertEquals(name.toString(), actualRequest.getName());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void getAttachmentExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockChatService.addException(exception);

    try {
      AttachmentName name = AttachmentName.of("[SPACE]", "[MESSAGE]", "[ATTACHMENT]");
      client.getAttachment(name);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void getAttachmentTest2() throws Exception {
    Attachment expectedResponse =
        Attachment.newBuilder()
            .setName(AttachmentName.of("[SPACE]", "[MESSAGE]", "[ATTACHMENT]").toString())
            .setContentName("contentName-389333340")
            .setContentType("contentType-389131437")
            .setThumbnailUri("thumbnailUri-356760352")
            .setDownloadUri("downloadUri-1211148348")
            .build();
    mockChatService.addResponse(expectedResponse);

    String name = "name3373707";

    Attachment actualResponse = client.getAttachment(name);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockChatService.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    GetAttachmentRequest actualRequest = ((GetAttachmentRequest) actualRequests.get(0));

    Assert.assertEquals(name, actualRequest.getName());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void getAttachmentExceptionTest2() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockChatService.addException(exception);

    try {
      String name = "name3373707";
      client.getAttachment(name);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void uploadAttachmentTest() throws Exception {
    UploadAttachmentResponse expectedResponse =
        UploadAttachmentResponse.newBuilder()
            .setAttachmentDataRef(AttachmentDataRef.newBuilder().build())
            .build();
    mockChatService.addResponse(expectedResponse);

    UploadAttachmentRequest request =
        UploadAttachmentRequest.newBuilder()
            .setParent(SpaceName.of("[SPACE]").toString())
            .setFilename("filename-734768633")
            .build();

    UploadAttachmentResponse actualResponse = client.uploadAttachment(request);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockChatService.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    UploadAttachmentRequest actualRequest = ((UploadAttachmentRequest) actualRequests.get(0));

    Assert.assertEquals(request.getParent(), actualRequest.getParent());
    Assert.assertEquals(request.getFilename(), actualRequest.getFilename());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void uploadAttachmentExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockChatService.addException(exception);

    try {
      UploadAttachmentRequest request =
          UploadAttachmentRequest.newBuilder()
              .setParent(SpaceName.of("[SPACE]").toString())
              .setFilename("filename-734768633")
              .build();
      client.uploadAttachment(request);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void listSpacesTest() throws Exception {
    Space responsesElement = Space.newBuilder().build();
    ListSpacesResponse expectedResponse =
        ListSpacesResponse.newBuilder()
            .setNextPageToken("")
            .addAllSpaces(Arrays.asList(responsesElement))
            .build();
    mockChatService.addResponse(expectedResponse);

    ListSpacesPagedResponse pagedListResponse = client.listSpaces();

    List<Space> resources = Lists.newArrayList(pagedListResponse.iterateAll());

    Assert.assertEquals(1, resources.size());
    Assert.assertEquals(expectedResponse.getSpacesList().get(0), resources.get(0));

    List<AbstractMessage> actualRequests = mockChatService.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    ListSpacesRequest actualRequest = ((ListSpacesRequest) actualRequests.get(0));

    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void listSpacesExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockChatService.addException(exception);

    try {
      ListSpacesRequest request =
          ListSpacesRequest.newBuilder()
              .setPageSize(883849137)
              .setPageToken("pageToken873572522")
              .setFilter("filter-1274492040")
              .build();
      client.listSpaces(request);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void searchSpacesTest() throws Exception {
    Space responsesElement = Space.newBuilder().build();
    SearchSpacesResponse expectedResponse =
        SearchSpacesResponse.newBuilder()
            .setNextPageToken("")
            .addAllSpaces(Arrays.asList(responsesElement))
            .build();
    mockChatService.addResponse(expectedResponse);

    SearchSpacesPagedResponse pagedListResponse = client.searchSpaces();

    List<Space> resources = Lists.newArrayList(pagedListResponse.iterateAll());

    Assert.assertEquals(1, resources.size());
    Assert.assertEquals(expectedResponse.getSpacesList().get(0), resources.get(0));

    List<AbstractMessage> actualRequests = mockChatService.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    SearchSpacesRequest actualRequest = ((SearchSpacesRequest) actualRequests.get(0));

    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void searchSpacesExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockChatService.addException(exception);

    try {
      SearchSpacesRequest request =
          SearchSpacesRequest.newBuilder()
              .setUseAdminAccess(true)
              .setPageSize(883849137)
              .setPageToken("pageToken873572522")
              .setQuery("query107944136")
              .setOrderBy("orderBy-1207110587")
              .build();
      client.searchSpaces(request);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void getSpaceTest() throws Exception {
    Space expectedResponse =
        Space.newBuilder()
            .setName(SpaceName.of("[SPACE]").toString())
            .setSingleUserBotDm(true)
            .setThreaded(true)
            .setDisplayName("displayName1714148973")
            .setExternalUserAllowed(true)
            .setSpaceDetails(Space.SpaceDetails.newBuilder().build())
            .setSpaceHistoryState(HistoryState.forNumber(0))
            .setImportMode(true)
            .setCreateTime(Timestamp.newBuilder().build())
            .setLastActiveTime(Timestamp.newBuilder().build())
            .setAdminInstalled(true)
            .setMembershipCount(Space.MembershipCount.newBuilder().build())
            .setAccessSettings(Space.AccessSettings.newBuilder().build())
            .setCustomer("customer606175198")
            .setSpaceUri("spaceUri2047440518")
            .setSessionEnableTime(Timestamp.newBuilder().build())
            .setImportModeExpireTime(Timestamp.newBuilder().build())
            .build();
    mockChatService.addResponse(expectedResponse);

    SpaceName name = SpaceName.of("[SPACE]");

    Space actualResponse = client.getSpace(name);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockChatService.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    GetSpaceRequest actualRequest = ((GetSpaceRequest) actualRequests.get(0));

    Assert.assertEquals(name.toString(), actualRequest.getName());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void getSpaceExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockChatService.addException(exception);

    try {
      SpaceName name = SpaceName.of("[SPACE]");
      client.getSpace(name);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void getSpaceTest2() throws Exception {
    Space expectedResponse =
        Space.newBuilder()
            .setName(SpaceName.of("[SPACE]").toString())
            .setSingleUserBotDm(true)
            .setThreaded(true)
            .setDisplayName("displayName1714148973")
            .setExternalUserAllowed(true)
            .setSpaceDetails(Space.SpaceDetails.newBuilder().build())
            .setSpaceHistoryState(HistoryState.forNumber(0))
            .setImportMode(true)
            .setCreateTime(Timestamp.newBuilder().build())
            .setLastActiveTime(Timestamp.newBuilder().build())
            .setAdminInstalled(true)
            .setMembershipCount(Space.MembershipCount.newBuilder().build())
            .setAccessSettings(Space.AccessSettings.newBuilder().build())
            .setCustomer("customer606175198")
            .setSpaceUri("spaceUri2047440518")
            .setSessionEnableTime(Timestamp.newBuilder().build())
            .setImportModeExpireTime(Timestamp.newBuilder().build())
            .build();
    mockChatService.addResponse(expectedResponse);

    String name = "name3373707";

    Space actualResponse = client.getSpace(name);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockChatService.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    GetSpaceRequest actualRequest = ((GetSpaceRequest) actualRequests.get(0));

    Assert.assertEquals(name, actualRequest.getName());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void getSpaceExceptionTest2() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockChatService.addException(exception);

    try {
      String name = "name3373707";
      client.getSpace(name);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void createSpaceTest() throws Exception {
    Space expectedResponse =
        Space.newBuilder()
            .setName(SpaceName.of("[SPACE]").toString())
            .setSingleUserBotDm(true)
            .setThreaded(true)
            .setDisplayName("displayName1714148973")
            .setExternalUserAllowed(true)
            .setSpaceDetails(Space.SpaceDetails.newBuilder().build())
            .setSpaceHistoryState(HistoryState.forNumber(0))
            .setImportMode(true)
            .setCreateTime(Timestamp.newBuilder().build())
            .setLastActiveTime(Timestamp.newBuilder().build())
            .setAdminInstalled(true)
            .setMembershipCount(Space.MembershipCount.newBuilder().build())
            .setAccessSettings(Space.AccessSettings.newBuilder().build())
            .setCustomer("customer606175198")
            .setSpaceUri("spaceUri2047440518")
            .setSessionEnableTime(Timestamp.newBuilder().build())
            .setImportModeExpireTime(Timestamp.newBuilder().build())
            .build();
    mockChatService.addResponse(expectedResponse);

    Space space = Space.newBuilder().build();

    Space actualResponse = client.createSpace(space);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockChatService.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    CreateSpaceRequest actualRequest = ((CreateSpaceRequest) actualRequests.get(0));

    Assert.assertEquals(space, actualRequest.getSpace());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void createSpaceExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockChatService.addException(exception);

    try {
      Space space = Space.newBuilder().build();
      client.createSpace(space);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void setUpSpaceTest() throws Exception {
    Space expectedResponse =
        Space.newBuilder()
            .setName(SpaceName.of("[SPACE]").toString())
            .setSingleUserBotDm(true)
            .setThreaded(true)
            .setDisplayName("displayName1714148973")
            .setExternalUserAllowed(true)
            .setSpaceDetails(Space.SpaceDetails.newBuilder().build())
            .setSpaceHistoryState(HistoryState.forNumber(0))
            .setImportMode(true)
            .setCreateTime(Timestamp.newBuilder().build())
            .setLastActiveTime(Timestamp.newBuilder().build())
            .setAdminInstalled(true)
            .setMembershipCount(Space.MembershipCount.newBuilder().build())
            .setAccessSettings(Space.AccessSettings.newBuilder().build())
            .setCustomer("customer606175198")
            .setSpaceUri("spaceUri2047440518")
            .setSessionEnableTime(Timestamp.newBuilder().build())
            .setImportModeExpireTime(Timestamp.newBuilder().build())
            .build();
    mockChatService.addResponse(expectedResponse);

    SetUpSpaceRequest request =
        SetUpSpaceRequest.newBuilder()
            .setSpace(Space.newBuilder().build())
            .setRequestId("requestId693933066")
            .addAllMemberships(new ArrayList<Membership>())
            .build();

    Space actualResponse = client.setUpSpace(request);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockChatService.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    SetUpSpaceRequest actualRequest = ((SetUpSpaceRequest) actualRequests.get(0));

    Assert.assertEquals(request.getSpace(), actualRequest.getSpace());
    Assert.assertEquals(request.getRequestId(), actualRequest.getRequestId());
    Assert.assertEquals(request.getMembershipsList(), actualRequest.getMembershipsList());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void setUpSpaceExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockChatService.addException(exception);

    try {
      SetUpSpaceRequest request =
          SetUpSpaceRequest.newBuilder()
              .setSpace(Space.newBuilder().build())
              .setRequestId("requestId693933066")
              .addAllMemberships(new ArrayList<Membership>())
              .build();
      client.setUpSpace(request);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void updateSpaceTest() throws Exception {
    Space expectedResponse =
        Space.newBuilder()
            .setName(SpaceName.of("[SPACE]").toString())
            .setSingleUserBotDm(true)
            .setThreaded(true)
            .setDisplayName("displayName1714148973")
            .setExternalUserAllowed(true)
            .setSpaceDetails(Space.SpaceDetails.newBuilder().build())
            .setSpaceHistoryState(HistoryState.forNumber(0))
            .setImportMode(true)
            .setCreateTime(Timestamp.newBuilder().build())
            .setLastActiveTime(Timestamp.newBuilder().build())
            .setAdminInstalled(true)
            .setMembershipCount(Space.MembershipCount.newBuilder().build())
            .setAccessSettings(Space.AccessSettings.newBuilder().build())
            .setCustomer("customer606175198")
            .setSpaceUri("spaceUri2047440518")
            .setSessionEnableTime(Timestamp.newBuilder().build())
            .setImportModeExpireTime(Timestamp.newBuilder().build())
            .build();
    mockChatService.addResponse(expectedResponse);

    Space space = Space.newBuilder().build();
    FieldMask updateMask = FieldMask.newBuilder().build();

    Space actualResponse = client.updateSpace(space, updateMask);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockChatService.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    UpdateSpaceRequest actualRequest = ((UpdateSpaceRequest) actualRequests.get(0));

    Assert.assertEquals(space, actualRequest.getSpace());
    Assert.assertEquals(updateMask, actualRequest.getUpdateMask());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void updateSpaceExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockChatService.addException(exception);

    try {
      Space space = Space.newBuilder().build();
      FieldMask updateMask = FieldMask.newBuilder().build();
      client.updateSpace(space, updateMask);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void deleteSpaceTest() throws Exception {
    Empty expectedResponse = Empty.newBuilder().build();
    mockChatService.addResponse(expectedResponse);

    SpaceName name = SpaceName.of("[SPACE]");

    client.deleteSpace(name);

    List<AbstractMessage> actualRequests = mockChatService.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    DeleteSpaceRequest actualRequest = ((DeleteSpaceRequest) actualRequests.get(0));

    Assert.assertEquals(name.toString(), actualRequest.getName());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void deleteSpaceExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockChatService.addException(exception);

    try {
      SpaceName name = SpaceName.of("[SPACE]");
      client.deleteSpace(name);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void deleteSpaceTest2() throws Exception {
    Empty expectedResponse = Empty.newBuilder().build();
    mockChatService.addResponse(expectedResponse);

    String name = "name3373707";

    client.deleteSpace(name);

    List<AbstractMessage> actualRequests = mockChatService.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    DeleteSpaceRequest actualRequest = ((DeleteSpaceRequest) actualRequests.get(0));

    Assert.assertEquals(name, actualRequest.getName());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void deleteSpaceExceptionTest2() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockChatService.addException(exception);

    try {
      String name = "name3373707";
      client.deleteSpace(name);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void completeImportSpaceTest() throws Exception {
    CompleteImportSpaceResponse expectedResponse =
        CompleteImportSpaceResponse.newBuilder().setSpace(Space.newBuilder().build()).build();
    mockChatService.addResponse(expectedResponse);

    CompleteImportSpaceRequest request =
        CompleteImportSpaceRequest.newBuilder().setName(SpaceName.of("[SPACE]").toString()).build();

    CompleteImportSpaceResponse actualResponse = client.completeImportSpace(request);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockChatService.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    CompleteImportSpaceRequest actualRequest = ((CompleteImportSpaceRequest) actualRequests.get(0));

    Assert.assertEquals(request.getName(), actualRequest.getName());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void completeImportSpaceExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockChatService.addException(exception);

    try {
      CompleteImportSpaceRequest request =
          CompleteImportSpaceRequest.newBuilder()
              .setName(SpaceName.of("[SPACE]").toString())
              .build();
      client.completeImportSpace(request);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void findDirectMessageTest() throws Exception {
    Space expectedResponse =
        Space.newBuilder()
            .setName(SpaceName.of("[SPACE]").toString())
            .setSingleUserBotDm(true)
            .setThreaded(true)
            .setDisplayName("displayName1714148973")
            .setExternalUserAllowed(true)
            .setSpaceDetails(Space.SpaceDetails.newBuilder().build())
            .setSpaceHistoryState(HistoryState.forNumber(0))
            .setImportMode(true)
            .setCreateTime(Timestamp.newBuilder().build())
            .setLastActiveTime(Timestamp.newBuilder().build())
            .setAdminInstalled(true)
            .setMembershipCount(Space.MembershipCount.newBuilder().build())
            .setAccessSettings(Space.AccessSettings.newBuilder().build())
            .setCustomer("customer606175198")
            .setSpaceUri("spaceUri2047440518")
            .setSessionEnableTime(Timestamp.newBuilder().build())
            .setImportModeExpireTime(Timestamp.newBuilder().build())
            .build();
    mockChatService.addResponse(expectedResponse);

    FindDirectMessageRequest request =
        FindDirectMessageRequest.newBuilder().setName("name3373707").build();

    Space actualResponse = client.findDirectMessage(request);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockChatService.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    FindDirectMessageRequest actualRequest = ((FindDirectMessageRequest) actualRequests.get(0));

    Assert.assertEquals(request.getName(), actualRequest.getName());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void findDirectMessageExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockChatService.addException(exception);

    try {
      FindDirectMessageRequest request =
          FindDirectMessageRequest.newBuilder().setName("name3373707").build();
      client.findDirectMessage(request);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void findGroupChatsTest() throws Exception {
    Space responsesElement = Space.newBuilder().build();
    FindGroupChatsResponse expectedResponse =
        FindGroupChatsResponse.newBuilder()
            .setNextPageToken("")
            .addAllSpaces(Arrays.asList(responsesElement))
            .build();
    mockChatService.addResponse(expectedResponse);

    FindGroupChatsRequest request =
        FindGroupChatsRequest.newBuilder()
            .addAllUsers(new ArrayList<String>())
            .setPageSize(883849137)
            .setPageToken("pageToken873572522")
            .setSpaceView(SpaceView.forNumber(0))
            .build();

    FindGroupChatsPagedResponse pagedListResponse = client.findGroupChats(request);

    List<Space> resources = Lists.newArrayList(pagedListResponse.iterateAll());

    Assert.assertEquals(1, resources.size());
    Assert.assertEquals(expectedResponse.getSpacesList().get(0), resources.get(0));

    List<AbstractMessage> actualRequests = mockChatService.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    FindGroupChatsRequest actualRequest = ((FindGroupChatsRequest) actualRequests.get(0));

    Assert.assertEquals(request.getUsersList(), actualRequest.getUsersList());
    Assert.assertEquals(request.getPageSize(), actualRequest.getPageSize());
    Assert.assertEquals(request.getPageToken(), actualRequest.getPageToken());
    Assert.assertEquals(request.getSpaceView(), actualRequest.getSpaceView());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void findGroupChatsExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockChatService.addException(exception);

    try {
      FindGroupChatsRequest request =
          FindGroupChatsRequest.newBuilder()
              .addAllUsers(new ArrayList<String>())
              .setPageSize(883849137)
              .setPageToken("pageToken873572522")
              .setSpaceView(SpaceView.forNumber(0))
              .build();
      client.findGroupChats(request);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void createMembershipTest() throws Exception {
    Membership expectedResponse =
        Membership.newBuilder()
            .setName(MembershipName.of("[SPACE]", "[MEMBER]").toString())
            .setCreateTime(Timestamp.newBuilder().build())
            .setDeleteTime(Timestamp.newBuilder().build())
            .build();
    mockChatService.addResponse(expectedResponse);

    SpaceName parent = SpaceName.of("[SPACE]");
    Membership membership = Membership.newBuilder().build();

    Membership actualResponse = client.createMembership(parent, membership);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockChatService.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    CreateMembershipRequest actualRequest = ((CreateMembershipRequest) actualRequests.get(0));

    Assert.assertEquals(parent.toString(), actualRequest.getParent());
    Assert.assertEquals(membership, actualRequest.getMembership());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void createMembershipExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockChatService.addException(exception);

    try {
      SpaceName parent = SpaceName.of("[SPACE]");
      Membership membership = Membership.newBuilder().build();
      client.createMembership(parent, membership);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void createMembershipTest2() throws Exception {
    Membership expectedResponse =
        Membership.newBuilder()
            .setName(MembershipName.of("[SPACE]", "[MEMBER]").toString())
            .setCreateTime(Timestamp.newBuilder().build())
            .setDeleteTime(Timestamp.newBuilder().build())
            .build();
    mockChatService.addResponse(expectedResponse);

    String parent = "parent-995424086";
    Membership membership = Membership.newBuilder().build();

    Membership actualResponse = client.createMembership(parent, membership);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockChatService.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    CreateMembershipRequest actualRequest = ((CreateMembershipRequest) actualRequests.get(0));

    Assert.assertEquals(parent, actualRequest.getParent());
    Assert.assertEquals(membership, actualRequest.getMembership());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void createMembershipExceptionTest2() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockChatService.addException(exception);

    try {
      String parent = "parent-995424086";
      Membership membership = Membership.newBuilder().build();
      client.createMembership(parent, membership);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void updateMembershipTest() throws Exception {
    Membership expectedResponse =
        Membership.newBuilder()
            .setName(MembershipName.of("[SPACE]", "[MEMBER]").toString())
            .setCreateTime(Timestamp.newBuilder().build())
            .setDeleteTime(Timestamp.newBuilder().build())
            .build();
    mockChatService.addResponse(expectedResponse);

    Membership membership = Membership.newBuilder().build();
    FieldMask updateMask = FieldMask.newBuilder().build();

    Membership actualResponse = client.updateMembership(membership, updateMask);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockChatService.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    UpdateMembershipRequest actualRequest = ((UpdateMembershipRequest) actualRequests.get(0));

    Assert.assertEquals(membership, actualRequest.getMembership());
    Assert.assertEquals(updateMask, actualRequest.getUpdateMask());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void updateMembershipExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockChatService.addException(exception);

    try {
      Membership membership = Membership.newBuilder().build();
      FieldMask updateMask = FieldMask.newBuilder().build();
      client.updateMembership(membership, updateMask);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void deleteMembershipTest() throws Exception {
    Membership expectedResponse =
        Membership.newBuilder()
            .setName(MembershipName.of("[SPACE]", "[MEMBER]").toString())
            .setCreateTime(Timestamp.newBuilder().build())
            .setDeleteTime(Timestamp.newBuilder().build())
            .build();
    mockChatService.addResponse(expectedResponse);

    MembershipName name = MembershipName.of("[SPACE]", "[MEMBER]");

    Membership actualResponse = client.deleteMembership(name);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockChatService.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    DeleteMembershipRequest actualRequest = ((DeleteMembershipRequest) actualRequests.get(0));

    Assert.assertEquals(name.toString(), actualRequest.getName());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void deleteMembershipExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockChatService.addException(exception);

    try {
      MembershipName name = MembershipName.of("[SPACE]", "[MEMBER]");
      client.deleteMembership(name);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void deleteMembershipTest2() throws Exception {
    Membership expectedResponse =
        Membership.newBuilder()
            .setName(MembershipName.of("[SPACE]", "[MEMBER]").toString())
            .setCreateTime(Timestamp.newBuilder().build())
            .setDeleteTime(Timestamp.newBuilder().build())
            .build();
    mockChatService.addResponse(expectedResponse);

    String name = "name3373707";

    Membership actualResponse = client.deleteMembership(name);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockChatService.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    DeleteMembershipRequest actualRequest = ((DeleteMembershipRequest) actualRequests.get(0));

    Assert.assertEquals(name, actualRequest.getName());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void deleteMembershipExceptionTest2() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockChatService.addException(exception);

    try {
      String name = "name3373707";
      client.deleteMembership(name);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void createReactionTest() throws Exception {
    Reaction expectedResponse =
        Reaction.newBuilder()
            .setName(ReactionName.of("[SPACE]", "[MESSAGE]", "[REACTION]").toString())
            .setUser(User.newBuilder().build())
            .setEmoji(Emoji.newBuilder().build())
            .build();
    mockChatService.addResponse(expectedResponse);

    MessageName parent = MessageName.of("[SPACE]", "[MESSAGE]");
    Reaction reaction = Reaction.newBuilder().build();

    Reaction actualResponse = client.createReaction(parent, reaction);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockChatService.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    CreateReactionRequest actualRequest = ((CreateReactionRequest) actualRequests.get(0));

    Assert.assertEquals(parent.toString(), actualRequest.getParent());
    Assert.assertEquals(reaction, actualRequest.getReaction());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void createReactionExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockChatService.addException(exception);

    try {
      MessageName parent = MessageName.of("[SPACE]", "[MESSAGE]");
      Reaction reaction = Reaction.newBuilder().build();
      client.createReaction(parent, reaction);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void createReactionTest2() throws Exception {
    Reaction expectedResponse =
        Reaction.newBuilder()
            .setName(ReactionName.of("[SPACE]", "[MESSAGE]", "[REACTION]").toString())
            .setUser(User.newBuilder().build())
            .setEmoji(Emoji.newBuilder().build())
            .build();
    mockChatService.addResponse(expectedResponse);

    String parent = "parent-995424086";
    Reaction reaction = Reaction.newBuilder().build();

    Reaction actualResponse = client.createReaction(parent, reaction);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockChatService.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    CreateReactionRequest actualRequest = ((CreateReactionRequest) actualRequests.get(0));

    Assert.assertEquals(parent, actualRequest.getParent());
    Assert.assertEquals(reaction, actualRequest.getReaction());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void createReactionExceptionTest2() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockChatService.addException(exception);

    try {
      String parent = "parent-995424086";
      Reaction reaction = Reaction.newBuilder().build();
      client.createReaction(parent, reaction);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void listReactionsTest() throws Exception {
    Reaction responsesElement = Reaction.newBuilder().build();
    ListReactionsResponse expectedResponse =
        ListReactionsResponse.newBuilder()
            .setNextPageToken("")
            .addAllReactions(Arrays.asList(responsesElement))
            .build();
    mockChatService.addResponse(expectedResponse);

    MessageName parent = MessageName.of("[SPACE]", "[MESSAGE]");

    ListReactionsPagedResponse pagedListResponse = client.listReactions(parent);

    List<Reaction> resources = Lists.newArrayList(pagedListResponse.iterateAll());

    Assert.assertEquals(1, resources.size());
    Assert.assertEquals(expectedResponse.getReactionsList().get(0), resources.get(0));

    List<AbstractMessage> actualRequests = mockChatService.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    ListReactionsRequest actualRequest = ((ListReactionsRequest) actualRequests.get(0));

    Assert.assertEquals(parent.toString(), actualRequest.getParent());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void listReactionsExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockChatService.addException(exception);

    try {
      MessageName parent = MessageName.of("[SPACE]", "[MESSAGE]");
      client.listReactions(parent);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void listReactionsTest2() throws Exception {
    Reaction responsesElement = Reaction.newBuilder().build();
    ListReactionsResponse expectedResponse =
        ListReactionsResponse.newBuilder()
            .setNextPageToken("")
            .addAllReactions(Arrays.asList(responsesElement))
            .build();
    mockChatService.addResponse(expectedResponse);

    String parent = "parent-995424086";

    ListReactionsPagedResponse pagedListResponse = client.listReactions(parent);

    List<Reaction> resources = Lists.newArrayList(pagedListResponse.iterateAll());

    Assert.assertEquals(1, resources.size());
    Assert.assertEquals(expectedResponse.getReactionsList().get(0), resources.get(0));

    List<AbstractMessage> actualRequests = mockChatService.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    ListReactionsRequest actualRequest = ((ListReactionsRequest) actualRequests.get(0));

    Assert.assertEquals(parent, actualRequest.getParent());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void listReactionsExceptionTest2() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockChatService.addException(exception);

    try {
      String parent = "parent-995424086";
      client.listReactions(parent);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void deleteReactionTest() throws Exception {
    Empty expectedResponse = Empty.newBuilder().build();
    mockChatService.addResponse(expectedResponse);

    ReactionName name = ReactionName.of("[SPACE]", "[MESSAGE]", "[REACTION]");

    client.deleteReaction(name);

    List<AbstractMessage> actualRequests = mockChatService.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    DeleteReactionRequest actualRequest = ((DeleteReactionRequest) actualRequests.get(0));

    Assert.assertEquals(name.toString(), actualRequest.getName());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void deleteReactionExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockChatService.addException(exception);

    try {
      ReactionName name = ReactionName.of("[SPACE]", "[MESSAGE]", "[REACTION]");
      client.deleteReaction(name);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void deleteReactionTest2() throws Exception {
    Empty expectedResponse = Empty.newBuilder().build();
    mockChatService.addResponse(expectedResponse);

    String name = "name3373707";

    client.deleteReaction(name);

    List<AbstractMessage> actualRequests = mockChatService.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    DeleteReactionRequest actualRequest = ((DeleteReactionRequest) actualRequests.get(0));

    Assert.assertEquals(name, actualRequest.getName());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void deleteReactionExceptionTest2() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockChatService.addException(exception);

    try {
      String name = "name3373707";
      client.deleteReaction(name);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void listMessagePinsTest() throws Exception {
    MessagePin responsesElement = MessagePin.newBuilder().build();
    ListMessagePinsResponse expectedResponse =
        ListMessagePinsResponse.newBuilder()
            .setNextPageToken("")
            .addAllMessagePins(Arrays.asList(responsesElement))
            .build();
    mockChatService.addResponse(expectedResponse);

    SpaceName parent = SpaceName.of("[SPACE]");

    ListMessagePinsPagedResponse pagedListResponse = client.listMessagePins(parent);

    List<MessagePin> resources = Lists.newArrayList(pagedListResponse.iterateAll());

    Assert.assertEquals(1, resources.size());
    Assert.assertEquals(expectedResponse.getMessagePinsList().get(0), resources.get(0));

    List<AbstractMessage> actualRequests = mockChatService.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    ListMessagePinsRequest actualRequest = ((ListMessagePinsRequest) actualRequests.get(0));

    Assert.assertEquals(parent.toString(), actualRequest.getParent());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void listMessagePinsExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockChatService.addException(exception);

    try {
      SpaceName parent = SpaceName.of("[SPACE]");
      client.listMessagePins(parent);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void listMessagePinsTest2() throws Exception {
    MessagePin responsesElement = MessagePin.newBuilder().build();
    ListMessagePinsResponse expectedResponse =
        ListMessagePinsResponse.newBuilder()
            .setNextPageToken("")
            .addAllMessagePins(Arrays.asList(responsesElement))
            .build();
    mockChatService.addResponse(expectedResponse);

    String parent = "parent-995424086";

    ListMessagePinsPagedResponse pagedListResponse = client.listMessagePins(parent);

    List<MessagePin> resources = Lists.newArrayList(pagedListResponse.iterateAll());

    Assert.assertEquals(1, resources.size());
    Assert.assertEquals(expectedResponse.getMessagePinsList().get(0), resources.get(0));

    List<AbstractMessage> actualRequests = mockChatService.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    ListMessagePinsRequest actualRequest = ((ListMessagePinsRequest) actualRequests.get(0));

    Assert.assertEquals(parent, actualRequest.getParent());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void listMessagePinsExceptionTest2() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockChatService.addException(exception);

    try {
      String parent = "parent-995424086";
      client.listMessagePins(parent);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void createMessagePinTest() throws Exception {
    MessagePin expectedResponse =
        MessagePin.newBuilder()
            .setName(MessagePinName.of("[SPACE]", "[MESSAGE_PIN]").toString())
            .setMessage(MessageName.of("[SPACE]", "[MESSAGE]").toString())
            .build();
    mockChatService.addResponse(expectedResponse);

    SpaceName parent = SpaceName.of("[SPACE]");
    MessagePin messagePin = MessagePin.newBuilder().build();

    MessagePin actualResponse = client.createMessagePin(parent, messagePin);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockChatService.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    CreateMessagePinRequest actualRequest = ((CreateMessagePinRequest) actualRequests.get(0));

    Assert.assertEquals(parent.toString(), actualRequest.getParent());
    Assert.assertEquals(messagePin, actualRequest.getMessagePin());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void createMessagePinExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockChatService.addException(exception);

    try {
      SpaceName parent = SpaceName.of("[SPACE]");
      MessagePin messagePin = MessagePin.newBuilder().build();
      client.createMessagePin(parent, messagePin);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void createMessagePinTest2() throws Exception {
    MessagePin expectedResponse =
        MessagePin.newBuilder()
            .setName(MessagePinName.of("[SPACE]", "[MESSAGE_PIN]").toString())
            .setMessage(MessageName.of("[SPACE]", "[MESSAGE]").toString())
            .build();
    mockChatService.addResponse(expectedResponse);

    String parent = "parent-995424086";
    MessagePin messagePin = MessagePin.newBuilder().build();

    MessagePin actualResponse = client.createMessagePin(parent, messagePin);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockChatService.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    CreateMessagePinRequest actualRequest = ((CreateMessagePinRequest) actualRequests.get(0));

    Assert.assertEquals(parent, actualRequest.getParent());
    Assert.assertEquals(messagePin, actualRequest.getMessagePin());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void createMessagePinExceptionTest2() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockChatService.addException(exception);

    try {
      String parent = "parent-995424086";
      MessagePin messagePin = MessagePin.newBuilder().build();
      client.createMessagePin(parent, messagePin);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void deleteMessagePinTest() throws Exception {
    Empty expectedResponse = Empty.newBuilder().build();
    mockChatService.addResponse(expectedResponse);

    MessagePinName name = MessagePinName.of("[SPACE]", "[MESSAGE_PIN]");

    client.deleteMessagePin(name);

    List<AbstractMessage> actualRequests = mockChatService.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    DeleteMessagePinRequest actualRequest = ((DeleteMessagePinRequest) actualRequests.get(0));

    Assert.assertEquals(name.toString(), actualRequest.getName());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void deleteMessagePinExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockChatService.addException(exception);

    try {
      MessagePinName name = MessagePinName.of("[SPACE]", "[MESSAGE_PIN]");
      client.deleteMessagePin(name);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void deleteMessagePinTest2() throws Exception {
    Empty expectedResponse = Empty.newBuilder().build();
    mockChatService.addResponse(expectedResponse);

    String name = "name3373707";

    client.deleteMessagePin(name);

    List<AbstractMessage> actualRequests = mockChatService.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    DeleteMessagePinRequest actualRequest = ((DeleteMessagePinRequest) actualRequests.get(0));

    Assert.assertEquals(name, actualRequest.getName());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void deleteMessagePinExceptionTest2() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockChatService.addException(exception);

    try {
      String name = "name3373707";
      client.deleteMessagePin(name);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void createCustomEmojiTest() throws Exception {
    CustomEmoji expectedResponse =
        CustomEmoji.newBuilder()
            .setName(CustomEmojiName.of("[CUSTOM_EMOJI]").toString())
            .setUid("uid115792")
            .setEmojiName("emojiName1686232049")
            .setTemporaryImageUri("temporaryImageUri-1892195454")
            .setPayload(CustomEmoji.CustomEmojiPayload.newBuilder().build())
            .build();
    mockChatService.addResponse(expectedResponse);

    CustomEmoji customEmoji = CustomEmoji.newBuilder().build();

    CustomEmoji actualResponse = client.createCustomEmoji(customEmoji);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockChatService.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    CreateCustomEmojiRequest actualRequest = ((CreateCustomEmojiRequest) actualRequests.get(0));

    Assert.assertEquals(customEmoji, actualRequest.getCustomEmoji());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void createCustomEmojiExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockChatService.addException(exception);

    try {
      CustomEmoji customEmoji = CustomEmoji.newBuilder().build();
      client.createCustomEmoji(customEmoji);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void getCustomEmojiTest() throws Exception {
    CustomEmoji expectedResponse =
        CustomEmoji.newBuilder()
            .setName(CustomEmojiName.of("[CUSTOM_EMOJI]").toString())
            .setUid("uid115792")
            .setEmojiName("emojiName1686232049")
            .setTemporaryImageUri("temporaryImageUri-1892195454")
            .setPayload(CustomEmoji.CustomEmojiPayload.newBuilder().build())
            .build();
    mockChatService.addResponse(expectedResponse);

    CustomEmojiName name = CustomEmojiName.of("[CUSTOM_EMOJI]");

    CustomEmoji actualResponse = client.getCustomEmoji(name);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockChatService.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    GetCustomEmojiRequest actualRequest = ((GetCustomEmojiRequest) actualRequests.get(0));

    Assert.assertEquals(name.toString(), actualRequest.getName());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void getCustomEmojiExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockChatService.addException(exception);

    try {
      CustomEmojiName name = CustomEmojiName.of("[CUSTOM_EMOJI]");
      client.getCustomEmoji(name);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void getCustomEmojiTest2() throws Exception {
    CustomEmoji expectedResponse =
        CustomEmoji.newBuilder()
            .setName(CustomEmojiName.of("[CUSTOM_EMOJI]").toString())
            .setUid("uid115792")
            .setEmojiName("emojiName1686232049")
            .setTemporaryImageUri("temporaryImageUri-1892195454")
            .setPayload(CustomEmoji.CustomEmojiPayload.newBuilder().build())
            .build();
    mockChatService.addResponse(expectedResponse);

    String name = "name3373707";

    CustomEmoji actualResponse = client.getCustomEmoji(name);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockChatService.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    GetCustomEmojiRequest actualRequest = ((GetCustomEmojiRequest) actualRequests.get(0));

    Assert.assertEquals(name, actualRequest.getName());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void getCustomEmojiExceptionTest2() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockChatService.addException(exception);

    try {
      String name = "name3373707";
      client.getCustomEmoji(name);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void listCustomEmojisTest() throws Exception {
    CustomEmoji responsesElement = CustomEmoji.newBuilder().build();
    ListCustomEmojisResponse expectedResponse =
        ListCustomEmojisResponse.newBuilder()
            .setNextPageToken("")
            .addAllCustomEmojis(Arrays.asList(responsesElement))
            .build();
    mockChatService.addResponse(expectedResponse);

    ListCustomEmojisPagedResponse pagedListResponse = client.listCustomEmojis();

    List<CustomEmoji> resources = Lists.newArrayList(pagedListResponse.iterateAll());

    Assert.assertEquals(1, resources.size());
    Assert.assertEquals(expectedResponse.getCustomEmojisList().get(0), resources.get(0));

    List<AbstractMessage> actualRequests = mockChatService.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    ListCustomEmojisRequest actualRequest = ((ListCustomEmojisRequest) actualRequests.get(0));

    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void listCustomEmojisExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockChatService.addException(exception);

    try {
      ListCustomEmojisRequest request =
          ListCustomEmojisRequest.newBuilder()
              .setPageSize(883849137)
              .setPageToken("pageToken873572522")
              .setFilter("filter-1274492040")
              .build();
      client.listCustomEmojis(request);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void deleteCustomEmojiTest() throws Exception {
    Empty expectedResponse = Empty.newBuilder().build();
    mockChatService.addResponse(expectedResponse);

    CustomEmojiName name = CustomEmojiName.of("[CUSTOM_EMOJI]");

    client.deleteCustomEmoji(name);

    List<AbstractMessage> actualRequests = mockChatService.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    DeleteCustomEmojiRequest actualRequest = ((DeleteCustomEmojiRequest) actualRequests.get(0));

    Assert.assertEquals(name.toString(), actualRequest.getName());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void deleteCustomEmojiExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockChatService.addException(exception);

    try {
      CustomEmojiName name = CustomEmojiName.of("[CUSTOM_EMOJI]");
      client.deleteCustomEmoji(name);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void deleteCustomEmojiTest2() throws Exception {
    Empty expectedResponse = Empty.newBuilder().build();
    mockChatService.addResponse(expectedResponse);

    String name = "name3373707";

    client.deleteCustomEmoji(name);

    List<AbstractMessage> actualRequests = mockChatService.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    DeleteCustomEmojiRequest actualRequest = ((DeleteCustomEmojiRequest) actualRequests.get(0));

    Assert.assertEquals(name, actualRequest.getName());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void deleteCustomEmojiExceptionTest2() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockChatService.addException(exception);

    try {
      String name = "name3373707";
      client.deleteCustomEmoji(name);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void getSpaceReadStateTest() throws Exception {
    SpaceReadState expectedResponse =
        SpaceReadState.newBuilder()
            .setName(SpaceReadStateName.of("[USER]", "[SPACE]").toString())
            .setLastReadTime(Timestamp.newBuilder().build())
            .build();
    mockChatService.addResponse(expectedResponse);

    SpaceReadStateName name = SpaceReadStateName.of("[USER]", "[SPACE]");

    SpaceReadState actualResponse = client.getSpaceReadState(name);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockChatService.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    GetSpaceReadStateRequest actualRequest = ((GetSpaceReadStateRequest) actualRequests.get(0));

    Assert.assertEquals(name.toString(), actualRequest.getName());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void getSpaceReadStateExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockChatService.addException(exception);

    try {
      SpaceReadStateName name = SpaceReadStateName.of("[USER]", "[SPACE]");
      client.getSpaceReadState(name);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void getSpaceReadStateTest2() throws Exception {
    SpaceReadState expectedResponse =
        SpaceReadState.newBuilder()
            .setName(SpaceReadStateName.of("[USER]", "[SPACE]").toString())
            .setLastReadTime(Timestamp.newBuilder().build())
            .build();
    mockChatService.addResponse(expectedResponse);

    String name = "name3373707";

    SpaceReadState actualResponse = client.getSpaceReadState(name);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockChatService.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    GetSpaceReadStateRequest actualRequest = ((GetSpaceReadStateRequest) actualRequests.get(0));

    Assert.assertEquals(name, actualRequest.getName());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void getSpaceReadStateExceptionTest2() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockChatService.addException(exception);

    try {
      String name = "name3373707";
      client.getSpaceReadState(name);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void updateSpaceReadStateTest() throws Exception {
    SpaceReadState expectedResponse =
        SpaceReadState.newBuilder()
            .setName(SpaceReadStateName.of("[USER]", "[SPACE]").toString())
            .setLastReadTime(Timestamp.newBuilder().build())
            .build();
    mockChatService.addResponse(expectedResponse);

    SpaceReadState spaceReadState = SpaceReadState.newBuilder().build();
    FieldMask updateMask = FieldMask.newBuilder().build();

    SpaceReadState actualResponse = client.updateSpaceReadState(spaceReadState, updateMask);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockChatService.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    UpdateSpaceReadStateRequest actualRequest =
        ((UpdateSpaceReadStateRequest) actualRequests.get(0));

    Assert.assertEquals(spaceReadState, actualRequest.getSpaceReadState());
    Assert.assertEquals(updateMask, actualRequest.getUpdateMask());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void updateSpaceReadStateExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockChatService.addException(exception);

    try {
      SpaceReadState spaceReadState = SpaceReadState.newBuilder().build();
      FieldMask updateMask = FieldMask.newBuilder().build();
      client.updateSpaceReadState(spaceReadState, updateMask);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void updateThreadReadStateTest() throws Exception {
    ThreadReadState expectedResponse =
        ThreadReadState.newBuilder()
            .setName(ThreadReadStateName.of("[USER]", "[SPACE]", "[THREAD]").toString())
            .setLastReadTime(Timestamp.newBuilder().build())
            .build();
    mockChatService.addResponse(expectedResponse);

    ThreadReadState threadReadState = ThreadReadState.newBuilder().build();
    FieldMask updateMask = FieldMask.newBuilder().build();

    ThreadReadState actualResponse = client.updateThreadReadState(threadReadState, updateMask);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockChatService.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    UpdateThreadReadStateRequest actualRequest =
        ((UpdateThreadReadStateRequest) actualRequests.get(0));

    Assert.assertEquals(threadReadState, actualRequest.getThreadReadState());
    Assert.assertEquals(updateMask, actualRequest.getUpdateMask());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void updateThreadReadStateExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockChatService.addException(exception);

    try {
      ThreadReadState threadReadState = ThreadReadState.newBuilder().build();
      FieldMask updateMask = FieldMask.newBuilder().build();
      client.updateThreadReadState(threadReadState, updateMask);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void getThreadReadStateTest() throws Exception {
    ThreadReadState expectedResponse =
        ThreadReadState.newBuilder()
            .setName(ThreadReadStateName.of("[USER]", "[SPACE]", "[THREAD]").toString())
            .setLastReadTime(Timestamp.newBuilder().build())
            .build();
    mockChatService.addResponse(expectedResponse);

    ThreadReadStateName name = ThreadReadStateName.of("[USER]", "[SPACE]", "[THREAD]");

    ThreadReadState actualResponse = client.getThreadReadState(name);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockChatService.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    GetThreadReadStateRequest actualRequest = ((GetThreadReadStateRequest) actualRequests.get(0));

    Assert.assertEquals(name.toString(), actualRequest.getName());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void getThreadReadStateExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockChatService.addException(exception);

    try {
      ThreadReadStateName name = ThreadReadStateName.of("[USER]", "[SPACE]", "[THREAD]");
      client.getThreadReadState(name);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void getThreadReadStateTest2() throws Exception {
    ThreadReadState expectedResponse =
        ThreadReadState.newBuilder()
            .setName(ThreadReadStateName.of("[USER]", "[SPACE]", "[THREAD]").toString())
            .setLastReadTime(Timestamp.newBuilder().build())
            .build();
    mockChatService.addResponse(expectedResponse);

    String name = "name3373707";

    ThreadReadState actualResponse = client.getThreadReadState(name);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockChatService.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    GetThreadReadStateRequest actualRequest = ((GetThreadReadStateRequest) actualRequests.get(0));

    Assert.assertEquals(name, actualRequest.getName());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void getThreadReadStateExceptionTest2() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockChatService.addException(exception);

    try {
      String name = "name3373707";
      client.getThreadReadState(name);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void getThreadTest() throws Exception {
    Thread expectedResponse =
        Thread.newBuilder()
            .setName(ThreadName.of("[SPACE]", "[THREAD]").toString())
            .setThreadKey("threadKey-1562254347")
            .setThreadMetadata(ThreadMetadata.newBuilder().build())
            .build();
    mockChatService.addResponse(expectedResponse);

    ThreadName name = ThreadName.of("[SPACE]", "[THREAD]");

    Thread actualResponse = client.getThread(name);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockChatService.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    GetThreadRequest actualRequest = ((GetThreadRequest) actualRequests.get(0));

    Assert.assertEquals(name.toString(), actualRequest.getName());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void getThreadExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockChatService.addException(exception);

    try {
      ThreadName name = ThreadName.of("[SPACE]", "[THREAD]");
      client.getThread(name);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void getThreadTest2() throws Exception {
    Thread expectedResponse =
        Thread.newBuilder()
            .setName(ThreadName.of("[SPACE]", "[THREAD]").toString())
            .setThreadKey("threadKey-1562254347")
            .setThreadMetadata(ThreadMetadata.newBuilder().build())
            .build();
    mockChatService.addResponse(expectedResponse);

    String name = "name3373707";

    Thread actualResponse = client.getThread(name);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockChatService.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    GetThreadRequest actualRequest = ((GetThreadRequest) actualRequests.get(0));

    Assert.assertEquals(name, actualRequest.getName());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void getThreadExceptionTest2() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockChatService.addException(exception);

    try {
      String name = "name3373707";
      client.getThread(name);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void updateThreadTest() throws Exception {
    Thread expectedResponse =
        Thread.newBuilder()
            .setName(ThreadName.of("[SPACE]", "[THREAD]").toString())
            .setThreadKey("threadKey-1562254347")
            .setThreadMetadata(ThreadMetadata.newBuilder().build())
            .build();
    mockChatService.addResponse(expectedResponse);

    Thread thread = Thread.newBuilder().build();
    FieldMask updateMask = FieldMask.newBuilder().build();

    Thread actualResponse = client.updateThread(thread, updateMask);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockChatService.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    UpdateThreadRequest actualRequest = ((UpdateThreadRequest) actualRequests.get(0));

    Assert.assertEquals(thread, actualRequest.getThread());
    Assert.assertEquals(updateMask, actualRequest.getUpdateMask());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void updateThreadExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockChatService.addException(exception);

    try {
      Thread thread = Thread.newBuilder().build();
      FieldMask updateMask = FieldMask.newBuilder().build();
      client.updateThread(thread, updateMask);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void listThreadsTest() throws Exception {
    Thread responsesElement = Thread.newBuilder().build();
    ListThreadsResponse expectedResponse =
        ListThreadsResponse.newBuilder()
            .setNextPageToken("")
            .addAllThreads(Arrays.asList(responsesElement))
            .build();
    mockChatService.addResponse(expectedResponse);

    SpaceName parent = SpaceName.of("[SPACE]");

    ListThreadsPagedResponse pagedListResponse = client.listThreads(parent);

    List<Thread> resources = Lists.newArrayList(pagedListResponse.iterateAll());

    Assert.assertEquals(1, resources.size());
    Assert.assertEquals(expectedResponse.getThreadsList().get(0), resources.get(0));

    List<AbstractMessage> actualRequests = mockChatService.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    ListThreadsRequest actualRequest = ((ListThreadsRequest) actualRequests.get(0));

    Assert.assertEquals(parent.toString(), actualRequest.getParent());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void listThreadsExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockChatService.addException(exception);

    try {
      SpaceName parent = SpaceName.of("[SPACE]");
      client.listThreads(parent);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void listThreadsTest2() throws Exception {
    Thread responsesElement = Thread.newBuilder().build();
    ListThreadsResponse expectedResponse =
        ListThreadsResponse.newBuilder()
            .setNextPageToken("")
            .addAllThreads(Arrays.asList(responsesElement))
            .build();
    mockChatService.addResponse(expectedResponse);

    String parent = "parent-995424086";

    ListThreadsPagedResponse pagedListResponse = client.listThreads(parent);

    List<Thread> resources = Lists.newArrayList(pagedListResponse.iterateAll());

    Assert.assertEquals(1, resources.size());
    Assert.assertEquals(expectedResponse.getThreadsList().get(0), resources.get(0));

    List<AbstractMessage> actualRequests = mockChatService.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    ListThreadsRequest actualRequest = ((ListThreadsRequest) actualRequests.get(0));

    Assert.assertEquals(parent, actualRequest.getParent());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void listThreadsExceptionTest2() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockChatService.addException(exception);

    try {
      String parent = "parent-995424086";
      client.listThreads(parent);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void getAvailabilityTest() throws Exception {
    Availability expectedResponse =
        Availability.newBuilder()
            .setName(AvailabilityName.of("[USER]").toString())
            .setCustomStatus(CustomStatus.newBuilder().build())
            .build();
    mockChatService.addResponse(expectedResponse);

    AvailabilityName name = AvailabilityName.of("[USER]");

    Availability actualResponse = client.getAvailability(name);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockChatService.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    GetAvailabilityRequest actualRequest = ((GetAvailabilityRequest) actualRequests.get(0));

    Assert.assertEquals(name.toString(), actualRequest.getName());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void getAvailabilityExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockChatService.addException(exception);

    try {
      AvailabilityName name = AvailabilityName.of("[USER]");
      client.getAvailability(name);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void getAvailabilityTest2() throws Exception {
    Availability expectedResponse =
        Availability.newBuilder()
            .setName(AvailabilityName.of("[USER]").toString())
            .setCustomStatus(CustomStatus.newBuilder().build())
            .build();
    mockChatService.addResponse(expectedResponse);

    String name = "name3373707";

    Availability actualResponse = client.getAvailability(name);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockChatService.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    GetAvailabilityRequest actualRequest = ((GetAvailabilityRequest) actualRequests.get(0));

    Assert.assertEquals(name, actualRequest.getName());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void getAvailabilityExceptionTest2() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockChatService.addException(exception);

    try {
      String name = "name3373707";
      client.getAvailability(name);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void markAsActiveTest() throws Exception {
    Availability expectedResponse =
        Availability.newBuilder()
            .setName(AvailabilityName.of("[USER]").toString())
            .setCustomStatus(CustomStatus.newBuilder().build())
            .build();
    mockChatService.addResponse(expectedResponse);

    MarkAsActiveRequest request =
        MarkAsActiveRequest.newBuilder().setName(AvailabilityName.of("[USER]").toString()).build();

    Availability actualResponse = client.markAsActive(request);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockChatService.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    MarkAsActiveRequest actualRequest = ((MarkAsActiveRequest) actualRequests.get(0));

    Assert.assertEquals(request.getName(), actualRequest.getName());
    Assert.assertEquals(request.getExpireTime(), actualRequest.getExpireTime());
    Assert.assertEquals(request.getTtl(), actualRequest.getTtl());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void markAsActiveExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockChatService.addException(exception);

    try {
      MarkAsActiveRequest request =
          MarkAsActiveRequest.newBuilder()
              .setName(AvailabilityName.of("[USER]").toString())
              .build();
      client.markAsActive(request);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void markAsAwayTest() throws Exception {
    Availability expectedResponse =
        Availability.newBuilder()
            .setName(AvailabilityName.of("[USER]").toString())
            .setCustomStatus(CustomStatus.newBuilder().build())
            .build();
    mockChatService.addResponse(expectedResponse);

    MarkAsAwayRequest request =
        MarkAsAwayRequest.newBuilder().setName(AvailabilityName.of("[USER]").toString()).build();

    Availability actualResponse = client.markAsAway(request);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockChatService.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    MarkAsAwayRequest actualRequest = ((MarkAsAwayRequest) actualRequests.get(0));

    Assert.assertEquals(request.getName(), actualRequest.getName());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void markAsAwayExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockChatService.addException(exception);

    try {
      MarkAsAwayRequest request =
          MarkAsAwayRequest.newBuilder().setName(AvailabilityName.of("[USER]").toString()).build();
      client.markAsAway(request);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void markAsDoNotDisturbTest() throws Exception {
    Availability expectedResponse =
        Availability.newBuilder()
            .setName(AvailabilityName.of("[USER]").toString())
            .setCustomStatus(CustomStatus.newBuilder().build())
            .build();
    mockChatService.addResponse(expectedResponse);

    MarkAsDoNotDisturbRequest request =
        MarkAsDoNotDisturbRequest.newBuilder()
            .setName(AvailabilityName.of("[USER]").toString())
            .build();

    Availability actualResponse = client.markAsDoNotDisturb(request);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockChatService.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    MarkAsDoNotDisturbRequest actualRequest = ((MarkAsDoNotDisturbRequest) actualRequests.get(0));

    Assert.assertEquals(request.getName(), actualRequest.getName());
    Assert.assertEquals(request.getExpireTime(), actualRequest.getExpireTime());
    Assert.assertEquals(request.getTtl(), actualRequest.getTtl());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void markAsDoNotDisturbExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockChatService.addException(exception);

    try {
      MarkAsDoNotDisturbRequest request =
          MarkAsDoNotDisturbRequest.newBuilder()
              .setName(AvailabilityName.of("[USER]").toString())
              .build();
      client.markAsDoNotDisturb(request);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void updateAvailabilityTest() throws Exception {
    Availability expectedResponse =
        Availability.newBuilder()
            .setName(AvailabilityName.of("[USER]").toString())
            .setCustomStatus(CustomStatus.newBuilder().build())
            .build();
    mockChatService.addResponse(expectedResponse);

    Availability availability = Availability.newBuilder().build();
    FieldMask updateMask = FieldMask.newBuilder().build();

    Availability actualResponse = client.updateAvailability(availability, updateMask);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockChatService.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    UpdateAvailabilityRequest actualRequest = ((UpdateAvailabilityRequest) actualRequests.get(0));

    Assert.assertEquals(availability, actualRequest.getAvailability());
    Assert.assertEquals(updateMask, actualRequest.getUpdateMask());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void updateAvailabilityExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockChatService.addException(exception);

    try {
      Availability availability = Availability.newBuilder().build();
      FieldMask updateMask = FieldMask.newBuilder().build();
      client.updateAvailability(availability, updateMask);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void getSpaceEventTest() throws Exception {
    SpaceEvent expectedResponse =
        SpaceEvent.newBuilder()
            .setName(SpaceEventName.of("[SPACE]", "[SPACE_EVENT]").toString())
            .setEventTime(Timestamp.newBuilder().build())
            .setEventType("eventType31430900")
            .build();
    mockChatService.addResponse(expectedResponse);

    SpaceEventName name = SpaceEventName.of("[SPACE]", "[SPACE_EVENT]");

    SpaceEvent actualResponse = client.getSpaceEvent(name);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockChatService.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    GetSpaceEventRequest actualRequest = ((GetSpaceEventRequest) actualRequests.get(0));

    Assert.assertEquals(name.toString(), actualRequest.getName());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void getSpaceEventExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockChatService.addException(exception);

    try {
      SpaceEventName name = SpaceEventName.of("[SPACE]", "[SPACE_EVENT]");
      client.getSpaceEvent(name);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void getSpaceEventTest2() throws Exception {
    SpaceEvent expectedResponse =
        SpaceEvent.newBuilder()
            .setName(SpaceEventName.of("[SPACE]", "[SPACE_EVENT]").toString())
            .setEventTime(Timestamp.newBuilder().build())
            .setEventType("eventType31430900")
            .build();
    mockChatService.addResponse(expectedResponse);

    String name = "name3373707";

    SpaceEvent actualResponse = client.getSpaceEvent(name);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockChatService.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    GetSpaceEventRequest actualRequest = ((GetSpaceEventRequest) actualRequests.get(0));

    Assert.assertEquals(name, actualRequest.getName());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void getSpaceEventExceptionTest2() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockChatService.addException(exception);

    try {
      String name = "name3373707";
      client.getSpaceEvent(name);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void listSpaceEventsTest() throws Exception {
    SpaceEvent responsesElement = SpaceEvent.newBuilder().build();
    ListSpaceEventsResponse expectedResponse =
        ListSpaceEventsResponse.newBuilder()
            .setNextPageToken("")
            .addAllSpaceEvents(Arrays.asList(responsesElement))
            .build();
    mockChatService.addResponse(expectedResponse);

    SpaceName parent = SpaceName.of("[SPACE]");
    String filter = "filter-1274492040";

    ListSpaceEventsPagedResponse pagedListResponse = client.listSpaceEvents(parent, filter);

    List<SpaceEvent> resources = Lists.newArrayList(pagedListResponse.iterateAll());

    Assert.assertEquals(1, resources.size());
    Assert.assertEquals(expectedResponse.getSpaceEventsList().get(0), resources.get(0));

    List<AbstractMessage> actualRequests = mockChatService.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    ListSpaceEventsRequest actualRequest = ((ListSpaceEventsRequest) actualRequests.get(0));

    Assert.assertEquals(parent.toString(), actualRequest.getParent());
    Assert.assertEquals(filter, actualRequest.getFilter());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void listSpaceEventsExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockChatService.addException(exception);

    try {
      SpaceName parent = SpaceName.of("[SPACE]");
      String filter = "filter-1274492040";
      client.listSpaceEvents(parent, filter);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void listSpaceEventsTest2() throws Exception {
    SpaceEvent responsesElement = SpaceEvent.newBuilder().build();
    ListSpaceEventsResponse expectedResponse =
        ListSpaceEventsResponse.newBuilder()
            .setNextPageToken("")
            .addAllSpaceEvents(Arrays.asList(responsesElement))
            .build();
    mockChatService.addResponse(expectedResponse);

    String parent = "parent-995424086";
    String filter = "filter-1274492040";

    ListSpaceEventsPagedResponse pagedListResponse = client.listSpaceEvents(parent, filter);

    List<SpaceEvent> resources = Lists.newArrayList(pagedListResponse.iterateAll());

    Assert.assertEquals(1, resources.size());
    Assert.assertEquals(expectedResponse.getSpaceEventsList().get(0), resources.get(0));

    List<AbstractMessage> actualRequests = mockChatService.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    ListSpaceEventsRequest actualRequest = ((ListSpaceEventsRequest) actualRequests.get(0));

    Assert.assertEquals(parent, actualRequest.getParent());
    Assert.assertEquals(filter, actualRequest.getFilter());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void listSpaceEventsExceptionTest2() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockChatService.addException(exception);

    try {
      String parent = "parent-995424086";
      String filter = "filter-1274492040";
      client.listSpaceEvents(parent, filter);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void getSpaceNotificationSettingTest() throws Exception {
    SpaceNotificationSetting expectedResponse =
        SpaceNotificationSetting.newBuilder()
            .setName(SpaceNotificationSettingName.of("[USER]", "[SPACE]").toString())
            .build();
    mockChatService.addResponse(expectedResponse);

    SpaceNotificationSettingName name = SpaceNotificationSettingName.of("[USER]", "[SPACE]");

    SpaceNotificationSetting actualResponse = client.getSpaceNotificationSetting(name);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockChatService.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    GetSpaceNotificationSettingRequest actualRequest =
        ((GetSpaceNotificationSettingRequest) actualRequests.get(0));

    Assert.assertEquals(name.toString(), actualRequest.getName());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void getSpaceNotificationSettingExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockChatService.addException(exception);

    try {
      SpaceNotificationSettingName name = SpaceNotificationSettingName.of("[USER]", "[SPACE]");
      client.getSpaceNotificationSetting(name);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void getSpaceNotificationSettingTest2() throws Exception {
    SpaceNotificationSetting expectedResponse =
        SpaceNotificationSetting.newBuilder()
            .setName(SpaceNotificationSettingName.of("[USER]", "[SPACE]").toString())
            .build();
    mockChatService.addResponse(expectedResponse);

    String name = "name3373707";

    SpaceNotificationSetting actualResponse = client.getSpaceNotificationSetting(name);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockChatService.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    GetSpaceNotificationSettingRequest actualRequest =
        ((GetSpaceNotificationSettingRequest) actualRequests.get(0));

    Assert.assertEquals(name, actualRequest.getName());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void getSpaceNotificationSettingExceptionTest2() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockChatService.addException(exception);

    try {
      String name = "name3373707";
      client.getSpaceNotificationSetting(name);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void updateSpaceNotificationSettingTest() throws Exception {
    SpaceNotificationSetting expectedResponse =
        SpaceNotificationSetting.newBuilder()
            .setName(SpaceNotificationSettingName.of("[USER]", "[SPACE]").toString())
            .build();
    mockChatService.addResponse(expectedResponse);

    SpaceNotificationSetting spaceNotificationSetting =
        SpaceNotificationSetting.newBuilder().build();
    FieldMask updateMask = FieldMask.newBuilder().build();

    SpaceNotificationSetting actualResponse =
        client.updateSpaceNotificationSetting(spaceNotificationSetting, updateMask);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockChatService.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    UpdateSpaceNotificationSettingRequest actualRequest =
        ((UpdateSpaceNotificationSettingRequest) actualRequests.get(0));

    Assert.assertEquals(spaceNotificationSetting, actualRequest.getSpaceNotificationSetting());
    Assert.assertEquals(updateMask, actualRequest.getUpdateMask());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void updateSpaceNotificationSettingExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockChatService.addException(exception);

    try {
      SpaceNotificationSetting spaceNotificationSetting =
          SpaceNotificationSetting.newBuilder().build();
      FieldMask updateMask = FieldMask.newBuilder().build();
      client.updateSpaceNotificationSetting(spaceNotificationSetting, updateMask);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void createSectionTest() throws Exception {
    Section expectedResponse =
        Section.newBuilder()
            .setName(SectionName.of("[USER]", "[SECTION]").toString())
            .setDisplayName("displayName1714148973")
            .setSortOrder(-374296211)
            .build();
    mockChatService.addResponse(expectedResponse);

    UserName parent = UserName.of("[USER]");
    Section section = Section.newBuilder().build();

    Section actualResponse = client.createSection(parent, section);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockChatService.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    CreateSectionRequest actualRequest = ((CreateSectionRequest) actualRequests.get(0));

    Assert.assertEquals(parent.toString(), actualRequest.getParent());
    Assert.assertEquals(section, actualRequest.getSection());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void createSectionExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockChatService.addException(exception);

    try {
      UserName parent = UserName.of("[USER]");
      Section section = Section.newBuilder().build();
      client.createSection(parent, section);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void createSectionTest2() throws Exception {
    Section expectedResponse =
        Section.newBuilder()
            .setName(SectionName.of("[USER]", "[SECTION]").toString())
            .setDisplayName("displayName1714148973")
            .setSortOrder(-374296211)
            .build();
    mockChatService.addResponse(expectedResponse);

    String parent = "parent-995424086";
    Section section = Section.newBuilder().build();

    Section actualResponse = client.createSection(parent, section);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockChatService.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    CreateSectionRequest actualRequest = ((CreateSectionRequest) actualRequests.get(0));

    Assert.assertEquals(parent, actualRequest.getParent());
    Assert.assertEquals(section, actualRequest.getSection());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void createSectionExceptionTest2() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockChatService.addException(exception);

    try {
      String parent = "parent-995424086";
      Section section = Section.newBuilder().build();
      client.createSection(parent, section);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void deleteSectionTest() throws Exception {
    Empty expectedResponse = Empty.newBuilder().build();
    mockChatService.addResponse(expectedResponse);

    SectionName name = SectionName.of("[USER]", "[SECTION]");

    client.deleteSection(name);

    List<AbstractMessage> actualRequests = mockChatService.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    DeleteSectionRequest actualRequest = ((DeleteSectionRequest) actualRequests.get(0));

    Assert.assertEquals(name.toString(), actualRequest.getName());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void deleteSectionExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockChatService.addException(exception);

    try {
      SectionName name = SectionName.of("[USER]", "[SECTION]");
      client.deleteSection(name);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void deleteSectionTest2() throws Exception {
    Empty expectedResponse = Empty.newBuilder().build();
    mockChatService.addResponse(expectedResponse);

    String name = "name3373707";

    client.deleteSection(name);

    List<AbstractMessage> actualRequests = mockChatService.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    DeleteSectionRequest actualRequest = ((DeleteSectionRequest) actualRequests.get(0));

    Assert.assertEquals(name, actualRequest.getName());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void deleteSectionExceptionTest2() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockChatService.addException(exception);

    try {
      String name = "name3373707";
      client.deleteSection(name);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void updateSectionTest() throws Exception {
    Section expectedResponse =
        Section.newBuilder()
            .setName(SectionName.of("[USER]", "[SECTION]").toString())
            .setDisplayName("displayName1714148973")
            .setSortOrder(-374296211)
            .build();
    mockChatService.addResponse(expectedResponse);

    Section section = Section.newBuilder().build();
    FieldMask updateMask = FieldMask.newBuilder().build();

    Section actualResponse = client.updateSection(section, updateMask);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockChatService.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    UpdateSectionRequest actualRequest = ((UpdateSectionRequest) actualRequests.get(0));

    Assert.assertEquals(section, actualRequest.getSection());
    Assert.assertEquals(updateMask, actualRequest.getUpdateMask());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void updateSectionExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockChatService.addException(exception);

    try {
      Section section = Section.newBuilder().build();
      FieldMask updateMask = FieldMask.newBuilder().build();
      client.updateSection(section, updateMask);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void listSectionsTest() throws Exception {
    Section responsesElement = Section.newBuilder().build();
    ListSectionsResponse expectedResponse =
        ListSectionsResponse.newBuilder()
            .setNextPageToken("")
            .addAllSections(Arrays.asList(responsesElement))
            .build();
    mockChatService.addResponse(expectedResponse);

    UserName parent = UserName.of("[USER]");

    ListSectionsPagedResponse pagedListResponse = client.listSections(parent);

    List<Section> resources = Lists.newArrayList(pagedListResponse.iterateAll());

    Assert.assertEquals(1, resources.size());
    Assert.assertEquals(expectedResponse.getSectionsList().get(0), resources.get(0));

    List<AbstractMessage> actualRequests = mockChatService.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    ListSectionsRequest actualRequest = ((ListSectionsRequest) actualRequests.get(0));

    Assert.assertEquals(parent.toString(), actualRequest.getParent());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void listSectionsExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockChatService.addException(exception);

    try {
      UserName parent = UserName.of("[USER]");
      client.listSections(parent);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void listSectionsTest2() throws Exception {
    Section responsesElement = Section.newBuilder().build();
    ListSectionsResponse expectedResponse =
        ListSectionsResponse.newBuilder()
            .setNextPageToken("")
            .addAllSections(Arrays.asList(responsesElement))
            .build();
    mockChatService.addResponse(expectedResponse);

    String parent = "parent-995424086";

    ListSectionsPagedResponse pagedListResponse = client.listSections(parent);

    List<Section> resources = Lists.newArrayList(pagedListResponse.iterateAll());

    Assert.assertEquals(1, resources.size());
    Assert.assertEquals(expectedResponse.getSectionsList().get(0), resources.get(0));

    List<AbstractMessage> actualRequests = mockChatService.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    ListSectionsRequest actualRequest = ((ListSectionsRequest) actualRequests.get(0));

    Assert.assertEquals(parent, actualRequest.getParent());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void listSectionsExceptionTest2() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockChatService.addException(exception);

    try {
      String parent = "parent-995424086";
      client.listSections(parent);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void positionSectionTest() throws Exception {
    PositionSectionResponse expectedResponse =
        PositionSectionResponse.newBuilder().setSection(Section.newBuilder().build()).build();
    mockChatService.addResponse(expectedResponse);

    PositionSectionRequest request =
        PositionSectionRequest.newBuilder()
            .setName(SectionName.of("[USER]", "[SECTION]").toString())
            .build();

    PositionSectionResponse actualResponse = client.positionSection(request);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockChatService.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    PositionSectionRequest actualRequest = ((PositionSectionRequest) actualRequests.get(0));

    Assert.assertEquals(request.getName(), actualRequest.getName());
    Assert.assertEquals(request.getSortOrder(), actualRequest.getSortOrder());
    Assert.assertEquals(request.getRelativePosition(), actualRequest.getRelativePosition());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void positionSectionExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockChatService.addException(exception);

    try {
      PositionSectionRequest request =
          PositionSectionRequest.newBuilder()
              .setName(SectionName.of("[USER]", "[SECTION]").toString())
              .build();
      client.positionSection(request);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void listSectionItemsTest() throws Exception {
    SectionItem responsesElement = SectionItem.newBuilder().build();
    ListSectionItemsResponse expectedResponse =
        ListSectionItemsResponse.newBuilder()
            .setNextPageToken("")
            .addAllSectionItems(Arrays.asList(responsesElement))
            .build();
    mockChatService.addResponse(expectedResponse);

    SectionName parent = SectionName.of("[USER]", "[SECTION]");

    ListSectionItemsPagedResponse pagedListResponse = client.listSectionItems(parent);

    List<SectionItem> resources = Lists.newArrayList(pagedListResponse.iterateAll());

    Assert.assertEquals(1, resources.size());
    Assert.assertEquals(expectedResponse.getSectionItemsList().get(0), resources.get(0));

    List<AbstractMessage> actualRequests = mockChatService.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    ListSectionItemsRequest actualRequest = ((ListSectionItemsRequest) actualRequests.get(0));

    Assert.assertEquals(parent.toString(), actualRequest.getParent());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void listSectionItemsExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockChatService.addException(exception);

    try {
      SectionName parent = SectionName.of("[USER]", "[SECTION]");
      client.listSectionItems(parent);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void listSectionItemsTest2() throws Exception {
    SectionItem responsesElement = SectionItem.newBuilder().build();
    ListSectionItemsResponse expectedResponse =
        ListSectionItemsResponse.newBuilder()
            .setNextPageToken("")
            .addAllSectionItems(Arrays.asList(responsesElement))
            .build();
    mockChatService.addResponse(expectedResponse);

    String parent = "parent-995424086";

    ListSectionItemsPagedResponse pagedListResponse = client.listSectionItems(parent);

    List<SectionItem> resources = Lists.newArrayList(pagedListResponse.iterateAll());

    Assert.assertEquals(1, resources.size());
    Assert.assertEquals(expectedResponse.getSectionItemsList().get(0), resources.get(0));

    List<AbstractMessage> actualRequests = mockChatService.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    ListSectionItemsRequest actualRequest = ((ListSectionItemsRequest) actualRequests.get(0));

    Assert.assertEquals(parent, actualRequest.getParent());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void listSectionItemsExceptionTest2() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockChatService.addException(exception);

    try {
      String parent = "parent-995424086";
      client.listSectionItems(parent);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void moveSectionItemTest() throws Exception {
    MoveSectionItemResponse expectedResponse =
        MoveSectionItemResponse.newBuilder()
            .setSectionItem(SectionItem.newBuilder().build())
            .build();
    mockChatService.addResponse(expectedResponse);

    SectionItemName name = SectionItemName.of("[USER]", "[SECTION]", "[ITEM]");
    SectionName targetSection = SectionName.of("[USER]", "[SECTION]");

    MoveSectionItemResponse actualResponse = client.moveSectionItem(name, targetSection);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockChatService.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    MoveSectionItemRequest actualRequest = ((MoveSectionItemRequest) actualRequests.get(0));

    Assert.assertEquals(name.toString(), actualRequest.getName());
    Assert.assertEquals(targetSection.toString(), actualRequest.getTargetSection());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void moveSectionItemExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockChatService.addException(exception);

    try {
      SectionItemName name = SectionItemName.of("[USER]", "[SECTION]", "[ITEM]");
      SectionName targetSection = SectionName.of("[USER]", "[SECTION]");
      client.moveSectionItem(name, targetSection);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void moveSectionItemTest2() throws Exception {
    MoveSectionItemResponse expectedResponse =
        MoveSectionItemResponse.newBuilder()
            .setSectionItem(SectionItem.newBuilder().build())
            .build();
    mockChatService.addResponse(expectedResponse);

    SectionItemName name = SectionItemName.of("[USER]", "[SECTION]", "[ITEM]");
    String targetSection = "targetSection-20778988";

    MoveSectionItemResponse actualResponse = client.moveSectionItem(name, targetSection);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockChatService.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    MoveSectionItemRequest actualRequest = ((MoveSectionItemRequest) actualRequests.get(0));

    Assert.assertEquals(name.toString(), actualRequest.getName());
    Assert.assertEquals(targetSection, actualRequest.getTargetSection());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void moveSectionItemExceptionTest2() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockChatService.addException(exception);

    try {
      SectionItemName name = SectionItemName.of("[USER]", "[SECTION]", "[ITEM]");
      String targetSection = "targetSection-20778988";
      client.moveSectionItem(name, targetSection);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void moveSectionItemTest3() throws Exception {
    MoveSectionItemResponse expectedResponse =
        MoveSectionItemResponse.newBuilder()
            .setSectionItem(SectionItem.newBuilder().build())
            .build();
    mockChatService.addResponse(expectedResponse);

    String name = "name3373707";
    SectionName targetSection = SectionName.of("[USER]", "[SECTION]");

    MoveSectionItemResponse actualResponse = client.moveSectionItem(name, targetSection);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockChatService.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    MoveSectionItemRequest actualRequest = ((MoveSectionItemRequest) actualRequests.get(0));

    Assert.assertEquals(name, actualRequest.getName());
    Assert.assertEquals(targetSection.toString(), actualRequest.getTargetSection());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void moveSectionItemExceptionTest3() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockChatService.addException(exception);

    try {
      String name = "name3373707";
      SectionName targetSection = SectionName.of("[USER]", "[SECTION]");
      client.moveSectionItem(name, targetSection);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void moveSectionItemTest4() throws Exception {
    MoveSectionItemResponse expectedResponse =
        MoveSectionItemResponse.newBuilder()
            .setSectionItem(SectionItem.newBuilder().build())
            .build();
    mockChatService.addResponse(expectedResponse);

    String name = "name3373707";
    String targetSection = "targetSection-20778988";

    MoveSectionItemResponse actualResponse = client.moveSectionItem(name, targetSection);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockChatService.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    MoveSectionItemRequest actualRequest = ((MoveSectionItemRequest) actualRequests.get(0));

    Assert.assertEquals(name, actualRequest.getName());
    Assert.assertEquals(targetSection, actualRequest.getTargetSection());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void moveSectionItemExceptionTest4() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockChatService.addException(exception);

    try {
      String name = "name3373707";
      String targetSection = "targetSection-20778988";
      client.moveSectionItem(name, targetSection);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void replaceMessageCardsTest() throws Exception {
    ReplaceMessageCardsResponse expectedResponse = ReplaceMessageCardsResponse.newBuilder().build();
    mockChatService.addResponse(expectedResponse);

    ReplaceMessageCardsRequest request =
        ReplaceMessageCardsRequest.newBuilder()
            .setName(MessageName.of("[SPACE]", "[MESSAGE]").toString())
            .addAllCardsV2(new ArrayList<CardWithId>())
            .build();

    ReplaceMessageCardsResponse actualResponse = client.replaceMessageCards(request);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockChatService.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    ReplaceMessageCardsRequest actualRequest = ((ReplaceMessageCardsRequest) actualRequests.get(0));

    Assert.assertEquals(request.getName(), actualRequest.getName());
    Assert.assertEquals(request.getCardsV2List(), actualRequest.getCardsV2List());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void replaceMessageCardsExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockChatService.addException(exception);

    try {
      ReplaceMessageCardsRequest request =
          ReplaceMessageCardsRequest.newBuilder()
              .setName(MessageName.of("[SPACE]", "[MESSAGE]").toString())
              .addAllCardsV2(new ArrayList<CardWithId>())
              .build();
      client.replaceMessageCards(request);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }
}

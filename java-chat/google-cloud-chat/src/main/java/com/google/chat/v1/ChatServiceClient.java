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

import com.google.api.core.ApiFuture;
import com.google.api.core.ApiFutures;
import com.google.api.gax.core.BackgroundResource;
import com.google.api.gax.paging.AbstractFixedSizeCollection;
import com.google.api.gax.paging.AbstractPage;
import com.google.api.gax.paging.AbstractPagedListResponse;
import com.google.api.gax.rpc.PageContext;
import com.google.api.gax.rpc.UnaryCallable;
import com.google.chat.v1.stub.ChatServiceStub;
import com.google.chat.v1.stub.ChatServiceStubSettings;
import com.google.common.util.concurrent.MoreExecutors;
import com.google.protobuf.Empty;
import com.google.protobuf.FieldMask;
import java.io.IOException;
import java.util.List;
import java.util.concurrent.TimeUnit;
import javax.annotation.Generated;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

// AUTO-GENERATED DOCUMENTATION AND CLASS.
/**
 * Service Description: Enables developers to build Chat apps and integrations on Google Chat
 * Platform.
 *
 * <p>This class provides the ability to make remote calls to the backing service through method
 * calls that map to API methods. Sample code to get started:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
 *   SpaceName parent = SpaceName.of("[SPACE]");
 *   Message message = Message.newBuilder().build();
 *   String messageId = "messageId-1440013438";
 *   Message response = chatServiceClient.createMessage(parent, message, messageId);
 * }
 * }</pre>
 *
 * <p>Note: close() needs to be called on the ChatServiceClient object to clean up resources such as
 * threads. In the example above, try-with-resources is used, which automatically calls close().
 *
 * <table>
 *    <caption>Methods</caption>
 *    <tr>
 *      <th>Method</th>
 *      <th>Description</th>
 *      <th>Method Variants</th>
 *    </tr>
 *    <tr>
 *      <td><p> CreateMessage</td>
 *      <td><p> Creates a message in a Google Chat space. For an example, see [Send a message](https://developers.google.com/workspace/chat/create-messages).
 * <p>  Supports the following types of [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
 * <p>  - [App authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app) with the authorization scope:     - `https://www.googleapis.com/auth/chat.bot` - [User authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user) with one of the following authorization scopes:     - `https://www.googleapis.com/auth/chat.messages.create`     - `https://www.googleapis.com/auth/chat.messages`     - `https://www.googleapis.com/auth/chat.import` (import mode spaces     only)
 * <p>  Chat attributes the message sender differently depending on the type of authentication that you use in your request.
 * <p>  The following image shows how Chat attributes a message when you use app authentication. Chat displays the Chat app as the message sender. The content of the message can contain text (`text`), cards (`cardsV2`), and accessory widgets (`accessoryWidgets`).
 * <p>  ![Message sent with app authentication](https://developers.google.com/workspace/chat/images/message-app-auth.svg)
 * <p>  The following image shows how Chat attributes a message when you use user authentication. Chat displays the user as the message sender and attributes the Chat app to the message by displaying its name. The content of message can only contain text (`text`).
 * <p>  ![Message sent with user authentication](https://developers.google.com/workspace/chat/images/message-user-auth.svg)
 * <p>  The maximum message size, including the message contents, is 32,000 bytes.
 * <p>  For [webhook](https://developers.google.com/workspace/chat/quickstart/webhooks) requests, the response doesn't contain the full message. The response only populates the `name` and `thread.name` fields in addition to the information that was in the request.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> createMessage(CreateMessageRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> createMessage(SpaceName parent, Message message, String messageId)
 *           <li><p> createMessage(String parent, Message message, String messageId)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> createMessageCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> ListMessages</td>
 *      <td><p> Lists messages in a space that the caller is a member of, including messages from blocked members and spaces. System messages, like those announcing new space members, aren't included. If you list messages from a space with no messages, the response is an empty object. When using a REST/HTTP interface, the response contains an empty JSON object, `{}`. For an example, see [List messages](https://developers.google.com/workspace/chat/api/guides/v1/messages/list).
 * <p>  Supports the following types of [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
 * <p>  - [App authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app) with [administrator approval](https://support.google.com/a?p=chat-app-auth) with the authorization scope:     - `https://www.googleapis.com/auth/chat.app.messages.readonly`. When     using this authentication scope, this method only returns public     messages in a space. It doesn't include private messages.
 * <p>  - [User authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user) with one of the following authorization scopes:     - `https://www.googleapis.com/auth/chat.messages.readonly`     - `https://www.googleapis.com/auth/chat.messages`     - `https://www.googleapis.com/auth/chat.import` (import mode spaces     only)</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> listMessages(ListMessagesRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> listMessages(SpaceName parent)
 *           <li><p> listMessages(String parent)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> listMessagesPagedCallable()
 *           <li><p> listMessagesCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> ListMemberships</td>
 *      <td><p> Lists memberships in a space. For an example, see [List users and Google Chat apps in a space](https://developers.google.com/workspace/chat/list-members). Listing memberships with [app authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app) lists memberships in spaces that the Chat app has access to, but excludes Chat app memberships, including its own. Listing memberships with [User authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user) lists memberships in spaces that the authenticated user has access to.
 * <p>  Supports the following types of [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
 * <p>  - [App authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app) with one of the following authorization scopes:     - `https://www.googleapis.com/auth/chat.bot`     - `https://www.googleapis.com/auth/chat.app.memberships` (requires     [administrator approval](https://support.google.com/a?p=chat-app-auth))
 * <p>  - [User authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user) with one of the following authorization scopes:     - `https://www.googleapis.com/auth/chat.memberships.readonly`     - `https://www.googleapis.com/auth/chat.memberships`     - `https://www.googleapis.com/auth/chat.import` (import mode spaces     only)     - User authentication grants administrator privileges when an     administrator account authenticates, `use_admin_access` is `true`, and     one of the following authorization scopes is used:         - `https://www.googleapis.com/auth/chat.admin.memberships.readonly`         - `https://www.googleapis.com/auth/chat.admin.memberships`</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> listMemberships(ListMembershipsRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> listMemberships(SpaceName parent)
 *           <li><p> listMemberships(String parent)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> listMembershipsPagedCallable()
 *           <li><p> listMembershipsCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> GetMembership</td>
 *      <td><p> Returns details about a membership. For an example, see [Get details about a user's or Google Chat app's membership](https://developers.google.com/workspace/chat/get-members).
 * <p>  Supports the following types of [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
 * <p>  - [App authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app) with one of the following authorization scopes:     - `https://www.googleapis.com/auth/chat.bot`     - `https://www.googleapis.com/auth/chat.app.memberships` (requires     [administrator approval](https://support.google.com/a?p=chat-app-auth))
 * <p>  - [User authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user) with one of the following authorization scopes:     - `https://www.googleapis.com/auth/chat.memberships.readonly`     - `https://www.googleapis.com/auth/chat.memberships`     - User authentication grants administrator privileges when an     administrator account authenticates, `use_admin_access` is `true`, and     one of the following authorization scopes is used:         - `https://www.googleapis.com/auth/chat.admin.memberships.readonly`         - `https://www.googleapis.com/auth/chat.admin.memberships`</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> getMembership(GetMembershipRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> getMembership(MembershipName name)
 *           <li><p> getMembership(String name)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> getMembershipCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> GetMessage</td>
 *      <td><p> Returns details about a message. For an example, see [Get details about a message](https://developers.google.com/workspace/chat/get-messages).
 * <p>  Supports the following types of [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
 * <p>  - [App authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app) with one of the following authorization scopes:     - `https://www.googleapis.com/auth/chat.bot`: When using this     authorization scope, this method returns details about a message the     Chat app has access to, like direct messages and [slash     commands](https://developers.google.com/workspace/chat/slash-commands)     that invoke the Chat app.     - `https://www.googleapis.com/auth/chat.app.messages.readonly`     with [administrator     approval](https://support.google.com/a?p=chat-app-auth).     When using this authentication scope,     this method returns details about a public message in a space.
 * <p>  - [User authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user) with one of the following authorization scopes:     - `https://www.googleapis.com/auth/chat.messages.readonly`     - `https://www.googleapis.com/auth/chat.messages`
 * <p>  Note: Might return a message from a blocked member or space.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> getMessage(GetMessageRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> getMessage(MessageName name)
 *           <li><p> getMessage(String name)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> getMessageCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> UpdateMessage</td>
 *      <td><p> Updates a message. There's a difference between the `patch` and `update` methods. The `patch` method uses a `patch` request while the `update` method uses a `put` request. We recommend using the `patch` method. For an example, see [Update a message](https://developers.google.com/workspace/chat/update-messages).
 * <p>  Supports the following types of [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
 * <p>  - [App authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app) with the authorization scope:     - `https://www.googleapis.com/auth/chat.bot`
 * <p>  - [User authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user) with one of the following authorization scopes:     - `https://www.googleapis.com/auth/chat.messages`     - `https://www.googleapis.com/auth/chat.import` (import mode spaces     only)
 * <p>  When using app authentication, requests can only update messages created by the calling Chat app.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> updateMessage(UpdateMessageRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> updateMessage(Message message, FieldMask updateMask)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> updateMessageCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> DeleteMessage</td>
 *      <td><p> Deletes a message. For an example, see [Delete a message](https://developers.google.com/workspace/chat/delete-messages).
 * <p>  Supports the following types of [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
 * <p>  - [App authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app) with the authorization scope:     - `https://www.googleapis.com/auth/chat.bot`
 * <p>  - [User authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user) with one of the following authorization scopes:     - `https://www.googleapis.com/auth/chat.messages`     - `https://www.googleapis.com/auth/chat.import` (import mode spaces     only)
 * <p>  When using app authentication, requests can only delete messages created by the calling Chat app.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> deleteMessage(DeleteMessageRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> deleteMessage(MessageName name)
 *           <li><p> deleteMessage(String name)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> deleteMessageCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> SearchMessages</td>
 *      <td><p> Searches for messages in Google Chat that the calling user has access to. Returns a list of messages matching the search criteria.
 * <p>  To search across all spaces the user has access to, set `parent` to `spaces/-`. Using any other value for `parent` results in an `INVALID_ARGUMENT` error. The returned messages have their `name` field populated with the full resource name, which includes the specific `space` in which the message resides.
 * <p>  This API doesn't return all message types. The types of messages listed below aren't included in the response. Use [ListMessages][google.chat.v1.ChatService.ListMessages] to list all messages.
 * <p>  - Private Messages that are visible to the authenticated user. - Messages posted by Chat apps in spaces or group chats. - Messages in a Chat app DM. - Messages from blocked users. - Messages in spaces that the caller has muted.
 * <p>  Requires [user authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user) with one of the following [authorization scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
 * <p>    - `https://www.googleapis.com/auth/chat.messages.readonly`   - `https://www.googleapis.com/auth/chat.messages`</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> searchMessages(SearchMessagesRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> searchMessages(SpaceName parent, String filter)
 *           <li><p> searchMessages(String parent, String filter)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> searchMessagesPagedCallable()
 *           <li><p> searchMessagesCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> CreateStreamMessage</td>
 *      <td><p> Initiates a new stream message in a Google Chat space.
 * <p>  Requires [app authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app) with the authorization scope:
 * <p>    - `https://www.googleapis.com/auth/chat.bot`</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> createStreamMessage(CreateStreamMessageRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> createStreamMessage(SpaceName parent, StreamMessage streamMessage)
 *           <li><p> createStreamMessage(String parent, StreamMessage streamMessage)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> createStreamMessageCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> AppendStreamMessageContent</td>
 *      <td><p> Appends content chunks to an existing stream message in a Google Chat space.
 * <p>  Requires [app authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app) with the authorization scope:
 * <p>    - `https://www.googleapis.com/auth/chat.bot`</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> appendStreamMessageContent(AppendStreamMessageContentRequest request)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> appendStreamMessageContentCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> UpdateStreamMessage</td>
 *      <td><p> Updates fields in an active stream message in a Google Chat space.
 * <p>  Requires [app authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app) with the authorization scope:
 * <p>    - `https://www.googleapis.com/auth/chat.bot`</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> updateStreamMessage(UpdateStreamMessageRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> updateStreamMessage(StreamMessage streamMessage, FieldMask updateMask)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> updateStreamMessageCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> CommitStreamMessage</td>
 *      <td><p> Commits an active stream message into a finalized message in a Google Chat space.
 * <p>  Requires [app authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app) with the authorization scope:
 * <p>    - `https://www.googleapis.com/auth/chat.bot`</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> commitStreamMessage(CommitStreamMessageRequest request)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> commitStreamMessageCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> DeleteStreamMessage</td>
 *      <td><p> Deletes an active stream message in a Google Chat space.
 * <p>  Requires [app authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app) with the authorization scope:
 * <p>    - `https://www.googleapis.com/auth/chat.bot`</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> deleteStreamMessage(DeleteStreamMessageRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> deleteStreamMessage(StreamMessageName name)
 *           <li><p> deleteStreamMessage(String name)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> deleteStreamMessageCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> GetAttachment</td>
 *      <td><p> Gets the metadata of a message attachment. The attachment data is fetched using the [media API](https://developers.google.com/workspace/chat/api/reference/rest/v1/media/download). For an example, see [Get metadata about a message attachment](https://developers.google.com/workspace/chat/get-media-attachments).
 * <p>  Requires [app authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app) with the [authorization scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
 * <p>    - `https://www.googleapis.com/auth/chat.bot`</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> getAttachment(GetAttachmentRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> getAttachment(AttachmentName name)
 *           <li><p> getAttachment(String name)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> getAttachmentCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> UploadAttachment</td>
 *      <td><p> Uploads an attachment. For an example, see [Upload media as a file attachment](https://developers.google.com/workspace/chat/upload-media-attachments).
 * <p>  Supports the following types of [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
 * <p>  - [App authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app) with the authorization scope:     - `https://www.googleapis.com/auth/chat.bot` - [User authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user) with one of the following authorization scopes:     - `https://www.googleapis.com/auth/chat.messages.create`     - `https://www.googleapis.com/auth/chat.messages`     - `https://www.googleapis.com/auth/chat.import` (import mode spaces     only)
 * <p>  App authentication is only supported for private apps, which are Chat apps that aren't published publicly to the Google Workspace Marketplace and are only available to a single Google Workspace organization. Private apps can only upload attachments to spaces and direct messages that belong to that organization and don't allow external users.
 * <p>  You can upload attachments up to 200 MB. Certain file types aren't supported. For details, see [File types blocked by Google Chat](https://support.google.com/chat/answer/7651457?&amp;co=GENIE.Platform%3DDesktop#File%20types%20blocked%20in%20Google%20Chat).</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> uploadAttachment(UploadAttachmentRequest request)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> uploadAttachmentCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> ListSpaces</td>
 *      <td><p> Lists spaces the caller is a member of. Group chats and DMs aren't listed until the first message is sent. For an example, see [List spaces](https://developers.google.com/workspace/chat/list-spaces).
 * <p>  Supports the following types of [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
 * <p>  - [App authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app) with the authorization scope:     - `https://www.googleapis.com/auth/chat.bot`
 * <p>  - [User authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user) with one of the following authorization scopes:     - `https://www.googleapis.com/auth/chat.spaces.readonly`     - `https://www.googleapis.com/auth/chat.spaces`
 * <p>  To list all named spaces by Google Workspace organization, use the [`spaces.search()`](https://developers.google.com/workspace/chat/api/reference/rest/v1/spaces/search) method using Workspace administrator privileges instead.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> listSpaces(ListSpacesRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> listSpaces()
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> listSpacesPagedCallable()
 *           <li><p> listSpacesCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> SearchSpaces</td>
 *      <td><p> Returns a list of spaces in a Google Workspace organization. For an example, see [Search for and manage spaces](https://developers.google.com/workspace/chat/search-manage-admin).
 * <p>  When `use_admin_access` is set to `false`, the results are limited to spaces where the calling user is a joined member. To search with administrator privileges, set `use_admin_access` to `true`.
 * <p>  Supports the following types of [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
 * <p>  - [User authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user) with one of the following authorization scopes:     - `https://www.googleapis.com/auth/chat.spaces.readonly`     - `https://www.googleapis.com/auth/chat.spaces`
 * <p>  - [User authentication with administrator privileges](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user#admin-privileges) and one of the following [authorization scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):     - `https://www.googleapis.com/auth/chat.admin.spaces.readonly`     - `https://www.googleapis.com/auth/chat.admin.spaces`</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> searchSpaces(SearchSpacesRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> searchSpaces()
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> searchSpacesPagedCallable()
 *           <li><p> searchSpacesCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> GetSpace</td>
 *      <td><p> Returns details about a space. For an example, see [Get details about a space](https://developers.google.com/workspace/chat/get-spaces).
 * <p>  Supports the following types of [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
 * <p>  - [App authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app) with one of the following authorization scopes:     - `https://www.googleapis.com/auth/chat.bot`     - `https://www.googleapis.com/auth/chat.app.spaces` with [administrator     approval](https://support.google.com/a?p=chat-app-auth)
 * <p>  - [User authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user) with one of the following authorization scopes:     - `https://www.googleapis.com/auth/chat.spaces.readonly`     - `https://www.googleapis.com/auth/chat.spaces`     - User authentication grants administrator privileges when an     administrator account authenticates, `use_admin_access` is `true`, and     one of the following authorization scopes is used:         - `https://www.googleapis.com/auth/chat.admin.spaces.readonly`         - `https://www.googleapis.com/auth/chat.admin.spaces`
 * <p>  App authentication has the following limitations:
 * <p>  - `space.access_settings` is only populated when using the `chat.app.spaces` scope. - `space.predefind_permission_settings` and `space.permission_settings` are only populated when using the `chat.app.spaces` scope, and only for spaces the app created.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> getSpace(GetSpaceRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> getSpace(SpaceName name)
 *           <li><p> getSpace(String name)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> getSpaceCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> CreateSpace</td>
 *      <td><p> Creates a space. Can be used to create a named space, or a group chat in `Import mode`. For an example, see [Create a space](https://developers.google.com/workspace/chat/create-spaces).
 * <p>  Supports the following types of [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
 * <p>  - [App authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app) with [administrator approval](https://support.google.com/a?p=chat-app-auth) and one of the following authorization scopes:     - `https://www.googleapis.com/auth/chat.app.spaces.create`     - `https://www.googleapis.com/auth/chat.app.spaces`
 * <p>  - [User authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user) with one of the following authorization scopes:     - `https://www.googleapis.com/auth/chat.spaces.create`     - `https://www.googleapis.com/auth/chat.spaces`     - `https://www.googleapis.com/auth/chat.import` (import mode spaces     only)
 * <p>  When authenticating as an app, the `space.customer` field must be set in the request.
 * <p>  When authenticating as an app, the Chat app is added as a member of the space. However, unlike human authentication, the Chat app is not added as a space manager. By default, the Chat app can be removed from the space by all space members. To allow only space managers to remove the app from a space, set `space.permission_settings.manage_apps` to `managers_allowed`.
 * <p>  Space membership upon creation depends on whether the space is created in `Import mode`:
 * <ul>
 * <li>  &#42;&#42;Import mode:&#42;&#42; No members are created.
 * <li>  &#42;&#42;All other modes:&#42;&#42;  The calling user is added as a member. This is:     &#42; The app itself when using app authentication.     &#42; The human user when using user authentication.
 * </ul>
 * <p>   If you receive the error message `ALREADY_EXISTS` when creating  a space, try a different `displayName`. An existing space within  the Google Workspace organization might already use this display name.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> createSpace(CreateSpaceRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> createSpace(Space space)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> createSpaceCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> SetUpSpace</td>
 *      <td><p> Creates a space and adds specified users to it. The calling user is automatically added to the space, and shouldn't be specified as a membership in the request. For an example, see [Set up a space with initial members](https://developers.google.com/workspace/chat/set-up-spaces).
 * <p>  To specify the human members to add, add memberships with the appropriate `membership.member.name`. To add a human user, use `users/{user}`, where `{user}` can be the email address for the user. For users in the same Workspace organization `{user}` can also be the `id` for the person from the People API, or the `id` for the user in the Directory API. For example, if the People API Person profile ID for `user{@literal @}example.com` is `123456789`, you can add the user to the space by setting the `membership.member.name` to `users/user{@literal @}example.com` or `users/123456789`.
 * <p>  To specify the Google groups to add, add memberships with the appropriate `membership.group_member.name`. To add or invite a Google group, use `groups/{group}`, where `{group}` is the `id` for the group from the Cloud Identity Groups API. For example, you can use [Cloud Identity Groups lookup API](https://cloud.google.com/identity/docs/reference/rest/v1/groups/lookup) to retrieve the ID `123456789` for group email `group{@literal @}example.com`, then you can add the group to the space by setting the `membership.group_member.name` to `groups/123456789`. Group email is not supported, and Google groups can only be added as members in named spaces.
 * <p>  For a named space or group chat, if the caller blocks, or is blocked by some members, or doesn't have permission to add some members, then those members aren't added to the created space.
 * <p>  To create a direct message (DM) between the calling user and another human user, specify exactly one membership to represent the human user. If one user blocks the other, the request fails and the DM isn't created.
 * <p>  To create a DM between the calling user and the calling app, set `Space.singleUserBotDm` to `true` and don't specify any memberships. You can only use this method to set up a DM with the calling app. To add the calling app as a member of a space or an existing DM between two human users, see [Invite or add a user or app to a space](https://developers.google.com/workspace/chat/create-members).
 * <p>  If a DM already exists between two users, even when one user blocks the other at the time a request is made, then the existing DM is returned.
 * <p>  Spaces with threaded replies aren't supported. If you receive the error message `ALREADY_EXISTS` when setting up a space, try a different `displayName`. An existing space within the Google Workspace organization might already use this display name.
 * <p>  Requires [user authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user) with one of the following [authorization scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
 * <p>    - `https://www.googleapis.com/auth/chat.spaces.create`   - `https://www.googleapis.com/auth/chat.spaces`</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> setUpSpace(SetUpSpaceRequest request)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> setUpSpaceCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> UpdateSpace</td>
 *      <td><p> Updates a space. For an example, see [Update a space](https://developers.google.com/workspace/chat/update-spaces).
 * <p>  If you're updating the `displayName` field and receive the error message `ALREADY_EXISTS`, try a different display name.. An existing space within the Google Workspace organization might already use this display name.
 * <p>  Supports the following types of [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
 * <p>  - [App authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app) with [administrator approval](https://support.google.com/a?p=chat-app-auth) and one of the following authorization scopes:     - `https://www.googleapis.com/auth/chat.app.spaces`
 * <p>  - [User authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user) with one of the following authorization scopes:     - `https://www.googleapis.com/auth/chat.spaces`     - `https://www.googleapis.com/auth/chat.import` (import mode spaces     only)     - User authentication grants administrator privileges when an     administrator account authenticates, `use_admin_access` is `true`, and     the following authorization scopes is used:         - `https://www.googleapis.com/auth/chat.admin.spaces`
 * <p>  App authentication has the following limitations:
 * <p>  - To update either `space.predefined_permission_settings` or `space.permission_settings`, the app must be the space creator. - Updating the `space.access_settings.audience` is not supported for app authentication.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> updateSpace(UpdateSpaceRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> updateSpace(Space space, FieldMask updateMask)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> updateSpaceCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> DeleteSpace</td>
 *      <td><p> Deletes a named space. Always performs a cascading delete, which means that the space's child resources—like messages posted in the space and memberships in the space—are also deleted. For an example, see [Delete a space](https://developers.google.com/workspace/chat/delete-spaces).
 * <p>  Supports the following types of [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
 * <p>  - [App authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app) with [administrator approval](https://support.google.com/a?p=chat-app-auth) and the authorization scope:     - `https://www.googleapis.com/auth/chat.app.delete` (only in     spaces the app created)
 * <p>  - [User authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user) with one of the following authorization scopes:     - `https://www.googleapis.com/auth/chat.delete`     - `https://www.googleapis.com/auth/chat.import` (import mode spaces     only)     - User authentication grants administrator privileges when an     administrator account authenticates, `use_admin_access` is `true`, and     the following authorization scope is used:         - `https://www.googleapis.com/auth/chat.admin.delete`</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> deleteSpace(DeleteSpaceRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> deleteSpace(SpaceName name)
 *           <li><p> deleteSpace(String name)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> deleteSpaceCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> CompleteImportSpace</td>
 *      <td><p> Completes the [import process](https://developers.google.com/workspace/chat/import-data) for the specified space and makes it visible to users.
 * <p>  Requires [user authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user) and domain-wide delegation with the [authorization scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
 * <p>    - `https://www.googleapis.com/auth/chat.import`
 * <p>  For more information, see [Authorize Google Chat apps to import data](https://developers.google.com/workspace/chat/authorize-import).</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> completeImportSpace(CompleteImportSpaceRequest request)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> completeImportSpaceCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> FindDirectMessage</td>
 *      <td><p> Returns the existing direct message with the specified user. If no direct message space is found, returns a `404 NOT_FOUND` error. For an example, see [Find a direct message](/chat/api/guides/v1/spaces/find-direct-message).
 * <p>  With [app authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app), returns the direct message space between the specified user and the calling Chat app.
 * <p>  With [user authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user), returns the direct message space between the specified user and the authenticated user.
 * <p>  Supports the following types of [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
 * <p>  - [App authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app) with the authorization scope:     - `https://www.googleapis.com/auth/chat.bot`
 * <p>  - [User authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user) with one of the following authorization scopes:     - `https://www.googleapis.com/auth/chat.spaces.readonly`     - `https://www.googleapis.com/auth/chat.spaces`</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> findDirectMessage(FindDirectMessageRequest request)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> findDirectMessageCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> FindGroupChats</td>
 *      <td><p> Returns all spaces with `spaceType == GROUP_CHAT`, whose human memberships contain exactly the calling user, and the users specified in `FindGroupChatsRequest.users`. Only members that have joined the conversation are supported. For an example, see [Find group chats](https://developers.google.com/workspace/chat/find-group-chats).
 * <p>  If the calling user blocks, or is blocked by, some users, and no spaces with the entire specified set of users are found, this method returns spaces that don't include the blocked or blocking users.
 * <p>  The specified set of users must contain only human (non-app) memberships. A request that contains non-human users doesn't return any spaces.
 * <p>  Requires [user authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user) with one of the following [authorization scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
 * <p>    - `https://www.googleapis.com/auth/chat.memberships.readonly`   - `https://www.googleapis.com/auth/chat.memberships`</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> findGroupChats(FindGroupChatsRequest request)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> findGroupChatsPagedCallable()
 *           <li><p> findGroupChatsCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> CreateMembership</td>
 *      <td><p> Creates a membership for the calling Chat app, a user, or a Google Group. Creating memberships for other Chat apps isn't supported. When creating a membership, if the specified member has their auto-accept policy turned off, then they're invited, and must accept the space invitation before joining. Otherwise, creating a membership adds the member directly to the specified space.
 * <p>  Supports the following types of [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
 * <p>  - [App authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app) with [administrator approval](https://support.google.com/a?p=chat-app-auth) and the authorization scope:     - `https://www.googleapis.com/auth/chat.app.memberships`
 * <p>  - [User authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user) with one of the following authorization scopes:     - `https://www.googleapis.com/auth/chat.memberships`     - `https://www.googleapis.com/auth/chat.memberships.app` (to add the     calling app to the space)     - `https://www.googleapis.com/auth/chat.import` (import mode spaces     only)     - User authentication grants administrator privileges when an     administrator account authenticates, `use_admin_access` is `true`, and     the following authorization scope is used:         - `https://www.googleapis.com/auth/chat.admin.memberships`
 * <p>  App authentication is not supported for the following use cases:
 * <p>  - Inviting users external to the Workspace organization that owns the space. - Adding a Google Group to a space. - Adding a Chat app to a space.
 * <p>  For example usage, see:
 * <p>  - [Invite or add a user to a space](https://developers.google.com/workspace/chat/create-members#create-user-membership). - [Invite or add a Google Group to a space](https://developers.google.com/workspace/chat/create-members#create-group-membership). - [Add the Chat app to a space](https://developers.google.com/workspace/chat/create-members#create-membership-calling-api).</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> createMembership(CreateMembershipRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> createMembership(SpaceName parent, Membership membership)
 *           <li><p> createMembership(String parent, Membership membership)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> createMembershipCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> UpdateMembership</td>
 *      <td><p> Updates a membership. For an example, see [Update a user's membership in a space](https://developers.google.com/workspace/chat/update-members).
 * <p>  Supports the following types of [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
 * <p>  - [App authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app) with [administrator approval](https://support.google.com/a?p=chat-app-auth) and the authorization scope:     - `https://www.googleapis.com/auth/chat.app.memberships` (only in     spaces the app created)
 * <p>  - [User authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user) with one of the following authorization scopes:     - `https://www.googleapis.com/auth/chat.memberships`     - `https://www.googleapis.com/auth/chat.import` (import mode spaces     only)     - User authentication grants administrator privileges when an     administrator account authenticates, `use_admin_access` is `true`, and     the following authorization scope is used:         - `https://www.googleapis.com/auth/chat.admin.memberships`</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> updateMembership(UpdateMembershipRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> updateMembership(Membership membership, FieldMask updateMask)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> updateMembershipCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> DeleteMembership</td>
 *      <td><p> Deletes a membership. For an example, see [Remove a user or a Google Chat app from a space](https://developers.google.com/workspace/chat/delete-members).
 * <p>  Supports the following types of [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
 * <p>  - [App authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app) with [administrator approval](https://support.google.com/a?p=chat-app-auth) and the authorization scope:     - `https://www.googleapis.com/auth/chat.app.memberships`
 * <p>  - [User authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user) with one of the following authorization scopes:     - `https://www.googleapis.com/auth/chat.memberships`     - `https://www.googleapis.com/auth/chat.memberships.app` (to remove     the calling app from the space)     - `https://www.googleapis.com/auth/chat.import` (import mode spaces     only)     - User authentication grants administrator privileges when an     administrator account authenticates, `use_admin_access` is `true`, and     the following authorization scope is used:         - `https://www.googleapis.com/auth/chat.admin.memberships`
 * <p>  App authentication is not supported for the following use cases:
 * <p>  - Removing a Google Group from a space. - Removing a Chat app from a space.
 * <p>  To delete memberships for space managers, the requester must be a space manager. If you're using [app authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app) the Chat app must be the space creator.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> deleteMembership(DeleteMembershipRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> deleteMembership(MembershipName name)
 *           <li><p> deleteMembership(String name)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> deleteMembershipCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> CreateReaction</td>
 *      <td><p> Creates a reaction and adds it to a message. For an example, see [Add a reaction to a message](https://developers.google.com/workspace/chat/create-reactions).
 * <p>  Requires [user authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user) with one of the following [authorization scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
 * <p>    - `https://www.googleapis.com/auth/chat.messages.reactions.create`   - `https://www.googleapis.com/auth/chat.messages.reactions`   - `https://www.googleapis.com/auth/chat.messages`   - `https://www.googleapis.com/auth/chat.import` (import mode spaces only)</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> createReaction(CreateReactionRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> createReaction(MessageName parent, Reaction reaction)
 *           <li><p> createReaction(String parent, Reaction reaction)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> createReactionCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> ListReactions</td>
 *      <td><p> Lists reactions to a message. For an example, see [List reactions for a message](https://developers.google.com/workspace/chat/list-reactions).
 * <p>  Requires [user authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user) with one of the following [authorization scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
 * <p>    - `https://www.googleapis.com/auth/chat.messages.reactions.readonly`   - `https://www.googleapis.com/auth/chat.messages.reactions`   - `https://www.googleapis.com/auth/chat.messages.readonly`   - `https://www.googleapis.com/auth/chat.messages`</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> listReactions(ListReactionsRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> listReactions(MessageName parent)
 *           <li><p> listReactions(String parent)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> listReactionsPagedCallable()
 *           <li><p> listReactionsCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> DeleteReaction</td>
 *      <td><p> Deletes a reaction to a message. For an example, see [Delete a reaction](https://developers.google.com/workspace/chat/delete-reactions).
 * <p>  Requires [user authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user) with one of the following [authorization scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
 * <p>    - `https://www.googleapis.com/auth/chat.messages.reactions`   - `https://www.googleapis.com/auth/chat.messages`   - `https://www.googleapis.com/auth/chat.import` (import mode spaces only)</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> deleteReaction(DeleteReactionRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> deleteReaction(ReactionName name)
 *           <li><p> deleteReaction(String name)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> deleteReactionCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> ListMessagePins</td>
 *      <td><p> Lists message pins in a space. Users can pin important messages in spaces for easy access. For more information, see [Pin or unpin a conversation in Google Chat](https://support.google.com/chat/answer/15622437).
 * <p>  Requires [user authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user) with one of the following [authorization scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
 * <p>    - `https://www.googleapis.com/auth/chat.spaces.pins.readonly`   - `https://www.googleapis.com/auth/chat.spaces.pins`   - `https://www.googleapis.com/auth/chat.spaces.readonly`   - `https://www.googleapis.com/auth/chat.spaces`</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> listMessagePins(ListMessagePinsRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> listMessagePins(SpaceName parent)
 *           <li><p> listMessagePins(String parent)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> listMessagePinsPagedCallable()
 *           <li><p> listMessagePinsCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> CreateMessagePin</td>
 *      <td><p> Creates a message pin.
 * <p>  Requires [user authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user) with one of the following [authorization scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
 * <p>    - `https://www.googleapis.com/auth/chat.spaces.pins`   - `https://www.googleapis.com/auth/chat.spaces`</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> createMessagePin(CreateMessagePinRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> createMessagePin(SpaceName parent, MessagePin messagePin)
 *           <li><p> createMessagePin(String parent, MessagePin messagePin)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> createMessagePinCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> DeleteMessagePin</td>
 *      <td><p> Deletes a message pin.
 * <p>  Requires [user authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user) with one of the following [authorization scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
 * <p>    - `https://www.googleapis.com/auth/chat.spaces.pins`   - `https://www.googleapis.com/auth/chat.spaces`</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> deleteMessagePin(DeleteMessagePinRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> deleteMessagePin(MessagePinName name)
 *           <li><p> deleteMessagePin(String name)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> deleteMessagePinCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> CreateCustomEmoji</td>
 *      <td><p> Creates a custom emoji.
 * <p>  Custom emojis are only available for Google Workspace accounts, and the administrator must turn custom emojis on for the organization. For more information, see [Learn about custom emojis in Google Chat](https://support.google.com/chat/answer/12800149) and [Manage custom emoji permissions](https://support.google.com/a/answer/12850085).
 * <p>  Requires [user authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user) with the [authorization scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
 * <p>    - `https://www.googleapis.com/auth/chat.customemojis`</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> createCustomEmoji(CreateCustomEmojiRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> createCustomEmoji(CustomEmoji customEmoji)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> createCustomEmojiCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> GetCustomEmoji</td>
 *      <td><p> Returns details about a custom emoji.
 * <p>  Custom emojis are only available for Google Workspace accounts, and the administrator must turn custom emojis on for the organization. For more information, see [Learn about custom emojis in Google Chat](https://support.google.com/chat/answer/12800149) and [Manage custom emoji permissions](https://support.google.com/a/answer/12850085).
 * <p>  Requires [user authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user) with one of the following [authorization scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
 * <p>    - `https://www.googleapis.com/auth/chat.customemojis.readonly`   - `https://www.googleapis.com/auth/chat.customemojis`</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> getCustomEmoji(GetCustomEmojiRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> getCustomEmoji(CustomEmojiName name)
 *           <li><p> getCustomEmoji(String name)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> getCustomEmojiCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> ListCustomEmojis</td>
 *      <td><p> Lists custom emojis visible to the authenticated user.
 * <p>  Custom emojis are only available for Google Workspace accounts, and the administrator must turn custom emojis on for the organization. For more information, see [Learn about custom emojis in Google Chat](https://support.google.com/chat/answer/12800149) and [Manage custom emoji permissions](https://support.google.com/a/answer/12850085).
 * <p>  Requires [user authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user) with one of the following [authorization scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
 * <p>    - `https://www.googleapis.com/auth/chat.customemojis.readonly`   - `https://www.googleapis.com/auth/chat.customemojis`</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> listCustomEmojis(ListCustomEmojisRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> listCustomEmojis()
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> listCustomEmojisPagedCallable()
 *           <li><p> listCustomEmojisCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> DeleteCustomEmoji</td>
 *      <td><p> Deletes a custom emoji. By default, users can only delete custom emoji they created. [Emoji managers](https://support.google.com/a/answer/12850085) assigned by the administrator can delete any custom emoji in the organization. See [Learn about custom emojis in Google Chat](https://support.google.com/chat/answer/12800149).
 * <p>  Custom emojis are only available for Google Workspace accounts, and the administrator must turn custom emojis on for the organization. For more information, see [Learn about custom emojis in Google Chat](https://support.google.com/chat/answer/12800149) and [Manage custom emoji permissions](https://support.google.com/a/answer/12850085).
 * <p>  Requires [user authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user) with the [authorization scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
 * <p>    - `https://www.googleapis.com/auth/chat.customemojis`</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> deleteCustomEmoji(DeleteCustomEmojiRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> deleteCustomEmoji(CustomEmojiName name)
 *           <li><p> deleteCustomEmoji(String name)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> deleteCustomEmojiCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> GetSpaceReadState</td>
 *      <td><p> Returns details about a user's read state within a space, used to identify read and unread messages. For an example, see [Get details about a user's space read state](https://developers.google.com/workspace/chat/get-space-read-state).
 * <p>  Requires [user authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user) with one of the following [authorization scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
 * <p>    - `https://www.googleapis.com/auth/chat.users.readstate.readonly`   - `https://www.googleapis.com/auth/chat.users.readstate`</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> getSpaceReadState(GetSpaceReadStateRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> getSpaceReadState(SpaceReadStateName name)
 *           <li><p> getSpaceReadState(String name)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> getSpaceReadStateCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> UpdateSpaceReadState</td>
 *      <td><p> Updates a user's read state within a space, used to identify read and unread messages. For an example, see [Update a user's space read state](https://developers.google.com/workspace/chat/update-space-read-state).
 * <p>  Requires [user authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user) with the [authorization scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
 * <p>    - `https://www.googleapis.com/auth/chat.users.readstate`</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> updateSpaceReadState(UpdateSpaceReadStateRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> updateSpaceReadState(SpaceReadState spaceReadState, FieldMask updateMask)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> updateSpaceReadStateCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> UpdateThreadReadState</td>
 *      <td><p> Updates a user's read state within a thread, used to identify read and unread messages. For an example, see [Update a user's thread read state](https://developers.google.com/workspace/chat/update-thread-read-state).
 * <p>  Requires [user authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user) with the [authorization scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
 * <p>    - `https://www.googleapis.com/auth/chat.users.readstate`</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> updateThreadReadState(UpdateThreadReadStateRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> updateThreadReadState(ThreadReadState threadReadState, FieldMask updateMask)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> updateThreadReadStateCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> GetThreadReadState</td>
 *      <td><p> Returns details about a user's read state within a thread, used to identify read and unread messages. For an example, see [Get details about a user's thread read state](https://developers.google.com/workspace/chat/get-thread-read-state).
 * <p>  Requires [user authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user) with one of the following [authorization scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
 * <p>    - `https://www.googleapis.com/auth/chat.users.readstate.readonly`   - `https://www.googleapis.com/auth/chat.users.readstate`</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> getThreadReadState(GetThreadReadStateRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> getThreadReadState(ThreadReadStateName name)
 *           <li><p> getThreadReadState(String name)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> getThreadReadStateCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> GetThread</td>
 *      <td><p> Gets details about a thread in a 1:1 App DM space.
 * <p>  Supports the following types of [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
 * <p>  - [App authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app) with the authorization scope:     - `https://www.googleapis.com/auth/chat.bot`
 * <p>  Only supported in 1:1 App DM spaces. Calls in other space types or using user authentication will return an error.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> getThread(GetThreadRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> getThread(ThreadName name)
 *           <li><p> getThread(String name)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> getThreadCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> UpdateThread</td>
 *      <td><p> Updates a thread in a 1:1 App DM space.
 * <p>  Supports the following types of [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
 * <p>  - [App authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app) with the authorization scope:     - `https://www.googleapis.com/auth/chat.bot`
 * <p>  Only supported in 1:1 App DM spaces. Calls in other space types or using user authentication will return an error.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> updateThread(UpdateThreadRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> updateThread(Thread thread, FieldMask updateMask)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> updateThreadCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> ListThreads</td>
 *      <td><p> Lists threads in a 1:1 App DM space.
 * <p>  Supports the following types of [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
 * <p>  - [App authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app) with the authorization scope:     - `https://www.googleapis.com/auth/chat.bot`
 * <p>  Only supported in 1:1 App DM spaces. Calls in other space types or using user authentication will return an error.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> listThreads(ListThreadsRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> listThreads(SpaceName parent)
 *           <li><p> listThreads(String parent)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> listThreadsPagedCallable()
 *           <li><p> listThreadsCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> GetAvailability</td>
 *      <td><p> Returns availability information for a human user in Google Chat. For example, this can be used to check if a user is online or away, or to retrieve their custom status message.
 * <p>  This method only retrieves the authenticated user's availability.
 * <p>  Requires [user authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user) with one of the following [authorization scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
 * <p>    - `https://www.googleapis.com/auth/chat.users.availability.readonly`   - `https://www.googleapis.com/auth/chat.users.availability`</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> getAvailability(GetAvailabilityRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> getAvailability(AvailabilityName name)
 *           <li><p> getAvailability(String name)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> getAvailabilityCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> MarkAsActive</td>
 *      <td><p> Marks user as `ACTIVE` in Google Chat.
 * <p>  Sets the user's availability state to `ACTIVE`. The `ACTIVE` state lasts until the specified expiration, at which point the user's state becomes `AWAY`. Note that if the user is actively using Chat, the `ACTIVE` state duration may extend beyond the provided expiration.
 * <p>  This method only updates the authenticated user's availability.
 * <p>  Requires [user authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user) with [authorization scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
 * <p>    - `https://www.googleapis.com/auth/chat.users.availability`</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> markAsActive(MarkAsActiveRequest request)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> markAsActiveCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> MarkAsAway</td>
 *      <td><p> Marks user as `AWAY` in Google Chat.
 * <p>  Sets the user's state to away and is not affected by the user's activity.
 * <p>  This method only updates the authenticated user's availability.
 * <p>  Requires [user authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user) with [authorization scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
 * <p>    - `https://www.googleapis.com/auth/chat.users.availability`</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> markAsAway(MarkAsAwayRequest request)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> markAsAwayCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> MarkAsDoNotDisturb</td>
 *      <td><p> Marks user as `DO_NOT_DISTURB` in Google Chat.
 * <p>  Sets a user's availability state to `DO_NOT_DISTURB` until a specified expiration time. When in `DO_NOT_DISTURB`, users typically won't receive notifications.
 * <p>  This method only updates the authenticated user's availability.
 * <p>  Requires [user authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user) with [authorization scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
 * <p>    - `https://www.googleapis.com/auth/chat.users.availability`</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> markAsDoNotDisturb(MarkAsDoNotDisturbRequest request)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> markAsDoNotDisturbCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> UpdateAvailability</td>
 *      <td><p> Updates availability information for a human user. Only the `custom_status` field can be updated through this method.
 * <p>  This method only updates the authenticated user's availability.
 * <p>  Requires [user authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user) with one of the following [authorization scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
 * <p>    - `https://www.googleapis.com/auth/chat.users.availability`</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> updateAvailability(UpdateAvailabilityRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> updateAvailability(Availability availability, FieldMask updateMask)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> updateAvailabilityCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> GetSpaceEvent</td>
 *      <td><p> Returns an event from a Google Chat space. The [event payload](https://developers.google.com/workspace/chat/api/reference/rest/v1/spaces.spaceEvents#SpaceEvent.FIELDS.oneof_payload) contains the most recent version of the resource that changed. For example, if you request an event about a new message but the message was later updated, the server returns the updated `Message` resource in the event payload.
 * <p>  Note: The `permissionSettings` field is not returned in the Space object of the Space event data for this request.
 * <p>  Supports the following types of [authentication](https://developers.google.com/workspace/chat/authenticate-authorize) with an [authorization scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes) appropriate for reading the requested data:
 * <p>  - [App authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app) with [administrator approval](https://support.google.com/a?p=chat-app-auth) with one of the following authorization scopes:     - `https://www.googleapis.com/auth/chat.app.spaces`     - `https://www.googleapis.com/auth/chat.app.spaces.readonly`     - `https://www.googleapis.com/auth/chat.app.messages.readonly`     - `https://www.googleapis.com/auth/chat.app.memberships`     - `https://www.googleapis.com/auth/chat.app.memberships.readonly`
 * <p>  - [User authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user) with one of the following authorization scopes:     - `https://www.googleapis.com/auth/chat.spaces.readonly`     - `https://www.googleapis.com/auth/chat.spaces`     - `https://www.googleapis.com/auth/chat.messages.readonly`     - `https://www.googleapis.com/auth/chat.messages`     - `https://www.googleapis.com/auth/chat.messages.reactions.readonly`     - `https://www.googleapis.com/auth/chat.messages.reactions`     - `https://www.googleapis.com/auth/chat.memberships.readonly`     - `https://www.googleapis.com/auth/chat.memberships`
 * <p>  To get an event, the authenticated caller must be a member of the space.
 * <p>  For an example, see [Get details about an event from a Google Chat space](https://developers.google.com/workspace/chat/get-space-event).</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> getSpaceEvent(GetSpaceEventRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> getSpaceEvent(SpaceEventName name)
 *           <li><p> getSpaceEvent(String name)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> getSpaceEventCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> ListSpaceEvents</td>
 *      <td><p> Lists events from a Google Chat space. For each event, the [payload](https://developers.google.com/workspace/chat/api/reference/rest/v1/spaces.spaceEvents#SpaceEvent.FIELDS.oneof_payload) contains the most recent version of the Chat resource. For example, if you list events about new space members, the server returns `Membership` resources that contain the latest membership details. If new members were removed during the requested period, the event payload contains an empty `Membership` resource.
 * <p>  Supports the following types of [authentication](https://developers.google.com/workspace/chat/authenticate-authorize) with an [authorization scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes) appropriate for reading the requested data:
 * <p>  - [App authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app) with [administrator approval](https://support.google.com/a?p=chat-app-auth) with one of the following authorization scopes:     - `https://www.googleapis.com/auth/chat.app.spaces`     - `https://www.googleapis.com/auth/chat.app.spaces.readonly`     - `https://www.googleapis.com/auth/chat.app.messages.readonly`     - `https://www.googleapis.com/auth/chat.app.memberships`     - `https://www.googleapis.com/auth/chat.app.memberships.readonly`
 * <p>  - [User authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user) with one of the following authorization scopes:     - `https://www.googleapis.com/auth/chat.spaces.readonly`     - `https://www.googleapis.com/auth/chat.spaces`     - `https://www.googleapis.com/auth/chat.messages.readonly`     - `https://www.googleapis.com/auth/chat.messages`     - `https://www.googleapis.com/auth/chat.messages.reactions.readonly`     - `https://www.googleapis.com/auth/chat.messages.reactions`     - `https://www.googleapis.com/auth/chat.memberships.readonly`     - `https://www.googleapis.com/auth/chat.memberships`
 * <p>  To list events, the authenticated caller must be a member of the space.
 * <p>  For an example, see [List events from a Google Chat space](https://developers.google.com/workspace/chat/list-space-events).</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> listSpaceEvents(ListSpaceEventsRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> listSpaceEvents(SpaceName parent, String filter)
 *           <li><p> listSpaceEvents(String parent, String filter)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> listSpaceEventsPagedCallable()
 *           <li><p> listSpaceEventsCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> GetSpaceNotificationSetting</td>
 *      <td><p> Gets the space notification setting. For an example, see [Get the caller's space notification setting](https://developers.google.com/workspace/chat/get-space-notification-setting).
 * <p>  Requires [user authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user) with the [authorization scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
 * <p>    - `https://www.googleapis.com/auth/chat.users.spacesettings`</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> getSpaceNotificationSetting(GetSpaceNotificationSettingRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> getSpaceNotificationSetting(SpaceNotificationSettingName name)
 *           <li><p> getSpaceNotificationSetting(String name)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> getSpaceNotificationSettingCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> UpdateSpaceNotificationSetting</td>
 *      <td><p> Updates the space notification setting. For an example, see [Update the caller's space notification setting](https://developers.google.com/workspace/chat/update-space-notification-setting).
 * <p>  Requires [user authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user) with the [authorization scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
 * <p>    - `https://www.googleapis.com/auth/chat.users.spacesettings`</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> updateSpaceNotificationSetting(UpdateSpaceNotificationSettingRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> updateSpaceNotificationSetting(SpaceNotificationSetting spaceNotificationSetting, FieldMask updateMask)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> updateSpaceNotificationSettingCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> CreateSection</td>
 *      <td><p> Creates a section in Google Chat. Sections help users group conversations and customize the list of spaces displayed in Chat navigation panel. Only sections of type `CUSTOM_SECTION` can be created. For details, see [Create and organize sections in Google Chat](https://support.google.com/chat/answer/16059854).
 * <p>  Requires [user authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user) with the [authorization scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
 * <p>    - `https://www.googleapis.com/auth/chat.users.sections`</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> createSection(CreateSectionRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> createSection(UserName parent, Section section)
 *           <li><p> createSection(String parent, Section section)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> createSectionCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> DeleteSection</td>
 *      <td><p> Deletes a section of type `CUSTOM_SECTION`.
 * <p>  If the section contains items, such as spaces, the items are moved to Google Chat's default sections and are not deleted.
 * <p>  For details, see [Create and organize sections in Google Chat](https://support.google.com/chat/answer/16059854).
 * <p>  Requires [user authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user) with the [authorization scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
 * <p>    - `https://www.googleapis.com/auth/chat.users.sections`</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> deleteSection(DeleteSectionRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> deleteSection(SectionName name)
 *           <li><p> deleteSection(String name)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> deleteSectionCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> UpdateSection</td>
 *      <td><p> Updates a section. Only sections of type `CUSTOM_SECTION` can be updated. For details, see [Create and organize sections in Google Chat](https://support.google.com/chat/answer/16059854).
 * <p>  Requires [user authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user) with the [authorization scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
 * <p>    - `https://www.googleapis.com/auth/chat.users.sections`</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> updateSection(UpdateSectionRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> updateSection(Section section, FieldMask updateMask)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> updateSectionCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> ListSections</td>
 *      <td><p> Lists sections available to the Chat user. Sections help users group their conversations and customize the list of spaces displayed in Chat navigation panel. For details, see [Create and organize sections in Google Chat](https://support.google.com/chat/answer/16059854).
 * <p>  Requires [user authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user) with the [authorization scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
 * <p>    - `https://www.googleapis.com/auth/chat.users.sections`   - `https://www.googleapis.com/auth/chat.users.sections.readonly`</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> listSections(ListSectionsRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> listSections(UserName parent)
 *           <li><p> listSections(String parent)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> listSectionsPagedCallable()
 *           <li><p> listSectionsCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> PositionSection</td>
 *      <td><p> Changes the sort order of a section. For details, see [Create and organize sections in Google Chat](https://support.google.com/chat/answer/16059854).
 * <p>  Requires [user authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user) with the [authorization scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
 * <p>    - `https://www.googleapis.com/auth/chat.users.sections`</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> positionSection(PositionSectionRequest request)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> positionSectionCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> ListSectionItems</td>
 *      <td><p> Lists items in a section.
 * <p>  Only spaces can be section items. For details, see [Create and organize sections in Google Chat](https://support.google.com/chat/answer/16059854).
 * <p>  Requires [user authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user) with the [authorization scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
 * <p>    - `https://www.googleapis.com/auth/chat.users.sections`   - `https://www.googleapis.com/auth/chat.users.sections.readonly`</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> listSectionItems(ListSectionItemsRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> listSectionItems(SectionName parent)
 *           <li><p> listSectionItems(String parent)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> listSectionItemsPagedCallable()
 *           <li><p> listSectionItemsCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> MoveSectionItem</td>
 *      <td><p> Moves an item from one section to another. For example, if a section contains spaces, this method can be used to move a space to a different section. For details, see [Create and organize sections in Google Chat](https://support.google.com/chat/answer/16059854).
 * <p>  Requires [user authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user) with the [authorization scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
 * <p>    - `https://www.googleapis.com/auth/chat.users.sections`</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> moveSectionItem(MoveSectionItemRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> moveSectionItem(SectionItemName name, SectionName targetSection)
 *           <li><p> moveSectionItem(SectionItemName name, String targetSection)
 *           <li><p> moveSectionItem(String name, SectionName targetSection)
 *           <li><p> moveSectionItem(String name, String targetSection)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> moveSectionItemCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> ReplaceMessageCards</td>
 *      <td><p> Replaces the cards included in a message.
 * <p>  A Chat app can only replace cards on a human-created message if the message already contains cards, and the cards were created by the app.
 * <p>  If the app replaces the cards with an empty list, the cards are removed. After removing the cards, the app cannot add cards back to the message.
 * <p>  Requires [app authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app) with the [authorization scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):   - `https://www.googleapis.com/auth/chat.bot`</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> replaceMessageCards(ReplaceMessageCardsRequest request)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> replaceMessageCardsCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *  </table>
 *
 * <p>See the individual methods for example code.
 *
 * <p>Many parameters require resource names to be formatted in a particular way. To assist with
 * these names, generated resource name classes (ending in {@code Name}) provide static {@code of},
 * {@code format}, {@code parse}, and {@code isParsableFrom} methods to construct, validate, and
 * extract individual identifiers from resource names.
 *
 * <p>This class can be customized by passing in a custom instance of ChatServiceSettings to
 * create(). For example:
 *
 * <p>To customize credentials:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * GoogleCredentials myCredentials = GoogleCredentials.getApplicationDefault();
 * ChatServiceSettings chatServiceSettings =
 *     ChatServiceSettings.newBuilder()
 *         .setCredentialsProvider(FixedCredentialsProvider.create(myCredentials))
 *         .build();
 * ChatServiceClient chatServiceClient = ChatServiceClient.create(chatServiceSettings);
 * // Reuse the client across requests, and close it on application shutdown.
 * chatServiceClient.close();
 * }</pre>
 *
 * <p>To customize the endpoint:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * String myEndpoint = "my-endpoint:443";
 * ChatServiceSettings chatServiceSettings =
 *     ChatServiceSettings.newBuilder().setEndpoint(myEndpoint).build();
 * ChatServiceClient chatServiceClient = ChatServiceClient.create(chatServiceSettings);
 * // Reuse the client across requests, and close it on application shutdown.
 * chatServiceClient.close();
 * }</pre>
 *
 * <p>To use REST (HTTP1.1/JSON) transport (instead of gRPC) for sending and receiving requests over
 * the wire:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * ChatServiceSettings chatServiceSettings = ChatServiceSettings.newHttpJsonBuilder().build();
 * ChatServiceClient chatServiceClient = ChatServiceClient.create(chatServiceSettings);
 * // Reuse the client across requests, and close it on application shutdown.
 * chatServiceClient.close();
 * }</pre>
 *
 * <p>Please refer to the GitHub repository's samples for more quickstart code snippets.
 */
@NullMarked
@Generated("by gapic-generator-java")
public class ChatServiceClient implements BackgroundResource {
  private final @Nullable ChatServiceSettings settings;
  private final ChatServiceStub stub;

  /** Constructs an instance of ChatServiceClient with default settings. */
  public static final ChatServiceClient create() throws IOException {
    return create(ChatServiceSettings.newBuilder().build());
  }

  /**
   * Constructs an instance of ChatServiceClient, using the given settings. The channels are created
   * based on the settings passed in, or defaults for any settings that are not set.
   */
  public static final ChatServiceClient create(ChatServiceSettings settings) throws IOException {
    return new ChatServiceClient(settings);
  }

  /**
   * Constructs an instance of ChatServiceClient, using the given stub for making calls. This is for
   * advanced usage - prefer using create(ChatServiceSettings).
   */
  public static final ChatServiceClient create(ChatServiceStub stub) {
    return new ChatServiceClient(stub);
  }

  /**
   * Constructs an instance of ChatServiceClient, using the given settings. This is protected so
   * that it is easy to make a subclass, but otherwise, the static factory methods should be
   * preferred.
   */
  protected ChatServiceClient(ChatServiceSettings settings) throws IOException {
    this.settings = settings;
    this.stub = ((ChatServiceStubSettings) settings.getStubSettings()).createStub();
  }

  protected ChatServiceClient(ChatServiceStub stub) {
    this.settings = null;
    this.stub = stub;
  }

  public final @Nullable ChatServiceSettings getSettings() {
    return settings;
  }

  public ChatServiceStub getStub() {
    return stub;
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Creates a message in a Google Chat space. For an example, see [Send a
   * message](https://developers.google.com/workspace/chat/create-messages).
   *
   * <p>Supports the following types of
   * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
   *
   * <p>- [App
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
   * with the authorization scope: - `https://www.googleapis.com/auth/chat.bot` - [User
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with one of the following authorization scopes: -
   * `https://www.googleapis.com/auth/chat.messages.create` -
   * `https://www.googleapis.com/auth/chat.messages` - `https://www.googleapis.com/auth/chat.import`
   * (import mode spaces only)
   *
   * <p>Chat attributes the message sender differently depending on the type of authentication that
   * you use in your request.
   *
   * <p>The following image shows how Chat attributes a message when you use app authentication.
   * Chat displays the Chat app as the message sender. The content of the message can contain text
   * (`text`), cards (`cardsV2`), and accessory widgets (`accessoryWidgets`).
   *
   * <p>![Message sent with app
   * authentication](https://developers.google.com/workspace/chat/images/message-app-auth.svg)
   *
   * <p>The following image shows how Chat attributes a message when you use user authentication.
   * Chat displays the user as the message sender and attributes the Chat app to the message by
   * displaying its name. The content of message can only contain text (`text`).
   *
   * <p>![Message sent with user
   * authentication](https://developers.google.com/workspace/chat/images/message-user-auth.svg)
   *
   * <p>The maximum message size, including the message contents, is 32,000 bytes.
   *
   * <p>For [webhook](https://developers.google.com/workspace/chat/quickstart/webhooks) requests,
   * the response doesn't contain the full message. The response only populates the `name` and
   * `thread.name` fields in addition to the information that was in the request.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   SpaceName parent = SpaceName.of("[SPACE]");
   *   Message message = Message.newBuilder().build();
   *   String messageId = "messageId-1440013438";
   *   Message response = chatServiceClient.createMessage(parent, message, messageId);
   * }
   * }</pre>
   *
   * @param parent Required. The resource name of the space in which to create a message.
   *     <p>Format: `spaces/{space}`
   * @param message Required. Message body.
   * @param messageId Optional. A custom ID for a message. Lets Chat apps get, update, or delete a
   *     message without needing to store the system-assigned ID in the message's resource name
   *     (represented in the message `name` field).
   *     <p>The value for this field must meet the following requirements:
   *     <ul>
   *       <li>Begins with `client-`. For example, `client-custom-name` is a valid custom ID, but
   *           `custom-name` is not.
   *       <li>Contains up to 63 characters and only lowercase letters, numbers, and hyphens.
   *       <li>Is unique within a space. A Chat app can't use the same custom ID for different
   *           messages.
   *     </ul>
   *     <p>For details, see [Name a
   *     message](https://developers.google.com/workspace/chat/create-messages#name_a_created_message).
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final Message createMessage(
      @Nullable SpaceName parent, Message message, String messageId) {
    CreateMessageRequest request =
        CreateMessageRequest.newBuilder()
            .setParent(parent == null ? null : parent.toString())
            .setMessage(message)
            .setMessageId(messageId)
            .build();
    return createMessage(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Creates a message in a Google Chat space. For an example, see [Send a
   * message](https://developers.google.com/workspace/chat/create-messages).
   *
   * <p>Supports the following types of
   * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
   *
   * <p>- [App
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
   * with the authorization scope: - `https://www.googleapis.com/auth/chat.bot` - [User
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with one of the following authorization scopes: -
   * `https://www.googleapis.com/auth/chat.messages.create` -
   * `https://www.googleapis.com/auth/chat.messages` - `https://www.googleapis.com/auth/chat.import`
   * (import mode spaces only)
   *
   * <p>Chat attributes the message sender differently depending on the type of authentication that
   * you use in your request.
   *
   * <p>The following image shows how Chat attributes a message when you use app authentication.
   * Chat displays the Chat app as the message sender. The content of the message can contain text
   * (`text`), cards (`cardsV2`), and accessory widgets (`accessoryWidgets`).
   *
   * <p>![Message sent with app
   * authentication](https://developers.google.com/workspace/chat/images/message-app-auth.svg)
   *
   * <p>The following image shows how Chat attributes a message when you use user authentication.
   * Chat displays the user as the message sender and attributes the Chat app to the message by
   * displaying its name. The content of message can only contain text (`text`).
   *
   * <p>![Message sent with user
   * authentication](https://developers.google.com/workspace/chat/images/message-user-auth.svg)
   *
   * <p>The maximum message size, including the message contents, is 32,000 bytes.
   *
   * <p>For [webhook](https://developers.google.com/workspace/chat/quickstart/webhooks) requests,
   * the response doesn't contain the full message. The response only populates the `name` and
   * `thread.name` fields in addition to the information that was in the request.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   String parent = SpaceName.of("[SPACE]").toString();
   *   Message message = Message.newBuilder().build();
   *   String messageId = "messageId-1440013438";
   *   Message response = chatServiceClient.createMessage(parent, message, messageId);
   * }
   * }</pre>
   *
   * @param parent Required. The resource name of the space in which to create a message.
   *     <p>Format: `spaces/{space}`
   * @param message Required. Message body.
   * @param messageId Optional. A custom ID for a message. Lets Chat apps get, update, or delete a
   *     message without needing to store the system-assigned ID in the message's resource name
   *     (represented in the message `name` field).
   *     <p>The value for this field must meet the following requirements:
   *     <ul>
   *       <li>Begins with `client-`. For example, `client-custom-name` is a valid custom ID, but
   *           `custom-name` is not.
   *       <li>Contains up to 63 characters and only lowercase letters, numbers, and hyphens.
   *       <li>Is unique within a space. A Chat app can't use the same custom ID for different
   *           messages.
   *     </ul>
   *     <p>For details, see [Name a
   *     message](https://developers.google.com/workspace/chat/create-messages#name_a_created_message).
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final Message createMessage(String parent, Message message, String messageId) {
    CreateMessageRequest request =
        CreateMessageRequest.newBuilder()
            .setParent(parent)
            .setMessage(message)
            .setMessageId(messageId)
            .build();
    return createMessage(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Creates a message in a Google Chat space. For an example, see [Send a
   * message](https://developers.google.com/workspace/chat/create-messages).
   *
   * <p>Supports the following types of
   * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
   *
   * <p>- [App
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
   * with the authorization scope: - `https://www.googleapis.com/auth/chat.bot` - [User
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with one of the following authorization scopes: -
   * `https://www.googleapis.com/auth/chat.messages.create` -
   * `https://www.googleapis.com/auth/chat.messages` - `https://www.googleapis.com/auth/chat.import`
   * (import mode spaces only)
   *
   * <p>Chat attributes the message sender differently depending on the type of authentication that
   * you use in your request.
   *
   * <p>The following image shows how Chat attributes a message when you use app authentication.
   * Chat displays the Chat app as the message sender. The content of the message can contain text
   * (`text`), cards (`cardsV2`), and accessory widgets (`accessoryWidgets`).
   *
   * <p>![Message sent with app
   * authentication](https://developers.google.com/workspace/chat/images/message-app-auth.svg)
   *
   * <p>The following image shows how Chat attributes a message when you use user authentication.
   * Chat displays the user as the message sender and attributes the Chat app to the message by
   * displaying its name. The content of message can only contain text (`text`).
   *
   * <p>![Message sent with user
   * authentication](https://developers.google.com/workspace/chat/images/message-user-auth.svg)
   *
   * <p>The maximum message size, including the message contents, is 32,000 bytes.
   *
   * <p>For [webhook](https://developers.google.com/workspace/chat/quickstart/webhooks) requests,
   * the response doesn't contain the full message. The response only populates the `name` and
   * `thread.name` fields in addition to the information that was in the request.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   CreateMessageRequest request =
   *       CreateMessageRequest.newBuilder()
   *           .setParent(SpaceName.of("[SPACE]").toString())
   *           .setMessage(Message.newBuilder().build())
   *           .setThreadKey("threadKey-1562254347")
   *           .setRequestId("requestId693933066")
   *           .setMessageId("messageId-1440013438")
   *           .setCreateMessageNotificationOptions(
   *               CreateMessageNotificationOptions.newBuilder().build())
   *           .build();
   *   Message response = chatServiceClient.createMessage(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final Message createMessage(CreateMessageRequest request) {
    return createMessageCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code createMessage(...)} on this
   * client and configure <a href="https://docs.cloud.google.com/java/docs/client-retries">retries
   * or timeouts</a> through {@link ChatServiceSettings}.
   *
   * <p>Creates a message in a Google Chat space. For an example, see [Send a
   * message](https://developers.google.com/workspace/chat/create-messages).
   *
   * <p>Supports the following types of
   * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
   *
   * <p>- [App
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
   * with the authorization scope: - `https://www.googleapis.com/auth/chat.bot` - [User
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with one of the following authorization scopes: -
   * `https://www.googleapis.com/auth/chat.messages.create` -
   * `https://www.googleapis.com/auth/chat.messages` - `https://www.googleapis.com/auth/chat.import`
   * (import mode spaces only)
   *
   * <p>Chat attributes the message sender differently depending on the type of authentication that
   * you use in your request.
   *
   * <p>The following image shows how Chat attributes a message when you use app authentication.
   * Chat displays the Chat app as the message sender. The content of the message can contain text
   * (`text`), cards (`cardsV2`), and accessory widgets (`accessoryWidgets`).
   *
   * <p>![Message sent with app
   * authentication](https://developers.google.com/workspace/chat/images/message-app-auth.svg)
   *
   * <p>The following image shows how Chat attributes a message when you use user authentication.
   * Chat displays the user as the message sender and attributes the Chat app to the message by
   * displaying its name. The content of message can only contain text (`text`).
   *
   * <p>![Message sent with user
   * authentication](https://developers.google.com/workspace/chat/images/message-user-auth.svg)
   *
   * <p>The maximum message size, including the message contents, is 32,000 bytes.
   *
   * <p>For [webhook](https://developers.google.com/workspace/chat/quickstart/webhooks) requests,
   * the response doesn't contain the full message. The response only populates the `name` and
   * `thread.name` fields in addition to the information that was in the request.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   CreateMessageRequest request =
   *       CreateMessageRequest.newBuilder()
   *           .setParent(SpaceName.of("[SPACE]").toString())
   *           .setMessage(Message.newBuilder().build())
   *           .setThreadKey("threadKey-1562254347")
   *           .setRequestId("requestId693933066")
   *           .setMessageId("messageId-1440013438")
   *           .setCreateMessageNotificationOptions(
   *               CreateMessageNotificationOptions.newBuilder().build())
   *           .build();
   *   ApiFuture<Message> future = chatServiceClient.createMessageCallable().futureCall(request);
   *   // Do something.
   *   Message response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<CreateMessageRequest, Message> createMessageCallable() {
    return stub.createMessageCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists messages in a space that the caller is a member of, including messages from blocked
   * members and spaces. System messages, like those announcing new space members, aren't included.
   * If you list messages from a space with no messages, the response is an empty object. When using
   * a REST/HTTP interface, the response contains an empty JSON object, `{}`. For an example, see
   * [List messages](https://developers.google.com/workspace/chat/api/guides/v1/messages/list).
   *
   * <p>Supports the following types of
   * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
   *
   * <p>- [App
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
   * with [administrator approval](https://support.google.com/a?p=chat-app-auth) with the
   * authorization scope: - `https://www.googleapis.com/auth/chat.app.messages.readonly`. When using
   * this authentication scope, this method only returns public messages in a space. It doesn't
   * include private messages.
   *
   * <p>- [User
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with one of the following authorization scopes: -
   * `https://www.googleapis.com/auth/chat.messages.readonly` -
   * `https://www.googleapis.com/auth/chat.messages` - `https://www.googleapis.com/auth/chat.import`
   * (import mode spaces only)
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   SpaceName parent = SpaceName.of("[SPACE]");
   *   for (Message element : chatServiceClient.listMessages(parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. The resource name of the space to list messages from.
   *     <p>Format: `spaces/{space}`
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListMessagesPagedResponse listMessages(@Nullable SpaceName parent) {
    ListMessagesRequest request =
        ListMessagesRequest.newBuilder()
            .setParent(parent == null ? null : parent.toString())
            .build();
    return listMessages(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists messages in a space that the caller is a member of, including messages from blocked
   * members and spaces. System messages, like those announcing new space members, aren't included.
   * If you list messages from a space with no messages, the response is an empty object. When using
   * a REST/HTTP interface, the response contains an empty JSON object, `{}`. For an example, see
   * [List messages](https://developers.google.com/workspace/chat/api/guides/v1/messages/list).
   *
   * <p>Supports the following types of
   * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
   *
   * <p>- [App
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
   * with [administrator approval](https://support.google.com/a?p=chat-app-auth) with the
   * authorization scope: - `https://www.googleapis.com/auth/chat.app.messages.readonly`. When using
   * this authentication scope, this method only returns public messages in a space. It doesn't
   * include private messages.
   *
   * <p>- [User
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with one of the following authorization scopes: -
   * `https://www.googleapis.com/auth/chat.messages.readonly` -
   * `https://www.googleapis.com/auth/chat.messages` - `https://www.googleapis.com/auth/chat.import`
   * (import mode spaces only)
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   String parent = SpaceName.of("[SPACE]").toString();
   *   for (Message element : chatServiceClient.listMessages(parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. The resource name of the space to list messages from.
   *     <p>Format: `spaces/{space}`
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListMessagesPagedResponse listMessages(String parent) {
    ListMessagesRequest request = ListMessagesRequest.newBuilder().setParent(parent).build();
    return listMessages(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists messages in a space that the caller is a member of, including messages from blocked
   * members and spaces. System messages, like those announcing new space members, aren't included.
   * If you list messages from a space with no messages, the response is an empty object. When using
   * a REST/HTTP interface, the response contains an empty JSON object, `{}`. For an example, see
   * [List messages](https://developers.google.com/workspace/chat/api/guides/v1/messages/list).
   *
   * <p>Supports the following types of
   * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
   *
   * <p>- [App
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
   * with [administrator approval](https://support.google.com/a?p=chat-app-auth) with the
   * authorization scope: - `https://www.googleapis.com/auth/chat.app.messages.readonly`. When using
   * this authentication scope, this method only returns public messages in a space. It doesn't
   * include private messages.
   *
   * <p>- [User
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with one of the following authorization scopes: -
   * `https://www.googleapis.com/auth/chat.messages.readonly` -
   * `https://www.googleapis.com/auth/chat.messages` - `https://www.googleapis.com/auth/chat.import`
   * (import mode spaces only)
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   ListMessagesRequest request =
   *       ListMessagesRequest.newBuilder()
   *           .setParent(SpaceName.of("[SPACE]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .setOrderBy("orderBy-1207110587")
   *           .setShowDeleted(true)
   *           .setMarkupSyntax(MarkupSyntax.forNumber(0))
   *           .build();
   *   for (Message element : chatServiceClient.listMessages(request).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListMessagesPagedResponse listMessages(ListMessagesRequest request) {
    return listMessagesPagedCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists messages in a space that the caller is a member of, including messages from blocked
   * members and spaces. System messages, like those announcing new space members, aren't included.
   * If you list messages from a space with no messages, the response is an empty object. When using
   * a REST/HTTP interface, the response contains an empty JSON object, `{}`. For an example, see
   * [List messages](https://developers.google.com/workspace/chat/api/guides/v1/messages/list).
   *
   * <p>Supports the following types of
   * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
   *
   * <p>- [App
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
   * with [administrator approval](https://support.google.com/a?p=chat-app-auth) with the
   * authorization scope: - `https://www.googleapis.com/auth/chat.app.messages.readonly`. When using
   * this authentication scope, this method only returns public messages in a space. It doesn't
   * include private messages.
   *
   * <p>- [User
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with one of the following authorization scopes: -
   * `https://www.googleapis.com/auth/chat.messages.readonly` -
   * `https://www.googleapis.com/auth/chat.messages` - `https://www.googleapis.com/auth/chat.import`
   * (import mode spaces only)
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   ListMessagesRequest request =
   *       ListMessagesRequest.newBuilder()
   *           .setParent(SpaceName.of("[SPACE]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .setOrderBy("orderBy-1207110587")
   *           .setShowDeleted(true)
   *           .setMarkupSyntax(MarkupSyntax.forNumber(0))
   *           .build();
   *   ApiFuture<Message> future = chatServiceClient.listMessagesPagedCallable().futureCall(request);
   *   // Do something.
   *   for (Message element : future.get().iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   */
  public final UnaryCallable<ListMessagesRequest, ListMessagesPagedResponse>
      listMessagesPagedCallable() {
    return stub.listMessagesPagedCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that fetches a single unpaged response without automatic pagination. For most use cases, prefer
   * {@code listMessages(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link ChatServiceSettings}.
   *
   * <p>Lists messages in a space that the caller is a member of, including messages from blocked
   * members and spaces. System messages, like those announcing new space members, aren't included.
   * If you list messages from a space with no messages, the response is an empty object. When using
   * a REST/HTTP interface, the response contains an empty JSON object, `{}`. For an example, see
   * [List messages](https://developers.google.com/workspace/chat/api/guides/v1/messages/list).
   *
   * <p>Supports the following types of
   * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
   *
   * <p>- [App
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
   * with [administrator approval](https://support.google.com/a?p=chat-app-auth) with the
   * authorization scope: - `https://www.googleapis.com/auth/chat.app.messages.readonly`. When using
   * this authentication scope, this method only returns public messages in a space. It doesn't
   * include private messages.
   *
   * <p>- [User
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with one of the following authorization scopes: -
   * `https://www.googleapis.com/auth/chat.messages.readonly` -
   * `https://www.googleapis.com/auth/chat.messages` - `https://www.googleapis.com/auth/chat.import`
   * (import mode spaces only)
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   ListMessagesRequest request =
   *       ListMessagesRequest.newBuilder()
   *           .setParent(SpaceName.of("[SPACE]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .setOrderBy("orderBy-1207110587")
   *           .setShowDeleted(true)
   *           .setMarkupSyntax(MarkupSyntax.forNumber(0))
   *           .build();
   *   while (true) {
   *     ListMessagesResponse response = chatServiceClient.listMessagesCallable().call(request);
   *     for (Message element : response.getMessagesList()) {
   *       // doThingsWith(element);
   *     }
   *     String nextPageToken = response.getNextPageToken();
   *     if (!Strings.isNullOrEmpty(nextPageToken)) {
   *       request = request.toBuilder().setPageToken(nextPageToken).build();
   *     } else {
   *       break;
   *     }
   *   }
   * }
   * }</pre>
   */
  public final UnaryCallable<ListMessagesRequest, ListMessagesResponse> listMessagesCallable() {
    return stub.listMessagesCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists memberships in a space. For an example, see [List users and Google Chat apps in a
   * space](https://developers.google.com/workspace/chat/list-members). Listing memberships with
   * [app
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
   * lists memberships in spaces that the Chat app has access to, but excludes Chat app memberships,
   * including its own. Listing memberships with [User
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * lists memberships in spaces that the authenticated user has access to.
   *
   * <p>Supports the following types of
   * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
   *
   * <p>- [App
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
   * with one of the following authorization scopes: - `https://www.googleapis.com/auth/chat.bot` -
   * `https://www.googleapis.com/auth/chat.app.memberships` (requires [administrator
   * approval](https://support.google.com/a?p=chat-app-auth))
   *
   * <p>- [User
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with one of the following authorization scopes: -
   * `https://www.googleapis.com/auth/chat.memberships.readonly` -
   * `https://www.googleapis.com/auth/chat.memberships` -
   * `https://www.googleapis.com/auth/chat.import` (import mode spaces only) - User authentication
   * grants administrator privileges when an administrator account authenticates, `use_admin_access`
   * is `true`, and one of the following authorization scopes is used: -
   * `https://www.googleapis.com/auth/chat.admin.memberships.readonly` -
   * `https://www.googleapis.com/auth/chat.admin.memberships`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   SpaceName parent = SpaceName.of("[SPACE]");
   *   for (Membership element : chatServiceClient.listMemberships(parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. The resource name of the space for which to fetch a membership list.
   *     <p>Format: spaces/{space}
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListMembershipsPagedResponse listMemberships(@Nullable SpaceName parent) {
    ListMembershipsRequest request =
        ListMembershipsRequest.newBuilder()
            .setParent(parent == null ? null : parent.toString())
            .build();
    return listMemberships(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists memberships in a space. For an example, see [List users and Google Chat apps in a
   * space](https://developers.google.com/workspace/chat/list-members). Listing memberships with
   * [app
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
   * lists memberships in spaces that the Chat app has access to, but excludes Chat app memberships,
   * including its own. Listing memberships with [User
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * lists memberships in spaces that the authenticated user has access to.
   *
   * <p>Supports the following types of
   * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
   *
   * <p>- [App
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
   * with one of the following authorization scopes: - `https://www.googleapis.com/auth/chat.bot` -
   * `https://www.googleapis.com/auth/chat.app.memberships` (requires [administrator
   * approval](https://support.google.com/a?p=chat-app-auth))
   *
   * <p>- [User
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with one of the following authorization scopes: -
   * `https://www.googleapis.com/auth/chat.memberships.readonly` -
   * `https://www.googleapis.com/auth/chat.memberships` -
   * `https://www.googleapis.com/auth/chat.import` (import mode spaces only) - User authentication
   * grants administrator privileges when an administrator account authenticates, `use_admin_access`
   * is `true`, and one of the following authorization scopes is used: -
   * `https://www.googleapis.com/auth/chat.admin.memberships.readonly` -
   * `https://www.googleapis.com/auth/chat.admin.memberships`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   String parent = SpaceName.of("[SPACE]").toString();
   *   for (Membership element : chatServiceClient.listMemberships(parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. The resource name of the space for which to fetch a membership list.
   *     <p>Format: spaces/{space}
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListMembershipsPagedResponse listMemberships(String parent) {
    ListMembershipsRequest request = ListMembershipsRequest.newBuilder().setParent(parent).build();
    return listMemberships(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists memberships in a space. For an example, see [List users and Google Chat apps in a
   * space](https://developers.google.com/workspace/chat/list-members). Listing memberships with
   * [app
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
   * lists memberships in spaces that the Chat app has access to, but excludes Chat app memberships,
   * including its own. Listing memberships with [User
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * lists memberships in spaces that the authenticated user has access to.
   *
   * <p>Supports the following types of
   * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
   *
   * <p>- [App
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
   * with one of the following authorization scopes: - `https://www.googleapis.com/auth/chat.bot` -
   * `https://www.googleapis.com/auth/chat.app.memberships` (requires [administrator
   * approval](https://support.google.com/a?p=chat-app-auth))
   *
   * <p>- [User
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with one of the following authorization scopes: -
   * `https://www.googleapis.com/auth/chat.memberships.readonly` -
   * `https://www.googleapis.com/auth/chat.memberships` -
   * `https://www.googleapis.com/auth/chat.import` (import mode spaces only) - User authentication
   * grants administrator privileges when an administrator account authenticates, `use_admin_access`
   * is `true`, and one of the following authorization scopes is used: -
   * `https://www.googleapis.com/auth/chat.admin.memberships.readonly` -
   * `https://www.googleapis.com/auth/chat.admin.memberships`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   ListMembershipsRequest request =
   *       ListMembershipsRequest.newBuilder()
   *           .setParent(SpaceName.of("[SPACE]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .setShowGroups(true)
   *           .setShowInvited(true)
   *           .setUseAdminAccess(true)
   *           .build();
   *   for (Membership element : chatServiceClient.listMemberships(request).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListMembershipsPagedResponse listMemberships(ListMembershipsRequest request) {
    return listMembershipsPagedCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists memberships in a space. For an example, see [List users and Google Chat apps in a
   * space](https://developers.google.com/workspace/chat/list-members). Listing memberships with
   * [app
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
   * lists memberships in spaces that the Chat app has access to, but excludes Chat app memberships,
   * including its own. Listing memberships with [User
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * lists memberships in spaces that the authenticated user has access to.
   *
   * <p>Supports the following types of
   * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
   *
   * <p>- [App
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
   * with one of the following authorization scopes: - `https://www.googleapis.com/auth/chat.bot` -
   * `https://www.googleapis.com/auth/chat.app.memberships` (requires [administrator
   * approval](https://support.google.com/a?p=chat-app-auth))
   *
   * <p>- [User
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with one of the following authorization scopes: -
   * `https://www.googleapis.com/auth/chat.memberships.readonly` -
   * `https://www.googleapis.com/auth/chat.memberships` -
   * `https://www.googleapis.com/auth/chat.import` (import mode spaces only) - User authentication
   * grants administrator privileges when an administrator account authenticates, `use_admin_access`
   * is `true`, and one of the following authorization scopes is used: -
   * `https://www.googleapis.com/auth/chat.admin.memberships.readonly` -
   * `https://www.googleapis.com/auth/chat.admin.memberships`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   ListMembershipsRequest request =
   *       ListMembershipsRequest.newBuilder()
   *           .setParent(SpaceName.of("[SPACE]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .setShowGroups(true)
   *           .setShowInvited(true)
   *           .setUseAdminAccess(true)
   *           .build();
   *   ApiFuture<Membership> future =
   *       chatServiceClient.listMembershipsPagedCallable().futureCall(request);
   *   // Do something.
   *   for (Membership element : future.get().iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   */
  public final UnaryCallable<ListMembershipsRequest, ListMembershipsPagedResponse>
      listMembershipsPagedCallable() {
    return stub.listMembershipsPagedCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that fetches a single unpaged response without automatic pagination. For most use cases, prefer
   * {@code listMemberships(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link ChatServiceSettings}.
   *
   * <p>Lists memberships in a space. For an example, see [List users and Google Chat apps in a
   * space](https://developers.google.com/workspace/chat/list-members). Listing memberships with
   * [app
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
   * lists memberships in spaces that the Chat app has access to, but excludes Chat app memberships,
   * including its own. Listing memberships with [User
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * lists memberships in spaces that the authenticated user has access to.
   *
   * <p>Supports the following types of
   * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
   *
   * <p>- [App
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
   * with one of the following authorization scopes: - `https://www.googleapis.com/auth/chat.bot` -
   * `https://www.googleapis.com/auth/chat.app.memberships` (requires [administrator
   * approval](https://support.google.com/a?p=chat-app-auth))
   *
   * <p>- [User
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with one of the following authorization scopes: -
   * `https://www.googleapis.com/auth/chat.memberships.readonly` -
   * `https://www.googleapis.com/auth/chat.memberships` -
   * `https://www.googleapis.com/auth/chat.import` (import mode spaces only) - User authentication
   * grants administrator privileges when an administrator account authenticates, `use_admin_access`
   * is `true`, and one of the following authorization scopes is used: -
   * `https://www.googleapis.com/auth/chat.admin.memberships.readonly` -
   * `https://www.googleapis.com/auth/chat.admin.memberships`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   ListMembershipsRequest request =
   *       ListMembershipsRequest.newBuilder()
   *           .setParent(SpaceName.of("[SPACE]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .setShowGroups(true)
   *           .setShowInvited(true)
   *           .setUseAdminAccess(true)
   *           .build();
   *   while (true) {
   *     ListMembershipsResponse response =
   *         chatServiceClient.listMembershipsCallable().call(request);
   *     for (Membership element : response.getMembershipsList()) {
   *       // doThingsWith(element);
   *     }
   *     String nextPageToken = response.getNextPageToken();
   *     if (!Strings.isNullOrEmpty(nextPageToken)) {
   *       request = request.toBuilder().setPageToken(nextPageToken).build();
   *     } else {
   *       break;
   *     }
   *   }
   * }
   * }</pre>
   */
  public final UnaryCallable<ListMembershipsRequest, ListMembershipsResponse>
      listMembershipsCallable() {
    return stub.listMembershipsCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns details about a membership. For an example, see [Get details about a user's or Google
   * Chat app's membership](https://developers.google.com/workspace/chat/get-members).
   *
   * <p>Supports the following types of
   * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
   *
   * <p>- [App
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
   * with one of the following authorization scopes: - `https://www.googleapis.com/auth/chat.bot` -
   * `https://www.googleapis.com/auth/chat.app.memberships` (requires [administrator
   * approval](https://support.google.com/a?p=chat-app-auth))
   *
   * <p>- [User
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with one of the following authorization scopes: -
   * `https://www.googleapis.com/auth/chat.memberships.readonly` -
   * `https://www.googleapis.com/auth/chat.memberships` - User authentication grants administrator
   * privileges when an administrator account authenticates, `use_admin_access` is `true`, and one
   * of the following authorization scopes is used: -
   * `https://www.googleapis.com/auth/chat.admin.memberships.readonly` -
   * `https://www.googleapis.com/auth/chat.admin.memberships`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   MembershipName name = MembershipName.of("[SPACE]", "[MEMBER]");
   *   Membership response = chatServiceClient.getMembership(name);
   * }
   * }</pre>
   *
   * @param name Required. Resource name of the membership to retrieve.
   *     <p>To get the app's own membership [by using user
   *     authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user),
   *     you can optionally use `spaces/{space}/members/app`.
   *     <p>Format: `spaces/{space}/members/{member}` or `spaces/{space}/members/app`
   *     <p>You can use the user's email as an alias for `{member}`. For example,
   *     `spaces/{space}/members/example{@literal @}gmail.com` where `example{@literal @}gmail.com`
   *     is the email of the Google Chat user.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final Membership getMembership(@Nullable MembershipName name) {
    GetMembershipRequest request =
        GetMembershipRequest.newBuilder().setName(name == null ? null : name.toString()).build();
    return getMembership(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns details about a membership. For an example, see [Get details about a user's or Google
   * Chat app's membership](https://developers.google.com/workspace/chat/get-members).
   *
   * <p>Supports the following types of
   * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
   *
   * <p>- [App
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
   * with one of the following authorization scopes: - `https://www.googleapis.com/auth/chat.bot` -
   * `https://www.googleapis.com/auth/chat.app.memberships` (requires [administrator
   * approval](https://support.google.com/a?p=chat-app-auth))
   *
   * <p>- [User
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with one of the following authorization scopes: -
   * `https://www.googleapis.com/auth/chat.memberships.readonly` -
   * `https://www.googleapis.com/auth/chat.memberships` - User authentication grants administrator
   * privileges when an administrator account authenticates, `use_admin_access` is `true`, and one
   * of the following authorization scopes is used: -
   * `https://www.googleapis.com/auth/chat.admin.memberships.readonly` -
   * `https://www.googleapis.com/auth/chat.admin.memberships`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   String name = MembershipName.of("[SPACE]", "[MEMBER]").toString();
   *   Membership response = chatServiceClient.getMembership(name);
   * }
   * }</pre>
   *
   * @param name Required. Resource name of the membership to retrieve.
   *     <p>To get the app's own membership [by using user
   *     authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user),
   *     you can optionally use `spaces/{space}/members/app`.
   *     <p>Format: `spaces/{space}/members/{member}` or `spaces/{space}/members/app`
   *     <p>You can use the user's email as an alias for `{member}`. For example,
   *     `spaces/{space}/members/example{@literal @}gmail.com` where `example{@literal @}gmail.com`
   *     is the email of the Google Chat user.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final Membership getMembership(String name) {
    GetMembershipRequest request = GetMembershipRequest.newBuilder().setName(name).build();
    return getMembership(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns details about a membership. For an example, see [Get details about a user's or Google
   * Chat app's membership](https://developers.google.com/workspace/chat/get-members).
   *
   * <p>Supports the following types of
   * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
   *
   * <p>- [App
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
   * with one of the following authorization scopes: - `https://www.googleapis.com/auth/chat.bot` -
   * `https://www.googleapis.com/auth/chat.app.memberships` (requires [administrator
   * approval](https://support.google.com/a?p=chat-app-auth))
   *
   * <p>- [User
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with one of the following authorization scopes: -
   * `https://www.googleapis.com/auth/chat.memberships.readonly` -
   * `https://www.googleapis.com/auth/chat.memberships` - User authentication grants administrator
   * privileges when an administrator account authenticates, `use_admin_access` is `true`, and one
   * of the following authorization scopes is used: -
   * `https://www.googleapis.com/auth/chat.admin.memberships.readonly` -
   * `https://www.googleapis.com/auth/chat.admin.memberships`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   GetMembershipRequest request =
   *       GetMembershipRequest.newBuilder()
   *           .setName(MembershipName.of("[SPACE]", "[MEMBER]").toString())
   *           .setUseAdminAccess(true)
   *           .build();
   *   Membership response = chatServiceClient.getMembership(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final Membership getMembership(GetMembershipRequest request) {
    return getMembershipCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code getMembership(...)} on this
   * client and configure <a href="https://docs.cloud.google.com/java/docs/client-retries">retries
   * or timeouts</a> through {@link ChatServiceSettings}.
   *
   * <p>Returns details about a membership. For an example, see [Get details about a user's or
   * Google Chat app's membership](https://developers.google.com/workspace/chat/get-members).
   *
   * <p>Supports the following types of
   * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
   *
   * <p>- [App
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
   * with one of the following authorization scopes: - `https://www.googleapis.com/auth/chat.bot` -
   * `https://www.googleapis.com/auth/chat.app.memberships` (requires [administrator
   * approval](https://support.google.com/a?p=chat-app-auth))
   *
   * <p>- [User
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with one of the following authorization scopes: -
   * `https://www.googleapis.com/auth/chat.memberships.readonly` -
   * `https://www.googleapis.com/auth/chat.memberships` - User authentication grants administrator
   * privileges when an administrator account authenticates, `use_admin_access` is `true`, and one
   * of the following authorization scopes is used: -
   * `https://www.googleapis.com/auth/chat.admin.memberships.readonly` -
   * `https://www.googleapis.com/auth/chat.admin.memberships`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   GetMembershipRequest request =
   *       GetMembershipRequest.newBuilder()
   *           .setName(MembershipName.of("[SPACE]", "[MEMBER]").toString())
   *           .setUseAdminAccess(true)
   *           .build();
   *   ApiFuture<Membership> future = chatServiceClient.getMembershipCallable().futureCall(request);
   *   // Do something.
   *   Membership response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<GetMembershipRequest, Membership> getMembershipCallable() {
    return stub.getMembershipCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns details about a message. For an example, see [Get details about a
   * message](https://developers.google.com/workspace/chat/get-messages).
   *
   * <p>Supports the following types of
   * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
   *
   * <p>- [App
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
   * with one of the following authorization scopes: - `https://www.googleapis.com/auth/chat.bot`:
   * When using this authorization scope, this method returns details about a message the Chat app
   * has access to, like direct messages and [slash
   * commands](https://developers.google.com/workspace/chat/slash-commands) that invoke the Chat
   * app. - `https://www.googleapis.com/auth/chat.app.messages.readonly` with [administrator
   * approval](https://support.google.com/a?p=chat-app-auth). When using this authentication scope,
   * this method returns details about a public message in a space.
   *
   * <p>- [User
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with one of the following authorization scopes: -
   * `https://www.googleapis.com/auth/chat.messages.readonly` -
   * `https://www.googleapis.com/auth/chat.messages`
   *
   * <p>Note: Might return a message from a blocked member or space.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   MessageName name = MessageName.of("[SPACE]", "[MESSAGE]");
   *   Message response = chatServiceClient.getMessage(name);
   * }
   * }</pre>
   *
   * @param name Required. Resource name of the message.
   *     <p>Format: `spaces/{space}/messages/{message}`
   *     <p>If you've set a custom ID for your message, you can use the value from the
   *     `clientAssignedMessageId` field for `{message}`. For details, see [Name a message]
   *     (https://developers.google.com/workspace/chat/create-messages#name_a_created_message).
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final Message getMessage(@Nullable MessageName name) {
    GetMessageRequest request =
        GetMessageRequest.newBuilder().setName(name == null ? null : name.toString()).build();
    return getMessage(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns details about a message. For an example, see [Get details about a
   * message](https://developers.google.com/workspace/chat/get-messages).
   *
   * <p>Supports the following types of
   * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
   *
   * <p>- [App
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
   * with one of the following authorization scopes: - `https://www.googleapis.com/auth/chat.bot`:
   * When using this authorization scope, this method returns details about a message the Chat app
   * has access to, like direct messages and [slash
   * commands](https://developers.google.com/workspace/chat/slash-commands) that invoke the Chat
   * app. - `https://www.googleapis.com/auth/chat.app.messages.readonly` with [administrator
   * approval](https://support.google.com/a?p=chat-app-auth). When using this authentication scope,
   * this method returns details about a public message in a space.
   *
   * <p>- [User
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with one of the following authorization scopes: -
   * `https://www.googleapis.com/auth/chat.messages.readonly` -
   * `https://www.googleapis.com/auth/chat.messages`
   *
   * <p>Note: Might return a message from a blocked member or space.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   String name = MessageName.of("[SPACE]", "[MESSAGE]").toString();
   *   Message response = chatServiceClient.getMessage(name);
   * }
   * }</pre>
   *
   * @param name Required. Resource name of the message.
   *     <p>Format: `spaces/{space}/messages/{message}`
   *     <p>If you've set a custom ID for your message, you can use the value from the
   *     `clientAssignedMessageId` field for `{message}`. For details, see [Name a message]
   *     (https://developers.google.com/workspace/chat/create-messages#name_a_created_message).
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final Message getMessage(String name) {
    GetMessageRequest request = GetMessageRequest.newBuilder().setName(name).build();
    return getMessage(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns details about a message. For an example, see [Get details about a
   * message](https://developers.google.com/workspace/chat/get-messages).
   *
   * <p>Supports the following types of
   * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
   *
   * <p>- [App
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
   * with one of the following authorization scopes: - `https://www.googleapis.com/auth/chat.bot`:
   * When using this authorization scope, this method returns details about a message the Chat app
   * has access to, like direct messages and [slash
   * commands](https://developers.google.com/workspace/chat/slash-commands) that invoke the Chat
   * app. - `https://www.googleapis.com/auth/chat.app.messages.readonly` with [administrator
   * approval](https://support.google.com/a?p=chat-app-auth). When using this authentication scope,
   * this method returns details about a public message in a space.
   *
   * <p>- [User
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with one of the following authorization scopes: -
   * `https://www.googleapis.com/auth/chat.messages.readonly` -
   * `https://www.googleapis.com/auth/chat.messages`
   *
   * <p>Note: Might return a message from a blocked member or space.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   GetMessageRequest request =
   *       GetMessageRequest.newBuilder()
   *           .setName(MessageName.of("[SPACE]", "[MESSAGE]").toString())
   *           .setMarkupSyntax(MarkupSyntax.forNumber(0))
   *           .build();
   *   Message response = chatServiceClient.getMessage(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final Message getMessage(GetMessageRequest request) {
    return getMessageCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code getMessage(...)} on this
   * client and configure <a href="https://docs.cloud.google.com/java/docs/client-retries">retries
   * or timeouts</a> through {@link ChatServiceSettings}.
   *
   * <p>Returns details about a message. For an example, see [Get details about a
   * message](https://developers.google.com/workspace/chat/get-messages).
   *
   * <p>Supports the following types of
   * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
   *
   * <p>- [App
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
   * with one of the following authorization scopes: - `https://www.googleapis.com/auth/chat.bot`:
   * When using this authorization scope, this method returns details about a message the Chat app
   * has access to, like direct messages and [slash
   * commands](https://developers.google.com/workspace/chat/slash-commands) that invoke the Chat
   * app. - `https://www.googleapis.com/auth/chat.app.messages.readonly` with [administrator
   * approval](https://support.google.com/a?p=chat-app-auth). When using this authentication scope,
   * this method returns details about a public message in a space.
   *
   * <p>- [User
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with one of the following authorization scopes: -
   * `https://www.googleapis.com/auth/chat.messages.readonly` -
   * `https://www.googleapis.com/auth/chat.messages`
   *
   * <p>Note: Might return a message from a blocked member or space.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   GetMessageRequest request =
   *       GetMessageRequest.newBuilder()
   *           .setName(MessageName.of("[SPACE]", "[MESSAGE]").toString())
   *           .setMarkupSyntax(MarkupSyntax.forNumber(0))
   *           .build();
   *   ApiFuture<Message> future = chatServiceClient.getMessageCallable().futureCall(request);
   *   // Do something.
   *   Message response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<GetMessageRequest, Message> getMessageCallable() {
    return stub.getMessageCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Updates a message. There's a difference between the `patch` and `update` methods. The `patch`
   * method uses a `patch` request while the `update` method uses a `put` request. We recommend
   * using the `patch` method. For an example, see [Update a
   * message](https://developers.google.com/workspace/chat/update-messages).
   *
   * <p>Supports the following types of
   * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
   *
   * <p>- [App
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
   * with the authorization scope: - `https://www.googleapis.com/auth/chat.bot`
   *
   * <p>- [User
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with one of the following authorization scopes: -
   * `https://www.googleapis.com/auth/chat.messages` - `https://www.googleapis.com/auth/chat.import`
   * (import mode spaces only)
   *
   * <p>When using app authentication, requests can only update messages created by the calling Chat
   * app.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   Message message = Message.newBuilder().build();
   *   FieldMask updateMask = FieldMask.newBuilder().build();
   *   Message response = chatServiceClient.updateMessage(message, updateMask);
   * }
   * }</pre>
   *
   * @param message Required. Message with fields updated.
   * @param updateMask Required. The field paths to update. Separate multiple values with commas or
   *     use `&#42;` to update all field paths.
   *     <p>Currently supported field paths:
   *     <p>- `text`
   *     <p>- `attachment`
   *     <p>- `cards` (Requires [app authentication](/chat/api/guides/auth/service-accounts).)
   *     <p>- `cards_v2` (Requires [app authentication](/chat/api/guides/auth/service-accounts).)
   *     <p>- `accessory_widgets` (Requires [app
   *     authentication](/chat/api/guides/auth/service-accounts).)
   *     <p>- `quoted_message_metadata` (Only allows removal of the quoted message.)
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final Message updateMessage(Message message, FieldMask updateMask) {
    UpdateMessageRequest request =
        UpdateMessageRequest.newBuilder().setMessage(message).setUpdateMask(updateMask).build();
    return updateMessage(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Updates a message. There's a difference between the `patch` and `update` methods. The `patch`
   * method uses a `patch` request while the `update` method uses a `put` request. We recommend
   * using the `patch` method. For an example, see [Update a
   * message](https://developers.google.com/workspace/chat/update-messages).
   *
   * <p>Supports the following types of
   * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
   *
   * <p>- [App
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
   * with the authorization scope: - `https://www.googleapis.com/auth/chat.bot`
   *
   * <p>- [User
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with one of the following authorization scopes: -
   * `https://www.googleapis.com/auth/chat.messages` - `https://www.googleapis.com/auth/chat.import`
   * (import mode spaces only)
   *
   * <p>When using app authentication, requests can only update messages created by the calling Chat
   * app.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   UpdateMessageRequest request =
   *       UpdateMessageRequest.newBuilder()
   *           .setMessage(Message.newBuilder().build())
   *           .setUpdateMask(FieldMask.newBuilder().build())
   *           .setAllowMissing(true)
   *           .build();
   *   Message response = chatServiceClient.updateMessage(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final Message updateMessage(UpdateMessageRequest request) {
    return updateMessageCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code updateMessage(...)} on this
   * client and configure <a href="https://docs.cloud.google.com/java/docs/client-retries">retries
   * or timeouts</a> through {@link ChatServiceSettings}.
   *
   * <p>Updates a message. There's a difference between the `patch` and `update` methods. The
   * `patch` method uses a `patch` request while the `update` method uses a `put` request. We
   * recommend using the `patch` method. For an example, see [Update a
   * message](https://developers.google.com/workspace/chat/update-messages).
   *
   * <p>Supports the following types of
   * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
   *
   * <p>- [App
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
   * with the authorization scope: - `https://www.googleapis.com/auth/chat.bot`
   *
   * <p>- [User
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with one of the following authorization scopes: -
   * `https://www.googleapis.com/auth/chat.messages` - `https://www.googleapis.com/auth/chat.import`
   * (import mode spaces only)
   *
   * <p>When using app authentication, requests can only update messages created by the calling Chat
   * app.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   UpdateMessageRequest request =
   *       UpdateMessageRequest.newBuilder()
   *           .setMessage(Message.newBuilder().build())
   *           .setUpdateMask(FieldMask.newBuilder().build())
   *           .setAllowMissing(true)
   *           .build();
   *   ApiFuture<Message> future = chatServiceClient.updateMessageCallable().futureCall(request);
   *   // Do something.
   *   Message response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<UpdateMessageRequest, Message> updateMessageCallable() {
    return stub.updateMessageCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Deletes a message. For an example, see [Delete a
   * message](https://developers.google.com/workspace/chat/delete-messages).
   *
   * <p>Supports the following types of
   * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
   *
   * <p>- [App
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
   * with the authorization scope: - `https://www.googleapis.com/auth/chat.bot`
   *
   * <p>- [User
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with one of the following authorization scopes: -
   * `https://www.googleapis.com/auth/chat.messages` - `https://www.googleapis.com/auth/chat.import`
   * (import mode spaces only)
   *
   * <p>When using app authentication, requests can only delete messages created by the calling Chat
   * app.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   MessageName name = MessageName.of("[SPACE]", "[MESSAGE]");
   *   chatServiceClient.deleteMessage(name);
   * }
   * }</pre>
   *
   * @param name Required. Resource name of the message.
   *     <p>Format: `spaces/{space}/messages/{message}`
   *     <p>If you've set a custom ID for your message, you can use the value from the
   *     `clientAssignedMessageId` field for `{message}`. For details, see [Name a message]
   *     (https://developers.google.com/workspace/chat/create-messages#name_a_created_message).
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final void deleteMessage(@Nullable MessageName name) {
    DeleteMessageRequest request =
        DeleteMessageRequest.newBuilder().setName(name == null ? null : name.toString()).build();
    deleteMessage(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Deletes a message. For an example, see [Delete a
   * message](https://developers.google.com/workspace/chat/delete-messages).
   *
   * <p>Supports the following types of
   * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
   *
   * <p>- [App
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
   * with the authorization scope: - `https://www.googleapis.com/auth/chat.bot`
   *
   * <p>- [User
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with one of the following authorization scopes: -
   * `https://www.googleapis.com/auth/chat.messages` - `https://www.googleapis.com/auth/chat.import`
   * (import mode spaces only)
   *
   * <p>When using app authentication, requests can only delete messages created by the calling Chat
   * app.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   String name = MessageName.of("[SPACE]", "[MESSAGE]").toString();
   *   chatServiceClient.deleteMessage(name);
   * }
   * }</pre>
   *
   * @param name Required. Resource name of the message.
   *     <p>Format: `spaces/{space}/messages/{message}`
   *     <p>If you've set a custom ID for your message, you can use the value from the
   *     `clientAssignedMessageId` field for `{message}`. For details, see [Name a message]
   *     (https://developers.google.com/workspace/chat/create-messages#name_a_created_message).
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final void deleteMessage(String name) {
    DeleteMessageRequest request = DeleteMessageRequest.newBuilder().setName(name).build();
    deleteMessage(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Deletes a message. For an example, see [Delete a
   * message](https://developers.google.com/workspace/chat/delete-messages).
   *
   * <p>Supports the following types of
   * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
   *
   * <p>- [App
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
   * with the authorization scope: - `https://www.googleapis.com/auth/chat.bot`
   *
   * <p>- [User
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with one of the following authorization scopes: -
   * `https://www.googleapis.com/auth/chat.messages` - `https://www.googleapis.com/auth/chat.import`
   * (import mode spaces only)
   *
   * <p>When using app authentication, requests can only delete messages created by the calling Chat
   * app.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   DeleteMessageRequest request =
   *       DeleteMessageRequest.newBuilder()
   *           .setName(MessageName.of("[SPACE]", "[MESSAGE]").toString())
   *           .setForce(true)
   *           .build();
   *   chatServiceClient.deleteMessage(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final void deleteMessage(DeleteMessageRequest request) {
    deleteMessageCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code deleteMessage(...)} on this
   * client and configure <a href="https://docs.cloud.google.com/java/docs/client-retries">retries
   * or timeouts</a> through {@link ChatServiceSettings}.
   *
   * <p>Deletes a message. For an example, see [Delete a
   * message](https://developers.google.com/workspace/chat/delete-messages).
   *
   * <p>Supports the following types of
   * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
   *
   * <p>- [App
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
   * with the authorization scope: - `https://www.googleapis.com/auth/chat.bot`
   *
   * <p>- [User
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with one of the following authorization scopes: -
   * `https://www.googleapis.com/auth/chat.messages` - `https://www.googleapis.com/auth/chat.import`
   * (import mode spaces only)
   *
   * <p>When using app authentication, requests can only delete messages created by the calling Chat
   * app.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   DeleteMessageRequest request =
   *       DeleteMessageRequest.newBuilder()
   *           .setName(MessageName.of("[SPACE]", "[MESSAGE]").toString())
   *           .setForce(true)
   *           .build();
   *   ApiFuture<Empty> future = chatServiceClient.deleteMessageCallable().futureCall(request);
   *   // Do something.
   *   future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<DeleteMessageRequest, Empty> deleteMessageCallable() {
    return stub.deleteMessageCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Searches for messages in Google Chat that the calling user has access to. Returns a list of
   * messages matching the search criteria.
   *
   * <p>To search across all spaces the user has access to, set `parent` to `spaces/-`. Using any
   * other value for `parent` results in an `INVALID_ARGUMENT` error. The returned messages have
   * their `name` field populated with the full resource name, which includes the specific `space`
   * in which the message resides.
   *
   * <p>This API doesn't return all message types. The types of messages listed below aren't
   * included in the response. Use [ListMessages][google.chat.v1.ChatService.ListMessages] to list
   * all messages.
   *
   * <p>- Private Messages that are visible to the authenticated user. - Messages posted by Chat
   * apps in spaces or group chats. - Messages in a Chat app DM. - Messages from blocked users. -
   * Messages in spaces that the caller has muted.
   *
   * <p>Requires [user
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with one of the following [authorization
   * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
   *
   * <p>- `https://www.googleapis.com/auth/chat.messages.readonly` -
   * `https://www.googleapis.com/auth/chat.messages`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   SpaceName parent = SpaceName.of("[SPACE]");
   *   String filter = "filter-1274492040";
   *   for (SearchMessageResult element :
   *       chatServiceClient.searchMessages(parent, filter).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. The resource name of the space to search within.
   *     <p>To search across all spaces the user has access to, set this field to `spaces/-`. Using
   *     any other value for `parent` results in an `INVALID_ARGUMENT` error.
   *     <p>To limit the search to one or more spaces, use `space.name` or `space.display_name` in
   *     the `filter`.
   * @param filter Required. A search query.
   *     <p>The query can specify one or more search keywords, which are used to filter the results,
   *     <p>You can also filter the results using the following message fields:
   *     <p>- `create_time`: Accepts a timestamp in
   *     [RFC-3339](https://www.rfc-editor.org/rfc/rfc3339) format and the supported comparison
   *     operators are: `&lt;` and `&gt;=`. - `sender.name`: The resource name of the sender
   *     (`users/{user}`). Only supports `=`. You can use the e-mail as an alias for `{user}`. For
   *     example, `users/example{@literal @}gmail.com`, where `example{@literal @}gmail.com` is the
   *     e-mail of the Google Chat user. - `space.name`: The resource name of the space where the
   *     message is posted. (`spaces/{space}`). Only supports `=`. If this filter is not set, the
   *     search is performed across all direct messages and spaces the user has access to as a space
   *     member. - `space.display_name`: Supports the operator `:` (has) and filters spaces based on
   *     a partial match of their display name. Results are limited to the top five space matches.
   *     For example, `space.display_name:Project` searches for messages in the top five spaces that
   *     contain the word "Project" in their display names. - `space.space_type`: The type of the
   *     space. Only supports `=`. For example, `space.space_type="DIRECT_MESSAGE"` returns only
   *     messages from direct messages. The possible values are `DIRECT_MESSAGE`, `GROUP_CHAT`, and
   *     `SPACE`. - `attachment`: Supports the operator `:&#42;` (has any) to check for the presence
   *     of attachments. If `attachment:&#42;` is specified, only messages that have at least one
   *     attachment are returned. - `annotations.user_mentions.user.name`: The resource name of the
   *     mentioned user (`users/{user}`). Only supports `:` (has). For example:
   *     `annotations.user_mentions.user.name:"users/1234567890"` returns only messages that contain
   *     a mention to the specified user. Alternatively, the alias `me` can be used to filter for
   *     messages that mention the caller user, for example:
   *     `annotations.user_mentions.user.name:users/me`. You can also use the e-mail as an alias for
   *     `{user}`, for example, `users/example{@literal @}gmail.com`.
   *     <p>For advanced filtering, the following functions are also available:
   *     <p>- `has_link()`: Returns only messages that have at least one hyperlink in the message
   *     text. - `is_unread()`: Filters out messages that have been read by the calling user.
   *     <p>Using the `space.display_name` or the `space.space_type` filters requires that the
   *     calling credentials include one of the following [authorization
   *     scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
   *     <p>- `https://www.googleapis.com/auth/chat.spaces.readonly` -
   *     `https://www.googleapis.com/auth/chat.spaces`
   *     <p>Using the `is_unread()` filter requires that the calling credentials include one of the
   *     following [authorization
   *     scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
   *     <p>- `https://www.googleapis.com/auth/chat.users.readstate.readonly` -
   *     `https://www.googleapis.com/auth/chat.users.readstate`
   *     <p>Across different fields, only `AND` operators are supported. A valid example is
   *     `sender.name = "users/1234567890" AND is_unread()`. The word `AND` is optional and is
   *     implied if omitted. For example, `sender.name = "users/1234567890" is_unread()` is valid
   *     and is equivalent to the previous example. An invalid example is `sender.name =
   *     "users/1234567890" OR is_unread()` because `OR` is not supported between different fields.
   *     <p>Among the same field:
   *     <p>- `create_time` supports only `AND`, and can only be used to represent an interval, such
   *     as `create_time &gt;= "2022-01-01T00:00:00+00:00" AND create_time &lt;
   *     "2023-01-01T00:00:00+00:00"`. - `sender.name` supports only the `OR` operator, for example:
   *     `sender.name = "users/1234567890" OR sender.name = "users/0987654321"`. - `space.name`
   *     supports only the `OR` operator, for example: `space.name = "spaces/ABCDEFGH" OR space.name
   *     = "spaces/QWERTYUI"`. - `space.display_name` supports the operators `AND` and `OR`, but not
   *     a mix of both. For example: `space.display_name:Project AND space.display_name:Tasks`
   *     returns messages that are in spaces with display names containing both `Project` and
   *     `Tasks`, whereas `space.display_name:Project OR space.display_name:Tasks` returns messages
   *     that are in spaces with display names containing either `Project` or `Tasks` or both. -
   *     `space.space_type` supports only the `OR` operator, for example: `space.space_type =
   *     "DIRECT_MESSAGE" OR space.space_type = "GROUP_CHAT"`. -
   *     `annotations.user_mentions.user.name` supports the operators `AND` and `OR`, but not a mix
   *     of both. For example: `annotations.user_mentions.user.name:"users/1234567890" AND
   *     annotations.user_mentions.user.name:"users/0987654321"` returns only messages that mentions
   *     both users, whereas `annotations.user_mentions.user.name:"users/1234567890" OR
   *     annotations.user_mentions.user.name:"users/0987654321"` returns messages that mention
   *     either user or both.
   *     <p>Parentheses are required to disambiguate operator precedence when combining `AND` and
   *     `OR` operators in the same query. For example: `(sender.name="users/me" OR
   *     sender.name="users/123456") AND is_unread()`. Otherwise, parentheses are optional.
   *     <p>The following example queries are valid:
   *     <p>``` "Pending reports" AND create_time &gt;= "2023-01-01T00:00:00Z"
   *     <p>sender.name = "users/example{@literal @}gmail.com"
   *     <p>annotations.user_mentions.user.name:"users/0987654321"
   *     <p>attachment:&#42; AND space.name = "spaces/ABCDEFGH"
   *     <p>tasks AND is_unread() AND sender.name = "users/1234567890"
   *     <p>"things to do" "urgent"
   *     <p>(sender.name = "users/1234567890") AND (create_time &lt; "2023-05-01T00:00:00Z")
   *     <p>tasks AND space.name = "spaces/ABCDEFGH" AND has_link()
   *     <p>"project one" is_unread()
   *     <p>space.display_name:Project tasks ```
   *     <p>The maximum query length is 1,000 characters.
   *     <p>Invalid queries are rejected by the server with an `INVALID_ARGUMENT` error.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SearchMessagesPagedResponse searchMessages(
      @Nullable SpaceName parent, String filter) {
    SearchMessagesRequest request =
        SearchMessagesRequest.newBuilder()
            .setParent(parent == null ? null : parent.toString())
            .setFilter(filter)
            .build();
    return searchMessages(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Searches for messages in Google Chat that the calling user has access to. Returns a list of
   * messages matching the search criteria.
   *
   * <p>To search across all spaces the user has access to, set `parent` to `spaces/-`. Using any
   * other value for `parent` results in an `INVALID_ARGUMENT` error. The returned messages have
   * their `name` field populated with the full resource name, which includes the specific `space`
   * in which the message resides.
   *
   * <p>This API doesn't return all message types. The types of messages listed below aren't
   * included in the response. Use [ListMessages][google.chat.v1.ChatService.ListMessages] to list
   * all messages.
   *
   * <p>- Private Messages that are visible to the authenticated user. - Messages posted by Chat
   * apps in spaces or group chats. - Messages in a Chat app DM. - Messages from blocked users. -
   * Messages in spaces that the caller has muted.
   *
   * <p>Requires [user
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with one of the following [authorization
   * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
   *
   * <p>- `https://www.googleapis.com/auth/chat.messages.readonly` -
   * `https://www.googleapis.com/auth/chat.messages`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   String parent = SpaceName.of("[SPACE]").toString();
   *   String filter = "filter-1274492040";
   *   for (SearchMessageResult element :
   *       chatServiceClient.searchMessages(parent, filter).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. The resource name of the space to search within.
   *     <p>To search across all spaces the user has access to, set this field to `spaces/-`. Using
   *     any other value for `parent` results in an `INVALID_ARGUMENT` error.
   *     <p>To limit the search to one or more spaces, use `space.name` or `space.display_name` in
   *     the `filter`.
   * @param filter Required. A search query.
   *     <p>The query can specify one or more search keywords, which are used to filter the results,
   *     <p>You can also filter the results using the following message fields:
   *     <p>- `create_time`: Accepts a timestamp in
   *     [RFC-3339](https://www.rfc-editor.org/rfc/rfc3339) format and the supported comparison
   *     operators are: `&lt;` and `&gt;=`. - `sender.name`: The resource name of the sender
   *     (`users/{user}`). Only supports `=`. You can use the e-mail as an alias for `{user}`. For
   *     example, `users/example{@literal @}gmail.com`, where `example{@literal @}gmail.com` is the
   *     e-mail of the Google Chat user. - `space.name`: The resource name of the space where the
   *     message is posted. (`spaces/{space}`). Only supports `=`. If this filter is not set, the
   *     search is performed across all direct messages and spaces the user has access to as a space
   *     member. - `space.display_name`: Supports the operator `:` (has) and filters spaces based on
   *     a partial match of their display name. Results are limited to the top five space matches.
   *     For example, `space.display_name:Project` searches for messages in the top five spaces that
   *     contain the word "Project" in their display names. - `space.space_type`: The type of the
   *     space. Only supports `=`. For example, `space.space_type="DIRECT_MESSAGE"` returns only
   *     messages from direct messages. The possible values are `DIRECT_MESSAGE`, `GROUP_CHAT`, and
   *     `SPACE`. - `attachment`: Supports the operator `:&#42;` (has any) to check for the presence
   *     of attachments. If `attachment:&#42;` is specified, only messages that have at least one
   *     attachment are returned. - `annotations.user_mentions.user.name`: The resource name of the
   *     mentioned user (`users/{user}`). Only supports `:` (has). For example:
   *     `annotations.user_mentions.user.name:"users/1234567890"` returns only messages that contain
   *     a mention to the specified user. Alternatively, the alias `me` can be used to filter for
   *     messages that mention the caller user, for example:
   *     `annotations.user_mentions.user.name:users/me`. You can also use the e-mail as an alias for
   *     `{user}`, for example, `users/example{@literal @}gmail.com`.
   *     <p>For advanced filtering, the following functions are also available:
   *     <p>- `has_link()`: Returns only messages that have at least one hyperlink in the message
   *     text. - `is_unread()`: Filters out messages that have been read by the calling user.
   *     <p>Using the `space.display_name` or the `space.space_type` filters requires that the
   *     calling credentials include one of the following [authorization
   *     scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
   *     <p>- `https://www.googleapis.com/auth/chat.spaces.readonly` -
   *     `https://www.googleapis.com/auth/chat.spaces`
   *     <p>Using the `is_unread()` filter requires that the calling credentials include one of the
   *     following [authorization
   *     scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
   *     <p>- `https://www.googleapis.com/auth/chat.users.readstate.readonly` -
   *     `https://www.googleapis.com/auth/chat.users.readstate`
   *     <p>Across different fields, only `AND` operators are supported. A valid example is
   *     `sender.name = "users/1234567890" AND is_unread()`. The word `AND` is optional and is
   *     implied if omitted. For example, `sender.name = "users/1234567890" is_unread()` is valid
   *     and is equivalent to the previous example. An invalid example is `sender.name =
   *     "users/1234567890" OR is_unread()` because `OR` is not supported between different fields.
   *     <p>Among the same field:
   *     <p>- `create_time` supports only `AND`, and can only be used to represent an interval, such
   *     as `create_time &gt;= "2022-01-01T00:00:00+00:00" AND create_time &lt;
   *     "2023-01-01T00:00:00+00:00"`. - `sender.name` supports only the `OR` operator, for example:
   *     `sender.name = "users/1234567890" OR sender.name = "users/0987654321"`. - `space.name`
   *     supports only the `OR` operator, for example: `space.name = "spaces/ABCDEFGH" OR space.name
   *     = "spaces/QWERTYUI"`. - `space.display_name` supports the operators `AND` and `OR`, but not
   *     a mix of both. For example: `space.display_name:Project AND space.display_name:Tasks`
   *     returns messages that are in spaces with display names containing both `Project` and
   *     `Tasks`, whereas `space.display_name:Project OR space.display_name:Tasks` returns messages
   *     that are in spaces with display names containing either `Project` or `Tasks` or both. -
   *     `space.space_type` supports only the `OR` operator, for example: `space.space_type =
   *     "DIRECT_MESSAGE" OR space.space_type = "GROUP_CHAT"`. -
   *     `annotations.user_mentions.user.name` supports the operators `AND` and `OR`, but not a mix
   *     of both. For example: `annotations.user_mentions.user.name:"users/1234567890" AND
   *     annotations.user_mentions.user.name:"users/0987654321"` returns only messages that mentions
   *     both users, whereas `annotations.user_mentions.user.name:"users/1234567890" OR
   *     annotations.user_mentions.user.name:"users/0987654321"` returns messages that mention
   *     either user or both.
   *     <p>Parentheses are required to disambiguate operator precedence when combining `AND` and
   *     `OR` operators in the same query. For example: `(sender.name="users/me" OR
   *     sender.name="users/123456") AND is_unread()`. Otherwise, parentheses are optional.
   *     <p>The following example queries are valid:
   *     <p>``` "Pending reports" AND create_time &gt;= "2023-01-01T00:00:00Z"
   *     <p>sender.name = "users/example{@literal @}gmail.com"
   *     <p>annotations.user_mentions.user.name:"users/0987654321"
   *     <p>attachment:&#42; AND space.name = "spaces/ABCDEFGH"
   *     <p>tasks AND is_unread() AND sender.name = "users/1234567890"
   *     <p>"things to do" "urgent"
   *     <p>(sender.name = "users/1234567890") AND (create_time &lt; "2023-05-01T00:00:00Z")
   *     <p>tasks AND space.name = "spaces/ABCDEFGH" AND has_link()
   *     <p>"project one" is_unread()
   *     <p>space.display_name:Project tasks ```
   *     <p>The maximum query length is 1,000 characters.
   *     <p>Invalid queries are rejected by the server with an `INVALID_ARGUMENT` error.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SearchMessagesPagedResponse searchMessages(String parent, String filter) {
    SearchMessagesRequest request =
        SearchMessagesRequest.newBuilder().setParent(parent).setFilter(filter).build();
    return searchMessages(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Searches for messages in Google Chat that the calling user has access to. Returns a list of
   * messages matching the search criteria.
   *
   * <p>To search across all spaces the user has access to, set `parent` to `spaces/-`. Using any
   * other value for `parent` results in an `INVALID_ARGUMENT` error. The returned messages have
   * their `name` field populated with the full resource name, which includes the specific `space`
   * in which the message resides.
   *
   * <p>This API doesn't return all message types. The types of messages listed below aren't
   * included in the response. Use [ListMessages][google.chat.v1.ChatService.ListMessages] to list
   * all messages.
   *
   * <p>- Private Messages that are visible to the authenticated user. - Messages posted by Chat
   * apps in spaces or group chats. - Messages in a Chat app DM. - Messages from blocked users. -
   * Messages in spaces that the caller has muted.
   *
   * <p>Requires [user
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with one of the following [authorization
   * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
   *
   * <p>- `https://www.googleapis.com/auth/chat.messages.readonly` -
   * `https://www.googleapis.com/auth/chat.messages`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   SearchMessagesRequest request =
   *       SearchMessagesRequest.newBuilder()
   *           .setParent(SpaceName.of("[SPACE]").toString())
   *           .setFilter("filter-1274492040")
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setOrderBy("orderBy-1207110587")
   *           .setMarkupSyntax(MarkupSyntax.forNumber(0))
   *           .build();
   *   for (SearchMessageResult element : chatServiceClient.searchMessages(request).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SearchMessagesPagedResponse searchMessages(SearchMessagesRequest request) {
    return searchMessagesPagedCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Searches for messages in Google Chat that the calling user has access to. Returns a list of
   * messages matching the search criteria.
   *
   * <p>To search across all spaces the user has access to, set `parent` to `spaces/-`. Using any
   * other value for `parent` results in an `INVALID_ARGUMENT` error. The returned messages have
   * their `name` field populated with the full resource name, which includes the specific `space`
   * in which the message resides.
   *
   * <p>This API doesn't return all message types. The types of messages listed below aren't
   * included in the response. Use [ListMessages][google.chat.v1.ChatService.ListMessages] to list
   * all messages.
   *
   * <p>- Private Messages that are visible to the authenticated user. - Messages posted by Chat
   * apps in spaces or group chats. - Messages in a Chat app DM. - Messages from blocked users. -
   * Messages in spaces that the caller has muted.
   *
   * <p>Requires [user
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with one of the following [authorization
   * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
   *
   * <p>- `https://www.googleapis.com/auth/chat.messages.readonly` -
   * `https://www.googleapis.com/auth/chat.messages`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   SearchMessagesRequest request =
   *       SearchMessagesRequest.newBuilder()
   *           .setParent(SpaceName.of("[SPACE]").toString())
   *           .setFilter("filter-1274492040")
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setOrderBy("orderBy-1207110587")
   *           .setMarkupSyntax(MarkupSyntax.forNumber(0))
   *           .build();
   *   ApiFuture<SearchMessageResult> future =
   *       chatServiceClient.searchMessagesPagedCallable().futureCall(request);
   *   // Do something.
   *   for (SearchMessageResult element : future.get().iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   */
  public final UnaryCallable<SearchMessagesRequest, SearchMessagesPagedResponse>
      searchMessagesPagedCallable() {
    return stub.searchMessagesPagedCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that fetches a single unpaged response without automatic pagination. For most use cases, prefer
   * {@code searchMessages(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link ChatServiceSettings}.
   *
   * <p>Searches for messages in Google Chat that the calling user has access to. Returns a list of
   * messages matching the search criteria.
   *
   * <p>To search across all spaces the user has access to, set `parent` to `spaces/-`. Using any
   * other value for `parent` results in an `INVALID_ARGUMENT` error. The returned messages have
   * their `name` field populated with the full resource name, which includes the specific `space`
   * in which the message resides.
   *
   * <p>This API doesn't return all message types. The types of messages listed below aren't
   * included in the response. Use [ListMessages][google.chat.v1.ChatService.ListMessages] to list
   * all messages.
   *
   * <p>- Private Messages that are visible to the authenticated user. - Messages posted by Chat
   * apps in spaces or group chats. - Messages in a Chat app DM. - Messages from blocked users. -
   * Messages in spaces that the caller has muted.
   *
   * <p>Requires [user
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with one of the following [authorization
   * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
   *
   * <p>- `https://www.googleapis.com/auth/chat.messages.readonly` -
   * `https://www.googleapis.com/auth/chat.messages`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   SearchMessagesRequest request =
   *       SearchMessagesRequest.newBuilder()
   *           .setParent(SpaceName.of("[SPACE]").toString())
   *           .setFilter("filter-1274492040")
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setOrderBy("orderBy-1207110587")
   *           .setMarkupSyntax(MarkupSyntax.forNumber(0))
   *           .build();
   *   while (true) {
   *     SearchMessagesResponse response = chatServiceClient.searchMessagesCallable().call(request);
   *     for (SearchMessageResult element : response.getResultsList()) {
   *       // doThingsWith(element);
   *     }
   *     String nextPageToken = response.getNextPageToken();
   *     if (!Strings.isNullOrEmpty(nextPageToken)) {
   *       request = request.toBuilder().setPageToken(nextPageToken).build();
   *     } else {
   *       break;
   *     }
   *   }
   * }
   * }</pre>
   */
  public final UnaryCallable<SearchMessagesRequest, SearchMessagesResponse>
      searchMessagesCallable() {
    return stub.searchMessagesCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Initiates a new stream message in a Google Chat space.
   *
   * <p>Requires [app
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
   * with the authorization scope:
   *
   * <p>- `https://www.googleapis.com/auth/chat.bot`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   SpaceName parent = SpaceName.of("[SPACE]");
   *   StreamMessage streamMessage = StreamMessage.newBuilder().build();
   *   StreamMessage response = chatServiceClient.createStreamMessage(parent, streamMessage);
   * }
   * }</pre>
   *
   * @param parent Required. The resource name of the space where the stream message will be
   *     created. Format: `spaces/{space}`
   * @param streamMessage Required. The stream message to create.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final StreamMessage createStreamMessage(
      @Nullable SpaceName parent, StreamMessage streamMessage) {
    CreateStreamMessageRequest request =
        CreateStreamMessageRequest.newBuilder()
            .setParent(parent == null ? null : parent.toString())
            .setStreamMessage(streamMessage)
            .build();
    return createStreamMessage(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Initiates a new stream message in a Google Chat space.
   *
   * <p>Requires [app
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
   * with the authorization scope:
   *
   * <p>- `https://www.googleapis.com/auth/chat.bot`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   String parent = SpaceName.of("[SPACE]").toString();
   *   StreamMessage streamMessage = StreamMessage.newBuilder().build();
   *   StreamMessage response = chatServiceClient.createStreamMessage(parent, streamMessage);
   * }
   * }</pre>
   *
   * @param parent Required. The resource name of the space where the stream message will be
   *     created. Format: `spaces/{space}`
   * @param streamMessage Required. The stream message to create.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final StreamMessage createStreamMessage(String parent, StreamMessage streamMessage) {
    CreateStreamMessageRequest request =
        CreateStreamMessageRequest.newBuilder()
            .setParent(parent)
            .setStreamMessage(streamMessage)
            .build();
    return createStreamMessage(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Initiates a new stream message in a Google Chat space.
   *
   * <p>Requires [app
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
   * with the authorization scope:
   *
   * <p>- `https://www.googleapis.com/auth/chat.bot`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   CreateStreamMessageRequest request =
   *       CreateStreamMessageRequest.newBuilder()
   *           .setParent(SpaceName.of("[SPACE]").toString())
   *           .setStreamMessage(StreamMessage.newBuilder().build())
   *           .build();
   *   StreamMessage response = chatServiceClient.createStreamMessage(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final StreamMessage createStreamMessage(CreateStreamMessageRequest request) {
    return createStreamMessageCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code createStreamMessage(...)} on
   * this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link ChatServiceSettings}.
   *
   * <p>Initiates a new stream message in a Google Chat space.
   *
   * <p>Requires [app
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
   * with the authorization scope:
   *
   * <p>- `https://www.googleapis.com/auth/chat.bot`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   CreateStreamMessageRequest request =
   *       CreateStreamMessageRequest.newBuilder()
   *           .setParent(SpaceName.of("[SPACE]").toString())
   *           .setStreamMessage(StreamMessage.newBuilder().build())
   *           .build();
   *   ApiFuture<StreamMessage> future =
   *       chatServiceClient.createStreamMessageCallable().futureCall(request);
   *   // Do something.
   *   StreamMessage response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<CreateStreamMessageRequest, StreamMessage>
      createStreamMessageCallable() {
    return stub.createStreamMessageCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Appends content chunks to an existing stream message in a Google Chat space.
   *
   * <p>Requires [app
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
   * with the authorization scope:
   *
   * <p>- `https://www.googleapis.com/auth/chat.bot`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   AppendStreamMessageContentRequest request =
   *       AppendStreamMessageContentRequest.newBuilder()
   *           .setName(StreamMessageName.of("[SPACE]", "[STREAM_MESSAGE]").toString())
   *           .setChunkToken("chunkToken-1535827060")
   *           .setProgressText("progressText717593850")
   *           .addAllStreamContentChunks(new ArrayList<StreamContentChunk>())
   *           .build();
   *   StreamMessage response = chatServiceClient.appendStreamMessageContent(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final StreamMessage appendStreamMessageContent(AppendStreamMessageContentRequest request) {
    return appendStreamMessageContentCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code
   * appendStreamMessageContent(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link ChatServiceSettings}.
   *
   * <p>Appends content chunks to an existing stream message in a Google Chat space.
   *
   * <p>Requires [app
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
   * with the authorization scope:
   *
   * <p>- `https://www.googleapis.com/auth/chat.bot`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   AppendStreamMessageContentRequest request =
   *       AppendStreamMessageContentRequest.newBuilder()
   *           .setName(StreamMessageName.of("[SPACE]", "[STREAM_MESSAGE]").toString())
   *           .setChunkToken("chunkToken-1535827060")
   *           .setProgressText("progressText717593850")
   *           .addAllStreamContentChunks(new ArrayList<StreamContentChunk>())
   *           .build();
   *   ApiFuture<StreamMessage> future =
   *       chatServiceClient.appendStreamMessageContentCallable().futureCall(request);
   *   // Do something.
   *   StreamMessage response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<AppendStreamMessageContentRequest, StreamMessage>
      appendStreamMessageContentCallable() {
    return stub.appendStreamMessageContentCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Updates fields in an active stream message in a Google Chat space.
   *
   * <p>Requires [app
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
   * with the authorization scope:
   *
   * <p>- `https://www.googleapis.com/auth/chat.bot`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   StreamMessage streamMessage = StreamMessage.newBuilder().build();
   *   FieldMask updateMask = FieldMask.newBuilder().build();
   *   StreamMessage response = chatServiceClient.updateStreamMessage(streamMessage, updateMask);
   * }
   * }</pre>
   *
   * @param streamMessage Required. The stream message with fields to update, including the latest
   *     `next_chunk_token`.
   * @param updateMask Required. The field paths to update. Separate multiple values with commas.
   *     <p>Currently supported field paths:
   *     <p>- `progress_text`
   *     <p>- `stream_content_chunks`
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final StreamMessage updateStreamMessage(
      StreamMessage streamMessage, FieldMask updateMask) {
    UpdateStreamMessageRequest request =
        UpdateStreamMessageRequest.newBuilder()
            .setStreamMessage(streamMessage)
            .setUpdateMask(updateMask)
            .build();
    return updateStreamMessage(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Updates fields in an active stream message in a Google Chat space.
   *
   * <p>Requires [app
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
   * with the authorization scope:
   *
   * <p>- `https://www.googleapis.com/auth/chat.bot`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   UpdateStreamMessageRequest request =
   *       UpdateStreamMessageRequest.newBuilder()
   *           .setStreamMessage(StreamMessage.newBuilder().build())
   *           .setUpdateMask(FieldMask.newBuilder().build())
   *           .build();
   *   StreamMessage response = chatServiceClient.updateStreamMessage(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final StreamMessage updateStreamMessage(UpdateStreamMessageRequest request) {
    return updateStreamMessageCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code updateStreamMessage(...)} on
   * this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link ChatServiceSettings}.
   *
   * <p>Updates fields in an active stream message in a Google Chat space.
   *
   * <p>Requires [app
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
   * with the authorization scope:
   *
   * <p>- `https://www.googleapis.com/auth/chat.bot`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   UpdateStreamMessageRequest request =
   *       UpdateStreamMessageRequest.newBuilder()
   *           .setStreamMessage(StreamMessage.newBuilder().build())
   *           .setUpdateMask(FieldMask.newBuilder().build())
   *           .build();
   *   ApiFuture<StreamMessage> future =
   *       chatServiceClient.updateStreamMessageCallable().futureCall(request);
   *   // Do something.
   *   StreamMessage response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<UpdateStreamMessageRequest, StreamMessage>
      updateStreamMessageCallable() {
    return stub.updateStreamMessageCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Commits an active stream message into a finalized message in a Google Chat space.
   *
   * <p>Requires [app
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
   * with the authorization scope:
   *
   * <p>- `https://www.googleapis.com/auth/chat.bot`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   CommitStreamMessageRequest request =
   *       CommitStreamMessageRequest.newBuilder()
   *           .setName(StreamMessageName.of("[SPACE]", "[STREAM_MESSAGE]").toString())
   *           .setChunkToken("chunkToken-1535827060")
   *           .addAllStreamContentChunks(new ArrayList<StreamContentChunk>())
   *           .build();
   *   CommitStreamMessageResponse response = chatServiceClient.commitStreamMessage(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final CommitStreamMessageResponse commitStreamMessage(CommitStreamMessageRequest request) {
    return commitStreamMessageCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code commitStreamMessage(...)} on
   * this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link ChatServiceSettings}.
   *
   * <p>Commits an active stream message into a finalized message in a Google Chat space.
   *
   * <p>Requires [app
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
   * with the authorization scope:
   *
   * <p>- `https://www.googleapis.com/auth/chat.bot`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   CommitStreamMessageRequest request =
   *       CommitStreamMessageRequest.newBuilder()
   *           .setName(StreamMessageName.of("[SPACE]", "[STREAM_MESSAGE]").toString())
   *           .setChunkToken("chunkToken-1535827060")
   *           .addAllStreamContentChunks(new ArrayList<StreamContentChunk>())
   *           .build();
   *   ApiFuture<CommitStreamMessageResponse> future =
   *       chatServiceClient.commitStreamMessageCallable().futureCall(request);
   *   // Do something.
   *   CommitStreamMessageResponse response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<CommitStreamMessageRequest, CommitStreamMessageResponse>
      commitStreamMessageCallable() {
    return stub.commitStreamMessageCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Deletes an active stream message in a Google Chat space.
   *
   * <p>Requires [app
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
   * with the authorization scope:
   *
   * <p>- `https://www.googleapis.com/auth/chat.bot`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   StreamMessageName name = StreamMessageName.of("[SPACE]", "[STREAM_MESSAGE]");
   *   chatServiceClient.deleteStreamMessage(name);
   * }
   * }</pre>
   *
   * @param name Required. The resource name of the stream message to delete. Format:
   *     `spaces/{space}/streamMessages/{stream_message}`
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final void deleteStreamMessage(@Nullable StreamMessageName name) {
    DeleteStreamMessageRequest request =
        DeleteStreamMessageRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .build();
    deleteStreamMessage(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Deletes an active stream message in a Google Chat space.
   *
   * <p>Requires [app
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
   * with the authorization scope:
   *
   * <p>- `https://www.googleapis.com/auth/chat.bot`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   String name = StreamMessageName.of("[SPACE]", "[STREAM_MESSAGE]").toString();
   *   chatServiceClient.deleteStreamMessage(name);
   * }
   * }</pre>
   *
   * @param name Required. The resource name of the stream message to delete. Format:
   *     `spaces/{space}/streamMessages/{stream_message}`
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final void deleteStreamMessage(String name) {
    DeleteStreamMessageRequest request =
        DeleteStreamMessageRequest.newBuilder().setName(name).build();
    deleteStreamMessage(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Deletes an active stream message in a Google Chat space.
   *
   * <p>Requires [app
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
   * with the authorization scope:
   *
   * <p>- `https://www.googleapis.com/auth/chat.bot`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   DeleteStreamMessageRequest request =
   *       DeleteStreamMessageRequest.newBuilder()
   *           .setName(StreamMessageName.of("[SPACE]", "[STREAM_MESSAGE]").toString())
   *           .build();
   *   chatServiceClient.deleteStreamMessage(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final void deleteStreamMessage(DeleteStreamMessageRequest request) {
    deleteStreamMessageCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code deleteStreamMessage(...)} on
   * this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link ChatServiceSettings}.
   *
   * <p>Deletes an active stream message in a Google Chat space.
   *
   * <p>Requires [app
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
   * with the authorization scope:
   *
   * <p>- `https://www.googleapis.com/auth/chat.bot`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   DeleteStreamMessageRequest request =
   *       DeleteStreamMessageRequest.newBuilder()
   *           .setName(StreamMessageName.of("[SPACE]", "[STREAM_MESSAGE]").toString())
   *           .build();
   *   ApiFuture<Empty> future = chatServiceClient.deleteStreamMessageCallable().futureCall(request);
   *   // Do something.
   *   future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<DeleteStreamMessageRequest, Empty> deleteStreamMessageCallable() {
    return stub.deleteStreamMessageCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Gets the metadata of a message attachment. The attachment data is fetched using the [media
   * API](https://developers.google.com/workspace/chat/api/reference/rest/v1/media/download). For an
   * example, see [Get metadata about a message
   * attachment](https://developers.google.com/workspace/chat/get-media-attachments).
   *
   * <p>Requires [app
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
   * with the [authorization
   * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
   *
   * <p>- `https://www.googleapis.com/auth/chat.bot`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   AttachmentName name = AttachmentName.of("[SPACE]", "[MESSAGE]", "[ATTACHMENT]");
   *   Attachment response = chatServiceClient.getAttachment(name);
   * }
   * }</pre>
   *
   * @param name Required. Resource name of the attachment, in the form
   *     `spaces/{space}/messages/{message}/attachments/{attachment}`.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final Attachment getAttachment(@Nullable AttachmentName name) {
    GetAttachmentRequest request =
        GetAttachmentRequest.newBuilder().setName(name == null ? null : name.toString()).build();
    return getAttachment(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Gets the metadata of a message attachment. The attachment data is fetched using the [media
   * API](https://developers.google.com/workspace/chat/api/reference/rest/v1/media/download). For an
   * example, see [Get metadata about a message
   * attachment](https://developers.google.com/workspace/chat/get-media-attachments).
   *
   * <p>Requires [app
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
   * with the [authorization
   * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
   *
   * <p>- `https://www.googleapis.com/auth/chat.bot`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   String name = AttachmentName.of("[SPACE]", "[MESSAGE]", "[ATTACHMENT]").toString();
   *   Attachment response = chatServiceClient.getAttachment(name);
   * }
   * }</pre>
   *
   * @param name Required. Resource name of the attachment, in the form
   *     `spaces/{space}/messages/{message}/attachments/{attachment}`.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final Attachment getAttachment(String name) {
    GetAttachmentRequest request = GetAttachmentRequest.newBuilder().setName(name).build();
    return getAttachment(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Gets the metadata of a message attachment. The attachment data is fetched using the [media
   * API](https://developers.google.com/workspace/chat/api/reference/rest/v1/media/download). For an
   * example, see [Get metadata about a message
   * attachment](https://developers.google.com/workspace/chat/get-media-attachments).
   *
   * <p>Requires [app
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
   * with the [authorization
   * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
   *
   * <p>- `https://www.googleapis.com/auth/chat.bot`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   GetAttachmentRequest request =
   *       GetAttachmentRequest.newBuilder()
   *           .setName(AttachmentName.of("[SPACE]", "[MESSAGE]", "[ATTACHMENT]").toString())
   *           .build();
   *   Attachment response = chatServiceClient.getAttachment(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final Attachment getAttachment(GetAttachmentRequest request) {
    return getAttachmentCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code getAttachment(...)} on this
   * client and configure <a href="https://docs.cloud.google.com/java/docs/client-retries">retries
   * or timeouts</a> through {@link ChatServiceSettings}.
   *
   * <p>Gets the metadata of a message attachment. The attachment data is fetched using the [media
   * API](https://developers.google.com/workspace/chat/api/reference/rest/v1/media/download). For an
   * example, see [Get metadata about a message
   * attachment](https://developers.google.com/workspace/chat/get-media-attachments).
   *
   * <p>Requires [app
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
   * with the [authorization
   * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
   *
   * <p>- `https://www.googleapis.com/auth/chat.bot`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   GetAttachmentRequest request =
   *       GetAttachmentRequest.newBuilder()
   *           .setName(AttachmentName.of("[SPACE]", "[MESSAGE]", "[ATTACHMENT]").toString())
   *           .build();
   *   ApiFuture<Attachment> future = chatServiceClient.getAttachmentCallable().futureCall(request);
   *   // Do something.
   *   Attachment response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<GetAttachmentRequest, Attachment> getAttachmentCallable() {
    return stub.getAttachmentCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Uploads an attachment. For an example, see [Upload media as a file
   * attachment](https://developers.google.com/workspace/chat/upload-media-attachments).
   *
   * <p>Supports the following types of
   * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
   *
   * <p>- [App
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
   * with the authorization scope: - `https://www.googleapis.com/auth/chat.bot` - [User
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with one of the following authorization scopes: -
   * `https://www.googleapis.com/auth/chat.messages.create` -
   * `https://www.googleapis.com/auth/chat.messages` - `https://www.googleapis.com/auth/chat.import`
   * (import mode spaces only)
   *
   * <p>App authentication is only supported for private apps, which are Chat apps that aren't
   * published publicly to the Google Workspace Marketplace and are only available to a single
   * Google Workspace organization. Private apps can only upload attachments to spaces and direct
   * messages that belong to that organization and don't allow external users.
   *
   * <p>You can upload attachments up to 200 MB. Certain file types aren't supported. For details,
   * see [File types blocked by Google
   * Chat](https://support.google.com/chat/answer/7651457?&amp;co=GENIE.Platform%3DDesktop#File%20types%20blocked%20in%20Google%20Chat).
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   UploadAttachmentRequest request =
   *       UploadAttachmentRequest.newBuilder()
   *           .setParent(SpaceName.of("[SPACE]").toString())
   *           .setFilename("filename-734768633")
   *           .build();
   *   UploadAttachmentResponse response = chatServiceClient.uploadAttachment(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final UploadAttachmentResponse uploadAttachment(UploadAttachmentRequest request) {
    return uploadAttachmentCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code uploadAttachment(...)} on
   * this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link ChatServiceSettings}.
   *
   * <p>Uploads an attachment. For an example, see [Upload media as a file
   * attachment](https://developers.google.com/workspace/chat/upload-media-attachments).
   *
   * <p>Supports the following types of
   * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
   *
   * <p>- [App
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
   * with the authorization scope: - `https://www.googleapis.com/auth/chat.bot` - [User
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with one of the following authorization scopes: -
   * `https://www.googleapis.com/auth/chat.messages.create` -
   * `https://www.googleapis.com/auth/chat.messages` - `https://www.googleapis.com/auth/chat.import`
   * (import mode spaces only)
   *
   * <p>App authentication is only supported for private apps, which are Chat apps that aren't
   * published publicly to the Google Workspace Marketplace and are only available to a single
   * Google Workspace organization. Private apps can only upload attachments to spaces and direct
   * messages that belong to that organization and don't allow external users.
   *
   * <p>You can upload attachments up to 200 MB. Certain file types aren't supported. For details,
   * see [File types blocked by Google
   * Chat](https://support.google.com/chat/answer/7651457?&amp;co=GENIE.Platform%3DDesktop#File%20types%20blocked%20in%20Google%20Chat).
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   UploadAttachmentRequest request =
   *       UploadAttachmentRequest.newBuilder()
   *           .setParent(SpaceName.of("[SPACE]").toString())
   *           .setFilename("filename-734768633")
   *           .build();
   *   ApiFuture<UploadAttachmentResponse> future =
   *       chatServiceClient.uploadAttachmentCallable().futureCall(request);
   *   // Do something.
   *   UploadAttachmentResponse response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<UploadAttachmentRequest, UploadAttachmentResponse>
      uploadAttachmentCallable() {
    return stub.uploadAttachmentCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists spaces the caller is a member of. Group chats and DMs aren't listed until the first
   * message is sent. For an example, see [List
   * spaces](https://developers.google.com/workspace/chat/list-spaces).
   *
   * <p>Supports the following types of
   * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
   *
   * <p>- [App
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
   * with the authorization scope: - `https://www.googleapis.com/auth/chat.bot`
   *
   * <p>- [User
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with one of the following authorization scopes: -
   * `https://www.googleapis.com/auth/chat.spaces.readonly` -
   * `https://www.googleapis.com/auth/chat.spaces`
   *
   * <p>To list all named spaces by Google Workspace organization, use the
   * [`spaces.search()`](https://developers.google.com/workspace/chat/api/reference/rest/v1/spaces/search)
   * method using Workspace administrator privileges instead.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   for (Space element : chatServiceClient.listSpaces().iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListSpacesPagedResponse listSpaces() {
    ListSpacesRequest request = ListSpacesRequest.newBuilder().build();
    return listSpaces(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists spaces the caller is a member of. Group chats and DMs aren't listed until the first
   * message is sent. For an example, see [List
   * spaces](https://developers.google.com/workspace/chat/list-spaces).
   *
   * <p>Supports the following types of
   * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
   *
   * <p>- [App
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
   * with the authorization scope: - `https://www.googleapis.com/auth/chat.bot`
   *
   * <p>- [User
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with one of the following authorization scopes: -
   * `https://www.googleapis.com/auth/chat.spaces.readonly` -
   * `https://www.googleapis.com/auth/chat.spaces`
   *
   * <p>To list all named spaces by Google Workspace organization, use the
   * [`spaces.search()`](https://developers.google.com/workspace/chat/api/reference/rest/v1/spaces/search)
   * method using Workspace administrator privileges instead.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   ListSpacesRequest request =
   *       ListSpacesRequest.newBuilder()
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .build();
   *   for (Space element : chatServiceClient.listSpaces(request).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListSpacesPagedResponse listSpaces(ListSpacesRequest request) {
    return listSpacesPagedCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists spaces the caller is a member of. Group chats and DMs aren't listed until the first
   * message is sent. For an example, see [List
   * spaces](https://developers.google.com/workspace/chat/list-spaces).
   *
   * <p>Supports the following types of
   * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
   *
   * <p>- [App
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
   * with the authorization scope: - `https://www.googleapis.com/auth/chat.bot`
   *
   * <p>- [User
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with one of the following authorization scopes: -
   * `https://www.googleapis.com/auth/chat.spaces.readonly` -
   * `https://www.googleapis.com/auth/chat.spaces`
   *
   * <p>To list all named spaces by Google Workspace organization, use the
   * [`spaces.search()`](https://developers.google.com/workspace/chat/api/reference/rest/v1/spaces/search)
   * method using Workspace administrator privileges instead.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   ListSpacesRequest request =
   *       ListSpacesRequest.newBuilder()
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .build();
   *   ApiFuture<Space> future = chatServiceClient.listSpacesPagedCallable().futureCall(request);
   *   // Do something.
   *   for (Space element : future.get().iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   */
  public final UnaryCallable<ListSpacesRequest, ListSpacesPagedResponse> listSpacesPagedCallable() {
    return stub.listSpacesPagedCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that fetches a single unpaged response without automatic pagination. For most use cases, prefer
   * {@code listSpaces(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link ChatServiceSettings}.
   *
   * <p>Lists spaces the caller is a member of. Group chats and DMs aren't listed until the first
   * message is sent. For an example, see [List
   * spaces](https://developers.google.com/workspace/chat/list-spaces).
   *
   * <p>Supports the following types of
   * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
   *
   * <p>- [App
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
   * with the authorization scope: - `https://www.googleapis.com/auth/chat.bot`
   *
   * <p>- [User
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with one of the following authorization scopes: -
   * `https://www.googleapis.com/auth/chat.spaces.readonly` -
   * `https://www.googleapis.com/auth/chat.spaces`
   *
   * <p>To list all named spaces by Google Workspace organization, use the
   * [`spaces.search()`](https://developers.google.com/workspace/chat/api/reference/rest/v1/spaces/search)
   * method using Workspace administrator privileges instead.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   ListSpacesRequest request =
   *       ListSpacesRequest.newBuilder()
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .build();
   *   while (true) {
   *     ListSpacesResponse response = chatServiceClient.listSpacesCallable().call(request);
   *     for (Space element : response.getSpacesList()) {
   *       // doThingsWith(element);
   *     }
   *     String nextPageToken = response.getNextPageToken();
   *     if (!Strings.isNullOrEmpty(nextPageToken)) {
   *       request = request.toBuilder().setPageToken(nextPageToken).build();
   *     } else {
   *       break;
   *     }
   *   }
   * }
   * }</pre>
   */
  public final UnaryCallable<ListSpacesRequest, ListSpacesResponse> listSpacesCallable() {
    return stub.listSpacesCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns a list of spaces in a Google Workspace organization. For an example, see [Search for
   * and manage spaces](https://developers.google.com/workspace/chat/search-manage-admin).
   *
   * <p>When `use_admin_access` is set to `false`, the results are limited to spaces where the
   * calling user is a joined member. To search with administrator privileges, set
   * `use_admin_access` to `true`.
   *
   * <p>Supports the following types of
   * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
   *
   * <p>- [User
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with one of the following authorization scopes: -
   * `https://www.googleapis.com/auth/chat.spaces.readonly` -
   * `https://www.googleapis.com/auth/chat.spaces`
   *
   * <p>- [User authentication with administrator
   * privileges](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user#admin-privileges)
   * and one of the following [authorization
   * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes): -
   * `https://www.googleapis.com/auth/chat.admin.spaces.readonly` -
   * `https://www.googleapis.com/auth/chat.admin.spaces`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   for (Space element : chatServiceClient.searchSpaces().iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SearchSpacesPagedResponse searchSpaces() {
    SearchSpacesRequest request = SearchSpacesRequest.newBuilder().build();
    return searchSpaces(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns a list of spaces in a Google Workspace organization. For an example, see [Search for
   * and manage spaces](https://developers.google.com/workspace/chat/search-manage-admin).
   *
   * <p>When `use_admin_access` is set to `false`, the results are limited to spaces where the
   * calling user is a joined member. To search with administrator privileges, set
   * `use_admin_access` to `true`.
   *
   * <p>Supports the following types of
   * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
   *
   * <p>- [User
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with one of the following authorization scopes: -
   * `https://www.googleapis.com/auth/chat.spaces.readonly` -
   * `https://www.googleapis.com/auth/chat.spaces`
   *
   * <p>- [User authentication with administrator
   * privileges](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user#admin-privileges)
   * and one of the following [authorization
   * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes): -
   * `https://www.googleapis.com/auth/chat.admin.spaces.readonly` -
   * `https://www.googleapis.com/auth/chat.admin.spaces`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   SearchSpacesRequest request =
   *       SearchSpacesRequest.newBuilder()
   *           .setUseAdminAccess(true)
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setQuery("query107944136")
   *           .setOrderBy("orderBy-1207110587")
   *           .build();
   *   for (Space element : chatServiceClient.searchSpaces(request).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SearchSpacesPagedResponse searchSpaces(SearchSpacesRequest request) {
    return searchSpacesPagedCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns a list of spaces in a Google Workspace organization. For an example, see [Search for
   * and manage spaces](https://developers.google.com/workspace/chat/search-manage-admin).
   *
   * <p>When `use_admin_access` is set to `false`, the results are limited to spaces where the
   * calling user is a joined member. To search with administrator privileges, set
   * `use_admin_access` to `true`.
   *
   * <p>Supports the following types of
   * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
   *
   * <p>- [User
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with one of the following authorization scopes: -
   * `https://www.googleapis.com/auth/chat.spaces.readonly` -
   * `https://www.googleapis.com/auth/chat.spaces`
   *
   * <p>- [User authentication with administrator
   * privileges](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user#admin-privileges)
   * and one of the following [authorization
   * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes): -
   * `https://www.googleapis.com/auth/chat.admin.spaces.readonly` -
   * `https://www.googleapis.com/auth/chat.admin.spaces`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   SearchSpacesRequest request =
   *       SearchSpacesRequest.newBuilder()
   *           .setUseAdminAccess(true)
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setQuery("query107944136")
   *           .setOrderBy("orderBy-1207110587")
   *           .build();
   *   ApiFuture<Space> future = chatServiceClient.searchSpacesPagedCallable().futureCall(request);
   *   // Do something.
   *   for (Space element : future.get().iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   */
  public final UnaryCallable<SearchSpacesRequest, SearchSpacesPagedResponse>
      searchSpacesPagedCallable() {
    return stub.searchSpacesPagedCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that fetches a single unpaged response without automatic pagination. For most use cases, prefer
   * {@code searchSpaces(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link ChatServiceSettings}.
   *
   * <p>Returns a list of spaces in a Google Workspace organization. For an example, see [Search for
   * and manage spaces](https://developers.google.com/workspace/chat/search-manage-admin).
   *
   * <p>When `use_admin_access` is set to `false`, the results are limited to spaces where the
   * calling user is a joined member. To search with administrator privileges, set
   * `use_admin_access` to `true`.
   *
   * <p>Supports the following types of
   * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
   *
   * <p>- [User
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with one of the following authorization scopes: -
   * `https://www.googleapis.com/auth/chat.spaces.readonly` -
   * `https://www.googleapis.com/auth/chat.spaces`
   *
   * <p>- [User authentication with administrator
   * privileges](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user#admin-privileges)
   * and one of the following [authorization
   * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes): -
   * `https://www.googleapis.com/auth/chat.admin.spaces.readonly` -
   * `https://www.googleapis.com/auth/chat.admin.spaces`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   SearchSpacesRequest request =
   *       SearchSpacesRequest.newBuilder()
   *           .setUseAdminAccess(true)
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setQuery("query107944136")
   *           .setOrderBy("orderBy-1207110587")
   *           .build();
   *   while (true) {
   *     SearchSpacesResponse response = chatServiceClient.searchSpacesCallable().call(request);
   *     for (Space element : response.getSpacesList()) {
   *       // doThingsWith(element);
   *     }
   *     String nextPageToken = response.getNextPageToken();
   *     if (!Strings.isNullOrEmpty(nextPageToken)) {
   *       request = request.toBuilder().setPageToken(nextPageToken).build();
   *     } else {
   *       break;
   *     }
   *   }
   * }
   * }</pre>
   */
  public final UnaryCallable<SearchSpacesRequest, SearchSpacesResponse> searchSpacesCallable() {
    return stub.searchSpacesCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns details about a space. For an example, see [Get details about a
   * space](https://developers.google.com/workspace/chat/get-spaces).
   *
   * <p>Supports the following types of
   * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
   *
   * <p>- [App
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
   * with one of the following authorization scopes: - `https://www.googleapis.com/auth/chat.bot` -
   * `https://www.googleapis.com/auth/chat.app.spaces` with [administrator
   * approval](https://support.google.com/a?p=chat-app-auth)
   *
   * <p>- [User
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with one of the following authorization scopes: -
   * `https://www.googleapis.com/auth/chat.spaces.readonly` -
   * `https://www.googleapis.com/auth/chat.spaces` - User authentication grants administrator
   * privileges when an administrator account authenticates, `use_admin_access` is `true`, and one
   * of the following authorization scopes is used: -
   * `https://www.googleapis.com/auth/chat.admin.spaces.readonly` -
   * `https://www.googleapis.com/auth/chat.admin.spaces`
   *
   * <p>App authentication has the following limitations:
   *
   * <p>- `space.access_settings` is only populated when using the `chat.app.spaces` scope. -
   * `space.predefind_permission_settings` and `space.permission_settings` are only populated when
   * using the `chat.app.spaces` scope, and only for spaces the app created.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   SpaceName name = SpaceName.of("[SPACE]");
   *   Space response = chatServiceClient.getSpace(name);
   * }
   * }</pre>
   *
   * @param name Required. Resource name of the space, in the form `spaces/{space}`.
   *     <p>Format: `spaces/{space}`
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final Space getSpace(@Nullable SpaceName name) {
    GetSpaceRequest request =
        GetSpaceRequest.newBuilder().setName(name == null ? null : name.toString()).build();
    return getSpace(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns details about a space. For an example, see [Get details about a
   * space](https://developers.google.com/workspace/chat/get-spaces).
   *
   * <p>Supports the following types of
   * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
   *
   * <p>- [App
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
   * with one of the following authorization scopes: - `https://www.googleapis.com/auth/chat.bot` -
   * `https://www.googleapis.com/auth/chat.app.spaces` with [administrator
   * approval](https://support.google.com/a?p=chat-app-auth)
   *
   * <p>- [User
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with one of the following authorization scopes: -
   * `https://www.googleapis.com/auth/chat.spaces.readonly` -
   * `https://www.googleapis.com/auth/chat.spaces` - User authentication grants administrator
   * privileges when an administrator account authenticates, `use_admin_access` is `true`, and one
   * of the following authorization scopes is used: -
   * `https://www.googleapis.com/auth/chat.admin.spaces.readonly` -
   * `https://www.googleapis.com/auth/chat.admin.spaces`
   *
   * <p>App authentication has the following limitations:
   *
   * <p>- `space.access_settings` is only populated when using the `chat.app.spaces` scope. -
   * `space.predefind_permission_settings` and `space.permission_settings` are only populated when
   * using the `chat.app.spaces` scope, and only for spaces the app created.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   String name = SpaceName.of("[SPACE]").toString();
   *   Space response = chatServiceClient.getSpace(name);
   * }
   * }</pre>
   *
   * @param name Required. Resource name of the space, in the form `spaces/{space}`.
   *     <p>Format: `spaces/{space}`
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final Space getSpace(String name) {
    GetSpaceRequest request = GetSpaceRequest.newBuilder().setName(name).build();
    return getSpace(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns details about a space. For an example, see [Get details about a
   * space](https://developers.google.com/workspace/chat/get-spaces).
   *
   * <p>Supports the following types of
   * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
   *
   * <p>- [App
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
   * with one of the following authorization scopes: - `https://www.googleapis.com/auth/chat.bot` -
   * `https://www.googleapis.com/auth/chat.app.spaces` with [administrator
   * approval](https://support.google.com/a?p=chat-app-auth)
   *
   * <p>- [User
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with one of the following authorization scopes: -
   * `https://www.googleapis.com/auth/chat.spaces.readonly` -
   * `https://www.googleapis.com/auth/chat.spaces` - User authentication grants administrator
   * privileges when an administrator account authenticates, `use_admin_access` is `true`, and one
   * of the following authorization scopes is used: -
   * `https://www.googleapis.com/auth/chat.admin.spaces.readonly` -
   * `https://www.googleapis.com/auth/chat.admin.spaces`
   *
   * <p>App authentication has the following limitations:
   *
   * <p>- `space.access_settings` is only populated when using the `chat.app.spaces` scope. -
   * `space.predefind_permission_settings` and `space.permission_settings` are only populated when
   * using the `chat.app.spaces` scope, and only for spaces the app created.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   GetSpaceRequest request =
   *       GetSpaceRequest.newBuilder()
   *           .setName(SpaceName.of("[SPACE]").toString())
   *           .setUseAdminAccess(true)
   *           .build();
   *   Space response = chatServiceClient.getSpace(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final Space getSpace(GetSpaceRequest request) {
    return getSpaceCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code getSpace(...)} on this client
   * and configure <a href="https://docs.cloud.google.com/java/docs/client-retries">retries or
   * timeouts</a> through {@link ChatServiceSettings}.
   *
   * <p>Returns details about a space. For an example, see [Get details about a
   * space](https://developers.google.com/workspace/chat/get-spaces).
   *
   * <p>Supports the following types of
   * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
   *
   * <p>- [App
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
   * with one of the following authorization scopes: - `https://www.googleapis.com/auth/chat.bot` -
   * `https://www.googleapis.com/auth/chat.app.spaces` with [administrator
   * approval](https://support.google.com/a?p=chat-app-auth)
   *
   * <p>- [User
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with one of the following authorization scopes: -
   * `https://www.googleapis.com/auth/chat.spaces.readonly` -
   * `https://www.googleapis.com/auth/chat.spaces` - User authentication grants administrator
   * privileges when an administrator account authenticates, `use_admin_access` is `true`, and one
   * of the following authorization scopes is used: -
   * `https://www.googleapis.com/auth/chat.admin.spaces.readonly` -
   * `https://www.googleapis.com/auth/chat.admin.spaces`
   *
   * <p>App authentication has the following limitations:
   *
   * <p>- `space.access_settings` is only populated when using the `chat.app.spaces` scope. -
   * `space.predefind_permission_settings` and `space.permission_settings` are only populated when
   * using the `chat.app.spaces` scope, and only for spaces the app created.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   GetSpaceRequest request =
   *       GetSpaceRequest.newBuilder()
   *           .setName(SpaceName.of("[SPACE]").toString())
   *           .setUseAdminAccess(true)
   *           .build();
   *   ApiFuture<Space> future = chatServiceClient.getSpaceCallable().futureCall(request);
   *   // Do something.
   *   Space response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<GetSpaceRequest, Space> getSpaceCallable() {
    return stub.getSpaceCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Creates a space. Can be used to create a named space, or a group chat in `Import mode`. For an
   * example, see [Create a space](https://developers.google.com/workspace/chat/create-spaces).
   *
   * <p>Supports the following types of
   * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
   *
   * <p>- [App
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
   * with [administrator approval](https://support.google.com/a?p=chat-app-auth) and one of the
   * following authorization scopes: - `https://www.googleapis.com/auth/chat.app.spaces.create` -
   * `https://www.googleapis.com/auth/chat.app.spaces`
   *
   * <p>- [User
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with one of the following authorization scopes: -
   * `https://www.googleapis.com/auth/chat.spaces.create` -
   * `https://www.googleapis.com/auth/chat.spaces` - `https://www.googleapis.com/auth/chat.import`
   * (import mode spaces only)
   *
   * <p>When authenticating as an app, the `space.customer` field must be set in the request.
   *
   * <p>When authenticating as an app, the Chat app is added as a member of the space. However,
   * unlike human authentication, the Chat app is not added as a space manager. By default, the Chat
   * app can be removed from the space by all space members. To allow only space managers to remove
   * the app from a space, set `space.permission_settings.manage_apps` to `managers_allowed`.
   *
   * <p>Space membership upon creation depends on whether the space is created in `Import mode`:
   *
   * <ul>
   *   <li>&#42;&#42;Import mode:&#42;&#42; No members are created.
   *   <li>&#42;&#42;All other modes:&#42;&#42; The calling user is added as a member. This is:
   *       &#42; The app itself when using app authentication. &#42; The human user when using user
   *       authentication.
   * </ul>
   *
   * <p>If you receive the error message `ALREADY_EXISTS` when creating a space, try a different
   * `displayName`. An existing space within the Google Workspace organization might already use
   * this display name.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   Space space = Space.newBuilder().build();
   *   Space response = chatServiceClient.createSpace(space);
   * }
   * }</pre>
   *
   * @param space Required. The `displayName` and `spaceType` fields must be populated. Only
   *     `SpaceType.SPACE` and `SpaceType.GROUP_CHAT` are supported. `SpaceType.GROUP_CHAT` can only
   *     be used if `importMode` is set to true.
   *     <p>If you receive the error message `ALREADY_EXISTS`, try a different `displayName`. An
   *     existing space within the Google Workspace organization might already use this display
   *     name.
   *     <p>The space `name` is assigned on the server so anything specified in this field will be
   *     ignored.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final Space createSpace(Space space) {
    CreateSpaceRequest request = CreateSpaceRequest.newBuilder().setSpace(space).build();
    return createSpace(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Creates a space. Can be used to create a named space, or a group chat in `Import mode`. For an
   * example, see [Create a space](https://developers.google.com/workspace/chat/create-spaces).
   *
   * <p>Supports the following types of
   * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
   *
   * <p>- [App
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
   * with [administrator approval](https://support.google.com/a?p=chat-app-auth) and one of the
   * following authorization scopes: - `https://www.googleapis.com/auth/chat.app.spaces.create` -
   * `https://www.googleapis.com/auth/chat.app.spaces`
   *
   * <p>- [User
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with one of the following authorization scopes: -
   * `https://www.googleapis.com/auth/chat.spaces.create` -
   * `https://www.googleapis.com/auth/chat.spaces` - `https://www.googleapis.com/auth/chat.import`
   * (import mode spaces only)
   *
   * <p>When authenticating as an app, the `space.customer` field must be set in the request.
   *
   * <p>When authenticating as an app, the Chat app is added as a member of the space. However,
   * unlike human authentication, the Chat app is not added as a space manager. By default, the Chat
   * app can be removed from the space by all space members. To allow only space managers to remove
   * the app from a space, set `space.permission_settings.manage_apps` to `managers_allowed`.
   *
   * <p>Space membership upon creation depends on whether the space is created in `Import mode`:
   *
   * <ul>
   *   <li>&#42;&#42;Import mode:&#42;&#42; No members are created.
   *   <li>&#42;&#42;All other modes:&#42;&#42; The calling user is added as a member. This is:
   *       &#42; The app itself when using app authentication. &#42; The human user when using user
   *       authentication.
   * </ul>
   *
   * <p>If you receive the error message `ALREADY_EXISTS` when creating a space, try a different
   * `displayName`. An existing space within the Google Workspace organization might already use
   * this display name.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   CreateSpaceRequest request =
   *       CreateSpaceRequest.newBuilder()
   *           .setSpace(Space.newBuilder().build())
   *           .setRequestId("requestId693933066")
   *           .build();
   *   Space response = chatServiceClient.createSpace(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final Space createSpace(CreateSpaceRequest request) {
    return createSpaceCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code createSpace(...)} on this
   * client and configure <a href="https://docs.cloud.google.com/java/docs/client-retries">retries
   * or timeouts</a> through {@link ChatServiceSettings}.
   *
   * <p>Creates a space. Can be used to create a named space, or a group chat in `Import mode`. For
   * an example, see [Create a space](https://developers.google.com/workspace/chat/create-spaces).
   *
   * <p>Supports the following types of
   * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
   *
   * <p>- [App
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
   * with [administrator approval](https://support.google.com/a?p=chat-app-auth) and one of the
   * following authorization scopes: - `https://www.googleapis.com/auth/chat.app.spaces.create` -
   * `https://www.googleapis.com/auth/chat.app.spaces`
   *
   * <p>- [User
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with one of the following authorization scopes: -
   * `https://www.googleapis.com/auth/chat.spaces.create` -
   * `https://www.googleapis.com/auth/chat.spaces` - `https://www.googleapis.com/auth/chat.import`
   * (import mode spaces only)
   *
   * <p>When authenticating as an app, the `space.customer` field must be set in the request.
   *
   * <p>When authenticating as an app, the Chat app is added as a member of the space. However,
   * unlike human authentication, the Chat app is not added as a space manager. By default, the Chat
   * app can be removed from the space by all space members. To allow only space managers to remove
   * the app from a space, set `space.permission_settings.manage_apps` to `managers_allowed`.
   *
   * <p>Space membership upon creation depends on whether the space is created in `Import mode`:
   *
   * <ul>
   *   <li>&#42;&#42;Import mode:&#42;&#42; No members are created.
   *   <li>&#42;&#42;All other modes:&#42;&#42; The calling user is added as a member. This is:
   *       &#42; The app itself when using app authentication. &#42; The human user when using user
   *       authentication.
   * </ul>
   *
   * <p>If you receive the error message `ALREADY_EXISTS` when creating a space, try a different
   * `displayName`. An existing space within the Google Workspace organization might already use
   * this display name.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   CreateSpaceRequest request =
   *       CreateSpaceRequest.newBuilder()
   *           .setSpace(Space.newBuilder().build())
   *           .setRequestId("requestId693933066")
   *           .build();
   *   ApiFuture<Space> future = chatServiceClient.createSpaceCallable().futureCall(request);
   *   // Do something.
   *   Space response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<CreateSpaceRequest, Space> createSpaceCallable() {
    return stub.createSpaceCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Creates a space and adds specified users to it. The calling user is automatically added to the
   * space, and shouldn't be specified as a membership in the request. For an example, see [Set up a
   * space with initial members](https://developers.google.com/workspace/chat/set-up-spaces).
   *
   * <p>To specify the human members to add, add memberships with the appropriate
   * `membership.member.name`. To add a human user, use `users/{user}`, where `{user}` can be the
   * email address for the user. For users in the same Workspace organization `{user}` can also be
   * the `id` for the person from the People API, or the `id` for the user in the Directory API. For
   * example, if the People API Person profile ID for `user{@literal @}example.com` is `123456789`,
   * you can add the user to the space by setting the `membership.member.name` to
   * `users/user{@literal @}example.com` or `users/123456789`.
   *
   * <p>To specify the Google groups to add, add memberships with the appropriate
   * `membership.group_member.name`. To add or invite a Google group, use `groups/{group}`, where
   * `{group}` is the `id` for the group from the Cloud Identity Groups API. For example, you can
   * use [Cloud Identity Groups lookup
   * API](https://cloud.google.com/identity/docs/reference/rest/v1/groups/lookup) to retrieve the ID
   * `123456789` for group email `group{@literal @}example.com`, then you can add the group to the
   * space by setting the `membership.group_member.name` to `groups/123456789`. Group email is not
   * supported, and Google groups can only be added as members in named spaces.
   *
   * <p>For a named space or group chat, if the caller blocks, or is blocked by some members, or
   * doesn't have permission to add some members, then those members aren't added to the created
   * space.
   *
   * <p>To create a direct message (DM) between the calling user and another human user, specify
   * exactly one membership to represent the human user. If one user blocks the other, the request
   * fails and the DM isn't created.
   *
   * <p>To create a DM between the calling user and the calling app, set `Space.singleUserBotDm` to
   * `true` and don't specify any memberships. You can only use this method to set up a DM with the
   * calling app. To add the calling app as a member of a space or an existing DM between two human
   * users, see [Invite or add a user or app to a
   * space](https://developers.google.com/workspace/chat/create-members).
   *
   * <p>If a DM already exists between two users, even when one user blocks the other at the time a
   * request is made, then the existing DM is returned.
   *
   * <p>Spaces with threaded replies aren't supported. If you receive the error message
   * `ALREADY_EXISTS` when setting up a space, try a different `displayName`. An existing space
   * within the Google Workspace organization might already use this display name.
   *
   * <p>Requires [user
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with one of the following [authorization
   * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
   *
   * <p>- `https://www.googleapis.com/auth/chat.spaces.create` -
   * `https://www.googleapis.com/auth/chat.spaces`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   SetUpSpaceRequest request =
   *       SetUpSpaceRequest.newBuilder()
   *           .setSpace(Space.newBuilder().build())
   *           .setRequestId("requestId693933066")
   *           .addAllMemberships(new ArrayList<Membership>())
   *           .build();
   *   Space response = chatServiceClient.setUpSpace(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final Space setUpSpace(SetUpSpaceRequest request) {
    return setUpSpaceCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code setUpSpace(...)} on this
   * client and configure <a href="https://docs.cloud.google.com/java/docs/client-retries">retries
   * or timeouts</a> through {@link ChatServiceSettings}.
   *
   * <p>Creates a space and adds specified users to it. The calling user is automatically added to
   * the space, and shouldn't be specified as a membership in the request. For an example, see [Set
   * up a space with initial members](https://developers.google.com/workspace/chat/set-up-spaces).
   *
   * <p>To specify the human members to add, add memberships with the appropriate
   * `membership.member.name`. To add a human user, use `users/{user}`, where `{user}` can be the
   * email address for the user. For users in the same Workspace organization `{user}` can also be
   * the `id` for the person from the People API, or the `id` for the user in the Directory API. For
   * example, if the People API Person profile ID for `user{@literal @}example.com` is `123456789`,
   * you can add the user to the space by setting the `membership.member.name` to
   * `users/user{@literal @}example.com` or `users/123456789`.
   *
   * <p>To specify the Google groups to add, add memberships with the appropriate
   * `membership.group_member.name`. To add or invite a Google group, use `groups/{group}`, where
   * `{group}` is the `id` for the group from the Cloud Identity Groups API. For example, you can
   * use [Cloud Identity Groups lookup
   * API](https://cloud.google.com/identity/docs/reference/rest/v1/groups/lookup) to retrieve the ID
   * `123456789` for group email `group{@literal @}example.com`, then you can add the group to the
   * space by setting the `membership.group_member.name` to `groups/123456789`. Group email is not
   * supported, and Google groups can only be added as members in named spaces.
   *
   * <p>For a named space or group chat, if the caller blocks, or is blocked by some members, or
   * doesn't have permission to add some members, then those members aren't added to the created
   * space.
   *
   * <p>To create a direct message (DM) between the calling user and another human user, specify
   * exactly one membership to represent the human user. If one user blocks the other, the request
   * fails and the DM isn't created.
   *
   * <p>To create a DM between the calling user and the calling app, set `Space.singleUserBotDm` to
   * `true` and don't specify any memberships. You can only use this method to set up a DM with the
   * calling app. To add the calling app as a member of a space or an existing DM between two human
   * users, see [Invite or add a user or app to a
   * space](https://developers.google.com/workspace/chat/create-members).
   *
   * <p>If a DM already exists between two users, even when one user blocks the other at the time a
   * request is made, then the existing DM is returned.
   *
   * <p>Spaces with threaded replies aren't supported. If you receive the error message
   * `ALREADY_EXISTS` when setting up a space, try a different `displayName`. An existing space
   * within the Google Workspace organization might already use this display name.
   *
   * <p>Requires [user
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with one of the following [authorization
   * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
   *
   * <p>- `https://www.googleapis.com/auth/chat.spaces.create` -
   * `https://www.googleapis.com/auth/chat.spaces`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   SetUpSpaceRequest request =
   *       SetUpSpaceRequest.newBuilder()
   *           .setSpace(Space.newBuilder().build())
   *           .setRequestId("requestId693933066")
   *           .addAllMemberships(new ArrayList<Membership>())
   *           .build();
   *   ApiFuture<Space> future = chatServiceClient.setUpSpaceCallable().futureCall(request);
   *   // Do something.
   *   Space response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<SetUpSpaceRequest, Space> setUpSpaceCallable() {
    return stub.setUpSpaceCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Updates a space. For an example, see [Update a
   * space](https://developers.google.com/workspace/chat/update-spaces).
   *
   * <p>If you're updating the `displayName` field and receive the error message `ALREADY_EXISTS`,
   * try a different display name.. An existing space within the Google Workspace organization might
   * already use this display name.
   *
   * <p>Supports the following types of
   * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
   *
   * <p>- [App
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
   * with [administrator approval](https://support.google.com/a?p=chat-app-auth) and one of the
   * following authorization scopes: - `https://www.googleapis.com/auth/chat.app.spaces`
   *
   * <p>- [User
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with one of the following authorization scopes: - `https://www.googleapis.com/auth/chat.spaces`
   * - `https://www.googleapis.com/auth/chat.import` (import mode spaces only) - User authentication
   * grants administrator privileges when an administrator account authenticates, `use_admin_access`
   * is `true`, and the following authorization scopes is used: -
   * `https://www.googleapis.com/auth/chat.admin.spaces`
   *
   * <p>App authentication has the following limitations:
   *
   * <p>- To update either `space.predefined_permission_settings` or `space.permission_settings`,
   * the app must be the space creator. - Updating the `space.access_settings.audience` is not
   * supported for app authentication.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   Space space = Space.newBuilder().build();
   *   FieldMask updateMask = FieldMask.newBuilder().build();
   *   Space response = chatServiceClient.updateSpace(space, updateMask);
   * }
   * }</pre>
   *
   * @param space Required. Space with fields to be updated. `Space.name` must be populated in the
   *     form of `spaces/{space}`. Only fields specified by `update_mask` are updated.
   * @param updateMask Required. The updated field paths, comma separated if there are multiple.
   *     <p>You can update the following fields for a space:
   *     <p>`space_details`: Updates the space's description and guidelines. You must pass both
   *     description and guidelines in the update request as
   *     [`SpaceDetails`][google.chat.v1.Space.SpaceDetails]. If you only want to update one of the
   *     fields, pass the existing value for the other field.
   *     <p>`display_name`: Only supports updating the display name for spaces where `spaceType`
   *     field is `SPACE`. If you receive the error message `ALREADY_EXISTS`, try a different value.
   *     An existing space within the Google Workspace organization might already use this display
   *     name.
   *     <p>`space_type`: Only supports changing a `GROUP_CHAT` space type to `SPACE`. Include
   *     `display_name` together with `space_type` in the update mask and ensure that the specified
   *     space has a non-empty display name and the `SPACE` space type. Including the `space_type`
   *     mask and the `SPACE` type in the specified space when updating the display name is optional
   *     if the existing space already has the `SPACE` type. Trying to update the space type in
   *     other ways results in an invalid argument error. `space_type` is not supported with
   *     `useAdminAccess`.
   *     <p>`space_history_state`: Updates [space history
   *     settings](https://support.google.com/chat/answer/7664687) by turning history on or off for
   *     the space. Only supported if history settings are enabled for the Google Workspace
   *     organization. To update the space history state, you must omit all other field masks in
   *     your request. `space_history_state` is not supported with `useAdminAccess`.
   *     <p>`access_settings.audience`: Updates the [access
   *     setting](https://support.google.com/chat/answer/11971020) of who can discover the space,
   *     join the space, and preview the messages in named space where `spaceType` field is `SPACE`.
   *     If the existing space has a target audience, you can remove the audience and restrict space
   *     access by omitting a value for this field mask. To update access settings for a space, the
   *     authenticating user must be a space manager and omit all other field masks in your request.
   *     You can't update this field if the space is in [import
   *     mode](https://developers.google.com/workspace/chat/import-data-overview). To learn more,
   *     see [Make a space discoverable to specific
   *     users](https://developers.google.com/workspace/chat/space-target-audience).
   *     `access_settings.audience` is not supported with `useAdminAccess`.
   *     <p>`access_settings.access_permission_settings`: Updates the [access permission
   *     settings](https://support.google.com/chat/answer/11971020) of who can discover and join the
   *     space where `spaceType` field is `SPACE`. Principals allowed to join the space must also be
   *     allowed to discover it. To update access permission settings for a space, the
   *     authenticating user must be a space manager or assistant manager and omit all other field
   *     masks in the request. You can't update this field if the space is in [import
   *     mode](https://developers.google.com/workspace/chat/import-data-overview). To learn more,
   *     see [Make a space discoverable to specific
   *     users](https://developers.google.com/workspace/chat/space-target-audience).
   *     `access_settings.access_permission_settings` is not supported with `useAdminAccess`. The
   *     supported field masks include:
   *     <p>- `access_settings.access_permission_settings.discoverSpaceSetting` -
   *     `access_settings.access_permission_settings.joinSpaceSetting` -
   *     `access_settings.access_permission_settings.viewSpaceMembershipSetting`
   *     <p>`permission_settings`: Supports changing the [permission
   *     settings](https://support.google.com/chat/answer/13340792) of a space. When updating
   *     permission settings, you can only specify `permissionSettings` field masks; you cannot
   *     update other field masks at the same time. The supported field masks include:
   *     <p>- `permission_settings.manageMembersAndGroups` -
   *     `permission_settings.modifySpaceDetails` - `permission_settings.toggleHistory` -
   *     `permission_settings.useAtMentionAll` - `permission_settings.manageApps` -
   *     `permission_settings.manageWebhooks` - `permission_settings.replyMessages` -
   *     `permission_settings.viewSpaceMembership`
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final Space updateSpace(Space space, FieldMask updateMask) {
    UpdateSpaceRequest request =
        UpdateSpaceRequest.newBuilder().setSpace(space).setUpdateMask(updateMask).build();
    return updateSpace(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Updates a space. For an example, see [Update a
   * space](https://developers.google.com/workspace/chat/update-spaces).
   *
   * <p>If you're updating the `displayName` field and receive the error message `ALREADY_EXISTS`,
   * try a different display name.. An existing space within the Google Workspace organization might
   * already use this display name.
   *
   * <p>Supports the following types of
   * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
   *
   * <p>- [App
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
   * with [administrator approval](https://support.google.com/a?p=chat-app-auth) and one of the
   * following authorization scopes: - `https://www.googleapis.com/auth/chat.app.spaces`
   *
   * <p>- [User
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with one of the following authorization scopes: - `https://www.googleapis.com/auth/chat.spaces`
   * - `https://www.googleapis.com/auth/chat.import` (import mode spaces only) - User authentication
   * grants administrator privileges when an administrator account authenticates, `use_admin_access`
   * is `true`, and the following authorization scopes is used: -
   * `https://www.googleapis.com/auth/chat.admin.spaces`
   *
   * <p>App authentication has the following limitations:
   *
   * <p>- To update either `space.predefined_permission_settings` or `space.permission_settings`,
   * the app must be the space creator. - Updating the `space.access_settings.audience` is not
   * supported for app authentication.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   UpdateSpaceRequest request =
   *       UpdateSpaceRequest.newBuilder()
   *           .setSpace(Space.newBuilder().build())
   *           .setUpdateMask(FieldMask.newBuilder().build())
   *           .setUseAdminAccess(true)
   *           .build();
   *   Space response = chatServiceClient.updateSpace(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final Space updateSpace(UpdateSpaceRequest request) {
    return updateSpaceCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code updateSpace(...)} on this
   * client and configure <a href="https://docs.cloud.google.com/java/docs/client-retries">retries
   * or timeouts</a> through {@link ChatServiceSettings}.
   *
   * <p>Updates a space. For an example, see [Update a
   * space](https://developers.google.com/workspace/chat/update-spaces).
   *
   * <p>If you're updating the `displayName` field and receive the error message `ALREADY_EXISTS`,
   * try a different display name.. An existing space within the Google Workspace organization might
   * already use this display name.
   *
   * <p>Supports the following types of
   * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
   *
   * <p>- [App
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
   * with [administrator approval](https://support.google.com/a?p=chat-app-auth) and one of the
   * following authorization scopes: - `https://www.googleapis.com/auth/chat.app.spaces`
   *
   * <p>- [User
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with one of the following authorization scopes: - `https://www.googleapis.com/auth/chat.spaces`
   * - `https://www.googleapis.com/auth/chat.import` (import mode spaces only) - User authentication
   * grants administrator privileges when an administrator account authenticates, `use_admin_access`
   * is `true`, and the following authorization scopes is used: -
   * `https://www.googleapis.com/auth/chat.admin.spaces`
   *
   * <p>App authentication has the following limitations:
   *
   * <p>- To update either `space.predefined_permission_settings` or `space.permission_settings`,
   * the app must be the space creator. - Updating the `space.access_settings.audience` is not
   * supported for app authentication.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   UpdateSpaceRequest request =
   *       UpdateSpaceRequest.newBuilder()
   *           .setSpace(Space.newBuilder().build())
   *           .setUpdateMask(FieldMask.newBuilder().build())
   *           .setUseAdminAccess(true)
   *           .build();
   *   ApiFuture<Space> future = chatServiceClient.updateSpaceCallable().futureCall(request);
   *   // Do something.
   *   Space response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<UpdateSpaceRequest, Space> updateSpaceCallable() {
    return stub.updateSpaceCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Deletes a named space. Always performs a cascading delete, which means that the space's child
   * resources—like messages posted in the space and memberships in the space—are also deleted. For
   * an example, see [Delete a space](https://developers.google.com/workspace/chat/delete-spaces).
   *
   * <p>Supports the following types of
   * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
   *
   * <p>- [App
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
   * with [administrator approval](https://support.google.com/a?p=chat-app-auth) and the
   * authorization scope: - `https://www.googleapis.com/auth/chat.app.delete` (only in spaces the
   * app created)
   *
   * <p>- [User
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with one of the following authorization scopes: - `https://www.googleapis.com/auth/chat.delete`
   * - `https://www.googleapis.com/auth/chat.import` (import mode spaces only) - User authentication
   * grants administrator privileges when an administrator account authenticates, `use_admin_access`
   * is `true`, and the following authorization scope is used: -
   * `https://www.googleapis.com/auth/chat.admin.delete`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   SpaceName name = SpaceName.of("[SPACE]");
   *   chatServiceClient.deleteSpace(name);
   * }
   * }</pre>
   *
   * @param name Required. Resource name of the space to delete.
   *     <p>Format: `spaces/{space}`
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final void deleteSpace(@Nullable SpaceName name) {
    DeleteSpaceRequest request =
        DeleteSpaceRequest.newBuilder().setName(name == null ? null : name.toString()).build();
    deleteSpace(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Deletes a named space. Always performs a cascading delete, which means that the space's child
   * resources—like messages posted in the space and memberships in the space—are also deleted. For
   * an example, see [Delete a space](https://developers.google.com/workspace/chat/delete-spaces).
   *
   * <p>Supports the following types of
   * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
   *
   * <p>- [App
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
   * with [administrator approval](https://support.google.com/a?p=chat-app-auth) and the
   * authorization scope: - `https://www.googleapis.com/auth/chat.app.delete` (only in spaces the
   * app created)
   *
   * <p>- [User
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with one of the following authorization scopes: - `https://www.googleapis.com/auth/chat.delete`
   * - `https://www.googleapis.com/auth/chat.import` (import mode spaces only) - User authentication
   * grants administrator privileges when an administrator account authenticates, `use_admin_access`
   * is `true`, and the following authorization scope is used: -
   * `https://www.googleapis.com/auth/chat.admin.delete`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   String name = SpaceName.of("[SPACE]").toString();
   *   chatServiceClient.deleteSpace(name);
   * }
   * }</pre>
   *
   * @param name Required. Resource name of the space to delete.
   *     <p>Format: `spaces/{space}`
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final void deleteSpace(String name) {
    DeleteSpaceRequest request = DeleteSpaceRequest.newBuilder().setName(name).build();
    deleteSpace(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Deletes a named space. Always performs a cascading delete, which means that the space's child
   * resources—like messages posted in the space and memberships in the space—are also deleted. For
   * an example, see [Delete a space](https://developers.google.com/workspace/chat/delete-spaces).
   *
   * <p>Supports the following types of
   * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
   *
   * <p>- [App
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
   * with [administrator approval](https://support.google.com/a?p=chat-app-auth) and the
   * authorization scope: - `https://www.googleapis.com/auth/chat.app.delete` (only in spaces the
   * app created)
   *
   * <p>- [User
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with one of the following authorization scopes: - `https://www.googleapis.com/auth/chat.delete`
   * - `https://www.googleapis.com/auth/chat.import` (import mode spaces only) - User authentication
   * grants administrator privileges when an administrator account authenticates, `use_admin_access`
   * is `true`, and the following authorization scope is used: -
   * `https://www.googleapis.com/auth/chat.admin.delete`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   DeleteSpaceRequest request =
   *       DeleteSpaceRequest.newBuilder()
   *           .setName(SpaceName.of("[SPACE]").toString())
   *           .setUseAdminAccess(true)
   *           .build();
   *   chatServiceClient.deleteSpace(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final void deleteSpace(DeleteSpaceRequest request) {
    deleteSpaceCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code deleteSpace(...)} on this
   * client and configure <a href="https://docs.cloud.google.com/java/docs/client-retries">retries
   * or timeouts</a> through {@link ChatServiceSettings}.
   *
   * <p>Deletes a named space. Always performs a cascading delete, which means that the space's
   * child resources—like messages posted in the space and memberships in the space—are also
   * deleted. For an example, see [Delete a
   * space](https://developers.google.com/workspace/chat/delete-spaces).
   *
   * <p>Supports the following types of
   * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
   *
   * <p>- [App
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
   * with [administrator approval](https://support.google.com/a?p=chat-app-auth) and the
   * authorization scope: - `https://www.googleapis.com/auth/chat.app.delete` (only in spaces the
   * app created)
   *
   * <p>- [User
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with one of the following authorization scopes: - `https://www.googleapis.com/auth/chat.delete`
   * - `https://www.googleapis.com/auth/chat.import` (import mode spaces only) - User authentication
   * grants administrator privileges when an administrator account authenticates, `use_admin_access`
   * is `true`, and the following authorization scope is used: -
   * `https://www.googleapis.com/auth/chat.admin.delete`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   DeleteSpaceRequest request =
   *       DeleteSpaceRequest.newBuilder()
   *           .setName(SpaceName.of("[SPACE]").toString())
   *           .setUseAdminAccess(true)
   *           .build();
   *   ApiFuture<Empty> future = chatServiceClient.deleteSpaceCallable().futureCall(request);
   *   // Do something.
   *   future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<DeleteSpaceRequest, Empty> deleteSpaceCallable() {
    return stub.deleteSpaceCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Completes the [import process](https://developers.google.com/workspace/chat/import-data) for
   * the specified space and makes it visible to users.
   *
   * <p>Requires [user
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * and domain-wide delegation with the [authorization
   * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
   *
   * <p>- `https://www.googleapis.com/auth/chat.import`
   *
   * <p>For more information, see [Authorize Google Chat apps to import
   * data](https://developers.google.com/workspace/chat/authorize-import).
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   CompleteImportSpaceRequest request =
   *       CompleteImportSpaceRequest.newBuilder()
   *           .setName(SpaceName.of("[SPACE]").toString())
   *           .build();
   *   CompleteImportSpaceResponse response = chatServiceClient.completeImportSpace(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final CompleteImportSpaceResponse completeImportSpace(CompleteImportSpaceRequest request) {
    return completeImportSpaceCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code completeImportSpace(...)} on
   * this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link ChatServiceSettings}.
   *
   * <p>Completes the [import process](https://developers.google.com/workspace/chat/import-data) for
   * the specified space and makes it visible to users.
   *
   * <p>Requires [user
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * and domain-wide delegation with the [authorization
   * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
   *
   * <p>- `https://www.googleapis.com/auth/chat.import`
   *
   * <p>For more information, see [Authorize Google Chat apps to import
   * data](https://developers.google.com/workspace/chat/authorize-import).
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   CompleteImportSpaceRequest request =
   *       CompleteImportSpaceRequest.newBuilder()
   *           .setName(SpaceName.of("[SPACE]").toString())
   *           .build();
   *   ApiFuture<CompleteImportSpaceResponse> future =
   *       chatServiceClient.completeImportSpaceCallable().futureCall(request);
   *   // Do something.
   *   CompleteImportSpaceResponse response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<CompleteImportSpaceRequest, CompleteImportSpaceResponse>
      completeImportSpaceCallable() {
    return stub.completeImportSpaceCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns the existing direct message with the specified user. If no direct message space is
   * found, returns a `404 NOT_FOUND` error. For an example, see [Find a direct
   * message](/chat/api/guides/v1/spaces/find-direct-message).
   *
   * <p>With [app
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app),
   * returns the direct message space between the specified user and the calling Chat app.
   *
   * <p>With [user
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user),
   * returns the direct message space between the specified user and the authenticated user.
   *
   * <p>Supports the following types of
   * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
   *
   * <p>- [App
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
   * with the authorization scope: - `https://www.googleapis.com/auth/chat.bot`
   *
   * <p>- [User
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with one of the following authorization scopes: -
   * `https://www.googleapis.com/auth/chat.spaces.readonly` -
   * `https://www.googleapis.com/auth/chat.spaces`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   FindDirectMessageRequest request =
   *       FindDirectMessageRequest.newBuilder().setName("name3373707").build();
   *   Space response = chatServiceClient.findDirectMessage(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final Space findDirectMessage(FindDirectMessageRequest request) {
    return findDirectMessageCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code findDirectMessage(...)} on
   * this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link ChatServiceSettings}.
   *
   * <p>Returns the existing direct message with the specified user. If no direct message space is
   * found, returns a `404 NOT_FOUND` error. For an example, see [Find a direct
   * message](/chat/api/guides/v1/spaces/find-direct-message).
   *
   * <p>With [app
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app),
   * returns the direct message space between the specified user and the calling Chat app.
   *
   * <p>With [user
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user),
   * returns the direct message space between the specified user and the authenticated user.
   *
   * <p>Supports the following types of
   * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
   *
   * <p>- [App
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
   * with the authorization scope: - `https://www.googleapis.com/auth/chat.bot`
   *
   * <p>- [User
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with one of the following authorization scopes: -
   * `https://www.googleapis.com/auth/chat.spaces.readonly` -
   * `https://www.googleapis.com/auth/chat.spaces`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   FindDirectMessageRequest request =
   *       FindDirectMessageRequest.newBuilder().setName("name3373707").build();
   *   ApiFuture<Space> future = chatServiceClient.findDirectMessageCallable().futureCall(request);
   *   // Do something.
   *   Space response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<FindDirectMessageRequest, Space> findDirectMessageCallable() {
    return stub.findDirectMessageCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns all spaces with `spaceType == GROUP_CHAT`, whose human memberships contain exactly the
   * calling user, and the users specified in `FindGroupChatsRequest.users`. Only members that have
   * joined the conversation are supported. For an example, see [Find group
   * chats](https://developers.google.com/workspace/chat/find-group-chats).
   *
   * <p>If the calling user blocks, or is blocked by, some users, and no spaces with the entire
   * specified set of users are found, this method returns spaces that don't include the blocked or
   * blocking users.
   *
   * <p>The specified set of users must contain only human (non-app) memberships. A request that
   * contains non-human users doesn't return any spaces.
   *
   * <p>Requires [user
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with one of the following [authorization
   * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
   *
   * <p>- `https://www.googleapis.com/auth/chat.memberships.readonly` -
   * `https://www.googleapis.com/auth/chat.memberships`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   FindGroupChatsRequest request =
   *       FindGroupChatsRequest.newBuilder()
   *           .addAllUsers(new ArrayList<String>())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setSpaceView(SpaceView.forNumber(0))
   *           .build();
   *   for (Space element : chatServiceClient.findGroupChats(request).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final FindGroupChatsPagedResponse findGroupChats(FindGroupChatsRequest request) {
    return findGroupChatsPagedCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns all spaces with `spaceType == GROUP_CHAT`, whose human memberships contain exactly the
   * calling user, and the users specified in `FindGroupChatsRequest.users`. Only members that have
   * joined the conversation are supported. For an example, see [Find group
   * chats](https://developers.google.com/workspace/chat/find-group-chats).
   *
   * <p>If the calling user blocks, or is blocked by, some users, and no spaces with the entire
   * specified set of users are found, this method returns spaces that don't include the blocked or
   * blocking users.
   *
   * <p>The specified set of users must contain only human (non-app) memberships. A request that
   * contains non-human users doesn't return any spaces.
   *
   * <p>Requires [user
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with one of the following [authorization
   * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
   *
   * <p>- `https://www.googleapis.com/auth/chat.memberships.readonly` -
   * `https://www.googleapis.com/auth/chat.memberships`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   FindGroupChatsRequest request =
   *       FindGroupChatsRequest.newBuilder()
   *           .addAllUsers(new ArrayList<String>())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setSpaceView(SpaceView.forNumber(0))
   *           .build();
   *   ApiFuture<Space> future = chatServiceClient.findGroupChatsPagedCallable().futureCall(request);
   *   // Do something.
   *   for (Space element : future.get().iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   */
  public final UnaryCallable<FindGroupChatsRequest, FindGroupChatsPagedResponse>
      findGroupChatsPagedCallable() {
    return stub.findGroupChatsPagedCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that fetches a single unpaged response without automatic pagination. For most use cases, prefer
   * {@code findGroupChats(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link ChatServiceSettings}.
   *
   * <p>Returns all spaces with `spaceType == GROUP_CHAT`, whose human memberships contain exactly
   * the calling user, and the users specified in `FindGroupChatsRequest.users`. Only members that
   * have joined the conversation are supported. For an example, see [Find group
   * chats](https://developers.google.com/workspace/chat/find-group-chats).
   *
   * <p>If the calling user blocks, or is blocked by, some users, and no spaces with the entire
   * specified set of users are found, this method returns spaces that don't include the blocked or
   * blocking users.
   *
   * <p>The specified set of users must contain only human (non-app) memberships. A request that
   * contains non-human users doesn't return any spaces.
   *
   * <p>Requires [user
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with one of the following [authorization
   * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
   *
   * <p>- `https://www.googleapis.com/auth/chat.memberships.readonly` -
   * `https://www.googleapis.com/auth/chat.memberships`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   FindGroupChatsRequest request =
   *       FindGroupChatsRequest.newBuilder()
   *           .addAllUsers(new ArrayList<String>())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setSpaceView(SpaceView.forNumber(0))
   *           .build();
   *   while (true) {
   *     FindGroupChatsResponse response = chatServiceClient.findGroupChatsCallable().call(request);
   *     for (Space element : response.getSpacesList()) {
   *       // doThingsWith(element);
   *     }
   *     String nextPageToken = response.getNextPageToken();
   *     if (!Strings.isNullOrEmpty(nextPageToken)) {
   *       request = request.toBuilder().setPageToken(nextPageToken).build();
   *     } else {
   *       break;
   *     }
   *   }
   * }
   * }</pre>
   */
  public final UnaryCallable<FindGroupChatsRequest, FindGroupChatsResponse>
      findGroupChatsCallable() {
    return stub.findGroupChatsCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Creates a membership for the calling Chat app, a user, or a Google Group. Creating memberships
   * for other Chat apps isn't supported. When creating a membership, if the specified member has
   * their auto-accept policy turned off, then they're invited, and must accept the space invitation
   * before joining. Otherwise, creating a membership adds the member directly to the specified
   * space.
   *
   * <p>Supports the following types of
   * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
   *
   * <p>- [App
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
   * with [administrator approval](https://support.google.com/a?p=chat-app-auth) and the
   * authorization scope: - `https://www.googleapis.com/auth/chat.app.memberships`
   *
   * <p>- [User
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with one of the following authorization scopes: -
   * `https://www.googleapis.com/auth/chat.memberships` -
   * `https://www.googleapis.com/auth/chat.memberships.app` (to add the calling app to the space) -
   * `https://www.googleapis.com/auth/chat.import` (import mode spaces only) - User authentication
   * grants administrator privileges when an administrator account authenticates, `use_admin_access`
   * is `true`, and the following authorization scope is used: -
   * `https://www.googleapis.com/auth/chat.admin.memberships`
   *
   * <p>App authentication is not supported for the following use cases:
   *
   * <p>- Inviting users external to the Workspace organization that owns the space. - Adding a
   * Google Group to a space. - Adding a Chat app to a space.
   *
   * <p>For example usage, see:
   *
   * <p>- [Invite or add a user to a
   * space](https://developers.google.com/workspace/chat/create-members#create-user-membership). -
   * [Invite or add a Google Group to a
   * space](https://developers.google.com/workspace/chat/create-members#create-group-membership). -
   * [Add the Chat app to a
   * space](https://developers.google.com/workspace/chat/create-members#create-membership-calling-api).
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   SpaceName parent = SpaceName.of("[SPACE]");
   *   Membership membership = Membership.newBuilder().build();
   *   Membership response = chatServiceClient.createMembership(parent, membership);
   * }
   * }</pre>
   *
   * @param parent Required. The resource name of the space for which to create the membership.
   *     <p>Format: spaces/{space}
   * @param membership Required. The membership relation to create.
   *     <p>The `memberType` field must contain a user with the `user.name` and `user.type` fields
   *     populated. The server will assign a resource name and overwrite anything specified.
   *     <p>When a Chat app creates a membership relation for a human user, it must use certain
   *     authorization scopes and set specific values for certain fields:
   *     <p>- When [authenticating as a
   *     user](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user), the
   *     `chat.memberships` authorization scope is required.
   *     <p>- When [authenticating as an
   *     app](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app), the
   *     `chat.app.memberships` authorization scope is required.
   *     <p>- Set `user.type` to `HUMAN`, and set `user.name` with format `users/{user}`, where
   *     `{user}` can be the email address for the user. For users in the same Workspace
   *     organization `{user}` can also be the `id` of the
   *     [person](https://developers.google.com/people/api/rest/v1/people) from the People API, or
   *     the `id` for the user in the Directory API. For example, if the People API Person profile
   *     ID for `user{@literal @}example.com` is `123456789`, you can add the user to the space by
   *     setting the `membership.member.name` to `users/user{@literal @}example.com` or
   *     `users/123456789`.
   *     <p>Inviting users external to the Workspace organization that owns the space requires [user
   *     authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user).
   *     <p>When a Chat app creates a membership relation for itself, it must [authenticate as a
   *     user](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user) and
   *     use the `chat.memberships.app` scope, set `user.type` to `BOT`, and set `user.name` to
   *     `users/app`.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final Membership createMembership(@Nullable SpaceName parent, Membership membership) {
    CreateMembershipRequest request =
        CreateMembershipRequest.newBuilder()
            .setParent(parent == null ? null : parent.toString())
            .setMembership(membership)
            .build();
    return createMembership(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Creates a membership for the calling Chat app, a user, or a Google Group. Creating memberships
   * for other Chat apps isn't supported. When creating a membership, if the specified member has
   * their auto-accept policy turned off, then they're invited, and must accept the space invitation
   * before joining. Otherwise, creating a membership adds the member directly to the specified
   * space.
   *
   * <p>Supports the following types of
   * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
   *
   * <p>- [App
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
   * with [administrator approval](https://support.google.com/a?p=chat-app-auth) and the
   * authorization scope: - `https://www.googleapis.com/auth/chat.app.memberships`
   *
   * <p>- [User
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with one of the following authorization scopes: -
   * `https://www.googleapis.com/auth/chat.memberships` -
   * `https://www.googleapis.com/auth/chat.memberships.app` (to add the calling app to the space) -
   * `https://www.googleapis.com/auth/chat.import` (import mode spaces only) - User authentication
   * grants administrator privileges when an administrator account authenticates, `use_admin_access`
   * is `true`, and the following authorization scope is used: -
   * `https://www.googleapis.com/auth/chat.admin.memberships`
   *
   * <p>App authentication is not supported for the following use cases:
   *
   * <p>- Inviting users external to the Workspace organization that owns the space. - Adding a
   * Google Group to a space. - Adding a Chat app to a space.
   *
   * <p>For example usage, see:
   *
   * <p>- [Invite or add a user to a
   * space](https://developers.google.com/workspace/chat/create-members#create-user-membership). -
   * [Invite or add a Google Group to a
   * space](https://developers.google.com/workspace/chat/create-members#create-group-membership). -
   * [Add the Chat app to a
   * space](https://developers.google.com/workspace/chat/create-members#create-membership-calling-api).
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   String parent = SpaceName.of("[SPACE]").toString();
   *   Membership membership = Membership.newBuilder().build();
   *   Membership response = chatServiceClient.createMembership(parent, membership);
   * }
   * }</pre>
   *
   * @param parent Required. The resource name of the space for which to create the membership.
   *     <p>Format: spaces/{space}
   * @param membership Required. The membership relation to create.
   *     <p>The `memberType` field must contain a user with the `user.name` and `user.type` fields
   *     populated. The server will assign a resource name and overwrite anything specified.
   *     <p>When a Chat app creates a membership relation for a human user, it must use certain
   *     authorization scopes and set specific values for certain fields:
   *     <p>- When [authenticating as a
   *     user](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user), the
   *     `chat.memberships` authorization scope is required.
   *     <p>- When [authenticating as an
   *     app](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app), the
   *     `chat.app.memberships` authorization scope is required.
   *     <p>- Set `user.type` to `HUMAN`, and set `user.name` with format `users/{user}`, where
   *     `{user}` can be the email address for the user. For users in the same Workspace
   *     organization `{user}` can also be the `id` of the
   *     [person](https://developers.google.com/people/api/rest/v1/people) from the People API, or
   *     the `id` for the user in the Directory API. For example, if the People API Person profile
   *     ID for `user{@literal @}example.com` is `123456789`, you can add the user to the space by
   *     setting the `membership.member.name` to `users/user{@literal @}example.com` or
   *     `users/123456789`.
   *     <p>Inviting users external to the Workspace organization that owns the space requires [user
   *     authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user).
   *     <p>When a Chat app creates a membership relation for itself, it must [authenticate as a
   *     user](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user) and
   *     use the `chat.memberships.app` scope, set `user.type` to `BOT`, and set `user.name` to
   *     `users/app`.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final Membership createMembership(String parent, Membership membership) {
    CreateMembershipRequest request =
        CreateMembershipRequest.newBuilder().setParent(parent).setMembership(membership).build();
    return createMembership(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Creates a membership for the calling Chat app, a user, or a Google Group. Creating memberships
   * for other Chat apps isn't supported. When creating a membership, if the specified member has
   * their auto-accept policy turned off, then they're invited, and must accept the space invitation
   * before joining. Otherwise, creating a membership adds the member directly to the specified
   * space.
   *
   * <p>Supports the following types of
   * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
   *
   * <p>- [App
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
   * with [administrator approval](https://support.google.com/a?p=chat-app-auth) and the
   * authorization scope: - `https://www.googleapis.com/auth/chat.app.memberships`
   *
   * <p>- [User
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with one of the following authorization scopes: -
   * `https://www.googleapis.com/auth/chat.memberships` -
   * `https://www.googleapis.com/auth/chat.memberships.app` (to add the calling app to the space) -
   * `https://www.googleapis.com/auth/chat.import` (import mode spaces only) - User authentication
   * grants administrator privileges when an administrator account authenticates, `use_admin_access`
   * is `true`, and the following authorization scope is used: -
   * `https://www.googleapis.com/auth/chat.admin.memberships`
   *
   * <p>App authentication is not supported for the following use cases:
   *
   * <p>- Inviting users external to the Workspace organization that owns the space. - Adding a
   * Google Group to a space. - Adding a Chat app to a space.
   *
   * <p>For example usage, see:
   *
   * <p>- [Invite or add a user to a
   * space](https://developers.google.com/workspace/chat/create-members#create-user-membership). -
   * [Invite or add a Google Group to a
   * space](https://developers.google.com/workspace/chat/create-members#create-group-membership). -
   * [Add the Chat app to a
   * space](https://developers.google.com/workspace/chat/create-members#create-membership-calling-api).
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   CreateMembershipRequest request =
   *       CreateMembershipRequest.newBuilder()
   *           .setParent(SpaceName.of("[SPACE]").toString())
   *           .setMembership(Membership.newBuilder().build())
   *           .setUseAdminAccess(true)
   *           .build();
   *   Membership response = chatServiceClient.createMembership(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final Membership createMembership(CreateMembershipRequest request) {
    return createMembershipCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code createMembership(...)} on
   * this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link ChatServiceSettings}.
   *
   * <p>Creates a membership for the calling Chat app, a user, or a Google Group. Creating
   * memberships for other Chat apps isn't supported. When creating a membership, if the specified
   * member has their auto-accept policy turned off, then they're invited, and must accept the space
   * invitation before joining. Otherwise, creating a membership adds the member directly to the
   * specified space.
   *
   * <p>Supports the following types of
   * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
   *
   * <p>- [App
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
   * with [administrator approval](https://support.google.com/a?p=chat-app-auth) and the
   * authorization scope: - `https://www.googleapis.com/auth/chat.app.memberships`
   *
   * <p>- [User
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with one of the following authorization scopes: -
   * `https://www.googleapis.com/auth/chat.memberships` -
   * `https://www.googleapis.com/auth/chat.memberships.app` (to add the calling app to the space) -
   * `https://www.googleapis.com/auth/chat.import` (import mode spaces only) - User authentication
   * grants administrator privileges when an administrator account authenticates, `use_admin_access`
   * is `true`, and the following authorization scope is used: -
   * `https://www.googleapis.com/auth/chat.admin.memberships`
   *
   * <p>App authentication is not supported for the following use cases:
   *
   * <p>- Inviting users external to the Workspace organization that owns the space. - Adding a
   * Google Group to a space. - Adding a Chat app to a space.
   *
   * <p>For example usage, see:
   *
   * <p>- [Invite or add a user to a
   * space](https://developers.google.com/workspace/chat/create-members#create-user-membership). -
   * [Invite or add a Google Group to a
   * space](https://developers.google.com/workspace/chat/create-members#create-group-membership). -
   * [Add the Chat app to a
   * space](https://developers.google.com/workspace/chat/create-members#create-membership-calling-api).
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   CreateMembershipRequest request =
   *       CreateMembershipRequest.newBuilder()
   *           .setParent(SpaceName.of("[SPACE]").toString())
   *           .setMembership(Membership.newBuilder().build())
   *           .setUseAdminAccess(true)
   *           .build();
   *   ApiFuture<Membership> future =
   *       chatServiceClient.createMembershipCallable().futureCall(request);
   *   // Do something.
   *   Membership response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<CreateMembershipRequest, Membership> createMembershipCallable() {
    return stub.createMembershipCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Updates a membership. For an example, see [Update a user's membership in a
   * space](https://developers.google.com/workspace/chat/update-members).
   *
   * <p>Supports the following types of
   * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
   *
   * <p>- [App
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
   * with [administrator approval](https://support.google.com/a?p=chat-app-auth) and the
   * authorization scope: - `https://www.googleapis.com/auth/chat.app.memberships` (only in spaces
   * the app created)
   *
   * <p>- [User
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with one of the following authorization scopes: -
   * `https://www.googleapis.com/auth/chat.memberships` -
   * `https://www.googleapis.com/auth/chat.import` (import mode spaces only) - User authentication
   * grants administrator privileges when an administrator account authenticates, `use_admin_access`
   * is `true`, and the following authorization scope is used: -
   * `https://www.googleapis.com/auth/chat.admin.memberships`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   Membership membership = Membership.newBuilder().build();
   *   FieldMask updateMask = FieldMask.newBuilder().build();
   *   Membership response = chatServiceClient.updateMembership(membership, updateMask);
   * }
   * }</pre>
   *
   * @param membership Required. The membership to update. Only fields specified by `update_mask`
   *     are updated.
   * @param updateMask Required. The field paths to update. Separate multiple values with commas or
   *     use `&#42;` to update all field paths.
   *     <p>Currently supported field paths:
   *     <p>- `role`
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final Membership updateMembership(Membership membership, FieldMask updateMask) {
    UpdateMembershipRequest request =
        UpdateMembershipRequest.newBuilder()
            .setMembership(membership)
            .setUpdateMask(updateMask)
            .build();
    return updateMembership(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Updates a membership. For an example, see [Update a user's membership in a
   * space](https://developers.google.com/workspace/chat/update-members).
   *
   * <p>Supports the following types of
   * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
   *
   * <p>- [App
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
   * with [administrator approval](https://support.google.com/a?p=chat-app-auth) and the
   * authorization scope: - `https://www.googleapis.com/auth/chat.app.memberships` (only in spaces
   * the app created)
   *
   * <p>- [User
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with one of the following authorization scopes: -
   * `https://www.googleapis.com/auth/chat.memberships` -
   * `https://www.googleapis.com/auth/chat.import` (import mode spaces only) - User authentication
   * grants administrator privileges when an administrator account authenticates, `use_admin_access`
   * is `true`, and the following authorization scope is used: -
   * `https://www.googleapis.com/auth/chat.admin.memberships`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   UpdateMembershipRequest request =
   *       UpdateMembershipRequest.newBuilder()
   *           .setMembership(Membership.newBuilder().build())
   *           .setUpdateMask(FieldMask.newBuilder().build())
   *           .setUseAdminAccess(true)
   *           .build();
   *   Membership response = chatServiceClient.updateMembership(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final Membership updateMembership(UpdateMembershipRequest request) {
    return updateMembershipCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code updateMembership(...)} on
   * this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link ChatServiceSettings}.
   *
   * <p>Updates a membership. For an example, see [Update a user's membership in a
   * space](https://developers.google.com/workspace/chat/update-members).
   *
   * <p>Supports the following types of
   * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
   *
   * <p>- [App
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
   * with [administrator approval](https://support.google.com/a?p=chat-app-auth) and the
   * authorization scope: - `https://www.googleapis.com/auth/chat.app.memberships` (only in spaces
   * the app created)
   *
   * <p>- [User
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with one of the following authorization scopes: -
   * `https://www.googleapis.com/auth/chat.memberships` -
   * `https://www.googleapis.com/auth/chat.import` (import mode spaces only) - User authentication
   * grants administrator privileges when an administrator account authenticates, `use_admin_access`
   * is `true`, and the following authorization scope is used: -
   * `https://www.googleapis.com/auth/chat.admin.memberships`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   UpdateMembershipRequest request =
   *       UpdateMembershipRequest.newBuilder()
   *           .setMembership(Membership.newBuilder().build())
   *           .setUpdateMask(FieldMask.newBuilder().build())
   *           .setUseAdminAccess(true)
   *           .build();
   *   ApiFuture<Membership> future =
   *       chatServiceClient.updateMembershipCallable().futureCall(request);
   *   // Do something.
   *   Membership response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<UpdateMembershipRequest, Membership> updateMembershipCallable() {
    return stub.updateMembershipCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Deletes a membership. For an example, see [Remove a user or a Google Chat app from a
   * space](https://developers.google.com/workspace/chat/delete-members).
   *
   * <p>Supports the following types of
   * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
   *
   * <p>- [App
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
   * with [administrator approval](https://support.google.com/a?p=chat-app-auth) and the
   * authorization scope: - `https://www.googleapis.com/auth/chat.app.memberships`
   *
   * <p>- [User
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with one of the following authorization scopes: -
   * `https://www.googleapis.com/auth/chat.memberships` -
   * `https://www.googleapis.com/auth/chat.memberships.app` (to remove the calling app from the
   * space) - `https://www.googleapis.com/auth/chat.import` (import mode spaces only) - User
   * authentication grants administrator privileges when an administrator account authenticates,
   * `use_admin_access` is `true`, and the following authorization scope is used: -
   * `https://www.googleapis.com/auth/chat.admin.memberships`
   *
   * <p>App authentication is not supported for the following use cases:
   *
   * <p>- Removing a Google Group from a space. - Removing a Chat app from a space.
   *
   * <p>To delete memberships for space managers, the requester must be a space manager. If you're
   * using [app
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
   * the Chat app must be the space creator.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   MembershipName name = MembershipName.of("[SPACE]", "[MEMBER]");
   *   Membership response = chatServiceClient.deleteMembership(name);
   * }
   * }</pre>
   *
   * @param name Required. Resource name of the membership to delete. Chat apps can delete human
   *     users' or their own memberships. Chat apps can't delete other apps' memberships.
   *     <p>When deleting a human membership, requires the `chat.memberships` scope with [user
   *     authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   *     or the `chat.memberships.app` scope with [app
   *     authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
   *     and the `spaces/{space}/members/{member}` format. You can use the email as an alias for
   *     `{member}`. For example, `spaces/{space}/members/example{@literal @}gmail.com` where
   *     `example{@literal @}gmail.com` is the email of the Google Chat user.
   *     <p>When deleting an app membership, requires the `chat.memberships.app` scope and
   *     `spaces/{space}/members/app` format.
   *     <p>Format: `spaces/{space}/members/{member}` or `spaces/{space}/members/app`.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final Membership deleteMembership(@Nullable MembershipName name) {
    DeleteMembershipRequest request =
        DeleteMembershipRequest.newBuilder().setName(name == null ? null : name.toString()).build();
    return deleteMembership(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Deletes a membership. For an example, see [Remove a user or a Google Chat app from a
   * space](https://developers.google.com/workspace/chat/delete-members).
   *
   * <p>Supports the following types of
   * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
   *
   * <p>- [App
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
   * with [administrator approval](https://support.google.com/a?p=chat-app-auth) and the
   * authorization scope: - `https://www.googleapis.com/auth/chat.app.memberships`
   *
   * <p>- [User
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with one of the following authorization scopes: -
   * `https://www.googleapis.com/auth/chat.memberships` -
   * `https://www.googleapis.com/auth/chat.memberships.app` (to remove the calling app from the
   * space) - `https://www.googleapis.com/auth/chat.import` (import mode spaces only) - User
   * authentication grants administrator privileges when an administrator account authenticates,
   * `use_admin_access` is `true`, and the following authorization scope is used: -
   * `https://www.googleapis.com/auth/chat.admin.memberships`
   *
   * <p>App authentication is not supported for the following use cases:
   *
   * <p>- Removing a Google Group from a space. - Removing a Chat app from a space.
   *
   * <p>To delete memberships for space managers, the requester must be a space manager. If you're
   * using [app
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
   * the Chat app must be the space creator.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   String name = MembershipName.of("[SPACE]", "[MEMBER]").toString();
   *   Membership response = chatServiceClient.deleteMembership(name);
   * }
   * }</pre>
   *
   * @param name Required. Resource name of the membership to delete. Chat apps can delete human
   *     users' or their own memberships. Chat apps can't delete other apps' memberships.
   *     <p>When deleting a human membership, requires the `chat.memberships` scope with [user
   *     authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   *     or the `chat.memberships.app` scope with [app
   *     authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
   *     and the `spaces/{space}/members/{member}` format. You can use the email as an alias for
   *     `{member}`. For example, `spaces/{space}/members/example{@literal @}gmail.com` where
   *     `example{@literal @}gmail.com` is the email of the Google Chat user.
   *     <p>When deleting an app membership, requires the `chat.memberships.app` scope and
   *     `spaces/{space}/members/app` format.
   *     <p>Format: `spaces/{space}/members/{member}` or `spaces/{space}/members/app`.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final Membership deleteMembership(String name) {
    DeleteMembershipRequest request = DeleteMembershipRequest.newBuilder().setName(name).build();
    return deleteMembership(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Deletes a membership. For an example, see [Remove a user or a Google Chat app from a
   * space](https://developers.google.com/workspace/chat/delete-members).
   *
   * <p>Supports the following types of
   * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
   *
   * <p>- [App
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
   * with [administrator approval](https://support.google.com/a?p=chat-app-auth) and the
   * authorization scope: - `https://www.googleapis.com/auth/chat.app.memberships`
   *
   * <p>- [User
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with one of the following authorization scopes: -
   * `https://www.googleapis.com/auth/chat.memberships` -
   * `https://www.googleapis.com/auth/chat.memberships.app` (to remove the calling app from the
   * space) - `https://www.googleapis.com/auth/chat.import` (import mode spaces only) - User
   * authentication grants administrator privileges when an administrator account authenticates,
   * `use_admin_access` is `true`, and the following authorization scope is used: -
   * `https://www.googleapis.com/auth/chat.admin.memberships`
   *
   * <p>App authentication is not supported for the following use cases:
   *
   * <p>- Removing a Google Group from a space. - Removing a Chat app from a space.
   *
   * <p>To delete memberships for space managers, the requester must be a space manager. If you're
   * using [app
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
   * the Chat app must be the space creator.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   DeleteMembershipRequest request =
   *       DeleteMembershipRequest.newBuilder()
   *           .setName(MembershipName.of("[SPACE]", "[MEMBER]").toString())
   *           .setUseAdminAccess(true)
   *           .build();
   *   Membership response = chatServiceClient.deleteMembership(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final Membership deleteMembership(DeleteMembershipRequest request) {
    return deleteMembershipCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code deleteMembership(...)} on
   * this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link ChatServiceSettings}.
   *
   * <p>Deletes a membership. For an example, see [Remove a user or a Google Chat app from a
   * space](https://developers.google.com/workspace/chat/delete-members).
   *
   * <p>Supports the following types of
   * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
   *
   * <p>- [App
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
   * with [administrator approval](https://support.google.com/a?p=chat-app-auth) and the
   * authorization scope: - `https://www.googleapis.com/auth/chat.app.memberships`
   *
   * <p>- [User
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with one of the following authorization scopes: -
   * `https://www.googleapis.com/auth/chat.memberships` -
   * `https://www.googleapis.com/auth/chat.memberships.app` (to remove the calling app from the
   * space) - `https://www.googleapis.com/auth/chat.import` (import mode spaces only) - User
   * authentication grants administrator privileges when an administrator account authenticates,
   * `use_admin_access` is `true`, and the following authorization scope is used: -
   * `https://www.googleapis.com/auth/chat.admin.memberships`
   *
   * <p>App authentication is not supported for the following use cases:
   *
   * <p>- Removing a Google Group from a space. - Removing a Chat app from a space.
   *
   * <p>To delete memberships for space managers, the requester must be a space manager. If you're
   * using [app
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
   * the Chat app must be the space creator.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   DeleteMembershipRequest request =
   *       DeleteMembershipRequest.newBuilder()
   *           .setName(MembershipName.of("[SPACE]", "[MEMBER]").toString())
   *           .setUseAdminAccess(true)
   *           .build();
   *   ApiFuture<Membership> future =
   *       chatServiceClient.deleteMembershipCallable().futureCall(request);
   *   // Do something.
   *   Membership response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<DeleteMembershipRequest, Membership> deleteMembershipCallable() {
    return stub.deleteMembershipCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Creates a reaction and adds it to a message. For an example, see [Add a reaction to a
   * message](https://developers.google.com/workspace/chat/create-reactions).
   *
   * <p>Requires [user
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with one of the following [authorization
   * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
   *
   * <p>- `https://www.googleapis.com/auth/chat.messages.reactions.create` -
   * `https://www.googleapis.com/auth/chat.messages.reactions` -
   * `https://www.googleapis.com/auth/chat.messages` - `https://www.googleapis.com/auth/chat.import`
   * (import mode spaces only)
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   MessageName parent = MessageName.of("[SPACE]", "[MESSAGE]");
   *   Reaction reaction = Reaction.newBuilder().build();
   *   Reaction response = chatServiceClient.createReaction(parent, reaction);
   * }
   * }</pre>
   *
   * @param parent Required. The message where the reaction is created.
   *     <p>Format: `spaces/{space}/messages/{message}`
   * @param reaction Required. The reaction to create.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final Reaction createReaction(@Nullable MessageName parent, Reaction reaction) {
    CreateReactionRequest request =
        CreateReactionRequest.newBuilder()
            .setParent(parent == null ? null : parent.toString())
            .setReaction(reaction)
            .build();
    return createReaction(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Creates a reaction and adds it to a message. For an example, see [Add a reaction to a
   * message](https://developers.google.com/workspace/chat/create-reactions).
   *
   * <p>Requires [user
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with one of the following [authorization
   * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
   *
   * <p>- `https://www.googleapis.com/auth/chat.messages.reactions.create` -
   * `https://www.googleapis.com/auth/chat.messages.reactions` -
   * `https://www.googleapis.com/auth/chat.messages` - `https://www.googleapis.com/auth/chat.import`
   * (import mode spaces only)
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   String parent = MessageName.of("[SPACE]", "[MESSAGE]").toString();
   *   Reaction reaction = Reaction.newBuilder().build();
   *   Reaction response = chatServiceClient.createReaction(parent, reaction);
   * }
   * }</pre>
   *
   * @param parent Required. The message where the reaction is created.
   *     <p>Format: `spaces/{space}/messages/{message}`
   * @param reaction Required. The reaction to create.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final Reaction createReaction(String parent, Reaction reaction) {
    CreateReactionRequest request =
        CreateReactionRequest.newBuilder().setParent(parent).setReaction(reaction).build();
    return createReaction(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Creates a reaction and adds it to a message. For an example, see [Add a reaction to a
   * message](https://developers.google.com/workspace/chat/create-reactions).
   *
   * <p>Requires [user
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with one of the following [authorization
   * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
   *
   * <p>- `https://www.googleapis.com/auth/chat.messages.reactions.create` -
   * `https://www.googleapis.com/auth/chat.messages.reactions` -
   * `https://www.googleapis.com/auth/chat.messages` - `https://www.googleapis.com/auth/chat.import`
   * (import mode spaces only)
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   CreateReactionRequest request =
   *       CreateReactionRequest.newBuilder()
   *           .setParent(MessageName.of("[SPACE]", "[MESSAGE]").toString())
   *           .setReaction(Reaction.newBuilder().build())
   *           .build();
   *   Reaction response = chatServiceClient.createReaction(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final Reaction createReaction(CreateReactionRequest request) {
    return createReactionCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code createReaction(...)} on this
   * client and configure <a href="https://docs.cloud.google.com/java/docs/client-retries">retries
   * or timeouts</a> through {@link ChatServiceSettings}.
   *
   * <p>Creates a reaction and adds it to a message. For an example, see [Add a reaction to a
   * message](https://developers.google.com/workspace/chat/create-reactions).
   *
   * <p>Requires [user
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with one of the following [authorization
   * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
   *
   * <p>- `https://www.googleapis.com/auth/chat.messages.reactions.create` -
   * `https://www.googleapis.com/auth/chat.messages.reactions` -
   * `https://www.googleapis.com/auth/chat.messages` - `https://www.googleapis.com/auth/chat.import`
   * (import mode spaces only)
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   CreateReactionRequest request =
   *       CreateReactionRequest.newBuilder()
   *           .setParent(MessageName.of("[SPACE]", "[MESSAGE]").toString())
   *           .setReaction(Reaction.newBuilder().build())
   *           .build();
   *   ApiFuture<Reaction> future = chatServiceClient.createReactionCallable().futureCall(request);
   *   // Do something.
   *   Reaction response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<CreateReactionRequest, Reaction> createReactionCallable() {
    return stub.createReactionCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists reactions to a message. For an example, see [List reactions for a
   * message](https://developers.google.com/workspace/chat/list-reactions).
   *
   * <p>Requires [user
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with one of the following [authorization
   * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
   *
   * <p>- `https://www.googleapis.com/auth/chat.messages.reactions.readonly` -
   * `https://www.googleapis.com/auth/chat.messages.reactions` -
   * `https://www.googleapis.com/auth/chat.messages.readonly` -
   * `https://www.googleapis.com/auth/chat.messages`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   MessageName parent = MessageName.of("[SPACE]", "[MESSAGE]");
   *   for (Reaction element : chatServiceClient.listReactions(parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. The message users reacted to.
   *     <p>Format: `spaces/{space}/messages/{message}`
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListReactionsPagedResponse listReactions(@Nullable MessageName parent) {
    ListReactionsRequest request =
        ListReactionsRequest.newBuilder()
            .setParent(parent == null ? null : parent.toString())
            .build();
    return listReactions(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists reactions to a message. For an example, see [List reactions for a
   * message](https://developers.google.com/workspace/chat/list-reactions).
   *
   * <p>Requires [user
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with one of the following [authorization
   * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
   *
   * <p>- `https://www.googleapis.com/auth/chat.messages.reactions.readonly` -
   * `https://www.googleapis.com/auth/chat.messages.reactions` -
   * `https://www.googleapis.com/auth/chat.messages.readonly` -
   * `https://www.googleapis.com/auth/chat.messages`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   String parent = MessageName.of("[SPACE]", "[MESSAGE]").toString();
   *   for (Reaction element : chatServiceClient.listReactions(parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. The message users reacted to.
   *     <p>Format: `spaces/{space}/messages/{message}`
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListReactionsPagedResponse listReactions(String parent) {
    ListReactionsRequest request = ListReactionsRequest.newBuilder().setParent(parent).build();
    return listReactions(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists reactions to a message. For an example, see [List reactions for a
   * message](https://developers.google.com/workspace/chat/list-reactions).
   *
   * <p>Requires [user
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with one of the following [authorization
   * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
   *
   * <p>- `https://www.googleapis.com/auth/chat.messages.reactions.readonly` -
   * `https://www.googleapis.com/auth/chat.messages.reactions` -
   * `https://www.googleapis.com/auth/chat.messages.readonly` -
   * `https://www.googleapis.com/auth/chat.messages`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   ListReactionsRequest request =
   *       ListReactionsRequest.newBuilder()
   *           .setParent(MessageName.of("[SPACE]", "[MESSAGE]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .build();
   *   for (Reaction element : chatServiceClient.listReactions(request).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListReactionsPagedResponse listReactions(ListReactionsRequest request) {
    return listReactionsPagedCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists reactions to a message. For an example, see [List reactions for a
   * message](https://developers.google.com/workspace/chat/list-reactions).
   *
   * <p>Requires [user
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with one of the following [authorization
   * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
   *
   * <p>- `https://www.googleapis.com/auth/chat.messages.reactions.readonly` -
   * `https://www.googleapis.com/auth/chat.messages.reactions` -
   * `https://www.googleapis.com/auth/chat.messages.readonly` -
   * `https://www.googleapis.com/auth/chat.messages`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   ListReactionsRequest request =
   *       ListReactionsRequest.newBuilder()
   *           .setParent(MessageName.of("[SPACE]", "[MESSAGE]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .build();
   *   ApiFuture<Reaction> future =
   *       chatServiceClient.listReactionsPagedCallable().futureCall(request);
   *   // Do something.
   *   for (Reaction element : future.get().iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   */
  public final UnaryCallable<ListReactionsRequest, ListReactionsPagedResponse>
      listReactionsPagedCallable() {
    return stub.listReactionsPagedCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that fetches a single unpaged response without automatic pagination. For most use cases, prefer
   * {@code listReactions(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link ChatServiceSettings}.
   *
   * <p>Lists reactions to a message. For an example, see [List reactions for a
   * message](https://developers.google.com/workspace/chat/list-reactions).
   *
   * <p>Requires [user
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with one of the following [authorization
   * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
   *
   * <p>- `https://www.googleapis.com/auth/chat.messages.reactions.readonly` -
   * `https://www.googleapis.com/auth/chat.messages.reactions` -
   * `https://www.googleapis.com/auth/chat.messages.readonly` -
   * `https://www.googleapis.com/auth/chat.messages`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   ListReactionsRequest request =
   *       ListReactionsRequest.newBuilder()
   *           .setParent(MessageName.of("[SPACE]", "[MESSAGE]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .build();
   *   while (true) {
   *     ListReactionsResponse response = chatServiceClient.listReactionsCallable().call(request);
   *     for (Reaction element : response.getReactionsList()) {
   *       // doThingsWith(element);
   *     }
   *     String nextPageToken = response.getNextPageToken();
   *     if (!Strings.isNullOrEmpty(nextPageToken)) {
   *       request = request.toBuilder().setPageToken(nextPageToken).build();
   *     } else {
   *       break;
   *     }
   *   }
   * }
   * }</pre>
   */
  public final UnaryCallable<ListReactionsRequest, ListReactionsResponse> listReactionsCallable() {
    return stub.listReactionsCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Deletes a reaction to a message. For an example, see [Delete a
   * reaction](https://developers.google.com/workspace/chat/delete-reactions).
   *
   * <p>Requires [user
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with one of the following [authorization
   * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
   *
   * <p>- `https://www.googleapis.com/auth/chat.messages.reactions` -
   * `https://www.googleapis.com/auth/chat.messages` - `https://www.googleapis.com/auth/chat.import`
   * (import mode spaces only)
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   ReactionName name = ReactionName.of("[SPACE]", "[MESSAGE]", "[REACTION]");
   *   chatServiceClient.deleteReaction(name);
   * }
   * }</pre>
   *
   * @param name Required. Name of the reaction to delete.
   *     <p>Format: `spaces/{space}/messages/{message}/reactions/{reaction}`
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final void deleteReaction(@Nullable ReactionName name) {
    DeleteReactionRequest request =
        DeleteReactionRequest.newBuilder().setName(name == null ? null : name.toString()).build();
    deleteReaction(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Deletes a reaction to a message. For an example, see [Delete a
   * reaction](https://developers.google.com/workspace/chat/delete-reactions).
   *
   * <p>Requires [user
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with one of the following [authorization
   * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
   *
   * <p>- `https://www.googleapis.com/auth/chat.messages.reactions` -
   * `https://www.googleapis.com/auth/chat.messages` - `https://www.googleapis.com/auth/chat.import`
   * (import mode spaces only)
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   String name = ReactionName.of("[SPACE]", "[MESSAGE]", "[REACTION]").toString();
   *   chatServiceClient.deleteReaction(name);
   * }
   * }</pre>
   *
   * @param name Required. Name of the reaction to delete.
   *     <p>Format: `spaces/{space}/messages/{message}/reactions/{reaction}`
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final void deleteReaction(String name) {
    DeleteReactionRequest request = DeleteReactionRequest.newBuilder().setName(name).build();
    deleteReaction(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Deletes a reaction to a message. For an example, see [Delete a
   * reaction](https://developers.google.com/workspace/chat/delete-reactions).
   *
   * <p>Requires [user
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with one of the following [authorization
   * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
   *
   * <p>- `https://www.googleapis.com/auth/chat.messages.reactions` -
   * `https://www.googleapis.com/auth/chat.messages` - `https://www.googleapis.com/auth/chat.import`
   * (import mode spaces only)
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   DeleteReactionRequest request =
   *       DeleteReactionRequest.newBuilder()
   *           .setName(ReactionName.of("[SPACE]", "[MESSAGE]", "[REACTION]").toString())
   *           .build();
   *   chatServiceClient.deleteReaction(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final void deleteReaction(DeleteReactionRequest request) {
    deleteReactionCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code deleteReaction(...)} on this
   * client and configure <a href="https://docs.cloud.google.com/java/docs/client-retries">retries
   * or timeouts</a> through {@link ChatServiceSettings}.
   *
   * <p>Deletes a reaction to a message. For an example, see [Delete a
   * reaction](https://developers.google.com/workspace/chat/delete-reactions).
   *
   * <p>Requires [user
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with one of the following [authorization
   * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
   *
   * <p>- `https://www.googleapis.com/auth/chat.messages.reactions` -
   * `https://www.googleapis.com/auth/chat.messages` - `https://www.googleapis.com/auth/chat.import`
   * (import mode spaces only)
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   DeleteReactionRequest request =
   *       DeleteReactionRequest.newBuilder()
   *           .setName(ReactionName.of("[SPACE]", "[MESSAGE]", "[REACTION]").toString())
   *           .build();
   *   ApiFuture<Empty> future = chatServiceClient.deleteReactionCallable().futureCall(request);
   *   // Do something.
   *   future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<DeleteReactionRequest, Empty> deleteReactionCallable() {
    return stub.deleteReactionCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists message pins in a space. Users can pin important messages in spaces for easy access. For
   * more information, see [Pin or unpin a conversation in Google
   * Chat](https://support.google.com/chat/answer/15622437).
   *
   * <p>Requires [user
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with one of the following [authorization
   * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
   *
   * <p>- `https://www.googleapis.com/auth/chat.spaces.pins.readonly` -
   * `https://www.googleapis.com/auth/chat.spaces.pins` -
   * `https://www.googleapis.com/auth/chat.spaces.readonly` -
   * `https://www.googleapis.com/auth/chat.spaces`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   SpaceName parent = SpaceName.of("[SPACE]");
   *   for (MessagePin element : chatServiceClient.listMessagePins(parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. The parent space which owns the collection of pinned items Format:
   *     `spaces/{space}`
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListMessagePinsPagedResponse listMessagePins(@Nullable SpaceName parent) {
    ListMessagePinsRequest request =
        ListMessagePinsRequest.newBuilder()
            .setParent(parent == null ? null : parent.toString())
            .build();
    return listMessagePins(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists message pins in a space. Users can pin important messages in spaces for easy access. For
   * more information, see [Pin or unpin a conversation in Google
   * Chat](https://support.google.com/chat/answer/15622437).
   *
   * <p>Requires [user
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with one of the following [authorization
   * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
   *
   * <p>- `https://www.googleapis.com/auth/chat.spaces.pins.readonly` -
   * `https://www.googleapis.com/auth/chat.spaces.pins` -
   * `https://www.googleapis.com/auth/chat.spaces.readonly` -
   * `https://www.googleapis.com/auth/chat.spaces`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   String parent = SpaceName.of("[SPACE]").toString();
   *   for (MessagePin element : chatServiceClient.listMessagePins(parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. The parent space which owns the collection of pinned items Format:
   *     `spaces/{space}`
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListMessagePinsPagedResponse listMessagePins(String parent) {
    ListMessagePinsRequest request = ListMessagePinsRequest.newBuilder().setParent(parent).build();
    return listMessagePins(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists message pins in a space. Users can pin important messages in spaces for easy access. For
   * more information, see [Pin or unpin a conversation in Google
   * Chat](https://support.google.com/chat/answer/15622437).
   *
   * <p>Requires [user
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with one of the following [authorization
   * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
   *
   * <p>- `https://www.googleapis.com/auth/chat.spaces.pins.readonly` -
   * `https://www.googleapis.com/auth/chat.spaces.pins` -
   * `https://www.googleapis.com/auth/chat.spaces.readonly` -
   * `https://www.googleapis.com/auth/chat.spaces`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   ListMessagePinsRequest request =
   *       ListMessagePinsRequest.newBuilder()
   *           .setParent(SpaceName.of("[SPACE]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .build();
   *   for (MessagePin element : chatServiceClient.listMessagePins(request).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListMessagePinsPagedResponse listMessagePins(ListMessagePinsRequest request) {
    return listMessagePinsPagedCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists message pins in a space. Users can pin important messages in spaces for easy access. For
   * more information, see [Pin or unpin a conversation in Google
   * Chat](https://support.google.com/chat/answer/15622437).
   *
   * <p>Requires [user
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with one of the following [authorization
   * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
   *
   * <p>- `https://www.googleapis.com/auth/chat.spaces.pins.readonly` -
   * `https://www.googleapis.com/auth/chat.spaces.pins` -
   * `https://www.googleapis.com/auth/chat.spaces.readonly` -
   * `https://www.googleapis.com/auth/chat.spaces`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   ListMessagePinsRequest request =
   *       ListMessagePinsRequest.newBuilder()
   *           .setParent(SpaceName.of("[SPACE]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .build();
   *   ApiFuture<MessagePin> future =
   *       chatServiceClient.listMessagePinsPagedCallable().futureCall(request);
   *   // Do something.
   *   for (MessagePin element : future.get().iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   */
  public final UnaryCallable<ListMessagePinsRequest, ListMessagePinsPagedResponse>
      listMessagePinsPagedCallable() {
    return stub.listMessagePinsPagedCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that fetches a single unpaged response without automatic pagination. For most use cases, prefer
   * {@code listMessagePins(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link ChatServiceSettings}.
   *
   * <p>Lists message pins in a space. Users can pin important messages in spaces for easy access.
   * For more information, see [Pin or unpin a conversation in Google
   * Chat](https://support.google.com/chat/answer/15622437).
   *
   * <p>Requires [user
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with one of the following [authorization
   * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
   *
   * <p>- `https://www.googleapis.com/auth/chat.spaces.pins.readonly` -
   * `https://www.googleapis.com/auth/chat.spaces.pins` -
   * `https://www.googleapis.com/auth/chat.spaces.readonly` -
   * `https://www.googleapis.com/auth/chat.spaces`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   ListMessagePinsRequest request =
   *       ListMessagePinsRequest.newBuilder()
   *           .setParent(SpaceName.of("[SPACE]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .build();
   *   while (true) {
   *     ListMessagePinsResponse response =
   *         chatServiceClient.listMessagePinsCallable().call(request);
   *     for (MessagePin element : response.getMessagePinsList()) {
   *       // doThingsWith(element);
   *     }
   *     String nextPageToken = response.getNextPageToken();
   *     if (!Strings.isNullOrEmpty(nextPageToken)) {
   *       request = request.toBuilder().setPageToken(nextPageToken).build();
   *     } else {
   *       break;
   *     }
   *   }
   * }
   * }</pre>
   */
  public final UnaryCallable<ListMessagePinsRequest, ListMessagePinsResponse>
      listMessagePinsCallable() {
    return stub.listMessagePinsCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Creates a message pin.
   *
   * <p>Requires [user
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with one of the following [authorization
   * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
   *
   * <p>- `https://www.googleapis.com/auth/chat.spaces.pins` -
   * `https://www.googleapis.com/auth/chat.spaces`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   SpaceName parent = SpaceName.of("[SPACE]");
   *   MessagePin messagePin = MessagePin.newBuilder().build();
   *   MessagePin response = chatServiceClient.createMessagePin(parent, messagePin);
   * }
   * }</pre>
   *
   * @param parent Required. The parent space in which to create the message pin. Format:
   *     spaces/{space}
   * @param messagePin Required. The MessagePin to create.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final MessagePin createMessagePin(@Nullable SpaceName parent, MessagePin messagePin) {
    CreateMessagePinRequest request =
        CreateMessagePinRequest.newBuilder()
            .setParent(parent == null ? null : parent.toString())
            .setMessagePin(messagePin)
            .build();
    return createMessagePin(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Creates a message pin.
   *
   * <p>Requires [user
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with one of the following [authorization
   * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
   *
   * <p>- `https://www.googleapis.com/auth/chat.spaces.pins` -
   * `https://www.googleapis.com/auth/chat.spaces`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   String parent = SpaceName.of("[SPACE]").toString();
   *   MessagePin messagePin = MessagePin.newBuilder().build();
   *   MessagePin response = chatServiceClient.createMessagePin(parent, messagePin);
   * }
   * }</pre>
   *
   * @param parent Required. The parent space in which to create the message pin. Format:
   *     spaces/{space}
   * @param messagePin Required. The MessagePin to create.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final MessagePin createMessagePin(String parent, MessagePin messagePin) {
    CreateMessagePinRequest request =
        CreateMessagePinRequest.newBuilder().setParent(parent).setMessagePin(messagePin).build();
    return createMessagePin(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Creates a message pin.
   *
   * <p>Requires [user
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with one of the following [authorization
   * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
   *
   * <p>- `https://www.googleapis.com/auth/chat.spaces.pins` -
   * `https://www.googleapis.com/auth/chat.spaces`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   CreateMessagePinRequest request =
   *       CreateMessagePinRequest.newBuilder()
   *           .setParent(SpaceName.of("[SPACE]").toString())
   *           .setMessagePin(MessagePin.newBuilder().build())
   *           .build();
   *   MessagePin response = chatServiceClient.createMessagePin(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final MessagePin createMessagePin(CreateMessagePinRequest request) {
    return createMessagePinCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code createMessagePin(...)} on
   * this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link ChatServiceSettings}.
   *
   * <p>Creates a message pin.
   *
   * <p>Requires [user
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with one of the following [authorization
   * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
   *
   * <p>- `https://www.googleapis.com/auth/chat.spaces.pins` -
   * `https://www.googleapis.com/auth/chat.spaces`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   CreateMessagePinRequest request =
   *       CreateMessagePinRequest.newBuilder()
   *           .setParent(SpaceName.of("[SPACE]").toString())
   *           .setMessagePin(MessagePin.newBuilder().build())
   *           .build();
   *   ApiFuture<MessagePin> future =
   *       chatServiceClient.createMessagePinCallable().futureCall(request);
   *   // Do something.
   *   MessagePin response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<CreateMessagePinRequest, MessagePin> createMessagePinCallable() {
    return stub.createMessagePinCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Deletes a message pin.
   *
   * <p>Requires [user
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with one of the following [authorization
   * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
   *
   * <p>- `https://www.googleapis.com/auth/chat.spaces.pins` -
   * `https://www.googleapis.com/auth/chat.spaces`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   MessagePinName name = MessagePinName.of("[SPACE]", "[MESSAGE_PIN]");
   *   chatServiceClient.deleteMessagePin(name);
   * }
   * }</pre>
   *
   * @param name Required. The resource name of the message pin to remove. Format:
   *     spaces/{space}/messagePins/{message_pin}
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final void deleteMessagePin(@Nullable MessagePinName name) {
    DeleteMessagePinRequest request =
        DeleteMessagePinRequest.newBuilder().setName(name == null ? null : name.toString()).build();
    deleteMessagePin(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Deletes a message pin.
   *
   * <p>Requires [user
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with one of the following [authorization
   * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
   *
   * <p>- `https://www.googleapis.com/auth/chat.spaces.pins` -
   * `https://www.googleapis.com/auth/chat.spaces`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   String name = MessagePinName.of("[SPACE]", "[MESSAGE_PIN]").toString();
   *   chatServiceClient.deleteMessagePin(name);
   * }
   * }</pre>
   *
   * @param name Required. The resource name of the message pin to remove. Format:
   *     spaces/{space}/messagePins/{message_pin}
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final void deleteMessagePin(String name) {
    DeleteMessagePinRequest request = DeleteMessagePinRequest.newBuilder().setName(name).build();
    deleteMessagePin(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Deletes a message pin.
   *
   * <p>Requires [user
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with one of the following [authorization
   * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
   *
   * <p>- `https://www.googleapis.com/auth/chat.spaces.pins` -
   * `https://www.googleapis.com/auth/chat.spaces`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   DeleteMessagePinRequest request =
   *       DeleteMessagePinRequest.newBuilder()
   *           .setName(MessagePinName.of("[SPACE]", "[MESSAGE_PIN]").toString())
   *           .build();
   *   chatServiceClient.deleteMessagePin(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final void deleteMessagePin(DeleteMessagePinRequest request) {
    deleteMessagePinCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code deleteMessagePin(...)} on
   * this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link ChatServiceSettings}.
   *
   * <p>Deletes a message pin.
   *
   * <p>Requires [user
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with one of the following [authorization
   * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
   *
   * <p>- `https://www.googleapis.com/auth/chat.spaces.pins` -
   * `https://www.googleapis.com/auth/chat.spaces`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   DeleteMessagePinRequest request =
   *       DeleteMessagePinRequest.newBuilder()
   *           .setName(MessagePinName.of("[SPACE]", "[MESSAGE_PIN]").toString())
   *           .build();
   *   ApiFuture<Empty> future = chatServiceClient.deleteMessagePinCallable().futureCall(request);
   *   // Do something.
   *   future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<DeleteMessagePinRequest, Empty> deleteMessagePinCallable() {
    return stub.deleteMessagePinCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Creates a custom emoji.
   *
   * <p>Custom emojis are only available for Google Workspace accounts, and the administrator must
   * turn custom emojis on for the organization. For more information, see [Learn about custom
   * emojis in Google Chat](https://support.google.com/chat/answer/12800149) and [Manage custom
   * emoji permissions](https://support.google.com/a/answer/12850085).
   *
   * <p>Requires [user
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with the [authorization
   * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
   *
   * <p>- `https://www.googleapis.com/auth/chat.customemojis`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   CustomEmoji customEmoji = CustomEmoji.newBuilder().build();
   *   CustomEmoji response = chatServiceClient.createCustomEmoji(customEmoji);
   * }
   * }</pre>
   *
   * @param customEmoji Required. The custom emoji to create.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final CustomEmoji createCustomEmoji(CustomEmoji customEmoji) {
    CreateCustomEmojiRequest request =
        CreateCustomEmojiRequest.newBuilder().setCustomEmoji(customEmoji).build();
    return createCustomEmoji(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Creates a custom emoji.
   *
   * <p>Custom emojis are only available for Google Workspace accounts, and the administrator must
   * turn custom emojis on for the organization. For more information, see [Learn about custom
   * emojis in Google Chat](https://support.google.com/chat/answer/12800149) and [Manage custom
   * emoji permissions](https://support.google.com/a/answer/12850085).
   *
   * <p>Requires [user
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with the [authorization
   * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
   *
   * <p>- `https://www.googleapis.com/auth/chat.customemojis`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   CreateCustomEmojiRequest request =
   *       CreateCustomEmojiRequest.newBuilder()
   *           .setCustomEmoji(CustomEmoji.newBuilder().build())
   *           .build();
   *   CustomEmoji response = chatServiceClient.createCustomEmoji(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final CustomEmoji createCustomEmoji(CreateCustomEmojiRequest request) {
    return createCustomEmojiCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code createCustomEmoji(...)} on
   * this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link ChatServiceSettings}.
   *
   * <p>Creates a custom emoji.
   *
   * <p>Custom emojis are only available for Google Workspace accounts, and the administrator must
   * turn custom emojis on for the organization. For more information, see [Learn about custom
   * emojis in Google Chat](https://support.google.com/chat/answer/12800149) and [Manage custom
   * emoji permissions](https://support.google.com/a/answer/12850085).
   *
   * <p>Requires [user
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with the [authorization
   * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
   *
   * <p>- `https://www.googleapis.com/auth/chat.customemojis`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   CreateCustomEmojiRequest request =
   *       CreateCustomEmojiRequest.newBuilder()
   *           .setCustomEmoji(CustomEmoji.newBuilder().build())
   *           .build();
   *   ApiFuture<CustomEmoji> future =
   *       chatServiceClient.createCustomEmojiCallable().futureCall(request);
   *   // Do something.
   *   CustomEmoji response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<CreateCustomEmojiRequest, CustomEmoji> createCustomEmojiCallable() {
    return stub.createCustomEmojiCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns details about a custom emoji.
   *
   * <p>Custom emojis are only available for Google Workspace accounts, and the administrator must
   * turn custom emojis on for the organization. For more information, see [Learn about custom
   * emojis in Google Chat](https://support.google.com/chat/answer/12800149) and [Manage custom
   * emoji permissions](https://support.google.com/a/answer/12850085).
   *
   * <p>Requires [user
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with one of the following [authorization
   * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
   *
   * <p>- `https://www.googleapis.com/auth/chat.customemojis.readonly` -
   * `https://www.googleapis.com/auth/chat.customemojis`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   CustomEmojiName name = CustomEmojiName.of("[CUSTOM_EMOJI]");
   *   CustomEmoji response = chatServiceClient.getCustomEmoji(name);
   * }
   * }</pre>
   *
   * @param name Required. Resource name of the custom emoji.
   *     <p>Format: `customEmojis/{customEmoji}`
   *     <p>You can use the emoji name as an alias for `{customEmoji}`. For example,
   *     `customEmojis/:example-emoji:` where `:example-emoji:` is the emoji name for a custom
   *     emoji.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final CustomEmoji getCustomEmoji(@Nullable CustomEmojiName name) {
    GetCustomEmojiRequest request =
        GetCustomEmojiRequest.newBuilder().setName(name == null ? null : name.toString()).build();
    return getCustomEmoji(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns details about a custom emoji.
   *
   * <p>Custom emojis are only available for Google Workspace accounts, and the administrator must
   * turn custom emojis on for the organization. For more information, see [Learn about custom
   * emojis in Google Chat](https://support.google.com/chat/answer/12800149) and [Manage custom
   * emoji permissions](https://support.google.com/a/answer/12850085).
   *
   * <p>Requires [user
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with one of the following [authorization
   * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
   *
   * <p>- `https://www.googleapis.com/auth/chat.customemojis.readonly` -
   * `https://www.googleapis.com/auth/chat.customemojis`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   String name = CustomEmojiName.of("[CUSTOM_EMOJI]").toString();
   *   CustomEmoji response = chatServiceClient.getCustomEmoji(name);
   * }
   * }</pre>
   *
   * @param name Required. Resource name of the custom emoji.
   *     <p>Format: `customEmojis/{customEmoji}`
   *     <p>You can use the emoji name as an alias for `{customEmoji}`. For example,
   *     `customEmojis/:example-emoji:` where `:example-emoji:` is the emoji name for a custom
   *     emoji.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final CustomEmoji getCustomEmoji(String name) {
    GetCustomEmojiRequest request = GetCustomEmojiRequest.newBuilder().setName(name).build();
    return getCustomEmoji(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns details about a custom emoji.
   *
   * <p>Custom emojis are only available for Google Workspace accounts, and the administrator must
   * turn custom emojis on for the organization. For more information, see [Learn about custom
   * emojis in Google Chat](https://support.google.com/chat/answer/12800149) and [Manage custom
   * emoji permissions](https://support.google.com/a/answer/12850085).
   *
   * <p>Requires [user
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with one of the following [authorization
   * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
   *
   * <p>- `https://www.googleapis.com/auth/chat.customemojis.readonly` -
   * `https://www.googleapis.com/auth/chat.customemojis`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   GetCustomEmojiRequest request =
   *       GetCustomEmojiRequest.newBuilder()
   *           .setName(CustomEmojiName.of("[CUSTOM_EMOJI]").toString())
   *           .build();
   *   CustomEmoji response = chatServiceClient.getCustomEmoji(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final CustomEmoji getCustomEmoji(GetCustomEmojiRequest request) {
    return getCustomEmojiCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code getCustomEmoji(...)} on this
   * client and configure <a href="https://docs.cloud.google.com/java/docs/client-retries">retries
   * or timeouts</a> through {@link ChatServiceSettings}.
   *
   * <p>Returns details about a custom emoji.
   *
   * <p>Custom emojis are only available for Google Workspace accounts, and the administrator must
   * turn custom emojis on for the organization. For more information, see [Learn about custom
   * emojis in Google Chat](https://support.google.com/chat/answer/12800149) and [Manage custom
   * emoji permissions](https://support.google.com/a/answer/12850085).
   *
   * <p>Requires [user
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with one of the following [authorization
   * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
   *
   * <p>- `https://www.googleapis.com/auth/chat.customemojis.readonly` -
   * `https://www.googleapis.com/auth/chat.customemojis`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   GetCustomEmojiRequest request =
   *       GetCustomEmojiRequest.newBuilder()
   *           .setName(CustomEmojiName.of("[CUSTOM_EMOJI]").toString())
   *           .build();
   *   ApiFuture<CustomEmoji> future =
   *       chatServiceClient.getCustomEmojiCallable().futureCall(request);
   *   // Do something.
   *   CustomEmoji response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<GetCustomEmojiRequest, CustomEmoji> getCustomEmojiCallable() {
    return stub.getCustomEmojiCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists custom emojis visible to the authenticated user.
   *
   * <p>Custom emojis are only available for Google Workspace accounts, and the administrator must
   * turn custom emojis on for the organization. For more information, see [Learn about custom
   * emojis in Google Chat](https://support.google.com/chat/answer/12800149) and [Manage custom
   * emoji permissions](https://support.google.com/a/answer/12850085).
   *
   * <p>Requires [user
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with one of the following [authorization
   * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
   *
   * <p>- `https://www.googleapis.com/auth/chat.customemojis.readonly` -
   * `https://www.googleapis.com/auth/chat.customemojis`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   for (CustomEmoji element : chatServiceClient.listCustomEmojis().iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListCustomEmojisPagedResponse listCustomEmojis() {
    ListCustomEmojisRequest request = ListCustomEmojisRequest.newBuilder().build();
    return listCustomEmojis(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists custom emojis visible to the authenticated user.
   *
   * <p>Custom emojis are only available for Google Workspace accounts, and the administrator must
   * turn custom emojis on for the organization. For more information, see [Learn about custom
   * emojis in Google Chat](https://support.google.com/chat/answer/12800149) and [Manage custom
   * emoji permissions](https://support.google.com/a/answer/12850085).
   *
   * <p>Requires [user
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with one of the following [authorization
   * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
   *
   * <p>- `https://www.googleapis.com/auth/chat.customemojis.readonly` -
   * `https://www.googleapis.com/auth/chat.customemojis`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   ListCustomEmojisRequest request =
   *       ListCustomEmojisRequest.newBuilder()
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .build();
   *   for (CustomEmoji element : chatServiceClient.listCustomEmojis(request).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListCustomEmojisPagedResponse listCustomEmojis(ListCustomEmojisRequest request) {
    return listCustomEmojisPagedCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists custom emojis visible to the authenticated user.
   *
   * <p>Custom emojis are only available for Google Workspace accounts, and the administrator must
   * turn custom emojis on for the organization. For more information, see [Learn about custom
   * emojis in Google Chat](https://support.google.com/chat/answer/12800149) and [Manage custom
   * emoji permissions](https://support.google.com/a/answer/12850085).
   *
   * <p>Requires [user
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with one of the following [authorization
   * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
   *
   * <p>- `https://www.googleapis.com/auth/chat.customemojis.readonly` -
   * `https://www.googleapis.com/auth/chat.customemojis`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   ListCustomEmojisRequest request =
   *       ListCustomEmojisRequest.newBuilder()
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .build();
   *   ApiFuture<CustomEmoji> future =
   *       chatServiceClient.listCustomEmojisPagedCallable().futureCall(request);
   *   // Do something.
   *   for (CustomEmoji element : future.get().iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   */
  public final UnaryCallable<ListCustomEmojisRequest, ListCustomEmojisPagedResponse>
      listCustomEmojisPagedCallable() {
    return stub.listCustomEmojisPagedCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that fetches a single unpaged response without automatic pagination. For most use cases, prefer
   * {@code listCustomEmojis(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link ChatServiceSettings}.
   *
   * <p>Lists custom emojis visible to the authenticated user.
   *
   * <p>Custom emojis are only available for Google Workspace accounts, and the administrator must
   * turn custom emojis on for the organization. For more information, see [Learn about custom
   * emojis in Google Chat](https://support.google.com/chat/answer/12800149) and [Manage custom
   * emoji permissions](https://support.google.com/a/answer/12850085).
   *
   * <p>Requires [user
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with one of the following [authorization
   * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
   *
   * <p>- `https://www.googleapis.com/auth/chat.customemojis.readonly` -
   * `https://www.googleapis.com/auth/chat.customemojis`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   ListCustomEmojisRequest request =
   *       ListCustomEmojisRequest.newBuilder()
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .build();
   *   while (true) {
   *     ListCustomEmojisResponse response =
   *         chatServiceClient.listCustomEmojisCallable().call(request);
   *     for (CustomEmoji element : response.getCustomEmojisList()) {
   *       // doThingsWith(element);
   *     }
   *     String nextPageToken = response.getNextPageToken();
   *     if (!Strings.isNullOrEmpty(nextPageToken)) {
   *       request = request.toBuilder().setPageToken(nextPageToken).build();
   *     } else {
   *       break;
   *     }
   *   }
   * }
   * }</pre>
   */
  public final UnaryCallable<ListCustomEmojisRequest, ListCustomEmojisResponse>
      listCustomEmojisCallable() {
    return stub.listCustomEmojisCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Deletes a custom emoji. By default, users can only delete custom emoji they created. [Emoji
   * managers](https://support.google.com/a/answer/12850085) assigned by the administrator can
   * delete any custom emoji in the organization. See [Learn about custom emojis in Google
   * Chat](https://support.google.com/chat/answer/12800149).
   *
   * <p>Custom emojis are only available for Google Workspace accounts, and the administrator must
   * turn custom emojis on for the organization. For more information, see [Learn about custom
   * emojis in Google Chat](https://support.google.com/chat/answer/12800149) and [Manage custom
   * emoji permissions](https://support.google.com/a/answer/12850085).
   *
   * <p>Requires [user
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with the [authorization
   * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
   *
   * <p>- `https://www.googleapis.com/auth/chat.customemojis`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   CustomEmojiName name = CustomEmojiName.of("[CUSTOM_EMOJI]");
   *   chatServiceClient.deleteCustomEmoji(name);
   * }
   * }</pre>
   *
   * @param name Required. Resource name of the custom emoji to delete.
   *     <p>Format: `customEmojis/{customEmoji}`
   *     <p>You can use the emoji name as an alias for `{customEmoji}`. For example,
   *     `customEmojis/:example-emoji:` where `:example-emoji:` is the emoji name for a custom
   *     emoji.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final void deleteCustomEmoji(@Nullable CustomEmojiName name) {
    DeleteCustomEmojiRequest request =
        DeleteCustomEmojiRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .build();
    deleteCustomEmoji(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Deletes a custom emoji. By default, users can only delete custom emoji they created. [Emoji
   * managers](https://support.google.com/a/answer/12850085) assigned by the administrator can
   * delete any custom emoji in the organization. See [Learn about custom emojis in Google
   * Chat](https://support.google.com/chat/answer/12800149).
   *
   * <p>Custom emojis are only available for Google Workspace accounts, and the administrator must
   * turn custom emojis on for the organization. For more information, see [Learn about custom
   * emojis in Google Chat](https://support.google.com/chat/answer/12800149) and [Manage custom
   * emoji permissions](https://support.google.com/a/answer/12850085).
   *
   * <p>Requires [user
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with the [authorization
   * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
   *
   * <p>- `https://www.googleapis.com/auth/chat.customemojis`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   String name = CustomEmojiName.of("[CUSTOM_EMOJI]").toString();
   *   chatServiceClient.deleteCustomEmoji(name);
   * }
   * }</pre>
   *
   * @param name Required. Resource name of the custom emoji to delete.
   *     <p>Format: `customEmojis/{customEmoji}`
   *     <p>You can use the emoji name as an alias for `{customEmoji}`. For example,
   *     `customEmojis/:example-emoji:` where `:example-emoji:` is the emoji name for a custom
   *     emoji.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final void deleteCustomEmoji(String name) {
    DeleteCustomEmojiRequest request = DeleteCustomEmojiRequest.newBuilder().setName(name).build();
    deleteCustomEmoji(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Deletes a custom emoji. By default, users can only delete custom emoji they created. [Emoji
   * managers](https://support.google.com/a/answer/12850085) assigned by the administrator can
   * delete any custom emoji in the organization. See [Learn about custom emojis in Google
   * Chat](https://support.google.com/chat/answer/12800149).
   *
   * <p>Custom emojis are only available for Google Workspace accounts, and the administrator must
   * turn custom emojis on for the organization. For more information, see [Learn about custom
   * emojis in Google Chat](https://support.google.com/chat/answer/12800149) and [Manage custom
   * emoji permissions](https://support.google.com/a/answer/12850085).
   *
   * <p>Requires [user
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with the [authorization
   * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
   *
   * <p>- `https://www.googleapis.com/auth/chat.customemojis`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   DeleteCustomEmojiRequest request =
   *       DeleteCustomEmojiRequest.newBuilder()
   *           .setName(CustomEmojiName.of("[CUSTOM_EMOJI]").toString())
   *           .build();
   *   chatServiceClient.deleteCustomEmoji(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final void deleteCustomEmoji(DeleteCustomEmojiRequest request) {
    deleteCustomEmojiCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code deleteCustomEmoji(...)} on
   * this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link ChatServiceSettings}.
   *
   * <p>Deletes a custom emoji. By default, users can only delete custom emoji they created. [Emoji
   * managers](https://support.google.com/a/answer/12850085) assigned by the administrator can
   * delete any custom emoji in the organization. See [Learn about custom emojis in Google
   * Chat](https://support.google.com/chat/answer/12800149).
   *
   * <p>Custom emojis are only available for Google Workspace accounts, and the administrator must
   * turn custom emojis on for the organization. For more information, see [Learn about custom
   * emojis in Google Chat](https://support.google.com/chat/answer/12800149) and [Manage custom
   * emoji permissions](https://support.google.com/a/answer/12850085).
   *
   * <p>Requires [user
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with the [authorization
   * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
   *
   * <p>- `https://www.googleapis.com/auth/chat.customemojis`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   DeleteCustomEmojiRequest request =
   *       DeleteCustomEmojiRequest.newBuilder()
   *           .setName(CustomEmojiName.of("[CUSTOM_EMOJI]").toString())
   *           .build();
   *   ApiFuture<Empty> future = chatServiceClient.deleteCustomEmojiCallable().futureCall(request);
   *   // Do something.
   *   future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<DeleteCustomEmojiRequest, Empty> deleteCustomEmojiCallable() {
    return stub.deleteCustomEmojiCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns details about a user's read state within a space, used to identify read and unread
   * messages. For an example, see [Get details about a user's space read
   * state](https://developers.google.com/workspace/chat/get-space-read-state).
   *
   * <p>Requires [user
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with one of the following [authorization
   * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
   *
   * <p>- `https://www.googleapis.com/auth/chat.users.readstate.readonly` -
   * `https://www.googleapis.com/auth/chat.users.readstate`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   SpaceReadStateName name = SpaceReadStateName.of("[USER]", "[SPACE]");
   *   SpaceReadState response = chatServiceClient.getSpaceReadState(name);
   * }
   * }</pre>
   *
   * @param name Required. Resource name of the space read state to retrieve.
   *     <p>Only supports getting read state for the calling user.
   *     <p>To refer to the calling user, set one of the following:
   *     <p>- The `me` alias. For example, `users/me/spaces/{space}/spaceReadState`.
   *     <p>- Their Workspace email address. For example,
   *     `users/user{@literal @}example.com/spaces/{space}/spaceReadState`.
   *     <p>- Their user id. For example, `users/123456789/spaces/{space}/spaceReadState`.
   *     <p>Format: users/{user}/spaces/{space}/spaceReadState
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SpaceReadState getSpaceReadState(@Nullable SpaceReadStateName name) {
    GetSpaceReadStateRequest request =
        GetSpaceReadStateRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .build();
    return getSpaceReadState(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns details about a user's read state within a space, used to identify read and unread
   * messages. For an example, see [Get details about a user's space read
   * state](https://developers.google.com/workspace/chat/get-space-read-state).
   *
   * <p>Requires [user
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with one of the following [authorization
   * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
   *
   * <p>- `https://www.googleapis.com/auth/chat.users.readstate.readonly` -
   * `https://www.googleapis.com/auth/chat.users.readstate`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   String name = SpaceReadStateName.of("[USER]", "[SPACE]").toString();
   *   SpaceReadState response = chatServiceClient.getSpaceReadState(name);
   * }
   * }</pre>
   *
   * @param name Required. Resource name of the space read state to retrieve.
   *     <p>Only supports getting read state for the calling user.
   *     <p>To refer to the calling user, set one of the following:
   *     <p>- The `me` alias. For example, `users/me/spaces/{space}/spaceReadState`.
   *     <p>- Their Workspace email address. For example,
   *     `users/user{@literal @}example.com/spaces/{space}/spaceReadState`.
   *     <p>- Their user id. For example, `users/123456789/spaces/{space}/spaceReadState`.
   *     <p>Format: users/{user}/spaces/{space}/spaceReadState
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SpaceReadState getSpaceReadState(String name) {
    GetSpaceReadStateRequest request = GetSpaceReadStateRequest.newBuilder().setName(name).build();
    return getSpaceReadState(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns details about a user's read state within a space, used to identify read and unread
   * messages. For an example, see [Get details about a user's space read
   * state](https://developers.google.com/workspace/chat/get-space-read-state).
   *
   * <p>Requires [user
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with one of the following [authorization
   * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
   *
   * <p>- `https://www.googleapis.com/auth/chat.users.readstate.readonly` -
   * `https://www.googleapis.com/auth/chat.users.readstate`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   GetSpaceReadStateRequest request =
   *       GetSpaceReadStateRequest.newBuilder()
   *           .setName(SpaceReadStateName.of("[USER]", "[SPACE]").toString())
   *           .build();
   *   SpaceReadState response = chatServiceClient.getSpaceReadState(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SpaceReadState getSpaceReadState(GetSpaceReadStateRequest request) {
    return getSpaceReadStateCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code getSpaceReadState(...)} on
   * this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link ChatServiceSettings}.
   *
   * <p>Returns details about a user's read state within a space, used to identify read and unread
   * messages. For an example, see [Get details about a user's space read
   * state](https://developers.google.com/workspace/chat/get-space-read-state).
   *
   * <p>Requires [user
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with one of the following [authorization
   * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
   *
   * <p>- `https://www.googleapis.com/auth/chat.users.readstate.readonly` -
   * `https://www.googleapis.com/auth/chat.users.readstate`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   GetSpaceReadStateRequest request =
   *       GetSpaceReadStateRequest.newBuilder()
   *           .setName(SpaceReadStateName.of("[USER]", "[SPACE]").toString())
   *           .build();
   *   ApiFuture<SpaceReadState> future =
   *       chatServiceClient.getSpaceReadStateCallable().futureCall(request);
   *   // Do something.
   *   SpaceReadState response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<GetSpaceReadStateRequest, SpaceReadState> getSpaceReadStateCallable() {
    return stub.getSpaceReadStateCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Updates a user's read state within a space, used to identify read and unread messages. For an
   * example, see [Update a user's space read
   * state](https://developers.google.com/workspace/chat/update-space-read-state).
   *
   * <p>Requires [user
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with the [authorization
   * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
   *
   * <p>- `https://www.googleapis.com/auth/chat.users.readstate`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   SpaceReadState spaceReadState = SpaceReadState.newBuilder().build();
   *   FieldMask updateMask = FieldMask.newBuilder().build();
   *   SpaceReadState response = chatServiceClient.updateSpaceReadState(spaceReadState, updateMask);
   * }
   * }</pre>
   *
   * @param spaceReadState Required. The space read state and fields to update.
   *     <p>Only supports updating read state for the calling user.
   *     <p>To refer to the calling user, set one of the following:
   *     <p>- The `me` alias. For example, `users/me/spaces/{space}/spaceReadState`.
   *     <p>- Their Workspace email address. For example,
   *     `users/user{@literal @}example.com/spaces/{space}/spaceReadState`.
   *     <p>- Their user id. For example, `users/123456789/spaces/{space}/spaceReadState`.
   *     <p>Format: users/{user}/spaces/{space}/spaceReadState
   * @param updateMask Required. The field paths to update. Currently supported field paths:
   *     <p>- `last_read_time`
   *     <p>When the `last_read_time` is before the latest message create time, the space appears as
   *     unread in the UI.
   *     <p>To mark the space as read, set `last_read_time` to any value later (larger) than the
   *     latest message create time. The `last_read_time` is coerced to match the latest message
   *     create time. Note that the space read state only affects the read state of messages that
   *     are visible in the space's top-level conversation. Replies in threads are unaffected by
   *     this timestamp, and instead rely on the thread read state.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SpaceReadState updateSpaceReadState(
      SpaceReadState spaceReadState, FieldMask updateMask) {
    UpdateSpaceReadStateRequest request =
        UpdateSpaceReadStateRequest.newBuilder()
            .setSpaceReadState(spaceReadState)
            .setUpdateMask(updateMask)
            .build();
    return updateSpaceReadState(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Updates a user's read state within a space, used to identify read and unread messages. For an
   * example, see [Update a user's space read
   * state](https://developers.google.com/workspace/chat/update-space-read-state).
   *
   * <p>Requires [user
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with the [authorization
   * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
   *
   * <p>- `https://www.googleapis.com/auth/chat.users.readstate`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   UpdateSpaceReadStateRequest request =
   *       UpdateSpaceReadStateRequest.newBuilder()
   *           .setSpaceReadState(SpaceReadState.newBuilder().build())
   *           .setUpdateMask(FieldMask.newBuilder().build())
   *           .build();
   *   SpaceReadState response = chatServiceClient.updateSpaceReadState(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SpaceReadState updateSpaceReadState(UpdateSpaceReadStateRequest request) {
    return updateSpaceReadStateCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code updateSpaceReadState(...)} on
   * this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link ChatServiceSettings}.
   *
   * <p>Updates a user's read state within a space, used to identify read and unread messages. For
   * an example, see [Update a user's space read
   * state](https://developers.google.com/workspace/chat/update-space-read-state).
   *
   * <p>Requires [user
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with the [authorization
   * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
   *
   * <p>- `https://www.googleapis.com/auth/chat.users.readstate`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   UpdateSpaceReadStateRequest request =
   *       UpdateSpaceReadStateRequest.newBuilder()
   *           .setSpaceReadState(SpaceReadState.newBuilder().build())
   *           .setUpdateMask(FieldMask.newBuilder().build())
   *           .build();
   *   ApiFuture<SpaceReadState> future =
   *       chatServiceClient.updateSpaceReadStateCallable().futureCall(request);
   *   // Do something.
   *   SpaceReadState response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<UpdateSpaceReadStateRequest, SpaceReadState>
      updateSpaceReadStateCallable() {
    return stub.updateSpaceReadStateCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Updates a user's read state within a thread, used to identify read and unread messages. For an
   * example, see [Update a user's thread read
   * state](https://developers.google.com/workspace/chat/update-thread-read-state).
   *
   * <p>Requires [user
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with the [authorization
   * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
   *
   * <p>- `https://www.googleapis.com/auth/chat.users.readstate`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   ThreadReadState threadReadState = ThreadReadState.newBuilder().build();
   *   FieldMask updateMask = FieldMask.newBuilder().build();
   *   ThreadReadState response =
   *       chatServiceClient.updateThreadReadState(threadReadState, updateMask);
   * }
   * }</pre>
   *
   * @param threadReadState Required. The thread read state and fields to update.
   *     <p>Only supports updating read state for the calling user.
   *     <p>To refer to the calling user, set one of the following:
   *     <p>- The `me` alias. For example,
   *     `users/me/spaces/{space}/threads/{thread}/threadReadState`.
   *     <p>- Their Workspace email address. For example,
   *     `users/user{@literal @}example.com/spaces/{space}/threads/{thread}/threadReadState`.
   *     <p>- Their user id. For example,
   *     `users/123456789/spaces/{space}/threads/{thread}/threadReadState`.
   *     <p>Format: `users/{user}/spaces/{space}/threads/{thread}/threadReadState`
   * @param updateMask Required. The field paths to update. Currently supported field paths:
   *     <p>- `last_read_time`
   *     <p>When `last_read_time` is before the latest message create time, the thread appears as
   *     unread in the UI.
   *     <p>To mark the thread as read, set `last_read_time` to a timestamp equal to or later than
   *     the latest message create time. Future timestamps are coerced to the current request time.
   *     Setting a negative timestamp (before `1970-01-01T00:00:00Z`) returns an `INVALID_ARGUMENT`
   *     error.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ThreadReadState updateThreadReadState(
      ThreadReadState threadReadState, FieldMask updateMask) {
    UpdateThreadReadStateRequest request =
        UpdateThreadReadStateRequest.newBuilder()
            .setThreadReadState(threadReadState)
            .setUpdateMask(updateMask)
            .build();
    return updateThreadReadState(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Updates a user's read state within a thread, used to identify read and unread messages. For an
   * example, see [Update a user's thread read
   * state](https://developers.google.com/workspace/chat/update-thread-read-state).
   *
   * <p>Requires [user
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with the [authorization
   * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
   *
   * <p>- `https://www.googleapis.com/auth/chat.users.readstate`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   UpdateThreadReadStateRequest request =
   *       UpdateThreadReadStateRequest.newBuilder()
   *           .setThreadReadState(ThreadReadState.newBuilder().build())
   *           .setUpdateMask(FieldMask.newBuilder().build())
   *           .build();
   *   ThreadReadState response = chatServiceClient.updateThreadReadState(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ThreadReadState updateThreadReadState(UpdateThreadReadStateRequest request) {
    return updateThreadReadStateCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code updateThreadReadState(...)}
   * on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link ChatServiceSettings}.
   *
   * <p>Updates a user's read state within a thread, used to identify read and unread messages. For
   * an example, see [Update a user's thread read
   * state](https://developers.google.com/workspace/chat/update-thread-read-state).
   *
   * <p>Requires [user
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with the [authorization
   * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
   *
   * <p>- `https://www.googleapis.com/auth/chat.users.readstate`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   UpdateThreadReadStateRequest request =
   *       UpdateThreadReadStateRequest.newBuilder()
   *           .setThreadReadState(ThreadReadState.newBuilder().build())
   *           .setUpdateMask(FieldMask.newBuilder().build())
   *           .build();
   *   ApiFuture<ThreadReadState> future =
   *       chatServiceClient.updateThreadReadStateCallable().futureCall(request);
   *   // Do something.
   *   ThreadReadState response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<UpdateThreadReadStateRequest, ThreadReadState>
      updateThreadReadStateCallable() {
    return stub.updateThreadReadStateCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns details about a user's read state within a thread, used to identify read and unread
   * messages. For an example, see [Get details about a user's thread read
   * state](https://developers.google.com/workspace/chat/get-thread-read-state).
   *
   * <p>Requires [user
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with one of the following [authorization
   * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
   *
   * <p>- `https://www.googleapis.com/auth/chat.users.readstate.readonly` -
   * `https://www.googleapis.com/auth/chat.users.readstate`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   ThreadReadStateName name = ThreadReadStateName.of("[USER]", "[SPACE]", "[THREAD]");
   *   ThreadReadState response = chatServiceClient.getThreadReadState(name);
   * }
   * }</pre>
   *
   * @param name Required. Resource name of the thread read state to retrieve.
   *     <p>Only supports getting read state for the calling user.
   *     <p>To refer to the calling user, set one of the following:
   *     <p>- The `me` alias. For example,
   *     `users/me/spaces/{space}/threads/{thread}/threadReadState`.
   *     <p>- Their Workspace email address. For example,
   *     `users/user{@literal @}example.com/spaces/{space}/threads/{thread}/threadReadState`.
   *     <p>- Their user id. For example,
   *     `users/123456789/spaces/{space}/threads/{thread}/threadReadState`.
   *     <p>Format: users/{user}/spaces/{space}/threads/{thread}/threadReadState
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ThreadReadState getThreadReadState(@Nullable ThreadReadStateName name) {
    GetThreadReadStateRequest request =
        GetThreadReadStateRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .build();
    return getThreadReadState(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns details about a user's read state within a thread, used to identify read and unread
   * messages. For an example, see [Get details about a user's thread read
   * state](https://developers.google.com/workspace/chat/get-thread-read-state).
   *
   * <p>Requires [user
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with one of the following [authorization
   * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
   *
   * <p>- `https://www.googleapis.com/auth/chat.users.readstate.readonly` -
   * `https://www.googleapis.com/auth/chat.users.readstate`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   String name = ThreadReadStateName.of("[USER]", "[SPACE]", "[THREAD]").toString();
   *   ThreadReadState response = chatServiceClient.getThreadReadState(name);
   * }
   * }</pre>
   *
   * @param name Required. Resource name of the thread read state to retrieve.
   *     <p>Only supports getting read state for the calling user.
   *     <p>To refer to the calling user, set one of the following:
   *     <p>- The `me` alias. For example,
   *     `users/me/spaces/{space}/threads/{thread}/threadReadState`.
   *     <p>- Their Workspace email address. For example,
   *     `users/user{@literal @}example.com/spaces/{space}/threads/{thread}/threadReadState`.
   *     <p>- Their user id. For example,
   *     `users/123456789/spaces/{space}/threads/{thread}/threadReadState`.
   *     <p>Format: users/{user}/spaces/{space}/threads/{thread}/threadReadState
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ThreadReadState getThreadReadState(String name) {
    GetThreadReadStateRequest request =
        GetThreadReadStateRequest.newBuilder().setName(name).build();
    return getThreadReadState(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns details about a user's read state within a thread, used to identify read and unread
   * messages. For an example, see [Get details about a user's thread read
   * state](https://developers.google.com/workspace/chat/get-thread-read-state).
   *
   * <p>Requires [user
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with one of the following [authorization
   * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
   *
   * <p>- `https://www.googleapis.com/auth/chat.users.readstate.readonly` -
   * `https://www.googleapis.com/auth/chat.users.readstate`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   GetThreadReadStateRequest request =
   *       GetThreadReadStateRequest.newBuilder()
   *           .setName(ThreadReadStateName.of("[USER]", "[SPACE]", "[THREAD]").toString())
   *           .build();
   *   ThreadReadState response = chatServiceClient.getThreadReadState(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ThreadReadState getThreadReadState(GetThreadReadStateRequest request) {
    return getThreadReadStateCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code getThreadReadState(...)} on
   * this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link ChatServiceSettings}.
   *
   * <p>Returns details about a user's read state within a thread, used to identify read and unread
   * messages. For an example, see [Get details about a user's thread read
   * state](https://developers.google.com/workspace/chat/get-thread-read-state).
   *
   * <p>Requires [user
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with one of the following [authorization
   * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
   *
   * <p>- `https://www.googleapis.com/auth/chat.users.readstate.readonly` -
   * `https://www.googleapis.com/auth/chat.users.readstate`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   GetThreadReadStateRequest request =
   *       GetThreadReadStateRequest.newBuilder()
   *           .setName(ThreadReadStateName.of("[USER]", "[SPACE]", "[THREAD]").toString())
   *           .build();
   *   ApiFuture<ThreadReadState> future =
   *       chatServiceClient.getThreadReadStateCallable().futureCall(request);
   *   // Do something.
   *   ThreadReadState response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<GetThreadReadStateRequest, ThreadReadState>
      getThreadReadStateCallable() {
    return stub.getThreadReadStateCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Gets details about a thread in a 1:1 App DM space.
   *
   * <p>Supports the following types of
   * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
   *
   * <p>- [App
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
   * with the authorization scope: - `https://www.googleapis.com/auth/chat.bot`
   *
   * <p>Only supported in 1:1 App DM spaces. Calls in other space types or using user authentication
   * will return an error.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   ThreadName name = ThreadName.of("[SPACE]", "[THREAD]");
   *   Thread response = chatServiceClient.getThread(name);
   * }
   * }</pre>
   *
   * @param name Required. Resource name of the thread to retrieve.
   *     <p>Format: `spaces/{space}/threads/{thread}`
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final Thread getThread(@Nullable ThreadName name) {
    GetThreadRequest request =
        GetThreadRequest.newBuilder().setName(name == null ? null : name.toString()).build();
    return getThread(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Gets details about a thread in a 1:1 App DM space.
   *
   * <p>Supports the following types of
   * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
   *
   * <p>- [App
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
   * with the authorization scope: - `https://www.googleapis.com/auth/chat.bot`
   *
   * <p>Only supported in 1:1 App DM spaces. Calls in other space types or using user authentication
   * will return an error.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   String name = ThreadName.of("[SPACE]", "[THREAD]").toString();
   *   Thread response = chatServiceClient.getThread(name);
   * }
   * }</pre>
   *
   * @param name Required. Resource name of the thread to retrieve.
   *     <p>Format: `spaces/{space}/threads/{thread}`
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final Thread getThread(String name) {
    GetThreadRequest request = GetThreadRequest.newBuilder().setName(name).build();
    return getThread(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Gets details about a thread in a 1:1 App DM space.
   *
   * <p>Supports the following types of
   * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
   *
   * <p>- [App
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
   * with the authorization scope: - `https://www.googleapis.com/auth/chat.bot`
   *
   * <p>Only supported in 1:1 App DM spaces. Calls in other space types or using user authentication
   * will return an error.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   GetThreadRequest request =
   *       GetThreadRequest.newBuilder()
   *           .setName(ThreadName.of("[SPACE]", "[THREAD]").toString())
   *           .build();
   *   Thread response = chatServiceClient.getThread(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final Thread getThread(GetThreadRequest request) {
    return getThreadCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code getThread(...)} on this
   * client and configure <a href="https://docs.cloud.google.com/java/docs/client-retries">retries
   * or timeouts</a> through {@link ChatServiceSettings}.
   *
   * <p>Gets details about a thread in a 1:1 App DM space.
   *
   * <p>Supports the following types of
   * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
   *
   * <p>- [App
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
   * with the authorization scope: - `https://www.googleapis.com/auth/chat.bot`
   *
   * <p>Only supported in 1:1 App DM spaces. Calls in other space types or using user authentication
   * will return an error.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   GetThreadRequest request =
   *       GetThreadRequest.newBuilder()
   *           .setName(ThreadName.of("[SPACE]", "[THREAD]").toString())
   *           .build();
   *   ApiFuture<Thread> future = chatServiceClient.getThreadCallable().futureCall(request);
   *   // Do something.
   *   Thread response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<GetThreadRequest, Thread> getThreadCallable() {
    return stub.getThreadCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Updates a thread in a 1:1 App DM space.
   *
   * <p>Supports the following types of
   * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
   *
   * <p>- [App
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
   * with the authorization scope: - `https://www.googleapis.com/auth/chat.bot`
   *
   * <p>Only supported in 1:1 App DM spaces. Calls in other space types or using user authentication
   * will return an error.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   Thread thread = Thread.newBuilder().build();
   *   FieldMask updateMask = FieldMask.newBuilder().build();
   *   Thread response = chatServiceClient.updateThread(thread, updateMask);
   * }
   * }</pre>
   *
   * @param thread Required. The thread with updated fields.
   * @param updateMask Required. The list of fields to update. Specifying `&#42;` or
   *     `thread_metadata` replaces all `thread_metadata` fields, so the request must include both
   *     `title` and `icon`. To update a single field, specify `thread_metadata.title` or
   *     `thread_metadata.icon`.
   *     <p>Currently supported field paths: - `thread_metadata` - `thread_metadata.title` -
   *     `thread_metadata.icon`
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final Thread updateThread(Thread thread, FieldMask updateMask) {
    UpdateThreadRequest request =
        UpdateThreadRequest.newBuilder().setThread(thread).setUpdateMask(updateMask).build();
    return updateThread(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Updates a thread in a 1:1 App DM space.
   *
   * <p>Supports the following types of
   * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
   *
   * <p>- [App
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
   * with the authorization scope: - `https://www.googleapis.com/auth/chat.bot`
   *
   * <p>Only supported in 1:1 App DM spaces. Calls in other space types or using user authentication
   * will return an error.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   UpdateThreadRequest request =
   *       UpdateThreadRequest.newBuilder()
   *           .setThread(Thread.newBuilder().build())
   *           .setUpdateMask(FieldMask.newBuilder().build())
   *           .build();
   *   Thread response = chatServiceClient.updateThread(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final Thread updateThread(UpdateThreadRequest request) {
    return updateThreadCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code updateThread(...)} on this
   * client and configure <a href="https://docs.cloud.google.com/java/docs/client-retries">retries
   * or timeouts</a> through {@link ChatServiceSettings}.
   *
   * <p>Updates a thread in a 1:1 App DM space.
   *
   * <p>Supports the following types of
   * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
   *
   * <p>- [App
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
   * with the authorization scope: - `https://www.googleapis.com/auth/chat.bot`
   *
   * <p>Only supported in 1:1 App DM spaces. Calls in other space types or using user authentication
   * will return an error.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   UpdateThreadRequest request =
   *       UpdateThreadRequest.newBuilder()
   *           .setThread(Thread.newBuilder().build())
   *           .setUpdateMask(FieldMask.newBuilder().build())
   *           .build();
   *   ApiFuture<Thread> future = chatServiceClient.updateThreadCallable().futureCall(request);
   *   // Do something.
   *   Thread response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<UpdateThreadRequest, Thread> updateThreadCallable() {
    return stub.updateThreadCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists threads in a 1:1 App DM space.
   *
   * <p>Supports the following types of
   * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
   *
   * <p>- [App
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
   * with the authorization scope: - `https://www.googleapis.com/auth/chat.bot`
   *
   * <p>Only supported in 1:1 App DM spaces. Calls in other space types or using user authentication
   * will return an error.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   SpaceName parent = SpaceName.of("[SPACE]");
   *   for (Thread element : chatServiceClient.listThreads(parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. The resource name of the space to list threads from. Format:
   *     `spaces/{space}`
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListThreadsPagedResponse listThreads(@Nullable SpaceName parent) {
    ListThreadsRequest request =
        ListThreadsRequest.newBuilder()
            .setParent(parent == null ? null : parent.toString())
            .build();
    return listThreads(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists threads in a 1:1 App DM space.
   *
   * <p>Supports the following types of
   * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
   *
   * <p>- [App
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
   * with the authorization scope: - `https://www.googleapis.com/auth/chat.bot`
   *
   * <p>Only supported in 1:1 App DM spaces. Calls in other space types or using user authentication
   * will return an error.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   String parent = SpaceName.of("[SPACE]").toString();
   *   for (Thread element : chatServiceClient.listThreads(parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. The resource name of the space to list threads from. Format:
   *     `spaces/{space}`
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListThreadsPagedResponse listThreads(String parent) {
    ListThreadsRequest request = ListThreadsRequest.newBuilder().setParent(parent).build();
    return listThreads(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists threads in a 1:1 App DM space.
   *
   * <p>Supports the following types of
   * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
   *
   * <p>- [App
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
   * with the authorization scope: - `https://www.googleapis.com/auth/chat.bot`
   *
   * <p>Only supported in 1:1 App DM spaces. Calls in other space types or using user authentication
   * will return an error.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   ListThreadsRequest request =
   *       ListThreadsRequest.newBuilder()
   *           .setParent(SpaceName.of("[SPACE]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .build();
   *   for (Thread element : chatServiceClient.listThreads(request).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListThreadsPagedResponse listThreads(ListThreadsRequest request) {
    return listThreadsPagedCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists threads in a 1:1 App DM space.
   *
   * <p>Supports the following types of
   * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
   *
   * <p>- [App
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
   * with the authorization scope: - `https://www.googleapis.com/auth/chat.bot`
   *
   * <p>Only supported in 1:1 App DM spaces. Calls in other space types or using user authentication
   * will return an error.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   ListThreadsRequest request =
   *       ListThreadsRequest.newBuilder()
   *           .setParent(SpaceName.of("[SPACE]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .build();
   *   ApiFuture<Thread> future = chatServiceClient.listThreadsPagedCallable().futureCall(request);
   *   // Do something.
   *   for (Thread element : future.get().iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   */
  public final UnaryCallable<ListThreadsRequest, ListThreadsPagedResponse>
      listThreadsPagedCallable() {
    return stub.listThreadsPagedCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that fetches a single unpaged response without automatic pagination. For most use cases, prefer
   * {@code listThreads(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link ChatServiceSettings}.
   *
   * <p>Lists threads in a 1:1 App DM space.
   *
   * <p>Supports the following types of
   * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
   *
   * <p>- [App
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
   * with the authorization scope: - `https://www.googleapis.com/auth/chat.bot`
   *
   * <p>Only supported in 1:1 App DM spaces. Calls in other space types or using user authentication
   * will return an error.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   ListThreadsRequest request =
   *       ListThreadsRequest.newBuilder()
   *           .setParent(SpaceName.of("[SPACE]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .build();
   *   while (true) {
   *     ListThreadsResponse response = chatServiceClient.listThreadsCallable().call(request);
   *     for (Thread element : response.getThreadsList()) {
   *       // doThingsWith(element);
   *     }
   *     String nextPageToken = response.getNextPageToken();
   *     if (!Strings.isNullOrEmpty(nextPageToken)) {
   *       request = request.toBuilder().setPageToken(nextPageToken).build();
   *     } else {
   *       break;
   *     }
   *   }
   * }
   * }</pre>
   */
  public final UnaryCallable<ListThreadsRequest, ListThreadsResponse> listThreadsCallable() {
    return stub.listThreadsCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns availability information for a human user in Google Chat. For example, this can be used
   * to check if a user is online or away, or to retrieve their custom status message.
   *
   * <p>This method only retrieves the authenticated user's availability.
   *
   * <p>Requires [user
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with one of the following [authorization
   * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
   *
   * <p>- `https://www.googleapis.com/auth/chat.users.availability.readonly` -
   * `https://www.googleapis.com/auth/chat.users.availability`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   AvailabilityName name = AvailabilityName.of("[USER]");
   *   Availability response = chatServiceClient.getAvailability(name);
   * }
   * }</pre>
   *
   * @param name Required. The resource name of the availability to retrieve.
   *     <p>Format: users/{user}/availability
   *     <p>`{user}` is the id for the Person in the People API or Admin SDK directory API. For
   *     example, `users/123456789`.
   *     <p>The user's email address or `me` can also be used as an alias to refer to the caller.
   *     For example, `users/user{@literal @}example.com` or `users/me`.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final Availability getAvailability(@Nullable AvailabilityName name) {
    GetAvailabilityRequest request =
        GetAvailabilityRequest.newBuilder().setName(name == null ? null : name.toString()).build();
    return getAvailability(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns availability information for a human user in Google Chat. For example, this can be used
   * to check if a user is online or away, or to retrieve their custom status message.
   *
   * <p>This method only retrieves the authenticated user's availability.
   *
   * <p>Requires [user
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with one of the following [authorization
   * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
   *
   * <p>- `https://www.googleapis.com/auth/chat.users.availability.readonly` -
   * `https://www.googleapis.com/auth/chat.users.availability`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   String name = AvailabilityName.of("[USER]").toString();
   *   Availability response = chatServiceClient.getAvailability(name);
   * }
   * }</pre>
   *
   * @param name Required. The resource name of the availability to retrieve.
   *     <p>Format: users/{user}/availability
   *     <p>`{user}` is the id for the Person in the People API or Admin SDK directory API. For
   *     example, `users/123456789`.
   *     <p>The user's email address or `me` can also be used as an alias to refer to the caller.
   *     For example, `users/user{@literal @}example.com` or `users/me`.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final Availability getAvailability(String name) {
    GetAvailabilityRequest request = GetAvailabilityRequest.newBuilder().setName(name).build();
    return getAvailability(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns availability information for a human user in Google Chat. For example, this can be used
   * to check if a user is online or away, or to retrieve their custom status message.
   *
   * <p>This method only retrieves the authenticated user's availability.
   *
   * <p>Requires [user
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with one of the following [authorization
   * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
   *
   * <p>- `https://www.googleapis.com/auth/chat.users.availability.readonly` -
   * `https://www.googleapis.com/auth/chat.users.availability`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   GetAvailabilityRequest request =
   *       GetAvailabilityRequest.newBuilder()
   *           .setName(AvailabilityName.of("[USER]").toString())
   *           .build();
   *   Availability response = chatServiceClient.getAvailability(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final Availability getAvailability(GetAvailabilityRequest request) {
    return getAvailabilityCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code getAvailability(...)} on this
   * client and configure <a href="https://docs.cloud.google.com/java/docs/client-retries">retries
   * or timeouts</a> through {@link ChatServiceSettings}.
   *
   * <p>Returns availability information for a human user in Google Chat. For example, this can be
   * used to check if a user is online or away, or to retrieve their custom status message.
   *
   * <p>This method only retrieves the authenticated user's availability.
   *
   * <p>Requires [user
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with one of the following [authorization
   * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
   *
   * <p>- `https://www.googleapis.com/auth/chat.users.availability.readonly` -
   * `https://www.googleapis.com/auth/chat.users.availability`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   GetAvailabilityRequest request =
   *       GetAvailabilityRequest.newBuilder()
   *           .setName(AvailabilityName.of("[USER]").toString())
   *           .build();
   *   ApiFuture<Availability> future =
   *       chatServiceClient.getAvailabilityCallable().futureCall(request);
   *   // Do something.
   *   Availability response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<GetAvailabilityRequest, Availability> getAvailabilityCallable() {
    return stub.getAvailabilityCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Marks user as `ACTIVE` in Google Chat.
   *
   * <p>Sets the user's availability state to `ACTIVE`. The `ACTIVE` state lasts until the specified
   * expiration, at which point the user's state becomes `AWAY`. Note that if the user is actively
   * using Chat, the `ACTIVE` state duration may extend beyond the provided expiration.
   *
   * <p>This method only updates the authenticated user's availability.
   *
   * <p>Requires [user
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with [authorization
   * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
   *
   * <p>- `https://www.googleapis.com/auth/chat.users.availability`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   MarkAsActiveRequest request =
   *       MarkAsActiveRequest.newBuilder()
   *           .setName(AvailabilityName.of("[USER]").toString())
   *           .build();
   *   Availability response = chatServiceClient.markAsActive(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final Availability markAsActive(MarkAsActiveRequest request) {
    return markAsActiveCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code markAsActive(...)} on this
   * client and configure <a href="https://docs.cloud.google.com/java/docs/client-retries">retries
   * or timeouts</a> through {@link ChatServiceSettings}.
   *
   * <p>Marks user as `ACTIVE` in Google Chat.
   *
   * <p>Sets the user's availability state to `ACTIVE`. The `ACTIVE` state lasts until the specified
   * expiration, at which point the user's state becomes `AWAY`. Note that if the user is actively
   * using Chat, the `ACTIVE` state duration may extend beyond the provided expiration.
   *
   * <p>This method only updates the authenticated user's availability.
   *
   * <p>Requires [user
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with [authorization
   * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
   *
   * <p>- `https://www.googleapis.com/auth/chat.users.availability`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   MarkAsActiveRequest request =
   *       MarkAsActiveRequest.newBuilder()
   *           .setName(AvailabilityName.of("[USER]").toString())
   *           .build();
   *   ApiFuture<Availability> future = chatServiceClient.markAsActiveCallable().futureCall(request);
   *   // Do something.
   *   Availability response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<MarkAsActiveRequest, Availability> markAsActiveCallable() {
    return stub.markAsActiveCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Marks user as `AWAY` in Google Chat.
   *
   * <p>Sets the user's state to away and is not affected by the user's activity.
   *
   * <p>This method only updates the authenticated user's availability.
   *
   * <p>Requires [user
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with [authorization
   * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
   *
   * <p>- `https://www.googleapis.com/auth/chat.users.availability`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   MarkAsAwayRequest request =
   *       MarkAsAwayRequest.newBuilder().setName(AvailabilityName.of("[USER]").toString()).build();
   *   Availability response = chatServiceClient.markAsAway(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final Availability markAsAway(MarkAsAwayRequest request) {
    return markAsAwayCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code markAsAway(...)} on this
   * client and configure <a href="https://docs.cloud.google.com/java/docs/client-retries">retries
   * or timeouts</a> through {@link ChatServiceSettings}.
   *
   * <p>Marks user as `AWAY` in Google Chat.
   *
   * <p>Sets the user's state to away and is not affected by the user's activity.
   *
   * <p>This method only updates the authenticated user's availability.
   *
   * <p>Requires [user
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with [authorization
   * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
   *
   * <p>- `https://www.googleapis.com/auth/chat.users.availability`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   MarkAsAwayRequest request =
   *       MarkAsAwayRequest.newBuilder().setName(AvailabilityName.of("[USER]").toString()).build();
   *   ApiFuture<Availability> future = chatServiceClient.markAsAwayCallable().futureCall(request);
   *   // Do something.
   *   Availability response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<MarkAsAwayRequest, Availability> markAsAwayCallable() {
    return stub.markAsAwayCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Marks user as `DO_NOT_DISTURB` in Google Chat.
   *
   * <p>Sets a user's availability state to `DO_NOT_DISTURB` until a specified expiration time. When
   * in `DO_NOT_DISTURB`, users typically won't receive notifications.
   *
   * <p>This method only updates the authenticated user's availability.
   *
   * <p>Requires [user
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with [authorization
   * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
   *
   * <p>- `https://www.googleapis.com/auth/chat.users.availability`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   MarkAsDoNotDisturbRequest request =
   *       MarkAsDoNotDisturbRequest.newBuilder()
   *           .setName(AvailabilityName.of("[USER]").toString())
   *           .build();
   *   Availability response = chatServiceClient.markAsDoNotDisturb(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final Availability markAsDoNotDisturb(MarkAsDoNotDisturbRequest request) {
    return markAsDoNotDisturbCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code markAsDoNotDisturb(...)} on
   * this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link ChatServiceSettings}.
   *
   * <p>Marks user as `DO_NOT_DISTURB` in Google Chat.
   *
   * <p>Sets a user's availability state to `DO_NOT_DISTURB` until a specified expiration time. When
   * in `DO_NOT_DISTURB`, users typically won't receive notifications.
   *
   * <p>This method only updates the authenticated user's availability.
   *
   * <p>Requires [user
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with [authorization
   * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
   *
   * <p>- `https://www.googleapis.com/auth/chat.users.availability`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   MarkAsDoNotDisturbRequest request =
   *       MarkAsDoNotDisturbRequest.newBuilder()
   *           .setName(AvailabilityName.of("[USER]").toString())
   *           .build();
   *   ApiFuture<Availability> future =
   *       chatServiceClient.markAsDoNotDisturbCallable().futureCall(request);
   *   // Do something.
   *   Availability response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<MarkAsDoNotDisturbRequest, Availability> markAsDoNotDisturbCallable() {
    return stub.markAsDoNotDisturbCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Updates availability information for a human user. Only the `custom_status` field can be
   * updated through this method.
   *
   * <p>This method only updates the authenticated user's availability.
   *
   * <p>Requires [user
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with one of the following [authorization
   * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
   *
   * <p>- `https://www.googleapis.com/auth/chat.users.availability`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   Availability availability = Availability.newBuilder().build();
   *   FieldMask updateMask = FieldMask.newBuilder().build();
   *   Availability response = chatServiceClient.updateAvailability(availability, updateMask);
   * }
   * }</pre>
   *
   * @param availability Required. The availability to update.
   * @param updateMask Required. The list of fields to update. The only field that can be updated is
   *     `custom_status`.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final Availability updateAvailability(Availability availability, FieldMask updateMask) {
    UpdateAvailabilityRequest request =
        UpdateAvailabilityRequest.newBuilder()
            .setAvailability(availability)
            .setUpdateMask(updateMask)
            .build();
    return updateAvailability(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Updates availability information for a human user. Only the `custom_status` field can be
   * updated through this method.
   *
   * <p>This method only updates the authenticated user's availability.
   *
   * <p>Requires [user
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with one of the following [authorization
   * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
   *
   * <p>- `https://www.googleapis.com/auth/chat.users.availability`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   UpdateAvailabilityRequest request =
   *       UpdateAvailabilityRequest.newBuilder()
   *           .setAvailability(Availability.newBuilder().build())
   *           .setUpdateMask(FieldMask.newBuilder().build())
   *           .build();
   *   Availability response = chatServiceClient.updateAvailability(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final Availability updateAvailability(UpdateAvailabilityRequest request) {
    return updateAvailabilityCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code updateAvailability(...)} on
   * this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link ChatServiceSettings}.
   *
   * <p>Updates availability information for a human user. Only the `custom_status` field can be
   * updated through this method.
   *
   * <p>This method only updates the authenticated user's availability.
   *
   * <p>Requires [user
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with one of the following [authorization
   * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
   *
   * <p>- `https://www.googleapis.com/auth/chat.users.availability`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   UpdateAvailabilityRequest request =
   *       UpdateAvailabilityRequest.newBuilder()
   *           .setAvailability(Availability.newBuilder().build())
   *           .setUpdateMask(FieldMask.newBuilder().build())
   *           .build();
   *   ApiFuture<Availability> future =
   *       chatServiceClient.updateAvailabilityCallable().futureCall(request);
   *   // Do something.
   *   Availability response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<UpdateAvailabilityRequest, Availability> updateAvailabilityCallable() {
    return stub.updateAvailabilityCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an event from a Google Chat space. The [event
   * payload](https://developers.google.com/workspace/chat/api/reference/rest/v1/spaces.spaceEvents#SpaceEvent.FIELDS.oneof_payload)
   * contains the most recent version of the resource that changed. For example, if you request an
   * event about a new message but the message was later updated, the server returns the updated
   * `Message` resource in the event payload.
   *
   * <p>Note: The `permissionSettings` field is not returned in the Space object of the Space event
   * data for this request.
   *
   * <p>Supports the following types of
   * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize) with an
   * [authorization
   * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes)
   * appropriate for reading the requested data:
   *
   * <p>- [App
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
   * with [administrator approval](https://support.google.com/a?p=chat-app-auth) with one of the
   * following authorization scopes: - `https://www.googleapis.com/auth/chat.app.spaces` -
   * `https://www.googleapis.com/auth/chat.app.spaces.readonly` -
   * `https://www.googleapis.com/auth/chat.app.messages.readonly` -
   * `https://www.googleapis.com/auth/chat.app.memberships` -
   * `https://www.googleapis.com/auth/chat.app.memberships.readonly`
   *
   * <p>- [User
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with one of the following authorization scopes: -
   * `https://www.googleapis.com/auth/chat.spaces.readonly` -
   * `https://www.googleapis.com/auth/chat.spaces` -
   * `https://www.googleapis.com/auth/chat.messages.readonly` -
   * `https://www.googleapis.com/auth/chat.messages` -
   * `https://www.googleapis.com/auth/chat.messages.reactions.readonly` -
   * `https://www.googleapis.com/auth/chat.messages.reactions` -
   * `https://www.googleapis.com/auth/chat.memberships.readonly` -
   * `https://www.googleapis.com/auth/chat.memberships`
   *
   * <p>To get an event, the authenticated caller must be a member of the space.
   *
   * <p>For an example, see [Get details about an event from a Google Chat
   * space](https://developers.google.com/workspace/chat/get-space-event).
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   SpaceEventName name = SpaceEventName.of("[SPACE]", "[SPACE_EVENT]");
   *   SpaceEvent response = chatServiceClient.getSpaceEvent(name);
   * }
   * }</pre>
   *
   * @param name Required. The resource name of the space event.
   *     <p>Format: `spaces/{space}/spaceEvents/{spaceEvent}`
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SpaceEvent getSpaceEvent(@Nullable SpaceEventName name) {
    GetSpaceEventRequest request =
        GetSpaceEventRequest.newBuilder().setName(name == null ? null : name.toString()).build();
    return getSpaceEvent(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an event from a Google Chat space. The [event
   * payload](https://developers.google.com/workspace/chat/api/reference/rest/v1/spaces.spaceEvents#SpaceEvent.FIELDS.oneof_payload)
   * contains the most recent version of the resource that changed. For example, if you request an
   * event about a new message but the message was later updated, the server returns the updated
   * `Message` resource in the event payload.
   *
   * <p>Note: The `permissionSettings` field is not returned in the Space object of the Space event
   * data for this request.
   *
   * <p>Supports the following types of
   * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize) with an
   * [authorization
   * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes)
   * appropriate for reading the requested data:
   *
   * <p>- [App
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
   * with [administrator approval](https://support.google.com/a?p=chat-app-auth) with one of the
   * following authorization scopes: - `https://www.googleapis.com/auth/chat.app.spaces` -
   * `https://www.googleapis.com/auth/chat.app.spaces.readonly` -
   * `https://www.googleapis.com/auth/chat.app.messages.readonly` -
   * `https://www.googleapis.com/auth/chat.app.memberships` -
   * `https://www.googleapis.com/auth/chat.app.memberships.readonly`
   *
   * <p>- [User
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with one of the following authorization scopes: -
   * `https://www.googleapis.com/auth/chat.spaces.readonly` -
   * `https://www.googleapis.com/auth/chat.spaces` -
   * `https://www.googleapis.com/auth/chat.messages.readonly` -
   * `https://www.googleapis.com/auth/chat.messages` -
   * `https://www.googleapis.com/auth/chat.messages.reactions.readonly` -
   * `https://www.googleapis.com/auth/chat.messages.reactions` -
   * `https://www.googleapis.com/auth/chat.memberships.readonly` -
   * `https://www.googleapis.com/auth/chat.memberships`
   *
   * <p>To get an event, the authenticated caller must be a member of the space.
   *
   * <p>For an example, see [Get details about an event from a Google Chat
   * space](https://developers.google.com/workspace/chat/get-space-event).
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   String name = SpaceEventName.of("[SPACE]", "[SPACE_EVENT]").toString();
   *   SpaceEvent response = chatServiceClient.getSpaceEvent(name);
   * }
   * }</pre>
   *
   * @param name Required. The resource name of the space event.
   *     <p>Format: `spaces/{space}/spaceEvents/{spaceEvent}`
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SpaceEvent getSpaceEvent(String name) {
    GetSpaceEventRequest request = GetSpaceEventRequest.newBuilder().setName(name).build();
    return getSpaceEvent(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an event from a Google Chat space. The [event
   * payload](https://developers.google.com/workspace/chat/api/reference/rest/v1/spaces.spaceEvents#SpaceEvent.FIELDS.oneof_payload)
   * contains the most recent version of the resource that changed. For example, if you request an
   * event about a new message but the message was later updated, the server returns the updated
   * `Message` resource in the event payload.
   *
   * <p>Note: The `permissionSettings` field is not returned in the Space object of the Space event
   * data for this request.
   *
   * <p>Supports the following types of
   * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize) with an
   * [authorization
   * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes)
   * appropriate for reading the requested data:
   *
   * <p>- [App
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
   * with [administrator approval](https://support.google.com/a?p=chat-app-auth) with one of the
   * following authorization scopes: - `https://www.googleapis.com/auth/chat.app.spaces` -
   * `https://www.googleapis.com/auth/chat.app.spaces.readonly` -
   * `https://www.googleapis.com/auth/chat.app.messages.readonly` -
   * `https://www.googleapis.com/auth/chat.app.memberships` -
   * `https://www.googleapis.com/auth/chat.app.memberships.readonly`
   *
   * <p>- [User
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with one of the following authorization scopes: -
   * `https://www.googleapis.com/auth/chat.spaces.readonly` -
   * `https://www.googleapis.com/auth/chat.spaces` -
   * `https://www.googleapis.com/auth/chat.messages.readonly` -
   * `https://www.googleapis.com/auth/chat.messages` -
   * `https://www.googleapis.com/auth/chat.messages.reactions.readonly` -
   * `https://www.googleapis.com/auth/chat.messages.reactions` -
   * `https://www.googleapis.com/auth/chat.memberships.readonly` -
   * `https://www.googleapis.com/auth/chat.memberships`
   *
   * <p>To get an event, the authenticated caller must be a member of the space.
   *
   * <p>For an example, see [Get details about an event from a Google Chat
   * space](https://developers.google.com/workspace/chat/get-space-event).
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   GetSpaceEventRequest request =
   *       GetSpaceEventRequest.newBuilder()
   *           .setName(SpaceEventName.of("[SPACE]", "[SPACE_EVENT]").toString())
   *           .build();
   *   SpaceEvent response = chatServiceClient.getSpaceEvent(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SpaceEvent getSpaceEvent(GetSpaceEventRequest request) {
    return getSpaceEventCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code getSpaceEvent(...)} on this
   * client and configure <a href="https://docs.cloud.google.com/java/docs/client-retries">retries
   * or timeouts</a> through {@link ChatServiceSettings}.
   *
   * <p>Returns an event from a Google Chat space. The [event
   * payload](https://developers.google.com/workspace/chat/api/reference/rest/v1/spaces.spaceEvents#SpaceEvent.FIELDS.oneof_payload)
   * contains the most recent version of the resource that changed. For example, if you request an
   * event about a new message but the message was later updated, the server returns the updated
   * `Message` resource in the event payload.
   *
   * <p>Note: The `permissionSettings` field is not returned in the Space object of the Space event
   * data for this request.
   *
   * <p>Supports the following types of
   * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize) with an
   * [authorization
   * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes)
   * appropriate for reading the requested data:
   *
   * <p>- [App
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
   * with [administrator approval](https://support.google.com/a?p=chat-app-auth) with one of the
   * following authorization scopes: - `https://www.googleapis.com/auth/chat.app.spaces` -
   * `https://www.googleapis.com/auth/chat.app.spaces.readonly` -
   * `https://www.googleapis.com/auth/chat.app.messages.readonly` -
   * `https://www.googleapis.com/auth/chat.app.memberships` -
   * `https://www.googleapis.com/auth/chat.app.memberships.readonly`
   *
   * <p>- [User
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with one of the following authorization scopes: -
   * `https://www.googleapis.com/auth/chat.spaces.readonly` -
   * `https://www.googleapis.com/auth/chat.spaces` -
   * `https://www.googleapis.com/auth/chat.messages.readonly` -
   * `https://www.googleapis.com/auth/chat.messages` -
   * `https://www.googleapis.com/auth/chat.messages.reactions.readonly` -
   * `https://www.googleapis.com/auth/chat.messages.reactions` -
   * `https://www.googleapis.com/auth/chat.memberships.readonly` -
   * `https://www.googleapis.com/auth/chat.memberships`
   *
   * <p>To get an event, the authenticated caller must be a member of the space.
   *
   * <p>For an example, see [Get details about an event from a Google Chat
   * space](https://developers.google.com/workspace/chat/get-space-event).
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   GetSpaceEventRequest request =
   *       GetSpaceEventRequest.newBuilder()
   *           .setName(SpaceEventName.of("[SPACE]", "[SPACE_EVENT]").toString())
   *           .build();
   *   ApiFuture<SpaceEvent> future = chatServiceClient.getSpaceEventCallable().futureCall(request);
   *   // Do something.
   *   SpaceEvent response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<GetSpaceEventRequest, SpaceEvent> getSpaceEventCallable() {
    return stub.getSpaceEventCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists events from a Google Chat space. For each event, the
   * [payload](https://developers.google.com/workspace/chat/api/reference/rest/v1/spaces.spaceEvents#SpaceEvent.FIELDS.oneof_payload)
   * contains the most recent version of the Chat resource. For example, if you list events about
   * new space members, the server returns `Membership` resources that contain the latest membership
   * details. If new members were removed during the requested period, the event payload contains an
   * empty `Membership` resource.
   *
   * <p>Supports the following types of
   * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize) with an
   * [authorization
   * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes)
   * appropriate for reading the requested data:
   *
   * <p>- [App
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
   * with [administrator approval](https://support.google.com/a?p=chat-app-auth) with one of the
   * following authorization scopes: - `https://www.googleapis.com/auth/chat.app.spaces` -
   * `https://www.googleapis.com/auth/chat.app.spaces.readonly` -
   * `https://www.googleapis.com/auth/chat.app.messages.readonly` -
   * `https://www.googleapis.com/auth/chat.app.memberships` -
   * `https://www.googleapis.com/auth/chat.app.memberships.readonly`
   *
   * <p>- [User
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with one of the following authorization scopes: -
   * `https://www.googleapis.com/auth/chat.spaces.readonly` -
   * `https://www.googleapis.com/auth/chat.spaces` -
   * `https://www.googleapis.com/auth/chat.messages.readonly` -
   * `https://www.googleapis.com/auth/chat.messages` -
   * `https://www.googleapis.com/auth/chat.messages.reactions.readonly` -
   * `https://www.googleapis.com/auth/chat.messages.reactions` -
   * `https://www.googleapis.com/auth/chat.memberships.readonly` -
   * `https://www.googleapis.com/auth/chat.memberships`
   *
   * <p>To list events, the authenticated caller must be a member of the space.
   *
   * <p>For an example, see [List events from a Google Chat
   * space](https://developers.google.com/workspace/chat/list-space-events).
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   SpaceName parent = SpaceName.of("[SPACE]");
   *   String filter = "filter-1274492040";
   *   for (SpaceEvent element : chatServiceClient.listSpaceEvents(parent, filter).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. Resource name of the [Google Chat
   *     space](https://developers.google.com/workspace/chat/api/reference/rest/v1/spaces) where the
   *     events occurred.
   *     <p>Format: `spaces/{space}`.
   * @param filter Required. A query filter.
   *     <p>You must specify at least one event type (`event_type`) using the has `:` operator. To
   *     filter by multiple event types, use the `OR` operator. Omit batch event types in your
   *     filter. The request automatically returns any related batch events. For example, if you
   *     filter by new reactions (`google.workspace.chat.reaction.v1.created`), the server also
   *     returns batch new reactions events (`google.workspace.chat.reaction.v1.batchCreated`). For
   *     a list of supported event types, see the [`SpaceEvents` reference
   *     documentation](https://developers.google.com/workspace/chat/api/reference/rest/v1/spaces.spaceEvents#SpaceEvent.FIELDS.event_type).
   *     <p>Optionally, you can also filter by start time (`start_time`) and end time (`end_time`):
   *     <ul>
   *       <li>`start_time`: Exclusive timestamp from which to start listing space events. You can
   *           list events that occurred up to 28 days ago. If unspecified, lists space events from
   *           the past 28 days.
   *       <li>`end_time`: Inclusive timestamp until which space events are listed. If unspecified,
   *           lists events up to the time of the request.
   *     </ul>
   *     <p>To specify a start or end time, use the equals `=` operator and format in
   *     [RFC-3339](https://www.rfc-editor.org/rfc/rfc3339). To filter by both `start_time` and
   *     `end_time`, use the `AND` operator.
   *     <p>For example, the following queries are valid:
   *     <p>``` start_time="2023-08-23T19:20:33+00:00" AND end_time="2023-08-23T19:21:54+00:00" ```
   *     ``` start_time="2023-08-23T19:20:33+00:00" AND
   *     (event_types:"google.workspace.chat.space.v1.updated" OR
   *     event_types:"google.workspace.chat.message.v1.created") ```
   *     <p>The following queries are invalid:
   *     <p>``` start_time="2023-08-23T19:20:33+00:00" OR end_time="2023-08-23T19:21:54+00:00" ```
   *     ``` event_types:"google.workspace.chat.space.v1.updated" AND
   *     event_types:"google.workspace.chat.message.v1.created" ```
   *     <p>Invalid queries are rejected by the server with an `INVALID_ARGUMENT` error.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListSpaceEventsPagedResponse listSpaceEvents(
      @Nullable SpaceName parent, String filter) {
    ListSpaceEventsRequest request =
        ListSpaceEventsRequest.newBuilder()
            .setParent(parent == null ? null : parent.toString())
            .setFilter(filter)
            .build();
    return listSpaceEvents(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists events from a Google Chat space. For each event, the
   * [payload](https://developers.google.com/workspace/chat/api/reference/rest/v1/spaces.spaceEvents#SpaceEvent.FIELDS.oneof_payload)
   * contains the most recent version of the Chat resource. For example, if you list events about
   * new space members, the server returns `Membership` resources that contain the latest membership
   * details. If new members were removed during the requested period, the event payload contains an
   * empty `Membership` resource.
   *
   * <p>Supports the following types of
   * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize) with an
   * [authorization
   * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes)
   * appropriate for reading the requested data:
   *
   * <p>- [App
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
   * with [administrator approval](https://support.google.com/a?p=chat-app-auth) with one of the
   * following authorization scopes: - `https://www.googleapis.com/auth/chat.app.spaces` -
   * `https://www.googleapis.com/auth/chat.app.spaces.readonly` -
   * `https://www.googleapis.com/auth/chat.app.messages.readonly` -
   * `https://www.googleapis.com/auth/chat.app.memberships` -
   * `https://www.googleapis.com/auth/chat.app.memberships.readonly`
   *
   * <p>- [User
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with one of the following authorization scopes: -
   * `https://www.googleapis.com/auth/chat.spaces.readonly` -
   * `https://www.googleapis.com/auth/chat.spaces` -
   * `https://www.googleapis.com/auth/chat.messages.readonly` -
   * `https://www.googleapis.com/auth/chat.messages` -
   * `https://www.googleapis.com/auth/chat.messages.reactions.readonly` -
   * `https://www.googleapis.com/auth/chat.messages.reactions` -
   * `https://www.googleapis.com/auth/chat.memberships.readonly` -
   * `https://www.googleapis.com/auth/chat.memberships`
   *
   * <p>To list events, the authenticated caller must be a member of the space.
   *
   * <p>For an example, see [List events from a Google Chat
   * space](https://developers.google.com/workspace/chat/list-space-events).
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   String parent = SpaceName.of("[SPACE]").toString();
   *   String filter = "filter-1274492040";
   *   for (SpaceEvent element : chatServiceClient.listSpaceEvents(parent, filter).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. Resource name of the [Google Chat
   *     space](https://developers.google.com/workspace/chat/api/reference/rest/v1/spaces) where the
   *     events occurred.
   *     <p>Format: `spaces/{space}`.
   * @param filter Required. A query filter.
   *     <p>You must specify at least one event type (`event_type`) using the has `:` operator. To
   *     filter by multiple event types, use the `OR` operator. Omit batch event types in your
   *     filter. The request automatically returns any related batch events. For example, if you
   *     filter by new reactions (`google.workspace.chat.reaction.v1.created`), the server also
   *     returns batch new reactions events (`google.workspace.chat.reaction.v1.batchCreated`). For
   *     a list of supported event types, see the [`SpaceEvents` reference
   *     documentation](https://developers.google.com/workspace/chat/api/reference/rest/v1/spaces.spaceEvents#SpaceEvent.FIELDS.event_type).
   *     <p>Optionally, you can also filter by start time (`start_time`) and end time (`end_time`):
   *     <ul>
   *       <li>`start_time`: Exclusive timestamp from which to start listing space events. You can
   *           list events that occurred up to 28 days ago. If unspecified, lists space events from
   *           the past 28 days.
   *       <li>`end_time`: Inclusive timestamp until which space events are listed. If unspecified,
   *           lists events up to the time of the request.
   *     </ul>
   *     <p>To specify a start or end time, use the equals `=` operator and format in
   *     [RFC-3339](https://www.rfc-editor.org/rfc/rfc3339). To filter by both `start_time` and
   *     `end_time`, use the `AND` operator.
   *     <p>For example, the following queries are valid:
   *     <p>``` start_time="2023-08-23T19:20:33+00:00" AND end_time="2023-08-23T19:21:54+00:00" ```
   *     ``` start_time="2023-08-23T19:20:33+00:00" AND
   *     (event_types:"google.workspace.chat.space.v1.updated" OR
   *     event_types:"google.workspace.chat.message.v1.created") ```
   *     <p>The following queries are invalid:
   *     <p>``` start_time="2023-08-23T19:20:33+00:00" OR end_time="2023-08-23T19:21:54+00:00" ```
   *     ``` event_types:"google.workspace.chat.space.v1.updated" AND
   *     event_types:"google.workspace.chat.message.v1.created" ```
   *     <p>Invalid queries are rejected by the server with an `INVALID_ARGUMENT` error.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListSpaceEventsPagedResponse listSpaceEvents(String parent, String filter) {
    ListSpaceEventsRequest request =
        ListSpaceEventsRequest.newBuilder().setParent(parent).setFilter(filter).build();
    return listSpaceEvents(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists events from a Google Chat space. For each event, the
   * [payload](https://developers.google.com/workspace/chat/api/reference/rest/v1/spaces.spaceEvents#SpaceEvent.FIELDS.oneof_payload)
   * contains the most recent version of the Chat resource. For example, if you list events about
   * new space members, the server returns `Membership` resources that contain the latest membership
   * details. If new members were removed during the requested period, the event payload contains an
   * empty `Membership` resource.
   *
   * <p>Supports the following types of
   * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize) with an
   * [authorization
   * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes)
   * appropriate for reading the requested data:
   *
   * <p>- [App
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
   * with [administrator approval](https://support.google.com/a?p=chat-app-auth) with one of the
   * following authorization scopes: - `https://www.googleapis.com/auth/chat.app.spaces` -
   * `https://www.googleapis.com/auth/chat.app.spaces.readonly` -
   * `https://www.googleapis.com/auth/chat.app.messages.readonly` -
   * `https://www.googleapis.com/auth/chat.app.memberships` -
   * `https://www.googleapis.com/auth/chat.app.memberships.readonly`
   *
   * <p>- [User
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with one of the following authorization scopes: -
   * `https://www.googleapis.com/auth/chat.spaces.readonly` -
   * `https://www.googleapis.com/auth/chat.spaces` -
   * `https://www.googleapis.com/auth/chat.messages.readonly` -
   * `https://www.googleapis.com/auth/chat.messages` -
   * `https://www.googleapis.com/auth/chat.messages.reactions.readonly` -
   * `https://www.googleapis.com/auth/chat.messages.reactions` -
   * `https://www.googleapis.com/auth/chat.memberships.readonly` -
   * `https://www.googleapis.com/auth/chat.memberships`
   *
   * <p>To list events, the authenticated caller must be a member of the space.
   *
   * <p>For an example, see [List events from a Google Chat
   * space](https://developers.google.com/workspace/chat/list-space-events).
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   ListSpaceEventsRequest request =
   *       ListSpaceEventsRequest.newBuilder()
   *           .setParent(SpaceName.of("[SPACE]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .build();
   *   for (SpaceEvent element : chatServiceClient.listSpaceEvents(request).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListSpaceEventsPagedResponse listSpaceEvents(ListSpaceEventsRequest request) {
    return listSpaceEventsPagedCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists events from a Google Chat space. For each event, the
   * [payload](https://developers.google.com/workspace/chat/api/reference/rest/v1/spaces.spaceEvents#SpaceEvent.FIELDS.oneof_payload)
   * contains the most recent version of the Chat resource. For example, if you list events about
   * new space members, the server returns `Membership` resources that contain the latest membership
   * details. If new members were removed during the requested period, the event payload contains an
   * empty `Membership` resource.
   *
   * <p>Supports the following types of
   * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize) with an
   * [authorization
   * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes)
   * appropriate for reading the requested data:
   *
   * <p>- [App
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
   * with [administrator approval](https://support.google.com/a?p=chat-app-auth) with one of the
   * following authorization scopes: - `https://www.googleapis.com/auth/chat.app.spaces` -
   * `https://www.googleapis.com/auth/chat.app.spaces.readonly` -
   * `https://www.googleapis.com/auth/chat.app.messages.readonly` -
   * `https://www.googleapis.com/auth/chat.app.memberships` -
   * `https://www.googleapis.com/auth/chat.app.memberships.readonly`
   *
   * <p>- [User
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with one of the following authorization scopes: -
   * `https://www.googleapis.com/auth/chat.spaces.readonly` -
   * `https://www.googleapis.com/auth/chat.spaces` -
   * `https://www.googleapis.com/auth/chat.messages.readonly` -
   * `https://www.googleapis.com/auth/chat.messages` -
   * `https://www.googleapis.com/auth/chat.messages.reactions.readonly` -
   * `https://www.googleapis.com/auth/chat.messages.reactions` -
   * `https://www.googleapis.com/auth/chat.memberships.readonly` -
   * `https://www.googleapis.com/auth/chat.memberships`
   *
   * <p>To list events, the authenticated caller must be a member of the space.
   *
   * <p>For an example, see [List events from a Google Chat
   * space](https://developers.google.com/workspace/chat/list-space-events).
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   ListSpaceEventsRequest request =
   *       ListSpaceEventsRequest.newBuilder()
   *           .setParent(SpaceName.of("[SPACE]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .build();
   *   ApiFuture<SpaceEvent> future =
   *       chatServiceClient.listSpaceEventsPagedCallable().futureCall(request);
   *   // Do something.
   *   for (SpaceEvent element : future.get().iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   */
  public final UnaryCallable<ListSpaceEventsRequest, ListSpaceEventsPagedResponse>
      listSpaceEventsPagedCallable() {
    return stub.listSpaceEventsPagedCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that fetches a single unpaged response without automatic pagination. For most use cases, prefer
   * {@code listSpaceEvents(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link ChatServiceSettings}.
   *
   * <p>Lists events from a Google Chat space. For each event, the
   * [payload](https://developers.google.com/workspace/chat/api/reference/rest/v1/spaces.spaceEvents#SpaceEvent.FIELDS.oneof_payload)
   * contains the most recent version of the Chat resource. For example, if you list events about
   * new space members, the server returns `Membership` resources that contain the latest membership
   * details. If new members were removed during the requested period, the event payload contains an
   * empty `Membership` resource.
   *
   * <p>Supports the following types of
   * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize) with an
   * [authorization
   * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes)
   * appropriate for reading the requested data:
   *
   * <p>- [App
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
   * with [administrator approval](https://support.google.com/a?p=chat-app-auth) with one of the
   * following authorization scopes: - `https://www.googleapis.com/auth/chat.app.spaces` -
   * `https://www.googleapis.com/auth/chat.app.spaces.readonly` -
   * `https://www.googleapis.com/auth/chat.app.messages.readonly` -
   * `https://www.googleapis.com/auth/chat.app.memberships` -
   * `https://www.googleapis.com/auth/chat.app.memberships.readonly`
   *
   * <p>- [User
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with one of the following authorization scopes: -
   * `https://www.googleapis.com/auth/chat.spaces.readonly` -
   * `https://www.googleapis.com/auth/chat.spaces` -
   * `https://www.googleapis.com/auth/chat.messages.readonly` -
   * `https://www.googleapis.com/auth/chat.messages` -
   * `https://www.googleapis.com/auth/chat.messages.reactions.readonly` -
   * `https://www.googleapis.com/auth/chat.messages.reactions` -
   * `https://www.googleapis.com/auth/chat.memberships.readonly` -
   * `https://www.googleapis.com/auth/chat.memberships`
   *
   * <p>To list events, the authenticated caller must be a member of the space.
   *
   * <p>For an example, see [List events from a Google Chat
   * space](https://developers.google.com/workspace/chat/list-space-events).
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   ListSpaceEventsRequest request =
   *       ListSpaceEventsRequest.newBuilder()
   *           .setParent(SpaceName.of("[SPACE]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .build();
   *   while (true) {
   *     ListSpaceEventsResponse response =
   *         chatServiceClient.listSpaceEventsCallable().call(request);
   *     for (SpaceEvent element : response.getSpaceEventsList()) {
   *       // doThingsWith(element);
   *     }
   *     String nextPageToken = response.getNextPageToken();
   *     if (!Strings.isNullOrEmpty(nextPageToken)) {
   *       request = request.toBuilder().setPageToken(nextPageToken).build();
   *     } else {
   *       break;
   *     }
   *   }
   * }
   * }</pre>
   */
  public final UnaryCallable<ListSpaceEventsRequest, ListSpaceEventsResponse>
      listSpaceEventsCallable() {
    return stub.listSpaceEventsCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Gets the space notification setting. For an example, see [Get the caller's space notification
   * setting](https://developers.google.com/workspace/chat/get-space-notification-setting).
   *
   * <p>Requires [user
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with the [authorization
   * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
   *
   * <p>- `https://www.googleapis.com/auth/chat.users.spacesettings`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   SpaceNotificationSettingName name = SpaceNotificationSettingName.of("[USER]", "[SPACE]");
   *   SpaceNotificationSetting response = chatServiceClient.getSpaceNotificationSetting(name);
   * }
   * }</pre>
   *
   * @param name Required. Format: users/{user}/spaces/{space}/spaceNotificationSetting
   *     <p>- `users/me/spaces/{space}/spaceNotificationSetting`, OR -
   *     `users/user{@literal @}example.com/spaces/{space}/spaceNotificationSetting`, OR -
   *     `users/123456789/spaces/{space}/spaceNotificationSetting`. Note: Only the caller's user id
   *     or email is allowed in the path.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SpaceNotificationSetting getSpaceNotificationSetting(
      @Nullable SpaceNotificationSettingName name) {
    GetSpaceNotificationSettingRequest request =
        GetSpaceNotificationSettingRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .build();
    return getSpaceNotificationSetting(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Gets the space notification setting. For an example, see [Get the caller's space notification
   * setting](https://developers.google.com/workspace/chat/get-space-notification-setting).
   *
   * <p>Requires [user
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with the [authorization
   * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
   *
   * <p>- `https://www.googleapis.com/auth/chat.users.spacesettings`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   String name = SpaceNotificationSettingName.of("[USER]", "[SPACE]").toString();
   *   SpaceNotificationSetting response = chatServiceClient.getSpaceNotificationSetting(name);
   * }
   * }</pre>
   *
   * @param name Required. Format: users/{user}/spaces/{space}/spaceNotificationSetting
   *     <p>- `users/me/spaces/{space}/spaceNotificationSetting`, OR -
   *     `users/user{@literal @}example.com/spaces/{space}/spaceNotificationSetting`, OR -
   *     `users/123456789/spaces/{space}/spaceNotificationSetting`. Note: Only the caller's user id
   *     or email is allowed in the path.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SpaceNotificationSetting getSpaceNotificationSetting(String name) {
    GetSpaceNotificationSettingRequest request =
        GetSpaceNotificationSettingRequest.newBuilder().setName(name).build();
    return getSpaceNotificationSetting(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Gets the space notification setting. For an example, see [Get the caller's space notification
   * setting](https://developers.google.com/workspace/chat/get-space-notification-setting).
   *
   * <p>Requires [user
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with the [authorization
   * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
   *
   * <p>- `https://www.googleapis.com/auth/chat.users.spacesettings`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   GetSpaceNotificationSettingRequest request =
   *       GetSpaceNotificationSettingRequest.newBuilder()
   *           .setName(SpaceNotificationSettingName.of("[USER]", "[SPACE]").toString())
   *           .build();
   *   SpaceNotificationSetting response = chatServiceClient.getSpaceNotificationSetting(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SpaceNotificationSetting getSpaceNotificationSetting(
      GetSpaceNotificationSettingRequest request) {
    return getSpaceNotificationSettingCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code
   * getSpaceNotificationSetting(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link ChatServiceSettings}.
   *
   * <p>Gets the space notification setting. For an example, see [Get the caller's space
   * notification
   * setting](https://developers.google.com/workspace/chat/get-space-notification-setting).
   *
   * <p>Requires [user
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with the [authorization
   * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
   *
   * <p>- `https://www.googleapis.com/auth/chat.users.spacesettings`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   GetSpaceNotificationSettingRequest request =
   *       GetSpaceNotificationSettingRequest.newBuilder()
   *           .setName(SpaceNotificationSettingName.of("[USER]", "[SPACE]").toString())
   *           .build();
   *   ApiFuture<SpaceNotificationSetting> future =
   *       chatServiceClient.getSpaceNotificationSettingCallable().futureCall(request);
   *   // Do something.
   *   SpaceNotificationSetting response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<GetSpaceNotificationSettingRequest, SpaceNotificationSetting>
      getSpaceNotificationSettingCallable() {
    return stub.getSpaceNotificationSettingCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Updates the space notification setting. For an example, see [Update the caller's space
   * notification
   * setting](https://developers.google.com/workspace/chat/update-space-notification-setting).
   *
   * <p>Requires [user
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with the [authorization
   * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
   *
   * <p>- `https://www.googleapis.com/auth/chat.users.spacesettings`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   SpaceNotificationSetting spaceNotificationSetting =
   *       SpaceNotificationSetting.newBuilder().build();
   *   FieldMask updateMask = FieldMask.newBuilder().build();
   *   SpaceNotificationSetting response =
   *       chatServiceClient.updateSpaceNotificationSetting(spaceNotificationSetting, updateMask);
   * }
   * }</pre>
   *
   * @param spaceNotificationSetting Required. The resource name for the space notification settings
   *     must be populated in the form of `users/{user}/spaces/{space}/spaceNotificationSetting`.
   *     Only fields specified by `update_mask` are updated.
   * @param updateMask Required. Supported field paths:
   *     <p>- `notification_setting`
   *     <p>- `mute_setting`
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SpaceNotificationSetting updateSpaceNotificationSetting(
      SpaceNotificationSetting spaceNotificationSetting, FieldMask updateMask) {
    UpdateSpaceNotificationSettingRequest request =
        UpdateSpaceNotificationSettingRequest.newBuilder()
            .setSpaceNotificationSetting(spaceNotificationSetting)
            .setUpdateMask(updateMask)
            .build();
    return updateSpaceNotificationSetting(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Updates the space notification setting. For an example, see [Update the caller's space
   * notification
   * setting](https://developers.google.com/workspace/chat/update-space-notification-setting).
   *
   * <p>Requires [user
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with the [authorization
   * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
   *
   * <p>- `https://www.googleapis.com/auth/chat.users.spacesettings`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   UpdateSpaceNotificationSettingRequest request =
   *       UpdateSpaceNotificationSettingRequest.newBuilder()
   *           .setSpaceNotificationSetting(SpaceNotificationSetting.newBuilder().build())
   *           .setUpdateMask(FieldMask.newBuilder().build())
   *           .build();
   *   SpaceNotificationSetting response = chatServiceClient.updateSpaceNotificationSetting(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SpaceNotificationSetting updateSpaceNotificationSetting(
      UpdateSpaceNotificationSettingRequest request) {
    return updateSpaceNotificationSettingCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code
   * updateSpaceNotificationSetting(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link ChatServiceSettings}.
   *
   * <p>Updates the space notification setting. For an example, see [Update the caller's space
   * notification
   * setting](https://developers.google.com/workspace/chat/update-space-notification-setting).
   *
   * <p>Requires [user
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with the [authorization
   * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
   *
   * <p>- `https://www.googleapis.com/auth/chat.users.spacesettings`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   UpdateSpaceNotificationSettingRequest request =
   *       UpdateSpaceNotificationSettingRequest.newBuilder()
   *           .setSpaceNotificationSetting(SpaceNotificationSetting.newBuilder().build())
   *           .setUpdateMask(FieldMask.newBuilder().build())
   *           .build();
   *   ApiFuture<SpaceNotificationSetting> future =
   *       chatServiceClient.updateSpaceNotificationSettingCallable().futureCall(request);
   *   // Do something.
   *   SpaceNotificationSetting response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<UpdateSpaceNotificationSettingRequest, SpaceNotificationSetting>
      updateSpaceNotificationSettingCallable() {
    return stub.updateSpaceNotificationSettingCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Creates a section in Google Chat. Sections help users group conversations and customize the
   * list of spaces displayed in Chat navigation panel. Only sections of type `CUSTOM_SECTION` can
   * be created. For details, see [Create and organize sections in Google
   * Chat](https://support.google.com/chat/answer/16059854).
   *
   * <p>Requires [user
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with the [authorization
   * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
   *
   * <p>- `https://www.googleapis.com/auth/chat.users.sections`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   UserName parent = UserName.of("[USER]");
   *   Section section = Section.newBuilder().build();
   *   Section response = chatServiceClient.createSection(parent, section);
   * }
   * }</pre>
   *
   * @param parent Required. The parent resource name where the section is created.
   *     <p>Format: `users/{user}`
   * @param section Required. The section to create.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final Section createSection(@Nullable UserName parent, Section section) {
    CreateSectionRequest request =
        CreateSectionRequest.newBuilder()
            .setParent(parent == null ? null : parent.toString())
            .setSection(section)
            .build();
    return createSection(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Creates a section in Google Chat. Sections help users group conversations and customize the
   * list of spaces displayed in Chat navigation panel. Only sections of type `CUSTOM_SECTION` can
   * be created. For details, see [Create and organize sections in Google
   * Chat](https://support.google.com/chat/answer/16059854).
   *
   * <p>Requires [user
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with the [authorization
   * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
   *
   * <p>- `https://www.googleapis.com/auth/chat.users.sections`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   String parent = UserName.of("[USER]").toString();
   *   Section section = Section.newBuilder().build();
   *   Section response = chatServiceClient.createSection(parent, section);
   * }
   * }</pre>
   *
   * @param parent Required. The parent resource name where the section is created.
   *     <p>Format: `users/{user}`
   * @param section Required. The section to create.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final Section createSection(String parent, Section section) {
    CreateSectionRequest request =
        CreateSectionRequest.newBuilder().setParent(parent).setSection(section).build();
    return createSection(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Creates a section in Google Chat. Sections help users group conversations and customize the
   * list of spaces displayed in Chat navigation panel. Only sections of type `CUSTOM_SECTION` can
   * be created. For details, see [Create and organize sections in Google
   * Chat](https://support.google.com/chat/answer/16059854).
   *
   * <p>Requires [user
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with the [authorization
   * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
   *
   * <p>- `https://www.googleapis.com/auth/chat.users.sections`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   CreateSectionRequest request =
   *       CreateSectionRequest.newBuilder()
   *           .setParent(UserName.of("[USER]").toString())
   *           .setSection(Section.newBuilder().build())
   *           .build();
   *   Section response = chatServiceClient.createSection(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final Section createSection(CreateSectionRequest request) {
    return createSectionCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code createSection(...)} on this
   * client and configure <a href="https://docs.cloud.google.com/java/docs/client-retries">retries
   * or timeouts</a> through {@link ChatServiceSettings}.
   *
   * <p>Creates a section in Google Chat. Sections help users group conversations and customize the
   * list of spaces displayed in Chat navigation panel. Only sections of type `CUSTOM_SECTION` can
   * be created. For details, see [Create and organize sections in Google
   * Chat](https://support.google.com/chat/answer/16059854).
   *
   * <p>Requires [user
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with the [authorization
   * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
   *
   * <p>- `https://www.googleapis.com/auth/chat.users.sections`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   CreateSectionRequest request =
   *       CreateSectionRequest.newBuilder()
   *           .setParent(UserName.of("[USER]").toString())
   *           .setSection(Section.newBuilder().build())
   *           .build();
   *   ApiFuture<Section> future = chatServiceClient.createSectionCallable().futureCall(request);
   *   // Do something.
   *   Section response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<CreateSectionRequest, Section> createSectionCallable() {
    return stub.createSectionCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Deletes a section of type `CUSTOM_SECTION`.
   *
   * <p>If the section contains items, such as spaces, the items are moved to Google Chat's default
   * sections and are not deleted.
   *
   * <p>For details, see [Create and organize sections in Google
   * Chat](https://support.google.com/chat/answer/16059854).
   *
   * <p>Requires [user
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with the [authorization
   * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
   *
   * <p>- `https://www.googleapis.com/auth/chat.users.sections`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   SectionName name = SectionName.of("[USER]", "[SECTION]");
   *   chatServiceClient.deleteSection(name);
   * }
   * }</pre>
   *
   * @param name Required. The name of the section to delete.
   *     <p>Format: `users/{user}/sections/{section}`
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final void deleteSection(@Nullable SectionName name) {
    DeleteSectionRequest request =
        DeleteSectionRequest.newBuilder().setName(name == null ? null : name.toString()).build();
    deleteSection(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Deletes a section of type `CUSTOM_SECTION`.
   *
   * <p>If the section contains items, such as spaces, the items are moved to Google Chat's default
   * sections and are not deleted.
   *
   * <p>For details, see [Create and organize sections in Google
   * Chat](https://support.google.com/chat/answer/16059854).
   *
   * <p>Requires [user
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with the [authorization
   * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
   *
   * <p>- `https://www.googleapis.com/auth/chat.users.sections`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   String name = SectionName.of("[USER]", "[SECTION]").toString();
   *   chatServiceClient.deleteSection(name);
   * }
   * }</pre>
   *
   * @param name Required. The name of the section to delete.
   *     <p>Format: `users/{user}/sections/{section}`
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final void deleteSection(String name) {
    DeleteSectionRequest request = DeleteSectionRequest.newBuilder().setName(name).build();
    deleteSection(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Deletes a section of type `CUSTOM_SECTION`.
   *
   * <p>If the section contains items, such as spaces, the items are moved to Google Chat's default
   * sections and are not deleted.
   *
   * <p>For details, see [Create and organize sections in Google
   * Chat](https://support.google.com/chat/answer/16059854).
   *
   * <p>Requires [user
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with the [authorization
   * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
   *
   * <p>- `https://www.googleapis.com/auth/chat.users.sections`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   DeleteSectionRequest request =
   *       DeleteSectionRequest.newBuilder()
   *           .setName(SectionName.of("[USER]", "[SECTION]").toString())
   *           .build();
   *   chatServiceClient.deleteSection(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final void deleteSection(DeleteSectionRequest request) {
    deleteSectionCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code deleteSection(...)} on this
   * client and configure <a href="https://docs.cloud.google.com/java/docs/client-retries">retries
   * or timeouts</a> through {@link ChatServiceSettings}.
   *
   * <p>Deletes a section of type `CUSTOM_SECTION`.
   *
   * <p>If the section contains items, such as spaces, the items are moved to Google Chat's default
   * sections and are not deleted.
   *
   * <p>For details, see [Create and organize sections in Google
   * Chat](https://support.google.com/chat/answer/16059854).
   *
   * <p>Requires [user
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with the [authorization
   * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
   *
   * <p>- `https://www.googleapis.com/auth/chat.users.sections`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   DeleteSectionRequest request =
   *       DeleteSectionRequest.newBuilder()
   *           .setName(SectionName.of("[USER]", "[SECTION]").toString())
   *           .build();
   *   ApiFuture<Empty> future = chatServiceClient.deleteSectionCallable().futureCall(request);
   *   // Do something.
   *   future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<DeleteSectionRequest, Empty> deleteSectionCallable() {
    return stub.deleteSectionCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Updates a section. Only sections of type `CUSTOM_SECTION` can be updated. For details, see
   * [Create and organize sections in Google Chat](https://support.google.com/chat/answer/16059854).
   *
   * <p>Requires [user
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with the [authorization
   * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
   *
   * <p>- `https://www.googleapis.com/auth/chat.users.sections`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   Section section = Section.newBuilder().build();
   *   FieldMask updateMask = FieldMask.newBuilder().build();
   *   Section response = chatServiceClient.updateSection(section, updateMask);
   * }
   * }</pre>
   *
   * @param section Required. The section to update.
   * @param updateMask Required. The mask to specify which fields to update.
   *     <p>Currently supported field paths:
   *     <p>- `display_name`
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final Section updateSection(Section section, FieldMask updateMask) {
    UpdateSectionRequest request =
        UpdateSectionRequest.newBuilder().setSection(section).setUpdateMask(updateMask).build();
    return updateSection(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Updates a section. Only sections of type `CUSTOM_SECTION` can be updated. For details, see
   * [Create and organize sections in Google Chat](https://support.google.com/chat/answer/16059854).
   *
   * <p>Requires [user
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with the [authorization
   * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
   *
   * <p>- `https://www.googleapis.com/auth/chat.users.sections`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   UpdateSectionRequest request =
   *       UpdateSectionRequest.newBuilder()
   *           .setSection(Section.newBuilder().build())
   *           .setUpdateMask(FieldMask.newBuilder().build())
   *           .build();
   *   Section response = chatServiceClient.updateSection(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final Section updateSection(UpdateSectionRequest request) {
    return updateSectionCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code updateSection(...)} on this
   * client and configure <a href="https://docs.cloud.google.com/java/docs/client-retries">retries
   * or timeouts</a> through {@link ChatServiceSettings}.
   *
   * <p>Updates a section. Only sections of type `CUSTOM_SECTION` can be updated. For details, see
   * [Create and organize sections in Google Chat](https://support.google.com/chat/answer/16059854).
   *
   * <p>Requires [user
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with the [authorization
   * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
   *
   * <p>- `https://www.googleapis.com/auth/chat.users.sections`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   UpdateSectionRequest request =
   *       UpdateSectionRequest.newBuilder()
   *           .setSection(Section.newBuilder().build())
   *           .setUpdateMask(FieldMask.newBuilder().build())
   *           .build();
   *   ApiFuture<Section> future = chatServiceClient.updateSectionCallable().futureCall(request);
   *   // Do something.
   *   Section response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<UpdateSectionRequest, Section> updateSectionCallable() {
    return stub.updateSectionCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists sections available to the Chat user. Sections help users group their conversations and
   * customize the list of spaces displayed in Chat navigation panel. For details, see [Create and
   * organize sections in Google Chat](https://support.google.com/chat/answer/16059854).
   *
   * <p>Requires [user
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with the [authorization
   * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
   *
   * <p>- `https://www.googleapis.com/auth/chat.users.sections` -
   * `https://www.googleapis.com/auth/chat.users.sections.readonly`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   UserName parent = UserName.of("[USER]");
   *   for (Section element : chatServiceClient.listSections(parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. The parent, which is the user resource name that owns this collection
   *     of sections. Only supports listing sections for the calling user. To refer to the calling
   *     user, set one of the following:
   *     <p>- The `me` alias. For example, `users/me`.
   *     <p>- Their Workspace email address. For example, `users/user{@literal @}example.com`.
   *     <p>- Their user id. For example, `users/123456789`.
   *     <p>Format: `users/{user}`
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListSectionsPagedResponse listSections(@Nullable UserName parent) {
    ListSectionsRequest request =
        ListSectionsRequest.newBuilder()
            .setParent(parent == null ? null : parent.toString())
            .build();
    return listSections(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists sections available to the Chat user. Sections help users group their conversations and
   * customize the list of spaces displayed in Chat navigation panel. For details, see [Create and
   * organize sections in Google Chat](https://support.google.com/chat/answer/16059854).
   *
   * <p>Requires [user
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with the [authorization
   * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
   *
   * <p>- `https://www.googleapis.com/auth/chat.users.sections` -
   * `https://www.googleapis.com/auth/chat.users.sections.readonly`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   String parent = UserName.of("[USER]").toString();
   *   for (Section element : chatServiceClient.listSections(parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. The parent, which is the user resource name that owns this collection
   *     of sections. Only supports listing sections for the calling user. To refer to the calling
   *     user, set one of the following:
   *     <p>- The `me` alias. For example, `users/me`.
   *     <p>- Their Workspace email address. For example, `users/user{@literal @}example.com`.
   *     <p>- Their user id. For example, `users/123456789`.
   *     <p>Format: `users/{user}`
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListSectionsPagedResponse listSections(String parent) {
    ListSectionsRequest request = ListSectionsRequest.newBuilder().setParent(parent).build();
    return listSections(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists sections available to the Chat user. Sections help users group their conversations and
   * customize the list of spaces displayed in Chat navigation panel. For details, see [Create and
   * organize sections in Google Chat](https://support.google.com/chat/answer/16059854).
   *
   * <p>Requires [user
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with the [authorization
   * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
   *
   * <p>- `https://www.googleapis.com/auth/chat.users.sections` -
   * `https://www.googleapis.com/auth/chat.users.sections.readonly`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   ListSectionsRequest request =
   *       ListSectionsRequest.newBuilder()
   *           .setParent(UserName.of("[USER]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .build();
   *   for (Section element : chatServiceClient.listSections(request).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListSectionsPagedResponse listSections(ListSectionsRequest request) {
    return listSectionsPagedCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists sections available to the Chat user. Sections help users group their conversations and
   * customize the list of spaces displayed in Chat navigation panel. For details, see [Create and
   * organize sections in Google Chat](https://support.google.com/chat/answer/16059854).
   *
   * <p>Requires [user
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with the [authorization
   * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
   *
   * <p>- `https://www.googleapis.com/auth/chat.users.sections` -
   * `https://www.googleapis.com/auth/chat.users.sections.readonly`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   ListSectionsRequest request =
   *       ListSectionsRequest.newBuilder()
   *           .setParent(UserName.of("[USER]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .build();
   *   ApiFuture<Section> future = chatServiceClient.listSectionsPagedCallable().futureCall(request);
   *   // Do something.
   *   for (Section element : future.get().iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   */
  public final UnaryCallable<ListSectionsRequest, ListSectionsPagedResponse>
      listSectionsPagedCallable() {
    return stub.listSectionsPagedCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that fetches a single unpaged response without automatic pagination. For most use cases, prefer
   * {@code listSections(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link ChatServiceSettings}.
   *
   * <p>Lists sections available to the Chat user. Sections help users group their conversations and
   * customize the list of spaces displayed in Chat navigation panel. For details, see [Create and
   * organize sections in Google Chat](https://support.google.com/chat/answer/16059854).
   *
   * <p>Requires [user
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with the [authorization
   * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
   *
   * <p>- `https://www.googleapis.com/auth/chat.users.sections` -
   * `https://www.googleapis.com/auth/chat.users.sections.readonly`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   ListSectionsRequest request =
   *       ListSectionsRequest.newBuilder()
   *           .setParent(UserName.of("[USER]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .build();
   *   while (true) {
   *     ListSectionsResponse response = chatServiceClient.listSectionsCallable().call(request);
   *     for (Section element : response.getSectionsList()) {
   *       // doThingsWith(element);
   *     }
   *     String nextPageToken = response.getNextPageToken();
   *     if (!Strings.isNullOrEmpty(nextPageToken)) {
   *       request = request.toBuilder().setPageToken(nextPageToken).build();
   *     } else {
   *       break;
   *     }
   *   }
   * }
   * }</pre>
   */
  public final UnaryCallable<ListSectionsRequest, ListSectionsResponse> listSectionsCallable() {
    return stub.listSectionsCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Changes the sort order of a section. For details, see [Create and organize sections in Google
   * Chat](https://support.google.com/chat/answer/16059854).
   *
   * <p>Requires [user
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with the [authorization
   * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
   *
   * <p>- `https://www.googleapis.com/auth/chat.users.sections`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   PositionSectionRequest request =
   *       PositionSectionRequest.newBuilder()
   *           .setName(SectionName.of("[USER]", "[SECTION]").toString())
   *           .build();
   *   PositionSectionResponse response = chatServiceClient.positionSection(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final PositionSectionResponse positionSection(PositionSectionRequest request) {
    return positionSectionCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code positionSection(...)} on this
   * client and configure <a href="https://docs.cloud.google.com/java/docs/client-retries">retries
   * or timeouts</a> through {@link ChatServiceSettings}.
   *
   * <p>Changes the sort order of a section. For details, see [Create and organize sections in
   * Google Chat](https://support.google.com/chat/answer/16059854).
   *
   * <p>Requires [user
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with the [authorization
   * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
   *
   * <p>- `https://www.googleapis.com/auth/chat.users.sections`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   PositionSectionRequest request =
   *       PositionSectionRequest.newBuilder()
   *           .setName(SectionName.of("[USER]", "[SECTION]").toString())
   *           .build();
   *   ApiFuture<PositionSectionResponse> future =
   *       chatServiceClient.positionSectionCallable().futureCall(request);
   *   // Do something.
   *   PositionSectionResponse response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<PositionSectionRequest, PositionSectionResponse>
      positionSectionCallable() {
    return stub.positionSectionCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists items in a section.
   *
   * <p>Only spaces can be section items. For details, see [Create and organize sections in Google
   * Chat](https://support.google.com/chat/answer/16059854).
   *
   * <p>Requires [user
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with the [authorization
   * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
   *
   * <p>- `https://www.googleapis.com/auth/chat.users.sections` -
   * `https://www.googleapis.com/auth/chat.users.sections.readonly`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   SectionName parent = SectionName.of("[USER]", "[SECTION]");
   *   for (SectionItem element : chatServiceClient.listSectionItems(parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. The parent, which is the section resource name that owns this
   *     collection of section items. Only supports listing section items for the calling user.
   *     <p>When you're filtering by space, use the wildcard `-` to search across all sections. For
   *     example, `users/{user}/sections/-`.
   *     <p>Format: `users/{user}/sections/{section}`
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListSectionItemsPagedResponse listSectionItems(@Nullable SectionName parent) {
    ListSectionItemsRequest request =
        ListSectionItemsRequest.newBuilder()
            .setParent(parent == null ? null : parent.toString())
            .build();
    return listSectionItems(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists items in a section.
   *
   * <p>Only spaces can be section items. For details, see [Create and organize sections in Google
   * Chat](https://support.google.com/chat/answer/16059854).
   *
   * <p>Requires [user
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with the [authorization
   * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
   *
   * <p>- `https://www.googleapis.com/auth/chat.users.sections` -
   * `https://www.googleapis.com/auth/chat.users.sections.readonly`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   String parent = SectionName.of("[USER]", "[SECTION]").toString();
   *   for (SectionItem element : chatServiceClient.listSectionItems(parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. The parent, which is the section resource name that owns this
   *     collection of section items. Only supports listing section items for the calling user.
   *     <p>When you're filtering by space, use the wildcard `-` to search across all sections. For
   *     example, `users/{user}/sections/-`.
   *     <p>Format: `users/{user}/sections/{section}`
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListSectionItemsPagedResponse listSectionItems(String parent) {
    ListSectionItemsRequest request =
        ListSectionItemsRequest.newBuilder().setParent(parent).build();
    return listSectionItems(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists items in a section.
   *
   * <p>Only spaces can be section items. For details, see [Create and organize sections in Google
   * Chat](https://support.google.com/chat/answer/16059854).
   *
   * <p>Requires [user
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with the [authorization
   * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
   *
   * <p>- `https://www.googleapis.com/auth/chat.users.sections` -
   * `https://www.googleapis.com/auth/chat.users.sections.readonly`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   ListSectionItemsRequest request =
   *       ListSectionItemsRequest.newBuilder()
   *           .setParent(SectionName.of("[USER]", "[SECTION]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .build();
   *   for (SectionItem element : chatServiceClient.listSectionItems(request).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListSectionItemsPagedResponse listSectionItems(ListSectionItemsRequest request) {
    return listSectionItemsPagedCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists items in a section.
   *
   * <p>Only spaces can be section items. For details, see [Create and organize sections in Google
   * Chat](https://support.google.com/chat/answer/16059854).
   *
   * <p>Requires [user
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with the [authorization
   * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
   *
   * <p>- `https://www.googleapis.com/auth/chat.users.sections` -
   * `https://www.googleapis.com/auth/chat.users.sections.readonly`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   ListSectionItemsRequest request =
   *       ListSectionItemsRequest.newBuilder()
   *           .setParent(SectionName.of("[USER]", "[SECTION]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .build();
   *   ApiFuture<SectionItem> future =
   *       chatServiceClient.listSectionItemsPagedCallable().futureCall(request);
   *   // Do something.
   *   for (SectionItem element : future.get().iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   */
  public final UnaryCallable<ListSectionItemsRequest, ListSectionItemsPagedResponse>
      listSectionItemsPagedCallable() {
    return stub.listSectionItemsPagedCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that fetches a single unpaged response without automatic pagination. For most use cases, prefer
   * {@code listSectionItems(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link ChatServiceSettings}.
   *
   * <p>Lists items in a section.
   *
   * <p>Only spaces can be section items. For details, see [Create and organize sections in Google
   * Chat](https://support.google.com/chat/answer/16059854).
   *
   * <p>Requires [user
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with the [authorization
   * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
   *
   * <p>- `https://www.googleapis.com/auth/chat.users.sections` -
   * `https://www.googleapis.com/auth/chat.users.sections.readonly`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   ListSectionItemsRequest request =
   *       ListSectionItemsRequest.newBuilder()
   *           .setParent(SectionName.of("[USER]", "[SECTION]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .build();
   *   while (true) {
   *     ListSectionItemsResponse response =
   *         chatServiceClient.listSectionItemsCallable().call(request);
   *     for (SectionItem element : response.getSectionItemsList()) {
   *       // doThingsWith(element);
   *     }
   *     String nextPageToken = response.getNextPageToken();
   *     if (!Strings.isNullOrEmpty(nextPageToken)) {
   *       request = request.toBuilder().setPageToken(nextPageToken).build();
   *     } else {
   *       break;
   *     }
   *   }
   * }
   * }</pre>
   */
  public final UnaryCallable<ListSectionItemsRequest, ListSectionItemsResponse>
      listSectionItemsCallable() {
    return stub.listSectionItemsCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Moves an item from one section to another. For example, if a section contains spaces, this
   * method can be used to move a space to a different section. For details, see [Create and
   * organize sections in Google Chat](https://support.google.com/chat/answer/16059854).
   *
   * <p>Requires [user
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with the [authorization
   * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
   *
   * <p>- `https://www.googleapis.com/auth/chat.users.sections`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   SectionItemName name = SectionItemName.of("[USER]", "[SECTION]", "[ITEM]");
   *   SectionName targetSection = SectionName.of("[USER]", "[SECTION]");
   *   MoveSectionItemResponse response = chatServiceClient.moveSectionItem(name, targetSection);
   * }
   * }</pre>
   *
   * @param name Required. The resource name of the section item to move.
   *     <p>Format: `users/{user}/sections/{section}/items/{item}`
   * @param targetSection Required. The resource name of the section to move the section item to.
   *     <p>Format: `users/{user}/sections/{section}`
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final MoveSectionItemResponse moveSectionItem(
      @Nullable SectionItemName name, @Nullable SectionName targetSection) {
    MoveSectionItemRequest request =
        MoveSectionItemRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .setTargetSection(targetSection == null ? null : targetSection.toString())
            .build();
    return moveSectionItem(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Moves an item from one section to another. For example, if a section contains spaces, this
   * method can be used to move a space to a different section. For details, see [Create and
   * organize sections in Google Chat](https://support.google.com/chat/answer/16059854).
   *
   * <p>Requires [user
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with the [authorization
   * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
   *
   * <p>- `https://www.googleapis.com/auth/chat.users.sections`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   SectionItemName name = SectionItemName.of("[USER]", "[SECTION]", "[ITEM]");
   *   String targetSection = SectionName.of("[USER]", "[SECTION]").toString();
   *   MoveSectionItemResponse response = chatServiceClient.moveSectionItem(name, targetSection);
   * }
   * }</pre>
   *
   * @param name Required. The resource name of the section item to move.
   *     <p>Format: `users/{user}/sections/{section}/items/{item}`
   * @param targetSection Required. The resource name of the section to move the section item to.
   *     <p>Format: `users/{user}/sections/{section}`
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final MoveSectionItemResponse moveSectionItem(
      @Nullable SectionItemName name, String targetSection) {
    MoveSectionItemRequest request =
        MoveSectionItemRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .setTargetSection(targetSection)
            .build();
    return moveSectionItem(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Moves an item from one section to another. For example, if a section contains spaces, this
   * method can be used to move a space to a different section. For details, see [Create and
   * organize sections in Google Chat](https://support.google.com/chat/answer/16059854).
   *
   * <p>Requires [user
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with the [authorization
   * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
   *
   * <p>- `https://www.googleapis.com/auth/chat.users.sections`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   String name = SectionItemName.of("[USER]", "[SECTION]", "[ITEM]").toString();
   *   SectionName targetSection = SectionName.of("[USER]", "[SECTION]");
   *   MoveSectionItemResponse response = chatServiceClient.moveSectionItem(name, targetSection);
   * }
   * }</pre>
   *
   * @param name Required. The resource name of the section item to move.
   *     <p>Format: `users/{user}/sections/{section}/items/{item}`
   * @param targetSection Required. The resource name of the section to move the section item to.
   *     <p>Format: `users/{user}/sections/{section}`
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final MoveSectionItemResponse moveSectionItem(
      String name, @Nullable SectionName targetSection) {
    MoveSectionItemRequest request =
        MoveSectionItemRequest.newBuilder()
            .setName(name)
            .setTargetSection(targetSection == null ? null : targetSection.toString())
            .build();
    return moveSectionItem(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Moves an item from one section to another. For example, if a section contains spaces, this
   * method can be used to move a space to a different section. For details, see [Create and
   * organize sections in Google Chat](https://support.google.com/chat/answer/16059854).
   *
   * <p>Requires [user
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with the [authorization
   * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
   *
   * <p>- `https://www.googleapis.com/auth/chat.users.sections`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   String name = SectionItemName.of("[USER]", "[SECTION]", "[ITEM]").toString();
   *   String targetSection = SectionName.of("[USER]", "[SECTION]").toString();
   *   MoveSectionItemResponse response = chatServiceClient.moveSectionItem(name, targetSection);
   * }
   * }</pre>
   *
   * @param name Required. The resource name of the section item to move.
   *     <p>Format: `users/{user}/sections/{section}/items/{item}`
   * @param targetSection Required. The resource name of the section to move the section item to.
   *     <p>Format: `users/{user}/sections/{section}`
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final MoveSectionItemResponse moveSectionItem(String name, String targetSection) {
    MoveSectionItemRequest request =
        MoveSectionItemRequest.newBuilder().setName(name).setTargetSection(targetSection).build();
    return moveSectionItem(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Moves an item from one section to another. For example, if a section contains spaces, this
   * method can be used to move a space to a different section. For details, see [Create and
   * organize sections in Google Chat](https://support.google.com/chat/answer/16059854).
   *
   * <p>Requires [user
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with the [authorization
   * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
   *
   * <p>- `https://www.googleapis.com/auth/chat.users.sections`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   MoveSectionItemRequest request =
   *       MoveSectionItemRequest.newBuilder()
   *           .setName(SectionItemName.of("[USER]", "[SECTION]", "[ITEM]").toString())
   *           .setTargetSection(SectionName.of("[USER]", "[SECTION]").toString())
   *           .build();
   *   MoveSectionItemResponse response = chatServiceClient.moveSectionItem(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final MoveSectionItemResponse moveSectionItem(MoveSectionItemRequest request) {
    return moveSectionItemCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code moveSectionItem(...)} on this
   * client and configure <a href="https://docs.cloud.google.com/java/docs/client-retries">retries
   * or timeouts</a> through {@link ChatServiceSettings}.
   *
   * <p>Moves an item from one section to another. For example, if a section contains spaces, this
   * method can be used to move a space to a different section. For details, see [Create and
   * organize sections in Google Chat](https://support.google.com/chat/answer/16059854).
   *
   * <p>Requires [user
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
   * with the [authorization
   * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
   *
   * <p>- `https://www.googleapis.com/auth/chat.users.sections`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   MoveSectionItemRequest request =
   *       MoveSectionItemRequest.newBuilder()
   *           .setName(SectionItemName.of("[USER]", "[SECTION]", "[ITEM]").toString())
   *           .setTargetSection(SectionName.of("[USER]", "[SECTION]").toString())
   *           .build();
   *   ApiFuture<MoveSectionItemResponse> future =
   *       chatServiceClient.moveSectionItemCallable().futureCall(request);
   *   // Do something.
   *   MoveSectionItemResponse response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<MoveSectionItemRequest, MoveSectionItemResponse>
      moveSectionItemCallable() {
    return stub.moveSectionItemCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Replaces the cards included in a message.
   *
   * <p>A Chat app can only replace cards on a human-created message if the message already contains
   * cards, and the cards were created by the app.
   *
   * <p>If the app replaces the cards with an empty list, the cards are removed. After removing the
   * cards, the app cannot add cards back to the message.
   *
   * <p>Requires [app
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
   * with the [authorization
   * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes): -
   * `https://www.googleapis.com/auth/chat.bot`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   ReplaceMessageCardsRequest request =
   *       ReplaceMessageCardsRequest.newBuilder()
   *           .setName(MessageName.of("[SPACE]", "[MESSAGE]").toString())
   *           .addAllCardsV2(new ArrayList<CardWithId>())
   *           .build();
   *   ReplaceMessageCardsResponse response = chatServiceClient.replaceMessageCards(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ReplaceMessageCardsResponse replaceMessageCards(ReplaceMessageCardsRequest request) {
    return replaceMessageCardsCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code replaceMessageCards(...)} on
   * this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link ChatServiceSettings}.
   *
   * <p>Replaces the cards included in a message.
   *
   * <p>A Chat app can only replace cards on a human-created message if the message already contains
   * cards, and the cards were created by the app.
   *
   * <p>If the app replaces the cards with an empty list, the cards are removed. After removing the
   * cards, the app cannot add cards back to the message.
   *
   * <p>Requires [app
   * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
   * with the [authorization
   * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes): -
   * `https://www.googleapis.com/auth/chat.bot`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ChatServiceClient chatServiceClient = ChatServiceClient.create()) {
   *   ReplaceMessageCardsRequest request =
   *       ReplaceMessageCardsRequest.newBuilder()
   *           .setName(MessageName.of("[SPACE]", "[MESSAGE]").toString())
   *           .addAllCardsV2(new ArrayList<CardWithId>())
   *           .build();
   *   ApiFuture<ReplaceMessageCardsResponse> future =
   *       chatServiceClient.replaceMessageCardsCallable().futureCall(request);
   *   // Do something.
   *   ReplaceMessageCardsResponse response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<ReplaceMessageCardsRequest, ReplaceMessageCardsResponse>
      replaceMessageCardsCallable() {
    return stub.replaceMessageCardsCallable();
  }

  @Override
  public final void close() {
    stub.close();
  }

  @Override
  public void shutdown() {
    stub.shutdown();
  }

  @Override
  public boolean isShutdown() {
    return stub.isShutdown();
  }

  @Override
  public boolean isTerminated() {
    return stub.isTerminated();
  }

  @Override
  public void shutdownNow() {
    stub.shutdownNow();
  }

  @Override
  public boolean awaitTermination(long duration, TimeUnit unit) throws InterruptedException {
    return stub.awaitTermination(duration, unit);
  }

  public static class ListMessagesPagedResponse
      extends AbstractPagedListResponse<
          ListMessagesRequest,
          ListMessagesResponse,
          Message,
          ListMessagesPage,
          ListMessagesFixedSizeCollection> {

    public static ApiFuture<ListMessagesPagedResponse> createAsync(
        PageContext<ListMessagesRequest, ListMessagesResponse, Message> context,
        ApiFuture<ListMessagesResponse> futureResponse) {
      ApiFuture<ListMessagesPage> futurePage =
          ListMessagesPage.createEmptyPage().createPageAsync(context, futureResponse);
      return ApiFutures.transform(
          futurePage,
          input -> new ListMessagesPagedResponse(input),
          MoreExecutors.directExecutor());
    }

    private ListMessagesPagedResponse(ListMessagesPage page) {
      super(page, ListMessagesFixedSizeCollection.createEmptyCollection());
    }
  }

  public static class ListMessagesPage
      extends AbstractPage<ListMessagesRequest, ListMessagesResponse, Message, ListMessagesPage> {

    private ListMessagesPage(
        @Nullable PageContext<ListMessagesRequest, ListMessagesResponse, Message> context,
        @Nullable ListMessagesResponse response) {
      super(context, response);
    }

    private static ListMessagesPage createEmptyPage() {
      return new ListMessagesPage(null, null);
    }

    @Override
    protected ListMessagesPage createPage(
        @Nullable PageContext<ListMessagesRequest, ListMessagesResponse, Message> context,
        @Nullable ListMessagesResponse response) {
      return new ListMessagesPage(context, response);
    }

    @Override
    public ApiFuture<ListMessagesPage> createPageAsync(
        @Nullable PageContext<ListMessagesRequest, ListMessagesResponse, Message> context,
        ApiFuture<ListMessagesResponse> futureResponse) {
      return super.createPageAsync(context, futureResponse);
    }
  }

  public static class ListMessagesFixedSizeCollection
      extends AbstractFixedSizeCollection<
          ListMessagesRequest,
          ListMessagesResponse,
          Message,
          ListMessagesPage,
          ListMessagesFixedSizeCollection> {

    private ListMessagesFixedSizeCollection(
        @Nullable List<ListMessagesPage> pages, int collectionSize) {
      super(pages, collectionSize);
    }

    private static ListMessagesFixedSizeCollection createEmptyCollection() {
      return new ListMessagesFixedSizeCollection(null, 0);
    }

    @Override
    protected ListMessagesFixedSizeCollection createCollection(
        @Nullable List<ListMessagesPage> pages, int collectionSize) {
      return new ListMessagesFixedSizeCollection(pages, collectionSize);
    }
  }

  public static class ListMembershipsPagedResponse
      extends AbstractPagedListResponse<
          ListMembershipsRequest,
          ListMembershipsResponse,
          Membership,
          ListMembershipsPage,
          ListMembershipsFixedSizeCollection> {

    public static ApiFuture<ListMembershipsPagedResponse> createAsync(
        PageContext<ListMembershipsRequest, ListMembershipsResponse, Membership> context,
        ApiFuture<ListMembershipsResponse> futureResponse) {
      ApiFuture<ListMembershipsPage> futurePage =
          ListMembershipsPage.createEmptyPage().createPageAsync(context, futureResponse);
      return ApiFutures.transform(
          futurePage,
          input -> new ListMembershipsPagedResponse(input),
          MoreExecutors.directExecutor());
    }

    private ListMembershipsPagedResponse(ListMembershipsPage page) {
      super(page, ListMembershipsFixedSizeCollection.createEmptyCollection());
    }
  }

  public static class ListMembershipsPage
      extends AbstractPage<
          ListMembershipsRequest, ListMembershipsResponse, Membership, ListMembershipsPage> {

    private ListMembershipsPage(
        @Nullable PageContext<ListMembershipsRequest, ListMembershipsResponse, Membership> context,
        @Nullable ListMembershipsResponse response) {
      super(context, response);
    }

    private static ListMembershipsPage createEmptyPage() {
      return new ListMembershipsPage(null, null);
    }

    @Override
    protected ListMembershipsPage createPage(
        @Nullable PageContext<ListMembershipsRequest, ListMembershipsResponse, Membership> context,
        @Nullable ListMembershipsResponse response) {
      return new ListMembershipsPage(context, response);
    }

    @Override
    public ApiFuture<ListMembershipsPage> createPageAsync(
        @Nullable PageContext<ListMembershipsRequest, ListMembershipsResponse, Membership> context,
        ApiFuture<ListMembershipsResponse> futureResponse) {
      return super.createPageAsync(context, futureResponse);
    }
  }

  public static class ListMembershipsFixedSizeCollection
      extends AbstractFixedSizeCollection<
          ListMembershipsRequest,
          ListMembershipsResponse,
          Membership,
          ListMembershipsPage,
          ListMembershipsFixedSizeCollection> {

    private ListMembershipsFixedSizeCollection(
        @Nullable List<ListMembershipsPage> pages, int collectionSize) {
      super(pages, collectionSize);
    }

    private static ListMembershipsFixedSizeCollection createEmptyCollection() {
      return new ListMembershipsFixedSizeCollection(null, 0);
    }

    @Override
    protected ListMembershipsFixedSizeCollection createCollection(
        @Nullable List<ListMembershipsPage> pages, int collectionSize) {
      return new ListMembershipsFixedSizeCollection(pages, collectionSize);
    }
  }

  public static class SearchMessagesPagedResponse
      extends AbstractPagedListResponse<
          SearchMessagesRequest,
          SearchMessagesResponse,
          SearchMessageResult,
          SearchMessagesPage,
          SearchMessagesFixedSizeCollection> {

    public static ApiFuture<SearchMessagesPagedResponse> createAsync(
        PageContext<SearchMessagesRequest, SearchMessagesResponse, SearchMessageResult> context,
        ApiFuture<SearchMessagesResponse> futureResponse) {
      ApiFuture<SearchMessagesPage> futurePage =
          SearchMessagesPage.createEmptyPage().createPageAsync(context, futureResponse);
      return ApiFutures.transform(
          futurePage,
          input -> new SearchMessagesPagedResponse(input),
          MoreExecutors.directExecutor());
    }

    private SearchMessagesPagedResponse(SearchMessagesPage page) {
      super(page, SearchMessagesFixedSizeCollection.createEmptyCollection());
    }
  }

  public static class SearchMessagesPage
      extends AbstractPage<
          SearchMessagesRequest, SearchMessagesResponse, SearchMessageResult, SearchMessagesPage> {

    private SearchMessagesPage(
        @Nullable PageContext<SearchMessagesRequest, SearchMessagesResponse, SearchMessageResult>
            context,
        @Nullable SearchMessagesResponse response) {
      super(context, response);
    }

    private static SearchMessagesPage createEmptyPage() {
      return new SearchMessagesPage(null, null);
    }

    @Override
    protected SearchMessagesPage createPage(
        @Nullable PageContext<SearchMessagesRequest, SearchMessagesResponse, SearchMessageResult>
            context,
        @Nullable SearchMessagesResponse response) {
      return new SearchMessagesPage(context, response);
    }

    @Override
    public ApiFuture<SearchMessagesPage> createPageAsync(
        @Nullable PageContext<SearchMessagesRequest, SearchMessagesResponse, SearchMessageResult>
            context,
        ApiFuture<SearchMessagesResponse> futureResponse) {
      return super.createPageAsync(context, futureResponse);
    }
  }

  public static class SearchMessagesFixedSizeCollection
      extends AbstractFixedSizeCollection<
          SearchMessagesRequest,
          SearchMessagesResponse,
          SearchMessageResult,
          SearchMessagesPage,
          SearchMessagesFixedSizeCollection> {

    private SearchMessagesFixedSizeCollection(
        @Nullable List<SearchMessagesPage> pages, int collectionSize) {
      super(pages, collectionSize);
    }

    private static SearchMessagesFixedSizeCollection createEmptyCollection() {
      return new SearchMessagesFixedSizeCollection(null, 0);
    }

    @Override
    protected SearchMessagesFixedSizeCollection createCollection(
        @Nullable List<SearchMessagesPage> pages, int collectionSize) {
      return new SearchMessagesFixedSizeCollection(pages, collectionSize);
    }
  }

  public static class ListSpacesPagedResponse
      extends AbstractPagedListResponse<
          ListSpacesRequest,
          ListSpacesResponse,
          Space,
          ListSpacesPage,
          ListSpacesFixedSizeCollection> {

    public static ApiFuture<ListSpacesPagedResponse> createAsync(
        PageContext<ListSpacesRequest, ListSpacesResponse, Space> context,
        ApiFuture<ListSpacesResponse> futureResponse) {
      ApiFuture<ListSpacesPage> futurePage =
          ListSpacesPage.createEmptyPage().createPageAsync(context, futureResponse);
      return ApiFutures.transform(
          futurePage, input -> new ListSpacesPagedResponse(input), MoreExecutors.directExecutor());
    }

    private ListSpacesPagedResponse(ListSpacesPage page) {
      super(page, ListSpacesFixedSizeCollection.createEmptyCollection());
    }
  }

  public static class ListSpacesPage
      extends AbstractPage<ListSpacesRequest, ListSpacesResponse, Space, ListSpacesPage> {

    private ListSpacesPage(
        @Nullable PageContext<ListSpacesRequest, ListSpacesResponse, Space> context,
        @Nullable ListSpacesResponse response) {
      super(context, response);
    }

    private static ListSpacesPage createEmptyPage() {
      return new ListSpacesPage(null, null);
    }

    @Override
    protected ListSpacesPage createPage(
        @Nullable PageContext<ListSpacesRequest, ListSpacesResponse, Space> context,
        @Nullable ListSpacesResponse response) {
      return new ListSpacesPage(context, response);
    }

    @Override
    public ApiFuture<ListSpacesPage> createPageAsync(
        @Nullable PageContext<ListSpacesRequest, ListSpacesResponse, Space> context,
        ApiFuture<ListSpacesResponse> futureResponse) {
      return super.createPageAsync(context, futureResponse);
    }
  }

  public static class ListSpacesFixedSizeCollection
      extends AbstractFixedSizeCollection<
          ListSpacesRequest,
          ListSpacesResponse,
          Space,
          ListSpacesPage,
          ListSpacesFixedSizeCollection> {

    private ListSpacesFixedSizeCollection(
        @Nullable List<ListSpacesPage> pages, int collectionSize) {
      super(pages, collectionSize);
    }

    private static ListSpacesFixedSizeCollection createEmptyCollection() {
      return new ListSpacesFixedSizeCollection(null, 0);
    }

    @Override
    protected ListSpacesFixedSizeCollection createCollection(
        @Nullable List<ListSpacesPage> pages, int collectionSize) {
      return new ListSpacesFixedSizeCollection(pages, collectionSize);
    }
  }

  public static class SearchSpacesPagedResponse
      extends AbstractPagedListResponse<
          SearchSpacesRequest,
          SearchSpacesResponse,
          Space,
          SearchSpacesPage,
          SearchSpacesFixedSizeCollection> {

    public static ApiFuture<SearchSpacesPagedResponse> createAsync(
        PageContext<SearchSpacesRequest, SearchSpacesResponse, Space> context,
        ApiFuture<SearchSpacesResponse> futureResponse) {
      ApiFuture<SearchSpacesPage> futurePage =
          SearchSpacesPage.createEmptyPage().createPageAsync(context, futureResponse);
      return ApiFutures.transform(
          futurePage,
          input -> new SearchSpacesPagedResponse(input),
          MoreExecutors.directExecutor());
    }

    private SearchSpacesPagedResponse(SearchSpacesPage page) {
      super(page, SearchSpacesFixedSizeCollection.createEmptyCollection());
    }
  }

  public static class SearchSpacesPage
      extends AbstractPage<SearchSpacesRequest, SearchSpacesResponse, Space, SearchSpacesPage> {

    private SearchSpacesPage(
        @Nullable PageContext<SearchSpacesRequest, SearchSpacesResponse, Space> context,
        @Nullable SearchSpacesResponse response) {
      super(context, response);
    }

    private static SearchSpacesPage createEmptyPage() {
      return new SearchSpacesPage(null, null);
    }

    @Override
    protected SearchSpacesPage createPage(
        @Nullable PageContext<SearchSpacesRequest, SearchSpacesResponse, Space> context,
        @Nullable SearchSpacesResponse response) {
      return new SearchSpacesPage(context, response);
    }

    @Override
    public ApiFuture<SearchSpacesPage> createPageAsync(
        @Nullable PageContext<SearchSpacesRequest, SearchSpacesResponse, Space> context,
        ApiFuture<SearchSpacesResponse> futureResponse) {
      return super.createPageAsync(context, futureResponse);
    }
  }

  public static class SearchSpacesFixedSizeCollection
      extends AbstractFixedSizeCollection<
          SearchSpacesRequest,
          SearchSpacesResponse,
          Space,
          SearchSpacesPage,
          SearchSpacesFixedSizeCollection> {

    private SearchSpacesFixedSizeCollection(
        @Nullable List<SearchSpacesPage> pages, int collectionSize) {
      super(pages, collectionSize);
    }

    private static SearchSpacesFixedSizeCollection createEmptyCollection() {
      return new SearchSpacesFixedSizeCollection(null, 0);
    }

    @Override
    protected SearchSpacesFixedSizeCollection createCollection(
        @Nullable List<SearchSpacesPage> pages, int collectionSize) {
      return new SearchSpacesFixedSizeCollection(pages, collectionSize);
    }
  }

  public static class FindGroupChatsPagedResponse
      extends AbstractPagedListResponse<
          FindGroupChatsRequest,
          FindGroupChatsResponse,
          Space,
          FindGroupChatsPage,
          FindGroupChatsFixedSizeCollection> {

    public static ApiFuture<FindGroupChatsPagedResponse> createAsync(
        PageContext<FindGroupChatsRequest, FindGroupChatsResponse, Space> context,
        ApiFuture<FindGroupChatsResponse> futureResponse) {
      ApiFuture<FindGroupChatsPage> futurePage =
          FindGroupChatsPage.createEmptyPage().createPageAsync(context, futureResponse);
      return ApiFutures.transform(
          futurePage,
          input -> new FindGroupChatsPagedResponse(input),
          MoreExecutors.directExecutor());
    }

    private FindGroupChatsPagedResponse(FindGroupChatsPage page) {
      super(page, FindGroupChatsFixedSizeCollection.createEmptyCollection());
    }
  }

  public static class FindGroupChatsPage
      extends AbstractPage<
          FindGroupChatsRequest, FindGroupChatsResponse, Space, FindGroupChatsPage> {

    private FindGroupChatsPage(
        @Nullable PageContext<FindGroupChatsRequest, FindGroupChatsResponse, Space> context,
        @Nullable FindGroupChatsResponse response) {
      super(context, response);
    }

    private static FindGroupChatsPage createEmptyPage() {
      return new FindGroupChatsPage(null, null);
    }

    @Override
    protected FindGroupChatsPage createPage(
        @Nullable PageContext<FindGroupChatsRequest, FindGroupChatsResponse, Space> context,
        @Nullable FindGroupChatsResponse response) {
      return new FindGroupChatsPage(context, response);
    }

    @Override
    public ApiFuture<FindGroupChatsPage> createPageAsync(
        @Nullable PageContext<FindGroupChatsRequest, FindGroupChatsResponse, Space> context,
        ApiFuture<FindGroupChatsResponse> futureResponse) {
      return super.createPageAsync(context, futureResponse);
    }
  }

  public static class FindGroupChatsFixedSizeCollection
      extends AbstractFixedSizeCollection<
          FindGroupChatsRequest,
          FindGroupChatsResponse,
          Space,
          FindGroupChatsPage,
          FindGroupChatsFixedSizeCollection> {

    private FindGroupChatsFixedSizeCollection(
        @Nullable List<FindGroupChatsPage> pages, int collectionSize) {
      super(pages, collectionSize);
    }

    private static FindGroupChatsFixedSizeCollection createEmptyCollection() {
      return new FindGroupChatsFixedSizeCollection(null, 0);
    }

    @Override
    protected FindGroupChatsFixedSizeCollection createCollection(
        @Nullable List<FindGroupChatsPage> pages, int collectionSize) {
      return new FindGroupChatsFixedSizeCollection(pages, collectionSize);
    }
  }

  public static class ListReactionsPagedResponse
      extends AbstractPagedListResponse<
          ListReactionsRequest,
          ListReactionsResponse,
          Reaction,
          ListReactionsPage,
          ListReactionsFixedSizeCollection> {

    public static ApiFuture<ListReactionsPagedResponse> createAsync(
        PageContext<ListReactionsRequest, ListReactionsResponse, Reaction> context,
        ApiFuture<ListReactionsResponse> futureResponse) {
      ApiFuture<ListReactionsPage> futurePage =
          ListReactionsPage.createEmptyPage().createPageAsync(context, futureResponse);
      return ApiFutures.transform(
          futurePage,
          input -> new ListReactionsPagedResponse(input),
          MoreExecutors.directExecutor());
    }

    private ListReactionsPagedResponse(ListReactionsPage page) {
      super(page, ListReactionsFixedSizeCollection.createEmptyCollection());
    }
  }

  public static class ListReactionsPage
      extends AbstractPage<
          ListReactionsRequest, ListReactionsResponse, Reaction, ListReactionsPage> {

    private ListReactionsPage(
        @Nullable PageContext<ListReactionsRequest, ListReactionsResponse, Reaction> context,
        @Nullable ListReactionsResponse response) {
      super(context, response);
    }

    private static ListReactionsPage createEmptyPage() {
      return new ListReactionsPage(null, null);
    }

    @Override
    protected ListReactionsPage createPage(
        @Nullable PageContext<ListReactionsRequest, ListReactionsResponse, Reaction> context,
        @Nullable ListReactionsResponse response) {
      return new ListReactionsPage(context, response);
    }

    @Override
    public ApiFuture<ListReactionsPage> createPageAsync(
        @Nullable PageContext<ListReactionsRequest, ListReactionsResponse, Reaction> context,
        ApiFuture<ListReactionsResponse> futureResponse) {
      return super.createPageAsync(context, futureResponse);
    }
  }

  public static class ListReactionsFixedSizeCollection
      extends AbstractFixedSizeCollection<
          ListReactionsRequest,
          ListReactionsResponse,
          Reaction,
          ListReactionsPage,
          ListReactionsFixedSizeCollection> {

    private ListReactionsFixedSizeCollection(
        @Nullable List<ListReactionsPage> pages, int collectionSize) {
      super(pages, collectionSize);
    }

    private static ListReactionsFixedSizeCollection createEmptyCollection() {
      return new ListReactionsFixedSizeCollection(null, 0);
    }

    @Override
    protected ListReactionsFixedSizeCollection createCollection(
        @Nullable List<ListReactionsPage> pages, int collectionSize) {
      return new ListReactionsFixedSizeCollection(pages, collectionSize);
    }
  }

  public static class ListMessagePinsPagedResponse
      extends AbstractPagedListResponse<
          ListMessagePinsRequest,
          ListMessagePinsResponse,
          MessagePin,
          ListMessagePinsPage,
          ListMessagePinsFixedSizeCollection> {

    public static ApiFuture<ListMessagePinsPagedResponse> createAsync(
        PageContext<ListMessagePinsRequest, ListMessagePinsResponse, MessagePin> context,
        ApiFuture<ListMessagePinsResponse> futureResponse) {
      ApiFuture<ListMessagePinsPage> futurePage =
          ListMessagePinsPage.createEmptyPage().createPageAsync(context, futureResponse);
      return ApiFutures.transform(
          futurePage,
          input -> new ListMessagePinsPagedResponse(input),
          MoreExecutors.directExecutor());
    }

    private ListMessagePinsPagedResponse(ListMessagePinsPage page) {
      super(page, ListMessagePinsFixedSizeCollection.createEmptyCollection());
    }
  }

  public static class ListMessagePinsPage
      extends AbstractPage<
          ListMessagePinsRequest, ListMessagePinsResponse, MessagePin, ListMessagePinsPage> {

    private ListMessagePinsPage(
        @Nullable PageContext<ListMessagePinsRequest, ListMessagePinsResponse, MessagePin> context,
        @Nullable ListMessagePinsResponse response) {
      super(context, response);
    }

    private static ListMessagePinsPage createEmptyPage() {
      return new ListMessagePinsPage(null, null);
    }

    @Override
    protected ListMessagePinsPage createPage(
        @Nullable PageContext<ListMessagePinsRequest, ListMessagePinsResponse, MessagePin> context,
        @Nullable ListMessagePinsResponse response) {
      return new ListMessagePinsPage(context, response);
    }

    @Override
    public ApiFuture<ListMessagePinsPage> createPageAsync(
        @Nullable PageContext<ListMessagePinsRequest, ListMessagePinsResponse, MessagePin> context,
        ApiFuture<ListMessagePinsResponse> futureResponse) {
      return super.createPageAsync(context, futureResponse);
    }
  }

  public static class ListMessagePinsFixedSizeCollection
      extends AbstractFixedSizeCollection<
          ListMessagePinsRequest,
          ListMessagePinsResponse,
          MessagePin,
          ListMessagePinsPage,
          ListMessagePinsFixedSizeCollection> {

    private ListMessagePinsFixedSizeCollection(
        @Nullable List<ListMessagePinsPage> pages, int collectionSize) {
      super(pages, collectionSize);
    }

    private static ListMessagePinsFixedSizeCollection createEmptyCollection() {
      return new ListMessagePinsFixedSizeCollection(null, 0);
    }

    @Override
    protected ListMessagePinsFixedSizeCollection createCollection(
        @Nullable List<ListMessagePinsPage> pages, int collectionSize) {
      return new ListMessagePinsFixedSizeCollection(pages, collectionSize);
    }
  }

  public static class ListCustomEmojisPagedResponse
      extends AbstractPagedListResponse<
          ListCustomEmojisRequest,
          ListCustomEmojisResponse,
          CustomEmoji,
          ListCustomEmojisPage,
          ListCustomEmojisFixedSizeCollection> {

    public static ApiFuture<ListCustomEmojisPagedResponse> createAsync(
        PageContext<ListCustomEmojisRequest, ListCustomEmojisResponse, CustomEmoji> context,
        ApiFuture<ListCustomEmojisResponse> futureResponse) {
      ApiFuture<ListCustomEmojisPage> futurePage =
          ListCustomEmojisPage.createEmptyPage().createPageAsync(context, futureResponse);
      return ApiFutures.transform(
          futurePage,
          input -> new ListCustomEmojisPagedResponse(input),
          MoreExecutors.directExecutor());
    }

    private ListCustomEmojisPagedResponse(ListCustomEmojisPage page) {
      super(page, ListCustomEmojisFixedSizeCollection.createEmptyCollection());
    }
  }

  public static class ListCustomEmojisPage
      extends AbstractPage<
          ListCustomEmojisRequest, ListCustomEmojisResponse, CustomEmoji, ListCustomEmojisPage> {

    private ListCustomEmojisPage(
        @Nullable PageContext<ListCustomEmojisRequest, ListCustomEmojisResponse, CustomEmoji>
            context,
        @Nullable ListCustomEmojisResponse response) {
      super(context, response);
    }

    private static ListCustomEmojisPage createEmptyPage() {
      return new ListCustomEmojisPage(null, null);
    }

    @Override
    protected ListCustomEmojisPage createPage(
        @Nullable PageContext<ListCustomEmojisRequest, ListCustomEmojisResponse, CustomEmoji>
            context,
        @Nullable ListCustomEmojisResponse response) {
      return new ListCustomEmojisPage(context, response);
    }

    @Override
    public ApiFuture<ListCustomEmojisPage> createPageAsync(
        @Nullable PageContext<ListCustomEmojisRequest, ListCustomEmojisResponse, CustomEmoji>
            context,
        ApiFuture<ListCustomEmojisResponse> futureResponse) {
      return super.createPageAsync(context, futureResponse);
    }
  }

  public static class ListCustomEmojisFixedSizeCollection
      extends AbstractFixedSizeCollection<
          ListCustomEmojisRequest,
          ListCustomEmojisResponse,
          CustomEmoji,
          ListCustomEmojisPage,
          ListCustomEmojisFixedSizeCollection> {

    private ListCustomEmojisFixedSizeCollection(
        @Nullable List<ListCustomEmojisPage> pages, int collectionSize) {
      super(pages, collectionSize);
    }

    private static ListCustomEmojisFixedSizeCollection createEmptyCollection() {
      return new ListCustomEmojisFixedSizeCollection(null, 0);
    }

    @Override
    protected ListCustomEmojisFixedSizeCollection createCollection(
        @Nullable List<ListCustomEmojisPage> pages, int collectionSize) {
      return new ListCustomEmojisFixedSizeCollection(pages, collectionSize);
    }
  }

  public static class ListThreadsPagedResponse
      extends AbstractPagedListResponse<
          ListThreadsRequest,
          ListThreadsResponse,
          Thread,
          ListThreadsPage,
          ListThreadsFixedSizeCollection> {

    public static ApiFuture<ListThreadsPagedResponse> createAsync(
        PageContext<ListThreadsRequest, ListThreadsResponse, Thread> context,
        ApiFuture<ListThreadsResponse> futureResponse) {
      ApiFuture<ListThreadsPage> futurePage =
          ListThreadsPage.createEmptyPage().createPageAsync(context, futureResponse);
      return ApiFutures.transform(
          futurePage, input -> new ListThreadsPagedResponse(input), MoreExecutors.directExecutor());
    }

    private ListThreadsPagedResponse(ListThreadsPage page) {
      super(page, ListThreadsFixedSizeCollection.createEmptyCollection());
    }
  }

  public static class ListThreadsPage
      extends AbstractPage<ListThreadsRequest, ListThreadsResponse, Thread, ListThreadsPage> {

    private ListThreadsPage(
        @Nullable PageContext<ListThreadsRequest, ListThreadsResponse, Thread> context,
        @Nullable ListThreadsResponse response) {
      super(context, response);
    }

    private static ListThreadsPage createEmptyPage() {
      return new ListThreadsPage(null, null);
    }

    @Override
    protected ListThreadsPage createPage(
        @Nullable PageContext<ListThreadsRequest, ListThreadsResponse, Thread> context,
        @Nullable ListThreadsResponse response) {
      return new ListThreadsPage(context, response);
    }

    @Override
    public ApiFuture<ListThreadsPage> createPageAsync(
        @Nullable PageContext<ListThreadsRequest, ListThreadsResponse, Thread> context,
        ApiFuture<ListThreadsResponse> futureResponse) {
      return super.createPageAsync(context, futureResponse);
    }
  }

  public static class ListThreadsFixedSizeCollection
      extends AbstractFixedSizeCollection<
          ListThreadsRequest,
          ListThreadsResponse,
          Thread,
          ListThreadsPage,
          ListThreadsFixedSizeCollection> {

    private ListThreadsFixedSizeCollection(
        @Nullable List<ListThreadsPage> pages, int collectionSize) {
      super(pages, collectionSize);
    }

    private static ListThreadsFixedSizeCollection createEmptyCollection() {
      return new ListThreadsFixedSizeCollection(null, 0);
    }

    @Override
    protected ListThreadsFixedSizeCollection createCollection(
        @Nullable List<ListThreadsPage> pages, int collectionSize) {
      return new ListThreadsFixedSizeCollection(pages, collectionSize);
    }
  }

  public static class ListSpaceEventsPagedResponse
      extends AbstractPagedListResponse<
          ListSpaceEventsRequest,
          ListSpaceEventsResponse,
          SpaceEvent,
          ListSpaceEventsPage,
          ListSpaceEventsFixedSizeCollection> {

    public static ApiFuture<ListSpaceEventsPagedResponse> createAsync(
        PageContext<ListSpaceEventsRequest, ListSpaceEventsResponse, SpaceEvent> context,
        ApiFuture<ListSpaceEventsResponse> futureResponse) {
      ApiFuture<ListSpaceEventsPage> futurePage =
          ListSpaceEventsPage.createEmptyPage().createPageAsync(context, futureResponse);
      return ApiFutures.transform(
          futurePage,
          input -> new ListSpaceEventsPagedResponse(input),
          MoreExecutors.directExecutor());
    }

    private ListSpaceEventsPagedResponse(ListSpaceEventsPage page) {
      super(page, ListSpaceEventsFixedSizeCollection.createEmptyCollection());
    }
  }

  public static class ListSpaceEventsPage
      extends AbstractPage<
          ListSpaceEventsRequest, ListSpaceEventsResponse, SpaceEvent, ListSpaceEventsPage> {

    private ListSpaceEventsPage(
        @Nullable PageContext<ListSpaceEventsRequest, ListSpaceEventsResponse, SpaceEvent> context,
        @Nullable ListSpaceEventsResponse response) {
      super(context, response);
    }

    private static ListSpaceEventsPage createEmptyPage() {
      return new ListSpaceEventsPage(null, null);
    }

    @Override
    protected ListSpaceEventsPage createPage(
        @Nullable PageContext<ListSpaceEventsRequest, ListSpaceEventsResponse, SpaceEvent> context,
        @Nullable ListSpaceEventsResponse response) {
      return new ListSpaceEventsPage(context, response);
    }

    @Override
    public ApiFuture<ListSpaceEventsPage> createPageAsync(
        @Nullable PageContext<ListSpaceEventsRequest, ListSpaceEventsResponse, SpaceEvent> context,
        ApiFuture<ListSpaceEventsResponse> futureResponse) {
      return super.createPageAsync(context, futureResponse);
    }
  }

  public static class ListSpaceEventsFixedSizeCollection
      extends AbstractFixedSizeCollection<
          ListSpaceEventsRequest,
          ListSpaceEventsResponse,
          SpaceEvent,
          ListSpaceEventsPage,
          ListSpaceEventsFixedSizeCollection> {

    private ListSpaceEventsFixedSizeCollection(
        @Nullable List<ListSpaceEventsPage> pages, int collectionSize) {
      super(pages, collectionSize);
    }

    private static ListSpaceEventsFixedSizeCollection createEmptyCollection() {
      return new ListSpaceEventsFixedSizeCollection(null, 0);
    }

    @Override
    protected ListSpaceEventsFixedSizeCollection createCollection(
        @Nullable List<ListSpaceEventsPage> pages, int collectionSize) {
      return new ListSpaceEventsFixedSizeCollection(pages, collectionSize);
    }
  }

  public static class ListSectionsPagedResponse
      extends AbstractPagedListResponse<
          ListSectionsRequest,
          ListSectionsResponse,
          Section,
          ListSectionsPage,
          ListSectionsFixedSizeCollection> {

    public static ApiFuture<ListSectionsPagedResponse> createAsync(
        PageContext<ListSectionsRequest, ListSectionsResponse, Section> context,
        ApiFuture<ListSectionsResponse> futureResponse) {
      ApiFuture<ListSectionsPage> futurePage =
          ListSectionsPage.createEmptyPage().createPageAsync(context, futureResponse);
      return ApiFutures.transform(
          futurePage,
          input -> new ListSectionsPagedResponse(input),
          MoreExecutors.directExecutor());
    }

    private ListSectionsPagedResponse(ListSectionsPage page) {
      super(page, ListSectionsFixedSizeCollection.createEmptyCollection());
    }
  }

  public static class ListSectionsPage
      extends AbstractPage<ListSectionsRequest, ListSectionsResponse, Section, ListSectionsPage> {

    private ListSectionsPage(
        @Nullable PageContext<ListSectionsRequest, ListSectionsResponse, Section> context,
        @Nullable ListSectionsResponse response) {
      super(context, response);
    }

    private static ListSectionsPage createEmptyPage() {
      return new ListSectionsPage(null, null);
    }

    @Override
    protected ListSectionsPage createPage(
        @Nullable PageContext<ListSectionsRequest, ListSectionsResponse, Section> context,
        @Nullable ListSectionsResponse response) {
      return new ListSectionsPage(context, response);
    }

    @Override
    public ApiFuture<ListSectionsPage> createPageAsync(
        @Nullable PageContext<ListSectionsRequest, ListSectionsResponse, Section> context,
        ApiFuture<ListSectionsResponse> futureResponse) {
      return super.createPageAsync(context, futureResponse);
    }
  }

  public static class ListSectionsFixedSizeCollection
      extends AbstractFixedSizeCollection<
          ListSectionsRequest,
          ListSectionsResponse,
          Section,
          ListSectionsPage,
          ListSectionsFixedSizeCollection> {

    private ListSectionsFixedSizeCollection(
        @Nullable List<ListSectionsPage> pages, int collectionSize) {
      super(pages, collectionSize);
    }

    private static ListSectionsFixedSizeCollection createEmptyCollection() {
      return new ListSectionsFixedSizeCollection(null, 0);
    }

    @Override
    protected ListSectionsFixedSizeCollection createCollection(
        @Nullable List<ListSectionsPage> pages, int collectionSize) {
      return new ListSectionsFixedSizeCollection(pages, collectionSize);
    }
  }

  public static class ListSectionItemsPagedResponse
      extends AbstractPagedListResponse<
          ListSectionItemsRequest,
          ListSectionItemsResponse,
          SectionItem,
          ListSectionItemsPage,
          ListSectionItemsFixedSizeCollection> {

    public static ApiFuture<ListSectionItemsPagedResponse> createAsync(
        PageContext<ListSectionItemsRequest, ListSectionItemsResponse, SectionItem> context,
        ApiFuture<ListSectionItemsResponse> futureResponse) {
      ApiFuture<ListSectionItemsPage> futurePage =
          ListSectionItemsPage.createEmptyPage().createPageAsync(context, futureResponse);
      return ApiFutures.transform(
          futurePage,
          input -> new ListSectionItemsPagedResponse(input),
          MoreExecutors.directExecutor());
    }

    private ListSectionItemsPagedResponse(ListSectionItemsPage page) {
      super(page, ListSectionItemsFixedSizeCollection.createEmptyCollection());
    }
  }

  public static class ListSectionItemsPage
      extends AbstractPage<
          ListSectionItemsRequest, ListSectionItemsResponse, SectionItem, ListSectionItemsPage> {

    private ListSectionItemsPage(
        @Nullable PageContext<ListSectionItemsRequest, ListSectionItemsResponse, SectionItem>
            context,
        @Nullable ListSectionItemsResponse response) {
      super(context, response);
    }

    private static ListSectionItemsPage createEmptyPage() {
      return new ListSectionItemsPage(null, null);
    }

    @Override
    protected ListSectionItemsPage createPage(
        @Nullable PageContext<ListSectionItemsRequest, ListSectionItemsResponse, SectionItem>
            context,
        @Nullable ListSectionItemsResponse response) {
      return new ListSectionItemsPage(context, response);
    }

    @Override
    public ApiFuture<ListSectionItemsPage> createPageAsync(
        @Nullable PageContext<ListSectionItemsRequest, ListSectionItemsResponse, SectionItem>
            context,
        ApiFuture<ListSectionItemsResponse> futureResponse) {
      return super.createPageAsync(context, futureResponse);
    }
  }

  public static class ListSectionItemsFixedSizeCollection
      extends AbstractFixedSizeCollection<
          ListSectionItemsRequest,
          ListSectionItemsResponse,
          SectionItem,
          ListSectionItemsPage,
          ListSectionItemsFixedSizeCollection> {

    private ListSectionItemsFixedSizeCollection(
        @Nullable List<ListSectionItemsPage> pages, int collectionSize) {
      super(pages, collectionSize);
    }

    private static ListSectionItemsFixedSizeCollection createEmptyCollection() {
      return new ListSectionItemsFixedSizeCollection(null, 0);
    }

    @Override
    protected ListSectionItemsFixedSizeCollection createCollection(
        @Nullable List<ListSectionItemsPage> pages, int collectionSize) {
      return new ListSectionItemsFixedSizeCollection(pages, collectionSize);
    }
  }
}

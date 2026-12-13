/*
 * Copyright 2026 Google LLC
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.google.chat.v1;

import static io.grpc.MethodDescriptor.generateFullMethodName;

/**
 *
 *
 * <pre>
 * Enables developers to build Chat apps and
 * integrations on Google Chat Platform.
 * </pre>
 */
@io.grpc.stub.annotations.GrpcGenerated
public final class ChatServiceGrpc {

  private ChatServiceGrpc() {}

  public static final java.lang.String SERVICE_NAME = "google.chat.v1.ChatService";

  // Static method descriptors that strictly reflect the proto.
  private static volatile io.grpc.MethodDescriptor<
          com.google.chat.v1.CreateMessageRequest, com.google.chat.v1.Message>
      getCreateMessageMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "CreateMessage",
      requestType = com.google.chat.v1.CreateMessageRequest.class,
      responseType = com.google.chat.v1.Message.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.chat.v1.CreateMessageRequest, com.google.chat.v1.Message>
      getCreateMessageMethod() {
    io.grpc.MethodDescriptor<com.google.chat.v1.CreateMessageRequest, com.google.chat.v1.Message>
        getCreateMessageMethod;
    if ((getCreateMessageMethod = ChatServiceGrpc.getCreateMessageMethod) == null) {
      synchronized (ChatServiceGrpc.class) {
        if ((getCreateMessageMethod = ChatServiceGrpc.getCreateMessageMethod) == null) {
          ChatServiceGrpc.getCreateMessageMethod =
              getCreateMessageMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.chat.v1.CreateMessageRequest, com.google.chat.v1.Message>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(generateFullMethodName(SERVICE_NAME, "CreateMessage"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.chat.v1.CreateMessageRequest.getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.chat.v1.Message.getDefaultInstance()))
                      .setSchemaDescriptor(new ChatServiceMethodDescriptorSupplier("CreateMessage"))
                      .build();
        }
      }
    }
    return getCreateMessageMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.chat.v1.ListMessagesRequest, com.google.chat.v1.ListMessagesResponse>
      getListMessagesMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "ListMessages",
      requestType = com.google.chat.v1.ListMessagesRequest.class,
      responseType = com.google.chat.v1.ListMessagesResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.chat.v1.ListMessagesRequest, com.google.chat.v1.ListMessagesResponse>
      getListMessagesMethod() {
    io.grpc.MethodDescriptor<
            com.google.chat.v1.ListMessagesRequest, com.google.chat.v1.ListMessagesResponse>
        getListMessagesMethod;
    if ((getListMessagesMethod = ChatServiceGrpc.getListMessagesMethod) == null) {
      synchronized (ChatServiceGrpc.class) {
        if ((getListMessagesMethod = ChatServiceGrpc.getListMessagesMethod) == null) {
          ChatServiceGrpc.getListMessagesMethod =
              getListMessagesMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.chat.v1.ListMessagesRequest,
                          com.google.chat.v1.ListMessagesResponse>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(generateFullMethodName(SERVICE_NAME, "ListMessages"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.chat.v1.ListMessagesRequest.getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.chat.v1.ListMessagesResponse.getDefaultInstance()))
                      .setSchemaDescriptor(new ChatServiceMethodDescriptorSupplier("ListMessages"))
                      .build();
        }
      }
    }
    return getListMessagesMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.chat.v1.ListMembershipsRequest, com.google.chat.v1.ListMembershipsResponse>
      getListMembershipsMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "ListMemberships",
      requestType = com.google.chat.v1.ListMembershipsRequest.class,
      responseType = com.google.chat.v1.ListMembershipsResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.chat.v1.ListMembershipsRequest, com.google.chat.v1.ListMembershipsResponse>
      getListMembershipsMethod() {
    io.grpc.MethodDescriptor<
            com.google.chat.v1.ListMembershipsRequest, com.google.chat.v1.ListMembershipsResponse>
        getListMembershipsMethod;
    if ((getListMembershipsMethod = ChatServiceGrpc.getListMembershipsMethod) == null) {
      synchronized (ChatServiceGrpc.class) {
        if ((getListMembershipsMethod = ChatServiceGrpc.getListMembershipsMethod) == null) {
          ChatServiceGrpc.getListMembershipsMethod =
              getListMembershipsMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.chat.v1.ListMembershipsRequest,
                          com.google.chat.v1.ListMembershipsResponse>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(generateFullMethodName(SERVICE_NAME, "ListMemberships"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.chat.v1.ListMembershipsRequest.getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.chat.v1.ListMembershipsResponse.getDefaultInstance()))
                      .setSchemaDescriptor(
                          new ChatServiceMethodDescriptorSupplier("ListMemberships"))
                      .build();
        }
      }
    }
    return getListMembershipsMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.chat.v1.GetMembershipRequest, com.google.chat.v1.Membership>
      getGetMembershipMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "GetMembership",
      requestType = com.google.chat.v1.GetMembershipRequest.class,
      responseType = com.google.chat.v1.Membership.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.chat.v1.GetMembershipRequest, com.google.chat.v1.Membership>
      getGetMembershipMethod() {
    io.grpc.MethodDescriptor<com.google.chat.v1.GetMembershipRequest, com.google.chat.v1.Membership>
        getGetMembershipMethod;
    if ((getGetMembershipMethod = ChatServiceGrpc.getGetMembershipMethod) == null) {
      synchronized (ChatServiceGrpc.class) {
        if ((getGetMembershipMethod = ChatServiceGrpc.getGetMembershipMethod) == null) {
          ChatServiceGrpc.getGetMembershipMethod =
              getGetMembershipMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.chat.v1.GetMembershipRequest, com.google.chat.v1.Membership>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(generateFullMethodName(SERVICE_NAME, "GetMembership"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.chat.v1.GetMembershipRequest.getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.chat.v1.Membership.getDefaultInstance()))
                      .setSchemaDescriptor(new ChatServiceMethodDescriptorSupplier("GetMembership"))
                      .build();
        }
      }
    }
    return getGetMembershipMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.chat.v1.GetMessageRequest, com.google.chat.v1.Message>
      getGetMessageMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "GetMessage",
      requestType = com.google.chat.v1.GetMessageRequest.class,
      responseType = com.google.chat.v1.Message.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.chat.v1.GetMessageRequest, com.google.chat.v1.Message>
      getGetMessageMethod() {
    io.grpc.MethodDescriptor<com.google.chat.v1.GetMessageRequest, com.google.chat.v1.Message>
        getGetMessageMethod;
    if ((getGetMessageMethod = ChatServiceGrpc.getGetMessageMethod) == null) {
      synchronized (ChatServiceGrpc.class) {
        if ((getGetMessageMethod = ChatServiceGrpc.getGetMessageMethod) == null) {
          ChatServiceGrpc.getGetMessageMethod =
              getGetMessageMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.chat.v1.GetMessageRequest, com.google.chat.v1.Message>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(generateFullMethodName(SERVICE_NAME, "GetMessage"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.chat.v1.GetMessageRequest.getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.chat.v1.Message.getDefaultInstance()))
                      .setSchemaDescriptor(new ChatServiceMethodDescriptorSupplier("GetMessage"))
                      .build();
        }
      }
    }
    return getGetMessageMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.chat.v1.UpdateMessageRequest, com.google.chat.v1.Message>
      getUpdateMessageMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "UpdateMessage",
      requestType = com.google.chat.v1.UpdateMessageRequest.class,
      responseType = com.google.chat.v1.Message.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.chat.v1.UpdateMessageRequest, com.google.chat.v1.Message>
      getUpdateMessageMethod() {
    io.grpc.MethodDescriptor<com.google.chat.v1.UpdateMessageRequest, com.google.chat.v1.Message>
        getUpdateMessageMethod;
    if ((getUpdateMessageMethod = ChatServiceGrpc.getUpdateMessageMethod) == null) {
      synchronized (ChatServiceGrpc.class) {
        if ((getUpdateMessageMethod = ChatServiceGrpc.getUpdateMessageMethod) == null) {
          ChatServiceGrpc.getUpdateMessageMethod =
              getUpdateMessageMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.chat.v1.UpdateMessageRequest, com.google.chat.v1.Message>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(generateFullMethodName(SERVICE_NAME, "UpdateMessage"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.chat.v1.UpdateMessageRequest.getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.chat.v1.Message.getDefaultInstance()))
                      .setSchemaDescriptor(new ChatServiceMethodDescriptorSupplier("UpdateMessage"))
                      .build();
        }
      }
    }
    return getUpdateMessageMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.chat.v1.DeleteMessageRequest, com.google.protobuf.Empty>
      getDeleteMessageMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "DeleteMessage",
      requestType = com.google.chat.v1.DeleteMessageRequest.class,
      responseType = com.google.protobuf.Empty.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.chat.v1.DeleteMessageRequest, com.google.protobuf.Empty>
      getDeleteMessageMethod() {
    io.grpc.MethodDescriptor<com.google.chat.v1.DeleteMessageRequest, com.google.protobuf.Empty>
        getDeleteMessageMethod;
    if ((getDeleteMessageMethod = ChatServiceGrpc.getDeleteMessageMethod) == null) {
      synchronized (ChatServiceGrpc.class) {
        if ((getDeleteMessageMethod = ChatServiceGrpc.getDeleteMessageMethod) == null) {
          ChatServiceGrpc.getDeleteMessageMethod =
              getDeleteMessageMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.chat.v1.DeleteMessageRequest, com.google.protobuf.Empty>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(generateFullMethodName(SERVICE_NAME, "DeleteMessage"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.chat.v1.DeleteMessageRequest.getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.protobuf.Empty.getDefaultInstance()))
                      .setSchemaDescriptor(new ChatServiceMethodDescriptorSupplier("DeleteMessage"))
                      .build();
        }
      }
    }
    return getDeleteMessageMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.chat.v1.SearchMessagesRequest, com.google.chat.v1.SearchMessagesResponse>
      getSearchMessagesMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "SearchMessages",
      requestType = com.google.chat.v1.SearchMessagesRequest.class,
      responseType = com.google.chat.v1.SearchMessagesResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.chat.v1.SearchMessagesRequest, com.google.chat.v1.SearchMessagesResponse>
      getSearchMessagesMethod() {
    io.grpc.MethodDescriptor<
            com.google.chat.v1.SearchMessagesRequest, com.google.chat.v1.SearchMessagesResponse>
        getSearchMessagesMethod;
    if ((getSearchMessagesMethod = ChatServiceGrpc.getSearchMessagesMethod) == null) {
      synchronized (ChatServiceGrpc.class) {
        if ((getSearchMessagesMethod = ChatServiceGrpc.getSearchMessagesMethod) == null) {
          ChatServiceGrpc.getSearchMessagesMethod =
              getSearchMessagesMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.chat.v1.SearchMessagesRequest,
                          com.google.chat.v1.SearchMessagesResponse>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(generateFullMethodName(SERVICE_NAME, "SearchMessages"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.chat.v1.SearchMessagesRequest.getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.chat.v1.SearchMessagesResponse.getDefaultInstance()))
                      .setSchemaDescriptor(
                          new ChatServiceMethodDescriptorSupplier("SearchMessages"))
                      .build();
        }
      }
    }
    return getSearchMessagesMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.chat.v1.CreateStreamMessageRequest, com.google.chat.v1.StreamMessage>
      getCreateStreamMessageMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "CreateStreamMessage",
      requestType = com.google.chat.v1.CreateStreamMessageRequest.class,
      responseType = com.google.chat.v1.StreamMessage.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.chat.v1.CreateStreamMessageRequest, com.google.chat.v1.StreamMessage>
      getCreateStreamMessageMethod() {
    io.grpc.MethodDescriptor<
            com.google.chat.v1.CreateStreamMessageRequest, com.google.chat.v1.StreamMessage>
        getCreateStreamMessageMethod;
    if ((getCreateStreamMessageMethod = ChatServiceGrpc.getCreateStreamMessageMethod) == null) {
      synchronized (ChatServiceGrpc.class) {
        if ((getCreateStreamMessageMethod = ChatServiceGrpc.getCreateStreamMessageMethod) == null) {
          ChatServiceGrpc.getCreateStreamMessageMethod =
              getCreateStreamMessageMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.chat.v1.CreateStreamMessageRequest,
                          com.google.chat.v1.StreamMessage>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(
                          generateFullMethodName(SERVICE_NAME, "CreateStreamMessage"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.chat.v1.CreateStreamMessageRequest.getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.chat.v1.StreamMessage.getDefaultInstance()))
                      .setSchemaDescriptor(
                          new ChatServiceMethodDescriptorSupplier("CreateStreamMessage"))
                      .build();
        }
      }
    }
    return getCreateStreamMessageMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.chat.v1.AppendStreamMessageContentRequest, com.google.chat.v1.StreamMessage>
      getAppendStreamMessageContentMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "AppendStreamMessageContent",
      requestType = com.google.chat.v1.AppendStreamMessageContentRequest.class,
      responseType = com.google.chat.v1.StreamMessage.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.chat.v1.AppendStreamMessageContentRequest, com.google.chat.v1.StreamMessage>
      getAppendStreamMessageContentMethod() {
    io.grpc.MethodDescriptor<
            com.google.chat.v1.AppendStreamMessageContentRequest, com.google.chat.v1.StreamMessage>
        getAppendStreamMessageContentMethod;
    if ((getAppendStreamMessageContentMethod = ChatServiceGrpc.getAppendStreamMessageContentMethod)
        == null) {
      synchronized (ChatServiceGrpc.class) {
        if ((getAppendStreamMessageContentMethod =
                ChatServiceGrpc.getAppendStreamMessageContentMethod)
            == null) {
          ChatServiceGrpc.getAppendStreamMessageContentMethod =
              getAppendStreamMessageContentMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.chat.v1.AppendStreamMessageContentRequest,
                          com.google.chat.v1.StreamMessage>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(
                          generateFullMethodName(SERVICE_NAME, "AppendStreamMessageContent"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.chat.v1.AppendStreamMessageContentRequest
                                  .getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.chat.v1.StreamMessage.getDefaultInstance()))
                      .setSchemaDescriptor(
                          new ChatServiceMethodDescriptorSupplier("AppendStreamMessageContent"))
                      .build();
        }
      }
    }
    return getAppendStreamMessageContentMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.chat.v1.UpdateStreamMessageRequest, com.google.chat.v1.StreamMessage>
      getUpdateStreamMessageMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "UpdateStreamMessage",
      requestType = com.google.chat.v1.UpdateStreamMessageRequest.class,
      responseType = com.google.chat.v1.StreamMessage.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.chat.v1.UpdateStreamMessageRequest, com.google.chat.v1.StreamMessage>
      getUpdateStreamMessageMethod() {
    io.grpc.MethodDescriptor<
            com.google.chat.v1.UpdateStreamMessageRequest, com.google.chat.v1.StreamMessage>
        getUpdateStreamMessageMethod;
    if ((getUpdateStreamMessageMethod = ChatServiceGrpc.getUpdateStreamMessageMethod) == null) {
      synchronized (ChatServiceGrpc.class) {
        if ((getUpdateStreamMessageMethod = ChatServiceGrpc.getUpdateStreamMessageMethod) == null) {
          ChatServiceGrpc.getUpdateStreamMessageMethod =
              getUpdateStreamMessageMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.chat.v1.UpdateStreamMessageRequest,
                          com.google.chat.v1.StreamMessage>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(
                          generateFullMethodName(SERVICE_NAME, "UpdateStreamMessage"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.chat.v1.UpdateStreamMessageRequest.getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.chat.v1.StreamMessage.getDefaultInstance()))
                      .setSchemaDescriptor(
                          new ChatServiceMethodDescriptorSupplier("UpdateStreamMessage"))
                      .build();
        }
      }
    }
    return getUpdateStreamMessageMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.chat.v1.CommitStreamMessageRequest,
          com.google.chat.v1.CommitStreamMessageResponse>
      getCommitStreamMessageMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "CommitStreamMessage",
      requestType = com.google.chat.v1.CommitStreamMessageRequest.class,
      responseType = com.google.chat.v1.CommitStreamMessageResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.chat.v1.CommitStreamMessageRequest,
          com.google.chat.v1.CommitStreamMessageResponse>
      getCommitStreamMessageMethod() {
    io.grpc.MethodDescriptor<
            com.google.chat.v1.CommitStreamMessageRequest,
            com.google.chat.v1.CommitStreamMessageResponse>
        getCommitStreamMessageMethod;
    if ((getCommitStreamMessageMethod = ChatServiceGrpc.getCommitStreamMessageMethod) == null) {
      synchronized (ChatServiceGrpc.class) {
        if ((getCommitStreamMessageMethod = ChatServiceGrpc.getCommitStreamMessageMethod) == null) {
          ChatServiceGrpc.getCommitStreamMessageMethod =
              getCommitStreamMessageMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.chat.v1.CommitStreamMessageRequest,
                          com.google.chat.v1.CommitStreamMessageResponse>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(
                          generateFullMethodName(SERVICE_NAME, "CommitStreamMessage"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.chat.v1.CommitStreamMessageRequest.getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.chat.v1.CommitStreamMessageResponse.getDefaultInstance()))
                      .setSchemaDescriptor(
                          new ChatServiceMethodDescriptorSupplier("CommitStreamMessage"))
                      .build();
        }
      }
    }
    return getCommitStreamMessageMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.chat.v1.DeleteStreamMessageRequest, com.google.protobuf.Empty>
      getDeleteStreamMessageMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "DeleteStreamMessage",
      requestType = com.google.chat.v1.DeleteStreamMessageRequest.class,
      responseType = com.google.protobuf.Empty.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.chat.v1.DeleteStreamMessageRequest, com.google.protobuf.Empty>
      getDeleteStreamMessageMethod() {
    io.grpc.MethodDescriptor<
            com.google.chat.v1.DeleteStreamMessageRequest, com.google.protobuf.Empty>
        getDeleteStreamMessageMethod;
    if ((getDeleteStreamMessageMethod = ChatServiceGrpc.getDeleteStreamMessageMethod) == null) {
      synchronized (ChatServiceGrpc.class) {
        if ((getDeleteStreamMessageMethod = ChatServiceGrpc.getDeleteStreamMessageMethod) == null) {
          ChatServiceGrpc.getDeleteStreamMessageMethod =
              getDeleteStreamMessageMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.chat.v1.DeleteStreamMessageRequest, com.google.protobuf.Empty>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(
                          generateFullMethodName(SERVICE_NAME, "DeleteStreamMessage"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.chat.v1.DeleteStreamMessageRequest.getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.protobuf.Empty.getDefaultInstance()))
                      .setSchemaDescriptor(
                          new ChatServiceMethodDescriptorSupplier("DeleteStreamMessage"))
                      .build();
        }
      }
    }
    return getDeleteStreamMessageMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.chat.v1.GetAttachmentRequest, com.google.chat.v1.Attachment>
      getGetAttachmentMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "GetAttachment",
      requestType = com.google.chat.v1.GetAttachmentRequest.class,
      responseType = com.google.chat.v1.Attachment.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.chat.v1.GetAttachmentRequest, com.google.chat.v1.Attachment>
      getGetAttachmentMethod() {
    io.grpc.MethodDescriptor<com.google.chat.v1.GetAttachmentRequest, com.google.chat.v1.Attachment>
        getGetAttachmentMethod;
    if ((getGetAttachmentMethod = ChatServiceGrpc.getGetAttachmentMethod) == null) {
      synchronized (ChatServiceGrpc.class) {
        if ((getGetAttachmentMethod = ChatServiceGrpc.getGetAttachmentMethod) == null) {
          ChatServiceGrpc.getGetAttachmentMethod =
              getGetAttachmentMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.chat.v1.GetAttachmentRequest, com.google.chat.v1.Attachment>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(generateFullMethodName(SERVICE_NAME, "GetAttachment"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.chat.v1.GetAttachmentRequest.getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.chat.v1.Attachment.getDefaultInstance()))
                      .setSchemaDescriptor(new ChatServiceMethodDescriptorSupplier("GetAttachment"))
                      .build();
        }
      }
    }
    return getGetAttachmentMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.chat.v1.UploadAttachmentRequest, com.google.chat.v1.UploadAttachmentResponse>
      getUploadAttachmentMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "UploadAttachment",
      requestType = com.google.chat.v1.UploadAttachmentRequest.class,
      responseType = com.google.chat.v1.UploadAttachmentResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.chat.v1.UploadAttachmentRequest, com.google.chat.v1.UploadAttachmentResponse>
      getUploadAttachmentMethod() {
    io.grpc.MethodDescriptor<
            com.google.chat.v1.UploadAttachmentRequest, com.google.chat.v1.UploadAttachmentResponse>
        getUploadAttachmentMethod;
    if ((getUploadAttachmentMethod = ChatServiceGrpc.getUploadAttachmentMethod) == null) {
      synchronized (ChatServiceGrpc.class) {
        if ((getUploadAttachmentMethod = ChatServiceGrpc.getUploadAttachmentMethod) == null) {
          ChatServiceGrpc.getUploadAttachmentMethod =
              getUploadAttachmentMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.chat.v1.UploadAttachmentRequest,
                          com.google.chat.v1.UploadAttachmentResponse>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(generateFullMethodName(SERVICE_NAME, "UploadAttachment"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.chat.v1.UploadAttachmentRequest.getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.chat.v1.UploadAttachmentResponse.getDefaultInstance()))
                      .setSchemaDescriptor(
                          new ChatServiceMethodDescriptorSupplier("UploadAttachment"))
                      .build();
        }
      }
    }
    return getUploadAttachmentMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.chat.v1.ListSpacesRequest, com.google.chat.v1.ListSpacesResponse>
      getListSpacesMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "ListSpaces",
      requestType = com.google.chat.v1.ListSpacesRequest.class,
      responseType = com.google.chat.v1.ListSpacesResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.chat.v1.ListSpacesRequest, com.google.chat.v1.ListSpacesResponse>
      getListSpacesMethod() {
    io.grpc.MethodDescriptor<
            com.google.chat.v1.ListSpacesRequest, com.google.chat.v1.ListSpacesResponse>
        getListSpacesMethod;
    if ((getListSpacesMethod = ChatServiceGrpc.getListSpacesMethod) == null) {
      synchronized (ChatServiceGrpc.class) {
        if ((getListSpacesMethod = ChatServiceGrpc.getListSpacesMethod) == null) {
          ChatServiceGrpc.getListSpacesMethod =
              getListSpacesMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.chat.v1.ListSpacesRequest, com.google.chat.v1.ListSpacesResponse>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(generateFullMethodName(SERVICE_NAME, "ListSpaces"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.chat.v1.ListSpacesRequest.getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.chat.v1.ListSpacesResponse.getDefaultInstance()))
                      .setSchemaDescriptor(new ChatServiceMethodDescriptorSupplier("ListSpaces"))
                      .build();
        }
      }
    }
    return getListSpacesMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.chat.v1.SearchSpacesRequest, com.google.chat.v1.SearchSpacesResponse>
      getSearchSpacesMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "SearchSpaces",
      requestType = com.google.chat.v1.SearchSpacesRequest.class,
      responseType = com.google.chat.v1.SearchSpacesResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.chat.v1.SearchSpacesRequest, com.google.chat.v1.SearchSpacesResponse>
      getSearchSpacesMethod() {
    io.grpc.MethodDescriptor<
            com.google.chat.v1.SearchSpacesRequest, com.google.chat.v1.SearchSpacesResponse>
        getSearchSpacesMethod;
    if ((getSearchSpacesMethod = ChatServiceGrpc.getSearchSpacesMethod) == null) {
      synchronized (ChatServiceGrpc.class) {
        if ((getSearchSpacesMethod = ChatServiceGrpc.getSearchSpacesMethod) == null) {
          ChatServiceGrpc.getSearchSpacesMethod =
              getSearchSpacesMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.chat.v1.SearchSpacesRequest,
                          com.google.chat.v1.SearchSpacesResponse>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(generateFullMethodName(SERVICE_NAME, "SearchSpaces"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.chat.v1.SearchSpacesRequest.getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.chat.v1.SearchSpacesResponse.getDefaultInstance()))
                      .setSchemaDescriptor(new ChatServiceMethodDescriptorSupplier("SearchSpaces"))
                      .build();
        }
      }
    }
    return getSearchSpacesMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.chat.v1.GetSpaceRequest, com.google.chat.v1.Space>
      getGetSpaceMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "GetSpace",
      requestType = com.google.chat.v1.GetSpaceRequest.class,
      responseType = com.google.chat.v1.Space.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.chat.v1.GetSpaceRequest, com.google.chat.v1.Space>
      getGetSpaceMethod() {
    io.grpc.MethodDescriptor<com.google.chat.v1.GetSpaceRequest, com.google.chat.v1.Space>
        getGetSpaceMethod;
    if ((getGetSpaceMethod = ChatServiceGrpc.getGetSpaceMethod) == null) {
      synchronized (ChatServiceGrpc.class) {
        if ((getGetSpaceMethod = ChatServiceGrpc.getGetSpaceMethod) == null) {
          ChatServiceGrpc.getGetSpaceMethod =
              getGetSpaceMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.chat.v1.GetSpaceRequest, com.google.chat.v1.Space>newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(generateFullMethodName(SERVICE_NAME, "GetSpace"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.chat.v1.GetSpaceRequest.getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.chat.v1.Space.getDefaultInstance()))
                      .setSchemaDescriptor(new ChatServiceMethodDescriptorSupplier("GetSpace"))
                      .build();
        }
      }
    }
    return getGetSpaceMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.chat.v1.CreateSpaceRequest, com.google.chat.v1.Space>
      getCreateSpaceMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "CreateSpace",
      requestType = com.google.chat.v1.CreateSpaceRequest.class,
      responseType = com.google.chat.v1.Space.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.chat.v1.CreateSpaceRequest, com.google.chat.v1.Space>
      getCreateSpaceMethod() {
    io.grpc.MethodDescriptor<com.google.chat.v1.CreateSpaceRequest, com.google.chat.v1.Space>
        getCreateSpaceMethod;
    if ((getCreateSpaceMethod = ChatServiceGrpc.getCreateSpaceMethod) == null) {
      synchronized (ChatServiceGrpc.class) {
        if ((getCreateSpaceMethod = ChatServiceGrpc.getCreateSpaceMethod) == null) {
          ChatServiceGrpc.getCreateSpaceMethod =
              getCreateSpaceMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.chat.v1.CreateSpaceRequest, com.google.chat.v1.Space>newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(generateFullMethodName(SERVICE_NAME, "CreateSpace"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.chat.v1.CreateSpaceRequest.getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.chat.v1.Space.getDefaultInstance()))
                      .setSchemaDescriptor(new ChatServiceMethodDescriptorSupplier("CreateSpace"))
                      .build();
        }
      }
    }
    return getCreateSpaceMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.chat.v1.SetUpSpaceRequest, com.google.chat.v1.Space>
      getSetUpSpaceMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "SetUpSpace",
      requestType = com.google.chat.v1.SetUpSpaceRequest.class,
      responseType = com.google.chat.v1.Space.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.chat.v1.SetUpSpaceRequest, com.google.chat.v1.Space>
      getSetUpSpaceMethod() {
    io.grpc.MethodDescriptor<com.google.chat.v1.SetUpSpaceRequest, com.google.chat.v1.Space>
        getSetUpSpaceMethod;
    if ((getSetUpSpaceMethod = ChatServiceGrpc.getSetUpSpaceMethod) == null) {
      synchronized (ChatServiceGrpc.class) {
        if ((getSetUpSpaceMethod = ChatServiceGrpc.getSetUpSpaceMethod) == null) {
          ChatServiceGrpc.getSetUpSpaceMethod =
              getSetUpSpaceMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.chat.v1.SetUpSpaceRequest, com.google.chat.v1.Space>newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(generateFullMethodName(SERVICE_NAME, "SetUpSpace"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.chat.v1.SetUpSpaceRequest.getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.chat.v1.Space.getDefaultInstance()))
                      .setSchemaDescriptor(new ChatServiceMethodDescriptorSupplier("SetUpSpace"))
                      .build();
        }
      }
    }
    return getSetUpSpaceMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.chat.v1.UpdateSpaceRequest, com.google.chat.v1.Space>
      getUpdateSpaceMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "UpdateSpace",
      requestType = com.google.chat.v1.UpdateSpaceRequest.class,
      responseType = com.google.chat.v1.Space.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.chat.v1.UpdateSpaceRequest, com.google.chat.v1.Space>
      getUpdateSpaceMethod() {
    io.grpc.MethodDescriptor<com.google.chat.v1.UpdateSpaceRequest, com.google.chat.v1.Space>
        getUpdateSpaceMethod;
    if ((getUpdateSpaceMethod = ChatServiceGrpc.getUpdateSpaceMethod) == null) {
      synchronized (ChatServiceGrpc.class) {
        if ((getUpdateSpaceMethod = ChatServiceGrpc.getUpdateSpaceMethod) == null) {
          ChatServiceGrpc.getUpdateSpaceMethod =
              getUpdateSpaceMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.chat.v1.UpdateSpaceRequest, com.google.chat.v1.Space>newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(generateFullMethodName(SERVICE_NAME, "UpdateSpace"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.chat.v1.UpdateSpaceRequest.getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.chat.v1.Space.getDefaultInstance()))
                      .setSchemaDescriptor(new ChatServiceMethodDescriptorSupplier("UpdateSpace"))
                      .build();
        }
      }
    }
    return getUpdateSpaceMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.chat.v1.DeleteSpaceRequest, com.google.protobuf.Empty>
      getDeleteSpaceMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "DeleteSpace",
      requestType = com.google.chat.v1.DeleteSpaceRequest.class,
      responseType = com.google.protobuf.Empty.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.chat.v1.DeleteSpaceRequest, com.google.protobuf.Empty>
      getDeleteSpaceMethod() {
    io.grpc.MethodDescriptor<com.google.chat.v1.DeleteSpaceRequest, com.google.protobuf.Empty>
        getDeleteSpaceMethod;
    if ((getDeleteSpaceMethod = ChatServiceGrpc.getDeleteSpaceMethod) == null) {
      synchronized (ChatServiceGrpc.class) {
        if ((getDeleteSpaceMethod = ChatServiceGrpc.getDeleteSpaceMethod) == null) {
          ChatServiceGrpc.getDeleteSpaceMethod =
              getDeleteSpaceMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.chat.v1.DeleteSpaceRequest, com.google.protobuf.Empty>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(generateFullMethodName(SERVICE_NAME, "DeleteSpace"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.chat.v1.DeleteSpaceRequest.getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.protobuf.Empty.getDefaultInstance()))
                      .setSchemaDescriptor(new ChatServiceMethodDescriptorSupplier("DeleteSpace"))
                      .build();
        }
      }
    }
    return getDeleteSpaceMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.chat.v1.CompleteImportSpaceRequest,
          com.google.chat.v1.CompleteImportSpaceResponse>
      getCompleteImportSpaceMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "CompleteImportSpace",
      requestType = com.google.chat.v1.CompleteImportSpaceRequest.class,
      responseType = com.google.chat.v1.CompleteImportSpaceResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.chat.v1.CompleteImportSpaceRequest,
          com.google.chat.v1.CompleteImportSpaceResponse>
      getCompleteImportSpaceMethod() {
    io.grpc.MethodDescriptor<
            com.google.chat.v1.CompleteImportSpaceRequest,
            com.google.chat.v1.CompleteImportSpaceResponse>
        getCompleteImportSpaceMethod;
    if ((getCompleteImportSpaceMethod = ChatServiceGrpc.getCompleteImportSpaceMethod) == null) {
      synchronized (ChatServiceGrpc.class) {
        if ((getCompleteImportSpaceMethod = ChatServiceGrpc.getCompleteImportSpaceMethod) == null) {
          ChatServiceGrpc.getCompleteImportSpaceMethod =
              getCompleteImportSpaceMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.chat.v1.CompleteImportSpaceRequest,
                          com.google.chat.v1.CompleteImportSpaceResponse>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(
                          generateFullMethodName(SERVICE_NAME, "CompleteImportSpace"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.chat.v1.CompleteImportSpaceRequest.getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.chat.v1.CompleteImportSpaceResponse.getDefaultInstance()))
                      .setSchemaDescriptor(
                          new ChatServiceMethodDescriptorSupplier("CompleteImportSpace"))
                      .build();
        }
      }
    }
    return getCompleteImportSpaceMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.chat.v1.FindDirectMessageRequest, com.google.chat.v1.Space>
      getFindDirectMessageMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "FindDirectMessage",
      requestType = com.google.chat.v1.FindDirectMessageRequest.class,
      responseType = com.google.chat.v1.Space.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.chat.v1.FindDirectMessageRequest, com.google.chat.v1.Space>
      getFindDirectMessageMethod() {
    io.grpc.MethodDescriptor<com.google.chat.v1.FindDirectMessageRequest, com.google.chat.v1.Space>
        getFindDirectMessageMethod;
    if ((getFindDirectMessageMethod = ChatServiceGrpc.getFindDirectMessageMethod) == null) {
      synchronized (ChatServiceGrpc.class) {
        if ((getFindDirectMessageMethod = ChatServiceGrpc.getFindDirectMessageMethod) == null) {
          ChatServiceGrpc.getFindDirectMessageMethod =
              getFindDirectMessageMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.chat.v1.FindDirectMessageRequest, com.google.chat.v1.Space>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(generateFullMethodName(SERVICE_NAME, "FindDirectMessage"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.chat.v1.FindDirectMessageRequest.getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.chat.v1.Space.getDefaultInstance()))
                      .setSchemaDescriptor(
                          new ChatServiceMethodDescriptorSupplier("FindDirectMessage"))
                      .build();
        }
      }
    }
    return getFindDirectMessageMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.chat.v1.FindGroupChatsRequest, com.google.chat.v1.FindGroupChatsResponse>
      getFindGroupChatsMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "FindGroupChats",
      requestType = com.google.chat.v1.FindGroupChatsRequest.class,
      responseType = com.google.chat.v1.FindGroupChatsResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.chat.v1.FindGroupChatsRequest, com.google.chat.v1.FindGroupChatsResponse>
      getFindGroupChatsMethod() {
    io.grpc.MethodDescriptor<
            com.google.chat.v1.FindGroupChatsRequest, com.google.chat.v1.FindGroupChatsResponse>
        getFindGroupChatsMethod;
    if ((getFindGroupChatsMethod = ChatServiceGrpc.getFindGroupChatsMethod) == null) {
      synchronized (ChatServiceGrpc.class) {
        if ((getFindGroupChatsMethod = ChatServiceGrpc.getFindGroupChatsMethod) == null) {
          ChatServiceGrpc.getFindGroupChatsMethod =
              getFindGroupChatsMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.chat.v1.FindGroupChatsRequest,
                          com.google.chat.v1.FindGroupChatsResponse>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(generateFullMethodName(SERVICE_NAME, "FindGroupChats"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.chat.v1.FindGroupChatsRequest.getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.chat.v1.FindGroupChatsResponse.getDefaultInstance()))
                      .setSchemaDescriptor(
                          new ChatServiceMethodDescriptorSupplier("FindGroupChats"))
                      .build();
        }
      }
    }
    return getFindGroupChatsMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.chat.v1.CreateMembershipRequest, com.google.chat.v1.Membership>
      getCreateMembershipMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "CreateMembership",
      requestType = com.google.chat.v1.CreateMembershipRequest.class,
      responseType = com.google.chat.v1.Membership.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.chat.v1.CreateMembershipRequest, com.google.chat.v1.Membership>
      getCreateMembershipMethod() {
    io.grpc.MethodDescriptor<
            com.google.chat.v1.CreateMembershipRequest, com.google.chat.v1.Membership>
        getCreateMembershipMethod;
    if ((getCreateMembershipMethod = ChatServiceGrpc.getCreateMembershipMethod) == null) {
      synchronized (ChatServiceGrpc.class) {
        if ((getCreateMembershipMethod = ChatServiceGrpc.getCreateMembershipMethod) == null) {
          ChatServiceGrpc.getCreateMembershipMethod =
              getCreateMembershipMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.chat.v1.CreateMembershipRequest, com.google.chat.v1.Membership>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(generateFullMethodName(SERVICE_NAME, "CreateMembership"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.chat.v1.CreateMembershipRequest.getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.chat.v1.Membership.getDefaultInstance()))
                      .setSchemaDescriptor(
                          new ChatServiceMethodDescriptorSupplier("CreateMembership"))
                      .build();
        }
      }
    }
    return getCreateMembershipMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.chat.v1.UpdateMembershipRequest, com.google.chat.v1.Membership>
      getUpdateMembershipMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "UpdateMembership",
      requestType = com.google.chat.v1.UpdateMembershipRequest.class,
      responseType = com.google.chat.v1.Membership.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.chat.v1.UpdateMembershipRequest, com.google.chat.v1.Membership>
      getUpdateMembershipMethod() {
    io.grpc.MethodDescriptor<
            com.google.chat.v1.UpdateMembershipRequest, com.google.chat.v1.Membership>
        getUpdateMembershipMethod;
    if ((getUpdateMembershipMethod = ChatServiceGrpc.getUpdateMembershipMethod) == null) {
      synchronized (ChatServiceGrpc.class) {
        if ((getUpdateMembershipMethod = ChatServiceGrpc.getUpdateMembershipMethod) == null) {
          ChatServiceGrpc.getUpdateMembershipMethod =
              getUpdateMembershipMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.chat.v1.UpdateMembershipRequest, com.google.chat.v1.Membership>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(generateFullMethodName(SERVICE_NAME, "UpdateMembership"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.chat.v1.UpdateMembershipRequest.getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.chat.v1.Membership.getDefaultInstance()))
                      .setSchemaDescriptor(
                          new ChatServiceMethodDescriptorSupplier("UpdateMembership"))
                      .build();
        }
      }
    }
    return getUpdateMembershipMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.chat.v1.DeleteMembershipRequest, com.google.chat.v1.Membership>
      getDeleteMembershipMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "DeleteMembership",
      requestType = com.google.chat.v1.DeleteMembershipRequest.class,
      responseType = com.google.chat.v1.Membership.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.chat.v1.DeleteMembershipRequest, com.google.chat.v1.Membership>
      getDeleteMembershipMethod() {
    io.grpc.MethodDescriptor<
            com.google.chat.v1.DeleteMembershipRequest, com.google.chat.v1.Membership>
        getDeleteMembershipMethod;
    if ((getDeleteMembershipMethod = ChatServiceGrpc.getDeleteMembershipMethod) == null) {
      synchronized (ChatServiceGrpc.class) {
        if ((getDeleteMembershipMethod = ChatServiceGrpc.getDeleteMembershipMethod) == null) {
          ChatServiceGrpc.getDeleteMembershipMethod =
              getDeleteMembershipMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.chat.v1.DeleteMembershipRequest, com.google.chat.v1.Membership>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(generateFullMethodName(SERVICE_NAME, "DeleteMembership"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.chat.v1.DeleteMembershipRequest.getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.chat.v1.Membership.getDefaultInstance()))
                      .setSchemaDescriptor(
                          new ChatServiceMethodDescriptorSupplier("DeleteMembership"))
                      .build();
        }
      }
    }
    return getDeleteMembershipMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.chat.v1.CreateReactionRequest, com.google.chat.v1.Reaction>
      getCreateReactionMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "CreateReaction",
      requestType = com.google.chat.v1.CreateReactionRequest.class,
      responseType = com.google.chat.v1.Reaction.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.chat.v1.CreateReactionRequest, com.google.chat.v1.Reaction>
      getCreateReactionMethod() {
    io.grpc.MethodDescriptor<com.google.chat.v1.CreateReactionRequest, com.google.chat.v1.Reaction>
        getCreateReactionMethod;
    if ((getCreateReactionMethod = ChatServiceGrpc.getCreateReactionMethod) == null) {
      synchronized (ChatServiceGrpc.class) {
        if ((getCreateReactionMethod = ChatServiceGrpc.getCreateReactionMethod) == null) {
          ChatServiceGrpc.getCreateReactionMethod =
              getCreateReactionMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.chat.v1.CreateReactionRequest, com.google.chat.v1.Reaction>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(generateFullMethodName(SERVICE_NAME, "CreateReaction"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.chat.v1.CreateReactionRequest.getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.chat.v1.Reaction.getDefaultInstance()))
                      .setSchemaDescriptor(
                          new ChatServiceMethodDescriptorSupplier("CreateReaction"))
                      .build();
        }
      }
    }
    return getCreateReactionMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.chat.v1.ListReactionsRequest, com.google.chat.v1.ListReactionsResponse>
      getListReactionsMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "ListReactions",
      requestType = com.google.chat.v1.ListReactionsRequest.class,
      responseType = com.google.chat.v1.ListReactionsResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.chat.v1.ListReactionsRequest, com.google.chat.v1.ListReactionsResponse>
      getListReactionsMethod() {
    io.grpc.MethodDescriptor<
            com.google.chat.v1.ListReactionsRequest, com.google.chat.v1.ListReactionsResponse>
        getListReactionsMethod;
    if ((getListReactionsMethod = ChatServiceGrpc.getListReactionsMethod) == null) {
      synchronized (ChatServiceGrpc.class) {
        if ((getListReactionsMethod = ChatServiceGrpc.getListReactionsMethod) == null) {
          ChatServiceGrpc.getListReactionsMethod =
              getListReactionsMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.chat.v1.ListReactionsRequest,
                          com.google.chat.v1.ListReactionsResponse>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(generateFullMethodName(SERVICE_NAME, "ListReactions"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.chat.v1.ListReactionsRequest.getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.chat.v1.ListReactionsResponse.getDefaultInstance()))
                      .setSchemaDescriptor(new ChatServiceMethodDescriptorSupplier("ListReactions"))
                      .build();
        }
      }
    }
    return getListReactionsMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.chat.v1.DeleteReactionRequest, com.google.protobuf.Empty>
      getDeleteReactionMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "DeleteReaction",
      requestType = com.google.chat.v1.DeleteReactionRequest.class,
      responseType = com.google.protobuf.Empty.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.chat.v1.DeleteReactionRequest, com.google.protobuf.Empty>
      getDeleteReactionMethod() {
    io.grpc.MethodDescriptor<com.google.chat.v1.DeleteReactionRequest, com.google.protobuf.Empty>
        getDeleteReactionMethod;
    if ((getDeleteReactionMethod = ChatServiceGrpc.getDeleteReactionMethod) == null) {
      synchronized (ChatServiceGrpc.class) {
        if ((getDeleteReactionMethod = ChatServiceGrpc.getDeleteReactionMethod) == null) {
          ChatServiceGrpc.getDeleteReactionMethod =
              getDeleteReactionMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.chat.v1.DeleteReactionRequest, com.google.protobuf.Empty>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(generateFullMethodName(SERVICE_NAME, "DeleteReaction"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.chat.v1.DeleteReactionRequest.getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.protobuf.Empty.getDefaultInstance()))
                      .setSchemaDescriptor(
                          new ChatServiceMethodDescriptorSupplier("DeleteReaction"))
                      .build();
        }
      }
    }
    return getDeleteReactionMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.chat.v1.ListMessagePinsRequest, com.google.chat.v1.ListMessagePinsResponse>
      getListMessagePinsMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "ListMessagePins",
      requestType = com.google.chat.v1.ListMessagePinsRequest.class,
      responseType = com.google.chat.v1.ListMessagePinsResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.chat.v1.ListMessagePinsRequest, com.google.chat.v1.ListMessagePinsResponse>
      getListMessagePinsMethod() {
    io.grpc.MethodDescriptor<
            com.google.chat.v1.ListMessagePinsRequest, com.google.chat.v1.ListMessagePinsResponse>
        getListMessagePinsMethod;
    if ((getListMessagePinsMethod = ChatServiceGrpc.getListMessagePinsMethod) == null) {
      synchronized (ChatServiceGrpc.class) {
        if ((getListMessagePinsMethod = ChatServiceGrpc.getListMessagePinsMethod) == null) {
          ChatServiceGrpc.getListMessagePinsMethod =
              getListMessagePinsMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.chat.v1.ListMessagePinsRequest,
                          com.google.chat.v1.ListMessagePinsResponse>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(generateFullMethodName(SERVICE_NAME, "ListMessagePins"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.chat.v1.ListMessagePinsRequest.getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.chat.v1.ListMessagePinsResponse.getDefaultInstance()))
                      .setSchemaDescriptor(
                          new ChatServiceMethodDescriptorSupplier("ListMessagePins"))
                      .build();
        }
      }
    }
    return getListMessagePinsMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.chat.v1.CreateMessagePinRequest, com.google.chat.v1.MessagePin>
      getCreateMessagePinMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "CreateMessagePin",
      requestType = com.google.chat.v1.CreateMessagePinRequest.class,
      responseType = com.google.chat.v1.MessagePin.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.chat.v1.CreateMessagePinRequest, com.google.chat.v1.MessagePin>
      getCreateMessagePinMethod() {
    io.grpc.MethodDescriptor<
            com.google.chat.v1.CreateMessagePinRequest, com.google.chat.v1.MessagePin>
        getCreateMessagePinMethod;
    if ((getCreateMessagePinMethod = ChatServiceGrpc.getCreateMessagePinMethod) == null) {
      synchronized (ChatServiceGrpc.class) {
        if ((getCreateMessagePinMethod = ChatServiceGrpc.getCreateMessagePinMethod) == null) {
          ChatServiceGrpc.getCreateMessagePinMethod =
              getCreateMessagePinMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.chat.v1.CreateMessagePinRequest, com.google.chat.v1.MessagePin>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(generateFullMethodName(SERVICE_NAME, "CreateMessagePin"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.chat.v1.CreateMessagePinRequest.getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.chat.v1.MessagePin.getDefaultInstance()))
                      .setSchemaDescriptor(
                          new ChatServiceMethodDescriptorSupplier("CreateMessagePin"))
                      .build();
        }
      }
    }
    return getCreateMessagePinMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.chat.v1.DeleteMessagePinRequest, com.google.protobuf.Empty>
      getDeleteMessagePinMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "DeleteMessagePin",
      requestType = com.google.chat.v1.DeleteMessagePinRequest.class,
      responseType = com.google.protobuf.Empty.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.chat.v1.DeleteMessagePinRequest, com.google.protobuf.Empty>
      getDeleteMessagePinMethod() {
    io.grpc.MethodDescriptor<com.google.chat.v1.DeleteMessagePinRequest, com.google.protobuf.Empty>
        getDeleteMessagePinMethod;
    if ((getDeleteMessagePinMethod = ChatServiceGrpc.getDeleteMessagePinMethod) == null) {
      synchronized (ChatServiceGrpc.class) {
        if ((getDeleteMessagePinMethod = ChatServiceGrpc.getDeleteMessagePinMethod) == null) {
          ChatServiceGrpc.getDeleteMessagePinMethod =
              getDeleteMessagePinMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.chat.v1.DeleteMessagePinRequest, com.google.protobuf.Empty>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(generateFullMethodName(SERVICE_NAME, "DeleteMessagePin"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.chat.v1.DeleteMessagePinRequest.getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.protobuf.Empty.getDefaultInstance()))
                      .setSchemaDescriptor(
                          new ChatServiceMethodDescriptorSupplier("DeleteMessagePin"))
                      .build();
        }
      }
    }
    return getDeleteMessagePinMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.chat.v1.CreateCustomEmojiRequest, com.google.chat.v1.CustomEmoji>
      getCreateCustomEmojiMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "CreateCustomEmoji",
      requestType = com.google.chat.v1.CreateCustomEmojiRequest.class,
      responseType = com.google.chat.v1.CustomEmoji.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.chat.v1.CreateCustomEmojiRequest, com.google.chat.v1.CustomEmoji>
      getCreateCustomEmojiMethod() {
    io.grpc.MethodDescriptor<
            com.google.chat.v1.CreateCustomEmojiRequest, com.google.chat.v1.CustomEmoji>
        getCreateCustomEmojiMethod;
    if ((getCreateCustomEmojiMethod = ChatServiceGrpc.getCreateCustomEmojiMethod) == null) {
      synchronized (ChatServiceGrpc.class) {
        if ((getCreateCustomEmojiMethod = ChatServiceGrpc.getCreateCustomEmojiMethod) == null) {
          ChatServiceGrpc.getCreateCustomEmojiMethod =
              getCreateCustomEmojiMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.chat.v1.CreateCustomEmojiRequest, com.google.chat.v1.CustomEmoji>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(generateFullMethodName(SERVICE_NAME, "CreateCustomEmoji"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.chat.v1.CreateCustomEmojiRequest.getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.chat.v1.CustomEmoji.getDefaultInstance()))
                      .setSchemaDescriptor(
                          new ChatServiceMethodDescriptorSupplier("CreateCustomEmoji"))
                      .build();
        }
      }
    }
    return getCreateCustomEmojiMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.chat.v1.GetCustomEmojiRequest, com.google.chat.v1.CustomEmoji>
      getGetCustomEmojiMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "GetCustomEmoji",
      requestType = com.google.chat.v1.GetCustomEmojiRequest.class,
      responseType = com.google.chat.v1.CustomEmoji.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.chat.v1.GetCustomEmojiRequest, com.google.chat.v1.CustomEmoji>
      getGetCustomEmojiMethod() {
    io.grpc.MethodDescriptor<
            com.google.chat.v1.GetCustomEmojiRequest, com.google.chat.v1.CustomEmoji>
        getGetCustomEmojiMethod;
    if ((getGetCustomEmojiMethod = ChatServiceGrpc.getGetCustomEmojiMethod) == null) {
      synchronized (ChatServiceGrpc.class) {
        if ((getGetCustomEmojiMethod = ChatServiceGrpc.getGetCustomEmojiMethod) == null) {
          ChatServiceGrpc.getGetCustomEmojiMethod =
              getGetCustomEmojiMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.chat.v1.GetCustomEmojiRequest, com.google.chat.v1.CustomEmoji>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(generateFullMethodName(SERVICE_NAME, "GetCustomEmoji"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.chat.v1.GetCustomEmojiRequest.getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.chat.v1.CustomEmoji.getDefaultInstance()))
                      .setSchemaDescriptor(
                          new ChatServiceMethodDescriptorSupplier("GetCustomEmoji"))
                      .build();
        }
      }
    }
    return getGetCustomEmojiMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.chat.v1.ListCustomEmojisRequest, com.google.chat.v1.ListCustomEmojisResponse>
      getListCustomEmojisMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "ListCustomEmojis",
      requestType = com.google.chat.v1.ListCustomEmojisRequest.class,
      responseType = com.google.chat.v1.ListCustomEmojisResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.chat.v1.ListCustomEmojisRequest, com.google.chat.v1.ListCustomEmojisResponse>
      getListCustomEmojisMethod() {
    io.grpc.MethodDescriptor<
            com.google.chat.v1.ListCustomEmojisRequest, com.google.chat.v1.ListCustomEmojisResponse>
        getListCustomEmojisMethod;
    if ((getListCustomEmojisMethod = ChatServiceGrpc.getListCustomEmojisMethod) == null) {
      synchronized (ChatServiceGrpc.class) {
        if ((getListCustomEmojisMethod = ChatServiceGrpc.getListCustomEmojisMethod) == null) {
          ChatServiceGrpc.getListCustomEmojisMethod =
              getListCustomEmojisMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.chat.v1.ListCustomEmojisRequest,
                          com.google.chat.v1.ListCustomEmojisResponse>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(generateFullMethodName(SERVICE_NAME, "ListCustomEmojis"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.chat.v1.ListCustomEmojisRequest.getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.chat.v1.ListCustomEmojisResponse.getDefaultInstance()))
                      .setSchemaDescriptor(
                          new ChatServiceMethodDescriptorSupplier("ListCustomEmojis"))
                      .build();
        }
      }
    }
    return getListCustomEmojisMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.chat.v1.DeleteCustomEmojiRequest, com.google.protobuf.Empty>
      getDeleteCustomEmojiMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "DeleteCustomEmoji",
      requestType = com.google.chat.v1.DeleteCustomEmojiRequest.class,
      responseType = com.google.protobuf.Empty.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.chat.v1.DeleteCustomEmojiRequest, com.google.protobuf.Empty>
      getDeleteCustomEmojiMethod() {
    io.grpc.MethodDescriptor<com.google.chat.v1.DeleteCustomEmojiRequest, com.google.protobuf.Empty>
        getDeleteCustomEmojiMethod;
    if ((getDeleteCustomEmojiMethod = ChatServiceGrpc.getDeleteCustomEmojiMethod) == null) {
      synchronized (ChatServiceGrpc.class) {
        if ((getDeleteCustomEmojiMethod = ChatServiceGrpc.getDeleteCustomEmojiMethod) == null) {
          ChatServiceGrpc.getDeleteCustomEmojiMethod =
              getDeleteCustomEmojiMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.chat.v1.DeleteCustomEmojiRequest, com.google.protobuf.Empty>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(generateFullMethodName(SERVICE_NAME, "DeleteCustomEmoji"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.chat.v1.DeleteCustomEmojiRequest.getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.protobuf.Empty.getDefaultInstance()))
                      .setSchemaDescriptor(
                          new ChatServiceMethodDescriptorSupplier("DeleteCustomEmoji"))
                      .build();
        }
      }
    }
    return getDeleteCustomEmojiMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.chat.v1.GetSpaceReadStateRequest, com.google.chat.v1.SpaceReadState>
      getGetSpaceReadStateMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "GetSpaceReadState",
      requestType = com.google.chat.v1.GetSpaceReadStateRequest.class,
      responseType = com.google.chat.v1.SpaceReadState.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.chat.v1.GetSpaceReadStateRequest, com.google.chat.v1.SpaceReadState>
      getGetSpaceReadStateMethod() {
    io.grpc.MethodDescriptor<
            com.google.chat.v1.GetSpaceReadStateRequest, com.google.chat.v1.SpaceReadState>
        getGetSpaceReadStateMethod;
    if ((getGetSpaceReadStateMethod = ChatServiceGrpc.getGetSpaceReadStateMethod) == null) {
      synchronized (ChatServiceGrpc.class) {
        if ((getGetSpaceReadStateMethod = ChatServiceGrpc.getGetSpaceReadStateMethod) == null) {
          ChatServiceGrpc.getGetSpaceReadStateMethod =
              getGetSpaceReadStateMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.chat.v1.GetSpaceReadStateRequest,
                          com.google.chat.v1.SpaceReadState>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(generateFullMethodName(SERVICE_NAME, "GetSpaceReadState"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.chat.v1.GetSpaceReadStateRequest.getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.chat.v1.SpaceReadState.getDefaultInstance()))
                      .setSchemaDescriptor(
                          new ChatServiceMethodDescriptorSupplier("GetSpaceReadState"))
                      .build();
        }
      }
    }
    return getGetSpaceReadStateMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.chat.v1.UpdateSpaceReadStateRequest, com.google.chat.v1.SpaceReadState>
      getUpdateSpaceReadStateMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "UpdateSpaceReadState",
      requestType = com.google.chat.v1.UpdateSpaceReadStateRequest.class,
      responseType = com.google.chat.v1.SpaceReadState.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.chat.v1.UpdateSpaceReadStateRequest, com.google.chat.v1.SpaceReadState>
      getUpdateSpaceReadStateMethod() {
    io.grpc.MethodDescriptor<
            com.google.chat.v1.UpdateSpaceReadStateRequest, com.google.chat.v1.SpaceReadState>
        getUpdateSpaceReadStateMethod;
    if ((getUpdateSpaceReadStateMethod = ChatServiceGrpc.getUpdateSpaceReadStateMethod) == null) {
      synchronized (ChatServiceGrpc.class) {
        if ((getUpdateSpaceReadStateMethod = ChatServiceGrpc.getUpdateSpaceReadStateMethod)
            == null) {
          ChatServiceGrpc.getUpdateSpaceReadStateMethod =
              getUpdateSpaceReadStateMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.chat.v1.UpdateSpaceReadStateRequest,
                          com.google.chat.v1.SpaceReadState>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(
                          generateFullMethodName(SERVICE_NAME, "UpdateSpaceReadState"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.chat.v1.UpdateSpaceReadStateRequest.getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.chat.v1.SpaceReadState.getDefaultInstance()))
                      .setSchemaDescriptor(
                          new ChatServiceMethodDescriptorSupplier("UpdateSpaceReadState"))
                      .build();
        }
      }
    }
    return getUpdateSpaceReadStateMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.chat.v1.UpdateThreadReadStateRequest, com.google.chat.v1.ThreadReadState>
      getUpdateThreadReadStateMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "UpdateThreadReadState",
      requestType = com.google.chat.v1.UpdateThreadReadStateRequest.class,
      responseType = com.google.chat.v1.ThreadReadState.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.chat.v1.UpdateThreadReadStateRequest, com.google.chat.v1.ThreadReadState>
      getUpdateThreadReadStateMethod() {
    io.grpc.MethodDescriptor<
            com.google.chat.v1.UpdateThreadReadStateRequest, com.google.chat.v1.ThreadReadState>
        getUpdateThreadReadStateMethod;
    if ((getUpdateThreadReadStateMethod = ChatServiceGrpc.getUpdateThreadReadStateMethod) == null) {
      synchronized (ChatServiceGrpc.class) {
        if ((getUpdateThreadReadStateMethod = ChatServiceGrpc.getUpdateThreadReadStateMethod)
            == null) {
          ChatServiceGrpc.getUpdateThreadReadStateMethod =
              getUpdateThreadReadStateMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.chat.v1.UpdateThreadReadStateRequest,
                          com.google.chat.v1.ThreadReadState>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(
                          generateFullMethodName(SERVICE_NAME, "UpdateThreadReadState"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.chat.v1.UpdateThreadReadStateRequest.getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.chat.v1.ThreadReadState.getDefaultInstance()))
                      .setSchemaDescriptor(
                          new ChatServiceMethodDescriptorSupplier("UpdateThreadReadState"))
                      .build();
        }
      }
    }
    return getUpdateThreadReadStateMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.chat.v1.GetThreadReadStateRequest, com.google.chat.v1.ThreadReadState>
      getGetThreadReadStateMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "GetThreadReadState",
      requestType = com.google.chat.v1.GetThreadReadStateRequest.class,
      responseType = com.google.chat.v1.ThreadReadState.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.chat.v1.GetThreadReadStateRequest, com.google.chat.v1.ThreadReadState>
      getGetThreadReadStateMethod() {
    io.grpc.MethodDescriptor<
            com.google.chat.v1.GetThreadReadStateRequest, com.google.chat.v1.ThreadReadState>
        getGetThreadReadStateMethod;
    if ((getGetThreadReadStateMethod = ChatServiceGrpc.getGetThreadReadStateMethod) == null) {
      synchronized (ChatServiceGrpc.class) {
        if ((getGetThreadReadStateMethod = ChatServiceGrpc.getGetThreadReadStateMethod) == null) {
          ChatServiceGrpc.getGetThreadReadStateMethod =
              getGetThreadReadStateMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.chat.v1.GetThreadReadStateRequest,
                          com.google.chat.v1.ThreadReadState>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(generateFullMethodName(SERVICE_NAME, "GetThreadReadState"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.chat.v1.GetThreadReadStateRequest.getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.chat.v1.ThreadReadState.getDefaultInstance()))
                      .setSchemaDescriptor(
                          new ChatServiceMethodDescriptorSupplier("GetThreadReadState"))
                      .build();
        }
      }
    }
    return getGetThreadReadStateMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.chat.v1.GetThreadRequest, com.google.chat.v1.Thread>
      getGetThreadMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "GetThread",
      requestType = com.google.chat.v1.GetThreadRequest.class,
      responseType = com.google.chat.v1.Thread.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.chat.v1.GetThreadRequest, com.google.chat.v1.Thread>
      getGetThreadMethod() {
    io.grpc.MethodDescriptor<com.google.chat.v1.GetThreadRequest, com.google.chat.v1.Thread>
        getGetThreadMethod;
    if ((getGetThreadMethod = ChatServiceGrpc.getGetThreadMethod) == null) {
      synchronized (ChatServiceGrpc.class) {
        if ((getGetThreadMethod = ChatServiceGrpc.getGetThreadMethod) == null) {
          ChatServiceGrpc.getGetThreadMethod =
              getGetThreadMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.chat.v1.GetThreadRequest, com.google.chat.v1.Thread>newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(generateFullMethodName(SERVICE_NAME, "GetThread"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.chat.v1.GetThreadRequest.getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.chat.v1.Thread.getDefaultInstance()))
                      .setSchemaDescriptor(new ChatServiceMethodDescriptorSupplier("GetThread"))
                      .build();
        }
      }
    }
    return getGetThreadMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.chat.v1.UpdateThreadRequest, com.google.chat.v1.Thread>
      getUpdateThreadMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "UpdateThread",
      requestType = com.google.chat.v1.UpdateThreadRequest.class,
      responseType = com.google.chat.v1.Thread.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.chat.v1.UpdateThreadRequest, com.google.chat.v1.Thread>
      getUpdateThreadMethod() {
    io.grpc.MethodDescriptor<com.google.chat.v1.UpdateThreadRequest, com.google.chat.v1.Thread>
        getUpdateThreadMethod;
    if ((getUpdateThreadMethod = ChatServiceGrpc.getUpdateThreadMethod) == null) {
      synchronized (ChatServiceGrpc.class) {
        if ((getUpdateThreadMethod = ChatServiceGrpc.getUpdateThreadMethod) == null) {
          ChatServiceGrpc.getUpdateThreadMethod =
              getUpdateThreadMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.chat.v1.UpdateThreadRequest, com.google.chat.v1.Thread>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(generateFullMethodName(SERVICE_NAME, "UpdateThread"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.chat.v1.UpdateThreadRequest.getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.chat.v1.Thread.getDefaultInstance()))
                      .setSchemaDescriptor(new ChatServiceMethodDescriptorSupplier("UpdateThread"))
                      .build();
        }
      }
    }
    return getUpdateThreadMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.chat.v1.ListThreadsRequest, com.google.chat.v1.ListThreadsResponse>
      getListThreadsMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "ListThreads",
      requestType = com.google.chat.v1.ListThreadsRequest.class,
      responseType = com.google.chat.v1.ListThreadsResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.chat.v1.ListThreadsRequest, com.google.chat.v1.ListThreadsResponse>
      getListThreadsMethod() {
    io.grpc.MethodDescriptor<
            com.google.chat.v1.ListThreadsRequest, com.google.chat.v1.ListThreadsResponse>
        getListThreadsMethod;
    if ((getListThreadsMethod = ChatServiceGrpc.getListThreadsMethod) == null) {
      synchronized (ChatServiceGrpc.class) {
        if ((getListThreadsMethod = ChatServiceGrpc.getListThreadsMethod) == null) {
          ChatServiceGrpc.getListThreadsMethod =
              getListThreadsMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.chat.v1.ListThreadsRequest,
                          com.google.chat.v1.ListThreadsResponse>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(generateFullMethodName(SERVICE_NAME, "ListThreads"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.chat.v1.ListThreadsRequest.getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.chat.v1.ListThreadsResponse.getDefaultInstance()))
                      .setSchemaDescriptor(new ChatServiceMethodDescriptorSupplier("ListThreads"))
                      .build();
        }
      }
    }
    return getListThreadsMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.chat.v1.GetAvailabilityRequest, com.google.chat.v1.Availability>
      getGetAvailabilityMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "GetAvailability",
      requestType = com.google.chat.v1.GetAvailabilityRequest.class,
      responseType = com.google.chat.v1.Availability.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.chat.v1.GetAvailabilityRequest, com.google.chat.v1.Availability>
      getGetAvailabilityMethod() {
    io.grpc.MethodDescriptor<
            com.google.chat.v1.GetAvailabilityRequest, com.google.chat.v1.Availability>
        getGetAvailabilityMethod;
    if ((getGetAvailabilityMethod = ChatServiceGrpc.getGetAvailabilityMethod) == null) {
      synchronized (ChatServiceGrpc.class) {
        if ((getGetAvailabilityMethod = ChatServiceGrpc.getGetAvailabilityMethod) == null) {
          ChatServiceGrpc.getGetAvailabilityMethod =
              getGetAvailabilityMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.chat.v1.GetAvailabilityRequest, com.google.chat.v1.Availability>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(generateFullMethodName(SERVICE_NAME, "GetAvailability"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.chat.v1.GetAvailabilityRequest.getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.chat.v1.Availability.getDefaultInstance()))
                      .setSchemaDescriptor(
                          new ChatServiceMethodDescriptorSupplier("GetAvailability"))
                      .build();
        }
      }
    }
    return getGetAvailabilityMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.chat.v1.MarkAsActiveRequest, com.google.chat.v1.Availability>
      getMarkAsActiveMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "MarkAsActive",
      requestType = com.google.chat.v1.MarkAsActiveRequest.class,
      responseType = com.google.chat.v1.Availability.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.chat.v1.MarkAsActiveRequest, com.google.chat.v1.Availability>
      getMarkAsActiveMethod() {
    io.grpc.MethodDescriptor<
            com.google.chat.v1.MarkAsActiveRequest, com.google.chat.v1.Availability>
        getMarkAsActiveMethod;
    if ((getMarkAsActiveMethod = ChatServiceGrpc.getMarkAsActiveMethod) == null) {
      synchronized (ChatServiceGrpc.class) {
        if ((getMarkAsActiveMethod = ChatServiceGrpc.getMarkAsActiveMethod) == null) {
          ChatServiceGrpc.getMarkAsActiveMethod =
              getMarkAsActiveMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.chat.v1.MarkAsActiveRequest, com.google.chat.v1.Availability>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(generateFullMethodName(SERVICE_NAME, "MarkAsActive"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.chat.v1.MarkAsActiveRequest.getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.chat.v1.Availability.getDefaultInstance()))
                      .setSchemaDescriptor(new ChatServiceMethodDescriptorSupplier("MarkAsActive"))
                      .build();
        }
      }
    }
    return getMarkAsActiveMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.chat.v1.MarkAsAwayRequest, com.google.chat.v1.Availability>
      getMarkAsAwayMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "MarkAsAway",
      requestType = com.google.chat.v1.MarkAsAwayRequest.class,
      responseType = com.google.chat.v1.Availability.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.chat.v1.MarkAsAwayRequest, com.google.chat.v1.Availability>
      getMarkAsAwayMethod() {
    io.grpc.MethodDescriptor<com.google.chat.v1.MarkAsAwayRequest, com.google.chat.v1.Availability>
        getMarkAsAwayMethod;
    if ((getMarkAsAwayMethod = ChatServiceGrpc.getMarkAsAwayMethod) == null) {
      synchronized (ChatServiceGrpc.class) {
        if ((getMarkAsAwayMethod = ChatServiceGrpc.getMarkAsAwayMethod) == null) {
          ChatServiceGrpc.getMarkAsAwayMethod =
              getMarkAsAwayMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.chat.v1.MarkAsAwayRequest, com.google.chat.v1.Availability>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(generateFullMethodName(SERVICE_NAME, "MarkAsAway"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.chat.v1.MarkAsAwayRequest.getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.chat.v1.Availability.getDefaultInstance()))
                      .setSchemaDescriptor(new ChatServiceMethodDescriptorSupplier("MarkAsAway"))
                      .build();
        }
      }
    }
    return getMarkAsAwayMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.chat.v1.MarkAsDoNotDisturbRequest, com.google.chat.v1.Availability>
      getMarkAsDoNotDisturbMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "MarkAsDoNotDisturb",
      requestType = com.google.chat.v1.MarkAsDoNotDisturbRequest.class,
      responseType = com.google.chat.v1.Availability.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.chat.v1.MarkAsDoNotDisturbRequest, com.google.chat.v1.Availability>
      getMarkAsDoNotDisturbMethod() {
    io.grpc.MethodDescriptor<
            com.google.chat.v1.MarkAsDoNotDisturbRequest, com.google.chat.v1.Availability>
        getMarkAsDoNotDisturbMethod;
    if ((getMarkAsDoNotDisturbMethod = ChatServiceGrpc.getMarkAsDoNotDisturbMethod) == null) {
      synchronized (ChatServiceGrpc.class) {
        if ((getMarkAsDoNotDisturbMethod = ChatServiceGrpc.getMarkAsDoNotDisturbMethod) == null) {
          ChatServiceGrpc.getMarkAsDoNotDisturbMethod =
              getMarkAsDoNotDisturbMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.chat.v1.MarkAsDoNotDisturbRequest,
                          com.google.chat.v1.Availability>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(generateFullMethodName(SERVICE_NAME, "MarkAsDoNotDisturb"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.chat.v1.MarkAsDoNotDisturbRequest.getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.chat.v1.Availability.getDefaultInstance()))
                      .setSchemaDescriptor(
                          new ChatServiceMethodDescriptorSupplier("MarkAsDoNotDisturb"))
                      .build();
        }
      }
    }
    return getMarkAsDoNotDisturbMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.chat.v1.UpdateAvailabilityRequest, com.google.chat.v1.Availability>
      getUpdateAvailabilityMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "UpdateAvailability",
      requestType = com.google.chat.v1.UpdateAvailabilityRequest.class,
      responseType = com.google.chat.v1.Availability.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.chat.v1.UpdateAvailabilityRequest, com.google.chat.v1.Availability>
      getUpdateAvailabilityMethod() {
    io.grpc.MethodDescriptor<
            com.google.chat.v1.UpdateAvailabilityRequest, com.google.chat.v1.Availability>
        getUpdateAvailabilityMethod;
    if ((getUpdateAvailabilityMethod = ChatServiceGrpc.getUpdateAvailabilityMethod) == null) {
      synchronized (ChatServiceGrpc.class) {
        if ((getUpdateAvailabilityMethod = ChatServiceGrpc.getUpdateAvailabilityMethod) == null) {
          ChatServiceGrpc.getUpdateAvailabilityMethod =
              getUpdateAvailabilityMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.chat.v1.UpdateAvailabilityRequest,
                          com.google.chat.v1.Availability>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(generateFullMethodName(SERVICE_NAME, "UpdateAvailability"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.chat.v1.UpdateAvailabilityRequest.getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.chat.v1.Availability.getDefaultInstance()))
                      .setSchemaDescriptor(
                          new ChatServiceMethodDescriptorSupplier("UpdateAvailability"))
                      .build();
        }
      }
    }
    return getUpdateAvailabilityMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.chat.v1.GetSpaceEventRequest, com.google.chat.v1.SpaceEvent>
      getGetSpaceEventMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "GetSpaceEvent",
      requestType = com.google.chat.v1.GetSpaceEventRequest.class,
      responseType = com.google.chat.v1.SpaceEvent.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.chat.v1.GetSpaceEventRequest, com.google.chat.v1.SpaceEvent>
      getGetSpaceEventMethod() {
    io.grpc.MethodDescriptor<com.google.chat.v1.GetSpaceEventRequest, com.google.chat.v1.SpaceEvent>
        getGetSpaceEventMethod;
    if ((getGetSpaceEventMethod = ChatServiceGrpc.getGetSpaceEventMethod) == null) {
      synchronized (ChatServiceGrpc.class) {
        if ((getGetSpaceEventMethod = ChatServiceGrpc.getGetSpaceEventMethod) == null) {
          ChatServiceGrpc.getGetSpaceEventMethod =
              getGetSpaceEventMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.chat.v1.GetSpaceEventRequest, com.google.chat.v1.SpaceEvent>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(generateFullMethodName(SERVICE_NAME, "GetSpaceEvent"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.chat.v1.GetSpaceEventRequest.getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.chat.v1.SpaceEvent.getDefaultInstance()))
                      .setSchemaDescriptor(new ChatServiceMethodDescriptorSupplier("GetSpaceEvent"))
                      .build();
        }
      }
    }
    return getGetSpaceEventMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.chat.v1.ListSpaceEventsRequest, com.google.chat.v1.ListSpaceEventsResponse>
      getListSpaceEventsMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "ListSpaceEvents",
      requestType = com.google.chat.v1.ListSpaceEventsRequest.class,
      responseType = com.google.chat.v1.ListSpaceEventsResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.chat.v1.ListSpaceEventsRequest, com.google.chat.v1.ListSpaceEventsResponse>
      getListSpaceEventsMethod() {
    io.grpc.MethodDescriptor<
            com.google.chat.v1.ListSpaceEventsRequest, com.google.chat.v1.ListSpaceEventsResponse>
        getListSpaceEventsMethod;
    if ((getListSpaceEventsMethod = ChatServiceGrpc.getListSpaceEventsMethod) == null) {
      synchronized (ChatServiceGrpc.class) {
        if ((getListSpaceEventsMethod = ChatServiceGrpc.getListSpaceEventsMethod) == null) {
          ChatServiceGrpc.getListSpaceEventsMethod =
              getListSpaceEventsMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.chat.v1.ListSpaceEventsRequest,
                          com.google.chat.v1.ListSpaceEventsResponse>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(generateFullMethodName(SERVICE_NAME, "ListSpaceEvents"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.chat.v1.ListSpaceEventsRequest.getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.chat.v1.ListSpaceEventsResponse.getDefaultInstance()))
                      .setSchemaDescriptor(
                          new ChatServiceMethodDescriptorSupplier("ListSpaceEvents"))
                      .build();
        }
      }
    }
    return getListSpaceEventsMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.chat.v1.GetSpaceNotificationSettingRequest,
          com.google.chat.v1.SpaceNotificationSetting>
      getGetSpaceNotificationSettingMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "GetSpaceNotificationSetting",
      requestType = com.google.chat.v1.GetSpaceNotificationSettingRequest.class,
      responseType = com.google.chat.v1.SpaceNotificationSetting.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.chat.v1.GetSpaceNotificationSettingRequest,
          com.google.chat.v1.SpaceNotificationSetting>
      getGetSpaceNotificationSettingMethod() {
    io.grpc.MethodDescriptor<
            com.google.chat.v1.GetSpaceNotificationSettingRequest,
            com.google.chat.v1.SpaceNotificationSetting>
        getGetSpaceNotificationSettingMethod;
    if ((getGetSpaceNotificationSettingMethod =
            ChatServiceGrpc.getGetSpaceNotificationSettingMethod)
        == null) {
      synchronized (ChatServiceGrpc.class) {
        if ((getGetSpaceNotificationSettingMethod =
                ChatServiceGrpc.getGetSpaceNotificationSettingMethod)
            == null) {
          ChatServiceGrpc.getGetSpaceNotificationSettingMethod =
              getGetSpaceNotificationSettingMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.chat.v1.GetSpaceNotificationSettingRequest,
                          com.google.chat.v1.SpaceNotificationSetting>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(
                          generateFullMethodName(SERVICE_NAME, "GetSpaceNotificationSetting"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.chat.v1.GetSpaceNotificationSettingRequest
                                  .getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.chat.v1.SpaceNotificationSetting.getDefaultInstance()))
                      .setSchemaDescriptor(
                          new ChatServiceMethodDescriptorSupplier("GetSpaceNotificationSetting"))
                      .build();
        }
      }
    }
    return getGetSpaceNotificationSettingMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.chat.v1.UpdateSpaceNotificationSettingRequest,
          com.google.chat.v1.SpaceNotificationSetting>
      getUpdateSpaceNotificationSettingMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "UpdateSpaceNotificationSetting",
      requestType = com.google.chat.v1.UpdateSpaceNotificationSettingRequest.class,
      responseType = com.google.chat.v1.SpaceNotificationSetting.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.chat.v1.UpdateSpaceNotificationSettingRequest,
          com.google.chat.v1.SpaceNotificationSetting>
      getUpdateSpaceNotificationSettingMethod() {
    io.grpc.MethodDescriptor<
            com.google.chat.v1.UpdateSpaceNotificationSettingRequest,
            com.google.chat.v1.SpaceNotificationSetting>
        getUpdateSpaceNotificationSettingMethod;
    if ((getUpdateSpaceNotificationSettingMethod =
            ChatServiceGrpc.getUpdateSpaceNotificationSettingMethod)
        == null) {
      synchronized (ChatServiceGrpc.class) {
        if ((getUpdateSpaceNotificationSettingMethod =
                ChatServiceGrpc.getUpdateSpaceNotificationSettingMethod)
            == null) {
          ChatServiceGrpc.getUpdateSpaceNotificationSettingMethod =
              getUpdateSpaceNotificationSettingMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.chat.v1.UpdateSpaceNotificationSettingRequest,
                          com.google.chat.v1.SpaceNotificationSetting>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(
                          generateFullMethodName(SERVICE_NAME, "UpdateSpaceNotificationSetting"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.chat.v1.UpdateSpaceNotificationSettingRequest
                                  .getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.chat.v1.SpaceNotificationSetting.getDefaultInstance()))
                      .setSchemaDescriptor(
                          new ChatServiceMethodDescriptorSupplier("UpdateSpaceNotificationSetting"))
                      .build();
        }
      }
    }
    return getUpdateSpaceNotificationSettingMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.chat.v1.CreateSectionRequest, com.google.chat.v1.Section>
      getCreateSectionMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "CreateSection",
      requestType = com.google.chat.v1.CreateSectionRequest.class,
      responseType = com.google.chat.v1.Section.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.chat.v1.CreateSectionRequest, com.google.chat.v1.Section>
      getCreateSectionMethod() {
    io.grpc.MethodDescriptor<com.google.chat.v1.CreateSectionRequest, com.google.chat.v1.Section>
        getCreateSectionMethod;
    if ((getCreateSectionMethod = ChatServiceGrpc.getCreateSectionMethod) == null) {
      synchronized (ChatServiceGrpc.class) {
        if ((getCreateSectionMethod = ChatServiceGrpc.getCreateSectionMethod) == null) {
          ChatServiceGrpc.getCreateSectionMethod =
              getCreateSectionMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.chat.v1.CreateSectionRequest, com.google.chat.v1.Section>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(generateFullMethodName(SERVICE_NAME, "CreateSection"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.chat.v1.CreateSectionRequest.getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.chat.v1.Section.getDefaultInstance()))
                      .setSchemaDescriptor(new ChatServiceMethodDescriptorSupplier("CreateSection"))
                      .build();
        }
      }
    }
    return getCreateSectionMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.chat.v1.DeleteSectionRequest, com.google.protobuf.Empty>
      getDeleteSectionMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "DeleteSection",
      requestType = com.google.chat.v1.DeleteSectionRequest.class,
      responseType = com.google.protobuf.Empty.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.chat.v1.DeleteSectionRequest, com.google.protobuf.Empty>
      getDeleteSectionMethod() {
    io.grpc.MethodDescriptor<com.google.chat.v1.DeleteSectionRequest, com.google.protobuf.Empty>
        getDeleteSectionMethod;
    if ((getDeleteSectionMethod = ChatServiceGrpc.getDeleteSectionMethod) == null) {
      synchronized (ChatServiceGrpc.class) {
        if ((getDeleteSectionMethod = ChatServiceGrpc.getDeleteSectionMethod) == null) {
          ChatServiceGrpc.getDeleteSectionMethod =
              getDeleteSectionMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.chat.v1.DeleteSectionRequest, com.google.protobuf.Empty>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(generateFullMethodName(SERVICE_NAME, "DeleteSection"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.chat.v1.DeleteSectionRequest.getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.protobuf.Empty.getDefaultInstance()))
                      .setSchemaDescriptor(new ChatServiceMethodDescriptorSupplier("DeleteSection"))
                      .build();
        }
      }
    }
    return getDeleteSectionMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.chat.v1.UpdateSectionRequest, com.google.chat.v1.Section>
      getUpdateSectionMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "UpdateSection",
      requestType = com.google.chat.v1.UpdateSectionRequest.class,
      responseType = com.google.chat.v1.Section.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.chat.v1.UpdateSectionRequest, com.google.chat.v1.Section>
      getUpdateSectionMethod() {
    io.grpc.MethodDescriptor<com.google.chat.v1.UpdateSectionRequest, com.google.chat.v1.Section>
        getUpdateSectionMethod;
    if ((getUpdateSectionMethod = ChatServiceGrpc.getUpdateSectionMethod) == null) {
      synchronized (ChatServiceGrpc.class) {
        if ((getUpdateSectionMethod = ChatServiceGrpc.getUpdateSectionMethod) == null) {
          ChatServiceGrpc.getUpdateSectionMethod =
              getUpdateSectionMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.chat.v1.UpdateSectionRequest, com.google.chat.v1.Section>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(generateFullMethodName(SERVICE_NAME, "UpdateSection"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.chat.v1.UpdateSectionRequest.getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.chat.v1.Section.getDefaultInstance()))
                      .setSchemaDescriptor(new ChatServiceMethodDescriptorSupplier("UpdateSection"))
                      .build();
        }
      }
    }
    return getUpdateSectionMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.chat.v1.ListSectionsRequest, com.google.chat.v1.ListSectionsResponse>
      getListSectionsMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "ListSections",
      requestType = com.google.chat.v1.ListSectionsRequest.class,
      responseType = com.google.chat.v1.ListSectionsResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.chat.v1.ListSectionsRequest, com.google.chat.v1.ListSectionsResponse>
      getListSectionsMethod() {
    io.grpc.MethodDescriptor<
            com.google.chat.v1.ListSectionsRequest, com.google.chat.v1.ListSectionsResponse>
        getListSectionsMethod;
    if ((getListSectionsMethod = ChatServiceGrpc.getListSectionsMethod) == null) {
      synchronized (ChatServiceGrpc.class) {
        if ((getListSectionsMethod = ChatServiceGrpc.getListSectionsMethod) == null) {
          ChatServiceGrpc.getListSectionsMethod =
              getListSectionsMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.chat.v1.ListSectionsRequest,
                          com.google.chat.v1.ListSectionsResponse>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(generateFullMethodName(SERVICE_NAME, "ListSections"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.chat.v1.ListSectionsRequest.getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.chat.v1.ListSectionsResponse.getDefaultInstance()))
                      .setSchemaDescriptor(new ChatServiceMethodDescriptorSupplier("ListSections"))
                      .build();
        }
      }
    }
    return getListSectionsMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.chat.v1.PositionSectionRequest, com.google.chat.v1.PositionSectionResponse>
      getPositionSectionMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "PositionSection",
      requestType = com.google.chat.v1.PositionSectionRequest.class,
      responseType = com.google.chat.v1.PositionSectionResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.chat.v1.PositionSectionRequest, com.google.chat.v1.PositionSectionResponse>
      getPositionSectionMethod() {
    io.grpc.MethodDescriptor<
            com.google.chat.v1.PositionSectionRequest, com.google.chat.v1.PositionSectionResponse>
        getPositionSectionMethod;
    if ((getPositionSectionMethod = ChatServiceGrpc.getPositionSectionMethod) == null) {
      synchronized (ChatServiceGrpc.class) {
        if ((getPositionSectionMethod = ChatServiceGrpc.getPositionSectionMethod) == null) {
          ChatServiceGrpc.getPositionSectionMethod =
              getPositionSectionMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.chat.v1.PositionSectionRequest,
                          com.google.chat.v1.PositionSectionResponse>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(generateFullMethodName(SERVICE_NAME, "PositionSection"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.chat.v1.PositionSectionRequest.getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.chat.v1.PositionSectionResponse.getDefaultInstance()))
                      .setSchemaDescriptor(
                          new ChatServiceMethodDescriptorSupplier("PositionSection"))
                      .build();
        }
      }
    }
    return getPositionSectionMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.chat.v1.ListSectionItemsRequest, com.google.chat.v1.ListSectionItemsResponse>
      getListSectionItemsMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "ListSectionItems",
      requestType = com.google.chat.v1.ListSectionItemsRequest.class,
      responseType = com.google.chat.v1.ListSectionItemsResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.chat.v1.ListSectionItemsRequest, com.google.chat.v1.ListSectionItemsResponse>
      getListSectionItemsMethod() {
    io.grpc.MethodDescriptor<
            com.google.chat.v1.ListSectionItemsRequest, com.google.chat.v1.ListSectionItemsResponse>
        getListSectionItemsMethod;
    if ((getListSectionItemsMethod = ChatServiceGrpc.getListSectionItemsMethod) == null) {
      synchronized (ChatServiceGrpc.class) {
        if ((getListSectionItemsMethod = ChatServiceGrpc.getListSectionItemsMethod) == null) {
          ChatServiceGrpc.getListSectionItemsMethod =
              getListSectionItemsMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.chat.v1.ListSectionItemsRequest,
                          com.google.chat.v1.ListSectionItemsResponse>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(generateFullMethodName(SERVICE_NAME, "ListSectionItems"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.chat.v1.ListSectionItemsRequest.getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.chat.v1.ListSectionItemsResponse.getDefaultInstance()))
                      .setSchemaDescriptor(
                          new ChatServiceMethodDescriptorSupplier("ListSectionItems"))
                      .build();
        }
      }
    }
    return getListSectionItemsMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.chat.v1.MoveSectionItemRequest, com.google.chat.v1.MoveSectionItemResponse>
      getMoveSectionItemMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "MoveSectionItem",
      requestType = com.google.chat.v1.MoveSectionItemRequest.class,
      responseType = com.google.chat.v1.MoveSectionItemResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.chat.v1.MoveSectionItemRequest, com.google.chat.v1.MoveSectionItemResponse>
      getMoveSectionItemMethod() {
    io.grpc.MethodDescriptor<
            com.google.chat.v1.MoveSectionItemRequest, com.google.chat.v1.MoveSectionItemResponse>
        getMoveSectionItemMethod;
    if ((getMoveSectionItemMethod = ChatServiceGrpc.getMoveSectionItemMethod) == null) {
      synchronized (ChatServiceGrpc.class) {
        if ((getMoveSectionItemMethod = ChatServiceGrpc.getMoveSectionItemMethod) == null) {
          ChatServiceGrpc.getMoveSectionItemMethod =
              getMoveSectionItemMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.chat.v1.MoveSectionItemRequest,
                          com.google.chat.v1.MoveSectionItemResponse>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(generateFullMethodName(SERVICE_NAME, "MoveSectionItem"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.chat.v1.MoveSectionItemRequest.getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.chat.v1.MoveSectionItemResponse.getDefaultInstance()))
                      .setSchemaDescriptor(
                          new ChatServiceMethodDescriptorSupplier("MoveSectionItem"))
                      .build();
        }
      }
    }
    return getMoveSectionItemMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.chat.v1.ReplaceMessageCardsRequest,
          com.google.chat.v1.ReplaceMessageCardsResponse>
      getReplaceMessageCardsMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "ReplaceMessageCards",
      requestType = com.google.chat.v1.ReplaceMessageCardsRequest.class,
      responseType = com.google.chat.v1.ReplaceMessageCardsResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.chat.v1.ReplaceMessageCardsRequest,
          com.google.chat.v1.ReplaceMessageCardsResponse>
      getReplaceMessageCardsMethod() {
    io.grpc.MethodDescriptor<
            com.google.chat.v1.ReplaceMessageCardsRequest,
            com.google.chat.v1.ReplaceMessageCardsResponse>
        getReplaceMessageCardsMethod;
    if ((getReplaceMessageCardsMethod = ChatServiceGrpc.getReplaceMessageCardsMethod) == null) {
      synchronized (ChatServiceGrpc.class) {
        if ((getReplaceMessageCardsMethod = ChatServiceGrpc.getReplaceMessageCardsMethod) == null) {
          ChatServiceGrpc.getReplaceMessageCardsMethod =
              getReplaceMessageCardsMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.chat.v1.ReplaceMessageCardsRequest,
                          com.google.chat.v1.ReplaceMessageCardsResponse>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(
                          generateFullMethodName(SERVICE_NAME, "ReplaceMessageCards"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.chat.v1.ReplaceMessageCardsRequest.getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.chat.v1.ReplaceMessageCardsResponse.getDefaultInstance()))
                      .setSchemaDescriptor(
                          new ChatServiceMethodDescriptorSupplier("ReplaceMessageCards"))
                      .build();
        }
      }
    }
    return getReplaceMessageCardsMethod;
  }

  /** Creates a new async stub that supports all call types for the service */
  public static ChatServiceStub newStub(io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<ChatServiceStub> factory =
        new io.grpc.stub.AbstractStub.StubFactory<ChatServiceStub>() {
          @java.lang.Override
          public ChatServiceStub newStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
            return new ChatServiceStub(channel, callOptions);
          }
        };
    return ChatServiceStub.newStub(factory, channel);
  }

  /** Creates a new blocking-style stub that supports all types of calls on the service */
  public static ChatServiceBlockingV2Stub newBlockingV2Stub(io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<ChatServiceBlockingV2Stub> factory =
        new io.grpc.stub.AbstractStub.StubFactory<ChatServiceBlockingV2Stub>() {
          @java.lang.Override
          public ChatServiceBlockingV2Stub newStub(
              io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
            return new ChatServiceBlockingV2Stub(channel, callOptions);
          }
        };
    return ChatServiceBlockingV2Stub.newStub(factory, channel);
  }

  /**
   * Creates a new blocking-style stub that supports unary and streaming output calls on the service
   */
  public static ChatServiceBlockingStub newBlockingStub(io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<ChatServiceBlockingStub> factory =
        new io.grpc.stub.AbstractStub.StubFactory<ChatServiceBlockingStub>() {
          @java.lang.Override
          public ChatServiceBlockingStub newStub(
              io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
            return new ChatServiceBlockingStub(channel, callOptions);
          }
        };
    return ChatServiceBlockingStub.newStub(factory, channel);
  }

  /** Creates a new ListenableFuture-style stub that supports unary calls on the service */
  public static ChatServiceFutureStub newFutureStub(io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<ChatServiceFutureStub> factory =
        new io.grpc.stub.AbstractStub.StubFactory<ChatServiceFutureStub>() {
          @java.lang.Override
          public ChatServiceFutureStub newStub(
              io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
            return new ChatServiceFutureStub(channel, callOptions);
          }
        };
    return ChatServiceFutureStub.newStub(factory, channel);
  }

  /**
   *
   *
   * <pre>
   * Enables developers to build Chat apps and
   * integrations on Google Chat Platform.
   * </pre>
   */
  public interface AsyncService {

    /**
     *
     *
     * <pre>
     * Creates a message in a Google Chat space. For an example, see [Send a
     * message](https://developers.google.com/workspace/chat/create-messages).
     * Supports the following types of
     * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
     * - [App
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with the authorization scope:
     *     - `https://www.googleapis.com/auth/chat.bot`
     * - [User
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.messages.create`
     *     - `https://www.googleapis.com/auth/chat.messages`
     *     - `https://www.googleapis.com/auth/chat.import` (import mode spaces
     *     only)
     * Chat attributes the message sender differently depending on the type of
     * authentication that you use in your request.
     * The following image shows how Chat attributes a message when you use app
     * authentication. Chat displays the Chat app as the message
     * sender. The content of the message can contain text (`text`), cards
     * (`cardsV2`), and accessory widgets (`accessoryWidgets`).
     * ![Message sent with app
     * authentication](https://developers.google.com/workspace/chat/images/message-app-auth.svg)
     * The following image shows how Chat attributes a message when you use user
     * authentication. Chat displays the user as the message sender and attributes
     * the Chat app to the message by displaying its name. The content of message
     * can only contain text (`text`).
     * ![Message sent with user
     * authentication](https://developers.google.com/workspace/chat/images/message-user-auth.svg)
     * The maximum message size, including the message contents, is 32,000 bytes.
     * For
     * [webhook](https://developers.google.com/workspace/chat/quickstart/webhooks)
     * requests, the response doesn't contain the full message. The response only
     * populates the `name` and `thread.name` fields in addition to the
     * information that was in the request.
     * </pre>
     */
    default void createMessage(
        com.google.chat.v1.CreateMessageRequest request,
        io.grpc.stub.StreamObserver<com.google.chat.v1.Message> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getCreateMessageMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Lists messages in a space that the caller is a member of, including
     * messages from blocked members and spaces. System messages, like those
     * announcing new space members, aren't included. If you list messages from a
     * space with no messages, the response is an empty object. When using a
     * REST/HTTP interface, the response contains an empty JSON object, `{}`.
     * For an example, see
     * [List
     * messages](https://developers.google.com/workspace/chat/api/guides/v1/messages/list).
     * Supports the following types of
     * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
     * - [App
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with [administrator
     * approval](https://support.google.com/a?p=chat-app-auth)
     * with the authorization scope:
     *     - `https://www.googleapis.com/auth/chat.app.messages.readonly`. When
     *     using this authentication scope, this method only returns public
     *     messages in a space. It doesn't include private messages.
     * - [User
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.messages.readonly`
     *     - `https://www.googleapis.com/auth/chat.messages`
     *     - `https://www.googleapis.com/auth/chat.import` (import mode spaces
     *     only)
     * </pre>
     */
    default void listMessages(
        com.google.chat.v1.ListMessagesRequest request,
        io.grpc.stub.StreamObserver<com.google.chat.v1.ListMessagesResponse> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getListMessagesMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Lists memberships in a space. For an example, see [List users and Google
     * Chat apps in a
     * space](https://developers.google.com/workspace/chat/list-members). Listing
     * memberships with [app
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * lists memberships in spaces that the Chat app has
     * access to, but excludes Chat app memberships,
     * including its own. Listing memberships with
     * [User
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * lists memberships in spaces that the authenticated user has access to.
     * Supports the following types of
     * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
     * - [App
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.bot`
     *     - `https://www.googleapis.com/auth/chat.app.memberships` (requires
     *     [administrator approval](https://support.google.com/a?p=chat-app-auth))
     * - [User
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.memberships.readonly`
     *     - `https://www.googleapis.com/auth/chat.memberships`
     *     - `https://www.googleapis.com/auth/chat.import` (import mode spaces
     *     only)
     *     - User authentication grants administrator privileges when an
     *     administrator account authenticates, `use_admin_access` is `true`, and
     *     one of the following authorization scopes is used:
     *         - `https://www.googleapis.com/auth/chat.admin.memberships.readonly`
     *         - `https://www.googleapis.com/auth/chat.admin.memberships`
     * </pre>
     */
    default void listMemberships(
        com.google.chat.v1.ListMembershipsRequest request,
        io.grpc.stub.StreamObserver<com.google.chat.v1.ListMembershipsResponse> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getListMembershipsMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Returns details about a membership. For an example, see
     * [Get details about a user's or Google Chat app's
     * membership](https://developers.google.com/workspace/chat/get-members).
     * Supports the following types of
     * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
     * - [App
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.bot`
     *     - `https://www.googleapis.com/auth/chat.app.memberships` (requires
     *     [administrator approval](https://support.google.com/a?p=chat-app-auth))
     * - [User
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.memberships.readonly`
     *     - `https://www.googleapis.com/auth/chat.memberships`
     *     - User authentication grants administrator privileges when an
     *     administrator account authenticates, `use_admin_access` is `true`, and
     *     one of the following authorization scopes is used:
     *         - `https://www.googleapis.com/auth/chat.admin.memberships.readonly`
     *         - `https://www.googleapis.com/auth/chat.admin.memberships`
     * </pre>
     */
    default void getMembership(
        com.google.chat.v1.GetMembershipRequest request,
        io.grpc.stub.StreamObserver<com.google.chat.v1.Membership> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getGetMembershipMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Returns details about a message.
     * For an example, see [Get details about a
     * message](https://developers.google.com/workspace/chat/get-messages).
     * Supports the following types of
     * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
     * - [App
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.bot`: When using this
     *     authorization scope, this method returns details about a message the
     *     Chat app has access to, like direct messages and [slash
     *     commands](https://developers.google.com/workspace/chat/slash-commands)
     *     that invoke the Chat app.
     *     - `https://www.googleapis.com/auth/chat.app.messages.readonly`
     *     with [administrator
     *     approval](https://support.google.com/a?p=chat-app-auth).
     *     When using this authentication scope,
     *     this method returns details about a public message in a space.
     * - [User
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.messages.readonly`
     *     - `https://www.googleapis.com/auth/chat.messages`
     * Note: Might return a message from a blocked member or space.
     * </pre>
     */
    default void getMessage(
        com.google.chat.v1.GetMessageRequest request,
        io.grpc.stub.StreamObserver<com.google.chat.v1.Message> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getGetMessageMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Updates a message. There's a difference between the `patch` and `update`
     * methods. The `patch`
     * method uses a `patch` request while the `update` method uses a `put`
     * request. We recommend using the `patch` method. For an example, see
     * [Update a
     * message](https://developers.google.com/workspace/chat/update-messages).
     * Supports the following types of
     * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
     * - [App
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with the authorization scope:
     *     - `https://www.googleapis.com/auth/chat.bot`
     * - [User
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.messages`
     *     - `https://www.googleapis.com/auth/chat.import` (import mode spaces
     *     only)
     * When using app authentication, requests can only update messages
     * created by the calling Chat app.
     * </pre>
     */
    default void updateMessage(
        com.google.chat.v1.UpdateMessageRequest request,
        io.grpc.stub.StreamObserver<com.google.chat.v1.Message> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getUpdateMessageMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Deletes a message.
     * For an example, see [Delete a
     * message](https://developers.google.com/workspace/chat/delete-messages).
     * Supports the following types of
     * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
     * - [App
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with the authorization scope:
     *     - `https://www.googleapis.com/auth/chat.bot`
     * - [User
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.messages`
     *     - `https://www.googleapis.com/auth/chat.import` (import mode spaces
     *     only)
     * When using app authentication, requests can only delete messages
     * created by the calling Chat app.
     * </pre>
     */
    default void deleteMessage(
        com.google.chat.v1.DeleteMessageRequest request,
        io.grpc.stub.StreamObserver<com.google.protobuf.Empty> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getDeleteMessageMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Searches for messages in Google Chat that the calling user has access to.
     * Returns a list of messages matching the search criteria.
     * To search across all spaces the user has access to, set `parent` to
     * `spaces/-`. Using any other value for `parent` results in an
     * `INVALID_ARGUMENT` error. The returned messages have their `name` field
     * populated with the full resource name, which includes the specific `space`
     * in which the message resides.
     * This API doesn't return all message types. The types of messages listed
     * below aren't included in the response. Use
     * [ListMessages][google.chat.v1.ChatService.ListMessages] to list all
     * messages.
     * - Private Messages that are visible to the authenticated user.
     * - Messages posted by Chat apps in spaces or group chats.
     * - Messages in a Chat app DM.
     * - Messages from blocked users.
     * - Messages in spaces that the caller has muted.
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following [authorization
     * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.messages.readonly`
     *   - `https://www.googleapis.com/auth/chat.messages`
     * </pre>
     */
    default void searchMessages(
        com.google.chat.v1.SearchMessagesRequest request,
        io.grpc.stub.StreamObserver<com.google.chat.v1.SearchMessagesResponse> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getSearchMessagesMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Initiates a new stream message in a Google Chat space.
     * Requires [app
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with the authorization scope:
     *   - `https://www.googleapis.com/auth/chat.bot`
     * </pre>
     */
    default void createStreamMessage(
        com.google.chat.v1.CreateStreamMessageRequest request,
        io.grpc.stub.StreamObserver<com.google.chat.v1.StreamMessage> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getCreateStreamMessageMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Appends content chunks to an existing stream message in a Google Chat
     * space.
     * Requires [app
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with the authorization scope:
     *   - `https://www.googleapis.com/auth/chat.bot`
     * </pre>
     */
    default void appendStreamMessageContent(
        com.google.chat.v1.AppendStreamMessageContentRequest request,
        io.grpc.stub.StreamObserver<com.google.chat.v1.StreamMessage> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getAppendStreamMessageContentMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Updates fields in an active stream message in a Google Chat space.
     * Requires [app
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with the authorization scope:
     *   - `https://www.googleapis.com/auth/chat.bot`
     * </pre>
     */
    default void updateStreamMessage(
        com.google.chat.v1.UpdateStreamMessageRequest request,
        io.grpc.stub.StreamObserver<com.google.chat.v1.StreamMessage> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getUpdateStreamMessageMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Commits an active stream message into a finalized message in a Google Chat
     * space.
     * Requires [app
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with the authorization scope:
     *   - `https://www.googleapis.com/auth/chat.bot`
     * </pre>
     */
    default void commitStreamMessage(
        com.google.chat.v1.CommitStreamMessageRequest request,
        io.grpc.stub.StreamObserver<com.google.chat.v1.CommitStreamMessageResponse>
            responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getCommitStreamMessageMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Deletes an active stream message in a Google Chat space.
     * Requires [app
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with the authorization scope:
     *   - `https://www.googleapis.com/auth/chat.bot`
     * </pre>
     */
    default void deleteStreamMessage(
        com.google.chat.v1.DeleteStreamMessageRequest request,
        io.grpc.stub.StreamObserver<com.google.protobuf.Empty> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getDeleteStreamMessageMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Gets the metadata of a message attachment. The attachment data is fetched
     * using the [media
     * API](https://developers.google.com/workspace/chat/api/reference/rest/v1/media/download).
     * For an example, see
     * [Get metadata about a message
     * attachment](https://developers.google.com/workspace/chat/get-media-attachments).
     * Requires [app
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with the [authorization
     * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.bot`
     * </pre>
     */
    default void getAttachment(
        com.google.chat.v1.GetAttachmentRequest request,
        io.grpc.stub.StreamObserver<com.google.chat.v1.Attachment> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getGetAttachmentMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Uploads an attachment. For an example, see
     * [Upload media as a file
     * attachment](https://developers.google.com/workspace/chat/upload-media-attachments).
     * Supports the following types of
     * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
     * - [App
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with the authorization scope:
     *     - `https://www.googleapis.com/auth/chat.bot`
     * - [User
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.messages.create`
     *     - `https://www.googleapis.com/auth/chat.messages`
     *     - `https://www.googleapis.com/auth/chat.import` (import mode spaces
     *     only)
     * App authentication is only supported for private apps, which are Chat apps
     * that aren't published publicly to the Google Workspace Marketplace and are
     * only available to a single Google Workspace organization. Private apps can
     * only upload attachments to spaces and direct messages that belong to that
     * organization and don't allow external users.
     * You can upload attachments up to 200 MB. Certain file types aren't
     * supported. For details, see [File types blocked by Google
     * Chat](https://support.google.com/chat/answer/7651457?&amp;co=GENIE.Platform%3DDesktop#File%20types%20blocked%20in%20Google%20Chat).
     * </pre>
     */
    default void uploadAttachment(
        com.google.chat.v1.UploadAttachmentRequest request,
        io.grpc.stub.StreamObserver<com.google.chat.v1.UploadAttachmentResponse> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getUploadAttachmentMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Lists spaces the caller is a member of. Group chats and DMs aren't listed
     * until the first message is sent. For an example, see
     * [List
     * spaces](https://developers.google.com/workspace/chat/list-spaces).
     * Supports the following types of
     * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
     * - [App
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with the authorization scope:
     *     - `https://www.googleapis.com/auth/chat.bot`
     * - [User
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.spaces.readonly`
     *     - `https://www.googleapis.com/auth/chat.spaces`
     * To list all named spaces by Google Workspace organization, use the
     * [`spaces.search()`](https://developers.google.com/workspace/chat/api/reference/rest/v1/spaces/search)
     * method using Workspace administrator privileges instead.
     * </pre>
     */
    default void listSpaces(
        com.google.chat.v1.ListSpacesRequest request,
        io.grpc.stub.StreamObserver<com.google.chat.v1.ListSpacesResponse> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getListSpacesMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Returns a list of spaces in a Google Workspace organization. For an
     * example, see [Search for and manage
     * spaces](https://developers.google.com/workspace/chat/search-manage-admin).
     * When `use_admin_access` is set to `false`, the results are limited to
     * spaces where the calling user is a joined member. To search with
     * administrator privileges, set `use_admin_access` to `true`.
     * Supports the following types of
     * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
     * - [User
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.spaces.readonly`
     *     - `https://www.googleapis.com/auth/chat.spaces`
     * - [User
     * authentication with administrator
     * privileges](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user#admin-privileges)
     * and one of the following [authorization
     * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *     - `https://www.googleapis.com/auth/chat.admin.spaces.readonly`
     *     - `https://www.googleapis.com/auth/chat.admin.spaces`
     * </pre>
     */
    default void searchSpaces(
        com.google.chat.v1.SearchSpacesRequest request,
        io.grpc.stub.StreamObserver<com.google.chat.v1.SearchSpacesResponse> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getSearchSpacesMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Returns details about a space. For an example, see
     * [Get details about a
     * space](https://developers.google.com/workspace/chat/get-spaces).
     * Supports the following types of
     * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
     * - [App
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.bot`
     *     - `https://www.googleapis.com/auth/chat.app.spaces` with [administrator
     *     approval](https://support.google.com/a?p=chat-app-auth)
     * - [User
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.spaces.readonly`
     *     - `https://www.googleapis.com/auth/chat.spaces`
     *     - User authentication grants administrator privileges when an
     *     administrator account authenticates, `use_admin_access` is `true`, and
     *     one of the following authorization scopes is used:
     *         - `https://www.googleapis.com/auth/chat.admin.spaces.readonly`
     *         - `https://www.googleapis.com/auth/chat.admin.spaces`
     * App authentication has the following limitations:
     * - `space.access_settings` is only populated when using the
     * `chat.app.spaces` scope.
     * - `space.predefind_permission_settings` and `space.permission_settings` are
     * only populated when using the `chat.app.spaces` scope, and only for
     * spaces the app created.
     * </pre>
     */
    default void getSpace(
        com.google.chat.v1.GetSpaceRequest request,
        io.grpc.stub.StreamObserver<com.google.chat.v1.Space> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getGetSpaceMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Creates a space. Can be used to create a named space, or a
     * group chat in `Import mode`. For an example, see [Create a
     * space](https://developers.google.com/workspace/chat/create-spaces).
     * Supports the following types of
     * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
     * - [App
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with [administrator approval](https://support.google.com/a?p=chat-app-auth)
     * and one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.app.spaces.create`
     *     - `https://www.googleapis.com/auth/chat.app.spaces`
     * - [User
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.spaces.create`
     *     - `https://www.googleapis.com/auth/chat.spaces`
     *     - `https://www.googleapis.com/auth/chat.import` (import mode spaces
     *     only)
     * When authenticating as an app, the `space.customer` field must be set in
     * the request.
     * When authenticating as an app, the Chat app is added as a member of the
     * space. However, unlike human authentication, the Chat app is not added as a
     * space manager. By default, the Chat app can be removed from the space by
     * all space members. To allow only space managers to remove the app from a
     * space, set `space.permission_settings.manage_apps` to `managers_allowed`.
     * Space membership upon creation depends on whether the space is created in
     * `Import mode`:
     * * **Import mode:** No members are created.
     * * **All other modes:**  The calling user is added as a member. This is:
     *     * The app itself when using app authentication.
     *     * The human user when using user authentication.
     *  If you receive the error message `ALREADY_EXISTS` when creating
     *  a space, try a different `displayName`. An existing space within
     *  the Google Workspace organization might already use this display name.
     * </pre>
     */
    default void createSpace(
        com.google.chat.v1.CreateSpaceRequest request,
        io.grpc.stub.StreamObserver<com.google.chat.v1.Space> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getCreateSpaceMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Creates a space and adds specified users to it. The calling user is
     * automatically added to the space, and shouldn't be specified as a
     * membership in the request. For an example, see
     * [Set up a space with initial
     * members](https://developers.google.com/workspace/chat/set-up-spaces).
     * To specify the human members to add, add memberships with the appropriate
     * `membership.member.name`. To add a human user, use `users/{user}`, where
     * `{user}` can be the email address for the user. For users in the same
     * Workspace organization `{user}` can also be the `id` for the person from
     * the People API, or the `id` for the user in the Directory API. For example,
     * if the People API Person profile ID for `user&#64;example.com` is `123456789`,
     * you can add the user to the space by setting the `membership.member.name`
     * to `users/user&#64;example.com` or `users/123456789`.
     * To specify the Google groups to add, add memberships with the
     * appropriate `membership.group_member.name`. To add or invite a Google
     * group, use `groups/{group}`, where `{group}` is the `id` for the group from
     * the Cloud Identity Groups API. For example, you can use [Cloud Identity
     * Groups lookup
     * API](https://cloud.google.com/identity/docs/reference/rest/v1/groups/lookup)
     * to retrieve the ID `123456789` for group email `group&#64;example.com`, then
     * you can add the group to the space by setting the
     * `membership.group_member.name` to `groups/123456789`. Group email is not
     * supported, and Google groups can only be added as members in named spaces.
     * For a named space or group chat, if the caller blocks, or is blocked
     * by some members, or doesn't have permission to add some members, then
     * those members aren't added to the created space.
     * To create a direct message (DM) between the calling user and another human
     * user, specify exactly one membership to represent the human user. If
     * one user blocks the other, the request fails and the DM isn't created.
     * To create a DM between the calling user and the calling app, set
     * `Space.singleUserBotDm` to `true` and don't specify any memberships. You
     * can only use this method to set up a DM with the calling app. To add the
     * calling app as a member of a space or an existing DM between two human
     * users, see
     * [Invite or add a user or app to a
     * space](https://developers.google.com/workspace/chat/create-members).
     * If a DM already exists between two users, even when one user blocks the
     * other at the time a request is made, then the existing DM is returned.
     * Spaces with threaded replies aren't supported. If you receive the error
     * message `ALREADY_EXISTS` when setting up a space, try a different
     * `displayName`. An existing space within the Google Workspace organization
     * might already use this display name.
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following [authorization
     * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.spaces.create`
     *   - `https://www.googleapis.com/auth/chat.spaces`
     * </pre>
     */
    default void setUpSpace(
        com.google.chat.v1.SetUpSpaceRequest request,
        io.grpc.stub.StreamObserver<com.google.chat.v1.Space> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getSetUpSpaceMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Updates a space. For an example, see
     * [Update a
     * space](https://developers.google.com/workspace/chat/update-spaces).
     * If you're updating the `displayName` field and receive the error message
     * `ALREADY_EXISTS`, try a different display name.. An existing space within
     * the Google Workspace organization might already use this display name.
     * Supports the following types of
     * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
     * - [App
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with [administrator approval](https://support.google.com/a?p=chat-app-auth)
     * and one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.app.spaces`
     * - [User
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.spaces`
     *     - `https://www.googleapis.com/auth/chat.import` (import mode spaces
     *     only)
     *     - User authentication grants administrator privileges when an
     *     administrator account authenticates, `use_admin_access` is `true`, and
     *     the following authorization scopes is used:
     *         - `https://www.googleapis.com/auth/chat.admin.spaces`
     * App authentication has the following limitations:
     * - To update either `space.predefined_permission_settings` or
     * `space.permission_settings`, the app must be the space creator.
     * - Updating the `space.access_settings.audience` is not supported for app
     * authentication.
     * </pre>
     */
    default void updateSpace(
        com.google.chat.v1.UpdateSpaceRequest request,
        io.grpc.stub.StreamObserver<com.google.chat.v1.Space> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getUpdateSpaceMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Deletes a named space. Always performs a cascading delete, which means
     * that the space's child resources—like messages posted in the space and
     * memberships in the space—are also deleted. For an example, see
     * [Delete a
     * space](https://developers.google.com/workspace/chat/delete-spaces).
     * Supports the following types of
     * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
     * - [App
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with [administrator
     * approval](https://support.google.com/a?p=chat-app-auth) and the
     * authorization scope:
     *     - `https://www.googleapis.com/auth/chat.app.delete` (only in
     *     spaces the app created)
     * - [User
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.delete`
     *     - `https://www.googleapis.com/auth/chat.import` (import mode spaces
     *     only)
     *     - User authentication grants administrator privileges when an
     *     administrator account authenticates, `use_admin_access` is `true`, and
     *     the following authorization scope is used:
     *         - `https://www.googleapis.com/auth/chat.admin.delete`
     * </pre>
     */
    default void deleteSpace(
        com.google.chat.v1.DeleteSpaceRequest request,
        io.grpc.stub.StreamObserver<com.google.protobuf.Empty> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getDeleteSpaceMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Completes the
     * [import process](https://developers.google.com/workspace/chat/import-data)
     * for the specified space and makes it visible to users.
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * and domain-wide delegation with the [authorization
     * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.import`
     * For more information, see [Authorize Google
     * Chat apps to import
     * data](https://developers.google.com/workspace/chat/authorize-import).
     * </pre>
     */
    default void completeImportSpace(
        com.google.chat.v1.CompleteImportSpaceRequest request,
        io.grpc.stub.StreamObserver<com.google.chat.v1.CompleteImportSpaceResponse>
            responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getCompleteImportSpaceMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Returns the existing direct message with the specified user. If no direct
     * message space is found, returns a `404 NOT_FOUND` error. For an example,
     * see
     * [Find a direct message](/chat/api/guides/v1/spaces/find-direct-message).
     * With [app
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app),
     * returns the direct message space between the specified user and the calling
     * Chat app.
     * With [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user),
     * returns the direct message space between the specified user and the
     * authenticated user.
     * Supports the following types of
     * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
     * - [App
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with the authorization scope:
     *     - `https://www.googleapis.com/auth/chat.bot`
     * - [User
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.spaces.readonly`
     *     - `https://www.googleapis.com/auth/chat.spaces`
     * </pre>
     */
    default void findDirectMessage(
        com.google.chat.v1.FindDirectMessageRequest request,
        io.grpc.stub.StreamObserver<com.google.chat.v1.Space> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getFindDirectMessageMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Returns all spaces with `spaceType == GROUP_CHAT`, whose
     * human memberships contain exactly the calling user, and the users specified
     * in `FindGroupChatsRequest.users`. Only members that have joined the
     * conversation are supported. For an example, see [Find group
     * chats](https://developers.google.com/workspace/chat/find-group-chats).
     * If the calling user blocks, or is blocked by, some users, and no spaces
     * with the entire specified set of users are found, this method returns
     * spaces that don't include the blocked or blocking users.
     * The specified set of users must contain only human (non-app) memberships.
     * A request that contains non-human users doesn't return any spaces.
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following [authorization
     * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.memberships.readonly`
     *   - `https://www.googleapis.com/auth/chat.memberships`
     * </pre>
     */
    default void findGroupChats(
        com.google.chat.v1.FindGroupChatsRequest request,
        io.grpc.stub.StreamObserver<com.google.chat.v1.FindGroupChatsResponse> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getFindGroupChatsMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Creates a membership for the calling Chat app, a user, or a Google Group.
     * Creating memberships for other Chat apps isn't supported.
     * When creating a membership, if the specified member has their auto-accept
     * policy turned off, then they're invited, and must accept the space
     * invitation before joining. Otherwise, creating a membership adds the member
     * directly to the specified space.
     * Supports the following types of
     * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
     * - [App
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with [administrator approval](https://support.google.com/a?p=chat-app-auth)
     * and the authorization scope:
     *     - `https://www.googleapis.com/auth/chat.app.memberships`
     * - [User
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.memberships`
     *     - `https://www.googleapis.com/auth/chat.memberships.app` (to add the
     *     calling app to the space)
     *     - `https://www.googleapis.com/auth/chat.import` (import mode spaces
     *     only)
     *     - User authentication grants administrator privileges when an
     *     administrator account authenticates, `use_admin_access` is `true`, and
     *     the following authorization scope is used:
     *         - `https://www.googleapis.com/auth/chat.admin.memberships`
     * App authentication is not supported for the following use cases:
     * - Inviting users external to the Workspace organization that owns the
     * space.
     * - Adding a Google Group to a space.
     * - Adding a Chat app to a space.
     * For example usage, see:
     * - [Invite or add a user to a
     * space](https://developers.google.com/workspace/chat/create-members#create-user-membership).
     * - [Invite or add a Google Group to a
     * space](https://developers.google.com/workspace/chat/create-members#create-group-membership).
     * - [Add the Chat app to a
     * space](https://developers.google.com/workspace/chat/create-members#create-membership-calling-api).
     * </pre>
     */
    default void createMembership(
        com.google.chat.v1.CreateMembershipRequest request,
        io.grpc.stub.StreamObserver<com.google.chat.v1.Membership> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getCreateMembershipMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Updates a membership. For an example, see [Update a user's membership in
     * a space](https://developers.google.com/workspace/chat/update-members).
     * Supports the following types of
     * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
     * - [App
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with [administrator
     * approval](https://support.google.com/a?p=chat-app-auth) and the
     * authorization scope:
     *     - `https://www.googleapis.com/auth/chat.app.memberships` (only in
     *     spaces the app created)
     * - [User
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.memberships`
     *     - `https://www.googleapis.com/auth/chat.import` (import mode spaces
     *     only)
     *     - User authentication grants administrator privileges when an
     *     administrator account authenticates, `use_admin_access` is `true`, and
     *     the following authorization scope is used:
     *         - `https://www.googleapis.com/auth/chat.admin.memberships`
     * </pre>
     */
    default void updateMembership(
        com.google.chat.v1.UpdateMembershipRequest request,
        io.grpc.stub.StreamObserver<com.google.chat.v1.Membership> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getUpdateMembershipMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Deletes a membership. For an example, see
     * [Remove a user or a Google Chat app from a
     * space](https://developers.google.com/workspace/chat/delete-members).
     * Supports the following types of
     * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
     * - [App
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with [administrator approval](https://support.google.com/a?p=chat-app-auth)
     * and the authorization scope:
     *     - `https://www.googleapis.com/auth/chat.app.memberships`
     * - [User
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.memberships`
     *     - `https://www.googleapis.com/auth/chat.memberships.app` (to remove
     *     the calling app from the space)
     *     - `https://www.googleapis.com/auth/chat.import` (import mode spaces
     *     only)
     *     - User authentication grants administrator privileges when an
     *     administrator account authenticates, `use_admin_access` is `true`, and
     *     the following authorization scope is used:
     *         - `https://www.googleapis.com/auth/chat.admin.memberships`
     * App authentication is not supported for the following use cases:
     * - Removing a Google Group from a space.
     * - Removing a Chat app from a space.
     * To delete memberships for space managers, the requester
     * must be a space manager. If you're using [app
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * the Chat app must be the space creator.
     * </pre>
     */
    default void deleteMembership(
        com.google.chat.v1.DeleteMembershipRequest request,
        io.grpc.stub.StreamObserver<com.google.chat.v1.Membership> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getDeleteMembershipMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Creates a reaction and adds it to a message. For an example, see
     * [Add a reaction to a
     * message](https://developers.google.com/workspace/chat/create-reactions).
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following [authorization
     * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.messages.reactions.create`
     *   - `https://www.googleapis.com/auth/chat.messages.reactions`
     *   - `https://www.googleapis.com/auth/chat.messages`
     *   - `https://www.googleapis.com/auth/chat.import` (import mode spaces only)
     * </pre>
     */
    default void createReaction(
        com.google.chat.v1.CreateReactionRequest request,
        io.grpc.stub.StreamObserver<com.google.chat.v1.Reaction> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getCreateReactionMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Lists reactions to a message. For an example, see
     * [List reactions for a
     * message](https://developers.google.com/workspace/chat/list-reactions).
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following [authorization
     * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.messages.reactions.readonly`
     *   - `https://www.googleapis.com/auth/chat.messages.reactions`
     *   - `https://www.googleapis.com/auth/chat.messages.readonly`
     *   - `https://www.googleapis.com/auth/chat.messages`
     * </pre>
     */
    default void listReactions(
        com.google.chat.v1.ListReactionsRequest request,
        io.grpc.stub.StreamObserver<com.google.chat.v1.ListReactionsResponse> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getListReactionsMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Deletes a reaction to a message. For an example, see
     * [Delete a
     * reaction](https://developers.google.com/workspace/chat/delete-reactions).
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following [authorization
     * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.messages.reactions`
     *   - `https://www.googleapis.com/auth/chat.messages`
     *   - `https://www.googleapis.com/auth/chat.import` (import mode spaces only)
     * </pre>
     */
    default void deleteReaction(
        com.google.chat.v1.DeleteReactionRequest request,
        io.grpc.stub.StreamObserver<com.google.protobuf.Empty> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getDeleteReactionMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Lists message pins in a space. Users can pin important messages in spaces
     * for easy access. For more information, see [Pin or unpin a conversation in
     * Google Chat](https://support.google.com/chat/answer/15622437).
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following [authorization
     * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.spaces.pins.readonly`
     *   - `https://www.googleapis.com/auth/chat.spaces.pins`
     *   - `https://www.googleapis.com/auth/chat.spaces.readonly`
     *   - `https://www.googleapis.com/auth/chat.spaces`
     * </pre>
     */
    default void listMessagePins(
        com.google.chat.v1.ListMessagePinsRequest request,
        io.grpc.stub.StreamObserver<com.google.chat.v1.ListMessagePinsResponse> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getListMessagePinsMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Creates a message pin.
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following [authorization
     * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.spaces.pins`
     *   - `https://www.googleapis.com/auth/chat.spaces`
     * </pre>
     */
    default void createMessagePin(
        com.google.chat.v1.CreateMessagePinRequest request,
        io.grpc.stub.StreamObserver<com.google.chat.v1.MessagePin> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getCreateMessagePinMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Deletes a message pin.
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following [authorization
     * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.spaces.pins`
     *   - `https://www.googleapis.com/auth/chat.spaces`
     * </pre>
     */
    default void deleteMessagePin(
        com.google.chat.v1.DeleteMessagePinRequest request,
        io.grpc.stub.StreamObserver<com.google.protobuf.Empty> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getDeleteMessagePinMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Creates a custom emoji.
     * Custom emojis are only available for Google Workspace accounts, and the
     * administrator must turn custom emojis on for the organization. For more
     * information, see [Learn about custom emojis in Google
     * Chat](https://support.google.com/chat/answer/12800149) and
     * [Manage custom emoji
     * permissions](https://support.google.com/a/answer/12850085).
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with the [authorization
     * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.customemojis`
     * </pre>
     */
    default void createCustomEmoji(
        com.google.chat.v1.CreateCustomEmojiRequest request,
        io.grpc.stub.StreamObserver<com.google.chat.v1.CustomEmoji> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getCreateCustomEmojiMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Returns details about a custom emoji.
     * Custom emojis are only available for Google Workspace accounts, and the
     * administrator must turn custom emojis on for the organization. For more
     * information, see [Learn about custom emojis in Google
     * Chat](https://support.google.com/chat/answer/12800149) and
     * [Manage custom emoji
     * permissions](https://support.google.com/a/answer/12850085).
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following [authorization
     * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.customemojis.readonly`
     *   - `https://www.googleapis.com/auth/chat.customemojis`
     * </pre>
     */
    default void getCustomEmoji(
        com.google.chat.v1.GetCustomEmojiRequest request,
        io.grpc.stub.StreamObserver<com.google.chat.v1.CustomEmoji> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getGetCustomEmojiMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Lists custom emojis visible to the authenticated user.
     * Custom emojis are only available for Google Workspace accounts, and the
     * administrator must turn custom emojis on for the organization. For more
     * information, see [Learn about custom emojis in Google
     * Chat](https://support.google.com/chat/answer/12800149) and
     * [Manage custom emoji
     * permissions](https://support.google.com/a/answer/12850085).
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following [authorization
     * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.customemojis.readonly`
     *   - `https://www.googleapis.com/auth/chat.customemojis`
     * </pre>
     */
    default void listCustomEmojis(
        com.google.chat.v1.ListCustomEmojisRequest request,
        io.grpc.stub.StreamObserver<com.google.chat.v1.ListCustomEmojisResponse> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getListCustomEmojisMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Deletes a custom emoji. By default, users can only delete custom emoji they
     * created. [Emoji managers](https://support.google.com/a/answer/12850085)
     * assigned by the administrator can delete any custom emoji in the
     * organization. See [Learn about custom emojis in Google
     * Chat](https://support.google.com/chat/answer/12800149).
     * Custom emojis are only available for Google Workspace accounts, and the
     * administrator must turn custom emojis on for the organization. For more
     * information, see [Learn about custom emojis in Google
     * Chat](https://support.google.com/chat/answer/12800149) and
     * [Manage custom emoji
     * permissions](https://support.google.com/a/answer/12850085).
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with the [authorization
     * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.customemojis`
     * </pre>
     */
    default void deleteCustomEmoji(
        com.google.chat.v1.DeleteCustomEmojiRequest request,
        io.grpc.stub.StreamObserver<com.google.protobuf.Empty> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getDeleteCustomEmojiMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Returns details about a user's read state within a space, used to identify
     * read and unread messages. For an example, see [Get details about a user's
     * space read
     * state](https://developers.google.com/workspace/chat/get-space-read-state).
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following [authorization
     * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.users.readstate.readonly`
     *   - `https://www.googleapis.com/auth/chat.users.readstate`
     * </pre>
     */
    default void getSpaceReadState(
        com.google.chat.v1.GetSpaceReadStateRequest request,
        io.grpc.stub.StreamObserver<com.google.chat.v1.SpaceReadState> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getGetSpaceReadStateMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Updates a user's read state within a space, used to identify read and
     * unread messages. For an example, see [Update a user's space read
     * state](https://developers.google.com/workspace/chat/update-space-read-state).
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with the [authorization
     * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.users.readstate`
     * </pre>
     */
    default void updateSpaceReadState(
        com.google.chat.v1.UpdateSpaceReadStateRequest request,
        io.grpc.stub.StreamObserver<com.google.chat.v1.SpaceReadState> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getUpdateSpaceReadStateMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Updates a user's read state within a thread, used to identify read and
     * unread messages. For an example, see [Update a user's thread read
     * state](https://developers.google.com/workspace/chat/update-thread-read-state).
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with the [authorization
     * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.users.readstate`
     * </pre>
     */
    default void updateThreadReadState(
        com.google.chat.v1.UpdateThreadReadStateRequest request,
        io.grpc.stub.StreamObserver<com.google.chat.v1.ThreadReadState> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getUpdateThreadReadStateMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Returns details about a user's read state within a thread, used to identify
     * read and unread messages. For an example, see [Get details about a user's
     * thread read
     * state](https://developers.google.com/workspace/chat/get-thread-read-state).
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following [authorization
     * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.users.readstate.readonly`
     *   - `https://www.googleapis.com/auth/chat.users.readstate`
     * </pre>
     */
    default void getThreadReadState(
        com.google.chat.v1.GetThreadReadStateRequest request,
        io.grpc.stub.StreamObserver<com.google.chat.v1.ThreadReadState> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getGetThreadReadStateMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Gets details about a thread in a 1:1 App DM space.
     * Supports the following types of
     * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
     * - [App
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with the authorization scope:
     *     - `https://www.googleapis.com/auth/chat.bot`
     * Only supported in 1:1 App DM spaces. Calls in other space types or using
     * user authentication will return an error.
     * </pre>
     */
    default void getThread(
        com.google.chat.v1.GetThreadRequest request,
        io.grpc.stub.StreamObserver<com.google.chat.v1.Thread> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getGetThreadMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Updates a thread in a 1:1 App DM space.
     * Supports the following types of
     * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
     * - [App
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with the authorization scope:
     *     - `https://www.googleapis.com/auth/chat.bot`
     * Only supported in 1:1 App DM spaces. Calls in other space types or using
     * user authentication will return an error.
     * </pre>
     */
    default void updateThread(
        com.google.chat.v1.UpdateThreadRequest request,
        io.grpc.stub.StreamObserver<com.google.chat.v1.Thread> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getUpdateThreadMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Lists threads in a 1:1 App DM space.
     * Supports the following types of
     * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
     * - [App
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with the authorization scope:
     *     - `https://www.googleapis.com/auth/chat.bot`
     * Only supported in 1:1 App DM spaces. Calls in other space types or using
     * user authentication will return an error.
     * </pre>
     */
    default void listThreads(
        com.google.chat.v1.ListThreadsRequest request,
        io.grpc.stub.StreamObserver<com.google.chat.v1.ListThreadsResponse> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getListThreadsMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Returns availability information for a human user in Google Chat. For
     * example, this can be used to check if a user is online or away, or to
     * retrieve their custom status message.
     * This method only retrieves the authenticated user's availability.
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following [authorization
     * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.users.availability.readonly`
     *   - `https://www.googleapis.com/auth/chat.users.availability`
     * </pre>
     */
    default void getAvailability(
        com.google.chat.v1.GetAvailabilityRequest request,
        io.grpc.stub.StreamObserver<com.google.chat.v1.Availability> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getGetAvailabilityMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Marks user as `ACTIVE` in Google Chat.
     * Sets the user's availability state to `ACTIVE`. The `ACTIVE` state
     * lasts until the specified expiration, at which point the user's state
     * becomes `AWAY`. Note that if the user is actively using Chat, the `ACTIVE`
     * state duration may extend beyond the provided expiration.
     * This method only updates the authenticated user's availability.
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with [authorization
     * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.users.availability`
     * </pre>
     */
    default void markAsActive(
        com.google.chat.v1.MarkAsActiveRequest request,
        io.grpc.stub.StreamObserver<com.google.chat.v1.Availability> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getMarkAsActiveMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Marks user as `AWAY` in Google Chat.
     * Sets the user's state to away and is not affected by the user's
     * activity.
     * This method only updates the authenticated user's availability.
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with [authorization
     * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.users.availability`
     * </pre>
     */
    default void markAsAway(
        com.google.chat.v1.MarkAsAwayRequest request,
        io.grpc.stub.StreamObserver<com.google.chat.v1.Availability> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getMarkAsAwayMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Marks user as `DO_NOT_DISTURB` in Google Chat.
     * Sets a user's availability state to `DO_NOT_DISTURB` until a specified
     * expiration time.
     * When in `DO_NOT_DISTURB`, users typically won't receive notifications.
     * This method only updates the authenticated user's availability.
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with [authorization
     * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.users.availability`
     * </pre>
     */
    default void markAsDoNotDisturb(
        com.google.chat.v1.MarkAsDoNotDisturbRequest request,
        io.grpc.stub.StreamObserver<com.google.chat.v1.Availability> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getMarkAsDoNotDisturbMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Updates availability information for a human user. Only the `custom_status`
     * field can be updated through this method.
     * This method only updates the authenticated user's availability.
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following [authorization
     * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.users.availability`
     * </pre>
     */
    default void updateAvailability(
        com.google.chat.v1.UpdateAvailabilityRequest request,
        io.grpc.stub.StreamObserver<com.google.chat.v1.Availability> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getUpdateAvailabilityMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Returns an event from a Google Chat space. The [event
     * payload](https://developers.google.com/workspace/chat/api/reference/rest/v1/spaces.spaceEvents#SpaceEvent.FIELDS.oneof_payload)
     * contains the most recent version of the resource that changed. For example,
     * if you request an event about a new message but the message was later
     * updated, the server returns the updated `Message` resource in the event
     * payload.
     * Note: The `permissionSettings` field is not returned in the Space
     * object of the Space event data for this request.
     * Supports the following types of
     * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize)
     * with an
     * [authorization
     * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes)
     * appropriate for reading the requested data:
     * - [App
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with [administrator
     * approval](https://support.google.com/a?p=chat-app-auth)
     * with one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.app.spaces`
     *     - `https://www.googleapis.com/auth/chat.app.spaces.readonly`
     *     - `https://www.googleapis.com/auth/chat.app.messages.readonly`
     *     - `https://www.googleapis.com/auth/chat.app.memberships`
     *     - `https://www.googleapis.com/auth/chat.app.memberships.readonly`
     * - [User
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.spaces.readonly`
     *     - `https://www.googleapis.com/auth/chat.spaces`
     *     - `https://www.googleapis.com/auth/chat.messages.readonly`
     *     - `https://www.googleapis.com/auth/chat.messages`
     *     - `https://www.googleapis.com/auth/chat.messages.reactions.readonly`
     *     - `https://www.googleapis.com/auth/chat.messages.reactions`
     *     - `https://www.googleapis.com/auth/chat.memberships.readonly`
     *     - `https://www.googleapis.com/auth/chat.memberships`
     * To get an event, the authenticated caller must be a member of the space.
     * For an example, see [Get details about an
     * event from a Google Chat
     * space](https://developers.google.com/workspace/chat/get-space-event).
     * </pre>
     */
    default void getSpaceEvent(
        com.google.chat.v1.GetSpaceEventRequest request,
        io.grpc.stub.StreamObserver<com.google.chat.v1.SpaceEvent> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getGetSpaceEventMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Lists events from a Google Chat space. For each event, the
     * [payload](https://developers.google.com/workspace/chat/api/reference/rest/v1/spaces.spaceEvents#SpaceEvent.FIELDS.oneof_payload)
     * contains the most recent version of the Chat resource. For example, if you
     * list events about new space members, the server returns `Membership`
     * resources that contain the latest membership details. If new members were
     * removed during the requested period, the event payload contains an empty
     * `Membership` resource.
     * Supports the following types of
     * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize)
     * with an
     * [authorization
     * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes)
     * appropriate for reading the requested data:
     * - [App
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with [administrator
     * approval](https://support.google.com/a?p=chat-app-auth)
     * with one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.app.spaces`
     *     - `https://www.googleapis.com/auth/chat.app.spaces.readonly`
     *     - `https://www.googleapis.com/auth/chat.app.messages.readonly`
     *     - `https://www.googleapis.com/auth/chat.app.memberships`
     *     - `https://www.googleapis.com/auth/chat.app.memberships.readonly`
     * - [User
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.spaces.readonly`
     *     - `https://www.googleapis.com/auth/chat.spaces`
     *     - `https://www.googleapis.com/auth/chat.messages.readonly`
     *     - `https://www.googleapis.com/auth/chat.messages`
     *     - `https://www.googleapis.com/auth/chat.messages.reactions.readonly`
     *     - `https://www.googleapis.com/auth/chat.messages.reactions`
     *     - `https://www.googleapis.com/auth/chat.memberships.readonly`
     *     - `https://www.googleapis.com/auth/chat.memberships`
     * To list events, the authenticated caller must be a member of the space.
     * For an example, see [List events from a Google Chat
     * space](https://developers.google.com/workspace/chat/list-space-events).
     * </pre>
     */
    default void listSpaceEvents(
        com.google.chat.v1.ListSpaceEventsRequest request,
        io.grpc.stub.StreamObserver<com.google.chat.v1.ListSpaceEventsResponse> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getListSpaceEventsMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Gets the space notification setting. For an example, see [Get the
     * caller's space notification
     * setting](https://developers.google.com/workspace/chat/get-space-notification-setting).
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with the [authorization
     * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.users.spacesettings`
     * </pre>
     */
    default void getSpaceNotificationSetting(
        com.google.chat.v1.GetSpaceNotificationSettingRequest request,
        io.grpc.stub.StreamObserver<com.google.chat.v1.SpaceNotificationSetting> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getGetSpaceNotificationSettingMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Updates the space notification setting. For an example, see [Update
     * the caller's space notification
     * setting](https://developers.google.com/workspace/chat/update-space-notification-setting).
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with the [authorization
     * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.users.spacesettings`
     * </pre>
     */
    default void updateSpaceNotificationSetting(
        com.google.chat.v1.UpdateSpaceNotificationSettingRequest request,
        io.grpc.stub.StreamObserver<com.google.chat.v1.SpaceNotificationSetting> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getUpdateSpaceNotificationSettingMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Creates a section in Google Chat. Sections help users group conversations
     * and customize the list of spaces displayed in Chat navigation panel. Only
     * sections of type `CUSTOM_SECTION` can be created. For details, see [Create
     * and organize sections in Google
     * Chat](https://support.google.com/chat/answer/16059854).
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with the [authorization
     * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.users.sections`
     * </pre>
     */
    default void createSection(
        com.google.chat.v1.CreateSectionRequest request,
        io.grpc.stub.StreamObserver<com.google.chat.v1.Section> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getCreateSectionMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Deletes a section of type `CUSTOM_SECTION`.
     * If the section contains items, such as spaces, the items are moved to
     * Google Chat's default sections and are not deleted.
     * For details, see [Create and organize sections in Google
     * Chat](https://support.google.com/chat/answer/16059854).
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with the [authorization
     * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.users.sections`
     * </pre>
     */
    default void deleteSection(
        com.google.chat.v1.DeleteSectionRequest request,
        io.grpc.stub.StreamObserver<com.google.protobuf.Empty> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getDeleteSectionMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Updates a section. Only sections of type `CUSTOM_SECTION` can be updated.
     * For details, see [Create and organize sections in Google
     * Chat](https://support.google.com/chat/answer/16059854).
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with the [authorization
     * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.users.sections`
     * </pre>
     */
    default void updateSection(
        com.google.chat.v1.UpdateSectionRequest request,
        io.grpc.stub.StreamObserver<com.google.chat.v1.Section> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getUpdateSectionMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Lists sections available to the Chat user. Sections help users group their
     * conversations and customize the list of spaces displayed in Chat
     * navigation panel. For details, see [Create and organize sections in Google
     * Chat](https://support.google.com/chat/answer/16059854).
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with the [authorization
     * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.users.sections`
     *   - `https://www.googleapis.com/auth/chat.users.sections.readonly`
     * </pre>
     */
    default void listSections(
        com.google.chat.v1.ListSectionsRequest request,
        io.grpc.stub.StreamObserver<com.google.chat.v1.ListSectionsResponse> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getListSectionsMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Changes the sort order of a section. For details, see [Create and organize
     * sections in Google Chat](https://support.google.com/chat/answer/16059854).
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with the [authorization
     * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.users.sections`
     * </pre>
     */
    default void positionSection(
        com.google.chat.v1.PositionSectionRequest request,
        io.grpc.stub.StreamObserver<com.google.chat.v1.PositionSectionResponse> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getPositionSectionMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Lists items in a section.
     * Only spaces can be section items. For details, see [Create and organize
     * sections in Google Chat](https://support.google.com/chat/answer/16059854).
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with the [authorization
     * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.users.sections`
     *   - `https://www.googleapis.com/auth/chat.users.sections.readonly`
     * </pre>
     */
    default void listSectionItems(
        com.google.chat.v1.ListSectionItemsRequest request,
        io.grpc.stub.StreamObserver<com.google.chat.v1.ListSectionItemsResponse> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getListSectionItemsMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Moves an item from one section to another. For example, if a section
     * contains spaces, this method can be used to move a space to a different
     * section. For details, see [Create and organize sections in Google
     * Chat](https://support.google.com/chat/answer/16059854).
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with the [authorization
     * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.users.sections`
     * </pre>
     */
    default void moveSectionItem(
        com.google.chat.v1.MoveSectionItemRequest request,
        io.grpc.stub.StreamObserver<com.google.chat.v1.MoveSectionItemResponse> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getMoveSectionItemMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Replaces the cards included in a message.
     * A Chat app can only replace cards on a human-created message if the message
     * already contains cards, and the cards were created by the app.
     * If the app replaces the cards with an empty list, the cards are removed.
     * After removing the cards, the app cannot add cards back to the message.
     * Requires [app
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with the [authorization
     * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.bot`
     * </pre>
     */
    default void replaceMessageCards(
        com.google.chat.v1.ReplaceMessageCardsRequest request,
        io.grpc.stub.StreamObserver<com.google.chat.v1.ReplaceMessageCardsResponse>
            responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getReplaceMessageCardsMethod(), responseObserver);
    }
  }

  /**
   * Base class for the server implementation of the service ChatService.
   *
   * <pre>
   * Enables developers to build Chat apps and
   * integrations on Google Chat Platform.
   * </pre>
   */
  public abstract static class ChatServiceImplBase
      implements io.grpc.BindableService, AsyncService {

    @java.lang.Override
    public final io.grpc.ServerServiceDefinition bindService() {
      return ChatServiceGrpc.bindService(this);
    }
  }

  /**
   * A stub to allow clients to do asynchronous rpc calls to service ChatService.
   *
   * <pre>
   * Enables developers to build Chat apps and
   * integrations on Google Chat Platform.
   * </pre>
   */
  public static final class ChatServiceStub
      extends io.grpc.stub.AbstractAsyncStub<ChatServiceStub> {
    private ChatServiceStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected ChatServiceStub build(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new ChatServiceStub(channel, callOptions);
    }

    /**
     *
     *
     * <pre>
     * Creates a message in a Google Chat space. For an example, see [Send a
     * message](https://developers.google.com/workspace/chat/create-messages).
     * Supports the following types of
     * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
     * - [App
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with the authorization scope:
     *     - `https://www.googleapis.com/auth/chat.bot`
     * - [User
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.messages.create`
     *     - `https://www.googleapis.com/auth/chat.messages`
     *     - `https://www.googleapis.com/auth/chat.import` (import mode spaces
     *     only)
     * Chat attributes the message sender differently depending on the type of
     * authentication that you use in your request.
     * The following image shows how Chat attributes a message when you use app
     * authentication. Chat displays the Chat app as the message
     * sender. The content of the message can contain text (`text`), cards
     * (`cardsV2`), and accessory widgets (`accessoryWidgets`).
     * ![Message sent with app
     * authentication](https://developers.google.com/workspace/chat/images/message-app-auth.svg)
     * The following image shows how Chat attributes a message when you use user
     * authentication. Chat displays the user as the message sender and attributes
     * the Chat app to the message by displaying its name. The content of message
     * can only contain text (`text`).
     * ![Message sent with user
     * authentication](https://developers.google.com/workspace/chat/images/message-user-auth.svg)
     * The maximum message size, including the message contents, is 32,000 bytes.
     * For
     * [webhook](https://developers.google.com/workspace/chat/quickstart/webhooks)
     * requests, the response doesn't contain the full message. The response only
     * populates the `name` and `thread.name` fields in addition to the
     * information that was in the request.
     * </pre>
     */
    public void createMessage(
        com.google.chat.v1.CreateMessageRequest request,
        io.grpc.stub.StreamObserver<com.google.chat.v1.Message> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getCreateMessageMethod(), getCallOptions()),
          request,
          responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Lists messages in a space that the caller is a member of, including
     * messages from blocked members and spaces. System messages, like those
     * announcing new space members, aren't included. If you list messages from a
     * space with no messages, the response is an empty object. When using a
     * REST/HTTP interface, the response contains an empty JSON object, `{}`.
     * For an example, see
     * [List
     * messages](https://developers.google.com/workspace/chat/api/guides/v1/messages/list).
     * Supports the following types of
     * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
     * - [App
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with [administrator
     * approval](https://support.google.com/a?p=chat-app-auth)
     * with the authorization scope:
     *     - `https://www.googleapis.com/auth/chat.app.messages.readonly`. When
     *     using this authentication scope, this method only returns public
     *     messages in a space. It doesn't include private messages.
     * - [User
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.messages.readonly`
     *     - `https://www.googleapis.com/auth/chat.messages`
     *     - `https://www.googleapis.com/auth/chat.import` (import mode spaces
     *     only)
     * </pre>
     */
    public void listMessages(
        com.google.chat.v1.ListMessagesRequest request,
        io.grpc.stub.StreamObserver<com.google.chat.v1.ListMessagesResponse> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getListMessagesMethod(), getCallOptions()),
          request,
          responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Lists memberships in a space. For an example, see [List users and Google
     * Chat apps in a
     * space](https://developers.google.com/workspace/chat/list-members). Listing
     * memberships with [app
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * lists memberships in spaces that the Chat app has
     * access to, but excludes Chat app memberships,
     * including its own. Listing memberships with
     * [User
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * lists memberships in spaces that the authenticated user has access to.
     * Supports the following types of
     * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
     * - [App
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.bot`
     *     - `https://www.googleapis.com/auth/chat.app.memberships` (requires
     *     [administrator approval](https://support.google.com/a?p=chat-app-auth))
     * - [User
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.memberships.readonly`
     *     - `https://www.googleapis.com/auth/chat.memberships`
     *     - `https://www.googleapis.com/auth/chat.import` (import mode spaces
     *     only)
     *     - User authentication grants administrator privileges when an
     *     administrator account authenticates, `use_admin_access` is `true`, and
     *     one of the following authorization scopes is used:
     *         - `https://www.googleapis.com/auth/chat.admin.memberships.readonly`
     *         - `https://www.googleapis.com/auth/chat.admin.memberships`
     * </pre>
     */
    public void listMemberships(
        com.google.chat.v1.ListMembershipsRequest request,
        io.grpc.stub.StreamObserver<com.google.chat.v1.ListMembershipsResponse> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getListMembershipsMethod(), getCallOptions()),
          request,
          responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Returns details about a membership. For an example, see
     * [Get details about a user's or Google Chat app's
     * membership](https://developers.google.com/workspace/chat/get-members).
     * Supports the following types of
     * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
     * - [App
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.bot`
     *     - `https://www.googleapis.com/auth/chat.app.memberships` (requires
     *     [administrator approval](https://support.google.com/a?p=chat-app-auth))
     * - [User
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.memberships.readonly`
     *     - `https://www.googleapis.com/auth/chat.memberships`
     *     - User authentication grants administrator privileges when an
     *     administrator account authenticates, `use_admin_access` is `true`, and
     *     one of the following authorization scopes is used:
     *         - `https://www.googleapis.com/auth/chat.admin.memberships.readonly`
     *         - `https://www.googleapis.com/auth/chat.admin.memberships`
     * </pre>
     */
    public void getMembership(
        com.google.chat.v1.GetMembershipRequest request,
        io.grpc.stub.StreamObserver<com.google.chat.v1.Membership> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getGetMembershipMethod(), getCallOptions()),
          request,
          responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Returns details about a message.
     * For an example, see [Get details about a
     * message](https://developers.google.com/workspace/chat/get-messages).
     * Supports the following types of
     * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
     * - [App
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.bot`: When using this
     *     authorization scope, this method returns details about a message the
     *     Chat app has access to, like direct messages and [slash
     *     commands](https://developers.google.com/workspace/chat/slash-commands)
     *     that invoke the Chat app.
     *     - `https://www.googleapis.com/auth/chat.app.messages.readonly`
     *     with [administrator
     *     approval](https://support.google.com/a?p=chat-app-auth).
     *     When using this authentication scope,
     *     this method returns details about a public message in a space.
     * - [User
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.messages.readonly`
     *     - `https://www.googleapis.com/auth/chat.messages`
     * Note: Might return a message from a blocked member or space.
     * </pre>
     */
    public void getMessage(
        com.google.chat.v1.GetMessageRequest request,
        io.grpc.stub.StreamObserver<com.google.chat.v1.Message> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getGetMessageMethod(), getCallOptions()), request, responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Updates a message. There's a difference between the `patch` and `update`
     * methods. The `patch`
     * method uses a `patch` request while the `update` method uses a `put`
     * request. We recommend using the `patch` method. For an example, see
     * [Update a
     * message](https://developers.google.com/workspace/chat/update-messages).
     * Supports the following types of
     * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
     * - [App
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with the authorization scope:
     *     - `https://www.googleapis.com/auth/chat.bot`
     * - [User
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.messages`
     *     - `https://www.googleapis.com/auth/chat.import` (import mode spaces
     *     only)
     * When using app authentication, requests can only update messages
     * created by the calling Chat app.
     * </pre>
     */
    public void updateMessage(
        com.google.chat.v1.UpdateMessageRequest request,
        io.grpc.stub.StreamObserver<com.google.chat.v1.Message> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getUpdateMessageMethod(), getCallOptions()),
          request,
          responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Deletes a message.
     * For an example, see [Delete a
     * message](https://developers.google.com/workspace/chat/delete-messages).
     * Supports the following types of
     * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
     * - [App
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with the authorization scope:
     *     - `https://www.googleapis.com/auth/chat.bot`
     * - [User
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.messages`
     *     - `https://www.googleapis.com/auth/chat.import` (import mode spaces
     *     only)
     * When using app authentication, requests can only delete messages
     * created by the calling Chat app.
     * </pre>
     */
    public void deleteMessage(
        com.google.chat.v1.DeleteMessageRequest request,
        io.grpc.stub.StreamObserver<com.google.protobuf.Empty> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getDeleteMessageMethod(), getCallOptions()),
          request,
          responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Searches for messages in Google Chat that the calling user has access to.
     * Returns a list of messages matching the search criteria.
     * To search across all spaces the user has access to, set `parent` to
     * `spaces/-`. Using any other value for `parent` results in an
     * `INVALID_ARGUMENT` error. The returned messages have their `name` field
     * populated with the full resource name, which includes the specific `space`
     * in which the message resides.
     * This API doesn't return all message types. The types of messages listed
     * below aren't included in the response. Use
     * [ListMessages][google.chat.v1.ChatService.ListMessages] to list all
     * messages.
     * - Private Messages that are visible to the authenticated user.
     * - Messages posted by Chat apps in spaces or group chats.
     * - Messages in a Chat app DM.
     * - Messages from blocked users.
     * - Messages in spaces that the caller has muted.
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following [authorization
     * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.messages.readonly`
     *   - `https://www.googleapis.com/auth/chat.messages`
     * </pre>
     */
    public void searchMessages(
        com.google.chat.v1.SearchMessagesRequest request,
        io.grpc.stub.StreamObserver<com.google.chat.v1.SearchMessagesResponse> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getSearchMessagesMethod(), getCallOptions()),
          request,
          responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Initiates a new stream message in a Google Chat space.
     * Requires [app
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with the authorization scope:
     *   - `https://www.googleapis.com/auth/chat.bot`
     * </pre>
     */
    public void createStreamMessage(
        com.google.chat.v1.CreateStreamMessageRequest request,
        io.grpc.stub.StreamObserver<com.google.chat.v1.StreamMessage> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getCreateStreamMessageMethod(), getCallOptions()),
          request,
          responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Appends content chunks to an existing stream message in a Google Chat
     * space.
     * Requires [app
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with the authorization scope:
     *   - `https://www.googleapis.com/auth/chat.bot`
     * </pre>
     */
    public void appendStreamMessageContent(
        com.google.chat.v1.AppendStreamMessageContentRequest request,
        io.grpc.stub.StreamObserver<com.google.chat.v1.StreamMessage> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getAppendStreamMessageContentMethod(), getCallOptions()),
          request,
          responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Updates fields in an active stream message in a Google Chat space.
     * Requires [app
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with the authorization scope:
     *   - `https://www.googleapis.com/auth/chat.bot`
     * </pre>
     */
    public void updateStreamMessage(
        com.google.chat.v1.UpdateStreamMessageRequest request,
        io.grpc.stub.StreamObserver<com.google.chat.v1.StreamMessage> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getUpdateStreamMessageMethod(), getCallOptions()),
          request,
          responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Commits an active stream message into a finalized message in a Google Chat
     * space.
     * Requires [app
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with the authorization scope:
     *   - `https://www.googleapis.com/auth/chat.bot`
     * </pre>
     */
    public void commitStreamMessage(
        com.google.chat.v1.CommitStreamMessageRequest request,
        io.grpc.stub.StreamObserver<com.google.chat.v1.CommitStreamMessageResponse>
            responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getCommitStreamMessageMethod(), getCallOptions()),
          request,
          responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Deletes an active stream message in a Google Chat space.
     * Requires [app
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with the authorization scope:
     *   - `https://www.googleapis.com/auth/chat.bot`
     * </pre>
     */
    public void deleteStreamMessage(
        com.google.chat.v1.DeleteStreamMessageRequest request,
        io.grpc.stub.StreamObserver<com.google.protobuf.Empty> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getDeleteStreamMessageMethod(), getCallOptions()),
          request,
          responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Gets the metadata of a message attachment. The attachment data is fetched
     * using the [media
     * API](https://developers.google.com/workspace/chat/api/reference/rest/v1/media/download).
     * For an example, see
     * [Get metadata about a message
     * attachment](https://developers.google.com/workspace/chat/get-media-attachments).
     * Requires [app
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with the [authorization
     * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.bot`
     * </pre>
     */
    public void getAttachment(
        com.google.chat.v1.GetAttachmentRequest request,
        io.grpc.stub.StreamObserver<com.google.chat.v1.Attachment> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getGetAttachmentMethod(), getCallOptions()),
          request,
          responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Uploads an attachment. For an example, see
     * [Upload media as a file
     * attachment](https://developers.google.com/workspace/chat/upload-media-attachments).
     * Supports the following types of
     * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
     * - [App
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with the authorization scope:
     *     - `https://www.googleapis.com/auth/chat.bot`
     * - [User
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.messages.create`
     *     - `https://www.googleapis.com/auth/chat.messages`
     *     - `https://www.googleapis.com/auth/chat.import` (import mode spaces
     *     only)
     * App authentication is only supported for private apps, which are Chat apps
     * that aren't published publicly to the Google Workspace Marketplace and are
     * only available to a single Google Workspace organization. Private apps can
     * only upload attachments to spaces and direct messages that belong to that
     * organization and don't allow external users.
     * You can upload attachments up to 200 MB. Certain file types aren't
     * supported. For details, see [File types blocked by Google
     * Chat](https://support.google.com/chat/answer/7651457?&amp;co=GENIE.Platform%3DDesktop#File%20types%20blocked%20in%20Google%20Chat).
     * </pre>
     */
    public void uploadAttachment(
        com.google.chat.v1.UploadAttachmentRequest request,
        io.grpc.stub.StreamObserver<com.google.chat.v1.UploadAttachmentResponse> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getUploadAttachmentMethod(), getCallOptions()),
          request,
          responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Lists spaces the caller is a member of. Group chats and DMs aren't listed
     * until the first message is sent. For an example, see
     * [List
     * spaces](https://developers.google.com/workspace/chat/list-spaces).
     * Supports the following types of
     * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
     * - [App
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with the authorization scope:
     *     - `https://www.googleapis.com/auth/chat.bot`
     * - [User
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.spaces.readonly`
     *     - `https://www.googleapis.com/auth/chat.spaces`
     * To list all named spaces by Google Workspace organization, use the
     * [`spaces.search()`](https://developers.google.com/workspace/chat/api/reference/rest/v1/spaces/search)
     * method using Workspace administrator privileges instead.
     * </pre>
     */
    public void listSpaces(
        com.google.chat.v1.ListSpacesRequest request,
        io.grpc.stub.StreamObserver<com.google.chat.v1.ListSpacesResponse> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getListSpacesMethod(), getCallOptions()), request, responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Returns a list of spaces in a Google Workspace organization. For an
     * example, see [Search for and manage
     * spaces](https://developers.google.com/workspace/chat/search-manage-admin).
     * When `use_admin_access` is set to `false`, the results are limited to
     * spaces where the calling user is a joined member. To search with
     * administrator privileges, set `use_admin_access` to `true`.
     * Supports the following types of
     * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
     * - [User
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.spaces.readonly`
     *     - `https://www.googleapis.com/auth/chat.spaces`
     * - [User
     * authentication with administrator
     * privileges](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user#admin-privileges)
     * and one of the following [authorization
     * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *     - `https://www.googleapis.com/auth/chat.admin.spaces.readonly`
     *     - `https://www.googleapis.com/auth/chat.admin.spaces`
     * </pre>
     */
    public void searchSpaces(
        com.google.chat.v1.SearchSpacesRequest request,
        io.grpc.stub.StreamObserver<com.google.chat.v1.SearchSpacesResponse> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getSearchSpacesMethod(), getCallOptions()),
          request,
          responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Returns details about a space. For an example, see
     * [Get details about a
     * space](https://developers.google.com/workspace/chat/get-spaces).
     * Supports the following types of
     * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
     * - [App
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.bot`
     *     - `https://www.googleapis.com/auth/chat.app.spaces` with [administrator
     *     approval](https://support.google.com/a?p=chat-app-auth)
     * - [User
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.spaces.readonly`
     *     - `https://www.googleapis.com/auth/chat.spaces`
     *     - User authentication grants administrator privileges when an
     *     administrator account authenticates, `use_admin_access` is `true`, and
     *     one of the following authorization scopes is used:
     *         - `https://www.googleapis.com/auth/chat.admin.spaces.readonly`
     *         - `https://www.googleapis.com/auth/chat.admin.spaces`
     * App authentication has the following limitations:
     * - `space.access_settings` is only populated when using the
     * `chat.app.spaces` scope.
     * - `space.predefind_permission_settings` and `space.permission_settings` are
     * only populated when using the `chat.app.spaces` scope, and only for
     * spaces the app created.
     * </pre>
     */
    public void getSpace(
        com.google.chat.v1.GetSpaceRequest request,
        io.grpc.stub.StreamObserver<com.google.chat.v1.Space> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getGetSpaceMethod(), getCallOptions()), request, responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Creates a space. Can be used to create a named space, or a
     * group chat in `Import mode`. For an example, see [Create a
     * space](https://developers.google.com/workspace/chat/create-spaces).
     * Supports the following types of
     * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
     * - [App
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with [administrator approval](https://support.google.com/a?p=chat-app-auth)
     * and one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.app.spaces.create`
     *     - `https://www.googleapis.com/auth/chat.app.spaces`
     * - [User
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.spaces.create`
     *     - `https://www.googleapis.com/auth/chat.spaces`
     *     - `https://www.googleapis.com/auth/chat.import` (import mode spaces
     *     only)
     * When authenticating as an app, the `space.customer` field must be set in
     * the request.
     * When authenticating as an app, the Chat app is added as a member of the
     * space. However, unlike human authentication, the Chat app is not added as a
     * space manager. By default, the Chat app can be removed from the space by
     * all space members. To allow only space managers to remove the app from a
     * space, set `space.permission_settings.manage_apps` to `managers_allowed`.
     * Space membership upon creation depends on whether the space is created in
     * `Import mode`:
     * * **Import mode:** No members are created.
     * * **All other modes:**  The calling user is added as a member. This is:
     *     * The app itself when using app authentication.
     *     * The human user when using user authentication.
     *  If you receive the error message `ALREADY_EXISTS` when creating
     *  a space, try a different `displayName`. An existing space within
     *  the Google Workspace organization might already use this display name.
     * </pre>
     */
    public void createSpace(
        com.google.chat.v1.CreateSpaceRequest request,
        io.grpc.stub.StreamObserver<com.google.chat.v1.Space> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getCreateSpaceMethod(), getCallOptions()),
          request,
          responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Creates a space and adds specified users to it. The calling user is
     * automatically added to the space, and shouldn't be specified as a
     * membership in the request. For an example, see
     * [Set up a space with initial
     * members](https://developers.google.com/workspace/chat/set-up-spaces).
     * To specify the human members to add, add memberships with the appropriate
     * `membership.member.name`. To add a human user, use `users/{user}`, where
     * `{user}` can be the email address for the user. For users in the same
     * Workspace organization `{user}` can also be the `id` for the person from
     * the People API, or the `id` for the user in the Directory API. For example,
     * if the People API Person profile ID for `user&#64;example.com` is `123456789`,
     * you can add the user to the space by setting the `membership.member.name`
     * to `users/user&#64;example.com` or `users/123456789`.
     * To specify the Google groups to add, add memberships with the
     * appropriate `membership.group_member.name`. To add or invite a Google
     * group, use `groups/{group}`, where `{group}` is the `id` for the group from
     * the Cloud Identity Groups API. For example, you can use [Cloud Identity
     * Groups lookup
     * API](https://cloud.google.com/identity/docs/reference/rest/v1/groups/lookup)
     * to retrieve the ID `123456789` for group email `group&#64;example.com`, then
     * you can add the group to the space by setting the
     * `membership.group_member.name` to `groups/123456789`. Group email is not
     * supported, and Google groups can only be added as members in named spaces.
     * For a named space or group chat, if the caller blocks, or is blocked
     * by some members, or doesn't have permission to add some members, then
     * those members aren't added to the created space.
     * To create a direct message (DM) between the calling user and another human
     * user, specify exactly one membership to represent the human user. If
     * one user blocks the other, the request fails and the DM isn't created.
     * To create a DM between the calling user and the calling app, set
     * `Space.singleUserBotDm` to `true` and don't specify any memberships. You
     * can only use this method to set up a DM with the calling app. To add the
     * calling app as a member of a space or an existing DM between two human
     * users, see
     * [Invite or add a user or app to a
     * space](https://developers.google.com/workspace/chat/create-members).
     * If a DM already exists between two users, even when one user blocks the
     * other at the time a request is made, then the existing DM is returned.
     * Spaces with threaded replies aren't supported. If you receive the error
     * message `ALREADY_EXISTS` when setting up a space, try a different
     * `displayName`. An existing space within the Google Workspace organization
     * might already use this display name.
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following [authorization
     * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.spaces.create`
     *   - `https://www.googleapis.com/auth/chat.spaces`
     * </pre>
     */
    public void setUpSpace(
        com.google.chat.v1.SetUpSpaceRequest request,
        io.grpc.stub.StreamObserver<com.google.chat.v1.Space> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getSetUpSpaceMethod(), getCallOptions()), request, responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Updates a space. For an example, see
     * [Update a
     * space](https://developers.google.com/workspace/chat/update-spaces).
     * If you're updating the `displayName` field and receive the error message
     * `ALREADY_EXISTS`, try a different display name.. An existing space within
     * the Google Workspace organization might already use this display name.
     * Supports the following types of
     * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
     * - [App
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with [administrator approval](https://support.google.com/a?p=chat-app-auth)
     * and one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.app.spaces`
     * - [User
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.spaces`
     *     - `https://www.googleapis.com/auth/chat.import` (import mode spaces
     *     only)
     *     - User authentication grants administrator privileges when an
     *     administrator account authenticates, `use_admin_access` is `true`, and
     *     the following authorization scopes is used:
     *         - `https://www.googleapis.com/auth/chat.admin.spaces`
     * App authentication has the following limitations:
     * - To update either `space.predefined_permission_settings` or
     * `space.permission_settings`, the app must be the space creator.
     * - Updating the `space.access_settings.audience` is not supported for app
     * authentication.
     * </pre>
     */
    public void updateSpace(
        com.google.chat.v1.UpdateSpaceRequest request,
        io.grpc.stub.StreamObserver<com.google.chat.v1.Space> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getUpdateSpaceMethod(), getCallOptions()),
          request,
          responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Deletes a named space. Always performs a cascading delete, which means
     * that the space's child resources—like messages posted in the space and
     * memberships in the space—are also deleted. For an example, see
     * [Delete a
     * space](https://developers.google.com/workspace/chat/delete-spaces).
     * Supports the following types of
     * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
     * - [App
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with [administrator
     * approval](https://support.google.com/a?p=chat-app-auth) and the
     * authorization scope:
     *     - `https://www.googleapis.com/auth/chat.app.delete` (only in
     *     spaces the app created)
     * - [User
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.delete`
     *     - `https://www.googleapis.com/auth/chat.import` (import mode spaces
     *     only)
     *     - User authentication grants administrator privileges when an
     *     administrator account authenticates, `use_admin_access` is `true`, and
     *     the following authorization scope is used:
     *         - `https://www.googleapis.com/auth/chat.admin.delete`
     * </pre>
     */
    public void deleteSpace(
        com.google.chat.v1.DeleteSpaceRequest request,
        io.grpc.stub.StreamObserver<com.google.protobuf.Empty> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getDeleteSpaceMethod(), getCallOptions()),
          request,
          responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Completes the
     * [import process](https://developers.google.com/workspace/chat/import-data)
     * for the specified space and makes it visible to users.
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * and domain-wide delegation with the [authorization
     * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.import`
     * For more information, see [Authorize Google
     * Chat apps to import
     * data](https://developers.google.com/workspace/chat/authorize-import).
     * </pre>
     */
    public void completeImportSpace(
        com.google.chat.v1.CompleteImportSpaceRequest request,
        io.grpc.stub.StreamObserver<com.google.chat.v1.CompleteImportSpaceResponse>
            responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getCompleteImportSpaceMethod(), getCallOptions()),
          request,
          responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Returns the existing direct message with the specified user. If no direct
     * message space is found, returns a `404 NOT_FOUND` error. For an example,
     * see
     * [Find a direct message](/chat/api/guides/v1/spaces/find-direct-message).
     * With [app
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app),
     * returns the direct message space between the specified user and the calling
     * Chat app.
     * With [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user),
     * returns the direct message space between the specified user and the
     * authenticated user.
     * Supports the following types of
     * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
     * - [App
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with the authorization scope:
     *     - `https://www.googleapis.com/auth/chat.bot`
     * - [User
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.spaces.readonly`
     *     - `https://www.googleapis.com/auth/chat.spaces`
     * </pre>
     */
    public void findDirectMessage(
        com.google.chat.v1.FindDirectMessageRequest request,
        io.grpc.stub.StreamObserver<com.google.chat.v1.Space> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getFindDirectMessageMethod(), getCallOptions()),
          request,
          responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Returns all spaces with `spaceType == GROUP_CHAT`, whose
     * human memberships contain exactly the calling user, and the users specified
     * in `FindGroupChatsRequest.users`. Only members that have joined the
     * conversation are supported. For an example, see [Find group
     * chats](https://developers.google.com/workspace/chat/find-group-chats).
     * If the calling user blocks, or is blocked by, some users, and no spaces
     * with the entire specified set of users are found, this method returns
     * spaces that don't include the blocked or blocking users.
     * The specified set of users must contain only human (non-app) memberships.
     * A request that contains non-human users doesn't return any spaces.
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following [authorization
     * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.memberships.readonly`
     *   - `https://www.googleapis.com/auth/chat.memberships`
     * </pre>
     */
    public void findGroupChats(
        com.google.chat.v1.FindGroupChatsRequest request,
        io.grpc.stub.StreamObserver<com.google.chat.v1.FindGroupChatsResponse> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getFindGroupChatsMethod(), getCallOptions()),
          request,
          responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Creates a membership for the calling Chat app, a user, or a Google Group.
     * Creating memberships for other Chat apps isn't supported.
     * When creating a membership, if the specified member has their auto-accept
     * policy turned off, then they're invited, and must accept the space
     * invitation before joining. Otherwise, creating a membership adds the member
     * directly to the specified space.
     * Supports the following types of
     * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
     * - [App
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with [administrator approval](https://support.google.com/a?p=chat-app-auth)
     * and the authorization scope:
     *     - `https://www.googleapis.com/auth/chat.app.memberships`
     * - [User
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.memberships`
     *     - `https://www.googleapis.com/auth/chat.memberships.app` (to add the
     *     calling app to the space)
     *     - `https://www.googleapis.com/auth/chat.import` (import mode spaces
     *     only)
     *     - User authentication grants administrator privileges when an
     *     administrator account authenticates, `use_admin_access` is `true`, and
     *     the following authorization scope is used:
     *         - `https://www.googleapis.com/auth/chat.admin.memberships`
     * App authentication is not supported for the following use cases:
     * - Inviting users external to the Workspace organization that owns the
     * space.
     * - Adding a Google Group to a space.
     * - Adding a Chat app to a space.
     * For example usage, see:
     * - [Invite or add a user to a
     * space](https://developers.google.com/workspace/chat/create-members#create-user-membership).
     * - [Invite or add a Google Group to a
     * space](https://developers.google.com/workspace/chat/create-members#create-group-membership).
     * - [Add the Chat app to a
     * space](https://developers.google.com/workspace/chat/create-members#create-membership-calling-api).
     * </pre>
     */
    public void createMembership(
        com.google.chat.v1.CreateMembershipRequest request,
        io.grpc.stub.StreamObserver<com.google.chat.v1.Membership> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getCreateMembershipMethod(), getCallOptions()),
          request,
          responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Updates a membership. For an example, see [Update a user's membership in
     * a space](https://developers.google.com/workspace/chat/update-members).
     * Supports the following types of
     * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
     * - [App
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with [administrator
     * approval](https://support.google.com/a?p=chat-app-auth) and the
     * authorization scope:
     *     - `https://www.googleapis.com/auth/chat.app.memberships` (only in
     *     spaces the app created)
     * - [User
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.memberships`
     *     - `https://www.googleapis.com/auth/chat.import` (import mode spaces
     *     only)
     *     - User authentication grants administrator privileges when an
     *     administrator account authenticates, `use_admin_access` is `true`, and
     *     the following authorization scope is used:
     *         - `https://www.googleapis.com/auth/chat.admin.memberships`
     * </pre>
     */
    public void updateMembership(
        com.google.chat.v1.UpdateMembershipRequest request,
        io.grpc.stub.StreamObserver<com.google.chat.v1.Membership> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getUpdateMembershipMethod(), getCallOptions()),
          request,
          responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Deletes a membership. For an example, see
     * [Remove a user or a Google Chat app from a
     * space](https://developers.google.com/workspace/chat/delete-members).
     * Supports the following types of
     * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
     * - [App
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with [administrator approval](https://support.google.com/a?p=chat-app-auth)
     * and the authorization scope:
     *     - `https://www.googleapis.com/auth/chat.app.memberships`
     * - [User
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.memberships`
     *     - `https://www.googleapis.com/auth/chat.memberships.app` (to remove
     *     the calling app from the space)
     *     - `https://www.googleapis.com/auth/chat.import` (import mode spaces
     *     only)
     *     - User authentication grants administrator privileges when an
     *     administrator account authenticates, `use_admin_access` is `true`, and
     *     the following authorization scope is used:
     *         - `https://www.googleapis.com/auth/chat.admin.memberships`
     * App authentication is not supported for the following use cases:
     * - Removing a Google Group from a space.
     * - Removing a Chat app from a space.
     * To delete memberships for space managers, the requester
     * must be a space manager. If you're using [app
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * the Chat app must be the space creator.
     * </pre>
     */
    public void deleteMembership(
        com.google.chat.v1.DeleteMembershipRequest request,
        io.grpc.stub.StreamObserver<com.google.chat.v1.Membership> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getDeleteMembershipMethod(), getCallOptions()),
          request,
          responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Creates a reaction and adds it to a message. For an example, see
     * [Add a reaction to a
     * message](https://developers.google.com/workspace/chat/create-reactions).
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following [authorization
     * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.messages.reactions.create`
     *   - `https://www.googleapis.com/auth/chat.messages.reactions`
     *   - `https://www.googleapis.com/auth/chat.messages`
     *   - `https://www.googleapis.com/auth/chat.import` (import mode spaces only)
     * </pre>
     */
    public void createReaction(
        com.google.chat.v1.CreateReactionRequest request,
        io.grpc.stub.StreamObserver<com.google.chat.v1.Reaction> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getCreateReactionMethod(), getCallOptions()),
          request,
          responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Lists reactions to a message. For an example, see
     * [List reactions for a
     * message](https://developers.google.com/workspace/chat/list-reactions).
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following [authorization
     * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.messages.reactions.readonly`
     *   - `https://www.googleapis.com/auth/chat.messages.reactions`
     *   - `https://www.googleapis.com/auth/chat.messages.readonly`
     *   - `https://www.googleapis.com/auth/chat.messages`
     * </pre>
     */
    public void listReactions(
        com.google.chat.v1.ListReactionsRequest request,
        io.grpc.stub.StreamObserver<com.google.chat.v1.ListReactionsResponse> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getListReactionsMethod(), getCallOptions()),
          request,
          responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Deletes a reaction to a message. For an example, see
     * [Delete a
     * reaction](https://developers.google.com/workspace/chat/delete-reactions).
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following [authorization
     * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.messages.reactions`
     *   - `https://www.googleapis.com/auth/chat.messages`
     *   - `https://www.googleapis.com/auth/chat.import` (import mode spaces only)
     * </pre>
     */
    public void deleteReaction(
        com.google.chat.v1.DeleteReactionRequest request,
        io.grpc.stub.StreamObserver<com.google.protobuf.Empty> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getDeleteReactionMethod(), getCallOptions()),
          request,
          responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Lists message pins in a space. Users can pin important messages in spaces
     * for easy access. For more information, see [Pin or unpin a conversation in
     * Google Chat](https://support.google.com/chat/answer/15622437).
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following [authorization
     * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.spaces.pins.readonly`
     *   - `https://www.googleapis.com/auth/chat.spaces.pins`
     *   - `https://www.googleapis.com/auth/chat.spaces.readonly`
     *   - `https://www.googleapis.com/auth/chat.spaces`
     * </pre>
     */
    public void listMessagePins(
        com.google.chat.v1.ListMessagePinsRequest request,
        io.grpc.stub.StreamObserver<com.google.chat.v1.ListMessagePinsResponse> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getListMessagePinsMethod(), getCallOptions()),
          request,
          responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Creates a message pin.
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following [authorization
     * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.spaces.pins`
     *   - `https://www.googleapis.com/auth/chat.spaces`
     * </pre>
     */
    public void createMessagePin(
        com.google.chat.v1.CreateMessagePinRequest request,
        io.grpc.stub.StreamObserver<com.google.chat.v1.MessagePin> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getCreateMessagePinMethod(), getCallOptions()),
          request,
          responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Deletes a message pin.
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following [authorization
     * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.spaces.pins`
     *   - `https://www.googleapis.com/auth/chat.spaces`
     * </pre>
     */
    public void deleteMessagePin(
        com.google.chat.v1.DeleteMessagePinRequest request,
        io.grpc.stub.StreamObserver<com.google.protobuf.Empty> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getDeleteMessagePinMethod(), getCallOptions()),
          request,
          responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Creates a custom emoji.
     * Custom emojis are only available for Google Workspace accounts, and the
     * administrator must turn custom emojis on for the organization. For more
     * information, see [Learn about custom emojis in Google
     * Chat](https://support.google.com/chat/answer/12800149) and
     * [Manage custom emoji
     * permissions](https://support.google.com/a/answer/12850085).
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with the [authorization
     * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.customemojis`
     * </pre>
     */
    public void createCustomEmoji(
        com.google.chat.v1.CreateCustomEmojiRequest request,
        io.grpc.stub.StreamObserver<com.google.chat.v1.CustomEmoji> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getCreateCustomEmojiMethod(), getCallOptions()),
          request,
          responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Returns details about a custom emoji.
     * Custom emojis are only available for Google Workspace accounts, and the
     * administrator must turn custom emojis on for the organization. For more
     * information, see [Learn about custom emojis in Google
     * Chat](https://support.google.com/chat/answer/12800149) and
     * [Manage custom emoji
     * permissions](https://support.google.com/a/answer/12850085).
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following [authorization
     * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.customemojis.readonly`
     *   - `https://www.googleapis.com/auth/chat.customemojis`
     * </pre>
     */
    public void getCustomEmoji(
        com.google.chat.v1.GetCustomEmojiRequest request,
        io.grpc.stub.StreamObserver<com.google.chat.v1.CustomEmoji> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getGetCustomEmojiMethod(), getCallOptions()),
          request,
          responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Lists custom emojis visible to the authenticated user.
     * Custom emojis are only available for Google Workspace accounts, and the
     * administrator must turn custom emojis on for the organization. For more
     * information, see [Learn about custom emojis in Google
     * Chat](https://support.google.com/chat/answer/12800149) and
     * [Manage custom emoji
     * permissions](https://support.google.com/a/answer/12850085).
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following [authorization
     * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.customemojis.readonly`
     *   - `https://www.googleapis.com/auth/chat.customemojis`
     * </pre>
     */
    public void listCustomEmojis(
        com.google.chat.v1.ListCustomEmojisRequest request,
        io.grpc.stub.StreamObserver<com.google.chat.v1.ListCustomEmojisResponse> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getListCustomEmojisMethod(), getCallOptions()),
          request,
          responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Deletes a custom emoji. By default, users can only delete custom emoji they
     * created. [Emoji managers](https://support.google.com/a/answer/12850085)
     * assigned by the administrator can delete any custom emoji in the
     * organization. See [Learn about custom emojis in Google
     * Chat](https://support.google.com/chat/answer/12800149).
     * Custom emojis are only available for Google Workspace accounts, and the
     * administrator must turn custom emojis on for the organization. For more
     * information, see [Learn about custom emojis in Google
     * Chat](https://support.google.com/chat/answer/12800149) and
     * [Manage custom emoji
     * permissions](https://support.google.com/a/answer/12850085).
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with the [authorization
     * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.customemojis`
     * </pre>
     */
    public void deleteCustomEmoji(
        com.google.chat.v1.DeleteCustomEmojiRequest request,
        io.grpc.stub.StreamObserver<com.google.protobuf.Empty> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getDeleteCustomEmojiMethod(), getCallOptions()),
          request,
          responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Returns details about a user's read state within a space, used to identify
     * read and unread messages. For an example, see [Get details about a user's
     * space read
     * state](https://developers.google.com/workspace/chat/get-space-read-state).
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following [authorization
     * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.users.readstate.readonly`
     *   - `https://www.googleapis.com/auth/chat.users.readstate`
     * </pre>
     */
    public void getSpaceReadState(
        com.google.chat.v1.GetSpaceReadStateRequest request,
        io.grpc.stub.StreamObserver<com.google.chat.v1.SpaceReadState> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getGetSpaceReadStateMethod(), getCallOptions()),
          request,
          responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Updates a user's read state within a space, used to identify read and
     * unread messages. For an example, see [Update a user's space read
     * state](https://developers.google.com/workspace/chat/update-space-read-state).
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with the [authorization
     * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.users.readstate`
     * </pre>
     */
    public void updateSpaceReadState(
        com.google.chat.v1.UpdateSpaceReadStateRequest request,
        io.grpc.stub.StreamObserver<com.google.chat.v1.SpaceReadState> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getUpdateSpaceReadStateMethod(), getCallOptions()),
          request,
          responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Updates a user's read state within a thread, used to identify read and
     * unread messages. For an example, see [Update a user's thread read
     * state](https://developers.google.com/workspace/chat/update-thread-read-state).
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with the [authorization
     * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.users.readstate`
     * </pre>
     */
    public void updateThreadReadState(
        com.google.chat.v1.UpdateThreadReadStateRequest request,
        io.grpc.stub.StreamObserver<com.google.chat.v1.ThreadReadState> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getUpdateThreadReadStateMethod(), getCallOptions()),
          request,
          responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Returns details about a user's read state within a thread, used to identify
     * read and unread messages. For an example, see [Get details about a user's
     * thread read
     * state](https://developers.google.com/workspace/chat/get-thread-read-state).
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following [authorization
     * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.users.readstate.readonly`
     *   - `https://www.googleapis.com/auth/chat.users.readstate`
     * </pre>
     */
    public void getThreadReadState(
        com.google.chat.v1.GetThreadReadStateRequest request,
        io.grpc.stub.StreamObserver<com.google.chat.v1.ThreadReadState> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getGetThreadReadStateMethod(), getCallOptions()),
          request,
          responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Gets details about a thread in a 1:1 App DM space.
     * Supports the following types of
     * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
     * - [App
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with the authorization scope:
     *     - `https://www.googleapis.com/auth/chat.bot`
     * Only supported in 1:1 App DM spaces. Calls in other space types or using
     * user authentication will return an error.
     * </pre>
     */
    public void getThread(
        com.google.chat.v1.GetThreadRequest request,
        io.grpc.stub.StreamObserver<com.google.chat.v1.Thread> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getGetThreadMethod(), getCallOptions()), request, responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Updates a thread in a 1:1 App DM space.
     * Supports the following types of
     * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
     * - [App
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with the authorization scope:
     *     - `https://www.googleapis.com/auth/chat.bot`
     * Only supported in 1:1 App DM spaces. Calls in other space types or using
     * user authentication will return an error.
     * </pre>
     */
    public void updateThread(
        com.google.chat.v1.UpdateThreadRequest request,
        io.grpc.stub.StreamObserver<com.google.chat.v1.Thread> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getUpdateThreadMethod(), getCallOptions()),
          request,
          responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Lists threads in a 1:1 App DM space.
     * Supports the following types of
     * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
     * - [App
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with the authorization scope:
     *     - `https://www.googleapis.com/auth/chat.bot`
     * Only supported in 1:1 App DM spaces. Calls in other space types or using
     * user authentication will return an error.
     * </pre>
     */
    public void listThreads(
        com.google.chat.v1.ListThreadsRequest request,
        io.grpc.stub.StreamObserver<com.google.chat.v1.ListThreadsResponse> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getListThreadsMethod(), getCallOptions()),
          request,
          responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Returns availability information for a human user in Google Chat. For
     * example, this can be used to check if a user is online or away, or to
     * retrieve their custom status message.
     * This method only retrieves the authenticated user's availability.
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following [authorization
     * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.users.availability.readonly`
     *   - `https://www.googleapis.com/auth/chat.users.availability`
     * </pre>
     */
    public void getAvailability(
        com.google.chat.v1.GetAvailabilityRequest request,
        io.grpc.stub.StreamObserver<com.google.chat.v1.Availability> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getGetAvailabilityMethod(), getCallOptions()),
          request,
          responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Marks user as `ACTIVE` in Google Chat.
     * Sets the user's availability state to `ACTIVE`. The `ACTIVE` state
     * lasts until the specified expiration, at which point the user's state
     * becomes `AWAY`. Note that if the user is actively using Chat, the `ACTIVE`
     * state duration may extend beyond the provided expiration.
     * This method only updates the authenticated user's availability.
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with [authorization
     * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.users.availability`
     * </pre>
     */
    public void markAsActive(
        com.google.chat.v1.MarkAsActiveRequest request,
        io.grpc.stub.StreamObserver<com.google.chat.v1.Availability> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getMarkAsActiveMethod(), getCallOptions()),
          request,
          responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Marks user as `AWAY` in Google Chat.
     * Sets the user's state to away and is not affected by the user's
     * activity.
     * This method only updates the authenticated user's availability.
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with [authorization
     * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.users.availability`
     * </pre>
     */
    public void markAsAway(
        com.google.chat.v1.MarkAsAwayRequest request,
        io.grpc.stub.StreamObserver<com.google.chat.v1.Availability> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getMarkAsAwayMethod(), getCallOptions()), request, responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Marks user as `DO_NOT_DISTURB` in Google Chat.
     * Sets a user's availability state to `DO_NOT_DISTURB` until a specified
     * expiration time.
     * When in `DO_NOT_DISTURB`, users typically won't receive notifications.
     * This method only updates the authenticated user's availability.
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with [authorization
     * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.users.availability`
     * </pre>
     */
    public void markAsDoNotDisturb(
        com.google.chat.v1.MarkAsDoNotDisturbRequest request,
        io.grpc.stub.StreamObserver<com.google.chat.v1.Availability> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getMarkAsDoNotDisturbMethod(), getCallOptions()),
          request,
          responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Updates availability information for a human user. Only the `custom_status`
     * field can be updated through this method.
     * This method only updates the authenticated user's availability.
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following [authorization
     * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.users.availability`
     * </pre>
     */
    public void updateAvailability(
        com.google.chat.v1.UpdateAvailabilityRequest request,
        io.grpc.stub.StreamObserver<com.google.chat.v1.Availability> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getUpdateAvailabilityMethod(), getCallOptions()),
          request,
          responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Returns an event from a Google Chat space. The [event
     * payload](https://developers.google.com/workspace/chat/api/reference/rest/v1/spaces.spaceEvents#SpaceEvent.FIELDS.oneof_payload)
     * contains the most recent version of the resource that changed. For example,
     * if you request an event about a new message but the message was later
     * updated, the server returns the updated `Message` resource in the event
     * payload.
     * Note: The `permissionSettings` field is not returned in the Space
     * object of the Space event data for this request.
     * Supports the following types of
     * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize)
     * with an
     * [authorization
     * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes)
     * appropriate for reading the requested data:
     * - [App
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with [administrator
     * approval](https://support.google.com/a?p=chat-app-auth)
     * with one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.app.spaces`
     *     - `https://www.googleapis.com/auth/chat.app.spaces.readonly`
     *     - `https://www.googleapis.com/auth/chat.app.messages.readonly`
     *     - `https://www.googleapis.com/auth/chat.app.memberships`
     *     - `https://www.googleapis.com/auth/chat.app.memberships.readonly`
     * - [User
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.spaces.readonly`
     *     - `https://www.googleapis.com/auth/chat.spaces`
     *     - `https://www.googleapis.com/auth/chat.messages.readonly`
     *     - `https://www.googleapis.com/auth/chat.messages`
     *     - `https://www.googleapis.com/auth/chat.messages.reactions.readonly`
     *     - `https://www.googleapis.com/auth/chat.messages.reactions`
     *     - `https://www.googleapis.com/auth/chat.memberships.readonly`
     *     - `https://www.googleapis.com/auth/chat.memberships`
     * To get an event, the authenticated caller must be a member of the space.
     * For an example, see [Get details about an
     * event from a Google Chat
     * space](https://developers.google.com/workspace/chat/get-space-event).
     * </pre>
     */
    public void getSpaceEvent(
        com.google.chat.v1.GetSpaceEventRequest request,
        io.grpc.stub.StreamObserver<com.google.chat.v1.SpaceEvent> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getGetSpaceEventMethod(), getCallOptions()),
          request,
          responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Lists events from a Google Chat space. For each event, the
     * [payload](https://developers.google.com/workspace/chat/api/reference/rest/v1/spaces.spaceEvents#SpaceEvent.FIELDS.oneof_payload)
     * contains the most recent version of the Chat resource. For example, if you
     * list events about new space members, the server returns `Membership`
     * resources that contain the latest membership details. If new members were
     * removed during the requested period, the event payload contains an empty
     * `Membership` resource.
     * Supports the following types of
     * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize)
     * with an
     * [authorization
     * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes)
     * appropriate for reading the requested data:
     * - [App
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with [administrator
     * approval](https://support.google.com/a?p=chat-app-auth)
     * with one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.app.spaces`
     *     - `https://www.googleapis.com/auth/chat.app.spaces.readonly`
     *     - `https://www.googleapis.com/auth/chat.app.messages.readonly`
     *     - `https://www.googleapis.com/auth/chat.app.memberships`
     *     - `https://www.googleapis.com/auth/chat.app.memberships.readonly`
     * - [User
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.spaces.readonly`
     *     - `https://www.googleapis.com/auth/chat.spaces`
     *     - `https://www.googleapis.com/auth/chat.messages.readonly`
     *     - `https://www.googleapis.com/auth/chat.messages`
     *     - `https://www.googleapis.com/auth/chat.messages.reactions.readonly`
     *     - `https://www.googleapis.com/auth/chat.messages.reactions`
     *     - `https://www.googleapis.com/auth/chat.memberships.readonly`
     *     - `https://www.googleapis.com/auth/chat.memberships`
     * To list events, the authenticated caller must be a member of the space.
     * For an example, see [List events from a Google Chat
     * space](https://developers.google.com/workspace/chat/list-space-events).
     * </pre>
     */
    public void listSpaceEvents(
        com.google.chat.v1.ListSpaceEventsRequest request,
        io.grpc.stub.StreamObserver<com.google.chat.v1.ListSpaceEventsResponse> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getListSpaceEventsMethod(), getCallOptions()),
          request,
          responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Gets the space notification setting. For an example, see [Get the
     * caller's space notification
     * setting](https://developers.google.com/workspace/chat/get-space-notification-setting).
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with the [authorization
     * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.users.spacesettings`
     * </pre>
     */
    public void getSpaceNotificationSetting(
        com.google.chat.v1.GetSpaceNotificationSettingRequest request,
        io.grpc.stub.StreamObserver<com.google.chat.v1.SpaceNotificationSetting> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getGetSpaceNotificationSettingMethod(), getCallOptions()),
          request,
          responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Updates the space notification setting. For an example, see [Update
     * the caller's space notification
     * setting](https://developers.google.com/workspace/chat/update-space-notification-setting).
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with the [authorization
     * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.users.spacesettings`
     * </pre>
     */
    public void updateSpaceNotificationSetting(
        com.google.chat.v1.UpdateSpaceNotificationSettingRequest request,
        io.grpc.stub.StreamObserver<com.google.chat.v1.SpaceNotificationSetting> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getUpdateSpaceNotificationSettingMethod(), getCallOptions()),
          request,
          responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Creates a section in Google Chat. Sections help users group conversations
     * and customize the list of spaces displayed in Chat navigation panel. Only
     * sections of type `CUSTOM_SECTION` can be created. For details, see [Create
     * and organize sections in Google
     * Chat](https://support.google.com/chat/answer/16059854).
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with the [authorization
     * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.users.sections`
     * </pre>
     */
    public void createSection(
        com.google.chat.v1.CreateSectionRequest request,
        io.grpc.stub.StreamObserver<com.google.chat.v1.Section> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getCreateSectionMethod(), getCallOptions()),
          request,
          responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Deletes a section of type `CUSTOM_SECTION`.
     * If the section contains items, such as spaces, the items are moved to
     * Google Chat's default sections and are not deleted.
     * For details, see [Create and organize sections in Google
     * Chat](https://support.google.com/chat/answer/16059854).
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with the [authorization
     * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.users.sections`
     * </pre>
     */
    public void deleteSection(
        com.google.chat.v1.DeleteSectionRequest request,
        io.grpc.stub.StreamObserver<com.google.protobuf.Empty> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getDeleteSectionMethod(), getCallOptions()),
          request,
          responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Updates a section. Only sections of type `CUSTOM_SECTION` can be updated.
     * For details, see [Create and organize sections in Google
     * Chat](https://support.google.com/chat/answer/16059854).
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with the [authorization
     * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.users.sections`
     * </pre>
     */
    public void updateSection(
        com.google.chat.v1.UpdateSectionRequest request,
        io.grpc.stub.StreamObserver<com.google.chat.v1.Section> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getUpdateSectionMethod(), getCallOptions()),
          request,
          responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Lists sections available to the Chat user. Sections help users group their
     * conversations and customize the list of spaces displayed in Chat
     * navigation panel. For details, see [Create and organize sections in Google
     * Chat](https://support.google.com/chat/answer/16059854).
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with the [authorization
     * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.users.sections`
     *   - `https://www.googleapis.com/auth/chat.users.sections.readonly`
     * </pre>
     */
    public void listSections(
        com.google.chat.v1.ListSectionsRequest request,
        io.grpc.stub.StreamObserver<com.google.chat.v1.ListSectionsResponse> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getListSectionsMethod(), getCallOptions()),
          request,
          responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Changes the sort order of a section. For details, see [Create and organize
     * sections in Google Chat](https://support.google.com/chat/answer/16059854).
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with the [authorization
     * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.users.sections`
     * </pre>
     */
    public void positionSection(
        com.google.chat.v1.PositionSectionRequest request,
        io.grpc.stub.StreamObserver<com.google.chat.v1.PositionSectionResponse> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getPositionSectionMethod(), getCallOptions()),
          request,
          responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Lists items in a section.
     * Only spaces can be section items. For details, see [Create and organize
     * sections in Google Chat](https://support.google.com/chat/answer/16059854).
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with the [authorization
     * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.users.sections`
     *   - `https://www.googleapis.com/auth/chat.users.sections.readonly`
     * </pre>
     */
    public void listSectionItems(
        com.google.chat.v1.ListSectionItemsRequest request,
        io.grpc.stub.StreamObserver<com.google.chat.v1.ListSectionItemsResponse> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getListSectionItemsMethod(), getCallOptions()),
          request,
          responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Moves an item from one section to another. For example, if a section
     * contains spaces, this method can be used to move a space to a different
     * section. For details, see [Create and organize sections in Google
     * Chat](https://support.google.com/chat/answer/16059854).
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with the [authorization
     * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.users.sections`
     * </pre>
     */
    public void moveSectionItem(
        com.google.chat.v1.MoveSectionItemRequest request,
        io.grpc.stub.StreamObserver<com.google.chat.v1.MoveSectionItemResponse> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getMoveSectionItemMethod(), getCallOptions()),
          request,
          responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Replaces the cards included in a message.
     * A Chat app can only replace cards on a human-created message if the message
     * already contains cards, and the cards were created by the app.
     * If the app replaces the cards with an empty list, the cards are removed.
     * After removing the cards, the app cannot add cards back to the message.
     * Requires [app
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with the [authorization
     * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.bot`
     * </pre>
     */
    public void replaceMessageCards(
        com.google.chat.v1.ReplaceMessageCardsRequest request,
        io.grpc.stub.StreamObserver<com.google.chat.v1.ReplaceMessageCardsResponse>
            responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getReplaceMessageCardsMethod(), getCallOptions()),
          request,
          responseObserver);
    }
  }

  /**
   * A stub to allow clients to do synchronous rpc calls to service ChatService.
   *
   * <pre>
   * Enables developers to build Chat apps and
   * integrations on Google Chat Platform.
   * </pre>
   */
  public static final class ChatServiceBlockingV2Stub
      extends io.grpc.stub.AbstractBlockingStub<ChatServiceBlockingV2Stub> {
    private ChatServiceBlockingV2Stub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected ChatServiceBlockingV2Stub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new ChatServiceBlockingV2Stub(channel, callOptions);
    }

    /**
     *
     *
     * <pre>
     * Creates a message in a Google Chat space. For an example, see [Send a
     * message](https://developers.google.com/workspace/chat/create-messages).
     * Supports the following types of
     * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
     * - [App
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with the authorization scope:
     *     - `https://www.googleapis.com/auth/chat.bot`
     * - [User
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.messages.create`
     *     - `https://www.googleapis.com/auth/chat.messages`
     *     - `https://www.googleapis.com/auth/chat.import` (import mode spaces
     *     only)
     * Chat attributes the message sender differently depending on the type of
     * authentication that you use in your request.
     * The following image shows how Chat attributes a message when you use app
     * authentication. Chat displays the Chat app as the message
     * sender. The content of the message can contain text (`text`), cards
     * (`cardsV2`), and accessory widgets (`accessoryWidgets`).
     * ![Message sent with app
     * authentication](https://developers.google.com/workspace/chat/images/message-app-auth.svg)
     * The following image shows how Chat attributes a message when you use user
     * authentication. Chat displays the user as the message sender and attributes
     * the Chat app to the message by displaying its name. The content of message
     * can only contain text (`text`).
     * ![Message sent with user
     * authentication](https://developers.google.com/workspace/chat/images/message-user-auth.svg)
     * The maximum message size, including the message contents, is 32,000 bytes.
     * For
     * [webhook](https://developers.google.com/workspace/chat/quickstart/webhooks)
     * requests, the response doesn't contain the full message. The response only
     * populates the `name` and `thread.name` fields in addition to the
     * information that was in the request.
     * </pre>
     */
    public com.google.chat.v1.Message createMessage(com.google.chat.v1.CreateMessageRequest request)
        throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getCreateMessageMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Lists messages in a space that the caller is a member of, including
     * messages from blocked members and spaces. System messages, like those
     * announcing new space members, aren't included. If you list messages from a
     * space with no messages, the response is an empty object. When using a
     * REST/HTTP interface, the response contains an empty JSON object, `{}`.
     * For an example, see
     * [List
     * messages](https://developers.google.com/workspace/chat/api/guides/v1/messages/list).
     * Supports the following types of
     * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
     * - [App
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with [administrator
     * approval](https://support.google.com/a?p=chat-app-auth)
     * with the authorization scope:
     *     - `https://www.googleapis.com/auth/chat.app.messages.readonly`. When
     *     using this authentication scope, this method only returns public
     *     messages in a space. It doesn't include private messages.
     * - [User
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.messages.readonly`
     *     - `https://www.googleapis.com/auth/chat.messages`
     *     - `https://www.googleapis.com/auth/chat.import` (import mode spaces
     *     only)
     * </pre>
     */
    public com.google.chat.v1.ListMessagesResponse listMessages(
        com.google.chat.v1.ListMessagesRequest request) throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getListMessagesMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Lists memberships in a space. For an example, see [List users and Google
     * Chat apps in a
     * space](https://developers.google.com/workspace/chat/list-members). Listing
     * memberships with [app
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * lists memberships in spaces that the Chat app has
     * access to, but excludes Chat app memberships,
     * including its own. Listing memberships with
     * [User
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * lists memberships in spaces that the authenticated user has access to.
     * Supports the following types of
     * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
     * - [App
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.bot`
     *     - `https://www.googleapis.com/auth/chat.app.memberships` (requires
     *     [administrator approval](https://support.google.com/a?p=chat-app-auth))
     * - [User
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.memberships.readonly`
     *     - `https://www.googleapis.com/auth/chat.memberships`
     *     - `https://www.googleapis.com/auth/chat.import` (import mode spaces
     *     only)
     *     - User authentication grants administrator privileges when an
     *     administrator account authenticates, `use_admin_access` is `true`, and
     *     one of the following authorization scopes is used:
     *         - `https://www.googleapis.com/auth/chat.admin.memberships.readonly`
     *         - `https://www.googleapis.com/auth/chat.admin.memberships`
     * </pre>
     */
    public com.google.chat.v1.ListMembershipsResponse listMemberships(
        com.google.chat.v1.ListMembershipsRequest request) throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getListMembershipsMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Returns details about a membership. For an example, see
     * [Get details about a user's or Google Chat app's
     * membership](https://developers.google.com/workspace/chat/get-members).
     * Supports the following types of
     * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
     * - [App
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.bot`
     *     - `https://www.googleapis.com/auth/chat.app.memberships` (requires
     *     [administrator approval](https://support.google.com/a?p=chat-app-auth))
     * - [User
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.memberships.readonly`
     *     - `https://www.googleapis.com/auth/chat.memberships`
     *     - User authentication grants administrator privileges when an
     *     administrator account authenticates, `use_admin_access` is `true`, and
     *     one of the following authorization scopes is used:
     *         - `https://www.googleapis.com/auth/chat.admin.memberships.readonly`
     *         - `https://www.googleapis.com/auth/chat.admin.memberships`
     * </pre>
     */
    public com.google.chat.v1.Membership getMembership(
        com.google.chat.v1.GetMembershipRequest request) throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getGetMembershipMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Returns details about a message.
     * For an example, see [Get details about a
     * message](https://developers.google.com/workspace/chat/get-messages).
     * Supports the following types of
     * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
     * - [App
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.bot`: When using this
     *     authorization scope, this method returns details about a message the
     *     Chat app has access to, like direct messages and [slash
     *     commands](https://developers.google.com/workspace/chat/slash-commands)
     *     that invoke the Chat app.
     *     - `https://www.googleapis.com/auth/chat.app.messages.readonly`
     *     with [administrator
     *     approval](https://support.google.com/a?p=chat-app-auth).
     *     When using this authentication scope,
     *     this method returns details about a public message in a space.
     * - [User
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.messages.readonly`
     *     - `https://www.googleapis.com/auth/chat.messages`
     * Note: Might return a message from a blocked member or space.
     * </pre>
     */
    public com.google.chat.v1.Message getMessage(com.google.chat.v1.GetMessageRequest request)
        throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getGetMessageMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Updates a message. There's a difference between the `patch` and `update`
     * methods. The `patch`
     * method uses a `patch` request while the `update` method uses a `put`
     * request. We recommend using the `patch` method. For an example, see
     * [Update a
     * message](https://developers.google.com/workspace/chat/update-messages).
     * Supports the following types of
     * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
     * - [App
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with the authorization scope:
     *     - `https://www.googleapis.com/auth/chat.bot`
     * - [User
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.messages`
     *     - `https://www.googleapis.com/auth/chat.import` (import mode spaces
     *     only)
     * When using app authentication, requests can only update messages
     * created by the calling Chat app.
     * </pre>
     */
    public com.google.chat.v1.Message updateMessage(com.google.chat.v1.UpdateMessageRequest request)
        throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getUpdateMessageMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Deletes a message.
     * For an example, see [Delete a
     * message](https://developers.google.com/workspace/chat/delete-messages).
     * Supports the following types of
     * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
     * - [App
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with the authorization scope:
     *     - `https://www.googleapis.com/auth/chat.bot`
     * - [User
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.messages`
     *     - `https://www.googleapis.com/auth/chat.import` (import mode spaces
     *     only)
     * When using app authentication, requests can only delete messages
     * created by the calling Chat app.
     * </pre>
     */
    public com.google.protobuf.Empty deleteMessage(com.google.chat.v1.DeleteMessageRequest request)
        throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getDeleteMessageMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Searches for messages in Google Chat that the calling user has access to.
     * Returns a list of messages matching the search criteria.
     * To search across all spaces the user has access to, set `parent` to
     * `spaces/-`. Using any other value for `parent` results in an
     * `INVALID_ARGUMENT` error. The returned messages have their `name` field
     * populated with the full resource name, which includes the specific `space`
     * in which the message resides.
     * This API doesn't return all message types. The types of messages listed
     * below aren't included in the response. Use
     * [ListMessages][google.chat.v1.ChatService.ListMessages] to list all
     * messages.
     * - Private Messages that are visible to the authenticated user.
     * - Messages posted by Chat apps in spaces or group chats.
     * - Messages in a Chat app DM.
     * - Messages from blocked users.
     * - Messages in spaces that the caller has muted.
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following [authorization
     * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.messages.readonly`
     *   - `https://www.googleapis.com/auth/chat.messages`
     * </pre>
     */
    public com.google.chat.v1.SearchMessagesResponse searchMessages(
        com.google.chat.v1.SearchMessagesRequest request) throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getSearchMessagesMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Initiates a new stream message in a Google Chat space.
     * Requires [app
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with the authorization scope:
     *   - `https://www.googleapis.com/auth/chat.bot`
     * </pre>
     */
    public com.google.chat.v1.StreamMessage createStreamMessage(
        com.google.chat.v1.CreateStreamMessageRequest request) throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getCreateStreamMessageMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Appends content chunks to an existing stream message in a Google Chat
     * space.
     * Requires [app
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with the authorization scope:
     *   - `https://www.googleapis.com/auth/chat.bot`
     * </pre>
     */
    public com.google.chat.v1.StreamMessage appendStreamMessageContent(
        com.google.chat.v1.AppendStreamMessageContentRequest request)
        throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getAppendStreamMessageContentMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Updates fields in an active stream message in a Google Chat space.
     * Requires [app
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with the authorization scope:
     *   - `https://www.googleapis.com/auth/chat.bot`
     * </pre>
     */
    public com.google.chat.v1.StreamMessage updateStreamMessage(
        com.google.chat.v1.UpdateStreamMessageRequest request) throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getUpdateStreamMessageMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Commits an active stream message into a finalized message in a Google Chat
     * space.
     * Requires [app
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with the authorization scope:
     *   - `https://www.googleapis.com/auth/chat.bot`
     * </pre>
     */
    public com.google.chat.v1.CommitStreamMessageResponse commitStreamMessage(
        com.google.chat.v1.CommitStreamMessageRequest request) throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getCommitStreamMessageMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Deletes an active stream message in a Google Chat space.
     * Requires [app
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with the authorization scope:
     *   - `https://www.googleapis.com/auth/chat.bot`
     * </pre>
     */
    public com.google.protobuf.Empty deleteStreamMessage(
        com.google.chat.v1.DeleteStreamMessageRequest request) throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getDeleteStreamMessageMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Gets the metadata of a message attachment. The attachment data is fetched
     * using the [media
     * API](https://developers.google.com/workspace/chat/api/reference/rest/v1/media/download).
     * For an example, see
     * [Get metadata about a message
     * attachment](https://developers.google.com/workspace/chat/get-media-attachments).
     * Requires [app
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with the [authorization
     * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.bot`
     * </pre>
     */
    public com.google.chat.v1.Attachment getAttachment(
        com.google.chat.v1.GetAttachmentRequest request) throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getGetAttachmentMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Uploads an attachment. For an example, see
     * [Upload media as a file
     * attachment](https://developers.google.com/workspace/chat/upload-media-attachments).
     * Supports the following types of
     * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
     * - [App
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with the authorization scope:
     *     - `https://www.googleapis.com/auth/chat.bot`
     * - [User
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.messages.create`
     *     - `https://www.googleapis.com/auth/chat.messages`
     *     - `https://www.googleapis.com/auth/chat.import` (import mode spaces
     *     only)
     * App authentication is only supported for private apps, which are Chat apps
     * that aren't published publicly to the Google Workspace Marketplace and are
     * only available to a single Google Workspace organization. Private apps can
     * only upload attachments to spaces and direct messages that belong to that
     * organization and don't allow external users.
     * You can upload attachments up to 200 MB. Certain file types aren't
     * supported. For details, see [File types blocked by Google
     * Chat](https://support.google.com/chat/answer/7651457?&amp;co=GENIE.Platform%3DDesktop#File%20types%20blocked%20in%20Google%20Chat).
     * </pre>
     */
    public com.google.chat.v1.UploadAttachmentResponse uploadAttachment(
        com.google.chat.v1.UploadAttachmentRequest request) throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getUploadAttachmentMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Lists spaces the caller is a member of. Group chats and DMs aren't listed
     * until the first message is sent. For an example, see
     * [List
     * spaces](https://developers.google.com/workspace/chat/list-spaces).
     * Supports the following types of
     * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
     * - [App
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with the authorization scope:
     *     - `https://www.googleapis.com/auth/chat.bot`
     * - [User
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.spaces.readonly`
     *     - `https://www.googleapis.com/auth/chat.spaces`
     * To list all named spaces by Google Workspace organization, use the
     * [`spaces.search()`](https://developers.google.com/workspace/chat/api/reference/rest/v1/spaces/search)
     * method using Workspace administrator privileges instead.
     * </pre>
     */
    public com.google.chat.v1.ListSpacesResponse listSpaces(
        com.google.chat.v1.ListSpacesRequest request) throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getListSpacesMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Returns a list of spaces in a Google Workspace organization. For an
     * example, see [Search for and manage
     * spaces](https://developers.google.com/workspace/chat/search-manage-admin).
     * When `use_admin_access` is set to `false`, the results are limited to
     * spaces where the calling user is a joined member. To search with
     * administrator privileges, set `use_admin_access` to `true`.
     * Supports the following types of
     * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
     * - [User
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.spaces.readonly`
     *     - `https://www.googleapis.com/auth/chat.spaces`
     * - [User
     * authentication with administrator
     * privileges](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user#admin-privileges)
     * and one of the following [authorization
     * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *     - `https://www.googleapis.com/auth/chat.admin.spaces.readonly`
     *     - `https://www.googleapis.com/auth/chat.admin.spaces`
     * </pre>
     */
    public com.google.chat.v1.SearchSpacesResponse searchSpaces(
        com.google.chat.v1.SearchSpacesRequest request) throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getSearchSpacesMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Returns details about a space. For an example, see
     * [Get details about a
     * space](https://developers.google.com/workspace/chat/get-spaces).
     * Supports the following types of
     * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
     * - [App
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.bot`
     *     - `https://www.googleapis.com/auth/chat.app.spaces` with [administrator
     *     approval](https://support.google.com/a?p=chat-app-auth)
     * - [User
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.spaces.readonly`
     *     - `https://www.googleapis.com/auth/chat.spaces`
     *     - User authentication grants administrator privileges when an
     *     administrator account authenticates, `use_admin_access` is `true`, and
     *     one of the following authorization scopes is used:
     *         - `https://www.googleapis.com/auth/chat.admin.spaces.readonly`
     *         - `https://www.googleapis.com/auth/chat.admin.spaces`
     * App authentication has the following limitations:
     * - `space.access_settings` is only populated when using the
     * `chat.app.spaces` scope.
     * - `space.predefind_permission_settings` and `space.permission_settings` are
     * only populated when using the `chat.app.spaces` scope, and only for
     * spaces the app created.
     * </pre>
     */
    public com.google.chat.v1.Space getSpace(com.google.chat.v1.GetSpaceRequest request)
        throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getGetSpaceMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Creates a space. Can be used to create a named space, or a
     * group chat in `Import mode`. For an example, see [Create a
     * space](https://developers.google.com/workspace/chat/create-spaces).
     * Supports the following types of
     * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
     * - [App
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with [administrator approval](https://support.google.com/a?p=chat-app-auth)
     * and one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.app.spaces.create`
     *     - `https://www.googleapis.com/auth/chat.app.spaces`
     * - [User
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.spaces.create`
     *     - `https://www.googleapis.com/auth/chat.spaces`
     *     - `https://www.googleapis.com/auth/chat.import` (import mode spaces
     *     only)
     * When authenticating as an app, the `space.customer` field must be set in
     * the request.
     * When authenticating as an app, the Chat app is added as a member of the
     * space. However, unlike human authentication, the Chat app is not added as a
     * space manager. By default, the Chat app can be removed from the space by
     * all space members. To allow only space managers to remove the app from a
     * space, set `space.permission_settings.manage_apps` to `managers_allowed`.
     * Space membership upon creation depends on whether the space is created in
     * `Import mode`:
     * * **Import mode:** No members are created.
     * * **All other modes:**  The calling user is added as a member. This is:
     *     * The app itself when using app authentication.
     *     * The human user when using user authentication.
     *  If you receive the error message `ALREADY_EXISTS` when creating
     *  a space, try a different `displayName`. An existing space within
     *  the Google Workspace organization might already use this display name.
     * </pre>
     */
    public com.google.chat.v1.Space createSpace(com.google.chat.v1.CreateSpaceRequest request)
        throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getCreateSpaceMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Creates a space and adds specified users to it. The calling user is
     * automatically added to the space, and shouldn't be specified as a
     * membership in the request. For an example, see
     * [Set up a space with initial
     * members](https://developers.google.com/workspace/chat/set-up-spaces).
     * To specify the human members to add, add memberships with the appropriate
     * `membership.member.name`. To add a human user, use `users/{user}`, where
     * `{user}` can be the email address for the user. For users in the same
     * Workspace organization `{user}` can also be the `id` for the person from
     * the People API, or the `id` for the user in the Directory API. For example,
     * if the People API Person profile ID for `user&#64;example.com` is `123456789`,
     * you can add the user to the space by setting the `membership.member.name`
     * to `users/user&#64;example.com` or `users/123456789`.
     * To specify the Google groups to add, add memberships with the
     * appropriate `membership.group_member.name`. To add or invite a Google
     * group, use `groups/{group}`, where `{group}` is the `id` for the group from
     * the Cloud Identity Groups API. For example, you can use [Cloud Identity
     * Groups lookup
     * API](https://cloud.google.com/identity/docs/reference/rest/v1/groups/lookup)
     * to retrieve the ID `123456789` for group email `group&#64;example.com`, then
     * you can add the group to the space by setting the
     * `membership.group_member.name` to `groups/123456789`. Group email is not
     * supported, and Google groups can only be added as members in named spaces.
     * For a named space or group chat, if the caller blocks, or is blocked
     * by some members, or doesn't have permission to add some members, then
     * those members aren't added to the created space.
     * To create a direct message (DM) between the calling user and another human
     * user, specify exactly one membership to represent the human user. If
     * one user blocks the other, the request fails and the DM isn't created.
     * To create a DM between the calling user and the calling app, set
     * `Space.singleUserBotDm` to `true` and don't specify any memberships. You
     * can only use this method to set up a DM with the calling app. To add the
     * calling app as a member of a space or an existing DM between two human
     * users, see
     * [Invite or add a user or app to a
     * space](https://developers.google.com/workspace/chat/create-members).
     * If a DM already exists between two users, even when one user blocks the
     * other at the time a request is made, then the existing DM is returned.
     * Spaces with threaded replies aren't supported. If you receive the error
     * message `ALREADY_EXISTS` when setting up a space, try a different
     * `displayName`. An existing space within the Google Workspace organization
     * might already use this display name.
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following [authorization
     * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.spaces.create`
     *   - `https://www.googleapis.com/auth/chat.spaces`
     * </pre>
     */
    public com.google.chat.v1.Space setUpSpace(com.google.chat.v1.SetUpSpaceRequest request)
        throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getSetUpSpaceMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Updates a space. For an example, see
     * [Update a
     * space](https://developers.google.com/workspace/chat/update-spaces).
     * If you're updating the `displayName` field and receive the error message
     * `ALREADY_EXISTS`, try a different display name.. An existing space within
     * the Google Workspace organization might already use this display name.
     * Supports the following types of
     * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
     * - [App
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with [administrator approval](https://support.google.com/a?p=chat-app-auth)
     * and one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.app.spaces`
     * - [User
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.spaces`
     *     - `https://www.googleapis.com/auth/chat.import` (import mode spaces
     *     only)
     *     - User authentication grants administrator privileges when an
     *     administrator account authenticates, `use_admin_access` is `true`, and
     *     the following authorization scopes is used:
     *         - `https://www.googleapis.com/auth/chat.admin.spaces`
     * App authentication has the following limitations:
     * - To update either `space.predefined_permission_settings` or
     * `space.permission_settings`, the app must be the space creator.
     * - Updating the `space.access_settings.audience` is not supported for app
     * authentication.
     * </pre>
     */
    public com.google.chat.v1.Space updateSpace(com.google.chat.v1.UpdateSpaceRequest request)
        throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getUpdateSpaceMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Deletes a named space. Always performs a cascading delete, which means
     * that the space's child resources—like messages posted in the space and
     * memberships in the space—are also deleted. For an example, see
     * [Delete a
     * space](https://developers.google.com/workspace/chat/delete-spaces).
     * Supports the following types of
     * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
     * - [App
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with [administrator
     * approval](https://support.google.com/a?p=chat-app-auth) and the
     * authorization scope:
     *     - `https://www.googleapis.com/auth/chat.app.delete` (only in
     *     spaces the app created)
     * - [User
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.delete`
     *     - `https://www.googleapis.com/auth/chat.import` (import mode spaces
     *     only)
     *     - User authentication grants administrator privileges when an
     *     administrator account authenticates, `use_admin_access` is `true`, and
     *     the following authorization scope is used:
     *         - `https://www.googleapis.com/auth/chat.admin.delete`
     * </pre>
     */
    public com.google.protobuf.Empty deleteSpace(com.google.chat.v1.DeleteSpaceRequest request)
        throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getDeleteSpaceMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Completes the
     * [import process](https://developers.google.com/workspace/chat/import-data)
     * for the specified space and makes it visible to users.
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * and domain-wide delegation with the [authorization
     * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.import`
     * For more information, see [Authorize Google
     * Chat apps to import
     * data](https://developers.google.com/workspace/chat/authorize-import).
     * </pre>
     */
    public com.google.chat.v1.CompleteImportSpaceResponse completeImportSpace(
        com.google.chat.v1.CompleteImportSpaceRequest request) throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getCompleteImportSpaceMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Returns the existing direct message with the specified user. If no direct
     * message space is found, returns a `404 NOT_FOUND` error. For an example,
     * see
     * [Find a direct message](/chat/api/guides/v1/spaces/find-direct-message).
     * With [app
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app),
     * returns the direct message space between the specified user and the calling
     * Chat app.
     * With [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user),
     * returns the direct message space between the specified user and the
     * authenticated user.
     * Supports the following types of
     * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
     * - [App
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with the authorization scope:
     *     - `https://www.googleapis.com/auth/chat.bot`
     * - [User
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.spaces.readonly`
     *     - `https://www.googleapis.com/auth/chat.spaces`
     * </pre>
     */
    public com.google.chat.v1.Space findDirectMessage(
        com.google.chat.v1.FindDirectMessageRequest request) throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getFindDirectMessageMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Returns all spaces with `spaceType == GROUP_CHAT`, whose
     * human memberships contain exactly the calling user, and the users specified
     * in `FindGroupChatsRequest.users`. Only members that have joined the
     * conversation are supported. For an example, see [Find group
     * chats](https://developers.google.com/workspace/chat/find-group-chats).
     * If the calling user blocks, or is blocked by, some users, and no spaces
     * with the entire specified set of users are found, this method returns
     * spaces that don't include the blocked or blocking users.
     * The specified set of users must contain only human (non-app) memberships.
     * A request that contains non-human users doesn't return any spaces.
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following [authorization
     * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.memberships.readonly`
     *   - `https://www.googleapis.com/auth/chat.memberships`
     * </pre>
     */
    public com.google.chat.v1.FindGroupChatsResponse findGroupChats(
        com.google.chat.v1.FindGroupChatsRequest request) throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getFindGroupChatsMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Creates a membership for the calling Chat app, a user, or a Google Group.
     * Creating memberships for other Chat apps isn't supported.
     * When creating a membership, if the specified member has their auto-accept
     * policy turned off, then they're invited, and must accept the space
     * invitation before joining. Otherwise, creating a membership adds the member
     * directly to the specified space.
     * Supports the following types of
     * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
     * - [App
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with [administrator approval](https://support.google.com/a?p=chat-app-auth)
     * and the authorization scope:
     *     - `https://www.googleapis.com/auth/chat.app.memberships`
     * - [User
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.memberships`
     *     - `https://www.googleapis.com/auth/chat.memberships.app` (to add the
     *     calling app to the space)
     *     - `https://www.googleapis.com/auth/chat.import` (import mode spaces
     *     only)
     *     - User authentication grants administrator privileges when an
     *     administrator account authenticates, `use_admin_access` is `true`, and
     *     the following authorization scope is used:
     *         - `https://www.googleapis.com/auth/chat.admin.memberships`
     * App authentication is not supported for the following use cases:
     * - Inviting users external to the Workspace organization that owns the
     * space.
     * - Adding a Google Group to a space.
     * - Adding a Chat app to a space.
     * For example usage, see:
     * - [Invite or add a user to a
     * space](https://developers.google.com/workspace/chat/create-members#create-user-membership).
     * - [Invite or add a Google Group to a
     * space](https://developers.google.com/workspace/chat/create-members#create-group-membership).
     * - [Add the Chat app to a
     * space](https://developers.google.com/workspace/chat/create-members#create-membership-calling-api).
     * </pre>
     */
    public com.google.chat.v1.Membership createMembership(
        com.google.chat.v1.CreateMembershipRequest request) throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getCreateMembershipMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Updates a membership. For an example, see [Update a user's membership in
     * a space](https://developers.google.com/workspace/chat/update-members).
     * Supports the following types of
     * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
     * - [App
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with [administrator
     * approval](https://support.google.com/a?p=chat-app-auth) and the
     * authorization scope:
     *     - `https://www.googleapis.com/auth/chat.app.memberships` (only in
     *     spaces the app created)
     * - [User
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.memberships`
     *     - `https://www.googleapis.com/auth/chat.import` (import mode spaces
     *     only)
     *     - User authentication grants administrator privileges when an
     *     administrator account authenticates, `use_admin_access` is `true`, and
     *     the following authorization scope is used:
     *         - `https://www.googleapis.com/auth/chat.admin.memberships`
     * </pre>
     */
    public com.google.chat.v1.Membership updateMembership(
        com.google.chat.v1.UpdateMembershipRequest request) throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getUpdateMembershipMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Deletes a membership. For an example, see
     * [Remove a user or a Google Chat app from a
     * space](https://developers.google.com/workspace/chat/delete-members).
     * Supports the following types of
     * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
     * - [App
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with [administrator approval](https://support.google.com/a?p=chat-app-auth)
     * and the authorization scope:
     *     - `https://www.googleapis.com/auth/chat.app.memberships`
     * - [User
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.memberships`
     *     - `https://www.googleapis.com/auth/chat.memberships.app` (to remove
     *     the calling app from the space)
     *     - `https://www.googleapis.com/auth/chat.import` (import mode spaces
     *     only)
     *     - User authentication grants administrator privileges when an
     *     administrator account authenticates, `use_admin_access` is `true`, and
     *     the following authorization scope is used:
     *         - `https://www.googleapis.com/auth/chat.admin.memberships`
     * App authentication is not supported for the following use cases:
     * - Removing a Google Group from a space.
     * - Removing a Chat app from a space.
     * To delete memberships for space managers, the requester
     * must be a space manager. If you're using [app
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * the Chat app must be the space creator.
     * </pre>
     */
    public com.google.chat.v1.Membership deleteMembership(
        com.google.chat.v1.DeleteMembershipRequest request) throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getDeleteMembershipMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Creates a reaction and adds it to a message. For an example, see
     * [Add a reaction to a
     * message](https://developers.google.com/workspace/chat/create-reactions).
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following [authorization
     * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.messages.reactions.create`
     *   - `https://www.googleapis.com/auth/chat.messages.reactions`
     *   - `https://www.googleapis.com/auth/chat.messages`
     *   - `https://www.googleapis.com/auth/chat.import` (import mode spaces only)
     * </pre>
     */
    public com.google.chat.v1.Reaction createReaction(
        com.google.chat.v1.CreateReactionRequest request) throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getCreateReactionMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Lists reactions to a message. For an example, see
     * [List reactions for a
     * message](https://developers.google.com/workspace/chat/list-reactions).
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following [authorization
     * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.messages.reactions.readonly`
     *   - `https://www.googleapis.com/auth/chat.messages.reactions`
     *   - `https://www.googleapis.com/auth/chat.messages.readonly`
     *   - `https://www.googleapis.com/auth/chat.messages`
     * </pre>
     */
    public com.google.chat.v1.ListReactionsResponse listReactions(
        com.google.chat.v1.ListReactionsRequest request) throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getListReactionsMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Deletes a reaction to a message. For an example, see
     * [Delete a
     * reaction](https://developers.google.com/workspace/chat/delete-reactions).
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following [authorization
     * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.messages.reactions`
     *   - `https://www.googleapis.com/auth/chat.messages`
     *   - `https://www.googleapis.com/auth/chat.import` (import mode spaces only)
     * </pre>
     */
    public com.google.protobuf.Empty deleteReaction(
        com.google.chat.v1.DeleteReactionRequest request) throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getDeleteReactionMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Lists message pins in a space. Users can pin important messages in spaces
     * for easy access. For more information, see [Pin or unpin a conversation in
     * Google Chat](https://support.google.com/chat/answer/15622437).
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following [authorization
     * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.spaces.pins.readonly`
     *   - `https://www.googleapis.com/auth/chat.spaces.pins`
     *   - `https://www.googleapis.com/auth/chat.spaces.readonly`
     *   - `https://www.googleapis.com/auth/chat.spaces`
     * </pre>
     */
    public com.google.chat.v1.ListMessagePinsResponse listMessagePins(
        com.google.chat.v1.ListMessagePinsRequest request) throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getListMessagePinsMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Creates a message pin.
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following [authorization
     * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.spaces.pins`
     *   - `https://www.googleapis.com/auth/chat.spaces`
     * </pre>
     */
    public com.google.chat.v1.MessagePin createMessagePin(
        com.google.chat.v1.CreateMessagePinRequest request) throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getCreateMessagePinMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Deletes a message pin.
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following [authorization
     * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.spaces.pins`
     *   - `https://www.googleapis.com/auth/chat.spaces`
     * </pre>
     */
    public com.google.protobuf.Empty deleteMessagePin(
        com.google.chat.v1.DeleteMessagePinRequest request) throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getDeleteMessagePinMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Creates a custom emoji.
     * Custom emojis are only available for Google Workspace accounts, and the
     * administrator must turn custom emojis on for the organization. For more
     * information, see [Learn about custom emojis in Google
     * Chat](https://support.google.com/chat/answer/12800149) and
     * [Manage custom emoji
     * permissions](https://support.google.com/a/answer/12850085).
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with the [authorization
     * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.customemojis`
     * </pre>
     */
    public com.google.chat.v1.CustomEmoji createCustomEmoji(
        com.google.chat.v1.CreateCustomEmojiRequest request) throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getCreateCustomEmojiMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Returns details about a custom emoji.
     * Custom emojis are only available for Google Workspace accounts, and the
     * administrator must turn custom emojis on for the organization. For more
     * information, see [Learn about custom emojis in Google
     * Chat](https://support.google.com/chat/answer/12800149) and
     * [Manage custom emoji
     * permissions](https://support.google.com/a/answer/12850085).
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following [authorization
     * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.customemojis.readonly`
     *   - `https://www.googleapis.com/auth/chat.customemojis`
     * </pre>
     */
    public com.google.chat.v1.CustomEmoji getCustomEmoji(
        com.google.chat.v1.GetCustomEmojiRequest request) throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getGetCustomEmojiMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Lists custom emojis visible to the authenticated user.
     * Custom emojis are only available for Google Workspace accounts, and the
     * administrator must turn custom emojis on for the organization. For more
     * information, see [Learn about custom emojis in Google
     * Chat](https://support.google.com/chat/answer/12800149) and
     * [Manage custom emoji
     * permissions](https://support.google.com/a/answer/12850085).
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following [authorization
     * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.customemojis.readonly`
     *   - `https://www.googleapis.com/auth/chat.customemojis`
     * </pre>
     */
    public com.google.chat.v1.ListCustomEmojisResponse listCustomEmojis(
        com.google.chat.v1.ListCustomEmojisRequest request) throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getListCustomEmojisMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Deletes a custom emoji. By default, users can only delete custom emoji they
     * created. [Emoji managers](https://support.google.com/a/answer/12850085)
     * assigned by the administrator can delete any custom emoji in the
     * organization. See [Learn about custom emojis in Google
     * Chat](https://support.google.com/chat/answer/12800149).
     * Custom emojis are only available for Google Workspace accounts, and the
     * administrator must turn custom emojis on for the organization. For more
     * information, see [Learn about custom emojis in Google
     * Chat](https://support.google.com/chat/answer/12800149) and
     * [Manage custom emoji
     * permissions](https://support.google.com/a/answer/12850085).
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with the [authorization
     * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.customemojis`
     * </pre>
     */
    public com.google.protobuf.Empty deleteCustomEmoji(
        com.google.chat.v1.DeleteCustomEmojiRequest request) throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getDeleteCustomEmojiMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Returns details about a user's read state within a space, used to identify
     * read and unread messages. For an example, see [Get details about a user's
     * space read
     * state](https://developers.google.com/workspace/chat/get-space-read-state).
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following [authorization
     * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.users.readstate.readonly`
     *   - `https://www.googleapis.com/auth/chat.users.readstate`
     * </pre>
     */
    public com.google.chat.v1.SpaceReadState getSpaceReadState(
        com.google.chat.v1.GetSpaceReadStateRequest request) throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getGetSpaceReadStateMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Updates a user's read state within a space, used to identify read and
     * unread messages. For an example, see [Update a user's space read
     * state](https://developers.google.com/workspace/chat/update-space-read-state).
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with the [authorization
     * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.users.readstate`
     * </pre>
     */
    public com.google.chat.v1.SpaceReadState updateSpaceReadState(
        com.google.chat.v1.UpdateSpaceReadStateRequest request) throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getUpdateSpaceReadStateMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Updates a user's read state within a thread, used to identify read and
     * unread messages. For an example, see [Update a user's thread read
     * state](https://developers.google.com/workspace/chat/update-thread-read-state).
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with the [authorization
     * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.users.readstate`
     * </pre>
     */
    public com.google.chat.v1.ThreadReadState updateThreadReadState(
        com.google.chat.v1.UpdateThreadReadStateRequest request) throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getUpdateThreadReadStateMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Returns details about a user's read state within a thread, used to identify
     * read and unread messages. For an example, see [Get details about a user's
     * thread read
     * state](https://developers.google.com/workspace/chat/get-thread-read-state).
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following [authorization
     * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.users.readstate.readonly`
     *   - `https://www.googleapis.com/auth/chat.users.readstate`
     * </pre>
     */
    public com.google.chat.v1.ThreadReadState getThreadReadState(
        com.google.chat.v1.GetThreadReadStateRequest request) throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getGetThreadReadStateMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Gets details about a thread in a 1:1 App DM space.
     * Supports the following types of
     * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
     * - [App
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with the authorization scope:
     *     - `https://www.googleapis.com/auth/chat.bot`
     * Only supported in 1:1 App DM spaces. Calls in other space types or using
     * user authentication will return an error.
     * </pre>
     */
    public com.google.chat.v1.Thread getThread(com.google.chat.v1.GetThreadRequest request)
        throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getGetThreadMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Updates a thread in a 1:1 App DM space.
     * Supports the following types of
     * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
     * - [App
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with the authorization scope:
     *     - `https://www.googleapis.com/auth/chat.bot`
     * Only supported in 1:1 App DM spaces. Calls in other space types or using
     * user authentication will return an error.
     * </pre>
     */
    public com.google.chat.v1.Thread updateThread(com.google.chat.v1.UpdateThreadRequest request)
        throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getUpdateThreadMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Lists threads in a 1:1 App DM space.
     * Supports the following types of
     * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
     * - [App
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with the authorization scope:
     *     - `https://www.googleapis.com/auth/chat.bot`
     * Only supported in 1:1 App DM spaces. Calls in other space types or using
     * user authentication will return an error.
     * </pre>
     */
    public com.google.chat.v1.ListThreadsResponse listThreads(
        com.google.chat.v1.ListThreadsRequest request) throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getListThreadsMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Returns availability information for a human user in Google Chat. For
     * example, this can be used to check if a user is online or away, or to
     * retrieve their custom status message.
     * This method only retrieves the authenticated user's availability.
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following [authorization
     * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.users.availability.readonly`
     *   - `https://www.googleapis.com/auth/chat.users.availability`
     * </pre>
     */
    public com.google.chat.v1.Availability getAvailability(
        com.google.chat.v1.GetAvailabilityRequest request) throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getGetAvailabilityMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Marks user as `ACTIVE` in Google Chat.
     * Sets the user's availability state to `ACTIVE`. The `ACTIVE` state
     * lasts until the specified expiration, at which point the user's state
     * becomes `AWAY`. Note that if the user is actively using Chat, the `ACTIVE`
     * state duration may extend beyond the provided expiration.
     * This method only updates the authenticated user's availability.
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with [authorization
     * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.users.availability`
     * </pre>
     */
    public com.google.chat.v1.Availability markAsActive(
        com.google.chat.v1.MarkAsActiveRequest request) throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getMarkAsActiveMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Marks user as `AWAY` in Google Chat.
     * Sets the user's state to away and is not affected by the user's
     * activity.
     * This method only updates the authenticated user's availability.
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with [authorization
     * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.users.availability`
     * </pre>
     */
    public com.google.chat.v1.Availability markAsAway(com.google.chat.v1.MarkAsAwayRequest request)
        throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getMarkAsAwayMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Marks user as `DO_NOT_DISTURB` in Google Chat.
     * Sets a user's availability state to `DO_NOT_DISTURB` until a specified
     * expiration time.
     * When in `DO_NOT_DISTURB`, users typically won't receive notifications.
     * This method only updates the authenticated user's availability.
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with [authorization
     * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.users.availability`
     * </pre>
     */
    public com.google.chat.v1.Availability markAsDoNotDisturb(
        com.google.chat.v1.MarkAsDoNotDisturbRequest request) throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getMarkAsDoNotDisturbMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Updates availability information for a human user. Only the `custom_status`
     * field can be updated through this method.
     * This method only updates the authenticated user's availability.
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following [authorization
     * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.users.availability`
     * </pre>
     */
    public com.google.chat.v1.Availability updateAvailability(
        com.google.chat.v1.UpdateAvailabilityRequest request) throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getUpdateAvailabilityMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Returns an event from a Google Chat space. The [event
     * payload](https://developers.google.com/workspace/chat/api/reference/rest/v1/spaces.spaceEvents#SpaceEvent.FIELDS.oneof_payload)
     * contains the most recent version of the resource that changed. For example,
     * if you request an event about a new message but the message was later
     * updated, the server returns the updated `Message` resource in the event
     * payload.
     * Note: The `permissionSettings` field is not returned in the Space
     * object of the Space event data for this request.
     * Supports the following types of
     * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize)
     * with an
     * [authorization
     * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes)
     * appropriate for reading the requested data:
     * - [App
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with [administrator
     * approval](https://support.google.com/a?p=chat-app-auth)
     * with one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.app.spaces`
     *     - `https://www.googleapis.com/auth/chat.app.spaces.readonly`
     *     - `https://www.googleapis.com/auth/chat.app.messages.readonly`
     *     - `https://www.googleapis.com/auth/chat.app.memberships`
     *     - `https://www.googleapis.com/auth/chat.app.memberships.readonly`
     * - [User
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.spaces.readonly`
     *     - `https://www.googleapis.com/auth/chat.spaces`
     *     - `https://www.googleapis.com/auth/chat.messages.readonly`
     *     - `https://www.googleapis.com/auth/chat.messages`
     *     - `https://www.googleapis.com/auth/chat.messages.reactions.readonly`
     *     - `https://www.googleapis.com/auth/chat.messages.reactions`
     *     - `https://www.googleapis.com/auth/chat.memberships.readonly`
     *     - `https://www.googleapis.com/auth/chat.memberships`
     * To get an event, the authenticated caller must be a member of the space.
     * For an example, see [Get details about an
     * event from a Google Chat
     * space](https://developers.google.com/workspace/chat/get-space-event).
     * </pre>
     */
    public com.google.chat.v1.SpaceEvent getSpaceEvent(
        com.google.chat.v1.GetSpaceEventRequest request) throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getGetSpaceEventMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Lists events from a Google Chat space. For each event, the
     * [payload](https://developers.google.com/workspace/chat/api/reference/rest/v1/spaces.spaceEvents#SpaceEvent.FIELDS.oneof_payload)
     * contains the most recent version of the Chat resource. For example, if you
     * list events about new space members, the server returns `Membership`
     * resources that contain the latest membership details. If new members were
     * removed during the requested period, the event payload contains an empty
     * `Membership` resource.
     * Supports the following types of
     * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize)
     * with an
     * [authorization
     * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes)
     * appropriate for reading the requested data:
     * - [App
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with [administrator
     * approval](https://support.google.com/a?p=chat-app-auth)
     * with one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.app.spaces`
     *     - `https://www.googleapis.com/auth/chat.app.spaces.readonly`
     *     - `https://www.googleapis.com/auth/chat.app.messages.readonly`
     *     - `https://www.googleapis.com/auth/chat.app.memberships`
     *     - `https://www.googleapis.com/auth/chat.app.memberships.readonly`
     * - [User
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.spaces.readonly`
     *     - `https://www.googleapis.com/auth/chat.spaces`
     *     - `https://www.googleapis.com/auth/chat.messages.readonly`
     *     - `https://www.googleapis.com/auth/chat.messages`
     *     - `https://www.googleapis.com/auth/chat.messages.reactions.readonly`
     *     - `https://www.googleapis.com/auth/chat.messages.reactions`
     *     - `https://www.googleapis.com/auth/chat.memberships.readonly`
     *     - `https://www.googleapis.com/auth/chat.memberships`
     * To list events, the authenticated caller must be a member of the space.
     * For an example, see [List events from a Google Chat
     * space](https://developers.google.com/workspace/chat/list-space-events).
     * </pre>
     */
    public com.google.chat.v1.ListSpaceEventsResponse listSpaceEvents(
        com.google.chat.v1.ListSpaceEventsRequest request) throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getListSpaceEventsMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Gets the space notification setting. For an example, see [Get the
     * caller's space notification
     * setting](https://developers.google.com/workspace/chat/get-space-notification-setting).
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with the [authorization
     * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.users.spacesettings`
     * </pre>
     */
    public com.google.chat.v1.SpaceNotificationSetting getSpaceNotificationSetting(
        com.google.chat.v1.GetSpaceNotificationSettingRequest request)
        throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getGetSpaceNotificationSettingMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Updates the space notification setting. For an example, see [Update
     * the caller's space notification
     * setting](https://developers.google.com/workspace/chat/update-space-notification-setting).
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with the [authorization
     * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.users.spacesettings`
     * </pre>
     */
    public com.google.chat.v1.SpaceNotificationSetting updateSpaceNotificationSetting(
        com.google.chat.v1.UpdateSpaceNotificationSettingRequest request)
        throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getUpdateSpaceNotificationSettingMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Creates a section in Google Chat. Sections help users group conversations
     * and customize the list of spaces displayed in Chat navigation panel. Only
     * sections of type `CUSTOM_SECTION` can be created. For details, see [Create
     * and organize sections in Google
     * Chat](https://support.google.com/chat/answer/16059854).
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with the [authorization
     * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.users.sections`
     * </pre>
     */
    public com.google.chat.v1.Section createSection(com.google.chat.v1.CreateSectionRequest request)
        throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getCreateSectionMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Deletes a section of type `CUSTOM_SECTION`.
     * If the section contains items, such as spaces, the items are moved to
     * Google Chat's default sections and are not deleted.
     * For details, see [Create and organize sections in Google
     * Chat](https://support.google.com/chat/answer/16059854).
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with the [authorization
     * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.users.sections`
     * </pre>
     */
    public com.google.protobuf.Empty deleteSection(com.google.chat.v1.DeleteSectionRequest request)
        throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getDeleteSectionMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Updates a section. Only sections of type `CUSTOM_SECTION` can be updated.
     * For details, see [Create and organize sections in Google
     * Chat](https://support.google.com/chat/answer/16059854).
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with the [authorization
     * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.users.sections`
     * </pre>
     */
    public com.google.chat.v1.Section updateSection(com.google.chat.v1.UpdateSectionRequest request)
        throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getUpdateSectionMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Lists sections available to the Chat user. Sections help users group their
     * conversations and customize the list of spaces displayed in Chat
     * navigation panel. For details, see [Create and organize sections in Google
     * Chat](https://support.google.com/chat/answer/16059854).
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with the [authorization
     * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.users.sections`
     *   - `https://www.googleapis.com/auth/chat.users.sections.readonly`
     * </pre>
     */
    public com.google.chat.v1.ListSectionsResponse listSections(
        com.google.chat.v1.ListSectionsRequest request) throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getListSectionsMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Changes the sort order of a section. For details, see [Create and organize
     * sections in Google Chat](https://support.google.com/chat/answer/16059854).
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with the [authorization
     * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.users.sections`
     * </pre>
     */
    public com.google.chat.v1.PositionSectionResponse positionSection(
        com.google.chat.v1.PositionSectionRequest request) throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getPositionSectionMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Lists items in a section.
     * Only spaces can be section items. For details, see [Create and organize
     * sections in Google Chat](https://support.google.com/chat/answer/16059854).
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with the [authorization
     * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.users.sections`
     *   - `https://www.googleapis.com/auth/chat.users.sections.readonly`
     * </pre>
     */
    public com.google.chat.v1.ListSectionItemsResponse listSectionItems(
        com.google.chat.v1.ListSectionItemsRequest request) throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getListSectionItemsMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Moves an item from one section to another. For example, if a section
     * contains spaces, this method can be used to move a space to a different
     * section. For details, see [Create and organize sections in Google
     * Chat](https://support.google.com/chat/answer/16059854).
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with the [authorization
     * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.users.sections`
     * </pre>
     */
    public com.google.chat.v1.MoveSectionItemResponse moveSectionItem(
        com.google.chat.v1.MoveSectionItemRequest request) throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getMoveSectionItemMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Replaces the cards included in a message.
     * A Chat app can only replace cards on a human-created message if the message
     * already contains cards, and the cards were created by the app.
     * If the app replaces the cards with an empty list, the cards are removed.
     * After removing the cards, the app cannot add cards back to the message.
     * Requires [app
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with the [authorization
     * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.bot`
     * </pre>
     */
    public com.google.chat.v1.ReplaceMessageCardsResponse replaceMessageCards(
        com.google.chat.v1.ReplaceMessageCardsRequest request) throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getReplaceMessageCardsMethod(), getCallOptions(), request);
    }
  }

  /**
   * A stub to allow clients to do limited synchronous rpc calls to service ChatService.
   *
   * <pre>
   * Enables developers to build Chat apps and
   * integrations on Google Chat Platform.
   * </pre>
   */
  public static final class ChatServiceBlockingStub
      extends io.grpc.stub.AbstractBlockingStub<ChatServiceBlockingStub> {
    private ChatServiceBlockingStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected ChatServiceBlockingStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new ChatServiceBlockingStub(channel, callOptions);
    }

    /**
     *
     *
     * <pre>
     * Creates a message in a Google Chat space. For an example, see [Send a
     * message](https://developers.google.com/workspace/chat/create-messages).
     * Supports the following types of
     * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
     * - [App
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with the authorization scope:
     *     - `https://www.googleapis.com/auth/chat.bot`
     * - [User
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.messages.create`
     *     - `https://www.googleapis.com/auth/chat.messages`
     *     - `https://www.googleapis.com/auth/chat.import` (import mode spaces
     *     only)
     * Chat attributes the message sender differently depending on the type of
     * authentication that you use in your request.
     * The following image shows how Chat attributes a message when you use app
     * authentication. Chat displays the Chat app as the message
     * sender. The content of the message can contain text (`text`), cards
     * (`cardsV2`), and accessory widgets (`accessoryWidgets`).
     * ![Message sent with app
     * authentication](https://developers.google.com/workspace/chat/images/message-app-auth.svg)
     * The following image shows how Chat attributes a message when you use user
     * authentication. Chat displays the user as the message sender and attributes
     * the Chat app to the message by displaying its name. The content of message
     * can only contain text (`text`).
     * ![Message sent with user
     * authentication](https://developers.google.com/workspace/chat/images/message-user-auth.svg)
     * The maximum message size, including the message contents, is 32,000 bytes.
     * For
     * [webhook](https://developers.google.com/workspace/chat/quickstart/webhooks)
     * requests, the response doesn't contain the full message. The response only
     * populates the `name` and `thread.name` fields in addition to the
     * information that was in the request.
     * </pre>
     */
    public com.google.chat.v1.Message createMessage(
        com.google.chat.v1.CreateMessageRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getCreateMessageMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Lists messages in a space that the caller is a member of, including
     * messages from blocked members and spaces. System messages, like those
     * announcing new space members, aren't included. If you list messages from a
     * space with no messages, the response is an empty object. When using a
     * REST/HTTP interface, the response contains an empty JSON object, `{}`.
     * For an example, see
     * [List
     * messages](https://developers.google.com/workspace/chat/api/guides/v1/messages/list).
     * Supports the following types of
     * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
     * - [App
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with [administrator
     * approval](https://support.google.com/a?p=chat-app-auth)
     * with the authorization scope:
     *     - `https://www.googleapis.com/auth/chat.app.messages.readonly`. When
     *     using this authentication scope, this method only returns public
     *     messages in a space. It doesn't include private messages.
     * - [User
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.messages.readonly`
     *     - `https://www.googleapis.com/auth/chat.messages`
     *     - `https://www.googleapis.com/auth/chat.import` (import mode spaces
     *     only)
     * </pre>
     */
    public com.google.chat.v1.ListMessagesResponse listMessages(
        com.google.chat.v1.ListMessagesRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getListMessagesMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Lists memberships in a space. For an example, see [List users and Google
     * Chat apps in a
     * space](https://developers.google.com/workspace/chat/list-members). Listing
     * memberships with [app
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * lists memberships in spaces that the Chat app has
     * access to, but excludes Chat app memberships,
     * including its own. Listing memberships with
     * [User
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * lists memberships in spaces that the authenticated user has access to.
     * Supports the following types of
     * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
     * - [App
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.bot`
     *     - `https://www.googleapis.com/auth/chat.app.memberships` (requires
     *     [administrator approval](https://support.google.com/a?p=chat-app-auth))
     * - [User
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.memberships.readonly`
     *     - `https://www.googleapis.com/auth/chat.memberships`
     *     - `https://www.googleapis.com/auth/chat.import` (import mode spaces
     *     only)
     *     - User authentication grants administrator privileges when an
     *     administrator account authenticates, `use_admin_access` is `true`, and
     *     one of the following authorization scopes is used:
     *         - `https://www.googleapis.com/auth/chat.admin.memberships.readonly`
     *         - `https://www.googleapis.com/auth/chat.admin.memberships`
     * </pre>
     */
    public com.google.chat.v1.ListMembershipsResponse listMemberships(
        com.google.chat.v1.ListMembershipsRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getListMembershipsMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Returns details about a membership. For an example, see
     * [Get details about a user's or Google Chat app's
     * membership](https://developers.google.com/workspace/chat/get-members).
     * Supports the following types of
     * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
     * - [App
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.bot`
     *     - `https://www.googleapis.com/auth/chat.app.memberships` (requires
     *     [administrator approval](https://support.google.com/a?p=chat-app-auth))
     * - [User
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.memberships.readonly`
     *     - `https://www.googleapis.com/auth/chat.memberships`
     *     - User authentication grants administrator privileges when an
     *     administrator account authenticates, `use_admin_access` is `true`, and
     *     one of the following authorization scopes is used:
     *         - `https://www.googleapis.com/auth/chat.admin.memberships.readonly`
     *         - `https://www.googleapis.com/auth/chat.admin.memberships`
     * </pre>
     */
    public com.google.chat.v1.Membership getMembership(
        com.google.chat.v1.GetMembershipRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getGetMembershipMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Returns details about a message.
     * For an example, see [Get details about a
     * message](https://developers.google.com/workspace/chat/get-messages).
     * Supports the following types of
     * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
     * - [App
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.bot`: When using this
     *     authorization scope, this method returns details about a message the
     *     Chat app has access to, like direct messages and [slash
     *     commands](https://developers.google.com/workspace/chat/slash-commands)
     *     that invoke the Chat app.
     *     - `https://www.googleapis.com/auth/chat.app.messages.readonly`
     *     with [administrator
     *     approval](https://support.google.com/a?p=chat-app-auth).
     *     When using this authentication scope,
     *     this method returns details about a public message in a space.
     * - [User
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.messages.readonly`
     *     - `https://www.googleapis.com/auth/chat.messages`
     * Note: Might return a message from a blocked member or space.
     * </pre>
     */
    public com.google.chat.v1.Message getMessage(com.google.chat.v1.GetMessageRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getGetMessageMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Updates a message. There's a difference between the `patch` and `update`
     * methods. The `patch`
     * method uses a `patch` request while the `update` method uses a `put`
     * request. We recommend using the `patch` method. For an example, see
     * [Update a
     * message](https://developers.google.com/workspace/chat/update-messages).
     * Supports the following types of
     * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
     * - [App
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with the authorization scope:
     *     - `https://www.googleapis.com/auth/chat.bot`
     * - [User
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.messages`
     *     - `https://www.googleapis.com/auth/chat.import` (import mode spaces
     *     only)
     * When using app authentication, requests can only update messages
     * created by the calling Chat app.
     * </pre>
     */
    public com.google.chat.v1.Message updateMessage(
        com.google.chat.v1.UpdateMessageRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getUpdateMessageMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Deletes a message.
     * For an example, see [Delete a
     * message](https://developers.google.com/workspace/chat/delete-messages).
     * Supports the following types of
     * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
     * - [App
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with the authorization scope:
     *     - `https://www.googleapis.com/auth/chat.bot`
     * - [User
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.messages`
     *     - `https://www.googleapis.com/auth/chat.import` (import mode spaces
     *     only)
     * When using app authentication, requests can only delete messages
     * created by the calling Chat app.
     * </pre>
     */
    public com.google.protobuf.Empty deleteMessage(
        com.google.chat.v1.DeleteMessageRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getDeleteMessageMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Searches for messages in Google Chat that the calling user has access to.
     * Returns a list of messages matching the search criteria.
     * To search across all spaces the user has access to, set `parent` to
     * `spaces/-`. Using any other value for `parent` results in an
     * `INVALID_ARGUMENT` error. The returned messages have their `name` field
     * populated with the full resource name, which includes the specific `space`
     * in which the message resides.
     * This API doesn't return all message types. The types of messages listed
     * below aren't included in the response. Use
     * [ListMessages][google.chat.v1.ChatService.ListMessages] to list all
     * messages.
     * - Private Messages that are visible to the authenticated user.
     * - Messages posted by Chat apps in spaces or group chats.
     * - Messages in a Chat app DM.
     * - Messages from blocked users.
     * - Messages in spaces that the caller has muted.
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following [authorization
     * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.messages.readonly`
     *   - `https://www.googleapis.com/auth/chat.messages`
     * </pre>
     */
    public com.google.chat.v1.SearchMessagesResponse searchMessages(
        com.google.chat.v1.SearchMessagesRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getSearchMessagesMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Initiates a new stream message in a Google Chat space.
     * Requires [app
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with the authorization scope:
     *   - `https://www.googleapis.com/auth/chat.bot`
     * </pre>
     */
    public com.google.chat.v1.StreamMessage createStreamMessage(
        com.google.chat.v1.CreateStreamMessageRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getCreateStreamMessageMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Appends content chunks to an existing stream message in a Google Chat
     * space.
     * Requires [app
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with the authorization scope:
     *   - `https://www.googleapis.com/auth/chat.bot`
     * </pre>
     */
    public com.google.chat.v1.StreamMessage appendStreamMessageContent(
        com.google.chat.v1.AppendStreamMessageContentRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getAppendStreamMessageContentMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Updates fields in an active stream message in a Google Chat space.
     * Requires [app
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with the authorization scope:
     *   - `https://www.googleapis.com/auth/chat.bot`
     * </pre>
     */
    public com.google.chat.v1.StreamMessage updateStreamMessage(
        com.google.chat.v1.UpdateStreamMessageRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getUpdateStreamMessageMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Commits an active stream message into a finalized message in a Google Chat
     * space.
     * Requires [app
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with the authorization scope:
     *   - `https://www.googleapis.com/auth/chat.bot`
     * </pre>
     */
    public com.google.chat.v1.CommitStreamMessageResponse commitStreamMessage(
        com.google.chat.v1.CommitStreamMessageRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getCommitStreamMessageMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Deletes an active stream message in a Google Chat space.
     * Requires [app
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with the authorization scope:
     *   - `https://www.googleapis.com/auth/chat.bot`
     * </pre>
     */
    public com.google.protobuf.Empty deleteStreamMessage(
        com.google.chat.v1.DeleteStreamMessageRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getDeleteStreamMessageMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Gets the metadata of a message attachment. The attachment data is fetched
     * using the [media
     * API](https://developers.google.com/workspace/chat/api/reference/rest/v1/media/download).
     * For an example, see
     * [Get metadata about a message
     * attachment](https://developers.google.com/workspace/chat/get-media-attachments).
     * Requires [app
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with the [authorization
     * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.bot`
     * </pre>
     */
    public com.google.chat.v1.Attachment getAttachment(
        com.google.chat.v1.GetAttachmentRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getGetAttachmentMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Uploads an attachment. For an example, see
     * [Upload media as a file
     * attachment](https://developers.google.com/workspace/chat/upload-media-attachments).
     * Supports the following types of
     * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
     * - [App
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with the authorization scope:
     *     - `https://www.googleapis.com/auth/chat.bot`
     * - [User
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.messages.create`
     *     - `https://www.googleapis.com/auth/chat.messages`
     *     - `https://www.googleapis.com/auth/chat.import` (import mode spaces
     *     only)
     * App authentication is only supported for private apps, which are Chat apps
     * that aren't published publicly to the Google Workspace Marketplace and are
     * only available to a single Google Workspace organization. Private apps can
     * only upload attachments to spaces and direct messages that belong to that
     * organization and don't allow external users.
     * You can upload attachments up to 200 MB. Certain file types aren't
     * supported. For details, see [File types blocked by Google
     * Chat](https://support.google.com/chat/answer/7651457?&amp;co=GENIE.Platform%3DDesktop#File%20types%20blocked%20in%20Google%20Chat).
     * </pre>
     */
    public com.google.chat.v1.UploadAttachmentResponse uploadAttachment(
        com.google.chat.v1.UploadAttachmentRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getUploadAttachmentMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Lists spaces the caller is a member of. Group chats and DMs aren't listed
     * until the first message is sent. For an example, see
     * [List
     * spaces](https://developers.google.com/workspace/chat/list-spaces).
     * Supports the following types of
     * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
     * - [App
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with the authorization scope:
     *     - `https://www.googleapis.com/auth/chat.bot`
     * - [User
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.spaces.readonly`
     *     - `https://www.googleapis.com/auth/chat.spaces`
     * To list all named spaces by Google Workspace organization, use the
     * [`spaces.search()`](https://developers.google.com/workspace/chat/api/reference/rest/v1/spaces/search)
     * method using Workspace administrator privileges instead.
     * </pre>
     */
    public com.google.chat.v1.ListSpacesResponse listSpaces(
        com.google.chat.v1.ListSpacesRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getListSpacesMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Returns a list of spaces in a Google Workspace organization. For an
     * example, see [Search for and manage
     * spaces](https://developers.google.com/workspace/chat/search-manage-admin).
     * When `use_admin_access` is set to `false`, the results are limited to
     * spaces where the calling user is a joined member. To search with
     * administrator privileges, set `use_admin_access` to `true`.
     * Supports the following types of
     * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
     * - [User
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.spaces.readonly`
     *     - `https://www.googleapis.com/auth/chat.spaces`
     * - [User
     * authentication with administrator
     * privileges](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user#admin-privileges)
     * and one of the following [authorization
     * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *     - `https://www.googleapis.com/auth/chat.admin.spaces.readonly`
     *     - `https://www.googleapis.com/auth/chat.admin.spaces`
     * </pre>
     */
    public com.google.chat.v1.SearchSpacesResponse searchSpaces(
        com.google.chat.v1.SearchSpacesRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getSearchSpacesMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Returns details about a space. For an example, see
     * [Get details about a
     * space](https://developers.google.com/workspace/chat/get-spaces).
     * Supports the following types of
     * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
     * - [App
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.bot`
     *     - `https://www.googleapis.com/auth/chat.app.spaces` with [administrator
     *     approval](https://support.google.com/a?p=chat-app-auth)
     * - [User
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.spaces.readonly`
     *     - `https://www.googleapis.com/auth/chat.spaces`
     *     - User authentication grants administrator privileges when an
     *     administrator account authenticates, `use_admin_access` is `true`, and
     *     one of the following authorization scopes is used:
     *         - `https://www.googleapis.com/auth/chat.admin.spaces.readonly`
     *         - `https://www.googleapis.com/auth/chat.admin.spaces`
     * App authentication has the following limitations:
     * - `space.access_settings` is only populated when using the
     * `chat.app.spaces` scope.
     * - `space.predefind_permission_settings` and `space.permission_settings` are
     * only populated when using the `chat.app.spaces` scope, and only for
     * spaces the app created.
     * </pre>
     */
    public com.google.chat.v1.Space getSpace(com.google.chat.v1.GetSpaceRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getGetSpaceMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Creates a space. Can be used to create a named space, or a
     * group chat in `Import mode`. For an example, see [Create a
     * space](https://developers.google.com/workspace/chat/create-spaces).
     * Supports the following types of
     * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
     * - [App
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with [administrator approval](https://support.google.com/a?p=chat-app-auth)
     * and one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.app.spaces.create`
     *     - `https://www.googleapis.com/auth/chat.app.spaces`
     * - [User
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.spaces.create`
     *     - `https://www.googleapis.com/auth/chat.spaces`
     *     - `https://www.googleapis.com/auth/chat.import` (import mode spaces
     *     only)
     * When authenticating as an app, the `space.customer` field must be set in
     * the request.
     * When authenticating as an app, the Chat app is added as a member of the
     * space. However, unlike human authentication, the Chat app is not added as a
     * space manager. By default, the Chat app can be removed from the space by
     * all space members. To allow only space managers to remove the app from a
     * space, set `space.permission_settings.manage_apps` to `managers_allowed`.
     * Space membership upon creation depends on whether the space is created in
     * `Import mode`:
     * * **Import mode:** No members are created.
     * * **All other modes:**  The calling user is added as a member. This is:
     *     * The app itself when using app authentication.
     *     * The human user when using user authentication.
     *  If you receive the error message `ALREADY_EXISTS` when creating
     *  a space, try a different `displayName`. An existing space within
     *  the Google Workspace organization might already use this display name.
     * </pre>
     */
    public com.google.chat.v1.Space createSpace(com.google.chat.v1.CreateSpaceRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getCreateSpaceMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Creates a space and adds specified users to it. The calling user is
     * automatically added to the space, and shouldn't be specified as a
     * membership in the request. For an example, see
     * [Set up a space with initial
     * members](https://developers.google.com/workspace/chat/set-up-spaces).
     * To specify the human members to add, add memberships with the appropriate
     * `membership.member.name`. To add a human user, use `users/{user}`, where
     * `{user}` can be the email address for the user. For users in the same
     * Workspace organization `{user}` can also be the `id` for the person from
     * the People API, or the `id` for the user in the Directory API. For example,
     * if the People API Person profile ID for `user&#64;example.com` is `123456789`,
     * you can add the user to the space by setting the `membership.member.name`
     * to `users/user&#64;example.com` or `users/123456789`.
     * To specify the Google groups to add, add memberships with the
     * appropriate `membership.group_member.name`. To add or invite a Google
     * group, use `groups/{group}`, where `{group}` is the `id` for the group from
     * the Cloud Identity Groups API. For example, you can use [Cloud Identity
     * Groups lookup
     * API](https://cloud.google.com/identity/docs/reference/rest/v1/groups/lookup)
     * to retrieve the ID `123456789` for group email `group&#64;example.com`, then
     * you can add the group to the space by setting the
     * `membership.group_member.name` to `groups/123456789`. Group email is not
     * supported, and Google groups can only be added as members in named spaces.
     * For a named space or group chat, if the caller blocks, or is blocked
     * by some members, or doesn't have permission to add some members, then
     * those members aren't added to the created space.
     * To create a direct message (DM) between the calling user and another human
     * user, specify exactly one membership to represent the human user. If
     * one user blocks the other, the request fails and the DM isn't created.
     * To create a DM between the calling user and the calling app, set
     * `Space.singleUserBotDm` to `true` and don't specify any memberships. You
     * can only use this method to set up a DM with the calling app. To add the
     * calling app as a member of a space or an existing DM between two human
     * users, see
     * [Invite or add a user or app to a
     * space](https://developers.google.com/workspace/chat/create-members).
     * If a DM already exists between two users, even when one user blocks the
     * other at the time a request is made, then the existing DM is returned.
     * Spaces with threaded replies aren't supported. If you receive the error
     * message `ALREADY_EXISTS` when setting up a space, try a different
     * `displayName`. An existing space within the Google Workspace organization
     * might already use this display name.
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following [authorization
     * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.spaces.create`
     *   - `https://www.googleapis.com/auth/chat.spaces`
     * </pre>
     */
    public com.google.chat.v1.Space setUpSpace(com.google.chat.v1.SetUpSpaceRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getSetUpSpaceMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Updates a space. For an example, see
     * [Update a
     * space](https://developers.google.com/workspace/chat/update-spaces).
     * If you're updating the `displayName` field and receive the error message
     * `ALREADY_EXISTS`, try a different display name.. An existing space within
     * the Google Workspace organization might already use this display name.
     * Supports the following types of
     * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
     * - [App
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with [administrator approval](https://support.google.com/a?p=chat-app-auth)
     * and one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.app.spaces`
     * - [User
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.spaces`
     *     - `https://www.googleapis.com/auth/chat.import` (import mode spaces
     *     only)
     *     - User authentication grants administrator privileges when an
     *     administrator account authenticates, `use_admin_access` is `true`, and
     *     the following authorization scopes is used:
     *         - `https://www.googleapis.com/auth/chat.admin.spaces`
     * App authentication has the following limitations:
     * - To update either `space.predefined_permission_settings` or
     * `space.permission_settings`, the app must be the space creator.
     * - Updating the `space.access_settings.audience` is not supported for app
     * authentication.
     * </pre>
     */
    public com.google.chat.v1.Space updateSpace(com.google.chat.v1.UpdateSpaceRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getUpdateSpaceMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Deletes a named space. Always performs a cascading delete, which means
     * that the space's child resources—like messages posted in the space and
     * memberships in the space—are also deleted. For an example, see
     * [Delete a
     * space](https://developers.google.com/workspace/chat/delete-spaces).
     * Supports the following types of
     * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
     * - [App
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with [administrator
     * approval](https://support.google.com/a?p=chat-app-auth) and the
     * authorization scope:
     *     - `https://www.googleapis.com/auth/chat.app.delete` (only in
     *     spaces the app created)
     * - [User
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.delete`
     *     - `https://www.googleapis.com/auth/chat.import` (import mode spaces
     *     only)
     *     - User authentication grants administrator privileges when an
     *     administrator account authenticates, `use_admin_access` is `true`, and
     *     the following authorization scope is used:
     *         - `https://www.googleapis.com/auth/chat.admin.delete`
     * </pre>
     */
    public com.google.protobuf.Empty deleteSpace(com.google.chat.v1.DeleteSpaceRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getDeleteSpaceMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Completes the
     * [import process](https://developers.google.com/workspace/chat/import-data)
     * for the specified space and makes it visible to users.
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * and domain-wide delegation with the [authorization
     * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.import`
     * For more information, see [Authorize Google
     * Chat apps to import
     * data](https://developers.google.com/workspace/chat/authorize-import).
     * </pre>
     */
    public com.google.chat.v1.CompleteImportSpaceResponse completeImportSpace(
        com.google.chat.v1.CompleteImportSpaceRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getCompleteImportSpaceMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Returns the existing direct message with the specified user. If no direct
     * message space is found, returns a `404 NOT_FOUND` error. For an example,
     * see
     * [Find a direct message](/chat/api/guides/v1/spaces/find-direct-message).
     * With [app
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app),
     * returns the direct message space between the specified user and the calling
     * Chat app.
     * With [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user),
     * returns the direct message space between the specified user and the
     * authenticated user.
     * Supports the following types of
     * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
     * - [App
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with the authorization scope:
     *     - `https://www.googleapis.com/auth/chat.bot`
     * - [User
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.spaces.readonly`
     *     - `https://www.googleapis.com/auth/chat.spaces`
     * </pre>
     */
    public com.google.chat.v1.Space findDirectMessage(
        com.google.chat.v1.FindDirectMessageRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getFindDirectMessageMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Returns all spaces with `spaceType == GROUP_CHAT`, whose
     * human memberships contain exactly the calling user, and the users specified
     * in `FindGroupChatsRequest.users`. Only members that have joined the
     * conversation are supported. For an example, see [Find group
     * chats](https://developers.google.com/workspace/chat/find-group-chats).
     * If the calling user blocks, or is blocked by, some users, and no spaces
     * with the entire specified set of users are found, this method returns
     * spaces that don't include the blocked or blocking users.
     * The specified set of users must contain only human (non-app) memberships.
     * A request that contains non-human users doesn't return any spaces.
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following [authorization
     * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.memberships.readonly`
     *   - `https://www.googleapis.com/auth/chat.memberships`
     * </pre>
     */
    public com.google.chat.v1.FindGroupChatsResponse findGroupChats(
        com.google.chat.v1.FindGroupChatsRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getFindGroupChatsMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Creates a membership for the calling Chat app, a user, or a Google Group.
     * Creating memberships for other Chat apps isn't supported.
     * When creating a membership, if the specified member has their auto-accept
     * policy turned off, then they're invited, and must accept the space
     * invitation before joining. Otherwise, creating a membership adds the member
     * directly to the specified space.
     * Supports the following types of
     * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
     * - [App
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with [administrator approval](https://support.google.com/a?p=chat-app-auth)
     * and the authorization scope:
     *     - `https://www.googleapis.com/auth/chat.app.memberships`
     * - [User
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.memberships`
     *     - `https://www.googleapis.com/auth/chat.memberships.app` (to add the
     *     calling app to the space)
     *     - `https://www.googleapis.com/auth/chat.import` (import mode spaces
     *     only)
     *     - User authentication grants administrator privileges when an
     *     administrator account authenticates, `use_admin_access` is `true`, and
     *     the following authorization scope is used:
     *         - `https://www.googleapis.com/auth/chat.admin.memberships`
     * App authentication is not supported for the following use cases:
     * - Inviting users external to the Workspace organization that owns the
     * space.
     * - Adding a Google Group to a space.
     * - Adding a Chat app to a space.
     * For example usage, see:
     * - [Invite or add a user to a
     * space](https://developers.google.com/workspace/chat/create-members#create-user-membership).
     * - [Invite or add a Google Group to a
     * space](https://developers.google.com/workspace/chat/create-members#create-group-membership).
     * - [Add the Chat app to a
     * space](https://developers.google.com/workspace/chat/create-members#create-membership-calling-api).
     * </pre>
     */
    public com.google.chat.v1.Membership createMembership(
        com.google.chat.v1.CreateMembershipRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getCreateMembershipMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Updates a membership. For an example, see [Update a user's membership in
     * a space](https://developers.google.com/workspace/chat/update-members).
     * Supports the following types of
     * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
     * - [App
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with [administrator
     * approval](https://support.google.com/a?p=chat-app-auth) and the
     * authorization scope:
     *     - `https://www.googleapis.com/auth/chat.app.memberships` (only in
     *     spaces the app created)
     * - [User
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.memberships`
     *     - `https://www.googleapis.com/auth/chat.import` (import mode spaces
     *     only)
     *     - User authentication grants administrator privileges when an
     *     administrator account authenticates, `use_admin_access` is `true`, and
     *     the following authorization scope is used:
     *         - `https://www.googleapis.com/auth/chat.admin.memberships`
     * </pre>
     */
    public com.google.chat.v1.Membership updateMembership(
        com.google.chat.v1.UpdateMembershipRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getUpdateMembershipMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Deletes a membership. For an example, see
     * [Remove a user or a Google Chat app from a
     * space](https://developers.google.com/workspace/chat/delete-members).
     * Supports the following types of
     * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
     * - [App
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with [administrator approval](https://support.google.com/a?p=chat-app-auth)
     * and the authorization scope:
     *     - `https://www.googleapis.com/auth/chat.app.memberships`
     * - [User
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.memberships`
     *     - `https://www.googleapis.com/auth/chat.memberships.app` (to remove
     *     the calling app from the space)
     *     - `https://www.googleapis.com/auth/chat.import` (import mode spaces
     *     only)
     *     - User authentication grants administrator privileges when an
     *     administrator account authenticates, `use_admin_access` is `true`, and
     *     the following authorization scope is used:
     *         - `https://www.googleapis.com/auth/chat.admin.memberships`
     * App authentication is not supported for the following use cases:
     * - Removing a Google Group from a space.
     * - Removing a Chat app from a space.
     * To delete memberships for space managers, the requester
     * must be a space manager. If you're using [app
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * the Chat app must be the space creator.
     * </pre>
     */
    public com.google.chat.v1.Membership deleteMembership(
        com.google.chat.v1.DeleteMembershipRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getDeleteMembershipMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Creates a reaction and adds it to a message. For an example, see
     * [Add a reaction to a
     * message](https://developers.google.com/workspace/chat/create-reactions).
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following [authorization
     * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.messages.reactions.create`
     *   - `https://www.googleapis.com/auth/chat.messages.reactions`
     *   - `https://www.googleapis.com/auth/chat.messages`
     *   - `https://www.googleapis.com/auth/chat.import` (import mode spaces only)
     * </pre>
     */
    public com.google.chat.v1.Reaction createReaction(
        com.google.chat.v1.CreateReactionRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getCreateReactionMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Lists reactions to a message. For an example, see
     * [List reactions for a
     * message](https://developers.google.com/workspace/chat/list-reactions).
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following [authorization
     * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.messages.reactions.readonly`
     *   - `https://www.googleapis.com/auth/chat.messages.reactions`
     *   - `https://www.googleapis.com/auth/chat.messages.readonly`
     *   - `https://www.googleapis.com/auth/chat.messages`
     * </pre>
     */
    public com.google.chat.v1.ListReactionsResponse listReactions(
        com.google.chat.v1.ListReactionsRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getListReactionsMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Deletes a reaction to a message. For an example, see
     * [Delete a
     * reaction](https://developers.google.com/workspace/chat/delete-reactions).
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following [authorization
     * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.messages.reactions`
     *   - `https://www.googleapis.com/auth/chat.messages`
     *   - `https://www.googleapis.com/auth/chat.import` (import mode spaces only)
     * </pre>
     */
    public com.google.protobuf.Empty deleteReaction(
        com.google.chat.v1.DeleteReactionRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getDeleteReactionMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Lists message pins in a space. Users can pin important messages in spaces
     * for easy access. For more information, see [Pin or unpin a conversation in
     * Google Chat](https://support.google.com/chat/answer/15622437).
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following [authorization
     * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.spaces.pins.readonly`
     *   - `https://www.googleapis.com/auth/chat.spaces.pins`
     *   - `https://www.googleapis.com/auth/chat.spaces.readonly`
     *   - `https://www.googleapis.com/auth/chat.spaces`
     * </pre>
     */
    public com.google.chat.v1.ListMessagePinsResponse listMessagePins(
        com.google.chat.v1.ListMessagePinsRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getListMessagePinsMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Creates a message pin.
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following [authorization
     * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.spaces.pins`
     *   - `https://www.googleapis.com/auth/chat.spaces`
     * </pre>
     */
    public com.google.chat.v1.MessagePin createMessagePin(
        com.google.chat.v1.CreateMessagePinRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getCreateMessagePinMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Deletes a message pin.
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following [authorization
     * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.spaces.pins`
     *   - `https://www.googleapis.com/auth/chat.spaces`
     * </pre>
     */
    public com.google.protobuf.Empty deleteMessagePin(
        com.google.chat.v1.DeleteMessagePinRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getDeleteMessagePinMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Creates a custom emoji.
     * Custom emojis are only available for Google Workspace accounts, and the
     * administrator must turn custom emojis on for the organization. For more
     * information, see [Learn about custom emojis in Google
     * Chat](https://support.google.com/chat/answer/12800149) and
     * [Manage custom emoji
     * permissions](https://support.google.com/a/answer/12850085).
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with the [authorization
     * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.customemojis`
     * </pre>
     */
    public com.google.chat.v1.CustomEmoji createCustomEmoji(
        com.google.chat.v1.CreateCustomEmojiRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getCreateCustomEmojiMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Returns details about a custom emoji.
     * Custom emojis are only available for Google Workspace accounts, and the
     * administrator must turn custom emojis on for the organization. For more
     * information, see [Learn about custom emojis in Google
     * Chat](https://support.google.com/chat/answer/12800149) and
     * [Manage custom emoji
     * permissions](https://support.google.com/a/answer/12850085).
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following [authorization
     * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.customemojis.readonly`
     *   - `https://www.googleapis.com/auth/chat.customemojis`
     * </pre>
     */
    public com.google.chat.v1.CustomEmoji getCustomEmoji(
        com.google.chat.v1.GetCustomEmojiRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getGetCustomEmojiMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Lists custom emojis visible to the authenticated user.
     * Custom emojis are only available for Google Workspace accounts, and the
     * administrator must turn custom emojis on for the organization. For more
     * information, see [Learn about custom emojis in Google
     * Chat](https://support.google.com/chat/answer/12800149) and
     * [Manage custom emoji
     * permissions](https://support.google.com/a/answer/12850085).
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following [authorization
     * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.customemojis.readonly`
     *   - `https://www.googleapis.com/auth/chat.customemojis`
     * </pre>
     */
    public com.google.chat.v1.ListCustomEmojisResponse listCustomEmojis(
        com.google.chat.v1.ListCustomEmojisRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getListCustomEmojisMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Deletes a custom emoji. By default, users can only delete custom emoji they
     * created. [Emoji managers](https://support.google.com/a/answer/12850085)
     * assigned by the administrator can delete any custom emoji in the
     * organization. See [Learn about custom emojis in Google
     * Chat](https://support.google.com/chat/answer/12800149).
     * Custom emojis are only available for Google Workspace accounts, and the
     * administrator must turn custom emojis on for the organization. For more
     * information, see [Learn about custom emojis in Google
     * Chat](https://support.google.com/chat/answer/12800149) and
     * [Manage custom emoji
     * permissions](https://support.google.com/a/answer/12850085).
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with the [authorization
     * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.customemojis`
     * </pre>
     */
    public com.google.protobuf.Empty deleteCustomEmoji(
        com.google.chat.v1.DeleteCustomEmojiRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getDeleteCustomEmojiMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Returns details about a user's read state within a space, used to identify
     * read and unread messages. For an example, see [Get details about a user's
     * space read
     * state](https://developers.google.com/workspace/chat/get-space-read-state).
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following [authorization
     * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.users.readstate.readonly`
     *   - `https://www.googleapis.com/auth/chat.users.readstate`
     * </pre>
     */
    public com.google.chat.v1.SpaceReadState getSpaceReadState(
        com.google.chat.v1.GetSpaceReadStateRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getGetSpaceReadStateMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Updates a user's read state within a space, used to identify read and
     * unread messages. For an example, see [Update a user's space read
     * state](https://developers.google.com/workspace/chat/update-space-read-state).
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with the [authorization
     * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.users.readstate`
     * </pre>
     */
    public com.google.chat.v1.SpaceReadState updateSpaceReadState(
        com.google.chat.v1.UpdateSpaceReadStateRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getUpdateSpaceReadStateMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Updates a user's read state within a thread, used to identify read and
     * unread messages. For an example, see [Update a user's thread read
     * state](https://developers.google.com/workspace/chat/update-thread-read-state).
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with the [authorization
     * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.users.readstate`
     * </pre>
     */
    public com.google.chat.v1.ThreadReadState updateThreadReadState(
        com.google.chat.v1.UpdateThreadReadStateRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getUpdateThreadReadStateMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Returns details about a user's read state within a thread, used to identify
     * read and unread messages. For an example, see [Get details about a user's
     * thread read
     * state](https://developers.google.com/workspace/chat/get-thread-read-state).
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following [authorization
     * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.users.readstate.readonly`
     *   - `https://www.googleapis.com/auth/chat.users.readstate`
     * </pre>
     */
    public com.google.chat.v1.ThreadReadState getThreadReadState(
        com.google.chat.v1.GetThreadReadStateRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getGetThreadReadStateMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Gets details about a thread in a 1:1 App DM space.
     * Supports the following types of
     * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
     * - [App
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with the authorization scope:
     *     - `https://www.googleapis.com/auth/chat.bot`
     * Only supported in 1:1 App DM spaces. Calls in other space types or using
     * user authentication will return an error.
     * </pre>
     */
    public com.google.chat.v1.Thread getThread(com.google.chat.v1.GetThreadRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getGetThreadMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Updates a thread in a 1:1 App DM space.
     * Supports the following types of
     * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
     * - [App
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with the authorization scope:
     *     - `https://www.googleapis.com/auth/chat.bot`
     * Only supported in 1:1 App DM spaces. Calls in other space types or using
     * user authentication will return an error.
     * </pre>
     */
    public com.google.chat.v1.Thread updateThread(com.google.chat.v1.UpdateThreadRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getUpdateThreadMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Lists threads in a 1:1 App DM space.
     * Supports the following types of
     * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
     * - [App
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with the authorization scope:
     *     - `https://www.googleapis.com/auth/chat.bot`
     * Only supported in 1:1 App DM spaces. Calls in other space types or using
     * user authentication will return an error.
     * </pre>
     */
    public com.google.chat.v1.ListThreadsResponse listThreads(
        com.google.chat.v1.ListThreadsRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getListThreadsMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Returns availability information for a human user in Google Chat. For
     * example, this can be used to check if a user is online or away, or to
     * retrieve their custom status message.
     * This method only retrieves the authenticated user's availability.
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following [authorization
     * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.users.availability.readonly`
     *   - `https://www.googleapis.com/auth/chat.users.availability`
     * </pre>
     */
    public com.google.chat.v1.Availability getAvailability(
        com.google.chat.v1.GetAvailabilityRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getGetAvailabilityMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Marks user as `ACTIVE` in Google Chat.
     * Sets the user's availability state to `ACTIVE`. The `ACTIVE` state
     * lasts until the specified expiration, at which point the user's state
     * becomes `AWAY`. Note that if the user is actively using Chat, the `ACTIVE`
     * state duration may extend beyond the provided expiration.
     * This method only updates the authenticated user's availability.
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with [authorization
     * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.users.availability`
     * </pre>
     */
    public com.google.chat.v1.Availability markAsActive(
        com.google.chat.v1.MarkAsActiveRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getMarkAsActiveMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Marks user as `AWAY` in Google Chat.
     * Sets the user's state to away and is not affected by the user's
     * activity.
     * This method only updates the authenticated user's availability.
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with [authorization
     * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.users.availability`
     * </pre>
     */
    public com.google.chat.v1.Availability markAsAway(
        com.google.chat.v1.MarkAsAwayRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getMarkAsAwayMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Marks user as `DO_NOT_DISTURB` in Google Chat.
     * Sets a user's availability state to `DO_NOT_DISTURB` until a specified
     * expiration time.
     * When in `DO_NOT_DISTURB`, users typically won't receive notifications.
     * This method only updates the authenticated user's availability.
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with [authorization
     * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.users.availability`
     * </pre>
     */
    public com.google.chat.v1.Availability markAsDoNotDisturb(
        com.google.chat.v1.MarkAsDoNotDisturbRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getMarkAsDoNotDisturbMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Updates availability information for a human user. Only the `custom_status`
     * field can be updated through this method.
     * This method only updates the authenticated user's availability.
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following [authorization
     * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.users.availability`
     * </pre>
     */
    public com.google.chat.v1.Availability updateAvailability(
        com.google.chat.v1.UpdateAvailabilityRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getUpdateAvailabilityMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Returns an event from a Google Chat space. The [event
     * payload](https://developers.google.com/workspace/chat/api/reference/rest/v1/spaces.spaceEvents#SpaceEvent.FIELDS.oneof_payload)
     * contains the most recent version of the resource that changed. For example,
     * if you request an event about a new message but the message was later
     * updated, the server returns the updated `Message` resource in the event
     * payload.
     * Note: The `permissionSettings` field is not returned in the Space
     * object of the Space event data for this request.
     * Supports the following types of
     * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize)
     * with an
     * [authorization
     * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes)
     * appropriate for reading the requested data:
     * - [App
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with [administrator
     * approval](https://support.google.com/a?p=chat-app-auth)
     * with one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.app.spaces`
     *     - `https://www.googleapis.com/auth/chat.app.spaces.readonly`
     *     - `https://www.googleapis.com/auth/chat.app.messages.readonly`
     *     - `https://www.googleapis.com/auth/chat.app.memberships`
     *     - `https://www.googleapis.com/auth/chat.app.memberships.readonly`
     * - [User
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.spaces.readonly`
     *     - `https://www.googleapis.com/auth/chat.spaces`
     *     - `https://www.googleapis.com/auth/chat.messages.readonly`
     *     - `https://www.googleapis.com/auth/chat.messages`
     *     - `https://www.googleapis.com/auth/chat.messages.reactions.readonly`
     *     - `https://www.googleapis.com/auth/chat.messages.reactions`
     *     - `https://www.googleapis.com/auth/chat.memberships.readonly`
     *     - `https://www.googleapis.com/auth/chat.memberships`
     * To get an event, the authenticated caller must be a member of the space.
     * For an example, see [Get details about an
     * event from a Google Chat
     * space](https://developers.google.com/workspace/chat/get-space-event).
     * </pre>
     */
    public com.google.chat.v1.SpaceEvent getSpaceEvent(
        com.google.chat.v1.GetSpaceEventRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getGetSpaceEventMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Lists events from a Google Chat space. For each event, the
     * [payload](https://developers.google.com/workspace/chat/api/reference/rest/v1/spaces.spaceEvents#SpaceEvent.FIELDS.oneof_payload)
     * contains the most recent version of the Chat resource. For example, if you
     * list events about new space members, the server returns `Membership`
     * resources that contain the latest membership details. If new members were
     * removed during the requested period, the event payload contains an empty
     * `Membership` resource.
     * Supports the following types of
     * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize)
     * with an
     * [authorization
     * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes)
     * appropriate for reading the requested data:
     * - [App
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with [administrator
     * approval](https://support.google.com/a?p=chat-app-auth)
     * with one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.app.spaces`
     *     - `https://www.googleapis.com/auth/chat.app.spaces.readonly`
     *     - `https://www.googleapis.com/auth/chat.app.messages.readonly`
     *     - `https://www.googleapis.com/auth/chat.app.memberships`
     *     - `https://www.googleapis.com/auth/chat.app.memberships.readonly`
     * - [User
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.spaces.readonly`
     *     - `https://www.googleapis.com/auth/chat.spaces`
     *     - `https://www.googleapis.com/auth/chat.messages.readonly`
     *     - `https://www.googleapis.com/auth/chat.messages`
     *     - `https://www.googleapis.com/auth/chat.messages.reactions.readonly`
     *     - `https://www.googleapis.com/auth/chat.messages.reactions`
     *     - `https://www.googleapis.com/auth/chat.memberships.readonly`
     *     - `https://www.googleapis.com/auth/chat.memberships`
     * To list events, the authenticated caller must be a member of the space.
     * For an example, see [List events from a Google Chat
     * space](https://developers.google.com/workspace/chat/list-space-events).
     * </pre>
     */
    public com.google.chat.v1.ListSpaceEventsResponse listSpaceEvents(
        com.google.chat.v1.ListSpaceEventsRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getListSpaceEventsMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Gets the space notification setting. For an example, see [Get the
     * caller's space notification
     * setting](https://developers.google.com/workspace/chat/get-space-notification-setting).
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with the [authorization
     * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.users.spacesettings`
     * </pre>
     */
    public com.google.chat.v1.SpaceNotificationSetting getSpaceNotificationSetting(
        com.google.chat.v1.GetSpaceNotificationSettingRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getGetSpaceNotificationSettingMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Updates the space notification setting. For an example, see [Update
     * the caller's space notification
     * setting](https://developers.google.com/workspace/chat/update-space-notification-setting).
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with the [authorization
     * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.users.spacesettings`
     * </pre>
     */
    public com.google.chat.v1.SpaceNotificationSetting updateSpaceNotificationSetting(
        com.google.chat.v1.UpdateSpaceNotificationSettingRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getUpdateSpaceNotificationSettingMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Creates a section in Google Chat. Sections help users group conversations
     * and customize the list of spaces displayed in Chat navigation panel. Only
     * sections of type `CUSTOM_SECTION` can be created. For details, see [Create
     * and organize sections in Google
     * Chat](https://support.google.com/chat/answer/16059854).
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with the [authorization
     * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.users.sections`
     * </pre>
     */
    public com.google.chat.v1.Section createSection(
        com.google.chat.v1.CreateSectionRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getCreateSectionMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Deletes a section of type `CUSTOM_SECTION`.
     * If the section contains items, such as spaces, the items are moved to
     * Google Chat's default sections and are not deleted.
     * For details, see [Create and organize sections in Google
     * Chat](https://support.google.com/chat/answer/16059854).
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with the [authorization
     * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.users.sections`
     * </pre>
     */
    public com.google.protobuf.Empty deleteSection(
        com.google.chat.v1.DeleteSectionRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getDeleteSectionMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Updates a section. Only sections of type `CUSTOM_SECTION` can be updated.
     * For details, see [Create and organize sections in Google
     * Chat](https://support.google.com/chat/answer/16059854).
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with the [authorization
     * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.users.sections`
     * </pre>
     */
    public com.google.chat.v1.Section updateSection(
        com.google.chat.v1.UpdateSectionRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getUpdateSectionMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Lists sections available to the Chat user. Sections help users group their
     * conversations and customize the list of spaces displayed in Chat
     * navigation panel. For details, see [Create and organize sections in Google
     * Chat](https://support.google.com/chat/answer/16059854).
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with the [authorization
     * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.users.sections`
     *   - `https://www.googleapis.com/auth/chat.users.sections.readonly`
     * </pre>
     */
    public com.google.chat.v1.ListSectionsResponse listSections(
        com.google.chat.v1.ListSectionsRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getListSectionsMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Changes the sort order of a section. For details, see [Create and organize
     * sections in Google Chat](https://support.google.com/chat/answer/16059854).
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with the [authorization
     * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.users.sections`
     * </pre>
     */
    public com.google.chat.v1.PositionSectionResponse positionSection(
        com.google.chat.v1.PositionSectionRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getPositionSectionMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Lists items in a section.
     * Only spaces can be section items. For details, see [Create and organize
     * sections in Google Chat](https://support.google.com/chat/answer/16059854).
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with the [authorization
     * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.users.sections`
     *   - `https://www.googleapis.com/auth/chat.users.sections.readonly`
     * </pre>
     */
    public com.google.chat.v1.ListSectionItemsResponse listSectionItems(
        com.google.chat.v1.ListSectionItemsRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getListSectionItemsMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Moves an item from one section to another. For example, if a section
     * contains spaces, this method can be used to move a space to a different
     * section. For details, see [Create and organize sections in Google
     * Chat](https://support.google.com/chat/answer/16059854).
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with the [authorization
     * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.users.sections`
     * </pre>
     */
    public com.google.chat.v1.MoveSectionItemResponse moveSectionItem(
        com.google.chat.v1.MoveSectionItemRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getMoveSectionItemMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Replaces the cards included in a message.
     * A Chat app can only replace cards on a human-created message if the message
     * already contains cards, and the cards were created by the app.
     * If the app replaces the cards with an empty list, the cards are removed.
     * After removing the cards, the app cannot add cards back to the message.
     * Requires [app
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with the [authorization
     * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.bot`
     * </pre>
     */
    public com.google.chat.v1.ReplaceMessageCardsResponse replaceMessageCards(
        com.google.chat.v1.ReplaceMessageCardsRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getReplaceMessageCardsMethod(), getCallOptions(), request);
    }
  }

  /**
   * A stub to allow clients to do ListenableFuture-style rpc calls to service ChatService.
   *
   * <pre>
   * Enables developers to build Chat apps and
   * integrations on Google Chat Platform.
   * </pre>
   */
  public static final class ChatServiceFutureStub
      extends io.grpc.stub.AbstractFutureStub<ChatServiceFutureStub> {
    private ChatServiceFutureStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected ChatServiceFutureStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new ChatServiceFutureStub(channel, callOptions);
    }

    /**
     *
     *
     * <pre>
     * Creates a message in a Google Chat space. For an example, see [Send a
     * message](https://developers.google.com/workspace/chat/create-messages).
     * Supports the following types of
     * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
     * - [App
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with the authorization scope:
     *     - `https://www.googleapis.com/auth/chat.bot`
     * - [User
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.messages.create`
     *     - `https://www.googleapis.com/auth/chat.messages`
     *     - `https://www.googleapis.com/auth/chat.import` (import mode spaces
     *     only)
     * Chat attributes the message sender differently depending on the type of
     * authentication that you use in your request.
     * The following image shows how Chat attributes a message when you use app
     * authentication. Chat displays the Chat app as the message
     * sender. The content of the message can contain text (`text`), cards
     * (`cardsV2`), and accessory widgets (`accessoryWidgets`).
     * ![Message sent with app
     * authentication](https://developers.google.com/workspace/chat/images/message-app-auth.svg)
     * The following image shows how Chat attributes a message when you use user
     * authentication. Chat displays the user as the message sender and attributes
     * the Chat app to the message by displaying its name. The content of message
     * can only contain text (`text`).
     * ![Message sent with user
     * authentication](https://developers.google.com/workspace/chat/images/message-user-auth.svg)
     * The maximum message size, including the message contents, is 32,000 bytes.
     * For
     * [webhook](https://developers.google.com/workspace/chat/quickstart/webhooks)
     * requests, the response doesn't contain the full message. The response only
     * populates the `name` and `thread.name` fields in addition to the
     * information that was in the request.
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<com.google.chat.v1.Message>
        createMessage(com.google.chat.v1.CreateMessageRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getCreateMessageMethod(), getCallOptions()), request);
    }

    /**
     *
     *
     * <pre>
     * Lists messages in a space that the caller is a member of, including
     * messages from blocked members and spaces. System messages, like those
     * announcing new space members, aren't included. If you list messages from a
     * space with no messages, the response is an empty object. When using a
     * REST/HTTP interface, the response contains an empty JSON object, `{}`.
     * For an example, see
     * [List
     * messages](https://developers.google.com/workspace/chat/api/guides/v1/messages/list).
     * Supports the following types of
     * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
     * - [App
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with [administrator
     * approval](https://support.google.com/a?p=chat-app-auth)
     * with the authorization scope:
     *     - `https://www.googleapis.com/auth/chat.app.messages.readonly`. When
     *     using this authentication scope, this method only returns public
     *     messages in a space. It doesn't include private messages.
     * - [User
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.messages.readonly`
     *     - `https://www.googleapis.com/auth/chat.messages`
     *     - `https://www.googleapis.com/auth/chat.import` (import mode spaces
     *     only)
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<
            com.google.chat.v1.ListMessagesResponse>
        listMessages(com.google.chat.v1.ListMessagesRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getListMessagesMethod(), getCallOptions()), request);
    }

    /**
     *
     *
     * <pre>
     * Lists memberships in a space. For an example, see [List users and Google
     * Chat apps in a
     * space](https://developers.google.com/workspace/chat/list-members). Listing
     * memberships with [app
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * lists memberships in spaces that the Chat app has
     * access to, but excludes Chat app memberships,
     * including its own. Listing memberships with
     * [User
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * lists memberships in spaces that the authenticated user has access to.
     * Supports the following types of
     * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
     * - [App
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.bot`
     *     - `https://www.googleapis.com/auth/chat.app.memberships` (requires
     *     [administrator approval](https://support.google.com/a?p=chat-app-auth))
     * - [User
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.memberships.readonly`
     *     - `https://www.googleapis.com/auth/chat.memberships`
     *     - `https://www.googleapis.com/auth/chat.import` (import mode spaces
     *     only)
     *     - User authentication grants administrator privileges when an
     *     administrator account authenticates, `use_admin_access` is `true`, and
     *     one of the following authorization scopes is used:
     *         - `https://www.googleapis.com/auth/chat.admin.memberships.readonly`
     *         - `https://www.googleapis.com/auth/chat.admin.memberships`
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<
            com.google.chat.v1.ListMembershipsResponse>
        listMemberships(com.google.chat.v1.ListMembershipsRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getListMembershipsMethod(), getCallOptions()), request);
    }

    /**
     *
     *
     * <pre>
     * Returns details about a membership. For an example, see
     * [Get details about a user's or Google Chat app's
     * membership](https://developers.google.com/workspace/chat/get-members).
     * Supports the following types of
     * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
     * - [App
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.bot`
     *     - `https://www.googleapis.com/auth/chat.app.memberships` (requires
     *     [administrator approval](https://support.google.com/a?p=chat-app-auth))
     * - [User
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.memberships.readonly`
     *     - `https://www.googleapis.com/auth/chat.memberships`
     *     - User authentication grants administrator privileges when an
     *     administrator account authenticates, `use_admin_access` is `true`, and
     *     one of the following authorization scopes is used:
     *         - `https://www.googleapis.com/auth/chat.admin.memberships.readonly`
     *         - `https://www.googleapis.com/auth/chat.admin.memberships`
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<com.google.chat.v1.Membership>
        getMembership(com.google.chat.v1.GetMembershipRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getGetMembershipMethod(), getCallOptions()), request);
    }

    /**
     *
     *
     * <pre>
     * Returns details about a message.
     * For an example, see [Get details about a
     * message](https://developers.google.com/workspace/chat/get-messages).
     * Supports the following types of
     * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
     * - [App
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.bot`: When using this
     *     authorization scope, this method returns details about a message the
     *     Chat app has access to, like direct messages and [slash
     *     commands](https://developers.google.com/workspace/chat/slash-commands)
     *     that invoke the Chat app.
     *     - `https://www.googleapis.com/auth/chat.app.messages.readonly`
     *     with [administrator
     *     approval](https://support.google.com/a?p=chat-app-auth).
     *     When using this authentication scope,
     *     this method returns details about a public message in a space.
     * - [User
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.messages.readonly`
     *     - `https://www.googleapis.com/auth/chat.messages`
     * Note: Might return a message from a blocked member or space.
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<com.google.chat.v1.Message>
        getMessage(com.google.chat.v1.GetMessageRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getGetMessageMethod(), getCallOptions()), request);
    }

    /**
     *
     *
     * <pre>
     * Updates a message. There's a difference between the `patch` and `update`
     * methods. The `patch`
     * method uses a `patch` request while the `update` method uses a `put`
     * request. We recommend using the `patch` method. For an example, see
     * [Update a
     * message](https://developers.google.com/workspace/chat/update-messages).
     * Supports the following types of
     * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
     * - [App
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with the authorization scope:
     *     - `https://www.googleapis.com/auth/chat.bot`
     * - [User
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.messages`
     *     - `https://www.googleapis.com/auth/chat.import` (import mode spaces
     *     only)
     * When using app authentication, requests can only update messages
     * created by the calling Chat app.
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<com.google.chat.v1.Message>
        updateMessage(com.google.chat.v1.UpdateMessageRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getUpdateMessageMethod(), getCallOptions()), request);
    }

    /**
     *
     *
     * <pre>
     * Deletes a message.
     * For an example, see [Delete a
     * message](https://developers.google.com/workspace/chat/delete-messages).
     * Supports the following types of
     * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
     * - [App
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with the authorization scope:
     *     - `https://www.googleapis.com/auth/chat.bot`
     * - [User
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.messages`
     *     - `https://www.googleapis.com/auth/chat.import` (import mode spaces
     *     only)
     * When using app authentication, requests can only delete messages
     * created by the calling Chat app.
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<com.google.protobuf.Empty>
        deleteMessage(com.google.chat.v1.DeleteMessageRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getDeleteMessageMethod(), getCallOptions()), request);
    }

    /**
     *
     *
     * <pre>
     * Searches for messages in Google Chat that the calling user has access to.
     * Returns a list of messages matching the search criteria.
     * To search across all spaces the user has access to, set `parent` to
     * `spaces/-`. Using any other value for `parent` results in an
     * `INVALID_ARGUMENT` error. The returned messages have their `name` field
     * populated with the full resource name, which includes the specific `space`
     * in which the message resides.
     * This API doesn't return all message types. The types of messages listed
     * below aren't included in the response. Use
     * [ListMessages][google.chat.v1.ChatService.ListMessages] to list all
     * messages.
     * - Private Messages that are visible to the authenticated user.
     * - Messages posted by Chat apps in spaces or group chats.
     * - Messages in a Chat app DM.
     * - Messages from blocked users.
     * - Messages in spaces that the caller has muted.
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following [authorization
     * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.messages.readonly`
     *   - `https://www.googleapis.com/auth/chat.messages`
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<
            com.google.chat.v1.SearchMessagesResponse>
        searchMessages(com.google.chat.v1.SearchMessagesRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getSearchMessagesMethod(), getCallOptions()), request);
    }

    /**
     *
     *
     * <pre>
     * Initiates a new stream message in a Google Chat space.
     * Requires [app
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with the authorization scope:
     *   - `https://www.googleapis.com/auth/chat.bot`
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<com.google.chat.v1.StreamMessage>
        createStreamMessage(com.google.chat.v1.CreateStreamMessageRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getCreateStreamMessageMethod(), getCallOptions()), request);
    }

    /**
     *
     *
     * <pre>
     * Appends content chunks to an existing stream message in a Google Chat
     * space.
     * Requires [app
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with the authorization scope:
     *   - `https://www.googleapis.com/auth/chat.bot`
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<com.google.chat.v1.StreamMessage>
        appendStreamMessageContent(com.google.chat.v1.AppendStreamMessageContentRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getAppendStreamMessageContentMethod(), getCallOptions()), request);
    }

    /**
     *
     *
     * <pre>
     * Updates fields in an active stream message in a Google Chat space.
     * Requires [app
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with the authorization scope:
     *   - `https://www.googleapis.com/auth/chat.bot`
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<com.google.chat.v1.StreamMessage>
        updateStreamMessage(com.google.chat.v1.UpdateStreamMessageRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getUpdateStreamMessageMethod(), getCallOptions()), request);
    }

    /**
     *
     *
     * <pre>
     * Commits an active stream message into a finalized message in a Google Chat
     * space.
     * Requires [app
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with the authorization scope:
     *   - `https://www.googleapis.com/auth/chat.bot`
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<
            com.google.chat.v1.CommitStreamMessageResponse>
        commitStreamMessage(com.google.chat.v1.CommitStreamMessageRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getCommitStreamMessageMethod(), getCallOptions()), request);
    }

    /**
     *
     *
     * <pre>
     * Deletes an active stream message in a Google Chat space.
     * Requires [app
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with the authorization scope:
     *   - `https://www.googleapis.com/auth/chat.bot`
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<com.google.protobuf.Empty>
        deleteStreamMessage(com.google.chat.v1.DeleteStreamMessageRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getDeleteStreamMessageMethod(), getCallOptions()), request);
    }

    /**
     *
     *
     * <pre>
     * Gets the metadata of a message attachment. The attachment data is fetched
     * using the [media
     * API](https://developers.google.com/workspace/chat/api/reference/rest/v1/media/download).
     * For an example, see
     * [Get metadata about a message
     * attachment](https://developers.google.com/workspace/chat/get-media-attachments).
     * Requires [app
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with the [authorization
     * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.bot`
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<com.google.chat.v1.Attachment>
        getAttachment(com.google.chat.v1.GetAttachmentRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getGetAttachmentMethod(), getCallOptions()), request);
    }

    /**
     *
     *
     * <pre>
     * Uploads an attachment. For an example, see
     * [Upload media as a file
     * attachment](https://developers.google.com/workspace/chat/upload-media-attachments).
     * Supports the following types of
     * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
     * - [App
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with the authorization scope:
     *     - `https://www.googleapis.com/auth/chat.bot`
     * - [User
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.messages.create`
     *     - `https://www.googleapis.com/auth/chat.messages`
     *     - `https://www.googleapis.com/auth/chat.import` (import mode spaces
     *     only)
     * App authentication is only supported for private apps, which are Chat apps
     * that aren't published publicly to the Google Workspace Marketplace and are
     * only available to a single Google Workspace organization. Private apps can
     * only upload attachments to spaces and direct messages that belong to that
     * organization and don't allow external users.
     * You can upload attachments up to 200 MB. Certain file types aren't
     * supported. For details, see [File types blocked by Google
     * Chat](https://support.google.com/chat/answer/7651457?&amp;co=GENIE.Platform%3DDesktop#File%20types%20blocked%20in%20Google%20Chat).
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<
            com.google.chat.v1.UploadAttachmentResponse>
        uploadAttachment(com.google.chat.v1.UploadAttachmentRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getUploadAttachmentMethod(), getCallOptions()), request);
    }

    /**
     *
     *
     * <pre>
     * Lists spaces the caller is a member of. Group chats and DMs aren't listed
     * until the first message is sent. For an example, see
     * [List
     * spaces](https://developers.google.com/workspace/chat/list-spaces).
     * Supports the following types of
     * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
     * - [App
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with the authorization scope:
     *     - `https://www.googleapis.com/auth/chat.bot`
     * - [User
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.spaces.readonly`
     *     - `https://www.googleapis.com/auth/chat.spaces`
     * To list all named spaces by Google Workspace organization, use the
     * [`spaces.search()`](https://developers.google.com/workspace/chat/api/reference/rest/v1/spaces/search)
     * method using Workspace administrator privileges instead.
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<com.google.chat.v1.ListSpacesResponse>
        listSpaces(com.google.chat.v1.ListSpacesRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getListSpacesMethod(), getCallOptions()), request);
    }

    /**
     *
     *
     * <pre>
     * Returns a list of spaces in a Google Workspace organization. For an
     * example, see [Search for and manage
     * spaces](https://developers.google.com/workspace/chat/search-manage-admin).
     * When `use_admin_access` is set to `false`, the results are limited to
     * spaces where the calling user is a joined member. To search with
     * administrator privileges, set `use_admin_access` to `true`.
     * Supports the following types of
     * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
     * - [User
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.spaces.readonly`
     *     - `https://www.googleapis.com/auth/chat.spaces`
     * - [User
     * authentication with administrator
     * privileges](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user#admin-privileges)
     * and one of the following [authorization
     * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *     - `https://www.googleapis.com/auth/chat.admin.spaces.readonly`
     *     - `https://www.googleapis.com/auth/chat.admin.spaces`
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<
            com.google.chat.v1.SearchSpacesResponse>
        searchSpaces(com.google.chat.v1.SearchSpacesRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getSearchSpacesMethod(), getCallOptions()), request);
    }

    /**
     *
     *
     * <pre>
     * Returns details about a space. For an example, see
     * [Get details about a
     * space](https://developers.google.com/workspace/chat/get-spaces).
     * Supports the following types of
     * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
     * - [App
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.bot`
     *     - `https://www.googleapis.com/auth/chat.app.spaces` with [administrator
     *     approval](https://support.google.com/a?p=chat-app-auth)
     * - [User
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.spaces.readonly`
     *     - `https://www.googleapis.com/auth/chat.spaces`
     *     - User authentication grants administrator privileges when an
     *     administrator account authenticates, `use_admin_access` is `true`, and
     *     one of the following authorization scopes is used:
     *         - `https://www.googleapis.com/auth/chat.admin.spaces.readonly`
     *         - `https://www.googleapis.com/auth/chat.admin.spaces`
     * App authentication has the following limitations:
     * - `space.access_settings` is only populated when using the
     * `chat.app.spaces` scope.
     * - `space.predefind_permission_settings` and `space.permission_settings` are
     * only populated when using the `chat.app.spaces` scope, and only for
     * spaces the app created.
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<com.google.chat.v1.Space> getSpace(
        com.google.chat.v1.GetSpaceRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getGetSpaceMethod(), getCallOptions()), request);
    }

    /**
     *
     *
     * <pre>
     * Creates a space. Can be used to create a named space, or a
     * group chat in `Import mode`. For an example, see [Create a
     * space](https://developers.google.com/workspace/chat/create-spaces).
     * Supports the following types of
     * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
     * - [App
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with [administrator approval](https://support.google.com/a?p=chat-app-auth)
     * and one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.app.spaces.create`
     *     - `https://www.googleapis.com/auth/chat.app.spaces`
     * - [User
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.spaces.create`
     *     - `https://www.googleapis.com/auth/chat.spaces`
     *     - `https://www.googleapis.com/auth/chat.import` (import mode spaces
     *     only)
     * When authenticating as an app, the `space.customer` field must be set in
     * the request.
     * When authenticating as an app, the Chat app is added as a member of the
     * space. However, unlike human authentication, the Chat app is not added as a
     * space manager. By default, the Chat app can be removed from the space by
     * all space members. To allow only space managers to remove the app from a
     * space, set `space.permission_settings.manage_apps` to `managers_allowed`.
     * Space membership upon creation depends on whether the space is created in
     * `Import mode`:
     * * **Import mode:** No members are created.
     * * **All other modes:**  The calling user is added as a member. This is:
     *     * The app itself when using app authentication.
     *     * The human user when using user authentication.
     *  If you receive the error message `ALREADY_EXISTS` when creating
     *  a space, try a different `displayName`. An existing space within
     *  the Google Workspace organization might already use this display name.
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<com.google.chat.v1.Space> createSpace(
        com.google.chat.v1.CreateSpaceRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getCreateSpaceMethod(), getCallOptions()), request);
    }

    /**
     *
     *
     * <pre>
     * Creates a space and adds specified users to it. The calling user is
     * automatically added to the space, and shouldn't be specified as a
     * membership in the request. For an example, see
     * [Set up a space with initial
     * members](https://developers.google.com/workspace/chat/set-up-spaces).
     * To specify the human members to add, add memberships with the appropriate
     * `membership.member.name`. To add a human user, use `users/{user}`, where
     * `{user}` can be the email address for the user. For users in the same
     * Workspace organization `{user}` can also be the `id` for the person from
     * the People API, or the `id` for the user in the Directory API. For example,
     * if the People API Person profile ID for `user&#64;example.com` is `123456789`,
     * you can add the user to the space by setting the `membership.member.name`
     * to `users/user&#64;example.com` or `users/123456789`.
     * To specify the Google groups to add, add memberships with the
     * appropriate `membership.group_member.name`. To add or invite a Google
     * group, use `groups/{group}`, where `{group}` is the `id` for the group from
     * the Cloud Identity Groups API. For example, you can use [Cloud Identity
     * Groups lookup
     * API](https://cloud.google.com/identity/docs/reference/rest/v1/groups/lookup)
     * to retrieve the ID `123456789` for group email `group&#64;example.com`, then
     * you can add the group to the space by setting the
     * `membership.group_member.name` to `groups/123456789`. Group email is not
     * supported, and Google groups can only be added as members in named spaces.
     * For a named space or group chat, if the caller blocks, or is blocked
     * by some members, or doesn't have permission to add some members, then
     * those members aren't added to the created space.
     * To create a direct message (DM) between the calling user and another human
     * user, specify exactly one membership to represent the human user. If
     * one user blocks the other, the request fails and the DM isn't created.
     * To create a DM between the calling user and the calling app, set
     * `Space.singleUserBotDm` to `true` and don't specify any memberships. You
     * can only use this method to set up a DM with the calling app. To add the
     * calling app as a member of a space or an existing DM between two human
     * users, see
     * [Invite or add a user or app to a
     * space](https://developers.google.com/workspace/chat/create-members).
     * If a DM already exists between two users, even when one user blocks the
     * other at the time a request is made, then the existing DM is returned.
     * Spaces with threaded replies aren't supported. If you receive the error
     * message `ALREADY_EXISTS` when setting up a space, try a different
     * `displayName`. An existing space within the Google Workspace organization
     * might already use this display name.
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following [authorization
     * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.spaces.create`
     *   - `https://www.googleapis.com/auth/chat.spaces`
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<com.google.chat.v1.Space> setUpSpace(
        com.google.chat.v1.SetUpSpaceRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getSetUpSpaceMethod(), getCallOptions()), request);
    }

    /**
     *
     *
     * <pre>
     * Updates a space. For an example, see
     * [Update a
     * space](https://developers.google.com/workspace/chat/update-spaces).
     * If you're updating the `displayName` field and receive the error message
     * `ALREADY_EXISTS`, try a different display name.. An existing space within
     * the Google Workspace organization might already use this display name.
     * Supports the following types of
     * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
     * - [App
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with [administrator approval](https://support.google.com/a?p=chat-app-auth)
     * and one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.app.spaces`
     * - [User
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.spaces`
     *     - `https://www.googleapis.com/auth/chat.import` (import mode spaces
     *     only)
     *     - User authentication grants administrator privileges when an
     *     administrator account authenticates, `use_admin_access` is `true`, and
     *     the following authorization scopes is used:
     *         - `https://www.googleapis.com/auth/chat.admin.spaces`
     * App authentication has the following limitations:
     * - To update either `space.predefined_permission_settings` or
     * `space.permission_settings`, the app must be the space creator.
     * - Updating the `space.access_settings.audience` is not supported for app
     * authentication.
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<com.google.chat.v1.Space> updateSpace(
        com.google.chat.v1.UpdateSpaceRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getUpdateSpaceMethod(), getCallOptions()), request);
    }

    /**
     *
     *
     * <pre>
     * Deletes a named space. Always performs a cascading delete, which means
     * that the space's child resources—like messages posted in the space and
     * memberships in the space—are also deleted. For an example, see
     * [Delete a
     * space](https://developers.google.com/workspace/chat/delete-spaces).
     * Supports the following types of
     * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
     * - [App
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with [administrator
     * approval](https://support.google.com/a?p=chat-app-auth) and the
     * authorization scope:
     *     - `https://www.googleapis.com/auth/chat.app.delete` (only in
     *     spaces the app created)
     * - [User
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.delete`
     *     - `https://www.googleapis.com/auth/chat.import` (import mode spaces
     *     only)
     *     - User authentication grants administrator privileges when an
     *     administrator account authenticates, `use_admin_access` is `true`, and
     *     the following authorization scope is used:
     *         - `https://www.googleapis.com/auth/chat.admin.delete`
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<com.google.protobuf.Empty>
        deleteSpace(com.google.chat.v1.DeleteSpaceRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getDeleteSpaceMethod(), getCallOptions()), request);
    }

    /**
     *
     *
     * <pre>
     * Completes the
     * [import process](https://developers.google.com/workspace/chat/import-data)
     * for the specified space and makes it visible to users.
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * and domain-wide delegation with the [authorization
     * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.import`
     * For more information, see [Authorize Google
     * Chat apps to import
     * data](https://developers.google.com/workspace/chat/authorize-import).
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<
            com.google.chat.v1.CompleteImportSpaceResponse>
        completeImportSpace(com.google.chat.v1.CompleteImportSpaceRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getCompleteImportSpaceMethod(), getCallOptions()), request);
    }

    /**
     *
     *
     * <pre>
     * Returns the existing direct message with the specified user. If no direct
     * message space is found, returns a `404 NOT_FOUND` error. For an example,
     * see
     * [Find a direct message](/chat/api/guides/v1/spaces/find-direct-message).
     * With [app
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app),
     * returns the direct message space between the specified user and the calling
     * Chat app.
     * With [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user),
     * returns the direct message space between the specified user and the
     * authenticated user.
     * Supports the following types of
     * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
     * - [App
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with the authorization scope:
     *     - `https://www.googleapis.com/auth/chat.bot`
     * - [User
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.spaces.readonly`
     *     - `https://www.googleapis.com/auth/chat.spaces`
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<com.google.chat.v1.Space>
        findDirectMessage(com.google.chat.v1.FindDirectMessageRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getFindDirectMessageMethod(), getCallOptions()), request);
    }

    /**
     *
     *
     * <pre>
     * Returns all spaces with `spaceType == GROUP_CHAT`, whose
     * human memberships contain exactly the calling user, and the users specified
     * in `FindGroupChatsRequest.users`. Only members that have joined the
     * conversation are supported. For an example, see [Find group
     * chats](https://developers.google.com/workspace/chat/find-group-chats).
     * If the calling user blocks, or is blocked by, some users, and no spaces
     * with the entire specified set of users are found, this method returns
     * spaces that don't include the blocked or blocking users.
     * The specified set of users must contain only human (non-app) memberships.
     * A request that contains non-human users doesn't return any spaces.
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following [authorization
     * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.memberships.readonly`
     *   - `https://www.googleapis.com/auth/chat.memberships`
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<
            com.google.chat.v1.FindGroupChatsResponse>
        findGroupChats(com.google.chat.v1.FindGroupChatsRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getFindGroupChatsMethod(), getCallOptions()), request);
    }

    /**
     *
     *
     * <pre>
     * Creates a membership for the calling Chat app, a user, or a Google Group.
     * Creating memberships for other Chat apps isn't supported.
     * When creating a membership, if the specified member has their auto-accept
     * policy turned off, then they're invited, and must accept the space
     * invitation before joining. Otherwise, creating a membership adds the member
     * directly to the specified space.
     * Supports the following types of
     * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
     * - [App
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with [administrator approval](https://support.google.com/a?p=chat-app-auth)
     * and the authorization scope:
     *     - `https://www.googleapis.com/auth/chat.app.memberships`
     * - [User
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.memberships`
     *     - `https://www.googleapis.com/auth/chat.memberships.app` (to add the
     *     calling app to the space)
     *     - `https://www.googleapis.com/auth/chat.import` (import mode spaces
     *     only)
     *     - User authentication grants administrator privileges when an
     *     administrator account authenticates, `use_admin_access` is `true`, and
     *     the following authorization scope is used:
     *         - `https://www.googleapis.com/auth/chat.admin.memberships`
     * App authentication is not supported for the following use cases:
     * - Inviting users external to the Workspace organization that owns the
     * space.
     * - Adding a Google Group to a space.
     * - Adding a Chat app to a space.
     * For example usage, see:
     * - [Invite or add a user to a
     * space](https://developers.google.com/workspace/chat/create-members#create-user-membership).
     * - [Invite or add a Google Group to a
     * space](https://developers.google.com/workspace/chat/create-members#create-group-membership).
     * - [Add the Chat app to a
     * space](https://developers.google.com/workspace/chat/create-members#create-membership-calling-api).
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<com.google.chat.v1.Membership>
        createMembership(com.google.chat.v1.CreateMembershipRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getCreateMembershipMethod(), getCallOptions()), request);
    }

    /**
     *
     *
     * <pre>
     * Updates a membership. For an example, see [Update a user's membership in
     * a space](https://developers.google.com/workspace/chat/update-members).
     * Supports the following types of
     * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
     * - [App
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with [administrator
     * approval](https://support.google.com/a?p=chat-app-auth) and the
     * authorization scope:
     *     - `https://www.googleapis.com/auth/chat.app.memberships` (only in
     *     spaces the app created)
     * - [User
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.memberships`
     *     - `https://www.googleapis.com/auth/chat.import` (import mode spaces
     *     only)
     *     - User authentication grants administrator privileges when an
     *     administrator account authenticates, `use_admin_access` is `true`, and
     *     the following authorization scope is used:
     *         - `https://www.googleapis.com/auth/chat.admin.memberships`
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<com.google.chat.v1.Membership>
        updateMembership(com.google.chat.v1.UpdateMembershipRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getUpdateMembershipMethod(), getCallOptions()), request);
    }

    /**
     *
     *
     * <pre>
     * Deletes a membership. For an example, see
     * [Remove a user or a Google Chat app from a
     * space](https://developers.google.com/workspace/chat/delete-members).
     * Supports the following types of
     * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
     * - [App
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with [administrator approval](https://support.google.com/a?p=chat-app-auth)
     * and the authorization scope:
     *     - `https://www.googleapis.com/auth/chat.app.memberships`
     * - [User
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.memberships`
     *     - `https://www.googleapis.com/auth/chat.memberships.app` (to remove
     *     the calling app from the space)
     *     - `https://www.googleapis.com/auth/chat.import` (import mode spaces
     *     only)
     *     - User authentication grants administrator privileges when an
     *     administrator account authenticates, `use_admin_access` is `true`, and
     *     the following authorization scope is used:
     *         - `https://www.googleapis.com/auth/chat.admin.memberships`
     * App authentication is not supported for the following use cases:
     * - Removing a Google Group from a space.
     * - Removing a Chat app from a space.
     * To delete memberships for space managers, the requester
     * must be a space manager. If you're using [app
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * the Chat app must be the space creator.
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<com.google.chat.v1.Membership>
        deleteMembership(com.google.chat.v1.DeleteMembershipRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getDeleteMembershipMethod(), getCallOptions()), request);
    }

    /**
     *
     *
     * <pre>
     * Creates a reaction and adds it to a message. For an example, see
     * [Add a reaction to a
     * message](https://developers.google.com/workspace/chat/create-reactions).
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following [authorization
     * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.messages.reactions.create`
     *   - `https://www.googleapis.com/auth/chat.messages.reactions`
     *   - `https://www.googleapis.com/auth/chat.messages`
     *   - `https://www.googleapis.com/auth/chat.import` (import mode spaces only)
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<com.google.chat.v1.Reaction>
        createReaction(com.google.chat.v1.CreateReactionRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getCreateReactionMethod(), getCallOptions()), request);
    }

    /**
     *
     *
     * <pre>
     * Lists reactions to a message. For an example, see
     * [List reactions for a
     * message](https://developers.google.com/workspace/chat/list-reactions).
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following [authorization
     * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.messages.reactions.readonly`
     *   - `https://www.googleapis.com/auth/chat.messages.reactions`
     *   - `https://www.googleapis.com/auth/chat.messages.readonly`
     *   - `https://www.googleapis.com/auth/chat.messages`
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<
            com.google.chat.v1.ListReactionsResponse>
        listReactions(com.google.chat.v1.ListReactionsRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getListReactionsMethod(), getCallOptions()), request);
    }

    /**
     *
     *
     * <pre>
     * Deletes a reaction to a message. For an example, see
     * [Delete a
     * reaction](https://developers.google.com/workspace/chat/delete-reactions).
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following [authorization
     * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.messages.reactions`
     *   - `https://www.googleapis.com/auth/chat.messages`
     *   - `https://www.googleapis.com/auth/chat.import` (import mode spaces only)
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<com.google.protobuf.Empty>
        deleteReaction(com.google.chat.v1.DeleteReactionRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getDeleteReactionMethod(), getCallOptions()), request);
    }

    /**
     *
     *
     * <pre>
     * Lists message pins in a space. Users can pin important messages in spaces
     * for easy access. For more information, see [Pin or unpin a conversation in
     * Google Chat](https://support.google.com/chat/answer/15622437).
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following [authorization
     * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.spaces.pins.readonly`
     *   - `https://www.googleapis.com/auth/chat.spaces.pins`
     *   - `https://www.googleapis.com/auth/chat.spaces.readonly`
     *   - `https://www.googleapis.com/auth/chat.spaces`
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<
            com.google.chat.v1.ListMessagePinsResponse>
        listMessagePins(com.google.chat.v1.ListMessagePinsRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getListMessagePinsMethod(), getCallOptions()), request);
    }

    /**
     *
     *
     * <pre>
     * Creates a message pin.
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following [authorization
     * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.spaces.pins`
     *   - `https://www.googleapis.com/auth/chat.spaces`
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<com.google.chat.v1.MessagePin>
        createMessagePin(com.google.chat.v1.CreateMessagePinRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getCreateMessagePinMethod(), getCallOptions()), request);
    }

    /**
     *
     *
     * <pre>
     * Deletes a message pin.
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following [authorization
     * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.spaces.pins`
     *   - `https://www.googleapis.com/auth/chat.spaces`
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<com.google.protobuf.Empty>
        deleteMessagePin(com.google.chat.v1.DeleteMessagePinRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getDeleteMessagePinMethod(), getCallOptions()), request);
    }

    /**
     *
     *
     * <pre>
     * Creates a custom emoji.
     * Custom emojis are only available for Google Workspace accounts, and the
     * administrator must turn custom emojis on for the organization. For more
     * information, see [Learn about custom emojis in Google
     * Chat](https://support.google.com/chat/answer/12800149) and
     * [Manage custom emoji
     * permissions](https://support.google.com/a/answer/12850085).
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with the [authorization
     * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.customemojis`
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<com.google.chat.v1.CustomEmoji>
        createCustomEmoji(com.google.chat.v1.CreateCustomEmojiRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getCreateCustomEmojiMethod(), getCallOptions()), request);
    }

    /**
     *
     *
     * <pre>
     * Returns details about a custom emoji.
     * Custom emojis are only available for Google Workspace accounts, and the
     * administrator must turn custom emojis on for the organization. For more
     * information, see [Learn about custom emojis in Google
     * Chat](https://support.google.com/chat/answer/12800149) and
     * [Manage custom emoji
     * permissions](https://support.google.com/a/answer/12850085).
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following [authorization
     * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.customemojis.readonly`
     *   - `https://www.googleapis.com/auth/chat.customemojis`
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<com.google.chat.v1.CustomEmoji>
        getCustomEmoji(com.google.chat.v1.GetCustomEmojiRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getGetCustomEmojiMethod(), getCallOptions()), request);
    }

    /**
     *
     *
     * <pre>
     * Lists custom emojis visible to the authenticated user.
     * Custom emojis are only available for Google Workspace accounts, and the
     * administrator must turn custom emojis on for the organization. For more
     * information, see [Learn about custom emojis in Google
     * Chat](https://support.google.com/chat/answer/12800149) and
     * [Manage custom emoji
     * permissions](https://support.google.com/a/answer/12850085).
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following [authorization
     * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.customemojis.readonly`
     *   - `https://www.googleapis.com/auth/chat.customemojis`
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<
            com.google.chat.v1.ListCustomEmojisResponse>
        listCustomEmojis(com.google.chat.v1.ListCustomEmojisRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getListCustomEmojisMethod(), getCallOptions()), request);
    }

    /**
     *
     *
     * <pre>
     * Deletes a custom emoji. By default, users can only delete custom emoji they
     * created. [Emoji managers](https://support.google.com/a/answer/12850085)
     * assigned by the administrator can delete any custom emoji in the
     * organization. See [Learn about custom emojis in Google
     * Chat](https://support.google.com/chat/answer/12800149).
     * Custom emojis are only available for Google Workspace accounts, and the
     * administrator must turn custom emojis on for the organization. For more
     * information, see [Learn about custom emojis in Google
     * Chat](https://support.google.com/chat/answer/12800149) and
     * [Manage custom emoji
     * permissions](https://support.google.com/a/answer/12850085).
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with the [authorization
     * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.customemojis`
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<com.google.protobuf.Empty>
        deleteCustomEmoji(com.google.chat.v1.DeleteCustomEmojiRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getDeleteCustomEmojiMethod(), getCallOptions()), request);
    }

    /**
     *
     *
     * <pre>
     * Returns details about a user's read state within a space, used to identify
     * read and unread messages. For an example, see [Get details about a user's
     * space read
     * state](https://developers.google.com/workspace/chat/get-space-read-state).
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following [authorization
     * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.users.readstate.readonly`
     *   - `https://www.googleapis.com/auth/chat.users.readstate`
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<com.google.chat.v1.SpaceReadState>
        getSpaceReadState(com.google.chat.v1.GetSpaceReadStateRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getGetSpaceReadStateMethod(), getCallOptions()), request);
    }

    /**
     *
     *
     * <pre>
     * Updates a user's read state within a space, used to identify read and
     * unread messages. For an example, see [Update a user's space read
     * state](https://developers.google.com/workspace/chat/update-space-read-state).
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with the [authorization
     * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.users.readstate`
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<com.google.chat.v1.SpaceReadState>
        updateSpaceReadState(com.google.chat.v1.UpdateSpaceReadStateRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getUpdateSpaceReadStateMethod(), getCallOptions()), request);
    }

    /**
     *
     *
     * <pre>
     * Updates a user's read state within a thread, used to identify read and
     * unread messages. For an example, see [Update a user's thread read
     * state](https://developers.google.com/workspace/chat/update-thread-read-state).
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with the [authorization
     * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.users.readstate`
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<com.google.chat.v1.ThreadReadState>
        updateThreadReadState(com.google.chat.v1.UpdateThreadReadStateRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getUpdateThreadReadStateMethod(), getCallOptions()), request);
    }

    /**
     *
     *
     * <pre>
     * Returns details about a user's read state within a thread, used to identify
     * read and unread messages. For an example, see [Get details about a user's
     * thread read
     * state](https://developers.google.com/workspace/chat/get-thread-read-state).
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following [authorization
     * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.users.readstate.readonly`
     *   - `https://www.googleapis.com/auth/chat.users.readstate`
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<com.google.chat.v1.ThreadReadState>
        getThreadReadState(com.google.chat.v1.GetThreadReadStateRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getGetThreadReadStateMethod(), getCallOptions()), request);
    }

    /**
     *
     *
     * <pre>
     * Gets details about a thread in a 1:1 App DM space.
     * Supports the following types of
     * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
     * - [App
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with the authorization scope:
     *     - `https://www.googleapis.com/auth/chat.bot`
     * Only supported in 1:1 App DM spaces. Calls in other space types or using
     * user authentication will return an error.
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<com.google.chat.v1.Thread> getThread(
        com.google.chat.v1.GetThreadRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getGetThreadMethod(), getCallOptions()), request);
    }

    /**
     *
     *
     * <pre>
     * Updates a thread in a 1:1 App DM space.
     * Supports the following types of
     * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
     * - [App
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with the authorization scope:
     *     - `https://www.googleapis.com/auth/chat.bot`
     * Only supported in 1:1 App DM spaces. Calls in other space types or using
     * user authentication will return an error.
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<com.google.chat.v1.Thread>
        updateThread(com.google.chat.v1.UpdateThreadRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getUpdateThreadMethod(), getCallOptions()), request);
    }

    /**
     *
     *
     * <pre>
     * Lists threads in a 1:1 App DM space.
     * Supports the following types of
     * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize):
     * - [App
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with the authorization scope:
     *     - `https://www.googleapis.com/auth/chat.bot`
     * Only supported in 1:1 App DM spaces. Calls in other space types or using
     * user authentication will return an error.
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<
            com.google.chat.v1.ListThreadsResponse>
        listThreads(com.google.chat.v1.ListThreadsRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getListThreadsMethod(), getCallOptions()), request);
    }

    /**
     *
     *
     * <pre>
     * Returns availability information for a human user in Google Chat. For
     * example, this can be used to check if a user is online or away, or to
     * retrieve their custom status message.
     * This method only retrieves the authenticated user's availability.
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following [authorization
     * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.users.availability.readonly`
     *   - `https://www.googleapis.com/auth/chat.users.availability`
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<com.google.chat.v1.Availability>
        getAvailability(com.google.chat.v1.GetAvailabilityRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getGetAvailabilityMethod(), getCallOptions()), request);
    }

    /**
     *
     *
     * <pre>
     * Marks user as `ACTIVE` in Google Chat.
     * Sets the user's availability state to `ACTIVE`. The `ACTIVE` state
     * lasts until the specified expiration, at which point the user's state
     * becomes `AWAY`. Note that if the user is actively using Chat, the `ACTIVE`
     * state duration may extend beyond the provided expiration.
     * This method only updates the authenticated user's availability.
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with [authorization
     * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.users.availability`
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<com.google.chat.v1.Availability>
        markAsActive(com.google.chat.v1.MarkAsActiveRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getMarkAsActiveMethod(), getCallOptions()), request);
    }

    /**
     *
     *
     * <pre>
     * Marks user as `AWAY` in Google Chat.
     * Sets the user's state to away and is not affected by the user's
     * activity.
     * This method only updates the authenticated user's availability.
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with [authorization
     * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.users.availability`
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<com.google.chat.v1.Availability>
        markAsAway(com.google.chat.v1.MarkAsAwayRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getMarkAsAwayMethod(), getCallOptions()), request);
    }

    /**
     *
     *
     * <pre>
     * Marks user as `DO_NOT_DISTURB` in Google Chat.
     * Sets a user's availability state to `DO_NOT_DISTURB` until a specified
     * expiration time.
     * When in `DO_NOT_DISTURB`, users typically won't receive notifications.
     * This method only updates the authenticated user's availability.
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with [authorization
     * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.users.availability`
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<com.google.chat.v1.Availability>
        markAsDoNotDisturb(com.google.chat.v1.MarkAsDoNotDisturbRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getMarkAsDoNotDisturbMethod(), getCallOptions()), request);
    }

    /**
     *
     *
     * <pre>
     * Updates availability information for a human user. Only the `custom_status`
     * field can be updated through this method.
     * This method only updates the authenticated user's availability.
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following [authorization
     * scopes](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.users.availability`
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<com.google.chat.v1.Availability>
        updateAvailability(com.google.chat.v1.UpdateAvailabilityRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getUpdateAvailabilityMethod(), getCallOptions()), request);
    }

    /**
     *
     *
     * <pre>
     * Returns an event from a Google Chat space. The [event
     * payload](https://developers.google.com/workspace/chat/api/reference/rest/v1/spaces.spaceEvents#SpaceEvent.FIELDS.oneof_payload)
     * contains the most recent version of the resource that changed. For example,
     * if you request an event about a new message but the message was later
     * updated, the server returns the updated `Message` resource in the event
     * payload.
     * Note: The `permissionSettings` field is not returned in the Space
     * object of the Space event data for this request.
     * Supports the following types of
     * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize)
     * with an
     * [authorization
     * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes)
     * appropriate for reading the requested data:
     * - [App
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with [administrator
     * approval](https://support.google.com/a?p=chat-app-auth)
     * with one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.app.spaces`
     *     - `https://www.googleapis.com/auth/chat.app.spaces.readonly`
     *     - `https://www.googleapis.com/auth/chat.app.messages.readonly`
     *     - `https://www.googleapis.com/auth/chat.app.memberships`
     *     - `https://www.googleapis.com/auth/chat.app.memberships.readonly`
     * - [User
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.spaces.readonly`
     *     - `https://www.googleapis.com/auth/chat.spaces`
     *     - `https://www.googleapis.com/auth/chat.messages.readonly`
     *     - `https://www.googleapis.com/auth/chat.messages`
     *     - `https://www.googleapis.com/auth/chat.messages.reactions.readonly`
     *     - `https://www.googleapis.com/auth/chat.messages.reactions`
     *     - `https://www.googleapis.com/auth/chat.memberships.readonly`
     *     - `https://www.googleapis.com/auth/chat.memberships`
     * To get an event, the authenticated caller must be a member of the space.
     * For an example, see [Get details about an
     * event from a Google Chat
     * space](https://developers.google.com/workspace/chat/get-space-event).
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<com.google.chat.v1.SpaceEvent>
        getSpaceEvent(com.google.chat.v1.GetSpaceEventRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getGetSpaceEventMethod(), getCallOptions()), request);
    }

    /**
     *
     *
     * <pre>
     * Lists events from a Google Chat space. For each event, the
     * [payload](https://developers.google.com/workspace/chat/api/reference/rest/v1/spaces.spaceEvents#SpaceEvent.FIELDS.oneof_payload)
     * contains the most recent version of the Chat resource. For example, if you
     * list events about new space members, the server returns `Membership`
     * resources that contain the latest membership details. If new members were
     * removed during the requested period, the event payload contains an empty
     * `Membership` resource.
     * Supports the following types of
     * [authentication](https://developers.google.com/workspace/chat/authenticate-authorize)
     * with an
     * [authorization
     * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes)
     * appropriate for reading the requested data:
     * - [App
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with [administrator
     * approval](https://support.google.com/a?p=chat-app-auth)
     * with one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.app.spaces`
     *     - `https://www.googleapis.com/auth/chat.app.spaces.readonly`
     *     - `https://www.googleapis.com/auth/chat.app.messages.readonly`
     *     - `https://www.googleapis.com/auth/chat.app.memberships`
     *     - `https://www.googleapis.com/auth/chat.app.memberships.readonly`
     * - [User
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with one of the following authorization scopes:
     *     - `https://www.googleapis.com/auth/chat.spaces.readonly`
     *     - `https://www.googleapis.com/auth/chat.spaces`
     *     - `https://www.googleapis.com/auth/chat.messages.readonly`
     *     - `https://www.googleapis.com/auth/chat.messages`
     *     - `https://www.googleapis.com/auth/chat.messages.reactions.readonly`
     *     - `https://www.googleapis.com/auth/chat.messages.reactions`
     *     - `https://www.googleapis.com/auth/chat.memberships.readonly`
     *     - `https://www.googleapis.com/auth/chat.memberships`
     * To list events, the authenticated caller must be a member of the space.
     * For an example, see [List events from a Google Chat
     * space](https://developers.google.com/workspace/chat/list-space-events).
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<
            com.google.chat.v1.ListSpaceEventsResponse>
        listSpaceEvents(com.google.chat.v1.ListSpaceEventsRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getListSpaceEventsMethod(), getCallOptions()), request);
    }

    /**
     *
     *
     * <pre>
     * Gets the space notification setting. For an example, see [Get the
     * caller's space notification
     * setting](https://developers.google.com/workspace/chat/get-space-notification-setting).
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with the [authorization
     * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.users.spacesettings`
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<
            com.google.chat.v1.SpaceNotificationSetting>
        getSpaceNotificationSetting(com.google.chat.v1.GetSpaceNotificationSettingRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getGetSpaceNotificationSettingMethod(), getCallOptions()), request);
    }

    /**
     *
     *
     * <pre>
     * Updates the space notification setting. For an example, see [Update
     * the caller's space notification
     * setting](https://developers.google.com/workspace/chat/update-space-notification-setting).
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with the [authorization
     * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.users.spacesettings`
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<
            com.google.chat.v1.SpaceNotificationSetting>
        updateSpaceNotificationSetting(
            com.google.chat.v1.UpdateSpaceNotificationSettingRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getUpdateSpaceNotificationSettingMethod(), getCallOptions()),
          request);
    }

    /**
     *
     *
     * <pre>
     * Creates a section in Google Chat. Sections help users group conversations
     * and customize the list of spaces displayed in Chat navigation panel. Only
     * sections of type `CUSTOM_SECTION` can be created. For details, see [Create
     * and organize sections in Google
     * Chat](https://support.google.com/chat/answer/16059854).
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with the [authorization
     * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.users.sections`
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<com.google.chat.v1.Section>
        createSection(com.google.chat.v1.CreateSectionRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getCreateSectionMethod(), getCallOptions()), request);
    }

    /**
     *
     *
     * <pre>
     * Deletes a section of type `CUSTOM_SECTION`.
     * If the section contains items, such as spaces, the items are moved to
     * Google Chat's default sections and are not deleted.
     * For details, see [Create and organize sections in Google
     * Chat](https://support.google.com/chat/answer/16059854).
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with the [authorization
     * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.users.sections`
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<com.google.protobuf.Empty>
        deleteSection(com.google.chat.v1.DeleteSectionRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getDeleteSectionMethod(), getCallOptions()), request);
    }

    /**
     *
     *
     * <pre>
     * Updates a section. Only sections of type `CUSTOM_SECTION` can be updated.
     * For details, see [Create and organize sections in Google
     * Chat](https://support.google.com/chat/answer/16059854).
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with the [authorization
     * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.users.sections`
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<com.google.chat.v1.Section>
        updateSection(com.google.chat.v1.UpdateSectionRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getUpdateSectionMethod(), getCallOptions()), request);
    }

    /**
     *
     *
     * <pre>
     * Lists sections available to the Chat user. Sections help users group their
     * conversations and customize the list of spaces displayed in Chat
     * navigation panel. For details, see [Create and organize sections in Google
     * Chat](https://support.google.com/chat/answer/16059854).
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with the [authorization
     * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.users.sections`
     *   - `https://www.googleapis.com/auth/chat.users.sections.readonly`
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<
            com.google.chat.v1.ListSectionsResponse>
        listSections(com.google.chat.v1.ListSectionsRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getListSectionsMethod(), getCallOptions()), request);
    }

    /**
     *
     *
     * <pre>
     * Changes the sort order of a section. For details, see [Create and organize
     * sections in Google Chat](https://support.google.com/chat/answer/16059854).
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with the [authorization
     * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.users.sections`
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<
            com.google.chat.v1.PositionSectionResponse>
        positionSection(com.google.chat.v1.PositionSectionRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getPositionSectionMethod(), getCallOptions()), request);
    }

    /**
     *
     *
     * <pre>
     * Lists items in a section.
     * Only spaces can be section items. For details, see [Create and organize
     * sections in Google Chat](https://support.google.com/chat/answer/16059854).
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with the [authorization
     * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.users.sections`
     *   - `https://www.googleapis.com/auth/chat.users.sections.readonly`
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<
            com.google.chat.v1.ListSectionItemsResponse>
        listSectionItems(com.google.chat.v1.ListSectionItemsRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getListSectionItemsMethod(), getCallOptions()), request);
    }

    /**
     *
     *
     * <pre>
     * Moves an item from one section to another. For example, if a section
     * contains spaces, this method can be used to move a space to a different
     * section. For details, see [Create and organize sections in Google
     * Chat](https://support.google.com/chat/answer/16059854).
     * Requires [user
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-user)
     * with the [authorization
     * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.users.sections`
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<
            com.google.chat.v1.MoveSectionItemResponse>
        moveSectionItem(com.google.chat.v1.MoveSectionItemRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getMoveSectionItemMethod(), getCallOptions()), request);
    }

    /**
     *
     *
     * <pre>
     * Replaces the cards included in a message.
     * A Chat app can only replace cards on a human-created message if the message
     * already contains cards, and the cards were created by the app.
     * If the app replaces the cards with an empty list, the cards are removed.
     * After removing the cards, the app cannot add cards back to the message.
     * Requires [app
     * authentication](https://developers.google.com/workspace/chat/authenticate-authorize-chat-app)
     * with the [authorization
     * scope](https://developers.google.com/workspace/chat/authenticate-authorize#chat-api-scopes):
     *   - `https://www.googleapis.com/auth/chat.bot`
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<
            com.google.chat.v1.ReplaceMessageCardsResponse>
        replaceMessageCards(com.google.chat.v1.ReplaceMessageCardsRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getReplaceMessageCardsMethod(), getCallOptions()), request);
    }
  }

  private static final int METHODID_CREATE_MESSAGE = 0;
  private static final int METHODID_LIST_MESSAGES = 1;
  private static final int METHODID_LIST_MEMBERSHIPS = 2;
  private static final int METHODID_GET_MEMBERSHIP = 3;
  private static final int METHODID_GET_MESSAGE = 4;
  private static final int METHODID_UPDATE_MESSAGE = 5;
  private static final int METHODID_DELETE_MESSAGE = 6;
  private static final int METHODID_SEARCH_MESSAGES = 7;
  private static final int METHODID_CREATE_STREAM_MESSAGE = 8;
  private static final int METHODID_APPEND_STREAM_MESSAGE_CONTENT = 9;
  private static final int METHODID_UPDATE_STREAM_MESSAGE = 10;
  private static final int METHODID_COMMIT_STREAM_MESSAGE = 11;
  private static final int METHODID_DELETE_STREAM_MESSAGE = 12;
  private static final int METHODID_GET_ATTACHMENT = 13;
  private static final int METHODID_UPLOAD_ATTACHMENT = 14;
  private static final int METHODID_LIST_SPACES = 15;
  private static final int METHODID_SEARCH_SPACES = 16;
  private static final int METHODID_GET_SPACE = 17;
  private static final int METHODID_CREATE_SPACE = 18;
  private static final int METHODID_SET_UP_SPACE = 19;
  private static final int METHODID_UPDATE_SPACE = 20;
  private static final int METHODID_DELETE_SPACE = 21;
  private static final int METHODID_COMPLETE_IMPORT_SPACE = 22;
  private static final int METHODID_FIND_DIRECT_MESSAGE = 23;
  private static final int METHODID_FIND_GROUP_CHATS = 24;
  private static final int METHODID_CREATE_MEMBERSHIP = 25;
  private static final int METHODID_UPDATE_MEMBERSHIP = 26;
  private static final int METHODID_DELETE_MEMBERSHIP = 27;
  private static final int METHODID_CREATE_REACTION = 28;
  private static final int METHODID_LIST_REACTIONS = 29;
  private static final int METHODID_DELETE_REACTION = 30;
  private static final int METHODID_LIST_MESSAGE_PINS = 31;
  private static final int METHODID_CREATE_MESSAGE_PIN = 32;
  private static final int METHODID_DELETE_MESSAGE_PIN = 33;
  private static final int METHODID_CREATE_CUSTOM_EMOJI = 34;
  private static final int METHODID_GET_CUSTOM_EMOJI = 35;
  private static final int METHODID_LIST_CUSTOM_EMOJIS = 36;
  private static final int METHODID_DELETE_CUSTOM_EMOJI = 37;
  private static final int METHODID_GET_SPACE_READ_STATE = 38;
  private static final int METHODID_UPDATE_SPACE_READ_STATE = 39;
  private static final int METHODID_UPDATE_THREAD_READ_STATE = 40;
  private static final int METHODID_GET_THREAD_READ_STATE = 41;
  private static final int METHODID_GET_THREAD = 42;
  private static final int METHODID_UPDATE_THREAD = 43;
  private static final int METHODID_LIST_THREADS = 44;
  private static final int METHODID_GET_AVAILABILITY = 45;
  private static final int METHODID_MARK_AS_ACTIVE = 46;
  private static final int METHODID_MARK_AS_AWAY = 47;
  private static final int METHODID_MARK_AS_DO_NOT_DISTURB = 48;
  private static final int METHODID_UPDATE_AVAILABILITY = 49;
  private static final int METHODID_GET_SPACE_EVENT = 50;
  private static final int METHODID_LIST_SPACE_EVENTS = 51;
  private static final int METHODID_GET_SPACE_NOTIFICATION_SETTING = 52;
  private static final int METHODID_UPDATE_SPACE_NOTIFICATION_SETTING = 53;
  private static final int METHODID_CREATE_SECTION = 54;
  private static final int METHODID_DELETE_SECTION = 55;
  private static final int METHODID_UPDATE_SECTION = 56;
  private static final int METHODID_LIST_SECTIONS = 57;
  private static final int METHODID_POSITION_SECTION = 58;
  private static final int METHODID_LIST_SECTION_ITEMS = 59;
  private static final int METHODID_MOVE_SECTION_ITEM = 60;
  private static final int METHODID_REPLACE_MESSAGE_CARDS = 61;

  private static final class MethodHandlers<Req, Resp>
      implements io.grpc.stub.ServerCalls.UnaryMethod<Req, Resp>,
          io.grpc.stub.ServerCalls.ServerStreamingMethod<Req, Resp>,
          io.grpc.stub.ServerCalls.ClientStreamingMethod<Req, Resp>,
          io.grpc.stub.ServerCalls.BidiStreamingMethod<Req, Resp> {
    private final AsyncService serviceImpl;
    private final int methodId;

    MethodHandlers(AsyncService serviceImpl, int methodId) {
      this.serviceImpl = serviceImpl;
      this.methodId = methodId;
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("unchecked")
    public void invoke(Req request, io.grpc.stub.StreamObserver<Resp> responseObserver) {
      switch (methodId) {
        case METHODID_CREATE_MESSAGE:
          serviceImpl.createMessage(
              (com.google.chat.v1.CreateMessageRequest) request,
              (io.grpc.stub.StreamObserver<com.google.chat.v1.Message>) responseObserver);
          break;
        case METHODID_LIST_MESSAGES:
          serviceImpl.listMessages(
              (com.google.chat.v1.ListMessagesRequest) request,
              (io.grpc.stub.StreamObserver<com.google.chat.v1.ListMessagesResponse>)
                  responseObserver);
          break;
        case METHODID_LIST_MEMBERSHIPS:
          serviceImpl.listMemberships(
              (com.google.chat.v1.ListMembershipsRequest) request,
              (io.grpc.stub.StreamObserver<com.google.chat.v1.ListMembershipsResponse>)
                  responseObserver);
          break;
        case METHODID_GET_MEMBERSHIP:
          serviceImpl.getMembership(
              (com.google.chat.v1.GetMembershipRequest) request,
              (io.grpc.stub.StreamObserver<com.google.chat.v1.Membership>) responseObserver);
          break;
        case METHODID_GET_MESSAGE:
          serviceImpl.getMessage(
              (com.google.chat.v1.GetMessageRequest) request,
              (io.grpc.stub.StreamObserver<com.google.chat.v1.Message>) responseObserver);
          break;
        case METHODID_UPDATE_MESSAGE:
          serviceImpl.updateMessage(
              (com.google.chat.v1.UpdateMessageRequest) request,
              (io.grpc.stub.StreamObserver<com.google.chat.v1.Message>) responseObserver);
          break;
        case METHODID_DELETE_MESSAGE:
          serviceImpl.deleteMessage(
              (com.google.chat.v1.DeleteMessageRequest) request,
              (io.grpc.stub.StreamObserver<com.google.protobuf.Empty>) responseObserver);
          break;
        case METHODID_SEARCH_MESSAGES:
          serviceImpl.searchMessages(
              (com.google.chat.v1.SearchMessagesRequest) request,
              (io.grpc.stub.StreamObserver<com.google.chat.v1.SearchMessagesResponse>)
                  responseObserver);
          break;
        case METHODID_CREATE_STREAM_MESSAGE:
          serviceImpl.createStreamMessage(
              (com.google.chat.v1.CreateStreamMessageRequest) request,
              (io.grpc.stub.StreamObserver<com.google.chat.v1.StreamMessage>) responseObserver);
          break;
        case METHODID_APPEND_STREAM_MESSAGE_CONTENT:
          serviceImpl.appendStreamMessageContent(
              (com.google.chat.v1.AppendStreamMessageContentRequest) request,
              (io.grpc.stub.StreamObserver<com.google.chat.v1.StreamMessage>) responseObserver);
          break;
        case METHODID_UPDATE_STREAM_MESSAGE:
          serviceImpl.updateStreamMessage(
              (com.google.chat.v1.UpdateStreamMessageRequest) request,
              (io.grpc.stub.StreamObserver<com.google.chat.v1.StreamMessage>) responseObserver);
          break;
        case METHODID_COMMIT_STREAM_MESSAGE:
          serviceImpl.commitStreamMessage(
              (com.google.chat.v1.CommitStreamMessageRequest) request,
              (io.grpc.stub.StreamObserver<com.google.chat.v1.CommitStreamMessageResponse>)
                  responseObserver);
          break;
        case METHODID_DELETE_STREAM_MESSAGE:
          serviceImpl.deleteStreamMessage(
              (com.google.chat.v1.DeleteStreamMessageRequest) request,
              (io.grpc.stub.StreamObserver<com.google.protobuf.Empty>) responseObserver);
          break;
        case METHODID_GET_ATTACHMENT:
          serviceImpl.getAttachment(
              (com.google.chat.v1.GetAttachmentRequest) request,
              (io.grpc.stub.StreamObserver<com.google.chat.v1.Attachment>) responseObserver);
          break;
        case METHODID_UPLOAD_ATTACHMENT:
          serviceImpl.uploadAttachment(
              (com.google.chat.v1.UploadAttachmentRequest) request,
              (io.grpc.stub.StreamObserver<com.google.chat.v1.UploadAttachmentResponse>)
                  responseObserver);
          break;
        case METHODID_LIST_SPACES:
          serviceImpl.listSpaces(
              (com.google.chat.v1.ListSpacesRequest) request,
              (io.grpc.stub.StreamObserver<com.google.chat.v1.ListSpacesResponse>)
                  responseObserver);
          break;
        case METHODID_SEARCH_SPACES:
          serviceImpl.searchSpaces(
              (com.google.chat.v1.SearchSpacesRequest) request,
              (io.grpc.stub.StreamObserver<com.google.chat.v1.SearchSpacesResponse>)
                  responseObserver);
          break;
        case METHODID_GET_SPACE:
          serviceImpl.getSpace(
              (com.google.chat.v1.GetSpaceRequest) request,
              (io.grpc.stub.StreamObserver<com.google.chat.v1.Space>) responseObserver);
          break;
        case METHODID_CREATE_SPACE:
          serviceImpl.createSpace(
              (com.google.chat.v1.CreateSpaceRequest) request,
              (io.grpc.stub.StreamObserver<com.google.chat.v1.Space>) responseObserver);
          break;
        case METHODID_SET_UP_SPACE:
          serviceImpl.setUpSpace(
              (com.google.chat.v1.SetUpSpaceRequest) request,
              (io.grpc.stub.StreamObserver<com.google.chat.v1.Space>) responseObserver);
          break;
        case METHODID_UPDATE_SPACE:
          serviceImpl.updateSpace(
              (com.google.chat.v1.UpdateSpaceRequest) request,
              (io.grpc.stub.StreamObserver<com.google.chat.v1.Space>) responseObserver);
          break;
        case METHODID_DELETE_SPACE:
          serviceImpl.deleteSpace(
              (com.google.chat.v1.DeleteSpaceRequest) request,
              (io.grpc.stub.StreamObserver<com.google.protobuf.Empty>) responseObserver);
          break;
        case METHODID_COMPLETE_IMPORT_SPACE:
          serviceImpl.completeImportSpace(
              (com.google.chat.v1.CompleteImportSpaceRequest) request,
              (io.grpc.stub.StreamObserver<com.google.chat.v1.CompleteImportSpaceResponse>)
                  responseObserver);
          break;
        case METHODID_FIND_DIRECT_MESSAGE:
          serviceImpl.findDirectMessage(
              (com.google.chat.v1.FindDirectMessageRequest) request,
              (io.grpc.stub.StreamObserver<com.google.chat.v1.Space>) responseObserver);
          break;
        case METHODID_FIND_GROUP_CHATS:
          serviceImpl.findGroupChats(
              (com.google.chat.v1.FindGroupChatsRequest) request,
              (io.grpc.stub.StreamObserver<com.google.chat.v1.FindGroupChatsResponse>)
                  responseObserver);
          break;
        case METHODID_CREATE_MEMBERSHIP:
          serviceImpl.createMembership(
              (com.google.chat.v1.CreateMembershipRequest) request,
              (io.grpc.stub.StreamObserver<com.google.chat.v1.Membership>) responseObserver);
          break;
        case METHODID_UPDATE_MEMBERSHIP:
          serviceImpl.updateMembership(
              (com.google.chat.v1.UpdateMembershipRequest) request,
              (io.grpc.stub.StreamObserver<com.google.chat.v1.Membership>) responseObserver);
          break;
        case METHODID_DELETE_MEMBERSHIP:
          serviceImpl.deleteMembership(
              (com.google.chat.v1.DeleteMembershipRequest) request,
              (io.grpc.stub.StreamObserver<com.google.chat.v1.Membership>) responseObserver);
          break;
        case METHODID_CREATE_REACTION:
          serviceImpl.createReaction(
              (com.google.chat.v1.CreateReactionRequest) request,
              (io.grpc.stub.StreamObserver<com.google.chat.v1.Reaction>) responseObserver);
          break;
        case METHODID_LIST_REACTIONS:
          serviceImpl.listReactions(
              (com.google.chat.v1.ListReactionsRequest) request,
              (io.grpc.stub.StreamObserver<com.google.chat.v1.ListReactionsResponse>)
                  responseObserver);
          break;
        case METHODID_DELETE_REACTION:
          serviceImpl.deleteReaction(
              (com.google.chat.v1.DeleteReactionRequest) request,
              (io.grpc.stub.StreamObserver<com.google.protobuf.Empty>) responseObserver);
          break;
        case METHODID_LIST_MESSAGE_PINS:
          serviceImpl.listMessagePins(
              (com.google.chat.v1.ListMessagePinsRequest) request,
              (io.grpc.stub.StreamObserver<com.google.chat.v1.ListMessagePinsResponse>)
                  responseObserver);
          break;
        case METHODID_CREATE_MESSAGE_PIN:
          serviceImpl.createMessagePin(
              (com.google.chat.v1.CreateMessagePinRequest) request,
              (io.grpc.stub.StreamObserver<com.google.chat.v1.MessagePin>) responseObserver);
          break;
        case METHODID_DELETE_MESSAGE_PIN:
          serviceImpl.deleteMessagePin(
              (com.google.chat.v1.DeleteMessagePinRequest) request,
              (io.grpc.stub.StreamObserver<com.google.protobuf.Empty>) responseObserver);
          break;
        case METHODID_CREATE_CUSTOM_EMOJI:
          serviceImpl.createCustomEmoji(
              (com.google.chat.v1.CreateCustomEmojiRequest) request,
              (io.grpc.stub.StreamObserver<com.google.chat.v1.CustomEmoji>) responseObserver);
          break;
        case METHODID_GET_CUSTOM_EMOJI:
          serviceImpl.getCustomEmoji(
              (com.google.chat.v1.GetCustomEmojiRequest) request,
              (io.grpc.stub.StreamObserver<com.google.chat.v1.CustomEmoji>) responseObserver);
          break;
        case METHODID_LIST_CUSTOM_EMOJIS:
          serviceImpl.listCustomEmojis(
              (com.google.chat.v1.ListCustomEmojisRequest) request,
              (io.grpc.stub.StreamObserver<com.google.chat.v1.ListCustomEmojisResponse>)
                  responseObserver);
          break;
        case METHODID_DELETE_CUSTOM_EMOJI:
          serviceImpl.deleteCustomEmoji(
              (com.google.chat.v1.DeleteCustomEmojiRequest) request,
              (io.grpc.stub.StreamObserver<com.google.protobuf.Empty>) responseObserver);
          break;
        case METHODID_GET_SPACE_READ_STATE:
          serviceImpl.getSpaceReadState(
              (com.google.chat.v1.GetSpaceReadStateRequest) request,
              (io.grpc.stub.StreamObserver<com.google.chat.v1.SpaceReadState>) responseObserver);
          break;
        case METHODID_UPDATE_SPACE_READ_STATE:
          serviceImpl.updateSpaceReadState(
              (com.google.chat.v1.UpdateSpaceReadStateRequest) request,
              (io.grpc.stub.StreamObserver<com.google.chat.v1.SpaceReadState>) responseObserver);
          break;
        case METHODID_UPDATE_THREAD_READ_STATE:
          serviceImpl.updateThreadReadState(
              (com.google.chat.v1.UpdateThreadReadStateRequest) request,
              (io.grpc.stub.StreamObserver<com.google.chat.v1.ThreadReadState>) responseObserver);
          break;
        case METHODID_GET_THREAD_READ_STATE:
          serviceImpl.getThreadReadState(
              (com.google.chat.v1.GetThreadReadStateRequest) request,
              (io.grpc.stub.StreamObserver<com.google.chat.v1.ThreadReadState>) responseObserver);
          break;
        case METHODID_GET_THREAD:
          serviceImpl.getThread(
              (com.google.chat.v1.GetThreadRequest) request,
              (io.grpc.stub.StreamObserver<com.google.chat.v1.Thread>) responseObserver);
          break;
        case METHODID_UPDATE_THREAD:
          serviceImpl.updateThread(
              (com.google.chat.v1.UpdateThreadRequest) request,
              (io.grpc.stub.StreamObserver<com.google.chat.v1.Thread>) responseObserver);
          break;
        case METHODID_LIST_THREADS:
          serviceImpl.listThreads(
              (com.google.chat.v1.ListThreadsRequest) request,
              (io.grpc.stub.StreamObserver<com.google.chat.v1.ListThreadsResponse>)
                  responseObserver);
          break;
        case METHODID_GET_AVAILABILITY:
          serviceImpl.getAvailability(
              (com.google.chat.v1.GetAvailabilityRequest) request,
              (io.grpc.stub.StreamObserver<com.google.chat.v1.Availability>) responseObserver);
          break;
        case METHODID_MARK_AS_ACTIVE:
          serviceImpl.markAsActive(
              (com.google.chat.v1.MarkAsActiveRequest) request,
              (io.grpc.stub.StreamObserver<com.google.chat.v1.Availability>) responseObserver);
          break;
        case METHODID_MARK_AS_AWAY:
          serviceImpl.markAsAway(
              (com.google.chat.v1.MarkAsAwayRequest) request,
              (io.grpc.stub.StreamObserver<com.google.chat.v1.Availability>) responseObserver);
          break;
        case METHODID_MARK_AS_DO_NOT_DISTURB:
          serviceImpl.markAsDoNotDisturb(
              (com.google.chat.v1.MarkAsDoNotDisturbRequest) request,
              (io.grpc.stub.StreamObserver<com.google.chat.v1.Availability>) responseObserver);
          break;
        case METHODID_UPDATE_AVAILABILITY:
          serviceImpl.updateAvailability(
              (com.google.chat.v1.UpdateAvailabilityRequest) request,
              (io.grpc.stub.StreamObserver<com.google.chat.v1.Availability>) responseObserver);
          break;
        case METHODID_GET_SPACE_EVENT:
          serviceImpl.getSpaceEvent(
              (com.google.chat.v1.GetSpaceEventRequest) request,
              (io.grpc.stub.StreamObserver<com.google.chat.v1.SpaceEvent>) responseObserver);
          break;
        case METHODID_LIST_SPACE_EVENTS:
          serviceImpl.listSpaceEvents(
              (com.google.chat.v1.ListSpaceEventsRequest) request,
              (io.grpc.stub.StreamObserver<com.google.chat.v1.ListSpaceEventsResponse>)
                  responseObserver);
          break;
        case METHODID_GET_SPACE_NOTIFICATION_SETTING:
          serviceImpl.getSpaceNotificationSetting(
              (com.google.chat.v1.GetSpaceNotificationSettingRequest) request,
              (io.grpc.stub.StreamObserver<com.google.chat.v1.SpaceNotificationSetting>)
                  responseObserver);
          break;
        case METHODID_UPDATE_SPACE_NOTIFICATION_SETTING:
          serviceImpl.updateSpaceNotificationSetting(
              (com.google.chat.v1.UpdateSpaceNotificationSettingRequest) request,
              (io.grpc.stub.StreamObserver<com.google.chat.v1.SpaceNotificationSetting>)
                  responseObserver);
          break;
        case METHODID_CREATE_SECTION:
          serviceImpl.createSection(
              (com.google.chat.v1.CreateSectionRequest) request,
              (io.grpc.stub.StreamObserver<com.google.chat.v1.Section>) responseObserver);
          break;
        case METHODID_DELETE_SECTION:
          serviceImpl.deleteSection(
              (com.google.chat.v1.DeleteSectionRequest) request,
              (io.grpc.stub.StreamObserver<com.google.protobuf.Empty>) responseObserver);
          break;
        case METHODID_UPDATE_SECTION:
          serviceImpl.updateSection(
              (com.google.chat.v1.UpdateSectionRequest) request,
              (io.grpc.stub.StreamObserver<com.google.chat.v1.Section>) responseObserver);
          break;
        case METHODID_LIST_SECTIONS:
          serviceImpl.listSections(
              (com.google.chat.v1.ListSectionsRequest) request,
              (io.grpc.stub.StreamObserver<com.google.chat.v1.ListSectionsResponse>)
                  responseObserver);
          break;
        case METHODID_POSITION_SECTION:
          serviceImpl.positionSection(
              (com.google.chat.v1.PositionSectionRequest) request,
              (io.grpc.stub.StreamObserver<com.google.chat.v1.PositionSectionResponse>)
                  responseObserver);
          break;
        case METHODID_LIST_SECTION_ITEMS:
          serviceImpl.listSectionItems(
              (com.google.chat.v1.ListSectionItemsRequest) request,
              (io.grpc.stub.StreamObserver<com.google.chat.v1.ListSectionItemsResponse>)
                  responseObserver);
          break;
        case METHODID_MOVE_SECTION_ITEM:
          serviceImpl.moveSectionItem(
              (com.google.chat.v1.MoveSectionItemRequest) request,
              (io.grpc.stub.StreamObserver<com.google.chat.v1.MoveSectionItemResponse>)
                  responseObserver);
          break;
        case METHODID_REPLACE_MESSAGE_CARDS:
          serviceImpl.replaceMessageCards(
              (com.google.chat.v1.ReplaceMessageCardsRequest) request,
              (io.grpc.stub.StreamObserver<com.google.chat.v1.ReplaceMessageCardsResponse>)
                  responseObserver);
          break;
        default:
          throw new AssertionError();
      }
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("unchecked")
    public io.grpc.stub.StreamObserver<Req> invoke(
        io.grpc.stub.StreamObserver<Resp> responseObserver) {
      switch (methodId) {
        default:
          throw new AssertionError();
      }
    }
  }

  public static final io.grpc.ServerServiceDefinition bindService(AsyncService service) {
    return io.grpc.ServerServiceDefinition.builder(getServiceDescriptor())
        .addMethod(
            getCreateMessageMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.chat.v1.CreateMessageRequest, com.google.chat.v1.Message>(
                    service, METHODID_CREATE_MESSAGE)))
        .addMethod(
            getListMessagesMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.chat.v1.ListMessagesRequest,
                    com.google.chat.v1.ListMessagesResponse>(service, METHODID_LIST_MESSAGES)))
        .addMethod(
            getListMembershipsMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.chat.v1.ListMembershipsRequest,
                    com.google.chat.v1.ListMembershipsResponse>(
                    service, METHODID_LIST_MEMBERSHIPS)))
        .addMethod(
            getGetMembershipMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.chat.v1.GetMembershipRequest, com.google.chat.v1.Membership>(
                    service, METHODID_GET_MEMBERSHIP)))
        .addMethod(
            getGetMessageMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.chat.v1.GetMessageRequest, com.google.chat.v1.Message>(
                    service, METHODID_GET_MESSAGE)))
        .addMethod(
            getUpdateMessageMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.chat.v1.UpdateMessageRequest, com.google.chat.v1.Message>(
                    service, METHODID_UPDATE_MESSAGE)))
        .addMethod(
            getDeleteMessageMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.chat.v1.DeleteMessageRequest, com.google.protobuf.Empty>(
                    service, METHODID_DELETE_MESSAGE)))
        .addMethod(
            getSearchMessagesMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.chat.v1.SearchMessagesRequest,
                    com.google.chat.v1.SearchMessagesResponse>(service, METHODID_SEARCH_MESSAGES)))
        .addMethod(
            getCreateStreamMessageMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.chat.v1.CreateStreamMessageRequest,
                    com.google.chat.v1.StreamMessage>(service, METHODID_CREATE_STREAM_MESSAGE)))
        .addMethod(
            getAppendStreamMessageContentMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.chat.v1.AppendStreamMessageContentRequest,
                    com.google.chat.v1.StreamMessage>(
                    service, METHODID_APPEND_STREAM_MESSAGE_CONTENT)))
        .addMethod(
            getUpdateStreamMessageMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.chat.v1.UpdateStreamMessageRequest,
                    com.google.chat.v1.StreamMessage>(service, METHODID_UPDATE_STREAM_MESSAGE)))
        .addMethod(
            getCommitStreamMessageMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.chat.v1.CommitStreamMessageRequest,
                    com.google.chat.v1.CommitStreamMessageResponse>(
                    service, METHODID_COMMIT_STREAM_MESSAGE)))
        .addMethod(
            getDeleteStreamMessageMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.chat.v1.DeleteStreamMessageRequest, com.google.protobuf.Empty>(
                    service, METHODID_DELETE_STREAM_MESSAGE)))
        .addMethod(
            getGetAttachmentMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.chat.v1.GetAttachmentRequest, com.google.chat.v1.Attachment>(
                    service, METHODID_GET_ATTACHMENT)))
        .addMethod(
            getUploadAttachmentMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.chat.v1.UploadAttachmentRequest,
                    com.google.chat.v1.UploadAttachmentResponse>(
                    service, METHODID_UPLOAD_ATTACHMENT)))
        .addMethod(
            getListSpacesMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.chat.v1.ListSpacesRequest, com.google.chat.v1.ListSpacesResponse>(
                    service, METHODID_LIST_SPACES)))
        .addMethod(
            getSearchSpacesMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.chat.v1.SearchSpacesRequest,
                    com.google.chat.v1.SearchSpacesResponse>(service, METHODID_SEARCH_SPACES)))
        .addMethod(
            getGetSpaceMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<com.google.chat.v1.GetSpaceRequest, com.google.chat.v1.Space>(
                    service, METHODID_GET_SPACE)))
        .addMethod(
            getCreateSpaceMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<com.google.chat.v1.CreateSpaceRequest, com.google.chat.v1.Space>(
                    service, METHODID_CREATE_SPACE)))
        .addMethod(
            getSetUpSpaceMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<com.google.chat.v1.SetUpSpaceRequest, com.google.chat.v1.Space>(
                    service, METHODID_SET_UP_SPACE)))
        .addMethod(
            getUpdateSpaceMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<com.google.chat.v1.UpdateSpaceRequest, com.google.chat.v1.Space>(
                    service, METHODID_UPDATE_SPACE)))
        .addMethod(
            getDeleteSpaceMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.chat.v1.DeleteSpaceRequest, com.google.protobuf.Empty>(
                    service, METHODID_DELETE_SPACE)))
        .addMethod(
            getCompleteImportSpaceMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.chat.v1.CompleteImportSpaceRequest,
                    com.google.chat.v1.CompleteImportSpaceResponse>(
                    service, METHODID_COMPLETE_IMPORT_SPACE)))
        .addMethod(
            getFindDirectMessageMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.chat.v1.FindDirectMessageRequest, com.google.chat.v1.Space>(
                    service, METHODID_FIND_DIRECT_MESSAGE)))
        .addMethod(
            getFindGroupChatsMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.chat.v1.FindGroupChatsRequest,
                    com.google.chat.v1.FindGroupChatsResponse>(service, METHODID_FIND_GROUP_CHATS)))
        .addMethod(
            getCreateMembershipMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.chat.v1.CreateMembershipRequest, com.google.chat.v1.Membership>(
                    service, METHODID_CREATE_MEMBERSHIP)))
        .addMethod(
            getUpdateMembershipMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.chat.v1.UpdateMembershipRequest, com.google.chat.v1.Membership>(
                    service, METHODID_UPDATE_MEMBERSHIP)))
        .addMethod(
            getDeleteMembershipMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.chat.v1.DeleteMembershipRequest, com.google.chat.v1.Membership>(
                    service, METHODID_DELETE_MEMBERSHIP)))
        .addMethod(
            getCreateReactionMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.chat.v1.CreateReactionRequest, com.google.chat.v1.Reaction>(
                    service, METHODID_CREATE_REACTION)))
        .addMethod(
            getListReactionsMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.chat.v1.ListReactionsRequest,
                    com.google.chat.v1.ListReactionsResponse>(service, METHODID_LIST_REACTIONS)))
        .addMethod(
            getDeleteReactionMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.chat.v1.DeleteReactionRequest, com.google.protobuf.Empty>(
                    service, METHODID_DELETE_REACTION)))
        .addMethod(
            getListMessagePinsMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.chat.v1.ListMessagePinsRequest,
                    com.google.chat.v1.ListMessagePinsResponse>(
                    service, METHODID_LIST_MESSAGE_PINS)))
        .addMethod(
            getCreateMessagePinMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.chat.v1.CreateMessagePinRequest, com.google.chat.v1.MessagePin>(
                    service, METHODID_CREATE_MESSAGE_PIN)))
        .addMethod(
            getDeleteMessagePinMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.chat.v1.DeleteMessagePinRequest, com.google.protobuf.Empty>(
                    service, METHODID_DELETE_MESSAGE_PIN)))
        .addMethod(
            getCreateCustomEmojiMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.chat.v1.CreateCustomEmojiRequest, com.google.chat.v1.CustomEmoji>(
                    service, METHODID_CREATE_CUSTOM_EMOJI)))
        .addMethod(
            getGetCustomEmojiMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.chat.v1.GetCustomEmojiRequest, com.google.chat.v1.CustomEmoji>(
                    service, METHODID_GET_CUSTOM_EMOJI)))
        .addMethod(
            getListCustomEmojisMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.chat.v1.ListCustomEmojisRequest,
                    com.google.chat.v1.ListCustomEmojisResponse>(
                    service, METHODID_LIST_CUSTOM_EMOJIS)))
        .addMethod(
            getDeleteCustomEmojiMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.chat.v1.DeleteCustomEmojiRequest, com.google.protobuf.Empty>(
                    service, METHODID_DELETE_CUSTOM_EMOJI)))
        .addMethod(
            getGetSpaceReadStateMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.chat.v1.GetSpaceReadStateRequest, com.google.chat.v1.SpaceReadState>(
                    service, METHODID_GET_SPACE_READ_STATE)))
        .addMethod(
            getUpdateSpaceReadStateMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.chat.v1.UpdateSpaceReadStateRequest,
                    com.google.chat.v1.SpaceReadState>(service, METHODID_UPDATE_SPACE_READ_STATE)))
        .addMethod(
            getUpdateThreadReadStateMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.chat.v1.UpdateThreadReadStateRequest,
                    com.google.chat.v1.ThreadReadState>(
                    service, METHODID_UPDATE_THREAD_READ_STATE)))
        .addMethod(
            getGetThreadReadStateMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.chat.v1.GetThreadReadStateRequest,
                    com.google.chat.v1.ThreadReadState>(service, METHODID_GET_THREAD_READ_STATE)))
        .addMethod(
            getGetThreadMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<com.google.chat.v1.GetThreadRequest, com.google.chat.v1.Thread>(
                    service, METHODID_GET_THREAD)))
        .addMethod(
            getUpdateThreadMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.chat.v1.UpdateThreadRequest, com.google.chat.v1.Thread>(
                    service, METHODID_UPDATE_THREAD)))
        .addMethod(
            getListThreadsMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.chat.v1.ListThreadsRequest, com.google.chat.v1.ListThreadsResponse>(
                    service, METHODID_LIST_THREADS)))
        .addMethod(
            getGetAvailabilityMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.chat.v1.GetAvailabilityRequest, com.google.chat.v1.Availability>(
                    service, METHODID_GET_AVAILABILITY)))
        .addMethod(
            getMarkAsActiveMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.chat.v1.MarkAsActiveRequest, com.google.chat.v1.Availability>(
                    service, METHODID_MARK_AS_ACTIVE)))
        .addMethod(
            getMarkAsAwayMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.chat.v1.MarkAsAwayRequest, com.google.chat.v1.Availability>(
                    service, METHODID_MARK_AS_AWAY)))
        .addMethod(
            getMarkAsDoNotDisturbMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.chat.v1.MarkAsDoNotDisturbRequest, com.google.chat.v1.Availability>(
                    service, METHODID_MARK_AS_DO_NOT_DISTURB)))
        .addMethod(
            getUpdateAvailabilityMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.chat.v1.UpdateAvailabilityRequest, com.google.chat.v1.Availability>(
                    service, METHODID_UPDATE_AVAILABILITY)))
        .addMethod(
            getGetSpaceEventMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.chat.v1.GetSpaceEventRequest, com.google.chat.v1.SpaceEvent>(
                    service, METHODID_GET_SPACE_EVENT)))
        .addMethod(
            getListSpaceEventsMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.chat.v1.ListSpaceEventsRequest,
                    com.google.chat.v1.ListSpaceEventsResponse>(
                    service, METHODID_LIST_SPACE_EVENTS)))
        .addMethod(
            getGetSpaceNotificationSettingMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.chat.v1.GetSpaceNotificationSettingRequest,
                    com.google.chat.v1.SpaceNotificationSetting>(
                    service, METHODID_GET_SPACE_NOTIFICATION_SETTING)))
        .addMethod(
            getUpdateSpaceNotificationSettingMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.chat.v1.UpdateSpaceNotificationSettingRequest,
                    com.google.chat.v1.SpaceNotificationSetting>(
                    service, METHODID_UPDATE_SPACE_NOTIFICATION_SETTING)))
        .addMethod(
            getCreateSectionMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.chat.v1.CreateSectionRequest, com.google.chat.v1.Section>(
                    service, METHODID_CREATE_SECTION)))
        .addMethod(
            getDeleteSectionMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.chat.v1.DeleteSectionRequest, com.google.protobuf.Empty>(
                    service, METHODID_DELETE_SECTION)))
        .addMethod(
            getUpdateSectionMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.chat.v1.UpdateSectionRequest, com.google.chat.v1.Section>(
                    service, METHODID_UPDATE_SECTION)))
        .addMethod(
            getListSectionsMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.chat.v1.ListSectionsRequest,
                    com.google.chat.v1.ListSectionsResponse>(service, METHODID_LIST_SECTIONS)))
        .addMethod(
            getPositionSectionMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.chat.v1.PositionSectionRequest,
                    com.google.chat.v1.PositionSectionResponse>(
                    service, METHODID_POSITION_SECTION)))
        .addMethod(
            getListSectionItemsMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.chat.v1.ListSectionItemsRequest,
                    com.google.chat.v1.ListSectionItemsResponse>(
                    service, METHODID_LIST_SECTION_ITEMS)))
        .addMethod(
            getMoveSectionItemMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.chat.v1.MoveSectionItemRequest,
                    com.google.chat.v1.MoveSectionItemResponse>(
                    service, METHODID_MOVE_SECTION_ITEM)))
        .addMethod(
            getReplaceMessageCardsMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.chat.v1.ReplaceMessageCardsRequest,
                    com.google.chat.v1.ReplaceMessageCardsResponse>(
                    service, METHODID_REPLACE_MESSAGE_CARDS)))
        .build();
  }

  private abstract static class ChatServiceBaseDescriptorSupplier
      implements io.grpc.protobuf.ProtoFileDescriptorSupplier,
          io.grpc.protobuf.ProtoServiceDescriptorSupplier {
    ChatServiceBaseDescriptorSupplier() {}

    @java.lang.Override
    public com.google.protobuf.Descriptors.FileDescriptor getFileDescriptor() {
      return com.google.chat.v1.ChatServiceProto.getDescriptor();
    }

    @java.lang.Override
    public com.google.protobuf.Descriptors.ServiceDescriptor getServiceDescriptor() {
      return getFileDescriptor().findServiceByName("ChatService");
    }
  }

  private static final class ChatServiceFileDescriptorSupplier
      extends ChatServiceBaseDescriptorSupplier {
    ChatServiceFileDescriptorSupplier() {}
  }

  private static final class ChatServiceMethodDescriptorSupplier
      extends ChatServiceBaseDescriptorSupplier
      implements io.grpc.protobuf.ProtoMethodDescriptorSupplier {
    private final java.lang.String methodName;

    ChatServiceMethodDescriptorSupplier(java.lang.String methodName) {
      this.methodName = methodName;
    }

    @java.lang.Override
    public com.google.protobuf.Descriptors.MethodDescriptor getMethodDescriptor() {
      return getServiceDescriptor().findMethodByName(methodName);
    }
  }

  private static volatile io.grpc.ServiceDescriptor serviceDescriptor;

  public static io.grpc.ServiceDescriptor getServiceDescriptor() {
    io.grpc.ServiceDescriptor result = serviceDescriptor;
    if (result == null) {
      synchronized (ChatServiceGrpc.class) {
        result = serviceDescriptor;
        if (result == null) {
          serviceDescriptor =
              result =
                  io.grpc.ServiceDescriptor.newBuilder(SERVICE_NAME)
                      .setSchemaDescriptor(new ChatServiceFileDescriptorSupplier())
                      .addMethod(getCreateMessageMethod())
                      .addMethod(getListMessagesMethod())
                      .addMethod(getListMembershipsMethod())
                      .addMethod(getGetMembershipMethod())
                      .addMethod(getGetMessageMethod())
                      .addMethod(getUpdateMessageMethod())
                      .addMethod(getDeleteMessageMethod())
                      .addMethod(getSearchMessagesMethod())
                      .addMethod(getCreateStreamMessageMethod())
                      .addMethod(getAppendStreamMessageContentMethod())
                      .addMethod(getUpdateStreamMessageMethod())
                      .addMethod(getCommitStreamMessageMethod())
                      .addMethod(getDeleteStreamMessageMethod())
                      .addMethod(getGetAttachmentMethod())
                      .addMethod(getUploadAttachmentMethod())
                      .addMethod(getListSpacesMethod())
                      .addMethod(getSearchSpacesMethod())
                      .addMethod(getGetSpaceMethod())
                      .addMethod(getCreateSpaceMethod())
                      .addMethod(getSetUpSpaceMethod())
                      .addMethod(getUpdateSpaceMethod())
                      .addMethod(getDeleteSpaceMethod())
                      .addMethod(getCompleteImportSpaceMethod())
                      .addMethod(getFindDirectMessageMethod())
                      .addMethod(getFindGroupChatsMethod())
                      .addMethod(getCreateMembershipMethod())
                      .addMethod(getUpdateMembershipMethod())
                      .addMethod(getDeleteMembershipMethod())
                      .addMethod(getCreateReactionMethod())
                      .addMethod(getListReactionsMethod())
                      .addMethod(getDeleteReactionMethod())
                      .addMethod(getListMessagePinsMethod())
                      .addMethod(getCreateMessagePinMethod())
                      .addMethod(getDeleteMessagePinMethod())
                      .addMethod(getCreateCustomEmojiMethod())
                      .addMethod(getGetCustomEmojiMethod())
                      .addMethod(getListCustomEmojisMethod())
                      .addMethod(getDeleteCustomEmojiMethod())
                      .addMethod(getGetSpaceReadStateMethod())
                      .addMethod(getUpdateSpaceReadStateMethod())
                      .addMethod(getUpdateThreadReadStateMethod())
                      .addMethod(getGetThreadReadStateMethod())
                      .addMethod(getGetThreadMethod())
                      .addMethod(getUpdateThreadMethod())
                      .addMethod(getListThreadsMethod())
                      .addMethod(getGetAvailabilityMethod())
                      .addMethod(getMarkAsActiveMethod())
                      .addMethod(getMarkAsAwayMethod())
                      .addMethod(getMarkAsDoNotDisturbMethod())
                      .addMethod(getUpdateAvailabilityMethod())
                      .addMethod(getGetSpaceEventMethod())
                      .addMethod(getListSpaceEventsMethod())
                      .addMethod(getGetSpaceNotificationSettingMethod())
                      .addMethod(getUpdateSpaceNotificationSettingMethod())
                      .addMethod(getCreateSectionMethod())
                      .addMethod(getDeleteSectionMethod())
                      .addMethod(getUpdateSectionMethod())
                      .addMethod(getListSectionsMethod())
                      .addMethod(getPositionSectionMethod())
                      .addMethod(getListSectionItemsMethod())
                      .addMethod(getMoveSectionItemMethod())
                      .addMethod(getReplaceMessageCardsMethod())
                      .build();
        }
      }
    }
    return result;
  }
}

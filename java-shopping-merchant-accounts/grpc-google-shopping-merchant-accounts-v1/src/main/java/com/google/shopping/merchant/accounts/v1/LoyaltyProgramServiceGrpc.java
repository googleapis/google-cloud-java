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
package com.google.shopping.merchant.accounts.v1;

import static io.grpc.MethodDescriptor.generateFullMethodName;

/**
 *
 *
 * <pre>
 * Manage and modify only self-created loyalty programs.
 * For more information, see
 * [Manage loyalty
 * programs](https://developers.google.com/merchant/api/guides/loyalty/loyalty-programs).
 * </pre>
 */
@io.grpc.stub.annotations.GrpcGenerated
public final class LoyaltyProgramServiceGrpc {

  private LoyaltyProgramServiceGrpc() {}

  public static final java.lang.String SERVICE_NAME =
      "google.shopping.merchant.accounts.v1.LoyaltyProgramService";

  // Static method descriptors that strictly reflect the proto.
  private static volatile io.grpc.MethodDescriptor<
          com.google.shopping.merchant.accounts.v1.CreateLoyaltyProgramRequest,
          com.google.shopping.merchant.accounts.v1.LoyaltyProgram>
      getCreateLoyaltyProgramMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "CreateLoyaltyProgram",
      requestType = com.google.shopping.merchant.accounts.v1.CreateLoyaltyProgramRequest.class,
      responseType = com.google.shopping.merchant.accounts.v1.LoyaltyProgram.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.shopping.merchant.accounts.v1.CreateLoyaltyProgramRequest,
          com.google.shopping.merchant.accounts.v1.LoyaltyProgram>
      getCreateLoyaltyProgramMethod() {
    io.grpc.MethodDescriptor<
            com.google.shopping.merchant.accounts.v1.CreateLoyaltyProgramRequest,
            com.google.shopping.merchant.accounts.v1.LoyaltyProgram>
        getCreateLoyaltyProgramMethod;
    if ((getCreateLoyaltyProgramMethod = LoyaltyProgramServiceGrpc.getCreateLoyaltyProgramMethod)
        == null) {
      synchronized (LoyaltyProgramServiceGrpc.class) {
        if ((getCreateLoyaltyProgramMethod =
                LoyaltyProgramServiceGrpc.getCreateLoyaltyProgramMethod)
            == null) {
          LoyaltyProgramServiceGrpc.getCreateLoyaltyProgramMethod =
              getCreateLoyaltyProgramMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.shopping.merchant.accounts.v1.CreateLoyaltyProgramRequest,
                          com.google.shopping.merchant.accounts.v1.LoyaltyProgram>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(
                          generateFullMethodName(SERVICE_NAME, "CreateLoyaltyProgram"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.shopping.merchant.accounts.v1.CreateLoyaltyProgramRequest
                                  .getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.shopping.merchant.accounts.v1.LoyaltyProgram
                                  .getDefaultInstance()))
                      .setSchemaDescriptor(
                          new LoyaltyProgramServiceMethodDescriptorSupplier("CreateLoyaltyProgram"))
                      .build();
        }
      }
    }
    return getCreateLoyaltyProgramMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.shopping.merchant.accounts.v1.GetLoyaltyProgramRequest,
          com.google.shopping.merchant.accounts.v1.LoyaltyProgram>
      getGetLoyaltyProgramMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "GetLoyaltyProgram",
      requestType = com.google.shopping.merchant.accounts.v1.GetLoyaltyProgramRequest.class,
      responseType = com.google.shopping.merchant.accounts.v1.LoyaltyProgram.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.shopping.merchant.accounts.v1.GetLoyaltyProgramRequest,
          com.google.shopping.merchant.accounts.v1.LoyaltyProgram>
      getGetLoyaltyProgramMethod() {
    io.grpc.MethodDescriptor<
            com.google.shopping.merchant.accounts.v1.GetLoyaltyProgramRequest,
            com.google.shopping.merchant.accounts.v1.LoyaltyProgram>
        getGetLoyaltyProgramMethod;
    if ((getGetLoyaltyProgramMethod = LoyaltyProgramServiceGrpc.getGetLoyaltyProgramMethod)
        == null) {
      synchronized (LoyaltyProgramServiceGrpc.class) {
        if ((getGetLoyaltyProgramMethod = LoyaltyProgramServiceGrpc.getGetLoyaltyProgramMethod)
            == null) {
          LoyaltyProgramServiceGrpc.getGetLoyaltyProgramMethod =
              getGetLoyaltyProgramMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.shopping.merchant.accounts.v1.GetLoyaltyProgramRequest,
                          com.google.shopping.merchant.accounts.v1.LoyaltyProgram>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(generateFullMethodName(SERVICE_NAME, "GetLoyaltyProgram"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.shopping.merchant.accounts.v1.GetLoyaltyProgramRequest
                                  .getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.shopping.merchant.accounts.v1.LoyaltyProgram
                                  .getDefaultInstance()))
                      .setSchemaDescriptor(
                          new LoyaltyProgramServiceMethodDescriptorSupplier("GetLoyaltyProgram"))
                      .build();
        }
      }
    }
    return getGetLoyaltyProgramMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.shopping.merchant.accounts.v1.ListLoyaltyProgramsRequest,
          com.google.shopping.merchant.accounts.v1.ListLoyaltyProgramsResponse>
      getListLoyaltyProgramsMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "ListLoyaltyPrograms",
      requestType = com.google.shopping.merchant.accounts.v1.ListLoyaltyProgramsRequest.class,
      responseType = com.google.shopping.merchant.accounts.v1.ListLoyaltyProgramsResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.shopping.merchant.accounts.v1.ListLoyaltyProgramsRequest,
          com.google.shopping.merchant.accounts.v1.ListLoyaltyProgramsResponse>
      getListLoyaltyProgramsMethod() {
    io.grpc.MethodDescriptor<
            com.google.shopping.merchant.accounts.v1.ListLoyaltyProgramsRequest,
            com.google.shopping.merchant.accounts.v1.ListLoyaltyProgramsResponse>
        getListLoyaltyProgramsMethod;
    if ((getListLoyaltyProgramsMethod = LoyaltyProgramServiceGrpc.getListLoyaltyProgramsMethod)
        == null) {
      synchronized (LoyaltyProgramServiceGrpc.class) {
        if ((getListLoyaltyProgramsMethod = LoyaltyProgramServiceGrpc.getListLoyaltyProgramsMethod)
            == null) {
          LoyaltyProgramServiceGrpc.getListLoyaltyProgramsMethod =
              getListLoyaltyProgramsMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.shopping.merchant.accounts.v1.ListLoyaltyProgramsRequest,
                          com.google.shopping.merchant.accounts.v1.ListLoyaltyProgramsResponse>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(
                          generateFullMethodName(SERVICE_NAME, "ListLoyaltyPrograms"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.shopping.merchant.accounts.v1.ListLoyaltyProgramsRequest
                                  .getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.shopping.merchant.accounts.v1.ListLoyaltyProgramsResponse
                                  .getDefaultInstance()))
                      .setSchemaDescriptor(
                          new LoyaltyProgramServiceMethodDescriptorSupplier("ListLoyaltyPrograms"))
                      .build();
        }
      }
    }
    return getListLoyaltyProgramsMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.shopping.merchant.accounts.v1.UpdateLoyaltyProgramRequest,
          com.google.shopping.merchant.accounts.v1.LoyaltyProgram>
      getUpdateLoyaltyProgramMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "UpdateLoyaltyProgram",
      requestType = com.google.shopping.merchant.accounts.v1.UpdateLoyaltyProgramRequest.class,
      responseType = com.google.shopping.merchant.accounts.v1.LoyaltyProgram.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.shopping.merchant.accounts.v1.UpdateLoyaltyProgramRequest,
          com.google.shopping.merchant.accounts.v1.LoyaltyProgram>
      getUpdateLoyaltyProgramMethod() {
    io.grpc.MethodDescriptor<
            com.google.shopping.merchant.accounts.v1.UpdateLoyaltyProgramRequest,
            com.google.shopping.merchant.accounts.v1.LoyaltyProgram>
        getUpdateLoyaltyProgramMethod;
    if ((getUpdateLoyaltyProgramMethod = LoyaltyProgramServiceGrpc.getUpdateLoyaltyProgramMethod)
        == null) {
      synchronized (LoyaltyProgramServiceGrpc.class) {
        if ((getUpdateLoyaltyProgramMethod =
                LoyaltyProgramServiceGrpc.getUpdateLoyaltyProgramMethod)
            == null) {
          LoyaltyProgramServiceGrpc.getUpdateLoyaltyProgramMethod =
              getUpdateLoyaltyProgramMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.shopping.merchant.accounts.v1.UpdateLoyaltyProgramRequest,
                          com.google.shopping.merchant.accounts.v1.LoyaltyProgram>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(
                          generateFullMethodName(SERVICE_NAME, "UpdateLoyaltyProgram"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.shopping.merchant.accounts.v1.UpdateLoyaltyProgramRequest
                                  .getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.shopping.merchant.accounts.v1.LoyaltyProgram
                                  .getDefaultInstance()))
                      .setSchemaDescriptor(
                          new LoyaltyProgramServiceMethodDescriptorSupplier("UpdateLoyaltyProgram"))
                      .build();
        }
      }
    }
    return getUpdateLoyaltyProgramMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.shopping.merchant.accounts.v1.DeleteLoyaltyProgramRequest,
          com.google.protobuf.Empty>
      getDeleteLoyaltyProgramMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "DeleteLoyaltyProgram",
      requestType = com.google.shopping.merchant.accounts.v1.DeleteLoyaltyProgramRequest.class,
      responseType = com.google.protobuf.Empty.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.shopping.merchant.accounts.v1.DeleteLoyaltyProgramRequest,
          com.google.protobuf.Empty>
      getDeleteLoyaltyProgramMethod() {
    io.grpc.MethodDescriptor<
            com.google.shopping.merchant.accounts.v1.DeleteLoyaltyProgramRequest,
            com.google.protobuf.Empty>
        getDeleteLoyaltyProgramMethod;
    if ((getDeleteLoyaltyProgramMethod = LoyaltyProgramServiceGrpc.getDeleteLoyaltyProgramMethod)
        == null) {
      synchronized (LoyaltyProgramServiceGrpc.class) {
        if ((getDeleteLoyaltyProgramMethod =
                LoyaltyProgramServiceGrpc.getDeleteLoyaltyProgramMethod)
            == null) {
          LoyaltyProgramServiceGrpc.getDeleteLoyaltyProgramMethod =
              getDeleteLoyaltyProgramMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.shopping.merchant.accounts.v1.DeleteLoyaltyProgramRequest,
                          com.google.protobuf.Empty>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(
                          generateFullMethodName(SERVICE_NAME, "DeleteLoyaltyProgram"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.shopping.merchant.accounts.v1.DeleteLoyaltyProgramRequest
                                  .getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.protobuf.Empty.getDefaultInstance()))
                      .setSchemaDescriptor(
                          new LoyaltyProgramServiceMethodDescriptorSupplier("DeleteLoyaltyProgram"))
                      .build();
        }
      }
    }
    return getDeleteLoyaltyProgramMethod;
  }

  /** Creates a new async stub that supports all call types for the service */
  public static LoyaltyProgramServiceStub newStub(io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<LoyaltyProgramServiceStub> factory =
        new io.grpc.stub.AbstractStub.StubFactory<LoyaltyProgramServiceStub>() {
          @java.lang.Override
          public LoyaltyProgramServiceStub newStub(
              io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
            return new LoyaltyProgramServiceStub(channel, callOptions);
          }
        };
    return LoyaltyProgramServiceStub.newStub(factory, channel);
  }

  /** Creates a new blocking-style stub that supports all types of calls on the service */
  public static LoyaltyProgramServiceBlockingV2Stub newBlockingV2Stub(io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<LoyaltyProgramServiceBlockingV2Stub> factory =
        new io.grpc.stub.AbstractStub.StubFactory<LoyaltyProgramServiceBlockingV2Stub>() {
          @java.lang.Override
          public LoyaltyProgramServiceBlockingV2Stub newStub(
              io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
            return new LoyaltyProgramServiceBlockingV2Stub(channel, callOptions);
          }
        };
    return LoyaltyProgramServiceBlockingV2Stub.newStub(factory, channel);
  }

  /**
   * Creates a new blocking-style stub that supports unary and streaming output calls on the service
   */
  public static LoyaltyProgramServiceBlockingStub newBlockingStub(io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<LoyaltyProgramServiceBlockingStub> factory =
        new io.grpc.stub.AbstractStub.StubFactory<LoyaltyProgramServiceBlockingStub>() {
          @java.lang.Override
          public LoyaltyProgramServiceBlockingStub newStub(
              io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
            return new LoyaltyProgramServiceBlockingStub(channel, callOptions);
          }
        };
    return LoyaltyProgramServiceBlockingStub.newStub(factory, channel);
  }

  /** Creates a new ListenableFuture-style stub that supports unary calls on the service */
  public static LoyaltyProgramServiceFutureStub newFutureStub(io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<LoyaltyProgramServiceFutureStub> factory =
        new io.grpc.stub.AbstractStub.StubFactory<LoyaltyProgramServiceFutureStub>() {
          @java.lang.Override
          public LoyaltyProgramServiceFutureStub newStub(
              io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
            return new LoyaltyProgramServiceFutureStub(channel, callOptions);
          }
        };
    return LoyaltyProgramServiceFutureStub.newStub(factory, channel);
  }

  /**
   *
   *
   * <pre>
   * Manage and modify only self-created loyalty programs.
   * For more information, see
   * [Manage loyalty
   * programs](https://developers.google.com/merchant/api/guides/loyalty/loyalty-programs).
   * </pre>
   */
  public interface AsyncService {

    /**
     *
     *
     * <pre>
     * Creates a new `LoyaltyProgram`.
     * </pre>
     */
    default void createLoyaltyProgram(
        com.google.shopping.merchant.accounts.v1.CreateLoyaltyProgramRequest request,
        io.grpc.stub.StreamObserver<com.google.shopping.merchant.accounts.v1.LoyaltyProgram>
            responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getCreateLoyaltyProgramMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Retrieves a `LoyaltyProgram` matching the requested name.
     * </pre>
     */
    default void getLoyaltyProgram(
        com.google.shopping.merchant.accounts.v1.GetLoyaltyProgramRequest request,
        io.grpc.stub.StreamObserver<com.google.shopping.merchant.accounts.v1.LoyaltyProgram>
            responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getGetLoyaltyProgramMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Retrieves a list of `LoyaltyProgram` for the account.
     * </pre>
     */
    default void listLoyaltyPrograms(
        com.google.shopping.merchant.accounts.v1.ListLoyaltyProgramsRequest request,
        io.grpc.stub.StreamObserver<
                com.google.shopping.merchant.accounts.v1.ListLoyaltyProgramsResponse>
            responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getListLoyaltyProgramsMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Updates the `LoyaltyProgram` matching the requested name.
     * </pre>
     */
    default void updateLoyaltyProgram(
        com.google.shopping.merchant.accounts.v1.UpdateLoyaltyProgramRequest request,
        io.grpc.stub.StreamObserver<com.google.shopping.merchant.accounts.v1.LoyaltyProgram>
            responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getUpdateLoyaltyProgramMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Deletes the `LoyaltyProgram` matching the requested name.
     * </pre>
     */
    default void deleteLoyaltyProgram(
        com.google.shopping.merchant.accounts.v1.DeleteLoyaltyProgramRequest request,
        io.grpc.stub.StreamObserver<com.google.protobuf.Empty> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getDeleteLoyaltyProgramMethod(), responseObserver);
    }
  }

  /**
   * Base class for the server implementation of the service LoyaltyProgramService.
   *
   * <pre>
   * Manage and modify only self-created loyalty programs.
   * For more information, see
   * [Manage loyalty
   * programs](https://developers.google.com/merchant/api/guides/loyalty/loyalty-programs).
   * </pre>
   */
  public abstract static class LoyaltyProgramServiceImplBase
      implements io.grpc.BindableService, AsyncService {

    @java.lang.Override
    public final io.grpc.ServerServiceDefinition bindService() {
      return LoyaltyProgramServiceGrpc.bindService(this);
    }
  }

  /**
   * A stub to allow clients to do asynchronous rpc calls to service LoyaltyProgramService.
   *
   * <pre>
   * Manage and modify only self-created loyalty programs.
   * For more information, see
   * [Manage loyalty
   * programs](https://developers.google.com/merchant/api/guides/loyalty/loyalty-programs).
   * </pre>
   */
  public static final class LoyaltyProgramServiceStub
      extends io.grpc.stub.AbstractAsyncStub<LoyaltyProgramServiceStub> {
    private LoyaltyProgramServiceStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected LoyaltyProgramServiceStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new LoyaltyProgramServiceStub(channel, callOptions);
    }

    /**
     *
     *
     * <pre>
     * Creates a new `LoyaltyProgram`.
     * </pre>
     */
    public void createLoyaltyProgram(
        com.google.shopping.merchant.accounts.v1.CreateLoyaltyProgramRequest request,
        io.grpc.stub.StreamObserver<com.google.shopping.merchant.accounts.v1.LoyaltyProgram>
            responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getCreateLoyaltyProgramMethod(), getCallOptions()),
          request,
          responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Retrieves a `LoyaltyProgram` matching the requested name.
     * </pre>
     */
    public void getLoyaltyProgram(
        com.google.shopping.merchant.accounts.v1.GetLoyaltyProgramRequest request,
        io.grpc.stub.StreamObserver<com.google.shopping.merchant.accounts.v1.LoyaltyProgram>
            responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getGetLoyaltyProgramMethod(), getCallOptions()),
          request,
          responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Retrieves a list of `LoyaltyProgram` for the account.
     * </pre>
     */
    public void listLoyaltyPrograms(
        com.google.shopping.merchant.accounts.v1.ListLoyaltyProgramsRequest request,
        io.grpc.stub.StreamObserver<
                com.google.shopping.merchant.accounts.v1.ListLoyaltyProgramsResponse>
            responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getListLoyaltyProgramsMethod(), getCallOptions()),
          request,
          responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Updates the `LoyaltyProgram` matching the requested name.
     * </pre>
     */
    public void updateLoyaltyProgram(
        com.google.shopping.merchant.accounts.v1.UpdateLoyaltyProgramRequest request,
        io.grpc.stub.StreamObserver<com.google.shopping.merchant.accounts.v1.LoyaltyProgram>
            responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getUpdateLoyaltyProgramMethod(), getCallOptions()),
          request,
          responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Deletes the `LoyaltyProgram` matching the requested name.
     * </pre>
     */
    public void deleteLoyaltyProgram(
        com.google.shopping.merchant.accounts.v1.DeleteLoyaltyProgramRequest request,
        io.grpc.stub.StreamObserver<com.google.protobuf.Empty> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getDeleteLoyaltyProgramMethod(), getCallOptions()),
          request,
          responseObserver);
    }
  }

  /**
   * A stub to allow clients to do synchronous rpc calls to service LoyaltyProgramService.
   *
   * <pre>
   * Manage and modify only self-created loyalty programs.
   * For more information, see
   * [Manage loyalty
   * programs](https://developers.google.com/merchant/api/guides/loyalty/loyalty-programs).
   * </pre>
   */
  public static final class LoyaltyProgramServiceBlockingV2Stub
      extends io.grpc.stub.AbstractBlockingStub<LoyaltyProgramServiceBlockingV2Stub> {
    private LoyaltyProgramServiceBlockingV2Stub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected LoyaltyProgramServiceBlockingV2Stub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new LoyaltyProgramServiceBlockingV2Stub(channel, callOptions);
    }

    /**
     *
     *
     * <pre>
     * Creates a new `LoyaltyProgram`.
     * </pre>
     */
    public com.google.shopping.merchant.accounts.v1.LoyaltyProgram createLoyaltyProgram(
        com.google.shopping.merchant.accounts.v1.CreateLoyaltyProgramRequest request)
        throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getCreateLoyaltyProgramMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Retrieves a `LoyaltyProgram` matching the requested name.
     * </pre>
     */
    public com.google.shopping.merchant.accounts.v1.LoyaltyProgram getLoyaltyProgram(
        com.google.shopping.merchant.accounts.v1.GetLoyaltyProgramRequest request)
        throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getGetLoyaltyProgramMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Retrieves a list of `LoyaltyProgram` for the account.
     * </pre>
     */
    public com.google.shopping.merchant.accounts.v1.ListLoyaltyProgramsResponse listLoyaltyPrograms(
        com.google.shopping.merchant.accounts.v1.ListLoyaltyProgramsRequest request)
        throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getListLoyaltyProgramsMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Updates the `LoyaltyProgram` matching the requested name.
     * </pre>
     */
    public com.google.shopping.merchant.accounts.v1.LoyaltyProgram updateLoyaltyProgram(
        com.google.shopping.merchant.accounts.v1.UpdateLoyaltyProgramRequest request)
        throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getUpdateLoyaltyProgramMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Deletes the `LoyaltyProgram` matching the requested name.
     * </pre>
     */
    public com.google.protobuf.Empty deleteLoyaltyProgram(
        com.google.shopping.merchant.accounts.v1.DeleteLoyaltyProgramRequest request)
        throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getDeleteLoyaltyProgramMethod(), getCallOptions(), request);
    }
  }

  /**
   * A stub to allow clients to do limited synchronous rpc calls to service LoyaltyProgramService.
   *
   * <pre>
   * Manage and modify only self-created loyalty programs.
   * For more information, see
   * [Manage loyalty
   * programs](https://developers.google.com/merchant/api/guides/loyalty/loyalty-programs).
   * </pre>
   */
  public static final class LoyaltyProgramServiceBlockingStub
      extends io.grpc.stub.AbstractBlockingStub<LoyaltyProgramServiceBlockingStub> {
    private LoyaltyProgramServiceBlockingStub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected LoyaltyProgramServiceBlockingStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new LoyaltyProgramServiceBlockingStub(channel, callOptions);
    }

    /**
     *
     *
     * <pre>
     * Creates a new `LoyaltyProgram`.
     * </pre>
     */
    public com.google.shopping.merchant.accounts.v1.LoyaltyProgram createLoyaltyProgram(
        com.google.shopping.merchant.accounts.v1.CreateLoyaltyProgramRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getCreateLoyaltyProgramMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Retrieves a `LoyaltyProgram` matching the requested name.
     * </pre>
     */
    public com.google.shopping.merchant.accounts.v1.LoyaltyProgram getLoyaltyProgram(
        com.google.shopping.merchant.accounts.v1.GetLoyaltyProgramRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getGetLoyaltyProgramMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Retrieves a list of `LoyaltyProgram` for the account.
     * </pre>
     */
    public com.google.shopping.merchant.accounts.v1.ListLoyaltyProgramsResponse listLoyaltyPrograms(
        com.google.shopping.merchant.accounts.v1.ListLoyaltyProgramsRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getListLoyaltyProgramsMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Updates the `LoyaltyProgram` matching the requested name.
     * </pre>
     */
    public com.google.shopping.merchant.accounts.v1.LoyaltyProgram updateLoyaltyProgram(
        com.google.shopping.merchant.accounts.v1.UpdateLoyaltyProgramRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getUpdateLoyaltyProgramMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Deletes the `LoyaltyProgram` matching the requested name.
     * </pre>
     */
    public com.google.protobuf.Empty deleteLoyaltyProgram(
        com.google.shopping.merchant.accounts.v1.DeleteLoyaltyProgramRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getDeleteLoyaltyProgramMethod(), getCallOptions(), request);
    }
  }

  /**
   * A stub to allow clients to do ListenableFuture-style rpc calls to service
   * LoyaltyProgramService.
   *
   * <pre>
   * Manage and modify only self-created loyalty programs.
   * For more information, see
   * [Manage loyalty
   * programs](https://developers.google.com/merchant/api/guides/loyalty/loyalty-programs).
   * </pre>
   */
  public static final class LoyaltyProgramServiceFutureStub
      extends io.grpc.stub.AbstractFutureStub<LoyaltyProgramServiceFutureStub> {
    private LoyaltyProgramServiceFutureStub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected LoyaltyProgramServiceFutureStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new LoyaltyProgramServiceFutureStub(channel, callOptions);
    }

    /**
     *
     *
     * <pre>
     * Creates a new `LoyaltyProgram`.
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<
            com.google.shopping.merchant.accounts.v1.LoyaltyProgram>
        createLoyaltyProgram(
            com.google.shopping.merchant.accounts.v1.CreateLoyaltyProgramRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getCreateLoyaltyProgramMethod(), getCallOptions()), request);
    }

    /**
     *
     *
     * <pre>
     * Retrieves a `LoyaltyProgram` matching the requested name.
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<
            com.google.shopping.merchant.accounts.v1.LoyaltyProgram>
        getLoyaltyProgram(
            com.google.shopping.merchant.accounts.v1.GetLoyaltyProgramRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getGetLoyaltyProgramMethod(), getCallOptions()), request);
    }

    /**
     *
     *
     * <pre>
     * Retrieves a list of `LoyaltyProgram` for the account.
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<
            com.google.shopping.merchant.accounts.v1.ListLoyaltyProgramsResponse>
        listLoyaltyPrograms(
            com.google.shopping.merchant.accounts.v1.ListLoyaltyProgramsRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getListLoyaltyProgramsMethod(), getCallOptions()), request);
    }

    /**
     *
     *
     * <pre>
     * Updates the `LoyaltyProgram` matching the requested name.
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<
            com.google.shopping.merchant.accounts.v1.LoyaltyProgram>
        updateLoyaltyProgram(
            com.google.shopping.merchant.accounts.v1.UpdateLoyaltyProgramRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getUpdateLoyaltyProgramMethod(), getCallOptions()), request);
    }

    /**
     *
     *
     * <pre>
     * Deletes the `LoyaltyProgram` matching the requested name.
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<com.google.protobuf.Empty>
        deleteLoyaltyProgram(
            com.google.shopping.merchant.accounts.v1.DeleteLoyaltyProgramRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getDeleteLoyaltyProgramMethod(), getCallOptions()), request);
    }
  }

  private static final int METHODID_CREATE_LOYALTY_PROGRAM = 0;
  private static final int METHODID_GET_LOYALTY_PROGRAM = 1;
  private static final int METHODID_LIST_LOYALTY_PROGRAMS = 2;
  private static final int METHODID_UPDATE_LOYALTY_PROGRAM = 3;
  private static final int METHODID_DELETE_LOYALTY_PROGRAM = 4;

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
        case METHODID_CREATE_LOYALTY_PROGRAM:
          serviceImpl.createLoyaltyProgram(
              (com.google.shopping.merchant.accounts.v1.CreateLoyaltyProgramRequest) request,
              (io.grpc.stub.StreamObserver<com.google.shopping.merchant.accounts.v1.LoyaltyProgram>)
                  responseObserver);
          break;
        case METHODID_GET_LOYALTY_PROGRAM:
          serviceImpl.getLoyaltyProgram(
              (com.google.shopping.merchant.accounts.v1.GetLoyaltyProgramRequest) request,
              (io.grpc.stub.StreamObserver<com.google.shopping.merchant.accounts.v1.LoyaltyProgram>)
                  responseObserver);
          break;
        case METHODID_LIST_LOYALTY_PROGRAMS:
          serviceImpl.listLoyaltyPrograms(
              (com.google.shopping.merchant.accounts.v1.ListLoyaltyProgramsRequest) request,
              (io.grpc.stub.StreamObserver<
                      com.google.shopping.merchant.accounts.v1.ListLoyaltyProgramsResponse>)
                  responseObserver);
          break;
        case METHODID_UPDATE_LOYALTY_PROGRAM:
          serviceImpl.updateLoyaltyProgram(
              (com.google.shopping.merchant.accounts.v1.UpdateLoyaltyProgramRequest) request,
              (io.grpc.stub.StreamObserver<com.google.shopping.merchant.accounts.v1.LoyaltyProgram>)
                  responseObserver);
          break;
        case METHODID_DELETE_LOYALTY_PROGRAM:
          serviceImpl.deleteLoyaltyProgram(
              (com.google.shopping.merchant.accounts.v1.DeleteLoyaltyProgramRequest) request,
              (io.grpc.stub.StreamObserver<com.google.protobuf.Empty>) responseObserver);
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
            getCreateLoyaltyProgramMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.shopping.merchant.accounts.v1.CreateLoyaltyProgramRequest,
                    com.google.shopping.merchant.accounts.v1.LoyaltyProgram>(
                    service, METHODID_CREATE_LOYALTY_PROGRAM)))
        .addMethod(
            getGetLoyaltyProgramMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.shopping.merchant.accounts.v1.GetLoyaltyProgramRequest,
                    com.google.shopping.merchant.accounts.v1.LoyaltyProgram>(
                    service, METHODID_GET_LOYALTY_PROGRAM)))
        .addMethod(
            getListLoyaltyProgramsMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.shopping.merchant.accounts.v1.ListLoyaltyProgramsRequest,
                    com.google.shopping.merchant.accounts.v1.ListLoyaltyProgramsResponse>(
                    service, METHODID_LIST_LOYALTY_PROGRAMS)))
        .addMethod(
            getUpdateLoyaltyProgramMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.shopping.merchant.accounts.v1.UpdateLoyaltyProgramRequest,
                    com.google.shopping.merchant.accounts.v1.LoyaltyProgram>(
                    service, METHODID_UPDATE_LOYALTY_PROGRAM)))
        .addMethod(
            getDeleteLoyaltyProgramMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.shopping.merchant.accounts.v1.DeleteLoyaltyProgramRequest,
                    com.google.protobuf.Empty>(service, METHODID_DELETE_LOYALTY_PROGRAM)))
        .build();
  }

  private abstract static class LoyaltyProgramServiceBaseDescriptorSupplier
      implements io.grpc.protobuf.ProtoFileDescriptorSupplier,
          io.grpc.protobuf.ProtoServiceDescriptorSupplier {
    LoyaltyProgramServiceBaseDescriptorSupplier() {}

    @java.lang.Override
    public com.google.protobuf.Descriptors.FileDescriptor getFileDescriptor() {
      return com.google.shopping.merchant.accounts.v1.LoyaltyProgramProto.getDescriptor();
    }

    @java.lang.Override
    public com.google.protobuf.Descriptors.ServiceDescriptor getServiceDescriptor() {
      return getFileDescriptor().findServiceByName("LoyaltyProgramService");
    }
  }

  private static final class LoyaltyProgramServiceFileDescriptorSupplier
      extends LoyaltyProgramServiceBaseDescriptorSupplier {
    LoyaltyProgramServiceFileDescriptorSupplier() {}
  }

  private static final class LoyaltyProgramServiceMethodDescriptorSupplier
      extends LoyaltyProgramServiceBaseDescriptorSupplier
      implements io.grpc.protobuf.ProtoMethodDescriptorSupplier {
    private final java.lang.String methodName;

    LoyaltyProgramServiceMethodDescriptorSupplier(java.lang.String methodName) {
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
      synchronized (LoyaltyProgramServiceGrpc.class) {
        result = serviceDescriptor;
        if (result == null) {
          serviceDescriptor =
              result =
                  io.grpc.ServiceDescriptor.newBuilder(SERVICE_NAME)
                      .setSchemaDescriptor(new LoyaltyProgramServiceFileDescriptorSupplier())
                      .addMethod(getCreateLoyaltyProgramMethod())
                      .addMethod(getGetLoyaltyProgramMethod())
                      .addMethod(getListLoyaltyProgramsMethod())
                      .addMethod(getUpdateLoyaltyProgramMethod())
                      .addMethod(getDeleteLoyaltyProgramMethod())
                      .build();
        }
      }
    }
    return result;
  }
}

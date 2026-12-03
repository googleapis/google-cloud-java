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
package com.google.cloud.chronicle.v1;

import static io.grpc.MethodDescriptor.generateFullMethodName;

/**
 *
 *
 * <pre>
 * This service provides functionality for managing
 * FeaturedContentRule.
 * </pre>
 */
@io.grpc.stub.annotations.GrpcGenerated
public final class FeaturedContentRuleServiceGrpc {

  private FeaturedContentRuleServiceGrpc() {}

  public static final java.lang.String SERVICE_NAME =
      "google.cloud.chronicle.v1.FeaturedContentRuleService";

  // Static method descriptors that strictly reflect the proto.
  private static volatile io.grpc.MethodDescriptor<
          com.google.cloud.chronicle.v1.ListFeaturedContentRulesRequest,
          com.google.cloud.chronicle.v1.ListFeaturedContentRulesResponse>
      getListFeaturedContentRulesMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "ListFeaturedContentRules",
      requestType = com.google.cloud.chronicle.v1.ListFeaturedContentRulesRequest.class,
      responseType = com.google.cloud.chronicle.v1.ListFeaturedContentRulesResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.cloud.chronicle.v1.ListFeaturedContentRulesRequest,
          com.google.cloud.chronicle.v1.ListFeaturedContentRulesResponse>
      getListFeaturedContentRulesMethod() {
    io.grpc.MethodDescriptor<
            com.google.cloud.chronicle.v1.ListFeaturedContentRulesRequest,
            com.google.cloud.chronicle.v1.ListFeaturedContentRulesResponse>
        getListFeaturedContentRulesMethod;
    if ((getListFeaturedContentRulesMethod =
            FeaturedContentRuleServiceGrpc.getListFeaturedContentRulesMethod)
        == null) {
      synchronized (FeaturedContentRuleServiceGrpc.class) {
        if ((getListFeaturedContentRulesMethod =
                FeaturedContentRuleServiceGrpc.getListFeaturedContentRulesMethod)
            == null) {
          FeaturedContentRuleServiceGrpc.getListFeaturedContentRulesMethod =
              getListFeaturedContentRulesMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.cloud.chronicle.v1.ListFeaturedContentRulesRequest,
                          com.google.cloud.chronicle.v1.ListFeaturedContentRulesResponse>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(
                          generateFullMethodName(SERVICE_NAME, "ListFeaturedContentRules"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloud.chronicle.v1.ListFeaturedContentRulesRequest
                                  .getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloud.chronicle.v1.ListFeaturedContentRulesResponse
                                  .getDefaultInstance()))
                      .setSchemaDescriptor(
                          new FeaturedContentRuleServiceMethodDescriptorSupplier(
                              "ListFeaturedContentRules"))
                      .build();
        }
      }
    }
    return getListFeaturedContentRulesMethod;
  }

  /** Creates a new async stub that supports all call types for the service */
  public static FeaturedContentRuleServiceStub newStub(io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<FeaturedContentRuleServiceStub> factory =
        new io.grpc.stub.AbstractStub.StubFactory<FeaturedContentRuleServiceStub>() {
          @java.lang.Override
          public FeaturedContentRuleServiceStub newStub(
              io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
            return new FeaturedContentRuleServiceStub(channel, callOptions);
          }
        };
    return FeaturedContentRuleServiceStub.newStub(factory, channel);
  }

  /** Creates a new blocking-style stub that supports all types of calls on the service */
  public static FeaturedContentRuleServiceBlockingV2Stub newBlockingV2Stub(
      io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<FeaturedContentRuleServiceBlockingV2Stub> factory =
        new io.grpc.stub.AbstractStub.StubFactory<FeaturedContentRuleServiceBlockingV2Stub>() {
          @java.lang.Override
          public FeaturedContentRuleServiceBlockingV2Stub newStub(
              io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
            return new FeaturedContentRuleServiceBlockingV2Stub(channel, callOptions);
          }
        };
    return FeaturedContentRuleServiceBlockingV2Stub.newStub(factory, channel);
  }

  /**
   * Creates a new blocking-style stub that supports unary and streaming output calls on the service
   */
  public static FeaturedContentRuleServiceBlockingStub newBlockingStub(io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<FeaturedContentRuleServiceBlockingStub> factory =
        new io.grpc.stub.AbstractStub.StubFactory<FeaturedContentRuleServiceBlockingStub>() {
          @java.lang.Override
          public FeaturedContentRuleServiceBlockingStub newStub(
              io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
            return new FeaturedContentRuleServiceBlockingStub(channel, callOptions);
          }
        };
    return FeaturedContentRuleServiceBlockingStub.newStub(factory, channel);
  }

  /** Creates a new ListenableFuture-style stub that supports unary calls on the service */
  public static FeaturedContentRuleServiceFutureStub newFutureStub(io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<FeaturedContentRuleServiceFutureStub> factory =
        new io.grpc.stub.AbstractStub.StubFactory<FeaturedContentRuleServiceFutureStub>() {
          @java.lang.Override
          public FeaturedContentRuleServiceFutureStub newStub(
              io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
            return new FeaturedContentRuleServiceFutureStub(channel, callOptions);
          }
        };
    return FeaturedContentRuleServiceFutureStub.newStub(factory, channel);
  }

  /**
   *
   *
   * <pre>
   * This service provides functionality for managing
   * FeaturedContentRule.
   * </pre>
   */
  public interface AsyncService {

    /**
     *
     *
     * <pre>
     * Lists FeaturedContentRules
     * </pre>
     */
    default void listFeaturedContentRules(
        com.google.cloud.chronicle.v1.ListFeaturedContentRulesRequest request,
        io.grpc.stub.StreamObserver<com.google.cloud.chronicle.v1.ListFeaturedContentRulesResponse>
            responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getListFeaturedContentRulesMethod(), responseObserver);
    }
  }

  /**
   * Base class for the server implementation of the service FeaturedContentRuleService.
   *
   * <pre>
   * This service provides functionality for managing
   * FeaturedContentRule.
   * </pre>
   */
  public abstract static class FeaturedContentRuleServiceImplBase
      implements io.grpc.BindableService, AsyncService {

    @java.lang.Override
    public final io.grpc.ServerServiceDefinition bindService() {
      return FeaturedContentRuleServiceGrpc.bindService(this);
    }
  }

  /**
   * A stub to allow clients to do asynchronous rpc calls to service FeaturedContentRuleService.
   *
   * <pre>
   * This service provides functionality for managing
   * FeaturedContentRule.
   * </pre>
   */
  public static final class FeaturedContentRuleServiceStub
      extends io.grpc.stub.AbstractAsyncStub<FeaturedContentRuleServiceStub> {
    private FeaturedContentRuleServiceStub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected FeaturedContentRuleServiceStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new FeaturedContentRuleServiceStub(channel, callOptions);
    }

    /**
     *
     *
     * <pre>
     * Lists FeaturedContentRules
     * </pre>
     */
    public void listFeaturedContentRules(
        com.google.cloud.chronicle.v1.ListFeaturedContentRulesRequest request,
        io.grpc.stub.StreamObserver<com.google.cloud.chronicle.v1.ListFeaturedContentRulesResponse>
            responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getListFeaturedContentRulesMethod(), getCallOptions()),
          request,
          responseObserver);
    }
  }

  /**
   * A stub to allow clients to do synchronous rpc calls to service FeaturedContentRuleService.
   *
   * <pre>
   * This service provides functionality for managing
   * FeaturedContentRule.
   * </pre>
   */
  public static final class FeaturedContentRuleServiceBlockingV2Stub
      extends io.grpc.stub.AbstractBlockingStub<FeaturedContentRuleServiceBlockingV2Stub> {
    private FeaturedContentRuleServiceBlockingV2Stub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected FeaturedContentRuleServiceBlockingV2Stub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new FeaturedContentRuleServiceBlockingV2Stub(channel, callOptions);
    }

    /**
     *
     *
     * <pre>
     * Lists FeaturedContentRules
     * </pre>
     */
    public com.google.cloud.chronicle.v1.ListFeaturedContentRulesResponse listFeaturedContentRules(
        com.google.cloud.chronicle.v1.ListFeaturedContentRulesRequest request)
        throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getListFeaturedContentRulesMethod(), getCallOptions(), request);
    }
  }

  /**
   * A stub to allow clients to do limited synchronous rpc calls to service
   * FeaturedContentRuleService.
   *
   * <pre>
   * This service provides functionality for managing
   * FeaturedContentRule.
   * </pre>
   */
  public static final class FeaturedContentRuleServiceBlockingStub
      extends io.grpc.stub.AbstractBlockingStub<FeaturedContentRuleServiceBlockingStub> {
    private FeaturedContentRuleServiceBlockingStub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected FeaturedContentRuleServiceBlockingStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new FeaturedContentRuleServiceBlockingStub(channel, callOptions);
    }

    /**
     *
     *
     * <pre>
     * Lists FeaturedContentRules
     * </pre>
     */
    public com.google.cloud.chronicle.v1.ListFeaturedContentRulesResponse listFeaturedContentRules(
        com.google.cloud.chronicle.v1.ListFeaturedContentRulesRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getListFeaturedContentRulesMethod(), getCallOptions(), request);
    }
  }

  /**
   * A stub to allow clients to do ListenableFuture-style rpc calls to service
   * FeaturedContentRuleService.
   *
   * <pre>
   * This service provides functionality for managing
   * FeaturedContentRule.
   * </pre>
   */
  public static final class FeaturedContentRuleServiceFutureStub
      extends io.grpc.stub.AbstractFutureStub<FeaturedContentRuleServiceFutureStub> {
    private FeaturedContentRuleServiceFutureStub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected FeaturedContentRuleServiceFutureStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new FeaturedContentRuleServiceFutureStub(channel, callOptions);
    }

    /**
     *
     *
     * <pre>
     * Lists FeaturedContentRules
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<
            com.google.cloud.chronicle.v1.ListFeaturedContentRulesResponse>
        listFeaturedContentRules(
            com.google.cloud.chronicle.v1.ListFeaturedContentRulesRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getListFeaturedContentRulesMethod(), getCallOptions()), request);
    }
  }

  private static final int METHODID_LIST_FEATURED_CONTENT_RULES = 0;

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
        case METHODID_LIST_FEATURED_CONTENT_RULES:
          serviceImpl.listFeaturedContentRules(
              (com.google.cloud.chronicle.v1.ListFeaturedContentRulesRequest) request,
              (io.grpc.stub.StreamObserver<
                      com.google.cloud.chronicle.v1.ListFeaturedContentRulesResponse>)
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
            getListFeaturedContentRulesMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.cloud.chronicle.v1.ListFeaturedContentRulesRequest,
                    com.google.cloud.chronicle.v1.ListFeaturedContentRulesResponse>(
                    service, METHODID_LIST_FEATURED_CONTENT_RULES)))
        .build();
  }

  private abstract static class FeaturedContentRuleServiceBaseDescriptorSupplier
      implements io.grpc.protobuf.ProtoFileDescriptorSupplier,
          io.grpc.protobuf.ProtoServiceDescriptorSupplier {
    FeaturedContentRuleServiceBaseDescriptorSupplier() {}

    @java.lang.Override
    public com.google.protobuf.Descriptors.FileDescriptor getFileDescriptor() {
      return com.google.cloud.chronicle.v1.FeaturedContentRuleProto.getDescriptor();
    }

    @java.lang.Override
    public com.google.protobuf.Descriptors.ServiceDescriptor getServiceDescriptor() {
      return getFileDescriptor().findServiceByName("FeaturedContentRuleService");
    }
  }

  private static final class FeaturedContentRuleServiceFileDescriptorSupplier
      extends FeaturedContentRuleServiceBaseDescriptorSupplier {
    FeaturedContentRuleServiceFileDescriptorSupplier() {}
  }

  private static final class FeaturedContentRuleServiceMethodDescriptorSupplier
      extends FeaturedContentRuleServiceBaseDescriptorSupplier
      implements io.grpc.protobuf.ProtoMethodDescriptorSupplier {
    private final java.lang.String methodName;

    FeaturedContentRuleServiceMethodDescriptorSupplier(java.lang.String methodName) {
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
      synchronized (FeaturedContentRuleServiceGrpc.class) {
        result = serviceDescriptor;
        if (result == null) {
          serviceDescriptor =
              result =
                  io.grpc.ServiceDescriptor.newBuilder(SERVICE_NAME)
                      .setSchemaDescriptor(new FeaturedContentRuleServiceFileDescriptorSupplier())
                      .addMethod(getListFeaturedContentRulesMethod())
                      .build();
        }
      }
    }
    return result;
  }
}

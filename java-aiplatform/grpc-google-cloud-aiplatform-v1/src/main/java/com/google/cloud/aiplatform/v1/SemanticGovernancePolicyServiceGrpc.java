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
package com.google.cloud.aiplatform.v1;

import static io.grpc.MethodDescriptor.generateFullMethodName;

/**
 *
 *
 * <pre>
 * Manages SemanticGovernancePolicies.
 * A SemanticGovernancePolicy is a resource that represents a user-specified
 * policy applied to an Agent and optionally a specific Tool within that Agent.
 * </pre>
 */
@io.grpc.stub.annotations.GrpcGenerated
public final class SemanticGovernancePolicyServiceGrpc {

  private SemanticGovernancePolicyServiceGrpc() {}

  public static final java.lang.String SERVICE_NAME =
      "google.cloud.aiplatform.v1.SemanticGovernancePolicyService";

  // Static method descriptors that strictly reflect the proto.
  private static volatile io.grpc.MethodDescriptor<
          com.google.cloud.aiplatform.v1.CreateSemanticGovernancePolicyRequest,
          com.google.longrunning.Operation>
      getCreateSemanticGovernancePolicyMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "CreateSemanticGovernancePolicy",
      requestType = com.google.cloud.aiplatform.v1.CreateSemanticGovernancePolicyRequest.class,
      responseType = com.google.longrunning.Operation.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.cloud.aiplatform.v1.CreateSemanticGovernancePolicyRequest,
          com.google.longrunning.Operation>
      getCreateSemanticGovernancePolicyMethod() {
    io.grpc.MethodDescriptor<
            com.google.cloud.aiplatform.v1.CreateSemanticGovernancePolicyRequest,
            com.google.longrunning.Operation>
        getCreateSemanticGovernancePolicyMethod;
    if ((getCreateSemanticGovernancePolicyMethod =
            SemanticGovernancePolicyServiceGrpc.getCreateSemanticGovernancePolicyMethod)
        == null) {
      synchronized (SemanticGovernancePolicyServiceGrpc.class) {
        if ((getCreateSemanticGovernancePolicyMethod =
                SemanticGovernancePolicyServiceGrpc.getCreateSemanticGovernancePolicyMethod)
            == null) {
          SemanticGovernancePolicyServiceGrpc.getCreateSemanticGovernancePolicyMethod =
              getCreateSemanticGovernancePolicyMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.cloud.aiplatform.v1.CreateSemanticGovernancePolicyRequest,
                          com.google.longrunning.Operation>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(
                          generateFullMethodName(SERVICE_NAME, "CreateSemanticGovernancePolicy"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloud.aiplatform.v1.CreateSemanticGovernancePolicyRequest
                                  .getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.longrunning.Operation.getDefaultInstance()))
                      .setSchemaDescriptor(
                          new SemanticGovernancePolicyServiceMethodDescriptorSupplier(
                              "CreateSemanticGovernancePolicy"))
                      .build();
        }
      }
    }
    return getCreateSemanticGovernancePolicyMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.cloud.aiplatform.v1.GetSemanticGovernancePolicyRequest,
          com.google.cloud.aiplatform.v1.SemanticGovernancePolicy>
      getGetSemanticGovernancePolicyMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "GetSemanticGovernancePolicy",
      requestType = com.google.cloud.aiplatform.v1.GetSemanticGovernancePolicyRequest.class,
      responseType = com.google.cloud.aiplatform.v1.SemanticGovernancePolicy.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.cloud.aiplatform.v1.GetSemanticGovernancePolicyRequest,
          com.google.cloud.aiplatform.v1.SemanticGovernancePolicy>
      getGetSemanticGovernancePolicyMethod() {
    io.grpc.MethodDescriptor<
            com.google.cloud.aiplatform.v1.GetSemanticGovernancePolicyRequest,
            com.google.cloud.aiplatform.v1.SemanticGovernancePolicy>
        getGetSemanticGovernancePolicyMethod;
    if ((getGetSemanticGovernancePolicyMethod =
            SemanticGovernancePolicyServiceGrpc.getGetSemanticGovernancePolicyMethod)
        == null) {
      synchronized (SemanticGovernancePolicyServiceGrpc.class) {
        if ((getGetSemanticGovernancePolicyMethod =
                SemanticGovernancePolicyServiceGrpc.getGetSemanticGovernancePolicyMethod)
            == null) {
          SemanticGovernancePolicyServiceGrpc.getGetSemanticGovernancePolicyMethod =
              getGetSemanticGovernancePolicyMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.cloud.aiplatform.v1.GetSemanticGovernancePolicyRequest,
                          com.google.cloud.aiplatform.v1.SemanticGovernancePolicy>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(
                          generateFullMethodName(SERVICE_NAME, "GetSemanticGovernancePolicy"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloud.aiplatform.v1.GetSemanticGovernancePolicyRequest
                                  .getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloud.aiplatform.v1.SemanticGovernancePolicy
                                  .getDefaultInstance()))
                      .setSchemaDescriptor(
                          new SemanticGovernancePolicyServiceMethodDescriptorSupplier(
                              "GetSemanticGovernancePolicy"))
                      .build();
        }
      }
    }
    return getGetSemanticGovernancePolicyMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.cloud.aiplatform.v1.ListSemanticGovernancePoliciesRequest,
          com.google.cloud.aiplatform.v1.ListSemanticGovernancePoliciesResponse>
      getListSemanticGovernancePoliciesMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "ListSemanticGovernancePolicies",
      requestType = com.google.cloud.aiplatform.v1.ListSemanticGovernancePoliciesRequest.class,
      responseType = com.google.cloud.aiplatform.v1.ListSemanticGovernancePoliciesResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.cloud.aiplatform.v1.ListSemanticGovernancePoliciesRequest,
          com.google.cloud.aiplatform.v1.ListSemanticGovernancePoliciesResponse>
      getListSemanticGovernancePoliciesMethod() {
    io.grpc.MethodDescriptor<
            com.google.cloud.aiplatform.v1.ListSemanticGovernancePoliciesRequest,
            com.google.cloud.aiplatform.v1.ListSemanticGovernancePoliciesResponse>
        getListSemanticGovernancePoliciesMethod;
    if ((getListSemanticGovernancePoliciesMethod =
            SemanticGovernancePolicyServiceGrpc.getListSemanticGovernancePoliciesMethod)
        == null) {
      synchronized (SemanticGovernancePolicyServiceGrpc.class) {
        if ((getListSemanticGovernancePoliciesMethod =
                SemanticGovernancePolicyServiceGrpc.getListSemanticGovernancePoliciesMethod)
            == null) {
          SemanticGovernancePolicyServiceGrpc.getListSemanticGovernancePoliciesMethod =
              getListSemanticGovernancePoliciesMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.cloud.aiplatform.v1.ListSemanticGovernancePoliciesRequest,
                          com.google.cloud.aiplatform.v1.ListSemanticGovernancePoliciesResponse>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(
                          generateFullMethodName(SERVICE_NAME, "ListSemanticGovernancePolicies"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloud.aiplatform.v1.ListSemanticGovernancePoliciesRequest
                                  .getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloud.aiplatform.v1.ListSemanticGovernancePoliciesResponse
                                  .getDefaultInstance()))
                      .setSchemaDescriptor(
                          new SemanticGovernancePolicyServiceMethodDescriptorSupplier(
                              "ListSemanticGovernancePolicies"))
                      .build();
        }
      }
    }
    return getListSemanticGovernancePoliciesMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.cloud.aiplatform.v1.UpdateSemanticGovernancePolicyRequest,
          com.google.longrunning.Operation>
      getUpdateSemanticGovernancePolicyMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "UpdateSemanticGovernancePolicy",
      requestType = com.google.cloud.aiplatform.v1.UpdateSemanticGovernancePolicyRequest.class,
      responseType = com.google.longrunning.Operation.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.cloud.aiplatform.v1.UpdateSemanticGovernancePolicyRequest,
          com.google.longrunning.Operation>
      getUpdateSemanticGovernancePolicyMethod() {
    io.grpc.MethodDescriptor<
            com.google.cloud.aiplatform.v1.UpdateSemanticGovernancePolicyRequest,
            com.google.longrunning.Operation>
        getUpdateSemanticGovernancePolicyMethod;
    if ((getUpdateSemanticGovernancePolicyMethod =
            SemanticGovernancePolicyServiceGrpc.getUpdateSemanticGovernancePolicyMethod)
        == null) {
      synchronized (SemanticGovernancePolicyServiceGrpc.class) {
        if ((getUpdateSemanticGovernancePolicyMethod =
                SemanticGovernancePolicyServiceGrpc.getUpdateSemanticGovernancePolicyMethod)
            == null) {
          SemanticGovernancePolicyServiceGrpc.getUpdateSemanticGovernancePolicyMethod =
              getUpdateSemanticGovernancePolicyMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.cloud.aiplatform.v1.UpdateSemanticGovernancePolicyRequest,
                          com.google.longrunning.Operation>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(
                          generateFullMethodName(SERVICE_NAME, "UpdateSemanticGovernancePolicy"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloud.aiplatform.v1.UpdateSemanticGovernancePolicyRequest
                                  .getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.longrunning.Operation.getDefaultInstance()))
                      .setSchemaDescriptor(
                          new SemanticGovernancePolicyServiceMethodDescriptorSupplier(
                              "UpdateSemanticGovernancePolicy"))
                      .build();
        }
      }
    }
    return getUpdateSemanticGovernancePolicyMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.cloud.aiplatform.v1.DeleteSemanticGovernancePolicyRequest,
          com.google.longrunning.Operation>
      getDeleteSemanticGovernancePolicyMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "DeleteSemanticGovernancePolicy",
      requestType = com.google.cloud.aiplatform.v1.DeleteSemanticGovernancePolicyRequest.class,
      responseType = com.google.longrunning.Operation.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.cloud.aiplatform.v1.DeleteSemanticGovernancePolicyRequest,
          com.google.longrunning.Operation>
      getDeleteSemanticGovernancePolicyMethod() {
    io.grpc.MethodDescriptor<
            com.google.cloud.aiplatform.v1.DeleteSemanticGovernancePolicyRequest,
            com.google.longrunning.Operation>
        getDeleteSemanticGovernancePolicyMethod;
    if ((getDeleteSemanticGovernancePolicyMethod =
            SemanticGovernancePolicyServiceGrpc.getDeleteSemanticGovernancePolicyMethod)
        == null) {
      synchronized (SemanticGovernancePolicyServiceGrpc.class) {
        if ((getDeleteSemanticGovernancePolicyMethod =
                SemanticGovernancePolicyServiceGrpc.getDeleteSemanticGovernancePolicyMethod)
            == null) {
          SemanticGovernancePolicyServiceGrpc.getDeleteSemanticGovernancePolicyMethod =
              getDeleteSemanticGovernancePolicyMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.cloud.aiplatform.v1.DeleteSemanticGovernancePolicyRequest,
                          com.google.longrunning.Operation>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(
                          generateFullMethodName(SERVICE_NAME, "DeleteSemanticGovernancePolicy"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloud.aiplatform.v1.DeleteSemanticGovernancePolicyRequest
                                  .getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.longrunning.Operation.getDefaultInstance()))
                      .setSchemaDescriptor(
                          new SemanticGovernancePolicyServiceMethodDescriptorSupplier(
                              "DeleteSemanticGovernancePolicy"))
                      .build();
        }
      }
    }
    return getDeleteSemanticGovernancePolicyMethod;
  }

  /** Creates a new async stub that supports all call types for the service */
  public static SemanticGovernancePolicyServiceStub newStub(io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<SemanticGovernancePolicyServiceStub> factory =
        new io.grpc.stub.AbstractStub.StubFactory<SemanticGovernancePolicyServiceStub>() {
          @java.lang.Override
          public SemanticGovernancePolicyServiceStub newStub(
              io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
            return new SemanticGovernancePolicyServiceStub(channel, callOptions);
          }
        };
    return SemanticGovernancePolicyServiceStub.newStub(factory, channel);
  }

  /** Creates a new blocking-style stub that supports all types of calls on the service */
  public static SemanticGovernancePolicyServiceBlockingV2Stub newBlockingV2Stub(
      io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<SemanticGovernancePolicyServiceBlockingV2Stub> factory =
        new io.grpc.stub.AbstractStub.StubFactory<SemanticGovernancePolicyServiceBlockingV2Stub>() {
          @java.lang.Override
          public SemanticGovernancePolicyServiceBlockingV2Stub newStub(
              io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
            return new SemanticGovernancePolicyServiceBlockingV2Stub(channel, callOptions);
          }
        };
    return SemanticGovernancePolicyServiceBlockingV2Stub.newStub(factory, channel);
  }

  /**
   * Creates a new blocking-style stub that supports unary and streaming output calls on the service
   */
  public static SemanticGovernancePolicyServiceBlockingStub newBlockingStub(
      io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<SemanticGovernancePolicyServiceBlockingStub> factory =
        new io.grpc.stub.AbstractStub.StubFactory<SemanticGovernancePolicyServiceBlockingStub>() {
          @java.lang.Override
          public SemanticGovernancePolicyServiceBlockingStub newStub(
              io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
            return new SemanticGovernancePolicyServiceBlockingStub(channel, callOptions);
          }
        };
    return SemanticGovernancePolicyServiceBlockingStub.newStub(factory, channel);
  }

  /** Creates a new ListenableFuture-style stub that supports unary calls on the service */
  public static SemanticGovernancePolicyServiceFutureStub newFutureStub(io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<SemanticGovernancePolicyServiceFutureStub> factory =
        new io.grpc.stub.AbstractStub.StubFactory<SemanticGovernancePolicyServiceFutureStub>() {
          @java.lang.Override
          public SemanticGovernancePolicyServiceFutureStub newStub(
              io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
            return new SemanticGovernancePolicyServiceFutureStub(channel, callOptions);
          }
        };
    return SemanticGovernancePolicyServiceFutureStub.newStub(factory, channel);
  }

  /**
   *
   *
   * <pre>
   * Manages SemanticGovernancePolicies.
   * A SemanticGovernancePolicy is a resource that represents a user-specified
   * policy applied to an Agent and optionally a specific Tool within that Agent.
   * </pre>
   */
  public interface AsyncService {

    /**
     *
     *
     * <pre>
     * Creates a SemanticGovernancePolicy.
     * </pre>
     */
    default void createSemanticGovernancePolicy(
        com.google.cloud.aiplatform.v1.CreateSemanticGovernancePolicyRequest request,
        io.grpc.stub.StreamObserver<com.google.longrunning.Operation> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getCreateSemanticGovernancePolicyMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Gets a SemanticGovernancePolicy.
     * </pre>
     */
    default void getSemanticGovernancePolicy(
        com.google.cloud.aiplatform.v1.GetSemanticGovernancePolicyRequest request,
        io.grpc.stub.StreamObserver<com.google.cloud.aiplatform.v1.SemanticGovernancePolicy>
            responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getGetSemanticGovernancePolicyMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Lists SemanticGovernancePolicies in a given location.
     * </pre>
     */
    default void listSemanticGovernancePolicies(
        com.google.cloud.aiplatform.v1.ListSemanticGovernancePoliciesRequest request,
        io.grpc.stub.StreamObserver<
                com.google.cloud.aiplatform.v1.ListSemanticGovernancePoliciesResponse>
            responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getListSemanticGovernancePoliciesMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Updates a SemanticGovernancePolicy.
     * </pre>
     */
    default void updateSemanticGovernancePolicy(
        com.google.cloud.aiplatform.v1.UpdateSemanticGovernancePolicyRequest request,
        io.grpc.stub.StreamObserver<com.google.longrunning.Operation> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getUpdateSemanticGovernancePolicyMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Deletes a SemanticGovernancePolicy.
     * </pre>
     */
    default void deleteSemanticGovernancePolicy(
        com.google.cloud.aiplatform.v1.DeleteSemanticGovernancePolicyRequest request,
        io.grpc.stub.StreamObserver<com.google.longrunning.Operation> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getDeleteSemanticGovernancePolicyMethod(), responseObserver);
    }
  }

  /**
   * Base class for the server implementation of the service SemanticGovernancePolicyService.
   *
   * <pre>
   * Manages SemanticGovernancePolicies.
   * A SemanticGovernancePolicy is a resource that represents a user-specified
   * policy applied to an Agent and optionally a specific Tool within that Agent.
   * </pre>
   */
  public abstract static class SemanticGovernancePolicyServiceImplBase
      implements io.grpc.BindableService, AsyncService {

    @java.lang.Override
    public final io.grpc.ServerServiceDefinition bindService() {
      return SemanticGovernancePolicyServiceGrpc.bindService(this);
    }
  }

  /**
   * A stub to allow clients to do asynchronous rpc calls to service
   * SemanticGovernancePolicyService.
   *
   * <pre>
   * Manages SemanticGovernancePolicies.
   * A SemanticGovernancePolicy is a resource that represents a user-specified
   * policy applied to an Agent and optionally a specific Tool within that Agent.
   * </pre>
   */
  public static final class SemanticGovernancePolicyServiceStub
      extends io.grpc.stub.AbstractAsyncStub<SemanticGovernancePolicyServiceStub> {
    private SemanticGovernancePolicyServiceStub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected SemanticGovernancePolicyServiceStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new SemanticGovernancePolicyServiceStub(channel, callOptions);
    }

    /**
     *
     *
     * <pre>
     * Creates a SemanticGovernancePolicy.
     * </pre>
     */
    public void createSemanticGovernancePolicy(
        com.google.cloud.aiplatform.v1.CreateSemanticGovernancePolicyRequest request,
        io.grpc.stub.StreamObserver<com.google.longrunning.Operation> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getCreateSemanticGovernancePolicyMethod(), getCallOptions()),
          request,
          responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Gets a SemanticGovernancePolicy.
     * </pre>
     */
    public void getSemanticGovernancePolicy(
        com.google.cloud.aiplatform.v1.GetSemanticGovernancePolicyRequest request,
        io.grpc.stub.StreamObserver<com.google.cloud.aiplatform.v1.SemanticGovernancePolicy>
            responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getGetSemanticGovernancePolicyMethod(), getCallOptions()),
          request,
          responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Lists SemanticGovernancePolicies in a given location.
     * </pre>
     */
    public void listSemanticGovernancePolicies(
        com.google.cloud.aiplatform.v1.ListSemanticGovernancePoliciesRequest request,
        io.grpc.stub.StreamObserver<
                com.google.cloud.aiplatform.v1.ListSemanticGovernancePoliciesResponse>
            responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getListSemanticGovernancePoliciesMethod(), getCallOptions()),
          request,
          responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Updates a SemanticGovernancePolicy.
     * </pre>
     */
    public void updateSemanticGovernancePolicy(
        com.google.cloud.aiplatform.v1.UpdateSemanticGovernancePolicyRequest request,
        io.grpc.stub.StreamObserver<com.google.longrunning.Operation> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getUpdateSemanticGovernancePolicyMethod(), getCallOptions()),
          request,
          responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Deletes a SemanticGovernancePolicy.
     * </pre>
     */
    public void deleteSemanticGovernancePolicy(
        com.google.cloud.aiplatform.v1.DeleteSemanticGovernancePolicyRequest request,
        io.grpc.stub.StreamObserver<com.google.longrunning.Operation> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getDeleteSemanticGovernancePolicyMethod(), getCallOptions()),
          request,
          responseObserver);
    }
  }

  /**
   * A stub to allow clients to do synchronous rpc calls to service SemanticGovernancePolicyService.
   *
   * <pre>
   * Manages SemanticGovernancePolicies.
   * A SemanticGovernancePolicy is a resource that represents a user-specified
   * policy applied to an Agent and optionally a specific Tool within that Agent.
   * </pre>
   */
  public static final class SemanticGovernancePolicyServiceBlockingV2Stub
      extends io.grpc.stub.AbstractBlockingStub<SemanticGovernancePolicyServiceBlockingV2Stub> {
    private SemanticGovernancePolicyServiceBlockingV2Stub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected SemanticGovernancePolicyServiceBlockingV2Stub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new SemanticGovernancePolicyServiceBlockingV2Stub(channel, callOptions);
    }

    /**
     *
     *
     * <pre>
     * Creates a SemanticGovernancePolicy.
     * </pre>
     */
    public com.google.longrunning.Operation createSemanticGovernancePolicy(
        com.google.cloud.aiplatform.v1.CreateSemanticGovernancePolicyRequest request)
        throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getCreateSemanticGovernancePolicyMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Gets a SemanticGovernancePolicy.
     * </pre>
     */
    public com.google.cloud.aiplatform.v1.SemanticGovernancePolicy getSemanticGovernancePolicy(
        com.google.cloud.aiplatform.v1.GetSemanticGovernancePolicyRequest request)
        throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getGetSemanticGovernancePolicyMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Lists SemanticGovernancePolicies in a given location.
     * </pre>
     */
    public com.google.cloud.aiplatform.v1.ListSemanticGovernancePoliciesResponse
        listSemanticGovernancePolicies(
            com.google.cloud.aiplatform.v1.ListSemanticGovernancePoliciesRequest request)
            throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getListSemanticGovernancePoliciesMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Updates a SemanticGovernancePolicy.
     * </pre>
     */
    public com.google.longrunning.Operation updateSemanticGovernancePolicy(
        com.google.cloud.aiplatform.v1.UpdateSemanticGovernancePolicyRequest request)
        throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getUpdateSemanticGovernancePolicyMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Deletes a SemanticGovernancePolicy.
     * </pre>
     */
    public com.google.longrunning.Operation deleteSemanticGovernancePolicy(
        com.google.cloud.aiplatform.v1.DeleteSemanticGovernancePolicyRequest request)
        throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getDeleteSemanticGovernancePolicyMethod(), getCallOptions(), request);
    }
  }

  /**
   * A stub to allow clients to do limited synchronous rpc calls to service
   * SemanticGovernancePolicyService.
   *
   * <pre>
   * Manages SemanticGovernancePolicies.
   * A SemanticGovernancePolicy is a resource that represents a user-specified
   * policy applied to an Agent and optionally a specific Tool within that Agent.
   * </pre>
   */
  public static final class SemanticGovernancePolicyServiceBlockingStub
      extends io.grpc.stub.AbstractBlockingStub<SemanticGovernancePolicyServiceBlockingStub> {
    private SemanticGovernancePolicyServiceBlockingStub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected SemanticGovernancePolicyServiceBlockingStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new SemanticGovernancePolicyServiceBlockingStub(channel, callOptions);
    }

    /**
     *
     *
     * <pre>
     * Creates a SemanticGovernancePolicy.
     * </pre>
     */
    public com.google.longrunning.Operation createSemanticGovernancePolicy(
        com.google.cloud.aiplatform.v1.CreateSemanticGovernancePolicyRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getCreateSemanticGovernancePolicyMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Gets a SemanticGovernancePolicy.
     * </pre>
     */
    public com.google.cloud.aiplatform.v1.SemanticGovernancePolicy getSemanticGovernancePolicy(
        com.google.cloud.aiplatform.v1.GetSemanticGovernancePolicyRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getGetSemanticGovernancePolicyMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Lists SemanticGovernancePolicies in a given location.
     * </pre>
     */
    public com.google.cloud.aiplatform.v1.ListSemanticGovernancePoliciesResponse
        listSemanticGovernancePolicies(
            com.google.cloud.aiplatform.v1.ListSemanticGovernancePoliciesRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getListSemanticGovernancePoliciesMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Updates a SemanticGovernancePolicy.
     * </pre>
     */
    public com.google.longrunning.Operation updateSemanticGovernancePolicy(
        com.google.cloud.aiplatform.v1.UpdateSemanticGovernancePolicyRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getUpdateSemanticGovernancePolicyMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Deletes a SemanticGovernancePolicy.
     * </pre>
     */
    public com.google.longrunning.Operation deleteSemanticGovernancePolicy(
        com.google.cloud.aiplatform.v1.DeleteSemanticGovernancePolicyRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getDeleteSemanticGovernancePolicyMethod(), getCallOptions(), request);
    }
  }

  /**
   * A stub to allow clients to do ListenableFuture-style rpc calls to service
   * SemanticGovernancePolicyService.
   *
   * <pre>
   * Manages SemanticGovernancePolicies.
   * A SemanticGovernancePolicy is a resource that represents a user-specified
   * policy applied to an Agent and optionally a specific Tool within that Agent.
   * </pre>
   */
  public static final class SemanticGovernancePolicyServiceFutureStub
      extends io.grpc.stub.AbstractFutureStub<SemanticGovernancePolicyServiceFutureStub> {
    private SemanticGovernancePolicyServiceFutureStub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected SemanticGovernancePolicyServiceFutureStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new SemanticGovernancePolicyServiceFutureStub(channel, callOptions);
    }

    /**
     *
     *
     * <pre>
     * Creates a SemanticGovernancePolicy.
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<com.google.longrunning.Operation>
        createSemanticGovernancePolicy(
            com.google.cloud.aiplatform.v1.CreateSemanticGovernancePolicyRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getCreateSemanticGovernancePolicyMethod(), getCallOptions()),
          request);
    }

    /**
     *
     *
     * <pre>
     * Gets a SemanticGovernancePolicy.
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<
            com.google.cloud.aiplatform.v1.SemanticGovernancePolicy>
        getSemanticGovernancePolicy(
            com.google.cloud.aiplatform.v1.GetSemanticGovernancePolicyRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getGetSemanticGovernancePolicyMethod(), getCallOptions()), request);
    }

    /**
     *
     *
     * <pre>
     * Lists SemanticGovernancePolicies in a given location.
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<
            com.google.cloud.aiplatform.v1.ListSemanticGovernancePoliciesResponse>
        listSemanticGovernancePolicies(
            com.google.cloud.aiplatform.v1.ListSemanticGovernancePoliciesRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getListSemanticGovernancePoliciesMethod(), getCallOptions()),
          request);
    }

    /**
     *
     *
     * <pre>
     * Updates a SemanticGovernancePolicy.
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<com.google.longrunning.Operation>
        updateSemanticGovernancePolicy(
            com.google.cloud.aiplatform.v1.UpdateSemanticGovernancePolicyRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getUpdateSemanticGovernancePolicyMethod(), getCallOptions()),
          request);
    }

    /**
     *
     *
     * <pre>
     * Deletes a SemanticGovernancePolicy.
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<com.google.longrunning.Operation>
        deleteSemanticGovernancePolicy(
            com.google.cloud.aiplatform.v1.DeleteSemanticGovernancePolicyRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getDeleteSemanticGovernancePolicyMethod(), getCallOptions()),
          request);
    }
  }

  private static final int METHODID_CREATE_SEMANTIC_GOVERNANCE_POLICY = 0;
  private static final int METHODID_GET_SEMANTIC_GOVERNANCE_POLICY = 1;
  private static final int METHODID_LIST_SEMANTIC_GOVERNANCE_POLICIES = 2;
  private static final int METHODID_UPDATE_SEMANTIC_GOVERNANCE_POLICY = 3;
  private static final int METHODID_DELETE_SEMANTIC_GOVERNANCE_POLICY = 4;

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
        case METHODID_CREATE_SEMANTIC_GOVERNANCE_POLICY:
          serviceImpl.createSemanticGovernancePolicy(
              (com.google.cloud.aiplatform.v1.CreateSemanticGovernancePolicyRequest) request,
              (io.grpc.stub.StreamObserver<com.google.longrunning.Operation>) responseObserver);
          break;
        case METHODID_GET_SEMANTIC_GOVERNANCE_POLICY:
          serviceImpl.getSemanticGovernancePolicy(
              (com.google.cloud.aiplatform.v1.GetSemanticGovernancePolicyRequest) request,
              (io.grpc.stub.StreamObserver<com.google.cloud.aiplatform.v1.SemanticGovernancePolicy>)
                  responseObserver);
          break;
        case METHODID_LIST_SEMANTIC_GOVERNANCE_POLICIES:
          serviceImpl.listSemanticGovernancePolicies(
              (com.google.cloud.aiplatform.v1.ListSemanticGovernancePoliciesRequest) request,
              (io.grpc.stub.StreamObserver<
                      com.google.cloud.aiplatform.v1.ListSemanticGovernancePoliciesResponse>)
                  responseObserver);
          break;
        case METHODID_UPDATE_SEMANTIC_GOVERNANCE_POLICY:
          serviceImpl.updateSemanticGovernancePolicy(
              (com.google.cloud.aiplatform.v1.UpdateSemanticGovernancePolicyRequest) request,
              (io.grpc.stub.StreamObserver<com.google.longrunning.Operation>) responseObserver);
          break;
        case METHODID_DELETE_SEMANTIC_GOVERNANCE_POLICY:
          serviceImpl.deleteSemanticGovernancePolicy(
              (com.google.cloud.aiplatform.v1.DeleteSemanticGovernancePolicyRequest) request,
              (io.grpc.stub.StreamObserver<com.google.longrunning.Operation>) responseObserver);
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
            getCreateSemanticGovernancePolicyMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.cloud.aiplatform.v1.CreateSemanticGovernancePolicyRequest,
                    com.google.longrunning.Operation>(
                    service, METHODID_CREATE_SEMANTIC_GOVERNANCE_POLICY)))
        .addMethod(
            getGetSemanticGovernancePolicyMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.cloud.aiplatform.v1.GetSemanticGovernancePolicyRequest,
                    com.google.cloud.aiplatform.v1.SemanticGovernancePolicy>(
                    service, METHODID_GET_SEMANTIC_GOVERNANCE_POLICY)))
        .addMethod(
            getListSemanticGovernancePoliciesMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.cloud.aiplatform.v1.ListSemanticGovernancePoliciesRequest,
                    com.google.cloud.aiplatform.v1.ListSemanticGovernancePoliciesResponse>(
                    service, METHODID_LIST_SEMANTIC_GOVERNANCE_POLICIES)))
        .addMethod(
            getUpdateSemanticGovernancePolicyMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.cloud.aiplatform.v1.UpdateSemanticGovernancePolicyRequest,
                    com.google.longrunning.Operation>(
                    service, METHODID_UPDATE_SEMANTIC_GOVERNANCE_POLICY)))
        .addMethod(
            getDeleteSemanticGovernancePolicyMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.cloud.aiplatform.v1.DeleteSemanticGovernancePolicyRequest,
                    com.google.longrunning.Operation>(
                    service, METHODID_DELETE_SEMANTIC_GOVERNANCE_POLICY)))
        .build();
  }

  private abstract static class SemanticGovernancePolicyServiceBaseDescriptorSupplier
      implements io.grpc.protobuf.ProtoFileDescriptorSupplier,
          io.grpc.protobuf.ProtoServiceDescriptorSupplier {
    SemanticGovernancePolicyServiceBaseDescriptorSupplier() {}

    @java.lang.Override
    public com.google.protobuf.Descriptors.FileDescriptor getFileDescriptor() {
      return com.google.cloud.aiplatform.v1.SemanticGovernancePolicyServiceProto.getDescriptor();
    }

    @java.lang.Override
    public com.google.protobuf.Descriptors.ServiceDescriptor getServiceDescriptor() {
      return getFileDescriptor().findServiceByName("SemanticGovernancePolicyService");
    }
  }

  private static final class SemanticGovernancePolicyServiceFileDescriptorSupplier
      extends SemanticGovernancePolicyServiceBaseDescriptorSupplier {
    SemanticGovernancePolicyServiceFileDescriptorSupplier() {}
  }

  private static final class SemanticGovernancePolicyServiceMethodDescriptorSupplier
      extends SemanticGovernancePolicyServiceBaseDescriptorSupplier
      implements io.grpc.protobuf.ProtoMethodDescriptorSupplier {
    private final java.lang.String methodName;

    SemanticGovernancePolicyServiceMethodDescriptorSupplier(java.lang.String methodName) {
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
      synchronized (SemanticGovernancePolicyServiceGrpc.class) {
        result = serviceDescriptor;
        if (result == null) {
          serviceDescriptor =
              result =
                  io.grpc.ServiceDescriptor.newBuilder(SERVICE_NAME)
                      .setSchemaDescriptor(
                          new SemanticGovernancePolicyServiceFileDescriptorSupplier())
                      .addMethod(getCreateSemanticGovernancePolicyMethod())
                      .addMethod(getGetSemanticGovernancePolicyMethod())
                      .addMethod(getListSemanticGovernancePoliciesMethod())
                      .addMethod(getUpdateSemanticGovernancePolicyMethod())
                      .addMethod(getDeleteSemanticGovernancePolicyMethod())
                      .build();
        }
      }
    }
    return result;
  }
}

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
package com.google.cloud.universalledger.v1;

import static io.grpc.MethodDescriptor.generateFullMethodName;

/**
 *
 *
 * <pre>
 * A service for interacting with the Google Cloud Universal Ledger.
 * Endpoints are pre-created and managed by Google and cannot
 * be modified by users.
 * The names of available endpoints will be provided in the public
 * documentation.
 * An endpoint is a regional resource within a Universal Ledger network.
 * Requests sent to an endpoint may be routed to different validators in the
 * given network within the given region.
 * </pre>
 */
@io.grpc.stub.annotations.GrpcGenerated
public final class UniversalLedgerGrpc {

  private UniversalLedgerGrpc() {}

  public static final java.lang.String SERVICE_NAME =
      "google.cloud.universalledger.v1.UniversalLedger";

  // Static method descriptors that strictly reflect the proto.
  private static volatile io.grpc.MethodDescriptor<
          com.google.cloud.universalledger.v1.SubmitTransactionRequest,
          com.google.cloud.universalledger.v1.SubmitTransactionResponse>
      getSubmitTransactionMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "SubmitTransaction",
      requestType = com.google.cloud.universalledger.v1.SubmitTransactionRequest.class,
      responseType = com.google.cloud.universalledger.v1.SubmitTransactionResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.cloud.universalledger.v1.SubmitTransactionRequest,
          com.google.cloud.universalledger.v1.SubmitTransactionResponse>
      getSubmitTransactionMethod() {
    io.grpc.MethodDescriptor<
            com.google.cloud.universalledger.v1.SubmitTransactionRequest,
            com.google.cloud.universalledger.v1.SubmitTransactionResponse>
        getSubmitTransactionMethod;
    if ((getSubmitTransactionMethod = UniversalLedgerGrpc.getSubmitTransactionMethod) == null) {
      synchronized (UniversalLedgerGrpc.class) {
        if ((getSubmitTransactionMethod = UniversalLedgerGrpc.getSubmitTransactionMethod) == null) {
          UniversalLedgerGrpc.getSubmitTransactionMethod =
              getSubmitTransactionMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.cloud.universalledger.v1.SubmitTransactionRequest,
                          com.google.cloud.universalledger.v1.SubmitTransactionResponse>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(generateFullMethodName(SERVICE_NAME, "SubmitTransaction"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloud.universalledger.v1.SubmitTransactionRequest
                                  .getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloud.universalledger.v1.SubmitTransactionResponse
                                  .getDefaultInstance()))
                      .setSchemaDescriptor(
                          new UniversalLedgerMethodDescriptorSupplier("SubmitTransaction"))
                      .build();
        }
      }
    }
    return getSubmitTransactionMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.cloud.universalledger.v1.ListEndpointsRequest,
          com.google.cloud.universalledger.v1.ListEndpointsResponse>
      getListEndpointsMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "ListEndpoints",
      requestType = com.google.cloud.universalledger.v1.ListEndpointsRequest.class,
      responseType = com.google.cloud.universalledger.v1.ListEndpointsResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.cloud.universalledger.v1.ListEndpointsRequest,
          com.google.cloud.universalledger.v1.ListEndpointsResponse>
      getListEndpointsMethod() {
    io.grpc.MethodDescriptor<
            com.google.cloud.universalledger.v1.ListEndpointsRequest,
            com.google.cloud.universalledger.v1.ListEndpointsResponse>
        getListEndpointsMethod;
    if ((getListEndpointsMethod = UniversalLedgerGrpc.getListEndpointsMethod) == null) {
      synchronized (UniversalLedgerGrpc.class) {
        if ((getListEndpointsMethod = UniversalLedgerGrpc.getListEndpointsMethod) == null) {
          UniversalLedgerGrpc.getListEndpointsMethod =
              getListEndpointsMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.cloud.universalledger.v1.ListEndpointsRequest,
                          com.google.cloud.universalledger.v1.ListEndpointsResponse>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(generateFullMethodName(SERVICE_NAME, "ListEndpoints"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloud.universalledger.v1.ListEndpointsRequest
                                  .getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloud.universalledger.v1.ListEndpointsResponse
                                  .getDefaultInstance()))
                      .setSchemaDescriptor(
                          new UniversalLedgerMethodDescriptorSupplier("ListEndpoints"))
                      .build();
        }
      }
    }
    return getListEndpointsMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.cloud.universalledger.v1.GetEndpointRequest,
          com.google.cloud.universalledger.v1.Endpoint>
      getGetEndpointMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "GetEndpoint",
      requestType = com.google.cloud.universalledger.v1.GetEndpointRequest.class,
      responseType = com.google.cloud.universalledger.v1.Endpoint.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.cloud.universalledger.v1.GetEndpointRequest,
          com.google.cloud.universalledger.v1.Endpoint>
      getGetEndpointMethod() {
    io.grpc.MethodDescriptor<
            com.google.cloud.universalledger.v1.GetEndpointRequest,
            com.google.cloud.universalledger.v1.Endpoint>
        getGetEndpointMethod;
    if ((getGetEndpointMethod = UniversalLedgerGrpc.getGetEndpointMethod) == null) {
      synchronized (UniversalLedgerGrpc.class) {
        if ((getGetEndpointMethod = UniversalLedgerGrpc.getGetEndpointMethod) == null) {
          UniversalLedgerGrpc.getGetEndpointMethod =
              getGetEndpointMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.cloud.universalledger.v1.GetEndpointRequest,
                          com.google.cloud.universalledger.v1.Endpoint>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(generateFullMethodName(SERVICE_NAME, "GetEndpoint"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloud.universalledger.v1.GetEndpointRequest
                                  .getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloud.universalledger.v1.Endpoint.getDefaultInstance()))
                      .setSchemaDescriptor(
                          new UniversalLedgerMethodDescriptorSupplier("GetEndpoint"))
                      .build();
        }
      }
    }
    return getGetEndpointMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.cloud.universalledger.v1.SubmitOperationalTransactionRequest,
          com.google.cloud.universalledger.v1.SubmitOperationalTransactionResponse>
      getSubmitOperationalTransactionMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "SubmitOperationalTransaction",
      requestType = com.google.cloud.universalledger.v1.SubmitOperationalTransactionRequest.class,
      responseType = com.google.cloud.universalledger.v1.SubmitOperationalTransactionResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.cloud.universalledger.v1.SubmitOperationalTransactionRequest,
          com.google.cloud.universalledger.v1.SubmitOperationalTransactionResponse>
      getSubmitOperationalTransactionMethod() {
    io.grpc.MethodDescriptor<
            com.google.cloud.universalledger.v1.SubmitOperationalTransactionRequest,
            com.google.cloud.universalledger.v1.SubmitOperationalTransactionResponse>
        getSubmitOperationalTransactionMethod;
    if ((getSubmitOperationalTransactionMethod =
            UniversalLedgerGrpc.getSubmitOperationalTransactionMethod)
        == null) {
      synchronized (UniversalLedgerGrpc.class) {
        if ((getSubmitOperationalTransactionMethod =
                UniversalLedgerGrpc.getSubmitOperationalTransactionMethod)
            == null) {
          UniversalLedgerGrpc.getSubmitOperationalTransactionMethod =
              getSubmitOperationalTransactionMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.cloud.universalledger.v1.SubmitOperationalTransactionRequest,
                          com.google.cloud.universalledger.v1.SubmitOperationalTransactionResponse>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(
                          generateFullMethodName(SERVICE_NAME, "SubmitOperationalTransaction"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloud.universalledger.v1
                                  .SubmitOperationalTransactionRequest.getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloud.universalledger.v1
                                  .SubmitOperationalTransactionResponse.getDefaultInstance()))
                      .setSchemaDescriptor(
                          new UniversalLedgerMethodDescriptorSupplier(
                              "SubmitOperationalTransaction"))
                      .build();
        }
      }
    }
    return getSubmitOperationalTransactionMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.cloud.universalledger.v1.QueryTransactionStateRequest,
          com.google.cloud.universalledger.v1.QueryTransactionStateResponse>
      getQueryTransactionStateMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "QueryTransactionState",
      requestType = com.google.cloud.universalledger.v1.QueryTransactionStateRequest.class,
      responseType = com.google.cloud.universalledger.v1.QueryTransactionStateResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.cloud.universalledger.v1.QueryTransactionStateRequest,
          com.google.cloud.universalledger.v1.QueryTransactionStateResponse>
      getQueryTransactionStateMethod() {
    io.grpc.MethodDescriptor<
            com.google.cloud.universalledger.v1.QueryTransactionStateRequest,
            com.google.cloud.universalledger.v1.QueryTransactionStateResponse>
        getQueryTransactionStateMethod;
    if ((getQueryTransactionStateMethod = UniversalLedgerGrpc.getQueryTransactionStateMethod)
        == null) {
      synchronized (UniversalLedgerGrpc.class) {
        if ((getQueryTransactionStateMethod = UniversalLedgerGrpc.getQueryTransactionStateMethod)
            == null) {
          UniversalLedgerGrpc.getQueryTransactionStateMethod =
              getQueryTransactionStateMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.cloud.universalledger.v1.QueryTransactionStateRequest,
                          com.google.cloud.universalledger.v1.QueryTransactionStateResponse>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(
                          generateFullMethodName(SERVICE_NAME, "QueryTransactionState"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloud.universalledger.v1.QueryTransactionStateRequest
                                  .getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloud.universalledger.v1.QueryTransactionStateResponse
                                  .getDefaultInstance()))
                      .setSchemaDescriptor(
                          new UniversalLedgerMethodDescriptorSupplier("QueryTransactionState"))
                      .build();
        }
      }
    }
    return getQueryTransactionStateMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.cloud.universalledger.v1.QueryAccountRequest,
          com.google.cloud.universalledger.v1.QueryAccountResponse>
      getQueryAccountMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "QueryAccount",
      requestType = com.google.cloud.universalledger.v1.QueryAccountRequest.class,
      responseType = com.google.cloud.universalledger.v1.QueryAccountResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.cloud.universalledger.v1.QueryAccountRequest,
          com.google.cloud.universalledger.v1.QueryAccountResponse>
      getQueryAccountMethod() {
    io.grpc.MethodDescriptor<
            com.google.cloud.universalledger.v1.QueryAccountRequest,
            com.google.cloud.universalledger.v1.QueryAccountResponse>
        getQueryAccountMethod;
    if ((getQueryAccountMethod = UniversalLedgerGrpc.getQueryAccountMethod) == null) {
      synchronized (UniversalLedgerGrpc.class) {
        if ((getQueryAccountMethod = UniversalLedgerGrpc.getQueryAccountMethod) == null) {
          UniversalLedgerGrpc.getQueryAccountMethod =
              getQueryAccountMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.cloud.universalledger.v1.QueryAccountRequest,
                          com.google.cloud.universalledger.v1.QueryAccountResponse>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(generateFullMethodName(SERVICE_NAME, "QueryAccount"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloud.universalledger.v1.QueryAccountRequest
                                  .getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloud.universalledger.v1.QueryAccountResponse
                                  .getDefaultInstance()))
                      .setSchemaDescriptor(
                          new UniversalLedgerMethodDescriptorSupplier("QueryAccount"))
                      .build();
        }
      }
    }
    return getQueryAccountMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.cloud.universalledger.v1.QueryDataRequest,
          com.google.cloud.universalledger.v1.QueryDataResponse>
      getQueryDataMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "QueryData",
      requestType = com.google.cloud.universalledger.v1.QueryDataRequest.class,
      responseType = com.google.cloud.universalledger.v1.QueryDataResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.cloud.universalledger.v1.QueryDataRequest,
          com.google.cloud.universalledger.v1.QueryDataResponse>
      getQueryDataMethod() {
    io.grpc.MethodDescriptor<
            com.google.cloud.universalledger.v1.QueryDataRequest,
            com.google.cloud.universalledger.v1.QueryDataResponse>
        getQueryDataMethod;
    if ((getQueryDataMethod = UniversalLedgerGrpc.getQueryDataMethod) == null) {
      synchronized (UniversalLedgerGrpc.class) {
        if ((getQueryDataMethod = UniversalLedgerGrpc.getQueryDataMethod) == null) {
          UniversalLedgerGrpc.getQueryDataMethod =
              getQueryDataMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.cloud.universalledger.v1.QueryDataRequest,
                          com.google.cloud.universalledger.v1.QueryDataResponse>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(generateFullMethodName(SERVICE_NAME, "QueryData"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloud.universalledger.v1.QueryDataRequest
                                  .getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloud.universalledger.v1.QueryDataResponse
                                  .getDefaultInstance()))
                      .setSchemaDescriptor(new UniversalLedgerMethodDescriptorSupplier("QueryData"))
                      .build();
        }
      }
    }
    return getQueryDataMethod;
  }

  /** Creates a new async stub that supports all call types for the service */
  public static UniversalLedgerStub newStub(io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<UniversalLedgerStub> factory =
        new io.grpc.stub.AbstractStub.StubFactory<UniversalLedgerStub>() {
          @java.lang.Override
          public UniversalLedgerStub newStub(
              io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
            return new UniversalLedgerStub(channel, callOptions);
          }
        };
    return UniversalLedgerStub.newStub(factory, channel);
  }

  /** Creates a new blocking-style stub that supports all types of calls on the service */
  public static UniversalLedgerBlockingV2Stub newBlockingV2Stub(io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<UniversalLedgerBlockingV2Stub> factory =
        new io.grpc.stub.AbstractStub.StubFactory<UniversalLedgerBlockingV2Stub>() {
          @java.lang.Override
          public UniversalLedgerBlockingV2Stub newStub(
              io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
            return new UniversalLedgerBlockingV2Stub(channel, callOptions);
          }
        };
    return UniversalLedgerBlockingV2Stub.newStub(factory, channel);
  }

  /**
   * Creates a new blocking-style stub that supports unary and streaming output calls on the service
   */
  public static UniversalLedgerBlockingStub newBlockingStub(io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<UniversalLedgerBlockingStub> factory =
        new io.grpc.stub.AbstractStub.StubFactory<UniversalLedgerBlockingStub>() {
          @java.lang.Override
          public UniversalLedgerBlockingStub newStub(
              io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
            return new UniversalLedgerBlockingStub(channel, callOptions);
          }
        };
    return UniversalLedgerBlockingStub.newStub(factory, channel);
  }

  /** Creates a new ListenableFuture-style stub that supports unary calls on the service */
  public static UniversalLedgerFutureStub newFutureStub(io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<UniversalLedgerFutureStub> factory =
        new io.grpc.stub.AbstractStub.StubFactory<UniversalLedgerFutureStub>() {
          @java.lang.Override
          public UniversalLedgerFutureStub newStub(
              io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
            return new UniversalLedgerFutureStub(channel, callOptions);
          }
        };
    return UniversalLedgerFutureStub.newStub(factory, channel);
  }

  /**
   *
   *
   * <pre>
   * A service for interacting with the Google Cloud Universal Ledger.
   * Endpoints are pre-created and managed by Google and cannot
   * be modified by users.
   * The names of available endpoints will be provided in the public
   * documentation.
   * An endpoint is a regional resource within a Universal Ledger network.
   * Requests sent to an endpoint may be routed to different validators in the
   * given network within the given region.
   * </pre>
   */
  public interface AsyncService {

    /**
     *
     *
     * <pre>
     * Submits a transaction to the network.
     * The request is first validated for basic correctness. If validation fails,
     * the request will fail immediately.
     * If validation succeeds, this method returns only after the transaction has
     * been replicated across a majority of validators in the network, or until
     * the request fails.
     * </pre>
     */
    default void submitTransaction(
        com.google.cloud.universalledger.v1.SubmitTransactionRequest request,
        io.grpc.stub.StreamObserver<com.google.cloud.universalledger.v1.SubmitTransactionResponse>
            responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getSubmitTransactionMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Lists all endpoints for a given project and location.
     * </pre>
     */
    default void listEndpoints(
        com.google.cloud.universalledger.v1.ListEndpointsRequest request,
        io.grpc.stub.StreamObserver<com.google.cloud.universalledger.v1.ListEndpointsResponse>
            responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getListEndpointsMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Gets the details of a specific endpoint.
     * </pre>
     */
    default void getEndpoint(
        com.google.cloud.universalledger.v1.GetEndpointRequest request,
        io.grpc.stub.StreamObserver<com.google.cloud.universalledger.v1.Endpoint>
            responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getGetEndpointMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Submits an operational transaction to the network.
     * This method returns only after the transaction has been replicated across a
     * majority of validators in the network, or if the transaction fails.
     * </pre>
     */
    default void submitOperationalTransaction(
        com.google.cloud.universalledger.v1.SubmitOperationalTransactionRequest request,
        io.grpc.stub.StreamObserver<
                com.google.cloud.universalledger.v1.SubmitOperationalTransactionResponse>
            responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getSubmitOperationalTransactionMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Deprecated: Use the
     * [QueryData][google.cloud.universalledger.v1.UniversalLedger.QueryData]
     * method instead. Queries the state of a transaction. This method can be
     * called for any transaction submitted to the network. The returned
     * transaction details may vary between calls, because an endpoint may route
     * requests to different validators within the network and region, and the
     * validators may not be at the same round ID at any given time.
     * </pre>
     */
    @java.lang.Deprecated
    default void queryTransactionState(
        com.google.cloud.universalledger.v1.QueryTransactionStateRequest request,
        io.grpc.stub.StreamObserver<
                com.google.cloud.universalledger.v1.QueryTransactionStateResponse>
            responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getQueryTransactionStateMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Deprecated: Use the
     * [QueryData][google.cloud.universalledger.v1.UniversalLedger.QueryData]
     * method instead. Queries all the information stored about an account in the
     * network. The returned account details may vary between calls, because an
     * endpoint may route requests to different validators within the network and
     * region, and the validators may not be at the same round ID at any given
     * time.
     * </pre>
     */
    @java.lang.Deprecated
    default void queryAccount(
        com.google.cloud.universalledger.v1.QueryAccountRequest request,
        io.grpc.stub.StreamObserver<com.google.cloud.universalledger.v1.QueryAccountResponse>
            responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getQueryAccountMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Queries the network for information stored on the ledger,
     * such as accounts and transactions.
     * Access to certain sensitive fields, such as account balances, may be
     * restricted based on the identity of the sender derived from the signature
     * in the request. If the sender lacks permission, sensitive fields will be
     * redacted from the response and reported in the `redacted_fields` field.
     * </pre>
     */
    default void queryData(
        com.google.cloud.universalledger.v1.QueryDataRequest request,
        io.grpc.stub.StreamObserver<com.google.cloud.universalledger.v1.QueryDataResponse>
            responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getQueryDataMethod(), responseObserver);
    }
  }

  /**
   * Base class for the server implementation of the service UniversalLedger.
   *
   * <pre>
   * A service for interacting with the Google Cloud Universal Ledger.
   * Endpoints are pre-created and managed by Google and cannot
   * be modified by users.
   * The names of available endpoints will be provided in the public
   * documentation.
   * An endpoint is a regional resource within a Universal Ledger network.
   * Requests sent to an endpoint may be routed to different validators in the
   * given network within the given region.
   * </pre>
   */
  public abstract static class UniversalLedgerImplBase
      implements io.grpc.BindableService, AsyncService {

    @java.lang.Override
    public final io.grpc.ServerServiceDefinition bindService() {
      return UniversalLedgerGrpc.bindService(this);
    }
  }

  /**
   * A stub to allow clients to do asynchronous rpc calls to service UniversalLedger.
   *
   * <pre>
   * A service for interacting with the Google Cloud Universal Ledger.
   * Endpoints are pre-created and managed by Google and cannot
   * be modified by users.
   * The names of available endpoints will be provided in the public
   * documentation.
   * An endpoint is a regional resource within a Universal Ledger network.
   * Requests sent to an endpoint may be routed to different validators in the
   * given network within the given region.
   * </pre>
   */
  public static final class UniversalLedgerStub
      extends io.grpc.stub.AbstractAsyncStub<UniversalLedgerStub> {
    private UniversalLedgerStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected UniversalLedgerStub build(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new UniversalLedgerStub(channel, callOptions);
    }

    /**
     *
     *
     * <pre>
     * Submits a transaction to the network.
     * The request is first validated for basic correctness. If validation fails,
     * the request will fail immediately.
     * If validation succeeds, this method returns only after the transaction has
     * been replicated across a majority of validators in the network, or until
     * the request fails.
     * </pre>
     */
    public void submitTransaction(
        com.google.cloud.universalledger.v1.SubmitTransactionRequest request,
        io.grpc.stub.StreamObserver<com.google.cloud.universalledger.v1.SubmitTransactionResponse>
            responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getSubmitTransactionMethod(), getCallOptions()),
          request,
          responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Lists all endpoints for a given project and location.
     * </pre>
     */
    public void listEndpoints(
        com.google.cloud.universalledger.v1.ListEndpointsRequest request,
        io.grpc.stub.StreamObserver<com.google.cloud.universalledger.v1.ListEndpointsResponse>
            responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getListEndpointsMethod(), getCallOptions()),
          request,
          responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Gets the details of a specific endpoint.
     * </pre>
     */
    public void getEndpoint(
        com.google.cloud.universalledger.v1.GetEndpointRequest request,
        io.grpc.stub.StreamObserver<com.google.cloud.universalledger.v1.Endpoint>
            responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getGetEndpointMethod(), getCallOptions()),
          request,
          responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Submits an operational transaction to the network.
     * This method returns only after the transaction has been replicated across a
     * majority of validators in the network, or if the transaction fails.
     * </pre>
     */
    public void submitOperationalTransaction(
        com.google.cloud.universalledger.v1.SubmitOperationalTransactionRequest request,
        io.grpc.stub.StreamObserver<
                com.google.cloud.universalledger.v1.SubmitOperationalTransactionResponse>
            responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getSubmitOperationalTransactionMethod(), getCallOptions()),
          request,
          responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Deprecated: Use the
     * [QueryData][google.cloud.universalledger.v1.UniversalLedger.QueryData]
     * method instead. Queries the state of a transaction. This method can be
     * called for any transaction submitted to the network. The returned
     * transaction details may vary between calls, because an endpoint may route
     * requests to different validators within the network and region, and the
     * validators may not be at the same round ID at any given time.
     * </pre>
     */
    @java.lang.Deprecated
    public void queryTransactionState(
        com.google.cloud.universalledger.v1.QueryTransactionStateRequest request,
        io.grpc.stub.StreamObserver<
                com.google.cloud.universalledger.v1.QueryTransactionStateResponse>
            responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getQueryTransactionStateMethod(), getCallOptions()),
          request,
          responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Deprecated: Use the
     * [QueryData][google.cloud.universalledger.v1.UniversalLedger.QueryData]
     * method instead. Queries all the information stored about an account in the
     * network. The returned account details may vary between calls, because an
     * endpoint may route requests to different validators within the network and
     * region, and the validators may not be at the same round ID at any given
     * time.
     * </pre>
     */
    @java.lang.Deprecated
    public void queryAccount(
        com.google.cloud.universalledger.v1.QueryAccountRequest request,
        io.grpc.stub.StreamObserver<com.google.cloud.universalledger.v1.QueryAccountResponse>
            responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getQueryAccountMethod(), getCallOptions()),
          request,
          responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Queries the network for information stored on the ledger,
     * such as accounts and transactions.
     * Access to certain sensitive fields, such as account balances, may be
     * restricted based on the identity of the sender derived from the signature
     * in the request. If the sender lacks permission, sensitive fields will be
     * redacted from the response and reported in the `redacted_fields` field.
     * </pre>
     */
    public void queryData(
        com.google.cloud.universalledger.v1.QueryDataRequest request,
        io.grpc.stub.StreamObserver<com.google.cloud.universalledger.v1.QueryDataResponse>
            responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getQueryDataMethod(), getCallOptions()), request, responseObserver);
    }
  }

  /**
   * A stub to allow clients to do synchronous rpc calls to service UniversalLedger.
   *
   * <pre>
   * A service for interacting with the Google Cloud Universal Ledger.
   * Endpoints are pre-created and managed by Google and cannot
   * be modified by users.
   * The names of available endpoints will be provided in the public
   * documentation.
   * An endpoint is a regional resource within a Universal Ledger network.
   * Requests sent to an endpoint may be routed to different validators in the
   * given network within the given region.
   * </pre>
   */
  public static final class UniversalLedgerBlockingV2Stub
      extends io.grpc.stub.AbstractBlockingStub<UniversalLedgerBlockingV2Stub> {
    private UniversalLedgerBlockingV2Stub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected UniversalLedgerBlockingV2Stub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new UniversalLedgerBlockingV2Stub(channel, callOptions);
    }

    /**
     *
     *
     * <pre>
     * Submits a transaction to the network.
     * The request is first validated for basic correctness. If validation fails,
     * the request will fail immediately.
     * If validation succeeds, this method returns only after the transaction has
     * been replicated across a majority of validators in the network, or until
     * the request fails.
     * </pre>
     */
    public com.google.cloud.universalledger.v1.SubmitTransactionResponse submitTransaction(
        com.google.cloud.universalledger.v1.SubmitTransactionRequest request)
        throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getSubmitTransactionMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Lists all endpoints for a given project and location.
     * </pre>
     */
    public com.google.cloud.universalledger.v1.ListEndpointsResponse listEndpoints(
        com.google.cloud.universalledger.v1.ListEndpointsRequest request)
        throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getListEndpointsMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Gets the details of a specific endpoint.
     * </pre>
     */
    public com.google.cloud.universalledger.v1.Endpoint getEndpoint(
        com.google.cloud.universalledger.v1.GetEndpointRequest request)
        throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getGetEndpointMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Submits an operational transaction to the network.
     * This method returns only after the transaction has been replicated across a
     * majority of validators in the network, or if the transaction fails.
     * </pre>
     */
    public com.google.cloud.universalledger.v1.SubmitOperationalTransactionResponse
        submitOperationalTransaction(
            com.google.cloud.universalledger.v1.SubmitOperationalTransactionRequest request)
            throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getSubmitOperationalTransactionMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Deprecated: Use the
     * [QueryData][google.cloud.universalledger.v1.UniversalLedger.QueryData]
     * method instead. Queries the state of a transaction. This method can be
     * called for any transaction submitted to the network. The returned
     * transaction details may vary between calls, because an endpoint may route
     * requests to different validators within the network and region, and the
     * validators may not be at the same round ID at any given time.
     * </pre>
     */
    @java.lang.Deprecated
    public com.google.cloud.universalledger.v1.QueryTransactionStateResponse queryTransactionState(
        com.google.cloud.universalledger.v1.QueryTransactionStateRequest request)
        throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getQueryTransactionStateMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Deprecated: Use the
     * [QueryData][google.cloud.universalledger.v1.UniversalLedger.QueryData]
     * method instead. Queries all the information stored about an account in the
     * network. The returned account details may vary between calls, because an
     * endpoint may route requests to different validators within the network and
     * region, and the validators may not be at the same round ID at any given
     * time.
     * </pre>
     */
    @java.lang.Deprecated
    public com.google.cloud.universalledger.v1.QueryAccountResponse queryAccount(
        com.google.cloud.universalledger.v1.QueryAccountRequest request)
        throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getQueryAccountMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Queries the network for information stored on the ledger,
     * such as accounts and transactions.
     * Access to certain sensitive fields, such as account balances, may be
     * restricted based on the identity of the sender derived from the signature
     * in the request. If the sender lacks permission, sensitive fields will be
     * redacted from the response and reported in the `redacted_fields` field.
     * </pre>
     */
    public com.google.cloud.universalledger.v1.QueryDataResponse queryData(
        com.google.cloud.universalledger.v1.QueryDataRequest request)
        throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getQueryDataMethod(), getCallOptions(), request);
    }
  }

  /**
   * A stub to allow clients to do limited synchronous rpc calls to service UniversalLedger.
   *
   * <pre>
   * A service for interacting with the Google Cloud Universal Ledger.
   * Endpoints are pre-created and managed by Google and cannot
   * be modified by users.
   * The names of available endpoints will be provided in the public
   * documentation.
   * An endpoint is a regional resource within a Universal Ledger network.
   * Requests sent to an endpoint may be routed to different validators in the
   * given network within the given region.
   * </pre>
   */
  public static final class UniversalLedgerBlockingStub
      extends io.grpc.stub.AbstractBlockingStub<UniversalLedgerBlockingStub> {
    private UniversalLedgerBlockingStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected UniversalLedgerBlockingStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new UniversalLedgerBlockingStub(channel, callOptions);
    }

    /**
     *
     *
     * <pre>
     * Submits a transaction to the network.
     * The request is first validated for basic correctness. If validation fails,
     * the request will fail immediately.
     * If validation succeeds, this method returns only after the transaction has
     * been replicated across a majority of validators in the network, or until
     * the request fails.
     * </pre>
     */
    public com.google.cloud.universalledger.v1.SubmitTransactionResponse submitTransaction(
        com.google.cloud.universalledger.v1.SubmitTransactionRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getSubmitTransactionMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Lists all endpoints for a given project and location.
     * </pre>
     */
    public com.google.cloud.universalledger.v1.ListEndpointsResponse listEndpoints(
        com.google.cloud.universalledger.v1.ListEndpointsRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getListEndpointsMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Gets the details of a specific endpoint.
     * </pre>
     */
    public com.google.cloud.universalledger.v1.Endpoint getEndpoint(
        com.google.cloud.universalledger.v1.GetEndpointRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getGetEndpointMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Submits an operational transaction to the network.
     * This method returns only after the transaction has been replicated across a
     * majority of validators in the network, or if the transaction fails.
     * </pre>
     */
    public com.google.cloud.universalledger.v1.SubmitOperationalTransactionResponse
        submitOperationalTransaction(
            com.google.cloud.universalledger.v1.SubmitOperationalTransactionRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getSubmitOperationalTransactionMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Deprecated: Use the
     * [QueryData][google.cloud.universalledger.v1.UniversalLedger.QueryData]
     * method instead. Queries the state of a transaction. This method can be
     * called for any transaction submitted to the network. The returned
     * transaction details may vary between calls, because an endpoint may route
     * requests to different validators within the network and region, and the
     * validators may not be at the same round ID at any given time.
     * </pre>
     */
    @java.lang.Deprecated
    public com.google.cloud.universalledger.v1.QueryTransactionStateResponse queryTransactionState(
        com.google.cloud.universalledger.v1.QueryTransactionStateRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getQueryTransactionStateMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Deprecated: Use the
     * [QueryData][google.cloud.universalledger.v1.UniversalLedger.QueryData]
     * method instead. Queries all the information stored about an account in the
     * network. The returned account details may vary between calls, because an
     * endpoint may route requests to different validators within the network and
     * region, and the validators may not be at the same round ID at any given
     * time.
     * </pre>
     */
    @java.lang.Deprecated
    public com.google.cloud.universalledger.v1.QueryAccountResponse queryAccount(
        com.google.cloud.universalledger.v1.QueryAccountRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getQueryAccountMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Queries the network for information stored on the ledger,
     * such as accounts and transactions.
     * Access to certain sensitive fields, such as account balances, may be
     * restricted based on the identity of the sender derived from the signature
     * in the request. If the sender lacks permission, sensitive fields will be
     * redacted from the response and reported in the `redacted_fields` field.
     * </pre>
     */
    public com.google.cloud.universalledger.v1.QueryDataResponse queryData(
        com.google.cloud.universalledger.v1.QueryDataRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getQueryDataMethod(), getCallOptions(), request);
    }
  }

  /**
   * A stub to allow clients to do ListenableFuture-style rpc calls to service UniversalLedger.
   *
   * <pre>
   * A service for interacting with the Google Cloud Universal Ledger.
   * Endpoints are pre-created and managed by Google and cannot
   * be modified by users.
   * The names of available endpoints will be provided in the public
   * documentation.
   * An endpoint is a regional resource within a Universal Ledger network.
   * Requests sent to an endpoint may be routed to different validators in the
   * given network within the given region.
   * </pre>
   */
  public static final class UniversalLedgerFutureStub
      extends io.grpc.stub.AbstractFutureStub<UniversalLedgerFutureStub> {
    private UniversalLedgerFutureStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected UniversalLedgerFutureStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new UniversalLedgerFutureStub(channel, callOptions);
    }

    /**
     *
     *
     * <pre>
     * Submits a transaction to the network.
     * The request is first validated for basic correctness. If validation fails,
     * the request will fail immediately.
     * If validation succeeds, this method returns only after the transaction has
     * been replicated across a majority of validators in the network, or until
     * the request fails.
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<
            com.google.cloud.universalledger.v1.SubmitTransactionResponse>
        submitTransaction(com.google.cloud.universalledger.v1.SubmitTransactionRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getSubmitTransactionMethod(), getCallOptions()), request);
    }

    /**
     *
     *
     * <pre>
     * Lists all endpoints for a given project and location.
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<
            com.google.cloud.universalledger.v1.ListEndpointsResponse>
        listEndpoints(com.google.cloud.universalledger.v1.ListEndpointsRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getListEndpointsMethod(), getCallOptions()), request);
    }

    /**
     *
     *
     * <pre>
     * Gets the details of a specific endpoint.
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<
            com.google.cloud.universalledger.v1.Endpoint>
        getEndpoint(com.google.cloud.universalledger.v1.GetEndpointRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getGetEndpointMethod(), getCallOptions()), request);
    }

    /**
     *
     *
     * <pre>
     * Submits an operational transaction to the network.
     * This method returns only after the transaction has been replicated across a
     * majority of validators in the network, or if the transaction fails.
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<
            com.google.cloud.universalledger.v1.SubmitOperationalTransactionResponse>
        submitOperationalTransaction(
            com.google.cloud.universalledger.v1.SubmitOperationalTransactionRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getSubmitOperationalTransactionMethod(), getCallOptions()), request);
    }

    /**
     *
     *
     * <pre>
     * Deprecated: Use the
     * [QueryData][google.cloud.universalledger.v1.UniversalLedger.QueryData]
     * method instead. Queries the state of a transaction. This method can be
     * called for any transaction submitted to the network. The returned
     * transaction details may vary between calls, because an endpoint may route
     * requests to different validators within the network and region, and the
     * validators may not be at the same round ID at any given time.
     * </pre>
     */
    @java.lang.Deprecated
    public com.google.common.util.concurrent.ListenableFuture<
            com.google.cloud.universalledger.v1.QueryTransactionStateResponse>
        queryTransactionState(
            com.google.cloud.universalledger.v1.QueryTransactionStateRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getQueryTransactionStateMethod(), getCallOptions()), request);
    }

    /**
     *
     *
     * <pre>
     * Deprecated: Use the
     * [QueryData][google.cloud.universalledger.v1.UniversalLedger.QueryData]
     * method instead. Queries all the information stored about an account in the
     * network. The returned account details may vary between calls, because an
     * endpoint may route requests to different validators within the network and
     * region, and the validators may not be at the same round ID at any given
     * time.
     * </pre>
     */
    @java.lang.Deprecated
    public com.google.common.util.concurrent.ListenableFuture<
            com.google.cloud.universalledger.v1.QueryAccountResponse>
        queryAccount(com.google.cloud.universalledger.v1.QueryAccountRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getQueryAccountMethod(), getCallOptions()), request);
    }

    /**
     *
     *
     * <pre>
     * Queries the network for information stored on the ledger,
     * such as accounts and transactions.
     * Access to certain sensitive fields, such as account balances, may be
     * restricted based on the identity of the sender derived from the signature
     * in the request. If the sender lacks permission, sensitive fields will be
     * redacted from the response and reported in the `redacted_fields` field.
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<
            com.google.cloud.universalledger.v1.QueryDataResponse>
        queryData(com.google.cloud.universalledger.v1.QueryDataRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getQueryDataMethod(), getCallOptions()), request);
    }
  }

  private static final int METHODID_SUBMIT_TRANSACTION = 0;
  private static final int METHODID_LIST_ENDPOINTS = 1;
  private static final int METHODID_GET_ENDPOINT = 2;
  private static final int METHODID_SUBMIT_OPERATIONAL_TRANSACTION = 3;
  private static final int METHODID_QUERY_TRANSACTION_STATE = 4;
  private static final int METHODID_QUERY_ACCOUNT = 5;
  private static final int METHODID_QUERY_DATA = 6;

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
        case METHODID_SUBMIT_TRANSACTION:
          serviceImpl.submitTransaction(
              (com.google.cloud.universalledger.v1.SubmitTransactionRequest) request,
              (io.grpc.stub.StreamObserver<
                      com.google.cloud.universalledger.v1.SubmitTransactionResponse>)
                  responseObserver);
          break;
        case METHODID_LIST_ENDPOINTS:
          serviceImpl.listEndpoints(
              (com.google.cloud.universalledger.v1.ListEndpointsRequest) request,
              (io.grpc.stub.StreamObserver<
                      com.google.cloud.universalledger.v1.ListEndpointsResponse>)
                  responseObserver);
          break;
        case METHODID_GET_ENDPOINT:
          serviceImpl.getEndpoint(
              (com.google.cloud.universalledger.v1.GetEndpointRequest) request,
              (io.grpc.stub.StreamObserver<com.google.cloud.universalledger.v1.Endpoint>)
                  responseObserver);
          break;
        case METHODID_SUBMIT_OPERATIONAL_TRANSACTION:
          serviceImpl.submitOperationalTransaction(
              (com.google.cloud.universalledger.v1.SubmitOperationalTransactionRequest) request,
              (io.grpc.stub.StreamObserver<
                      com.google.cloud.universalledger.v1.SubmitOperationalTransactionResponse>)
                  responseObserver);
          break;
        case METHODID_QUERY_TRANSACTION_STATE:
          serviceImpl.queryTransactionState(
              (com.google.cloud.universalledger.v1.QueryTransactionStateRequest) request,
              (io.grpc.stub.StreamObserver<
                      com.google.cloud.universalledger.v1.QueryTransactionStateResponse>)
                  responseObserver);
          break;
        case METHODID_QUERY_ACCOUNT:
          serviceImpl.queryAccount(
              (com.google.cloud.universalledger.v1.QueryAccountRequest) request,
              (io.grpc.stub.StreamObserver<
                      com.google.cloud.universalledger.v1.QueryAccountResponse>)
                  responseObserver);
          break;
        case METHODID_QUERY_DATA:
          serviceImpl.queryData(
              (com.google.cloud.universalledger.v1.QueryDataRequest) request,
              (io.grpc.stub.StreamObserver<com.google.cloud.universalledger.v1.QueryDataResponse>)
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
            getSubmitTransactionMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.cloud.universalledger.v1.SubmitTransactionRequest,
                    com.google.cloud.universalledger.v1.SubmitTransactionResponse>(
                    service, METHODID_SUBMIT_TRANSACTION)))
        .addMethod(
            getListEndpointsMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.cloud.universalledger.v1.ListEndpointsRequest,
                    com.google.cloud.universalledger.v1.ListEndpointsResponse>(
                    service, METHODID_LIST_ENDPOINTS)))
        .addMethod(
            getGetEndpointMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.cloud.universalledger.v1.GetEndpointRequest,
                    com.google.cloud.universalledger.v1.Endpoint>(service, METHODID_GET_ENDPOINT)))
        .addMethod(
            getSubmitOperationalTransactionMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.cloud.universalledger.v1.SubmitOperationalTransactionRequest,
                    com.google.cloud.universalledger.v1.SubmitOperationalTransactionResponse>(
                    service, METHODID_SUBMIT_OPERATIONAL_TRANSACTION)))
        .addMethod(
            getQueryTransactionStateMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.cloud.universalledger.v1.QueryTransactionStateRequest,
                    com.google.cloud.universalledger.v1.QueryTransactionStateResponse>(
                    service, METHODID_QUERY_TRANSACTION_STATE)))
        .addMethod(
            getQueryAccountMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.cloud.universalledger.v1.QueryAccountRequest,
                    com.google.cloud.universalledger.v1.QueryAccountResponse>(
                    service, METHODID_QUERY_ACCOUNT)))
        .addMethod(
            getQueryDataMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.cloud.universalledger.v1.QueryDataRequest,
                    com.google.cloud.universalledger.v1.QueryDataResponse>(
                    service, METHODID_QUERY_DATA)))
        .build();
  }

  private abstract static class UniversalLedgerBaseDescriptorSupplier
      implements io.grpc.protobuf.ProtoFileDescriptorSupplier,
          io.grpc.protobuf.ProtoServiceDescriptorSupplier {
    UniversalLedgerBaseDescriptorSupplier() {}

    @java.lang.Override
    public com.google.protobuf.Descriptors.FileDescriptor getFileDescriptor() {
      return com.google.cloud.universalledger.v1.UniversalLedgerProto.getDescriptor();
    }

    @java.lang.Override
    public com.google.protobuf.Descriptors.ServiceDescriptor getServiceDescriptor() {
      return getFileDescriptor().findServiceByName("UniversalLedger");
    }
  }

  private static final class UniversalLedgerFileDescriptorSupplier
      extends UniversalLedgerBaseDescriptorSupplier {
    UniversalLedgerFileDescriptorSupplier() {}
  }

  private static final class UniversalLedgerMethodDescriptorSupplier
      extends UniversalLedgerBaseDescriptorSupplier
      implements io.grpc.protobuf.ProtoMethodDescriptorSupplier {
    private final java.lang.String methodName;

    UniversalLedgerMethodDescriptorSupplier(java.lang.String methodName) {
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
      synchronized (UniversalLedgerGrpc.class) {
        result = serviceDescriptor;
        if (result == null) {
          serviceDescriptor =
              result =
                  io.grpc.ServiceDescriptor.newBuilder(SERVICE_NAME)
                      .setSchemaDescriptor(new UniversalLedgerFileDescriptorSupplier())
                      .addMethod(getSubmitTransactionMethod())
                      .addMethod(getListEndpointsMethod())
                      .addMethod(getGetEndpointMethod())
                      .addMethod(getSubmitOperationalTransactionMethod())
                      .addMethod(getQueryTransactionStateMethod())
                      .addMethod(getQueryAccountMethod())
                      .addMethod(getQueryDataMethod())
                      .build();
        }
      }
    }
    return result;
  }
}

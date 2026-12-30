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
package com.google.cloud.agentregistryendpoint.v1;

import static io.grpc.MethodDescriptor.generateFullMethodName;

/**
 *
 *
 * <pre>
 * The localized dataplane API for Agent Registry.
 * This service provides access to the local catalog of agents and tools,
 * allowing agents at runtime to quickly and securely look up peer agents or
 * tools without querying the global control plane.
 * </pre>
 */
@io.grpc.stub.annotations.GrpcGenerated
public final class AgentRegistryEndpointGrpc {

  private AgentRegistryEndpointGrpc() {}

  public static final java.lang.String SERVICE_NAME =
      "google.cloud.agentregistryendpoint.v1.AgentRegistryEndpoint";

  // Static method descriptors that strictly reflect the proto.
  private static volatile io.grpc.MethodDescriptor<
          com.google.cloud.agentregistryendpoint.v1.GetAiApplicationMcpServerRequest,
          com.google.cloud.agentregistry.v1.McpServer>
      getGetAiApplicationMcpServerMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "GetAiApplicationMcpServer",
      requestType =
          com.google.cloud.agentregistryendpoint.v1.GetAiApplicationMcpServerRequest.class,
      responseType = com.google.cloud.agentregistry.v1.McpServer.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.cloud.agentregistryendpoint.v1.GetAiApplicationMcpServerRequest,
          com.google.cloud.agentregistry.v1.McpServer>
      getGetAiApplicationMcpServerMethod() {
    io.grpc.MethodDescriptor<
            com.google.cloud.agentregistryendpoint.v1.GetAiApplicationMcpServerRequest,
            com.google.cloud.agentregistry.v1.McpServer>
        getGetAiApplicationMcpServerMethod;
    if ((getGetAiApplicationMcpServerMethod =
            AgentRegistryEndpointGrpc.getGetAiApplicationMcpServerMethod)
        == null) {
      synchronized (AgentRegistryEndpointGrpc.class) {
        if ((getGetAiApplicationMcpServerMethod =
                AgentRegistryEndpointGrpc.getGetAiApplicationMcpServerMethod)
            == null) {
          AgentRegistryEndpointGrpc.getGetAiApplicationMcpServerMethod =
              getGetAiApplicationMcpServerMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.cloud.agentregistryendpoint.v1.GetAiApplicationMcpServerRequest,
                          com.google.cloud.agentregistry.v1.McpServer>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(
                          generateFullMethodName(SERVICE_NAME, "GetAiApplicationMcpServer"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloud.agentregistryendpoint.v1
                                  .GetAiApplicationMcpServerRequest.getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloud.agentregistry.v1.McpServer.getDefaultInstance()))
                      .setSchemaDescriptor(
                          new AgentRegistryEndpointMethodDescriptorSupplier(
                              "GetAiApplicationMcpServer"))
                      .build();
        }
      }
    }
    return getGetAiApplicationMcpServerMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.cloud.agentregistryendpoint.v1.GetAiApplicationEndpointRequest,
          com.google.cloud.agentregistry.v1.Endpoint>
      getGetAiApplicationEndpointMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "GetAiApplicationEndpoint",
      requestType = com.google.cloud.agentregistryendpoint.v1.GetAiApplicationEndpointRequest.class,
      responseType = com.google.cloud.agentregistry.v1.Endpoint.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.cloud.agentregistryendpoint.v1.GetAiApplicationEndpointRequest,
          com.google.cloud.agentregistry.v1.Endpoint>
      getGetAiApplicationEndpointMethod() {
    io.grpc.MethodDescriptor<
            com.google.cloud.agentregistryendpoint.v1.GetAiApplicationEndpointRequest,
            com.google.cloud.agentregistry.v1.Endpoint>
        getGetAiApplicationEndpointMethod;
    if ((getGetAiApplicationEndpointMethod =
            AgentRegistryEndpointGrpc.getGetAiApplicationEndpointMethod)
        == null) {
      synchronized (AgentRegistryEndpointGrpc.class) {
        if ((getGetAiApplicationEndpointMethod =
                AgentRegistryEndpointGrpc.getGetAiApplicationEndpointMethod)
            == null) {
          AgentRegistryEndpointGrpc.getGetAiApplicationEndpointMethod =
              getGetAiApplicationEndpointMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.cloud.agentregistryendpoint.v1.GetAiApplicationEndpointRequest,
                          com.google.cloud.agentregistry.v1.Endpoint>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(
                          generateFullMethodName(SERVICE_NAME, "GetAiApplicationEndpoint"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloud.agentregistryendpoint.v1
                                  .GetAiApplicationEndpointRequest.getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloud.agentregistry.v1.Endpoint.getDefaultInstance()))
                      .setSchemaDescriptor(
                          new AgentRegistryEndpointMethodDescriptorSupplier(
                              "GetAiApplicationEndpoint"))
                      .build();
        }
      }
    }
    return getGetAiApplicationEndpointMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.cloud.agentregistryendpoint.v1.ListAiApplicationAgentsRequest,
          com.google.cloud.agentregistryendpoint.v1.ListAiApplicationAgentsResponse>
      getListAiApplicationAgentsMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "ListAiApplicationAgents",
      requestType = com.google.cloud.agentregistryendpoint.v1.ListAiApplicationAgentsRequest.class,
      responseType =
          com.google.cloud.agentregistryendpoint.v1.ListAiApplicationAgentsResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.cloud.agentregistryendpoint.v1.ListAiApplicationAgentsRequest,
          com.google.cloud.agentregistryendpoint.v1.ListAiApplicationAgentsResponse>
      getListAiApplicationAgentsMethod() {
    io.grpc.MethodDescriptor<
            com.google.cloud.agentregistryendpoint.v1.ListAiApplicationAgentsRequest,
            com.google.cloud.agentregistryendpoint.v1.ListAiApplicationAgentsResponse>
        getListAiApplicationAgentsMethod;
    if ((getListAiApplicationAgentsMethod =
            AgentRegistryEndpointGrpc.getListAiApplicationAgentsMethod)
        == null) {
      synchronized (AgentRegistryEndpointGrpc.class) {
        if ((getListAiApplicationAgentsMethod =
                AgentRegistryEndpointGrpc.getListAiApplicationAgentsMethod)
            == null) {
          AgentRegistryEndpointGrpc.getListAiApplicationAgentsMethod =
              getListAiApplicationAgentsMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.cloud.agentregistryendpoint.v1.ListAiApplicationAgentsRequest,
                          com.google.cloud.agentregistryendpoint.v1.ListAiApplicationAgentsResponse>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(
                          generateFullMethodName(SERVICE_NAME, "ListAiApplicationAgents"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloud.agentregistryendpoint.v1
                                  .ListAiApplicationAgentsRequest.getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloud.agentregistryendpoint.v1
                                  .ListAiApplicationAgentsResponse.getDefaultInstance()))
                      .setSchemaDescriptor(
                          new AgentRegistryEndpointMethodDescriptorSupplier(
                              "ListAiApplicationAgents"))
                      .build();
        }
      }
    }
    return getListAiApplicationAgentsMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.cloud.agentregistryendpoint.v1.ListAiApplicationMcpServersRequest,
          com.google.cloud.agentregistryendpoint.v1.ListAiApplicationMcpServersResponse>
      getListAiApplicationMcpServersMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "ListAiApplicationMcpServers",
      requestType =
          com.google.cloud.agentregistryendpoint.v1.ListAiApplicationMcpServersRequest.class,
      responseType =
          com.google.cloud.agentregistryendpoint.v1.ListAiApplicationMcpServersResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.cloud.agentregistryendpoint.v1.ListAiApplicationMcpServersRequest,
          com.google.cloud.agentregistryendpoint.v1.ListAiApplicationMcpServersResponse>
      getListAiApplicationMcpServersMethod() {
    io.grpc.MethodDescriptor<
            com.google.cloud.agentregistryendpoint.v1.ListAiApplicationMcpServersRequest,
            com.google.cloud.agentregistryendpoint.v1.ListAiApplicationMcpServersResponse>
        getListAiApplicationMcpServersMethod;
    if ((getListAiApplicationMcpServersMethod =
            AgentRegistryEndpointGrpc.getListAiApplicationMcpServersMethod)
        == null) {
      synchronized (AgentRegistryEndpointGrpc.class) {
        if ((getListAiApplicationMcpServersMethod =
                AgentRegistryEndpointGrpc.getListAiApplicationMcpServersMethod)
            == null) {
          AgentRegistryEndpointGrpc.getListAiApplicationMcpServersMethod =
              getListAiApplicationMcpServersMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.cloud.agentregistryendpoint.v1
                              .ListAiApplicationMcpServersRequest,
                          com.google.cloud.agentregistryendpoint.v1
                              .ListAiApplicationMcpServersResponse>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(
                          generateFullMethodName(SERVICE_NAME, "ListAiApplicationMcpServers"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloud.agentregistryendpoint.v1
                                  .ListAiApplicationMcpServersRequest.getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloud.agentregistryendpoint.v1
                                  .ListAiApplicationMcpServersResponse.getDefaultInstance()))
                      .setSchemaDescriptor(
                          new AgentRegistryEndpointMethodDescriptorSupplier(
                              "ListAiApplicationMcpServers"))
                      .build();
        }
      }
    }
    return getListAiApplicationMcpServersMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.cloud.agentregistryendpoint.v1.ListAiApplicationEndpointsRequest,
          com.google.cloud.agentregistryendpoint.v1.ListAiApplicationEndpointsResponse>
      getListAiApplicationEndpointsMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "ListAiApplicationEndpoints",
      requestType =
          com.google.cloud.agentregistryendpoint.v1.ListAiApplicationEndpointsRequest.class,
      responseType =
          com.google.cloud.agentregistryendpoint.v1.ListAiApplicationEndpointsResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.cloud.agentregistryendpoint.v1.ListAiApplicationEndpointsRequest,
          com.google.cloud.agentregistryendpoint.v1.ListAiApplicationEndpointsResponse>
      getListAiApplicationEndpointsMethod() {
    io.grpc.MethodDescriptor<
            com.google.cloud.agentregistryendpoint.v1.ListAiApplicationEndpointsRequest,
            com.google.cloud.agentregistryendpoint.v1.ListAiApplicationEndpointsResponse>
        getListAiApplicationEndpointsMethod;
    if ((getListAiApplicationEndpointsMethod =
            AgentRegistryEndpointGrpc.getListAiApplicationEndpointsMethod)
        == null) {
      synchronized (AgentRegistryEndpointGrpc.class) {
        if ((getListAiApplicationEndpointsMethod =
                AgentRegistryEndpointGrpc.getListAiApplicationEndpointsMethod)
            == null) {
          AgentRegistryEndpointGrpc.getListAiApplicationEndpointsMethod =
              getListAiApplicationEndpointsMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.cloud.agentregistryendpoint.v1.ListAiApplicationEndpointsRequest,
                          com.google.cloud.agentregistryendpoint.v1
                              .ListAiApplicationEndpointsResponse>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(
                          generateFullMethodName(SERVICE_NAME, "ListAiApplicationEndpoints"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloud.agentregistryendpoint.v1
                                  .ListAiApplicationEndpointsRequest.getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloud.agentregistryendpoint.v1
                                  .ListAiApplicationEndpointsResponse.getDefaultInstance()))
                      .setSchemaDescriptor(
                          new AgentRegistryEndpointMethodDescriptorSupplier(
                              "ListAiApplicationEndpoints"))
                      .build();
        }
      }
    }
    return getListAiApplicationEndpointsMethod;
  }

  /** Creates a new async stub that supports all call types for the service */
  public static AgentRegistryEndpointStub newStub(io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<AgentRegistryEndpointStub> factory =
        new io.grpc.stub.AbstractStub.StubFactory<AgentRegistryEndpointStub>() {
          @java.lang.Override
          public AgentRegistryEndpointStub newStub(
              io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
            return new AgentRegistryEndpointStub(channel, callOptions);
          }
        };
    return AgentRegistryEndpointStub.newStub(factory, channel);
  }

  /** Creates a new blocking-style stub that supports all types of calls on the service */
  public static AgentRegistryEndpointBlockingV2Stub newBlockingV2Stub(io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<AgentRegistryEndpointBlockingV2Stub> factory =
        new io.grpc.stub.AbstractStub.StubFactory<AgentRegistryEndpointBlockingV2Stub>() {
          @java.lang.Override
          public AgentRegistryEndpointBlockingV2Stub newStub(
              io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
            return new AgentRegistryEndpointBlockingV2Stub(channel, callOptions);
          }
        };
    return AgentRegistryEndpointBlockingV2Stub.newStub(factory, channel);
  }

  /**
   * Creates a new blocking-style stub that supports unary and streaming output calls on the service
   */
  public static AgentRegistryEndpointBlockingStub newBlockingStub(io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<AgentRegistryEndpointBlockingStub> factory =
        new io.grpc.stub.AbstractStub.StubFactory<AgentRegistryEndpointBlockingStub>() {
          @java.lang.Override
          public AgentRegistryEndpointBlockingStub newStub(
              io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
            return new AgentRegistryEndpointBlockingStub(channel, callOptions);
          }
        };
    return AgentRegistryEndpointBlockingStub.newStub(factory, channel);
  }

  /** Creates a new ListenableFuture-style stub that supports unary calls on the service */
  public static AgentRegistryEndpointFutureStub newFutureStub(io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<AgentRegistryEndpointFutureStub> factory =
        new io.grpc.stub.AbstractStub.StubFactory<AgentRegistryEndpointFutureStub>() {
          @java.lang.Override
          public AgentRegistryEndpointFutureStub newStub(
              io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
            return new AgentRegistryEndpointFutureStub(channel, callOptions);
          }
        };
    return AgentRegistryEndpointFutureStub.newStub(factory, channel);
  }

  /**
   *
   *
   * <pre>
   * The localized dataplane API for Agent Registry.
   * This service provides access to the local catalog of agents and tools,
   * allowing agents at runtime to quickly and securely look up peer agents or
   * tools without querying the global control plane.
   * </pre>
   */
  public interface AsyncService {

    /**
     *
     *
     * <pre>
     * Gets an MCP server active within the localized dataplane of the AI
     * Application.
     * </pre>
     */
    default void getAiApplicationMcpServer(
        com.google.cloud.agentregistryendpoint.v1.GetAiApplicationMcpServerRequest request,
        io.grpc.stub.StreamObserver<com.google.cloud.agentregistry.v1.McpServer> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getGetAiApplicationMcpServerMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Gets an endpoint active within the localized dataplane of the AI
     * Application.
     * </pre>
     */
    default void getAiApplicationEndpoint(
        com.google.cloud.agentregistryendpoint.v1.GetAiApplicationEndpointRequest request,
        io.grpc.stub.StreamObserver<com.google.cloud.agentregistry.v1.Endpoint> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getGetAiApplicationEndpointMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Lists agents active within the localized dataplane of the AI Application.
     * </pre>
     */
    default void listAiApplicationAgents(
        com.google.cloud.agentregistryendpoint.v1.ListAiApplicationAgentsRequest request,
        io.grpc.stub.StreamObserver<
                com.google.cloud.agentregistryendpoint.v1.ListAiApplicationAgentsResponse>
            responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getListAiApplicationAgentsMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Lists MCP servers active within the localized dataplane of the AI
     * Application.
     * </pre>
     */
    default void listAiApplicationMcpServers(
        com.google.cloud.agentregistryendpoint.v1.ListAiApplicationMcpServersRequest request,
        io.grpc.stub.StreamObserver<
                com.google.cloud.agentregistryendpoint.v1.ListAiApplicationMcpServersResponse>
            responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getListAiApplicationMcpServersMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Lists endpoints active within the localized dataplane of the AI
     * Application.
     * </pre>
     */
    default void listAiApplicationEndpoints(
        com.google.cloud.agentregistryendpoint.v1.ListAiApplicationEndpointsRequest request,
        io.grpc.stub.StreamObserver<
                com.google.cloud.agentregistryendpoint.v1.ListAiApplicationEndpointsResponse>
            responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getListAiApplicationEndpointsMethod(), responseObserver);
    }
  }

  /**
   * Base class for the server implementation of the service AgentRegistryEndpoint.
   *
   * <pre>
   * The localized dataplane API for Agent Registry.
   * This service provides access to the local catalog of agents and tools,
   * allowing agents at runtime to quickly and securely look up peer agents or
   * tools without querying the global control plane.
   * </pre>
   */
  public abstract static class AgentRegistryEndpointImplBase
      implements io.grpc.BindableService, AsyncService {

    @java.lang.Override
    public final io.grpc.ServerServiceDefinition bindService() {
      return AgentRegistryEndpointGrpc.bindService(this);
    }
  }

  /**
   * A stub to allow clients to do asynchronous rpc calls to service AgentRegistryEndpoint.
   *
   * <pre>
   * The localized dataplane API for Agent Registry.
   * This service provides access to the local catalog of agents and tools,
   * allowing agents at runtime to quickly and securely look up peer agents or
   * tools without querying the global control plane.
   * </pre>
   */
  public static final class AgentRegistryEndpointStub
      extends io.grpc.stub.AbstractAsyncStub<AgentRegistryEndpointStub> {
    private AgentRegistryEndpointStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected AgentRegistryEndpointStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new AgentRegistryEndpointStub(channel, callOptions);
    }

    /**
     *
     *
     * <pre>
     * Gets an MCP server active within the localized dataplane of the AI
     * Application.
     * </pre>
     */
    public void getAiApplicationMcpServer(
        com.google.cloud.agentregistryendpoint.v1.GetAiApplicationMcpServerRequest request,
        io.grpc.stub.StreamObserver<com.google.cloud.agentregistry.v1.McpServer> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getGetAiApplicationMcpServerMethod(), getCallOptions()),
          request,
          responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Gets an endpoint active within the localized dataplane of the AI
     * Application.
     * </pre>
     */
    public void getAiApplicationEndpoint(
        com.google.cloud.agentregistryendpoint.v1.GetAiApplicationEndpointRequest request,
        io.grpc.stub.StreamObserver<com.google.cloud.agentregistry.v1.Endpoint> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getGetAiApplicationEndpointMethod(), getCallOptions()),
          request,
          responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Lists agents active within the localized dataplane of the AI Application.
     * </pre>
     */
    public void listAiApplicationAgents(
        com.google.cloud.agentregistryendpoint.v1.ListAiApplicationAgentsRequest request,
        io.grpc.stub.StreamObserver<
                com.google.cloud.agentregistryendpoint.v1.ListAiApplicationAgentsResponse>
            responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getListAiApplicationAgentsMethod(), getCallOptions()),
          request,
          responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Lists MCP servers active within the localized dataplane of the AI
     * Application.
     * </pre>
     */
    public void listAiApplicationMcpServers(
        com.google.cloud.agentregistryendpoint.v1.ListAiApplicationMcpServersRequest request,
        io.grpc.stub.StreamObserver<
                com.google.cloud.agentregistryendpoint.v1.ListAiApplicationMcpServersResponse>
            responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getListAiApplicationMcpServersMethod(), getCallOptions()),
          request,
          responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Lists endpoints active within the localized dataplane of the AI
     * Application.
     * </pre>
     */
    public void listAiApplicationEndpoints(
        com.google.cloud.agentregistryendpoint.v1.ListAiApplicationEndpointsRequest request,
        io.grpc.stub.StreamObserver<
                com.google.cloud.agentregistryendpoint.v1.ListAiApplicationEndpointsResponse>
            responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getListAiApplicationEndpointsMethod(), getCallOptions()),
          request,
          responseObserver);
    }
  }

  /**
   * A stub to allow clients to do synchronous rpc calls to service AgentRegistryEndpoint.
   *
   * <pre>
   * The localized dataplane API for Agent Registry.
   * This service provides access to the local catalog of agents and tools,
   * allowing agents at runtime to quickly and securely look up peer agents or
   * tools without querying the global control plane.
   * </pre>
   */
  public static final class AgentRegistryEndpointBlockingV2Stub
      extends io.grpc.stub.AbstractBlockingStub<AgentRegistryEndpointBlockingV2Stub> {
    private AgentRegistryEndpointBlockingV2Stub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected AgentRegistryEndpointBlockingV2Stub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new AgentRegistryEndpointBlockingV2Stub(channel, callOptions);
    }

    /**
     *
     *
     * <pre>
     * Gets an MCP server active within the localized dataplane of the AI
     * Application.
     * </pre>
     */
    public com.google.cloud.agentregistry.v1.McpServer getAiApplicationMcpServer(
        com.google.cloud.agentregistryendpoint.v1.GetAiApplicationMcpServerRequest request)
        throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getGetAiApplicationMcpServerMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Gets an endpoint active within the localized dataplane of the AI
     * Application.
     * </pre>
     */
    public com.google.cloud.agentregistry.v1.Endpoint getAiApplicationEndpoint(
        com.google.cloud.agentregistryendpoint.v1.GetAiApplicationEndpointRequest request)
        throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getGetAiApplicationEndpointMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Lists agents active within the localized dataplane of the AI Application.
     * </pre>
     */
    public com.google.cloud.agentregistryendpoint.v1.ListAiApplicationAgentsResponse
        listAiApplicationAgents(
            com.google.cloud.agentregistryendpoint.v1.ListAiApplicationAgentsRequest request)
            throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getListAiApplicationAgentsMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Lists MCP servers active within the localized dataplane of the AI
     * Application.
     * </pre>
     */
    public com.google.cloud.agentregistryendpoint.v1.ListAiApplicationMcpServersResponse
        listAiApplicationMcpServers(
            com.google.cloud.agentregistryendpoint.v1.ListAiApplicationMcpServersRequest request)
            throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getListAiApplicationMcpServersMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Lists endpoints active within the localized dataplane of the AI
     * Application.
     * </pre>
     */
    public com.google.cloud.agentregistryendpoint.v1.ListAiApplicationEndpointsResponse
        listAiApplicationEndpoints(
            com.google.cloud.agentregistryendpoint.v1.ListAiApplicationEndpointsRequest request)
            throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getListAiApplicationEndpointsMethod(), getCallOptions(), request);
    }
  }

  /**
   * A stub to allow clients to do limited synchronous rpc calls to service AgentRegistryEndpoint.
   *
   * <pre>
   * The localized dataplane API for Agent Registry.
   * This service provides access to the local catalog of agents and tools,
   * allowing agents at runtime to quickly and securely look up peer agents or
   * tools without querying the global control plane.
   * </pre>
   */
  public static final class AgentRegistryEndpointBlockingStub
      extends io.grpc.stub.AbstractBlockingStub<AgentRegistryEndpointBlockingStub> {
    private AgentRegistryEndpointBlockingStub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected AgentRegistryEndpointBlockingStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new AgentRegistryEndpointBlockingStub(channel, callOptions);
    }

    /**
     *
     *
     * <pre>
     * Gets an MCP server active within the localized dataplane of the AI
     * Application.
     * </pre>
     */
    public com.google.cloud.agentregistry.v1.McpServer getAiApplicationMcpServer(
        com.google.cloud.agentregistryendpoint.v1.GetAiApplicationMcpServerRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getGetAiApplicationMcpServerMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Gets an endpoint active within the localized dataplane of the AI
     * Application.
     * </pre>
     */
    public com.google.cloud.agentregistry.v1.Endpoint getAiApplicationEndpoint(
        com.google.cloud.agentregistryendpoint.v1.GetAiApplicationEndpointRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getGetAiApplicationEndpointMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Lists agents active within the localized dataplane of the AI Application.
     * </pre>
     */
    public com.google.cloud.agentregistryendpoint.v1.ListAiApplicationAgentsResponse
        listAiApplicationAgents(
            com.google.cloud.agentregistryendpoint.v1.ListAiApplicationAgentsRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getListAiApplicationAgentsMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Lists MCP servers active within the localized dataplane of the AI
     * Application.
     * </pre>
     */
    public com.google.cloud.agentregistryendpoint.v1.ListAiApplicationMcpServersResponse
        listAiApplicationMcpServers(
            com.google.cloud.agentregistryendpoint.v1.ListAiApplicationMcpServersRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getListAiApplicationMcpServersMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Lists endpoints active within the localized dataplane of the AI
     * Application.
     * </pre>
     */
    public com.google.cloud.agentregistryendpoint.v1.ListAiApplicationEndpointsResponse
        listAiApplicationEndpoints(
            com.google.cloud.agentregistryendpoint.v1.ListAiApplicationEndpointsRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getListAiApplicationEndpointsMethod(), getCallOptions(), request);
    }
  }

  /**
   * A stub to allow clients to do ListenableFuture-style rpc calls to service
   * AgentRegistryEndpoint.
   *
   * <pre>
   * The localized dataplane API for Agent Registry.
   * This service provides access to the local catalog of agents and tools,
   * allowing agents at runtime to quickly and securely look up peer agents or
   * tools without querying the global control plane.
   * </pre>
   */
  public static final class AgentRegistryEndpointFutureStub
      extends io.grpc.stub.AbstractFutureStub<AgentRegistryEndpointFutureStub> {
    private AgentRegistryEndpointFutureStub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected AgentRegistryEndpointFutureStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new AgentRegistryEndpointFutureStub(channel, callOptions);
    }

    /**
     *
     *
     * <pre>
     * Gets an MCP server active within the localized dataplane of the AI
     * Application.
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<
            com.google.cloud.agentregistry.v1.McpServer>
        getAiApplicationMcpServer(
            com.google.cloud.agentregistryendpoint.v1.GetAiApplicationMcpServerRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getGetAiApplicationMcpServerMethod(), getCallOptions()), request);
    }

    /**
     *
     *
     * <pre>
     * Gets an endpoint active within the localized dataplane of the AI
     * Application.
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<
            com.google.cloud.agentregistry.v1.Endpoint>
        getAiApplicationEndpoint(
            com.google.cloud.agentregistryendpoint.v1.GetAiApplicationEndpointRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getGetAiApplicationEndpointMethod(), getCallOptions()), request);
    }

    /**
     *
     *
     * <pre>
     * Lists agents active within the localized dataplane of the AI Application.
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<
            com.google.cloud.agentregistryendpoint.v1.ListAiApplicationAgentsResponse>
        listAiApplicationAgents(
            com.google.cloud.agentregistryendpoint.v1.ListAiApplicationAgentsRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getListAiApplicationAgentsMethod(), getCallOptions()), request);
    }

    /**
     *
     *
     * <pre>
     * Lists MCP servers active within the localized dataplane of the AI
     * Application.
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<
            com.google.cloud.agentregistryendpoint.v1.ListAiApplicationMcpServersResponse>
        listAiApplicationMcpServers(
            com.google.cloud.agentregistryendpoint.v1.ListAiApplicationMcpServersRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getListAiApplicationMcpServersMethod(), getCallOptions()), request);
    }

    /**
     *
     *
     * <pre>
     * Lists endpoints active within the localized dataplane of the AI
     * Application.
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<
            com.google.cloud.agentregistryendpoint.v1.ListAiApplicationEndpointsResponse>
        listAiApplicationEndpoints(
            com.google.cloud.agentregistryendpoint.v1.ListAiApplicationEndpointsRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getListAiApplicationEndpointsMethod(), getCallOptions()), request);
    }
  }

  private static final int METHODID_GET_AI_APPLICATION_MCP_SERVER = 0;
  private static final int METHODID_GET_AI_APPLICATION_ENDPOINT = 1;
  private static final int METHODID_LIST_AI_APPLICATION_AGENTS = 2;
  private static final int METHODID_LIST_AI_APPLICATION_MCP_SERVERS = 3;
  private static final int METHODID_LIST_AI_APPLICATION_ENDPOINTS = 4;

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
        case METHODID_GET_AI_APPLICATION_MCP_SERVER:
          serviceImpl.getAiApplicationMcpServer(
              (com.google.cloud.agentregistryendpoint.v1.GetAiApplicationMcpServerRequest) request,
              (io.grpc.stub.StreamObserver<com.google.cloud.agentregistry.v1.McpServer>)
                  responseObserver);
          break;
        case METHODID_GET_AI_APPLICATION_ENDPOINT:
          serviceImpl.getAiApplicationEndpoint(
              (com.google.cloud.agentregistryendpoint.v1.GetAiApplicationEndpointRequest) request,
              (io.grpc.stub.StreamObserver<com.google.cloud.agentregistry.v1.Endpoint>)
                  responseObserver);
          break;
        case METHODID_LIST_AI_APPLICATION_AGENTS:
          serviceImpl.listAiApplicationAgents(
              (com.google.cloud.agentregistryendpoint.v1.ListAiApplicationAgentsRequest) request,
              (io.grpc.stub.StreamObserver<
                      com.google.cloud.agentregistryendpoint.v1.ListAiApplicationAgentsResponse>)
                  responseObserver);
          break;
        case METHODID_LIST_AI_APPLICATION_MCP_SERVERS:
          serviceImpl.listAiApplicationMcpServers(
              (com.google.cloud.agentregistryendpoint.v1.ListAiApplicationMcpServersRequest)
                  request,
              (io.grpc.stub.StreamObserver<
                      com.google.cloud.agentregistryendpoint.v1
                          .ListAiApplicationMcpServersResponse>)
                  responseObserver);
          break;
        case METHODID_LIST_AI_APPLICATION_ENDPOINTS:
          serviceImpl.listAiApplicationEndpoints(
              (com.google.cloud.agentregistryendpoint.v1.ListAiApplicationEndpointsRequest) request,
              (io.grpc.stub.StreamObserver<
                      com.google.cloud.agentregistryendpoint.v1.ListAiApplicationEndpointsResponse>)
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
            getGetAiApplicationMcpServerMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.cloud.agentregistryendpoint.v1.GetAiApplicationMcpServerRequest,
                    com.google.cloud.agentregistry.v1.McpServer>(
                    service, METHODID_GET_AI_APPLICATION_MCP_SERVER)))
        .addMethod(
            getGetAiApplicationEndpointMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.cloud.agentregistryendpoint.v1.GetAiApplicationEndpointRequest,
                    com.google.cloud.agentregistry.v1.Endpoint>(
                    service, METHODID_GET_AI_APPLICATION_ENDPOINT)))
        .addMethod(
            getListAiApplicationAgentsMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.cloud.agentregistryendpoint.v1.ListAiApplicationAgentsRequest,
                    com.google.cloud.agentregistryendpoint.v1.ListAiApplicationAgentsResponse>(
                    service, METHODID_LIST_AI_APPLICATION_AGENTS)))
        .addMethod(
            getListAiApplicationMcpServersMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.cloud.agentregistryendpoint.v1.ListAiApplicationMcpServersRequest,
                    com.google.cloud.agentregistryendpoint.v1.ListAiApplicationMcpServersResponse>(
                    service, METHODID_LIST_AI_APPLICATION_MCP_SERVERS)))
        .addMethod(
            getListAiApplicationEndpointsMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.cloud.agentregistryendpoint.v1.ListAiApplicationEndpointsRequest,
                    com.google.cloud.agentregistryendpoint.v1.ListAiApplicationEndpointsResponse>(
                    service, METHODID_LIST_AI_APPLICATION_ENDPOINTS)))
        .build();
  }

  private abstract static class AgentRegistryEndpointBaseDescriptorSupplier
      implements io.grpc.protobuf.ProtoFileDescriptorSupplier,
          io.grpc.protobuf.ProtoServiceDescriptorSupplier {
    AgentRegistryEndpointBaseDescriptorSupplier() {}

    @java.lang.Override
    public com.google.protobuf.Descriptors.FileDescriptor getFileDescriptor() {
      return com.google.cloud.agentregistryendpoint.v1.AgentRegistryEndpointServiceProto
          .getDescriptor();
    }

    @java.lang.Override
    public com.google.protobuf.Descriptors.ServiceDescriptor getServiceDescriptor() {
      return getFileDescriptor().findServiceByName("AgentRegistryEndpoint");
    }
  }

  private static final class AgentRegistryEndpointFileDescriptorSupplier
      extends AgentRegistryEndpointBaseDescriptorSupplier {
    AgentRegistryEndpointFileDescriptorSupplier() {}
  }

  private static final class AgentRegistryEndpointMethodDescriptorSupplier
      extends AgentRegistryEndpointBaseDescriptorSupplier
      implements io.grpc.protobuf.ProtoMethodDescriptorSupplier {
    private final java.lang.String methodName;

    AgentRegistryEndpointMethodDescriptorSupplier(java.lang.String methodName) {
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
      synchronized (AgentRegistryEndpointGrpc.class) {
        result = serviceDescriptor;
        if (result == null) {
          serviceDescriptor =
              result =
                  io.grpc.ServiceDescriptor.newBuilder(SERVICE_NAME)
                      .setSchemaDescriptor(new AgentRegistryEndpointFileDescriptorSupplier())
                      .addMethod(getGetAiApplicationMcpServerMethod())
                      .addMethod(getGetAiApplicationEndpointMethod())
                      .addMethod(getListAiApplicationAgentsMethod())
                      .addMethod(getListAiApplicationMcpServersMethod())
                      .addMethod(getListAiApplicationEndpointsMethod())
                      .build();
        }
      }
    }
    return result;
  }
}

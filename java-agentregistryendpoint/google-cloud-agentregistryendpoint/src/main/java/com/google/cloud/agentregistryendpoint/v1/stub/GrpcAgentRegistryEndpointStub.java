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

package com.google.cloud.agentregistryendpoint.v1.stub;

import static com.google.cloud.agentregistryendpoint.v1.AgentRegistryEndpointClient.ListAiApplicationAgentsPagedResponse;
import static com.google.cloud.agentregistryendpoint.v1.AgentRegistryEndpointClient.ListAiApplicationEndpointsPagedResponse;
import static com.google.cloud.agentregistryendpoint.v1.AgentRegistryEndpointClient.ListAiApplicationMcpServersPagedResponse;

import com.google.api.gax.core.BackgroundResource;
import com.google.api.gax.core.BackgroundResourceAggregation;
import com.google.api.gax.grpc.GrpcCallSettings;
import com.google.api.gax.grpc.GrpcStubCallableFactory;
import com.google.api.gax.rpc.ClientContext;
import com.google.api.gax.rpc.RequestParamsBuilder;
import com.google.api.gax.rpc.UnaryCallable;
import com.google.cloud.agentregistry.v1.Endpoint;
import com.google.cloud.agentregistry.v1.McpServer;
import com.google.cloud.agentregistryendpoint.v1.GetAiApplicationEndpointRequest;
import com.google.cloud.agentregistryendpoint.v1.GetAiApplicationMcpServerRequest;
import com.google.cloud.agentregistryendpoint.v1.ListAiApplicationAgentsRequest;
import com.google.cloud.agentregistryendpoint.v1.ListAiApplicationAgentsResponse;
import com.google.cloud.agentregistryendpoint.v1.ListAiApplicationEndpointsRequest;
import com.google.cloud.agentregistryendpoint.v1.ListAiApplicationEndpointsResponse;
import com.google.cloud.agentregistryendpoint.v1.ListAiApplicationMcpServersRequest;
import com.google.cloud.agentregistryendpoint.v1.ListAiApplicationMcpServersResponse;
import com.google.longrunning.stub.GrpcOperationsStub;
import io.grpc.MethodDescriptor;
import io.grpc.protobuf.ProtoUtils;
import java.io.IOException;
import java.util.concurrent.TimeUnit;
import javax.annotation.Generated;
import org.jspecify.annotations.NullMarked;

// AUTO-GENERATED DOCUMENTATION AND CLASS.
/**
 * gRPC stub implementation for the AgentRegistryEndpoint service API.
 *
 * <p>This class is for advanced usage and reflects the underlying API directly.
 */
@NullMarked
@Generated("by gapic-generator-java")
public class GrpcAgentRegistryEndpointStub extends AgentRegistryEndpointStub {
  private static final MethodDescriptor<GetAiApplicationMcpServerRequest, McpServer>
      getAiApplicationMcpServerMethodDescriptor =
          MethodDescriptor.<GetAiApplicationMcpServerRequest, McpServer>newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(
                  "google.cloud.agentregistryendpoint.v1.AgentRegistryEndpoint/GetAiApplicationMcpServer")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(GetAiApplicationMcpServerRequest.getDefaultInstance()))
              .setResponseMarshaller(ProtoUtils.marshaller(McpServer.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<GetAiApplicationEndpointRequest, Endpoint>
      getAiApplicationEndpointMethodDescriptor =
          MethodDescriptor.<GetAiApplicationEndpointRequest, Endpoint>newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(
                  "google.cloud.agentregistryendpoint.v1.AgentRegistryEndpoint/GetAiApplicationEndpoint")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(GetAiApplicationEndpointRequest.getDefaultInstance()))
              .setResponseMarshaller(ProtoUtils.marshaller(Endpoint.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<
          ListAiApplicationAgentsRequest, ListAiApplicationAgentsResponse>
      listAiApplicationAgentsMethodDescriptor =
          MethodDescriptor
              .<ListAiApplicationAgentsRequest, ListAiApplicationAgentsResponse>newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(
                  "google.cloud.agentregistryendpoint.v1.AgentRegistryEndpoint/ListAiApplicationAgents")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(ListAiApplicationAgentsRequest.getDefaultInstance()))
              .setResponseMarshaller(
                  ProtoUtils.marshaller(ListAiApplicationAgentsResponse.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<
          ListAiApplicationMcpServersRequest, ListAiApplicationMcpServersResponse>
      listAiApplicationMcpServersMethodDescriptor =
          MethodDescriptor
              .<ListAiApplicationMcpServersRequest, ListAiApplicationMcpServersResponse>newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(
                  "google.cloud.agentregistryendpoint.v1.AgentRegistryEndpoint/ListAiApplicationMcpServers")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(ListAiApplicationMcpServersRequest.getDefaultInstance()))
              .setResponseMarshaller(
                  ProtoUtils.marshaller(ListAiApplicationMcpServersResponse.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<
          ListAiApplicationEndpointsRequest, ListAiApplicationEndpointsResponse>
      listAiApplicationEndpointsMethodDescriptor =
          MethodDescriptor
              .<ListAiApplicationEndpointsRequest, ListAiApplicationEndpointsResponse>newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(
                  "google.cloud.agentregistryendpoint.v1.AgentRegistryEndpoint/ListAiApplicationEndpoints")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(ListAiApplicationEndpointsRequest.getDefaultInstance()))
              .setResponseMarshaller(
                  ProtoUtils.marshaller(ListAiApplicationEndpointsResponse.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private final UnaryCallable<GetAiApplicationMcpServerRequest, McpServer>
      getAiApplicationMcpServerCallable;
  private final UnaryCallable<GetAiApplicationEndpointRequest, Endpoint>
      getAiApplicationEndpointCallable;
  private final UnaryCallable<ListAiApplicationAgentsRequest, ListAiApplicationAgentsResponse>
      listAiApplicationAgentsCallable;
  private final UnaryCallable<ListAiApplicationAgentsRequest, ListAiApplicationAgentsPagedResponse>
      listAiApplicationAgentsPagedCallable;
  private final UnaryCallable<
          ListAiApplicationMcpServersRequest, ListAiApplicationMcpServersResponse>
      listAiApplicationMcpServersCallable;
  private final UnaryCallable<
          ListAiApplicationMcpServersRequest, ListAiApplicationMcpServersPagedResponse>
      listAiApplicationMcpServersPagedCallable;
  private final UnaryCallable<ListAiApplicationEndpointsRequest, ListAiApplicationEndpointsResponse>
      listAiApplicationEndpointsCallable;
  private final UnaryCallable<
          ListAiApplicationEndpointsRequest, ListAiApplicationEndpointsPagedResponse>
      listAiApplicationEndpointsPagedCallable;

  private final BackgroundResource backgroundResources;
  private final GrpcOperationsStub operationsStub;
  private final GrpcStubCallableFactory callableFactory;

  public static final GrpcAgentRegistryEndpointStub create(
      AgentRegistryEndpointStubSettings settings) throws IOException {
    return new GrpcAgentRegistryEndpointStub(settings, ClientContext.create(settings));
  }

  public static final GrpcAgentRegistryEndpointStub create(ClientContext clientContext)
      throws IOException {
    return new GrpcAgentRegistryEndpointStub(
        AgentRegistryEndpointStubSettings.newBuilder().build(), clientContext);
  }

  public static final GrpcAgentRegistryEndpointStub create(
      ClientContext clientContext, GrpcStubCallableFactory callableFactory) throws IOException {
    return new GrpcAgentRegistryEndpointStub(
        AgentRegistryEndpointStubSettings.newBuilder().build(), clientContext, callableFactory);
  }

  /**
   * Constructs an instance of GrpcAgentRegistryEndpointStub, using the given settings. This is
   * protected so that it is easy to make a subclass, but otherwise, the static factory methods
   * should be preferred.
   */
  protected GrpcAgentRegistryEndpointStub(
      AgentRegistryEndpointStubSettings settings, ClientContext clientContext) throws IOException {
    this(settings, clientContext, new GrpcAgentRegistryEndpointCallableFactory());
  }

  /**
   * Constructs an instance of GrpcAgentRegistryEndpointStub, using the given settings. This is
   * protected so that it is easy to make a subclass, but otherwise, the static factory methods
   * should be preferred.
   */
  protected GrpcAgentRegistryEndpointStub(
      AgentRegistryEndpointStubSettings settings,
      ClientContext clientContext,
      GrpcStubCallableFactory callableFactory)
      throws IOException {
    this.callableFactory = callableFactory;
    this.operationsStub = GrpcOperationsStub.create(clientContext, callableFactory);

    GrpcCallSettings<GetAiApplicationMcpServerRequest, McpServer>
        getAiApplicationMcpServerTransportSettings =
            GrpcCallSettings.<GetAiApplicationMcpServerRequest, McpServer>newBuilder()
                .setMethodDescriptor(getAiApplicationMcpServerMethodDescriptor)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("name", String.valueOf(request.getName()));
                      return builder.build();
                    })
                .build();
    GrpcCallSettings<GetAiApplicationEndpointRequest, Endpoint>
        getAiApplicationEndpointTransportSettings =
            GrpcCallSettings.<GetAiApplicationEndpointRequest, Endpoint>newBuilder()
                .setMethodDescriptor(getAiApplicationEndpointMethodDescriptor)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("name", String.valueOf(request.getName()));
                      return builder.build();
                    })
                .build();
    GrpcCallSettings<ListAiApplicationAgentsRequest, ListAiApplicationAgentsResponse>
        listAiApplicationAgentsTransportSettings =
            GrpcCallSettings
                .<ListAiApplicationAgentsRequest, ListAiApplicationAgentsResponse>newBuilder()
                .setMethodDescriptor(listAiApplicationAgentsMethodDescriptor)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("parent", String.valueOf(request.getParent()));
                      return builder.build();
                    })
                .build();
    GrpcCallSettings<ListAiApplicationMcpServersRequest, ListAiApplicationMcpServersResponse>
        listAiApplicationMcpServersTransportSettings =
            GrpcCallSettings
                .<ListAiApplicationMcpServersRequest, ListAiApplicationMcpServersResponse>
                    newBuilder()
                .setMethodDescriptor(listAiApplicationMcpServersMethodDescriptor)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("parent", String.valueOf(request.getParent()));
                      return builder.build();
                    })
                .build();
    GrpcCallSettings<ListAiApplicationEndpointsRequest, ListAiApplicationEndpointsResponse>
        listAiApplicationEndpointsTransportSettings =
            GrpcCallSettings
                .<ListAiApplicationEndpointsRequest, ListAiApplicationEndpointsResponse>newBuilder()
                .setMethodDescriptor(listAiApplicationEndpointsMethodDescriptor)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("parent", String.valueOf(request.getParent()));
                      return builder.build();
                    })
                .build();

    this.getAiApplicationMcpServerCallable =
        callableFactory.createUnaryCallable(
            getAiApplicationMcpServerTransportSettings,
            settings.getAiApplicationMcpServerSettings(),
            clientContext);
    this.getAiApplicationEndpointCallable =
        callableFactory.createUnaryCallable(
            getAiApplicationEndpointTransportSettings,
            settings.getAiApplicationEndpointSettings(),
            clientContext);
    this.listAiApplicationAgentsCallable =
        callableFactory.createUnaryCallable(
            listAiApplicationAgentsTransportSettings,
            settings.listAiApplicationAgentsSettings(),
            clientContext);
    this.listAiApplicationAgentsPagedCallable =
        callableFactory.createPagedCallable(
            listAiApplicationAgentsTransportSettings,
            settings.listAiApplicationAgentsSettings(),
            clientContext);
    this.listAiApplicationMcpServersCallable =
        callableFactory.createUnaryCallable(
            listAiApplicationMcpServersTransportSettings,
            settings.listAiApplicationMcpServersSettings(),
            clientContext);
    this.listAiApplicationMcpServersPagedCallable =
        callableFactory.createPagedCallable(
            listAiApplicationMcpServersTransportSettings,
            settings.listAiApplicationMcpServersSettings(),
            clientContext);
    this.listAiApplicationEndpointsCallable =
        callableFactory.createUnaryCallable(
            listAiApplicationEndpointsTransportSettings,
            settings.listAiApplicationEndpointsSettings(),
            clientContext);
    this.listAiApplicationEndpointsPagedCallable =
        callableFactory.createPagedCallable(
            listAiApplicationEndpointsTransportSettings,
            settings.listAiApplicationEndpointsSettings(),
            clientContext);

    this.backgroundResources =
        new BackgroundResourceAggregation(clientContext.getBackgroundResources());
  }

  public GrpcOperationsStub getOperationsStub() {
    return operationsStub;
  }

  @Override
  public UnaryCallable<GetAiApplicationMcpServerRequest, McpServer>
      getAiApplicationMcpServerCallable() {
    return getAiApplicationMcpServerCallable;
  }

  @Override
  public UnaryCallable<GetAiApplicationEndpointRequest, Endpoint>
      getAiApplicationEndpointCallable() {
    return getAiApplicationEndpointCallable;
  }

  @Override
  public UnaryCallable<ListAiApplicationAgentsRequest, ListAiApplicationAgentsResponse>
      listAiApplicationAgentsCallable() {
    return listAiApplicationAgentsCallable;
  }

  @Override
  public UnaryCallable<ListAiApplicationAgentsRequest, ListAiApplicationAgentsPagedResponse>
      listAiApplicationAgentsPagedCallable() {
    return listAiApplicationAgentsPagedCallable;
  }

  @Override
  public UnaryCallable<ListAiApplicationMcpServersRequest, ListAiApplicationMcpServersResponse>
      listAiApplicationMcpServersCallable() {
    return listAiApplicationMcpServersCallable;
  }

  @Override
  public UnaryCallable<ListAiApplicationMcpServersRequest, ListAiApplicationMcpServersPagedResponse>
      listAiApplicationMcpServersPagedCallable() {
    return listAiApplicationMcpServersPagedCallable;
  }

  @Override
  public UnaryCallable<ListAiApplicationEndpointsRequest, ListAiApplicationEndpointsResponse>
      listAiApplicationEndpointsCallable() {
    return listAiApplicationEndpointsCallable;
  }

  @Override
  public UnaryCallable<ListAiApplicationEndpointsRequest, ListAiApplicationEndpointsPagedResponse>
      listAiApplicationEndpointsPagedCallable() {
    return listAiApplicationEndpointsPagedCallable;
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

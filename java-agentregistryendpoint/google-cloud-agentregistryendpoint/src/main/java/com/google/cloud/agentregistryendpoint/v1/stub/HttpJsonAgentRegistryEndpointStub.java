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
 * REST stub implementation for the AgentRegistryEndpoint service API.
 *
 * <p>This class is for advanced usage and reflects the underlying API directly.
 */
@NullMarked
@Generated("by gapic-generator-java")
public class HttpJsonAgentRegistryEndpointStub extends AgentRegistryEndpointStub {
  private static final TypeRegistry typeRegistry = TypeRegistry.newBuilder().build();

  private static final ApiMethodDescriptor<GetAiApplicationMcpServerRequest, McpServer>
      getAiApplicationMcpServerMethodDescriptor =
          ApiMethodDescriptor.<GetAiApplicationMcpServerRequest, McpServer>newBuilder()
              .setFullMethodName(
                  "google.cloud.agentregistryendpoint.v1.AgentRegistryEndpoint/GetAiApplicationMcpServer")
              .setHttpMethod("GET")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<GetAiApplicationMcpServerRequest>newBuilder()
                      .setPath(
                          "/v1/{name=projects/*/locations/*/aiApplications/*/mcpServers/*}",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<GetAiApplicationMcpServerRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "name", request.getName());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<GetAiApplicationMcpServerRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(request -> null)
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<McpServer>newBuilder()
                      .setDefaultInstance(McpServer.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<GetAiApplicationEndpointRequest, Endpoint>
      getAiApplicationEndpointMethodDescriptor =
          ApiMethodDescriptor.<GetAiApplicationEndpointRequest, Endpoint>newBuilder()
              .setFullMethodName(
                  "google.cloud.agentregistryendpoint.v1.AgentRegistryEndpoint/GetAiApplicationEndpoint")
              .setHttpMethod("GET")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<GetAiApplicationEndpointRequest>newBuilder()
                      .setPath(
                          "/v1/{name=projects/*/locations/*/aiApplications/*/endpoints/*}",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<GetAiApplicationEndpointRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "name", request.getName());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<GetAiApplicationEndpointRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(request -> null)
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<Endpoint>newBuilder()
                      .setDefaultInstance(Endpoint.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<
          ListAiApplicationAgentsRequest, ListAiApplicationAgentsResponse>
      listAiApplicationAgentsMethodDescriptor =
          ApiMethodDescriptor
              .<ListAiApplicationAgentsRequest, ListAiApplicationAgentsResponse>newBuilder()
              .setFullMethodName(
                  "google.cloud.agentregistryendpoint.v1.AgentRegistryEndpoint/ListAiApplicationAgents")
              .setHttpMethod("GET")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<ListAiApplicationAgentsRequest>newBuilder()
                      .setPath(
                          "/v1/{parent=projects/*/locations/*/aiApplications/*}/agents",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<ListAiApplicationAgentsRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "parent", request.getParent());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<ListAiApplicationAgentsRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "pageSize", request.getPageSize());
                            serializer.putQueryParam(fields, "pageToken", request.getPageToken());
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(request -> null)
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<ListAiApplicationAgentsResponse>newBuilder()
                      .setDefaultInstance(ListAiApplicationAgentsResponse.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<
          ListAiApplicationMcpServersRequest, ListAiApplicationMcpServersResponse>
      listAiApplicationMcpServersMethodDescriptor =
          ApiMethodDescriptor
              .<ListAiApplicationMcpServersRequest, ListAiApplicationMcpServersResponse>newBuilder()
              .setFullMethodName(
                  "google.cloud.agentregistryendpoint.v1.AgentRegistryEndpoint/ListAiApplicationMcpServers")
              .setHttpMethod("GET")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<ListAiApplicationMcpServersRequest>newBuilder()
                      .setPath(
                          "/v1/{parent=projects/*/locations/*/aiApplications/*}/mcpServers",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<ListAiApplicationMcpServersRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "parent", request.getParent());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<ListAiApplicationMcpServersRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "pageSize", request.getPageSize());
                            serializer.putQueryParam(fields, "pageToken", request.getPageToken());
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(request -> null)
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<ListAiApplicationMcpServersResponse>newBuilder()
                      .setDefaultInstance(ListAiApplicationMcpServersResponse.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<
          ListAiApplicationEndpointsRequest, ListAiApplicationEndpointsResponse>
      listAiApplicationEndpointsMethodDescriptor =
          ApiMethodDescriptor
              .<ListAiApplicationEndpointsRequest, ListAiApplicationEndpointsResponse>newBuilder()
              .setFullMethodName(
                  "google.cloud.agentregistryendpoint.v1.AgentRegistryEndpoint/ListAiApplicationEndpoints")
              .setHttpMethod("GET")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<ListAiApplicationEndpointsRequest>newBuilder()
                      .setPath(
                          "/v1/{parent=projects/*/locations/*/aiApplications/*}/endpoints",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<ListAiApplicationEndpointsRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "parent", request.getParent());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<ListAiApplicationEndpointsRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "pageSize", request.getPageSize());
                            serializer.putQueryParam(fields, "pageToken", request.getPageToken());
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(request -> null)
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<ListAiApplicationEndpointsResponse>newBuilder()
                      .setDefaultInstance(ListAiApplicationEndpointsResponse.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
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
  private final HttpJsonStubCallableFactory callableFactory;

  public static final HttpJsonAgentRegistryEndpointStub create(
      AgentRegistryEndpointStubSettings settings) throws IOException {
    return new HttpJsonAgentRegistryEndpointStub(settings, ClientContext.create(settings));
  }

  public static final HttpJsonAgentRegistryEndpointStub create(ClientContext clientContext)
      throws IOException {
    return new HttpJsonAgentRegistryEndpointStub(
        AgentRegistryEndpointStubSettings.newHttpJsonBuilder().build(), clientContext);
  }

  public static final HttpJsonAgentRegistryEndpointStub create(
      ClientContext clientContext, HttpJsonStubCallableFactory callableFactory) throws IOException {
    return new HttpJsonAgentRegistryEndpointStub(
        AgentRegistryEndpointStubSettings.newHttpJsonBuilder().build(),
        clientContext,
        callableFactory);
  }

  /**
   * Constructs an instance of HttpJsonAgentRegistryEndpointStub, using the given settings. This is
   * protected so that it is easy to make a subclass, but otherwise, the static factory methods
   * should be preferred.
   */
  protected HttpJsonAgentRegistryEndpointStub(
      AgentRegistryEndpointStubSettings settings, ClientContext clientContext) throws IOException {
    this(settings, clientContext, new HttpJsonAgentRegistryEndpointCallableFactory());
  }

  /**
   * Constructs an instance of HttpJsonAgentRegistryEndpointStub, using the given settings. This is
   * protected so that it is easy to make a subclass, but otherwise, the static factory methods
   * should be preferred.
   */
  protected HttpJsonAgentRegistryEndpointStub(
      AgentRegistryEndpointStubSettings settings,
      ClientContext clientContext,
      HttpJsonStubCallableFactory callableFactory)
      throws IOException {
    this.callableFactory = callableFactory;

    HttpJsonCallSettings<GetAiApplicationMcpServerRequest, McpServer>
        getAiApplicationMcpServerTransportSettings =
            HttpJsonCallSettings.<GetAiApplicationMcpServerRequest, McpServer>newBuilder()
                .setMethodDescriptor(getAiApplicationMcpServerMethodDescriptor)
                .setTypeRegistry(typeRegistry)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("name", String.valueOf(request.getName()));
                      return builder.build();
                    })
                .build();
    HttpJsonCallSettings<GetAiApplicationEndpointRequest, Endpoint>
        getAiApplicationEndpointTransportSettings =
            HttpJsonCallSettings.<GetAiApplicationEndpointRequest, Endpoint>newBuilder()
                .setMethodDescriptor(getAiApplicationEndpointMethodDescriptor)
                .setTypeRegistry(typeRegistry)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("name", String.valueOf(request.getName()));
                      return builder.build();
                    })
                .build();
    HttpJsonCallSettings<ListAiApplicationAgentsRequest, ListAiApplicationAgentsResponse>
        listAiApplicationAgentsTransportSettings =
            HttpJsonCallSettings
                .<ListAiApplicationAgentsRequest, ListAiApplicationAgentsResponse>newBuilder()
                .setMethodDescriptor(listAiApplicationAgentsMethodDescriptor)
                .setTypeRegistry(typeRegistry)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("parent", String.valueOf(request.getParent()));
                      return builder.build();
                    })
                .build();
    HttpJsonCallSettings<ListAiApplicationMcpServersRequest, ListAiApplicationMcpServersResponse>
        listAiApplicationMcpServersTransportSettings =
            HttpJsonCallSettings
                .<ListAiApplicationMcpServersRequest, ListAiApplicationMcpServersResponse>
                    newBuilder()
                .setMethodDescriptor(listAiApplicationMcpServersMethodDescriptor)
                .setTypeRegistry(typeRegistry)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("parent", String.valueOf(request.getParent()));
                      return builder.build();
                    })
                .build();
    HttpJsonCallSettings<ListAiApplicationEndpointsRequest, ListAiApplicationEndpointsResponse>
        listAiApplicationEndpointsTransportSettings =
            HttpJsonCallSettings
                .<ListAiApplicationEndpointsRequest, ListAiApplicationEndpointsResponse>newBuilder()
                .setMethodDescriptor(listAiApplicationEndpointsMethodDescriptor)
                .setTypeRegistry(typeRegistry)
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

  @InternalApi
  public static List<ApiMethodDescriptor> getMethodDescriptors() {
    List<ApiMethodDescriptor> methodDescriptors = new ArrayList<>();
    methodDescriptors.add(getAiApplicationMcpServerMethodDescriptor);
    methodDescriptors.add(getAiApplicationEndpointMethodDescriptor);
    methodDescriptors.add(listAiApplicationAgentsMethodDescriptor);
    methodDescriptors.add(listAiApplicationMcpServersMethodDescriptor);
    methodDescriptors.add(listAiApplicationEndpointsMethodDescriptor);
    return methodDescriptors;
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

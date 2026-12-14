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

package com.google.cloud.universalledger.v1.stub;

import static com.google.cloud.universalledger.v1.UniversalLedgerClient.ListEndpointsPagedResponse;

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
import com.google.cloud.universalledger.v1.Endpoint;
import com.google.cloud.universalledger.v1.GetEndpointRequest;
import com.google.cloud.universalledger.v1.ListEndpointsRequest;
import com.google.cloud.universalledger.v1.ListEndpointsResponse;
import com.google.cloud.universalledger.v1.QueryAccountRequest;
import com.google.cloud.universalledger.v1.QueryAccountResponse;
import com.google.cloud.universalledger.v1.QueryDataRequest;
import com.google.cloud.universalledger.v1.QueryDataResponse;
import com.google.cloud.universalledger.v1.QueryTransactionStateRequest;
import com.google.cloud.universalledger.v1.QueryTransactionStateResponse;
import com.google.cloud.universalledger.v1.SubmitOperationalTransactionRequest;
import com.google.cloud.universalledger.v1.SubmitOperationalTransactionResponse;
import com.google.cloud.universalledger.v1.SubmitTransactionRequest;
import com.google.cloud.universalledger.v1.SubmitTransactionResponse;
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
 * REST stub implementation for the UniversalLedger service API.
 *
 * <p>This class is for advanced usage and reflects the underlying API directly.
 */
@NullMarked
@Generated("by gapic-generator-java")
public class HttpJsonUniversalLedgerStub extends UniversalLedgerStub {
  private static final TypeRegistry typeRegistry = TypeRegistry.newBuilder().build();

  private static final ApiMethodDescriptor<SubmitTransactionRequest, SubmitTransactionResponse>
      submitTransactionMethodDescriptor =
          ApiMethodDescriptor.<SubmitTransactionRequest, SubmitTransactionResponse>newBuilder()
              .setFullMethodName(
                  "google.cloud.universalledger.v1.UniversalLedger/SubmitTransaction")
              .setHttpMethod("POST")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<SubmitTransactionRequest>newBuilder()
                      .setPath(
                          "/v1/{endpoint=projects/*/locations/*/endpoints/*}:submitTransaction",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<SubmitTransactionRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "endpoint", request.getEndpoint());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<SubmitTransactionRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(
                          request ->
                              ProtoRestSerializer.create()
                                  .toBody("*", request.toBuilder().clearEndpoint().build(), true))
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<SubmitTransactionResponse>newBuilder()
                      .setDefaultInstance(SubmitTransactionResponse.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<ListEndpointsRequest, ListEndpointsResponse>
      listEndpointsMethodDescriptor =
          ApiMethodDescriptor.<ListEndpointsRequest, ListEndpointsResponse>newBuilder()
              .setFullMethodName("google.cloud.universalledger.v1.UniversalLedger/ListEndpoints")
              .setHttpMethod("GET")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<ListEndpointsRequest>newBuilder()
                      .setPath(
                          "/v1/{parent=projects/*/locations/*}/endpoints",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<ListEndpointsRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "parent", request.getParent());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<ListEndpointsRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "pageSize", request.getPageSize());
                            serializer.putQueryParam(fields, "pageToken", request.getPageToken());
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(request -> null)
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<ListEndpointsResponse>newBuilder()
                      .setDefaultInstance(ListEndpointsResponse.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<GetEndpointRequest, Endpoint>
      getEndpointMethodDescriptor =
          ApiMethodDescriptor.<GetEndpointRequest, Endpoint>newBuilder()
              .setFullMethodName("google.cloud.universalledger.v1.UniversalLedger/GetEndpoint")
              .setHttpMethod("GET")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<GetEndpointRequest>newBuilder()
                      .setPath(
                          "/v1/{name=projects/*/locations/*/endpoints/*}",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<GetEndpointRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "name", request.getName());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<GetEndpointRequest> serializer =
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
          SubmitOperationalTransactionRequest, SubmitOperationalTransactionResponse>
      submitOperationalTransactionMethodDescriptor =
          ApiMethodDescriptor
              .<SubmitOperationalTransactionRequest, SubmitOperationalTransactionResponse>
                  newBuilder()
              .setFullMethodName(
                  "google.cloud.universalledger.v1.UniversalLedger/SubmitOperationalTransaction")
              .setHttpMethod("POST")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<SubmitOperationalTransactionRequest>newBuilder()
                      .setPath(
                          "/v1/{endpoint=projects/*/locations/*/endpoints/*}:submitOperationalTransaction",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<SubmitOperationalTransactionRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "endpoint", request.getEndpoint());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<SubmitOperationalTransactionRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(
                          request ->
                              ProtoRestSerializer.create()
                                  .toBody("*", request.toBuilder().clearEndpoint().build(), true))
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<SubmitOperationalTransactionResponse>newBuilder()
                      .setDefaultInstance(SubmitOperationalTransactionResponse.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<
          QueryTransactionStateRequest, QueryTransactionStateResponse>
      queryTransactionStateMethodDescriptor =
          ApiMethodDescriptor
              .<QueryTransactionStateRequest, QueryTransactionStateResponse>newBuilder()
              .setFullMethodName(
                  "google.cloud.universalledger.v1.UniversalLedger/QueryTransactionState")
              .setHttpMethod("GET")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<QueryTransactionStateRequest>newBuilder()
                      .setPath(
                          "/v1/{endpoint=projects/*/locations/*/endpoints/*}:queryTransactionState",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<QueryTransactionStateRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "endpoint", request.getEndpoint());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<QueryTransactionStateRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putQueryParam(
                                fields, "transactionDigestHex", request.getTransactionDigestHex());
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(request -> null)
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<QueryTransactionStateResponse>newBuilder()
                      .setDefaultInstance(QueryTransactionStateResponse.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<QueryAccountRequest, QueryAccountResponse>
      queryAccountMethodDescriptor =
          ApiMethodDescriptor.<QueryAccountRequest, QueryAccountResponse>newBuilder()
              .setFullMethodName("google.cloud.universalledger.v1.UniversalLedger/QueryAccount")
              .setHttpMethod("GET")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<QueryAccountRequest>newBuilder()
                      .setPath(
                          "/v1/{endpoint=projects/*/locations/*/endpoints/*}:queryAccount",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<QueryAccountRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "endpoint", request.getEndpoint());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<QueryAccountRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "accountId", request.getAccountId());
                            serializer.putQueryParam(fields, "roundId", request.getRoundId());
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(request -> null)
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<QueryAccountResponse>newBuilder()
                      .setDefaultInstance(QueryAccountResponse.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<QueryDataRequest, QueryDataResponse>
      queryDataMethodDescriptor =
          ApiMethodDescriptor.<QueryDataRequest, QueryDataResponse>newBuilder()
              .setFullMethodName("google.cloud.universalledger.v1.UniversalLedger/QueryData")
              .setHttpMethod("POST")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<QueryDataRequest>newBuilder()
                      .setPath(
                          "/v1/{endpoint=projects/*/locations/*/endpoints/*}:queryData",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<QueryDataRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "endpoint", request.getEndpoint());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<QueryDataRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(
                          request ->
                              ProtoRestSerializer.create()
                                  .toBody("*", request.toBuilder().clearEndpoint().build(), true))
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<QueryDataResponse>newBuilder()
                      .setDefaultInstance(QueryDataResponse.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private final UnaryCallable<SubmitTransactionRequest, SubmitTransactionResponse>
      submitTransactionCallable;
  private final UnaryCallable<ListEndpointsRequest, ListEndpointsResponse> listEndpointsCallable;
  private final UnaryCallable<ListEndpointsRequest, ListEndpointsPagedResponse>
      listEndpointsPagedCallable;
  private final UnaryCallable<GetEndpointRequest, Endpoint> getEndpointCallable;
  private final UnaryCallable<
          SubmitOperationalTransactionRequest, SubmitOperationalTransactionResponse>
      submitOperationalTransactionCallable;
  private final UnaryCallable<QueryTransactionStateRequest, QueryTransactionStateResponse>
      queryTransactionStateCallable;
  private final UnaryCallable<QueryAccountRequest, QueryAccountResponse> queryAccountCallable;
  private final UnaryCallable<QueryDataRequest, QueryDataResponse> queryDataCallable;

  private final BackgroundResource backgroundResources;
  private final HttpJsonStubCallableFactory callableFactory;

  public static final HttpJsonUniversalLedgerStub create(UniversalLedgerStubSettings settings)
      throws IOException {
    return new HttpJsonUniversalLedgerStub(settings, ClientContext.create(settings));
  }

  public static final HttpJsonUniversalLedgerStub create(ClientContext clientContext)
      throws IOException {
    return new HttpJsonUniversalLedgerStub(
        UniversalLedgerStubSettings.newHttpJsonBuilder().build(), clientContext);
  }

  public static final HttpJsonUniversalLedgerStub create(
      ClientContext clientContext, HttpJsonStubCallableFactory callableFactory) throws IOException {
    return new HttpJsonUniversalLedgerStub(
        UniversalLedgerStubSettings.newHttpJsonBuilder().build(), clientContext, callableFactory);
  }

  /**
   * Constructs an instance of HttpJsonUniversalLedgerStub, using the given settings. This is
   * protected so that it is easy to make a subclass, but otherwise, the static factory methods
   * should be preferred.
   */
  protected HttpJsonUniversalLedgerStub(
      UniversalLedgerStubSettings settings, ClientContext clientContext) throws IOException {
    this(settings, clientContext, new HttpJsonUniversalLedgerCallableFactory());
  }

  /**
   * Constructs an instance of HttpJsonUniversalLedgerStub, using the given settings. This is
   * protected so that it is easy to make a subclass, but otherwise, the static factory methods
   * should be preferred.
   */
  protected HttpJsonUniversalLedgerStub(
      UniversalLedgerStubSettings settings,
      ClientContext clientContext,
      HttpJsonStubCallableFactory callableFactory)
      throws IOException {
    this.callableFactory = callableFactory;

    HttpJsonCallSettings<SubmitTransactionRequest, SubmitTransactionResponse>
        submitTransactionTransportSettings =
            HttpJsonCallSettings.<SubmitTransactionRequest, SubmitTransactionResponse>newBuilder()
                .setMethodDescriptor(submitTransactionMethodDescriptor)
                .setTypeRegistry(typeRegistry)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("endpoint", String.valueOf(request.getEndpoint()));
                      return builder.build();
                    })
                .build();
    HttpJsonCallSettings<ListEndpointsRequest, ListEndpointsResponse>
        listEndpointsTransportSettings =
            HttpJsonCallSettings.<ListEndpointsRequest, ListEndpointsResponse>newBuilder()
                .setMethodDescriptor(listEndpointsMethodDescriptor)
                .setTypeRegistry(typeRegistry)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("parent", String.valueOf(request.getParent()));
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getParent())
                .build();
    HttpJsonCallSettings<GetEndpointRequest, Endpoint> getEndpointTransportSettings =
        HttpJsonCallSettings.<GetEndpointRequest, Endpoint>newBuilder()
            .setMethodDescriptor(getEndpointMethodDescriptor)
            .setTypeRegistry(typeRegistry)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  builder.add("name", String.valueOf(request.getName()));
                  return builder.build();
                })
            .setResourceNameExtractor(request -> request.getName())
            .build();
    HttpJsonCallSettings<SubmitOperationalTransactionRequest, SubmitOperationalTransactionResponse>
        submitOperationalTransactionTransportSettings =
            HttpJsonCallSettings
                .<SubmitOperationalTransactionRequest, SubmitOperationalTransactionResponse>
                    newBuilder()
                .setMethodDescriptor(submitOperationalTransactionMethodDescriptor)
                .setTypeRegistry(typeRegistry)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("endpoint", String.valueOf(request.getEndpoint()));
                      return builder.build();
                    })
                .build();
    HttpJsonCallSettings<QueryTransactionStateRequest, QueryTransactionStateResponse>
        queryTransactionStateTransportSettings =
            HttpJsonCallSettings
                .<QueryTransactionStateRequest, QueryTransactionStateResponse>newBuilder()
                .setMethodDescriptor(queryTransactionStateMethodDescriptor)
                .setTypeRegistry(typeRegistry)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("endpoint", String.valueOf(request.getEndpoint()));
                      return builder.build();
                    })
                .build();
    HttpJsonCallSettings<QueryAccountRequest, QueryAccountResponse> queryAccountTransportSettings =
        HttpJsonCallSettings.<QueryAccountRequest, QueryAccountResponse>newBuilder()
            .setMethodDescriptor(queryAccountMethodDescriptor)
            .setTypeRegistry(typeRegistry)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  builder.add("endpoint", String.valueOf(request.getEndpoint()));
                  return builder.build();
                })
            .build();
    HttpJsonCallSettings<QueryDataRequest, QueryDataResponse> queryDataTransportSettings =
        HttpJsonCallSettings.<QueryDataRequest, QueryDataResponse>newBuilder()
            .setMethodDescriptor(queryDataMethodDescriptor)
            .setTypeRegistry(typeRegistry)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  builder.add("endpoint", String.valueOf(request.getEndpoint()));
                  return builder.build();
                })
            .build();

    this.submitTransactionCallable =
        callableFactory.createUnaryCallable(
            submitTransactionTransportSettings,
            settings.submitTransactionSettings(),
            clientContext);
    this.listEndpointsCallable =
        callableFactory.createUnaryCallable(
            listEndpointsTransportSettings, settings.listEndpointsSettings(), clientContext);
    this.listEndpointsPagedCallable =
        callableFactory.createPagedCallable(
            listEndpointsTransportSettings, settings.listEndpointsSettings(), clientContext);
    this.getEndpointCallable =
        callableFactory.createUnaryCallable(
            getEndpointTransportSettings, settings.getEndpointSettings(), clientContext);
    this.submitOperationalTransactionCallable =
        callableFactory.createUnaryCallable(
            submitOperationalTransactionTransportSettings,
            settings.submitOperationalTransactionSettings(),
            clientContext);
    this.queryTransactionStateCallable =
        callableFactory.createUnaryCallable(
            queryTransactionStateTransportSettings,
            settings.queryTransactionStateSettings(),
            clientContext);
    this.queryAccountCallable =
        callableFactory.createUnaryCallable(
            queryAccountTransportSettings, settings.queryAccountSettings(), clientContext);
    this.queryDataCallable =
        callableFactory.createUnaryCallable(
            queryDataTransportSettings, settings.queryDataSettings(), clientContext);

    this.backgroundResources =
        new BackgroundResourceAggregation(clientContext.getBackgroundResources());
  }

  @InternalApi
  public static List<ApiMethodDescriptor> getMethodDescriptors() {
    List<ApiMethodDescriptor> methodDescriptors = new ArrayList<>();
    methodDescriptors.add(submitTransactionMethodDescriptor);
    methodDescriptors.add(listEndpointsMethodDescriptor);
    methodDescriptors.add(getEndpointMethodDescriptor);
    methodDescriptors.add(submitOperationalTransactionMethodDescriptor);
    methodDescriptors.add(queryTransactionStateMethodDescriptor);
    methodDescriptors.add(queryAccountMethodDescriptor);
    methodDescriptors.add(queryDataMethodDescriptor);
    return methodDescriptors;
  }

  @Override
  public UnaryCallable<SubmitTransactionRequest, SubmitTransactionResponse>
      submitTransactionCallable() {
    return submitTransactionCallable;
  }

  @Override
  public UnaryCallable<ListEndpointsRequest, ListEndpointsResponse> listEndpointsCallable() {
    return listEndpointsCallable;
  }

  @Override
  public UnaryCallable<ListEndpointsRequest, ListEndpointsPagedResponse>
      listEndpointsPagedCallable() {
    return listEndpointsPagedCallable;
  }

  @Override
  public UnaryCallable<GetEndpointRequest, Endpoint> getEndpointCallable() {
    return getEndpointCallable;
  }

  @Override
  public UnaryCallable<SubmitOperationalTransactionRequest, SubmitOperationalTransactionResponse>
      submitOperationalTransactionCallable() {
    return submitOperationalTransactionCallable;
  }

  @Override
  public UnaryCallable<QueryTransactionStateRequest, QueryTransactionStateResponse>
      queryTransactionStateCallable() {
    return queryTransactionStateCallable;
  }

  @Override
  public UnaryCallable<QueryAccountRequest, QueryAccountResponse> queryAccountCallable() {
    return queryAccountCallable;
  }

  @Override
  public UnaryCallable<QueryDataRequest, QueryDataResponse> queryDataCallable() {
    return queryDataCallable;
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

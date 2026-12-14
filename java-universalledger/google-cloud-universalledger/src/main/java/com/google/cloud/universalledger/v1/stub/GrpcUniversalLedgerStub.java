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

import com.google.api.gax.core.BackgroundResource;
import com.google.api.gax.core.BackgroundResourceAggregation;
import com.google.api.gax.grpc.GrpcCallSettings;
import com.google.api.gax.grpc.GrpcStubCallableFactory;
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
import com.google.longrunning.stub.GrpcOperationsStub;
import io.grpc.MethodDescriptor;
import io.grpc.protobuf.ProtoUtils;
import java.io.IOException;
import java.util.concurrent.TimeUnit;
import javax.annotation.Generated;
import org.jspecify.annotations.NullMarked;

// AUTO-GENERATED DOCUMENTATION AND CLASS.
/**
 * gRPC stub implementation for the UniversalLedger service API.
 *
 * <p>This class is for advanced usage and reflects the underlying API directly.
 */
@NullMarked
@Generated("by gapic-generator-java")
public class GrpcUniversalLedgerStub extends UniversalLedgerStub {
  private static final MethodDescriptor<SubmitTransactionRequest, SubmitTransactionResponse>
      submitTransactionMethodDescriptor =
          MethodDescriptor.<SubmitTransactionRequest, SubmitTransactionResponse>newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(
                  "google.cloud.universalledger.v1.UniversalLedger/SubmitTransaction")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(SubmitTransactionRequest.getDefaultInstance()))
              .setResponseMarshaller(
                  ProtoUtils.marshaller(SubmitTransactionResponse.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<ListEndpointsRequest, ListEndpointsResponse>
      listEndpointsMethodDescriptor =
          MethodDescriptor.<ListEndpointsRequest, ListEndpointsResponse>newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName("google.cloud.universalledger.v1.UniversalLedger/ListEndpoints")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(ListEndpointsRequest.getDefaultInstance()))
              .setResponseMarshaller(
                  ProtoUtils.marshaller(ListEndpointsResponse.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<GetEndpointRequest, Endpoint> getEndpointMethodDescriptor =
      MethodDescriptor.<GetEndpointRequest, Endpoint>newBuilder()
          .setType(MethodDescriptor.MethodType.UNARY)
          .setFullMethodName("google.cloud.universalledger.v1.UniversalLedger/GetEndpoint")
          .setRequestMarshaller(ProtoUtils.marshaller(GetEndpointRequest.getDefaultInstance()))
          .setResponseMarshaller(ProtoUtils.marshaller(Endpoint.getDefaultInstance()))
          .setSampledToLocalTracing(true)
          .build();

  private static final MethodDescriptor<
          SubmitOperationalTransactionRequest, SubmitOperationalTransactionResponse>
      submitOperationalTransactionMethodDescriptor =
          MethodDescriptor
              .<SubmitOperationalTransactionRequest, SubmitOperationalTransactionResponse>
                  newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(
                  "google.cloud.universalledger.v1.UniversalLedger/SubmitOperationalTransaction")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(SubmitOperationalTransactionRequest.getDefaultInstance()))
              .setResponseMarshaller(
                  ProtoUtils.marshaller(SubmitOperationalTransactionResponse.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<QueryTransactionStateRequest, QueryTransactionStateResponse>
      queryTransactionStateMethodDescriptor =
          MethodDescriptor.<QueryTransactionStateRequest, QueryTransactionStateResponse>newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(
                  "google.cloud.universalledger.v1.UniversalLedger/QueryTransactionState")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(QueryTransactionStateRequest.getDefaultInstance()))
              .setResponseMarshaller(
                  ProtoUtils.marshaller(QueryTransactionStateResponse.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<QueryAccountRequest, QueryAccountResponse>
      queryAccountMethodDescriptor =
          MethodDescriptor.<QueryAccountRequest, QueryAccountResponse>newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName("google.cloud.universalledger.v1.UniversalLedger/QueryAccount")
              .setRequestMarshaller(ProtoUtils.marshaller(QueryAccountRequest.getDefaultInstance()))
              .setResponseMarshaller(
                  ProtoUtils.marshaller(QueryAccountResponse.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<QueryDataRequest, QueryDataResponse>
      queryDataMethodDescriptor =
          MethodDescriptor.<QueryDataRequest, QueryDataResponse>newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName("google.cloud.universalledger.v1.UniversalLedger/QueryData")
              .setRequestMarshaller(ProtoUtils.marshaller(QueryDataRequest.getDefaultInstance()))
              .setResponseMarshaller(ProtoUtils.marshaller(QueryDataResponse.getDefaultInstance()))
              .setSampledToLocalTracing(true)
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
  private final GrpcOperationsStub operationsStub;
  private final GrpcStubCallableFactory callableFactory;

  public static final GrpcUniversalLedgerStub create(UniversalLedgerStubSettings settings)
      throws IOException {
    return new GrpcUniversalLedgerStub(settings, ClientContext.create(settings));
  }

  public static final GrpcUniversalLedgerStub create(ClientContext clientContext)
      throws IOException {
    return new GrpcUniversalLedgerStub(
        UniversalLedgerStubSettings.newBuilder().build(), clientContext);
  }

  public static final GrpcUniversalLedgerStub create(
      ClientContext clientContext, GrpcStubCallableFactory callableFactory) throws IOException {
    return new GrpcUniversalLedgerStub(
        UniversalLedgerStubSettings.newBuilder().build(), clientContext, callableFactory);
  }

  /**
   * Constructs an instance of GrpcUniversalLedgerStub, using the given settings. This is protected
   * so that it is easy to make a subclass, but otherwise, the static factory methods should be
   * preferred.
   */
  protected GrpcUniversalLedgerStub(
      UniversalLedgerStubSettings settings, ClientContext clientContext) throws IOException {
    this(settings, clientContext, new GrpcUniversalLedgerCallableFactory());
  }

  /**
   * Constructs an instance of GrpcUniversalLedgerStub, using the given settings. This is protected
   * so that it is easy to make a subclass, but otherwise, the static factory methods should be
   * preferred.
   */
  protected GrpcUniversalLedgerStub(
      UniversalLedgerStubSettings settings,
      ClientContext clientContext,
      GrpcStubCallableFactory callableFactory)
      throws IOException {
    this.callableFactory = callableFactory;
    this.operationsStub = GrpcOperationsStub.create(clientContext, callableFactory);

    GrpcCallSettings<SubmitTransactionRequest, SubmitTransactionResponse>
        submitTransactionTransportSettings =
            GrpcCallSettings.<SubmitTransactionRequest, SubmitTransactionResponse>newBuilder()
                .setMethodDescriptor(submitTransactionMethodDescriptor)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("endpoint", String.valueOf(request.getEndpoint()));
                      return builder.build();
                    })
                .build();
    GrpcCallSettings<ListEndpointsRequest, ListEndpointsResponse> listEndpointsTransportSettings =
        GrpcCallSettings.<ListEndpointsRequest, ListEndpointsResponse>newBuilder()
            .setMethodDescriptor(listEndpointsMethodDescriptor)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  builder.add("parent", String.valueOf(request.getParent()));
                  return builder.build();
                })
            .setResourceNameExtractor(request -> request.getParent())
            .build();
    GrpcCallSettings<GetEndpointRequest, Endpoint> getEndpointTransportSettings =
        GrpcCallSettings.<GetEndpointRequest, Endpoint>newBuilder()
            .setMethodDescriptor(getEndpointMethodDescriptor)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  builder.add("name", String.valueOf(request.getName()));
                  return builder.build();
                })
            .setResourceNameExtractor(request -> request.getName())
            .build();
    GrpcCallSettings<SubmitOperationalTransactionRequest, SubmitOperationalTransactionResponse>
        submitOperationalTransactionTransportSettings =
            GrpcCallSettings
                .<SubmitOperationalTransactionRequest, SubmitOperationalTransactionResponse>
                    newBuilder()
                .setMethodDescriptor(submitOperationalTransactionMethodDescriptor)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("endpoint", String.valueOf(request.getEndpoint()));
                      return builder.build();
                    })
                .build();
    GrpcCallSettings<QueryTransactionStateRequest, QueryTransactionStateResponse>
        queryTransactionStateTransportSettings =
            GrpcCallSettings
                .<QueryTransactionStateRequest, QueryTransactionStateResponse>newBuilder()
                .setMethodDescriptor(queryTransactionStateMethodDescriptor)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("endpoint", String.valueOf(request.getEndpoint()));
                      return builder.build();
                    })
                .build();
    GrpcCallSettings<QueryAccountRequest, QueryAccountResponse> queryAccountTransportSettings =
        GrpcCallSettings.<QueryAccountRequest, QueryAccountResponse>newBuilder()
            .setMethodDescriptor(queryAccountMethodDescriptor)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  builder.add("endpoint", String.valueOf(request.getEndpoint()));
                  return builder.build();
                })
            .build();
    GrpcCallSettings<QueryDataRequest, QueryDataResponse> queryDataTransportSettings =
        GrpcCallSettings.<QueryDataRequest, QueryDataResponse>newBuilder()
            .setMethodDescriptor(queryDataMethodDescriptor)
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

  public GrpcOperationsStub getOperationsStub() {
    return operationsStub;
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

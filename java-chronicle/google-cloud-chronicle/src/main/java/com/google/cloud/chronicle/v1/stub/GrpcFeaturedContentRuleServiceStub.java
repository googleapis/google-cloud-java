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

package com.google.cloud.chronicle.v1.stub;

import static com.google.cloud.chronicle.v1.FeaturedContentRuleServiceClient.ListFeaturedContentRulesPagedResponse;

import com.google.api.gax.core.BackgroundResource;
import com.google.api.gax.core.BackgroundResourceAggregation;
import com.google.api.gax.grpc.GrpcCallSettings;
import com.google.api.gax.grpc.GrpcStubCallableFactory;
import com.google.api.gax.rpc.ClientContext;
import com.google.api.gax.rpc.RequestParamsBuilder;
import com.google.api.gax.rpc.UnaryCallable;
import com.google.cloud.chronicle.v1.ListFeaturedContentRulesRequest;
import com.google.cloud.chronicle.v1.ListFeaturedContentRulesResponse;
import com.google.longrunning.stub.GrpcOperationsStub;
import io.grpc.MethodDescriptor;
import io.grpc.protobuf.ProtoUtils;
import java.io.IOException;
import java.util.concurrent.TimeUnit;
import javax.annotation.Generated;
import org.jspecify.annotations.NullMarked;

// AUTO-GENERATED DOCUMENTATION AND CLASS.
/**
 * gRPC stub implementation for the FeaturedContentRuleService service API.
 *
 * <p>This class is for advanced usage and reflects the underlying API directly.
 */
@NullMarked
@Generated("by gapic-generator-java")
public class GrpcFeaturedContentRuleServiceStub extends FeaturedContentRuleServiceStub {
  private static final MethodDescriptor<
          ListFeaturedContentRulesRequest, ListFeaturedContentRulesResponse>
      listFeaturedContentRulesMethodDescriptor =
          MethodDescriptor
              .<ListFeaturedContentRulesRequest, ListFeaturedContentRulesResponse>newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(
                  "google.cloud.chronicle.v1.FeaturedContentRuleService/ListFeaturedContentRules")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(ListFeaturedContentRulesRequest.getDefaultInstance()))
              .setResponseMarshaller(
                  ProtoUtils.marshaller(ListFeaturedContentRulesResponse.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private final UnaryCallable<ListFeaturedContentRulesRequest, ListFeaturedContentRulesResponse>
      listFeaturedContentRulesCallable;
  private final UnaryCallable<
          ListFeaturedContentRulesRequest, ListFeaturedContentRulesPagedResponse>
      listFeaturedContentRulesPagedCallable;

  private final BackgroundResource backgroundResources;
  private final GrpcOperationsStub operationsStub;
  private final GrpcStubCallableFactory callableFactory;

  public static final GrpcFeaturedContentRuleServiceStub create(
      FeaturedContentRuleServiceStubSettings settings) throws IOException {
    return new GrpcFeaturedContentRuleServiceStub(settings, ClientContext.create(settings));
  }

  public static final GrpcFeaturedContentRuleServiceStub create(ClientContext clientContext)
      throws IOException {
    return new GrpcFeaturedContentRuleServiceStub(
        FeaturedContentRuleServiceStubSettings.newBuilder().build(), clientContext);
  }

  public static final GrpcFeaturedContentRuleServiceStub create(
      ClientContext clientContext, GrpcStubCallableFactory callableFactory) throws IOException {
    return new GrpcFeaturedContentRuleServiceStub(
        FeaturedContentRuleServiceStubSettings.newBuilder().build(),
        clientContext,
        callableFactory);
  }

  /**
   * Constructs an instance of GrpcFeaturedContentRuleServiceStub, using the given settings. This is
   * protected so that it is easy to make a subclass, but otherwise, the static factory methods
   * should be preferred.
   */
  protected GrpcFeaturedContentRuleServiceStub(
      FeaturedContentRuleServiceStubSettings settings, ClientContext clientContext)
      throws IOException {
    this(settings, clientContext, new GrpcFeaturedContentRuleServiceCallableFactory());
  }

  /**
   * Constructs an instance of GrpcFeaturedContentRuleServiceStub, using the given settings. This is
   * protected so that it is easy to make a subclass, but otherwise, the static factory methods
   * should be preferred.
   */
  protected GrpcFeaturedContentRuleServiceStub(
      FeaturedContentRuleServiceStubSettings settings,
      ClientContext clientContext,
      GrpcStubCallableFactory callableFactory)
      throws IOException {
    this.callableFactory = callableFactory;
    this.operationsStub = GrpcOperationsStub.create(clientContext, callableFactory);

    GrpcCallSettings<ListFeaturedContentRulesRequest, ListFeaturedContentRulesResponse>
        listFeaturedContentRulesTransportSettings =
            GrpcCallSettings
                .<ListFeaturedContentRulesRequest, ListFeaturedContentRulesResponse>newBuilder()
                .setMethodDescriptor(listFeaturedContentRulesMethodDescriptor)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("parent", String.valueOf(request.getParent()));
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getParent())
                .build();

    this.listFeaturedContentRulesCallable =
        callableFactory.createUnaryCallable(
            listFeaturedContentRulesTransportSettings,
            settings.listFeaturedContentRulesSettings(),
            clientContext);
    this.listFeaturedContentRulesPagedCallable =
        callableFactory.createPagedCallable(
            listFeaturedContentRulesTransportSettings,
            settings.listFeaturedContentRulesSettings(),
            clientContext);

    this.backgroundResources =
        new BackgroundResourceAggregation(clientContext.getBackgroundResources());
  }

  public GrpcOperationsStub getOperationsStub() {
    return operationsStub;
  }

  @Override
  public UnaryCallable<ListFeaturedContentRulesRequest, ListFeaturedContentRulesResponse>
      listFeaturedContentRulesCallable() {
    return listFeaturedContentRulesCallable;
  }

  @Override
  public UnaryCallable<ListFeaturedContentRulesRequest, ListFeaturedContentRulesPagedResponse>
      listFeaturedContentRulesPagedCallable() {
    return listFeaturedContentRulesPagedCallable;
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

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

package com.google.shopping.merchant.accounts.v1.stub;

import static com.google.shopping.merchant.accounts.v1.LoyaltyProgramServiceClient.ListLoyaltyProgramsPagedResponse;

import com.google.api.gax.core.BackgroundResource;
import com.google.api.gax.core.BackgroundResourceAggregation;
import com.google.api.gax.grpc.GrpcCallSettings;
import com.google.api.gax.grpc.GrpcStubCallableFactory;
import com.google.api.gax.rpc.ClientContext;
import com.google.api.gax.rpc.RequestParamsBuilder;
import com.google.api.gax.rpc.UnaryCallable;
import com.google.longrunning.stub.GrpcOperationsStub;
import com.google.protobuf.Empty;
import com.google.shopping.merchant.accounts.v1.CreateLoyaltyProgramRequest;
import com.google.shopping.merchant.accounts.v1.DeleteLoyaltyProgramRequest;
import com.google.shopping.merchant.accounts.v1.GetLoyaltyProgramRequest;
import com.google.shopping.merchant.accounts.v1.ListLoyaltyProgramsRequest;
import com.google.shopping.merchant.accounts.v1.ListLoyaltyProgramsResponse;
import com.google.shopping.merchant.accounts.v1.LoyaltyProgram;
import com.google.shopping.merchant.accounts.v1.UpdateLoyaltyProgramRequest;
import io.grpc.MethodDescriptor;
import io.grpc.protobuf.ProtoUtils;
import java.io.IOException;
import java.util.concurrent.TimeUnit;
import javax.annotation.Generated;
import org.jspecify.annotations.NullMarked;

// AUTO-GENERATED DOCUMENTATION AND CLASS.
/**
 * gRPC stub implementation for the LoyaltyProgramService service API.
 *
 * <p>This class is for advanced usage and reflects the underlying API directly.
 */
@NullMarked
@Generated("by gapic-generator-java")
public class GrpcLoyaltyProgramServiceStub extends LoyaltyProgramServiceStub {
  private static final MethodDescriptor<CreateLoyaltyProgramRequest, LoyaltyProgram>
      createLoyaltyProgramMethodDescriptor =
          MethodDescriptor.<CreateLoyaltyProgramRequest, LoyaltyProgram>newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(
                  "google.shopping.merchant.accounts.v1.LoyaltyProgramService/CreateLoyaltyProgram")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(CreateLoyaltyProgramRequest.getDefaultInstance()))
              .setResponseMarshaller(ProtoUtils.marshaller(LoyaltyProgram.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<GetLoyaltyProgramRequest, LoyaltyProgram>
      getLoyaltyProgramMethodDescriptor =
          MethodDescriptor.<GetLoyaltyProgramRequest, LoyaltyProgram>newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(
                  "google.shopping.merchant.accounts.v1.LoyaltyProgramService/GetLoyaltyProgram")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(GetLoyaltyProgramRequest.getDefaultInstance()))
              .setResponseMarshaller(ProtoUtils.marshaller(LoyaltyProgram.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<ListLoyaltyProgramsRequest, ListLoyaltyProgramsResponse>
      listLoyaltyProgramsMethodDescriptor =
          MethodDescriptor.<ListLoyaltyProgramsRequest, ListLoyaltyProgramsResponse>newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(
                  "google.shopping.merchant.accounts.v1.LoyaltyProgramService/ListLoyaltyPrograms")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(ListLoyaltyProgramsRequest.getDefaultInstance()))
              .setResponseMarshaller(
                  ProtoUtils.marshaller(ListLoyaltyProgramsResponse.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<UpdateLoyaltyProgramRequest, LoyaltyProgram>
      updateLoyaltyProgramMethodDescriptor =
          MethodDescriptor.<UpdateLoyaltyProgramRequest, LoyaltyProgram>newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(
                  "google.shopping.merchant.accounts.v1.LoyaltyProgramService/UpdateLoyaltyProgram")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(UpdateLoyaltyProgramRequest.getDefaultInstance()))
              .setResponseMarshaller(ProtoUtils.marshaller(LoyaltyProgram.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<DeleteLoyaltyProgramRequest, Empty>
      deleteLoyaltyProgramMethodDescriptor =
          MethodDescriptor.<DeleteLoyaltyProgramRequest, Empty>newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(
                  "google.shopping.merchant.accounts.v1.LoyaltyProgramService/DeleteLoyaltyProgram")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(DeleteLoyaltyProgramRequest.getDefaultInstance()))
              .setResponseMarshaller(ProtoUtils.marshaller(Empty.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private final UnaryCallable<CreateLoyaltyProgramRequest, LoyaltyProgram>
      createLoyaltyProgramCallable;
  private final UnaryCallable<GetLoyaltyProgramRequest, LoyaltyProgram> getLoyaltyProgramCallable;
  private final UnaryCallable<ListLoyaltyProgramsRequest, ListLoyaltyProgramsResponse>
      listLoyaltyProgramsCallable;
  private final UnaryCallable<ListLoyaltyProgramsRequest, ListLoyaltyProgramsPagedResponse>
      listLoyaltyProgramsPagedCallable;
  private final UnaryCallable<UpdateLoyaltyProgramRequest, LoyaltyProgram>
      updateLoyaltyProgramCallable;
  private final UnaryCallable<DeleteLoyaltyProgramRequest, Empty> deleteLoyaltyProgramCallable;

  private final BackgroundResource backgroundResources;
  private final GrpcOperationsStub operationsStub;
  private final GrpcStubCallableFactory callableFactory;

  public static final GrpcLoyaltyProgramServiceStub create(
      LoyaltyProgramServiceStubSettings settings) throws IOException {
    return new GrpcLoyaltyProgramServiceStub(settings, ClientContext.create(settings));
  }

  public static final GrpcLoyaltyProgramServiceStub create(ClientContext clientContext)
      throws IOException {
    return new GrpcLoyaltyProgramServiceStub(
        LoyaltyProgramServiceStubSettings.newBuilder().build(), clientContext);
  }

  public static final GrpcLoyaltyProgramServiceStub create(
      ClientContext clientContext, GrpcStubCallableFactory callableFactory) throws IOException {
    return new GrpcLoyaltyProgramServiceStub(
        LoyaltyProgramServiceStubSettings.newBuilder().build(), clientContext, callableFactory);
  }

  /**
   * Constructs an instance of GrpcLoyaltyProgramServiceStub, using the given settings. This is
   * protected so that it is easy to make a subclass, but otherwise, the static factory methods
   * should be preferred.
   */
  protected GrpcLoyaltyProgramServiceStub(
      LoyaltyProgramServiceStubSettings settings, ClientContext clientContext) throws IOException {
    this(settings, clientContext, new GrpcLoyaltyProgramServiceCallableFactory());
  }

  /**
   * Constructs an instance of GrpcLoyaltyProgramServiceStub, using the given settings. This is
   * protected so that it is easy to make a subclass, but otherwise, the static factory methods
   * should be preferred.
   */
  protected GrpcLoyaltyProgramServiceStub(
      LoyaltyProgramServiceStubSettings settings,
      ClientContext clientContext,
      GrpcStubCallableFactory callableFactory)
      throws IOException {
    this.callableFactory = callableFactory;
    this.operationsStub = GrpcOperationsStub.create(clientContext, callableFactory);

    GrpcCallSettings<CreateLoyaltyProgramRequest, LoyaltyProgram>
        createLoyaltyProgramTransportSettings =
            GrpcCallSettings.<CreateLoyaltyProgramRequest, LoyaltyProgram>newBuilder()
                .setMethodDescriptor(createLoyaltyProgramMethodDescriptor)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("parent", String.valueOf(request.getParent()));
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getParent())
                .build();
    GrpcCallSettings<GetLoyaltyProgramRequest, LoyaltyProgram> getLoyaltyProgramTransportSettings =
        GrpcCallSettings.<GetLoyaltyProgramRequest, LoyaltyProgram>newBuilder()
            .setMethodDescriptor(getLoyaltyProgramMethodDescriptor)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  builder.add("name", String.valueOf(request.getName()));
                  return builder.build();
                })
            .setResourceNameExtractor(request -> request.getName())
            .build();
    GrpcCallSettings<ListLoyaltyProgramsRequest, ListLoyaltyProgramsResponse>
        listLoyaltyProgramsTransportSettings =
            GrpcCallSettings.<ListLoyaltyProgramsRequest, ListLoyaltyProgramsResponse>newBuilder()
                .setMethodDescriptor(listLoyaltyProgramsMethodDescriptor)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("parent", String.valueOf(request.getParent()));
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getParent())
                .build();
    GrpcCallSettings<UpdateLoyaltyProgramRequest, LoyaltyProgram>
        updateLoyaltyProgramTransportSettings =
            GrpcCallSettings.<UpdateLoyaltyProgramRequest, LoyaltyProgram>newBuilder()
                .setMethodDescriptor(updateLoyaltyProgramMethodDescriptor)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add(
                          "loyalty_program.name",
                          String.valueOf(request.getLoyaltyProgram().getName()));
                      return builder.build();
                    })
                .build();
    GrpcCallSettings<DeleteLoyaltyProgramRequest, Empty> deleteLoyaltyProgramTransportSettings =
        GrpcCallSettings.<DeleteLoyaltyProgramRequest, Empty>newBuilder()
            .setMethodDescriptor(deleteLoyaltyProgramMethodDescriptor)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  builder.add("name", String.valueOf(request.getName()));
                  return builder.build();
                })
            .setResourceNameExtractor(request -> request.getName())
            .build();

    this.createLoyaltyProgramCallable =
        callableFactory.createUnaryCallable(
            createLoyaltyProgramTransportSettings,
            settings.createLoyaltyProgramSettings(),
            clientContext);
    this.getLoyaltyProgramCallable =
        callableFactory.createUnaryCallable(
            getLoyaltyProgramTransportSettings,
            settings.getLoyaltyProgramSettings(),
            clientContext);
    this.listLoyaltyProgramsCallable =
        callableFactory.createUnaryCallable(
            listLoyaltyProgramsTransportSettings,
            settings.listLoyaltyProgramsSettings(),
            clientContext);
    this.listLoyaltyProgramsPagedCallable =
        callableFactory.createPagedCallable(
            listLoyaltyProgramsTransportSettings,
            settings.listLoyaltyProgramsSettings(),
            clientContext);
    this.updateLoyaltyProgramCallable =
        callableFactory.createUnaryCallable(
            updateLoyaltyProgramTransportSettings,
            settings.updateLoyaltyProgramSettings(),
            clientContext);
    this.deleteLoyaltyProgramCallable =
        callableFactory.createUnaryCallable(
            deleteLoyaltyProgramTransportSettings,
            settings.deleteLoyaltyProgramSettings(),
            clientContext);

    this.backgroundResources =
        new BackgroundResourceAggregation(clientContext.getBackgroundResources());
  }

  public GrpcOperationsStub getOperationsStub() {
    return operationsStub;
  }

  @Override
  public UnaryCallable<CreateLoyaltyProgramRequest, LoyaltyProgram> createLoyaltyProgramCallable() {
    return createLoyaltyProgramCallable;
  }

  @Override
  public UnaryCallable<GetLoyaltyProgramRequest, LoyaltyProgram> getLoyaltyProgramCallable() {
    return getLoyaltyProgramCallable;
  }

  @Override
  public UnaryCallable<ListLoyaltyProgramsRequest, ListLoyaltyProgramsResponse>
      listLoyaltyProgramsCallable() {
    return listLoyaltyProgramsCallable;
  }

  @Override
  public UnaryCallable<ListLoyaltyProgramsRequest, ListLoyaltyProgramsPagedResponse>
      listLoyaltyProgramsPagedCallable() {
    return listLoyaltyProgramsPagedCallable;
  }

  @Override
  public UnaryCallable<UpdateLoyaltyProgramRequest, LoyaltyProgram> updateLoyaltyProgramCallable() {
    return updateLoyaltyProgramCallable;
  }

  @Override
  public UnaryCallable<DeleteLoyaltyProgramRequest, Empty> deleteLoyaltyProgramCallable() {
    return deleteLoyaltyProgramCallable;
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

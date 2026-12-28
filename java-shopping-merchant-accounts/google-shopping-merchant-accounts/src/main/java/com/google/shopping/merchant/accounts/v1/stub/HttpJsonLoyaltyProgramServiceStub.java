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
import com.google.protobuf.Empty;
import com.google.protobuf.TypeRegistry;
import com.google.shopping.merchant.accounts.v1.CreateLoyaltyProgramRequest;
import com.google.shopping.merchant.accounts.v1.DeleteLoyaltyProgramRequest;
import com.google.shopping.merchant.accounts.v1.GetLoyaltyProgramRequest;
import com.google.shopping.merchant.accounts.v1.ListLoyaltyProgramsRequest;
import com.google.shopping.merchant.accounts.v1.ListLoyaltyProgramsResponse;
import com.google.shopping.merchant.accounts.v1.LoyaltyProgram;
import com.google.shopping.merchant.accounts.v1.UpdateLoyaltyProgramRequest;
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
 * REST stub implementation for the LoyaltyProgramService service API.
 *
 * <p>This class is for advanced usage and reflects the underlying API directly.
 */
@NullMarked
@Generated("by gapic-generator-java")
public class HttpJsonLoyaltyProgramServiceStub extends LoyaltyProgramServiceStub {
  private static final TypeRegistry typeRegistry = TypeRegistry.newBuilder().build();

  private static final ApiMethodDescriptor<CreateLoyaltyProgramRequest, LoyaltyProgram>
      createLoyaltyProgramMethodDescriptor =
          ApiMethodDescriptor.<CreateLoyaltyProgramRequest, LoyaltyProgram>newBuilder()
              .setFullMethodName(
                  "google.shopping.merchant.accounts.v1.LoyaltyProgramService/CreateLoyaltyProgram")
              .setHttpMethod("POST")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<CreateLoyaltyProgramRequest>newBuilder()
                      .setPath(
                          "/accounts/v1/{parent=accounts/*/programs/*}/loyaltyPrograms",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<CreateLoyaltyProgramRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "parent", request.getParent());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<CreateLoyaltyProgramRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(
                          request ->
                              ProtoRestSerializer.create()
                                  .toBody("*", request.toBuilder().clearParent().build(), true))
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<LoyaltyProgram>newBuilder()
                      .setDefaultInstance(LoyaltyProgram.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<GetLoyaltyProgramRequest, LoyaltyProgram>
      getLoyaltyProgramMethodDescriptor =
          ApiMethodDescriptor.<GetLoyaltyProgramRequest, LoyaltyProgram>newBuilder()
              .setFullMethodName(
                  "google.shopping.merchant.accounts.v1.LoyaltyProgramService/GetLoyaltyProgram")
              .setHttpMethod("GET")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<GetLoyaltyProgramRequest>newBuilder()
                      .setPath(
                          "/accounts/v1/{name=accounts/*/programs/*/loyaltyPrograms/*}",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<GetLoyaltyProgramRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "name", request.getName());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<GetLoyaltyProgramRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(request -> null)
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<LoyaltyProgram>newBuilder()
                      .setDefaultInstance(LoyaltyProgram.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<ListLoyaltyProgramsRequest, ListLoyaltyProgramsResponse>
      listLoyaltyProgramsMethodDescriptor =
          ApiMethodDescriptor.<ListLoyaltyProgramsRequest, ListLoyaltyProgramsResponse>newBuilder()
              .setFullMethodName(
                  "google.shopping.merchant.accounts.v1.LoyaltyProgramService/ListLoyaltyPrograms")
              .setHttpMethod("GET")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<ListLoyaltyProgramsRequest>newBuilder()
                      .setPath(
                          "/accounts/v1/{parent=accounts/*/programs/*}/loyaltyPrograms",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<ListLoyaltyProgramsRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "parent", request.getParent());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<ListLoyaltyProgramsRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "pageSize", request.getPageSize());
                            serializer.putQueryParam(fields, "pageToken", request.getPageToken());
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(request -> null)
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<ListLoyaltyProgramsResponse>newBuilder()
                      .setDefaultInstance(ListLoyaltyProgramsResponse.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<UpdateLoyaltyProgramRequest, LoyaltyProgram>
      updateLoyaltyProgramMethodDescriptor =
          ApiMethodDescriptor.<UpdateLoyaltyProgramRequest, LoyaltyProgram>newBuilder()
              .setFullMethodName(
                  "google.shopping.merchant.accounts.v1.LoyaltyProgramService/UpdateLoyaltyProgram")
              .setHttpMethod("PATCH")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<UpdateLoyaltyProgramRequest>newBuilder()
                      .setPath(
                          "/accounts/v1/{loyaltyProgram.name=accounts/*/programs/*/loyaltyPrograms/*}",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<UpdateLoyaltyProgramRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(
                                fields,
                                "loyaltyProgram.name",
                                request.getLoyaltyProgram().getName());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<UpdateLoyaltyProgramRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "updateMask", request.getUpdateMask());
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(
                          request ->
                              ProtoRestSerializer.create()
                                  .toBody("loyaltyProgram", request.getLoyaltyProgram(), true))
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<LoyaltyProgram>newBuilder()
                      .setDefaultInstance(LoyaltyProgram.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<DeleteLoyaltyProgramRequest, Empty>
      deleteLoyaltyProgramMethodDescriptor =
          ApiMethodDescriptor.<DeleteLoyaltyProgramRequest, Empty>newBuilder()
              .setFullMethodName(
                  "google.shopping.merchant.accounts.v1.LoyaltyProgramService/DeleteLoyaltyProgram")
              .setHttpMethod("DELETE")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<DeleteLoyaltyProgramRequest>newBuilder()
                      .setPath(
                          "/accounts/v1/{name=accounts/*/programs/*/loyaltyPrograms/*}",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<DeleteLoyaltyProgramRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "name", request.getName());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<DeleteLoyaltyProgramRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(request -> null)
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<Empty>newBuilder()
                      .setDefaultInstance(Empty.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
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
  private final HttpJsonStubCallableFactory callableFactory;

  public static final HttpJsonLoyaltyProgramServiceStub create(
      LoyaltyProgramServiceStubSettings settings) throws IOException {
    return new HttpJsonLoyaltyProgramServiceStub(settings, ClientContext.create(settings));
  }

  public static final HttpJsonLoyaltyProgramServiceStub create(ClientContext clientContext)
      throws IOException {
    return new HttpJsonLoyaltyProgramServiceStub(
        LoyaltyProgramServiceStubSettings.newHttpJsonBuilder().build(), clientContext);
  }

  public static final HttpJsonLoyaltyProgramServiceStub create(
      ClientContext clientContext, HttpJsonStubCallableFactory callableFactory) throws IOException {
    return new HttpJsonLoyaltyProgramServiceStub(
        LoyaltyProgramServiceStubSettings.newHttpJsonBuilder().build(),
        clientContext,
        callableFactory);
  }

  /**
   * Constructs an instance of HttpJsonLoyaltyProgramServiceStub, using the given settings. This is
   * protected so that it is easy to make a subclass, but otherwise, the static factory methods
   * should be preferred.
   */
  protected HttpJsonLoyaltyProgramServiceStub(
      LoyaltyProgramServiceStubSettings settings, ClientContext clientContext) throws IOException {
    this(settings, clientContext, new HttpJsonLoyaltyProgramServiceCallableFactory());
  }

  /**
   * Constructs an instance of HttpJsonLoyaltyProgramServiceStub, using the given settings. This is
   * protected so that it is easy to make a subclass, but otherwise, the static factory methods
   * should be preferred.
   */
  protected HttpJsonLoyaltyProgramServiceStub(
      LoyaltyProgramServiceStubSettings settings,
      ClientContext clientContext,
      HttpJsonStubCallableFactory callableFactory)
      throws IOException {
    this.callableFactory = callableFactory;

    HttpJsonCallSettings<CreateLoyaltyProgramRequest, LoyaltyProgram>
        createLoyaltyProgramTransportSettings =
            HttpJsonCallSettings.<CreateLoyaltyProgramRequest, LoyaltyProgram>newBuilder()
                .setMethodDescriptor(createLoyaltyProgramMethodDescriptor)
                .setTypeRegistry(typeRegistry)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("parent", String.valueOf(request.getParent()));
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getParent())
                .build();
    HttpJsonCallSettings<GetLoyaltyProgramRequest, LoyaltyProgram>
        getLoyaltyProgramTransportSettings =
            HttpJsonCallSettings.<GetLoyaltyProgramRequest, LoyaltyProgram>newBuilder()
                .setMethodDescriptor(getLoyaltyProgramMethodDescriptor)
                .setTypeRegistry(typeRegistry)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("name", String.valueOf(request.getName()));
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getName())
                .build();
    HttpJsonCallSettings<ListLoyaltyProgramsRequest, ListLoyaltyProgramsResponse>
        listLoyaltyProgramsTransportSettings =
            HttpJsonCallSettings
                .<ListLoyaltyProgramsRequest, ListLoyaltyProgramsResponse>newBuilder()
                .setMethodDescriptor(listLoyaltyProgramsMethodDescriptor)
                .setTypeRegistry(typeRegistry)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("parent", String.valueOf(request.getParent()));
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getParent())
                .build();
    HttpJsonCallSettings<UpdateLoyaltyProgramRequest, LoyaltyProgram>
        updateLoyaltyProgramTransportSettings =
            HttpJsonCallSettings.<UpdateLoyaltyProgramRequest, LoyaltyProgram>newBuilder()
                .setMethodDescriptor(updateLoyaltyProgramMethodDescriptor)
                .setTypeRegistry(typeRegistry)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add(
                          "loyalty_program.name",
                          String.valueOf(request.getLoyaltyProgram().getName()));
                      return builder.build();
                    })
                .build();
    HttpJsonCallSettings<DeleteLoyaltyProgramRequest, Empty> deleteLoyaltyProgramTransportSettings =
        HttpJsonCallSettings.<DeleteLoyaltyProgramRequest, Empty>newBuilder()
            .setMethodDescriptor(deleteLoyaltyProgramMethodDescriptor)
            .setTypeRegistry(typeRegistry)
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

  @InternalApi
  public static List<ApiMethodDescriptor> getMethodDescriptors() {
    List<ApiMethodDescriptor> methodDescriptors = new ArrayList<>();
    methodDescriptors.add(createLoyaltyProgramMethodDescriptor);
    methodDescriptors.add(getLoyaltyProgramMethodDescriptor);
    methodDescriptors.add(listLoyaltyProgramsMethodDescriptor);
    methodDescriptors.add(updateLoyaltyProgramMethodDescriptor);
    methodDescriptors.add(deleteLoyaltyProgramMethodDescriptor);
    return methodDescriptors;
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

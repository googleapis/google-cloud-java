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

package com.google.ads.admanager.v1.stub;

import static com.google.ads.admanager.v1.AdProductServiceClient.ListAdProductsPagedResponse;

import com.google.ads.admanager.v1.AdProduct;
import com.google.ads.admanager.v1.BatchArchiveAdProductsRequest;
import com.google.ads.admanager.v1.BatchArchiveAdProductsResponse;
import com.google.ads.admanager.v1.BatchCreateAdProductsRequest;
import com.google.ads.admanager.v1.BatchCreateAdProductsResponse;
import com.google.ads.admanager.v1.BatchUnarchiveAdProductsRequest;
import com.google.ads.admanager.v1.BatchUnarchiveAdProductsResponse;
import com.google.ads.admanager.v1.BatchUpdateAdProductsRequest;
import com.google.ads.admanager.v1.BatchUpdateAdProductsResponse;
import com.google.ads.admanager.v1.CreateAdProductRequest;
import com.google.ads.admanager.v1.GetAdProductRequest;
import com.google.ads.admanager.v1.ListAdProductsRequest;
import com.google.ads.admanager.v1.ListAdProductsResponse;
import com.google.ads.admanager.v1.UpdateAdProductRequest;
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
 * REST stub implementation for the AdProductService service API.
 *
 * <p>This class is for advanced usage and reflects the underlying API directly.
 */
@NullMarked
@Generated("by gapic-generator-java")
public class HttpJsonAdProductServiceStub extends AdProductServiceStub {
  private static final TypeRegistry typeRegistry = TypeRegistry.newBuilder().build();

  private static final ApiMethodDescriptor<GetAdProductRequest, AdProduct>
      getAdProductMethodDescriptor =
          ApiMethodDescriptor.<GetAdProductRequest, AdProduct>newBuilder()
              .setFullMethodName("google.ads.admanager.v1.AdProductService/GetAdProduct")
              .setHttpMethod("GET")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<GetAdProductRequest>newBuilder()
                      .setPath(
                          "/v1/{name=networks/*/adProducts/*}",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<GetAdProductRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "name", request.getName());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<GetAdProductRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(request -> null)
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<AdProduct>newBuilder()
                      .setDefaultInstance(AdProduct.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<ListAdProductsRequest, ListAdProductsResponse>
      listAdProductsMethodDescriptor =
          ApiMethodDescriptor.<ListAdProductsRequest, ListAdProductsResponse>newBuilder()
              .setFullMethodName("google.ads.admanager.v1.AdProductService/ListAdProducts")
              .setHttpMethod("GET")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<ListAdProductsRequest>newBuilder()
                      .setPath(
                          "/v1/{parent=networks/*}/adProducts",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<ListAdProductsRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "parent", request.getParent());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<ListAdProductsRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "filter", request.getFilter());
                            serializer.putQueryParam(fields, "orderBy", request.getOrderBy());
                            serializer.putQueryParam(fields, "pageSize", request.getPageSize());
                            serializer.putQueryParam(fields, "pageToken", request.getPageToken());
                            serializer.putQueryParam(fields, "skip", request.getSkip());
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(request -> null)
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<ListAdProductsResponse>newBuilder()
                      .setDefaultInstance(ListAdProductsResponse.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<CreateAdProductRequest, AdProduct>
      createAdProductMethodDescriptor =
          ApiMethodDescriptor.<CreateAdProductRequest, AdProduct>newBuilder()
              .setFullMethodName("google.ads.admanager.v1.AdProductService/CreateAdProduct")
              .setHttpMethod("POST")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<CreateAdProductRequest>newBuilder()
                      .setPath(
                          "/v1/{parent=networks/*}/adProducts",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<CreateAdProductRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "parent", request.getParent());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<CreateAdProductRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(
                          request ->
                              ProtoRestSerializer.create()
                                  .toBody("adProduct", request.getAdProduct(), true))
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<AdProduct>newBuilder()
                      .setDefaultInstance(AdProduct.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<
          BatchCreateAdProductsRequest, BatchCreateAdProductsResponse>
      batchCreateAdProductsMethodDescriptor =
          ApiMethodDescriptor
              .<BatchCreateAdProductsRequest, BatchCreateAdProductsResponse>newBuilder()
              .setFullMethodName("google.ads.admanager.v1.AdProductService/BatchCreateAdProducts")
              .setHttpMethod("POST")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<BatchCreateAdProductsRequest>newBuilder()
                      .setPath(
                          "/v1/{parent=networks/*}/adProducts:batchCreate",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<BatchCreateAdProductsRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "parent", request.getParent());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<BatchCreateAdProductsRequest> serializer =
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
                  ProtoMessageResponseParser.<BatchCreateAdProductsResponse>newBuilder()
                      .setDefaultInstance(BatchCreateAdProductsResponse.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<UpdateAdProductRequest, AdProduct>
      updateAdProductMethodDescriptor =
          ApiMethodDescriptor.<UpdateAdProductRequest, AdProduct>newBuilder()
              .setFullMethodName("google.ads.admanager.v1.AdProductService/UpdateAdProduct")
              .setHttpMethod("PATCH")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<UpdateAdProductRequest>newBuilder()
                      .setPath(
                          "/v1/{adProduct.name=networks/*/adProducts/*}",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<UpdateAdProductRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(
                                fields, "adProduct.name", request.getAdProduct().getName());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<UpdateAdProductRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "updateMask", request.getUpdateMask());
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(
                          request ->
                              ProtoRestSerializer.create()
                                  .toBody("adProduct", request.getAdProduct(), true))
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<AdProduct>newBuilder()
                      .setDefaultInstance(AdProduct.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<
          BatchUpdateAdProductsRequest, BatchUpdateAdProductsResponse>
      batchUpdateAdProductsMethodDescriptor =
          ApiMethodDescriptor
              .<BatchUpdateAdProductsRequest, BatchUpdateAdProductsResponse>newBuilder()
              .setFullMethodName("google.ads.admanager.v1.AdProductService/BatchUpdateAdProducts")
              .setHttpMethod("POST")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<BatchUpdateAdProductsRequest>newBuilder()
                      .setPath(
                          "/v1/{parent=networks/*}/adProducts:batchUpdate",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<BatchUpdateAdProductsRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "parent", request.getParent());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<BatchUpdateAdProductsRequest> serializer =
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
                  ProtoMessageResponseParser.<BatchUpdateAdProductsResponse>newBuilder()
                      .setDefaultInstance(BatchUpdateAdProductsResponse.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<
          BatchArchiveAdProductsRequest, BatchArchiveAdProductsResponse>
      batchArchiveAdProductsMethodDescriptor =
          ApiMethodDescriptor
              .<BatchArchiveAdProductsRequest, BatchArchiveAdProductsResponse>newBuilder()
              .setFullMethodName("google.ads.admanager.v1.AdProductService/BatchArchiveAdProducts")
              .setHttpMethod("POST")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<BatchArchiveAdProductsRequest>newBuilder()
                      .setPath(
                          "/v1/{parent=networks/*}/adProducts:batchArchive",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<BatchArchiveAdProductsRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "parent", request.getParent());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<BatchArchiveAdProductsRequest> serializer =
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
                  ProtoMessageResponseParser.<BatchArchiveAdProductsResponse>newBuilder()
                      .setDefaultInstance(BatchArchiveAdProductsResponse.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<
          BatchUnarchiveAdProductsRequest, BatchUnarchiveAdProductsResponse>
      batchUnarchiveAdProductsMethodDescriptor =
          ApiMethodDescriptor
              .<BatchUnarchiveAdProductsRequest, BatchUnarchiveAdProductsResponse>newBuilder()
              .setFullMethodName(
                  "google.ads.admanager.v1.AdProductService/BatchUnarchiveAdProducts")
              .setHttpMethod("POST")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<BatchUnarchiveAdProductsRequest>newBuilder()
                      .setPath(
                          "/v1/{parent=networks/*}/adProducts:batchUnarchive",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<BatchUnarchiveAdProductsRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "parent", request.getParent());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<BatchUnarchiveAdProductsRequest> serializer =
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
                  ProtoMessageResponseParser.<BatchUnarchiveAdProductsResponse>newBuilder()
                      .setDefaultInstance(BatchUnarchiveAdProductsResponse.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private final UnaryCallable<GetAdProductRequest, AdProduct> getAdProductCallable;
  private final UnaryCallable<ListAdProductsRequest, ListAdProductsResponse> listAdProductsCallable;
  private final UnaryCallable<ListAdProductsRequest, ListAdProductsPagedResponse>
      listAdProductsPagedCallable;
  private final UnaryCallable<CreateAdProductRequest, AdProduct> createAdProductCallable;
  private final UnaryCallable<BatchCreateAdProductsRequest, BatchCreateAdProductsResponse>
      batchCreateAdProductsCallable;
  private final UnaryCallable<UpdateAdProductRequest, AdProduct> updateAdProductCallable;
  private final UnaryCallable<BatchUpdateAdProductsRequest, BatchUpdateAdProductsResponse>
      batchUpdateAdProductsCallable;
  private final UnaryCallable<BatchArchiveAdProductsRequest, BatchArchiveAdProductsResponse>
      batchArchiveAdProductsCallable;
  private final UnaryCallable<BatchUnarchiveAdProductsRequest, BatchUnarchiveAdProductsResponse>
      batchUnarchiveAdProductsCallable;

  private final BackgroundResource backgroundResources;
  private final HttpJsonStubCallableFactory callableFactory;

  public static final HttpJsonAdProductServiceStub create(AdProductServiceStubSettings settings)
      throws IOException {
    return new HttpJsonAdProductServiceStub(settings, ClientContext.create(settings));
  }

  public static final HttpJsonAdProductServiceStub create(ClientContext clientContext)
      throws IOException {
    return new HttpJsonAdProductServiceStub(
        AdProductServiceStubSettings.newBuilder().build(), clientContext);
  }

  public static final HttpJsonAdProductServiceStub create(
      ClientContext clientContext, HttpJsonStubCallableFactory callableFactory) throws IOException {
    return new HttpJsonAdProductServiceStub(
        AdProductServiceStubSettings.newBuilder().build(), clientContext, callableFactory);
  }

  /**
   * Constructs an instance of HttpJsonAdProductServiceStub, using the given settings. This is
   * protected so that it is easy to make a subclass, but otherwise, the static factory methods
   * should be preferred.
   */
  protected HttpJsonAdProductServiceStub(
      AdProductServiceStubSettings settings, ClientContext clientContext) throws IOException {
    this(settings, clientContext, new HttpJsonAdProductServiceCallableFactory());
  }

  /**
   * Constructs an instance of HttpJsonAdProductServiceStub, using the given settings. This is
   * protected so that it is easy to make a subclass, but otherwise, the static factory methods
   * should be preferred.
   */
  protected HttpJsonAdProductServiceStub(
      AdProductServiceStubSettings settings,
      ClientContext clientContext,
      HttpJsonStubCallableFactory callableFactory)
      throws IOException {
    this.callableFactory = callableFactory;

    HttpJsonCallSettings<GetAdProductRequest, AdProduct> getAdProductTransportSettings =
        HttpJsonCallSettings.<GetAdProductRequest, AdProduct>newBuilder()
            .setMethodDescriptor(getAdProductMethodDescriptor)
            .setTypeRegistry(typeRegistry)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  builder.add("name", String.valueOf(request.getName()));
                  return builder.build();
                })
            .setResourceNameExtractor(request -> request.getName())
            .build();
    HttpJsonCallSettings<ListAdProductsRequest, ListAdProductsResponse>
        listAdProductsTransportSettings =
            HttpJsonCallSettings.<ListAdProductsRequest, ListAdProductsResponse>newBuilder()
                .setMethodDescriptor(listAdProductsMethodDescriptor)
                .setTypeRegistry(typeRegistry)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("parent", String.valueOf(request.getParent()));
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getParent())
                .build();
    HttpJsonCallSettings<CreateAdProductRequest, AdProduct> createAdProductTransportSettings =
        HttpJsonCallSettings.<CreateAdProductRequest, AdProduct>newBuilder()
            .setMethodDescriptor(createAdProductMethodDescriptor)
            .setTypeRegistry(typeRegistry)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  builder.add("parent", String.valueOf(request.getParent()));
                  return builder.build();
                })
            .setResourceNameExtractor(request -> request.getParent())
            .build();
    HttpJsonCallSettings<BatchCreateAdProductsRequest, BatchCreateAdProductsResponse>
        batchCreateAdProductsTransportSettings =
            HttpJsonCallSettings
                .<BatchCreateAdProductsRequest, BatchCreateAdProductsResponse>newBuilder()
                .setMethodDescriptor(batchCreateAdProductsMethodDescriptor)
                .setTypeRegistry(typeRegistry)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("parent", String.valueOf(request.getParent()));
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getParent())
                .build();
    HttpJsonCallSettings<UpdateAdProductRequest, AdProduct> updateAdProductTransportSettings =
        HttpJsonCallSettings.<UpdateAdProductRequest, AdProduct>newBuilder()
            .setMethodDescriptor(updateAdProductMethodDescriptor)
            .setTypeRegistry(typeRegistry)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  builder.add("ad_product.name", String.valueOf(request.getAdProduct().getName()));
                  return builder.build();
                })
            .build();
    HttpJsonCallSettings<BatchUpdateAdProductsRequest, BatchUpdateAdProductsResponse>
        batchUpdateAdProductsTransportSettings =
            HttpJsonCallSettings
                .<BatchUpdateAdProductsRequest, BatchUpdateAdProductsResponse>newBuilder()
                .setMethodDescriptor(batchUpdateAdProductsMethodDescriptor)
                .setTypeRegistry(typeRegistry)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("parent", String.valueOf(request.getParent()));
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getParent())
                .build();
    HttpJsonCallSettings<BatchArchiveAdProductsRequest, BatchArchiveAdProductsResponse>
        batchArchiveAdProductsTransportSettings =
            HttpJsonCallSettings
                .<BatchArchiveAdProductsRequest, BatchArchiveAdProductsResponse>newBuilder()
                .setMethodDescriptor(batchArchiveAdProductsMethodDescriptor)
                .setTypeRegistry(typeRegistry)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("parent", String.valueOf(request.getParent()));
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getParent())
                .build();
    HttpJsonCallSettings<BatchUnarchiveAdProductsRequest, BatchUnarchiveAdProductsResponse>
        batchUnarchiveAdProductsTransportSettings =
            HttpJsonCallSettings
                .<BatchUnarchiveAdProductsRequest, BatchUnarchiveAdProductsResponse>newBuilder()
                .setMethodDescriptor(batchUnarchiveAdProductsMethodDescriptor)
                .setTypeRegistry(typeRegistry)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("parent", String.valueOf(request.getParent()));
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getParent())
                .build();

    this.getAdProductCallable =
        callableFactory.createUnaryCallable(
            getAdProductTransportSettings, settings.getAdProductSettings(), clientContext);
    this.listAdProductsCallable =
        callableFactory.createUnaryCallable(
            listAdProductsTransportSettings, settings.listAdProductsSettings(), clientContext);
    this.listAdProductsPagedCallable =
        callableFactory.createPagedCallable(
            listAdProductsTransportSettings, settings.listAdProductsSettings(), clientContext);
    this.createAdProductCallable =
        callableFactory.createUnaryCallable(
            createAdProductTransportSettings, settings.createAdProductSettings(), clientContext);
    this.batchCreateAdProductsCallable =
        callableFactory.createUnaryCallable(
            batchCreateAdProductsTransportSettings,
            settings.batchCreateAdProductsSettings(),
            clientContext);
    this.updateAdProductCallable =
        callableFactory.createUnaryCallable(
            updateAdProductTransportSettings, settings.updateAdProductSettings(), clientContext);
    this.batchUpdateAdProductsCallable =
        callableFactory.createUnaryCallable(
            batchUpdateAdProductsTransportSettings,
            settings.batchUpdateAdProductsSettings(),
            clientContext);
    this.batchArchiveAdProductsCallable =
        callableFactory.createUnaryCallable(
            batchArchiveAdProductsTransportSettings,
            settings.batchArchiveAdProductsSettings(),
            clientContext);
    this.batchUnarchiveAdProductsCallable =
        callableFactory.createUnaryCallable(
            batchUnarchiveAdProductsTransportSettings,
            settings.batchUnarchiveAdProductsSettings(),
            clientContext);

    this.backgroundResources =
        new BackgroundResourceAggregation(clientContext.getBackgroundResources());
  }

  @InternalApi
  public static List<ApiMethodDescriptor> getMethodDescriptors() {
    List<ApiMethodDescriptor> methodDescriptors = new ArrayList<>();
    methodDescriptors.add(getAdProductMethodDescriptor);
    methodDescriptors.add(listAdProductsMethodDescriptor);
    methodDescriptors.add(createAdProductMethodDescriptor);
    methodDescriptors.add(batchCreateAdProductsMethodDescriptor);
    methodDescriptors.add(updateAdProductMethodDescriptor);
    methodDescriptors.add(batchUpdateAdProductsMethodDescriptor);
    methodDescriptors.add(batchArchiveAdProductsMethodDescriptor);
    methodDescriptors.add(batchUnarchiveAdProductsMethodDescriptor);
    return methodDescriptors;
  }

  @Override
  public UnaryCallable<GetAdProductRequest, AdProduct> getAdProductCallable() {
    return getAdProductCallable;
  }

  @Override
  public UnaryCallable<ListAdProductsRequest, ListAdProductsResponse> listAdProductsCallable() {
    return listAdProductsCallable;
  }

  @Override
  public UnaryCallable<ListAdProductsRequest, ListAdProductsPagedResponse>
      listAdProductsPagedCallable() {
    return listAdProductsPagedCallable;
  }

  @Override
  public UnaryCallable<CreateAdProductRequest, AdProduct> createAdProductCallable() {
    return createAdProductCallable;
  }

  @Override
  public UnaryCallable<BatchCreateAdProductsRequest, BatchCreateAdProductsResponse>
      batchCreateAdProductsCallable() {
    return batchCreateAdProductsCallable;
  }

  @Override
  public UnaryCallable<UpdateAdProductRequest, AdProduct> updateAdProductCallable() {
    return updateAdProductCallable;
  }

  @Override
  public UnaryCallable<BatchUpdateAdProductsRequest, BatchUpdateAdProductsResponse>
      batchUpdateAdProductsCallable() {
    return batchUpdateAdProductsCallable;
  }

  @Override
  public UnaryCallable<BatchArchiveAdProductsRequest, BatchArchiveAdProductsResponse>
      batchArchiveAdProductsCallable() {
    return batchArchiveAdProductsCallable;
  }

  @Override
  public UnaryCallable<BatchUnarchiveAdProductsRequest, BatchUnarchiveAdProductsResponse>
      batchUnarchiveAdProductsCallable() {
    return batchUnarchiveAdProductsCallable;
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

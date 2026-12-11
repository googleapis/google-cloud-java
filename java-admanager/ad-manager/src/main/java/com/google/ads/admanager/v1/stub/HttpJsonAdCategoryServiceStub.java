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

import static com.google.ads.admanager.v1.AdCategoryServiceClient.ListAdCategoriesPagedResponse;

import com.google.ads.admanager.v1.AdCategory;
import com.google.ads.admanager.v1.GetAdCategoryRequest;
import com.google.ads.admanager.v1.ListAdCategoriesRequest;
import com.google.ads.admanager.v1.ListAdCategoriesResponse;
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
 * REST stub implementation for the AdCategoryService service API.
 *
 * <p>This class is for advanced usage and reflects the underlying API directly.
 */
@NullMarked
@Generated("by gapic-generator-java")
public class HttpJsonAdCategoryServiceStub extends AdCategoryServiceStub {
  private static final TypeRegistry typeRegistry = TypeRegistry.newBuilder().build();

  private static final ApiMethodDescriptor<GetAdCategoryRequest, AdCategory>
      getAdCategoryMethodDescriptor =
          ApiMethodDescriptor.<GetAdCategoryRequest, AdCategory>newBuilder()
              .setFullMethodName("google.ads.admanager.v1.AdCategoryService/GetAdCategory")
              .setHttpMethod("GET")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<GetAdCategoryRequest>newBuilder()
                      .setPath(
                          "/v1/{name=networks/*/adCategories/*}",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<GetAdCategoryRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "name", request.getName());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<GetAdCategoryRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(request -> null)
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<AdCategory>newBuilder()
                      .setDefaultInstance(AdCategory.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<ListAdCategoriesRequest, ListAdCategoriesResponse>
      listAdCategoriesMethodDescriptor =
          ApiMethodDescriptor.<ListAdCategoriesRequest, ListAdCategoriesResponse>newBuilder()
              .setFullMethodName("google.ads.admanager.v1.AdCategoryService/ListAdCategories")
              .setHttpMethod("GET")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<ListAdCategoriesRequest>newBuilder()
                      .setPath(
                          "/v1/{parent=networks/*}/adCategories",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<ListAdCategoriesRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "parent", request.getParent());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<ListAdCategoriesRequest> serializer =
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
                  ProtoMessageResponseParser.<ListAdCategoriesResponse>newBuilder()
                      .setDefaultInstance(ListAdCategoriesResponse.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private final UnaryCallable<GetAdCategoryRequest, AdCategory> getAdCategoryCallable;
  private final UnaryCallable<ListAdCategoriesRequest, ListAdCategoriesResponse>
      listAdCategoriesCallable;
  private final UnaryCallable<ListAdCategoriesRequest, ListAdCategoriesPagedResponse>
      listAdCategoriesPagedCallable;

  private final BackgroundResource backgroundResources;
  private final HttpJsonStubCallableFactory callableFactory;

  public static final HttpJsonAdCategoryServiceStub create(AdCategoryServiceStubSettings settings)
      throws IOException {
    return new HttpJsonAdCategoryServiceStub(settings, ClientContext.create(settings));
  }

  public static final HttpJsonAdCategoryServiceStub create(ClientContext clientContext)
      throws IOException {
    return new HttpJsonAdCategoryServiceStub(
        AdCategoryServiceStubSettings.newBuilder().build(), clientContext);
  }

  public static final HttpJsonAdCategoryServiceStub create(
      ClientContext clientContext, HttpJsonStubCallableFactory callableFactory) throws IOException {
    return new HttpJsonAdCategoryServiceStub(
        AdCategoryServiceStubSettings.newBuilder().build(), clientContext, callableFactory);
  }

  /**
   * Constructs an instance of HttpJsonAdCategoryServiceStub, using the given settings. This is
   * protected so that it is easy to make a subclass, but otherwise, the static factory methods
   * should be preferred.
   */
  protected HttpJsonAdCategoryServiceStub(
      AdCategoryServiceStubSettings settings, ClientContext clientContext) throws IOException {
    this(settings, clientContext, new HttpJsonAdCategoryServiceCallableFactory());
  }

  /**
   * Constructs an instance of HttpJsonAdCategoryServiceStub, using the given settings. This is
   * protected so that it is easy to make a subclass, but otherwise, the static factory methods
   * should be preferred.
   */
  protected HttpJsonAdCategoryServiceStub(
      AdCategoryServiceStubSettings settings,
      ClientContext clientContext,
      HttpJsonStubCallableFactory callableFactory)
      throws IOException {
    this.callableFactory = callableFactory;

    HttpJsonCallSettings<GetAdCategoryRequest, AdCategory> getAdCategoryTransportSettings =
        HttpJsonCallSettings.<GetAdCategoryRequest, AdCategory>newBuilder()
            .setMethodDescriptor(getAdCategoryMethodDescriptor)
            .setTypeRegistry(typeRegistry)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  builder.add("name", String.valueOf(request.getName()));
                  return builder.build();
                })
            .setResourceNameExtractor(request -> request.getName())
            .build();
    HttpJsonCallSettings<ListAdCategoriesRequest, ListAdCategoriesResponse>
        listAdCategoriesTransportSettings =
            HttpJsonCallSettings.<ListAdCategoriesRequest, ListAdCategoriesResponse>newBuilder()
                .setMethodDescriptor(listAdCategoriesMethodDescriptor)
                .setTypeRegistry(typeRegistry)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("parent", String.valueOf(request.getParent()));
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getParent())
                .build();

    this.getAdCategoryCallable =
        callableFactory.createUnaryCallable(
            getAdCategoryTransportSettings, settings.getAdCategorySettings(), clientContext);
    this.listAdCategoriesCallable =
        callableFactory.createUnaryCallable(
            listAdCategoriesTransportSettings, settings.listAdCategoriesSettings(), clientContext);
    this.listAdCategoriesPagedCallable =
        callableFactory.createPagedCallable(
            listAdCategoriesTransportSettings, settings.listAdCategoriesSettings(), clientContext);

    this.backgroundResources =
        new BackgroundResourceAggregation(clientContext.getBackgroundResources());
  }

  @InternalApi
  public static List<ApiMethodDescriptor> getMethodDescriptors() {
    List<ApiMethodDescriptor> methodDescriptors = new ArrayList<>();
    methodDescriptors.add(getAdCategoryMethodDescriptor);
    methodDescriptors.add(listAdCategoriesMethodDescriptor);
    return methodDescriptors;
  }

  @Override
  public UnaryCallable<GetAdCategoryRequest, AdCategory> getAdCategoryCallable() {
    return getAdCategoryCallable;
  }

  @Override
  public UnaryCallable<ListAdCategoriesRequest, ListAdCategoriesResponse>
      listAdCategoriesCallable() {
    return listAdCategoriesCallable;
  }

  @Override
  public UnaryCallable<ListAdCategoriesRequest, ListAdCategoriesPagedResponse>
      listAdCategoriesPagedCallable() {
    return listAdCategoriesPagedCallable;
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

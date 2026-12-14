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

import static com.google.ads.admanager.v1.ExchangeBrandServiceClient.ListExchangeBrandsPagedResponse;

import com.google.ads.admanager.v1.ExchangeBrand;
import com.google.ads.admanager.v1.GetExchangeBrandRequest;
import com.google.ads.admanager.v1.ListExchangeBrandsRequest;
import com.google.ads.admanager.v1.ListExchangeBrandsResponse;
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
 * REST stub implementation for the ExchangeBrandService service API.
 *
 * <p>This class is for advanced usage and reflects the underlying API directly.
 */
@NullMarked
@Generated("by gapic-generator-java")
public class HttpJsonExchangeBrandServiceStub extends ExchangeBrandServiceStub {
  private static final TypeRegistry typeRegistry = TypeRegistry.newBuilder().build();

  private static final ApiMethodDescriptor<GetExchangeBrandRequest, ExchangeBrand>
      getExchangeBrandMethodDescriptor =
          ApiMethodDescriptor.<GetExchangeBrandRequest, ExchangeBrand>newBuilder()
              .setFullMethodName("google.ads.admanager.v1.ExchangeBrandService/GetExchangeBrand")
              .setHttpMethod("GET")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<GetExchangeBrandRequest>newBuilder()
                      .setPath(
                          "/v1/{name=networks/*/exchangeBrands/*}",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<GetExchangeBrandRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "name", request.getName());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<GetExchangeBrandRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(request -> null)
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<ExchangeBrand>newBuilder()
                      .setDefaultInstance(ExchangeBrand.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<ListExchangeBrandsRequest, ListExchangeBrandsResponse>
      listExchangeBrandsMethodDescriptor =
          ApiMethodDescriptor.<ListExchangeBrandsRequest, ListExchangeBrandsResponse>newBuilder()
              .setFullMethodName("google.ads.admanager.v1.ExchangeBrandService/ListExchangeBrands")
              .setHttpMethod("GET")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<ListExchangeBrandsRequest>newBuilder()
                      .setPath(
                          "/v1/{parent=networks/*}/exchangeBrands",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<ListExchangeBrandsRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "parent", request.getParent());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<ListExchangeBrandsRequest> serializer =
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
                  ProtoMessageResponseParser.<ListExchangeBrandsResponse>newBuilder()
                      .setDefaultInstance(ListExchangeBrandsResponse.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private final UnaryCallable<GetExchangeBrandRequest, ExchangeBrand> getExchangeBrandCallable;
  private final UnaryCallable<ListExchangeBrandsRequest, ListExchangeBrandsResponse>
      listExchangeBrandsCallable;
  private final UnaryCallable<ListExchangeBrandsRequest, ListExchangeBrandsPagedResponse>
      listExchangeBrandsPagedCallable;

  private final BackgroundResource backgroundResources;
  private final HttpJsonStubCallableFactory callableFactory;

  public static final HttpJsonExchangeBrandServiceStub create(
      ExchangeBrandServiceStubSettings settings) throws IOException {
    return new HttpJsonExchangeBrandServiceStub(settings, ClientContext.create(settings));
  }

  public static final HttpJsonExchangeBrandServiceStub create(ClientContext clientContext)
      throws IOException {
    return new HttpJsonExchangeBrandServiceStub(
        ExchangeBrandServiceStubSettings.newBuilder().build(), clientContext);
  }

  public static final HttpJsonExchangeBrandServiceStub create(
      ClientContext clientContext, HttpJsonStubCallableFactory callableFactory) throws IOException {
    return new HttpJsonExchangeBrandServiceStub(
        ExchangeBrandServiceStubSettings.newBuilder().build(), clientContext, callableFactory);
  }

  /**
   * Constructs an instance of HttpJsonExchangeBrandServiceStub, using the given settings. This is
   * protected so that it is easy to make a subclass, but otherwise, the static factory methods
   * should be preferred.
   */
  protected HttpJsonExchangeBrandServiceStub(
      ExchangeBrandServiceStubSettings settings, ClientContext clientContext) throws IOException {
    this(settings, clientContext, new HttpJsonExchangeBrandServiceCallableFactory());
  }

  /**
   * Constructs an instance of HttpJsonExchangeBrandServiceStub, using the given settings. This is
   * protected so that it is easy to make a subclass, but otherwise, the static factory methods
   * should be preferred.
   */
  protected HttpJsonExchangeBrandServiceStub(
      ExchangeBrandServiceStubSettings settings,
      ClientContext clientContext,
      HttpJsonStubCallableFactory callableFactory)
      throws IOException {
    this.callableFactory = callableFactory;

    HttpJsonCallSettings<GetExchangeBrandRequest, ExchangeBrand> getExchangeBrandTransportSettings =
        HttpJsonCallSettings.<GetExchangeBrandRequest, ExchangeBrand>newBuilder()
            .setMethodDescriptor(getExchangeBrandMethodDescriptor)
            .setTypeRegistry(typeRegistry)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  builder.add("name", String.valueOf(request.getName()));
                  return builder.build();
                })
            .setResourceNameExtractor(request -> request.getName())
            .build();
    HttpJsonCallSettings<ListExchangeBrandsRequest, ListExchangeBrandsResponse>
        listExchangeBrandsTransportSettings =
            HttpJsonCallSettings.<ListExchangeBrandsRequest, ListExchangeBrandsResponse>newBuilder()
                .setMethodDescriptor(listExchangeBrandsMethodDescriptor)
                .setTypeRegistry(typeRegistry)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("parent", String.valueOf(request.getParent()));
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getParent())
                .build();

    this.getExchangeBrandCallable =
        callableFactory.createUnaryCallable(
            getExchangeBrandTransportSettings, settings.getExchangeBrandSettings(), clientContext);
    this.listExchangeBrandsCallable =
        callableFactory.createUnaryCallable(
            listExchangeBrandsTransportSettings,
            settings.listExchangeBrandsSettings(),
            clientContext);
    this.listExchangeBrandsPagedCallable =
        callableFactory.createPagedCallable(
            listExchangeBrandsTransportSettings,
            settings.listExchangeBrandsSettings(),
            clientContext);

    this.backgroundResources =
        new BackgroundResourceAggregation(clientContext.getBackgroundResources());
  }

  @InternalApi
  public static List<ApiMethodDescriptor> getMethodDescriptors() {
    List<ApiMethodDescriptor> methodDescriptors = new ArrayList<>();
    methodDescriptors.add(getExchangeBrandMethodDescriptor);
    methodDescriptors.add(listExchangeBrandsMethodDescriptor);
    return methodDescriptors;
  }

  @Override
  public UnaryCallable<GetExchangeBrandRequest, ExchangeBrand> getExchangeBrandCallable() {
    return getExchangeBrandCallable;
  }

  @Override
  public UnaryCallable<ListExchangeBrandsRequest, ListExchangeBrandsResponse>
      listExchangeBrandsCallable() {
    return listExchangeBrandsCallable;
  }

  @Override
  public UnaryCallable<ListExchangeBrandsRequest, ListExchangeBrandsPagedResponse>
      listExchangeBrandsPagedCallable() {
    return listExchangeBrandsPagedCallable;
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

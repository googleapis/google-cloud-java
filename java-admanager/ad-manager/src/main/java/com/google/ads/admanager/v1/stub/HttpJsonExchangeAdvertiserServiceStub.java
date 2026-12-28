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

import static com.google.ads.admanager.v1.ExchangeAdvertiserServiceClient.ListExchangeAdvertisersPagedResponse;

import com.google.ads.admanager.v1.ExchangeAdvertiser;
import com.google.ads.admanager.v1.GetExchangeAdvertiserRequest;
import com.google.ads.admanager.v1.ListExchangeAdvertisersRequest;
import com.google.ads.admanager.v1.ListExchangeAdvertisersResponse;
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
 * REST stub implementation for the ExchangeAdvertiserService service API.
 *
 * <p>This class is for advanced usage and reflects the underlying API directly.
 */
@NullMarked
@Generated("by gapic-generator-java")
public class HttpJsonExchangeAdvertiserServiceStub extends ExchangeAdvertiserServiceStub {
  private static final TypeRegistry typeRegistry = TypeRegistry.newBuilder().build();

  private static final ApiMethodDescriptor<GetExchangeAdvertiserRequest, ExchangeAdvertiser>
      getExchangeAdvertiserMethodDescriptor =
          ApiMethodDescriptor.<GetExchangeAdvertiserRequest, ExchangeAdvertiser>newBuilder()
              .setFullMethodName(
                  "google.ads.admanager.v1.ExchangeAdvertiserService/GetExchangeAdvertiser")
              .setHttpMethod("GET")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<GetExchangeAdvertiserRequest>newBuilder()
                      .setPath(
                          "/v1/{name=networks/*/exchangeAdvertisers/*}",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<GetExchangeAdvertiserRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "name", request.getName());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<GetExchangeAdvertiserRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(request -> null)
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<ExchangeAdvertiser>newBuilder()
                      .setDefaultInstance(ExchangeAdvertiser.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<
          ListExchangeAdvertisersRequest, ListExchangeAdvertisersResponse>
      listExchangeAdvertisersMethodDescriptor =
          ApiMethodDescriptor
              .<ListExchangeAdvertisersRequest, ListExchangeAdvertisersResponse>newBuilder()
              .setFullMethodName(
                  "google.ads.admanager.v1.ExchangeAdvertiserService/ListExchangeAdvertisers")
              .setHttpMethod("GET")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<ListExchangeAdvertisersRequest>newBuilder()
                      .setPath(
                          "/v1/{parent=networks/*}/exchangeAdvertisers",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<ListExchangeAdvertisersRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "parent", request.getParent());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<ListExchangeAdvertisersRequest> serializer =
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
                  ProtoMessageResponseParser.<ListExchangeAdvertisersResponse>newBuilder()
                      .setDefaultInstance(ListExchangeAdvertisersResponse.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private final UnaryCallable<GetExchangeAdvertiserRequest, ExchangeAdvertiser>
      getExchangeAdvertiserCallable;
  private final UnaryCallable<ListExchangeAdvertisersRequest, ListExchangeAdvertisersResponse>
      listExchangeAdvertisersCallable;
  private final UnaryCallable<ListExchangeAdvertisersRequest, ListExchangeAdvertisersPagedResponse>
      listExchangeAdvertisersPagedCallable;

  private final BackgroundResource backgroundResources;
  private final HttpJsonStubCallableFactory callableFactory;

  public static final HttpJsonExchangeAdvertiserServiceStub create(
      ExchangeAdvertiserServiceStubSettings settings) throws IOException {
    return new HttpJsonExchangeAdvertiserServiceStub(settings, ClientContext.create(settings));
  }

  public static final HttpJsonExchangeAdvertiserServiceStub create(ClientContext clientContext)
      throws IOException {
    return new HttpJsonExchangeAdvertiserServiceStub(
        ExchangeAdvertiserServiceStubSettings.newBuilder().build(), clientContext);
  }

  public static final HttpJsonExchangeAdvertiserServiceStub create(
      ClientContext clientContext, HttpJsonStubCallableFactory callableFactory) throws IOException {
    return new HttpJsonExchangeAdvertiserServiceStub(
        ExchangeAdvertiserServiceStubSettings.newBuilder().build(), clientContext, callableFactory);
  }

  /**
   * Constructs an instance of HttpJsonExchangeAdvertiserServiceStub, using the given settings. This
   * is protected so that it is easy to make a subclass, but otherwise, the static factory methods
   * should be preferred.
   */
  protected HttpJsonExchangeAdvertiserServiceStub(
      ExchangeAdvertiserServiceStubSettings settings, ClientContext clientContext)
      throws IOException {
    this(settings, clientContext, new HttpJsonExchangeAdvertiserServiceCallableFactory());
  }

  /**
   * Constructs an instance of HttpJsonExchangeAdvertiserServiceStub, using the given settings. This
   * is protected so that it is easy to make a subclass, but otherwise, the static factory methods
   * should be preferred.
   */
  protected HttpJsonExchangeAdvertiserServiceStub(
      ExchangeAdvertiserServiceStubSettings settings,
      ClientContext clientContext,
      HttpJsonStubCallableFactory callableFactory)
      throws IOException {
    this.callableFactory = callableFactory;

    HttpJsonCallSettings<GetExchangeAdvertiserRequest, ExchangeAdvertiser>
        getExchangeAdvertiserTransportSettings =
            HttpJsonCallSettings.<GetExchangeAdvertiserRequest, ExchangeAdvertiser>newBuilder()
                .setMethodDescriptor(getExchangeAdvertiserMethodDescriptor)
                .setTypeRegistry(typeRegistry)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("name", String.valueOf(request.getName()));
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getName())
                .build();
    HttpJsonCallSettings<ListExchangeAdvertisersRequest, ListExchangeAdvertisersResponse>
        listExchangeAdvertisersTransportSettings =
            HttpJsonCallSettings
                .<ListExchangeAdvertisersRequest, ListExchangeAdvertisersResponse>newBuilder()
                .setMethodDescriptor(listExchangeAdvertisersMethodDescriptor)
                .setTypeRegistry(typeRegistry)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("parent", String.valueOf(request.getParent()));
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getParent())
                .build();

    this.getExchangeAdvertiserCallable =
        callableFactory.createUnaryCallable(
            getExchangeAdvertiserTransportSettings,
            settings.getExchangeAdvertiserSettings(),
            clientContext);
    this.listExchangeAdvertisersCallable =
        callableFactory.createUnaryCallable(
            listExchangeAdvertisersTransportSettings,
            settings.listExchangeAdvertisersSettings(),
            clientContext);
    this.listExchangeAdvertisersPagedCallable =
        callableFactory.createPagedCallable(
            listExchangeAdvertisersTransportSettings,
            settings.listExchangeAdvertisersSettings(),
            clientContext);

    this.backgroundResources =
        new BackgroundResourceAggregation(clientContext.getBackgroundResources());
  }

  @InternalApi
  public static List<ApiMethodDescriptor> getMethodDescriptors() {
    List<ApiMethodDescriptor> methodDescriptors = new ArrayList<>();
    methodDescriptors.add(getExchangeAdvertiserMethodDescriptor);
    methodDescriptors.add(listExchangeAdvertisersMethodDescriptor);
    return methodDescriptors;
  }

  @Override
  public UnaryCallable<GetExchangeAdvertiserRequest, ExchangeAdvertiser>
      getExchangeAdvertiserCallable() {
    return getExchangeAdvertiserCallable;
  }

  @Override
  public UnaryCallable<ListExchangeAdvertisersRequest, ListExchangeAdvertisersResponse>
      listExchangeAdvertisersCallable() {
    return listExchangeAdvertisersCallable;
  }

  @Override
  public UnaryCallable<ListExchangeAdvertisersRequest, ListExchangeAdvertisersPagedResponse>
      listExchangeAdvertisersPagedCallable() {
    return listExchangeAdvertisersPagedCallable;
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

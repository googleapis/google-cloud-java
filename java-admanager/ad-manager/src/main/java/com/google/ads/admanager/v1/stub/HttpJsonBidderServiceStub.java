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

import static com.google.ads.admanager.v1.BidderServiceClient.ListBiddersPagedResponse;

import com.google.ads.admanager.v1.Bidder;
import com.google.ads.admanager.v1.GetBidderRequest;
import com.google.ads.admanager.v1.ListBiddersRequest;
import com.google.ads.admanager.v1.ListBiddersResponse;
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
 * REST stub implementation for the BidderService service API.
 *
 * <p>This class is for advanced usage and reflects the underlying API directly.
 */
@NullMarked
@Generated("by gapic-generator-java")
public class HttpJsonBidderServiceStub extends BidderServiceStub {
  private static final TypeRegistry typeRegistry = TypeRegistry.newBuilder().build();

  private static final ApiMethodDescriptor<GetBidderRequest, Bidder> getBidderMethodDescriptor =
      ApiMethodDescriptor.<GetBidderRequest, Bidder>newBuilder()
          .setFullMethodName("google.ads.admanager.v1.BidderService/GetBidder")
          .setHttpMethod("GET")
          .setType(ApiMethodDescriptor.MethodType.UNARY)
          .setRequestFormatter(
              ProtoMessageRequestFormatter.<GetBidderRequest>newBuilder()
                  .setPath(
                      "/v1/{name=networks/*/bidders/*}",
                      request -> {
                        Map<String, String> fields = new HashMap<>();
                        ProtoRestSerializer<GetBidderRequest> serializer =
                            ProtoRestSerializer.create();
                        serializer.putPathParam(fields, "name", request.getName());
                        return fields;
                      })
                  .setQueryParamsExtractor(
                      request -> {
                        Map<String, List<String>> fields = new HashMap<>();
                        ProtoRestSerializer<GetBidderRequest> serializer =
                            ProtoRestSerializer.create();
                        serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                        return fields;
                      })
                  .setRequestBodyExtractor(request -> null)
                  .build())
          .setResponseParser(
              ProtoMessageResponseParser.<Bidder>newBuilder()
                  .setDefaultInstance(Bidder.getDefaultInstance())
                  .setDefaultTypeRegistry(typeRegistry)
                  .build())
          .build();

  private static final ApiMethodDescriptor<ListBiddersRequest, ListBiddersResponse>
      listBiddersMethodDescriptor =
          ApiMethodDescriptor.<ListBiddersRequest, ListBiddersResponse>newBuilder()
              .setFullMethodName("google.ads.admanager.v1.BidderService/ListBidders")
              .setHttpMethod("GET")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<ListBiddersRequest>newBuilder()
                      .setPath(
                          "/v1/{parent=networks/*}/bidders",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<ListBiddersRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "parent", request.getParent());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<ListBiddersRequest> serializer =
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
                  ProtoMessageResponseParser.<ListBiddersResponse>newBuilder()
                      .setDefaultInstance(ListBiddersResponse.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private final UnaryCallable<GetBidderRequest, Bidder> getBidderCallable;
  private final UnaryCallable<ListBiddersRequest, ListBiddersResponse> listBiddersCallable;
  private final UnaryCallable<ListBiddersRequest, ListBiddersPagedResponse>
      listBiddersPagedCallable;

  private final BackgroundResource backgroundResources;
  private final HttpJsonStubCallableFactory callableFactory;

  public static final HttpJsonBidderServiceStub create(BidderServiceStubSettings settings)
      throws IOException {
    return new HttpJsonBidderServiceStub(settings, ClientContext.create(settings));
  }

  public static final HttpJsonBidderServiceStub create(ClientContext clientContext)
      throws IOException {
    return new HttpJsonBidderServiceStub(
        BidderServiceStubSettings.newBuilder().build(), clientContext);
  }

  public static final HttpJsonBidderServiceStub create(
      ClientContext clientContext, HttpJsonStubCallableFactory callableFactory) throws IOException {
    return new HttpJsonBidderServiceStub(
        BidderServiceStubSettings.newBuilder().build(), clientContext, callableFactory);
  }

  /**
   * Constructs an instance of HttpJsonBidderServiceStub, using the given settings. This is
   * protected so that it is easy to make a subclass, but otherwise, the static factory methods
   * should be preferred.
   */
  protected HttpJsonBidderServiceStub(
      BidderServiceStubSettings settings, ClientContext clientContext) throws IOException {
    this(settings, clientContext, new HttpJsonBidderServiceCallableFactory());
  }

  /**
   * Constructs an instance of HttpJsonBidderServiceStub, using the given settings. This is
   * protected so that it is easy to make a subclass, but otherwise, the static factory methods
   * should be preferred.
   */
  protected HttpJsonBidderServiceStub(
      BidderServiceStubSettings settings,
      ClientContext clientContext,
      HttpJsonStubCallableFactory callableFactory)
      throws IOException {
    this.callableFactory = callableFactory;

    HttpJsonCallSettings<GetBidderRequest, Bidder> getBidderTransportSettings =
        HttpJsonCallSettings.<GetBidderRequest, Bidder>newBuilder()
            .setMethodDescriptor(getBidderMethodDescriptor)
            .setTypeRegistry(typeRegistry)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  builder.add("name", String.valueOf(request.getName()));
                  return builder.build();
                })
            .setResourceNameExtractor(request -> request.getName())
            .build();
    HttpJsonCallSettings<ListBiddersRequest, ListBiddersResponse> listBiddersTransportSettings =
        HttpJsonCallSettings.<ListBiddersRequest, ListBiddersResponse>newBuilder()
            .setMethodDescriptor(listBiddersMethodDescriptor)
            .setTypeRegistry(typeRegistry)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  builder.add("parent", String.valueOf(request.getParent()));
                  return builder.build();
                })
            .setResourceNameExtractor(request -> request.getParent())
            .build();

    this.getBidderCallable =
        callableFactory.createUnaryCallable(
            getBidderTransportSettings, settings.getBidderSettings(), clientContext);
    this.listBiddersCallable =
        callableFactory.createUnaryCallable(
            listBiddersTransportSettings, settings.listBiddersSettings(), clientContext);
    this.listBiddersPagedCallable =
        callableFactory.createPagedCallable(
            listBiddersTransportSettings, settings.listBiddersSettings(), clientContext);

    this.backgroundResources =
        new BackgroundResourceAggregation(clientContext.getBackgroundResources());
  }

  @InternalApi
  public static List<ApiMethodDescriptor> getMethodDescriptors() {
    List<ApiMethodDescriptor> methodDescriptors = new ArrayList<>();
    methodDescriptors.add(getBidderMethodDescriptor);
    methodDescriptors.add(listBiddersMethodDescriptor);
    return methodDescriptors;
  }

  @Override
  public UnaryCallable<GetBidderRequest, Bidder> getBidderCallable() {
    return getBidderCallable;
  }

  @Override
  public UnaryCallable<ListBiddersRequest, ListBiddersResponse> listBiddersCallable() {
    return listBiddersCallable;
  }

  @Override
  public UnaryCallable<ListBiddersRequest, ListBiddersPagedResponse> listBiddersPagedCallable() {
    return listBiddersPagedCallable;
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

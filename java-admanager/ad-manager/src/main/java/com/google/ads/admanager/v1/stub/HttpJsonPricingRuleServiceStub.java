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

import static com.google.ads.admanager.v1.PricingRuleServiceClient.ListPricingRulesPagedResponse;

import com.google.ads.admanager.v1.BatchActivatePricingRulesRequest;
import com.google.ads.admanager.v1.BatchActivatePricingRulesResponse;
import com.google.ads.admanager.v1.BatchDeactivatePricingRulesRequest;
import com.google.ads.admanager.v1.BatchDeactivatePricingRulesResponse;
import com.google.ads.admanager.v1.BatchEnableTargetCpmPricingRulesRequest;
import com.google.ads.admanager.v1.BatchEnableTargetCpmPricingRulesResponse;
import com.google.ads.admanager.v1.CreatePricingRuleRequest;
import com.google.ads.admanager.v1.GetPricingRuleRequest;
import com.google.ads.admanager.v1.ListPricingRulesRequest;
import com.google.ads.admanager.v1.ListPricingRulesResponse;
import com.google.ads.admanager.v1.PricingRule;
import com.google.ads.admanager.v1.UpdatePricingRuleRequest;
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
 * REST stub implementation for the PricingRuleService service API.
 *
 * <p>This class is for advanced usage and reflects the underlying API directly.
 */
@NullMarked
@Generated("by gapic-generator-java")
public class HttpJsonPricingRuleServiceStub extends PricingRuleServiceStub {
  private static final TypeRegistry typeRegistry = TypeRegistry.newBuilder().build();

  private static final ApiMethodDescriptor<GetPricingRuleRequest, PricingRule>
      getPricingRuleMethodDescriptor =
          ApiMethodDescriptor.<GetPricingRuleRequest, PricingRule>newBuilder()
              .setFullMethodName("google.ads.admanager.v1.PricingRuleService/GetPricingRule")
              .setHttpMethod("GET")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<GetPricingRuleRequest>newBuilder()
                      .setPath(
                          "/v1/{name=networks/*/pricingRules/*}",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<GetPricingRuleRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "name", request.getName());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<GetPricingRuleRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(request -> null)
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<PricingRule>newBuilder()
                      .setDefaultInstance(PricingRule.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<ListPricingRulesRequest, ListPricingRulesResponse>
      listPricingRulesMethodDescriptor =
          ApiMethodDescriptor.<ListPricingRulesRequest, ListPricingRulesResponse>newBuilder()
              .setFullMethodName("google.ads.admanager.v1.PricingRuleService/ListPricingRules")
              .setHttpMethod("GET")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<ListPricingRulesRequest>newBuilder()
                      .setPath(
                          "/v1/{parent=networks/*}/pricingRules",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<ListPricingRulesRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "parent", request.getParent());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<ListPricingRulesRequest> serializer =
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
                  ProtoMessageResponseParser.<ListPricingRulesResponse>newBuilder()
                      .setDefaultInstance(ListPricingRulesResponse.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<CreatePricingRuleRequest, PricingRule>
      createPricingRuleMethodDescriptor =
          ApiMethodDescriptor.<CreatePricingRuleRequest, PricingRule>newBuilder()
              .setFullMethodName("google.ads.admanager.v1.PricingRuleService/CreatePricingRule")
              .setHttpMethod("POST")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<CreatePricingRuleRequest>newBuilder()
                      .setPath(
                          "/v1/{parent=networks/*}/pricingRules",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<CreatePricingRuleRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "parent", request.getParent());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<CreatePricingRuleRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(
                          request ->
                              ProtoRestSerializer.create()
                                  .toBody("pricingRule", request.getPricingRule(), true))
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<PricingRule>newBuilder()
                      .setDefaultInstance(PricingRule.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<UpdatePricingRuleRequest, PricingRule>
      updatePricingRuleMethodDescriptor =
          ApiMethodDescriptor.<UpdatePricingRuleRequest, PricingRule>newBuilder()
              .setFullMethodName("google.ads.admanager.v1.PricingRuleService/UpdatePricingRule")
              .setHttpMethod("PATCH")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<UpdatePricingRuleRequest>newBuilder()
                      .setPath(
                          "/v1/{pricingRule.name=networks/*/pricingRules/*}",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<UpdatePricingRuleRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(
                                fields, "pricingRule.name", request.getPricingRule().getName());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<UpdatePricingRuleRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "updateMask", request.getUpdateMask());
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(
                          request ->
                              ProtoRestSerializer.create()
                                  .toBody("pricingRule", request.getPricingRule(), true))
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<PricingRule>newBuilder()
                      .setDefaultInstance(PricingRule.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<
          BatchActivatePricingRulesRequest, BatchActivatePricingRulesResponse>
      batchActivatePricingRulesMethodDescriptor =
          ApiMethodDescriptor
              .<BatchActivatePricingRulesRequest, BatchActivatePricingRulesResponse>newBuilder()
              .setFullMethodName(
                  "google.ads.admanager.v1.PricingRuleService/BatchActivatePricingRules")
              .setHttpMethod("POST")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<BatchActivatePricingRulesRequest>newBuilder()
                      .setPath(
                          "/v1/{parent=networks/*}/pricingRules:batchActivate",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<BatchActivatePricingRulesRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "parent", request.getParent());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<BatchActivatePricingRulesRequest> serializer =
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
                  ProtoMessageResponseParser.<BatchActivatePricingRulesResponse>newBuilder()
                      .setDefaultInstance(BatchActivatePricingRulesResponse.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<
          BatchDeactivatePricingRulesRequest, BatchDeactivatePricingRulesResponse>
      batchDeactivatePricingRulesMethodDescriptor =
          ApiMethodDescriptor
              .<BatchDeactivatePricingRulesRequest, BatchDeactivatePricingRulesResponse>newBuilder()
              .setFullMethodName(
                  "google.ads.admanager.v1.PricingRuleService/BatchDeactivatePricingRules")
              .setHttpMethod("POST")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<BatchDeactivatePricingRulesRequest>newBuilder()
                      .setPath(
                          "/v1/{parent=networks/*}/pricingRules:batchDeactivate",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<BatchDeactivatePricingRulesRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "parent", request.getParent());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<BatchDeactivatePricingRulesRequest> serializer =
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
                  ProtoMessageResponseParser.<BatchDeactivatePricingRulesResponse>newBuilder()
                      .setDefaultInstance(BatchDeactivatePricingRulesResponse.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<
          BatchEnableTargetCpmPricingRulesRequest, BatchEnableTargetCpmPricingRulesResponse>
      batchEnableTargetCpmPricingRulesMethodDescriptor =
          ApiMethodDescriptor
              .<BatchEnableTargetCpmPricingRulesRequest, BatchEnableTargetCpmPricingRulesResponse>
                  newBuilder()
              .setFullMethodName(
                  "google.ads.admanager.v1.PricingRuleService/BatchEnableTargetCpmPricingRules")
              .setHttpMethod("POST")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<BatchEnableTargetCpmPricingRulesRequest>newBuilder()
                      .setPath(
                          "/v1/{parent=networks/*}/pricingRules:batchEnableTargetCpm",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<BatchEnableTargetCpmPricingRulesRequest>
                                serializer = ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "parent", request.getParent());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<BatchEnableTargetCpmPricingRulesRequest>
                                serializer = ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(
                          request ->
                              ProtoRestSerializer.create()
                                  .toBody("*", request.toBuilder().clearParent().build(), true))
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<BatchEnableTargetCpmPricingRulesResponse>newBuilder()
                      .setDefaultInstance(
                          BatchEnableTargetCpmPricingRulesResponse.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private final UnaryCallable<GetPricingRuleRequest, PricingRule> getPricingRuleCallable;
  private final UnaryCallable<ListPricingRulesRequest, ListPricingRulesResponse>
      listPricingRulesCallable;
  private final UnaryCallable<ListPricingRulesRequest, ListPricingRulesPagedResponse>
      listPricingRulesPagedCallable;
  private final UnaryCallable<CreatePricingRuleRequest, PricingRule> createPricingRuleCallable;
  private final UnaryCallable<UpdatePricingRuleRequest, PricingRule> updatePricingRuleCallable;
  private final UnaryCallable<BatchActivatePricingRulesRequest, BatchActivatePricingRulesResponse>
      batchActivatePricingRulesCallable;
  private final UnaryCallable<
          BatchDeactivatePricingRulesRequest, BatchDeactivatePricingRulesResponse>
      batchDeactivatePricingRulesCallable;
  private final UnaryCallable<
          BatchEnableTargetCpmPricingRulesRequest, BatchEnableTargetCpmPricingRulesResponse>
      batchEnableTargetCpmPricingRulesCallable;

  private final BackgroundResource backgroundResources;
  private final HttpJsonStubCallableFactory callableFactory;

  public static final HttpJsonPricingRuleServiceStub create(PricingRuleServiceStubSettings settings)
      throws IOException {
    return new HttpJsonPricingRuleServiceStub(settings, ClientContext.create(settings));
  }

  public static final HttpJsonPricingRuleServiceStub create(ClientContext clientContext)
      throws IOException {
    return new HttpJsonPricingRuleServiceStub(
        PricingRuleServiceStubSettings.newBuilder().build(), clientContext);
  }

  public static final HttpJsonPricingRuleServiceStub create(
      ClientContext clientContext, HttpJsonStubCallableFactory callableFactory) throws IOException {
    return new HttpJsonPricingRuleServiceStub(
        PricingRuleServiceStubSettings.newBuilder().build(), clientContext, callableFactory);
  }

  /**
   * Constructs an instance of HttpJsonPricingRuleServiceStub, using the given settings. This is
   * protected so that it is easy to make a subclass, but otherwise, the static factory methods
   * should be preferred.
   */
  protected HttpJsonPricingRuleServiceStub(
      PricingRuleServiceStubSettings settings, ClientContext clientContext) throws IOException {
    this(settings, clientContext, new HttpJsonPricingRuleServiceCallableFactory());
  }

  /**
   * Constructs an instance of HttpJsonPricingRuleServiceStub, using the given settings. This is
   * protected so that it is easy to make a subclass, but otherwise, the static factory methods
   * should be preferred.
   */
  protected HttpJsonPricingRuleServiceStub(
      PricingRuleServiceStubSettings settings,
      ClientContext clientContext,
      HttpJsonStubCallableFactory callableFactory)
      throws IOException {
    this.callableFactory = callableFactory;

    HttpJsonCallSettings<GetPricingRuleRequest, PricingRule> getPricingRuleTransportSettings =
        HttpJsonCallSettings.<GetPricingRuleRequest, PricingRule>newBuilder()
            .setMethodDescriptor(getPricingRuleMethodDescriptor)
            .setTypeRegistry(typeRegistry)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  builder.add("name", String.valueOf(request.getName()));
                  return builder.build();
                })
            .setResourceNameExtractor(request -> request.getName())
            .build();
    HttpJsonCallSettings<ListPricingRulesRequest, ListPricingRulesResponse>
        listPricingRulesTransportSettings =
            HttpJsonCallSettings.<ListPricingRulesRequest, ListPricingRulesResponse>newBuilder()
                .setMethodDescriptor(listPricingRulesMethodDescriptor)
                .setTypeRegistry(typeRegistry)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("parent", String.valueOf(request.getParent()));
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getParent())
                .build();
    HttpJsonCallSettings<CreatePricingRuleRequest, PricingRule> createPricingRuleTransportSettings =
        HttpJsonCallSettings.<CreatePricingRuleRequest, PricingRule>newBuilder()
            .setMethodDescriptor(createPricingRuleMethodDescriptor)
            .setTypeRegistry(typeRegistry)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  builder.add("parent", String.valueOf(request.getParent()));
                  return builder.build();
                })
            .setResourceNameExtractor(request -> request.getParent())
            .build();
    HttpJsonCallSettings<UpdatePricingRuleRequest, PricingRule> updatePricingRuleTransportSettings =
        HttpJsonCallSettings.<UpdatePricingRuleRequest, PricingRule>newBuilder()
            .setMethodDescriptor(updatePricingRuleMethodDescriptor)
            .setTypeRegistry(typeRegistry)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  builder.add(
                      "pricing_rule.name", String.valueOf(request.getPricingRule().getName()));
                  return builder.build();
                })
            .build();
    HttpJsonCallSettings<BatchActivatePricingRulesRequest, BatchActivatePricingRulesResponse>
        batchActivatePricingRulesTransportSettings =
            HttpJsonCallSettings
                .<BatchActivatePricingRulesRequest, BatchActivatePricingRulesResponse>newBuilder()
                .setMethodDescriptor(batchActivatePricingRulesMethodDescriptor)
                .setTypeRegistry(typeRegistry)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("parent", String.valueOf(request.getParent()));
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getParent())
                .build();
    HttpJsonCallSettings<BatchDeactivatePricingRulesRequest, BatchDeactivatePricingRulesResponse>
        batchDeactivatePricingRulesTransportSettings =
            HttpJsonCallSettings
                .<BatchDeactivatePricingRulesRequest, BatchDeactivatePricingRulesResponse>
                    newBuilder()
                .setMethodDescriptor(batchDeactivatePricingRulesMethodDescriptor)
                .setTypeRegistry(typeRegistry)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("parent", String.valueOf(request.getParent()));
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getParent())
                .build();
    HttpJsonCallSettings<
            BatchEnableTargetCpmPricingRulesRequest, BatchEnableTargetCpmPricingRulesResponse>
        batchEnableTargetCpmPricingRulesTransportSettings =
            HttpJsonCallSettings
                .<BatchEnableTargetCpmPricingRulesRequest, BatchEnableTargetCpmPricingRulesResponse>
                    newBuilder()
                .setMethodDescriptor(batchEnableTargetCpmPricingRulesMethodDescriptor)
                .setTypeRegistry(typeRegistry)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("parent", String.valueOf(request.getParent()));
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getParent())
                .build();

    this.getPricingRuleCallable =
        callableFactory.createUnaryCallable(
            getPricingRuleTransportSettings, settings.getPricingRuleSettings(), clientContext);
    this.listPricingRulesCallable =
        callableFactory.createUnaryCallable(
            listPricingRulesTransportSettings, settings.listPricingRulesSettings(), clientContext);
    this.listPricingRulesPagedCallable =
        callableFactory.createPagedCallable(
            listPricingRulesTransportSettings, settings.listPricingRulesSettings(), clientContext);
    this.createPricingRuleCallable =
        callableFactory.createUnaryCallable(
            createPricingRuleTransportSettings,
            settings.createPricingRuleSettings(),
            clientContext);
    this.updatePricingRuleCallable =
        callableFactory.createUnaryCallable(
            updatePricingRuleTransportSettings,
            settings.updatePricingRuleSettings(),
            clientContext);
    this.batchActivatePricingRulesCallable =
        callableFactory.createUnaryCallable(
            batchActivatePricingRulesTransportSettings,
            settings.batchActivatePricingRulesSettings(),
            clientContext);
    this.batchDeactivatePricingRulesCallable =
        callableFactory.createUnaryCallable(
            batchDeactivatePricingRulesTransportSettings,
            settings.batchDeactivatePricingRulesSettings(),
            clientContext);
    this.batchEnableTargetCpmPricingRulesCallable =
        callableFactory.createUnaryCallable(
            batchEnableTargetCpmPricingRulesTransportSettings,
            settings.batchEnableTargetCpmPricingRulesSettings(),
            clientContext);

    this.backgroundResources =
        new BackgroundResourceAggregation(clientContext.getBackgroundResources());
  }

  @InternalApi
  public static List<ApiMethodDescriptor> getMethodDescriptors() {
    List<ApiMethodDescriptor> methodDescriptors = new ArrayList<>();
    methodDescriptors.add(getPricingRuleMethodDescriptor);
    methodDescriptors.add(listPricingRulesMethodDescriptor);
    methodDescriptors.add(createPricingRuleMethodDescriptor);
    methodDescriptors.add(updatePricingRuleMethodDescriptor);
    methodDescriptors.add(batchActivatePricingRulesMethodDescriptor);
    methodDescriptors.add(batchDeactivatePricingRulesMethodDescriptor);
    methodDescriptors.add(batchEnableTargetCpmPricingRulesMethodDescriptor);
    return methodDescriptors;
  }

  @Override
  public UnaryCallable<GetPricingRuleRequest, PricingRule> getPricingRuleCallable() {
    return getPricingRuleCallable;
  }

  @Override
  public UnaryCallable<ListPricingRulesRequest, ListPricingRulesResponse>
      listPricingRulesCallable() {
    return listPricingRulesCallable;
  }

  @Override
  public UnaryCallable<ListPricingRulesRequest, ListPricingRulesPagedResponse>
      listPricingRulesPagedCallable() {
    return listPricingRulesPagedCallable;
  }

  @Override
  public UnaryCallable<CreatePricingRuleRequest, PricingRule> createPricingRuleCallable() {
    return createPricingRuleCallable;
  }

  @Override
  public UnaryCallable<UpdatePricingRuleRequest, PricingRule> updatePricingRuleCallable() {
    return updatePricingRuleCallable;
  }

  @Override
  public UnaryCallable<BatchActivatePricingRulesRequest, BatchActivatePricingRulesResponse>
      batchActivatePricingRulesCallable() {
    return batchActivatePricingRulesCallable;
  }

  @Override
  public UnaryCallable<BatchDeactivatePricingRulesRequest, BatchDeactivatePricingRulesResponse>
      batchDeactivatePricingRulesCallable() {
    return batchDeactivatePricingRulesCallable;
  }

  @Override
  public UnaryCallable<
          BatchEnableTargetCpmPricingRulesRequest, BatchEnableTargetCpmPricingRulesResponse>
      batchEnableTargetCpmPricingRulesCallable() {
    return batchEnableTargetCpmPricingRulesCallable;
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

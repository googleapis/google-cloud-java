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

import static com.google.ads.admanager.v1.ProposalLineItemServiceClient.ListProposalLineItemsPagedResponse;

import com.google.ads.admanager.v1.BatchArchiveProposalLineItemsRequest;
import com.google.ads.admanager.v1.BatchArchiveProposalLineItemsResponse;
import com.google.ads.admanager.v1.BatchCreateProposalLineItemsRequest;
import com.google.ads.admanager.v1.BatchCreateProposalLineItemsResponse;
import com.google.ads.admanager.v1.BatchPauseProposalLineItemsRequest;
import com.google.ads.admanager.v1.BatchPauseProposalLineItemsResponse;
import com.google.ads.admanager.v1.BatchReleaseProposalLineItemsRequest;
import com.google.ads.admanager.v1.BatchReleaseProposalLineItemsResponse;
import com.google.ads.admanager.v1.BatchReserveProposalLineItemsRequest;
import com.google.ads.admanager.v1.BatchReserveProposalLineItemsResponse;
import com.google.ads.admanager.v1.BatchResumeProposalLineItemsRequest;
import com.google.ads.admanager.v1.BatchResumeProposalLineItemsResponse;
import com.google.ads.admanager.v1.BatchUnarchiveProposalLineItemsRequest;
import com.google.ads.admanager.v1.BatchUnarchiveProposalLineItemsResponse;
import com.google.ads.admanager.v1.BatchUpdateProposalLineItemsRequest;
import com.google.ads.admanager.v1.BatchUpdateProposalLineItemsResponse;
import com.google.ads.admanager.v1.CreateProposalLineItemRequest;
import com.google.ads.admanager.v1.GetProposalLineItemRequest;
import com.google.ads.admanager.v1.ListProposalLineItemsRequest;
import com.google.ads.admanager.v1.ListProposalLineItemsResponse;
import com.google.ads.admanager.v1.ProposalLineItem;
import com.google.ads.admanager.v1.UpdateProposalLineItemRequest;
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
 * REST stub implementation for the ProposalLineItemService service API.
 *
 * <p>This class is for advanced usage and reflects the underlying API directly.
 */
@NullMarked
@Generated("by gapic-generator-java")
public class HttpJsonProposalLineItemServiceStub extends ProposalLineItemServiceStub {
  private static final TypeRegistry typeRegistry = TypeRegistry.newBuilder().build();

  private static final ApiMethodDescriptor<GetProposalLineItemRequest, ProposalLineItem>
      getProposalLineItemMethodDescriptor =
          ApiMethodDescriptor.<GetProposalLineItemRequest, ProposalLineItem>newBuilder()
              .setFullMethodName(
                  "google.ads.admanager.v1.ProposalLineItemService/GetProposalLineItem")
              .setHttpMethod("GET")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<GetProposalLineItemRequest>newBuilder()
                      .setPath(
                          "/v1/{name=networks/*/proposalLineItems/*}",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<GetProposalLineItemRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "name", request.getName());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<GetProposalLineItemRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(request -> null)
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<ProposalLineItem>newBuilder()
                      .setDefaultInstance(ProposalLineItem.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<
          ListProposalLineItemsRequest, ListProposalLineItemsResponse>
      listProposalLineItemsMethodDescriptor =
          ApiMethodDescriptor
              .<ListProposalLineItemsRequest, ListProposalLineItemsResponse>newBuilder()
              .setFullMethodName(
                  "google.ads.admanager.v1.ProposalLineItemService/ListProposalLineItems")
              .setHttpMethod("GET")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<ListProposalLineItemsRequest>newBuilder()
                      .setPath(
                          "/v1/{parent=networks/*}/proposalLineItems",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<ListProposalLineItemsRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "parent", request.getParent());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<ListProposalLineItemsRequest> serializer =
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
                  ProtoMessageResponseParser.<ListProposalLineItemsResponse>newBuilder()
                      .setDefaultInstance(ListProposalLineItemsResponse.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<CreateProposalLineItemRequest, ProposalLineItem>
      createProposalLineItemMethodDescriptor =
          ApiMethodDescriptor.<CreateProposalLineItemRequest, ProposalLineItem>newBuilder()
              .setFullMethodName(
                  "google.ads.admanager.v1.ProposalLineItemService/CreateProposalLineItem")
              .setHttpMethod("POST")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<CreateProposalLineItemRequest>newBuilder()
                      .setPath(
                          "/v1/{parent=networks/*}/proposalLineItems",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<CreateProposalLineItemRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "parent", request.getParent());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<CreateProposalLineItemRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(
                          request ->
                              ProtoRestSerializer.create()
                                  .toBody("proposalLineItem", request.getProposalLineItem(), true))
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<ProposalLineItem>newBuilder()
                      .setDefaultInstance(ProposalLineItem.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<
          BatchCreateProposalLineItemsRequest, BatchCreateProposalLineItemsResponse>
      batchCreateProposalLineItemsMethodDescriptor =
          ApiMethodDescriptor
              .<BatchCreateProposalLineItemsRequest, BatchCreateProposalLineItemsResponse>
                  newBuilder()
              .setFullMethodName(
                  "google.ads.admanager.v1.ProposalLineItemService/BatchCreateProposalLineItems")
              .setHttpMethod("POST")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<BatchCreateProposalLineItemsRequest>newBuilder()
                      .setPath(
                          "/v1/{parent=networks/*}/proposalLineItems:batchCreate",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<BatchCreateProposalLineItemsRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "parent", request.getParent());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<BatchCreateProposalLineItemsRequest> serializer =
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
                  ProtoMessageResponseParser.<BatchCreateProposalLineItemsResponse>newBuilder()
                      .setDefaultInstance(BatchCreateProposalLineItemsResponse.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<UpdateProposalLineItemRequest, ProposalLineItem>
      updateProposalLineItemMethodDescriptor =
          ApiMethodDescriptor.<UpdateProposalLineItemRequest, ProposalLineItem>newBuilder()
              .setFullMethodName(
                  "google.ads.admanager.v1.ProposalLineItemService/UpdateProposalLineItem")
              .setHttpMethod("PATCH")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<UpdateProposalLineItemRequest>newBuilder()
                      .setPath(
                          "/v1/{proposalLineItem.name=networks/*/proposalLineItems/*}",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<UpdateProposalLineItemRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(
                                fields,
                                "proposalLineItem.name",
                                request.getProposalLineItem().getName());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<UpdateProposalLineItemRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "updateMask", request.getUpdateMask());
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(
                          request ->
                              ProtoRestSerializer.create()
                                  .toBody("proposalLineItem", request.getProposalLineItem(), true))
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<ProposalLineItem>newBuilder()
                      .setDefaultInstance(ProposalLineItem.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<
          BatchUpdateProposalLineItemsRequest, BatchUpdateProposalLineItemsResponse>
      batchUpdateProposalLineItemsMethodDescriptor =
          ApiMethodDescriptor
              .<BatchUpdateProposalLineItemsRequest, BatchUpdateProposalLineItemsResponse>
                  newBuilder()
              .setFullMethodName(
                  "google.ads.admanager.v1.ProposalLineItemService/BatchUpdateProposalLineItems")
              .setHttpMethod("POST")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<BatchUpdateProposalLineItemsRequest>newBuilder()
                      .setPath(
                          "/v1/{parent=networks/*}/proposalLineItems:batchUpdate",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<BatchUpdateProposalLineItemsRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "parent", request.getParent());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<BatchUpdateProposalLineItemsRequest> serializer =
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
                  ProtoMessageResponseParser.<BatchUpdateProposalLineItemsResponse>newBuilder()
                      .setDefaultInstance(BatchUpdateProposalLineItemsResponse.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<
          BatchArchiveProposalLineItemsRequest, BatchArchiveProposalLineItemsResponse>
      batchArchiveProposalLineItemsMethodDescriptor =
          ApiMethodDescriptor
              .<BatchArchiveProposalLineItemsRequest, BatchArchiveProposalLineItemsResponse>
                  newBuilder()
              .setFullMethodName(
                  "google.ads.admanager.v1.ProposalLineItemService/BatchArchiveProposalLineItems")
              .setHttpMethod("POST")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<BatchArchiveProposalLineItemsRequest>newBuilder()
                      .setPath(
                          "/v1/{parent=networks/*}/proposalLineItems:batchArchive",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<BatchArchiveProposalLineItemsRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "parent", request.getParent());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<BatchArchiveProposalLineItemsRequest> serializer =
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
                  ProtoMessageResponseParser.<BatchArchiveProposalLineItemsResponse>newBuilder()
                      .setDefaultInstance(
                          BatchArchiveProposalLineItemsResponse.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<
          BatchUnarchiveProposalLineItemsRequest, BatchUnarchiveProposalLineItemsResponse>
      batchUnarchiveProposalLineItemsMethodDescriptor =
          ApiMethodDescriptor
              .<BatchUnarchiveProposalLineItemsRequest, BatchUnarchiveProposalLineItemsResponse>
                  newBuilder()
              .setFullMethodName(
                  "google.ads.admanager.v1.ProposalLineItemService/BatchUnarchiveProposalLineItems")
              .setHttpMethod("POST")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<BatchUnarchiveProposalLineItemsRequest>newBuilder()
                      .setPath(
                          "/v1/{parent=networks/*}/proposalLineItems:batchUnarchive",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<BatchUnarchiveProposalLineItemsRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "parent", request.getParent());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<BatchUnarchiveProposalLineItemsRequest> serializer =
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
                  ProtoMessageResponseParser.<BatchUnarchiveProposalLineItemsResponse>newBuilder()
                      .setDefaultInstance(
                          BatchUnarchiveProposalLineItemsResponse.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<
          BatchReleaseProposalLineItemsRequest, BatchReleaseProposalLineItemsResponse>
      batchReleaseProposalLineItemsMethodDescriptor =
          ApiMethodDescriptor
              .<BatchReleaseProposalLineItemsRequest, BatchReleaseProposalLineItemsResponse>
                  newBuilder()
              .setFullMethodName(
                  "google.ads.admanager.v1.ProposalLineItemService/BatchReleaseProposalLineItems")
              .setHttpMethod("POST")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<BatchReleaseProposalLineItemsRequest>newBuilder()
                      .setPath(
                          "/v1/{parent=networks/*}/proposalLineItems:batchRelease",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<BatchReleaseProposalLineItemsRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "parent", request.getParent());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<BatchReleaseProposalLineItemsRequest> serializer =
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
                  ProtoMessageResponseParser.<BatchReleaseProposalLineItemsResponse>newBuilder()
                      .setDefaultInstance(
                          BatchReleaseProposalLineItemsResponse.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<
          BatchPauseProposalLineItemsRequest, BatchPauseProposalLineItemsResponse>
      batchPauseProposalLineItemsMethodDescriptor =
          ApiMethodDescriptor
              .<BatchPauseProposalLineItemsRequest, BatchPauseProposalLineItemsResponse>newBuilder()
              .setFullMethodName(
                  "google.ads.admanager.v1.ProposalLineItemService/BatchPauseProposalLineItems")
              .setHttpMethod("POST")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<BatchPauseProposalLineItemsRequest>newBuilder()
                      .setPath(
                          "/v1/{parent=networks/*}/proposalLineItems:batchPause",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<BatchPauseProposalLineItemsRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "parent", request.getParent());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<BatchPauseProposalLineItemsRequest> serializer =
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
                  ProtoMessageResponseParser.<BatchPauseProposalLineItemsResponse>newBuilder()
                      .setDefaultInstance(BatchPauseProposalLineItemsResponse.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<
          BatchResumeProposalLineItemsRequest, BatchResumeProposalLineItemsResponse>
      batchResumeProposalLineItemsMethodDescriptor =
          ApiMethodDescriptor
              .<BatchResumeProposalLineItemsRequest, BatchResumeProposalLineItemsResponse>
                  newBuilder()
              .setFullMethodName(
                  "google.ads.admanager.v1.ProposalLineItemService/BatchResumeProposalLineItems")
              .setHttpMethod("POST")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<BatchResumeProposalLineItemsRequest>newBuilder()
                      .setPath(
                          "/v1/{parent=networks/*}/proposalLineItems:batchResume",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<BatchResumeProposalLineItemsRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "parent", request.getParent());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<BatchResumeProposalLineItemsRequest> serializer =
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
                  ProtoMessageResponseParser.<BatchResumeProposalLineItemsResponse>newBuilder()
                      .setDefaultInstance(BatchResumeProposalLineItemsResponse.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<
          BatchReserveProposalLineItemsRequest, BatchReserveProposalLineItemsResponse>
      batchReserveProposalLineItemsMethodDescriptor =
          ApiMethodDescriptor
              .<BatchReserveProposalLineItemsRequest, BatchReserveProposalLineItemsResponse>
                  newBuilder()
              .setFullMethodName(
                  "google.ads.admanager.v1.ProposalLineItemService/BatchReserveProposalLineItems")
              .setHttpMethod("POST")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<BatchReserveProposalLineItemsRequest>newBuilder()
                      .setPath(
                          "/v1/{parent=networks/*}/proposalLineItems:batchReserve",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<BatchReserveProposalLineItemsRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "parent", request.getParent());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<BatchReserveProposalLineItemsRequest> serializer =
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
                  ProtoMessageResponseParser.<BatchReserveProposalLineItemsResponse>newBuilder()
                      .setDefaultInstance(
                          BatchReserveProposalLineItemsResponse.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private final UnaryCallable<GetProposalLineItemRequest, ProposalLineItem>
      getProposalLineItemCallable;
  private final UnaryCallable<ListProposalLineItemsRequest, ListProposalLineItemsResponse>
      listProposalLineItemsCallable;
  private final UnaryCallable<ListProposalLineItemsRequest, ListProposalLineItemsPagedResponse>
      listProposalLineItemsPagedCallable;
  private final UnaryCallable<CreateProposalLineItemRequest, ProposalLineItem>
      createProposalLineItemCallable;
  private final UnaryCallable<
          BatchCreateProposalLineItemsRequest, BatchCreateProposalLineItemsResponse>
      batchCreateProposalLineItemsCallable;
  private final UnaryCallable<UpdateProposalLineItemRequest, ProposalLineItem>
      updateProposalLineItemCallable;
  private final UnaryCallable<
          BatchUpdateProposalLineItemsRequest, BatchUpdateProposalLineItemsResponse>
      batchUpdateProposalLineItemsCallable;
  private final UnaryCallable<
          BatchArchiveProposalLineItemsRequest, BatchArchiveProposalLineItemsResponse>
      batchArchiveProposalLineItemsCallable;
  private final UnaryCallable<
          BatchUnarchiveProposalLineItemsRequest, BatchUnarchiveProposalLineItemsResponse>
      batchUnarchiveProposalLineItemsCallable;
  private final UnaryCallable<
          BatchReleaseProposalLineItemsRequest, BatchReleaseProposalLineItemsResponse>
      batchReleaseProposalLineItemsCallable;
  private final UnaryCallable<
          BatchPauseProposalLineItemsRequest, BatchPauseProposalLineItemsResponse>
      batchPauseProposalLineItemsCallable;
  private final UnaryCallable<
          BatchResumeProposalLineItemsRequest, BatchResumeProposalLineItemsResponse>
      batchResumeProposalLineItemsCallable;
  private final UnaryCallable<
          BatchReserveProposalLineItemsRequest, BatchReserveProposalLineItemsResponse>
      batchReserveProposalLineItemsCallable;

  private final BackgroundResource backgroundResources;
  private final HttpJsonStubCallableFactory callableFactory;

  public static final HttpJsonProposalLineItemServiceStub create(
      ProposalLineItemServiceStubSettings settings) throws IOException {
    return new HttpJsonProposalLineItemServiceStub(settings, ClientContext.create(settings));
  }

  public static final HttpJsonProposalLineItemServiceStub create(ClientContext clientContext)
      throws IOException {
    return new HttpJsonProposalLineItemServiceStub(
        ProposalLineItemServiceStubSettings.newBuilder().build(), clientContext);
  }

  public static final HttpJsonProposalLineItemServiceStub create(
      ClientContext clientContext, HttpJsonStubCallableFactory callableFactory) throws IOException {
    return new HttpJsonProposalLineItemServiceStub(
        ProposalLineItemServiceStubSettings.newBuilder().build(), clientContext, callableFactory);
  }

  /**
   * Constructs an instance of HttpJsonProposalLineItemServiceStub, using the given settings. This
   * is protected so that it is easy to make a subclass, but otherwise, the static factory methods
   * should be preferred.
   */
  protected HttpJsonProposalLineItemServiceStub(
      ProposalLineItemServiceStubSettings settings, ClientContext clientContext)
      throws IOException {
    this(settings, clientContext, new HttpJsonProposalLineItemServiceCallableFactory());
  }

  /**
   * Constructs an instance of HttpJsonProposalLineItemServiceStub, using the given settings. This
   * is protected so that it is easy to make a subclass, but otherwise, the static factory methods
   * should be preferred.
   */
  protected HttpJsonProposalLineItemServiceStub(
      ProposalLineItemServiceStubSettings settings,
      ClientContext clientContext,
      HttpJsonStubCallableFactory callableFactory)
      throws IOException {
    this.callableFactory = callableFactory;

    HttpJsonCallSettings<GetProposalLineItemRequest, ProposalLineItem>
        getProposalLineItemTransportSettings =
            HttpJsonCallSettings.<GetProposalLineItemRequest, ProposalLineItem>newBuilder()
                .setMethodDescriptor(getProposalLineItemMethodDescriptor)
                .setTypeRegistry(typeRegistry)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("name", String.valueOf(request.getName()));
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getName())
                .build();
    HttpJsonCallSettings<ListProposalLineItemsRequest, ListProposalLineItemsResponse>
        listProposalLineItemsTransportSettings =
            HttpJsonCallSettings
                .<ListProposalLineItemsRequest, ListProposalLineItemsResponse>newBuilder()
                .setMethodDescriptor(listProposalLineItemsMethodDescriptor)
                .setTypeRegistry(typeRegistry)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("parent", String.valueOf(request.getParent()));
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getParent())
                .build();
    HttpJsonCallSettings<CreateProposalLineItemRequest, ProposalLineItem>
        createProposalLineItemTransportSettings =
            HttpJsonCallSettings.<CreateProposalLineItemRequest, ProposalLineItem>newBuilder()
                .setMethodDescriptor(createProposalLineItemMethodDescriptor)
                .setTypeRegistry(typeRegistry)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("parent", String.valueOf(request.getParent()));
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getParent())
                .build();
    HttpJsonCallSettings<BatchCreateProposalLineItemsRequest, BatchCreateProposalLineItemsResponse>
        batchCreateProposalLineItemsTransportSettings =
            HttpJsonCallSettings
                .<BatchCreateProposalLineItemsRequest, BatchCreateProposalLineItemsResponse>
                    newBuilder()
                .setMethodDescriptor(batchCreateProposalLineItemsMethodDescriptor)
                .setTypeRegistry(typeRegistry)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("parent", String.valueOf(request.getParent()));
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getParent())
                .build();
    HttpJsonCallSettings<UpdateProposalLineItemRequest, ProposalLineItem>
        updateProposalLineItemTransportSettings =
            HttpJsonCallSettings.<UpdateProposalLineItemRequest, ProposalLineItem>newBuilder()
                .setMethodDescriptor(updateProposalLineItemMethodDescriptor)
                .setTypeRegistry(typeRegistry)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add(
                          "proposal_line_item.name",
                          String.valueOf(request.getProposalLineItem().getName()));
                      return builder.build();
                    })
                .build();
    HttpJsonCallSettings<BatchUpdateProposalLineItemsRequest, BatchUpdateProposalLineItemsResponse>
        batchUpdateProposalLineItemsTransportSettings =
            HttpJsonCallSettings
                .<BatchUpdateProposalLineItemsRequest, BatchUpdateProposalLineItemsResponse>
                    newBuilder()
                .setMethodDescriptor(batchUpdateProposalLineItemsMethodDescriptor)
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
            BatchArchiveProposalLineItemsRequest, BatchArchiveProposalLineItemsResponse>
        batchArchiveProposalLineItemsTransportSettings =
            HttpJsonCallSettings
                .<BatchArchiveProposalLineItemsRequest, BatchArchiveProposalLineItemsResponse>
                    newBuilder()
                .setMethodDescriptor(batchArchiveProposalLineItemsMethodDescriptor)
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
            BatchUnarchiveProposalLineItemsRequest, BatchUnarchiveProposalLineItemsResponse>
        batchUnarchiveProposalLineItemsTransportSettings =
            HttpJsonCallSettings
                .<BatchUnarchiveProposalLineItemsRequest, BatchUnarchiveProposalLineItemsResponse>
                    newBuilder()
                .setMethodDescriptor(batchUnarchiveProposalLineItemsMethodDescriptor)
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
            BatchReleaseProposalLineItemsRequest, BatchReleaseProposalLineItemsResponse>
        batchReleaseProposalLineItemsTransportSettings =
            HttpJsonCallSettings
                .<BatchReleaseProposalLineItemsRequest, BatchReleaseProposalLineItemsResponse>
                    newBuilder()
                .setMethodDescriptor(batchReleaseProposalLineItemsMethodDescriptor)
                .setTypeRegistry(typeRegistry)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("parent", String.valueOf(request.getParent()));
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getParent())
                .build();
    HttpJsonCallSettings<BatchPauseProposalLineItemsRequest, BatchPauseProposalLineItemsResponse>
        batchPauseProposalLineItemsTransportSettings =
            HttpJsonCallSettings
                .<BatchPauseProposalLineItemsRequest, BatchPauseProposalLineItemsResponse>
                    newBuilder()
                .setMethodDescriptor(batchPauseProposalLineItemsMethodDescriptor)
                .setTypeRegistry(typeRegistry)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("parent", String.valueOf(request.getParent()));
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getParent())
                .build();
    HttpJsonCallSettings<BatchResumeProposalLineItemsRequest, BatchResumeProposalLineItemsResponse>
        batchResumeProposalLineItemsTransportSettings =
            HttpJsonCallSettings
                .<BatchResumeProposalLineItemsRequest, BatchResumeProposalLineItemsResponse>
                    newBuilder()
                .setMethodDescriptor(batchResumeProposalLineItemsMethodDescriptor)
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
            BatchReserveProposalLineItemsRequest, BatchReserveProposalLineItemsResponse>
        batchReserveProposalLineItemsTransportSettings =
            HttpJsonCallSettings
                .<BatchReserveProposalLineItemsRequest, BatchReserveProposalLineItemsResponse>
                    newBuilder()
                .setMethodDescriptor(batchReserveProposalLineItemsMethodDescriptor)
                .setTypeRegistry(typeRegistry)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("parent", String.valueOf(request.getParent()));
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getParent())
                .build();

    this.getProposalLineItemCallable =
        callableFactory.createUnaryCallable(
            getProposalLineItemTransportSettings,
            settings.getProposalLineItemSettings(),
            clientContext);
    this.listProposalLineItemsCallable =
        callableFactory.createUnaryCallable(
            listProposalLineItemsTransportSettings,
            settings.listProposalLineItemsSettings(),
            clientContext);
    this.listProposalLineItemsPagedCallable =
        callableFactory.createPagedCallable(
            listProposalLineItemsTransportSettings,
            settings.listProposalLineItemsSettings(),
            clientContext);
    this.createProposalLineItemCallable =
        callableFactory.createUnaryCallable(
            createProposalLineItemTransportSettings,
            settings.createProposalLineItemSettings(),
            clientContext);
    this.batchCreateProposalLineItemsCallable =
        callableFactory.createUnaryCallable(
            batchCreateProposalLineItemsTransportSettings,
            settings.batchCreateProposalLineItemsSettings(),
            clientContext);
    this.updateProposalLineItemCallable =
        callableFactory.createUnaryCallable(
            updateProposalLineItemTransportSettings,
            settings.updateProposalLineItemSettings(),
            clientContext);
    this.batchUpdateProposalLineItemsCallable =
        callableFactory.createUnaryCallable(
            batchUpdateProposalLineItemsTransportSettings,
            settings.batchUpdateProposalLineItemsSettings(),
            clientContext);
    this.batchArchiveProposalLineItemsCallable =
        callableFactory.createUnaryCallable(
            batchArchiveProposalLineItemsTransportSettings,
            settings.batchArchiveProposalLineItemsSettings(),
            clientContext);
    this.batchUnarchiveProposalLineItemsCallable =
        callableFactory.createUnaryCallable(
            batchUnarchiveProposalLineItemsTransportSettings,
            settings.batchUnarchiveProposalLineItemsSettings(),
            clientContext);
    this.batchReleaseProposalLineItemsCallable =
        callableFactory.createUnaryCallable(
            batchReleaseProposalLineItemsTransportSettings,
            settings.batchReleaseProposalLineItemsSettings(),
            clientContext);
    this.batchPauseProposalLineItemsCallable =
        callableFactory.createUnaryCallable(
            batchPauseProposalLineItemsTransportSettings,
            settings.batchPauseProposalLineItemsSettings(),
            clientContext);
    this.batchResumeProposalLineItemsCallable =
        callableFactory.createUnaryCallable(
            batchResumeProposalLineItemsTransportSettings,
            settings.batchResumeProposalLineItemsSettings(),
            clientContext);
    this.batchReserveProposalLineItemsCallable =
        callableFactory.createUnaryCallable(
            batchReserveProposalLineItemsTransportSettings,
            settings.batchReserveProposalLineItemsSettings(),
            clientContext);

    this.backgroundResources =
        new BackgroundResourceAggregation(clientContext.getBackgroundResources());
  }

  @InternalApi
  public static List<ApiMethodDescriptor> getMethodDescriptors() {
    List<ApiMethodDescriptor> methodDescriptors = new ArrayList<>();
    methodDescriptors.add(getProposalLineItemMethodDescriptor);
    methodDescriptors.add(listProposalLineItemsMethodDescriptor);
    methodDescriptors.add(createProposalLineItemMethodDescriptor);
    methodDescriptors.add(batchCreateProposalLineItemsMethodDescriptor);
    methodDescriptors.add(updateProposalLineItemMethodDescriptor);
    methodDescriptors.add(batchUpdateProposalLineItemsMethodDescriptor);
    methodDescriptors.add(batchArchiveProposalLineItemsMethodDescriptor);
    methodDescriptors.add(batchUnarchiveProposalLineItemsMethodDescriptor);
    methodDescriptors.add(batchReleaseProposalLineItemsMethodDescriptor);
    methodDescriptors.add(batchPauseProposalLineItemsMethodDescriptor);
    methodDescriptors.add(batchResumeProposalLineItemsMethodDescriptor);
    methodDescriptors.add(batchReserveProposalLineItemsMethodDescriptor);
    return methodDescriptors;
  }

  @Override
  public UnaryCallable<GetProposalLineItemRequest, ProposalLineItem> getProposalLineItemCallable() {
    return getProposalLineItemCallable;
  }

  @Override
  public UnaryCallable<ListProposalLineItemsRequest, ListProposalLineItemsResponse>
      listProposalLineItemsCallable() {
    return listProposalLineItemsCallable;
  }

  @Override
  public UnaryCallable<ListProposalLineItemsRequest, ListProposalLineItemsPagedResponse>
      listProposalLineItemsPagedCallable() {
    return listProposalLineItemsPagedCallable;
  }

  @Override
  public UnaryCallable<CreateProposalLineItemRequest, ProposalLineItem>
      createProposalLineItemCallable() {
    return createProposalLineItemCallable;
  }

  @Override
  public UnaryCallable<BatchCreateProposalLineItemsRequest, BatchCreateProposalLineItemsResponse>
      batchCreateProposalLineItemsCallable() {
    return batchCreateProposalLineItemsCallable;
  }

  @Override
  public UnaryCallable<UpdateProposalLineItemRequest, ProposalLineItem>
      updateProposalLineItemCallable() {
    return updateProposalLineItemCallable;
  }

  @Override
  public UnaryCallable<BatchUpdateProposalLineItemsRequest, BatchUpdateProposalLineItemsResponse>
      batchUpdateProposalLineItemsCallable() {
    return batchUpdateProposalLineItemsCallable;
  }

  @Override
  public UnaryCallable<BatchArchiveProposalLineItemsRequest, BatchArchiveProposalLineItemsResponse>
      batchArchiveProposalLineItemsCallable() {
    return batchArchiveProposalLineItemsCallable;
  }

  @Override
  public UnaryCallable<
          BatchUnarchiveProposalLineItemsRequest, BatchUnarchiveProposalLineItemsResponse>
      batchUnarchiveProposalLineItemsCallable() {
    return batchUnarchiveProposalLineItemsCallable;
  }

  @Override
  public UnaryCallable<BatchReleaseProposalLineItemsRequest, BatchReleaseProposalLineItemsResponse>
      batchReleaseProposalLineItemsCallable() {
    return batchReleaseProposalLineItemsCallable;
  }

  @Override
  public UnaryCallable<BatchPauseProposalLineItemsRequest, BatchPauseProposalLineItemsResponse>
      batchPauseProposalLineItemsCallable() {
    return batchPauseProposalLineItemsCallable;
  }

  @Override
  public UnaryCallable<BatchResumeProposalLineItemsRequest, BatchResumeProposalLineItemsResponse>
      batchResumeProposalLineItemsCallable() {
    return batchResumeProposalLineItemsCallable;
  }

  @Override
  public UnaryCallable<BatchReserveProposalLineItemsRequest, BatchReserveProposalLineItemsResponse>
      batchReserveProposalLineItemsCallable() {
    return batchReserveProposalLineItemsCallable;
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

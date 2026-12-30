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

package com.google.cloud.dataproc.v1.stub;

import static com.google.cloud.dataproc.v1.BatchControllerClient.ListBatchesPagedResponse;
import static com.google.cloud.dataproc.v1.BatchControllerClient.SearchSparkApplicationExecutorStageSummaryPagedResponse;
import static com.google.cloud.dataproc.v1.BatchControllerClient.SearchSparkApplicationExecutorsPagedResponse;
import static com.google.cloud.dataproc.v1.BatchControllerClient.SearchSparkApplicationJobsPagedResponse;
import static com.google.cloud.dataproc.v1.BatchControllerClient.SearchSparkApplicationNativeSqlQueriesPagedResponse;
import static com.google.cloud.dataproc.v1.BatchControllerClient.SearchSparkApplicationSqlQueriesPagedResponse;
import static com.google.cloud.dataproc.v1.BatchControllerClient.SearchSparkApplicationStageAttemptTasksPagedResponse;
import static com.google.cloud.dataproc.v1.BatchControllerClient.SearchSparkApplicationStageAttemptsPagedResponse;
import static com.google.cloud.dataproc.v1.BatchControllerClient.SearchSparkApplicationStagesPagedResponse;
import static com.google.cloud.dataproc.v1.BatchControllerClient.SearchSparkApplicationsPagedResponse;

import com.google.api.HttpRule;
import com.google.api.core.InternalApi;
import com.google.api.gax.core.BackgroundResource;
import com.google.api.gax.core.BackgroundResourceAggregation;
import com.google.api.gax.httpjson.ApiMethodDescriptor;
import com.google.api.gax.httpjson.HttpJsonCallSettings;
import com.google.api.gax.httpjson.HttpJsonOperationSnapshot;
import com.google.api.gax.httpjson.HttpJsonStubCallableFactory;
import com.google.api.gax.httpjson.ProtoMessageRequestFormatter;
import com.google.api.gax.httpjson.ProtoMessageResponseParser;
import com.google.api.gax.httpjson.ProtoRestSerializer;
import com.google.api.gax.httpjson.longrunning.stub.HttpJsonOperationsStub;
import com.google.api.gax.rpc.ClientContext;
import com.google.api.gax.rpc.OperationCallable;
import com.google.api.gax.rpc.RequestParamsBuilder;
import com.google.api.gax.rpc.UnaryCallable;
import com.google.cloud.dataproc.v1.AccessSparkApplicationEnvironmentInfoRequest;
import com.google.cloud.dataproc.v1.AccessSparkApplicationEnvironmentInfoResponse;
import com.google.cloud.dataproc.v1.AccessSparkApplicationJobRequest;
import com.google.cloud.dataproc.v1.AccessSparkApplicationJobResponse;
import com.google.cloud.dataproc.v1.AccessSparkApplicationNativeBuildInfoRequest;
import com.google.cloud.dataproc.v1.AccessSparkApplicationNativeBuildInfoResponse;
import com.google.cloud.dataproc.v1.AccessSparkApplicationNativeSqlQueryRequest;
import com.google.cloud.dataproc.v1.AccessSparkApplicationNativeSqlQueryResponse;
import com.google.cloud.dataproc.v1.AccessSparkApplicationRequest;
import com.google.cloud.dataproc.v1.AccessSparkApplicationResponse;
import com.google.cloud.dataproc.v1.AccessSparkApplicationSqlQueryRequest;
import com.google.cloud.dataproc.v1.AccessSparkApplicationSqlQueryResponse;
import com.google.cloud.dataproc.v1.AccessSparkApplicationSqlSparkPlanGraphRequest;
import com.google.cloud.dataproc.v1.AccessSparkApplicationSqlSparkPlanGraphResponse;
import com.google.cloud.dataproc.v1.AccessSparkApplicationStageAttemptRequest;
import com.google.cloud.dataproc.v1.AccessSparkApplicationStageAttemptResponse;
import com.google.cloud.dataproc.v1.AccessSparkApplicationStageRddOperationGraphRequest;
import com.google.cloud.dataproc.v1.AccessSparkApplicationStageRddOperationGraphResponse;
import com.google.cloud.dataproc.v1.Batch;
import com.google.cloud.dataproc.v1.BatchOperationMetadata;
import com.google.cloud.dataproc.v1.CreateBatchRequest;
import com.google.cloud.dataproc.v1.DeleteBatchRequest;
import com.google.cloud.dataproc.v1.GetBatchRequest;
import com.google.cloud.dataproc.v1.ListBatchesRequest;
import com.google.cloud.dataproc.v1.ListBatchesResponse;
import com.google.cloud.dataproc.v1.SearchSparkApplicationExecutorStageSummaryRequest;
import com.google.cloud.dataproc.v1.SearchSparkApplicationExecutorStageSummaryResponse;
import com.google.cloud.dataproc.v1.SearchSparkApplicationExecutorsRequest;
import com.google.cloud.dataproc.v1.SearchSparkApplicationExecutorsResponse;
import com.google.cloud.dataproc.v1.SearchSparkApplicationJobsRequest;
import com.google.cloud.dataproc.v1.SearchSparkApplicationJobsResponse;
import com.google.cloud.dataproc.v1.SearchSparkApplicationNativeSqlQueriesRequest;
import com.google.cloud.dataproc.v1.SearchSparkApplicationNativeSqlQueriesResponse;
import com.google.cloud.dataproc.v1.SearchSparkApplicationSqlQueriesRequest;
import com.google.cloud.dataproc.v1.SearchSparkApplicationSqlQueriesResponse;
import com.google.cloud.dataproc.v1.SearchSparkApplicationStageAttemptTasksRequest;
import com.google.cloud.dataproc.v1.SearchSparkApplicationStageAttemptTasksResponse;
import com.google.cloud.dataproc.v1.SearchSparkApplicationStageAttemptsRequest;
import com.google.cloud.dataproc.v1.SearchSparkApplicationStageAttemptsResponse;
import com.google.cloud.dataproc.v1.SearchSparkApplicationStagesRequest;
import com.google.cloud.dataproc.v1.SearchSparkApplicationStagesResponse;
import com.google.cloud.dataproc.v1.SearchSparkApplicationsRequest;
import com.google.cloud.dataproc.v1.SearchSparkApplicationsResponse;
import com.google.cloud.dataproc.v1.SummarizeSparkApplicationExecutorsRequest;
import com.google.cloud.dataproc.v1.SummarizeSparkApplicationExecutorsResponse;
import com.google.cloud.dataproc.v1.SummarizeSparkApplicationJobsRequest;
import com.google.cloud.dataproc.v1.SummarizeSparkApplicationJobsResponse;
import com.google.cloud.dataproc.v1.SummarizeSparkApplicationStageAttemptTasksRequest;
import com.google.cloud.dataproc.v1.SummarizeSparkApplicationStageAttemptTasksResponse;
import com.google.cloud.dataproc.v1.SummarizeSparkApplicationStagesRequest;
import com.google.cloud.dataproc.v1.SummarizeSparkApplicationStagesResponse;
import com.google.common.collect.ImmutableMap;
import com.google.iam.v1.GetIamPolicyRequest;
import com.google.iam.v1.Policy;
import com.google.iam.v1.SetIamPolicyRequest;
import com.google.iam.v1.TestIamPermissionsRequest;
import com.google.iam.v1.TestIamPermissionsResponse;
import com.google.longrunning.Operation;
import com.google.protobuf.Empty;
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
 * REST stub implementation for the BatchController service API.
 *
 * <p>This class is for advanced usage and reflects the underlying API directly.
 */
@NullMarked
@Generated("by gapic-generator-java")
public class HttpJsonBatchControllerStub extends BatchControllerStub {
  private static final TypeRegistry typeRegistry =
      TypeRegistry.newBuilder()
          .add(Batch.getDescriptor())
          .add(BatchOperationMetadata.getDescriptor())
          .build();

  private static final ApiMethodDescriptor<CreateBatchRequest, Operation>
      createBatchMethodDescriptor =
          ApiMethodDescriptor.<CreateBatchRequest, Operation>newBuilder()
              .setFullMethodName("google.cloud.dataproc.v1.BatchController/CreateBatch")
              .setHttpMethod("POST")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<CreateBatchRequest>newBuilder()
                      .setPath(
                          "/v1/{parent=projects/*/locations/*}/batches",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<CreateBatchRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "parent", request.getParent());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<CreateBatchRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "batchId", request.getBatchId());
                            serializer.putQueryParam(fields, "requestId", request.getRequestId());
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(
                          request ->
                              ProtoRestSerializer.create()
                                  .toBody("batch", request.getBatch(), true))
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<Operation>newBuilder()
                      .setDefaultInstance(Operation.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .setOperationSnapshotFactory(
                  (CreateBatchRequest request, Operation response) ->
                      HttpJsonOperationSnapshot.create(response))
              .build();

  private static final ApiMethodDescriptor<GetBatchRequest, Batch> getBatchMethodDescriptor =
      ApiMethodDescriptor.<GetBatchRequest, Batch>newBuilder()
          .setFullMethodName("google.cloud.dataproc.v1.BatchController/GetBatch")
          .setHttpMethod("GET")
          .setType(ApiMethodDescriptor.MethodType.UNARY)
          .setRequestFormatter(
              ProtoMessageRequestFormatter.<GetBatchRequest>newBuilder()
                  .setPath(
                      "/v1/{name=projects/*/locations/*/batches/*}",
                      request -> {
                        Map<String, String> fields = new HashMap<>();
                        ProtoRestSerializer<GetBatchRequest> serializer =
                            ProtoRestSerializer.create();
                        serializer.putPathParam(fields, "name", request.getName());
                        return fields;
                      })
                  .setQueryParamsExtractor(
                      request -> {
                        Map<String, List<String>> fields = new HashMap<>();
                        ProtoRestSerializer<GetBatchRequest> serializer =
                            ProtoRestSerializer.create();
                        serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                        return fields;
                      })
                  .setRequestBodyExtractor(request -> null)
                  .build())
          .setResponseParser(
              ProtoMessageResponseParser.<Batch>newBuilder()
                  .setDefaultInstance(Batch.getDefaultInstance())
                  .setDefaultTypeRegistry(typeRegistry)
                  .build())
          .build();

  private static final ApiMethodDescriptor<ListBatchesRequest, ListBatchesResponse>
      listBatchesMethodDescriptor =
          ApiMethodDescriptor.<ListBatchesRequest, ListBatchesResponse>newBuilder()
              .setFullMethodName("google.cloud.dataproc.v1.BatchController/ListBatches")
              .setHttpMethod("GET")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<ListBatchesRequest>newBuilder()
                      .setPath(
                          "/v1/{parent=projects/*/locations/*}/batches",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<ListBatchesRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "parent", request.getParent());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<ListBatchesRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "filter", request.getFilter());
                            serializer.putQueryParam(fields, "orderBy", request.getOrderBy());
                            serializer.putQueryParam(fields, "pageSize", request.getPageSize());
                            serializer.putQueryParam(fields, "pageToken", request.getPageToken());
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(request -> null)
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<ListBatchesResponse>newBuilder()
                      .setDefaultInstance(ListBatchesResponse.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<DeleteBatchRequest, Empty> deleteBatchMethodDescriptor =
      ApiMethodDescriptor.<DeleteBatchRequest, Empty>newBuilder()
          .setFullMethodName("google.cloud.dataproc.v1.BatchController/DeleteBatch")
          .setHttpMethod("DELETE")
          .setType(ApiMethodDescriptor.MethodType.UNARY)
          .setRequestFormatter(
              ProtoMessageRequestFormatter.<DeleteBatchRequest>newBuilder()
                  .setPath(
                      "/v1/{name=projects/*/locations/*/batches/*}",
                      request -> {
                        Map<String, String> fields = new HashMap<>();
                        ProtoRestSerializer<DeleteBatchRequest> serializer =
                            ProtoRestSerializer.create();
                        serializer.putPathParam(fields, "name", request.getName());
                        return fields;
                      })
                  .setQueryParamsExtractor(
                      request -> {
                        Map<String, List<String>> fields = new HashMap<>();
                        ProtoRestSerializer<DeleteBatchRequest> serializer =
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

  private static final ApiMethodDescriptor<
          SearchSparkApplicationsRequest, SearchSparkApplicationsResponse>
      searchSparkApplicationsMethodDescriptor =
          ApiMethodDescriptor
              .<SearchSparkApplicationsRequest, SearchSparkApplicationsResponse>newBuilder()
              .setFullMethodName("google.cloud.dataproc.v1.BatchController/SearchSparkApplications")
              .setHttpMethod("GET")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<SearchSparkApplicationsRequest>newBuilder()
                      .setPath(
                          "/v1/{parent=projects/*/locations/*/batches/*}/sparkApplications:search",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<SearchSparkApplicationsRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "parent", request.getParent());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<SearchSparkApplicationsRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "pageSize", request.getPageSize());
                            serializer.putQueryParam(fields, "pageToken", request.getPageToken());
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(request -> null)
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<SearchSparkApplicationsResponse>newBuilder()
                      .setDefaultInstance(SearchSparkApplicationsResponse.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<
          AccessSparkApplicationRequest, AccessSparkApplicationResponse>
      accessSparkApplicationMethodDescriptor =
          ApiMethodDescriptor
              .<AccessSparkApplicationRequest, AccessSparkApplicationResponse>newBuilder()
              .setFullMethodName("google.cloud.dataproc.v1.BatchController/AccessSparkApplication")
              .setHttpMethod("GET")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<AccessSparkApplicationRequest>newBuilder()
                      .setPath(
                          "/v1/{name=projects/*/locations/*/batches/*/sparkApplications/*}:access",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<AccessSparkApplicationRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "name", request.getName());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<AccessSparkApplicationRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "parent", request.getParent());
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(request -> null)
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<AccessSparkApplicationResponse>newBuilder()
                      .setDefaultInstance(AccessSparkApplicationResponse.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<
          SearchSparkApplicationJobsRequest, SearchSparkApplicationJobsResponse>
      searchSparkApplicationJobsMethodDescriptor =
          ApiMethodDescriptor
              .<SearchSparkApplicationJobsRequest, SearchSparkApplicationJobsResponse>newBuilder()
              .setFullMethodName(
                  "google.cloud.dataproc.v1.BatchController/SearchSparkApplicationJobs")
              .setHttpMethod("GET")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<SearchSparkApplicationJobsRequest>newBuilder()
                      .setPath(
                          "/v1/{name=projects/*/locations/*/batches/*/sparkApplications/*}:searchJobs",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<SearchSparkApplicationJobsRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "name", request.getName());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<SearchSparkApplicationJobsRequest> serializer =
                                ProtoRestSerializer.create();
                            if (request.hasJobStatus()) {
                              serializer.putQueryParam(
                                  fields, "jobStatus", request.getJobStatusValue());
                            }
                            serializer.putQueryParam(fields, "pageSize", request.getPageSize());
                            serializer.putQueryParam(fields, "pageToken", request.getPageToken());
                            serializer.putQueryParam(fields, "parent", request.getParent());
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(request -> null)
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<SearchSparkApplicationJobsResponse>newBuilder()
                      .setDefaultInstance(SearchSparkApplicationJobsResponse.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<
          AccessSparkApplicationJobRequest, AccessSparkApplicationJobResponse>
      accessSparkApplicationJobMethodDescriptor =
          ApiMethodDescriptor
              .<AccessSparkApplicationJobRequest, AccessSparkApplicationJobResponse>newBuilder()
              .setFullMethodName(
                  "google.cloud.dataproc.v1.BatchController/AccessSparkApplicationJob")
              .setHttpMethod("GET")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<AccessSparkApplicationJobRequest>newBuilder()
                      .setPath(
                          "/v1/{name=projects/*/locations/*/batches/*/sparkApplications/*}:accessJob",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<AccessSparkApplicationJobRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "name", request.getName());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<AccessSparkApplicationJobRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "jobId", request.getJobId());
                            serializer.putQueryParam(fields, "parent", request.getParent());
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(request -> null)
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<AccessSparkApplicationJobResponse>newBuilder()
                      .setDefaultInstance(AccessSparkApplicationJobResponse.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<
          SearchSparkApplicationStagesRequest, SearchSparkApplicationStagesResponse>
      searchSparkApplicationStagesMethodDescriptor =
          ApiMethodDescriptor
              .<SearchSparkApplicationStagesRequest, SearchSparkApplicationStagesResponse>
                  newBuilder()
              .setFullMethodName(
                  "google.cloud.dataproc.v1.BatchController/SearchSparkApplicationStages")
              .setHttpMethod("GET")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<SearchSparkApplicationStagesRequest>newBuilder()
                      .setPath(
                          "/v1/{name=projects/*/locations/*/batches/*/sparkApplications/*}:searchStages",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<SearchSparkApplicationStagesRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "name", request.getName());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<SearchSparkApplicationStagesRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "pageSize", request.getPageSize());
                            serializer.putQueryParam(fields, "pageToken", request.getPageToken());
                            serializer.putQueryParam(fields, "parent", request.getParent());
                            serializer.putQueryParam(
                                fields, "stageStatus", request.getStageStatusValue());
                            serializer.putQueryParam(
                                fields, "summaryMetricsMask", request.getSummaryMetricsMask());
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(request -> null)
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<SearchSparkApplicationStagesResponse>newBuilder()
                      .setDefaultInstance(SearchSparkApplicationStagesResponse.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<
          SearchSparkApplicationStageAttemptsRequest, SearchSparkApplicationStageAttemptsResponse>
      searchSparkApplicationStageAttemptsMethodDescriptor =
          ApiMethodDescriptor
              .<SearchSparkApplicationStageAttemptsRequest,
                  SearchSparkApplicationStageAttemptsResponse>
                  newBuilder()
              .setFullMethodName(
                  "google.cloud.dataproc.v1.BatchController/SearchSparkApplicationStageAttempts")
              .setHttpMethod("GET")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter
                      .<SearchSparkApplicationStageAttemptsRequest>newBuilder()
                      .setPath(
                          "/v1/{name=projects/*/locations/*/batches/*/sparkApplications/*}:searchStageAttempts",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<SearchSparkApplicationStageAttemptsRequest>
                                serializer = ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "name", request.getName());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<SearchSparkApplicationStageAttemptsRequest>
                                serializer = ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "pageSize", request.getPageSize());
                            serializer.putQueryParam(fields, "pageToken", request.getPageToken());
                            serializer.putQueryParam(fields, "parent", request.getParent());
                            serializer.putQueryParam(fields, "stageId", request.getStageId());
                            serializer.putQueryParam(
                                fields, "summaryMetricsMask", request.getSummaryMetricsMask());
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(request -> null)
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser
                      .<SearchSparkApplicationStageAttemptsResponse>newBuilder()
                      .setDefaultInstance(
                          SearchSparkApplicationStageAttemptsResponse.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<
          AccessSparkApplicationStageAttemptRequest, AccessSparkApplicationStageAttemptResponse>
      accessSparkApplicationStageAttemptMethodDescriptor =
          ApiMethodDescriptor
              .<AccessSparkApplicationStageAttemptRequest,
                  AccessSparkApplicationStageAttemptResponse>
                  newBuilder()
              .setFullMethodName(
                  "google.cloud.dataproc.v1.BatchController/AccessSparkApplicationStageAttempt")
              .setHttpMethod("GET")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter
                      .<AccessSparkApplicationStageAttemptRequest>newBuilder()
                      .setPath(
                          "/v1/{name=projects/*/locations/*/batches/*/sparkApplications/*}:accessStageAttempt",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<AccessSparkApplicationStageAttemptRequest>
                                serializer = ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "name", request.getName());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<AccessSparkApplicationStageAttemptRequest>
                                serializer = ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "parent", request.getParent());
                            serializer.putQueryParam(
                                fields, "stageAttemptId", request.getStageAttemptId());
                            serializer.putQueryParam(fields, "stageId", request.getStageId());
                            serializer.putQueryParam(
                                fields, "summaryMetricsMask", request.getSummaryMetricsMask());
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(request -> null)
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser
                      .<AccessSparkApplicationStageAttemptResponse>newBuilder()
                      .setDefaultInstance(
                          AccessSparkApplicationStageAttemptResponse.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<
          SearchSparkApplicationStageAttemptTasksRequest,
          SearchSparkApplicationStageAttemptTasksResponse>
      searchSparkApplicationStageAttemptTasksMethodDescriptor =
          ApiMethodDescriptor
              .<SearchSparkApplicationStageAttemptTasksRequest,
                  SearchSparkApplicationStageAttemptTasksResponse>
                  newBuilder()
              .setFullMethodName(
                  "google.cloud.dataproc.v1.BatchController/SearchSparkApplicationStageAttemptTasks")
              .setHttpMethod("GET")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter
                      .<SearchSparkApplicationStageAttemptTasksRequest>newBuilder()
                      .setPath(
                          "/v1/{name=projects/*/locations/*/batches/*/sparkApplications/*}:searchStageAttemptTasks",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<SearchSparkApplicationStageAttemptTasksRequest>
                                serializer = ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "name", request.getName());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<SearchSparkApplicationStageAttemptTasksRequest>
                                serializer = ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "pageSize", request.getPageSize());
                            serializer.putQueryParam(fields, "pageToken", request.getPageToken());
                            serializer.putQueryParam(fields, "parent", request.getParent());
                            serializer.putQueryParam(
                                fields, "stageAttemptId", request.getStageAttemptId());
                            serializer.putQueryParam(fields, "stageId", request.getStageId());
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(request -> null)
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser
                      .<SearchSparkApplicationStageAttemptTasksResponse>newBuilder()
                      .setDefaultInstance(
                          SearchSparkApplicationStageAttemptTasksResponse.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<
          SearchSparkApplicationExecutorsRequest, SearchSparkApplicationExecutorsResponse>
      searchSparkApplicationExecutorsMethodDescriptor =
          ApiMethodDescriptor
              .<SearchSparkApplicationExecutorsRequest, SearchSparkApplicationExecutorsResponse>
                  newBuilder()
              .setFullMethodName(
                  "google.cloud.dataproc.v1.BatchController/SearchSparkApplicationExecutors")
              .setHttpMethod("GET")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<SearchSparkApplicationExecutorsRequest>newBuilder()
                      .setPath(
                          "/v1/{name=projects/*/locations/*/batches/*/sparkApplications/*}:searchExecutors",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<SearchSparkApplicationExecutorsRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "name", request.getName());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<SearchSparkApplicationExecutorsRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putQueryParam(
                                fields, "executorStatus", request.getExecutorStatusValue());
                            serializer.putQueryParam(fields, "pageSize", request.getPageSize());
                            serializer.putQueryParam(fields, "pageToken", request.getPageToken());
                            serializer.putQueryParam(fields, "parent", request.getParent());
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(request -> null)
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<SearchSparkApplicationExecutorsResponse>newBuilder()
                      .setDefaultInstance(
                          SearchSparkApplicationExecutorsResponse.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<
          SearchSparkApplicationExecutorStageSummaryRequest,
          SearchSparkApplicationExecutorStageSummaryResponse>
      searchSparkApplicationExecutorStageSummaryMethodDescriptor =
          ApiMethodDescriptor
              .<SearchSparkApplicationExecutorStageSummaryRequest,
                  SearchSparkApplicationExecutorStageSummaryResponse>
                  newBuilder()
              .setFullMethodName(
                  "google.cloud.dataproc.v1.BatchController/SearchSparkApplicationExecutorStageSummary")
              .setHttpMethod("GET")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter
                      .<SearchSparkApplicationExecutorStageSummaryRequest>newBuilder()
                      .setPath(
                          "/v1/{name=projects/*/locations/*/batches/*/sparkApplications/*}:searchExecutorStageSummary",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<SearchSparkApplicationExecutorStageSummaryRequest>
                                serializer = ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "name", request.getName());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<SearchSparkApplicationExecutorStageSummaryRequest>
                                serializer = ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "pageSize", request.getPageSize());
                            serializer.putQueryParam(fields, "pageToken", request.getPageToken());
                            serializer.putQueryParam(fields, "parent", request.getParent());
                            serializer.putQueryParam(
                                fields, "stageAttemptId", request.getStageAttemptId());
                            serializer.putQueryParam(fields, "stageId", request.getStageId());
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(request -> null)
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser
                      .<SearchSparkApplicationExecutorStageSummaryResponse>newBuilder()
                      .setDefaultInstance(
                          SearchSparkApplicationExecutorStageSummaryResponse.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<
          SearchSparkApplicationSqlQueriesRequest, SearchSparkApplicationSqlQueriesResponse>
      searchSparkApplicationSqlQueriesMethodDescriptor =
          ApiMethodDescriptor
              .<SearchSparkApplicationSqlQueriesRequest, SearchSparkApplicationSqlQueriesResponse>
                  newBuilder()
              .setFullMethodName(
                  "google.cloud.dataproc.v1.BatchController/SearchSparkApplicationSqlQueries")
              .setHttpMethod("GET")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<SearchSparkApplicationSqlQueriesRequest>newBuilder()
                      .setPath(
                          "/v1/{name=projects/*/locations/*/batches/*/sparkApplications/*}:searchSqlQueries",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<SearchSparkApplicationSqlQueriesRequest>
                                serializer = ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "name", request.getName());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<SearchSparkApplicationSqlQueriesRequest>
                                serializer = ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "details", request.getDetails());
                            serializer.putQueryParam(fields, "pageSize", request.getPageSize());
                            serializer.putQueryParam(fields, "pageToken", request.getPageToken());
                            serializer.putQueryParam(fields, "parent", request.getParent());
                            serializer.putQueryParam(
                                fields, "planDescription", request.getPlanDescription());
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(request -> null)
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<SearchSparkApplicationSqlQueriesResponse>newBuilder()
                      .setDefaultInstance(
                          SearchSparkApplicationSqlQueriesResponse.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<
          AccessSparkApplicationSqlQueryRequest, AccessSparkApplicationSqlQueryResponse>
      accessSparkApplicationSqlQueryMethodDescriptor =
          ApiMethodDescriptor
              .<AccessSparkApplicationSqlQueryRequest, AccessSparkApplicationSqlQueryResponse>
                  newBuilder()
              .setFullMethodName(
                  "google.cloud.dataproc.v1.BatchController/AccessSparkApplicationSqlQuery")
              .setHttpMethod("GET")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<AccessSparkApplicationSqlQueryRequest>newBuilder()
                      .setPath(
                          "/v1/{name=projects/*/locations/*/batches/*/sparkApplications/*}:accessSqlQuery",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<AccessSparkApplicationSqlQueryRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "name", request.getName());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<AccessSparkApplicationSqlQueryRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "details", request.getDetails());
                            serializer.putQueryParam(
                                fields, "executionId", request.getExecutionId());
                            serializer.putQueryParam(fields, "parent", request.getParent());
                            serializer.putQueryParam(
                                fields, "planDescription", request.getPlanDescription());
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(request -> null)
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<AccessSparkApplicationSqlQueryResponse>newBuilder()
                      .setDefaultInstance(
                          AccessSparkApplicationSqlQueryResponse.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<
          AccessSparkApplicationSqlSparkPlanGraphRequest,
          AccessSparkApplicationSqlSparkPlanGraphResponse>
      accessSparkApplicationSqlSparkPlanGraphMethodDescriptor =
          ApiMethodDescriptor
              .<AccessSparkApplicationSqlSparkPlanGraphRequest,
                  AccessSparkApplicationSqlSparkPlanGraphResponse>
                  newBuilder()
              .setFullMethodName(
                  "google.cloud.dataproc.v1.BatchController/AccessSparkApplicationSqlSparkPlanGraph")
              .setHttpMethod("GET")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter
                      .<AccessSparkApplicationSqlSparkPlanGraphRequest>newBuilder()
                      .setPath(
                          "/v1/{name=projects/*/locations/*/batches/*/sparkApplications/*}:accessSqlPlan",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<AccessSparkApplicationSqlSparkPlanGraphRequest>
                                serializer = ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "name", request.getName());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<AccessSparkApplicationSqlSparkPlanGraphRequest>
                                serializer = ProtoRestSerializer.create();
                            serializer.putQueryParam(
                                fields, "executionId", request.getExecutionId());
                            serializer.putQueryParam(fields, "parent", request.getParent());
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(request -> null)
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser
                      .<AccessSparkApplicationSqlSparkPlanGraphResponse>newBuilder()
                      .setDefaultInstance(
                          AccessSparkApplicationSqlSparkPlanGraphResponse.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<
          AccessSparkApplicationStageRddOperationGraphRequest,
          AccessSparkApplicationStageRddOperationGraphResponse>
      accessSparkApplicationStageRddOperationGraphMethodDescriptor =
          ApiMethodDescriptor
              .<AccessSparkApplicationStageRddOperationGraphRequest,
                  AccessSparkApplicationStageRddOperationGraphResponse>
                  newBuilder()
              .setFullMethodName(
                  "google.cloud.dataproc.v1.BatchController/AccessSparkApplicationStageRddOperationGraph")
              .setHttpMethod("GET")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter
                      .<AccessSparkApplicationStageRddOperationGraphRequest>newBuilder()
                      .setPath(
                          "/v1/{name=projects/*/locations/*/batches/*/sparkApplications/*}:accessStageRddGraph",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<AccessSparkApplicationStageRddOperationGraphRequest>
                                serializer = ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "name", request.getName());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<AccessSparkApplicationStageRddOperationGraphRequest>
                                serializer = ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "parent", request.getParent());
                            serializer.putQueryParam(fields, "stageId", request.getStageId());
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(request -> null)
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser
                      .<AccessSparkApplicationStageRddOperationGraphResponse>newBuilder()
                      .setDefaultInstance(
                          AccessSparkApplicationStageRddOperationGraphResponse.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<
          AccessSparkApplicationEnvironmentInfoRequest,
          AccessSparkApplicationEnvironmentInfoResponse>
      accessSparkApplicationEnvironmentInfoMethodDescriptor =
          ApiMethodDescriptor
              .<AccessSparkApplicationEnvironmentInfoRequest,
                  AccessSparkApplicationEnvironmentInfoResponse>
                  newBuilder()
              .setFullMethodName(
                  "google.cloud.dataproc.v1.BatchController/AccessSparkApplicationEnvironmentInfo")
              .setHttpMethod("GET")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter
                      .<AccessSparkApplicationEnvironmentInfoRequest>newBuilder()
                      .setPath(
                          "/v1/{name=projects/*/locations/*/batches/*/sparkApplications/*}:accessEnvironmentInfo",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<AccessSparkApplicationEnvironmentInfoRequest>
                                serializer = ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "name", request.getName());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<AccessSparkApplicationEnvironmentInfoRequest>
                                serializer = ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "parent", request.getParent());
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(request -> null)
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser
                      .<AccessSparkApplicationEnvironmentInfoResponse>newBuilder()
                      .setDefaultInstance(
                          AccessSparkApplicationEnvironmentInfoResponse.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<
          SummarizeSparkApplicationJobsRequest, SummarizeSparkApplicationJobsResponse>
      summarizeSparkApplicationJobsMethodDescriptor =
          ApiMethodDescriptor
              .<SummarizeSparkApplicationJobsRequest, SummarizeSparkApplicationJobsResponse>
                  newBuilder()
              .setFullMethodName(
                  "google.cloud.dataproc.v1.BatchController/SummarizeSparkApplicationJobs")
              .setHttpMethod("GET")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<SummarizeSparkApplicationJobsRequest>newBuilder()
                      .setPath(
                          "/v1/{name=projects/*/locations/*/batches/*/sparkApplications/*}:summarizeJobs",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<SummarizeSparkApplicationJobsRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "name", request.getName());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<SummarizeSparkApplicationJobsRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "parent", request.getParent());
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(request -> null)
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<SummarizeSparkApplicationJobsResponse>newBuilder()
                      .setDefaultInstance(
                          SummarizeSparkApplicationJobsResponse.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<
          SummarizeSparkApplicationStagesRequest, SummarizeSparkApplicationStagesResponse>
      summarizeSparkApplicationStagesMethodDescriptor =
          ApiMethodDescriptor
              .<SummarizeSparkApplicationStagesRequest, SummarizeSparkApplicationStagesResponse>
                  newBuilder()
              .setFullMethodName(
                  "google.cloud.dataproc.v1.BatchController/SummarizeSparkApplicationStages")
              .setHttpMethod("GET")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<SummarizeSparkApplicationStagesRequest>newBuilder()
                      .setPath(
                          "/v1/{name=projects/*/locations/*/batches/*/sparkApplications/*}:summarizeStages",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<SummarizeSparkApplicationStagesRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "name", request.getName());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<SummarizeSparkApplicationStagesRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "parent", request.getParent());
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(request -> null)
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<SummarizeSparkApplicationStagesResponse>newBuilder()
                      .setDefaultInstance(
                          SummarizeSparkApplicationStagesResponse.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<
          SummarizeSparkApplicationStageAttemptTasksRequest,
          SummarizeSparkApplicationStageAttemptTasksResponse>
      summarizeSparkApplicationStageAttemptTasksMethodDescriptor =
          ApiMethodDescriptor
              .<SummarizeSparkApplicationStageAttemptTasksRequest,
                  SummarizeSparkApplicationStageAttemptTasksResponse>
                  newBuilder()
              .setFullMethodName(
                  "google.cloud.dataproc.v1.BatchController/SummarizeSparkApplicationStageAttemptTasks")
              .setHttpMethod("GET")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter
                      .<SummarizeSparkApplicationStageAttemptTasksRequest>newBuilder()
                      .setPath(
                          "/v1/{name=projects/*/locations/*/batches/*/sparkApplications/*}:summarizeStageAttemptTasks",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<SummarizeSparkApplicationStageAttemptTasksRequest>
                                serializer = ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "name", request.getName());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<SummarizeSparkApplicationStageAttemptTasksRequest>
                                serializer = ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "parent", request.getParent());
                            serializer.putQueryParam(
                                fields, "stageAttemptId", request.getStageAttemptId());
                            serializer.putQueryParam(fields, "stageId", request.getStageId());
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(request -> null)
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser
                      .<SummarizeSparkApplicationStageAttemptTasksResponse>newBuilder()
                      .setDefaultInstance(
                          SummarizeSparkApplicationStageAttemptTasksResponse.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<
          SummarizeSparkApplicationExecutorsRequest, SummarizeSparkApplicationExecutorsResponse>
      summarizeSparkApplicationExecutorsMethodDescriptor =
          ApiMethodDescriptor
              .<SummarizeSparkApplicationExecutorsRequest,
                  SummarizeSparkApplicationExecutorsResponse>
                  newBuilder()
              .setFullMethodName(
                  "google.cloud.dataproc.v1.BatchController/SummarizeSparkApplicationExecutors")
              .setHttpMethod("GET")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter
                      .<SummarizeSparkApplicationExecutorsRequest>newBuilder()
                      .setPath(
                          "/v1/{name=projects/*/locations/*/batches/*/sparkApplications/*}:summarizeExecutors",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<SummarizeSparkApplicationExecutorsRequest>
                                serializer = ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "name", request.getName());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<SummarizeSparkApplicationExecutorsRequest>
                                serializer = ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "parent", request.getParent());
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(request -> null)
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser
                      .<SummarizeSparkApplicationExecutorsResponse>newBuilder()
                      .setDefaultInstance(
                          SummarizeSparkApplicationExecutorsResponse.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<
          SearchSparkApplicationNativeSqlQueriesRequest,
          SearchSparkApplicationNativeSqlQueriesResponse>
      searchSparkApplicationNativeSqlQueriesMethodDescriptor =
          ApiMethodDescriptor
              .<SearchSparkApplicationNativeSqlQueriesRequest,
                  SearchSparkApplicationNativeSqlQueriesResponse>
                  newBuilder()
              .setFullMethodName(
                  "google.cloud.dataproc.v1.BatchController/SearchSparkApplicationNativeSqlQueries")
              .setHttpMethod("GET")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter
                      .<SearchSparkApplicationNativeSqlQueriesRequest>newBuilder()
                      .setPath(
                          "/v1/{name=projects/*/locations/*/batches/*/sparkApplications/*}:searchNativeSqlQueries",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<SearchSparkApplicationNativeSqlQueriesRequest>
                                serializer = ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "name", request.getName());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<SearchSparkApplicationNativeSqlQueriesRequest>
                                serializer = ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "pageSize", request.getPageSize());
                            serializer.putQueryParam(fields, "pageToken", request.getPageToken());
                            serializer.putQueryParam(fields, "parent", request.getParent());
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(request -> null)
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser
                      .<SearchSparkApplicationNativeSqlQueriesResponse>newBuilder()
                      .setDefaultInstance(
                          SearchSparkApplicationNativeSqlQueriesResponse.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<
          AccessSparkApplicationNativeSqlQueryRequest, AccessSparkApplicationNativeSqlQueryResponse>
      accessSparkApplicationNativeSqlQueryMethodDescriptor =
          ApiMethodDescriptor
              .<AccessSparkApplicationNativeSqlQueryRequest,
                  AccessSparkApplicationNativeSqlQueryResponse>
                  newBuilder()
              .setFullMethodName(
                  "google.cloud.dataproc.v1.BatchController/AccessSparkApplicationNativeSqlQuery")
              .setHttpMethod("GET")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter
                      .<AccessSparkApplicationNativeSqlQueryRequest>newBuilder()
                      .setPath(
                          "/v1/{name=projects/*/locations/*/batches/*/sparkApplications/*}:accessNativeSqlQuery",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<AccessSparkApplicationNativeSqlQueryRequest>
                                serializer = ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "name", request.getName());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<AccessSparkApplicationNativeSqlQueryRequest>
                                serializer = ProtoRestSerializer.create();
                            serializer.putQueryParam(
                                fields, "executionId", request.getExecutionId());
                            serializer.putQueryParam(fields, "parent", request.getParent());
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(request -> null)
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser
                      .<AccessSparkApplicationNativeSqlQueryResponse>newBuilder()
                      .setDefaultInstance(
                          AccessSparkApplicationNativeSqlQueryResponse.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<
          AccessSparkApplicationNativeBuildInfoRequest,
          AccessSparkApplicationNativeBuildInfoResponse>
      accessSparkApplicationNativeBuildInfoMethodDescriptor =
          ApiMethodDescriptor
              .<AccessSparkApplicationNativeBuildInfoRequest,
                  AccessSparkApplicationNativeBuildInfoResponse>
                  newBuilder()
              .setFullMethodName(
                  "google.cloud.dataproc.v1.BatchController/AccessSparkApplicationNativeBuildInfo")
              .setHttpMethod("GET")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter
                      .<AccessSparkApplicationNativeBuildInfoRequest>newBuilder()
                      .setPath(
                          "/v1/{name=projects/*/locations/*/batches/*/sparkApplications/*}:accessNativeBuildInfo",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<AccessSparkApplicationNativeBuildInfoRequest>
                                serializer = ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "name", request.getName());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<AccessSparkApplicationNativeBuildInfoRequest>
                                serializer = ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "parent", request.getParent());
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(request -> null)
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser
                      .<AccessSparkApplicationNativeBuildInfoResponse>newBuilder()
                      .setDefaultInstance(
                          AccessSparkApplicationNativeBuildInfoResponse.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<SetIamPolicyRequest, Policy>
      setIamPolicyMethodDescriptor =
          ApiMethodDescriptor.<SetIamPolicyRequest, Policy>newBuilder()
              .setFullMethodName("google.iam.v1.IAMPolicy/SetIamPolicy")
              .setHttpMethod("POST")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<SetIamPolicyRequest>newBuilder()
                      .setPath(
                          "/v1/{resource=projects/*/regions/*/clusters/*}:setIamPolicy",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<SetIamPolicyRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "resource", request.getResource());
                            return fields;
                          })
                      .setAdditionalPaths(
                          "/v1/{resource=projects/*/regions/*/jobs/*}:setIamPolicy",
                          "/v1/{resource=projects/*/regions/*/operations/*}:setIamPolicy",
                          "/v1/{resource=projects/*/regions/*/workflowTemplates/*}:setIamPolicy",
                          "/v1/{resource=projects/*/locations/*/workflowTemplates/*}:setIamPolicy",
                          "/v1/{resource=projects/*/regions/*/autoscalingPolicies/*}:setIamPolicy",
                          "/v1/{resource=projects/*/locations/*/autoscalingPolicies/*}:setIamPolicy")
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<SetIamPolicyRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(
                          request ->
                              ProtoRestSerializer.create()
                                  .toBody("*", request.toBuilder().clearResource().build(), true))
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<Policy>newBuilder()
                      .setDefaultInstance(Policy.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<GetIamPolicyRequest, Policy>
      getIamPolicyMethodDescriptor =
          ApiMethodDescriptor.<GetIamPolicyRequest, Policy>newBuilder()
              .setFullMethodName("google.iam.v1.IAMPolicy/GetIamPolicy")
              .setHttpMethod("POST")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<GetIamPolicyRequest>newBuilder()
                      .setPath(
                          "/v1/{resource=projects/*/regions/*/clusters/*}:getIamPolicy",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<GetIamPolicyRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "resource", request.getResource());
                            return fields;
                          })
                      .setAdditionalPaths(
                          "/v1/{resource=projects/*/regions/*/jobs/*}:getIamPolicy",
                          "/v1/{resource=projects/*/regions/*/operations/*}:getIamPolicy",
                          "/v1/{resource=projects/*/regions/*/workflowTemplates/*}:getIamPolicy",
                          "/v1/{resource=projects/*/locations/*/workflowTemplates/*}:getIamPolicy",
                          "/v1/{resource=projects/*/regions/*/autoscalingPolicies/*}:getIamPolicy",
                          "/v1/{resource=projects/*/locations/*/autoscalingPolicies/*}:getIamPolicy")
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<GetIamPolicyRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(
                          request ->
                              ProtoRestSerializer.create()
                                  .toBody("*", request.toBuilder().clearResource().build(), true))
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<Policy>newBuilder()
                      .setDefaultInstance(Policy.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<TestIamPermissionsRequest, TestIamPermissionsResponse>
      testIamPermissionsMethodDescriptor =
          ApiMethodDescriptor.<TestIamPermissionsRequest, TestIamPermissionsResponse>newBuilder()
              .setFullMethodName("google.iam.v1.IAMPolicy/TestIamPermissions")
              .setHttpMethod("POST")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<TestIamPermissionsRequest>newBuilder()
                      .setPath(
                          "/v1/{resource=projects/*/regions/*/clusters/*}:testIamPermissions",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<TestIamPermissionsRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "resource", request.getResource());
                            return fields;
                          })
                      .setAdditionalPaths(
                          "/v1/{resource=projects/*/regions/*/jobs/*}:testIamPermissions",
                          "/v1/{resource=projects/*/regions/*/operations/*}:testIamPermissions",
                          "/v1/{resource=projects/*/regions/*/workflowTemplates/*}:testIamPermissions",
                          "/v1/{resource=projects/*/locations/*/workflowTemplates/*}:testIamPermissions",
                          "/v1/{resource=projects/*/regions/*/autoscalingPolicies/*}:testIamPermissions",
                          "/v1/{resource=projects/*/locations/*/autoscalingPolicies/*}:testIamPermissions")
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<TestIamPermissionsRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(
                          request ->
                              ProtoRestSerializer.create()
                                  .toBody("*", request.toBuilder().clearResource().build(), true))
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<TestIamPermissionsResponse>newBuilder()
                      .setDefaultInstance(TestIamPermissionsResponse.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private final UnaryCallable<CreateBatchRequest, Operation> createBatchCallable;
  private final OperationCallable<CreateBatchRequest, Batch, BatchOperationMetadata>
      createBatchOperationCallable;
  private final UnaryCallable<GetBatchRequest, Batch> getBatchCallable;
  private final UnaryCallable<ListBatchesRequest, ListBatchesResponse> listBatchesCallable;
  private final UnaryCallable<ListBatchesRequest, ListBatchesPagedResponse>
      listBatchesPagedCallable;
  private final UnaryCallable<DeleteBatchRequest, Empty> deleteBatchCallable;
  private final UnaryCallable<SearchSparkApplicationsRequest, SearchSparkApplicationsResponse>
      searchSparkApplicationsCallable;
  private final UnaryCallable<SearchSparkApplicationsRequest, SearchSparkApplicationsPagedResponse>
      searchSparkApplicationsPagedCallable;
  private final UnaryCallable<AccessSparkApplicationRequest, AccessSparkApplicationResponse>
      accessSparkApplicationCallable;
  private final UnaryCallable<SearchSparkApplicationJobsRequest, SearchSparkApplicationJobsResponse>
      searchSparkApplicationJobsCallable;
  private final UnaryCallable<
          SearchSparkApplicationJobsRequest, SearchSparkApplicationJobsPagedResponse>
      searchSparkApplicationJobsPagedCallable;
  private final UnaryCallable<AccessSparkApplicationJobRequest, AccessSparkApplicationJobResponse>
      accessSparkApplicationJobCallable;
  private final UnaryCallable<
          SearchSparkApplicationStagesRequest, SearchSparkApplicationStagesResponse>
      searchSparkApplicationStagesCallable;
  private final UnaryCallable<
          SearchSparkApplicationStagesRequest, SearchSparkApplicationStagesPagedResponse>
      searchSparkApplicationStagesPagedCallable;
  private final UnaryCallable<
          SearchSparkApplicationStageAttemptsRequest, SearchSparkApplicationStageAttemptsResponse>
      searchSparkApplicationStageAttemptsCallable;
  private final UnaryCallable<
          SearchSparkApplicationStageAttemptsRequest,
          SearchSparkApplicationStageAttemptsPagedResponse>
      searchSparkApplicationStageAttemptsPagedCallable;
  private final UnaryCallable<
          AccessSparkApplicationStageAttemptRequest, AccessSparkApplicationStageAttemptResponse>
      accessSparkApplicationStageAttemptCallable;
  private final UnaryCallable<
          SearchSparkApplicationStageAttemptTasksRequest,
          SearchSparkApplicationStageAttemptTasksResponse>
      searchSparkApplicationStageAttemptTasksCallable;
  private final UnaryCallable<
          SearchSparkApplicationStageAttemptTasksRequest,
          SearchSparkApplicationStageAttemptTasksPagedResponse>
      searchSparkApplicationStageAttemptTasksPagedCallable;
  private final UnaryCallable<
          SearchSparkApplicationExecutorsRequest, SearchSparkApplicationExecutorsResponse>
      searchSparkApplicationExecutorsCallable;
  private final UnaryCallable<
          SearchSparkApplicationExecutorsRequest, SearchSparkApplicationExecutorsPagedResponse>
      searchSparkApplicationExecutorsPagedCallable;
  private final UnaryCallable<
          SearchSparkApplicationExecutorStageSummaryRequest,
          SearchSparkApplicationExecutorStageSummaryResponse>
      searchSparkApplicationExecutorStageSummaryCallable;
  private final UnaryCallable<
          SearchSparkApplicationExecutorStageSummaryRequest,
          SearchSparkApplicationExecutorStageSummaryPagedResponse>
      searchSparkApplicationExecutorStageSummaryPagedCallable;
  private final UnaryCallable<
          SearchSparkApplicationSqlQueriesRequest, SearchSparkApplicationSqlQueriesResponse>
      searchSparkApplicationSqlQueriesCallable;
  private final UnaryCallable<
          SearchSparkApplicationSqlQueriesRequest, SearchSparkApplicationSqlQueriesPagedResponse>
      searchSparkApplicationSqlQueriesPagedCallable;
  private final UnaryCallable<
          AccessSparkApplicationSqlQueryRequest, AccessSparkApplicationSqlQueryResponse>
      accessSparkApplicationSqlQueryCallable;
  private final UnaryCallable<
          AccessSparkApplicationSqlSparkPlanGraphRequest,
          AccessSparkApplicationSqlSparkPlanGraphResponse>
      accessSparkApplicationSqlSparkPlanGraphCallable;
  private final UnaryCallable<
          AccessSparkApplicationStageRddOperationGraphRequest,
          AccessSparkApplicationStageRddOperationGraphResponse>
      accessSparkApplicationStageRddOperationGraphCallable;
  private final UnaryCallable<
          AccessSparkApplicationEnvironmentInfoRequest,
          AccessSparkApplicationEnvironmentInfoResponse>
      accessSparkApplicationEnvironmentInfoCallable;
  private final UnaryCallable<
          SummarizeSparkApplicationJobsRequest, SummarizeSparkApplicationJobsResponse>
      summarizeSparkApplicationJobsCallable;
  private final UnaryCallable<
          SummarizeSparkApplicationStagesRequest, SummarizeSparkApplicationStagesResponse>
      summarizeSparkApplicationStagesCallable;
  private final UnaryCallable<
          SummarizeSparkApplicationStageAttemptTasksRequest,
          SummarizeSparkApplicationStageAttemptTasksResponse>
      summarizeSparkApplicationStageAttemptTasksCallable;
  private final UnaryCallable<
          SummarizeSparkApplicationExecutorsRequest, SummarizeSparkApplicationExecutorsResponse>
      summarizeSparkApplicationExecutorsCallable;
  private final UnaryCallable<
          SearchSparkApplicationNativeSqlQueriesRequest,
          SearchSparkApplicationNativeSqlQueriesResponse>
      searchSparkApplicationNativeSqlQueriesCallable;
  private final UnaryCallable<
          SearchSparkApplicationNativeSqlQueriesRequest,
          SearchSparkApplicationNativeSqlQueriesPagedResponse>
      searchSparkApplicationNativeSqlQueriesPagedCallable;
  private final UnaryCallable<
          AccessSparkApplicationNativeSqlQueryRequest, AccessSparkApplicationNativeSqlQueryResponse>
      accessSparkApplicationNativeSqlQueryCallable;
  private final UnaryCallable<
          AccessSparkApplicationNativeBuildInfoRequest,
          AccessSparkApplicationNativeBuildInfoResponse>
      accessSparkApplicationNativeBuildInfoCallable;
  private final UnaryCallable<SetIamPolicyRequest, Policy> setIamPolicyCallable;
  private final UnaryCallable<GetIamPolicyRequest, Policy> getIamPolicyCallable;
  private final UnaryCallable<TestIamPermissionsRequest, TestIamPermissionsResponse>
      testIamPermissionsCallable;

  private final BackgroundResource backgroundResources;
  private final HttpJsonOperationsStub httpJsonOperationsStub;
  private final HttpJsonStubCallableFactory callableFactory;

  public static final HttpJsonBatchControllerStub create(BatchControllerStubSettings settings)
      throws IOException {
    return new HttpJsonBatchControllerStub(settings, ClientContext.create(settings));
  }

  public static final HttpJsonBatchControllerStub create(ClientContext clientContext)
      throws IOException {
    return new HttpJsonBatchControllerStub(
        BatchControllerStubSettings.newHttpJsonBuilder().build(), clientContext);
  }

  public static final HttpJsonBatchControllerStub create(
      ClientContext clientContext, HttpJsonStubCallableFactory callableFactory) throws IOException {
    return new HttpJsonBatchControllerStub(
        BatchControllerStubSettings.newHttpJsonBuilder().build(), clientContext, callableFactory);
  }

  /**
   * Constructs an instance of HttpJsonBatchControllerStub, using the given settings. This is
   * protected so that it is easy to make a subclass, but otherwise, the static factory methods
   * should be preferred.
   */
  protected HttpJsonBatchControllerStub(
      BatchControllerStubSettings settings, ClientContext clientContext) throws IOException {
    this(settings, clientContext, new HttpJsonBatchControllerCallableFactory());
  }

  /**
   * Constructs an instance of HttpJsonBatchControllerStub, using the given settings. This is
   * protected so that it is easy to make a subclass, but otherwise, the static factory methods
   * should be preferred.
   */
  protected HttpJsonBatchControllerStub(
      BatchControllerStubSettings settings,
      ClientContext clientContext,
      HttpJsonStubCallableFactory callableFactory)
      throws IOException {
    this.callableFactory = callableFactory;
    this.httpJsonOperationsStub =
        HttpJsonOperationsStub.create(
            clientContext,
            callableFactory,
            typeRegistry,
            ImmutableMap.<String, HttpRule>builder()
                .put(
                    "google.longrunning.Operations.CancelOperation",
                    HttpRule.newBuilder()
                        .setPost("/v1/{name=projects/*/regions/*/operations/*}:cancel")
                        .addAdditionalBindings(
                            HttpRule.newBuilder()
                                .setPost("/v1/{name=projects/*/locations/*/operations/*}:cancel")
                                .build())
                        .build())
                .put(
                    "google.longrunning.Operations.DeleteOperation",
                    HttpRule.newBuilder()
                        .setDelete("/v1/{name=projects/*/regions/*/operations/*}")
                        .addAdditionalBindings(
                            HttpRule.newBuilder()
                                .setDelete("/v1/{name=projects/*/locations/*/operations/*}")
                                .build())
                        .build())
                .put(
                    "google.longrunning.Operations.GetOperation",
                    HttpRule.newBuilder()
                        .setGet("/v1/{name=projects/*/regions/*/operations/*}")
                        .addAdditionalBindings(
                            HttpRule.newBuilder()
                                .setGet("/v1/{name=projects/*/locations/*/operations/*}")
                                .build())
                        .build())
                .put(
                    "google.longrunning.Operations.ListOperations",
                    HttpRule.newBuilder()
                        .setGet("/v1/{name=projects/*/regions/*/operations}")
                        .addAdditionalBindings(
                            HttpRule.newBuilder()
                                .setGet("/v1/{name=projects/*/locations/*/operations}")
                                .build())
                        .build())
                .build());

    HttpJsonCallSettings<CreateBatchRequest, Operation> createBatchTransportSettings =
        HttpJsonCallSettings.<CreateBatchRequest, Operation>newBuilder()
            .setMethodDescriptor(createBatchMethodDescriptor)
            .setTypeRegistry(typeRegistry)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  builder.add("parent", String.valueOf(request.getParent()));
                  return builder.build();
                })
            .setResourceNameExtractor(request -> request.getParent())
            .build();
    HttpJsonCallSettings<GetBatchRequest, Batch> getBatchTransportSettings =
        HttpJsonCallSettings.<GetBatchRequest, Batch>newBuilder()
            .setMethodDescriptor(getBatchMethodDescriptor)
            .setTypeRegistry(typeRegistry)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  builder.add("name", String.valueOf(request.getName()));
                  return builder.build();
                })
            .setResourceNameExtractor(request -> request.getName())
            .build();
    HttpJsonCallSettings<ListBatchesRequest, ListBatchesResponse> listBatchesTransportSettings =
        HttpJsonCallSettings.<ListBatchesRequest, ListBatchesResponse>newBuilder()
            .setMethodDescriptor(listBatchesMethodDescriptor)
            .setTypeRegistry(typeRegistry)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  builder.add("parent", String.valueOf(request.getParent()));
                  return builder.build();
                })
            .setResourceNameExtractor(request -> request.getParent())
            .build();
    HttpJsonCallSettings<DeleteBatchRequest, Empty> deleteBatchTransportSettings =
        HttpJsonCallSettings.<DeleteBatchRequest, Empty>newBuilder()
            .setMethodDescriptor(deleteBatchMethodDescriptor)
            .setTypeRegistry(typeRegistry)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  builder.add("name", String.valueOf(request.getName()));
                  return builder.build();
                })
            .setResourceNameExtractor(request -> request.getName())
            .build();
    HttpJsonCallSettings<SearchSparkApplicationsRequest, SearchSparkApplicationsResponse>
        searchSparkApplicationsTransportSettings =
            HttpJsonCallSettings
                .<SearchSparkApplicationsRequest, SearchSparkApplicationsResponse>newBuilder()
                .setMethodDescriptor(searchSparkApplicationsMethodDescriptor)
                .setTypeRegistry(typeRegistry)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("parent", String.valueOf(request.getParent()));
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getParent())
                .build();
    HttpJsonCallSettings<AccessSparkApplicationRequest, AccessSparkApplicationResponse>
        accessSparkApplicationTransportSettings =
            HttpJsonCallSettings
                .<AccessSparkApplicationRequest, AccessSparkApplicationResponse>newBuilder()
                .setMethodDescriptor(accessSparkApplicationMethodDescriptor)
                .setTypeRegistry(typeRegistry)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("name", String.valueOf(request.getName()));
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getName())
                .build();
    HttpJsonCallSettings<SearchSparkApplicationJobsRequest, SearchSparkApplicationJobsResponse>
        searchSparkApplicationJobsTransportSettings =
            HttpJsonCallSettings
                .<SearchSparkApplicationJobsRequest, SearchSparkApplicationJobsResponse>newBuilder()
                .setMethodDescriptor(searchSparkApplicationJobsMethodDescriptor)
                .setTypeRegistry(typeRegistry)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("name", String.valueOf(request.getName()));
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getName())
                .build();
    HttpJsonCallSettings<AccessSparkApplicationJobRequest, AccessSparkApplicationJobResponse>
        accessSparkApplicationJobTransportSettings =
            HttpJsonCallSettings
                .<AccessSparkApplicationJobRequest, AccessSparkApplicationJobResponse>newBuilder()
                .setMethodDescriptor(accessSparkApplicationJobMethodDescriptor)
                .setTypeRegistry(typeRegistry)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("name", String.valueOf(request.getName()));
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getName())
                .build();
    HttpJsonCallSettings<SearchSparkApplicationStagesRequest, SearchSparkApplicationStagesResponse>
        searchSparkApplicationStagesTransportSettings =
            HttpJsonCallSettings
                .<SearchSparkApplicationStagesRequest, SearchSparkApplicationStagesResponse>
                    newBuilder()
                .setMethodDescriptor(searchSparkApplicationStagesMethodDescriptor)
                .setTypeRegistry(typeRegistry)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("name", String.valueOf(request.getName()));
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getName())
                .build();
    HttpJsonCallSettings<
            SearchSparkApplicationStageAttemptsRequest, SearchSparkApplicationStageAttemptsResponse>
        searchSparkApplicationStageAttemptsTransportSettings =
            HttpJsonCallSettings
                .<SearchSparkApplicationStageAttemptsRequest,
                    SearchSparkApplicationStageAttemptsResponse>
                    newBuilder()
                .setMethodDescriptor(searchSparkApplicationStageAttemptsMethodDescriptor)
                .setTypeRegistry(typeRegistry)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("name", String.valueOf(request.getName()));
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getName())
                .build();
    HttpJsonCallSettings<
            AccessSparkApplicationStageAttemptRequest, AccessSparkApplicationStageAttemptResponse>
        accessSparkApplicationStageAttemptTransportSettings =
            HttpJsonCallSettings
                .<AccessSparkApplicationStageAttemptRequest,
                    AccessSparkApplicationStageAttemptResponse>
                    newBuilder()
                .setMethodDescriptor(accessSparkApplicationStageAttemptMethodDescriptor)
                .setTypeRegistry(typeRegistry)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("name", String.valueOf(request.getName()));
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getName())
                .build();
    HttpJsonCallSettings<
            SearchSparkApplicationStageAttemptTasksRequest,
            SearchSparkApplicationStageAttemptTasksResponse>
        searchSparkApplicationStageAttemptTasksTransportSettings =
            HttpJsonCallSettings
                .<SearchSparkApplicationStageAttemptTasksRequest,
                    SearchSparkApplicationStageAttemptTasksResponse>
                    newBuilder()
                .setMethodDescriptor(searchSparkApplicationStageAttemptTasksMethodDescriptor)
                .setTypeRegistry(typeRegistry)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("name", String.valueOf(request.getName()));
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getName())
                .build();
    HttpJsonCallSettings<
            SearchSparkApplicationExecutorsRequest, SearchSparkApplicationExecutorsResponse>
        searchSparkApplicationExecutorsTransportSettings =
            HttpJsonCallSettings
                .<SearchSparkApplicationExecutorsRequest, SearchSparkApplicationExecutorsResponse>
                    newBuilder()
                .setMethodDescriptor(searchSparkApplicationExecutorsMethodDescriptor)
                .setTypeRegistry(typeRegistry)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("name", String.valueOf(request.getName()));
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getName())
                .build();
    HttpJsonCallSettings<
            SearchSparkApplicationExecutorStageSummaryRequest,
            SearchSparkApplicationExecutorStageSummaryResponse>
        searchSparkApplicationExecutorStageSummaryTransportSettings =
            HttpJsonCallSettings
                .<SearchSparkApplicationExecutorStageSummaryRequest,
                    SearchSparkApplicationExecutorStageSummaryResponse>
                    newBuilder()
                .setMethodDescriptor(searchSparkApplicationExecutorStageSummaryMethodDescriptor)
                .setTypeRegistry(typeRegistry)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("name", String.valueOf(request.getName()));
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getName())
                .build();
    HttpJsonCallSettings<
            SearchSparkApplicationSqlQueriesRequest, SearchSparkApplicationSqlQueriesResponse>
        searchSparkApplicationSqlQueriesTransportSettings =
            HttpJsonCallSettings
                .<SearchSparkApplicationSqlQueriesRequest, SearchSparkApplicationSqlQueriesResponse>
                    newBuilder()
                .setMethodDescriptor(searchSparkApplicationSqlQueriesMethodDescriptor)
                .setTypeRegistry(typeRegistry)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("name", String.valueOf(request.getName()));
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getName())
                .build();
    HttpJsonCallSettings<
            AccessSparkApplicationSqlQueryRequest, AccessSparkApplicationSqlQueryResponse>
        accessSparkApplicationSqlQueryTransportSettings =
            HttpJsonCallSettings
                .<AccessSparkApplicationSqlQueryRequest, AccessSparkApplicationSqlQueryResponse>
                    newBuilder()
                .setMethodDescriptor(accessSparkApplicationSqlQueryMethodDescriptor)
                .setTypeRegistry(typeRegistry)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("name", String.valueOf(request.getName()));
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getName())
                .build();
    HttpJsonCallSettings<
            AccessSparkApplicationSqlSparkPlanGraphRequest,
            AccessSparkApplicationSqlSparkPlanGraphResponse>
        accessSparkApplicationSqlSparkPlanGraphTransportSettings =
            HttpJsonCallSettings
                .<AccessSparkApplicationSqlSparkPlanGraphRequest,
                    AccessSparkApplicationSqlSparkPlanGraphResponse>
                    newBuilder()
                .setMethodDescriptor(accessSparkApplicationSqlSparkPlanGraphMethodDescriptor)
                .setTypeRegistry(typeRegistry)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("name", String.valueOf(request.getName()));
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getName())
                .build();
    HttpJsonCallSettings<
            AccessSparkApplicationStageRddOperationGraphRequest,
            AccessSparkApplicationStageRddOperationGraphResponse>
        accessSparkApplicationStageRddOperationGraphTransportSettings =
            HttpJsonCallSettings
                .<AccessSparkApplicationStageRddOperationGraphRequest,
                    AccessSparkApplicationStageRddOperationGraphResponse>
                    newBuilder()
                .setMethodDescriptor(accessSparkApplicationStageRddOperationGraphMethodDescriptor)
                .setTypeRegistry(typeRegistry)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("name", String.valueOf(request.getName()));
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getName())
                .build();
    HttpJsonCallSettings<
            AccessSparkApplicationEnvironmentInfoRequest,
            AccessSparkApplicationEnvironmentInfoResponse>
        accessSparkApplicationEnvironmentInfoTransportSettings =
            HttpJsonCallSettings
                .<AccessSparkApplicationEnvironmentInfoRequest,
                    AccessSparkApplicationEnvironmentInfoResponse>
                    newBuilder()
                .setMethodDescriptor(accessSparkApplicationEnvironmentInfoMethodDescriptor)
                .setTypeRegistry(typeRegistry)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("name", String.valueOf(request.getName()));
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getName())
                .build();
    HttpJsonCallSettings<
            SummarizeSparkApplicationJobsRequest, SummarizeSparkApplicationJobsResponse>
        summarizeSparkApplicationJobsTransportSettings =
            HttpJsonCallSettings
                .<SummarizeSparkApplicationJobsRequest, SummarizeSparkApplicationJobsResponse>
                    newBuilder()
                .setMethodDescriptor(summarizeSparkApplicationJobsMethodDescriptor)
                .setTypeRegistry(typeRegistry)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("name", String.valueOf(request.getName()));
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getName())
                .build();
    HttpJsonCallSettings<
            SummarizeSparkApplicationStagesRequest, SummarizeSparkApplicationStagesResponse>
        summarizeSparkApplicationStagesTransportSettings =
            HttpJsonCallSettings
                .<SummarizeSparkApplicationStagesRequest, SummarizeSparkApplicationStagesResponse>
                    newBuilder()
                .setMethodDescriptor(summarizeSparkApplicationStagesMethodDescriptor)
                .setTypeRegistry(typeRegistry)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("name", String.valueOf(request.getName()));
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getName())
                .build();
    HttpJsonCallSettings<
            SummarizeSparkApplicationStageAttemptTasksRequest,
            SummarizeSparkApplicationStageAttemptTasksResponse>
        summarizeSparkApplicationStageAttemptTasksTransportSettings =
            HttpJsonCallSettings
                .<SummarizeSparkApplicationStageAttemptTasksRequest,
                    SummarizeSparkApplicationStageAttemptTasksResponse>
                    newBuilder()
                .setMethodDescriptor(summarizeSparkApplicationStageAttemptTasksMethodDescriptor)
                .setTypeRegistry(typeRegistry)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("name", String.valueOf(request.getName()));
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getName())
                .build();
    HttpJsonCallSettings<
            SummarizeSparkApplicationExecutorsRequest, SummarizeSparkApplicationExecutorsResponse>
        summarizeSparkApplicationExecutorsTransportSettings =
            HttpJsonCallSettings
                .<SummarizeSparkApplicationExecutorsRequest,
                    SummarizeSparkApplicationExecutorsResponse>
                    newBuilder()
                .setMethodDescriptor(summarizeSparkApplicationExecutorsMethodDescriptor)
                .setTypeRegistry(typeRegistry)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("name", String.valueOf(request.getName()));
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getName())
                .build();
    HttpJsonCallSettings<
            SearchSparkApplicationNativeSqlQueriesRequest,
            SearchSparkApplicationNativeSqlQueriesResponse>
        searchSparkApplicationNativeSqlQueriesTransportSettings =
            HttpJsonCallSettings
                .<SearchSparkApplicationNativeSqlQueriesRequest,
                    SearchSparkApplicationNativeSqlQueriesResponse>
                    newBuilder()
                .setMethodDescriptor(searchSparkApplicationNativeSqlQueriesMethodDescriptor)
                .setTypeRegistry(typeRegistry)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("name", String.valueOf(request.getName()));
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getName())
                .build();
    HttpJsonCallSettings<
            AccessSparkApplicationNativeSqlQueryRequest,
            AccessSparkApplicationNativeSqlQueryResponse>
        accessSparkApplicationNativeSqlQueryTransportSettings =
            HttpJsonCallSettings
                .<AccessSparkApplicationNativeSqlQueryRequest,
                    AccessSparkApplicationNativeSqlQueryResponse>
                    newBuilder()
                .setMethodDescriptor(accessSparkApplicationNativeSqlQueryMethodDescriptor)
                .setTypeRegistry(typeRegistry)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("name", String.valueOf(request.getName()));
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getName())
                .build();
    HttpJsonCallSettings<
            AccessSparkApplicationNativeBuildInfoRequest,
            AccessSparkApplicationNativeBuildInfoResponse>
        accessSparkApplicationNativeBuildInfoTransportSettings =
            HttpJsonCallSettings
                .<AccessSparkApplicationNativeBuildInfoRequest,
                    AccessSparkApplicationNativeBuildInfoResponse>
                    newBuilder()
                .setMethodDescriptor(accessSparkApplicationNativeBuildInfoMethodDescriptor)
                .setTypeRegistry(typeRegistry)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("name", String.valueOf(request.getName()));
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getName())
                .build();
    HttpJsonCallSettings<SetIamPolicyRequest, Policy> setIamPolicyTransportSettings =
        HttpJsonCallSettings.<SetIamPolicyRequest, Policy>newBuilder()
            .setMethodDescriptor(setIamPolicyMethodDescriptor)
            .setTypeRegistry(typeRegistry)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  builder.add("resource", String.valueOf(request.getResource()));
                  return builder.build();
                })
            .setResourceNameExtractor(request -> request.getResource())
            .build();
    HttpJsonCallSettings<GetIamPolicyRequest, Policy> getIamPolicyTransportSettings =
        HttpJsonCallSettings.<GetIamPolicyRequest, Policy>newBuilder()
            .setMethodDescriptor(getIamPolicyMethodDescriptor)
            .setTypeRegistry(typeRegistry)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  builder.add("resource", String.valueOf(request.getResource()));
                  return builder.build();
                })
            .setResourceNameExtractor(request -> request.getResource())
            .build();
    HttpJsonCallSettings<TestIamPermissionsRequest, TestIamPermissionsResponse>
        testIamPermissionsTransportSettings =
            HttpJsonCallSettings.<TestIamPermissionsRequest, TestIamPermissionsResponse>newBuilder()
                .setMethodDescriptor(testIamPermissionsMethodDescriptor)
                .setTypeRegistry(typeRegistry)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("resource", String.valueOf(request.getResource()));
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getResource())
                .build();

    this.createBatchCallable =
        callableFactory.createUnaryCallable(
            createBatchTransportSettings, settings.createBatchSettings(), clientContext);
    this.createBatchOperationCallable =
        callableFactory.createOperationCallable(
            createBatchTransportSettings,
            settings.createBatchOperationSettings(),
            clientContext,
            httpJsonOperationsStub);
    this.getBatchCallable =
        callableFactory.createUnaryCallable(
            getBatchTransportSettings, settings.getBatchSettings(), clientContext);
    this.listBatchesCallable =
        callableFactory.createUnaryCallable(
            listBatchesTransportSettings, settings.listBatchesSettings(), clientContext);
    this.listBatchesPagedCallable =
        callableFactory.createPagedCallable(
            listBatchesTransportSettings, settings.listBatchesSettings(), clientContext);
    this.deleteBatchCallable =
        callableFactory.createUnaryCallable(
            deleteBatchTransportSettings, settings.deleteBatchSettings(), clientContext);
    this.searchSparkApplicationsCallable =
        callableFactory.createUnaryCallable(
            searchSparkApplicationsTransportSettings,
            settings.searchSparkApplicationsSettings(),
            clientContext);
    this.searchSparkApplicationsPagedCallable =
        callableFactory.createPagedCallable(
            searchSparkApplicationsTransportSettings,
            settings.searchSparkApplicationsSettings(),
            clientContext);
    this.accessSparkApplicationCallable =
        callableFactory.createUnaryCallable(
            accessSparkApplicationTransportSettings,
            settings.accessSparkApplicationSettings(),
            clientContext);
    this.searchSparkApplicationJobsCallable =
        callableFactory.createUnaryCallable(
            searchSparkApplicationJobsTransportSettings,
            settings.searchSparkApplicationJobsSettings(),
            clientContext);
    this.searchSparkApplicationJobsPagedCallable =
        callableFactory.createPagedCallable(
            searchSparkApplicationJobsTransportSettings,
            settings.searchSparkApplicationJobsSettings(),
            clientContext);
    this.accessSparkApplicationJobCallable =
        callableFactory.createUnaryCallable(
            accessSparkApplicationJobTransportSettings,
            settings.accessSparkApplicationJobSettings(),
            clientContext);
    this.searchSparkApplicationStagesCallable =
        callableFactory.createUnaryCallable(
            searchSparkApplicationStagesTransportSettings,
            settings.searchSparkApplicationStagesSettings(),
            clientContext);
    this.searchSparkApplicationStagesPagedCallable =
        callableFactory.createPagedCallable(
            searchSparkApplicationStagesTransportSettings,
            settings.searchSparkApplicationStagesSettings(),
            clientContext);
    this.searchSparkApplicationStageAttemptsCallable =
        callableFactory.createUnaryCallable(
            searchSparkApplicationStageAttemptsTransportSettings,
            settings.searchSparkApplicationStageAttemptsSettings(),
            clientContext);
    this.searchSparkApplicationStageAttemptsPagedCallable =
        callableFactory.createPagedCallable(
            searchSparkApplicationStageAttemptsTransportSettings,
            settings.searchSparkApplicationStageAttemptsSettings(),
            clientContext);
    this.accessSparkApplicationStageAttemptCallable =
        callableFactory.createUnaryCallable(
            accessSparkApplicationStageAttemptTransportSettings,
            settings.accessSparkApplicationStageAttemptSettings(),
            clientContext);
    this.searchSparkApplicationStageAttemptTasksCallable =
        callableFactory.createUnaryCallable(
            searchSparkApplicationStageAttemptTasksTransportSettings,
            settings.searchSparkApplicationStageAttemptTasksSettings(),
            clientContext);
    this.searchSparkApplicationStageAttemptTasksPagedCallable =
        callableFactory.createPagedCallable(
            searchSparkApplicationStageAttemptTasksTransportSettings,
            settings.searchSparkApplicationStageAttemptTasksSettings(),
            clientContext);
    this.searchSparkApplicationExecutorsCallable =
        callableFactory.createUnaryCallable(
            searchSparkApplicationExecutorsTransportSettings,
            settings.searchSparkApplicationExecutorsSettings(),
            clientContext);
    this.searchSparkApplicationExecutorsPagedCallable =
        callableFactory.createPagedCallable(
            searchSparkApplicationExecutorsTransportSettings,
            settings.searchSparkApplicationExecutorsSettings(),
            clientContext);
    this.searchSparkApplicationExecutorStageSummaryCallable =
        callableFactory.createUnaryCallable(
            searchSparkApplicationExecutorStageSummaryTransportSettings,
            settings.searchSparkApplicationExecutorStageSummarySettings(),
            clientContext);
    this.searchSparkApplicationExecutorStageSummaryPagedCallable =
        callableFactory.createPagedCallable(
            searchSparkApplicationExecutorStageSummaryTransportSettings,
            settings.searchSparkApplicationExecutorStageSummarySettings(),
            clientContext);
    this.searchSparkApplicationSqlQueriesCallable =
        callableFactory.createUnaryCallable(
            searchSparkApplicationSqlQueriesTransportSettings,
            settings.searchSparkApplicationSqlQueriesSettings(),
            clientContext);
    this.searchSparkApplicationSqlQueriesPagedCallable =
        callableFactory.createPagedCallable(
            searchSparkApplicationSqlQueriesTransportSettings,
            settings.searchSparkApplicationSqlQueriesSettings(),
            clientContext);
    this.accessSparkApplicationSqlQueryCallable =
        callableFactory.createUnaryCallable(
            accessSparkApplicationSqlQueryTransportSettings,
            settings.accessSparkApplicationSqlQuerySettings(),
            clientContext);
    this.accessSparkApplicationSqlSparkPlanGraphCallable =
        callableFactory.createUnaryCallable(
            accessSparkApplicationSqlSparkPlanGraphTransportSettings,
            settings.accessSparkApplicationSqlSparkPlanGraphSettings(),
            clientContext);
    this.accessSparkApplicationStageRddOperationGraphCallable =
        callableFactory.createUnaryCallable(
            accessSparkApplicationStageRddOperationGraphTransportSettings,
            settings.accessSparkApplicationStageRddOperationGraphSettings(),
            clientContext);
    this.accessSparkApplicationEnvironmentInfoCallable =
        callableFactory.createUnaryCallable(
            accessSparkApplicationEnvironmentInfoTransportSettings,
            settings.accessSparkApplicationEnvironmentInfoSettings(),
            clientContext);
    this.summarizeSparkApplicationJobsCallable =
        callableFactory.createUnaryCallable(
            summarizeSparkApplicationJobsTransportSettings,
            settings.summarizeSparkApplicationJobsSettings(),
            clientContext);
    this.summarizeSparkApplicationStagesCallable =
        callableFactory.createUnaryCallable(
            summarizeSparkApplicationStagesTransportSettings,
            settings.summarizeSparkApplicationStagesSettings(),
            clientContext);
    this.summarizeSparkApplicationStageAttemptTasksCallable =
        callableFactory.createUnaryCallable(
            summarizeSparkApplicationStageAttemptTasksTransportSettings,
            settings.summarizeSparkApplicationStageAttemptTasksSettings(),
            clientContext);
    this.summarizeSparkApplicationExecutorsCallable =
        callableFactory.createUnaryCallable(
            summarizeSparkApplicationExecutorsTransportSettings,
            settings.summarizeSparkApplicationExecutorsSettings(),
            clientContext);
    this.searchSparkApplicationNativeSqlQueriesCallable =
        callableFactory.createUnaryCallable(
            searchSparkApplicationNativeSqlQueriesTransportSettings,
            settings.searchSparkApplicationNativeSqlQueriesSettings(),
            clientContext);
    this.searchSparkApplicationNativeSqlQueriesPagedCallable =
        callableFactory.createPagedCallable(
            searchSparkApplicationNativeSqlQueriesTransportSettings,
            settings.searchSparkApplicationNativeSqlQueriesSettings(),
            clientContext);
    this.accessSparkApplicationNativeSqlQueryCallable =
        callableFactory.createUnaryCallable(
            accessSparkApplicationNativeSqlQueryTransportSettings,
            settings.accessSparkApplicationNativeSqlQuerySettings(),
            clientContext);
    this.accessSparkApplicationNativeBuildInfoCallable =
        callableFactory.createUnaryCallable(
            accessSparkApplicationNativeBuildInfoTransportSettings,
            settings.accessSparkApplicationNativeBuildInfoSettings(),
            clientContext);
    this.setIamPolicyCallable =
        callableFactory.createUnaryCallable(
            setIamPolicyTransportSettings, settings.setIamPolicySettings(), clientContext);
    this.getIamPolicyCallable =
        callableFactory.createUnaryCallable(
            getIamPolicyTransportSettings, settings.getIamPolicySettings(), clientContext);
    this.testIamPermissionsCallable =
        callableFactory.createUnaryCallable(
            testIamPermissionsTransportSettings,
            settings.testIamPermissionsSettings(),
            clientContext);

    this.backgroundResources =
        new BackgroundResourceAggregation(clientContext.getBackgroundResources());
  }

  @InternalApi
  public static List<ApiMethodDescriptor> getMethodDescriptors() {
    List<ApiMethodDescriptor> methodDescriptors = new ArrayList<>();
    methodDescriptors.add(createBatchMethodDescriptor);
    methodDescriptors.add(getBatchMethodDescriptor);
    methodDescriptors.add(listBatchesMethodDescriptor);
    methodDescriptors.add(deleteBatchMethodDescriptor);
    methodDescriptors.add(searchSparkApplicationsMethodDescriptor);
    methodDescriptors.add(accessSparkApplicationMethodDescriptor);
    methodDescriptors.add(searchSparkApplicationJobsMethodDescriptor);
    methodDescriptors.add(accessSparkApplicationJobMethodDescriptor);
    methodDescriptors.add(searchSparkApplicationStagesMethodDescriptor);
    methodDescriptors.add(searchSparkApplicationStageAttemptsMethodDescriptor);
    methodDescriptors.add(accessSparkApplicationStageAttemptMethodDescriptor);
    methodDescriptors.add(searchSparkApplicationStageAttemptTasksMethodDescriptor);
    methodDescriptors.add(searchSparkApplicationExecutorsMethodDescriptor);
    methodDescriptors.add(searchSparkApplicationExecutorStageSummaryMethodDescriptor);
    methodDescriptors.add(searchSparkApplicationSqlQueriesMethodDescriptor);
    methodDescriptors.add(accessSparkApplicationSqlQueryMethodDescriptor);
    methodDescriptors.add(accessSparkApplicationSqlSparkPlanGraphMethodDescriptor);
    methodDescriptors.add(accessSparkApplicationStageRddOperationGraphMethodDescriptor);
    methodDescriptors.add(accessSparkApplicationEnvironmentInfoMethodDescriptor);
    methodDescriptors.add(summarizeSparkApplicationJobsMethodDescriptor);
    methodDescriptors.add(summarizeSparkApplicationStagesMethodDescriptor);
    methodDescriptors.add(summarizeSparkApplicationStageAttemptTasksMethodDescriptor);
    methodDescriptors.add(summarizeSparkApplicationExecutorsMethodDescriptor);
    methodDescriptors.add(searchSparkApplicationNativeSqlQueriesMethodDescriptor);
    methodDescriptors.add(accessSparkApplicationNativeSqlQueryMethodDescriptor);
    methodDescriptors.add(accessSparkApplicationNativeBuildInfoMethodDescriptor);
    methodDescriptors.add(setIamPolicyMethodDescriptor);
    methodDescriptors.add(getIamPolicyMethodDescriptor);
    methodDescriptors.add(testIamPermissionsMethodDescriptor);
    return methodDescriptors;
  }

  public HttpJsonOperationsStub getHttpJsonOperationsStub() {
    return httpJsonOperationsStub;
  }

  @Override
  public UnaryCallable<CreateBatchRequest, Operation> createBatchCallable() {
    return createBatchCallable;
  }

  @Override
  public OperationCallable<CreateBatchRequest, Batch, BatchOperationMetadata>
      createBatchOperationCallable() {
    return createBatchOperationCallable;
  }

  @Override
  public UnaryCallable<GetBatchRequest, Batch> getBatchCallable() {
    return getBatchCallable;
  }

  @Override
  public UnaryCallable<ListBatchesRequest, ListBatchesResponse> listBatchesCallable() {
    return listBatchesCallable;
  }

  @Override
  public UnaryCallable<ListBatchesRequest, ListBatchesPagedResponse> listBatchesPagedCallable() {
    return listBatchesPagedCallable;
  }

  @Override
  public UnaryCallable<DeleteBatchRequest, Empty> deleteBatchCallable() {
    return deleteBatchCallable;
  }

  @Override
  public UnaryCallable<SearchSparkApplicationsRequest, SearchSparkApplicationsResponse>
      searchSparkApplicationsCallable() {
    return searchSparkApplicationsCallable;
  }

  @Override
  public UnaryCallable<SearchSparkApplicationsRequest, SearchSparkApplicationsPagedResponse>
      searchSparkApplicationsPagedCallable() {
    return searchSparkApplicationsPagedCallable;
  }

  @Override
  public UnaryCallable<AccessSparkApplicationRequest, AccessSparkApplicationResponse>
      accessSparkApplicationCallable() {
    return accessSparkApplicationCallable;
  }

  @Override
  public UnaryCallable<SearchSparkApplicationJobsRequest, SearchSparkApplicationJobsResponse>
      searchSparkApplicationJobsCallable() {
    return searchSparkApplicationJobsCallable;
  }

  @Override
  public UnaryCallable<SearchSparkApplicationJobsRequest, SearchSparkApplicationJobsPagedResponse>
      searchSparkApplicationJobsPagedCallable() {
    return searchSparkApplicationJobsPagedCallable;
  }

  @Override
  public UnaryCallable<AccessSparkApplicationJobRequest, AccessSparkApplicationJobResponse>
      accessSparkApplicationJobCallable() {
    return accessSparkApplicationJobCallable;
  }

  @Override
  public UnaryCallable<SearchSparkApplicationStagesRequest, SearchSparkApplicationStagesResponse>
      searchSparkApplicationStagesCallable() {
    return searchSparkApplicationStagesCallable;
  }

  @Override
  public UnaryCallable<
          SearchSparkApplicationStagesRequest, SearchSparkApplicationStagesPagedResponse>
      searchSparkApplicationStagesPagedCallable() {
    return searchSparkApplicationStagesPagedCallable;
  }

  @Override
  public UnaryCallable<
          SearchSparkApplicationStageAttemptsRequest, SearchSparkApplicationStageAttemptsResponse>
      searchSparkApplicationStageAttemptsCallable() {
    return searchSparkApplicationStageAttemptsCallable;
  }

  @Override
  public UnaryCallable<
          SearchSparkApplicationStageAttemptsRequest,
          SearchSparkApplicationStageAttemptsPagedResponse>
      searchSparkApplicationStageAttemptsPagedCallable() {
    return searchSparkApplicationStageAttemptsPagedCallable;
  }

  @Override
  public UnaryCallable<
          AccessSparkApplicationStageAttemptRequest, AccessSparkApplicationStageAttemptResponse>
      accessSparkApplicationStageAttemptCallable() {
    return accessSparkApplicationStageAttemptCallable;
  }

  @Override
  public UnaryCallable<
          SearchSparkApplicationStageAttemptTasksRequest,
          SearchSparkApplicationStageAttemptTasksResponse>
      searchSparkApplicationStageAttemptTasksCallable() {
    return searchSparkApplicationStageAttemptTasksCallable;
  }

  @Override
  public UnaryCallable<
          SearchSparkApplicationStageAttemptTasksRequest,
          SearchSparkApplicationStageAttemptTasksPagedResponse>
      searchSparkApplicationStageAttemptTasksPagedCallable() {
    return searchSparkApplicationStageAttemptTasksPagedCallable;
  }

  @Override
  public UnaryCallable<
          SearchSparkApplicationExecutorsRequest, SearchSparkApplicationExecutorsResponse>
      searchSparkApplicationExecutorsCallable() {
    return searchSparkApplicationExecutorsCallable;
  }

  @Override
  public UnaryCallable<
          SearchSparkApplicationExecutorsRequest, SearchSparkApplicationExecutorsPagedResponse>
      searchSparkApplicationExecutorsPagedCallable() {
    return searchSparkApplicationExecutorsPagedCallable;
  }

  @Override
  public UnaryCallable<
          SearchSparkApplicationExecutorStageSummaryRequest,
          SearchSparkApplicationExecutorStageSummaryResponse>
      searchSparkApplicationExecutorStageSummaryCallable() {
    return searchSparkApplicationExecutorStageSummaryCallable;
  }

  @Override
  public UnaryCallable<
          SearchSparkApplicationExecutorStageSummaryRequest,
          SearchSparkApplicationExecutorStageSummaryPagedResponse>
      searchSparkApplicationExecutorStageSummaryPagedCallable() {
    return searchSparkApplicationExecutorStageSummaryPagedCallable;
  }

  @Override
  public UnaryCallable<
          SearchSparkApplicationSqlQueriesRequest, SearchSparkApplicationSqlQueriesResponse>
      searchSparkApplicationSqlQueriesCallable() {
    return searchSparkApplicationSqlQueriesCallable;
  }

  @Override
  public UnaryCallable<
          SearchSparkApplicationSqlQueriesRequest, SearchSparkApplicationSqlQueriesPagedResponse>
      searchSparkApplicationSqlQueriesPagedCallable() {
    return searchSparkApplicationSqlQueriesPagedCallable;
  }

  @Override
  public UnaryCallable<
          AccessSparkApplicationSqlQueryRequest, AccessSparkApplicationSqlQueryResponse>
      accessSparkApplicationSqlQueryCallable() {
    return accessSparkApplicationSqlQueryCallable;
  }

  @Override
  public UnaryCallable<
          AccessSparkApplicationSqlSparkPlanGraphRequest,
          AccessSparkApplicationSqlSparkPlanGraphResponse>
      accessSparkApplicationSqlSparkPlanGraphCallable() {
    return accessSparkApplicationSqlSparkPlanGraphCallable;
  }

  @Override
  public UnaryCallable<
          AccessSparkApplicationStageRddOperationGraphRequest,
          AccessSparkApplicationStageRddOperationGraphResponse>
      accessSparkApplicationStageRddOperationGraphCallable() {
    return accessSparkApplicationStageRddOperationGraphCallable;
  }

  @Override
  public UnaryCallable<
          AccessSparkApplicationEnvironmentInfoRequest,
          AccessSparkApplicationEnvironmentInfoResponse>
      accessSparkApplicationEnvironmentInfoCallable() {
    return accessSparkApplicationEnvironmentInfoCallable;
  }

  @Override
  public UnaryCallable<SummarizeSparkApplicationJobsRequest, SummarizeSparkApplicationJobsResponse>
      summarizeSparkApplicationJobsCallable() {
    return summarizeSparkApplicationJobsCallable;
  }

  @Override
  public UnaryCallable<
          SummarizeSparkApplicationStagesRequest, SummarizeSparkApplicationStagesResponse>
      summarizeSparkApplicationStagesCallable() {
    return summarizeSparkApplicationStagesCallable;
  }

  @Override
  public UnaryCallable<
          SummarizeSparkApplicationStageAttemptTasksRequest,
          SummarizeSparkApplicationStageAttemptTasksResponse>
      summarizeSparkApplicationStageAttemptTasksCallable() {
    return summarizeSparkApplicationStageAttemptTasksCallable;
  }

  @Override
  public UnaryCallable<
          SummarizeSparkApplicationExecutorsRequest, SummarizeSparkApplicationExecutorsResponse>
      summarizeSparkApplicationExecutorsCallable() {
    return summarizeSparkApplicationExecutorsCallable;
  }

  @Override
  public UnaryCallable<
          SearchSparkApplicationNativeSqlQueriesRequest,
          SearchSparkApplicationNativeSqlQueriesResponse>
      searchSparkApplicationNativeSqlQueriesCallable() {
    return searchSparkApplicationNativeSqlQueriesCallable;
  }

  @Override
  public UnaryCallable<
          SearchSparkApplicationNativeSqlQueriesRequest,
          SearchSparkApplicationNativeSqlQueriesPagedResponse>
      searchSparkApplicationNativeSqlQueriesPagedCallable() {
    return searchSparkApplicationNativeSqlQueriesPagedCallable;
  }

  @Override
  public UnaryCallable<
          AccessSparkApplicationNativeSqlQueryRequest, AccessSparkApplicationNativeSqlQueryResponse>
      accessSparkApplicationNativeSqlQueryCallable() {
    return accessSparkApplicationNativeSqlQueryCallable;
  }

  @Override
  public UnaryCallable<
          AccessSparkApplicationNativeBuildInfoRequest,
          AccessSparkApplicationNativeBuildInfoResponse>
      accessSparkApplicationNativeBuildInfoCallable() {
    return accessSparkApplicationNativeBuildInfoCallable;
  }

  @Override
  public UnaryCallable<SetIamPolicyRequest, Policy> setIamPolicyCallable() {
    return setIamPolicyCallable;
  }

  @Override
  public UnaryCallable<GetIamPolicyRequest, Policy> getIamPolicyCallable() {
    return getIamPolicyCallable;
  }

  @Override
  public UnaryCallable<TestIamPermissionsRequest, TestIamPermissionsResponse>
      testIamPermissionsCallable() {
    return testIamPermissionsCallable;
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

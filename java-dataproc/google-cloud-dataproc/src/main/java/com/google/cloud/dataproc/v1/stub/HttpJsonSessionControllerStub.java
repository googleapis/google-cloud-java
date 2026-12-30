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

import static com.google.cloud.dataproc.v1.SessionControllerClient.ListSessionsPagedResponse;
import static com.google.cloud.dataproc.v1.SessionControllerClient.SearchSessionSparkApplicationExecutorStageSummaryPagedResponse;
import static com.google.cloud.dataproc.v1.SessionControllerClient.SearchSessionSparkApplicationExecutorsPagedResponse;
import static com.google.cloud.dataproc.v1.SessionControllerClient.SearchSessionSparkApplicationJobsPagedResponse;
import static com.google.cloud.dataproc.v1.SessionControllerClient.SearchSessionSparkApplicationNativeSqlQueriesPagedResponse;
import static com.google.cloud.dataproc.v1.SessionControllerClient.SearchSessionSparkApplicationSqlQueriesPagedResponse;
import static com.google.cloud.dataproc.v1.SessionControllerClient.SearchSessionSparkApplicationStageAttemptTasksPagedResponse;
import static com.google.cloud.dataproc.v1.SessionControllerClient.SearchSessionSparkApplicationStageAttemptsPagedResponse;
import static com.google.cloud.dataproc.v1.SessionControllerClient.SearchSessionSparkApplicationStagesPagedResponse;
import static com.google.cloud.dataproc.v1.SessionControllerClient.SearchSessionSparkApplicationsPagedResponse;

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
import com.google.cloud.dataproc.v1.AccessSessionSparkApplicationEnvironmentInfoRequest;
import com.google.cloud.dataproc.v1.AccessSessionSparkApplicationEnvironmentInfoResponse;
import com.google.cloud.dataproc.v1.AccessSessionSparkApplicationJobRequest;
import com.google.cloud.dataproc.v1.AccessSessionSparkApplicationJobResponse;
import com.google.cloud.dataproc.v1.AccessSessionSparkApplicationNativeBuildInfoRequest;
import com.google.cloud.dataproc.v1.AccessSessionSparkApplicationNativeBuildInfoResponse;
import com.google.cloud.dataproc.v1.AccessSessionSparkApplicationNativeSqlQueryRequest;
import com.google.cloud.dataproc.v1.AccessSessionSparkApplicationNativeSqlQueryResponse;
import com.google.cloud.dataproc.v1.AccessSessionSparkApplicationRequest;
import com.google.cloud.dataproc.v1.AccessSessionSparkApplicationResponse;
import com.google.cloud.dataproc.v1.AccessSessionSparkApplicationSqlQueryRequest;
import com.google.cloud.dataproc.v1.AccessSessionSparkApplicationSqlQueryResponse;
import com.google.cloud.dataproc.v1.AccessSessionSparkApplicationSqlSparkPlanGraphRequest;
import com.google.cloud.dataproc.v1.AccessSessionSparkApplicationSqlSparkPlanGraphResponse;
import com.google.cloud.dataproc.v1.AccessSessionSparkApplicationStageAttemptRequest;
import com.google.cloud.dataproc.v1.AccessSessionSparkApplicationStageAttemptResponse;
import com.google.cloud.dataproc.v1.AccessSessionSparkApplicationStageRddOperationGraphRequest;
import com.google.cloud.dataproc.v1.AccessSessionSparkApplicationStageRddOperationGraphResponse;
import com.google.cloud.dataproc.v1.CreateSessionRequest;
import com.google.cloud.dataproc.v1.DeleteSessionRequest;
import com.google.cloud.dataproc.v1.GetSessionRequest;
import com.google.cloud.dataproc.v1.ListSessionsRequest;
import com.google.cloud.dataproc.v1.ListSessionsResponse;
import com.google.cloud.dataproc.v1.SearchSessionSparkApplicationExecutorStageSummaryRequest;
import com.google.cloud.dataproc.v1.SearchSessionSparkApplicationExecutorStageSummaryResponse;
import com.google.cloud.dataproc.v1.SearchSessionSparkApplicationExecutorsRequest;
import com.google.cloud.dataproc.v1.SearchSessionSparkApplicationExecutorsResponse;
import com.google.cloud.dataproc.v1.SearchSessionSparkApplicationJobsRequest;
import com.google.cloud.dataproc.v1.SearchSessionSparkApplicationJobsResponse;
import com.google.cloud.dataproc.v1.SearchSessionSparkApplicationNativeSqlQueriesRequest;
import com.google.cloud.dataproc.v1.SearchSessionSparkApplicationNativeSqlQueriesResponse;
import com.google.cloud.dataproc.v1.SearchSessionSparkApplicationSqlQueriesRequest;
import com.google.cloud.dataproc.v1.SearchSessionSparkApplicationSqlQueriesResponse;
import com.google.cloud.dataproc.v1.SearchSessionSparkApplicationStageAttemptTasksRequest;
import com.google.cloud.dataproc.v1.SearchSessionSparkApplicationStageAttemptTasksResponse;
import com.google.cloud.dataproc.v1.SearchSessionSparkApplicationStageAttemptsRequest;
import com.google.cloud.dataproc.v1.SearchSessionSparkApplicationStageAttemptsResponse;
import com.google.cloud.dataproc.v1.SearchSessionSparkApplicationStagesRequest;
import com.google.cloud.dataproc.v1.SearchSessionSparkApplicationStagesResponse;
import com.google.cloud.dataproc.v1.SearchSessionSparkApplicationsRequest;
import com.google.cloud.dataproc.v1.SearchSessionSparkApplicationsResponse;
import com.google.cloud.dataproc.v1.Session;
import com.google.cloud.dataproc.v1.SessionOperationMetadata;
import com.google.cloud.dataproc.v1.SummarizeSessionSparkApplicationExecutorsRequest;
import com.google.cloud.dataproc.v1.SummarizeSessionSparkApplicationExecutorsResponse;
import com.google.cloud.dataproc.v1.SummarizeSessionSparkApplicationJobsRequest;
import com.google.cloud.dataproc.v1.SummarizeSessionSparkApplicationJobsResponse;
import com.google.cloud.dataproc.v1.SummarizeSessionSparkApplicationStageAttemptTasksRequest;
import com.google.cloud.dataproc.v1.SummarizeSessionSparkApplicationStageAttemptTasksResponse;
import com.google.cloud.dataproc.v1.SummarizeSessionSparkApplicationStagesRequest;
import com.google.cloud.dataproc.v1.SummarizeSessionSparkApplicationStagesResponse;
import com.google.cloud.dataproc.v1.TerminateSessionRequest;
import com.google.common.collect.ImmutableMap;
import com.google.iam.v1.GetIamPolicyRequest;
import com.google.iam.v1.Policy;
import com.google.iam.v1.SetIamPolicyRequest;
import com.google.iam.v1.TestIamPermissionsRequest;
import com.google.iam.v1.TestIamPermissionsResponse;
import com.google.longrunning.Operation;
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
 * REST stub implementation for the SessionController service API.
 *
 * <p>This class is for advanced usage and reflects the underlying API directly.
 */
@NullMarked
@Generated("by gapic-generator-java")
public class HttpJsonSessionControllerStub extends SessionControllerStub {
  private static final TypeRegistry typeRegistry =
      TypeRegistry.newBuilder()
          .add(SessionOperationMetadata.getDescriptor())
          .add(Session.getDescriptor())
          .build();

  private static final ApiMethodDescriptor<CreateSessionRequest, Operation>
      createSessionMethodDescriptor =
          ApiMethodDescriptor.<CreateSessionRequest, Operation>newBuilder()
              .setFullMethodName("google.cloud.dataproc.v1.SessionController/CreateSession")
              .setHttpMethod("POST")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<CreateSessionRequest>newBuilder()
                      .setPath(
                          "/v1/{parent=projects/*/locations/*}/sessions",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<CreateSessionRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "parent", request.getParent());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<CreateSessionRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "requestId", request.getRequestId());
                            serializer.putQueryParam(fields, "sessionId", request.getSessionId());
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(
                          request ->
                              ProtoRestSerializer.create()
                                  .toBody("session", request.getSession(), true))
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<Operation>newBuilder()
                      .setDefaultInstance(Operation.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .setOperationSnapshotFactory(
                  (CreateSessionRequest request, Operation response) ->
                      HttpJsonOperationSnapshot.create(response))
              .build();

  private static final ApiMethodDescriptor<GetSessionRequest, Session> getSessionMethodDescriptor =
      ApiMethodDescriptor.<GetSessionRequest, Session>newBuilder()
          .setFullMethodName("google.cloud.dataproc.v1.SessionController/GetSession")
          .setHttpMethod("GET")
          .setType(ApiMethodDescriptor.MethodType.UNARY)
          .setRequestFormatter(
              ProtoMessageRequestFormatter.<GetSessionRequest>newBuilder()
                  .setPath(
                      "/v1/{name=projects/*/locations/*/sessions/*}",
                      request -> {
                        Map<String, String> fields = new HashMap<>();
                        ProtoRestSerializer<GetSessionRequest> serializer =
                            ProtoRestSerializer.create();
                        serializer.putPathParam(fields, "name", request.getName());
                        return fields;
                      })
                  .setQueryParamsExtractor(
                      request -> {
                        Map<String, List<String>> fields = new HashMap<>();
                        ProtoRestSerializer<GetSessionRequest> serializer =
                            ProtoRestSerializer.create();
                        serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                        return fields;
                      })
                  .setRequestBodyExtractor(request -> null)
                  .build())
          .setResponseParser(
              ProtoMessageResponseParser.<Session>newBuilder()
                  .setDefaultInstance(Session.getDefaultInstance())
                  .setDefaultTypeRegistry(typeRegistry)
                  .build())
          .build();

  private static final ApiMethodDescriptor<ListSessionsRequest, ListSessionsResponse>
      listSessionsMethodDescriptor =
          ApiMethodDescriptor.<ListSessionsRequest, ListSessionsResponse>newBuilder()
              .setFullMethodName("google.cloud.dataproc.v1.SessionController/ListSessions")
              .setHttpMethod("GET")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<ListSessionsRequest>newBuilder()
                      .setPath(
                          "/v1/{parent=projects/*/locations/*}/sessions",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<ListSessionsRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "parent", request.getParent());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<ListSessionsRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "filter", request.getFilter());
                            serializer.putQueryParam(fields, "pageSize", request.getPageSize());
                            serializer.putQueryParam(fields, "pageToken", request.getPageToken());
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(request -> null)
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<ListSessionsResponse>newBuilder()
                      .setDefaultInstance(ListSessionsResponse.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<TerminateSessionRequest, Operation>
      terminateSessionMethodDescriptor =
          ApiMethodDescriptor.<TerminateSessionRequest, Operation>newBuilder()
              .setFullMethodName("google.cloud.dataproc.v1.SessionController/TerminateSession")
              .setHttpMethod("POST")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<TerminateSessionRequest>newBuilder()
                      .setPath(
                          "/v1/{name=projects/*/locations/*/sessions/*}:terminate",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<TerminateSessionRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "name", request.getName());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<TerminateSessionRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(
                          request ->
                              ProtoRestSerializer.create()
                                  .toBody("*", request.toBuilder().clearName().build(), true))
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<Operation>newBuilder()
                      .setDefaultInstance(Operation.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .setOperationSnapshotFactory(
                  (TerminateSessionRequest request, Operation response) ->
                      HttpJsonOperationSnapshot.create(response))
              .build();

  private static final ApiMethodDescriptor<DeleteSessionRequest, Operation>
      deleteSessionMethodDescriptor =
          ApiMethodDescriptor.<DeleteSessionRequest, Operation>newBuilder()
              .setFullMethodName("google.cloud.dataproc.v1.SessionController/DeleteSession")
              .setHttpMethod("DELETE")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<DeleteSessionRequest>newBuilder()
                      .setPath(
                          "/v1/{name=projects/*/locations/*/sessions/*}",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<DeleteSessionRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "name", request.getName());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<DeleteSessionRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "requestId", request.getRequestId());
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(request -> null)
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<Operation>newBuilder()
                      .setDefaultInstance(Operation.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .setOperationSnapshotFactory(
                  (DeleteSessionRequest request, Operation response) ->
                      HttpJsonOperationSnapshot.create(response))
              .build();

  private static final ApiMethodDescriptor<
          SearchSessionSparkApplicationsRequest, SearchSessionSparkApplicationsResponse>
      searchSessionSparkApplicationsMethodDescriptor =
          ApiMethodDescriptor
              .<SearchSessionSparkApplicationsRequest, SearchSessionSparkApplicationsResponse>
                  newBuilder()
              .setFullMethodName(
                  "google.cloud.dataproc.v1.SessionController/SearchSessionSparkApplications")
              .setHttpMethod("GET")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<SearchSessionSparkApplicationsRequest>newBuilder()
                      .setPath(
                          "/v1/{parent=projects/*/locations/*/sessions/*}/sparkApplications:search",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<SearchSessionSparkApplicationsRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "parent", request.getParent());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<SearchSessionSparkApplicationsRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "pageSize", request.getPageSize());
                            serializer.putQueryParam(fields, "pageToken", request.getPageToken());
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(request -> null)
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<SearchSessionSparkApplicationsResponse>newBuilder()
                      .setDefaultInstance(
                          SearchSessionSparkApplicationsResponse.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<
          AccessSessionSparkApplicationRequest, AccessSessionSparkApplicationResponse>
      accessSessionSparkApplicationMethodDescriptor =
          ApiMethodDescriptor
              .<AccessSessionSparkApplicationRequest, AccessSessionSparkApplicationResponse>
                  newBuilder()
              .setFullMethodName(
                  "google.cloud.dataproc.v1.SessionController/AccessSessionSparkApplication")
              .setHttpMethod("GET")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<AccessSessionSparkApplicationRequest>newBuilder()
                      .setPath(
                          "/v1/{name=projects/*/locations/*/sessions/*/sparkApplications/*}:access",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<AccessSessionSparkApplicationRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "name", request.getName());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<AccessSessionSparkApplicationRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "parent", request.getParent());
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(request -> null)
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<AccessSessionSparkApplicationResponse>newBuilder()
                      .setDefaultInstance(
                          AccessSessionSparkApplicationResponse.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<
          SearchSessionSparkApplicationJobsRequest, SearchSessionSparkApplicationJobsResponse>
      searchSessionSparkApplicationJobsMethodDescriptor =
          ApiMethodDescriptor
              .<SearchSessionSparkApplicationJobsRequest, SearchSessionSparkApplicationJobsResponse>
                  newBuilder()
              .setFullMethodName(
                  "google.cloud.dataproc.v1.SessionController/SearchSessionSparkApplicationJobs")
              .setHttpMethod("GET")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter
                      .<SearchSessionSparkApplicationJobsRequest>newBuilder()
                      .setPath(
                          "/v1/{name=projects/*/locations/*/sessions/*/sparkApplications/*}:searchJobs",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<SearchSessionSparkApplicationJobsRequest>
                                serializer = ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "name", request.getName());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<SearchSessionSparkApplicationJobsRequest>
                                serializer = ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "jobIds", request.getJobIdsList());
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
                  ProtoMessageResponseParser.<SearchSessionSparkApplicationJobsResponse>newBuilder()
                      .setDefaultInstance(
                          SearchSessionSparkApplicationJobsResponse.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<
          AccessSessionSparkApplicationJobRequest, AccessSessionSparkApplicationJobResponse>
      accessSessionSparkApplicationJobMethodDescriptor =
          ApiMethodDescriptor
              .<AccessSessionSparkApplicationJobRequest, AccessSessionSparkApplicationJobResponse>
                  newBuilder()
              .setFullMethodName(
                  "google.cloud.dataproc.v1.SessionController/AccessSessionSparkApplicationJob")
              .setHttpMethod("GET")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<AccessSessionSparkApplicationJobRequest>newBuilder()
                      .setPath(
                          "/v1/{name=projects/*/locations/*/sessions/*/sparkApplications/*}:accessJob",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<AccessSessionSparkApplicationJobRequest>
                                serializer = ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "name", request.getName());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<AccessSessionSparkApplicationJobRequest>
                                serializer = ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "jobId", request.getJobId());
                            serializer.putQueryParam(fields, "parent", request.getParent());
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(request -> null)
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<AccessSessionSparkApplicationJobResponse>newBuilder()
                      .setDefaultInstance(
                          AccessSessionSparkApplicationJobResponse.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<
          SearchSessionSparkApplicationStagesRequest, SearchSessionSparkApplicationStagesResponse>
      searchSessionSparkApplicationStagesMethodDescriptor =
          ApiMethodDescriptor
              .<SearchSessionSparkApplicationStagesRequest,
                  SearchSessionSparkApplicationStagesResponse>
                  newBuilder()
              .setFullMethodName(
                  "google.cloud.dataproc.v1.SessionController/SearchSessionSparkApplicationStages")
              .setHttpMethod("GET")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter
                      .<SearchSessionSparkApplicationStagesRequest>newBuilder()
                      .setPath(
                          "/v1/{name=projects/*/locations/*/sessions/*/sparkApplications/*}:searchStages",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<SearchSessionSparkApplicationStagesRequest>
                                serializer = ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "name", request.getName());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<SearchSessionSparkApplicationStagesRequest>
                                serializer = ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "pageSize", request.getPageSize());
                            serializer.putQueryParam(fields, "pageToken", request.getPageToken());
                            serializer.putQueryParam(fields, "parent", request.getParent());
                            serializer.putQueryParam(fields, "stageIds", request.getStageIdsList());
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
                  ProtoMessageResponseParser
                      .<SearchSessionSparkApplicationStagesResponse>newBuilder()
                      .setDefaultInstance(
                          SearchSessionSparkApplicationStagesResponse.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<
          SearchSessionSparkApplicationStageAttemptsRequest,
          SearchSessionSparkApplicationStageAttemptsResponse>
      searchSessionSparkApplicationStageAttemptsMethodDescriptor =
          ApiMethodDescriptor
              .<SearchSessionSparkApplicationStageAttemptsRequest,
                  SearchSessionSparkApplicationStageAttemptsResponse>
                  newBuilder()
              .setFullMethodName(
                  "google.cloud.dataproc.v1.SessionController/SearchSessionSparkApplicationStageAttempts")
              .setHttpMethod("GET")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter
                      .<SearchSessionSparkApplicationStageAttemptsRequest>newBuilder()
                      .setPath(
                          "/v1/{name=projects/*/locations/*/sessions/*/sparkApplications/*}:searchStageAttempts",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<SearchSessionSparkApplicationStageAttemptsRequest>
                                serializer = ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "name", request.getName());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<SearchSessionSparkApplicationStageAttemptsRequest>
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
                      .<SearchSessionSparkApplicationStageAttemptsResponse>newBuilder()
                      .setDefaultInstance(
                          SearchSessionSparkApplicationStageAttemptsResponse.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<
          AccessSessionSparkApplicationStageAttemptRequest,
          AccessSessionSparkApplicationStageAttemptResponse>
      accessSessionSparkApplicationStageAttemptMethodDescriptor =
          ApiMethodDescriptor
              .<AccessSessionSparkApplicationStageAttemptRequest,
                  AccessSessionSparkApplicationStageAttemptResponse>
                  newBuilder()
              .setFullMethodName(
                  "google.cloud.dataproc.v1.SessionController/AccessSessionSparkApplicationStageAttempt")
              .setHttpMethod("GET")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter
                      .<AccessSessionSparkApplicationStageAttemptRequest>newBuilder()
                      .setPath(
                          "/v1/{name=projects/*/locations/*/sessions/*/sparkApplications/*}:accessStageAttempt",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<AccessSessionSparkApplicationStageAttemptRequest>
                                serializer = ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "name", request.getName());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<AccessSessionSparkApplicationStageAttemptRequest>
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
                      .<AccessSessionSparkApplicationStageAttemptResponse>newBuilder()
                      .setDefaultInstance(
                          AccessSessionSparkApplicationStageAttemptResponse.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<
          SearchSessionSparkApplicationStageAttemptTasksRequest,
          SearchSessionSparkApplicationStageAttemptTasksResponse>
      searchSessionSparkApplicationStageAttemptTasksMethodDescriptor =
          ApiMethodDescriptor
              .<SearchSessionSparkApplicationStageAttemptTasksRequest,
                  SearchSessionSparkApplicationStageAttemptTasksResponse>
                  newBuilder()
              .setFullMethodName(
                  "google.cloud.dataproc.v1.SessionController/SearchSessionSparkApplicationStageAttemptTasks")
              .setHttpMethod("GET")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter
                      .<SearchSessionSparkApplicationStageAttemptTasksRequest>newBuilder()
                      .setPath(
                          "/v1/{name=projects/*/locations/*/sessions/*/sparkApplications/*}:searchStageAttemptTasks",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<
                                    SearchSessionSparkApplicationStageAttemptTasksRequest>
                                serializer = ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "name", request.getName());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<
                                    SearchSessionSparkApplicationStageAttemptTasksRequest>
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
                      .<SearchSessionSparkApplicationStageAttemptTasksResponse>newBuilder()
                      .setDefaultInstance(
                          SearchSessionSparkApplicationStageAttemptTasksResponse
                              .getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<
          SearchSessionSparkApplicationExecutorsRequest,
          SearchSessionSparkApplicationExecutorsResponse>
      searchSessionSparkApplicationExecutorsMethodDescriptor =
          ApiMethodDescriptor
              .<SearchSessionSparkApplicationExecutorsRequest,
                  SearchSessionSparkApplicationExecutorsResponse>
                  newBuilder()
              .setFullMethodName(
                  "google.cloud.dataproc.v1.SessionController/SearchSessionSparkApplicationExecutors")
              .setHttpMethod("GET")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter
                      .<SearchSessionSparkApplicationExecutorsRequest>newBuilder()
                      .setPath(
                          "/v1/{name=projects/*/locations/*/sessions/*/sparkApplications/*}:searchExecutors",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<SearchSessionSparkApplicationExecutorsRequest>
                                serializer = ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "name", request.getName());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<SearchSessionSparkApplicationExecutorsRequest>
                                serializer = ProtoRestSerializer.create();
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
                  ProtoMessageResponseParser
                      .<SearchSessionSparkApplicationExecutorsResponse>newBuilder()
                      .setDefaultInstance(
                          SearchSessionSparkApplicationExecutorsResponse.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<
          SearchSessionSparkApplicationExecutorStageSummaryRequest,
          SearchSessionSparkApplicationExecutorStageSummaryResponse>
      searchSessionSparkApplicationExecutorStageSummaryMethodDescriptor =
          ApiMethodDescriptor
              .<SearchSessionSparkApplicationExecutorStageSummaryRequest,
                  SearchSessionSparkApplicationExecutorStageSummaryResponse>
                  newBuilder()
              .setFullMethodName(
                  "google.cloud.dataproc.v1.SessionController/SearchSessionSparkApplicationExecutorStageSummary")
              .setHttpMethod("GET")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter
                      .<SearchSessionSparkApplicationExecutorStageSummaryRequest>newBuilder()
                      .setPath(
                          "/v1/{name=projects/*/locations/*/sessions/*/sparkApplications/*}:searchExecutorStageSummary",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<
                                    SearchSessionSparkApplicationExecutorStageSummaryRequest>
                                serializer = ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "name", request.getName());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<
                                    SearchSessionSparkApplicationExecutorStageSummaryRequest>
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
                      .<SearchSessionSparkApplicationExecutorStageSummaryResponse>newBuilder()
                      .setDefaultInstance(
                          SearchSessionSparkApplicationExecutorStageSummaryResponse
                              .getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<
          SearchSessionSparkApplicationSqlQueriesRequest,
          SearchSessionSparkApplicationSqlQueriesResponse>
      searchSessionSparkApplicationSqlQueriesMethodDescriptor =
          ApiMethodDescriptor
              .<SearchSessionSparkApplicationSqlQueriesRequest,
                  SearchSessionSparkApplicationSqlQueriesResponse>
                  newBuilder()
              .setFullMethodName(
                  "google.cloud.dataproc.v1.SessionController/SearchSessionSparkApplicationSqlQueries")
              .setHttpMethod("GET")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter
                      .<SearchSessionSparkApplicationSqlQueriesRequest>newBuilder()
                      .setPath(
                          "/v1/{name=projects/*/locations/*/sessions/*/sparkApplications/*}:searchSqlQueries",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<SearchSessionSparkApplicationSqlQueriesRequest>
                                serializer = ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "name", request.getName());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<SearchSessionSparkApplicationSqlQueriesRequest>
                                serializer = ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "details", request.getDetails());
                            serializer.putQueryParam(
                                fields, "operationIds", request.getOperationIdsList());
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
                  ProtoMessageResponseParser
                      .<SearchSessionSparkApplicationSqlQueriesResponse>newBuilder()
                      .setDefaultInstance(
                          SearchSessionSparkApplicationSqlQueriesResponse.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<
          AccessSessionSparkApplicationSqlQueryRequest,
          AccessSessionSparkApplicationSqlQueryResponse>
      accessSessionSparkApplicationSqlQueryMethodDescriptor =
          ApiMethodDescriptor
              .<AccessSessionSparkApplicationSqlQueryRequest,
                  AccessSessionSparkApplicationSqlQueryResponse>
                  newBuilder()
              .setFullMethodName(
                  "google.cloud.dataproc.v1.SessionController/AccessSessionSparkApplicationSqlQuery")
              .setHttpMethod("GET")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter
                      .<AccessSessionSparkApplicationSqlQueryRequest>newBuilder()
                      .setPath(
                          "/v1/{name=projects/*/locations/*/sessions/*/sparkApplications/*}:accessSqlQuery",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<AccessSessionSparkApplicationSqlQueryRequest>
                                serializer = ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "name", request.getName());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<AccessSessionSparkApplicationSqlQueryRequest>
                                serializer = ProtoRestSerializer.create();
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
                  ProtoMessageResponseParser
                      .<AccessSessionSparkApplicationSqlQueryResponse>newBuilder()
                      .setDefaultInstance(
                          AccessSessionSparkApplicationSqlQueryResponse.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<
          AccessSessionSparkApplicationSqlSparkPlanGraphRequest,
          AccessSessionSparkApplicationSqlSparkPlanGraphResponse>
      accessSessionSparkApplicationSqlSparkPlanGraphMethodDescriptor =
          ApiMethodDescriptor
              .<AccessSessionSparkApplicationSqlSparkPlanGraphRequest,
                  AccessSessionSparkApplicationSqlSparkPlanGraphResponse>
                  newBuilder()
              .setFullMethodName(
                  "google.cloud.dataproc.v1.SessionController/AccessSessionSparkApplicationSqlSparkPlanGraph")
              .setHttpMethod("GET")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter
                      .<AccessSessionSparkApplicationSqlSparkPlanGraphRequest>newBuilder()
                      .setPath(
                          "/v1/{name=projects/*/locations/*/sessions/*/sparkApplications/*}:accessSqlPlan",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<
                                    AccessSessionSparkApplicationSqlSparkPlanGraphRequest>
                                serializer = ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "name", request.getName());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<
                                    AccessSessionSparkApplicationSqlSparkPlanGraphRequest>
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
                      .<AccessSessionSparkApplicationSqlSparkPlanGraphResponse>newBuilder()
                      .setDefaultInstance(
                          AccessSessionSparkApplicationSqlSparkPlanGraphResponse
                              .getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<
          AccessSessionSparkApplicationStageRddOperationGraphRequest,
          AccessSessionSparkApplicationStageRddOperationGraphResponse>
      accessSessionSparkApplicationStageRddOperationGraphMethodDescriptor =
          ApiMethodDescriptor
              .<AccessSessionSparkApplicationStageRddOperationGraphRequest,
                  AccessSessionSparkApplicationStageRddOperationGraphResponse>
                  newBuilder()
              .setFullMethodName(
                  "google.cloud.dataproc.v1.SessionController/AccessSessionSparkApplicationStageRddOperationGraph")
              .setHttpMethod("GET")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter
                      .<AccessSessionSparkApplicationStageRddOperationGraphRequest>newBuilder()
                      .setPath(
                          "/v1/{name=projects/*/locations/*/sessions/*/sparkApplications/*}:accessStageRddGraph",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<
                                    AccessSessionSparkApplicationStageRddOperationGraphRequest>
                                serializer = ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "name", request.getName());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<
                                    AccessSessionSparkApplicationStageRddOperationGraphRequest>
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
                      .<AccessSessionSparkApplicationStageRddOperationGraphResponse>newBuilder()
                      .setDefaultInstance(
                          AccessSessionSparkApplicationStageRddOperationGraphResponse
                              .getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<
          AccessSessionSparkApplicationEnvironmentInfoRequest,
          AccessSessionSparkApplicationEnvironmentInfoResponse>
      accessSessionSparkApplicationEnvironmentInfoMethodDescriptor =
          ApiMethodDescriptor
              .<AccessSessionSparkApplicationEnvironmentInfoRequest,
                  AccessSessionSparkApplicationEnvironmentInfoResponse>
                  newBuilder()
              .setFullMethodName(
                  "google.cloud.dataproc.v1.SessionController/AccessSessionSparkApplicationEnvironmentInfo")
              .setHttpMethod("GET")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter
                      .<AccessSessionSparkApplicationEnvironmentInfoRequest>newBuilder()
                      .setPath(
                          "/v1/{name=projects/*/locations/*/sessions/*/sparkApplications/*}:accessEnvironmentInfo",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<AccessSessionSparkApplicationEnvironmentInfoRequest>
                                serializer = ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "name", request.getName());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<AccessSessionSparkApplicationEnvironmentInfoRequest>
                                serializer = ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "parent", request.getParent());
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(request -> null)
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser
                      .<AccessSessionSparkApplicationEnvironmentInfoResponse>newBuilder()
                      .setDefaultInstance(
                          AccessSessionSparkApplicationEnvironmentInfoResponse.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<
          SummarizeSessionSparkApplicationJobsRequest, SummarizeSessionSparkApplicationJobsResponse>
      summarizeSessionSparkApplicationJobsMethodDescriptor =
          ApiMethodDescriptor
              .<SummarizeSessionSparkApplicationJobsRequest,
                  SummarizeSessionSparkApplicationJobsResponse>
                  newBuilder()
              .setFullMethodName(
                  "google.cloud.dataproc.v1.SessionController/SummarizeSessionSparkApplicationJobs")
              .setHttpMethod("GET")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter
                      .<SummarizeSessionSparkApplicationJobsRequest>newBuilder()
                      .setPath(
                          "/v1/{name=projects/*/locations/*/sessions/*/sparkApplications/*}:summarizeJobs",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<SummarizeSessionSparkApplicationJobsRequest>
                                serializer = ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "name", request.getName());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<SummarizeSessionSparkApplicationJobsRequest>
                                serializer = ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "jobIds", request.getJobIdsList());
                            serializer.putQueryParam(fields, "parent", request.getParent());
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(request -> null)
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser
                      .<SummarizeSessionSparkApplicationJobsResponse>newBuilder()
                      .setDefaultInstance(
                          SummarizeSessionSparkApplicationJobsResponse.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<
          SummarizeSessionSparkApplicationStagesRequest,
          SummarizeSessionSparkApplicationStagesResponse>
      summarizeSessionSparkApplicationStagesMethodDescriptor =
          ApiMethodDescriptor
              .<SummarizeSessionSparkApplicationStagesRequest,
                  SummarizeSessionSparkApplicationStagesResponse>
                  newBuilder()
              .setFullMethodName(
                  "google.cloud.dataproc.v1.SessionController/SummarizeSessionSparkApplicationStages")
              .setHttpMethod("GET")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter
                      .<SummarizeSessionSparkApplicationStagesRequest>newBuilder()
                      .setPath(
                          "/v1/{name=projects/*/locations/*/sessions/*/sparkApplications/*}:summarizeStages",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<SummarizeSessionSparkApplicationStagesRequest>
                                serializer = ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "name", request.getName());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<SummarizeSessionSparkApplicationStagesRequest>
                                serializer = ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "parent", request.getParent());
                            serializer.putQueryParam(fields, "stageIds", request.getStageIdsList());
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(request -> null)
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser
                      .<SummarizeSessionSparkApplicationStagesResponse>newBuilder()
                      .setDefaultInstance(
                          SummarizeSessionSparkApplicationStagesResponse.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<
          SummarizeSessionSparkApplicationStageAttemptTasksRequest,
          SummarizeSessionSparkApplicationStageAttemptTasksResponse>
      summarizeSessionSparkApplicationStageAttemptTasksMethodDescriptor =
          ApiMethodDescriptor
              .<SummarizeSessionSparkApplicationStageAttemptTasksRequest,
                  SummarizeSessionSparkApplicationStageAttemptTasksResponse>
                  newBuilder()
              .setFullMethodName(
                  "google.cloud.dataproc.v1.SessionController/SummarizeSessionSparkApplicationStageAttemptTasks")
              .setHttpMethod("GET")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter
                      .<SummarizeSessionSparkApplicationStageAttemptTasksRequest>newBuilder()
                      .setPath(
                          "/v1/{name=projects/*/locations/*/sessions/*/sparkApplications/*}:summarizeStageAttemptTasks",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<
                                    SummarizeSessionSparkApplicationStageAttemptTasksRequest>
                                serializer = ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "name", request.getName());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<
                                    SummarizeSessionSparkApplicationStageAttemptTasksRequest>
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
                      .<SummarizeSessionSparkApplicationStageAttemptTasksResponse>newBuilder()
                      .setDefaultInstance(
                          SummarizeSessionSparkApplicationStageAttemptTasksResponse
                              .getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<
          SummarizeSessionSparkApplicationExecutorsRequest,
          SummarizeSessionSparkApplicationExecutorsResponse>
      summarizeSessionSparkApplicationExecutorsMethodDescriptor =
          ApiMethodDescriptor
              .<SummarizeSessionSparkApplicationExecutorsRequest,
                  SummarizeSessionSparkApplicationExecutorsResponse>
                  newBuilder()
              .setFullMethodName(
                  "google.cloud.dataproc.v1.SessionController/SummarizeSessionSparkApplicationExecutors")
              .setHttpMethod("GET")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter
                      .<SummarizeSessionSparkApplicationExecutorsRequest>newBuilder()
                      .setPath(
                          "/v1/{name=projects/*/locations/*/sessions/*/sparkApplications/*}:summarizeExecutors",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<SummarizeSessionSparkApplicationExecutorsRequest>
                                serializer = ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "name", request.getName());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<SummarizeSessionSparkApplicationExecutorsRequest>
                                serializer = ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "parent", request.getParent());
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(request -> null)
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser
                      .<SummarizeSessionSparkApplicationExecutorsResponse>newBuilder()
                      .setDefaultInstance(
                          SummarizeSessionSparkApplicationExecutorsResponse.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<
          SearchSessionSparkApplicationNativeSqlQueriesRequest,
          SearchSessionSparkApplicationNativeSqlQueriesResponse>
      searchSessionSparkApplicationNativeSqlQueriesMethodDescriptor =
          ApiMethodDescriptor
              .<SearchSessionSparkApplicationNativeSqlQueriesRequest,
                  SearchSessionSparkApplicationNativeSqlQueriesResponse>
                  newBuilder()
              .setFullMethodName(
                  "google.cloud.dataproc.v1.SessionController/SearchSessionSparkApplicationNativeSqlQueries")
              .setHttpMethod("GET")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter
                      .<SearchSessionSparkApplicationNativeSqlQueriesRequest>newBuilder()
                      .setPath(
                          "/v1/{name=projects/*/locations/*/sessions/*/sparkApplications/*}:searchNativeSqlQueries",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<
                                    SearchSessionSparkApplicationNativeSqlQueriesRequest>
                                serializer = ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "name", request.getName());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<
                                    SearchSessionSparkApplicationNativeSqlQueriesRequest>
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
                      .<SearchSessionSparkApplicationNativeSqlQueriesResponse>newBuilder()
                      .setDefaultInstance(
                          SearchSessionSparkApplicationNativeSqlQueriesResponse
                              .getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<
          AccessSessionSparkApplicationNativeSqlQueryRequest,
          AccessSessionSparkApplicationNativeSqlQueryResponse>
      accessSessionSparkApplicationNativeSqlQueryMethodDescriptor =
          ApiMethodDescriptor
              .<AccessSessionSparkApplicationNativeSqlQueryRequest,
                  AccessSessionSparkApplicationNativeSqlQueryResponse>
                  newBuilder()
              .setFullMethodName(
                  "google.cloud.dataproc.v1.SessionController/AccessSessionSparkApplicationNativeSqlQuery")
              .setHttpMethod("GET")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter
                      .<AccessSessionSparkApplicationNativeSqlQueryRequest>newBuilder()
                      .setPath(
                          "/v1/{name=projects/*/locations/*/sessions/*/sparkApplications/*}:accessNativeSqlQuery",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<AccessSessionSparkApplicationNativeSqlQueryRequest>
                                serializer = ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "name", request.getName());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<AccessSessionSparkApplicationNativeSqlQueryRequest>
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
                      .<AccessSessionSparkApplicationNativeSqlQueryResponse>newBuilder()
                      .setDefaultInstance(
                          AccessSessionSparkApplicationNativeSqlQueryResponse.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<
          AccessSessionSparkApplicationNativeBuildInfoRequest,
          AccessSessionSparkApplicationNativeBuildInfoResponse>
      accessSessionSparkApplicationNativeBuildInfoMethodDescriptor =
          ApiMethodDescriptor
              .<AccessSessionSparkApplicationNativeBuildInfoRequest,
                  AccessSessionSparkApplicationNativeBuildInfoResponse>
                  newBuilder()
              .setFullMethodName(
                  "google.cloud.dataproc.v1.SessionController/AccessSessionSparkApplicationNativeBuildInfo")
              .setHttpMethod("GET")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter
                      .<AccessSessionSparkApplicationNativeBuildInfoRequest>newBuilder()
                      .setPath(
                          "/v1/{name=projects/*/locations/*/sessions/*/sparkApplications/*}:accessNativeBuildInfo",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<AccessSessionSparkApplicationNativeBuildInfoRequest>
                                serializer = ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "name", request.getName());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<AccessSessionSparkApplicationNativeBuildInfoRequest>
                                serializer = ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "parent", request.getParent());
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(request -> null)
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser
                      .<AccessSessionSparkApplicationNativeBuildInfoResponse>newBuilder()
                      .setDefaultInstance(
                          AccessSessionSparkApplicationNativeBuildInfoResponse.getDefaultInstance())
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

  private final UnaryCallable<CreateSessionRequest, Operation> createSessionCallable;
  private final OperationCallable<CreateSessionRequest, Session, SessionOperationMetadata>
      createSessionOperationCallable;
  private final UnaryCallable<GetSessionRequest, Session> getSessionCallable;
  private final UnaryCallable<ListSessionsRequest, ListSessionsResponse> listSessionsCallable;
  private final UnaryCallable<ListSessionsRequest, ListSessionsPagedResponse>
      listSessionsPagedCallable;
  private final UnaryCallable<TerminateSessionRequest, Operation> terminateSessionCallable;
  private final OperationCallable<TerminateSessionRequest, Session, SessionOperationMetadata>
      terminateSessionOperationCallable;
  private final UnaryCallable<DeleteSessionRequest, Operation> deleteSessionCallable;
  private final OperationCallable<DeleteSessionRequest, Session, SessionOperationMetadata>
      deleteSessionOperationCallable;
  private final UnaryCallable<
          SearchSessionSparkApplicationsRequest, SearchSessionSparkApplicationsResponse>
      searchSessionSparkApplicationsCallable;
  private final UnaryCallable<
          SearchSessionSparkApplicationsRequest, SearchSessionSparkApplicationsPagedResponse>
      searchSessionSparkApplicationsPagedCallable;
  private final UnaryCallable<
          AccessSessionSparkApplicationRequest, AccessSessionSparkApplicationResponse>
      accessSessionSparkApplicationCallable;
  private final UnaryCallable<
          SearchSessionSparkApplicationJobsRequest, SearchSessionSparkApplicationJobsResponse>
      searchSessionSparkApplicationJobsCallable;
  private final UnaryCallable<
          SearchSessionSparkApplicationJobsRequest, SearchSessionSparkApplicationJobsPagedResponse>
      searchSessionSparkApplicationJobsPagedCallable;
  private final UnaryCallable<
          AccessSessionSparkApplicationJobRequest, AccessSessionSparkApplicationJobResponse>
      accessSessionSparkApplicationJobCallable;
  private final UnaryCallable<
          SearchSessionSparkApplicationStagesRequest, SearchSessionSparkApplicationStagesResponse>
      searchSessionSparkApplicationStagesCallable;
  private final UnaryCallable<
          SearchSessionSparkApplicationStagesRequest,
          SearchSessionSparkApplicationStagesPagedResponse>
      searchSessionSparkApplicationStagesPagedCallable;
  private final UnaryCallable<
          SearchSessionSparkApplicationStageAttemptsRequest,
          SearchSessionSparkApplicationStageAttemptsResponse>
      searchSessionSparkApplicationStageAttemptsCallable;
  private final UnaryCallable<
          SearchSessionSparkApplicationStageAttemptsRequest,
          SearchSessionSparkApplicationStageAttemptsPagedResponse>
      searchSessionSparkApplicationStageAttemptsPagedCallable;
  private final UnaryCallable<
          AccessSessionSparkApplicationStageAttemptRequest,
          AccessSessionSparkApplicationStageAttemptResponse>
      accessSessionSparkApplicationStageAttemptCallable;
  private final UnaryCallable<
          SearchSessionSparkApplicationStageAttemptTasksRequest,
          SearchSessionSparkApplicationStageAttemptTasksResponse>
      searchSessionSparkApplicationStageAttemptTasksCallable;
  private final UnaryCallable<
          SearchSessionSparkApplicationStageAttemptTasksRequest,
          SearchSessionSparkApplicationStageAttemptTasksPagedResponse>
      searchSessionSparkApplicationStageAttemptTasksPagedCallable;
  private final UnaryCallable<
          SearchSessionSparkApplicationExecutorsRequest,
          SearchSessionSparkApplicationExecutorsResponse>
      searchSessionSparkApplicationExecutorsCallable;
  private final UnaryCallable<
          SearchSessionSparkApplicationExecutorsRequest,
          SearchSessionSparkApplicationExecutorsPagedResponse>
      searchSessionSparkApplicationExecutorsPagedCallable;
  private final UnaryCallable<
          SearchSessionSparkApplicationExecutorStageSummaryRequest,
          SearchSessionSparkApplicationExecutorStageSummaryResponse>
      searchSessionSparkApplicationExecutorStageSummaryCallable;
  private final UnaryCallable<
          SearchSessionSparkApplicationExecutorStageSummaryRequest,
          SearchSessionSparkApplicationExecutorStageSummaryPagedResponse>
      searchSessionSparkApplicationExecutorStageSummaryPagedCallable;
  private final UnaryCallable<
          SearchSessionSparkApplicationSqlQueriesRequest,
          SearchSessionSparkApplicationSqlQueriesResponse>
      searchSessionSparkApplicationSqlQueriesCallable;
  private final UnaryCallable<
          SearchSessionSparkApplicationSqlQueriesRequest,
          SearchSessionSparkApplicationSqlQueriesPagedResponse>
      searchSessionSparkApplicationSqlQueriesPagedCallable;
  private final UnaryCallable<
          AccessSessionSparkApplicationSqlQueryRequest,
          AccessSessionSparkApplicationSqlQueryResponse>
      accessSessionSparkApplicationSqlQueryCallable;
  private final UnaryCallable<
          AccessSessionSparkApplicationSqlSparkPlanGraphRequest,
          AccessSessionSparkApplicationSqlSparkPlanGraphResponse>
      accessSessionSparkApplicationSqlSparkPlanGraphCallable;
  private final UnaryCallable<
          AccessSessionSparkApplicationStageRddOperationGraphRequest,
          AccessSessionSparkApplicationStageRddOperationGraphResponse>
      accessSessionSparkApplicationStageRddOperationGraphCallable;
  private final UnaryCallable<
          AccessSessionSparkApplicationEnvironmentInfoRequest,
          AccessSessionSparkApplicationEnvironmentInfoResponse>
      accessSessionSparkApplicationEnvironmentInfoCallable;
  private final UnaryCallable<
          SummarizeSessionSparkApplicationJobsRequest, SummarizeSessionSparkApplicationJobsResponse>
      summarizeSessionSparkApplicationJobsCallable;
  private final UnaryCallable<
          SummarizeSessionSparkApplicationStagesRequest,
          SummarizeSessionSparkApplicationStagesResponse>
      summarizeSessionSparkApplicationStagesCallable;
  private final UnaryCallable<
          SummarizeSessionSparkApplicationStageAttemptTasksRequest,
          SummarizeSessionSparkApplicationStageAttemptTasksResponse>
      summarizeSessionSparkApplicationStageAttemptTasksCallable;
  private final UnaryCallable<
          SummarizeSessionSparkApplicationExecutorsRequest,
          SummarizeSessionSparkApplicationExecutorsResponse>
      summarizeSessionSparkApplicationExecutorsCallable;
  private final UnaryCallable<
          SearchSessionSparkApplicationNativeSqlQueriesRequest,
          SearchSessionSparkApplicationNativeSqlQueriesResponse>
      searchSessionSparkApplicationNativeSqlQueriesCallable;
  private final UnaryCallable<
          SearchSessionSparkApplicationNativeSqlQueriesRequest,
          SearchSessionSparkApplicationNativeSqlQueriesPagedResponse>
      searchSessionSparkApplicationNativeSqlQueriesPagedCallable;
  private final UnaryCallable<
          AccessSessionSparkApplicationNativeSqlQueryRequest,
          AccessSessionSparkApplicationNativeSqlQueryResponse>
      accessSessionSparkApplicationNativeSqlQueryCallable;
  private final UnaryCallable<
          AccessSessionSparkApplicationNativeBuildInfoRequest,
          AccessSessionSparkApplicationNativeBuildInfoResponse>
      accessSessionSparkApplicationNativeBuildInfoCallable;
  private final UnaryCallable<SetIamPolicyRequest, Policy> setIamPolicyCallable;
  private final UnaryCallable<GetIamPolicyRequest, Policy> getIamPolicyCallable;
  private final UnaryCallable<TestIamPermissionsRequest, TestIamPermissionsResponse>
      testIamPermissionsCallable;

  private final BackgroundResource backgroundResources;
  private final HttpJsonOperationsStub httpJsonOperationsStub;
  private final HttpJsonStubCallableFactory callableFactory;

  public static final HttpJsonSessionControllerStub create(SessionControllerStubSettings settings)
      throws IOException {
    return new HttpJsonSessionControllerStub(settings, ClientContext.create(settings));
  }

  public static final HttpJsonSessionControllerStub create(ClientContext clientContext)
      throws IOException {
    return new HttpJsonSessionControllerStub(
        SessionControllerStubSettings.newHttpJsonBuilder().build(), clientContext);
  }

  public static final HttpJsonSessionControllerStub create(
      ClientContext clientContext, HttpJsonStubCallableFactory callableFactory) throws IOException {
    return new HttpJsonSessionControllerStub(
        SessionControllerStubSettings.newHttpJsonBuilder().build(), clientContext, callableFactory);
  }

  /**
   * Constructs an instance of HttpJsonSessionControllerStub, using the given settings. This is
   * protected so that it is easy to make a subclass, but otherwise, the static factory methods
   * should be preferred.
   */
  protected HttpJsonSessionControllerStub(
      SessionControllerStubSettings settings, ClientContext clientContext) throws IOException {
    this(settings, clientContext, new HttpJsonSessionControllerCallableFactory());
  }

  /**
   * Constructs an instance of HttpJsonSessionControllerStub, using the given settings. This is
   * protected so that it is easy to make a subclass, but otherwise, the static factory methods
   * should be preferred.
   */
  protected HttpJsonSessionControllerStub(
      SessionControllerStubSettings settings,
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

    HttpJsonCallSettings<CreateSessionRequest, Operation> createSessionTransportSettings =
        HttpJsonCallSettings.<CreateSessionRequest, Operation>newBuilder()
            .setMethodDescriptor(createSessionMethodDescriptor)
            .setTypeRegistry(typeRegistry)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  builder.add("parent", String.valueOf(request.getParent()));
                  return builder.build();
                })
            .setResourceNameExtractor(request -> request.getParent())
            .build();
    HttpJsonCallSettings<GetSessionRequest, Session> getSessionTransportSettings =
        HttpJsonCallSettings.<GetSessionRequest, Session>newBuilder()
            .setMethodDescriptor(getSessionMethodDescriptor)
            .setTypeRegistry(typeRegistry)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  builder.add("name", String.valueOf(request.getName()));
                  return builder.build();
                })
            .setResourceNameExtractor(request -> request.getName())
            .build();
    HttpJsonCallSettings<ListSessionsRequest, ListSessionsResponse> listSessionsTransportSettings =
        HttpJsonCallSettings.<ListSessionsRequest, ListSessionsResponse>newBuilder()
            .setMethodDescriptor(listSessionsMethodDescriptor)
            .setTypeRegistry(typeRegistry)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  builder.add("parent", String.valueOf(request.getParent()));
                  return builder.build();
                })
            .setResourceNameExtractor(request -> request.getParent())
            .build();
    HttpJsonCallSettings<TerminateSessionRequest, Operation> terminateSessionTransportSettings =
        HttpJsonCallSettings.<TerminateSessionRequest, Operation>newBuilder()
            .setMethodDescriptor(terminateSessionMethodDescriptor)
            .setTypeRegistry(typeRegistry)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  builder.add("name", String.valueOf(request.getName()));
                  return builder.build();
                })
            .setResourceNameExtractor(request -> request.getName())
            .build();
    HttpJsonCallSettings<DeleteSessionRequest, Operation> deleteSessionTransportSettings =
        HttpJsonCallSettings.<DeleteSessionRequest, Operation>newBuilder()
            .setMethodDescriptor(deleteSessionMethodDescriptor)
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
            SearchSessionSparkApplicationsRequest, SearchSessionSparkApplicationsResponse>
        searchSessionSparkApplicationsTransportSettings =
            HttpJsonCallSettings
                .<SearchSessionSparkApplicationsRequest, SearchSessionSparkApplicationsResponse>
                    newBuilder()
                .setMethodDescriptor(searchSessionSparkApplicationsMethodDescriptor)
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
            AccessSessionSparkApplicationRequest, AccessSessionSparkApplicationResponse>
        accessSessionSparkApplicationTransportSettings =
            HttpJsonCallSettings
                .<AccessSessionSparkApplicationRequest, AccessSessionSparkApplicationResponse>
                    newBuilder()
                .setMethodDescriptor(accessSessionSparkApplicationMethodDescriptor)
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
            SearchSessionSparkApplicationJobsRequest, SearchSessionSparkApplicationJobsResponse>
        searchSessionSparkApplicationJobsTransportSettings =
            HttpJsonCallSettings
                .<SearchSessionSparkApplicationJobsRequest,
                    SearchSessionSparkApplicationJobsResponse>
                    newBuilder()
                .setMethodDescriptor(searchSessionSparkApplicationJobsMethodDescriptor)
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
            AccessSessionSparkApplicationJobRequest, AccessSessionSparkApplicationJobResponse>
        accessSessionSparkApplicationJobTransportSettings =
            HttpJsonCallSettings
                .<AccessSessionSparkApplicationJobRequest, AccessSessionSparkApplicationJobResponse>
                    newBuilder()
                .setMethodDescriptor(accessSessionSparkApplicationJobMethodDescriptor)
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
            SearchSessionSparkApplicationStagesRequest, SearchSessionSparkApplicationStagesResponse>
        searchSessionSparkApplicationStagesTransportSettings =
            HttpJsonCallSettings
                .<SearchSessionSparkApplicationStagesRequest,
                    SearchSessionSparkApplicationStagesResponse>
                    newBuilder()
                .setMethodDescriptor(searchSessionSparkApplicationStagesMethodDescriptor)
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
            SearchSessionSparkApplicationStageAttemptsRequest,
            SearchSessionSparkApplicationStageAttemptsResponse>
        searchSessionSparkApplicationStageAttemptsTransportSettings =
            HttpJsonCallSettings
                .<SearchSessionSparkApplicationStageAttemptsRequest,
                    SearchSessionSparkApplicationStageAttemptsResponse>
                    newBuilder()
                .setMethodDescriptor(searchSessionSparkApplicationStageAttemptsMethodDescriptor)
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
            AccessSessionSparkApplicationStageAttemptRequest,
            AccessSessionSparkApplicationStageAttemptResponse>
        accessSessionSparkApplicationStageAttemptTransportSettings =
            HttpJsonCallSettings
                .<AccessSessionSparkApplicationStageAttemptRequest,
                    AccessSessionSparkApplicationStageAttemptResponse>
                    newBuilder()
                .setMethodDescriptor(accessSessionSparkApplicationStageAttemptMethodDescriptor)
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
            SearchSessionSparkApplicationStageAttemptTasksRequest,
            SearchSessionSparkApplicationStageAttemptTasksResponse>
        searchSessionSparkApplicationStageAttemptTasksTransportSettings =
            HttpJsonCallSettings
                .<SearchSessionSparkApplicationStageAttemptTasksRequest,
                    SearchSessionSparkApplicationStageAttemptTasksResponse>
                    newBuilder()
                .setMethodDescriptor(searchSessionSparkApplicationStageAttemptTasksMethodDescriptor)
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
            SearchSessionSparkApplicationExecutorsRequest,
            SearchSessionSparkApplicationExecutorsResponse>
        searchSessionSparkApplicationExecutorsTransportSettings =
            HttpJsonCallSettings
                .<SearchSessionSparkApplicationExecutorsRequest,
                    SearchSessionSparkApplicationExecutorsResponse>
                    newBuilder()
                .setMethodDescriptor(searchSessionSparkApplicationExecutorsMethodDescriptor)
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
            SearchSessionSparkApplicationExecutorStageSummaryRequest,
            SearchSessionSparkApplicationExecutorStageSummaryResponse>
        searchSessionSparkApplicationExecutorStageSummaryTransportSettings =
            HttpJsonCallSettings
                .<SearchSessionSparkApplicationExecutorStageSummaryRequest,
                    SearchSessionSparkApplicationExecutorStageSummaryResponse>
                    newBuilder()
                .setMethodDescriptor(
                    searchSessionSparkApplicationExecutorStageSummaryMethodDescriptor)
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
            SearchSessionSparkApplicationSqlQueriesRequest,
            SearchSessionSparkApplicationSqlQueriesResponse>
        searchSessionSparkApplicationSqlQueriesTransportSettings =
            HttpJsonCallSettings
                .<SearchSessionSparkApplicationSqlQueriesRequest,
                    SearchSessionSparkApplicationSqlQueriesResponse>
                    newBuilder()
                .setMethodDescriptor(searchSessionSparkApplicationSqlQueriesMethodDescriptor)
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
            AccessSessionSparkApplicationSqlQueryRequest,
            AccessSessionSparkApplicationSqlQueryResponse>
        accessSessionSparkApplicationSqlQueryTransportSettings =
            HttpJsonCallSettings
                .<AccessSessionSparkApplicationSqlQueryRequest,
                    AccessSessionSparkApplicationSqlQueryResponse>
                    newBuilder()
                .setMethodDescriptor(accessSessionSparkApplicationSqlQueryMethodDescriptor)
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
            AccessSessionSparkApplicationSqlSparkPlanGraphRequest,
            AccessSessionSparkApplicationSqlSparkPlanGraphResponse>
        accessSessionSparkApplicationSqlSparkPlanGraphTransportSettings =
            HttpJsonCallSettings
                .<AccessSessionSparkApplicationSqlSparkPlanGraphRequest,
                    AccessSessionSparkApplicationSqlSparkPlanGraphResponse>
                    newBuilder()
                .setMethodDescriptor(accessSessionSparkApplicationSqlSparkPlanGraphMethodDescriptor)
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
            AccessSessionSparkApplicationStageRddOperationGraphRequest,
            AccessSessionSparkApplicationStageRddOperationGraphResponse>
        accessSessionSparkApplicationStageRddOperationGraphTransportSettings =
            HttpJsonCallSettings
                .<AccessSessionSparkApplicationStageRddOperationGraphRequest,
                    AccessSessionSparkApplicationStageRddOperationGraphResponse>
                    newBuilder()
                .setMethodDescriptor(
                    accessSessionSparkApplicationStageRddOperationGraphMethodDescriptor)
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
            AccessSessionSparkApplicationEnvironmentInfoRequest,
            AccessSessionSparkApplicationEnvironmentInfoResponse>
        accessSessionSparkApplicationEnvironmentInfoTransportSettings =
            HttpJsonCallSettings
                .<AccessSessionSparkApplicationEnvironmentInfoRequest,
                    AccessSessionSparkApplicationEnvironmentInfoResponse>
                    newBuilder()
                .setMethodDescriptor(accessSessionSparkApplicationEnvironmentInfoMethodDescriptor)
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
            SummarizeSessionSparkApplicationJobsRequest,
            SummarizeSessionSparkApplicationJobsResponse>
        summarizeSessionSparkApplicationJobsTransportSettings =
            HttpJsonCallSettings
                .<SummarizeSessionSparkApplicationJobsRequest,
                    SummarizeSessionSparkApplicationJobsResponse>
                    newBuilder()
                .setMethodDescriptor(summarizeSessionSparkApplicationJobsMethodDescriptor)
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
            SummarizeSessionSparkApplicationStagesRequest,
            SummarizeSessionSparkApplicationStagesResponse>
        summarizeSessionSparkApplicationStagesTransportSettings =
            HttpJsonCallSettings
                .<SummarizeSessionSparkApplicationStagesRequest,
                    SummarizeSessionSparkApplicationStagesResponse>
                    newBuilder()
                .setMethodDescriptor(summarizeSessionSparkApplicationStagesMethodDescriptor)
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
            SummarizeSessionSparkApplicationStageAttemptTasksRequest,
            SummarizeSessionSparkApplicationStageAttemptTasksResponse>
        summarizeSessionSparkApplicationStageAttemptTasksTransportSettings =
            HttpJsonCallSettings
                .<SummarizeSessionSparkApplicationStageAttemptTasksRequest,
                    SummarizeSessionSparkApplicationStageAttemptTasksResponse>
                    newBuilder()
                .setMethodDescriptor(
                    summarizeSessionSparkApplicationStageAttemptTasksMethodDescriptor)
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
            SummarizeSessionSparkApplicationExecutorsRequest,
            SummarizeSessionSparkApplicationExecutorsResponse>
        summarizeSessionSparkApplicationExecutorsTransportSettings =
            HttpJsonCallSettings
                .<SummarizeSessionSparkApplicationExecutorsRequest,
                    SummarizeSessionSparkApplicationExecutorsResponse>
                    newBuilder()
                .setMethodDescriptor(summarizeSessionSparkApplicationExecutorsMethodDescriptor)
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
            SearchSessionSparkApplicationNativeSqlQueriesRequest,
            SearchSessionSparkApplicationNativeSqlQueriesResponse>
        searchSessionSparkApplicationNativeSqlQueriesTransportSettings =
            HttpJsonCallSettings
                .<SearchSessionSparkApplicationNativeSqlQueriesRequest,
                    SearchSessionSparkApplicationNativeSqlQueriesResponse>
                    newBuilder()
                .setMethodDescriptor(searchSessionSparkApplicationNativeSqlQueriesMethodDescriptor)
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
            AccessSessionSparkApplicationNativeSqlQueryRequest,
            AccessSessionSparkApplicationNativeSqlQueryResponse>
        accessSessionSparkApplicationNativeSqlQueryTransportSettings =
            HttpJsonCallSettings
                .<AccessSessionSparkApplicationNativeSqlQueryRequest,
                    AccessSessionSparkApplicationNativeSqlQueryResponse>
                    newBuilder()
                .setMethodDescriptor(accessSessionSparkApplicationNativeSqlQueryMethodDescriptor)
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
            AccessSessionSparkApplicationNativeBuildInfoRequest,
            AccessSessionSparkApplicationNativeBuildInfoResponse>
        accessSessionSparkApplicationNativeBuildInfoTransportSettings =
            HttpJsonCallSettings
                .<AccessSessionSparkApplicationNativeBuildInfoRequest,
                    AccessSessionSparkApplicationNativeBuildInfoResponse>
                    newBuilder()
                .setMethodDescriptor(accessSessionSparkApplicationNativeBuildInfoMethodDescriptor)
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

    this.createSessionCallable =
        callableFactory.createUnaryCallable(
            createSessionTransportSettings, settings.createSessionSettings(), clientContext);
    this.createSessionOperationCallable =
        callableFactory.createOperationCallable(
            createSessionTransportSettings,
            settings.createSessionOperationSettings(),
            clientContext,
            httpJsonOperationsStub);
    this.getSessionCallable =
        callableFactory.createUnaryCallable(
            getSessionTransportSettings, settings.getSessionSettings(), clientContext);
    this.listSessionsCallable =
        callableFactory.createUnaryCallable(
            listSessionsTransportSettings, settings.listSessionsSettings(), clientContext);
    this.listSessionsPagedCallable =
        callableFactory.createPagedCallable(
            listSessionsTransportSettings, settings.listSessionsSettings(), clientContext);
    this.terminateSessionCallable =
        callableFactory.createUnaryCallable(
            terminateSessionTransportSettings, settings.terminateSessionSettings(), clientContext);
    this.terminateSessionOperationCallable =
        callableFactory.createOperationCallable(
            terminateSessionTransportSettings,
            settings.terminateSessionOperationSettings(),
            clientContext,
            httpJsonOperationsStub);
    this.deleteSessionCallable =
        callableFactory.createUnaryCallable(
            deleteSessionTransportSettings, settings.deleteSessionSettings(), clientContext);
    this.deleteSessionOperationCallable =
        callableFactory.createOperationCallable(
            deleteSessionTransportSettings,
            settings.deleteSessionOperationSettings(),
            clientContext,
            httpJsonOperationsStub);
    this.searchSessionSparkApplicationsCallable =
        callableFactory.createUnaryCallable(
            searchSessionSparkApplicationsTransportSettings,
            settings.searchSessionSparkApplicationsSettings(),
            clientContext);
    this.searchSessionSparkApplicationsPagedCallable =
        callableFactory.createPagedCallable(
            searchSessionSparkApplicationsTransportSettings,
            settings.searchSessionSparkApplicationsSettings(),
            clientContext);
    this.accessSessionSparkApplicationCallable =
        callableFactory.createUnaryCallable(
            accessSessionSparkApplicationTransportSettings,
            settings.accessSessionSparkApplicationSettings(),
            clientContext);
    this.searchSessionSparkApplicationJobsCallable =
        callableFactory.createUnaryCallable(
            searchSessionSparkApplicationJobsTransportSettings,
            settings.searchSessionSparkApplicationJobsSettings(),
            clientContext);
    this.searchSessionSparkApplicationJobsPagedCallable =
        callableFactory.createPagedCallable(
            searchSessionSparkApplicationJobsTransportSettings,
            settings.searchSessionSparkApplicationJobsSettings(),
            clientContext);
    this.accessSessionSparkApplicationJobCallable =
        callableFactory.createUnaryCallable(
            accessSessionSparkApplicationJobTransportSettings,
            settings.accessSessionSparkApplicationJobSettings(),
            clientContext);
    this.searchSessionSparkApplicationStagesCallable =
        callableFactory.createUnaryCallable(
            searchSessionSparkApplicationStagesTransportSettings,
            settings.searchSessionSparkApplicationStagesSettings(),
            clientContext);
    this.searchSessionSparkApplicationStagesPagedCallable =
        callableFactory.createPagedCallable(
            searchSessionSparkApplicationStagesTransportSettings,
            settings.searchSessionSparkApplicationStagesSettings(),
            clientContext);
    this.searchSessionSparkApplicationStageAttemptsCallable =
        callableFactory.createUnaryCallable(
            searchSessionSparkApplicationStageAttemptsTransportSettings,
            settings.searchSessionSparkApplicationStageAttemptsSettings(),
            clientContext);
    this.searchSessionSparkApplicationStageAttemptsPagedCallable =
        callableFactory.createPagedCallable(
            searchSessionSparkApplicationStageAttemptsTransportSettings,
            settings.searchSessionSparkApplicationStageAttemptsSettings(),
            clientContext);
    this.accessSessionSparkApplicationStageAttemptCallable =
        callableFactory.createUnaryCallable(
            accessSessionSparkApplicationStageAttemptTransportSettings,
            settings.accessSessionSparkApplicationStageAttemptSettings(),
            clientContext);
    this.searchSessionSparkApplicationStageAttemptTasksCallable =
        callableFactory.createUnaryCallable(
            searchSessionSparkApplicationStageAttemptTasksTransportSettings,
            settings.searchSessionSparkApplicationStageAttemptTasksSettings(),
            clientContext);
    this.searchSessionSparkApplicationStageAttemptTasksPagedCallable =
        callableFactory.createPagedCallable(
            searchSessionSparkApplicationStageAttemptTasksTransportSettings,
            settings.searchSessionSparkApplicationStageAttemptTasksSettings(),
            clientContext);
    this.searchSessionSparkApplicationExecutorsCallable =
        callableFactory.createUnaryCallable(
            searchSessionSparkApplicationExecutorsTransportSettings,
            settings.searchSessionSparkApplicationExecutorsSettings(),
            clientContext);
    this.searchSessionSparkApplicationExecutorsPagedCallable =
        callableFactory.createPagedCallable(
            searchSessionSparkApplicationExecutorsTransportSettings,
            settings.searchSessionSparkApplicationExecutorsSettings(),
            clientContext);
    this.searchSessionSparkApplicationExecutorStageSummaryCallable =
        callableFactory.createUnaryCallable(
            searchSessionSparkApplicationExecutorStageSummaryTransportSettings,
            settings.searchSessionSparkApplicationExecutorStageSummarySettings(),
            clientContext);
    this.searchSessionSparkApplicationExecutorStageSummaryPagedCallable =
        callableFactory.createPagedCallable(
            searchSessionSparkApplicationExecutorStageSummaryTransportSettings,
            settings.searchSessionSparkApplicationExecutorStageSummarySettings(),
            clientContext);
    this.searchSessionSparkApplicationSqlQueriesCallable =
        callableFactory.createUnaryCallable(
            searchSessionSparkApplicationSqlQueriesTransportSettings,
            settings.searchSessionSparkApplicationSqlQueriesSettings(),
            clientContext);
    this.searchSessionSparkApplicationSqlQueriesPagedCallable =
        callableFactory.createPagedCallable(
            searchSessionSparkApplicationSqlQueriesTransportSettings,
            settings.searchSessionSparkApplicationSqlQueriesSettings(),
            clientContext);
    this.accessSessionSparkApplicationSqlQueryCallable =
        callableFactory.createUnaryCallable(
            accessSessionSparkApplicationSqlQueryTransportSettings,
            settings.accessSessionSparkApplicationSqlQuerySettings(),
            clientContext);
    this.accessSessionSparkApplicationSqlSparkPlanGraphCallable =
        callableFactory.createUnaryCallable(
            accessSessionSparkApplicationSqlSparkPlanGraphTransportSettings,
            settings.accessSessionSparkApplicationSqlSparkPlanGraphSettings(),
            clientContext);
    this.accessSessionSparkApplicationStageRddOperationGraphCallable =
        callableFactory.createUnaryCallable(
            accessSessionSparkApplicationStageRddOperationGraphTransportSettings,
            settings.accessSessionSparkApplicationStageRddOperationGraphSettings(),
            clientContext);
    this.accessSessionSparkApplicationEnvironmentInfoCallable =
        callableFactory.createUnaryCallable(
            accessSessionSparkApplicationEnvironmentInfoTransportSettings,
            settings.accessSessionSparkApplicationEnvironmentInfoSettings(),
            clientContext);
    this.summarizeSessionSparkApplicationJobsCallable =
        callableFactory.createUnaryCallable(
            summarizeSessionSparkApplicationJobsTransportSettings,
            settings.summarizeSessionSparkApplicationJobsSettings(),
            clientContext);
    this.summarizeSessionSparkApplicationStagesCallable =
        callableFactory.createUnaryCallable(
            summarizeSessionSparkApplicationStagesTransportSettings,
            settings.summarizeSessionSparkApplicationStagesSettings(),
            clientContext);
    this.summarizeSessionSparkApplicationStageAttemptTasksCallable =
        callableFactory.createUnaryCallable(
            summarizeSessionSparkApplicationStageAttemptTasksTransportSettings,
            settings.summarizeSessionSparkApplicationStageAttemptTasksSettings(),
            clientContext);
    this.summarizeSessionSparkApplicationExecutorsCallable =
        callableFactory.createUnaryCallable(
            summarizeSessionSparkApplicationExecutorsTransportSettings,
            settings.summarizeSessionSparkApplicationExecutorsSettings(),
            clientContext);
    this.searchSessionSparkApplicationNativeSqlQueriesCallable =
        callableFactory.createUnaryCallable(
            searchSessionSparkApplicationNativeSqlQueriesTransportSettings,
            settings.searchSessionSparkApplicationNativeSqlQueriesSettings(),
            clientContext);
    this.searchSessionSparkApplicationNativeSqlQueriesPagedCallable =
        callableFactory.createPagedCallable(
            searchSessionSparkApplicationNativeSqlQueriesTransportSettings,
            settings.searchSessionSparkApplicationNativeSqlQueriesSettings(),
            clientContext);
    this.accessSessionSparkApplicationNativeSqlQueryCallable =
        callableFactory.createUnaryCallable(
            accessSessionSparkApplicationNativeSqlQueryTransportSettings,
            settings.accessSessionSparkApplicationNativeSqlQuerySettings(),
            clientContext);
    this.accessSessionSparkApplicationNativeBuildInfoCallable =
        callableFactory.createUnaryCallable(
            accessSessionSparkApplicationNativeBuildInfoTransportSettings,
            settings.accessSessionSparkApplicationNativeBuildInfoSettings(),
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
    methodDescriptors.add(createSessionMethodDescriptor);
    methodDescriptors.add(getSessionMethodDescriptor);
    methodDescriptors.add(listSessionsMethodDescriptor);
    methodDescriptors.add(terminateSessionMethodDescriptor);
    methodDescriptors.add(deleteSessionMethodDescriptor);
    methodDescriptors.add(searchSessionSparkApplicationsMethodDescriptor);
    methodDescriptors.add(accessSessionSparkApplicationMethodDescriptor);
    methodDescriptors.add(searchSessionSparkApplicationJobsMethodDescriptor);
    methodDescriptors.add(accessSessionSparkApplicationJobMethodDescriptor);
    methodDescriptors.add(searchSessionSparkApplicationStagesMethodDescriptor);
    methodDescriptors.add(searchSessionSparkApplicationStageAttemptsMethodDescriptor);
    methodDescriptors.add(accessSessionSparkApplicationStageAttemptMethodDescriptor);
    methodDescriptors.add(searchSessionSparkApplicationStageAttemptTasksMethodDescriptor);
    methodDescriptors.add(searchSessionSparkApplicationExecutorsMethodDescriptor);
    methodDescriptors.add(searchSessionSparkApplicationExecutorStageSummaryMethodDescriptor);
    methodDescriptors.add(searchSessionSparkApplicationSqlQueriesMethodDescriptor);
    methodDescriptors.add(accessSessionSparkApplicationSqlQueryMethodDescriptor);
    methodDescriptors.add(accessSessionSparkApplicationSqlSparkPlanGraphMethodDescriptor);
    methodDescriptors.add(accessSessionSparkApplicationStageRddOperationGraphMethodDescriptor);
    methodDescriptors.add(accessSessionSparkApplicationEnvironmentInfoMethodDescriptor);
    methodDescriptors.add(summarizeSessionSparkApplicationJobsMethodDescriptor);
    methodDescriptors.add(summarizeSessionSparkApplicationStagesMethodDescriptor);
    methodDescriptors.add(summarizeSessionSparkApplicationStageAttemptTasksMethodDescriptor);
    methodDescriptors.add(summarizeSessionSparkApplicationExecutorsMethodDescriptor);
    methodDescriptors.add(searchSessionSparkApplicationNativeSqlQueriesMethodDescriptor);
    methodDescriptors.add(accessSessionSparkApplicationNativeSqlQueryMethodDescriptor);
    methodDescriptors.add(accessSessionSparkApplicationNativeBuildInfoMethodDescriptor);
    methodDescriptors.add(setIamPolicyMethodDescriptor);
    methodDescriptors.add(getIamPolicyMethodDescriptor);
    methodDescriptors.add(testIamPermissionsMethodDescriptor);
    return methodDescriptors;
  }

  public HttpJsonOperationsStub getHttpJsonOperationsStub() {
    return httpJsonOperationsStub;
  }

  @Override
  public UnaryCallable<CreateSessionRequest, Operation> createSessionCallable() {
    return createSessionCallable;
  }

  @Override
  public OperationCallable<CreateSessionRequest, Session, SessionOperationMetadata>
      createSessionOperationCallable() {
    return createSessionOperationCallable;
  }

  @Override
  public UnaryCallable<GetSessionRequest, Session> getSessionCallable() {
    return getSessionCallable;
  }

  @Override
  public UnaryCallable<ListSessionsRequest, ListSessionsResponse> listSessionsCallable() {
    return listSessionsCallable;
  }

  @Override
  public UnaryCallable<ListSessionsRequest, ListSessionsPagedResponse> listSessionsPagedCallable() {
    return listSessionsPagedCallable;
  }

  @Override
  public UnaryCallable<TerminateSessionRequest, Operation> terminateSessionCallable() {
    return terminateSessionCallable;
  }

  @Override
  public OperationCallable<TerminateSessionRequest, Session, SessionOperationMetadata>
      terminateSessionOperationCallable() {
    return terminateSessionOperationCallable;
  }

  @Override
  public UnaryCallable<DeleteSessionRequest, Operation> deleteSessionCallable() {
    return deleteSessionCallable;
  }

  @Override
  public OperationCallable<DeleteSessionRequest, Session, SessionOperationMetadata>
      deleteSessionOperationCallable() {
    return deleteSessionOperationCallable;
  }

  @Override
  public UnaryCallable<
          SearchSessionSparkApplicationsRequest, SearchSessionSparkApplicationsResponse>
      searchSessionSparkApplicationsCallable() {
    return searchSessionSparkApplicationsCallable;
  }

  @Override
  public UnaryCallable<
          SearchSessionSparkApplicationsRequest, SearchSessionSparkApplicationsPagedResponse>
      searchSessionSparkApplicationsPagedCallable() {
    return searchSessionSparkApplicationsPagedCallable;
  }

  @Override
  public UnaryCallable<AccessSessionSparkApplicationRequest, AccessSessionSparkApplicationResponse>
      accessSessionSparkApplicationCallable() {
    return accessSessionSparkApplicationCallable;
  }

  @Override
  public UnaryCallable<
          SearchSessionSparkApplicationJobsRequest, SearchSessionSparkApplicationJobsResponse>
      searchSessionSparkApplicationJobsCallable() {
    return searchSessionSparkApplicationJobsCallable;
  }

  @Override
  public UnaryCallable<
          SearchSessionSparkApplicationJobsRequest, SearchSessionSparkApplicationJobsPagedResponse>
      searchSessionSparkApplicationJobsPagedCallable() {
    return searchSessionSparkApplicationJobsPagedCallable;
  }

  @Override
  public UnaryCallable<
          AccessSessionSparkApplicationJobRequest, AccessSessionSparkApplicationJobResponse>
      accessSessionSparkApplicationJobCallable() {
    return accessSessionSparkApplicationJobCallable;
  }

  @Override
  public UnaryCallable<
          SearchSessionSparkApplicationStagesRequest, SearchSessionSparkApplicationStagesResponse>
      searchSessionSparkApplicationStagesCallable() {
    return searchSessionSparkApplicationStagesCallable;
  }

  @Override
  public UnaryCallable<
          SearchSessionSparkApplicationStagesRequest,
          SearchSessionSparkApplicationStagesPagedResponse>
      searchSessionSparkApplicationStagesPagedCallable() {
    return searchSessionSparkApplicationStagesPagedCallable;
  }

  @Override
  public UnaryCallable<
          SearchSessionSparkApplicationStageAttemptsRequest,
          SearchSessionSparkApplicationStageAttemptsResponse>
      searchSessionSparkApplicationStageAttemptsCallable() {
    return searchSessionSparkApplicationStageAttemptsCallable;
  }

  @Override
  public UnaryCallable<
          SearchSessionSparkApplicationStageAttemptsRequest,
          SearchSessionSparkApplicationStageAttemptsPagedResponse>
      searchSessionSparkApplicationStageAttemptsPagedCallable() {
    return searchSessionSparkApplicationStageAttemptsPagedCallable;
  }

  @Override
  public UnaryCallable<
          AccessSessionSparkApplicationStageAttemptRequest,
          AccessSessionSparkApplicationStageAttemptResponse>
      accessSessionSparkApplicationStageAttemptCallable() {
    return accessSessionSparkApplicationStageAttemptCallable;
  }

  @Override
  public UnaryCallable<
          SearchSessionSparkApplicationStageAttemptTasksRequest,
          SearchSessionSparkApplicationStageAttemptTasksResponse>
      searchSessionSparkApplicationStageAttemptTasksCallable() {
    return searchSessionSparkApplicationStageAttemptTasksCallable;
  }

  @Override
  public UnaryCallable<
          SearchSessionSparkApplicationStageAttemptTasksRequest,
          SearchSessionSparkApplicationStageAttemptTasksPagedResponse>
      searchSessionSparkApplicationStageAttemptTasksPagedCallable() {
    return searchSessionSparkApplicationStageAttemptTasksPagedCallable;
  }

  @Override
  public UnaryCallable<
          SearchSessionSparkApplicationExecutorsRequest,
          SearchSessionSparkApplicationExecutorsResponse>
      searchSessionSparkApplicationExecutorsCallable() {
    return searchSessionSparkApplicationExecutorsCallable;
  }

  @Override
  public UnaryCallable<
          SearchSessionSparkApplicationExecutorsRequest,
          SearchSessionSparkApplicationExecutorsPagedResponse>
      searchSessionSparkApplicationExecutorsPagedCallable() {
    return searchSessionSparkApplicationExecutorsPagedCallable;
  }

  @Override
  public UnaryCallable<
          SearchSessionSparkApplicationExecutorStageSummaryRequest,
          SearchSessionSparkApplicationExecutorStageSummaryResponse>
      searchSessionSparkApplicationExecutorStageSummaryCallable() {
    return searchSessionSparkApplicationExecutorStageSummaryCallable;
  }

  @Override
  public UnaryCallable<
          SearchSessionSparkApplicationExecutorStageSummaryRequest,
          SearchSessionSparkApplicationExecutorStageSummaryPagedResponse>
      searchSessionSparkApplicationExecutorStageSummaryPagedCallable() {
    return searchSessionSparkApplicationExecutorStageSummaryPagedCallable;
  }

  @Override
  public UnaryCallable<
          SearchSessionSparkApplicationSqlQueriesRequest,
          SearchSessionSparkApplicationSqlQueriesResponse>
      searchSessionSparkApplicationSqlQueriesCallable() {
    return searchSessionSparkApplicationSqlQueriesCallable;
  }

  @Override
  public UnaryCallable<
          SearchSessionSparkApplicationSqlQueriesRequest,
          SearchSessionSparkApplicationSqlQueriesPagedResponse>
      searchSessionSparkApplicationSqlQueriesPagedCallable() {
    return searchSessionSparkApplicationSqlQueriesPagedCallable;
  }

  @Override
  public UnaryCallable<
          AccessSessionSparkApplicationSqlQueryRequest,
          AccessSessionSparkApplicationSqlQueryResponse>
      accessSessionSparkApplicationSqlQueryCallable() {
    return accessSessionSparkApplicationSqlQueryCallable;
  }

  @Override
  public UnaryCallable<
          AccessSessionSparkApplicationSqlSparkPlanGraphRequest,
          AccessSessionSparkApplicationSqlSparkPlanGraphResponse>
      accessSessionSparkApplicationSqlSparkPlanGraphCallable() {
    return accessSessionSparkApplicationSqlSparkPlanGraphCallable;
  }

  @Override
  public UnaryCallable<
          AccessSessionSparkApplicationStageRddOperationGraphRequest,
          AccessSessionSparkApplicationStageRddOperationGraphResponse>
      accessSessionSparkApplicationStageRddOperationGraphCallable() {
    return accessSessionSparkApplicationStageRddOperationGraphCallable;
  }

  @Override
  public UnaryCallable<
          AccessSessionSparkApplicationEnvironmentInfoRequest,
          AccessSessionSparkApplicationEnvironmentInfoResponse>
      accessSessionSparkApplicationEnvironmentInfoCallable() {
    return accessSessionSparkApplicationEnvironmentInfoCallable;
  }

  @Override
  public UnaryCallable<
          SummarizeSessionSparkApplicationJobsRequest, SummarizeSessionSparkApplicationJobsResponse>
      summarizeSessionSparkApplicationJobsCallable() {
    return summarizeSessionSparkApplicationJobsCallable;
  }

  @Override
  public UnaryCallable<
          SummarizeSessionSparkApplicationStagesRequest,
          SummarizeSessionSparkApplicationStagesResponse>
      summarizeSessionSparkApplicationStagesCallable() {
    return summarizeSessionSparkApplicationStagesCallable;
  }

  @Override
  public UnaryCallable<
          SummarizeSessionSparkApplicationStageAttemptTasksRequest,
          SummarizeSessionSparkApplicationStageAttemptTasksResponse>
      summarizeSessionSparkApplicationStageAttemptTasksCallable() {
    return summarizeSessionSparkApplicationStageAttemptTasksCallable;
  }

  @Override
  public UnaryCallable<
          SummarizeSessionSparkApplicationExecutorsRequest,
          SummarizeSessionSparkApplicationExecutorsResponse>
      summarizeSessionSparkApplicationExecutorsCallable() {
    return summarizeSessionSparkApplicationExecutorsCallable;
  }

  @Override
  public UnaryCallable<
          SearchSessionSparkApplicationNativeSqlQueriesRequest,
          SearchSessionSparkApplicationNativeSqlQueriesResponse>
      searchSessionSparkApplicationNativeSqlQueriesCallable() {
    return searchSessionSparkApplicationNativeSqlQueriesCallable;
  }

  @Override
  public UnaryCallable<
          SearchSessionSparkApplicationNativeSqlQueriesRequest,
          SearchSessionSparkApplicationNativeSqlQueriesPagedResponse>
      searchSessionSparkApplicationNativeSqlQueriesPagedCallable() {
    return searchSessionSparkApplicationNativeSqlQueriesPagedCallable;
  }

  @Override
  public UnaryCallable<
          AccessSessionSparkApplicationNativeSqlQueryRequest,
          AccessSessionSparkApplicationNativeSqlQueryResponse>
      accessSessionSparkApplicationNativeSqlQueryCallable() {
    return accessSessionSparkApplicationNativeSqlQueryCallable;
  }

  @Override
  public UnaryCallable<
          AccessSessionSparkApplicationNativeBuildInfoRequest,
          AccessSessionSparkApplicationNativeBuildInfoResponse>
      accessSessionSparkApplicationNativeBuildInfoCallable() {
    return accessSessionSparkApplicationNativeBuildInfoCallable;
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

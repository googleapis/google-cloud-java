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

import com.google.api.gax.core.BackgroundResource;
import com.google.api.gax.core.BackgroundResourceAggregation;
import com.google.api.gax.grpc.GrpcCallSettings;
import com.google.api.gax.grpc.GrpcStubCallableFactory;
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
import com.google.iam.v1.GetIamPolicyRequest;
import com.google.iam.v1.Policy;
import com.google.iam.v1.SetIamPolicyRequest;
import com.google.iam.v1.TestIamPermissionsRequest;
import com.google.iam.v1.TestIamPermissionsResponse;
import com.google.longrunning.Operation;
import com.google.longrunning.stub.GrpcOperationsStub;
import io.grpc.MethodDescriptor;
import io.grpc.protobuf.ProtoUtils;
import java.io.IOException;
import java.util.concurrent.TimeUnit;
import javax.annotation.Generated;
import org.jspecify.annotations.NullMarked;

// AUTO-GENERATED DOCUMENTATION AND CLASS.
/**
 * gRPC stub implementation for the SessionController service API.
 *
 * <p>This class is for advanced usage and reflects the underlying API directly.
 */
@NullMarked
@Generated("by gapic-generator-java")
public class GrpcSessionControllerStub extends SessionControllerStub {
  private static final MethodDescriptor<CreateSessionRequest, Operation>
      createSessionMethodDescriptor =
          MethodDescriptor.<CreateSessionRequest, Operation>newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName("google.cloud.dataproc.v1.SessionController/CreateSession")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(CreateSessionRequest.getDefaultInstance()))
              .setResponseMarshaller(ProtoUtils.marshaller(Operation.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<GetSessionRequest, Session> getSessionMethodDescriptor =
      MethodDescriptor.<GetSessionRequest, Session>newBuilder()
          .setType(MethodDescriptor.MethodType.UNARY)
          .setFullMethodName("google.cloud.dataproc.v1.SessionController/GetSession")
          .setRequestMarshaller(ProtoUtils.marshaller(GetSessionRequest.getDefaultInstance()))
          .setResponseMarshaller(ProtoUtils.marshaller(Session.getDefaultInstance()))
          .setSampledToLocalTracing(true)
          .build();

  private static final MethodDescriptor<ListSessionsRequest, ListSessionsResponse>
      listSessionsMethodDescriptor =
          MethodDescriptor.<ListSessionsRequest, ListSessionsResponse>newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName("google.cloud.dataproc.v1.SessionController/ListSessions")
              .setRequestMarshaller(ProtoUtils.marshaller(ListSessionsRequest.getDefaultInstance()))
              .setResponseMarshaller(
                  ProtoUtils.marshaller(ListSessionsResponse.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<TerminateSessionRequest, Operation>
      terminateSessionMethodDescriptor =
          MethodDescriptor.<TerminateSessionRequest, Operation>newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName("google.cloud.dataproc.v1.SessionController/TerminateSession")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(TerminateSessionRequest.getDefaultInstance()))
              .setResponseMarshaller(ProtoUtils.marshaller(Operation.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<DeleteSessionRequest, Operation>
      deleteSessionMethodDescriptor =
          MethodDescriptor.<DeleteSessionRequest, Operation>newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName("google.cloud.dataproc.v1.SessionController/DeleteSession")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(DeleteSessionRequest.getDefaultInstance()))
              .setResponseMarshaller(ProtoUtils.marshaller(Operation.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<
          SearchSessionSparkApplicationsRequest, SearchSessionSparkApplicationsResponse>
      searchSessionSparkApplicationsMethodDescriptor =
          MethodDescriptor
              .<SearchSessionSparkApplicationsRequest, SearchSessionSparkApplicationsResponse>
                  newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(
                  "google.cloud.dataproc.v1.SessionController/SearchSessionSparkApplications")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(SearchSessionSparkApplicationsRequest.getDefaultInstance()))
              .setResponseMarshaller(
                  ProtoUtils.marshaller(
                      SearchSessionSparkApplicationsResponse.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<
          AccessSessionSparkApplicationRequest, AccessSessionSparkApplicationResponse>
      accessSessionSparkApplicationMethodDescriptor =
          MethodDescriptor
              .<AccessSessionSparkApplicationRequest, AccessSessionSparkApplicationResponse>
                  newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(
                  "google.cloud.dataproc.v1.SessionController/AccessSessionSparkApplication")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(AccessSessionSparkApplicationRequest.getDefaultInstance()))
              .setResponseMarshaller(
                  ProtoUtils.marshaller(AccessSessionSparkApplicationResponse.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<
          SearchSessionSparkApplicationJobsRequest, SearchSessionSparkApplicationJobsResponse>
      searchSessionSparkApplicationJobsMethodDescriptor =
          MethodDescriptor
              .<SearchSessionSparkApplicationJobsRequest, SearchSessionSparkApplicationJobsResponse>
                  newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(
                  "google.cloud.dataproc.v1.SessionController/SearchSessionSparkApplicationJobs")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(
                      SearchSessionSparkApplicationJobsRequest.getDefaultInstance()))
              .setResponseMarshaller(
                  ProtoUtils.marshaller(
                      SearchSessionSparkApplicationJobsResponse.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<
          AccessSessionSparkApplicationJobRequest, AccessSessionSparkApplicationJobResponse>
      accessSessionSparkApplicationJobMethodDescriptor =
          MethodDescriptor
              .<AccessSessionSparkApplicationJobRequest, AccessSessionSparkApplicationJobResponse>
                  newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(
                  "google.cloud.dataproc.v1.SessionController/AccessSessionSparkApplicationJob")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(
                      AccessSessionSparkApplicationJobRequest.getDefaultInstance()))
              .setResponseMarshaller(
                  ProtoUtils.marshaller(
                      AccessSessionSparkApplicationJobResponse.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<
          SearchSessionSparkApplicationStagesRequest, SearchSessionSparkApplicationStagesResponse>
      searchSessionSparkApplicationStagesMethodDescriptor =
          MethodDescriptor
              .<SearchSessionSparkApplicationStagesRequest,
                  SearchSessionSparkApplicationStagesResponse>
                  newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(
                  "google.cloud.dataproc.v1.SessionController/SearchSessionSparkApplicationStages")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(
                      SearchSessionSparkApplicationStagesRequest.getDefaultInstance()))
              .setResponseMarshaller(
                  ProtoUtils.marshaller(
                      SearchSessionSparkApplicationStagesResponse.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<
          SearchSessionSparkApplicationStageAttemptsRequest,
          SearchSessionSparkApplicationStageAttemptsResponse>
      searchSessionSparkApplicationStageAttemptsMethodDescriptor =
          MethodDescriptor
              .<SearchSessionSparkApplicationStageAttemptsRequest,
                  SearchSessionSparkApplicationStageAttemptsResponse>
                  newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(
                  "google.cloud.dataproc.v1.SessionController/SearchSessionSparkApplicationStageAttempts")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(
                      SearchSessionSparkApplicationStageAttemptsRequest.getDefaultInstance()))
              .setResponseMarshaller(
                  ProtoUtils.marshaller(
                      SearchSessionSparkApplicationStageAttemptsResponse.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<
          AccessSessionSparkApplicationStageAttemptRequest,
          AccessSessionSparkApplicationStageAttemptResponse>
      accessSessionSparkApplicationStageAttemptMethodDescriptor =
          MethodDescriptor
              .<AccessSessionSparkApplicationStageAttemptRequest,
                  AccessSessionSparkApplicationStageAttemptResponse>
                  newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(
                  "google.cloud.dataproc.v1.SessionController/AccessSessionSparkApplicationStageAttempt")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(
                      AccessSessionSparkApplicationStageAttemptRequest.getDefaultInstance()))
              .setResponseMarshaller(
                  ProtoUtils.marshaller(
                      AccessSessionSparkApplicationStageAttemptResponse.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<
          SearchSessionSparkApplicationStageAttemptTasksRequest,
          SearchSessionSparkApplicationStageAttemptTasksResponse>
      searchSessionSparkApplicationStageAttemptTasksMethodDescriptor =
          MethodDescriptor
              .<SearchSessionSparkApplicationStageAttemptTasksRequest,
                  SearchSessionSparkApplicationStageAttemptTasksResponse>
                  newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(
                  "google.cloud.dataproc.v1.SessionController/SearchSessionSparkApplicationStageAttemptTasks")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(
                      SearchSessionSparkApplicationStageAttemptTasksRequest.getDefaultInstance()))
              .setResponseMarshaller(
                  ProtoUtils.marshaller(
                      SearchSessionSparkApplicationStageAttemptTasksResponse.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<
          SearchSessionSparkApplicationExecutorsRequest,
          SearchSessionSparkApplicationExecutorsResponse>
      searchSessionSparkApplicationExecutorsMethodDescriptor =
          MethodDescriptor
              .<SearchSessionSparkApplicationExecutorsRequest,
                  SearchSessionSparkApplicationExecutorsResponse>
                  newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(
                  "google.cloud.dataproc.v1.SessionController/SearchSessionSparkApplicationExecutors")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(
                      SearchSessionSparkApplicationExecutorsRequest.getDefaultInstance()))
              .setResponseMarshaller(
                  ProtoUtils.marshaller(
                      SearchSessionSparkApplicationExecutorsResponse.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<
          SearchSessionSparkApplicationExecutorStageSummaryRequest,
          SearchSessionSparkApplicationExecutorStageSummaryResponse>
      searchSessionSparkApplicationExecutorStageSummaryMethodDescriptor =
          MethodDescriptor
              .<SearchSessionSparkApplicationExecutorStageSummaryRequest,
                  SearchSessionSparkApplicationExecutorStageSummaryResponse>
                  newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(
                  "google.cloud.dataproc.v1.SessionController/SearchSessionSparkApplicationExecutorStageSummary")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(
                      SearchSessionSparkApplicationExecutorStageSummaryRequest
                          .getDefaultInstance()))
              .setResponseMarshaller(
                  ProtoUtils.marshaller(
                      SearchSessionSparkApplicationExecutorStageSummaryResponse
                          .getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<
          SearchSessionSparkApplicationSqlQueriesRequest,
          SearchSessionSparkApplicationSqlQueriesResponse>
      searchSessionSparkApplicationSqlQueriesMethodDescriptor =
          MethodDescriptor
              .<SearchSessionSparkApplicationSqlQueriesRequest,
                  SearchSessionSparkApplicationSqlQueriesResponse>
                  newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(
                  "google.cloud.dataproc.v1.SessionController/SearchSessionSparkApplicationSqlQueries")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(
                      SearchSessionSparkApplicationSqlQueriesRequest.getDefaultInstance()))
              .setResponseMarshaller(
                  ProtoUtils.marshaller(
                      SearchSessionSparkApplicationSqlQueriesResponse.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<
          AccessSessionSparkApplicationSqlQueryRequest,
          AccessSessionSparkApplicationSqlQueryResponse>
      accessSessionSparkApplicationSqlQueryMethodDescriptor =
          MethodDescriptor
              .<AccessSessionSparkApplicationSqlQueryRequest,
                  AccessSessionSparkApplicationSqlQueryResponse>
                  newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(
                  "google.cloud.dataproc.v1.SessionController/AccessSessionSparkApplicationSqlQuery")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(
                      AccessSessionSparkApplicationSqlQueryRequest.getDefaultInstance()))
              .setResponseMarshaller(
                  ProtoUtils.marshaller(
                      AccessSessionSparkApplicationSqlQueryResponse.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<
          AccessSessionSparkApplicationSqlSparkPlanGraphRequest,
          AccessSessionSparkApplicationSqlSparkPlanGraphResponse>
      accessSessionSparkApplicationSqlSparkPlanGraphMethodDescriptor =
          MethodDescriptor
              .<AccessSessionSparkApplicationSqlSparkPlanGraphRequest,
                  AccessSessionSparkApplicationSqlSparkPlanGraphResponse>
                  newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(
                  "google.cloud.dataproc.v1.SessionController/AccessSessionSparkApplicationSqlSparkPlanGraph")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(
                      AccessSessionSparkApplicationSqlSparkPlanGraphRequest.getDefaultInstance()))
              .setResponseMarshaller(
                  ProtoUtils.marshaller(
                      AccessSessionSparkApplicationSqlSparkPlanGraphResponse.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<
          AccessSessionSparkApplicationStageRddOperationGraphRequest,
          AccessSessionSparkApplicationStageRddOperationGraphResponse>
      accessSessionSparkApplicationStageRddOperationGraphMethodDescriptor =
          MethodDescriptor
              .<AccessSessionSparkApplicationStageRddOperationGraphRequest,
                  AccessSessionSparkApplicationStageRddOperationGraphResponse>
                  newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(
                  "google.cloud.dataproc.v1.SessionController/AccessSessionSparkApplicationStageRddOperationGraph")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(
                      AccessSessionSparkApplicationStageRddOperationGraphRequest
                          .getDefaultInstance()))
              .setResponseMarshaller(
                  ProtoUtils.marshaller(
                      AccessSessionSparkApplicationStageRddOperationGraphResponse
                          .getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<
          AccessSessionSparkApplicationEnvironmentInfoRequest,
          AccessSessionSparkApplicationEnvironmentInfoResponse>
      accessSessionSparkApplicationEnvironmentInfoMethodDescriptor =
          MethodDescriptor
              .<AccessSessionSparkApplicationEnvironmentInfoRequest,
                  AccessSessionSparkApplicationEnvironmentInfoResponse>
                  newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(
                  "google.cloud.dataproc.v1.SessionController/AccessSessionSparkApplicationEnvironmentInfo")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(
                      AccessSessionSparkApplicationEnvironmentInfoRequest.getDefaultInstance()))
              .setResponseMarshaller(
                  ProtoUtils.marshaller(
                      AccessSessionSparkApplicationEnvironmentInfoResponse.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<
          SummarizeSessionSparkApplicationJobsRequest, SummarizeSessionSparkApplicationJobsResponse>
      summarizeSessionSparkApplicationJobsMethodDescriptor =
          MethodDescriptor
              .<SummarizeSessionSparkApplicationJobsRequest,
                  SummarizeSessionSparkApplicationJobsResponse>
                  newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(
                  "google.cloud.dataproc.v1.SessionController/SummarizeSessionSparkApplicationJobs")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(
                      SummarizeSessionSparkApplicationJobsRequest.getDefaultInstance()))
              .setResponseMarshaller(
                  ProtoUtils.marshaller(
                      SummarizeSessionSparkApplicationJobsResponse.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<
          SummarizeSessionSparkApplicationStagesRequest,
          SummarizeSessionSparkApplicationStagesResponse>
      summarizeSessionSparkApplicationStagesMethodDescriptor =
          MethodDescriptor
              .<SummarizeSessionSparkApplicationStagesRequest,
                  SummarizeSessionSparkApplicationStagesResponse>
                  newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(
                  "google.cloud.dataproc.v1.SessionController/SummarizeSessionSparkApplicationStages")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(
                      SummarizeSessionSparkApplicationStagesRequest.getDefaultInstance()))
              .setResponseMarshaller(
                  ProtoUtils.marshaller(
                      SummarizeSessionSparkApplicationStagesResponse.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<
          SummarizeSessionSparkApplicationStageAttemptTasksRequest,
          SummarizeSessionSparkApplicationStageAttemptTasksResponse>
      summarizeSessionSparkApplicationStageAttemptTasksMethodDescriptor =
          MethodDescriptor
              .<SummarizeSessionSparkApplicationStageAttemptTasksRequest,
                  SummarizeSessionSparkApplicationStageAttemptTasksResponse>
                  newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(
                  "google.cloud.dataproc.v1.SessionController/SummarizeSessionSparkApplicationStageAttemptTasks")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(
                      SummarizeSessionSparkApplicationStageAttemptTasksRequest
                          .getDefaultInstance()))
              .setResponseMarshaller(
                  ProtoUtils.marshaller(
                      SummarizeSessionSparkApplicationStageAttemptTasksResponse
                          .getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<
          SummarizeSessionSparkApplicationExecutorsRequest,
          SummarizeSessionSparkApplicationExecutorsResponse>
      summarizeSessionSparkApplicationExecutorsMethodDescriptor =
          MethodDescriptor
              .<SummarizeSessionSparkApplicationExecutorsRequest,
                  SummarizeSessionSparkApplicationExecutorsResponse>
                  newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(
                  "google.cloud.dataproc.v1.SessionController/SummarizeSessionSparkApplicationExecutors")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(
                      SummarizeSessionSparkApplicationExecutorsRequest.getDefaultInstance()))
              .setResponseMarshaller(
                  ProtoUtils.marshaller(
                      SummarizeSessionSparkApplicationExecutorsResponse.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<
          SearchSessionSparkApplicationNativeSqlQueriesRequest,
          SearchSessionSparkApplicationNativeSqlQueriesResponse>
      searchSessionSparkApplicationNativeSqlQueriesMethodDescriptor =
          MethodDescriptor
              .<SearchSessionSparkApplicationNativeSqlQueriesRequest,
                  SearchSessionSparkApplicationNativeSqlQueriesResponse>
                  newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(
                  "google.cloud.dataproc.v1.SessionController/SearchSessionSparkApplicationNativeSqlQueries")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(
                      SearchSessionSparkApplicationNativeSqlQueriesRequest.getDefaultInstance()))
              .setResponseMarshaller(
                  ProtoUtils.marshaller(
                      SearchSessionSparkApplicationNativeSqlQueriesResponse.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<
          AccessSessionSparkApplicationNativeSqlQueryRequest,
          AccessSessionSparkApplicationNativeSqlQueryResponse>
      accessSessionSparkApplicationNativeSqlQueryMethodDescriptor =
          MethodDescriptor
              .<AccessSessionSparkApplicationNativeSqlQueryRequest,
                  AccessSessionSparkApplicationNativeSqlQueryResponse>
                  newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(
                  "google.cloud.dataproc.v1.SessionController/AccessSessionSparkApplicationNativeSqlQuery")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(
                      AccessSessionSparkApplicationNativeSqlQueryRequest.getDefaultInstance()))
              .setResponseMarshaller(
                  ProtoUtils.marshaller(
                      AccessSessionSparkApplicationNativeSqlQueryResponse.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<
          AccessSessionSparkApplicationNativeBuildInfoRequest,
          AccessSessionSparkApplicationNativeBuildInfoResponse>
      accessSessionSparkApplicationNativeBuildInfoMethodDescriptor =
          MethodDescriptor
              .<AccessSessionSparkApplicationNativeBuildInfoRequest,
                  AccessSessionSparkApplicationNativeBuildInfoResponse>
                  newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(
                  "google.cloud.dataproc.v1.SessionController/AccessSessionSparkApplicationNativeBuildInfo")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(
                      AccessSessionSparkApplicationNativeBuildInfoRequest.getDefaultInstance()))
              .setResponseMarshaller(
                  ProtoUtils.marshaller(
                      AccessSessionSparkApplicationNativeBuildInfoResponse.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<SetIamPolicyRequest, Policy> setIamPolicyMethodDescriptor =
      MethodDescriptor.<SetIamPolicyRequest, Policy>newBuilder()
          .setType(MethodDescriptor.MethodType.UNARY)
          .setFullMethodName("google.iam.v1.IAMPolicy/SetIamPolicy")
          .setRequestMarshaller(ProtoUtils.marshaller(SetIamPolicyRequest.getDefaultInstance()))
          .setResponseMarshaller(ProtoUtils.marshaller(Policy.getDefaultInstance()))
          .setSampledToLocalTracing(true)
          .build();

  private static final MethodDescriptor<GetIamPolicyRequest, Policy> getIamPolicyMethodDescriptor =
      MethodDescriptor.<GetIamPolicyRequest, Policy>newBuilder()
          .setType(MethodDescriptor.MethodType.UNARY)
          .setFullMethodName("google.iam.v1.IAMPolicy/GetIamPolicy")
          .setRequestMarshaller(ProtoUtils.marshaller(GetIamPolicyRequest.getDefaultInstance()))
          .setResponseMarshaller(ProtoUtils.marshaller(Policy.getDefaultInstance()))
          .setSampledToLocalTracing(true)
          .build();

  private static final MethodDescriptor<TestIamPermissionsRequest, TestIamPermissionsResponse>
      testIamPermissionsMethodDescriptor =
          MethodDescriptor.<TestIamPermissionsRequest, TestIamPermissionsResponse>newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName("google.iam.v1.IAMPolicy/TestIamPermissions")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(TestIamPermissionsRequest.getDefaultInstance()))
              .setResponseMarshaller(
                  ProtoUtils.marshaller(TestIamPermissionsResponse.getDefaultInstance()))
              .setSampledToLocalTracing(true)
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
  private final GrpcOperationsStub operationsStub;
  private final GrpcStubCallableFactory callableFactory;

  public static final GrpcSessionControllerStub create(SessionControllerStubSettings settings)
      throws IOException {
    return new GrpcSessionControllerStub(settings, ClientContext.create(settings));
  }

  public static final GrpcSessionControllerStub create(ClientContext clientContext)
      throws IOException {
    return new GrpcSessionControllerStub(
        SessionControllerStubSettings.newBuilder().build(), clientContext);
  }

  public static final GrpcSessionControllerStub create(
      ClientContext clientContext, GrpcStubCallableFactory callableFactory) throws IOException {
    return new GrpcSessionControllerStub(
        SessionControllerStubSettings.newBuilder().build(), clientContext, callableFactory);
  }

  /**
   * Constructs an instance of GrpcSessionControllerStub, using the given settings. This is
   * protected so that it is easy to make a subclass, but otherwise, the static factory methods
   * should be preferred.
   */
  protected GrpcSessionControllerStub(
      SessionControllerStubSettings settings, ClientContext clientContext) throws IOException {
    this(settings, clientContext, new GrpcSessionControllerCallableFactory());
  }

  /**
   * Constructs an instance of GrpcSessionControllerStub, using the given settings. This is
   * protected so that it is easy to make a subclass, but otherwise, the static factory methods
   * should be preferred.
   */
  protected GrpcSessionControllerStub(
      SessionControllerStubSettings settings,
      ClientContext clientContext,
      GrpcStubCallableFactory callableFactory)
      throws IOException {
    this.callableFactory = callableFactory;
    this.operationsStub = GrpcOperationsStub.create(clientContext, callableFactory);

    GrpcCallSettings<CreateSessionRequest, Operation> createSessionTransportSettings =
        GrpcCallSettings.<CreateSessionRequest, Operation>newBuilder()
            .setMethodDescriptor(createSessionMethodDescriptor)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  builder.add("parent", String.valueOf(request.getParent()));
                  return builder.build();
                })
            .setResourceNameExtractor(request -> request.getParent())
            .build();
    GrpcCallSettings<GetSessionRequest, Session> getSessionTransportSettings =
        GrpcCallSettings.<GetSessionRequest, Session>newBuilder()
            .setMethodDescriptor(getSessionMethodDescriptor)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  builder.add("name", String.valueOf(request.getName()));
                  return builder.build();
                })
            .setResourceNameExtractor(request -> request.getName())
            .build();
    GrpcCallSettings<ListSessionsRequest, ListSessionsResponse> listSessionsTransportSettings =
        GrpcCallSettings.<ListSessionsRequest, ListSessionsResponse>newBuilder()
            .setMethodDescriptor(listSessionsMethodDescriptor)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  builder.add("parent", String.valueOf(request.getParent()));
                  return builder.build();
                })
            .setResourceNameExtractor(request -> request.getParent())
            .build();
    GrpcCallSettings<TerminateSessionRequest, Operation> terminateSessionTransportSettings =
        GrpcCallSettings.<TerminateSessionRequest, Operation>newBuilder()
            .setMethodDescriptor(terminateSessionMethodDescriptor)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  builder.add("name", String.valueOf(request.getName()));
                  return builder.build();
                })
            .setResourceNameExtractor(request -> request.getName())
            .build();
    GrpcCallSettings<DeleteSessionRequest, Operation> deleteSessionTransportSettings =
        GrpcCallSettings.<DeleteSessionRequest, Operation>newBuilder()
            .setMethodDescriptor(deleteSessionMethodDescriptor)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  builder.add("name", String.valueOf(request.getName()));
                  return builder.build();
                })
            .setResourceNameExtractor(request -> request.getName())
            .build();
    GrpcCallSettings<SearchSessionSparkApplicationsRequest, SearchSessionSparkApplicationsResponse>
        searchSessionSparkApplicationsTransportSettings =
            GrpcCallSettings
                .<SearchSessionSparkApplicationsRequest, SearchSessionSparkApplicationsResponse>
                    newBuilder()
                .setMethodDescriptor(searchSessionSparkApplicationsMethodDescriptor)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("parent", String.valueOf(request.getParent()));
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getParent())
                .build();
    GrpcCallSettings<AccessSessionSparkApplicationRequest, AccessSessionSparkApplicationResponse>
        accessSessionSparkApplicationTransportSettings =
            GrpcCallSettings
                .<AccessSessionSparkApplicationRequest, AccessSessionSparkApplicationResponse>
                    newBuilder()
                .setMethodDescriptor(accessSessionSparkApplicationMethodDescriptor)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("name", String.valueOf(request.getName()));
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getName())
                .build();
    GrpcCallSettings<
            SearchSessionSparkApplicationJobsRequest, SearchSessionSparkApplicationJobsResponse>
        searchSessionSparkApplicationJobsTransportSettings =
            GrpcCallSettings
                .<SearchSessionSparkApplicationJobsRequest,
                    SearchSessionSparkApplicationJobsResponse>
                    newBuilder()
                .setMethodDescriptor(searchSessionSparkApplicationJobsMethodDescriptor)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("name", String.valueOf(request.getName()));
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getName())
                .build();
    GrpcCallSettings<
            AccessSessionSparkApplicationJobRequest, AccessSessionSparkApplicationJobResponse>
        accessSessionSparkApplicationJobTransportSettings =
            GrpcCallSettings
                .<AccessSessionSparkApplicationJobRequest, AccessSessionSparkApplicationJobResponse>
                    newBuilder()
                .setMethodDescriptor(accessSessionSparkApplicationJobMethodDescriptor)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("name", String.valueOf(request.getName()));
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getName())
                .build();
    GrpcCallSettings<
            SearchSessionSparkApplicationStagesRequest, SearchSessionSparkApplicationStagesResponse>
        searchSessionSparkApplicationStagesTransportSettings =
            GrpcCallSettings
                .<SearchSessionSparkApplicationStagesRequest,
                    SearchSessionSparkApplicationStagesResponse>
                    newBuilder()
                .setMethodDescriptor(searchSessionSparkApplicationStagesMethodDescriptor)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("name", String.valueOf(request.getName()));
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getName())
                .build();
    GrpcCallSettings<
            SearchSessionSparkApplicationStageAttemptsRequest,
            SearchSessionSparkApplicationStageAttemptsResponse>
        searchSessionSparkApplicationStageAttemptsTransportSettings =
            GrpcCallSettings
                .<SearchSessionSparkApplicationStageAttemptsRequest,
                    SearchSessionSparkApplicationStageAttemptsResponse>
                    newBuilder()
                .setMethodDescriptor(searchSessionSparkApplicationStageAttemptsMethodDescriptor)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("name", String.valueOf(request.getName()));
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getName())
                .build();
    GrpcCallSettings<
            AccessSessionSparkApplicationStageAttemptRequest,
            AccessSessionSparkApplicationStageAttemptResponse>
        accessSessionSparkApplicationStageAttemptTransportSettings =
            GrpcCallSettings
                .<AccessSessionSparkApplicationStageAttemptRequest,
                    AccessSessionSparkApplicationStageAttemptResponse>
                    newBuilder()
                .setMethodDescriptor(accessSessionSparkApplicationStageAttemptMethodDescriptor)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("name", String.valueOf(request.getName()));
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getName())
                .build();
    GrpcCallSettings<
            SearchSessionSparkApplicationStageAttemptTasksRequest,
            SearchSessionSparkApplicationStageAttemptTasksResponse>
        searchSessionSparkApplicationStageAttemptTasksTransportSettings =
            GrpcCallSettings
                .<SearchSessionSparkApplicationStageAttemptTasksRequest,
                    SearchSessionSparkApplicationStageAttemptTasksResponse>
                    newBuilder()
                .setMethodDescriptor(searchSessionSparkApplicationStageAttemptTasksMethodDescriptor)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("name", String.valueOf(request.getName()));
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getName())
                .build();
    GrpcCallSettings<
            SearchSessionSparkApplicationExecutorsRequest,
            SearchSessionSparkApplicationExecutorsResponse>
        searchSessionSparkApplicationExecutorsTransportSettings =
            GrpcCallSettings
                .<SearchSessionSparkApplicationExecutorsRequest,
                    SearchSessionSparkApplicationExecutorsResponse>
                    newBuilder()
                .setMethodDescriptor(searchSessionSparkApplicationExecutorsMethodDescriptor)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("name", String.valueOf(request.getName()));
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getName())
                .build();
    GrpcCallSettings<
            SearchSessionSparkApplicationExecutorStageSummaryRequest,
            SearchSessionSparkApplicationExecutorStageSummaryResponse>
        searchSessionSparkApplicationExecutorStageSummaryTransportSettings =
            GrpcCallSettings
                .<SearchSessionSparkApplicationExecutorStageSummaryRequest,
                    SearchSessionSparkApplicationExecutorStageSummaryResponse>
                    newBuilder()
                .setMethodDescriptor(
                    searchSessionSparkApplicationExecutorStageSummaryMethodDescriptor)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("name", String.valueOf(request.getName()));
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getName())
                .build();
    GrpcCallSettings<
            SearchSessionSparkApplicationSqlQueriesRequest,
            SearchSessionSparkApplicationSqlQueriesResponse>
        searchSessionSparkApplicationSqlQueriesTransportSettings =
            GrpcCallSettings
                .<SearchSessionSparkApplicationSqlQueriesRequest,
                    SearchSessionSparkApplicationSqlQueriesResponse>
                    newBuilder()
                .setMethodDescriptor(searchSessionSparkApplicationSqlQueriesMethodDescriptor)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("name", String.valueOf(request.getName()));
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getName())
                .build();
    GrpcCallSettings<
            AccessSessionSparkApplicationSqlQueryRequest,
            AccessSessionSparkApplicationSqlQueryResponse>
        accessSessionSparkApplicationSqlQueryTransportSettings =
            GrpcCallSettings
                .<AccessSessionSparkApplicationSqlQueryRequest,
                    AccessSessionSparkApplicationSqlQueryResponse>
                    newBuilder()
                .setMethodDescriptor(accessSessionSparkApplicationSqlQueryMethodDescriptor)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("name", String.valueOf(request.getName()));
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getName())
                .build();
    GrpcCallSettings<
            AccessSessionSparkApplicationSqlSparkPlanGraphRequest,
            AccessSessionSparkApplicationSqlSparkPlanGraphResponse>
        accessSessionSparkApplicationSqlSparkPlanGraphTransportSettings =
            GrpcCallSettings
                .<AccessSessionSparkApplicationSqlSparkPlanGraphRequest,
                    AccessSessionSparkApplicationSqlSparkPlanGraphResponse>
                    newBuilder()
                .setMethodDescriptor(accessSessionSparkApplicationSqlSparkPlanGraphMethodDescriptor)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("name", String.valueOf(request.getName()));
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getName())
                .build();
    GrpcCallSettings<
            AccessSessionSparkApplicationStageRddOperationGraphRequest,
            AccessSessionSparkApplicationStageRddOperationGraphResponse>
        accessSessionSparkApplicationStageRddOperationGraphTransportSettings =
            GrpcCallSettings
                .<AccessSessionSparkApplicationStageRddOperationGraphRequest,
                    AccessSessionSparkApplicationStageRddOperationGraphResponse>
                    newBuilder()
                .setMethodDescriptor(
                    accessSessionSparkApplicationStageRddOperationGraphMethodDescriptor)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("name", String.valueOf(request.getName()));
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getName())
                .build();
    GrpcCallSettings<
            AccessSessionSparkApplicationEnvironmentInfoRequest,
            AccessSessionSparkApplicationEnvironmentInfoResponse>
        accessSessionSparkApplicationEnvironmentInfoTransportSettings =
            GrpcCallSettings
                .<AccessSessionSparkApplicationEnvironmentInfoRequest,
                    AccessSessionSparkApplicationEnvironmentInfoResponse>
                    newBuilder()
                .setMethodDescriptor(accessSessionSparkApplicationEnvironmentInfoMethodDescriptor)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("name", String.valueOf(request.getName()));
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getName())
                .build();
    GrpcCallSettings<
            SummarizeSessionSparkApplicationJobsRequest,
            SummarizeSessionSparkApplicationJobsResponse>
        summarizeSessionSparkApplicationJobsTransportSettings =
            GrpcCallSettings
                .<SummarizeSessionSparkApplicationJobsRequest,
                    SummarizeSessionSparkApplicationJobsResponse>
                    newBuilder()
                .setMethodDescriptor(summarizeSessionSparkApplicationJobsMethodDescriptor)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("name", String.valueOf(request.getName()));
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getName())
                .build();
    GrpcCallSettings<
            SummarizeSessionSparkApplicationStagesRequest,
            SummarizeSessionSparkApplicationStagesResponse>
        summarizeSessionSparkApplicationStagesTransportSettings =
            GrpcCallSettings
                .<SummarizeSessionSparkApplicationStagesRequest,
                    SummarizeSessionSparkApplicationStagesResponse>
                    newBuilder()
                .setMethodDescriptor(summarizeSessionSparkApplicationStagesMethodDescriptor)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("name", String.valueOf(request.getName()));
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getName())
                .build();
    GrpcCallSettings<
            SummarizeSessionSparkApplicationStageAttemptTasksRequest,
            SummarizeSessionSparkApplicationStageAttemptTasksResponse>
        summarizeSessionSparkApplicationStageAttemptTasksTransportSettings =
            GrpcCallSettings
                .<SummarizeSessionSparkApplicationStageAttemptTasksRequest,
                    SummarizeSessionSparkApplicationStageAttemptTasksResponse>
                    newBuilder()
                .setMethodDescriptor(
                    summarizeSessionSparkApplicationStageAttemptTasksMethodDescriptor)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("name", String.valueOf(request.getName()));
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getName())
                .build();
    GrpcCallSettings<
            SummarizeSessionSparkApplicationExecutorsRequest,
            SummarizeSessionSparkApplicationExecutorsResponse>
        summarizeSessionSparkApplicationExecutorsTransportSettings =
            GrpcCallSettings
                .<SummarizeSessionSparkApplicationExecutorsRequest,
                    SummarizeSessionSparkApplicationExecutorsResponse>
                    newBuilder()
                .setMethodDescriptor(summarizeSessionSparkApplicationExecutorsMethodDescriptor)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("name", String.valueOf(request.getName()));
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getName())
                .build();
    GrpcCallSettings<
            SearchSessionSparkApplicationNativeSqlQueriesRequest,
            SearchSessionSparkApplicationNativeSqlQueriesResponse>
        searchSessionSparkApplicationNativeSqlQueriesTransportSettings =
            GrpcCallSettings
                .<SearchSessionSparkApplicationNativeSqlQueriesRequest,
                    SearchSessionSparkApplicationNativeSqlQueriesResponse>
                    newBuilder()
                .setMethodDescriptor(searchSessionSparkApplicationNativeSqlQueriesMethodDescriptor)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("name", String.valueOf(request.getName()));
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getName())
                .build();
    GrpcCallSettings<
            AccessSessionSparkApplicationNativeSqlQueryRequest,
            AccessSessionSparkApplicationNativeSqlQueryResponse>
        accessSessionSparkApplicationNativeSqlQueryTransportSettings =
            GrpcCallSettings
                .<AccessSessionSparkApplicationNativeSqlQueryRequest,
                    AccessSessionSparkApplicationNativeSqlQueryResponse>
                    newBuilder()
                .setMethodDescriptor(accessSessionSparkApplicationNativeSqlQueryMethodDescriptor)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("name", String.valueOf(request.getName()));
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getName())
                .build();
    GrpcCallSettings<
            AccessSessionSparkApplicationNativeBuildInfoRequest,
            AccessSessionSparkApplicationNativeBuildInfoResponse>
        accessSessionSparkApplicationNativeBuildInfoTransportSettings =
            GrpcCallSettings
                .<AccessSessionSparkApplicationNativeBuildInfoRequest,
                    AccessSessionSparkApplicationNativeBuildInfoResponse>
                    newBuilder()
                .setMethodDescriptor(accessSessionSparkApplicationNativeBuildInfoMethodDescriptor)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("name", String.valueOf(request.getName()));
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getName())
                .build();
    GrpcCallSettings<SetIamPolicyRequest, Policy> setIamPolicyTransportSettings =
        GrpcCallSettings.<SetIamPolicyRequest, Policy>newBuilder()
            .setMethodDescriptor(setIamPolicyMethodDescriptor)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  builder.add("resource", String.valueOf(request.getResource()));
                  return builder.build();
                })
            .setResourceNameExtractor(request -> request.getResource())
            .build();
    GrpcCallSettings<GetIamPolicyRequest, Policy> getIamPolicyTransportSettings =
        GrpcCallSettings.<GetIamPolicyRequest, Policy>newBuilder()
            .setMethodDescriptor(getIamPolicyMethodDescriptor)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  builder.add("resource", String.valueOf(request.getResource()));
                  return builder.build();
                })
            .setResourceNameExtractor(request -> request.getResource())
            .build();
    GrpcCallSettings<TestIamPermissionsRequest, TestIamPermissionsResponse>
        testIamPermissionsTransportSettings =
            GrpcCallSettings.<TestIamPermissionsRequest, TestIamPermissionsResponse>newBuilder()
                .setMethodDescriptor(testIamPermissionsMethodDescriptor)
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
            operationsStub);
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
            operationsStub);
    this.deleteSessionCallable =
        callableFactory.createUnaryCallable(
            deleteSessionTransportSettings, settings.deleteSessionSettings(), clientContext);
    this.deleteSessionOperationCallable =
        callableFactory.createOperationCallable(
            deleteSessionTransportSettings,
            settings.deleteSessionOperationSettings(),
            clientContext,
            operationsStub);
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

  public GrpcOperationsStub getOperationsStub() {
    return operationsStub;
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

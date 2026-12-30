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

import com.google.api.gax.core.BackgroundResource;
import com.google.api.gax.core.BackgroundResourceAggregation;
import com.google.api.gax.grpc.GrpcCallSettings;
import com.google.api.gax.grpc.GrpcStubCallableFactory;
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
import com.google.iam.v1.GetIamPolicyRequest;
import com.google.iam.v1.Policy;
import com.google.iam.v1.SetIamPolicyRequest;
import com.google.iam.v1.TestIamPermissionsRequest;
import com.google.iam.v1.TestIamPermissionsResponse;
import com.google.longrunning.Operation;
import com.google.longrunning.stub.GrpcOperationsStub;
import com.google.protobuf.Empty;
import io.grpc.MethodDescriptor;
import io.grpc.protobuf.ProtoUtils;
import java.io.IOException;
import java.util.concurrent.TimeUnit;
import javax.annotation.Generated;
import org.jspecify.annotations.NullMarked;

// AUTO-GENERATED DOCUMENTATION AND CLASS.
/**
 * gRPC stub implementation for the BatchController service API.
 *
 * <p>This class is for advanced usage and reflects the underlying API directly.
 */
@NullMarked
@Generated("by gapic-generator-java")
public class GrpcBatchControllerStub extends BatchControllerStub {
  private static final MethodDescriptor<CreateBatchRequest, Operation> createBatchMethodDescriptor =
      MethodDescriptor.<CreateBatchRequest, Operation>newBuilder()
          .setType(MethodDescriptor.MethodType.UNARY)
          .setFullMethodName("google.cloud.dataproc.v1.BatchController/CreateBatch")
          .setRequestMarshaller(ProtoUtils.marshaller(CreateBatchRequest.getDefaultInstance()))
          .setResponseMarshaller(ProtoUtils.marshaller(Operation.getDefaultInstance()))
          .setSampledToLocalTracing(true)
          .build();

  private static final MethodDescriptor<GetBatchRequest, Batch> getBatchMethodDescriptor =
      MethodDescriptor.<GetBatchRequest, Batch>newBuilder()
          .setType(MethodDescriptor.MethodType.UNARY)
          .setFullMethodName("google.cloud.dataproc.v1.BatchController/GetBatch")
          .setRequestMarshaller(ProtoUtils.marshaller(GetBatchRequest.getDefaultInstance()))
          .setResponseMarshaller(ProtoUtils.marshaller(Batch.getDefaultInstance()))
          .setSampledToLocalTracing(true)
          .build();

  private static final MethodDescriptor<ListBatchesRequest, ListBatchesResponse>
      listBatchesMethodDescriptor =
          MethodDescriptor.<ListBatchesRequest, ListBatchesResponse>newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName("google.cloud.dataproc.v1.BatchController/ListBatches")
              .setRequestMarshaller(ProtoUtils.marshaller(ListBatchesRequest.getDefaultInstance()))
              .setResponseMarshaller(
                  ProtoUtils.marshaller(ListBatchesResponse.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<DeleteBatchRequest, Empty> deleteBatchMethodDescriptor =
      MethodDescriptor.<DeleteBatchRequest, Empty>newBuilder()
          .setType(MethodDescriptor.MethodType.UNARY)
          .setFullMethodName("google.cloud.dataproc.v1.BatchController/DeleteBatch")
          .setRequestMarshaller(ProtoUtils.marshaller(DeleteBatchRequest.getDefaultInstance()))
          .setResponseMarshaller(ProtoUtils.marshaller(Empty.getDefaultInstance()))
          .setSampledToLocalTracing(true)
          .build();

  private static final MethodDescriptor<
          SearchSparkApplicationsRequest, SearchSparkApplicationsResponse>
      searchSparkApplicationsMethodDescriptor =
          MethodDescriptor
              .<SearchSparkApplicationsRequest, SearchSparkApplicationsResponse>newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName("google.cloud.dataproc.v1.BatchController/SearchSparkApplications")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(SearchSparkApplicationsRequest.getDefaultInstance()))
              .setResponseMarshaller(
                  ProtoUtils.marshaller(SearchSparkApplicationsResponse.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<
          AccessSparkApplicationRequest, AccessSparkApplicationResponse>
      accessSparkApplicationMethodDescriptor =
          MethodDescriptor
              .<AccessSparkApplicationRequest, AccessSparkApplicationResponse>newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName("google.cloud.dataproc.v1.BatchController/AccessSparkApplication")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(AccessSparkApplicationRequest.getDefaultInstance()))
              .setResponseMarshaller(
                  ProtoUtils.marshaller(AccessSparkApplicationResponse.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<
          SearchSparkApplicationJobsRequest, SearchSparkApplicationJobsResponse>
      searchSparkApplicationJobsMethodDescriptor =
          MethodDescriptor
              .<SearchSparkApplicationJobsRequest, SearchSparkApplicationJobsResponse>newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(
                  "google.cloud.dataproc.v1.BatchController/SearchSparkApplicationJobs")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(SearchSparkApplicationJobsRequest.getDefaultInstance()))
              .setResponseMarshaller(
                  ProtoUtils.marshaller(SearchSparkApplicationJobsResponse.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<
          AccessSparkApplicationJobRequest, AccessSparkApplicationJobResponse>
      accessSparkApplicationJobMethodDescriptor =
          MethodDescriptor
              .<AccessSparkApplicationJobRequest, AccessSparkApplicationJobResponse>newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(
                  "google.cloud.dataproc.v1.BatchController/AccessSparkApplicationJob")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(AccessSparkApplicationJobRequest.getDefaultInstance()))
              .setResponseMarshaller(
                  ProtoUtils.marshaller(AccessSparkApplicationJobResponse.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<
          SearchSparkApplicationStagesRequest, SearchSparkApplicationStagesResponse>
      searchSparkApplicationStagesMethodDescriptor =
          MethodDescriptor
              .<SearchSparkApplicationStagesRequest, SearchSparkApplicationStagesResponse>
                  newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(
                  "google.cloud.dataproc.v1.BatchController/SearchSparkApplicationStages")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(SearchSparkApplicationStagesRequest.getDefaultInstance()))
              .setResponseMarshaller(
                  ProtoUtils.marshaller(SearchSparkApplicationStagesResponse.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<
          SearchSparkApplicationStageAttemptsRequest, SearchSparkApplicationStageAttemptsResponse>
      searchSparkApplicationStageAttemptsMethodDescriptor =
          MethodDescriptor
              .<SearchSparkApplicationStageAttemptsRequest,
                  SearchSparkApplicationStageAttemptsResponse>
                  newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(
                  "google.cloud.dataproc.v1.BatchController/SearchSparkApplicationStageAttempts")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(
                      SearchSparkApplicationStageAttemptsRequest.getDefaultInstance()))
              .setResponseMarshaller(
                  ProtoUtils.marshaller(
                      SearchSparkApplicationStageAttemptsResponse.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<
          AccessSparkApplicationStageAttemptRequest, AccessSparkApplicationStageAttemptResponse>
      accessSparkApplicationStageAttemptMethodDescriptor =
          MethodDescriptor
              .<AccessSparkApplicationStageAttemptRequest,
                  AccessSparkApplicationStageAttemptResponse>
                  newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(
                  "google.cloud.dataproc.v1.BatchController/AccessSparkApplicationStageAttempt")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(
                      AccessSparkApplicationStageAttemptRequest.getDefaultInstance()))
              .setResponseMarshaller(
                  ProtoUtils.marshaller(
                      AccessSparkApplicationStageAttemptResponse.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<
          SearchSparkApplicationStageAttemptTasksRequest,
          SearchSparkApplicationStageAttemptTasksResponse>
      searchSparkApplicationStageAttemptTasksMethodDescriptor =
          MethodDescriptor
              .<SearchSparkApplicationStageAttemptTasksRequest,
                  SearchSparkApplicationStageAttemptTasksResponse>
                  newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(
                  "google.cloud.dataproc.v1.BatchController/SearchSparkApplicationStageAttemptTasks")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(
                      SearchSparkApplicationStageAttemptTasksRequest.getDefaultInstance()))
              .setResponseMarshaller(
                  ProtoUtils.marshaller(
                      SearchSparkApplicationStageAttemptTasksResponse.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<
          SearchSparkApplicationExecutorsRequest, SearchSparkApplicationExecutorsResponse>
      searchSparkApplicationExecutorsMethodDescriptor =
          MethodDescriptor
              .<SearchSparkApplicationExecutorsRequest, SearchSparkApplicationExecutorsResponse>
                  newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(
                  "google.cloud.dataproc.v1.BatchController/SearchSparkApplicationExecutors")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(
                      SearchSparkApplicationExecutorsRequest.getDefaultInstance()))
              .setResponseMarshaller(
                  ProtoUtils.marshaller(
                      SearchSparkApplicationExecutorsResponse.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<
          SearchSparkApplicationExecutorStageSummaryRequest,
          SearchSparkApplicationExecutorStageSummaryResponse>
      searchSparkApplicationExecutorStageSummaryMethodDescriptor =
          MethodDescriptor
              .<SearchSparkApplicationExecutorStageSummaryRequest,
                  SearchSparkApplicationExecutorStageSummaryResponse>
                  newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(
                  "google.cloud.dataproc.v1.BatchController/SearchSparkApplicationExecutorStageSummary")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(
                      SearchSparkApplicationExecutorStageSummaryRequest.getDefaultInstance()))
              .setResponseMarshaller(
                  ProtoUtils.marshaller(
                      SearchSparkApplicationExecutorStageSummaryResponse.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<
          SearchSparkApplicationSqlQueriesRequest, SearchSparkApplicationSqlQueriesResponse>
      searchSparkApplicationSqlQueriesMethodDescriptor =
          MethodDescriptor
              .<SearchSparkApplicationSqlQueriesRequest, SearchSparkApplicationSqlQueriesResponse>
                  newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(
                  "google.cloud.dataproc.v1.BatchController/SearchSparkApplicationSqlQueries")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(
                      SearchSparkApplicationSqlQueriesRequest.getDefaultInstance()))
              .setResponseMarshaller(
                  ProtoUtils.marshaller(
                      SearchSparkApplicationSqlQueriesResponse.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<
          AccessSparkApplicationSqlQueryRequest, AccessSparkApplicationSqlQueryResponse>
      accessSparkApplicationSqlQueryMethodDescriptor =
          MethodDescriptor
              .<AccessSparkApplicationSqlQueryRequest, AccessSparkApplicationSqlQueryResponse>
                  newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(
                  "google.cloud.dataproc.v1.BatchController/AccessSparkApplicationSqlQuery")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(AccessSparkApplicationSqlQueryRequest.getDefaultInstance()))
              .setResponseMarshaller(
                  ProtoUtils.marshaller(
                      AccessSparkApplicationSqlQueryResponse.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<
          AccessSparkApplicationSqlSparkPlanGraphRequest,
          AccessSparkApplicationSqlSparkPlanGraphResponse>
      accessSparkApplicationSqlSparkPlanGraphMethodDescriptor =
          MethodDescriptor
              .<AccessSparkApplicationSqlSparkPlanGraphRequest,
                  AccessSparkApplicationSqlSparkPlanGraphResponse>
                  newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(
                  "google.cloud.dataproc.v1.BatchController/AccessSparkApplicationSqlSparkPlanGraph")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(
                      AccessSparkApplicationSqlSparkPlanGraphRequest.getDefaultInstance()))
              .setResponseMarshaller(
                  ProtoUtils.marshaller(
                      AccessSparkApplicationSqlSparkPlanGraphResponse.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<
          AccessSparkApplicationStageRddOperationGraphRequest,
          AccessSparkApplicationStageRddOperationGraphResponse>
      accessSparkApplicationStageRddOperationGraphMethodDescriptor =
          MethodDescriptor
              .<AccessSparkApplicationStageRddOperationGraphRequest,
                  AccessSparkApplicationStageRddOperationGraphResponse>
                  newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(
                  "google.cloud.dataproc.v1.BatchController/AccessSparkApplicationStageRddOperationGraph")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(
                      AccessSparkApplicationStageRddOperationGraphRequest.getDefaultInstance()))
              .setResponseMarshaller(
                  ProtoUtils.marshaller(
                      AccessSparkApplicationStageRddOperationGraphResponse.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<
          AccessSparkApplicationEnvironmentInfoRequest,
          AccessSparkApplicationEnvironmentInfoResponse>
      accessSparkApplicationEnvironmentInfoMethodDescriptor =
          MethodDescriptor
              .<AccessSparkApplicationEnvironmentInfoRequest,
                  AccessSparkApplicationEnvironmentInfoResponse>
                  newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(
                  "google.cloud.dataproc.v1.BatchController/AccessSparkApplicationEnvironmentInfo")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(
                      AccessSparkApplicationEnvironmentInfoRequest.getDefaultInstance()))
              .setResponseMarshaller(
                  ProtoUtils.marshaller(
                      AccessSparkApplicationEnvironmentInfoResponse.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<
          SummarizeSparkApplicationJobsRequest, SummarizeSparkApplicationJobsResponse>
      summarizeSparkApplicationJobsMethodDescriptor =
          MethodDescriptor
              .<SummarizeSparkApplicationJobsRequest, SummarizeSparkApplicationJobsResponse>
                  newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(
                  "google.cloud.dataproc.v1.BatchController/SummarizeSparkApplicationJobs")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(SummarizeSparkApplicationJobsRequest.getDefaultInstance()))
              .setResponseMarshaller(
                  ProtoUtils.marshaller(SummarizeSparkApplicationJobsResponse.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<
          SummarizeSparkApplicationStagesRequest, SummarizeSparkApplicationStagesResponse>
      summarizeSparkApplicationStagesMethodDescriptor =
          MethodDescriptor
              .<SummarizeSparkApplicationStagesRequest, SummarizeSparkApplicationStagesResponse>
                  newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(
                  "google.cloud.dataproc.v1.BatchController/SummarizeSparkApplicationStages")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(
                      SummarizeSparkApplicationStagesRequest.getDefaultInstance()))
              .setResponseMarshaller(
                  ProtoUtils.marshaller(
                      SummarizeSparkApplicationStagesResponse.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<
          SummarizeSparkApplicationStageAttemptTasksRequest,
          SummarizeSparkApplicationStageAttemptTasksResponse>
      summarizeSparkApplicationStageAttemptTasksMethodDescriptor =
          MethodDescriptor
              .<SummarizeSparkApplicationStageAttemptTasksRequest,
                  SummarizeSparkApplicationStageAttemptTasksResponse>
                  newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(
                  "google.cloud.dataproc.v1.BatchController/SummarizeSparkApplicationStageAttemptTasks")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(
                      SummarizeSparkApplicationStageAttemptTasksRequest.getDefaultInstance()))
              .setResponseMarshaller(
                  ProtoUtils.marshaller(
                      SummarizeSparkApplicationStageAttemptTasksResponse.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<
          SummarizeSparkApplicationExecutorsRequest, SummarizeSparkApplicationExecutorsResponse>
      summarizeSparkApplicationExecutorsMethodDescriptor =
          MethodDescriptor
              .<SummarizeSparkApplicationExecutorsRequest,
                  SummarizeSparkApplicationExecutorsResponse>
                  newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(
                  "google.cloud.dataproc.v1.BatchController/SummarizeSparkApplicationExecutors")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(
                      SummarizeSparkApplicationExecutorsRequest.getDefaultInstance()))
              .setResponseMarshaller(
                  ProtoUtils.marshaller(
                      SummarizeSparkApplicationExecutorsResponse.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<
          SearchSparkApplicationNativeSqlQueriesRequest,
          SearchSparkApplicationNativeSqlQueriesResponse>
      searchSparkApplicationNativeSqlQueriesMethodDescriptor =
          MethodDescriptor
              .<SearchSparkApplicationNativeSqlQueriesRequest,
                  SearchSparkApplicationNativeSqlQueriesResponse>
                  newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(
                  "google.cloud.dataproc.v1.BatchController/SearchSparkApplicationNativeSqlQueries")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(
                      SearchSparkApplicationNativeSqlQueriesRequest.getDefaultInstance()))
              .setResponseMarshaller(
                  ProtoUtils.marshaller(
                      SearchSparkApplicationNativeSqlQueriesResponse.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<
          AccessSparkApplicationNativeSqlQueryRequest, AccessSparkApplicationNativeSqlQueryResponse>
      accessSparkApplicationNativeSqlQueryMethodDescriptor =
          MethodDescriptor
              .<AccessSparkApplicationNativeSqlQueryRequest,
                  AccessSparkApplicationNativeSqlQueryResponse>
                  newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(
                  "google.cloud.dataproc.v1.BatchController/AccessSparkApplicationNativeSqlQuery")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(
                      AccessSparkApplicationNativeSqlQueryRequest.getDefaultInstance()))
              .setResponseMarshaller(
                  ProtoUtils.marshaller(
                      AccessSparkApplicationNativeSqlQueryResponse.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<
          AccessSparkApplicationNativeBuildInfoRequest,
          AccessSparkApplicationNativeBuildInfoResponse>
      accessSparkApplicationNativeBuildInfoMethodDescriptor =
          MethodDescriptor
              .<AccessSparkApplicationNativeBuildInfoRequest,
                  AccessSparkApplicationNativeBuildInfoResponse>
                  newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(
                  "google.cloud.dataproc.v1.BatchController/AccessSparkApplicationNativeBuildInfo")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(
                      AccessSparkApplicationNativeBuildInfoRequest.getDefaultInstance()))
              .setResponseMarshaller(
                  ProtoUtils.marshaller(
                      AccessSparkApplicationNativeBuildInfoResponse.getDefaultInstance()))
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
  private final GrpcOperationsStub operationsStub;
  private final GrpcStubCallableFactory callableFactory;

  public static final GrpcBatchControllerStub create(BatchControllerStubSettings settings)
      throws IOException {
    return new GrpcBatchControllerStub(settings, ClientContext.create(settings));
  }

  public static final GrpcBatchControllerStub create(ClientContext clientContext)
      throws IOException {
    return new GrpcBatchControllerStub(
        BatchControllerStubSettings.newBuilder().build(), clientContext);
  }

  public static final GrpcBatchControllerStub create(
      ClientContext clientContext, GrpcStubCallableFactory callableFactory) throws IOException {
    return new GrpcBatchControllerStub(
        BatchControllerStubSettings.newBuilder().build(), clientContext, callableFactory);
  }

  /**
   * Constructs an instance of GrpcBatchControllerStub, using the given settings. This is protected
   * so that it is easy to make a subclass, but otherwise, the static factory methods should be
   * preferred.
   */
  protected GrpcBatchControllerStub(
      BatchControllerStubSettings settings, ClientContext clientContext) throws IOException {
    this(settings, clientContext, new GrpcBatchControllerCallableFactory());
  }

  /**
   * Constructs an instance of GrpcBatchControllerStub, using the given settings. This is protected
   * so that it is easy to make a subclass, but otherwise, the static factory methods should be
   * preferred.
   */
  protected GrpcBatchControllerStub(
      BatchControllerStubSettings settings,
      ClientContext clientContext,
      GrpcStubCallableFactory callableFactory)
      throws IOException {
    this.callableFactory = callableFactory;
    this.operationsStub = GrpcOperationsStub.create(clientContext, callableFactory);

    GrpcCallSettings<CreateBatchRequest, Operation> createBatchTransportSettings =
        GrpcCallSettings.<CreateBatchRequest, Operation>newBuilder()
            .setMethodDescriptor(createBatchMethodDescriptor)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  builder.add("parent", String.valueOf(request.getParent()));
                  return builder.build();
                })
            .setResourceNameExtractor(request -> request.getParent())
            .build();
    GrpcCallSettings<GetBatchRequest, Batch> getBatchTransportSettings =
        GrpcCallSettings.<GetBatchRequest, Batch>newBuilder()
            .setMethodDescriptor(getBatchMethodDescriptor)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  builder.add("name", String.valueOf(request.getName()));
                  return builder.build();
                })
            .setResourceNameExtractor(request -> request.getName())
            .build();
    GrpcCallSettings<ListBatchesRequest, ListBatchesResponse> listBatchesTransportSettings =
        GrpcCallSettings.<ListBatchesRequest, ListBatchesResponse>newBuilder()
            .setMethodDescriptor(listBatchesMethodDescriptor)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  builder.add("parent", String.valueOf(request.getParent()));
                  return builder.build();
                })
            .setResourceNameExtractor(request -> request.getParent())
            .build();
    GrpcCallSettings<DeleteBatchRequest, Empty> deleteBatchTransportSettings =
        GrpcCallSettings.<DeleteBatchRequest, Empty>newBuilder()
            .setMethodDescriptor(deleteBatchMethodDescriptor)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  builder.add("name", String.valueOf(request.getName()));
                  return builder.build();
                })
            .setResourceNameExtractor(request -> request.getName())
            .build();
    GrpcCallSettings<SearchSparkApplicationsRequest, SearchSparkApplicationsResponse>
        searchSparkApplicationsTransportSettings =
            GrpcCallSettings
                .<SearchSparkApplicationsRequest, SearchSparkApplicationsResponse>newBuilder()
                .setMethodDescriptor(searchSparkApplicationsMethodDescriptor)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("parent", String.valueOf(request.getParent()));
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getParent())
                .build();
    GrpcCallSettings<AccessSparkApplicationRequest, AccessSparkApplicationResponse>
        accessSparkApplicationTransportSettings =
            GrpcCallSettings
                .<AccessSparkApplicationRequest, AccessSparkApplicationResponse>newBuilder()
                .setMethodDescriptor(accessSparkApplicationMethodDescriptor)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("name", String.valueOf(request.getName()));
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getName())
                .build();
    GrpcCallSettings<SearchSparkApplicationJobsRequest, SearchSparkApplicationJobsResponse>
        searchSparkApplicationJobsTransportSettings =
            GrpcCallSettings
                .<SearchSparkApplicationJobsRequest, SearchSparkApplicationJobsResponse>newBuilder()
                .setMethodDescriptor(searchSparkApplicationJobsMethodDescriptor)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("name", String.valueOf(request.getName()));
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getName())
                .build();
    GrpcCallSettings<AccessSparkApplicationJobRequest, AccessSparkApplicationJobResponse>
        accessSparkApplicationJobTransportSettings =
            GrpcCallSettings
                .<AccessSparkApplicationJobRequest, AccessSparkApplicationJobResponse>newBuilder()
                .setMethodDescriptor(accessSparkApplicationJobMethodDescriptor)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("name", String.valueOf(request.getName()));
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getName())
                .build();
    GrpcCallSettings<SearchSparkApplicationStagesRequest, SearchSparkApplicationStagesResponse>
        searchSparkApplicationStagesTransportSettings =
            GrpcCallSettings
                .<SearchSparkApplicationStagesRequest, SearchSparkApplicationStagesResponse>
                    newBuilder()
                .setMethodDescriptor(searchSparkApplicationStagesMethodDescriptor)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("name", String.valueOf(request.getName()));
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getName())
                .build();
    GrpcCallSettings<
            SearchSparkApplicationStageAttemptsRequest, SearchSparkApplicationStageAttemptsResponse>
        searchSparkApplicationStageAttemptsTransportSettings =
            GrpcCallSettings
                .<SearchSparkApplicationStageAttemptsRequest,
                    SearchSparkApplicationStageAttemptsResponse>
                    newBuilder()
                .setMethodDescriptor(searchSparkApplicationStageAttemptsMethodDescriptor)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("name", String.valueOf(request.getName()));
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getName())
                .build();
    GrpcCallSettings<
            AccessSparkApplicationStageAttemptRequest, AccessSparkApplicationStageAttemptResponse>
        accessSparkApplicationStageAttemptTransportSettings =
            GrpcCallSettings
                .<AccessSparkApplicationStageAttemptRequest,
                    AccessSparkApplicationStageAttemptResponse>
                    newBuilder()
                .setMethodDescriptor(accessSparkApplicationStageAttemptMethodDescriptor)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("name", String.valueOf(request.getName()));
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getName())
                .build();
    GrpcCallSettings<
            SearchSparkApplicationStageAttemptTasksRequest,
            SearchSparkApplicationStageAttemptTasksResponse>
        searchSparkApplicationStageAttemptTasksTransportSettings =
            GrpcCallSettings
                .<SearchSparkApplicationStageAttemptTasksRequest,
                    SearchSparkApplicationStageAttemptTasksResponse>
                    newBuilder()
                .setMethodDescriptor(searchSparkApplicationStageAttemptTasksMethodDescriptor)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("name", String.valueOf(request.getName()));
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getName())
                .build();
    GrpcCallSettings<
            SearchSparkApplicationExecutorsRequest, SearchSparkApplicationExecutorsResponse>
        searchSparkApplicationExecutorsTransportSettings =
            GrpcCallSettings
                .<SearchSparkApplicationExecutorsRequest, SearchSparkApplicationExecutorsResponse>
                    newBuilder()
                .setMethodDescriptor(searchSparkApplicationExecutorsMethodDescriptor)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("name", String.valueOf(request.getName()));
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getName())
                .build();
    GrpcCallSettings<
            SearchSparkApplicationExecutorStageSummaryRequest,
            SearchSparkApplicationExecutorStageSummaryResponse>
        searchSparkApplicationExecutorStageSummaryTransportSettings =
            GrpcCallSettings
                .<SearchSparkApplicationExecutorStageSummaryRequest,
                    SearchSparkApplicationExecutorStageSummaryResponse>
                    newBuilder()
                .setMethodDescriptor(searchSparkApplicationExecutorStageSummaryMethodDescriptor)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("name", String.valueOf(request.getName()));
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getName())
                .build();
    GrpcCallSettings<
            SearchSparkApplicationSqlQueriesRequest, SearchSparkApplicationSqlQueriesResponse>
        searchSparkApplicationSqlQueriesTransportSettings =
            GrpcCallSettings
                .<SearchSparkApplicationSqlQueriesRequest, SearchSparkApplicationSqlQueriesResponse>
                    newBuilder()
                .setMethodDescriptor(searchSparkApplicationSqlQueriesMethodDescriptor)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("name", String.valueOf(request.getName()));
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getName())
                .build();
    GrpcCallSettings<AccessSparkApplicationSqlQueryRequest, AccessSparkApplicationSqlQueryResponse>
        accessSparkApplicationSqlQueryTransportSettings =
            GrpcCallSettings
                .<AccessSparkApplicationSqlQueryRequest, AccessSparkApplicationSqlQueryResponse>
                    newBuilder()
                .setMethodDescriptor(accessSparkApplicationSqlQueryMethodDescriptor)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("name", String.valueOf(request.getName()));
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getName())
                .build();
    GrpcCallSettings<
            AccessSparkApplicationSqlSparkPlanGraphRequest,
            AccessSparkApplicationSqlSparkPlanGraphResponse>
        accessSparkApplicationSqlSparkPlanGraphTransportSettings =
            GrpcCallSettings
                .<AccessSparkApplicationSqlSparkPlanGraphRequest,
                    AccessSparkApplicationSqlSparkPlanGraphResponse>
                    newBuilder()
                .setMethodDescriptor(accessSparkApplicationSqlSparkPlanGraphMethodDescriptor)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("name", String.valueOf(request.getName()));
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getName())
                .build();
    GrpcCallSettings<
            AccessSparkApplicationStageRddOperationGraphRequest,
            AccessSparkApplicationStageRddOperationGraphResponse>
        accessSparkApplicationStageRddOperationGraphTransportSettings =
            GrpcCallSettings
                .<AccessSparkApplicationStageRddOperationGraphRequest,
                    AccessSparkApplicationStageRddOperationGraphResponse>
                    newBuilder()
                .setMethodDescriptor(accessSparkApplicationStageRddOperationGraphMethodDescriptor)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("name", String.valueOf(request.getName()));
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getName())
                .build();
    GrpcCallSettings<
            AccessSparkApplicationEnvironmentInfoRequest,
            AccessSparkApplicationEnvironmentInfoResponse>
        accessSparkApplicationEnvironmentInfoTransportSettings =
            GrpcCallSettings
                .<AccessSparkApplicationEnvironmentInfoRequest,
                    AccessSparkApplicationEnvironmentInfoResponse>
                    newBuilder()
                .setMethodDescriptor(accessSparkApplicationEnvironmentInfoMethodDescriptor)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("name", String.valueOf(request.getName()));
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getName())
                .build();
    GrpcCallSettings<SummarizeSparkApplicationJobsRequest, SummarizeSparkApplicationJobsResponse>
        summarizeSparkApplicationJobsTransportSettings =
            GrpcCallSettings
                .<SummarizeSparkApplicationJobsRequest, SummarizeSparkApplicationJobsResponse>
                    newBuilder()
                .setMethodDescriptor(summarizeSparkApplicationJobsMethodDescriptor)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("name", String.valueOf(request.getName()));
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getName())
                .build();
    GrpcCallSettings<
            SummarizeSparkApplicationStagesRequest, SummarizeSparkApplicationStagesResponse>
        summarizeSparkApplicationStagesTransportSettings =
            GrpcCallSettings
                .<SummarizeSparkApplicationStagesRequest, SummarizeSparkApplicationStagesResponse>
                    newBuilder()
                .setMethodDescriptor(summarizeSparkApplicationStagesMethodDescriptor)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("name", String.valueOf(request.getName()));
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getName())
                .build();
    GrpcCallSettings<
            SummarizeSparkApplicationStageAttemptTasksRequest,
            SummarizeSparkApplicationStageAttemptTasksResponse>
        summarizeSparkApplicationStageAttemptTasksTransportSettings =
            GrpcCallSettings
                .<SummarizeSparkApplicationStageAttemptTasksRequest,
                    SummarizeSparkApplicationStageAttemptTasksResponse>
                    newBuilder()
                .setMethodDescriptor(summarizeSparkApplicationStageAttemptTasksMethodDescriptor)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("name", String.valueOf(request.getName()));
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getName())
                .build();
    GrpcCallSettings<
            SummarizeSparkApplicationExecutorsRequest, SummarizeSparkApplicationExecutorsResponse>
        summarizeSparkApplicationExecutorsTransportSettings =
            GrpcCallSettings
                .<SummarizeSparkApplicationExecutorsRequest,
                    SummarizeSparkApplicationExecutorsResponse>
                    newBuilder()
                .setMethodDescriptor(summarizeSparkApplicationExecutorsMethodDescriptor)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("name", String.valueOf(request.getName()));
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getName())
                .build();
    GrpcCallSettings<
            SearchSparkApplicationNativeSqlQueriesRequest,
            SearchSparkApplicationNativeSqlQueriesResponse>
        searchSparkApplicationNativeSqlQueriesTransportSettings =
            GrpcCallSettings
                .<SearchSparkApplicationNativeSqlQueriesRequest,
                    SearchSparkApplicationNativeSqlQueriesResponse>
                    newBuilder()
                .setMethodDescriptor(searchSparkApplicationNativeSqlQueriesMethodDescriptor)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("name", String.valueOf(request.getName()));
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getName())
                .build();
    GrpcCallSettings<
            AccessSparkApplicationNativeSqlQueryRequest,
            AccessSparkApplicationNativeSqlQueryResponse>
        accessSparkApplicationNativeSqlQueryTransportSettings =
            GrpcCallSettings
                .<AccessSparkApplicationNativeSqlQueryRequest,
                    AccessSparkApplicationNativeSqlQueryResponse>
                    newBuilder()
                .setMethodDescriptor(accessSparkApplicationNativeSqlQueryMethodDescriptor)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("name", String.valueOf(request.getName()));
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getName())
                .build();
    GrpcCallSettings<
            AccessSparkApplicationNativeBuildInfoRequest,
            AccessSparkApplicationNativeBuildInfoResponse>
        accessSparkApplicationNativeBuildInfoTransportSettings =
            GrpcCallSettings
                .<AccessSparkApplicationNativeBuildInfoRequest,
                    AccessSparkApplicationNativeBuildInfoResponse>
                    newBuilder()
                .setMethodDescriptor(accessSparkApplicationNativeBuildInfoMethodDescriptor)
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

    this.createBatchCallable =
        callableFactory.createUnaryCallable(
            createBatchTransportSettings, settings.createBatchSettings(), clientContext);
    this.createBatchOperationCallable =
        callableFactory.createOperationCallable(
            createBatchTransportSettings,
            settings.createBatchOperationSettings(),
            clientContext,
            operationsStub);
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

  public GrpcOperationsStub getOperationsStub() {
    return operationsStub;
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

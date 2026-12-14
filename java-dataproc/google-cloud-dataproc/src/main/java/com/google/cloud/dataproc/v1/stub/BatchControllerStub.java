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
import com.google.api.gax.rpc.OperationCallable;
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
import com.google.longrunning.stub.OperationsStub;
import com.google.protobuf.Empty;
import javax.annotation.Generated;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

// AUTO-GENERATED DOCUMENTATION AND CLASS.
/**
 * Base stub class for the BatchController service API.
 *
 * <p>This class is for advanced usage and reflects the underlying API directly.
 */
@NullMarked
@Generated("by gapic-generator-java")
public abstract class BatchControllerStub implements BackgroundResource {

  public @Nullable OperationsStub getOperationsStub() {
    return null;
  }

  public com.google.api.gax.httpjson.longrunning.stub.@Nullable OperationsStub
      getHttpJsonOperationsStub() {
    return null;
  }

  public OperationCallable<CreateBatchRequest, Batch, BatchOperationMetadata>
      createBatchOperationCallable() {
    throw new UnsupportedOperationException("Not implemented: createBatchOperationCallable()");
  }

  public UnaryCallable<CreateBatchRequest, Operation> createBatchCallable() {
    throw new UnsupportedOperationException("Not implemented: createBatchCallable()");
  }

  public UnaryCallable<GetBatchRequest, Batch> getBatchCallable() {
    throw new UnsupportedOperationException("Not implemented: getBatchCallable()");
  }

  public UnaryCallable<ListBatchesRequest, ListBatchesPagedResponse> listBatchesPagedCallable() {
    throw new UnsupportedOperationException("Not implemented: listBatchesPagedCallable()");
  }

  public UnaryCallable<ListBatchesRequest, ListBatchesResponse> listBatchesCallable() {
    throw new UnsupportedOperationException("Not implemented: listBatchesCallable()");
  }

  public UnaryCallable<DeleteBatchRequest, Empty> deleteBatchCallable() {
    throw new UnsupportedOperationException("Not implemented: deleteBatchCallable()");
  }

  public UnaryCallable<SearchSparkApplicationsRequest, SearchSparkApplicationsPagedResponse>
      searchSparkApplicationsPagedCallable() {
    throw new UnsupportedOperationException(
        "Not implemented: searchSparkApplicationsPagedCallable()");
  }

  public UnaryCallable<SearchSparkApplicationsRequest, SearchSparkApplicationsResponse>
      searchSparkApplicationsCallable() {
    throw new UnsupportedOperationException("Not implemented: searchSparkApplicationsCallable()");
  }

  public UnaryCallable<AccessSparkApplicationRequest, AccessSparkApplicationResponse>
      accessSparkApplicationCallable() {
    throw new UnsupportedOperationException("Not implemented: accessSparkApplicationCallable()");
  }

  public UnaryCallable<SearchSparkApplicationJobsRequest, SearchSparkApplicationJobsPagedResponse>
      searchSparkApplicationJobsPagedCallable() {
    throw new UnsupportedOperationException(
        "Not implemented: searchSparkApplicationJobsPagedCallable()");
  }

  public UnaryCallable<SearchSparkApplicationJobsRequest, SearchSparkApplicationJobsResponse>
      searchSparkApplicationJobsCallable() {
    throw new UnsupportedOperationException(
        "Not implemented: searchSparkApplicationJobsCallable()");
  }

  public UnaryCallable<AccessSparkApplicationJobRequest, AccessSparkApplicationJobResponse>
      accessSparkApplicationJobCallable() {
    throw new UnsupportedOperationException("Not implemented: accessSparkApplicationJobCallable()");
  }

  public UnaryCallable<
          SearchSparkApplicationStagesRequest, SearchSparkApplicationStagesPagedResponse>
      searchSparkApplicationStagesPagedCallable() {
    throw new UnsupportedOperationException(
        "Not implemented: searchSparkApplicationStagesPagedCallable()");
  }

  public UnaryCallable<SearchSparkApplicationStagesRequest, SearchSparkApplicationStagesResponse>
      searchSparkApplicationStagesCallable() {
    throw new UnsupportedOperationException(
        "Not implemented: searchSparkApplicationStagesCallable()");
  }

  public UnaryCallable<
          SearchSparkApplicationStageAttemptsRequest,
          SearchSparkApplicationStageAttemptsPagedResponse>
      searchSparkApplicationStageAttemptsPagedCallable() {
    throw new UnsupportedOperationException(
        "Not implemented: searchSparkApplicationStageAttemptsPagedCallable()");
  }

  public UnaryCallable<
          SearchSparkApplicationStageAttemptsRequest, SearchSparkApplicationStageAttemptsResponse>
      searchSparkApplicationStageAttemptsCallable() {
    throw new UnsupportedOperationException(
        "Not implemented: searchSparkApplicationStageAttemptsCallable()");
  }

  public UnaryCallable<
          AccessSparkApplicationStageAttemptRequest, AccessSparkApplicationStageAttemptResponse>
      accessSparkApplicationStageAttemptCallable() {
    throw new UnsupportedOperationException(
        "Not implemented: accessSparkApplicationStageAttemptCallable()");
  }

  public UnaryCallable<
          SearchSparkApplicationStageAttemptTasksRequest,
          SearchSparkApplicationStageAttemptTasksPagedResponse>
      searchSparkApplicationStageAttemptTasksPagedCallable() {
    throw new UnsupportedOperationException(
        "Not implemented: searchSparkApplicationStageAttemptTasksPagedCallable()");
  }

  public UnaryCallable<
          SearchSparkApplicationStageAttemptTasksRequest,
          SearchSparkApplicationStageAttemptTasksResponse>
      searchSparkApplicationStageAttemptTasksCallable() {
    throw new UnsupportedOperationException(
        "Not implemented: searchSparkApplicationStageAttemptTasksCallable()");
  }

  public UnaryCallable<
          SearchSparkApplicationExecutorsRequest, SearchSparkApplicationExecutorsPagedResponse>
      searchSparkApplicationExecutorsPagedCallable() {
    throw new UnsupportedOperationException(
        "Not implemented: searchSparkApplicationExecutorsPagedCallable()");
  }

  public UnaryCallable<
          SearchSparkApplicationExecutorsRequest, SearchSparkApplicationExecutorsResponse>
      searchSparkApplicationExecutorsCallable() {
    throw new UnsupportedOperationException(
        "Not implemented: searchSparkApplicationExecutorsCallable()");
  }

  public UnaryCallable<
          SearchSparkApplicationExecutorStageSummaryRequest,
          SearchSparkApplicationExecutorStageSummaryPagedResponse>
      searchSparkApplicationExecutorStageSummaryPagedCallable() {
    throw new UnsupportedOperationException(
        "Not implemented: searchSparkApplicationExecutorStageSummaryPagedCallable()");
  }

  public UnaryCallable<
          SearchSparkApplicationExecutorStageSummaryRequest,
          SearchSparkApplicationExecutorStageSummaryResponse>
      searchSparkApplicationExecutorStageSummaryCallable() {
    throw new UnsupportedOperationException(
        "Not implemented: searchSparkApplicationExecutorStageSummaryCallable()");
  }

  public UnaryCallable<
          SearchSparkApplicationSqlQueriesRequest, SearchSparkApplicationSqlQueriesPagedResponse>
      searchSparkApplicationSqlQueriesPagedCallable() {
    throw new UnsupportedOperationException(
        "Not implemented: searchSparkApplicationSqlQueriesPagedCallable()");
  }

  public UnaryCallable<
          SearchSparkApplicationSqlQueriesRequest, SearchSparkApplicationSqlQueriesResponse>
      searchSparkApplicationSqlQueriesCallable() {
    throw new UnsupportedOperationException(
        "Not implemented: searchSparkApplicationSqlQueriesCallable()");
  }

  public UnaryCallable<
          AccessSparkApplicationSqlQueryRequest, AccessSparkApplicationSqlQueryResponse>
      accessSparkApplicationSqlQueryCallable() {
    throw new UnsupportedOperationException(
        "Not implemented: accessSparkApplicationSqlQueryCallable()");
  }

  public UnaryCallable<
          AccessSparkApplicationSqlSparkPlanGraphRequest,
          AccessSparkApplicationSqlSparkPlanGraphResponse>
      accessSparkApplicationSqlSparkPlanGraphCallable() {
    throw new UnsupportedOperationException(
        "Not implemented: accessSparkApplicationSqlSparkPlanGraphCallable()");
  }

  public UnaryCallable<
          AccessSparkApplicationStageRddOperationGraphRequest,
          AccessSparkApplicationStageRddOperationGraphResponse>
      accessSparkApplicationStageRddOperationGraphCallable() {
    throw new UnsupportedOperationException(
        "Not implemented: accessSparkApplicationStageRddOperationGraphCallable()");
  }

  public UnaryCallable<
          AccessSparkApplicationEnvironmentInfoRequest,
          AccessSparkApplicationEnvironmentInfoResponse>
      accessSparkApplicationEnvironmentInfoCallable() {
    throw new UnsupportedOperationException(
        "Not implemented: accessSparkApplicationEnvironmentInfoCallable()");
  }

  public UnaryCallable<SummarizeSparkApplicationJobsRequest, SummarizeSparkApplicationJobsResponse>
      summarizeSparkApplicationJobsCallable() {
    throw new UnsupportedOperationException(
        "Not implemented: summarizeSparkApplicationJobsCallable()");
  }

  public UnaryCallable<
          SummarizeSparkApplicationStagesRequest, SummarizeSparkApplicationStagesResponse>
      summarizeSparkApplicationStagesCallable() {
    throw new UnsupportedOperationException(
        "Not implemented: summarizeSparkApplicationStagesCallable()");
  }

  public UnaryCallable<
          SummarizeSparkApplicationStageAttemptTasksRequest,
          SummarizeSparkApplicationStageAttemptTasksResponse>
      summarizeSparkApplicationStageAttemptTasksCallable() {
    throw new UnsupportedOperationException(
        "Not implemented: summarizeSparkApplicationStageAttemptTasksCallable()");
  }

  public UnaryCallable<
          SummarizeSparkApplicationExecutorsRequest, SummarizeSparkApplicationExecutorsResponse>
      summarizeSparkApplicationExecutorsCallable() {
    throw new UnsupportedOperationException(
        "Not implemented: summarizeSparkApplicationExecutorsCallable()");
  }

  public UnaryCallable<
          SearchSparkApplicationNativeSqlQueriesRequest,
          SearchSparkApplicationNativeSqlQueriesPagedResponse>
      searchSparkApplicationNativeSqlQueriesPagedCallable() {
    throw new UnsupportedOperationException(
        "Not implemented: searchSparkApplicationNativeSqlQueriesPagedCallable()");
  }

  public UnaryCallable<
          SearchSparkApplicationNativeSqlQueriesRequest,
          SearchSparkApplicationNativeSqlQueriesResponse>
      searchSparkApplicationNativeSqlQueriesCallable() {
    throw new UnsupportedOperationException(
        "Not implemented: searchSparkApplicationNativeSqlQueriesCallable()");
  }

  public UnaryCallable<
          AccessSparkApplicationNativeSqlQueryRequest, AccessSparkApplicationNativeSqlQueryResponse>
      accessSparkApplicationNativeSqlQueryCallable() {
    throw new UnsupportedOperationException(
        "Not implemented: accessSparkApplicationNativeSqlQueryCallable()");
  }

  public UnaryCallable<
          AccessSparkApplicationNativeBuildInfoRequest,
          AccessSparkApplicationNativeBuildInfoResponse>
      accessSparkApplicationNativeBuildInfoCallable() {
    throw new UnsupportedOperationException(
        "Not implemented: accessSparkApplicationNativeBuildInfoCallable()");
  }

  public UnaryCallable<SetIamPolicyRequest, Policy> setIamPolicyCallable() {
    throw new UnsupportedOperationException("Not implemented: setIamPolicyCallable()");
  }

  public UnaryCallable<GetIamPolicyRequest, Policy> getIamPolicyCallable() {
    throw new UnsupportedOperationException("Not implemented: getIamPolicyCallable()");
  }

  public UnaryCallable<TestIamPermissionsRequest, TestIamPermissionsResponse>
      testIamPermissionsCallable() {
    throw new UnsupportedOperationException("Not implemented: testIamPermissionsCallable()");
  }

  @Override
  public abstract void close();
}

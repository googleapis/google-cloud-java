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
import com.google.api.gax.rpc.OperationCallable;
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
import com.google.longrunning.stub.OperationsStub;
import javax.annotation.Generated;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

// AUTO-GENERATED DOCUMENTATION AND CLASS.
/**
 * Base stub class for the SessionController service API.
 *
 * <p>This class is for advanced usage and reflects the underlying API directly.
 */
@NullMarked
@Generated("by gapic-generator-java")
public abstract class SessionControllerStub implements BackgroundResource {

  public @Nullable OperationsStub getOperationsStub() {
    return null;
  }

  public com.google.api.gax.httpjson.longrunning.stub.@Nullable OperationsStub
      getHttpJsonOperationsStub() {
    return null;
  }

  public OperationCallable<CreateSessionRequest, Session, SessionOperationMetadata>
      createSessionOperationCallable() {
    throw new UnsupportedOperationException("Not implemented: createSessionOperationCallable()");
  }

  public UnaryCallable<CreateSessionRequest, Operation> createSessionCallable() {
    throw new UnsupportedOperationException("Not implemented: createSessionCallable()");
  }

  public UnaryCallable<GetSessionRequest, Session> getSessionCallable() {
    throw new UnsupportedOperationException("Not implemented: getSessionCallable()");
  }

  public UnaryCallable<ListSessionsRequest, ListSessionsPagedResponse> listSessionsPagedCallable() {
    throw new UnsupportedOperationException("Not implemented: listSessionsPagedCallable()");
  }

  public UnaryCallable<ListSessionsRequest, ListSessionsResponse> listSessionsCallable() {
    throw new UnsupportedOperationException("Not implemented: listSessionsCallable()");
  }

  public OperationCallable<TerminateSessionRequest, Session, SessionOperationMetadata>
      terminateSessionOperationCallable() {
    throw new UnsupportedOperationException("Not implemented: terminateSessionOperationCallable()");
  }

  public UnaryCallable<TerminateSessionRequest, Operation> terminateSessionCallable() {
    throw new UnsupportedOperationException("Not implemented: terminateSessionCallable()");
  }

  public OperationCallable<DeleteSessionRequest, Session, SessionOperationMetadata>
      deleteSessionOperationCallable() {
    throw new UnsupportedOperationException("Not implemented: deleteSessionOperationCallable()");
  }

  public UnaryCallable<DeleteSessionRequest, Operation> deleteSessionCallable() {
    throw new UnsupportedOperationException("Not implemented: deleteSessionCallable()");
  }

  public UnaryCallable<
          SearchSessionSparkApplicationsRequest, SearchSessionSparkApplicationsPagedResponse>
      searchSessionSparkApplicationsPagedCallable() {
    throw new UnsupportedOperationException(
        "Not implemented: searchSessionSparkApplicationsPagedCallable()");
  }

  public UnaryCallable<
          SearchSessionSparkApplicationsRequest, SearchSessionSparkApplicationsResponse>
      searchSessionSparkApplicationsCallable() {
    throw new UnsupportedOperationException(
        "Not implemented: searchSessionSparkApplicationsCallable()");
  }

  public UnaryCallable<AccessSessionSparkApplicationRequest, AccessSessionSparkApplicationResponse>
      accessSessionSparkApplicationCallable() {
    throw new UnsupportedOperationException(
        "Not implemented: accessSessionSparkApplicationCallable()");
  }

  public UnaryCallable<
          SearchSessionSparkApplicationJobsRequest, SearchSessionSparkApplicationJobsPagedResponse>
      searchSessionSparkApplicationJobsPagedCallable() {
    throw new UnsupportedOperationException(
        "Not implemented: searchSessionSparkApplicationJobsPagedCallable()");
  }

  public UnaryCallable<
          SearchSessionSparkApplicationJobsRequest, SearchSessionSparkApplicationJobsResponse>
      searchSessionSparkApplicationJobsCallable() {
    throw new UnsupportedOperationException(
        "Not implemented: searchSessionSparkApplicationJobsCallable()");
  }

  public UnaryCallable<
          AccessSessionSparkApplicationJobRequest, AccessSessionSparkApplicationJobResponse>
      accessSessionSparkApplicationJobCallable() {
    throw new UnsupportedOperationException(
        "Not implemented: accessSessionSparkApplicationJobCallable()");
  }

  public UnaryCallable<
          SearchSessionSparkApplicationStagesRequest,
          SearchSessionSparkApplicationStagesPagedResponse>
      searchSessionSparkApplicationStagesPagedCallable() {
    throw new UnsupportedOperationException(
        "Not implemented: searchSessionSparkApplicationStagesPagedCallable()");
  }

  public UnaryCallable<
          SearchSessionSparkApplicationStagesRequest, SearchSessionSparkApplicationStagesResponse>
      searchSessionSparkApplicationStagesCallable() {
    throw new UnsupportedOperationException(
        "Not implemented: searchSessionSparkApplicationStagesCallable()");
  }

  public UnaryCallable<
          SearchSessionSparkApplicationStageAttemptsRequest,
          SearchSessionSparkApplicationStageAttemptsPagedResponse>
      searchSessionSparkApplicationStageAttemptsPagedCallable() {
    throw new UnsupportedOperationException(
        "Not implemented: searchSessionSparkApplicationStageAttemptsPagedCallable()");
  }

  public UnaryCallable<
          SearchSessionSparkApplicationStageAttemptsRequest,
          SearchSessionSparkApplicationStageAttemptsResponse>
      searchSessionSparkApplicationStageAttemptsCallable() {
    throw new UnsupportedOperationException(
        "Not implemented: searchSessionSparkApplicationStageAttemptsCallable()");
  }

  public UnaryCallable<
          AccessSessionSparkApplicationStageAttemptRequest,
          AccessSessionSparkApplicationStageAttemptResponse>
      accessSessionSparkApplicationStageAttemptCallable() {
    throw new UnsupportedOperationException(
        "Not implemented: accessSessionSparkApplicationStageAttemptCallable()");
  }

  public UnaryCallable<
          SearchSessionSparkApplicationStageAttemptTasksRequest,
          SearchSessionSparkApplicationStageAttemptTasksPagedResponse>
      searchSessionSparkApplicationStageAttemptTasksPagedCallable() {
    throw new UnsupportedOperationException(
        "Not implemented: searchSessionSparkApplicationStageAttemptTasksPagedCallable()");
  }

  public UnaryCallable<
          SearchSessionSparkApplicationStageAttemptTasksRequest,
          SearchSessionSparkApplicationStageAttemptTasksResponse>
      searchSessionSparkApplicationStageAttemptTasksCallable() {
    throw new UnsupportedOperationException(
        "Not implemented: searchSessionSparkApplicationStageAttemptTasksCallable()");
  }

  public UnaryCallable<
          SearchSessionSparkApplicationExecutorsRequest,
          SearchSessionSparkApplicationExecutorsPagedResponse>
      searchSessionSparkApplicationExecutorsPagedCallable() {
    throw new UnsupportedOperationException(
        "Not implemented: searchSessionSparkApplicationExecutorsPagedCallable()");
  }

  public UnaryCallable<
          SearchSessionSparkApplicationExecutorsRequest,
          SearchSessionSparkApplicationExecutorsResponse>
      searchSessionSparkApplicationExecutorsCallable() {
    throw new UnsupportedOperationException(
        "Not implemented: searchSessionSparkApplicationExecutorsCallable()");
  }

  public UnaryCallable<
          SearchSessionSparkApplicationExecutorStageSummaryRequest,
          SearchSessionSparkApplicationExecutorStageSummaryPagedResponse>
      searchSessionSparkApplicationExecutorStageSummaryPagedCallable() {
    throw new UnsupportedOperationException(
        "Not implemented: searchSessionSparkApplicationExecutorStageSummaryPagedCallable()");
  }

  public UnaryCallable<
          SearchSessionSparkApplicationExecutorStageSummaryRequest,
          SearchSessionSparkApplicationExecutorStageSummaryResponse>
      searchSessionSparkApplicationExecutorStageSummaryCallable() {
    throw new UnsupportedOperationException(
        "Not implemented: searchSessionSparkApplicationExecutorStageSummaryCallable()");
  }

  public UnaryCallable<
          SearchSessionSparkApplicationSqlQueriesRequest,
          SearchSessionSparkApplicationSqlQueriesPagedResponse>
      searchSessionSparkApplicationSqlQueriesPagedCallable() {
    throw new UnsupportedOperationException(
        "Not implemented: searchSessionSparkApplicationSqlQueriesPagedCallable()");
  }

  public UnaryCallable<
          SearchSessionSparkApplicationSqlQueriesRequest,
          SearchSessionSparkApplicationSqlQueriesResponse>
      searchSessionSparkApplicationSqlQueriesCallable() {
    throw new UnsupportedOperationException(
        "Not implemented: searchSessionSparkApplicationSqlQueriesCallable()");
  }

  public UnaryCallable<
          AccessSessionSparkApplicationSqlQueryRequest,
          AccessSessionSparkApplicationSqlQueryResponse>
      accessSessionSparkApplicationSqlQueryCallable() {
    throw new UnsupportedOperationException(
        "Not implemented: accessSessionSparkApplicationSqlQueryCallable()");
  }

  public UnaryCallable<
          AccessSessionSparkApplicationSqlSparkPlanGraphRequest,
          AccessSessionSparkApplicationSqlSparkPlanGraphResponse>
      accessSessionSparkApplicationSqlSparkPlanGraphCallable() {
    throw new UnsupportedOperationException(
        "Not implemented: accessSessionSparkApplicationSqlSparkPlanGraphCallable()");
  }

  public UnaryCallable<
          AccessSessionSparkApplicationStageRddOperationGraphRequest,
          AccessSessionSparkApplicationStageRddOperationGraphResponse>
      accessSessionSparkApplicationStageRddOperationGraphCallable() {
    throw new UnsupportedOperationException(
        "Not implemented: accessSessionSparkApplicationStageRddOperationGraphCallable()");
  }

  public UnaryCallable<
          AccessSessionSparkApplicationEnvironmentInfoRequest,
          AccessSessionSparkApplicationEnvironmentInfoResponse>
      accessSessionSparkApplicationEnvironmentInfoCallable() {
    throw new UnsupportedOperationException(
        "Not implemented: accessSessionSparkApplicationEnvironmentInfoCallable()");
  }

  public UnaryCallable<
          SummarizeSessionSparkApplicationJobsRequest, SummarizeSessionSparkApplicationJobsResponse>
      summarizeSessionSparkApplicationJobsCallable() {
    throw new UnsupportedOperationException(
        "Not implemented: summarizeSessionSparkApplicationJobsCallable()");
  }

  public UnaryCallable<
          SummarizeSessionSparkApplicationStagesRequest,
          SummarizeSessionSparkApplicationStagesResponse>
      summarizeSessionSparkApplicationStagesCallable() {
    throw new UnsupportedOperationException(
        "Not implemented: summarizeSessionSparkApplicationStagesCallable()");
  }

  public UnaryCallable<
          SummarizeSessionSparkApplicationStageAttemptTasksRequest,
          SummarizeSessionSparkApplicationStageAttemptTasksResponse>
      summarizeSessionSparkApplicationStageAttemptTasksCallable() {
    throw new UnsupportedOperationException(
        "Not implemented: summarizeSessionSparkApplicationStageAttemptTasksCallable()");
  }

  public UnaryCallable<
          SummarizeSessionSparkApplicationExecutorsRequest,
          SummarizeSessionSparkApplicationExecutorsResponse>
      summarizeSessionSparkApplicationExecutorsCallable() {
    throw new UnsupportedOperationException(
        "Not implemented: summarizeSessionSparkApplicationExecutorsCallable()");
  }

  public UnaryCallable<
          SearchSessionSparkApplicationNativeSqlQueriesRequest,
          SearchSessionSparkApplicationNativeSqlQueriesPagedResponse>
      searchSessionSparkApplicationNativeSqlQueriesPagedCallable() {
    throw new UnsupportedOperationException(
        "Not implemented: searchSessionSparkApplicationNativeSqlQueriesPagedCallable()");
  }

  public UnaryCallable<
          SearchSessionSparkApplicationNativeSqlQueriesRequest,
          SearchSessionSparkApplicationNativeSqlQueriesResponse>
      searchSessionSparkApplicationNativeSqlQueriesCallable() {
    throw new UnsupportedOperationException(
        "Not implemented: searchSessionSparkApplicationNativeSqlQueriesCallable()");
  }

  public UnaryCallable<
          AccessSessionSparkApplicationNativeSqlQueryRequest,
          AccessSessionSparkApplicationNativeSqlQueryResponse>
      accessSessionSparkApplicationNativeSqlQueryCallable() {
    throw new UnsupportedOperationException(
        "Not implemented: accessSessionSparkApplicationNativeSqlQueryCallable()");
  }

  public UnaryCallable<
          AccessSessionSparkApplicationNativeBuildInfoRequest,
          AccessSessionSparkApplicationNativeBuildInfoResponse>
      accessSessionSparkApplicationNativeBuildInfoCallable() {
    throw new UnsupportedOperationException(
        "Not implemented: accessSessionSparkApplicationNativeBuildInfoCallable()");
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

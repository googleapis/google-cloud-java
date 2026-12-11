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

import com.google.api.core.ApiFunction;
import com.google.api.core.ApiFuture;
import com.google.api.core.BetaApi;
import com.google.api.core.ObsoleteApi;
import com.google.api.gax.core.GaxProperties;
import com.google.api.gax.core.GoogleCredentialsProvider;
import com.google.api.gax.core.InstantiatingExecutorProvider;
import com.google.api.gax.grpc.GaxGrpcProperties;
import com.google.api.gax.grpc.GrpcTransportChannel;
import com.google.api.gax.grpc.InstantiatingGrpcChannelProvider;
import com.google.api.gax.grpc.ProtoOperationTransformers;
import com.google.api.gax.httpjson.GaxHttpJsonProperties;
import com.google.api.gax.httpjson.HttpJsonTransportChannel;
import com.google.api.gax.httpjson.InstantiatingHttpJsonChannelProvider;
import com.google.api.gax.longrunning.OperationSnapshot;
import com.google.api.gax.longrunning.OperationTimedPollAlgorithm;
import com.google.api.gax.retrying.RetrySettings;
import com.google.api.gax.rpc.ApiCallContext;
import com.google.api.gax.rpc.ApiClientHeaderProvider;
import com.google.api.gax.rpc.ClientContext;
import com.google.api.gax.rpc.LibraryMetadata;
import com.google.api.gax.rpc.OperationCallSettings;
import com.google.api.gax.rpc.PageContext;
import com.google.api.gax.rpc.PagedCallSettings;
import com.google.api.gax.rpc.PagedListDescriptor;
import com.google.api.gax.rpc.PagedListResponseFactory;
import com.google.api.gax.rpc.StatusCode;
import com.google.api.gax.rpc.StubSettings;
import com.google.api.gax.rpc.TransportChannelProvider;
import com.google.api.gax.rpc.UnaryCallSettings;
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
import com.google.cloud.dataproc.v1.ExecutorStageSummary;
import com.google.cloud.dataproc.v1.ExecutorSummary;
import com.google.cloud.dataproc.v1.GetSessionRequest;
import com.google.cloud.dataproc.v1.JobData;
import com.google.cloud.dataproc.v1.ListSessionsRequest;
import com.google.cloud.dataproc.v1.ListSessionsResponse;
import com.google.cloud.dataproc.v1.NativeSqlExecutionUiData;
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
import com.google.cloud.dataproc.v1.SparkApplication;
import com.google.cloud.dataproc.v1.SqlExecutionUiData;
import com.google.cloud.dataproc.v1.StageData;
import com.google.cloud.dataproc.v1.SummarizeSessionSparkApplicationExecutorsRequest;
import com.google.cloud.dataproc.v1.SummarizeSessionSparkApplicationExecutorsResponse;
import com.google.cloud.dataproc.v1.SummarizeSessionSparkApplicationJobsRequest;
import com.google.cloud.dataproc.v1.SummarizeSessionSparkApplicationJobsResponse;
import com.google.cloud.dataproc.v1.SummarizeSessionSparkApplicationStageAttemptTasksRequest;
import com.google.cloud.dataproc.v1.SummarizeSessionSparkApplicationStageAttemptTasksResponse;
import com.google.cloud.dataproc.v1.SummarizeSessionSparkApplicationStagesRequest;
import com.google.cloud.dataproc.v1.SummarizeSessionSparkApplicationStagesResponse;
import com.google.cloud.dataproc.v1.TaskData;
import com.google.cloud.dataproc.v1.TerminateSessionRequest;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Lists;
import com.google.iam.v1.GetIamPolicyRequest;
import com.google.iam.v1.Policy;
import com.google.iam.v1.SetIamPolicyRequest;
import com.google.iam.v1.TestIamPermissionsRequest;
import com.google.iam.v1.TestIamPermissionsResponse;
import com.google.longrunning.Operation;
import java.io.IOException;
import java.time.Duration;
import java.util.List;
import javax.annotation.Generated;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

// AUTO-GENERATED DOCUMENTATION AND CLASS.
/**
 * Settings class to configure an instance of {@link SessionControllerStub}.
 *
 * <p>The default instance has everything set to sensible defaults:
 *
 * <ul>
 *   <li>The default service address (dataproc.googleapis.com) and default port (443) are used.
 *   <li>Credentials are acquired automatically through Application Default Credentials.
 *   <li>Retries are configured for idempotent methods but not for non-idempotent methods.
 * </ul>
 *
 * <p>The builder of this class is recursive, so contained classes are themselves builders. When
 * build() is called, the tree of builders is called to create the complete settings object.
 *
 * <p>For example, to set the <a
 * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.retrying.RetrySettings">RetrySettings</a>
 * of getSession:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * SessionControllerStubSettings.Builder sessionControllerSettingsBuilder =
 *     SessionControllerStubSettings.newBuilder();
 * sessionControllerSettingsBuilder
 *     .getSessionSettings()
 *     .setRetrySettings(
 *         sessionControllerSettingsBuilder
 *             .getSessionSettings()
 *             .getRetrySettings()
 *             .toBuilder()
 *             .setInitialRetryDelayDuration(Duration.ofSeconds(1))
 *             .setInitialRpcTimeoutDuration(Duration.ofSeconds(5))
 *             .setMaxAttempts(5)
 *             .setMaxRetryDelayDuration(Duration.ofSeconds(30))
 *             .setMaxRpcTimeoutDuration(Duration.ofSeconds(60))
 *             .setRetryDelayMultiplier(1.3)
 *             .setRpcTimeoutMultiplier(1.5)
 *             .setTotalTimeoutDuration(Duration.ofSeconds(300))
 *             .build());
 * SessionControllerStubSettings sessionControllerSettings =
 *     sessionControllerSettingsBuilder.build();
 * }</pre>
 *
 * <p>Please refer to the <a href="https://docs.cloud.google.com/java/docs/client-retries">Client
 * Side Retry Guide</a> for additional support in setting retries.
 *
 * <p>To configure the <a
 * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.retrying.RetrySettings">RetrySettings</a>
 * of a Long Running Operation method, create an <a
 * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationTimedPollAlgorithm">OperationTimedPollAlgorithm</a>
 * object and update the RPC's polling algorithm. For example, to configure the RetrySettings for
 * createSession:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * SessionControllerStubSettings.Builder sessionControllerSettingsBuilder =
 *     SessionControllerStubSettings.newBuilder();
 * TimedRetryAlgorithm timedRetryAlgorithm =
 *     OperationalTimedPollAlgorithm.create(
 *         RetrySettings.newBuilder()
 *             .setInitialRetryDelayDuration(Duration.ofMillis(500))
 *             .setRetryDelayMultiplier(1.5)
 *             .setMaxRetryDelayDuration(Duration.ofMillis(5000))
 *             .setTotalTimeoutDuration(Duration.ofHours(24))
 *             .build());
 * sessionControllerSettingsBuilder
 *     .createClusterOperationSettings()
 *     .setPollingAlgorithm(timedRetryAlgorithm)
 *     .build();
 * }</pre>
 */
@NullMarked
@Generated("by gapic-generator-java")
@SuppressWarnings("CanonicalDuration")
public class SessionControllerStubSettings extends StubSettings<SessionControllerStubSettings> {
  /** The default scopes of the service. */
  private static final ImmutableList<String> DEFAULT_SERVICE_SCOPES =
      ImmutableList.<String>builder()
          .add("https://www.googleapis.com/auth/cloud-platform")
          .add("https://www.googleapis.com/auth/dataproc")
          .add("https://www.googleapis.com/auth/dataproc.read-only")
          .build();

  private final UnaryCallSettings<CreateSessionRequest, Operation> createSessionSettings;
  private final OperationCallSettings<CreateSessionRequest, Session, SessionOperationMetadata>
      createSessionOperationSettings;
  private final UnaryCallSettings<GetSessionRequest, Session> getSessionSettings;
  private final PagedCallSettings<
          ListSessionsRequest, ListSessionsResponse, ListSessionsPagedResponse>
      listSessionsSettings;
  private final UnaryCallSettings<TerminateSessionRequest, Operation> terminateSessionSettings;
  private final OperationCallSettings<TerminateSessionRequest, Session, SessionOperationMetadata>
      terminateSessionOperationSettings;
  private final UnaryCallSettings<DeleteSessionRequest, Operation> deleteSessionSettings;
  private final OperationCallSettings<DeleteSessionRequest, Session, SessionOperationMetadata>
      deleteSessionOperationSettings;
  private final PagedCallSettings<
          SearchSessionSparkApplicationsRequest,
          SearchSessionSparkApplicationsResponse,
          SearchSessionSparkApplicationsPagedResponse>
      searchSessionSparkApplicationsSettings;
  private final UnaryCallSettings<
          AccessSessionSparkApplicationRequest, AccessSessionSparkApplicationResponse>
      accessSessionSparkApplicationSettings;
  private final PagedCallSettings<
          SearchSessionSparkApplicationJobsRequest,
          SearchSessionSparkApplicationJobsResponse,
          SearchSessionSparkApplicationJobsPagedResponse>
      searchSessionSparkApplicationJobsSettings;
  private final UnaryCallSettings<
          AccessSessionSparkApplicationJobRequest, AccessSessionSparkApplicationJobResponse>
      accessSessionSparkApplicationJobSettings;
  private final PagedCallSettings<
          SearchSessionSparkApplicationStagesRequest,
          SearchSessionSparkApplicationStagesResponse,
          SearchSessionSparkApplicationStagesPagedResponse>
      searchSessionSparkApplicationStagesSettings;
  private final PagedCallSettings<
          SearchSessionSparkApplicationStageAttemptsRequest,
          SearchSessionSparkApplicationStageAttemptsResponse,
          SearchSessionSparkApplicationStageAttemptsPagedResponse>
      searchSessionSparkApplicationStageAttemptsSettings;
  private final UnaryCallSettings<
          AccessSessionSparkApplicationStageAttemptRequest,
          AccessSessionSparkApplicationStageAttemptResponse>
      accessSessionSparkApplicationStageAttemptSettings;
  private final PagedCallSettings<
          SearchSessionSparkApplicationStageAttemptTasksRequest,
          SearchSessionSparkApplicationStageAttemptTasksResponse,
          SearchSessionSparkApplicationStageAttemptTasksPagedResponse>
      searchSessionSparkApplicationStageAttemptTasksSettings;
  private final PagedCallSettings<
          SearchSessionSparkApplicationExecutorsRequest,
          SearchSessionSparkApplicationExecutorsResponse,
          SearchSessionSparkApplicationExecutorsPagedResponse>
      searchSessionSparkApplicationExecutorsSettings;
  private final PagedCallSettings<
          SearchSessionSparkApplicationExecutorStageSummaryRequest,
          SearchSessionSparkApplicationExecutorStageSummaryResponse,
          SearchSessionSparkApplicationExecutorStageSummaryPagedResponse>
      searchSessionSparkApplicationExecutorStageSummarySettings;
  private final PagedCallSettings<
          SearchSessionSparkApplicationSqlQueriesRequest,
          SearchSessionSparkApplicationSqlQueriesResponse,
          SearchSessionSparkApplicationSqlQueriesPagedResponse>
      searchSessionSparkApplicationSqlQueriesSettings;
  private final UnaryCallSettings<
          AccessSessionSparkApplicationSqlQueryRequest,
          AccessSessionSparkApplicationSqlQueryResponse>
      accessSessionSparkApplicationSqlQuerySettings;
  private final UnaryCallSettings<
          AccessSessionSparkApplicationSqlSparkPlanGraphRequest,
          AccessSessionSparkApplicationSqlSparkPlanGraphResponse>
      accessSessionSparkApplicationSqlSparkPlanGraphSettings;
  private final UnaryCallSettings<
          AccessSessionSparkApplicationStageRddOperationGraphRequest,
          AccessSessionSparkApplicationStageRddOperationGraphResponse>
      accessSessionSparkApplicationStageRddOperationGraphSettings;
  private final UnaryCallSettings<
          AccessSessionSparkApplicationEnvironmentInfoRequest,
          AccessSessionSparkApplicationEnvironmentInfoResponse>
      accessSessionSparkApplicationEnvironmentInfoSettings;
  private final UnaryCallSettings<
          SummarizeSessionSparkApplicationJobsRequest, SummarizeSessionSparkApplicationJobsResponse>
      summarizeSessionSparkApplicationJobsSettings;
  private final UnaryCallSettings<
          SummarizeSessionSparkApplicationStagesRequest,
          SummarizeSessionSparkApplicationStagesResponse>
      summarizeSessionSparkApplicationStagesSettings;
  private final UnaryCallSettings<
          SummarizeSessionSparkApplicationStageAttemptTasksRequest,
          SummarizeSessionSparkApplicationStageAttemptTasksResponse>
      summarizeSessionSparkApplicationStageAttemptTasksSettings;
  private final UnaryCallSettings<
          SummarizeSessionSparkApplicationExecutorsRequest,
          SummarizeSessionSparkApplicationExecutorsResponse>
      summarizeSessionSparkApplicationExecutorsSettings;
  private final PagedCallSettings<
          SearchSessionSparkApplicationNativeSqlQueriesRequest,
          SearchSessionSparkApplicationNativeSqlQueriesResponse,
          SearchSessionSparkApplicationNativeSqlQueriesPagedResponse>
      searchSessionSparkApplicationNativeSqlQueriesSettings;
  private final UnaryCallSettings<
          AccessSessionSparkApplicationNativeSqlQueryRequest,
          AccessSessionSparkApplicationNativeSqlQueryResponse>
      accessSessionSparkApplicationNativeSqlQuerySettings;
  private final UnaryCallSettings<
          AccessSessionSparkApplicationNativeBuildInfoRequest,
          AccessSessionSparkApplicationNativeBuildInfoResponse>
      accessSessionSparkApplicationNativeBuildInfoSettings;
  private final UnaryCallSettings<SetIamPolicyRequest, Policy> setIamPolicySettings;
  private final UnaryCallSettings<GetIamPolicyRequest, Policy> getIamPolicySettings;
  private final UnaryCallSettings<TestIamPermissionsRequest, TestIamPermissionsResponse>
      testIamPermissionsSettings;

  private static final PagedListDescriptor<ListSessionsRequest, ListSessionsResponse, Session>
      LIST_SESSIONS_PAGE_STR_DESC =
          new PagedListDescriptor<ListSessionsRequest, ListSessionsResponse, Session>() {
            @Override
            public String emptyToken() {
              return "";
            }

            @Override
            public ListSessionsRequest injectToken(ListSessionsRequest payload, String token) {
              return ListSessionsRequest.newBuilder(payload).setPageToken(token).build();
            }

            @Override
            public ListSessionsRequest injectPageSize(ListSessionsRequest payload, int pageSize) {
              return ListSessionsRequest.newBuilder(payload).setPageSize(pageSize).build();
            }

            @Override
            public Integer extractPageSize(ListSessionsRequest payload) {
              return payload.getPageSize();
            }

            @Override
            public String extractNextToken(ListSessionsResponse payload) {
              return payload.getNextPageToken();
            }

            @Override
            public Iterable<Session> extractResources(ListSessionsResponse payload) {
              return payload.getSessionsList();
            }
          };

  private static final PagedListDescriptor<
          SearchSessionSparkApplicationsRequest,
          SearchSessionSparkApplicationsResponse,
          SparkApplication>
      SEARCH_SESSION_SPARK_APPLICATIONS_PAGE_STR_DESC =
          new PagedListDescriptor<
              SearchSessionSparkApplicationsRequest,
              SearchSessionSparkApplicationsResponse,
              SparkApplication>() {
            @Override
            public String emptyToken() {
              return "";
            }

            @Override
            public SearchSessionSparkApplicationsRequest injectToken(
                SearchSessionSparkApplicationsRequest payload, String token) {
              return SearchSessionSparkApplicationsRequest.newBuilder(payload)
                  .setPageToken(token)
                  .build();
            }

            @Override
            public SearchSessionSparkApplicationsRequest injectPageSize(
                SearchSessionSparkApplicationsRequest payload, int pageSize) {
              return SearchSessionSparkApplicationsRequest.newBuilder(payload)
                  .setPageSize(pageSize)
                  .build();
            }

            @Override
            public Integer extractPageSize(SearchSessionSparkApplicationsRequest payload) {
              return payload.getPageSize();
            }

            @Override
            public String extractNextToken(SearchSessionSparkApplicationsResponse payload) {
              return payload.getNextPageToken();
            }

            @Override
            public Iterable<SparkApplication> extractResources(
                SearchSessionSparkApplicationsResponse payload) {
              return payload.getSparkApplicationsList();
            }
          };

  private static final PagedListDescriptor<
          SearchSessionSparkApplicationJobsRequest,
          SearchSessionSparkApplicationJobsResponse,
          JobData>
      SEARCH_SESSION_SPARK_APPLICATION_JOBS_PAGE_STR_DESC =
          new PagedListDescriptor<
              SearchSessionSparkApplicationJobsRequest,
              SearchSessionSparkApplicationJobsResponse,
              JobData>() {
            @Override
            public String emptyToken() {
              return "";
            }

            @Override
            public SearchSessionSparkApplicationJobsRequest injectToken(
                SearchSessionSparkApplicationJobsRequest payload, String token) {
              return SearchSessionSparkApplicationJobsRequest.newBuilder(payload)
                  .setPageToken(token)
                  .build();
            }

            @Override
            public SearchSessionSparkApplicationJobsRequest injectPageSize(
                SearchSessionSparkApplicationJobsRequest payload, int pageSize) {
              return SearchSessionSparkApplicationJobsRequest.newBuilder(payload)
                  .setPageSize(pageSize)
                  .build();
            }

            @Override
            public Integer extractPageSize(SearchSessionSparkApplicationJobsRequest payload) {
              return payload.getPageSize();
            }

            @Override
            public String extractNextToken(SearchSessionSparkApplicationJobsResponse payload) {
              return payload.getNextPageToken();
            }

            @Override
            public Iterable<JobData> extractResources(
                SearchSessionSparkApplicationJobsResponse payload) {
              return payload.getSparkApplicationJobsList();
            }
          };

  private static final PagedListDescriptor<
          SearchSessionSparkApplicationStagesRequest,
          SearchSessionSparkApplicationStagesResponse,
          StageData>
      SEARCH_SESSION_SPARK_APPLICATION_STAGES_PAGE_STR_DESC =
          new PagedListDescriptor<
              SearchSessionSparkApplicationStagesRequest,
              SearchSessionSparkApplicationStagesResponse,
              StageData>() {
            @Override
            public String emptyToken() {
              return "";
            }

            @Override
            public SearchSessionSparkApplicationStagesRequest injectToken(
                SearchSessionSparkApplicationStagesRequest payload, String token) {
              return SearchSessionSparkApplicationStagesRequest.newBuilder(payload)
                  .setPageToken(token)
                  .build();
            }

            @Override
            public SearchSessionSparkApplicationStagesRequest injectPageSize(
                SearchSessionSparkApplicationStagesRequest payload, int pageSize) {
              return SearchSessionSparkApplicationStagesRequest.newBuilder(payload)
                  .setPageSize(pageSize)
                  .build();
            }

            @Override
            public Integer extractPageSize(SearchSessionSparkApplicationStagesRequest payload) {
              return payload.getPageSize();
            }

            @Override
            public String extractNextToken(SearchSessionSparkApplicationStagesResponse payload) {
              return payload.getNextPageToken();
            }

            @Override
            public Iterable<StageData> extractResources(
                SearchSessionSparkApplicationStagesResponse payload) {
              return payload.getSparkApplicationStagesList();
            }
          };

  private static final PagedListDescriptor<
          SearchSessionSparkApplicationStageAttemptsRequest,
          SearchSessionSparkApplicationStageAttemptsResponse,
          StageData>
      SEARCH_SESSION_SPARK_APPLICATION_STAGE_ATTEMPTS_PAGE_STR_DESC =
          new PagedListDescriptor<
              SearchSessionSparkApplicationStageAttemptsRequest,
              SearchSessionSparkApplicationStageAttemptsResponse,
              StageData>() {
            @Override
            public String emptyToken() {
              return "";
            }

            @Override
            public SearchSessionSparkApplicationStageAttemptsRequest injectToken(
                SearchSessionSparkApplicationStageAttemptsRequest payload, String token) {
              return SearchSessionSparkApplicationStageAttemptsRequest.newBuilder(payload)
                  .setPageToken(token)
                  .build();
            }

            @Override
            public SearchSessionSparkApplicationStageAttemptsRequest injectPageSize(
                SearchSessionSparkApplicationStageAttemptsRequest payload, int pageSize) {
              return SearchSessionSparkApplicationStageAttemptsRequest.newBuilder(payload)
                  .setPageSize(pageSize)
                  .build();
            }

            @Override
            public Integer extractPageSize(
                SearchSessionSparkApplicationStageAttemptsRequest payload) {
              return payload.getPageSize();
            }

            @Override
            public String extractNextToken(
                SearchSessionSparkApplicationStageAttemptsResponse payload) {
              return payload.getNextPageToken();
            }

            @Override
            public Iterable<StageData> extractResources(
                SearchSessionSparkApplicationStageAttemptsResponse payload) {
              return payload.getSparkApplicationStageAttemptsList();
            }
          };

  private static final PagedListDescriptor<
          SearchSessionSparkApplicationStageAttemptTasksRequest,
          SearchSessionSparkApplicationStageAttemptTasksResponse,
          TaskData>
      SEARCH_SESSION_SPARK_APPLICATION_STAGE_ATTEMPT_TASKS_PAGE_STR_DESC =
          new PagedListDescriptor<
              SearchSessionSparkApplicationStageAttemptTasksRequest,
              SearchSessionSparkApplicationStageAttemptTasksResponse,
              TaskData>() {
            @Override
            public String emptyToken() {
              return "";
            }

            @Override
            public SearchSessionSparkApplicationStageAttemptTasksRequest injectToken(
                SearchSessionSparkApplicationStageAttemptTasksRequest payload, String token) {
              return SearchSessionSparkApplicationStageAttemptTasksRequest.newBuilder(payload)
                  .setPageToken(token)
                  .build();
            }

            @Override
            public SearchSessionSparkApplicationStageAttemptTasksRequest injectPageSize(
                SearchSessionSparkApplicationStageAttemptTasksRequest payload, int pageSize) {
              return SearchSessionSparkApplicationStageAttemptTasksRequest.newBuilder(payload)
                  .setPageSize(pageSize)
                  .build();
            }

            @Override
            public Integer extractPageSize(
                SearchSessionSparkApplicationStageAttemptTasksRequest payload) {
              return payload.getPageSize();
            }

            @Override
            public String extractNextToken(
                SearchSessionSparkApplicationStageAttemptTasksResponse payload) {
              return payload.getNextPageToken();
            }

            @Override
            public Iterable<TaskData> extractResources(
                SearchSessionSparkApplicationStageAttemptTasksResponse payload) {
              return payload.getSparkApplicationStageAttemptTasksList();
            }
          };

  private static final PagedListDescriptor<
          SearchSessionSparkApplicationExecutorsRequest,
          SearchSessionSparkApplicationExecutorsResponse,
          ExecutorSummary>
      SEARCH_SESSION_SPARK_APPLICATION_EXECUTORS_PAGE_STR_DESC =
          new PagedListDescriptor<
              SearchSessionSparkApplicationExecutorsRequest,
              SearchSessionSparkApplicationExecutorsResponse,
              ExecutorSummary>() {
            @Override
            public String emptyToken() {
              return "";
            }

            @Override
            public SearchSessionSparkApplicationExecutorsRequest injectToken(
                SearchSessionSparkApplicationExecutorsRequest payload, String token) {
              return SearchSessionSparkApplicationExecutorsRequest.newBuilder(payload)
                  .setPageToken(token)
                  .build();
            }

            @Override
            public SearchSessionSparkApplicationExecutorsRequest injectPageSize(
                SearchSessionSparkApplicationExecutorsRequest payload, int pageSize) {
              return SearchSessionSparkApplicationExecutorsRequest.newBuilder(payload)
                  .setPageSize(pageSize)
                  .build();
            }

            @Override
            public Integer extractPageSize(SearchSessionSparkApplicationExecutorsRequest payload) {
              return payload.getPageSize();
            }

            @Override
            public String extractNextToken(SearchSessionSparkApplicationExecutorsResponse payload) {
              return payload.getNextPageToken();
            }

            @Override
            public Iterable<ExecutorSummary> extractResources(
                SearchSessionSparkApplicationExecutorsResponse payload) {
              return payload.getSparkApplicationExecutorsList();
            }
          };

  private static final PagedListDescriptor<
          SearchSessionSparkApplicationExecutorStageSummaryRequest,
          SearchSessionSparkApplicationExecutorStageSummaryResponse,
          ExecutorStageSummary>
      SEARCH_SESSION_SPARK_APPLICATION_EXECUTOR_STAGE_SUMMARY_PAGE_STR_DESC =
          new PagedListDescriptor<
              SearchSessionSparkApplicationExecutorStageSummaryRequest,
              SearchSessionSparkApplicationExecutorStageSummaryResponse,
              ExecutorStageSummary>() {
            @Override
            public String emptyToken() {
              return "";
            }

            @Override
            public SearchSessionSparkApplicationExecutorStageSummaryRequest injectToken(
                SearchSessionSparkApplicationExecutorStageSummaryRequest payload, String token) {
              return SearchSessionSparkApplicationExecutorStageSummaryRequest.newBuilder(payload)
                  .setPageToken(token)
                  .build();
            }

            @Override
            public SearchSessionSparkApplicationExecutorStageSummaryRequest injectPageSize(
                SearchSessionSparkApplicationExecutorStageSummaryRequest payload, int pageSize) {
              return SearchSessionSparkApplicationExecutorStageSummaryRequest.newBuilder(payload)
                  .setPageSize(pageSize)
                  .build();
            }

            @Override
            public Integer extractPageSize(
                SearchSessionSparkApplicationExecutorStageSummaryRequest payload) {
              return payload.getPageSize();
            }

            @Override
            public String extractNextToken(
                SearchSessionSparkApplicationExecutorStageSummaryResponse payload) {
              return payload.getNextPageToken();
            }

            @Override
            public Iterable<ExecutorStageSummary> extractResources(
                SearchSessionSparkApplicationExecutorStageSummaryResponse payload) {
              return payload.getSparkApplicationStageExecutorsList();
            }
          };

  private static final PagedListDescriptor<
          SearchSessionSparkApplicationSqlQueriesRequest,
          SearchSessionSparkApplicationSqlQueriesResponse,
          SqlExecutionUiData>
      SEARCH_SESSION_SPARK_APPLICATION_SQL_QUERIES_PAGE_STR_DESC =
          new PagedListDescriptor<
              SearchSessionSparkApplicationSqlQueriesRequest,
              SearchSessionSparkApplicationSqlQueriesResponse,
              SqlExecutionUiData>() {
            @Override
            public String emptyToken() {
              return "";
            }

            @Override
            public SearchSessionSparkApplicationSqlQueriesRequest injectToken(
                SearchSessionSparkApplicationSqlQueriesRequest payload, String token) {
              return SearchSessionSparkApplicationSqlQueriesRequest.newBuilder(payload)
                  .setPageToken(token)
                  .build();
            }

            @Override
            public SearchSessionSparkApplicationSqlQueriesRequest injectPageSize(
                SearchSessionSparkApplicationSqlQueriesRequest payload, int pageSize) {
              return SearchSessionSparkApplicationSqlQueriesRequest.newBuilder(payload)
                  .setPageSize(pageSize)
                  .build();
            }

            @Override
            public Integer extractPageSize(SearchSessionSparkApplicationSqlQueriesRequest payload) {
              return payload.getPageSize();
            }

            @Override
            public String extractNextToken(
                SearchSessionSparkApplicationSqlQueriesResponse payload) {
              return payload.getNextPageToken();
            }

            @Override
            public Iterable<SqlExecutionUiData> extractResources(
                SearchSessionSparkApplicationSqlQueriesResponse payload) {
              return payload.getSparkApplicationSqlQueriesList();
            }
          };

  private static final PagedListDescriptor<
          SearchSessionSparkApplicationNativeSqlQueriesRequest,
          SearchSessionSparkApplicationNativeSqlQueriesResponse,
          NativeSqlExecutionUiData>
      SEARCH_SESSION_SPARK_APPLICATION_NATIVE_SQL_QUERIES_PAGE_STR_DESC =
          new PagedListDescriptor<
              SearchSessionSparkApplicationNativeSqlQueriesRequest,
              SearchSessionSparkApplicationNativeSqlQueriesResponse,
              NativeSqlExecutionUiData>() {
            @Override
            public String emptyToken() {
              return "";
            }

            @Override
            public SearchSessionSparkApplicationNativeSqlQueriesRequest injectToken(
                SearchSessionSparkApplicationNativeSqlQueriesRequest payload, String token) {
              return SearchSessionSparkApplicationNativeSqlQueriesRequest.newBuilder(payload)
                  .setPageToken(token)
                  .build();
            }

            @Override
            public SearchSessionSparkApplicationNativeSqlQueriesRequest injectPageSize(
                SearchSessionSparkApplicationNativeSqlQueriesRequest payload, int pageSize) {
              return SearchSessionSparkApplicationNativeSqlQueriesRequest.newBuilder(payload)
                  .setPageSize(pageSize)
                  .build();
            }

            @Override
            public Integer extractPageSize(
                SearchSessionSparkApplicationNativeSqlQueriesRequest payload) {
              return payload.getPageSize();
            }

            @Override
            public String extractNextToken(
                SearchSessionSparkApplicationNativeSqlQueriesResponse payload) {
              return payload.getNextPageToken();
            }

            @Override
            public Iterable<NativeSqlExecutionUiData> extractResources(
                SearchSessionSparkApplicationNativeSqlQueriesResponse payload) {
              return payload.getSparkApplicationNativeSqlQueriesList();
            }
          };

  private static final PagedListResponseFactory<
          ListSessionsRequest, ListSessionsResponse, ListSessionsPagedResponse>
      LIST_SESSIONS_PAGE_STR_FACT =
          new PagedListResponseFactory<
              ListSessionsRequest, ListSessionsResponse, ListSessionsPagedResponse>() {
            @Override
            public ApiFuture<ListSessionsPagedResponse> getFuturePagedResponse(
                UnaryCallable<ListSessionsRequest, ListSessionsResponse> callable,
                ListSessionsRequest request,
                ApiCallContext context,
                ApiFuture<ListSessionsResponse> futureResponse) {
              PageContext<ListSessionsRequest, ListSessionsResponse, Session> pageContext =
                  PageContext.create(callable, LIST_SESSIONS_PAGE_STR_DESC, request, context);
              return ListSessionsPagedResponse.createAsync(pageContext, futureResponse);
            }
          };

  private static final PagedListResponseFactory<
          SearchSessionSparkApplicationsRequest,
          SearchSessionSparkApplicationsResponse,
          SearchSessionSparkApplicationsPagedResponse>
      SEARCH_SESSION_SPARK_APPLICATIONS_PAGE_STR_FACT =
          new PagedListResponseFactory<
              SearchSessionSparkApplicationsRequest,
              SearchSessionSparkApplicationsResponse,
              SearchSessionSparkApplicationsPagedResponse>() {
            @Override
            public ApiFuture<SearchSessionSparkApplicationsPagedResponse> getFuturePagedResponse(
                UnaryCallable<
                        SearchSessionSparkApplicationsRequest,
                        SearchSessionSparkApplicationsResponse>
                    callable,
                SearchSessionSparkApplicationsRequest request,
                ApiCallContext context,
                ApiFuture<SearchSessionSparkApplicationsResponse> futureResponse) {
              PageContext<
                      SearchSessionSparkApplicationsRequest,
                      SearchSessionSparkApplicationsResponse,
                      SparkApplication>
                  pageContext =
                      PageContext.create(
                          callable,
                          SEARCH_SESSION_SPARK_APPLICATIONS_PAGE_STR_DESC,
                          request,
                          context);
              return SearchSessionSparkApplicationsPagedResponse.createAsync(
                  pageContext, futureResponse);
            }
          };

  private static final PagedListResponseFactory<
          SearchSessionSparkApplicationJobsRequest,
          SearchSessionSparkApplicationJobsResponse,
          SearchSessionSparkApplicationJobsPagedResponse>
      SEARCH_SESSION_SPARK_APPLICATION_JOBS_PAGE_STR_FACT =
          new PagedListResponseFactory<
              SearchSessionSparkApplicationJobsRequest,
              SearchSessionSparkApplicationJobsResponse,
              SearchSessionSparkApplicationJobsPagedResponse>() {
            @Override
            public ApiFuture<SearchSessionSparkApplicationJobsPagedResponse> getFuturePagedResponse(
                UnaryCallable<
                        SearchSessionSparkApplicationJobsRequest,
                        SearchSessionSparkApplicationJobsResponse>
                    callable,
                SearchSessionSparkApplicationJobsRequest request,
                ApiCallContext context,
                ApiFuture<SearchSessionSparkApplicationJobsResponse> futureResponse) {
              PageContext<
                      SearchSessionSparkApplicationJobsRequest,
                      SearchSessionSparkApplicationJobsResponse,
                      JobData>
                  pageContext =
                      PageContext.create(
                          callable,
                          SEARCH_SESSION_SPARK_APPLICATION_JOBS_PAGE_STR_DESC,
                          request,
                          context);
              return SearchSessionSparkApplicationJobsPagedResponse.createAsync(
                  pageContext, futureResponse);
            }
          };

  private static final PagedListResponseFactory<
          SearchSessionSparkApplicationStagesRequest,
          SearchSessionSparkApplicationStagesResponse,
          SearchSessionSparkApplicationStagesPagedResponse>
      SEARCH_SESSION_SPARK_APPLICATION_STAGES_PAGE_STR_FACT =
          new PagedListResponseFactory<
              SearchSessionSparkApplicationStagesRequest,
              SearchSessionSparkApplicationStagesResponse,
              SearchSessionSparkApplicationStagesPagedResponse>() {
            @Override
            public ApiFuture<SearchSessionSparkApplicationStagesPagedResponse>
                getFuturePagedResponse(
                    UnaryCallable<
                            SearchSessionSparkApplicationStagesRequest,
                            SearchSessionSparkApplicationStagesResponse>
                        callable,
                    SearchSessionSparkApplicationStagesRequest request,
                    ApiCallContext context,
                    ApiFuture<SearchSessionSparkApplicationStagesResponse> futureResponse) {
              PageContext<
                      SearchSessionSparkApplicationStagesRequest,
                      SearchSessionSparkApplicationStagesResponse,
                      StageData>
                  pageContext =
                      PageContext.create(
                          callable,
                          SEARCH_SESSION_SPARK_APPLICATION_STAGES_PAGE_STR_DESC,
                          request,
                          context);
              return SearchSessionSparkApplicationStagesPagedResponse.createAsync(
                  pageContext, futureResponse);
            }
          };

  private static final PagedListResponseFactory<
          SearchSessionSparkApplicationStageAttemptsRequest,
          SearchSessionSparkApplicationStageAttemptsResponse,
          SearchSessionSparkApplicationStageAttemptsPagedResponse>
      SEARCH_SESSION_SPARK_APPLICATION_STAGE_ATTEMPTS_PAGE_STR_FACT =
          new PagedListResponseFactory<
              SearchSessionSparkApplicationStageAttemptsRequest,
              SearchSessionSparkApplicationStageAttemptsResponse,
              SearchSessionSparkApplicationStageAttemptsPagedResponse>() {
            @Override
            public ApiFuture<SearchSessionSparkApplicationStageAttemptsPagedResponse>
                getFuturePagedResponse(
                    UnaryCallable<
                            SearchSessionSparkApplicationStageAttemptsRequest,
                            SearchSessionSparkApplicationStageAttemptsResponse>
                        callable,
                    SearchSessionSparkApplicationStageAttemptsRequest request,
                    ApiCallContext context,
                    ApiFuture<SearchSessionSparkApplicationStageAttemptsResponse> futureResponse) {
              PageContext<
                      SearchSessionSparkApplicationStageAttemptsRequest,
                      SearchSessionSparkApplicationStageAttemptsResponse,
                      StageData>
                  pageContext =
                      PageContext.create(
                          callable,
                          SEARCH_SESSION_SPARK_APPLICATION_STAGE_ATTEMPTS_PAGE_STR_DESC,
                          request,
                          context);
              return SearchSessionSparkApplicationStageAttemptsPagedResponse.createAsync(
                  pageContext, futureResponse);
            }
          };

  private static final PagedListResponseFactory<
          SearchSessionSparkApplicationStageAttemptTasksRequest,
          SearchSessionSparkApplicationStageAttemptTasksResponse,
          SearchSessionSparkApplicationStageAttemptTasksPagedResponse>
      SEARCH_SESSION_SPARK_APPLICATION_STAGE_ATTEMPT_TASKS_PAGE_STR_FACT =
          new PagedListResponseFactory<
              SearchSessionSparkApplicationStageAttemptTasksRequest,
              SearchSessionSparkApplicationStageAttemptTasksResponse,
              SearchSessionSparkApplicationStageAttemptTasksPagedResponse>() {
            @Override
            public ApiFuture<SearchSessionSparkApplicationStageAttemptTasksPagedResponse>
                getFuturePagedResponse(
                    UnaryCallable<
                            SearchSessionSparkApplicationStageAttemptTasksRequest,
                            SearchSessionSparkApplicationStageAttemptTasksResponse>
                        callable,
                    SearchSessionSparkApplicationStageAttemptTasksRequest request,
                    ApiCallContext context,
                    ApiFuture<SearchSessionSparkApplicationStageAttemptTasksResponse>
                        futureResponse) {
              PageContext<
                      SearchSessionSparkApplicationStageAttemptTasksRequest,
                      SearchSessionSparkApplicationStageAttemptTasksResponse,
                      TaskData>
                  pageContext =
                      PageContext.create(
                          callable,
                          SEARCH_SESSION_SPARK_APPLICATION_STAGE_ATTEMPT_TASKS_PAGE_STR_DESC,
                          request,
                          context);
              return SearchSessionSparkApplicationStageAttemptTasksPagedResponse.createAsync(
                  pageContext, futureResponse);
            }
          };

  private static final PagedListResponseFactory<
          SearchSessionSparkApplicationExecutorsRequest,
          SearchSessionSparkApplicationExecutorsResponse,
          SearchSessionSparkApplicationExecutorsPagedResponse>
      SEARCH_SESSION_SPARK_APPLICATION_EXECUTORS_PAGE_STR_FACT =
          new PagedListResponseFactory<
              SearchSessionSparkApplicationExecutorsRequest,
              SearchSessionSparkApplicationExecutorsResponse,
              SearchSessionSparkApplicationExecutorsPagedResponse>() {
            @Override
            public ApiFuture<SearchSessionSparkApplicationExecutorsPagedResponse>
                getFuturePagedResponse(
                    UnaryCallable<
                            SearchSessionSparkApplicationExecutorsRequest,
                            SearchSessionSparkApplicationExecutorsResponse>
                        callable,
                    SearchSessionSparkApplicationExecutorsRequest request,
                    ApiCallContext context,
                    ApiFuture<SearchSessionSparkApplicationExecutorsResponse> futureResponse) {
              PageContext<
                      SearchSessionSparkApplicationExecutorsRequest,
                      SearchSessionSparkApplicationExecutorsResponse,
                      ExecutorSummary>
                  pageContext =
                      PageContext.create(
                          callable,
                          SEARCH_SESSION_SPARK_APPLICATION_EXECUTORS_PAGE_STR_DESC,
                          request,
                          context);
              return SearchSessionSparkApplicationExecutorsPagedResponse.createAsync(
                  pageContext, futureResponse);
            }
          };

  private static final PagedListResponseFactory<
          SearchSessionSparkApplicationExecutorStageSummaryRequest,
          SearchSessionSparkApplicationExecutorStageSummaryResponse,
          SearchSessionSparkApplicationExecutorStageSummaryPagedResponse>
      SEARCH_SESSION_SPARK_APPLICATION_EXECUTOR_STAGE_SUMMARY_PAGE_STR_FACT =
          new PagedListResponseFactory<
              SearchSessionSparkApplicationExecutorStageSummaryRequest,
              SearchSessionSparkApplicationExecutorStageSummaryResponse,
              SearchSessionSparkApplicationExecutorStageSummaryPagedResponse>() {
            @Override
            public ApiFuture<SearchSessionSparkApplicationExecutorStageSummaryPagedResponse>
                getFuturePagedResponse(
                    UnaryCallable<
                            SearchSessionSparkApplicationExecutorStageSummaryRequest,
                            SearchSessionSparkApplicationExecutorStageSummaryResponse>
                        callable,
                    SearchSessionSparkApplicationExecutorStageSummaryRequest request,
                    ApiCallContext context,
                    ApiFuture<SearchSessionSparkApplicationExecutorStageSummaryResponse>
                        futureResponse) {
              PageContext<
                      SearchSessionSparkApplicationExecutorStageSummaryRequest,
                      SearchSessionSparkApplicationExecutorStageSummaryResponse,
                      ExecutorStageSummary>
                  pageContext =
                      PageContext.create(
                          callable,
                          SEARCH_SESSION_SPARK_APPLICATION_EXECUTOR_STAGE_SUMMARY_PAGE_STR_DESC,
                          request,
                          context);
              return SearchSessionSparkApplicationExecutorStageSummaryPagedResponse.createAsync(
                  pageContext, futureResponse);
            }
          };

  private static final PagedListResponseFactory<
          SearchSessionSparkApplicationSqlQueriesRequest,
          SearchSessionSparkApplicationSqlQueriesResponse,
          SearchSessionSparkApplicationSqlQueriesPagedResponse>
      SEARCH_SESSION_SPARK_APPLICATION_SQL_QUERIES_PAGE_STR_FACT =
          new PagedListResponseFactory<
              SearchSessionSparkApplicationSqlQueriesRequest,
              SearchSessionSparkApplicationSqlQueriesResponse,
              SearchSessionSparkApplicationSqlQueriesPagedResponse>() {
            @Override
            public ApiFuture<SearchSessionSparkApplicationSqlQueriesPagedResponse>
                getFuturePagedResponse(
                    UnaryCallable<
                            SearchSessionSparkApplicationSqlQueriesRequest,
                            SearchSessionSparkApplicationSqlQueriesResponse>
                        callable,
                    SearchSessionSparkApplicationSqlQueriesRequest request,
                    ApiCallContext context,
                    ApiFuture<SearchSessionSparkApplicationSqlQueriesResponse> futureResponse) {
              PageContext<
                      SearchSessionSparkApplicationSqlQueriesRequest,
                      SearchSessionSparkApplicationSqlQueriesResponse,
                      SqlExecutionUiData>
                  pageContext =
                      PageContext.create(
                          callable,
                          SEARCH_SESSION_SPARK_APPLICATION_SQL_QUERIES_PAGE_STR_DESC,
                          request,
                          context);
              return SearchSessionSparkApplicationSqlQueriesPagedResponse.createAsync(
                  pageContext, futureResponse);
            }
          };

  private static final PagedListResponseFactory<
          SearchSessionSparkApplicationNativeSqlQueriesRequest,
          SearchSessionSparkApplicationNativeSqlQueriesResponse,
          SearchSessionSparkApplicationNativeSqlQueriesPagedResponse>
      SEARCH_SESSION_SPARK_APPLICATION_NATIVE_SQL_QUERIES_PAGE_STR_FACT =
          new PagedListResponseFactory<
              SearchSessionSparkApplicationNativeSqlQueriesRequest,
              SearchSessionSparkApplicationNativeSqlQueriesResponse,
              SearchSessionSparkApplicationNativeSqlQueriesPagedResponse>() {
            @Override
            public ApiFuture<SearchSessionSparkApplicationNativeSqlQueriesPagedResponse>
                getFuturePagedResponse(
                    UnaryCallable<
                            SearchSessionSparkApplicationNativeSqlQueriesRequest,
                            SearchSessionSparkApplicationNativeSqlQueriesResponse>
                        callable,
                    SearchSessionSparkApplicationNativeSqlQueriesRequest request,
                    ApiCallContext context,
                    ApiFuture<SearchSessionSparkApplicationNativeSqlQueriesResponse>
                        futureResponse) {
              PageContext<
                      SearchSessionSparkApplicationNativeSqlQueriesRequest,
                      SearchSessionSparkApplicationNativeSqlQueriesResponse,
                      NativeSqlExecutionUiData>
                  pageContext =
                      PageContext.create(
                          callable,
                          SEARCH_SESSION_SPARK_APPLICATION_NATIVE_SQL_QUERIES_PAGE_STR_DESC,
                          request,
                          context);
              return SearchSessionSparkApplicationNativeSqlQueriesPagedResponse.createAsync(
                  pageContext, futureResponse);
            }
          };

  /** Returns the object with the settings used for calls to createSession. */
  public UnaryCallSettings<CreateSessionRequest, Operation> createSessionSettings() {
    return createSessionSettings;
  }

  /** Returns the object with the settings used for calls to createSession. */
  public OperationCallSettings<CreateSessionRequest, Session, SessionOperationMetadata>
      createSessionOperationSettings() {
    return createSessionOperationSettings;
  }

  /** Returns the object with the settings used for calls to getSession. */
  public UnaryCallSettings<GetSessionRequest, Session> getSessionSettings() {
    return getSessionSettings;
  }

  /** Returns the object with the settings used for calls to listSessions. */
  public PagedCallSettings<ListSessionsRequest, ListSessionsResponse, ListSessionsPagedResponse>
      listSessionsSettings() {
    return listSessionsSettings;
  }

  /** Returns the object with the settings used for calls to terminateSession. */
  public UnaryCallSettings<TerminateSessionRequest, Operation> terminateSessionSettings() {
    return terminateSessionSettings;
  }

  /** Returns the object with the settings used for calls to terminateSession. */
  public OperationCallSettings<TerminateSessionRequest, Session, SessionOperationMetadata>
      terminateSessionOperationSettings() {
    return terminateSessionOperationSettings;
  }

  /** Returns the object with the settings used for calls to deleteSession. */
  public UnaryCallSettings<DeleteSessionRequest, Operation> deleteSessionSettings() {
    return deleteSessionSettings;
  }

  /** Returns the object with the settings used for calls to deleteSession. */
  public OperationCallSettings<DeleteSessionRequest, Session, SessionOperationMetadata>
      deleteSessionOperationSettings() {
    return deleteSessionOperationSettings;
  }

  /** Returns the object with the settings used for calls to searchSessionSparkApplications. */
  public PagedCallSettings<
          SearchSessionSparkApplicationsRequest,
          SearchSessionSparkApplicationsResponse,
          SearchSessionSparkApplicationsPagedResponse>
      searchSessionSparkApplicationsSettings() {
    return searchSessionSparkApplicationsSettings;
  }

  /** Returns the object with the settings used for calls to accessSessionSparkApplication. */
  public UnaryCallSettings<
          AccessSessionSparkApplicationRequest, AccessSessionSparkApplicationResponse>
      accessSessionSparkApplicationSettings() {
    return accessSessionSparkApplicationSettings;
  }

  /** Returns the object with the settings used for calls to searchSessionSparkApplicationJobs. */
  public PagedCallSettings<
          SearchSessionSparkApplicationJobsRequest,
          SearchSessionSparkApplicationJobsResponse,
          SearchSessionSparkApplicationJobsPagedResponse>
      searchSessionSparkApplicationJobsSettings() {
    return searchSessionSparkApplicationJobsSettings;
  }

  /** Returns the object with the settings used for calls to accessSessionSparkApplicationJob. */
  public UnaryCallSettings<
          AccessSessionSparkApplicationJobRequest, AccessSessionSparkApplicationJobResponse>
      accessSessionSparkApplicationJobSettings() {
    return accessSessionSparkApplicationJobSettings;
  }

  /** Returns the object with the settings used for calls to searchSessionSparkApplicationStages. */
  public PagedCallSettings<
          SearchSessionSparkApplicationStagesRequest,
          SearchSessionSparkApplicationStagesResponse,
          SearchSessionSparkApplicationStagesPagedResponse>
      searchSessionSparkApplicationStagesSettings() {
    return searchSessionSparkApplicationStagesSettings;
  }

  /**
   * Returns the object with the settings used for calls to
   * searchSessionSparkApplicationStageAttempts.
   */
  public PagedCallSettings<
          SearchSessionSparkApplicationStageAttemptsRequest,
          SearchSessionSparkApplicationStageAttemptsResponse,
          SearchSessionSparkApplicationStageAttemptsPagedResponse>
      searchSessionSparkApplicationStageAttemptsSettings() {
    return searchSessionSparkApplicationStageAttemptsSettings;
  }

  /**
   * Returns the object with the settings used for calls to
   * accessSessionSparkApplicationStageAttempt.
   */
  public UnaryCallSettings<
          AccessSessionSparkApplicationStageAttemptRequest,
          AccessSessionSparkApplicationStageAttemptResponse>
      accessSessionSparkApplicationStageAttemptSettings() {
    return accessSessionSparkApplicationStageAttemptSettings;
  }

  /**
   * Returns the object with the settings used for calls to
   * searchSessionSparkApplicationStageAttemptTasks.
   */
  public PagedCallSettings<
          SearchSessionSparkApplicationStageAttemptTasksRequest,
          SearchSessionSparkApplicationStageAttemptTasksResponse,
          SearchSessionSparkApplicationStageAttemptTasksPagedResponse>
      searchSessionSparkApplicationStageAttemptTasksSettings() {
    return searchSessionSparkApplicationStageAttemptTasksSettings;
  }

  /**
   * Returns the object with the settings used for calls to searchSessionSparkApplicationExecutors.
   */
  public PagedCallSettings<
          SearchSessionSparkApplicationExecutorsRequest,
          SearchSessionSparkApplicationExecutorsResponse,
          SearchSessionSparkApplicationExecutorsPagedResponse>
      searchSessionSparkApplicationExecutorsSettings() {
    return searchSessionSparkApplicationExecutorsSettings;
  }

  /**
   * Returns the object with the settings used for calls to
   * searchSessionSparkApplicationExecutorStageSummary.
   */
  public PagedCallSettings<
          SearchSessionSparkApplicationExecutorStageSummaryRequest,
          SearchSessionSparkApplicationExecutorStageSummaryResponse,
          SearchSessionSparkApplicationExecutorStageSummaryPagedResponse>
      searchSessionSparkApplicationExecutorStageSummarySettings() {
    return searchSessionSparkApplicationExecutorStageSummarySettings;
  }

  /**
   * Returns the object with the settings used for calls to searchSessionSparkApplicationSqlQueries.
   */
  public PagedCallSettings<
          SearchSessionSparkApplicationSqlQueriesRequest,
          SearchSessionSparkApplicationSqlQueriesResponse,
          SearchSessionSparkApplicationSqlQueriesPagedResponse>
      searchSessionSparkApplicationSqlQueriesSettings() {
    return searchSessionSparkApplicationSqlQueriesSettings;
  }

  /**
   * Returns the object with the settings used for calls to accessSessionSparkApplicationSqlQuery.
   */
  public UnaryCallSettings<
          AccessSessionSparkApplicationSqlQueryRequest,
          AccessSessionSparkApplicationSqlQueryResponse>
      accessSessionSparkApplicationSqlQuerySettings() {
    return accessSessionSparkApplicationSqlQuerySettings;
  }

  /**
   * Returns the object with the settings used for calls to
   * accessSessionSparkApplicationSqlSparkPlanGraph.
   */
  public UnaryCallSettings<
          AccessSessionSparkApplicationSqlSparkPlanGraphRequest,
          AccessSessionSparkApplicationSqlSparkPlanGraphResponse>
      accessSessionSparkApplicationSqlSparkPlanGraphSettings() {
    return accessSessionSparkApplicationSqlSparkPlanGraphSettings;
  }

  /**
   * Returns the object with the settings used for calls to
   * accessSessionSparkApplicationStageRddOperationGraph.
   */
  public UnaryCallSettings<
          AccessSessionSparkApplicationStageRddOperationGraphRequest,
          AccessSessionSparkApplicationStageRddOperationGraphResponse>
      accessSessionSparkApplicationStageRddOperationGraphSettings() {
    return accessSessionSparkApplicationStageRddOperationGraphSettings;
  }

  /**
   * Returns the object with the settings used for calls to
   * accessSessionSparkApplicationEnvironmentInfo.
   */
  public UnaryCallSettings<
          AccessSessionSparkApplicationEnvironmentInfoRequest,
          AccessSessionSparkApplicationEnvironmentInfoResponse>
      accessSessionSparkApplicationEnvironmentInfoSettings() {
    return accessSessionSparkApplicationEnvironmentInfoSettings;
  }

  /**
   * Returns the object with the settings used for calls to summarizeSessionSparkApplicationJobs.
   */
  public UnaryCallSettings<
          SummarizeSessionSparkApplicationJobsRequest, SummarizeSessionSparkApplicationJobsResponse>
      summarizeSessionSparkApplicationJobsSettings() {
    return summarizeSessionSparkApplicationJobsSettings;
  }

  /**
   * Returns the object with the settings used for calls to summarizeSessionSparkApplicationStages.
   */
  public UnaryCallSettings<
          SummarizeSessionSparkApplicationStagesRequest,
          SummarizeSessionSparkApplicationStagesResponse>
      summarizeSessionSparkApplicationStagesSettings() {
    return summarizeSessionSparkApplicationStagesSettings;
  }

  /**
   * Returns the object with the settings used for calls to
   * summarizeSessionSparkApplicationStageAttemptTasks.
   */
  public UnaryCallSettings<
          SummarizeSessionSparkApplicationStageAttemptTasksRequest,
          SummarizeSessionSparkApplicationStageAttemptTasksResponse>
      summarizeSessionSparkApplicationStageAttemptTasksSettings() {
    return summarizeSessionSparkApplicationStageAttemptTasksSettings;
  }

  /**
   * Returns the object with the settings used for calls to
   * summarizeSessionSparkApplicationExecutors.
   */
  public UnaryCallSettings<
          SummarizeSessionSparkApplicationExecutorsRequest,
          SummarizeSessionSparkApplicationExecutorsResponse>
      summarizeSessionSparkApplicationExecutorsSettings() {
    return summarizeSessionSparkApplicationExecutorsSettings;
  }

  /**
   * Returns the object with the settings used for calls to
   * searchSessionSparkApplicationNativeSqlQueries.
   */
  public PagedCallSettings<
          SearchSessionSparkApplicationNativeSqlQueriesRequest,
          SearchSessionSparkApplicationNativeSqlQueriesResponse,
          SearchSessionSparkApplicationNativeSqlQueriesPagedResponse>
      searchSessionSparkApplicationNativeSqlQueriesSettings() {
    return searchSessionSparkApplicationNativeSqlQueriesSettings;
  }

  /**
   * Returns the object with the settings used for calls to
   * accessSessionSparkApplicationNativeSqlQuery.
   */
  public UnaryCallSettings<
          AccessSessionSparkApplicationNativeSqlQueryRequest,
          AccessSessionSparkApplicationNativeSqlQueryResponse>
      accessSessionSparkApplicationNativeSqlQuerySettings() {
    return accessSessionSparkApplicationNativeSqlQuerySettings;
  }

  /**
   * Returns the object with the settings used for calls to
   * accessSessionSparkApplicationNativeBuildInfo.
   */
  public UnaryCallSettings<
          AccessSessionSparkApplicationNativeBuildInfoRequest,
          AccessSessionSparkApplicationNativeBuildInfoResponse>
      accessSessionSparkApplicationNativeBuildInfoSettings() {
    return accessSessionSparkApplicationNativeBuildInfoSettings;
  }

  /** Returns the object with the settings used for calls to setIamPolicy. */
  public UnaryCallSettings<SetIamPolicyRequest, Policy> setIamPolicySettings() {
    return setIamPolicySettings;
  }

  /** Returns the object with the settings used for calls to getIamPolicy. */
  public UnaryCallSettings<GetIamPolicyRequest, Policy> getIamPolicySettings() {
    return getIamPolicySettings;
  }

  /** Returns the object with the settings used for calls to testIamPermissions. */
  public UnaryCallSettings<TestIamPermissionsRequest, TestIamPermissionsResponse>
      testIamPermissionsSettings() {
    return testIamPermissionsSettings;
  }

  public SessionControllerStub createStub() throws IOException {
    if (getTransportChannelProvider()
        .getTransportName()
        .equals(GrpcTransportChannel.getGrpcTransportName())) {
      return GrpcSessionControllerStub.create(this);
    }
    if (getTransportChannelProvider()
        .getTransportName()
        .equals(HttpJsonTransportChannel.getHttpJsonTransportName())) {
      return HttpJsonSessionControllerStub.create(this);
    }
    throw new UnsupportedOperationException(
        String.format(
            "Transport not supported: %s", getTransportChannelProvider().getTransportName()));
  }

  /** Returns the default service name. */
  @Override
  public String getServiceName() {
    return "dataproc";
  }

  /** Returns a builder for the default ExecutorProvider for this service. */
  public static InstantiatingExecutorProvider.Builder defaultExecutorProviderBuilder() {
    return InstantiatingExecutorProvider.newBuilder();
  }

  /** Returns the default service endpoint. */
  @ObsoleteApi("Use getEndpoint() instead")
  public static String getDefaultEndpoint() {
    return "dataproc.googleapis.com:443";
  }

  /** Returns the default mTLS service endpoint. */
  public static String getDefaultMtlsEndpoint() {
    return "dataproc.mtls.googleapis.com:443";
  }

  /** Returns the default service scopes. */
  public static List<String> getDefaultServiceScopes() {
    return DEFAULT_SERVICE_SCOPES;
  }

  /** Returns a builder for the default credentials for this service. */
  public static GoogleCredentialsProvider.Builder defaultCredentialsProviderBuilder() {
    return GoogleCredentialsProvider.newBuilder()
        .setScopesToApply(DEFAULT_SERVICE_SCOPES)
        .setUseJwtAccessWithScope(true);
  }

  /** Returns a builder for the default gRPC ChannelProvider for this service. */
  public static InstantiatingGrpcChannelProvider.Builder defaultGrpcTransportProviderBuilder() {
    return InstantiatingGrpcChannelProvider.newBuilder()
        .setMaxInboundMessageSize(Integer.MAX_VALUE);
  }

  /** Returns a builder for the default REST ChannelProvider for this service. */
  @BetaApi
  public static InstantiatingHttpJsonChannelProvider.Builder
      defaultHttpJsonTransportProviderBuilder() {
    return InstantiatingHttpJsonChannelProvider.newBuilder();
  }

  public static TransportChannelProvider defaultTransportChannelProvider() {
    return defaultGrpcTransportProviderBuilder().build();
  }

  public static ApiClientHeaderProvider.Builder defaultGrpcApiClientHeaderProviderBuilder() {
    return ApiClientHeaderProvider.newBuilder()
        .setGeneratedLibToken(
            "gapic", GaxProperties.getLibraryVersion(SessionControllerStubSettings.class))
        .setTransportToken(
            GaxGrpcProperties.getGrpcTokenName(), GaxGrpcProperties.getGrpcVersion());
  }

  public static ApiClientHeaderProvider.Builder defaultHttpJsonApiClientHeaderProviderBuilder() {
    return ApiClientHeaderProvider.newBuilder()
        .setGeneratedLibToken(
            "gapic", GaxProperties.getLibraryVersion(SessionControllerStubSettings.class))
        .setTransportToken(
            GaxHttpJsonProperties.getHttpJsonTokenName(),
            GaxHttpJsonProperties.getHttpJsonVersion());
  }

  public static ApiClientHeaderProvider.Builder defaultApiClientHeaderProviderBuilder() {
    return SessionControllerStubSettings.defaultGrpcApiClientHeaderProviderBuilder();
  }

  /** Returns a new gRPC builder for this class. */
  public static Builder newBuilder() {
    return Builder.createDefault();
  }

  /** Returns a new REST builder for this class. */
  public static Builder newHttpJsonBuilder() {
    return Builder.createHttpJsonDefault();
  }

  /** Returns a new builder for this class. */
  public static Builder newBuilder(@Nullable ClientContext clientContext) {
    return new Builder(clientContext);
  }

  /** Returns a builder containing all the values of this settings class. */
  public Builder toBuilder() {
    return new Builder(this);
  }

  protected SessionControllerStubSettings(Builder settingsBuilder) throws IOException {
    super(settingsBuilder);

    createSessionSettings = settingsBuilder.createSessionSettings().build();
    createSessionOperationSettings = settingsBuilder.createSessionOperationSettings().build();
    getSessionSettings = settingsBuilder.getSessionSettings().build();
    listSessionsSettings = settingsBuilder.listSessionsSettings().build();
    terminateSessionSettings = settingsBuilder.terminateSessionSettings().build();
    terminateSessionOperationSettings = settingsBuilder.terminateSessionOperationSettings().build();
    deleteSessionSettings = settingsBuilder.deleteSessionSettings().build();
    deleteSessionOperationSettings = settingsBuilder.deleteSessionOperationSettings().build();
    searchSessionSparkApplicationsSettings =
        settingsBuilder.searchSessionSparkApplicationsSettings().build();
    accessSessionSparkApplicationSettings =
        settingsBuilder.accessSessionSparkApplicationSettings().build();
    searchSessionSparkApplicationJobsSettings =
        settingsBuilder.searchSessionSparkApplicationJobsSettings().build();
    accessSessionSparkApplicationJobSettings =
        settingsBuilder.accessSessionSparkApplicationJobSettings().build();
    searchSessionSparkApplicationStagesSettings =
        settingsBuilder.searchSessionSparkApplicationStagesSettings().build();
    searchSessionSparkApplicationStageAttemptsSettings =
        settingsBuilder.searchSessionSparkApplicationStageAttemptsSettings().build();
    accessSessionSparkApplicationStageAttemptSettings =
        settingsBuilder.accessSessionSparkApplicationStageAttemptSettings().build();
    searchSessionSparkApplicationStageAttemptTasksSettings =
        settingsBuilder.searchSessionSparkApplicationStageAttemptTasksSettings().build();
    searchSessionSparkApplicationExecutorsSettings =
        settingsBuilder.searchSessionSparkApplicationExecutorsSettings().build();
    searchSessionSparkApplicationExecutorStageSummarySettings =
        settingsBuilder.searchSessionSparkApplicationExecutorStageSummarySettings().build();
    searchSessionSparkApplicationSqlQueriesSettings =
        settingsBuilder.searchSessionSparkApplicationSqlQueriesSettings().build();
    accessSessionSparkApplicationSqlQuerySettings =
        settingsBuilder.accessSessionSparkApplicationSqlQuerySettings().build();
    accessSessionSparkApplicationSqlSparkPlanGraphSettings =
        settingsBuilder.accessSessionSparkApplicationSqlSparkPlanGraphSettings().build();
    accessSessionSparkApplicationStageRddOperationGraphSettings =
        settingsBuilder.accessSessionSparkApplicationStageRddOperationGraphSettings().build();
    accessSessionSparkApplicationEnvironmentInfoSettings =
        settingsBuilder.accessSessionSparkApplicationEnvironmentInfoSettings().build();
    summarizeSessionSparkApplicationJobsSettings =
        settingsBuilder.summarizeSessionSparkApplicationJobsSettings().build();
    summarizeSessionSparkApplicationStagesSettings =
        settingsBuilder.summarizeSessionSparkApplicationStagesSettings().build();
    summarizeSessionSparkApplicationStageAttemptTasksSettings =
        settingsBuilder.summarizeSessionSparkApplicationStageAttemptTasksSettings().build();
    summarizeSessionSparkApplicationExecutorsSettings =
        settingsBuilder.summarizeSessionSparkApplicationExecutorsSettings().build();
    searchSessionSparkApplicationNativeSqlQueriesSettings =
        settingsBuilder.searchSessionSparkApplicationNativeSqlQueriesSettings().build();
    accessSessionSparkApplicationNativeSqlQuerySettings =
        settingsBuilder.accessSessionSparkApplicationNativeSqlQuerySettings().build();
    accessSessionSparkApplicationNativeBuildInfoSettings =
        settingsBuilder.accessSessionSparkApplicationNativeBuildInfoSettings().build();
    setIamPolicySettings = settingsBuilder.setIamPolicySettings().build();
    getIamPolicySettings = settingsBuilder.getIamPolicySettings().build();
    testIamPermissionsSettings = settingsBuilder.testIamPermissionsSettings().build();
  }

  @Override
  protected LibraryMetadata getLibraryMetadata() {
    return LibraryMetadata.newBuilder()
        .setArtifactName("com.google.cloud:google-cloud-dataproc")
        .setRepository("googleapis/google-cloud-java")
        .setVersion(Version.VERSION)
        .build();
  }

  /** Builder for SessionControllerStubSettings. */
  public static class Builder extends StubSettings.Builder<SessionControllerStubSettings, Builder> {
    private final ImmutableList<UnaryCallSettings.Builder<?, ?>> unaryMethodSettingsBuilders;
    private final UnaryCallSettings.Builder<CreateSessionRequest, Operation> createSessionSettings;
    private final OperationCallSettings.Builder<
            CreateSessionRequest, Session, SessionOperationMetadata>
        createSessionOperationSettings;
    private final UnaryCallSettings.Builder<GetSessionRequest, Session> getSessionSettings;
    private final PagedCallSettings.Builder<
            ListSessionsRequest, ListSessionsResponse, ListSessionsPagedResponse>
        listSessionsSettings;
    private final UnaryCallSettings.Builder<TerminateSessionRequest, Operation>
        terminateSessionSettings;
    private final OperationCallSettings.Builder<
            TerminateSessionRequest, Session, SessionOperationMetadata>
        terminateSessionOperationSettings;
    private final UnaryCallSettings.Builder<DeleteSessionRequest, Operation> deleteSessionSettings;
    private final OperationCallSettings.Builder<
            DeleteSessionRequest, Session, SessionOperationMetadata>
        deleteSessionOperationSettings;
    private final PagedCallSettings.Builder<
            SearchSessionSparkApplicationsRequest,
            SearchSessionSparkApplicationsResponse,
            SearchSessionSparkApplicationsPagedResponse>
        searchSessionSparkApplicationsSettings;
    private final UnaryCallSettings.Builder<
            AccessSessionSparkApplicationRequest, AccessSessionSparkApplicationResponse>
        accessSessionSparkApplicationSettings;
    private final PagedCallSettings.Builder<
            SearchSessionSparkApplicationJobsRequest,
            SearchSessionSparkApplicationJobsResponse,
            SearchSessionSparkApplicationJobsPagedResponse>
        searchSessionSparkApplicationJobsSettings;
    private final UnaryCallSettings.Builder<
            AccessSessionSparkApplicationJobRequest, AccessSessionSparkApplicationJobResponse>
        accessSessionSparkApplicationJobSettings;
    private final PagedCallSettings.Builder<
            SearchSessionSparkApplicationStagesRequest,
            SearchSessionSparkApplicationStagesResponse,
            SearchSessionSparkApplicationStagesPagedResponse>
        searchSessionSparkApplicationStagesSettings;
    private final PagedCallSettings.Builder<
            SearchSessionSparkApplicationStageAttemptsRequest,
            SearchSessionSparkApplicationStageAttemptsResponse,
            SearchSessionSparkApplicationStageAttemptsPagedResponse>
        searchSessionSparkApplicationStageAttemptsSettings;
    private final UnaryCallSettings.Builder<
            AccessSessionSparkApplicationStageAttemptRequest,
            AccessSessionSparkApplicationStageAttemptResponse>
        accessSessionSparkApplicationStageAttemptSettings;
    private final PagedCallSettings.Builder<
            SearchSessionSparkApplicationStageAttemptTasksRequest,
            SearchSessionSparkApplicationStageAttemptTasksResponse,
            SearchSessionSparkApplicationStageAttemptTasksPagedResponse>
        searchSessionSparkApplicationStageAttemptTasksSettings;
    private final PagedCallSettings.Builder<
            SearchSessionSparkApplicationExecutorsRequest,
            SearchSessionSparkApplicationExecutorsResponse,
            SearchSessionSparkApplicationExecutorsPagedResponse>
        searchSessionSparkApplicationExecutorsSettings;
    private final PagedCallSettings.Builder<
            SearchSessionSparkApplicationExecutorStageSummaryRequest,
            SearchSessionSparkApplicationExecutorStageSummaryResponse,
            SearchSessionSparkApplicationExecutorStageSummaryPagedResponse>
        searchSessionSparkApplicationExecutorStageSummarySettings;
    private final PagedCallSettings.Builder<
            SearchSessionSparkApplicationSqlQueriesRequest,
            SearchSessionSparkApplicationSqlQueriesResponse,
            SearchSessionSparkApplicationSqlQueriesPagedResponse>
        searchSessionSparkApplicationSqlQueriesSettings;
    private final UnaryCallSettings.Builder<
            AccessSessionSparkApplicationSqlQueryRequest,
            AccessSessionSparkApplicationSqlQueryResponse>
        accessSessionSparkApplicationSqlQuerySettings;
    private final UnaryCallSettings.Builder<
            AccessSessionSparkApplicationSqlSparkPlanGraphRequest,
            AccessSessionSparkApplicationSqlSparkPlanGraphResponse>
        accessSessionSparkApplicationSqlSparkPlanGraphSettings;
    private final UnaryCallSettings.Builder<
            AccessSessionSparkApplicationStageRddOperationGraphRequest,
            AccessSessionSparkApplicationStageRddOperationGraphResponse>
        accessSessionSparkApplicationStageRddOperationGraphSettings;
    private final UnaryCallSettings.Builder<
            AccessSessionSparkApplicationEnvironmentInfoRequest,
            AccessSessionSparkApplicationEnvironmentInfoResponse>
        accessSessionSparkApplicationEnvironmentInfoSettings;
    private final UnaryCallSettings.Builder<
            SummarizeSessionSparkApplicationJobsRequest,
            SummarizeSessionSparkApplicationJobsResponse>
        summarizeSessionSparkApplicationJobsSettings;
    private final UnaryCallSettings.Builder<
            SummarizeSessionSparkApplicationStagesRequest,
            SummarizeSessionSparkApplicationStagesResponse>
        summarizeSessionSparkApplicationStagesSettings;
    private final UnaryCallSettings.Builder<
            SummarizeSessionSparkApplicationStageAttemptTasksRequest,
            SummarizeSessionSparkApplicationStageAttemptTasksResponse>
        summarizeSessionSparkApplicationStageAttemptTasksSettings;
    private final UnaryCallSettings.Builder<
            SummarizeSessionSparkApplicationExecutorsRequest,
            SummarizeSessionSparkApplicationExecutorsResponse>
        summarizeSessionSparkApplicationExecutorsSettings;
    private final PagedCallSettings.Builder<
            SearchSessionSparkApplicationNativeSqlQueriesRequest,
            SearchSessionSparkApplicationNativeSqlQueriesResponse,
            SearchSessionSparkApplicationNativeSqlQueriesPagedResponse>
        searchSessionSparkApplicationNativeSqlQueriesSettings;
    private final UnaryCallSettings.Builder<
            AccessSessionSparkApplicationNativeSqlQueryRequest,
            AccessSessionSparkApplicationNativeSqlQueryResponse>
        accessSessionSparkApplicationNativeSqlQuerySettings;
    private final UnaryCallSettings.Builder<
            AccessSessionSparkApplicationNativeBuildInfoRequest,
            AccessSessionSparkApplicationNativeBuildInfoResponse>
        accessSessionSparkApplicationNativeBuildInfoSettings;
    private final UnaryCallSettings.Builder<SetIamPolicyRequest, Policy> setIamPolicySettings;
    private final UnaryCallSettings.Builder<GetIamPolicyRequest, Policy> getIamPolicySettings;
    private final UnaryCallSettings.Builder<TestIamPermissionsRequest, TestIamPermissionsResponse>
        testIamPermissionsSettings;
    private static final ImmutableMap<String, ImmutableSet<StatusCode.Code>>
        RETRYABLE_CODE_DEFINITIONS;

    static {
      ImmutableMap.Builder<String, ImmutableSet<StatusCode.Code>> definitions =
          ImmutableMap.builder();
      definitions.put("no_retry_codes", ImmutableSet.copyOf(Lists.<StatusCode.Code>newArrayList()));
      RETRYABLE_CODE_DEFINITIONS = definitions.build();
    }

    private static final ImmutableMap<String, RetrySettings> RETRY_PARAM_DEFINITIONS;

    static {
      ImmutableMap.Builder<String, RetrySettings> definitions = ImmutableMap.builder();
      RetrySettings settings = null;
      settings = RetrySettings.newBuilder().setRpcTimeoutMultiplier(1.0).build();
      definitions.put("no_retry_params", settings);
      RETRY_PARAM_DEFINITIONS = definitions.build();
    }

    protected Builder() {
      this(((ClientContext) null));
    }

    protected Builder(@Nullable ClientContext clientContext) {
      super(clientContext);

      createSessionSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      createSessionOperationSettings = OperationCallSettings.newBuilder();
      getSessionSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      listSessionsSettings = PagedCallSettings.newBuilder(LIST_SESSIONS_PAGE_STR_FACT);
      terminateSessionSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      terminateSessionOperationSettings = OperationCallSettings.newBuilder();
      deleteSessionSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      deleteSessionOperationSettings = OperationCallSettings.newBuilder();
      searchSessionSparkApplicationsSettings =
          PagedCallSettings.newBuilder(SEARCH_SESSION_SPARK_APPLICATIONS_PAGE_STR_FACT);
      accessSessionSparkApplicationSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      searchSessionSparkApplicationJobsSettings =
          PagedCallSettings.newBuilder(SEARCH_SESSION_SPARK_APPLICATION_JOBS_PAGE_STR_FACT);
      accessSessionSparkApplicationJobSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      searchSessionSparkApplicationStagesSettings =
          PagedCallSettings.newBuilder(SEARCH_SESSION_SPARK_APPLICATION_STAGES_PAGE_STR_FACT);
      searchSessionSparkApplicationStageAttemptsSettings =
          PagedCallSettings.newBuilder(
              SEARCH_SESSION_SPARK_APPLICATION_STAGE_ATTEMPTS_PAGE_STR_FACT);
      accessSessionSparkApplicationStageAttemptSettings =
          UnaryCallSettings.newUnaryCallSettingsBuilder();
      searchSessionSparkApplicationStageAttemptTasksSettings =
          PagedCallSettings.newBuilder(
              SEARCH_SESSION_SPARK_APPLICATION_STAGE_ATTEMPT_TASKS_PAGE_STR_FACT);
      searchSessionSparkApplicationExecutorsSettings =
          PagedCallSettings.newBuilder(SEARCH_SESSION_SPARK_APPLICATION_EXECUTORS_PAGE_STR_FACT);
      searchSessionSparkApplicationExecutorStageSummarySettings =
          PagedCallSettings.newBuilder(
              SEARCH_SESSION_SPARK_APPLICATION_EXECUTOR_STAGE_SUMMARY_PAGE_STR_FACT);
      searchSessionSparkApplicationSqlQueriesSettings =
          PagedCallSettings.newBuilder(SEARCH_SESSION_SPARK_APPLICATION_SQL_QUERIES_PAGE_STR_FACT);
      accessSessionSparkApplicationSqlQuerySettings =
          UnaryCallSettings.newUnaryCallSettingsBuilder();
      accessSessionSparkApplicationSqlSparkPlanGraphSettings =
          UnaryCallSettings.newUnaryCallSettingsBuilder();
      accessSessionSparkApplicationStageRddOperationGraphSettings =
          UnaryCallSettings.newUnaryCallSettingsBuilder();
      accessSessionSparkApplicationEnvironmentInfoSettings =
          UnaryCallSettings.newUnaryCallSettingsBuilder();
      summarizeSessionSparkApplicationJobsSettings =
          UnaryCallSettings.newUnaryCallSettingsBuilder();
      summarizeSessionSparkApplicationStagesSettings =
          UnaryCallSettings.newUnaryCallSettingsBuilder();
      summarizeSessionSparkApplicationStageAttemptTasksSettings =
          UnaryCallSettings.newUnaryCallSettingsBuilder();
      summarizeSessionSparkApplicationExecutorsSettings =
          UnaryCallSettings.newUnaryCallSettingsBuilder();
      searchSessionSparkApplicationNativeSqlQueriesSettings =
          PagedCallSettings.newBuilder(
              SEARCH_SESSION_SPARK_APPLICATION_NATIVE_SQL_QUERIES_PAGE_STR_FACT);
      accessSessionSparkApplicationNativeSqlQuerySettings =
          UnaryCallSettings.newUnaryCallSettingsBuilder();
      accessSessionSparkApplicationNativeBuildInfoSettings =
          UnaryCallSettings.newUnaryCallSettingsBuilder();
      setIamPolicySettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      getIamPolicySettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      testIamPermissionsSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();

      unaryMethodSettingsBuilders =
          ImmutableList.<UnaryCallSettings.Builder<?, ?>>of(
              createSessionSettings,
              getSessionSettings,
              listSessionsSettings,
              terminateSessionSettings,
              deleteSessionSettings,
              searchSessionSparkApplicationsSettings,
              accessSessionSparkApplicationSettings,
              searchSessionSparkApplicationJobsSettings,
              accessSessionSparkApplicationJobSettings,
              searchSessionSparkApplicationStagesSettings,
              searchSessionSparkApplicationStageAttemptsSettings,
              accessSessionSparkApplicationStageAttemptSettings,
              searchSessionSparkApplicationStageAttemptTasksSettings,
              searchSessionSparkApplicationExecutorsSettings,
              searchSessionSparkApplicationExecutorStageSummarySettings,
              searchSessionSparkApplicationSqlQueriesSettings,
              accessSessionSparkApplicationSqlQuerySettings,
              accessSessionSparkApplicationSqlSparkPlanGraphSettings,
              accessSessionSparkApplicationStageRddOperationGraphSettings,
              accessSessionSparkApplicationEnvironmentInfoSettings,
              summarizeSessionSparkApplicationJobsSettings,
              summarizeSessionSparkApplicationStagesSettings,
              summarizeSessionSparkApplicationStageAttemptTasksSettings,
              summarizeSessionSparkApplicationExecutorsSettings,
              searchSessionSparkApplicationNativeSqlQueriesSettings,
              accessSessionSparkApplicationNativeSqlQuerySettings,
              accessSessionSparkApplicationNativeBuildInfoSettings,
              setIamPolicySettings,
              getIamPolicySettings,
              testIamPermissionsSettings);
      initDefaults(this);
    }

    protected Builder(SessionControllerStubSettings settings) {
      super(settings);

      createSessionSettings = settings.createSessionSettings.toBuilder();
      createSessionOperationSettings = settings.createSessionOperationSettings.toBuilder();
      getSessionSettings = settings.getSessionSettings.toBuilder();
      listSessionsSettings = settings.listSessionsSettings.toBuilder();
      terminateSessionSettings = settings.terminateSessionSettings.toBuilder();
      terminateSessionOperationSettings = settings.terminateSessionOperationSettings.toBuilder();
      deleteSessionSettings = settings.deleteSessionSettings.toBuilder();
      deleteSessionOperationSettings = settings.deleteSessionOperationSettings.toBuilder();
      searchSessionSparkApplicationsSettings =
          settings.searchSessionSparkApplicationsSettings.toBuilder();
      accessSessionSparkApplicationSettings =
          settings.accessSessionSparkApplicationSettings.toBuilder();
      searchSessionSparkApplicationJobsSettings =
          settings.searchSessionSparkApplicationJobsSettings.toBuilder();
      accessSessionSparkApplicationJobSettings =
          settings.accessSessionSparkApplicationJobSettings.toBuilder();
      searchSessionSparkApplicationStagesSettings =
          settings.searchSessionSparkApplicationStagesSettings.toBuilder();
      searchSessionSparkApplicationStageAttemptsSettings =
          settings.searchSessionSparkApplicationStageAttemptsSettings.toBuilder();
      accessSessionSparkApplicationStageAttemptSettings =
          settings.accessSessionSparkApplicationStageAttemptSettings.toBuilder();
      searchSessionSparkApplicationStageAttemptTasksSettings =
          settings.searchSessionSparkApplicationStageAttemptTasksSettings.toBuilder();
      searchSessionSparkApplicationExecutorsSettings =
          settings.searchSessionSparkApplicationExecutorsSettings.toBuilder();
      searchSessionSparkApplicationExecutorStageSummarySettings =
          settings.searchSessionSparkApplicationExecutorStageSummarySettings.toBuilder();
      searchSessionSparkApplicationSqlQueriesSettings =
          settings.searchSessionSparkApplicationSqlQueriesSettings.toBuilder();
      accessSessionSparkApplicationSqlQuerySettings =
          settings.accessSessionSparkApplicationSqlQuerySettings.toBuilder();
      accessSessionSparkApplicationSqlSparkPlanGraphSettings =
          settings.accessSessionSparkApplicationSqlSparkPlanGraphSettings.toBuilder();
      accessSessionSparkApplicationStageRddOperationGraphSettings =
          settings.accessSessionSparkApplicationStageRddOperationGraphSettings.toBuilder();
      accessSessionSparkApplicationEnvironmentInfoSettings =
          settings.accessSessionSparkApplicationEnvironmentInfoSettings.toBuilder();
      summarizeSessionSparkApplicationJobsSettings =
          settings.summarizeSessionSparkApplicationJobsSettings.toBuilder();
      summarizeSessionSparkApplicationStagesSettings =
          settings.summarizeSessionSparkApplicationStagesSettings.toBuilder();
      summarizeSessionSparkApplicationStageAttemptTasksSettings =
          settings.summarizeSessionSparkApplicationStageAttemptTasksSettings.toBuilder();
      summarizeSessionSparkApplicationExecutorsSettings =
          settings.summarizeSessionSparkApplicationExecutorsSettings.toBuilder();
      searchSessionSparkApplicationNativeSqlQueriesSettings =
          settings.searchSessionSparkApplicationNativeSqlQueriesSettings.toBuilder();
      accessSessionSparkApplicationNativeSqlQuerySettings =
          settings.accessSessionSparkApplicationNativeSqlQuerySettings.toBuilder();
      accessSessionSparkApplicationNativeBuildInfoSettings =
          settings.accessSessionSparkApplicationNativeBuildInfoSettings.toBuilder();
      setIamPolicySettings = settings.setIamPolicySettings.toBuilder();
      getIamPolicySettings = settings.getIamPolicySettings.toBuilder();
      testIamPermissionsSettings = settings.testIamPermissionsSettings.toBuilder();

      unaryMethodSettingsBuilders =
          ImmutableList.<UnaryCallSettings.Builder<?, ?>>of(
              createSessionSettings,
              getSessionSettings,
              listSessionsSettings,
              terminateSessionSettings,
              deleteSessionSettings,
              searchSessionSparkApplicationsSettings,
              accessSessionSparkApplicationSettings,
              searchSessionSparkApplicationJobsSettings,
              accessSessionSparkApplicationJobSettings,
              searchSessionSparkApplicationStagesSettings,
              searchSessionSparkApplicationStageAttemptsSettings,
              accessSessionSparkApplicationStageAttemptSettings,
              searchSessionSparkApplicationStageAttemptTasksSettings,
              searchSessionSparkApplicationExecutorsSettings,
              searchSessionSparkApplicationExecutorStageSummarySettings,
              searchSessionSparkApplicationSqlQueriesSettings,
              accessSessionSparkApplicationSqlQuerySettings,
              accessSessionSparkApplicationSqlSparkPlanGraphSettings,
              accessSessionSparkApplicationStageRddOperationGraphSettings,
              accessSessionSparkApplicationEnvironmentInfoSettings,
              summarizeSessionSparkApplicationJobsSettings,
              summarizeSessionSparkApplicationStagesSettings,
              summarizeSessionSparkApplicationStageAttemptTasksSettings,
              summarizeSessionSparkApplicationExecutorsSettings,
              searchSessionSparkApplicationNativeSqlQueriesSettings,
              accessSessionSparkApplicationNativeSqlQuerySettings,
              accessSessionSparkApplicationNativeBuildInfoSettings,
              setIamPolicySettings,
              getIamPolicySettings,
              testIamPermissionsSettings);
    }

    private static Builder createDefault() {
      Builder builder = new Builder(((ClientContext) null));

      builder.setTransportChannelProvider(defaultTransportChannelProvider());
      builder.setCredentialsProvider(defaultCredentialsProviderBuilder().build());
      builder.setInternalHeaderProvider(defaultApiClientHeaderProviderBuilder().build());
      builder.setMtlsEndpoint(getDefaultMtlsEndpoint());
      builder.setSwitchToMtlsEndpointAllowed(true);

      return initDefaults(builder);
    }

    private static Builder createHttpJsonDefault() {
      Builder builder = new Builder(((ClientContext) null));

      builder.setTransportChannelProvider(defaultHttpJsonTransportProviderBuilder().build());
      builder.setCredentialsProvider(defaultCredentialsProviderBuilder().build());
      builder.setInternalHeaderProvider(defaultHttpJsonApiClientHeaderProviderBuilder().build());
      builder.setMtlsEndpoint(getDefaultMtlsEndpoint());
      builder.setSwitchToMtlsEndpointAllowed(true);

      return initDefaults(builder);
    }

    private static Builder initDefaults(Builder builder) {
      builder
          .createSessionSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .getSessionSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .listSessionsSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .terminateSessionSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .deleteSessionSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .searchSessionSparkApplicationsSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .accessSessionSparkApplicationSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .searchSessionSparkApplicationJobsSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .accessSessionSparkApplicationJobSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .searchSessionSparkApplicationStagesSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .searchSessionSparkApplicationStageAttemptsSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .accessSessionSparkApplicationStageAttemptSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .searchSessionSparkApplicationStageAttemptTasksSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .searchSessionSparkApplicationExecutorsSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .searchSessionSparkApplicationExecutorStageSummarySettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .searchSessionSparkApplicationSqlQueriesSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .accessSessionSparkApplicationSqlQuerySettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .accessSessionSparkApplicationSqlSparkPlanGraphSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .accessSessionSparkApplicationStageRddOperationGraphSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .accessSessionSparkApplicationEnvironmentInfoSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .summarizeSessionSparkApplicationJobsSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .summarizeSessionSparkApplicationStagesSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .summarizeSessionSparkApplicationStageAttemptTasksSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .summarizeSessionSparkApplicationExecutorsSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .searchSessionSparkApplicationNativeSqlQueriesSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .accessSessionSparkApplicationNativeSqlQuerySettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .accessSessionSparkApplicationNativeBuildInfoSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .setIamPolicySettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .getIamPolicySettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .testIamPermissionsSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .createSessionOperationSettings()
          .setInitialCallSettings(
              UnaryCallSettings
                  .<CreateSessionRequest, OperationSnapshot>newUnaryCallSettingsBuilder()
                  .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
                  .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"))
                  .build())
          .setResponseTransformer(
              ProtoOperationTransformers.ResponseTransformer.create(Session.class))
          .setMetadataTransformer(
              ProtoOperationTransformers.MetadataTransformer.create(SessionOperationMetadata.class))
          .setPollingAlgorithm(
              OperationTimedPollAlgorithm.create(
                  RetrySettings.newBuilder()
                      .setInitialRetryDelayDuration(Duration.ofMillis(5000L))
                      .setRetryDelayMultiplier(1.5)
                      .setMaxRetryDelayDuration(Duration.ofMillis(45000L))
                      .setInitialRpcTimeoutDuration(Duration.ZERO)
                      .setRpcTimeoutMultiplier(1.0)
                      .setMaxRpcTimeoutDuration(Duration.ZERO)
                      .setTotalTimeoutDuration(Duration.ofMillis(300000L))
                      .build()));

      builder
          .terminateSessionOperationSettings()
          .setInitialCallSettings(
              UnaryCallSettings
                  .<TerminateSessionRequest, OperationSnapshot>newUnaryCallSettingsBuilder()
                  .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
                  .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"))
                  .build())
          .setResponseTransformer(
              ProtoOperationTransformers.ResponseTransformer.create(Session.class))
          .setMetadataTransformer(
              ProtoOperationTransformers.MetadataTransformer.create(SessionOperationMetadata.class))
          .setPollingAlgorithm(
              OperationTimedPollAlgorithm.create(
                  RetrySettings.newBuilder()
                      .setInitialRetryDelayDuration(Duration.ofMillis(5000L))
                      .setRetryDelayMultiplier(1.5)
                      .setMaxRetryDelayDuration(Duration.ofMillis(45000L))
                      .setInitialRpcTimeoutDuration(Duration.ZERO)
                      .setRpcTimeoutMultiplier(1.0)
                      .setMaxRpcTimeoutDuration(Duration.ZERO)
                      .setTotalTimeoutDuration(Duration.ofMillis(300000L))
                      .build()));

      builder
          .deleteSessionOperationSettings()
          .setInitialCallSettings(
              UnaryCallSettings
                  .<DeleteSessionRequest, OperationSnapshot>newUnaryCallSettingsBuilder()
                  .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
                  .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"))
                  .build())
          .setResponseTransformer(
              ProtoOperationTransformers.ResponseTransformer.create(Session.class))
          .setMetadataTransformer(
              ProtoOperationTransformers.MetadataTransformer.create(SessionOperationMetadata.class))
          .setPollingAlgorithm(
              OperationTimedPollAlgorithm.create(
                  RetrySettings.newBuilder()
                      .setInitialRetryDelayDuration(Duration.ofMillis(5000L))
                      .setRetryDelayMultiplier(1.5)
                      .setMaxRetryDelayDuration(Duration.ofMillis(45000L))
                      .setInitialRpcTimeoutDuration(Duration.ZERO)
                      .setRpcTimeoutMultiplier(1.0)
                      .setMaxRpcTimeoutDuration(Duration.ZERO)
                      .setTotalTimeoutDuration(Duration.ofMillis(300000L))
                      .build()));

      return builder;
    }

    /**
     * Applies the given settings updater function to all of the unary API methods in this service.
     *
     * <p>Note: This method does not support applying settings to streaming methods.
     */
    public Builder applyToAllUnaryMethods(
        ApiFunction<UnaryCallSettings.Builder<?, ?>, Void> settingsUpdater) {
      super.applyToAllUnaryMethods(unaryMethodSettingsBuilders, settingsUpdater);
      return this;
    }

    public ImmutableList<UnaryCallSettings.Builder<?, ?>> unaryMethodSettingsBuilders() {
      return unaryMethodSettingsBuilders;
    }

    /** Returns the builder for the settings used for calls to createSession. */
    public UnaryCallSettings.Builder<CreateSessionRequest, Operation> createSessionSettings() {
      return createSessionSettings;
    }

    /** Returns the builder for the settings used for calls to createSession. */
    public OperationCallSettings.Builder<CreateSessionRequest, Session, SessionOperationMetadata>
        createSessionOperationSettings() {
      return createSessionOperationSettings;
    }

    /** Returns the builder for the settings used for calls to getSession. */
    public UnaryCallSettings.Builder<GetSessionRequest, Session> getSessionSettings() {
      return getSessionSettings;
    }

    /** Returns the builder for the settings used for calls to listSessions. */
    public PagedCallSettings.Builder<
            ListSessionsRequest, ListSessionsResponse, ListSessionsPagedResponse>
        listSessionsSettings() {
      return listSessionsSettings;
    }

    /** Returns the builder for the settings used for calls to terminateSession. */
    public UnaryCallSettings.Builder<TerminateSessionRequest, Operation>
        terminateSessionSettings() {
      return terminateSessionSettings;
    }

    /** Returns the builder for the settings used for calls to terminateSession. */
    public OperationCallSettings.Builder<TerminateSessionRequest, Session, SessionOperationMetadata>
        terminateSessionOperationSettings() {
      return terminateSessionOperationSettings;
    }

    /** Returns the builder for the settings used for calls to deleteSession. */
    public UnaryCallSettings.Builder<DeleteSessionRequest, Operation> deleteSessionSettings() {
      return deleteSessionSettings;
    }

    /** Returns the builder for the settings used for calls to deleteSession. */
    public OperationCallSettings.Builder<DeleteSessionRequest, Session, SessionOperationMetadata>
        deleteSessionOperationSettings() {
      return deleteSessionOperationSettings;
    }

    /** Returns the builder for the settings used for calls to searchSessionSparkApplications. */
    public PagedCallSettings.Builder<
            SearchSessionSparkApplicationsRequest,
            SearchSessionSparkApplicationsResponse,
            SearchSessionSparkApplicationsPagedResponse>
        searchSessionSparkApplicationsSettings() {
      return searchSessionSparkApplicationsSettings;
    }

    /** Returns the builder for the settings used for calls to accessSessionSparkApplication. */
    public UnaryCallSettings.Builder<
            AccessSessionSparkApplicationRequest, AccessSessionSparkApplicationResponse>
        accessSessionSparkApplicationSettings() {
      return accessSessionSparkApplicationSettings;
    }

    /** Returns the builder for the settings used for calls to searchSessionSparkApplicationJobs. */
    public PagedCallSettings.Builder<
            SearchSessionSparkApplicationJobsRequest,
            SearchSessionSparkApplicationJobsResponse,
            SearchSessionSparkApplicationJobsPagedResponse>
        searchSessionSparkApplicationJobsSettings() {
      return searchSessionSparkApplicationJobsSettings;
    }

    /** Returns the builder for the settings used for calls to accessSessionSparkApplicationJob. */
    public UnaryCallSettings.Builder<
            AccessSessionSparkApplicationJobRequest, AccessSessionSparkApplicationJobResponse>
        accessSessionSparkApplicationJobSettings() {
      return accessSessionSparkApplicationJobSettings;
    }

    /**
     * Returns the builder for the settings used for calls to searchSessionSparkApplicationStages.
     */
    public PagedCallSettings.Builder<
            SearchSessionSparkApplicationStagesRequest,
            SearchSessionSparkApplicationStagesResponse,
            SearchSessionSparkApplicationStagesPagedResponse>
        searchSessionSparkApplicationStagesSettings() {
      return searchSessionSparkApplicationStagesSettings;
    }

    /**
     * Returns the builder for the settings used for calls to
     * searchSessionSparkApplicationStageAttempts.
     */
    public PagedCallSettings.Builder<
            SearchSessionSparkApplicationStageAttemptsRequest,
            SearchSessionSparkApplicationStageAttemptsResponse,
            SearchSessionSparkApplicationStageAttemptsPagedResponse>
        searchSessionSparkApplicationStageAttemptsSettings() {
      return searchSessionSparkApplicationStageAttemptsSettings;
    }

    /**
     * Returns the builder for the settings used for calls to
     * accessSessionSparkApplicationStageAttempt.
     */
    public UnaryCallSettings.Builder<
            AccessSessionSparkApplicationStageAttemptRequest,
            AccessSessionSparkApplicationStageAttemptResponse>
        accessSessionSparkApplicationStageAttemptSettings() {
      return accessSessionSparkApplicationStageAttemptSettings;
    }

    /**
     * Returns the builder for the settings used for calls to
     * searchSessionSparkApplicationStageAttemptTasks.
     */
    public PagedCallSettings.Builder<
            SearchSessionSparkApplicationStageAttemptTasksRequest,
            SearchSessionSparkApplicationStageAttemptTasksResponse,
            SearchSessionSparkApplicationStageAttemptTasksPagedResponse>
        searchSessionSparkApplicationStageAttemptTasksSettings() {
      return searchSessionSparkApplicationStageAttemptTasksSettings;
    }

    /**
     * Returns the builder for the settings used for calls to
     * searchSessionSparkApplicationExecutors.
     */
    public PagedCallSettings.Builder<
            SearchSessionSparkApplicationExecutorsRequest,
            SearchSessionSparkApplicationExecutorsResponse,
            SearchSessionSparkApplicationExecutorsPagedResponse>
        searchSessionSparkApplicationExecutorsSettings() {
      return searchSessionSparkApplicationExecutorsSettings;
    }

    /**
     * Returns the builder for the settings used for calls to
     * searchSessionSparkApplicationExecutorStageSummary.
     */
    public PagedCallSettings.Builder<
            SearchSessionSparkApplicationExecutorStageSummaryRequest,
            SearchSessionSparkApplicationExecutorStageSummaryResponse,
            SearchSessionSparkApplicationExecutorStageSummaryPagedResponse>
        searchSessionSparkApplicationExecutorStageSummarySettings() {
      return searchSessionSparkApplicationExecutorStageSummarySettings;
    }

    /**
     * Returns the builder for the settings used for calls to
     * searchSessionSparkApplicationSqlQueries.
     */
    public PagedCallSettings.Builder<
            SearchSessionSparkApplicationSqlQueriesRequest,
            SearchSessionSparkApplicationSqlQueriesResponse,
            SearchSessionSparkApplicationSqlQueriesPagedResponse>
        searchSessionSparkApplicationSqlQueriesSettings() {
      return searchSessionSparkApplicationSqlQueriesSettings;
    }

    /**
     * Returns the builder for the settings used for calls to accessSessionSparkApplicationSqlQuery.
     */
    public UnaryCallSettings.Builder<
            AccessSessionSparkApplicationSqlQueryRequest,
            AccessSessionSparkApplicationSqlQueryResponse>
        accessSessionSparkApplicationSqlQuerySettings() {
      return accessSessionSparkApplicationSqlQuerySettings;
    }

    /**
     * Returns the builder for the settings used for calls to
     * accessSessionSparkApplicationSqlSparkPlanGraph.
     */
    public UnaryCallSettings.Builder<
            AccessSessionSparkApplicationSqlSparkPlanGraphRequest,
            AccessSessionSparkApplicationSqlSparkPlanGraphResponse>
        accessSessionSparkApplicationSqlSparkPlanGraphSettings() {
      return accessSessionSparkApplicationSqlSparkPlanGraphSettings;
    }

    /**
     * Returns the builder for the settings used for calls to
     * accessSessionSparkApplicationStageRddOperationGraph.
     */
    public UnaryCallSettings.Builder<
            AccessSessionSparkApplicationStageRddOperationGraphRequest,
            AccessSessionSparkApplicationStageRddOperationGraphResponse>
        accessSessionSparkApplicationStageRddOperationGraphSettings() {
      return accessSessionSparkApplicationStageRddOperationGraphSettings;
    }

    /**
     * Returns the builder for the settings used for calls to
     * accessSessionSparkApplicationEnvironmentInfo.
     */
    public UnaryCallSettings.Builder<
            AccessSessionSparkApplicationEnvironmentInfoRequest,
            AccessSessionSparkApplicationEnvironmentInfoResponse>
        accessSessionSparkApplicationEnvironmentInfoSettings() {
      return accessSessionSparkApplicationEnvironmentInfoSettings;
    }

    /**
     * Returns the builder for the settings used for calls to summarizeSessionSparkApplicationJobs.
     */
    public UnaryCallSettings.Builder<
            SummarizeSessionSparkApplicationJobsRequest,
            SummarizeSessionSparkApplicationJobsResponse>
        summarizeSessionSparkApplicationJobsSettings() {
      return summarizeSessionSparkApplicationJobsSettings;
    }

    /**
     * Returns the builder for the settings used for calls to
     * summarizeSessionSparkApplicationStages.
     */
    public UnaryCallSettings.Builder<
            SummarizeSessionSparkApplicationStagesRequest,
            SummarizeSessionSparkApplicationStagesResponse>
        summarizeSessionSparkApplicationStagesSettings() {
      return summarizeSessionSparkApplicationStagesSettings;
    }

    /**
     * Returns the builder for the settings used for calls to
     * summarizeSessionSparkApplicationStageAttemptTasks.
     */
    public UnaryCallSettings.Builder<
            SummarizeSessionSparkApplicationStageAttemptTasksRequest,
            SummarizeSessionSparkApplicationStageAttemptTasksResponse>
        summarizeSessionSparkApplicationStageAttemptTasksSettings() {
      return summarizeSessionSparkApplicationStageAttemptTasksSettings;
    }

    /**
     * Returns the builder for the settings used for calls to
     * summarizeSessionSparkApplicationExecutors.
     */
    public UnaryCallSettings.Builder<
            SummarizeSessionSparkApplicationExecutorsRequest,
            SummarizeSessionSparkApplicationExecutorsResponse>
        summarizeSessionSparkApplicationExecutorsSettings() {
      return summarizeSessionSparkApplicationExecutorsSettings;
    }

    /**
     * Returns the builder for the settings used for calls to
     * searchSessionSparkApplicationNativeSqlQueries.
     */
    public PagedCallSettings.Builder<
            SearchSessionSparkApplicationNativeSqlQueriesRequest,
            SearchSessionSparkApplicationNativeSqlQueriesResponse,
            SearchSessionSparkApplicationNativeSqlQueriesPagedResponse>
        searchSessionSparkApplicationNativeSqlQueriesSettings() {
      return searchSessionSparkApplicationNativeSqlQueriesSettings;
    }

    /**
     * Returns the builder for the settings used for calls to
     * accessSessionSparkApplicationNativeSqlQuery.
     */
    public UnaryCallSettings.Builder<
            AccessSessionSparkApplicationNativeSqlQueryRequest,
            AccessSessionSparkApplicationNativeSqlQueryResponse>
        accessSessionSparkApplicationNativeSqlQuerySettings() {
      return accessSessionSparkApplicationNativeSqlQuerySettings;
    }

    /**
     * Returns the builder for the settings used for calls to
     * accessSessionSparkApplicationNativeBuildInfo.
     */
    public UnaryCallSettings.Builder<
            AccessSessionSparkApplicationNativeBuildInfoRequest,
            AccessSessionSparkApplicationNativeBuildInfoResponse>
        accessSessionSparkApplicationNativeBuildInfoSettings() {
      return accessSessionSparkApplicationNativeBuildInfoSettings;
    }

    /** Returns the builder for the settings used for calls to setIamPolicy. */
    public UnaryCallSettings.Builder<SetIamPolicyRequest, Policy> setIamPolicySettings() {
      return setIamPolicySettings;
    }

    /** Returns the builder for the settings used for calls to getIamPolicy. */
    public UnaryCallSettings.Builder<GetIamPolicyRequest, Policy> getIamPolicySettings() {
      return getIamPolicySettings;
    }

    /** Returns the builder for the settings used for calls to testIamPermissions. */
    public UnaryCallSettings.Builder<TestIamPermissionsRequest, TestIamPermissionsResponse>
        testIamPermissionsSettings() {
      return testIamPermissionsSettings;
    }

    @Override
    public SessionControllerStubSettings build() throws IOException {
      return new SessionControllerStubSettings(this);
    }
  }
}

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
import com.google.cloud.dataproc.v1.ExecutorStageSummary;
import com.google.cloud.dataproc.v1.ExecutorSummary;
import com.google.cloud.dataproc.v1.GetBatchRequest;
import com.google.cloud.dataproc.v1.JobData;
import com.google.cloud.dataproc.v1.ListBatchesRequest;
import com.google.cloud.dataproc.v1.ListBatchesResponse;
import com.google.cloud.dataproc.v1.NativeSqlExecutionUiData;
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
import com.google.cloud.dataproc.v1.SparkApplication;
import com.google.cloud.dataproc.v1.SqlExecutionUiData;
import com.google.cloud.dataproc.v1.StageData;
import com.google.cloud.dataproc.v1.SummarizeSparkApplicationExecutorsRequest;
import com.google.cloud.dataproc.v1.SummarizeSparkApplicationExecutorsResponse;
import com.google.cloud.dataproc.v1.SummarizeSparkApplicationJobsRequest;
import com.google.cloud.dataproc.v1.SummarizeSparkApplicationJobsResponse;
import com.google.cloud.dataproc.v1.SummarizeSparkApplicationStageAttemptTasksRequest;
import com.google.cloud.dataproc.v1.SummarizeSparkApplicationStageAttemptTasksResponse;
import com.google.cloud.dataproc.v1.SummarizeSparkApplicationStagesRequest;
import com.google.cloud.dataproc.v1.SummarizeSparkApplicationStagesResponse;
import com.google.cloud.dataproc.v1.TaskData;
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
import com.google.protobuf.Empty;
import java.io.IOException;
import java.time.Duration;
import java.util.List;
import javax.annotation.Generated;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

// AUTO-GENERATED DOCUMENTATION AND CLASS.
/**
 * Settings class to configure an instance of {@link BatchControllerStub}.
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
 * of getBatch:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * BatchControllerStubSettings.Builder batchControllerSettingsBuilder =
 *     BatchControllerStubSettings.newBuilder();
 * batchControllerSettingsBuilder
 *     .getBatchSettings()
 *     .setRetrySettings(
 *         batchControllerSettingsBuilder
 *             .getBatchSettings()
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
 * BatchControllerStubSettings batchControllerSettings = batchControllerSettingsBuilder.build();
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
 * createBatch:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * BatchControllerStubSettings.Builder batchControllerSettingsBuilder =
 *     BatchControllerStubSettings.newBuilder();
 * TimedRetryAlgorithm timedRetryAlgorithm =
 *     OperationalTimedPollAlgorithm.create(
 *         RetrySettings.newBuilder()
 *             .setInitialRetryDelayDuration(Duration.ofMillis(500))
 *             .setRetryDelayMultiplier(1.5)
 *             .setMaxRetryDelayDuration(Duration.ofMillis(5000))
 *             .setTotalTimeoutDuration(Duration.ofHours(24))
 *             .build());
 * batchControllerSettingsBuilder
 *     .createClusterOperationSettings()
 *     .setPollingAlgorithm(timedRetryAlgorithm)
 *     .build();
 * }</pre>
 */
@NullMarked
@Generated("by gapic-generator-java")
@SuppressWarnings("CanonicalDuration")
public class BatchControllerStubSettings extends StubSettings<BatchControllerStubSettings> {
  /** The default scopes of the service. */
  private static final ImmutableList<String> DEFAULT_SERVICE_SCOPES =
      ImmutableList.<String>builder()
          .add("https://www.googleapis.com/auth/cloud-platform")
          .add("https://www.googleapis.com/auth/dataproc")
          .add("https://www.googleapis.com/auth/dataproc.read-only")
          .build();

  private final UnaryCallSettings<CreateBatchRequest, Operation> createBatchSettings;
  private final OperationCallSettings<CreateBatchRequest, Batch, BatchOperationMetadata>
      createBatchOperationSettings;
  private final UnaryCallSettings<GetBatchRequest, Batch> getBatchSettings;
  private final PagedCallSettings<ListBatchesRequest, ListBatchesResponse, ListBatchesPagedResponse>
      listBatchesSettings;
  private final UnaryCallSettings<DeleteBatchRequest, Empty> deleteBatchSettings;
  private final PagedCallSettings<
          SearchSparkApplicationsRequest,
          SearchSparkApplicationsResponse,
          SearchSparkApplicationsPagedResponse>
      searchSparkApplicationsSettings;
  private final UnaryCallSettings<AccessSparkApplicationRequest, AccessSparkApplicationResponse>
      accessSparkApplicationSettings;
  private final PagedCallSettings<
          SearchSparkApplicationJobsRequest,
          SearchSparkApplicationJobsResponse,
          SearchSparkApplicationJobsPagedResponse>
      searchSparkApplicationJobsSettings;
  private final UnaryCallSettings<
          AccessSparkApplicationJobRequest, AccessSparkApplicationJobResponse>
      accessSparkApplicationJobSettings;
  private final PagedCallSettings<
          SearchSparkApplicationStagesRequest,
          SearchSparkApplicationStagesResponse,
          SearchSparkApplicationStagesPagedResponse>
      searchSparkApplicationStagesSettings;
  private final PagedCallSettings<
          SearchSparkApplicationStageAttemptsRequest,
          SearchSparkApplicationStageAttemptsResponse,
          SearchSparkApplicationStageAttemptsPagedResponse>
      searchSparkApplicationStageAttemptsSettings;
  private final UnaryCallSettings<
          AccessSparkApplicationStageAttemptRequest, AccessSparkApplicationStageAttemptResponse>
      accessSparkApplicationStageAttemptSettings;
  private final PagedCallSettings<
          SearchSparkApplicationStageAttemptTasksRequest,
          SearchSparkApplicationStageAttemptTasksResponse,
          SearchSparkApplicationStageAttemptTasksPagedResponse>
      searchSparkApplicationStageAttemptTasksSettings;
  private final PagedCallSettings<
          SearchSparkApplicationExecutorsRequest,
          SearchSparkApplicationExecutorsResponse,
          SearchSparkApplicationExecutorsPagedResponse>
      searchSparkApplicationExecutorsSettings;
  private final PagedCallSettings<
          SearchSparkApplicationExecutorStageSummaryRequest,
          SearchSparkApplicationExecutorStageSummaryResponse,
          SearchSparkApplicationExecutorStageSummaryPagedResponse>
      searchSparkApplicationExecutorStageSummarySettings;
  private final PagedCallSettings<
          SearchSparkApplicationSqlQueriesRequest,
          SearchSparkApplicationSqlQueriesResponse,
          SearchSparkApplicationSqlQueriesPagedResponse>
      searchSparkApplicationSqlQueriesSettings;
  private final UnaryCallSettings<
          AccessSparkApplicationSqlQueryRequest, AccessSparkApplicationSqlQueryResponse>
      accessSparkApplicationSqlQuerySettings;
  private final UnaryCallSettings<
          AccessSparkApplicationSqlSparkPlanGraphRequest,
          AccessSparkApplicationSqlSparkPlanGraphResponse>
      accessSparkApplicationSqlSparkPlanGraphSettings;
  private final UnaryCallSettings<
          AccessSparkApplicationStageRddOperationGraphRequest,
          AccessSparkApplicationStageRddOperationGraphResponse>
      accessSparkApplicationStageRddOperationGraphSettings;
  private final UnaryCallSettings<
          AccessSparkApplicationEnvironmentInfoRequest,
          AccessSparkApplicationEnvironmentInfoResponse>
      accessSparkApplicationEnvironmentInfoSettings;
  private final UnaryCallSettings<
          SummarizeSparkApplicationJobsRequest, SummarizeSparkApplicationJobsResponse>
      summarizeSparkApplicationJobsSettings;
  private final UnaryCallSettings<
          SummarizeSparkApplicationStagesRequest, SummarizeSparkApplicationStagesResponse>
      summarizeSparkApplicationStagesSettings;
  private final UnaryCallSettings<
          SummarizeSparkApplicationStageAttemptTasksRequest,
          SummarizeSparkApplicationStageAttemptTasksResponse>
      summarizeSparkApplicationStageAttemptTasksSettings;
  private final UnaryCallSettings<
          SummarizeSparkApplicationExecutorsRequest, SummarizeSparkApplicationExecutorsResponse>
      summarizeSparkApplicationExecutorsSettings;
  private final PagedCallSettings<
          SearchSparkApplicationNativeSqlQueriesRequest,
          SearchSparkApplicationNativeSqlQueriesResponse,
          SearchSparkApplicationNativeSqlQueriesPagedResponse>
      searchSparkApplicationNativeSqlQueriesSettings;
  private final UnaryCallSettings<
          AccessSparkApplicationNativeSqlQueryRequest, AccessSparkApplicationNativeSqlQueryResponse>
      accessSparkApplicationNativeSqlQuerySettings;
  private final UnaryCallSettings<
          AccessSparkApplicationNativeBuildInfoRequest,
          AccessSparkApplicationNativeBuildInfoResponse>
      accessSparkApplicationNativeBuildInfoSettings;
  private final UnaryCallSettings<SetIamPolicyRequest, Policy> setIamPolicySettings;
  private final UnaryCallSettings<GetIamPolicyRequest, Policy> getIamPolicySettings;
  private final UnaryCallSettings<TestIamPermissionsRequest, TestIamPermissionsResponse>
      testIamPermissionsSettings;

  private static final PagedListDescriptor<ListBatchesRequest, ListBatchesResponse, Batch>
      LIST_BATCHES_PAGE_STR_DESC =
          new PagedListDescriptor<ListBatchesRequest, ListBatchesResponse, Batch>() {
            @Override
            public String emptyToken() {
              return "";
            }

            @Override
            public ListBatchesRequest injectToken(ListBatchesRequest payload, String token) {
              return ListBatchesRequest.newBuilder(payload).setPageToken(token).build();
            }

            @Override
            public ListBatchesRequest injectPageSize(ListBatchesRequest payload, int pageSize) {
              return ListBatchesRequest.newBuilder(payload).setPageSize(pageSize).build();
            }

            @Override
            public Integer extractPageSize(ListBatchesRequest payload) {
              return payload.getPageSize();
            }

            @Override
            public String extractNextToken(ListBatchesResponse payload) {
              return payload.getNextPageToken();
            }

            @Override
            public Iterable<Batch> extractResources(ListBatchesResponse payload) {
              return payload.getBatchesList();
            }
          };

  private static final PagedListDescriptor<
          SearchSparkApplicationsRequest, SearchSparkApplicationsResponse, SparkApplication>
      SEARCH_SPARK_APPLICATIONS_PAGE_STR_DESC =
          new PagedListDescriptor<
              SearchSparkApplicationsRequest, SearchSparkApplicationsResponse, SparkApplication>() {
            @Override
            public String emptyToken() {
              return "";
            }

            @Override
            public SearchSparkApplicationsRequest injectToken(
                SearchSparkApplicationsRequest payload, String token) {
              return SearchSparkApplicationsRequest.newBuilder(payload).setPageToken(token).build();
            }

            @Override
            public SearchSparkApplicationsRequest injectPageSize(
                SearchSparkApplicationsRequest payload, int pageSize) {
              return SearchSparkApplicationsRequest.newBuilder(payload)
                  .setPageSize(pageSize)
                  .build();
            }

            @Override
            public Integer extractPageSize(SearchSparkApplicationsRequest payload) {
              return payload.getPageSize();
            }

            @Override
            public String extractNextToken(SearchSparkApplicationsResponse payload) {
              return payload.getNextPageToken();
            }

            @Override
            public Iterable<SparkApplication> extractResources(
                SearchSparkApplicationsResponse payload) {
              return payload.getSparkApplicationsList();
            }
          };

  private static final PagedListDescriptor<
          SearchSparkApplicationJobsRequest, SearchSparkApplicationJobsResponse, JobData>
      SEARCH_SPARK_APPLICATION_JOBS_PAGE_STR_DESC =
          new PagedListDescriptor<
              SearchSparkApplicationJobsRequest, SearchSparkApplicationJobsResponse, JobData>() {
            @Override
            public String emptyToken() {
              return "";
            }

            @Override
            public SearchSparkApplicationJobsRequest injectToken(
                SearchSparkApplicationJobsRequest payload, String token) {
              return SearchSparkApplicationJobsRequest.newBuilder(payload)
                  .setPageToken(token)
                  .build();
            }

            @Override
            public SearchSparkApplicationJobsRequest injectPageSize(
                SearchSparkApplicationJobsRequest payload, int pageSize) {
              return SearchSparkApplicationJobsRequest.newBuilder(payload)
                  .setPageSize(pageSize)
                  .build();
            }

            @Override
            public Integer extractPageSize(SearchSparkApplicationJobsRequest payload) {
              return payload.getPageSize();
            }

            @Override
            public String extractNextToken(SearchSparkApplicationJobsResponse payload) {
              return payload.getNextPageToken();
            }

            @Override
            public Iterable<JobData> extractResources(SearchSparkApplicationJobsResponse payload) {
              return payload.getSparkApplicationJobsList();
            }
          };

  private static final PagedListDescriptor<
          SearchSparkApplicationStagesRequest, SearchSparkApplicationStagesResponse, StageData>
      SEARCH_SPARK_APPLICATION_STAGES_PAGE_STR_DESC =
          new PagedListDescriptor<
              SearchSparkApplicationStagesRequest,
              SearchSparkApplicationStagesResponse,
              StageData>() {
            @Override
            public String emptyToken() {
              return "";
            }

            @Override
            public SearchSparkApplicationStagesRequest injectToken(
                SearchSparkApplicationStagesRequest payload, String token) {
              return SearchSparkApplicationStagesRequest.newBuilder(payload)
                  .setPageToken(token)
                  .build();
            }

            @Override
            public SearchSparkApplicationStagesRequest injectPageSize(
                SearchSparkApplicationStagesRequest payload, int pageSize) {
              return SearchSparkApplicationStagesRequest.newBuilder(payload)
                  .setPageSize(pageSize)
                  .build();
            }

            @Override
            public Integer extractPageSize(SearchSparkApplicationStagesRequest payload) {
              return payload.getPageSize();
            }

            @Override
            public String extractNextToken(SearchSparkApplicationStagesResponse payload) {
              return payload.getNextPageToken();
            }

            @Override
            public Iterable<StageData> extractResources(
                SearchSparkApplicationStagesResponse payload) {
              return payload.getSparkApplicationStagesList();
            }
          };

  private static final PagedListDescriptor<
          SearchSparkApplicationStageAttemptsRequest,
          SearchSparkApplicationStageAttemptsResponse,
          StageData>
      SEARCH_SPARK_APPLICATION_STAGE_ATTEMPTS_PAGE_STR_DESC =
          new PagedListDescriptor<
              SearchSparkApplicationStageAttemptsRequest,
              SearchSparkApplicationStageAttemptsResponse,
              StageData>() {
            @Override
            public String emptyToken() {
              return "";
            }

            @Override
            public SearchSparkApplicationStageAttemptsRequest injectToken(
                SearchSparkApplicationStageAttemptsRequest payload, String token) {
              return SearchSparkApplicationStageAttemptsRequest.newBuilder(payload)
                  .setPageToken(token)
                  .build();
            }

            @Override
            public SearchSparkApplicationStageAttemptsRequest injectPageSize(
                SearchSparkApplicationStageAttemptsRequest payload, int pageSize) {
              return SearchSparkApplicationStageAttemptsRequest.newBuilder(payload)
                  .setPageSize(pageSize)
                  .build();
            }

            @Override
            public Integer extractPageSize(SearchSparkApplicationStageAttemptsRequest payload) {
              return payload.getPageSize();
            }

            @Override
            public String extractNextToken(SearchSparkApplicationStageAttemptsResponse payload) {
              return payload.getNextPageToken();
            }

            @Override
            public Iterable<StageData> extractResources(
                SearchSparkApplicationStageAttemptsResponse payload) {
              return payload.getSparkApplicationStageAttemptsList();
            }
          };

  private static final PagedListDescriptor<
          SearchSparkApplicationStageAttemptTasksRequest,
          SearchSparkApplicationStageAttemptTasksResponse,
          TaskData>
      SEARCH_SPARK_APPLICATION_STAGE_ATTEMPT_TASKS_PAGE_STR_DESC =
          new PagedListDescriptor<
              SearchSparkApplicationStageAttemptTasksRequest,
              SearchSparkApplicationStageAttemptTasksResponse,
              TaskData>() {
            @Override
            public String emptyToken() {
              return "";
            }

            @Override
            public SearchSparkApplicationStageAttemptTasksRequest injectToken(
                SearchSparkApplicationStageAttemptTasksRequest payload, String token) {
              return SearchSparkApplicationStageAttemptTasksRequest.newBuilder(payload)
                  .setPageToken(token)
                  .build();
            }

            @Override
            public SearchSparkApplicationStageAttemptTasksRequest injectPageSize(
                SearchSparkApplicationStageAttemptTasksRequest payload, int pageSize) {
              return SearchSparkApplicationStageAttemptTasksRequest.newBuilder(payload)
                  .setPageSize(pageSize)
                  .build();
            }

            @Override
            public Integer extractPageSize(SearchSparkApplicationStageAttemptTasksRequest payload) {
              return payload.getPageSize();
            }

            @Override
            public String extractNextToken(
                SearchSparkApplicationStageAttemptTasksResponse payload) {
              return payload.getNextPageToken();
            }

            @Override
            public Iterable<TaskData> extractResources(
                SearchSparkApplicationStageAttemptTasksResponse payload) {
              return payload.getSparkApplicationStageAttemptTasksList();
            }
          };

  private static final PagedListDescriptor<
          SearchSparkApplicationExecutorsRequest,
          SearchSparkApplicationExecutorsResponse,
          ExecutorSummary>
      SEARCH_SPARK_APPLICATION_EXECUTORS_PAGE_STR_DESC =
          new PagedListDescriptor<
              SearchSparkApplicationExecutorsRequest,
              SearchSparkApplicationExecutorsResponse,
              ExecutorSummary>() {
            @Override
            public String emptyToken() {
              return "";
            }

            @Override
            public SearchSparkApplicationExecutorsRequest injectToken(
                SearchSparkApplicationExecutorsRequest payload, String token) {
              return SearchSparkApplicationExecutorsRequest.newBuilder(payload)
                  .setPageToken(token)
                  .build();
            }

            @Override
            public SearchSparkApplicationExecutorsRequest injectPageSize(
                SearchSparkApplicationExecutorsRequest payload, int pageSize) {
              return SearchSparkApplicationExecutorsRequest.newBuilder(payload)
                  .setPageSize(pageSize)
                  .build();
            }

            @Override
            public Integer extractPageSize(SearchSparkApplicationExecutorsRequest payload) {
              return payload.getPageSize();
            }

            @Override
            public String extractNextToken(SearchSparkApplicationExecutorsResponse payload) {
              return payload.getNextPageToken();
            }

            @Override
            public Iterable<ExecutorSummary> extractResources(
                SearchSparkApplicationExecutorsResponse payload) {
              return payload.getSparkApplicationExecutorsList();
            }
          };

  private static final PagedListDescriptor<
          SearchSparkApplicationExecutorStageSummaryRequest,
          SearchSparkApplicationExecutorStageSummaryResponse,
          ExecutorStageSummary>
      SEARCH_SPARK_APPLICATION_EXECUTOR_STAGE_SUMMARY_PAGE_STR_DESC =
          new PagedListDescriptor<
              SearchSparkApplicationExecutorStageSummaryRequest,
              SearchSparkApplicationExecutorStageSummaryResponse,
              ExecutorStageSummary>() {
            @Override
            public String emptyToken() {
              return "";
            }

            @Override
            public SearchSparkApplicationExecutorStageSummaryRequest injectToken(
                SearchSparkApplicationExecutorStageSummaryRequest payload, String token) {
              return SearchSparkApplicationExecutorStageSummaryRequest.newBuilder(payload)
                  .setPageToken(token)
                  .build();
            }

            @Override
            public SearchSparkApplicationExecutorStageSummaryRequest injectPageSize(
                SearchSparkApplicationExecutorStageSummaryRequest payload, int pageSize) {
              return SearchSparkApplicationExecutorStageSummaryRequest.newBuilder(payload)
                  .setPageSize(pageSize)
                  .build();
            }

            @Override
            public Integer extractPageSize(
                SearchSparkApplicationExecutorStageSummaryRequest payload) {
              return payload.getPageSize();
            }

            @Override
            public String extractNextToken(
                SearchSparkApplicationExecutorStageSummaryResponse payload) {
              return payload.getNextPageToken();
            }

            @Override
            public Iterable<ExecutorStageSummary> extractResources(
                SearchSparkApplicationExecutorStageSummaryResponse payload) {
              return payload.getSparkApplicationStageExecutorsList();
            }
          };

  private static final PagedListDescriptor<
          SearchSparkApplicationSqlQueriesRequest,
          SearchSparkApplicationSqlQueriesResponse,
          SqlExecutionUiData>
      SEARCH_SPARK_APPLICATION_SQL_QUERIES_PAGE_STR_DESC =
          new PagedListDescriptor<
              SearchSparkApplicationSqlQueriesRequest,
              SearchSparkApplicationSqlQueriesResponse,
              SqlExecutionUiData>() {
            @Override
            public String emptyToken() {
              return "";
            }

            @Override
            public SearchSparkApplicationSqlQueriesRequest injectToken(
                SearchSparkApplicationSqlQueriesRequest payload, String token) {
              return SearchSparkApplicationSqlQueriesRequest.newBuilder(payload)
                  .setPageToken(token)
                  .build();
            }

            @Override
            public SearchSparkApplicationSqlQueriesRequest injectPageSize(
                SearchSparkApplicationSqlQueriesRequest payload, int pageSize) {
              return SearchSparkApplicationSqlQueriesRequest.newBuilder(payload)
                  .setPageSize(pageSize)
                  .build();
            }

            @Override
            public Integer extractPageSize(SearchSparkApplicationSqlQueriesRequest payload) {
              return payload.getPageSize();
            }

            @Override
            public String extractNextToken(SearchSparkApplicationSqlQueriesResponse payload) {
              return payload.getNextPageToken();
            }

            @Override
            public Iterable<SqlExecutionUiData> extractResources(
                SearchSparkApplicationSqlQueriesResponse payload) {
              return payload.getSparkApplicationSqlQueriesList();
            }
          };

  private static final PagedListDescriptor<
          SearchSparkApplicationNativeSqlQueriesRequest,
          SearchSparkApplicationNativeSqlQueriesResponse,
          NativeSqlExecutionUiData>
      SEARCH_SPARK_APPLICATION_NATIVE_SQL_QUERIES_PAGE_STR_DESC =
          new PagedListDescriptor<
              SearchSparkApplicationNativeSqlQueriesRequest,
              SearchSparkApplicationNativeSqlQueriesResponse,
              NativeSqlExecutionUiData>() {
            @Override
            public String emptyToken() {
              return "";
            }

            @Override
            public SearchSparkApplicationNativeSqlQueriesRequest injectToken(
                SearchSparkApplicationNativeSqlQueriesRequest payload, String token) {
              return SearchSparkApplicationNativeSqlQueriesRequest.newBuilder(payload)
                  .setPageToken(token)
                  .build();
            }

            @Override
            public SearchSparkApplicationNativeSqlQueriesRequest injectPageSize(
                SearchSparkApplicationNativeSqlQueriesRequest payload, int pageSize) {
              return SearchSparkApplicationNativeSqlQueriesRequest.newBuilder(payload)
                  .setPageSize(pageSize)
                  .build();
            }

            @Override
            public Integer extractPageSize(SearchSparkApplicationNativeSqlQueriesRequest payload) {
              return payload.getPageSize();
            }

            @Override
            public String extractNextToken(SearchSparkApplicationNativeSqlQueriesResponse payload) {
              return payload.getNextPageToken();
            }

            @Override
            public Iterable<NativeSqlExecutionUiData> extractResources(
                SearchSparkApplicationNativeSqlQueriesResponse payload) {
              return payload.getSparkApplicationNativeSqlQueriesList();
            }
          };

  private static final PagedListResponseFactory<
          ListBatchesRequest, ListBatchesResponse, ListBatchesPagedResponse>
      LIST_BATCHES_PAGE_STR_FACT =
          new PagedListResponseFactory<
              ListBatchesRequest, ListBatchesResponse, ListBatchesPagedResponse>() {
            @Override
            public ApiFuture<ListBatchesPagedResponse> getFuturePagedResponse(
                UnaryCallable<ListBatchesRequest, ListBatchesResponse> callable,
                ListBatchesRequest request,
                ApiCallContext context,
                ApiFuture<ListBatchesResponse> futureResponse) {
              PageContext<ListBatchesRequest, ListBatchesResponse, Batch> pageContext =
                  PageContext.create(callable, LIST_BATCHES_PAGE_STR_DESC, request, context);
              return ListBatchesPagedResponse.createAsync(pageContext, futureResponse);
            }
          };

  private static final PagedListResponseFactory<
          SearchSparkApplicationsRequest,
          SearchSparkApplicationsResponse,
          SearchSparkApplicationsPagedResponse>
      SEARCH_SPARK_APPLICATIONS_PAGE_STR_FACT =
          new PagedListResponseFactory<
              SearchSparkApplicationsRequest,
              SearchSparkApplicationsResponse,
              SearchSparkApplicationsPagedResponse>() {
            @Override
            public ApiFuture<SearchSparkApplicationsPagedResponse> getFuturePagedResponse(
                UnaryCallable<SearchSparkApplicationsRequest, SearchSparkApplicationsResponse>
                    callable,
                SearchSparkApplicationsRequest request,
                ApiCallContext context,
                ApiFuture<SearchSparkApplicationsResponse> futureResponse) {
              PageContext<
                      SearchSparkApplicationsRequest,
                      SearchSparkApplicationsResponse,
                      SparkApplication>
                  pageContext =
                      PageContext.create(
                          callable, SEARCH_SPARK_APPLICATIONS_PAGE_STR_DESC, request, context);
              return SearchSparkApplicationsPagedResponse.createAsync(pageContext, futureResponse);
            }
          };

  private static final PagedListResponseFactory<
          SearchSparkApplicationJobsRequest,
          SearchSparkApplicationJobsResponse,
          SearchSparkApplicationJobsPagedResponse>
      SEARCH_SPARK_APPLICATION_JOBS_PAGE_STR_FACT =
          new PagedListResponseFactory<
              SearchSparkApplicationJobsRequest,
              SearchSparkApplicationJobsResponse,
              SearchSparkApplicationJobsPagedResponse>() {
            @Override
            public ApiFuture<SearchSparkApplicationJobsPagedResponse> getFuturePagedResponse(
                UnaryCallable<SearchSparkApplicationJobsRequest, SearchSparkApplicationJobsResponse>
                    callable,
                SearchSparkApplicationJobsRequest request,
                ApiCallContext context,
                ApiFuture<SearchSparkApplicationJobsResponse> futureResponse) {
              PageContext<
                      SearchSparkApplicationJobsRequest,
                      SearchSparkApplicationJobsResponse,
                      JobData>
                  pageContext =
                      PageContext.create(
                          callable, SEARCH_SPARK_APPLICATION_JOBS_PAGE_STR_DESC, request, context);
              return SearchSparkApplicationJobsPagedResponse.createAsync(
                  pageContext, futureResponse);
            }
          };

  private static final PagedListResponseFactory<
          SearchSparkApplicationStagesRequest,
          SearchSparkApplicationStagesResponse,
          SearchSparkApplicationStagesPagedResponse>
      SEARCH_SPARK_APPLICATION_STAGES_PAGE_STR_FACT =
          new PagedListResponseFactory<
              SearchSparkApplicationStagesRequest,
              SearchSparkApplicationStagesResponse,
              SearchSparkApplicationStagesPagedResponse>() {
            @Override
            public ApiFuture<SearchSparkApplicationStagesPagedResponse> getFuturePagedResponse(
                UnaryCallable<
                        SearchSparkApplicationStagesRequest, SearchSparkApplicationStagesResponse>
                    callable,
                SearchSparkApplicationStagesRequest request,
                ApiCallContext context,
                ApiFuture<SearchSparkApplicationStagesResponse> futureResponse) {
              PageContext<
                      SearchSparkApplicationStagesRequest,
                      SearchSparkApplicationStagesResponse,
                      StageData>
                  pageContext =
                      PageContext.create(
                          callable,
                          SEARCH_SPARK_APPLICATION_STAGES_PAGE_STR_DESC,
                          request,
                          context);
              return SearchSparkApplicationStagesPagedResponse.createAsync(
                  pageContext, futureResponse);
            }
          };

  private static final PagedListResponseFactory<
          SearchSparkApplicationStageAttemptsRequest,
          SearchSparkApplicationStageAttemptsResponse,
          SearchSparkApplicationStageAttemptsPagedResponse>
      SEARCH_SPARK_APPLICATION_STAGE_ATTEMPTS_PAGE_STR_FACT =
          new PagedListResponseFactory<
              SearchSparkApplicationStageAttemptsRequest,
              SearchSparkApplicationStageAttemptsResponse,
              SearchSparkApplicationStageAttemptsPagedResponse>() {
            @Override
            public ApiFuture<SearchSparkApplicationStageAttemptsPagedResponse>
                getFuturePagedResponse(
                    UnaryCallable<
                            SearchSparkApplicationStageAttemptsRequest,
                            SearchSparkApplicationStageAttemptsResponse>
                        callable,
                    SearchSparkApplicationStageAttemptsRequest request,
                    ApiCallContext context,
                    ApiFuture<SearchSparkApplicationStageAttemptsResponse> futureResponse) {
              PageContext<
                      SearchSparkApplicationStageAttemptsRequest,
                      SearchSparkApplicationStageAttemptsResponse,
                      StageData>
                  pageContext =
                      PageContext.create(
                          callable,
                          SEARCH_SPARK_APPLICATION_STAGE_ATTEMPTS_PAGE_STR_DESC,
                          request,
                          context);
              return SearchSparkApplicationStageAttemptsPagedResponse.createAsync(
                  pageContext, futureResponse);
            }
          };

  private static final PagedListResponseFactory<
          SearchSparkApplicationStageAttemptTasksRequest,
          SearchSparkApplicationStageAttemptTasksResponse,
          SearchSparkApplicationStageAttemptTasksPagedResponse>
      SEARCH_SPARK_APPLICATION_STAGE_ATTEMPT_TASKS_PAGE_STR_FACT =
          new PagedListResponseFactory<
              SearchSparkApplicationStageAttemptTasksRequest,
              SearchSparkApplicationStageAttemptTasksResponse,
              SearchSparkApplicationStageAttemptTasksPagedResponse>() {
            @Override
            public ApiFuture<SearchSparkApplicationStageAttemptTasksPagedResponse>
                getFuturePagedResponse(
                    UnaryCallable<
                            SearchSparkApplicationStageAttemptTasksRequest,
                            SearchSparkApplicationStageAttemptTasksResponse>
                        callable,
                    SearchSparkApplicationStageAttemptTasksRequest request,
                    ApiCallContext context,
                    ApiFuture<SearchSparkApplicationStageAttemptTasksResponse> futureResponse) {
              PageContext<
                      SearchSparkApplicationStageAttemptTasksRequest,
                      SearchSparkApplicationStageAttemptTasksResponse,
                      TaskData>
                  pageContext =
                      PageContext.create(
                          callable,
                          SEARCH_SPARK_APPLICATION_STAGE_ATTEMPT_TASKS_PAGE_STR_DESC,
                          request,
                          context);
              return SearchSparkApplicationStageAttemptTasksPagedResponse.createAsync(
                  pageContext, futureResponse);
            }
          };

  private static final PagedListResponseFactory<
          SearchSparkApplicationExecutorsRequest,
          SearchSparkApplicationExecutorsResponse,
          SearchSparkApplicationExecutorsPagedResponse>
      SEARCH_SPARK_APPLICATION_EXECUTORS_PAGE_STR_FACT =
          new PagedListResponseFactory<
              SearchSparkApplicationExecutorsRequest,
              SearchSparkApplicationExecutorsResponse,
              SearchSparkApplicationExecutorsPagedResponse>() {
            @Override
            public ApiFuture<SearchSparkApplicationExecutorsPagedResponse> getFuturePagedResponse(
                UnaryCallable<
                        SearchSparkApplicationExecutorsRequest,
                        SearchSparkApplicationExecutorsResponse>
                    callable,
                SearchSparkApplicationExecutorsRequest request,
                ApiCallContext context,
                ApiFuture<SearchSparkApplicationExecutorsResponse> futureResponse) {
              PageContext<
                      SearchSparkApplicationExecutorsRequest,
                      SearchSparkApplicationExecutorsResponse,
                      ExecutorSummary>
                  pageContext =
                      PageContext.create(
                          callable,
                          SEARCH_SPARK_APPLICATION_EXECUTORS_PAGE_STR_DESC,
                          request,
                          context);
              return SearchSparkApplicationExecutorsPagedResponse.createAsync(
                  pageContext, futureResponse);
            }
          };

  private static final PagedListResponseFactory<
          SearchSparkApplicationExecutorStageSummaryRequest,
          SearchSparkApplicationExecutorStageSummaryResponse,
          SearchSparkApplicationExecutorStageSummaryPagedResponse>
      SEARCH_SPARK_APPLICATION_EXECUTOR_STAGE_SUMMARY_PAGE_STR_FACT =
          new PagedListResponseFactory<
              SearchSparkApplicationExecutorStageSummaryRequest,
              SearchSparkApplicationExecutorStageSummaryResponse,
              SearchSparkApplicationExecutorStageSummaryPagedResponse>() {
            @Override
            public ApiFuture<SearchSparkApplicationExecutorStageSummaryPagedResponse>
                getFuturePagedResponse(
                    UnaryCallable<
                            SearchSparkApplicationExecutorStageSummaryRequest,
                            SearchSparkApplicationExecutorStageSummaryResponse>
                        callable,
                    SearchSparkApplicationExecutorStageSummaryRequest request,
                    ApiCallContext context,
                    ApiFuture<SearchSparkApplicationExecutorStageSummaryResponse> futureResponse) {
              PageContext<
                      SearchSparkApplicationExecutorStageSummaryRequest,
                      SearchSparkApplicationExecutorStageSummaryResponse,
                      ExecutorStageSummary>
                  pageContext =
                      PageContext.create(
                          callable,
                          SEARCH_SPARK_APPLICATION_EXECUTOR_STAGE_SUMMARY_PAGE_STR_DESC,
                          request,
                          context);
              return SearchSparkApplicationExecutorStageSummaryPagedResponse.createAsync(
                  pageContext, futureResponse);
            }
          };

  private static final PagedListResponseFactory<
          SearchSparkApplicationSqlQueriesRequest,
          SearchSparkApplicationSqlQueriesResponse,
          SearchSparkApplicationSqlQueriesPagedResponse>
      SEARCH_SPARK_APPLICATION_SQL_QUERIES_PAGE_STR_FACT =
          new PagedListResponseFactory<
              SearchSparkApplicationSqlQueriesRequest,
              SearchSparkApplicationSqlQueriesResponse,
              SearchSparkApplicationSqlQueriesPagedResponse>() {
            @Override
            public ApiFuture<SearchSparkApplicationSqlQueriesPagedResponse> getFuturePagedResponse(
                UnaryCallable<
                        SearchSparkApplicationSqlQueriesRequest,
                        SearchSparkApplicationSqlQueriesResponse>
                    callable,
                SearchSparkApplicationSqlQueriesRequest request,
                ApiCallContext context,
                ApiFuture<SearchSparkApplicationSqlQueriesResponse> futureResponse) {
              PageContext<
                      SearchSparkApplicationSqlQueriesRequest,
                      SearchSparkApplicationSqlQueriesResponse,
                      SqlExecutionUiData>
                  pageContext =
                      PageContext.create(
                          callable,
                          SEARCH_SPARK_APPLICATION_SQL_QUERIES_PAGE_STR_DESC,
                          request,
                          context);
              return SearchSparkApplicationSqlQueriesPagedResponse.createAsync(
                  pageContext, futureResponse);
            }
          };

  private static final PagedListResponseFactory<
          SearchSparkApplicationNativeSqlQueriesRequest,
          SearchSparkApplicationNativeSqlQueriesResponse,
          SearchSparkApplicationNativeSqlQueriesPagedResponse>
      SEARCH_SPARK_APPLICATION_NATIVE_SQL_QUERIES_PAGE_STR_FACT =
          new PagedListResponseFactory<
              SearchSparkApplicationNativeSqlQueriesRequest,
              SearchSparkApplicationNativeSqlQueriesResponse,
              SearchSparkApplicationNativeSqlQueriesPagedResponse>() {
            @Override
            public ApiFuture<SearchSparkApplicationNativeSqlQueriesPagedResponse>
                getFuturePagedResponse(
                    UnaryCallable<
                            SearchSparkApplicationNativeSqlQueriesRequest,
                            SearchSparkApplicationNativeSqlQueriesResponse>
                        callable,
                    SearchSparkApplicationNativeSqlQueriesRequest request,
                    ApiCallContext context,
                    ApiFuture<SearchSparkApplicationNativeSqlQueriesResponse> futureResponse) {
              PageContext<
                      SearchSparkApplicationNativeSqlQueriesRequest,
                      SearchSparkApplicationNativeSqlQueriesResponse,
                      NativeSqlExecutionUiData>
                  pageContext =
                      PageContext.create(
                          callable,
                          SEARCH_SPARK_APPLICATION_NATIVE_SQL_QUERIES_PAGE_STR_DESC,
                          request,
                          context);
              return SearchSparkApplicationNativeSqlQueriesPagedResponse.createAsync(
                  pageContext, futureResponse);
            }
          };

  /** Returns the object with the settings used for calls to createBatch. */
  public UnaryCallSettings<CreateBatchRequest, Operation> createBatchSettings() {
    return createBatchSettings;
  }

  /** Returns the object with the settings used for calls to createBatch. */
  public OperationCallSettings<CreateBatchRequest, Batch, BatchOperationMetadata>
      createBatchOperationSettings() {
    return createBatchOperationSettings;
  }

  /** Returns the object with the settings used for calls to getBatch. */
  public UnaryCallSettings<GetBatchRequest, Batch> getBatchSettings() {
    return getBatchSettings;
  }

  /** Returns the object with the settings used for calls to listBatches. */
  public PagedCallSettings<ListBatchesRequest, ListBatchesResponse, ListBatchesPagedResponse>
      listBatchesSettings() {
    return listBatchesSettings;
  }

  /** Returns the object with the settings used for calls to deleteBatch. */
  public UnaryCallSettings<DeleteBatchRequest, Empty> deleteBatchSettings() {
    return deleteBatchSettings;
  }

  /** Returns the object with the settings used for calls to searchSparkApplications. */
  public PagedCallSettings<
          SearchSparkApplicationsRequest,
          SearchSparkApplicationsResponse,
          SearchSparkApplicationsPagedResponse>
      searchSparkApplicationsSettings() {
    return searchSparkApplicationsSettings;
  }

  /** Returns the object with the settings used for calls to accessSparkApplication. */
  public UnaryCallSettings<AccessSparkApplicationRequest, AccessSparkApplicationResponse>
      accessSparkApplicationSettings() {
    return accessSparkApplicationSettings;
  }

  /** Returns the object with the settings used for calls to searchSparkApplicationJobs. */
  public PagedCallSettings<
          SearchSparkApplicationJobsRequest,
          SearchSparkApplicationJobsResponse,
          SearchSparkApplicationJobsPagedResponse>
      searchSparkApplicationJobsSettings() {
    return searchSparkApplicationJobsSettings;
  }

  /** Returns the object with the settings used for calls to accessSparkApplicationJob. */
  public UnaryCallSettings<AccessSparkApplicationJobRequest, AccessSparkApplicationJobResponse>
      accessSparkApplicationJobSettings() {
    return accessSparkApplicationJobSettings;
  }

  /** Returns the object with the settings used for calls to searchSparkApplicationStages. */
  public PagedCallSettings<
          SearchSparkApplicationStagesRequest,
          SearchSparkApplicationStagesResponse,
          SearchSparkApplicationStagesPagedResponse>
      searchSparkApplicationStagesSettings() {
    return searchSparkApplicationStagesSettings;
  }

  /** Returns the object with the settings used for calls to searchSparkApplicationStageAttempts. */
  public PagedCallSettings<
          SearchSparkApplicationStageAttemptsRequest,
          SearchSparkApplicationStageAttemptsResponse,
          SearchSparkApplicationStageAttemptsPagedResponse>
      searchSparkApplicationStageAttemptsSettings() {
    return searchSparkApplicationStageAttemptsSettings;
  }

  /** Returns the object with the settings used for calls to accessSparkApplicationStageAttempt. */
  public UnaryCallSettings<
          AccessSparkApplicationStageAttemptRequest, AccessSparkApplicationStageAttemptResponse>
      accessSparkApplicationStageAttemptSettings() {
    return accessSparkApplicationStageAttemptSettings;
  }

  /**
   * Returns the object with the settings used for calls to searchSparkApplicationStageAttemptTasks.
   */
  public PagedCallSettings<
          SearchSparkApplicationStageAttemptTasksRequest,
          SearchSparkApplicationStageAttemptTasksResponse,
          SearchSparkApplicationStageAttemptTasksPagedResponse>
      searchSparkApplicationStageAttemptTasksSettings() {
    return searchSparkApplicationStageAttemptTasksSettings;
  }

  /** Returns the object with the settings used for calls to searchSparkApplicationExecutors. */
  public PagedCallSettings<
          SearchSparkApplicationExecutorsRequest,
          SearchSparkApplicationExecutorsResponse,
          SearchSparkApplicationExecutorsPagedResponse>
      searchSparkApplicationExecutorsSettings() {
    return searchSparkApplicationExecutorsSettings;
  }

  /**
   * Returns the object with the settings used for calls to
   * searchSparkApplicationExecutorStageSummary.
   */
  public PagedCallSettings<
          SearchSparkApplicationExecutorStageSummaryRequest,
          SearchSparkApplicationExecutorStageSummaryResponse,
          SearchSparkApplicationExecutorStageSummaryPagedResponse>
      searchSparkApplicationExecutorStageSummarySettings() {
    return searchSparkApplicationExecutorStageSummarySettings;
  }

  /** Returns the object with the settings used for calls to searchSparkApplicationSqlQueries. */
  public PagedCallSettings<
          SearchSparkApplicationSqlQueriesRequest,
          SearchSparkApplicationSqlQueriesResponse,
          SearchSparkApplicationSqlQueriesPagedResponse>
      searchSparkApplicationSqlQueriesSettings() {
    return searchSparkApplicationSqlQueriesSettings;
  }

  /** Returns the object with the settings used for calls to accessSparkApplicationSqlQuery. */
  public UnaryCallSettings<
          AccessSparkApplicationSqlQueryRequest, AccessSparkApplicationSqlQueryResponse>
      accessSparkApplicationSqlQuerySettings() {
    return accessSparkApplicationSqlQuerySettings;
  }

  /**
   * Returns the object with the settings used for calls to accessSparkApplicationSqlSparkPlanGraph.
   */
  public UnaryCallSettings<
          AccessSparkApplicationSqlSparkPlanGraphRequest,
          AccessSparkApplicationSqlSparkPlanGraphResponse>
      accessSparkApplicationSqlSparkPlanGraphSettings() {
    return accessSparkApplicationSqlSparkPlanGraphSettings;
  }

  /**
   * Returns the object with the settings used for calls to
   * accessSparkApplicationStageRddOperationGraph.
   */
  public UnaryCallSettings<
          AccessSparkApplicationStageRddOperationGraphRequest,
          AccessSparkApplicationStageRddOperationGraphResponse>
      accessSparkApplicationStageRddOperationGraphSettings() {
    return accessSparkApplicationStageRddOperationGraphSettings;
  }

  /**
   * Returns the object with the settings used for calls to accessSparkApplicationEnvironmentInfo.
   */
  public UnaryCallSettings<
          AccessSparkApplicationEnvironmentInfoRequest,
          AccessSparkApplicationEnvironmentInfoResponse>
      accessSparkApplicationEnvironmentInfoSettings() {
    return accessSparkApplicationEnvironmentInfoSettings;
  }

  /** Returns the object with the settings used for calls to summarizeSparkApplicationJobs. */
  public UnaryCallSettings<
          SummarizeSparkApplicationJobsRequest, SummarizeSparkApplicationJobsResponse>
      summarizeSparkApplicationJobsSettings() {
    return summarizeSparkApplicationJobsSettings;
  }

  /** Returns the object with the settings used for calls to summarizeSparkApplicationStages. */
  public UnaryCallSettings<
          SummarizeSparkApplicationStagesRequest, SummarizeSparkApplicationStagesResponse>
      summarizeSparkApplicationStagesSettings() {
    return summarizeSparkApplicationStagesSettings;
  }

  /**
   * Returns the object with the settings used for calls to
   * summarizeSparkApplicationStageAttemptTasks.
   */
  public UnaryCallSettings<
          SummarizeSparkApplicationStageAttemptTasksRequest,
          SummarizeSparkApplicationStageAttemptTasksResponse>
      summarizeSparkApplicationStageAttemptTasksSettings() {
    return summarizeSparkApplicationStageAttemptTasksSettings;
  }

  /** Returns the object with the settings used for calls to summarizeSparkApplicationExecutors. */
  public UnaryCallSettings<
          SummarizeSparkApplicationExecutorsRequest, SummarizeSparkApplicationExecutorsResponse>
      summarizeSparkApplicationExecutorsSettings() {
    return summarizeSparkApplicationExecutorsSettings;
  }

  /**
   * Returns the object with the settings used for calls to searchSparkApplicationNativeSqlQueries.
   */
  public PagedCallSettings<
          SearchSparkApplicationNativeSqlQueriesRequest,
          SearchSparkApplicationNativeSqlQueriesResponse,
          SearchSparkApplicationNativeSqlQueriesPagedResponse>
      searchSparkApplicationNativeSqlQueriesSettings() {
    return searchSparkApplicationNativeSqlQueriesSettings;
  }

  /**
   * Returns the object with the settings used for calls to accessSparkApplicationNativeSqlQuery.
   */
  public UnaryCallSettings<
          AccessSparkApplicationNativeSqlQueryRequest, AccessSparkApplicationNativeSqlQueryResponse>
      accessSparkApplicationNativeSqlQuerySettings() {
    return accessSparkApplicationNativeSqlQuerySettings;
  }

  /**
   * Returns the object with the settings used for calls to accessSparkApplicationNativeBuildInfo.
   */
  public UnaryCallSettings<
          AccessSparkApplicationNativeBuildInfoRequest,
          AccessSparkApplicationNativeBuildInfoResponse>
      accessSparkApplicationNativeBuildInfoSettings() {
    return accessSparkApplicationNativeBuildInfoSettings;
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

  public BatchControllerStub createStub() throws IOException {
    if (getTransportChannelProvider()
        .getTransportName()
        .equals(GrpcTransportChannel.getGrpcTransportName())) {
      return GrpcBatchControllerStub.create(this);
    }
    if (getTransportChannelProvider()
        .getTransportName()
        .equals(HttpJsonTransportChannel.getHttpJsonTransportName())) {
      return HttpJsonBatchControllerStub.create(this);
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
            "gapic", GaxProperties.getLibraryVersion(BatchControllerStubSettings.class))
        .setTransportToken(
            GaxGrpcProperties.getGrpcTokenName(), GaxGrpcProperties.getGrpcVersion());
  }

  public static ApiClientHeaderProvider.Builder defaultHttpJsonApiClientHeaderProviderBuilder() {
    return ApiClientHeaderProvider.newBuilder()
        .setGeneratedLibToken(
            "gapic", GaxProperties.getLibraryVersion(BatchControllerStubSettings.class))
        .setTransportToken(
            GaxHttpJsonProperties.getHttpJsonTokenName(),
            GaxHttpJsonProperties.getHttpJsonVersion());
  }

  public static ApiClientHeaderProvider.Builder defaultApiClientHeaderProviderBuilder() {
    return BatchControllerStubSettings.defaultGrpcApiClientHeaderProviderBuilder();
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

  protected BatchControllerStubSettings(Builder settingsBuilder) throws IOException {
    super(settingsBuilder);

    createBatchSettings = settingsBuilder.createBatchSettings().build();
    createBatchOperationSettings = settingsBuilder.createBatchOperationSettings().build();
    getBatchSettings = settingsBuilder.getBatchSettings().build();
    listBatchesSettings = settingsBuilder.listBatchesSettings().build();
    deleteBatchSettings = settingsBuilder.deleteBatchSettings().build();
    searchSparkApplicationsSettings = settingsBuilder.searchSparkApplicationsSettings().build();
    accessSparkApplicationSettings = settingsBuilder.accessSparkApplicationSettings().build();
    searchSparkApplicationJobsSettings =
        settingsBuilder.searchSparkApplicationJobsSettings().build();
    accessSparkApplicationJobSettings = settingsBuilder.accessSparkApplicationJobSettings().build();
    searchSparkApplicationStagesSettings =
        settingsBuilder.searchSparkApplicationStagesSettings().build();
    searchSparkApplicationStageAttemptsSettings =
        settingsBuilder.searchSparkApplicationStageAttemptsSettings().build();
    accessSparkApplicationStageAttemptSettings =
        settingsBuilder.accessSparkApplicationStageAttemptSettings().build();
    searchSparkApplicationStageAttemptTasksSettings =
        settingsBuilder.searchSparkApplicationStageAttemptTasksSettings().build();
    searchSparkApplicationExecutorsSettings =
        settingsBuilder.searchSparkApplicationExecutorsSettings().build();
    searchSparkApplicationExecutorStageSummarySettings =
        settingsBuilder.searchSparkApplicationExecutorStageSummarySettings().build();
    searchSparkApplicationSqlQueriesSettings =
        settingsBuilder.searchSparkApplicationSqlQueriesSettings().build();
    accessSparkApplicationSqlQuerySettings =
        settingsBuilder.accessSparkApplicationSqlQuerySettings().build();
    accessSparkApplicationSqlSparkPlanGraphSettings =
        settingsBuilder.accessSparkApplicationSqlSparkPlanGraphSettings().build();
    accessSparkApplicationStageRddOperationGraphSettings =
        settingsBuilder.accessSparkApplicationStageRddOperationGraphSettings().build();
    accessSparkApplicationEnvironmentInfoSettings =
        settingsBuilder.accessSparkApplicationEnvironmentInfoSettings().build();
    summarizeSparkApplicationJobsSettings =
        settingsBuilder.summarizeSparkApplicationJobsSettings().build();
    summarizeSparkApplicationStagesSettings =
        settingsBuilder.summarizeSparkApplicationStagesSettings().build();
    summarizeSparkApplicationStageAttemptTasksSettings =
        settingsBuilder.summarizeSparkApplicationStageAttemptTasksSettings().build();
    summarizeSparkApplicationExecutorsSettings =
        settingsBuilder.summarizeSparkApplicationExecutorsSettings().build();
    searchSparkApplicationNativeSqlQueriesSettings =
        settingsBuilder.searchSparkApplicationNativeSqlQueriesSettings().build();
    accessSparkApplicationNativeSqlQuerySettings =
        settingsBuilder.accessSparkApplicationNativeSqlQuerySettings().build();
    accessSparkApplicationNativeBuildInfoSettings =
        settingsBuilder.accessSparkApplicationNativeBuildInfoSettings().build();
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

  /** Builder for BatchControllerStubSettings. */
  public static class Builder extends StubSettings.Builder<BatchControllerStubSettings, Builder> {
    private final ImmutableList<UnaryCallSettings.Builder<?, ?>> unaryMethodSettingsBuilders;
    private final UnaryCallSettings.Builder<CreateBatchRequest, Operation> createBatchSettings;
    private final OperationCallSettings.Builder<CreateBatchRequest, Batch, BatchOperationMetadata>
        createBatchOperationSettings;
    private final UnaryCallSettings.Builder<GetBatchRequest, Batch> getBatchSettings;
    private final PagedCallSettings.Builder<
            ListBatchesRequest, ListBatchesResponse, ListBatchesPagedResponse>
        listBatchesSettings;
    private final UnaryCallSettings.Builder<DeleteBatchRequest, Empty> deleteBatchSettings;
    private final PagedCallSettings.Builder<
            SearchSparkApplicationsRequest,
            SearchSparkApplicationsResponse,
            SearchSparkApplicationsPagedResponse>
        searchSparkApplicationsSettings;
    private final UnaryCallSettings.Builder<
            AccessSparkApplicationRequest, AccessSparkApplicationResponse>
        accessSparkApplicationSettings;
    private final PagedCallSettings.Builder<
            SearchSparkApplicationJobsRequest,
            SearchSparkApplicationJobsResponse,
            SearchSparkApplicationJobsPagedResponse>
        searchSparkApplicationJobsSettings;
    private final UnaryCallSettings.Builder<
            AccessSparkApplicationJobRequest, AccessSparkApplicationJobResponse>
        accessSparkApplicationJobSettings;
    private final PagedCallSettings.Builder<
            SearchSparkApplicationStagesRequest,
            SearchSparkApplicationStagesResponse,
            SearchSparkApplicationStagesPagedResponse>
        searchSparkApplicationStagesSettings;
    private final PagedCallSettings.Builder<
            SearchSparkApplicationStageAttemptsRequest,
            SearchSparkApplicationStageAttemptsResponse,
            SearchSparkApplicationStageAttemptsPagedResponse>
        searchSparkApplicationStageAttemptsSettings;
    private final UnaryCallSettings.Builder<
            AccessSparkApplicationStageAttemptRequest, AccessSparkApplicationStageAttemptResponse>
        accessSparkApplicationStageAttemptSettings;
    private final PagedCallSettings.Builder<
            SearchSparkApplicationStageAttemptTasksRequest,
            SearchSparkApplicationStageAttemptTasksResponse,
            SearchSparkApplicationStageAttemptTasksPagedResponse>
        searchSparkApplicationStageAttemptTasksSettings;
    private final PagedCallSettings.Builder<
            SearchSparkApplicationExecutorsRequest,
            SearchSparkApplicationExecutorsResponse,
            SearchSparkApplicationExecutorsPagedResponse>
        searchSparkApplicationExecutorsSettings;
    private final PagedCallSettings.Builder<
            SearchSparkApplicationExecutorStageSummaryRequest,
            SearchSparkApplicationExecutorStageSummaryResponse,
            SearchSparkApplicationExecutorStageSummaryPagedResponse>
        searchSparkApplicationExecutorStageSummarySettings;
    private final PagedCallSettings.Builder<
            SearchSparkApplicationSqlQueriesRequest,
            SearchSparkApplicationSqlQueriesResponse,
            SearchSparkApplicationSqlQueriesPagedResponse>
        searchSparkApplicationSqlQueriesSettings;
    private final UnaryCallSettings.Builder<
            AccessSparkApplicationSqlQueryRequest, AccessSparkApplicationSqlQueryResponse>
        accessSparkApplicationSqlQuerySettings;
    private final UnaryCallSettings.Builder<
            AccessSparkApplicationSqlSparkPlanGraphRequest,
            AccessSparkApplicationSqlSparkPlanGraphResponse>
        accessSparkApplicationSqlSparkPlanGraphSettings;
    private final UnaryCallSettings.Builder<
            AccessSparkApplicationStageRddOperationGraphRequest,
            AccessSparkApplicationStageRddOperationGraphResponse>
        accessSparkApplicationStageRddOperationGraphSettings;
    private final UnaryCallSettings.Builder<
            AccessSparkApplicationEnvironmentInfoRequest,
            AccessSparkApplicationEnvironmentInfoResponse>
        accessSparkApplicationEnvironmentInfoSettings;
    private final UnaryCallSettings.Builder<
            SummarizeSparkApplicationJobsRequest, SummarizeSparkApplicationJobsResponse>
        summarizeSparkApplicationJobsSettings;
    private final UnaryCallSettings.Builder<
            SummarizeSparkApplicationStagesRequest, SummarizeSparkApplicationStagesResponse>
        summarizeSparkApplicationStagesSettings;
    private final UnaryCallSettings.Builder<
            SummarizeSparkApplicationStageAttemptTasksRequest,
            SummarizeSparkApplicationStageAttemptTasksResponse>
        summarizeSparkApplicationStageAttemptTasksSettings;
    private final UnaryCallSettings.Builder<
            SummarizeSparkApplicationExecutorsRequest, SummarizeSparkApplicationExecutorsResponse>
        summarizeSparkApplicationExecutorsSettings;
    private final PagedCallSettings.Builder<
            SearchSparkApplicationNativeSqlQueriesRequest,
            SearchSparkApplicationNativeSqlQueriesResponse,
            SearchSparkApplicationNativeSqlQueriesPagedResponse>
        searchSparkApplicationNativeSqlQueriesSettings;
    private final UnaryCallSettings.Builder<
            AccessSparkApplicationNativeSqlQueryRequest,
            AccessSparkApplicationNativeSqlQueryResponse>
        accessSparkApplicationNativeSqlQuerySettings;
    private final UnaryCallSettings.Builder<
            AccessSparkApplicationNativeBuildInfoRequest,
            AccessSparkApplicationNativeBuildInfoResponse>
        accessSparkApplicationNativeBuildInfoSettings;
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

      createBatchSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      createBatchOperationSettings = OperationCallSettings.newBuilder();
      getBatchSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      listBatchesSettings = PagedCallSettings.newBuilder(LIST_BATCHES_PAGE_STR_FACT);
      deleteBatchSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      searchSparkApplicationsSettings =
          PagedCallSettings.newBuilder(SEARCH_SPARK_APPLICATIONS_PAGE_STR_FACT);
      accessSparkApplicationSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      searchSparkApplicationJobsSettings =
          PagedCallSettings.newBuilder(SEARCH_SPARK_APPLICATION_JOBS_PAGE_STR_FACT);
      accessSparkApplicationJobSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      searchSparkApplicationStagesSettings =
          PagedCallSettings.newBuilder(SEARCH_SPARK_APPLICATION_STAGES_PAGE_STR_FACT);
      searchSparkApplicationStageAttemptsSettings =
          PagedCallSettings.newBuilder(SEARCH_SPARK_APPLICATION_STAGE_ATTEMPTS_PAGE_STR_FACT);
      accessSparkApplicationStageAttemptSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      searchSparkApplicationStageAttemptTasksSettings =
          PagedCallSettings.newBuilder(SEARCH_SPARK_APPLICATION_STAGE_ATTEMPT_TASKS_PAGE_STR_FACT);
      searchSparkApplicationExecutorsSettings =
          PagedCallSettings.newBuilder(SEARCH_SPARK_APPLICATION_EXECUTORS_PAGE_STR_FACT);
      searchSparkApplicationExecutorStageSummarySettings =
          PagedCallSettings.newBuilder(
              SEARCH_SPARK_APPLICATION_EXECUTOR_STAGE_SUMMARY_PAGE_STR_FACT);
      searchSparkApplicationSqlQueriesSettings =
          PagedCallSettings.newBuilder(SEARCH_SPARK_APPLICATION_SQL_QUERIES_PAGE_STR_FACT);
      accessSparkApplicationSqlQuerySettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      accessSparkApplicationSqlSparkPlanGraphSettings =
          UnaryCallSettings.newUnaryCallSettingsBuilder();
      accessSparkApplicationStageRddOperationGraphSettings =
          UnaryCallSettings.newUnaryCallSettingsBuilder();
      accessSparkApplicationEnvironmentInfoSettings =
          UnaryCallSettings.newUnaryCallSettingsBuilder();
      summarizeSparkApplicationJobsSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      summarizeSparkApplicationStagesSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      summarizeSparkApplicationStageAttemptTasksSettings =
          UnaryCallSettings.newUnaryCallSettingsBuilder();
      summarizeSparkApplicationExecutorsSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      searchSparkApplicationNativeSqlQueriesSettings =
          PagedCallSettings.newBuilder(SEARCH_SPARK_APPLICATION_NATIVE_SQL_QUERIES_PAGE_STR_FACT);
      accessSparkApplicationNativeSqlQuerySettings =
          UnaryCallSettings.newUnaryCallSettingsBuilder();
      accessSparkApplicationNativeBuildInfoSettings =
          UnaryCallSettings.newUnaryCallSettingsBuilder();
      setIamPolicySettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      getIamPolicySettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      testIamPermissionsSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();

      unaryMethodSettingsBuilders =
          ImmutableList.<UnaryCallSettings.Builder<?, ?>>of(
              createBatchSettings,
              getBatchSettings,
              listBatchesSettings,
              deleteBatchSettings,
              searchSparkApplicationsSettings,
              accessSparkApplicationSettings,
              searchSparkApplicationJobsSettings,
              accessSparkApplicationJobSettings,
              searchSparkApplicationStagesSettings,
              searchSparkApplicationStageAttemptsSettings,
              accessSparkApplicationStageAttemptSettings,
              searchSparkApplicationStageAttemptTasksSettings,
              searchSparkApplicationExecutorsSettings,
              searchSparkApplicationExecutorStageSummarySettings,
              searchSparkApplicationSqlQueriesSettings,
              accessSparkApplicationSqlQuerySettings,
              accessSparkApplicationSqlSparkPlanGraphSettings,
              accessSparkApplicationStageRddOperationGraphSettings,
              accessSparkApplicationEnvironmentInfoSettings,
              summarizeSparkApplicationJobsSettings,
              summarizeSparkApplicationStagesSettings,
              summarizeSparkApplicationStageAttemptTasksSettings,
              summarizeSparkApplicationExecutorsSettings,
              searchSparkApplicationNativeSqlQueriesSettings,
              accessSparkApplicationNativeSqlQuerySettings,
              accessSparkApplicationNativeBuildInfoSettings,
              setIamPolicySettings,
              getIamPolicySettings,
              testIamPermissionsSettings);
      initDefaults(this);
    }

    protected Builder(BatchControllerStubSettings settings) {
      super(settings);

      createBatchSettings = settings.createBatchSettings.toBuilder();
      createBatchOperationSettings = settings.createBatchOperationSettings.toBuilder();
      getBatchSettings = settings.getBatchSettings.toBuilder();
      listBatchesSettings = settings.listBatchesSettings.toBuilder();
      deleteBatchSettings = settings.deleteBatchSettings.toBuilder();
      searchSparkApplicationsSettings = settings.searchSparkApplicationsSettings.toBuilder();
      accessSparkApplicationSettings = settings.accessSparkApplicationSettings.toBuilder();
      searchSparkApplicationJobsSettings = settings.searchSparkApplicationJobsSettings.toBuilder();
      accessSparkApplicationJobSettings = settings.accessSparkApplicationJobSettings.toBuilder();
      searchSparkApplicationStagesSettings =
          settings.searchSparkApplicationStagesSettings.toBuilder();
      searchSparkApplicationStageAttemptsSettings =
          settings.searchSparkApplicationStageAttemptsSettings.toBuilder();
      accessSparkApplicationStageAttemptSettings =
          settings.accessSparkApplicationStageAttemptSettings.toBuilder();
      searchSparkApplicationStageAttemptTasksSettings =
          settings.searchSparkApplicationStageAttemptTasksSettings.toBuilder();
      searchSparkApplicationExecutorsSettings =
          settings.searchSparkApplicationExecutorsSettings.toBuilder();
      searchSparkApplicationExecutorStageSummarySettings =
          settings.searchSparkApplicationExecutorStageSummarySettings.toBuilder();
      searchSparkApplicationSqlQueriesSettings =
          settings.searchSparkApplicationSqlQueriesSettings.toBuilder();
      accessSparkApplicationSqlQuerySettings =
          settings.accessSparkApplicationSqlQuerySettings.toBuilder();
      accessSparkApplicationSqlSparkPlanGraphSettings =
          settings.accessSparkApplicationSqlSparkPlanGraphSettings.toBuilder();
      accessSparkApplicationStageRddOperationGraphSettings =
          settings.accessSparkApplicationStageRddOperationGraphSettings.toBuilder();
      accessSparkApplicationEnvironmentInfoSettings =
          settings.accessSparkApplicationEnvironmentInfoSettings.toBuilder();
      summarizeSparkApplicationJobsSettings =
          settings.summarizeSparkApplicationJobsSettings.toBuilder();
      summarizeSparkApplicationStagesSettings =
          settings.summarizeSparkApplicationStagesSettings.toBuilder();
      summarizeSparkApplicationStageAttemptTasksSettings =
          settings.summarizeSparkApplicationStageAttemptTasksSettings.toBuilder();
      summarizeSparkApplicationExecutorsSettings =
          settings.summarizeSparkApplicationExecutorsSettings.toBuilder();
      searchSparkApplicationNativeSqlQueriesSettings =
          settings.searchSparkApplicationNativeSqlQueriesSettings.toBuilder();
      accessSparkApplicationNativeSqlQuerySettings =
          settings.accessSparkApplicationNativeSqlQuerySettings.toBuilder();
      accessSparkApplicationNativeBuildInfoSettings =
          settings.accessSparkApplicationNativeBuildInfoSettings.toBuilder();
      setIamPolicySettings = settings.setIamPolicySettings.toBuilder();
      getIamPolicySettings = settings.getIamPolicySettings.toBuilder();
      testIamPermissionsSettings = settings.testIamPermissionsSettings.toBuilder();

      unaryMethodSettingsBuilders =
          ImmutableList.<UnaryCallSettings.Builder<?, ?>>of(
              createBatchSettings,
              getBatchSettings,
              listBatchesSettings,
              deleteBatchSettings,
              searchSparkApplicationsSettings,
              accessSparkApplicationSettings,
              searchSparkApplicationJobsSettings,
              accessSparkApplicationJobSettings,
              searchSparkApplicationStagesSettings,
              searchSparkApplicationStageAttemptsSettings,
              accessSparkApplicationStageAttemptSettings,
              searchSparkApplicationStageAttemptTasksSettings,
              searchSparkApplicationExecutorsSettings,
              searchSparkApplicationExecutorStageSummarySettings,
              searchSparkApplicationSqlQueriesSettings,
              accessSparkApplicationSqlQuerySettings,
              accessSparkApplicationSqlSparkPlanGraphSettings,
              accessSparkApplicationStageRddOperationGraphSettings,
              accessSparkApplicationEnvironmentInfoSettings,
              summarizeSparkApplicationJobsSettings,
              summarizeSparkApplicationStagesSettings,
              summarizeSparkApplicationStageAttemptTasksSettings,
              summarizeSparkApplicationExecutorsSettings,
              searchSparkApplicationNativeSqlQueriesSettings,
              accessSparkApplicationNativeSqlQuerySettings,
              accessSparkApplicationNativeBuildInfoSettings,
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
          .createBatchSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .getBatchSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .listBatchesSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .deleteBatchSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .searchSparkApplicationsSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .accessSparkApplicationSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .searchSparkApplicationJobsSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .accessSparkApplicationJobSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .searchSparkApplicationStagesSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .searchSparkApplicationStageAttemptsSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .accessSparkApplicationStageAttemptSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .searchSparkApplicationStageAttemptTasksSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .searchSparkApplicationExecutorsSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .searchSparkApplicationExecutorStageSummarySettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .searchSparkApplicationSqlQueriesSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .accessSparkApplicationSqlQuerySettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .accessSparkApplicationSqlSparkPlanGraphSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .accessSparkApplicationStageRddOperationGraphSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .accessSparkApplicationEnvironmentInfoSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .summarizeSparkApplicationJobsSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .summarizeSparkApplicationStagesSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .summarizeSparkApplicationStageAttemptTasksSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .summarizeSparkApplicationExecutorsSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .searchSparkApplicationNativeSqlQueriesSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .accessSparkApplicationNativeSqlQuerySettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .accessSparkApplicationNativeBuildInfoSettings()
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
          .createBatchOperationSettings()
          .setInitialCallSettings(
              UnaryCallSettings.<CreateBatchRequest, OperationSnapshot>newUnaryCallSettingsBuilder()
                  .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
                  .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"))
                  .build())
          .setResponseTransformer(
              ProtoOperationTransformers.ResponseTransformer.create(Batch.class))
          .setMetadataTransformer(
              ProtoOperationTransformers.MetadataTransformer.create(BatchOperationMetadata.class))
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

    /** Returns the builder for the settings used for calls to createBatch. */
    public UnaryCallSettings.Builder<CreateBatchRequest, Operation> createBatchSettings() {
      return createBatchSettings;
    }

    /** Returns the builder for the settings used for calls to createBatch. */
    public OperationCallSettings.Builder<CreateBatchRequest, Batch, BatchOperationMetadata>
        createBatchOperationSettings() {
      return createBatchOperationSettings;
    }

    /** Returns the builder for the settings used for calls to getBatch. */
    public UnaryCallSettings.Builder<GetBatchRequest, Batch> getBatchSettings() {
      return getBatchSettings;
    }

    /** Returns the builder for the settings used for calls to listBatches. */
    public PagedCallSettings.Builder<
            ListBatchesRequest, ListBatchesResponse, ListBatchesPagedResponse>
        listBatchesSettings() {
      return listBatchesSettings;
    }

    /** Returns the builder for the settings used for calls to deleteBatch. */
    public UnaryCallSettings.Builder<DeleteBatchRequest, Empty> deleteBatchSettings() {
      return deleteBatchSettings;
    }

    /** Returns the builder for the settings used for calls to searchSparkApplications. */
    public PagedCallSettings.Builder<
            SearchSparkApplicationsRequest,
            SearchSparkApplicationsResponse,
            SearchSparkApplicationsPagedResponse>
        searchSparkApplicationsSettings() {
      return searchSparkApplicationsSettings;
    }

    /** Returns the builder for the settings used for calls to accessSparkApplication. */
    public UnaryCallSettings.Builder<AccessSparkApplicationRequest, AccessSparkApplicationResponse>
        accessSparkApplicationSettings() {
      return accessSparkApplicationSettings;
    }

    /** Returns the builder for the settings used for calls to searchSparkApplicationJobs. */
    public PagedCallSettings.Builder<
            SearchSparkApplicationJobsRequest,
            SearchSparkApplicationJobsResponse,
            SearchSparkApplicationJobsPagedResponse>
        searchSparkApplicationJobsSettings() {
      return searchSparkApplicationJobsSettings;
    }

    /** Returns the builder for the settings used for calls to accessSparkApplicationJob. */
    public UnaryCallSettings.Builder<
            AccessSparkApplicationJobRequest, AccessSparkApplicationJobResponse>
        accessSparkApplicationJobSettings() {
      return accessSparkApplicationJobSettings;
    }

    /** Returns the builder for the settings used for calls to searchSparkApplicationStages. */
    public PagedCallSettings.Builder<
            SearchSparkApplicationStagesRequest,
            SearchSparkApplicationStagesResponse,
            SearchSparkApplicationStagesPagedResponse>
        searchSparkApplicationStagesSettings() {
      return searchSparkApplicationStagesSettings;
    }

    /**
     * Returns the builder for the settings used for calls to searchSparkApplicationStageAttempts.
     */
    public PagedCallSettings.Builder<
            SearchSparkApplicationStageAttemptsRequest,
            SearchSparkApplicationStageAttemptsResponse,
            SearchSparkApplicationStageAttemptsPagedResponse>
        searchSparkApplicationStageAttemptsSettings() {
      return searchSparkApplicationStageAttemptsSettings;
    }

    /**
     * Returns the builder for the settings used for calls to accessSparkApplicationStageAttempt.
     */
    public UnaryCallSettings.Builder<
            AccessSparkApplicationStageAttemptRequest, AccessSparkApplicationStageAttemptResponse>
        accessSparkApplicationStageAttemptSettings() {
      return accessSparkApplicationStageAttemptSettings;
    }

    /**
     * Returns the builder for the settings used for calls to
     * searchSparkApplicationStageAttemptTasks.
     */
    public PagedCallSettings.Builder<
            SearchSparkApplicationStageAttemptTasksRequest,
            SearchSparkApplicationStageAttemptTasksResponse,
            SearchSparkApplicationStageAttemptTasksPagedResponse>
        searchSparkApplicationStageAttemptTasksSettings() {
      return searchSparkApplicationStageAttemptTasksSettings;
    }

    /** Returns the builder for the settings used for calls to searchSparkApplicationExecutors. */
    public PagedCallSettings.Builder<
            SearchSparkApplicationExecutorsRequest,
            SearchSparkApplicationExecutorsResponse,
            SearchSparkApplicationExecutorsPagedResponse>
        searchSparkApplicationExecutorsSettings() {
      return searchSparkApplicationExecutorsSettings;
    }

    /**
     * Returns the builder for the settings used for calls to
     * searchSparkApplicationExecutorStageSummary.
     */
    public PagedCallSettings.Builder<
            SearchSparkApplicationExecutorStageSummaryRequest,
            SearchSparkApplicationExecutorStageSummaryResponse,
            SearchSparkApplicationExecutorStageSummaryPagedResponse>
        searchSparkApplicationExecutorStageSummarySettings() {
      return searchSparkApplicationExecutorStageSummarySettings;
    }

    /** Returns the builder for the settings used for calls to searchSparkApplicationSqlQueries. */
    public PagedCallSettings.Builder<
            SearchSparkApplicationSqlQueriesRequest,
            SearchSparkApplicationSqlQueriesResponse,
            SearchSparkApplicationSqlQueriesPagedResponse>
        searchSparkApplicationSqlQueriesSettings() {
      return searchSparkApplicationSqlQueriesSettings;
    }

    /** Returns the builder for the settings used for calls to accessSparkApplicationSqlQuery. */
    public UnaryCallSettings.Builder<
            AccessSparkApplicationSqlQueryRequest, AccessSparkApplicationSqlQueryResponse>
        accessSparkApplicationSqlQuerySettings() {
      return accessSparkApplicationSqlQuerySettings;
    }

    /**
     * Returns the builder for the settings used for calls to
     * accessSparkApplicationSqlSparkPlanGraph.
     */
    public UnaryCallSettings.Builder<
            AccessSparkApplicationSqlSparkPlanGraphRequest,
            AccessSparkApplicationSqlSparkPlanGraphResponse>
        accessSparkApplicationSqlSparkPlanGraphSettings() {
      return accessSparkApplicationSqlSparkPlanGraphSettings;
    }

    /**
     * Returns the builder for the settings used for calls to
     * accessSparkApplicationStageRddOperationGraph.
     */
    public UnaryCallSettings.Builder<
            AccessSparkApplicationStageRddOperationGraphRequest,
            AccessSparkApplicationStageRddOperationGraphResponse>
        accessSparkApplicationStageRddOperationGraphSettings() {
      return accessSparkApplicationStageRddOperationGraphSettings;
    }

    /**
     * Returns the builder for the settings used for calls to accessSparkApplicationEnvironmentInfo.
     */
    public UnaryCallSettings.Builder<
            AccessSparkApplicationEnvironmentInfoRequest,
            AccessSparkApplicationEnvironmentInfoResponse>
        accessSparkApplicationEnvironmentInfoSettings() {
      return accessSparkApplicationEnvironmentInfoSettings;
    }

    /** Returns the builder for the settings used for calls to summarizeSparkApplicationJobs. */
    public UnaryCallSettings.Builder<
            SummarizeSparkApplicationJobsRequest, SummarizeSparkApplicationJobsResponse>
        summarizeSparkApplicationJobsSettings() {
      return summarizeSparkApplicationJobsSettings;
    }

    /** Returns the builder for the settings used for calls to summarizeSparkApplicationStages. */
    public UnaryCallSettings.Builder<
            SummarizeSparkApplicationStagesRequest, SummarizeSparkApplicationStagesResponse>
        summarizeSparkApplicationStagesSettings() {
      return summarizeSparkApplicationStagesSettings;
    }

    /**
     * Returns the builder for the settings used for calls to
     * summarizeSparkApplicationStageAttemptTasks.
     */
    public UnaryCallSettings.Builder<
            SummarizeSparkApplicationStageAttemptTasksRequest,
            SummarizeSparkApplicationStageAttemptTasksResponse>
        summarizeSparkApplicationStageAttemptTasksSettings() {
      return summarizeSparkApplicationStageAttemptTasksSettings;
    }

    /**
     * Returns the builder for the settings used for calls to summarizeSparkApplicationExecutors.
     */
    public UnaryCallSettings.Builder<
            SummarizeSparkApplicationExecutorsRequest, SummarizeSparkApplicationExecutorsResponse>
        summarizeSparkApplicationExecutorsSettings() {
      return summarizeSparkApplicationExecutorsSettings;
    }

    /**
     * Returns the builder for the settings used for calls to
     * searchSparkApplicationNativeSqlQueries.
     */
    public PagedCallSettings.Builder<
            SearchSparkApplicationNativeSqlQueriesRequest,
            SearchSparkApplicationNativeSqlQueriesResponse,
            SearchSparkApplicationNativeSqlQueriesPagedResponse>
        searchSparkApplicationNativeSqlQueriesSettings() {
      return searchSparkApplicationNativeSqlQueriesSettings;
    }

    /**
     * Returns the builder for the settings used for calls to accessSparkApplicationNativeSqlQuery.
     */
    public UnaryCallSettings.Builder<
            AccessSparkApplicationNativeSqlQueryRequest,
            AccessSparkApplicationNativeSqlQueryResponse>
        accessSparkApplicationNativeSqlQuerySettings() {
      return accessSparkApplicationNativeSqlQuerySettings;
    }

    /**
     * Returns the builder for the settings used for calls to accessSparkApplicationNativeBuildInfo.
     */
    public UnaryCallSettings.Builder<
            AccessSparkApplicationNativeBuildInfoRequest,
            AccessSparkApplicationNativeBuildInfoResponse>
        accessSparkApplicationNativeBuildInfoSettings() {
      return accessSparkApplicationNativeBuildInfoSettings;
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
    public BatchControllerStubSettings build() throws IOException {
      return new BatchControllerStubSettings(this);
    }
  }
}

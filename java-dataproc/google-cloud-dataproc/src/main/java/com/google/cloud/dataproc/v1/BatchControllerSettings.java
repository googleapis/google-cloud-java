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

package com.google.cloud.dataproc.v1;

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
import com.google.api.core.BetaApi;
import com.google.api.gax.core.GoogleCredentialsProvider;
import com.google.api.gax.core.InstantiatingExecutorProvider;
import com.google.api.gax.grpc.InstantiatingGrpcChannelProvider;
import com.google.api.gax.httpjson.InstantiatingHttpJsonChannelProvider;
import com.google.api.gax.rpc.ApiClientHeaderProvider;
import com.google.api.gax.rpc.ClientContext;
import com.google.api.gax.rpc.ClientSettings;
import com.google.api.gax.rpc.OperationCallSettings;
import com.google.api.gax.rpc.PagedCallSettings;
import com.google.api.gax.rpc.TransportChannelProvider;
import com.google.api.gax.rpc.UnaryCallSettings;
import com.google.cloud.dataproc.v1.stub.BatchControllerStubSettings;
import com.google.iam.v1.GetIamPolicyRequest;
import com.google.iam.v1.Policy;
import com.google.iam.v1.SetIamPolicyRequest;
import com.google.iam.v1.TestIamPermissionsRequest;
import com.google.iam.v1.TestIamPermissionsResponse;
import com.google.longrunning.Operation;
import com.google.protobuf.Empty;
import java.io.IOException;
import java.util.List;
import javax.annotation.Generated;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

// AUTO-GENERATED DOCUMENTATION AND CLASS.
/**
 * Settings class to configure an instance of {@link BatchControllerClient}.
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
 * BatchControllerSettings.Builder batchControllerSettingsBuilder =
 *     BatchControllerSettings.newBuilder();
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
 * BatchControllerSettings batchControllerSettings = batchControllerSettingsBuilder.build();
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
 * BatchControllerSettings.Builder batchControllerSettingsBuilder =
 *     BatchControllerSettings.newBuilder();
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
public class BatchControllerSettings extends ClientSettings<BatchControllerSettings> {

  /** Returns the object with the settings used for calls to createBatch. */
  public UnaryCallSettings<CreateBatchRequest, Operation> createBatchSettings() {
    return ((BatchControllerStubSettings) getStubSettings()).createBatchSettings();
  }

  /** Returns the object with the settings used for calls to createBatch. */
  public OperationCallSettings<CreateBatchRequest, Batch, BatchOperationMetadata>
      createBatchOperationSettings() {
    return ((BatchControllerStubSettings) getStubSettings()).createBatchOperationSettings();
  }

  /** Returns the object with the settings used for calls to getBatch. */
  public UnaryCallSettings<GetBatchRequest, Batch> getBatchSettings() {
    return ((BatchControllerStubSettings) getStubSettings()).getBatchSettings();
  }

  /** Returns the object with the settings used for calls to listBatches. */
  public PagedCallSettings<ListBatchesRequest, ListBatchesResponse, ListBatchesPagedResponse>
      listBatchesSettings() {
    return ((BatchControllerStubSettings) getStubSettings()).listBatchesSettings();
  }

  /** Returns the object with the settings used for calls to deleteBatch. */
  public UnaryCallSettings<DeleteBatchRequest, Empty> deleteBatchSettings() {
    return ((BatchControllerStubSettings) getStubSettings()).deleteBatchSettings();
  }

  /** Returns the object with the settings used for calls to searchSparkApplications. */
  public PagedCallSettings<
          SearchSparkApplicationsRequest,
          SearchSparkApplicationsResponse,
          SearchSparkApplicationsPagedResponse>
      searchSparkApplicationsSettings() {
    return ((BatchControllerStubSettings) getStubSettings()).searchSparkApplicationsSettings();
  }

  /** Returns the object with the settings used for calls to accessSparkApplication. */
  public UnaryCallSettings<AccessSparkApplicationRequest, AccessSparkApplicationResponse>
      accessSparkApplicationSettings() {
    return ((BatchControllerStubSettings) getStubSettings()).accessSparkApplicationSettings();
  }

  /** Returns the object with the settings used for calls to searchSparkApplicationJobs. */
  public PagedCallSettings<
          SearchSparkApplicationJobsRequest,
          SearchSparkApplicationJobsResponse,
          SearchSparkApplicationJobsPagedResponse>
      searchSparkApplicationJobsSettings() {
    return ((BatchControllerStubSettings) getStubSettings()).searchSparkApplicationJobsSettings();
  }

  /** Returns the object with the settings used for calls to accessSparkApplicationJob. */
  public UnaryCallSettings<AccessSparkApplicationJobRequest, AccessSparkApplicationJobResponse>
      accessSparkApplicationJobSettings() {
    return ((BatchControllerStubSettings) getStubSettings()).accessSparkApplicationJobSettings();
  }

  /** Returns the object with the settings used for calls to searchSparkApplicationStages. */
  public PagedCallSettings<
          SearchSparkApplicationStagesRequest,
          SearchSparkApplicationStagesResponse,
          SearchSparkApplicationStagesPagedResponse>
      searchSparkApplicationStagesSettings() {
    return ((BatchControllerStubSettings) getStubSettings()).searchSparkApplicationStagesSettings();
  }

  /** Returns the object with the settings used for calls to searchSparkApplicationStageAttempts. */
  public PagedCallSettings<
          SearchSparkApplicationStageAttemptsRequest,
          SearchSparkApplicationStageAttemptsResponse,
          SearchSparkApplicationStageAttemptsPagedResponse>
      searchSparkApplicationStageAttemptsSettings() {
    return ((BatchControllerStubSettings) getStubSettings())
        .searchSparkApplicationStageAttemptsSettings();
  }

  /** Returns the object with the settings used for calls to accessSparkApplicationStageAttempt. */
  public UnaryCallSettings<
          AccessSparkApplicationStageAttemptRequest, AccessSparkApplicationStageAttemptResponse>
      accessSparkApplicationStageAttemptSettings() {
    return ((BatchControllerStubSettings) getStubSettings())
        .accessSparkApplicationStageAttemptSettings();
  }

  /**
   * Returns the object with the settings used for calls to searchSparkApplicationStageAttemptTasks.
   */
  public PagedCallSettings<
          SearchSparkApplicationStageAttemptTasksRequest,
          SearchSparkApplicationStageAttemptTasksResponse,
          SearchSparkApplicationStageAttemptTasksPagedResponse>
      searchSparkApplicationStageAttemptTasksSettings() {
    return ((BatchControllerStubSettings) getStubSettings())
        .searchSparkApplicationStageAttemptTasksSettings();
  }

  /** Returns the object with the settings used for calls to searchSparkApplicationExecutors. */
  public PagedCallSettings<
          SearchSparkApplicationExecutorsRequest,
          SearchSparkApplicationExecutorsResponse,
          SearchSparkApplicationExecutorsPagedResponse>
      searchSparkApplicationExecutorsSettings() {
    return ((BatchControllerStubSettings) getStubSettings())
        .searchSparkApplicationExecutorsSettings();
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
    return ((BatchControllerStubSettings) getStubSettings())
        .searchSparkApplicationExecutorStageSummarySettings();
  }

  /** Returns the object with the settings used for calls to searchSparkApplicationSqlQueries. */
  public PagedCallSettings<
          SearchSparkApplicationSqlQueriesRequest,
          SearchSparkApplicationSqlQueriesResponse,
          SearchSparkApplicationSqlQueriesPagedResponse>
      searchSparkApplicationSqlQueriesSettings() {
    return ((BatchControllerStubSettings) getStubSettings())
        .searchSparkApplicationSqlQueriesSettings();
  }

  /** Returns the object with the settings used for calls to accessSparkApplicationSqlQuery. */
  public UnaryCallSettings<
          AccessSparkApplicationSqlQueryRequest, AccessSparkApplicationSqlQueryResponse>
      accessSparkApplicationSqlQuerySettings() {
    return ((BatchControllerStubSettings) getStubSettings())
        .accessSparkApplicationSqlQuerySettings();
  }

  /**
   * Returns the object with the settings used for calls to accessSparkApplicationSqlSparkPlanGraph.
   */
  public UnaryCallSettings<
          AccessSparkApplicationSqlSparkPlanGraphRequest,
          AccessSparkApplicationSqlSparkPlanGraphResponse>
      accessSparkApplicationSqlSparkPlanGraphSettings() {
    return ((BatchControllerStubSettings) getStubSettings())
        .accessSparkApplicationSqlSparkPlanGraphSettings();
  }

  /**
   * Returns the object with the settings used for calls to
   * accessSparkApplicationStageRddOperationGraph.
   */
  public UnaryCallSettings<
          AccessSparkApplicationStageRddOperationGraphRequest,
          AccessSparkApplicationStageRddOperationGraphResponse>
      accessSparkApplicationStageRddOperationGraphSettings() {
    return ((BatchControllerStubSettings) getStubSettings())
        .accessSparkApplicationStageRddOperationGraphSettings();
  }

  /**
   * Returns the object with the settings used for calls to accessSparkApplicationEnvironmentInfo.
   */
  public UnaryCallSettings<
          AccessSparkApplicationEnvironmentInfoRequest,
          AccessSparkApplicationEnvironmentInfoResponse>
      accessSparkApplicationEnvironmentInfoSettings() {
    return ((BatchControllerStubSettings) getStubSettings())
        .accessSparkApplicationEnvironmentInfoSettings();
  }

  /** Returns the object with the settings used for calls to summarizeSparkApplicationJobs. */
  public UnaryCallSettings<
          SummarizeSparkApplicationJobsRequest, SummarizeSparkApplicationJobsResponse>
      summarizeSparkApplicationJobsSettings() {
    return ((BatchControllerStubSettings) getStubSettings())
        .summarizeSparkApplicationJobsSettings();
  }

  /** Returns the object with the settings used for calls to summarizeSparkApplicationStages. */
  public UnaryCallSettings<
          SummarizeSparkApplicationStagesRequest, SummarizeSparkApplicationStagesResponse>
      summarizeSparkApplicationStagesSettings() {
    return ((BatchControllerStubSettings) getStubSettings())
        .summarizeSparkApplicationStagesSettings();
  }

  /**
   * Returns the object with the settings used for calls to
   * summarizeSparkApplicationStageAttemptTasks.
   */
  public UnaryCallSettings<
          SummarizeSparkApplicationStageAttemptTasksRequest,
          SummarizeSparkApplicationStageAttemptTasksResponse>
      summarizeSparkApplicationStageAttemptTasksSettings() {
    return ((BatchControllerStubSettings) getStubSettings())
        .summarizeSparkApplicationStageAttemptTasksSettings();
  }

  /** Returns the object with the settings used for calls to summarizeSparkApplicationExecutors. */
  public UnaryCallSettings<
          SummarizeSparkApplicationExecutorsRequest, SummarizeSparkApplicationExecutorsResponse>
      summarizeSparkApplicationExecutorsSettings() {
    return ((BatchControllerStubSettings) getStubSettings())
        .summarizeSparkApplicationExecutorsSettings();
  }

  /**
   * Returns the object with the settings used for calls to searchSparkApplicationNativeSqlQueries.
   */
  public PagedCallSettings<
          SearchSparkApplicationNativeSqlQueriesRequest,
          SearchSparkApplicationNativeSqlQueriesResponse,
          SearchSparkApplicationNativeSqlQueriesPagedResponse>
      searchSparkApplicationNativeSqlQueriesSettings() {
    return ((BatchControllerStubSettings) getStubSettings())
        .searchSparkApplicationNativeSqlQueriesSettings();
  }

  /**
   * Returns the object with the settings used for calls to accessSparkApplicationNativeSqlQuery.
   */
  public UnaryCallSettings<
          AccessSparkApplicationNativeSqlQueryRequest, AccessSparkApplicationNativeSqlQueryResponse>
      accessSparkApplicationNativeSqlQuerySettings() {
    return ((BatchControllerStubSettings) getStubSettings())
        .accessSparkApplicationNativeSqlQuerySettings();
  }

  /**
   * Returns the object with the settings used for calls to accessSparkApplicationNativeBuildInfo.
   */
  public UnaryCallSettings<
          AccessSparkApplicationNativeBuildInfoRequest,
          AccessSparkApplicationNativeBuildInfoResponse>
      accessSparkApplicationNativeBuildInfoSettings() {
    return ((BatchControllerStubSettings) getStubSettings())
        .accessSparkApplicationNativeBuildInfoSettings();
  }

  /** Returns the object with the settings used for calls to setIamPolicy. */
  public UnaryCallSettings<SetIamPolicyRequest, Policy> setIamPolicySettings() {
    return ((BatchControllerStubSettings) getStubSettings()).setIamPolicySettings();
  }

  /** Returns the object with the settings used for calls to getIamPolicy. */
  public UnaryCallSettings<GetIamPolicyRequest, Policy> getIamPolicySettings() {
    return ((BatchControllerStubSettings) getStubSettings()).getIamPolicySettings();
  }

  /** Returns the object with the settings used for calls to testIamPermissions. */
  public UnaryCallSettings<TestIamPermissionsRequest, TestIamPermissionsResponse>
      testIamPermissionsSettings() {
    return ((BatchControllerStubSettings) getStubSettings()).testIamPermissionsSettings();
  }

  public static final BatchControllerSettings create(BatchControllerStubSettings stub)
      throws IOException {
    return new BatchControllerSettings.Builder(stub.toBuilder()).build();
  }

  /** Returns a builder for the default ExecutorProvider for this service. */
  public static InstantiatingExecutorProvider.Builder defaultExecutorProviderBuilder() {
    return BatchControllerStubSettings.defaultExecutorProviderBuilder();
  }

  /** Returns the default service endpoint. */
  public static String getDefaultEndpoint() {
    return BatchControllerStubSettings.getDefaultEndpoint();
  }

  /** Returns the default service scopes. */
  public static List<String> getDefaultServiceScopes() {
    return BatchControllerStubSettings.getDefaultServiceScopes();
  }

  /** Returns a builder for the default credentials for this service. */
  public static GoogleCredentialsProvider.Builder defaultCredentialsProviderBuilder() {
    return BatchControllerStubSettings.defaultCredentialsProviderBuilder();
  }

  /** Returns a builder for the default gRPC ChannelProvider for this service. */
  public static InstantiatingGrpcChannelProvider.Builder defaultGrpcTransportProviderBuilder() {
    return BatchControllerStubSettings.defaultGrpcTransportProviderBuilder();
  }

  /** Returns a builder for the default REST ChannelProvider for this service. */
  @BetaApi
  public static InstantiatingHttpJsonChannelProvider.Builder
      defaultHttpJsonTransportProviderBuilder() {
    return BatchControllerStubSettings.defaultHttpJsonTransportProviderBuilder();
  }

  public static TransportChannelProvider defaultTransportChannelProvider() {
    return BatchControllerStubSettings.defaultTransportChannelProvider();
  }

  public static ApiClientHeaderProvider.Builder defaultApiClientHeaderProviderBuilder() {
    return BatchControllerStubSettings.defaultApiClientHeaderProviderBuilder();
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

  protected BatchControllerSettings(Builder settingsBuilder) throws IOException {
    super(settingsBuilder);
  }

  /** Builder for BatchControllerSettings. */
  public static class Builder extends ClientSettings.Builder<BatchControllerSettings, Builder> {

    protected Builder() throws IOException {
      this(((ClientContext) null));
    }

    protected Builder(@Nullable ClientContext clientContext) {
      super(BatchControllerStubSettings.newBuilder(clientContext));
    }

    protected Builder(BatchControllerSettings settings) {
      super(settings.getStubSettings().toBuilder());
    }

    protected Builder(BatchControllerStubSettings.Builder stubSettings) {
      super(stubSettings);
    }

    private static Builder createDefault() {
      return new Builder(BatchControllerStubSettings.newBuilder());
    }

    private static Builder createHttpJsonDefault() {
      return new Builder(BatchControllerStubSettings.newHttpJsonBuilder());
    }

    public BatchControllerStubSettings.Builder getStubSettingsBuilder() {
      return ((BatchControllerStubSettings.Builder) getStubSettings());
    }

    /**
     * Applies the given settings updater function to all of the unary API methods in this service.
     *
     * <p>Note: This method does not support applying settings to streaming methods.
     */
    public Builder applyToAllUnaryMethods(
        ApiFunction<UnaryCallSettings.Builder<?, ?>, Void> settingsUpdater) {
      super.applyToAllUnaryMethods(
          getStubSettingsBuilder().unaryMethodSettingsBuilders(), settingsUpdater);
      return this;
    }

    /** Returns the builder for the settings used for calls to createBatch. */
    public UnaryCallSettings.Builder<CreateBatchRequest, Operation> createBatchSettings() {
      return getStubSettingsBuilder().createBatchSettings();
    }

    /** Returns the builder for the settings used for calls to createBatch. */
    public OperationCallSettings.Builder<CreateBatchRequest, Batch, BatchOperationMetadata>
        createBatchOperationSettings() {
      return getStubSettingsBuilder().createBatchOperationSettings();
    }

    /** Returns the builder for the settings used for calls to getBatch. */
    public UnaryCallSettings.Builder<GetBatchRequest, Batch> getBatchSettings() {
      return getStubSettingsBuilder().getBatchSettings();
    }

    /** Returns the builder for the settings used for calls to listBatches. */
    public PagedCallSettings.Builder<
            ListBatchesRequest, ListBatchesResponse, ListBatchesPagedResponse>
        listBatchesSettings() {
      return getStubSettingsBuilder().listBatchesSettings();
    }

    /** Returns the builder for the settings used for calls to deleteBatch. */
    public UnaryCallSettings.Builder<DeleteBatchRequest, Empty> deleteBatchSettings() {
      return getStubSettingsBuilder().deleteBatchSettings();
    }

    /** Returns the builder for the settings used for calls to searchSparkApplications. */
    public PagedCallSettings.Builder<
            SearchSparkApplicationsRequest,
            SearchSparkApplicationsResponse,
            SearchSparkApplicationsPagedResponse>
        searchSparkApplicationsSettings() {
      return getStubSettingsBuilder().searchSparkApplicationsSettings();
    }

    /** Returns the builder for the settings used for calls to accessSparkApplication. */
    public UnaryCallSettings.Builder<AccessSparkApplicationRequest, AccessSparkApplicationResponse>
        accessSparkApplicationSettings() {
      return getStubSettingsBuilder().accessSparkApplicationSettings();
    }

    /** Returns the builder for the settings used for calls to searchSparkApplicationJobs. */
    public PagedCallSettings.Builder<
            SearchSparkApplicationJobsRequest,
            SearchSparkApplicationJobsResponse,
            SearchSparkApplicationJobsPagedResponse>
        searchSparkApplicationJobsSettings() {
      return getStubSettingsBuilder().searchSparkApplicationJobsSettings();
    }

    /** Returns the builder for the settings used for calls to accessSparkApplicationJob. */
    public UnaryCallSettings.Builder<
            AccessSparkApplicationJobRequest, AccessSparkApplicationJobResponse>
        accessSparkApplicationJobSettings() {
      return getStubSettingsBuilder().accessSparkApplicationJobSettings();
    }

    /** Returns the builder for the settings used for calls to searchSparkApplicationStages. */
    public PagedCallSettings.Builder<
            SearchSparkApplicationStagesRequest,
            SearchSparkApplicationStagesResponse,
            SearchSparkApplicationStagesPagedResponse>
        searchSparkApplicationStagesSettings() {
      return getStubSettingsBuilder().searchSparkApplicationStagesSettings();
    }

    /**
     * Returns the builder for the settings used for calls to searchSparkApplicationStageAttempts.
     */
    public PagedCallSettings.Builder<
            SearchSparkApplicationStageAttemptsRequest,
            SearchSparkApplicationStageAttemptsResponse,
            SearchSparkApplicationStageAttemptsPagedResponse>
        searchSparkApplicationStageAttemptsSettings() {
      return getStubSettingsBuilder().searchSparkApplicationStageAttemptsSettings();
    }

    /**
     * Returns the builder for the settings used for calls to accessSparkApplicationStageAttempt.
     */
    public UnaryCallSettings.Builder<
            AccessSparkApplicationStageAttemptRequest, AccessSparkApplicationStageAttemptResponse>
        accessSparkApplicationStageAttemptSettings() {
      return getStubSettingsBuilder().accessSparkApplicationStageAttemptSettings();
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
      return getStubSettingsBuilder().searchSparkApplicationStageAttemptTasksSettings();
    }

    /** Returns the builder for the settings used for calls to searchSparkApplicationExecutors. */
    public PagedCallSettings.Builder<
            SearchSparkApplicationExecutorsRequest,
            SearchSparkApplicationExecutorsResponse,
            SearchSparkApplicationExecutorsPagedResponse>
        searchSparkApplicationExecutorsSettings() {
      return getStubSettingsBuilder().searchSparkApplicationExecutorsSettings();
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
      return getStubSettingsBuilder().searchSparkApplicationExecutorStageSummarySettings();
    }

    /** Returns the builder for the settings used for calls to searchSparkApplicationSqlQueries. */
    public PagedCallSettings.Builder<
            SearchSparkApplicationSqlQueriesRequest,
            SearchSparkApplicationSqlQueriesResponse,
            SearchSparkApplicationSqlQueriesPagedResponse>
        searchSparkApplicationSqlQueriesSettings() {
      return getStubSettingsBuilder().searchSparkApplicationSqlQueriesSettings();
    }

    /** Returns the builder for the settings used for calls to accessSparkApplicationSqlQuery. */
    public UnaryCallSettings.Builder<
            AccessSparkApplicationSqlQueryRequest, AccessSparkApplicationSqlQueryResponse>
        accessSparkApplicationSqlQuerySettings() {
      return getStubSettingsBuilder().accessSparkApplicationSqlQuerySettings();
    }

    /**
     * Returns the builder for the settings used for calls to
     * accessSparkApplicationSqlSparkPlanGraph.
     */
    public UnaryCallSettings.Builder<
            AccessSparkApplicationSqlSparkPlanGraphRequest,
            AccessSparkApplicationSqlSparkPlanGraphResponse>
        accessSparkApplicationSqlSparkPlanGraphSettings() {
      return getStubSettingsBuilder().accessSparkApplicationSqlSparkPlanGraphSettings();
    }

    /**
     * Returns the builder for the settings used for calls to
     * accessSparkApplicationStageRddOperationGraph.
     */
    public UnaryCallSettings.Builder<
            AccessSparkApplicationStageRddOperationGraphRequest,
            AccessSparkApplicationStageRddOperationGraphResponse>
        accessSparkApplicationStageRddOperationGraphSettings() {
      return getStubSettingsBuilder().accessSparkApplicationStageRddOperationGraphSettings();
    }

    /**
     * Returns the builder for the settings used for calls to accessSparkApplicationEnvironmentInfo.
     */
    public UnaryCallSettings.Builder<
            AccessSparkApplicationEnvironmentInfoRequest,
            AccessSparkApplicationEnvironmentInfoResponse>
        accessSparkApplicationEnvironmentInfoSettings() {
      return getStubSettingsBuilder().accessSparkApplicationEnvironmentInfoSettings();
    }

    /** Returns the builder for the settings used for calls to summarizeSparkApplicationJobs. */
    public UnaryCallSettings.Builder<
            SummarizeSparkApplicationJobsRequest, SummarizeSparkApplicationJobsResponse>
        summarizeSparkApplicationJobsSettings() {
      return getStubSettingsBuilder().summarizeSparkApplicationJobsSettings();
    }

    /** Returns the builder for the settings used for calls to summarizeSparkApplicationStages. */
    public UnaryCallSettings.Builder<
            SummarizeSparkApplicationStagesRequest, SummarizeSparkApplicationStagesResponse>
        summarizeSparkApplicationStagesSettings() {
      return getStubSettingsBuilder().summarizeSparkApplicationStagesSettings();
    }

    /**
     * Returns the builder for the settings used for calls to
     * summarizeSparkApplicationStageAttemptTasks.
     */
    public UnaryCallSettings.Builder<
            SummarizeSparkApplicationStageAttemptTasksRequest,
            SummarizeSparkApplicationStageAttemptTasksResponse>
        summarizeSparkApplicationStageAttemptTasksSettings() {
      return getStubSettingsBuilder().summarizeSparkApplicationStageAttemptTasksSettings();
    }

    /**
     * Returns the builder for the settings used for calls to summarizeSparkApplicationExecutors.
     */
    public UnaryCallSettings.Builder<
            SummarizeSparkApplicationExecutorsRequest, SummarizeSparkApplicationExecutorsResponse>
        summarizeSparkApplicationExecutorsSettings() {
      return getStubSettingsBuilder().summarizeSparkApplicationExecutorsSettings();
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
      return getStubSettingsBuilder().searchSparkApplicationNativeSqlQueriesSettings();
    }

    /**
     * Returns the builder for the settings used for calls to accessSparkApplicationNativeSqlQuery.
     */
    public UnaryCallSettings.Builder<
            AccessSparkApplicationNativeSqlQueryRequest,
            AccessSparkApplicationNativeSqlQueryResponse>
        accessSparkApplicationNativeSqlQuerySettings() {
      return getStubSettingsBuilder().accessSparkApplicationNativeSqlQuerySettings();
    }

    /**
     * Returns the builder for the settings used for calls to accessSparkApplicationNativeBuildInfo.
     */
    public UnaryCallSettings.Builder<
            AccessSparkApplicationNativeBuildInfoRequest,
            AccessSparkApplicationNativeBuildInfoResponse>
        accessSparkApplicationNativeBuildInfoSettings() {
      return getStubSettingsBuilder().accessSparkApplicationNativeBuildInfoSettings();
    }

    /** Returns the builder for the settings used for calls to setIamPolicy. */
    public UnaryCallSettings.Builder<SetIamPolicyRequest, Policy> setIamPolicySettings() {
      return getStubSettingsBuilder().setIamPolicySettings();
    }

    /** Returns the builder for the settings used for calls to getIamPolicy. */
    public UnaryCallSettings.Builder<GetIamPolicyRequest, Policy> getIamPolicySettings() {
      return getStubSettingsBuilder().getIamPolicySettings();
    }

    /** Returns the builder for the settings used for calls to testIamPermissions. */
    public UnaryCallSettings.Builder<TestIamPermissionsRequest, TestIamPermissionsResponse>
        testIamPermissionsSettings() {
      return getStubSettingsBuilder().testIamPermissionsSettings();
    }

    @Override
    public BatchControllerSettings build() throws IOException {
      return new BatchControllerSettings(this);
    }
  }
}

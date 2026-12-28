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

package com.google.cloud.devtools.cloudbuild.v1;

import static com.google.cloud.devtools.cloudbuild.v1.CloudBuildClient.ListBitbucketServerConfigsPagedResponse;
import static com.google.cloud.devtools.cloudbuild.v1.CloudBuildClient.ListBitbucketServerRepositoriesPagedResponse;
import static com.google.cloud.devtools.cloudbuild.v1.CloudBuildClient.ListBuildTriggersPagedResponse;
import static com.google.cloud.devtools.cloudbuild.v1.CloudBuildClient.ListBuildsPagedResponse;
import static com.google.cloud.devtools.cloudbuild.v1.CloudBuildClient.ListWorkerPoolsPagedResponse;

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
import com.google.cloud.devtools.cloudbuild.v1.stub.CloudBuildStubSettings;
import com.google.cloudbuild.v1.ApproveBuildRequest;
import com.google.cloudbuild.v1.BatchCreateBitbucketServerConnectedRepositoriesRequest;
import com.google.cloudbuild.v1.BatchCreateBitbucketServerConnectedRepositoriesResponse;
import com.google.cloudbuild.v1.BatchCreateBitbucketServerConnectedRepositoriesResponseMetadata;
import com.google.cloudbuild.v1.BitbucketServerConfig;
import com.google.cloudbuild.v1.Build;
import com.google.cloudbuild.v1.BuildOperationMetadata;
import com.google.cloudbuild.v1.BuildTrigger;
import com.google.cloudbuild.v1.CancelBuildRequest;
import com.google.cloudbuild.v1.CreateBitbucketServerConfigOperationMetadata;
import com.google.cloudbuild.v1.CreateBitbucketServerConfigRequest;
import com.google.cloudbuild.v1.CreateBuildRequest;
import com.google.cloudbuild.v1.CreateBuildTriggerRequest;
import com.google.cloudbuild.v1.CreateGitHubEnterpriseConfigOperationMetadata;
import com.google.cloudbuild.v1.CreateGitHubEnterpriseConfigRequest;
import com.google.cloudbuild.v1.CreateWorkerPoolOperationMetadata;
import com.google.cloudbuild.v1.CreateWorkerPoolRequest;
import com.google.cloudbuild.v1.DefaultServiceAccount;
import com.google.cloudbuild.v1.DeleteBitbucketServerConfigOperationMetadata;
import com.google.cloudbuild.v1.DeleteBitbucketServerConfigRequest;
import com.google.cloudbuild.v1.DeleteBuildTriggerRequest;
import com.google.cloudbuild.v1.DeleteGitHubEnterpriseConfigOperationMetadata;
import com.google.cloudbuild.v1.DeleteGitHubEnterpriseConfigRequest;
import com.google.cloudbuild.v1.DeleteWorkerPoolOperationMetadata;
import com.google.cloudbuild.v1.DeleteWorkerPoolRequest;
import com.google.cloudbuild.v1.GetBitbucketServerConfigRequest;
import com.google.cloudbuild.v1.GetBuildRequest;
import com.google.cloudbuild.v1.GetBuildTriggerRequest;
import com.google.cloudbuild.v1.GetDefaultServiceAccountRequest;
import com.google.cloudbuild.v1.GetGitHubEnterpriseConfigRequest;
import com.google.cloudbuild.v1.GetWorkerPoolRequest;
import com.google.cloudbuild.v1.GitHubEnterpriseConfig;
import com.google.cloudbuild.v1.ListBitbucketServerConfigsRequest;
import com.google.cloudbuild.v1.ListBitbucketServerConfigsResponse;
import com.google.cloudbuild.v1.ListBitbucketServerRepositoriesRequest;
import com.google.cloudbuild.v1.ListBitbucketServerRepositoriesResponse;
import com.google.cloudbuild.v1.ListBuildTriggersRequest;
import com.google.cloudbuild.v1.ListBuildTriggersResponse;
import com.google.cloudbuild.v1.ListBuildsRequest;
import com.google.cloudbuild.v1.ListBuildsResponse;
import com.google.cloudbuild.v1.ListGithubEnterpriseConfigsRequest;
import com.google.cloudbuild.v1.ListGithubEnterpriseConfigsResponse;
import com.google.cloudbuild.v1.ListWorkerPoolsRequest;
import com.google.cloudbuild.v1.ListWorkerPoolsResponse;
import com.google.cloudbuild.v1.ReceiveTriggerWebhookRequest;
import com.google.cloudbuild.v1.ReceiveTriggerWebhookResponse;
import com.google.cloudbuild.v1.RegionalWebhookRequest;
import com.google.cloudbuild.v1.RemoveBitbucketServerConnectedRepositoryRequest;
import com.google.cloudbuild.v1.RetryBuildRequest;
import com.google.cloudbuild.v1.RunBuildTriggerRequest;
import com.google.cloudbuild.v1.UpdateBitbucketServerConfigOperationMetadata;
import com.google.cloudbuild.v1.UpdateBitbucketServerConfigRequest;
import com.google.cloudbuild.v1.UpdateBuildTriggerRequest;
import com.google.cloudbuild.v1.UpdateGitHubEnterpriseConfigOperationMetadata;
import com.google.cloudbuild.v1.UpdateGitHubEnterpriseConfigRequest;
import com.google.cloudbuild.v1.UpdateWorkerPoolOperationMetadata;
import com.google.cloudbuild.v1.UpdateWorkerPoolRequest;
import com.google.cloudbuild.v1.WebhookRequest;
import com.google.cloudbuild.v1.WorkerPool;
import com.google.longrunning.Operation;
import com.google.protobuf.Empty;
import java.io.IOException;
import java.util.List;
import javax.annotation.Generated;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

// AUTO-GENERATED DOCUMENTATION AND CLASS.
/**
 * Settings class to configure an instance of {@link CloudBuildClient}.
 *
 * <p>The default instance has everything set to sensible defaults:
 *
 * <ul>
 *   <li>The default service address (cloudbuild.googleapis.com) and default port (443) are used.
 *   <li>Credentials are acquired automatically through Application Default Credentials.
 *   <li>Retries are configured for idempotent methods but not for non-idempotent methods.
 * </ul>
 *
 * <p>The builder of this class is recursive, so contained classes are themselves builders. When
 * build() is called, the tree of builders is called to create the complete settings object.
 *
 * <p>For example, to set the <a
 * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.retrying.RetrySettings">RetrySettings</a>
 * of getBuild:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * CloudBuildSettings.Builder cloudBuildSettingsBuilder = CloudBuildSettings.newBuilder();
 * cloudBuildSettingsBuilder
 *     .getBuildSettings()
 *     .setRetrySettings(
 *         cloudBuildSettingsBuilder
 *             .getBuildSettings()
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
 * CloudBuildSettings cloudBuildSettings = cloudBuildSettingsBuilder.build();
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
 * createBuild:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * CloudBuildSettings.Builder cloudBuildSettingsBuilder = CloudBuildSettings.newBuilder();
 * TimedRetryAlgorithm timedRetryAlgorithm =
 *     OperationalTimedPollAlgorithm.create(
 *         RetrySettings.newBuilder()
 *             .setInitialRetryDelayDuration(Duration.ofMillis(500))
 *             .setRetryDelayMultiplier(1.5)
 *             .setMaxRetryDelayDuration(Duration.ofMillis(5000))
 *             .setTotalTimeoutDuration(Duration.ofHours(24))
 *             .build());
 * cloudBuildSettingsBuilder
 *     .createClusterOperationSettings()
 *     .setPollingAlgorithm(timedRetryAlgorithm)
 *     .build();
 * }</pre>
 */
@NullMarked
@Generated("by gapic-generator-java")
public class CloudBuildSettings extends ClientSettings<CloudBuildSettings> {

  /** Returns the object with the settings used for calls to createBuild. */
  public UnaryCallSettings<CreateBuildRequest, Operation> createBuildSettings() {
    return ((CloudBuildStubSettings) getStubSettings()).createBuildSettings();
  }

  /** Returns the object with the settings used for calls to createBuild. */
  public OperationCallSettings<CreateBuildRequest, Build, BuildOperationMetadata>
      createBuildOperationSettings() {
    return ((CloudBuildStubSettings) getStubSettings()).createBuildOperationSettings();
  }

  /** Returns the object with the settings used for calls to getBuild. */
  public UnaryCallSettings<GetBuildRequest, Build> getBuildSettings() {
    return ((CloudBuildStubSettings) getStubSettings()).getBuildSettings();
  }

  /** Returns the object with the settings used for calls to listBuilds. */
  public PagedCallSettings<ListBuildsRequest, ListBuildsResponse, ListBuildsPagedResponse>
      listBuildsSettings() {
    return ((CloudBuildStubSettings) getStubSettings()).listBuildsSettings();
  }

  /** Returns the object with the settings used for calls to cancelBuild. */
  public UnaryCallSettings<CancelBuildRequest, Build> cancelBuildSettings() {
    return ((CloudBuildStubSettings) getStubSettings()).cancelBuildSettings();
  }

  /** Returns the object with the settings used for calls to retryBuild. */
  public UnaryCallSettings<RetryBuildRequest, Operation> retryBuildSettings() {
    return ((CloudBuildStubSettings) getStubSettings()).retryBuildSettings();
  }

  /** Returns the object with the settings used for calls to retryBuild. */
  public OperationCallSettings<RetryBuildRequest, Build, BuildOperationMetadata>
      retryBuildOperationSettings() {
    return ((CloudBuildStubSettings) getStubSettings()).retryBuildOperationSettings();
  }

  /** Returns the object with the settings used for calls to approveBuild. */
  public UnaryCallSettings<ApproveBuildRequest, Operation> approveBuildSettings() {
    return ((CloudBuildStubSettings) getStubSettings()).approveBuildSettings();
  }

  /** Returns the object with the settings used for calls to approveBuild. */
  public OperationCallSettings<ApproveBuildRequest, Build, BuildOperationMetadata>
      approveBuildOperationSettings() {
    return ((CloudBuildStubSettings) getStubSettings()).approveBuildOperationSettings();
  }

  /** Returns the object with the settings used for calls to createBuildTrigger. */
  public UnaryCallSettings<CreateBuildTriggerRequest, BuildTrigger> createBuildTriggerSettings() {
    return ((CloudBuildStubSettings) getStubSettings()).createBuildTriggerSettings();
  }

  /** Returns the object with the settings used for calls to getBuildTrigger. */
  public UnaryCallSettings<GetBuildTriggerRequest, BuildTrigger> getBuildTriggerSettings() {
    return ((CloudBuildStubSettings) getStubSettings()).getBuildTriggerSettings();
  }

  /** Returns the object with the settings used for calls to listBuildTriggers. */
  public PagedCallSettings<
          ListBuildTriggersRequest, ListBuildTriggersResponse, ListBuildTriggersPagedResponse>
      listBuildTriggersSettings() {
    return ((CloudBuildStubSettings) getStubSettings()).listBuildTriggersSettings();
  }

  /** Returns the object with the settings used for calls to deleteBuildTrigger. */
  public UnaryCallSettings<DeleteBuildTriggerRequest, Empty> deleteBuildTriggerSettings() {
    return ((CloudBuildStubSettings) getStubSettings()).deleteBuildTriggerSettings();
  }

  /** Returns the object with the settings used for calls to updateBuildTrigger. */
  public UnaryCallSettings<UpdateBuildTriggerRequest, BuildTrigger> updateBuildTriggerSettings() {
    return ((CloudBuildStubSettings) getStubSettings()).updateBuildTriggerSettings();
  }

  /** Returns the object with the settings used for calls to runBuildTrigger. */
  public UnaryCallSettings<RunBuildTriggerRequest, Operation> runBuildTriggerSettings() {
    return ((CloudBuildStubSettings) getStubSettings()).runBuildTriggerSettings();
  }

  /** Returns the object with the settings used for calls to runBuildTrigger. */
  public OperationCallSettings<RunBuildTriggerRequest, Build, BuildOperationMetadata>
      runBuildTriggerOperationSettings() {
    return ((CloudBuildStubSettings) getStubSettings()).runBuildTriggerOperationSettings();
  }

  /** Returns the object with the settings used for calls to receiveGitHubDotComWebhook. */
  public UnaryCallSettings<WebhookRequest, Empty> receiveGitHubDotComWebhookSettings() {
    return ((CloudBuildStubSettings) getStubSettings()).receiveGitHubDotComWebhookSettings();
  }

  /** Returns the object with the settings used for calls to receiveRegionalWebhook. */
  public UnaryCallSettings<RegionalWebhookRequest, Empty> receiveRegionalWebhookSettings() {
    return ((CloudBuildStubSettings) getStubSettings()).receiveRegionalWebhookSettings();
  }

  /** Returns the object with the settings used for calls to receiveWebhook. */
  public UnaryCallSettings<WebhookRequest, Empty> receiveWebhookSettings() {
    return ((CloudBuildStubSettings) getStubSettings()).receiveWebhookSettings();
  }

  /** Returns the object with the settings used for calls to receiveTriggerWebhook. */
  public UnaryCallSettings<ReceiveTriggerWebhookRequest, ReceiveTriggerWebhookResponse>
      receiveTriggerWebhookSettings() {
    return ((CloudBuildStubSettings) getStubSettings()).receiveTriggerWebhookSettings();
  }

  /** Returns the object with the settings used for calls to createBitbucketServerConfig. */
  public UnaryCallSettings<CreateBitbucketServerConfigRequest, Operation>
      createBitbucketServerConfigSettings() {
    return ((CloudBuildStubSettings) getStubSettings()).createBitbucketServerConfigSettings();
  }

  /** Returns the object with the settings used for calls to createBitbucketServerConfig. */
  public OperationCallSettings<
          CreateBitbucketServerConfigRequest,
          BitbucketServerConfig,
          CreateBitbucketServerConfigOperationMetadata>
      createBitbucketServerConfigOperationSettings() {
    return ((CloudBuildStubSettings) getStubSettings())
        .createBitbucketServerConfigOperationSettings();
  }

  /** Returns the object with the settings used for calls to updateBitbucketServerConfig. */
  public UnaryCallSettings<UpdateBitbucketServerConfigRequest, Operation>
      updateBitbucketServerConfigSettings() {
    return ((CloudBuildStubSettings) getStubSettings()).updateBitbucketServerConfigSettings();
  }

  /** Returns the object with the settings used for calls to updateBitbucketServerConfig. */
  public OperationCallSettings<
          UpdateBitbucketServerConfigRequest,
          BitbucketServerConfig,
          UpdateBitbucketServerConfigOperationMetadata>
      updateBitbucketServerConfigOperationSettings() {
    return ((CloudBuildStubSettings) getStubSettings())
        .updateBitbucketServerConfigOperationSettings();
  }

  /** Returns the object with the settings used for calls to getBitbucketServerConfig. */
  public UnaryCallSettings<GetBitbucketServerConfigRequest, BitbucketServerConfig>
      getBitbucketServerConfigSettings() {
    return ((CloudBuildStubSettings) getStubSettings()).getBitbucketServerConfigSettings();
  }

  /** Returns the object with the settings used for calls to listBitbucketServerConfigs. */
  public PagedCallSettings<
          ListBitbucketServerConfigsRequest,
          ListBitbucketServerConfigsResponse,
          ListBitbucketServerConfigsPagedResponse>
      listBitbucketServerConfigsSettings() {
    return ((CloudBuildStubSettings) getStubSettings()).listBitbucketServerConfigsSettings();
  }

  /** Returns the object with the settings used for calls to deleteBitbucketServerConfig. */
  public UnaryCallSettings<DeleteBitbucketServerConfigRequest, Operation>
      deleteBitbucketServerConfigSettings() {
    return ((CloudBuildStubSettings) getStubSettings()).deleteBitbucketServerConfigSettings();
  }

  /** Returns the object with the settings used for calls to deleteBitbucketServerConfig. */
  public OperationCallSettings<
          DeleteBitbucketServerConfigRequest, Empty, DeleteBitbucketServerConfigOperationMetadata>
      deleteBitbucketServerConfigOperationSettings() {
    return ((CloudBuildStubSettings) getStubSettings())
        .deleteBitbucketServerConfigOperationSettings();
  }

  /** Returns the object with the settings used for calls to listBitbucketServerRepositories. */
  public PagedCallSettings<
          ListBitbucketServerRepositoriesRequest,
          ListBitbucketServerRepositoriesResponse,
          ListBitbucketServerRepositoriesPagedResponse>
      listBitbucketServerRepositoriesSettings() {
    return ((CloudBuildStubSettings) getStubSettings()).listBitbucketServerRepositoriesSettings();
  }

  /**
   * Returns the object with the settings used for calls to
   * removeBitbucketServerConnectedRepository.
   */
  public UnaryCallSettings<RemoveBitbucketServerConnectedRepositoryRequest, Empty>
      removeBitbucketServerConnectedRepositorySettings() {
    return ((CloudBuildStubSettings) getStubSettings())
        .removeBitbucketServerConnectedRepositorySettings();
  }

  /**
   * Returns the object with the settings used for calls to
   * batchCreateBitbucketServerConnectedRepositories.
   */
  public UnaryCallSettings<BatchCreateBitbucketServerConnectedRepositoriesRequest, Operation>
      batchCreateBitbucketServerConnectedRepositoriesSettings() {
    return ((CloudBuildStubSettings) getStubSettings())
        .batchCreateBitbucketServerConnectedRepositoriesSettings();
  }

  /**
   * Returns the object with the settings used for calls to
   * batchCreateBitbucketServerConnectedRepositories.
   */
  public OperationCallSettings<
          BatchCreateBitbucketServerConnectedRepositoriesRequest,
          BatchCreateBitbucketServerConnectedRepositoriesResponse,
          BatchCreateBitbucketServerConnectedRepositoriesResponseMetadata>
      batchCreateBitbucketServerConnectedRepositoriesOperationSettings() {
    return ((CloudBuildStubSettings) getStubSettings())
        .batchCreateBitbucketServerConnectedRepositoriesOperationSettings();
  }

  /** Returns the object with the settings used for calls to createGitHubEnterpriseConfig. */
  public UnaryCallSettings<CreateGitHubEnterpriseConfigRequest, Operation>
      createGitHubEnterpriseConfigSettings() {
    return ((CloudBuildStubSettings) getStubSettings()).createGitHubEnterpriseConfigSettings();
  }

  /** Returns the object with the settings used for calls to createGitHubEnterpriseConfig. */
  public OperationCallSettings<
          CreateGitHubEnterpriseConfigRequest,
          GitHubEnterpriseConfig,
          CreateGitHubEnterpriseConfigOperationMetadata>
      createGitHubEnterpriseConfigOperationSettings() {
    return ((CloudBuildStubSettings) getStubSettings())
        .createGitHubEnterpriseConfigOperationSettings();
  }

  /** Returns the object with the settings used for calls to updateGitHubEnterpriseConfig. */
  public UnaryCallSettings<UpdateGitHubEnterpriseConfigRequest, Operation>
      updateGitHubEnterpriseConfigSettings() {
    return ((CloudBuildStubSettings) getStubSettings()).updateGitHubEnterpriseConfigSettings();
  }

  /** Returns the object with the settings used for calls to updateGitHubEnterpriseConfig. */
  public OperationCallSettings<
          UpdateGitHubEnterpriseConfigRequest,
          GitHubEnterpriseConfig,
          UpdateGitHubEnterpriseConfigOperationMetadata>
      updateGitHubEnterpriseConfigOperationSettings() {
    return ((CloudBuildStubSettings) getStubSettings())
        .updateGitHubEnterpriseConfigOperationSettings();
  }

  /** Returns the object with the settings used for calls to getGitHubEnterpriseConfig. */
  public UnaryCallSettings<GetGitHubEnterpriseConfigRequest, GitHubEnterpriseConfig>
      getGitHubEnterpriseConfigSettings() {
    return ((CloudBuildStubSettings) getStubSettings()).getGitHubEnterpriseConfigSettings();
  }

  /** Returns the object with the settings used for calls to listGitHubEnterpriseConfigs. */
  public UnaryCallSettings<ListGithubEnterpriseConfigsRequest, ListGithubEnterpriseConfigsResponse>
      listGitHubEnterpriseConfigsSettings() {
    return ((CloudBuildStubSettings) getStubSettings()).listGitHubEnterpriseConfigsSettings();
  }

  /** Returns the object with the settings used for calls to deleteGitHubEnterpriseConfig. */
  public UnaryCallSettings<DeleteGitHubEnterpriseConfigRequest, Operation>
      deleteGitHubEnterpriseConfigSettings() {
    return ((CloudBuildStubSettings) getStubSettings()).deleteGitHubEnterpriseConfigSettings();
  }

  /** Returns the object with the settings used for calls to deleteGitHubEnterpriseConfig. */
  public OperationCallSettings<
          DeleteGitHubEnterpriseConfigRequest, Empty, DeleteGitHubEnterpriseConfigOperationMetadata>
      deleteGitHubEnterpriseConfigOperationSettings() {
    return ((CloudBuildStubSettings) getStubSettings())
        .deleteGitHubEnterpriseConfigOperationSettings();
  }

  /** Returns the object with the settings used for calls to createWorkerPool. */
  public UnaryCallSettings<CreateWorkerPoolRequest, Operation> createWorkerPoolSettings() {
    return ((CloudBuildStubSettings) getStubSettings()).createWorkerPoolSettings();
  }

  /** Returns the object with the settings used for calls to createWorkerPool. */
  public OperationCallSettings<
          CreateWorkerPoolRequest, WorkerPool, CreateWorkerPoolOperationMetadata>
      createWorkerPoolOperationSettings() {
    return ((CloudBuildStubSettings) getStubSettings()).createWorkerPoolOperationSettings();
  }

  /** Returns the object with the settings used for calls to getWorkerPool. */
  public UnaryCallSettings<GetWorkerPoolRequest, WorkerPool> getWorkerPoolSettings() {
    return ((CloudBuildStubSettings) getStubSettings()).getWorkerPoolSettings();
  }

  /** Returns the object with the settings used for calls to deleteWorkerPool. */
  public UnaryCallSettings<DeleteWorkerPoolRequest, Operation> deleteWorkerPoolSettings() {
    return ((CloudBuildStubSettings) getStubSettings()).deleteWorkerPoolSettings();
  }

  /** Returns the object with the settings used for calls to deleteWorkerPool. */
  public OperationCallSettings<DeleteWorkerPoolRequest, Empty, DeleteWorkerPoolOperationMetadata>
      deleteWorkerPoolOperationSettings() {
    return ((CloudBuildStubSettings) getStubSettings()).deleteWorkerPoolOperationSettings();
  }

  /** Returns the object with the settings used for calls to updateWorkerPool. */
  public UnaryCallSettings<UpdateWorkerPoolRequest, Operation> updateWorkerPoolSettings() {
    return ((CloudBuildStubSettings) getStubSettings()).updateWorkerPoolSettings();
  }

  /** Returns the object with the settings used for calls to updateWorkerPool. */
  public OperationCallSettings<
          UpdateWorkerPoolRequest, WorkerPool, UpdateWorkerPoolOperationMetadata>
      updateWorkerPoolOperationSettings() {
    return ((CloudBuildStubSettings) getStubSettings()).updateWorkerPoolOperationSettings();
  }

  /** Returns the object with the settings used for calls to listWorkerPools. */
  public PagedCallSettings<
          ListWorkerPoolsRequest, ListWorkerPoolsResponse, ListWorkerPoolsPagedResponse>
      listWorkerPoolsSettings() {
    return ((CloudBuildStubSettings) getStubSettings()).listWorkerPoolsSettings();
  }

  /** Returns the object with the settings used for calls to getDefaultServiceAccount. */
  public UnaryCallSettings<GetDefaultServiceAccountRequest, DefaultServiceAccount>
      getDefaultServiceAccountSettings() {
    return ((CloudBuildStubSettings) getStubSettings()).getDefaultServiceAccountSettings();
  }

  public static final CloudBuildSettings create(CloudBuildStubSettings stub) throws IOException {
    return new CloudBuildSettings.Builder(stub.toBuilder()).build();
  }

  /** Returns a builder for the default ExecutorProvider for this service. */
  public static InstantiatingExecutorProvider.Builder defaultExecutorProviderBuilder() {
    return CloudBuildStubSettings.defaultExecutorProviderBuilder();
  }

  /** Returns the default service endpoint. */
  public static String getDefaultEndpoint() {
    return CloudBuildStubSettings.getDefaultEndpoint();
  }

  /** Returns the default service scopes. */
  public static List<String> getDefaultServiceScopes() {
    return CloudBuildStubSettings.getDefaultServiceScopes();
  }

  /** Returns a builder for the default credentials for this service. */
  public static GoogleCredentialsProvider.Builder defaultCredentialsProviderBuilder() {
    return CloudBuildStubSettings.defaultCredentialsProviderBuilder();
  }

  /** Returns a builder for the default gRPC ChannelProvider for this service. */
  public static InstantiatingGrpcChannelProvider.Builder defaultGrpcTransportProviderBuilder() {
    return CloudBuildStubSettings.defaultGrpcTransportProviderBuilder();
  }

  /** Returns a builder for the default REST ChannelProvider for this service. */
  @BetaApi
  public static InstantiatingHttpJsonChannelProvider.Builder
      defaultHttpJsonTransportProviderBuilder() {
    return CloudBuildStubSettings.defaultHttpJsonTransportProviderBuilder();
  }

  public static TransportChannelProvider defaultTransportChannelProvider() {
    return CloudBuildStubSettings.defaultTransportChannelProvider();
  }

  public static ApiClientHeaderProvider.Builder defaultApiClientHeaderProviderBuilder() {
    return CloudBuildStubSettings.defaultApiClientHeaderProviderBuilder();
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

  protected CloudBuildSettings(Builder settingsBuilder) throws IOException {
    super(settingsBuilder);
  }

  /** Builder for CloudBuildSettings. */
  public static class Builder extends ClientSettings.Builder<CloudBuildSettings, Builder> {

    protected Builder() throws IOException {
      this(((ClientContext) null));
    }

    protected Builder(@Nullable ClientContext clientContext) {
      super(CloudBuildStubSettings.newBuilder(clientContext));
    }

    protected Builder(CloudBuildSettings settings) {
      super(settings.getStubSettings().toBuilder());
    }

    protected Builder(CloudBuildStubSettings.Builder stubSettings) {
      super(stubSettings);
    }

    private static Builder createDefault() {
      return new Builder(CloudBuildStubSettings.newBuilder());
    }

    private static Builder createHttpJsonDefault() {
      return new Builder(CloudBuildStubSettings.newHttpJsonBuilder());
    }

    public CloudBuildStubSettings.Builder getStubSettingsBuilder() {
      return ((CloudBuildStubSettings.Builder) getStubSettings());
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

    /** Returns the builder for the settings used for calls to createBuild. */
    public UnaryCallSettings.Builder<CreateBuildRequest, Operation> createBuildSettings() {
      return getStubSettingsBuilder().createBuildSettings();
    }

    /** Returns the builder for the settings used for calls to createBuild. */
    public OperationCallSettings.Builder<CreateBuildRequest, Build, BuildOperationMetadata>
        createBuildOperationSettings() {
      return getStubSettingsBuilder().createBuildOperationSettings();
    }

    /** Returns the builder for the settings used for calls to getBuild. */
    public UnaryCallSettings.Builder<GetBuildRequest, Build> getBuildSettings() {
      return getStubSettingsBuilder().getBuildSettings();
    }

    /** Returns the builder for the settings used for calls to listBuilds. */
    public PagedCallSettings.Builder<ListBuildsRequest, ListBuildsResponse, ListBuildsPagedResponse>
        listBuildsSettings() {
      return getStubSettingsBuilder().listBuildsSettings();
    }

    /** Returns the builder for the settings used for calls to cancelBuild. */
    public UnaryCallSettings.Builder<CancelBuildRequest, Build> cancelBuildSettings() {
      return getStubSettingsBuilder().cancelBuildSettings();
    }

    /** Returns the builder for the settings used for calls to retryBuild. */
    public UnaryCallSettings.Builder<RetryBuildRequest, Operation> retryBuildSettings() {
      return getStubSettingsBuilder().retryBuildSettings();
    }

    /** Returns the builder for the settings used for calls to retryBuild. */
    public OperationCallSettings.Builder<RetryBuildRequest, Build, BuildOperationMetadata>
        retryBuildOperationSettings() {
      return getStubSettingsBuilder().retryBuildOperationSettings();
    }

    /** Returns the builder for the settings used for calls to approveBuild. */
    public UnaryCallSettings.Builder<ApproveBuildRequest, Operation> approveBuildSettings() {
      return getStubSettingsBuilder().approveBuildSettings();
    }

    /** Returns the builder for the settings used for calls to approveBuild. */
    public OperationCallSettings.Builder<ApproveBuildRequest, Build, BuildOperationMetadata>
        approveBuildOperationSettings() {
      return getStubSettingsBuilder().approveBuildOperationSettings();
    }

    /** Returns the builder for the settings used for calls to createBuildTrigger. */
    public UnaryCallSettings.Builder<CreateBuildTriggerRequest, BuildTrigger>
        createBuildTriggerSettings() {
      return getStubSettingsBuilder().createBuildTriggerSettings();
    }

    /** Returns the builder for the settings used for calls to getBuildTrigger. */
    public UnaryCallSettings.Builder<GetBuildTriggerRequest, BuildTrigger>
        getBuildTriggerSettings() {
      return getStubSettingsBuilder().getBuildTriggerSettings();
    }

    /** Returns the builder for the settings used for calls to listBuildTriggers. */
    public PagedCallSettings.Builder<
            ListBuildTriggersRequest, ListBuildTriggersResponse, ListBuildTriggersPagedResponse>
        listBuildTriggersSettings() {
      return getStubSettingsBuilder().listBuildTriggersSettings();
    }

    /** Returns the builder for the settings used for calls to deleteBuildTrigger. */
    public UnaryCallSettings.Builder<DeleteBuildTriggerRequest, Empty>
        deleteBuildTriggerSettings() {
      return getStubSettingsBuilder().deleteBuildTriggerSettings();
    }

    /** Returns the builder for the settings used for calls to updateBuildTrigger. */
    public UnaryCallSettings.Builder<UpdateBuildTriggerRequest, BuildTrigger>
        updateBuildTriggerSettings() {
      return getStubSettingsBuilder().updateBuildTriggerSettings();
    }

    /** Returns the builder for the settings used for calls to runBuildTrigger. */
    public UnaryCallSettings.Builder<RunBuildTriggerRequest, Operation> runBuildTriggerSettings() {
      return getStubSettingsBuilder().runBuildTriggerSettings();
    }

    /** Returns the builder for the settings used for calls to runBuildTrigger. */
    public OperationCallSettings.Builder<RunBuildTriggerRequest, Build, BuildOperationMetadata>
        runBuildTriggerOperationSettings() {
      return getStubSettingsBuilder().runBuildTriggerOperationSettings();
    }

    /** Returns the builder for the settings used for calls to receiveGitHubDotComWebhook. */
    public UnaryCallSettings.Builder<WebhookRequest, Empty> receiveGitHubDotComWebhookSettings() {
      return getStubSettingsBuilder().receiveGitHubDotComWebhookSettings();
    }

    /** Returns the builder for the settings used for calls to receiveRegionalWebhook. */
    public UnaryCallSettings.Builder<RegionalWebhookRequest, Empty>
        receiveRegionalWebhookSettings() {
      return getStubSettingsBuilder().receiveRegionalWebhookSettings();
    }

    /** Returns the builder for the settings used for calls to receiveWebhook. */
    public UnaryCallSettings.Builder<WebhookRequest, Empty> receiveWebhookSettings() {
      return getStubSettingsBuilder().receiveWebhookSettings();
    }

    /** Returns the builder for the settings used for calls to receiveTriggerWebhook. */
    public UnaryCallSettings.Builder<ReceiveTriggerWebhookRequest, ReceiveTriggerWebhookResponse>
        receiveTriggerWebhookSettings() {
      return getStubSettingsBuilder().receiveTriggerWebhookSettings();
    }

    /** Returns the builder for the settings used for calls to createBitbucketServerConfig. */
    public UnaryCallSettings.Builder<CreateBitbucketServerConfigRequest, Operation>
        createBitbucketServerConfigSettings() {
      return getStubSettingsBuilder().createBitbucketServerConfigSettings();
    }

    /** Returns the builder for the settings used for calls to createBitbucketServerConfig. */
    public OperationCallSettings.Builder<
            CreateBitbucketServerConfigRequest,
            BitbucketServerConfig,
            CreateBitbucketServerConfigOperationMetadata>
        createBitbucketServerConfigOperationSettings() {
      return getStubSettingsBuilder().createBitbucketServerConfigOperationSettings();
    }

    /** Returns the builder for the settings used for calls to updateBitbucketServerConfig. */
    public UnaryCallSettings.Builder<UpdateBitbucketServerConfigRequest, Operation>
        updateBitbucketServerConfigSettings() {
      return getStubSettingsBuilder().updateBitbucketServerConfigSettings();
    }

    /** Returns the builder for the settings used for calls to updateBitbucketServerConfig. */
    public OperationCallSettings.Builder<
            UpdateBitbucketServerConfigRequest,
            BitbucketServerConfig,
            UpdateBitbucketServerConfigOperationMetadata>
        updateBitbucketServerConfigOperationSettings() {
      return getStubSettingsBuilder().updateBitbucketServerConfigOperationSettings();
    }

    /** Returns the builder for the settings used for calls to getBitbucketServerConfig. */
    public UnaryCallSettings.Builder<GetBitbucketServerConfigRequest, BitbucketServerConfig>
        getBitbucketServerConfigSettings() {
      return getStubSettingsBuilder().getBitbucketServerConfigSettings();
    }

    /** Returns the builder for the settings used for calls to listBitbucketServerConfigs. */
    public PagedCallSettings.Builder<
            ListBitbucketServerConfigsRequest,
            ListBitbucketServerConfigsResponse,
            ListBitbucketServerConfigsPagedResponse>
        listBitbucketServerConfigsSettings() {
      return getStubSettingsBuilder().listBitbucketServerConfigsSettings();
    }

    /** Returns the builder for the settings used for calls to deleteBitbucketServerConfig. */
    public UnaryCallSettings.Builder<DeleteBitbucketServerConfigRequest, Operation>
        deleteBitbucketServerConfigSettings() {
      return getStubSettingsBuilder().deleteBitbucketServerConfigSettings();
    }

    /** Returns the builder for the settings used for calls to deleteBitbucketServerConfig. */
    public OperationCallSettings.Builder<
            DeleteBitbucketServerConfigRequest, Empty, DeleteBitbucketServerConfigOperationMetadata>
        deleteBitbucketServerConfigOperationSettings() {
      return getStubSettingsBuilder().deleteBitbucketServerConfigOperationSettings();
    }

    /** Returns the builder for the settings used for calls to listBitbucketServerRepositories. */
    public PagedCallSettings.Builder<
            ListBitbucketServerRepositoriesRequest,
            ListBitbucketServerRepositoriesResponse,
            ListBitbucketServerRepositoriesPagedResponse>
        listBitbucketServerRepositoriesSettings() {
      return getStubSettingsBuilder().listBitbucketServerRepositoriesSettings();
    }

    /**
     * Returns the builder for the settings used for calls to
     * removeBitbucketServerConnectedRepository.
     */
    public UnaryCallSettings.Builder<RemoveBitbucketServerConnectedRepositoryRequest, Empty>
        removeBitbucketServerConnectedRepositorySettings() {
      return getStubSettingsBuilder().removeBitbucketServerConnectedRepositorySettings();
    }

    /**
     * Returns the builder for the settings used for calls to
     * batchCreateBitbucketServerConnectedRepositories.
     */
    public UnaryCallSettings.Builder<
            BatchCreateBitbucketServerConnectedRepositoriesRequest, Operation>
        batchCreateBitbucketServerConnectedRepositoriesSettings() {
      return getStubSettingsBuilder().batchCreateBitbucketServerConnectedRepositoriesSettings();
    }

    /**
     * Returns the builder for the settings used for calls to
     * batchCreateBitbucketServerConnectedRepositories.
     */
    public OperationCallSettings.Builder<
            BatchCreateBitbucketServerConnectedRepositoriesRequest,
            BatchCreateBitbucketServerConnectedRepositoriesResponse,
            BatchCreateBitbucketServerConnectedRepositoriesResponseMetadata>
        batchCreateBitbucketServerConnectedRepositoriesOperationSettings() {
      return getStubSettingsBuilder()
          .batchCreateBitbucketServerConnectedRepositoriesOperationSettings();
    }

    /** Returns the builder for the settings used for calls to createGitHubEnterpriseConfig. */
    public UnaryCallSettings.Builder<CreateGitHubEnterpriseConfigRequest, Operation>
        createGitHubEnterpriseConfigSettings() {
      return getStubSettingsBuilder().createGitHubEnterpriseConfigSettings();
    }

    /** Returns the builder for the settings used for calls to createGitHubEnterpriseConfig. */
    public OperationCallSettings.Builder<
            CreateGitHubEnterpriseConfigRequest,
            GitHubEnterpriseConfig,
            CreateGitHubEnterpriseConfigOperationMetadata>
        createGitHubEnterpriseConfigOperationSettings() {
      return getStubSettingsBuilder().createGitHubEnterpriseConfigOperationSettings();
    }

    /** Returns the builder for the settings used for calls to updateGitHubEnterpriseConfig. */
    public UnaryCallSettings.Builder<UpdateGitHubEnterpriseConfigRequest, Operation>
        updateGitHubEnterpriseConfigSettings() {
      return getStubSettingsBuilder().updateGitHubEnterpriseConfigSettings();
    }

    /** Returns the builder for the settings used for calls to updateGitHubEnterpriseConfig. */
    public OperationCallSettings.Builder<
            UpdateGitHubEnterpriseConfigRequest,
            GitHubEnterpriseConfig,
            UpdateGitHubEnterpriseConfigOperationMetadata>
        updateGitHubEnterpriseConfigOperationSettings() {
      return getStubSettingsBuilder().updateGitHubEnterpriseConfigOperationSettings();
    }

    /** Returns the builder for the settings used for calls to getGitHubEnterpriseConfig. */
    public UnaryCallSettings.Builder<GetGitHubEnterpriseConfigRequest, GitHubEnterpriseConfig>
        getGitHubEnterpriseConfigSettings() {
      return getStubSettingsBuilder().getGitHubEnterpriseConfigSettings();
    }

    /** Returns the builder for the settings used for calls to listGitHubEnterpriseConfigs. */
    public UnaryCallSettings.Builder<
            ListGithubEnterpriseConfigsRequest, ListGithubEnterpriseConfigsResponse>
        listGitHubEnterpriseConfigsSettings() {
      return getStubSettingsBuilder().listGitHubEnterpriseConfigsSettings();
    }

    /** Returns the builder for the settings used for calls to deleteGitHubEnterpriseConfig. */
    public UnaryCallSettings.Builder<DeleteGitHubEnterpriseConfigRequest, Operation>
        deleteGitHubEnterpriseConfigSettings() {
      return getStubSettingsBuilder().deleteGitHubEnterpriseConfigSettings();
    }

    /** Returns the builder for the settings used for calls to deleteGitHubEnterpriseConfig. */
    public OperationCallSettings.Builder<
            DeleteGitHubEnterpriseConfigRequest,
            Empty,
            DeleteGitHubEnterpriseConfigOperationMetadata>
        deleteGitHubEnterpriseConfigOperationSettings() {
      return getStubSettingsBuilder().deleteGitHubEnterpriseConfigOperationSettings();
    }

    /** Returns the builder for the settings used for calls to createWorkerPool. */
    public UnaryCallSettings.Builder<CreateWorkerPoolRequest, Operation>
        createWorkerPoolSettings() {
      return getStubSettingsBuilder().createWorkerPoolSettings();
    }

    /** Returns the builder for the settings used for calls to createWorkerPool. */
    public OperationCallSettings.Builder<
            CreateWorkerPoolRequest, WorkerPool, CreateWorkerPoolOperationMetadata>
        createWorkerPoolOperationSettings() {
      return getStubSettingsBuilder().createWorkerPoolOperationSettings();
    }

    /** Returns the builder for the settings used for calls to getWorkerPool. */
    public UnaryCallSettings.Builder<GetWorkerPoolRequest, WorkerPool> getWorkerPoolSettings() {
      return getStubSettingsBuilder().getWorkerPoolSettings();
    }

    /** Returns the builder for the settings used for calls to deleteWorkerPool. */
    public UnaryCallSettings.Builder<DeleteWorkerPoolRequest, Operation>
        deleteWorkerPoolSettings() {
      return getStubSettingsBuilder().deleteWorkerPoolSettings();
    }

    /** Returns the builder for the settings used for calls to deleteWorkerPool. */
    public OperationCallSettings.Builder<
            DeleteWorkerPoolRequest, Empty, DeleteWorkerPoolOperationMetadata>
        deleteWorkerPoolOperationSettings() {
      return getStubSettingsBuilder().deleteWorkerPoolOperationSettings();
    }

    /** Returns the builder for the settings used for calls to updateWorkerPool. */
    public UnaryCallSettings.Builder<UpdateWorkerPoolRequest, Operation>
        updateWorkerPoolSettings() {
      return getStubSettingsBuilder().updateWorkerPoolSettings();
    }

    /** Returns the builder for the settings used for calls to updateWorkerPool. */
    public OperationCallSettings.Builder<
            UpdateWorkerPoolRequest, WorkerPool, UpdateWorkerPoolOperationMetadata>
        updateWorkerPoolOperationSettings() {
      return getStubSettingsBuilder().updateWorkerPoolOperationSettings();
    }

    /** Returns the builder for the settings used for calls to listWorkerPools. */
    public PagedCallSettings.Builder<
            ListWorkerPoolsRequest, ListWorkerPoolsResponse, ListWorkerPoolsPagedResponse>
        listWorkerPoolsSettings() {
      return getStubSettingsBuilder().listWorkerPoolsSettings();
    }

    /** Returns the builder for the settings used for calls to getDefaultServiceAccount. */
    public UnaryCallSettings.Builder<GetDefaultServiceAccountRequest, DefaultServiceAccount>
        getDefaultServiceAccountSettings() {
      return getStubSettingsBuilder().getDefaultServiceAccountSettings();
    }

    @Override
    public CloudBuildSettings build() throws IOException {
      return new CloudBuildSettings(this);
    }
  }
}

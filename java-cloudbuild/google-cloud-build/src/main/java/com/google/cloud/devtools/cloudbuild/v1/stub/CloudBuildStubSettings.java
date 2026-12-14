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

package com.google.cloud.devtools.cloudbuild.v1.stub;

import static com.google.cloud.devtools.cloudbuild.v1.CloudBuildClient.ListBitbucketServerConfigsPagedResponse;
import static com.google.cloud.devtools.cloudbuild.v1.CloudBuildClient.ListBitbucketServerRepositoriesPagedResponse;
import static com.google.cloud.devtools.cloudbuild.v1.CloudBuildClient.ListBuildTriggersPagedResponse;
import static com.google.cloud.devtools.cloudbuild.v1.CloudBuildClient.ListBuildsPagedResponse;
import static com.google.cloud.devtools.cloudbuild.v1.CloudBuildClient.ListWorkerPoolsPagedResponse;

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
import com.google.cloudbuild.v1.ApproveBuildRequest;
import com.google.cloudbuild.v1.BatchCreateBitbucketServerConnectedRepositoriesRequest;
import com.google.cloudbuild.v1.BatchCreateBitbucketServerConnectedRepositoriesResponse;
import com.google.cloudbuild.v1.BatchCreateBitbucketServerConnectedRepositoriesResponseMetadata;
import com.google.cloudbuild.v1.BitbucketServerConfig;
import com.google.cloudbuild.v1.BitbucketServerRepository;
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
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Lists;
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
 * Settings class to configure an instance of {@link CloudBuildStub}.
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
 * CloudBuildStubSettings.Builder cloudBuildSettingsBuilder = CloudBuildStubSettings.newBuilder();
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
 * CloudBuildStubSettings cloudBuildSettings = cloudBuildSettingsBuilder.build();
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
 * CloudBuildStubSettings.Builder cloudBuildSettingsBuilder = CloudBuildStubSettings.newBuilder();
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
@SuppressWarnings("CanonicalDuration")
public class CloudBuildStubSettings extends StubSettings<CloudBuildStubSettings> {
  /** The default scopes of the service. */
  private static final ImmutableList<String> DEFAULT_SERVICE_SCOPES =
      ImmutableList.<String>builder().add("https://www.googleapis.com/auth/cloud-platform").build();

  private final UnaryCallSettings<CreateBuildRequest, Operation> createBuildSettings;
  private final OperationCallSettings<CreateBuildRequest, Build, BuildOperationMetadata>
      createBuildOperationSettings;
  private final UnaryCallSettings<GetBuildRequest, Build> getBuildSettings;
  private final PagedCallSettings<ListBuildsRequest, ListBuildsResponse, ListBuildsPagedResponse>
      listBuildsSettings;
  private final UnaryCallSettings<CancelBuildRequest, Build> cancelBuildSettings;
  private final UnaryCallSettings<RetryBuildRequest, Operation> retryBuildSettings;
  private final OperationCallSettings<RetryBuildRequest, Build, BuildOperationMetadata>
      retryBuildOperationSettings;
  private final UnaryCallSettings<ApproveBuildRequest, Operation> approveBuildSettings;
  private final OperationCallSettings<ApproveBuildRequest, Build, BuildOperationMetadata>
      approveBuildOperationSettings;
  private final UnaryCallSettings<CreateBuildTriggerRequest, BuildTrigger>
      createBuildTriggerSettings;
  private final UnaryCallSettings<GetBuildTriggerRequest, BuildTrigger> getBuildTriggerSettings;
  private final PagedCallSettings<
          ListBuildTriggersRequest, ListBuildTriggersResponse, ListBuildTriggersPagedResponse>
      listBuildTriggersSettings;
  private final UnaryCallSettings<DeleteBuildTriggerRequest, Empty> deleteBuildTriggerSettings;
  private final UnaryCallSettings<UpdateBuildTriggerRequest, BuildTrigger>
      updateBuildTriggerSettings;
  private final UnaryCallSettings<RunBuildTriggerRequest, Operation> runBuildTriggerSettings;
  private final OperationCallSettings<RunBuildTriggerRequest, Build, BuildOperationMetadata>
      runBuildTriggerOperationSettings;
  private final UnaryCallSettings<WebhookRequest, Empty> receiveGitHubDotComWebhookSettings;
  private final UnaryCallSettings<RegionalWebhookRequest, Empty> receiveRegionalWebhookSettings;
  private final UnaryCallSettings<WebhookRequest, Empty> receiveWebhookSettings;
  private final UnaryCallSettings<ReceiveTriggerWebhookRequest, ReceiveTriggerWebhookResponse>
      receiveTriggerWebhookSettings;
  private final UnaryCallSettings<CreateBitbucketServerConfigRequest, Operation>
      createBitbucketServerConfigSettings;
  private final OperationCallSettings<
          CreateBitbucketServerConfigRequest,
          BitbucketServerConfig,
          CreateBitbucketServerConfigOperationMetadata>
      createBitbucketServerConfigOperationSettings;
  private final UnaryCallSettings<UpdateBitbucketServerConfigRequest, Operation>
      updateBitbucketServerConfigSettings;
  private final OperationCallSettings<
          UpdateBitbucketServerConfigRequest,
          BitbucketServerConfig,
          UpdateBitbucketServerConfigOperationMetadata>
      updateBitbucketServerConfigOperationSettings;
  private final UnaryCallSettings<GetBitbucketServerConfigRequest, BitbucketServerConfig>
      getBitbucketServerConfigSettings;
  private final PagedCallSettings<
          ListBitbucketServerConfigsRequest,
          ListBitbucketServerConfigsResponse,
          ListBitbucketServerConfigsPagedResponse>
      listBitbucketServerConfigsSettings;
  private final UnaryCallSettings<DeleteBitbucketServerConfigRequest, Operation>
      deleteBitbucketServerConfigSettings;
  private final OperationCallSettings<
          DeleteBitbucketServerConfigRequest, Empty, DeleteBitbucketServerConfigOperationMetadata>
      deleteBitbucketServerConfigOperationSettings;
  private final PagedCallSettings<
          ListBitbucketServerRepositoriesRequest,
          ListBitbucketServerRepositoriesResponse,
          ListBitbucketServerRepositoriesPagedResponse>
      listBitbucketServerRepositoriesSettings;
  private final UnaryCallSettings<RemoveBitbucketServerConnectedRepositoryRequest, Empty>
      removeBitbucketServerConnectedRepositorySettings;
  private final UnaryCallSettings<BatchCreateBitbucketServerConnectedRepositoriesRequest, Operation>
      batchCreateBitbucketServerConnectedRepositoriesSettings;
  private final OperationCallSettings<
          BatchCreateBitbucketServerConnectedRepositoriesRequest,
          BatchCreateBitbucketServerConnectedRepositoriesResponse,
          BatchCreateBitbucketServerConnectedRepositoriesResponseMetadata>
      batchCreateBitbucketServerConnectedRepositoriesOperationSettings;
  private final UnaryCallSettings<CreateGitHubEnterpriseConfigRequest, Operation>
      createGitHubEnterpriseConfigSettings;
  private final OperationCallSettings<
          CreateGitHubEnterpriseConfigRequest,
          GitHubEnterpriseConfig,
          CreateGitHubEnterpriseConfigOperationMetadata>
      createGitHubEnterpriseConfigOperationSettings;
  private final UnaryCallSettings<UpdateGitHubEnterpriseConfigRequest, Operation>
      updateGitHubEnterpriseConfigSettings;
  private final OperationCallSettings<
          UpdateGitHubEnterpriseConfigRequest,
          GitHubEnterpriseConfig,
          UpdateGitHubEnterpriseConfigOperationMetadata>
      updateGitHubEnterpriseConfigOperationSettings;
  private final UnaryCallSettings<GetGitHubEnterpriseConfigRequest, GitHubEnterpriseConfig>
      getGitHubEnterpriseConfigSettings;
  private final UnaryCallSettings<
          ListGithubEnterpriseConfigsRequest, ListGithubEnterpriseConfigsResponse>
      listGitHubEnterpriseConfigsSettings;
  private final UnaryCallSettings<DeleteGitHubEnterpriseConfigRequest, Operation>
      deleteGitHubEnterpriseConfigSettings;
  private final OperationCallSettings<
          DeleteGitHubEnterpriseConfigRequest, Empty, DeleteGitHubEnterpriseConfigOperationMetadata>
      deleteGitHubEnterpriseConfigOperationSettings;
  private final UnaryCallSettings<CreateWorkerPoolRequest, Operation> createWorkerPoolSettings;
  private final OperationCallSettings<
          CreateWorkerPoolRequest, WorkerPool, CreateWorkerPoolOperationMetadata>
      createWorkerPoolOperationSettings;
  private final UnaryCallSettings<GetWorkerPoolRequest, WorkerPool> getWorkerPoolSettings;
  private final UnaryCallSettings<DeleteWorkerPoolRequest, Operation> deleteWorkerPoolSettings;
  private final OperationCallSettings<
          DeleteWorkerPoolRequest, Empty, DeleteWorkerPoolOperationMetadata>
      deleteWorkerPoolOperationSettings;
  private final UnaryCallSettings<UpdateWorkerPoolRequest, Operation> updateWorkerPoolSettings;
  private final OperationCallSettings<
          UpdateWorkerPoolRequest, WorkerPool, UpdateWorkerPoolOperationMetadata>
      updateWorkerPoolOperationSettings;
  private final PagedCallSettings<
          ListWorkerPoolsRequest, ListWorkerPoolsResponse, ListWorkerPoolsPagedResponse>
      listWorkerPoolsSettings;
  private final UnaryCallSettings<GetDefaultServiceAccountRequest, DefaultServiceAccount>
      getDefaultServiceAccountSettings;

  private static final PagedListDescriptor<ListBuildsRequest, ListBuildsResponse, Build>
      LIST_BUILDS_PAGE_STR_DESC =
          new PagedListDescriptor<ListBuildsRequest, ListBuildsResponse, Build>() {
            @Override
            public String emptyToken() {
              return "";
            }

            @Override
            public ListBuildsRequest injectToken(ListBuildsRequest payload, String token) {
              return ListBuildsRequest.newBuilder(payload).setPageToken(token).build();
            }

            @Override
            public ListBuildsRequest injectPageSize(ListBuildsRequest payload, int pageSize) {
              return ListBuildsRequest.newBuilder(payload).setPageSize(pageSize).build();
            }

            @Override
            public Integer extractPageSize(ListBuildsRequest payload) {
              return payload.getPageSize();
            }

            @Override
            public String extractNextToken(ListBuildsResponse payload) {
              return payload.getNextPageToken();
            }

            @Override
            public Iterable<Build> extractResources(ListBuildsResponse payload) {
              return payload.getBuildsList();
            }
          };

  private static final PagedListDescriptor<
          ListBuildTriggersRequest, ListBuildTriggersResponse, BuildTrigger>
      LIST_BUILD_TRIGGERS_PAGE_STR_DESC =
          new PagedListDescriptor<
              ListBuildTriggersRequest, ListBuildTriggersResponse, BuildTrigger>() {
            @Override
            public String emptyToken() {
              return "";
            }

            @Override
            public ListBuildTriggersRequest injectToken(
                ListBuildTriggersRequest payload, String token) {
              return ListBuildTriggersRequest.newBuilder(payload).setPageToken(token).build();
            }

            @Override
            public ListBuildTriggersRequest injectPageSize(
                ListBuildTriggersRequest payload, int pageSize) {
              return ListBuildTriggersRequest.newBuilder(payload).setPageSize(pageSize).build();
            }

            @Override
            public Integer extractPageSize(ListBuildTriggersRequest payload) {
              return payload.getPageSize();
            }

            @Override
            public String extractNextToken(ListBuildTriggersResponse payload) {
              return payload.getNextPageToken();
            }

            @Override
            public Iterable<BuildTrigger> extractResources(ListBuildTriggersResponse payload) {
              return payload.getTriggersList();
            }
          };

  private static final PagedListDescriptor<
          ListBitbucketServerConfigsRequest,
          ListBitbucketServerConfigsResponse,
          BitbucketServerConfig>
      LIST_BITBUCKET_SERVER_CONFIGS_PAGE_STR_DESC =
          new PagedListDescriptor<
              ListBitbucketServerConfigsRequest,
              ListBitbucketServerConfigsResponse,
              BitbucketServerConfig>() {
            @Override
            public String emptyToken() {
              return "";
            }

            @Override
            public ListBitbucketServerConfigsRequest injectToken(
                ListBitbucketServerConfigsRequest payload, String token) {
              return ListBitbucketServerConfigsRequest.newBuilder(payload)
                  .setPageToken(token)
                  .build();
            }

            @Override
            public ListBitbucketServerConfigsRequest injectPageSize(
                ListBitbucketServerConfigsRequest payload, int pageSize) {
              return ListBitbucketServerConfigsRequest.newBuilder(payload)
                  .setPageSize(pageSize)
                  .build();
            }

            @Override
            public Integer extractPageSize(ListBitbucketServerConfigsRequest payload) {
              return payload.getPageSize();
            }

            @Override
            public String extractNextToken(ListBitbucketServerConfigsResponse payload) {
              return payload.getNextPageToken();
            }

            @Override
            public Iterable<BitbucketServerConfig> extractResources(
                ListBitbucketServerConfigsResponse payload) {
              return payload.getBitbucketServerConfigsList();
            }
          };

  private static final PagedListDescriptor<
          ListBitbucketServerRepositoriesRequest,
          ListBitbucketServerRepositoriesResponse,
          BitbucketServerRepository>
      LIST_BITBUCKET_SERVER_REPOSITORIES_PAGE_STR_DESC =
          new PagedListDescriptor<
              ListBitbucketServerRepositoriesRequest,
              ListBitbucketServerRepositoriesResponse,
              BitbucketServerRepository>() {
            @Override
            public String emptyToken() {
              return "";
            }

            @Override
            public ListBitbucketServerRepositoriesRequest injectToken(
                ListBitbucketServerRepositoriesRequest payload, String token) {
              return ListBitbucketServerRepositoriesRequest.newBuilder(payload)
                  .setPageToken(token)
                  .build();
            }

            @Override
            public ListBitbucketServerRepositoriesRequest injectPageSize(
                ListBitbucketServerRepositoriesRequest payload, int pageSize) {
              return ListBitbucketServerRepositoriesRequest.newBuilder(payload)
                  .setPageSize(pageSize)
                  .build();
            }

            @Override
            public Integer extractPageSize(ListBitbucketServerRepositoriesRequest payload) {
              return payload.getPageSize();
            }

            @Override
            public String extractNextToken(ListBitbucketServerRepositoriesResponse payload) {
              return payload.getNextPageToken();
            }

            @Override
            public Iterable<BitbucketServerRepository> extractResources(
                ListBitbucketServerRepositoriesResponse payload) {
              return payload.getBitbucketServerRepositoriesList();
            }
          };

  private static final PagedListDescriptor<
          ListWorkerPoolsRequest, ListWorkerPoolsResponse, WorkerPool>
      LIST_WORKER_POOLS_PAGE_STR_DESC =
          new PagedListDescriptor<ListWorkerPoolsRequest, ListWorkerPoolsResponse, WorkerPool>() {
            @Override
            public String emptyToken() {
              return "";
            }

            @Override
            public ListWorkerPoolsRequest injectToken(
                ListWorkerPoolsRequest payload, String token) {
              return ListWorkerPoolsRequest.newBuilder(payload).setPageToken(token).build();
            }

            @Override
            public ListWorkerPoolsRequest injectPageSize(
                ListWorkerPoolsRequest payload, int pageSize) {
              return ListWorkerPoolsRequest.newBuilder(payload).setPageSize(pageSize).build();
            }

            @Override
            public Integer extractPageSize(ListWorkerPoolsRequest payload) {
              return payload.getPageSize();
            }

            @Override
            public String extractNextToken(ListWorkerPoolsResponse payload) {
              return payload.getNextPageToken();
            }

            @Override
            public Iterable<WorkerPool> extractResources(ListWorkerPoolsResponse payload) {
              return payload.getWorkerPoolsList();
            }
          };

  private static final PagedListResponseFactory<
          ListBuildsRequest, ListBuildsResponse, ListBuildsPagedResponse>
      LIST_BUILDS_PAGE_STR_FACT =
          new PagedListResponseFactory<
              ListBuildsRequest, ListBuildsResponse, ListBuildsPagedResponse>() {
            @Override
            public ApiFuture<ListBuildsPagedResponse> getFuturePagedResponse(
                UnaryCallable<ListBuildsRequest, ListBuildsResponse> callable,
                ListBuildsRequest request,
                ApiCallContext context,
                ApiFuture<ListBuildsResponse> futureResponse) {
              PageContext<ListBuildsRequest, ListBuildsResponse, Build> pageContext =
                  PageContext.create(callable, LIST_BUILDS_PAGE_STR_DESC, request, context);
              return ListBuildsPagedResponse.createAsync(pageContext, futureResponse);
            }
          };

  private static final PagedListResponseFactory<
          ListBuildTriggersRequest, ListBuildTriggersResponse, ListBuildTriggersPagedResponse>
      LIST_BUILD_TRIGGERS_PAGE_STR_FACT =
          new PagedListResponseFactory<
              ListBuildTriggersRequest,
              ListBuildTriggersResponse,
              ListBuildTriggersPagedResponse>() {
            @Override
            public ApiFuture<ListBuildTriggersPagedResponse> getFuturePagedResponse(
                UnaryCallable<ListBuildTriggersRequest, ListBuildTriggersResponse> callable,
                ListBuildTriggersRequest request,
                ApiCallContext context,
                ApiFuture<ListBuildTriggersResponse> futureResponse) {
              PageContext<ListBuildTriggersRequest, ListBuildTriggersResponse, BuildTrigger>
                  pageContext =
                      PageContext.create(
                          callable, LIST_BUILD_TRIGGERS_PAGE_STR_DESC, request, context);
              return ListBuildTriggersPagedResponse.createAsync(pageContext, futureResponse);
            }
          };

  private static final PagedListResponseFactory<
          ListBitbucketServerConfigsRequest,
          ListBitbucketServerConfigsResponse,
          ListBitbucketServerConfigsPagedResponse>
      LIST_BITBUCKET_SERVER_CONFIGS_PAGE_STR_FACT =
          new PagedListResponseFactory<
              ListBitbucketServerConfigsRequest,
              ListBitbucketServerConfigsResponse,
              ListBitbucketServerConfigsPagedResponse>() {
            @Override
            public ApiFuture<ListBitbucketServerConfigsPagedResponse> getFuturePagedResponse(
                UnaryCallable<ListBitbucketServerConfigsRequest, ListBitbucketServerConfigsResponse>
                    callable,
                ListBitbucketServerConfigsRequest request,
                ApiCallContext context,
                ApiFuture<ListBitbucketServerConfigsResponse> futureResponse) {
              PageContext<
                      ListBitbucketServerConfigsRequest,
                      ListBitbucketServerConfigsResponse,
                      BitbucketServerConfig>
                  pageContext =
                      PageContext.create(
                          callable, LIST_BITBUCKET_SERVER_CONFIGS_PAGE_STR_DESC, request, context);
              return ListBitbucketServerConfigsPagedResponse.createAsync(
                  pageContext, futureResponse);
            }
          };

  private static final PagedListResponseFactory<
          ListBitbucketServerRepositoriesRequest,
          ListBitbucketServerRepositoriesResponse,
          ListBitbucketServerRepositoriesPagedResponse>
      LIST_BITBUCKET_SERVER_REPOSITORIES_PAGE_STR_FACT =
          new PagedListResponseFactory<
              ListBitbucketServerRepositoriesRequest,
              ListBitbucketServerRepositoriesResponse,
              ListBitbucketServerRepositoriesPagedResponse>() {
            @Override
            public ApiFuture<ListBitbucketServerRepositoriesPagedResponse> getFuturePagedResponse(
                UnaryCallable<
                        ListBitbucketServerRepositoriesRequest,
                        ListBitbucketServerRepositoriesResponse>
                    callable,
                ListBitbucketServerRepositoriesRequest request,
                ApiCallContext context,
                ApiFuture<ListBitbucketServerRepositoriesResponse> futureResponse) {
              PageContext<
                      ListBitbucketServerRepositoriesRequest,
                      ListBitbucketServerRepositoriesResponse,
                      BitbucketServerRepository>
                  pageContext =
                      PageContext.create(
                          callable,
                          LIST_BITBUCKET_SERVER_REPOSITORIES_PAGE_STR_DESC,
                          request,
                          context);
              return ListBitbucketServerRepositoriesPagedResponse.createAsync(
                  pageContext, futureResponse);
            }
          };

  private static final PagedListResponseFactory<
          ListWorkerPoolsRequest, ListWorkerPoolsResponse, ListWorkerPoolsPagedResponse>
      LIST_WORKER_POOLS_PAGE_STR_FACT =
          new PagedListResponseFactory<
              ListWorkerPoolsRequest, ListWorkerPoolsResponse, ListWorkerPoolsPagedResponse>() {
            @Override
            public ApiFuture<ListWorkerPoolsPagedResponse> getFuturePagedResponse(
                UnaryCallable<ListWorkerPoolsRequest, ListWorkerPoolsResponse> callable,
                ListWorkerPoolsRequest request,
                ApiCallContext context,
                ApiFuture<ListWorkerPoolsResponse> futureResponse) {
              PageContext<ListWorkerPoolsRequest, ListWorkerPoolsResponse, WorkerPool> pageContext =
                  PageContext.create(callable, LIST_WORKER_POOLS_PAGE_STR_DESC, request, context);
              return ListWorkerPoolsPagedResponse.createAsync(pageContext, futureResponse);
            }
          };

  /** Returns the object with the settings used for calls to createBuild. */
  public UnaryCallSettings<CreateBuildRequest, Operation> createBuildSettings() {
    return createBuildSettings;
  }

  /** Returns the object with the settings used for calls to createBuild. */
  public OperationCallSettings<CreateBuildRequest, Build, BuildOperationMetadata>
      createBuildOperationSettings() {
    return createBuildOperationSettings;
  }

  /** Returns the object with the settings used for calls to getBuild. */
  public UnaryCallSettings<GetBuildRequest, Build> getBuildSettings() {
    return getBuildSettings;
  }

  /** Returns the object with the settings used for calls to listBuilds. */
  public PagedCallSettings<ListBuildsRequest, ListBuildsResponse, ListBuildsPagedResponse>
      listBuildsSettings() {
    return listBuildsSettings;
  }

  /** Returns the object with the settings used for calls to cancelBuild. */
  public UnaryCallSettings<CancelBuildRequest, Build> cancelBuildSettings() {
    return cancelBuildSettings;
  }

  /** Returns the object with the settings used for calls to retryBuild. */
  public UnaryCallSettings<RetryBuildRequest, Operation> retryBuildSettings() {
    return retryBuildSettings;
  }

  /** Returns the object with the settings used for calls to retryBuild. */
  public OperationCallSettings<RetryBuildRequest, Build, BuildOperationMetadata>
      retryBuildOperationSettings() {
    return retryBuildOperationSettings;
  }

  /** Returns the object with the settings used for calls to approveBuild. */
  public UnaryCallSettings<ApproveBuildRequest, Operation> approveBuildSettings() {
    return approveBuildSettings;
  }

  /** Returns the object with the settings used for calls to approveBuild. */
  public OperationCallSettings<ApproveBuildRequest, Build, BuildOperationMetadata>
      approveBuildOperationSettings() {
    return approveBuildOperationSettings;
  }

  /** Returns the object with the settings used for calls to createBuildTrigger. */
  public UnaryCallSettings<CreateBuildTriggerRequest, BuildTrigger> createBuildTriggerSettings() {
    return createBuildTriggerSettings;
  }

  /** Returns the object with the settings used for calls to getBuildTrigger. */
  public UnaryCallSettings<GetBuildTriggerRequest, BuildTrigger> getBuildTriggerSettings() {
    return getBuildTriggerSettings;
  }

  /** Returns the object with the settings used for calls to listBuildTriggers. */
  public PagedCallSettings<
          ListBuildTriggersRequest, ListBuildTriggersResponse, ListBuildTriggersPagedResponse>
      listBuildTriggersSettings() {
    return listBuildTriggersSettings;
  }

  /** Returns the object with the settings used for calls to deleteBuildTrigger. */
  public UnaryCallSettings<DeleteBuildTriggerRequest, Empty> deleteBuildTriggerSettings() {
    return deleteBuildTriggerSettings;
  }

  /** Returns the object with the settings used for calls to updateBuildTrigger. */
  public UnaryCallSettings<UpdateBuildTriggerRequest, BuildTrigger> updateBuildTriggerSettings() {
    return updateBuildTriggerSettings;
  }

  /** Returns the object with the settings used for calls to runBuildTrigger. */
  public UnaryCallSettings<RunBuildTriggerRequest, Operation> runBuildTriggerSettings() {
    return runBuildTriggerSettings;
  }

  /** Returns the object with the settings used for calls to runBuildTrigger. */
  public OperationCallSettings<RunBuildTriggerRequest, Build, BuildOperationMetadata>
      runBuildTriggerOperationSettings() {
    return runBuildTriggerOperationSettings;
  }

  /** Returns the object with the settings used for calls to receiveGitHubDotComWebhook. */
  public UnaryCallSettings<WebhookRequest, Empty> receiveGitHubDotComWebhookSettings() {
    return receiveGitHubDotComWebhookSettings;
  }

  /** Returns the object with the settings used for calls to receiveRegionalWebhook. */
  public UnaryCallSettings<RegionalWebhookRequest, Empty> receiveRegionalWebhookSettings() {
    return receiveRegionalWebhookSettings;
  }

  /** Returns the object with the settings used for calls to receiveWebhook. */
  public UnaryCallSettings<WebhookRequest, Empty> receiveWebhookSettings() {
    return receiveWebhookSettings;
  }

  /** Returns the object with the settings used for calls to receiveTriggerWebhook. */
  public UnaryCallSettings<ReceiveTriggerWebhookRequest, ReceiveTriggerWebhookResponse>
      receiveTriggerWebhookSettings() {
    return receiveTriggerWebhookSettings;
  }

  /** Returns the object with the settings used for calls to createBitbucketServerConfig. */
  public UnaryCallSettings<CreateBitbucketServerConfigRequest, Operation>
      createBitbucketServerConfigSettings() {
    return createBitbucketServerConfigSettings;
  }

  /** Returns the object with the settings used for calls to createBitbucketServerConfig. */
  public OperationCallSettings<
          CreateBitbucketServerConfigRequest,
          BitbucketServerConfig,
          CreateBitbucketServerConfigOperationMetadata>
      createBitbucketServerConfigOperationSettings() {
    return createBitbucketServerConfigOperationSettings;
  }

  /** Returns the object with the settings used for calls to updateBitbucketServerConfig. */
  public UnaryCallSettings<UpdateBitbucketServerConfigRequest, Operation>
      updateBitbucketServerConfigSettings() {
    return updateBitbucketServerConfigSettings;
  }

  /** Returns the object with the settings used for calls to updateBitbucketServerConfig. */
  public OperationCallSettings<
          UpdateBitbucketServerConfigRequest,
          BitbucketServerConfig,
          UpdateBitbucketServerConfigOperationMetadata>
      updateBitbucketServerConfigOperationSettings() {
    return updateBitbucketServerConfigOperationSettings;
  }

  /** Returns the object with the settings used for calls to getBitbucketServerConfig. */
  public UnaryCallSettings<GetBitbucketServerConfigRequest, BitbucketServerConfig>
      getBitbucketServerConfigSettings() {
    return getBitbucketServerConfigSettings;
  }

  /** Returns the object with the settings used for calls to listBitbucketServerConfigs. */
  public PagedCallSettings<
          ListBitbucketServerConfigsRequest,
          ListBitbucketServerConfigsResponse,
          ListBitbucketServerConfigsPagedResponse>
      listBitbucketServerConfigsSettings() {
    return listBitbucketServerConfigsSettings;
  }

  /** Returns the object with the settings used for calls to deleteBitbucketServerConfig. */
  public UnaryCallSettings<DeleteBitbucketServerConfigRequest, Operation>
      deleteBitbucketServerConfigSettings() {
    return deleteBitbucketServerConfigSettings;
  }

  /** Returns the object with the settings used for calls to deleteBitbucketServerConfig. */
  public OperationCallSettings<
          DeleteBitbucketServerConfigRequest, Empty, DeleteBitbucketServerConfigOperationMetadata>
      deleteBitbucketServerConfigOperationSettings() {
    return deleteBitbucketServerConfigOperationSettings;
  }

  /** Returns the object with the settings used for calls to listBitbucketServerRepositories. */
  public PagedCallSettings<
          ListBitbucketServerRepositoriesRequest,
          ListBitbucketServerRepositoriesResponse,
          ListBitbucketServerRepositoriesPagedResponse>
      listBitbucketServerRepositoriesSettings() {
    return listBitbucketServerRepositoriesSettings;
  }

  /**
   * Returns the object with the settings used for calls to
   * removeBitbucketServerConnectedRepository.
   */
  public UnaryCallSettings<RemoveBitbucketServerConnectedRepositoryRequest, Empty>
      removeBitbucketServerConnectedRepositorySettings() {
    return removeBitbucketServerConnectedRepositorySettings;
  }

  /**
   * Returns the object with the settings used for calls to
   * batchCreateBitbucketServerConnectedRepositories.
   */
  public UnaryCallSettings<BatchCreateBitbucketServerConnectedRepositoriesRequest, Operation>
      batchCreateBitbucketServerConnectedRepositoriesSettings() {
    return batchCreateBitbucketServerConnectedRepositoriesSettings;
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
    return batchCreateBitbucketServerConnectedRepositoriesOperationSettings;
  }

  /** Returns the object with the settings used for calls to createGitHubEnterpriseConfig. */
  public UnaryCallSettings<CreateGitHubEnterpriseConfigRequest, Operation>
      createGitHubEnterpriseConfigSettings() {
    return createGitHubEnterpriseConfigSettings;
  }

  /** Returns the object with the settings used for calls to createGitHubEnterpriseConfig. */
  public OperationCallSettings<
          CreateGitHubEnterpriseConfigRequest,
          GitHubEnterpriseConfig,
          CreateGitHubEnterpriseConfigOperationMetadata>
      createGitHubEnterpriseConfigOperationSettings() {
    return createGitHubEnterpriseConfigOperationSettings;
  }

  /** Returns the object with the settings used for calls to updateGitHubEnterpriseConfig. */
  public UnaryCallSettings<UpdateGitHubEnterpriseConfigRequest, Operation>
      updateGitHubEnterpriseConfigSettings() {
    return updateGitHubEnterpriseConfigSettings;
  }

  /** Returns the object with the settings used for calls to updateGitHubEnterpriseConfig. */
  public OperationCallSettings<
          UpdateGitHubEnterpriseConfigRequest,
          GitHubEnterpriseConfig,
          UpdateGitHubEnterpriseConfigOperationMetadata>
      updateGitHubEnterpriseConfigOperationSettings() {
    return updateGitHubEnterpriseConfigOperationSettings;
  }

  /** Returns the object with the settings used for calls to getGitHubEnterpriseConfig. */
  public UnaryCallSettings<GetGitHubEnterpriseConfigRequest, GitHubEnterpriseConfig>
      getGitHubEnterpriseConfigSettings() {
    return getGitHubEnterpriseConfigSettings;
  }

  /** Returns the object with the settings used for calls to listGitHubEnterpriseConfigs. */
  public UnaryCallSettings<ListGithubEnterpriseConfigsRequest, ListGithubEnterpriseConfigsResponse>
      listGitHubEnterpriseConfigsSettings() {
    return listGitHubEnterpriseConfigsSettings;
  }

  /** Returns the object with the settings used for calls to deleteGitHubEnterpriseConfig. */
  public UnaryCallSettings<DeleteGitHubEnterpriseConfigRequest, Operation>
      deleteGitHubEnterpriseConfigSettings() {
    return deleteGitHubEnterpriseConfigSettings;
  }

  /** Returns the object with the settings used for calls to deleteGitHubEnterpriseConfig. */
  public OperationCallSettings<
          DeleteGitHubEnterpriseConfigRequest, Empty, DeleteGitHubEnterpriseConfigOperationMetadata>
      deleteGitHubEnterpriseConfigOperationSettings() {
    return deleteGitHubEnterpriseConfigOperationSettings;
  }

  /** Returns the object with the settings used for calls to createWorkerPool. */
  public UnaryCallSettings<CreateWorkerPoolRequest, Operation> createWorkerPoolSettings() {
    return createWorkerPoolSettings;
  }

  /** Returns the object with the settings used for calls to createWorkerPool. */
  public OperationCallSettings<
          CreateWorkerPoolRequest, WorkerPool, CreateWorkerPoolOperationMetadata>
      createWorkerPoolOperationSettings() {
    return createWorkerPoolOperationSettings;
  }

  /** Returns the object with the settings used for calls to getWorkerPool. */
  public UnaryCallSettings<GetWorkerPoolRequest, WorkerPool> getWorkerPoolSettings() {
    return getWorkerPoolSettings;
  }

  /** Returns the object with the settings used for calls to deleteWorkerPool. */
  public UnaryCallSettings<DeleteWorkerPoolRequest, Operation> deleteWorkerPoolSettings() {
    return deleteWorkerPoolSettings;
  }

  /** Returns the object with the settings used for calls to deleteWorkerPool. */
  public OperationCallSettings<DeleteWorkerPoolRequest, Empty, DeleteWorkerPoolOperationMetadata>
      deleteWorkerPoolOperationSettings() {
    return deleteWorkerPoolOperationSettings;
  }

  /** Returns the object with the settings used for calls to updateWorkerPool. */
  public UnaryCallSettings<UpdateWorkerPoolRequest, Operation> updateWorkerPoolSettings() {
    return updateWorkerPoolSettings;
  }

  /** Returns the object with the settings used for calls to updateWorkerPool. */
  public OperationCallSettings<
          UpdateWorkerPoolRequest, WorkerPool, UpdateWorkerPoolOperationMetadata>
      updateWorkerPoolOperationSettings() {
    return updateWorkerPoolOperationSettings;
  }

  /** Returns the object with the settings used for calls to listWorkerPools. */
  public PagedCallSettings<
          ListWorkerPoolsRequest, ListWorkerPoolsResponse, ListWorkerPoolsPagedResponse>
      listWorkerPoolsSettings() {
    return listWorkerPoolsSettings;
  }

  /** Returns the object with the settings used for calls to getDefaultServiceAccount. */
  public UnaryCallSettings<GetDefaultServiceAccountRequest, DefaultServiceAccount>
      getDefaultServiceAccountSettings() {
    return getDefaultServiceAccountSettings;
  }

  public CloudBuildStub createStub() throws IOException {
    if (getTransportChannelProvider()
        .getTransportName()
        .equals(GrpcTransportChannel.getGrpcTransportName())) {
      return GrpcCloudBuildStub.create(this);
    }
    if (getTransportChannelProvider()
        .getTransportName()
        .equals(HttpJsonTransportChannel.getHttpJsonTransportName())) {
      return HttpJsonCloudBuildStub.create(this);
    }
    throw new UnsupportedOperationException(
        String.format(
            "Transport not supported: %s", getTransportChannelProvider().getTransportName()));
  }

  /** Returns the default service name. */
  @Override
  public String getServiceName() {
    return "cloudbuild";
  }

  /** Returns a builder for the default ExecutorProvider for this service. */
  public static InstantiatingExecutorProvider.Builder defaultExecutorProviderBuilder() {
    return InstantiatingExecutorProvider.newBuilder();
  }

  /** Returns the default service endpoint. */
  @ObsoleteApi("Use getEndpoint() instead")
  public static String getDefaultEndpoint() {
    return "cloudbuild.googleapis.com:443";
  }

  /** Returns the default mTLS service endpoint. */
  public static String getDefaultMtlsEndpoint() {
    return "cloudbuild.mtls.googleapis.com:443";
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
            "gapic", GaxProperties.getLibraryVersion(CloudBuildStubSettings.class))
        .setTransportToken(
            GaxGrpcProperties.getGrpcTokenName(), GaxGrpcProperties.getGrpcVersion());
  }

  public static ApiClientHeaderProvider.Builder defaultHttpJsonApiClientHeaderProviderBuilder() {
    return ApiClientHeaderProvider.newBuilder()
        .setGeneratedLibToken(
            "gapic", GaxProperties.getLibraryVersion(CloudBuildStubSettings.class))
        .setTransportToken(
            GaxHttpJsonProperties.getHttpJsonTokenName(),
            GaxHttpJsonProperties.getHttpJsonVersion());
  }

  public static ApiClientHeaderProvider.Builder defaultApiClientHeaderProviderBuilder() {
    return CloudBuildStubSettings.defaultGrpcApiClientHeaderProviderBuilder();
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

  protected CloudBuildStubSettings(Builder settingsBuilder) throws IOException {
    super(settingsBuilder);

    createBuildSettings = settingsBuilder.createBuildSettings().build();
    createBuildOperationSettings = settingsBuilder.createBuildOperationSettings().build();
    getBuildSettings = settingsBuilder.getBuildSettings().build();
    listBuildsSettings = settingsBuilder.listBuildsSettings().build();
    cancelBuildSettings = settingsBuilder.cancelBuildSettings().build();
    retryBuildSettings = settingsBuilder.retryBuildSettings().build();
    retryBuildOperationSettings = settingsBuilder.retryBuildOperationSettings().build();
    approveBuildSettings = settingsBuilder.approveBuildSettings().build();
    approveBuildOperationSettings = settingsBuilder.approveBuildOperationSettings().build();
    createBuildTriggerSettings = settingsBuilder.createBuildTriggerSettings().build();
    getBuildTriggerSettings = settingsBuilder.getBuildTriggerSettings().build();
    listBuildTriggersSettings = settingsBuilder.listBuildTriggersSettings().build();
    deleteBuildTriggerSettings = settingsBuilder.deleteBuildTriggerSettings().build();
    updateBuildTriggerSettings = settingsBuilder.updateBuildTriggerSettings().build();
    runBuildTriggerSettings = settingsBuilder.runBuildTriggerSettings().build();
    runBuildTriggerOperationSettings = settingsBuilder.runBuildTriggerOperationSettings().build();
    receiveGitHubDotComWebhookSettings =
        settingsBuilder.receiveGitHubDotComWebhookSettings().build();
    receiveRegionalWebhookSettings = settingsBuilder.receiveRegionalWebhookSettings().build();
    receiveWebhookSettings = settingsBuilder.receiveWebhookSettings().build();
    receiveTriggerWebhookSettings = settingsBuilder.receiveTriggerWebhookSettings().build();
    createBitbucketServerConfigSettings =
        settingsBuilder.createBitbucketServerConfigSettings().build();
    createBitbucketServerConfigOperationSettings =
        settingsBuilder.createBitbucketServerConfigOperationSettings().build();
    updateBitbucketServerConfigSettings =
        settingsBuilder.updateBitbucketServerConfigSettings().build();
    updateBitbucketServerConfigOperationSettings =
        settingsBuilder.updateBitbucketServerConfigOperationSettings().build();
    getBitbucketServerConfigSettings = settingsBuilder.getBitbucketServerConfigSettings().build();
    listBitbucketServerConfigsSettings =
        settingsBuilder.listBitbucketServerConfigsSettings().build();
    deleteBitbucketServerConfigSettings =
        settingsBuilder.deleteBitbucketServerConfigSettings().build();
    deleteBitbucketServerConfigOperationSettings =
        settingsBuilder.deleteBitbucketServerConfigOperationSettings().build();
    listBitbucketServerRepositoriesSettings =
        settingsBuilder.listBitbucketServerRepositoriesSettings().build();
    removeBitbucketServerConnectedRepositorySettings =
        settingsBuilder.removeBitbucketServerConnectedRepositorySettings().build();
    batchCreateBitbucketServerConnectedRepositoriesSettings =
        settingsBuilder.batchCreateBitbucketServerConnectedRepositoriesSettings().build();
    batchCreateBitbucketServerConnectedRepositoriesOperationSettings =
        settingsBuilder.batchCreateBitbucketServerConnectedRepositoriesOperationSettings().build();
    createGitHubEnterpriseConfigSettings =
        settingsBuilder.createGitHubEnterpriseConfigSettings().build();
    createGitHubEnterpriseConfigOperationSettings =
        settingsBuilder.createGitHubEnterpriseConfigOperationSettings().build();
    updateGitHubEnterpriseConfigSettings =
        settingsBuilder.updateGitHubEnterpriseConfigSettings().build();
    updateGitHubEnterpriseConfigOperationSettings =
        settingsBuilder.updateGitHubEnterpriseConfigOperationSettings().build();
    getGitHubEnterpriseConfigSettings = settingsBuilder.getGitHubEnterpriseConfigSettings().build();
    listGitHubEnterpriseConfigsSettings =
        settingsBuilder.listGitHubEnterpriseConfigsSettings().build();
    deleteGitHubEnterpriseConfigSettings =
        settingsBuilder.deleteGitHubEnterpriseConfigSettings().build();
    deleteGitHubEnterpriseConfigOperationSettings =
        settingsBuilder.deleteGitHubEnterpriseConfigOperationSettings().build();
    createWorkerPoolSettings = settingsBuilder.createWorkerPoolSettings().build();
    createWorkerPoolOperationSettings = settingsBuilder.createWorkerPoolOperationSettings().build();
    getWorkerPoolSettings = settingsBuilder.getWorkerPoolSettings().build();
    deleteWorkerPoolSettings = settingsBuilder.deleteWorkerPoolSettings().build();
    deleteWorkerPoolOperationSettings = settingsBuilder.deleteWorkerPoolOperationSettings().build();
    updateWorkerPoolSettings = settingsBuilder.updateWorkerPoolSettings().build();
    updateWorkerPoolOperationSettings = settingsBuilder.updateWorkerPoolOperationSettings().build();
    listWorkerPoolsSettings = settingsBuilder.listWorkerPoolsSettings().build();
    getDefaultServiceAccountSettings = settingsBuilder.getDefaultServiceAccountSettings().build();
  }

  @Override
  protected LibraryMetadata getLibraryMetadata() {
    return LibraryMetadata.newBuilder()
        .setArtifactName("com.google.cloud:google-cloud-build")
        .setRepository("googleapis/google-cloud-java")
        .setVersion(Version.VERSION)
        .build();
  }

  /** Builder for CloudBuildStubSettings. */
  public static class Builder extends StubSettings.Builder<CloudBuildStubSettings, Builder> {
    private final ImmutableList<UnaryCallSettings.Builder<?, ?>> unaryMethodSettingsBuilders;
    private final UnaryCallSettings.Builder<CreateBuildRequest, Operation> createBuildSettings;
    private final OperationCallSettings.Builder<CreateBuildRequest, Build, BuildOperationMetadata>
        createBuildOperationSettings;
    private final UnaryCallSettings.Builder<GetBuildRequest, Build> getBuildSettings;
    private final PagedCallSettings.Builder<
            ListBuildsRequest, ListBuildsResponse, ListBuildsPagedResponse>
        listBuildsSettings;
    private final UnaryCallSettings.Builder<CancelBuildRequest, Build> cancelBuildSettings;
    private final UnaryCallSettings.Builder<RetryBuildRequest, Operation> retryBuildSettings;
    private final OperationCallSettings.Builder<RetryBuildRequest, Build, BuildOperationMetadata>
        retryBuildOperationSettings;
    private final UnaryCallSettings.Builder<ApproveBuildRequest, Operation> approveBuildSettings;
    private final OperationCallSettings.Builder<ApproveBuildRequest, Build, BuildOperationMetadata>
        approveBuildOperationSettings;
    private final UnaryCallSettings.Builder<CreateBuildTriggerRequest, BuildTrigger>
        createBuildTriggerSettings;
    private final UnaryCallSettings.Builder<GetBuildTriggerRequest, BuildTrigger>
        getBuildTriggerSettings;
    private final PagedCallSettings.Builder<
            ListBuildTriggersRequest, ListBuildTriggersResponse, ListBuildTriggersPagedResponse>
        listBuildTriggersSettings;
    private final UnaryCallSettings.Builder<DeleteBuildTriggerRequest, Empty>
        deleteBuildTriggerSettings;
    private final UnaryCallSettings.Builder<UpdateBuildTriggerRequest, BuildTrigger>
        updateBuildTriggerSettings;
    private final UnaryCallSettings.Builder<RunBuildTriggerRequest, Operation>
        runBuildTriggerSettings;
    private final OperationCallSettings.Builder<
            RunBuildTriggerRequest, Build, BuildOperationMetadata>
        runBuildTriggerOperationSettings;
    private final UnaryCallSettings.Builder<WebhookRequest, Empty>
        receiveGitHubDotComWebhookSettings;
    private final UnaryCallSettings.Builder<RegionalWebhookRequest, Empty>
        receiveRegionalWebhookSettings;
    private final UnaryCallSettings.Builder<WebhookRequest, Empty> receiveWebhookSettings;
    private final UnaryCallSettings.Builder<
            ReceiveTriggerWebhookRequest, ReceiveTriggerWebhookResponse>
        receiveTriggerWebhookSettings;
    private final UnaryCallSettings.Builder<CreateBitbucketServerConfigRequest, Operation>
        createBitbucketServerConfigSettings;
    private final OperationCallSettings.Builder<
            CreateBitbucketServerConfigRequest,
            BitbucketServerConfig,
            CreateBitbucketServerConfigOperationMetadata>
        createBitbucketServerConfigOperationSettings;
    private final UnaryCallSettings.Builder<UpdateBitbucketServerConfigRequest, Operation>
        updateBitbucketServerConfigSettings;
    private final OperationCallSettings.Builder<
            UpdateBitbucketServerConfigRequest,
            BitbucketServerConfig,
            UpdateBitbucketServerConfigOperationMetadata>
        updateBitbucketServerConfigOperationSettings;
    private final UnaryCallSettings.Builder<GetBitbucketServerConfigRequest, BitbucketServerConfig>
        getBitbucketServerConfigSettings;
    private final PagedCallSettings.Builder<
            ListBitbucketServerConfigsRequest,
            ListBitbucketServerConfigsResponse,
            ListBitbucketServerConfigsPagedResponse>
        listBitbucketServerConfigsSettings;
    private final UnaryCallSettings.Builder<DeleteBitbucketServerConfigRequest, Operation>
        deleteBitbucketServerConfigSettings;
    private final OperationCallSettings.Builder<
            DeleteBitbucketServerConfigRequest, Empty, DeleteBitbucketServerConfigOperationMetadata>
        deleteBitbucketServerConfigOperationSettings;
    private final PagedCallSettings.Builder<
            ListBitbucketServerRepositoriesRequest,
            ListBitbucketServerRepositoriesResponse,
            ListBitbucketServerRepositoriesPagedResponse>
        listBitbucketServerRepositoriesSettings;
    private final UnaryCallSettings.Builder<RemoveBitbucketServerConnectedRepositoryRequest, Empty>
        removeBitbucketServerConnectedRepositorySettings;
    private final UnaryCallSettings.Builder<
            BatchCreateBitbucketServerConnectedRepositoriesRequest, Operation>
        batchCreateBitbucketServerConnectedRepositoriesSettings;
    private final OperationCallSettings.Builder<
            BatchCreateBitbucketServerConnectedRepositoriesRequest,
            BatchCreateBitbucketServerConnectedRepositoriesResponse,
            BatchCreateBitbucketServerConnectedRepositoriesResponseMetadata>
        batchCreateBitbucketServerConnectedRepositoriesOperationSettings;
    private final UnaryCallSettings.Builder<CreateGitHubEnterpriseConfigRequest, Operation>
        createGitHubEnterpriseConfigSettings;
    private final OperationCallSettings.Builder<
            CreateGitHubEnterpriseConfigRequest,
            GitHubEnterpriseConfig,
            CreateGitHubEnterpriseConfigOperationMetadata>
        createGitHubEnterpriseConfigOperationSettings;
    private final UnaryCallSettings.Builder<UpdateGitHubEnterpriseConfigRequest, Operation>
        updateGitHubEnterpriseConfigSettings;
    private final OperationCallSettings.Builder<
            UpdateGitHubEnterpriseConfigRequest,
            GitHubEnterpriseConfig,
            UpdateGitHubEnterpriseConfigOperationMetadata>
        updateGitHubEnterpriseConfigOperationSettings;
    private final UnaryCallSettings.Builder<
            GetGitHubEnterpriseConfigRequest, GitHubEnterpriseConfig>
        getGitHubEnterpriseConfigSettings;
    private final UnaryCallSettings.Builder<
            ListGithubEnterpriseConfigsRequest, ListGithubEnterpriseConfigsResponse>
        listGitHubEnterpriseConfigsSettings;
    private final UnaryCallSettings.Builder<DeleteGitHubEnterpriseConfigRequest, Operation>
        deleteGitHubEnterpriseConfigSettings;
    private final OperationCallSettings.Builder<
            DeleteGitHubEnterpriseConfigRequest,
            Empty,
            DeleteGitHubEnterpriseConfigOperationMetadata>
        deleteGitHubEnterpriseConfigOperationSettings;
    private final UnaryCallSettings.Builder<CreateWorkerPoolRequest, Operation>
        createWorkerPoolSettings;
    private final OperationCallSettings.Builder<
            CreateWorkerPoolRequest, WorkerPool, CreateWorkerPoolOperationMetadata>
        createWorkerPoolOperationSettings;
    private final UnaryCallSettings.Builder<GetWorkerPoolRequest, WorkerPool> getWorkerPoolSettings;
    private final UnaryCallSettings.Builder<DeleteWorkerPoolRequest, Operation>
        deleteWorkerPoolSettings;
    private final OperationCallSettings.Builder<
            DeleteWorkerPoolRequest, Empty, DeleteWorkerPoolOperationMetadata>
        deleteWorkerPoolOperationSettings;
    private final UnaryCallSettings.Builder<UpdateWorkerPoolRequest, Operation>
        updateWorkerPoolSettings;
    private final OperationCallSettings.Builder<
            UpdateWorkerPoolRequest, WorkerPool, UpdateWorkerPoolOperationMetadata>
        updateWorkerPoolOperationSettings;
    private final PagedCallSettings.Builder<
            ListWorkerPoolsRequest, ListWorkerPoolsResponse, ListWorkerPoolsPagedResponse>
        listWorkerPoolsSettings;
    private final UnaryCallSettings.Builder<GetDefaultServiceAccountRequest, DefaultServiceAccount>
        getDefaultServiceAccountSettings;
    private static final ImmutableMap<String, ImmutableSet<StatusCode.Code>>
        RETRYABLE_CODE_DEFINITIONS;

    static {
      ImmutableMap.Builder<String, ImmutableSet<StatusCode.Code>> definitions =
          ImmutableMap.builder();
      definitions.put(
          "no_retry_1_codes", ImmutableSet.copyOf(Lists.<StatusCode.Code>newArrayList()));
      definitions.put(
          "retry_policy_0_codes",
          ImmutableSet.copyOf(
              Lists.<StatusCode.Code>newArrayList(
                  StatusCode.Code.UNAVAILABLE, StatusCode.Code.DEADLINE_EXCEEDED)));
      definitions.put("no_retry_codes", ImmutableSet.copyOf(Lists.<StatusCode.Code>newArrayList()));
      RETRYABLE_CODE_DEFINITIONS = definitions.build();
    }

    private static final ImmutableMap<String, RetrySettings> RETRY_PARAM_DEFINITIONS;

    static {
      ImmutableMap.Builder<String, RetrySettings> definitions = ImmutableMap.builder();
      RetrySettings settings = null;
      settings =
          RetrySettings.newBuilder()
              .setInitialRpcTimeoutDuration(Duration.ofMillis(600000L))
              .setRpcTimeoutMultiplier(1.0)
              .setMaxRpcTimeoutDuration(Duration.ofMillis(600000L))
              .setTotalTimeoutDuration(Duration.ofMillis(600000L))
              .build();
      definitions.put("no_retry_1_params", settings);
      settings =
          RetrySettings.newBuilder()
              .setInitialRetryDelayDuration(Duration.ofMillis(100L))
              .setRetryDelayMultiplier(1.3)
              .setMaxRetryDelayDuration(Duration.ofMillis(60000L))
              .setInitialRpcTimeoutDuration(Duration.ofMillis(600000L))
              .setRpcTimeoutMultiplier(1.0)
              .setMaxRpcTimeoutDuration(Duration.ofMillis(600000L))
              .setTotalTimeoutDuration(Duration.ofMillis(600000L))
              .build();
      definitions.put("retry_policy_0_params", settings);
      settings = RetrySettings.newBuilder().setRpcTimeoutMultiplier(1.0).build();
      definitions.put("no_retry_params", settings);
      RETRY_PARAM_DEFINITIONS = definitions.build();
    }

    protected Builder() {
      this(((ClientContext) null));
    }

    protected Builder(@Nullable ClientContext clientContext) {
      super(clientContext);

      createBuildSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      createBuildOperationSettings = OperationCallSettings.newBuilder();
      getBuildSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      listBuildsSettings = PagedCallSettings.newBuilder(LIST_BUILDS_PAGE_STR_FACT);
      cancelBuildSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      retryBuildSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      retryBuildOperationSettings = OperationCallSettings.newBuilder();
      approveBuildSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      approveBuildOperationSettings = OperationCallSettings.newBuilder();
      createBuildTriggerSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      getBuildTriggerSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      listBuildTriggersSettings = PagedCallSettings.newBuilder(LIST_BUILD_TRIGGERS_PAGE_STR_FACT);
      deleteBuildTriggerSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      updateBuildTriggerSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      runBuildTriggerSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      runBuildTriggerOperationSettings = OperationCallSettings.newBuilder();
      receiveGitHubDotComWebhookSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      receiveRegionalWebhookSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      receiveWebhookSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      receiveTriggerWebhookSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      createBitbucketServerConfigSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      createBitbucketServerConfigOperationSettings = OperationCallSettings.newBuilder();
      updateBitbucketServerConfigSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      updateBitbucketServerConfigOperationSettings = OperationCallSettings.newBuilder();
      getBitbucketServerConfigSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      listBitbucketServerConfigsSettings =
          PagedCallSettings.newBuilder(LIST_BITBUCKET_SERVER_CONFIGS_PAGE_STR_FACT);
      deleteBitbucketServerConfigSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      deleteBitbucketServerConfigOperationSettings = OperationCallSettings.newBuilder();
      listBitbucketServerRepositoriesSettings =
          PagedCallSettings.newBuilder(LIST_BITBUCKET_SERVER_REPOSITORIES_PAGE_STR_FACT);
      removeBitbucketServerConnectedRepositorySettings =
          UnaryCallSettings.newUnaryCallSettingsBuilder();
      batchCreateBitbucketServerConnectedRepositoriesSettings =
          UnaryCallSettings.newUnaryCallSettingsBuilder();
      batchCreateBitbucketServerConnectedRepositoriesOperationSettings =
          OperationCallSettings.newBuilder();
      createGitHubEnterpriseConfigSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      createGitHubEnterpriseConfigOperationSettings = OperationCallSettings.newBuilder();
      updateGitHubEnterpriseConfigSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      updateGitHubEnterpriseConfigOperationSettings = OperationCallSettings.newBuilder();
      getGitHubEnterpriseConfigSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      listGitHubEnterpriseConfigsSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      deleteGitHubEnterpriseConfigSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      deleteGitHubEnterpriseConfigOperationSettings = OperationCallSettings.newBuilder();
      createWorkerPoolSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      createWorkerPoolOperationSettings = OperationCallSettings.newBuilder();
      getWorkerPoolSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      deleteWorkerPoolSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      deleteWorkerPoolOperationSettings = OperationCallSettings.newBuilder();
      updateWorkerPoolSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      updateWorkerPoolOperationSettings = OperationCallSettings.newBuilder();
      listWorkerPoolsSettings = PagedCallSettings.newBuilder(LIST_WORKER_POOLS_PAGE_STR_FACT);
      getDefaultServiceAccountSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();

      unaryMethodSettingsBuilders =
          ImmutableList.<UnaryCallSettings.Builder<?, ?>>of(
              createBuildSettings,
              getBuildSettings,
              listBuildsSettings,
              cancelBuildSettings,
              retryBuildSettings,
              approveBuildSettings,
              createBuildTriggerSettings,
              getBuildTriggerSettings,
              listBuildTriggersSettings,
              deleteBuildTriggerSettings,
              updateBuildTriggerSettings,
              runBuildTriggerSettings,
              receiveGitHubDotComWebhookSettings,
              receiveRegionalWebhookSettings,
              receiveWebhookSettings,
              receiveTriggerWebhookSettings,
              createBitbucketServerConfigSettings,
              updateBitbucketServerConfigSettings,
              getBitbucketServerConfigSettings,
              listBitbucketServerConfigsSettings,
              deleteBitbucketServerConfigSettings,
              listBitbucketServerRepositoriesSettings,
              removeBitbucketServerConnectedRepositorySettings,
              batchCreateBitbucketServerConnectedRepositoriesSettings,
              createGitHubEnterpriseConfigSettings,
              updateGitHubEnterpriseConfigSettings,
              getGitHubEnterpriseConfigSettings,
              listGitHubEnterpriseConfigsSettings,
              deleteGitHubEnterpriseConfigSettings,
              createWorkerPoolSettings,
              getWorkerPoolSettings,
              deleteWorkerPoolSettings,
              updateWorkerPoolSettings,
              listWorkerPoolsSettings,
              getDefaultServiceAccountSettings);
      initDefaults(this);
    }

    protected Builder(CloudBuildStubSettings settings) {
      super(settings);

      createBuildSettings = settings.createBuildSettings.toBuilder();
      createBuildOperationSettings = settings.createBuildOperationSettings.toBuilder();
      getBuildSettings = settings.getBuildSettings.toBuilder();
      listBuildsSettings = settings.listBuildsSettings.toBuilder();
      cancelBuildSettings = settings.cancelBuildSettings.toBuilder();
      retryBuildSettings = settings.retryBuildSettings.toBuilder();
      retryBuildOperationSettings = settings.retryBuildOperationSettings.toBuilder();
      approveBuildSettings = settings.approveBuildSettings.toBuilder();
      approveBuildOperationSettings = settings.approveBuildOperationSettings.toBuilder();
      createBuildTriggerSettings = settings.createBuildTriggerSettings.toBuilder();
      getBuildTriggerSettings = settings.getBuildTriggerSettings.toBuilder();
      listBuildTriggersSettings = settings.listBuildTriggersSettings.toBuilder();
      deleteBuildTriggerSettings = settings.deleteBuildTriggerSettings.toBuilder();
      updateBuildTriggerSettings = settings.updateBuildTriggerSettings.toBuilder();
      runBuildTriggerSettings = settings.runBuildTriggerSettings.toBuilder();
      runBuildTriggerOperationSettings = settings.runBuildTriggerOperationSettings.toBuilder();
      receiveGitHubDotComWebhookSettings = settings.receiveGitHubDotComWebhookSettings.toBuilder();
      receiveRegionalWebhookSettings = settings.receiveRegionalWebhookSettings.toBuilder();
      receiveWebhookSettings = settings.receiveWebhookSettings.toBuilder();
      receiveTriggerWebhookSettings = settings.receiveTriggerWebhookSettings.toBuilder();
      createBitbucketServerConfigSettings =
          settings.createBitbucketServerConfigSettings.toBuilder();
      createBitbucketServerConfigOperationSettings =
          settings.createBitbucketServerConfigOperationSettings.toBuilder();
      updateBitbucketServerConfigSettings =
          settings.updateBitbucketServerConfigSettings.toBuilder();
      updateBitbucketServerConfigOperationSettings =
          settings.updateBitbucketServerConfigOperationSettings.toBuilder();
      getBitbucketServerConfigSettings = settings.getBitbucketServerConfigSettings.toBuilder();
      listBitbucketServerConfigsSettings = settings.listBitbucketServerConfigsSettings.toBuilder();
      deleteBitbucketServerConfigSettings =
          settings.deleteBitbucketServerConfigSettings.toBuilder();
      deleteBitbucketServerConfigOperationSettings =
          settings.deleteBitbucketServerConfigOperationSettings.toBuilder();
      listBitbucketServerRepositoriesSettings =
          settings.listBitbucketServerRepositoriesSettings.toBuilder();
      removeBitbucketServerConnectedRepositorySettings =
          settings.removeBitbucketServerConnectedRepositorySettings.toBuilder();
      batchCreateBitbucketServerConnectedRepositoriesSettings =
          settings.batchCreateBitbucketServerConnectedRepositoriesSettings.toBuilder();
      batchCreateBitbucketServerConnectedRepositoriesOperationSettings =
          settings.batchCreateBitbucketServerConnectedRepositoriesOperationSettings.toBuilder();
      createGitHubEnterpriseConfigSettings =
          settings.createGitHubEnterpriseConfigSettings.toBuilder();
      createGitHubEnterpriseConfigOperationSettings =
          settings.createGitHubEnterpriseConfigOperationSettings.toBuilder();
      updateGitHubEnterpriseConfigSettings =
          settings.updateGitHubEnterpriseConfigSettings.toBuilder();
      updateGitHubEnterpriseConfigOperationSettings =
          settings.updateGitHubEnterpriseConfigOperationSettings.toBuilder();
      getGitHubEnterpriseConfigSettings = settings.getGitHubEnterpriseConfigSettings.toBuilder();
      listGitHubEnterpriseConfigsSettings =
          settings.listGitHubEnterpriseConfigsSettings.toBuilder();
      deleteGitHubEnterpriseConfigSettings =
          settings.deleteGitHubEnterpriseConfigSettings.toBuilder();
      deleteGitHubEnterpriseConfigOperationSettings =
          settings.deleteGitHubEnterpriseConfigOperationSettings.toBuilder();
      createWorkerPoolSettings = settings.createWorkerPoolSettings.toBuilder();
      createWorkerPoolOperationSettings = settings.createWorkerPoolOperationSettings.toBuilder();
      getWorkerPoolSettings = settings.getWorkerPoolSettings.toBuilder();
      deleteWorkerPoolSettings = settings.deleteWorkerPoolSettings.toBuilder();
      deleteWorkerPoolOperationSettings = settings.deleteWorkerPoolOperationSettings.toBuilder();
      updateWorkerPoolSettings = settings.updateWorkerPoolSettings.toBuilder();
      updateWorkerPoolOperationSettings = settings.updateWorkerPoolOperationSettings.toBuilder();
      listWorkerPoolsSettings = settings.listWorkerPoolsSettings.toBuilder();
      getDefaultServiceAccountSettings = settings.getDefaultServiceAccountSettings.toBuilder();

      unaryMethodSettingsBuilders =
          ImmutableList.<UnaryCallSettings.Builder<?, ?>>of(
              createBuildSettings,
              getBuildSettings,
              listBuildsSettings,
              cancelBuildSettings,
              retryBuildSettings,
              approveBuildSettings,
              createBuildTriggerSettings,
              getBuildTriggerSettings,
              listBuildTriggersSettings,
              deleteBuildTriggerSettings,
              updateBuildTriggerSettings,
              runBuildTriggerSettings,
              receiveGitHubDotComWebhookSettings,
              receiveRegionalWebhookSettings,
              receiveWebhookSettings,
              receiveTriggerWebhookSettings,
              createBitbucketServerConfigSettings,
              updateBitbucketServerConfigSettings,
              getBitbucketServerConfigSettings,
              listBitbucketServerConfigsSettings,
              deleteBitbucketServerConfigSettings,
              listBitbucketServerRepositoriesSettings,
              removeBitbucketServerConnectedRepositorySettings,
              batchCreateBitbucketServerConnectedRepositoriesSettings,
              createGitHubEnterpriseConfigSettings,
              updateGitHubEnterpriseConfigSettings,
              getGitHubEnterpriseConfigSettings,
              listGitHubEnterpriseConfigsSettings,
              deleteGitHubEnterpriseConfigSettings,
              createWorkerPoolSettings,
              getWorkerPoolSettings,
              deleteWorkerPoolSettings,
              updateWorkerPoolSettings,
              listWorkerPoolsSettings,
              getDefaultServiceAccountSettings);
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
          .createBuildSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_1_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_1_params"));

      builder
          .getBuildSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_0_params"));

      builder
          .listBuildsSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_0_params"));

      builder
          .cancelBuildSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_1_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_1_params"));

      builder
          .retryBuildSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_1_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_1_params"));

      builder
          .approveBuildSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .createBuildTriggerSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_1_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_1_params"));

      builder
          .getBuildTriggerSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_0_params"));

      builder
          .listBuildTriggersSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_0_params"));

      builder
          .deleteBuildTriggerSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_0_params"));

      builder
          .updateBuildTriggerSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_1_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_1_params"));

      builder
          .runBuildTriggerSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_1_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_1_params"));

      builder
          .receiveGitHubDotComWebhookSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .receiveRegionalWebhookSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .receiveWebhookSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .receiveTriggerWebhookSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .createBitbucketServerConfigSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .updateBitbucketServerConfigSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .getBitbucketServerConfigSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .listBitbucketServerConfigsSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .deleteBitbucketServerConfigSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .listBitbucketServerRepositoriesSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .removeBitbucketServerConnectedRepositorySettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .batchCreateBitbucketServerConnectedRepositoriesSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .createGitHubEnterpriseConfigSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .updateGitHubEnterpriseConfigSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .getGitHubEnterpriseConfigSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .listGitHubEnterpriseConfigsSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .deleteGitHubEnterpriseConfigSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .createWorkerPoolSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_1_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_1_params"));

      builder
          .getWorkerPoolSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_0_params"));

      builder
          .deleteWorkerPoolSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_1_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_1_params"));

      builder
          .updateWorkerPoolSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_1_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_1_params"));

      builder
          .listWorkerPoolsSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_0_params"));

      builder
          .getDefaultServiceAccountSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .createBuildOperationSettings()
          .setInitialCallSettings(
              UnaryCallSettings.<CreateBuildRequest, OperationSnapshot>newUnaryCallSettingsBuilder()
                  .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_1_codes"))
                  .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_1_params"))
                  .build())
          .setResponseTransformer(
              ProtoOperationTransformers.ResponseTransformer.create(Build.class))
          .setMetadataTransformer(
              ProtoOperationTransformers.MetadataTransformer.create(BuildOperationMetadata.class))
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
          .retryBuildOperationSettings()
          .setInitialCallSettings(
              UnaryCallSettings.<RetryBuildRequest, OperationSnapshot>newUnaryCallSettingsBuilder()
                  .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_1_codes"))
                  .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_1_params"))
                  .build())
          .setResponseTransformer(
              ProtoOperationTransformers.ResponseTransformer.create(Build.class))
          .setMetadataTransformer(
              ProtoOperationTransformers.MetadataTransformer.create(BuildOperationMetadata.class))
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
          .approveBuildOperationSettings()
          .setInitialCallSettings(
              UnaryCallSettings
                  .<ApproveBuildRequest, OperationSnapshot>newUnaryCallSettingsBuilder()
                  .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
                  .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"))
                  .build())
          .setResponseTransformer(
              ProtoOperationTransformers.ResponseTransformer.create(Build.class))
          .setMetadataTransformer(
              ProtoOperationTransformers.MetadataTransformer.create(BuildOperationMetadata.class))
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
          .runBuildTriggerOperationSettings()
          .setInitialCallSettings(
              UnaryCallSettings
                  .<RunBuildTriggerRequest, OperationSnapshot>newUnaryCallSettingsBuilder()
                  .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_1_codes"))
                  .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_1_params"))
                  .build())
          .setResponseTransformer(
              ProtoOperationTransformers.ResponseTransformer.create(Build.class))
          .setMetadataTransformer(
              ProtoOperationTransformers.MetadataTransformer.create(BuildOperationMetadata.class))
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
          .createBitbucketServerConfigOperationSettings()
          .setInitialCallSettings(
              UnaryCallSettings
                  .<CreateBitbucketServerConfigRequest, OperationSnapshot>
                      newUnaryCallSettingsBuilder()
                  .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
                  .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"))
                  .build())
          .setResponseTransformer(
              ProtoOperationTransformers.ResponseTransformer.create(BitbucketServerConfig.class))
          .setMetadataTransformer(
              ProtoOperationTransformers.MetadataTransformer.create(
                  CreateBitbucketServerConfigOperationMetadata.class))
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
          .updateBitbucketServerConfigOperationSettings()
          .setInitialCallSettings(
              UnaryCallSettings
                  .<UpdateBitbucketServerConfigRequest, OperationSnapshot>
                      newUnaryCallSettingsBuilder()
                  .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
                  .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"))
                  .build())
          .setResponseTransformer(
              ProtoOperationTransformers.ResponseTransformer.create(BitbucketServerConfig.class))
          .setMetadataTransformer(
              ProtoOperationTransformers.MetadataTransformer.create(
                  UpdateBitbucketServerConfigOperationMetadata.class))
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
          .deleteBitbucketServerConfigOperationSettings()
          .setInitialCallSettings(
              UnaryCallSettings
                  .<DeleteBitbucketServerConfigRequest, OperationSnapshot>
                      newUnaryCallSettingsBuilder()
                  .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
                  .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"))
                  .build())
          .setResponseTransformer(
              ProtoOperationTransformers.ResponseTransformer.create(Empty.class))
          .setMetadataTransformer(
              ProtoOperationTransformers.MetadataTransformer.create(
                  DeleteBitbucketServerConfigOperationMetadata.class))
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
          .batchCreateBitbucketServerConnectedRepositoriesOperationSettings()
          .setInitialCallSettings(
              UnaryCallSettings
                  .<BatchCreateBitbucketServerConnectedRepositoriesRequest, OperationSnapshot>
                      newUnaryCallSettingsBuilder()
                  .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
                  .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"))
                  .build())
          .setResponseTransformer(
              ProtoOperationTransformers.ResponseTransformer.create(
                  BatchCreateBitbucketServerConnectedRepositoriesResponse.class))
          .setMetadataTransformer(
              ProtoOperationTransformers.MetadataTransformer.create(
                  BatchCreateBitbucketServerConnectedRepositoriesResponseMetadata.class))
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
          .createGitHubEnterpriseConfigOperationSettings()
          .setInitialCallSettings(
              UnaryCallSettings
                  .<CreateGitHubEnterpriseConfigRequest, OperationSnapshot>
                      newUnaryCallSettingsBuilder()
                  .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
                  .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"))
                  .build())
          .setResponseTransformer(
              ProtoOperationTransformers.ResponseTransformer.create(GitHubEnterpriseConfig.class))
          .setMetadataTransformer(
              ProtoOperationTransformers.MetadataTransformer.create(
                  CreateGitHubEnterpriseConfigOperationMetadata.class))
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
          .updateGitHubEnterpriseConfigOperationSettings()
          .setInitialCallSettings(
              UnaryCallSettings
                  .<UpdateGitHubEnterpriseConfigRequest, OperationSnapshot>
                      newUnaryCallSettingsBuilder()
                  .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
                  .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"))
                  .build())
          .setResponseTransformer(
              ProtoOperationTransformers.ResponseTransformer.create(GitHubEnterpriseConfig.class))
          .setMetadataTransformer(
              ProtoOperationTransformers.MetadataTransformer.create(
                  UpdateGitHubEnterpriseConfigOperationMetadata.class))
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
          .deleteGitHubEnterpriseConfigOperationSettings()
          .setInitialCallSettings(
              UnaryCallSettings
                  .<DeleteGitHubEnterpriseConfigRequest, OperationSnapshot>
                      newUnaryCallSettingsBuilder()
                  .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
                  .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"))
                  .build())
          .setResponseTransformer(
              ProtoOperationTransformers.ResponseTransformer.create(Empty.class))
          .setMetadataTransformer(
              ProtoOperationTransformers.MetadataTransformer.create(
                  DeleteGitHubEnterpriseConfigOperationMetadata.class))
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
          .createWorkerPoolOperationSettings()
          .setInitialCallSettings(
              UnaryCallSettings
                  .<CreateWorkerPoolRequest, OperationSnapshot>newUnaryCallSettingsBuilder()
                  .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_1_codes"))
                  .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_1_params"))
                  .build())
          .setResponseTransformer(
              ProtoOperationTransformers.ResponseTransformer.create(WorkerPool.class))
          .setMetadataTransformer(
              ProtoOperationTransformers.MetadataTransformer.create(
                  CreateWorkerPoolOperationMetadata.class))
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
          .deleteWorkerPoolOperationSettings()
          .setInitialCallSettings(
              UnaryCallSettings
                  .<DeleteWorkerPoolRequest, OperationSnapshot>newUnaryCallSettingsBuilder()
                  .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_1_codes"))
                  .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_1_params"))
                  .build())
          .setResponseTransformer(
              ProtoOperationTransformers.ResponseTransformer.create(Empty.class))
          .setMetadataTransformer(
              ProtoOperationTransformers.MetadataTransformer.create(
                  DeleteWorkerPoolOperationMetadata.class))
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
          .updateWorkerPoolOperationSettings()
          .setInitialCallSettings(
              UnaryCallSettings
                  .<UpdateWorkerPoolRequest, OperationSnapshot>newUnaryCallSettingsBuilder()
                  .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_1_codes"))
                  .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_1_params"))
                  .build())
          .setResponseTransformer(
              ProtoOperationTransformers.ResponseTransformer.create(WorkerPool.class))
          .setMetadataTransformer(
              ProtoOperationTransformers.MetadataTransformer.create(
                  UpdateWorkerPoolOperationMetadata.class))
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

    /** Returns the builder for the settings used for calls to createBuild. */
    public UnaryCallSettings.Builder<CreateBuildRequest, Operation> createBuildSettings() {
      return createBuildSettings;
    }

    /** Returns the builder for the settings used for calls to createBuild. */
    public OperationCallSettings.Builder<CreateBuildRequest, Build, BuildOperationMetadata>
        createBuildOperationSettings() {
      return createBuildOperationSettings;
    }

    /** Returns the builder for the settings used for calls to getBuild. */
    public UnaryCallSettings.Builder<GetBuildRequest, Build> getBuildSettings() {
      return getBuildSettings;
    }

    /** Returns the builder for the settings used for calls to listBuilds. */
    public PagedCallSettings.Builder<ListBuildsRequest, ListBuildsResponse, ListBuildsPagedResponse>
        listBuildsSettings() {
      return listBuildsSettings;
    }

    /** Returns the builder for the settings used for calls to cancelBuild. */
    public UnaryCallSettings.Builder<CancelBuildRequest, Build> cancelBuildSettings() {
      return cancelBuildSettings;
    }

    /** Returns the builder for the settings used for calls to retryBuild. */
    public UnaryCallSettings.Builder<RetryBuildRequest, Operation> retryBuildSettings() {
      return retryBuildSettings;
    }

    /** Returns the builder for the settings used for calls to retryBuild. */
    public OperationCallSettings.Builder<RetryBuildRequest, Build, BuildOperationMetadata>
        retryBuildOperationSettings() {
      return retryBuildOperationSettings;
    }

    /** Returns the builder for the settings used for calls to approveBuild. */
    public UnaryCallSettings.Builder<ApproveBuildRequest, Operation> approveBuildSettings() {
      return approveBuildSettings;
    }

    /** Returns the builder for the settings used for calls to approveBuild. */
    public OperationCallSettings.Builder<ApproveBuildRequest, Build, BuildOperationMetadata>
        approveBuildOperationSettings() {
      return approveBuildOperationSettings;
    }

    /** Returns the builder for the settings used for calls to createBuildTrigger. */
    public UnaryCallSettings.Builder<CreateBuildTriggerRequest, BuildTrigger>
        createBuildTriggerSettings() {
      return createBuildTriggerSettings;
    }

    /** Returns the builder for the settings used for calls to getBuildTrigger. */
    public UnaryCallSettings.Builder<GetBuildTriggerRequest, BuildTrigger>
        getBuildTriggerSettings() {
      return getBuildTriggerSettings;
    }

    /** Returns the builder for the settings used for calls to listBuildTriggers. */
    public PagedCallSettings.Builder<
            ListBuildTriggersRequest, ListBuildTriggersResponse, ListBuildTriggersPagedResponse>
        listBuildTriggersSettings() {
      return listBuildTriggersSettings;
    }

    /** Returns the builder for the settings used for calls to deleteBuildTrigger. */
    public UnaryCallSettings.Builder<DeleteBuildTriggerRequest, Empty>
        deleteBuildTriggerSettings() {
      return deleteBuildTriggerSettings;
    }

    /** Returns the builder for the settings used for calls to updateBuildTrigger. */
    public UnaryCallSettings.Builder<UpdateBuildTriggerRequest, BuildTrigger>
        updateBuildTriggerSettings() {
      return updateBuildTriggerSettings;
    }

    /** Returns the builder for the settings used for calls to runBuildTrigger. */
    public UnaryCallSettings.Builder<RunBuildTriggerRequest, Operation> runBuildTriggerSettings() {
      return runBuildTriggerSettings;
    }

    /** Returns the builder for the settings used for calls to runBuildTrigger. */
    public OperationCallSettings.Builder<RunBuildTriggerRequest, Build, BuildOperationMetadata>
        runBuildTriggerOperationSettings() {
      return runBuildTriggerOperationSettings;
    }

    /** Returns the builder for the settings used for calls to receiveGitHubDotComWebhook. */
    public UnaryCallSettings.Builder<WebhookRequest, Empty> receiveGitHubDotComWebhookSettings() {
      return receiveGitHubDotComWebhookSettings;
    }

    /** Returns the builder for the settings used for calls to receiveRegionalWebhook. */
    public UnaryCallSettings.Builder<RegionalWebhookRequest, Empty>
        receiveRegionalWebhookSettings() {
      return receiveRegionalWebhookSettings;
    }

    /** Returns the builder for the settings used for calls to receiveWebhook. */
    public UnaryCallSettings.Builder<WebhookRequest, Empty> receiveWebhookSettings() {
      return receiveWebhookSettings;
    }

    /** Returns the builder for the settings used for calls to receiveTriggerWebhook. */
    public UnaryCallSettings.Builder<ReceiveTriggerWebhookRequest, ReceiveTriggerWebhookResponse>
        receiveTriggerWebhookSettings() {
      return receiveTriggerWebhookSettings;
    }

    /** Returns the builder for the settings used for calls to createBitbucketServerConfig. */
    public UnaryCallSettings.Builder<CreateBitbucketServerConfigRequest, Operation>
        createBitbucketServerConfigSettings() {
      return createBitbucketServerConfigSettings;
    }

    /** Returns the builder for the settings used for calls to createBitbucketServerConfig. */
    public OperationCallSettings.Builder<
            CreateBitbucketServerConfigRequest,
            BitbucketServerConfig,
            CreateBitbucketServerConfigOperationMetadata>
        createBitbucketServerConfigOperationSettings() {
      return createBitbucketServerConfigOperationSettings;
    }

    /** Returns the builder for the settings used for calls to updateBitbucketServerConfig. */
    public UnaryCallSettings.Builder<UpdateBitbucketServerConfigRequest, Operation>
        updateBitbucketServerConfigSettings() {
      return updateBitbucketServerConfigSettings;
    }

    /** Returns the builder for the settings used for calls to updateBitbucketServerConfig. */
    public OperationCallSettings.Builder<
            UpdateBitbucketServerConfigRequest,
            BitbucketServerConfig,
            UpdateBitbucketServerConfigOperationMetadata>
        updateBitbucketServerConfigOperationSettings() {
      return updateBitbucketServerConfigOperationSettings;
    }

    /** Returns the builder for the settings used for calls to getBitbucketServerConfig. */
    public UnaryCallSettings.Builder<GetBitbucketServerConfigRequest, BitbucketServerConfig>
        getBitbucketServerConfigSettings() {
      return getBitbucketServerConfigSettings;
    }

    /** Returns the builder for the settings used for calls to listBitbucketServerConfigs. */
    public PagedCallSettings.Builder<
            ListBitbucketServerConfigsRequest,
            ListBitbucketServerConfigsResponse,
            ListBitbucketServerConfigsPagedResponse>
        listBitbucketServerConfigsSettings() {
      return listBitbucketServerConfigsSettings;
    }

    /** Returns the builder for the settings used for calls to deleteBitbucketServerConfig. */
    public UnaryCallSettings.Builder<DeleteBitbucketServerConfigRequest, Operation>
        deleteBitbucketServerConfigSettings() {
      return deleteBitbucketServerConfigSettings;
    }

    /** Returns the builder for the settings used for calls to deleteBitbucketServerConfig. */
    public OperationCallSettings.Builder<
            DeleteBitbucketServerConfigRequest, Empty, DeleteBitbucketServerConfigOperationMetadata>
        deleteBitbucketServerConfigOperationSettings() {
      return deleteBitbucketServerConfigOperationSettings;
    }

    /** Returns the builder for the settings used for calls to listBitbucketServerRepositories. */
    public PagedCallSettings.Builder<
            ListBitbucketServerRepositoriesRequest,
            ListBitbucketServerRepositoriesResponse,
            ListBitbucketServerRepositoriesPagedResponse>
        listBitbucketServerRepositoriesSettings() {
      return listBitbucketServerRepositoriesSettings;
    }

    /**
     * Returns the builder for the settings used for calls to
     * removeBitbucketServerConnectedRepository.
     */
    public UnaryCallSettings.Builder<RemoveBitbucketServerConnectedRepositoryRequest, Empty>
        removeBitbucketServerConnectedRepositorySettings() {
      return removeBitbucketServerConnectedRepositorySettings;
    }

    /**
     * Returns the builder for the settings used for calls to
     * batchCreateBitbucketServerConnectedRepositories.
     */
    public UnaryCallSettings.Builder<
            BatchCreateBitbucketServerConnectedRepositoriesRequest, Operation>
        batchCreateBitbucketServerConnectedRepositoriesSettings() {
      return batchCreateBitbucketServerConnectedRepositoriesSettings;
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
      return batchCreateBitbucketServerConnectedRepositoriesOperationSettings;
    }

    /** Returns the builder for the settings used for calls to createGitHubEnterpriseConfig. */
    public UnaryCallSettings.Builder<CreateGitHubEnterpriseConfigRequest, Operation>
        createGitHubEnterpriseConfigSettings() {
      return createGitHubEnterpriseConfigSettings;
    }

    /** Returns the builder for the settings used for calls to createGitHubEnterpriseConfig. */
    public OperationCallSettings.Builder<
            CreateGitHubEnterpriseConfigRequest,
            GitHubEnterpriseConfig,
            CreateGitHubEnterpriseConfigOperationMetadata>
        createGitHubEnterpriseConfigOperationSettings() {
      return createGitHubEnterpriseConfigOperationSettings;
    }

    /** Returns the builder for the settings used for calls to updateGitHubEnterpriseConfig. */
    public UnaryCallSettings.Builder<UpdateGitHubEnterpriseConfigRequest, Operation>
        updateGitHubEnterpriseConfigSettings() {
      return updateGitHubEnterpriseConfigSettings;
    }

    /** Returns the builder for the settings used for calls to updateGitHubEnterpriseConfig. */
    public OperationCallSettings.Builder<
            UpdateGitHubEnterpriseConfigRequest,
            GitHubEnterpriseConfig,
            UpdateGitHubEnterpriseConfigOperationMetadata>
        updateGitHubEnterpriseConfigOperationSettings() {
      return updateGitHubEnterpriseConfigOperationSettings;
    }

    /** Returns the builder for the settings used for calls to getGitHubEnterpriseConfig. */
    public UnaryCallSettings.Builder<GetGitHubEnterpriseConfigRequest, GitHubEnterpriseConfig>
        getGitHubEnterpriseConfigSettings() {
      return getGitHubEnterpriseConfigSettings;
    }

    /** Returns the builder for the settings used for calls to listGitHubEnterpriseConfigs. */
    public UnaryCallSettings.Builder<
            ListGithubEnterpriseConfigsRequest, ListGithubEnterpriseConfigsResponse>
        listGitHubEnterpriseConfigsSettings() {
      return listGitHubEnterpriseConfigsSettings;
    }

    /** Returns the builder for the settings used for calls to deleteGitHubEnterpriseConfig. */
    public UnaryCallSettings.Builder<DeleteGitHubEnterpriseConfigRequest, Operation>
        deleteGitHubEnterpriseConfigSettings() {
      return deleteGitHubEnterpriseConfigSettings;
    }

    /** Returns the builder for the settings used for calls to deleteGitHubEnterpriseConfig. */
    public OperationCallSettings.Builder<
            DeleteGitHubEnterpriseConfigRequest,
            Empty,
            DeleteGitHubEnterpriseConfigOperationMetadata>
        deleteGitHubEnterpriseConfigOperationSettings() {
      return deleteGitHubEnterpriseConfigOperationSettings;
    }

    /** Returns the builder for the settings used for calls to createWorkerPool. */
    public UnaryCallSettings.Builder<CreateWorkerPoolRequest, Operation>
        createWorkerPoolSettings() {
      return createWorkerPoolSettings;
    }

    /** Returns the builder for the settings used for calls to createWorkerPool. */
    public OperationCallSettings.Builder<
            CreateWorkerPoolRequest, WorkerPool, CreateWorkerPoolOperationMetadata>
        createWorkerPoolOperationSettings() {
      return createWorkerPoolOperationSettings;
    }

    /** Returns the builder for the settings used for calls to getWorkerPool. */
    public UnaryCallSettings.Builder<GetWorkerPoolRequest, WorkerPool> getWorkerPoolSettings() {
      return getWorkerPoolSettings;
    }

    /** Returns the builder for the settings used for calls to deleteWorkerPool. */
    public UnaryCallSettings.Builder<DeleteWorkerPoolRequest, Operation>
        deleteWorkerPoolSettings() {
      return deleteWorkerPoolSettings;
    }

    /** Returns the builder for the settings used for calls to deleteWorkerPool. */
    public OperationCallSettings.Builder<
            DeleteWorkerPoolRequest, Empty, DeleteWorkerPoolOperationMetadata>
        deleteWorkerPoolOperationSettings() {
      return deleteWorkerPoolOperationSettings;
    }

    /** Returns the builder for the settings used for calls to updateWorkerPool. */
    public UnaryCallSettings.Builder<UpdateWorkerPoolRequest, Operation>
        updateWorkerPoolSettings() {
      return updateWorkerPoolSettings;
    }

    /** Returns the builder for the settings used for calls to updateWorkerPool. */
    public OperationCallSettings.Builder<
            UpdateWorkerPoolRequest, WorkerPool, UpdateWorkerPoolOperationMetadata>
        updateWorkerPoolOperationSettings() {
      return updateWorkerPoolOperationSettings;
    }

    /** Returns the builder for the settings used for calls to listWorkerPools. */
    public PagedCallSettings.Builder<
            ListWorkerPoolsRequest, ListWorkerPoolsResponse, ListWorkerPoolsPagedResponse>
        listWorkerPoolsSettings() {
      return listWorkerPoolsSettings;
    }

    /** Returns the builder for the settings used for calls to getDefaultServiceAccount. */
    public UnaryCallSettings.Builder<GetDefaultServiceAccountRequest, DefaultServiceAccount>
        getDefaultServiceAccountSettings() {
      return getDefaultServiceAccountSettings;
    }

    @Override
    public CloudBuildStubSettings build() throws IOException {
      return new CloudBuildStubSettings(this);
    }
  }
}

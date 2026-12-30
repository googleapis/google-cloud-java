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

package com.google.cloud.dataform.v1beta1.stub;

import static com.google.cloud.dataform.v1beta1.DataformClient.FetchRepositoryHistoryPagedResponse;
import static com.google.cloud.dataform.v1beta1.DataformClient.FetchWorkspaceBranchesPagedResponse;
import static com.google.cloud.dataform.v1beta1.DataformClient.FetchWorkspaceHistoryPagedResponse;
import static com.google.cloud.dataform.v1beta1.DataformClient.ListCompilationResultsPagedResponse;
import static com.google.cloud.dataform.v1beta1.DataformClient.ListLocationsPagedResponse;
import static com.google.cloud.dataform.v1beta1.DataformClient.ListReleaseConfigsPagedResponse;
import static com.google.cloud.dataform.v1beta1.DataformClient.ListRepositoriesPagedResponse;
import static com.google.cloud.dataform.v1beta1.DataformClient.ListWorkflowConfigsPagedResponse;
import static com.google.cloud.dataform.v1beta1.DataformClient.ListWorkflowInvocationsPagedResponse;
import static com.google.cloud.dataform.v1beta1.DataformClient.ListWorkspacesPagedResponse;
import static com.google.cloud.dataform.v1beta1.DataformClient.QueryCompilationResultActionsPagedResponse;
import static com.google.cloud.dataform.v1beta1.DataformClient.QueryDirectoryContentsPagedResponse;
import static com.google.cloud.dataform.v1beta1.DataformClient.QueryFolderContentsPagedResponse;
import static com.google.cloud.dataform.v1beta1.DataformClient.QueryRepositoryDirectoryContentsPagedResponse;
import static com.google.cloud.dataform.v1beta1.DataformClient.QueryTeamFolderContentsPagedResponse;
import static com.google.cloud.dataform.v1beta1.DataformClient.QueryUserRootContentsPagedResponse;
import static com.google.cloud.dataform.v1beta1.DataformClient.QueryWorkflowInvocationActionsPagedResponse;
import static com.google.cloud.dataform.v1beta1.DataformClient.SearchFilesPagedResponse;
import static com.google.cloud.dataform.v1beta1.DataformClient.SearchTeamFoldersPagedResponse;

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
import com.google.cloud.dataform.v1beta1.BranchMetadata;
import com.google.cloud.dataform.v1beta1.CancelWorkflowInvocationRequest;
import com.google.cloud.dataform.v1beta1.CancelWorkflowInvocationResponse;
import com.google.cloud.dataform.v1beta1.CheckoutWorkspaceBranchRequest;
import com.google.cloud.dataform.v1beta1.CommitLogEntry;
import com.google.cloud.dataform.v1beta1.CommitRepositoryChangesRequest;
import com.google.cloud.dataform.v1beta1.CommitRepositoryChangesResponse;
import com.google.cloud.dataform.v1beta1.CommitWorkspaceChangesRequest;
import com.google.cloud.dataform.v1beta1.CommitWorkspaceChangesResponse;
import com.google.cloud.dataform.v1beta1.CompilationResult;
import com.google.cloud.dataform.v1beta1.CompilationResultAction;
import com.google.cloud.dataform.v1beta1.ComputeRepositoryAccessTokenStatusRequest;
import com.google.cloud.dataform.v1beta1.ComputeRepositoryAccessTokenStatusResponse;
import com.google.cloud.dataform.v1beta1.Config;
import com.google.cloud.dataform.v1beta1.CreateCompilationResultMetadata;
import com.google.cloud.dataform.v1beta1.CreateCompilationResultRequest;
import com.google.cloud.dataform.v1beta1.CreateFolderRequest;
import com.google.cloud.dataform.v1beta1.CreateReleaseConfigRequest;
import com.google.cloud.dataform.v1beta1.CreateRepositoryRequest;
import com.google.cloud.dataform.v1beta1.CreateTeamFolderRequest;
import com.google.cloud.dataform.v1beta1.CreateWorkflowConfigRequest;
import com.google.cloud.dataform.v1beta1.CreateWorkflowInvocationRequest;
import com.google.cloud.dataform.v1beta1.CreateWorkspaceMetadata;
import com.google.cloud.dataform.v1beta1.CreateWorkspaceRequest;
import com.google.cloud.dataform.v1beta1.DeleteBranchRequest;
import com.google.cloud.dataform.v1beta1.DeleteBranchResponse;
import com.google.cloud.dataform.v1beta1.DeleteFolderRequest;
import com.google.cloud.dataform.v1beta1.DeleteFolderTreeMetadata;
import com.google.cloud.dataform.v1beta1.DeleteFolderTreeRequest;
import com.google.cloud.dataform.v1beta1.DeleteReleaseConfigRequest;
import com.google.cloud.dataform.v1beta1.DeleteRepositoryLongRunningMetadata;
import com.google.cloud.dataform.v1beta1.DeleteRepositoryLongRunningRequest;
import com.google.cloud.dataform.v1beta1.DeleteRepositoryLongRunningResponse;
import com.google.cloud.dataform.v1beta1.DeleteRepositoryRequest;
import com.google.cloud.dataform.v1beta1.DeleteTeamFolderRequest;
import com.google.cloud.dataform.v1beta1.DeleteTeamFolderTreeRequest;
import com.google.cloud.dataform.v1beta1.DeleteWorkflowConfigRequest;
import com.google.cloud.dataform.v1beta1.DeleteWorkflowInvocationRequest;
import com.google.cloud.dataform.v1beta1.DeleteWorkspaceRequest;
import com.google.cloud.dataform.v1beta1.DirectoryEntry;
import com.google.cloud.dataform.v1beta1.FetchCurrentWorkspaceBranchRequest;
import com.google.cloud.dataform.v1beta1.FetchCurrentWorkspaceBranchResponse;
import com.google.cloud.dataform.v1beta1.FetchFileDiffRequest;
import com.google.cloud.dataform.v1beta1.FetchFileDiffResponse;
import com.google.cloud.dataform.v1beta1.FetchFileGitStatusesRequest;
import com.google.cloud.dataform.v1beta1.FetchFileGitStatusesResponse;
import com.google.cloud.dataform.v1beta1.FetchGitAheadBehindRequest;
import com.google.cloud.dataform.v1beta1.FetchGitAheadBehindResponse;
import com.google.cloud.dataform.v1beta1.FetchRemoteBranchesRequest;
import com.google.cloud.dataform.v1beta1.FetchRemoteBranchesResponse;
import com.google.cloud.dataform.v1beta1.FetchRepositoryHistoryRequest;
import com.google.cloud.dataform.v1beta1.FetchRepositoryHistoryResponse;
import com.google.cloud.dataform.v1beta1.FetchWorkspaceBranchesRequest;
import com.google.cloud.dataform.v1beta1.FetchWorkspaceBranchesResponse;
import com.google.cloud.dataform.v1beta1.FetchWorkspaceHistoryRequest;
import com.google.cloud.dataform.v1beta1.FetchWorkspaceHistoryResponse;
import com.google.cloud.dataform.v1beta1.Folder;
import com.google.cloud.dataform.v1beta1.GetCompilationResultRequest;
import com.google.cloud.dataform.v1beta1.GetConfigRequest;
import com.google.cloud.dataform.v1beta1.GetFolderRequest;
import com.google.cloud.dataform.v1beta1.GetReleaseConfigRequest;
import com.google.cloud.dataform.v1beta1.GetRepositoryRequest;
import com.google.cloud.dataform.v1beta1.GetTeamFolderRequest;
import com.google.cloud.dataform.v1beta1.GetWorkflowConfigRequest;
import com.google.cloud.dataform.v1beta1.GetWorkflowInvocationRequest;
import com.google.cloud.dataform.v1beta1.GetWorkspaceRequest;
import com.google.cloud.dataform.v1beta1.InstallNpmPackagesRequest;
import com.google.cloud.dataform.v1beta1.InstallNpmPackagesResponse;
import com.google.cloud.dataform.v1beta1.ListCompilationResultsRequest;
import com.google.cloud.dataform.v1beta1.ListCompilationResultsResponse;
import com.google.cloud.dataform.v1beta1.ListReleaseConfigsRequest;
import com.google.cloud.dataform.v1beta1.ListReleaseConfigsResponse;
import com.google.cloud.dataform.v1beta1.ListRepositoriesRequest;
import com.google.cloud.dataform.v1beta1.ListRepositoriesResponse;
import com.google.cloud.dataform.v1beta1.ListWorkflowConfigsRequest;
import com.google.cloud.dataform.v1beta1.ListWorkflowConfigsResponse;
import com.google.cloud.dataform.v1beta1.ListWorkflowInvocationsRequest;
import com.google.cloud.dataform.v1beta1.ListWorkflowInvocationsResponse;
import com.google.cloud.dataform.v1beta1.ListWorkspacesRequest;
import com.google.cloud.dataform.v1beta1.ListWorkspacesResponse;
import com.google.cloud.dataform.v1beta1.MakeDirectoryRequest;
import com.google.cloud.dataform.v1beta1.MakeDirectoryResponse;
import com.google.cloud.dataform.v1beta1.MoveDirectoryRequest;
import com.google.cloud.dataform.v1beta1.MoveDirectoryResponse;
import com.google.cloud.dataform.v1beta1.MoveFileRequest;
import com.google.cloud.dataform.v1beta1.MoveFileResponse;
import com.google.cloud.dataform.v1beta1.MoveFolderMetadata;
import com.google.cloud.dataform.v1beta1.MoveFolderRequest;
import com.google.cloud.dataform.v1beta1.MoveRepositoryMetadata;
import com.google.cloud.dataform.v1beta1.MoveRepositoryRequest;
import com.google.cloud.dataform.v1beta1.PullGitCommitsRequest;
import com.google.cloud.dataform.v1beta1.PullGitCommitsResponse;
import com.google.cloud.dataform.v1beta1.PushGitCommitsRequest;
import com.google.cloud.dataform.v1beta1.PushGitCommitsResponse;
import com.google.cloud.dataform.v1beta1.QueryCompilationResultActionsRequest;
import com.google.cloud.dataform.v1beta1.QueryCompilationResultActionsResponse;
import com.google.cloud.dataform.v1beta1.QueryDirectoryContentsRequest;
import com.google.cloud.dataform.v1beta1.QueryDirectoryContentsResponse;
import com.google.cloud.dataform.v1beta1.QueryFolderContentsRequest;
import com.google.cloud.dataform.v1beta1.QueryFolderContentsResponse;
import com.google.cloud.dataform.v1beta1.QueryRepositoryDirectoryContentsRequest;
import com.google.cloud.dataform.v1beta1.QueryRepositoryDirectoryContentsResponse;
import com.google.cloud.dataform.v1beta1.QueryTeamFolderContentsRequest;
import com.google.cloud.dataform.v1beta1.QueryTeamFolderContentsResponse;
import com.google.cloud.dataform.v1beta1.QueryUserRootContentsRequest;
import com.google.cloud.dataform.v1beta1.QueryUserRootContentsResponse;
import com.google.cloud.dataform.v1beta1.QueryWorkflowInvocationActionsRequest;
import com.google.cloud.dataform.v1beta1.QueryWorkflowInvocationActionsResponse;
import com.google.cloud.dataform.v1beta1.ReadFileRequest;
import com.google.cloud.dataform.v1beta1.ReadFileResponse;
import com.google.cloud.dataform.v1beta1.ReadRepositoryFileRequest;
import com.google.cloud.dataform.v1beta1.ReadRepositoryFileResponse;
import com.google.cloud.dataform.v1beta1.ReleaseConfig;
import com.google.cloud.dataform.v1beta1.RemoveDirectoryRequest;
import com.google.cloud.dataform.v1beta1.RemoveDirectoryResponse;
import com.google.cloud.dataform.v1beta1.RemoveFileRequest;
import com.google.cloud.dataform.v1beta1.RemoveFileResponse;
import com.google.cloud.dataform.v1beta1.Repository;
import com.google.cloud.dataform.v1beta1.ResetWorkspaceChangesRequest;
import com.google.cloud.dataform.v1beta1.ResetWorkspaceChangesResponse;
import com.google.cloud.dataform.v1beta1.SearchFilesRequest;
import com.google.cloud.dataform.v1beta1.SearchFilesResponse;
import com.google.cloud.dataform.v1beta1.SearchResult;
import com.google.cloud.dataform.v1beta1.SearchTeamFoldersRequest;
import com.google.cloud.dataform.v1beta1.SearchTeamFoldersResponse;
import com.google.cloud.dataform.v1beta1.SyncWorkspaceRefsRequest;
import com.google.cloud.dataform.v1beta1.SyncWorkspaceRefsResponse;
import com.google.cloud.dataform.v1beta1.TeamFolder;
import com.google.cloud.dataform.v1beta1.UpdateConfigRequest;
import com.google.cloud.dataform.v1beta1.UpdateFolderRequest;
import com.google.cloud.dataform.v1beta1.UpdateReleaseConfigRequest;
import com.google.cloud.dataform.v1beta1.UpdateRepositoryRequest;
import com.google.cloud.dataform.v1beta1.UpdateTeamFolderRequest;
import com.google.cloud.dataform.v1beta1.UpdateWorkflowConfigRequest;
import com.google.cloud.dataform.v1beta1.WorkflowConfig;
import com.google.cloud.dataform.v1beta1.WorkflowInvocation;
import com.google.cloud.dataform.v1beta1.WorkflowInvocationAction;
import com.google.cloud.dataform.v1beta1.Workspace;
import com.google.cloud.dataform.v1beta1.WriteFileRequest;
import com.google.cloud.dataform.v1beta1.WriteFileResponse;
import com.google.cloud.location.GetLocationRequest;
import com.google.cloud.location.ListLocationsRequest;
import com.google.cloud.location.ListLocationsResponse;
import com.google.cloud.location.Location;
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
 * Settings class to configure an instance of {@link DataformStub}.
 *
 * <p>The default instance has everything set to sensible defaults:
 *
 * <ul>
 *   <li>The default service address (dataform.googleapis.com) and default port (443) are used.
 *   <li>Credentials are acquired automatically through Application Default Credentials.
 *   <li>Retries are configured for idempotent methods but not for non-idempotent methods.
 * </ul>
 *
 * <p>The builder of this class is recursive, so contained classes are themselves builders. When
 * build() is called, the tree of builders is called to create the complete settings object.
 *
 * <p>For example, to set the <a
 * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.retrying.RetrySettings">RetrySettings</a>
 * of getTeamFolder:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * DataformStubSettings.Builder dataformSettingsBuilder = DataformStubSettings.newBuilder();
 * dataformSettingsBuilder
 *     .getTeamFolderSettings()
 *     .setRetrySettings(
 *         dataformSettingsBuilder
 *             .getTeamFolderSettings()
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
 * DataformStubSettings dataformSettings = dataformSettingsBuilder.build();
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
 * deleteTeamFolderTree:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * DataformStubSettings.Builder dataformSettingsBuilder = DataformStubSettings.newBuilder();
 * TimedRetryAlgorithm timedRetryAlgorithm =
 *     OperationalTimedPollAlgorithm.create(
 *         RetrySettings.newBuilder()
 *             .setInitialRetryDelayDuration(Duration.ofMillis(500))
 *             .setRetryDelayMultiplier(1.5)
 *             .setMaxRetryDelayDuration(Duration.ofMillis(5000))
 *             .setTotalTimeoutDuration(Duration.ofHours(24))
 *             .build());
 * dataformSettingsBuilder
 *     .createClusterOperationSettings()
 *     .setPollingAlgorithm(timedRetryAlgorithm)
 *     .build();
 * }</pre>
 */
@NullMarked
@BetaApi
@Generated("by gapic-generator-java")
@SuppressWarnings("CanonicalDuration")
public class DataformStubSettings extends StubSettings<DataformStubSettings> {
  /** The default scopes of the service. */
  private static final ImmutableList<String> DEFAULT_SERVICE_SCOPES =
      ImmutableList.<String>builder()
          .add("https://www.googleapis.com/auth/bigquery")
          .add("https://www.googleapis.com/auth/cloud-platform")
          .build();

  private final UnaryCallSettings<GetTeamFolderRequest, TeamFolder> getTeamFolderSettings;
  private final UnaryCallSettings<CreateTeamFolderRequest, TeamFolder> createTeamFolderSettings;
  private final UnaryCallSettings<UpdateTeamFolderRequest, TeamFolder> updateTeamFolderSettings;
  private final UnaryCallSettings<DeleteTeamFolderRequest, Empty> deleteTeamFolderSettings;
  private final UnaryCallSettings<DeleteTeamFolderTreeRequest, Operation>
      deleteTeamFolderTreeSettings;
  private final OperationCallSettings<DeleteTeamFolderTreeRequest, Empty, DeleteFolderTreeMetadata>
      deleteTeamFolderTreeOperationSettings;
  private final PagedCallSettings<
          QueryTeamFolderContentsRequest,
          QueryTeamFolderContentsResponse,
          QueryTeamFolderContentsPagedResponse>
      queryTeamFolderContentsSettings;
  private final PagedCallSettings<
          SearchTeamFoldersRequest, SearchTeamFoldersResponse, SearchTeamFoldersPagedResponse>
      searchTeamFoldersSettings;
  private final UnaryCallSettings<GetFolderRequest, Folder> getFolderSettings;
  private final UnaryCallSettings<CreateFolderRequest, Folder> createFolderSettings;
  private final UnaryCallSettings<UpdateFolderRequest, Folder> updateFolderSettings;
  private final UnaryCallSettings<DeleteFolderRequest, Empty> deleteFolderSettings;
  private final UnaryCallSettings<DeleteFolderTreeRequest, Operation> deleteFolderTreeSettings;
  private final OperationCallSettings<DeleteFolderTreeRequest, Empty, DeleteFolderTreeMetadata>
      deleteFolderTreeOperationSettings;
  private final PagedCallSettings<
          QueryFolderContentsRequest, QueryFolderContentsResponse, QueryFolderContentsPagedResponse>
      queryFolderContentsSettings;
  private final PagedCallSettings<
          QueryUserRootContentsRequest,
          QueryUserRootContentsResponse,
          QueryUserRootContentsPagedResponse>
      queryUserRootContentsSettings;
  private final UnaryCallSettings<MoveFolderRequest, Operation> moveFolderSettings;
  private final OperationCallSettings<MoveFolderRequest, Empty, MoveFolderMetadata>
      moveFolderOperationSettings;
  private final PagedCallSettings<
          ListRepositoriesRequest, ListRepositoriesResponse, ListRepositoriesPagedResponse>
      listRepositoriesSettings;
  private final UnaryCallSettings<GetRepositoryRequest, Repository> getRepositorySettings;
  private final UnaryCallSettings<CreateRepositoryRequest, Repository> createRepositorySettings;
  private final UnaryCallSettings<UpdateRepositoryRequest, Repository> updateRepositorySettings;
  private final UnaryCallSettings<DeleteRepositoryRequest, Empty> deleteRepositorySettings;
  private final UnaryCallSettings<DeleteRepositoryLongRunningRequest, Operation>
      deleteRepositoryLongRunningSettings;
  private final OperationCallSettings<
          DeleteRepositoryLongRunningRequest,
          DeleteRepositoryLongRunningResponse,
          DeleteRepositoryLongRunningMetadata>
      deleteRepositoryLongRunningOperationSettings;
  private final UnaryCallSettings<MoveRepositoryRequest, Operation> moveRepositorySettings;
  private final OperationCallSettings<MoveRepositoryRequest, Empty, MoveRepositoryMetadata>
      moveRepositoryOperationSettings;
  private final UnaryCallSettings<CommitRepositoryChangesRequest, CommitRepositoryChangesResponse>
      commitRepositoryChangesSettings;
  private final UnaryCallSettings<ReadRepositoryFileRequest, ReadRepositoryFileResponse>
      readRepositoryFileSettings;
  private final PagedCallSettings<
          QueryRepositoryDirectoryContentsRequest,
          QueryRepositoryDirectoryContentsResponse,
          QueryRepositoryDirectoryContentsPagedResponse>
      queryRepositoryDirectoryContentsSettings;
  private final PagedCallSettings<
          FetchRepositoryHistoryRequest,
          FetchRepositoryHistoryResponse,
          FetchRepositoryHistoryPagedResponse>
      fetchRepositoryHistorySettings;
  private final UnaryCallSettings<
          ComputeRepositoryAccessTokenStatusRequest, ComputeRepositoryAccessTokenStatusResponse>
      computeRepositoryAccessTokenStatusSettings;
  private final UnaryCallSettings<FetchRemoteBranchesRequest, FetchRemoteBranchesResponse>
      fetchRemoteBranchesSettings;
  private final PagedCallSettings<
          ListWorkspacesRequest, ListWorkspacesResponse, ListWorkspacesPagedResponse>
      listWorkspacesSettings;
  private final UnaryCallSettings<GetWorkspaceRequest, Workspace> getWorkspaceSettings;
  private final UnaryCallSettings<CreateWorkspaceRequest, Workspace> createWorkspaceSettings;
  private final UnaryCallSettings<CreateWorkspaceRequest, Operation>
      createWorkspaceLongRunningSettings;
  private final OperationCallSettings<CreateWorkspaceRequest, Workspace, CreateWorkspaceMetadata>
      createWorkspaceLongRunningOperationSettings;
  private final UnaryCallSettings<DeleteWorkspaceRequest, Empty> deleteWorkspaceSettings;
  private final UnaryCallSettings<InstallNpmPackagesRequest, InstallNpmPackagesResponse>
      installNpmPackagesSettings;
  private final UnaryCallSettings<PullGitCommitsRequest, PullGitCommitsResponse>
      pullGitCommitsSettings;
  private final UnaryCallSettings<SyncWorkspaceRefsRequest, SyncWorkspaceRefsResponse>
      syncWorkspaceRefsSettings;
  private final PagedCallSettings<
          FetchWorkspaceBranchesRequest,
          FetchWorkspaceBranchesResponse,
          FetchWorkspaceBranchesPagedResponse>
      fetchWorkspaceBranchesSettings;
  private final UnaryCallSettings<DeleteBranchRequest, DeleteBranchResponse> deleteBranchSettings;
  private final UnaryCallSettings<CheckoutWorkspaceBranchRequest, Empty>
      checkoutWorkspaceBranchSettings;
  private final UnaryCallSettings<
          FetchCurrentWorkspaceBranchRequest, FetchCurrentWorkspaceBranchResponse>
      fetchCurrentWorkspaceBranchSettings;
  private final UnaryCallSettings<PushGitCommitsRequest, PushGitCommitsResponse>
      pushGitCommitsSettings;
  private final UnaryCallSettings<FetchFileGitStatusesRequest, FetchFileGitStatusesResponse>
      fetchFileGitStatusesSettings;
  private final UnaryCallSettings<FetchGitAheadBehindRequest, FetchGitAheadBehindResponse>
      fetchGitAheadBehindSettings;
  private final PagedCallSettings<
          FetchWorkspaceHistoryRequest,
          FetchWorkspaceHistoryResponse,
          FetchWorkspaceHistoryPagedResponse>
      fetchWorkspaceHistorySettings;
  private final UnaryCallSettings<CommitWorkspaceChangesRequest, CommitWorkspaceChangesResponse>
      commitWorkspaceChangesSettings;
  private final UnaryCallSettings<ResetWorkspaceChangesRequest, ResetWorkspaceChangesResponse>
      resetWorkspaceChangesSettings;
  private final UnaryCallSettings<FetchFileDiffRequest, FetchFileDiffResponse>
      fetchFileDiffSettings;
  private final PagedCallSettings<
          QueryDirectoryContentsRequest,
          QueryDirectoryContentsResponse,
          QueryDirectoryContentsPagedResponse>
      queryDirectoryContentsSettings;
  private final PagedCallSettings<SearchFilesRequest, SearchFilesResponse, SearchFilesPagedResponse>
      searchFilesSettings;
  private final UnaryCallSettings<MakeDirectoryRequest, MakeDirectoryResponse>
      makeDirectorySettings;
  private final UnaryCallSettings<RemoveDirectoryRequest, RemoveDirectoryResponse>
      removeDirectorySettings;
  private final UnaryCallSettings<MoveDirectoryRequest, MoveDirectoryResponse>
      moveDirectorySettings;
  private final UnaryCallSettings<ReadFileRequest, ReadFileResponse> readFileSettings;
  private final UnaryCallSettings<RemoveFileRequest, RemoveFileResponse> removeFileSettings;
  private final UnaryCallSettings<MoveFileRequest, MoveFileResponse> moveFileSettings;
  private final UnaryCallSettings<WriteFileRequest, WriteFileResponse> writeFileSettings;
  private final PagedCallSettings<
          ListReleaseConfigsRequest, ListReleaseConfigsResponse, ListReleaseConfigsPagedResponse>
      listReleaseConfigsSettings;
  private final UnaryCallSettings<GetReleaseConfigRequest, ReleaseConfig> getReleaseConfigSettings;
  private final UnaryCallSettings<CreateReleaseConfigRequest, ReleaseConfig>
      createReleaseConfigSettings;
  private final UnaryCallSettings<UpdateReleaseConfigRequest, ReleaseConfig>
      updateReleaseConfigSettings;
  private final UnaryCallSettings<DeleteReleaseConfigRequest, Empty> deleteReleaseConfigSettings;
  private final PagedCallSettings<
          ListCompilationResultsRequest,
          ListCompilationResultsResponse,
          ListCompilationResultsPagedResponse>
      listCompilationResultsSettings;
  private final UnaryCallSettings<GetCompilationResultRequest, CompilationResult>
      getCompilationResultSettings;
  private final UnaryCallSettings<CreateCompilationResultRequest, CompilationResult>
      createCompilationResultSettings;
  private final UnaryCallSettings<CreateCompilationResultRequest, Operation>
      createCompilationResultLongRunningSettings;
  private final OperationCallSettings<
          CreateCompilationResultRequest, CompilationResult, CreateCompilationResultMetadata>
      createCompilationResultLongRunningOperationSettings;
  private final PagedCallSettings<
          QueryCompilationResultActionsRequest,
          QueryCompilationResultActionsResponse,
          QueryCompilationResultActionsPagedResponse>
      queryCompilationResultActionsSettings;
  private final PagedCallSettings<
          ListWorkflowConfigsRequest, ListWorkflowConfigsResponse, ListWorkflowConfigsPagedResponse>
      listWorkflowConfigsSettings;
  private final UnaryCallSettings<GetWorkflowConfigRequest, WorkflowConfig>
      getWorkflowConfigSettings;
  private final UnaryCallSettings<CreateWorkflowConfigRequest, WorkflowConfig>
      createWorkflowConfigSettings;
  private final UnaryCallSettings<UpdateWorkflowConfigRequest, WorkflowConfig>
      updateWorkflowConfigSettings;
  private final UnaryCallSettings<DeleteWorkflowConfigRequest, Empty> deleteWorkflowConfigSettings;
  private final PagedCallSettings<
          ListWorkflowInvocationsRequest,
          ListWorkflowInvocationsResponse,
          ListWorkflowInvocationsPagedResponse>
      listWorkflowInvocationsSettings;
  private final UnaryCallSettings<GetWorkflowInvocationRequest, WorkflowInvocation>
      getWorkflowInvocationSettings;
  private final UnaryCallSettings<CreateWorkflowInvocationRequest, WorkflowInvocation>
      createWorkflowInvocationSettings;
  private final UnaryCallSettings<DeleteWorkflowInvocationRequest, Empty>
      deleteWorkflowInvocationSettings;
  private final UnaryCallSettings<CancelWorkflowInvocationRequest, CancelWorkflowInvocationResponse>
      cancelWorkflowInvocationSettings;
  private final PagedCallSettings<
          QueryWorkflowInvocationActionsRequest,
          QueryWorkflowInvocationActionsResponse,
          QueryWorkflowInvocationActionsPagedResponse>
      queryWorkflowInvocationActionsSettings;
  private final UnaryCallSettings<GetConfigRequest, Config> getConfigSettings;
  private final UnaryCallSettings<UpdateConfigRequest, Config> updateConfigSettings;
  private final UnaryCallSettings<GetIamPolicyRequest, Policy> getIamPolicySettings;
  private final UnaryCallSettings<SetIamPolicyRequest, Policy> setIamPolicySettings;
  private final UnaryCallSettings<TestIamPermissionsRequest, TestIamPermissionsResponse>
      testIamPermissionsSettings;
  private final PagedCallSettings<
          ListLocationsRequest, ListLocationsResponse, ListLocationsPagedResponse>
      listLocationsSettings;
  private final UnaryCallSettings<GetLocationRequest, Location> getLocationSettings;

  private static final PagedListDescriptor<
          QueryTeamFolderContentsRequest,
          QueryTeamFolderContentsResponse,
          QueryTeamFolderContentsResponse.TeamFolderContentsEntry>
      QUERY_TEAM_FOLDER_CONTENTS_PAGE_STR_DESC =
          new PagedListDescriptor<
              QueryTeamFolderContentsRequest,
              QueryTeamFolderContentsResponse,
              QueryTeamFolderContentsResponse.TeamFolderContentsEntry>() {
            @Override
            public String emptyToken() {
              return "";
            }

            @Override
            public QueryTeamFolderContentsRequest injectToken(
                QueryTeamFolderContentsRequest payload, String token) {
              return QueryTeamFolderContentsRequest.newBuilder(payload).setPageToken(token).build();
            }

            @Override
            public QueryTeamFolderContentsRequest injectPageSize(
                QueryTeamFolderContentsRequest payload, int pageSize) {
              return QueryTeamFolderContentsRequest.newBuilder(payload)
                  .setPageSize(pageSize)
                  .build();
            }

            @Override
            public Integer extractPageSize(QueryTeamFolderContentsRequest payload) {
              return payload.getPageSize();
            }

            @Override
            public String extractNextToken(QueryTeamFolderContentsResponse payload) {
              return payload.getNextPageToken();
            }

            @Override
            public Iterable<QueryTeamFolderContentsResponse.TeamFolderContentsEntry>
                extractResources(QueryTeamFolderContentsResponse payload) {
              return payload.getEntriesList();
            }
          };

  private static final PagedListDescriptor<
          SearchTeamFoldersRequest,
          SearchTeamFoldersResponse,
          SearchTeamFoldersResponse.TeamFolderSearchResult>
      SEARCH_TEAM_FOLDERS_PAGE_STR_DESC =
          new PagedListDescriptor<
              SearchTeamFoldersRequest,
              SearchTeamFoldersResponse,
              SearchTeamFoldersResponse.TeamFolderSearchResult>() {
            @Override
            public String emptyToken() {
              return "";
            }

            @Override
            public SearchTeamFoldersRequest injectToken(
                SearchTeamFoldersRequest payload, String token) {
              return SearchTeamFoldersRequest.newBuilder(payload).setPageToken(token).build();
            }

            @Override
            public SearchTeamFoldersRequest injectPageSize(
                SearchTeamFoldersRequest payload, int pageSize) {
              return SearchTeamFoldersRequest.newBuilder(payload).setPageSize(pageSize).build();
            }

            @Override
            public Integer extractPageSize(SearchTeamFoldersRequest payload) {
              return payload.getPageSize();
            }

            @Override
            public String extractNextToken(SearchTeamFoldersResponse payload) {
              return payload.getNextPageToken();
            }

            @Override
            public Iterable<SearchTeamFoldersResponse.TeamFolderSearchResult> extractResources(
                SearchTeamFoldersResponse payload) {
              return payload.getResultsList();
            }
          };

  private static final PagedListDescriptor<
          QueryFolderContentsRequest,
          QueryFolderContentsResponse,
          QueryFolderContentsResponse.FolderContentsEntry>
      QUERY_FOLDER_CONTENTS_PAGE_STR_DESC =
          new PagedListDescriptor<
              QueryFolderContentsRequest,
              QueryFolderContentsResponse,
              QueryFolderContentsResponse.FolderContentsEntry>() {
            @Override
            public String emptyToken() {
              return "";
            }

            @Override
            public QueryFolderContentsRequest injectToken(
                QueryFolderContentsRequest payload, String token) {
              return QueryFolderContentsRequest.newBuilder(payload).setPageToken(token).build();
            }

            @Override
            public QueryFolderContentsRequest injectPageSize(
                QueryFolderContentsRequest payload, int pageSize) {
              return QueryFolderContentsRequest.newBuilder(payload).setPageSize(pageSize).build();
            }

            @Override
            public Integer extractPageSize(QueryFolderContentsRequest payload) {
              return payload.getPageSize();
            }

            @Override
            public String extractNextToken(QueryFolderContentsResponse payload) {
              return payload.getNextPageToken();
            }

            @Override
            public Iterable<QueryFolderContentsResponse.FolderContentsEntry> extractResources(
                QueryFolderContentsResponse payload) {
              return payload.getEntriesList();
            }
          };

  private static final PagedListDescriptor<
          QueryUserRootContentsRequest,
          QueryUserRootContentsResponse,
          QueryUserRootContentsResponse.RootContentsEntry>
      QUERY_USER_ROOT_CONTENTS_PAGE_STR_DESC =
          new PagedListDescriptor<
              QueryUserRootContentsRequest,
              QueryUserRootContentsResponse,
              QueryUserRootContentsResponse.RootContentsEntry>() {
            @Override
            public String emptyToken() {
              return "";
            }

            @Override
            public QueryUserRootContentsRequest injectToken(
                QueryUserRootContentsRequest payload, String token) {
              return QueryUserRootContentsRequest.newBuilder(payload).setPageToken(token).build();
            }

            @Override
            public QueryUserRootContentsRequest injectPageSize(
                QueryUserRootContentsRequest payload, int pageSize) {
              return QueryUserRootContentsRequest.newBuilder(payload).setPageSize(pageSize).build();
            }

            @Override
            public Integer extractPageSize(QueryUserRootContentsRequest payload) {
              return payload.getPageSize();
            }

            @Override
            public String extractNextToken(QueryUserRootContentsResponse payload) {
              return payload.getNextPageToken();
            }

            @Override
            public Iterable<QueryUserRootContentsResponse.RootContentsEntry> extractResources(
                QueryUserRootContentsResponse payload) {
              return payload.getEntriesList();
            }
          };

  private static final PagedListDescriptor<
          ListRepositoriesRequest, ListRepositoriesResponse, Repository>
      LIST_REPOSITORIES_PAGE_STR_DESC =
          new PagedListDescriptor<ListRepositoriesRequest, ListRepositoriesResponse, Repository>() {
            @Override
            public String emptyToken() {
              return "";
            }

            @Override
            public ListRepositoriesRequest injectToken(
                ListRepositoriesRequest payload, String token) {
              return ListRepositoriesRequest.newBuilder(payload).setPageToken(token).build();
            }

            @Override
            public ListRepositoriesRequest injectPageSize(
                ListRepositoriesRequest payload, int pageSize) {
              return ListRepositoriesRequest.newBuilder(payload).setPageSize(pageSize).build();
            }

            @Override
            public Integer extractPageSize(ListRepositoriesRequest payload) {
              return payload.getPageSize();
            }

            @Override
            public String extractNextToken(ListRepositoriesResponse payload) {
              return payload.getNextPageToken();
            }

            @Override
            public Iterable<Repository> extractResources(ListRepositoriesResponse payload) {
              return payload.getRepositoriesList();
            }
          };

  private static final PagedListDescriptor<
          QueryRepositoryDirectoryContentsRequest,
          QueryRepositoryDirectoryContentsResponse,
          DirectoryEntry>
      QUERY_REPOSITORY_DIRECTORY_CONTENTS_PAGE_STR_DESC =
          new PagedListDescriptor<
              QueryRepositoryDirectoryContentsRequest,
              QueryRepositoryDirectoryContentsResponse,
              DirectoryEntry>() {
            @Override
            public String emptyToken() {
              return "";
            }

            @Override
            public QueryRepositoryDirectoryContentsRequest injectToken(
                QueryRepositoryDirectoryContentsRequest payload, String token) {
              return QueryRepositoryDirectoryContentsRequest.newBuilder(payload)
                  .setPageToken(token)
                  .build();
            }

            @Override
            public QueryRepositoryDirectoryContentsRequest injectPageSize(
                QueryRepositoryDirectoryContentsRequest payload, int pageSize) {
              return QueryRepositoryDirectoryContentsRequest.newBuilder(payload)
                  .setPageSize(pageSize)
                  .build();
            }

            @Override
            public Integer extractPageSize(QueryRepositoryDirectoryContentsRequest payload) {
              return payload.getPageSize();
            }

            @Override
            public String extractNextToken(QueryRepositoryDirectoryContentsResponse payload) {
              return payload.getNextPageToken();
            }

            @Override
            public Iterable<DirectoryEntry> extractResources(
                QueryRepositoryDirectoryContentsResponse payload) {
              return payload.getDirectoryEntriesList();
            }
          };

  private static final PagedListDescriptor<
          FetchRepositoryHistoryRequest, FetchRepositoryHistoryResponse, CommitLogEntry>
      FETCH_REPOSITORY_HISTORY_PAGE_STR_DESC =
          new PagedListDescriptor<
              FetchRepositoryHistoryRequest, FetchRepositoryHistoryResponse, CommitLogEntry>() {
            @Override
            public String emptyToken() {
              return "";
            }

            @Override
            public FetchRepositoryHistoryRequest injectToken(
                FetchRepositoryHistoryRequest payload, String token) {
              return FetchRepositoryHistoryRequest.newBuilder(payload).setPageToken(token).build();
            }

            @Override
            public FetchRepositoryHistoryRequest injectPageSize(
                FetchRepositoryHistoryRequest payload, int pageSize) {
              return FetchRepositoryHistoryRequest.newBuilder(payload)
                  .setPageSize(pageSize)
                  .build();
            }

            @Override
            public Integer extractPageSize(FetchRepositoryHistoryRequest payload) {
              return payload.getPageSize();
            }

            @Override
            public String extractNextToken(FetchRepositoryHistoryResponse payload) {
              return payload.getNextPageToken();
            }

            @Override
            public Iterable<CommitLogEntry> extractResources(
                FetchRepositoryHistoryResponse payload) {
              return payload.getCommitsList();
            }
          };

  private static final PagedListDescriptor<ListWorkspacesRequest, ListWorkspacesResponse, Workspace>
      LIST_WORKSPACES_PAGE_STR_DESC =
          new PagedListDescriptor<ListWorkspacesRequest, ListWorkspacesResponse, Workspace>() {
            @Override
            public String emptyToken() {
              return "";
            }

            @Override
            public ListWorkspacesRequest injectToken(ListWorkspacesRequest payload, String token) {
              return ListWorkspacesRequest.newBuilder(payload).setPageToken(token).build();
            }

            @Override
            public ListWorkspacesRequest injectPageSize(
                ListWorkspacesRequest payload, int pageSize) {
              return ListWorkspacesRequest.newBuilder(payload).setPageSize(pageSize).build();
            }

            @Override
            public Integer extractPageSize(ListWorkspacesRequest payload) {
              return payload.getPageSize();
            }

            @Override
            public String extractNextToken(ListWorkspacesResponse payload) {
              return payload.getNextPageToken();
            }

            @Override
            public Iterable<Workspace> extractResources(ListWorkspacesResponse payload) {
              return payload.getWorkspacesList();
            }
          };

  private static final PagedListDescriptor<
          FetchWorkspaceBranchesRequest, FetchWorkspaceBranchesResponse, BranchMetadata>
      FETCH_WORKSPACE_BRANCHES_PAGE_STR_DESC =
          new PagedListDescriptor<
              FetchWorkspaceBranchesRequest, FetchWorkspaceBranchesResponse, BranchMetadata>() {
            @Override
            public String emptyToken() {
              return "";
            }

            @Override
            public FetchWorkspaceBranchesRequest injectToken(
                FetchWorkspaceBranchesRequest payload, String token) {
              return FetchWorkspaceBranchesRequest.newBuilder(payload).setPageToken(token).build();
            }

            @Override
            public FetchWorkspaceBranchesRequest injectPageSize(
                FetchWorkspaceBranchesRequest payload, int pageSize) {
              return FetchWorkspaceBranchesRequest.newBuilder(payload)
                  .setPageSize(pageSize)
                  .build();
            }

            @Override
            public Integer extractPageSize(FetchWorkspaceBranchesRequest payload) {
              return payload.getPageSize();
            }

            @Override
            public String extractNextToken(FetchWorkspaceBranchesResponse payload) {
              return payload.getNextPageToken();
            }

            @Override
            public Iterable<BranchMetadata> extractResources(
                FetchWorkspaceBranchesResponse payload) {
              return payload.getBranchesList();
            }
          };

  private static final PagedListDescriptor<
          FetchWorkspaceHistoryRequest, FetchWorkspaceHistoryResponse, CommitLogEntry>
      FETCH_WORKSPACE_HISTORY_PAGE_STR_DESC =
          new PagedListDescriptor<
              FetchWorkspaceHistoryRequest, FetchWorkspaceHistoryResponse, CommitLogEntry>() {
            @Override
            public String emptyToken() {
              return "";
            }

            @Override
            public FetchWorkspaceHistoryRequest injectToken(
                FetchWorkspaceHistoryRequest payload, String token) {
              return FetchWorkspaceHistoryRequest.newBuilder(payload).setPageToken(token).build();
            }

            @Override
            public FetchWorkspaceHistoryRequest injectPageSize(
                FetchWorkspaceHistoryRequest payload, int pageSize) {
              return FetchWorkspaceHistoryRequest.newBuilder(payload).setPageSize(pageSize).build();
            }

            @Override
            public Integer extractPageSize(FetchWorkspaceHistoryRequest payload) {
              return payload.getPageSize();
            }

            @Override
            public String extractNextToken(FetchWorkspaceHistoryResponse payload) {
              return payload.getNextPageToken();
            }

            @Override
            public Iterable<CommitLogEntry> extractResources(
                FetchWorkspaceHistoryResponse payload) {
              return payload.getCommitsList();
            }
          };

  private static final PagedListDescriptor<
          QueryDirectoryContentsRequest, QueryDirectoryContentsResponse, DirectoryEntry>
      QUERY_DIRECTORY_CONTENTS_PAGE_STR_DESC =
          new PagedListDescriptor<
              QueryDirectoryContentsRequest, QueryDirectoryContentsResponse, DirectoryEntry>() {
            @Override
            public String emptyToken() {
              return "";
            }

            @Override
            public QueryDirectoryContentsRequest injectToken(
                QueryDirectoryContentsRequest payload, String token) {
              return QueryDirectoryContentsRequest.newBuilder(payload).setPageToken(token).build();
            }

            @Override
            public QueryDirectoryContentsRequest injectPageSize(
                QueryDirectoryContentsRequest payload, int pageSize) {
              return QueryDirectoryContentsRequest.newBuilder(payload)
                  .setPageSize(pageSize)
                  .build();
            }

            @Override
            public Integer extractPageSize(QueryDirectoryContentsRequest payload) {
              return payload.getPageSize();
            }

            @Override
            public String extractNextToken(QueryDirectoryContentsResponse payload) {
              return payload.getNextPageToken();
            }

            @Override
            public Iterable<DirectoryEntry> extractResources(
                QueryDirectoryContentsResponse payload) {
              return payload.getDirectoryEntriesList();
            }
          };

  private static final PagedListDescriptor<SearchFilesRequest, SearchFilesResponse, SearchResult>
      SEARCH_FILES_PAGE_STR_DESC =
          new PagedListDescriptor<SearchFilesRequest, SearchFilesResponse, SearchResult>() {
            @Override
            public String emptyToken() {
              return "";
            }

            @Override
            public SearchFilesRequest injectToken(SearchFilesRequest payload, String token) {
              return SearchFilesRequest.newBuilder(payload).setPageToken(token).build();
            }

            @Override
            public SearchFilesRequest injectPageSize(SearchFilesRequest payload, int pageSize) {
              return SearchFilesRequest.newBuilder(payload).setPageSize(pageSize).build();
            }

            @Override
            public Integer extractPageSize(SearchFilesRequest payload) {
              return payload.getPageSize();
            }

            @Override
            public String extractNextToken(SearchFilesResponse payload) {
              return payload.getNextPageToken();
            }

            @Override
            public Iterable<SearchResult> extractResources(SearchFilesResponse payload) {
              return payload.getSearchResultsList();
            }
          };

  private static final PagedListDescriptor<
          ListReleaseConfigsRequest, ListReleaseConfigsResponse, ReleaseConfig>
      LIST_RELEASE_CONFIGS_PAGE_STR_DESC =
          new PagedListDescriptor<
              ListReleaseConfigsRequest, ListReleaseConfigsResponse, ReleaseConfig>() {
            @Override
            public String emptyToken() {
              return "";
            }

            @Override
            public ListReleaseConfigsRequest injectToken(
                ListReleaseConfigsRequest payload, String token) {
              return ListReleaseConfigsRequest.newBuilder(payload).setPageToken(token).build();
            }

            @Override
            public ListReleaseConfigsRequest injectPageSize(
                ListReleaseConfigsRequest payload, int pageSize) {
              return ListReleaseConfigsRequest.newBuilder(payload).setPageSize(pageSize).build();
            }

            @Override
            public Integer extractPageSize(ListReleaseConfigsRequest payload) {
              return payload.getPageSize();
            }

            @Override
            public String extractNextToken(ListReleaseConfigsResponse payload) {
              return payload.getNextPageToken();
            }

            @Override
            public Iterable<ReleaseConfig> extractResources(ListReleaseConfigsResponse payload) {
              return payload.getReleaseConfigsList();
            }
          };

  private static final PagedListDescriptor<
          ListCompilationResultsRequest, ListCompilationResultsResponse, CompilationResult>
      LIST_COMPILATION_RESULTS_PAGE_STR_DESC =
          new PagedListDescriptor<
              ListCompilationResultsRequest, ListCompilationResultsResponse, CompilationResult>() {
            @Override
            public String emptyToken() {
              return "";
            }

            @Override
            public ListCompilationResultsRequest injectToken(
                ListCompilationResultsRequest payload, String token) {
              return ListCompilationResultsRequest.newBuilder(payload).setPageToken(token).build();
            }

            @Override
            public ListCompilationResultsRequest injectPageSize(
                ListCompilationResultsRequest payload, int pageSize) {
              return ListCompilationResultsRequest.newBuilder(payload)
                  .setPageSize(pageSize)
                  .build();
            }

            @Override
            public Integer extractPageSize(ListCompilationResultsRequest payload) {
              return payload.getPageSize();
            }

            @Override
            public String extractNextToken(ListCompilationResultsResponse payload) {
              return payload.getNextPageToken();
            }

            @Override
            public Iterable<CompilationResult> extractResources(
                ListCompilationResultsResponse payload) {
              return payload.getCompilationResultsList();
            }
          };

  private static final PagedListDescriptor<
          QueryCompilationResultActionsRequest,
          QueryCompilationResultActionsResponse,
          CompilationResultAction>
      QUERY_COMPILATION_RESULT_ACTIONS_PAGE_STR_DESC =
          new PagedListDescriptor<
              QueryCompilationResultActionsRequest,
              QueryCompilationResultActionsResponse,
              CompilationResultAction>() {
            @Override
            public String emptyToken() {
              return "";
            }

            @Override
            public QueryCompilationResultActionsRequest injectToken(
                QueryCompilationResultActionsRequest payload, String token) {
              return QueryCompilationResultActionsRequest.newBuilder(payload)
                  .setPageToken(token)
                  .build();
            }

            @Override
            public QueryCompilationResultActionsRequest injectPageSize(
                QueryCompilationResultActionsRequest payload, int pageSize) {
              return QueryCompilationResultActionsRequest.newBuilder(payload)
                  .setPageSize(pageSize)
                  .build();
            }

            @Override
            public Integer extractPageSize(QueryCompilationResultActionsRequest payload) {
              return payload.getPageSize();
            }

            @Override
            public String extractNextToken(QueryCompilationResultActionsResponse payload) {
              return payload.getNextPageToken();
            }

            @Override
            public Iterable<CompilationResultAction> extractResources(
                QueryCompilationResultActionsResponse payload) {
              return payload.getCompilationResultActionsList();
            }
          };

  private static final PagedListDescriptor<
          ListWorkflowConfigsRequest, ListWorkflowConfigsResponse, WorkflowConfig>
      LIST_WORKFLOW_CONFIGS_PAGE_STR_DESC =
          new PagedListDescriptor<
              ListWorkflowConfigsRequest, ListWorkflowConfigsResponse, WorkflowConfig>() {
            @Override
            public String emptyToken() {
              return "";
            }

            @Override
            public ListWorkflowConfigsRequest injectToken(
                ListWorkflowConfigsRequest payload, String token) {
              return ListWorkflowConfigsRequest.newBuilder(payload).setPageToken(token).build();
            }

            @Override
            public ListWorkflowConfigsRequest injectPageSize(
                ListWorkflowConfigsRequest payload, int pageSize) {
              return ListWorkflowConfigsRequest.newBuilder(payload).setPageSize(pageSize).build();
            }

            @Override
            public Integer extractPageSize(ListWorkflowConfigsRequest payload) {
              return payload.getPageSize();
            }

            @Override
            public String extractNextToken(ListWorkflowConfigsResponse payload) {
              return payload.getNextPageToken();
            }

            @Override
            public Iterable<WorkflowConfig> extractResources(ListWorkflowConfigsResponse payload) {
              return payload.getWorkflowConfigsList();
            }
          };

  private static final PagedListDescriptor<
          ListWorkflowInvocationsRequest, ListWorkflowInvocationsResponse, WorkflowInvocation>
      LIST_WORKFLOW_INVOCATIONS_PAGE_STR_DESC =
          new PagedListDescriptor<
              ListWorkflowInvocationsRequest,
              ListWorkflowInvocationsResponse,
              WorkflowInvocation>() {
            @Override
            public String emptyToken() {
              return "";
            }

            @Override
            public ListWorkflowInvocationsRequest injectToken(
                ListWorkflowInvocationsRequest payload, String token) {
              return ListWorkflowInvocationsRequest.newBuilder(payload).setPageToken(token).build();
            }

            @Override
            public ListWorkflowInvocationsRequest injectPageSize(
                ListWorkflowInvocationsRequest payload, int pageSize) {
              return ListWorkflowInvocationsRequest.newBuilder(payload)
                  .setPageSize(pageSize)
                  .build();
            }

            @Override
            public Integer extractPageSize(ListWorkflowInvocationsRequest payload) {
              return payload.getPageSize();
            }

            @Override
            public String extractNextToken(ListWorkflowInvocationsResponse payload) {
              return payload.getNextPageToken();
            }

            @Override
            public Iterable<WorkflowInvocation> extractResources(
                ListWorkflowInvocationsResponse payload) {
              return payload.getWorkflowInvocationsList();
            }
          };

  private static final PagedListDescriptor<
          QueryWorkflowInvocationActionsRequest,
          QueryWorkflowInvocationActionsResponse,
          WorkflowInvocationAction>
      QUERY_WORKFLOW_INVOCATION_ACTIONS_PAGE_STR_DESC =
          new PagedListDescriptor<
              QueryWorkflowInvocationActionsRequest,
              QueryWorkflowInvocationActionsResponse,
              WorkflowInvocationAction>() {
            @Override
            public String emptyToken() {
              return "";
            }

            @Override
            public QueryWorkflowInvocationActionsRequest injectToken(
                QueryWorkflowInvocationActionsRequest payload, String token) {
              return QueryWorkflowInvocationActionsRequest.newBuilder(payload)
                  .setPageToken(token)
                  .build();
            }

            @Override
            public QueryWorkflowInvocationActionsRequest injectPageSize(
                QueryWorkflowInvocationActionsRequest payload, int pageSize) {
              return QueryWorkflowInvocationActionsRequest.newBuilder(payload)
                  .setPageSize(pageSize)
                  .build();
            }

            @Override
            public Integer extractPageSize(QueryWorkflowInvocationActionsRequest payload) {
              return payload.getPageSize();
            }

            @Override
            public String extractNextToken(QueryWorkflowInvocationActionsResponse payload) {
              return payload.getNextPageToken();
            }

            @Override
            public Iterable<WorkflowInvocationAction> extractResources(
                QueryWorkflowInvocationActionsResponse payload) {
              return payload.getWorkflowInvocationActionsList();
            }
          };

  private static final PagedListDescriptor<ListLocationsRequest, ListLocationsResponse, Location>
      LIST_LOCATIONS_PAGE_STR_DESC =
          new PagedListDescriptor<ListLocationsRequest, ListLocationsResponse, Location>() {
            @Override
            public String emptyToken() {
              return "";
            }

            @Override
            public ListLocationsRequest injectToken(ListLocationsRequest payload, String token) {
              return ListLocationsRequest.newBuilder(payload).setPageToken(token).build();
            }

            @Override
            public ListLocationsRequest injectPageSize(ListLocationsRequest payload, int pageSize) {
              return ListLocationsRequest.newBuilder(payload).setPageSize(pageSize).build();
            }

            @Override
            public Integer extractPageSize(ListLocationsRequest payload) {
              return payload.getPageSize();
            }

            @Override
            public String extractNextToken(ListLocationsResponse payload) {
              return payload.getNextPageToken();
            }

            @Override
            public Iterable<Location> extractResources(ListLocationsResponse payload) {
              return payload.getLocationsList();
            }
          };

  private static final PagedListResponseFactory<
          QueryTeamFolderContentsRequest,
          QueryTeamFolderContentsResponse,
          QueryTeamFolderContentsPagedResponse>
      QUERY_TEAM_FOLDER_CONTENTS_PAGE_STR_FACT =
          new PagedListResponseFactory<
              QueryTeamFolderContentsRequest,
              QueryTeamFolderContentsResponse,
              QueryTeamFolderContentsPagedResponse>() {
            @Override
            public ApiFuture<QueryTeamFolderContentsPagedResponse> getFuturePagedResponse(
                UnaryCallable<QueryTeamFolderContentsRequest, QueryTeamFolderContentsResponse>
                    callable,
                QueryTeamFolderContentsRequest request,
                ApiCallContext context,
                ApiFuture<QueryTeamFolderContentsResponse> futureResponse) {
              PageContext<
                      QueryTeamFolderContentsRequest,
                      QueryTeamFolderContentsResponse,
                      QueryTeamFolderContentsResponse.TeamFolderContentsEntry>
                  pageContext =
                      PageContext.create(
                          callable, QUERY_TEAM_FOLDER_CONTENTS_PAGE_STR_DESC, request, context);
              return QueryTeamFolderContentsPagedResponse.createAsync(pageContext, futureResponse);
            }
          };

  private static final PagedListResponseFactory<
          SearchTeamFoldersRequest, SearchTeamFoldersResponse, SearchTeamFoldersPagedResponse>
      SEARCH_TEAM_FOLDERS_PAGE_STR_FACT =
          new PagedListResponseFactory<
              SearchTeamFoldersRequest,
              SearchTeamFoldersResponse,
              SearchTeamFoldersPagedResponse>() {
            @Override
            public ApiFuture<SearchTeamFoldersPagedResponse> getFuturePagedResponse(
                UnaryCallable<SearchTeamFoldersRequest, SearchTeamFoldersResponse> callable,
                SearchTeamFoldersRequest request,
                ApiCallContext context,
                ApiFuture<SearchTeamFoldersResponse> futureResponse) {
              PageContext<
                      SearchTeamFoldersRequest,
                      SearchTeamFoldersResponse,
                      SearchTeamFoldersResponse.TeamFolderSearchResult>
                  pageContext =
                      PageContext.create(
                          callable, SEARCH_TEAM_FOLDERS_PAGE_STR_DESC, request, context);
              return SearchTeamFoldersPagedResponse.createAsync(pageContext, futureResponse);
            }
          };

  private static final PagedListResponseFactory<
          QueryFolderContentsRequest, QueryFolderContentsResponse, QueryFolderContentsPagedResponse>
      QUERY_FOLDER_CONTENTS_PAGE_STR_FACT =
          new PagedListResponseFactory<
              QueryFolderContentsRequest,
              QueryFolderContentsResponse,
              QueryFolderContentsPagedResponse>() {
            @Override
            public ApiFuture<QueryFolderContentsPagedResponse> getFuturePagedResponse(
                UnaryCallable<QueryFolderContentsRequest, QueryFolderContentsResponse> callable,
                QueryFolderContentsRequest request,
                ApiCallContext context,
                ApiFuture<QueryFolderContentsResponse> futureResponse) {
              PageContext<
                      QueryFolderContentsRequest,
                      QueryFolderContentsResponse,
                      QueryFolderContentsResponse.FolderContentsEntry>
                  pageContext =
                      PageContext.create(
                          callable, QUERY_FOLDER_CONTENTS_PAGE_STR_DESC, request, context);
              return QueryFolderContentsPagedResponse.createAsync(pageContext, futureResponse);
            }
          };

  private static final PagedListResponseFactory<
          QueryUserRootContentsRequest,
          QueryUserRootContentsResponse,
          QueryUserRootContentsPagedResponse>
      QUERY_USER_ROOT_CONTENTS_PAGE_STR_FACT =
          new PagedListResponseFactory<
              QueryUserRootContentsRequest,
              QueryUserRootContentsResponse,
              QueryUserRootContentsPagedResponse>() {
            @Override
            public ApiFuture<QueryUserRootContentsPagedResponse> getFuturePagedResponse(
                UnaryCallable<QueryUserRootContentsRequest, QueryUserRootContentsResponse> callable,
                QueryUserRootContentsRequest request,
                ApiCallContext context,
                ApiFuture<QueryUserRootContentsResponse> futureResponse) {
              PageContext<
                      QueryUserRootContentsRequest,
                      QueryUserRootContentsResponse,
                      QueryUserRootContentsResponse.RootContentsEntry>
                  pageContext =
                      PageContext.create(
                          callable, QUERY_USER_ROOT_CONTENTS_PAGE_STR_DESC, request, context);
              return QueryUserRootContentsPagedResponse.createAsync(pageContext, futureResponse);
            }
          };

  private static final PagedListResponseFactory<
          ListRepositoriesRequest, ListRepositoriesResponse, ListRepositoriesPagedResponse>
      LIST_REPOSITORIES_PAGE_STR_FACT =
          new PagedListResponseFactory<
              ListRepositoriesRequest, ListRepositoriesResponse, ListRepositoriesPagedResponse>() {
            @Override
            public ApiFuture<ListRepositoriesPagedResponse> getFuturePagedResponse(
                UnaryCallable<ListRepositoriesRequest, ListRepositoriesResponse> callable,
                ListRepositoriesRequest request,
                ApiCallContext context,
                ApiFuture<ListRepositoriesResponse> futureResponse) {
              PageContext<ListRepositoriesRequest, ListRepositoriesResponse, Repository>
                  pageContext =
                      PageContext.create(
                          callable, LIST_REPOSITORIES_PAGE_STR_DESC, request, context);
              return ListRepositoriesPagedResponse.createAsync(pageContext, futureResponse);
            }
          };

  private static final PagedListResponseFactory<
          QueryRepositoryDirectoryContentsRequest,
          QueryRepositoryDirectoryContentsResponse,
          QueryRepositoryDirectoryContentsPagedResponse>
      QUERY_REPOSITORY_DIRECTORY_CONTENTS_PAGE_STR_FACT =
          new PagedListResponseFactory<
              QueryRepositoryDirectoryContentsRequest,
              QueryRepositoryDirectoryContentsResponse,
              QueryRepositoryDirectoryContentsPagedResponse>() {
            @Override
            public ApiFuture<QueryRepositoryDirectoryContentsPagedResponse> getFuturePagedResponse(
                UnaryCallable<
                        QueryRepositoryDirectoryContentsRequest,
                        QueryRepositoryDirectoryContentsResponse>
                    callable,
                QueryRepositoryDirectoryContentsRequest request,
                ApiCallContext context,
                ApiFuture<QueryRepositoryDirectoryContentsResponse> futureResponse) {
              PageContext<
                      QueryRepositoryDirectoryContentsRequest,
                      QueryRepositoryDirectoryContentsResponse,
                      DirectoryEntry>
                  pageContext =
                      PageContext.create(
                          callable,
                          QUERY_REPOSITORY_DIRECTORY_CONTENTS_PAGE_STR_DESC,
                          request,
                          context);
              return QueryRepositoryDirectoryContentsPagedResponse.createAsync(
                  pageContext, futureResponse);
            }
          };

  private static final PagedListResponseFactory<
          FetchRepositoryHistoryRequest,
          FetchRepositoryHistoryResponse,
          FetchRepositoryHistoryPagedResponse>
      FETCH_REPOSITORY_HISTORY_PAGE_STR_FACT =
          new PagedListResponseFactory<
              FetchRepositoryHistoryRequest,
              FetchRepositoryHistoryResponse,
              FetchRepositoryHistoryPagedResponse>() {
            @Override
            public ApiFuture<FetchRepositoryHistoryPagedResponse> getFuturePagedResponse(
                UnaryCallable<FetchRepositoryHistoryRequest, FetchRepositoryHistoryResponse>
                    callable,
                FetchRepositoryHistoryRequest request,
                ApiCallContext context,
                ApiFuture<FetchRepositoryHistoryResponse> futureResponse) {
              PageContext<
                      FetchRepositoryHistoryRequest, FetchRepositoryHistoryResponse, CommitLogEntry>
                  pageContext =
                      PageContext.create(
                          callable, FETCH_REPOSITORY_HISTORY_PAGE_STR_DESC, request, context);
              return FetchRepositoryHistoryPagedResponse.createAsync(pageContext, futureResponse);
            }
          };

  private static final PagedListResponseFactory<
          ListWorkspacesRequest, ListWorkspacesResponse, ListWorkspacesPagedResponse>
      LIST_WORKSPACES_PAGE_STR_FACT =
          new PagedListResponseFactory<
              ListWorkspacesRequest, ListWorkspacesResponse, ListWorkspacesPagedResponse>() {
            @Override
            public ApiFuture<ListWorkspacesPagedResponse> getFuturePagedResponse(
                UnaryCallable<ListWorkspacesRequest, ListWorkspacesResponse> callable,
                ListWorkspacesRequest request,
                ApiCallContext context,
                ApiFuture<ListWorkspacesResponse> futureResponse) {
              PageContext<ListWorkspacesRequest, ListWorkspacesResponse, Workspace> pageContext =
                  PageContext.create(callable, LIST_WORKSPACES_PAGE_STR_DESC, request, context);
              return ListWorkspacesPagedResponse.createAsync(pageContext, futureResponse);
            }
          };

  private static final PagedListResponseFactory<
          FetchWorkspaceBranchesRequest,
          FetchWorkspaceBranchesResponse,
          FetchWorkspaceBranchesPagedResponse>
      FETCH_WORKSPACE_BRANCHES_PAGE_STR_FACT =
          new PagedListResponseFactory<
              FetchWorkspaceBranchesRequest,
              FetchWorkspaceBranchesResponse,
              FetchWorkspaceBranchesPagedResponse>() {
            @Override
            public ApiFuture<FetchWorkspaceBranchesPagedResponse> getFuturePagedResponse(
                UnaryCallable<FetchWorkspaceBranchesRequest, FetchWorkspaceBranchesResponse>
                    callable,
                FetchWorkspaceBranchesRequest request,
                ApiCallContext context,
                ApiFuture<FetchWorkspaceBranchesResponse> futureResponse) {
              PageContext<
                      FetchWorkspaceBranchesRequest, FetchWorkspaceBranchesResponse, BranchMetadata>
                  pageContext =
                      PageContext.create(
                          callable, FETCH_WORKSPACE_BRANCHES_PAGE_STR_DESC, request, context);
              return FetchWorkspaceBranchesPagedResponse.createAsync(pageContext, futureResponse);
            }
          };

  private static final PagedListResponseFactory<
          FetchWorkspaceHistoryRequest,
          FetchWorkspaceHistoryResponse,
          FetchWorkspaceHistoryPagedResponse>
      FETCH_WORKSPACE_HISTORY_PAGE_STR_FACT =
          new PagedListResponseFactory<
              FetchWorkspaceHistoryRequest,
              FetchWorkspaceHistoryResponse,
              FetchWorkspaceHistoryPagedResponse>() {
            @Override
            public ApiFuture<FetchWorkspaceHistoryPagedResponse> getFuturePagedResponse(
                UnaryCallable<FetchWorkspaceHistoryRequest, FetchWorkspaceHistoryResponse> callable,
                FetchWorkspaceHistoryRequest request,
                ApiCallContext context,
                ApiFuture<FetchWorkspaceHistoryResponse> futureResponse) {
              PageContext<
                      FetchWorkspaceHistoryRequest, FetchWorkspaceHistoryResponse, CommitLogEntry>
                  pageContext =
                      PageContext.create(
                          callable, FETCH_WORKSPACE_HISTORY_PAGE_STR_DESC, request, context);
              return FetchWorkspaceHistoryPagedResponse.createAsync(pageContext, futureResponse);
            }
          };

  private static final PagedListResponseFactory<
          QueryDirectoryContentsRequest,
          QueryDirectoryContentsResponse,
          QueryDirectoryContentsPagedResponse>
      QUERY_DIRECTORY_CONTENTS_PAGE_STR_FACT =
          new PagedListResponseFactory<
              QueryDirectoryContentsRequest,
              QueryDirectoryContentsResponse,
              QueryDirectoryContentsPagedResponse>() {
            @Override
            public ApiFuture<QueryDirectoryContentsPagedResponse> getFuturePagedResponse(
                UnaryCallable<QueryDirectoryContentsRequest, QueryDirectoryContentsResponse>
                    callable,
                QueryDirectoryContentsRequest request,
                ApiCallContext context,
                ApiFuture<QueryDirectoryContentsResponse> futureResponse) {
              PageContext<
                      QueryDirectoryContentsRequest, QueryDirectoryContentsResponse, DirectoryEntry>
                  pageContext =
                      PageContext.create(
                          callable, QUERY_DIRECTORY_CONTENTS_PAGE_STR_DESC, request, context);
              return QueryDirectoryContentsPagedResponse.createAsync(pageContext, futureResponse);
            }
          };

  private static final PagedListResponseFactory<
          SearchFilesRequest, SearchFilesResponse, SearchFilesPagedResponse>
      SEARCH_FILES_PAGE_STR_FACT =
          new PagedListResponseFactory<
              SearchFilesRequest, SearchFilesResponse, SearchFilesPagedResponse>() {
            @Override
            public ApiFuture<SearchFilesPagedResponse> getFuturePagedResponse(
                UnaryCallable<SearchFilesRequest, SearchFilesResponse> callable,
                SearchFilesRequest request,
                ApiCallContext context,
                ApiFuture<SearchFilesResponse> futureResponse) {
              PageContext<SearchFilesRequest, SearchFilesResponse, SearchResult> pageContext =
                  PageContext.create(callable, SEARCH_FILES_PAGE_STR_DESC, request, context);
              return SearchFilesPagedResponse.createAsync(pageContext, futureResponse);
            }
          };

  private static final PagedListResponseFactory<
          ListReleaseConfigsRequest, ListReleaseConfigsResponse, ListReleaseConfigsPagedResponse>
      LIST_RELEASE_CONFIGS_PAGE_STR_FACT =
          new PagedListResponseFactory<
              ListReleaseConfigsRequest,
              ListReleaseConfigsResponse,
              ListReleaseConfigsPagedResponse>() {
            @Override
            public ApiFuture<ListReleaseConfigsPagedResponse> getFuturePagedResponse(
                UnaryCallable<ListReleaseConfigsRequest, ListReleaseConfigsResponse> callable,
                ListReleaseConfigsRequest request,
                ApiCallContext context,
                ApiFuture<ListReleaseConfigsResponse> futureResponse) {
              PageContext<ListReleaseConfigsRequest, ListReleaseConfigsResponse, ReleaseConfig>
                  pageContext =
                      PageContext.create(
                          callable, LIST_RELEASE_CONFIGS_PAGE_STR_DESC, request, context);
              return ListReleaseConfigsPagedResponse.createAsync(pageContext, futureResponse);
            }
          };

  private static final PagedListResponseFactory<
          ListCompilationResultsRequest,
          ListCompilationResultsResponse,
          ListCompilationResultsPagedResponse>
      LIST_COMPILATION_RESULTS_PAGE_STR_FACT =
          new PagedListResponseFactory<
              ListCompilationResultsRequest,
              ListCompilationResultsResponse,
              ListCompilationResultsPagedResponse>() {
            @Override
            public ApiFuture<ListCompilationResultsPagedResponse> getFuturePagedResponse(
                UnaryCallable<ListCompilationResultsRequest, ListCompilationResultsResponse>
                    callable,
                ListCompilationResultsRequest request,
                ApiCallContext context,
                ApiFuture<ListCompilationResultsResponse> futureResponse) {
              PageContext<
                      ListCompilationResultsRequest,
                      ListCompilationResultsResponse,
                      CompilationResult>
                  pageContext =
                      PageContext.create(
                          callable, LIST_COMPILATION_RESULTS_PAGE_STR_DESC, request, context);
              return ListCompilationResultsPagedResponse.createAsync(pageContext, futureResponse);
            }
          };

  private static final PagedListResponseFactory<
          QueryCompilationResultActionsRequest,
          QueryCompilationResultActionsResponse,
          QueryCompilationResultActionsPagedResponse>
      QUERY_COMPILATION_RESULT_ACTIONS_PAGE_STR_FACT =
          new PagedListResponseFactory<
              QueryCompilationResultActionsRequest,
              QueryCompilationResultActionsResponse,
              QueryCompilationResultActionsPagedResponse>() {
            @Override
            public ApiFuture<QueryCompilationResultActionsPagedResponse> getFuturePagedResponse(
                UnaryCallable<
                        QueryCompilationResultActionsRequest, QueryCompilationResultActionsResponse>
                    callable,
                QueryCompilationResultActionsRequest request,
                ApiCallContext context,
                ApiFuture<QueryCompilationResultActionsResponse> futureResponse) {
              PageContext<
                      QueryCompilationResultActionsRequest,
                      QueryCompilationResultActionsResponse,
                      CompilationResultAction>
                  pageContext =
                      PageContext.create(
                          callable,
                          QUERY_COMPILATION_RESULT_ACTIONS_PAGE_STR_DESC,
                          request,
                          context);
              return QueryCompilationResultActionsPagedResponse.createAsync(
                  pageContext, futureResponse);
            }
          };

  private static final PagedListResponseFactory<
          ListWorkflowConfigsRequest, ListWorkflowConfigsResponse, ListWorkflowConfigsPagedResponse>
      LIST_WORKFLOW_CONFIGS_PAGE_STR_FACT =
          new PagedListResponseFactory<
              ListWorkflowConfigsRequest,
              ListWorkflowConfigsResponse,
              ListWorkflowConfigsPagedResponse>() {
            @Override
            public ApiFuture<ListWorkflowConfigsPagedResponse> getFuturePagedResponse(
                UnaryCallable<ListWorkflowConfigsRequest, ListWorkflowConfigsResponse> callable,
                ListWorkflowConfigsRequest request,
                ApiCallContext context,
                ApiFuture<ListWorkflowConfigsResponse> futureResponse) {
              PageContext<ListWorkflowConfigsRequest, ListWorkflowConfigsResponse, WorkflowConfig>
                  pageContext =
                      PageContext.create(
                          callable, LIST_WORKFLOW_CONFIGS_PAGE_STR_DESC, request, context);
              return ListWorkflowConfigsPagedResponse.createAsync(pageContext, futureResponse);
            }
          };

  private static final PagedListResponseFactory<
          ListWorkflowInvocationsRequest,
          ListWorkflowInvocationsResponse,
          ListWorkflowInvocationsPagedResponse>
      LIST_WORKFLOW_INVOCATIONS_PAGE_STR_FACT =
          new PagedListResponseFactory<
              ListWorkflowInvocationsRequest,
              ListWorkflowInvocationsResponse,
              ListWorkflowInvocationsPagedResponse>() {
            @Override
            public ApiFuture<ListWorkflowInvocationsPagedResponse> getFuturePagedResponse(
                UnaryCallable<ListWorkflowInvocationsRequest, ListWorkflowInvocationsResponse>
                    callable,
                ListWorkflowInvocationsRequest request,
                ApiCallContext context,
                ApiFuture<ListWorkflowInvocationsResponse> futureResponse) {
              PageContext<
                      ListWorkflowInvocationsRequest,
                      ListWorkflowInvocationsResponse,
                      WorkflowInvocation>
                  pageContext =
                      PageContext.create(
                          callable, LIST_WORKFLOW_INVOCATIONS_PAGE_STR_DESC, request, context);
              return ListWorkflowInvocationsPagedResponse.createAsync(pageContext, futureResponse);
            }
          };

  private static final PagedListResponseFactory<
          QueryWorkflowInvocationActionsRequest,
          QueryWorkflowInvocationActionsResponse,
          QueryWorkflowInvocationActionsPagedResponse>
      QUERY_WORKFLOW_INVOCATION_ACTIONS_PAGE_STR_FACT =
          new PagedListResponseFactory<
              QueryWorkflowInvocationActionsRequest,
              QueryWorkflowInvocationActionsResponse,
              QueryWorkflowInvocationActionsPagedResponse>() {
            @Override
            public ApiFuture<QueryWorkflowInvocationActionsPagedResponse> getFuturePagedResponse(
                UnaryCallable<
                        QueryWorkflowInvocationActionsRequest,
                        QueryWorkflowInvocationActionsResponse>
                    callable,
                QueryWorkflowInvocationActionsRequest request,
                ApiCallContext context,
                ApiFuture<QueryWorkflowInvocationActionsResponse> futureResponse) {
              PageContext<
                      QueryWorkflowInvocationActionsRequest,
                      QueryWorkflowInvocationActionsResponse,
                      WorkflowInvocationAction>
                  pageContext =
                      PageContext.create(
                          callable,
                          QUERY_WORKFLOW_INVOCATION_ACTIONS_PAGE_STR_DESC,
                          request,
                          context);
              return QueryWorkflowInvocationActionsPagedResponse.createAsync(
                  pageContext, futureResponse);
            }
          };

  private static final PagedListResponseFactory<
          ListLocationsRequest, ListLocationsResponse, ListLocationsPagedResponse>
      LIST_LOCATIONS_PAGE_STR_FACT =
          new PagedListResponseFactory<
              ListLocationsRequest, ListLocationsResponse, ListLocationsPagedResponse>() {
            @Override
            public ApiFuture<ListLocationsPagedResponse> getFuturePagedResponse(
                UnaryCallable<ListLocationsRequest, ListLocationsResponse> callable,
                ListLocationsRequest request,
                ApiCallContext context,
                ApiFuture<ListLocationsResponse> futureResponse) {
              PageContext<ListLocationsRequest, ListLocationsResponse, Location> pageContext =
                  PageContext.create(callable, LIST_LOCATIONS_PAGE_STR_DESC, request, context);
              return ListLocationsPagedResponse.createAsync(pageContext, futureResponse);
            }
          };

  /** Returns the object with the settings used for calls to getTeamFolder. */
  public UnaryCallSettings<GetTeamFolderRequest, TeamFolder> getTeamFolderSettings() {
    return getTeamFolderSettings;
  }

  /** Returns the object with the settings used for calls to createTeamFolder. */
  public UnaryCallSettings<CreateTeamFolderRequest, TeamFolder> createTeamFolderSettings() {
    return createTeamFolderSettings;
  }

  /** Returns the object with the settings used for calls to updateTeamFolder. */
  public UnaryCallSettings<UpdateTeamFolderRequest, TeamFolder> updateTeamFolderSettings() {
    return updateTeamFolderSettings;
  }

  /** Returns the object with the settings used for calls to deleteTeamFolder. */
  public UnaryCallSettings<DeleteTeamFolderRequest, Empty> deleteTeamFolderSettings() {
    return deleteTeamFolderSettings;
  }

  /** Returns the object with the settings used for calls to deleteTeamFolderTree. */
  public UnaryCallSettings<DeleteTeamFolderTreeRequest, Operation> deleteTeamFolderTreeSettings() {
    return deleteTeamFolderTreeSettings;
  }

  /** Returns the object with the settings used for calls to deleteTeamFolderTree. */
  public OperationCallSettings<DeleteTeamFolderTreeRequest, Empty, DeleteFolderTreeMetadata>
      deleteTeamFolderTreeOperationSettings() {
    return deleteTeamFolderTreeOperationSettings;
  }

  /** Returns the object with the settings used for calls to queryTeamFolderContents. */
  public PagedCallSettings<
          QueryTeamFolderContentsRequest,
          QueryTeamFolderContentsResponse,
          QueryTeamFolderContentsPagedResponse>
      queryTeamFolderContentsSettings() {
    return queryTeamFolderContentsSettings;
  }

  /** Returns the object with the settings used for calls to searchTeamFolders. */
  public PagedCallSettings<
          SearchTeamFoldersRequest, SearchTeamFoldersResponse, SearchTeamFoldersPagedResponse>
      searchTeamFoldersSettings() {
    return searchTeamFoldersSettings;
  }

  /** Returns the object with the settings used for calls to getFolder. */
  public UnaryCallSettings<GetFolderRequest, Folder> getFolderSettings() {
    return getFolderSettings;
  }

  /** Returns the object with the settings used for calls to createFolder. */
  public UnaryCallSettings<CreateFolderRequest, Folder> createFolderSettings() {
    return createFolderSettings;
  }

  /** Returns the object with the settings used for calls to updateFolder. */
  public UnaryCallSettings<UpdateFolderRequest, Folder> updateFolderSettings() {
    return updateFolderSettings;
  }

  /** Returns the object with the settings used for calls to deleteFolder. */
  public UnaryCallSettings<DeleteFolderRequest, Empty> deleteFolderSettings() {
    return deleteFolderSettings;
  }

  /** Returns the object with the settings used for calls to deleteFolderTree. */
  public UnaryCallSettings<DeleteFolderTreeRequest, Operation> deleteFolderTreeSettings() {
    return deleteFolderTreeSettings;
  }

  /** Returns the object with the settings used for calls to deleteFolderTree. */
  public OperationCallSettings<DeleteFolderTreeRequest, Empty, DeleteFolderTreeMetadata>
      deleteFolderTreeOperationSettings() {
    return deleteFolderTreeOperationSettings;
  }

  /** Returns the object with the settings used for calls to queryFolderContents. */
  public PagedCallSettings<
          QueryFolderContentsRequest, QueryFolderContentsResponse, QueryFolderContentsPagedResponse>
      queryFolderContentsSettings() {
    return queryFolderContentsSettings;
  }

  /** Returns the object with the settings used for calls to queryUserRootContents. */
  public PagedCallSettings<
          QueryUserRootContentsRequest,
          QueryUserRootContentsResponse,
          QueryUserRootContentsPagedResponse>
      queryUserRootContentsSettings() {
    return queryUserRootContentsSettings;
  }

  /** Returns the object with the settings used for calls to moveFolder. */
  public UnaryCallSettings<MoveFolderRequest, Operation> moveFolderSettings() {
    return moveFolderSettings;
  }

  /** Returns the object with the settings used for calls to moveFolder. */
  public OperationCallSettings<MoveFolderRequest, Empty, MoveFolderMetadata>
      moveFolderOperationSettings() {
    return moveFolderOperationSettings;
  }

  /** Returns the object with the settings used for calls to listRepositories. */
  public PagedCallSettings<
          ListRepositoriesRequest, ListRepositoriesResponse, ListRepositoriesPagedResponse>
      listRepositoriesSettings() {
    return listRepositoriesSettings;
  }

  /** Returns the object with the settings used for calls to getRepository. */
  public UnaryCallSettings<GetRepositoryRequest, Repository> getRepositorySettings() {
    return getRepositorySettings;
  }

  /** Returns the object with the settings used for calls to createRepository. */
  public UnaryCallSettings<CreateRepositoryRequest, Repository> createRepositorySettings() {
    return createRepositorySettings;
  }

  /** Returns the object with the settings used for calls to updateRepository. */
  public UnaryCallSettings<UpdateRepositoryRequest, Repository> updateRepositorySettings() {
    return updateRepositorySettings;
  }

  /** Returns the object with the settings used for calls to deleteRepository. */
  public UnaryCallSettings<DeleteRepositoryRequest, Empty> deleteRepositorySettings() {
    return deleteRepositorySettings;
  }

  /** Returns the object with the settings used for calls to deleteRepositoryLongRunning. */
  public UnaryCallSettings<DeleteRepositoryLongRunningRequest, Operation>
      deleteRepositoryLongRunningSettings() {
    return deleteRepositoryLongRunningSettings;
  }

  /** Returns the object with the settings used for calls to deleteRepositoryLongRunning. */
  public OperationCallSettings<
          DeleteRepositoryLongRunningRequest,
          DeleteRepositoryLongRunningResponse,
          DeleteRepositoryLongRunningMetadata>
      deleteRepositoryLongRunningOperationSettings() {
    return deleteRepositoryLongRunningOperationSettings;
  }

  /** Returns the object with the settings used for calls to moveRepository. */
  public UnaryCallSettings<MoveRepositoryRequest, Operation> moveRepositorySettings() {
    return moveRepositorySettings;
  }

  /** Returns the object with the settings used for calls to moveRepository. */
  public OperationCallSettings<MoveRepositoryRequest, Empty, MoveRepositoryMetadata>
      moveRepositoryOperationSettings() {
    return moveRepositoryOperationSettings;
  }

  /** Returns the object with the settings used for calls to commitRepositoryChanges. */
  public UnaryCallSettings<CommitRepositoryChangesRequest, CommitRepositoryChangesResponse>
      commitRepositoryChangesSettings() {
    return commitRepositoryChangesSettings;
  }

  /** Returns the object with the settings used for calls to readRepositoryFile. */
  public UnaryCallSettings<ReadRepositoryFileRequest, ReadRepositoryFileResponse>
      readRepositoryFileSettings() {
    return readRepositoryFileSettings;
  }

  /** Returns the object with the settings used for calls to queryRepositoryDirectoryContents. */
  public PagedCallSettings<
          QueryRepositoryDirectoryContentsRequest,
          QueryRepositoryDirectoryContentsResponse,
          QueryRepositoryDirectoryContentsPagedResponse>
      queryRepositoryDirectoryContentsSettings() {
    return queryRepositoryDirectoryContentsSettings;
  }

  /** Returns the object with the settings used for calls to fetchRepositoryHistory. */
  public PagedCallSettings<
          FetchRepositoryHistoryRequest,
          FetchRepositoryHistoryResponse,
          FetchRepositoryHistoryPagedResponse>
      fetchRepositoryHistorySettings() {
    return fetchRepositoryHistorySettings;
  }

  /** Returns the object with the settings used for calls to computeRepositoryAccessTokenStatus. */
  public UnaryCallSettings<
          ComputeRepositoryAccessTokenStatusRequest, ComputeRepositoryAccessTokenStatusResponse>
      computeRepositoryAccessTokenStatusSettings() {
    return computeRepositoryAccessTokenStatusSettings;
  }

  /** Returns the object with the settings used for calls to fetchRemoteBranches. */
  public UnaryCallSettings<FetchRemoteBranchesRequest, FetchRemoteBranchesResponse>
      fetchRemoteBranchesSettings() {
    return fetchRemoteBranchesSettings;
  }

  /** Returns the object with the settings used for calls to listWorkspaces. */
  public PagedCallSettings<
          ListWorkspacesRequest, ListWorkspacesResponse, ListWorkspacesPagedResponse>
      listWorkspacesSettings() {
    return listWorkspacesSettings;
  }

  /** Returns the object with the settings used for calls to getWorkspace. */
  public UnaryCallSettings<GetWorkspaceRequest, Workspace> getWorkspaceSettings() {
    return getWorkspaceSettings;
  }

  /** Returns the object with the settings used for calls to createWorkspace. */
  public UnaryCallSettings<CreateWorkspaceRequest, Workspace> createWorkspaceSettings() {
    return createWorkspaceSettings;
  }

  /** Returns the object with the settings used for calls to createWorkspaceLongRunning. */
  public UnaryCallSettings<CreateWorkspaceRequest, Operation> createWorkspaceLongRunningSettings() {
    return createWorkspaceLongRunningSettings;
  }

  /** Returns the object with the settings used for calls to createWorkspaceLongRunning. */
  public OperationCallSettings<CreateWorkspaceRequest, Workspace, CreateWorkspaceMetadata>
      createWorkspaceLongRunningOperationSettings() {
    return createWorkspaceLongRunningOperationSettings;
  }

  /** Returns the object with the settings used for calls to deleteWorkspace. */
  public UnaryCallSettings<DeleteWorkspaceRequest, Empty> deleteWorkspaceSettings() {
    return deleteWorkspaceSettings;
  }

  /** Returns the object with the settings used for calls to installNpmPackages. */
  public UnaryCallSettings<InstallNpmPackagesRequest, InstallNpmPackagesResponse>
      installNpmPackagesSettings() {
    return installNpmPackagesSettings;
  }

  /** Returns the object with the settings used for calls to pullGitCommits. */
  public UnaryCallSettings<PullGitCommitsRequest, PullGitCommitsResponse> pullGitCommitsSettings() {
    return pullGitCommitsSettings;
  }

  /** Returns the object with the settings used for calls to syncWorkspaceRefs. */
  public UnaryCallSettings<SyncWorkspaceRefsRequest, SyncWorkspaceRefsResponse>
      syncWorkspaceRefsSettings() {
    return syncWorkspaceRefsSettings;
  }

  /** Returns the object with the settings used for calls to fetchWorkspaceBranches. */
  public PagedCallSettings<
          FetchWorkspaceBranchesRequest,
          FetchWorkspaceBranchesResponse,
          FetchWorkspaceBranchesPagedResponse>
      fetchWorkspaceBranchesSettings() {
    return fetchWorkspaceBranchesSettings;
  }

  /** Returns the object with the settings used for calls to deleteBranch. */
  public UnaryCallSettings<DeleteBranchRequest, DeleteBranchResponse> deleteBranchSettings() {
    return deleteBranchSettings;
  }

  /** Returns the object with the settings used for calls to checkoutWorkspaceBranch. */
  public UnaryCallSettings<CheckoutWorkspaceBranchRequest, Empty>
      checkoutWorkspaceBranchSettings() {
    return checkoutWorkspaceBranchSettings;
  }

  /** Returns the object with the settings used for calls to fetchCurrentWorkspaceBranch. */
  public UnaryCallSettings<FetchCurrentWorkspaceBranchRequest, FetchCurrentWorkspaceBranchResponse>
      fetchCurrentWorkspaceBranchSettings() {
    return fetchCurrentWorkspaceBranchSettings;
  }

  /** Returns the object with the settings used for calls to pushGitCommits. */
  public UnaryCallSettings<PushGitCommitsRequest, PushGitCommitsResponse> pushGitCommitsSettings() {
    return pushGitCommitsSettings;
  }

  /** Returns the object with the settings used for calls to fetchFileGitStatuses. */
  public UnaryCallSettings<FetchFileGitStatusesRequest, FetchFileGitStatusesResponse>
      fetchFileGitStatusesSettings() {
    return fetchFileGitStatusesSettings;
  }

  /** Returns the object with the settings used for calls to fetchGitAheadBehind. */
  public UnaryCallSettings<FetchGitAheadBehindRequest, FetchGitAheadBehindResponse>
      fetchGitAheadBehindSettings() {
    return fetchGitAheadBehindSettings;
  }

  /** Returns the object with the settings used for calls to fetchWorkspaceHistory. */
  public PagedCallSettings<
          FetchWorkspaceHistoryRequest,
          FetchWorkspaceHistoryResponse,
          FetchWorkspaceHistoryPagedResponse>
      fetchWorkspaceHistorySettings() {
    return fetchWorkspaceHistorySettings;
  }

  /** Returns the object with the settings used for calls to commitWorkspaceChanges. */
  public UnaryCallSettings<CommitWorkspaceChangesRequest, CommitWorkspaceChangesResponse>
      commitWorkspaceChangesSettings() {
    return commitWorkspaceChangesSettings;
  }

  /** Returns the object with the settings used for calls to resetWorkspaceChanges. */
  public UnaryCallSettings<ResetWorkspaceChangesRequest, ResetWorkspaceChangesResponse>
      resetWorkspaceChangesSettings() {
    return resetWorkspaceChangesSettings;
  }

  /** Returns the object with the settings used for calls to fetchFileDiff. */
  public UnaryCallSettings<FetchFileDiffRequest, FetchFileDiffResponse> fetchFileDiffSettings() {
    return fetchFileDiffSettings;
  }

  /** Returns the object with the settings used for calls to queryDirectoryContents. */
  public PagedCallSettings<
          QueryDirectoryContentsRequest,
          QueryDirectoryContentsResponse,
          QueryDirectoryContentsPagedResponse>
      queryDirectoryContentsSettings() {
    return queryDirectoryContentsSettings;
  }

  /** Returns the object with the settings used for calls to searchFiles. */
  public PagedCallSettings<SearchFilesRequest, SearchFilesResponse, SearchFilesPagedResponse>
      searchFilesSettings() {
    return searchFilesSettings;
  }

  /** Returns the object with the settings used for calls to makeDirectory. */
  public UnaryCallSettings<MakeDirectoryRequest, MakeDirectoryResponse> makeDirectorySettings() {
    return makeDirectorySettings;
  }

  /** Returns the object with the settings used for calls to removeDirectory. */
  public UnaryCallSettings<RemoveDirectoryRequest, RemoveDirectoryResponse>
      removeDirectorySettings() {
    return removeDirectorySettings;
  }

  /** Returns the object with the settings used for calls to moveDirectory. */
  public UnaryCallSettings<MoveDirectoryRequest, MoveDirectoryResponse> moveDirectorySettings() {
    return moveDirectorySettings;
  }

  /** Returns the object with the settings used for calls to readFile. */
  public UnaryCallSettings<ReadFileRequest, ReadFileResponse> readFileSettings() {
    return readFileSettings;
  }

  /** Returns the object with the settings used for calls to removeFile. */
  public UnaryCallSettings<RemoveFileRequest, RemoveFileResponse> removeFileSettings() {
    return removeFileSettings;
  }

  /** Returns the object with the settings used for calls to moveFile. */
  public UnaryCallSettings<MoveFileRequest, MoveFileResponse> moveFileSettings() {
    return moveFileSettings;
  }

  /** Returns the object with the settings used for calls to writeFile. */
  public UnaryCallSettings<WriteFileRequest, WriteFileResponse> writeFileSettings() {
    return writeFileSettings;
  }

  /** Returns the object with the settings used for calls to listReleaseConfigs. */
  public PagedCallSettings<
          ListReleaseConfigsRequest, ListReleaseConfigsResponse, ListReleaseConfigsPagedResponse>
      listReleaseConfigsSettings() {
    return listReleaseConfigsSettings;
  }

  /** Returns the object with the settings used for calls to getReleaseConfig. */
  public UnaryCallSettings<GetReleaseConfigRequest, ReleaseConfig> getReleaseConfigSettings() {
    return getReleaseConfigSettings;
  }

  /** Returns the object with the settings used for calls to createReleaseConfig. */
  public UnaryCallSettings<CreateReleaseConfigRequest, ReleaseConfig>
      createReleaseConfigSettings() {
    return createReleaseConfigSettings;
  }

  /** Returns the object with the settings used for calls to updateReleaseConfig. */
  public UnaryCallSettings<UpdateReleaseConfigRequest, ReleaseConfig>
      updateReleaseConfigSettings() {
    return updateReleaseConfigSettings;
  }

  /** Returns the object with the settings used for calls to deleteReleaseConfig. */
  public UnaryCallSettings<DeleteReleaseConfigRequest, Empty> deleteReleaseConfigSettings() {
    return deleteReleaseConfigSettings;
  }

  /** Returns the object with the settings used for calls to listCompilationResults. */
  public PagedCallSettings<
          ListCompilationResultsRequest,
          ListCompilationResultsResponse,
          ListCompilationResultsPagedResponse>
      listCompilationResultsSettings() {
    return listCompilationResultsSettings;
  }

  /** Returns the object with the settings used for calls to getCompilationResult. */
  public UnaryCallSettings<GetCompilationResultRequest, CompilationResult>
      getCompilationResultSettings() {
    return getCompilationResultSettings;
  }

  /** Returns the object with the settings used for calls to createCompilationResult. */
  public UnaryCallSettings<CreateCompilationResultRequest, CompilationResult>
      createCompilationResultSettings() {
    return createCompilationResultSettings;
  }

  /** Returns the object with the settings used for calls to createCompilationResultLongRunning. */
  public UnaryCallSettings<CreateCompilationResultRequest, Operation>
      createCompilationResultLongRunningSettings() {
    return createCompilationResultLongRunningSettings;
  }

  /** Returns the object with the settings used for calls to createCompilationResultLongRunning. */
  public OperationCallSettings<
          CreateCompilationResultRequest, CompilationResult, CreateCompilationResultMetadata>
      createCompilationResultLongRunningOperationSettings() {
    return createCompilationResultLongRunningOperationSettings;
  }

  /** Returns the object with the settings used for calls to queryCompilationResultActions. */
  public PagedCallSettings<
          QueryCompilationResultActionsRequest,
          QueryCompilationResultActionsResponse,
          QueryCompilationResultActionsPagedResponse>
      queryCompilationResultActionsSettings() {
    return queryCompilationResultActionsSettings;
  }

  /** Returns the object with the settings used for calls to listWorkflowConfigs. */
  public PagedCallSettings<
          ListWorkflowConfigsRequest, ListWorkflowConfigsResponse, ListWorkflowConfigsPagedResponse>
      listWorkflowConfigsSettings() {
    return listWorkflowConfigsSettings;
  }

  /** Returns the object with the settings used for calls to getWorkflowConfig. */
  public UnaryCallSettings<GetWorkflowConfigRequest, WorkflowConfig> getWorkflowConfigSettings() {
    return getWorkflowConfigSettings;
  }

  /** Returns the object with the settings used for calls to createWorkflowConfig. */
  public UnaryCallSettings<CreateWorkflowConfigRequest, WorkflowConfig>
      createWorkflowConfigSettings() {
    return createWorkflowConfigSettings;
  }

  /** Returns the object with the settings used for calls to updateWorkflowConfig. */
  public UnaryCallSettings<UpdateWorkflowConfigRequest, WorkflowConfig>
      updateWorkflowConfigSettings() {
    return updateWorkflowConfigSettings;
  }

  /** Returns the object with the settings used for calls to deleteWorkflowConfig. */
  public UnaryCallSettings<DeleteWorkflowConfigRequest, Empty> deleteWorkflowConfigSettings() {
    return deleteWorkflowConfigSettings;
  }

  /** Returns the object with the settings used for calls to listWorkflowInvocations. */
  public PagedCallSettings<
          ListWorkflowInvocationsRequest,
          ListWorkflowInvocationsResponse,
          ListWorkflowInvocationsPagedResponse>
      listWorkflowInvocationsSettings() {
    return listWorkflowInvocationsSettings;
  }

  /** Returns the object with the settings used for calls to getWorkflowInvocation. */
  public UnaryCallSettings<GetWorkflowInvocationRequest, WorkflowInvocation>
      getWorkflowInvocationSettings() {
    return getWorkflowInvocationSettings;
  }

  /** Returns the object with the settings used for calls to createWorkflowInvocation. */
  public UnaryCallSettings<CreateWorkflowInvocationRequest, WorkflowInvocation>
      createWorkflowInvocationSettings() {
    return createWorkflowInvocationSettings;
  }

  /** Returns the object with the settings used for calls to deleteWorkflowInvocation. */
  public UnaryCallSettings<DeleteWorkflowInvocationRequest, Empty>
      deleteWorkflowInvocationSettings() {
    return deleteWorkflowInvocationSettings;
  }

  /** Returns the object with the settings used for calls to cancelWorkflowInvocation. */
  public UnaryCallSettings<CancelWorkflowInvocationRequest, CancelWorkflowInvocationResponse>
      cancelWorkflowInvocationSettings() {
    return cancelWorkflowInvocationSettings;
  }

  /** Returns the object with the settings used for calls to queryWorkflowInvocationActions. */
  public PagedCallSettings<
          QueryWorkflowInvocationActionsRequest,
          QueryWorkflowInvocationActionsResponse,
          QueryWorkflowInvocationActionsPagedResponse>
      queryWorkflowInvocationActionsSettings() {
    return queryWorkflowInvocationActionsSettings;
  }

  /** Returns the object with the settings used for calls to getConfig. */
  public UnaryCallSettings<GetConfigRequest, Config> getConfigSettings() {
    return getConfigSettings;
  }

  /** Returns the object with the settings used for calls to updateConfig. */
  public UnaryCallSettings<UpdateConfigRequest, Config> updateConfigSettings() {
    return updateConfigSettings;
  }

  /** Returns the object with the settings used for calls to getIamPolicy. */
  public UnaryCallSettings<GetIamPolicyRequest, Policy> getIamPolicySettings() {
    return getIamPolicySettings;
  }

  /** Returns the object with the settings used for calls to setIamPolicy. */
  public UnaryCallSettings<SetIamPolicyRequest, Policy> setIamPolicySettings() {
    return setIamPolicySettings;
  }

  /** Returns the object with the settings used for calls to testIamPermissions. */
  public UnaryCallSettings<TestIamPermissionsRequest, TestIamPermissionsResponse>
      testIamPermissionsSettings() {
    return testIamPermissionsSettings;
  }

  /** Returns the object with the settings used for calls to listLocations. */
  public PagedCallSettings<ListLocationsRequest, ListLocationsResponse, ListLocationsPagedResponse>
      listLocationsSettings() {
    return listLocationsSettings;
  }

  /** Returns the object with the settings used for calls to getLocation. */
  public UnaryCallSettings<GetLocationRequest, Location> getLocationSettings() {
    return getLocationSettings;
  }

  public DataformStub createStub() throws IOException {
    if (getTransportChannelProvider()
        .getTransportName()
        .equals(GrpcTransportChannel.getGrpcTransportName())) {
      return GrpcDataformStub.create(this);
    }
    if (getTransportChannelProvider()
        .getTransportName()
        .equals(HttpJsonTransportChannel.getHttpJsonTransportName())) {
      return HttpJsonDataformStub.create(this);
    }
    throw new UnsupportedOperationException(
        String.format(
            "Transport not supported: %s", getTransportChannelProvider().getTransportName()));
  }

  /** Returns the default service name. */
  @Override
  public String getServiceName() {
    return "dataform";
  }

  /** Returns a builder for the default ExecutorProvider for this service. */
  public static InstantiatingExecutorProvider.Builder defaultExecutorProviderBuilder() {
    return InstantiatingExecutorProvider.newBuilder();
  }

  /** Returns the default service endpoint. */
  @ObsoleteApi("Use getEndpoint() instead")
  public static String getDefaultEndpoint() {
    return "dataform.googleapis.com:443";
  }

  /** Returns the default mTLS service endpoint. */
  public static String getDefaultMtlsEndpoint() {
    return "dataform.mtls.googleapis.com:443";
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
        .setGeneratedLibToken("gapic", GaxProperties.getLibraryVersion(DataformStubSettings.class))
        .setTransportToken(
            GaxGrpcProperties.getGrpcTokenName(), GaxGrpcProperties.getGrpcVersion());
  }

  public static ApiClientHeaderProvider.Builder defaultHttpJsonApiClientHeaderProviderBuilder() {
    return ApiClientHeaderProvider.newBuilder()
        .setGeneratedLibToken("gapic", GaxProperties.getLibraryVersion(DataformStubSettings.class))
        .setTransportToken(
            GaxHttpJsonProperties.getHttpJsonTokenName(),
            GaxHttpJsonProperties.getHttpJsonVersion());
  }

  public static ApiClientHeaderProvider.Builder defaultApiClientHeaderProviderBuilder() {
    return DataformStubSettings.defaultGrpcApiClientHeaderProviderBuilder();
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

  protected DataformStubSettings(Builder settingsBuilder) throws IOException {
    super(settingsBuilder);

    getTeamFolderSettings = settingsBuilder.getTeamFolderSettings().build();
    createTeamFolderSettings = settingsBuilder.createTeamFolderSettings().build();
    updateTeamFolderSettings = settingsBuilder.updateTeamFolderSettings().build();
    deleteTeamFolderSettings = settingsBuilder.deleteTeamFolderSettings().build();
    deleteTeamFolderTreeSettings = settingsBuilder.deleteTeamFolderTreeSettings().build();
    deleteTeamFolderTreeOperationSettings =
        settingsBuilder.deleteTeamFolderTreeOperationSettings().build();
    queryTeamFolderContentsSettings = settingsBuilder.queryTeamFolderContentsSettings().build();
    searchTeamFoldersSettings = settingsBuilder.searchTeamFoldersSettings().build();
    getFolderSettings = settingsBuilder.getFolderSettings().build();
    createFolderSettings = settingsBuilder.createFolderSettings().build();
    updateFolderSettings = settingsBuilder.updateFolderSettings().build();
    deleteFolderSettings = settingsBuilder.deleteFolderSettings().build();
    deleteFolderTreeSettings = settingsBuilder.deleteFolderTreeSettings().build();
    deleteFolderTreeOperationSettings = settingsBuilder.deleteFolderTreeOperationSettings().build();
    queryFolderContentsSettings = settingsBuilder.queryFolderContentsSettings().build();
    queryUserRootContentsSettings = settingsBuilder.queryUserRootContentsSettings().build();
    moveFolderSettings = settingsBuilder.moveFolderSettings().build();
    moveFolderOperationSettings = settingsBuilder.moveFolderOperationSettings().build();
    listRepositoriesSettings = settingsBuilder.listRepositoriesSettings().build();
    getRepositorySettings = settingsBuilder.getRepositorySettings().build();
    createRepositorySettings = settingsBuilder.createRepositorySettings().build();
    updateRepositorySettings = settingsBuilder.updateRepositorySettings().build();
    deleteRepositorySettings = settingsBuilder.deleteRepositorySettings().build();
    deleteRepositoryLongRunningSettings =
        settingsBuilder.deleteRepositoryLongRunningSettings().build();
    deleteRepositoryLongRunningOperationSettings =
        settingsBuilder.deleteRepositoryLongRunningOperationSettings().build();
    moveRepositorySettings = settingsBuilder.moveRepositorySettings().build();
    moveRepositoryOperationSettings = settingsBuilder.moveRepositoryOperationSettings().build();
    commitRepositoryChangesSettings = settingsBuilder.commitRepositoryChangesSettings().build();
    readRepositoryFileSettings = settingsBuilder.readRepositoryFileSettings().build();
    queryRepositoryDirectoryContentsSettings =
        settingsBuilder.queryRepositoryDirectoryContentsSettings().build();
    fetchRepositoryHistorySettings = settingsBuilder.fetchRepositoryHistorySettings().build();
    computeRepositoryAccessTokenStatusSettings =
        settingsBuilder.computeRepositoryAccessTokenStatusSettings().build();
    fetchRemoteBranchesSettings = settingsBuilder.fetchRemoteBranchesSettings().build();
    listWorkspacesSettings = settingsBuilder.listWorkspacesSettings().build();
    getWorkspaceSettings = settingsBuilder.getWorkspaceSettings().build();
    createWorkspaceSettings = settingsBuilder.createWorkspaceSettings().build();
    createWorkspaceLongRunningSettings =
        settingsBuilder.createWorkspaceLongRunningSettings().build();
    createWorkspaceLongRunningOperationSettings =
        settingsBuilder.createWorkspaceLongRunningOperationSettings().build();
    deleteWorkspaceSettings = settingsBuilder.deleteWorkspaceSettings().build();
    installNpmPackagesSettings = settingsBuilder.installNpmPackagesSettings().build();
    pullGitCommitsSettings = settingsBuilder.pullGitCommitsSettings().build();
    syncWorkspaceRefsSettings = settingsBuilder.syncWorkspaceRefsSettings().build();
    fetchWorkspaceBranchesSettings = settingsBuilder.fetchWorkspaceBranchesSettings().build();
    deleteBranchSettings = settingsBuilder.deleteBranchSettings().build();
    checkoutWorkspaceBranchSettings = settingsBuilder.checkoutWorkspaceBranchSettings().build();
    fetchCurrentWorkspaceBranchSettings =
        settingsBuilder.fetchCurrentWorkspaceBranchSettings().build();
    pushGitCommitsSettings = settingsBuilder.pushGitCommitsSettings().build();
    fetchFileGitStatusesSettings = settingsBuilder.fetchFileGitStatusesSettings().build();
    fetchGitAheadBehindSettings = settingsBuilder.fetchGitAheadBehindSettings().build();
    fetchWorkspaceHistorySettings = settingsBuilder.fetchWorkspaceHistorySettings().build();
    commitWorkspaceChangesSettings = settingsBuilder.commitWorkspaceChangesSettings().build();
    resetWorkspaceChangesSettings = settingsBuilder.resetWorkspaceChangesSettings().build();
    fetchFileDiffSettings = settingsBuilder.fetchFileDiffSettings().build();
    queryDirectoryContentsSettings = settingsBuilder.queryDirectoryContentsSettings().build();
    searchFilesSettings = settingsBuilder.searchFilesSettings().build();
    makeDirectorySettings = settingsBuilder.makeDirectorySettings().build();
    removeDirectorySettings = settingsBuilder.removeDirectorySettings().build();
    moveDirectorySettings = settingsBuilder.moveDirectorySettings().build();
    readFileSettings = settingsBuilder.readFileSettings().build();
    removeFileSettings = settingsBuilder.removeFileSettings().build();
    moveFileSettings = settingsBuilder.moveFileSettings().build();
    writeFileSettings = settingsBuilder.writeFileSettings().build();
    listReleaseConfigsSettings = settingsBuilder.listReleaseConfigsSettings().build();
    getReleaseConfigSettings = settingsBuilder.getReleaseConfigSettings().build();
    createReleaseConfigSettings = settingsBuilder.createReleaseConfigSettings().build();
    updateReleaseConfigSettings = settingsBuilder.updateReleaseConfigSettings().build();
    deleteReleaseConfigSettings = settingsBuilder.deleteReleaseConfigSettings().build();
    listCompilationResultsSettings = settingsBuilder.listCompilationResultsSettings().build();
    getCompilationResultSettings = settingsBuilder.getCompilationResultSettings().build();
    createCompilationResultSettings = settingsBuilder.createCompilationResultSettings().build();
    createCompilationResultLongRunningSettings =
        settingsBuilder.createCompilationResultLongRunningSettings().build();
    createCompilationResultLongRunningOperationSettings =
        settingsBuilder.createCompilationResultLongRunningOperationSettings().build();
    queryCompilationResultActionsSettings =
        settingsBuilder.queryCompilationResultActionsSettings().build();
    listWorkflowConfigsSettings = settingsBuilder.listWorkflowConfigsSettings().build();
    getWorkflowConfigSettings = settingsBuilder.getWorkflowConfigSettings().build();
    createWorkflowConfigSettings = settingsBuilder.createWorkflowConfigSettings().build();
    updateWorkflowConfigSettings = settingsBuilder.updateWorkflowConfigSettings().build();
    deleteWorkflowConfigSettings = settingsBuilder.deleteWorkflowConfigSettings().build();
    listWorkflowInvocationsSettings = settingsBuilder.listWorkflowInvocationsSettings().build();
    getWorkflowInvocationSettings = settingsBuilder.getWorkflowInvocationSettings().build();
    createWorkflowInvocationSettings = settingsBuilder.createWorkflowInvocationSettings().build();
    deleteWorkflowInvocationSettings = settingsBuilder.deleteWorkflowInvocationSettings().build();
    cancelWorkflowInvocationSettings = settingsBuilder.cancelWorkflowInvocationSettings().build();
    queryWorkflowInvocationActionsSettings =
        settingsBuilder.queryWorkflowInvocationActionsSettings().build();
    getConfigSettings = settingsBuilder.getConfigSettings().build();
    updateConfigSettings = settingsBuilder.updateConfigSettings().build();
    getIamPolicySettings = settingsBuilder.getIamPolicySettings().build();
    setIamPolicySettings = settingsBuilder.setIamPolicySettings().build();
    testIamPermissionsSettings = settingsBuilder.testIamPermissionsSettings().build();
    listLocationsSettings = settingsBuilder.listLocationsSettings().build();
    getLocationSettings = settingsBuilder.getLocationSettings().build();
  }

  @Override
  protected LibraryMetadata getLibraryMetadata() {
    return LibraryMetadata.newBuilder()
        .setArtifactName("com.google.cloud:google-cloud-dataform")
        .setRepository("googleapis/google-cloud-java")
        .setVersion(Version.VERSION)
        .build();
  }

  /** Builder for DataformStubSettings. */
  public static class Builder extends StubSettings.Builder<DataformStubSettings, Builder> {
    private final ImmutableList<UnaryCallSettings.Builder<?, ?>> unaryMethodSettingsBuilders;
    private final UnaryCallSettings.Builder<GetTeamFolderRequest, TeamFolder> getTeamFolderSettings;
    private final UnaryCallSettings.Builder<CreateTeamFolderRequest, TeamFolder>
        createTeamFolderSettings;
    private final UnaryCallSettings.Builder<UpdateTeamFolderRequest, TeamFolder>
        updateTeamFolderSettings;
    private final UnaryCallSettings.Builder<DeleteTeamFolderRequest, Empty>
        deleteTeamFolderSettings;
    private final UnaryCallSettings.Builder<DeleteTeamFolderTreeRequest, Operation>
        deleteTeamFolderTreeSettings;
    private final OperationCallSettings.Builder<
            DeleteTeamFolderTreeRequest, Empty, DeleteFolderTreeMetadata>
        deleteTeamFolderTreeOperationSettings;
    private final PagedCallSettings.Builder<
            QueryTeamFolderContentsRequest,
            QueryTeamFolderContentsResponse,
            QueryTeamFolderContentsPagedResponse>
        queryTeamFolderContentsSettings;
    private final PagedCallSettings.Builder<
            SearchTeamFoldersRequest, SearchTeamFoldersResponse, SearchTeamFoldersPagedResponse>
        searchTeamFoldersSettings;
    private final UnaryCallSettings.Builder<GetFolderRequest, Folder> getFolderSettings;
    private final UnaryCallSettings.Builder<CreateFolderRequest, Folder> createFolderSettings;
    private final UnaryCallSettings.Builder<UpdateFolderRequest, Folder> updateFolderSettings;
    private final UnaryCallSettings.Builder<DeleteFolderRequest, Empty> deleteFolderSettings;
    private final UnaryCallSettings.Builder<DeleteFolderTreeRequest, Operation>
        deleteFolderTreeSettings;
    private final OperationCallSettings.Builder<
            DeleteFolderTreeRequest, Empty, DeleteFolderTreeMetadata>
        deleteFolderTreeOperationSettings;
    private final PagedCallSettings.Builder<
            QueryFolderContentsRequest,
            QueryFolderContentsResponse,
            QueryFolderContentsPagedResponse>
        queryFolderContentsSettings;
    private final PagedCallSettings.Builder<
            QueryUserRootContentsRequest,
            QueryUserRootContentsResponse,
            QueryUserRootContentsPagedResponse>
        queryUserRootContentsSettings;
    private final UnaryCallSettings.Builder<MoveFolderRequest, Operation> moveFolderSettings;
    private final OperationCallSettings.Builder<MoveFolderRequest, Empty, MoveFolderMetadata>
        moveFolderOperationSettings;
    private final PagedCallSettings.Builder<
            ListRepositoriesRequest, ListRepositoriesResponse, ListRepositoriesPagedResponse>
        listRepositoriesSettings;
    private final UnaryCallSettings.Builder<GetRepositoryRequest, Repository> getRepositorySettings;
    private final UnaryCallSettings.Builder<CreateRepositoryRequest, Repository>
        createRepositorySettings;
    private final UnaryCallSettings.Builder<UpdateRepositoryRequest, Repository>
        updateRepositorySettings;
    private final UnaryCallSettings.Builder<DeleteRepositoryRequest, Empty>
        deleteRepositorySettings;
    private final UnaryCallSettings.Builder<DeleteRepositoryLongRunningRequest, Operation>
        deleteRepositoryLongRunningSettings;
    private final OperationCallSettings.Builder<
            DeleteRepositoryLongRunningRequest,
            DeleteRepositoryLongRunningResponse,
            DeleteRepositoryLongRunningMetadata>
        deleteRepositoryLongRunningOperationSettings;
    private final UnaryCallSettings.Builder<MoveRepositoryRequest, Operation>
        moveRepositorySettings;
    private final OperationCallSettings.Builder<
            MoveRepositoryRequest, Empty, MoveRepositoryMetadata>
        moveRepositoryOperationSettings;
    private final UnaryCallSettings.Builder<
            CommitRepositoryChangesRequest, CommitRepositoryChangesResponse>
        commitRepositoryChangesSettings;
    private final UnaryCallSettings.Builder<ReadRepositoryFileRequest, ReadRepositoryFileResponse>
        readRepositoryFileSettings;
    private final PagedCallSettings.Builder<
            QueryRepositoryDirectoryContentsRequest,
            QueryRepositoryDirectoryContentsResponse,
            QueryRepositoryDirectoryContentsPagedResponse>
        queryRepositoryDirectoryContentsSettings;
    private final PagedCallSettings.Builder<
            FetchRepositoryHistoryRequest,
            FetchRepositoryHistoryResponse,
            FetchRepositoryHistoryPagedResponse>
        fetchRepositoryHistorySettings;
    private final UnaryCallSettings.Builder<
            ComputeRepositoryAccessTokenStatusRequest, ComputeRepositoryAccessTokenStatusResponse>
        computeRepositoryAccessTokenStatusSettings;
    private final UnaryCallSettings.Builder<FetchRemoteBranchesRequest, FetchRemoteBranchesResponse>
        fetchRemoteBranchesSettings;
    private final PagedCallSettings.Builder<
            ListWorkspacesRequest, ListWorkspacesResponse, ListWorkspacesPagedResponse>
        listWorkspacesSettings;
    private final UnaryCallSettings.Builder<GetWorkspaceRequest, Workspace> getWorkspaceSettings;
    private final UnaryCallSettings.Builder<CreateWorkspaceRequest, Workspace>
        createWorkspaceSettings;
    private final UnaryCallSettings.Builder<CreateWorkspaceRequest, Operation>
        createWorkspaceLongRunningSettings;
    private final OperationCallSettings.Builder<
            CreateWorkspaceRequest, Workspace, CreateWorkspaceMetadata>
        createWorkspaceLongRunningOperationSettings;
    private final UnaryCallSettings.Builder<DeleteWorkspaceRequest, Empty> deleteWorkspaceSettings;
    private final UnaryCallSettings.Builder<InstallNpmPackagesRequest, InstallNpmPackagesResponse>
        installNpmPackagesSettings;
    private final UnaryCallSettings.Builder<PullGitCommitsRequest, PullGitCommitsResponse>
        pullGitCommitsSettings;
    private final UnaryCallSettings.Builder<SyncWorkspaceRefsRequest, SyncWorkspaceRefsResponse>
        syncWorkspaceRefsSettings;
    private final PagedCallSettings.Builder<
            FetchWorkspaceBranchesRequest,
            FetchWorkspaceBranchesResponse,
            FetchWorkspaceBranchesPagedResponse>
        fetchWorkspaceBranchesSettings;
    private final UnaryCallSettings.Builder<DeleteBranchRequest, DeleteBranchResponse>
        deleteBranchSettings;
    private final UnaryCallSettings.Builder<CheckoutWorkspaceBranchRequest, Empty>
        checkoutWorkspaceBranchSettings;
    private final UnaryCallSettings.Builder<
            FetchCurrentWorkspaceBranchRequest, FetchCurrentWorkspaceBranchResponse>
        fetchCurrentWorkspaceBranchSettings;
    private final UnaryCallSettings.Builder<PushGitCommitsRequest, PushGitCommitsResponse>
        pushGitCommitsSettings;
    private final UnaryCallSettings.Builder<
            FetchFileGitStatusesRequest, FetchFileGitStatusesResponse>
        fetchFileGitStatusesSettings;
    private final UnaryCallSettings.Builder<FetchGitAheadBehindRequest, FetchGitAheadBehindResponse>
        fetchGitAheadBehindSettings;
    private final PagedCallSettings.Builder<
            FetchWorkspaceHistoryRequest,
            FetchWorkspaceHistoryResponse,
            FetchWorkspaceHistoryPagedResponse>
        fetchWorkspaceHistorySettings;
    private final UnaryCallSettings.Builder<
            CommitWorkspaceChangesRequest, CommitWorkspaceChangesResponse>
        commitWorkspaceChangesSettings;
    private final UnaryCallSettings.Builder<
            ResetWorkspaceChangesRequest, ResetWorkspaceChangesResponse>
        resetWorkspaceChangesSettings;
    private final UnaryCallSettings.Builder<FetchFileDiffRequest, FetchFileDiffResponse>
        fetchFileDiffSettings;
    private final PagedCallSettings.Builder<
            QueryDirectoryContentsRequest,
            QueryDirectoryContentsResponse,
            QueryDirectoryContentsPagedResponse>
        queryDirectoryContentsSettings;
    private final PagedCallSettings.Builder<
            SearchFilesRequest, SearchFilesResponse, SearchFilesPagedResponse>
        searchFilesSettings;
    private final UnaryCallSettings.Builder<MakeDirectoryRequest, MakeDirectoryResponse>
        makeDirectorySettings;
    private final UnaryCallSettings.Builder<RemoveDirectoryRequest, RemoveDirectoryResponse>
        removeDirectorySettings;
    private final UnaryCallSettings.Builder<MoveDirectoryRequest, MoveDirectoryResponse>
        moveDirectorySettings;
    private final UnaryCallSettings.Builder<ReadFileRequest, ReadFileResponse> readFileSettings;
    private final UnaryCallSettings.Builder<RemoveFileRequest, RemoveFileResponse>
        removeFileSettings;
    private final UnaryCallSettings.Builder<MoveFileRequest, MoveFileResponse> moveFileSettings;
    private final UnaryCallSettings.Builder<WriteFileRequest, WriteFileResponse> writeFileSettings;
    private final PagedCallSettings.Builder<
            ListReleaseConfigsRequest, ListReleaseConfigsResponse, ListReleaseConfigsPagedResponse>
        listReleaseConfigsSettings;
    private final UnaryCallSettings.Builder<GetReleaseConfigRequest, ReleaseConfig>
        getReleaseConfigSettings;
    private final UnaryCallSettings.Builder<CreateReleaseConfigRequest, ReleaseConfig>
        createReleaseConfigSettings;
    private final UnaryCallSettings.Builder<UpdateReleaseConfigRequest, ReleaseConfig>
        updateReleaseConfigSettings;
    private final UnaryCallSettings.Builder<DeleteReleaseConfigRequest, Empty>
        deleteReleaseConfigSettings;
    private final PagedCallSettings.Builder<
            ListCompilationResultsRequest,
            ListCompilationResultsResponse,
            ListCompilationResultsPagedResponse>
        listCompilationResultsSettings;
    private final UnaryCallSettings.Builder<GetCompilationResultRequest, CompilationResult>
        getCompilationResultSettings;
    private final UnaryCallSettings.Builder<CreateCompilationResultRequest, CompilationResult>
        createCompilationResultSettings;
    private final UnaryCallSettings.Builder<CreateCompilationResultRequest, Operation>
        createCompilationResultLongRunningSettings;
    private final OperationCallSettings.Builder<
            CreateCompilationResultRequest, CompilationResult, CreateCompilationResultMetadata>
        createCompilationResultLongRunningOperationSettings;
    private final PagedCallSettings.Builder<
            QueryCompilationResultActionsRequest,
            QueryCompilationResultActionsResponse,
            QueryCompilationResultActionsPagedResponse>
        queryCompilationResultActionsSettings;
    private final PagedCallSettings.Builder<
            ListWorkflowConfigsRequest,
            ListWorkflowConfigsResponse,
            ListWorkflowConfigsPagedResponse>
        listWorkflowConfigsSettings;
    private final UnaryCallSettings.Builder<GetWorkflowConfigRequest, WorkflowConfig>
        getWorkflowConfigSettings;
    private final UnaryCallSettings.Builder<CreateWorkflowConfigRequest, WorkflowConfig>
        createWorkflowConfigSettings;
    private final UnaryCallSettings.Builder<UpdateWorkflowConfigRequest, WorkflowConfig>
        updateWorkflowConfigSettings;
    private final UnaryCallSettings.Builder<DeleteWorkflowConfigRequest, Empty>
        deleteWorkflowConfigSettings;
    private final PagedCallSettings.Builder<
            ListWorkflowInvocationsRequest,
            ListWorkflowInvocationsResponse,
            ListWorkflowInvocationsPagedResponse>
        listWorkflowInvocationsSettings;
    private final UnaryCallSettings.Builder<GetWorkflowInvocationRequest, WorkflowInvocation>
        getWorkflowInvocationSettings;
    private final UnaryCallSettings.Builder<CreateWorkflowInvocationRequest, WorkflowInvocation>
        createWorkflowInvocationSettings;
    private final UnaryCallSettings.Builder<DeleteWorkflowInvocationRequest, Empty>
        deleteWorkflowInvocationSettings;
    private final UnaryCallSettings.Builder<
            CancelWorkflowInvocationRequest, CancelWorkflowInvocationResponse>
        cancelWorkflowInvocationSettings;
    private final PagedCallSettings.Builder<
            QueryWorkflowInvocationActionsRequest,
            QueryWorkflowInvocationActionsResponse,
            QueryWorkflowInvocationActionsPagedResponse>
        queryWorkflowInvocationActionsSettings;
    private final UnaryCallSettings.Builder<GetConfigRequest, Config> getConfigSettings;
    private final UnaryCallSettings.Builder<UpdateConfigRequest, Config> updateConfigSettings;
    private final UnaryCallSettings.Builder<GetIamPolicyRequest, Policy> getIamPolicySettings;
    private final UnaryCallSettings.Builder<SetIamPolicyRequest, Policy> setIamPolicySettings;
    private final UnaryCallSettings.Builder<TestIamPermissionsRequest, TestIamPermissionsResponse>
        testIamPermissionsSettings;
    private final PagedCallSettings.Builder<
            ListLocationsRequest, ListLocationsResponse, ListLocationsPagedResponse>
        listLocationsSettings;
    private final UnaryCallSettings.Builder<GetLocationRequest, Location> getLocationSettings;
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

      getTeamFolderSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      createTeamFolderSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      updateTeamFolderSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      deleteTeamFolderSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      deleteTeamFolderTreeSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      deleteTeamFolderTreeOperationSettings = OperationCallSettings.newBuilder();
      queryTeamFolderContentsSettings =
          PagedCallSettings.newBuilder(QUERY_TEAM_FOLDER_CONTENTS_PAGE_STR_FACT);
      searchTeamFoldersSettings = PagedCallSettings.newBuilder(SEARCH_TEAM_FOLDERS_PAGE_STR_FACT);
      getFolderSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      createFolderSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      updateFolderSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      deleteFolderSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      deleteFolderTreeSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      deleteFolderTreeOperationSettings = OperationCallSettings.newBuilder();
      queryFolderContentsSettings =
          PagedCallSettings.newBuilder(QUERY_FOLDER_CONTENTS_PAGE_STR_FACT);
      queryUserRootContentsSettings =
          PagedCallSettings.newBuilder(QUERY_USER_ROOT_CONTENTS_PAGE_STR_FACT);
      moveFolderSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      moveFolderOperationSettings = OperationCallSettings.newBuilder();
      listRepositoriesSettings = PagedCallSettings.newBuilder(LIST_REPOSITORIES_PAGE_STR_FACT);
      getRepositorySettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      createRepositorySettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      updateRepositorySettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      deleteRepositorySettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      deleteRepositoryLongRunningSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      deleteRepositoryLongRunningOperationSettings = OperationCallSettings.newBuilder();
      moveRepositorySettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      moveRepositoryOperationSettings = OperationCallSettings.newBuilder();
      commitRepositoryChangesSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      readRepositoryFileSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      queryRepositoryDirectoryContentsSettings =
          PagedCallSettings.newBuilder(QUERY_REPOSITORY_DIRECTORY_CONTENTS_PAGE_STR_FACT);
      fetchRepositoryHistorySettings =
          PagedCallSettings.newBuilder(FETCH_REPOSITORY_HISTORY_PAGE_STR_FACT);
      computeRepositoryAccessTokenStatusSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      fetchRemoteBranchesSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      listWorkspacesSettings = PagedCallSettings.newBuilder(LIST_WORKSPACES_PAGE_STR_FACT);
      getWorkspaceSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      createWorkspaceSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      createWorkspaceLongRunningSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      createWorkspaceLongRunningOperationSettings = OperationCallSettings.newBuilder();
      deleteWorkspaceSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      installNpmPackagesSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      pullGitCommitsSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      syncWorkspaceRefsSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      fetchWorkspaceBranchesSettings =
          PagedCallSettings.newBuilder(FETCH_WORKSPACE_BRANCHES_PAGE_STR_FACT);
      deleteBranchSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      checkoutWorkspaceBranchSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      fetchCurrentWorkspaceBranchSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      pushGitCommitsSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      fetchFileGitStatusesSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      fetchGitAheadBehindSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      fetchWorkspaceHistorySettings =
          PagedCallSettings.newBuilder(FETCH_WORKSPACE_HISTORY_PAGE_STR_FACT);
      commitWorkspaceChangesSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      resetWorkspaceChangesSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      fetchFileDiffSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      queryDirectoryContentsSettings =
          PagedCallSettings.newBuilder(QUERY_DIRECTORY_CONTENTS_PAGE_STR_FACT);
      searchFilesSettings = PagedCallSettings.newBuilder(SEARCH_FILES_PAGE_STR_FACT);
      makeDirectorySettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      removeDirectorySettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      moveDirectorySettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      readFileSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      removeFileSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      moveFileSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      writeFileSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      listReleaseConfigsSettings = PagedCallSettings.newBuilder(LIST_RELEASE_CONFIGS_PAGE_STR_FACT);
      getReleaseConfigSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      createReleaseConfigSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      updateReleaseConfigSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      deleteReleaseConfigSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      listCompilationResultsSettings =
          PagedCallSettings.newBuilder(LIST_COMPILATION_RESULTS_PAGE_STR_FACT);
      getCompilationResultSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      createCompilationResultSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      createCompilationResultLongRunningSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      createCompilationResultLongRunningOperationSettings = OperationCallSettings.newBuilder();
      queryCompilationResultActionsSettings =
          PagedCallSettings.newBuilder(QUERY_COMPILATION_RESULT_ACTIONS_PAGE_STR_FACT);
      listWorkflowConfigsSettings =
          PagedCallSettings.newBuilder(LIST_WORKFLOW_CONFIGS_PAGE_STR_FACT);
      getWorkflowConfigSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      createWorkflowConfigSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      updateWorkflowConfigSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      deleteWorkflowConfigSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      listWorkflowInvocationsSettings =
          PagedCallSettings.newBuilder(LIST_WORKFLOW_INVOCATIONS_PAGE_STR_FACT);
      getWorkflowInvocationSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      createWorkflowInvocationSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      deleteWorkflowInvocationSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      cancelWorkflowInvocationSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      queryWorkflowInvocationActionsSettings =
          PagedCallSettings.newBuilder(QUERY_WORKFLOW_INVOCATION_ACTIONS_PAGE_STR_FACT);
      getConfigSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      updateConfigSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      getIamPolicySettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      setIamPolicySettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      testIamPermissionsSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      listLocationsSettings = PagedCallSettings.newBuilder(LIST_LOCATIONS_PAGE_STR_FACT);
      getLocationSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();

      unaryMethodSettingsBuilders =
          ImmutableList.<UnaryCallSettings.Builder<?, ?>>of(
              getTeamFolderSettings,
              createTeamFolderSettings,
              updateTeamFolderSettings,
              deleteTeamFolderSettings,
              deleteTeamFolderTreeSettings,
              queryTeamFolderContentsSettings,
              searchTeamFoldersSettings,
              getFolderSettings,
              createFolderSettings,
              updateFolderSettings,
              deleteFolderSettings,
              deleteFolderTreeSettings,
              queryFolderContentsSettings,
              queryUserRootContentsSettings,
              moveFolderSettings,
              listRepositoriesSettings,
              getRepositorySettings,
              createRepositorySettings,
              updateRepositorySettings,
              deleteRepositorySettings,
              deleteRepositoryLongRunningSettings,
              moveRepositorySettings,
              commitRepositoryChangesSettings,
              readRepositoryFileSettings,
              queryRepositoryDirectoryContentsSettings,
              fetchRepositoryHistorySettings,
              computeRepositoryAccessTokenStatusSettings,
              fetchRemoteBranchesSettings,
              listWorkspacesSettings,
              getWorkspaceSettings,
              createWorkspaceSettings,
              createWorkspaceLongRunningSettings,
              deleteWorkspaceSettings,
              installNpmPackagesSettings,
              pullGitCommitsSettings,
              syncWorkspaceRefsSettings,
              fetchWorkspaceBranchesSettings,
              deleteBranchSettings,
              checkoutWorkspaceBranchSettings,
              fetchCurrentWorkspaceBranchSettings,
              pushGitCommitsSettings,
              fetchFileGitStatusesSettings,
              fetchGitAheadBehindSettings,
              fetchWorkspaceHistorySettings,
              commitWorkspaceChangesSettings,
              resetWorkspaceChangesSettings,
              fetchFileDiffSettings,
              queryDirectoryContentsSettings,
              searchFilesSettings,
              makeDirectorySettings,
              removeDirectorySettings,
              moveDirectorySettings,
              readFileSettings,
              removeFileSettings,
              moveFileSettings,
              writeFileSettings,
              listReleaseConfigsSettings,
              getReleaseConfigSettings,
              createReleaseConfigSettings,
              updateReleaseConfigSettings,
              deleteReleaseConfigSettings,
              listCompilationResultsSettings,
              getCompilationResultSettings,
              createCompilationResultSettings,
              createCompilationResultLongRunningSettings,
              queryCompilationResultActionsSettings,
              listWorkflowConfigsSettings,
              getWorkflowConfigSettings,
              createWorkflowConfigSettings,
              updateWorkflowConfigSettings,
              deleteWorkflowConfigSettings,
              listWorkflowInvocationsSettings,
              getWorkflowInvocationSettings,
              createWorkflowInvocationSettings,
              deleteWorkflowInvocationSettings,
              cancelWorkflowInvocationSettings,
              queryWorkflowInvocationActionsSettings,
              getConfigSettings,
              updateConfigSettings,
              getIamPolicySettings,
              setIamPolicySettings,
              testIamPermissionsSettings,
              listLocationsSettings,
              getLocationSettings);
      initDefaults(this);
    }

    protected Builder(DataformStubSettings settings) {
      super(settings);

      getTeamFolderSettings = settings.getTeamFolderSettings.toBuilder();
      createTeamFolderSettings = settings.createTeamFolderSettings.toBuilder();
      updateTeamFolderSettings = settings.updateTeamFolderSettings.toBuilder();
      deleteTeamFolderSettings = settings.deleteTeamFolderSettings.toBuilder();
      deleteTeamFolderTreeSettings = settings.deleteTeamFolderTreeSettings.toBuilder();
      deleteTeamFolderTreeOperationSettings =
          settings.deleteTeamFolderTreeOperationSettings.toBuilder();
      queryTeamFolderContentsSettings = settings.queryTeamFolderContentsSettings.toBuilder();
      searchTeamFoldersSettings = settings.searchTeamFoldersSettings.toBuilder();
      getFolderSettings = settings.getFolderSettings.toBuilder();
      createFolderSettings = settings.createFolderSettings.toBuilder();
      updateFolderSettings = settings.updateFolderSettings.toBuilder();
      deleteFolderSettings = settings.deleteFolderSettings.toBuilder();
      deleteFolderTreeSettings = settings.deleteFolderTreeSettings.toBuilder();
      deleteFolderTreeOperationSettings = settings.deleteFolderTreeOperationSettings.toBuilder();
      queryFolderContentsSettings = settings.queryFolderContentsSettings.toBuilder();
      queryUserRootContentsSettings = settings.queryUserRootContentsSettings.toBuilder();
      moveFolderSettings = settings.moveFolderSettings.toBuilder();
      moveFolderOperationSettings = settings.moveFolderOperationSettings.toBuilder();
      listRepositoriesSettings = settings.listRepositoriesSettings.toBuilder();
      getRepositorySettings = settings.getRepositorySettings.toBuilder();
      createRepositorySettings = settings.createRepositorySettings.toBuilder();
      updateRepositorySettings = settings.updateRepositorySettings.toBuilder();
      deleteRepositorySettings = settings.deleteRepositorySettings.toBuilder();
      deleteRepositoryLongRunningSettings =
          settings.deleteRepositoryLongRunningSettings.toBuilder();
      deleteRepositoryLongRunningOperationSettings =
          settings.deleteRepositoryLongRunningOperationSettings.toBuilder();
      moveRepositorySettings = settings.moveRepositorySettings.toBuilder();
      moveRepositoryOperationSettings = settings.moveRepositoryOperationSettings.toBuilder();
      commitRepositoryChangesSettings = settings.commitRepositoryChangesSettings.toBuilder();
      readRepositoryFileSettings = settings.readRepositoryFileSettings.toBuilder();
      queryRepositoryDirectoryContentsSettings =
          settings.queryRepositoryDirectoryContentsSettings.toBuilder();
      fetchRepositoryHistorySettings = settings.fetchRepositoryHistorySettings.toBuilder();
      computeRepositoryAccessTokenStatusSettings =
          settings.computeRepositoryAccessTokenStatusSettings.toBuilder();
      fetchRemoteBranchesSettings = settings.fetchRemoteBranchesSettings.toBuilder();
      listWorkspacesSettings = settings.listWorkspacesSettings.toBuilder();
      getWorkspaceSettings = settings.getWorkspaceSettings.toBuilder();
      createWorkspaceSettings = settings.createWorkspaceSettings.toBuilder();
      createWorkspaceLongRunningSettings = settings.createWorkspaceLongRunningSettings.toBuilder();
      createWorkspaceLongRunningOperationSettings =
          settings.createWorkspaceLongRunningOperationSettings.toBuilder();
      deleteWorkspaceSettings = settings.deleteWorkspaceSettings.toBuilder();
      installNpmPackagesSettings = settings.installNpmPackagesSettings.toBuilder();
      pullGitCommitsSettings = settings.pullGitCommitsSettings.toBuilder();
      syncWorkspaceRefsSettings = settings.syncWorkspaceRefsSettings.toBuilder();
      fetchWorkspaceBranchesSettings = settings.fetchWorkspaceBranchesSettings.toBuilder();
      deleteBranchSettings = settings.deleteBranchSettings.toBuilder();
      checkoutWorkspaceBranchSettings = settings.checkoutWorkspaceBranchSettings.toBuilder();
      fetchCurrentWorkspaceBranchSettings =
          settings.fetchCurrentWorkspaceBranchSettings.toBuilder();
      pushGitCommitsSettings = settings.pushGitCommitsSettings.toBuilder();
      fetchFileGitStatusesSettings = settings.fetchFileGitStatusesSettings.toBuilder();
      fetchGitAheadBehindSettings = settings.fetchGitAheadBehindSettings.toBuilder();
      fetchWorkspaceHistorySettings = settings.fetchWorkspaceHistorySettings.toBuilder();
      commitWorkspaceChangesSettings = settings.commitWorkspaceChangesSettings.toBuilder();
      resetWorkspaceChangesSettings = settings.resetWorkspaceChangesSettings.toBuilder();
      fetchFileDiffSettings = settings.fetchFileDiffSettings.toBuilder();
      queryDirectoryContentsSettings = settings.queryDirectoryContentsSettings.toBuilder();
      searchFilesSettings = settings.searchFilesSettings.toBuilder();
      makeDirectorySettings = settings.makeDirectorySettings.toBuilder();
      removeDirectorySettings = settings.removeDirectorySettings.toBuilder();
      moveDirectorySettings = settings.moveDirectorySettings.toBuilder();
      readFileSettings = settings.readFileSettings.toBuilder();
      removeFileSettings = settings.removeFileSettings.toBuilder();
      moveFileSettings = settings.moveFileSettings.toBuilder();
      writeFileSettings = settings.writeFileSettings.toBuilder();
      listReleaseConfigsSettings = settings.listReleaseConfigsSettings.toBuilder();
      getReleaseConfigSettings = settings.getReleaseConfigSettings.toBuilder();
      createReleaseConfigSettings = settings.createReleaseConfigSettings.toBuilder();
      updateReleaseConfigSettings = settings.updateReleaseConfigSettings.toBuilder();
      deleteReleaseConfigSettings = settings.deleteReleaseConfigSettings.toBuilder();
      listCompilationResultsSettings = settings.listCompilationResultsSettings.toBuilder();
      getCompilationResultSettings = settings.getCompilationResultSettings.toBuilder();
      createCompilationResultSettings = settings.createCompilationResultSettings.toBuilder();
      createCompilationResultLongRunningSettings =
          settings.createCompilationResultLongRunningSettings.toBuilder();
      createCompilationResultLongRunningOperationSettings =
          settings.createCompilationResultLongRunningOperationSettings.toBuilder();
      queryCompilationResultActionsSettings =
          settings.queryCompilationResultActionsSettings.toBuilder();
      listWorkflowConfigsSettings = settings.listWorkflowConfigsSettings.toBuilder();
      getWorkflowConfigSettings = settings.getWorkflowConfigSettings.toBuilder();
      createWorkflowConfigSettings = settings.createWorkflowConfigSettings.toBuilder();
      updateWorkflowConfigSettings = settings.updateWorkflowConfigSettings.toBuilder();
      deleteWorkflowConfigSettings = settings.deleteWorkflowConfigSettings.toBuilder();
      listWorkflowInvocationsSettings = settings.listWorkflowInvocationsSettings.toBuilder();
      getWorkflowInvocationSettings = settings.getWorkflowInvocationSettings.toBuilder();
      createWorkflowInvocationSettings = settings.createWorkflowInvocationSettings.toBuilder();
      deleteWorkflowInvocationSettings = settings.deleteWorkflowInvocationSettings.toBuilder();
      cancelWorkflowInvocationSettings = settings.cancelWorkflowInvocationSettings.toBuilder();
      queryWorkflowInvocationActionsSettings =
          settings.queryWorkflowInvocationActionsSettings.toBuilder();
      getConfigSettings = settings.getConfigSettings.toBuilder();
      updateConfigSettings = settings.updateConfigSettings.toBuilder();
      getIamPolicySettings = settings.getIamPolicySettings.toBuilder();
      setIamPolicySettings = settings.setIamPolicySettings.toBuilder();
      testIamPermissionsSettings = settings.testIamPermissionsSettings.toBuilder();
      listLocationsSettings = settings.listLocationsSettings.toBuilder();
      getLocationSettings = settings.getLocationSettings.toBuilder();

      unaryMethodSettingsBuilders =
          ImmutableList.<UnaryCallSettings.Builder<?, ?>>of(
              getTeamFolderSettings,
              createTeamFolderSettings,
              updateTeamFolderSettings,
              deleteTeamFolderSettings,
              deleteTeamFolderTreeSettings,
              queryTeamFolderContentsSettings,
              searchTeamFoldersSettings,
              getFolderSettings,
              createFolderSettings,
              updateFolderSettings,
              deleteFolderSettings,
              deleteFolderTreeSettings,
              queryFolderContentsSettings,
              queryUserRootContentsSettings,
              moveFolderSettings,
              listRepositoriesSettings,
              getRepositorySettings,
              createRepositorySettings,
              updateRepositorySettings,
              deleteRepositorySettings,
              deleteRepositoryLongRunningSettings,
              moveRepositorySettings,
              commitRepositoryChangesSettings,
              readRepositoryFileSettings,
              queryRepositoryDirectoryContentsSettings,
              fetchRepositoryHistorySettings,
              computeRepositoryAccessTokenStatusSettings,
              fetchRemoteBranchesSettings,
              listWorkspacesSettings,
              getWorkspaceSettings,
              createWorkspaceSettings,
              createWorkspaceLongRunningSettings,
              deleteWorkspaceSettings,
              installNpmPackagesSettings,
              pullGitCommitsSettings,
              syncWorkspaceRefsSettings,
              fetchWorkspaceBranchesSettings,
              deleteBranchSettings,
              checkoutWorkspaceBranchSettings,
              fetchCurrentWorkspaceBranchSettings,
              pushGitCommitsSettings,
              fetchFileGitStatusesSettings,
              fetchGitAheadBehindSettings,
              fetchWorkspaceHistorySettings,
              commitWorkspaceChangesSettings,
              resetWorkspaceChangesSettings,
              fetchFileDiffSettings,
              queryDirectoryContentsSettings,
              searchFilesSettings,
              makeDirectorySettings,
              removeDirectorySettings,
              moveDirectorySettings,
              readFileSettings,
              removeFileSettings,
              moveFileSettings,
              writeFileSettings,
              listReleaseConfigsSettings,
              getReleaseConfigSettings,
              createReleaseConfigSettings,
              updateReleaseConfigSettings,
              deleteReleaseConfigSettings,
              listCompilationResultsSettings,
              getCompilationResultSettings,
              createCompilationResultSettings,
              createCompilationResultLongRunningSettings,
              queryCompilationResultActionsSettings,
              listWorkflowConfigsSettings,
              getWorkflowConfigSettings,
              createWorkflowConfigSettings,
              updateWorkflowConfigSettings,
              deleteWorkflowConfigSettings,
              listWorkflowInvocationsSettings,
              getWorkflowInvocationSettings,
              createWorkflowInvocationSettings,
              deleteWorkflowInvocationSettings,
              cancelWorkflowInvocationSettings,
              queryWorkflowInvocationActionsSettings,
              getConfigSettings,
              updateConfigSettings,
              getIamPolicySettings,
              setIamPolicySettings,
              testIamPermissionsSettings,
              listLocationsSettings,
              getLocationSettings);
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
          .getTeamFolderSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .createTeamFolderSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .updateTeamFolderSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .deleteTeamFolderSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .deleteTeamFolderTreeSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .queryTeamFolderContentsSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .searchTeamFoldersSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .getFolderSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .createFolderSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .updateFolderSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .deleteFolderSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .deleteFolderTreeSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .queryFolderContentsSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .queryUserRootContentsSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .moveFolderSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .listRepositoriesSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .getRepositorySettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .createRepositorySettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .updateRepositorySettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .deleteRepositorySettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .deleteRepositoryLongRunningSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .moveRepositorySettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .commitRepositoryChangesSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .readRepositoryFileSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .queryRepositoryDirectoryContentsSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .fetchRepositoryHistorySettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .computeRepositoryAccessTokenStatusSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .fetchRemoteBranchesSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .listWorkspacesSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .getWorkspaceSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .createWorkspaceSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .createWorkspaceLongRunningSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .deleteWorkspaceSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .installNpmPackagesSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .pullGitCommitsSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .syncWorkspaceRefsSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .fetchWorkspaceBranchesSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .deleteBranchSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .checkoutWorkspaceBranchSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .fetchCurrentWorkspaceBranchSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .pushGitCommitsSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .fetchFileGitStatusesSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .fetchGitAheadBehindSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .fetchWorkspaceHistorySettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .commitWorkspaceChangesSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .resetWorkspaceChangesSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .fetchFileDiffSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .queryDirectoryContentsSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .searchFilesSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .makeDirectorySettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .removeDirectorySettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .moveDirectorySettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .readFileSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .removeFileSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .moveFileSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .writeFileSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .listReleaseConfigsSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .getReleaseConfigSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .createReleaseConfigSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .updateReleaseConfigSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .deleteReleaseConfigSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .listCompilationResultsSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .getCompilationResultSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .createCompilationResultSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .createCompilationResultLongRunningSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .queryCompilationResultActionsSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .listWorkflowConfigsSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .getWorkflowConfigSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .createWorkflowConfigSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .updateWorkflowConfigSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .deleteWorkflowConfigSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .listWorkflowInvocationsSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .getWorkflowInvocationSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .createWorkflowInvocationSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .deleteWorkflowInvocationSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .cancelWorkflowInvocationSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .queryWorkflowInvocationActionsSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .getConfigSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .updateConfigSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .getIamPolicySettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .setIamPolicySettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .testIamPermissionsSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .listLocationsSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .getLocationSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .deleteTeamFolderTreeOperationSettings()
          .setInitialCallSettings(
              UnaryCallSettings
                  .<DeleteTeamFolderTreeRequest, OperationSnapshot>newUnaryCallSettingsBuilder()
                  .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
                  .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"))
                  .build())
          .setResponseTransformer(
              ProtoOperationTransformers.ResponseTransformer.create(Empty.class))
          .setMetadataTransformer(
              ProtoOperationTransformers.MetadataTransformer.create(DeleteFolderTreeMetadata.class))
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
          .deleteFolderTreeOperationSettings()
          .setInitialCallSettings(
              UnaryCallSettings
                  .<DeleteFolderTreeRequest, OperationSnapshot>newUnaryCallSettingsBuilder()
                  .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
                  .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"))
                  .build())
          .setResponseTransformer(
              ProtoOperationTransformers.ResponseTransformer.create(Empty.class))
          .setMetadataTransformer(
              ProtoOperationTransformers.MetadataTransformer.create(DeleteFolderTreeMetadata.class))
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
          .moveFolderOperationSettings()
          .setInitialCallSettings(
              UnaryCallSettings.<MoveFolderRequest, OperationSnapshot>newUnaryCallSettingsBuilder()
                  .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
                  .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"))
                  .build())
          .setResponseTransformer(
              ProtoOperationTransformers.ResponseTransformer.create(Empty.class))
          .setMetadataTransformer(
              ProtoOperationTransformers.MetadataTransformer.create(MoveFolderMetadata.class))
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
          .deleteRepositoryLongRunningOperationSettings()
          .setInitialCallSettings(
              UnaryCallSettings
                  .<DeleteRepositoryLongRunningRequest, OperationSnapshot>
                      newUnaryCallSettingsBuilder()
                  .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
                  .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"))
                  .build())
          .setResponseTransformer(
              ProtoOperationTransformers.ResponseTransformer.create(
                  DeleteRepositoryLongRunningResponse.class))
          .setMetadataTransformer(
              ProtoOperationTransformers.MetadataTransformer.create(
                  DeleteRepositoryLongRunningMetadata.class))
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
          .moveRepositoryOperationSettings()
          .setInitialCallSettings(
              UnaryCallSettings
                  .<MoveRepositoryRequest, OperationSnapshot>newUnaryCallSettingsBuilder()
                  .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
                  .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"))
                  .build())
          .setResponseTransformer(
              ProtoOperationTransformers.ResponseTransformer.create(Empty.class))
          .setMetadataTransformer(
              ProtoOperationTransformers.MetadataTransformer.create(MoveRepositoryMetadata.class))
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
          .createWorkspaceLongRunningOperationSettings()
          .setInitialCallSettings(
              UnaryCallSettings
                  .<CreateWorkspaceRequest, OperationSnapshot>newUnaryCallSettingsBuilder()
                  .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
                  .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"))
                  .build())
          .setResponseTransformer(
              ProtoOperationTransformers.ResponseTransformer.create(Workspace.class))
          .setMetadataTransformer(
              ProtoOperationTransformers.MetadataTransformer.create(CreateWorkspaceMetadata.class))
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
          .createCompilationResultLongRunningOperationSettings()
          .setInitialCallSettings(
              UnaryCallSettings
                  .<CreateCompilationResultRequest, OperationSnapshot>newUnaryCallSettingsBuilder()
                  .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
                  .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"))
                  .build())
          .setResponseTransformer(
              ProtoOperationTransformers.ResponseTransformer.create(CompilationResult.class))
          .setMetadataTransformer(
              ProtoOperationTransformers.MetadataTransformer.create(
                  CreateCompilationResultMetadata.class))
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

    /** Returns the builder for the settings used for calls to getTeamFolder. */
    public UnaryCallSettings.Builder<GetTeamFolderRequest, TeamFolder> getTeamFolderSettings() {
      return getTeamFolderSettings;
    }

    /** Returns the builder for the settings used for calls to createTeamFolder. */
    public UnaryCallSettings.Builder<CreateTeamFolderRequest, TeamFolder>
        createTeamFolderSettings() {
      return createTeamFolderSettings;
    }

    /** Returns the builder for the settings used for calls to updateTeamFolder. */
    public UnaryCallSettings.Builder<UpdateTeamFolderRequest, TeamFolder>
        updateTeamFolderSettings() {
      return updateTeamFolderSettings;
    }

    /** Returns the builder for the settings used for calls to deleteTeamFolder. */
    public UnaryCallSettings.Builder<DeleteTeamFolderRequest, Empty> deleteTeamFolderSettings() {
      return deleteTeamFolderSettings;
    }

    /** Returns the builder for the settings used for calls to deleteTeamFolderTree. */
    public UnaryCallSettings.Builder<DeleteTeamFolderTreeRequest, Operation>
        deleteTeamFolderTreeSettings() {
      return deleteTeamFolderTreeSettings;
    }

    /** Returns the builder for the settings used for calls to deleteTeamFolderTree. */
    public OperationCallSettings.Builder<
            DeleteTeamFolderTreeRequest, Empty, DeleteFolderTreeMetadata>
        deleteTeamFolderTreeOperationSettings() {
      return deleteTeamFolderTreeOperationSettings;
    }

    /** Returns the builder for the settings used for calls to queryTeamFolderContents. */
    public PagedCallSettings.Builder<
            QueryTeamFolderContentsRequest,
            QueryTeamFolderContentsResponse,
            QueryTeamFolderContentsPagedResponse>
        queryTeamFolderContentsSettings() {
      return queryTeamFolderContentsSettings;
    }

    /** Returns the builder for the settings used for calls to searchTeamFolders. */
    public PagedCallSettings.Builder<
            SearchTeamFoldersRequest, SearchTeamFoldersResponse, SearchTeamFoldersPagedResponse>
        searchTeamFoldersSettings() {
      return searchTeamFoldersSettings;
    }

    /** Returns the builder for the settings used for calls to getFolder. */
    public UnaryCallSettings.Builder<GetFolderRequest, Folder> getFolderSettings() {
      return getFolderSettings;
    }

    /** Returns the builder for the settings used for calls to createFolder. */
    public UnaryCallSettings.Builder<CreateFolderRequest, Folder> createFolderSettings() {
      return createFolderSettings;
    }

    /** Returns the builder for the settings used for calls to updateFolder. */
    public UnaryCallSettings.Builder<UpdateFolderRequest, Folder> updateFolderSettings() {
      return updateFolderSettings;
    }

    /** Returns the builder for the settings used for calls to deleteFolder. */
    public UnaryCallSettings.Builder<DeleteFolderRequest, Empty> deleteFolderSettings() {
      return deleteFolderSettings;
    }

    /** Returns the builder for the settings used for calls to deleteFolderTree. */
    public UnaryCallSettings.Builder<DeleteFolderTreeRequest, Operation>
        deleteFolderTreeSettings() {
      return deleteFolderTreeSettings;
    }

    /** Returns the builder for the settings used for calls to deleteFolderTree. */
    public OperationCallSettings.Builder<DeleteFolderTreeRequest, Empty, DeleteFolderTreeMetadata>
        deleteFolderTreeOperationSettings() {
      return deleteFolderTreeOperationSettings;
    }

    /** Returns the builder for the settings used for calls to queryFolderContents. */
    public PagedCallSettings.Builder<
            QueryFolderContentsRequest,
            QueryFolderContentsResponse,
            QueryFolderContentsPagedResponse>
        queryFolderContentsSettings() {
      return queryFolderContentsSettings;
    }

    /** Returns the builder for the settings used for calls to queryUserRootContents. */
    public PagedCallSettings.Builder<
            QueryUserRootContentsRequest,
            QueryUserRootContentsResponse,
            QueryUserRootContentsPagedResponse>
        queryUserRootContentsSettings() {
      return queryUserRootContentsSettings;
    }

    /** Returns the builder for the settings used for calls to moveFolder. */
    public UnaryCallSettings.Builder<MoveFolderRequest, Operation> moveFolderSettings() {
      return moveFolderSettings;
    }

    /** Returns the builder for the settings used for calls to moveFolder. */
    public OperationCallSettings.Builder<MoveFolderRequest, Empty, MoveFolderMetadata>
        moveFolderOperationSettings() {
      return moveFolderOperationSettings;
    }

    /** Returns the builder for the settings used for calls to listRepositories. */
    public PagedCallSettings.Builder<
            ListRepositoriesRequest, ListRepositoriesResponse, ListRepositoriesPagedResponse>
        listRepositoriesSettings() {
      return listRepositoriesSettings;
    }

    /** Returns the builder for the settings used for calls to getRepository. */
    public UnaryCallSettings.Builder<GetRepositoryRequest, Repository> getRepositorySettings() {
      return getRepositorySettings;
    }

    /** Returns the builder for the settings used for calls to createRepository. */
    public UnaryCallSettings.Builder<CreateRepositoryRequest, Repository>
        createRepositorySettings() {
      return createRepositorySettings;
    }

    /** Returns the builder for the settings used for calls to updateRepository. */
    public UnaryCallSettings.Builder<UpdateRepositoryRequest, Repository>
        updateRepositorySettings() {
      return updateRepositorySettings;
    }

    /** Returns the builder for the settings used for calls to deleteRepository. */
    public UnaryCallSettings.Builder<DeleteRepositoryRequest, Empty> deleteRepositorySettings() {
      return deleteRepositorySettings;
    }

    /** Returns the builder for the settings used for calls to deleteRepositoryLongRunning. */
    public UnaryCallSettings.Builder<DeleteRepositoryLongRunningRequest, Operation>
        deleteRepositoryLongRunningSettings() {
      return deleteRepositoryLongRunningSettings;
    }

    /** Returns the builder for the settings used for calls to deleteRepositoryLongRunning. */
    public OperationCallSettings.Builder<
            DeleteRepositoryLongRunningRequest,
            DeleteRepositoryLongRunningResponse,
            DeleteRepositoryLongRunningMetadata>
        deleteRepositoryLongRunningOperationSettings() {
      return deleteRepositoryLongRunningOperationSettings;
    }

    /** Returns the builder for the settings used for calls to moveRepository. */
    public UnaryCallSettings.Builder<MoveRepositoryRequest, Operation> moveRepositorySettings() {
      return moveRepositorySettings;
    }

    /** Returns the builder for the settings used for calls to moveRepository. */
    public OperationCallSettings.Builder<MoveRepositoryRequest, Empty, MoveRepositoryMetadata>
        moveRepositoryOperationSettings() {
      return moveRepositoryOperationSettings;
    }

    /** Returns the builder for the settings used for calls to commitRepositoryChanges. */
    public UnaryCallSettings.Builder<
            CommitRepositoryChangesRequest, CommitRepositoryChangesResponse>
        commitRepositoryChangesSettings() {
      return commitRepositoryChangesSettings;
    }

    /** Returns the builder for the settings used for calls to readRepositoryFile. */
    public UnaryCallSettings.Builder<ReadRepositoryFileRequest, ReadRepositoryFileResponse>
        readRepositoryFileSettings() {
      return readRepositoryFileSettings;
    }

    /** Returns the builder for the settings used for calls to queryRepositoryDirectoryContents. */
    public PagedCallSettings.Builder<
            QueryRepositoryDirectoryContentsRequest,
            QueryRepositoryDirectoryContentsResponse,
            QueryRepositoryDirectoryContentsPagedResponse>
        queryRepositoryDirectoryContentsSettings() {
      return queryRepositoryDirectoryContentsSettings;
    }

    /** Returns the builder for the settings used for calls to fetchRepositoryHistory. */
    public PagedCallSettings.Builder<
            FetchRepositoryHistoryRequest,
            FetchRepositoryHistoryResponse,
            FetchRepositoryHistoryPagedResponse>
        fetchRepositoryHistorySettings() {
      return fetchRepositoryHistorySettings;
    }

    /**
     * Returns the builder for the settings used for calls to computeRepositoryAccessTokenStatus.
     */
    public UnaryCallSettings.Builder<
            ComputeRepositoryAccessTokenStatusRequest, ComputeRepositoryAccessTokenStatusResponse>
        computeRepositoryAccessTokenStatusSettings() {
      return computeRepositoryAccessTokenStatusSettings;
    }

    /** Returns the builder for the settings used for calls to fetchRemoteBranches. */
    public UnaryCallSettings.Builder<FetchRemoteBranchesRequest, FetchRemoteBranchesResponse>
        fetchRemoteBranchesSettings() {
      return fetchRemoteBranchesSettings;
    }

    /** Returns the builder for the settings used for calls to listWorkspaces. */
    public PagedCallSettings.Builder<
            ListWorkspacesRequest, ListWorkspacesResponse, ListWorkspacesPagedResponse>
        listWorkspacesSettings() {
      return listWorkspacesSettings;
    }

    /** Returns the builder for the settings used for calls to getWorkspace. */
    public UnaryCallSettings.Builder<GetWorkspaceRequest, Workspace> getWorkspaceSettings() {
      return getWorkspaceSettings;
    }

    /** Returns the builder for the settings used for calls to createWorkspace. */
    public UnaryCallSettings.Builder<CreateWorkspaceRequest, Workspace> createWorkspaceSettings() {
      return createWorkspaceSettings;
    }

    /** Returns the builder for the settings used for calls to createWorkspaceLongRunning. */
    public UnaryCallSettings.Builder<CreateWorkspaceRequest, Operation>
        createWorkspaceLongRunningSettings() {
      return createWorkspaceLongRunningSettings;
    }

    /** Returns the builder for the settings used for calls to createWorkspaceLongRunning. */
    public OperationCallSettings.Builder<CreateWorkspaceRequest, Workspace, CreateWorkspaceMetadata>
        createWorkspaceLongRunningOperationSettings() {
      return createWorkspaceLongRunningOperationSettings;
    }

    /** Returns the builder for the settings used for calls to deleteWorkspace. */
    public UnaryCallSettings.Builder<DeleteWorkspaceRequest, Empty> deleteWorkspaceSettings() {
      return deleteWorkspaceSettings;
    }

    /** Returns the builder for the settings used for calls to installNpmPackages. */
    public UnaryCallSettings.Builder<InstallNpmPackagesRequest, InstallNpmPackagesResponse>
        installNpmPackagesSettings() {
      return installNpmPackagesSettings;
    }

    /** Returns the builder for the settings used for calls to pullGitCommits. */
    public UnaryCallSettings.Builder<PullGitCommitsRequest, PullGitCommitsResponse>
        pullGitCommitsSettings() {
      return pullGitCommitsSettings;
    }

    /** Returns the builder for the settings used for calls to syncWorkspaceRefs. */
    public UnaryCallSettings.Builder<SyncWorkspaceRefsRequest, SyncWorkspaceRefsResponse>
        syncWorkspaceRefsSettings() {
      return syncWorkspaceRefsSettings;
    }

    /** Returns the builder for the settings used for calls to fetchWorkspaceBranches. */
    public PagedCallSettings.Builder<
            FetchWorkspaceBranchesRequest,
            FetchWorkspaceBranchesResponse,
            FetchWorkspaceBranchesPagedResponse>
        fetchWorkspaceBranchesSettings() {
      return fetchWorkspaceBranchesSettings;
    }

    /** Returns the builder for the settings used for calls to deleteBranch. */
    public UnaryCallSettings.Builder<DeleteBranchRequest, DeleteBranchResponse>
        deleteBranchSettings() {
      return deleteBranchSettings;
    }

    /** Returns the builder for the settings used for calls to checkoutWorkspaceBranch. */
    public UnaryCallSettings.Builder<CheckoutWorkspaceBranchRequest, Empty>
        checkoutWorkspaceBranchSettings() {
      return checkoutWorkspaceBranchSettings;
    }

    /** Returns the builder for the settings used for calls to fetchCurrentWorkspaceBranch. */
    public UnaryCallSettings.Builder<
            FetchCurrentWorkspaceBranchRequest, FetchCurrentWorkspaceBranchResponse>
        fetchCurrentWorkspaceBranchSettings() {
      return fetchCurrentWorkspaceBranchSettings;
    }

    /** Returns the builder for the settings used for calls to pushGitCommits. */
    public UnaryCallSettings.Builder<PushGitCommitsRequest, PushGitCommitsResponse>
        pushGitCommitsSettings() {
      return pushGitCommitsSettings;
    }

    /** Returns the builder for the settings used for calls to fetchFileGitStatuses. */
    public UnaryCallSettings.Builder<FetchFileGitStatusesRequest, FetchFileGitStatusesResponse>
        fetchFileGitStatusesSettings() {
      return fetchFileGitStatusesSettings;
    }

    /** Returns the builder for the settings used for calls to fetchGitAheadBehind. */
    public UnaryCallSettings.Builder<FetchGitAheadBehindRequest, FetchGitAheadBehindResponse>
        fetchGitAheadBehindSettings() {
      return fetchGitAheadBehindSettings;
    }

    /** Returns the builder for the settings used for calls to fetchWorkspaceHistory. */
    public PagedCallSettings.Builder<
            FetchWorkspaceHistoryRequest,
            FetchWorkspaceHistoryResponse,
            FetchWorkspaceHistoryPagedResponse>
        fetchWorkspaceHistorySettings() {
      return fetchWorkspaceHistorySettings;
    }

    /** Returns the builder for the settings used for calls to commitWorkspaceChanges. */
    public UnaryCallSettings.Builder<CommitWorkspaceChangesRequest, CommitWorkspaceChangesResponse>
        commitWorkspaceChangesSettings() {
      return commitWorkspaceChangesSettings;
    }

    /** Returns the builder for the settings used for calls to resetWorkspaceChanges. */
    public UnaryCallSettings.Builder<ResetWorkspaceChangesRequest, ResetWorkspaceChangesResponse>
        resetWorkspaceChangesSettings() {
      return resetWorkspaceChangesSettings;
    }

    /** Returns the builder for the settings used for calls to fetchFileDiff. */
    public UnaryCallSettings.Builder<FetchFileDiffRequest, FetchFileDiffResponse>
        fetchFileDiffSettings() {
      return fetchFileDiffSettings;
    }

    /** Returns the builder for the settings used for calls to queryDirectoryContents. */
    public PagedCallSettings.Builder<
            QueryDirectoryContentsRequest,
            QueryDirectoryContentsResponse,
            QueryDirectoryContentsPagedResponse>
        queryDirectoryContentsSettings() {
      return queryDirectoryContentsSettings;
    }

    /** Returns the builder for the settings used for calls to searchFiles. */
    public PagedCallSettings.Builder<
            SearchFilesRequest, SearchFilesResponse, SearchFilesPagedResponse>
        searchFilesSettings() {
      return searchFilesSettings;
    }

    /** Returns the builder for the settings used for calls to makeDirectory. */
    public UnaryCallSettings.Builder<MakeDirectoryRequest, MakeDirectoryResponse>
        makeDirectorySettings() {
      return makeDirectorySettings;
    }

    /** Returns the builder for the settings used for calls to removeDirectory. */
    public UnaryCallSettings.Builder<RemoveDirectoryRequest, RemoveDirectoryResponse>
        removeDirectorySettings() {
      return removeDirectorySettings;
    }

    /** Returns the builder for the settings used for calls to moveDirectory. */
    public UnaryCallSettings.Builder<MoveDirectoryRequest, MoveDirectoryResponse>
        moveDirectorySettings() {
      return moveDirectorySettings;
    }

    /** Returns the builder for the settings used for calls to readFile. */
    public UnaryCallSettings.Builder<ReadFileRequest, ReadFileResponse> readFileSettings() {
      return readFileSettings;
    }

    /** Returns the builder for the settings used for calls to removeFile. */
    public UnaryCallSettings.Builder<RemoveFileRequest, RemoveFileResponse> removeFileSettings() {
      return removeFileSettings;
    }

    /** Returns the builder for the settings used for calls to moveFile. */
    public UnaryCallSettings.Builder<MoveFileRequest, MoveFileResponse> moveFileSettings() {
      return moveFileSettings;
    }

    /** Returns the builder for the settings used for calls to writeFile. */
    public UnaryCallSettings.Builder<WriteFileRequest, WriteFileResponse> writeFileSettings() {
      return writeFileSettings;
    }

    /** Returns the builder for the settings used for calls to listReleaseConfigs. */
    public PagedCallSettings.Builder<
            ListReleaseConfigsRequest, ListReleaseConfigsResponse, ListReleaseConfigsPagedResponse>
        listReleaseConfigsSettings() {
      return listReleaseConfigsSettings;
    }

    /** Returns the builder for the settings used for calls to getReleaseConfig. */
    public UnaryCallSettings.Builder<GetReleaseConfigRequest, ReleaseConfig>
        getReleaseConfigSettings() {
      return getReleaseConfigSettings;
    }

    /** Returns the builder for the settings used for calls to createReleaseConfig. */
    public UnaryCallSettings.Builder<CreateReleaseConfigRequest, ReleaseConfig>
        createReleaseConfigSettings() {
      return createReleaseConfigSettings;
    }

    /** Returns the builder for the settings used for calls to updateReleaseConfig. */
    public UnaryCallSettings.Builder<UpdateReleaseConfigRequest, ReleaseConfig>
        updateReleaseConfigSettings() {
      return updateReleaseConfigSettings;
    }

    /** Returns the builder for the settings used for calls to deleteReleaseConfig. */
    public UnaryCallSettings.Builder<DeleteReleaseConfigRequest, Empty>
        deleteReleaseConfigSettings() {
      return deleteReleaseConfigSettings;
    }

    /** Returns the builder for the settings used for calls to listCompilationResults. */
    public PagedCallSettings.Builder<
            ListCompilationResultsRequest,
            ListCompilationResultsResponse,
            ListCompilationResultsPagedResponse>
        listCompilationResultsSettings() {
      return listCompilationResultsSettings;
    }

    /** Returns the builder for the settings used for calls to getCompilationResult. */
    public UnaryCallSettings.Builder<GetCompilationResultRequest, CompilationResult>
        getCompilationResultSettings() {
      return getCompilationResultSettings;
    }

    /** Returns the builder for the settings used for calls to createCompilationResult. */
    public UnaryCallSettings.Builder<CreateCompilationResultRequest, CompilationResult>
        createCompilationResultSettings() {
      return createCompilationResultSettings;
    }

    /**
     * Returns the builder for the settings used for calls to createCompilationResultLongRunning.
     */
    public UnaryCallSettings.Builder<CreateCompilationResultRequest, Operation>
        createCompilationResultLongRunningSettings() {
      return createCompilationResultLongRunningSettings;
    }

    /**
     * Returns the builder for the settings used for calls to createCompilationResultLongRunning.
     */
    public OperationCallSettings.Builder<
            CreateCompilationResultRequest, CompilationResult, CreateCompilationResultMetadata>
        createCompilationResultLongRunningOperationSettings() {
      return createCompilationResultLongRunningOperationSettings;
    }

    /** Returns the builder for the settings used for calls to queryCompilationResultActions. */
    public PagedCallSettings.Builder<
            QueryCompilationResultActionsRequest,
            QueryCompilationResultActionsResponse,
            QueryCompilationResultActionsPagedResponse>
        queryCompilationResultActionsSettings() {
      return queryCompilationResultActionsSettings;
    }

    /** Returns the builder for the settings used for calls to listWorkflowConfigs. */
    public PagedCallSettings.Builder<
            ListWorkflowConfigsRequest,
            ListWorkflowConfigsResponse,
            ListWorkflowConfigsPagedResponse>
        listWorkflowConfigsSettings() {
      return listWorkflowConfigsSettings;
    }

    /** Returns the builder for the settings used for calls to getWorkflowConfig. */
    public UnaryCallSettings.Builder<GetWorkflowConfigRequest, WorkflowConfig>
        getWorkflowConfigSettings() {
      return getWorkflowConfigSettings;
    }

    /** Returns the builder for the settings used for calls to createWorkflowConfig. */
    public UnaryCallSettings.Builder<CreateWorkflowConfigRequest, WorkflowConfig>
        createWorkflowConfigSettings() {
      return createWorkflowConfigSettings;
    }

    /** Returns the builder for the settings used for calls to updateWorkflowConfig. */
    public UnaryCallSettings.Builder<UpdateWorkflowConfigRequest, WorkflowConfig>
        updateWorkflowConfigSettings() {
      return updateWorkflowConfigSettings;
    }

    /** Returns the builder for the settings used for calls to deleteWorkflowConfig. */
    public UnaryCallSettings.Builder<DeleteWorkflowConfigRequest, Empty>
        deleteWorkflowConfigSettings() {
      return deleteWorkflowConfigSettings;
    }

    /** Returns the builder for the settings used for calls to listWorkflowInvocations. */
    public PagedCallSettings.Builder<
            ListWorkflowInvocationsRequest,
            ListWorkflowInvocationsResponse,
            ListWorkflowInvocationsPagedResponse>
        listWorkflowInvocationsSettings() {
      return listWorkflowInvocationsSettings;
    }

    /** Returns the builder for the settings used for calls to getWorkflowInvocation. */
    public UnaryCallSettings.Builder<GetWorkflowInvocationRequest, WorkflowInvocation>
        getWorkflowInvocationSettings() {
      return getWorkflowInvocationSettings;
    }

    /** Returns the builder for the settings used for calls to createWorkflowInvocation. */
    public UnaryCallSettings.Builder<CreateWorkflowInvocationRequest, WorkflowInvocation>
        createWorkflowInvocationSettings() {
      return createWorkflowInvocationSettings;
    }

    /** Returns the builder for the settings used for calls to deleteWorkflowInvocation. */
    public UnaryCallSettings.Builder<DeleteWorkflowInvocationRequest, Empty>
        deleteWorkflowInvocationSettings() {
      return deleteWorkflowInvocationSettings;
    }

    /** Returns the builder for the settings used for calls to cancelWorkflowInvocation. */
    public UnaryCallSettings.Builder<
            CancelWorkflowInvocationRequest, CancelWorkflowInvocationResponse>
        cancelWorkflowInvocationSettings() {
      return cancelWorkflowInvocationSettings;
    }

    /** Returns the builder for the settings used for calls to queryWorkflowInvocationActions. */
    public PagedCallSettings.Builder<
            QueryWorkflowInvocationActionsRequest,
            QueryWorkflowInvocationActionsResponse,
            QueryWorkflowInvocationActionsPagedResponse>
        queryWorkflowInvocationActionsSettings() {
      return queryWorkflowInvocationActionsSettings;
    }

    /** Returns the builder for the settings used for calls to getConfig. */
    public UnaryCallSettings.Builder<GetConfigRequest, Config> getConfigSettings() {
      return getConfigSettings;
    }

    /** Returns the builder for the settings used for calls to updateConfig. */
    public UnaryCallSettings.Builder<UpdateConfigRequest, Config> updateConfigSettings() {
      return updateConfigSettings;
    }

    /** Returns the builder for the settings used for calls to getIamPolicy. */
    public UnaryCallSettings.Builder<GetIamPolicyRequest, Policy> getIamPolicySettings() {
      return getIamPolicySettings;
    }

    /** Returns the builder for the settings used for calls to setIamPolicy. */
    public UnaryCallSettings.Builder<SetIamPolicyRequest, Policy> setIamPolicySettings() {
      return setIamPolicySettings;
    }

    /** Returns the builder for the settings used for calls to testIamPermissions. */
    public UnaryCallSettings.Builder<TestIamPermissionsRequest, TestIamPermissionsResponse>
        testIamPermissionsSettings() {
      return testIamPermissionsSettings;
    }

    /** Returns the builder for the settings used for calls to listLocations. */
    public PagedCallSettings.Builder<
            ListLocationsRequest, ListLocationsResponse, ListLocationsPagedResponse>
        listLocationsSettings() {
      return listLocationsSettings;
    }

    /** Returns the builder for the settings used for calls to getLocation. */
    public UnaryCallSettings.Builder<GetLocationRequest, Location> getLocationSettings() {
      return getLocationSettings;
    }

    @Override
    public DataformStubSettings build() throws IOException {
      return new DataformStubSettings(this);
    }
  }
}

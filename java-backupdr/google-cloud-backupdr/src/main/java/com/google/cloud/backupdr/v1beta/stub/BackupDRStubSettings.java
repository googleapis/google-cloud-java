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

package com.google.cloud.backupdr.v1beta.stub;

import static com.google.cloud.backupdr.v1beta.BackupDRClient.FetchBackupPlanAssociationsForResourceTypePagedResponse;
import static com.google.cloud.backupdr.v1beta.BackupDRClient.FetchBackupsForResourceTypePagedResponse;
import static com.google.cloud.backupdr.v1beta.BackupDRClient.FetchDataSourceReferencesForResourceTypePagedResponse;
import static com.google.cloud.backupdr.v1beta.BackupDRClient.FetchUsableBackupVaultsPagedResponse;
import static com.google.cloud.backupdr.v1beta.BackupDRClient.ListAppliedAutoProtectionPoliciesPagedResponse;
import static com.google.cloud.backupdr.v1beta.BackupDRClient.ListAutoProtectionPoliciesPagedResponse;
import static com.google.cloud.backupdr.v1beta.BackupDRClient.ListAutoProtectionPolicyBindingsPagedResponse;
import static com.google.cloud.backupdr.v1beta.BackupDRClient.ListBackupPlanAssociationsPagedResponse;
import static com.google.cloud.backupdr.v1beta.BackupDRClient.ListBackupPlanRevisionsPagedResponse;
import static com.google.cloud.backupdr.v1beta.BackupDRClient.ListBackupPlansPagedResponse;
import static com.google.cloud.backupdr.v1beta.BackupDRClient.ListBackupVaultsPagedResponse;
import static com.google.cloud.backupdr.v1beta.BackupDRClient.ListBackupsPagedResponse;
import static com.google.cloud.backupdr.v1beta.BackupDRClient.ListBindingMatchingResourcesPagedResponse;
import static com.google.cloud.backupdr.v1beta.BackupDRClient.ListDataSourceReferencesPagedResponse;
import static com.google.cloud.backupdr.v1beta.BackupDRClient.ListDataSourcesPagedResponse;
import static com.google.cloud.backupdr.v1beta.BackupDRClient.ListLocationsPagedResponse;
import static com.google.cloud.backupdr.v1beta.BackupDRClient.ListManagementServersPagedResponse;
import static com.google.cloud.backupdr.v1beta.BackupDRClient.ListRestoreTemplateExecutionsPagedResponse;
import static com.google.cloud.backupdr.v1beta.BackupDRClient.ListRestoreTemplatesPagedResponse;
import static com.google.cloud.backupdr.v1beta.BackupDRClient.ListRestoreVerificationPlanAssociationsPagedResponse;
import static com.google.cloud.backupdr.v1beta.BackupDRClient.ListRestoreVerificationPlansPagedResponse;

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
import com.google.cloud.backupdr.v1beta.AppliedAutoProtectionPolicy;
import com.google.cloud.backupdr.v1beta.AutoProtectionPolicy;
import com.google.cloud.backupdr.v1beta.AutoProtectionPolicyBinding;
import com.google.cloud.backupdr.v1beta.Backup;
import com.google.cloud.backupdr.v1beta.BackupPlan;
import com.google.cloud.backupdr.v1beta.BackupPlanAssociation;
import com.google.cloud.backupdr.v1beta.BackupPlanRevision;
import com.google.cloud.backupdr.v1beta.BackupVault;
import com.google.cloud.backupdr.v1beta.BindingMatchingResource;
import com.google.cloud.backupdr.v1beta.CreateAutoProtectionPolicyBindingRequest;
import com.google.cloud.backupdr.v1beta.CreateAutoProtectionPolicyRequest;
import com.google.cloud.backupdr.v1beta.CreateBackupPlanAssociationRequest;
import com.google.cloud.backupdr.v1beta.CreateBackupPlanRequest;
import com.google.cloud.backupdr.v1beta.CreateBackupVaultRequest;
import com.google.cloud.backupdr.v1beta.CreateManagementServerRequest;
import com.google.cloud.backupdr.v1beta.CreateRestoreTemplateRequest;
import com.google.cloud.backupdr.v1beta.CreateRestoreVerificationPlanAssociationRequest;
import com.google.cloud.backupdr.v1beta.CreateRestoreVerificationPlanRequest;
import com.google.cloud.backupdr.v1beta.DataSource;
import com.google.cloud.backupdr.v1beta.DataSourceReference;
import com.google.cloud.backupdr.v1beta.DeleteAutoProtectionPolicyRequest;
import com.google.cloud.backupdr.v1beta.DeleteBackupPlanAssociationRequest;
import com.google.cloud.backupdr.v1beta.DeleteBackupPlanRequest;
import com.google.cloud.backupdr.v1beta.DeleteBackupRequest;
import com.google.cloud.backupdr.v1beta.DeleteBackupVaultRequest;
import com.google.cloud.backupdr.v1beta.DeleteManagementServerRequest;
import com.google.cloud.backupdr.v1beta.DeleteRestoreTemplateRequest;
import com.google.cloud.backupdr.v1beta.DeleteRestoreVerificationPlanAssociationRequest;
import com.google.cloud.backupdr.v1beta.DeleteRestoreVerificationPlanRequest;
import com.google.cloud.backupdr.v1beta.FetchBackupPlanAssociationsForResourceTypeRequest;
import com.google.cloud.backupdr.v1beta.FetchBackupPlanAssociationsForResourceTypeResponse;
import com.google.cloud.backupdr.v1beta.FetchBackupsForResourceTypeRequest;
import com.google.cloud.backupdr.v1beta.FetchBackupsForResourceTypeResponse;
import com.google.cloud.backupdr.v1beta.FetchDataSourceReferencesForResourceTypeRequest;
import com.google.cloud.backupdr.v1beta.FetchDataSourceReferencesForResourceTypeResponse;
import com.google.cloud.backupdr.v1beta.FetchUsableBackupVaultsRequest;
import com.google.cloud.backupdr.v1beta.FetchUsableBackupVaultsResponse;
import com.google.cloud.backupdr.v1beta.GetAutoProtectionPolicyBindingRequest;
import com.google.cloud.backupdr.v1beta.GetAutoProtectionPolicyRequest;
import com.google.cloud.backupdr.v1beta.GetBackupPlanAssociationRequest;
import com.google.cloud.backupdr.v1beta.GetBackupPlanRequest;
import com.google.cloud.backupdr.v1beta.GetBackupPlanRevisionRequest;
import com.google.cloud.backupdr.v1beta.GetBackupRequest;
import com.google.cloud.backupdr.v1beta.GetBackupVaultRequest;
import com.google.cloud.backupdr.v1beta.GetBindingMatchingResourceRequest;
import com.google.cloud.backupdr.v1beta.GetDataSourceReferenceRequest;
import com.google.cloud.backupdr.v1beta.GetDataSourceRequest;
import com.google.cloud.backupdr.v1beta.GetManagementServerRequest;
import com.google.cloud.backupdr.v1beta.GetRestoreTemplateExecutionRequest;
import com.google.cloud.backupdr.v1beta.GetRestoreTemplateRequest;
import com.google.cloud.backupdr.v1beta.GetRestoreVerificationPlanAssociationRequest;
import com.google.cloud.backupdr.v1beta.GetRestoreVerificationPlanRequest;
import com.google.cloud.backupdr.v1beta.InitializeServiceRequest;
import com.google.cloud.backupdr.v1beta.InitializeServiceResponse;
import com.google.cloud.backupdr.v1beta.InitiateDeleteAutoProtectionPolicyBindingRequest;
import com.google.cloud.backupdr.v1beta.ListAppliedAutoProtectionPoliciesRequest;
import com.google.cloud.backupdr.v1beta.ListAppliedAutoProtectionPoliciesResponse;
import com.google.cloud.backupdr.v1beta.ListAutoProtectionPoliciesRequest;
import com.google.cloud.backupdr.v1beta.ListAutoProtectionPoliciesResponse;
import com.google.cloud.backupdr.v1beta.ListAutoProtectionPolicyBindingsRequest;
import com.google.cloud.backupdr.v1beta.ListAutoProtectionPolicyBindingsResponse;
import com.google.cloud.backupdr.v1beta.ListBackupPlanAssociationsRequest;
import com.google.cloud.backupdr.v1beta.ListBackupPlanAssociationsResponse;
import com.google.cloud.backupdr.v1beta.ListBackupPlanRevisionsRequest;
import com.google.cloud.backupdr.v1beta.ListBackupPlanRevisionsResponse;
import com.google.cloud.backupdr.v1beta.ListBackupPlansRequest;
import com.google.cloud.backupdr.v1beta.ListBackupPlansResponse;
import com.google.cloud.backupdr.v1beta.ListBackupVaultsRequest;
import com.google.cloud.backupdr.v1beta.ListBackupVaultsResponse;
import com.google.cloud.backupdr.v1beta.ListBackupsRequest;
import com.google.cloud.backupdr.v1beta.ListBackupsResponse;
import com.google.cloud.backupdr.v1beta.ListBindingMatchingResourcesRequest;
import com.google.cloud.backupdr.v1beta.ListBindingMatchingResourcesResponse;
import com.google.cloud.backupdr.v1beta.ListDataSourceReferencesRequest;
import com.google.cloud.backupdr.v1beta.ListDataSourceReferencesResponse;
import com.google.cloud.backupdr.v1beta.ListDataSourcesRequest;
import com.google.cloud.backupdr.v1beta.ListDataSourcesResponse;
import com.google.cloud.backupdr.v1beta.ListManagementServersRequest;
import com.google.cloud.backupdr.v1beta.ListManagementServersResponse;
import com.google.cloud.backupdr.v1beta.ListRestoreTemplateExecutionsRequest;
import com.google.cloud.backupdr.v1beta.ListRestoreTemplateExecutionsResponse;
import com.google.cloud.backupdr.v1beta.ListRestoreTemplatesRequest;
import com.google.cloud.backupdr.v1beta.ListRestoreTemplatesResponse;
import com.google.cloud.backupdr.v1beta.ListRestoreVerificationPlanAssociationsRequest;
import com.google.cloud.backupdr.v1beta.ListRestoreVerificationPlanAssociationsResponse;
import com.google.cloud.backupdr.v1beta.ListRestoreVerificationPlansRequest;
import com.google.cloud.backupdr.v1beta.ListRestoreVerificationPlansResponse;
import com.google.cloud.backupdr.v1beta.ManagementServer;
import com.google.cloud.backupdr.v1beta.OperationMetadata;
import com.google.cloud.backupdr.v1beta.RestoreBackupRequest;
import com.google.cloud.backupdr.v1beta.RestoreBackupResponse;
import com.google.cloud.backupdr.v1beta.RestoreTemplate;
import com.google.cloud.backupdr.v1beta.RestoreTemplateExecution;
import com.google.cloud.backupdr.v1beta.RestoreVerificationPlan;
import com.google.cloud.backupdr.v1beta.RestoreVerificationPlanAssociation;
import com.google.cloud.backupdr.v1beta.RunRestoreTemplateRequest;
import com.google.cloud.backupdr.v1beta.RunRestoreTemplateResponse;
import com.google.cloud.backupdr.v1beta.TriggerBackupRequest;
import com.google.cloud.backupdr.v1beta.TriggerRestoreCleanupRequest;
import com.google.cloud.backupdr.v1beta.TriggerRestoreVerificationRequest;
import com.google.cloud.backupdr.v1beta.TriggerRestoreVerificationResponse;
import com.google.cloud.backupdr.v1beta.UpdateAutoProtectionPolicyRequest;
import com.google.cloud.backupdr.v1beta.UpdateBackupPlanAssociationRequest;
import com.google.cloud.backupdr.v1beta.UpdateBackupPlanRequest;
import com.google.cloud.backupdr.v1beta.UpdateBackupRequest;
import com.google.cloud.backupdr.v1beta.UpdateBackupVaultRequest;
import com.google.cloud.backupdr.v1beta.UpdateDataSourceRequest;
import com.google.cloud.backupdr.v1beta.UpdateRestoreTemplateRequest;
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
 * Settings class to configure an instance of {@link BackupDRStub}.
 *
 * <p>The default instance has everything set to sensible defaults:
 *
 * <ul>
 *   <li>The default service address (backupdr.googleapis.com) and default port (443) are used.
 *   <li>Credentials are acquired automatically through Application Default Credentials.
 *   <li>Retries are configured for idempotent methods but not for non-idempotent methods.
 * </ul>
 *
 * <p>The builder of this class is recursive, so contained classes are themselves builders. When
 * build() is called, the tree of builders is called to create the complete settings object.
 *
 * <p>For example, to set the <a
 * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.retrying.RetrySettings">RetrySettings</a>
 * of getManagementServer:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * BackupDRStubSettings.Builder backupDRSettingsBuilder = BackupDRStubSettings.newBuilder();
 * backupDRSettingsBuilder
 *     .getManagementServerSettings()
 *     .setRetrySettings(
 *         backupDRSettingsBuilder
 *             .getManagementServerSettings()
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
 * BackupDRStubSettings backupDRSettings = backupDRSettingsBuilder.build();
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
 * createManagementServer:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * BackupDRStubSettings.Builder backupDRSettingsBuilder = BackupDRStubSettings.newBuilder();
 * TimedRetryAlgorithm timedRetryAlgorithm =
 *     OperationalTimedPollAlgorithm.create(
 *         RetrySettings.newBuilder()
 *             .setInitialRetryDelayDuration(Duration.ofMillis(500))
 *             .setRetryDelayMultiplier(1.5)
 *             .setMaxRetryDelayDuration(Duration.ofMillis(5000))
 *             .setTotalTimeoutDuration(Duration.ofHours(24))
 *             .build());
 * backupDRSettingsBuilder
 *     .createClusterOperationSettings()
 *     .setPollingAlgorithm(timedRetryAlgorithm)
 *     .build();
 * }</pre>
 */
@NullMarked
@BetaApi
@Generated("by gapic-generator-java")
@SuppressWarnings("CanonicalDuration")
public class BackupDRStubSettings extends StubSettings<BackupDRStubSettings> {
  /** The default scopes of the service. */
  private static final ImmutableList<String> DEFAULT_SERVICE_SCOPES =
      ImmutableList.<String>builder()
          .add("https://www.googleapis.com/auth/cloud-backupdr")
          .add("https://www.googleapis.com/auth/cloud-platform")
          .build();

  private final PagedCallSettings<
          ListManagementServersRequest,
          ListManagementServersResponse,
          ListManagementServersPagedResponse>
      listManagementServersSettings;
  private final UnaryCallSettings<GetManagementServerRequest, ManagementServer>
      getManagementServerSettings;
  private final UnaryCallSettings<CreateManagementServerRequest, Operation>
      createManagementServerSettings;
  private final OperationCallSettings<
          CreateManagementServerRequest, ManagementServer, OperationMetadata>
      createManagementServerOperationSettings;
  private final UnaryCallSettings<DeleteManagementServerRequest, Operation>
      deleteManagementServerSettings;
  private final OperationCallSettings<DeleteManagementServerRequest, Empty, OperationMetadata>
      deleteManagementServerOperationSettings;
  private final UnaryCallSettings<CreateRestoreTemplateRequest, Operation>
      createRestoreTemplateSettings;
  private final OperationCallSettings<
          CreateRestoreTemplateRequest, RestoreTemplate, OperationMetadata>
      createRestoreTemplateOperationSettings;
  private final UnaryCallSettings<GetRestoreTemplateRequest, RestoreTemplate>
      getRestoreTemplateSettings;
  private final PagedCallSettings<
          ListRestoreTemplatesRequest,
          ListRestoreTemplatesResponse,
          ListRestoreTemplatesPagedResponse>
      listRestoreTemplatesSettings;
  private final UnaryCallSettings<UpdateRestoreTemplateRequest, Operation>
      updateRestoreTemplateSettings;
  private final OperationCallSettings<
          UpdateRestoreTemplateRequest, RestoreTemplate, OperationMetadata>
      updateRestoreTemplateOperationSettings;
  private final UnaryCallSettings<DeleteRestoreTemplateRequest, Operation>
      deleteRestoreTemplateSettings;
  private final OperationCallSettings<DeleteRestoreTemplateRequest, Empty, OperationMetadata>
      deleteRestoreTemplateOperationSettings;
  private final UnaryCallSettings<RunRestoreTemplateRequest, Operation> runRestoreTemplateSettings;
  private final OperationCallSettings<
          RunRestoreTemplateRequest, RunRestoreTemplateResponse, OperationMetadata>
      runRestoreTemplateOperationSettings;
  private final UnaryCallSettings<GetRestoreTemplateExecutionRequest, RestoreTemplateExecution>
      getRestoreTemplateExecutionSettings;
  private final PagedCallSettings<
          ListRestoreTemplateExecutionsRequest,
          ListRestoreTemplateExecutionsResponse,
          ListRestoreTemplateExecutionsPagedResponse>
      listRestoreTemplateExecutionsSettings;
  private final UnaryCallSettings<TriggerRestoreCleanupRequest, Operation>
      triggerRestoreCleanupSettings;
  private final OperationCallSettings<
          TriggerRestoreCleanupRequest, RestoreTemplateExecution, OperationMetadata>
      triggerRestoreCleanupOperationSettings;
  private final UnaryCallSettings<CreateRestoreVerificationPlanRequest, Operation>
      createRestoreVerificationPlanSettings;
  private final OperationCallSettings<
          CreateRestoreVerificationPlanRequest, RestoreVerificationPlan, OperationMetadata>
      createRestoreVerificationPlanOperationSettings;
  private final UnaryCallSettings<CreateRestoreVerificationPlanAssociationRequest, Operation>
      createRestoreVerificationPlanAssociationSettings;
  private final OperationCallSettings<
          CreateRestoreVerificationPlanAssociationRequest,
          RestoreVerificationPlanAssociation,
          OperationMetadata>
      createRestoreVerificationPlanAssociationOperationSettings;
  private final UnaryCallSettings<
          GetRestoreVerificationPlanAssociationRequest, RestoreVerificationPlanAssociation>
      getRestoreVerificationPlanAssociationSettings;
  private final PagedCallSettings<
          ListRestoreVerificationPlanAssociationsRequest,
          ListRestoreVerificationPlanAssociationsResponse,
          ListRestoreVerificationPlanAssociationsPagedResponse>
      listRestoreVerificationPlanAssociationsSettings;
  private final UnaryCallSettings<DeleteRestoreVerificationPlanAssociationRequest, Operation>
      deleteRestoreVerificationPlanAssociationSettings;
  private final OperationCallSettings<
          DeleteRestoreVerificationPlanAssociationRequest, Empty, OperationMetadata>
      deleteRestoreVerificationPlanAssociationOperationSettings;
  private final UnaryCallSettings<TriggerRestoreVerificationRequest, Operation>
      triggerRestoreVerificationSettings;
  private final OperationCallSettings<
          TriggerRestoreVerificationRequest, TriggerRestoreVerificationResponse, OperationMetadata>
      triggerRestoreVerificationOperationSettings;
  private final UnaryCallSettings<GetRestoreVerificationPlanRequest, RestoreVerificationPlan>
      getRestoreVerificationPlanSettings;
  private final PagedCallSettings<
          ListRestoreVerificationPlansRequest,
          ListRestoreVerificationPlansResponse,
          ListRestoreVerificationPlansPagedResponse>
      listRestoreVerificationPlansSettings;
  private final UnaryCallSettings<DeleteRestoreVerificationPlanRequest, Operation>
      deleteRestoreVerificationPlanSettings;
  private final OperationCallSettings<
          DeleteRestoreVerificationPlanRequest, Empty, OperationMetadata>
      deleteRestoreVerificationPlanOperationSettings;
  private final UnaryCallSettings<CreateBackupVaultRequest, Operation> createBackupVaultSettings;
  private final OperationCallSettings<CreateBackupVaultRequest, BackupVault, OperationMetadata>
      createBackupVaultOperationSettings;
  private final PagedCallSettings<
          ListBackupVaultsRequest, ListBackupVaultsResponse, ListBackupVaultsPagedResponse>
      listBackupVaultsSettings;
  private final PagedCallSettings<
          FetchUsableBackupVaultsRequest,
          FetchUsableBackupVaultsResponse,
          FetchUsableBackupVaultsPagedResponse>
      fetchUsableBackupVaultsSettings;
  private final UnaryCallSettings<GetBackupVaultRequest, BackupVault> getBackupVaultSettings;
  private final UnaryCallSettings<UpdateBackupVaultRequest, Operation> updateBackupVaultSettings;
  private final OperationCallSettings<UpdateBackupVaultRequest, BackupVault, OperationMetadata>
      updateBackupVaultOperationSettings;
  private final UnaryCallSettings<DeleteBackupVaultRequest, Operation> deleteBackupVaultSettings;
  private final OperationCallSettings<DeleteBackupVaultRequest, Empty, OperationMetadata>
      deleteBackupVaultOperationSettings;
  private final PagedCallSettings<
          ListDataSourcesRequest, ListDataSourcesResponse, ListDataSourcesPagedResponse>
      listDataSourcesSettings;
  private final UnaryCallSettings<GetDataSourceRequest, DataSource> getDataSourceSettings;
  private final UnaryCallSettings<UpdateDataSourceRequest, Operation> updateDataSourceSettings;
  private final OperationCallSettings<UpdateDataSourceRequest, DataSource, OperationMetadata>
      updateDataSourceOperationSettings;
  private final PagedCallSettings<ListBackupsRequest, ListBackupsResponse, ListBackupsPagedResponse>
      listBackupsSettings;
  private final PagedCallSettings<
          FetchBackupsForResourceTypeRequest,
          FetchBackupsForResourceTypeResponse,
          FetchBackupsForResourceTypePagedResponse>
      fetchBackupsForResourceTypeSettings;
  private final UnaryCallSettings<GetBackupRequest, Backup> getBackupSettings;
  private final UnaryCallSettings<UpdateBackupRequest, Operation> updateBackupSettings;
  private final OperationCallSettings<UpdateBackupRequest, Backup, OperationMetadata>
      updateBackupOperationSettings;
  private final UnaryCallSettings<DeleteBackupRequest, Operation> deleteBackupSettings;
  private final OperationCallSettings<DeleteBackupRequest, Backup, OperationMetadata>
      deleteBackupOperationSettings;
  private final UnaryCallSettings<RestoreBackupRequest, Operation> restoreBackupSettings;
  private final OperationCallSettings<
          RestoreBackupRequest, RestoreBackupResponse, OperationMetadata>
      restoreBackupOperationSettings;
  private final UnaryCallSettings<CreateBackupPlanRequest, Operation> createBackupPlanSettings;
  private final OperationCallSettings<CreateBackupPlanRequest, BackupPlan, OperationMetadata>
      createBackupPlanOperationSettings;
  private final UnaryCallSettings<UpdateBackupPlanRequest, Operation> updateBackupPlanSettings;
  private final OperationCallSettings<UpdateBackupPlanRequest, BackupPlan, OperationMetadata>
      updateBackupPlanOperationSettings;
  private final UnaryCallSettings<GetBackupPlanRequest, BackupPlan> getBackupPlanSettings;
  private final PagedCallSettings<
          ListBackupPlansRequest, ListBackupPlansResponse, ListBackupPlansPagedResponse>
      listBackupPlansSettings;
  private final UnaryCallSettings<DeleteBackupPlanRequest, Operation> deleteBackupPlanSettings;
  private final OperationCallSettings<DeleteBackupPlanRequest, Empty, OperationMetadata>
      deleteBackupPlanOperationSettings;
  private final UnaryCallSettings<GetBackupPlanRevisionRequest, BackupPlanRevision>
      getBackupPlanRevisionSettings;
  private final PagedCallSettings<
          ListBackupPlanRevisionsRequest,
          ListBackupPlanRevisionsResponse,
          ListBackupPlanRevisionsPagedResponse>
      listBackupPlanRevisionsSettings;
  private final UnaryCallSettings<CreateBackupPlanAssociationRequest, Operation>
      createBackupPlanAssociationSettings;
  private final OperationCallSettings<
          CreateBackupPlanAssociationRequest, BackupPlanAssociation, OperationMetadata>
      createBackupPlanAssociationOperationSettings;
  private final UnaryCallSettings<UpdateBackupPlanAssociationRequest, Operation>
      updateBackupPlanAssociationSettings;
  private final OperationCallSettings<
          UpdateBackupPlanAssociationRequest, BackupPlanAssociation, OperationMetadata>
      updateBackupPlanAssociationOperationSettings;
  private final UnaryCallSettings<GetBackupPlanAssociationRequest, BackupPlanAssociation>
      getBackupPlanAssociationSettings;
  private final PagedCallSettings<
          ListBackupPlanAssociationsRequest,
          ListBackupPlanAssociationsResponse,
          ListBackupPlanAssociationsPagedResponse>
      listBackupPlanAssociationsSettings;
  private final PagedCallSettings<
          FetchBackupPlanAssociationsForResourceTypeRequest,
          FetchBackupPlanAssociationsForResourceTypeResponse,
          FetchBackupPlanAssociationsForResourceTypePagedResponse>
      fetchBackupPlanAssociationsForResourceTypeSettings;
  private final UnaryCallSettings<DeleteBackupPlanAssociationRequest, Operation>
      deleteBackupPlanAssociationSettings;
  private final OperationCallSettings<DeleteBackupPlanAssociationRequest, Empty, OperationMetadata>
      deleteBackupPlanAssociationOperationSettings;
  private final UnaryCallSettings<TriggerBackupRequest, Operation> triggerBackupSettings;
  private final OperationCallSettings<
          TriggerBackupRequest, BackupPlanAssociation, OperationMetadata>
      triggerBackupOperationSettings;
  private final UnaryCallSettings<GetDataSourceReferenceRequest, DataSourceReference>
      getDataSourceReferenceSettings;
  private final PagedCallSettings<
          ListDataSourceReferencesRequest,
          ListDataSourceReferencesResponse,
          ListDataSourceReferencesPagedResponse>
      listDataSourceReferencesSettings;
  private final PagedCallSettings<
          FetchDataSourceReferencesForResourceTypeRequest,
          FetchDataSourceReferencesForResourceTypeResponse,
          FetchDataSourceReferencesForResourceTypePagedResponse>
      fetchDataSourceReferencesForResourceTypeSettings;
  private final UnaryCallSettings<InitializeServiceRequest, Operation> initializeServiceSettings;
  private final OperationCallSettings<
          InitializeServiceRequest, InitializeServiceResponse, OperationMetadata>
      initializeServiceOperationSettings;
  private final UnaryCallSettings<CreateAutoProtectionPolicyRequest, Operation>
      createAutoProtectionPolicySettings;
  private final OperationCallSettings<
          CreateAutoProtectionPolicyRequest, AutoProtectionPolicy, OperationMetadata>
      createAutoProtectionPolicyOperationSettings;
  private final PagedCallSettings<
          ListAutoProtectionPoliciesRequest,
          ListAutoProtectionPoliciesResponse,
          ListAutoProtectionPoliciesPagedResponse>
      listAutoProtectionPoliciesSettings;
  private final UnaryCallSettings<GetAutoProtectionPolicyRequest, AutoProtectionPolicy>
      getAutoProtectionPolicySettings;
  private final UnaryCallSettings<UpdateAutoProtectionPolicyRequest, Operation>
      updateAutoProtectionPolicySettings;
  private final OperationCallSettings<
          UpdateAutoProtectionPolicyRequest, AutoProtectionPolicy, OperationMetadata>
      updateAutoProtectionPolicyOperationSettings;
  private final UnaryCallSettings<DeleteAutoProtectionPolicyRequest, Operation>
      deleteAutoProtectionPolicySettings;
  private final OperationCallSettings<DeleteAutoProtectionPolicyRequest, Empty, OperationMetadata>
      deleteAutoProtectionPolicyOperationSettings;
  private final UnaryCallSettings<CreateAutoProtectionPolicyBindingRequest, Operation>
      createAutoProtectionPolicyBindingSettings;
  private final OperationCallSettings<
          CreateAutoProtectionPolicyBindingRequest, AutoProtectionPolicyBinding, OperationMetadata>
      createAutoProtectionPolicyBindingOperationSettings;
  private final UnaryCallSettings<
          GetAutoProtectionPolicyBindingRequest, AutoProtectionPolicyBinding>
      getAutoProtectionPolicyBindingSettings;
  private final PagedCallSettings<
          ListAutoProtectionPolicyBindingsRequest,
          ListAutoProtectionPolicyBindingsResponse,
          ListAutoProtectionPolicyBindingsPagedResponse>
      listAutoProtectionPolicyBindingsSettings;
  private final PagedCallSettings<
          ListAppliedAutoProtectionPoliciesRequest,
          ListAppliedAutoProtectionPoliciesResponse,
          ListAppliedAutoProtectionPoliciesPagedResponse>
      listAppliedAutoProtectionPoliciesSettings;
  private final UnaryCallSettings<InitiateDeleteAutoProtectionPolicyBindingRequest, Operation>
      initiateDeleteAutoProtectionPolicyBindingSettings;
  private final OperationCallSettings<
          InitiateDeleteAutoProtectionPolicyBindingRequest,
          AutoProtectionPolicyBinding,
          OperationMetadata>
      initiateDeleteAutoProtectionPolicyBindingOperationSettings;
  private final UnaryCallSettings<GetBindingMatchingResourceRequest, BindingMatchingResource>
      getBindingMatchingResourceSettings;
  private final PagedCallSettings<
          ListBindingMatchingResourcesRequest,
          ListBindingMatchingResourcesResponse,
          ListBindingMatchingResourcesPagedResponse>
      listBindingMatchingResourcesSettings;
  private final PagedCallSettings<
          ListLocationsRequest, ListLocationsResponse, ListLocationsPagedResponse>
      listLocationsSettings;
  private final UnaryCallSettings<GetLocationRequest, Location> getLocationSettings;
  private final UnaryCallSettings<SetIamPolicyRequest, Policy> setIamPolicySettings;
  private final UnaryCallSettings<GetIamPolicyRequest, Policy> getIamPolicySettings;
  private final UnaryCallSettings<TestIamPermissionsRequest, TestIamPermissionsResponse>
      testIamPermissionsSettings;

  private static final PagedListDescriptor<
          ListManagementServersRequest, ListManagementServersResponse, ManagementServer>
      LIST_MANAGEMENT_SERVERS_PAGE_STR_DESC =
          new PagedListDescriptor<
              ListManagementServersRequest, ListManagementServersResponse, ManagementServer>() {
            @Override
            public String emptyToken() {
              return "";
            }

            @Override
            public ListManagementServersRequest injectToken(
                ListManagementServersRequest payload, String token) {
              return ListManagementServersRequest.newBuilder(payload).setPageToken(token).build();
            }

            @Override
            public ListManagementServersRequest injectPageSize(
                ListManagementServersRequest payload, int pageSize) {
              return ListManagementServersRequest.newBuilder(payload).setPageSize(pageSize).build();
            }

            @Override
            public Integer extractPageSize(ListManagementServersRequest payload) {
              return payload.getPageSize();
            }

            @Override
            public String extractNextToken(ListManagementServersResponse payload) {
              return payload.getNextPageToken();
            }

            @Override
            public Iterable<ManagementServer> extractResources(
                ListManagementServersResponse payload) {
              return payload.getManagementServersList();
            }
          };

  private static final PagedListDescriptor<
          ListRestoreTemplatesRequest, ListRestoreTemplatesResponse, RestoreTemplate>
      LIST_RESTORE_TEMPLATES_PAGE_STR_DESC =
          new PagedListDescriptor<
              ListRestoreTemplatesRequest, ListRestoreTemplatesResponse, RestoreTemplate>() {
            @Override
            public String emptyToken() {
              return "";
            }

            @Override
            public ListRestoreTemplatesRequest injectToken(
                ListRestoreTemplatesRequest payload, String token) {
              return ListRestoreTemplatesRequest.newBuilder(payload).setPageToken(token).build();
            }

            @Override
            public ListRestoreTemplatesRequest injectPageSize(
                ListRestoreTemplatesRequest payload, int pageSize) {
              return ListRestoreTemplatesRequest.newBuilder(payload).setPageSize(pageSize).build();
            }

            @Override
            public Integer extractPageSize(ListRestoreTemplatesRequest payload) {
              return payload.getPageSize();
            }

            @Override
            public String extractNextToken(ListRestoreTemplatesResponse payload) {
              return payload.getNextPageToken();
            }

            @Override
            public Iterable<RestoreTemplate> extractResources(
                ListRestoreTemplatesResponse payload) {
              return payload.getRestoreTemplatesList();
            }
          };

  private static final PagedListDescriptor<
          ListRestoreTemplateExecutionsRequest,
          ListRestoreTemplateExecutionsResponse,
          RestoreTemplateExecution>
      LIST_RESTORE_TEMPLATE_EXECUTIONS_PAGE_STR_DESC =
          new PagedListDescriptor<
              ListRestoreTemplateExecutionsRequest,
              ListRestoreTemplateExecutionsResponse,
              RestoreTemplateExecution>() {
            @Override
            public String emptyToken() {
              return "";
            }

            @Override
            public ListRestoreTemplateExecutionsRequest injectToken(
                ListRestoreTemplateExecutionsRequest payload, String token) {
              return ListRestoreTemplateExecutionsRequest.newBuilder(payload)
                  .setPageToken(token)
                  .build();
            }

            @Override
            public ListRestoreTemplateExecutionsRequest injectPageSize(
                ListRestoreTemplateExecutionsRequest payload, int pageSize) {
              return ListRestoreTemplateExecutionsRequest.newBuilder(payload)
                  .setPageSize(pageSize)
                  .build();
            }

            @Override
            public Integer extractPageSize(ListRestoreTemplateExecutionsRequest payload) {
              return payload.getPageSize();
            }

            @Override
            public String extractNextToken(ListRestoreTemplateExecutionsResponse payload) {
              return payload.getNextPageToken();
            }

            @Override
            public Iterable<RestoreTemplateExecution> extractResources(
                ListRestoreTemplateExecutionsResponse payload) {
              return payload.getRestoreTemplateExecutionsList();
            }
          };

  private static final PagedListDescriptor<
          ListRestoreVerificationPlanAssociationsRequest,
          ListRestoreVerificationPlanAssociationsResponse,
          RestoreVerificationPlanAssociation>
      LIST_RESTORE_VERIFICATION_PLAN_ASSOCIATIONS_PAGE_STR_DESC =
          new PagedListDescriptor<
              ListRestoreVerificationPlanAssociationsRequest,
              ListRestoreVerificationPlanAssociationsResponse,
              RestoreVerificationPlanAssociation>() {
            @Override
            public String emptyToken() {
              return "";
            }

            @Override
            public ListRestoreVerificationPlanAssociationsRequest injectToken(
                ListRestoreVerificationPlanAssociationsRequest payload, String token) {
              return ListRestoreVerificationPlanAssociationsRequest.newBuilder(payload)
                  .setPageToken(token)
                  .build();
            }

            @Override
            public ListRestoreVerificationPlanAssociationsRequest injectPageSize(
                ListRestoreVerificationPlanAssociationsRequest payload, int pageSize) {
              return ListRestoreVerificationPlanAssociationsRequest.newBuilder(payload)
                  .setPageSize(pageSize)
                  .build();
            }

            @Override
            public Integer extractPageSize(ListRestoreVerificationPlanAssociationsRequest payload) {
              return payload.getPageSize();
            }

            @Override
            public String extractNextToken(
                ListRestoreVerificationPlanAssociationsResponse payload) {
              return payload.getNextPageToken();
            }

            @Override
            public Iterable<RestoreVerificationPlanAssociation> extractResources(
                ListRestoreVerificationPlanAssociationsResponse payload) {
              return payload.getRestoreVerificationPlanAssociationsList();
            }
          };

  private static final PagedListDescriptor<
          ListRestoreVerificationPlansRequest,
          ListRestoreVerificationPlansResponse,
          RestoreVerificationPlan>
      LIST_RESTORE_VERIFICATION_PLANS_PAGE_STR_DESC =
          new PagedListDescriptor<
              ListRestoreVerificationPlansRequest,
              ListRestoreVerificationPlansResponse,
              RestoreVerificationPlan>() {
            @Override
            public String emptyToken() {
              return "";
            }

            @Override
            public ListRestoreVerificationPlansRequest injectToken(
                ListRestoreVerificationPlansRequest payload, String token) {
              return ListRestoreVerificationPlansRequest.newBuilder(payload)
                  .setPageToken(token)
                  .build();
            }

            @Override
            public ListRestoreVerificationPlansRequest injectPageSize(
                ListRestoreVerificationPlansRequest payload, int pageSize) {
              return ListRestoreVerificationPlansRequest.newBuilder(payload)
                  .setPageSize(pageSize)
                  .build();
            }

            @Override
            public Integer extractPageSize(ListRestoreVerificationPlansRequest payload) {
              return payload.getPageSize();
            }

            @Override
            public String extractNextToken(ListRestoreVerificationPlansResponse payload) {
              return payload.getNextPageToken();
            }

            @Override
            public Iterable<RestoreVerificationPlan> extractResources(
                ListRestoreVerificationPlansResponse payload) {
              return payload.getRestoreVerificationPlansList();
            }
          };

  private static final PagedListDescriptor<
          ListBackupVaultsRequest, ListBackupVaultsResponse, BackupVault>
      LIST_BACKUP_VAULTS_PAGE_STR_DESC =
          new PagedListDescriptor<
              ListBackupVaultsRequest, ListBackupVaultsResponse, BackupVault>() {
            @Override
            public String emptyToken() {
              return "";
            }

            @Override
            public ListBackupVaultsRequest injectToken(
                ListBackupVaultsRequest payload, String token) {
              return ListBackupVaultsRequest.newBuilder(payload).setPageToken(token).build();
            }

            @Override
            public ListBackupVaultsRequest injectPageSize(
                ListBackupVaultsRequest payload, int pageSize) {
              return ListBackupVaultsRequest.newBuilder(payload).setPageSize(pageSize).build();
            }

            @Override
            public Integer extractPageSize(ListBackupVaultsRequest payload) {
              return payload.getPageSize();
            }

            @Override
            public String extractNextToken(ListBackupVaultsResponse payload) {
              return payload.getNextPageToken();
            }

            @Override
            public Iterable<BackupVault> extractResources(ListBackupVaultsResponse payload) {
              return payload.getBackupVaultsList();
            }
          };

  private static final PagedListDescriptor<
          FetchUsableBackupVaultsRequest, FetchUsableBackupVaultsResponse, BackupVault>
      FETCH_USABLE_BACKUP_VAULTS_PAGE_STR_DESC =
          new PagedListDescriptor<
              FetchUsableBackupVaultsRequest, FetchUsableBackupVaultsResponse, BackupVault>() {
            @Override
            public String emptyToken() {
              return "";
            }

            @Override
            public FetchUsableBackupVaultsRequest injectToken(
                FetchUsableBackupVaultsRequest payload, String token) {
              return FetchUsableBackupVaultsRequest.newBuilder(payload).setPageToken(token).build();
            }

            @Override
            public FetchUsableBackupVaultsRequest injectPageSize(
                FetchUsableBackupVaultsRequest payload, int pageSize) {
              return FetchUsableBackupVaultsRequest.newBuilder(payload)
                  .setPageSize(pageSize)
                  .build();
            }

            @Override
            public Integer extractPageSize(FetchUsableBackupVaultsRequest payload) {
              return payload.getPageSize();
            }

            @Override
            public String extractNextToken(FetchUsableBackupVaultsResponse payload) {
              return payload.getNextPageToken();
            }

            @Override
            public Iterable<BackupVault> extractResources(FetchUsableBackupVaultsResponse payload) {
              return payload.getBackupVaultsList();
            }
          };

  private static final PagedListDescriptor<
          ListDataSourcesRequest, ListDataSourcesResponse, DataSource>
      LIST_DATA_SOURCES_PAGE_STR_DESC =
          new PagedListDescriptor<ListDataSourcesRequest, ListDataSourcesResponse, DataSource>() {
            @Override
            public String emptyToken() {
              return "";
            }

            @Override
            public ListDataSourcesRequest injectToken(
                ListDataSourcesRequest payload, String token) {
              return ListDataSourcesRequest.newBuilder(payload).setPageToken(token).build();
            }

            @Override
            public ListDataSourcesRequest injectPageSize(
                ListDataSourcesRequest payload, int pageSize) {
              return ListDataSourcesRequest.newBuilder(payload).setPageSize(pageSize).build();
            }

            @Override
            public Integer extractPageSize(ListDataSourcesRequest payload) {
              return payload.getPageSize();
            }

            @Override
            public String extractNextToken(ListDataSourcesResponse payload) {
              return payload.getNextPageToken();
            }

            @Override
            public Iterable<DataSource> extractResources(ListDataSourcesResponse payload) {
              return payload.getDataSourcesList();
            }
          };

  private static final PagedListDescriptor<ListBackupsRequest, ListBackupsResponse, Backup>
      LIST_BACKUPS_PAGE_STR_DESC =
          new PagedListDescriptor<ListBackupsRequest, ListBackupsResponse, Backup>() {
            @Override
            public String emptyToken() {
              return "";
            }

            @Override
            public ListBackupsRequest injectToken(ListBackupsRequest payload, String token) {
              return ListBackupsRequest.newBuilder(payload).setPageToken(token).build();
            }

            @Override
            public ListBackupsRequest injectPageSize(ListBackupsRequest payload, int pageSize) {
              return ListBackupsRequest.newBuilder(payload).setPageSize(pageSize).build();
            }

            @Override
            public Integer extractPageSize(ListBackupsRequest payload) {
              return payload.getPageSize();
            }

            @Override
            public String extractNextToken(ListBackupsResponse payload) {
              return payload.getNextPageToken();
            }

            @Override
            public Iterable<Backup> extractResources(ListBackupsResponse payload) {
              return payload.getBackupsList();
            }
          };

  private static final PagedListDescriptor<
          FetchBackupsForResourceTypeRequest, FetchBackupsForResourceTypeResponse, Backup>
      FETCH_BACKUPS_FOR_RESOURCE_TYPE_PAGE_STR_DESC =
          new PagedListDescriptor<
              FetchBackupsForResourceTypeRequest, FetchBackupsForResourceTypeResponse, Backup>() {
            @Override
            public String emptyToken() {
              return "";
            }

            @Override
            public FetchBackupsForResourceTypeRequest injectToken(
                FetchBackupsForResourceTypeRequest payload, String token) {
              return FetchBackupsForResourceTypeRequest.newBuilder(payload)
                  .setPageToken(token)
                  .build();
            }

            @Override
            public FetchBackupsForResourceTypeRequest injectPageSize(
                FetchBackupsForResourceTypeRequest payload, int pageSize) {
              return FetchBackupsForResourceTypeRequest.newBuilder(payload)
                  .setPageSize(pageSize)
                  .build();
            }

            @Override
            public Integer extractPageSize(FetchBackupsForResourceTypeRequest payload) {
              return payload.getPageSize();
            }

            @Override
            public String extractNextToken(FetchBackupsForResourceTypeResponse payload) {
              return payload.getNextPageToken();
            }

            @Override
            public Iterable<Backup> extractResources(FetchBackupsForResourceTypeResponse payload) {
              return payload.getBackupsList();
            }
          };

  private static final PagedListDescriptor<
          ListBackupPlansRequest, ListBackupPlansResponse, BackupPlan>
      LIST_BACKUP_PLANS_PAGE_STR_DESC =
          new PagedListDescriptor<ListBackupPlansRequest, ListBackupPlansResponse, BackupPlan>() {
            @Override
            public String emptyToken() {
              return "";
            }

            @Override
            public ListBackupPlansRequest injectToken(
                ListBackupPlansRequest payload, String token) {
              return ListBackupPlansRequest.newBuilder(payload).setPageToken(token).build();
            }

            @Override
            public ListBackupPlansRequest injectPageSize(
                ListBackupPlansRequest payload, int pageSize) {
              return ListBackupPlansRequest.newBuilder(payload).setPageSize(pageSize).build();
            }

            @Override
            public Integer extractPageSize(ListBackupPlansRequest payload) {
              return payload.getPageSize();
            }

            @Override
            public String extractNextToken(ListBackupPlansResponse payload) {
              return payload.getNextPageToken();
            }

            @Override
            public Iterable<BackupPlan> extractResources(ListBackupPlansResponse payload) {
              return payload.getBackupPlansList();
            }
          };

  private static final PagedListDescriptor<
          ListBackupPlanRevisionsRequest, ListBackupPlanRevisionsResponse, BackupPlanRevision>
      LIST_BACKUP_PLAN_REVISIONS_PAGE_STR_DESC =
          new PagedListDescriptor<
              ListBackupPlanRevisionsRequest,
              ListBackupPlanRevisionsResponse,
              BackupPlanRevision>() {
            @Override
            public String emptyToken() {
              return "";
            }

            @Override
            public ListBackupPlanRevisionsRequest injectToken(
                ListBackupPlanRevisionsRequest payload, String token) {
              return ListBackupPlanRevisionsRequest.newBuilder(payload).setPageToken(token).build();
            }

            @Override
            public ListBackupPlanRevisionsRequest injectPageSize(
                ListBackupPlanRevisionsRequest payload, int pageSize) {
              return ListBackupPlanRevisionsRequest.newBuilder(payload)
                  .setPageSize(pageSize)
                  .build();
            }

            @Override
            public Integer extractPageSize(ListBackupPlanRevisionsRequest payload) {
              return payload.getPageSize();
            }

            @Override
            public String extractNextToken(ListBackupPlanRevisionsResponse payload) {
              return payload.getNextPageToken();
            }

            @Override
            public Iterable<BackupPlanRevision> extractResources(
                ListBackupPlanRevisionsResponse payload) {
              return payload.getBackupPlanRevisionsList();
            }
          };

  private static final PagedListDescriptor<
          ListBackupPlanAssociationsRequest,
          ListBackupPlanAssociationsResponse,
          BackupPlanAssociation>
      LIST_BACKUP_PLAN_ASSOCIATIONS_PAGE_STR_DESC =
          new PagedListDescriptor<
              ListBackupPlanAssociationsRequest,
              ListBackupPlanAssociationsResponse,
              BackupPlanAssociation>() {
            @Override
            public String emptyToken() {
              return "";
            }

            @Override
            public ListBackupPlanAssociationsRequest injectToken(
                ListBackupPlanAssociationsRequest payload, String token) {
              return ListBackupPlanAssociationsRequest.newBuilder(payload)
                  .setPageToken(token)
                  .build();
            }

            @Override
            public ListBackupPlanAssociationsRequest injectPageSize(
                ListBackupPlanAssociationsRequest payload, int pageSize) {
              return ListBackupPlanAssociationsRequest.newBuilder(payload)
                  .setPageSize(pageSize)
                  .build();
            }

            @Override
            public Integer extractPageSize(ListBackupPlanAssociationsRequest payload) {
              return payload.getPageSize();
            }

            @Override
            public String extractNextToken(ListBackupPlanAssociationsResponse payload) {
              return payload.getNextPageToken();
            }

            @Override
            public Iterable<BackupPlanAssociation> extractResources(
                ListBackupPlanAssociationsResponse payload) {
              return payload.getBackupPlanAssociationsList();
            }
          };

  private static final PagedListDescriptor<
          FetchBackupPlanAssociationsForResourceTypeRequest,
          FetchBackupPlanAssociationsForResourceTypeResponse,
          BackupPlanAssociation>
      FETCH_BACKUP_PLAN_ASSOCIATIONS_FOR_RESOURCE_TYPE_PAGE_STR_DESC =
          new PagedListDescriptor<
              FetchBackupPlanAssociationsForResourceTypeRequest,
              FetchBackupPlanAssociationsForResourceTypeResponse,
              BackupPlanAssociation>() {
            @Override
            public String emptyToken() {
              return "";
            }

            @Override
            public FetchBackupPlanAssociationsForResourceTypeRequest injectToken(
                FetchBackupPlanAssociationsForResourceTypeRequest payload, String token) {
              return FetchBackupPlanAssociationsForResourceTypeRequest.newBuilder(payload)
                  .setPageToken(token)
                  .build();
            }

            @Override
            public FetchBackupPlanAssociationsForResourceTypeRequest injectPageSize(
                FetchBackupPlanAssociationsForResourceTypeRequest payload, int pageSize) {
              return FetchBackupPlanAssociationsForResourceTypeRequest.newBuilder(payload)
                  .setPageSize(pageSize)
                  .build();
            }

            @Override
            public Integer extractPageSize(
                FetchBackupPlanAssociationsForResourceTypeRequest payload) {
              return payload.getPageSize();
            }

            @Override
            public String extractNextToken(
                FetchBackupPlanAssociationsForResourceTypeResponse payload) {
              return payload.getNextPageToken();
            }

            @Override
            public Iterable<BackupPlanAssociation> extractResources(
                FetchBackupPlanAssociationsForResourceTypeResponse payload) {
              return payload.getBackupPlanAssociationsList();
            }
          };

  private static final PagedListDescriptor<
          ListDataSourceReferencesRequest, ListDataSourceReferencesResponse, DataSourceReference>
      LIST_DATA_SOURCE_REFERENCES_PAGE_STR_DESC =
          new PagedListDescriptor<
              ListDataSourceReferencesRequest,
              ListDataSourceReferencesResponse,
              DataSourceReference>() {
            @Override
            public String emptyToken() {
              return "";
            }

            @Override
            public ListDataSourceReferencesRequest injectToken(
                ListDataSourceReferencesRequest payload, String token) {
              return ListDataSourceReferencesRequest.newBuilder(payload)
                  .setPageToken(token)
                  .build();
            }

            @Override
            public ListDataSourceReferencesRequest injectPageSize(
                ListDataSourceReferencesRequest payload, int pageSize) {
              return ListDataSourceReferencesRequest.newBuilder(payload)
                  .setPageSize(pageSize)
                  .build();
            }

            @Override
            public Integer extractPageSize(ListDataSourceReferencesRequest payload) {
              return payload.getPageSize();
            }

            @Override
            public String extractNextToken(ListDataSourceReferencesResponse payload) {
              return payload.getNextPageToken();
            }

            @Override
            public Iterable<DataSourceReference> extractResources(
                ListDataSourceReferencesResponse payload) {
              return payload.getDataSourceReferencesList();
            }
          };

  private static final PagedListDescriptor<
          FetchDataSourceReferencesForResourceTypeRequest,
          FetchDataSourceReferencesForResourceTypeResponse,
          DataSourceReference>
      FETCH_DATA_SOURCE_REFERENCES_FOR_RESOURCE_TYPE_PAGE_STR_DESC =
          new PagedListDescriptor<
              FetchDataSourceReferencesForResourceTypeRequest,
              FetchDataSourceReferencesForResourceTypeResponse,
              DataSourceReference>() {
            @Override
            public String emptyToken() {
              return "";
            }

            @Override
            public FetchDataSourceReferencesForResourceTypeRequest injectToken(
                FetchDataSourceReferencesForResourceTypeRequest payload, String token) {
              return FetchDataSourceReferencesForResourceTypeRequest.newBuilder(payload)
                  .setPageToken(token)
                  .build();
            }

            @Override
            public FetchDataSourceReferencesForResourceTypeRequest injectPageSize(
                FetchDataSourceReferencesForResourceTypeRequest payload, int pageSize) {
              return FetchDataSourceReferencesForResourceTypeRequest.newBuilder(payload)
                  .setPageSize(pageSize)
                  .build();
            }

            @Override
            public Integer extractPageSize(
                FetchDataSourceReferencesForResourceTypeRequest payload) {
              return payload.getPageSize();
            }

            @Override
            public String extractNextToken(
                FetchDataSourceReferencesForResourceTypeResponse payload) {
              return payload.getNextPageToken();
            }

            @Override
            public Iterable<DataSourceReference> extractResources(
                FetchDataSourceReferencesForResourceTypeResponse payload) {
              return payload.getDataSourceReferencesList();
            }
          };

  private static final PagedListDescriptor<
          ListAutoProtectionPoliciesRequest,
          ListAutoProtectionPoliciesResponse,
          AutoProtectionPolicy>
      LIST_AUTO_PROTECTION_POLICIES_PAGE_STR_DESC =
          new PagedListDescriptor<
              ListAutoProtectionPoliciesRequest,
              ListAutoProtectionPoliciesResponse,
              AutoProtectionPolicy>() {
            @Override
            public String emptyToken() {
              return "";
            }

            @Override
            public ListAutoProtectionPoliciesRequest injectToken(
                ListAutoProtectionPoliciesRequest payload, String token) {
              return ListAutoProtectionPoliciesRequest.newBuilder(payload)
                  .setPageToken(token)
                  .build();
            }

            @Override
            public ListAutoProtectionPoliciesRequest injectPageSize(
                ListAutoProtectionPoliciesRequest payload, int pageSize) {
              return ListAutoProtectionPoliciesRequest.newBuilder(payload)
                  .setPageSize(pageSize)
                  .build();
            }

            @Override
            public Integer extractPageSize(ListAutoProtectionPoliciesRequest payload) {
              return payload.getPageSize();
            }

            @Override
            public String extractNextToken(ListAutoProtectionPoliciesResponse payload) {
              return payload.getNextPageToken();
            }

            @Override
            public Iterable<AutoProtectionPolicy> extractResources(
                ListAutoProtectionPoliciesResponse payload) {
              return payload.getAutoProtectionPoliciesList();
            }
          };

  private static final PagedListDescriptor<
          ListAutoProtectionPolicyBindingsRequest,
          ListAutoProtectionPolicyBindingsResponse,
          AutoProtectionPolicyBinding>
      LIST_AUTO_PROTECTION_POLICY_BINDINGS_PAGE_STR_DESC =
          new PagedListDescriptor<
              ListAutoProtectionPolicyBindingsRequest,
              ListAutoProtectionPolicyBindingsResponse,
              AutoProtectionPolicyBinding>() {
            @Override
            public String emptyToken() {
              return "";
            }

            @Override
            public ListAutoProtectionPolicyBindingsRequest injectToken(
                ListAutoProtectionPolicyBindingsRequest payload, String token) {
              return ListAutoProtectionPolicyBindingsRequest.newBuilder(payload)
                  .setPageToken(token)
                  .build();
            }

            @Override
            public ListAutoProtectionPolicyBindingsRequest injectPageSize(
                ListAutoProtectionPolicyBindingsRequest payload, int pageSize) {
              return ListAutoProtectionPolicyBindingsRequest.newBuilder(payload)
                  .setPageSize(pageSize)
                  .build();
            }

            @Override
            public Integer extractPageSize(ListAutoProtectionPolicyBindingsRequest payload) {
              return payload.getPageSize();
            }

            @Override
            public String extractNextToken(ListAutoProtectionPolicyBindingsResponse payload) {
              return payload.getNextPageToken();
            }

            @Override
            public Iterable<AutoProtectionPolicyBinding> extractResources(
                ListAutoProtectionPolicyBindingsResponse payload) {
              return payload.getAutoProtectionPolicyBindingsList();
            }
          };

  private static final PagedListDescriptor<
          ListAppliedAutoProtectionPoliciesRequest,
          ListAppliedAutoProtectionPoliciesResponse,
          AppliedAutoProtectionPolicy>
      LIST_APPLIED_AUTO_PROTECTION_POLICIES_PAGE_STR_DESC =
          new PagedListDescriptor<
              ListAppliedAutoProtectionPoliciesRequest,
              ListAppliedAutoProtectionPoliciesResponse,
              AppliedAutoProtectionPolicy>() {
            @Override
            public String emptyToken() {
              return "";
            }

            @Override
            public ListAppliedAutoProtectionPoliciesRequest injectToken(
                ListAppliedAutoProtectionPoliciesRequest payload, String token) {
              return ListAppliedAutoProtectionPoliciesRequest.newBuilder(payload)
                  .setPageToken(token)
                  .build();
            }

            @Override
            public ListAppliedAutoProtectionPoliciesRequest injectPageSize(
                ListAppliedAutoProtectionPoliciesRequest payload, int pageSize) {
              return ListAppliedAutoProtectionPoliciesRequest.newBuilder(payload)
                  .setPageSize(pageSize)
                  .build();
            }

            @Override
            public Integer extractPageSize(ListAppliedAutoProtectionPoliciesRequest payload) {
              return payload.getPageSize();
            }

            @Override
            public String extractNextToken(ListAppliedAutoProtectionPoliciesResponse payload) {
              return payload.getNextPageToken();
            }

            @Override
            public Iterable<AppliedAutoProtectionPolicy> extractResources(
                ListAppliedAutoProtectionPoliciesResponse payload) {
              return payload.getAppliedAutoProtectionPoliciesList();
            }
          };

  private static final PagedListDescriptor<
          ListBindingMatchingResourcesRequest,
          ListBindingMatchingResourcesResponse,
          BindingMatchingResource>
      LIST_BINDING_MATCHING_RESOURCES_PAGE_STR_DESC =
          new PagedListDescriptor<
              ListBindingMatchingResourcesRequest,
              ListBindingMatchingResourcesResponse,
              BindingMatchingResource>() {
            @Override
            public String emptyToken() {
              return "";
            }

            @Override
            public ListBindingMatchingResourcesRequest injectToken(
                ListBindingMatchingResourcesRequest payload, String token) {
              return ListBindingMatchingResourcesRequest.newBuilder(payload)
                  .setPageToken(token)
                  .build();
            }

            @Override
            public ListBindingMatchingResourcesRequest injectPageSize(
                ListBindingMatchingResourcesRequest payload, int pageSize) {
              return ListBindingMatchingResourcesRequest.newBuilder(payload)
                  .setPageSize(pageSize)
                  .build();
            }

            @Override
            public Integer extractPageSize(ListBindingMatchingResourcesRequest payload) {
              return payload.getPageSize();
            }

            @Override
            public String extractNextToken(ListBindingMatchingResourcesResponse payload) {
              return payload.getNextPageToken();
            }

            @Override
            public Iterable<BindingMatchingResource> extractResources(
                ListBindingMatchingResourcesResponse payload) {
              return payload.getMatchingResourcesList();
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
          ListManagementServersRequest,
          ListManagementServersResponse,
          ListManagementServersPagedResponse>
      LIST_MANAGEMENT_SERVERS_PAGE_STR_FACT =
          new PagedListResponseFactory<
              ListManagementServersRequest,
              ListManagementServersResponse,
              ListManagementServersPagedResponse>() {
            @Override
            public ApiFuture<ListManagementServersPagedResponse> getFuturePagedResponse(
                UnaryCallable<ListManagementServersRequest, ListManagementServersResponse> callable,
                ListManagementServersRequest request,
                ApiCallContext context,
                ApiFuture<ListManagementServersResponse> futureResponse) {
              PageContext<
                      ListManagementServersRequest, ListManagementServersResponse, ManagementServer>
                  pageContext =
                      PageContext.create(
                          callable, LIST_MANAGEMENT_SERVERS_PAGE_STR_DESC, request, context);
              return ListManagementServersPagedResponse.createAsync(pageContext, futureResponse);
            }
          };

  private static final PagedListResponseFactory<
          ListRestoreTemplatesRequest,
          ListRestoreTemplatesResponse,
          ListRestoreTemplatesPagedResponse>
      LIST_RESTORE_TEMPLATES_PAGE_STR_FACT =
          new PagedListResponseFactory<
              ListRestoreTemplatesRequest,
              ListRestoreTemplatesResponse,
              ListRestoreTemplatesPagedResponse>() {
            @Override
            public ApiFuture<ListRestoreTemplatesPagedResponse> getFuturePagedResponse(
                UnaryCallable<ListRestoreTemplatesRequest, ListRestoreTemplatesResponse> callable,
                ListRestoreTemplatesRequest request,
                ApiCallContext context,
                ApiFuture<ListRestoreTemplatesResponse> futureResponse) {
              PageContext<
                      ListRestoreTemplatesRequest, ListRestoreTemplatesResponse, RestoreTemplate>
                  pageContext =
                      PageContext.create(
                          callable, LIST_RESTORE_TEMPLATES_PAGE_STR_DESC, request, context);
              return ListRestoreTemplatesPagedResponse.createAsync(pageContext, futureResponse);
            }
          };

  private static final PagedListResponseFactory<
          ListRestoreTemplateExecutionsRequest,
          ListRestoreTemplateExecutionsResponse,
          ListRestoreTemplateExecutionsPagedResponse>
      LIST_RESTORE_TEMPLATE_EXECUTIONS_PAGE_STR_FACT =
          new PagedListResponseFactory<
              ListRestoreTemplateExecutionsRequest,
              ListRestoreTemplateExecutionsResponse,
              ListRestoreTemplateExecutionsPagedResponse>() {
            @Override
            public ApiFuture<ListRestoreTemplateExecutionsPagedResponse> getFuturePagedResponse(
                UnaryCallable<
                        ListRestoreTemplateExecutionsRequest, ListRestoreTemplateExecutionsResponse>
                    callable,
                ListRestoreTemplateExecutionsRequest request,
                ApiCallContext context,
                ApiFuture<ListRestoreTemplateExecutionsResponse> futureResponse) {
              PageContext<
                      ListRestoreTemplateExecutionsRequest,
                      ListRestoreTemplateExecutionsResponse,
                      RestoreTemplateExecution>
                  pageContext =
                      PageContext.create(
                          callable,
                          LIST_RESTORE_TEMPLATE_EXECUTIONS_PAGE_STR_DESC,
                          request,
                          context);
              return ListRestoreTemplateExecutionsPagedResponse.createAsync(
                  pageContext, futureResponse);
            }
          };

  private static final PagedListResponseFactory<
          ListRestoreVerificationPlanAssociationsRequest,
          ListRestoreVerificationPlanAssociationsResponse,
          ListRestoreVerificationPlanAssociationsPagedResponse>
      LIST_RESTORE_VERIFICATION_PLAN_ASSOCIATIONS_PAGE_STR_FACT =
          new PagedListResponseFactory<
              ListRestoreVerificationPlanAssociationsRequest,
              ListRestoreVerificationPlanAssociationsResponse,
              ListRestoreVerificationPlanAssociationsPagedResponse>() {
            @Override
            public ApiFuture<ListRestoreVerificationPlanAssociationsPagedResponse>
                getFuturePagedResponse(
                    UnaryCallable<
                            ListRestoreVerificationPlanAssociationsRequest,
                            ListRestoreVerificationPlanAssociationsResponse>
                        callable,
                    ListRestoreVerificationPlanAssociationsRequest request,
                    ApiCallContext context,
                    ApiFuture<ListRestoreVerificationPlanAssociationsResponse> futureResponse) {
              PageContext<
                      ListRestoreVerificationPlanAssociationsRequest,
                      ListRestoreVerificationPlanAssociationsResponse,
                      RestoreVerificationPlanAssociation>
                  pageContext =
                      PageContext.create(
                          callable,
                          LIST_RESTORE_VERIFICATION_PLAN_ASSOCIATIONS_PAGE_STR_DESC,
                          request,
                          context);
              return ListRestoreVerificationPlanAssociationsPagedResponse.createAsync(
                  pageContext, futureResponse);
            }
          };

  private static final PagedListResponseFactory<
          ListRestoreVerificationPlansRequest,
          ListRestoreVerificationPlansResponse,
          ListRestoreVerificationPlansPagedResponse>
      LIST_RESTORE_VERIFICATION_PLANS_PAGE_STR_FACT =
          new PagedListResponseFactory<
              ListRestoreVerificationPlansRequest,
              ListRestoreVerificationPlansResponse,
              ListRestoreVerificationPlansPagedResponse>() {
            @Override
            public ApiFuture<ListRestoreVerificationPlansPagedResponse> getFuturePagedResponse(
                UnaryCallable<
                        ListRestoreVerificationPlansRequest, ListRestoreVerificationPlansResponse>
                    callable,
                ListRestoreVerificationPlansRequest request,
                ApiCallContext context,
                ApiFuture<ListRestoreVerificationPlansResponse> futureResponse) {
              PageContext<
                      ListRestoreVerificationPlansRequest,
                      ListRestoreVerificationPlansResponse,
                      RestoreVerificationPlan>
                  pageContext =
                      PageContext.create(
                          callable,
                          LIST_RESTORE_VERIFICATION_PLANS_PAGE_STR_DESC,
                          request,
                          context);
              return ListRestoreVerificationPlansPagedResponse.createAsync(
                  pageContext, futureResponse);
            }
          };

  private static final PagedListResponseFactory<
          ListBackupVaultsRequest, ListBackupVaultsResponse, ListBackupVaultsPagedResponse>
      LIST_BACKUP_VAULTS_PAGE_STR_FACT =
          new PagedListResponseFactory<
              ListBackupVaultsRequest, ListBackupVaultsResponse, ListBackupVaultsPagedResponse>() {
            @Override
            public ApiFuture<ListBackupVaultsPagedResponse> getFuturePagedResponse(
                UnaryCallable<ListBackupVaultsRequest, ListBackupVaultsResponse> callable,
                ListBackupVaultsRequest request,
                ApiCallContext context,
                ApiFuture<ListBackupVaultsResponse> futureResponse) {
              PageContext<ListBackupVaultsRequest, ListBackupVaultsResponse, BackupVault>
                  pageContext =
                      PageContext.create(
                          callable, LIST_BACKUP_VAULTS_PAGE_STR_DESC, request, context);
              return ListBackupVaultsPagedResponse.createAsync(pageContext, futureResponse);
            }
          };

  private static final PagedListResponseFactory<
          FetchUsableBackupVaultsRequest,
          FetchUsableBackupVaultsResponse,
          FetchUsableBackupVaultsPagedResponse>
      FETCH_USABLE_BACKUP_VAULTS_PAGE_STR_FACT =
          new PagedListResponseFactory<
              FetchUsableBackupVaultsRequest,
              FetchUsableBackupVaultsResponse,
              FetchUsableBackupVaultsPagedResponse>() {
            @Override
            public ApiFuture<FetchUsableBackupVaultsPagedResponse> getFuturePagedResponse(
                UnaryCallable<FetchUsableBackupVaultsRequest, FetchUsableBackupVaultsResponse>
                    callable,
                FetchUsableBackupVaultsRequest request,
                ApiCallContext context,
                ApiFuture<FetchUsableBackupVaultsResponse> futureResponse) {
              PageContext<
                      FetchUsableBackupVaultsRequest, FetchUsableBackupVaultsResponse, BackupVault>
                  pageContext =
                      PageContext.create(
                          callable, FETCH_USABLE_BACKUP_VAULTS_PAGE_STR_DESC, request, context);
              return FetchUsableBackupVaultsPagedResponse.createAsync(pageContext, futureResponse);
            }
          };

  private static final PagedListResponseFactory<
          ListDataSourcesRequest, ListDataSourcesResponse, ListDataSourcesPagedResponse>
      LIST_DATA_SOURCES_PAGE_STR_FACT =
          new PagedListResponseFactory<
              ListDataSourcesRequest, ListDataSourcesResponse, ListDataSourcesPagedResponse>() {
            @Override
            public ApiFuture<ListDataSourcesPagedResponse> getFuturePagedResponse(
                UnaryCallable<ListDataSourcesRequest, ListDataSourcesResponse> callable,
                ListDataSourcesRequest request,
                ApiCallContext context,
                ApiFuture<ListDataSourcesResponse> futureResponse) {
              PageContext<ListDataSourcesRequest, ListDataSourcesResponse, DataSource> pageContext =
                  PageContext.create(callable, LIST_DATA_SOURCES_PAGE_STR_DESC, request, context);
              return ListDataSourcesPagedResponse.createAsync(pageContext, futureResponse);
            }
          };

  private static final PagedListResponseFactory<
          ListBackupsRequest, ListBackupsResponse, ListBackupsPagedResponse>
      LIST_BACKUPS_PAGE_STR_FACT =
          new PagedListResponseFactory<
              ListBackupsRequest, ListBackupsResponse, ListBackupsPagedResponse>() {
            @Override
            public ApiFuture<ListBackupsPagedResponse> getFuturePagedResponse(
                UnaryCallable<ListBackupsRequest, ListBackupsResponse> callable,
                ListBackupsRequest request,
                ApiCallContext context,
                ApiFuture<ListBackupsResponse> futureResponse) {
              PageContext<ListBackupsRequest, ListBackupsResponse, Backup> pageContext =
                  PageContext.create(callable, LIST_BACKUPS_PAGE_STR_DESC, request, context);
              return ListBackupsPagedResponse.createAsync(pageContext, futureResponse);
            }
          };

  private static final PagedListResponseFactory<
          FetchBackupsForResourceTypeRequest,
          FetchBackupsForResourceTypeResponse,
          FetchBackupsForResourceTypePagedResponse>
      FETCH_BACKUPS_FOR_RESOURCE_TYPE_PAGE_STR_FACT =
          new PagedListResponseFactory<
              FetchBackupsForResourceTypeRequest,
              FetchBackupsForResourceTypeResponse,
              FetchBackupsForResourceTypePagedResponse>() {
            @Override
            public ApiFuture<FetchBackupsForResourceTypePagedResponse> getFuturePagedResponse(
                UnaryCallable<
                        FetchBackupsForResourceTypeRequest, FetchBackupsForResourceTypeResponse>
                    callable,
                FetchBackupsForResourceTypeRequest request,
                ApiCallContext context,
                ApiFuture<FetchBackupsForResourceTypeResponse> futureResponse) {
              PageContext<
                      FetchBackupsForResourceTypeRequest,
                      FetchBackupsForResourceTypeResponse,
                      Backup>
                  pageContext =
                      PageContext.create(
                          callable,
                          FETCH_BACKUPS_FOR_RESOURCE_TYPE_PAGE_STR_DESC,
                          request,
                          context);
              return FetchBackupsForResourceTypePagedResponse.createAsync(
                  pageContext, futureResponse);
            }
          };

  private static final PagedListResponseFactory<
          ListBackupPlansRequest, ListBackupPlansResponse, ListBackupPlansPagedResponse>
      LIST_BACKUP_PLANS_PAGE_STR_FACT =
          new PagedListResponseFactory<
              ListBackupPlansRequest, ListBackupPlansResponse, ListBackupPlansPagedResponse>() {
            @Override
            public ApiFuture<ListBackupPlansPagedResponse> getFuturePagedResponse(
                UnaryCallable<ListBackupPlansRequest, ListBackupPlansResponse> callable,
                ListBackupPlansRequest request,
                ApiCallContext context,
                ApiFuture<ListBackupPlansResponse> futureResponse) {
              PageContext<ListBackupPlansRequest, ListBackupPlansResponse, BackupPlan> pageContext =
                  PageContext.create(callable, LIST_BACKUP_PLANS_PAGE_STR_DESC, request, context);
              return ListBackupPlansPagedResponse.createAsync(pageContext, futureResponse);
            }
          };

  private static final PagedListResponseFactory<
          ListBackupPlanRevisionsRequest,
          ListBackupPlanRevisionsResponse,
          ListBackupPlanRevisionsPagedResponse>
      LIST_BACKUP_PLAN_REVISIONS_PAGE_STR_FACT =
          new PagedListResponseFactory<
              ListBackupPlanRevisionsRequest,
              ListBackupPlanRevisionsResponse,
              ListBackupPlanRevisionsPagedResponse>() {
            @Override
            public ApiFuture<ListBackupPlanRevisionsPagedResponse> getFuturePagedResponse(
                UnaryCallable<ListBackupPlanRevisionsRequest, ListBackupPlanRevisionsResponse>
                    callable,
                ListBackupPlanRevisionsRequest request,
                ApiCallContext context,
                ApiFuture<ListBackupPlanRevisionsResponse> futureResponse) {
              PageContext<
                      ListBackupPlanRevisionsRequest,
                      ListBackupPlanRevisionsResponse,
                      BackupPlanRevision>
                  pageContext =
                      PageContext.create(
                          callable, LIST_BACKUP_PLAN_REVISIONS_PAGE_STR_DESC, request, context);
              return ListBackupPlanRevisionsPagedResponse.createAsync(pageContext, futureResponse);
            }
          };

  private static final PagedListResponseFactory<
          ListBackupPlanAssociationsRequest,
          ListBackupPlanAssociationsResponse,
          ListBackupPlanAssociationsPagedResponse>
      LIST_BACKUP_PLAN_ASSOCIATIONS_PAGE_STR_FACT =
          new PagedListResponseFactory<
              ListBackupPlanAssociationsRequest,
              ListBackupPlanAssociationsResponse,
              ListBackupPlanAssociationsPagedResponse>() {
            @Override
            public ApiFuture<ListBackupPlanAssociationsPagedResponse> getFuturePagedResponse(
                UnaryCallable<ListBackupPlanAssociationsRequest, ListBackupPlanAssociationsResponse>
                    callable,
                ListBackupPlanAssociationsRequest request,
                ApiCallContext context,
                ApiFuture<ListBackupPlanAssociationsResponse> futureResponse) {
              PageContext<
                      ListBackupPlanAssociationsRequest,
                      ListBackupPlanAssociationsResponse,
                      BackupPlanAssociation>
                  pageContext =
                      PageContext.create(
                          callable, LIST_BACKUP_PLAN_ASSOCIATIONS_PAGE_STR_DESC, request, context);
              return ListBackupPlanAssociationsPagedResponse.createAsync(
                  pageContext, futureResponse);
            }
          };

  private static final PagedListResponseFactory<
          FetchBackupPlanAssociationsForResourceTypeRequest,
          FetchBackupPlanAssociationsForResourceTypeResponse,
          FetchBackupPlanAssociationsForResourceTypePagedResponse>
      FETCH_BACKUP_PLAN_ASSOCIATIONS_FOR_RESOURCE_TYPE_PAGE_STR_FACT =
          new PagedListResponseFactory<
              FetchBackupPlanAssociationsForResourceTypeRequest,
              FetchBackupPlanAssociationsForResourceTypeResponse,
              FetchBackupPlanAssociationsForResourceTypePagedResponse>() {
            @Override
            public ApiFuture<FetchBackupPlanAssociationsForResourceTypePagedResponse>
                getFuturePagedResponse(
                    UnaryCallable<
                            FetchBackupPlanAssociationsForResourceTypeRequest,
                            FetchBackupPlanAssociationsForResourceTypeResponse>
                        callable,
                    FetchBackupPlanAssociationsForResourceTypeRequest request,
                    ApiCallContext context,
                    ApiFuture<FetchBackupPlanAssociationsForResourceTypeResponse> futureResponse) {
              PageContext<
                      FetchBackupPlanAssociationsForResourceTypeRequest,
                      FetchBackupPlanAssociationsForResourceTypeResponse,
                      BackupPlanAssociation>
                  pageContext =
                      PageContext.create(
                          callable,
                          FETCH_BACKUP_PLAN_ASSOCIATIONS_FOR_RESOURCE_TYPE_PAGE_STR_DESC,
                          request,
                          context);
              return FetchBackupPlanAssociationsForResourceTypePagedResponse.createAsync(
                  pageContext, futureResponse);
            }
          };

  private static final PagedListResponseFactory<
          ListDataSourceReferencesRequest,
          ListDataSourceReferencesResponse,
          ListDataSourceReferencesPagedResponse>
      LIST_DATA_SOURCE_REFERENCES_PAGE_STR_FACT =
          new PagedListResponseFactory<
              ListDataSourceReferencesRequest,
              ListDataSourceReferencesResponse,
              ListDataSourceReferencesPagedResponse>() {
            @Override
            public ApiFuture<ListDataSourceReferencesPagedResponse> getFuturePagedResponse(
                UnaryCallable<ListDataSourceReferencesRequest, ListDataSourceReferencesResponse>
                    callable,
                ListDataSourceReferencesRequest request,
                ApiCallContext context,
                ApiFuture<ListDataSourceReferencesResponse> futureResponse) {
              PageContext<
                      ListDataSourceReferencesRequest,
                      ListDataSourceReferencesResponse,
                      DataSourceReference>
                  pageContext =
                      PageContext.create(
                          callable, LIST_DATA_SOURCE_REFERENCES_PAGE_STR_DESC, request, context);
              return ListDataSourceReferencesPagedResponse.createAsync(pageContext, futureResponse);
            }
          };

  private static final PagedListResponseFactory<
          FetchDataSourceReferencesForResourceTypeRequest,
          FetchDataSourceReferencesForResourceTypeResponse,
          FetchDataSourceReferencesForResourceTypePagedResponse>
      FETCH_DATA_SOURCE_REFERENCES_FOR_RESOURCE_TYPE_PAGE_STR_FACT =
          new PagedListResponseFactory<
              FetchDataSourceReferencesForResourceTypeRequest,
              FetchDataSourceReferencesForResourceTypeResponse,
              FetchDataSourceReferencesForResourceTypePagedResponse>() {
            @Override
            public ApiFuture<FetchDataSourceReferencesForResourceTypePagedResponse>
                getFuturePagedResponse(
                    UnaryCallable<
                            FetchDataSourceReferencesForResourceTypeRequest,
                            FetchDataSourceReferencesForResourceTypeResponse>
                        callable,
                    FetchDataSourceReferencesForResourceTypeRequest request,
                    ApiCallContext context,
                    ApiFuture<FetchDataSourceReferencesForResourceTypeResponse> futureResponse) {
              PageContext<
                      FetchDataSourceReferencesForResourceTypeRequest,
                      FetchDataSourceReferencesForResourceTypeResponse,
                      DataSourceReference>
                  pageContext =
                      PageContext.create(
                          callable,
                          FETCH_DATA_SOURCE_REFERENCES_FOR_RESOURCE_TYPE_PAGE_STR_DESC,
                          request,
                          context);
              return FetchDataSourceReferencesForResourceTypePagedResponse.createAsync(
                  pageContext, futureResponse);
            }
          };

  private static final PagedListResponseFactory<
          ListAutoProtectionPoliciesRequest,
          ListAutoProtectionPoliciesResponse,
          ListAutoProtectionPoliciesPagedResponse>
      LIST_AUTO_PROTECTION_POLICIES_PAGE_STR_FACT =
          new PagedListResponseFactory<
              ListAutoProtectionPoliciesRequest,
              ListAutoProtectionPoliciesResponse,
              ListAutoProtectionPoliciesPagedResponse>() {
            @Override
            public ApiFuture<ListAutoProtectionPoliciesPagedResponse> getFuturePagedResponse(
                UnaryCallable<ListAutoProtectionPoliciesRequest, ListAutoProtectionPoliciesResponse>
                    callable,
                ListAutoProtectionPoliciesRequest request,
                ApiCallContext context,
                ApiFuture<ListAutoProtectionPoliciesResponse> futureResponse) {
              PageContext<
                      ListAutoProtectionPoliciesRequest,
                      ListAutoProtectionPoliciesResponse,
                      AutoProtectionPolicy>
                  pageContext =
                      PageContext.create(
                          callable, LIST_AUTO_PROTECTION_POLICIES_PAGE_STR_DESC, request, context);
              return ListAutoProtectionPoliciesPagedResponse.createAsync(
                  pageContext, futureResponse);
            }
          };

  private static final PagedListResponseFactory<
          ListAutoProtectionPolicyBindingsRequest,
          ListAutoProtectionPolicyBindingsResponse,
          ListAutoProtectionPolicyBindingsPagedResponse>
      LIST_AUTO_PROTECTION_POLICY_BINDINGS_PAGE_STR_FACT =
          new PagedListResponseFactory<
              ListAutoProtectionPolicyBindingsRequest,
              ListAutoProtectionPolicyBindingsResponse,
              ListAutoProtectionPolicyBindingsPagedResponse>() {
            @Override
            public ApiFuture<ListAutoProtectionPolicyBindingsPagedResponse> getFuturePagedResponse(
                UnaryCallable<
                        ListAutoProtectionPolicyBindingsRequest,
                        ListAutoProtectionPolicyBindingsResponse>
                    callable,
                ListAutoProtectionPolicyBindingsRequest request,
                ApiCallContext context,
                ApiFuture<ListAutoProtectionPolicyBindingsResponse> futureResponse) {
              PageContext<
                      ListAutoProtectionPolicyBindingsRequest,
                      ListAutoProtectionPolicyBindingsResponse,
                      AutoProtectionPolicyBinding>
                  pageContext =
                      PageContext.create(
                          callable,
                          LIST_AUTO_PROTECTION_POLICY_BINDINGS_PAGE_STR_DESC,
                          request,
                          context);
              return ListAutoProtectionPolicyBindingsPagedResponse.createAsync(
                  pageContext, futureResponse);
            }
          };

  private static final PagedListResponseFactory<
          ListAppliedAutoProtectionPoliciesRequest,
          ListAppliedAutoProtectionPoliciesResponse,
          ListAppliedAutoProtectionPoliciesPagedResponse>
      LIST_APPLIED_AUTO_PROTECTION_POLICIES_PAGE_STR_FACT =
          new PagedListResponseFactory<
              ListAppliedAutoProtectionPoliciesRequest,
              ListAppliedAutoProtectionPoliciesResponse,
              ListAppliedAutoProtectionPoliciesPagedResponse>() {
            @Override
            public ApiFuture<ListAppliedAutoProtectionPoliciesPagedResponse> getFuturePagedResponse(
                UnaryCallable<
                        ListAppliedAutoProtectionPoliciesRequest,
                        ListAppliedAutoProtectionPoliciesResponse>
                    callable,
                ListAppliedAutoProtectionPoliciesRequest request,
                ApiCallContext context,
                ApiFuture<ListAppliedAutoProtectionPoliciesResponse> futureResponse) {
              PageContext<
                      ListAppliedAutoProtectionPoliciesRequest,
                      ListAppliedAutoProtectionPoliciesResponse,
                      AppliedAutoProtectionPolicy>
                  pageContext =
                      PageContext.create(
                          callable,
                          LIST_APPLIED_AUTO_PROTECTION_POLICIES_PAGE_STR_DESC,
                          request,
                          context);
              return ListAppliedAutoProtectionPoliciesPagedResponse.createAsync(
                  pageContext, futureResponse);
            }
          };

  private static final PagedListResponseFactory<
          ListBindingMatchingResourcesRequest,
          ListBindingMatchingResourcesResponse,
          ListBindingMatchingResourcesPagedResponse>
      LIST_BINDING_MATCHING_RESOURCES_PAGE_STR_FACT =
          new PagedListResponseFactory<
              ListBindingMatchingResourcesRequest,
              ListBindingMatchingResourcesResponse,
              ListBindingMatchingResourcesPagedResponse>() {
            @Override
            public ApiFuture<ListBindingMatchingResourcesPagedResponse> getFuturePagedResponse(
                UnaryCallable<
                        ListBindingMatchingResourcesRequest, ListBindingMatchingResourcesResponse>
                    callable,
                ListBindingMatchingResourcesRequest request,
                ApiCallContext context,
                ApiFuture<ListBindingMatchingResourcesResponse> futureResponse) {
              PageContext<
                      ListBindingMatchingResourcesRequest,
                      ListBindingMatchingResourcesResponse,
                      BindingMatchingResource>
                  pageContext =
                      PageContext.create(
                          callable,
                          LIST_BINDING_MATCHING_RESOURCES_PAGE_STR_DESC,
                          request,
                          context);
              return ListBindingMatchingResourcesPagedResponse.createAsync(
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

  /** Returns the object with the settings used for calls to listManagementServers. */
  public PagedCallSettings<
          ListManagementServersRequest,
          ListManagementServersResponse,
          ListManagementServersPagedResponse>
      listManagementServersSettings() {
    return listManagementServersSettings;
  }

  /** Returns the object with the settings used for calls to getManagementServer. */
  public UnaryCallSettings<GetManagementServerRequest, ManagementServer>
      getManagementServerSettings() {
    return getManagementServerSettings;
  }

  /** Returns the object with the settings used for calls to createManagementServer. */
  public UnaryCallSettings<CreateManagementServerRequest, Operation>
      createManagementServerSettings() {
    return createManagementServerSettings;
  }

  /** Returns the object with the settings used for calls to createManagementServer. */
  public OperationCallSettings<CreateManagementServerRequest, ManagementServer, OperationMetadata>
      createManagementServerOperationSettings() {
    return createManagementServerOperationSettings;
  }

  /** Returns the object with the settings used for calls to deleteManagementServer. */
  public UnaryCallSettings<DeleteManagementServerRequest, Operation>
      deleteManagementServerSettings() {
    return deleteManagementServerSettings;
  }

  /** Returns the object with the settings used for calls to deleteManagementServer. */
  public OperationCallSettings<DeleteManagementServerRequest, Empty, OperationMetadata>
      deleteManagementServerOperationSettings() {
    return deleteManagementServerOperationSettings;
  }

  /** Returns the object with the settings used for calls to createRestoreTemplate. */
  public UnaryCallSettings<CreateRestoreTemplateRequest, Operation>
      createRestoreTemplateSettings() {
    return createRestoreTemplateSettings;
  }

  /** Returns the object with the settings used for calls to createRestoreTemplate. */
  public OperationCallSettings<CreateRestoreTemplateRequest, RestoreTemplate, OperationMetadata>
      createRestoreTemplateOperationSettings() {
    return createRestoreTemplateOperationSettings;
  }

  /** Returns the object with the settings used for calls to getRestoreTemplate. */
  public UnaryCallSettings<GetRestoreTemplateRequest, RestoreTemplate>
      getRestoreTemplateSettings() {
    return getRestoreTemplateSettings;
  }

  /** Returns the object with the settings used for calls to listRestoreTemplates. */
  public PagedCallSettings<
          ListRestoreTemplatesRequest,
          ListRestoreTemplatesResponse,
          ListRestoreTemplatesPagedResponse>
      listRestoreTemplatesSettings() {
    return listRestoreTemplatesSettings;
  }

  /** Returns the object with the settings used for calls to updateRestoreTemplate. */
  public UnaryCallSettings<UpdateRestoreTemplateRequest, Operation>
      updateRestoreTemplateSettings() {
    return updateRestoreTemplateSettings;
  }

  /** Returns the object with the settings used for calls to updateRestoreTemplate. */
  public OperationCallSettings<UpdateRestoreTemplateRequest, RestoreTemplate, OperationMetadata>
      updateRestoreTemplateOperationSettings() {
    return updateRestoreTemplateOperationSettings;
  }

  /** Returns the object with the settings used for calls to deleteRestoreTemplate. */
  public UnaryCallSettings<DeleteRestoreTemplateRequest, Operation>
      deleteRestoreTemplateSettings() {
    return deleteRestoreTemplateSettings;
  }

  /** Returns the object with the settings used for calls to deleteRestoreTemplate. */
  public OperationCallSettings<DeleteRestoreTemplateRequest, Empty, OperationMetadata>
      deleteRestoreTemplateOperationSettings() {
    return deleteRestoreTemplateOperationSettings;
  }

  /** Returns the object with the settings used for calls to runRestoreTemplate. */
  public UnaryCallSettings<RunRestoreTemplateRequest, Operation> runRestoreTemplateSettings() {
    return runRestoreTemplateSettings;
  }

  /** Returns the object with the settings used for calls to runRestoreTemplate. */
  public OperationCallSettings<
          RunRestoreTemplateRequest, RunRestoreTemplateResponse, OperationMetadata>
      runRestoreTemplateOperationSettings() {
    return runRestoreTemplateOperationSettings;
  }

  /** Returns the object with the settings used for calls to getRestoreTemplateExecution. */
  public UnaryCallSettings<GetRestoreTemplateExecutionRequest, RestoreTemplateExecution>
      getRestoreTemplateExecutionSettings() {
    return getRestoreTemplateExecutionSettings;
  }

  /** Returns the object with the settings used for calls to listRestoreTemplateExecutions. */
  public PagedCallSettings<
          ListRestoreTemplateExecutionsRequest,
          ListRestoreTemplateExecutionsResponse,
          ListRestoreTemplateExecutionsPagedResponse>
      listRestoreTemplateExecutionsSettings() {
    return listRestoreTemplateExecutionsSettings;
  }

  /** Returns the object with the settings used for calls to triggerRestoreCleanup. */
  public UnaryCallSettings<TriggerRestoreCleanupRequest, Operation>
      triggerRestoreCleanupSettings() {
    return triggerRestoreCleanupSettings;
  }

  /** Returns the object with the settings used for calls to triggerRestoreCleanup. */
  public OperationCallSettings<
          TriggerRestoreCleanupRequest, RestoreTemplateExecution, OperationMetadata>
      triggerRestoreCleanupOperationSettings() {
    return triggerRestoreCleanupOperationSettings;
  }

  /** Returns the object with the settings used for calls to createRestoreVerificationPlan. */
  public UnaryCallSettings<CreateRestoreVerificationPlanRequest, Operation>
      createRestoreVerificationPlanSettings() {
    return createRestoreVerificationPlanSettings;
  }

  /** Returns the object with the settings used for calls to createRestoreVerificationPlan. */
  public OperationCallSettings<
          CreateRestoreVerificationPlanRequest, RestoreVerificationPlan, OperationMetadata>
      createRestoreVerificationPlanOperationSettings() {
    return createRestoreVerificationPlanOperationSettings;
  }

  /**
   * Returns the object with the settings used for calls to
   * createRestoreVerificationPlanAssociation.
   */
  public UnaryCallSettings<CreateRestoreVerificationPlanAssociationRequest, Operation>
      createRestoreVerificationPlanAssociationSettings() {
    return createRestoreVerificationPlanAssociationSettings;
  }

  /**
   * Returns the object with the settings used for calls to
   * createRestoreVerificationPlanAssociation.
   */
  public OperationCallSettings<
          CreateRestoreVerificationPlanAssociationRequest,
          RestoreVerificationPlanAssociation,
          OperationMetadata>
      createRestoreVerificationPlanAssociationOperationSettings() {
    return createRestoreVerificationPlanAssociationOperationSettings;
  }

  /**
   * Returns the object with the settings used for calls to getRestoreVerificationPlanAssociation.
   */
  public UnaryCallSettings<
          GetRestoreVerificationPlanAssociationRequest, RestoreVerificationPlanAssociation>
      getRestoreVerificationPlanAssociationSettings() {
    return getRestoreVerificationPlanAssociationSettings;
  }

  /**
   * Returns the object with the settings used for calls to listRestoreVerificationPlanAssociations.
   */
  public PagedCallSettings<
          ListRestoreVerificationPlanAssociationsRequest,
          ListRestoreVerificationPlanAssociationsResponse,
          ListRestoreVerificationPlanAssociationsPagedResponse>
      listRestoreVerificationPlanAssociationsSettings() {
    return listRestoreVerificationPlanAssociationsSettings;
  }

  /**
   * Returns the object with the settings used for calls to
   * deleteRestoreVerificationPlanAssociation.
   */
  public UnaryCallSettings<DeleteRestoreVerificationPlanAssociationRequest, Operation>
      deleteRestoreVerificationPlanAssociationSettings() {
    return deleteRestoreVerificationPlanAssociationSettings;
  }

  /**
   * Returns the object with the settings used for calls to
   * deleteRestoreVerificationPlanAssociation.
   */
  public OperationCallSettings<
          DeleteRestoreVerificationPlanAssociationRequest, Empty, OperationMetadata>
      deleteRestoreVerificationPlanAssociationOperationSettings() {
    return deleteRestoreVerificationPlanAssociationOperationSettings;
  }

  /** Returns the object with the settings used for calls to triggerRestoreVerification. */
  public UnaryCallSettings<TriggerRestoreVerificationRequest, Operation>
      triggerRestoreVerificationSettings() {
    return triggerRestoreVerificationSettings;
  }

  /** Returns the object with the settings used for calls to triggerRestoreVerification. */
  public OperationCallSettings<
          TriggerRestoreVerificationRequest, TriggerRestoreVerificationResponse, OperationMetadata>
      triggerRestoreVerificationOperationSettings() {
    return triggerRestoreVerificationOperationSettings;
  }

  /** Returns the object with the settings used for calls to getRestoreVerificationPlan. */
  public UnaryCallSettings<GetRestoreVerificationPlanRequest, RestoreVerificationPlan>
      getRestoreVerificationPlanSettings() {
    return getRestoreVerificationPlanSettings;
  }

  /** Returns the object with the settings used for calls to listRestoreVerificationPlans. */
  public PagedCallSettings<
          ListRestoreVerificationPlansRequest,
          ListRestoreVerificationPlansResponse,
          ListRestoreVerificationPlansPagedResponse>
      listRestoreVerificationPlansSettings() {
    return listRestoreVerificationPlansSettings;
  }

  /** Returns the object with the settings used for calls to deleteRestoreVerificationPlan. */
  public UnaryCallSettings<DeleteRestoreVerificationPlanRequest, Operation>
      deleteRestoreVerificationPlanSettings() {
    return deleteRestoreVerificationPlanSettings;
  }

  /** Returns the object with the settings used for calls to deleteRestoreVerificationPlan. */
  public OperationCallSettings<DeleteRestoreVerificationPlanRequest, Empty, OperationMetadata>
      deleteRestoreVerificationPlanOperationSettings() {
    return deleteRestoreVerificationPlanOperationSettings;
  }

  /** Returns the object with the settings used for calls to createBackupVault. */
  public UnaryCallSettings<CreateBackupVaultRequest, Operation> createBackupVaultSettings() {
    return createBackupVaultSettings;
  }

  /** Returns the object with the settings used for calls to createBackupVault. */
  public OperationCallSettings<CreateBackupVaultRequest, BackupVault, OperationMetadata>
      createBackupVaultOperationSettings() {
    return createBackupVaultOperationSettings;
  }

  /** Returns the object with the settings used for calls to listBackupVaults. */
  public PagedCallSettings<
          ListBackupVaultsRequest, ListBackupVaultsResponse, ListBackupVaultsPagedResponse>
      listBackupVaultsSettings() {
    return listBackupVaultsSettings;
  }

  /** Returns the object with the settings used for calls to fetchUsableBackupVaults. */
  public PagedCallSettings<
          FetchUsableBackupVaultsRequest,
          FetchUsableBackupVaultsResponse,
          FetchUsableBackupVaultsPagedResponse>
      fetchUsableBackupVaultsSettings() {
    return fetchUsableBackupVaultsSettings;
  }

  /** Returns the object with the settings used for calls to getBackupVault. */
  public UnaryCallSettings<GetBackupVaultRequest, BackupVault> getBackupVaultSettings() {
    return getBackupVaultSettings;
  }

  /** Returns the object with the settings used for calls to updateBackupVault. */
  public UnaryCallSettings<UpdateBackupVaultRequest, Operation> updateBackupVaultSettings() {
    return updateBackupVaultSettings;
  }

  /** Returns the object with the settings used for calls to updateBackupVault. */
  public OperationCallSettings<UpdateBackupVaultRequest, BackupVault, OperationMetadata>
      updateBackupVaultOperationSettings() {
    return updateBackupVaultOperationSettings;
  }

  /** Returns the object with the settings used for calls to deleteBackupVault. */
  public UnaryCallSettings<DeleteBackupVaultRequest, Operation> deleteBackupVaultSettings() {
    return deleteBackupVaultSettings;
  }

  /** Returns the object with the settings used for calls to deleteBackupVault. */
  public OperationCallSettings<DeleteBackupVaultRequest, Empty, OperationMetadata>
      deleteBackupVaultOperationSettings() {
    return deleteBackupVaultOperationSettings;
  }

  /** Returns the object with the settings used for calls to listDataSources. */
  public PagedCallSettings<
          ListDataSourcesRequest, ListDataSourcesResponse, ListDataSourcesPagedResponse>
      listDataSourcesSettings() {
    return listDataSourcesSettings;
  }

  /** Returns the object with the settings used for calls to getDataSource. */
  public UnaryCallSettings<GetDataSourceRequest, DataSource> getDataSourceSettings() {
    return getDataSourceSettings;
  }

  /** Returns the object with the settings used for calls to updateDataSource. */
  public UnaryCallSettings<UpdateDataSourceRequest, Operation> updateDataSourceSettings() {
    return updateDataSourceSettings;
  }

  /** Returns the object with the settings used for calls to updateDataSource. */
  public OperationCallSettings<UpdateDataSourceRequest, DataSource, OperationMetadata>
      updateDataSourceOperationSettings() {
    return updateDataSourceOperationSettings;
  }

  /** Returns the object with the settings used for calls to listBackups. */
  public PagedCallSettings<ListBackupsRequest, ListBackupsResponse, ListBackupsPagedResponse>
      listBackupsSettings() {
    return listBackupsSettings;
  }

  /** Returns the object with the settings used for calls to fetchBackupsForResourceType. */
  public PagedCallSettings<
          FetchBackupsForResourceTypeRequest,
          FetchBackupsForResourceTypeResponse,
          FetchBackupsForResourceTypePagedResponse>
      fetchBackupsForResourceTypeSettings() {
    return fetchBackupsForResourceTypeSettings;
  }

  /** Returns the object with the settings used for calls to getBackup. */
  public UnaryCallSettings<GetBackupRequest, Backup> getBackupSettings() {
    return getBackupSettings;
  }

  /** Returns the object with the settings used for calls to updateBackup. */
  public UnaryCallSettings<UpdateBackupRequest, Operation> updateBackupSettings() {
    return updateBackupSettings;
  }

  /** Returns the object with the settings used for calls to updateBackup. */
  public OperationCallSettings<UpdateBackupRequest, Backup, OperationMetadata>
      updateBackupOperationSettings() {
    return updateBackupOperationSettings;
  }

  /** Returns the object with the settings used for calls to deleteBackup. */
  public UnaryCallSettings<DeleteBackupRequest, Operation> deleteBackupSettings() {
    return deleteBackupSettings;
  }

  /** Returns the object with the settings used for calls to deleteBackup. */
  public OperationCallSettings<DeleteBackupRequest, Backup, OperationMetadata>
      deleteBackupOperationSettings() {
    return deleteBackupOperationSettings;
  }

  /** Returns the object with the settings used for calls to restoreBackup. */
  public UnaryCallSettings<RestoreBackupRequest, Operation> restoreBackupSettings() {
    return restoreBackupSettings;
  }

  /** Returns the object with the settings used for calls to restoreBackup. */
  public OperationCallSettings<RestoreBackupRequest, RestoreBackupResponse, OperationMetadata>
      restoreBackupOperationSettings() {
    return restoreBackupOperationSettings;
  }

  /** Returns the object with the settings used for calls to createBackupPlan. */
  public UnaryCallSettings<CreateBackupPlanRequest, Operation> createBackupPlanSettings() {
    return createBackupPlanSettings;
  }

  /** Returns the object with the settings used for calls to createBackupPlan. */
  public OperationCallSettings<CreateBackupPlanRequest, BackupPlan, OperationMetadata>
      createBackupPlanOperationSettings() {
    return createBackupPlanOperationSettings;
  }

  /** Returns the object with the settings used for calls to updateBackupPlan. */
  public UnaryCallSettings<UpdateBackupPlanRequest, Operation> updateBackupPlanSettings() {
    return updateBackupPlanSettings;
  }

  /** Returns the object with the settings used for calls to updateBackupPlan. */
  public OperationCallSettings<UpdateBackupPlanRequest, BackupPlan, OperationMetadata>
      updateBackupPlanOperationSettings() {
    return updateBackupPlanOperationSettings;
  }

  /** Returns the object with the settings used for calls to getBackupPlan. */
  public UnaryCallSettings<GetBackupPlanRequest, BackupPlan> getBackupPlanSettings() {
    return getBackupPlanSettings;
  }

  /** Returns the object with the settings used for calls to listBackupPlans. */
  public PagedCallSettings<
          ListBackupPlansRequest, ListBackupPlansResponse, ListBackupPlansPagedResponse>
      listBackupPlansSettings() {
    return listBackupPlansSettings;
  }

  /** Returns the object with the settings used for calls to deleteBackupPlan. */
  public UnaryCallSettings<DeleteBackupPlanRequest, Operation> deleteBackupPlanSettings() {
    return deleteBackupPlanSettings;
  }

  /** Returns the object with the settings used for calls to deleteBackupPlan. */
  public OperationCallSettings<DeleteBackupPlanRequest, Empty, OperationMetadata>
      deleteBackupPlanOperationSettings() {
    return deleteBackupPlanOperationSettings;
  }

  /** Returns the object with the settings used for calls to getBackupPlanRevision. */
  public UnaryCallSettings<GetBackupPlanRevisionRequest, BackupPlanRevision>
      getBackupPlanRevisionSettings() {
    return getBackupPlanRevisionSettings;
  }

  /** Returns the object with the settings used for calls to listBackupPlanRevisions. */
  public PagedCallSettings<
          ListBackupPlanRevisionsRequest,
          ListBackupPlanRevisionsResponse,
          ListBackupPlanRevisionsPagedResponse>
      listBackupPlanRevisionsSettings() {
    return listBackupPlanRevisionsSettings;
  }

  /** Returns the object with the settings used for calls to createBackupPlanAssociation. */
  public UnaryCallSettings<CreateBackupPlanAssociationRequest, Operation>
      createBackupPlanAssociationSettings() {
    return createBackupPlanAssociationSettings;
  }

  /** Returns the object with the settings used for calls to createBackupPlanAssociation. */
  public OperationCallSettings<
          CreateBackupPlanAssociationRequest, BackupPlanAssociation, OperationMetadata>
      createBackupPlanAssociationOperationSettings() {
    return createBackupPlanAssociationOperationSettings;
  }

  /** Returns the object with the settings used for calls to updateBackupPlanAssociation. */
  public UnaryCallSettings<UpdateBackupPlanAssociationRequest, Operation>
      updateBackupPlanAssociationSettings() {
    return updateBackupPlanAssociationSettings;
  }

  /** Returns the object with the settings used for calls to updateBackupPlanAssociation. */
  public OperationCallSettings<
          UpdateBackupPlanAssociationRequest, BackupPlanAssociation, OperationMetadata>
      updateBackupPlanAssociationOperationSettings() {
    return updateBackupPlanAssociationOperationSettings;
  }

  /** Returns the object with the settings used for calls to getBackupPlanAssociation. */
  public UnaryCallSettings<GetBackupPlanAssociationRequest, BackupPlanAssociation>
      getBackupPlanAssociationSettings() {
    return getBackupPlanAssociationSettings;
  }

  /** Returns the object with the settings used for calls to listBackupPlanAssociations. */
  public PagedCallSettings<
          ListBackupPlanAssociationsRequest,
          ListBackupPlanAssociationsResponse,
          ListBackupPlanAssociationsPagedResponse>
      listBackupPlanAssociationsSettings() {
    return listBackupPlanAssociationsSettings;
  }

  /**
   * Returns the object with the settings used for calls to
   * fetchBackupPlanAssociationsForResourceType.
   */
  public PagedCallSettings<
          FetchBackupPlanAssociationsForResourceTypeRequest,
          FetchBackupPlanAssociationsForResourceTypeResponse,
          FetchBackupPlanAssociationsForResourceTypePagedResponse>
      fetchBackupPlanAssociationsForResourceTypeSettings() {
    return fetchBackupPlanAssociationsForResourceTypeSettings;
  }

  /** Returns the object with the settings used for calls to deleteBackupPlanAssociation. */
  public UnaryCallSettings<DeleteBackupPlanAssociationRequest, Operation>
      deleteBackupPlanAssociationSettings() {
    return deleteBackupPlanAssociationSettings;
  }

  /** Returns the object with the settings used for calls to deleteBackupPlanAssociation. */
  public OperationCallSettings<DeleteBackupPlanAssociationRequest, Empty, OperationMetadata>
      deleteBackupPlanAssociationOperationSettings() {
    return deleteBackupPlanAssociationOperationSettings;
  }

  /** Returns the object with the settings used for calls to triggerBackup. */
  public UnaryCallSettings<TriggerBackupRequest, Operation> triggerBackupSettings() {
    return triggerBackupSettings;
  }

  /** Returns the object with the settings used for calls to triggerBackup. */
  public OperationCallSettings<TriggerBackupRequest, BackupPlanAssociation, OperationMetadata>
      triggerBackupOperationSettings() {
    return triggerBackupOperationSettings;
  }

  /** Returns the object with the settings used for calls to getDataSourceReference. */
  public UnaryCallSettings<GetDataSourceReferenceRequest, DataSourceReference>
      getDataSourceReferenceSettings() {
    return getDataSourceReferenceSettings;
  }

  /** Returns the object with the settings used for calls to listDataSourceReferences. */
  public PagedCallSettings<
          ListDataSourceReferencesRequest,
          ListDataSourceReferencesResponse,
          ListDataSourceReferencesPagedResponse>
      listDataSourceReferencesSettings() {
    return listDataSourceReferencesSettings;
  }

  /**
   * Returns the object with the settings used for calls to
   * fetchDataSourceReferencesForResourceType.
   */
  public PagedCallSettings<
          FetchDataSourceReferencesForResourceTypeRequest,
          FetchDataSourceReferencesForResourceTypeResponse,
          FetchDataSourceReferencesForResourceTypePagedResponse>
      fetchDataSourceReferencesForResourceTypeSettings() {
    return fetchDataSourceReferencesForResourceTypeSettings;
  }

  /** Returns the object with the settings used for calls to initializeService. */
  public UnaryCallSettings<InitializeServiceRequest, Operation> initializeServiceSettings() {
    return initializeServiceSettings;
  }

  /** Returns the object with the settings used for calls to initializeService. */
  public OperationCallSettings<
          InitializeServiceRequest, InitializeServiceResponse, OperationMetadata>
      initializeServiceOperationSettings() {
    return initializeServiceOperationSettings;
  }

  /** Returns the object with the settings used for calls to createAutoProtectionPolicy. */
  public UnaryCallSettings<CreateAutoProtectionPolicyRequest, Operation>
      createAutoProtectionPolicySettings() {
    return createAutoProtectionPolicySettings;
  }

  /** Returns the object with the settings used for calls to createAutoProtectionPolicy. */
  public OperationCallSettings<
          CreateAutoProtectionPolicyRequest, AutoProtectionPolicy, OperationMetadata>
      createAutoProtectionPolicyOperationSettings() {
    return createAutoProtectionPolicyOperationSettings;
  }

  /** Returns the object with the settings used for calls to listAutoProtectionPolicies. */
  public PagedCallSettings<
          ListAutoProtectionPoliciesRequest,
          ListAutoProtectionPoliciesResponse,
          ListAutoProtectionPoliciesPagedResponse>
      listAutoProtectionPoliciesSettings() {
    return listAutoProtectionPoliciesSettings;
  }

  /** Returns the object with the settings used for calls to getAutoProtectionPolicy. */
  public UnaryCallSettings<GetAutoProtectionPolicyRequest, AutoProtectionPolicy>
      getAutoProtectionPolicySettings() {
    return getAutoProtectionPolicySettings;
  }

  /** Returns the object with the settings used for calls to updateAutoProtectionPolicy. */
  public UnaryCallSettings<UpdateAutoProtectionPolicyRequest, Operation>
      updateAutoProtectionPolicySettings() {
    return updateAutoProtectionPolicySettings;
  }

  /** Returns the object with the settings used for calls to updateAutoProtectionPolicy. */
  public OperationCallSettings<
          UpdateAutoProtectionPolicyRequest, AutoProtectionPolicy, OperationMetadata>
      updateAutoProtectionPolicyOperationSettings() {
    return updateAutoProtectionPolicyOperationSettings;
  }

  /** Returns the object with the settings used for calls to deleteAutoProtectionPolicy. */
  public UnaryCallSettings<DeleteAutoProtectionPolicyRequest, Operation>
      deleteAutoProtectionPolicySettings() {
    return deleteAutoProtectionPolicySettings;
  }

  /** Returns the object with the settings used for calls to deleteAutoProtectionPolicy. */
  public OperationCallSettings<DeleteAutoProtectionPolicyRequest, Empty, OperationMetadata>
      deleteAutoProtectionPolicyOperationSettings() {
    return deleteAutoProtectionPolicyOperationSettings;
  }

  /** Returns the object with the settings used for calls to createAutoProtectionPolicyBinding. */
  public UnaryCallSettings<CreateAutoProtectionPolicyBindingRequest, Operation>
      createAutoProtectionPolicyBindingSettings() {
    return createAutoProtectionPolicyBindingSettings;
  }

  /** Returns the object with the settings used for calls to createAutoProtectionPolicyBinding. */
  public OperationCallSettings<
          CreateAutoProtectionPolicyBindingRequest, AutoProtectionPolicyBinding, OperationMetadata>
      createAutoProtectionPolicyBindingOperationSettings() {
    return createAutoProtectionPolicyBindingOperationSettings;
  }

  /** Returns the object with the settings used for calls to getAutoProtectionPolicyBinding. */
  public UnaryCallSettings<GetAutoProtectionPolicyBindingRequest, AutoProtectionPolicyBinding>
      getAutoProtectionPolicyBindingSettings() {
    return getAutoProtectionPolicyBindingSettings;
  }

  /** Returns the object with the settings used for calls to listAutoProtectionPolicyBindings. */
  public PagedCallSettings<
          ListAutoProtectionPolicyBindingsRequest,
          ListAutoProtectionPolicyBindingsResponse,
          ListAutoProtectionPolicyBindingsPagedResponse>
      listAutoProtectionPolicyBindingsSettings() {
    return listAutoProtectionPolicyBindingsSettings;
  }

  /** Returns the object with the settings used for calls to listAppliedAutoProtectionPolicies. */
  public PagedCallSettings<
          ListAppliedAutoProtectionPoliciesRequest,
          ListAppliedAutoProtectionPoliciesResponse,
          ListAppliedAutoProtectionPoliciesPagedResponse>
      listAppliedAutoProtectionPoliciesSettings() {
    return listAppliedAutoProtectionPoliciesSettings;
  }

  /**
   * Returns the object with the settings used for calls to
   * initiateDeleteAutoProtectionPolicyBinding.
   */
  public UnaryCallSettings<InitiateDeleteAutoProtectionPolicyBindingRequest, Operation>
      initiateDeleteAutoProtectionPolicyBindingSettings() {
    return initiateDeleteAutoProtectionPolicyBindingSettings;
  }

  /**
   * Returns the object with the settings used for calls to
   * initiateDeleteAutoProtectionPolicyBinding.
   */
  public OperationCallSettings<
          InitiateDeleteAutoProtectionPolicyBindingRequest,
          AutoProtectionPolicyBinding,
          OperationMetadata>
      initiateDeleteAutoProtectionPolicyBindingOperationSettings() {
    return initiateDeleteAutoProtectionPolicyBindingOperationSettings;
  }

  /** Returns the object with the settings used for calls to getBindingMatchingResource. */
  public UnaryCallSettings<GetBindingMatchingResourceRequest, BindingMatchingResource>
      getBindingMatchingResourceSettings() {
    return getBindingMatchingResourceSettings;
  }

  /** Returns the object with the settings used for calls to listBindingMatchingResources. */
  public PagedCallSettings<
          ListBindingMatchingResourcesRequest,
          ListBindingMatchingResourcesResponse,
          ListBindingMatchingResourcesPagedResponse>
      listBindingMatchingResourcesSettings() {
    return listBindingMatchingResourcesSettings;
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

  public BackupDRStub createStub() throws IOException {
    if (getTransportChannelProvider()
        .getTransportName()
        .equals(GrpcTransportChannel.getGrpcTransportName())) {
      return GrpcBackupDRStub.create(this);
    }
    if (getTransportChannelProvider()
        .getTransportName()
        .equals(HttpJsonTransportChannel.getHttpJsonTransportName())) {
      return HttpJsonBackupDRStub.create(this);
    }
    throw new UnsupportedOperationException(
        String.format(
            "Transport not supported: %s", getTransportChannelProvider().getTransportName()));
  }

  /** Returns the default service name. */
  @Override
  public String getServiceName() {
    return "backupdr";
  }

  /** Returns a builder for the default ExecutorProvider for this service. */
  public static InstantiatingExecutorProvider.Builder defaultExecutorProviderBuilder() {
    return InstantiatingExecutorProvider.newBuilder();
  }

  /** Returns the default service endpoint. */
  @ObsoleteApi("Use getEndpoint() instead")
  public static String getDefaultEndpoint() {
    return "backupdr.googleapis.com:443";
  }

  /** Returns the default mTLS service endpoint. */
  public static String getDefaultMtlsEndpoint() {
    return "backupdr.mtls.googleapis.com:443";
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
        .setGeneratedLibToken("gapic", GaxProperties.getLibraryVersion(BackupDRStubSettings.class))
        .setTransportToken(
            GaxGrpcProperties.getGrpcTokenName(), GaxGrpcProperties.getGrpcVersion());
  }

  public static ApiClientHeaderProvider.Builder defaultHttpJsonApiClientHeaderProviderBuilder() {
    return ApiClientHeaderProvider.newBuilder()
        .setGeneratedLibToken("gapic", GaxProperties.getLibraryVersion(BackupDRStubSettings.class))
        .setTransportToken(
            GaxHttpJsonProperties.getHttpJsonTokenName(),
            GaxHttpJsonProperties.getHttpJsonVersion());
  }

  public static ApiClientHeaderProvider.Builder defaultApiClientHeaderProviderBuilder() {
    return BackupDRStubSettings.defaultGrpcApiClientHeaderProviderBuilder();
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

  protected BackupDRStubSettings(Builder settingsBuilder) throws IOException {
    super(settingsBuilder);

    listManagementServersSettings = settingsBuilder.listManagementServersSettings().build();
    getManagementServerSettings = settingsBuilder.getManagementServerSettings().build();
    createManagementServerSettings = settingsBuilder.createManagementServerSettings().build();
    createManagementServerOperationSettings =
        settingsBuilder.createManagementServerOperationSettings().build();
    deleteManagementServerSettings = settingsBuilder.deleteManagementServerSettings().build();
    deleteManagementServerOperationSettings =
        settingsBuilder.deleteManagementServerOperationSettings().build();
    createRestoreTemplateSettings = settingsBuilder.createRestoreTemplateSettings().build();
    createRestoreTemplateOperationSettings =
        settingsBuilder.createRestoreTemplateOperationSettings().build();
    getRestoreTemplateSettings = settingsBuilder.getRestoreTemplateSettings().build();
    listRestoreTemplatesSettings = settingsBuilder.listRestoreTemplatesSettings().build();
    updateRestoreTemplateSettings = settingsBuilder.updateRestoreTemplateSettings().build();
    updateRestoreTemplateOperationSettings =
        settingsBuilder.updateRestoreTemplateOperationSettings().build();
    deleteRestoreTemplateSettings = settingsBuilder.deleteRestoreTemplateSettings().build();
    deleteRestoreTemplateOperationSettings =
        settingsBuilder.deleteRestoreTemplateOperationSettings().build();
    runRestoreTemplateSettings = settingsBuilder.runRestoreTemplateSettings().build();
    runRestoreTemplateOperationSettings =
        settingsBuilder.runRestoreTemplateOperationSettings().build();
    getRestoreTemplateExecutionSettings =
        settingsBuilder.getRestoreTemplateExecutionSettings().build();
    listRestoreTemplateExecutionsSettings =
        settingsBuilder.listRestoreTemplateExecutionsSettings().build();
    triggerRestoreCleanupSettings = settingsBuilder.triggerRestoreCleanupSettings().build();
    triggerRestoreCleanupOperationSettings =
        settingsBuilder.triggerRestoreCleanupOperationSettings().build();
    createRestoreVerificationPlanSettings =
        settingsBuilder.createRestoreVerificationPlanSettings().build();
    createRestoreVerificationPlanOperationSettings =
        settingsBuilder.createRestoreVerificationPlanOperationSettings().build();
    createRestoreVerificationPlanAssociationSettings =
        settingsBuilder.createRestoreVerificationPlanAssociationSettings().build();
    createRestoreVerificationPlanAssociationOperationSettings =
        settingsBuilder.createRestoreVerificationPlanAssociationOperationSettings().build();
    getRestoreVerificationPlanAssociationSettings =
        settingsBuilder.getRestoreVerificationPlanAssociationSettings().build();
    listRestoreVerificationPlanAssociationsSettings =
        settingsBuilder.listRestoreVerificationPlanAssociationsSettings().build();
    deleteRestoreVerificationPlanAssociationSettings =
        settingsBuilder.deleteRestoreVerificationPlanAssociationSettings().build();
    deleteRestoreVerificationPlanAssociationOperationSettings =
        settingsBuilder.deleteRestoreVerificationPlanAssociationOperationSettings().build();
    triggerRestoreVerificationSettings =
        settingsBuilder.triggerRestoreVerificationSettings().build();
    triggerRestoreVerificationOperationSettings =
        settingsBuilder.triggerRestoreVerificationOperationSettings().build();
    getRestoreVerificationPlanSettings =
        settingsBuilder.getRestoreVerificationPlanSettings().build();
    listRestoreVerificationPlansSettings =
        settingsBuilder.listRestoreVerificationPlansSettings().build();
    deleteRestoreVerificationPlanSettings =
        settingsBuilder.deleteRestoreVerificationPlanSettings().build();
    deleteRestoreVerificationPlanOperationSettings =
        settingsBuilder.deleteRestoreVerificationPlanOperationSettings().build();
    createBackupVaultSettings = settingsBuilder.createBackupVaultSettings().build();
    createBackupVaultOperationSettings =
        settingsBuilder.createBackupVaultOperationSettings().build();
    listBackupVaultsSettings = settingsBuilder.listBackupVaultsSettings().build();
    fetchUsableBackupVaultsSettings = settingsBuilder.fetchUsableBackupVaultsSettings().build();
    getBackupVaultSettings = settingsBuilder.getBackupVaultSettings().build();
    updateBackupVaultSettings = settingsBuilder.updateBackupVaultSettings().build();
    updateBackupVaultOperationSettings =
        settingsBuilder.updateBackupVaultOperationSettings().build();
    deleteBackupVaultSettings = settingsBuilder.deleteBackupVaultSettings().build();
    deleteBackupVaultOperationSettings =
        settingsBuilder.deleteBackupVaultOperationSettings().build();
    listDataSourcesSettings = settingsBuilder.listDataSourcesSettings().build();
    getDataSourceSettings = settingsBuilder.getDataSourceSettings().build();
    updateDataSourceSettings = settingsBuilder.updateDataSourceSettings().build();
    updateDataSourceOperationSettings = settingsBuilder.updateDataSourceOperationSettings().build();
    listBackupsSettings = settingsBuilder.listBackupsSettings().build();
    fetchBackupsForResourceTypeSettings =
        settingsBuilder.fetchBackupsForResourceTypeSettings().build();
    getBackupSettings = settingsBuilder.getBackupSettings().build();
    updateBackupSettings = settingsBuilder.updateBackupSettings().build();
    updateBackupOperationSettings = settingsBuilder.updateBackupOperationSettings().build();
    deleteBackupSettings = settingsBuilder.deleteBackupSettings().build();
    deleteBackupOperationSettings = settingsBuilder.deleteBackupOperationSettings().build();
    restoreBackupSettings = settingsBuilder.restoreBackupSettings().build();
    restoreBackupOperationSettings = settingsBuilder.restoreBackupOperationSettings().build();
    createBackupPlanSettings = settingsBuilder.createBackupPlanSettings().build();
    createBackupPlanOperationSettings = settingsBuilder.createBackupPlanOperationSettings().build();
    updateBackupPlanSettings = settingsBuilder.updateBackupPlanSettings().build();
    updateBackupPlanOperationSettings = settingsBuilder.updateBackupPlanOperationSettings().build();
    getBackupPlanSettings = settingsBuilder.getBackupPlanSettings().build();
    listBackupPlansSettings = settingsBuilder.listBackupPlansSettings().build();
    deleteBackupPlanSettings = settingsBuilder.deleteBackupPlanSettings().build();
    deleteBackupPlanOperationSettings = settingsBuilder.deleteBackupPlanOperationSettings().build();
    getBackupPlanRevisionSettings = settingsBuilder.getBackupPlanRevisionSettings().build();
    listBackupPlanRevisionsSettings = settingsBuilder.listBackupPlanRevisionsSettings().build();
    createBackupPlanAssociationSettings =
        settingsBuilder.createBackupPlanAssociationSettings().build();
    createBackupPlanAssociationOperationSettings =
        settingsBuilder.createBackupPlanAssociationOperationSettings().build();
    updateBackupPlanAssociationSettings =
        settingsBuilder.updateBackupPlanAssociationSettings().build();
    updateBackupPlanAssociationOperationSettings =
        settingsBuilder.updateBackupPlanAssociationOperationSettings().build();
    getBackupPlanAssociationSettings = settingsBuilder.getBackupPlanAssociationSettings().build();
    listBackupPlanAssociationsSettings =
        settingsBuilder.listBackupPlanAssociationsSettings().build();
    fetchBackupPlanAssociationsForResourceTypeSettings =
        settingsBuilder.fetchBackupPlanAssociationsForResourceTypeSettings().build();
    deleteBackupPlanAssociationSettings =
        settingsBuilder.deleteBackupPlanAssociationSettings().build();
    deleteBackupPlanAssociationOperationSettings =
        settingsBuilder.deleteBackupPlanAssociationOperationSettings().build();
    triggerBackupSettings = settingsBuilder.triggerBackupSettings().build();
    triggerBackupOperationSettings = settingsBuilder.triggerBackupOperationSettings().build();
    getDataSourceReferenceSettings = settingsBuilder.getDataSourceReferenceSettings().build();
    listDataSourceReferencesSettings = settingsBuilder.listDataSourceReferencesSettings().build();
    fetchDataSourceReferencesForResourceTypeSettings =
        settingsBuilder.fetchDataSourceReferencesForResourceTypeSettings().build();
    initializeServiceSettings = settingsBuilder.initializeServiceSettings().build();
    initializeServiceOperationSettings =
        settingsBuilder.initializeServiceOperationSettings().build();
    createAutoProtectionPolicySettings =
        settingsBuilder.createAutoProtectionPolicySettings().build();
    createAutoProtectionPolicyOperationSettings =
        settingsBuilder.createAutoProtectionPolicyOperationSettings().build();
    listAutoProtectionPoliciesSettings =
        settingsBuilder.listAutoProtectionPoliciesSettings().build();
    getAutoProtectionPolicySettings = settingsBuilder.getAutoProtectionPolicySettings().build();
    updateAutoProtectionPolicySettings =
        settingsBuilder.updateAutoProtectionPolicySettings().build();
    updateAutoProtectionPolicyOperationSettings =
        settingsBuilder.updateAutoProtectionPolicyOperationSettings().build();
    deleteAutoProtectionPolicySettings =
        settingsBuilder.deleteAutoProtectionPolicySettings().build();
    deleteAutoProtectionPolicyOperationSettings =
        settingsBuilder.deleteAutoProtectionPolicyOperationSettings().build();
    createAutoProtectionPolicyBindingSettings =
        settingsBuilder.createAutoProtectionPolicyBindingSettings().build();
    createAutoProtectionPolicyBindingOperationSettings =
        settingsBuilder.createAutoProtectionPolicyBindingOperationSettings().build();
    getAutoProtectionPolicyBindingSettings =
        settingsBuilder.getAutoProtectionPolicyBindingSettings().build();
    listAutoProtectionPolicyBindingsSettings =
        settingsBuilder.listAutoProtectionPolicyBindingsSettings().build();
    listAppliedAutoProtectionPoliciesSettings =
        settingsBuilder.listAppliedAutoProtectionPoliciesSettings().build();
    initiateDeleteAutoProtectionPolicyBindingSettings =
        settingsBuilder.initiateDeleteAutoProtectionPolicyBindingSettings().build();
    initiateDeleteAutoProtectionPolicyBindingOperationSettings =
        settingsBuilder.initiateDeleteAutoProtectionPolicyBindingOperationSettings().build();
    getBindingMatchingResourceSettings =
        settingsBuilder.getBindingMatchingResourceSettings().build();
    listBindingMatchingResourcesSettings =
        settingsBuilder.listBindingMatchingResourcesSettings().build();
    listLocationsSettings = settingsBuilder.listLocationsSettings().build();
    getLocationSettings = settingsBuilder.getLocationSettings().build();
    setIamPolicySettings = settingsBuilder.setIamPolicySettings().build();
    getIamPolicySettings = settingsBuilder.getIamPolicySettings().build();
    testIamPermissionsSettings = settingsBuilder.testIamPermissionsSettings().build();
  }

  @Override
  protected LibraryMetadata getLibraryMetadata() {
    return LibraryMetadata.newBuilder()
        .setArtifactName("com.google.cloud:google-cloud-backupdr")
        .setRepository("googleapis/google-cloud-java")
        .setVersion(Version.VERSION)
        .build();
  }

  /** Builder for BackupDRStubSettings. */
  public static class Builder extends StubSettings.Builder<BackupDRStubSettings, Builder> {
    private final ImmutableList<UnaryCallSettings.Builder<?, ?>> unaryMethodSettingsBuilders;
    private final PagedCallSettings.Builder<
            ListManagementServersRequest,
            ListManagementServersResponse,
            ListManagementServersPagedResponse>
        listManagementServersSettings;
    private final UnaryCallSettings.Builder<GetManagementServerRequest, ManagementServer>
        getManagementServerSettings;
    private final UnaryCallSettings.Builder<CreateManagementServerRequest, Operation>
        createManagementServerSettings;
    private final OperationCallSettings.Builder<
            CreateManagementServerRequest, ManagementServer, OperationMetadata>
        createManagementServerOperationSettings;
    private final UnaryCallSettings.Builder<DeleteManagementServerRequest, Operation>
        deleteManagementServerSettings;
    private final OperationCallSettings.Builder<
            DeleteManagementServerRequest, Empty, OperationMetadata>
        deleteManagementServerOperationSettings;
    private final UnaryCallSettings.Builder<CreateRestoreTemplateRequest, Operation>
        createRestoreTemplateSettings;
    private final OperationCallSettings.Builder<
            CreateRestoreTemplateRequest, RestoreTemplate, OperationMetadata>
        createRestoreTemplateOperationSettings;
    private final UnaryCallSettings.Builder<GetRestoreTemplateRequest, RestoreTemplate>
        getRestoreTemplateSettings;
    private final PagedCallSettings.Builder<
            ListRestoreTemplatesRequest,
            ListRestoreTemplatesResponse,
            ListRestoreTemplatesPagedResponse>
        listRestoreTemplatesSettings;
    private final UnaryCallSettings.Builder<UpdateRestoreTemplateRequest, Operation>
        updateRestoreTemplateSettings;
    private final OperationCallSettings.Builder<
            UpdateRestoreTemplateRequest, RestoreTemplate, OperationMetadata>
        updateRestoreTemplateOperationSettings;
    private final UnaryCallSettings.Builder<DeleteRestoreTemplateRequest, Operation>
        deleteRestoreTemplateSettings;
    private final OperationCallSettings.Builder<
            DeleteRestoreTemplateRequest, Empty, OperationMetadata>
        deleteRestoreTemplateOperationSettings;
    private final UnaryCallSettings.Builder<RunRestoreTemplateRequest, Operation>
        runRestoreTemplateSettings;
    private final OperationCallSettings.Builder<
            RunRestoreTemplateRequest, RunRestoreTemplateResponse, OperationMetadata>
        runRestoreTemplateOperationSettings;
    private final UnaryCallSettings.Builder<
            GetRestoreTemplateExecutionRequest, RestoreTemplateExecution>
        getRestoreTemplateExecutionSettings;
    private final PagedCallSettings.Builder<
            ListRestoreTemplateExecutionsRequest,
            ListRestoreTemplateExecutionsResponse,
            ListRestoreTemplateExecutionsPagedResponse>
        listRestoreTemplateExecutionsSettings;
    private final UnaryCallSettings.Builder<TriggerRestoreCleanupRequest, Operation>
        triggerRestoreCleanupSettings;
    private final OperationCallSettings.Builder<
            TriggerRestoreCleanupRequest, RestoreTemplateExecution, OperationMetadata>
        triggerRestoreCleanupOperationSettings;
    private final UnaryCallSettings.Builder<CreateRestoreVerificationPlanRequest, Operation>
        createRestoreVerificationPlanSettings;
    private final OperationCallSettings.Builder<
            CreateRestoreVerificationPlanRequest, RestoreVerificationPlan, OperationMetadata>
        createRestoreVerificationPlanOperationSettings;
    private final UnaryCallSettings.Builder<
            CreateRestoreVerificationPlanAssociationRequest, Operation>
        createRestoreVerificationPlanAssociationSettings;
    private final OperationCallSettings.Builder<
            CreateRestoreVerificationPlanAssociationRequest,
            RestoreVerificationPlanAssociation,
            OperationMetadata>
        createRestoreVerificationPlanAssociationOperationSettings;
    private final UnaryCallSettings.Builder<
            GetRestoreVerificationPlanAssociationRequest, RestoreVerificationPlanAssociation>
        getRestoreVerificationPlanAssociationSettings;
    private final PagedCallSettings.Builder<
            ListRestoreVerificationPlanAssociationsRequest,
            ListRestoreVerificationPlanAssociationsResponse,
            ListRestoreVerificationPlanAssociationsPagedResponse>
        listRestoreVerificationPlanAssociationsSettings;
    private final UnaryCallSettings.Builder<
            DeleteRestoreVerificationPlanAssociationRequest, Operation>
        deleteRestoreVerificationPlanAssociationSettings;
    private final OperationCallSettings.Builder<
            DeleteRestoreVerificationPlanAssociationRequest, Empty, OperationMetadata>
        deleteRestoreVerificationPlanAssociationOperationSettings;
    private final UnaryCallSettings.Builder<TriggerRestoreVerificationRequest, Operation>
        triggerRestoreVerificationSettings;
    private final OperationCallSettings.Builder<
            TriggerRestoreVerificationRequest,
            TriggerRestoreVerificationResponse,
            OperationMetadata>
        triggerRestoreVerificationOperationSettings;
    private final UnaryCallSettings.Builder<
            GetRestoreVerificationPlanRequest, RestoreVerificationPlan>
        getRestoreVerificationPlanSettings;
    private final PagedCallSettings.Builder<
            ListRestoreVerificationPlansRequest,
            ListRestoreVerificationPlansResponse,
            ListRestoreVerificationPlansPagedResponse>
        listRestoreVerificationPlansSettings;
    private final UnaryCallSettings.Builder<DeleteRestoreVerificationPlanRequest, Operation>
        deleteRestoreVerificationPlanSettings;
    private final OperationCallSettings.Builder<
            DeleteRestoreVerificationPlanRequest, Empty, OperationMetadata>
        deleteRestoreVerificationPlanOperationSettings;
    private final UnaryCallSettings.Builder<CreateBackupVaultRequest, Operation>
        createBackupVaultSettings;
    private final OperationCallSettings.Builder<
            CreateBackupVaultRequest, BackupVault, OperationMetadata>
        createBackupVaultOperationSettings;
    private final PagedCallSettings.Builder<
            ListBackupVaultsRequest, ListBackupVaultsResponse, ListBackupVaultsPagedResponse>
        listBackupVaultsSettings;
    private final PagedCallSettings.Builder<
            FetchUsableBackupVaultsRequest,
            FetchUsableBackupVaultsResponse,
            FetchUsableBackupVaultsPagedResponse>
        fetchUsableBackupVaultsSettings;
    private final UnaryCallSettings.Builder<GetBackupVaultRequest, BackupVault>
        getBackupVaultSettings;
    private final UnaryCallSettings.Builder<UpdateBackupVaultRequest, Operation>
        updateBackupVaultSettings;
    private final OperationCallSettings.Builder<
            UpdateBackupVaultRequest, BackupVault, OperationMetadata>
        updateBackupVaultOperationSettings;
    private final UnaryCallSettings.Builder<DeleteBackupVaultRequest, Operation>
        deleteBackupVaultSettings;
    private final OperationCallSettings.Builder<DeleteBackupVaultRequest, Empty, OperationMetadata>
        deleteBackupVaultOperationSettings;
    private final PagedCallSettings.Builder<
            ListDataSourcesRequest, ListDataSourcesResponse, ListDataSourcesPagedResponse>
        listDataSourcesSettings;
    private final UnaryCallSettings.Builder<GetDataSourceRequest, DataSource> getDataSourceSettings;
    private final UnaryCallSettings.Builder<UpdateDataSourceRequest, Operation>
        updateDataSourceSettings;
    private final OperationCallSettings.Builder<
            UpdateDataSourceRequest, DataSource, OperationMetadata>
        updateDataSourceOperationSettings;
    private final PagedCallSettings.Builder<
            ListBackupsRequest, ListBackupsResponse, ListBackupsPagedResponse>
        listBackupsSettings;
    private final PagedCallSettings.Builder<
            FetchBackupsForResourceTypeRequest,
            FetchBackupsForResourceTypeResponse,
            FetchBackupsForResourceTypePagedResponse>
        fetchBackupsForResourceTypeSettings;
    private final UnaryCallSettings.Builder<GetBackupRequest, Backup> getBackupSettings;
    private final UnaryCallSettings.Builder<UpdateBackupRequest, Operation> updateBackupSettings;
    private final OperationCallSettings.Builder<UpdateBackupRequest, Backup, OperationMetadata>
        updateBackupOperationSettings;
    private final UnaryCallSettings.Builder<DeleteBackupRequest, Operation> deleteBackupSettings;
    private final OperationCallSettings.Builder<DeleteBackupRequest, Backup, OperationMetadata>
        deleteBackupOperationSettings;
    private final UnaryCallSettings.Builder<RestoreBackupRequest, Operation> restoreBackupSettings;
    private final OperationCallSettings.Builder<
            RestoreBackupRequest, RestoreBackupResponse, OperationMetadata>
        restoreBackupOperationSettings;
    private final UnaryCallSettings.Builder<CreateBackupPlanRequest, Operation>
        createBackupPlanSettings;
    private final OperationCallSettings.Builder<
            CreateBackupPlanRequest, BackupPlan, OperationMetadata>
        createBackupPlanOperationSettings;
    private final UnaryCallSettings.Builder<UpdateBackupPlanRequest, Operation>
        updateBackupPlanSettings;
    private final OperationCallSettings.Builder<
            UpdateBackupPlanRequest, BackupPlan, OperationMetadata>
        updateBackupPlanOperationSettings;
    private final UnaryCallSettings.Builder<GetBackupPlanRequest, BackupPlan> getBackupPlanSettings;
    private final PagedCallSettings.Builder<
            ListBackupPlansRequest, ListBackupPlansResponse, ListBackupPlansPagedResponse>
        listBackupPlansSettings;
    private final UnaryCallSettings.Builder<DeleteBackupPlanRequest, Operation>
        deleteBackupPlanSettings;
    private final OperationCallSettings.Builder<DeleteBackupPlanRequest, Empty, OperationMetadata>
        deleteBackupPlanOperationSettings;
    private final UnaryCallSettings.Builder<GetBackupPlanRevisionRequest, BackupPlanRevision>
        getBackupPlanRevisionSettings;
    private final PagedCallSettings.Builder<
            ListBackupPlanRevisionsRequest,
            ListBackupPlanRevisionsResponse,
            ListBackupPlanRevisionsPagedResponse>
        listBackupPlanRevisionsSettings;
    private final UnaryCallSettings.Builder<CreateBackupPlanAssociationRequest, Operation>
        createBackupPlanAssociationSettings;
    private final OperationCallSettings.Builder<
            CreateBackupPlanAssociationRequest, BackupPlanAssociation, OperationMetadata>
        createBackupPlanAssociationOperationSettings;
    private final UnaryCallSettings.Builder<UpdateBackupPlanAssociationRequest, Operation>
        updateBackupPlanAssociationSettings;
    private final OperationCallSettings.Builder<
            UpdateBackupPlanAssociationRequest, BackupPlanAssociation, OperationMetadata>
        updateBackupPlanAssociationOperationSettings;
    private final UnaryCallSettings.Builder<GetBackupPlanAssociationRequest, BackupPlanAssociation>
        getBackupPlanAssociationSettings;
    private final PagedCallSettings.Builder<
            ListBackupPlanAssociationsRequest,
            ListBackupPlanAssociationsResponse,
            ListBackupPlanAssociationsPagedResponse>
        listBackupPlanAssociationsSettings;
    private final PagedCallSettings.Builder<
            FetchBackupPlanAssociationsForResourceTypeRequest,
            FetchBackupPlanAssociationsForResourceTypeResponse,
            FetchBackupPlanAssociationsForResourceTypePagedResponse>
        fetchBackupPlanAssociationsForResourceTypeSettings;
    private final UnaryCallSettings.Builder<DeleteBackupPlanAssociationRequest, Operation>
        deleteBackupPlanAssociationSettings;
    private final OperationCallSettings.Builder<
            DeleteBackupPlanAssociationRequest, Empty, OperationMetadata>
        deleteBackupPlanAssociationOperationSettings;
    private final UnaryCallSettings.Builder<TriggerBackupRequest, Operation> triggerBackupSettings;
    private final OperationCallSettings.Builder<
            TriggerBackupRequest, BackupPlanAssociation, OperationMetadata>
        triggerBackupOperationSettings;
    private final UnaryCallSettings.Builder<GetDataSourceReferenceRequest, DataSourceReference>
        getDataSourceReferenceSettings;
    private final PagedCallSettings.Builder<
            ListDataSourceReferencesRequest,
            ListDataSourceReferencesResponse,
            ListDataSourceReferencesPagedResponse>
        listDataSourceReferencesSettings;
    private final PagedCallSettings.Builder<
            FetchDataSourceReferencesForResourceTypeRequest,
            FetchDataSourceReferencesForResourceTypeResponse,
            FetchDataSourceReferencesForResourceTypePagedResponse>
        fetchDataSourceReferencesForResourceTypeSettings;
    private final UnaryCallSettings.Builder<InitializeServiceRequest, Operation>
        initializeServiceSettings;
    private final OperationCallSettings.Builder<
            InitializeServiceRequest, InitializeServiceResponse, OperationMetadata>
        initializeServiceOperationSettings;
    private final UnaryCallSettings.Builder<CreateAutoProtectionPolicyRequest, Operation>
        createAutoProtectionPolicySettings;
    private final OperationCallSettings.Builder<
            CreateAutoProtectionPolicyRequest, AutoProtectionPolicy, OperationMetadata>
        createAutoProtectionPolicyOperationSettings;
    private final PagedCallSettings.Builder<
            ListAutoProtectionPoliciesRequest,
            ListAutoProtectionPoliciesResponse,
            ListAutoProtectionPoliciesPagedResponse>
        listAutoProtectionPoliciesSettings;
    private final UnaryCallSettings.Builder<GetAutoProtectionPolicyRequest, AutoProtectionPolicy>
        getAutoProtectionPolicySettings;
    private final UnaryCallSettings.Builder<UpdateAutoProtectionPolicyRequest, Operation>
        updateAutoProtectionPolicySettings;
    private final OperationCallSettings.Builder<
            UpdateAutoProtectionPolicyRequest, AutoProtectionPolicy, OperationMetadata>
        updateAutoProtectionPolicyOperationSettings;
    private final UnaryCallSettings.Builder<DeleteAutoProtectionPolicyRequest, Operation>
        deleteAutoProtectionPolicySettings;
    private final OperationCallSettings.Builder<
            DeleteAutoProtectionPolicyRequest, Empty, OperationMetadata>
        deleteAutoProtectionPolicyOperationSettings;
    private final UnaryCallSettings.Builder<CreateAutoProtectionPolicyBindingRequest, Operation>
        createAutoProtectionPolicyBindingSettings;
    private final OperationCallSettings.Builder<
            CreateAutoProtectionPolicyBindingRequest,
            AutoProtectionPolicyBinding,
            OperationMetadata>
        createAutoProtectionPolicyBindingOperationSettings;
    private final UnaryCallSettings.Builder<
            GetAutoProtectionPolicyBindingRequest, AutoProtectionPolicyBinding>
        getAutoProtectionPolicyBindingSettings;
    private final PagedCallSettings.Builder<
            ListAutoProtectionPolicyBindingsRequest,
            ListAutoProtectionPolicyBindingsResponse,
            ListAutoProtectionPolicyBindingsPagedResponse>
        listAutoProtectionPolicyBindingsSettings;
    private final PagedCallSettings.Builder<
            ListAppliedAutoProtectionPoliciesRequest,
            ListAppliedAutoProtectionPoliciesResponse,
            ListAppliedAutoProtectionPoliciesPagedResponse>
        listAppliedAutoProtectionPoliciesSettings;
    private final UnaryCallSettings.Builder<
            InitiateDeleteAutoProtectionPolicyBindingRequest, Operation>
        initiateDeleteAutoProtectionPolicyBindingSettings;
    private final OperationCallSettings.Builder<
            InitiateDeleteAutoProtectionPolicyBindingRequest,
            AutoProtectionPolicyBinding,
            OperationMetadata>
        initiateDeleteAutoProtectionPolicyBindingOperationSettings;
    private final UnaryCallSettings.Builder<
            GetBindingMatchingResourceRequest, BindingMatchingResource>
        getBindingMatchingResourceSettings;
    private final PagedCallSettings.Builder<
            ListBindingMatchingResourcesRequest,
            ListBindingMatchingResourcesResponse,
            ListBindingMatchingResourcesPagedResponse>
        listBindingMatchingResourcesSettings;
    private final PagedCallSettings.Builder<
            ListLocationsRequest, ListLocationsResponse, ListLocationsPagedResponse>
        listLocationsSettings;
    private final UnaryCallSettings.Builder<GetLocationRequest, Location> getLocationSettings;
    private final UnaryCallSettings.Builder<SetIamPolicyRequest, Policy> setIamPolicySettings;
    private final UnaryCallSettings.Builder<GetIamPolicyRequest, Policy> getIamPolicySettings;
    private final UnaryCallSettings.Builder<TestIamPermissionsRequest, TestIamPermissionsResponse>
        testIamPermissionsSettings;
    private static final ImmutableMap<String, ImmutableSet<StatusCode.Code>>
        RETRYABLE_CODE_DEFINITIONS;

    static {
      ImmutableMap.Builder<String, ImmutableSet<StatusCode.Code>> definitions =
          ImmutableMap.builder();
      definitions.put(
          "retry_policy_0_codes",
          ImmutableSet.copyOf(Lists.<StatusCode.Code>newArrayList(StatusCode.Code.UNAVAILABLE)));
      definitions.put(
          "no_retry_1_codes", ImmutableSet.copyOf(Lists.<StatusCode.Code>newArrayList()));
      definitions.put("no_retry_codes", ImmutableSet.copyOf(Lists.<StatusCode.Code>newArrayList()));
      RETRYABLE_CODE_DEFINITIONS = definitions.build();
    }

    private static final ImmutableMap<String, RetrySettings> RETRY_PARAM_DEFINITIONS;

    static {
      ImmutableMap.Builder<String, RetrySettings> definitions = ImmutableMap.builder();
      RetrySettings settings = null;
      settings =
          RetrySettings.newBuilder()
              .setInitialRetryDelayDuration(Duration.ofMillis(1000L))
              .setRetryDelayMultiplier(1.3)
              .setMaxRetryDelayDuration(Duration.ofMillis(10000L))
              .setInitialRpcTimeoutDuration(Duration.ofMillis(60000L))
              .setRpcTimeoutMultiplier(1.0)
              .setMaxRpcTimeoutDuration(Duration.ofMillis(60000L))
              .setTotalTimeoutDuration(Duration.ofMillis(60000L))
              .build();
      definitions.put("retry_policy_0_params", settings);
      settings =
          RetrySettings.newBuilder()
              .setInitialRpcTimeoutDuration(Duration.ofMillis(60000L))
              .setRpcTimeoutMultiplier(1.0)
              .setMaxRpcTimeoutDuration(Duration.ofMillis(60000L))
              .setTotalTimeoutDuration(Duration.ofMillis(60000L))
              .build();
      definitions.put("no_retry_1_params", settings);
      settings = RetrySettings.newBuilder().setRpcTimeoutMultiplier(1.0).build();
      definitions.put("no_retry_params", settings);
      RETRY_PARAM_DEFINITIONS = definitions.build();
    }

    protected Builder() {
      this(((ClientContext) null));
    }

    protected Builder(@Nullable ClientContext clientContext) {
      super(clientContext);

      listManagementServersSettings =
          PagedCallSettings.newBuilder(LIST_MANAGEMENT_SERVERS_PAGE_STR_FACT);
      getManagementServerSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      createManagementServerSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      createManagementServerOperationSettings = OperationCallSettings.newBuilder();
      deleteManagementServerSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      deleteManagementServerOperationSettings = OperationCallSettings.newBuilder();
      createRestoreTemplateSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      createRestoreTemplateOperationSettings = OperationCallSettings.newBuilder();
      getRestoreTemplateSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      listRestoreTemplatesSettings =
          PagedCallSettings.newBuilder(LIST_RESTORE_TEMPLATES_PAGE_STR_FACT);
      updateRestoreTemplateSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      updateRestoreTemplateOperationSettings = OperationCallSettings.newBuilder();
      deleteRestoreTemplateSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      deleteRestoreTemplateOperationSettings = OperationCallSettings.newBuilder();
      runRestoreTemplateSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      runRestoreTemplateOperationSettings = OperationCallSettings.newBuilder();
      getRestoreTemplateExecutionSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      listRestoreTemplateExecutionsSettings =
          PagedCallSettings.newBuilder(LIST_RESTORE_TEMPLATE_EXECUTIONS_PAGE_STR_FACT);
      triggerRestoreCleanupSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      triggerRestoreCleanupOperationSettings = OperationCallSettings.newBuilder();
      createRestoreVerificationPlanSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      createRestoreVerificationPlanOperationSettings = OperationCallSettings.newBuilder();
      createRestoreVerificationPlanAssociationSettings =
          UnaryCallSettings.newUnaryCallSettingsBuilder();
      createRestoreVerificationPlanAssociationOperationSettings =
          OperationCallSettings.newBuilder();
      getRestoreVerificationPlanAssociationSettings =
          UnaryCallSettings.newUnaryCallSettingsBuilder();
      listRestoreVerificationPlanAssociationsSettings =
          PagedCallSettings.newBuilder(LIST_RESTORE_VERIFICATION_PLAN_ASSOCIATIONS_PAGE_STR_FACT);
      deleteRestoreVerificationPlanAssociationSettings =
          UnaryCallSettings.newUnaryCallSettingsBuilder();
      deleteRestoreVerificationPlanAssociationOperationSettings =
          OperationCallSettings.newBuilder();
      triggerRestoreVerificationSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      triggerRestoreVerificationOperationSettings = OperationCallSettings.newBuilder();
      getRestoreVerificationPlanSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      listRestoreVerificationPlansSettings =
          PagedCallSettings.newBuilder(LIST_RESTORE_VERIFICATION_PLANS_PAGE_STR_FACT);
      deleteRestoreVerificationPlanSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      deleteRestoreVerificationPlanOperationSettings = OperationCallSettings.newBuilder();
      createBackupVaultSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      createBackupVaultOperationSettings = OperationCallSettings.newBuilder();
      listBackupVaultsSettings = PagedCallSettings.newBuilder(LIST_BACKUP_VAULTS_PAGE_STR_FACT);
      fetchUsableBackupVaultsSettings =
          PagedCallSettings.newBuilder(FETCH_USABLE_BACKUP_VAULTS_PAGE_STR_FACT);
      getBackupVaultSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      updateBackupVaultSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      updateBackupVaultOperationSettings = OperationCallSettings.newBuilder();
      deleteBackupVaultSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      deleteBackupVaultOperationSettings = OperationCallSettings.newBuilder();
      listDataSourcesSettings = PagedCallSettings.newBuilder(LIST_DATA_SOURCES_PAGE_STR_FACT);
      getDataSourceSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      updateDataSourceSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      updateDataSourceOperationSettings = OperationCallSettings.newBuilder();
      listBackupsSettings = PagedCallSettings.newBuilder(LIST_BACKUPS_PAGE_STR_FACT);
      fetchBackupsForResourceTypeSettings =
          PagedCallSettings.newBuilder(FETCH_BACKUPS_FOR_RESOURCE_TYPE_PAGE_STR_FACT);
      getBackupSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      updateBackupSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      updateBackupOperationSettings = OperationCallSettings.newBuilder();
      deleteBackupSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      deleteBackupOperationSettings = OperationCallSettings.newBuilder();
      restoreBackupSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      restoreBackupOperationSettings = OperationCallSettings.newBuilder();
      createBackupPlanSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      createBackupPlanOperationSettings = OperationCallSettings.newBuilder();
      updateBackupPlanSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      updateBackupPlanOperationSettings = OperationCallSettings.newBuilder();
      getBackupPlanSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      listBackupPlansSettings = PagedCallSettings.newBuilder(LIST_BACKUP_PLANS_PAGE_STR_FACT);
      deleteBackupPlanSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      deleteBackupPlanOperationSettings = OperationCallSettings.newBuilder();
      getBackupPlanRevisionSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      listBackupPlanRevisionsSettings =
          PagedCallSettings.newBuilder(LIST_BACKUP_PLAN_REVISIONS_PAGE_STR_FACT);
      createBackupPlanAssociationSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      createBackupPlanAssociationOperationSettings = OperationCallSettings.newBuilder();
      updateBackupPlanAssociationSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      updateBackupPlanAssociationOperationSettings = OperationCallSettings.newBuilder();
      getBackupPlanAssociationSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      listBackupPlanAssociationsSettings =
          PagedCallSettings.newBuilder(LIST_BACKUP_PLAN_ASSOCIATIONS_PAGE_STR_FACT);
      fetchBackupPlanAssociationsForResourceTypeSettings =
          PagedCallSettings.newBuilder(
              FETCH_BACKUP_PLAN_ASSOCIATIONS_FOR_RESOURCE_TYPE_PAGE_STR_FACT);
      deleteBackupPlanAssociationSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      deleteBackupPlanAssociationOperationSettings = OperationCallSettings.newBuilder();
      triggerBackupSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      triggerBackupOperationSettings = OperationCallSettings.newBuilder();
      getDataSourceReferenceSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      listDataSourceReferencesSettings =
          PagedCallSettings.newBuilder(LIST_DATA_SOURCE_REFERENCES_PAGE_STR_FACT);
      fetchDataSourceReferencesForResourceTypeSettings =
          PagedCallSettings.newBuilder(
              FETCH_DATA_SOURCE_REFERENCES_FOR_RESOURCE_TYPE_PAGE_STR_FACT);
      initializeServiceSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      initializeServiceOperationSettings = OperationCallSettings.newBuilder();
      createAutoProtectionPolicySettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      createAutoProtectionPolicyOperationSettings = OperationCallSettings.newBuilder();
      listAutoProtectionPoliciesSettings =
          PagedCallSettings.newBuilder(LIST_AUTO_PROTECTION_POLICIES_PAGE_STR_FACT);
      getAutoProtectionPolicySettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      updateAutoProtectionPolicySettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      updateAutoProtectionPolicyOperationSettings = OperationCallSettings.newBuilder();
      deleteAutoProtectionPolicySettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      deleteAutoProtectionPolicyOperationSettings = OperationCallSettings.newBuilder();
      createAutoProtectionPolicyBindingSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      createAutoProtectionPolicyBindingOperationSettings = OperationCallSettings.newBuilder();
      getAutoProtectionPolicyBindingSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      listAutoProtectionPolicyBindingsSettings =
          PagedCallSettings.newBuilder(LIST_AUTO_PROTECTION_POLICY_BINDINGS_PAGE_STR_FACT);
      listAppliedAutoProtectionPoliciesSettings =
          PagedCallSettings.newBuilder(LIST_APPLIED_AUTO_PROTECTION_POLICIES_PAGE_STR_FACT);
      initiateDeleteAutoProtectionPolicyBindingSettings =
          UnaryCallSettings.newUnaryCallSettingsBuilder();
      initiateDeleteAutoProtectionPolicyBindingOperationSettings =
          OperationCallSettings.newBuilder();
      getBindingMatchingResourceSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      listBindingMatchingResourcesSettings =
          PagedCallSettings.newBuilder(LIST_BINDING_MATCHING_RESOURCES_PAGE_STR_FACT);
      listLocationsSettings = PagedCallSettings.newBuilder(LIST_LOCATIONS_PAGE_STR_FACT);
      getLocationSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      setIamPolicySettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      getIamPolicySettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      testIamPermissionsSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();

      unaryMethodSettingsBuilders =
          ImmutableList.<UnaryCallSettings.Builder<?, ?>>of(
              listManagementServersSettings,
              getManagementServerSettings,
              createManagementServerSettings,
              deleteManagementServerSettings,
              createRestoreTemplateSettings,
              getRestoreTemplateSettings,
              listRestoreTemplatesSettings,
              updateRestoreTemplateSettings,
              deleteRestoreTemplateSettings,
              runRestoreTemplateSettings,
              getRestoreTemplateExecutionSettings,
              listRestoreTemplateExecutionsSettings,
              triggerRestoreCleanupSettings,
              createRestoreVerificationPlanSettings,
              createRestoreVerificationPlanAssociationSettings,
              getRestoreVerificationPlanAssociationSettings,
              listRestoreVerificationPlanAssociationsSettings,
              deleteRestoreVerificationPlanAssociationSettings,
              triggerRestoreVerificationSettings,
              getRestoreVerificationPlanSettings,
              listRestoreVerificationPlansSettings,
              deleteRestoreVerificationPlanSettings,
              createBackupVaultSettings,
              listBackupVaultsSettings,
              fetchUsableBackupVaultsSettings,
              getBackupVaultSettings,
              updateBackupVaultSettings,
              deleteBackupVaultSettings,
              listDataSourcesSettings,
              getDataSourceSettings,
              updateDataSourceSettings,
              listBackupsSettings,
              fetchBackupsForResourceTypeSettings,
              getBackupSettings,
              updateBackupSettings,
              deleteBackupSettings,
              restoreBackupSettings,
              createBackupPlanSettings,
              updateBackupPlanSettings,
              getBackupPlanSettings,
              listBackupPlansSettings,
              deleteBackupPlanSettings,
              getBackupPlanRevisionSettings,
              listBackupPlanRevisionsSettings,
              createBackupPlanAssociationSettings,
              updateBackupPlanAssociationSettings,
              getBackupPlanAssociationSettings,
              listBackupPlanAssociationsSettings,
              fetchBackupPlanAssociationsForResourceTypeSettings,
              deleteBackupPlanAssociationSettings,
              triggerBackupSettings,
              getDataSourceReferenceSettings,
              listDataSourceReferencesSettings,
              fetchDataSourceReferencesForResourceTypeSettings,
              initializeServiceSettings,
              createAutoProtectionPolicySettings,
              listAutoProtectionPoliciesSettings,
              getAutoProtectionPolicySettings,
              updateAutoProtectionPolicySettings,
              deleteAutoProtectionPolicySettings,
              createAutoProtectionPolicyBindingSettings,
              getAutoProtectionPolicyBindingSettings,
              listAutoProtectionPolicyBindingsSettings,
              listAppliedAutoProtectionPoliciesSettings,
              initiateDeleteAutoProtectionPolicyBindingSettings,
              getBindingMatchingResourceSettings,
              listBindingMatchingResourcesSettings,
              listLocationsSettings,
              getLocationSettings,
              setIamPolicySettings,
              getIamPolicySettings,
              testIamPermissionsSettings);
      initDefaults(this);
    }

    protected Builder(BackupDRStubSettings settings) {
      super(settings);

      listManagementServersSettings = settings.listManagementServersSettings.toBuilder();
      getManagementServerSettings = settings.getManagementServerSettings.toBuilder();
      createManagementServerSettings = settings.createManagementServerSettings.toBuilder();
      createManagementServerOperationSettings =
          settings.createManagementServerOperationSettings.toBuilder();
      deleteManagementServerSettings = settings.deleteManagementServerSettings.toBuilder();
      deleteManagementServerOperationSettings =
          settings.deleteManagementServerOperationSettings.toBuilder();
      createRestoreTemplateSettings = settings.createRestoreTemplateSettings.toBuilder();
      createRestoreTemplateOperationSettings =
          settings.createRestoreTemplateOperationSettings.toBuilder();
      getRestoreTemplateSettings = settings.getRestoreTemplateSettings.toBuilder();
      listRestoreTemplatesSettings = settings.listRestoreTemplatesSettings.toBuilder();
      updateRestoreTemplateSettings = settings.updateRestoreTemplateSettings.toBuilder();
      updateRestoreTemplateOperationSettings =
          settings.updateRestoreTemplateOperationSettings.toBuilder();
      deleteRestoreTemplateSettings = settings.deleteRestoreTemplateSettings.toBuilder();
      deleteRestoreTemplateOperationSettings =
          settings.deleteRestoreTemplateOperationSettings.toBuilder();
      runRestoreTemplateSettings = settings.runRestoreTemplateSettings.toBuilder();
      runRestoreTemplateOperationSettings =
          settings.runRestoreTemplateOperationSettings.toBuilder();
      getRestoreTemplateExecutionSettings =
          settings.getRestoreTemplateExecutionSettings.toBuilder();
      listRestoreTemplateExecutionsSettings =
          settings.listRestoreTemplateExecutionsSettings.toBuilder();
      triggerRestoreCleanupSettings = settings.triggerRestoreCleanupSettings.toBuilder();
      triggerRestoreCleanupOperationSettings =
          settings.triggerRestoreCleanupOperationSettings.toBuilder();
      createRestoreVerificationPlanSettings =
          settings.createRestoreVerificationPlanSettings.toBuilder();
      createRestoreVerificationPlanOperationSettings =
          settings.createRestoreVerificationPlanOperationSettings.toBuilder();
      createRestoreVerificationPlanAssociationSettings =
          settings.createRestoreVerificationPlanAssociationSettings.toBuilder();
      createRestoreVerificationPlanAssociationOperationSettings =
          settings.createRestoreVerificationPlanAssociationOperationSettings.toBuilder();
      getRestoreVerificationPlanAssociationSettings =
          settings.getRestoreVerificationPlanAssociationSettings.toBuilder();
      listRestoreVerificationPlanAssociationsSettings =
          settings.listRestoreVerificationPlanAssociationsSettings.toBuilder();
      deleteRestoreVerificationPlanAssociationSettings =
          settings.deleteRestoreVerificationPlanAssociationSettings.toBuilder();
      deleteRestoreVerificationPlanAssociationOperationSettings =
          settings.deleteRestoreVerificationPlanAssociationOperationSettings.toBuilder();
      triggerRestoreVerificationSettings = settings.triggerRestoreVerificationSettings.toBuilder();
      triggerRestoreVerificationOperationSettings =
          settings.triggerRestoreVerificationOperationSettings.toBuilder();
      getRestoreVerificationPlanSettings = settings.getRestoreVerificationPlanSettings.toBuilder();
      listRestoreVerificationPlansSettings =
          settings.listRestoreVerificationPlansSettings.toBuilder();
      deleteRestoreVerificationPlanSettings =
          settings.deleteRestoreVerificationPlanSettings.toBuilder();
      deleteRestoreVerificationPlanOperationSettings =
          settings.deleteRestoreVerificationPlanOperationSettings.toBuilder();
      createBackupVaultSettings = settings.createBackupVaultSettings.toBuilder();
      createBackupVaultOperationSettings = settings.createBackupVaultOperationSettings.toBuilder();
      listBackupVaultsSettings = settings.listBackupVaultsSettings.toBuilder();
      fetchUsableBackupVaultsSettings = settings.fetchUsableBackupVaultsSettings.toBuilder();
      getBackupVaultSettings = settings.getBackupVaultSettings.toBuilder();
      updateBackupVaultSettings = settings.updateBackupVaultSettings.toBuilder();
      updateBackupVaultOperationSettings = settings.updateBackupVaultOperationSettings.toBuilder();
      deleteBackupVaultSettings = settings.deleteBackupVaultSettings.toBuilder();
      deleteBackupVaultOperationSettings = settings.deleteBackupVaultOperationSettings.toBuilder();
      listDataSourcesSettings = settings.listDataSourcesSettings.toBuilder();
      getDataSourceSettings = settings.getDataSourceSettings.toBuilder();
      updateDataSourceSettings = settings.updateDataSourceSettings.toBuilder();
      updateDataSourceOperationSettings = settings.updateDataSourceOperationSettings.toBuilder();
      listBackupsSettings = settings.listBackupsSettings.toBuilder();
      fetchBackupsForResourceTypeSettings =
          settings.fetchBackupsForResourceTypeSettings.toBuilder();
      getBackupSettings = settings.getBackupSettings.toBuilder();
      updateBackupSettings = settings.updateBackupSettings.toBuilder();
      updateBackupOperationSettings = settings.updateBackupOperationSettings.toBuilder();
      deleteBackupSettings = settings.deleteBackupSettings.toBuilder();
      deleteBackupOperationSettings = settings.deleteBackupOperationSettings.toBuilder();
      restoreBackupSettings = settings.restoreBackupSettings.toBuilder();
      restoreBackupOperationSettings = settings.restoreBackupOperationSettings.toBuilder();
      createBackupPlanSettings = settings.createBackupPlanSettings.toBuilder();
      createBackupPlanOperationSettings = settings.createBackupPlanOperationSettings.toBuilder();
      updateBackupPlanSettings = settings.updateBackupPlanSettings.toBuilder();
      updateBackupPlanOperationSettings = settings.updateBackupPlanOperationSettings.toBuilder();
      getBackupPlanSettings = settings.getBackupPlanSettings.toBuilder();
      listBackupPlansSettings = settings.listBackupPlansSettings.toBuilder();
      deleteBackupPlanSettings = settings.deleteBackupPlanSettings.toBuilder();
      deleteBackupPlanOperationSettings = settings.deleteBackupPlanOperationSettings.toBuilder();
      getBackupPlanRevisionSettings = settings.getBackupPlanRevisionSettings.toBuilder();
      listBackupPlanRevisionsSettings = settings.listBackupPlanRevisionsSettings.toBuilder();
      createBackupPlanAssociationSettings =
          settings.createBackupPlanAssociationSettings.toBuilder();
      createBackupPlanAssociationOperationSettings =
          settings.createBackupPlanAssociationOperationSettings.toBuilder();
      updateBackupPlanAssociationSettings =
          settings.updateBackupPlanAssociationSettings.toBuilder();
      updateBackupPlanAssociationOperationSettings =
          settings.updateBackupPlanAssociationOperationSettings.toBuilder();
      getBackupPlanAssociationSettings = settings.getBackupPlanAssociationSettings.toBuilder();
      listBackupPlanAssociationsSettings = settings.listBackupPlanAssociationsSettings.toBuilder();
      fetchBackupPlanAssociationsForResourceTypeSettings =
          settings.fetchBackupPlanAssociationsForResourceTypeSettings.toBuilder();
      deleteBackupPlanAssociationSettings =
          settings.deleteBackupPlanAssociationSettings.toBuilder();
      deleteBackupPlanAssociationOperationSettings =
          settings.deleteBackupPlanAssociationOperationSettings.toBuilder();
      triggerBackupSettings = settings.triggerBackupSettings.toBuilder();
      triggerBackupOperationSettings = settings.triggerBackupOperationSettings.toBuilder();
      getDataSourceReferenceSettings = settings.getDataSourceReferenceSettings.toBuilder();
      listDataSourceReferencesSettings = settings.listDataSourceReferencesSettings.toBuilder();
      fetchDataSourceReferencesForResourceTypeSettings =
          settings.fetchDataSourceReferencesForResourceTypeSettings.toBuilder();
      initializeServiceSettings = settings.initializeServiceSettings.toBuilder();
      initializeServiceOperationSettings = settings.initializeServiceOperationSettings.toBuilder();
      createAutoProtectionPolicySettings = settings.createAutoProtectionPolicySettings.toBuilder();
      createAutoProtectionPolicyOperationSettings =
          settings.createAutoProtectionPolicyOperationSettings.toBuilder();
      listAutoProtectionPoliciesSettings = settings.listAutoProtectionPoliciesSettings.toBuilder();
      getAutoProtectionPolicySettings = settings.getAutoProtectionPolicySettings.toBuilder();
      updateAutoProtectionPolicySettings = settings.updateAutoProtectionPolicySettings.toBuilder();
      updateAutoProtectionPolicyOperationSettings =
          settings.updateAutoProtectionPolicyOperationSettings.toBuilder();
      deleteAutoProtectionPolicySettings = settings.deleteAutoProtectionPolicySettings.toBuilder();
      deleteAutoProtectionPolicyOperationSettings =
          settings.deleteAutoProtectionPolicyOperationSettings.toBuilder();
      createAutoProtectionPolicyBindingSettings =
          settings.createAutoProtectionPolicyBindingSettings.toBuilder();
      createAutoProtectionPolicyBindingOperationSettings =
          settings.createAutoProtectionPolicyBindingOperationSettings.toBuilder();
      getAutoProtectionPolicyBindingSettings =
          settings.getAutoProtectionPolicyBindingSettings.toBuilder();
      listAutoProtectionPolicyBindingsSettings =
          settings.listAutoProtectionPolicyBindingsSettings.toBuilder();
      listAppliedAutoProtectionPoliciesSettings =
          settings.listAppliedAutoProtectionPoliciesSettings.toBuilder();
      initiateDeleteAutoProtectionPolicyBindingSettings =
          settings.initiateDeleteAutoProtectionPolicyBindingSettings.toBuilder();
      initiateDeleteAutoProtectionPolicyBindingOperationSettings =
          settings.initiateDeleteAutoProtectionPolicyBindingOperationSettings.toBuilder();
      getBindingMatchingResourceSettings = settings.getBindingMatchingResourceSettings.toBuilder();
      listBindingMatchingResourcesSettings =
          settings.listBindingMatchingResourcesSettings.toBuilder();
      listLocationsSettings = settings.listLocationsSettings.toBuilder();
      getLocationSettings = settings.getLocationSettings.toBuilder();
      setIamPolicySettings = settings.setIamPolicySettings.toBuilder();
      getIamPolicySettings = settings.getIamPolicySettings.toBuilder();
      testIamPermissionsSettings = settings.testIamPermissionsSettings.toBuilder();

      unaryMethodSettingsBuilders =
          ImmutableList.<UnaryCallSettings.Builder<?, ?>>of(
              listManagementServersSettings,
              getManagementServerSettings,
              createManagementServerSettings,
              deleteManagementServerSettings,
              createRestoreTemplateSettings,
              getRestoreTemplateSettings,
              listRestoreTemplatesSettings,
              updateRestoreTemplateSettings,
              deleteRestoreTemplateSettings,
              runRestoreTemplateSettings,
              getRestoreTemplateExecutionSettings,
              listRestoreTemplateExecutionsSettings,
              triggerRestoreCleanupSettings,
              createRestoreVerificationPlanSettings,
              createRestoreVerificationPlanAssociationSettings,
              getRestoreVerificationPlanAssociationSettings,
              listRestoreVerificationPlanAssociationsSettings,
              deleteRestoreVerificationPlanAssociationSettings,
              triggerRestoreVerificationSettings,
              getRestoreVerificationPlanSettings,
              listRestoreVerificationPlansSettings,
              deleteRestoreVerificationPlanSettings,
              createBackupVaultSettings,
              listBackupVaultsSettings,
              fetchUsableBackupVaultsSettings,
              getBackupVaultSettings,
              updateBackupVaultSettings,
              deleteBackupVaultSettings,
              listDataSourcesSettings,
              getDataSourceSettings,
              updateDataSourceSettings,
              listBackupsSettings,
              fetchBackupsForResourceTypeSettings,
              getBackupSettings,
              updateBackupSettings,
              deleteBackupSettings,
              restoreBackupSettings,
              createBackupPlanSettings,
              updateBackupPlanSettings,
              getBackupPlanSettings,
              listBackupPlansSettings,
              deleteBackupPlanSettings,
              getBackupPlanRevisionSettings,
              listBackupPlanRevisionsSettings,
              createBackupPlanAssociationSettings,
              updateBackupPlanAssociationSettings,
              getBackupPlanAssociationSettings,
              listBackupPlanAssociationsSettings,
              fetchBackupPlanAssociationsForResourceTypeSettings,
              deleteBackupPlanAssociationSettings,
              triggerBackupSettings,
              getDataSourceReferenceSettings,
              listDataSourceReferencesSettings,
              fetchDataSourceReferencesForResourceTypeSettings,
              initializeServiceSettings,
              createAutoProtectionPolicySettings,
              listAutoProtectionPoliciesSettings,
              getAutoProtectionPolicySettings,
              updateAutoProtectionPolicySettings,
              deleteAutoProtectionPolicySettings,
              createAutoProtectionPolicyBindingSettings,
              getAutoProtectionPolicyBindingSettings,
              listAutoProtectionPolicyBindingsSettings,
              listAppliedAutoProtectionPoliciesSettings,
              initiateDeleteAutoProtectionPolicyBindingSettings,
              getBindingMatchingResourceSettings,
              listBindingMatchingResourcesSettings,
              listLocationsSettings,
              getLocationSettings,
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
          .listManagementServersSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_0_params"));

      builder
          .getManagementServerSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_0_params"));

      builder
          .createManagementServerSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_1_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_1_params"));

      builder
          .deleteManagementServerSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_1_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_1_params"));

      builder
          .createRestoreTemplateSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_1_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_1_params"));

      builder
          .getRestoreTemplateSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_0_params"));

      builder
          .listRestoreTemplatesSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_0_params"));

      builder
          .updateRestoreTemplateSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_1_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_1_params"));

      builder
          .deleteRestoreTemplateSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_1_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_1_params"));

      builder
          .runRestoreTemplateSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_1_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_1_params"));

      builder
          .getRestoreTemplateExecutionSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_0_params"));

      builder
          .listRestoreTemplateExecutionsSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_0_params"));

      builder
          .triggerRestoreCleanupSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_1_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_1_params"));

      builder
          .createRestoreVerificationPlanSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_1_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_1_params"));

      builder
          .createRestoreVerificationPlanAssociationSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_1_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_1_params"));

      builder
          .getRestoreVerificationPlanAssociationSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_0_params"));

      builder
          .listRestoreVerificationPlanAssociationsSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_0_params"));

      builder
          .deleteRestoreVerificationPlanAssociationSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_1_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_1_params"));

      builder
          .triggerRestoreVerificationSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_1_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_1_params"));

      builder
          .getRestoreVerificationPlanSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_0_params"));

      builder
          .listRestoreVerificationPlansSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_0_params"));

      builder
          .deleteRestoreVerificationPlanSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_1_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_1_params"));

      builder
          .createBackupVaultSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_0_params"));

      builder
          .listBackupVaultsSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_0_params"));

      builder
          .fetchUsableBackupVaultsSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_0_params"));

      builder
          .getBackupVaultSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_0_params"));

      builder
          .updateBackupVaultSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_1_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_1_params"));

      builder
          .deleteBackupVaultSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_0_params"));

      builder
          .listDataSourcesSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_0_params"));

      builder
          .getDataSourceSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_0_params"));

      builder
          .updateDataSourceSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_1_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_1_params"));

      builder
          .listBackupsSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_0_params"));

      builder
          .fetchBackupsForResourceTypeSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .getBackupSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_0_params"));

      builder
          .updateBackupSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_1_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_1_params"));

      builder
          .deleteBackupSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .restoreBackupSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_1_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_1_params"));

      builder
          .createBackupPlanSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .updateBackupPlanSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .getBackupPlanSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .listBackupPlansSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .deleteBackupPlanSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .getBackupPlanRevisionSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .listBackupPlanRevisionsSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .createBackupPlanAssociationSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .updateBackupPlanAssociationSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .getBackupPlanAssociationSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .listBackupPlanAssociationsSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .fetchBackupPlanAssociationsForResourceTypeSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .deleteBackupPlanAssociationSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .triggerBackupSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .getDataSourceReferenceSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .listDataSourceReferencesSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .fetchDataSourceReferencesForResourceTypeSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .initializeServiceSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_0_params"));

      builder
          .createAutoProtectionPolicySettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_1_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_1_params"));

      builder
          .listAutoProtectionPoliciesSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_0_params"));

      builder
          .getAutoProtectionPolicySettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_0_params"));

      builder
          .updateAutoProtectionPolicySettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_1_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_1_params"));

      builder
          .deleteAutoProtectionPolicySettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_1_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_1_params"));

      builder
          .createAutoProtectionPolicyBindingSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_1_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_1_params"));

      builder
          .getAutoProtectionPolicyBindingSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_0_params"));

      builder
          .listAutoProtectionPolicyBindingsSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_0_params"));

      builder
          .listAppliedAutoProtectionPoliciesSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_0_params"));

      builder
          .initiateDeleteAutoProtectionPolicyBindingSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_1_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_1_params"));

      builder
          .getBindingMatchingResourceSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .listBindingMatchingResourcesSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_0_params"));

      builder
          .listLocationsSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .getLocationSettings()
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
          .createManagementServerOperationSettings()
          .setInitialCallSettings(
              UnaryCallSettings
                  .<CreateManagementServerRequest, OperationSnapshot>newUnaryCallSettingsBuilder()
                  .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_1_codes"))
                  .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_1_params"))
                  .build())
          .setResponseTransformer(
              ProtoOperationTransformers.ResponseTransformer.create(ManagementServer.class))
          .setMetadataTransformer(
              ProtoOperationTransformers.MetadataTransformer.create(OperationMetadata.class))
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
          .deleteManagementServerOperationSettings()
          .setInitialCallSettings(
              UnaryCallSettings
                  .<DeleteManagementServerRequest, OperationSnapshot>newUnaryCallSettingsBuilder()
                  .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_1_codes"))
                  .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_1_params"))
                  .build())
          .setResponseTransformer(
              ProtoOperationTransformers.ResponseTransformer.create(Empty.class))
          .setMetadataTransformer(
              ProtoOperationTransformers.MetadataTransformer.create(OperationMetadata.class))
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
          .createRestoreTemplateOperationSettings()
          .setInitialCallSettings(
              UnaryCallSettings
                  .<CreateRestoreTemplateRequest, OperationSnapshot>newUnaryCallSettingsBuilder()
                  .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_1_codes"))
                  .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_1_params"))
                  .build())
          .setResponseTransformer(
              ProtoOperationTransformers.ResponseTransformer.create(RestoreTemplate.class))
          .setMetadataTransformer(
              ProtoOperationTransformers.MetadataTransformer.create(OperationMetadata.class))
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
          .updateRestoreTemplateOperationSettings()
          .setInitialCallSettings(
              UnaryCallSettings
                  .<UpdateRestoreTemplateRequest, OperationSnapshot>newUnaryCallSettingsBuilder()
                  .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_1_codes"))
                  .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_1_params"))
                  .build())
          .setResponseTransformer(
              ProtoOperationTransformers.ResponseTransformer.create(RestoreTemplate.class))
          .setMetadataTransformer(
              ProtoOperationTransformers.MetadataTransformer.create(OperationMetadata.class))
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
          .deleteRestoreTemplateOperationSettings()
          .setInitialCallSettings(
              UnaryCallSettings
                  .<DeleteRestoreTemplateRequest, OperationSnapshot>newUnaryCallSettingsBuilder()
                  .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_1_codes"))
                  .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_1_params"))
                  .build())
          .setResponseTransformer(
              ProtoOperationTransformers.ResponseTransformer.create(Empty.class))
          .setMetadataTransformer(
              ProtoOperationTransformers.MetadataTransformer.create(OperationMetadata.class))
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
          .runRestoreTemplateOperationSettings()
          .setInitialCallSettings(
              UnaryCallSettings
                  .<RunRestoreTemplateRequest, OperationSnapshot>newUnaryCallSettingsBuilder()
                  .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_1_codes"))
                  .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_1_params"))
                  .build())
          .setResponseTransformer(
              ProtoOperationTransformers.ResponseTransformer.create(
                  RunRestoreTemplateResponse.class))
          .setMetadataTransformer(
              ProtoOperationTransformers.MetadataTransformer.create(OperationMetadata.class))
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
          .triggerRestoreCleanupOperationSettings()
          .setInitialCallSettings(
              UnaryCallSettings
                  .<TriggerRestoreCleanupRequest, OperationSnapshot>newUnaryCallSettingsBuilder()
                  .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_1_codes"))
                  .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_1_params"))
                  .build())
          .setResponseTransformer(
              ProtoOperationTransformers.ResponseTransformer.create(RestoreTemplateExecution.class))
          .setMetadataTransformer(
              ProtoOperationTransformers.MetadataTransformer.create(OperationMetadata.class))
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
          .createRestoreVerificationPlanOperationSettings()
          .setInitialCallSettings(
              UnaryCallSettings
                  .<CreateRestoreVerificationPlanRequest, OperationSnapshot>
                      newUnaryCallSettingsBuilder()
                  .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_1_codes"))
                  .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_1_params"))
                  .build())
          .setResponseTransformer(
              ProtoOperationTransformers.ResponseTransformer.create(RestoreVerificationPlan.class))
          .setMetadataTransformer(
              ProtoOperationTransformers.MetadataTransformer.create(OperationMetadata.class))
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
          .createRestoreVerificationPlanAssociationOperationSettings()
          .setInitialCallSettings(
              UnaryCallSettings
                  .<CreateRestoreVerificationPlanAssociationRequest, OperationSnapshot>
                      newUnaryCallSettingsBuilder()
                  .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_1_codes"))
                  .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_1_params"))
                  .build())
          .setResponseTransformer(
              ProtoOperationTransformers.ResponseTransformer.create(
                  RestoreVerificationPlanAssociation.class))
          .setMetadataTransformer(
              ProtoOperationTransformers.MetadataTransformer.create(OperationMetadata.class))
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
          .deleteRestoreVerificationPlanAssociationOperationSettings()
          .setInitialCallSettings(
              UnaryCallSettings
                  .<DeleteRestoreVerificationPlanAssociationRequest, OperationSnapshot>
                      newUnaryCallSettingsBuilder()
                  .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_1_codes"))
                  .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_1_params"))
                  .build())
          .setResponseTransformer(
              ProtoOperationTransformers.ResponseTransformer.create(Empty.class))
          .setMetadataTransformer(
              ProtoOperationTransformers.MetadataTransformer.create(OperationMetadata.class))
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
          .triggerRestoreVerificationOperationSettings()
          .setInitialCallSettings(
              UnaryCallSettings
                  .<TriggerRestoreVerificationRequest, OperationSnapshot>
                      newUnaryCallSettingsBuilder()
                  .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_1_codes"))
                  .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_1_params"))
                  .build())
          .setResponseTransformer(
              ProtoOperationTransformers.ResponseTransformer.create(
                  TriggerRestoreVerificationResponse.class))
          .setMetadataTransformer(
              ProtoOperationTransformers.MetadataTransformer.create(OperationMetadata.class))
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
          .deleteRestoreVerificationPlanOperationSettings()
          .setInitialCallSettings(
              UnaryCallSettings
                  .<DeleteRestoreVerificationPlanRequest, OperationSnapshot>
                      newUnaryCallSettingsBuilder()
                  .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_1_codes"))
                  .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_1_params"))
                  .build())
          .setResponseTransformer(
              ProtoOperationTransformers.ResponseTransformer.create(Empty.class))
          .setMetadataTransformer(
              ProtoOperationTransformers.MetadataTransformer.create(OperationMetadata.class))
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
          .createBackupVaultOperationSettings()
          .setInitialCallSettings(
              UnaryCallSettings
                  .<CreateBackupVaultRequest, OperationSnapshot>newUnaryCallSettingsBuilder()
                  .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_0_codes"))
                  .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_0_params"))
                  .build())
          .setResponseTransformer(
              ProtoOperationTransformers.ResponseTransformer.create(BackupVault.class))
          .setMetadataTransformer(
              ProtoOperationTransformers.MetadataTransformer.create(OperationMetadata.class))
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
          .updateBackupVaultOperationSettings()
          .setInitialCallSettings(
              UnaryCallSettings
                  .<UpdateBackupVaultRequest, OperationSnapshot>newUnaryCallSettingsBuilder()
                  .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_1_codes"))
                  .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_1_params"))
                  .build())
          .setResponseTransformer(
              ProtoOperationTransformers.ResponseTransformer.create(BackupVault.class))
          .setMetadataTransformer(
              ProtoOperationTransformers.MetadataTransformer.create(OperationMetadata.class))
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
          .deleteBackupVaultOperationSettings()
          .setInitialCallSettings(
              UnaryCallSettings
                  .<DeleteBackupVaultRequest, OperationSnapshot>newUnaryCallSettingsBuilder()
                  .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_0_codes"))
                  .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_0_params"))
                  .build())
          .setResponseTransformer(
              ProtoOperationTransformers.ResponseTransformer.create(Empty.class))
          .setMetadataTransformer(
              ProtoOperationTransformers.MetadataTransformer.create(OperationMetadata.class))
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
          .updateDataSourceOperationSettings()
          .setInitialCallSettings(
              UnaryCallSettings
                  .<UpdateDataSourceRequest, OperationSnapshot>newUnaryCallSettingsBuilder()
                  .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_1_codes"))
                  .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_1_params"))
                  .build())
          .setResponseTransformer(
              ProtoOperationTransformers.ResponseTransformer.create(DataSource.class))
          .setMetadataTransformer(
              ProtoOperationTransformers.MetadataTransformer.create(OperationMetadata.class))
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
          .updateBackupOperationSettings()
          .setInitialCallSettings(
              UnaryCallSettings
                  .<UpdateBackupRequest, OperationSnapshot>newUnaryCallSettingsBuilder()
                  .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_1_codes"))
                  .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_1_params"))
                  .build())
          .setResponseTransformer(
              ProtoOperationTransformers.ResponseTransformer.create(Backup.class))
          .setMetadataTransformer(
              ProtoOperationTransformers.MetadataTransformer.create(OperationMetadata.class))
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
          .deleteBackupOperationSettings()
          .setInitialCallSettings(
              UnaryCallSettings
                  .<DeleteBackupRequest, OperationSnapshot>newUnaryCallSettingsBuilder()
                  .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
                  .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"))
                  .build())
          .setResponseTransformer(
              ProtoOperationTransformers.ResponseTransformer.create(Backup.class))
          .setMetadataTransformer(
              ProtoOperationTransformers.MetadataTransformer.create(OperationMetadata.class))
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
          .restoreBackupOperationSettings()
          .setInitialCallSettings(
              UnaryCallSettings
                  .<RestoreBackupRequest, OperationSnapshot>newUnaryCallSettingsBuilder()
                  .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_1_codes"))
                  .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_1_params"))
                  .build())
          .setResponseTransformer(
              ProtoOperationTransformers.ResponseTransformer.create(RestoreBackupResponse.class))
          .setMetadataTransformer(
              ProtoOperationTransformers.MetadataTransformer.create(OperationMetadata.class))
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
          .createBackupPlanOperationSettings()
          .setInitialCallSettings(
              UnaryCallSettings
                  .<CreateBackupPlanRequest, OperationSnapshot>newUnaryCallSettingsBuilder()
                  .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
                  .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"))
                  .build())
          .setResponseTransformer(
              ProtoOperationTransformers.ResponseTransformer.create(BackupPlan.class))
          .setMetadataTransformer(
              ProtoOperationTransformers.MetadataTransformer.create(OperationMetadata.class))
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
          .updateBackupPlanOperationSettings()
          .setInitialCallSettings(
              UnaryCallSettings
                  .<UpdateBackupPlanRequest, OperationSnapshot>newUnaryCallSettingsBuilder()
                  .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
                  .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"))
                  .build())
          .setResponseTransformer(
              ProtoOperationTransformers.ResponseTransformer.create(BackupPlan.class))
          .setMetadataTransformer(
              ProtoOperationTransformers.MetadataTransformer.create(OperationMetadata.class))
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
          .deleteBackupPlanOperationSettings()
          .setInitialCallSettings(
              UnaryCallSettings
                  .<DeleteBackupPlanRequest, OperationSnapshot>newUnaryCallSettingsBuilder()
                  .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
                  .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"))
                  .build())
          .setResponseTransformer(
              ProtoOperationTransformers.ResponseTransformer.create(Empty.class))
          .setMetadataTransformer(
              ProtoOperationTransformers.MetadataTransformer.create(OperationMetadata.class))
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
          .createBackupPlanAssociationOperationSettings()
          .setInitialCallSettings(
              UnaryCallSettings
                  .<CreateBackupPlanAssociationRequest, OperationSnapshot>
                      newUnaryCallSettingsBuilder()
                  .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
                  .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"))
                  .build())
          .setResponseTransformer(
              ProtoOperationTransformers.ResponseTransformer.create(BackupPlanAssociation.class))
          .setMetadataTransformer(
              ProtoOperationTransformers.MetadataTransformer.create(OperationMetadata.class))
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
          .updateBackupPlanAssociationOperationSettings()
          .setInitialCallSettings(
              UnaryCallSettings
                  .<UpdateBackupPlanAssociationRequest, OperationSnapshot>
                      newUnaryCallSettingsBuilder()
                  .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
                  .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"))
                  .build())
          .setResponseTransformer(
              ProtoOperationTransformers.ResponseTransformer.create(BackupPlanAssociation.class))
          .setMetadataTransformer(
              ProtoOperationTransformers.MetadataTransformer.create(OperationMetadata.class))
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
          .deleteBackupPlanAssociationOperationSettings()
          .setInitialCallSettings(
              UnaryCallSettings
                  .<DeleteBackupPlanAssociationRequest, OperationSnapshot>
                      newUnaryCallSettingsBuilder()
                  .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
                  .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"))
                  .build())
          .setResponseTransformer(
              ProtoOperationTransformers.ResponseTransformer.create(Empty.class))
          .setMetadataTransformer(
              ProtoOperationTransformers.MetadataTransformer.create(OperationMetadata.class))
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
          .triggerBackupOperationSettings()
          .setInitialCallSettings(
              UnaryCallSettings
                  .<TriggerBackupRequest, OperationSnapshot>newUnaryCallSettingsBuilder()
                  .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
                  .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"))
                  .build())
          .setResponseTransformer(
              ProtoOperationTransformers.ResponseTransformer.create(BackupPlanAssociation.class))
          .setMetadataTransformer(
              ProtoOperationTransformers.MetadataTransformer.create(OperationMetadata.class))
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
          .initializeServiceOperationSettings()
          .setInitialCallSettings(
              UnaryCallSettings
                  .<InitializeServiceRequest, OperationSnapshot>newUnaryCallSettingsBuilder()
                  .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_0_codes"))
                  .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_0_params"))
                  .build())
          .setResponseTransformer(
              ProtoOperationTransformers.ResponseTransformer.create(
                  InitializeServiceResponse.class))
          .setMetadataTransformer(
              ProtoOperationTransformers.MetadataTransformer.create(OperationMetadata.class))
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
          .createAutoProtectionPolicyOperationSettings()
          .setInitialCallSettings(
              UnaryCallSettings
                  .<CreateAutoProtectionPolicyRequest, OperationSnapshot>
                      newUnaryCallSettingsBuilder()
                  .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_1_codes"))
                  .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_1_params"))
                  .build())
          .setResponseTransformer(
              ProtoOperationTransformers.ResponseTransformer.create(AutoProtectionPolicy.class))
          .setMetadataTransformer(
              ProtoOperationTransformers.MetadataTransformer.create(OperationMetadata.class))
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
          .updateAutoProtectionPolicyOperationSettings()
          .setInitialCallSettings(
              UnaryCallSettings
                  .<UpdateAutoProtectionPolicyRequest, OperationSnapshot>
                      newUnaryCallSettingsBuilder()
                  .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_1_codes"))
                  .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_1_params"))
                  .build())
          .setResponseTransformer(
              ProtoOperationTransformers.ResponseTransformer.create(AutoProtectionPolicy.class))
          .setMetadataTransformer(
              ProtoOperationTransformers.MetadataTransformer.create(OperationMetadata.class))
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
          .deleteAutoProtectionPolicyOperationSettings()
          .setInitialCallSettings(
              UnaryCallSettings
                  .<DeleteAutoProtectionPolicyRequest, OperationSnapshot>
                      newUnaryCallSettingsBuilder()
                  .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_1_codes"))
                  .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_1_params"))
                  .build())
          .setResponseTransformer(
              ProtoOperationTransformers.ResponseTransformer.create(Empty.class))
          .setMetadataTransformer(
              ProtoOperationTransformers.MetadataTransformer.create(OperationMetadata.class))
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
          .createAutoProtectionPolicyBindingOperationSettings()
          .setInitialCallSettings(
              UnaryCallSettings
                  .<CreateAutoProtectionPolicyBindingRequest, OperationSnapshot>
                      newUnaryCallSettingsBuilder()
                  .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_1_codes"))
                  .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_1_params"))
                  .build())
          .setResponseTransformer(
              ProtoOperationTransformers.ResponseTransformer.create(
                  AutoProtectionPolicyBinding.class))
          .setMetadataTransformer(
              ProtoOperationTransformers.MetadataTransformer.create(OperationMetadata.class))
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
          .initiateDeleteAutoProtectionPolicyBindingOperationSettings()
          .setInitialCallSettings(
              UnaryCallSettings
                  .<InitiateDeleteAutoProtectionPolicyBindingRequest, OperationSnapshot>
                      newUnaryCallSettingsBuilder()
                  .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_1_codes"))
                  .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_1_params"))
                  .build())
          .setResponseTransformer(
              ProtoOperationTransformers.ResponseTransformer.create(
                  AutoProtectionPolicyBinding.class))
          .setMetadataTransformer(
              ProtoOperationTransformers.MetadataTransformer.create(OperationMetadata.class))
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

    /** Returns the builder for the settings used for calls to listManagementServers. */
    public PagedCallSettings.Builder<
            ListManagementServersRequest,
            ListManagementServersResponse,
            ListManagementServersPagedResponse>
        listManagementServersSettings() {
      return listManagementServersSettings;
    }

    /** Returns the builder for the settings used for calls to getManagementServer. */
    public UnaryCallSettings.Builder<GetManagementServerRequest, ManagementServer>
        getManagementServerSettings() {
      return getManagementServerSettings;
    }

    /** Returns the builder for the settings used for calls to createManagementServer. */
    public UnaryCallSettings.Builder<CreateManagementServerRequest, Operation>
        createManagementServerSettings() {
      return createManagementServerSettings;
    }

    /** Returns the builder for the settings used for calls to createManagementServer. */
    public OperationCallSettings.Builder<
            CreateManagementServerRequest, ManagementServer, OperationMetadata>
        createManagementServerOperationSettings() {
      return createManagementServerOperationSettings;
    }

    /** Returns the builder for the settings used for calls to deleteManagementServer. */
    public UnaryCallSettings.Builder<DeleteManagementServerRequest, Operation>
        deleteManagementServerSettings() {
      return deleteManagementServerSettings;
    }

    /** Returns the builder for the settings used for calls to deleteManagementServer. */
    public OperationCallSettings.Builder<DeleteManagementServerRequest, Empty, OperationMetadata>
        deleteManagementServerOperationSettings() {
      return deleteManagementServerOperationSettings;
    }

    /** Returns the builder for the settings used for calls to createRestoreTemplate. */
    public UnaryCallSettings.Builder<CreateRestoreTemplateRequest, Operation>
        createRestoreTemplateSettings() {
      return createRestoreTemplateSettings;
    }

    /** Returns the builder for the settings used for calls to createRestoreTemplate. */
    public OperationCallSettings.Builder<
            CreateRestoreTemplateRequest, RestoreTemplate, OperationMetadata>
        createRestoreTemplateOperationSettings() {
      return createRestoreTemplateOperationSettings;
    }

    /** Returns the builder for the settings used for calls to getRestoreTemplate. */
    public UnaryCallSettings.Builder<GetRestoreTemplateRequest, RestoreTemplate>
        getRestoreTemplateSettings() {
      return getRestoreTemplateSettings;
    }

    /** Returns the builder for the settings used for calls to listRestoreTemplates. */
    public PagedCallSettings.Builder<
            ListRestoreTemplatesRequest,
            ListRestoreTemplatesResponse,
            ListRestoreTemplatesPagedResponse>
        listRestoreTemplatesSettings() {
      return listRestoreTemplatesSettings;
    }

    /** Returns the builder for the settings used for calls to updateRestoreTemplate. */
    public UnaryCallSettings.Builder<UpdateRestoreTemplateRequest, Operation>
        updateRestoreTemplateSettings() {
      return updateRestoreTemplateSettings;
    }

    /** Returns the builder for the settings used for calls to updateRestoreTemplate. */
    public OperationCallSettings.Builder<
            UpdateRestoreTemplateRequest, RestoreTemplate, OperationMetadata>
        updateRestoreTemplateOperationSettings() {
      return updateRestoreTemplateOperationSettings;
    }

    /** Returns the builder for the settings used for calls to deleteRestoreTemplate. */
    public UnaryCallSettings.Builder<DeleteRestoreTemplateRequest, Operation>
        deleteRestoreTemplateSettings() {
      return deleteRestoreTemplateSettings;
    }

    /** Returns the builder for the settings used for calls to deleteRestoreTemplate. */
    public OperationCallSettings.Builder<DeleteRestoreTemplateRequest, Empty, OperationMetadata>
        deleteRestoreTemplateOperationSettings() {
      return deleteRestoreTemplateOperationSettings;
    }

    /** Returns the builder for the settings used for calls to runRestoreTemplate. */
    public UnaryCallSettings.Builder<RunRestoreTemplateRequest, Operation>
        runRestoreTemplateSettings() {
      return runRestoreTemplateSettings;
    }

    /** Returns the builder for the settings used for calls to runRestoreTemplate. */
    public OperationCallSettings.Builder<
            RunRestoreTemplateRequest, RunRestoreTemplateResponse, OperationMetadata>
        runRestoreTemplateOperationSettings() {
      return runRestoreTemplateOperationSettings;
    }

    /** Returns the builder for the settings used for calls to getRestoreTemplateExecution. */
    public UnaryCallSettings.Builder<GetRestoreTemplateExecutionRequest, RestoreTemplateExecution>
        getRestoreTemplateExecutionSettings() {
      return getRestoreTemplateExecutionSettings;
    }

    /** Returns the builder for the settings used for calls to listRestoreTemplateExecutions. */
    public PagedCallSettings.Builder<
            ListRestoreTemplateExecutionsRequest,
            ListRestoreTemplateExecutionsResponse,
            ListRestoreTemplateExecutionsPagedResponse>
        listRestoreTemplateExecutionsSettings() {
      return listRestoreTemplateExecutionsSettings;
    }

    /** Returns the builder for the settings used for calls to triggerRestoreCleanup. */
    public UnaryCallSettings.Builder<TriggerRestoreCleanupRequest, Operation>
        triggerRestoreCleanupSettings() {
      return triggerRestoreCleanupSettings;
    }

    /** Returns the builder for the settings used for calls to triggerRestoreCleanup. */
    public OperationCallSettings.Builder<
            TriggerRestoreCleanupRequest, RestoreTemplateExecution, OperationMetadata>
        triggerRestoreCleanupOperationSettings() {
      return triggerRestoreCleanupOperationSettings;
    }

    /** Returns the builder for the settings used for calls to createRestoreVerificationPlan. */
    public UnaryCallSettings.Builder<CreateRestoreVerificationPlanRequest, Operation>
        createRestoreVerificationPlanSettings() {
      return createRestoreVerificationPlanSettings;
    }

    /** Returns the builder for the settings used for calls to createRestoreVerificationPlan. */
    public OperationCallSettings.Builder<
            CreateRestoreVerificationPlanRequest, RestoreVerificationPlan, OperationMetadata>
        createRestoreVerificationPlanOperationSettings() {
      return createRestoreVerificationPlanOperationSettings;
    }

    /**
     * Returns the builder for the settings used for calls to
     * createRestoreVerificationPlanAssociation.
     */
    public UnaryCallSettings.Builder<CreateRestoreVerificationPlanAssociationRequest, Operation>
        createRestoreVerificationPlanAssociationSettings() {
      return createRestoreVerificationPlanAssociationSettings;
    }

    /**
     * Returns the builder for the settings used for calls to
     * createRestoreVerificationPlanAssociation.
     */
    public OperationCallSettings.Builder<
            CreateRestoreVerificationPlanAssociationRequest,
            RestoreVerificationPlanAssociation,
            OperationMetadata>
        createRestoreVerificationPlanAssociationOperationSettings() {
      return createRestoreVerificationPlanAssociationOperationSettings;
    }

    /**
     * Returns the builder for the settings used for calls to getRestoreVerificationPlanAssociation.
     */
    public UnaryCallSettings.Builder<
            GetRestoreVerificationPlanAssociationRequest, RestoreVerificationPlanAssociation>
        getRestoreVerificationPlanAssociationSettings() {
      return getRestoreVerificationPlanAssociationSettings;
    }

    /**
     * Returns the builder for the settings used for calls to
     * listRestoreVerificationPlanAssociations.
     */
    public PagedCallSettings.Builder<
            ListRestoreVerificationPlanAssociationsRequest,
            ListRestoreVerificationPlanAssociationsResponse,
            ListRestoreVerificationPlanAssociationsPagedResponse>
        listRestoreVerificationPlanAssociationsSettings() {
      return listRestoreVerificationPlanAssociationsSettings;
    }

    /**
     * Returns the builder for the settings used for calls to
     * deleteRestoreVerificationPlanAssociation.
     */
    public UnaryCallSettings.Builder<DeleteRestoreVerificationPlanAssociationRequest, Operation>
        deleteRestoreVerificationPlanAssociationSettings() {
      return deleteRestoreVerificationPlanAssociationSettings;
    }

    /**
     * Returns the builder for the settings used for calls to
     * deleteRestoreVerificationPlanAssociation.
     */
    public OperationCallSettings.Builder<
            DeleteRestoreVerificationPlanAssociationRequest, Empty, OperationMetadata>
        deleteRestoreVerificationPlanAssociationOperationSettings() {
      return deleteRestoreVerificationPlanAssociationOperationSettings;
    }

    /** Returns the builder for the settings used for calls to triggerRestoreVerification. */
    public UnaryCallSettings.Builder<TriggerRestoreVerificationRequest, Operation>
        triggerRestoreVerificationSettings() {
      return triggerRestoreVerificationSettings;
    }

    /** Returns the builder for the settings used for calls to triggerRestoreVerification. */
    public OperationCallSettings.Builder<
            TriggerRestoreVerificationRequest,
            TriggerRestoreVerificationResponse,
            OperationMetadata>
        triggerRestoreVerificationOperationSettings() {
      return triggerRestoreVerificationOperationSettings;
    }

    /** Returns the builder for the settings used for calls to getRestoreVerificationPlan. */
    public UnaryCallSettings.Builder<GetRestoreVerificationPlanRequest, RestoreVerificationPlan>
        getRestoreVerificationPlanSettings() {
      return getRestoreVerificationPlanSettings;
    }

    /** Returns the builder for the settings used for calls to listRestoreVerificationPlans. */
    public PagedCallSettings.Builder<
            ListRestoreVerificationPlansRequest,
            ListRestoreVerificationPlansResponse,
            ListRestoreVerificationPlansPagedResponse>
        listRestoreVerificationPlansSettings() {
      return listRestoreVerificationPlansSettings;
    }

    /** Returns the builder for the settings used for calls to deleteRestoreVerificationPlan. */
    public UnaryCallSettings.Builder<DeleteRestoreVerificationPlanRequest, Operation>
        deleteRestoreVerificationPlanSettings() {
      return deleteRestoreVerificationPlanSettings;
    }

    /** Returns the builder for the settings used for calls to deleteRestoreVerificationPlan. */
    public OperationCallSettings.Builder<
            DeleteRestoreVerificationPlanRequest, Empty, OperationMetadata>
        deleteRestoreVerificationPlanOperationSettings() {
      return deleteRestoreVerificationPlanOperationSettings;
    }

    /** Returns the builder for the settings used for calls to createBackupVault. */
    public UnaryCallSettings.Builder<CreateBackupVaultRequest, Operation>
        createBackupVaultSettings() {
      return createBackupVaultSettings;
    }

    /** Returns the builder for the settings used for calls to createBackupVault. */
    public OperationCallSettings.Builder<CreateBackupVaultRequest, BackupVault, OperationMetadata>
        createBackupVaultOperationSettings() {
      return createBackupVaultOperationSettings;
    }

    /** Returns the builder for the settings used for calls to listBackupVaults. */
    public PagedCallSettings.Builder<
            ListBackupVaultsRequest, ListBackupVaultsResponse, ListBackupVaultsPagedResponse>
        listBackupVaultsSettings() {
      return listBackupVaultsSettings;
    }

    /** Returns the builder for the settings used for calls to fetchUsableBackupVaults. */
    public PagedCallSettings.Builder<
            FetchUsableBackupVaultsRequest,
            FetchUsableBackupVaultsResponse,
            FetchUsableBackupVaultsPagedResponse>
        fetchUsableBackupVaultsSettings() {
      return fetchUsableBackupVaultsSettings;
    }

    /** Returns the builder for the settings used for calls to getBackupVault. */
    public UnaryCallSettings.Builder<GetBackupVaultRequest, BackupVault> getBackupVaultSettings() {
      return getBackupVaultSettings;
    }

    /** Returns the builder for the settings used for calls to updateBackupVault. */
    public UnaryCallSettings.Builder<UpdateBackupVaultRequest, Operation>
        updateBackupVaultSettings() {
      return updateBackupVaultSettings;
    }

    /** Returns the builder for the settings used for calls to updateBackupVault. */
    public OperationCallSettings.Builder<UpdateBackupVaultRequest, BackupVault, OperationMetadata>
        updateBackupVaultOperationSettings() {
      return updateBackupVaultOperationSettings;
    }

    /** Returns the builder for the settings used for calls to deleteBackupVault. */
    public UnaryCallSettings.Builder<DeleteBackupVaultRequest, Operation>
        deleteBackupVaultSettings() {
      return deleteBackupVaultSettings;
    }

    /** Returns the builder for the settings used for calls to deleteBackupVault. */
    public OperationCallSettings.Builder<DeleteBackupVaultRequest, Empty, OperationMetadata>
        deleteBackupVaultOperationSettings() {
      return deleteBackupVaultOperationSettings;
    }

    /** Returns the builder for the settings used for calls to listDataSources. */
    public PagedCallSettings.Builder<
            ListDataSourcesRequest, ListDataSourcesResponse, ListDataSourcesPagedResponse>
        listDataSourcesSettings() {
      return listDataSourcesSettings;
    }

    /** Returns the builder for the settings used for calls to getDataSource. */
    public UnaryCallSettings.Builder<GetDataSourceRequest, DataSource> getDataSourceSettings() {
      return getDataSourceSettings;
    }

    /** Returns the builder for the settings used for calls to updateDataSource. */
    public UnaryCallSettings.Builder<UpdateDataSourceRequest, Operation>
        updateDataSourceSettings() {
      return updateDataSourceSettings;
    }

    /** Returns the builder for the settings used for calls to updateDataSource. */
    public OperationCallSettings.Builder<UpdateDataSourceRequest, DataSource, OperationMetadata>
        updateDataSourceOperationSettings() {
      return updateDataSourceOperationSettings;
    }

    /** Returns the builder for the settings used for calls to listBackups. */
    public PagedCallSettings.Builder<
            ListBackupsRequest, ListBackupsResponse, ListBackupsPagedResponse>
        listBackupsSettings() {
      return listBackupsSettings;
    }

    /** Returns the builder for the settings used for calls to fetchBackupsForResourceType. */
    public PagedCallSettings.Builder<
            FetchBackupsForResourceTypeRequest,
            FetchBackupsForResourceTypeResponse,
            FetchBackupsForResourceTypePagedResponse>
        fetchBackupsForResourceTypeSettings() {
      return fetchBackupsForResourceTypeSettings;
    }

    /** Returns the builder for the settings used for calls to getBackup. */
    public UnaryCallSettings.Builder<GetBackupRequest, Backup> getBackupSettings() {
      return getBackupSettings;
    }

    /** Returns the builder for the settings used for calls to updateBackup. */
    public UnaryCallSettings.Builder<UpdateBackupRequest, Operation> updateBackupSettings() {
      return updateBackupSettings;
    }

    /** Returns the builder for the settings used for calls to updateBackup. */
    public OperationCallSettings.Builder<UpdateBackupRequest, Backup, OperationMetadata>
        updateBackupOperationSettings() {
      return updateBackupOperationSettings;
    }

    /** Returns the builder for the settings used for calls to deleteBackup. */
    public UnaryCallSettings.Builder<DeleteBackupRequest, Operation> deleteBackupSettings() {
      return deleteBackupSettings;
    }

    /** Returns the builder for the settings used for calls to deleteBackup. */
    public OperationCallSettings.Builder<DeleteBackupRequest, Backup, OperationMetadata>
        deleteBackupOperationSettings() {
      return deleteBackupOperationSettings;
    }

    /** Returns the builder for the settings used for calls to restoreBackup. */
    public UnaryCallSettings.Builder<RestoreBackupRequest, Operation> restoreBackupSettings() {
      return restoreBackupSettings;
    }

    /** Returns the builder for the settings used for calls to restoreBackup. */
    public OperationCallSettings.Builder<
            RestoreBackupRequest, RestoreBackupResponse, OperationMetadata>
        restoreBackupOperationSettings() {
      return restoreBackupOperationSettings;
    }

    /** Returns the builder for the settings used for calls to createBackupPlan. */
    public UnaryCallSettings.Builder<CreateBackupPlanRequest, Operation>
        createBackupPlanSettings() {
      return createBackupPlanSettings;
    }

    /** Returns the builder for the settings used for calls to createBackupPlan. */
    public OperationCallSettings.Builder<CreateBackupPlanRequest, BackupPlan, OperationMetadata>
        createBackupPlanOperationSettings() {
      return createBackupPlanOperationSettings;
    }

    /** Returns the builder for the settings used for calls to updateBackupPlan. */
    public UnaryCallSettings.Builder<UpdateBackupPlanRequest, Operation>
        updateBackupPlanSettings() {
      return updateBackupPlanSettings;
    }

    /** Returns the builder for the settings used for calls to updateBackupPlan. */
    public OperationCallSettings.Builder<UpdateBackupPlanRequest, BackupPlan, OperationMetadata>
        updateBackupPlanOperationSettings() {
      return updateBackupPlanOperationSettings;
    }

    /** Returns the builder for the settings used for calls to getBackupPlan. */
    public UnaryCallSettings.Builder<GetBackupPlanRequest, BackupPlan> getBackupPlanSettings() {
      return getBackupPlanSettings;
    }

    /** Returns the builder for the settings used for calls to listBackupPlans. */
    public PagedCallSettings.Builder<
            ListBackupPlansRequest, ListBackupPlansResponse, ListBackupPlansPagedResponse>
        listBackupPlansSettings() {
      return listBackupPlansSettings;
    }

    /** Returns the builder for the settings used for calls to deleteBackupPlan. */
    public UnaryCallSettings.Builder<DeleteBackupPlanRequest, Operation>
        deleteBackupPlanSettings() {
      return deleteBackupPlanSettings;
    }

    /** Returns the builder for the settings used for calls to deleteBackupPlan. */
    public OperationCallSettings.Builder<DeleteBackupPlanRequest, Empty, OperationMetadata>
        deleteBackupPlanOperationSettings() {
      return deleteBackupPlanOperationSettings;
    }

    /** Returns the builder for the settings used for calls to getBackupPlanRevision. */
    public UnaryCallSettings.Builder<GetBackupPlanRevisionRequest, BackupPlanRevision>
        getBackupPlanRevisionSettings() {
      return getBackupPlanRevisionSettings;
    }

    /** Returns the builder for the settings used for calls to listBackupPlanRevisions. */
    public PagedCallSettings.Builder<
            ListBackupPlanRevisionsRequest,
            ListBackupPlanRevisionsResponse,
            ListBackupPlanRevisionsPagedResponse>
        listBackupPlanRevisionsSettings() {
      return listBackupPlanRevisionsSettings;
    }

    /** Returns the builder for the settings used for calls to createBackupPlanAssociation. */
    public UnaryCallSettings.Builder<CreateBackupPlanAssociationRequest, Operation>
        createBackupPlanAssociationSettings() {
      return createBackupPlanAssociationSettings;
    }

    /** Returns the builder for the settings used for calls to createBackupPlanAssociation. */
    public OperationCallSettings.Builder<
            CreateBackupPlanAssociationRequest, BackupPlanAssociation, OperationMetadata>
        createBackupPlanAssociationOperationSettings() {
      return createBackupPlanAssociationOperationSettings;
    }

    /** Returns the builder for the settings used for calls to updateBackupPlanAssociation. */
    public UnaryCallSettings.Builder<UpdateBackupPlanAssociationRequest, Operation>
        updateBackupPlanAssociationSettings() {
      return updateBackupPlanAssociationSettings;
    }

    /** Returns the builder for the settings used for calls to updateBackupPlanAssociation. */
    public OperationCallSettings.Builder<
            UpdateBackupPlanAssociationRequest, BackupPlanAssociation, OperationMetadata>
        updateBackupPlanAssociationOperationSettings() {
      return updateBackupPlanAssociationOperationSettings;
    }

    /** Returns the builder for the settings used for calls to getBackupPlanAssociation. */
    public UnaryCallSettings.Builder<GetBackupPlanAssociationRequest, BackupPlanAssociation>
        getBackupPlanAssociationSettings() {
      return getBackupPlanAssociationSettings;
    }

    /** Returns the builder for the settings used for calls to listBackupPlanAssociations. */
    public PagedCallSettings.Builder<
            ListBackupPlanAssociationsRequest,
            ListBackupPlanAssociationsResponse,
            ListBackupPlanAssociationsPagedResponse>
        listBackupPlanAssociationsSettings() {
      return listBackupPlanAssociationsSettings;
    }

    /**
     * Returns the builder for the settings used for calls to
     * fetchBackupPlanAssociationsForResourceType.
     */
    public PagedCallSettings.Builder<
            FetchBackupPlanAssociationsForResourceTypeRequest,
            FetchBackupPlanAssociationsForResourceTypeResponse,
            FetchBackupPlanAssociationsForResourceTypePagedResponse>
        fetchBackupPlanAssociationsForResourceTypeSettings() {
      return fetchBackupPlanAssociationsForResourceTypeSettings;
    }

    /** Returns the builder for the settings used for calls to deleteBackupPlanAssociation. */
    public UnaryCallSettings.Builder<DeleteBackupPlanAssociationRequest, Operation>
        deleteBackupPlanAssociationSettings() {
      return deleteBackupPlanAssociationSettings;
    }

    /** Returns the builder for the settings used for calls to deleteBackupPlanAssociation. */
    public OperationCallSettings.Builder<
            DeleteBackupPlanAssociationRequest, Empty, OperationMetadata>
        deleteBackupPlanAssociationOperationSettings() {
      return deleteBackupPlanAssociationOperationSettings;
    }

    /** Returns the builder for the settings used for calls to triggerBackup. */
    public UnaryCallSettings.Builder<TriggerBackupRequest, Operation> triggerBackupSettings() {
      return triggerBackupSettings;
    }

    /** Returns the builder for the settings used for calls to triggerBackup. */
    public OperationCallSettings.Builder<
            TriggerBackupRequest, BackupPlanAssociation, OperationMetadata>
        triggerBackupOperationSettings() {
      return triggerBackupOperationSettings;
    }

    /** Returns the builder for the settings used for calls to getDataSourceReference. */
    public UnaryCallSettings.Builder<GetDataSourceReferenceRequest, DataSourceReference>
        getDataSourceReferenceSettings() {
      return getDataSourceReferenceSettings;
    }

    /** Returns the builder for the settings used for calls to listDataSourceReferences. */
    public PagedCallSettings.Builder<
            ListDataSourceReferencesRequest,
            ListDataSourceReferencesResponse,
            ListDataSourceReferencesPagedResponse>
        listDataSourceReferencesSettings() {
      return listDataSourceReferencesSettings;
    }

    /**
     * Returns the builder for the settings used for calls to
     * fetchDataSourceReferencesForResourceType.
     */
    public PagedCallSettings.Builder<
            FetchDataSourceReferencesForResourceTypeRequest,
            FetchDataSourceReferencesForResourceTypeResponse,
            FetchDataSourceReferencesForResourceTypePagedResponse>
        fetchDataSourceReferencesForResourceTypeSettings() {
      return fetchDataSourceReferencesForResourceTypeSettings;
    }

    /** Returns the builder for the settings used for calls to initializeService. */
    public UnaryCallSettings.Builder<InitializeServiceRequest, Operation>
        initializeServiceSettings() {
      return initializeServiceSettings;
    }

    /** Returns the builder for the settings used for calls to initializeService. */
    public OperationCallSettings.Builder<
            InitializeServiceRequest, InitializeServiceResponse, OperationMetadata>
        initializeServiceOperationSettings() {
      return initializeServiceOperationSettings;
    }

    /** Returns the builder for the settings used for calls to createAutoProtectionPolicy. */
    public UnaryCallSettings.Builder<CreateAutoProtectionPolicyRequest, Operation>
        createAutoProtectionPolicySettings() {
      return createAutoProtectionPolicySettings;
    }

    /** Returns the builder for the settings used for calls to createAutoProtectionPolicy. */
    public OperationCallSettings.Builder<
            CreateAutoProtectionPolicyRequest, AutoProtectionPolicy, OperationMetadata>
        createAutoProtectionPolicyOperationSettings() {
      return createAutoProtectionPolicyOperationSettings;
    }

    /** Returns the builder for the settings used for calls to listAutoProtectionPolicies. */
    public PagedCallSettings.Builder<
            ListAutoProtectionPoliciesRequest,
            ListAutoProtectionPoliciesResponse,
            ListAutoProtectionPoliciesPagedResponse>
        listAutoProtectionPoliciesSettings() {
      return listAutoProtectionPoliciesSettings;
    }

    /** Returns the builder for the settings used for calls to getAutoProtectionPolicy. */
    public UnaryCallSettings.Builder<GetAutoProtectionPolicyRequest, AutoProtectionPolicy>
        getAutoProtectionPolicySettings() {
      return getAutoProtectionPolicySettings;
    }

    /** Returns the builder for the settings used for calls to updateAutoProtectionPolicy. */
    public UnaryCallSettings.Builder<UpdateAutoProtectionPolicyRequest, Operation>
        updateAutoProtectionPolicySettings() {
      return updateAutoProtectionPolicySettings;
    }

    /** Returns the builder for the settings used for calls to updateAutoProtectionPolicy. */
    public OperationCallSettings.Builder<
            UpdateAutoProtectionPolicyRequest, AutoProtectionPolicy, OperationMetadata>
        updateAutoProtectionPolicyOperationSettings() {
      return updateAutoProtectionPolicyOperationSettings;
    }

    /** Returns the builder for the settings used for calls to deleteAutoProtectionPolicy. */
    public UnaryCallSettings.Builder<DeleteAutoProtectionPolicyRequest, Operation>
        deleteAutoProtectionPolicySettings() {
      return deleteAutoProtectionPolicySettings;
    }

    /** Returns the builder for the settings used for calls to deleteAutoProtectionPolicy. */
    public OperationCallSettings.Builder<
            DeleteAutoProtectionPolicyRequest, Empty, OperationMetadata>
        deleteAutoProtectionPolicyOperationSettings() {
      return deleteAutoProtectionPolicyOperationSettings;
    }

    /** Returns the builder for the settings used for calls to createAutoProtectionPolicyBinding. */
    public UnaryCallSettings.Builder<CreateAutoProtectionPolicyBindingRequest, Operation>
        createAutoProtectionPolicyBindingSettings() {
      return createAutoProtectionPolicyBindingSettings;
    }

    /** Returns the builder for the settings used for calls to createAutoProtectionPolicyBinding. */
    public OperationCallSettings.Builder<
            CreateAutoProtectionPolicyBindingRequest,
            AutoProtectionPolicyBinding,
            OperationMetadata>
        createAutoProtectionPolicyBindingOperationSettings() {
      return createAutoProtectionPolicyBindingOperationSettings;
    }

    /** Returns the builder for the settings used for calls to getAutoProtectionPolicyBinding. */
    public UnaryCallSettings.Builder<
            GetAutoProtectionPolicyBindingRequest, AutoProtectionPolicyBinding>
        getAutoProtectionPolicyBindingSettings() {
      return getAutoProtectionPolicyBindingSettings;
    }

    /** Returns the builder for the settings used for calls to listAutoProtectionPolicyBindings. */
    public PagedCallSettings.Builder<
            ListAutoProtectionPolicyBindingsRequest,
            ListAutoProtectionPolicyBindingsResponse,
            ListAutoProtectionPolicyBindingsPagedResponse>
        listAutoProtectionPolicyBindingsSettings() {
      return listAutoProtectionPolicyBindingsSettings;
    }

    /** Returns the builder for the settings used for calls to listAppliedAutoProtectionPolicies. */
    public PagedCallSettings.Builder<
            ListAppliedAutoProtectionPoliciesRequest,
            ListAppliedAutoProtectionPoliciesResponse,
            ListAppliedAutoProtectionPoliciesPagedResponse>
        listAppliedAutoProtectionPoliciesSettings() {
      return listAppliedAutoProtectionPoliciesSettings;
    }

    /**
     * Returns the builder for the settings used for calls to
     * initiateDeleteAutoProtectionPolicyBinding.
     */
    public UnaryCallSettings.Builder<InitiateDeleteAutoProtectionPolicyBindingRequest, Operation>
        initiateDeleteAutoProtectionPolicyBindingSettings() {
      return initiateDeleteAutoProtectionPolicyBindingSettings;
    }

    /**
     * Returns the builder for the settings used for calls to
     * initiateDeleteAutoProtectionPolicyBinding.
     */
    public OperationCallSettings.Builder<
            InitiateDeleteAutoProtectionPolicyBindingRequest,
            AutoProtectionPolicyBinding,
            OperationMetadata>
        initiateDeleteAutoProtectionPolicyBindingOperationSettings() {
      return initiateDeleteAutoProtectionPolicyBindingOperationSettings;
    }

    /** Returns the builder for the settings used for calls to getBindingMatchingResource. */
    public UnaryCallSettings.Builder<GetBindingMatchingResourceRequest, BindingMatchingResource>
        getBindingMatchingResourceSettings() {
      return getBindingMatchingResourceSettings;
    }

    /** Returns the builder for the settings used for calls to listBindingMatchingResources. */
    public PagedCallSettings.Builder<
            ListBindingMatchingResourcesRequest,
            ListBindingMatchingResourcesResponse,
            ListBindingMatchingResourcesPagedResponse>
        listBindingMatchingResourcesSettings() {
      return listBindingMatchingResourcesSettings;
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
    public BackupDRStubSettings build() throws IOException {
      return new BackupDRStubSettings(this);
    }
  }
}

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

package com.google.cloud.gkebackup.v1;

import static com.google.cloud.gkebackup.v1.BackupForGKEClient.ListBackupChannelsPagedResponse;
import static com.google.cloud.gkebackup.v1.BackupForGKEClient.ListBackupPlanBindingsPagedResponse;
import static com.google.cloud.gkebackup.v1.BackupForGKEClient.ListBackupPlansPagedResponse;
import static com.google.cloud.gkebackup.v1.BackupForGKEClient.ListBackupsPagedResponse;
import static com.google.cloud.gkebackup.v1.BackupForGKEClient.ListLocationsPagedResponse;
import static com.google.cloud.gkebackup.v1.BackupForGKEClient.ListRestoreChannelsPagedResponse;
import static com.google.cloud.gkebackup.v1.BackupForGKEClient.ListRestorePlanBindingsPagedResponse;
import static com.google.cloud.gkebackup.v1.BackupForGKEClient.ListRestorePlansPagedResponse;
import static com.google.cloud.gkebackup.v1.BackupForGKEClient.ListRestoresPagedResponse;
import static com.google.cloud.gkebackup.v1.BackupForGKEClient.ListVolumeBackupsPagedResponse;
import static com.google.cloud.gkebackup.v1.BackupForGKEClient.ListVolumeRestoresPagedResponse;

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
import com.google.cloud.gkebackup.v1.stub.BackupForGKEStubSettings;
import com.google.cloud.location.GetLocationRequest;
import com.google.cloud.location.ListLocationsRequest;
import com.google.cloud.location.ListLocationsResponse;
import com.google.cloud.location.Location;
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
 * Settings class to configure an instance of {@link BackupForGKEClient}.
 *
 * <p>The default instance has everything set to sensible defaults:
 *
 * <ul>
 *   <li>The default service address (gkebackup.googleapis.com) and default port (443) are used.
 *   <li>Credentials are acquired automatically through Application Default Credentials.
 *   <li>Retries are configured for idempotent methods but not for non-idempotent methods.
 * </ul>
 *
 * <p>The builder of this class is recursive, so contained classes are themselves builders. When
 * build() is called, the tree of builders is called to create the complete settings object.
 *
 * <p>For example, to set the <a
 * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.retrying.RetrySettings">RetrySettings</a>
 * of getBackupPlan:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * BackupForGKESettings.Builder backupForGKESettingsBuilder = BackupForGKESettings.newBuilder();
 * backupForGKESettingsBuilder
 *     .getBackupPlanSettings()
 *     .setRetrySettings(
 *         backupForGKESettingsBuilder
 *             .getBackupPlanSettings()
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
 * BackupForGKESettings backupForGKESettings = backupForGKESettingsBuilder.build();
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
 * createBackupPlan:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * BackupForGKESettings.Builder backupForGKESettingsBuilder = BackupForGKESettings.newBuilder();
 * TimedRetryAlgorithm timedRetryAlgorithm =
 *     OperationalTimedPollAlgorithm.create(
 *         RetrySettings.newBuilder()
 *             .setInitialRetryDelayDuration(Duration.ofMillis(500))
 *             .setRetryDelayMultiplier(1.5)
 *             .setMaxRetryDelayDuration(Duration.ofMillis(5000))
 *             .setTotalTimeoutDuration(Duration.ofHours(24))
 *             .build());
 * backupForGKESettingsBuilder
 *     .createClusterOperationSettings()
 *     .setPollingAlgorithm(timedRetryAlgorithm)
 *     .build();
 * }</pre>
 */
@NullMarked
@Generated("by gapic-generator-java")
public class BackupForGKESettings extends ClientSettings<BackupForGKESettings> {

  /** Returns the object with the settings used for calls to createBackupPlan. */
  public UnaryCallSettings<CreateBackupPlanRequest, Operation> createBackupPlanSettings() {
    return ((BackupForGKEStubSettings) getStubSettings()).createBackupPlanSettings();
  }

  /** Returns the object with the settings used for calls to createBackupPlan. */
  public OperationCallSettings<CreateBackupPlanRequest, BackupPlan, OperationMetadata>
      createBackupPlanOperationSettings() {
    return ((BackupForGKEStubSettings) getStubSettings()).createBackupPlanOperationSettings();
  }

  /** Returns the object with the settings used for calls to listBackupPlans. */
  public PagedCallSettings<
          ListBackupPlansRequest, ListBackupPlansResponse, ListBackupPlansPagedResponse>
      listBackupPlansSettings() {
    return ((BackupForGKEStubSettings) getStubSettings()).listBackupPlansSettings();
  }

  /** Returns the object with the settings used for calls to getBackupPlan. */
  public UnaryCallSettings<GetBackupPlanRequest, BackupPlan> getBackupPlanSettings() {
    return ((BackupForGKEStubSettings) getStubSettings()).getBackupPlanSettings();
  }

  /** Returns the object with the settings used for calls to updateBackupPlan. */
  public UnaryCallSettings<UpdateBackupPlanRequest, Operation> updateBackupPlanSettings() {
    return ((BackupForGKEStubSettings) getStubSettings()).updateBackupPlanSettings();
  }

  /** Returns the object with the settings used for calls to updateBackupPlan. */
  public OperationCallSettings<UpdateBackupPlanRequest, BackupPlan, OperationMetadata>
      updateBackupPlanOperationSettings() {
    return ((BackupForGKEStubSettings) getStubSettings()).updateBackupPlanOperationSettings();
  }

  /** Returns the object with the settings used for calls to deleteBackupPlan. */
  public UnaryCallSettings<DeleteBackupPlanRequest, Operation> deleteBackupPlanSettings() {
    return ((BackupForGKEStubSettings) getStubSettings()).deleteBackupPlanSettings();
  }

  /** Returns the object with the settings used for calls to deleteBackupPlan. */
  public OperationCallSettings<DeleteBackupPlanRequest, Empty, OperationMetadata>
      deleteBackupPlanOperationSettings() {
    return ((BackupForGKEStubSettings) getStubSettings()).deleteBackupPlanOperationSettings();
  }

  /** Returns the object with the settings used for calls to createBackupChannel. */
  public UnaryCallSettings<CreateBackupChannelRequest, Operation> createBackupChannelSettings() {
    return ((BackupForGKEStubSettings) getStubSettings()).createBackupChannelSettings();
  }

  /** Returns the object with the settings used for calls to createBackupChannel. */
  public OperationCallSettings<CreateBackupChannelRequest, BackupChannel, OperationMetadata>
      createBackupChannelOperationSettings() {
    return ((BackupForGKEStubSettings) getStubSettings()).createBackupChannelOperationSettings();
  }

  /** Returns the object with the settings used for calls to listBackupChannels. */
  public PagedCallSettings<
          ListBackupChannelsRequest, ListBackupChannelsResponse, ListBackupChannelsPagedResponse>
      listBackupChannelsSettings() {
    return ((BackupForGKEStubSettings) getStubSettings()).listBackupChannelsSettings();
  }

  /** Returns the object with the settings used for calls to getBackupChannel. */
  public UnaryCallSettings<GetBackupChannelRequest, BackupChannel> getBackupChannelSettings() {
    return ((BackupForGKEStubSettings) getStubSettings()).getBackupChannelSettings();
  }

  /** Returns the object with the settings used for calls to updateBackupChannel. */
  public UnaryCallSettings<UpdateBackupChannelRequest, Operation> updateBackupChannelSettings() {
    return ((BackupForGKEStubSettings) getStubSettings()).updateBackupChannelSettings();
  }

  /** Returns the object with the settings used for calls to updateBackupChannel. */
  public OperationCallSettings<UpdateBackupChannelRequest, BackupChannel, OperationMetadata>
      updateBackupChannelOperationSettings() {
    return ((BackupForGKEStubSettings) getStubSettings()).updateBackupChannelOperationSettings();
  }

  /** Returns the object with the settings used for calls to deleteBackupChannel. */
  public UnaryCallSettings<DeleteBackupChannelRequest, Operation> deleteBackupChannelSettings() {
    return ((BackupForGKEStubSettings) getStubSettings()).deleteBackupChannelSettings();
  }

  /** Returns the object with the settings used for calls to deleteBackupChannel. */
  public OperationCallSettings<DeleteBackupChannelRequest, Empty, OperationMetadata>
      deleteBackupChannelOperationSettings() {
    return ((BackupForGKEStubSettings) getStubSettings()).deleteBackupChannelOperationSettings();
  }

  /** Returns the object with the settings used for calls to listBackupPlanBindings. */
  public PagedCallSettings<
          ListBackupPlanBindingsRequest,
          ListBackupPlanBindingsResponse,
          ListBackupPlanBindingsPagedResponse>
      listBackupPlanBindingsSettings() {
    return ((BackupForGKEStubSettings) getStubSettings()).listBackupPlanBindingsSettings();
  }

  /** Returns the object with the settings used for calls to getBackupPlanBinding. */
  public UnaryCallSettings<GetBackupPlanBindingRequest, BackupPlanBinding>
      getBackupPlanBindingSettings() {
    return ((BackupForGKEStubSettings) getStubSettings()).getBackupPlanBindingSettings();
  }

  /** Returns the object with the settings used for calls to createBackup. */
  public UnaryCallSettings<CreateBackupRequest, Operation> createBackupSettings() {
    return ((BackupForGKEStubSettings) getStubSettings()).createBackupSettings();
  }

  /** Returns the object with the settings used for calls to createBackup. */
  public OperationCallSettings<CreateBackupRequest, Backup, OperationMetadata>
      createBackupOperationSettings() {
    return ((BackupForGKEStubSettings) getStubSettings()).createBackupOperationSettings();
  }

  /** Returns the object with the settings used for calls to listBackups. */
  public PagedCallSettings<ListBackupsRequest, ListBackupsResponse, ListBackupsPagedResponse>
      listBackupsSettings() {
    return ((BackupForGKEStubSettings) getStubSettings()).listBackupsSettings();
  }

  /** Returns the object with the settings used for calls to getBackup. */
  public UnaryCallSettings<GetBackupRequest, Backup> getBackupSettings() {
    return ((BackupForGKEStubSettings) getStubSettings()).getBackupSettings();
  }

  /** Returns the object with the settings used for calls to updateBackup. */
  public UnaryCallSettings<UpdateBackupRequest, Operation> updateBackupSettings() {
    return ((BackupForGKEStubSettings) getStubSettings()).updateBackupSettings();
  }

  /** Returns the object with the settings used for calls to updateBackup. */
  public OperationCallSettings<UpdateBackupRequest, Backup, OperationMetadata>
      updateBackupOperationSettings() {
    return ((BackupForGKEStubSettings) getStubSettings()).updateBackupOperationSettings();
  }

  /** Returns the object with the settings used for calls to deleteBackup. */
  public UnaryCallSettings<DeleteBackupRequest, Operation> deleteBackupSettings() {
    return ((BackupForGKEStubSettings) getStubSettings()).deleteBackupSettings();
  }

  /** Returns the object with the settings used for calls to deleteBackup. */
  public OperationCallSettings<DeleteBackupRequest, Empty, OperationMetadata>
      deleteBackupOperationSettings() {
    return ((BackupForGKEStubSettings) getStubSettings()).deleteBackupOperationSettings();
  }

  /** Returns the object with the settings used for calls to listVolumeBackups. */
  public PagedCallSettings<
          ListVolumeBackupsRequest, ListVolumeBackupsResponse, ListVolumeBackupsPagedResponse>
      listVolumeBackupsSettings() {
    return ((BackupForGKEStubSettings) getStubSettings()).listVolumeBackupsSettings();
  }

  /** Returns the object with the settings used for calls to getVolumeBackup. */
  public UnaryCallSettings<GetVolumeBackupRequest, VolumeBackup> getVolumeBackupSettings() {
    return ((BackupForGKEStubSettings) getStubSettings()).getVolumeBackupSettings();
  }

  /** Returns the object with the settings used for calls to createRestorePlan. */
  public UnaryCallSettings<CreateRestorePlanRequest, Operation> createRestorePlanSettings() {
    return ((BackupForGKEStubSettings) getStubSettings()).createRestorePlanSettings();
  }

  /** Returns the object with the settings used for calls to createRestorePlan. */
  public OperationCallSettings<CreateRestorePlanRequest, RestorePlan, OperationMetadata>
      createRestorePlanOperationSettings() {
    return ((BackupForGKEStubSettings) getStubSettings()).createRestorePlanOperationSettings();
  }

  /** Returns the object with the settings used for calls to listRestorePlans. */
  public PagedCallSettings<
          ListRestorePlansRequest, ListRestorePlansResponse, ListRestorePlansPagedResponse>
      listRestorePlansSettings() {
    return ((BackupForGKEStubSettings) getStubSettings()).listRestorePlansSettings();
  }

  /** Returns the object with the settings used for calls to getRestorePlan. */
  public UnaryCallSettings<GetRestorePlanRequest, RestorePlan> getRestorePlanSettings() {
    return ((BackupForGKEStubSettings) getStubSettings()).getRestorePlanSettings();
  }

  /** Returns the object with the settings used for calls to updateRestorePlan. */
  public UnaryCallSettings<UpdateRestorePlanRequest, Operation> updateRestorePlanSettings() {
    return ((BackupForGKEStubSettings) getStubSettings()).updateRestorePlanSettings();
  }

  /** Returns the object with the settings used for calls to updateRestorePlan. */
  public OperationCallSettings<UpdateRestorePlanRequest, RestorePlan, OperationMetadata>
      updateRestorePlanOperationSettings() {
    return ((BackupForGKEStubSettings) getStubSettings()).updateRestorePlanOperationSettings();
  }

  /** Returns the object with the settings used for calls to deleteRestorePlan. */
  public UnaryCallSettings<DeleteRestorePlanRequest, Operation> deleteRestorePlanSettings() {
    return ((BackupForGKEStubSettings) getStubSettings()).deleteRestorePlanSettings();
  }

  /** Returns the object with the settings used for calls to deleteRestorePlan. */
  public OperationCallSettings<DeleteRestorePlanRequest, Empty, OperationMetadata>
      deleteRestorePlanOperationSettings() {
    return ((BackupForGKEStubSettings) getStubSettings()).deleteRestorePlanOperationSettings();
  }

  /** Returns the object with the settings used for calls to createRestoreChannel. */
  public UnaryCallSettings<CreateRestoreChannelRequest, Operation> createRestoreChannelSettings() {
    return ((BackupForGKEStubSettings) getStubSettings()).createRestoreChannelSettings();
  }

  /** Returns the object with the settings used for calls to createRestoreChannel. */
  public OperationCallSettings<CreateRestoreChannelRequest, RestoreChannel, OperationMetadata>
      createRestoreChannelOperationSettings() {
    return ((BackupForGKEStubSettings) getStubSettings()).createRestoreChannelOperationSettings();
  }

  /** Returns the object with the settings used for calls to listRestoreChannels. */
  public PagedCallSettings<
          ListRestoreChannelsRequest, ListRestoreChannelsResponse, ListRestoreChannelsPagedResponse>
      listRestoreChannelsSettings() {
    return ((BackupForGKEStubSettings) getStubSettings()).listRestoreChannelsSettings();
  }

  /** Returns the object with the settings used for calls to getRestoreChannel. */
  public UnaryCallSettings<GetRestoreChannelRequest, RestoreChannel> getRestoreChannelSettings() {
    return ((BackupForGKEStubSettings) getStubSettings()).getRestoreChannelSettings();
  }

  /** Returns the object with the settings used for calls to updateRestoreChannel. */
  public UnaryCallSettings<UpdateRestoreChannelRequest, Operation> updateRestoreChannelSettings() {
    return ((BackupForGKEStubSettings) getStubSettings()).updateRestoreChannelSettings();
  }

  /** Returns the object with the settings used for calls to updateRestoreChannel. */
  public OperationCallSettings<UpdateRestoreChannelRequest, RestoreChannel, OperationMetadata>
      updateRestoreChannelOperationSettings() {
    return ((BackupForGKEStubSettings) getStubSettings()).updateRestoreChannelOperationSettings();
  }

  /** Returns the object with the settings used for calls to deleteRestoreChannel. */
  public UnaryCallSettings<DeleteRestoreChannelRequest, Operation> deleteRestoreChannelSettings() {
    return ((BackupForGKEStubSettings) getStubSettings()).deleteRestoreChannelSettings();
  }

  /** Returns the object with the settings used for calls to deleteRestoreChannel. */
  public OperationCallSettings<DeleteRestoreChannelRequest, Empty, OperationMetadata>
      deleteRestoreChannelOperationSettings() {
    return ((BackupForGKEStubSettings) getStubSettings()).deleteRestoreChannelOperationSettings();
  }

  /** Returns the object with the settings used for calls to listRestorePlanBindings. */
  public PagedCallSettings<
          ListRestorePlanBindingsRequest,
          ListRestorePlanBindingsResponse,
          ListRestorePlanBindingsPagedResponse>
      listRestorePlanBindingsSettings() {
    return ((BackupForGKEStubSettings) getStubSettings()).listRestorePlanBindingsSettings();
  }

  /** Returns the object with the settings used for calls to getRestorePlanBinding. */
  public UnaryCallSettings<GetRestorePlanBindingRequest, RestorePlanBinding>
      getRestorePlanBindingSettings() {
    return ((BackupForGKEStubSettings) getStubSettings()).getRestorePlanBindingSettings();
  }

  /** Returns the object with the settings used for calls to createRestore. */
  public UnaryCallSettings<CreateRestoreRequest, Operation> createRestoreSettings() {
    return ((BackupForGKEStubSettings) getStubSettings()).createRestoreSettings();
  }

  /** Returns the object with the settings used for calls to createRestore. */
  public OperationCallSettings<CreateRestoreRequest, Restore, OperationMetadata>
      createRestoreOperationSettings() {
    return ((BackupForGKEStubSettings) getStubSettings()).createRestoreOperationSettings();
  }

  /** Returns the object with the settings used for calls to listRestores. */
  public PagedCallSettings<ListRestoresRequest, ListRestoresResponse, ListRestoresPagedResponse>
      listRestoresSettings() {
    return ((BackupForGKEStubSettings) getStubSettings()).listRestoresSettings();
  }

  /** Returns the object with the settings used for calls to getRestore. */
  public UnaryCallSettings<GetRestoreRequest, Restore> getRestoreSettings() {
    return ((BackupForGKEStubSettings) getStubSettings()).getRestoreSettings();
  }

  /** Returns the object with the settings used for calls to updateRestore. */
  public UnaryCallSettings<UpdateRestoreRequest, Operation> updateRestoreSettings() {
    return ((BackupForGKEStubSettings) getStubSettings()).updateRestoreSettings();
  }

  /** Returns the object with the settings used for calls to updateRestore. */
  public OperationCallSettings<UpdateRestoreRequest, Restore, OperationMetadata>
      updateRestoreOperationSettings() {
    return ((BackupForGKEStubSettings) getStubSettings()).updateRestoreOperationSettings();
  }

  /** Returns the object with the settings used for calls to deleteRestore. */
  public UnaryCallSettings<DeleteRestoreRequest, Operation> deleteRestoreSettings() {
    return ((BackupForGKEStubSettings) getStubSettings()).deleteRestoreSettings();
  }

  /** Returns the object with the settings used for calls to deleteRestore. */
  public OperationCallSettings<DeleteRestoreRequest, Empty, OperationMetadata>
      deleteRestoreOperationSettings() {
    return ((BackupForGKEStubSettings) getStubSettings()).deleteRestoreOperationSettings();
  }

  /** Returns the object with the settings used for calls to listVolumeRestores. */
  public PagedCallSettings<
          ListVolumeRestoresRequest, ListVolumeRestoresResponse, ListVolumeRestoresPagedResponse>
      listVolumeRestoresSettings() {
    return ((BackupForGKEStubSettings) getStubSettings()).listVolumeRestoresSettings();
  }

  /** Returns the object with the settings used for calls to getVolumeRestore. */
  public UnaryCallSettings<GetVolumeRestoreRequest, VolumeRestore> getVolumeRestoreSettings() {
    return ((BackupForGKEStubSettings) getStubSettings()).getVolumeRestoreSettings();
  }

  /** Returns the object with the settings used for calls to getBackupIndexDownloadUrl. */
  public UnaryCallSettings<GetBackupIndexDownloadUrlRequest, GetBackupIndexDownloadUrlResponse>
      getBackupIndexDownloadUrlSettings() {
    return ((BackupForGKEStubSettings) getStubSettings()).getBackupIndexDownloadUrlSettings();
  }

  /** Returns the object with the settings used for calls to listLocations. */
  public PagedCallSettings<ListLocationsRequest, ListLocationsResponse, ListLocationsPagedResponse>
      listLocationsSettings() {
    return ((BackupForGKEStubSettings) getStubSettings()).listLocationsSettings();
  }

  /** Returns the object with the settings used for calls to getLocation. */
  public UnaryCallSettings<GetLocationRequest, Location> getLocationSettings() {
    return ((BackupForGKEStubSettings) getStubSettings()).getLocationSettings();
  }

  /** Returns the object with the settings used for calls to setIamPolicy. */
  public UnaryCallSettings<SetIamPolicyRequest, Policy> setIamPolicySettings() {
    return ((BackupForGKEStubSettings) getStubSettings()).setIamPolicySettings();
  }

  /** Returns the object with the settings used for calls to getIamPolicy. */
  public UnaryCallSettings<GetIamPolicyRequest, Policy> getIamPolicySettings() {
    return ((BackupForGKEStubSettings) getStubSettings()).getIamPolicySettings();
  }

  /** Returns the object with the settings used for calls to testIamPermissions. */
  public UnaryCallSettings<TestIamPermissionsRequest, TestIamPermissionsResponse>
      testIamPermissionsSettings() {
    return ((BackupForGKEStubSettings) getStubSettings()).testIamPermissionsSettings();
  }

  public static final BackupForGKESettings create(BackupForGKEStubSettings stub)
      throws IOException {
    return new BackupForGKESettings.Builder(stub.toBuilder()).build();
  }

  /** Returns a builder for the default ExecutorProvider for this service. */
  public static InstantiatingExecutorProvider.Builder defaultExecutorProviderBuilder() {
    return BackupForGKEStubSettings.defaultExecutorProviderBuilder();
  }

  /** Returns the default service endpoint. */
  public static String getDefaultEndpoint() {
    return BackupForGKEStubSettings.getDefaultEndpoint();
  }

  /** Returns the default service scopes. */
  public static List<String> getDefaultServiceScopes() {
    return BackupForGKEStubSettings.getDefaultServiceScopes();
  }

  /** Returns a builder for the default credentials for this service. */
  public static GoogleCredentialsProvider.Builder defaultCredentialsProviderBuilder() {
    return BackupForGKEStubSettings.defaultCredentialsProviderBuilder();
  }

  /** Returns a builder for the default gRPC ChannelProvider for this service. */
  public static InstantiatingGrpcChannelProvider.Builder defaultGrpcTransportProviderBuilder() {
    return BackupForGKEStubSettings.defaultGrpcTransportProviderBuilder();
  }

  /** Returns a builder for the default REST ChannelProvider for this service. */
  @BetaApi
  public static InstantiatingHttpJsonChannelProvider.Builder
      defaultHttpJsonTransportProviderBuilder() {
    return BackupForGKEStubSettings.defaultHttpJsonTransportProviderBuilder();
  }

  public static TransportChannelProvider defaultTransportChannelProvider() {
    return BackupForGKEStubSettings.defaultTransportChannelProvider();
  }

  public static ApiClientHeaderProvider.Builder defaultApiClientHeaderProviderBuilder() {
    return BackupForGKEStubSettings.defaultApiClientHeaderProviderBuilder();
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

  protected BackupForGKESettings(Builder settingsBuilder) throws IOException {
    super(settingsBuilder);
  }

  /** Builder for BackupForGKESettings. */
  public static class Builder extends ClientSettings.Builder<BackupForGKESettings, Builder> {

    protected Builder() throws IOException {
      this(((ClientContext) null));
    }

    protected Builder(@Nullable ClientContext clientContext) {
      super(BackupForGKEStubSettings.newBuilder(clientContext));
    }

    protected Builder(BackupForGKESettings settings) {
      super(settings.getStubSettings().toBuilder());
    }

    protected Builder(BackupForGKEStubSettings.Builder stubSettings) {
      super(stubSettings);
    }

    private static Builder createDefault() {
      return new Builder(BackupForGKEStubSettings.newBuilder());
    }

    private static Builder createHttpJsonDefault() {
      return new Builder(BackupForGKEStubSettings.newHttpJsonBuilder());
    }

    public BackupForGKEStubSettings.Builder getStubSettingsBuilder() {
      return ((BackupForGKEStubSettings.Builder) getStubSettings());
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

    /** Returns the builder for the settings used for calls to createBackupPlan. */
    public UnaryCallSettings.Builder<CreateBackupPlanRequest, Operation>
        createBackupPlanSettings() {
      return getStubSettingsBuilder().createBackupPlanSettings();
    }

    /** Returns the builder for the settings used for calls to createBackupPlan. */
    public OperationCallSettings.Builder<CreateBackupPlanRequest, BackupPlan, OperationMetadata>
        createBackupPlanOperationSettings() {
      return getStubSettingsBuilder().createBackupPlanOperationSettings();
    }

    /** Returns the builder for the settings used for calls to listBackupPlans. */
    public PagedCallSettings.Builder<
            ListBackupPlansRequest, ListBackupPlansResponse, ListBackupPlansPagedResponse>
        listBackupPlansSettings() {
      return getStubSettingsBuilder().listBackupPlansSettings();
    }

    /** Returns the builder for the settings used for calls to getBackupPlan. */
    public UnaryCallSettings.Builder<GetBackupPlanRequest, BackupPlan> getBackupPlanSettings() {
      return getStubSettingsBuilder().getBackupPlanSettings();
    }

    /** Returns the builder for the settings used for calls to updateBackupPlan. */
    public UnaryCallSettings.Builder<UpdateBackupPlanRequest, Operation>
        updateBackupPlanSettings() {
      return getStubSettingsBuilder().updateBackupPlanSettings();
    }

    /** Returns the builder for the settings used for calls to updateBackupPlan. */
    public OperationCallSettings.Builder<UpdateBackupPlanRequest, BackupPlan, OperationMetadata>
        updateBackupPlanOperationSettings() {
      return getStubSettingsBuilder().updateBackupPlanOperationSettings();
    }

    /** Returns the builder for the settings used for calls to deleteBackupPlan. */
    public UnaryCallSettings.Builder<DeleteBackupPlanRequest, Operation>
        deleteBackupPlanSettings() {
      return getStubSettingsBuilder().deleteBackupPlanSettings();
    }

    /** Returns the builder for the settings used for calls to deleteBackupPlan. */
    public OperationCallSettings.Builder<DeleteBackupPlanRequest, Empty, OperationMetadata>
        deleteBackupPlanOperationSettings() {
      return getStubSettingsBuilder().deleteBackupPlanOperationSettings();
    }

    /** Returns the builder for the settings used for calls to createBackupChannel. */
    public UnaryCallSettings.Builder<CreateBackupChannelRequest, Operation>
        createBackupChannelSettings() {
      return getStubSettingsBuilder().createBackupChannelSettings();
    }

    /** Returns the builder for the settings used for calls to createBackupChannel. */
    public OperationCallSettings.Builder<
            CreateBackupChannelRequest, BackupChannel, OperationMetadata>
        createBackupChannelOperationSettings() {
      return getStubSettingsBuilder().createBackupChannelOperationSettings();
    }

    /** Returns the builder for the settings used for calls to listBackupChannels. */
    public PagedCallSettings.Builder<
            ListBackupChannelsRequest, ListBackupChannelsResponse, ListBackupChannelsPagedResponse>
        listBackupChannelsSettings() {
      return getStubSettingsBuilder().listBackupChannelsSettings();
    }

    /** Returns the builder for the settings used for calls to getBackupChannel. */
    public UnaryCallSettings.Builder<GetBackupChannelRequest, BackupChannel>
        getBackupChannelSettings() {
      return getStubSettingsBuilder().getBackupChannelSettings();
    }

    /** Returns the builder for the settings used for calls to updateBackupChannel. */
    public UnaryCallSettings.Builder<UpdateBackupChannelRequest, Operation>
        updateBackupChannelSettings() {
      return getStubSettingsBuilder().updateBackupChannelSettings();
    }

    /** Returns the builder for the settings used for calls to updateBackupChannel. */
    public OperationCallSettings.Builder<
            UpdateBackupChannelRequest, BackupChannel, OperationMetadata>
        updateBackupChannelOperationSettings() {
      return getStubSettingsBuilder().updateBackupChannelOperationSettings();
    }

    /** Returns the builder for the settings used for calls to deleteBackupChannel. */
    public UnaryCallSettings.Builder<DeleteBackupChannelRequest, Operation>
        deleteBackupChannelSettings() {
      return getStubSettingsBuilder().deleteBackupChannelSettings();
    }

    /** Returns the builder for the settings used for calls to deleteBackupChannel. */
    public OperationCallSettings.Builder<DeleteBackupChannelRequest, Empty, OperationMetadata>
        deleteBackupChannelOperationSettings() {
      return getStubSettingsBuilder().deleteBackupChannelOperationSettings();
    }

    /** Returns the builder for the settings used for calls to listBackupPlanBindings. */
    public PagedCallSettings.Builder<
            ListBackupPlanBindingsRequest,
            ListBackupPlanBindingsResponse,
            ListBackupPlanBindingsPagedResponse>
        listBackupPlanBindingsSettings() {
      return getStubSettingsBuilder().listBackupPlanBindingsSettings();
    }

    /** Returns the builder for the settings used for calls to getBackupPlanBinding. */
    public UnaryCallSettings.Builder<GetBackupPlanBindingRequest, BackupPlanBinding>
        getBackupPlanBindingSettings() {
      return getStubSettingsBuilder().getBackupPlanBindingSettings();
    }

    /** Returns the builder for the settings used for calls to createBackup. */
    public UnaryCallSettings.Builder<CreateBackupRequest, Operation> createBackupSettings() {
      return getStubSettingsBuilder().createBackupSettings();
    }

    /** Returns the builder for the settings used for calls to createBackup. */
    public OperationCallSettings.Builder<CreateBackupRequest, Backup, OperationMetadata>
        createBackupOperationSettings() {
      return getStubSettingsBuilder().createBackupOperationSettings();
    }

    /** Returns the builder for the settings used for calls to listBackups. */
    public PagedCallSettings.Builder<
            ListBackupsRequest, ListBackupsResponse, ListBackupsPagedResponse>
        listBackupsSettings() {
      return getStubSettingsBuilder().listBackupsSettings();
    }

    /** Returns the builder for the settings used for calls to getBackup. */
    public UnaryCallSettings.Builder<GetBackupRequest, Backup> getBackupSettings() {
      return getStubSettingsBuilder().getBackupSettings();
    }

    /** Returns the builder for the settings used for calls to updateBackup. */
    public UnaryCallSettings.Builder<UpdateBackupRequest, Operation> updateBackupSettings() {
      return getStubSettingsBuilder().updateBackupSettings();
    }

    /** Returns the builder for the settings used for calls to updateBackup. */
    public OperationCallSettings.Builder<UpdateBackupRequest, Backup, OperationMetadata>
        updateBackupOperationSettings() {
      return getStubSettingsBuilder().updateBackupOperationSettings();
    }

    /** Returns the builder for the settings used for calls to deleteBackup. */
    public UnaryCallSettings.Builder<DeleteBackupRequest, Operation> deleteBackupSettings() {
      return getStubSettingsBuilder().deleteBackupSettings();
    }

    /** Returns the builder for the settings used for calls to deleteBackup. */
    public OperationCallSettings.Builder<DeleteBackupRequest, Empty, OperationMetadata>
        deleteBackupOperationSettings() {
      return getStubSettingsBuilder().deleteBackupOperationSettings();
    }

    /** Returns the builder for the settings used for calls to listVolumeBackups. */
    public PagedCallSettings.Builder<
            ListVolumeBackupsRequest, ListVolumeBackupsResponse, ListVolumeBackupsPagedResponse>
        listVolumeBackupsSettings() {
      return getStubSettingsBuilder().listVolumeBackupsSettings();
    }

    /** Returns the builder for the settings used for calls to getVolumeBackup. */
    public UnaryCallSettings.Builder<GetVolumeBackupRequest, VolumeBackup>
        getVolumeBackupSettings() {
      return getStubSettingsBuilder().getVolumeBackupSettings();
    }

    /** Returns the builder for the settings used for calls to createRestorePlan. */
    public UnaryCallSettings.Builder<CreateRestorePlanRequest, Operation>
        createRestorePlanSettings() {
      return getStubSettingsBuilder().createRestorePlanSettings();
    }

    /** Returns the builder for the settings used for calls to createRestorePlan. */
    public OperationCallSettings.Builder<CreateRestorePlanRequest, RestorePlan, OperationMetadata>
        createRestorePlanOperationSettings() {
      return getStubSettingsBuilder().createRestorePlanOperationSettings();
    }

    /** Returns the builder for the settings used for calls to listRestorePlans. */
    public PagedCallSettings.Builder<
            ListRestorePlansRequest, ListRestorePlansResponse, ListRestorePlansPagedResponse>
        listRestorePlansSettings() {
      return getStubSettingsBuilder().listRestorePlansSettings();
    }

    /** Returns the builder for the settings used for calls to getRestorePlan. */
    public UnaryCallSettings.Builder<GetRestorePlanRequest, RestorePlan> getRestorePlanSettings() {
      return getStubSettingsBuilder().getRestorePlanSettings();
    }

    /** Returns the builder for the settings used for calls to updateRestorePlan. */
    public UnaryCallSettings.Builder<UpdateRestorePlanRequest, Operation>
        updateRestorePlanSettings() {
      return getStubSettingsBuilder().updateRestorePlanSettings();
    }

    /** Returns the builder for the settings used for calls to updateRestorePlan. */
    public OperationCallSettings.Builder<UpdateRestorePlanRequest, RestorePlan, OperationMetadata>
        updateRestorePlanOperationSettings() {
      return getStubSettingsBuilder().updateRestorePlanOperationSettings();
    }

    /** Returns the builder for the settings used for calls to deleteRestorePlan. */
    public UnaryCallSettings.Builder<DeleteRestorePlanRequest, Operation>
        deleteRestorePlanSettings() {
      return getStubSettingsBuilder().deleteRestorePlanSettings();
    }

    /** Returns the builder for the settings used for calls to deleteRestorePlan. */
    public OperationCallSettings.Builder<DeleteRestorePlanRequest, Empty, OperationMetadata>
        deleteRestorePlanOperationSettings() {
      return getStubSettingsBuilder().deleteRestorePlanOperationSettings();
    }

    /** Returns the builder for the settings used for calls to createRestoreChannel. */
    public UnaryCallSettings.Builder<CreateRestoreChannelRequest, Operation>
        createRestoreChannelSettings() {
      return getStubSettingsBuilder().createRestoreChannelSettings();
    }

    /** Returns the builder for the settings used for calls to createRestoreChannel. */
    public OperationCallSettings.Builder<
            CreateRestoreChannelRequest, RestoreChannel, OperationMetadata>
        createRestoreChannelOperationSettings() {
      return getStubSettingsBuilder().createRestoreChannelOperationSettings();
    }

    /** Returns the builder for the settings used for calls to listRestoreChannels. */
    public PagedCallSettings.Builder<
            ListRestoreChannelsRequest,
            ListRestoreChannelsResponse,
            ListRestoreChannelsPagedResponse>
        listRestoreChannelsSettings() {
      return getStubSettingsBuilder().listRestoreChannelsSettings();
    }

    /** Returns the builder for the settings used for calls to getRestoreChannel. */
    public UnaryCallSettings.Builder<GetRestoreChannelRequest, RestoreChannel>
        getRestoreChannelSettings() {
      return getStubSettingsBuilder().getRestoreChannelSettings();
    }

    /** Returns the builder for the settings used for calls to updateRestoreChannel. */
    public UnaryCallSettings.Builder<UpdateRestoreChannelRequest, Operation>
        updateRestoreChannelSettings() {
      return getStubSettingsBuilder().updateRestoreChannelSettings();
    }

    /** Returns the builder for the settings used for calls to updateRestoreChannel. */
    public OperationCallSettings.Builder<
            UpdateRestoreChannelRequest, RestoreChannel, OperationMetadata>
        updateRestoreChannelOperationSettings() {
      return getStubSettingsBuilder().updateRestoreChannelOperationSettings();
    }

    /** Returns the builder for the settings used for calls to deleteRestoreChannel. */
    public UnaryCallSettings.Builder<DeleteRestoreChannelRequest, Operation>
        deleteRestoreChannelSettings() {
      return getStubSettingsBuilder().deleteRestoreChannelSettings();
    }

    /** Returns the builder for the settings used for calls to deleteRestoreChannel. */
    public OperationCallSettings.Builder<DeleteRestoreChannelRequest, Empty, OperationMetadata>
        deleteRestoreChannelOperationSettings() {
      return getStubSettingsBuilder().deleteRestoreChannelOperationSettings();
    }

    /** Returns the builder for the settings used for calls to listRestorePlanBindings. */
    public PagedCallSettings.Builder<
            ListRestorePlanBindingsRequest,
            ListRestorePlanBindingsResponse,
            ListRestorePlanBindingsPagedResponse>
        listRestorePlanBindingsSettings() {
      return getStubSettingsBuilder().listRestorePlanBindingsSettings();
    }

    /** Returns the builder for the settings used for calls to getRestorePlanBinding. */
    public UnaryCallSettings.Builder<GetRestorePlanBindingRequest, RestorePlanBinding>
        getRestorePlanBindingSettings() {
      return getStubSettingsBuilder().getRestorePlanBindingSettings();
    }

    /** Returns the builder for the settings used for calls to createRestore. */
    public UnaryCallSettings.Builder<CreateRestoreRequest, Operation> createRestoreSettings() {
      return getStubSettingsBuilder().createRestoreSettings();
    }

    /** Returns the builder for the settings used for calls to createRestore. */
    public OperationCallSettings.Builder<CreateRestoreRequest, Restore, OperationMetadata>
        createRestoreOperationSettings() {
      return getStubSettingsBuilder().createRestoreOperationSettings();
    }

    /** Returns the builder for the settings used for calls to listRestores. */
    public PagedCallSettings.Builder<
            ListRestoresRequest, ListRestoresResponse, ListRestoresPagedResponse>
        listRestoresSettings() {
      return getStubSettingsBuilder().listRestoresSettings();
    }

    /** Returns the builder for the settings used for calls to getRestore. */
    public UnaryCallSettings.Builder<GetRestoreRequest, Restore> getRestoreSettings() {
      return getStubSettingsBuilder().getRestoreSettings();
    }

    /** Returns the builder for the settings used for calls to updateRestore. */
    public UnaryCallSettings.Builder<UpdateRestoreRequest, Operation> updateRestoreSettings() {
      return getStubSettingsBuilder().updateRestoreSettings();
    }

    /** Returns the builder for the settings used for calls to updateRestore. */
    public OperationCallSettings.Builder<UpdateRestoreRequest, Restore, OperationMetadata>
        updateRestoreOperationSettings() {
      return getStubSettingsBuilder().updateRestoreOperationSettings();
    }

    /** Returns the builder for the settings used for calls to deleteRestore. */
    public UnaryCallSettings.Builder<DeleteRestoreRequest, Operation> deleteRestoreSettings() {
      return getStubSettingsBuilder().deleteRestoreSettings();
    }

    /** Returns the builder for the settings used for calls to deleteRestore. */
    public OperationCallSettings.Builder<DeleteRestoreRequest, Empty, OperationMetadata>
        deleteRestoreOperationSettings() {
      return getStubSettingsBuilder().deleteRestoreOperationSettings();
    }

    /** Returns the builder for the settings used for calls to listVolumeRestores. */
    public PagedCallSettings.Builder<
            ListVolumeRestoresRequest, ListVolumeRestoresResponse, ListVolumeRestoresPagedResponse>
        listVolumeRestoresSettings() {
      return getStubSettingsBuilder().listVolumeRestoresSettings();
    }

    /** Returns the builder for the settings used for calls to getVolumeRestore. */
    public UnaryCallSettings.Builder<GetVolumeRestoreRequest, VolumeRestore>
        getVolumeRestoreSettings() {
      return getStubSettingsBuilder().getVolumeRestoreSettings();
    }

    /** Returns the builder for the settings used for calls to getBackupIndexDownloadUrl. */
    public UnaryCallSettings.Builder<
            GetBackupIndexDownloadUrlRequest, GetBackupIndexDownloadUrlResponse>
        getBackupIndexDownloadUrlSettings() {
      return getStubSettingsBuilder().getBackupIndexDownloadUrlSettings();
    }

    /** Returns the builder for the settings used for calls to listLocations. */
    public PagedCallSettings.Builder<
            ListLocationsRequest, ListLocationsResponse, ListLocationsPagedResponse>
        listLocationsSettings() {
      return getStubSettingsBuilder().listLocationsSettings();
    }

    /** Returns the builder for the settings used for calls to getLocation. */
    public UnaryCallSettings.Builder<GetLocationRequest, Location> getLocationSettings() {
      return getStubSettingsBuilder().getLocationSettings();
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
    public BackupForGKESettings build() throws IOException {
      return new BackupForGKESettings(this);
    }
  }
}

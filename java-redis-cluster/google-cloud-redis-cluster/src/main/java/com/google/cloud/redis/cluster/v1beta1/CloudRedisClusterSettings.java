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

package com.google.cloud.redis.cluster.v1beta1;

import static com.google.cloud.redis.cluster.v1beta1.CloudRedisClusterClient.ListAclPoliciesPagedResponse;
import static com.google.cloud.redis.cluster.v1beta1.CloudRedisClusterClient.ListAclPolicyRevisionsPagedResponse;
import static com.google.cloud.redis.cluster.v1beta1.CloudRedisClusterClient.ListAuthTokensPagedResponse;
import static com.google.cloud.redis.cluster.v1beta1.CloudRedisClusterClient.ListBackupCollectionsPagedResponse;
import static com.google.cloud.redis.cluster.v1beta1.CloudRedisClusterClient.ListBackupsPagedResponse;
import static com.google.cloud.redis.cluster.v1beta1.CloudRedisClusterClient.ListClustersPagedResponse;
import static com.google.cloud.redis.cluster.v1beta1.CloudRedisClusterClient.ListLocationsPagedResponse;
import static com.google.cloud.redis.cluster.v1beta1.CloudRedisClusterClient.ListTokenAuthUsersPagedResponse;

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
import com.google.cloud.location.GetLocationRequest;
import com.google.cloud.location.ListLocationsRequest;
import com.google.cloud.location.ListLocationsResponse;
import com.google.cloud.location.Location;
import com.google.cloud.redis.cluster.v1beta1.stub.CloudRedisClusterStubSettings;
import com.google.longrunning.Operation;
import com.google.protobuf.Any;
import com.google.protobuf.Empty;
import java.io.IOException;
import java.util.List;
import javax.annotation.Generated;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

// AUTO-GENERATED DOCUMENTATION AND CLASS.
/**
 * Settings class to configure an instance of {@link CloudRedisClusterClient}.
 *
 * <p>The default instance has everything set to sensible defaults:
 *
 * <ul>
 *   <li>The default service address (redis.googleapis.com) and default port (443) are used.
 *   <li>Credentials are acquired automatically through Application Default Credentials.
 *   <li>Retries are configured for idempotent methods but not for non-idempotent methods.
 * </ul>
 *
 * <p>The builder of this class is recursive, so contained classes are themselves builders. When
 * build() is called, the tree of builders is called to create the complete settings object.
 *
 * <p>For example, to set the <a
 * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.retrying.RetrySettings">RetrySettings</a>
 * of getCluster:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * CloudRedisClusterSettings.Builder cloudRedisClusterSettingsBuilder =
 *     CloudRedisClusterSettings.newBuilder();
 * cloudRedisClusterSettingsBuilder
 *     .getClusterSettings()
 *     .setRetrySettings(
 *         cloudRedisClusterSettingsBuilder
 *             .getClusterSettings()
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
 * CloudRedisClusterSettings cloudRedisClusterSettings = cloudRedisClusterSettingsBuilder.build();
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
 * updateCluster:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * CloudRedisClusterSettings.Builder cloudRedisClusterSettingsBuilder =
 *     CloudRedisClusterSettings.newBuilder();
 * TimedRetryAlgorithm timedRetryAlgorithm =
 *     OperationalTimedPollAlgorithm.create(
 *         RetrySettings.newBuilder()
 *             .setInitialRetryDelayDuration(Duration.ofMillis(500))
 *             .setRetryDelayMultiplier(1.5)
 *             .setMaxRetryDelayDuration(Duration.ofMillis(5000))
 *             .setTotalTimeoutDuration(Duration.ofHours(24))
 *             .build());
 * cloudRedisClusterSettingsBuilder
 *     .createClusterOperationSettings()
 *     .setPollingAlgorithm(timedRetryAlgorithm)
 *     .build();
 * }</pre>
 */
@NullMarked
@BetaApi
@Generated("by gapic-generator-java")
public class CloudRedisClusterSettings extends ClientSettings<CloudRedisClusterSettings> {

  /** Returns the object with the settings used for calls to listClusters. */
  public PagedCallSettings<ListClustersRequest, ListClustersResponse, ListClustersPagedResponse>
      listClustersSettings() {
    return ((CloudRedisClusterStubSettings) getStubSettings()).listClustersSettings();
  }

  /** Returns the object with the settings used for calls to listAclPolicies. */
  public PagedCallSettings<
          ListAclPoliciesRequest, ListAclPoliciesResponse, ListAclPoliciesPagedResponse>
      listAclPoliciesSettings() {
    return ((CloudRedisClusterStubSettings) getStubSettings()).listAclPoliciesSettings();
  }

  /** Returns the object with the settings used for calls to getCluster. */
  public UnaryCallSettings<GetClusterRequest, Cluster> getClusterSettings() {
    return ((CloudRedisClusterStubSettings) getStubSettings()).getClusterSettings();
  }

  /** Returns the object with the settings used for calls to getAclPolicy. */
  public UnaryCallSettings<GetAclPolicyRequest, AclPolicy> getAclPolicySettings() {
    return ((CloudRedisClusterStubSettings) getStubSettings()).getAclPolicySettings();
  }

  /** Returns the object with the settings used for calls to updateCluster. */
  public UnaryCallSettings<UpdateClusterRequest, Operation> updateClusterSettings() {
    return ((CloudRedisClusterStubSettings) getStubSettings()).updateClusterSettings();
  }

  /** Returns the object with the settings used for calls to updateCluster. */
  public OperationCallSettings<UpdateClusterRequest, Cluster, Any>
      updateClusterOperationSettings() {
    return ((CloudRedisClusterStubSettings) getStubSettings()).updateClusterOperationSettings();
  }

  /** Returns the object with the settings used for calls to updateAclPolicy. */
  public UnaryCallSettings<UpdateAclPolicyRequest, Operation> updateAclPolicySettings() {
    return ((CloudRedisClusterStubSettings) getStubSettings()).updateAclPolicySettings();
  }

  /** Returns the object with the settings used for calls to updateAclPolicy. */
  public OperationCallSettings<UpdateAclPolicyRequest, AclPolicy, OperationMetadata>
      updateAclPolicyOperationSettings() {
    return ((CloudRedisClusterStubSettings) getStubSettings()).updateAclPolicyOperationSettings();
  }

  /** Returns the object with the settings used for calls to deleteCluster. */
  public UnaryCallSettings<DeleteClusterRequest, Operation> deleteClusterSettings() {
    return ((CloudRedisClusterStubSettings) getStubSettings()).deleteClusterSettings();
  }

  /** Returns the object with the settings used for calls to deleteCluster. */
  public OperationCallSettings<DeleteClusterRequest, Empty, Any> deleteClusterOperationSettings() {
    return ((CloudRedisClusterStubSettings) getStubSettings()).deleteClusterOperationSettings();
  }

  /** Returns the object with the settings used for calls to deleteAclPolicy. */
  public UnaryCallSettings<DeleteAclPolicyRequest, Operation> deleteAclPolicySettings() {
    return ((CloudRedisClusterStubSettings) getStubSettings()).deleteAclPolicySettings();
  }

  /** Returns the object with the settings used for calls to deleteAclPolicy. */
  public OperationCallSettings<DeleteAclPolicyRequest, Empty, OperationMetadata>
      deleteAclPolicyOperationSettings() {
    return ((CloudRedisClusterStubSettings) getStubSettings()).deleteAclPolicyOperationSettings();
  }

  /** Returns the object with the settings used for calls to getAclPolicyRevision. */
  public UnaryCallSettings<GetAclPolicyRevisionRequest, AclPolicyRevision>
      getAclPolicyRevisionSettings() {
    return ((CloudRedisClusterStubSettings) getStubSettings()).getAclPolicyRevisionSettings();
  }

  /** Returns the object with the settings used for calls to listAclPolicyRevisions. */
  public PagedCallSettings<
          ListAclPolicyRevisionsRequest,
          ListAclPolicyRevisionsResponse,
          ListAclPolicyRevisionsPagedResponse>
      listAclPolicyRevisionsSettings() {
    return ((CloudRedisClusterStubSettings) getStubSettings()).listAclPolicyRevisionsSettings();
  }

  /** Returns the object with the settings used for calls to createCluster. */
  public UnaryCallSettings<CreateClusterRequest, Operation> createClusterSettings() {
    return ((CloudRedisClusterStubSettings) getStubSettings()).createClusterSettings();
  }

  /** Returns the object with the settings used for calls to createCluster. */
  public OperationCallSettings<CreateClusterRequest, Cluster, Any>
      createClusterOperationSettings() {
    return ((CloudRedisClusterStubSettings) getStubSettings()).createClusterOperationSettings();
  }

  /** Returns the object with the settings used for calls to createAclPolicy. */
  public UnaryCallSettings<CreateAclPolicyRequest, AclPolicy> createAclPolicySettings() {
    return ((CloudRedisClusterStubSettings) getStubSettings()).createAclPolicySettings();
  }

  /** Returns the object with the settings used for calls to getClusterCertificateAuthority. */
  public UnaryCallSettings<GetClusterCertificateAuthorityRequest, CertificateAuthority>
      getClusterCertificateAuthoritySettings() {
    return ((CloudRedisClusterStubSettings) getStubSettings())
        .getClusterCertificateAuthoritySettings();
  }

  /**
   * Returns the object with the settings used for calls to getSharedRegionalCertificateAuthority.
   */
  public UnaryCallSettings<
          GetSharedRegionalCertificateAuthorityRequest, SharedRegionalCertificateAuthority>
      getSharedRegionalCertificateAuthoritySettings() {
    return ((CloudRedisClusterStubSettings) getStubSettings())
        .getSharedRegionalCertificateAuthoritySettings();
  }

  /** Returns the object with the settings used for calls to rescheduleClusterMaintenance. */
  public UnaryCallSettings<RescheduleClusterMaintenanceRequest, Operation>
      rescheduleClusterMaintenanceSettings() {
    return ((CloudRedisClusterStubSettings) getStubSettings())
        .rescheduleClusterMaintenanceSettings();
  }

  /** Returns the object with the settings used for calls to rescheduleClusterMaintenance. */
  public OperationCallSettings<RescheduleClusterMaintenanceRequest, Cluster, Any>
      rescheduleClusterMaintenanceOperationSettings() {
    return ((CloudRedisClusterStubSettings) getStubSettings())
        .rescheduleClusterMaintenanceOperationSettings();
  }

  /** Returns the object with the settings used for calls to listBackupCollections. */
  public PagedCallSettings<
          ListBackupCollectionsRequest,
          ListBackupCollectionsResponse,
          ListBackupCollectionsPagedResponse>
      listBackupCollectionsSettings() {
    return ((CloudRedisClusterStubSettings) getStubSettings()).listBackupCollectionsSettings();
  }

  /** Returns the object with the settings used for calls to getBackupCollection. */
  public UnaryCallSettings<GetBackupCollectionRequest, BackupCollection>
      getBackupCollectionSettings() {
    return ((CloudRedisClusterStubSettings) getStubSettings()).getBackupCollectionSettings();
  }

  /** Returns the object with the settings used for calls to listBackups. */
  public PagedCallSettings<ListBackupsRequest, ListBackupsResponse, ListBackupsPagedResponse>
      listBackupsSettings() {
    return ((CloudRedisClusterStubSettings) getStubSettings()).listBackupsSettings();
  }

  /** Returns the object with the settings used for calls to getBackup. */
  public UnaryCallSettings<GetBackupRequest, Backup> getBackupSettings() {
    return ((CloudRedisClusterStubSettings) getStubSettings()).getBackupSettings();
  }

  /** Returns the object with the settings used for calls to deleteBackup. */
  public UnaryCallSettings<DeleteBackupRequest, Operation> deleteBackupSettings() {
    return ((CloudRedisClusterStubSettings) getStubSettings()).deleteBackupSettings();
  }

  /** Returns the object with the settings used for calls to deleteBackup. */
  public OperationCallSettings<DeleteBackupRequest, Empty, Any> deleteBackupOperationSettings() {
    return ((CloudRedisClusterStubSettings) getStubSettings()).deleteBackupOperationSettings();
  }

  /** Returns the object with the settings used for calls to exportBackup. */
  public UnaryCallSettings<ExportBackupRequest, Operation> exportBackupSettings() {
    return ((CloudRedisClusterStubSettings) getStubSettings()).exportBackupSettings();
  }

  /** Returns the object with the settings used for calls to exportBackup. */
  public OperationCallSettings<ExportBackupRequest, Backup, Any> exportBackupOperationSettings() {
    return ((CloudRedisClusterStubSettings) getStubSettings()).exportBackupOperationSettings();
  }

  /** Returns the object with the settings used for calls to backupCluster. */
  public UnaryCallSettings<BackupClusterRequest, Operation> backupClusterSettings() {
    return ((CloudRedisClusterStubSettings) getStubSettings()).backupClusterSettings();
  }

  /** Returns the object with the settings used for calls to backupCluster. */
  public OperationCallSettings<BackupClusterRequest, Cluster, Any>
      backupClusterOperationSettings() {
    return ((CloudRedisClusterStubSettings) getStubSettings()).backupClusterOperationSettings();
  }

  /** Returns the object with the settings used for calls to listTokenAuthUsers. */
  public PagedCallSettings<
          ListTokenAuthUsersRequest, ListTokenAuthUsersResponse, ListTokenAuthUsersPagedResponse>
      listTokenAuthUsersSettings() {
    return ((CloudRedisClusterStubSettings) getStubSettings()).listTokenAuthUsersSettings();
  }

  /** Returns the object with the settings used for calls to getTokenAuthUser. */
  public UnaryCallSettings<GetTokenAuthUserRequest, TokenAuthUser> getTokenAuthUserSettings() {
    return ((CloudRedisClusterStubSettings) getStubSettings()).getTokenAuthUserSettings();
  }

  /** Returns the object with the settings used for calls to listAuthTokens. */
  public PagedCallSettings<
          ListAuthTokensRequest, ListAuthTokensResponse, ListAuthTokensPagedResponse>
      listAuthTokensSettings() {
    return ((CloudRedisClusterStubSettings) getStubSettings()).listAuthTokensSettings();
  }

  /** Returns the object with the settings used for calls to getAuthToken. */
  public UnaryCallSettings<GetAuthTokenRequest, AuthToken> getAuthTokenSettings() {
    return ((CloudRedisClusterStubSettings) getStubSettings()).getAuthTokenSettings();
  }

  /** Returns the object with the settings used for calls to addTokenAuthUser. */
  public UnaryCallSettings<AddTokenAuthUserRequest, Operation> addTokenAuthUserSettings() {
    return ((CloudRedisClusterStubSettings) getStubSettings()).addTokenAuthUserSettings();
  }

  /** Returns the object with the settings used for calls to addTokenAuthUser. */
  public OperationCallSettings<AddTokenAuthUserRequest, Cluster, OperationMetadata>
      addTokenAuthUserOperationSettings() {
    return ((CloudRedisClusterStubSettings) getStubSettings()).addTokenAuthUserOperationSettings();
  }

  /** Returns the object with the settings used for calls to deleteTokenAuthUser. */
  public UnaryCallSettings<DeleteTokenAuthUserRequest, Operation> deleteTokenAuthUserSettings() {
    return ((CloudRedisClusterStubSettings) getStubSettings()).deleteTokenAuthUserSettings();
  }

  /** Returns the object with the settings used for calls to deleteTokenAuthUser. */
  public OperationCallSettings<DeleteTokenAuthUserRequest, Empty, OperationMetadata>
      deleteTokenAuthUserOperationSettings() {
    return ((CloudRedisClusterStubSettings) getStubSettings())
        .deleteTokenAuthUserOperationSettings();
  }

  /** Returns the object with the settings used for calls to addAuthToken. */
  public UnaryCallSettings<AddAuthTokenRequest, Operation> addAuthTokenSettings() {
    return ((CloudRedisClusterStubSettings) getStubSettings()).addAuthTokenSettings();
  }

  /** Returns the object with the settings used for calls to addAuthToken. */
  public OperationCallSettings<AddAuthTokenRequest, TokenAuthUser, OperationMetadata>
      addAuthTokenOperationSettings() {
    return ((CloudRedisClusterStubSettings) getStubSettings()).addAuthTokenOperationSettings();
  }

  /** Returns the object with the settings used for calls to deleteAuthToken. */
  public UnaryCallSettings<DeleteAuthTokenRequest, Operation> deleteAuthTokenSettings() {
    return ((CloudRedisClusterStubSettings) getStubSettings()).deleteAuthTokenSettings();
  }

  /** Returns the object with the settings used for calls to deleteAuthToken. */
  public OperationCallSettings<DeleteAuthTokenRequest, Empty, OperationMetadata>
      deleteAuthTokenOperationSettings() {
    return ((CloudRedisClusterStubSettings) getStubSettings()).deleteAuthTokenOperationSettings();
  }

  /** Returns the object with the settings used for calls to listLocations. */
  public PagedCallSettings<ListLocationsRequest, ListLocationsResponse, ListLocationsPagedResponse>
      listLocationsSettings() {
    return ((CloudRedisClusterStubSettings) getStubSettings()).listLocationsSettings();
  }

  /** Returns the object with the settings used for calls to getLocation. */
  public UnaryCallSettings<GetLocationRequest, Location> getLocationSettings() {
    return ((CloudRedisClusterStubSettings) getStubSettings()).getLocationSettings();
  }

  public static final CloudRedisClusterSettings create(CloudRedisClusterStubSettings stub)
      throws IOException {
    return new CloudRedisClusterSettings.Builder(stub.toBuilder()).build();
  }

  /** Returns a builder for the default ExecutorProvider for this service. */
  public static InstantiatingExecutorProvider.Builder defaultExecutorProviderBuilder() {
    return CloudRedisClusterStubSettings.defaultExecutorProviderBuilder();
  }

  /** Returns the default service endpoint. */
  public static String getDefaultEndpoint() {
    return CloudRedisClusterStubSettings.getDefaultEndpoint();
  }

  /** Returns the default service scopes. */
  public static List<String> getDefaultServiceScopes() {
    return CloudRedisClusterStubSettings.getDefaultServiceScopes();
  }

  /** Returns a builder for the default credentials for this service. */
  public static GoogleCredentialsProvider.Builder defaultCredentialsProviderBuilder() {
    return CloudRedisClusterStubSettings.defaultCredentialsProviderBuilder();
  }

  /** Returns a builder for the default gRPC ChannelProvider for this service. */
  public static InstantiatingGrpcChannelProvider.Builder defaultGrpcTransportProviderBuilder() {
    return CloudRedisClusterStubSettings.defaultGrpcTransportProviderBuilder();
  }

  /** Returns a builder for the default REST ChannelProvider for this service. */
  @BetaApi
  public static InstantiatingHttpJsonChannelProvider.Builder
      defaultHttpJsonTransportProviderBuilder() {
    return CloudRedisClusterStubSettings.defaultHttpJsonTransportProviderBuilder();
  }

  public static TransportChannelProvider defaultTransportChannelProvider() {
    return CloudRedisClusterStubSettings.defaultTransportChannelProvider();
  }

  public static ApiClientHeaderProvider.Builder defaultApiClientHeaderProviderBuilder() {
    return CloudRedisClusterStubSettings.defaultApiClientHeaderProviderBuilder();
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

  protected CloudRedisClusterSettings(Builder settingsBuilder) throws IOException {
    super(settingsBuilder);
  }

  /** Builder for CloudRedisClusterSettings. */
  public static class Builder extends ClientSettings.Builder<CloudRedisClusterSettings, Builder> {

    protected Builder() throws IOException {
      this(((ClientContext) null));
    }

    protected Builder(@Nullable ClientContext clientContext) {
      super(CloudRedisClusterStubSettings.newBuilder(clientContext));
    }

    protected Builder(CloudRedisClusterSettings settings) {
      super(settings.getStubSettings().toBuilder());
    }

    protected Builder(CloudRedisClusterStubSettings.Builder stubSettings) {
      super(stubSettings);
    }

    private static Builder createDefault() {
      return new Builder(CloudRedisClusterStubSettings.newBuilder());
    }

    private static Builder createHttpJsonDefault() {
      return new Builder(CloudRedisClusterStubSettings.newHttpJsonBuilder());
    }

    public CloudRedisClusterStubSettings.Builder getStubSettingsBuilder() {
      return ((CloudRedisClusterStubSettings.Builder) getStubSettings());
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

    /** Returns the builder for the settings used for calls to listClusters. */
    public PagedCallSettings.Builder<
            ListClustersRequest, ListClustersResponse, ListClustersPagedResponse>
        listClustersSettings() {
      return getStubSettingsBuilder().listClustersSettings();
    }

    /** Returns the builder for the settings used for calls to listAclPolicies. */
    public PagedCallSettings.Builder<
            ListAclPoliciesRequest, ListAclPoliciesResponse, ListAclPoliciesPagedResponse>
        listAclPoliciesSettings() {
      return getStubSettingsBuilder().listAclPoliciesSettings();
    }

    /** Returns the builder for the settings used for calls to getCluster. */
    public UnaryCallSettings.Builder<GetClusterRequest, Cluster> getClusterSettings() {
      return getStubSettingsBuilder().getClusterSettings();
    }

    /** Returns the builder for the settings used for calls to getAclPolicy. */
    public UnaryCallSettings.Builder<GetAclPolicyRequest, AclPolicy> getAclPolicySettings() {
      return getStubSettingsBuilder().getAclPolicySettings();
    }

    /** Returns the builder for the settings used for calls to updateCluster. */
    public UnaryCallSettings.Builder<UpdateClusterRequest, Operation> updateClusterSettings() {
      return getStubSettingsBuilder().updateClusterSettings();
    }

    /** Returns the builder for the settings used for calls to updateCluster. */
    public OperationCallSettings.Builder<UpdateClusterRequest, Cluster, Any>
        updateClusterOperationSettings() {
      return getStubSettingsBuilder().updateClusterOperationSettings();
    }

    /** Returns the builder for the settings used for calls to updateAclPolicy. */
    public UnaryCallSettings.Builder<UpdateAclPolicyRequest, Operation> updateAclPolicySettings() {
      return getStubSettingsBuilder().updateAclPolicySettings();
    }

    /** Returns the builder for the settings used for calls to updateAclPolicy. */
    public OperationCallSettings.Builder<UpdateAclPolicyRequest, AclPolicy, OperationMetadata>
        updateAclPolicyOperationSettings() {
      return getStubSettingsBuilder().updateAclPolicyOperationSettings();
    }

    /** Returns the builder for the settings used for calls to deleteCluster. */
    public UnaryCallSettings.Builder<DeleteClusterRequest, Operation> deleteClusterSettings() {
      return getStubSettingsBuilder().deleteClusterSettings();
    }

    /** Returns the builder for the settings used for calls to deleteCluster. */
    public OperationCallSettings.Builder<DeleteClusterRequest, Empty, Any>
        deleteClusterOperationSettings() {
      return getStubSettingsBuilder().deleteClusterOperationSettings();
    }

    /** Returns the builder for the settings used for calls to deleteAclPolicy. */
    public UnaryCallSettings.Builder<DeleteAclPolicyRequest, Operation> deleteAclPolicySettings() {
      return getStubSettingsBuilder().deleteAclPolicySettings();
    }

    /** Returns the builder for the settings used for calls to deleteAclPolicy. */
    public OperationCallSettings.Builder<DeleteAclPolicyRequest, Empty, OperationMetadata>
        deleteAclPolicyOperationSettings() {
      return getStubSettingsBuilder().deleteAclPolicyOperationSettings();
    }

    /** Returns the builder for the settings used for calls to getAclPolicyRevision. */
    public UnaryCallSettings.Builder<GetAclPolicyRevisionRequest, AclPolicyRevision>
        getAclPolicyRevisionSettings() {
      return getStubSettingsBuilder().getAclPolicyRevisionSettings();
    }

    /** Returns the builder for the settings used for calls to listAclPolicyRevisions. */
    public PagedCallSettings.Builder<
            ListAclPolicyRevisionsRequest,
            ListAclPolicyRevisionsResponse,
            ListAclPolicyRevisionsPagedResponse>
        listAclPolicyRevisionsSettings() {
      return getStubSettingsBuilder().listAclPolicyRevisionsSettings();
    }

    /** Returns the builder for the settings used for calls to createCluster. */
    public UnaryCallSettings.Builder<CreateClusterRequest, Operation> createClusterSettings() {
      return getStubSettingsBuilder().createClusterSettings();
    }

    /** Returns the builder for the settings used for calls to createCluster. */
    public OperationCallSettings.Builder<CreateClusterRequest, Cluster, Any>
        createClusterOperationSettings() {
      return getStubSettingsBuilder().createClusterOperationSettings();
    }

    /** Returns the builder for the settings used for calls to createAclPolicy. */
    public UnaryCallSettings.Builder<CreateAclPolicyRequest, AclPolicy> createAclPolicySettings() {
      return getStubSettingsBuilder().createAclPolicySettings();
    }

    /** Returns the builder for the settings used for calls to getClusterCertificateAuthority. */
    public UnaryCallSettings.Builder<GetClusterCertificateAuthorityRequest, CertificateAuthority>
        getClusterCertificateAuthoritySettings() {
      return getStubSettingsBuilder().getClusterCertificateAuthoritySettings();
    }

    /**
     * Returns the builder for the settings used for calls to getSharedRegionalCertificateAuthority.
     */
    public UnaryCallSettings.Builder<
            GetSharedRegionalCertificateAuthorityRequest, SharedRegionalCertificateAuthority>
        getSharedRegionalCertificateAuthoritySettings() {
      return getStubSettingsBuilder().getSharedRegionalCertificateAuthoritySettings();
    }

    /** Returns the builder for the settings used for calls to rescheduleClusterMaintenance. */
    public UnaryCallSettings.Builder<RescheduleClusterMaintenanceRequest, Operation>
        rescheduleClusterMaintenanceSettings() {
      return getStubSettingsBuilder().rescheduleClusterMaintenanceSettings();
    }

    /** Returns the builder for the settings used for calls to rescheduleClusterMaintenance. */
    public OperationCallSettings.Builder<RescheduleClusterMaintenanceRequest, Cluster, Any>
        rescheduleClusterMaintenanceOperationSettings() {
      return getStubSettingsBuilder().rescheduleClusterMaintenanceOperationSettings();
    }

    /** Returns the builder for the settings used for calls to listBackupCollections. */
    public PagedCallSettings.Builder<
            ListBackupCollectionsRequest,
            ListBackupCollectionsResponse,
            ListBackupCollectionsPagedResponse>
        listBackupCollectionsSettings() {
      return getStubSettingsBuilder().listBackupCollectionsSettings();
    }

    /** Returns the builder for the settings used for calls to getBackupCollection. */
    public UnaryCallSettings.Builder<GetBackupCollectionRequest, BackupCollection>
        getBackupCollectionSettings() {
      return getStubSettingsBuilder().getBackupCollectionSettings();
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

    /** Returns the builder for the settings used for calls to deleteBackup. */
    public UnaryCallSettings.Builder<DeleteBackupRequest, Operation> deleteBackupSettings() {
      return getStubSettingsBuilder().deleteBackupSettings();
    }

    /** Returns the builder for the settings used for calls to deleteBackup. */
    public OperationCallSettings.Builder<DeleteBackupRequest, Empty, Any>
        deleteBackupOperationSettings() {
      return getStubSettingsBuilder().deleteBackupOperationSettings();
    }

    /** Returns the builder for the settings used for calls to exportBackup. */
    public UnaryCallSettings.Builder<ExportBackupRequest, Operation> exportBackupSettings() {
      return getStubSettingsBuilder().exportBackupSettings();
    }

    /** Returns the builder for the settings used for calls to exportBackup. */
    public OperationCallSettings.Builder<ExportBackupRequest, Backup, Any>
        exportBackupOperationSettings() {
      return getStubSettingsBuilder().exportBackupOperationSettings();
    }

    /** Returns the builder for the settings used for calls to backupCluster. */
    public UnaryCallSettings.Builder<BackupClusterRequest, Operation> backupClusterSettings() {
      return getStubSettingsBuilder().backupClusterSettings();
    }

    /** Returns the builder for the settings used for calls to backupCluster. */
    public OperationCallSettings.Builder<BackupClusterRequest, Cluster, Any>
        backupClusterOperationSettings() {
      return getStubSettingsBuilder().backupClusterOperationSettings();
    }

    /** Returns the builder for the settings used for calls to listTokenAuthUsers. */
    public PagedCallSettings.Builder<
            ListTokenAuthUsersRequest, ListTokenAuthUsersResponse, ListTokenAuthUsersPagedResponse>
        listTokenAuthUsersSettings() {
      return getStubSettingsBuilder().listTokenAuthUsersSettings();
    }

    /** Returns the builder for the settings used for calls to getTokenAuthUser. */
    public UnaryCallSettings.Builder<GetTokenAuthUserRequest, TokenAuthUser>
        getTokenAuthUserSettings() {
      return getStubSettingsBuilder().getTokenAuthUserSettings();
    }

    /** Returns the builder for the settings used for calls to listAuthTokens. */
    public PagedCallSettings.Builder<
            ListAuthTokensRequest, ListAuthTokensResponse, ListAuthTokensPagedResponse>
        listAuthTokensSettings() {
      return getStubSettingsBuilder().listAuthTokensSettings();
    }

    /** Returns the builder for the settings used for calls to getAuthToken. */
    public UnaryCallSettings.Builder<GetAuthTokenRequest, AuthToken> getAuthTokenSettings() {
      return getStubSettingsBuilder().getAuthTokenSettings();
    }

    /** Returns the builder for the settings used for calls to addTokenAuthUser. */
    public UnaryCallSettings.Builder<AddTokenAuthUserRequest, Operation>
        addTokenAuthUserSettings() {
      return getStubSettingsBuilder().addTokenAuthUserSettings();
    }

    /** Returns the builder for the settings used for calls to addTokenAuthUser. */
    public OperationCallSettings.Builder<AddTokenAuthUserRequest, Cluster, OperationMetadata>
        addTokenAuthUserOperationSettings() {
      return getStubSettingsBuilder().addTokenAuthUserOperationSettings();
    }

    /** Returns the builder for the settings used for calls to deleteTokenAuthUser. */
    public UnaryCallSettings.Builder<DeleteTokenAuthUserRequest, Operation>
        deleteTokenAuthUserSettings() {
      return getStubSettingsBuilder().deleteTokenAuthUserSettings();
    }

    /** Returns the builder for the settings used for calls to deleteTokenAuthUser. */
    public OperationCallSettings.Builder<DeleteTokenAuthUserRequest, Empty, OperationMetadata>
        deleteTokenAuthUserOperationSettings() {
      return getStubSettingsBuilder().deleteTokenAuthUserOperationSettings();
    }

    /** Returns the builder for the settings used for calls to addAuthToken. */
    public UnaryCallSettings.Builder<AddAuthTokenRequest, Operation> addAuthTokenSettings() {
      return getStubSettingsBuilder().addAuthTokenSettings();
    }

    /** Returns the builder for the settings used for calls to addAuthToken. */
    public OperationCallSettings.Builder<AddAuthTokenRequest, TokenAuthUser, OperationMetadata>
        addAuthTokenOperationSettings() {
      return getStubSettingsBuilder().addAuthTokenOperationSettings();
    }

    /** Returns the builder for the settings used for calls to deleteAuthToken. */
    public UnaryCallSettings.Builder<DeleteAuthTokenRequest, Operation> deleteAuthTokenSettings() {
      return getStubSettingsBuilder().deleteAuthTokenSettings();
    }

    /** Returns the builder for the settings used for calls to deleteAuthToken. */
    public OperationCallSettings.Builder<DeleteAuthTokenRequest, Empty, OperationMetadata>
        deleteAuthTokenOperationSettings() {
      return getStubSettingsBuilder().deleteAuthTokenOperationSettings();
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

    @Override
    public CloudRedisClusterSettings build() throws IOException {
      return new CloudRedisClusterSettings(this);
    }
  }
}

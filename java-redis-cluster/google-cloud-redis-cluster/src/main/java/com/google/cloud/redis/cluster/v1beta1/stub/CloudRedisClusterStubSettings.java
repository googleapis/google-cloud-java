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

package com.google.cloud.redis.cluster.v1beta1.stub;

import static com.google.cloud.redis.cluster.v1beta1.CloudRedisClusterClient.ListAclPoliciesPagedResponse;
import static com.google.cloud.redis.cluster.v1beta1.CloudRedisClusterClient.ListAclPolicyRevisionsPagedResponse;
import static com.google.cloud.redis.cluster.v1beta1.CloudRedisClusterClient.ListAuthTokensPagedResponse;
import static com.google.cloud.redis.cluster.v1beta1.CloudRedisClusterClient.ListBackupCollectionsPagedResponse;
import static com.google.cloud.redis.cluster.v1beta1.CloudRedisClusterClient.ListBackupsPagedResponse;
import static com.google.cloud.redis.cluster.v1beta1.CloudRedisClusterClient.ListClustersPagedResponse;
import static com.google.cloud.redis.cluster.v1beta1.CloudRedisClusterClient.ListLocationsPagedResponse;
import static com.google.cloud.redis.cluster.v1beta1.CloudRedisClusterClient.ListTokenAuthUsersPagedResponse;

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
import com.google.cloud.location.GetLocationRequest;
import com.google.cloud.location.ListLocationsRequest;
import com.google.cloud.location.ListLocationsResponse;
import com.google.cloud.location.Location;
import com.google.cloud.redis.cluster.v1beta1.AclPolicy;
import com.google.cloud.redis.cluster.v1beta1.AclPolicyRevision;
import com.google.cloud.redis.cluster.v1beta1.AddAuthTokenRequest;
import com.google.cloud.redis.cluster.v1beta1.AddTokenAuthUserRequest;
import com.google.cloud.redis.cluster.v1beta1.AuthToken;
import com.google.cloud.redis.cluster.v1beta1.Backup;
import com.google.cloud.redis.cluster.v1beta1.BackupClusterRequest;
import com.google.cloud.redis.cluster.v1beta1.BackupCollection;
import com.google.cloud.redis.cluster.v1beta1.CertificateAuthority;
import com.google.cloud.redis.cluster.v1beta1.Cluster;
import com.google.cloud.redis.cluster.v1beta1.CreateAclPolicyRequest;
import com.google.cloud.redis.cluster.v1beta1.CreateClusterRequest;
import com.google.cloud.redis.cluster.v1beta1.DeleteAclPolicyRequest;
import com.google.cloud.redis.cluster.v1beta1.DeleteAuthTokenRequest;
import com.google.cloud.redis.cluster.v1beta1.DeleteBackupRequest;
import com.google.cloud.redis.cluster.v1beta1.DeleteClusterRequest;
import com.google.cloud.redis.cluster.v1beta1.DeleteTokenAuthUserRequest;
import com.google.cloud.redis.cluster.v1beta1.ExportBackupRequest;
import com.google.cloud.redis.cluster.v1beta1.GetAclPolicyRequest;
import com.google.cloud.redis.cluster.v1beta1.GetAclPolicyRevisionRequest;
import com.google.cloud.redis.cluster.v1beta1.GetAuthTokenRequest;
import com.google.cloud.redis.cluster.v1beta1.GetBackupCollectionRequest;
import com.google.cloud.redis.cluster.v1beta1.GetBackupRequest;
import com.google.cloud.redis.cluster.v1beta1.GetClusterCertificateAuthorityRequest;
import com.google.cloud.redis.cluster.v1beta1.GetClusterRequest;
import com.google.cloud.redis.cluster.v1beta1.GetSharedRegionalCertificateAuthorityRequest;
import com.google.cloud.redis.cluster.v1beta1.GetTokenAuthUserRequest;
import com.google.cloud.redis.cluster.v1beta1.ListAclPoliciesRequest;
import com.google.cloud.redis.cluster.v1beta1.ListAclPoliciesResponse;
import com.google.cloud.redis.cluster.v1beta1.ListAclPolicyRevisionsRequest;
import com.google.cloud.redis.cluster.v1beta1.ListAclPolicyRevisionsResponse;
import com.google.cloud.redis.cluster.v1beta1.ListAuthTokensRequest;
import com.google.cloud.redis.cluster.v1beta1.ListAuthTokensResponse;
import com.google.cloud.redis.cluster.v1beta1.ListBackupCollectionsRequest;
import com.google.cloud.redis.cluster.v1beta1.ListBackupCollectionsResponse;
import com.google.cloud.redis.cluster.v1beta1.ListBackupsRequest;
import com.google.cloud.redis.cluster.v1beta1.ListBackupsResponse;
import com.google.cloud.redis.cluster.v1beta1.ListClustersRequest;
import com.google.cloud.redis.cluster.v1beta1.ListClustersResponse;
import com.google.cloud.redis.cluster.v1beta1.ListTokenAuthUsersRequest;
import com.google.cloud.redis.cluster.v1beta1.ListTokenAuthUsersResponse;
import com.google.cloud.redis.cluster.v1beta1.OperationMetadata;
import com.google.cloud.redis.cluster.v1beta1.RescheduleClusterMaintenanceRequest;
import com.google.cloud.redis.cluster.v1beta1.SharedRegionalCertificateAuthority;
import com.google.cloud.redis.cluster.v1beta1.TokenAuthUser;
import com.google.cloud.redis.cluster.v1beta1.UpdateAclPolicyRequest;
import com.google.cloud.redis.cluster.v1beta1.UpdateClusterRequest;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Lists;
import com.google.longrunning.Operation;
import com.google.protobuf.Any;
import com.google.protobuf.Empty;
import java.io.IOException;
import java.time.Duration;
import java.util.List;
import javax.annotation.Generated;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

// AUTO-GENERATED DOCUMENTATION AND CLASS.
/**
 * Settings class to configure an instance of {@link CloudRedisClusterStub}.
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
 * CloudRedisClusterStubSettings.Builder cloudRedisClusterSettingsBuilder =
 *     CloudRedisClusterStubSettings.newBuilder();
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
 * CloudRedisClusterStubSettings cloudRedisClusterSettings =
 *     cloudRedisClusterSettingsBuilder.build();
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
 * CloudRedisClusterStubSettings.Builder cloudRedisClusterSettingsBuilder =
 *     CloudRedisClusterStubSettings.newBuilder();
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
@SuppressWarnings("CanonicalDuration")
public class CloudRedisClusterStubSettings extends StubSettings<CloudRedisClusterStubSettings> {
  /** The default scopes of the service. */
  private static final ImmutableList<String> DEFAULT_SERVICE_SCOPES =
      ImmutableList.<String>builder().add("https://www.googleapis.com/auth/cloud-platform").build();

  private final PagedCallSettings<
          ListClustersRequest, ListClustersResponse, ListClustersPagedResponse>
      listClustersSettings;
  private final PagedCallSettings<
          ListAclPoliciesRequest, ListAclPoliciesResponse, ListAclPoliciesPagedResponse>
      listAclPoliciesSettings;
  private final UnaryCallSettings<GetClusterRequest, Cluster> getClusterSettings;
  private final UnaryCallSettings<GetAclPolicyRequest, AclPolicy> getAclPolicySettings;
  private final UnaryCallSettings<UpdateClusterRequest, Operation> updateClusterSettings;
  private final OperationCallSettings<UpdateClusterRequest, Cluster, Any>
      updateClusterOperationSettings;
  private final UnaryCallSettings<UpdateAclPolicyRequest, Operation> updateAclPolicySettings;
  private final OperationCallSettings<UpdateAclPolicyRequest, AclPolicy, OperationMetadata>
      updateAclPolicyOperationSettings;
  private final UnaryCallSettings<DeleteClusterRequest, Operation> deleteClusterSettings;
  private final OperationCallSettings<DeleteClusterRequest, Empty, Any>
      deleteClusterOperationSettings;
  private final UnaryCallSettings<DeleteAclPolicyRequest, Operation> deleteAclPolicySettings;
  private final OperationCallSettings<DeleteAclPolicyRequest, Empty, OperationMetadata>
      deleteAclPolicyOperationSettings;
  private final UnaryCallSettings<GetAclPolicyRevisionRequest, AclPolicyRevision>
      getAclPolicyRevisionSettings;
  private final PagedCallSettings<
          ListAclPolicyRevisionsRequest,
          ListAclPolicyRevisionsResponse,
          ListAclPolicyRevisionsPagedResponse>
      listAclPolicyRevisionsSettings;
  private final UnaryCallSettings<CreateClusterRequest, Operation> createClusterSettings;
  private final OperationCallSettings<CreateClusterRequest, Cluster, Any>
      createClusterOperationSettings;
  private final UnaryCallSettings<CreateAclPolicyRequest, AclPolicy> createAclPolicySettings;
  private final UnaryCallSettings<GetClusterCertificateAuthorityRequest, CertificateAuthority>
      getClusterCertificateAuthoritySettings;
  private final UnaryCallSettings<
          GetSharedRegionalCertificateAuthorityRequest, SharedRegionalCertificateAuthority>
      getSharedRegionalCertificateAuthoritySettings;
  private final UnaryCallSettings<RescheduleClusterMaintenanceRequest, Operation>
      rescheduleClusterMaintenanceSettings;
  private final OperationCallSettings<RescheduleClusterMaintenanceRequest, Cluster, Any>
      rescheduleClusterMaintenanceOperationSettings;
  private final PagedCallSettings<
          ListBackupCollectionsRequest,
          ListBackupCollectionsResponse,
          ListBackupCollectionsPagedResponse>
      listBackupCollectionsSettings;
  private final UnaryCallSettings<GetBackupCollectionRequest, BackupCollection>
      getBackupCollectionSettings;
  private final PagedCallSettings<ListBackupsRequest, ListBackupsResponse, ListBackupsPagedResponse>
      listBackupsSettings;
  private final UnaryCallSettings<GetBackupRequest, Backup> getBackupSettings;
  private final UnaryCallSettings<DeleteBackupRequest, Operation> deleteBackupSettings;
  private final OperationCallSettings<DeleteBackupRequest, Empty, Any>
      deleteBackupOperationSettings;
  private final UnaryCallSettings<ExportBackupRequest, Operation> exportBackupSettings;
  private final OperationCallSettings<ExportBackupRequest, Backup, Any>
      exportBackupOperationSettings;
  private final UnaryCallSettings<BackupClusterRequest, Operation> backupClusterSettings;
  private final OperationCallSettings<BackupClusterRequest, Cluster, Any>
      backupClusterOperationSettings;
  private final PagedCallSettings<
          ListTokenAuthUsersRequest, ListTokenAuthUsersResponse, ListTokenAuthUsersPagedResponse>
      listTokenAuthUsersSettings;
  private final UnaryCallSettings<GetTokenAuthUserRequest, TokenAuthUser> getTokenAuthUserSettings;
  private final PagedCallSettings<
          ListAuthTokensRequest, ListAuthTokensResponse, ListAuthTokensPagedResponse>
      listAuthTokensSettings;
  private final UnaryCallSettings<GetAuthTokenRequest, AuthToken> getAuthTokenSettings;
  private final UnaryCallSettings<AddTokenAuthUserRequest, Operation> addTokenAuthUserSettings;
  private final OperationCallSettings<AddTokenAuthUserRequest, Cluster, OperationMetadata>
      addTokenAuthUserOperationSettings;
  private final UnaryCallSettings<DeleteTokenAuthUserRequest, Operation>
      deleteTokenAuthUserSettings;
  private final OperationCallSettings<DeleteTokenAuthUserRequest, Empty, OperationMetadata>
      deleteTokenAuthUserOperationSettings;
  private final UnaryCallSettings<AddAuthTokenRequest, Operation> addAuthTokenSettings;
  private final OperationCallSettings<AddAuthTokenRequest, TokenAuthUser, OperationMetadata>
      addAuthTokenOperationSettings;
  private final UnaryCallSettings<DeleteAuthTokenRequest, Operation> deleteAuthTokenSettings;
  private final OperationCallSettings<DeleteAuthTokenRequest, Empty, OperationMetadata>
      deleteAuthTokenOperationSettings;
  private final PagedCallSettings<
          ListLocationsRequest, ListLocationsResponse, ListLocationsPagedResponse>
      listLocationsSettings;
  private final UnaryCallSettings<GetLocationRequest, Location> getLocationSettings;

  private static final PagedListDescriptor<ListClustersRequest, ListClustersResponse, Cluster>
      LIST_CLUSTERS_PAGE_STR_DESC =
          new PagedListDescriptor<ListClustersRequest, ListClustersResponse, Cluster>() {
            @Override
            public String emptyToken() {
              return "";
            }

            @Override
            public ListClustersRequest injectToken(ListClustersRequest payload, String token) {
              return ListClustersRequest.newBuilder(payload).setPageToken(token).build();
            }

            @Override
            public ListClustersRequest injectPageSize(ListClustersRequest payload, int pageSize) {
              return ListClustersRequest.newBuilder(payload).setPageSize(pageSize).build();
            }

            @Override
            public Integer extractPageSize(ListClustersRequest payload) {
              return payload.getPageSize();
            }

            @Override
            public String extractNextToken(ListClustersResponse payload) {
              return payload.getNextPageToken();
            }

            @Override
            public Iterable<Cluster> extractResources(ListClustersResponse payload) {
              return payload.getClustersList();
            }
          };

  private static final PagedListDescriptor<
          ListAclPoliciesRequest, ListAclPoliciesResponse, AclPolicy>
      LIST_ACL_POLICIES_PAGE_STR_DESC =
          new PagedListDescriptor<ListAclPoliciesRequest, ListAclPoliciesResponse, AclPolicy>() {
            @Override
            public String emptyToken() {
              return "";
            }

            @Override
            public ListAclPoliciesRequest injectToken(
                ListAclPoliciesRequest payload, String token) {
              return ListAclPoliciesRequest.newBuilder(payload).setPageToken(token).build();
            }

            @Override
            public ListAclPoliciesRequest injectPageSize(
                ListAclPoliciesRequest payload, int pageSize) {
              return ListAclPoliciesRequest.newBuilder(payload).setPageSize(pageSize).build();
            }

            @Override
            public Integer extractPageSize(ListAclPoliciesRequest payload) {
              return payload.getPageSize();
            }

            @Override
            public String extractNextToken(ListAclPoliciesResponse payload) {
              return payload.getNextPageToken();
            }

            @Override
            public Iterable<AclPolicy> extractResources(ListAclPoliciesResponse payload) {
              return payload.getAclPoliciesList();
            }
          };

  private static final PagedListDescriptor<
          ListAclPolicyRevisionsRequest, ListAclPolicyRevisionsResponse, AclPolicyRevision>
      LIST_ACL_POLICY_REVISIONS_PAGE_STR_DESC =
          new PagedListDescriptor<
              ListAclPolicyRevisionsRequest, ListAclPolicyRevisionsResponse, AclPolicyRevision>() {
            @Override
            public String emptyToken() {
              return "";
            }

            @Override
            public ListAclPolicyRevisionsRequest injectToken(
                ListAclPolicyRevisionsRequest payload, String token) {
              return ListAclPolicyRevisionsRequest.newBuilder(payload).setPageToken(token).build();
            }

            @Override
            public ListAclPolicyRevisionsRequest injectPageSize(
                ListAclPolicyRevisionsRequest payload, int pageSize) {
              return ListAclPolicyRevisionsRequest.newBuilder(payload)
                  .setPageSize(pageSize)
                  .build();
            }

            @Override
            public Integer extractPageSize(ListAclPolicyRevisionsRequest payload) {
              return payload.getPageSize();
            }

            @Override
            public String extractNextToken(ListAclPolicyRevisionsResponse payload) {
              return payload.getNextPageToken();
            }

            @Override
            public Iterable<AclPolicyRevision> extractResources(
                ListAclPolicyRevisionsResponse payload) {
              return payload.getAclPolicyRevisionsList();
            }
          };

  private static final PagedListDescriptor<
          ListBackupCollectionsRequest, ListBackupCollectionsResponse, BackupCollection>
      LIST_BACKUP_COLLECTIONS_PAGE_STR_DESC =
          new PagedListDescriptor<
              ListBackupCollectionsRequest, ListBackupCollectionsResponse, BackupCollection>() {
            @Override
            public String emptyToken() {
              return "";
            }

            @Override
            public ListBackupCollectionsRequest injectToken(
                ListBackupCollectionsRequest payload, String token) {
              return ListBackupCollectionsRequest.newBuilder(payload).setPageToken(token).build();
            }

            @Override
            public ListBackupCollectionsRequest injectPageSize(
                ListBackupCollectionsRequest payload, int pageSize) {
              return ListBackupCollectionsRequest.newBuilder(payload).setPageSize(pageSize).build();
            }

            @Override
            public Integer extractPageSize(ListBackupCollectionsRequest payload) {
              return payload.getPageSize();
            }

            @Override
            public String extractNextToken(ListBackupCollectionsResponse payload) {
              return payload.getNextPageToken();
            }

            @Override
            public Iterable<BackupCollection> extractResources(
                ListBackupCollectionsResponse payload) {
              return payload.getBackupCollectionsList();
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
          ListTokenAuthUsersRequest, ListTokenAuthUsersResponse, TokenAuthUser>
      LIST_TOKEN_AUTH_USERS_PAGE_STR_DESC =
          new PagedListDescriptor<
              ListTokenAuthUsersRequest, ListTokenAuthUsersResponse, TokenAuthUser>() {
            @Override
            public String emptyToken() {
              return "";
            }

            @Override
            public ListTokenAuthUsersRequest injectToken(
                ListTokenAuthUsersRequest payload, String token) {
              return ListTokenAuthUsersRequest.newBuilder(payload).setPageToken(token).build();
            }

            @Override
            public ListTokenAuthUsersRequest injectPageSize(
                ListTokenAuthUsersRequest payload, int pageSize) {
              return ListTokenAuthUsersRequest.newBuilder(payload).setPageSize(pageSize).build();
            }

            @Override
            public Integer extractPageSize(ListTokenAuthUsersRequest payload) {
              return payload.getPageSize();
            }

            @Override
            public String extractNextToken(ListTokenAuthUsersResponse payload) {
              return payload.getNextPageToken();
            }

            @Override
            public Iterable<TokenAuthUser> extractResources(ListTokenAuthUsersResponse payload) {
              return payload.getTokenAuthUsersList();
            }
          };

  private static final PagedListDescriptor<ListAuthTokensRequest, ListAuthTokensResponse, AuthToken>
      LIST_AUTH_TOKENS_PAGE_STR_DESC =
          new PagedListDescriptor<ListAuthTokensRequest, ListAuthTokensResponse, AuthToken>() {
            @Override
            public String emptyToken() {
              return "";
            }

            @Override
            public ListAuthTokensRequest injectToken(ListAuthTokensRequest payload, String token) {
              return ListAuthTokensRequest.newBuilder(payload).setPageToken(token).build();
            }

            @Override
            public ListAuthTokensRequest injectPageSize(
                ListAuthTokensRequest payload, int pageSize) {
              return ListAuthTokensRequest.newBuilder(payload).setPageSize(pageSize).build();
            }

            @Override
            public Integer extractPageSize(ListAuthTokensRequest payload) {
              return payload.getPageSize();
            }

            @Override
            public String extractNextToken(ListAuthTokensResponse payload) {
              return payload.getNextPageToken();
            }

            @Override
            public Iterable<AuthToken> extractResources(ListAuthTokensResponse payload) {
              return payload.getAuthTokensList();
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
          ListClustersRequest, ListClustersResponse, ListClustersPagedResponse>
      LIST_CLUSTERS_PAGE_STR_FACT =
          new PagedListResponseFactory<
              ListClustersRequest, ListClustersResponse, ListClustersPagedResponse>() {
            @Override
            public ApiFuture<ListClustersPagedResponse> getFuturePagedResponse(
                UnaryCallable<ListClustersRequest, ListClustersResponse> callable,
                ListClustersRequest request,
                ApiCallContext context,
                ApiFuture<ListClustersResponse> futureResponse) {
              PageContext<ListClustersRequest, ListClustersResponse, Cluster> pageContext =
                  PageContext.create(callable, LIST_CLUSTERS_PAGE_STR_DESC, request, context);
              return ListClustersPagedResponse.createAsync(pageContext, futureResponse);
            }
          };

  private static final PagedListResponseFactory<
          ListAclPoliciesRequest, ListAclPoliciesResponse, ListAclPoliciesPagedResponse>
      LIST_ACL_POLICIES_PAGE_STR_FACT =
          new PagedListResponseFactory<
              ListAclPoliciesRequest, ListAclPoliciesResponse, ListAclPoliciesPagedResponse>() {
            @Override
            public ApiFuture<ListAclPoliciesPagedResponse> getFuturePagedResponse(
                UnaryCallable<ListAclPoliciesRequest, ListAclPoliciesResponse> callable,
                ListAclPoliciesRequest request,
                ApiCallContext context,
                ApiFuture<ListAclPoliciesResponse> futureResponse) {
              PageContext<ListAclPoliciesRequest, ListAclPoliciesResponse, AclPolicy> pageContext =
                  PageContext.create(callable, LIST_ACL_POLICIES_PAGE_STR_DESC, request, context);
              return ListAclPoliciesPagedResponse.createAsync(pageContext, futureResponse);
            }
          };

  private static final PagedListResponseFactory<
          ListAclPolicyRevisionsRequest,
          ListAclPolicyRevisionsResponse,
          ListAclPolicyRevisionsPagedResponse>
      LIST_ACL_POLICY_REVISIONS_PAGE_STR_FACT =
          new PagedListResponseFactory<
              ListAclPolicyRevisionsRequest,
              ListAclPolicyRevisionsResponse,
              ListAclPolicyRevisionsPagedResponse>() {
            @Override
            public ApiFuture<ListAclPolicyRevisionsPagedResponse> getFuturePagedResponse(
                UnaryCallable<ListAclPolicyRevisionsRequest, ListAclPolicyRevisionsResponse>
                    callable,
                ListAclPolicyRevisionsRequest request,
                ApiCallContext context,
                ApiFuture<ListAclPolicyRevisionsResponse> futureResponse) {
              PageContext<
                      ListAclPolicyRevisionsRequest,
                      ListAclPolicyRevisionsResponse,
                      AclPolicyRevision>
                  pageContext =
                      PageContext.create(
                          callable, LIST_ACL_POLICY_REVISIONS_PAGE_STR_DESC, request, context);
              return ListAclPolicyRevisionsPagedResponse.createAsync(pageContext, futureResponse);
            }
          };

  private static final PagedListResponseFactory<
          ListBackupCollectionsRequest,
          ListBackupCollectionsResponse,
          ListBackupCollectionsPagedResponse>
      LIST_BACKUP_COLLECTIONS_PAGE_STR_FACT =
          new PagedListResponseFactory<
              ListBackupCollectionsRequest,
              ListBackupCollectionsResponse,
              ListBackupCollectionsPagedResponse>() {
            @Override
            public ApiFuture<ListBackupCollectionsPagedResponse> getFuturePagedResponse(
                UnaryCallable<ListBackupCollectionsRequest, ListBackupCollectionsResponse> callable,
                ListBackupCollectionsRequest request,
                ApiCallContext context,
                ApiFuture<ListBackupCollectionsResponse> futureResponse) {
              PageContext<
                      ListBackupCollectionsRequest, ListBackupCollectionsResponse, BackupCollection>
                  pageContext =
                      PageContext.create(
                          callable, LIST_BACKUP_COLLECTIONS_PAGE_STR_DESC, request, context);
              return ListBackupCollectionsPagedResponse.createAsync(pageContext, futureResponse);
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
          ListTokenAuthUsersRequest, ListTokenAuthUsersResponse, ListTokenAuthUsersPagedResponse>
      LIST_TOKEN_AUTH_USERS_PAGE_STR_FACT =
          new PagedListResponseFactory<
              ListTokenAuthUsersRequest,
              ListTokenAuthUsersResponse,
              ListTokenAuthUsersPagedResponse>() {
            @Override
            public ApiFuture<ListTokenAuthUsersPagedResponse> getFuturePagedResponse(
                UnaryCallable<ListTokenAuthUsersRequest, ListTokenAuthUsersResponse> callable,
                ListTokenAuthUsersRequest request,
                ApiCallContext context,
                ApiFuture<ListTokenAuthUsersResponse> futureResponse) {
              PageContext<ListTokenAuthUsersRequest, ListTokenAuthUsersResponse, TokenAuthUser>
                  pageContext =
                      PageContext.create(
                          callable, LIST_TOKEN_AUTH_USERS_PAGE_STR_DESC, request, context);
              return ListTokenAuthUsersPagedResponse.createAsync(pageContext, futureResponse);
            }
          };

  private static final PagedListResponseFactory<
          ListAuthTokensRequest, ListAuthTokensResponse, ListAuthTokensPagedResponse>
      LIST_AUTH_TOKENS_PAGE_STR_FACT =
          new PagedListResponseFactory<
              ListAuthTokensRequest, ListAuthTokensResponse, ListAuthTokensPagedResponse>() {
            @Override
            public ApiFuture<ListAuthTokensPagedResponse> getFuturePagedResponse(
                UnaryCallable<ListAuthTokensRequest, ListAuthTokensResponse> callable,
                ListAuthTokensRequest request,
                ApiCallContext context,
                ApiFuture<ListAuthTokensResponse> futureResponse) {
              PageContext<ListAuthTokensRequest, ListAuthTokensResponse, AuthToken> pageContext =
                  PageContext.create(callable, LIST_AUTH_TOKENS_PAGE_STR_DESC, request, context);
              return ListAuthTokensPagedResponse.createAsync(pageContext, futureResponse);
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

  /** Returns the object with the settings used for calls to listClusters. */
  public PagedCallSettings<ListClustersRequest, ListClustersResponse, ListClustersPagedResponse>
      listClustersSettings() {
    return listClustersSettings;
  }

  /** Returns the object with the settings used for calls to listAclPolicies. */
  public PagedCallSettings<
          ListAclPoliciesRequest, ListAclPoliciesResponse, ListAclPoliciesPagedResponse>
      listAclPoliciesSettings() {
    return listAclPoliciesSettings;
  }

  /** Returns the object with the settings used for calls to getCluster. */
  public UnaryCallSettings<GetClusterRequest, Cluster> getClusterSettings() {
    return getClusterSettings;
  }

  /** Returns the object with the settings used for calls to getAclPolicy. */
  public UnaryCallSettings<GetAclPolicyRequest, AclPolicy> getAclPolicySettings() {
    return getAclPolicySettings;
  }

  /** Returns the object with the settings used for calls to updateCluster. */
  public UnaryCallSettings<UpdateClusterRequest, Operation> updateClusterSettings() {
    return updateClusterSettings;
  }

  /** Returns the object with the settings used for calls to updateCluster. */
  public OperationCallSettings<UpdateClusterRequest, Cluster, Any>
      updateClusterOperationSettings() {
    return updateClusterOperationSettings;
  }

  /** Returns the object with the settings used for calls to updateAclPolicy. */
  public UnaryCallSettings<UpdateAclPolicyRequest, Operation> updateAclPolicySettings() {
    return updateAclPolicySettings;
  }

  /** Returns the object with the settings used for calls to updateAclPolicy. */
  public OperationCallSettings<UpdateAclPolicyRequest, AclPolicy, OperationMetadata>
      updateAclPolicyOperationSettings() {
    return updateAclPolicyOperationSettings;
  }

  /** Returns the object with the settings used for calls to deleteCluster. */
  public UnaryCallSettings<DeleteClusterRequest, Operation> deleteClusterSettings() {
    return deleteClusterSettings;
  }

  /** Returns the object with the settings used for calls to deleteCluster. */
  public OperationCallSettings<DeleteClusterRequest, Empty, Any> deleteClusterOperationSettings() {
    return deleteClusterOperationSettings;
  }

  /** Returns the object with the settings used for calls to deleteAclPolicy. */
  public UnaryCallSettings<DeleteAclPolicyRequest, Operation> deleteAclPolicySettings() {
    return deleteAclPolicySettings;
  }

  /** Returns the object with the settings used for calls to deleteAclPolicy. */
  public OperationCallSettings<DeleteAclPolicyRequest, Empty, OperationMetadata>
      deleteAclPolicyOperationSettings() {
    return deleteAclPolicyOperationSettings;
  }

  /** Returns the object with the settings used for calls to getAclPolicyRevision. */
  public UnaryCallSettings<GetAclPolicyRevisionRequest, AclPolicyRevision>
      getAclPolicyRevisionSettings() {
    return getAclPolicyRevisionSettings;
  }

  /** Returns the object with the settings used for calls to listAclPolicyRevisions. */
  public PagedCallSettings<
          ListAclPolicyRevisionsRequest,
          ListAclPolicyRevisionsResponse,
          ListAclPolicyRevisionsPagedResponse>
      listAclPolicyRevisionsSettings() {
    return listAclPolicyRevisionsSettings;
  }

  /** Returns the object with the settings used for calls to createCluster. */
  public UnaryCallSettings<CreateClusterRequest, Operation> createClusterSettings() {
    return createClusterSettings;
  }

  /** Returns the object with the settings used for calls to createCluster. */
  public OperationCallSettings<CreateClusterRequest, Cluster, Any>
      createClusterOperationSettings() {
    return createClusterOperationSettings;
  }

  /** Returns the object with the settings used for calls to createAclPolicy. */
  public UnaryCallSettings<CreateAclPolicyRequest, AclPolicy> createAclPolicySettings() {
    return createAclPolicySettings;
  }

  /** Returns the object with the settings used for calls to getClusterCertificateAuthority. */
  public UnaryCallSettings<GetClusterCertificateAuthorityRequest, CertificateAuthority>
      getClusterCertificateAuthoritySettings() {
    return getClusterCertificateAuthoritySettings;
  }

  /**
   * Returns the object with the settings used for calls to getSharedRegionalCertificateAuthority.
   */
  public UnaryCallSettings<
          GetSharedRegionalCertificateAuthorityRequest, SharedRegionalCertificateAuthority>
      getSharedRegionalCertificateAuthoritySettings() {
    return getSharedRegionalCertificateAuthoritySettings;
  }

  /** Returns the object with the settings used for calls to rescheduleClusterMaintenance. */
  public UnaryCallSettings<RescheduleClusterMaintenanceRequest, Operation>
      rescheduleClusterMaintenanceSettings() {
    return rescheduleClusterMaintenanceSettings;
  }

  /** Returns the object with the settings used for calls to rescheduleClusterMaintenance. */
  public OperationCallSettings<RescheduleClusterMaintenanceRequest, Cluster, Any>
      rescheduleClusterMaintenanceOperationSettings() {
    return rescheduleClusterMaintenanceOperationSettings;
  }

  /** Returns the object with the settings used for calls to listBackupCollections. */
  public PagedCallSettings<
          ListBackupCollectionsRequest,
          ListBackupCollectionsResponse,
          ListBackupCollectionsPagedResponse>
      listBackupCollectionsSettings() {
    return listBackupCollectionsSettings;
  }

  /** Returns the object with the settings used for calls to getBackupCollection. */
  public UnaryCallSettings<GetBackupCollectionRequest, BackupCollection>
      getBackupCollectionSettings() {
    return getBackupCollectionSettings;
  }

  /** Returns the object with the settings used for calls to listBackups. */
  public PagedCallSettings<ListBackupsRequest, ListBackupsResponse, ListBackupsPagedResponse>
      listBackupsSettings() {
    return listBackupsSettings;
  }

  /** Returns the object with the settings used for calls to getBackup. */
  public UnaryCallSettings<GetBackupRequest, Backup> getBackupSettings() {
    return getBackupSettings;
  }

  /** Returns the object with the settings used for calls to deleteBackup. */
  public UnaryCallSettings<DeleteBackupRequest, Operation> deleteBackupSettings() {
    return deleteBackupSettings;
  }

  /** Returns the object with the settings used for calls to deleteBackup. */
  public OperationCallSettings<DeleteBackupRequest, Empty, Any> deleteBackupOperationSettings() {
    return deleteBackupOperationSettings;
  }

  /** Returns the object with the settings used for calls to exportBackup. */
  public UnaryCallSettings<ExportBackupRequest, Operation> exportBackupSettings() {
    return exportBackupSettings;
  }

  /** Returns the object with the settings used for calls to exportBackup. */
  public OperationCallSettings<ExportBackupRequest, Backup, Any> exportBackupOperationSettings() {
    return exportBackupOperationSettings;
  }

  /** Returns the object with the settings used for calls to backupCluster. */
  public UnaryCallSettings<BackupClusterRequest, Operation> backupClusterSettings() {
    return backupClusterSettings;
  }

  /** Returns the object with the settings used for calls to backupCluster. */
  public OperationCallSettings<BackupClusterRequest, Cluster, Any>
      backupClusterOperationSettings() {
    return backupClusterOperationSettings;
  }

  /** Returns the object with the settings used for calls to listTokenAuthUsers. */
  public PagedCallSettings<
          ListTokenAuthUsersRequest, ListTokenAuthUsersResponse, ListTokenAuthUsersPagedResponse>
      listTokenAuthUsersSettings() {
    return listTokenAuthUsersSettings;
  }

  /** Returns the object with the settings used for calls to getTokenAuthUser. */
  public UnaryCallSettings<GetTokenAuthUserRequest, TokenAuthUser> getTokenAuthUserSettings() {
    return getTokenAuthUserSettings;
  }

  /** Returns the object with the settings used for calls to listAuthTokens. */
  public PagedCallSettings<
          ListAuthTokensRequest, ListAuthTokensResponse, ListAuthTokensPagedResponse>
      listAuthTokensSettings() {
    return listAuthTokensSettings;
  }

  /** Returns the object with the settings used for calls to getAuthToken. */
  public UnaryCallSettings<GetAuthTokenRequest, AuthToken> getAuthTokenSettings() {
    return getAuthTokenSettings;
  }

  /** Returns the object with the settings used for calls to addTokenAuthUser. */
  public UnaryCallSettings<AddTokenAuthUserRequest, Operation> addTokenAuthUserSettings() {
    return addTokenAuthUserSettings;
  }

  /** Returns the object with the settings used for calls to addTokenAuthUser. */
  public OperationCallSettings<AddTokenAuthUserRequest, Cluster, OperationMetadata>
      addTokenAuthUserOperationSettings() {
    return addTokenAuthUserOperationSettings;
  }

  /** Returns the object with the settings used for calls to deleteTokenAuthUser. */
  public UnaryCallSettings<DeleteTokenAuthUserRequest, Operation> deleteTokenAuthUserSettings() {
    return deleteTokenAuthUserSettings;
  }

  /** Returns the object with the settings used for calls to deleteTokenAuthUser. */
  public OperationCallSettings<DeleteTokenAuthUserRequest, Empty, OperationMetadata>
      deleteTokenAuthUserOperationSettings() {
    return deleteTokenAuthUserOperationSettings;
  }

  /** Returns the object with the settings used for calls to addAuthToken. */
  public UnaryCallSettings<AddAuthTokenRequest, Operation> addAuthTokenSettings() {
    return addAuthTokenSettings;
  }

  /** Returns the object with the settings used for calls to addAuthToken. */
  public OperationCallSettings<AddAuthTokenRequest, TokenAuthUser, OperationMetadata>
      addAuthTokenOperationSettings() {
    return addAuthTokenOperationSettings;
  }

  /** Returns the object with the settings used for calls to deleteAuthToken. */
  public UnaryCallSettings<DeleteAuthTokenRequest, Operation> deleteAuthTokenSettings() {
    return deleteAuthTokenSettings;
  }

  /** Returns the object with the settings used for calls to deleteAuthToken. */
  public OperationCallSettings<DeleteAuthTokenRequest, Empty, OperationMetadata>
      deleteAuthTokenOperationSettings() {
    return deleteAuthTokenOperationSettings;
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

  public CloudRedisClusterStub createStub() throws IOException {
    if (getTransportChannelProvider()
        .getTransportName()
        .equals(GrpcTransportChannel.getGrpcTransportName())) {
      return GrpcCloudRedisClusterStub.create(this);
    }
    if (getTransportChannelProvider()
        .getTransportName()
        .equals(HttpJsonTransportChannel.getHttpJsonTransportName())) {
      return HttpJsonCloudRedisClusterStub.create(this);
    }
    throw new UnsupportedOperationException(
        String.format(
            "Transport not supported: %s", getTransportChannelProvider().getTransportName()));
  }

  /** Returns the default service name. */
  @Override
  public String getServiceName() {
    return "redis";
  }

  /** Returns a builder for the default ExecutorProvider for this service. */
  public static InstantiatingExecutorProvider.Builder defaultExecutorProviderBuilder() {
    return InstantiatingExecutorProvider.newBuilder();
  }

  /** Returns the default service endpoint. */
  @ObsoleteApi("Use getEndpoint() instead")
  public static String getDefaultEndpoint() {
    return "redis.googleapis.com:443";
  }

  /** Returns the default mTLS service endpoint. */
  public static String getDefaultMtlsEndpoint() {
    return "redis.mtls.googleapis.com:443";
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
            "gapic", GaxProperties.getLibraryVersion(CloudRedisClusterStubSettings.class))
        .setTransportToken(
            GaxGrpcProperties.getGrpcTokenName(), GaxGrpcProperties.getGrpcVersion());
  }

  public static ApiClientHeaderProvider.Builder defaultHttpJsonApiClientHeaderProviderBuilder() {
    return ApiClientHeaderProvider.newBuilder()
        .setGeneratedLibToken(
            "gapic", GaxProperties.getLibraryVersion(CloudRedisClusterStubSettings.class))
        .setTransportToken(
            GaxHttpJsonProperties.getHttpJsonTokenName(),
            GaxHttpJsonProperties.getHttpJsonVersion());
  }

  public static ApiClientHeaderProvider.Builder defaultApiClientHeaderProviderBuilder() {
    return CloudRedisClusterStubSettings.defaultGrpcApiClientHeaderProviderBuilder();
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

  protected CloudRedisClusterStubSettings(Builder settingsBuilder) throws IOException {
    super(settingsBuilder);

    listClustersSettings = settingsBuilder.listClustersSettings().build();
    listAclPoliciesSettings = settingsBuilder.listAclPoliciesSettings().build();
    getClusterSettings = settingsBuilder.getClusterSettings().build();
    getAclPolicySettings = settingsBuilder.getAclPolicySettings().build();
    updateClusterSettings = settingsBuilder.updateClusterSettings().build();
    updateClusterOperationSettings = settingsBuilder.updateClusterOperationSettings().build();
    updateAclPolicySettings = settingsBuilder.updateAclPolicySettings().build();
    updateAclPolicyOperationSettings = settingsBuilder.updateAclPolicyOperationSettings().build();
    deleteClusterSettings = settingsBuilder.deleteClusterSettings().build();
    deleteClusterOperationSettings = settingsBuilder.deleteClusterOperationSettings().build();
    deleteAclPolicySettings = settingsBuilder.deleteAclPolicySettings().build();
    deleteAclPolicyOperationSettings = settingsBuilder.deleteAclPolicyOperationSettings().build();
    getAclPolicyRevisionSettings = settingsBuilder.getAclPolicyRevisionSettings().build();
    listAclPolicyRevisionsSettings = settingsBuilder.listAclPolicyRevisionsSettings().build();
    createClusterSettings = settingsBuilder.createClusterSettings().build();
    createClusterOperationSettings = settingsBuilder.createClusterOperationSettings().build();
    createAclPolicySettings = settingsBuilder.createAclPolicySettings().build();
    getClusterCertificateAuthoritySettings =
        settingsBuilder.getClusterCertificateAuthoritySettings().build();
    getSharedRegionalCertificateAuthoritySettings =
        settingsBuilder.getSharedRegionalCertificateAuthoritySettings().build();
    rescheduleClusterMaintenanceSettings =
        settingsBuilder.rescheduleClusterMaintenanceSettings().build();
    rescheduleClusterMaintenanceOperationSettings =
        settingsBuilder.rescheduleClusterMaintenanceOperationSettings().build();
    listBackupCollectionsSettings = settingsBuilder.listBackupCollectionsSettings().build();
    getBackupCollectionSettings = settingsBuilder.getBackupCollectionSettings().build();
    listBackupsSettings = settingsBuilder.listBackupsSettings().build();
    getBackupSettings = settingsBuilder.getBackupSettings().build();
    deleteBackupSettings = settingsBuilder.deleteBackupSettings().build();
    deleteBackupOperationSettings = settingsBuilder.deleteBackupOperationSettings().build();
    exportBackupSettings = settingsBuilder.exportBackupSettings().build();
    exportBackupOperationSettings = settingsBuilder.exportBackupOperationSettings().build();
    backupClusterSettings = settingsBuilder.backupClusterSettings().build();
    backupClusterOperationSettings = settingsBuilder.backupClusterOperationSettings().build();
    listTokenAuthUsersSettings = settingsBuilder.listTokenAuthUsersSettings().build();
    getTokenAuthUserSettings = settingsBuilder.getTokenAuthUserSettings().build();
    listAuthTokensSettings = settingsBuilder.listAuthTokensSettings().build();
    getAuthTokenSettings = settingsBuilder.getAuthTokenSettings().build();
    addTokenAuthUserSettings = settingsBuilder.addTokenAuthUserSettings().build();
    addTokenAuthUserOperationSettings = settingsBuilder.addTokenAuthUserOperationSettings().build();
    deleteTokenAuthUserSettings = settingsBuilder.deleteTokenAuthUserSettings().build();
    deleteTokenAuthUserOperationSettings =
        settingsBuilder.deleteTokenAuthUserOperationSettings().build();
    addAuthTokenSettings = settingsBuilder.addAuthTokenSettings().build();
    addAuthTokenOperationSettings = settingsBuilder.addAuthTokenOperationSettings().build();
    deleteAuthTokenSettings = settingsBuilder.deleteAuthTokenSettings().build();
    deleteAuthTokenOperationSettings = settingsBuilder.deleteAuthTokenOperationSettings().build();
    listLocationsSettings = settingsBuilder.listLocationsSettings().build();
    getLocationSettings = settingsBuilder.getLocationSettings().build();
  }

  @Override
  protected LibraryMetadata getLibraryMetadata() {
    return LibraryMetadata.newBuilder()
        .setArtifactName("com.google.cloud:google-cloud-redis-cluster")
        .setRepository("googleapis/google-cloud-java")
        .setVersion(Version.VERSION)
        .build();
  }

  /** Builder for CloudRedisClusterStubSettings. */
  public static class Builder extends StubSettings.Builder<CloudRedisClusterStubSettings, Builder> {
    private final ImmutableList<UnaryCallSettings.Builder<?, ?>> unaryMethodSettingsBuilders;
    private final PagedCallSettings.Builder<
            ListClustersRequest, ListClustersResponse, ListClustersPagedResponse>
        listClustersSettings;
    private final PagedCallSettings.Builder<
            ListAclPoliciesRequest, ListAclPoliciesResponse, ListAclPoliciesPagedResponse>
        listAclPoliciesSettings;
    private final UnaryCallSettings.Builder<GetClusterRequest, Cluster> getClusterSettings;
    private final UnaryCallSettings.Builder<GetAclPolicyRequest, AclPolicy> getAclPolicySettings;
    private final UnaryCallSettings.Builder<UpdateClusterRequest, Operation> updateClusterSettings;
    private final OperationCallSettings.Builder<UpdateClusterRequest, Cluster, Any>
        updateClusterOperationSettings;
    private final UnaryCallSettings.Builder<UpdateAclPolicyRequest, Operation>
        updateAclPolicySettings;
    private final OperationCallSettings.Builder<
            UpdateAclPolicyRequest, AclPolicy, OperationMetadata>
        updateAclPolicyOperationSettings;
    private final UnaryCallSettings.Builder<DeleteClusterRequest, Operation> deleteClusterSettings;
    private final OperationCallSettings.Builder<DeleteClusterRequest, Empty, Any>
        deleteClusterOperationSettings;
    private final UnaryCallSettings.Builder<DeleteAclPolicyRequest, Operation>
        deleteAclPolicySettings;
    private final OperationCallSettings.Builder<DeleteAclPolicyRequest, Empty, OperationMetadata>
        deleteAclPolicyOperationSettings;
    private final UnaryCallSettings.Builder<GetAclPolicyRevisionRequest, AclPolicyRevision>
        getAclPolicyRevisionSettings;
    private final PagedCallSettings.Builder<
            ListAclPolicyRevisionsRequest,
            ListAclPolicyRevisionsResponse,
            ListAclPolicyRevisionsPagedResponse>
        listAclPolicyRevisionsSettings;
    private final UnaryCallSettings.Builder<CreateClusterRequest, Operation> createClusterSettings;
    private final OperationCallSettings.Builder<CreateClusterRequest, Cluster, Any>
        createClusterOperationSettings;
    private final UnaryCallSettings.Builder<CreateAclPolicyRequest, AclPolicy>
        createAclPolicySettings;
    private final UnaryCallSettings.Builder<
            GetClusterCertificateAuthorityRequest, CertificateAuthority>
        getClusterCertificateAuthoritySettings;
    private final UnaryCallSettings.Builder<
            GetSharedRegionalCertificateAuthorityRequest, SharedRegionalCertificateAuthority>
        getSharedRegionalCertificateAuthoritySettings;
    private final UnaryCallSettings.Builder<RescheduleClusterMaintenanceRequest, Operation>
        rescheduleClusterMaintenanceSettings;
    private final OperationCallSettings.Builder<RescheduleClusterMaintenanceRequest, Cluster, Any>
        rescheduleClusterMaintenanceOperationSettings;
    private final PagedCallSettings.Builder<
            ListBackupCollectionsRequest,
            ListBackupCollectionsResponse,
            ListBackupCollectionsPagedResponse>
        listBackupCollectionsSettings;
    private final UnaryCallSettings.Builder<GetBackupCollectionRequest, BackupCollection>
        getBackupCollectionSettings;
    private final PagedCallSettings.Builder<
            ListBackupsRequest, ListBackupsResponse, ListBackupsPagedResponse>
        listBackupsSettings;
    private final UnaryCallSettings.Builder<GetBackupRequest, Backup> getBackupSettings;
    private final UnaryCallSettings.Builder<DeleteBackupRequest, Operation> deleteBackupSettings;
    private final OperationCallSettings.Builder<DeleteBackupRequest, Empty, Any>
        deleteBackupOperationSettings;
    private final UnaryCallSettings.Builder<ExportBackupRequest, Operation> exportBackupSettings;
    private final OperationCallSettings.Builder<ExportBackupRequest, Backup, Any>
        exportBackupOperationSettings;
    private final UnaryCallSettings.Builder<BackupClusterRequest, Operation> backupClusterSettings;
    private final OperationCallSettings.Builder<BackupClusterRequest, Cluster, Any>
        backupClusterOperationSettings;
    private final PagedCallSettings.Builder<
            ListTokenAuthUsersRequest, ListTokenAuthUsersResponse, ListTokenAuthUsersPagedResponse>
        listTokenAuthUsersSettings;
    private final UnaryCallSettings.Builder<GetTokenAuthUserRequest, TokenAuthUser>
        getTokenAuthUserSettings;
    private final PagedCallSettings.Builder<
            ListAuthTokensRequest, ListAuthTokensResponse, ListAuthTokensPagedResponse>
        listAuthTokensSettings;
    private final UnaryCallSettings.Builder<GetAuthTokenRequest, AuthToken> getAuthTokenSettings;
    private final UnaryCallSettings.Builder<AddTokenAuthUserRequest, Operation>
        addTokenAuthUserSettings;
    private final OperationCallSettings.Builder<AddTokenAuthUserRequest, Cluster, OperationMetadata>
        addTokenAuthUserOperationSettings;
    private final UnaryCallSettings.Builder<DeleteTokenAuthUserRequest, Operation>
        deleteTokenAuthUserSettings;
    private final OperationCallSettings.Builder<
            DeleteTokenAuthUserRequest, Empty, OperationMetadata>
        deleteTokenAuthUserOperationSettings;
    private final UnaryCallSettings.Builder<AddAuthTokenRequest, Operation> addAuthTokenSettings;
    private final OperationCallSettings.Builder<
            AddAuthTokenRequest, TokenAuthUser, OperationMetadata>
        addAuthTokenOperationSettings;
    private final UnaryCallSettings.Builder<DeleteAuthTokenRequest, Operation>
        deleteAuthTokenSettings;
    private final OperationCallSettings.Builder<DeleteAuthTokenRequest, Empty, OperationMetadata>
        deleteAuthTokenOperationSettings;
    private final PagedCallSettings.Builder<
            ListLocationsRequest, ListLocationsResponse, ListLocationsPagedResponse>
        listLocationsSettings;
    private final UnaryCallSettings.Builder<GetLocationRequest, Location> getLocationSettings;
    private static final ImmutableMap<String, ImmutableSet<StatusCode.Code>>
        RETRYABLE_CODE_DEFINITIONS;

    static {
      ImmutableMap.Builder<String, ImmutableSet<StatusCode.Code>> definitions =
          ImmutableMap.builder();
      definitions.put(
          "no_retry_0_codes", ImmutableSet.copyOf(Lists.<StatusCode.Code>newArrayList()));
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
      definitions.put("no_retry_0_params", settings);
      settings = RetrySettings.newBuilder().setRpcTimeoutMultiplier(1.0).build();
      definitions.put("no_retry_params", settings);
      RETRY_PARAM_DEFINITIONS = definitions.build();
    }

    protected Builder() {
      this(((ClientContext) null));
    }

    protected Builder(@Nullable ClientContext clientContext) {
      super(clientContext);

      listClustersSettings = PagedCallSettings.newBuilder(LIST_CLUSTERS_PAGE_STR_FACT);
      listAclPoliciesSettings = PagedCallSettings.newBuilder(LIST_ACL_POLICIES_PAGE_STR_FACT);
      getClusterSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      getAclPolicySettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      updateClusterSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      updateClusterOperationSettings = OperationCallSettings.newBuilder();
      updateAclPolicySettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      updateAclPolicyOperationSettings = OperationCallSettings.newBuilder();
      deleteClusterSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      deleteClusterOperationSettings = OperationCallSettings.newBuilder();
      deleteAclPolicySettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      deleteAclPolicyOperationSettings = OperationCallSettings.newBuilder();
      getAclPolicyRevisionSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      listAclPolicyRevisionsSettings =
          PagedCallSettings.newBuilder(LIST_ACL_POLICY_REVISIONS_PAGE_STR_FACT);
      createClusterSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      createClusterOperationSettings = OperationCallSettings.newBuilder();
      createAclPolicySettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      getClusterCertificateAuthoritySettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      getSharedRegionalCertificateAuthoritySettings =
          UnaryCallSettings.newUnaryCallSettingsBuilder();
      rescheduleClusterMaintenanceSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      rescheduleClusterMaintenanceOperationSettings = OperationCallSettings.newBuilder();
      listBackupCollectionsSettings =
          PagedCallSettings.newBuilder(LIST_BACKUP_COLLECTIONS_PAGE_STR_FACT);
      getBackupCollectionSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      listBackupsSettings = PagedCallSettings.newBuilder(LIST_BACKUPS_PAGE_STR_FACT);
      getBackupSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      deleteBackupSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      deleteBackupOperationSettings = OperationCallSettings.newBuilder();
      exportBackupSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      exportBackupOperationSettings = OperationCallSettings.newBuilder();
      backupClusterSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      backupClusterOperationSettings = OperationCallSettings.newBuilder();
      listTokenAuthUsersSettings =
          PagedCallSettings.newBuilder(LIST_TOKEN_AUTH_USERS_PAGE_STR_FACT);
      getTokenAuthUserSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      listAuthTokensSettings = PagedCallSettings.newBuilder(LIST_AUTH_TOKENS_PAGE_STR_FACT);
      getAuthTokenSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      addTokenAuthUserSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      addTokenAuthUserOperationSettings = OperationCallSettings.newBuilder();
      deleteTokenAuthUserSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      deleteTokenAuthUserOperationSettings = OperationCallSettings.newBuilder();
      addAuthTokenSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      addAuthTokenOperationSettings = OperationCallSettings.newBuilder();
      deleteAuthTokenSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      deleteAuthTokenOperationSettings = OperationCallSettings.newBuilder();
      listLocationsSettings = PagedCallSettings.newBuilder(LIST_LOCATIONS_PAGE_STR_FACT);
      getLocationSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();

      unaryMethodSettingsBuilders =
          ImmutableList.<UnaryCallSettings.Builder<?, ?>>of(
              listClustersSettings,
              listAclPoliciesSettings,
              getClusterSettings,
              getAclPolicySettings,
              updateClusterSettings,
              updateAclPolicySettings,
              deleteClusterSettings,
              deleteAclPolicySettings,
              getAclPolicyRevisionSettings,
              listAclPolicyRevisionsSettings,
              createClusterSettings,
              createAclPolicySettings,
              getClusterCertificateAuthoritySettings,
              getSharedRegionalCertificateAuthoritySettings,
              rescheduleClusterMaintenanceSettings,
              listBackupCollectionsSettings,
              getBackupCollectionSettings,
              listBackupsSettings,
              getBackupSettings,
              deleteBackupSettings,
              exportBackupSettings,
              backupClusterSettings,
              listTokenAuthUsersSettings,
              getTokenAuthUserSettings,
              listAuthTokensSettings,
              getAuthTokenSettings,
              addTokenAuthUserSettings,
              deleteTokenAuthUserSettings,
              addAuthTokenSettings,
              deleteAuthTokenSettings,
              listLocationsSettings,
              getLocationSettings);
      initDefaults(this);
    }

    protected Builder(CloudRedisClusterStubSettings settings) {
      super(settings);

      listClustersSettings = settings.listClustersSettings.toBuilder();
      listAclPoliciesSettings = settings.listAclPoliciesSettings.toBuilder();
      getClusterSettings = settings.getClusterSettings.toBuilder();
      getAclPolicySettings = settings.getAclPolicySettings.toBuilder();
      updateClusterSettings = settings.updateClusterSettings.toBuilder();
      updateClusterOperationSettings = settings.updateClusterOperationSettings.toBuilder();
      updateAclPolicySettings = settings.updateAclPolicySettings.toBuilder();
      updateAclPolicyOperationSettings = settings.updateAclPolicyOperationSettings.toBuilder();
      deleteClusterSettings = settings.deleteClusterSettings.toBuilder();
      deleteClusterOperationSettings = settings.deleteClusterOperationSettings.toBuilder();
      deleteAclPolicySettings = settings.deleteAclPolicySettings.toBuilder();
      deleteAclPolicyOperationSettings = settings.deleteAclPolicyOperationSettings.toBuilder();
      getAclPolicyRevisionSettings = settings.getAclPolicyRevisionSettings.toBuilder();
      listAclPolicyRevisionsSettings = settings.listAclPolicyRevisionsSettings.toBuilder();
      createClusterSettings = settings.createClusterSettings.toBuilder();
      createClusterOperationSettings = settings.createClusterOperationSettings.toBuilder();
      createAclPolicySettings = settings.createAclPolicySettings.toBuilder();
      getClusterCertificateAuthoritySettings =
          settings.getClusterCertificateAuthoritySettings.toBuilder();
      getSharedRegionalCertificateAuthoritySettings =
          settings.getSharedRegionalCertificateAuthoritySettings.toBuilder();
      rescheduleClusterMaintenanceSettings =
          settings.rescheduleClusterMaintenanceSettings.toBuilder();
      rescheduleClusterMaintenanceOperationSettings =
          settings.rescheduleClusterMaintenanceOperationSettings.toBuilder();
      listBackupCollectionsSettings = settings.listBackupCollectionsSettings.toBuilder();
      getBackupCollectionSettings = settings.getBackupCollectionSettings.toBuilder();
      listBackupsSettings = settings.listBackupsSettings.toBuilder();
      getBackupSettings = settings.getBackupSettings.toBuilder();
      deleteBackupSettings = settings.deleteBackupSettings.toBuilder();
      deleteBackupOperationSettings = settings.deleteBackupOperationSettings.toBuilder();
      exportBackupSettings = settings.exportBackupSettings.toBuilder();
      exportBackupOperationSettings = settings.exportBackupOperationSettings.toBuilder();
      backupClusterSettings = settings.backupClusterSettings.toBuilder();
      backupClusterOperationSettings = settings.backupClusterOperationSettings.toBuilder();
      listTokenAuthUsersSettings = settings.listTokenAuthUsersSettings.toBuilder();
      getTokenAuthUserSettings = settings.getTokenAuthUserSettings.toBuilder();
      listAuthTokensSettings = settings.listAuthTokensSettings.toBuilder();
      getAuthTokenSettings = settings.getAuthTokenSettings.toBuilder();
      addTokenAuthUserSettings = settings.addTokenAuthUserSettings.toBuilder();
      addTokenAuthUserOperationSettings = settings.addTokenAuthUserOperationSettings.toBuilder();
      deleteTokenAuthUserSettings = settings.deleteTokenAuthUserSettings.toBuilder();
      deleteTokenAuthUserOperationSettings =
          settings.deleteTokenAuthUserOperationSettings.toBuilder();
      addAuthTokenSettings = settings.addAuthTokenSettings.toBuilder();
      addAuthTokenOperationSettings = settings.addAuthTokenOperationSettings.toBuilder();
      deleteAuthTokenSettings = settings.deleteAuthTokenSettings.toBuilder();
      deleteAuthTokenOperationSettings = settings.deleteAuthTokenOperationSettings.toBuilder();
      listLocationsSettings = settings.listLocationsSettings.toBuilder();
      getLocationSettings = settings.getLocationSettings.toBuilder();

      unaryMethodSettingsBuilders =
          ImmutableList.<UnaryCallSettings.Builder<?, ?>>of(
              listClustersSettings,
              listAclPoliciesSettings,
              getClusterSettings,
              getAclPolicySettings,
              updateClusterSettings,
              updateAclPolicySettings,
              deleteClusterSettings,
              deleteAclPolicySettings,
              getAclPolicyRevisionSettings,
              listAclPolicyRevisionsSettings,
              createClusterSettings,
              createAclPolicySettings,
              getClusterCertificateAuthoritySettings,
              getSharedRegionalCertificateAuthoritySettings,
              rescheduleClusterMaintenanceSettings,
              listBackupCollectionsSettings,
              getBackupCollectionSettings,
              listBackupsSettings,
              getBackupSettings,
              deleteBackupSettings,
              exportBackupSettings,
              backupClusterSettings,
              listTokenAuthUsersSettings,
              getTokenAuthUserSettings,
              listAuthTokensSettings,
              getAuthTokenSettings,
              addTokenAuthUserSettings,
              deleteTokenAuthUserSettings,
              addAuthTokenSettings,
              deleteAuthTokenSettings,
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
          .listClustersSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_0_params"));

      builder
          .listAclPoliciesSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_0_params"));

      builder
          .getClusterSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_0_params"));

      builder
          .getAclPolicySettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_0_params"));

      builder
          .updateClusterSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_0_params"));

      builder
          .updateAclPolicySettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_0_params"));

      builder
          .deleteClusterSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_0_params"));

      builder
          .deleteAclPolicySettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_0_params"));

      builder
          .getAclPolicyRevisionSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .listAclPolicyRevisionsSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .createClusterSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_0_params"));

      builder
          .createAclPolicySettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_0_params"));

      builder
          .getClusterCertificateAuthoritySettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_0_params"));

      builder
          .getSharedRegionalCertificateAuthoritySettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .rescheduleClusterMaintenanceSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_0_params"));

      builder
          .listBackupCollectionsSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_0_params"));

      builder
          .getBackupCollectionSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_0_params"));

      builder
          .listBackupsSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_0_params"));

      builder
          .getBackupSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_0_params"));

      builder
          .deleteBackupSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_0_params"));

      builder
          .exportBackupSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_0_params"));

      builder
          .backupClusterSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_0_params"));

      builder
          .listTokenAuthUsersSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .getTokenAuthUserSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .listAuthTokensSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .getAuthTokenSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .addTokenAuthUserSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .deleteTokenAuthUserSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .addAuthTokenSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .deleteAuthTokenSettings()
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
          .updateClusterOperationSettings()
          .setInitialCallSettings(
              UnaryCallSettings
                  .<UpdateClusterRequest, OperationSnapshot>newUnaryCallSettingsBuilder()
                  .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_0_codes"))
                  .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_0_params"))
                  .build())
          .setResponseTransformer(
              ProtoOperationTransformers.ResponseTransformer.create(Cluster.class))
          .setMetadataTransformer(ProtoOperationTransformers.MetadataTransformer.create(Any.class))
          .setPollingAlgorithm(
              OperationTimedPollAlgorithm.create(
                  RetrySettings.newBuilder()
                      .setInitialRetryDelayDuration(Duration.ofMillis(60000L))
                      .setRetryDelayMultiplier(1.5)
                      .setMaxRetryDelayDuration(Duration.ofMillis(360000L))
                      .setInitialRpcTimeoutDuration(Duration.ZERO)
                      .setRpcTimeoutMultiplier(1.0)
                      .setMaxRpcTimeoutDuration(Duration.ZERO)
                      .setTotalTimeoutDuration(Duration.ofMillis(7200000L))
                      .build()));

      builder
          .updateAclPolicyOperationSettings()
          .setInitialCallSettings(
              UnaryCallSettings
                  .<UpdateAclPolicyRequest, OperationSnapshot>newUnaryCallSettingsBuilder()
                  .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_0_codes"))
                  .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_0_params"))
                  .build())
          .setResponseTransformer(
              ProtoOperationTransformers.ResponseTransformer.create(AclPolicy.class))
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
          .deleteClusterOperationSettings()
          .setInitialCallSettings(
              UnaryCallSettings
                  .<DeleteClusterRequest, OperationSnapshot>newUnaryCallSettingsBuilder()
                  .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_0_codes"))
                  .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_0_params"))
                  .build())
          .setResponseTransformer(
              ProtoOperationTransformers.ResponseTransformer.create(Empty.class))
          .setMetadataTransformer(ProtoOperationTransformers.MetadataTransformer.create(Any.class))
          .setPollingAlgorithm(
              OperationTimedPollAlgorithm.create(
                  RetrySettings.newBuilder()
                      .setInitialRetryDelayDuration(Duration.ofMillis(60000L))
                      .setRetryDelayMultiplier(1.5)
                      .setMaxRetryDelayDuration(Duration.ofMillis(360000L))
                      .setInitialRpcTimeoutDuration(Duration.ZERO)
                      .setRpcTimeoutMultiplier(1.0)
                      .setMaxRpcTimeoutDuration(Duration.ZERO)
                      .setTotalTimeoutDuration(Duration.ofMillis(1200000L))
                      .build()));

      builder
          .deleteAclPolicyOperationSettings()
          .setInitialCallSettings(
              UnaryCallSettings
                  .<DeleteAclPolicyRequest, OperationSnapshot>newUnaryCallSettingsBuilder()
                  .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_0_codes"))
                  .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_0_params"))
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
          .createClusterOperationSettings()
          .setInitialCallSettings(
              UnaryCallSettings
                  .<CreateClusterRequest, OperationSnapshot>newUnaryCallSettingsBuilder()
                  .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_0_codes"))
                  .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_0_params"))
                  .build())
          .setResponseTransformer(
              ProtoOperationTransformers.ResponseTransformer.create(Cluster.class))
          .setMetadataTransformer(ProtoOperationTransformers.MetadataTransformer.create(Any.class))
          .setPollingAlgorithm(
              OperationTimedPollAlgorithm.create(
                  RetrySettings.newBuilder()
                      .setInitialRetryDelayDuration(Duration.ofMillis(60000L))
                      .setRetryDelayMultiplier(1.5)
                      .setMaxRetryDelayDuration(Duration.ofMillis(360000L))
                      .setInitialRpcTimeoutDuration(Duration.ZERO)
                      .setRpcTimeoutMultiplier(1.0)
                      .setMaxRpcTimeoutDuration(Duration.ZERO)
                      .setTotalTimeoutDuration(Duration.ofMillis(7200000L))
                      .build()));

      builder
          .rescheduleClusterMaintenanceOperationSettings()
          .setInitialCallSettings(
              UnaryCallSettings
                  .<RescheduleClusterMaintenanceRequest, OperationSnapshot>
                      newUnaryCallSettingsBuilder()
                  .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_0_codes"))
                  .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_0_params"))
                  .build())
          .setResponseTransformer(
              ProtoOperationTransformers.ResponseTransformer.create(Cluster.class))
          .setMetadataTransformer(ProtoOperationTransformers.MetadataTransformer.create(Any.class))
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
                  .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_0_codes"))
                  .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_0_params"))
                  .build())
          .setResponseTransformer(
              ProtoOperationTransformers.ResponseTransformer.create(Empty.class))
          .setMetadataTransformer(ProtoOperationTransformers.MetadataTransformer.create(Any.class))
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
          .exportBackupOperationSettings()
          .setInitialCallSettings(
              UnaryCallSettings
                  .<ExportBackupRequest, OperationSnapshot>newUnaryCallSettingsBuilder()
                  .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_0_codes"))
                  .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_0_params"))
                  .build())
          .setResponseTransformer(
              ProtoOperationTransformers.ResponseTransformer.create(Backup.class))
          .setMetadataTransformer(ProtoOperationTransformers.MetadataTransformer.create(Any.class))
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
          .backupClusterOperationSettings()
          .setInitialCallSettings(
              UnaryCallSettings
                  .<BackupClusterRequest, OperationSnapshot>newUnaryCallSettingsBuilder()
                  .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_0_codes"))
                  .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_0_params"))
                  .build())
          .setResponseTransformer(
              ProtoOperationTransformers.ResponseTransformer.create(Cluster.class))
          .setMetadataTransformer(ProtoOperationTransformers.MetadataTransformer.create(Any.class))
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
          .addTokenAuthUserOperationSettings()
          .setInitialCallSettings(
              UnaryCallSettings
                  .<AddTokenAuthUserRequest, OperationSnapshot>newUnaryCallSettingsBuilder()
                  .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
                  .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"))
                  .build())
          .setResponseTransformer(
              ProtoOperationTransformers.ResponseTransformer.create(Cluster.class))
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
          .deleteTokenAuthUserOperationSettings()
          .setInitialCallSettings(
              UnaryCallSettings
                  .<DeleteTokenAuthUserRequest, OperationSnapshot>newUnaryCallSettingsBuilder()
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
          .addAuthTokenOperationSettings()
          .setInitialCallSettings(
              UnaryCallSettings
                  .<AddAuthTokenRequest, OperationSnapshot>newUnaryCallSettingsBuilder()
                  .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
                  .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"))
                  .build())
          .setResponseTransformer(
              ProtoOperationTransformers.ResponseTransformer.create(TokenAuthUser.class))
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
          .deleteAuthTokenOperationSettings()
          .setInitialCallSettings(
              UnaryCallSettings
                  .<DeleteAuthTokenRequest, OperationSnapshot>newUnaryCallSettingsBuilder()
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

    /** Returns the builder for the settings used for calls to listClusters. */
    public PagedCallSettings.Builder<
            ListClustersRequest, ListClustersResponse, ListClustersPagedResponse>
        listClustersSettings() {
      return listClustersSettings;
    }

    /** Returns the builder for the settings used for calls to listAclPolicies. */
    public PagedCallSettings.Builder<
            ListAclPoliciesRequest, ListAclPoliciesResponse, ListAclPoliciesPagedResponse>
        listAclPoliciesSettings() {
      return listAclPoliciesSettings;
    }

    /** Returns the builder for the settings used for calls to getCluster. */
    public UnaryCallSettings.Builder<GetClusterRequest, Cluster> getClusterSettings() {
      return getClusterSettings;
    }

    /** Returns the builder for the settings used for calls to getAclPolicy. */
    public UnaryCallSettings.Builder<GetAclPolicyRequest, AclPolicy> getAclPolicySettings() {
      return getAclPolicySettings;
    }

    /** Returns the builder for the settings used for calls to updateCluster. */
    public UnaryCallSettings.Builder<UpdateClusterRequest, Operation> updateClusterSettings() {
      return updateClusterSettings;
    }

    /** Returns the builder for the settings used for calls to updateCluster. */
    public OperationCallSettings.Builder<UpdateClusterRequest, Cluster, Any>
        updateClusterOperationSettings() {
      return updateClusterOperationSettings;
    }

    /** Returns the builder for the settings used for calls to updateAclPolicy. */
    public UnaryCallSettings.Builder<UpdateAclPolicyRequest, Operation> updateAclPolicySettings() {
      return updateAclPolicySettings;
    }

    /** Returns the builder for the settings used for calls to updateAclPolicy. */
    public OperationCallSettings.Builder<UpdateAclPolicyRequest, AclPolicy, OperationMetadata>
        updateAclPolicyOperationSettings() {
      return updateAclPolicyOperationSettings;
    }

    /** Returns the builder for the settings used for calls to deleteCluster. */
    public UnaryCallSettings.Builder<DeleteClusterRequest, Operation> deleteClusterSettings() {
      return deleteClusterSettings;
    }

    /** Returns the builder for the settings used for calls to deleteCluster. */
    public OperationCallSettings.Builder<DeleteClusterRequest, Empty, Any>
        deleteClusterOperationSettings() {
      return deleteClusterOperationSettings;
    }

    /** Returns the builder for the settings used for calls to deleteAclPolicy. */
    public UnaryCallSettings.Builder<DeleteAclPolicyRequest, Operation> deleteAclPolicySettings() {
      return deleteAclPolicySettings;
    }

    /** Returns the builder for the settings used for calls to deleteAclPolicy. */
    public OperationCallSettings.Builder<DeleteAclPolicyRequest, Empty, OperationMetadata>
        deleteAclPolicyOperationSettings() {
      return deleteAclPolicyOperationSettings;
    }

    /** Returns the builder for the settings used for calls to getAclPolicyRevision. */
    public UnaryCallSettings.Builder<GetAclPolicyRevisionRequest, AclPolicyRevision>
        getAclPolicyRevisionSettings() {
      return getAclPolicyRevisionSettings;
    }

    /** Returns the builder for the settings used for calls to listAclPolicyRevisions. */
    public PagedCallSettings.Builder<
            ListAclPolicyRevisionsRequest,
            ListAclPolicyRevisionsResponse,
            ListAclPolicyRevisionsPagedResponse>
        listAclPolicyRevisionsSettings() {
      return listAclPolicyRevisionsSettings;
    }

    /** Returns the builder for the settings used for calls to createCluster. */
    public UnaryCallSettings.Builder<CreateClusterRequest, Operation> createClusterSettings() {
      return createClusterSettings;
    }

    /** Returns the builder for the settings used for calls to createCluster. */
    public OperationCallSettings.Builder<CreateClusterRequest, Cluster, Any>
        createClusterOperationSettings() {
      return createClusterOperationSettings;
    }

    /** Returns the builder for the settings used for calls to createAclPolicy. */
    public UnaryCallSettings.Builder<CreateAclPolicyRequest, AclPolicy> createAclPolicySettings() {
      return createAclPolicySettings;
    }

    /** Returns the builder for the settings used for calls to getClusterCertificateAuthority. */
    public UnaryCallSettings.Builder<GetClusterCertificateAuthorityRequest, CertificateAuthority>
        getClusterCertificateAuthoritySettings() {
      return getClusterCertificateAuthoritySettings;
    }

    /**
     * Returns the builder for the settings used for calls to getSharedRegionalCertificateAuthority.
     */
    public UnaryCallSettings.Builder<
            GetSharedRegionalCertificateAuthorityRequest, SharedRegionalCertificateAuthority>
        getSharedRegionalCertificateAuthoritySettings() {
      return getSharedRegionalCertificateAuthoritySettings;
    }

    /** Returns the builder for the settings used for calls to rescheduleClusterMaintenance. */
    public UnaryCallSettings.Builder<RescheduleClusterMaintenanceRequest, Operation>
        rescheduleClusterMaintenanceSettings() {
      return rescheduleClusterMaintenanceSettings;
    }

    /** Returns the builder for the settings used for calls to rescheduleClusterMaintenance. */
    public OperationCallSettings.Builder<RescheduleClusterMaintenanceRequest, Cluster, Any>
        rescheduleClusterMaintenanceOperationSettings() {
      return rescheduleClusterMaintenanceOperationSettings;
    }

    /** Returns the builder for the settings used for calls to listBackupCollections. */
    public PagedCallSettings.Builder<
            ListBackupCollectionsRequest,
            ListBackupCollectionsResponse,
            ListBackupCollectionsPagedResponse>
        listBackupCollectionsSettings() {
      return listBackupCollectionsSettings;
    }

    /** Returns the builder for the settings used for calls to getBackupCollection. */
    public UnaryCallSettings.Builder<GetBackupCollectionRequest, BackupCollection>
        getBackupCollectionSettings() {
      return getBackupCollectionSettings;
    }

    /** Returns the builder for the settings used for calls to listBackups. */
    public PagedCallSettings.Builder<
            ListBackupsRequest, ListBackupsResponse, ListBackupsPagedResponse>
        listBackupsSettings() {
      return listBackupsSettings;
    }

    /** Returns the builder for the settings used for calls to getBackup. */
    public UnaryCallSettings.Builder<GetBackupRequest, Backup> getBackupSettings() {
      return getBackupSettings;
    }

    /** Returns the builder for the settings used for calls to deleteBackup. */
    public UnaryCallSettings.Builder<DeleteBackupRequest, Operation> deleteBackupSettings() {
      return deleteBackupSettings;
    }

    /** Returns the builder for the settings used for calls to deleteBackup. */
    public OperationCallSettings.Builder<DeleteBackupRequest, Empty, Any>
        deleteBackupOperationSettings() {
      return deleteBackupOperationSettings;
    }

    /** Returns the builder for the settings used for calls to exportBackup. */
    public UnaryCallSettings.Builder<ExportBackupRequest, Operation> exportBackupSettings() {
      return exportBackupSettings;
    }

    /** Returns the builder for the settings used for calls to exportBackup. */
    public OperationCallSettings.Builder<ExportBackupRequest, Backup, Any>
        exportBackupOperationSettings() {
      return exportBackupOperationSettings;
    }

    /** Returns the builder for the settings used for calls to backupCluster. */
    public UnaryCallSettings.Builder<BackupClusterRequest, Operation> backupClusterSettings() {
      return backupClusterSettings;
    }

    /** Returns the builder for the settings used for calls to backupCluster. */
    public OperationCallSettings.Builder<BackupClusterRequest, Cluster, Any>
        backupClusterOperationSettings() {
      return backupClusterOperationSettings;
    }

    /** Returns the builder for the settings used for calls to listTokenAuthUsers. */
    public PagedCallSettings.Builder<
            ListTokenAuthUsersRequest, ListTokenAuthUsersResponse, ListTokenAuthUsersPagedResponse>
        listTokenAuthUsersSettings() {
      return listTokenAuthUsersSettings;
    }

    /** Returns the builder for the settings used for calls to getTokenAuthUser. */
    public UnaryCallSettings.Builder<GetTokenAuthUserRequest, TokenAuthUser>
        getTokenAuthUserSettings() {
      return getTokenAuthUserSettings;
    }

    /** Returns the builder for the settings used for calls to listAuthTokens. */
    public PagedCallSettings.Builder<
            ListAuthTokensRequest, ListAuthTokensResponse, ListAuthTokensPagedResponse>
        listAuthTokensSettings() {
      return listAuthTokensSettings;
    }

    /** Returns the builder for the settings used for calls to getAuthToken. */
    public UnaryCallSettings.Builder<GetAuthTokenRequest, AuthToken> getAuthTokenSettings() {
      return getAuthTokenSettings;
    }

    /** Returns the builder for the settings used for calls to addTokenAuthUser. */
    public UnaryCallSettings.Builder<AddTokenAuthUserRequest, Operation>
        addTokenAuthUserSettings() {
      return addTokenAuthUserSettings;
    }

    /** Returns the builder for the settings used for calls to addTokenAuthUser. */
    public OperationCallSettings.Builder<AddTokenAuthUserRequest, Cluster, OperationMetadata>
        addTokenAuthUserOperationSettings() {
      return addTokenAuthUserOperationSettings;
    }

    /** Returns the builder for the settings used for calls to deleteTokenAuthUser. */
    public UnaryCallSettings.Builder<DeleteTokenAuthUserRequest, Operation>
        deleteTokenAuthUserSettings() {
      return deleteTokenAuthUserSettings;
    }

    /** Returns the builder for the settings used for calls to deleteTokenAuthUser. */
    public OperationCallSettings.Builder<DeleteTokenAuthUserRequest, Empty, OperationMetadata>
        deleteTokenAuthUserOperationSettings() {
      return deleteTokenAuthUserOperationSettings;
    }

    /** Returns the builder for the settings used for calls to addAuthToken. */
    public UnaryCallSettings.Builder<AddAuthTokenRequest, Operation> addAuthTokenSettings() {
      return addAuthTokenSettings;
    }

    /** Returns the builder for the settings used for calls to addAuthToken. */
    public OperationCallSettings.Builder<AddAuthTokenRequest, TokenAuthUser, OperationMetadata>
        addAuthTokenOperationSettings() {
      return addAuthTokenOperationSettings;
    }

    /** Returns the builder for the settings used for calls to deleteAuthToken. */
    public UnaryCallSettings.Builder<DeleteAuthTokenRequest, Operation> deleteAuthTokenSettings() {
      return deleteAuthTokenSettings;
    }

    /** Returns the builder for the settings used for calls to deleteAuthToken. */
    public OperationCallSettings.Builder<DeleteAuthTokenRequest, Empty, OperationMetadata>
        deleteAuthTokenOperationSettings() {
      return deleteAuthTokenOperationSettings;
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
    public CloudRedisClusterStubSettings build() throws IOException {
      return new CloudRedisClusterStubSettings(this);
    }
  }
}

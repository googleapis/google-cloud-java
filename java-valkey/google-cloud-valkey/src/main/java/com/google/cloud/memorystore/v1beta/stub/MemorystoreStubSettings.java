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

package com.google.cloud.memorystore.v1beta.stub;

import static com.google.cloud.memorystore.v1beta.MemorystoreClient.ListAclPoliciesPagedResponse;
import static com.google.cloud.memorystore.v1beta.MemorystoreClient.ListAclPolicyRevisionsPagedResponse;
import static com.google.cloud.memorystore.v1beta.MemorystoreClient.ListAuthTokensPagedResponse;
import static com.google.cloud.memorystore.v1beta.MemorystoreClient.ListBackupCollectionsPagedResponse;
import static com.google.cloud.memorystore.v1beta.MemorystoreClient.ListBackupsPagedResponse;
import static com.google.cloud.memorystore.v1beta.MemorystoreClient.ListInstancesPagedResponse;
import static com.google.cloud.memorystore.v1beta.MemorystoreClient.ListLocationsPagedResponse;
import static com.google.cloud.memorystore.v1beta.MemorystoreClient.ListTokenAuthUsersPagedResponse;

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
import com.google.cloud.memorystore.v1beta.AclPolicy;
import com.google.cloud.memorystore.v1beta.AclPolicyRevision;
import com.google.cloud.memorystore.v1beta.AddAuthTokenRequest;
import com.google.cloud.memorystore.v1beta.AddTokenAuthUserRequest;
import com.google.cloud.memorystore.v1beta.AuthToken;
import com.google.cloud.memorystore.v1beta.Backup;
import com.google.cloud.memorystore.v1beta.BackupCollection;
import com.google.cloud.memorystore.v1beta.BackupInstanceRequest;
import com.google.cloud.memorystore.v1beta.CertificateAuthority;
import com.google.cloud.memorystore.v1beta.CreateAclPolicyRequest;
import com.google.cloud.memorystore.v1beta.CreateInstanceRequest;
import com.google.cloud.memorystore.v1beta.DeleteAclPolicyRequest;
import com.google.cloud.memorystore.v1beta.DeleteAuthTokenRequest;
import com.google.cloud.memorystore.v1beta.DeleteBackupRequest;
import com.google.cloud.memorystore.v1beta.DeleteInstanceRequest;
import com.google.cloud.memorystore.v1beta.DeleteTokenAuthUserRequest;
import com.google.cloud.memorystore.v1beta.ExportBackupRequest;
import com.google.cloud.memorystore.v1beta.FinishMigrationRequest;
import com.google.cloud.memorystore.v1beta.GetAclPolicyRequest;
import com.google.cloud.memorystore.v1beta.GetAclPolicyRevisionRequest;
import com.google.cloud.memorystore.v1beta.GetAuthTokenRequest;
import com.google.cloud.memorystore.v1beta.GetBackupCollectionRequest;
import com.google.cloud.memorystore.v1beta.GetBackupRequest;
import com.google.cloud.memorystore.v1beta.GetCertificateAuthorityRequest;
import com.google.cloud.memorystore.v1beta.GetInstanceRequest;
import com.google.cloud.memorystore.v1beta.GetSharedRegionalCertificateAuthorityRequest;
import com.google.cloud.memorystore.v1beta.GetTokenAuthUserRequest;
import com.google.cloud.memorystore.v1beta.Instance;
import com.google.cloud.memorystore.v1beta.ListAclPoliciesRequest;
import com.google.cloud.memorystore.v1beta.ListAclPoliciesResponse;
import com.google.cloud.memorystore.v1beta.ListAclPolicyRevisionsRequest;
import com.google.cloud.memorystore.v1beta.ListAclPolicyRevisionsResponse;
import com.google.cloud.memorystore.v1beta.ListAuthTokensRequest;
import com.google.cloud.memorystore.v1beta.ListAuthTokensResponse;
import com.google.cloud.memorystore.v1beta.ListBackupCollectionsRequest;
import com.google.cloud.memorystore.v1beta.ListBackupCollectionsResponse;
import com.google.cloud.memorystore.v1beta.ListBackupsRequest;
import com.google.cloud.memorystore.v1beta.ListBackupsResponse;
import com.google.cloud.memorystore.v1beta.ListInstancesRequest;
import com.google.cloud.memorystore.v1beta.ListInstancesResponse;
import com.google.cloud.memorystore.v1beta.ListTokenAuthUsersRequest;
import com.google.cloud.memorystore.v1beta.ListTokenAuthUsersResponse;
import com.google.cloud.memorystore.v1beta.OperationMetadata;
import com.google.cloud.memorystore.v1beta.RescheduleMaintenanceRequest;
import com.google.cloud.memorystore.v1beta.SharedRegionalCertificateAuthority;
import com.google.cloud.memorystore.v1beta.StartMigrationRequest;
import com.google.cloud.memorystore.v1beta.TokenAuthUser;
import com.google.cloud.memorystore.v1beta.UpdateAclPolicyRequest;
import com.google.cloud.memorystore.v1beta.UpdateInstanceRequest;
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
 * Settings class to configure an instance of {@link MemorystoreStub}.
 *
 * <p>The default instance has everything set to sensible defaults:
 *
 * <ul>
 *   <li>The default service address (memorystore.googleapis.com) and default port (443) are used.
 *   <li>Credentials are acquired automatically through Application Default Credentials.
 *   <li>Retries are configured for idempotent methods but not for non-idempotent methods.
 * </ul>
 *
 * <p>The builder of this class is recursive, so contained classes are themselves builders. When
 * build() is called, the tree of builders is called to create the complete settings object.
 *
 * <p>For example, to set the <a
 * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.retrying.RetrySettings">RetrySettings</a>
 * of getAclPolicy:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * MemorystoreStubSettings.Builder memorystoreSettingsBuilder =
 *     MemorystoreStubSettings.newBuilder();
 * memorystoreSettingsBuilder
 *     .getAclPolicySettings()
 *     .setRetrySettings(
 *         memorystoreSettingsBuilder
 *             .getAclPolicySettings()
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
 * MemorystoreStubSettings memorystoreSettings = memorystoreSettingsBuilder.build();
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
 * createInstance:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * MemorystoreStubSettings.Builder memorystoreSettingsBuilder =
 *     MemorystoreStubSettings.newBuilder();
 * TimedRetryAlgorithm timedRetryAlgorithm =
 *     OperationalTimedPollAlgorithm.create(
 *         RetrySettings.newBuilder()
 *             .setInitialRetryDelayDuration(Duration.ofMillis(500))
 *             .setRetryDelayMultiplier(1.5)
 *             .setMaxRetryDelayDuration(Duration.ofMillis(5000))
 *             .setTotalTimeoutDuration(Duration.ofHours(24))
 *             .build());
 * memorystoreSettingsBuilder
 *     .createClusterOperationSettings()
 *     .setPollingAlgorithm(timedRetryAlgorithm)
 *     .build();
 * }</pre>
 */
@NullMarked
@BetaApi
@Generated("by gapic-generator-java")
@SuppressWarnings("CanonicalDuration")
public class MemorystoreStubSettings extends StubSettings<MemorystoreStubSettings> {
  /** The default scopes of the service. */
  private static final ImmutableList<String> DEFAULT_SERVICE_SCOPES =
      ImmutableList.<String>builder()
          .add("https://www.googleapis.com/auth/cloud-platform")
          .add("https://www.googleapis.com/auth/memorystore.read-only")
          .add("https://www.googleapis.com/auth/memorystore.read-write")
          .build();

  private final PagedCallSettings<
          ListAclPoliciesRequest, ListAclPoliciesResponse, ListAclPoliciesPagedResponse>
      listAclPoliciesSettings;
  private final PagedCallSettings<
          ListInstancesRequest, ListInstancesResponse, ListInstancesPagedResponse>
      listInstancesSettings;
  private final UnaryCallSettings<GetAclPolicyRequest, AclPolicy> getAclPolicySettings;
  private final UnaryCallSettings<GetInstanceRequest, Instance> getInstanceSettings;
  private final UnaryCallSettings<CreateAclPolicyRequest, AclPolicy> createAclPolicySettings;
  private final UnaryCallSettings<CreateInstanceRequest, Operation> createInstanceSettings;
  private final OperationCallSettings<CreateInstanceRequest, Instance, OperationMetadata>
      createInstanceOperationSettings;
  private final UnaryCallSettings<UpdateAclPolicyRequest, Operation> updateAclPolicySettings;
  private final OperationCallSettings<UpdateAclPolicyRequest, AclPolicy, OperationMetadata>
      updateAclPolicyOperationSettings;
  private final UnaryCallSettings<UpdateInstanceRequest, Operation> updateInstanceSettings;
  private final OperationCallSettings<UpdateInstanceRequest, Instance, OperationMetadata>
      updateInstanceOperationSettings;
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
  private final UnaryCallSettings<DeleteInstanceRequest, Operation> deleteInstanceSettings;
  private final OperationCallSettings<DeleteInstanceRequest, Empty, OperationMetadata>
      deleteInstanceOperationSettings;
  private final UnaryCallSettings<GetCertificateAuthorityRequest, CertificateAuthority>
      getCertificateAuthoritySettings;
  private final UnaryCallSettings<
          GetSharedRegionalCertificateAuthorityRequest, SharedRegionalCertificateAuthority>
      getSharedRegionalCertificateAuthoritySettings;
  private final UnaryCallSettings<RescheduleMaintenanceRequest, Operation>
      rescheduleMaintenanceSettings;
  private final OperationCallSettings<RescheduleMaintenanceRequest, Instance, OperationMetadata>
      rescheduleMaintenanceOperationSettings;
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
  private final OperationCallSettings<DeleteBackupRequest, Empty, OperationMetadata>
      deleteBackupOperationSettings;
  private final UnaryCallSettings<ExportBackupRequest, Operation> exportBackupSettings;
  private final OperationCallSettings<ExportBackupRequest, Backup, OperationMetadata>
      exportBackupOperationSettings;
  private final UnaryCallSettings<BackupInstanceRequest, Operation> backupInstanceSettings;
  private final OperationCallSettings<BackupInstanceRequest, Instance, OperationMetadata>
      backupInstanceOperationSettings;
  private final UnaryCallSettings<StartMigrationRequest, Operation> startMigrationSettings;
  private final OperationCallSettings<StartMigrationRequest, Instance, OperationMetadata>
      startMigrationOperationSettings;
  private final UnaryCallSettings<FinishMigrationRequest, Operation> finishMigrationSettings;
  private final OperationCallSettings<FinishMigrationRequest, Instance, OperationMetadata>
      finishMigrationOperationSettings;
  private final PagedCallSettings<
          ListTokenAuthUsersRequest, ListTokenAuthUsersResponse, ListTokenAuthUsersPagedResponse>
      listTokenAuthUsersSettings;
  private final UnaryCallSettings<GetTokenAuthUserRequest, TokenAuthUser> getTokenAuthUserSettings;
  private final PagedCallSettings<
          ListAuthTokensRequest, ListAuthTokensResponse, ListAuthTokensPagedResponse>
      listAuthTokensSettings;
  private final UnaryCallSettings<GetAuthTokenRequest, AuthToken> getAuthTokenSettings;
  private final UnaryCallSettings<AddTokenAuthUserRequest, Operation> addTokenAuthUserSettings;
  private final OperationCallSettings<AddTokenAuthUserRequest, Instance, OperationMetadata>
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

  private static final PagedListDescriptor<ListInstancesRequest, ListInstancesResponse, Instance>
      LIST_INSTANCES_PAGE_STR_DESC =
          new PagedListDescriptor<ListInstancesRequest, ListInstancesResponse, Instance>() {
            @Override
            public String emptyToken() {
              return "";
            }

            @Override
            public ListInstancesRequest injectToken(ListInstancesRequest payload, String token) {
              return ListInstancesRequest.newBuilder(payload).setPageToken(token).build();
            }

            @Override
            public ListInstancesRequest injectPageSize(ListInstancesRequest payload, int pageSize) {
              return ListInstancesRequest.newBuilder(payload).setPageSize(pageSize).build();
            }

            @Override
            public Integer extractPageSize(ListInstancesRequest payload) {
              return payload.getPageSize();
            }

            @Override
            public String extractNextToken(ListInstancesResponse payload) {
              return payload.getNextPageToken();
            }

            @Override
            public Iterable<Instance> extractResources(ListInstancesResponse payload) {
              return payload.getInstancesList();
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
          ListInstancesRequest, ListInstancesResponse, ListInstancesPagedResponse>
      LIST_INSTANCES_PAGE_STR_FACT =
          new PagedListResponseFactory<
              ListInstancesRequest, ListInstancesResponse, ListInstancesPagedResponse>() {
            @Override
            public ApiFuture<ListInstancesPagedResponse> getFuturePagedResponse(
                UnaryCallable<ListInstancesRequest, ListInstancesResponse> callable,
                ListInstancesRequest request,
                ApiCallContext context,
                ApiFuture<ListInstancesResponse> futureResponse) {
              PageContext<ListInstancesRequest, ListInstancesResponse, Instance> pageContext =
                  PageContext.create(callable, LIST_INSTANCES_PAGE_STR_DESC, request, context);
              return ListInstancesPagedResponse.createAsync(pageContext, futureResponse);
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

  /** Returns the object with the settings used for calls to listAclPolicies. */
  public PagedCallSettings<
          ListAclPoliciesRequest, ListAclPoliciesResponse, ListAclPoliciesPagedResponse>
      listAclPoliciesSettings() {
    return listAclPoliciesSettings;
  }

  /** Returns the object with the settings used for calls to listInstances. */
  public PagedCallSettings<ListInstancesRequest, ListInstancesResponse, ListInstancesPagedResponse>
      listInstancesSettings() {
    return listInstancesSettings;
  }

  /** Returns the object with the settings used for calls to getAclPolicy. */
  public UnaryCallSettings<GetAclPolicyRequest, AclPolicy> getAclPolicySettings() {
    return getAclPolicySettings;
  }

  /** Returns the object with the settings used for calls to getInstance. */
  public UnaryCallSettings<GetInstanceRequest, Instance> getInstanceSettings() {
    return getInstanceSettings;
  }

  /** Returns the object with the settings used for calls to createAclPolicy. */
  public UnaryCallSettings<CreateAclPolicyRequest, AclPolicy> createAclPolicySettings() {
    return createAclPolicySettings;
  }

  /** Returns the object with the settings used for calls to createInstance. */
  public UnaryCallSettings<CreateInstanceRequest, Operation> createInstanceSettings() {
    return createInstanceSettings;
  }

  /** Returns the object with the settings used for calls to createInstance. */
  public OperationCallSettings<CreateInstanceRequest, Instance, OperationMetadata>
      createInstanceOperationSettings() {
    return createInstanceOperationSettings;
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

  /** Returns the object with the settings used for calls to updateInstance. */
  public UnaryCallSettings<UpdateInstanceRequest, Operation> updateInstanceSettings() {
    return updateInstanceSettings;
  }

  /** Returns the object with the settings used for calls to updateInstance. */
  public OperationCallSettings<UpdateInstanceRequest, Instance, OperationMetadata>
      updateInstanceOperationSettings() {
    return updateInstanceOperationSettings;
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

  /** Returns the object with the settings used for calls to deleteInstance. */
  public UnaryCallSettings<DeleteInstanceRequest, Operation> deleteInstanceSettings() {
    return deleteInstanceSettings;
  }

  /** Returns the object with the settings used for calls to deleteInstance. */
  public OperationCallSettings<DeleteInstanceRequest, Empty, OperationMetadata>
      deleteInstanceOperationSettings() {
    return deleteInstanceOperationSettings;
  }

  /** Returns the object with the settings used for calls to getCertificateAuthority. */
  public UnaryCallSettings<GetCertificateAuthorityRequest, CertificateAuthority>
      getCertificateAuthoritySettings() {
    return getCertificateAuthoritySettings;
  }

  /**
   * Returns the object with the settings used for calls to getSharedRegionalCertificateAuthority.
   */
  public UnaryCallSettings<
          GetSharedRegionalCertificateAuthorityRequest, SharedRegionalCertificateAuthority>
      getSharedRegionalCertificateAuthoritySettings() {
    return getSharedRegionalCertificateAuthoritySettings;
  }

  /** Returns the object with the settings used for calls to rescheduleMaintenance. */
  public UnaryCallSettings<RescheduleMaintenanceRequest, Operation>
      rescheduleMaintenanceSettings() {
    return rescheduleMaintenanceSettings;
  }

  /** Returns the object with the settings used for calls to rescheduleMaintenance. */
  public OperationCallSettings<RescheduleMaintenanceRequest, Instance, OperationMetadata>
      rescheduleMaintenanceOperationSettings() {
    return rescheduleMaintenanceOperationSettings;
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
  public OperationCallSettings<DeleteBackupRequest, Empty, OperationMetadata>
      deleteBackupOperationSettings() {
    return deleteBackupOperationSettings;
  }

  /** Returns the object with the settings used for calls to exportBackup. */
  public UnaryCallSettings<ExportBackupRequest, Operation> exportBackupSettings() {
    return exportBackupSettings;
  }

  /** Returns the object with the settings used for calls to exportBackup. */
  public OperationCallSettings<ExportBackupRequest, Backup, OperationMetadata>
      exportBackupOperationSettings() {
    return exportBackupOperationSettings;
  }

  /** Returns the object with the settings used for calls to backupInstance. */
  public UnaryCallSettings<BackupInstanceRequest, Operation> backupInstanceSettings() {
    return backupInstanceSettings;
  }

  /** Returns the object with the settings used for calls to backupInstance. */
  public OperationCallSettings<BackupInstanceRequest, Instance, OperationMetadata>
      backupInstanceOperationSettings() {
    return backupInstanceOperationSettings;
  }

  /** Returns the object with the settings used for calls to startMigration. */
  public UnaryCallSettings<StartMigrationRequest, Operation> startMigrationSettings() {
    return startMigrationSettings;
  }

  /** Returns the object with the settings used for calls to startMigration. */
  public OperationCallSettings<StartMigrationRequest, Instance, OperationMetadata>
      startMigrationOperationSettings() {
    return startMigrationOperationSettings;
  }

  /** Returns the object with the settings used for calls to finishMigration. */
  public UnaryCallSettings<FinishMigrationRequest, Operation> finishMigrationSettings() {
    return finishMigrationSettings;
  }

  /** Returns the object with the settings used for calls to finishMigration. */
  public OperationCallSettings<FinishMigrationRequest, Instance, OperationMetadata>
      finishMigrationOperationSettings() {
    return finishMigrationOperationSettings;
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
  public OperationCallSettings<AddTokenAuthUserRequest, Instance, OperationMetadata>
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

  public MemorystoreStub createStub() throws IOException {
    if (getTransportChannelProvider()
        .getTransportName()
        .equals(GrpcTransportChannel.getGrpcTransportName())) {
      return GrpcMemorystoreStub.create(this);
    }
    if (getTransportChannelProvider()
        .getTransportName()
        .equals(HttpJsonTransportChannel.getHttpJsonTransportName())) {
      return HttpJsonMemorystoreStub.create(this);
    }
    throw new UnsupportedOperationException(
        String.format(
            "Transport not supported: %s", getTransportChannelProvider().getTransportName()));
  }

  /** Returns the default service name. */
  @Override
  public String getServiceName() {
    return "memorystore";
  }

  /** Returns a builder for the default ExecutorProvider for this service. */
  public static InstantiatingExecutorProvider.Builder defaultExecutorProviderBuilder() {
    return InstantiatingExecutorProvider.newBuilder();
  }

  /** Returns the default service endpoint. */
  @ObsoleteApi("Use getEndpoint() instead")
  public static String getDefaultEndpoint() {
    return "memorystore.googleapis.com:443";
  }

  /** Returns the default mTLS service endpoint. */
  public static String getDefaultMtlsEndpoint() {
    return "memorystore.mtls.googleapis.com:443";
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
            "gapic", GaxProperties.getLibraryVersion(MemorystoreStubSettings.class))
        .setTransportToken(
            GaxGrpcProperties.getGrpcTokenName(), GaxGrpcProperties.getGrpcVersion());
  }

  public static ApiClientHeaderProvider.Builder defaultHttpJsonApiClientHeaderProviderBuilder() {
    return ApiClientHeaderProvider.newBuilder()
        .setGeneratedLibToken(
            "gapic", GaxProperties.getLibraryVersion(MemorystoreStubSettings.class))
        .setTransportToken(
            GaxHttpJsonProperties.getHttpJsonTokenName(),
            GaxHttpJsonProperties.getHttpJsonVersion());
  }

  public static ApiClientHeaderProvider.Builder defaultApiClientHeaderProviderBuilder() {
    return MemorystoreStubSettings.defaultGrpcApiClientHeaderProviderBuilder();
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

  protected MemorystoreStubSettings(Builder settingsBuilder) throws IOException {
    super(settingsBuilder);

    listAclPoliciesSettings = settingsBuilder.listAclPoliciesSettings().build();
    listInstancesSettings = settingsBuilder.listInstancesSettings().build();
    getAclPolicySettings = settingsBuilder.getAclPolicySettings().build();
    getInstanceSettings = settingsBuilder.getInstanceSettings().build();
    createAclPolicySettings = settingsBuilder.createAclPolicySettings().build();
    createInstanceSettings = settingsBuilder.createInstanceSettings().build();
    createInstanceOperationSettings = settingsBuilder.createInstanceOperationSettings().build();
    updateAclPolicySettings = settingsBuilder.updateAclPolicySettings().build();
    updateAclPolicyOperationSettings = settingsBuilder.updateAclPolicyOperationSettings().build();
    updateInstanceSettings = settingsBuilder.updateInstanceSettings().build();
    updateInstanceOperationSettings = settingsBuilder.updateInstanceOperationSettings().build();
    deleteAclPolicySettings = settingsBuilder.deleteAclPolicySettings().build();
    deleteAclPolicyOperationSettings = settingsBuilder.deleteAclPolicyOperationSettings().build();
    getAclPolicyRevisionSettings = settingsBuilder.getAclPolicyRevisionSettings().build();
    listAclPolicyRevisionsSettings = settingsBuilder.listAclPolicyRevisionsSettings().build();
    deleteInstanceSettings = settingsBuilder.deleteInstanceSettings().build();
    deleteInstanceOperationSettings = settingsBuilder.deleteInstanceOperationSettings().build();
    getCertificateAuthoritySettings = settingsBuilder.getCertificateAuthoritySettings().build();
    getSharedRegionalCertificateAuthoritySettings =
        settingsBuilder.getSharedRegionalCertificateAuthoritySettings().build();
    rescheduleMaintenanceSettings = settingsBuilder.rescheduleMaintenanceSettings().build();
    rescheduleMaintenanceOperationSettings =
        settingsBuilder.rescheduleMaintenanceOperationSettings().build();
    listBackupCollectionsSettings = settingsBuilder.listBackupCollectionsSettings().build();
    getBackupCollectionSettings = settingsBuilder.getBackupCollectionSettings().build();
    listBackupsSettings = settingsBuilder.listBackupsSettings().build();
    getBackupSettings = settingsBuilder.getBackupSettings().build();
    deleteBackupSettings = settingsBuilder.deleteBackupSettings().build();
    deleteBackupOperationSettings = settingsBuilder.deleteBackupOperationSettings().build();
    exportBackupSettings = settingsBuilder.exportBackupSettings().build();
    exportBackupOperationSettings = settingsBuilder.exportBackupOperationSettings().build();
    backupInstanceSettings = settingsBuilder.backupInstanceSettings().build();
    backupInstanceOperationSettings = settingsBuilder.backupInstanceOperationSettings().build();
    startMigrationSettings = settingsBuilder.startMigrationSettings().build();
    startMigrationOperationSettings = settingsBuilder.startMigrationOperationSettings().build();
    finishMigrationSettings = settingsBuilder.finishMigrationSettings().build();
    finishMigrationOperationSettings = settingsBuilder.finishMigrationOperationSettings().build();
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
        .setArtifactName("com.google.cloud:google-cloud-valkey")
        .setRepository("googleapis/google-cloud-java")
        .setVersion(Version.VERSION)
        .build();
  }

  /** Builder for MemorystoreStubSettings. */
  public static class Builder extends StubSettings.Builder<MemorystoreStubSettings, Builder> {
    private final ImmutableList<UnaryCallSettings.Builder<?, ?>> unaryMethodSettingsBuilders;
    private final PagedCallSettings.Builder<
            ListAclPoliciesRequest, ListAclPoliciesResponse, ListAclPoliciesPagedResponse>
        listAclPoliciesSettings;
    private final PagedCallSettings.Builder<
            ListInstancesRequest, ListInstancesResponse, ListInstancesPagedResponse>
        listInstancesSettings;
    private final UnaryCallSettings.Builder<GetAclPolicyRequest, AclPolicy> getAclPolicySettings;
    private final UnaryCallSettings.Builder<GetInstanceRequest, Instance> getInstanceSettings;
    private final UnaryCallSettings.Builder<CreateAclPolicyRequest, AclPolicy>
        createAclPolicySettings;
    private final UnaryCallSettings.Builder<CreateInstanceRequest, Operation>
        createInstanceSettings;
    private final OperationCallSettings.Builder<CreateInstanceRequest, Instance, OperationMetadata>
        createInstanceOperationSettings;
    private final UnaryCallSettings.Builder<UpdateAclPolicyRequest, Operation>
        updateAclPolicySettings;
    private final OperationCallSettings.Builder<
            UpdateAclPolicyRequest, AclPolicy, OperationMetadata>
        updateAclPolicyOperationSettings;
    private final UnaryCallSettings.Builder<UpdateInstanceRequest, Operation>
        updateInstanceSettings;
    private final OperationCallSettings.Builder<UpdateInstanceRequest, Instance, OperationMetadata>
        updateInstanceOperationSettings;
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
    private final UnaryCallSettings.Builder<DeleteInstanceRequest, Operation>
        deleteInstanceSettings;
    private final OperationCallSettings.Builder<DeleteInstanceRequest, Empty, OperationMetadata>
        deleteInstanceOperationSettings;
    private final UnaryCallSettings.Builder<GetCertificateAuthorityRequest, CertificateAuthority>
        getCertificateAuthoritySettings;
    private final UnaryCallSettings.Builder<
            GetSharedRegionalCertificateAuthorityRequest, SharedRegionalCertificateAuthority>
        getSharedRegionalCertificateAuthoritySettings;
    private final UnaryCallSettings.Builder<RescheduleMaintenanceRequest, Operation>
        rescheduleMaintenanceSettings;
    private final OperationCallSettings.Builder<
            RescheduleMaintenanceRequest, Instance, OperationMetadata>
        rescheduleMaintenanceOperationSettings;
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
    private final OperationCallSettings.Builder<DeleteBackupRequest, Empty, OperationMetadata>
        deleteBackupOperationSettings;
    private final UnaryCallSettings.Builder<ExportBackupRequest, Operation> exportBackupSettings;
    private final OperationCallSettings.Builder<ExportBackupRequest, Backup, OperationMetadata>
        exportBackupOperationSettings;
    private final UnaryCallSettings.Builder<BackupInstanceRequest, Operation>
        backupInstanceSettings;
    private final OperationCallSettings.Builder<BackupInstanceRequest, Instance, OperationMetadata>
        backupInstanceOperationSettings;
    private final UnaryCallSettings.Builder<StartMigrationRequest, Operation>
        startMigrationSettings;
    private final OperationCallSettings.Builder<StartMigrationRequest, Instance, OperationMetadata>
        startMigrationOperationSettings;
    private final UnaryCallSettings.Builder<FinishMigrationRequest, Operation>
        finishMigrationSettings;
    private final OperationCallSettings.Builder<FinishMigrationRequest, Instance, OperationMetadata>
        finishMigrationOperationSettings;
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
    private final OperationCallSettings.Builder<
            AddTokenAuthUserRequest, Instance, OperationMetadata>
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
              .setInitialRpcTimeoutDuration(Duration.ofMillis(600000L))
              .setRpcTimeoutMultiplier(1.0)
              .setMaxRpcTimeoutDuration(Duration.ofMillis(600000L))
              .setTotalTimeoutDuration(Duration.ofMillis(600000L))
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

      listAclPoliciesSettings = PagedCallSettings.newBuilder(LIST_ACL_POLICIES_PAGE_STR_FACT);
      listInstancesSettings = PagedCallSettings.newBuilder(LIST_INSTANCES_PAGE_STR_FACT);
      getAclPolicySettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      getInstanceSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      createAclPolicySettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      createInstanceSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      createInstanceOperationSettings = OperationCallSettings.newBuilder();
      updateAclPolicySettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      updateAclPolicyOperationSettings = OperationCallSettings.newBuilder();
      updateInstanceSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      updateInstanceOperationSettings = OperationCallSettings.newBuilder();
      deleteAclPolicySettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      deleteAclPolicyOperationSettings = OperationCallSettings.newBuilder();
      getAclPolicyRevisionSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      listAclPolicyRevisionsSettings =
          PagedCallSettings.newBuilder(LIST_ACL_POLICY_REVISIONS_PAGE_STR_FACT);
      deleteInstanceSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      deleteInstanceOperationSettings = OperationCallSettings.newBuilder();
      getCertificateAuthoritySettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      getSharedRegionalCertificateAuthoritySettings =
          UnaryCallSettings.newUnaryCallSettingsBuilder();
      rescheduleMaintenanceSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      rescheduleMaintenanceOperationSettings = OperationCallSettings.newBuilder();
      listBackupCollectionsSettings =
          PagedCallSettings.newBuilder(LIST_BACKUP_COLLECTIONS_PAGE_STR_FACT);
      getBackupCollectionSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      listBackupsSettings = PagedCallSettings.newBuilder(LIST_BACKUPS_PAGE_STR_FACT);
      getBackupSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      deleteBackupSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      deleteBackupOperationSettings = OperationCallSettings.newBuilder();
      exportBackupSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      exportBackupOperationSettings = OperationCallSettings.newBuilder();
      backupInstanceSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      backupInstanceOperationSettings = OperationCallSettings.newBuilder();
      startMigrationSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      startMigrationOperationSettings = OperationCallSettings.newBuilder();
      finishMigrationSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      finishMigrationOperationSettings = OperationCallSettings.newBuilder();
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
              listAclPoliciesSettings,
              listInstancesSettings,
              getAclPolicySettings,
              getInstanceSettings,
              createAclPolicySettings,
              createInstanceSettings,
              updateAclPolicySettings,
              updateInstanceSettings,
              deleteAclPolicySettings,
              getAclPolicyRevisionSettings,
              listAclPolicyRevisionsSettings,
              deleteInstanceSettings,
              getCertificateAuthoritySettings,
              getSharedRegionalCertificateAuthoritySettings,
              rescheduleMaintenanceSettings,
              listBackupCollectionsSettings,
              getBackupCollectionSettings,
              listBackupsSettings,
              getBackupSettings,
              deleteBackupSettings,
              exportBackupSettings,
              backupInstanceSettings,
              startMigrationSettings,
              finishMigrationSettings,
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

    protected Builder(MemorystoreStubSettings settings) {
      super(settings);

      listAclPoliciesSettings = settings.listAclPoliciesSettings.toBuilder();
      listInstancesSettings = settings.listInstancesSettings.toBuilder();
      getAclPolicySettings = settings.getAclPolicySettings.toBuilder();
      getInstanceSettings = settings.getInstanceSettings.toBuilder();
      createAclPolicySettings = settings.createAclPolicySettings.toBuilder();
      createInstanceSettings = settings.createInstanceSettings.toBuilder();
      createInstanceOperationSettings = settings.createInstanceOperationSettings.toBuilder();
      updateAclPolicySettings = settings.updateAclPolicySettings.toBuilder();
      updateAclPolicyOperationSettings = settings.updateAclPolicyOperationSettings.toBuilder();
      updateInstanceSettings = settings.updateInstanceSettings.toBuilder();
      updateInstanceOperationSettings = settings.updateInstanceOperationSettings.toBuilder();
      deleteAclPolicySettings = settings.deleteAclPolicySettings.toBuilder();
      deleteAclPolicyOperationSettings = settings.deleteAclPolicyOperationSettings.toBuilder();
      getAclPolicyRevisionSettings = settings.getAclPolicyRevisionSettings.toBuilder();
      listAclPolicyRevisionsSettings = settings.listAclPolicyRevisionsSettings.toBuilder();
      deleteInstanceSettings = settings.deleteInstanceSettings.toBuilder();
      deleteInstanceOperationSettings = settings.deleteInstanceOperationSettings.toBuilder();
      getCertificateAuthoritySettings = settings.getCertificateAuthoritySettings.toBuilder();
      getSharedRegionalCertificateAuthoritySettings =
          settings.getSharedRegionalCertificateAuthoritySettings.toBuilder();
      rescheduleMaintenanceSettings = settings.rescheduleMaintenanceSettings.toBuilder();
      rescheduleMaintenanceOperationSettings =
          settings.rescheduleMaintenanceOperationSettings.toBuilder();
      listBackupCollectionsSettings = settings.listBackupCollectionsSettings.toBuilder();
      getBackupCollectionSettings = settings.getBackupCollectionSettings.toBuilder();
      listBackupsSettings = settings.listBackupsSettings.toBuilder();
      getBackupSettings = settings.getBackupSettings.toBuilder();
      deleteBackupSettings = settings.deleteBackupSettings.toBuilder();
      deleteBackupOperationSettings = settings.deleteBackupOperationSettings.toBuilder();
      exportBackupSettings = settings.exportBackupSettings.toBuilder();
      exportBackupOperationSettings = settings.exportBackupOperationSettings.toBuilder();
      backupInstanceSettings = settings.backupInstanceSettings.toBuilder();
      backupInstanceOperationSettings = settings.backupInstanceOperationSettings.toBuilder();
      startMigrationSettings = settings.startMigrationSettings.toBuilder();
      startMigrationOperationSettings = settings.startMigrationOperationSettings.toBuilder();
      finishMigrationSettings = settings.finishMigrationSettings.toBuilder();
      finishMigrationOperationSettings = settings.finishMigrationOperationSettings.toBuilder();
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
              listAclPoliciesSettings,
              listInstancesSettings,
              getAclPolicySettings,
              getInstanceSettings,
              createAclPolicySettings,
              createInstanceSettings,
              updateAclPolicySettings,
              updateInstanceSettings,
              deleteAclPolicySettings,
              getAclPolicyRevisionSettings,
              listAclPolicyRevisionsSettings,
              deleteInstanceSettings,
              getCertificateAuthoritySettings,
              getSharedRegionalCertificateAuthoritySettings,
              rescheduleMaintenanceSettings,
              listBackupCollectionsSettings,
              getBackupCollectionSettings,
              listBackupsSettings,
              getBackupSettings,
              deleteBackupSettings,
              exportBackupSettings,
              backupInstanceSettings,
              startMigrationSettings,
              finishMigrationSettings,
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
          .listAclPoliciesSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_0_params"));

      builder
          .listInstancesSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_0_params"));

      builder
          .getAclPolicySettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_0_params"));

      builder
          .getInstanceSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_0_params"));

      builder
          .createAclPolicySettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_1_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_1_params"));

      builder
          .createInstanceSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_1_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_1_params"));

      builder
          .updateAclPolicySettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_1_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_1_params"));

      builder
          .updateInstanceSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_1_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_1_params"));

      builder
          .deleteAclPolicySettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_1_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_1_params"));

      builder
          .getAclPolicyRevisionSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_0_params"));

      builder
          .listAclPolicyRevisionsSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_0_params"));

      builder
          .deleteInstanceSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_1_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_1_params"));

      builder
          .getCertificateAuthoritySettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_0_params"));

      builder
          .getSharedRegionalCertificateAuthoritySettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .rescheduleMaintenanceSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .listBackupCollectionsSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .getBackupCollectionSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .listBackupsSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .getBackupSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .deleteBackupSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .exportBackupSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .backupInstanceSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .startMigrationSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .finishMigrationSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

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
          .createInstanceOperationSettings()
          .setInitialCallSettings(
              UnaryCallSettings
                  .<CreateInstanceRequest, OperationSnapshot>newUnaryCallSettingsBuilder()
                  .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_1_codes"))
                  .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_1_params"))
                  .build())
          .setResponseTransformer(
              ProtoOperationTransformers.ResponseTransformer.create(Instance.class))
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
          .updateAclPolicyOperationSettings()
          .setInitialCallSettings(
              UnaryCallSettings
                  .<UpdateAclPolicyRequest, OperationSnapshot>newUnaryCallSettingsBuilder()
                  .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_1_codes"))
                  .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_1_params"))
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
          .updateInstanceOperationSettings()
          .setInitialCallSettings(
              UnaryCallSettings
                  .<UpdateInstanceRequest, OperationSnapshot>newUnaryCallSettingsBuilder()
                  .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_1_codes"))
                  .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_1_params"))
                  .build())
          .setResponseTransformer(
              ProtoOperationTransformers.ResponseTransformer.create(Instance.class))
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
          .deleteAclPolicyOperationSettings()
          .setInitialCallSettings(
              UnaryCallSettings
                  .<DeleteAclPolicyRequest, OperationSnapshot>newUnaryCallSettingsBuilder()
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
          .deleteInstanceOperationSettings()
          .setInitialCallSettings(
              UnaryCallSettings
                  .<DeleteInstanceRequest, OperationSnapshot>newUnaryCallSettingsBuilder()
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
          .rescheduleMaintenanceOperationSettings()
          .setInitialCallSettings(
              UnaryCallSettings
                  .<RescheduleMaintenanceRequest, OperationSnapshot>newUnaryCallSettingsBuilder()
                  .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
                  .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"))
                  .build())
          .setResponseTransformer(
              ProtoOperationTransformers.ResponseTransformer.create(Instance.class))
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
          .exportBackupOperationSettings()
          .setInitialCallSettings(
              UnaryCallSettings
                  .<ExportBackupRequest, OperationSnapshot>newUnaryCallSettingsBuilder()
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
          .backupInstanceOperationSettings()
          .setInitialCallSettings(
              UnaryCallSettings
                  .<BackupInstanceRequest, OperationSnapshot>newUnaryCallSettingsBuilder()
                  .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
                  .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"))
                  .build())
          .setResponseTransformer(
              ProtoOperationTransformers.ResponseTransformer.create(Instance.class))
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
          .startMigrationOperationSettings()
          .setInitialCallSettings(
              UnaryCallSettings
                  .<StartMigrationRequest, OperationSnapshot>newUnaryCallSettingsBuilder()
                  .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
                  .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"))
                  .build())
          .setResponseTransformer(
              ProtoOperationTransformers.ResponseTransformer.create(Instance.class))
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
          .finishMigrationOperationSettings()
          .setInitialCallSettings(
              UnaryCallSettings
                  .<FinishMigrationRequest, OperationSnapshot>newUnaryCallSettingsBuilder()
                  .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
                  .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"))
                  .build())
          .setResponseTransformer(
              ProtoOperationTransformers.ResponseTransformer.create(Instance.class))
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
          .addTokenAuthUserOperationSettings()
          .setInitialCallSettings(
              UnaryCallSettings
                  .<AddTokenAuthUserRequest, OperationSnapshot>newUnaryCallSettingsBuilder()
                  .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
                  .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"))
                  .build())
          .setResponseTransformer(
              ProtoOperationTransformers.ResponseTransformer.create(Instance.class))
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

    /** Returns the builder for the settings used for calls to listAclPolicies. */
    public PagedCallSettings.Builder<
            ListAclPoliciesRequest, ListAclPoliciesResponse, ListAclPoliciesPagedResponse>
        listAclPoliciesSettings() {
      return listAclPoliciesSettings;
    }

    /** Returns the builder for the settings used for calls to listInstances. */
    public PagedCallSettings.Builder<
            ListInstancesRequest, ListInstancesResponse, ListInstancesPagedResponse>
        listInstancesSettings() {
      return listInstancesSettings;
    }

    /** Returns the builder for the settings used for calls to getAclPolicy. */
    public UnaryCallSettings.Builder<GetAclPolicyRequest, AclPolicy> getAclPolicySettings() {
      return getAclPolicySettings;
    }

    /** Returns the builder for the settings used for calls to getInstance. */
    public UnaryCallSettings.Builder<GetInstanceRequest, Instance> getInstanceSettings() {
      return getInstanceSettings;
    }

    /** Returns the builder for the settings used for calls to createAclPolicy. */
    public UnaryCallSettings.Builder<CreateAclPolicyRequest, AclPolicy> createAclPolicySettings() {
      return createAclPolicySettings;
    }

    /** Returns the builder for the settings used for calls to createInstance. */
    public UnaryCallSettings.Builder<CreateInstanceRequest, Operation> createInstanceSettings() {
      return createInstanceSettings;
    }

    /** Returns the builder for the settings used for calls to createInstance. */
    public OperationCallSettings.Builder<CreateInstanceRequest, Instance, OperationMetadata>
        createInstanceOperationSettings() {
      return createInstanceOperationSettings;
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

    /** Returns the builder for the settings used for calls to updateInstance. */
    public UnaryCallSettings.Builder<UpdateInstanceRequest, Operation> updateInstanceSettings() {
      return updateInstanceSettings;
    }

    /** Returns the builder for the settings used for calls to updateInstance. */
    public OperationCallSettings.Builder<UpdateInstanceRequest, Instance, OperationMetadata>
        updateInstanceOperationSettings() {
      return updateInstanceOperationSettings;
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

    /** Returns the builder for the settings used for calls to deleteInstance. */
    public UnaryCallSettings.Builder<DeleteInstanceRequest, Operation> deleteInstanceSettings() {
      return deleteInstanceSettings;
    }

    /** Returns the builder for the settings used for calls to deleteInstance. */
    public OperationCallSettings.Builder<DeleteInstanceRequest, Empty, OperationMetadata>
        deleteInstanceOperationSettings() {
      return deleteInstanceOperationSettings;
    }

    /** Returns the builder for the settings used for calls to getCertificateAuthority. */
    public UnaryCallSettings.Builder<GetCertificateAuthorityRequest, CertificateAuthority>
        getCertificateAuthoritySettings() {
      return getCertificateAuthoritySettings;
    }

    /**
     * Returns the builder for the settings used for calls to getSharedRegionalCertificateAuthority.
     */
    public UnaryCallSettings.Builder<
            GetSharedRegionalCertificateAuthorityRequest, SharedRegionalCertificateAuthority>
        getSharedRegionalCertificateAuthoritySettings() {
      return getSharedRegionalCertificateAuthoritySettings;
    }

    /** Returns the builder for the settings used for calls to rescheduleMaintenance. */
    public UnaryCallSettings.Builder<RescheduleMaintenanceRequest, Operation>
        rescheduleMaintenanceSettings() {
      return rescheduleMaintenanceSettings;
    }

    /** Returns the builder for the settings used for calls to rescheduleMaintenance. */
    public OperationCallSettings.Builder<RescheduleMaintenanceRequest, Instance, OperationMetadata>
        rescheduleMaintenanceOperationSettings() {
      return rescheduleMaintenanceOperationSettings;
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
    public OperationCallSettings.Builder<DeleteBackupRequest, Empty, OperationMetadata>
        deleteBackupOperationSettings() {
      return deleteBackupOperationSettings;
    }

    /** Returns the builder for the settings used for calls to exportBackup. */
    public UnaryCallSettings.Builder<ExportBackupRequest, Operation> exportBackupSettings() {
      return exportBackupSettings;
    }

    /** Returns the builder for the settings used for calls to exportBackup. */
    public OperationCallSettings.Builder<ExportBackupRequest, Backup, OperationMetadata>
        exportBackupOperationSettings() {
      return exportBackupOperationSettings;
    }

    /** Returns the builder for the settings used for calls to backupInstance. */
    public UnaryCallSettings.Builder<BackupInstanceRequest, Operation> backupInstanceSettings() {
      return backupInstanceSettings;
    }

    /** Returns the builder for the settings used for calls to backupInstance. */
    public OperationCallSettings.Builder<BackupInstanceRequest, Instance, OperationMetadata>
        backupInstanceOperationSettings() {
      return backupInstanceOperationSettings;
    }

    /** Returns the builder for the settings used for calls to startMigration. */
    public UnaryCallSettings.Builder<StartMigrationRequest, Operation> startMigrationSettings() {
      return startMigrationSettings;
    }

    /** Returns the builder for the settings used for calls to startMigration. */
    public OperationCallSettings.Builder<StartMigrationRequest, Instance, OperationMetadata>
        startMigrationOperationSettings() {
      return startMigrationOperationSettings;
    }

    /** Returns the builder for the settings used for calls to finishMigration. */
    public UnaryCallSettings.Builder<FinishMigrationRequest, Operation> finishMigrationSettings() {
      return finishMigrationSettings;
    }

    /** Returns the builder for the settings used for calls to finishMigration. */
    public OperationCallSettings.Builder<FinishMigrationRequest, Instance, OperationMetadata>
        finishMigrationOperationSettings() {
      return finishMigrationOperationSettings;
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
    public OperationCallSettings.Builder<AddTokenAuthUserRequest, Instance, OperationMetadata>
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
    public MemorystoreStubSettings build() throws IOException {
      return new MemorystoreStubSettings(this);
    }
  }
}

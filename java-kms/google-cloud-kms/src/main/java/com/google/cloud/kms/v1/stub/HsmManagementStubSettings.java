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

package com.google.cloud.kms.v1.stub;

import static com.google.cloud.kms.v1.HsmManagementClient.ListLocationsPagedResponse;
import static com.google.cloud.kms.v1.HsmManagementClient.ListSingleTenantHsmInstanceProposalsPagedResponse;
import static com.google.cloud.kms.v1.HsmManagementClient.ListSingleTenantHsmInstancesPagedResponse;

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
import com.google.cloud.kms.v1.ApproveSingleTenantHsmInstanceProposalRequest;
import com.google.cloud.kms.v1.ApproveSingleTenantHsmInstanceProposalResponse;
import com.google.cloud.kms.v1.CreateSingleTenantHsmInstanceMetadata;
import com.google.cloud.kms.v1.CreateSingleTenantHsmInstanceProposalMetadata;
import com.google.cloud.kms.v1.CreateSingleTenantHsmInstanceProposalRequest;
import com.google.cloud.kms.v1.CreateSingleTenantHsmInstanceRequest;
import com.google.cloud.kms.v1.DeleteSingleTenantHsmInstanceProposalRequest;
import com.google.cloud.kms.v1.ExecuteSingleTenantHsmInstanceProposalMetadata;
import com.google.cloud.kms.v1.ExecuteSingleTenantHsmInstanceProposalRequest;
import com.google.cloud.kms.v1.ExecuteSingleTenantHsmInstanceProposalResponse;
import com.google.cloud.kms.v1.GetSingleTenantHsmInstanceProposalRequest;
import com.google.cloud.kms.v1.GetSingleTenantHsmInstanceRequest;
import com.google.cloud.kms.v1.ListSingleTenantHsmInstanceProposalsRequest;
import com.google.cloud.kms.v1.ListSingleTenantHsmInstanceProposalsResponse;
import com.google.cloud.kms.v1.ListSingleTenantHsmInstancesRequest;
import com.google.cloud.kms.v1.ListSingleTenantHsmInstancesResponse;
import com.google.cloud.kms.v1.SingleTenantHsmInstance;
import com.google.cloud.kms.v1.SingleTenantHsmInstanceProposal;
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
 * Settings class to configure an instance of {@link HsmManagementStub}.
 *
 * <p>The default instance has everything set to sensible defaults:
 *
 * <ul>
 *   <li>The default service address (cloudkms.googleapis.com) and default port (443) are used.
 *   <li>Credentials are acquired automatically through Application Default Credentials.
 *   <li>Retries are configured for idempotent methods but not for non-idempotent methods.
 * </ul>
 *
 * <p>The builder of this class is recursive, so contained classes are themselves builders. When
 * build() is called, the tree of builders is called to create the complete settings object.
 *
 * <p>For example, to set the <a
 * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.retrying.RetrySettings">RetrySettings</a>
 * of getSingleTenantHsmInstance:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * HsmManagementStubSettings.Builder hsmManagementSettingsBuilder =
 *     HsmManagementStubSettings.newBuilder();
 * hsmManagementSettingsBuilder
 *     .getSingleTenantHsmInstanceSettings()
 *     .setRetrySettings(
 *         hsmManagementSettingsBuilder
 *             .getSingleTenantHsmInstanceSettings()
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
 * HsmManagementStubSettings hsmManagementSettings = hsmManagementSettingsBuilder.build();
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
 * createSingleTenantHsmInstance:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * HsmManagementStubSettings.Builder hsmManagementSettingsBuilder =
 *     HsmManagementStubSettings.newBuilder();
 * TimedRetryAlgorithm timedRetryAlgorithm =
 *     OperationalTimedPollAlgorithm.create(
 *         RetrySettings.newBuilder()
 *             .setInitialRetryDelayDuration(Duration.ofMillis(500))
 *             .setRetryDelayMultiplier(1.5)
 *             .setMaxRetryDelayDuration(Duration.ofMillis(5000))
 *             .setTotalTimeoutDuration(Duration.ofHours(24))
 *             .build());
 * hsmManagementSettingsBuilder
 *     .createClusterOperationSettings()
 *     .setPollingAlgorithm(timedRetryAlgorithm)
 *     .build();
 * }</pre>
 */
@NullMarked
@Generated("by gapic-generator-java")
@SuppressWarnings("CanonicalDuration")
public class HsmManagementStubSettings extends StubSettings<HsmManagementStubSettings> {
  /** The default scopes of the service. */
  private static final ImmutableList<String> DEFAULT_SERVICE_SCOPES =
      ImmutableList.<String>builder()
          .add("https://www.googleapis.com/auth/cloud-platform")
          .add("https://www.googleapis.com/auth/cloudkms")
          .build();

  private final PagedCallSettings<
          ListSingleTenantHsmInstancesRequest,
          ListSingleTenantHsmInstancesResponse,
          ListSingleTenantHsmInstancesPagedResponse>
      listSingleTenantHsmInstancesSettings;
  private final UnaryCallSettings<GetSingleTenantHsmInstanceRequest, SingleTenantHsmInstance>
      getSingleTenantHsmInstanceSettings;
  private final UnaryCallSettings<CreateSingleTenantHsmInstanceRequest, Operation>
      createSingleTenantHsmInstanceSettings;
  private final OperationCallSettings<
          CreateSingleTenantHsmInstanceRequest,
          SingleTenantHsmInstance,
          CreateSingleTenantHsmInstanceMetadata>
      createSingleTenantHsmInstanceOperationSettings;
  private final UnaryCallSettings<CreateSingleTenantHsmInstanceProposalRequest, Operation>
      createSingleTenantHsmInstanceProposalSettings;
  private final OperationCallSettings<
          CreateSingleTenantHsmInstanceProposalRequest,
          SingleTenantHsmInstanceProposal,
          CreateSingleTenantHsmInstanceProposalMetadata>
      createSingleTenantHsmInstanceProposalOperationSettings;
  private final UnaryCallSettings<
          ApproveSingleTenantHsmInstanceProposalRequest,
          ApproveSingleTenantHsmInstanceProposalResponse>
      approveSingleTenantHsmInstanceProposalSettings;
  private final UnaryCallSettings<ExecuteSingleTenantHsmInstanceProposalRequest, Operation>
      executeSingleTenantHsmInstanceProposalSettings;
  private final OperationCallSettings<
          ExecuteSingleTenantHsmInstanceProposalRequest,
          ExecuteSingleTenantHsmInstanceProposalResponse,
          ExecuteSingleTenantHsmInstanceProposalMetadata>
      executeSingleTenantHsmInstanceProposalOperationSettings;
  private final UnaryCallSettings<
          GetSingleTenantHsmInstanceProposalRequest, SingleTenantHsmInstanceProposal>
      getSingleTenantHsmInstanceProposalSettings;
  private final PagedCallSettings<
          ListSingleTenantHsmInstanceProposalsRequest,
          ListSingleTenantHsmInstanceProposalsResponse,
          ListSingleTenantHsmInstanceProposalsPagedResponse>
      listSingleTenantHsmInstanceProposalsSettings;
  private final UnaryCallSettings<DeleteSingleTenantHsmInstanceProposalRequest, Empty>
      deleteSingleTenantHsmInstanceProposalSettings;
  private final PagedCallSettings<
          ListLocationsRequest, ListLocationsResponse, ListLocationsPagedResponse>
      listLocationsSettings;
  private final UnaryCallSettings<GetLocationRequest, Location> getLocationSettings;
  private final UnaryCallSettings<SetIamPolicyRequest, Policy> setIamPolicySettings;
  private final UnaryCallSettings<GetIamPolicyRequest, Policy> getIamPolicySettings;
  private final UnaryCallSettings<TestIamPermissionsRequest, TestIamPermissionsResponse>
      testIamPermissionsSettings;

  private static final PagedListDescriptor<
          ListSingleTenantHsmInstancesRequest,
          ListSingleTenantHsmInstancesResponse,
          SingleTenantHsmInstance>
      LIST_SINGLE_TENANT_HSM_INSTANCES_PAGE_STR_DESC =
          new PagedListDescriptor<
              ListSingleTenantHsmInstancesRequest,
              ListSingleTenantHsmInstancesResponse,
              SingleTenantHsmInstance>() {
            @Override
            public String emptyToken() {
              return "";
            }

            @Override
            public ListSingleTenantHsmInstancesRequest injectToken(
                ListSingleTenantHsmInstancesRequest payload, String token) {
              return ListSingleTenantHsmInstancesRequest.newBuilder(payload)
                  .setPageToken(token)
                  .build();
            }

            @Override
            public ListSingleTenantHsmInstancesRequest injectPageSize(
                ListSingleTenantHsmInstancesRequest payload, int pageSize) {
              return ListSingleTenantHsmInstancesRequest.newBuilder(payload)
                  .setPageSize(pageSize)
                  .build();
            }

            @Override
            public Integer extractPageSize(ListSingleTenantHsmInstancesRequest payload) {
              return payload.getPageSize();
            }

            @Override
            public String extractNextToken(ListSingleTenantHsmInstancesResponse payload) {
              return payload.getNextPageToken();
            }

            @Override
            public Iterable<SingleTenantHsmInstance> extractResources(
                ListSingleTenantHsmInstancesResponse payload) {
              return payload.getSingleTenantHsmInstancesList();
            }
          };

  private static final PagedListDescriptor<
          ListSingleTenantHsmInstanceProposalsRequest,
          ListSingleTenantHsmInstanceProposalsResponse,
          SingleTenantHsmInstanceProposal>
      LIST_SINGLE_TENANT_HSM_INSTANCE_PROPOSALS_PAGE_STR_DESC =
          new PagedListDescriptor<
              ListSingleTenantHsmInstanceProposalsRequest,
              ListSingleTenantHsmInstanceProposalsResponse,
              SingleTenantHsmInstanceProposal>() {
            @Override
            public String emptyToken() {
              return "";
            }

            @Override
            public ListSingleTenantHsmInstanceProposalsRequest injectToken(
                ListSingleTenantHsmInstanceProposalsRequest payload, String token) {
              return ListSingleTenantHsmInstanceProposalsRequest.newBuilder(payload)
                  .setPageToken(token)
                  .build();
            }

            @Override
            public ListSingleTenantHsmInstanceProposalsRequest injectPageSize(
                ListSingleTenantHsmInstanceProposalsRequest payload, int pageSize) {
              return ListSingleTenantHsmInstanceProposalsRequest.newBuilder(payload)
                  .setPageSize(pageSize)
                  .build();
            }

            @Override
            public Integer extractPageSize(ListSingleTenantHsmInstanceProposalsRequest payload) {
              return payload.getPageSize();
            }

            @Override
            public String extractNextToken(ListSingleTenantHsmInstanceProposalsResponse payload) {
              return payload.getNextPageToken();
            }

            @Override
            public Iterable<SingleTenantHsmInstanceProposal> extractResources(
                ListSingleTenantHsmInstanceProposalsResponse payload) {
              return payload.getSingleTenantHsmInstanceProposalsList();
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
          ListSingleTenantHsmInstancesRequest,
          ListSingleTenantHsmInstancesResponse,
          ListSingleTenantHsmInstancesPagedResponse>
      LIST_SINGLE_TENANT_HSM_INSTANCES_PAGE_STR_FACT =
          new PagedListResponseFactory<
              ListSingleTenantHsmInstancesRequest,
              ListSingleTenantHsmInstancesResponse,
              ListSingleTenantHsmInstancesPagedResponse>() {
            @Override
            public ApiFuture<ListSingleTenantHsmInstancesPagedResponse> getFuturePagedResponse(
                UnaryCallable<
                        ListSingleTenantHsmInstancesRequest, ListSingleTenantHsmInstancesResponse>
                    callable,
                ListSingleTenantHsmInstancesRequest request,
                ApiCallContext context,
                ApiFuture<ListSingleTenantHsmInstancesResponse> futureResponse) {
              PageContext<
                      ListSingleTenantHsmInstancesRequest,
                      ListSingleTenantHsmInstancesResponse,
                      SingleTenantHsmInstance>
                  pageContext =
                      PageContext.create(
                          callable,
                          LIST_SINGLE_TENANT_HSM_INSTANCES_PAGE_STR_DESC,
                          request,
                          context);
              return ListSingleTenantHsmInstancesPagedResponse.createAsync(
                  pageContext, futureResponse);
            }
          };

  private static final PagedListResponseFactory<
          ListSingleTenantHsmInstanceProposalsRequest,
          ListSingleTenantHsmInstanceProposalsResponse,
          ListSingleTenantHsmInstanceProposalsPagedResponse>
      LIST_SINGLE_TENANT_HSM_INSTANCE_PROPOSALS_PAGE_STR_FACT =
          new PagedListResponseFactory<
              ListSingleTenantHsmInstanceProposalsRequest,
              ListSingleTenantHsmInstanceProposalsResponse,
              ListSingleTenantHsmInstanceProposalsPagedResponse>() {
            @Override
            public ApiFuture<ListSingleTenantHsmInstanceProposalsPagedResponse>
                getFuturePagedResponse(
                    UnaryCallable<
                            ListSingleTenantHsmInstanceProposalsRequest,
                            ListSingleTenantHsmInstanceProposalsResponse>
                        callable,
                    ListSingleTenantHsmInstanceProposalsRequest request,
                    ApiCallContext context,
                    ApiFuture<ListSingleTenantHsmInstanceProposalsResponse> futureResponse) {
              PageContext<
                      ListSingleTenantHsmInstanceProposalsRequest,
                      ListSingleTenantHsmInstanceProposalsResponse,
                      SingleTenantHsmInstanceProposal>
                  pageContext =
                      PageContext.create(
                          callable,
                          LIST_SINGLE_TENANT_HSM_INSTANCE_PROPOSALS_PAGE_STR_DESC,
                          request,
                          context);
              return ListSingleTenantHsmInstanceProposalsPagedResponse.createAsync(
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

  /** Returns the object with the settings used for calls to listSingleTenantHsmInstances. */
  public PagedCallSettings<
          ListSingleTenantHsmInstancesRequest,
          ListSingleTenantHsmInstancesResponse,
          ListSingleTenantHsmInstancesPagedResponse>
      listSingleTenantHsmInstancesSettings() {
    return listSingleTenantHsmInstancesSettings;
  }

  /** Returns the object with the settings used for calls to getSingleTenantHsmInstance. */
  public UnaryCallSettings<GetSingleTenantHsmInstanceRequest, SingleTenantHsmInstance>
      getSingleTenantHsmInstanceSettings() {
    return getSingleTenantHsmInstanceSettings;
  }

  /** Returns the object with the settings used for calls to createSingleTenantHsmInstance. */
  public UnaryCallSettings<CreateSingleTenantHsmInstanceRequest, Operation>
      createSingleTenantHsmInstanceSettings() {
    return createSingleTenantHsmInstanceSettings;
  }

  /** Returns the object with the settings used for calls to createSingleTenantHsmInstance. */
  public OperationCallSettings<
          CreateSingleTenantHsmInstanceRequest,
          SingleTenantHsmInstance,
          CreateSingleTenantHsmInstanceMetadata>
      createSingleTenantHsmInstanceOperationSettings() {
    return createSingleTenantHsmInstanceOperationSettings;
  }

  /**
   * Returns the object with the settings used for calls to createSingleTenantHsmInstanceProposal.
   */
  public UnaryCallSettings<CreateSingleTenantHsmInstanceProposalRequest, Operation>
      createSingleTenantHsmInstanceProposalSettings() {
    return createSingleTenantHsmInstanceProposalSettings;
  }

  /**
   * Returns the object with the settings used for calls to createSingleTenantHsmInstanceProposal.
   */
  public OperationCallSettings<
          CreateSingleTenantHsmInstanceProposalRequest,
          SingleTenantHsmInstanceProposal,
          CreateSingleTenantHsmInstanceProposalMetadata>
      createSingleTenantHsmInstanceProposalOperationSettings() {
    return createSingleTenantHsmInstanceProposalOperationSettings;
  }

  /**
   * Returns the object with the settings used for calls to approveSingleTenantHsmInstanceProposal.
   */
  public UnaryCallSettings<
          ApproveSingleTenantHsmInstanceProposalRequest,
          ApproveSingleTenantHsmInstanceProposalResponse>
      approveSingleTenantHsmInstanceProposalSettings() {
    return approveSingleTenantHsmInstanceProposalSettings;
  }

  /**
   * Returns the object with the settings used for calls to executeSingleTenantHsmInstanceProposal.
   */
  public UnaryCallSettings<ExecuteSingleTenantHsmInstanceProposalRequest, Operation>
      executeSingleTenantHsmInstanceProposalSettings() {
    return executeSingleTenantHsmInstanceProposalSettings;
  }

  /**
   * Returns the object with the settings used for calls to executeSingleTenantHsmInstanceProposal.
   */
  public OperationCallSettings<
          ExecuteSingleTenantHsmInstanceProposalRequest,
          ExecuteSingleTenantHsmInstanceProposalResponse,
          ExecuteSingleTenantHsmInstanceProposalMetadata>
      executeSingleTenantHsmInstanceProposalOperationSettings() {
    return executeSingleTenantHsmInstanceProposalOperationSettings;
  }

  /** Returns the object with the settings used for calls to getSingleTenantHsmInstanceProposal. */
  public UnaryCallSettings<
          GetSingleTenantHsmInstanceProposalRequest, SingleTenantHsmInstanceProposal>
      getSingleTenantHsmInstanceProposalSettings() {
    return getSingleTenantHsmInstanceProposalSettings;
  }

  /**
   * Returns the object with the settings used for calls to listSingleTenantHsmInstanceProposals.
   */
  public PagedCallSettings<
          ListSingleTenantHsmInstanceProposalsRequest,
          ListSingleTenantHsmInstanceProposalsResponse,
          ListSingleTenantHsmInstanceProposalsPagedResponse>
      listSingleTenantHsmInstanceProposalsSettings() {
    return listSingleTenantHsmInstanceProposalsSettings;
  }

  /**
   * Returns the object with the settings used for calls to deleteSingleTenantHsmInstanceProposal.
   */
  public UnaryCallSettings<DeleteSingleTenantHsmInstanceProposalRequest, Empty>
      deleteSingleTenantHsmInstanceProposalSettings() {
    return deleteSingleTenantHsmInstanceProposalSettings;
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

  public HsmManagementStub createStub() throws IOException {
    if (getTransportChannelProvider()
        .getTransportName()
        .equals(GrpcTransportChannel.getGrpcTransportName())) {
      return GrpcHsmManagementStub.create(this);
    }
    if (getTransportChannelProvider()
        .getTransportName()
        .equals(HttpJsonTransportChannel.getHttpJsonTransportName())) {
      return HttpJsonHsmManagementStub.create(this);
    }
    throw new UnsupportedOperationException(
        String.format(
            "Transport not supported: %s", getTransportChannelProvider().getTransportName()));
  }

  /** Returns the default service name. */
  @Override
  public String getServiceName() {
    return "cloudkms";
  }

  /** Returns a builder for the default ExecutorProvider for this service. */
  public static InstantiatingExecutorProvider.Builder defaultExecutorProviderBuilder() {
    return InstantiatingExecutorProvider.newBuilder();
  }

  /** Returns the default service endpoint. */
  @ObsoleteApi("Use getEndpoint() instead")
  public static String getDefaultEndpoint() {
    return "cloudkms.googleapis.com:443";
  }

  /** Returns the default mTLS service endpoint. */
  public static String getDefaultMtlsEndpoint() {
    return "cloudkms.mtls.googleapis.com:443";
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
            "gapic", GaxProperties.getLibraryVersion(HsmManagementStubSettings.class))
        .setTransportToken(
            GaxGrpcProperties.getGrpcTokenName(), GaxGrpcProperties.getGrpcVersion());
  }

  public static ApiClientHeaderProvider.Builder defaultHttpJsonApiClientHeaderProviderBuilder() {
    return ApiClientHeaderProvider.newBuilder()
        .setGeneratedLibToken(
            "gapic", GaxProperties.getLibraryVersion(HsmManagementStubSettings.class))
        .setTransportToken(
            GaxHttpJsonProperties.getHttpJsonTokenName(),
            GaxHttpJsonProperties.getHttpJsonVersion());
  }

  public static ApiClientHeaderProvider.Builder defaultApiClientHeaderProviderBuilder() {
    return HsmManagementStubSettings.defaultGrpcApiClientHeaderProviderBuilder();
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

  protected HsmManagementStubSettings(Builder settingsBuilder) throws IOException {
    super(settingsBuilder);

    listSingleTenantHsmInstancesSettings =
        settingsBuilder.listSingleTenantHsmInstancesSettings().build();
    getSingleTenantHsmInstanceSettings =
        settingsBuilder.getSingleTenantHsmInstanceSettings().build();
    createSingleTenantHsmInstanceSettings =
        settingsBuilder.createSingleTenantHsmInstanceSettings().build();
    createSingleTenantHsmInstanceOperationSettings =
        settingsBuilder.createSingleTenantHsmInstanceOperationSettings().build();
    createSingleTenantHsmInstanceProposalSettings =
        settingsBuilder.createSingleTenantHsmInstanceProposalSettings().build();
    createSingleTenantHsmInstanceProposalOperationSettings =
        settingsBuilder.createSingleTenantHsmInstanceProposalOperationSettings().build();
    approveSingleTenantHsmInstanceProposalSettings =
        settingsBuilder.approveSingleTenantHsmInstanceProposalSettings().build();
    executeSingleTenantHsmInstanceProposalSettings =
        settingsBuilder.executeSingleTenantHsmInstanceProposalSettings().build();
    executeSingleTenantHsmInstanceProposalOperationSettings =
        settingsBuilder.executeSingleTenantHsmInstanceProposalOperationSettings().build();
    getSingleTenantHsmInstanceProposalSettings =
        settingsBuilder.getSingleTenantHsmInstanceProposalSettings().build();
    listSingleTenantHsmInstanceProposalsSettings =
        settingsBuilder.listSingleTenantHsmInstanceProposalsSettings().build();
    deleteSingleTenantHsmInstanceProposalSettings =
        settingsBuilder.deleteSingleTenantHsmInstanceProposalSettings().build();
    listLocationsSettings = settingsBuilder.listLocationsSettings().build();
    getLocationSettings = settingsBuilder.getLocationSettings().build();
    setIamPolicySettings = settingsBuilder.setIamPolicySettings().build();
    getIamPolicySettings = settingsBuilder.getIamPolicySettings().build();
    testIamPermissionsSettings = settingsBuilder.testIamPermissionsSettings().build();
  }

  @Override
  protected LibraryMetadata getLibraryMetadata() {
    return LibraryMetadata.newBuilder()
        .setArtifactName("com.google.cloud:google-cloud-kms")
        .setRepository("googleapis/google-cloud-java")
        .setVersion(Version.VERSION)
        .build();
  }

  /** Builder for HsmManagementStubSettings. */
  public static class Builder extends StubSettings.Builder<HsmManagementStubSettings, Builder> {
    private final ImmutableList<UnaryCallSettings.Builder<?, ?>> unaryMethodSettingsBuilders;
    private final PagedCallSettings.Builder<
            ListSingleTenantHsmInstancesRequest,
            ListSingleTenantHsmInstancesResponse,
            ListSingleTenantHsmInstancesPagedResponse>
        listSingleTenantHsmInstancesSettings;
    private final UnaryCallSettings.Builder<
            GetSingleTenantHsmInstanceRequest, SingleTenantHsmInstance>
        getSingleTenantHsmInstanceSettings;
    private final UnaryCallSettings.Builder<CreateSingleTenantHsmInstanceRequest, Operation>
        createSingleTenantHsmInstanceSettings;
    private final OperationCallSettings.Builder<
            CreateSingleTenantHsmInstanceRequest,
            SingleTenantHsmInstance,
            CreateSingleTenantHsmInstanceMetadata>
        createSingleTenantHsmInstanceOperationSettings;
    private final UnaryCallSettings.Builder<CreateSingleTenantHsmInstanceProposalRequest, Operation>
        createSingleTenantHsmInstanceProposalSettings;
    private final OperationCallSettings.Builder<
            CreateSingleTenantHsmInstanceProposalRequest,
            SingleTenantHsmInstanceProposal,
            CreateSingleTenantHsmInstanceProposalMetadata>
        createSingleTenantHsmInstanceProposalOperationSettings;
    private final UnaryCallSettings.Builder<
            ApproveSingleTenantHsmInstanceProposalRequest,
            ApproveSingleTenantHsmInstanceProposalResponse>
        approveSingleTenantHsmInstanceProposalSettings;
    private final UnaryCallSettings.Builder<
            ExecuteSingleTenantHsmInstanceProposalRequest, Operation>
        executeSingleTenantHsmInstanceProposalSettings;
    private final OperationCallSettings.Builder<
            ExecuteSingleTenantHsmInstanceProposalRequest,
            ExecuteSingleTenantHsmInstanceProposalResponse,
            ExecuteSingleTenantHsmInstanceProposalMetadata>
        executeSingleTenantHsmInstanceProposalOperationSettings;
    private final UnaryCallSettings.Builder<
            GetSingleTenantHsmInstanceProposalRequest, SingleTenantHsmInstanceProposal>
        getSingleTenantHsmInstanceProposalSettings;
    private final PagedCallSettings.Builder<
            ListSingleTenantHsmInstanceProposalsRequest,
            ListSingleTenantHsmInstanceProposalsResponse,
            ListSingleTenantHsmInstanceProposalsPagedResponse>
        listSingleTenantHsmInstanceProposalsSettings;
    private final UnaryCallSettings.Builder<DeleteSingleTenantHsmInstanceProposalRequest, Empty>
        deleteSingleTenantHsmInstanceProposalSettings;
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
          "retry_policy_1_codes",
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
              .setInitialRetryDelayDuration(Duration.ofMillis(100L))
              .setRetryDelayMultiplier(1.3)
              .setMaxRetryDelayDuration(Duration.ofMillis(60000L))
              .setInitialRpcTimeoutDuration(Duration.ofMillis(60000L))
              .setRpcTimeoutMultiplier(1.0)
              .setMaxRpcTimeoutDuration(Duration.ofMillis(60000L))
              .setTotalTimeoutDuration(Duration.ofMillis(60000L))
              .build();
      definitions.put("retry_policy_1_params", settings);
      settings = RetrySettings.newBuilder().setRpcTimeoutMultiplier(1.0).build();
      definitions.put("no_retry_params", settings);
      RETRY_PARAM_DEFINITIONS = definitions.build();
    }

    protected Builder() {
      this(((ClientContext) null));
    }

    protected Builder(@Nullable ClientContext clientContext) {
      super(clientContext);

      listSingleTenantHsmInstancesSettings =
          PagedCallSettings.newBuilder(LIST_SINGLE_TENANT_HSM_INSTANCES_PAGE_STR_FACT);
      getSingleTenantHsmInstanceSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      createSingleTenantHsmInstanceSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      createSingleTenantHsmInstanceOperationSettings = OperationCallSettings.newBuilder();
      createSingleTenantHsmInstanceProposalSettings =
          UnaryCallSettings.newUnaryCallSettingsBuilder();
      createSingleTenantHsmInstanceProposalOperationSettings = OperationCallSettings.newBuilder();
      approveSingleTenantHsmInstanceProposalSettings =
          UnaryCallSettings.newUnaryCallSettingsBuilder();
      executeSingleTenantHsmInstanceProposalSettings =
          UnaryCallSettings.newUnaryCallSettingsBuilder();
      executeSingleTenantHsmInstanceProposalOperationSettings = OperationCallSettings.newBuilder();
      getSingleTenantHsmInstanceProposalSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      listSingleTenantHsmInstanceProposalsSettings =
          PagedCallSettings.newBuilder(LIST_SINGLE_TENANT_HSM_INSTANCE_PROPOSALS_PAGE_STR_FACT);
      deleteSingleTenantHsmInstanceProposalSettings =
          UnaryCallSettings.newUnaryCallSettingsBuilder();
      listLocationsSettings = PagedCallSettings.newBuilder(LIST_LOCATIONS_PAGE_STR_FACT);
      getLocationSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      setIamPolicySettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      getIamPolicySettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      testIamPermissionsSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();

      unaryMethodSettingsBuilders =
          ImmutableList.<UnaryCallSettings.Builder<?, ?>>of(
              listSingleTenantHsmInstancesSettings,
              getSingleTenantHsmInstanceSettings,
              createSingleTenantHsmInstanceSettings,
              createSingleTenantHsmInstanceProposalSettings,
              approveSingleTenantHsmInstanceProposalSettings,
              executeSingleTenantHsmInstanceProposalSettings,
              getSingleTenantHsmInstanceProposalSettings,
              listSingleTenantHsmInstanceProposalsSettings,
              deleteSingleTenantHsmInstanceProposalSettings,
              listLocationsSettings,
              getLocationSettings,
              setIamPolicySettings,
              getIamPolicySettings,
              testIamPermissionsSettings);
      initDefaults(this);
    }

    protected Builder(HsmManagementStubSettings settings) {
      super(settings);

      listSingleTenantHsmInstancesSettings =
          settings.listSingleTenantHsmInstancesSettings.toBuilder();
      getSingleTenantHsmInstanceSettings = settings.getSingleTenantHsmInstanceSettings.toBuilder();
      createSingleTenantHsmInstanceSettings =
          settings.createSingleTenantHsmInstanceSettings.toBuilder();
      createSingleTenantHsmInstanceOperationSettings =
          settings.createSingleTenantHsmInstanceOperationSettings.toBuilder();
      createSingleTenantHsmInstanceProposalSettings =
          settings.createSingleTenantHsmInstanceProposalSettings.toBuilder();
      createSingleTenantHsmInstanceProposalOperationSettings =
          settings.createSingleTenantHsmInstanceProposalOperationSettings.toBuilder();
      approveSingleTenantHsmInstanceProposalSettings =
          settings.approveSingleTenantHsmInstanceProposalSettings.toBuilder();
      executeSingleTenantHsmInstanceProposalSettings =
          settings.executeSingleTenantHsmInstanceProposalSettings.toBuilder();
      executeSingleTenantHsmInstanceProposalOperationSettings =
          settings.executeSingleTenantHsmInstanceProposalOperationSettings.toBuilder();
      getSingleTenantHsmInstanceProposalSettings =
          settings.getSingleTenantHsmInstanceProposalSettings.toBuilder();
      listSingleTenantHsmInstanceProposalsSettings =
          settings.listSingleTenantHsmInstanceProposalsSettings.toBuilder();
      deleteSingleTenantHsmInstanceProposalSettings =
          settings.deleteSingleTenantHsmInstanceProposalSettings.toBuilder();
      listLocationsSettings = settings.listLocationsSettings.toBuilder();
      getLocationSettings = settings.getLocationSettings.toBuilder();
      setIamPolicySettings = settings.setIamPolicySettings.toBuilder();
      getIamPolicySettings = settings.getIamPolicySettings.toBuilder();
      testIamPermissionsSettings = settings.testIamPermissionsSettings.toBuilder();

      unaryMethodSettingsBuilders =
          ImmutableList.<UnaryCallSettings.Builder<?, ?>>of(
              listSingleTenantHsmInstancesSettings,
              getSingleTenantHsmInstanceSettings,
              createSingleTenantHsmInstanceSettings,
              createSingleTenantHsmInstanceProposalSettings,
              approveSingleTenantHsmInstanceProposalSettings,
              executeSingleTenantHsmInstanceProposalSettings,
              getSingleTenantHsmInstanceProposalSettings,
              listSingleTenantHsmInstanceProposalsSettings,
              deleteSingleTenantHsmInstanceProposalSettings,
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
          .listSingleTenantHsmInstancesSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_1_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_1_params"));

      builder
          .getSingleTenantHsmInstanceSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_1_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_1_params"));

      builder
          .createSingleTenantHsmInstanceSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_1_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_1_params"));

      builder
          .createSingleTenantHsmInstanceProposalSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_1_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_1_params"));

      builder
          .approveSingleTenantHsmInstanceProposalSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_1_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_1_params"));

      builder
          .executeSingleTenantHsmInstanceProposalSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_1_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_1_params"));

      builder
          .getSingleTenantHsmInstanceProposalSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_1_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_1_params"));

      builder
          .listSingleTenantHsmInstanceProposalsSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_1_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_1_params"));

      builder
          .deleteSingleTenantHsmInstanceProposalSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_1_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_1_params"));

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
          .createSingleTenantHsmInstanceOperationSettings()
          .setInitialCallSettings(
              UnaryCallSettings
                  .<CreateSingleTenantHsmInstanceRequest, OperationSnapshot>
                      newUnaryCallSettingsBuilder()
                  .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_1_codes"))
                  .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_1_params"))
                  .build())
          .setResponseTransformer(
              ProtoOperationTransformers.ResponseTransformer.create(SingleTenantHsmInstance.class))
          .setMetadataTransformer(
              ProtoOperationTransformers.MetadataTransformer.create(
                  CreateSingleTenantHsmInstanceMetadata.class))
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
          .createSingleTenantHsmInstanceProposalOperationSettings()
          .setInitialCallSettings(
              UnaryCallSettings
                  .<CreateSingleTenantHsmInstanceProposalRequest, OperationSnapshot>
                      newUnaryCallSettingsBuilder()
                  .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_1_codes"))
                  .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_1_params"))
                  .build())
          .setResponseTransformer(
              ProtoOperationTransformers.ResponseTransformer.create(
                  SingleTenantHsmInstanceProposal.class))
          .setMetadataTransformer(
              ProtoOperationTransformers.MetadataTransformer.create(
                  CreateSingleTenantHsmInstanceProposalMetadata.class))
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
          .executeSingleTenantHsmInstanceProposalOperationSettings()
          .setInitialCallSettings(
              UnaryCallSettings
                  .<ExecuteSingleTenantHsmInstanceProposalRequest, OperationSnapshot>
                      newUnaryCallSettingsBuilder()
                  .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_1_codes"))
                  .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_1_params"))
                  .build())
          .setResponseTransformer(
              ProtoOperationTransformers.ResponseTransformer.create(
                  ExecuteSingleTenantHsmInstanceProposalResponse.class))
          .setMetadataTransformer(
              ProtoOperationTransformers.MetadataTransformer.create(
                  ExecuteSingleTenantHsmInstanceProposalMetadata.class))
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

    /** Returns the builder for the settings used for calls to listSingleTenantHsmInstances. */
    public PagedCallSettings.Builder<
            ListSingleTenantHsmInstancesRequest,
            ListSingleTenantHsmInstancesResponse,
            ListSingleTenantHsmInstancesPagedResponse>
        listSingleTenantHsmInstancesSettings() {
      return listSingleTenantHsmInstancesSettings;
    }

    /** Returns the builder for the settings used for calls to getSingleTenantHsmInstance. */
    public UnaryCallSettings.Builder<GetSingleTenantHsmInstanceRequest, SingleTenantHsmInstance>
        getSingleTenantHsmInstanceSettings() {
      return getSingleTenantHsmInstanceSettings;
    }

    /** Returns the builder for the settings used for calls to createSingleTenantHsmInstance. */
    public UnaryCallSettings.Builder<CreateSingleTenantHsmInstanceRequest, Operation>
        createSingleTenantHsmInstanceSettings() {
      return createSingleTenantHsmInstanceSettings;
    }

    /** Returns the builder for the settings used for calls to createSingleTenantHsmInstance. */
    public OperationCallSettings.Builder<
            CreateSingleTenantHsmInstanceRequest,
            SingleTenantHsmInstance,
            CreateSingleTenantHsmInstanceMetadata>
        createSingleTenantHsmInstanceOperationSettings() {
      return createSingleTenantHsmInstanceOperationSettings;
    }

    /**
     * Returns the builder for the settings used for calls to createSingleTenantHsmInstanceProposal.
     */
    public UnaryCallSettings.Builder<CreateSingleTenantHsmInstanceProposalRequest, Operation>
        createSingleTenantHsmInstanceProposalSettings() {
      return createSingleTenantHsmInstanceProposalSettings;
    }

    /**
     * Returns the builder for the settings used for calls to createSingleTenantHsmInstanceProposal.
     */
    public OperationCallSettings.Builder<
            CreateSingleTenantHsmInstanceProposalRequest,
            SingleTenantHsmInstanceProposal,
            CreateSingleTenantHsmInstanceProposalMetadata>
        createSingleTenantHsmInstanceProposalOperationSettings() {
      return createSingleTenantHsmInstanceProposalOperationSettings;
    }

    /**
     * Returns the builder for the settings used for calls to
     * approveSingleTenantHsmInstanceProposal.
     */
    public UnaryCallSettings.Builder<
            ApproveSingleTenantHsmInstanceProposalRequest,
            ApproveSingleTenantHsmInstanceProposalResponse>
        approveSingleTenantHsmInstanceProposalSettings() {
      return approveSingleTenantHsmInstanceProposalSettings;
    }

    /**
     * Returns the builder for the settings used for calls to
     * executeSingleTenantHsmInstanceProposal.
     */
    public UnaryCallSettings.Builder<ExecuteSingleTenantHsmInstanceProposalRequest, Operation>
        executeSingleTenantHsmInstanceProposalSettings() {
      return executeSingleTenantHsmInstanceProposalSettings;
    }

    /**
     * Returns the builder for the settings used for calls to
     * executeSingleTenantHsmInstanceProposal.
     */
    public OperationCallSettings.Builder<
            ExecuteSingleTenantHsmInstanceProposalRequest,
            ExecuteSingleTenantHsmInstanceProposalResponse,
            ExecuteSingleTenantHsmInstanceProposalMetadata>
        executeSingleTenantHsmInstanceProposalOperationSettings() {
      return executeSingleTenantHsmInstanceProposalOperationSettings;
    }

    /**
     * Returns the builder for the settings used for calls to getSingleTenantHsmInstanceProposal.
     */
    public UnaryCallSettings.Builder<
            GetSingleTenantHsmInstanceProposalRequest, SingleTenantHsmInstanceProposal>
        getSingleTenantHsmInstanceProposalSettings() {
      return getSingleTenantHsmInstanceProposalSettings;
    }

    /**
     * Returns the builder for the settings used for calls to listSingleTenantHsmInstanceProposals.
     */
    public PagedCallSettings.Builder<
            ListSingleTenantHsmInstanceProposalsRequest,
            ListSingleTenantHsmInstanceProposalsResponse,
            ListSingleTenantHsmInstanceProposalsPagedResponse>
        listSingleTenantHsmInstanceProposalsSettings() {
      return listSingleTenantHsmInstanceProposalsSettings;
    }

    /**
     * Returns the builder for the settings used for calls to deleteSingleTenantHsmInstanceProposal.
     */
    public UnaryCallSettings.Builder<DeleteSingleTenantHsmInstanceProposalRequest, Empty>
        deleteSingleTenantHsmInstanceProposalSettings() {
      return deleteSingleTenantHsmInstanceProposalSettings;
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
    public HsmManagementStubSettings build() throws IOException {
      return new HsmManagementStubSettings(this);
    }
  }
}

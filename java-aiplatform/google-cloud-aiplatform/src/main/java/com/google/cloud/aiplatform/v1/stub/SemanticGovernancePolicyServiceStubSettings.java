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

package com.google.cloud.aiplatform.v1.stub;

import static com.google.cloud.aiplatform.v1.SemanticGovernancePolicyServiceClient.ListLocationsPagedResponse;
import static com.google.cloud.aiplatform.v1.SemanticGovernancePolicyServiceClient.ListSemanticGovernancePoliciesPagedResponse;

import com.google.api.core.ApiFunction;
import com.google.api.core.ApiFuture;
import com.google.api.core.ObsoleteApi;
import com.google.api.gax.core.GaxProperties;
import com.google.api.gax.core.GoogleCredentialsProvider;
import com.google.api.gax.core.InstantiatingExecutorProvider;
import com.google.api.gax.grpc.GaxGrpcProperties;
import com.google.api.gax.grpc.GrpcTransportChannel;
import com.google.api.gax.grpc.InstantiatingGrpcChannelProvider;
import com.google.api.gax.grpc.ProtoOperationTransformers;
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
import com.google.cloud.aiplatform.v1.CreateSemanticGovernancePolicyOperationMetadata;
import com.google.cloud.aiplatform.v1.CreateSemanticGovernancePolicyRequest;
import com.google.cloud.aiplatform.v1.DeleteSemanticGovernancePolicyOperationMetadata;
import com.google.cloud.aiplatform.v1.DeleteSemanticGovernancePolicyRequest;
import com.google.cloud.aiplatform.v1.GetSemanticGovernancePolicyRequest;
import com.google.cloud.aiplatform.v1.ListSemanticGovernancePoliciesRequest;
import com.google.cloud.aiplatform.v1.ListSemanticGovernancePoliciesResponse;
import com.google.cloud.aiplatform.v1.SemanticGovernancePolicy;
import com.google.cloud.aiplatform.v1.UpdateSemanticGovernancePolicyOperationMetadata;
import com.google.cloud.aiplatform.v1.UpdateSemanticGovernancePolicyRequest;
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
 * Settings class to configure an instance of {@link SemanticGovernancePolicyServiceStub}.
 *
 * <p>The default instance has everything set to sensible defaults:
 *
 * <ul>
 *   <li>The default service address (aiplatform.googleapis.com) and default port (443) are used.
 *   <li>Credentials are acquired automatically through Application Default Credentials.
 *   <li>Retries are configured for idempotent methods but not for non-idempotent methods.
 * </ul>
 *
 * <p>The builder of this class is recursive, so contained classes are themselves builders. When
 * build() is called, the tree of builders is called to create the complete settings object.
 *
 * <p>For example, to set the <a
 * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.retrying.RetrySettings">RetrySettings</a>
 * of getSemanticGovernancePolicy:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * SemanticGovernancePolicyServiceStubSettings.Builder
 *     semanticGovernancePolicyServiceSettingsBuilder =
 *         SemanticGovernancePolicyServiceStubSettings.newBuilder();
 * semanticGovernancePolicyServiceSettingsBuilder
 *     .getSemanticGovernancePolicySettings()
 *     .setRetrySettings(
 *         semanticGovernancePolicyServiceSettingsBuilder
 *             .getSemanticGovernancePolicySettings()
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
 * SemanticGovernancePolicyServiceStubSettings semanticGovernancePolicyServiceSettings =
 *     semanticGovernancePolicyServiceSettingsBuilder.build();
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
 * createSemanticGovernancePolicy:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * SemanticGovernancePolicyServiceStubSettings.Builder
 *     semanticGovernancePolicyServiceSettingsBuilder =
 *         SemanticGovernancePolicyServiceStubSettings.newBuilder();
 * TimedRetryAlgorithm timedRetryAlgorithm =
 *     OperationalTimedPollAlgorithm.create(
 *         RetrySettings.newBuilder()
 *             .setInitialRetryDelayDuration(Duration.ofMillis(500))
 *             .setRetryDelayMultiplier(1.5)
 *             .setMaxRetryDelayDuration(Duration.ofMillis(5000))
 *             .setTotalTimeoutDuration(Duration.ofHours(24))
 *             .build());
 * semanticGovernancePolicyServiceSettingsBuilder
 *     .createClusterOperationSettings()
 *     .setPollingAlgorithm(timedRetryAlgorithm)
 *     .build();
 * }</pre>
 */
@NullMarked
@Generated("by gapic-generator-java")
@SuppressWarnings("CanonicalDuration")
public class SemanticGovernancePolicyServiceStubSettings
    extends StubSettings<SemanticGovernancePolicyServiceStubSettings> {
  /** The default scopes of the service. */
  private static final ImmutableList<String> DEFAULT_SERVICE_SCOPES =
      ImmutableList.<String>builder().add("https://www.googleapis.com/auth/cloud-platform").build();

  private final UnaryCallSettings<CreateSemanticGovernancePolicyRequest, Operation>
      createSemanticGovernancePolicySettings;
  private final OperationCallSettings<
          CreateSemanticGovernancePolicyRequest,
          SemanticGovernancePolicy,
          CreateSemanticGovernancePolicyOperationMetadata>
      createSemanticGovernancePolicyOperationSettings;
  private final UnaryCallSettings<GetSemanticGovernancePolicyRequest, SemanticGovernancePolicy>
      getSemanticGovernancePolicySettings;
  private final PagedCallSettings<
          ListSemanticGovernancePoliciesRequest,
          ListSemanticGovernancePoliciesResponse,
          ListSemanticGovernancePoliciesPagedResponse>
      listSemanticGovernancePoliciesSettings;
  private final UnaryCallSettings<UpdateSemanticGovernancePolicyRequest, Operation>
      updateSemanticGovernancePolicySettings;
  private final OperationCallSettings<
          UpdateSemanticGovernancePolicyRequest,
          SemanticGovernancePolicy,
          UpdateSemanticGovernancePolicyOperationMetadata>
      updateSemanticGovernancePolicyOperationSettings;
  private final UnaryCallSettings<DeleteSemanticGovernancePolicyRequest, Operation>
      deleteSemanticGovernancePolicySettings;
  private final OperationCallSettings<
          DeleteSemanticGovernancePolicyRequest,
          Empty,
          DeleteSemanticGovernancePolicyOperationMetadata>
      deleteSemanticGovernancePolicyOperationSettings;
  private final PagedCallSettings<
          ListLocationsRequest, ListLocationsResponse, ListLocationsPagedResponse>
      listLocationsSettings;
  private final UnaryCallSettings<GetLocationRequest, Location> getLocationSettings;
  private final UnaryCallSettings<SetIamPolicyRequest, Policy> setIamPolicySettings;
  private final UnaryCallSettings<GetIamPolicyRequest, Policy> getIamPolicySettings;
  private final UnaryCallSettings<TestIamPermissionsRequest, TestIamPermissionsResponse>
      testIamPermissionsSettings;

  private static final PagedListDescriptor<
          ListSemanticGovernancePoliciesRequest,
          ListSemanticGovernancePoliciesResponse,
          SemanticGovernancePolicy>
      LIST_SEMANTIC_GOVERNANCE_POLICIES_PAGE_STR_DESC =
          new PagedListDescriptor<
              ListSemanticGovernancePoliciesRequest,
              ListSemanticGovernancePoliciesResponse,
              SemanticGovernancePolicy>() {
            @Override
            public String emptyToken() {
              return "";
            }

            @Override
            public ListSemanticGovernancePoliciesRequest injectToken(
                ListSemanticGovernancePoliciesRequest payload, String token) {
              return ListSemanticGovernancePoliciesRequest.newBuilder(payload)
                  .setPageToken(token)
                  .build();
            }

            @Override
            public ListSemanticGovernancePoliciesRequest injectPageSize(
                ListSemanticGovernancePoliciesRequest payload, int pageSize) {
              return ListSemanticGovernancePoliciesRequest.newBuilder(payload)
                  .setPageSize(pageSize)
                  .build();
            }

            @Override
            public Integer extractPageSize(ListSemanticGovernancePoliciesRequest payload) {
              return payload.getPageSize();
            }

            @Override
            public String extractNextToken(ListSemanticGovernancePoliciesResponse payload) {
              return payload.getNextPageToken();
            }

            @Override
            public Iterable<SemanticGovernancePolicy> extractResources(
                ListSemanticGovernancePoliciesResponse payload) {
              return payload.getSemanticGovernancePoliciesList();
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
          ListSemanticGovernancePoliciesRequest,
          ListSemanticGovernancePoliciesResponse,
          ListSemanticGovernancePoliciesPagedResponse>
      LIST_SEMANTIC_GOVERNANCE_POLICIES_PAGE_STR_FACT =
          new PagedListResponseFactory<
              ListSemanticGovernancePoliciesRequest,
              ListSemanticGovernancePoliciesResponse,
              ListSemanticGovernancePoliciesPagedResponse>() {
            @Override
            public ApiFuture<ListSemanticGovernancePoliciesPagedResponse> getFuturePagedResponse(
                UnaryCallable<
                        ListSemanticGovernancePoliciesRequest,
                        ListSemanticGovernancePoliciesResponse>
                    callable,
                ListSemanticGovernancePoliciesRequest request,
                ApiCallContext context,
                ApiFuture<ListSemanticGovernancePoliciesResponse> futureResponse) {
              PageContext<
                      ListSemanticGovernancePoliciesRequest,
                      ListSemanticGovernancePoliciesResponse,
                      SemanticGovernancePolicy>
                  pageContext =
                      PageContext.create(
                          callable,
                          LIST_SEMANTIC_GOVERNANCE_POLICIES_PAGE_STR_DESC,
                          request,
                          context);
              return ListSemanticGovernancePoliciesPagedResponse.createAsync(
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

  /** Returns the object with the settings used for calls to createSemanticGovernancePolicy. */
  public UnaryCallSettings<CreateSemanticGovernancePolicyRequest, Operation>
      createSemanticGovernancePolicySettings() {
    return createSemanticGovernancePolicySettings;
  }

  /** Returns the object with the settings used for calls to createSemanticGovernancePolicy. */
  public OperationCallSettings<
          CreateSemanticGovernancePolicyRequest,
          SemanticGovernancePolicy,
          CreateSemanticGovernancePolicyOperationMetadata>
      createSemanticGovernancePolicyOperationSettings() {
    return createSemanticGovernancePolicyOperationSettings;
  }

  /** Returns the object with the settings used for calls to getSemanticGovernancePolicy. */
  public UnaryCallSettings<GetSemanticGovernancePolicyRequest, SemanticGovernancePolicy>
      getSemanticGovernancePolicySettings() {
    return getSemanticGovernancePolicySettings;
  }

  /** Returns the object with the settings used for calls to listSemanticGovernancePolicies. */
  public PagedCallSettings<
          ListSemanticGovernancePoliciesRequest,
          ListSemanticGovernancePoliciesResponse,
          ListSemanticGovernancePoliciesPagedResponse>
      listSemanticGovernancePoliciesSettings() {
    return listSemanticGovernancePoliciesSettings;
  }

  /** Returns the object with the settings used for calls to updateSemanticGovernancePolicy. */
  public UnaryCallSettings<UpdateSemanticGovernancePolicyRequest, Operation>
      updateSemanticGovernancePolicySettings() {
    return updateSemanticGovernancePolicySettings;
  }

  /** Returns the object with the settings used for calls to updateSemanticGovernancePolicy. */
  public OperationCallSettings<
          UpdateSemanticGovernancePolicyRequest,
          SemanticGovernancePolicy,
          UpdateSemanticGovernancePolicyOperationMetadata>
      updateSemanticGovernancePolicyOperationSettings() {
    return updateSemanticGovernancePolicyOperationSettings;
  }

  /** Returns the object with the settings used for calls to deleteSemanticGovernancePolicy. */
  public UnaryCallSettings<DeleteSemanticGovernancePolicyRequest, Operation>
      deleteSemanticGovernancePolicySettings() {
    return deleteSemanticGovernancePolicySettings;
  }

  /** Returns the object with the settings used for calls to deleteSemanticGovernancePolicy. */
  public OperationCallSettings<
          DeleteSemanticGovernancePolicyRequest,
          Empty,
          DeleteSemanticGovernancePolicyOperationMetadata>
      deleteSemanticGovernancePolicyOperationSettings() {
    return deleteSemanticGovernancePolicyOperationSettings;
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

  public SemanticGovernancePolicyServiceStub createStub() throws IOException {
    if (getTransportChannelProvider()
        .getTransportName()
        .equals(GrpcTransportChannel.getGrpcTransportName())) {
      return GrpcSemanticGovernancePolicyServiceStub.create(this);
    }
    throw new UnsupportedOperationException(
        String.format(
            "Transport not supported: %s", getTransportChannelProvider().getTransportName()));
  }

  /** Returns the default service name. */
  @Override
  public String getServiceName() {
    return "aiplatform";
  }

  /** Returns a builder for the default ExecutorProvider for this service. */
  public static InstantiatingExecutorProvider.Builder defaultExecutorProviderBuilder() {
    return InstantiatingExecutorProvider.newBuilder();
  }

  /** Returns the default service endpoint. */
  @ObsoleteApi("Use getEndpoint() instead")
  public static String getDefaultEndpoint() {
    return "aiplatform.googleapis.com:443";
  }

  /** Returns the default mTLS service endpoint. */
  public static String getDefaultMtlsEndpoint() {
    return "aiplatform.mtls.googleapis.com:443";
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

  /** Returns a builder for the default ChannelProvider for this service. */
  public static InstantiatingGrpcChannelProvider.Builder defaultGrpcTransportProviderBuilder() {
    return InstantiatingGrpcChannelProvider.newBuilder()
        .setMaxInboundMessageSize(Integer.MAX_VALUE);
  }

  public static TransportChannelProvider defaultTransportChannelProvider() {
    return defaultGrpcTransportProviderBuilder().build();
  }

  public static ApiClientHeaderProvider.Builder defaultApiClientHeaderProviderBuilder() {
    return ApiClientHeaderProvider.newBuilder()
        .setGeneratedLibToken(
            "gapic",
            GaxProperties.getLibraryVersion(SemanticGovernancePolicyServiceStubSettings.class))
        .setTransportToken(
            GaxGrpcProperties.getGrpcTokenName(), GaxGrpcProperties.getGrpcVersion());
  }

  /** Returns a new builder for this class. */
  public static Builder newBuilder() {
    return Builder.createDefault();
  }

  /** Returns a new builder for this class. */
  public static Builder newBuilder(@Nullable ClientContext clientContext) {
    return new Builder(clientContext);
  }

  /** Returns a builder containing all the values of this settings class. */
  public Builder toBuilder() {
    return new Builder(this);
  }

  protected SemanticGovernancePolicyServiceStubSettings(Builder settingsBuilder)
      throws IOException {
    super(settingsBuilder);

    createSemanticGovernancePolicySettings =
        settingsBuilder.createSemanticGovernancePolicySettings().build();
    createSemanticGovernancePolicyOperationSettings =
        settingsBuilder.createSemanticGovernancePolicyOperationSettings().build();
    getSemanticGovernancePolicySettings =
        settingsBuilder.getSemanticGovernancePolicySettings().build();
    listSemanticGovernancePoliciesSettings =
        settingsBuilder.listSemanticGovernancePoliciesSettings().build();
    updateSemanticGovernancePolicySettings =
        settingsBuilder.updateSemanticGovernancePolicySettings().build();
    updateSemanticGovernancePolicyOperationSettings =
        settingsBuilder.updateSemanticGovernancePolicyOperationSettings().build();
    deleteSemanticGovernancePolicySettings =
        settingsBuilder.deleteSemanticGovernancePolicySettings().build();
    deleteSemanticGovernancePolicyOperationSettings =
        settingsBuilder.deleteSemanticGovernancePolicyOperationSettings().build();
    listLocationsSettings = settingsBuilder.listLocationsSettings().build();
    getLocationSettings = settingsBuilder.getLocationSettings().build();
    setIamPolicySettings = settingsBuilder.setIamPolicySettings().build();
    getIamPolicySettings = settingsBuilder.getIamPolicySettings().build();
    testIamPermissionsSettings = settingsBuilder.testIamPermissionsSettings().build();
  }

  @Override
  protected LibraryMetadata getLibraryMetadata() {
    return LibraryMetadata.newBuilder()
        .setArtifactName("com.google.cloud:google-cloud-aiplatform")
        .setRepository("googleapis/google-cloud-java")
        .setVersion(Version.VERSION)
        .build();
  }

  /** Builder for SemanticGovernancePolicyServiceStubSettings. */
  public static class Builder
      extends StubSettings.Builder<SemanticGovernancePolicyServiceStubSettings, Builder> {
    private final ImmutableList<UnaryCallSettings.Builder<?, ?>> unaryMethodSettingsBuilders;
    private final UnaryCallSettings.Builder<CreateSemanticGovernancePolicyRequest, Operation>
        createSemanticGovernancePolicySettings;
    private final OperationCallSettings.Builder<
            CreateSemanticGovernancePolicyRequest,
            SemanticGovernancePolicy,
            CreateSemanticGovernancePolicyOperationMetadata>
        createSemanticGovernancePolicyOperationSettings;
    private final UnaryCallSettings.Builder<
            GetSemanticGovernancePolicyRequest, SemanticGovernancePolicy>
        getSemanticGovernancePolicySettings;
    private final PagedCallSettings.Builder<
            ListSemanticGovernancePoliciesRequest,
            ListSemanticGovernancePoliciesResponse,
            ListSemanticGovernancePoliciesPagedResponse>
        listSemanticGovernancePoliciesSettings;
    private final UnaryCallSettings.Builder<UpdateSemanticGovernancePolicyRequest, Operation>
        updateSemanticGovernancePolicySettings;
    private final OperationCallSettings.Builder<
            UpdateSemanticGovernancePolicyRequest,
            SemanticGovernancePolicy,
            UpdateSemanticGovernancePolicyOperationMetadata>
        updateSemanticGovernancePolicyOperationSettings;
    private final UnaryCallSettings.Builder<DeleteSemanticGovernancePolicyRequest, Operation>
        deleteSemanticGovernancePolicySettings;
    private final OperationCallSettings.Builder<
            DeleteSemanticGovernancePolicyRequest,
            Empty,
            DeleteSemanticGovernancePolicyOperationMetadata>
        deleteSemanticGovernancePolicyOperationSettings;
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

      createSemanticGovernancePolicySettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      createSemanticGovernancePolicyOperationSettings = OperationCallSettings.newBuilder();
      getSemanticGovernancePolicySettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      listSemanticGovernancePoliciesSettings =
          PagedCallSettings.newBuilder(LIST_SEMANTIC_GOVERNANCE_POLICIES_PAGE_STR_FACT);
      updateSemanticGovernancePolicySettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      updateSemanticGovernancePolicyOperationSettings = OperationCallSettings.newBuilder();
      deleteSemanticGovernancePolicySettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      deleteSemanticGovernancePolicyOperationSettings = OperationCallSettings.newBuilder();
      listLocationsSettings = PagedCallSettings.newBuilder(LIST_LOCATIONS_PAGE_STR_FACT);
      getLocationSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      setIamPolicySettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      getIamPolicySettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      testIamPermissionsSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();

      unaryMethodSettingsBuilders =
          ImmutableList.<UnaryCallSettings.Builder<?, ?>>of(
              createSemanticGovernancePolicySettings,
              getSemanticGovernancePolicySettings,
              listSemanticGovernancePoliciesSettings,
              updateSemanticGovernancePolicySettings,
              deleteSemanticGovernancePolicySettings,
              listLocationsSettings,
              getLocationSettings,
              setIamPolicySettings,
              getIamPolicySettings,
              testIamPermissionsSettings);
      initDefaults(this);
    }

    protected Builder(SemanticGovernancePolicyServiceStubSettings settings) {
      super(settings);

      createSemanticGovernancePolicySettings =
          settings.createSemanticGovernancePolicySettings.toBuilder();
      createSemanticGovernancePolicyOperationSettings =
          settings.createSemanticGovernancePolicyOperationSettings.toBuilder();
      getSemanticGovernancePolicySettings =
          settings.getSemanticGovernancePolicySettings.toBuilder();
      listSemanticGovernancePoliciesSettings =
          settings.listSemanticGovernancePoliciesSettings.toBuilder();
      updateSemanticGovernancePolicySettings =
          settings.updateSemanticGovernancePolicySettings.toBuilder();
      updateSemanticGovernancePolicyOperationSettings =
          settings.updateSemanticGovernancePolicyOperationSettings.toBuilder();
      deleteSemanticGovernancePolicySettings =
          settings.deleteSemanticGovernancePolicySettings.toBuilder();
      deleteSemanticGovernancePolicyOperationSettings =
          settings.deleteSemanticGovernancePolicyOperationSettings.toBuilder();
      listLocationsSettings = settings.listLocationsSettings.toBuilder();
      getLocationSettings = settings.getLocationSettings.toBuilder();
      setIamPolicySettings = settings.setIamPolicySettings.toBuilder();
      getIamPolicySettings = settings.getIamPolicySettings.toBuilder();
      testIamPermissionsSettings = settings.testIamPermissionsSettings.toBuilder();

      unaryMethodSettingsBuilders =
          ImmutableList.<UnaryCallSettings.Builder<?, ?>>of(
              createSemanticGovernancePolicySettings,
              getSemanticGovernancePolicySettings,
              listSemanticGovernancePoliciesSettings,
              updateSemanticGovernancePolicySettings,
              deleteSemanticGovernancePolicySettings,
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

    private static Builder initDefaults(Builder builder) {
      builder
          .createSemanticGovernancePolicySettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .getSemanticGovernancePolicySettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .listSemanticGovernancePoliciesSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .updateSemanticGovernancePolicySettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .deleteSemanticGovernancePolicySettings()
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
          .createSemanticGovernancePolicyOperationSettings()
          .setInitialCallSettings(
              UnaryCallSettings
                  .<CreateSemanticGovernancePolicyRequest, OperationSnapshot>
                      newUnaryCallSettingsBuilder()
                  .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
                  .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"))
                  .build())
          .setResponseTransformer(
              ProtoOperationTransformers.ResponseTransformer.create(SemanticGovernancePolicy.class))
          .setMetadataTransformer(
              ProtoOperationTransformers.MetadataTransformer.create(
                  CreateSemanticGovernancePolicyOperationMetadata.class))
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
          .updateSemanticGovernancePolicyOperationSettings()
          .setInitialCallSettings(
              UnaryCallSettings
                  .<UpdateSemanticGovernancePolicyRequest, OperationSnapshot>
                      newUnaryCallSettingsBuilder()
                  .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
                  .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"))
                  .build())
          .setResponseTransformer(
              ProtoOperationTransformers.ResponseTransformer.create(SemanticGovernancePolicy.class))
          .setMetadataTransformer(
              ProtoOperationTransformers.MetadataTransformer.create(
                  UpdateSemanticGovernancePolicyOperationMetadata.class))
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
          .deleteSemanticGovernancePolicyOperationSettings()
          .setInitialCallSettings(
              UnaryCallSettings
                  .<DeleteSemanticGovernancePolicyRequest, OperationSnapshot>
                      newUnaryCallSettingsBuilder()
                  .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
                  .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"))
                  .build())
          .setResponseTransformer(
              ProtoOperationTransformers.ResponseTransformer.create(Empty.class))
          .setMetadataTransformer(
              ProtoOperationTransformers.MetadataTransformer.create(
                  DeleteSemanticGovernancePolicyOperationMetadata.class))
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

    /** Returns the builder for the settings used for calls to createSemanticGovernancePolicy. */
    public UnaryCallSettings.Builder<CreateSemanticGovernancePolicyRequest, Operation>
        createSemanticGovernancePolicySettings() {
      return createSemanticGovernancePolicySettings;
    }

    /** Returns the builder for the settings used for calls to createSemanticGovernancePolicy. */
    public OperationCallSettings.Builder<
            CreateSemanticGovernancePolicyRequest,
            SemanticGovernancePolicy,
            CreateSemanticGovernancePolicyOperationMetadata>
        createSemanticGovernancePolicyOperationSettings() {
      return createSemanticGovernancePolicyOperationSettings;
    }

    /** Returns the builder for the settings used for calls to getSemanticGovernancePolicy. */
    public UnaryCallSettings.Builder<GetSemanticGovernancePolicyRequest, SemanticGovernancePolicy>
        getSemanticGovernancePolicySettings() {
      return getSemanticGovernancePolicySettings;
    }

    /** Returns the builder for the settings used for calls to listSemanticGovernancePolicies. */
    public PagedCallSettings.Builder<
            ListSemanticGovernancePoliciesRequest,
            ListSemanticGovernancePoliciesResponse,
            ListSemanticGovernancePoliciesPagedResponse>
        listSemanticGovernancePoliciesSettings() {
      return listSemanticGovernancePoliciesSettings;
    }

    /** Returns the builder for the settings used for calls to updateSemanticGovernancePolicy. */
    public UnaryCallSettings.Builder<UpdateSemanticGovernancePolicyRequest, Operation>
        updateSemanticGovernancePolicySettings() {
      return updateSemanticGovernancePolicySettings;
    }

    /** Returns the builder for the settings used for calls to updateSemanticGovernancePolicy. */
    public OperationCallSettings.Builder<
            UpdateSemanticGovernancePolicyRequest,
            SemanticGovernancePolicy,
            UpdateSemanticGovernancePolicyOperationMetadata>
        updateSemanticGovernancePolicyOperationSettings() {
      return updateSemanticGovernancePolicyOperationSettings;
    }

    /** Returns the builder for the settings used for calls to deleteSemanticGovernancePolicy. */
    public UnaryCallSettings.Builder<DeleteSemanticGovernancePolicyRequest, Operation>
        deleteSemanticGovernancePolicySettings() {
      return deleteSemanticGovernancePolicySettings;
    }

    /** Returns the builder for the settings used for calls to deleteSemanticGovernancePolicy. */
    public OperationCallSettings.Builder<
            DeleteSemanticGovernancePolicyRequest,
            Empty,
            DeleteSemanticGovernancePolicyOperationMetadata>
        deleteSemanticGovernancePolicyOperationSettings() {
      return deleteSemanticGovernancePolicyOperationSettings;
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
    public SemanticGovernancePolicyServiceStubSettings build() throws IOException {
      return new SemanticGovernancePolicyServiceStubSettings(this);
    }
  }
}

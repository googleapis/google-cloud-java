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

package com.google.cloud.aiplatform.v1;

import static com.google.cloud.aiplatform.v1.SemanticGovernancePolicyServiceClient.ListLocationsPagedResponse;
import static com.google.cloud.aiplatform.v1.SemanticGovernancePolicyServiceClient.ListSemanticGovernancePoliciesPagedResponse;

import com.google.api.core.ApiFunction;
import com.google.api.gax.core.GoogleCredentialsProvider;
import com.google.api.gax.core.InstantiatingExecutorProvider;
import com.google.api.gax.grpc.InstantiatingGrpcChannelProvider;
import com.google.api.gax.rpc.ApiClientHeaderProvider;
import com.google.api.gax.rpc.ClientContext;
import com.google.api.gax.rpc.ClientSettings;
import com.google.api.gax.rpc.OperationCallSettings;
import com.google.api.gax.rpc.PagedCallSettings;
import com.google.api.gax.rpc.TransportChannelProvider;
import com.google.api.gax.rpc.UnaryCallSettings;
import com.google.cloud.aiplatform.v1.stub.SemanticGovernancePolicyServiceStubSettings;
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
 * Settings class to configure an instance of {@link SemanticGovernancePolicyServiceClient}.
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
 * SemanticGovernancePolicyServiceSettings.Builder semanticGovernancePolicyServiceSettingsBuilder =
 *     SemanticGovernancePolicyServiceSettings.newBuilder();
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
 * SemanticGovernancePolicyServiceSettings semanticGovernancePolicyServiceSettings =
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
 * SemanticGovernancePolicyServiceSettings.Builder semanticGovernancePolicyServiceSettingsBuilder =
 *     SemanticGovernancePolicyServiceSettings.newBuilder();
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
public class SemanticGovernancePolicyServiceSettings
    extends ClientSettings<SemanticGovernancePolicyServiceSettings> {

  /** Returns the object with the settings used for calls to createSemanticGovernancePolicy. */
  public UnaryCallSettings<CreateSemanticGovernancePolicyRequest, Operation>
      createSemanticGovernancePolicySettings() {
    return ((SemanticGovernancePolicyServiceStubSettings) getStubSettings())
        .createSemanticGovernancePolicySettings();
  }

  /** Returns the object with the settings used for calls to createSemanticGovernancePolicy. */
  public OperationCallSettings<
          CreateSemanticGovernancePolicyRequest,
          SemanticGovernancePolicy,
          CreateSemanticGovernancePolicyOperationMetadata>
      createSemanticGovernancePolicyOperationSettings() {
    return ((SemanticGovernancePolicyServiceStubSettings) getStubSettings())
        .createSemanticGovernancePolicyOperationSettings();
  }

  /** Returns the object with the settings used for calls to getSemanticGovernancePolicy. */
  public UnaryCallSettings<GetSemanticGovernancePolicyRequest, SemanticGovernancePolicy>
      getSemanticGovernancePolicySettings() {
    return ((SemanticGovernancePolicyServiceStubSettings) getStubSettings())
        .getSemanticGovernancePolicySettings();
  }

  /** Returns the object with the settings used for calls to listSemanticGovernancePolicies. */
  public PagedCallSettings<
          ListSemanticGovernancePoliciesRequest,
          ListSemanticGovernancePoliciesResponse,
          ListSemanticGovernancePoliciesPagedResponse>
      listSemanticGovernancePoliciesSettings() {
    return ((SemanticGovernancePolicyServiceStubSettings) getStubSettings())
        .listSemanticGovernancePoliciesSettings();
  }

  /** Returns the object with the settings used for calls to updateSemanticGovernancePolicy. */
  public UnaryCallSettings<UpdateSemanticGovernancePolicyRequest, Operation>
      updateSemanticGovernancePolicySettings() {
    return ((SemanticGovernancePolicyServiceStubSettings) getStubSettings())
        .updateSemanticGovernancePolicySettings();
  }

  /** Returns the object with the settings used for calls to updateSemanticGovernancePolicy. */
  public OperationCallSettings<
          UpdateSemanticGovernancePolicyRequest,
          SemanticGovernancePolicy,
          UpdateSemanticGovernancePolicyOperationMetadata>
      updateSemanticGovernancePolicyOperationSettings() {
    return ((SemanticGovernancePolicyServiceStubSettings) getStubSettings())
        .updateSemanticGovernancePolicyOperationSettings();
  }

  /** Returns the object with the settings used for calls to deleteSemanticGovernancePolicy. */
  public UnaryCallSettings<DeleteSemanticGovernancePolicyRequest, Operation>
      deleteSemanticGovernancePolicySettings() {
    return ((SemanticGovernancePolicyServiceStubSettings) getStubSettings())
        .deleteSemanticGovernancePolicySettings();
  }

  /** Returns the object with the settings used for calls to deleteSemanticGovernancePolicy. */
  public OperationCallSettings<
          DeleteSemanticGovernancePolicyRequest,
          Empty,
          DeleteSemanticGovernancePolicyOperationMetadata>
      deleteSemanticGovernancePolicyOperationSettings() {
    return ((SemanticGovernancePolicyServiceStubSettings) getStubSettings())
        .deleteSemanticGovernancePolicyOperationSettings();
  }

  /** Returns the object with the settings used for calls to listLocations. */
  public PagedCallSettings<ListLocationsRequest, ListLocationsResponse, ListLocationsPagedResponse>
      listLocationsSettings() {
    return ((SemanticGovernancePolicyServiceStubSettings) getStubSettings())
        .listLocationsSettings();
  }

  /** Returns the object with the settings used for calls to getLocation. */
  public UnaryCallSettings<GetLocationRequest, Location> getLocationSettings() {
    return ((SemanticGovernancePolicyServiceStubSettings) getStubSettings()).getLocationSettings();
  }

  /** Returns the object with the settings used for calls to setIamPolicy. */
  public UnaryCallSettings<SetIamPolicyRequest, Policy> setIamPolicySettings() {
    return ((SemanticGovernancePolicyServiceStubSettings) getStubSettings()).setIamPolicySettings();
  }

  /** Returns the object with the settings used for calls to getIamPolicy. */
  public UnaryCallSettings<GetIamPolicyRequest, Policy> getIamPolicySettings() {
    return ((SemanticGovernancePolicyServiceStubSettings) getStubSettings()).getIamPolicySettings();
  }

  /** Returns the object with the settings used for calls to testIamPermissions. */
  public UnaryCallSettings<TestIamPermissionsRequest, TestIamPermissionsResponse>
      testIamPermissionsSettings() {
    return ((SemanticGovernancePolicyServiceStubSettings) getStubSettings())
        .testIamPermissionsSettings();
  }

  public static final SemanticGovernancePolicyServiceSettings create(
      SemanticGovernancePolicyServiceStubSettings stub) throws IOException {
    return new SemanticGovernancePolicyServiceSettings.Builder(stub.toBuilder()).build();
  }

  /** Returns a builder for the default ExecutorProvider for this service. */
  public static InstantiatingExecutorProvider.Builder defaultExecutorProviderBuilder() {
    return SemanticGovernancePolicyServiceStubSettings.defaultExecutorProviderBuilder();
  }

  /** Returns the default service endpoint. */
  public static String getDefaultEndpoint() {
    return SemanticGovernancePolicyServiceStubSettings.getDefaultEndpoint();
  }

  /** Returns the default service scopes. */
  public static List<String> getDefaultServiceScopes() {
    return SemanticGovernancePolicyServiceStubSettings.getDefaultServiceScopes();
  }

  /** Returns a builder for the default credentials for this service. */
  public static GoogleCredentialsProvider.Builder defaultCredentialsProviderBuilder() {
    return SemanticGovernancePolicyServiceStubSettings.defaultCredentialsProviderBuilder();
  }

  /** Returns a builder for the default ChannelProvider for this service. */
  public static InstantiatingGrpcChannelProvider.Builder defaultGrpcTransportProviderBuilder() {
    return SemanticGovernancePolicyServiceStubSettings.defaultGrpcTransportProviderBuilder();
  }

  public static TransportChannelProvider defaultTransportChannelProvider() {
    return SemanticGovernancePolicyServiceStubSettings.defaultTransportChannelProvider();
  }

  public static ApiClientHeaderProvider.Builder defaultApiClientHeaderProviderBuilder() {
    return SemanticGovernancePolicyServiceStubSettings.defaultApiClientHeaderProviderBuilder();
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

  protected SemanticGovernancePolicyServiceSettings(Builder settingsBuilder) throws IOException {
    super(settingsBuilder);
  }

  /** Builder for SemanticGovernancePolicyServiceSettings. */
  public static class Builder
      extends ClientSettings.Builder<SemanticGovernancePolicyServiceSettings, Builder> {

    protected Builder() throws IOException {
      this(((ClientContext) null));
    }

    protected Builder(@Nullable ClientContext clientContext) {
      super(SemanticGovernancePolicyServiceStubSettings.newBuilder(clientContext));
    }

    protected Builder(SemanticGovernancePolicyServiceSettings settings) {
      super(settings.getStubSettings().toBuilder());
    }

    protected Builder(SemanticGovernancePolicyServiceStubSettings.Builder stubSettings) {
      super(stubSettings);
    }

    private static Builder createDefault() {
      return new Builder(SemanticGovernancePolicyServiceStubSettings.newBuilder());
    }

    public SemanticGovernancePolicyServiceStubSettings.Builder getStubSettingsBuilder() {
      return ((SemanticGovernancePolicyServiceStubSettings.Builder) getStubSettings());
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

    /** Returns the builder for the settings used for calls to createSemanticGovernancePolicy. */
    public UnaryCallSettings.Builder<CreateSemanticGovernancePolicyRequest, Operation>
        createSemanticGovernancePolicySettings() {
      return getStubSettingsBuilder().createSemanticGovernancePolicySettings();
    }

    /** Returns the builder for the settings used for calls to createSemanticGovernancePolicy. */
    public OperationCallSettings.Builder<
            CreateSemanticGovernancePolicyRequest,
            SemanticGovernancePolicy,
            CreateSemanticGovernancePolicyOperationMetadata>
        createSemanticGovernancePolicyOperationSettings() {
      return getStubSettingsBuilder().createSemanticGovernancePolicyOperationSettings();
    }

    /** Returns the builder for the settings used for calls to getSemanticGovernancePolicy. */
    public UnaryCallSettings.Builder<GetSemanticGovernancePolicyRequest, SemanticGovernancePolicy>
        getSemanticGovernancePolicySettings() {
      return getStubSettingsBuilder().getSemanticGovernancePolicySettings();
    }

    /** Returns the builder for the settings used for calls to listSemanticGovernancePolicies. */
    public PagedCallSettings.Builder<
            ListSemanticGovernancePoliciesRequest,
            ListSemanticGovernancePoliciesResponse,
            ListSemanticGovernancePoliciesPagedResponse>
        listSemanticGovernancePoliciesSettings() {
      return getStubSettingsBuilder().listSemanticGovernancePoliciesSettings();
    }

    /** Returns the builder for the settings used for calls to updateSemanticGovernancePolicy. */
    public UnaryCallSettings.Builder<UpdateSemanticGovernancePolicyRequest, Operation>
        updateSemanticGovernancePolicySettings() {
      return getStubSettingsBuilder().updateSemanticGovernancePolicySettings();
    }

    /** Returns the builder for the settings used for calls to updateSemanticGovernancePolicy. */
    public OperationCallSettings.Builder<
            UpdateSemanticGovernancePolicyRequest,
            SemanticGovernancePolicy,
            UpdateSemanticGovernancePolicyOperationMetadata>
        updateSemanticGovernancePolicyOperationSettings() {
      return getStubSettingsBuilder().updateSemanticGovernancePolicyOperationSettings();
    }

    /** Returns the builder for the settings used for calls to deleteSemanticGovernancePolicy. */
    public UnaryCallSettings.Builder<DeleteSemanticGovernancePolicyRequest, Operation>
        deleteSemanticGovernancePolicySettings() {
      return getStubSettingsBuilder().deleteSemanticGovernancePolicySettings();
    }

    /** Returns the builder for the settings used for calls to deleteSemanticGovernancePolicy. */
    public OperationCallSettings.Builder<
            DeleteSemanticGovernancePolicyRequest,
            Empty,
            DeleteSemanticGovernancePolicyOperationMetadata>
        deleteSemanticGovernancePolicyOperationSettings() {
      return getStubSettingsBuilder().deleteSemanticGovernancePolicyOperationSettings();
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
    public SemanticGovernancePolicyServiceSettings build() throws IOException {
      return new SemanticGovernancePolicyServiceSettings(this);
    }
  }
}

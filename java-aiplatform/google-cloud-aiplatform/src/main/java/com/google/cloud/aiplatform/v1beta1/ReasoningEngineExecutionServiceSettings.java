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

package com.google.cloud.aiplatform.v1beta1;

import static com.google.cloud.aiplatform.v1beta1.ReasoningEngineExecutionServiceClient.ListLocationsPagedResponse;

import com.google.api.HttpBody;
import com.google.api.core.ApiFunction;
import com.google.api.core.BetaApi;
import com.google.api.gax.core.GoogleCredentialsProvider;
import com.google.api.gax.core.InstantiatingExecutorProvider;
import com.google.api.gax.grpc.InstantiatingGrpcChannelProvider;
import com.google.api.gax.rpc.ApiClientHeaderProvider;
import com.google.api.gax.rpc.ClientContext;
import com.google.api.gax.rpc.ClientSettings;
import com.google.api.gax.rpc.OperationCallSettings;
import com.google.api.gax.rpc.PagedCallSettings;
import com.google.api.gax.rpc.ServerStreamingCallSettings;
import com.google.api.gax.rpc.TransportChannelProvider;
import com.google.api.gax.rpc.UnaryCallSettings;
import com.google.cloud.aiplatform.v1beta1.stub.ReasoningEngineExecutionServiceStubSettings;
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
import java.io.IOException;
import java.util.List;
import javax.annotation.Generated;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

// AUTO-GENERATED DOCUMENTATION AND CLASS.
/**
 * Settings class to configure an instance of {@link ReasoningEngineExecutionServiceClient}.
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
 * of queryReasoningEngine:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * ReasoningEngineExecutionServiceSettings.Builder reasoningEngineExecutionServiceSettingsBuilder =
 *     ReasoningEngineExecutionServiceSettings.newBuilder();
 * reasoningEngineExecutionServiceSettingsBuilder
 *     .queryReasoningEngineSettings()
 *     .setRetrySettings(
 *         reasoningEngineExecutionServiceSettingsBuilder
 *             .queryReasoningEngineSettings()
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
 * ReasoningEngineExecutionServiceSettings reasoningEngineExecutionServiceSettings =
 *     reasoningEngineExecutionServiceSettingsBuilder.build();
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
 * asyncQueryReasoningEngine:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * ReasoningEngineExecutionServiceSettings.Builder reasoningEngineExecutionServiceSettingsBuilder =
 *     ReasoningEngineExecutionServiceSettings.newBuilder();
 * TimedRetryAlgorithm timedRetryAlgorithm =
 *     OperationalTimedPollAlgorithm.create(
 *         RetrySettings.newBuilder()
 *             .setInitialRetryDelayDuration(Duration.ofMillis(500))
 *             .setRetryDelayMultiplier(1.5)
 *             .setMaxRetryDelayDuration(Duration.ofMillis(5000))
 *             .setTotalTimeoutDuration(Duration.ofHours(24))
 *             .build());
 * reasoningEngineExecutionServiceSettingsBuilder
 *     .createClusterOperationSettings()
 *     .setPollingAlgorithm(timedRetryAlgorithm)
 *     .build();
 * }</pre>
 */
@NullMarked
@BetaApi
@Generated("by gapic-generator-java")
public class ReasoningEngineExecutionServiceSettings
    extends ClientSettings<ReasoningEngineExecutionServiceSettings> {

  /** Returns the object with the settings used for calls to queryReasoningEngine. */
  public UnaryCallSettings<QueryReasoningEngineRequest, QueryReasoningEngineResponse>
      queryReasoningEngineSettings() {
    return ((ReasoningEngineExecutionServiceStubSettings) getStubSettings())
        .queryReasoningEngineSettings();
  }

  /** Returns the object with the settings used for calls to streamQueryReasoningEngine. */
  public ServerStreamingCallSettings<StreamQueryReasoningEngineRequest, HttpBody>
      streamQueryReasoningEngineSettings() {
    return ((ReasoningEngineExecutionServiceStubSettings) getStubSettings())
        .streamQueryReasoningEngineSettings();
  }

  /** Returns the object with the settings used for calls to asyncQueryReasoningEngine. */
  public UnaryCallSettings<AsyncQueryReasoningEngineRequest, Operation>
      asyncQueryReasoningEngineSettings() {
    return ((ReasoningEngineExecutionServiceStubSettings) getStubSettings())
        .asyncQueryReasoningEngineSettings();
  }

  /** Returns the object with the settings used for calls to asyncQueryReasoningEngine. */
  public OperationCallSettings<
          AsyncQueryReasoningEngineRequest,
          AsyncQueryReasoningEngineResponse,
          AsyncQueryReasoningEngineOperationMetadata>
      asyncQueryReasoningEngineOperationSettings() {
    return ((ReasoningEngineExecutionServiceStubSettings) getStubSettings())
        .asyncQueryReasoningEngineOperationSettings();
  }

  /** Returns the object with the settings used for calls to cancelAsyncQueryReasoningEngine. */
  public UnaryCallSettings<
          CancelAsyncQueryReasoningEngineRequest, CancelAsyncQueryReasoningEngineResponse>
      cancelAsyncQueryReasoningEngineSettings() {
    return ((ReasoningEngineExecutionServiceStubSettings) getStubSettings())
        .cancelAsyncQueryReasoningEngineSettings();
  }

  /** Returns the object with the settings used for calls to listLocations. */
  public PagedCallSettings<ListLocationsRequest, ListLocationsResponse, ListLocationsPagedResponse>
      listLocationsSettings() {
    return ((ReasoningEngineExecutionServiceStubSettings) getStubSettings())
        .listLocationsSettings();
  }

  /** Returns the object with the settings used for calls to getLocation. */
  public UnaryCallSettings<GetLocationRequest, Location> getLocationSettings() {
    return ((ReasoningEngineExecutionServiceStubSettings) getStubSettings()).getLocationSettings();
  }

  /** Returns the object with the settings used for calls to setIamPolicy. */
  public UnaryCallSettings<SetIamPolicyRequest, Policy> setIamPolicySettings() {
    return ((ReasoningEngineExecutionServiceStubSettings) getStubSettings()).setIamPolicySettings();
  }

  /** Returns the object with the settings used for calls to getIamPolicy. */
  public UnaryCallSettings<GetIamPolicyRequest, Policy> getIamPolicySettings() {
    return ((ReasoningEngineExecutionServiceStubSettings) getStubSettings()).getIamPolicySettings();
  }

  /** Returns the object with the settings used for calls to testIamPermissions. */
  public UnaryCallSettings<TestIamPermissionsRequest, TestIamPermissionsResponse>
      testIamPermissionsSettings() {
    return ((ReasoningEngineExecutionServiceStubSettings) getStubSettings())
        .testIamPermissionsSettings();
  }

  public static final ReasoningEngineExecutionServiceSettings create(
      ReasoningEngineExecutionServiceStubSettings stub) throws IOException {
    return new ReasoningEngineExecutionServiceSettings.Builder(stub.toBuilder()).build();
  }

  /** Returns a builder for the default ExecutorProvider for this service. */
  public static InstantiatingExecutorProvider.Builder defaultExecutorProviderBuilder() {
    return ReasoningEngineExecutionServiceStubSettings.defaultExecutorProviderBuilder();
  }

  /** Returns the default service endpoint. */
  public static String getDefaultEndpoint() {
    return ReasoningEngineExecutionServiceStubSettings.getDefaultEndpoint();
  }

  /** Returns the default service scopes. */
  public static List<String> getDefaultServiceScopes() {
    return ReasoningEngineExecutionServiceStubSettings.getDefaultServiceScopes();
  }

  /** Returns a builder for the default credentials for this service. */
  public static GoogleCredentialsProvider.Builder defaultCredentialsProviderBuilder() {
    return ReasoningEngineExecutionServiceStubSettings.defaultCredentialsProviderBuilder();
  }

  /** Returns a builder for the default ChannelProvider for this service. */
  public static InstantiatingGrpcChannelProvider.Builder defaultGrpcTransportProviderBuilder() {
    return ReasoningEngineExecutionServiceStubSettings.defaultGrpcTransportProviderBuilder();
  }

  public static TransportChannelProvider defaultTransportChannelProvider() {
    return ReasoningEngineExecutionServiceStubSettings.defaultTransportChannelProvider();
  }

  public static ApiClientHeaderProvider.Builder defaultApiClientHeaderProviderBuilder() {
    return ReasoningEngineExecutionServiceStubSettings.defaultApiClientHeaderProviderBuilder();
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

  protected ReasoningEngineExecutionServiceSettings(Builder settingsBuilder) throws IOException {
    super(settingsBuilder);
  }

  /** Builder for ReasoningEngineExecutionServiceSettings. */
  public static class Builder
      extends ClientSettings.Builder<ReasoningEngineExecutionServiceSettings, Builder> {

    protected Builder() throws IOException {
      this(((ClientContext) null));
    }

    protected Builder(@Nullable ClientContext clientContext) {
      super(ReasoningEngineExecutionServiceStubSettings.newBuilder(clientContext));
    }

    protected Builder(ReasoningEngineExecutionServiceSettings settings) {
      super(settings.getStubSettings().toBuilder());
    }

    protected Builder(ReasoningEngineExecutionServiceStubSettings.Builder stubSettings) {
      super(stubSettings);
    }

    private static Builder createDefault() {
      return new Builder(ReasoningEngineExecutionServiceStubSettings.newBuilder());
    }

    public ReasoningEngineExecutionServiceStubSettings.Builder getStubSettingsBuilder() {
      return ((ReasoningEngineExecutionServiceStubSettings.Builder) getStubSettings());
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

    /** Returns the builder for the settings used for calls to queryReasoningEngine. */
    public UnaryCallSettings.Builder<QueryReasoningEngineRequest, QueryReasoningEngineResponse>
        queryReasoningEngineSettings() {
      return getStubSettingsBuilder().queryReasoningEngineSettings();
    }

    /** Returns the builder for the settings used for calls to streamQueryReasoningEngine. */
    public ServerStreamingCallSettings.Builder<StreamQueryReasoningEngineRequest, HttpBody>
        streamQueryReasoningEngineSettings() {
      return getStubSettingsBuilder().streamQueryReasoningEngineSettings();
    }

    /** Returns the builder for the settings used for calls to asyncQueryReasoningEngine. */
    public UnaryCallSettings.Builder<AsyncQueryReasoningEngineRequest, Operation>
        asyncQueryReasoningEngineSettings() {
      return getStubSettingsBuilder().asyncQueryReasoningEngineSettings();
    }

    /** Returns the builder for the settings used for calls to asyncQueryReasoningEngine. */
    public OperationCallSettings.Builder<
            AsyncQueryReasoningEngineRequest,
            AsyncQueryReasoningEngineResponse,
            AsyncQueryReasoningEngineOperationMetadata>
        asyncQueryReasoningEngineOperationSettings() {
      return getStubSettingsBuilder().asyncQueryReasoningEngineOperationSettings();
    }

    /** Returns the builder for the settings used for calls to cancelAsyncQueryReasoningEngine. */
    public UnaryCallSettings.Builder<
            CancelAsyncQueryReasoningEngineRequest, CancelAsyncQueryReasoningEngineResponse>
        cancelAsyncQueryReasoningEngineSettings() {
      return getStubSettingsBuilder().cancelAsyncQueryReasoningEngineSettings();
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
    public ReasoningEngineExecutionServiceSettings build() throws IOException {
      return new ReasoningEngineExecutionServiceSettings(this);
    }
  }
}

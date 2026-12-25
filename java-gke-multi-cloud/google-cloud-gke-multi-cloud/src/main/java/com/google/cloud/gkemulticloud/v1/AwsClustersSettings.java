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

package com.google.cloud.gkemulticloud.v1;

import static com.google.cloud.gkemulticloud.v1.AwsClustersClient.ListAwsClustersPagedResponse;
import static com.google.cloud.gkemulticloud.v1.AwsClustersClient.ListAwsNodePoolsPagedResponse;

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
import com.google.cloud.gkemulticloud.v1.stub.AwsClustersStubSettings;
import com.google.longrunning.Operation;
import com.google.protobuf.Empty;
import java.io.IOException;
import java.util.List;
import javax.annotation.Generated;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

// AUTO-GENERATED DOCUMENTATION AND CLASS.
/**
 * Settings class to configure an instance of {@link AwsClustersClient}.
 *
 * <p>The default instance has everything set to sensible defaults:
 *
 * <ul>
 *   <li>The default service address (gkemulticloud.googleapis.com) and default port (443) are used.
 *   <li>Credentials are acquired automatically through Application Default Credentials.
 *   <li>Retries are configured for idempotent methods but not for non-idempotent methods.
 * </ul>
 *
 * <p>The builder of this class is recursive, so contained classes are themselves builders. When
 * build() is called, the tree of builders is called to create the complete settings object.
 *
 * <p>For example, to set the <a
 * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.retrying.RetrySettings">RetrySettings</a>
 * of getAwsCluster:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * AwsClustersSettings.Builder awsClustersSettingsBuilder = AwsClustersSettings.newBuilder();
 * awsClustersSettingsBuilder
 *     .getAwsClusterSettings()
 *     .setRetrySettings(
 *         awsClustersSettingsBuilder
 *             .getAwsClusterSettings()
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
 * AwsClustersSettings awsClustersSettings = awsClustersSettingsBuilder.build();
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
 * createAwsCluster:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * AwsClustersSettings.Builder awsClustersSettingsBuilder = AwsClustersSettings.newBuilder();
 * TimedRetryAlgorithm timedRetryAlgorithm =
 *     OperationalTimedPollAlgorithm.create(
 *         RetrySettings.newBuilder()
 *             .setInitialRetryDelayDuration(Duration.ofMillis(500))
 *             .setRetryDelayMultiplier(1.5)
 *             .setMaxRetryDelayDuration(Duration.ofMillis(5000))
 *             .setTotalTimeoutDuration(Duration.ofHours(24))
 *             .build());
 * awsClustersSettingsBuilder
 *     .createClusterOperationSettings()
 *     .setPollingAlgorithm(timedRetryAlgorithm)
 *     .build();
 * }</pre>
 *
 * @deprecated This class is deprecated and will be removed in the next major version update.
 */
@NullMarked
@Deprecated
@Generated("by gapic-generator-java")
public class AwsClustersSettings extends ClientSettings<AwsClustersSettings> {

  /**
   * Returns the object with the settings used for calls to createAwsCluster.
   *
   * @deprecated This method is deprecated and will be removed in the next major version update.
   */
  @Deprecated
  public UnaryCallSettings<CreateAwsClusterRequest, Operation> createAwsClusterSettings() {
    return ((AwsClustersStubSettings) getStubSettings()).createAwsClusterSettings();
  }

  /**
   * Returns the object with the settings used for calls to createAwsCluster.
   *
   * @deprecated This method is deprecated and will be removed in the next major version update.
   */
  @Deprecated
  public OperationCallSettings<CreateAwsClusterRequest, AwsCluster, OperationMetadata>
      createAwsClusterOperationSettings() {
    return ((AwsClustersStubSettings) getStubSettings()).createAwsClusterOperationSettings();
  }

  /**
   * Returns the object with the settings used for calls to updateAwsCluster.
   *
   * @deprecated This method is deprecated and will be removed in the next major version update.
   */
  @Deprecated
  public UnaryCallSettings<UpdateAwsClusterRequest, Operation> updateAwsClusterSettings() {
    return ((AwsClustersStubSettings) getStubSettings()).updateAwsClusterSettings();
  }

  /**
   * Returns the object with the settings used for calls to updateAwsCluster.
   *
   * @deprecated This method is deprecated and will be removed in the next major version update.
   */
  @Deprecated
  public OperationCallSettings<UpdateAwsClusterRequest, AwsCluster, OperationMetadata>
      updateAwsClusterOperationSettings() {
    return ((AwsClustersStubSettings) getStubSettings()).updateAwsClusterOperationSettings();
  }

  /**
   * Returns the object with the settings used for calls to getAwsCluster.
   *
   * @deprecated This method is deprecated and will be removed in the next major version update.
   */
  @Deprecated
  public UnaryCallSettings<GetAwsClusterRequest, AwsCluster> getAwsClusterSettings() {
    return ((AwsClustersStubSettings) getStubSettings()).getAwsClusterSettings();
  }

  /**
   * Returns the object with the settings used for calls to listAwsClusters.
   *
   * @deprecated This method is deprecated and will be removed in the next major version update.
   */
  @Deprecated
  public PagedCallSettings<
          ListAwsClustersRequest, ListAwsClustersResponse, ListAwsClustersPagedResponse>
      listAwsClustersSettings() {
    return ((AwsClustersStubSettings) getStubSettings()).listAwsClustersSettings();
  }

  /**
   * Returns the object with the settings used for calls to deleteAwsCluster.
   *
   * @deprecated This method is deprecated and will be removed in the next major version update.
   */
  @Deprecated
  public UnaryCallSettings<DeleteAwsClusterRequest, Operation> deleteAwsClusterSettings() {
    return ((AwsClustersStubSettings) getStubSettings()).deleteAwsClusterSettings();
  }

  /**
   * Returns the object with the settings used for calls to deleteAwsCluster.
   *
   * @deprecated This method is deprecated and will be removed in the next major version update.
   */
  @Deprecated
  public OperationCallSettings<DeleteAwsClusterRequest, Empty, OperationMetadata>
      deleteAwsClusterOperationSettings() {
    return ((AwsClustersStubSettings) getStubSettings()).deleteAwsClusterOperationSettings();
  }

  /**
   * Returns the object with the settings used for calls to generateAwsClusterAgentToken.
   *
   * @deprecated This method is deprecated and will be removed in the next major version update.
   */
  @Deprecated
  public UnaryCallSettings<
          GenerateAwsClusterAgentTokenRequest, GenerateAwsClusterAgentTokenResponse>
      generateAwsClusterAgentTokenSettings() {
    return ((AwsClustersStubSettings) getStubSettings()).generateAwsClusterAgentTokenSettings();
  }

  /**
   * Returns the object with the settings used for calls to generateAwsAccessToken.
   *
   * @deprecated This method is deprecated and will be removed in the next major version update.
   */
  @Deprecated
  public UnaryCallSettings<GenerateAwsAccessTokenRequest, GenerateAwsAccessTokenResponse>
      generateAwsAccessTokenSettings() {
    return ((AwsClustersStubSettings) getStubSettings()).generateAwsAccessTokenSettings();
  }

  /**
   * Returns the object with the settings used for calls to createAwsNodePool.
   *
   * @deprecated This method is deprecated and will be removed in the next major version update.
   */
  @Deprecated
  public UnaryCallSettings<CreateAwsNodePoolRequest, Operation> createAwsNodePoolSettings() {
    return ((AwsClustersStubSettings) getStubSettings()).createAwsNodePoolSettings();
  }

  /**
   * Returns the object with the settings used for calls to createAwsNodePool.
   *
   * @deprecated This method is deprecated and will be removed in the next major version update.
   */
  @Deprecated
  public OperationCallSettings<CreateAwsNodePoolRequest, AwsNodePool, OperationMetadata>
      createAwsNodePoolOperationSettings() {
    return ((AwsClustersStubSettings) getStubSettings()).createAwsNodePoolOperationSettings();
  }

  /**
   * Returns the object with the settings used for calls to updateAwsNodePool.
   *
   * @deprecated This method is deprecated and will be removed in the next major version update.
   */
  @Deprecated
  public UnaryCallSettings<UpdateAwsNodePoolRequest, Operation> updateAwsNodePoolSettings() {
    return ((AwsClustersStubSettings) getStubSettings()).updateAwsNodePoolSettings();
  }

  /**
   * Returns the object with the settings used for calls to updateAwsNodePool.
   *
   * @deprecated This method is deprecated and will be removed in the next major version update.
   */
  @Deprecated
  public OperationCallSettings<UpdateAwsNodePoolRequest, AwsNodePool, OperationMetadata>
      updateAwsNodePoolOperationSettings() {
    return ((AwsClustersStubSettings) getStubSettings()).updateAwsNodePoolOperationSettings();
  }

  /**
   * Returns the object with the settings used for calls to rollbackAwsNodePoolUpdate.
   *
   * @deprecated This method is deprecated and will be removed in the next major version update.
   */
  @Deprecated
  public UnaryCallSettings<RollbackAwsNodePoolUpdateRequest, Operation>
      rollbackAwsNodePoolUpdateSettings() {
    return ((AwsClustersStubSettings) getStubSettings()).rollbackAwsNodePoolUpdateSettings();
  }

  /**
   * Returns the object with the settings used for calls to rollbackAwsNodePoolUpdate.
   *
   * @deprecated This method is deprecated and will be removed in the next major version update.
   */
  @Deprecated
  public OperationCallSettings<RollbackAwsNodePoolUpdateRequest, AwsNodePool, OperationMetadata>
      rollbackAwsNodePoolUpdateOperationSettings() {
    return ((AwsClustersStubSettings) getStubSettings())
        .rollbackAwsNodePoolUpdateOperationSettings();
  }

  /**
   * Returns the object with the settings used for calls to getAwsNodePool.
   *
   * @deprecated This method is deprecated and will be removed in the next major version update.
   */
  @Deprecated
  public UnaryCallSettings<GetAwsNodePoolRequest, AwsNodePool> getAwsNodePoolSettings() {
    return ((AwsClustersStubSettings) getStubSettings()).getAwsNodePoolSettings();
  }

  /**
   * Returns the object with the settings used for calls to listAwsNodePools.
   *
   * @deprecated This method is deprecated and will be removed in the next major version update.
   */
  @Deprecated
  public PagedCallSettings<
          ListAwsNodePoolsRequest, ListAwsNodePoolsResponse, ListAwsNodePoolsPagedResponse>
      listAwsNodePoolsSettings() {
    return ((AwsClustersStubSettings) getStubSettings()).listAwsNodePoolsSettings();
  }

  /**
   * Returns the object with the settings used for calls to deleteAwsNodePool.
   *
   * @deprecated This method is deprecated and will be removed in the next major version update.
   */
  @Deprecated
  public UnaryCallSettings<DeleteAwsNodePoolRequest, Operation> deleteAwsNodePoolSettings() {
    return ((AwsClustersStubSettings) getStubSettings()).deleteAwsNodePoolSettings();
  }

  /**
   * Returns the object with the settings used for calls to deleteAwsNodePool.
   *
   * @deprecated This method is deprecated and will be removed in the next major version update.
   */
  @Deprecated
  public OperationCallSettings<DeleteAwsNodePoolRequest, Empty, OperationMetadata>
      deleteAwsNodePoolOperationSettings() {
    return ((AwsClustersStubSettings) getStubSettings()).deleteAwsNodePoolOperationSettings();
  }

  /**
   * Returns the object with the settings used for calls to getAwsOpenIdConfig.
   *
   * @deprecated This method is deprecated and will be removed in the next major version update.
   */
  @Deprecated
  public UnaryCallSettings<GetAwsOpenIdConfigRequest, AwsOpenIdConfig>
      getAwsOpenIdConfigSettings() {
    return ((AwsClustersStubSettings) getStubSettings()).getAwsOpenIdConfigSettings();
  }

  /**
   * Returns the object with the settings used for calls to getAwsJsonWebKeys.
   *
   * @deprecated This method is deprecated and will be removed in the next major version update.
   */
  @Deprecated
  public UnaryCallSettings<GetAwsJsonWebKeysRequest, AwsJsonWebKeys> getAwsJsonWebKeysSettings() {
    return ((AwsClustersStubSettings) getStubSettings()).getAwsJsonWebKeysSettings();
  }

  /**
   * Returns the object with the settings used for calls to getAwsServerConfig.
   *
   * @deprecated This method is deprecated and will be removed in the next major version update.
   */
  @Deprecated
  public UnaryCallSettings<GetAwsServerConfigRequest, AwsServerConfig>
      getAwsServerConfigSettings() {
    return ((AwsClustersStubSettings) getStubSettings()).getAwsServerConfigSettings();
  }

  public static final AwsClustersSettings create(AwsClustersStubSettings stub) throws IOException {
    return new AwsClustersSettings.Builder(stub.toBuilder()).build();
  }

  /** Returns a builder for the default ExecutorProvider for this service. */
  public static InstantiatingExecutorProvider.Builder defaultExecutorProviderBuilder() {
    return AwsClustersStubSettings.defaultExecutorProviderBuilder();
  }

  /** Returns the default service endpoint. */
  public static String getDefaultEndpoint() {
    return AwsClustersStubSettings.getDefaultEndpoint();
  }

  /** Returns the default service scopes. */
  public static List<String> getDefaultServiceScopes() {
    return AwsClustersStubSettings.getDefaultServiceScopes();
  }

  /** Returns a builder for the default credentials for this service. */
  public static GoogleCredentialsProvider.Builder defaultCredentialsProviderBuilder() {
    return AwsClustersStubSettings.defaultCredentialsProviderBuilder();
  }

  /** Returns a builder for the default gRPC ChannelProvider for this service. */
  public static InstantiatingGrpcChannelProvider.Builder defaultGrpcTransportProviderBuilder() {
    return AwsClustersStubSettings.defaultGrpcTransportProviderBuilder();
  }

  /** Returns a builder for the default REST ChannelProvider for this service. */
  @BetaApi
  public static InstantiatingHttpJsonChannelProvider.Builder
      defaultHttpJsonTransportProviderBuilder() {
    return AwsClustersStubSettings.defaultHttpJsonTransportProviderBuilder();
  }

  public static TransportChannelProvider defaultTransportChannelProvider() {
    return AwsClustersStubSettings.defaultTransportChannelProvider();
  }

  public static ApiClientHeaderProvider.Builder defaultApiClientHeaderProviderBuilder() {
    return AwsClustersStubSettings.defaultApiClientHeaderProviderBuilder();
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

  protected AwsClustersSettings(Builder settingsBuilder) throws IOException {
    super(settingsBuilder);
  }

  /** Builder for AwsClustersSettings. */
  public static class Builder extends ClientSettings.Builder<AwsClustersSettings, Builder> {

    protected Builder() throws IOException {
      this(((ClientContext) null));
    }

    protected Builder(@Nullable ClientContext clientContext) {
      super(AwsClustersStubSettings.newBuilder(clientContext));
    }

    protected Builder(AwsClustersSettings settings) {
      super(settings.getStubSettings().toBuilder());
    }

    protected Builder(AwsClustersStubSettings.Builder stubSettings) {
      super(stubSettings);
    }

    private static Builder createDefault() {
      return new Builder(AwsClustersStubSettings.newBuilder());
    }

    private static Builder createHttpJsonDefault() {
      return new Builder(AwsClustersStubSettings.newHttpJsonBuilder());
    }

    public AwsClustersStubSettings.Builder getStubSettingsBuilder() {
      return ((AwsClustersStubSettings.Builder) getStubSettings());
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

    /**
     * Returns the builder for the settings used for calls to createAwsCluster.
     *
     * @deprecated This method is deprecated and will be removed in the next major version update.
     */
    @Deprecated
    public UnaryCallSettings.Builder<CreateAwsClusterRequest, Operation>
        createAwsClusterSettings() {
      return getStubSettingsBuilder().createAwsClusterSettings();
    }

    /**
     * Returns the builder for the settings used for calls to createAwsCluster.
     *
     * @deprecated This method is deprecated and will be removed in the next major version update.
     */
    @Deprecated
    public OperationCallSettings.Builder<CreateAwsClusterRequest, AwsCluster, OperationMetadata>
        createAwsClusterOperationSettings() {
      return getStubSettingsBuilder().createAwsClusterOperationSettings();
    }

    /**
     * Returns the builder for the settings used for calls to updateAwsCluster.
     *
     * @deprecated This method is deprecated and will be removed in the next major version update.
     */
    @Deprecated
    public UnaryCallSettings.Builder<UpdateAwsClusterRequest, Operation>
        updateAwsClusterSettings() {
      return getStubSettingsBuilder().updateAwsClusterSettings();
    }

    /**
     * Returns the builder for the settings used for calls to updateAwsCluster.
     *
     * @deprecated This method is deprecated and will be removed in the next major version update.
     */
    @Deprecated
    public OperationCallSettings.Builder<UpdateAwsClusterRequest, AwsCluster, OperationMetadata>
        updateAwsClusterOperationSettings() {
      return getStubSettingsBuilder().updateAwsClusterOperationSettings();
    }

    /**
     * Returns the builder for the settings used for calls to getAwsCluster.
     *
     * @deprecated This method is deprecated and will be removed in the next major version update.
     */
    @Deprecated
    public UnaryCallSettings.Builder<GetAwsClusterRequest, AwsCluster> getAwsClusterSettings() {
      return getStubSettingsBuilder().getAwsClusterSettings();
    }

    /**
     * Returns the builder for the settings used for calls to listAwsClusters.
     *
     * @deprecated This method is deprecated and will be removed in the next major version update.
     */
    @Deprecated
    public PagedCallSettings.Builder<
            ListAwsClustersRequest, ListAwsClustersResponse, ListAwsClustersPagedResponse>
        listAwsClustersSettings() {
      return getStubSettingsBuilder().listAwsClustersSettings();
    }

    /**
     * Returns the builder for the settings used for calls to deleteAwsCluster.
     *
     * @deprecated This method is deprecated and will be removed in the next major version update.
     */
    @Deprecated
    public UnaryCallSettings.Builder<DeleteAwsClusterRequest, Operation>
        deleteAwsClusterSettings() {
      return getStubSettingsBuilder().deleteAwsClusterSettings();
    }

    /**
     * Returns the builder for the settings used for calls to deleteAwsCluster.
     *
     * @deprecated This method is deprecated and will be removed in the next major version update.
     */
    @Deprecated
    public OperationCallSettings.Builder<DeleteAwsClusterRequest, Empty, OperationMetadata>
        deleteAwsClusterOperationSettings() {
      return getStubSettingsBuilder().deleteAwsClusterOperationSettings();
    }

    /**
     * Returns the builder for the settings used for calls to generateAwsClusterAgentToken.
     *
     * @deprecated This method is deprecated and will be removed in the next major version update.
     */
    @Deprecated
    public UnaryCallSettings.Builder<
            GenerateAwsClusterAgentTokenRequest, GenerateAwsClusterAgentTokenResponse>
        generateAwsClusterAgentTokenSettings() {
      return getStubSettingsBuilder().generateAwsClusterAgentTokenSettings();
    }

    /**
     * Returns the builder for the settings used for calls to generateAwsAccessToken.
     *
     * @deprecated This method is deprecated and will be removed in the next major version update.
     */
    @Deprecated
    public UnaryCallSettings.Builder<GenerateAwsAccessTokenRequest, GenerateAwsAccessTokenResponse>
        generateAwsAccessTokenSettings() {
      return getStubSettingsBuilder().generateAwsAccessTokenSettings();
    }

    /**
     * Returns the builder for the settings used for calls to createAwsNodePool.
     *
     * @deprecated This method is deprecated and will be removed in the next major version update.
     */
    @Deprecated
    public UnaryCallSettings.Builder<CreateAwsNodePoolRequest, Operation>
        createAwsNodePoolSettings() {
      return getStubSettingsBuilder().createAwsNodePoolSettings();
    }

    /**
     * Returns the builder for the settings used for calls to createAwsNodePool.
     *
     * @deprecated This method is deprecated and will be removed in the next major version update.
     */
    @Deprecated
    public OperationCallSettings.Builder<CreateAwsNodePoolRequest, AwsNodePool, OperationMetadata>
        createAwsNodePoolOperationSettings() {
      return getStubSettingsBuilder().createAwsNodePoolOperationSettings();
    }

    /**
     * Returns the builder for the settings used for calls to updateAwsNodePool.
     *
     * @deprecated This method is deprecated and will be removed in the next major version update.
     */
    @Deprecated
    public UnaryCallSettings.Builder<UpdateAwsNodePoolRequest, Operation>
        updateAwsNodePoolSettings() {
      return getStubSettingsBuilder().updateAwsNodePoolSettings();
    }

    /**
     * Returns the builder for the settings used for calls to updateAwsNodePool.
     *
     * @deprecated This method is deprecated and will be removed in the next major version update.
     */
    @Deprecated
    public OperationCallSettings.Builder<UpdateAwsNodePoolRequest, AwsNodePool, OperationMetadata>
        updateAwsNodePoolOperationSettings() {
      return getStubSettingsBuilder().updateAwsNodePoolOperationSettings();
    }

    /**
     * Returns the builder for the settings used for calls to rollbackAwsNodePoolUpdate.
     *
     * @deprecated This method is deprecated and will be removed in the next major version update.
     */
    @Deprecated
    public UnaryCallSettings.Builder<RollbackAwsNodePoolUpdateRequest, Operation>
        rollbackAwsNodePoolUpdateSettings() {
      return getStubSettingsBuilder().rollbackAwsNodePoolUpdateSettings();
    }

    /**
     * Returns the builder for the settings used for calls to rollbackAwsNodePoolUpdate.
     *
     * @deprecated This method is deprecated and will be removed in the next major version update.
     */
    @Deprecated
    public OperationCallSettings.Builder<
            RollbackAwsNodePoolUpdateRequest, AwsNodePool, OperationMetadata>
        rollbackAwsNodePoolUpdateOperationSettings() {
      return getStubSettingsBuilder().rollbackAwsNodePoolUpdateOperationSettings();
    }

    /**
     * Returns the builder for the settings used for calls to getAwsNodePool.
     *
     * @deprecated This method is deprecated and will be removed in the next major version update.
     */
    @Deprecated
    public UnaryCallSettings.Builder<GetAwsNodePoolRequest, AwsNodePool> getAwsNodePoolSettings() {
      return getStubSettingsBuilder().getAwsNodePoolSettings();
    }

    /**
     * Returns the builder for the settings used for calls to listAwsNodePools.
     *
     * @deprecated This method is deprecated and will be removed in the next major version update.
     */
    @Deprecated
    public PagedCallSettings.Builder<
            ListAwsNodePoolsRequest, ListAwsNodePoolsResponse, ListAwsNodePoolsPagedResponse>
        listAwsNodePoolsSettings() {
      return getStubSettingsBuilder().listAwsNodePoolsSettings();
    }

    /**
     * Returns the builder for the settings used for calls to deleteAwsNodePool.
     *
     * @deprecated This method is deprecated and will be removed in the next major version update.
     */
    @Deprecated
    public UnaryCallSettings.Builder<DeleteAwsNodePoolRequest, Operation>
        deleteAwsNodePoolSettings() {
      return getStubSettingsBuilder().deleteAwsNodePoolSettings();
    }

    /**
     * Returns the builder for the settings used for calls to deleteAwsNodePool.
     *
     * @deprecated This method is deprecated and will be removed in the next major version update.
     */
    @Deprecated
    public OperationCallSettings.Builder<DeleteAwsNodePoolRequest, Empty, OperationMetadata>
        deleteAwsNodePoolOperationSettings() {
      return getStubSettingsBuilder().deleteAwsNodePoolOperationSettings();
    }

    /**
     * Returns the builder for the settings used for calls to getAwsOpenIdConfig.
     *
     * @deprecated This method is deprecated and will be removed in the next major version update.
     */
    @Deprecated
    public UnaryCallSettings.Builder<GetAwsOpenIdConfigRequest, AwsOpenIdConfig>
        getAwsOpenIdConfigSettings() {
      return getStubSettingsBuilder().getAwsOpenIdConfigSettings();
    }

    /**
     * Returns the builder for the settings used for calls to getAwsJsonWebKeys.
     *
     * @deprecated This method is deprecated and will be removed in the next major version update.
     */
    @Deprecated
    public UnaryCallSettings.Builder<GetAwsJsonWebKeysRequest, AwsJsonWebKeys>
        getAwsJsonWebKeysSettings() {
      return getStubSettingsBuilder().getAwsJsonWebKeysSettings();
    }

    /**
     * Returns the builder for the settings used for calls to getAwsServerConfig.
     *
     * @deprecated This method is deprecated and will be removed in the next major version update.
     */
    @Deprecated
    public UnaryCallSettings.Builder<GetAwsServerConfigRequest, AwsServerConfig>
        getAwsServerConfigSettings() {
      return getStubSettingsBuilder().getAwsServerConfigSettings();
    }

    @Override
    public AwsClustersSettings build() throws IOException {
      return new AwsClustersSettings(this);
    }
  }
}

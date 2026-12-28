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

package com.google.cloud.capacityplanner.v1beta;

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
import com.google.api.gax.rpc.TransportChannelProvider;
import com.google.api.gax.rpc.UnaryCallSettings;
import com.google.cloud.capacityplanner.v1beta.stub.UsageServiceStubSettings;
import com.google.longrunning.Operation;
import java.io.IOException;
import java.util.List;
import javax.annotation.Generated;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

// AUTO-GENERATED DOCUMENTATION AND CLASS.
/**
 * Settings class to configure an instance of {@link UsageServiceClient}.
 *
 * <p>The default instance has everything set to sensible defaults:
 *
 * <ul>
 *   <li>The default service address (capacityplanner.googleapis.com) and default port (443) are
 *       used.
 *   <li>Credentials are acquired automatically through Application Default Credentials.
 *   <li>Retries are configured for idempotent methods but not for non-idempotent methods.
 * </ul>
 *
 * <p>The builder of this class is recursive, so contained classes are themselves builders. When
 * build() is called, the tree of builders is called to create the complete settings object.
 *
 * <p>For example, to set the <a
 * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.retrying.RetrySettings">RetrySettings</a>
 * of queryUsageHistories:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * UsageServiceSettings.Builder usageServiceSettingsBuilder = UsageServiceSettings.newBuilder();
 * usageServiceSettingsBuilder
 *     .queryUsageHistoriesSettings()
 *     .setRetrySettings(
 *         usageServiceSettingsBuilder
 *             .queryUsageHistoriesSettings()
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
 * UsageServiceSettings usageServiceSettings = usageServiceSettingsBuilder.build();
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
 * exportUsageHistories:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * UsageServiceSettings.Builder usageServiceSettingsBuilder = UsageServiceSettings.newBuilder();
 * TimedRetryAlgorithm timedRetryAlgorithm =
 *     OperationalTimedPollAlgorithm.create(
 *         RetrySettings.newBuilder()
 *             .setInitialRetryDelayDuration(Duration.ofMillis(500))
 *             .setRetryDelayMultiplier(1.5)
 *             .setMaxRetryDelayDuration(Duration.ofMillis(5000))
 *             .setTotalTimeoutDuration(Duration.ofHours(24))
 *             .build());
 * usageServiceSettingsBuilder
 *     .createClusterOperationSettings()
 *     .setPollingAlgorithm(timedRetryAlgorithm)
 *     .build();
 * }</pre>
 */
@NullMarked
@BetaApi
@Generated("by gapic-generator-java")
public class UsageServiceSettings extends ClientSettings<UsageServiceSettings> {

  /** Returns the object with the settings used for calls to queryUsageHistories. */
  public UnaryCallSettings<QueryUsageHistoriesRequest, QueryUsageHistoriesResponse>
      queryUsageHistoriesSettings() {
    return ((UsageServiceStubSettings) getStubSettings()).queryUsageHistoriesSettings();
  }

  /** Returns the object with the settings used for calls to queryForecasts. */
  public UnaryCallSettings<QueryForecastsRequest, QueryForecastsResponse> queryForecastsSettings() {
    return ((UsageServiceStubSettings) getStubSettings()).queryForecastsSettings();
  }

  /** Returns the object with the settings used for calls to queryReservations. */
  public UnaryCallSettings<QueryReservationsRequest, QueryReservationsResponse>
      queryReservationsSettings() {
    return ((UsageServiceStubSettings) getStubSettings()).queryReservationsSettings();
  }

  /** Returns the object with the settings used for calls to exportUsageHistories. */
  public UnaryCallSettings<ExportUsageHistoriesRequest, Operation> exportUsageHistoriesSettings() {
    return ((UsageServiceStubSettings) getStubSettings()).exportUsageHistoriesSettings();
  }

  /** Returns the object with the settings used for calls to exportUsageHistories. */
  public OperationCallSettings<
          ExportUsageHistoriesRequest, ExportUsageHistoriesResponse, OperationMetadata>
      exportUsageHistoriesOperationSettings() {
    return ((UsageServiceStubSettings) getStubSettings()).exportUsageHistoriesOperationSettings();
  }

  /** Returns the object with the settings used for calls to exportForecasts. */
  public UnaryCallSettings<ExportForecastsRequest, Operation> exportForecastsSettings() {
    return ((UsageServiceStubSettings) getStubSettings()).exportForecastsSettings();
  }

  /** Returns the object with the settings used for calls to exportForecasts. */
  public OperationCallSettings<ExportForecastsRequest, ExportForecastsResponse, OperationMetadata>
      exportForecastsOperationSettings() {
    return ((UsageServiceStubSettings) getStubSettings()).exportForecastsOperationSettings();
  }

  /** Returns the object with the settings used for calls to exportReservationsUsage. */
  public UnaryCallSettings<ExportReservationsUsageRequest, Operation>
      exportReservationsUsageSettings() {
    return ((UsageServiceStubSettings) getStubSettings()).exportReservationsUsageSettings();
  }

  /** Returns the object with the settings used for calls to exportReservationsUsage. */
  public OperationCallSettings<
          ExportReservationsUsageRequest, ExportReservationsUsageResponse, OperationMetadata>
      exportReservationsUsageOperationSettings() {
    return ((UsageServiceStubSettings) getStubSettings())
        .exportReservationsUsageOperationSettings();
  }

  public static final UsageServiceSettings create(UsageServiceStubSettings stub)
      throws IOException {
    return new UsageServiceSettings.Builder(stub.toBuilder()).build();
  }

  /** Returns a builder for the default ExecutorProvider for this service. */
  public static InstantiatingExecutorProvider.Builder defaultExecutorProviderBuilder() {
    return UsageServiceStubSettings.defaultExecutorProviderBuilder();
  }

  /** Returns the default service endpoint. */
  public static String getDefaultEndpoint() {
    return UsageServiceStubSettings.getDefaultEndpoint();
  }

  /** Returns the default service scopes. */
  public static List<String> getDefaultServiceScopes() {
    return UsageServiceStubSettings.getDefaultServiceScopes();
  }

  /** Returns a builder for the default credentials for this service. */
  public static GoogleCredentialsProvider.Builder defaultCredentialsProviderBuilder() {
    return UsageServiceStubSettings.defaultCredentialsProviderBuilder();
  }

  /** Returns a builder for the default gRPC ChannelProvider for this service. */
  public static InstantiatingGrpcChannelProvider.Builder defaultGrpcTransportProviderBuilder() {
    return UsageServiceStubSettings.defaultGrpcTransportProviderBuilder();
  }

  /** Returns a builder for the default REST ChannelProvider for this service. */
  @BetaApi
  public static InstantiatingHttpJsonChannelProvider.Builder
      defaultHttpJsonTransportProviderBuilder() {
    return UsageServiceStubSettings.defaultHttpJsonTransportProviderBuilder();
  }

  public static TransportChannelProvider defaultTransportChannelProvider() {
    return UsageServiceStubSettings.defaultTransportChannelProvider();
  }

  public static ApiClientHeaderProvider.Builder defaultApiClientHeaderProviderBuilder() {
    return UsageServiceStubSettings.defaultApiClientHeaderProviderBuilder();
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

  protected UsageServiceSettings(Builder settingsBuilder) throws IOException {
    super(settingsBuilder);
  }

  /** Builder for UsageServiceSettings. */
  public static class Builder extends ClientSettings.Builder<UsageServiceSettings, Builder> {

    protected Builder() throws IOException {
      this(((ClientContext) null));
    }

    protected Builder(@Nullable ClientContext clientContext) {
      super(UsageServiceStubSettings.newBuilder(clientContext));
    }

    protected Builder(UsageServiceSettings settings) {
      super(settings.getStubSettings().toBuilder());
    }

    protected Builder(UsageServiceStubSettings.Builder stubSettings) {
      super(stubSettings);
    }

    private static Builder createDefault() {
      return new Builder(UsageServiceStubSettings.newBuilder());
    }

    private static Builder createHttpJsonDefault() {
      return new Builder(UsageServiceStubSettings.newHttpJsonBuilder());
    }

    public UsageServiceStubSettings.Builder getStubSettingsBuilder() {
      return ((UsageServiceStubSettings.Builder) getStubSettings());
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

    /** Returns the builder for the settings used for calls to queryUsageHistories. */
    public UnaryCallSettings.Builder<QueryUsageHistoriesRequest, QueryUsageHistoriesResponse>
        queryUsageHistoriesSettings() {
      return getStubSettingsBuilder().queryUsageHistoriesSettings();
    }

    /** Returns the builder for the settings used for calls to queryForecasts. */
    public UnaryCallSettings.Builder<QueryForecastsRequest, QueryForecastsResponse>
        queryForecastsSettings() {
      return getStubSettingsBuilder().queryForecastsSettings();
    }

    /** Returns the builder for the settings used for calls to queryReservations. */
    public UnaryCallSettings.Builder<QueryReservationsRequest, QueryReservationsResponse>
        queryReservationsSettings() {
      return getStubSettingsBuilder().queryReservationsSettings();
    }

    /** Returns the builder for the settings used for calls to exportUsageHistories. */
    public UnaryCallSettings.Builder<ExportUsageHistoriesRequest, Operation>
        exportUsageHistoriesSettings() {
      return getStubSettingsBuilder().exportUsageHistoriesSettings();
    }

    /** Returns the builder for the settings used for calls to exportUsageHistories. */
    public OperationCallSettings.Builder<
            ExportUsageHistoriesRequest, ExportUsageHistoriesResponse, OperationMetadata>
        exportUsageHistoriesOperationSettings() {
      return getStubSettingsBuilder().exportUsageHistoriesOperationSettings();
    }

    /** Returns the builder for the settings used for calls to exportForecasts. */
    public UnaryCallSettings.Builder<ExportForecastsRequest, Operation> exportForecastsSettings() {
      return getStubSettingsBuilder().exportForecastsSettings();
    }

    /** Returns the builder for the settings used for calls to exportForecasts. */
    public OperationCallSettings.Builder<
            ExportForecastsRequest, ExportForecastsResponse, OperationMetadata>
        exportForecastsOperationSettings() {
      return getStubSettingsBuilder().exportForecastsOperationSettings();
    }

    /** Returns the builder for the settings used for calls to exportReservationsUsage. */
    public UnaryCallSettings.Builder<ExportReservationsUsageRequest, Operation>
        exportReservationsUsageSettings() {
      return getStubSettingsBuilder().exportReservationsUsageSettings();
    }

    /** Returns the builder for the settings used for calls to exportReservationsUsage. */
    public OperationCallSettings.Builder<
            ExportReservationsUsageRequest, ExportReservationsUsageResponse, OperationMetadata>
        exportReservationsUsageOperationSettings() {
      return getStubSettingsBuilder().exportReservationsUsageOperationSettings();
    }

    @Override
    public UsageServiceSettings build() throws IOException {
      return new UsageServiceSettings(this);
    }
  }
}

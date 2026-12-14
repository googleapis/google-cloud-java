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

package com.google.cloud.databasecenter.v1beta;

import static com.google.cloud.databasecenter.v1beta.DatabaseCenterClient.AggregateFleetPagedResponse;
import static com.google.cloud.databasecenter.v1beta.DatabaseCenterClient.AggregateQueryStatsPagedResponse;
import static com.google.cloud.databasecenter.v1beta.DatabaseCenterClient.QueryDatabaseResourceGroupsPagedResponse;
import static com.google.cloud.databasecenter.v1beta.DatabaseCenterClient.QueryIssuesPagedResponse;
import static com.google.cloud.databasecenter.v1beta.DatabaseCenterClient.QueryProductsPagedResponse;

import com.google.api.core.ApiFunction;
import com.google.api.core.BetaApi;
import com.google.api.gax.core.GoogleCredentialsProvider;
import com.google.api.gax.core.InstantiatingExecutorProvider;
import com.google.api.gax.grpc.InstantiatingGrpcChannelProvider;
import com.google.api.gax.httpjson.InstantiatingHttpJsonChannelProvider;
import com.google.api.gax.rpc.ApiClientHeaderProvider;
import com.google.api.gax.rpc.ClientContext;
import com.google.api.gax.rpc.ClientSettings;
import com.google.api.gax.rpc.PagedCallSettings;
import com.google.api.gax.rpc.TransportChannelProvider;
import com.google.api.gax.rpc.UnaryCallSettings;
import com.google.cloud.databasecenter.v1beta.stub.DatabaseCenterStubSettings;
import java.io.IOException;
import java.util.List;
import javax.annotation.Generated;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

// AUTO-GENERATED DOCUMENTATION AND CLASS.
/**
 * Settings class to configure an instance of {@link DatabaseCenterClient}.
 *
 * <p>The default instance has everything set to sensible defaults:
 *
 * <ul>
 *   <li>The default service address (databasecenter.googleapis.com) and default port (443) are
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
 * of aggregateIssueStats:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * DatabaseCenterSettings.Builder databaseCenterSettingsBuilder =
 *     DatabaseCenterSettings.newBuilder();
 * databaseCenterSettingsBuilder
 *     .aggregateIssueStatsSettings()
 *     .setRetrySettings(
 *         databaseCenterSettingsBuilder
 *             .aggregateIssueStatsSettings()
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
 * DatabaseCenterSettings databaseCenterSettings = databaseCenterSettingsBuilder.build();
 * }</pre>
 *
 * <p>Please refer to the <a href="https://docs.cloud.google.com/java/docs/client-retries">Client
 * Side Retry Guide</a> for additional support in setting retries.
 */
@NullMarked
@BetaApi
@Generated("by gapic-generator-java")
public class DatabaseCenterSettings extends ClientSettings<DatabaseCenterSettings> {

  /** Returns the object with the settings used for calls to queryProducts. */
  public PagedCallSettings<QueryProductsRequest, QueryProductsResponse, QueryProductsPagedResponse>
      queryProductsSettings() {
    return ((DatabaseCenterStubSettings) getStubSettings()).queryProductsSettings();
  }

  /** Returns the object with the settings used for calls to aggregateFleet. */
  public PagedCallSettings<
          AggregateFleetRequest, AggregateFleetResponse, AggregateFleetPagedResponse>
      aggregateFleetSettings() {
    return ((DatabaseCenterStubSettings) getStubSettings()).aggregateFleetSettings();
  }

  /** Returns the object with the settings used for calls to queryDatabaseResourceGroups. */
  public PagedCallSettings<
          QueryDatabaseResourceGroupsRequest,
          QueryDatabaseResourceGroupsResponse,
          QueryDatabaseResourceGroupsPagedResponse>
      queryDatabaseResourceGroupsSettings() {
    return ((DatabaseCenterStubSettings) getStubSettings()).queryDatabaseResourceGroupsSettings();
  }

  /** Returns the object with the settings used for calls to aggregateIssueStats. */
  public UnaryCallSettings<AggregateIssueStatsRequest, AggregateIssueStatsResponse>
      aggregateIssueStatsSettings() {
    return ((DatabaseCenterStubSettings) getStubSettings()).aggregateIssueStatsSettings();
  }

  /** Returns the object with the settings used for calls to aggregateQueryStats. */
  public PagedCallSettings<
          AggregateQueryStatsRequest, AggregateQueryStatsResponse, AggregateQueryStatsPagedResponse>
      aggregateQueryStatsSettings() {
    return ((DatabaseCenterStubSettings) getStubSettings()).aggregateQueryStatsSettings();
  }

  /** Returns the object with the settings used for calls to queryIssues. */
  public PagedCallSettings<QueryIssuesRequest, QueryIssuesResponse, QueryIssuesPagedResponse>
      queryIssuesSettings() {
    return ((DatabaseCenterStubSettings) getStubSettings()).queryIssuesSettings();
  }

  public static final DatabaseCenterSettings create(DatabaseCenterStubSettings stub)
      throws IOException {
    return new DatabaseCenterSettings.Builder(stub.toBuilder()).build();
  }

  /** Returns a builder for the default ExecutorProvider for this service. */
  public static InstantiatingExecutorProvider.Builder defaultExecutorProviderBuilder() {
    return DatabaseCenterStubSettings.defaultExecutorProviderBuilder();
  }

  /** Returns the default service endpoint. */
  public static String getDefaultEndpoint() {
    return DatabaseCenterStubSettings.getDefaultEndpoint();
  }

  /** Returns the default service scopes. */
  public static List<String> getDefaultServiceScopes() {
    return DatabaseCenterStubSettings.getDefaultServiceScopes();
  }

  /** Returns a builder for the default credentials for this service. */
  public static GoogleCredentialsProvider.Builder defaultCredentialsProviderBuilder() {
    return DatabaseCenterStubSettings.defaultCredentialsProviderBuilder();
  }

  /** Returns a builder for the default gRPC ChannelProvider for this service. */
  public static InstantiatingGrpcChannelProvider.Builder defaultGrpcTransportProviderBuilder() {
    return DatabaseCenterStubSettings.defaultGrpcTransportProviderBuilder();
  }

  /** Returns a builder for the default REST ChannelProvider for this service. */
  @BetaApi
  public static InstantiatingHttpJsonChannelProvider.Builder
      defaultHttpJsonTransportProviderBuilder() {
    return DatabaseCenterStubSettings.defaultHttpJsonTransportProviderBuilder();
  }

  public static TransportChannelProvider defaultTransportChannelProvider() {
    return DatabaseCenterStubSettings.defaultTransportChannelProvider();
  }

  public static ApiClientHeaderProvider.Builder defaultApiClientHeaderProviderBuilder() {
    return DatabaseCenterStubSettings.defaultApiClientHeaderProviderBuilder();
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

  protected DatabaseCenterSettings(Builder settingsBuilder) throws IOException {
    super(settingsBuilder);
  }

  /** Builder for DatabaseCenterSettings. */
  public static class Builder extends ClientSettings.Builder<DatabaseCenterSettings, Builder> {

    protected Builder() throws IOException {
      this(((ClientContext) null));
    }

    protected Builder(@Nullable ClientContext clientContext) {
      super(DatabaseCenterStubSettings.newBuilder(clientContext));
    }

    protected Builder(DatabaseCenterSettings settings) {
      super(settings.getStubSettings().toBuilder());
    }

    protected Builder(DatabaseCenterStubSettings.Builder stubSettings) {
      super(stubSettings);
    }

    private static Builder createDefault() {
      return new Builder(DatabaseCenterStubSettings.newBuilder());
    }

    private static Builder createHttpJsonDefault() {
      return new Builder(DatabaseCenterStubSettings.newHttpJsonBuilder());
    }

    public DatabaseCenterStubSettings.Builder getStubSettingsBuilder() {
      return ((DatabaseCenterStubSettings.Builder) getStubSettings());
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

    /** Returns the builder for the settings used for calls to queryProducts. */
    public PagedCallSettings.Builder<
            QueryProductsRequest, QueryProductsResponse, QueryProductsPagedResponse>
        queryProductsSettings() {
      return getStubSettingsBuilder().queryProductsSettings();
    }

    /** Returns the builder for the settings used for calls to aggregateFleet. */
    public PagedCallSettings.Builder<
            AggregateFleetRequest, AggregateFleetResponse, AggregateFleetPagedResponse>
        aggregateFleetSettings() {
      return getStubSettingsBuilder().aggregateFleetSettings();
    }

    /** Returns the builder for the settings used for calls to queryDatabaseResourceGroups. */
    public PagedCallSettings.Builder<
            QueryDatabaseResourceGroupsRequest,
            QueryDatabaseResourceGroupsResponse,
            QueryDatabaseResourceGroupsPagedResponse>
        queryDatabaseResourceGroupsSettings() {
      return getStubSettingsBuilder().queryDatabaseResourceGroupsSettings();
    }

    /** Returns the builder for the settings used for calls to aggregateIssueStats. */
    public UnaryCallSettings.Builder<AggregateIssueStatsRequest, AggregateIssueStatsResponse>
        aggregateIssueStatsSettings() {
      return getStubSettingsBuilder().aggregateIssueStatsSettings();
    }

    /** Returns the builder for the settings used for calls to aggregateQueryStats. */
    public PagedCallSettings.Builder<
            AggregateQueryStatsRequest,
            AggregateQueryStatsResponse,
            AggregateQueryStatsPagedResponse>
        aggregateQueryStatsSettings() {
      return getStubSettingsBuilder().aggregateQueryStatsSettings();
    }

    /** Returns the builder for the settings used for calls to queryIssues. */
    public PagedCallSettings.Builder<
            QueryIssuesRequest, QueryIssuesResponse, QueryIssuesPagedResponse>
        queryIssuesSettings() {
      return getStubSettingsBuilder().queryIssuesSettings();
    }

    @Override
    public DatabaseCenterSettings build() throws IOException {
      return new DatabaseCenterSettings(this);
    }
  }
}

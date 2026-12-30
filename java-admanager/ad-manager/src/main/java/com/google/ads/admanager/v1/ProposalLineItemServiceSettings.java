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

package com.google.ads.admanager.v1;

import static com.google.ads.admanager.v1.ProposalLineItemServiceClient.ListProposalLineItemsPagedResponse;

import com.google.ads.admanager.v1.stub.ProposalLineItemServiceStubSettings;
import com.google.api.core.ApiFunction;
import com.google.api.gax.core.GoogleCredentialsProvider;
import com.google.api.gax.core.InstantiatingExecutorProvider;
import com.google.api.gax.httpjson.InstantiatingHttpJsonChannelProvider;
import com.google.api.gax.rpc.ApiClientHeaderProvider;
import com.google.api.gax.rpc.ClientContext;
import com.google.api.gax.rpc.ClientSettings;
import com.google.api.gax.rpc.PagedCallSettings;
import com.google.api.gax.rpc.TransportChannelProvider;
import com.google.api.gax.rpc.UnaryCallSettings;
import java.io.IOException;
import java.util.List;
import javax.annotation.Generated;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

// AUTO-GENERATED DOCUMENTATION AND CLASS.
/**
 * Settings class to configure an instance of {@link ProposalLineItemServiceClient}.
 *
 * <p>The default instance has everything set to sensible defaults:
 *
 * <ul>
 *   <li>The default service address (admanager.googleapis.com) and default port (443) are used.
 *   <li>Credentials are acquired automatically through Application Default Credentials.
 *   <li>Retries are configured for idempotent methods but not for non-idempotent methods.
 * </ul>
 *
 * <p>The builder of this class is recursive, so contained classes are themselves builders. When
 * build() is called, the tree of builders is called to create the complete settings object.
 *
 * <p>For example, to set the <a
 * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.retrying.RetrySettings">RetrySettings</a>
 * of getProposalLineItem:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * ProposalLineItemServiceSettings.Builder proposalLineItemServiceSettingsBuilder =
 *     ProposalLineItemServiceSettings.newBuilder();
 * proposalLineItemServiceSettingsBuilder
 *     .getProposalLineItemSettings()
 *     .setRetrySettings(
 *         proposalLineItemServiceSettingsBuilder
 *             .getProposalLineItemSettings()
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
 * ProposalLineItemServiceSettings proposalLineItemServiceSettings =
 *     proposalLineItemServiceSettingsBuilder.build();
 * }</pre>
 *
 * <p>Please refer to the <a href="https://docs.cloud.google.com/java/docs/client-retries">Client
 * Side Retry Guide</a> for additional support in setting retries.
 */
@NullMarked
@Generated("by gapic-generator-java")
public class ProposalLineItemServiceSettings
    extends ClientSettings<ProposalLineItemServiceSettings> {

  /** Returns the object with the settings used for calls to getProposalLineItem. */
  public UnaryCallSettings<GetProposalLineItemRequest, ProposalLineItem>
      getProposalLineItemSettings() {
    return ((ProposalLineItemServiceStubSettings) getStubSettings()).getProposalLineItemSettings();
  }

  /** Returns the object with the settings used for calls to listProposalLineItems. */
  public PagedCallSettings<
          ListProposalLineItemsRequest,
          ListProposalLineItemsResponse,
          ListProposalLineItemsPagedResponse>
      listProposalLineItemsSettings() {
    return ((ProposalLineItemServiceStubSettings) getStubSettings())
        .listProposalLineItemsSettings();
  }

  /** Returns the object with the settings used for calls to createProposalLineItem. */
  public UnaryCallSettings<CreateProposalLineItemRequest, ProposalLineItem>
      createProposalLineItemSettings() {
    return ((ProposalLineItemServiceStubSettings) getStubSettings())
        .createProposalLineItemSettings();
  }

  /** Returns the object with the settings used for calls to batchCreateProposalLineItems. */
  public UnaryCallSettings<
          BatchCreateProposalLineItemsRequest, BatchCreateProposalLineItemsResponse>
      batchCreateProposalLineItemsSettings() {
    return ((ProposalLineItemServiceStubSettings) getStubSettings())
        .batchCreateProposalLineItemsSettings();
  }

  /** Returns the object with the settings used for calls to updateProposalLineItem. */
  public UnaryCallSettings<UpdateProposalLineItemRequest, ProposalLineItem>
      updateProposalLineItemSettings() {
    return ((ProposalLineItemServiceStubSettings) getStubSettings())
        .updateProposalLineItemSettings();
  }

  /** Returns the object with the settings used for calls to batchUpdateProposalLineItems. */
  public UnaryCallSettings<
          BatchUpdateProposalLineItemsRequest, BatchUpdateProposalLineItemsResponse>
      batchUpdateProposalLineItemsSettings() {
    return ((ProposalLineItemServiceStubSettings) getStubSettings())
        .batchUpdateProposalLineItemsSettings();
  }

  /** Returns the object with the settings used for calls to batchArchiveProposalLineItems. */
  public UnaryCallSettings<
          BatchArchiveProposalLineItemsRequest, BatchArchiveProposalLineItemsResponse>
      batchArchiveProposalLineItemsSettings() {
    return ((ProposalLineItemServiceStubSettings) getStubSettings())
        .batchArchiveProposalLineItemsSettings();
  }

  /** Returns the object with the settings used for calls to batchUnarchiveProposalLineItems. */
  public UnaryCallSettings<
          BatchUnarchiveProposalLineItemsRequest, BatchUnarchiveProposalLineItemsResponse>
      batchUnarchiveProposalLineItemsSettings() {
    return ((ProposalLineItemServiceStubSettings) getStubSettings())
        .batchUnarchiveProposalLineItemsSettings();
  }

  /** Returns the object with the settings used for calls to batchReleaseProposalLineItems. */
  public UnaryCallSettings<
          BatchReleaseProposalLineItemsRequest, BatchReleaseProposalLineItemsResponse>
      batchReleaseProposalLineItemsSettings() {
    return ((ProposalLineItemServiceStubSettings) getStubSettings())
        .batchReleaseProposalLineItemsSettings();
  }

  /** Returns the object with the settings used for calls to batchPauseProposalLineItems. */
  public UnaryCallSettings<BatchPauseProposalLineItemsRequest, BatchPauseProposalLineItemsResponse>
      batchPauseProposalLineItemsSettings() {
    return ((ProposalLineItemServiceStubSettings) getStubSettings())
        .batchPauseProposalLineItemsSettings();
  }

  /** Returns the object with the settings used for calls to batchResumeProposalLineItems. */
  public UnaryCallSettings<
          BatchResumeProposalLineItemsRequest, BatchResumeProposalLineItemsResponse>
      batchResumeProposalLineItemsSettings() {
    return ((ProposalLineItemServiceStubSettings) getStubSettings())
        .batchResumeProposalLineItemsSettings();
  }

  /** Returns the object with the settings used for calls to batchReserveProposalLineItems. */
  public UnaryCallSettings<
          BatchReserveProposalLineItemsRequest, BatchReserveProposalLineItemsResponse>
      batchReserveProposalLineItemsSettings() {
    return ((ProposalLineItemServiceStubSettings) getStubSettings())
        .batchReserveProposalLineItemsSettings();
  }

  public static final ProposalLineItemServiceSettings create(
      ProposalLineItemServiceStubSettings stub) throws IOException {
    return new ProposalLineItemServiceSettings.Builder(stub.toBuilder()).build();
  }

  /** Returns a builder for the default ExecutorProvider for this service. */
  public static InstantiatingExecutorProvider.Builder defaultExecutorProviderBuilder() {
    return ProposalLineItemServiceStubSettings.defaultExecutorProviderBuilder();
  }

  /** Returns the default service endpoint. */
  public static String getDefaultEndpoint() {
    return ProposalLineItemServiceStubSettings.getDefaultEndpoint();
  }

  /** Returns the default service scopes. */
  public static List<String> getDefaultServiceScopes() {
    return ProposalLineItemServiceStubSettings.getDefaultServiceScopes();
  }

  /** Returns a builder for the default credentials for this service. */
  public static GoogleCredentialsProvider.Builder defaultCredentialsProviderBuilder() {
    return ProposalLineItemServiceStubSettings.defaultCredentialsProviderBuilder();
  }

  /** Returns a builder for the default ChannelProvider for this service. */
  public static InstantiatingHttpJsonChannelProvider.Builder
      defaultHttpJsonTransportProviderBuilder() {
    return ProposalLineItemServiceStubSettings.defaultHttpJsonTransportProviderBuilder();
  }

  public static TransportChannelProvider defaultTransportChannelProvider() {
    return ProposalLineItemServiceStubSettings.defaultTransportChannelProvider();
  }

  public static ApiClientHeaderProvider.Builder defaultApiClientHeaderProviderBuilder() {
    return ProposalLineItemServiceStubSettings.defaultApiClientHeaderProviderBuilder();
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

  protected ProposalLineItemServiceSettings(Builder settingsBuilder) throws IOException {
    super(settingsBuilder);
  }

  /** Builder for ProposalLineItemServiceSettings. */
  public static class Builder
      extends ClientSettings.Builder<ProposalLineItemServiceSettings, Builder> {

    protected Builder() throws IOException {
      this(((ClientContext) null));
    }

    protected Builder(@Nullable ClientContext clientContext) {
      super(ProposalLineItemServiceStubSettings.newBuilder(clientContext));
    }

    protected Builder(ProposalLineItemServiceSettings settings) {
      super(settings.getStubSettings().toBuilder());
    }

    protected Builder(ProposalLineItemServiceStubSettings.Builder stubSettings) {
      super(stubSettings);
    }

    private static Builder createDefault() {
      return new Builder(ProposalLineItemServiceStubSettings.newBuilder());
    }

    public ProposalLineItemServiceStubSettings.Builder getStubSettingsBuilder() {
      return ((ProposalLineItemServiceStubSettings.Builder) getStubSettings());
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

    /** Returns the builder for the settings used for calls to getProposalLineItem. */
    public UnaryCallSettings.Builder<GetProposalLineItemRequest, ProposalLineItem>
        getProposalLineItemSettings() {
      return getStubSettingsBuilder().getProposalLineItemSettings();
    }

    /** Returns the builder for the settings used for calls to listProposalLineItems. */
    public PagedCallSettings.Builder<
            ListProposalLineItemsRequest,
            ListProposalLineItemsResponse,
            ListProposalLineItemsPagedResponse>
        listProposalLineItemsSettings() {
      return getStubSettingsBuilder().listProposalLineItemsSettings();
    }

    /** Returns the builder for the settings used for calls to createProposalLineItem. */
    public UnaryCallSettings.Builder<CreateProposalLineItemRequest, ProposalLineItem>
        createProposalLineItemSettings() {
      return getStubSettingsBuilder().createProposalLineItemSettings();
    }

    /** Returns the builder for the settings used for calls to batchCreateProposalLineItems. */
    public UnaryCallSettings.Builder<
            BatchCreateProposalLineItemsRequest, BatchCreateProposalLineItemsResponse>
        batchCreateProposalLineItemsSettings() {
      return getStubSettingsBuilder().batchCreateProposalLineItemsSettings();
    }

    /** Returns the builder for the settings used for calls to updateProposalLineItem. */
    public UnaryCallSettings.Builder<UpdateProposalLineItemRequest, ProposalLineItem>
        updateProposalLineItemSettings() {
      return getStubSettingsBuilder().updateProposalLineItemSettings();
    }

    /** Returns the builder for the settings used for calls to batchUpdateProposalLineItems. */
    public UnaryCallSettings.Builder<
            BatchUpdateProposalLineItemsRequest, BatchUpdateProposalLineItemsResponse>
        batchUpdateProposalLineItemsSettings() {
      return getStubSettingsBuilder().batchUpdateProposalLineItemsSettings();
    }

    /** Returns the builder for the settings used for calls to batchArchiveProposalLineItems. */
    public UnaryCallSettings.Builder<
            BatchArchiveProposalLineItemsRequest, BatchArchiveProposalLineItemsResponse>
        batchArchiveProposalLineItemsSettings() {
      return getStubSettingsBuilder().batchArchiveProposalLineItemsSettings();
    }

    /** Returns the builder for the settings used for calls to batchUnarchiveProposalLineItems. */
    public UnaryCallSettings.Builder<
            BatchUnarchiveProposalLineItemsRequest, BatchUnarchiveProposalLineItemsResponse>
        batchUnarchiveProposalLineItemsSettings() {
      return getStubSettingsBuilder().batchUnarchiveProposalLineItemsSettings();
    }

    /** Returns the builder for the settings used for calls to batchReleaseProposalLineItems. */
    public UnaryCallSettings.Builder<
            BatchReleaseProposalLineItemsRequest, BatchReleaseProposalLineItemsResponse>
        batchReleaseProposalLineItemsSettings() {
      return getStubSettingsBuilder().batchReleaseProposalLineItemsSettings();
    }

    /** Returns the builder for the settings used for calls to batchPauseProposalLineItems. */
    public UnaryCallSettings.Builder<
            BatchPauseProposalLineItemsRequest, BatchPauseProposalLineItemsResponse>
        batchPauseProposalLineItemsSettings() {
      return getStubSettingsBuilder().batchPauseProposalLineItemsSettings();
    }

    /** Returns the builder for the settings used for calls to batchResumeProposalLineItems. */
    public UnaryCallSettings.Builder<
            BatchResumeProposalLineItemsRequest, BatchResumeProposalLineItemsResponse>
        batchResumeProposalLineItemsSettings() {
      return getStubSettingsBuilder().batchResumeProposalLineItemsSettings();
    }

    /** Returns the builder for the settings used for calls to batchReserveProposalLineItems. */
    public UnaryCallSettings.Builder<
            BatchReserveProposalLineItemsRequest, BatchReserveProposalLineItemsResponse>
        batchReserveProposalLineItemsSettings() {
      return getStubSettingsBuilder().batchReserveProposalLineItemsSettings();
    }

    @Override
    public ProposalLineItemServiceSettings build() throws IOException {
      return new ProposalLineItemServiceSettings(this);
    }
  }
}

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

package com.google.ads.admanager.v1.stub;

import static com.google.ads.admanager.v1.ProposalLineItemServiceClient.ListProposalLineItemsPagedResponse;

import com.google.ads.admanager.v1.BatchArchiveProposalLineItemsRequest;
import com.google.ads.admanager.v1.BatchArchiveProposalLineItemsResponse;
import com.google.ads.admanager.v1.BatchCreateProposalLineItemsRequest;
import com.google.ads.admanager.v1.BatchCreateProposalLineItemsResponse;
import com.google.ads.admanager.v1.BatchPauseProposalLineItemsRequest;
import com.google.ads.admanager.v1.BatchPauseProposalLineItemsResponse;
import com.google.ads.admanager.v1.BatchReleaseProposalLineItemsRequest;
import com.google.ads.admanager.v1.BatchReleaseProposalLineItemsResponse;
import com.google.ads.admanager.v1.BatchReserveProposalLineItemsRequest;
import com.google.ads.admanager.v1.BatchReserveProposalLineItemsResponse;
import com.google.ads.admanager.v1.BatchResumeProposalLineItemsRequest;
import com.google.ads.admanager.v1.BatchResumeProposalLineItemsResponse;
import com.google.ads.admanager.v1.BatchUnarchiveProposalLineItemsRequest;
import com.google.ads.admanager.v1.BatchUnarchiveProposalLineItemsResponse;
import com.google.ads.admanager.v1.BatchUpdateProposalLineItemsRequest;
import com.google.ads.admanager.v1.BatchUpdateProposalLineItemsResponse;
import com.google.ads.admanager.v1.CreateProposalLineItemRequest;
import com.google.ads.admanager.v1.GetProposalLineItemRequest;
import com.google.ads.admanager.v1.ListProposalLineItemsRequest;
import com.google.ads.admanager.v1.ListProposalLineItemsResponse;
import com.google.ads.admanager.v1.ProposalLineItem;
import com.google.ads.admanager.v1.UpdateProposalLineItemRequest;
import com.google.api.core.ApiFunction;
import com.google.api.core.ApiFuture;
import com.google.api.core.ObsoleteApi;
import com.google.api.gax.core.GaxProperties;
import com.google.api.gax.core.GoogleCredentialsProvider;
import com.google.api.gax.core.InstantiatingExecutorProvider;
import com.google.api.gax.httpjson.GaxHttpJsonProperties;
import com.google.api.gax.httpjson.HttpJsonTransportChannel;
import com.google.api.gax.httpjson.InstantiatingHttpJsonChannelProvider;
import com.google.api.gax.retrying.RetrySettings;
import com.google.api.gax.rpc.ApiCallContext;
import com.google.api.gax.rpc.ApiClientHeaderProvider;
import com.google.api.gax.rpc.ClientContext;
import com.google.api.gax.rpc.LibraryMetadata;
import com.google.api.gax.rpc.PageContext;
import com.google.api.gax.rpc.PagedCallSettings;
import com.google.api.gax.rpc.PagedListDescriptor;
import com.google.api.gax.rpc.PagedListResponseFactory;
import com.google.api.gax.rpc.StatusCode;
import com.google.api.gax.rpc.StubSettings;
import com.google.api.gax.rpc.TransportChannelProvider;
import com.google.api.gax.rpc.UnaryCallSettings;
import com.google.api.gax.rpc.UnaryCallable;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Lists;
import java.io.IOException;
import java.util.List;
import javax.annotation.Generated;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

// AUTO-GENERATED DOCUMENTATION AND CLASS.
/**
 * Settings class to configure an instance of {@link ProposalLineItemServiceStub}.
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
 * ProposalLineItemServiceStubSettings.Builder proposalLineItemServiceSettingsBuilder =
 *     ProposalLineItemServiceStubSettings.newBuilder();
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
 * ProposalLineItemServiceStubSettings proposalLineItemServiceSettings =
 *     proposalLineItemServiceSettingsBuilder.build();
 * }</pre>
 *
 * <p>Please refer to the <a href="https://docs.cloud.google.com/java/docs/client-retries">Client
 * Side Retry Guide</a> for additional support in setting retries.
 */
@NullMarked
@Generated("by gapic-generator-java")
@SuppressWarnings("CanonicalDuration")
public class ProposalLineItemServiceStubSettings
    extends StubSettings<ProposalLineItemServiceStubSettings> {
  /** The default scopes of the service. */
  private static final ImmutableList<String> DEFAULT_SERVICE_SCOPES =
      ImmutableList.<String>builder()
          .add("https://www.googleapis.com/auth/admanager")
          .add("https://www.googleapis.com/auth/admanager.readonly")
          .build();

  private final UnaryCallSettings<GetProposalLineItemRequest, ProposalLineItem>
      getProposalLineItemSettings;
  private final PagedCallSettings<
          ListProposalLineItemsRequest,
          ListProposalLineItemsResponse,
          ListProposalLineItemsPagedResponse>
      listProposalLineItemsSettings;
  private final UnaryCallSettings<CreateProposalLineItemRequest, ProposalLineItem>
      createProposalLineItemSettings;
  private final UnaryCallSettings<
          BatchCreateProposalLineItemsRequest, BatchCreateProposalLineItemsResponse>
      batchCreateProposalLineItemsSettings;
  private final UnaryCallSettings<UpdateProposalLineItemRequest, ProposalLineItem>
      updateProposalLineItemSettings;
  private final UnaryCallSettings<
          BatchUpdateProposalLineItemsRequest, BatchUpdateProposalLineItemsResponse>
      batchUpdateProposalLineItemsSettings;
  private final UnaryCallSettings<
          BatchArchiveProposalLineItemsRequest, BatchArchiveProposalLineItemsResponse>
      batchArchiveProposalLineItemsSettings;
  private final UnaryCallSettings<
          BatchUnarchiveProposalLineItemsRequest, BatchUnarchiveProposalLineItemsResponse>
      batchUnarchiveProposalLineItemsSettings;
  private final UnaryCallSettings<
          BatchReleaseProposalLineItemsRequest, BatchReleaseProposalLineItemsResponse>
      batchReleaseProposalLineItemsSettings;
  private final UnaryCallSettings<
          BatchPauseProposalLineItemsRequest, BatchPauseProposalLineItemsResponse>
      batchPauseProposalLineItemsSettings;
  private final UnaryCallSettings<
          BatchResumeProposalLineItemsRequest, BatchResumeProposalLineItemsResponse>
      batchResumeProposalLineItemsSettings;
  private final UnaryCallSettings<
          BatchReserveProposalLineItemsRequest, BatchReserveProposalLineItemsResponse>
      batchReserveProposalLineItemsSettings;

  private static final PagedListDescriptor<
          ListProposalLineItemsRequest, ListProposalLineItemsResponse, ProposalLineItem>
      LIST_PROPOSAL_LINE_ITEMS_PAGE_STR_DESC =
          new PagedListDescriptor<
              ListProposalLineItemsRequest, ListProposalLineItemsResponse, ProposalLineItem>() {
            @Override
            public String emptyToken() {
              return "";
            }

            @Override
            public ListProposalLineItemsRequest injectToken(
                ListProposalLineItemsRequest payload, String token) {
              return ListProposalLineItemsRequest.newBuilder(payload).setPageToken(token).build();
            }

            @Override
            public ListProposalLineItemsRequest injectPageSize(
                ListProposalLineItemsRequest payload, int pageSize) {
              return ListProposalLineItemsRequest.newBuilder(payload).setPageSize(pageSize).build();
            }

            @Override
            public Integer extractPageSize(ListProposalLineItemsRequest payload) {
              return payload.getPageSize();
            }

            @Override
            public String extractNextToken(ListProposalLineItemsResponse payload) {
              return payload.getNextPageToken();
            }

            @Override
            public Iterable<ProposalLineItem> extractResources(
                ListProposalLineItemsResponse payload) {
              return payload.getProposalLineItemsList();
            }
          };

  private static final PagedListResponseFactory<
          ListProposalLineItemsRequest,
          ListProposalLineItemsResponse,
          ListProposalLineItemsPagedResponse>
      LIST_PROPOSAL_LINE_ITEMS_PAGE_STR_FACT =
          new PagedListResponseFactory<
              ListProposalLineItemsRequest,
              ListProposalLineItemsResponse,
              ListProposalLineItemsPagedResponse>() {
            @Override
            public ApiFuture<ListProposalLineItemsPagedResponse> getFuturePagedResponse(
                UnaryCallable<ListProposalLineItemsRequest, ListProposalLineItemsResponse> callable,
                ListProposalLineItemsRequest request,
                ApiCallContext context,
                ApiFuture<ListProposalLineItemsResponse> futureResponse) {
              PageContext<
                      ListProposalLineItemsRequest, ListProposalLineItemsResponse, ProposalLineItem>
                  pageContext =
                      PageContext.create(
                          callable, LIST_PROPOSAL_LINE_ITEMS_PAGE_STR_DESC, request, context);
              return ListProposalLineItemsPagedResponse.createAsync(pageContext, futureResponse);
            }
          };

  /** Returns the object with the settings used for calls to getProposalLineItem. */
  public UnaryCallSettings<GetProposalLineItemRequest, ProposalLineItem>
      getProposalLineItemSettings() {
    return getProposalLineItemSettings;
  }

  /** Returns the object with the settings used for calls to listProposalLineItems. */
  public PagedCallSettings<
          ListProposalLineItemsRequest,
          ListProposalLineItemsResponse,
          ListProposalLineItemsPagedResponse>
      listProposalLineItemsSettings() {
    return listProposalLineItemsSettings;
  }

  /** Returns the object with the settings used for calls to createProposalLineItem. */
  public UnaryCallSettings<CreateProposalLineItemRequest, ProposalLineItem>
      createProposalLineItemSettings() {
    return createProposalLineItemSettings;
  }

  /** Returns the object with the settings used for calls to batchCreateProposalLineItems. */
  public UnaryCallSettings<
          BatchCreateProposalLineItemsRequest, BatchCreateProposalLineItemsResponse>
      batchCreateProposalLineItemsSettings() {
    return batchCreateProposalLineItemsSettings;
  }

  /** Returns the object with the settings used for calls to updateProposalLineItem. */
  public UnaryCallSettings<UpdateProposalLineItemRequest, ProposalLineItem>
      updateProposalLineItemSettings() {
    return updateProposalLineItemSettings;
  }

  /** Returns the object with the settings used for calls to batchUpdateProposalLineItems. */
  public UnaryCallSettings<
          BatchUpdateProposalLineItemsRequest, BatchUpdateProposalLineItemsResponse>
      batchUpdateProposalLineItemsSettings() {
    return batchUpdateProposalLineItemsSettings;
  }

  /** Returns the object with the settings used for calls to batchArchiveProposalLineItems. */
  public UnaryCallSettings<
          BatchArchiveProposalLineItemsRequest, BatchArchiveProposalLineItemsResponse>
      batchArchiveProposalLineItemsSettings() {
    return batchArchiveProposalLineItemsSettings;
  }

  /** Returns the object with the settings used for calls to batchUnarchiveProposalLineItems. */
  public UnaryCallSettings<
          BatchUnarchiveProposalLineItemsRequest, BatchUnarchiveProposalLineItemsResponse>
      batchUnarchiveProposalLineItemsSettings() {
    return batchUnarchiveProposalLineItemsSettings;
  }

  /** Returns the object with the settings used for calls to batchReleaseProposalLineItems. */
  public UnaryCallSettings<
          BatchReleaseProposalLineItemsRequest, BatchReleaseProposalLineItemsResponse>
      batchReleaseProposalLineItemsSettings() {
    return batchReleaseProposalLineItemsSettings;
  }

  /** Returns the object with the settings used for calls to batchPauseProposalLineItems. */
  public UnaryCallSettings<BatchPauseProposalLineItemsRequest, BatchPauseProposalLineItemsResponse>
      batchPauseProposalLineItemsSettings() {
    return batchPauseProposalLineItemsSettings;
  }

  /** Returns the object with the settings used for calls to batchResumeProposalLineItems. */
  public UnaryCallSettings<
          BatchResumeProposalLineItemsRequest, BatchResumeProposalLineItemsResponse>
      batchResumeProposalLineItemsSettings() {
    return batchResumeProposalLineItemsSettings;
  }

  /** Returns the object with the settings used for calls to batchReserveProposalLineItems. */
  public UnaryCallSettings<
          BatchReserveProposalLineItemsRequest, BatchReserveProposalLineItemsResponse>
      batchReserveProposalLineItemsSettings() {
    return batchReserveProposalLineItemsSettings;
  }

  public ProposalLineItemServiceStub createStub() throws IOException {
    if (getTransportChannelProvider()
        .getTransportName()
        .equals(HttpJsonTransportChannel.getHttpJsonTransportName())) {
      return HttpJsonProposalLineItemServiceStub.create(this);
    }
    throw new UnsupportedOperationException(
        String.format(
            "Transport not supported: %s", getTransportChannelProvider().getTransportName()));
  }

  /** Returns the default service name. */
  @Override
  public String getServiceName() {
    return "admanager";
  }

  /** Returns a builder for the default ExecutorProvider for this service. */
  public static InstantiatingExecutorProvider.Builder defaultExecutorProviderBuilder() {
    return InstantiatingExecutorProvider.newBuilder();
  }

  /** Returns the default service endpoint. */
  @ObsoleteApi("Use getEndpoint() instead")
  public static String getDefaultEndpoint() {
    return "admanager.googleapis.com:443";
  }

  /** Returns the default mTLS service endpoint. */
  public static String getDefaultMtlsEndpoint() {
    return "admanager.mtls.googleapis.com:443";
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
  public static InstantiatingHttpJsonChannelProvider.Builder
      defaultHttpJsonTransportProviderBuilder() {
    return InstantiatingHttpJsonChannelProvider.newBuilder();
  }

  public static TransportChannelProvider defaultTransportChannelProvider() {
    return defaultHttpJsonTransportProviderBuilder().build();
  }

  public static ApiClientHeaderProvider.Builder defaultApiClientHeaderProviderBuilder() {
    return ApiClientHeaderProvider.newBuilder()
        .setGeneratedLibToken(
            "gapic", GaxProperties.getLibraryVersion(ProposalLineItemServiceStubSettings.class))
        .setTransportToken(
            GaxHttpJsonProperties.getHttpJsonTokenName(),
            GaxHttpJsonProperties.getHttpJsonVersion());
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

  protected ProposalLineItemServiceStubSettings(Builder settingsBuilder) throws IOException {
    super(settingsBuilder);

    getProposalLineItemSettings = settingsBuilder.getProposalLineItemSettings().build();
    listProposalLineItemsSettings = settingsBuilder.listProposalLineItemsSettings().build();
    createProposalLineItemSettings = settingsBuilder.createProposalLineItemSettings().build();
    batchCreateProposalLineItemsSettings =
        settingsBuilder.batchCreateProposalLineItemsSettings().build();
    updateProposalLineItemSettings = settingsBuilder.updateProposalLineItemSettings().build();
    batchUpdateProposalLineItemsSettings =
        settingsBuilder.batchUpdateProposalLineItemsSettings().build();
    batchArchiveProposalLineItemsSettings =
        settingsBuilder.batchArchiveProposalLineItemsSettings().build();
    batchUnarchiveProposalLineItemsSettings =
        settingsBuilder.batchUnarchiveProposalLineItemsSettings().build();
    batchReleaseProposalLineItemsSettings =
        settingsBuilder.batchReleaseProposalLineItemsSettings().build();
    batchPauseProposalLineItemsSettings =
        settingsBuilder.batchPauseProposalLineItemsSettings().build();
    batchResumeProposalLineItemsSettings =
        settingsBuilder.batchResumeProposalLineItemsSettings().build();
    batchReserveProposalLineItemsSettings =
        settingsBuilder.batchReserveProposalLineItemsSettings().build();
  }

  @Override
  protected LibraryMetadata getLibraryMetadata() {
    return LibraryMetadata.newBuilder()
        .setArtifactName("com.google.api-ads:ad-manager")
        .setRepository("googleapis/google-cloud-java")
        .setVersion(Version.VERSION)
        .build();
  }

  /** Builder for ProposalLineItemServiceStubSettings. */
  public static class Builder
      extends StubSettings.Builder<ProposalLineItemServiceStubSettings, Builder> {
    private final ImmutableList<UnaryCallSettings.Builder<?, ?>> unaryMethodSettingsBuilders;
    private final UnaryCallSettings.Builder<GetProposalLineItemRequest, ProposalLineItem>
        getProposalLineItemSettings;
    private final PagedCallSettings.Builder<
            ListProposalLineItemsRequest,
            ListProposalLineItemsResponse,
            ListProposalLineItemsPagedResponse>
        listProposalLineItemsSettings;
    private final UnaryCallSettings.Builder<CreateProposalLineItemRequest, ProposalLineItem>
        createProposalLineItemSettings;
    private final UnaryCallSettings.Builder<
            BatchCreateProposalLineItemsRequest, BatchCreateProposalLineItemsResponse>
        batchCreateProposalLineItemsSettings;
    private final UnaryCallSettings.Builder<UpdateProposalLineItemRequest, ProposalLineItem>
        updateProposalLineItemSettings;
    private final UnaryCallSettings.Builder<
            BatchUpdateProposalLineItemsRequest, BatchUpdateProposalLineItemsResponse>
        batchUpdateProposalLineItemsSettings;
    private final UnaryCallSettings.Builder<
            BatchArchiveProposalLineItemsRequest, BatchArchiveProposalLineItemsResponse>
        batchArchiveProposalLineItemsSettings;
    private final UnaryCallSettings.Builder<
            BatchUnarchiveProposalLineItemsRequest, BatchUnarchiveProposalLineItemsResponse>
        batchUnarchiveProposalLineItemsSettings;
    private final UnaryCallSettings.Builder<
            BatchReleaseProposalLineItemsRequest, BatchReleaseProposalLineItemsResponse>
        batchReleaseProposalLineItemsSettings;
    private final UnaryCallSettings.Builder<
            BatchPauseProposalLineItemsRequest, BatchPauseProposalLineItemsResponse>
        batchPauseProposalLineItemsSettings;
    private final UnaryCallSettings.Builder<
            BatchResumeProposalLineItemsRequest, BatchResumeProposalLineItemsResponse>
        batchResumeProposalLineItemsSettings;
    private final UnaryCallSettings.Builder<
            BatchReserveProposalLineItemsRequest, BatchReserveProposalLineItemsResponse>
        batchReserveProposalLineItemsSettings;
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

      getProposalLineItemSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      listProposalLineItemsSettings =
          PagedCallSettings.newBuilder(LIST_PROPOSAL_LINE_ITEMS_PAGE_STR_FACT);
      createProposalLineItemSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      batchCreateProposalLineItemsSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      updateProposalLineItemSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      batchUpdateProposalLineItemsSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      batchArchiveProposalLineItemsSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      batchUnarchiveProposalLineItemsSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      batchReleaseProposalLineItemsSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      batchPauseProposalLineItemsSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      batchResumeProposalLineItemsSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      batchReserveProposalLineItemsSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();

      unaryMethodSettingsBuilders =
          ImmutableList.<UnaryCallSettings.Builder<?, ?>>of(
              getProposalLineItemSettings,
              listProposalLineItemsSettings,
              createProposalLineItemSettings,
              batchCreateProposalLineItemsSettings,
              updateProposalLineItemSettings,
              batchUpdateProposalLineItemsSettings,
              batchArchiveProposalLineItemsSettings,
              batchUnarchiveProposalLineItemsSettings,
              batchReleaseProposalLineItemsSettings,
              batchPauseProposalLineItemsSettings,
              batchResumeProposalLineItemsSettings,
              batchReserveProposalLineItemsSettings);
      initDefaults(this);
    }

    protected Builder(ProposalLineItemServiceStubSettings settings) {
      super(settings);

      getProposalLineItemSettings = settings.getProposalLineItemSettings.toBuilder();
      listProposalLineItemsSettings = settings.listProposalLineItemsSettings.toBuilder();
      createProposalLineItemSettings = settings.createProposalLineItemSettings.toBuilder();
      batchCreateProposalLineItemsSettings =
          settings.batchCreateProposalLineItemsSettings.toBuilder();
      updateProposalLineItemSettings = settings.updateProposalLineItemSettings.toBuilder();
      batchUpdateProposalLineItemsSettings =
          settings.batchUpdateProposalLineItemsSettings.toBuilder();
      batchArchiveProposalLineItemsSettings =
          settings.batchArchiveProposalLineItemsSettings.toBuilder();
      batchUnarchiveProposalLineItemsSettings =
          settings.batchUnarchiveProposalLineItemsSettings.toBuilder();
      batchReleaseProposalLineItemsSettings =
          settings.batchReleaseProposalLineItemsSettings.toBuilder();
      batchPauseProposalLineItemsSettings =
          settings.batchPauseProposalLineItemsSettings.toBuilder();
      batchResumeProposalLineItemsSettings =
          settings.batchResumeProposalLineItemsSettings.toBuilder();
      batchReserveProposalLineItemsSettings =
          settings.batchReserveProposalLineItemsSettings.toBuilder();

      unaryMethodSettingsBuilders =
          ImmutableList.<UnaryCallSettings.Builder<?, ?>>of(
              getProposalLineItemSettings,
              listProposalLineItemsSettings,
              createProposalLineItemSettings,
              batchCreateProposalLineItemsSettings,
              updateProposalLineItemSettings,
              batchUpdateProposalLineItemsSettings,
              batchArchiveProposalLineItemsSettings,
              batchUnarchiveProposalLineItemsSettings,
              batchReleaseProposalLineItemsSettings,
              batchPauseProposalLineItemsSettings,
              batchResumeProposalLineItemsSettings,
              batchReserveProposalLineItemsSettings);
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
          .getProposalLineItemSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .listProposalLineItemsSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .createProposalLineItemSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .batchCreateProposalLineItemsSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .updateProposalLineItemSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .batchUpdateProposalLineItemsSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .batchArchiveProposalLineItemsSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .batchUnarchiveProposalLineItemsSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .batchReleaseProposalLineItemsSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .batchPauseProposalLineItemsSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .batchResumeProposalLineItemsSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .batchReserveProposalLineItemsSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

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

    /** Returns the builder for the settings used for calls to getProposalLineItem. */
    public UnaryCallSettings.Builder<GetProposalLineItemRequest, ProposalLineItem>
        getProposalLineItemSettings() {
      return getProposalLineItemSettings;
    }

    /** Returns the builder for the settings used for calls to listProposalLineItems. */
    public PagedCallSettings.Builder<
            ListProposalLineItemsRequest,
            ListProposalLineItemsResponse,
            ListProposalLineItemsPagedResponse>
        listProposalLineItemsSettings() {
      return listProposalLineItemsSettings;
    }

    /** Returns the builder for the settings used for calls to createProposalLineItem. */
    public UnaryCallSettings.Builder<CreateProposalLineItemRequest, ProposalLineItem>
        createProposalLineItemSettings() {
      return createProposalLineItemSettings;
    }

    /** Returns the builder for the settings used for calls to batchCreateProposalLineItems. */
    public UnaryCallSettings.Builder<
            BatchCreateProposalLineItemsRequest, BatchCreateProposalLineItemsResponse>
        batchCreateProposalLineItemsSettings() {
      return batchCreateProposalLineItemsSettings;
    }

    /** Returns the builder for the settings used for calls to updateProposalLineItem. */
    public UnaryCallSettings.Builder<UpdateProposalLineItemRequest, ProposalLineItem>
        updateProposalLineItemSettings() {
      return updateProposalLineItemSettings;
    }

    /** Returns the builder for the settings used for calls to batchUpdateProposalLineItems. */
    public UnaryCallSettings.Builder<
            BatchUpdateProposalLineItemsRequest, BatchUpdateProposalLineItemsResponse>
        batchUpdateProposalLineItemsSettings() {
      return batchUpdateProposalLineItemsSettings;
    }

    /** Returns the builder for the settings used for calls to batchArchiveProposalLineItems. */
    public UnaryCallSettings.Builder<
            BatchArchiveProposalLineItemsRequest, BatchArchiveProposalLineItemsResponse>
        batchArchiveProposalLineItemsSettings() {
      return batchArchiveProposalLineItemsSettings;
    }

    /** Returns the builder for the settings used for calls to batchUnarchiveProposalLineItems. */
    public UnaryCallSettings.Builder<
            BatchUnarchiveProposalLineItemsRequest, BatchUnarchiveProposalLineItemsResponse>
        batchUnarchiveProposalLineItemsSettings() {
      return batchUnarchiveProposalLineItemsSettings;
    }

    /** Returns the builder for the settings used for calls to batchReleaseProposalLineItems. */
    public UnaryCallSettings.Builder<
            BatchReleaseProposalLineItemsRequest, BatchReleaseProposalLineItemsResponse>
        batchReleaseProposalLineItemsSettings() {
      return batchReleaseProposalLineItemsSettings;
    }

    /** Returns the builder for the settings used for calls to batchPauseProposalLineItems. */
    public UnaryCallSettings.Builder<
            BatchPauseProposalLineItemsRequest, BatchPauseProposalLineItemsResponse>
        batchPauseProposalLineItemsSettings() {
      return batchPauseProposalLineItemsSettings;
    }

    /** Returns the builder for the settings used for calls to batchResumeProposalLineItems. */
    public UnaryCallSettings.Builder<
            BatchResumeProposalLineItemsRequest, BatchResumeProposalLineItemsResponse>
        batchResumeProposalLineItemsSettings() {
      return batchResumeProposalLineItemsSettings;
    }

    /** Returns the builder for the settings used for calls to batchReserveProposalLineItems. */
    public UnaryCallSettings.Builder<
            BatchReserveProposalLineItemsRequest, BatchReserveProposalLineItemsResponse>
        batchReserveProposalLineItemsSettings() {
      return batchReserveProposalLineItemsSettings;
    }

    @Override
    public ProposalLineItemServiceStubSettings build() throws IOException {
      return new ProposalLineItemServiceStubSettings(this);
    }
  }
}

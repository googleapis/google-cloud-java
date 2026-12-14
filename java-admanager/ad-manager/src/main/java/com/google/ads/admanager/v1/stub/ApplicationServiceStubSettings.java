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

import static com.google.ads.admanager.v1.ApplicationServiceClient.ListApplicationsPagedResponse;

import com.google.ads.admanager.v1.Application;
import com.google.ads.admanager.v1.BatchArchiveApplicationsRequest;
import com.google.ads.admanager.v1.BatchArchiveApplicationsResponse;
import com.google.ads.admanager.v1.BatchCreateApplicationsRequest;
import com.google.ads.admanager.v1.BatchCreateApplicationsResponse;
import com.google.ads.admanager.v1.BatchUnarchiveApplicationsRequest;
import com.google.ads.admanager.v1.BatchUnarchiveApplicationsResponse;
import com.google.ads.admanager.v1.BatchUpdateApplicationsRequest;
import com.google.ads.admanager.v1.BatchUpdateApplicationsResponse;
import com.google.ads.admanager.v1.CreateApplicationRequest;
import com.google.ads.admanager.v1.GetApplicationRequest;
import com.google.ads.admanager.v1.ListApplicationsRequest;
import com.google.ads.admanager.v1.ListApplicationsResponse;
import com.google.ads.admanager.v1.UpdateApplicationRequest;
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
 * Settings class to configure an instance of {@link ApplicationServiceStub}.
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
 * of getApplication:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * ApplicationServiceStubSettings.Builder applicationServiceSettingsBuilder =
 *     ApplicationServiceStubSettings.newBuilder();
 * applicationServiceSettingsBuilder
 *     .getApplicationSettings()
 *     .setRetrySettings(
 *         applicationServiceSettingsBuilder
 *             .getApplicationSettings()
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
 * ApplicationServiceStubSettings applicationServiceSettings =
 *     applicationServiceSettingsBuilder.build();
 * }</pre>
 *
 * <p>Please refer to the <a href="https://docs.cloud.google.com/java/docs/client-retries">Client
 * Side Retry Guide</a> for additional support in setting retries.
 */
@NullMarked
@Generated("by gapic-generator-java")
@SuppressWarnings("CanonicalDuration")
public class ApplicationServiceStubSettings extends StubSettings<ApplicationServiceStubSettings> {
  /** The default scopes of the service. */
  private static final ImmutableList<String> DEFAULT_SERVICE_SCOPES =
      ImmutableList.<String>builder()
          .add("https://www.googleapis.com/auth/admanager")
          .add("https://www.googleapis.com/auth/admanager.readonly")
          .build();

  private final UnaryCallSettings<GetApplicationRequest, Application> getApplicationSettings;
  private final PagedCallSettings<
          ListApplicationsRequest, ListApplicationsResponse, ListApplicationsPagedResponse>
      listApplicationsSettings;
  private final UnaryCallSettings<CreateApplicationRequest, Application> createApplicationSettings;
  private final UnaryCallSettings<BatchCreateApplicationsRequest, BatchCreateApplicationsResponse>
      batchCreateApplicationsSettings;
  private final UnaryCallSettings<UpdateApplicationRequest, Application> updateApplicationSettings;
  private final UnaryCallSettings<BatchUpdateApplicationsRequest, BatchUpdateApplicationsResponse>
      batchUpdateApplicationsSettings;
  private final UnaryCallSettings<BatchArchiveApplicationsRequest, BatchArchiveApplicationsResponse>
      batchArchiveApplicationsSettings;
  private final UnaryCallSettings<
          BatchUnarchiveApplicationsRequest, BatchUnarchiveApplicationsResponse>
      batchUnarchiveApplicationsSettings;

  private static final PagedListDescriptor<
          ListApplicationsRequest, ListApplicationsResponse, Application>
      LIST_APPLICATIONS_PAGE_STR_DESC =
          new PagedListDescriptor<
              ListApplicationsRequest, ListApplicationsResponse, Application>() {
            @Override
            public String emptyToken() {
              return "";
            }

            @Override
            public ListApplicationsRequest injectToken(
                ListApplicationsRequest payload, String token) {
              return ListApplicationsRequest.newBuilder(payload).setPageToken(token).build();
            }

            @Override
            public ListApplicationsRequest injectPageSize(
                ListApplicationsRequest payload, int pageSize) {
              return ListApplicationsRequest.newBuilder(payload).setPageSize(pageSize).build();
            }

            @Override
            public Integer extractPageSize(ListApplicationsRequest payload) {
              return payload.getPageSize();
            }

            @Override
            public String extractNextToken(ListApplicationsResponse payload) {
              return payload.getNextPageToken();
            }

            @Override
            public Iterable<Application> extractResources(ListApplicationsResponse payload) {
              return payload.getApplicationsList();
            }
          };

  private static final PagedListResponseFactory<
          ListApplicationsRequest, ListApplicationsResponse, ListApplicationsPagedResponse>
      LIST_APPLICATIONS_PAGE_STR_FACT =
          new PagedListResponseFactory<
              ListApplicationsRequest, ListApplicationsResponse, ListApplicationsPagedResponse>() {
            @Override
            public ApiFuture<ListApplicationsPagedResponse> getFuturePagedResponse(
                UnaryCallable<ListApplicationsRequest, ListApplicationsResponse> callable,
                ListApplicationsRequest request,
                ApiCallContext context,
                ApiFuture<ListApplicationsResponse> futureResponse) {
              PageContext<ListApplicationsRequest, ListApplicationsResponse, Application>
                  pageContext =
                      PageContext.create(
                          callable, LIST_APPLICATIONS_PAGE_STR_DESC, request, context);
              return ListApplicationsPagedResponse.createAsync(pageContext, futureResponse);
            }
          };

  /** Returns the object with the settings used for calls to getApplication. */
  public UnaryCallSettings<GetApplicationRequest, Application> getApplicationSettings() {
    return getApplicationSettings;
  }

  /** Returns the object with the settings used for calls to listApplications. */
  public PagedCallSettings<
          ListApplicationsRequest, ListApplicationsResponse, ListApplicationsPagedResponse>
      listApplicationsSettings() {
    return listApplicationsSettings;
  }

  /** Returns the object with the settings used for calls to createApplication. */
  public UnaryCallSettings<CreateApplicationRequest, Application> createApplicationSettings() {
    return createApplicationSettings;
  }

  /** Returns the object with the settings used for calls to batchCreateApplications. */
  public UnaryCallSettings<BatchCreateApplicationsRequest, BatchCreateApplicationsResponse>
      batchCreateApplicationsSettings() {
    return batchCreateApplicationsSettings;
  }

  /** Returns the object with the settings used for calls to updateApplication. */
  public UnaryCallSettings<UpdateApplicationRequest, Application> updateApplicationSettings() {
    return updateApplicationSettings;
  }

  /** Returns the object with the settings used for calls to batchUpdateApplications. */
  public UnaryCallSettings<BatchUpdateApplicationsRequest, BatchUpdateApplicationsResponse>
      batchUpdateApplicationsSettings() {
    return batchUpdateApplicationsSettings;
  }

  /** Returns the object with the settings used for calls to batchArchiveApplications. */
  public UnaryCallSettings<BatchArchiveApplicationsRequest, BatchArchiveApplicationsResponse>
      batchArchiveApplicationsSettings() {
    return batchArchiveApplicationsSettings;
  }

  /** Returns the object with the settings used for calls to batchUnarchiveApplications. */
  public UnaryCallSettings<BatchUnarchiveApplicationsRequest, BatchUnarchiveApplicationsResponse>
      batchUnarchiveApplicationsSettings() {
    return batchUnarchiveApplicationsSettings;
  }

  public ApplicationServiceStub createStub() throws IOException {
    if (getTransportChannelProvider()
        .getTransportName()
        .equals(HttpJsonTransportChannel.getHttpJsonTransportName())) {
      return HttpJsonApplicationServiceStub.create(this);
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
            "gapic", GaxProperties.getLibraryVersion(ApplicationServiceStubSettings.class))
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

  protected ApplicationServiceStubSettings(Builder settingsBuilder) throws IOException {
    super(settingsBuilder);

    getApplicationSettings = settingsBuilder.getApplicationSettings().build();
    listApplicationsSettings = settingsBuilder.listApplicationsSettings().build();
    createApplicationSettings = settingsBuilder.createApplicationSettings().build();
    batchCreateApplicationsSettings = settingsBuilder.batchCreateApplicationsSettings().build();
    updateApplicationSettings = settingsBuilder.updateApplicationSettings().build();
    batchUpdateApplicationsSettings = settingsBuilder.batchUpdateApplicationsSettings().build();
    batchArchiveApplicationsSettings = settingsBuilder.batchArchiveApplicationsSettings().build();
    batchUnarchiveApplicationsSettings =
        settingsBuilder.batchUnarchiveApplicationsSettings().build();
  }

  @Override
  protected LibraryMetadata getLibraryMetadata() {
    return LibraryMetadata.newBuilder()
        .setArtifactName("com.google.api-ads:ad-manager")
        .setRepository("googleapis/google-cloud-java")
        .setVersion(Version.VERSION)
        .build();
  }

  /** Builder for ApplicationServiceStubSettings. */
  public static class Builder
      extends StubSettings.Builder<ApplicationServiceStubSettings, Builder> {
    private final ImmutableList<UnaryCallSettings.Builder<?, ?>> unaryMethodSettingsBuilders;
    private final UnaryCallSettings.Builder<GetApplicationRequest, Application>
        getApplicationSettings;
    private final PagedCallSettings.Builder<
            ListApplicationsRequest, ListApplicationsResponse, ListApplicationsPagedResponse>
        listApplicationsSettings;
    private final UnaryCallSettings.Builder<CreateApplicationRequest, Application>
        createApplicationSettings;
    private final UnaryCallSettings.Builder<
            BatchCreateApplicationsRequest, BatchCreateApplicationsResponse>
        batchCreateApplicationsSettings;
    private final UnaryCallSettings.Builder<UpdateApplicationRequest, Application>
        updateApplicationSettings;
    private final UnaryCallSettings.Builder<
            BatchUpdateApplicationsRequest, BatchUpdateApplicationsResponse>
        batchUpdateApplicationsSettings;
    private final UnaryCallSettings.Builder<
            BatchArchiveApplicationsRequest, BatchArchiveApplicationsResponse>
        batchArchiveApplicationsSettings;
    private final UnaryCallSettings.Builder<
            BatchUnarchiveApplicationsRequest, BatchUnarchiveApplicationsResponse>
        batchUnarchiveApplicationsSettings;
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

      getApplicationSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      listApplicationsSettings = PagedCallSettings.newBuilder(LIST_APPLICATIONS_PAGE_STR_FACT);
      createApplicationSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      batchCreateApplicationsSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      updateApplicationSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      batchUpdateApplicationsSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      batchArchiveApplicationsSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      batchUnarchiveApplicationsSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();

      unaryMethodSettingsBuilders =
          ImmutableList.<UnaryCallSettings.Builder<?, ?>>of(
              getApplicationSettings,
              listApplicationsSettings,
              createApplicationSettings,
              batchCreateApplicationsSettings,
              updateApplicationSettings,
              batchUpdateApplicationsSettings,
              batchArchiveApplicationsSettings,
              batchUnarchiveApplicationsSettings);
      initDefaults(this);
    }

    protected Builder(ApplicationServiceStubSettings settings) {
      super(settings);

      getApplicationSettings = settings.getApplicationSettings.toBuilder();
      listApplicationsSettings = settings.listApplicationsSettings.toBuilder();
      createApplicationSettings = settings.createApplicationSettings.toBuilder();
      batchCreateApplicationsSettings = settings.batchCreateApplicationsSettings.toBuilder();
      updateApplicationSettings = settings.updateApplicationSettings.toBuilder();
      batchUpdateApplicationsSettings = settings.batchUpdateApplicationsSettings.toBuilder();
      batchArchiveApplicationsSettings = settings.batchArchiveApplicationsSettings.toBuilder();
      batchUnarchiveApplicationsSettings = settings.batchUnarchiveApplicationsSettings.toBuilder();

      unaryMethodSettingsBuilders =
          ImmutableList.<UnaryCallSettings.Builder<?, ?>>of(
              getApplicationSettings,
              listApplicationsSettings,
              createApplicationSettings,
              batchCreateApplicationsSettings,
              updateApplicationSettings,
              batchUpdateApplicationsSettings,
              batchArchiveApplicationsSettings,
              batchUnarchiveApplicationsSettings);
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
          .getApplicationSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .listApplicationsSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .createApplicationSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .batchCreateApplicationsSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .updateApplicationSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .batchUpdateApplicationsSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .batchArchiveApplicationsSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .batchUnarchiveApplicationsSettings()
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

    /** Returns the builder for the settings used for calls to getApplication. */
    public UnaryCallSettings.Builder<GetApplicationRequest, Application> getApplicationSettings() {
      return getApplicationSettings;
    }

    /** Returns the builder for the settings used for calls to listApplications. */
    public PagedCallSettings.Builder<
            ListApplicationsRequest, ListApplicationsResponse, ListApplicationsPagedResponse>
        listApplicationsSettings() {
      return listApplicationsSettings;
    }

    /** Returns the builder for the settings used for calls to createApplication. */
    public UnaryCallSettings.Builder<CreateApplicationRequest, Application>
        createApplicationSettings() {
      return createApplicationSettings;
    }

    /** Returns the builder for the settings used for calls to batchCreateApplications. */
    public UnaryCallSettings.Builder<
            BatchCreateApplicationsRequest, BatchCreateApplicationsResponse>
        batchCreateApplicationsSettings() {
      return batchCreateApplicationsSettings;
    }

    /** Returns the builder for the settings used for calls to updateApplication. */
    public UnaryCallSettings.Builder<UpdateApplicationRequest, Application>
        updateApplicationSettings() {
      return updateApplicationSettings;
    }

    /** Returns the builder for the settings used for calls to batchUpdateApplications. */
    public UnaryCallSettings.Builder<
            BatchUpdateApplicationsRequest, BatchUpdateApplicationsResponse>
        batchUpdateApplicationsSettings() {
      return batchUpdateApplicationsSettings;
    }

    /** Returns the builder for the settings used for calls to batchArchiveApplications. */
    public UnaryCallSettings.Builder<
            BatchArchiveApplicationsRequest, BatchArchiveApplicationsResponse>
        batchArchiveApplicationsSettings() {
      return batchArchiveApplicationsSettings;
    }

    /** Returns the builder for the settings used for calls to batchUnarchiveApplications. */
    public UnaryCallSettings.Builder<
            BatchUnarchiveApplicationsRequest, BatchUnarchiveApplicationsResponse>
        batchUnarchiveApplicationsSettings() {
      return batchUnarchiveApplicationsSettings;
    }

    @Override
    public ApplicationServiceStubSettings build() throws IOException {
      return new ApplicationServiceStubSettings(this);
    }
  }
}

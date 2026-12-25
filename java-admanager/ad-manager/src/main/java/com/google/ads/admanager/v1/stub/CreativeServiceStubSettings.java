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

import static com.google.ads.admanager.v1.CreativeServiceClient.ListCreativesPagedResponse;

import com.google.ads.admanager.v1.BatchActivateCreativesRequest;
import com.google.ads.admanager.v1.BatchActivateCreativesResponse;
import com.google.ads.admanager.v1.BatchCreateCreativesRequest;
import com.google.ads.admanager.v1.BatchCreateCreativesResponse;
import com.google.ads.admanager.v1.BatchDeactivateCreativesRequest;
import com.google.ads.admanager.v1.BatchDeactivateCreativesResponse;
import com.google.ads.admanager.v1.BatchUpdateCreativesRequest;
import com.google.ads.admanager.v1.BatchUpdateCreativesResponse;
import com.google.ads.admanager.v1.CreateCreativeRequest;
import com.google.ads.admanager.v1.Creative;
import com.google.ads.admanager.v1.GetCreativeRequest;
import com.google.ads.admanager.v1.ListCreativesRequest;
import com.google.ads.admanager.v1.ListCreativesResponse;
import com.google.ads.admanager.v1.UpdateCreativeRequest;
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
 * Settings class to configure an instance of {@link CreativeServiceStub}.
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
 * of getCreative:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * CreativeServiceStubSettings.Builder creativeServiceSettingsBuilder =
 *     CreativeServiceStubSettings.newBuilder();
 * creativeServiceSettingsBuilder
 *     .getCreativeSettings()
 *     .setRetrySettings(
 *         creativeServiceSettingsBuilder
 *             .getCreativeSettings()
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
 * CreativeServiceStubSettings creativeServiceSettings = creativeServiceSettingsBuilder.build();
 * }</pre>
 *
 * <p>Please refer to the <a href="https://docs.cloud.google.com/java/docs/client-retries">Client
 * Side Retry Guide</a> for additional support in setting retries.
 */
@NullMarked
@Generated("by gapic-generator-java")
@SuppressWarnings("CanonicalDuration")
public class CreativeServiceStubSettings extends StubSettings<CreativeServiceStubSettings> {
  /** The default scopes of the service. */
  private static final ImmutableList<String> DEFAULT_SERVICE_SCOPES =
      ImmutableList.<String>builder()
          .add("https://www.googleapis.com/auth/admanager")
          .add("https://www.googleapis.com/auth/admanager.readonly")
          .build();

  private final UnaryCallSettings<GetCreativeRequest, Creative> getCreativeSettings;
  private final PagedCallSettings<
          ListCreativesRequest, ListCreativesResponse, ListCreativesPagedResponse>
      listCreativesSettings;
  private final UnaryCallSettings<CreateCreativeRequest, Creative> createCreativeSettings;
  private final UnaryCallSettings<UpdateCreativeRequest, Creative> updateCreativeSettings;
  private final UnaryCallSettings<BatchCreateCreativesRequest, BatchCreateCreativesResponse>
      batchCreateCreativesSettings;
  private final UnaryCallSettings<BatchUpdateCreativesRequest, BatchUpdateCreativesResponse>
      batchUpdateCreativesSettings;
  private final UnaryCallSettings<BatchActivateCreativesRequest, BatchActivateCreativesResponse>
      batchActivateCreativesSettings;
  private final UnaryCallSettings<BatchDeactivateCreativesRequest, BatchDeactivateCreativesResponse>
      batchDeactivateCreativesSettings;

  private static final PagedListDescriptor<ListCreativesRequest, ListCreativesResponse, Creative>
      LIST_CREATIVES_PAGE_STR_DESC =
          new PagedListDescriptor<ListCreativesRequest, ListCreativesResponse, Creative>() {
            @Override
            public String emptyToken() {
              return "";
            }

            @Override
            public ListCreativesRequest injectToken(ListCreativesRequest payload, String token) {
              return ListCreativesRequest.newBuilder(payload).setPageToken(token).build();
            }

            @Override
            public ListCreativesRequest injectPageSize(ListCreativesRequest payload, int pageSize) {
              return ListCreativesRequest.newBuilder(payload).setPageSize(pageSize).build();
            }

            @Override
            public Integer extractPageSize(ListCreativesRequest payload) {
              return payload.getPageSize();
            }

            @Override
            public String extractNextToken(ListCreativesResponse payload) {
              return payload.getNextPageToken();
            }

            @Override
            public Iterable<Creative> extractResources(ListCreativesResponse payload) {
              return payload.getCreativesList();
            }
          };

  private static final PagedListResponseFactory<
          ListCreativesRequest, ListCreativesResponse, ListCreativesPagedResponse>
      LIST_CREATIVES_PAGE_STR_FACT =
          new PagedListResponseFactory<
              ListCreativesRequest, ListCreativesResponse, ListCreativesPagedResponse>() {
            @Override
            public ApiFuture<ListCreativesPagedResponse> getFuturePagedResponse(
                UnaryCallable<ListCreativesRequest, ListCreativesResponse> callable,
                ListCreativesRequest request,
                ApiCallContext context,
                ApiFuture<ListCreativesResponse> futureResponse) {
              PageContext<ListCreativesRequest, ListCreativesResponse, Creative> pageContext =
                  PageContext.create(callable, LIST_CREATIVES_PAGE_STR_DESC, request, context);
              return ListCreativesPagedResponse.createAsync(pageContext, futureResponse);
            }
          };

  /** Returns the object with the settings used for calls to getCreative. */
  public UnaryCallSettings<GetCreativeRequest, Creative> getCreativeSettings() {
    return getCreativeSettings;
  }

  /** Returns the object with the settings used for calls to listCreatives. */
  public PagedCallSettings<ListCreativesRequest, ListCreativesResponse, ListCreativesPagedResponse>
      listCreativesSettings() {
    return listCreativesSettings;
  }

  /** Returns the object with the settings used for calls to createCreative. */
  public UnaryCallSettings<CreateCreativeRequest, Creative> createCreativeSettings() {
    return createCreativeSettings;
  }

  /** Returns the object with the settings used for calls to updateCreative. */
  public UnaryCallSettings<UpdateCreativeRequest, Creative> updateCreativeSettings() {
    return updateCreativeSettings;
  }

  /** Returns the object with the settings used for calls to batchCreateCreatives. */
  public UnaryCallSettings<BatchCreateCreativesRequest, BatchCreateCreativesResponse>
      batchCreateCreativesSettings() {
    return batchCreateCreativesSettings;
  }

  /** Returns the object with the settings used for calls to batchUpdateCreatives. */
  public UnaryCallSettings<BatchUpdateCreativesRequest, BatchUpdateCreativesResponse>
      batchUpdateCreativesSettings() {
    return batchUpdateCreativesSettings;
  }

  /** Returns the object with the settings used for calls to batchActivateCreatives. */
  public UnaryCallSettings<BatchActivateCreativesRequest, BatchActivateCreativesResponse>
      batchActivateCreativesSettings() {
    return batchActivateCreativesSettings;
  }

  /** Returns the object with the settings used for calls to batchDeactivateCreatives. */
  public UnaryCallSettings<BatchDeactivateCreativesRequest, BatchDeactivateCreativesResponse>
      batchDeactivateCreativesSettings() {
    return batchDeactivateCreativesSettings;
  }

  public CreativeServiceStub createStub() throws IOException {
    if (getTransportChannelProvider()
        .getTransportName()
        .equals(HttpJsonTransportChannel.getHttpJsonTransportName())) {
      return HttpJsonCreativeServiceStub.create(this);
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
            "gapic", GaxProperties.getLibraryVersion(CreativeServiceStubSettings.class))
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

  protected CreativeServiceStubSettings(Builder settingsBuilder) throws IOException {
    super(settingsBuilder);

    getCreativeSettings = settingsBuilder.getCreativeSettings().build();
    listCreativesSettings = settingsBuilder.listCreativesSettings().build();
    createCreativeSettings = settingsBuilder.createCreativeSettings().build();
    updateCreativeSettings = settingsBuilder.updateCreativeSettings().build();
    batchCreateCreativesSettings = settingsBuilder.batchCreateCreativesSettings().build();
    batchUpdateCreativesSettings = settingsBuilder.batchUpdateCreativesSettings().build();
    batchActivateCreativesSettings = settingsBuilder.batchActivateCreativesSettings().build();
    batchDeactivateCreativesSettings = settingsBuilder.batchDeactivateCreativesSettings().build();
  }

  @Override
  protected LibraryMetadata getLibraryMetadata() {
    return LibraryMetadata.newBuilder()
        .setArtifactName("com.google.api-ads:ad-manager")
        .setRepository("googleapis/google-cloud-java")
        .setVersion(Version.VERSION)
        .build();
  }

  /** Builder for CreativeServiceStubSettings. */
  public static class Builder extends StubSettings.Builder<CreativeServiceStubSettings, Builder> {
    private final ImmutableList<UnaryCallSettings.Builder<?, ?>> unaryMethodSettingsBuilders;
    private final UnaryCallSettings.Builder<GetCreativeRequest, Creative> getCreativeSettings;
    private final PagedCallSettings.Builder<
            ListCreativesRequest, ListCreativesResponse, ListCreativesPagedResponse>
        listCreativesSettings;
    private final UnaryCallSettings.Builder<CreateCreativeRequest, Creative> createCreativeSettings;
    private final UnaryCallSettings.Builder<UpdateCreativeRequest, Creative> updateCreativeSettings;
    private final UnaryCallSettings.Builder<
            BatchCreateCreativesRequest, BatchCreateCreativesResponse>
        batchCreateCreativesSettings;
    private final UnaryCallSettings.Builder<
            BatchUpdateCreativesRequest, BatchUpdateCreativesResponse>
        batchUpdateCreativesSettings;
    private final UnaryCallSettings.Builder<
            BatchActivateCreativesRequest, BatchActivateCreativesResponse>
        batchActivateCreativesSettings;
    private final UnaryCallSettings.Builder<
            BatchDeactivateCreativesRequest, BatchDeactivateCreativesResponse>
        batchDeactivateCreativesSettings;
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

      getCreativeSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      listCreativesSettings = PagedCallSettings.newBuilder(LIST_CREATIVES_PAGE_STR_FACT);
      createCreativeSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      updateCreativeSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      batchCreateCreativesSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      batchUpdateCreativesSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      batchActivateCreativesSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      batchDeactivateCreativesSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();

      unaryMethodSettingsBuilders =
          ImmutableList.<UnaryCallSettings.Builder<?, ?>>of(
              getCreativeSettings,
              listCreativesSettings,
              createCreativeSettings,
              updateCreativeSettings,
              batchCreateCreativesSettings,
              batchUpdateCreativesSettings,
              batchActivateCreativesSettings,
              batchDeactivateCreativesSettings);
      initDefaults(this);
    }

    protected Builder(CreativeServiceStubSettings settings) {
      super(settings);

      getCreativeSettings = settings.getCreativeSettings.toBuilder();
      listCreativesSettings = settings.listCreativesSettings.toBuilder();
      createCreativeSettings = settings.createCreativeSettings.toBuilder();
      updateCreativeSettings = settings.updateCreativeSettings.toBuilder();
      batchCreateCreativesSettings = settings.batchCreateCreativesSettings.toBuilder();
      batchUpdateCreativesSettings = settings.batchUpdateCreativesSettings.toBuilder();
      batchActivateCreativesSettings = settings.batchActivateCreativesSettings.toBuilder();
      batchDeactivateCreativesSettings = settings.batchDeactivateCreativesSettings.toBuilder();

      unaryMethodSettingsBuilders =
          ImmutableList.<UnaryCallSettings.Builder<?, ?>>of(
              getCreativeSettings,
              listCreativesSettings,
              createCreativeSettings,
              updateCreativeSettings,
              batchCreateCreativesSettings,
              batchUpdateCreativesSettings,
              batchActivateCreativesSettings,
              batchDeactivateCreativesSettings);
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
          .getCreativeSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .listCreativesSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .createCreativeSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .updateCreativeSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .batchCreateCreativesSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .batchUpdateCreativesSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .batchActivateCreativesSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .batchDeactivateCreativesSettings()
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

    /** Returns the builder for the settings used for calls to getCreative. */
    public UnaryCallSettings.Builder<GetCreativeRequest, Creative> getCreativeSettings() {
      return getCreativeSettings;
    }

    /** Returns the builder for the settings used for calls to listCreatives. */
    public PagedCallSettings.Builder<
            ListCreativesRequest, ListCreativesResponse, ListCreativesPagedResponse>
        listCreativesSettings() {
      return listCreativesSettings;
    }

    /** Returns the builder for the settings used for calls to createCreative. */
    public UnaryCallSettings.Builder<CreateCreativeRequest, Creative> createCreativeSettings() {
      return createCreativeSettings;
    }

    /** Returns the builder for the settings used for calls to updateCreative. */
    public UnaryCallSettings.Builder<UpdateCreativeRequest, Creative> updateCreativeSettings() {
      return updateCreativeSettings;
    }

    /** Returns the builder for the settings used for calls to batchCreateCreatives. */
    public UnaryCallSettings.Builder<BatchCreateCreativesRequest, BatchCreateCreativesResponse>
        batchCreateCreativesSettings() {
      return batchCreateCreativesSettings;
    }

    /** Returns the builder for the settings used for calls to batchUpdateCreatives. */
    public UnaryCallSettings.Builder<BatchUpdateCreativesRequest, BatchUpdateCreativesResponse>
        batchUpdateCreativesSettings() {
      return batchUpdateCreativesSettings;
    }

    /** Returns the builder for the settings used for calls to batchActivateCreatives. */
    public UnaryCallSettings.Builder<BatchActivateCreativesRequest, BatchActivateCreativesResponse>
        batchActivateCreativesSettings() {
      return batchActivateCreativesSettings;
    }

    /** Returns the builder for the settings used for calls to batchDeactivateCreatives. */
    public UnaryCallSettings.Builder<
            BatchDeactivateCreativesRequest, BatchDeactivateCreativesResponse>
        batchDeactivateCreativesSettings() {
      return batchDeactivateCreativesSettings;
    }

    @Override
    public CreativeServiceStubSettings build() throws IOException {
      return new CreativeServiceStubSettings(this);
    }
  }
}

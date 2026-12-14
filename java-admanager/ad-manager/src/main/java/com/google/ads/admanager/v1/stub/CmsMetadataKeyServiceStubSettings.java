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

import static com.google.ads.admanager.v1.CmsMetadataKeyServiceClient.ListCmsMetadataKeysPagedResponse;

import com.google.ads.admanager.v1.BatchActivateCmsMetadataKeysRequest;
import com.google.ads.admanager.v1.BatchActivateCmsMetadataKeysResponse;
import com.google.ads.admanager.v1.BatchDeactivateCmsMetadataKeysRequest;
import com.google.ads.admanager.v1.BatchDeactivateCmsMetadataKeysResponse;
import com.google.ads.admanager.v1.CmsMetadataKey;
import com.google.ads.admanager.v1.GetCmsMetadataKeyRequest;
import com.google.ads.admanager.v1.ListCmsMetadataKeysRequest;
import com.google.ads.admanager.v1.ListCmsMetadataKeysResponse;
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
 * Settings class to configure an instance of {@link CmsMetadataKeyServiceStub}.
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
 * of getCmsMetadataKey:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * CmsMetadataKeyServiceStubSettings.Builder cmsMetadataKeyServiceSettingsBuilder =
 *     CmsMetadataKeyServiceStubSettings.newBuilder();
 * cmsMetadataKeyServiceSettingsBuilder
 *     .getCmsMetadataKeySettings()
 *     .setRetrySettings(
 *         cmsMetadataKeyServiceSettingsBuilder
 *             .getCmsMetadataKeySettings()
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
 * CmsMetadataKeyServiceStubSettings cmsMetadataKeyServiceSettings =
 *     cmsMetadataKeyServiceSettingsBuilder.build();
 * }</pre>
 *
 * <p>Please refer to the <a href="https://docs.cloud.google.com/java/docs/client-retries">Client
 * Side Retry Guide</a> for additional support in setting retries.
 */
@NullMarked
@Generated("by gapic-generator-java")
@SuppressWarnings("CanonicalDuration")
public class CmsMetadataKeyServiceStubSettings
    extends StubSettings<CmsMetadataKeyServiceStubSettings> {
  /** The default scopes of the service. */
  private static final ImmutableList<String> DEFAULT_SERVICE_SCOPES =
      ImmutableList.<String>builder()
          .add("https://www.googleapis.com/auth/admanager")
          .add("https://www.googleapis.com/auth/admanager.readonly")
          .build();

  private final UnaryCallSettings<GetCmsMetadataKeyRequest, CmsMetadataKey>
      getCmsMetadataKeySettings;
  private final PagedCallSettings<
          ListCmsMetadataKeysRequest, ListCmsMetadataKeysResponse, ListCmsMetadataKeysPagedResponse>
      listCmsMetadataKeysSettings;
  private final UnaryCallSettings<
          BatchActivateCmsMetadataKeysRequest, BatchActivateCmsMetadataKeysResponse>
      batchActivateCmsMetadataKeysSettings;
  private final UnaryCallSettings<
          BatchDeactivateCmsMetadataKeysRequest, BatchDeactivateCmsMetadataKeysResponse>
      batchDeactivateCmsMetadataKeysSettings;

  private static final PagedListDescriptor<
          ListCmsMetadataKeysRequest, ListCmsMetadataKeysResponse, CmsMetadataKey>
      LIST_CMS_METADATA_KEYS_PAGE_STR_DESC =
          new PagedListDescriptor<
              ListCmsMetadataKeysRequest, ListCmsMetadataKeysResponse, CmsMetadataKey>() {
            @Override
            public String emptyToken() {
              return "";
            }

            @Override
            public ListCmsMetadataKeysRequest injectToken(
                ListCmsMetadataKeysRequest payload, String token) {
              return ListCmsMetadataKeysRequest.newBuilder(payload).setPageToken(token).build();
            }

            @Override
            public ListCmsMetadataKeysRequest injectPageSize(
                ListCmsMetadataKeysRequest payload, int pageSize) {
              return ListCmsMetadataKeysRequest.newBuilder(payload).setPageSize(pageSize).build();
            }

            @Override
            public Integer extractPageSize(ListCmsMetadataKeysRequest payload) {
              return payload.getPageSize();
            }

            @Override
            public String extractNextToken(ListCmsMetadataKeysResponse payload) {
              return payload.getNextPageToken();
            }

            @Override
            public Iterable<CmsMetadataKey> extractResources(ListCmsMetadataKeysResponse payload) {
              return payload.getCmsMetadataKeysList();
            }
          };

  private static final PagedListResponseFactory<
          ListCmsMetadataKeysRequest, ListCmsMetadataKeysResponse, ListCmsMetadataKeysPagedResponse>
      LIST_CMS_METADATA_KEYS_PAGE_STR_FACT =
          new PagedListResponseFactory<
              ListCmsMetadataKeysRequest,
              ListCmsMetadataKeysResponse,
              ListCmsMetadataKeysPagedResponse>() {
            @Override
            public ApiFuture<ListCmsMetadataKeysPagedResponse> getFuturePagedResponse(
                UnaryCallable<ListCmsMetadataKeysRequest, ListCmsMetadataKeysResponse> callable,
                ListCmsMetadataKeysRequest request,
                ApiCallContext context,
                ApiFuture<ListCmsMetadataKeysResponse> futureResponse) {
              PageContext<ListCmsMetadataKeysRequest, ListCmsMetadataKeysResponse, CmsMetadataKey>
                  pageContext =
                      PageContext.create(
                          callable, LIST_CMS_METADATA_KEYS_PAGE_STR_DESC, request, context);
              return ListCmsMetadataKeysPagedResponse.createAsync(pageContext, futureResponse);
            }
          };

  /** Returns the object with the settings used for calls to getCmsMetadataKey. */
  public UnaryCallSettings<GetCmsMetadataKeyRequest, CmsMetadataKey> getCmsMetadataKeySettings() {
    return getCmsMetadataKeySettings;
  }

  /** Returns the object with the settings used for calls to listCmsMetadataKeys. */
  public PagedCallSettings<
          ListCmsMetadataKeysRequest, ListCmsMetadataKeysResponse, ListCmsMetadataKeysPagedResponse>
      listCmsMetadataKeysSettings() {
    return listCmsMetadataKeysSettings;
  }

  /** Returns the object with the settings used for calls to batchActivateCmsMetadataKeys. */
  public UnaryCallSettings<
          BatchActivateCmsMetadataKeysRequest, BatchActivateCmsMetadataKeysResponse>
      batchActivateCmsMetadataKeysSettings() {
    return batchActivateCmsMetadataKeysSettings;
  }

  /** Returns the object with the settings used for calls to batchDeactivateCmsMetadataKeys. */
  public UnaryCallSettings<
          BatchDeactivateCmsMetadataKeysRequest, BatchDeactivateCmsMetadataKeysResponse>
      batchDeactivateCmsMetadataKeysSettings() {
    return batchDeactivateCmsMetadataKeysSettings;
  }

  public CmsMetadataKeyServiceStub createStub() throws IOException {
    if (getTransportChannelProvider()
        .getTransportName()
        .equals(HttpJsonTransportChannel.getHttpJsonTransportName())) {
      return HttpJsonCmsMetadataKeyServiceStub.create(this);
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
            "gapic", GaxProperties.getLibraryVersion(CmsMetadataKeyServiceStubSettings.class))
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

  protected CmsMetadataKeyServiceStubSettings(Builder settingsBuilder) throws IOException {
    super(settingsBuilder);

    getCmsMetadataKeySettings = settingsBuilder.getCmsMetadataKeySettings().build();
    listCmsMetadataKeysSettings = settingsBuilder.listCmsMetadataKeysSettings().build();
    batchActivateCmsMetadataKeysSettings =
        settingsBuilder.batchActivateCmsMetadataKeysSettings().build();
    batchDeactivateCmsMetadataKeysSettings =
        settingsBuilder.batchDeactivateCmsMetadataKeysSettings().build();
  }

  @Override
  protected LibraryMetadata getLibraryMetadata() {
    return LibraryMetadata.newBuilder()
        .setArtifactName("com.google.api-ads:ad-manager")
        .setRepository("googleapis/google-cloud-java")
        .setVersion(Version.VERSION)
        .build();
  }

  /** Builder for CmsMetadataKeyServiceStubSettings. */
  public static class Builder
      extends StubSettings.Builder<CmsMetadataKeyServiceStubSettings, Builder> {
    private final ImmutableList<UnaryCallSettings.Builder<?, ?>> unaryMethodSettingsBuilders;
    private final UnaryCallSettings.Builder<GetCmsMetadataKeyRequest, CmsMetadataKey>
        getCmsMetadataKeySettings;
    private final PagedCallSettings.Builder<
            ListCmsMetadataKeysRequest,
            ListCmsMetadataKeysResponse,
            ListCmsMetadataKeysPagedResponse>
        listCmsMetadataKeysSettings;
    private final UnaryCallSettings.Builder<
            BatchActivateCmsMetadataKeysRequest, BatchActivateCmsMetadataKeysResponse>
        batchActivateCmsMetadataKeysSettings;
    private final UnaryCallSettings.Builder<
            BatchDeactivateCmsMetadataKeysRequest, BatchDeactivateCmsMetadataKeysResponse>
        batchDeactivateCmsMetadataKeysSettings;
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

      getCmsMetadataKeySettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      listCmsMetadataKeysSettings =
          PagedCallSettings.newBuilder(LIST_CMS_METADATA_KEYS_PAGE_STR_FACT);
      batchActivateCmsMetadataKeysSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      batchDeactivateCmsMetadataKeysSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();

      unaryMethodSettingsBuilders =
          ImmutableList.<UnaryCallSettings.Builder<?, ?>>of(
              getCmsMetadataKeySettings,
              listCmsMetadataKeysSettings,
              batchActivateCmsMetadataKeysSettings,
              batchDeactivateCmsMetadataKeysSettings);
      initDefaults(this);
    }

    protected Builder(CmsMetadataKeyServiceStubSettings settings) {
      super(settings);

      getCmsMetadataKeySettings = settings.getCmsMetadataKeySettings.toBuilder();
      listCmsMetadataKeysSettings = settings.listCmsMetadataKeysSettings.toBuilder();
      batchActivateCmsMetadataKeysSettings =
          settings.batchActivateCmsMetadataKeysSettings.toBuilder();
      batchDeactivateCmsMetadataKeysSettings =
          settings.batchDeactivateCmsMetadataKeysSettings.toBuilder();

      unaryMethodSettingsBuilders =
          ImmutableList.<UnaryCallSettings.Builder<?, ?>>of(
              getCmsMetadataKeySettings,
              listCmsMetadataKeysSettings,
              batchActivateCmsMetadataKeysSettings,
              batchDeactivateCmsMetadataKeysSettings);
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
          .getCmsMetadataKeySettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .listCmsMetadataKeysSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .batchActivateCmsMetadataKeysSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .batchDeactivateCmsMetadataKeysSettings()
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

    /** Returns the builder for the settings used for calls to getCmsMetadataKey. */
    public UnaryCallSettings.Builder<GetCmsMetadataKeyRequest, CmsMetadataKey>
        getCmsMetadataKeySettings() {
      return getCmsMetadataKeySettings;
    }

    /** Returns the builder for the settings used for calls to listCmsMetadataKeys. */
    public PagedCallSettings.Builder<
            ListCmsMetadataKeysRequest,
            ListCmsMetadataKeysResponse,
            ListCmsMetadataKeysPagedResponse>
        listCmsMetadataKeysSettings() {
      return listCmsMetadataKeysSettings;
    }

    /** Returns the builder for the settings used for calls to batchActivateCmsMetadataKeys. */
    public UnaryCallSettings.Builder<
            BatchActivateCmsMetadataKeysRequest, BatchActivateCmsMetadataKeysResponse>
        batchActivateCmsMetadataKeysSettings() {
      return batchActivateCmsMetadataKeysSettings;
    }

    /** Returns the builder for the settings used for calls to batchDeactivateCmsMetadataKeys. */
    public UnaryCallSettings.Builder<
            BatchDeactivateCmsMetadataKeysRequest, BatchDeactivateCmsMetadataKeysResponse>
        batchDeactivateCmsMetadataKeysSettings() {
      return batchDeactivateCmsMetadataKeysSettings;
    }

    @Override
    public CmsMetadataKeyServiceStubSettings build() throws IOException {
      return new CmsMetadataKeyServiceStubSettings(this);
    }
  }
}

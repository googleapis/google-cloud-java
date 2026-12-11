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

import static com.google.ads.admanager.v1.CustomTargetingValueServiceClient.ListCustomTargetingValuesPagedResponse;

import com.google.ads.admanager.v1.BatchActivateCustomTargetingValuesRequest;
import com.google.ads.admanager.v1.BatchActivateCustomTargetingValuesResponse;
import com.google.ads.admanager.v1.BatchCreateCustomTargetingValuesRequest;
import com.google.ads.admanager.v1.BatchCreateCustomTargetingValuesResponse;
import com.google.ads.admanager.v1.BatchDeactivateCustomTargetingValuesRequest;
import com.google.ads.admanager.v1.BatchDeactivateCustomTargetingValuesResponse;
import com.google.ads.admanager.v1.BatchUpdateCustomTargetingValuesRequest;
import com.google.ads.admanager.v1.BatchUpdateCustomTargetingValuesResponse;
import com.google.ads.admanager.v1.CreateCustomTargetingValueRequest;
import com.google.ads.admanager.v1.CustomTargetingValue;
import com.google.ads.admanager.v1.GetCustomTargetingValueRequest;
import com.google.ads.admanager.v1.ListCustomTargetingValuesRequest;
import com.google.ads.admanager.v1.ListCustomTargetingValuesResponse;
import com.google.ads.admanager.v1.UpdateCustomTargetingValueRequest;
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
 * Settings class to configure an instance of {@link CustomTargetingValueServiceStub}.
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
 * of getCustomTargetingValue:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * CustomTargetingValueServiceStubSettings.Builder customTargetingValueServiceSettingsBuilder =
 *     CustomTargetingValueServiceStubSettings.newBuilder();
 * customTargetingValueServiceSettingsBuilder
 *     .getCustomTargetingValueSettings()
 *     .setRetrySettings(
 *         customTargetingValueServiceSettingsBuilder
 *             .getCustomTargetingValueSettings()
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
 * CustomTargetingValueServiceStubSettings customTargetingValueServiceSettings =
 *     customTargetingValueServiceSettingsBuilder.build();
 * }</pre>
 *
 * <p>Please refer to the <a href="https://docs.cloud.google.com/java/docs/client-retries">Client
 * Side Retry Guide</a> for additional support in setting retries.
 */
@NullMarked
@Generated("by gapic-generator-java")
@SuppressWarnings("CanonicalDuration")
public class CustomTargetingValueServiceStubSettings
    extends StubSettings<CustomTargetingValueServiceStubSettings> {
  /** The default scopes of the service. */
  private static final ImmutableList<String> DEFAULT_SERVICE_SCOPES =
      ImmutableList.<String>builder()
          .add("https://www.googleapis.com/auth/admanager")
          .add("https://www.googleapis.com/auth/admanager.readonly")
          .build();

  private final UnaryCallSettings<GetCustomTargetingValueRequest, CustomTargetingValue>
      getCustomTargetingValueSettings;
  private final PagedCallSettings<
          ListCustomTargetingValuesRequest,
          ListCustomTargetingValuesResponse,
          ListCustomTargetingValuesPagedResponse>
      listCustomTargetingValuesSettings;
  private final UnaryCallSettings<CreateCustomTargetingValueRequest, CustomTargetingValue>
      createCustomTargetingValueSettings;
  private final UnaryCallSettings<
          BatchCreateCustomTargetingValuesRequest, BatchCreateCustomTargetingValuesResponse>
      batchCreateCustomTargetingValuesSettings;
  private final UnaryCallSettings<UpdateCustomTargetingValueRequest, CustomTargetingValue>
      updateCustomTargetingValueSettings;
  private final UnaryCallSettings<
          BatchUpdateCustomTargetingValuesRequest, BatchUpdateCustomTargetingValuesResponse>
      batchUpdateCustomTargetingValuesSettings;
  private final UnaryCallSettings<
          BatchActivateCustomTargetingValuesRequest, BatchActivateCustomTargetingValuesResponse>
      batchActivateCustomTargetingValuesSettings;
  private final UnaryCallSettings<
          BatchDeactivateCustomTargetingValuesRequest, BatchDeactivateCustomTargetingValuesResponse>
      batchDeactivateCustomTargetingValuesSettings;

  private static final PagedListDescriptor<
          ListCustomTargetingValuesRequest, ListCustomTargetingValuesResponse, CustomTargetingValue>
      LIST_CUSTOM_TARGETING_VALUES_PAGE_STR_DESC =
          new PagedListDescriptor<
              ListCustomTargetingValuesRequest,
              ListCustomTargetingValuesResponse,
              CustomTargetingValue>() {
            @Override
            public String emptyToken() {
              return "";
            }

            @Override
            public ListCustomTargetingValuesRequest injectToken(
                ListCustomTargetingValuesRequest payload, String token) {
              return ListCustomTargetingValuesRequest.newBuilder(payload)
                  .setPageToken(token)
                  .build();
            }

            @Override
            public ListCustomTargetingValuesRequest injectPageSize(
                ListCustomTargetingValuesRequest payload, int pageSize) {
              return ListCustomTargetingValuesRequest.newBuilder(payload)
                  .setPageSize(pageSize)
                  .build();
            }

            @Override
            public Integer extractPageSize(ListCustomTargetingValuesRequest payload) {
              return payload.getPageSize();
            }

            @Override
            public String extractNextToken(ListCustomTargetingValuesResponse payload) {
              return payload.getNextPageToken();
            }

            @Override
            public Iterable<CustomTargetingValue> extractResources(
                ListCustomTargetingValuesResponse payload) {
              return payload.getCustomTargetingValuesList();
            }
          };

  private static final PagedListResponseFactory<
          ListCustomTargetingValuesRequest,
          ListCustomTargetingValuesResponse,
          ListCustomTargetingValuesPagedResponse>
      LIST_CUSTOM_TARGETING_VALUES_PAGE_STR_FACT =
          new PagedListResponseFactory<
              ListCustomTargetingValuesRequest,
              ListCustomTargetingValuesResponse,
              ListCustomTargetingValuesPagedResponse>() {
            @Override
            public ApiFuture<ListCustomTargetingValuesPagedResponse> getFuturePagedResponse(
                UnaryCallable<ListCustomTargetingValuesRequest, ListCustomTargetingValuesResponse>
                    callable,
                ListCustomTargetingValuesRequest request,
                ApiCallContext context,
                ApiFuture<ListCustomTargetingValuesResponse> futureResponse) {
              PageContext<
                      ListCustomTargetingValuesRequest,
                      ListCustomTargetingValuesResponse,
                      CustomTargetingValue>
                  pageContext =
                      PageContext.create(
                          callable, LIST_CUSTOM_TARGETING_VALUES_PAGE_STR_DESC, request, context);
              return ListCustomTargetingValuesPagedResponse.createAsync(
                  pageContext, futureResponse);
            }
          };

  /** Returns the object with the settings used for calls to getCustomTargetingValue. */
  public UnaryCallSettings<GetCustomTargetingValueRequest, CustomTargetingValue>
      getCustomTargetingValueSettings() {
    return getCustomTargetingValueSettings;
  }

  /** Returns the object with the settings used for calls to listCustomTargetingValues. */
  public PagedCallSettings<
          ListCustomTargetingValuesRequest,
          ListCustomTargetingValuesResponse,
          ListCustomTargetingValuesPagedResponse>
      listCustomTargetingValuesSettings() {
    return listCustomTargetingValuesSettings;
  }

  /** Returns the object with the settings used for calls to createCustomTargetingValue. */
  public UnaryCallSettings<CreateCustomTargetingValueRequest, CustomTargetingValue>
      createCustomTargetingValueSettings() {
    return createCustomTargetingValueSettings;
  }

  /** Returns the object with the settings used for calls to batchCreateCustomTargetingValues. */
  public UnaryCallSettings<
          BatchCreateCustomTargetingValuesRequest, BatchCreateCustomTargetingValuesResponse>
      batchCreateCustomTargetingValuesSettings() {
    return batchCreateCustomTargetingValuesSettings;
  }

  /** Returns the object with the settings used for calls to updateCustomTargetingValue. */
  public UnaryCallSettings<UpdateCustomTargetingValueRequest, CustomTargetingValue>
      updateCustomTargetingValueSettings() {
    return updateCustomTargetingValueSettings;
  }

  /** Returns the object with the settings used for calls to batchUpdateCustomTargetingValues. */
  public UnaryCallSettings<
          BatchUpdateCustomTargetingValuesRequest, BatchUpdateCustomTargetingValuesResponse>
      batchUpdateCustomTargetingValuesSettings() {
    return batchUpdateCustomTargetingValuesSettings;
  }

  /** Returns the object with the settings used for calls to batchActivateCustomTargetingValues. */
  public UnaryCallSettings<
          BatchActivateCustomTargetingValuesRequest, BatchActivateCustomTargetingValuesResponse>
      batchActivateCustomTargetingValuesSettings() {
    return batchActivateCustomTargetingValuesSettings;
  }

  /**
   * Returns the object with the settings used for calls to batchDeactivateCustomTargetingValues.
   */
  public UnaryCallSettings<
          BatchDeactivateCustomTargetingValuesRequest, BatchDeactivateCustomTargetingValuesResponse>
      batchDeactivateCustomTargetingValuesSettings() {
    return batchDeactivateCustomTargetingValuesSettings;
  }

  public CustomTargetingValueServiceStub createStub() throws IOException {
    if (getTransportChannelProvider()
        .getTransportName()
        .equals(HttpJsonTransportChannel.getHttpJsonTransportName())) {
      return HttpJsonCustomTargetingValueServiceStub.create(this);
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
            "gapic", GaxProperties.getLibraryVersion(CustomTargetingValueServiceStubSettings.class))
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

  protected CustomTargetingValueServiceStubSettings(Builder settingsBuilder) throws IOException {
    super(settingsBuilder);

    getCustomTargetingValueSettings = settingsBuilder.getCustomTargetingValueSettings().build();
    listCustomTargetingValuesSettings = settingsBuilder.listCustomTargetingValuesSettings().build();
    createCustomTargetingValueSettings =
        settingsBuilder.createCustomTargetingValueSettings().build();
    batchCreateCustomTargetingValuesSettings =
        settingsBuilder.batchCreateCustomTargetingValuesSettings().build();
    updateCustomTargetingValueSettings =
        settingsBuilder.updateCustomTargetingValueSettings().build();
    batchUpdateCustomTargetingValuesSettings =
        settingsBuilder.batchUpdateCustomTargetingValuesSettings().build();
    batchActivateCustomTargetingValuesSettings =
        settingsBuilder.batchActivateCustomTargetingValuesSettings().build();
    batchDeactivateCustomTargetingValuesSettings =
        settingsBuilder.batchDeactivateCustomTargetingValuesSettings().build();
  }

  @Override
  protected LibraryMetadata getLibraryMetadata() {
    return LibraryMetadata.newBuilder()
        .setArtifactName("com.google.api-ads:ad-manager")
        .setRepository("googleapis/google-cloud-java")
        .setVersion(Version.VERSION)
        .build();
  }

  /** Builder for CustomTargetingValueServiceStubSettings. */
  public static class Builder
      extends StubSettings.Builder<CustomTargetingValueServiceStubSettings, Builder> {
    private final ImmutableList<UnaryCallSettings.Builder<?, ?>> unaryMethodSettingsBuilders;
    private final UnaryCallSettings.Builder<GetCustomTargetingValueRequest, CustomTargetingValue>
        getCustomTargetingValueSettings;
    private final PagedCallSettings.Builder<
            ListCustomTargetingValuesRequest,
            ListCustomTargetingValuesResponse,
            ListCustomTargetingValuesPagedResponse>
        listCustomTargetingValuesSettings;
    private final UnaryCallSettings.Builder<CreateCustomTargetingValueRequest, CustomTargetingValue>
        createCustomTargetingValueSettings;
    private final UnaryCallSettings.Builder<
            BatchCreateCustomTargetingValuesRequest, BatchCreateCustomTargetingValuesResponse>
        batchCreateCustomTargetingValuesSettings;
    private final UnaryCallSettings.Builder<UpdateCustomTargetingValueRequest, CustomTargetingValue>
        updateCustomTargetingValueSettings;
    private final UnaryCallSettings.Builder<
            BatchUpdateCustomTargetingValuesRequest, BatchUpdateCustomTargetingValuesResponse>
        batchUpdateCustomTargetingValuesSettings;
    private final UnaryCallSettings.Builder<
            BatchActivateCustomTargetingValuesRequest, BatchActivateCustomTargetingValuesResponse>
        batchActivateCustomTargetingValuesSettings;
    private final UnaryCallSettings.Builder<
            BatchDeactivateCustomTargetingValuesRequest,
            BatchDeactivateCustomTargetingValuesResponse>
        batchDeactivateCustomTargetingValuesSettings;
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

      getCustomTargetingValueSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      listCustomTargetingValuesSettings =
          PagedCallSettings.newBuilder(LIST_CUSTOM_TARGETING_VALUES_PAGE_STR_FACT);
      createCustomTargetingValueSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      batchCreateCustomTargetingValuesSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      updateCustomTargetingValueSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      batchUpdateCustomTargetingValuesSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      batchActivateCustomTargetingValuesSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      batchDeactivateCustomTargetingValuesSettings =
          UnaryCallSettings.newUnaryCallSettingsBuilder();

      unaryMethodSettingsBuilders =
          ImmutableList.<UnaryCallSettings.Builder<?, ?>>of(
              getCustomTargetingValueSettings,
              listCustomTargetingValuesSettings,
              createCustomTargetingValueSettings,
              batchCreateCustomTargetingValuesSettings,
              updateCustomTargetingValueSettings,
              batchUpdateCustomTargetingValuesSettings,
              batchActivateCustomTargetingValuesSettings,
              batchDeactivateCustomTargetingValuesSettings);
      initDefaults(this);
    }

    protected Builder(CustomTargetingValueServiceStubSettings settings) {
      super(settings);

      getCustomTargetingValueSettings = settings.getCustomTargetingValueSettings.toBuilder();
      listCustomTargetingValuesSettings = settings.listCustomTargetingValuesSettings.toBuilder();
      createCustomTargetingValueSettings = settings.createCustomTargetingValueSettings.toBuilder();
      batchCreateCustomTargetingValuesSettings =
          settings.batchCreateCustomTargetingValuesSettings.toBuilder();
      updateCustomTargetingValueSettings = settings.updateCustomTargetingValueSettings.toBuilder();
      batchUpdateCustomTargetingValuesSettings =
          settings.batchUpdateCustomTargetingValuesSettings.toBuilder();
      batchActivateCustomTargetingValuesSettings =
          settings.batchActivateCustomTargetingValuesSettings.toBuilder();
      batchDeactivateCustomTargetingValuesSettings =
          settings.batchDeactivateCustomTargetingValuesSettings.toBuilder();

      unaryMethodSettingsBuilders =
          ImmutableList.<UnaryCallSettings.Builder<?, ?>>of(
              getCustomTargetingValueSettings,
              listCustomTargetingValuesSettings,
              createCustomTargetingValueSettings,
              batchCreateCustomTargetingValuesSettings,
              updateCustomTargetingValueSettings,
              batchUpdateCustomTargetingValuesSettings,
              batchActivateCustomTargetingValuesSettings,
              batchDeactivateCustomTargetingValuesSettings);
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
          .getCustomTargetingValueSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .listCustomTargetingValuesSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .createCustomTargetingValueSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .batchCreateCustomTargetingValuesSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .updateCustomTargetingValueSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .batchUpdateCustomTargetingValuesSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .batchActivateCustomTargetingValuesSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .batchDeactivateCustomTargetingValuesSettings()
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

    /** Returns the builder for the settings used for calls to getCustomTargetingValue. */
    public UnaryCallSettings.Builder<GetCustomTargetingValueRequest, CustomTargetingValue>
        getCustomTargetingValueSettings() {
      return getCustomTargetingValueSettings;
    }

    /** Returns the builder for the settings used for calls to listCustomTargetingValues. */
    public PagedCallSettings.Builder<
            ListCustomTargetingValuesRequest,
            ListCustomTargetingValuesResponse,
            ListCustomTargetingValuesPagedResponse>
        listCustomTargetingValuesSettings() {
      return listCustomTargetingValuesSettings;
    }

    /** Returns the builder for the settings used for calls to createCustomTargetingValue. */
    public UnaryCallSettings.Builder<CreateCustomTargetingValueRequest, CustomTargetingValue>
        createCustomTargetingValueSettings() {
      return createCustomTargetingValueSettings;
    }

    /** Returns the builder for the settings used for calls to batchCreateCustomTargetingValues. */
    public UnaryCallSettings.Builder<
            BatchCreateCustomTargetingValuesRequest, BatchCreateCustomTargetingValuesResponse>
        batchCreateCustomTargetingValuesSettings() {
      return batchCreateCustomTargetingValuesSettings;
    }

    /** Returns the builder for the settings used for calls to updateCustomTargetingValue. */
    public UnaryCallSettings.Builder<UpdateCustomTargetingValueRequest, CustomTargetingValue>
        updateCustomTargetingValueSettings() {
      return updateCustomTargetingValueSettings;
    }

    /** Returns the builder for the settings used for calls to batchUpdateCustomTargetingValues. */
    public UnaryCallSettings.Builder<
            BatchUpdateCustomTargetingValuesRequest, BatchUpdateCustomTargetingValuesResponse>
        batchUpdateCustomTargetingValuesSettings() {
      return batchUpdateCustomTargetingValuesSettings;
    }

    /**
     * Returns the builder for the settings used for calls to batchActivateCustomTargetingValues.
     */
    public UnaryCallSettings.Builder<
            BatchActivateCustomTargetingValuesRequest, BatchActivateCustomTargetingValuesResponse>
        batchActivateCustomTargetingValuesSettings() {
      return batchActivateCustomTargetingValuesSettings;
    }

    /**
     * Returns the builder for the settings used for calls to batchDeactivateCustomTargetingValues.
     */
    public UnaryCallSettings.Builder<
            BatchDeactivateCustomTargetingValuesRequest,
            BatchDeactivateCustomTargetingValuesResponse>
        batchDeactivateCustomTargetingValuesSettings() {
      return batchDeactivateCustomTargetingValuesSettings;
    }

    @Override
    public CustomTargetingValueServiceStubSettings build() throws IOException {
      return new CustomTargetingValueServiceStubSettings(this);
    }
  }
}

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

import static com.google.ads.admanager.v1.PricingRuleServiceClient.ListPricingRulesPagedResponse;

import com.google.ads.admanager.v1.BatchActivatePricingRulesRequest;
import com.google.ads.admanager.v1.BatchActivatePricingRulesResponse;
import com.google.ads.admanager.v1.BatchDeactivatePricingRulesRequest;
import com.google.ads.admanager.v1.BatchDeactivatePricingRulesResponse;
import com.google.ads.admanager.v1.BatchEnableTargetCpmPricingRulesRequest;
import com.google.ads.admanager.v1.BatchEnableTargetCpmPricingRulesResponse;
import com.google.ads.admanager.v1.CreatePricingRuleRequest;
import com.google.ads.admanager.v1.GetPricingRuleRequest;
import com.google.ads.admanager.v1.ListPricingRulesRequest;
import com.google.ads.admanager.v1.ListPricingRulesResponse;
import com.google.ads.admanager.v1.PricingRule;
import com.google.ads.admanager.v1.UpdatePricingRuleRequest;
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
 * Settings class to configure an instance of {@link PricingRuleServiceStub}.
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
 * of getPricingRule:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * PricingRuleServiceStubSettings.Builder pricingRuleServiceSettingsBuilder =
 *     PricingRuleServiceStubSettings.newBuilder();
 * pricingRuleServiceSettingsBuilder
 *     .getPricingRuleSettings()
 *     .setRetrySettings(
 *         pricingRuleServiceSettingsBuilder
 *             .getPricingRuleSettings()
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
 * PricingRuleServiceStubSettings pricingRuleServiceSettings =
 *     pricingRuleServiceSettingsBuilder.build();
 * }</pre>
 *
 * <p>Please refer to the <a href="https://docs.cloud.google.com/java/docs/client-retries">Client
 * Side Retry Guide</a> for additional support in setting retries.
 */
@NullMarked
@Generated("by gapic-generator-java")
@SuppressWarnings("CanonicalDuration")
public class PricingRuleServiceStubSettings extends StubSettings<PricingRuleServiceStubSettings> {
  /** The default scopes of the service. */
  private static final ImmutableList<String> DEFAULT_SERVICE_SCOPES =
      ImmutableList.<String>builder()
          .add("https://www.googleapis.com/auth/admanager")
          .add("https://www.googleapis.com/auth/admanager.readonly")
          .build();

  private final UnaryCallSettings<GetPricingRuleRequest, PricingRule> getPricingRuleSettings;
  private final PagedCallSettings<
          ListPricingRulesRequest, ListPricingRulesResponse, ListPricingRulesPagedResponse>
      listPricingRulesSettings;
  private final UnaryCallSettings<CreatePricingRuleRequest, PricingRule> createPricingRuleSettings;
  private final UnaryCallSettings<UpdatePricingRuleRequest, PricingRule> updatePricingRuleSettings;
  private final UnaryCallSettings<
          BatchActivatePricingRulesRequest, BatchActivatePricingRulesResponse>
      batchActivatePricingRulesSettings;
  private final UnaryCallSettings<
          BatchDeactivatePricingRulesRequest, BatchDeactivatePricingRulesResponse>
      batchDeactivatePricingRulesSettings;
  private final UnaryCallSettings<
          BatchEnableTargetCpmPricingRulesRequest, BatchEnableTargetCpmPricingRulesResponse>
      batchEnableTargetCpmPricingRulesSettings;

  private static final PagedListDescriptor<
          ListPricingRulesRequest, ListPricingRulesResponse, PricingRule>
      LIST_PRICING_RULES_PAGE_STR_DESC =
          new PagedListDescriptor<
              ListPricingRulesRequest, ListPricingRulesResponse, PricingRule>() {
            @Override
            public String emptyToken() {
              return "";
            }

            @Override
            public ListPricingRulesRequest injectToken(
                ListPricingRulesRequest payload, String token) {
              return ListPricingRulesRequest.newBuilder(payload).setPageToken(token).build();
            }

            @Override
            public ListPricingRulesRequest injectPageSize(
                ListPricingRulesRequest payload, int pageSize) {
              return ListPricingRulesRequest.newBuilder(payload).setPageSize(pageSize).build();
            }

            @Override
            public Integer extractPageSize(ListPricingRulesRequest payload) {
              return payload.getPageSize();
            }

            @Override
            public String extractNextToken(ListPricingRulesResponse payload) {
              return payload.getNextPageToken();
            }

            @Override
            public Iterable<PricingRule> extractResources(ListPricingRulesResponse payload) {
              return payload.getPricingRulesList();
            }
          };

  private static final PagedListResponseFactory<
          ListPricingRulesRequest, ListPricingRulesResponse, ListPricingRulesPagedResponse>
      LIST_PRICING_RULES_PAGE_STR_FACT =
          new PagedListResponseFactory<
              ListPricingRulesRequest, ListPricingRulesResponse, ListPricingRulesPagedResponse>() {
            @Override
            public ApiFuture<ListPricingRulesPagedResponse> getFuturePagedResponse(
                UnaryCallable<ListPricingRulesRequest, ListPricingRulesResponse> callable,
                ListPricingRulesRequest request,
                ApiCallContext context,
                ApiFuture<ListPricingRulesResponse> futureResponse) {
              PageContext<ListPricingRulesRequest, ListPricingRulesResponse, PricingRule>
                  pageContext =
                      PageContext.create(
                          callable, LIST_PRICING_RULES_PAGE_STR_DESC, request, context);
              return ListPricingRulesPagedResponse.createAsync(pageContext, futureResponse);
            }
          };

  /** Returns the object with the settings used for calls to getPricingRule. */
  public UnaryCallSettings<GetPricingRuleRequest, PricingRule> getPricingRuleSettings() {
    return getPricingRuleSettings;
  }

  /** Returns the object with the settings used for calls to listPricingRules. */
  public PagedCallSettings<
          ListPricingRulesRequest, ListPricingRulesResponse, ListPricingRulesPagedResponse>
      listPricingRulesSettings() {
    return listPricingRulesSettings;
  }

  /** Returns the object with the settings used for calls to createPricingRule. */
  public UnaryCallSettings<CreatePricingRuleRequest, PricingRule> createPricingRuleSettings() {
    return createPricingRuleSettings;
  }

  /** Returns the object with the settings used for calls to updatePricingRule. */
  public UnaryCallSettings<UpdatePricingRuleRequest, PricingRule> updatePricingRuleSettings() {
    return updatePricingRuleSettings;
  }

  /** Returns the object with the settings used for calls to batchActivatePricingRules. */
  public UnaryCallSettings<BatchActivatePricingRulesRequest, BatchActivatePricingRulesResponse>
      batchActivatePricingRulesSettings() {
    return batchActivatePricingRulesSettings;
  }

  /** Returns the object with the settings used for calls to batchDeactivatePricingRules. */
  public UnaryCallSettings<BatchDeactivatePricingRulesRequest, BatchDeactivatePricingRulesResponse>
      batchDeactivatePricingRulesSettings() {
    return batchDeactivatePricingRulesSettings;
  }

  /** Returns the object with the settings used for calls to batchEnableTargetCpmPricingRules. */
  public UnaryCallSettings<
          BatchEnableTargetCpmPricingRulesRequest, BatchEnableTargetCpmPricingRulesResponse>
      batchEnableTargetCpmPricingRulesSettings() {
    return batchEnableTargetCpmPricingRulesSettings;
  }

  public PricingRuleServiceStub createStub() throws IOException {
    if (getTransportChannelProvider()
        .getTransportName()
        .equals(HttpJsonTransportChannel.getHttpJsonTransportName())) {
      return HttpJsonPricingRuleServiceStub.create(this);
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
            "gapic", GaxProperties.getLibraryVersion(PricingRuleServiceStubSettings.class))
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

  protected PricingRuleServiceStubSettings(Builder settingsBuilder) throws IOException {
    super(settingsBuilder);

    getPricingRuleSettings = settingsBuilder.getPricingRuleSettings().build();
    listPricingRulesSettings = settingsBuilder.listPricingRulesSettings().build();
    createPricingRuleSettings = settingsBuilder.createPricingRuleSettings().build();
    updatePricingRuleSettings = settingsBuilder.updatePricingRuleSettings().build();
    batchActivatePricingRulesSettings = settingsBuilder.batchActivatePricingRulesSettings().build();
    batchDeactivatePricingRulesSettings =
        settingsBuilder.batchDeactivatePricingRulesSettings().build();
    batchEnableTargetCpmPricingRulesSettings =
        settingsBuilder.batchEnableTargetCpmPricingRulesSettings().build();
  }

  @Override
  protected LibraryMetadata getLibraryMetadata() {
    return LibraryMetadata.newBuilder()
        .setArtifactName("com.google.api-ads:ad-manager")
        .setRepository("googleapis/google-cloud-java")
        .setVersion(Version.VERSION)
        .build();
  }

  /** Builder for PricingRuleServiceStubSettings. */
  public static class Builder
      extends StubSettings.Builder<PricingRuleServiceStubSettings, Builder> {
    private final ImmutableList<UnaryCallSettings.Builder<?, ?>> unaryMethodSettingsBuilders;
    private final UnaryCallSettings.Builder<GetPricingRuleRequest, PricingRule>
        getPricingRuleSettings;
    private final PagedCallSettings.Builder<
            ListPricingRulesRequest, ListPricingRulesResponse, ListPricingRulesPagedResponse>
        listPricingRulesSettings;
    private final UnaryCallSettings.Builder<CreatePricingRuleRequest, PricingRule>
        createPricingRuleSettings;
    private final UnaryCallSettings.Builder<UpdatePricingRuleRequest, PricingRule>
        updatePricingRuleSettings;
    private final UnaryCallSettings.Builder<
            BatchActivatePricingRulesRequest, BatchActivatePricingRulesResponse>
        batchActivatePricingRulesSettings;
    private final UnaryCallSettings.Builder<
            BatchDeactivatePricingRulesRequest, BatchDeactivatePricingRulesResponse>
        batchDeactivatePricingRulesSettings;
    private final UnaryCallSettings.Builder<
            BatchEnableTargetCpmPricingRulesRequest, BatchEnableTargetCpmPricingRulesResponse>
        batchEnableTargetCpmPricingRulesSettings;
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

      getPricingRuleSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      listPricingRulesSettings = PagedCallSettings.newBuilder(LIST_PRICING_RULES_PAGE_STR_FACT);
      createPricingRuleSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      updatePricingRuleSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      batchActivatePricingRulesSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      batchDeactivatePricingRulesSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      batchEnableTargetCpmPricingRulesSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();

      unaryMethodSettingsBuilders =
          ImmutableList.<UnaryCallSettings.Builder<?, ?>>of(
              getPricingRuleSettings,
              listPricingRulesSettings,
              createPricingRuleSettings,
              updatePricingRuleSettings,
              batchActivatePricingRulesSettings,
              batchDeactivatePricingRulesSettings,
              batchEnableTargetCpmPricingRulesSettings);
      initDefaults(this);
    }

    protected Builder(PricingRuleServiceStubSettings settings) {
      super(settings);

      getPricingRuleSettings = settings.getPricingRuleSettings.toBuilder();
      listPricingRulesSettings = settings.listPricingRulesSettings.toBuilder();
      createPricingRuleSettings = settings.createPricingRuleSettings.toBuilder();
      updatePricingRuleSettings = settings.updatePricingRuleSettings.toBuilder();
      batchActivatePricingRulesSettings = settings.batchActivatePricingRulesSettings.toBuilder();
      batchDeactivatePricingRulesSettings =
          settings.batchDeactivatePricingRulesSettings.toBuilder();
      batchEnableTargetCpmPricingRulesSettings =
          settings.batchEnableTargetCpmPricingRulesSettings.toBuilder();

      unaryMethodSettingsBuilders =
          ImmutableList.<UnaryCallSettings.Builder<?, ?>>of(
              getPricingRuleSettings,
              listPricingRulesSettings,
              createPricingRuleSettings,
              updatePricingRuleSettings,
              batchActivatePricingRulesSettings,
              batchDeactivatePricingRulesSettings,
              batchEnableTargetCpmPricingRulesSettings);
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
          .getPricingRuleSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .listPricingRulesSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .createPricingRuleSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .updatePricingRuleSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .batchActivatePricingRulesSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .batchDeactivatePricingRulesSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .batchEnableTargetCpmPricingRulesSettings()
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

    /** Returns the builder for the settings used for calls to getPricingRule. */
    public UnaryCallSettings.Builder<GetPricingRuleRequest, PricingRule> getPricingRuleSettings() {
      return getPricingRuleSettings;
    }

    /** Returns the builder for the settings used for calls to listPricingRules. */
    public PagedCallSettings.Builder<
            ListPricingRulesRequest, ListPricingRulesResponse, ListPricingRulesPagedResponse>
        listPricingRulesSettings() {
      return listPricingRulesSettings;
    }

    /** Returns the builder for the settings used for calls to createPricingRule. */
    public UnaryCallSettings.Builder<CreatePricingRuleRequest, PricingRule>
        createPricingRuleSettings() {
      return createPricingRuleSettings;
    }

    /** Returns the builder for the settings used for calls to updatePricingRule. */
    public UnaryCallSettings.Builder<UpdatePricingRuleRequest, PricingRule>
        updatePricingRuleSettings() {
      return updatePricingRuleSettings;
    }

    /** Returns the builder for the settings used for calls to batchActivatePricingRules. */
    public UnaryCallSettings.Builder<
            BatchActivatePricingRulesRequest, BatchActivatePricingRulesResponse>
        batchActivatePricingRulesSettings() {
      return batchActivatePricingRulesSettings;
    }

    /** Returns the builder for the settings used for calls to batchDeactivatePricingRules. */
    public UnaryCallSettings.Builder<
            BatchDeactivatePricingRulesRequest, BatchDeactivatePricingRulesResponse>
        batchDeactivatePricingRulesSettings() {
      return batchDeactivatePricingRulesSettings;
    }

    /** Returns the builder for the settings used for calls to batchEnableTargetCpmPricingRules. */
    public UnaryCallSettings.Builder<
            BatchEnableTargetCpmPricingRulesRequest, BatchEnableTargetCpmPricingRulesResponse>
        batchEnableTargetCpmPricingRulesSettings() {
      return batchEnableTargetCpmPricingRulesSettings;
    }

    @Override
    public PricingRuleServiceStubSettings build() throws IOException {
      return new PricingRuleServiceStubSettings(this);
    }
  }
}

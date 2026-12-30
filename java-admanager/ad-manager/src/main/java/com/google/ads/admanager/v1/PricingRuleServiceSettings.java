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

import static com.google.ads.admanager.v1.PricingRuleServiceClient.ListPricingRulesPagedResponse;

import com.google.ads.admanager.v1.stub.PricingRuleServiceStubSettings;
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
 * Settings class to configure an instance of {@link PricingRuleServiceClient}.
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
 * PricingRuleServiceSettings.Builder pricingRuleServiceSettingsBuilder =
 *     PricingRuleServiceSettings.newBuilder();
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
 * PricingRuleServiceSettings pricingRuleServiceSettings =
 *     pricingRuleServiceSettingsBuilder.build();
 * }</pre>
 *
 * <p>Please refer to the <a href="https://docs.cloud.google.com/java/docs/client-retries">Client
 * Side Retry Guide</a> for additional support in setting retries.
 */
@NullMarked
@Generated("by gapic-generator-java")
public class PricingRuleServiceSettings extends ClientSettings<PricingRuleServiceSettings> {

  /** Returns the object with the settings used for calls to getPricingRule. */
  public UnaryCallSettings<GetPricingRuleRequest, PricingRule> getPricingRuleSettings() {
    return ((PricingRuleServiceStubSettings) getStubSettings()).getPricingRuleSettings();
  }

  /** Returns the object with the settings used for calls to listPricingRules. */
  public PagedCallSettings<
          ListPricingRulesRequest, ListPricingRulesResponse, ListPricingRulesPagedResponse>
      listPricingRulesSettings() {
    return ((PricingRuleServiceStubSettings) getStubSettings()).listPricingRulesSettings();
  }

  /** Returns the object with the settings used for calls to createPricingRule. */
  public UnaryCallSettings<CreatePricingRuleRequest, PricingRule> createPricingRuleSettings() {
    return ((PricingRuleServiceStubSettings) getStubSettings()).createPricingRuleSettings();
  }

  /** Returns the object with the settings used for calls to updatePricingRule. */
  public UnaryCallSettings<UpdatePricingRuleRequest, PricingRule> updatePricingRuleSettings() {
    return ((PricingRuleServiceStubSettings) getStubSettings()).updatePricingRuleSettings();
  }

  /** Returns the object with the settings used for calls to batchActivatePricingRules. */
  public UnaryCallSettings<BatchActivatePricingRulesRequest, BatchActivatePricingRulesResponse>
      batchActivatePricingRulesSettings() {
    return ((PricingRuleServiceStubSettings) getStubSettings()).batchActivatePricingRulesSettings();
  }

  /** Returns the object with the settings used for calls to batchDeactivatePricingRules. */
  public UnaryCallSettings<BatchDeactivatePricingRulesRequest, BatchDeactivatePricingRulesResponse>
      batchDeactivatePricingRulesSettings() {
    return ((PricingRuleServiceStubSettings) getStubSettings())
        .batchDeactivatePricingRulesSettings();
  }

  /** Returns the object with the settings used for calls to batchEnableTargetCpmPricingRules. */
  public UnaryCallSettings<
          BatchEnableTargetCpmPricingRulesRequest, BatchEnableTargetCpmPricingRulesResponse>
      batchEnableTargetCpmPricingRulesSettings() {
    return ((PricingRuleServiceStubSettings) getStubSettings())
        .batchEnableTargetCpmPricingRulesSettings();
  }

  public static final PricingRuleServiceSettings create(PricingRuleServiceStubSettings stub)
      throws IOException {
    return new PricingRuleServiceSettings.Builder(stub.toBuilder()).build();
  }

  /** Returns a builder for the default ExecutorProvider for this service. */
  public static InstantiatingExecutorProvider.Builder defaultExecutorProviderBuilder() {
    return PricingRuleServiceStubSettings.defaultExecutorProviderBuilder();
  }

  /** Returns the default service endpoint. */
  public static String getDefaultEndpoint() {
    return PricingRuleServiceStubSettings.getDefaultEndpoint();
  }

  /** Returns the default service scopes. */
  public static List<String> getDefaultServiceScopes() {
    return PricingRuleServiceStubSettings.getDefaultServiceScopes();
  }

  /** Returns a builder for the default credentials for this service. */
  public static GoogleCredentialsProvider.Builder defaultCredentialsProviderBuilder() {
    return PricingRuleServiceStubSettings.defaultCredentialsProviderBuilder();
  }

  /** Returns a builder for the default ChannelProvider for this service. */
  public static InstantiatingHttpJsonChannelProvider.Builder
      defaultHttpJsonTransportProviderBuilder() {
    return PricingRuleServiceStubSettings.defaultHttpJsonTransportProviderBuilder();
  }

  public static TransportChannelProvider defaultTransportChannelProvider() {
    return PricingRuleServiceStubSettings.defaultTransportChannelProvider();
  }

  public static ApiClientHeaderProvider.Builder defaultApiClientHeaderProviderBuilder() {
    return PricingRuleServiceStubSettings.defaultApiClientHeaderProviderBuilder();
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

  protected PricingRuleServiceSettings(Builder settingsBuilder) throws IOException {
    super(settingsBuilder);
  }

  /** Builder for PricingRuleServiceSettings. */
  public static class Builder extends ClientSettings.Builder<PricingRuleServiceSettings, Builder> {

    protected Builder() throws IOException {
      this(((ClientContext) null));
    }

    protected Builder(@Nullable ClientContext clientContext) {
      super(PricingRuleServiceStubSettings.newBuilder(clientContext));
    }

    protected Builder(PricingRuleServiceSettings settings) {
      super(settings.getStubSettings().toBuilder());
    }

    protected Builder(PricingRuleServiceStubSettings.Builder stubSettings) {
      super(stubSettings);
    }

    private static Builder createDefault() {
      return new Builder(PricingRuleServiceStubSettings.newBuilder());
    }

    public PricingRuleServiceStubSettings.Builder getStubSettingsBuilder() {
      return ((PricingRuleServiceStubSettings.Builder) getStubSettings());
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

    /** Returns the builder for the settings used for calls to getPricingRule. */
    public UnaryCallSettings.Builder<GetPricingRuleRequest, PricingRule> getPricingRuleSettings() {
      return getStubSettingsBuilder().getPricingRuleSettings();
    }

    /** Returns the builder for the settings used for calls to listPricingRules. */
    public PagedCallSettings.Builder<
            ListPricingRulesRequest, ListPricingRulesResponse, ListPricingRulesPagedResponse>
        listPricingRulesSettings() {
      return getStubSettingsBuilder().listPricingRulesSettings();
    }

    /** Returns the builder for the settings used for calls to createPricingRule. */
    public UnaryCallSettings.Builder<CreatePricingRuleRequest, PricingRule>
        createPricingRuleSettings() {
      return getStubSettingsBuilder().createPricingRuleSettings();
    }

    /** Returns the builder for the settings used for calls to updatePricingRule. */
    public UnaryCallSettings.Builder<UpdatePricingRuleRequest, PricingRule>
        updatePricingRuleSettings() {
      return getStubSettingsBuilder().updatePricingRuleSettings();
    }

    /** Returns the builder for the settings used for calls to batchActivatePricingRules. */
    public UnaryCallSettings.Builder<
            BatchActivatePricingRulesRequest, BatchActivatePricingRulesResponse>
        batchActivatePricingRulesSettings() {
      return getStubSettingsBuilder().batchActivatePricingRulesSettings();
    }

    /** Returns the builder for the settings used for calls to batchDeactivatePricingRules. */
    public UnaryCallSettings.Builder<
            BatchDeactivatePricingRulesRequest, BatchDeactivatePricingRulesResponse>
        batchDeactivatePricingRulesSettings() {
      return getStubSettingsBuilder().batchDeactivatePricingRulesSettings();
    }

    /** Returns the builder for the settings used for calls to batchEnableTargetCpmPricingRules. */
    public UnaryCallSettings.Builder<
            BatchEnableTargetCpmPricingRulesRequest, BatchEnableTargetCpmPricingRulesResponse>
        batchEnableTargetCpmPricingRulesSettings() {
      return getStubSettingsBuilder().batchEnableTargetCpmPricingRulesSettings();
    }

    @Override
    public PricingRuleServiceSettings build() throws IOException {
      return new PricingRuleServiceSettings(this);
    }
  }
}

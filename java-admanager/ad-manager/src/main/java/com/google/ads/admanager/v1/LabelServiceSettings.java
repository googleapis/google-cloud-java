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

import static com.google.ads.admanager.v1.LabelServiceClient.ListLabelsPagedResponse;

import com.google.ads.admanager.v1.stub.LabelServiceStubSettings;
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
 * Settings class to configure an instance of {@link LabelServiceClient}.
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
 * of getLabel:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * LabelServiceSettings.Builder labelServiceSettingsBuilder = LabelServiceSettings.newBuilder();
 * labelServiceSettingsBuilder
 *     .getLabelSettings()
 *     .setRetrySettings(
 *         labelServiceSettingsBuilder
 *             .getLabelSettings()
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
 * LabelServiceSettings labelServiceSettings = labelServiceSettingsBuilder.build();
 * }</pre>
 *
 * <p>Please refer to the <a href="https://docs.cloud.google.com/java/docs/client-retries">Client
 * Side Retry Guide</a> for additional support in setting retries.
 */
@NullMarked
@Generated("by gapic-generator-java")
public class LabelServiceSettings extends ClientSettings<LabelServiceSettings> {

  /** Returns the object with the settings used for calls to getLabel. */
  public UnaryCallSettings<GetLabelRequest, Label> getLabelSettings() {
    return ((LabelServiceStubSettings) getStubSettings()).getLabelSettings();
  }

  /** Returns the object with the settings used for calls to listLabels. */
  public PagedCallSettings<ListLabelsRequest, ListLabelsResponse, ListLabelsPagedResponse>
      listLabelsSettings() {
    return ((LabelServiceStubSettings) getStubSettings()).listLabelsSettings();
  }

  /** Returns the object with the settings used for calls to createLabel. */
  public UnaryCallSettings<CreateLabelRequest, Label> createLabelSettings() {
    return ((LabelServiceStubSettings) getStubSettings()).createLabelSettings();
  }

  /** Returns the object with the settings used for calls to batchCreateLabels. */
  public UnaryCallSettings<BatchCreateLabelsRequest, BatchCreateLabelsResponse>
      batchCreateLabelsSettings() {
    return ((LabelServiceStubSettings) getStubSettings()).batchCreateLabelsSettings();
  }

  /** Returns the object with the settings used for calls to updateLabel. */
  public UnaryCallSettings<UpdateLabelRequest, Label> updateLabelSettings() {
    return ((LabelServiceStubSettings) getStubSettings()).updateLabelSettings();
  }

  /** Returns the object with the settings used for calls to batchUpdateLabels. */
  public UnaryCallSettings<BatchUpdateLabelsRequest, BatchUpdateLabelsResponse>
      batchUpdateLabelsSettings() {
    return ((LabelServiceStubSettings) getStubSettings()).batchUpdateLabelsSettings();
  }

  /** Returns the object with the settings used for calls to batchActivateLabels. */
  public UnaryCallSettings<BatchActivateLabelsRequest, BatchActivateLabelsResponse>
      batchActivateLabelsSettings() {
    return ((LabelServiceStubSettings) getStubSettings()).batchActivateLabelsSettings();
  }

  /** Returns the object with the settings used for calls to batchDeactivateLabels. */
  public UnaryCallSettings<BatchDeactivateLabelsRequest, BatchDeactivateLabelsResponse>
      batchDeactivateLabelsSettings() {
    return ((LabelServiceStubSettings) getStubSettings()).batchDeactivateLabelsSettings();
  }

  public static final LabelServiceSettings create(LabelServiceStubSettings stub)
      throws IOException {
    return new LabelServiceSettings.Builder(stub.toBuilder()).build();
  }

  /** Returns a builder for the default ExecutorProvider for this service. */
  public static InstantiatingExecutorProvider.Builder defaultExecutorProviderBuilder() {
    return LabelServiceStubSettings.defaultExecutorProviderBuilder();
  }

  /** Returns the default service endpoint. */
  public static String getDefaultEndpoint() {
    return LabelServiceStubSettings.getDefaultEndpoint();
  }

  /** Returns the default service scopes. */
  public static List<String> getDefaultServiceScopes() {
    return LabelServiceStubSettings.getDefaultServiceScopes();
  }

  /** Returns a builder for the default credentials for this service. */
  public static GoogleCredentialsProvider.Builder defaultCredentialsProviderBuilder() {
    return LabelServiceStubSettings.defaultCredentialsProviderBuilder();
  }

  /** Returns a builder for the default ChannelProvider for this service. */
  public static InstantiatingHttpJsonChannelProvider.Builder
      defaultHttpJsonTransportProviderBuilder() {
    return LabelServiceStubSettings.defaultHttpJsonTransportProviderBuilder();
  }

  public static TransportChannelProvider defaultTransportChannelProvider() {
    return LabelServiceStubSettings.defaultTransportChannelProvider();
  }

  public static ApiClientHeaderProvider.Builder defaultApiClientHeaderProviderBuilder() {
    return LabelServiceStubSettings.defaultApiClientHeaderProviderBuilder();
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

  protected LabelServiceSettings(Builder settingsBuilder) throws IOException {
    super(settingsBuilder);
  }

  /** Builder for LabelServiceSettings. */
  public static class Builder extends ClientSettings.Builder<LabelServiceSettings, Builder> {

    protected Builder() throws IOException {
      this(((ClientContext) null));
    }

    protected Builder(@Nullable ClientContext clientContext) {
      super(LabelServiceStubSettings.newBuilder(clientContext));
    }

    protected Builder(LabelServiceSettings settings) {
      super(settings.getStubSettings().toBuilder());
    }

    protected Builder(LabelServiceStubSettings.Builder stubSettings) {
      super(stubSettings);
    }

    private static Builder createDefault() {
      return new Builder(LabelServiceStubSettings.newBuilder());
    }

    public LabelServiceStubSettings.Builder getStubSettingsBuilder() {
      return ((LabelServiceStubSettings.Builder) getStubSettings());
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

    /** Returns the builder for the settings used for calls to getLabel. */
    public UnaryCallSettings.Builder<GetLabelRequest, Label> getLabelSettings() {
      return getStubSettingsBuilder().getLabelSettings();
    }

    /** Returns the builder for the settings used for calls to listLabels. */
    public PagedCallSettings.Builder<ListLabelsRequest, ListLabelsResponse, ListLabelsPagedResponse>
        listLabelsSettings() {
      return getStubSettingsBuilder().listLabelsSettings();
    }

    /** Returns the builder for the settings used for calls to createLabel. */
    public UnaryCallSettings.Builder<CreateLabelRequest, Label> createLabelSettings() {
      return getStubSettingsBuilder().createLabelSettings();
    }

    /** Returns the builder for the settings used for calls to batchCreateLabels. */
    public UnaryCallSettings.Builder<BatchCreateLabelsRequest, BatchCreateLabelsResponse>
        batchCreateLabelsSettings() {
      return getStubSettingsBuilder().batchCreateLabelsSettings();
    }

    /** Returns the builder for the settings used for calls to updateLabel. */
    public UnaryCallSettings.Builder<UpdateLabelRequest, Label> updateLabelSettings() {
      return getStubSettingsBuilder().updateLabelSettings();
    }

    /** Returns the builder for the settings used for calls to batchUpdateLabels. */
    public UnaryCallSettings.Builder<BatchUpdateLabelsRequest, BatchUpdateLabelsResponse>
        batchUpdateLabelsSettings() {
      return getStubSettingsBuilder().batchUpdateLabelsSettings();
    }

    /** Returns the builder for the settings used for calls to batchActivateLabels. */
    public UnaryCallSettings.Builder<BatchActivateLabelsRequest, BatchActivateLabelsResponse>
        batchActivateLabelsSettings() {
      return getStubSettingsBuilder().batchActivateLabelsSettings();
    }

    /** Returns the builder for the settings used for calls to batchDeactivateLabels. */
    public UnaryCallSettings.Builder<BatchDeactivateLabelsRequest, BatchDeactivateLabelsResponse>
        batchDeactivateLabelsSettings() {
      return getStubSettingsBuilder().batchDeactivateLabelsSettings();
    }

    @Override
    public LabelServiceSettings build() throws IOException {
      return new LabelServiceSettings(this);
    }
  }
}

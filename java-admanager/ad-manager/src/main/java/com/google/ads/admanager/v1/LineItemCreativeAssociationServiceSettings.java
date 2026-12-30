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

import static com.google.ads.admanager.v1.LineItemCreativeAssociationServiceClient.ListLineItemCreativeAssociationsPagedResponse;

import com.google.ads.admanager.v1.stub.LineItemCreativeAssociationServiceStubSettings;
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
import com.google.protobuf.Empty;
import java.io.IOException;
import java.util.List;
import javax.annotation.Generated;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

// AUTO-GENERATED DOCUMENTATION AND CLASS.
/**
 * Settings class to configure an instance of {@link LineItemCreativeAssociationServiceClient}.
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
 * of getLineItemCreativeAssociation:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * LineItemCreativeAssociationServiceSettings.Builder
 *     lineItemCreativeAssociationServiceSettingsBuilder =
 *         LineItemCreativeAssociationServiceSettings.newBuilder();
 * lineItemCreativeAssociationServiceSettingsBuilder
 *     .getLineItemCreativeAssociationSettings()
 *     .setRetrySettings(
 *         lineItemCreativeAssociationServiceSettingsBuilder
 *             .getLineItemCreativeAssociationSettings()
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
 * LineItemCreativeAssociationServiceSettings lineItemCreativeAssociationServiceSettings =
 *     lineItemCreativeAssociationServiceSettingsBuilder.build();
 * }</pre>
 *
 * <p>Please refer to the <a href="https://docs.cloud.google.com/java/docs/client-retries">Client
 * Side Retry Guide</a> for additional support in setting retries.
 */
@NullMarked
@Generated("by gapic-generator-java")
public class LineItemCreativeAssociationServiceSettings
    extends ClientSettings<LineItemCreativeAssociationServiceSettings> {

  /** Returns the object with the settings used for calls to getLineItemCreativeAssociation. */
  public UnaryCallSettings<GetLineItemCreativeAssociationRequest, LineItemCreativeAssociation>
      getLineItemCreativeAssociationSettings() {
    return ((LineItemCreativeAssociationServiceStubSettings) getStubSettings())
        .getLineItemCreativeAssociationSettings();
  }

  /** Returns the object with the settings used for calls to listLineItemCreativeAssociations. */
  public PagedCallSettings<
          ListLineItemCreativeAssociationsRequest,
          ListLineItemCreativeAssociationsResponse,
          ListLineItemCreativeAssociationsPagedResponse>
      listLineItemCreativeAssociationsSettings() {
    return ((LineItemCreativeAssociationServiceStubSettings) getStubSettings())
        .listLineItemCreativeAssociationsSettings();
  }

  /** Returns the object with the settings used for calls to createLineItemCreativeAssociation. */
  public UnaryCallSettings<CreateLineItemCreativeAssociationRequest, LineItemCreativeAssociation>
      createLineItemCreativeAssociationSettings() {
    return ((LineItemCreativeAssociationServiceStubSettings) getStubSettings())
        .createLineItemCreativeAssociationSettings();
  }

  /**
   * Returns the object with the settings used for calls to batchCreateLineItemCreativeAssociations.
   */
  public UnaryCallSettings<
          BatchCreateLineItemCreativeAssociationsRequest,
          BatchCreateLineItemCreativeAssociationsResponse>
      batchCreateLineItemCreativeAssociationsSettings() {
    return ((LineItemCreativeAssociationServiceStubSettings) getStubSettings())
        .batchCreateLineItemCreativeAssociationsSettings();
  }

  /** Returns the object with the settings used for calls to updateLineItemCreativeAssociation. */
  public UnaryCallSettings<UpdateLineItemCreativeAssociationRequest, LineItemCreativeAssociation>
      updateLineItemCreativeAssociationSettings() {
    return ((LineItemCreativeAssociationServiceStubSettings) getStubSettings())
        .updateLineItemCreativeAssociationSettings();
  }

  /**
   * Returns the object with the settings used for calls to batchUpdateLineItemCreativeAssociations.
   */
  public UnaryCallSettings<
          BatchUpdateLineItemCreativeAssociationsRequest,
          BatchUpdateLineItemCreativeAssociationsResponse>
      batchUpdateLineItemCreativeAssociationsSettings() {
    return ((LineItemCreativeAssociationServiceStubSettings) getStubSettings())
        .batchUpdateLineItemCreativeAssociationsSettings();
  }

  /**
   * Returns the object with the settings used for calls to
   * batchActivateLineItemCreativeAssociations.
   */
  public UnaryCallSettings<
          BatchActivateLineItemCreativeAssociationsRequest,
          BatchActivateLineItemCreativeAssociationsResponse>
      batchActivateLineItemCreativeAssociationsSettings() {
    return ((LineItemCreativeAssociationServiceStubSettings) getStubSettings())
        .batchActivateLineItemCreativeAssociationsSettings();
  }

  /**
   * Returns the object with the settings used for calls to
   * batchDeactivateLineItemCreativeAssociations.
   */
  public UnaryCallSettings<
          BatchDeactivateLineItemCreativeAssociationsRequest,
          BatchDeactivateLineItemCreativeAssociationsResponse>
      batchDeactivateLineItemCreativeAssociationsSettings() {
    return ((LineItemCreativeAssociationServiceStubSettings) getStubSettings())
        .batchDeactivateLineItemCreativeAssociationsSettings();
  }

  /**
   * Returns the object with the settings used for calls to batchDeleteLineItemCreativeAssociations.
   */
  public UnaryCallSettings<BatchDeleteLineItemCreativeAssociationsRequest, Empty>
      batchDeleteLineItemCreativeAssociationsSettings() {
    return ((LineItemCreativeAssociationServiceStubSettings) getStubSettings())
        .batchDeleteLineItemCreativeAssociationsSettings();
  }

  /** Returns the object with the settings used for calls to previewLineItemCreativeAssociation. */
  public UnaryCallSettings<
          PreviewLineItemCreativeAssociationRequest, PreviewLineItemCreativeAssociationResponse>
      previewLineItemCreativeAssociationSettings() {
    return ((LineItemCreativeAssociationServiceStubSettings) getStubSettings())
        .previewLineItemCreativeAssociationSettings();
  }

  public static final LineItemCreativeAssociationServiceSettings create(
      LineItemCreativeAssociationServiceStubSettings stub) throws IOException {
    return new LineItemCreativeAssociationServiceSettings.Builder(stub.toBuilder()).build();
  }

  /** Returns a builder for the default ExecutorProvider for this service. */
  public static InstantiatingExecutorProvider.Builder defaultExecutorProviderBuilder() {
    return LineItemCreativeAssociationServiceStubSettings.defaultExecutorProviderBuilder();
  }

  /** Returns the default service endpoint. */
  public static String getDefaultEndpoint() {
    return LineItemCreativeAssociationServiceStubSettings.getDefaultEndpoint();
  }

  /** Returns the default service scopes. */
  public static List<String> getDefaultServiceScopes() {
    return LineItemCreativeAssociationServiceStubSettings.getDefaultServiceScopes();
  }

  /** Returns a builder for the default credentials for this service. */
  public static GoogleCredentialsProvider.Builder defaultCredentialsProviderBuilder() {
    return LineItemCreativeAssociationServiceStubSettings.defaultCredentialsProviderBuilder();
  }

  /** Returns a builder for the default ChannelProvider for this service. */
  public static InstantiatingHttpJsonChannelProvider.Builder
      defaultHttpJsonTransportProviderBuilder() {
    return LineItemCreativeAssociationServiceStubSettings.defaultHttpJsonTransportProviderBuilder();
  }

  public static TransportChannelProvider defaultTransportChannelProvider() {
    return LineItemCreativeAssociationServiceStubSettings.defaultTransportChannelProvider();
  }

  public static ApiClientHeaderProvider.Builder defaultApiClientHeaderProviderBuilder() {
    return LineItemCreativeAssociationServiceStubSettings.defaultApiClientHeaderProviderBuilder();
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

  protected LineItemCreativeAssociationServiceSettings(Builder settingsBuilder) throws IOException {
    super(settingsBuilder);
  }

  /** Builder for LineItemCreativeAssociationServiceSettings. */
  public static class Builder
      extends ClientSettings.Builder<LineItemCreativeAssociationServiceSettings, Builder> {

    protected Builder() throws IOException {
      this(((ClientContext) null));
    }

    protected Builder(@Nullable ClientContext clientContext) {
      super(LineItemCreativeAssociationServiceStubSettings.newBuilder(clientContext));
    }

    protected Builder(LineItemCreativeAssociationServiceSettings settings) {
      super(settings.getStubSettings().toBuilder());
    }

    protected Builder(LineItemCreativeAssociationServiceStubSettings.Builder stubSettings) {
      super(stubSettings);
    }

    private static Builder createDefault() {
      return new Builder(LineItemCreativeAssociationServiceStubSettings.newBuilder());
    }

    public LineItemCreativeAssociationServiceStubSettings.Builder getStubSettingsBuilder() {
      return ((LineItemCreativeAssociationServiceStubSettings.Builder) getStubSettings());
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

    /** Returns the builder for the settings used for calls to getLineItemCreativeAssociation. */
    public UnaryCallSettings.Builder<
            GetLineItemCreativeAssociationRequest, LineItemCreativeAssociation>
        getLineItemCreativeAssociationSettings() {
      return getStubSettingsBuilder().getLineItemCreativeAssociationSettings();
    }

    /** Returns the builder for the settings used for calls to listLineItemCreativeAssociations. */
    public PagedCallSettings.Builder<
            ListLineItemCreativeAssociationsRequest,
            ListLineItemCreativeAssociationsResponse,
            ListLineItemCreativeAssociationsPagedResponse>
        listLineItemCreativeAssociationsSettings() {
      return getStubSettingsBuilder().listLineItemCreativeAssociationsSettings();
    }

    /** Returns the builder for the settings used for calls to createLineItemCreativeAssociation. */
    public UnaryCallSettings.Builder<
            CreateLineItemCreativeAssociationRequest, LineItemCreativeAssociation>
        createLineItemCreativeAssociationSettings() {
      return getStubSettingsBuilder().createLineItemCreativeAssociationSettings();
    }

    /**
     * Returns the builder for the settings used for calls to
     * batchCreateLineItemCreativeAssociations.
     */
    public UnaryCallSettings.Builder<
            BatchCreateLineItemCreativeAssociationsRequest,
            BatchCreateLineItemCreativeAssociationsResponse>
        batchCreateLineItemCreativeAssociationsSettings() {
      return getStubSettingsBuilder().batchCreateLineItemCreativeAssociationsSettings();
    }

    /** Returns the builder for the settings used for calls to updateLineItemCreativeAssociation. */
    public UnaryCallSettings.Builder<
            UpdateLineItemCreativeAssociationRequest, LineItemCreativeAssociation>
        updateLineItemCreativeAssociationSettings() {
      return getStubSettingsBuilder().updateLineItemCreativeAssociationSettings();
    }

    /**
     * Returns the builder for the settings used for calls to
     * batchUpdateLineItemCreativeAssociations.
     */
    public UnaryCallSettings.Builder<
            BatchUpdateLineItemCreativeAssociationsRequest,
            BatchUpdateLineItemCreativeAssociationsResponse>
        batchUpdateLineItemCreativeAssociationsSettings() {
      return getStubSettingsBuilder().batchUpdateLineItemCreativeAssociationsSettings();
    }

    /**
     * Returns the builder for the settings used for calls to
     * batchActivateLineItemCreativeAssociations.
     */
    public UnaryCallSettings.Builder<
            BatchActivateLineItemCreativeAssociationsRequest,
            BatchActivateLineItemCreativeAssociationsResponse>
        batchActivateLineItemCreativeAssociationsSettings() {
      return getStubSettingsBuilder().batchActivateLineItemCreativeAssociationsSettings();
    }

    /**
     * Returns the builder for the settings used for calls to
     * batchDeactivateLineItemCreativeAssociations.
     */
    public UnaryCallSettings.Builder<
            BatchDeactivateLineItemCreativeAssociationsRequest,
            BatchDeactivateLineItemCreativeAssociationsResponse>
        batchDeactivateLineItemCreativeAssociationsSettings() {
      return getStubSettingsBuilder().batchDeactivateLineItemCreativeAssociationsSettings();
    }

    /**
     * Returns the builder for the settings used for calls to
     * batchDeleteLineItemCreativeAssociations.
     */
    public UnaryCallSettings.Builder<BatchDeleteLineItemCreativeAssociationsRequest, Empty>
        batchDeleteLineItemCreativeAssociationsSettings() {
      return getStubSettingsBuilder().batchDeleteLineItemCreativeAssociationsSettings();
    }

    /**
     * Returns the builder for the settings used for calls to previewLineItemCreativeAssociation.
     */
    public UnaryCallSettings.Builder<
            PreviewLineItemCreativeAssociationRequest, PreviewLineItemCreativeAssociationResponse>
        previewLineItemCreativeAssociationSettings() {
      return getStubSettingsBuilder().previewLineItemCreativeAssociationSettings();
    }

    @Override
    public LineItemCreativeAssociationServiceSettings build() throws IOException {
      return new LineItemCreativeAssociationServiceSettings(this);
    }
  }
}

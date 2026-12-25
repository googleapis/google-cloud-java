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

import static com.google.ads.admanager.v1.AudienceSegmentServiceClient.ListAudienceSegmentsPagedResponse;

import com.google.ads.admanager.v1.stub.AudienceSegmentServiceStubSettings;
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
 * Settings class to configure an instance of {@link AudienceSegmentServiceClient}.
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
 * of getAudienceSegment:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * AudienceSegmentServiceSettings.Builder audienceSegmentServiceSettingsBuilder =
 *     AudienceSegmentServiceSettings.newBuilder();
 * audienceSegmentServiceSettingsBuilder
 *     .getAudienceSegmentSettings()
 *     .setRetrySettings(
 *         audienceSegmentServiceSettingsBuilder
 *             .getAudienceSegmentSettings()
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
 * AudienceSegmentServiceSettings audienceSegmentServiceSettings =
 *     audienceSegmentServiceSettingsBuilder.build();
 * }</pre>
 *
 * <p>Please refer to the <a href="https://docs.cloud.google.com/java/docs/client-retries">Client
 * Side Retry Guide</a> for additional support in setting retries.
 */
@NullMarked
@Generated("by gapic-generator-java")
public class AudienceSegmentServiceSettings extends ClientSettings<AudienceSegmentServiceSettings> {

  /** Returns the object with the settings used for calls to getAudienceSegment. */
  public UnaryCallSettings<GetAudienceSegmentRequest, AudienceSegment>
      getAudienceSegmentSettings() {
    return ((AudienceSegmentServiceStubSettings) getStubSettings()).getAudienceSegmentSettings();
  }

  /** Returns the object with the settings used for calls to listAudienceSegments. */
  public PagedCallSettings<
          ListAudienceSegmentsRequest,
          ListAudienceSegmentsResponse,
          ListAudienceSegmentsPagedResponse>
      listAudienceSegmentsSettings() {
    return ((AudienceSegmentServiceStubSettings) getStubSettings()).listAudienceSegmentsSettings();
  }

  /** Returns the object with the settings used for calls to createAudienceSegment. */
  public UnaryCallSettings<CreateAudienceSegmentRequest, AudienceSegment>
      createAudienceSegmentSettings() {
    return ((AudienceSegmentServiceStubSettings) getStubSettings()).createAudienceSegmentSettings();
  }

  /** Returns the object with the settings used for calls to batchCreateAudienceSegments. */
  public UnaryCallSettings<BatchCreateAudienceSegmentsRequest, BatchCreateAudienceSegmentsResponse>
      batchCreateAudienceSegmentsSettings() {
    return ((AudienceSegmentServiceStubSettings) getStubSettings())
        .batchCreateAudienceSegmentsSettings();
  }

  /** Returns the object with the settings used for calls to updateAudienceSegment. */
  public UnaryCallSettings<UpdateAudienceSegmentRequest, AudienceSegment>
      updateAudienceSegmentSettings() {
    return ((AudienceSegmentServiceStubSettings) getStubSettings()).updateAudienceSegmentSettings();
  }

  /** Returns the object with the settings used for calls to batchUpdateAudienceSegments. */
  public UnaryCallSettings<BatchUpdateAudienceSegmentsRequest, BatchUpdateAudienceSegmentsResponse>
      batchUpdateAudienceSegmentsSettings() {
    return ((AudienceSegmentServiceStubSettings) getStubSettings())
        .batchUpdateAudienceSegmentsSettings();
  }

  /** Returns the object with the settings used for calls to batchActivateAudienceSegments. */
  public UnaryCallSettings<
          BatchActivateAudienceSegmentsRequest, BatchActivateAudienceSegmentsResponse>
      batchActivateAudienceSegmentsSettings() {
    return ((AudienceSegmentServiceStubSettings) getStubSettings())
        .batchActivateAudienceSegmentsSettings();
  }

  /** Returns the object with the settings used for calls to batchDeactivateAudienceSegments. */
  public UnaryCallSettings<
          BatchDeactivateAudienceSegmentsRequest, BatchDeactivateAudienceSegmentsResponse>
      batchDeactivateAudienceSegmentsSettings() {
    return ((AudienceSegmentServiceStubSettings) getStubSettings())
        .batchDeactivateAudienceSegmentsSettings();
  }

  /** Returns the object with the settings used for calls to batchApproveAudienceSegments. */
  public UnaryCallSettings<
          BatchApproveAudienceSegmentsRequest, BatchApproveAudienceSegmentsResponse>
      batchApproveAudienceSegmentsSettings() {
    return ((AudienceSegmentServiceStubSettings) getStubSettings())
        .batchApproveAudienceSegmentsSettings();
  }

  /** Returns the object with the settings used for calls to batchRejectAudienceSegments. */
  public UnaryCallSettings<BatchRejectAudienceSegmentsRequest, BatchRejectAudienceSegmentsResponse>
      batchRejectAudienceSegmentsSettings() {
    return ((AudienceSegmentServiceStubSettings) getStubSettings())
        .batchRejectAudienceSegmentsSettings();
  }

  /** Returns the object with the settings used for calls to batchPopulateAudienceSegments. */
  public UnaryCallSettings<
          BatchPopulateAudienceSegmentsRequest, BatchPopulateAudienceSegmentsResponse>
      batchPopulateAudienceSegmentsSettings() {
    return ((AudienceSegmentServiceStubSettings) getStubSettings())
        .batchPopulateAudienceSegmentsSettings();
  }

  public static final AudienceSegmentServiceSettings create(AudienceSegmentServiceStubSettings stub)
      throws IOException {
    return new AudienceSegmentServiceSettings.Builder(stub.toBuilder()).build();
  }

  /** Returns a builder for the default ExecutorProvider for this service. */
  public static InstantiatingExecutorProvider.Builder defaultExecutorProviderBuilder() {
    return AudienceSegmentServiceStubSettings.defaultExecutorProviderBuilder();
  }

  /** Returns the default service endpoint. */
  public static String getDefaultEndpoint() {
    return AudienceSegmentServiceStubSettings.getDefaultEndpoint();
  }

  /** Returns the default service scopes. */
  public static List<String> getDefaultServiceScopes() {
    return AudienceSegmentServiceStubSettings.getDefaultServiceScopes();
  }

  /** Returns a builder for the default credentials for this service. */
  public static GoogleCredentialsProvider.Builder defaultCredentialsProviderBuilder() {
    return AudienceSegmentServiceStubSettings.defaultCredentialsProviderBuilder();
  }

  /** Returns a builder for the default ChannelProvider for this service. */
  public static InstantiatingHttpJsonChannelProvider.Builder
      defaultHttpJsonTransportProviderBuilder() {
    return AudienceSegmentServiceStubSettings.defaultHttpJsonTransportProviderBuilder();
  }

  public static TransportChannelProvider defaultTransportChannelProvider() {
    return AudienceSegmentServiceStubSettings.defaultTransportChannelProvider();
  }

  public static ApiClientHeaderProvider.Builder defaultApiClientHeaderProviderBuilder() {
    return AudienceSegmentServiceStubSettings.defaultApiClientHeaderProviderBuilder();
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

  protected AudienceSegmentServiceSettings(Builder settingsBuilder) throws IOException {
    super(settingsBuilder);
  }

  /** Builder for AudienceSegmentServiceSettings. */
  public static class Builder
      extends ClientSettings.Builder<AudienceSegmentServiceSettings, Builder> {

    protected Builder() throws IOException {
      this(((ClientContext) null));
    }

    protected Builder(@Nullable ClientContext clientContext) {
      super(AudienceSegmentServiceStubSettings.newBuilder(clientContext));
    }

    protected Builder(AudienceSegmentServiceSettings settings) {
      super(settings.getStubSettings().toBuilder());
    }

    protected Builder(AudienceSegmentServiceStubSettings.Builder stubSettings) {
      super(stubSettings);
    }

    private static Builder createDefault() {
      return new Builder(AudienceSegmentServiceStubSettings.newBuilder());
    }

    public AudienceSegmentServiceStubSettings.Builder getStubSettingsBuilder() {
      return ((AudienceSegmentServiceStubSettings.Builder) getStubSettings());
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

    /** Returns the builder for the settings used for calls to getAudienceSegment. */
    public UnaryCallSettings.Builder<GetAudienceSegmentRequest, AudienceSegment>
        getAudienceSegmentSettings() {
      return getStubSettingsBuilder().getAudienceSegmentSettings();
    }

    /** Returns the builder for the settings used for calls to listAudienceSegments. */
    public PagedCallSettings.Builder<
            ListAudienceSegmentsRequest,
            ListAudienceSegmentsResponse,
            ListAudienceSegmentsPagedResponse>
        listAudienceSegmentsSettings() {
      return getStubSettingsBuilder().listAudienceSegmentsSettings();
    }

    /** Returns the builder for the settings used for calls to createAudienceSegment. */
    public UnaryCallSettings.Builder<CreateAudienceSegmentRequest, AudienceSegment>
        createAudienceSegmentSettings() {
      return getStubSettingsBuilder().createAudienceSegmentSettings();
    }

    /** Returns the builder for the settings used for calls to batchCreateAudienceSegments. */
    public UnaryCallSettings.Builder<
            BatchCreateAudienceSegmentsRequest, BatchCreateAudienceSegmentsResponse>
        batchCreateAudienceSegmentsSettings() {
      return getStubSettingsBuilder().batchCreateAudienceSegmentsSettings();
    }

    /** Returns the builder for the settings used for calls to updateAudienceSegment. */
    public UnaryCallSettings.Builder<UpdateAudienceSegmentRequest, AudienceSegment>
        updateAudienceSegmentSettings() {
      return getStubSettingsBuilder().updateAudienceSegmentSettings();
    }

    /** Returns the builder for the settings used for calls to batchUpdateAudienceSegments. */
    public UnaryCallSettings.Builder<
            BatchUpdateAudienceSegmentsRequest, BatchUpdateAudienceSegmentsResponse>
        batchUpdateAudienceSegmentsSettings() {
      return getStubSettingsBuilder().batchUpdateAudienceSegmentsSettings();
    }

    /** Returns the builder for the settings used for calls to batchActivateAudienceSegments. */
    public UnaryCallSettings.Builder<
            BatchActivateAudienceSegmentsRequest, BatchActivateAudienceSegmentsResponse>
        batchActivateAudienceSegmentsSettings() {
      return getStubSettingsBuilder().batchActivateAudienceSegmentsSettings();
    }

    /** Returns the builder for the settings used for calls to batchDeactivateAudienceSegments. */
    public UnaryCallSettings.Builder<
            BatchDeactivateAudienceSegmentsRequest, BatchDeactivateAudienceSegmentsResponse>
        batchDeactivateAudienceSegmentsSettings() {
      return getStubSettingsBuilder().batchDeactivateAudienceSegmentsSettings();
    }

    /** Returns the builder for the settings used for calls to batchApproveAudienceSegments. */
    public UnaryCallSettings.Builder<
            BatchApproveAudienceSegmentsRequest, BatchApproveAudienceSegmentsResponse>
        batchApproveAudienceSegmentsSettings() {
      return getStubSettingsBuilder().batchApproveAudienceSegmentsSettings();
    }

    /** Returns the builder for the settings used for calls to batchRejectAudienceSegments. */
    public UnaryCallSettings.Builder<
            BatchRejectAudienceSegmentsRequest, BatchRejectAudienceSegmentsResponse>
        batchRejectAudienceSegmentsSettings() {
      return getStubSettingsBuilder().batchRejectAudienceSegmentsSettings();
    }

    /** Returns the builder for the settings used for calls to batchPopulateAudienceSegments. */
    public UnaryCallSettings.Builder<
            BatchPopulateAudienceSegmentsRequest, BatchPopulateAudienceSegmentsResponse>
        batchPopulateAudienceSegmentsSettings() {
      return getStubSettingsBuilder().batchPopulateAudienceSegmentsSettings();
    }

    @Override
    public AudienceSegmentServiceSettings build() throws IOException {
      return new AudienceSegmentServiceSettings(this);
    }
  }
}

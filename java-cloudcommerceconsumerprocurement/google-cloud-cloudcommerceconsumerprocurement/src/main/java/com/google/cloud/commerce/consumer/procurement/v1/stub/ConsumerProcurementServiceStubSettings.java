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

package com.google.cloud.commerce.consumer.procurement.v1.stub;

import static com.google.cloud.commerce.consumer.procurement.v1.ConsumerProcurementServiceClient.ListOrdersPagedResponse;

import com.google.api.core.ApiFunction;
import com.google.api.core.ApiFuture;
import com.google.api.core.BetaApi;
import com.google.api.core.ObsoleteApi;
import com.google.api.gax.core.GaxProperties;
import com.google.api.gax.core.GoogleCredentialsProvider;
import com.google.api.gax.core.InstantiatingExecutorProvider;
import com.google.api.gax.grpc.GaxGrpcProperties;
import com.google.api.gax.grpc.GrpcTransportChannel;
import com.google.api.gax.grpc.InstantiatingGrpcChannelProvider;
import com.google.api.gax.grpc.ProtoOperationTransformers;
import com.google.api.gax.httpjson.GaxHttpJsonProperties;
import com.google.api.gax.httpjson.HttpJsonTransportChannel;
import com.google.api.gax.httpjson.InstantiatingHttpJsonChannelProvider;
import com.google.api.gax.longrunning.OperationSnapshot;
import com.google.api.gax.longrunning.OperationTimedPollAlgorithm;
import com.google.api.gax.retrying.RetrySettings;
import com.google.api.gax.rpc.ApiCallContext;
import com.google.api.gax.rpc.ApiClientHeaderProvider;
import com.google.api.gax.rpc.ClientContext;
import com.google.api.gax.rpc.LibraryMetadata;
import com.google.api.gax.rpc.OperationCallSettings;
import com.google.api.gax.rpc.PageContext;
import com.google.api.gax.rpc.PagedCallSettings;
import com.google.api.gax.rpc.PagedListDescriptor;
import com.google.api.gax.rpc.PagedListResponseFactory;
import com.google.api.gax.rpc.StatusCode;
import com.google.api.gax.rpc.StubSettings;
import com.google.api.gax.rpc.TransportChannelProvider;
import com.google.api.gax.rpc.UnaryCallSettings;
import com.google.api.gax.rpc.UnaryCallable;
import com.google.cloud.commerce.consumer.procurement.v1.CancelOrderMetadata;
import com.google.cloud.commerce.consumer.procurement.v1.CancelOrderRequest;
import com.google.cloud.commerce.consumer.procurement.v1.GetOrderRequest;
import com.google.cloud.commerce.consumer.procurement.v1.ListOrdersRequest;
import com.google.cloud.commerce.consumer.procurement.v1.ListOrdersResponse;
import com.google.cloud.commerce.consumer.procurement.v1.ModifyOrderMetadata;
import com.google.cloud.commerce.consumer.procurement.v1.ModifyOrderRequest;
import com.google.cloud.commerce.consumer.procurement.v1.Order;
import com.google.cloud.commerce.consumer.procurement.v1.PlaceOrderMetadata;
import com.google.cloud.commerce.consumer.procurement.v1.PlaceOrderRequest;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Lists;
import com.google.longrunning.Operation;
import java.io.IOException;
import java.time.Duration;
import java.util.List;
import javax.annotation.Generated;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

// AUTO-GENERATED DOCUMENTATION AND CLASS.
/**
 * Settings class to configure an instance of {@link ConsumerProcurementServiceStub}.
 *
 * <p>The default instance has everything set to sensible defaults:
 *
 * <ul>
 *   <li>The default service address (cloudcommerceconsumerprocurement.googleapis.com) and default
 *       port (443) are used.
 *   <li>Credentials are acquired automatically through Application Default Credentials.
 *   <li>Retries are configured for idempotent methods but not for non-idempotent methods.
 * </ul>
 *
 * <p>The builder of this class is recursive, so contained classes are themselves builders. When
 * build() is called, the tree of builders is called to create the complete settings object.
 *
 * <p>For example, to set the <a
 * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.retrying.RetrySettings">RetrySettings</a>
 * of getOrder:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * ConsumerProcurementServiceStubSettings.Builder consumerProcurementServiceSettingsBuilder =
 *     ConsumerProcurementServiceStubSettings.newBuilder();
 * consumerProcurementServiceSettingsBuilder
 *     .getOrderSettings()
 *     .setRetrySettings(
 *         consumerProcurementServiceSettingsBuilder
 *             .getOrderSettings()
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
 * ConsumerProcurementServiceStubSettings consumerProcurementServiceSettings =
 *     consumerProcurementServiceSettingsBuilder.build();
 * }</pre>
 *
 * <p>Please refer to the <a href="https://docs.cloud.google.com/java/docs/client-retries">Client
 * Side Retry Guide</a> for additional support in setting retries.
 *
 * <p>To configure the <a
 * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.retrying.RetrySettings">RetrySettings</a>
 * of a Long Running Operation method, create an <a
 * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationTimedPollAlgorithm">OperationTimedPollAlgorithm</a>
 * object and update the RPC's polling algorithm. For example, to configure the RetrySettings for
 * placeOrder:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * ConsumerProcurementServiceStubSettings.Builder consumerProcurementServiceSettingsBuilder =
 *     ConsumerProcurementServiceStubSettings.newBuilder();
 * TimedRetryAlgorithm timedRetryAlgorithm =
 *     OperationalTimedPollAlgorithm.create(
 *         RetrySettings.newBuilder()
 *             .setInitialRetryDelayDuration(Duration.ofMillis(500))
 *             .setRetryDelayMultiplier(1.5)
 *             .setMaxRetryDelayDuration(Duration.ofMillis(5000))
 *             .setTotalTimeoutDuration(Duration.ofHours(24))
 *             .build());
 * consumerProcurementServiceSettingsBuilder
 *     .createClusterOperationSettings()
 *     .setPollingAlgorithm(timedRetryAlgorithm)
 *     .build();
 * }</pre>
 */
@NullMarked
@Generated("by gapic-generator-java")
@SuppressWarnings("CanonicalDuration")
public class ConsumerProcurementServiceStubSettings
    extends StubSettings<ConsumerProcurementServiceStubSettings> {
  /** The default scopes of the service. */
  private static final ImmutableList<String> DEFAULT_SERVICE_SCOPES =
      ImmutableList.<String>builder().add("https://www.googleapis.com/auth/cloud-platform").build();

  private final UnaryCallSettings<PlaceOrderRequest, Operation> placeOrderSettings;
  private final OperationCallSettings<PlaceOrderRequest, Order, PlaceOrderMetadata>
      placeOrderOperationSettings;
  private final UnaryCallSettings<GetOrderRequest, Order> getOrderSettings;
  private final PagedCallSettings<ListOrdersRequest, ListOrdersResponse, ListOrdersPagedResponse>
      listOrdersSettings;
  private final UnaryCallSettings<ModifyOrderRequest, Operation> modifyOrderSettings;
  private final OperationCallSettings<ModifyOrderRequest, Order, ModifyOrderMetadata>
      modifyOrderOperationSettings;
  private final UnaryCallSettings<CancelOrderRequest, Operation> cancelOrderSettings;
  private final OperationCallSettings<CancelOrderRequest, Order, CancelOrderMetadata>
      cancelOrderOperationSettings;

  private static final PagedListDescriptor<ListOrdersRequest, ListOrdersResponse, Order>
      LIST_ORDERS_PAGE_STR_DESC =
          new PagedListDescriptor<ListOrdersRequest, ListOrdersResponse, Order>() {
            @Override
            public String emptyToken() {
              return "";
            }

            @Override
            public ListOrdersRequest injectToken(ListOrdersRequest payload, String token) {
              return ListOrdersRequest.newBuilder(payload).setPageToken(token).build();
            }

            @Override
            public ListOrdersRequest injectPageSize(ListOrdersRequest payload, int pageSize) {
              return ListOrdersRequest.newBuilder(payload).setPageSize(pageSize).build();
            }

            @Override
            public Integer extractPageSize(ListOrdersRequest payload) {
              return payload.getPageSize();
            }

            @Override
            public String extractNextToken(ListOrdersResponse payload) {
              return payload.getNextPageToken();
            }

            @Override
            public Iterable<Order> extractResources(ListOrdersResponse payload) {
              return payload.getOrdersList();
            }
          };

  private static final PagedListResponseFactory<
          ListOrdersRequest, ListOrdersResponse, ListOrdersPagedResponse>
      LIST_ORDERS_PAGE_STR_FACT =
          new PagedListResponseFactory<
              ListOrdersRequest, ListOrdersResponse, ListOrdersPagedResponse>() {
            @Override
            public ApiFuture<ListOrdersPagedResponse> getFuturePagedResponse(
                UnaryCallable<ListOrdersRequest, ListOrdersResponse> callable,
                ListOrdersRequest request,
                ApiCallContext context,
                ApiFuture<ListOrdersResponse> futureResponse) {
              PageContext<ListOrdersRequest, ListOrdersResponse, Order> pageContext =
                  PageContext.create(callable, LIST_ORDERS_PAGE_STR_DESC, request, context);
              return ListOrdersPagedResponse.createAsync(pageContext, futureResponse);
            }
          };

  /** Returns the object with the settings used for calls to placeOrder. */
  public UnaryCallSettings<PlaceOrderRequest, Operation> placeOrderSettings() {
    return placeOrderSettings;
  }

  /** Returns the object with the settings used for calls to placeOrder. */
  public OperationCallSettings<PlaceOrderRequest, Order, PlaceOrderMetadata>
      placeOrderOperationSettings() {
    return placeOrderOperationSettings;
  }

  /** Returns the object with the settings used for calls to getOrder. */
  public UnaryCallSettings<GetOrderRequest, Order> getOrderSettings() {
    return getOrderSettings;
  }

  /** Returns the object with the settings used for calls to listOrders. */
  public PagedCallSettings<ListOrdersRequest, ListOrdersResponse, ListOrdersPagedResponse>
      listOrdersSettings() {
    return listOrdersSettings;
  }

  /** Returns the object with the settings used for calls to modifyOrder. */
  public UnaryCallSettings<ModifyOrderRequest, Operation> modifyOrderSettings() {
    return modifyOrderSettings;
  }

  /** Returns the object with the settings used for calls to modifyOrder. */
  public OperationCallSettings<ModifyOrderRequest, Order, ModifyOrderMetadata>
      modifyOrderOperationSettings() {
    return modifyOrderOperationSettings;
  }

  /** Returns the object with the settings used for calls to cancelOrder. */
  public UnaryCallSettings<CancelOrderRequest, Operation> cancelOrderSettings() {
    return cancelOrderSettings;
  }

  /** Returns the object with the settings used for calls to cancelOrder. */
  public OperationCallSettings<CancelOrderRequest, Order, CancelOrderMetadata>
      cancelOrderOperationSettings() {
    return cancelOrderOperationSettings;
  }

  public ConsumerProcurementServiceStub createStub() throws IOException {
    if (getTransportChannelProvider()
        .getTransportName()
        .equals(GrpcTransportChannel.getGrpcTransportName())) {
      return GrpcConsumerProcurementServiceStub.create(this);
    }
    if (getTransportChannelProvider()
        .getTransportName()
        .equals(HttpJsonTransportChannel.getHttpJsonTransportName())) {
      return HttpJsonConsumerProcurementServiceStub.create(this);
    }
    throw new UnsupportedOperationException(
        String.format(
            "Transport not supported: %s", getTransportChannelProvider().getTransportName()));
  }

  /** Returns the default service name. */
  @Override
  public String getServiceName() {
    return "cloudcommerceconsumerprocurement";
  }

  /** Returns a builder for the default ExecutorProvider for this service. */
  public static InstantiatingExecutorProvider.Builder defaultExecutorProviderBuilder() {
    return InstantiatingExecutorProvider.newBuilder();
  }

  /** Returns the default service endpoint. */
  @ObsoleteApi("Use getEndpoint() instead")
  public static String getDefaultEndpoint() {
    return "cloudcommerceconsumerprocurement.googleapis.com:443";
  }

  /** Returns the default mTLS service endpoint. */
  public static String getDefaultMtlsEndpoint() {
    return "cloudcommerceconsumerprocurement.mtls.googleapis.com:443";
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

  /** Returns a builder for the default gRPC ChannelProvider for this service. */
  public static InstantiatingGrpcChannelProvider.Builder defaultGrpcTransportProviderBuilder() {
    return InstantiatingGrpcChannelProvider.newBuilder()
        .setMaxInboundMessageSize(Integer.MAX_VALUE);
  }

  /** Returns a builder for the default REST ChannelProvider for this service. */
  @BetaApi
  public static InstantiatingHttpJsonChannelProvider.Builder
      defaultHttpJsonTransportProviderBuilder() {
    return InstantiatingHttpJsonChannelProvider.newBuilder();
  }

  public static TransportChannelProvider defaultTransportChannelProvider() {
    return defaultGrpcTransportProviderBuilder().build();
  }

  public static ApiClientHeaderProvider.Builder defaultGrpcApiClientHeaderProviderBuilder() {
    return ApiClientHeaderProvider.newBuilder()
        .setGeneratedLibToken(
            "gapic", GaxProperties.getLibraryVersion(ConsumerProcurementServiceStubSettings.class))
        .setTransportToken(
            GaxGrpcProperties.getGrpcTokenName(), GaxGrpcProperties.getGrpcVersion());
  }

  public static ApiClientHeaderProvider.Builder defaultHttpJsonApiClientHeaderProviderBuilder() {
    return ApiClientHeaderProvider.newBuilder()
        .setGeneratedLibToken(
            "gapic", GaxProperties.getLibraryVersion(ConsumerProcurementServiceStubSettings.class))
        .setTransportToken(
            GaxHttpJsonProperties.getHttpJsonTokenName(),
            GaxHttpJsonProperties.getHttpJsonVersion());
  }

  public static ApiClientHeaderProvider.Builder defaultApiClientHeaderProviderBuilder() {
    return ConsumerProcurementServiceStubSettings.defaultGrpcApiClientHeaderProviderBuilder();
  }

  /** Returns a new gRPC builder for this class. */
  public static Builder newBuilder() {
    return Builder.createDefault();
  }

  /** Returns a new REST builder for this class. */
  public static Builder newHttpJsonBuilder() {
    return Builder.createHttpJsonDefault();
  }

  /** Returns a new builder for this class. */
  public static Builder newBuilder(@Nullable ClientContext clientContext) {
    return new Builder(clientContext);
  }

  /** Returns a builder containing all the values of this settings class. */
  public Builder toBuilder() {
    return new Builder(this);
  }

  protected ConsumerProcurementServiceStubSettings(Builder settingsBuilder) throws IOException {
    super(settingsBuilder);

    placeOrderSettings = settingsBuilder.placeOrderSettings().build();
    placeOrderOperationSettings = settingsBuilder.placeOrderOperationSettings().build();
    getOrderSettings = settingsBuilder.getOrderSettings().build();
    listOrdersSettings = settingsBuilder.listOrdersSettings().build();
    modifyOrderSettings = settingsBuilder.modifyOrderSettings().build();
    modifyOrderOperationSettings = settingsBuilder.modifyOrderOperationSettings().build();
    cancelOrderSettings = settingsBuilder.cancelOrderSettings().build();
    cancelOrderOperationSettings = settingsBuilder.cancelOrderOperationSettings().build();
  }

  @Override
  protected LibraryMetadata getLibraryMetadata() {
    return LibraryMetadata.newBuilder()
        .setArtifactName("com.google.cloud:google-cloud-cloudcommerceconsumerprocurement")
        .setRepository("googleapis/google-cloud-java")
        .setVersion(Version.VERSION)
        .build();
  }

  /** Builder for ConsumerProcurementServiceStubSettings. */
  public static class Builder
      extends StubSettings.Builder<ConsumerProcurementServiceStubSettings, Builder> {
    private final ImmutableList<UnaryCallSettings.Builder<?, ?>> unaryMethodSettingsBuilders;
    private final UnaryCallSettings.Builder<PlaceOrderRequest, Operation> placeOrderSettings;
    private final OperationCallSettings.Builder<PlaceOrderRequest, Order, PlaceOrderMetadata>
        placeOrderOperationSettings;
    private final UnaryCallSettings.Builder<GetOrderRequest, Order> getOrderSettings;
    private final PagedCallSettings.Builder<
            ListOrdersRequest, ListOrdersResponse, ListOrdersPagedResponse>
        listOrdersSettings;
    private final UnaryCallSettings.Builder<ModifyOrderRequest, Operation> modifyOrderSettings;
    private final OperationCallSettings.Builder<ModifyOrderRequest, Order, ModifyOrderMetadata>
        modifyOrderOperationSettings;
    private final UnaryCallSettings.Builder<CancelOrderRequest, Operation> cancelOrderSettings;
    private final OperationCallSettings.Builder<CancelOrderRequest, Order, CancelOrderMetadata>
        cancelOrderOperationSettings;
    private static final ImmutableMap<String, ImmutableSet<StatusCode.Code>>
        RETRYABLE_CODE_DEFINITIONS;

    static {
      ImmutableMap.Builder<String, ImmutableSet<StatusCode.Code>> definitions =
          ImmutableMap.builder();
      definitions.put(
          "no_retry_1_codes", ImmutableSet.copyOf(Lists.<StatusCode.Code>newArrayList()));
      definitions.put(
          "retry_policy_0_codes",
          ImmutableSet.copyOf(Lists.<StatusCode.Code>newArrayList(StatusCode.Code.UNAVAILABLE)));
      definitions.put("no_retry_codes", ImmutableSet.copyOf(Lists.<StatusCode.Code>newArrayList()));
      RETRYABLE_CODE_DEFINITIONS = definitions.build();
    }

    private static final ImmutableMap<String, RetrySettings> RETRY_PARAM_DEFINITIONS;

    static {
      ImmutableMap.Builder<String, RetrySettings> definitions = ImmutableMap.builder();
      RetrySettings settings = null;
      settings =
          RetrySettings.newBuilder()
              .setInitialRpcTimeoutDuration(Duration.ofMillis(60000L))
              .setRpcTimeoutMultiplier(1.0)
              .setMaxRpcTimeoutDuration(Duration.ofMillis(60000L))
              .setTotalTimeoutDuration(Duration.ofMillis(60000L))
              .build();
      definitions.put("no_retry_1_params", settings);
      settings =
          RetrySettings.newBuilder()
              .setInitialRetryDelayDuration(Duration.ofMillis(1000L))
              .setRetryDelayMultiplier(1.3)
              .setMaxRetryDelayDuration(Duration.ofMillis(60000L))
              .setInitialRpcTimeoutDuration(Duration.ofMillis(60000L))
              .setRpcTimeoutMultiplier(1.0)
              .setMaxRpcTimeoutDuration(Duration.ofMillis(60000L))
              .setTotalTimeoutDuration(Duration.ofMillis(60000L))
              .build();
      definitions.put("retry_policy_0_params", settings);
      settings = RetrySettings.newBuilder().setRpcTimeoutMultiplier(1.0).build();
      definitions.put("no_retry_params", settings);
      RETRY_PARAM_DEFINITIONS = definitions.build();
    }

    protected Builder() {
      this(((ClientContext) null));
    }

    protected Builder(@Nullable ClientContext clientContext) {
      super(clientContext);

      placeOrderSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      placeOrderOperationSettings = OperationCallSettings.newBuilder();
      getOrderSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      listOrdersSettings = PagedCallSettings.newBuilder(LIST_ORDERS_PAGE_STR_FACT);
      modifyOrderSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      modifyOrderOperationSettings = OperationCallSettings.newBuilder();
      cancelOrderSettings = UnaryCallSettings.newUnaryCallSettingsBuilder();
      cancelOrderOperationSettings = OperationCallSettings.newBuilder();

      unaryMethodSettingsBuilders =
          ImmutableList.<UnaryCallSettings.Builder<?, ?>>of(
              placeOrderSettings,
              getOrderSettings,
              listOrdersSettings,
              modifyOrderSettings,
              cancelOrderSettings);
      initDefaults(this);
    }

    protected Builder(ConsumerProcurementServiceStubSettings settings) {
      super(settings);

      placeOrderSettings = settings.placeOrderSettings.toBuilder();
      placeOrderOperationSettings = settings.placeOrderOperationSettings.toBuilder();
      getOrderSettings = settings.getOrderSettings.toBuilder();
      listOrdersSettings = settings.listOrdersSettings.toBuilder();
      modifyOrderSettings = settings.modifyOrderSettings.toBuilder();
      modifyOrderOperationSettings = settings.modifyOrderOperationSettings.toBuilder();
      cancelOrderSettings = settings.cancelOrderSettings.toBuilder();
      cancelOrderOperationSettings = settings.cancelOrderOperationSettings.toBuilder();

      unaryMethodSettingsBuilders =
          ImmutableList.<UnaryCallSettings.Builder<?, ?>>of(
              placeOrderSettings,
              getOrderSettings,
              listOrdersSettings,
              modifyOrderSettings,
              cancelOrderSettings);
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

    private static Builder createHttpJsonDefault() {
      Builder builder = new Builder(((ClientContext) null));

      builder.setTransportChannelProvider(defaultHttpJsonTransportProviderBuilder().build());
      builder.setCredentialsProvider(defaultCredentialsProviderBuilder().build());
      builder.setInternalHeaderProvider(defaultHttpJsonApiClientHeaderProviderBuilder().build());
      builder.setMtlsEndpoint(getDefaultMtlsEndpoint());
      builder.setSwitchToMtlsEndpointAllowed(true);

      return initDefaults(builder);
    }

    private static Builder initDefaults(Builder builder) {
      builder
          .placeOrderSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_1_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_1_params"));

      builder
          .getOrderSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_0_params"));

      builder
          .listOrdersSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("retry_policy_0_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("retry_policy_0_params"));

      builder
          .modifyOrderSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .cancelOrderSettings()
          .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
          .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"));

      builder
          .placeOrderOperationSettings()
          .setInitialCallSettings(
              UnaryCallSettings.<PlaceOrderRequest, OperationSnapshot>newUnaryCallSettingsBuilder()
                  .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_1_codes"))
                  .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_1_params"))
                  .build())
          .setResponseTransformer(
              ProtoOperationTransformers.ResponseTransformer.create(Order.class))
          .setMetadataTransformer(
              ProtoOperationTransformers.MetadataTransformer.create(PlaceOrderMetadata.class))
          .setPollingAlgorithm(
              OperationTimedPollAlgorithm.create(
                  RetrySettings.newBuilder()
                      .setInitialRetryDelayDuration(Duration.ofMillis(5000L))
                      .setRetryDelayMultiplier(1.5)
                      .setMaxRetryDelayDuration(Duration.ofMillis(45000L))
                      .setInitialRpcTimeoutDuration(Duration.ZERO)
                      .setRpcTimeoutMultiplier(1.0)
                      .setMaxRpcTimeoutDuration(Duration.ZERO)
                      .setTotalTimeoutDuration(Duration.ofMillis(300000L))
                      .build()));

      builder
          .modifyOrderOperationSettings()
          .setInitialCallSettings(
              UnaryCallSettings.<ModifyOrderRequest, OperationSnapshot>newUnaryCallSettingsBuilder()
                  .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
                  .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"))
                  .build())
          .setResponseTransformer(
              ProtoOperationTransformers.ResponseTransformer.create(Order.class))
          .setMetadataTransformer(
              ProtoOperationTransformers.MetadataTransformer.create(ModifyOrderMetadata.class))
          .setPollingAlgorithm(
              OperationTimedPollAlgorithm.create(
                  RetrySettings.newBuilder()
                      .setInitialRetryDelayDuration(Duration.ofMillis(5000L))
                      .setRetryDelayMultiplier(1.5)
                      .setMaxRetryDelayDuration(Duration.ofMillis(45000L))
                      .setInitialRpcTimeoutDuration(Duration.ZERO)
                      .setRpcTimeoutMultiplier(1.0)
                      .setMaxRpcTimeoutDuration(Duration.ZERO)
                      .setTotalTimeoutDuration(Duration.ofMillis(300000L))
                      .build()));

      builder
          .cancelOrderOperationSettings()
          .setInitialCallSettings(
              UnaryCallSettings.<CancelOrderRequest, OperationSnapshot>newUnaryCallSettingsBuilder()
                  .setRetryableCodes(RETRYABLE_CODE_DEFINITIONS.get("no_retry_codes"))
                  .setRetrySettings(RETRY_PARAM_DEFINITIONS.get("no_retry_params"))
                  .build())
          .setResponseTransformer(
              ProtoOperationTransformers.ResponseTransformer.create(Order.class))
          .setMetadataTransformer(
              ProtoOperationTransformers.MetadataTransformer.create(CancelOrderMetadata.class))
          .setPollingAlgorithm(
              OperationTimedPollAlgorithm.create(
                  RetrySettings.newBuilder()
                      .setInitialRetryDelayDuration(Duration.ofMillis(5000L))
                      .setRetryDelayMultiplier(1.5)
                      .setMaxRetryDelayDuration(Duration.ofMillis(45000L))
                      .setInitialRpcTimeoutDuration(Duration.ZERO)
                      .setRpcTimeoutMultiplier(1.0)
                      .setMaxRpcTimeoutDuration(Duration.ZERO)
                      .setTotalTimeoutDuration(Duration.ofMillis(300000L))
                      .build()));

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

    /** Returns the builder for the settings used for calls to placeOrder. */
    public UnaryCallSettings.Builder<PlaceOrderRequest, Operation> placeOrderSettings() {
      return placeOrderSettings;
    }

    /** Returns the builder for the settings used for calls to placeOrder. */
    public OperationCallSettings.Builder<PlaceOrderRequest, Order, PlaceOrderMetadata>
        placeOrderOperationSettings() {
      return placeOrderOperationSettings;
    }

    /** Returns the builder for the settings used for calls to getOrder. */
    public UnaryCallSettings.Builder<GetOrderRequest, Order> getOrderSettings() {
      return getOrderSettings;
    }

    /** Returns the builder for the settings used for calls to listOrders. */
    public PagedCallSettings.Builder<ListOrdersRequest, ListOrdersResponse, ListOrdersPagedResponse>
        listOrdersSettings() {
      return listOrdersSettings;
    }

    /** Returns the builder for the settings used for calls to modifyOrder. */
    public UnaryCallSettings.Builder<ModifyOrderRequest, Operation> modifyOrderSettings() {
      return modifyOrderSettings;
    }

    /** Returns the builder for the settings used for calls to modifyOrder. */
    public OperationCallSettings.Builder<ModifyOrderRequest, Order, ModifyOrderMetadata>
        modifyOrderOperationSettings() {
      return modifyOrderOperationSettings;
    }

    /** Returns the builder for the settings used for calls to cancelOrder. */
    public UnaryCallSettings.Builder<CancelOrderRequest, Operation> cancelOrderSettings() {
      return cancelOrderSettings;
    }

    /** Returns the builder for the settings used for calls to cancelOrder. */
    public OperationCallSettings.Builder<CancelOrderRequest, Order, CancelOrderMetadata>
        cancelOrderOperationSettings() {
      return cancelOrderOperationSettings;
    }

    @Override
    public ConsumerProcurementServiceStubSettings build() throws IOException {
      return new ConsumerProcurementServiceStubSettings(this);
    }
  }
}

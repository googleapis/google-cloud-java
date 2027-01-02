/*
 * Copyright 2026 Google LLC
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *       http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.google.cloud.storage;

import static com.google.common.truth.Truth.assertThat;
import static java.nio.charset.StandardCharsets.UTF_8;

import com.google.api.client.googleapis.json.GoogleJsonError;
import com.google.api.client.http.GenericUrl;
import com.google.api.client.http.HttpRequest;
import com.google.api.client.http.HttpRequestFactory;
import com.google.api.client.http.LowLevelHttpRequest;
import com.google.api.client.http.LowLevelHttpResponse;
import com.google.api.client.testing.http.MockHttpTransport;
import com.google.api.client.testing.http.MockLowLevelHttpRequest;
import com.google.api.client.testing.http.MockLowLevelHttpResponse;
import com.google.api.client.util.Data;
import com.google.api.gax.grpc.GrpcInterceptorProvider;
import com.google.api.gax.rpc.FixedHeaderProvider;
import com.google.api.services.storage.model.StorageObject;
import com.google.auth.Credentials;
import com.google.auth.oauth2.AccessToken;
import com.google.auth.oauth2.OAuth2Credentials;
import com.google.cloud.NoCredentials;
import com.google.cloud.Tuple;
import com.google.cloud.http.HttpTransportOptions;
import com.google.cloud.storage.Storage.BlobGetOption;
import com.google.cloud.storage.spi.v1.AuditingHttpTransport;
import com.google.cloud.storage.spi.v1.HttpStorageRpc;
import com.google.cloud.storage.spi.v1.RpcBatch;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.storage.v2.GetBucketRequest;
import com.google.storage.v2.GetObjectRequest;
import com.google.storage.v2.StorageClient;
import com.google.storage.v2.StorageGrpc;
import io.grpc.CallOptions;
import io.grpc.Channel;
import io.grpc.ClientCall;
import io.grpc.ClientInterceptor;
import io.grpc.Metadata;
import io.grpc.MethodDescriptor;
import io.grpc.Server;
import io.grpc.ServerCall;
import io.grpc.ServerCallHandler;
import io.grpc.ServerInterceptor;
import io.grpc.ServerInterceptors;
import io.grpc.netty.shaded.io.grpc.netty.NettyServerBuilder;
import io.grpc.stub.MetadataUtils;
import io.grpc.stub.StreamObserver;
import io.opentelemetry.api.OpenTelemetry;
import io.opentelemetry.api.baggage.Baggage;
import io.opentelemetry.api.common.Attributes;
import io.opentelemetry.api.logs.LoggerProvider;
import io.opentelemetry.api.metrics.MeterProvider;
import io.opentelemetry.api.trace.Span;
import io.opentelemetry.api.trace.SpanContext;
import io.opentelemetry.api.trace.TraceFlags;
import io.opentelemetry.api.trace.TraceState;
import io.opentelemetry.api.trace.TracerProvider;
import io.opentelemetry.api.trace.propagation.W3CTraceContextPropagator;
import io.opentelemetry.context.Context;
import io.opentelemetry.context.Scope;
import io.opentelemetry.context.propagation.ContextPropagators;
import io.opentelemetry.sdk.OpenTelemetrySdk;
import io.opentelemetry.sdk.metrics.SdkMeterProvider;
import io.opentelemetry.sdk.metrics.data.MetricData;
import io.opentelemetry.sdk.testing.exporter.InMemoryMetricReader;
import io.opentelemetry.sdk.testing.exporter.InMemorySpanExporter;
import io.opentelemetry.sdk.trace.SdkTracerProvider;
import io.opentelemetry.sdk.trace.data.SpanData;
import io.opentelemetry.sdk.trace.export.SimpleSpanProcessor;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.InetSocketAddress;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;
import org.junit.AfterClass;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;

public final class TraceContextPropagationTest {

  private static final String OBJECT_URL = "https://storage.googleapis.com/storage/v1/b/b/o/o";
  private static final String SIGNED_URL = "https://storage.googleapis.com/b/o?X-Goog-Signature=1";
  private static final String TRACE_ID = "4bf92f3577b34da6a3ce929d0e0e4736";
  private static final String SPAN_ID = "00f067aa0ba902b7";
  private static final String OTHER_SPAN_ID = "1111111111111111";
  private static final String TRACESTATE_VALUE = "rojo=00f067aa0ba902b7";
  private static final String CUSTOM_TRACESTATE = "vendor=1";
  private static final String EXPECTED_SAMPLED = "00-" + TRACE_ID + "-" + SPAN_ID + "-01";
  private static final String EXPECTED_UNSAMPLED = "00-" + TRACE_ID + "-" + SPAN_ID + "-00";
  private static final String CUSTOM_TRACEPARENT =
      "00-aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa-bbbbbbbbbbbbbbbb-01";
  private static final Metadata.Key<String> BAGGAGE_KEY =
      Metadata.Key.of("baggage", Metadata.ASCII_STRING_MARSHALLER);

  private static final List<Metadata> capturedMetadata = new CopyOnWriteArrayList<>();
  private static Server grpcServer;
  private static String grpcEndpoint;

  @BeforeClass
  public static void startGrpcServer() throws IOException {
    ServerInterceptor captureInterceptor =
        new ServerInterceptor() {
          @Override
          public <ReqT, RespT> ServerCall.Listener<ReqT> interceptCall(
              ServerCall<ReqT, RespT> call, Metadata headers, ServerCallHandler<ReqT, RespT> next) {
            if (call.getMethodDescriptor()
                .getFullMethodName()
                .equals(StorageGrpc.getGetObjectMethod().getFullMethodName())) {
              Metadata copy = new Metadata();
              copy.merge(headers);
              capturedMetadata.add(copy);
            }
            return next.startCall(call, headers);
          }
        };
    StorageGrpc.StorageImplBase service =
        new StorageGrpc.StorageImplBase() {
          @Override
          public void getObject(
              GetObjectRequest request, StreamObserver<com.google.storage.v2.Object> observer) {
            observer.onNext(
                com.google.storage.v2.Object.newBuilder()
                    .setBucket("projects/_/buckets/b")
                    .setName("o")
                    .build());
            observer.onCompleted();
          }

          // Handled to avoid UNIMPLEMENTED noise from background bucket-metadata prefetch.
          @Override
          public void getBucket(
              GetBucketRequest request, StreamObserver<com.google.storage.v2.Bucket> observer) {
            observer.onNext(
                com.google.storage.v2.Bucket.newBuilder().setName("projects/_/buckets/b").build());
            observer.onCompleted();
          }
        };
    grpcServer =
        NettyServerBuilder.forAddress(new InetSocketAddress("127.0.0.1", 0))
            .addService(ServerInterceptors.intercept(service, captureInterceptor))
            .build()
            .start();
    grpcEndpoint = "127.0.0.1:" + grpcServer.getPort();
  }

  @AfterClass
  public static void stopGrpcServer() throws InterruptedException {
    if (grpcServer != null) {
      grpcServer.shutdownNow();
      grpcServer.awaitTermination(5, TimeUnit.SECONDS);
    }
  }

  @Before
  public void clearCapturedMetadata() {
    capturedMetadata.clear();
  }

  @Test
  public void isEnabled_respectsDefaultsExplicitNoopAndConfiguredProviders() {
    assertThat(TraceContextPropagation.isEnabled(baseHttpBuilder().build())).isTrue();
    assertThat(TraceContextPropagation.isEnabled(baseGrpcBuilder("127.0.0.1:1").build())).isTrue();

    assertThat(
            TraceContextPropagation.isEnabled(
                baseHttpBuilder().setOpenTelemetry(OpenTelemetry.noop()).build()))
        .isFalse();
    assertThat(
            TraceContextPropagation.isEnabled(
                baseGrpcBuilder("127.0.0.1:1").setOpenTelemetry(OpenTelemetry.noop()).build()))
        .isFalse();

    // Wrapped all-no-op OpenTelemetry instance also disables propagation.
    OpenTelemetry wrappedNoop =
        new OpenTelemetry() {
          @Override
          public TracerProvider getTracerProvider() {
            return TracerProvider.noop();
          }

          @Override
          public ContextPropagators getPropagators() {
            return ContextPropagators.noop();
          }
        };
    assertThat(
            TraceContextPropagation.isEnabled(
                baseHttpBuilder().setOpenTelemetry(wrappedNoop).build()))
        .isFalse();

    // Explicit propagating-only OpenTelemetry remains enabled.
    OpenTelemetry propagatingOnly =
        OpenTelemetry.propagating(
            ContextPropagators.create(W3CTraceContextPropagator.getInstance()));
    assertThat(
            TraceContextPropagation.isEnabled(
                baseHttpBuilder().setOpenTelemetry(propagatingOnly).build()))
        .isTrue();

    // Custom OpenTelemetry with a real TracerProvider stays enabled even with noop propagators.
    try (SdkTracerProvider tp = SdkTracerProvider.builder().build()) {
      OpenTelemetry tracerOnly = OpenTelemetrySdk.builder().setTracerProvider(tp).build();
      assertThat(
              TraceContextPropagation.isEnabled(
                  baseHttpBuilder().setOpenTelemetry(tracerOnly).build()))
          .isTrue();
      assertThat(
              TraceContextPropagation.isEnabled(
                  baseGrpcBuilder("127.0.0.1:1").setOpenTelemetry(tracerOnly).build()))
          .isTrue();
      // Switching from explicit noop back to an active OpenTelemetry re-enables propagation.
      HttpStorageOptions reenabled =
          baseHttpBuilder().setOpenTelemetry(OpenTelemetry.noop()).build().toBuilder()
              .setOpenTelemetry(tracerOnly)
              .build();
      assertThat(TraceContextPropagation.isEnabled(reenabled)).isTrue();
    }

    // Real MeterProvider or LoggerProvider keeps propagation enabled.
    OpenTelemetry meterOnly =
        new OpenTelemetry() {
          private final MeterProvider mp = name -> MeterProvider.noop().meterBuilder(name);

          @Override
          public TracerProvider getTracerProvider() {
            return TracerProvider.noop();
          }

          @Override
          public MeterProvider getMeterProvider() {
            return mp;
          }

          @Override
          public ContextPropagators getPropagators() {
            return ContextPropagators.noop();
          }
        };
    assertThat(
            TraceContextPropagation.isEnabled(
                baseHttpBuilder().setOpenTelemetry(meterOnly).build()))
        .isTrue();

    OpenTelemetry loggerOnly =
        new OpenTelemetry() {
          private final LoggerProvider lp = name -> LoggerProvider.noop().loggerBuilder(name);

          @Override
          public TracerProvider getTracerProvider() {
            return TracerProvider.noop();
          }

          @Override
          public LoggerProvider getLogsBridge() {
            return lp;
          }

          @Override
          public ContextPropagators getPropagators() {
            return ContextPropagators.noop();
          }
        };
    assertThat(
            TraceContextPropagation.isEnabled(
                baseHttpBuilder().setOpenTelemetry(loggerOnly).build()))
        .isTrue();
  }

  @Test
  public void optionsSerialization_preservesActiveCustomOtelAndExplicitNoopOptOut()
      throws Exception {
    HttpStorageOptions defaultHttp = roundTripSerialize(baseHttpBuilder().build());
    assertThat(TraceContextPropagation.isEnabled(defaultHttp)).isTrue();

    HttpStorageOptions activeCustomHttp =
        roundTripSerialize(
            baseHttpBuilder()
                .setOpenTelemetry(
                    OpenTelemetry.propagating(
                        ContextPropagators.create(W3CTraceContextPropagator.getInstance())))
                .build());
    assertThat(TraceContextPropagation.isEnabled(activeCustomHttp)).isTrue();

    HttpStorageOptions explicitNoopHttp =
        roundTripSerialize(baseHttpBuilder().setOpenTelemetry(OpenTelemetry.noop()).build());
    assertThat(TraceContextPropagation.isEnabled(explicitNoopHttp)).isFalse();
    assertThat(activeCustomHttp).isNotEqualTo(explicitNoopHttp);

    GrpcStorageOptions defaultGrpc = roundTripSerialize(baseGrpcBuilder("127.0.0.1:1").build());
    assertThat(TraceContextPropagation.isEnabled(defaultGrpc)).isTrue();

    GrpcStorageOptions activeCustomGrpc =
        roundTripSerialize(
            baseGrpcBuilder("127.0.0.1:1")
                .setOpenTelemetry(
                    OpenTelemetry.propagating(
                        ContextPropagators.create(W3CTraceContextPropagator.getInstance())))
                .build());
    assertThat(TraceContextPropagation.isEnabled(activeCustomGrpc)).isTrue();

    GrpcStorageOptions explicitNoopGrpc =
        roundTripSerialize(
            baseGrpcBuilder("127.0.0.1:1").setOpenTelemetry(OpenTelemetry.noop()).build());
    assertThat(TraceContextPropagation.isEnabled(explicitNoopGrpc)).isFalse();
    assertThat(activeCustomGrpc).isNotEqualTo(explicitNoopGrpc);
  }

  @Test
  public void wrapGrpcInterceptorProvider_skipsWrappingWhenTraceparentPreset() {
    GrpcInterceptorProvider customProvider = ImmutableList::of;
    assertThat(
            TraceContextPropagation.wrapGrpcInterceptorProvider(
                null, FixedHeaderProvider.create("TraceParent", CUSTOM_TRACEPARENT)))
        .isNull();
    assertThat(
            TraceContextPropagation.wrapGrpcInterceptorProvider(
                customProvider, FixedHeaderProvider.create("traceparent", CUSTOM_TRACEPARENT)))
        .isSameInstanceAs(customProvider);
    assertThat(TraceContextPropagation.wrapGrpcInterceptorProvider(customProvider, null))
        .isNotSameInstanceAs(customProvider);
  }

  @Test
  public void hasTraceparentHeader_matchesCaseInsensitivelyAndSkipsNulls() {
    assertThat(TraceContextPropagation.hasTraceparentHeader(null)).isFalse();
    assertThat(TraceContextPropagation.hasTraceparentHeader(FixedHeaderProvider.create()))
        .isFalse();
    assertThat(
            TraceContextPropagation.hasTraceparentHeader(
                FixedHeaderProvider.create("X-Other", "value")))
        .isFalse();
    assertThat(
            TraceContextPropagation.hasTraceparentHeader(
                FixedHeaderProvider.create("TraceParent", CUSTOM_TRACEPARENT)))
        .isTrue();
    assertThat(
            TraceContextPropagation.hasTraceparentHeader(
                FixedHeaderProvider.create("traceparent", "")))
        .isTrue();
    Map<String, String> withNullValue = new HashMap<>();
    withNullValue.put("traceparent", null);
    assertThat(TraceContextPropagation.hasTraceparentHeader(() -> withNullValue)).isFalse();
  }

  @Test
  public void optionsEqualsAndHashCode_distinguishDefaultFromExplicitNoop() {
    HttpStorageOptions defaultHttp = baseHttpBuilder().build();
    HttpStorageOptions explicitNoopHttp =
        baseHttpBuilder().setOpenTelemetry(OpenTelemetry.noop()).build();
    assertThat(defaultHttp).isNotEqualTo(explicitNoopHttp);
    assertThat(defaultHttp.toBuilder().build()).isEqualTo(defaultHttp);
    assertThat(explicitNoopHttp.toBuilder().build()).isEqualTo(explicitNoopHttp);
    assertThat(explicitNoopHttp.toBuilder().build().hashCode())
        .isEqualTo(explicitNoopHttp.hashCode());

    GrpcStorageOptions defaultGrpc = baseGrpcBuilder("127.0.0.1:1").build();
    GrpcStorageOptions explicitNoopGrpc =
        baseGrpcBuilder("127.0.0.1:1").setOpenTelemetry(OpenTelemetry.noop()).build();
    assertThat(defaultGrpc).isNotEqualTo(explicitNoopGrpc);
    assertThat(defaultGrpc.toBuilder().build()).isEqualTo(defaultGrpc);
    assertThat(explicitNoopGrpc.toBuilder().build()).isEqualTo(explicitNoopGrpc);
    assertThat(explicitNoopGrpc.toBuilder().build().hashCode())
        .isEqualTo(explicitNoopGrpc.hashCode());
  }

  @Test
  public void http_defaultOptions_injectsSampledAndUnsampledAcrossEntryPoints() throws Exception {
    AuditingHttpTransport transport = auditingTransport("application/json", "{}");
    HttpStorageRpc rpc = new HttpStorageRpc(httpOptionsWithTransport(transport).build());
    HttpRequestFactory mainFactory = rpc.getStorage().getRequestFactory();
    HttpRequestFactory signedUrlFactory = rpc.getSignedUrlRequestFactory();

    try (Scope ignored =
        sampledContext().with(Baggage.builder().put("k", "v").build()).makeCurrent()) {
      executeGet(mainFactory, OBJECT_URL);
      executeGet(signedUrlFactory, SIGNED_URL);
    }
    try (Scope ignored = unsampledContext().makeCurrent()) {
      executeGet(mainFactory, OBJECT_URL);
    }
    try (Scope ignored = Context.root().makeCurrent()) {
      executeGet(mainFactory, OBJECT_URL);
    }

    assertThat(headerValues(transport, "traceparent"))
        .containsExactly(EXPECTED_SAMPLED, EXPECTED_SAMPLED, EXPECTED_UNSAMPLED)
        .inOrder();
    assertThat(headerValues(transport, "tracestate"))
        .containsExactly(TRACESTATE_VALUE, TRACESTATE_VALUE);
    assertThat(headerValues(transport, "baggage")).isEmpty();
  }

  @Test
  public void http_requestBuiltOutsideScope_injectsContextActiveAtExecution() throws Exception {
    AuditingHttpTransport transport = auditingTransport("application/json", "{}");
    HttpStorageRpc rpc = new HttpStorageRpc(httpOptionsWithTransport(transport).build());
    HttpRequest request =
        rpc.getStorage().getRequestFactory().buildGetRequest(new GenericUrl(OBJECT_URL));

    try (Scope ignored = sampledContext().makeCurrent()) {
      request.execute().ignore();
    }

    assertThat(headerValues(transport, "traceparent")).containsExactly(EXPECTED_SAMPLED);
    assertThat(headerValues(transport, "tracestate")).containsExactly(TRACESTATE_VALUE);
  }

  @Test
  public void http_batchRequest_injectsTraceparentIncludingOverflowBatches() {
    AuditingHttpTransport transport = auditingBatchTransport();
    HttpStorageRpc rpc = new HttpStorageRpc(httpOptionsWithTransport(transport).build());
    RpcBatch batch = rpc.createBatch();
    for (int i = 0; i < 101; i++) {
      batch.addGet(
          new StorageObject().setBucket("b").setName("o-" + i),
          noopCallback(),
          Collections.emptyMap());
    }

    try (Scope ignored = sampledContext().makeCurrent()) {
      batch.submit();
    }

    assertThat(headerValues(transport, "traceparent"))
        .containsExactly(EXPECTED_SAMPLED, EXPECTED_SAMPLED);
    assertThat(headerValues(transport, "tracestate"))
        .containsExactly(TRACESTATE_VALUE, TRACESTATE_VALUE);
  }

  @Test
  public void http_batchRequest_suppressesAmbientHeadersWhenPresetInHeaderProvider() {
    AuditingHttpTransport transport = auditingBatchTransport();
    HttpStorageRpc rpc =
        new HttpStorageRpc(
            httpOptionsWithTransport(transport)
                .setHeaderProvider(FixedHeaderProvider.create("TraceParent", CUSTOM_TRACEPARENT))
                .build());
    RpcBatch batch = rpc.createBatch();
    batch.addGet(
        new StorageObject().setBucket("b").setName("o"), noopCallback(), Collections.emptyMap());

    try (Scope ignored = sampledContext().makeCurrent()) {
      batch.submit();
    }

    assertThat(headerValues(transport, "traceparent")).isEmpty();
    assertThat(headerValues(transport, "tracestate")).isEmpty();
  }

  @Test
  public void http_explicitNoop_omitsTraceHeadersAcrossAllEntryPoints() throws Exception {
    AuditingHttpTransport transport = auditingTransport("application/json", "{}");
    HttpStorageRpc rpc =
        new HttpStorageRpc(
            httpOptionsWithTransport(transport).setOpenTelemetry(OpenTelemetry.noop()).build());

    try (Scope ignored = sampledContext().makeCurrent()) {
      executeGet(rpc.getStorage().getRequestFactory(), OBJECT_URL);
      executeGet(rpc.getSignedUrlRequestFactory(), SIGNED_URL);
    }

    assertThat(headerValues(transport, "traceparent")).isEmpty();
    assertThat(headerValues(transport, "tracestate")).isEmpty();

    AuditingHttpTransport batchTransport = auditingBatchTransport();
    HttpStorageRpc batchRpc =
        new HttpStorageRpc(
            httpOptionsWithTransport(batchTransport)
                .setOpenTelemetry(OpenTelemetry.noop())
                .build());
    RpcBatch batch = batchRpc.createBatch();
    batch.addGet(
        new StorageObject().setBucket("b").setName("o"), noopCallback(), Collections.emptyMap());
    try (Scope ignored = sampledContext().makeCurrent()) {
      batch.submit();
    }

    assertThat(headerValues(batchTransport, "traceparent")).isEmpty();
    assertThat(headerValues(batchTransport, "tracestate")).isEmpty();
  }

  @Test
  public void http_headerProviderAndPerRequestOverrides_arePreserved() throws Exception {
    AuditingHttpTransport providerTransport = auditingTransport("application/json", "{}");
    HttpStorageRpc providerRpc =
        new HttpStorageRpc(
            httpOptionsWithTransport(providerTransport)
                .setHeaderProvider(FixedHeaderProvider.create("traceparent", CUSTOM_TRACEPARENT))
                .build());
    try (Scope ignored = sampledContext().makeCurrent()) {
      executeGet(providerRpc.getStorage().getRequestFactory(), OBJECT_URL);
      executeGet(providerRpc.getSignedUrlRequestFactory(), SIGNED_URL);
    }
    assertThat(headerValues(providerTransport, "traceparent"))
        .containsExactly(CUSTOM_TRACEPARENT, CUSTOM_TRACEPARENT);
    assertThat(headerValues(providerTransport, "tracestate")).isEmpty();

    AuditingHttpTransport requestTransport = auditingTransport("application/json", "{}");
    HttpStorageRpc requestRpc =
        new HttpStorageRpc(httpOptionsWithTransport(requestTransport).build());
    HttpRequest request =
        requestRpc.getStorage().getRequestFactory().buildGetRequest(new GenericUrl(OBJECT_URL));
    request.getHeaders().set("TraceParent", CUSTOM_TRACEPARENT);
    try (Scope ignored = sampledContext().makeCurrent()) {
      request.execute().ignore();
    }
    assertThat(headerValues(requestTransport, "traceparent")).containsExactly(CUSTOM_TRACEPARENT);
    assertThat(headerValues(requestTransport, "tracestate")).isEmpty();

    // Standalone tracestate without traceparent injects traceparent while preserving tracestate.
    AuditingHttpTransport stateTransport = auditingTransport("application/json", "{}");
    HttpStorageRpc stateRpc = new HttpStorageRpc(httpOptionsWithTransport(stateTransport).build());
    HttpRequest stateRequest =
        stateRpc.getStorage().getRequestFactory().buildGetRequest(new GenericUrl(OBJECT_URL));
    stateRequest.getHeaders().set("tracestate", CUSTOM_TRACESTATE);
    try (Scope ignored = sampledContext().makeCurrent()) {
      stateRequest.execute().ignore();
    }
    assertThat(headerValues(stateTransport, "traceparent")).containsExactly(EXPECTED_SAMPLED);
    assertThat(headerValues(stateTransport, "tracestate")).containsExactly(CUSTOM_TRACESTATE);

    // Explicit empty-string traceparent is preserved (consistent with gRPC), while Collection of
    // Data.NULL_STRING is treated as absent and replaced with active traceparent.
    AuditingHttpTransport emptyHeaderTransport = auditingTransport("application/json", "{}");
    HttpStorageRpc emptyHeaderRpc =
        new HttpStorageRpc(httpOptionsWithTransport(emptyHeaderTransport).build());
    HttpRequest emptyHeaderRequest =
        emptyHeaderRpc.getStorage().getRequestFactory().buildGetRequest(new GenericUrl(OBJECT_URL));
    emptyHeaderRequest.getHeaders().set("traceparent", "");
    try (Scope ignored = sampledContext().makeCurrent()) {
      emptyHeaderRequest.execute().ignore();
    }
    assertThat(headerValues(emptyHeaderTransport, "traceparent")).containsExactly("");
    assertThat(headerValues(emptyHeaderTransport, "tracestate")).isEmpty();

    AuditingHttpTransport collectionTransport = auditingTransport("application/json", "{}");
    HttpStorageRpc collectionRpc =
        new HttpStorageRpc(httpOptionsWithTransport(collectionTransport).build());
    HttpRequest collectionPresentReq =
        collectionRpc.getStorage().getRequestFactory().buildGetRequest(new GenericUrl(OBJECT_URL));
    collectionPresentReq
        .getHeaders()
        .set("traceparent", ImmutableList.of(Data.NULL_STRING, CUSTOM_TRACEPARENT));
    HttpRequest collectionAbsentReq =
        collectionRpc.getStorage().getRequestFactory().buildGetRequest(new GenericUrl(OBJECT_URL));
    collectionAbsentReq
        .getHeaders()
        .set("traceparent", Collections.singletonList(Data.NULL_STRING));
    try (Scope ignored = sampledContext().makeCurrent()) {
      collectionPresentReq.execute().ignore();
      collectionAbsentReq.execute().ignore();
    }
    assertThat(headerValues(collectionTransport, "traceparent"))
        .containsExactly(CUSTOM_TRACEPARENT, EXPECTED_SAMPLED)
        .inOrder();
  }

  @Test
  public void http_retryWith401RefreshAndMetricsEnabled_propagatesWithoutDuplicateHeaders()
      throws Exception {
    InMemoryMetricReader metricReader = InMemoryMetricReader.create();
    AtomicInteger attemptCount = new AtomicInteger(0);
    List<List<String>> traceparentPerAttempt = new ArrayList<>();
    MockHttpTransport retryTransport =
        new MockHttpTransport() {
          @Override
          public LowLevelHttpRequest buildRequest(String method, String url) {
            List<String> attemptTraceparents = new ArrayList<>();
            traceparentPerAttempt.add(attemptTraceparents);
            return new MockLowLevelHttpRequest(url) {
              @Override
              public void addHeader(String name, String value) throws IOException {
                super.addHeader(name, value);
                if ("traceparent".equalsIgnoreCase(name)) {
                  attemptTraceparents.add(value);
                }
              }

              @Override
              public LowLevelHttpResponse execute() {
                int attempt = attemptCount.incrementAndGet();
                return new MockLowLevelHttpResponse()
                    .setStatusCode(attempt == 1 ? 401 : 200)
                    .setContentType("application/json")
                    .setContent("{}");
              }
            };
          }
        };

    Credentials refreshingCredentials =
        new OAuth2Credentials(new AccessToken("initial", null)) {
          @Override
          public AccessToken refreshAccessToken() {
            return new AccessToken("refreshed", null);
          }
        };

    try (SdkMeterProvider mp =
        SdkMeterProvider.builder().registerMetricReader(metricReader).build()) {
      HttpStorageOptions options =
          baseHttpBuilder()
              .setCredentials(refreshingCredentials)
              .setTransportOptions(
                  HttpTransportOptions.newBuilder()
                      .setHttpTransportFactory(() -> retryTransport)
                      .build())
              .setEnableOtelMetrics(true)
              .setMeterProvider(mp)
              .build();
      HttpStorageRpc rpc = new HttpStorageRpc(options);
      HttpRequest request =
          rpc.getStorage().getRequestFactory().buildGetRequest(new GenericUrl(OBJECT_URL));

      try (Scope ignored = sampledContext().makeCurrent()) {
        request.execute().ignore();
      }

      assertThat(attemptCount.get()).isEqualTo(2);
      assertThat(traceparentPerAttempt)
          .containsExactly(ImmutableList.of(EXPECTED_SAMPLED), ImmutableList.of(EXPECTED_SAMPLED));
      long recordedHttpSamples =
          metricReader.collectAllMetrics().stream()
              .filter(
                  m -> StorageClientMetrics.METRIC_HTTP_CLIENT_REQUEST_DURATION.equals(m.getName()))
              .flatMap(m -> m.getHistogramData().getPoints().stream())
              .mapToLong(p -> p.getCount())
              .sum();
      assertThat(recordedHttpSamples).isEqualTo(2L);
    }
  }

  @Test
  public void http_withTracerOnlyOpenTelemetryAndMetricsEnabled_propagatesDecoratorSpan()
      throws Exception {
    InMemorySpanExporter spanExporter = InMemorySpanExporter.create();
    InMemoryMetricReader metricReader = InMemoryMetricReader.create();
    AuditingHttpTransport transport =
        auditingTransport("application/json", "{\"bucket\":\"b\",\"name\":\"o\"}");
    try (SdkTracerProvider tp =
            SdkTracerProvider.builder()
                .addSpanProcessor(SimpleSpanProcessor.create(spanExporter))
                .build();
        SdkMeterProvider mp =
            SdkMeterProvider.builder().registerMetricReader(metricReader).build()) {
      try (Storage storage =
          httpOptionsWithTransport(transport)
              .setOpenTelemetry(OpenTelemetrySdk.builder().setTracerProvider(tp).build())
              .setEnableOtelMetrics(true)
              .setMeterProvider(mp)
              .build()
              .getService()) {
        Blob blob = storage.get("b", "o");
        assertThat(blob).isNotNull();
      }
      List<SpanData> spans = spanExporter.getFinishedSpanItems();
      assertThat(spans).hasSize(1);
      SpanContext sc = spans.get(0).getSpanContext();
      assertThat(sc.isSampled()).isTrue();
      String expected =
          String.format("00-%s-%s-%s", sc.getTraceId(), sc.getSpanId(), sc.getTraceFlags().asHex());
      assertThat(headerValues(transport, "traceparent")).containsExactly(expected);
      assertThat(collectedMetricNames(metricReader))
          .contains(StorageClientMetrics.METRIC_HTTP_CLIENT_REQUEST_DURATION);
    }
  }

  @Test
  public void grpc_defaultOptions_propagatesActiveSpanWithoutMutatingGetter() throws Exception {
    GrpcStorageOptions options = baseGrpcBuilder(grpcEndpoint).build();
    GrpcInterceptorProvider before = options.getGrpcInterceptorProvider();

    try (Scope ignored =
        sampledContext().with(Baggage.builder().put("k", "v").build()).makeCurrent()) {
      invokeGetObject(options);
    }

    assertThat(options.getGrpcInterceptorProvider()).isSameInstanceAs(before);
    Metadata headers = singleCapturedMetadata();
    assertThat(headers.getAll(TraceContextPropagation.TRACEPARENT_KEY))
        .containsExactly(EXPECTED_SAMPLED);
    assertThat(headers.getAll(TraceContextPropagation.TRACESTATE_KEY))
        .containsExactly(TRACESTATE_VALUE);
    assertThat(headers.containsKey(BAGGAGE_KEY)).isFalse();
  }

  @Test
  public void grpc_unsampledAndAbsentSpan() throws Exception {
    GrpcStorageOptions options = baseGrpcBuilder(grpcEndpoint).build();
    try (Scope ignored = unsampledContext().makeCurrent()) {
      invokeGetObject(options);
    }
    try (Scope ignored = Context.root().makeCurrent()) {
      invokeGetObject(options);
    }

    assertThat(capturedMetadata).hasSize(2);
    assertThat(capturedMetadata.get(0).getAll(TraceContextPropagation.TRACEPARENT_KEY))
        .containsExactly(EXPECTED_UNSAMPLED);
    assertThat(capturedMetadata.get(0).containsKey(TraceContextPropagation.TRACESTATE_KEY))
        .isFalse();
    assertThat(capturedMetadata.get(1).containsKey(TraceContextPropagation.TRACEPARENT_KEY))
        .isFalse();
  }

  @Test
  public void grpc_explicitNoop_omitsTraceHeaders() throws Exception {
    GrpcStorageOptions options =
        baseGrpcBuilder(grpcEndpoint).setOpenTelemetry(OpenTelemetry.noop()).build();
    try (Scope ignored = sampledContext().makeCurrent()) {
      invokeGetObject(options);
    }

    Metadata headers = singleCapturedMetadata();
    assertThat(headers.containsKey(TraceContextPropagation.TRACEPARENT_KEY)).isFalse();
    assertThat(headers.containsKey(TraceContextPropagation.TRACESTATE_KEY)).isFalse();
  }

  @Test
  public void grpc_headerProviderAndPerCallExtraHeaders_arePreserved() throws Exception {
    GrpcStorageOptions traceparentOpts =
        baseGrpcBuilder(grpcEndpoint)
            .setHeaderProvider(FixedHeaderProvider.create("TraceParent", CUSTOM_TRACEPARENT))
            .build();
    try (Scope ignored = sampledContext().makeCurrent()) {
      invokeGetObject(traceparentOpts);
    }
    Metadata traceparentHeaders = singleCapturedMetadata();
    assertThat(traceparentHeaders.getAll(TraceContextPropagation.TRACEPARENT_KEY))
        .containsExactly(CUSTOM_TRACEPARENT);
    assertThat(traceparentHeaders.containsKey(TraceContextPropagation.TRACESTATE_KEY)).isFalse();

    // Standalone tracestate in HeaderProvider injects traceparent while preserving only caller's
    // tracestate (no duplicate ambient tracestate).
    capturedMetadata.clear();
    GrpcStorageOptions tracestateOpts =
        baseGrpcBuilder(grpcEndpoint)
            .setHeaderProvider(FixedHeaderProvider.create("TraceState", CUSTOM_TRACESTATE))
            .build();
    try (Scope ignored = sampledContext().makeCurrent()) {
      invokeGetObject(tracestateOpts);
    }
    Metadata tracestateHeaders = singleCapturedMetadata();
    assertThat(tracestateHeaders.getAll(TraceContextPropagation.TRACEPARENT_KEY))
        .containsExactly(EXPECTED_SAMPLED);
    assertThat(tracestateHeaders.getAll(TraceContextPropagation.TRACESTATE_KEY))
        .containsExactly(CUSTOM_TRACESTATE);

    // Per-call ExtraHeadersOption traceparent suppresses ambient injection without duplicating.
    capturedMetadata.clear();
    try (Storage storage = baseGrpcBuilder(grpcEndpoint).build().getService();
        Scope ignored = sampledContext().makeCurrent()) {
      Blob blob =
          storage.get(
              BlobId.of("b", "o"),
              BlobGetOption.extraHeaders(ImmutableMap.of("traceparent", CUSTOM_TRACEPARENT)));
      assertThat(blob).isNotNull();
    }
    Metadata extraHeaders = singleCapturedMetadata();
    assertThat(extraHeaders.getAll(TraceContextPropagation.TRACEPARENT_KEY))
        .containsExactly(CUSTOM_TRACEPARENT);
    assertThat(extraHeaders.containsKey(TraceContextPropagation.TRACESTATE_KEY)).isFalse();
  }

  @Test
  public void grpc_callerInterceptorOverridesAndChildSpan_workWithMetricsEnabled()
      throws Exception {
    InMemoryMetricReader metricReader = InMemoryMetricReader.create();
    try (SdkMeterProvider mp =
        SdkMeterProvider.builder().registerMetricReader(metricReader).build()) {
      // Caller interceptor setting traceparent suppresses ambient traceparent and tracestate.
      GrpcStorageOptions overrideOpts =
          baseGrpcBuilder(grpcEndpoint)
              .setEnableOtelMetrics(true)
              .setMeterProvider(mp)
              .setGrpcInterceptorProvider(
                  () ->
                      ImmutableList.of(
                          headerPuttingInterceptor(
                              TraceContextPropagation.TRACEPARENT_KEY, CUSTOM_TRACEPARENT)))
              .build();
      try (Scope ignored = sampledContext().makeCurrent()) {
        invokeGetObject(overrideOpts);
      }
      Metadata overrideHeaders = singleCapturedMetadata();
      assertThat(overrideHeaders.getAll(TraceContextPropagation.TRACEPARENT_KEY))
          .containsExactly(CUSTOM_TRACEPARENT);
      assertThat(overrideHeaders.containsKey(TraceContextPropagation.TRACESTATE_KEY)).isFalse();

      // Caller interceptor setting standalone tracestate injects traceparent and preserves
      // caller's tracestate.
      capturedMetadata.clear();
      GrpcStorageOptions tracestateOverrideOpts =
          baseGrpcBuilder(grpcEndpoint)
              .setEnableOtelMetrics(true)
              .setMeterProvider(mp)
              .setGrpcInterceptorProvider(
                  () ->
                      ImmutableList.of(
                          headerPuttingInterceptor(
                              TraceContextPropagation.TRACESTATE_KEY, CUSTOM_TRACESTATE)))
              .build();
      try (Scope ignored = sampledContext().makeCurrent()) {
        invokeGetObject(tracestateOverrideOpts);
      }
      Metadata tracestateOverrideHeaders = singleCapturedMetadata();
      assertThat(tracestateOverrideHeaders.getAll(TraceContextPropagation.TRACEPARENT_KEY))
          .containsExactly(EXPECTED_SAMPLED);
      assertThat(tracestateOverrideHeaders.getAll(TraceContextPropagation.TRACESTATE_KEY))
          .containsExactly(CUSTOM_TRACESTATE);

      // Caller interceptor opening a child span is captured by TraceContextPropagation.
      capturedMetadata.clear();
      Context childContext =
          contextWithSpan(OTHER_SPAN_ID, TraceFlags.getSampled(), TraceState.getDefault());
      ClientInterceptor childSpanInterceptor =
          new ClientInterceptor() {
            @Override
            public <ReqT, RespT> ClientCall<ReqT, RespT> interceptCall(
                MethodDescriptor<ReqT, RespT> method, CallOptions callOptions, Channel next) {
              try (Scope ignored = childContext.makeCurrent()) {
                return next.newCall(method, callOptions);
              }
            }
          };
      GrpcStorageOptions childSpanOpts =
          baseGrpcBuilder(grpcEndpoint)
              .setEnableOtelMetrics(true)
              .setMeterProvider(mp)
              .setGrpcInterceptorProvider(() -> ImmutableList.of(childSpanInterceptor))
              .build();
      try (Scope ignored = sampledContext().makeCurrent()) {
        invokeGetObject(childSpanOpts);
      }
      assertThat(singleCapturedMetadata().getAll(TraceContextPropagation.TRACEPARENT_KEY))
          .containsExactly("00-" + TRACE_ID + "-" + OTHER_SPAN_ID + "-01");
      assertThat(collectedMetricNames(metricReader))
          .contains(StorageClientMetrics.METRIC_RPC_CLIENT_CALL_DURATION);
    }
  }

  @Test
  public void grpc_backgroundCallWithoutThreadContext_fallsBackToStorageMetricsContext()
      throws Exception {
    StorageMetricsContext metricsContext =
        StorageMetricsContext.create("GetObject", Attributes.empty(), sampledContext());
    ClientInterceptor metricsContextAttacher =
        new ClientInterceptor() {
          @Override
          public <ReqT, RespT> ClientCall<ReqT, RespT> interceptCall(
              MethodDescriptor<ReqT, RespT> method, CallOptions callOptions, Channel next) {
            return next.newCall(
                method,
                callOptions.withOption(
                    StorageMetricsContext.GRPC_CALL_OPTIONS_KEY, metricsContext));
          }
        };
    GrpcStorageOptions options =
        baseGrpcBuilder(grpcEndpoint)
            .setGrpcInterceptorProvider(() -> ImmutableList.of(metricsContextAttacher))
            .build();

    try (Scope ignored = Context.root().makeCurrent()) {
      invokeGetObject(options);
    }

    Metadata headers = singleCapturedMetadata();
    assertThat(headers.getAll(TraceContextPropagation.TRACEPARENT_KEY))
        .containsExactly(EXPECTED_SAMPLED);
    assertThat(headers.getAll(TraceContextPropagation.TRACESTATE_KEY))
        .containsExactly(TRACESTATE_VALUE);
  }

  @Test
  public void grpc_withTracerOnlyOpenTelemetryAndMetricsEnabled_propagatesDecoratorSpan()
      throws Exception {
    InMemorySpanExporter spanExporter = InMemorySpanExporter.create();
    InMemoryMetricReader metricReader = InMemoryMetricReader.create();
    try (SdkTracerProvider tp =
            SdkTracerProvider.builder()
                .addSpanProcessor(SimpleSpanProcessor.create(spanExporter))
                .build();
        SdkMeterProvider mp =
            SdkMeterProvider.builder().registerMetricReader(metricReader).build()) {
      try (Storage storage =
          baseGrpcBuilder(grpcEndpoint)
              .setOpenTelemetry(OpenTelemetrySdk.builder().setTracerProvider(tp).build())
              .setEnableOtelMetrics(true)
              .setMeterProvider(mp)
              .build()
              .getService()) {
        Blob blob = storage.get("b", "o");
        assertThat(blob).isNotNull();
      }
      List<SpanData> spans = spanExporter.getFinishedSpanItems();
      assertThat(spans).hasSize(1);
      SpanContext sc = spans.get(0).getSpanContext();
      assertThat(sc.isSampled()).isTrue();
      String expected =
          String.format("00-%s-%s-%s", sc.getTraceId(), sc.getSpanId(), sc.getTraceFlags().asHex());
      assertThat(singleCapturedMetadata().getAll(TraceContextPropagation.TRACEPARENT_KEY))
          .containsExactly(expected);
      assertThat(collectedMetricNames(metricReader))
          .contains(StorageClientMetrics.METRIC_RPC_CLIENT_CALL_DURATION);
    }
  }

  private static Metadata singleCapturedMetadata() {
    assertThat(capturedMetadata).hasSize(1);
    return capturedMetadata.get(0);
  }

  private static List<String> collectedMetricNames(InMemoryMetricReader metricReader) {
    return metricReader.collectAllMetrics().stream()
        .map(MetricData::getName)
        .collect(Collectors.toList());
  }

  private static ClientInterceptor headerPuttingInterceptor(
      Metadata.Key<String> key, String value) {
    Metadata headers = new Metadata();
    headers.put(key, value);
    return MetadataUtils.newAttachHeadersInterceptor(headers);
  }

  @SuppressWarnings("unchecked")
  private static <T> T roundTripSerialize(T value) throws IOException, ClassNotFoundException {
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    try (ObjectOutputStream oos = new ObjectOutputStream(out)) {
      oos.writeObject(value);
    }
    try (ObjectInputStream ois =
        new ObjectInputStream(new ByteArrayInputStream(out.toByteArray()))) {
      return (T) ois.readObject();
    }
  }

  private static <T> RpcBatch.Callback<T> noopCallback() {
    return new RpcBatch.Callback<T>() {
      @Override
      public void onSuccess(T response) {}

      @Override
      public void onFailure(GoogleJsonError googleJsonError) {}
    };
  }

  private static void executeGet(HttpRequestFactory factory, String url) throws IOException {
    factory.buildGetRequest(new GenericUrl(url)).execute().ignore();
  }

  private static void invokeGetObject(GrpcStorageOptions options)
      throws IOException, InterruptedException {
    try (StorageClient client = StorageClient.create(options.getStorageSettings())) {
      client.getObject(
          GetObjectRequest.newBuilder().setBucket("projects/_/buckets/b").setObject("o").build());
      client.shutdownNow();
      client.awaitTermination(5, TimeUnit.SECONDS);
    }
  }

  private static HttpStorageOptions.Builder baseHttpBuilder() {
    return StorageOptions.http()
        .setCredentials(NoCredentials.getInstance())
        .setProjectId("test-project")
        .setEnableOtelMetrics(false);
  }

  private static HttpStorageOptions.Builder httpOptionsWithTransport(
      AuditingHttpTransport transport) {
    return baseHttpBuilder()
        .setTransportOptions(
            HttpTransportOptions.newBuilder().setHttpTransportFactory(() -> transport).build());
  }

  private static GrpcStorageOptions.Builder baseGrpcBuilder(String endpoint) {
    return StorageOptions.grpc()
        .setHost("http://" + endpoint)
        .setCredentials(NoCredentials.getInstance())
        .setProjectId("test-project")
        .setEnableGrpcClientMetrics(false)
        .setEnableOtelMetrics(false)
        .setAttemptDirectPath(false);
  }

  private static Context contextWithSpan(String spanId, TraceFlags flags, TraceState traceState) {
    return Context.root().with(Span.wrap(SpanContext.create(TRACE_ID, spanId, flags, traceState)));
  }

  private static Context sampledContext() {
    return contextWithSpan(
        SPAN_ID, TraceFlags.getSampled(), TraceState.builder().put("rojo", SPAN_ID).build());
  }

  private static Context unsampledContext() {
    return contextWithSpan(SPAN_ID, TraceFlags.getDefault(), TraceState.getDefault());
  }

  private static List<String> headerValues(AuditingHttpTransport transport, String name) {
    return transport.getAddHeaderCalls().stream()
        .filter(t -> t.x().equalsIgnoreCase(name))
        .map(Tuple::y)
        .collect(Collectors.toList());
  }

  private static AuditingHttpTransport auditingBatchTransport() {
    String batchBody =
        "--batch_boundary\r\n"
            + "Content-Type: application/http\r\n"
            + "Content-ID: <response-1>\r\n\r\n"
            + "HTTP/1.1 200 OK\r\n"
            + "Content-Type: application/json\r\n\r\n"
            + "{}\r\n"
            + "--batch_boundary--\r\n";
    return auditingTransport("multipart/mixed; boundary=batch_boundary", batchBody);
  }

  private static AuditingHttpTransport auditingTransport(String contentType, String body) {
    byte[] bytes = body.getBytes(UTF_8);
    MockLowLevelHttpResponse response =
        new MockLowLevelHttpResponse() {
          @Override
          public InputStream getContent() {
            return new ByteArrayInputStream(bytes);
          }
        };
    response.setStatusCode(200).setContentType(contentType).setContentLength(bytes.length);
    return new AuditingHttpTransport(response);
  }
}

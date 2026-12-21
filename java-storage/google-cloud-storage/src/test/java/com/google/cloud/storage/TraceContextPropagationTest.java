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
import static org.mockito.Mockito.mock;

import com.google.api.client.googleapis.json.GoogleJsonError;
import com.google.api.client.http.GenericUrl;
import com.google.api.client.http.HttpRequest;
import com.google.api.client.http.HttpRequestFactory;
import com.google.api.client.http.HttpRequestInitializer;
import com.google.api.client.testing.http.MockLowLevelHttpResponse;
import com.google.api.gax.grpc.GrpcInterceptorProvider;
import com.google.api.gax.rpc.FixedHeaderProvider;
import com.google.api.services.storage.model.StorageObject;
import com.google.cloud.NoCredentials;
import com.google.cloud.Tuple;
import com.google.cloud.http.HttpTransportOptions;
import com.google.cloud.storage.spi.v1.AuditingHttpTransport;
import com.google.cloud.storage.spi.v1.HttpStorageRpc;
import com.google.cloud.storage.spi.v1.RpcBatch;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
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
import io.opentelemetry.api.baggage.propagation.W3CBaggagePropagator;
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
import io.opentelemetry.context.propagation.TextMapGetter;
import io.opentelemetry.context.propagation.TextMapPropagator;
import io.opentelemetry.context.propagation.TextMapSetter;
import io.opentelemetry.sdk.OpenTelemetrySdk;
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
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.TimeUnit;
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
  private static final Metadata.Key<String> CUSTOM_TRACE_KEY =
      Metadata.Key.of("x-custom-trace", Metadata.ASCII_STRING_MARSHALLER);
  private static final Metadata.Key<String> BAGGAGE_KEY =
      Metadata.Key.of("baggage", Metadata.ASCII_STRING_MARSHALLER);

  private static final TextMapPropagator CUSTOM_PROPAGATOR =
      new TextMapPropagator() {
        @Override
        public Collection<String> fields() {
          return ImmutableList.of("X-Custom-Trace", "ignored-bin", "");
        }

        @Override
        public <C> void inject(Context context, C carrier, TextMapSetter<C> setter) {
          SpanContext sc = Span.fromContext(context).getSpanContext();
          if (sc.isValid()) {
            setter.set(carrier, "X-Custom-Trace", sc.getTraceId());
            setter.set(carrier, "ignored-bin", "raw");
            setter.set(carrier, "", "empty-key");
          }
        }

        @Override
        public <C> Context extract(Context context, C carrier, TextMapGetter<C> getter) {
          return context;
        }
      };

  private static final OpenTelemetry CUSTOM_PROPAGATOR_OTEL =
      OpenTelemetry.propagating(ContextPropagators.create(CUSTOM_PROPAGATOR));

  private static final OpenTelemetry COMPOSITE_BAGGAGE_OTEL =
      OpenTelemetry.propagating(
          ContextPropagators.create(
              TextMapPropagator.composite(
                  W3CTraceContextPropagator.getInstance(), W3CBaggagePropagator.getInstance())));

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
              com.google.storage.v2.GetBucketRequest request,
              StreamObserver<com.google.storage.v2.Bucket> observer) {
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
  public void resolvePropagator_respectsDefaultsNoopAndCustomPropagators() {
    StorageOptions defaultHttp = baseHttpBuilder().build();
    StorageOptions defaultGrpc = baseGrpcBuilder("127.0.0.1:1").build();
    assertThat(TraceContextPropagation.resolvePropagator(defaultHttp))
        .isSameInstanceAs(W3CTraceContextPropagator.getInstance());
    assertThat(TraceContextPropagation.resolvePropagator(defaultGrpc))
        .isSameInstanceAs(W3CTraceContextPropagator.getInstance());

    StorageOptions explicitNoopHttp =
        baseHttpBuilder().setOpenTelemetry(OpenTelemetry.noop()).build();
    StorageOptions explicitNoopGrpc =
        baseGrpcBuilder("127.0.0.1:1").setOpenTelemetry(OpenTelemetry.noop()).build();
    assertThat(TraceContextPropagation.resolvePropagator(explicitNoopHttp))
        .isSameInstanceAs(TextMapPropagator.noop());
    assertThat(TraceContextPropagation.resolvePropagator(explicitNoopHttp.toBuilder().build()))
        .isSameInstanceAs(TextMapPropagator.noop());
    assertThat(TraceContextPropagation.resolvePropagator(explicitNoopGrpc))
        .isSameInstanceAs(TextMapPropagator.noop());
    assertThat(TraceContextPropagation.resolvePropagator(explicitNoopGrpc.toBuilder().build()))
        .isSameInstanceAs(TextMapPropagator.noop());

    OpenTelemetry wrappedNoop = OpenTelemetry.propagating(ContextPropagators.noop());
    assertThat(
            TraceContextPropagation.resolvePropagator(
                baseHttpBuilder().setOpenTelemetry(wrappedNoop).build()))
        .isSameInstanceAs(TextMapPropagator.noop());

    StorageOptions nullOtelOptions = mock(StorageOptions.class);
    assertThat(TraceContextPropagation.resolvePropagator(nullOtelOptions))
        .isSameInstanceAs(TextMapPropagator.noop());

    OpenTelemetry nullPropagatorsOtel =
        new OpenTelemetry() {
          @Override
          public TracerProvider getTracerProvider() {
            return TracerProvider.noop();
          }

          @Override
          public ContextPropagators getPropagators() {
            return null;
          }
        };
    assertThat(
            TraceContextPropagation.resolvePropagator(
                baseHttpBuilder().setOpenTelemetry(nullPropagatorsOtel).build()))
        .isSameInstanceAs(TextMapPropagator.noop());
    assertThat(
            TraceContextPropagation.resolvePropagator(
                baseHttpBuilder().setOpenTelemetry(mock(OpenTelemetry.class)).build()))
        .isSameInstanceAs(W3CTraceContextPropagator.getInstance());

    TextMapPropagator nullFieldsPropagator =
        new TextMapPropagator() {
          @Override
          public Collection<String> fields() {
            return null;
          }

          @Override
          public <C> void inject(Context context, C carrier, TextMapSetter<C> setter) {}

          @Override
          public <C> Context extract(Context context, C carrier, TextMapGetter<C> getter) {
            return context;
          }
        };
    try (SdkTracerProvider tp = SdkTracerProvider.builder().build()) {
      OpenTelemetry nullFieldsSdk =
          OpenTelemetrySdk.builder()
              .setTracerProvider(tp)
              .setPropagators(ContextPropagators.create(nullFieldsPropagator))
              .build();
      assertThat(
              TraceContextPropagation.resolvePropagator(
                  baseHttpBuilder().setOpenTelemetry(nullFieldsSdk).build()))
          .isSameInstanceAs(W3CTraceContextPropagator.getInstance());

      OpenTelemetry tracerOnly = OpenTelemetrySdk.builder().setTracerProvider(tp).build();
      assertThat(
              TraceContextPropagation.resolvePropagator(
                  baseHttpBuilder().setOpenTelemetry(tracerOnly).build()))
          .isSameInstanceAs(W3CTraceContextPropagator.getInstance());

      OpenTelemetry customOtel =
          OpenTelemetrySdk.builder()
              .setTracerProvider(tp)
              .setPropagators(ContextPropagators.create(CUSTOM_PROPAGATOR))
              .build();
      assertThat(
              TraceContextPropagation.resolvePropagator(
                  baseHttpBuilder().setOpenTelemetry(customOtel).build()))
          .isSameInstanceAs(CUSTOM_PROPAGATOR);
    }

    OpenTelemetry onlyTracerNonNoop =
        new OpenTelemetry() {
          private final TracerProvider tracerProvider = mock(TracerProvider.class);

          @Override
          public TracerProvider getTracerProvider() {
            return tracerProvider;
          }

          @Override
          public ContextPropagators getPropagators() {
            return ContextPropagators.noop();
          }
        };
    OpenTelemetry onlyMeterNonNoop =
        new OpenTelemetry() {
          private final MeterProvider meterProvider = mock(MeterProvider.class);

          @Override
          public TracerProvider getTracerProvider() {
            return TracerProvider.noop();
          }

          @Override
          public MeterProvider getMeterProvider() {
            return meterProvider;
          }

          @Override
          public ContextPropagators getPropagators() {
            return ContextPropagators.noop();
          }
        };
    OpenTelemetry onlyLogsNonNoop =
        new OpenTelemetry() {
          private final LoggerProvider loggerProvider = mock(LoggerProvider.class);

          @Override
          public TracerProvider getTracerProvider() {
            return TracerProvider.noop();
          }

          @Override
          public LoggerProvider getLogsBridge() {
            return loggerProvider;
          }

          @Override
          public ContextPropagators getPropagators() {
            return ContextPropagators.noop();
          }
        };
    for (OpenTelemetry partialOtel :
        ImmutableList.of(onlyTracerNonNoop, onlyMeterNonNoop, onlyLogsNonNoop)) {
      assertThat(
              TraceContextPropagation.resolvePropagator(
                  baseHttpBuilder().setOpenTelemetry(partialOtel).build()))
          .isSameInstanceAs(W3CTraceContextPropagator.getInstance());
    }
  }

  @Test
  public void optionsSerialization_customOtelFailsClosedWhileDefaultStaysW3c() throws Exception {
    HttpStorageOptions defaultHttp = roundTripSerialize(baseHttpBuilder().build());
    assertThat(TraceContextPropagation.resolvePropagator(defaultHttp))
        .isSameInstanceAs(W3CTraceContextPropagator.getInstance());
    HttpStorageOptions customHttp =
        roundTripSerialize(baseHttpBuilder().setOpenTelemetry(CUSTOM_PROPAGATOR_OTEL).build());
    assertThat(TraceContextPropagation.resolvePropagator(customHttp))
        .isSameInstanceAs(TextMapPropagator.noop());

    GrpcStorageOptions defaultGrpc = roundTripSerialize(baseGrpcBuilder("127.0.0.1:1").build());
    assertThat(TraceContextPropagation.resolvePropagator(defaultGrpc))
        .isSameInstanceAs(W3CTraceContextPropagator.getInstance());
    GrpcStorageOptions customGrpc =
        roundTripSerialize(
            baseGrpcBuilder("127.0.0.1:1").setOpenTelemetry(CUSTOM_PROPAGATOR_OTEL).build());
    assertThat(TraceContextPropagation.resolvePropagator(customGrpc))
        .isSameInstanceAs(TextMapPropagator.noop());
  }

  @Test
  public void wrapHelpers_returnDelegateUnchangedForNoop() {
    assertThat(
            TraceContextPropagation.wrapGrpcInterceptorProvider(
                null, TextMapPropagator.noop(), ImmutableSet.of()))
        .isNull();
    GrpcInterceptorProvider customDelegate = ImmutableList::of;
    assertThat(
            TraceContextPropagation.wrapGrpcInterceptorProvider(
                customDelegate, TextMapPropagator.noop(), ImmutableSet.of()))
        .isSameInstanceAs(customDelegate);
    assertThat(TraceContextPropagation.wrapHttpInitializer(null, TextMapPropagator.noop()))
        .isNull();
    HttpRequestInitializer customInitializer = request -> {};
    assertThat(
            TraceContextPropagation.wrapHttpInitializer(
                customInitializer, TextMapPropagator.noop()))
        .isSameInstanceAs(customInitializer);
  }

  @Test
  public void headerNames_normalizesAndSkipsInvalidEntries() {
    assertThat(TraceContextPropagation.headerNames(null)).isEmpty();
    assertThat(TraceContextPropagation.headerNames(() -> null)).isEmpty();
    Map<String, String> mixed = new HashMap<>();
    mixed.put("TRACEPARENT", CUSTOM_TRACEPARENT);
    mixed.put("X-Custom-Trace", "abc");
    mixed.put("", "ignored");
    mixed.put(null, "ignored");
    mixed.put("X-Null-Value", null);
    assertThat(TraceContextPropagation.headerNames(() -> mixed))
        .containsExactly("traceparent", "x-custom-trace");
  }

  @Test
  public void optionsEqualsAndHashCode_distinguishDefaultFromExplicitNoop() {
    HttpStorageOptions defaultHttp = baseHttpBuilder().build();
    HttpStorageOptions explicitNoopHttp =
        baseHttpBuilder().setOpenTelemetry(OpenTelemetry.noop()).build();
    HttpStorageOptions rebuiltNoopHttp = explicitNoopHttp.toBuilder().build();
    assertThat(defaultHttp).isNotEqualTo(explicitNoopHttp);
    assertThat(explicitNoopHttp).isEqualTo(rebuiltNoopHttp);
    assertThat(explicitNoopHttp.hashCode()).isEqualTo(rebuiltNoopHttp.hashCode());

    GrpcStorageOptions defaultGrpc = baseGrpcBuilder("127.0.0.1:1").build();
    GrpcStorageOptions explicitNoopGrpc =
        baseGrpcBuilder("127.0.0.1:1").setOpenTelemetry(OpenTelemetry.noop()).build();
    GrpcStorageOptions rebuiltNoopGrpc = explicitNoopGrpc.toBuilder().build();
    assertThat(defaultGrpc).isNotEqualTo(explicitNoopGrpc);
    assertThat(explicitNoopGrpc).isEqualTo(rebuiltNoopGrpc);
    assertThat(explicitNoopGrpc.hashCode()).isEqualTo(rebuiltNoopGrpc.hashCode());
  }

  @Test
  public void http_defaultOptions_injectsSampledAndUnsampledAcrossEntryPoints() throws Exception {
    AuditingHttpTransport transport = auditingTransport("application/json", "{}");
    HttpStorageRpc rpc = (HttpStorageRpc) httpOptionsWithTransport(transport).build().getRpc();

    try (Scope ignored = sampledContext().makeCurrent()) {
      executeGet(rpc.getStorage().getRequestFactory(), OBJECT_URL);
      executeGet(rpc.getSignedUrlRequestFactory(), SIGNED_URL);
    }
    try (Scope ignored = unsampledContext().makeCurrent()) {
      executeGet(rpc.getStorage().getRequestFactory(), OBJECT_URL + "2");
    }
    // No active span: should not emit traceparent.
    executeGet(rpc.getStorage().getRequestFactory(), OBJECT_URL + "3");

    assertThat(headerValues(transport, "traceparent"))
        .containsExactly(EXPECTED_SAMPLED, EXPECTED_SAMPLED, EXPECTED_UNSAMPLED)
        .inOrder();
    assertThat(headerValues(transport, "tracestate"))
        .containsExactly(TRACESTATE_VALUE, TRACESTATE_VALUE);
  }

  @Test
  public void http_requestBuiltOutsideScope_injectsContextActiveAtExecution() throws Exception {
    AuditingHttpTransport transport = auditingTransport("application/json", "{}");
    HttpStorageRpc rpc = (HttpStorageRpc) httpOptionsWithTransport(transport).build().getRpc();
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
    AuditingHttpTransport transport =
        auditingTransport("multipart/mixed; boundary=END_OF_PART", "--END_OF_PART--\r\n");
    HttpStorageRpc rpc = (HttpStorageRpc) httpOptionsWithTransport(transport).build().getRpc();
    RpcBatch batch = rpc.createBatch();
    RpcBatch.Callback<StorageObject> objectCallback = noopCallback();
    RpcBatch.Callback<Void> voidCallback = noopCallback();

    // 100 gets fill batch 1; item 101 (patch) opens batch 2; item 201 (delete) opens batch 3;
    // item 301 (get) opens batch 4.
    for (int i = 0; i < 100; i++) {
      batch.addGet(
          new StorageObject().setBucket("b").setName("g1-" + i), objectCallback, ImmutableMap.of());
    }
    batch.addPatch(
        new StorageObject().setBucket("b").setName("p"), objectCallback, ImmutableMap.of());
    for (int i = 0; i < 99; i++) {
      batch.addGet(
          new StorageObject().setBucket("b").setName("g2-" + i), objectCallback, ImmutableMap.of());
    }
    batch.addDelete(
        new StorageObject().setBucket("b").setName("d"), voidCallback, ImmutableMap.of());
    for (int i = 0; i < 100; i++) {
      batch.addGet(
          new StorageObject().setBucket("b").setName("g3-" + i), objectCallback, ImmutableMap.of());
    }

    try (Scope ignored = sampledContext().makeCurrent()) {
      batch.submit();
    }

    assertThat(headerValues(transport, "traceparent"))
        .containsExactly(EXPECTED_SAMPLED, EXPECTED_SAMPLED, EXPECTED_SAMPLED, EXPECTED_SAMPLED);
    assertThat(headerValues(transport, "tracestate"))
        .containsExactly(TRACESTATE_VALUE, TRACESTATE_VALUE, TRACESTATE_VALUE, TRACESTATE_VALUE);
  }

  @Test
  public void http_batchRequest_suppressesAmbientHeadersWhenPresetInHeaderProvider() {
    AuditingHttpTransport transport =
        auditingTransport("multipart/mixed; boundary=END_OF_PART", "--END_OF_PART--\r\n");
    HttpStorageRpc rpc =
        (HttpStorageRpc)
            httpOptionsWithTransport(transport)
                .setHeaderProvider(FixedHeaderProvider.create("TRACEPARENT", CUSTOM_TRACEPARENT))
                .build()
                .getRpc();
    RpcBatch batch = rpc.createBatch();
    batch.addGet(
        new StorageObject().setBucket("b").setName("o"), noopCallback(), ImmutableMap.of());

    try (Scope ignored = sampledContext().makeCurrent()) {
      batch.submit();
    }

    assertThat(headerValues(transport, "traceparent")).isEmpty();
    assertThat(headerValues(transport, "tracestate")).isEmpty();

    AuditingHttpTransport emptyPresetTransport =
        auditingTransport("multipart/mixed; boundary=END_OF_PART", "--END_OF_PART--\r\n");
    HttpStorageRpc emptyPresetRpc =
        (HttpStorageRpc)
            httpOptionsWithTransport(emptyPresetTransport)
                .setHeaderProvider(FixedHeaderProvider.create("TRACEPARENT", ""))
                .build()
                .getRpc();
    RpcBatch emptyPresetBatch = emptyPresetRpc.createBatch();
    emptyPresetBatch.addGet(
        new StorageObject().setBucket("b").setName("o"), noopCallback(), ImmutableMap.of());
    try (Scope ignored = sampledContext().makeCurrent()) {
      emptyPresetBatch.submit();
    }
    assertThat(headerValues(emptyPresetTransport, "traceparent")).containsExactly(EXPECTED_SAMPLED);
    assertThat(headerValues(emptyPresetTransport, "tracestate")).containsExactly(TRACESTATE_VALUE);
  }

  @Test
  public void http_explicitNoop_omitsTraceHeaders() throws Exception {
    AuditingHttpTransport transport = auditingTransport("application/json", "{}");
    HttpStorageRpc rpc =
        (HttpStorageRpc)
            httpOptionsWithTransport(transport)
                .setOpenTelemetry(OpenTelemetry.noop())
                .build()
                .getRpc();
    try (Scope ignored = sampledContext().makeCurrent()) {
      executeGet(rpc.getStorage().getRequestFactory(), OBJECT_URL);
    }
    assertThat(headerValues(transport, "traceparent")).isEmpty();
    assertThat(headerValues(transport, "tracestate")).isEmpty();
  }

  @Test
  public void http_headerProviderAndPerRequestOverrides_arePreserved() throws Exception {
    AuditingHttpTransport presetTransport = auditingTransport("application/json", "{}");
    HttpStorageRpc presetRpc =
        (HttpStorageRpc)
            httpOptionsWithTransport(presetTransport)
                .setHeaderProvider(FixedHeaderProvider.create("TRACEPARENT", CUSTOM_TRACEPARENT))
                .build()
                .getRpc();
    try (Scope ignored = sampledContext().makeCurrent()) {
      executeGet(presetRpc.getStorage().getRequestFactory(), OBJECT_URL);
      executeGet(presetRpc.getSignedUrlRequestFactory(), SIGNED_URL);
    }
    assertThat(headerValues(presetTransport, "traceparent"))
        .containsExactly(CUSTOM_TRACEPARENT, CUSTOM_TRACEPARENT);
    assertThat(headerValues(presetTransport, "tracestate")).isEmpty();

    AuditingHttpTransport perRequestTransport = auditingTransport("application/json", "{}");
    HttpStorageRpc plainRpc =
        (HttpStorageRpc) httpOptionsWithTransport(perRequestTransport).build().getRpc();
    try (Scope ignored = sampledContext().makeCurrent()) {
      HttpRequest signedReq =
          plainRpc.getSignedUrlRequestFactory().buildGetRequest(new GenericUrl(SIGNED_URL));
      signedReq.getHeaders().set("Traceparent", CUSTOM_TRACEPARENT);
      signedReq.execute().ignore();
    }
    assertThat(headerValues(perRequestTransport, "traceparent"))
        .containsExactly(CUSTOM_TRACEPARENT);
    assertThat(headerValues(perRequestTransport, "tracestate")).isEmpty();
  }

  @Test
  public void http_standaloneTracestateAndEmptyOrCollectionHeaders_handledPerKey()
      throws Exception {
    AuditingHttpTransport standaloneTransport = auditingTransport("application/json", "{}");
    HttpStorageRpc standaloneRpc =
        (HttpStorageRpc) httpOptionsWithTransport(standaloneTransport).build().getRpc();
    try (Scope ignored = sampledContext().makeCurrent()) {
      HttpRequest req =
          standaloneRpc
              .getStorage()
              .getRequestFactory()
              .buildGetRequest(new GenericUrl(OBJECT_URL));
      req.getHeaders().set("tracestate", CUSTOM_TRACESTATE);
      req.execute().ignore();
    }
    assertThat(headerValues(standaloneTransport, "traceparent")).containsExactly(EXPECTED_SAMPLED);
    assertThat(headerValues(standaloneTransport, "tracestate")).containsExactly(CUSTOM_TRACESTATE);

    AuditingHttpTransport emptyAndListTransport = auditingTransport("application/json", "{}");
    HttpStorageRpc emptyAndListRpc =
        (HttpStorageRpc) httpOptionsWithTransport(emptyAndListTransport).build().getRpc();
    List<Object> emptyValues = ImmutableList.of("", ImmutableList.of(), ImmutableList.of(""));
    try (Scope ignored = sampledContext().makeCurrent()) {
      for (Object emptyValue : emptyValues) {
        HttpRequest req =
            emptyAndListRpc
                .getStorage()
                .getRequestFactory()
                .buildGetRequest(new GenericUrl(OBJECT_URL));
        req.getHeaders().set("traceparent", emptyValue);
        req.execute().ignore();
      }
      HttpRequest populatedListReq =
          emptyAndListRpc
              .getStorage()
              .getRequestFactory()
              .buildGetRequest(new GenericUrl(OBJECT_URL));
      populatedListReq.getHeaders().set("traceparent", ImmutableList.of(CUSTOM_TRACEPARENT));
      populatedListReq.execute().ignore();
    }
    assertThat(headerValues(emptyAndListTransport, "traceparent"))
        .containsExactly(EXPECTED_SAMPLED, EXPECTED_SAMPLED, EXPECTED_SAMPLED, CUSTOM_TRACEPARENT)
        .inOrder();
    assertThat(headerValues(emptyAndListTransport, "tracestate"))
        .containsExactly(TRACESTATE_VALUE, TRACESTATE_VALUE, TRACESTATE_VALUE);
  }

  @Test
  public void http_customPropagator_skipsEmptyKeysAndPreservesExistingHeader() throws Exception {
    AuditingHttpTransport transport = auditingTransport("application/json", "{}");
    HttpStorageRpc rpc =
        (HttpStorageRpc)
            httpOptionsWithTransport(transport)
                .setOpenTelemetry(CUSTOM_PROPAGATOR_OTEL)
                .build()
                .getRpc();
    try (Scope ignored = sampledContext().makeCurrent()) {
      executeGet(rpc.getStorage().getRequestFactory(), OBJECT_URL);
      HttpRequest presetReq =
          rpc.getStorage().getRequestFactory().buildGetRequest(new GenericUrl(OBJECT_URL));
      presetReq.getHeaders().set("x-custom-trace", "preset-value");
      presetReq.execute().ignore();
    }
    assertThat(headerValues(transport, "traceparent")).isEmpty();
    assertThat(headerValues(transport, "")).isEmpty();
    assertThat(headerValues(transport, "X-Custom-Trace"))
        .containsExactly(TRACE_ID, "preset-value")
        .inOrder();
  }

  @Test
  public void http_compositePropagatorWithBaggage_omitsBaggageHeader() throws Exception {
    AuditingHttpTransport transport = auditingTransport("application/json", "{}");
    HttpStorageRpc rpc =
        (HttpStorageRpc)
            httpOptionsWithTransport(transport)
                .setOpenTelemetry(COMPOSITE_BAGGAGE_OTEL)
                .build()
                .getRpc();
    Context withBaggage = sampledContext().with(Baggage.builder().put("secret", "value").build());
    try (Scope ignored = withBaggage.makeCurrent()) {
      executeGet(rpc.getStorage().getRequestFactory(), OBJECT_URL);
      executeGet(rpc.getSignedUrlRequestFactory(), SIGNED_URL);
    }
    assertThat(headerValues(transport, "traceparent"))
        .containsExactly(EXPECTED_SAMPLED, EXPECTED_SAMPLED);
    assertThat(headerValues(transport, "baggage")).isEmpty();
  }

  @Test
  public void http_withTracerOnlyOpenTelemetry_propagatesDecoratorSpan() throws Exception {
    AuditingHttpTransport transport =
        auditingTransport("application/json", "{\"bucket\":\"b\",\"name\":\"o\"}");
    InMemorySpanExporter exporter = InMemorySpanExporter.create();
    try (SdkTracerProvider tp =
        SdkTracerProvider.builder()
            .addSpanProcessor(SimpleSpanProcessor.create(exporter))
            .build()) {
      try (Storage storage =
          httpOptionsWithTransport(transport)
              .setOpenTelemetry(OpenTelemetrySdk.builder().setTracerProvider(tp).build())
              .build()
              .getService()) {
        Blob blob = storage.get("b", "o");
        assertThat(blob).isNotNull();
      }
      List<SpanData> spans = exporter.getFinishedSpanItems();
      assertThat(spans).hasSize(1);
      SpanContext sc = spans.get(0).getSpanContext();
      assertThat(sc.isSampled()).isTrue();
      String expected =
          String.format("00-%s-%s-%s", sc.getTraceId(), sc.getSpanId(), sc.getTraceFlags().asHex());
      assertThat(headerValues(transport, "traceparent")).containsExactly(expected);
    }
  }

  @Test
  public void grpc_defaultOptions_propagatesActiveSpanWithoutMutatingGetter() throws Exception {
    GrpcStorageOptions defaultOpts = baseGrpcBuilder(grpcEndpoint).build();
    GrpcInterceptorProvider originalProvider = defaultOpts.getGrpcInterceptorProvider();
    try (Scope ignored = sampledContext().makeCurrent()) {
      invokeGetObject(defaultOpts);
    }
    assertThat(defaultOpts.getGrpcInterceptorProvider()).isSameInstanceAs(originalProvider);
    Metadata headers = capturedMetadata.get(0);
    assertThat(headers.getAll(TraceContextPropagation.TRACEPARENT_KEY))
        .containsExactly(EXPECTED_SAMPLED);
    assertThat(headers.getAll(TraceContextPropagation.TRACESTATE_KEY))
        .containsExactly(TRACESTATE_VALUE);
  }

  @Test
  public void grpc_unsampledAndAbsentSpan() throws Exception {
    GrpcStorageOptions defaultOpts = baseGrpcBuilder(grpcEndpoint).build();
    try (Scope ignored = unsampledContext().makeCurrent()) {
      invokeGetObject(defaultOpts);
    }
    invokeGetObject(defaultOpts);

    Metadata unsampled = capturedMetadata.get(0);
    assertThat(unsampled.getAll(TraceContextPropagation.TRACEPARENT_KEY))
        .containsExactly(EXPECTED_UNSAMPLED);
    assertThat(unsampled.containsKey(TraceContextPropagation.TRACESTATE_KEY)).isFalse();

    Metadata absent = capturedMetadata.get(1);
    assertThat(absent.containsKey(TraceContextPropagation.TRACEPARENT_KEY)).isFalse();
    assertThat(absent.containsKey(TraceContextPropagation.TRACESTATE_KEY)).isFalse();
  }

  @Test
  public void grpc_explicitNoop_omitsTraceHeaders() throws Exception {
    GrpcStorageOptions noopOpts =
        baseGrpcBuilder(grpcEndpoint).setOpenTelemetry(OpenTelemetry.noop()).build();
    try (Scope ignored = sampledContext().makeCurrent()) {
      invokeGetObject(noopOpts);
    }
    Metadata headers = capturedMetadata.get(0);
    assertThat(headers.containsKey(TraceContextPropagation.TRACEPARENT_KEY)).isFalse();
    assertThat(headers.containsKey(TraceContextPropagation.TRACESTATE_KEY)).isFalse();
  }

  @Test
  public void grpc_headerProviderHeaders_arePreserved() throws Exception {
    GrpcStorageOptions traceparentOpts =
        baseGrpcBuilder(grpcEndpoint)
            .setHeaderProvider(FixedHeaderProvider.create("TRACEPARENT", CUSTOM_TRACEPARENT))
            .build();
    try (Scope ignored = sampledContext().makeCurrent()) {
      invokeGetObject(traceparentOpts);
    }
    Metadata fromTraceparent = capturedMetadata.get(0);
    assertThat(fromTraceparent.getAll(TraceContextPropagation.TRACEPARENT_KEY))
        .containsExactly(CUSTOM_TRACEPARENT);
    assertThat(fromTraceparent.containsKey(TraceContextPropagation.TRACESTATE_KEY)).isFalse();

    GrpcStorageOptions customOpts =
        baseGrpcBuilder(grpcEndpoint)
            .setOpenTelemetry(CUSTOM_PROPAGATOR_OTEL)
            .setHeaderProvider(FixedHeaderProvider.create("X-Custom-Trace", "preset-value"))
            .build();
    try (Scope ignored = sampledContext().makeCurrent()) {
      invokeGetObject(customOpts);
    }
    Metadata fromCustom = capturedMetadata.get(1);
    assertThat(fromCustom.containsKey(TraceContextPropagation.TRACEPARENT_KEY)).isFalse();
    assertThat(fromCustom.getAll(CUSTOM_TRACE_KEY)).containsExactly("preset-value");

    GrpcStorageOptions tracestateOpts =
        baseGrpcBuilder(grpcEndpoint)
            .setHeaderProvider(FixedHeaderProvider.create("tracestate", CUSTOM_TRACESTATE))
            .build();
    try (Scope ignored = sampledContext().makeCurrent()) {
      invokeGetObject(tracestateOpts);
    }
    Metadata fromTracestate = capturedMetadata.get(2);
    assertThat(fromTracestate.getAll(TraceContextPropagation.TRACEPARENT_KEY))
        .containsExactly(EXPECTED_SAMPLED);
    assertThat(fromTracestate.getAll(TraceContextPropagation.TRACESTATE_KEY))
        .containsExactly(CUSTOM_TRACESTATE);
  }

  @Test
  public void grpc_wrapInterceptorProvider_suppressesMixedCasePresetTraceparent() {
    GrpcInterceptorProvider provider =
        TraceContextPropagation.wrapGrpcInterceptorProvider(
            null, W3CTraceContextPropagator.getInstance(), ImmutableSet.of("TRACEPARENT"));
    assertThat(provider).isNotNull();
    ClientInterceptor interceptor = provider.getInterceptors().get(0);
    Channel noopChannel =
        new Channel() {
          @Override
          public <ReqT, RespT> ClientCall<ReqT, RespT> newCall(
              MethodDescriptor<ReqT, RespT> methodDescriptor, CallOptions callOptions) {
            return new ClientCall<ReqT, RespT>() {
              @Override
              public void start(Listener<RespT> responseListener, Metadata headers) {}

              @Override
              public void request(int numMessages) {}

              @Override
              public void cancel(String message, Throwable cause) {}

              @Override
              public void halfClose() {}

              @Override
              public void sendMessage(ReqT message) {}
            };
          }

          @Override
          public String authority() {
            return "localhost";
          }
        };
    Metadata metadata = new Metadata();
    try (Scope ignored = sampledContext().makeCurrent()) {
      ClientCall<GetObjectRequest, com.google.storage.v2.Object> call =
          interceptor.interceptCall(
              StorageGrpc.getGetObjectMethod(), CallOptions.DEFAULT, noopChannel);
      call.start(new ClientCall.Listener<com.google.storage.v2.Object>() {}, metadata);
    }
    assertThat(metadata.containsKey(TraceContextPropagation.TRACEPARENT_KEY)).isFalse();
    assertThat(metadata.containsKey(TraceContextPropagation.TRACESTATE_KEY)).isFalse();
  }

  @Test
  public void grpc_callerInterceptorOverrides_arePreservedPerKey() throws Exception {
    GrpcStorageOptions traceparentOpts =
        baseGrpcBuilder(grpcEndpoint)
            .setGrpcInterceptorProvider(
                () ->
                    ImmutableList.of(
                        headerPuttingInterceptor(
                            TraceContextPropagation.TRACEPARENT_KEY, CUSTOM_TRACEPARENT)))
            .build();
    try (Scope ignored = sampledContext().makeCurrent()) {
      invokeGetObject(traceparentOpts);
    }
    Metadata fromTraceparent = capturedMetadata.get(0);
    assertThat(fromTraceparent.getAll(TraceContextPropagation.TRACEPARENT_KEY))
        .containsExactly(CUSTOM_TRACEPARENT);
    assertThat(fromTraceparent.containsKey(TraceContextPropagation.TRACESTATE_KEY)).isFalse();

    GrpcStorageOptions tracestateOpts =
        baseGrpcBuilder(grpcEndpoint)
            .setGrpcInterceptorProvider(
                () ->
                    ImmutableList.of(
                        headerPuttingInterceptor(
                            TraceContextPropagation.TRACESTATE_KEY, CUSTOM_TRACESTATE)))
            .build();
    try (Scope ignored = sampledContext().makeCurrent()) {
      invokeGetObject(tracestateOpts);
    }
    Metadata fromTracestate = capturedMetadata.get(1);
    assertThat(fromTracestate.getAll(TraceContextPropagation.TRACEPARENT_KEY))
        .containsExactly(EXPECTED_SAMPLED);
    assertThat(fromTracestate.getAll(TraceContextPropagation.TRACESTATE_KEY))
        .containsExactly(CUSTOM_TRACESTATE);

    GrpcStorageOptions customOpts =
        baseGrpcBuilder(grpcEndpoint)
            .setOpenTelemetry(CUSTOM_PROPAGATOR_OTEL)
            .setGrpcInterceptorProvider(
                () ->
                    ImmutableList.of(headerPuttingInterceptor(CUSTOM_TRACE_KEY, "interceptor-val")))
            .build();
    try (Scope ignored = sampledContext().makeCurrent()) {
      invokeGetObject(customOpts);
    }
    Metadata fromCustom = capturedMetadata.get(2);
    assertThat(fromCustom.getAll(CUSTOM_TRACE_KEY)).containsExactly("interceptor-val");
  }

  @Test
  public void grpc_callerInterceptorChildSpan_isCaptured() throws Exception {
    Context innerContext =
        contextWithSpan(OTHER_SPAN_ID, TraceFlags.getSampled(), TraceState.getDefault());
    ClientInterceptor spanInterceptor =
        new ClientInterceptor() {
          @Override
          public <ReqT, RespT> ClientCall<ReqT, RespT> interceptCall(
              MethodDescriptor<ReqT, RespT> method, CallOptions callOptions, Channel next) {
            try (Scope ignored = innerContext.makeCurrent()) {
              return next.newCall(method, callOptions);
            }
          }
        };
    GrpcStorageOptions spanOpts =
        baseGrpcBuilder(grpcEndpoint)
            .setGrpcInterceptorProvider(() -> ImmutableList.of(spanInterceptor))
            .build();
    try (Scope ignored = sampledContext().makeCurrent()) {
      invokeGetObject(spanOpts);
    }
    assertThat(capturedMetadata.get(0).getAll(TraceContextPropagation.TRACEPARENT_KEY))
        .containsExactly("00-" + TRACE_ID + "-" + OTHER_SPAN_ID + "-01");
  }

  @Test
  public void grpc_customPropagator_lowercasesAsciiAndSkipsUnsupportedKeys() throws Exception {
    TextMapPropagator invalidKeyPropagator =
        new TextMapPropagator() {
          @Override
          public Collection<String> fields() {
            return Collections.singletonList("bad key");
          }

          @Override
          public <C> void inject(Context context, C carrier, TextMapSetter<C> setter) {
            setter.set(carrier, "bad key", "ignored");
            setter.set(carrier, ":authority", "ignored");
          }

          @Override
          public <C> Context extract(Context context, C carrier, TextMapGetter<C> getter) {
            return context;
          }
        };
    OpenTelemetry otel =
        OpenTelemetry.propagating(
            ContextPropagators.create(
                TextMapPropagator.composite(CUSTOM_PROPAGATOR, invalidKeyPropagator)));
    GrpcStorageOptions customPropOpts =
        baseGrpcBuilder(grpcEndpoint).setOpenTelemetry(otel).build();
    try (Scope ignored = sampledContext().makeCurrent()) {
      invokeGetObject(customPropOpts);
    }
    Metadata headers = capturedMetadata.get(0);
    assertThat(headers.containsKey(TraceContextPropagation.TRACEPARENT_KEY)).isFalse();
    assertThat(headers.getAll(CUSTOM_TRACE_KEY)).containsExactly(TRACE_ID);
    assertThat(headers.keys()).doesNotContain("ignored-bin");
    assertThat(headers.keys()).doesNotContain("bad key");
    assertThat(headers.keys()).doesNotContain("");
  }

  @Test
  public void grpc_compositePropagatorWithBaggage_omitsBaggageHeader() throws Exception {
    GrpcStorageOptions opts =
        baseGrpcBuilder(grpcEndpoint).setOpenTelemetry(COMPOSITE_BAGGAGE_OTEL).build();
    Context withBaggage = sampledContext().with(Baggage.builder().put("secret", "value").build());
    try (Scope ignored = withBaggage.makeCurrent()) {
      invokeGetObject(opts);
    }
    Metadata headers = capturedMetadata.get(0);
    assertThat(headers.getAll(TraceContextPropagation.TRACEPARENT_KEY))
        .containsExactly(EXPECTED_SAMPLED);
    assertThat(headers.containsKey(BAGGAGE_KEY)).isFalse();
  }

  @Test
  public void grpc_withTracerOnlyOpenTelemetry_propagatesDecoratorSpan() throws Exception {
    InMemorySpanExporter exporter = InMemorySpanExporter.create();
    try (SdkTracerProvider tp =
        SdkTracerProvider.builder()
            .addSpanProcessor(SimpleSpanProcessor.create(exporter))
            .build()) {
      try (Storage storage =
          baseGrpcBuilder(grpcEndpoint)
              .setOpenTelemetry(OpenTelemetrySdk.builder().setTracerProvider(tp).build())
              .build()
              .getService()) {
        Blob blob = storage.get("b", "o");
        assertThat(blob).isNotNull();
      }
      List<SpanData> spans = exporter.getFinishedSpanItems();
      assertThat(spans).hasSize(1);
      SpanContext sc = spans.get(0).getSpanContext();
      assertThat(sc.isSampled()).isTrue();
      String expected =
          String.format("00-%s-%s-%s", sc.getTraceId(), sc.getSpanId(), sc.getTraceFlags().asHex());
      assertThat(capturedMetadata.get(0).getAll(TraceContextPropagation.TRACEPARENT_KEY))
          .containsExactly(expected);
    }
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

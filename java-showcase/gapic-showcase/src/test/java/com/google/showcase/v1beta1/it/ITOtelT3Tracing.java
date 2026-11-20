/*
 * Copyright 2026 Google LLC
 *
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions are
 * met:
 *
 *     * Redistributions of source code must retain the above copyright
 * notice, this list of conditions and the following disclaimer.
 *     * Redistributions in binary form must reproduce the above
 * copyright notice, this list of conditions and the following disclaimer
 * in the documentation and/or other materials provided with the
 * distribution.
 *     * Neither the name of Google LLC nor the names of its
 * contributors may be used to endorse or promote products derived from
 * this software without specific prior written permission.
 *
 * THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS
 * "AS IS" AND ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT
 * LIMITED TO, THE IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR
 * A PARTICULAR PURPOSE ARE DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT
 * OWNER OR CONTRIBUTORS BE LIABLE FOR ANY DIRECT, INDIRECT, INCIDENTAL,
 * SPECIAL, EXEMPLARY, OR CONSEQUENTIAL DAMAGES (INCLUDING, BUT NOT
 * LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR SERVICES; LOSS OF USE,
 * DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER CAUSED AND ON ANY
 * THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY, OR TORT
 * (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE
 * OF THIS SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
 */

package com.google.showcase.v1beta1.it;

import static com.google.common.truth.Truth.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.gax.core.NoCredentialsProvider;
import com.google.api.gax.rpc.DeadlineExceededException;
import com.google.api.gax.rpc.InvalidArgumentException;
import com.google.api.gax.tracing.BaseApiTracerFactory;
import com.google.api.gax.tracing.ObservabilityAttributes;
import com.google.api.gax.tracing.OpenTelemetryTracingFactory;
import com.google.rpc.Code;
import com.google.rpc.Status;
import com.google.showcase.v1beta1.BlockRequest;
import com.google.showcase.v1beta1.BlockResponse;
import com.google.showcase.v1beta1.EchoClient;
import com.google.showcase.v1beta1.EchoRequest;
import com.google.showcase.v1beta1.EchoSettings;
import com.google.showcase.v1beta1.it.util.TestClientInitializer;
import com.google.showcase.v1beta1.stub.EchoStub;
import com.google.showcase.v1beta1.stub.EchoStubSettings;
import io.grpc.ManagedChannelBuilder;
import io.opentelemetry.api.GlobalOpenTelemetry;
import io.opentelemetry.api.common.AttributeKey;
import io.opentelemetry.api.trace.Span;
import io.opentelemetry.api.trace.SpanKind;
import io.opentelemetry.api.trace.StatusCode;
import io.opentelemetry.api.trace.Tracer;
import io.opentelemetry.context.Scope;
import io.opentelemetry.sdk.OpenTelemetrySdk;
import io.opentelemetry.sdk.testing.exporter.InMemorySpanExporter;
import io.opentelemetry.sdk.trace.SdkTracerProvider;
import io.opentelemetry.sdk.trace.data.SpanData;
import io.opentelemetry.sdk.trace.export.SimpleSpanProcessor;
import java.io.IOException;
import java.time.Duration;
import java.util.List;
import java.util.stream.Collectors;
import org.awaitility.Awaitility;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Integration tests for Feature 1 (F1.1–F1.8): Client-level T3 tracing across HTTP and gRPC.
 *
 * <p>T3 is the logical client-operation trace span ({@link SpanKind#INTERNAL}) covering an entire
 * RPC across retries, T4 is the per-attempt network span ({@link SpanKind#CLIENT}), and APP is the
 * caller application span enclosing the RPC.
 */
class ITOtelT3Tracing {
  private static final String SHOWCASE_SERVER_ADDRESS = "localhost";
  private static final long SHOWCASE_SERVER_PORT = 7469L;
  private static final String SHOWCASE_SERVICE_NAME = "showcase";
  private static final String SHOWCASE_URL_DOMAIN = "showcase.googleapis.com";
  private static final String SHOWCASE_REPO = "googleapis/google-cloud-java";
  private static final String SHOWCASE_INSTRUMENTATION_SCOPE = "com.google.cloud:gapic-showcase";
  private static final String ECHO_T3_SPAN_NAME = "google.showcase.v1beta1.Echo.Echo";
  private static final String ECHO_RPC_METHOD = "google.showcase.v1beta1.Echo/Echo";
  private static final String BLOCK_T3_SPAN_NAME = "google.showcase.v1beta1.Echo.Block";
  private static final String BLOCK_RPC_METHOD = "google.showcase.v1beta1.Echo/Block";
  private static final String SERVER_FAILURE_MESSAGE = "Server-side failure message";

  private static final AttributeKey<String> RPC_SYSTEM_KEY =
      AttributeKey.stringKey(ObservabilityAttributes.RPC_SYSTEM_NAME_ATTRIBUTE);
  private static final AttributeKey<String> RPC_METHOD_KEY =
      AttributeKey.stringKey(ObservabilityAttributes.GRPC_RPC_METHOD_ATTRIBUTE);
  private static final AttributeKey<String> RPC_RESPONSE_STATUS_KEY =
      AttributeKey.stringKey(ObservabilityAttributes.RPC_RESPONSE_STATUS_ATTRIBUTE);
  private static final AttributeKey<String> SERVER_ADDRESS_KEY =
      AttributeKey.stringKey(ObservabilityAttributes.SERVER_ADDRESS_ATTRIBUTE);
  private static final AttributeKey<Long> SERVER_PORT_KEY =
      AttributeKey.longKey(ObservabilityAttributes.SERVER_PORT_ATTRIBUTE);
  private static final AttributeKey<String> URL_DOMAIN_KEY =
      AttributeKey.stringKey(ObservabilityAttributes.URL_DOMAIN_ATTRIBUTE);
  private static final AttributeKey<String> GCP_CLIENT_SERVICE_KEY =
      AttributeKey.stringKey(ObservabilityAttributes.GCP_CLIENT_SERVICE_ATTRIBUTE);
  private static final AttributeKey<String> GCP_CLIENT_REPO_KEY =
      AttributeKey.stringKey(ObservabilityAttributes.REPO_ATTRIBUTE);
  private static final AttributeKey<Long> HTTP_RESPONSE_STATUS_KEY =
      AttributeKey.longKey(ObservabilityAttributes.HTTP_RESPONSE_STATUS_ATTRIBUTE);
  private static final AttributeKey<String> HTTP_URL_TEMPLATE_KEY =
      AttributeKey.stringKey(ObservabilityAttributes.HTTP_URL_TEMPLATE_ATTRIBUTE);
  private static final AttributeKey<String> STATUS_MESSAGE_KEY =
      AttributeKey.stringKey(ObservabilityAttributes.STATUS_MESSAGE_ATTRIBUTE);
  private static final AttributeKey<String> ERROR_TYPE_KEY =
      AttributeKey.stringKey(ObservabilityAttributes.ERROR_TYPE_ATTRIBUTE);

  private InMemorySpanExporter spanExporter;
  private OpenTelemetrySdk openTelemetrySdk;
  private Tracer tracer;

  @BeforeEach
  void setUp() {
    GlobalOpenTelemetry.resetForTest();
    spanExporter = InMemorySpanExporter.create();
    SdkTracerProvider tracerProvider =
        SdkTracerProvider.builder()
            .addSpanProcessor(SimpleSpanProcessor.create(spanExporter))
            .build();
    openTelemetrySdk =
        OpenTelemetrySdk.builder().setTracerProvider(tracerProvider).buildAndRegisterGlobal();
    tracer = openTelemetrySdk.getTracer("it-otel-t3-tracing-test");
  }

  @AfterEach
  void tearDown() {
    if (openTelemetrySdk != null) {
      openTelemetrySdk.close();
    }
    GlobalOpenTelemetry.resetForTest();
  }

  // F1.1: HTTP no traces emitted unless enabled.
  @Test
  void testTracingDisabled_httpjson() throws Exception {
    EchoSettings settings = createDefaultEchoSettings(true);
    assertThat(settings.getStubSettings().getTracerFactory())
        .isInstanceOf(BaseApiTracerFactory.class);

    try (EchoClient client = EchoClient.create(settings)) {
      Span appSpan = tracer.spanBuilder("app-f1-1").startSpan();
      try (Scope scope = appSpan.makeCurrent()) {
        client.echo(EchoRequest.newBuilder().setContent("test-f1-1").build());
      } finally {
        appSpan.end();
      }

      List<SpanData> spans = waitAndCollectSpans(1);
      assertThat(spans).hasSize(1);
      assertThat(spans.get(0).getSpanId()).isEqualTo(appSpan.getSpanContext().getSpanId());
    }
  }

  // F1.2: HTTP T3 success case name and attributes conform to requirements.
  @Test
  void testT3Success_httpjson() throws Exception {
    OpenTelemetryTracingFactory tracingFactory = new OpenTelemetryTracingFactory(openTelemetrySdk);

    try (EchoClient client =
        TestClientInitializer.createHttpJsonEchoClientOpentelemetry(tracingFactory)) {
      Span appSpan = tracer.spanBuilder("app-f1-2").startSpan();
      try (Scope scope = appSpan.makeCurrent()) {
        client.echo(EchoRequest.newBuilder().setContent("test-f1-2").build());
      } finally {
        appSpan.end();
      }

      List<SpanData> spans = waitAndCollectSpans(3);
      assertThat(spans).hasSize(3);
      SpanData t3Span = findSingleT3Span(spans, appSpan);

      assertBaseT3Attributes(t3Span, appSpan, ECHO_T3_SPAN_NAME, "http", ECHO_RPC_METHOD);
      assertThat(t3Span.getStatus().getStatusCode()).isEqualTo(StatusCode.UNSET);
      assertThat(t3Span.getAttributes().get(HTTP_RESPONSE_STATUS_KEY)).isEqualTo(200L);
      assertThat(t3Span.getAttributes().get(RPC_RESPONSE_STATUS_KEY)).isEqualTo("OK");
      assertThat(t3Span.getAttributes().get(HTTP_URL_TEMPLATE_KEY)).isEqualTo("v1beta1/echo:echo");
      assertThat(t3Span.getAttributes().get(ERROR_TYPE_KEY)).isNull();
    }
  }

  // F1.3: HTTP T3 server failures case name and attributes conform to requirements.
  @Test
  void testT3ServerFailure_httpjson() throws Exception {
    OpenTelemetryTracingFactory tracingFactory = new OpenTelemetryTracingFactory(openTelemetrySdk);

    try (EchoClient client =
        TestClientInitializer.createHttpJsonEchoClientOpentelemetry(tracingFactory)) {
      EchoRequest request =
          EchoRequest.newBuilder()
              .setError(
                  Status.newBuilder()
                      .setCode(Code.INVALID_ARGUMENT.getNumber())
                      .setMessage(SERVER_FAILURE_MESSAGE)
                      .build())
              .build();

      Span appSpan = tracer.spanBuilder("app-f1-3").startSpan();
      try (Scope scope = appSpan.makeCurrent()) {
        assertThrows(InvalidArgumentException.class, () -> client.echo(request));
      } finally {
        appSpan.end();
      }

      List<SpanData> spans = waitAndCollectSpans(3);
      assertThat(spans).hasSize(3);
      SpanData t3Span = findSingleT3Span(spans, appSpan);

      assertBaseT3Attributes(t3Span, appSpan, ECHO_T3_SPAN_NAME, "http", ECHO_RPC_METHOD);
      assertThat(t3Span.getStatus().getStatusCode()).isEqualTo(StatusCode.ERROR);
      assertThat(t3Span.getAttributes().get(HTTP_RESPONSE_STATUS_KEY)).isEqualTo(400L);
      assertThat(t3Span.getAttributes().get(RPC_RESPONSE_STATUS_KEY)).isEqualTo("INVALID_ARGUMENT");
      assertThat(t3Span.getAttributes().get(HTTP_URL_TEMPLATE_KEY)).isEqualTo("v1beta1/echo:echo");
      assertThat(t3Span.getAttributes().get(STATUS_MESSAGE_KEY)).contains(SERVER_FAILURE_MESSAGE);
      assertThat(t3Span.getAttributes().get(ERROR_TYPE_KEY)).isEqualTo("400");
    }
  }

  // F1.4: HTTP T3 client failures case name and attributes conform to requirements.
  @Test
  void testT3ClientFailure_httpjson() throws Exception {
    OpenTelemetryTracingFactory tracingFactory = new OpenTelemetryTracingFactory(openTelemetrySdk);

    try (EchoClient client =
        createEchoClientWithBlockTimeout(true, tracingFactory, Duration.ofMillis(1000L))) {
      BlockRequest request =
          BlockRequest.newBuilder()
              .setSuccess(BlockResponse.newBuilder().setContent("content").build())
              .setResponseDelay(com.google.protobuf.Duration.newBuilder().setSeconds(5).build())
              .build();

      Span appSpan = tracer.spanBuilder("app-f1-4").startSpan();
      try (Scope scope = appSpan.makeCurrent()) {
        assertThrows(DeadlineExceededException.class, () -> client.block(request));
      } finally {
        appSpan.end();
      }

      List<SpanData> spans = waitAndCollectSpans(3);
      assertThat(spans).hasSize(3);
      SpanData t3Span = findSingleT3Span(spans, appSpan);

      assertBaseT3Attributes(t3Span, appSpan, BLOCK_T3_SPAN_NAME, "http", BLOCK_RPC_METHOD);
      assertThat(t3Span.getStatus().getStatusCode()).isEqualTo(StatusCode.ERROR);
      assertThat(t3Span.getAttributes().get(HTTP_RESPONSE_STATUS_KEY)).isNull();
      assertThat(t3Span.getAttributes().get(RPC_RESPONSE_STATUS_KEY))
          .isEqualTo("DEADLINE_EXCEEDED");
      assertThat(t3Span.getAttributes().get(HTTP_URL_TEMPLATE_KEY)).isEqualTo("v1beta1/echo:block");
      assertThat(t3Span.getAttributes().get(STATUS_MESSAGE_KEY)).isNotEmpty();
      assertThat(t3Span.getAttributes().get(ERROR_TYPE_KEY)).isEqualTo("CLIENT_TIMEOUT");
    }
  }

  // F1.5: gRPC no traces emitted unless enabled.
  @Test
  void testTracingDisabled_grpc() throws Exception {
    EchoSettings settings = createDefaultEchoSettings(false);
    assertThat(settings.getStubSettings().getTracerFactory())
        .isInstanceOf(BaseApiTracerFactory.class);

    try (EchoClient client = EchoClient.create(settings)) {
      Span appSpan = tracer.spanBuilder("app-f1-5").startSpan();
      try (Scope scope = appSpan.makeCurrent()) {
        client.echo(EchoRequest.newBuilder().setContent("test-f1-5").build());
      } finally {
        appSpan.end();
      }

      List<SpanData> spans = waitAndCollectSpans(1);
      assertThat(spans).hasSize(1);
      assertThat(spans.get(0).getSpanId()).isEqualTo(appSpan.getSpanContext().getSpanId());
    }
  }

  // F1.6: gRPC T3 success case name and attributes conform to requirements.
  @Test
  void testT3Success_grpc() throws Exception {
    OpenTelemetryTracingFactory tracingFactory = new OpenTelemetryTracingFactory(openTelemetrySdk);

    try (EchoClient client =
        TestClientInitializer.createGrpcEchoClientOpentelemetry(tracingFactory)) {
      Span appSpan = tracer.spanBuilder("app-f1-6").startSpan();
      try (Scope scope = appSpan.makeCurrent()) {
        client.echo(EchoRequest.newBuilder().setContent("test-f1-6").build());
      } finally {
        appSpan.end();
      }

      List<SpanData> spans = waitAndCollectSpans(3);
      assertThat(spans).hasSize(3);
      SpanData t3Span = findSingleT3Span(spans, appSpan);

      assertBaseT3Attributes(t3Span, appSpan, ECHO_T3_SPAN_NAME, "grpc", ECHO_RPC_METHOD);
      assertThat(t3Span.getStatus().getStatusCode()).isEqualTo(StatusCode.UNSET);
      assertThat(t3Span.getAttributes().get(RPC_RESPONSE_STATUS_KEY)).isEqualTo("OK");
      assertThat(t3Span.getAttributes().get(ERROR_TYPE_KEY)).isNull();
    }
  }

  // F1.7: gRPC T3 server failures case name and attributes conform to requirements.
  @Test
  void testT3ServerFailure_grpc() throws Exception {
    OpenTelemetryTracingFactory tracingFactory = new OpenTelemetryTracingFactory(openTelemetrySdk);

    try (EchoClient client =
        TestClientInitializer.createGrpcEchoClientOpentelemetry(tracingFactory)) {
      EchoRequest request =
          EchoRequest.newBuilder()
              .setError(
                  Status.newBuilder()
                      .setCode(Code.INVALID_ARGUMENT.getNumber())
                      .setMessage(SERVER_FAILURE_MESSAGE)
                      .build())
              .build();

      Span appSpan = tracer.spanBuilder("app-f1-7").startSpan();
      try (Scope scope = appSpan.makeCurrent()) {
        assertThrows(InvalidArgumentException.class, () -> client.echo(request));
      } finally {
        appSpan.end();
      }

      List<SpanData> spans = waitAndCollectSpans(3);
      assertThat(spans).hasSize(3);
      SpanData t3Span = findSingleT3Span(spans, appSpan);

      assertBaseT3Attributes(t3Span, appSpan, ECHO_T3_SPAN_NAME, "grpc", ECHO_RPC_METHOD);
      assertThat(t3Span.getStatus().getStatusCode()).isEqualTo(StatusCode.ERROR);
      assertThat(t3Span.getAttributes().get(RPC_RESPONSE_STATUS_KEY)).isEqualTo("INVALID_ARGUMENT");
      assertThat(t3Span.getAttributes().get(STATUS_MESSAGE_KEY)).contains(SERVER_FAILURE_MESSAGE);
      assertThat(t3Span.getAttributes().get(ERROR_TYPE_KEY)).isEqualTo("INVALID_ARGUMENT");
    }
  }

  // F1.8: gRPC T3 client failures case name and attributes conform to requirements.
  @Test
  void testT3ClientFailure_grpc() throws Exception {
    OpenTelemetryTracingFactory tracingFactory = new OpenTelemetryTracingFactory(openTelemetrySdk);

    try (EchoClient client =
        createEchoClientWithBlockTimeout(false, tracingFactory, Duration.ofMillis(1000L))) {
      BlockRequest request =
          BlockRequest.newBuilder()
              .setSuccess(BlockResponse.newBuilder().setContent("content").build())
              .setResponseDelay(com.google.protobuf.Duration.newBuilder().setSeconds(5).build())
              .build();

      Span appSpan = tracer.spanBuilder("app-f1-8").startSpan();
      try (Scope scope = appSpan.makeCurrent()) {
        assertThrows(DeadlineExceededException.class, () -> client.block(request));
      } finally {
        appSpan.end();
      }

      List<SpanData> spans = waitAndCollectSpans(3);
      assertThat(spans).hasSize(3);
      SpanData t3Span = findSingleT3Span(spans, appSpan);

      assertBaseT3Attributes(t3Span, appSpan, BLOCK_T3_SPAN_NAME, "grpc", BLOCK_RPC_METHOD);
      assertThat(t3Span.getStatus().getStatusCode()).isEqualTo(StatusCode.ERROR);
      assertThat(t3Span.getAttributes().get(RPC_RESPONSE_STATUS_KEY))
          .isEqualTo("DEADLINE_EXCEEDED");
      assertThat(t3Span.getAttributes().get(STATUS_MESSAGE_KEY)).isNotEmpty();
      assertThat(t3Span.getAttributes().get(ERROR_TYPE_KEY)).isEqualTo("CLIENT_TIMEOUT");
    }
  }

  /**
   * Finds the single T3 {@link SpanKind#INTERNAL} span (excluding the caller APP span).
   *
   * @param spans the collected spans
   * @param appSpan the enclosing caller APP span
   * @return the single T3 {@link SpanData}
   */
  private SpanData findSingleT3Span(List<SpanData> spans, Span appSpan) {
    String appSpanId = appSpan.getSpanContext().getSpanId();
    List<SpanData> t3Spans =
        spans.stream()
            .filter(s -> s.getKind() == SpanKind.INTERNAL && !s.getSpanId().equals(appSpanId))
            .collect(Collectors.toList());
    assertThat(t3Spans).hasSize(1);
    return t3Spans.get(0);
  }

  /**
   * Asserts the common T3 span metadata, parent linkage, instrumentation scope, and base
   * attributes.
   *
   * @param t3Span the T3 span to verify
   * @param appSpan the enclosing caller APP span
   * @param expectedSpanName the expected T3 span name
   * @param expectedRpcSystem the expected {@code rpc.system.name} value
   * @param expectedRpcMethod the expected {@code rpc.method} value
   */
  private void assertBaseT3Attributes(
      SpanData t3Span,
      Span appSpan,
      String expectedSpanName,
      String expectedRpcSystem,
      String expectedRpcMethod) {
    assertThat(t3Span.getKind()).isEqualTo(SpanKind.INTERNAL);
    assertThat(t3Span.getName()).isEqualTo(expectedSpanName);
    assertThat(t3Span.getTraceId()).isEqualTo(appSpan.getSpanContext().getTraceId());
    assertThat(t3Span.getParentSpanId()).isEqualTo(appSpan.getSpanContext().getSpanId());
    assertThat(t3Span.getInstrumentationScopeInfo().getName())
        .isEqualTo(SHOWCASE_INSTRUMENTATION_SCOPE);
    assertThat(t3Span.getAttributes().get(RPC_SYSTEM_KEY)).isEqualTo(expectedRpcSystem);
    assertThat(t3Span.getAttributes().get(RPC_METHOD_KEY)).isEqualTo(expectedRpcMethod);
    assertThat(t3Span.getAttributes().get(SERVER_ADDRESS_KEY)).isEqualTo(SHOWCASE_SERVER_ADDRESS);
    assertThat(t3Span.getAttributes().get(SERVER_PORT_KEY)).isEqualTo(SHOWCASE_SERVER_PORT);
    assertThat(t3Span.getAttributes().get(URL_DOMAIN_KEY)).isEqualTo(SHOWCASE_URL_DOMAIN);
    assertThat(t3Span.getAttributes().get(GCP_CLIENT_SERVICE_KEY)).isEqualTo(SHOWCASE_SERVICE_NAME);
    assertThat(t3Span.getAttributes().get(GCP_CLIENT_REPO_KEY)).isEqualTo(SHOWCASE_REPO);
  }

  /**
   * Waits until the in-memory span exporter records at least {@code minSpans} completed spans.
   *
   * @param minSpans the minimum number of spans expected
   * @return the list of completed {@link SpanData} items
   */
  private List<SpanData> waitAndCollectSpans(int minSpans) {
    Awaitility.await()
        .atMost(Duration.ofSeconds(5))
        .until(() -> spanExporter.getFinishedSpanItems().size() >= minSpans);
    return spanExporter.getFinishedSpanItems();
  }

  /**
   * Constructs default {@link EchoSettings} (without custom tracing) for the local Showcase server.
   *
   * @param isHttpJson {@code true} for HTTP/JSON transport; {@code false} for gRPC transport
   * @return the configured {@link EchoSettings}
   * @throws Exception if transport provider initialization fails
   */
  private EchoSettings createDefaultEchoSettings(boolean isHttpJson) throws Exception {
    if (isHttpJson) {
      return EchoSettings.newHttpJsonBuilder()
          .setCredentialsProvider(NoCredentialsProvider.create())
          .setTransportChannelProvider(
              EchoSettings.defaultHttpJsonTransportProviderBuilder()
                  .setHttpTransport(
                      new NetHttpTransport.Builder().doNotValidateCertificate().build())
                  .setEndpoint(TestClientInitializer.DEFAULT_HTTPJSON_ENDPOINT)
                  .build())
          .build();
    }
    return EchoSettings.newBuilder()
        .setCredentialsProvider(NoCredentialsProvider.create())
        .setTransportChannelProvider(
            EchoSettings.defaultGrpcTransportProviderBuilder()
                .setChannelConfigurator(ManagedChannelBuilder::usePlaintext)
                .build())
        .setEndpoint(TestClientInitializer.DEFAULT_GRPC_ENDPOINT)
        .build();
  }

  /**
   * Creates an {@link EchoClient} configured with OpenTelemetry tracing and a custom {@code block}
   * timeout without retries.
   *
   * @param isHttpJson {@code true} for HTTP/JSON transport; {@code false} for gRPC transport
   * @param tracingFactory the OpenTelemetry tracer factory
   * @param timeout the timeout duration for {@code block} calls
   * @return the configured {@link EchoClient}
   * @throws Exception if client initialization fails
   */
  private EchoClient createEchoClientWithBlockTimeout(
      boolean isHttpJson, OpenTelemetryTracingFactory tracingFactory, Duration timeout)
      throws Exception {
    EchoSettings settings = createDefaultEchoSettings(isHttpJson);
    EchoStubSettings.Builder builder =
        (EchoStubSettings.Builder) settings.getStubSettings().toBuilder();
    builder.setTracerFactory(tracingFactory);
    builder.blockSettings().setSimpleTimeoutNoRetriesDuration(timeout);
    EchoStub stub = new ExtendedEchoStubSettings(builder).createStub();
    return EchoClient.create(stub);
  }

  /** Extended {@link EchoStubSettings} that overrides {@link #getServiceName()} for testing. */
  private static class ExtendedEchoStubSettings extends EchoStubSettings {
    /**
     * Constructs settings wrapping the specified builder.
     *
     * @param builder the settings builder
     * @throws IOException if base settings construction fails
     */
    protected ExtendedEchoStubSettings(EchoStubSettings.Builder builder) throws IOException {
      super(builder);
    }

    @Override
    public String getServiceName() {
      return SHOWCASE_SERVICE_NAME;
    }
  }
}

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
import static com.google.showcase.v1beta1.it.util.OtelTestHelper.ERROR_TYPE_KEY;
import static com.google.showcase.v1beta1.it.util.OtelTestHelper.GRPC_RESEND_COUNT_KEY;
import static com.google.showcase.v1beta1.it.util.OtelTestHelper.HTTP_RESEND_COUNT_KEY;
import static com.google.showcase.v1beta1.it.util.OtelTestHelper.HTTP_RESPONSE_STATUS_KEY;
import static com.google.showcase.v1beta1.it.util.OtelTestHelper.HTTP_URL_TEMPLATE_KEY;
import static com.google.showcase.v1beta1.it.util.OtelTestHelper.RPC_RESPONSE_STATUS_KEY;
import static com.google.showcase.v1beta1.it.util.OtelTestHelper.SHOWCASE_SERVICE_NAME;
import static com.google.showcase.v1beta1.it.util.OtelTestHelper.STATUS_MESSAGE_KEY;
import static com.google.showcase.v1beta1.it.util.OtelTestHelper.findSingleT3Span;
import static com.google.showcase.v1beta1.it.util.OtelTestHelper.findSortedT4Spans;
import static com.google.showcase.v1beta1.it.util.OtelTestHelper.waitAndCollectSpans;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.gax.core.NoCredentialsProvider;
import com.google.api.gax.retrying.RetrySettings;
import com.google.api.gax.rpc.ResourceExhaustedException;
import com.google.api.gax.tracing.OpenTelemetryTracingFactory;
import com.google.common.collect.ImmutableSet;
import com.google.rpc.Code;
import com.google.rpc.Status;
import com.google.showcase.v1beta1.AttemptSequenceRequest;
import com.google.showcase.v1beta1.CreateSequenceRequest;
import com.google.showcase.v1beta1.Sequence;
import com.google.showcase.v1beta1.SequenceServiceClient;
import com.google.showcase.v1beta1.SequenceServiceSettings;
import com.google.showcase.v1beta1.it.util.TestClientInitializer;
import com.google.showcase.v1beta1.stub.SequenceServiceStubSettings;
import io.grpc.ManagedChannelBuilder;
import io.opentelemetry.api.trace.SpanKind;
import io.opentelemetry.api.trace.StatusCode;
import io.opentelemetry.sdk.OpenTelemetrySdk;
import io.opentelemetry.sdk.testing.exporter.InMemorySpanExporter;
import io.opentelemetry.sdk.trace.SdkTracerProvider;
import io.opentelemetry.sdk.trace.data.SpanData;
import io.opentelemetry.sdk.trace.export.SimpleSpanProcessor;
import java.io.IOException;
import java.time.Duration;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Integration tests for Feature 2 (F2.1–F2.4): T3/T4 Span Hierarchy and Retry Aggregation.
 *
 * <p>T3 is the logical client-operation span ({@link SpanKind#INTERNAL}) covering an entire RPC
 * across retries, and T4 is the per-attempt network span ({@link SpanKind#CLIENT}) linked as a
 * child of T3.
 */
class ITOtelT3T4Hierarchy {
  private static final String SEQUENCE_URL_TEMPLATE = "v1beta1/{name=sequences/*}";

  private InMemorySpanExporter spanExporter;
  private OpenTelemetrySdk openTelemetrySdk;

  @BeforeEach
  void setUp() {
    spanExporter = InMemorySpanExporter.create();
    SdkTracerProvider tracerProvider =
        SdkTracerProvider.builder()
            .addSpanProcessor(SimpleSpanProcessor.create(spanExporter))
            .build();
    openTelemetrySdk = OpenTelemetrySdk.builder().setTracerProvider(tracerProvider).build();
  }

  @AfterEach
  void tearDown() {
    if (openTelemetrySdk != null) {
      openTelemetrySdk.close();
    }
  }

  // F2.1: HTTP T3/T4 retry succeeds (1 T3 span, 2 T4 child spans)
  @Test
  void testHttpJson_retrySucceeds() throws Exception {
    OpenTelemetryTracingFactory tracingFactory = new OpenTelemetryTracingFactory(openTelemetrySdk);

    Sequence sequence =
        Sequence.newBuilder()
            .addResponses(
                Sequence.Response.newBuilder()
                    .setStatus(Status.newBuilder().setCode(Code.UNAVAILABLE.getNumber()).build())
                    .build())
            .addResponses(
                Sequence.Response.newBuilder()
                    .setStatus(Status.newBuilder().setCode(Code.OK.getNumber()).build())
                    .build())
            .build();
    Sequence createdSequence;
    try (SequenceServiceClient setupClient = TestClientInitializer.createHttpJsonSequenceClient()) {
      createdSequence =
          setupClient.createSequence(
              CreateSequenceRequest.newBuilder().setSequence(sequence).build());
    }
    assertThat(spanExporter.getFinishedSpanItems()).isEmpty();

    RetrySettings retrySettings = createRetrySettings(3);

    try (SequenceServiceClient client =
        createSequenceClient(
            true,
            tracingFactory,
            retrySettings,
            ImmutableSet.of(com.google.api.gax.rpc.StatusCode.Code.UNAVAILABLE))) {
      client.attemptSequence(
          AttemptSequenceRequest.newBuilder().setName(createdSequence.getName()).build());

      List<SpanData> spans = waitAndCollectSpans(spanExporter, 3);
      assertThat(spans).hasSize(3);
      SpanData t3Span = findSingleT3Span(spans);
      List<SpanData> t4Spans = findSortedT4Spans(spans, 2);

      // Verify T3/T4 parentage and trace correlation
      for (SpanData t4 : t4Spans) {
        assertThat(t4.getTraceId()).isEqualTo(t3Span.getTraceId());
        assertThat(t4.getParentSpanId()).isEqualTo(t3Span.getSpanId());
      }

      // Attempt 0: failed with UNAVAILABLE (HTTP 503), no resend count
      SpanData firstAttempt = t4Spans.get(0);
      assertThat(firstAttempt.getStatus().getStatusCode()).isEqualTo(StatusCode.ERROR);
      assertThat(firstAttempt.getAttributes().get(HTTP_RESPONSE_STATUS_KEY)).isEqualTo(503L);
      assertThat(firstAttempt.getAttributes().get(RPC_RESPONSE_STATUS_KEY))
          .isEqualTo("UNAVAILABLE");
      assertThat(firstAttempt.getAttributes().get(ERROR_TYPE_KEY)).isEqualTo("503");
      assertThat(firstAttempt.getAttributes().get(HTTP_RESEND_COUNT_KEY)).isNull();

      // Attempt 1: retried and succeeded with OK (HTTP 200), resend count 1
      SpanData secondAttempt = t4Spans.get(1);
      assertThat(secondAttempt.getStatus().getStatusCode()).isEqualTo(StatusCode.UNSET);
      assertThat(secondAttempt.getAttributes().get(HTTP_RESPONSE_STATUS_KEY)).isEqualTo(200L);
      assertThat(secondAttempt.getAttributes().get(RPC_RESPONSE_STATUS_KEY)).isEqualTo("OK");
      assertThat(secondAttempt.getAttributes().get(ERROR_TYPE_KEY)).isNull();
      assertThat(secondAttempt.getAttributes().get(HTTP_RESEND_COUNT_KEY)).isEqualTo(1L);

      // Verify T3 retry aggregation on success
      assertThat(t3Span.getStatus().getStatusCode()).isEqualTo(StatusCode.UNSET);
      assertThat(t3Span.getAttributes().get(ERROR_TYPE_KEY)).isNull();
      assertThat(t3Span.getAttributes().get(RPC_RESPONSE_STATUS_KEY)).isEqualTo("OK");
      assertThat(t3Span.getAttributes().get(HTTP_RESPONSE_STATUS_KEY)).isEqualTo(200L);
      assertThat(t3Span.getAttributes().get(HTTP_URL_TEMPLATE_KEY))
          .isEqualTo(SEQUENCE_URL_TEMPLATE);
    }
  }

  // F2.2: HTTP T3/T4 retries exhausted
  @Test
  void testHttpJson_retriesExhausted() throws Exception {
    OpenTelemetryTracingFactory tracingFactory = new OpenTelemetryTracingFactory(openTelemetrySdk);

    // Distinct retryable codes across attempts verify T3 aggregates the final attempt's status.
    Sequence sequence =
        Sequence.newBuilder()
            .addResponses(
                Sequence.Response.newBuilder()
                    .setStatus(Status.newBuilder().setCode(Code.UNAVAILABLE.getNumber()).build())
                    .build())
            .addResponses(
                Sequence.Response.newBuilder()
                    .setStatus(
                        Status.newBuilder().setCode(Code.RESOURCE_EXHAUSTED.getNumber()).build())
                    .build())
            .build();
    Sequence createdSequence;
    try (SequenceServiceClient setupClient = TestClientInitializer.createHttpJsonSequenceClient()) {
      createdSequence =
          setupClient.createSequence(
              CreateSequenceRequest.newBuilder().setSequence(sequence).build());
    }
    assertThat(spanExporter.getFinishedSpanItems()).isEmpty();

    RetrySettings retrySettings = createRetrySettings(2);

    try (SequenceServiceClient client =
        createSequenceClient(
            true,
            tracingFactory,
            retrySettings,
            ImmutableSet.of(
                com.google.api.gax.rpc.StatusCode.Code.UNAVAILABLE,
                com.google.api.gax.rpc.StatusCode.Code.RESOURCE_EXHAUSTED))) {
      assertThrows(
          ResourceExhaustedException.class,
          () ->
              client.attemptSequence(
                  AttemptSequenceRequest.newBuilder().setName(createdSequence.getName()).build()));

      List<SpanData> spans = waitAndCollectSpans(spanExporter, 3);
      assertThat(spans).hasSize(3);
      SpanData t3Span = findSingleT3Span(spans);
      List<SpanData> t4Spans = findSortedT4Spans(spans, 2);

      // Verify T3/T4 parentage and trace correlation
      for (SpanData t4 : t4Spans) {
        assertThat(t4.getTraceId()).isEqualTo(t3Span.getTraceId());
        assertThat(t4.getParentSpanId()).isEqualTo(t3Span.getSpanId());
      }

      // Attempt 0: UNAVAILABLE (HTTP 503), no resend count
      SpanData firstAttempt = t4Spans.get(0);
      assertThat(firstAttempt.getStatus().getStatusCode()).isEqualTo(StatusCode.ERROR);
      assertThat(firstAttempt.getAttributes().get(HTTP_RESPONSE_STATUS_KEY)).isEqualTo(503L);
      assertThat(firstAttempt.getAttributes().get(RPC_RESPONSE_STATUS_KEY))
          .isEqualTo("UNAVAILABLE");
      assertThat(firstAttempt.getAttributes().get(ERROR_TYPE_KEY)).isEqualTo("503");
      assertThat(firstAttempt.getAttributes().get(HTTP_RESEND_COUNT_KEY)).isNull();

      // Attempt 1: RESOURCE_EXHAUSTED (HTTP 429), resend count 1
      SpanData secondAttempt = t4Spans.get(1);
      assertThat(secondAttempt.getStatus().getStatusCode()).isEqualTo(StatusCode.ERROR);
      assertThat(secondAttempt.getAttributes().get(HTTP_RESPONSE_STATUS_KEY)).isEqualTo(429L);
      assertThat(secondAttempt.getAttributes().get(RPC_RESPONSE_STATUS_KEY))
          .isEqualTo("RESOURCE_EXHAUSTED");
      assertThat(secondAttempt.getAttributes().get(ERROR_TYPE_KEY)).isEqualTo("429");
      assertThat(secondAttempt.getAttributes().get(HTTP_RESEND_COUNT_KEY)).isEqualTo(1L);

      // Verify T3 aggregates final attempt status (RESOURCE_EXHAUSTED / 429)
      assertThat(t3Span.getStatus().getStatusCode()).isEqualTo(StatusCode.ERROR);
      assertThat(t3Span.getAttributes().get(HTTP_RESPONSE_STATUS_KEY)).isEqualTo(429L);
      assertThat(t3Span.getAttributes().get(RPC_RESPONSE_STATUS_KEY))
          .isEqualTo("RESOURCE_EXHAUSTED");
      assertThat(t3Span.getAttributes().get(HTTP_URL_TEMPLATE_KEY))
          .isEqualTo(SEQUENCE_URL_TEMPLATE);
      assertThat(t3Span.getAttributes().get(STATUS_MESSAGE_KEY)).isNotEmpty();
      assertThat(t3Span.getAttributes().get(ERROR_TYPE_KEY)).isEqualTo("429");
    }
  }

  // F2.3: gRPC T3/T4 retry succeeds
  @Test
  void testGrpc_retrySucceeds() throws Exception {
    OpenTelemetryTracingFactory tracingFactory = new OpenTelemetryTracingFactory(openTelemetrySdk);

    Sequence sequence =
        Sequence.newBuilder()
            .addResponses(
                Sequence.Response.newBuilder()
                    .setStatus(Status.newBuilder().setCode(Code.UNAVAILABLE.getNumber()).build())
                    .build())
            .addResponses(
                Sequence.Response.newBuilder()
                    .setStatus(Status.newBuilder().setCode(Code.OK.getNumber()).build())
                    .build())
            .build();
    Sequence createdSequence;
    try (SequenceServiceClient setupClient = TestClientInitializer.createGrpcSequenceClient()) {
      createdSequence =
          setupClient.createSequence(
              CreateSequenceRequest.newBuilder().setSequence(sequence).build());
    }
    assertThat(spanExporter.getFinishedSpanItems()).isEmpty();

    RetrySettings retrySettings = createRetrySettings(3);

    try (SequenceServiceClient client =
        createSequenceClient(
            false,
            tracingFactory,
            retrySettings,
            ImmutableSet.of(com.google.api.gax.rpc.StatusCode.Code.UNAVAILABLE))) {
      client.attemptSequence(
          AttemptSequenceRequest.newBuilder().setName(createdSequence.getName()).build());

      List<SpanData> spans = waitAndCollectSpans(spanExporter, 3);
      assertThat(spans).hasSize(3);
      SpanData t3Span = findSingleT3Span(spans);
      List<SpanData> t4Spans = findSortedT4Spans(spans, 2);

      // Verify T3/T4 parentage and trace correlation
      for (SpanData t4 : t4Spans) {
        assertThat(t4.getTraceId()).isEqualTo(t3Span.getTraceId());
        assertThat(t4.getParentSpanId()).isEqualTo(t3Span.getSpanId());
      }

      // Attempt 0: failed with UNAVAILABLE, no resend count
      SpanData firstAttempt = t4Spans.get(0);
      assertThat(firstAttempt.getStatus().getStatusCode()).isEqualTo(StatusCode.ERROR);
      assertThat(firstAttempt.getAttributes().get(RPC_RESPONSE_STATUS_KEY))
          .isEqualTo("UNAVAILABLE");
      assertThat(firstAttempt.getAttributes().get(ERROR_TYPE_KEY)).isEqualTo("UNAVAILABLE");
      assertThat(firstAttempt.getAttributes().get(GRPC_RESEND_COUNT_KEY)).isNull();

      // Attempt 1: retried and succeeded with OK, resend count 1
      SpanData secondAttempt = t4Spans.get(1);
      assertThat(secondAttempt.getStatus().getStatusCode()).isEqualTo(StatusCode.UNSET);
      assertThat(secondAttempt.getAttributes().get(RPC_RESPONSE_STATUS_KEY)).isEqualTo("OK");
      assertThat(secondAttempt.getAttributes().get(ERROR_TYPE_KEY)).isNull();
      assertThat(secondAttempt.getAttributes().get(GRPC_RESEND_COUNT_KEY)).isEqualTo(1L);

      // Verify T3 retry aggregation on success
      assertThat(t3Span.getStatus().getStatusCode()).isEqualTo(StatusCode.UNSET);
      assertThat(t3Span.getAttributes().get(ERROR_TYPE_KEY)).isNull();
      assertThat(t3Span.getAttributes().get(RPC_RESPONSE_STATUS_KEY)).isEqualTo("OK");
    }
  }

  // F2.4: gRPC T3/T4 retries exhausted
  @Test
  void testGrpc_retriesExhausted() throws Exception {
    OpenTelemetryTracingFactory tracingFactory = new OpenTelemetryTracingFactory(openTelemetrySdk);

    // Distinct retryable codes across attempts verify T3 aggregates the final attempt's status.
    Sequence sequence =
        Sequence.newBuilder()
            .addResponses(
                Sequence.Response.newBuilder()
                    .setStatus(Status.newBuilder().setCode(Code.UNAVAILABLE.getNumber()).build())
                    .build())
            .addResponses(
                Sequence.Response.newBuilder()
                    .setStatus(
                        Status.newBuilder().setCode(Code.RESOURCE_EXHAUSTED.getNumber()).build())
                    .build())
            .build();
    Sequence createdSequence;
    try (SequenceServiceClient setupClient = TestClientInitializer.createGrpcSequenceClient()) {
      createdSequence =
          setupClient.createSequence(
              CreateSequenceRequest.newBuilder().setSequence(sequence).build());
    }
    assertThat(spanExporter.getFinishedSpanItems()).isEmpty();

    RetrySettings retrySettings = createRetrySettings(2);

    try (SequenceServiceClient client =
        createSequenceClient(
            false,
            tracingFactory,
            retrySettings,
            ImmutableSet.of(
                com.google.api.gax.rpc.StatusCode.Code.UNAVAILABLE,
                com.google.api.gax.rpc.StatusCode.Code.RESOURCE_EXHAUSTED))) {
      assertThrows(
          ResourceExhaustedException.class,
          () ->
              client.attemptSequence(
                  AttemptSequenceRequest.newBuilder().setName(createdSequence.getName()).build()));

      List<SpanData> spans = waitAndCollectSpans(spanExporter, 3);
      assertThat(spans).hasSize(3);
      SpanData t3Span = findSingleT3Span(spans);
      List<SpanData> t4Spans = findSortedT4Spans(spans, 2);

      // Verify T3/T4 parentage and trace correlation
      for (SpanData t4 : t4Spans) {
        assertThat(t4.getTraceId()).isEqualTo(t3Span.getTraceId());
        assertThat(t4.getParentSpanId()).isEqualTo(t3Span.getSpanId());
      }

      // Attempt 0: UNAVAILABLE, no resend count
      SpanData firstAttempt = t4Spans.get(0);
      assertThat(firstAttempt.getStatus().getStatusCode()).isEqualTo(StatusCode.ERROR);
      assertThat(firstAttempt.getAttributes().get(RPC_RESPONSE_STATUS_KEY))
          .isEqualTo("UNAVAILABLE");
      assertThat(firstAttempt.getAttributes().get(ERROR_TYPE_KEY)).isEqualTo("UNAVAILABLE");
      assertThat(firstAttempt.getAttributes().get(GRPC_RESEND_COUNT_KEY)).isNull();

      // Attempt 1: RESOURCE_EXHAUSTED, resend count 1
      SpanData secondAttempt = t4Spans.get(1);
      assertThat(secondAttempt.getStatus().getStatusCode()).isEqualTo(StatusCode.ERROR);
      assertThat(secondAttempt.getAttributes().get(RPC_RESPONSE_STATUS_KEY))
          .isEqualTo("RESOURCE_EXHAUSTED");
      assertThat(secondAttempt.getAttributes().get(ERROR_TYPE_KEY)).isEqualTo("RESOURCE_EXHAUSTED");
      assertThat(secondAttempt.getAttributes().get(GRPC_RESEND_COUNT_KEY)).isEqualTo(1L);

      // Verify T3 aggregates final attempt status (RESOURCE_EXHAUSTED)
      assertThat(t3Span.getStatus().getStatusCode()).isEqualTo(StatusCode.ERROR);
      assertThat(t3Span.getAttributes().get(RPC_RESPONSE_STATUS_KEY))
          .isEqualTo("RESOURCE_EXHAUSTED");
      assertThat(t3Span.getAttributes().get(STATUS_MESSAGE_KEY)).isNotEmpty();
      assertThat(t3Span.getAttributes().get(ERROR_TYPE_KEY)).isEqualTo("RESOURCE_EXHAUSTED");
    }
  }

  /**
   * Builds retry settings with fast backoff and the specified maximum attempt count.
   *
   * @param maxAttempts maximum number of RPC attempts
   * @return configured {@link RetrySettings}
   */
  private RetrySettings createRetrySettings(int maxAttempts) {
    return RetrySettings.newBuilder()
        .setInitialRetryDelayDuration(Duration.ofMillis(50L))
        .setRetryDelayMultiplier(1.5)
        .setMaxRetryDelayDuration(Duration.ofMillis(200L))
        .setInitialRpcTimeoutDuration(Duration.ofMillis(1000L))
        .setMaxRpcTimeoutDuration(Duration.ofMillis(1000L))
        .setTotalTimeoutDuration(Duration.ofMillis(3000L))
        .setMaxAttempts(maxAttempts)
        .build();
  }

  /**
   * Constructs a {@link SequenceServiceClient} configured with custom retry settings and tracing.
   *
   * @param isHttpJson {@code true} for HTTP/JSON transport; {@code false} for gRPC transport
   * @param tracingFactory the tracer factory to register with the client
   * @param retrySettings the custom retry settings to apply to attemptSequence
   * @param retryableCodes the set of status codes considered retryable
   * @return the configured {@link SequenceServiceClient}
   * @throws Exception if client initialization fails
   */
  private SequenceServiceClient createSequenceClient(
      boolean isHttpJson,
      OpenTelemetryTracingFactory tracingFactory,
      RetrySettings retrySettings,
      Set<com.google.api.gax.rpc.StatusCode.Code> retryableCodes)
      throws Exception {
    SequenceServiceSettings.Builder settingsBuilder =
        isHttpJson
            ? SequenceServiceSettings.newHttpJsonBuilder()
            : SequenceServiceSettings.newBuilder();

    settingsBuilder
        .attemptSequenceSettings()
        .setRetrySettings(retrySettings)
        .setRetryableCodes(retryableCodes);

    settingsBuilder.setCredentialsProvider(NoCredentialsProvider.create());

    if (isHttpJson) {
      settingsBuilder.setTransportChannelProvider(
          SequenceServiceSettings.defaultHttpJsonTransportProviderBuilder()
              .setHttpTransport(new NetHttpTransport.Builder().doNotValidateCertificate().build())
              .setEndpoint(TestClientInitializer.DEFAULT_HTTPJSON_ENDPOINT)
              .build());
    } else {
      settingsBuilder
          .setTransportChannelProvider(
              SequenceServiceSettings.defaultGrpcTransportProviderBuilder()
                  .setChannelConfigurator(ManagedChannelBuilder::usePlaintext)
                  .build())
          .setEndpoint(TestClientInitializer.DEFAULT_GRPC_ENDPOINT);
    }

    SequenceServiceStubSettings.Builder stubSettingsBuilder =
        settingsBuilder.getStubSettingsBuilder();
    stubSettingsBuilder.setTracerFactory(tracingFactory);
    return SequenceServiceClient.create(
        new ExtendedSequenceServiceStubSettings(stubSettingsBuilder).createStub());
  }

  /**
   * Extended {@link SequenceServiceStubSettings} that overrides {@link #getServiceName()} for
   * testing.
   */
  private static class ExtendedSequenceServiceStubSettings extends SequenceServiceStubSettings {
    /**
     * Constructs settings wrapping the specified builder.
     *
     * @param builder the settings builder
     * @throws IOException if base settings construction fails
     */
    protected ExtendedSequenceServiceStubSettings(SequenceServiceStubSettings.Builder builder)
        throws IOException {
      super(builder);
    }

    @Override
    public String getServiceName() {
      return SHOWCASE_SERVICE_NAME;
    }
  }
}

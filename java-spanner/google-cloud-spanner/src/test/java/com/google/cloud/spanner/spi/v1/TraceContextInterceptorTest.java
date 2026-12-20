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
package com.google.cloud.spanner.spi.v1;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import com.google.spanner.v1.ExecuteSqlRequest;
import com.google.spanner.v1.ResultSet;
import com.google.spanner.v1.SpannerGrpc;
import io.grpc.CallOptions;
import io.grpc.Channel;
import io.grpc.ClientCall;
import io.grpc.Metadata;
import io.grpc.MethodDescriptor;
import io.opentelemetry.api.OpenTelemetry;
import io.opentelemetry.api.trace.Span;
import io.opentelemetry.api.trace.SpanContext;
import io.opentelemetry.api.trace.TraceFlags;
import io.opentelemetry.api.trace.TraceState;
import io.opentelemetry.api.trace.propagation.W3CTraceContextPropagator;
import io.opentelemetry.context.Context;
import io.opentelemetry.context.Scope;
import io.opentelemetry.context.propagation.ContextPropagators;
import io.opentelemetry.sdk.trace.samplers.Sampler;
import java.util.concurrent.atomic.AtomicReference;
import org.jspecify.annotations.Nullable;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.JUnit4;

@RunWith(JUnit4.class)
public class TraceContextInterceptorTest {
  private static final Metadata.Key<String> TRACE_PARENT_KEY =
      Metadata.Key.of("traceparent", Metadata.ASCII_STRING_MARSHALLER);
  private static final Metadata.Key<String> END_TO_END_TRACING_KEY =
      Metadata.Key.of("x-goog-spanner-end-to-end-tracing", Metadata.ASCII_STRING_MARSHALLER);
  private static final String TRACE_ID_WITHIN_HALF = "4bf92f3577b34da60000000000000001";
  private static final String TRACE_ID_OUTSIDE_HALF = "4bf92f3577b34da67fffffffffffffff";
  private static final String SPAN_ID = "00f067aa0ba902b7";
  private static final OpenTelemetry OPEN_TELEMETRY =
      OpenTelemetry.propagating(ContextPropagators.create(W3CTraceContextPropagator.getInstance()));

  @Test
  public void endToEndTracingIsRequestedForASampledTraceWithinTheRate() {
    Metadata headers = sendRequest(withHalfRate(), TRACE_ID_WITHIN_HALF, TraceFlags.getSampled());

    assertEquals("true", headers.get(END_TO_END_TRACING_KEY));
    assertEquals(
        "00-" + TRACE_ID_WITHIN_HALF + "-" + SPAN_ID + "-01", headers.get(TRACE_PARENT_KEY));
  }

  @Test
  public void endToEndTracingIsNotRequestedForASampledTraceOutsideTheRate() {
    Metadata headers = sendRequest(withHalfRate(), TRACE_ID_OUTSIDE_HALF, TraceFlags.getSampled());

    assertNull(headers.get(END_TO_END_TRACING_KEY));
    assertEquals(
        "00-" + TRACE_ID_OUTSIDE_HALF + "-" + SPAN_ID + "-01", headers.get(TRACE_PARENT_KEY));
  }

  @Test
  public void endToEndTracingIsNotRequestedForAnUnsampledTrace() {
    Metadata headers = sendRequest(withHalfRate(), TRACE_ID_WITHIN_HALF, TraceFlags.getDefault());

    assertNull(headers.get(END_TO_END_TRACING_KEY));
  }

  @Test
  public void endToEndTracingIsNotRequestedWithoutASampler() {
    Metadata headers =
        sendRequest(
            new TraceContextInterceptor(OPEN_TELEMETRY),
            TRACE_ID_WITHIN_HALF,
            TraceFlags.getSampled());

    assertNull(headers.get(END_TO_END_TRACING_KEY));
    assertEquals(
        "00-" + TRACE_ID_WITHIN_HALF + "-" + SPAN_ID + "-01", headers.get(TRACE_PARENT_KEY));
  }

  private static TraceContextInterceptor withHalfRate() {
    return new TraceContextInterceptor(OPEN_TELEMETRY, Sampler.traceIdRatioBased(0.5));
  }

  private static Metadata sendRequest(
      TraceContextInterceptor interceptor, String traceId, TraceFlags traceFlags) {
    AtomicReference<Metadata> sentHeaders = new AtomicReference<>();
    Channel channel =
        new Channel() {
          @Override
          public <ReqT, RespT> ClientCall<ReqT, RespT> newCall(
              MethodDescriptor<ReqT, RespT> method, CallOptions callOptions) {
            return new ClientCall<ReqT, RespT>() {
              @Override
              public void start(Listener<RespT> responseListener, Metadata headers) {
                sentHeaders.set(headers);
              }

              @Override
              public void request(int numMessages) {}

              @Override
              public void cancel(@Nullable String message, @Nullable Throwable cause) {}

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
    SpanContext spanContext =
        SpanContext.create(traceId, SPAN_ID, traceFlags, TraceState.getDefault());
    ClientCall<ExecuteSqlRequest, ResultSet> call =
        interceptor.interceptCall(SpannerGrpc.getExecuteSqlMethod(), CallOptions.DEFAULT, channel);
    try (Scope ignore = Context.root().with(Span.wrap(spanContext)).makeCurrent()) {
      call.start(new ClientCall.Listener<ResultSet>() {}, new Metadata());
    }
    return sentHeaders.get();
  }
}

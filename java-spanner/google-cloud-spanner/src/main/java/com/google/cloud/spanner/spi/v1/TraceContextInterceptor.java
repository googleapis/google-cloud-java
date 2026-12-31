/*
 * Copyright 2024 Google LLC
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
package com.google.cloud.spanner.spi.v1;

import io.grpc.CallOptions;
import io.grpc.Channel;
import io.grpc.ClientCall;
import io.grpc.ClientInterceptor;
import io.grpc.ForwardingClientCall.SimpleForwardingClientCall;
import io.grpc.ForwardingClientCallListener.SimpleForwardingClientCallListener;
import io.grpc.Metadata;
import io.grpc.MethodDescriptor;
import io.opentelemetry.api.OpenTelemetry;
import io.opentelemetry.api.common.Attributes;
import io.opentelemetry.api.trace.Span;
import io.opentelemetry.api.trace.SpanContext;
import io.opentelemetry.api.trace.SpanKind;
import io.opentelemetry.context.Context;
import io.opentelemetry.context.propagation.TextMapPropagator;
import io.opentelemetry.context.propagation.TextMapSetter;
import io.opentelemetry.sdk.trace.samplers.Sampler;
import io.opentelemetry.sdk.trace.samplers.SamplingDecision;
import java.util.Collections;
import org.jspecify.annotations.Nullable;

/**
 * Intercepts all gRPC calls and injects trace context related headers to propagate trace context to
 * Spanner. This class takes reference from OpenTelemetry's JAVA instrumentation library for gRPC.
 * https://github.com/open-telemetry/opentelemetry-java-instrumentation/blob/9ecf7965aa455d41ea8cc0761b6c6b6eeb106324/instrumentation/grpc-1.6/library/src/main/java/io/opentelemetry/instrumentation/grpc/v1_6/TracingClientInterceptor.java#L27
 */
public class TraceContextInterceptor implements ClientInterceptor {
  private static final Metadata.Key<String> END_TO_END_TRACING_HEADER_KEY =
      Metadata.Key.of("x-goog-spanner-end-to-end-tracing", Metadata.ASCII_STRING_MARSHALLER);

  private final TextMapPropagator textMapPropagator;
  @Nullable private final Sampler endToEndTracingSampler;

  public TraceContextInterceptor(OpenTelemetry openTelemetry) {
    this(openTelemetry, null);
  }

  /**
   * Creates an interceptor that also adds the end to end tracing header to requests of sampled
   * spans that {@code endToEndTracingSampler} samples as well.
   */
  TraceContextInterceptor(OpenTelemetry openTelemetry, @Nullable Sampler endToEndTracingSampler) {
    this.textMapPropagator = openTelemetry.getPropagators().getTextMapPropagator();
    this.endToEndTracingSampler = endToEndTracingSampler;
  }

  enum MetadataSetter implements TextMapSetter<Metadata> {
    INSTANCE;

    @SuppressWarnings("null")
    @Override
    public void set(Metadata carrier, String key, String value) {
      carrier.put(Metadata.Key.of(key, Metadata.ASCII_STRING_MARSHALLER), value);
    }
  }

  private static final class NoopSimpleForwardingClientCallListener<RespT>
      extends SimpleForwardingClientCallListener<RespT> {
    public NoopSimpleForwardingClientCallListener(ClientCall.Listener<RespT> responseListener) {
      super(responseListener);
    }
  }

  @Override
  public <ReqT, RespT> ClientCall<ReqT, RespT> interceptCall(
      MethodDescriptor<ReqT, RespT> method, CallOptions callOptions, Channel next) {
    return new SimpleForwardingClientCall<ReqT, RespT>(next.newCall(method, callOptions)) {
      @Override
      public void start(Listener<RespT> responseListener, Metadata headers) {
        Context parentContext = Context.current();
        textMapPropagator.inject(parentContext, headers, MetadataSetter.INSTANCE);
        if (shouldRequestEndToEndTracing(parentContext)) {
          headers.put(END_TO_END_TRACING_HEADER_KEY, "true");
        }
        super.start(new NoopSimpleForwardingClientCallListener<RespT>(responseListener), headers);
      }
    };
  }

  private boolean shouldRequestEndToEndTracing(Context context) {
    if (endToEndTracingSampler == null) {
      return false;
    }
    SpanContext spanContext = Span.fromContext(context).getSpanContext();
    return spanContext.isSampled()
        && endToEndTracingSampler
                .shouldSample(
                    context,
                    spanContext.getTraceId(),
                    "",
                    SpanKind.CLIENT,
                    Attributes.empty(),
                    Collections.emptyList())
                .getDecision()
            == SamplingDecision.RECORD_AND_SAMPLE;
  }
}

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

import static java.util.Objects.requireNonNull;

import com.google.api.client.http.HttpExecuteInterceptor;
import com.google.api.client.http.HttpHeaders;
import com.google.api.client.http.HttpRequest;
import com.google.api.client.http.HttpRequestInitializer;
import com.google.api.core.InternalApi;
import com.google.api.gax.grpc.GrpcInterceptorProvider;
import com.google.api.gax.rpc.HeaderProvider;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSet;
import io.grpc.CallOptions;
import io.grpc.Channel;
import io.grpc.ClientCall;
import io.grpc.ClientInterceptor;
import io.grpc.ForwardingClientCall.SimpleForwardingClientCall;
import io.grpc.Metadata;
import io.grpc.MethodDescriptor;
import io.opentelemetry.api.OpenTelemetry;
import io.opentelemetry.api.logs.LoggerProvider;
import io.opentelemetry.api.metrics.MeterProvider;
import io.opentelemetry.api.trace.Span;
import io.opentelemetry.api.trace.TracerProvider;
import io.opentelemetry.api.trace.propagation.W3CTraceContextPropagator;
import io.opentelemetry.context.Context;
import io.opentelemetry.context.propagation.ContextPropagators;
import io.opentelemetry.context.propagation.TextMapPropagator;
import java.io.IOException;
import java.util.Collection;
import java.util.Map;
import java.util.Set;
import org.checkerframework.checker.nullness.qual.Nullable;

/**
 * Internal helpers for propagating OpenTelemetry trace context headers on outbound HTTP and gRPC
 * storage requests without overriding caller-configured propagators or existing headers.
 */
@InternalApi
public final class TraceContextPropagation {

  private static final String TRACEPARENT_HEADER = "traceparent";
  private static final String TRACESTATE_HEADER = "tracestate";
  static final Metadata.Key<String> TRACEPARENT_KEY =
      Metadata.Key.of(TRACEPARENT_HEADER, Metadata.ASCII_STRING_MARSHALLER);
  static final Metadata.Key<String> TRACESTATE_KEY =
      Metadata.Key.of(TRACESTATE_HEADER, Metadata.ASCII_STRING_MARSHALLER);

  private TraceContextPropagation() {}

  /**
   * Resolves the {@link TextMapPropagator} to use for {@code options}.
   *
   * <p>Returns {@link TextMapPropagator#noop()} when {@link StorageOptions#getOpenTelemetry()} is
   * {@code null}. Uses the configured text map propagator when it defines at least one field.
   * Otherwise returns {@link TextMapPropagator#noop()} when a custom {@link OpenTelemetry} instance
   * was explicitly configured on {@code options} and its tracer, meter, and log providers are all
   * no-op singletons, and falls back to {@link W3CTraceContextPropagator} in all other cases.
   *
   * <p>Deserializing a {@link StorageOptions} that had a custom {@link OpenTelemetry} resets the
   * transient field to {@link OpenTelemetry#noop()} while keeping the custom-configured flag set,
   * so deserialized instances intentionally remain fail-closed rather than silently switching a
   * lost custom propagator to W3C Trace Context.
   */
  public static TextMapPropagator resolvePropagator(StorageOptions options) {
    requireNonNull(options, "options must be non null");
    OpenTelemetry otel = options.getOpenTelemetry();
    if (otel == null) {
      return TextMapPropagator.noop();
    }
    ContextPropagators propagators = otel.getPropagators();
    TextMapPropagator configured = propagators == null ? null : propagators.getTextMapPropagator();
    if (configured != null) {
      Collection<String> fields = configured.fields();
      if (fields != null && !fields.isEmpty()) {
        return configured;
      }
    }
    if (options.isCustomOpenTelemetryConfigured() && isNoopOpenTelemetry(otel)) {
      return TextMapPropagator.noop();
    }
    return W3CTraceContextPropagator.getInstance();
  }

  /**
   * Returns lowercased non-empty header names configured with non-null values in {@code
   * headerProvider}.
   */
  public static ImmutableSet<String> headerNames(@Nullable HeaderProvider headerProvider) {
    if (headerProvider == null) {
      return ImmutableSet.of();
    }
    Map<String, String> headers = headerProvider.getHeaders();
    if (headers == null || headers.isEmpty()) {
      return ImmutableSet.of();
    }
    ImmutableSet.Builder<String> names = ImmutableSet.builder();
    for (Map.Entry<String, String> entry : headers.entrySet()) {
      String key = entry.getKey();
      if (key != null && !key.isEmpty() && entry.getValue() != null) {
        names.add(Utils.headerNameToLowerCase(key));
      }
    }
    return names.build();
  }

  /**
   * Wraps an HTTP request initializer to inject span context headers (excluding baggage) before
   * execution.
   */
  public static @Nullable HttpRequestInitializer wrapHttpInitializer(
      @Nullable HttpRequestInitializer delegate, TextMapPropagator propagator) {
    return wrapHttpInitializer(delegate, propagator, ImmutableSet.of());
  }

  /**
   * Wraps an HTTP request initializer to inject span context headers (excluding baggage) before
   * execution, skipping any header name present in {@code presetHeaderNames} (matched
   * case-insensitively) and suppressing {@code tracestate} when {@code traceparent} is preset.
   */
  public static @Nullable HttpRequestInitializer wrapHttpInitializer(
      @Nullable HttpRequestInitializer delegate,
      TextMapPropagator propagator,
      Set<String> presetHeaderNames) {
    requireNonNull(propagator, "propagator must be non null");
    requireNonNull(presetHeaderNames, "presetHeaderNames must be non null");
    if (propagator == TextMapPropagator.noop()) {
      return delegate;
    }
    return new TraceContextHttpInitializer(
        delegate, propagator, normalizeHeaderNames(presetHeaderNames));
  }

  /**
   * Wraps a gRPC interceptor provider to inject span context metadata (excluding baggage) captured
   * when the call is created, skipping any header name present in {@code presetHeaderNames}
   * (matched case-insensitively) and suppressing {@code tracestate} when {@code traceparent} is
   * preset.
   */
  static @Nullable GrpcInterceptorProvider wrapGrpcInterceptorProvider(
      @Nullable GrpcInterceptorProvider delegate,
      TextMapPropagator propagator,
      Set<String> presetHeaderNames) {
    requireNonNull(propagator, "propagator must be non null");
    requireNonNull(presetHeaderNames, "presetHeaderNames must be non null");
    if (propagator == TextMapPropagator.noop()) {
      return delegate;
    }
    ClientInterceptor traceInterceptor =
        new TraceContextClientInterceptor(propagator, normalizeHeaderNames(presetHeaderNames));
    return () -> {
      ImmutableList.Builder<ClientInterceptor> interceptors = ImmutableList.builder();
      // Add first so caller interceptors (wrapped outermost by ManagedChannelBuilder) run first
      // and can open spans or set custom traceparent metadata without being overwritten.
      interceptors.add(traceInterceptor);
      if (delegate != null) {
        interceptors.addAll(delegate.getInterceptors());
      }
      return interceptors.build();
    };
  }

  private static boolean isNoopOpenTelemetry(OpenTelemetry otel) {
    return otel == OpenTelemetry.noop()
        || (otel.getTracerProvider() == TracerProvider.noop()
            && otel.getMeterProvider() == MeterProvider.noop()
            && otel.getLogsBridge() == LoggerProvider.noop());
  }

  private static ImmutableSet<String> normalizeHeaderNames(Set<String> headerNames) {
    if (headerNames.isEmpty()) {
      return ImmutableSet.of();
    }
    ImmutableSet.Builder<String> normalized = ImmutableSet.builder();
    for (String key : headerNames) {
      if (key != null && !key.isEmpty()) {
        normalized.add(Utils.headerNameToLowerCase(key));
      }
    }
    return normalized.build();
  }

  private static void inject(
      TextMapPropagator propagator,
      Context context,
      Set<String> presetHeaderNames,
      HttpHeaders headers) {
    injectIfAbsent(
        propagator,
        context,
        presetHeaderNames,
        headers,
        hasHeader(headers, TRACEPARENT_HEADER),
        (carrier, key, lowerKey, value) -> {
          if (!hasHeader(carrier, lowerKey)) {
            carrier.set(key, value);
          }
        });
  }

  private static void inject(
      TextMapPropagator propagator,
      Context context,
      Set<String> presetHeaderNames,
      Metadata headers) {
    injectIfAbsent(
        propagator,
        context,
        presetHeaderNames,
        headers,
        headers.containsKey(TRACEPARENT_KEY),
        (carrier, key, lowerKey, value) -> {
          Metadata.Key<String> metadataKey = metadataKey(lowerKey);
          if (metadataKey != null && !carrier.containsKey(metadataKey)) {
            carrier.put(metadataKey, value);
          }
        });
  }

  private static <C> void injectIfAbsent(
      TextMapPropagator propagator,
      Context context,
      Set<String> presetHeaderNames,
      C carrier,
      boolean carrierHasTraceparent,
      AbsentHeaderSetter<C> setter) {
    // Project to span context only so composite propagators (such as tracecontext,baggage) do not
    // silently transmit ambient baggage headers.
    Context traceContext = Context.root().with(Span.fromContext(context));
    boolean hadTraceparent =
        carrierHasTraceparent || presetHeaderNames.contains(TRACEPARENT_HEADER);
    propagator.inject(
        traceContext,
        carrier,
        (c, key, value) -> {
          if (c == null || key == null || key.isEmpty() || value == null) {
            return;
          }
          String lowerKey = Utils.headerNameToLowerCase(key);
          if (hadTraceparent && isW3CTraceHeader(lowerKey)) {
            return;
          }
          if (presetHeaderNames.contains(lowerKey)) {
            return;
          }
          setter.setIfAbsent(c, key, lowerKey, value);
        });
  }

  private static boolean isW3CTraceHeader(String lowerKey) {
    return TRACEPARENT_HEADER.equals(lowerKey) || TRACESTATE_HEADER.equals(lowerKey);
  }

  private static boolean hasHeader(HttpHeaders headers, String key) {
    Object existing = headers.get(key);
    if (existing == null) {
      return false;
    }
    if (existing instanceof Collection) {
      for (Object item : (Collection<?>) existing) {
        if (item != null && !item.toString().isEmpty()) {
          return true;
        }
      }
      return false;
    }
    return !existing.toString().isEmpty();
  }

  private static Metadata.@Nullable Key<String> metadataKey(String lowerKey) {
    if (TRACEPARENT_HEADER.equals(lowerKey)) {
      return TRACEPARENT_KEY;
    }
    if (TRACESTATE_HEADER.equals(lowerKey)) {
      return TRACESTATE_KEY;
    }
    if (lowerKey.endsWith(Metadata.BINARY_HEADER_SUFFIX)) {
      return null;
    }
    try {
      return Metadata.Key.of(lowerKey, Metadata.ASCII_STRING_MARSHALLER);
    } catch (IllegalArgumentException ignored) {
      return null;
    }
  }

  @FunctionalInterface
  private interface AbsentHeaderSetter<C> {
    void setIfAbsent(C carrier, String key, String lowerKey, String value);
  }

  private static final class TraceContextHttpInitializer implements HttpRequestInitializer {
    private final @Nullable HttpRequestInitializer delegate;
    private final TextMapPropagator propagator;
    private final ImmutableSet<String> presetHeaderNames;

    private TraceContextHttpInitializer(
        @Nullable HttpRequestInitializer delegate,
        TextMapPropagator propagator,
        ImmutableSet<String> presetHeaderNames) {
      this.delegate = delegate;
      this.propagator = propagator;
      this.presetHeaderNames = presetHeaderNames;
    }

    @Override
    public void initialize(HttpRequest request) throws IOException {
      if (delegate != null) {
        delegate.initialize(request);
      }
      request.setInterceptor(
          new TraceContextHttpInterceptor(request.getInterceptor(), propagator, presetHeaderNames));
    }
  }

  private static final class TraceContextHttpInterceptor implements HttpExecuteInterceptor {
    private final @Nullable HttpExecuteInterceptor delegate;
    private final TextMapPropagator propagator;
    private final ImmutableSet<String> presetHeaderNames;

    private TraceContextHttpInterceptor(
        @Nullable HttpExecuteInterceptor delegate,
        TextMapPropagator propagator,
        ImmutableSet<String> presetHeaderNames) {
      this.delegate = delegate;
      this.propagator = propagator;
      this.presetHeaderNames = presetHeaderNames;
    }

    @Override
    public void intercept(HttpRequest request) throws IOException {
      if (delegate != null) {
        delegate.intercept(request);
      }
      inject(propagator, Context.current(), presetHeaderNames, request.getHeaders());
    }
  }

  private static final class TraceContextClientInterceptor implements ClientInterceptor {
    private final TextMapPropagator propagator;
    private final ImmutableSet<String> presetHeaderNames;

    private TraceContextClientInterceptor(
        TextMapPropagator propagator, ImmutableSet<String> presetHeaderNames) {
      this.propagator = propagator;
      this.presetHeaderNames = presetHeaderNames;
    }

    @Override
    public <ReqT, RespT> ClientCall<ReqT, RespT> interceptCall(
        MethodDescriptor<ReqT, RespT> method, CallOptions callOptions, Channel next) {
      Context context = Context.current();
      return new SimpleForwardingClientCall<ReqT, RespT>(next.newCall(method, callOptions)) {
        @Override
        public void start(Listener<RespT> responseListener, Metadata headers) {
          inject(propagator, context, presetHeaderNames, headers);
          super.start(responseListener, headers);
        }
      };
    }
  }
}

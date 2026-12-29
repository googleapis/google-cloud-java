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
import com.google.api.client.util.Data;
import com.google.api.core.InternalApi;
import com.google.api.gax.grpc.GrpcInterceptorProvider;
import com.google.api.gax.rpc.HeaderProvider;
import com.google.common.annotations.VisibleForTesting;
import com.google.common.collect.ImmutableList;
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
import io.opentelemetry.context.propagation.TextMapSetter;
import java.io.IOException;
import java.util.Collection;
import java.util.Map;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

/**
 * Internal helpers for propagating W3C Trace Context headers on outbound HTTP and gRPC storage
 * requests without overriding existing {@code traceparent} headers.
 */
@InternalApi
@NullMarked
public final class TraceContextPropagation {

  private static final String TRACEPARENT_HEADER = "traceparent";
  private static final String TRACESTATE_HEADER = "tracestate";

  @VisibleForTesting
  static final Metadata.Key<String> TRACEPARENT_KEY =
      Metadata.Key.of(TRACEPARENT_HEADER, Metadata.ASCII_STRING_MARSHALLER);

  @VisibleForTesting
  static final Metadata.Key<String> TRACESTATE_KEY =
      Metadata.Key.of(TRACESTATE_HEADER, Metadata.ASCII_STRING_MARSHALLER);

  // W3CTraceContextPropagator only emits "traceparent" and "tracestate" with non-null values,
  // and callers guard traceparent presence before invoking inject.
  private static final TextMapSetter<HttpHeaders> HTTP_SETTER =
      (carrier, key, value) -> {
        if (carrier == null) {
          return;
        }
        if (TRACESTATE_HEADER.equals(key) && hasHeader(carrier, TRACESTATE_HEADER)) {
          return;
        }
        carrier.set(key, value);
      };

  private static final TextMapSetter<Metadata> GRPC_SETTER =
      (carrier, key, value) -> {
        if (carrier == null) {
          return;
        }
        if (TRACEPARENT_HEADER.equals(key)) {
          carrier.put(TRACEPARENT_KEY, value);
        } else if (TRACESTATE_HEADER.equals(key) && !carrier.containsKey(TRACESTATE_KEY)) {
          carrier.put(TRACESTATE_KEY, value);
        }
      };

  private static final TextMapSetter<Metadata> GRPC_SKIP_TRACESTATE_SETTER =
      (carrier, key, value) -> {
        if (carrier != null && TRACEPARENT_HEADER.equals(key)) {
          carrier.put(TRACEPARENT_KEY, value);
        }
      };

  private TraceContextPropagation() {}

  /**
   * Returns whether outbound W3C Trace Context propagation is enabled for {@code options}.
   *
   * <p>Propagation is enabled by default so any active OpenTelemetry span in {@link
   * Context#current()} is forwarded as W3C {@code traceparent} (and {@code tracestate} when
   * present); when no span is active, injection is a no-op. Returns {@code false} when {@link
   * StorageOptions#getOpenTelemetry()} is {@code null}, or when propagation was explicitly disabled
   * by passing an all-no-op {@link OpenTelemetry} instance (no-op text-map propagators and no-op
   * tracer, meter, and log providers, such as {@link OpenTelemetry#noop()}).
   */
  public static boolean isEnabled(StorageOptions options) {
    requireNonNull(options, "options must be non null");
    return options.getOpenTelemetry() != null && !options.isTraceContextPropagationDisabled();
  }

  /**
   * Returns whether {@code otel} has all no-op text-map propagators and tracer, meter, and log
   * providers (such as {@link OpenTelemetry#noop()}).
   */
  static boolean isNoopOpenTelemetry(OpenTelemetry otel) {
    if (otel == OpenTelemetry.noop()) {
      return true;
    }
    ContextPropagators propagators = otel.getPropagators();
    TextMapPropagator textMapPropagator =
        propagators == null ? null : propagators.getTextMapPropagator();
    boolean hasPropagator =
        textMapPropagator != null
            && textMapPropagator.fields() != null
            && !textMapPropagator.fields().isEmpty();
    return !hasPropagator
        && otel.getTracerProvider() == TracerProvider.noop()
        && otel.getMeterProvider() == MeterProvider.noop()
        && otel.getLogsBridge() == LoggerProvider.noop();
  }

  /**
   * Returns whether {@code headerProvider} defines a {@code traceparent} header with a non-null
   * value (matched case-insensitively).
   */
  public static boolean hasTraceparentHeader(@Nullable HeaderProvider headerProvider) {
    return hasHeader(headerProvider, TRACEPARENT_HEADER);
  }

  /**
   * Wraps an HTTP request initializer to inject W3C Trace Context headers before execution when no
   * {@code traceparent} header is already present.
   */
  public static HttpRequestInitializer wrapHttpInitializer(
      @Nullable HttpRequestInitializer delegate) {
    return new TraceContextHttpInitializer(delegate);
  }

  /**
   * Wraps a gRPC interceptor provider to inject W3C Trace Context metadata captured when the call
   * is created, skipping injection when {@code headerProvider} presets {@code traceparent} and
   * omitting {@code tracestate} when {@code headerProvider} presets {@code tracestate}.
   */
  static @Nullable GrpcInterceptorProvider wrapGrpcInterceptorProvider(
      @Nullable GrpcInterceptorProvider delegate, @Nullable HeaderProvider headerProvider) {
    if (hasHeader(headerProvider, TRACEPARENT_HEADER)) {
      return delegate;
    }
    ClientInterceptor traceInterceptor =
        hasHeader(headerProvider, TRACESTATE_HEADER)
            ? TraceContextClientInterceptor.SKIP_TRACESTATE_INSTANCE
            : TraceContextClientInterceptor.INSTANCE;
    return () -> {
      ImmutableList.Builder<ClientInterceptor> interceptors = ImmutableList.builder();
      // Add first so outer interceptors (such as metrics and caller interceptors) run first and
      // can open spans or set custom traceparent metadata without being overwritten.
      interceptors.add(traceInterceptor);
      if (delegate != null) {
        interceptors.addAll(delegate.getInterceptors());
      }
      return interceptors.build();
    };
  }

  private static boolean hasHeader(@Nullable HeaderProvider headerProvider, String headerName) {
    if (headerProvider == null) {
      return false;
    }
    Map<String, String> headers = headerProvider.getHeaders();
    if (headers == null || headers.isEmpty()) {
      return false;
    }
    for (Map.Entry<String, String> entry : headers.entrySet()) {
      String key = entry.getKey();
      if (key != null && headerName.equalsIgnoreCase(key) && entry.getValue() != null) {
        return true;
      }
    }
    return false;
  }

  private static void inject(Context context, HttpHeaders headers) {
    if (!Span.fromContext(context).getSpanContext().isValid()
        || hasHeader(headers, TRACEPARENT_HEADER)) {
      return;
    }
    W3CTraceContextPropagator.getInstance().inject(context, headers, HTTP_SETTER);
  }

  private static void inject(Context context, Metadata headers, TextMapSetter<Metadata> setter) {
    if (headers.containsKey(TRACEPARENT_KEY)) {
      return;
    }
    W3CTraceContextPropagator.getInstance().inject(context, headers, setter);
  }

  private static Context resolveGrpcContext(CallOptions callOptions) {
    Context current = Context.current();
    if (Span.fromContext(current).getSpanContext().isValid()) {
      return current;
    }
    // Background stream restarts (e.g. bidi redirects) may run without thread-local Context.
    StorageMetricsContext metricsCtx = StorageMetricsContext.from(callOptions);
    return metricsCtx != null ? metricsCtx.getOtelContext() : current;
  }

  private static boolean hasHeader(HttpHeaders headers, String key) {
    Object existing = headers.get(key);
    if (existing == null || Data.isNull(existing)) {
      return false;
    }
    if (existing instanceof Collection) {
      for (Object item : (Collection<?>) existing) {
        if (item != null && !Data.isNull(item)) {
          return true;
        }
      }
      return false;
    }
    return true;
  }

  private static final class TraceContextHttpInitializer implements HttpRequestInitializer {
    private final @Nullable HttpRequestInitializer delegate;

    private TraceContextHttpInitializer(@Nullable HttpRequestInitializer delegate) {
      this.delegate = delegate;
    }

    @Override
    public void initialize(HttpRequest request) throws IOException {
      if (delegate != null) {
        delegate.initialize(request);
      }
      request.setInterceptor(new TraceContextHttpInterceptor(request.getInterceptor()));
    }
  }

  private static final class TraceContextHttpInterceptor implements HttpExecuteInterceptor {
    private final @Nullable HttpExecuteInterceptor delegate;

    private TraceContextHttpInterceptor(@Nullable HttpExecuteInterceptor delegate) {
      this.delegate = delegate;
    }

    @Override
    public void intercept(HttpRequest request) throws IOException {
      if (delegate != null) {
        delegate.intercept(request);
      }
      inject(Context.current(), request.getHeaders());
    }
  }

  @VisibleForTesting
  static final class TraceContextClientInterceptor implements ClientInterceptor {
    private static final TraceContextClientInterceptor INSTANCE =
        new TraceContextClientInterceptor(GRPC_SETTER);
    private static final TraceContextClientInterceptor SKIP_TRACESTATE_INSTANCE =
        new TraceContextClientInterceptor(GRPC_SKIP_TRACESTATE_SETTER);

    private final TextMapSetter<Metadata> setter;

    private TraceContextClientInterceptor(TextMapSetter<Metadata> setter) {
      this.setter = setter;
    }

    @Override
    public <ReqT, RespT> ClientCall<ReqT, RespT> interceptCall(
        MethodDescriptor<ReqT, RespT> method, CallOptions callOptions, Channel next) {
      Context context = resolveGrpcContext(callOptions);
      if (!Span.fromContext(context).getSpanContext().isValid()) {
        return next.newCall(method, callOptions);
      }
      return new SimpleForwardingClientCall<ReqT, RespT>(next.newCall(method, callOptions)) {
        @Override
        public void start(Listener<RespT> responseListener, Metadata headers) {
          inject(context, headers, setter);
          super.start(responseListener, headers);
        }
      };
    }
  }
}

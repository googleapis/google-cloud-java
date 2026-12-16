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

import com.google.api.core.ApiClock;
import com.google.common.annotations.VisibleForTesting;
import com.google.storage.v2.BidiWriteObjectRequest;
import com.google.storage.v2.WriteObjectRequest;
import io.grpc.Attributes;
import io.grpc.CallOptions;
import io.grpc.Channel;
import io.grpc.ClientCall;
import io.grpc.ClientInterceptor;
import io.grpc.ClientStreamTracer;
import io.grpc.ForwardingClientCall.SimpleForwardingClientCall;
import io.grpc.ForwardingClientCallListener.SimpleForwardingClientCallListener;
import io.grpc.Grpc;
import io.grpc.Metadata;
import io.grpc.MethodDescriptor;
import io.grpc.Status;
import io.opentelemetry.context.Context;
import io.opentelemetry.context.Scope;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Consumer;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

/**
 * {@link ClientInterceptor} that records {@code rpc.client.call.duration} and {@code
 * gcp.storage.client.ttfb} for gRPC calls, and publishes the peer-detected {@code network.path} to
 * the call's {@link StorageMetricsContext}.
 *
 * <p>Resolves {@link StorageMetricsContext} from {@link CallOptions} first (which survives thread
 * hops) and falls back to {@link StorageMetricsContext#fromContext(Context)} from {@code
 * Context.current()} when {@link CallOptions} does not carry one (e.g., GAX paged calls).
 *
 * <p>gRPC {@code gcp.storage.client.ttfb} is recorded on the first response message; calls that
 * close with a trailers-only status and no message (such as trailers-only server errors, unlike
 * HTTP {@code 4xx}/{@code 5xx}) record no TTFB sample.
 *
 * <p>When debug metrics are enabled, {@code gcp.storage.client.request.active} is incremented when
 * a call starts and decremented once on {@code onClose} (or if {@code start} throws).
 *
 * <p>When debug metrics are enabled, {@code gcp.storage.client.server.duration} is decoded from the
 * {@code grpc-server-stats-bin} trailer and recorded on every close regardless of status; calls
 * without a well-formed trailer record nothing.
 *
 * <p>{@code gcp.storage.client.server.unreached} is recorded when a call closes without
 * server-reachability markers (CloudPath and unknown: client aborts excluded; DirectPath:
 * pre-server failures only).
 *
 * <p>When debug metrics are enabled, {@code gcp.storage.client.network.io} records per-stream
 * compressed gRPC message payload bytes once on {@code streamClosed}, so long-lived streams report
 * bytes on close rather than incrementally.
 *
 * <p>Server-streaming calls closed with {@code CANCELLED} because of a GAX {@code Watchdog} timeout
 * are tagged {@code error.type = TIMEOUT}.
 *
 * <p>When debug metrics are enabled, {@code gcp.storage.client.stall.duration} records the time
 * since the last received response or call start on a streaming read attempt that was aborted by a
 * client-side stall timeout.
 */
@NullMarked
final class StorageGrpcMetricsInterceptor implements ClientInterceptor {

  @VisibleForTesting
  static final Metadata.Key<byte[]> GRPC_SERVER_STATS_BIN_KEY =
      Metadata.Key.of("grpc-server-stats-bin", Metadata.BINARY_BYTE_MARSHALLER);

  @VisibleForTesting
  static final Metadata.Key<String> UPLOADER_UPLOAD_ID_KEY =
      Metadata.Key.of("x-guploader-uploadid", Metadata.ASCII_STRING_MARSHALLER);

  @VisibleForTesting
  static final Metadata.Key<String> GFE_SERVICE_TIME_KEY =
      Metadata.Key.of("x-goog-gfe-service-time", Metadata.ASCII_STRING_MARSHALLER);

  private final StorageClientMetrics metrics;
  private final ApiClock clock;

  StorageGrpcMetricsInterceptor(StorageClientMetrics metrics, ApiClock clock) {
    this.metrics = requireNonNull(metrics, "metrics cannot be null");
    this.clock = StorageClientMetrics.monotonicClock(requireNonNull(clock, "clock cannot be null"));
  }

  @Override
  public <ReqT, RespT> ClientCall<ReqT, RespT> interceptCall(
      MethodDescriptor<ReqT, RespT> method, CallOptions callOptions, Channel next) {
    String rpcMethod = method.getFullMethodName();
    StorageMetricsContext fromCallOptions = StorageMetricsContext.from(callOptions);
    StorageMetricsContext metricsCtx =
        fromCallOptions != null
            ? fromCallOptions
            : StorageMetricsContext.fromContext(Context.current());
    Context otelContext = metricsCtx != null ? metricsCtx.getOtelContext() : Context.current();
    String operationName =
        metricsCtx != null
            ? metricsCtx.getOperationName()
            : defaultOperationName(
                requireNonNull(method.getBareMethodName(), "bareMethod cannot be null"));

    boolean serverStreaming = method.getType() == MethodDescriptor.MethodType.SERVER_STREAMING;
    boolean trackStall = serverStreaming && metrics.getStallDuration() != null;
    CallOptions effectiveCallOptions =
        metrics.getNetworkIo() != null
            ? callOptions.withStreamTracerFactory(new NetworkIoTracerFactory(metrics, otelContext))
            : callOptions;

    return new SimpleForwardingClientCall<ReqT, RespT>(next.newCall(method, effectiveCallOptions)) {
      private final AtomicBoolean ttfbRecorded = new AtomicBoolean(false);
      private final AtomicBoolean ttfbReanchored = new AtomicBoolean(false);
      private final AtomicLong ttfbStartNanos = new AtomicLong();

      @Override
      public void start(Listener<RespT> responseListener, Metadata headers) {
        long startTimeNanos = clock.nanoTime();
        ttfbStartNanos.set(startTimeNanos);
        AtomicBoolean activeReleased = new AtomicBoolean(false);
        metrics.recordRequestActive(otelContext, operationName, 1L);

        try {
          startWithMetrics(responseListener, headers, startTimeNanos, activeReleased);
        } catch (RuntimeException | Error e) {
          // Per the ClientCall contract, onClose is not delivered when start throws, so balance
          // the +1 here. A misbehaving downstream call may still have closed the listener inline
          // before throwing, so releaseActive() ensures the -1 is recorded only once.
          try {
            releaseActive(activeReleased);
          } catch (Throwable suppressed) {
            e.addSuppressed(suppressed);
          }
          throw e;
        }
      }

      private void releaseActive(AtomicBoolean activeReleased) {
        if (activeReleased.compareAndSet(false, true)) {
          metrics.recordRequestActive(otelContext, operationName, -1L);
        }
      }

      private void startWithMetrics(
          Listener<RespT> responseListener,
          Metadata headers,
          long startTimeNanos,
          AtomicBoolean activeReleased) {
        super.start(
            new SimpleForwardingClientCallListener<RespT>(responseListener) {
              private boolean receivedServerHeaders;
              private boolean headerHasGfeMarker;
              private long lastActivityNanos = startTimeNanos;

              @Override
              public void onHeaders(Metadata headers) {
                receivedServerHeaders = true;
                if (hasNonEmptyMetadata(headers, UPLOADER_UPLOAD_ID_KEY)
                    || hasNonEmptyMetadata(headers, GFE_SERVICE_TIME_KEY)) {
                  headerHasGfeMarker = true;
                }
                if (metricsCtx != null) {
                  metricsCtx.setNetworkPath(detectNetworkPath(getAttributes()));
                }
                super.onHeaders(headers);
              }

              @Override
              public void onMessage(@Nullable RespT message) {
                try {
                  try {
                    // The first response message from the server (including metadata-only
                    // responses for 0-byte objects) marks Time To First Byte (TTFB).
                    if (ttfbRecorded.compareAndSet(false, true)) {
                      long ttfbStart = ttfbStartNanos.get();
                      long now = clock.nanoTime();
                      double ttfbSeconds = Math.max(0L, now - ttfbStart) / 1_000_000_000.0;
                      String networkPath = detectNetworkPath(getAttributes());
                      metrics.recordTtfb(otelContext, operationName, ttfbSeconds, networkPath);
                    }
                  } finally {
                    super.onMessage(message);
                  }
                } finally {
                  if (trackStall) {
                    lastActivityNanos = clock.nanoTime();
                  }
                }
              }

              @Override
              public void onClose(Status status, Metadata trailers) {
                long endTimeNanos = clock.nanoTime();
                boolean trackWatchdogScope =
                    serverStreaming && status.getCode() == Status.Code.CANCELLED;
                // Only server-streaming CANCELLED closes wrap super.onClose in enterWatchdogScope,
                // so ReadObjectObserver.onErrorImpl can synchronously report whether GAX Watchdog
                // caused the cancellation before unblocking/blocking on open/queue; other statuses
                // and RPC types record metrics and release active count beforehand.
                if (!trackWatchdogScope) {
                  Throwable primary = null;
                  try {
                    recordOnCloseMetrics(
                        /* watchdogTimedOut= */ false, endTimeNanos, status, trailers);
                  } catch (RuntimeException | Error e) {
                    primary = e;
                    throw e;
                  } finally {
                    try {
                      releaseActive(activeReleased);
                    } catch (RuntimeException | Error e) {
                      if (primary == null) {
                        throw e;
                      }
                      primary.addSuppressed(e);
                    } finally {
                      super.onClose(status, trailers);
                    }
                  }
                  return;
                }
                WatchdogCloseRecorder onWatchdogResult =
                    new WatchdogCloseRecorder(
                        watchdogTimedOut ->
                            recordOnCloseMetrics(watchdogTimedOut, endTimeNanos, status, trailers),
                        () -> releaseActive(activeReleased));
                try (Scope ignore = StorageMetricsContext.enterWatchdogScope(onWatchdogResult)) {
                  super.onClose(status, trailers);
                } finally {
                  // No-op if the observer already reported; otherwise records as non-watchdog.
                  onWatchdogResult.accept(/* watchdogTimedOut= */ false);
                }
                onWatchdogResult.rethrowIfFailed();
              }

              private void recordOnCloseMetrics(
                  boolean watchdogTimedOut, long endTimeNanos, Status status, Metadata trailers) {
                double durationSeconds = (endTimeNanos - startTimeNanos) / 1_000_000_000.0;
                String networkPath = detectNetworkPath(getAttributes());
                if (metricsCtx != null) {
                  metricsCtx.setNetworkPath(networkPath);
                }
                String statusCode = status.getCode().name();
                String errorType =
                    watchdogTimedOut
                        ? StorageErrorTypeMapper.STATUS_TIMEOUT
                        : StorageErrorTypeMapper.mapGrpcStatus(status);

                metrics.recordRpcCallDuration(
                    otelContext, durationSeconds, rpcMethod, statusCode, networkPath, errorType);
                // Null when debug metrics are disabled and the trailer has not been decoded.
                @Nullable Boolean hasServerDuration = null;
                if (metrics.getServerDuration() != null) {
                  double serverDurationSeconds = decodeServerDurationSeconds(trailers);
                  hasServerDuration = serverDurationSeconds >= 0.0;
                  if (hasServerDuration) {
                    metrics.recordServerDuration(
                        otelContext, operationName, serverDurationSeconds, networkPath);
                  }
                }
                if (isServerUnreached(
                    networkPath,
                    errorType,
                    hasServerDuration,
                    receivedServerHeaders,
                    headerHasGfeMarker,
                    trailers)) {
                  metrics.recordServerUnreached(otelContext, operationName, networkPath, errorType);
                }
                if (watchdogTimedOut && trackStall) {
                  double stallSeconds =
                      Math.max(0L, endTimeNanos - lastActivityNanos) / 1_000_000_000.0;
                  metrics.recordStallDuration(
                      otelContext, stallSeconds, operationName, rpcMethod, networkPath);
                }
              }
            },
            headers);
      }

      @Override
      public void sendMessage(ReqT message) {
        // Re-anchor write TTFB once on a response-requesting write message (or halfClose below).
        if (!ttfbRecorded.get()
            && requestsWriteResponse(message)
            && ttfbReanchored.compareAndSet(false, true)) {
          ttfbStartNanos.set(clock.nanoTime());
        }
        super.sendMessage(message);
      }

      @Override
      public void halfClose() {
        // Non-finalizing client-streaming WriteObject chunks (finish_write=false) trigger the
        // server response via halfClose().
        if (method.getType() == MethodDescriptor.MethodType.CLIENT_STREAMING
            && !ttfbRecorded.get()
            && ttfbReanchored.compareAndSet(false, true)) {
          ttfbStartNanos.set(clock.nanoTime());
        }
        super.halfClose();
      }
    };
  }

  /** Returns {@code grpc-server-stats-bin} seconds, or {@code -1.0} if absent or invalid. */
  @VisibleForTesting
  static double decodeServerDurationSeconds(Metadata trailers) {
    byte[] bytes = trailers.get(GRPC_SERVER_STATS_BIN_KEY);
    // Census ServerStats binary encoding: version (0x00), field ID (0x00), 8-byte LE int64 nanos.
    // Any additional trailing fields are ignored.
    if (bytes == null || bytes.length < 10 || bytes[0] != 0 || bytes[1] != 0) {
      return -1.0;
    }
    long nanos = ByteBuffer.wrap(bytes, 2, 8).order(ByteOrder.LITTLE_ENDIAN).getLong();
    return nanos >= 0 ? nanos / 1_000_000_000.0 : -1.0;
  }

  @VisibleForTesting
  static String defaultOperationName(String bareMethod) {
    switch (bareMethod) {
      case "BidiReadObject":
        return "ReadObject";
      case "BidiWriteObject":
      case "StartResumableWrite":
      case "QueryWriteStatus":
        return "WriteObject";
      default:
        return bareMethod;
    }
  }

  @VisibleForTesting
  static boolean requestsWriteResponse(Object message) {
    if (message instanceof BidiWriteObjectRequest) {
      BidiWriteObjectRequest req = (BidiWriteObjectRequest) message;
      return req.getStateLookup() || req.getFinishWrite();
    }
    if (message instanceof WriteObjectRequest) {
      return ((WriteObjectRequest) message).getFinishWrite();
    }
    return false;
  }

  static String detectNetworkPath(Attributes callAttributes) {
    SocketAddress remoteAddr = callAttributes.get(Grpc.TRANSPORT_ATTR_REMOTE_ADDR);
    if (remoteAddr instanceof InetSocketAddress) {
      InetAddress inetAddr = ((InetSocketAddress) remoteAddr).getAddress();
      if (inetAddr != null) {
        return isDirectPathIp(inetAddr)
            ? StorageClientMetrics.NETWORK_PATH_DIRECTPATH
            : StorageClientMetrics.NETWORK_PATH_CLOUDPATH;
      }
    }
    return StorageClientMetrics.NETWORK_PATH_UNKNOWN;
  }

  static boolean isDirectPathIp(InetAddress addr) {
    byte[] b = addr.getAddress();
    if (b.length == 4) {
      // DirectPath IPv4 range: 34.126.0.0/18.
      return b[0] == 34 && b[1] == 126 && (b[2] & 0xC0) == 0;
    }
    if (b.length == 16) {
      // DirectPath IPv6 range: 2001:4860:8040::/42.
      return b[0] == 0x20
          && b[1] == 0x01
          && b[2] == 0x48
          && b[3] == 0x60
          && b[4] == (byte) 0x80
          && (b[5] & 0xC0) == 0x40;
    }
    return false;
  }

  private static boolean isServerUnreached(
      String networkPath,
      String errorType,
      @Nullable Boolean hasServerDuration,
      boolean receivedServerHeaders,
      boolean headerHasGfeMarker,
      Metadata trailers) {
    if (StorageClientMetrics.NETWORK_PATH_DIRECTPATH.equals(networkPath)) {
      return StorageErrorTypeMapper.isPreServerErrorType(errorType)
          && !receivedServerHeaders
          && trailers.keys().isEmpty();
    }
    return !isAmbiguousClientAbort(errorType)
        && !Boolean.TRUE.equals(hasServerDuration)
        && !headerHasGfeMarker
        && !hasNonEmptyMetadata(trailers, UPLOADER_UPLOAD_ID_KEY)
        && !hasNonEmptyMetadata(trailers, GFE_SERVICE_TIME_KEY)
        // Decode the trailer only if onClose did not already decode it.
        && (hasServerDuration != null || decodeServerDurationSeconds(trailers) < 0.0);
  }

  private static boolean isAmbiguousClientAbort(String errorType) {
    return StorageErrorTypeMapper.STATUS_CANCELLED.equals(errorType)
        || StorageErrorTypeMapper.STATUS_TIMEOUT.equals(errorType)
        || StorageErrorTypeMapper.STATUS_DEADLINE_EXCEEDED.equals(errorType);
  }

  private static boolean hasNonEmptyMetadata(Metadata metadata, Metadata.Key<String> key) {
    String value = metadata.get(key);
    return value != null && !value.isEmpty();
  }

  /**
   * {@link ClientStreamTracer.Factory} that tracks compressed gRPC message payload bytes per stream
   * via {@link ClientStreamTracer#outboundWireSize} and {@link ClientStreamTracer#inboundWireSize}
   * (excluding gRPC/HTTP/2 framing, header and trailer metadata, unconsumed inbound HTTP/2
   * receive-window bytes, and TLS overhead). Uses the public gRPC {@link ClientStreamTracer} API
   * rather than hooking {@code grpc-netty-shaded} socket internals, matching {@code grpc-java}
   * OpenTelemetry conventions, and attributes bytes to each stream's transport {@code network.path}
   * on {@link ClientStreamTracer#streamClosed}.
   */
  private static final class NetworkIoTracerFactory extends ClientStreamTracer.Factory {
    private final StorageClientMetrics metrics;
    private final Context otelContext;

    NetworkIoTracerFactory(StorageClientMetrics metrics, Context otelContext) {
      this.metrics = metrics;
      this.otelContext = otelContext;
    }

    @Override
    public ClientStreamTracer newClientStreamTracer(
        ClientStreamTracer.StreamInfo info, Metadata headers) {
      return new ClientStreamTracer() {
        private final AtomicLong outboundBytes = new AtomicLong();
        private final AtomicLong inboundBytes = new AtomicLong();
        private volatile String streamNetworkPath = StorageClientMetrics.NETWORK_PATH_UNKNOWN;

        @Override
        public void streamCreated(Attributes transportAttrs, Metadata headers) {
          streamNetworkPath = detectNetworkPath(transportAttrs);
        }

        @Override
        public void outboundWireSize(long bytes) {
          if (bytes > 0) {
            outboundBytes.addAndGet(bytes);
          }
        }

        @Override
        public void inboundWireSize(long bytes) {
          if (bytes > 0) {
            inboundBytes.addAndGet(bytes);
          }
        }

        @Override
        public void streamClosed(Status status) {
          try {
            metrics.recordNetworkIo(
                otelContext, streamNetworkPath, outboundBytes.get(), inboundBytes.get());
          } catch (RuntimeException ignored) {
            // Do not abort gRPC's StatsTraceContext.streamClosed before listener.onClose runs.
          }
        }
      };
    }
  }

  /**
   * Records close metrics and releases the active request at most once, deferring any {@link
   * RuntimeException} so the downstream {@code super.onClose} can complete.
   */
  private static final class WatchdogCloseRecorder implements Consumer<Boolean> {
    private final Consumer<Boolean> recordMetrics;
    private final Runnable releaseActive;
    private boolean recorded;
    private @Nullable RuntimeException deferredFailure;

    WatchdogCloseRecorder(Consumer<Boolean> recordMetrics, Runnable releaseActive) {
      this.recordMetrics = recordMetrics;
      this.releaseActive = releaseActive;
    }

    @Override
    public void accept(Boolean watchdogTimedOut) {
      if (recorded) {
        return;
      }
      recorded = true;
      Error primaryError = null;
      try {
        recordMetrics.accept(watchdogTimedOut);
      } catch (RuntimeException e) {
        deferredFailure = e;
      } catch (Error e) {
        primaryError = e;
        throw e;
      } finally {
        try {
          releaseActive.run();
        } catch (RuntimeException e) {
          if (primaryError != null) {
            primaryError.addSuppressed(e);
          } else if (deferredFailure != null) {
            deferredFailure.addSuppressed(e);
          } else {
            deferredFailure = e;
          }
        } catch (Error e) {
          if (primaryError == null) {
            if (deferredFailure != null) {
              e.addSuppressed(deferredFailure);
              deferredFailure = null;
            }
            throw e;
          }
          primaryError.addSuppressed(e);
        }
      }
    }

    void rethrowIfFailed() {
      if (deferredFailure != null) {
        throw deferredFailure;
      }
    }
  }
}

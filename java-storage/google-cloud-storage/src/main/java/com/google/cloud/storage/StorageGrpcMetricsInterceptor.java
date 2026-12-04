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
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

/**
 * {@link ClientInterceptor} that instruments outgoing gRPC calls to record OpenTelemetry client
 * metrics.
 */
@NullMarked
final class StorageGrpcMetricsInterceptor implements ClientInterceptor {

  static final Metadata.Key<byte[]> GRPC_SERVER_STATS_BIN_KEY =
      Metadata.Key.of("grpc-server-stats-bin", Metadata.BINARY_BYTE_MARSHALLER);
  static final Metadata.Key<String> UPLOADER_UPLOAD_ID_KEY =
      Metadata.Key.of("x-guploader-uploadid", Metadata.ASCII_STRING_MARSHALLER);

  private final StorageClientMetrics metrics;
  private final ApiClock clock;

  StorageGrpcMetricsInterceptor(StorageClientMetrics metrics, ApiClock clock) {
    this.metrics = requireNonNull(metrics, "metrics cannot be null");
    this.clock = requireNonNull(clock, "clock cannot be null");
  }

  @Override
  public <ReqT, RespT> ClientCall<ReqT, RespT> interceptCall(
      MethodDescriptor<ReqT, RespT> method, CallOptions callOptions, Channel next) {
    String rpcMethod = method.getFullMethodName();
    StorageMetricsContext metricsCtx = StorageMetricsContext.from(callOptions);
    Context otelContext = metricsCtx != null ? metricsCtx.getOtelContext() : Context.current();
    String operationName =
        metricsCtx != null
            ? metricsCtx.getOperationName()
            : defaultOperationName(method.getBareMethodName());

    CallOptions effectiveCallOptions =
        metrics.getNetworkIo() != null
            ? callOptions.withStreamTracerFactory(new NetworkIoTracerFactory(metrics, otelContext))
            : callOptions;

    return new SimpleForwardingClientCall<ReqT, RespT>(next.newCall(method, effectiveCallOptions)) {
      private final AtomicBoolean ttfbRecorded = new AtomicBoolean(false);
      private final AtomicBoolean ttfbReanchored = new AtomicBoolean(false);
      private final AtomicLong ttfbStartNanos = new AtomicLong();
      private final AtomicBoolean activeReleased = new AtomicBoolean(false);

      @Override
      public void start(Listener<RespT> responseListener, Metadata headers) {
        long startTimeNanos = clock.nanoTime();
        ttfbStartNanos.set(startTimeNanos);
        metrics.recordRequestActive(otelContext, operationName, 1L);

        try {
          startWithMetrics(responseListener, headers, startTimeNanos);
        } catch (RuntimeException | Error e) {
          // Per the ClientCall contract, onClose is not delivered when start throws, so balance
          // the +1 here. A misbehaving downstream call may still have closed the listener inline
          // before throwing, so releaseActive() ensures the -1 is recorded only once.
          releaseActive();
          throw e;
        }
      }

      private void releaseActive() {
        if (activeReleased.compareAndSet(false, true)) {
          metrics.recordRequestActive(otelContext, operationName, -1L);
        }
      }

      private void startWithMetrics(
          Listener<RespT> responseListener, Metadata headers, long startTimeNanos) {
        super.start(
            new SimpleForwardingClientCallListener<RespT>(responseListener) {
              private boolean receivedServerHeaders;
              private boolean headerHasUploadId;
              private long lastActivityNanos = startTimeNanos;

              @Override
              public void onHeaders(Metadata headers) {
                receivedServerHeaders = true;
                if (hasNonEmptyMetadata(headers, UPLOADER_UPLOAD_ID_KEY)) {
                  headerHasUploadId = true;
                }
                if (metricsCtx != null) {
                  metricsCtx.setNetworkPath(detectNetworkPath(getAttributes()));
                }
                super.onHeaders(headers);
              }

              @Override
              public void onMessage(@Nullable RespT message) {
                // The first response message from the server (including metadata-only
                // responses for 0-byte objects) marks Time To First Byte (TTFB).
                if (ttfbRecorded.compareAndSet(false, true)) {
                  long ttfbStart = ttfbStartNanos.get();
                  long now = clock.nanoTime();
                  double ttfbSeconds = Math.max(0L, now - ttfbStart) / 1_000_000_000.0;
                  String networkPath = detectNetworkPath(getAttributes());
                  metrics.recordTtfb(otelContext, operationName, ttfbSeconds, networkPath);
                }
                try {
                  super.onMessage(message);
                } finally {
                  lastActivityNanos = clock.nanoTime();
                }
              }

              @Override
              public void onClose(Status status, Metadata trailers) {
                long endTimeNanos = clock.nanoTime();
                String networkPath = detectNetworkPath(getAttributes());
                if (metricsCtx != null) {
                  metricsCtx.setNetworkPath(networkPath);
                }
                if (status.getCode() != Status.Code.CANCELLED) {
                  try {
                    recordOnCloseMetrics(
                        /* watchdogTimedOut= */ false, endTimeNanos, networkPath, status, trailers);
                  } finally {
                    super.onClose(status, trailers);
                  }
                  return;
                }
                boolean[] recordedOnClose = {false};
                Runnable onWatchdogTimeout =
                    () -> {
                      if (!recordedOnClose[0]) {
                        recordedOnClose[0] = true;
                        recordOnCloseMetrics(
                            /* watchdogTimedOut= */ true,
                            endTimeNanos,
                            networkPath,
                            status,
                            trailers);
                      }
                    };
                try (Scope ignore = StorageMetricsContext.enterWatchdogScope(onWatchdogTimeout)) {
                  super.onClose(status, trailers);
                } finally {
                  if (!recordedOnClose[0]) {
                    recordOnCloseMetrics(
                        /* watchdogTimedOut= */ false, endTimeNanos, networkPath, status, trailers);
                  }
                }
              }

              private void recordOnCloseMetrics(
                  boolean watchdogTimedOut,
                  long endTimeNanos,
                  String networkPath,
                  Status status,
                  Metadata trailers) {
                try {
                  double durationSeconds = (endTimeNanos - startTimeNanos) / 1_000_000_000.0;
                  String statusCode = status.getCode().name();
                  String errorType =
                      watchdogTimedOut
                          ? StorageErrorTypeMapper.STATUS_TIMEOUT
                          : StorageErrorTypeMapper.mapGrpcStatus(status);

                  metrics.recordRpcCallDuration(
                      otelContext, durationSeconds, rpcMethod, statusCode, networkPath, errorType);
                  double serverDurationSeconds = decodeServerDurationSeconds(trailers);
                  if (serverDurationSeconds >= 0.0) {
                    metrics.recordServerDuration(
                        otelContext, serverDurationSeconds, operationName, networkPath);
                  }
                  if (isServerUnreached(
                      networkPath,
                      status,
                      errorType,
                      serverDurationSeconds >= 0.0,
                      receivedServerHeaders,
                      headerHasUploadId,
                      trailers)) {
                    metrics.recordServerUnreached(
                        otelContext, operationName, networkPath, errorType);
                  }
                  if (watchdogTimedOut) {
                    double stallSeconds =
                        Math.max(0L, endTimeNanos - lastActivityNanos) / 1_000_000_000.0;
                    metrics.recordStallDuration(
                        otelContext, stallSeconds, operationName, rpcMethod, networkPath);
                  }
                } finally {
                  releaseActive();
                }
              }
            },
            headers);
      }

      @Override
      public void sendMessage(ReqT message) {
        if (!ttfbRecorded.get()
            && isWriteFlush(message)
            && ttfbReanchored.compareAndSet(false, true)) {
          ttfbStartNanos.set(clock.nanoTime());
        }
        super.sendMessage(message);
      }

      @Override
      public void halfClose() {
        if (method.getType() == MethodDescriptor.MethodType.CLIENT_STREAMING
            && !ttfbRecorded.get()
            && ttfbReanchored.compareAndSet(false, true)) {
          ttfbStartNanos.set(clock.nanoTime());
        }
        super.halfClose();
      }
    };
  }

  static double decodeServerDurationSeconds(Metadata trailers) {
    byte[] bytes = trailers.get(GRPC_SERVER_STATS_BIN_KEY);
    // Census ServerStats binary encoding: version (0x00), field ID (0x00), 8-byte LE uint64 nanos.
    // Any additional trailing fields are ignored.
    if (bytes == null || bytes.length < 10 || bytes[0] != 0 || bytes[1] != 0) {
      return -1.0;
    }
    long nanos = ByteBuffer.wrap(bytes, 2, 8).order(ByteOrder.LITTLE_ENDIAN).getLong();
    return nanos >= 0 ? nanos / 1_000_000_000.0 : -1.0;
  }

  static String defaultOperationName(@Nullable String bareMethod) {
    if (bareMethod == null || bareMethod.isEmpty()) {
      return "UNKNOWN";
    }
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

  static boolean isWriteFlush(@Nullable Object message) {
    if (message instanceof BidiWriteObjectRequest) {
      BidiWriteObjectRequest req = (BidiWriteObjectRequest) message;
      return req.getFlush() || req.getFinishWrite();
    }
    if (message instanceof WriteObjectRequest) {
      return ((WriteObjectRequest) message).getFinishWrite();
    }
    return false;
  }

  static String detectNetworkPath(@Nullable Attributes callAttributes) {
    SocketAddress remoteAddr =
        callAttributes != null ? callAttributes.get(Grpc.TRANSPORT_ATTR_REMOTE_ADDR) : null;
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
      // 34.126.0.0/18
      return b[0] == 34 && b[1] == 126 && (b[2] & 0xC0) == 0;
    }
    if (b.length == 16) {
      // 2001:4860:8040::/42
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
      Status status,
      String errorType,
      boolean hasServerDuration,
      boolean receivedServerHeaders,
      boolean headerHasUploadId,
      Metadata trailers) {
    if (StorageClientMetrics.NETWORK_PATH_DIRECTPATH.equals(networkPath)) {
      boolean reached =
          hasServerDuration || receivedServerHeaders || !trailers.keys().isEmpty() || status.isOk();
      return !reached && StorageErrorTypeMapper.isPreServerErrorType(errorType);
    }
    boolean hasUploadId =
        headerHasUploadId || hasNonEmptyMetadata(trailers, UPLOADER_UPLOAD_ID_KEY);
    boolean reached = hasServerDuration || hasUploadId;
    return !reached && !isAmbiguousClientAbort(errorType);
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
   * {@link ClientStreamTracer.Factory} that tracks gRPC framed/deframed message wire bytes per
   * stream via {@link ClientStreamTracer#outboundWireSize} and {@link
   * ClientStreamTracer#inboundWireSize} (excluding unconsumed HTTP/2 flow-control window bytes and
   * TLS overhead). Uses the public gRPC {@link ClientStreamTracer} API rather than hooking {@code
   * grpc-netty-shaded} socket internals, matching {@code grpc-java} OpenTelemetry conventions, and
   * attributes bytes to each stream's transport {@code network.path} on {@link
   * ClientStreamTracer#streamClosed}.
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
        private final AtomicBoolean flushed = new AtomicBoolean(false);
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
          if (flushed.compareAndSet(false, true)) {
            metrics.recordNetworkIo(
                otelContext, streamNetworkPath, outboundBytes.get(), inboundBytes.get());
          }
        }
      };
    }
  }
}

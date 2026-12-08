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
import static org.junit.Assert.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.same;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.google.api.client.http.HttpHeaders;
import com.google.api.client.http.HttpResponseException;
import com.google.api.client.http.LowLevelHttpRequest;
import com.google.api.client.http.LowLevelHttpResponse;
import com.google.api.client.json.gson.GsonFactory;
import com.google.api.client.testing.http.MockHttpTransport;
import com.google.api.client.testing.http.MockLowLevelHttpRequest;
import com.google.api.client.testing.http.MockLowLevelHttpResponse;
import com.google.api.core.ApiClock;
import com.google.api.core.ApiFuture;
import com.google.api.core.ApiFutures;
import com.google.api.core.NanoClock;
import com.google.api.core.SettableApiFuture;
import com.google.api.gax.grpc.GrpcCallContext;
import com.google.api.gax.grpc.GrpcStatusCode;
import com.google.api.gax.retrying.RetrySettings;
import com.google.api.gax.rpc.ApiException;
import com.google.api.gax.rpc.StatusCode;
import com.google.api.services.storage.model.StorageObject;
import com.google.auth.ServiceAccountSigner.SigningException;
import com.google.cloud.NoCredentials;
import com.google.cloud.ReadChannel;
import com.google.cloud.RestorableState;
import com.google.cloud.ServiceOptions;
import com.google.cloud.WriteChannel;
import com.google.cloud.storage.BufferedReadableByteChannelSession.BufferedReadableByteChannel;
import com.google.cloud.storage.BufferedWritableByteChannelSession.BufferedWritableByteChannel;
import com.google.cloud.storage.Conversions.Decoder;
import com.google.cloud.storage.UnifiedOpts.Opts;
import com.google.cloud.storage.ZeroCopySupport.DisposableByteString;
import com.google.cloud.storage.it.ChecksummedTestContent;
import com.google.cloud.storage.spi.StorageRpcFactory;
import com.google.cloud.storage.spi.v1.StorageRpc;
import com.google.common.io.ByteStreams;
import com.google.protobuf.ByteString;
import com.google.storage.v2.BidiReadObjectRequest;
import com.google.storage.v2.BidiReadObjectResponse;
import com.google.storage.v2.BucketName;
import com.google.storage.v2.ObjectRangeData;
import com.google.storage.v2.ReadObjectRequest;
import com.google.storage.v2.ReadObjectResponse;
import com.google.storage.v2.ReadRange;
import com.google.storage.v2.StorageGrpc.StorageImplBase;
import io.grpc.CallOptions;
import io.grpc.Status;
import io.grpc.StatusException;
import io.grpc.StatusRuntimeException;
import io.grpc.stub.StreamObserver;
import io.opentelemetry.api.common.AttributeKey;
import io.opentelemetry.api.common.Attributes;
import io.opentelemetry.context.Context;
import io.opentelemetry.context.ContextKey;
import io.opentelemetry.context.Scope;
import io.opentelemetry.sdk.metrics.SdkMeterProvider;
import io.opentelemetry.sdk.metrics.data.HistogramPointData;
import io.opentelemetry.sdk.metrics.data.LongPointData;
import io.opentelemetry.sdk.metrics.data.MetricData;
import io.opentelemetry.sdk.testing.exporter.InMemoryMetricReader;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.SequenceInputStream;
import java.io.UncheckedIOException;
import java.lang.reflect.Field;
import java.net.ConnectException;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;
import java.nio.ByteBuffer;
import java.nio.channels.Channels;
import java.nio.channels.FileChannel;
import java.nio.channels.ReadableByteChannel;
import java.nio.channels.ScatteringByteChannel;
import java.nio.channels.SeekableByteChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Function;
import javax.net.ssl.SSLException;
import org.jspecify.annotations.Nullable;
import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

public final class StorageMetricsContextTest {

  @Rule public final TemporaryFolder tempFolder = new TemporaryFolder();

  private InMemoryMetricReader reader;
  private SdkMeterProvider provider;
  private StorageClientMetrics metrics;

  @Before
  public void setUp() {
    resetMetrics();
  }

  @After
  public void tearDown() {
    if (provider != null) {
      provider.close();
    }
  }

  private void resetMetrics() {
    if (provider != null) {
      provider.close();
    }
    reader = InMemoryMetricReader.create();
    provider = SdkMeterProvider.builder().registerMetricReader(reader).build();
    metrics = StorageClientMetrics.create(provider, true, false);
  }

  @Test
  public void create_initializesDefaultState() {
    StorageMetricsContext context = StorageMetricsContext.create("GetObject");

    assertThat(context.getMetrics()).isNull();
    assertThat(context.getOperationName()).isEqualTo("GetObject");
    assertThat(context.getStartTimeNanos()).isGreaterThan(0L);
    assertThat(context.getElapsedSeconds()).isAtLeast(0.0);
    assertThat(context.getAttemptCount()).isEqualTo(0);
    assertThat(context.getRequestBytes()).isEqualTo(0L);
    assertThat(context.getResponseBytes()).isEqualTo(0L);
    assertThat(context.getBaseAttributes()).isEqualTo(Attributes.empty());
    assertThat(context.getOtelContext()).isSameInstanceAs(Context.current());
  }

  @Test
  public void create_withOtelContext() {
    Context customContext = Context.root();
    StorageMetricsContext context =
        StorageMetricsContext.create("GetObject", Attributes.empty(), customContext);
    assertThat(context.getOtelContext()).isSameInstanceAs(customContext);
  }

  @Test
  public void create_withApiClock_usesClockForStartAndElapsedTime() {
    AtomicLong fakeNanos = new AtomicLong(1_000_000_000L);
    ApiClock fakeClock = fakeClock(fakeNanos);

    StorageMetricsContext context =
        StorageMetricsContext.create(metrics, "GetObject", Attributes.empty(), fakeClock);
    assertThat(context.getMetrics()).isSameInstanceAs(metrics);
    assertThat(context.getStartTimeNanos()).isEqualTo(1_000_000_000L);

    fakeNanos.set(3_500_000_000L);
    assertThat(context.getElapsedSeconds()).isEqualTo(2.5);
  }

  @Test
  public void create_validatesNonNullArguments() {
    assertThrows(NullPointerException.class, () -> StorageMetricsContext.create(null));
    assertThrows(
        NullPointerException.class, () -> StorageMetricsContext.create(null, Attributes.empty()));
    assertThrows(NullPointerException.class, () -> StorageMetricsContext.create("op", null));
    assertThrows(
        NullPointerException.class,
        () -> StorageMetricsContext.create("op", Attributes.empty(), null));
    assertThrows(
        NullPointerException.class,
        () -> StorageMetricsContext.create("op", Attributes.empty(), Context.current(), null));
    assertThrows(
        NullPointerException.class,
        () -> StorageMetricsContext.create(metrics, "op", Attributes.empty(), null));
    assertThrows(NullPointerException.class, () -> StorageMetricsContext.createForMultiStep(null));
    assertThrows(
        NullPointerException.class,
        () -> StorageMetricsContext.createForMultiStep(null, Attributes.empty()));
    assertThrows(
        NullPointerException.class, () -> StorageMetricsContext.createForMultiStep("op", null));
    assertThrows(
        NullPointerException.class,
        () -> StorageMetricsContext.createForMultiStep("op", Attributes.empty(), null));
    assertThrows(
        NullPointerException.class,
        () ->
            StorageMetricsContext.createForMultiStep(
                "op", Attributes.empty(), Context.current(), null));
    assertThrows(
        NullPointerException.class,
        () -> StorageMetricsContext.createForMultiStep(metrics, "op", Attributes.empty(), null));
  }

  @Test
  public void create_withBaseAttributes() {
    Attributes attrs =
        Attributes.of(
            AttributeKey.stringKey("gcp.client.service"),
            "storage",
            AttributeKey.stringKey("gcp.client.version"),
            "2.74.0");
    StorageMetricsContext context = StorageMetricsContext.create("WriteObject", attrs);

    assertThat(context.getOperationName()).isEqualTo("WriteObject");
    assertThat(context.getBaseAttributes()).isEqualTo(attrs);
  }

  @Test
  public void stateMutations_accumulateValues() {
    StorageMetricsContext context = StorageMetricsContext.create("WriteObject");

    assertThat(context.incrementAttempts()).isEqualTo(1);
    assertThat(context.incrementAttempts()).isEqualTo(2);
    assertThat(context.getAttemptCount()).isEqualTo(2);

    assertThat(context.addRequestBytes(1024L)).isEqualTo(1024L);
    assertThat(context.addRequestBytes(2048L)).isEqualTo(3072L);
    assertThat(context.getRequestBytes()).isEqualTo(3072L);

    assertThat(context.addResponseBytes(512L)).isEqualTo(512L);
    assertThat(context.addResponseBytes(512L)).isEqualTo(1024L);
    assertThat(context.getResponseBytes()).isEqualTo(1024L);
  }

  @Test
  public void elapsedSeconds_computesCorrectly() {
    long startTime = 1_000_000_000L;
    StorageMetricsContext context =
        StorageMetricsContext.create("GetObject", Attributes.empty(), startTime);

    long endTime = 2_500_000_000L;
    double elapsed = context.getElapsedSeconds(endTime);
    assertThat(elapsed).isEqualTo(1.5);
    assertThat(context.getElapsedSeconds()).isAtLeast(0.0);
  }

  @Test
  public void transportAttachment_grpcCallOptions() {
    StorageMetricsContext context = StorageMetricsContext.create("GetObject");
    CallOptions options = CallOptions.DEFAULT;

    CallOptions attachedOptions = context.attach(options);
    assertThat(attachedOptions).isNotNull();

    StorageMetricsContext extracted = StorageMetricsContext.from(attachedOptions);
    assertThat(extracted).isSameInstanceAs(context);

    assertThat(StorageMetricsContext.from((CallOptions) null)).isNull();
    assertThat(StorageMetricsContext.from(CallOptions.DEFAULT)).isNull();
  }

  @Test
  public void transportAttachment_grpcCallContext() {
    StorageMetricsContext context = StorageMetricsContext.create("GetObject");
    GrpcCallContext callContext = GrpcCallContext.createDefault();

    GrpcCallContext attachedContext = context.attach(callContext);
    assertThat(attachedContext).isNotNull();
    assertThat(
            attachedContext.getCallOptions().getOption(StorageMetricsContext.GRPC_CALL_OPTIONS_KEY))
        .isSameInstanceAs(context);

    StorageMetricsContext extracted = StorageMetricsContext.from(attachedContext);
    assertThat(extracted).isSameInstanceAs(context);

    assertThat(StorageMetricsContext.from((GrpcCallContext) null)).isNull();
    assertThat(StorageMetricsContext.from(GrpcCallContext.createDefault())).isNull();
  }

  @Test
  public void makeCurrent_setsAndRestoresThreadLocalAndOtelContext() {
    assertThat(StorageMetricsContext.current()).isNull();
    Context initialOtelContext = Context.current();

    ContextKey<String> key = ContextKey.named("storage-metrics-context-test");
    Context outerOtel = Context.root().with(key, "outer");
    Context innerOtel = Context.root().with(key, "inner");
    StorageMetricsContext outer =
        StorageMetricsContext.create("GetBucket", Attributes.empty(), outerOtel);
    StorageMetricsContext inner =
        StorageMetricsContext.create("UpdateBucket", Attributes.empty(), innerOtel);

    try (Scope outerScope = outer.makeCurrent()) {
      assertThat(StorageMetricsContext.current()).isSameInstanceAs(outer);
      assertThat(Context.current()).isSameInstanceAs(outerOtel);

      try (Scope innerScope = inner.makeCurrent()) {
        assertThat(StorageMetricsContext.current()).isSameInstanceAs(inner);
        assertThat(Context.current()).isSameInstanceAs(innerOtel);
      }

      assertThat(StorageMetricsContext.current()).isSameInstanceAs(outer);
      assertThat(Context.current()).isSameInstanceAs(outerOtel);
    }

    assertThat(StorageMetricsContext.current()).isNull();
    assertThat(Context.current()).isSameInstanceAs(initialOtelContext);
  }

  @Test
  public void enterWatchdogScope_setsRestoresAndNoOpsOutsideScope() {
    List<Boolean> outerResults = new ArrayList<>();
    List<Boolean> innerResults = new ArrayList<>();

    // Outside any scope: safe no-op.
    StorageMetricsContext.notifyWatchdogResult(true);

    try (Scope outerScope = StorageMetricsContext.enterWatchdogScope(outerResults::add)) {
      try (Scope innerScope = StorageMetricsContext.enterWatchdogScope(innerResults::add)) {
        StorageMetricsContext.notifyWatchdogResult(true);
      }
      assertThat(innerResults).containsExactly(true);
      assertThat(outerResults).isEmpty();

      StorageMetricsContext.notifyWatchdogResult(false);
    }
    assertThat(outerResults).containsExactly(false);

    // After outer scope closes, ThreadLocal is cleared and notifications no-op.
    StorageMetricsContext.notifyWatchdogResult(true);
    assertThat(outerResults).containsExactly(false);
    assertThat(innerResults).containsExactly(true);
  }

  @Test
  public void recordAttemptFailure_httpStallDuration_recordsOnlyHttpReadSocketTimeout() {
    AtomicLong nanos = new AtomicLong(1_000_000_000L);
    ApiClock clock = fakeClock(nanos);
    StorageClientMetrics httpDebugMetrics = httpMetrics(true, clock);
    StorageClientMetrics httpStandardMetrics = httpMetrics(false, clock);
    StorageClientMetrics grpcDebugMetrics =
        StorageOptions.grpc()
            .setProjectId("test-project")
            .setCredentials(NoCredentials.getInstance())
            .setClock(clock)
            .setEnableOtelMetrics(true)
            .setEnableOtelDebugMetrics(true)
            .setMeterProvider(provider)
            .build()
            .getStorageClientMetrics();

    // Negative cases: non-timeout errors, non-ReadObject op, gRPC transport, and debug disabled.
    StorageMetricsContext httpReadCtx = httpDebugMetrics.createContext("ReadObject");
    httpReadCtx.recordAttemptFailure(new ConnectException("refused"));
    httpReadCtx.recordAttemptFailure(new UnknownHostException("dns"));
    httpReadCtx.recordAttemptFailure(new SSLException("tls"));
    httpReadCtx.recordAttemptFailure(new StorageException(503, "unavailable"));

    StorageMetricsContext httpBucketCtx = httpDebugMetrics.createContext("GetBucket");
    httpBucketCtx.recordAttemptFailure(new SocketTimeoutException("bucket timeout"));

    StorageMetricsContext grpcReadCtx = grpcDebugMetrics.createContext("ReadObject");
    grpcReadCtx.recordAttemptFailure(new SocketTimeoutException("grpc socket timeout"));

    StorageMetricsContext stdReadCtx = httpStandardMetrics.createContext("ReadObject");
    stdReadCtx.recordAttemptFailure(new SocketTimeoutException("debug off timeout"));

    assertThat(
            findMetric(
                reader.collectAllMetrics(),
                StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_STALL_DURATION))
        .isNull();

    // Positive case: incrementAttempts resets per-attempt activity baseline.
    nanos.addAndGet(5_000_000_000L);
    httpReadCtx.incrementAttempts();
    nanos.addAndGet(1_500_000_000L);
    httpReadCtx.recordAttemptFailure(
        new StorageException(new SocketTimeoutException("read timed out")));

    HistogramPointData point =
        getSingleHistogramPoint(
            reader.collectAllMetrics(),
            StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_STALL_DURATION);
    assertThat(point.getCount()).isEqualTo(1L);
    assertThat(point.getSum()).isWithin(0.0001).of(1.5);
  }

  @Test
  public void markActivity_skipsClockWhenStallMetricsDisabled() {
    AtomicInteger clockCalls = new AtomicInteger();
    ApiClock countingClock =
        new ApiClock() {
          @Override
          public long nanoTime() {
            clockCalls.incrementAndGet();
            return 1_000_000_000L;
          }

          @Override
          public long millisTime() {
            return 1_000L;
          }
        };
    StorageMetricsContext standardCtx =
        StorageMetricsContext.create(metrics, "ReadObject", Attributes.empty(), countingClock);
    int callsAfterCreate = clockCalls.get();
    standardCtx.markActivity();
    standardCtx.incrementAttempts();
    assertThat(clockCalls.get()).isEqualTo(callsAfterCreate);
  }

  @Test
  public void markActivity_clampsNegativeClockSkewToZero() {
    AtomicLong nanos = new AtomicLong(5_000_000_000L);
    StorageMetricsContext debugCtx =
        httpMetrics(true, fakeClock(nanos)).createContext("ReadObject");
    debugCtx.markActivity();
    // Backward clock skew must clamp stall.duration to 0.0 instead of recording negative values.
    nanos.set(4_000_000_000L);
    debugCtx.recordAttemptFailure(new SocketTimeoutException("skewed timeout"));

    HistogramPointData point =
        getSingleHistogramPoint(
            reader.collectAllMetrics(),
            StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_STALL_DURATION);
    assertThat(point.getCount()).isEqualTo(1L);
    assertThat(point.getSum()).isEqualTo(0.0);
  }

  @Test
  public void recordHttpReadStallIfTimeout_suppressesAuthWrappedSocketTimeout() {
    AtomicLong nanos = new AtomicLong(1_000_000_000L);
    StorageMetricsContext httpReadCtx =
        httpMetrics(true, fakeClock(nanos)).createContext("ReadObject");

    nanos.addAndGet(2_000_000_000L);
    httpReadCtx.recordAttemptFailure(
        new StorageException(
            0,
            "Token refresh timed out",
            new SigningException("Token endpoint timeout", new SocketTimeoutException("read"))));

    assertThat(
            findMetric(
                reader.collectAllMetrics(),
                StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_STALL_DURATION))
        .isNull();
    LongPointData errorPoint =
        getSinglePoint(
            reader.collectAllMetrics(), StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_ERRORS);
    assertThat(errorPoint.getValue()).isEqualTo(1L);
    assertThat(errorPoint.getAttributes().get(StorageClientMetrics.KEY_ERROR_TYPE))
        .isEqualTo(StorageErrorTypeMapper.STATUS_TIMEOUT);
  }

  @Test
  public void markHttpResponseReceived_resetsLastActivityNanos() {
    AtomicLong nanos = new AtomicLong(1_000_000_000L);
    StorageMetricsContext httpReadCtx =
        httpMetrics(true, fakeClock(nanos)).createContext("ReadObject");

    // Header wait of 5.0s is reset when response headers arrive; only subsequent 0.4s stall counts.
    nanos.addAndGet(5_000_000_000L);
    httpReadCtx.markHttpResponseReceived();
    nanos.addAndGet(400_000_000L);
    httpReadCtx.recordAttemptFailure(new SocketTimeoutException("body read stalled"));

    HistogramPointData point =
        getSingleHistogramPoint(
            reader.collectAllMetrics(),
            StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_STALL_DURATION);
    assertThat(point.getCount()).isEqualTo(1L);
    assertThat(point.getSum()).isWithin(0.0001).of(0.4);
  }

  @Test
  public void wrapActivityTracking_passThroughAndNoDoubleWrapping() throws IOException {
    OutputStream rawOut = new ByteArrayOutputStream();
    InputStream rawIn = new ByteArrayInputStream(new byte[4]);

    // No active metrics context -> pass-through.
    assertThat(HttpStorageOptions.trackCurrentMetricsActivity(rawOut)).isSameInstanceAs(rawOut);

    // Debug metrics disabled -> pass-through.
    StorageMetricsContext stdCtx =
        StorageMetricsContext.create(metrics, "ReadObject", Attributes.empty());
    assertThat(stdCtx.wrapActivityTracking(rawOut)).isSameInstanceAs(rawOut);
    assertThat(stdCtx.wrapActivityTracking(rawIn)).isSameInstanceAs(rawIn);
    try (Scope ignore = stdCtx.makeCurrent()) {
      assertThat(HttpStorageOptions.trackCurrentMetricsActivity(rawOut)).isSameInstanceAs(rawOut);
    }

    // Debug metrics enabled -> wraps once and prevents double-wrapping.
    StorageMetricsContext debugCtx =
        httpMetrics(true, NanoClock.getDefaultClock()).createContext("ReadObject");
    OutputStream wrappedOut = debugCtx.wrapActivityTracking(rawOut);
    assertThat(wrappedOut).isNotSameInstanceAs(rawOut);
    assertThat(debugCtx.wrapActivityTracking(wrappedOut)).isSameInstanceAs(wrappedOut);
    try (Scope ignore = debugCtx.makeCurrent()) {
      OutputStream currentWrapped = HttpStorageOptions.trackCurrentMetricsActivity(rawOut);
      assertThat(currentWrapped).isNotSameInstanceAs(rawOut);
      assertThat(HttpStorageOptions.trackCurrentMetricsActivity(currentWrapped))
          .isSameInstanceAs(currentWrapped);
    }

    InputStream wrappedIn = debugCtx.wrapActivityTracking(rawIn);
    assertThat(wrappedIn).isNotSameInstanceAs(rawIn);
    assertThat(debugCtx.wrapActivityTracking(wrappedIn)).isSameInstanceAs(wrappedIn);
  }

  @Test
  public void wrapActivityTracking_outputStream_delegatesAllMethodsAndMarksActivity()
      throws IOException {
    AtomicLong nanos = new AtomicLong(1_000_000_000L);
    StorageMetricsContext debugCtx =
        httpMetrics(true, fakeClock(nanos)).createContext("ReadObject");

    ByteArrayOutputStream delegateBytes = new ByteArrayOutputStream();
    AtomicBoolean flushed = new AtomicBoolean(false);
    AtomicBoolean closed = new AtomicBoolean(false);
    OutputStream delegate =
        new OutputStream() {
          @Override
          public void write(int b) {
            delegateBytes.write(b);
          }

          @Override
          public void write(byte[] b) throws IOException {
            delegateBytes.write(b);
          }

          @Override
          public void write(byte[] b, int off, int len) {
            delegateBytes.write(b, off, len);
          }

          @Override
          public void flush() {
            flushed.set(true);
          }

          @Override
          public void close() {
            closed.set(true);
          }
        };

    OutputStream tracked = debugCtx.wrapActivityTracking(delegate);

    nanos.addAndGet(2_000_000_000L);
    tracked.write('a');
    nanos.addAndGet(100_000_000L);
    debugCtx.recordHttpReadStallIfTimeout(new SocketTimeoutException("after write(int)"));
    HistogramPointData point =
        getSingleHistogramPoint(
            reader.collectAllMetrics(),
            StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_STALL_DURATION);
    assertThat(point.getCount()).isEqualTo(1L);
    assertThat(point.getSum()).isWithin(0.0001).of(0.1);

    nanos.addAndGet(3_000_000_000L);
    tracked.write(new byte[] {'b', 'c'});
    nanos.addAndGet(200_000_000L);
    debugCtx.recordHttpReadStallIfTimeout(new SocketTimeoutException("after write(byte[])"));
    point =
        getSingleHistogramPoint(
            reader.collectAllMetrics(),
            StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_STALL_DURATION);
    assertThat(point.getCount()).isEqualTo(2L);
    assertThat(point.getSum()).isWithin(0.0001).of(0.3);

    nanos.addAndGet(4_000_000_000L);
    tracked.write(new byte[] {'x', 'd', 'e', 'y'}, 1, 2);
    nanos.addAndGet(300_000_000L);
    debugCtx.recordHttpReadStallIfTimeout(
        new SocketTimeoutException("after write(byte[], int, int)"));
    point =
        getSingleHistogramPoint(
            reader.collectAllMetrics(),
            StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_STALL_DURATION);
    assertThat(point.getCount()).isEqualTo(3L);
    assertThat(point.getSum()).isWithin(0.0001).of(0.6);

    // Zero-length writes must not reset activity.
    tracked.write(new byte[0]);
    tracked.write(new byte[] {'z'}, 0, 0);
    nanos.addAndGet(100_000_000L);
    debugCtx.recordHttpReadStallIfTimeout(new SocketTimeoutException("after zero-length writes"));
    point =
        getSingleHistogramPoint(
            reader.collectAllMetrics(),
            StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_STALL_DURATION);
    assertThat(point.getCount()).isEqualTo(4L);
    assertThat(point.getSum()).isWithin(0.0001).of(1.0);

    tracked.flush();
    tracked.close();

    assertThat(delegateBytes.toString(StandardCharsets.UTF_8.name())).isEqualTo("abcde");
    assertThat(flushed.get()).isTrue();
    assertThat(closed.get()).isTrue();
  }

  @Test
  public void wrapActivityTracking_inputStream_delegatesAllMethodsAndMarksActivity()
      throws IOException {
    AtomicLong nanos = new AtomicLong(1_000_000_000L);
    StorageMetricsContext debugCtx =
        httpMetrics(true, fakeClock(nanos)).createContext("ReadObject");

    byte[] data = "abcdef".getBytes(StandardCharsets.UTF_8);
    AtomicBoolean closed = new AtomicBoolean(false);
    InputStream delegate =
        new ByteArrayInputStream(data) {
          @Override
          public void close() throws IOException {
            closed.set(true);
            super.close();
          }
        };

    InputStream tracked = debugCtx.wrapActivityTracking(delegate);
    assertThat(tracked.available()).isEqualTo(6);

    nanos.addAndGet(2_000_000_000L);
    assertThat(tracked.read()).isEqualTo('a');
    nanos.addAndGet(100_000_000L);
    debugCtx.recordHttpReadStallIfTimeout(new SocketTimeoutException("after read()"));
    HistogramPointData point =
        getSingleHistogramPoint(
            reader.collectAllMetrics(),
            StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_STALL_DURATION);
    assertThat(point.getCount()).isEqualTo(1L);
    assertThat(point.getSum()).isWithin(0.0001).of(0.1);

    nanos.addAndGet(3_000_000_000L);
    byte[] two = new byte[2];
    assertThat(tracked.read(two)).isEqualTo(2);
    assertThat(new String(two, StandardCharsets.UTF_8)).isEqualTo("bc");
    nanos.addAndGet(200_000_000L);
    debugCtx.recordHttpReadStallIfTimeout(new SocketTimeoutException("after read(byte[])"));
    point =
        getSingleHistogramPoint(
            reader.collectAllMetrics(),
            StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_STALL_DURATION);
    assertThat(point.getCount()).isEqualTo(2L);
    assertThat(point.getSum()).isWithin(0.0001).of(0.3);

    nanos.addAndGet(4_000_000_000L);
    byte[] slice = new byte[4];
    assertThat(tracked.read(slice, 1, 2)).isEqualTo(2);
    assertThat(slice[1]).isEqualTo((byte) 'd');
    assertThat(slice[2]).isEqualTo((byte) 'e');
    nanos.addAndGet(300_000_000L);
    debugCtx.recordHttpReadStallIfTimeout(
        new SocketTimeoutException("after read(byte[], int, int)"));
    point =
        getSingleHistogramPoint(
            reader.collectAllMetrics(),
            StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_STALL_DURATION);
    assertThat(point.getCount()).isEqualTo(3L);
    assertThat(point.getSum()).isWithin(0.0001).of(0.6);

    assertThat(tracked.skip(1)).isEqualTo(1L);
    // EOF (-1) must not reset lastActivityNanos.
    nanos.addAndGet(150_000_000L);
    assertThat(tracked.read()).isEqualTo(-1);
    tracked.close();
    assertThat(closed.get()).isTrue();

    nanos.addAndGet(200_000_000L);
    debugCtx.recordHttpReadStallIfTimeout(new SocketTimeoutException("stalled after EOF"));
    point =
        getSingleHistogramPoint(
            reader.collectAllMetrics(),
            StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_STALL_DURATION);
    assertThat(point.getCount()).isEqualTo(4L);
    // 0.6s prior sum + (0.3s + 0.15s + 0.2s) = 1.25s.
    assertThat(point.getSum()).isWithin(0.0001).of(1.25);
  }

  @Test
  public void multiStepContext_behavior() {
    StorageMetricsContext context1 = StorageMetricsContext.createForMultiStep("WriteObject");
    assertThat(context1.shouldRecordOperationOnRetrierExit()).isFalse();
    assertThat(context1.getOperationName()).isEqualTo("WriteObject");
    assertThat(context1.getBaseAttributes()).isEqualTo(Attributes.empty());
    assertThat(context1.getOtelContext()).isSameInstanceAs(Context.current());

    Attributes customAttrs = Attributes.of(StorageClientMetrics.KEY_RPC_SYSTEM_NAME, "grpc");
    StorageMetricsContext context2 =
        StorageMetricsContext.createForMultiStep("ReadObject", customAttrs);
    assertThat(context2.shouldRecordOperationOnRetrierExit()).isFalse();
    assertThat(context2.getOperationName()).isEqualTo("ReadObject");
    assertThat(context2.getBaseAttributes()).isEqualTo(customAttrs);

    Context customContext = Context.root();
    StorageMetricsContext context3 =
        StorageMetricsContext.createForMultiStep("DeleteObject", customAttrs, customContext);
    assertThat(context3.shouldRecordOperationOnRetrierExit()).isFalse();
    assertThat(context3.getOperationName()).isEqualTo("DeleteObject");
    assertThat(context3.getBaseAttributes()).isEqualTo(customAttrs);
    assertThat(context3.getOtelContext()).isSameInstanceAs(customContext);

    StorageMetricsContext context4 =
        StorageMetricsContext.createForMultiStep(metrics, "WriteObject", customAttrs);
    assertThat(context4.shouldRecordOperationOnRetrierExit()).isFalse();
    assertThat(context4.getMetrics()).isSameInstanceAs(metrics);
  }

  @Test
  public void recordWithBoundMetrics_recordsWithoutPassingMetricsParameter() {
    Attributes base =
        metrics.attachClientAttributes(
            Attributes.of(StorageClientMetrics.KEY_RPC_SYSTEM_NAME, "grpc"));
    StorageMetricsContext context = StorageMetricsContext.create(metrics, "GetObject", base);

    context.recordAttemptFailure(Status.UNAVAILABLE.asRuntimeException());
    context.recordAttemptSuccess();
    context.recordOperation(null);

    Collection<MetricData> collected = reader.collectAllMetrics();
    MetricData attemptsMetric =
        findMetric(collected, StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_ATTEMPTS);
    assertThat(attemptsMetric).isNotNull();
    assertThat(attemptsMetric.getLongSumData().getPoints()).hasSize(2);

    LongPointData errorPoint =
        getSinglePoint(collected, StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_ERRORS);
    assertThat(errorPoint.getValue()).isEqualTo(1L);
    assertThat(errorPoint.getAttributes().get(StorageClientMetrics.KEY_GCP_CLIENT_ARTIFACT))
        .isEqualTo(StorageClientMetrics.ARTIFACT_STORAGE);

    LongPointData opPoint =
        getSinglePoint(collected, StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_OPERATIONS);
    assertThat(opPoint.getValue()).isEqualTo(1L);
    assertThat(opPoint.getAttributes().get(StorageClientMetrics.KEY_GCP_CLIENT_SERVICE))
        .isEqualTo(StorageClientMetrics.SERVICE_STORAGE);
  }

  @Test
  public void recordOperation_isIdempotent() {
    StorageMetricsContext context = StorageMetricsContext.createForMultiStep("WriteObject");
    context.recordOperation(metrics, null);
    context.recordOperation(metrics, null);

    Collection<MetricData> collected = reader.collectAllMetrics();
    long opCount =
        collected.stream()
            .filter(
                m -> m.getName().equals(StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_OPERATIONS))
            .flatMap(m -> m.getLongSumData().getPoints().stream())
            .mapToLong(LongPointData::getValue)
            .sum();
    assertThat(opCount).isEqualTo(1L);
  }

  @Test
  public void recordAttemptSuccess_nullMetrics_noOp() {
    StorageMetricsContext context = StorageMetricsContext.create("GetObject");
    context.recordAttemptSuccess(null);
    context.recordAttemptSuccess();
    assertThat(reader.collectAllMetrics()).isEmpty();
  }

  @Test
  public void recordAttemptSuccess_whenAttemptsNull_noOp() {
    StorageClientMetrics disabledMetrics = StorageClientMetrics.create(provider, false, false);
    StorageMetricsContext context = StorageMetricsContext.create("GetObject");
    context.recordAttemptSuccess(disabledMetrics);
    assertThat(reader.collectAllMetrics()).isEmpty();
  }

  @Test
  public void recordAttemptSuccess_defaultAttributes() {
    StorageMetricsContext context = StorageMetricsContext.create("GetObject");
    context.recordAttemptSuccess(metrics);

    Collection<MetricData> collected = reader.collectAllMetrics();
    LongPointData point =
        getSinglePoint(collected, StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_ATTEMPTS);
    assertThat(point.getValue()).isEqualTo(1L);
    assertThat(point.getAttributes().get(StorageClientMetrics.KEY_ERROR_TYPE))
        .isEqualTo(StorageErrorTypeMapper.STATUS_OK);
    assertThat(point.getAttributes().get(StorageClientMetrics.KEY_NETWORK_PATH))
        .isEqualTo(StorageClientMetrics.NETWORK_PATH_CLOUDPATH);
    assertThat(point.getAttributes().get(StorageClientMetrics.KEY_GCP_STORAGE_OPERATION))
        .isEqualTo("GetObject");
    assertThat(point.getAttributes().get(StorageClientMetrics.KEY_RPC_RESPONSE_STATUS_CODE))
        .isEqualTo("");
    assertThat(point.getAttributes().get(StorageClientMetrics.KEY_HTTP_RESPONSE_STATUS_CODE))
        .isEqualTo(0L);
    // Errors counter must not be recorded on success
    assertThat(findMetric(collected, StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_ERRORS))
        .isNull();
  }

  @Test
  public void recordAttemptSuccess_grpcSystemName_setsRpcStatusCodeOk() {
    Attributes base =
        Attributes.of(
            StorageClientMetrics.KEY_RPC_SYSTEM_NAME,
            "grpc",
            StorageClientMetrics.KEY_NETWORK_PATH,
            StorageClientMetrics.NETWORK_PATH_DIRECTPATH);
    StorageMetricsContext context = StorageMetricsContext.create("GetObject", base);
    context.recordAttemptSuccess(metrics);

    Collection<MetricData> collected = reader.collectAllMetrics();
    LongPointData point =
        getSinglePoint(collected, StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_ATTEMPTS);
    assertThat(point.getAttributes().get(StorageClientMetrics.KEY_RPC_RESPONSE_STATUS_CODE))
        .isEqualTo("OK");
    assertThat(point.getAttributes().get(StorageClientMetrics.KEY_HTTP_RESPONSE_STATUS_CODE))
        .isEqualTo(0L);
    assertThat(point.getAttributes().get(StorageClientMetrics.KEY_NETWORK_PATH))
        .isEqualTo(StorageClientMetrics.NETWORK_PATH_DIRECTPATH);
  }

  @Test
  public void recordAttemptSuccess_httpSystemName_setsHttpStatusCode200() {
    Attributes base = Attributes.of(StorageClientMetrics.KEY_RPC_SYSTEM_NAME, "http");
    StorageMetricsContext context = StorageMetricsContext.create("GetObject", base);
    context.recordAttemptSuccess(metrics);

    Collection<MetricData> collected = reader.collectAllMetrics();
    LongPointData point =
        getSinglePoint(collected, StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_ATTEMPTS);
    assertThat(point.getAttributes().get(StorageClientMetrics.KEY_HTTP_RESPONSE_STATUS_CODE))
        .isEqualTo(200L);
    assertThat(point.getAttributes().get(StorageClientMetrics.KEY_RPC_RESPONSE_STATUS_CODE))
        .isEqualTo("");
  }

  @Test
  public void recordAttemptSuccess_overridesFromBaseAttributes() {
    Attributes base =
        Attributes.builder()
            .put(StorageClientMetrics.KEY_RPC_SYSTEM_NAME, "grpc")
            .put(StorageClientMetrics.KEY_RPC_RESPONSE_STATUS_CODE, "ALREADY_EXISTS")
            .put(StorageClientMetrics.KEY_HTTP_RESPONSE_STATUS_CODE, 204L)
            .put(
                StorageClientMetrics.KEY_NETWORK_PATH, StorageClientMetrics.NETWORK_PATH_DIRECTPATH)
            .build();
    StorageMetricsContext context = StorageMetricsContext.create("GetObject", base);
    context.recordAttemptSuccess(metrics);

    Collection<MetricData> collected = reader.collectAllMetrics();
    LongPointData point =
        getSinglePoint(collected, StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_ATTEMPTS);
    assertThat(point.getAttributes().get(StorageClientMetrics.KEY_RPC_RESPONSE_STATUS_CODE))
        .isEqualTo("ALREADY_EXISTS");
    assertThat(point.getAttributes().get(StorageClientMetrics.KEY_HTTP_RESPONSE_STATUS_CODE))
        .isEqualTo(0L);
    assertThat(point.getAttributes().get(StorageClientMetrics.KEY_NETWORK_PATH))
        .isEqualTo(StorageClientMetrics.NETWORK_PATH_DIRECTPATH);

    resetMetrics();
    Attributes httpBase =
        Attributes.builder()
            .put(StorageClientMetrics.KEY_RPC_SYSTEM_NAME, "http")
            .put(StorageClientMetrics.KEY_HTTP_RESPONSE_STATUS_CODE, 204L)
            .build();
    StorageMetricsContext httpContext = StorageMetricsContext.create("GetObject", httpBase);
    httpContext.recordAttemptSuccess(metrics);

    collected = reader.collectAllMetrics();
    LongPointData httpPoint =
        getSinglePoint(collected, StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_ATTEMPTS);
    assertThat(httpPoint.getAttributes().get(StorageClientMetrics.KEY_HTTP_RESPONSE_STATUS_CODE))
        .isEqualTo(204L);
    assertThat(httpPoint.getAttributes().get(StorageClientMetrics.KEY_RPC_RESPONSE_STATUS_CODE))
        .isEqualTo("");
  }

  @Test
  public void recordAttemptFailure_nullMetrics_noOp() {
    StorageMetricsContext context = StorageMetricsContext.create("GetObject");
    context.recordAttemptFailure(null, new RuntimeException("boom"));
    context.recordAttemptFailure(new RuntimeException("boom"));
    assertThat(reader.collectAllMetrics()).isEmpty();
  }

  @Test
  public void recordAttemptFailure_whenInstrumentsNull_noOp() {
    StorageClientMetrics disabledMetrics = StorageClientMetrics.create(provider, false, false);
    StorageMetricsContext context = StorageMetricsContext.create("GetObject");
    context.recordAttemptFailure(disabledMetrics, new RuntimeException("err"));
    assertThat(reader.collectAllMetrics()).isEmpty();
  }

  @Test
  public void recordAttemptFailure_storageException() {
    Attributes base = Attributes.of(StorageClientMetrics.KEY_RPC_SYSTEM_NAME, "http");
    StorageMetricsContext context = StorageMetricsContext.create("GetObject", base);
    StorageException se = new StorageException(404, "Not Found");
    context.recordAttemptFailure(metrics, se);

    Collection<MetricData> collected = reader.collectAllMetrics();

    // Verify attempts counter
    LongPointData attemptPoint =
        getSinglePoint(collected, StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_ATTEMPTS);
    assertThat(attemptPoint.getValue()).isEqualTo(1L);
    assertThat(attemptPoint.getAttributes().get(StorageClientMetrics.KEY_ERROR_TYPE))
        .isEqualTo("NOT_FOUND");
    assertThat(attemptPoint.getAttributes().get(StorageClientMetrics.KEY_HTTP_RESPONSE_STATUS_CODE))
        .isEqualTo(404L);
    assertThat(attemptPoint.getAttributes().get(StorageClientMetrics.KEY_RPC_RESPONSE_STATUS_CODE))
        .isEqualTo("");
    assertThat(attemptPoint.getAttributes().get(StorageClientMetrics.KEY_NETWORK_PATH))
        .isEqualTo(StorageClientMetrics.NETWORK_PATH_CLOUDPATH);

    // Verify errors counter
    LongPointData errorPoint =
        getSinglePoint(collected, StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_ERRORS);
    assertThat(errorPoint.getValue()).isEqualTo(1L);
    assertThat(errorPoint.getAttributes().get(StorageClientMetrics.KEY_ERROR_TYPE))
        .isEqualTo("NOT_FOUND");
    assertThat(errorPoint.getAttributes().get(StorageClientMetrics.KEY_NETWORK_PATH))
        .isEqualTo(StorageClientMetrics.NETWORK_PATH_CLOUDPATH);
    assertThat(errorPoint.getAttributes().get(StorageClientMetrics.KEY_GCP_STORAGE_OPERATION))
        .isEqualTo("GetObject");
  }

  @Test
  public void recordAttemptFailure_statusRuntimeException() {
    Attributes base = Attributes.of(StorageClientMetrics.KEY_RPC_SYSTEM_NAME, "grpc");
    StorageMetricsContext context = StorageMetricsContext.create("GetObject", base);
    StatusRuntimeException sre = Status.NOT_FOUND.asRuntimeException();
    context.recordAttemptFailure(metrics, sre);

    Collection<MetricData> collected = reader.collectAllMetrics();
    LongPointData attemptPoint =
        getSinglePoint(collected, StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_ATTEMPTS);
    assertThat(attemptPoint.getAttributes().get(StorageClientMetrics.KEY_ERROR_TYPE))
        .isEqualTo("NOT_FOUND");
    assertThat(attemptPoint.getAttributes().get(StorageClientMetrics.KEY_RPC_RESPONSE_STATUS_CODE))
        .isEqualTo("NOT_FOUND");
    assertThat(attemptPoint.getAttributes().get(StorageClientMetrics.KEY_HTTP_RESPONSE_STATUS_CODE))
        .isEqualTo(0L);

    LongPointData errorPoint =
        getSinglePoint(collected, StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_ERRORS);
    assertThat(errorPoint.getAttributes().get(StorageClientMetrics.KEY_ERROR_TYPE))
        .isEqualTo("NOT_FOUND");
  }

  @Test
  public void recordAttemptFailure_statusException() {
    Attributes base = Attributes.of(StorageClientMetrics.KEY_RPC_SYSTEM_NAME, "grpc");
    StorageMetricsContext context = StorageMetricsContext.create("GetObject", base);
    StatusException se = Status.PERMISSION_DENIED.asException();
    context.recordAttemptFailure(metrics, se);

    Collection<MetricData> collected = reader.collectAllMetrics();
    LongPointData attemptPoint =
        getSinglePoint(collected, StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_ATTEMPTS);
    assertThat(attemptPoint.getAttributes().get(StorageClientMetrics.KEY_ERROR_TYPE))
        .isEqualTo("PERMISSION_DENIED");
    assertThat(attemptPoint.getAttributes().get(StorageClientMetrics.KEY_RPC_RESPONSE_STATUS_CODE))
        .isEqualTo("PERMISSION_DENIED");
    assertThat(attemptPoint.getAttributes().get(StorageClientMetrics.KEY_HTTP_RESPONSE_STATUS_CODE))
        .isEqualTo(0L);
  }

  @Test
  public void recordAttemptFailure_apiException() {
    Attributes base = Attributes.of(StorageClientMetrics.KEY_RPC_SYSTEM_NAME, "grpc");
    StorageMetricsContext context = StorageMetricsContext.create("GetObject", base);
    ApiException apiException =
        new ApiException(
            new StatusRuntimeException(Status.ALREADY_EXISTS),
            GrpcStatusCode.of(Status.Code.ALREADY_EXISTS),
            false);
    context.recordAttemptFailure(metrics, apiException);

    Collection<MetricData> collected = reader.collectAllMetrics();
    LongPointData attemptPoint =
        getSinglePoint(collected, StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_ATTEMPTS);
    assertThat(attemptPoint.getAttributes().get(StorageClientMetrics.KEY_ERROR_TYPE))
        .isEqualTo("ALREADY_EXISTS");
    assertThat(attemptPoint.getAttributes().get(StorageClientMetrics.KEY_RPC_RESPONSE_STATUS_CODE))
        .isEqualTo("ALREADY_EXISTS");
    assertThat(attemptPoint.getAttributes().get(StorageClientMetrics.KEY_HTTP_RESPONSE_STATUS_CODE))
        .isEqualTo(0L);
  }

  @Test
  public void recordAttemptFailure_httpResponseException() {
    Attributes base = Attributes.of(StorageClientMetrics.KEY_RPC_SYSTEM_NAME, "http");
    StorageMetricsContext context = StorageMetricsContext.create("GetObject", base);
    HttpResponseException hre =
        new HttpResponseException.Builder(429, "Too Many Requests", new HttpHeaders()).build();
    context.recordAttemptFailure(metrics, hre);

    Collection<MetricData> collected = reader.collectAllMetrics();
    LongPointData attemptPoint =
        getSinglePoint(collected, StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_ATTEMPTS);
    assertThat(attemptPoint.getAttributes().get(StorageClientMetrics.KEY_ERROR_TYPE))
        .isEqualTo("RESOURCE_EXHAUSTED");
    assertThat(attemptPoint.getAttributes().get(StorageClientMetrics.KEY_HTTP_RESPONSE_STATUS_CODE))
        .isEqualTo(429L);
    assertThat(attemptPoint.getAttributes().get(StorageClientMetrics.KEY_RPC_RESPONSE_STATUS_CODE))
        .isEqualTo("");
  }

  @Test
  public void recordAttemptFailure_nestedCause() {
    Attributes grpcBase = Attributes.of(StorageClientMetrics.KEY_RPC_SYSTEM_NAME, "grpc");
    StorageMetricsContext grpcContext = StorageMetricsContext.create("GetObject", grpcBase);
    Exception wrappedGrpc =
        new RuntimeException(new IllegalStateException(Status.UNAVAILABLE.asRuntimeException()));
    grpcContext.recordAttemptFailure(metrics, wrappedGrpc);

    Collection<MetricData> collected = reader.collectAllMetrics();
    LongPointData attemptPoint =
        getSinglePoint(collected, StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_ATTEMPTS);
    assertThat(attemptPoint.getAttributes().get(StorageClientMetrics.KEY_RPC_RESPONSE_STATUS_CODE))
        .isEqualTo("UNAVAILABLE");
    assertThat(attemptPoint.getAttributes().get(StorageClientMetrics.KEY_HTTP_RESPONSE_STATUS_CODE))
        .isEqualTo(0L);

    resetMetrics();
    Attributes httpBase = Attributes.of(StorageClientMetrics.KEY_RPC_SYSTEM_NAME, "http");
    StorageMetricsContext httpContext = StorageMetricsContext.create("GetObject", httpBase);
    Exception wrappedHttp = new RuntimeException(new StorageException(503, "Service Unavailable"));
    httpContext.recordAttemptFailure(metrics, wrappedHttp);
    collected = reader.collectAllMetrics();
    attemptPoint =
        getSinglePoint(collected, StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_ATTEMPTS);
    assertThat(attemptPoint.getAttributes().get(StorageClientMetrics.KEY_HTTP_RESPONSE_STATUS_CODE))
        .isEqualTo(503L);
    assertThat(attemptPoint.getAttributes().get(StorageClientMetrics.KEY_RPC_RESPONSE_STATUS_CODE))
        .isEqualTo("");
  }

  @Test
  public void recordAttemptFailure_selfCausingException_doesNotInfiniteLoop() {
    Exception selfCausing =
        new Exception("self") {
          @Override
          public synchronized Throwable getCause() {
            return this;
          }
        };
    Attributes grpcBase = Attributes.of(StorageClientMetrics.KEY_RPC_SYSTEM_NAME, "grpc");
    StorageMetricsContext grpcContext = StorageMetricsContext.create("GetObject", grpcBase);
    grpcContext.recordAttemptFailure(metrics, selfCausing);

    Collection<MetricData> collected = reader.collectAllMetrics();
    LongPointData grpcPoint =
        getSinglePoint(collected, StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_ATTEMPTS);
    assertThat(grpcPoint.getAttributes().get(StorageClientMetrics.KEY_RPC_RESPONSE_STATUS_CODE))
        .isEqualTo(StorageErrorTypeMapper.STATUS_UNKNOWN);

    resetMetrics();
    Attributes httpBase = Attributes.of(StorageClientMetrics.KEY_RPC_SYSTEM_NAME, "http");
    StorageMetricsContext httpContext = StorageMetricsContext.create("GetObject", httpBase);
    httpContext.recordAttemptFailure(metrics, selfCausing);

    collected = reader.collectAllMetrics();
    LongPointData httpPoint =
        getSinglePoint(collected, StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_ATTEMPTS);
    assertThat(httpPoint.getAttributes().get(StorageClientMetrics.KEY_HTTP_RESPONSE_STATUS_CODE))
        .isEqualTo(0L);
  }

  @Test
  public void recordOperation_formatsRpcMethodAndAttributes() {
    StorageMetricsContext context = StorageMetricsContext.create("GetObject");
    context.recordOperation(metrics, null);

    Collection<MetricData> collected = reader.collectAllMetrics();
    MetricData durationMetric =
        findMetric(collected, StorageClientMetrics.METRIC_GCP_CLIENT_REQUEST_DURATION);
    assertThat(durationMetric).isNotNull();
    assertThat(durationMetric.getHistogramData().getPoints()).hasSize(1);
    HistogramPointData durationPoint =
        durationMetric.getHistogramData().getPoints().iterator().next();
    assertThat(durationPoint.getAttributes().get(StorageClientMetrics.KEY_RPC_METHOD))
        .isEqualTo("google.storage.v2.Storage/GetObject");
    assertThat(durationPoint.getAttributes().get(StorageClientMetrics.KEY_GCP_STORAGE_OPERATION))
        .isEqualTo("GetObject");
    assertThat(durationPoint.getAttributes().get(StorageClientMetrics.KEY_ERROR_TYPE))
        .isEqualTo(StorageErrorTypeMapper.STATUS_OK);
  }

  @Test
  public void recordAttemptFailure_overridesFromBaseAttributes() {
    Attributes base =
        Attributes.builder()
            .put(StorageClientMetrics.KEY_RPC_SYSTEM_NAME, "grpc")
            .put(StorageClientMetrics.KEY_RPC_RESPONSE_STATUS_CODE, "OVERRIDDEN_RPC")
            .put(StorageClientMetrics.KEY_HTTP_RESPONSE_STATUS_CODE, 999L)
            .put(
                StorageClientMetrics.KEY_NETWORK_PATH, StorageClientMetrics.NETWORK_PATH_DIRECTPATH)
            .build();
    StorageMetricsContext context = StorageMetricsContext.create("GetObject", base);
    context.recordAttemptFailure(metrics, new StorageException(404, "Not Found"));

    Collection<MetricData> collected = reader.collectAllMetrics();
    LongPointData attemptPoint =
        getSinglePoint(collected, StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_ATTEMPTS);
    assertThat(attemptPoint.getAttributes().get(StorageClientMetrics.KEY_RPC_RESPONSE_STATUS_CODE))
        .isEqualTo("OVERRIDDEN_RPC");
    assertThat(attemptPoint.getAttributes().get(StorageClientMetrics.KEY_HTTP_RESPONSE_STATUS_CODE))
        .isEqualTo(0L);
    assertThat(attemptPoint.getAttributes().get(StorageClientMetrics.KEY_NETWORK_PATH))
        .isEqualTo(StorageClientMetrics.NETWORK_PATH_DIRECTPATH);

    LongPointData errorPoint =
        getSinglePoint(collected, StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_ERRORS);
    assertThat(errorPoint.getAttributes().get(StorageClientMetrics.KEY_NETWORK_PATH))
        .isEqualTo(StorageClientMetrics.NETWORK_PATH_DIRECTPATH);

    resetMetrics();
    Attributes httpBase =
        Attributes.builder()
            .put(StorageClientMetrics.KEY_RPC_SYSTEM_NAME, "http")
            .put(StorageClientMetrics.KEY_HTTP_RESPONSE_STATUS_CODE, 999L)
            .build();
    StorageMetricsContext httpContext = StorageMetricsContext.create("GetObject", httpBase);
    httpContext.recordAttemptFailure(metrics, new StorageException(404, "Not Found"));

    collected = reader.collectAllMetrics();
    LongPointData httpAttemptPoint =
        getSinglePoint(collected, StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_ATTEMPTS);
    assertThat(
            httpAttemptPoint
                .getAttributes()
                .get(StorageClientMetrics.KEY_HTTP_RESPONSE_STATUS_CODE))
        .isEqualTo(999L);
    assertThat(
            httpAttemptPoint.getAttributes().get(StorageClientMetrics.KEY_RPC_RESPONSE_STATUS_CODE))
        .isEqualTo("");
  }

  @Test
  public void gcpClientMethod_excludedFromAttemptAndErrorMetrics_includedInOperationMetrics() {
    Attributes base =
        Attributes.of(
            StorageClientMetrics.KEY_RPC_SYSTEM_NAME,
            "grpc",
            StorageClientMetrics.KEY_GCP_CLIENT_METHOD,
            "Storage.get");
    StorageMetricsContext context = StorageMetricsContext.create("GetObject", base);
    context.recordAttemptFailure(metrics, Status.UNAVAILABLE.asRuntimeException());
    context.recordAttemptSuccess(metrics);
    context.recordOperation(metrics, null);

    Collection<MetricData> collected = reader.collectAllMetrics();

    MetricData attemptsMetric =
        findMetric(collected, StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_ATTEMPTS);
    assertThat(attemptsMetric).isNotNull();
    for (LongPointData point : attemptsMetric.getLongSumData().getPoints()) {
      assertThat(point.getAttributes().get(StorageClientMetrics.KEY_GCP_CLIENT_METHOD)).isNull();
    }

    LongPointData errorPoint =
        getSinglePoint(collected, StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_ERRORS);
    assertThat(errorPoint.getAttributes().get(StorageClientMetrics.KEY_GCP_CLIENT_METHOD)).isNull();

    LongPointData opPoint =
        getSinglePoint(collected, StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_OPERATIONS);
    assertThat(opPoint.getAttributes().get(StorageClientMetrics.KEY_GCP_CLIENT_METHOD))
        .isEqualTo("Storage.get");

    MetricData durationMetric =
        findMetric(collected, StorageClientMetrics.METRIC_GCP_CLIENT_REQUEST_DURATION);
    assertThat(durationMetric).isNotNull();
    HistogramPointData durationPoint =
        durationMetric.getHistogramData().getPoints().iterator().next();
    assertThat(durationPoint.getAttributes().get(StorageClientMetrics.KEY_GCP_CLIENT_METHOD))
        .isEqualTo("Storage.get");
  }

  @Test
  public void recordAttemptFailure_withoutStatusCode_usesTransportDefaultFallbacks() {
    Attributes grpcBase = Attributes.of(StorageClientMetrics.KEY_RPC_SYSTEM_NAME, "grpc");
    StorageMetricsContext grpcContext = StorageMetricsContext.create("GetObject", grpcBase);
    grpcContext.recordAttemptFailure(metrics, new RuntimeException("connection reset"));

    Collection<MetricData> collected = reader.collectAllMetrics();
    LongPointData grpcAttemptPoint =
        getSinglePoint(collected, StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_ATTEMPTS);
    assertThat(
            grpcAttemptPoint.getAttributes().get(StorageClientMetrics.KEY_RPC_RESPONSE_STATUS_CODE))
        .isEqualTo(StorageErrorTypeMapper.STATUS_UNKNOWN);
    assertThat(
            grpcAttemptPoint
                .getAttributes()
                .get(StorageClientMetrics.KEY_HTTP_RESPONSE_STATUS_CODE))
        .isEqualTo(0L);

    resetMetrics();
    Attributes httpBase = Attributes.of(StorageClientMetrics.KEY_RPC_SYSTEM_NAME, "http");
    StorageMetricsContext httpContext = StorageMetricsContext.create("GetObject", httpBase);
    httpContext.recordAttemptFailure(metrics, new RuntimeException("connection reset"));

    collected = reader.collectAllMetrics();
    LongPointData httpAttemptPoint =
        getSinglePoint(collected, StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_ATTEMPTS);
    assertThat(
            httpAttemptPoint
                .getAttributes()
                .get(StorageClientMetrics.KEY_HTTP_RESPONSE_STATUS_CODE))
        .isEqualTo(0L);
    assertThat(
            httpAttemptPoint.getAttributes().get(StorageClientMetrics.KEY_RPC_RESPONSE_STATUS_CODE))
        .isEqualTo("");
  }

  @Test
  public void recordAttemptFailure_apiExceptionWithNullStatusCode_fallsBackToUnknown() {
    Attributes grpcBase = Attributes.of(StorageClientMetrics.KEY_RPC_SYSTEM_NAME, "grpc");
    StorageMetricsContext grpcContext = StorageMetricsContext.create("GetObject", grpcBase);
    StatusCode nullCodeStatus =
        new StatusCode() {
          @Override
          public @Nullable Code getCode() {
            return null;
          }

          @Override
          public @Nullable Object getTransportCode() {
            return null;
          }
        };
    ApiException nullStatusApiEx = new ApiException("null code", null, nullCodeStatus, false);
    grpcContext.recordAttemptFailure(metrics, nullStatusApiEx);

    Collection<MetricData> collected = reader.collectAllMetrics();
    LongPointData attemptPoint =
        getSinglePoint(collected, StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_ATTEMPTS);
    assertThat(attemptPoint.getAttributes().get(StorageClientMetrics.KEY_RPC_RESPONSE_STATUS_CODE))
        .isEqualTo(StorageErrorTypeMapper.STATUS_UNKNOWN);
  }

  @Test
  public void recordAttemptFailure_topLevelSelfCausingException_extractsStatusCode() {
    StatusRuntimeException selfCausingGrpc =
        new StatusRuntimeException(Status.UNAVAILABLE) {
          @Override
          public synchronized Throwable getCause() {
            return this;
          }
        };
    Attributes grpcBase = Attributes.of(StorageClientMetrics.KEY_RPC_SYSTEM_NAME, "grpc");
    StorageMetricsContext grpcContext = StorageMetricsContext.create("GetObject", grpcBase);
    grpcContext.recordAttemptFailure(metrics, selfCausingGrpc);

    Collection<MetricData> collected = reader.collectAllMetrics();
    LongPointData grpcAttemptPoint =
        getSinglePoint(collected, StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_ATTEMPTS);
    assertThat(
            grpcAttemptPoint.getAttributes().get(StorageClientMetrics.KEY_RPC_RESPONSE_STATUS_CODE))
        .isEqualTo("UNAVAILABLE");

    resetMetrics();
    HttpResponseException selfCausingHttp =
        new HttpResponseException(
            new HttpResponseException.Builder(503, "Service Unavailable", new HttpHeaders())) {
          @Override
          public synchronized Throwable getCause() {
            return this;
          }
        };
    Attributes httpBase = Attributes.of(StorageClientMetrics.KEY_RPC_SYSTEM_NAME, "http");
    StorageMetricsContext httpContext = StorageMetricsContext.create("GetObject", httpBase);
    httpContext.recordAttemptFailure(metrics, selfCausingHttp);

    collected = reader.collectAllMetrics();
    LongPointData httpAttemptPoint =
        getSinglePoint(collected, StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_ATTEMPTS);
    assertThat(
            httpAttemptPoint
                .getAttributes()
                .get(StorageClientMetrics.KEY_HTTP_RESPONSE_STATUS_CODE))
        .isEqualTo(503L);
  }

  @Test
  public void recordAttemptFailure_grpcStatusExceptionsWithNullStatus_fallsBackToUnknown()
      throws Exception {
    Attributes grpcBase = Attributes.of(StorageClientMetrics.KEY_RPC_SYSTEM_NAME, "grpc");
    StorageMetricsContext grpcContext = StorageMetricsContext.create("GetObject", grpcBase);

    StatusRuntimeException nullStatusSre = new StatusRuntimeException(Status.UNKNOWN);
    Field sreStatusField = StatusRuntimeException.class.getDeclaredField("status");
    sreStatusField.setAccessible(true);
    sreStatusField.set(nullStatusSre, null);
    grpcContext.recordAttemptFailure(metrics, nullStatusSre);

    Collection<MetricData> collected = reader.collectAllMetrics();
    LongPointData sreAttemptPoint =
        getSinglePoint(collected, StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_ATTEMPTS);
    assertThat(
            sreAttemptPoint.getAttributes().get(StorageClientMetrics.KEY_RPC_RESPONSE_STATUS_CODE))
        .isEqualTo(StorageErrorTypeMapper.STATUS_UNKNOWN);

    resetMetrics();
    StatusException nullStatusSe = new StatusException(Status.UNKNOWN);
    Field seStatusField = StatusException.class.getDeclaredField("status");
    seStatusField.setAccessible(true);
    seStatusField.set(nullStatusSe, null);
    grpcContext.recordAttemptFailure(metrics, nullStatusSe);

    collected = reader.collectAllMetrics();
    LongPointData seAttemptPoint =
        getSinglePoint(collected, StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_ATTEMPTS);
    assertThat(
            seAttemptPoint.getAttributes().get(StorageClientMetrics.KEY_RPC_RESPONSE_STATUS_CODE))
        .isEqualTo(StorageErrorTypeMapper.STATUS_UNKNOWN);
  }

  @Test
  public void recordOperation_recordsRequestBodySize_whenWriteObjectAndBytesGreaterThanZero() {
    StorageMetricsContext context = metrics.createContext("WriteObject");
    context.setRequestBytes(2048L);
    context.recordOperation(metrics, null);

    Collection<MetricData> collected = reader.collectAllMetrics();
    HistogramPointData point =
        getSingleHistogramPoint(
            collected, StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_REQUEST_BODY_SIZE);
    assertThat(point.getCount()).isEqualTo(1L);
    assertThat(point.getSum()).isEqualTo(2048.0);
    Attributes attrs = point.getAttributes();
    assertThat(attrs.asMap().keySet())
        .containsExactly(
            StorageClientMetrics.KEY_GCP_CLIENT_SERVICE,
            StorageClientMetrics.KEY_GCP_CLIENT_VERSION,
            StorageClientMetrics.KEY_GCP_CLIENT_ARTIFACT,
            StorageClientMetrics.KEY_GCP_STORAGE_OPERATION,
            StorageClientMetrics.KEY_GCP_CLIENT_METHOD);
    assertThat(attrs.get(StorageClientMetrics.KEY_GCP_CLIENT_SERVICE))
        .isEqualTo(StorageClientMetrics.SERVICE_STORAGE);
    assertThat(attrs.get(StorageClientMetrics.KEY_GCP_CLIENT_VERSION))
        .isEqualTo(StorageOptions.version());
    assertThat(attrs.get(StorageClientMetrics.KEY_GCP_CLIENT_ARTIFACT))
        .isEqualTo(StorageClientMetrics.ARTIFACT_STORAGE);
    assertThat(attrs.get(StorageClientMetrics.KEY_GCP_STORAGE_OPERATION)).isEqualTo("WriteObject");
    assertThat(attrs.get(StorageClientMetrics.KEY_GCP_CLIENT_METHOD)).isEqualTo("WriteObject");
  }

  @Test
  public void recordOperation_doesNotRecordRequestBodySize_whenNotWriteObject() {
    StorageMetricsContext context = metrics.createContext("ReadObject");
    context.setRequestBytes(2048L);
    context.recordOperation(metrics, null);

    Collection<MetricData> collected = reader.collectAllMetrics();
    assertThat(
            findMetric(collected, StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_REQUEST_BODY_SIZE))
        .isNull();
    LongPointData opPoint =
        getSinglePoint(collected, StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_OPERATIONS);
    assertThat(opPoint.getValue()).isEqualTo(1L);
    assertThat(opPoint.getAttributes().get(StorageClientMetrics.KEY_GCP_STORAGE_OPERATION))
        .isEqualTo("ReadObject");
  }

  @Test
  public void baseStorageWriteChannel_recordsRequestBodySize_whenZeroBytesWritten()
      throws IOException {
    StorageMetricsContext context = metrics.createMultiStepContext("WriteObject");

    BaseStorageWriteChannel<BlobInfo> channel = createTestWriteChannel(context, metrics, false, -1);
    channel.close();

    Collection<MetricData> collected = reader.collectAllMetrics();
    HistogramPointData bodyPoint =
        getSingleHistogramPoint(
            collected, StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_REQUEST_BODY_SIZE);
    assertThat(bodyPoint.getCount()).isEqualTo(1L);
    assertThat(bodyPoint.getSum()).isEqualTo(0.0);
    LongPointData opPoint =
        getSinglePoint(collected, StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_OPERATIONS);
    assertThat(opPoint.getValue()).isEqualTo(1L);
  }

  @Test
  public void baseStorageWriteChannel_recordsRequestBodySizeEvenWhenCloseFails()
      throws IOException {
    StorageMetricsContext context = metrics.createMultiStepContext("WriteObject");

    BaseStorageWriteChannel<BlobInfo> channel = createTestWriteChannel(context, metrics, true, -1);
    channel.write(ByteBuffer.wrap(new byte[128]));
    channel.write(ByteBuffer.wrap(new byte[384]));
    assertThrows(StorageException.class, channel::close);

    Collection<MetricData> collected = reader.collectAllMetrics();
    HistogramPointData point =
        getSingleHistogramPoint(
            collected, StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_REQUEST_BODY_SIZE);
    assertThat(point.getCount()).isEqualTo(1L);
    assertThat(point.getSum()).isEqualTo(512.0);
    assertThat(point.getAttributes().get(StorageClientMetrics.KEY_GCP_STORAGE_OPERATION))
        .isEqualTo("WriteObject");
  }

  @Test
  public void baseStorageWriteChannel_recordsPartiallyConsumedBytes_whenWriteThrows()
      throws IOException {
    StorageMetricsContext context = metrics.createMultiStepContext("WriteObject");
    BaseStorageWriteChannel<BlobInfo> channel =
        createTestWriteChannel(context, metrics, false, 256);

    assertThrows(IOException.class, () -> channel.write(ByteBuffer.wrap(new byte[600])));
    channel.close();

    Collection<MetricData> collected = reader.collectAllMetrics();
    HistogramPointData point =
        getSingleHistogramPoint(
            collected, StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_REQUEST_BODY_SIZE);
    assertThat(point.getCount()).isEqualTo(1L);
    assertThat(point.getSum()).isEqualTo(256.0);
    LongPointData opPoint =
        getSinglePoint(collected, StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_OPERATIONS);
    assertThat(opPoint.getAttributes().get(StorageClientMetrics.KEY_ERROR_TYPE))
        .isEqualTo(StorageErrorTypeMapper.STATUS_CONNECTION_ERROR);
  }

  @Test
  public void storageImpl_createBytes_recordsRequestBodySize() {
    StorageImpl storage = createMockHttpStorage(null, true);
    BlobInfo blobInfo = BlobInfo.newBuilder("b", "n").build();

    storage.create(blobInfo, new byte[100]);

    assertHttpRequestBodySize(100L);
  }

  @Test
  @SuppressWarnings("deprecation")
  public void storageImpl_createInputStream_recordsRequestBodySize() {
    StorageImpl storage = createMockHttpStorage(null, true);
    BlobInfo blobInfo = BlobInfo.newBuilder("b", "n").build();

    storage.create(blobInfo, new ByteArrayInputStream(new byte[200]));

    assertHttpRequestBodySize(200L);
  }

  @Test
  @SuppressWarnings("deprecation")
  public void
      storageImpl_createInputStream_whenStreamThrowsMidCopy_recordsPartialRequestBodySize() {
    StorageImpl storage = createMockHttpStorage(null, true);
    BlobInfo blobInfo = BlobInfo.newBuilder("b", "n").build();
    // Cross ByteStreams.copy's 8 KiB buffer before failing.
    int bytesBeforeFailure = 3 * 8192 + 17;
    InputStream failingStream =
        new SequenceInputStream(
            new ByteArrayInputStream(new byte[bytesBeforeFailure]),
            new InputStream() {
              @Override
              public int read() throws IOException {
                throw new IOException("simulated stream failure");
              }
            });

    assertThrows(StorageException.class, () -> storage.create(blobInfo, failingStream));

    assertHttpRequestBodySize(bytesBeforeFailure);
    LongPointData opPoint =
        getSinglePoint(
            reader.collectAllMetrics(), StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_OPERATIONS);
    assertThat(opPoint.getAttributes().get(StorageClientMetrics.KEY_GCP_STORAGE_OPERATION))
        .isEqualTo("WriteObject");
    assertThat(opPoint.getAttributes().get(StorageClientMetrics.KEY_ERROR_TYPE))
        .isNotEqualTo(StorageErrorTypeMapper.STATUS_OK);
  }

  @Test
  @SuppressWarnings("deprecation")
  public void storageImpl_createInputStream_whenMetricsDisabled_doesNotWrapStream() {
    StorageRpc storageRpcMock = mock(StorageRpc.class);
    StorageImpl storage = createMockHttpStorage(storageRpcMock, false);
    BlobInfo blobInfo = BlobInfo.newBuilder("b", "n").build();
    ByteArrayInputStream rawStream = new ByteArrayInputStream(new byte[64]);

    storage.create(blobInfo, rawStream);

    verify(storageRpcMock).create(any(StorageObject.class), same(rawStream), any());
    assertThat(reader.collectAllMetrics()).isEmpty();
  }

  @Test
  public void storageImpl_createFromInputStream_recordsRequestBodySize() throws IOException {
    StorageImpl storage = createMockHttpStorage(null, true);
    BlobInfo blobInfo = BlobInfo.newBuilder("b", "n").build();

    storage.createFrom(blobInfo, new ByteArrayInputStream(new byte[250]));

    assertHttpRequestBodySize(250L);
  }

  @Test
  public void storageImpl_createFromPath_recordsRequestBodySize() throws IOException {
    StorageImpl storage = createMockHttpStorage(null, true);
    BlobInfo blobInfo = BlobInfo.newBuilder("b", "n").build();
    Path file1 = tempFolder.newFile("f1.bin").toPath();
    Files.write(file1, new byte[300]);

    storage.createFrom(blobInfo, file1);

    assertHttpRequestBodySize(300L);
  }

  @Test
  public void storageImpl_createEmptyBlob_recordsZeroRequestBodySize() {
    StorageImpl storage = createMockHttpStorage(null, true);
    BlobInfo blobInfo = BlobInfo.newBuilder("b", "n").build();

    storage.create(blobInfo);

    assertHttpRequestBodySize(0L);
  }

  @Test
  public void storageImpl_writer_recordsRequestBodySize() throws IOException {
    StorageImpl storage = createMockHttpStorage(null, true);
    BlobInfo blobInfo = BlobInfo.newBuilder("b", "n").build();

    try (WriteChannel writer = storage.writer(blobInfo)) {
      writer.write(ByteBuffer.wrap(new byte[350]));
    }

    assertHttpRequestBodySize(350L);
  }

  @Test
  public void blobWriteChannelV2_restore_recordsRestoredAndSubsequentRequestBodySize()
      throws IOException {
    StorageImpl storage = createMockHttpStorage(null, true);
    BlobInfo blobInfo = BlobInfo.newBuilder("b", "n").build();
    int chunkSize = 256 * 1024;
    WriteChannel initial = storage.writer(blobInfo);
    initial.setChunkSize(chunkSize);
    initial.write(ByteBuffer.wrap(new byte[chunkSize + 500]));
    assertThat(((BaseStorageWriteChannel<?>) initial).getCommittedPosition()).isEqualTo(chunkSize);
    RestorableState<WriteChannel> capturedState = initial.capture();

    try (WriteChannel restored = capturedState.restore()) {
      restored.write(ByteBuffer.wrap(new byte[200]));
    }

    assertHttpRequestBodySize(chunkSize + 500L + 200L);
  }

  @Test
  public void storageImpl_internalDirectUpload_doesNotRecordRequestBodySize() {
    StorageRpc storageRpcMock = mock(StorageRpc.class);
    StorageImpl storage = createMockHttpStorage(storageRpcMock, true);
    BlobInfo blobInfo = BlobInfo.newBuilder("b", "n").build();

    // 3-arg internalDirectUpload is the PCU part upload hook and must not emit operation metrics.
    storage.internalDirectUpload(blobInfo, Opts.empty(), ByteBuffer.wrap(new byte[999]));

    verify(storageRpcMock).create(any(StorageObject.class), any(InputStream.class), any());
    Collection<MetricData> collected = reader.collectAllMetrics();
    assertThat(
            findMetric(collected, StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_REQUEST_BODY_SIZE))
        .isNull();
    assertThat(findMetric(collected, StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_OPERATIONS))
        .isNull();
  }

  private StorageImpl createMockHttpStorage(
      @Nullable StorageRpc customRpcMock, boolean enableOtelMetrics) {
    StorageRpcFactory rpcFactoryMock = mock(StorageRpcFactory.class);
    StorageRpc storageRpcMock = customRpcMock != null ? customRpcMock : mock(StorageRpc.class);
    when(rpcFactoryMock.create(any(StorageOptions.class))).thenReturn(storageRpcMock);
    when(storageRpcMock.create(any(StorageObject.class), any(InputStream.class), any()))
        .thenAnswer(
            inv -> {
              InputStream in = inv.getArgument(1);
              ByteStreams.exhaust(in);
              return new StorageObject().setBucket("b").setName("n");
            });
    when(storageRpcMock.open(any(StorageObject.class), any()))
        .thenReturn("http://localhost/upload-session-1");

    MockHttpTransport mockTransport =
        new MockHttpTransport() {
          @Override
          public LowLevelHttpRequest buildRequest(String method, String url) {
            return new MockLowLevelHttpRequest(url) {
              @Override
              public LowLevelHttpResponse execute() {
                String contentRange = getFirstHeaderValue("content-range");
                if (contentRange != null && contentRange.endsWith("/*")) {
                  String[] rangeParts = contentRange.substring("bytes ".length()).split("/");
                  return new MockLowLevelHttpResponse()
                      .setStatusCode(308)
                      .addHeader("Range", "bytes=" + rangeParts[0]);
                }
                long totalSize = getContentLength();
                if (contentRange != null && contentRange.contains("/")) {
                  totalSize = Long.parseLong(contentRange.substring(contentRange.indexOf('/') + 1));
                }
                String json =
                    String.format(
                        Locale.US, "{\"bucket\":\"b\",\"name\":\"n\",\"size\":\"%d\"}", totalSize);
                return new MockLowLevelHttpResponse()
                    .setStatusCode(200)
                    .setContentType("application/json; charset=UTF-8")
                    .addHeader("content-type", "application/json; charset=UTF-8")
                    .setContent(json);
              }
            };
          }
        };
    com.google.api.services.storage.Storage apiary =
        new com.google.api.services.storage.Storage(
            mockTransport, GsonFactory.getDefaultInstance(), null);
    when(storageRpcMock.getStorage()).thenReturn(apiary);

    HttpStorageOptions options =
        HttpStorageOptions.newBuilder()
            .setProjectId("test-proj")
            .setCredentials(NoCredentials.getInstance())
            .setServiceRpcFactory(rpcFactoryMock)
            .setRetrySettings(ServiceOptions.getNoRetrySettings())
            .setEnableOtelMetrics(enableOtelMetrics)
            .setMeterProvider(provider)
            .build();
    return (StorageImpl) options.getService();
  }

  private void assertHttpRequestBodySize(long expectedBytes) {
    HistogramPointData point =
        getSingleHistogramPoint(
            reader.collectAllMetrics(),
            StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_REQUEST_BODY_SIZE);
    assertThat(point.getCount()).isEqualTo(1L);
    assertThat(point.getSum()).isEqualTo((double) expectedBytes);
    assertHttpRequestBodySizeAttributes(point.getAttributes());
  }

  private static void assertHttpRequestBodySizeAttributes(Attributes attrs) {
    assertThat(attrs.asMap().keySet())
        .containsExactly(
            StorageClientMetrics.KEY_GCP_CLIENT_SERVICE,
            StorageClientMetrics.KEY_GCP_CLIENT_VERSION,
            StorageClientMetrics.KEY_GCP_CLIENT_ARTIFACT,
            StorageClientMetrics.KEY_RPC_SYSTEM_NAME,
            StorageClientMetrics.KEY_SERVER_ADDRESS,
            StorageClientMetrics.KEY_GCP_STORAGE_OPERATION,
            StorageClientMetrics.KEY_GCP_CLIENT_METHOD);
    assertThat(attrs.get(StorageClientMetrics.KEY_RPC_SYSTEM_NAME)).isEqualTo("http");
    assertThat(attrs.get(StorageClientMetrics.KEY_SERVER_ADDRESS))
        .isEqualTo("storage.googleapis.com");
    assertThat(attrs.get(StorageClientMetrics.KEY_GCP_STORAGE_OPERATION)).isEqualTo("WriteObject");
    assertThat(attrs.get(StorageClientMetrics.KEY_GCP_CLIENT_METHOD)).isEqualTo("WriteObject");
  }

  @Test
  public void recordOperation_recordsResponseBodySize_whenReadObjectAndBytesGreaterThanZero() {
    StorageMetricsContext context = metrics.createContext("ReadObject");
    context.setResponseBytes(4096L);
    context.recordOperation(metrics, null);

    Collection<MetricData> collected = reader.collectAllMetrics();
    HistogramPointData point =
        getSingleHistogramPoint(
            collected, StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_RESPONSE_BODY_SIZE);
    assertThat(point.getCount()).isEqualTo(1L);
    assertThat(point.getSum()).isEqualTo(4096.0);
    Attributes attrs = point.getAttributes();
    assertThat(attrs.asMap().keySet())
        .containsExactly(
            StorageClientMetrics.KEY_GCP_CLIENT_SERVICE,
            StorageClientMetrics.KEY_GCP_CLIENT_VERSION,
            StorageClientMetrics.KEY_GCP_CLIENT_ARTIFACT,
            StorageClientMetrics.KEY_GCP_STORAGE_OPERATION,
            StorageClientMetrics.KEY_GCP_CLIENT_METHOD);
    assertThat(attrs.get(StorageClientMetrics.KEY_GCP_STORAGE_OPERATION)).isEqualTo("ReadObject");
    assertThat(attrs.get(StorageClientMetrics.KEY_GCP_CLIENT_METHOD)).isEqualTo("ReadObject");
  }

  @Test
  public void recordOperation_doesNotRecordResponseBodySize_whenNotReadObject() {
    StorageMetricsContext context = metrics.createContext("WriteObject");
    context.setResponseBytes(4096L);
    context.recordOperation(metrics, null);

    Collection<MetricData> collected = reader.collectAllMetrics();
    assertThat(
            findMetric(
                collected, StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_RESPONSE_BODY_SIZE))
        .isNull();
    LongPointData opPoint =
        getSinglePoint(collected, StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_OPERATIONS);
    assertThat(opPoint.getValue()).isEqualTo(1L);
    assertThat(opPoint.getAttributes().get(StorageClientMetrics.KEY_GCP_STORAGE_OPERATION))
        .isEqualTo("WriteObject");
  }

  @Test
  public void baseStorageReadChannel_recordsResponseBodySizeOnClose_fullRead() throws IOException {
    StorageMetricsContext context = metrics.createMultiStepContext("ReadObject");

    byte[] payload = "0123456789abcdef0123456789abcdef".getBytes(StandardCharsets.UTF_8);
    try (StorageReadChannel channel = new FakeStorageReadChannel(payload, null, context, metrics)) {
      ByteBuffer buf = ByteBuffer.allocate(10);
      int total = 0;
      int r;
      while ((r = channel.read(buf)) != -1) {
        total += r;
        buf.clear();
      }
      assertThat(total).isEqualTo(payload.length);
    }

    Collection<MetricData> collected = reader.collectAllMetrics();
    HistogramPointData point =
        getSingleHistogramPoint(
            collected, StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_RESPONSE_BODY_SIZE);
    assertThat(point.getCount()).isEqualTo(1L);
    assertThat(point.getSum()).isEqualTo((double) payload.length);
    LongPointData opPoint =
        getSinglePoint(collected, StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_OPERATIONS);
    assertThat(opPoint.getAttributes().get(StorageClientMetrics.KEY_ERROR_TYPE))
        .isEqualTo(StorageErrorTypeMapper.STATUS_OK);
  }

  @Test
  public void baseStorageReadChannel_recordsResponseBodySizeOnClose_partialReadEarlyClose()
      throws IOException {
    StorageMetricsContext context = metrics.createMultiStepContext("ReadObject");

    byte[] payload = new byte[100];
    try (StorageReadChannel channel = new FakeStorageReadChannel(payload, null, context, metrics)) {
      ByteBuffer buf = ByteBuffer.allocate(12);
      int read = channel.read(buf);
      assertThat(read).isEqualTo(12);
    }

    Collection<MetricData> collected = reader.collectAllMetrics();
    HistogramPointData point =
        getSingleHistogramPoint(
            collected, StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_RESPONSE_BODY_SIZE);
    assertThat(point.getCount()).isEqualTo(1L);
    assertThat(point.getSum()).isEqualTo(12.0);
  }

  @Test
  public void baseStorageReadChannel_recordsResponseBodySize_whenClosedWithoutReading() {
    StorageMetricsContext context = metrics.createMultiStepContext("ReadObject");

    byte[] payload = new byte[100];
    try (StorageReadChannel ignored = new FakeStorageReadChannel(payload, null, context, metrics)) {
      // Close immediately without reading any bytes.
    }

    Collection<MetricData> collected = reader.collectAllMetrics();
    HistogramPointData point =
        getSingleHistogramPoint(
            collected, StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_RESPONSE_BODY_SIZE);
    assertThat(point.getCount()).isEqualTo(1L);
    assertThat(point.getSum()).isEqualTo(0.0);
    assertThat(findMetric(collected, StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_OPERATIONS))
        .isNotNull();
  }

  @Test
  public void baseStorageReadChannel_recordsPartialBytesAndError_whenMidStreamErrorOccurs()
      throws IOException {
    StorageMetricsContext context = metrics.createMultiStepContext("ReadObject");

    byte[] payload = new byte[64];
    StorageException midStreamError = new StorageException(503, "Service Unavailable");
    try (StorageReadChannel channel =
        new FakeStorageReadChannel(payload, midStreamError, context, metrics)) {
      ByteBuffer buf = ByteBuffer.allocate(16);
      assertThat(channel.read(buf)).isEqualTo(16);
      buf.clear();
      IOException thrown = assertThrows(IOException.class, () -> channel.read(buf));
      assertThat(thrown).hasCauseThat().isSameInstanceAs(midStreamError);
    }

    assertResponseBodySize(16L, StorageErrorTypeMapper.STATUS_UNAVAILABLE);
  }

  @Test
  public void storageImpl_readAllBytes_recordsResponseBodySize() {
    byte[] payload = "response-body-bytes".getBytes(StandardCharsets.UTF_8);
    StorageRpc storageRpc = mock(StorageRpc.class);
    when(storageRpc.load(any(StorageObject.class), anyMap())).thenReturn(payload);
    Storage storage = createMockHttpReadStorage(storageRpc, true);

    byte[] actual = storage.readAllBytes(BlobId.of("b", "ok"));
    assertThat(actual).isEqualTo(payload);

    assertResponseBodySize(payload.length, StorageErrorTypeMapper.STATUS_OK);
  }

  @Test
  public void storageImpl_readAllBytes_whenEmptyBlob_recordsZeroResponseBodySize() {
    StorageRpc storageRpc = mock(StorageRpc.class);
    when(storageRpc.load(any(StorageObject.class), anyMap())).thenReturn(new byte[0]);
    Storage storage = createMockHttpReadStorage(storageRpc, true);

    assertThat(storage.readAllBytes(BlobId.of("b", "empty"))).isEmpty();

    assertResponseBodySize(0L, StorageErrorTypeMapper.STATUS_OK);
  }

  @Test
  public void storageImpl_readAllBytes_whenFailed_recordsZeroResponseBodySizeAndError() {
    StorageRpc storageRpc = mock(StorageRpc.class);
    when(storageRpc.load(any(StorageObject.class), anyMap()))
        .thenThrow(new StorageException(403, "Forbidden"));
    Storage storage = createMockHttpReadStorage(storageRpc, true);

    assertThrows(StorageException.class, () -> storage.readAllBytes(BlobId.of("b", "fail")));

    assertResponseBodySize(0L, "PERMISSION_DENIED");
  }

  @Test
  public void storageImpl_readAllBytes_whenMetricsDisabled_doesNotEmitMetrics() {
    byte[] payload = "response-body-bytes".getBytes(StandardCharsets.UTF_8);
    StorageRpc storageRpc = mock(StorageRpc.class);
    when(storageRpc.load(any(StorageObject.class), anyMap())).thenReturn(payload);
    Storage storage = createMockHttpReadStorage(storageRpc, false);

    assertThat(storage.readAllBytes(BlobId.of("b", "ok"))).isEqualTo(payload);
    assertThat(reader.collectAllMetrics()).isEmpty();
  }

  @Test
  public void storageImpl_downloadTo_recordsResponseBodySize_acrossRetriesWithoutDoubleCounting() {
    StorageRpc storageRpc = mock(StorageRpc.class);
    byte[] payload =
        "0123456789abcdefghij0123456789abcdefghij0123456789".getBytes(StandardCharsets.UTF_8);
    AtomicInteger callCount = new AtomicInteger(0);
    doAnswer(
            invocation -> {
              long position = invocation.getArgument(2);
              OutputStream out = invocation.getArgument(3);
              int attempt = callCount.incrementAndGet();
              if (attempt == 1) {
                out.write(payload, 0, 20);
                throw new StorageException(503, "Transient failure after 20 bytes");
              }
              out.write(payload, (int) position, payload.length - (int) position);
              return (long) (payload.length - (int) position);
            })
        .when(storageRpc)
        .read(any(StorageObject.class), anyMap(), anyLong(), any(OutputStream.class));

    HttpStorageOptions options =
        HttpStorageOptions.newBuilder()
            .setProjectId("test-proj")
            .setCredentials(NoCredentials.getInstance())
            .setServiceRpcFactory(ignored -> storageRpc)
            .setRetrySettings(
                RetrySettings.newBuilder()
                    .setMaxAttempts(3)
                    .setInitialRetryDelayDuration(Duration.ofMillis(1))
                    .setMaxRetryDelayDuration(Duration.ofMillis(5))
                    .setRetryDelayMultiplier(1.0)
                    .build())
            .setMeterProvider(provider)
            .setEnableOtelMetrics(true)
            .build();
    Storage storage = options.getService();

    ByteArrayOutputStream out = new ByteArrayOutputStream();
    storage.downloadTo(BlobId.of("b", "o"), out);
    assertThat(out.toByteArray()).isEqualTo(payload);
    assertThat(callCount.get()).isEqualTo(2);

    assertResponseBodySize(payload.length, StorageErrorTypeMapper.STATUS_OK);
  }

  @Test
  public void storageImpl_downloadTo_recordsPartialResponseBodySize_whenTerminalFailureOccurs() {
    StorageRpc storageRpc = mock(StorageRpc.class);
    byte[] partial = new byte[24];
    doAnswer(
            invocation -> {
              OutputStream out = invocation.getArgument(3);
              out.write(partial);
              throw new StorageException(403, "Forbidden after partial download");
            })
        .when(storageRpc)
        .read(any(StorageObject.class), anyMap(), anyLong(), any(OutputStream.class));
    Storage storage = createMockHttpReadStorage(storageRpc, true);

    ByteArrayOutputStream out = new ByteArrayOutputStream();
    assertThrows(StorageException.class, () -> storage.downloadTo(BlobId.of("b", "fail"), out));
    assertThat(out.size()).isEqualTo(partial.length);

    assertResponseBodySize(partial.length, "PERMISSION_DENIED");
  }

  @Test
  public void storageImpl_reader_recordsResponseBodySize() throws IOException {
    byte[] payload = "http-reader-payload".getBytes(StandardCharsets.UTF_8);
    StorageRpc storageRpc = mock(StorageRpc.class);
    MockHttpTransport readTransport =
        new MockHttpTransport() {
          @Override
          public LowLevelHttpRequest buildRequest(String method, String url) {
            return new MockLowLevelHttpRequest(url) {
              @Override
              public LowLevelHttpResponse execute() {
                return new MockLowLevelHttpResponse()
                    .setStatusCode(200)
                    .addHeader("Content-Length", Integer.toString(payload.length))
                    .setContent(payload);
              }
            };
          }
        };
    com.google.api.services.storage.Storage apiary =
        new com.google.api.services.storage.Storage(
            readTransport, GsonFactory.getDefaultInstance(), null);
    when(storageRpc.getStorage()).thenReturn(apiary);
    Storage storage = createMockHttpReadStorage(storageRpc, true);

    try (ReadChannel channel = storage.reader(BlobId.of("b", "o"))) {
      ByteArrayOutputStream actual = new ByteArrayOutputStream();
      ByteStreams.copy(channel, Channels.newChannel(actual));
      assertThat(actual.toByteArray()).isEqualTo(payload);
    }

    assertResponseBodySize(payload.length, StorageErrorTypeMapper.STATUS_OK);
  }

  @Test
  public void blobReadSessionAdapter_recordsResponseBodySize_asFutureBytes() throws Exception {
    StorageMetricsContext context = metrics.createMultiStepContext("ReadObject");
    ObjectReadSession fake = fakeSession(config -> ApiFutures.immediateFuture(new byte[25]));

    try (BlobReadSession session =
        BlobReadSessionAdapter.wrap(ApiFutures.immediateFuture(fake), context, metrics).get()) {
      assertThat(session.readAs(ReadProjectionConfigs.asFutureBytes()).get()).hasLength(25);
    }

    assertResponseBodySize(25L, StorageErrorTypeMapper.STATUS_OK);
  }

  @Test
  public void blobReadSessionAdapter_recordsResponseBodySize_asFutureByteString() throws Exception {
    StorageMetricsContext context = metrics.createMultiStepContext("ReadObject");
    DisposableByteString dbs =
        new DisposableByteString() {
          @Override
          public ByteString byteString() {
            return ByteString.copyFrom(new byte[15]);
          }

          @Override
          public void close() {}
        };
    ObjectReadSession fake = fakeSession(config -> ApiFutures.immediateFuture(dbs));

    try (BlobReadSession session =
        BlobReadSessionAdapter.wrap(ApiFutures.immediateFuture(fake), context, metrics).get()) {
      try (DisposableByteString result =
          session.readAs(ReadProjectionConfigs.asFutureByteString()).get()) {
        assertThat(result.byteString().size()).isEqualTo(15);
      }
    }

    assertResponseBodySize(15L, StorageErrorTypeMapper.STATUS_OK);
  }

  @Test
  public void blobReadSessionAdapter_recordsResponseBodySize_asChannel() throws Exception {
    StorageMetricsContext context = metrics.createMultiStepContext("ReadObject");
    ObjectReadSession fake =
        fakeSession(
            config ->
                StorageByteChannels.readable()
                    .asScatteringByteChannel(
                        Channels.newChannel(new ByteArrayInputStream(new byte[40]))));

    try (BlobReadSession session =
        BlobReadSessionAdapter.wrap(ApiFutures.immediateFuture(fake), context, metrics).get()) {
      // Partial read across all 3 ScatteringByteChannel.read overloads (4 + 3 + 3 = 10 of 40 B).
      try (ScatteringByteChannel ch = session.readAs(ReadProjectionConfigs.asChannel())) {
        assertThat(ch.read(ByteBuffer.allocate(4))).isEqualTo(4);
        assertThat(ch.read(new ByteBuffer[] {ByteBuffer.allocate(3)})).isEqualTo(3L);
        assertThat(ch.read(new ByteBuffer[] {ByteBuffer.allocate(3)}, 0, 1)).isEqualTo(3L);
      }
    }

    assertResponseBodySize(10L, StorageErrorTypeMapper.STATUS_OK);
  }

  @Test
  public void blobReadSessionAdapter_recordsResponseBodySize_asSeekableChannel() throws Exception {
    StorageMetricsContext context = metrics.createMultiStepContext("ReadObject");
    Path seekableFile = tempFolder.newFile("seekable.bin").toPath();
    Files.write(seekableFile, new byte[30]);
    ObjectReadSession fake =
        fakeSession(
            config -> {
              try {
                return FileChannel.open(seekableFile, StandardOpenOption.READ);
              } catch (IOException e) {
                throw new UncheckedIOException(e);
              }
            });

    try (BlobReadSession session =
        BlobReadSessionAdapter.wrap(ApiFutures.immediateFuture(fake), context, metrics).get()) {
      try (SeekableByteChannel seekable =
          session.readAs(ReadProjectionConfigs.asSeekableChannel())) {
        assertThat(seekable.read(ByteBuffer.allocate(12))).isEqualTo(12);
      }
    }

    assertResponseBodySize(12L, StorageErrorTypeMapper.STATUS_OK);
  }

  @Test
  public void blobReadSessionAdapter_sumsResponseBodySizeAcrossProjectionsInOneSession()
      throws Exception {
    StorageMetricsContext context = metrics.createMultiStepContext("ReadObject");
    ObjectReadSession fake =
        fakeSession(
            config -> {
              if (config instanceof ReadAsFutureBytes) {
                return ApiFutures.immediateFuture(new byte[25]);
              }
              return StorageByteChannels.readable()
                  .asScatteringByteChannel(
                      Channels.newChannel(new ByteArrayInputStream(new byte[20])));
            });

    try (BlobReadSession session =
        BlobReadSessionAdapter.wrap(ApiFutures.immediateFuture(fake), context, metrics).get()) {
      assertThat(session.readAs(ReadProjectionConfigs.asFutureBytes()).get()).hasLength(25);
      try (ScatteringByteChannel ch = session.readAs(ReadProjectionConfigs.asChannel())) {
        assertThat(ch.read(ByteBuffer.allocate(11))).isEqualTo(11);
      }
    }

    assertResponseBodySize(36L, StorageErrorTypeMapper.STATUS_OK);
  }

  @Test
  public void blobReadSessionAdapter_recordsZeroResponseBodySize_whenOpenFails() {
    StorageMetricsContext context = metrics.createMultiStepContext("ReadObject");

    ApiFuture<ObjectReadSession> failedOpen =
        ApiFutures.immediateFailedFuture(new StorageException(404, "Not Found"));
    ApiFuture<BlobReadSession> wrapped = BlobReadSessionAdapter.wrap(failedOpen, context, metrics);

    assertThrows(ExecutionException.class, wrapped::get);

    assertResponseBodySize(0L, StorageErrorTypeMapper.STATUS_NOT_FOUND);
  }

  @Test
  public void blobReadSessionAdapter_recordsZeroResponseBodySizeAndCancelled_whenOpenCancelled() {
    StorageMetricsContext context = metrics.createMultiStepContext("ReadObject");
    SettableApiFuture<ObjectReadSession> pendingOpen = SettableApiFuture.create();
    ApiFuture<BlobReadSession> wrapped = BlobReadSessionAdapter.wrap(pendingOpen, context, metrics);

    assertThat(wrapped.cancel(true)).isTrue();

    assertResponseBodySize(0L, StorageErrorTypeMapper.STATUS_CANCELLED);
  }

  @Test
  public void blobReadSessionAdapter_recordsPartialBytesAndErrorType_whenFutureProjectionFails()
      throws Exception {
    StorageMetricsContext asyncContext = metrics.createMultiStepContext("ReadObject");
    AtomicInteger futureCalls = new AtomicInteger(0);
    ObjectReadSession failingFutureSession =
        fakeSession(
            config -> {
              if (futureCalls.incrementAndGet() == 1) {
                return ApiFutures.immediateFuture(new byte[25]);
              }
              return ApiFutures.immediateFailedFuture(
                  Status.PERMISSION_DENIED.asRuntimeException());
            });

    try (BlobReadSession session =
        BlobReadSessionAdapter.wrap(
                ApiFutures.immediateFuture(failingFutureSession), asyncContext, metrics)
            .get()) {
      assertThat(session.readAs(ReadProjectionConfigs.asFutureBytes()).get()).hasLength(25);
      ApiFuture<byte[]> failedRead = session.readAs(ReadProjectionConfigs.asFutureBytes());
      assertThrows(ExecutionException.class, failedRead::get);
    }

    assertResponseBodySize(25L, "PERMISSION_DENIED");
    HistogramPointData asyncDurationPoint =
        getSingleHistogramPoint(
            reader.collectAllMetrics(), StorageClientMetrics.METRIC_GCP_CLIENT_REQUEST_DURATION);
    assertThat(asyncDurationPoint.getAttributes().get(StorageClientMetrics.KEY_ERROR_TYPE))
        .isEqualTo("PERMISSION_DENIED");
  }

  @Test
  public void
      blobReadSessionAdapter_doesNotOverwriteSuccess_whenFutureFailsWithAsyncSessionClosedException()
          throws Exception {
    StorageMetricsContext context = metrics.createMultiStepContext("ReadObject");
    ObjectReadSession closingSession =
        fakeSession(
            config ->
                ApiFutures.immediateFailedFuture(
                    new StorageException(
                        0,
                        "Parent stream shutdown",
                        new AsyncSessionClosedException("Session already closed"))));

    try (BlobReadSession session =
        BlobReadSessionAdapter.wrap(ApiFutures.immediateFuture(closingSession), context, metrics)
            .get()) {
      ApiFuture<byte[]> readFuture = session.readAs(ReadProjectionConfigs.asFutureBytes());
      assertThrows(ExecutionException.class, readFuture::get);
    }

    assertResponseBodySize(0L, StorageErrorTypeMapper.STATUS_OK);
  }

  @Test
  public void blobReadSessionAdapter_recordsError_whenReadAsThrowsSynchronously() throws Exception {
    StorageMetricsContext context = metrics.createMultiStepContext("ReadObject");
    ObjectReadSession throwingSession =
        fakeSession(
            config -> {
              throw new StorageException(403, "Forbidden");
            });

    try (BlobReadSession session =
        BlobReadSessionAdapter.wrap(ApiFutures.immediateFuture(throwingSession), context, metrics)
            .get()) {
      assertThrows(
          StorageException.class, () -> session.readAs(ReadProjectionConfigs.asFutureBytes()));
    }

    assertResponseBodySize(0L, "PERMISSION_DENIED");
  }

  @Test
  public void blobReadSessionAdapter_recordsPartialBytesAndErrorType_whenChannelProjectionFails()
      throws Exception {
    StorageMetricsContext channelContext = metrics.createMultiStepContext("ReadObject");
    ReadableByteChannel failingChannel =
        new ReadableByteChannel() {
          private boolean firstRead = true;
          private boolean open = true;

          @Override
          public int read(ByteBuffer dst) throws IOException {
            if (firstRead) {
              firstRead = false;
              int toCopy = Math.min(dst.remaining(), 18);
              dst.put(new byte[toCopy]);
              return toCopy;
            }
            throw new IOException(
                StorageException.coalesce(Status.UNAVAILABLE.asRuntimeException()));
          }

          @Override
          public boolean isOpen() {
            return open;
          }

          @Override
          public void close() {
            open = false;
          }
        };
    ObjectReadSession failingChannelSession =
        fakeSession(
            config -> StorageByteChannels.readable().asScatteringByteChannel(failingChannel));

    try (BlobReadSession session =
        BlobReadSessionAdapter.wrap(
                ApiFutures.immediateFuture(failingChannelSession), channelContext, metrics)
            .get()) {
      try (ScatteringByteChannel ch = session.readAs(ReadProjectionConfigs.asChannel())) {
        assertThat(ch.read(ByteBuffer.allocate(32))).isEqualTo(18);
        assertThrows(IOException.class, () -> ch.read(ByteBuffer.allocate(32)));
      }
    }

    assertResponseBodySize(18L, StorageErrorTypeMapper.STATUS_UNAVAILABLE);
  }

  @Test
  public void blobReadSessionAdapter_recordsPartialBytesAndErrorType_whenChannelCloseFails()
      throws Exception {
    StorageMetricsContext channelContext = metrics.createMultiStepContext("ReadObject");
    ReadableByteChannel closeFailingChannel =
        new ReadableByteChannel() {
          private boolean open = true;

          @Override
          public int read(ByteBuffer dst) {
            int toCopy = Math.min(dst.remaining(), 18);
            dst.put(new byte[toCopy]);
            return toCopy;
          }

          @Override
          public boolean isOpen() {
            return open;
          }

          @Override
          public void close() throws IOException {
            open = false;
            throw new IOException(
                StorageException.coalesce(Status.UNAVAILABLE.asRuntimeException()));
          }
        };
    ObjectReadSession sessionWithCloseFailure =
        fakeSession(
            config -> StorageByteChannels.readable().asScatteringByteChannel(closeFailingChannel));

    try (BlobReadSession session =
        BlobReadSessionAdapter.wrap(
                ApiFutures.immediateFuture(sessionWithCloseFailure), channelContext, metrics)
            .get()) {
      ScatteringByteChannel ch = session.readAs(ReadProjectionConfigs.asChannel());
      assertThat(ch.read(ByteBuffer.allocate(32))).isEqualTo(18);
      assertThrows(IOException.class, ch::close);
    }

    assertResponseBodySize(18L, StorageErrorTypeMapper.STATUS_UNAVAILABLE);
  }

  @Test
  public void blobReadSessionAdapter_whenMetricsDisabled_doesNotWrapChannels() throws Exception {
    ScatteringByteChannel rawChannel =
        StorageByteChannels.readable()
            .asScatteringByteChannel(Channels.newChannel(new ByteArrayInputStream(new byte[8])));
    ObjectReadSession rawSession = fakeSession(config -> rawChannel);

    try (BlobReadSession session =
        BlobReadSessionAdapter.wrap(ApiFutures.immediateFuture(rawSession), null, null).get()) {
      assertThat(session.readAs(ReadProjectionConfigs.asChannel())).isSameInstanceAs(rawChannel);
    }
  }

  @Test
  public void grpcStorageImpl_readAllBytes_recordsResponseBodySize() throws Exception {
    // Payload (20 KiB) exceeds ByteStreams.copy's 8 KiB buffer across multiple chunks.
    int chunk1Len = 16 * 1024;
    int chunk2Len = 4 * 1024;
    byte[] payload = new byte[chunk1Len + chunk2Len];
    for (int i = 0; i < payload.length; i++) {
      payload[i] = (byte) (i & 0x7f);
    }
    ChecksummedTestContent chunk1 = ChecksummedTestContent.of(payload, 0, chunk1Len);
    ChecksummedTestContent chunk2 = ChecksummedTestContent.of(payload, chunk1Len, chunk2Len);

    withFakeGrpcReadStorage(
        payload,
        chunk1,
        chunk2,
        true,
        storage -> {
          byte[] actual = storage.readAllBytes(BlobId.of("b", "ok"));
          assertThat(actual).isEqualTo(payload);

          assertResponseBodySize(payload.length, StorageErrorTypeMapper.STATUS_OK);
        });
  }

  @Test
  public void grpcStorageImpl_readAllBytes_recordsZeroResponseBodySize_whenMidStreamErrorOccurs()
      throws Exception {
    // chunk1 (16 KiB) exceeds ByteStreams.copy's 8 KiB buffer so partial bytes are flushed before
    // the stream fails; readAllBytes still records 0 B because nothing was returned to caller.
    int chunk1Len = 16 * 1024;
    byte[] partialBytes = new byte[chunk1Len];
    ChecksummedTestContent chunk1 = ChecksummedTestContent.of(partialBytes);

    withFakeGrpcReadStorage(
        partialBytes,
        chunk1,
        null,
        true,
        storage -> {
          assertThrows(StorageException.class, () -> storage.readAllBytes(BlobId.of("b", "fail")));

          assertResponseBodySize(0L, "PERMISSION_DENIED");
        });
  }

  @Test
  public void grpcStorageImpl_reader_recordsResponseBodySize() throws Exception {
    byte[] payload = "grpc-reader-payload-bytes".getBytes(StandardCharsets.UTF_8);
    ChecksummedTestContent content = ChecksummedTestContent.of(payload);

    withFakeGrpcReadStorage(
        payload,
        content,
        null,
        true,
        storage -> {
          try (ReadChannel channel = storage.reader(BlobId.of("b", "ok"))) {
            ByteArrayOutputStream actual = new ByteArrayOutputStream();
            ByteStreams.copy(channel, Channels.newChannel(actual));
            assertThat(actual.toByteArray()).isEqualTo(payload);
          }

          assertResponseBodySize(payload.length, StorageErrorTypeMapper.STATUS_OK);
        });
  }

  @Test
  public void grpcStorageImpl_downloadTo_recordsResponseBodySize() throws Exception {
    byte[] payload = "0123456789abcdefghij0123456789".getBytes(StandardCharsets.UTF_8);
    ChecksummedTestContent content = ChecksummedTestContent.of(payload);

    withFakeGrpcReadStorage(
        payload,
        content,
        null,
        true,
        storage -> {
          ByteArrayOutputStream baos = new ByteArrayOutputStream();
          storage.downloadTo(BlobId.of("b", "ok"), baos);
          assertThat(baos.toByteArray()).isEqualTo(payload);

          assertResponseBodySize(payload.length, StorageErrorTypeMapper.STATUS_OK);
        });
  }

  @Test
  public void grpcStorageImpl_downloadTo_recordsPartialResponseBodySize_whenMidStreamErrorOccurs()
      throws Exception {
    byte[] partialChunkBytes = new byte[16 * 1024];
    ChecksummedTestContent partialChunk = ChecksummedTestContent.of(partialChunkBytes);

    withFakeGrpcReadStorage(
        partialChunkBytes,
        partialChunk,
        null,
        true,
        storage -> {
          ByteArrayOutputStream partialOut = new ByteArrayOutputStream();
          assertThrows(
              StorageException.class, () -> storage.downloadTo(BlobId.of("b", "fail"), partialOut));
          assertThat(partialOut.size()).isEqualTo(partialChunkBytes.length);

          assertResponseBodySize(partialChunkBytes.length, "PERMISSION_DENIED");
        });
  }

  @Test
  public void grpcStorageImpl_downloadTo_whenMetricsDisabled_doesNotEmitMetrics() throws Exception {
    byte[] payload = "0123456789abcdefghij0123456789".getBytes(StandardCharsets.UTF_8);
    ChecksummedTestContent content = ChecksummedTestContent.of(payload);

    withFakeGrpcReadStorage(
        payload,
        content,
        null,
        false,
        storage -> {
          ByteArrayOutputStream baos = new ByteArrayOutputStream();
          storage.downloadTo(BlobId.of("b", "ok"), baos);
          assertThat(baos.toByteArray()).isEqualTo(payload);

          assertThat(reader.collectAllMetrics()).isEmpty();
        });
  }

  @Test
  public void grpcStorageImpl_blobReadSession_recordsResponseBodySize() throws Exception {
    byte[] payload = "0123456789abcdefghij0123456789".getBytes(StandardCharsets.UTF_8);
    ChecksummedTestContent content = ChecksummedTestContent.of(payload);

    withFakeGrpcReadStorage(
        payload,
        content,
        null,
        true,
        storage -> {
          try (BlobReadSession session =
              storage.blobReadSession(BlobId.of("b", "ok")).get(5, TimeUnit.SECONDS)) {
            byte[] sessionBytes =
                session.readAs(ReadProjectionConfigs.asFutureBytes()).get(5, TimeUnit.SECONDS);
            assertThat(sessionBytes).isEqualTo(payload);
          }

          assertResponseBodySize(payload.length, StorageErrorTypeMapper.STATUS_OK);
        });
  }

  private static ObjectReadSession fakeSession(Function<ReadProjectionConfig<?>, Object> readAs) {
    return new ObjectReadSession() {
      @Override
      public com.google.storage.v2.Object getResource() {
        return com.google.storage.v2.Object.getDefaultInstance();
      }

      @SuppressWarnings("unchecked")
      @Override
      public <Projection> Projection readAs(ReadProjectionConfig<Projection> config) {
        return (Projection) readAs.apply(config);
      }

      @Override
      public void close() {}
    };
  }

  private Storage createMockHttpReadStorage(StorageRpc storageRpc, boolean enableOtelMetrics) {
    HttpStorageOptions options =
        HttpStorageOptions.newBuilder()
            .setProjectId("test-proj")
            .setCredentials(NoCredentials.getInstance())
            .setServiceRpcFactory(ignored -> storageRpc)
            .setRetrySettings(ServiceOptions.getNoRetrySettings())
            .setMeterProvider(provider)
            .setEnableOtelMetrics(enableOtelMetrics)
            .build();
    return options.getService();
  }

  @FunctionalInterface
  private interface GrpcStorageReadConsumer {
    void accept(Storage storage) throws Exception;
  }

  private void withFakeGrpcReadStorage(
      byte[] payload,
      ChecksummedTestContent chunk1,
      @Nullable ChecksummedTestContent chunk2,
      boolean enableOtelMetrics,
      GrpcStorageReadConsumer consumer)
      throws Exception {
    com.google.storage.v2.Object meta =
        com.google.storage.v2.Object.newBuilder()
            .setBucket(BucketName.format("_", "b"))
            .setName("ok")
            .setGeneration(1L)
            .setSize(payload.length)
            .build();

    StorageImplBase fakeService =
        new StorageImplBase() {
          @Override
          public void readObject(
              ReadObjectRequest request, StreamObserver<ReadObjectResponse> responseObserver) {
            if ("fail".equals(request.getObject())) {
              responseObserver.onNext(
                  ReadObjectResponse.newBuilder()
                      .setMetadata(
                          meta.toBuilder().setName("fail").setSize(payload.length + 4096L).build())
                      .setChecksummedData(chunk1.asChecksummedData())
                      .build());
              responseObserver.onError(Status.PERMISSION_DENIED.asRuntimeException());
              return;
            }
            responseObserver.onNext(
                ReadObjectResponse.newBuilder()
                    .setMetadata(meta)
                    .setChecksummedData(chunk1.asChecksummedData())
                    .build());
            if (chunk2 != null) {
              responseObserver.onNext(
                  ReadObjectResponse.newBuilder()
                      .setChecksummedData(chunk2.asChecksummedData())
                      .build());
            }
            responseObserver.onCompleted();
          }

          @Override
          public StreamObserver<BidiReadObjectRequest> bidiReadObject(
              StreamObserver<BidiReadObjectResponse> responseObserver) {
            return new StreamObserver<BidiReadObjectRequest>() {
              @Override
              public void onNext(BidiReadObjectRequest req) {
                if (req.getReadRangesList().isEmpty()) {
                  responseObserver.onNext(
                      BidiReadObjectResponse.newBuilder().setMetadata(meta).build());
                } else {
                  ReadRange rr = req.getReadRangesList().get(0);
                  responseObserver.onNext(
                      BidiReadObjectResponse.newBuilder()
                          .addObjectDataRanges(
                              ObjectRangeData.newBuilder()
                                  .setReadRange(
                                      ReadRange.newBuilder()
                                          .setReadId(rr.getReadId())
                                          .setReadOffset(0)
                                          .setReadLength(payload.length)
                                          .build())
                                  .setRangeEnd(true)
                                  .setChecksummedData(chunk1.asChecksummedData())
                                  .build())
                          .build());
                }
              }

              @Override
              public void onError(Throwable t) {
                responseObserver.onError(t);
              }

              @Override
              public void onCompleted() {
                responseObserver.onCompleted();
              }
            };
          }
        };

    try (FakeServer fakeServer = FakeServer.of(fakeService);
        Storage storage =
            fakeServer.getGrpcStorageOptions().toBuilder()
                .setRetrySettings(RetrySettings.newBuilder().setMaxAttempts(1).build())
                .setMeterProvider(provider)
                .setEnableOtelMetrics(enableOtelMetrics)
                .build()
                .getService()) {
      consumer.accept(storage);
    }
  }

  private void assertResponseBodySize(long expectedBytes, String expectedErrorType) {
    Collection<MetricData> collected = reader.collectAllMetrics();
    HistogramPointData point =
        getSingleHistogramPoint(
            collected, StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_RESPONSE_BODY_SIZE);
    assertThat(point.getCount()).isEqualTo(1L);
    assertThat(point.getSum()).isEqualTo((double) expectedBytes);
    assertThat(point.getAttributes().get(StorageClientMetrics.KEY_GCP_STORAGE_OPERATION))
        .isEqualTo("ReadObject");
    assertThat(point.getAttributes().get(StorageClientMetrics.KEY_GCP_CLIENT_METHOD))
        .isEqualTo("ReadObject");
    assertThat(point.getAttributes().get(StorageClientMetrics.KEY_ERROR_TYPE)).isNull();

    LongPointData opPoint =
        getSinglePoint(collected, StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_OPERATIONS);
    assertThat(opPoint.getValue()).isEqualTo(1L);
    assertThat(opPoint.getAttributes().get(StorageClientMetrics.KEY_GCP_STORAGE_OPERATION))
        .isEqualTo("ReadObject");
    assertThat(opPoint.getAttributes().get(StorageClientMetrics.KEY_ERROR_TYPE))
        .isEqualTo(expectedErrorType);
  }

  @Test
  public void resolveNetworkPath_grpcWithoutDetectedPath_recordsUnknown() {
    Attributes grpcBase = Attributes.of(StorageClientMetrics.KEY_RPC_SYSTEM_NAME, "grpc");
    StorageMetricsContext context = StorageMetricsContext.create("GetObject", grpcBase);
    context.recordAttemptFailure(metrics, Status.UNAVAILABLE.asRuntimeException());

    Collection<MetricData> collected = reader.collectAllMetrics();
    LongPointData attemptPoint =
        getSinglePoint(collected, StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_ATTEMPTS);
    assertThat(attemptPoint.getAttributes().get(StorageClientMetrics.KEY_NETWORK_PATH))
        .isEqualTo(StorageClientMetrics.NETWORK_PATH_UNKNOWN);
    LongPointData errorPoint =
        getSinglePoint(collected, StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_ERRORS);
    assertThat(errorPoint.getAttributes().get(StorageClientMetrics.KEY_NETWORK_PATH))
        .isEqualTo(StorageClientMetrics.NETWORK_PATH_UNKNOWN);
  }

  @Test
  public void resolveNetworkPath_httpWithoutDetectedPath_recordsCloudpath() {
    Attributes httpBase = Attributes.of(StorageClientMetrics.KEY_RPC_SYSTEM_NAME, "http");
    StorageMetricsContext context = StorageMetricsContext.create("GetObject", httpBase);
    context.recordAttemptSuccess(metrics);

    Collection<MetricData> collected = reader.collectAllMetrics();
    LongPointData attemptPoint =
        getSinglePoint(collected, StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_ATTEMPTS);
    assertThat(attemptPoint.getAttributes().get(StorageClientMetrics.KEY_NETWORK_PATH))
        .isEqualTo(StorageClientMetrics.NETWORK_PATH_CLOUDPATH);
  }

  @Test
  public void resolveNetworkPath_detectedDirectPath_takesPrecedence() {
    Attributes grpcBase = Attributes.of(StorageClientMetrics.KEY_RPC_SYSTEM_NAME, "grpc");
    StorageMetricsContext context = StorageMetricsContext.create("GetObject", grpcBase);
    context.setNetworkPath(StorageClientMetrics.NETWORK_PATH_DIRECTPATH);
    context.recordAttemptSuccess(metrics);

    Collection<MetricData> collected = reader.collectAllMetrics();
    LongPointData attemptPoint =
        getSinglePoint(collected, StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_ATTEMPTS);
    assertThat(attemptPoint.getAttributes().get(StorageClientMetrics.KEY_NETWORK_PATH))
        .isEqualTo(StorageClientMetrics.NETWORK_PATH_DIRECTPATH);
  }

  private StorageClientMetrics httpMetrics(boolean debug, ApiClock clock) {
    return StorageOptions.http()
        .setProjectId("test-project")
        .setCredentials(NoCredentials.getInstance())
        .setClock(clock)
        .setEnableOtelMetrics(true)
        .setEnableOtelDebugMetrics(debug)
        .setMeterProvider(provider)
        .build()
        .getStorageClientMetrics();
  }

  static ApiClock fakeClock(AtomicLong nanos) {
    return new ApiClock() {
      @Override
      public long nanoTime() {
        return nanos.get();
      }

      @Override
      public long millisTime() {
        return nanos.get() / 1_000_000L;
      }
    };
  }

  private static @Nullable MetricData findMetric(
      Collection<MetricData> metrics, String metricName) {
    return metrics.stream().filter(m -> m.getName().equals(metricName)).findFirst().orElse(null);
  }

  private static LongPointData getSinglePoint(Collection<MetricData> metrics, String metricName) {
    MetricData metric = findMetric(metrics, metricName);
    assertThat(metric).isNotNull();
    assertThat(metric.getLongSumData().getPoints()).hasSize(1);
    return metric.getLongSumData().getPoints().iterator().next();
  }

  private static HistogramPointData getSingleHistogramPoint(
      Collection<MetricData> collected, String metricName) {
    MetricData metric = findMetric(collected, metricName);
    assertThat(metric).isNotNull();
    assertThat(metric.getHistogramData().getPoints()).hasSize(1);
    return metric.getHistogramData().getPoints().iterator().next();
  }

  private static BaseStorageWriteChannel<BlobInfo> createTestWriteChannel(
      StorageMetricsContext context,
      StorageClientMetrics clientMetrics,
      boolean failOnClose,
      int failAfterConsumeBytes) {
    BlobInfo resultBlob = BlobInfo.newBuilder("b", "n").build();
    BufferedWritableByteChannel bufferedChannel =
        new BufferedWritableByteChannel() {
          private boolean open = true;

          @Override
          public void flush() {}

          @Override
          public int write(ByteBuffer src) throws IOException {
            if (failAfterConsumeBytes >= 0) {
              int advance = Math.min(failAfterConsumeBytes, src.remaining());
              src.position(src.position() + advance);
              throw new IOException("simulated mid-write failure");
            }
            int remaining = src.remaining();
            src.position(src.limit());
            return remaining;
          }

          @Override
          public boolean isOpen() {
            return open;
          }

          @Override
          public void close() throws IOException {
            open = false;
            if (failOnClose) {
              throw new IOException("simulated close failure");
            }
          }
        };
    BufferedWritableByteChannelSession<BlobInfo> session =
        new BufferedWritableByteChannelSession<BlobInfo>() {
          @Override
          public ApiFuture<BufferedWritableByteChannel> openAsync() {
            return ApiFutures.immediateFuture(bufferedChannel);
          }

          @Override
          public BufferedWritableByteChannel open() {
            return bufferedChannel;
          }

          @Override
          public ApiFuture<BlobInfo> getResult() {
            return ApiFutures.immediateFuture(resultBlob);
          }
        };
    return new BaseStorageWriteChannel<BlobInfo>(Decoder.identity(), context, clientMetrics) {
      @Override
      public RestorableState<WriteChannel> capture() {
        return null;
      }

      @Override
      protected LazyWriteChannel<BlobInfo> newLazyWriteChannel() {
        return new LazyWriteChannel<>(() -> session);
      }
    };
  }

  private static final class FakeStorageReadChannel extends BaseStorageReadChannel<String> {
    private final byte[] data;
    @Nullable private final StorageException errorAfterFirstRead;

    FakeStorageReadChannel(
        byte[] data,
        @Nullable StorageException errorAfterFirstRead,
        @Nullable StorageMetricsContext metricsContext,
        @Nullable StorageClientMetrics storageClientMetrics) {
      super(s -> BlobInfo.newBuilder("b", "o").build(), metricsContext, storageClientMetrics);
      this.data = data;
      this.errorAfterFirstRead = errorAfterFirstRead;
    }

    @Override
    protected LazyReadChannel<?, String> newLazyReadChannel() {
      return new LazyReadChannel<>(
          () ->
              new BufferedReadableByteChannelSession<String>() {
                @Override
                public ApiFuture<BufferedReadableByteChannel> openAsync() {
                  return ApiFutures.immediateFuture(
                      new BufferedReadableByteChannel() {
                        private int offset = 0;
                        private boolean open = true;
                        private int reads = 0;

                        @Override
                        public int read(ByteBuffer dst) throws IOException {
                          reads++;
                          if (reads > 1 && errorAfterFirstRead != null) {
                            throw errorAfterFirstRead;
                          }
                          if (offset >= data.length) {
                            return -1;
                          }
                          int toCopy = Math.min(dst.remaining(), data.length - offset);
                          dst.put(data, offset, toCopy);
                          offset += toCopy;
                          return toCopy;
                        }

                        @Override
                        public boolean isOpen() {
                          return open;
                        }

                        @Override
                        public void close() {
                          open = false;
                        }
                      });
                }

                @Override
                public ApiFuture<String> getResult() {
                  return ApiFutures.immediateFuture("ok");
                }
              });
    }

    @Override
    public RestorableState<ReadChannel> capture() {
      throw new UnsupportedOperationException();
    }
  }
}

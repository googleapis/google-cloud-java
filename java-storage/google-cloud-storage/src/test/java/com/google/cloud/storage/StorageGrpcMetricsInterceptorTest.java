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

import com.google.api.core.ApiClock;
import com.google.api.core.CurrentMillisClock;
import com.google.api.core.NanoClock;
import com.google.api.gax.grpc.GrpcInterceptorProvider;
import com.google.api.gax.grpc.InstantiatingGrpcChannelProvider;
import com.google.api.gax.paging.Page;
import com.google.cloud.NoCredentials;
import com.google.common.collect.ImmutableList;
import com.google.protobuf.ByteString;
import com.google.storage.v2.ChecksummedData;
import com.google.storage.v2.ContentRange;
import com.google.storage.v2.GetObjectRequest;
import com.google.storage.v2.ListBucketsRequest;
import com.google.storage.v2.ListBucketsResponse;
import com.google.storage.v2.Object;
import com.google.storage.v2.ReadObjectRequest;
import com.google.storage.v2.ReadObjectResponse;
import com.google.storage.v2.StorageGrpc.StorageImplBase;
import com.google.storage.v2.WriteObjectRequest;
import com.google.storage.v2.WriteObjectResponse;
import io.grpc.Attributes;
import io.grpc.CallOptions;
import io.grpc.Channel;
import io.grpc.ClientCall;
import io.grpc.ClientInterceptor;
import io.grpc.Grpc;
import io.grpc.Metadata;
import io.grpc.MethodDescriptor;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import io.opentelemetry.api.metrics.DoubleHistogram;
import io.opentelemetry.api.metrics.DoubleHistogramBuilder;
import io.opentelemetry.api.metrics.LongHistogramBuilder;
import io.opentelemetry.api.metrics.Meter;
import io.opentelemetry.api.metrics.MeterBuilder;
import io.opentelemetry.api.metrics.MeterProvider;
import io.opentelemetry.context.Context;
import io.opentelemetry.context.ContextKey;
import io.opentelemetry.context.Scope;
import io.opentelemetry.sdk.metrics.SdkMeterProvider;
import io.opentelemetry.sdk.metrics.data.HistogramPointData;
import io.opentelemetry.sdk.metrics.data.LongPointData;
import io.opentelemetry.sdk.metrics.data.MetricData;
import io.opentelemetry.sdk.testing.exporter.InMemoryMetricReader;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;
import org.jspecify.annotations.Nullable;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

public final class StorageGrpcMetricsInterceptorTest {

  private static final MethodDescriptor<Void, Void> READ_OBJECT_METHOD =
      MethodDescriptor.<Void, Void>newBuilder()
          .setType(MethodDescriptor.MethodType.SERVER_STREAMING)
          .setFullMethodName("google.storage.v2.Storage/ReadObject")
          .setRequestMarshaller(new NoopMarshaller())
          .setResponseMarshaller(new NoopMarshaller())
          .build();

  private InMemoryMetricReader reader;
  private SdkMeterProvider meterProvider;
  private FakeClock clock;
  private StorageClientMetrics metrics;
  private StorageGrpcMetricsInterceptor interceptor;

  @Before
  public void setUp() {
    reader = InMemoryMetricReader.create();
    meterProvider = SdkMeterProvider.builder().registerMetricReader(reader).build();
    clock = new FakeClock();
    metrics =
        StorageOptions.grpc()
            .setProjectId("test-project")
            .setCredentials(NoCredentials.getInstance())
            .setEnableGrpcClientMetrics(false)
            .setEnableOtelMetrics(true)
            .setMeterProvider(meterProvider)
            .build()
            .getStorageClientMetrics();
    interceptor = new StorageGrpcMetricsInterceptor(metrics, clock);
  }

  @After
  public void tearDown() {
    if (meterProvider != null) {
      meterProvider.close();
    }
  }

  @Test
  public void isDirectPathIp_ipv4() throws Exception {
    assertThat(StorageGrpcMetricsInterceptor.isDirectPathIp(InetAddress.getByName("34.126.0.1")))
        .isTrue();
    assertThat(StorageGrpcMetricsInterceptor.isDirectPathIp(InetAddress.getByName("34.126.63.254")))
        .isTrue();
    assertThat(StorageGrpcMetricsInterceptor.isDirectPathIp(InetAddress.getByName("34.126.64.1")))
        .isFalse();
    assertThat(StorageGrpcMetricsInterceptor.isDirectPathIp(InetAddress.getByName("35.190.1.1")))
        .isFalse();
    assertThat(StorageGrpcMetricsInterceptor.isDirectPathIp(InetAddress.getByName("142.250.1.1")))
        .isFalse();
  }

  @Test
  public void isDirectPathIp_ipv6() throws Exception {
    assertThat(
            StorageGrpcMetricsInterceptor.isDirectPathIp(
                InetAddress.getByName("2001:4860:8040:0000:0000:0000:0000:0001")))
        .isTrue();
    assertThat(
            StorageGrpcMetricsInterceptor.isDirectPathIp(
                InetAddress.getByName("2001:4860:8040:ffff:ffff:ffff:ffff:ffff")))
        .isTrue();
    assertThat(
            StorageGrpcMetricsInterceptor.isDirectPathIp(
                InetAddress.getByName("2001:4860:8041::1")))
        .isTrue();
    assertThat(
            StorageGrpcMetricsInterceptor.isDirectPathIp(
                InetAddress.getByName("2001:4860:8044::1")))
        .isTrue();
    assertThat(
            StorageGrpcMetricsInterceptor.isDirectPathIp(
                InetAddress.getByName("2001:4860:807f::1")))
        .isTrue();
    assertThat(
            StorageGrpcMetricsInterceptor.isDirectPathIp(
                InetAddress.getByName("2001:4860:8080:0000:0000:0000:0000:0001")))
        .isFalse();
    assertThat(
            StorageGrpcMetricsInterceptor.isDirectPathIp(
                InetAddress.getByName("2607:f8b0:4005:805::200e")))
        .isFalse();
  }

  @Test
  public void detectNetworkPath_directPathAddress() throws Exception {
    Attributes directPathAttrs =
        Attributes.newBuilder()
            .set(
                Grpc.TRANSPORT_ATTR_REMOTE_ADDR,
                new InetSocketAddress(InetAddress.getByName("34.126.1.2"), 443))
            .build();
    assertThat(StorageGrpcMetricsInterceptor.detectNetworkPath(directPathAttrs))
        .isEqualTo(StorageClientMetrics.NETWORK_PATH_DIRECTPATH);
  }

  @Test
  public void detectNetworkPath_cloudPathAddress() throws Exception {
    Attributes cloudPathAttrs =
        Attributes.newBuilder()
            .set(
                Grpc.TRANSPORT_ATTR_REMOTE_ADDR,
                new InetSocketAddress(InetAddress.getByName("142.250.1.1"), 443))
            .build();
    assertThat(StorageGrpcMetricsInterceptor.detectNetworkPath(cloudPathAttrs))
        .isEqualTo(StorageClientMetrics.NETWORK_PATH_CLOUDPATH);
  }

  @Test
  public void detectNetworkPath_emptyAttributesReturnsUnknown() {
    assertThat(StorageGrpcMetricsInterceptor.detectNetworkPath(Attributes.EMPTY))
        .isEqualTo(StorageClientMetrics.NETWORK_PATH_UNKNOWN);
  }

  @Test
  public void interceptCall_callSucceeds_recordsDurationAndAttributes() throws Exception {
    Attributes callAttrs =
        Attributes.newBuilder()
            .set(
                Grpc.TRANSPORT_ATTR_REMOTE_ADDR,
                new InetSocketAddress(InetAddress.getByName("142.250.1.1"), 443))
            .build();
    TestClientCall<Void, Void> testCall = new TestClientCall<>(callAttrs);
    TestChannel testChannel = new TestChannel(testCall);

    ClientCall<Void, Void> call =
        interceptor.interceptCall(READ_OBJECT_METHOD, CallOptions.DEFAULT, testChannel);
    call.start(new TestListener<>(), new Metadata());

    clock.advanceNanos(500_000_000L);
    testCall.close(Status.OK, new Metadata());

    MetricData rpcDurationData = findMetric(StorageClientMetrics.METRIC_RPC_CLIENT_CALL_DURATION);

    assertThat(rpcDurationData).isNotNull();
    assertThat(rpcDurationData.getHistogramData().getPoints()).hasSize(1);
    HistogramPointData point = rpcDurationData.getHistogramData().getPoints().iterator().next();
    assertThat(point.getCount()).isEqualTo(1L);
    assertThat(point.getSum()).isWithin(1e-6).of(0.5);
    assertThat(point.getAttributes().get(StorageClientMetrics.KEY_RPC_SYSTEM_NAME))
        .isEqualTo("grpc");
    assertThat(point.getAttributes().get(StorageClientMetrics.KEY_RPC_METHOD))
        .isEqualTo("google.storage.v2.Storage/ReadObject");
    assertThat(point.getAttributes().get(StorageClientMetrics.KEY_RPC_RESPONSE_STATUS_CODE))
        .isEqualTo("OK");
    assertThat(point.getAttributes().get(StorageClientMetrics.KEY_NETWORK_PATH))
        .isEqualTo(StorageClientMetrics.NETWORK_PATH_CLOUDPATH);
    assertThat(point.getAttributes().get(StorageClientMetrics.KEY_SERVER_ADDRESS))
        .isEqualTo("storage.googleapis.com");
    assertThat(point.getAttributes().get(StorageClientMetrics.KEY_ERROR_TYPE)).isEqualTo("OK");
  }

  @Test
  public void interceptCall_callFails_recordsErrorType() {
    TestClientCall<Void, Void> testCall = new TestClientCall<>(Attributes.EMPTY);
    TestChannel testChannel = new TestChannel(testCall);

    ClientCall<Void, Void> call =
        interceptor.interceptCall(READ_OBJECT_METHOD, CallOptions.DEFAULT, testChannel);
    call.start(new TestListener<>(), new Metadata());

    clock.advanceNanos(100_000_000L);
    testCall.close(Status.NOT_FOUND, new Metadata());

    MetricData rpcDurationData = findMetric(StorageClientMetrics.METRIC_RPC_CLIENT_CALL_DURATION);

    assertThat(rpcDurationData).isNotNull();
    assertThat(rpcDurationData.getHistogramData().getPoints()).hasSize(1);
    HistogramPointData point = rpcDurationData.getHistogramData().getPoints().iterator().next();
    assertThat(point.getSum()).isWithin(1e-6).of(0.1);
    assertThat(point.getAttributes().get(StorageClientMetrics.KEY_RPC_RESPONSE_STATUS_CODE))
        .isEqualTo("NOT_FOUND");
    assertThat(point.getAttributes().get(StorageClientMetrics.KEY_ERROR_TYPE))
        .isEqualTo("NOT_FOUND");
    assertThat(point.getAttributes().get(StorageClientMetrics.KEY_NETWORK_PATH))
        .isEqualTo(StorageClientMetrics.NETWORK_PATH_UNKNOWN);
    assertThat(point.getAttributes().get(StorageClientMetrics.KEY_SERVER_ADDRESS))
        .isEqualTo("storage.googleapis.com");
  }

  @Test
  public void interceptCall_clockSkew_clampsDurationToZero() {
    TestClientCall<Void, Void> testCall = new TestClientCall<>(Attributes.EMPTY);
    TestChannel testChannel = new TestChannel(testCall);

    ClientCall<Void, Void> call =
        interceptor.interceptCall(READ_OBJECT_METHOD, CallOptions.DEFAULT, testChannel);
    call.start(new TestListener<>(), new Metadata());

    clock.advanceNanos(-250_000_000L);
    testCall.close(Status.OK, new Metadata());

    MetricData rpcDurationData = findMetric(StorageClientMetrics.METRIC_RPC_CLIENT_CALL_DURATION);
    assertThat(rpcDurationData).isNotNull();
    assertThat(rpcDurationData.getHistogramData().getPoints()).hasSize(1);
    HistogramPointData point = rpcDurationData.getHistogramData().getPoints().iterator().next();
    assertThat(point.getSum()).isEqualTo(0.0);
  }

  @Test
  public void monotonicClock_currentMillisClock_fallsBackToNanoClock() {
    assertThat(StorageClientMetrics.monotonicClock(CurrentMillisClock.getDefaultClock()))
        .isSameInstanceAs(NanoClock.getDefaultClock());
  }

  @Test
  public void monotonicClock_nonMillisClock_returnsSameInstance() {
    assertThat(StorageClientMetrics.monotonicClock(clock)).isSameInstanceAs(clock);
  }

  @Test
  public void constructor_currentMillisClock_fallsBackToMonotonicNanoClock() {
    StorageGrpcMetricsInterceptor millisClockInterceptor =
        new StorageGrpcMetricsInterceptor(metrics, CurrentMillisClock.getDefaultClock());
    assertThat(millisClockInterceptor.getClock()).isSameInstanceAs(NanoClock.getDefaultClock());
  }

  @Test
  public void interceptCall_withStorageMetricsContext_feedsDetectedNetworkPathToAttempts()
      throws Exception {
    StorageMetricsContext metricsContext = metrics.createContext("ReadObject");
    CallOptions callOptions = metricsContext.attach(CallOptions.DEFAULT);

    Attributes directPathAttrs =
        Attributes.newBuilder()
            .set(
                Grpc.TRANSPORT_ATTR_REMOTE_ADDR,
                new InetSocketAddress(InetAddress.getByName("34.126.1.2"), 443))
            .build();
    TestClientCall<Void, Void> testCall = new TestClientCall<>(directPathAttrs);
    TestChannel testChannel = new TestChannel(testCall);

    ClientCall<Void, Void> call =
        interceptor.interceptCall(READ_OBJECT_METHOD, callOptions, testChannel);
    call.start(new TestListener<>(), new Metadata());
    testCall.close(Status.OK, new Metadata());

    metricsContext.recordAttemptSuccess(metrics);

    MetricData rpcDurationData = findMetric(StorageClientMetrics.METRIC_RPC_CLIENT_CALL_DURATION);
    assertThat(rpcDurationData).isNotNull();
    assertThat(rpcDurationData.getHistogramData().getPoints()).hasSize(1);
    HistogramPointData durationPoint =
        rpcDurationData.getHistogramData().getPoints().iterator().next();
    assertThat(durationPoint.getAttributes().get(StorageClientMetrics.KEY_NETWORK_PATH))
        .isEqualTo(StorageClientMetrics.NETWORK_PATH_DIRECTPATH);

    MetricData attemptsData = findMetric(StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_ATTEMPTS);
    assertThat(attemptsData).isNotNull();
    assertThat(attemptsData.getLongSumData().getPoints()).hasSize(1);
    assertThat(
            attemptsData
                .getLongSumData()
                .getPoints()
                .iterator()
                .next()
                .getAttributes()
                .get(StorageClientMetrics.KEY_NETWORK_PATH))
        .isEqualTo(StorageClientMetrics.NETWORK_PATH_DIRECTPATH);
  }

  @Test
  public void interceptCall_streamingReadOnHeaders_setsNetworkPathBeforeOnClose() throws Exception {
    StorageMetricsContext metricsContext = metrics.createContext("ReadObject");
    CallOptions callOptions = metricsContext.attach(CallOptions.DEFAULT);

    Attributes directPathAttrs =
        Attributes.newBuilder()
            .set(
                Grpc.TRANSPORT_ATTR_REMOTE_ADDR,
                new InetSocketAddress(InetAddress.getByName("34.126.0.1"), 443))
            .build();
    TestClientCall<Void, Void> testCall = new TestClientCall<>(directPathAttrs);
    TestChannel testChannel = new TestChannel(testCall);

    ClientCall<Void, Void> call =
        interceptor.interceptCall(READ_OBJECT_METHOD, callOptions, testChannel);
    TestListener<Void> listener = new TestListener<>();
    call.start(listener, new Metadata());

    // Simulate streaming ReadObject where headers arrive and the attempt completes before onClose.
    testCall.receiveHeaders(new Metadata());
    assertThat(listener.headersReceived).isTrue();
    metricsContext.recordAttemptSuccess(metrics);

    MetricData attemptsData = findMetric(StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_ATTEMPTS);
    assertThat(attemptsData).isNotNull();
    assertThat(attemptsData.getLongSumData().getPoints()).hasSize(1);
    assertThat(
            attemptsData
                .getLongSumData()
                .getPoints()
                .iterator()
                .next()
                .getAttributes()
                .get(StorageClientMetrics.KEY_NETWORK_PATH))
        .isEqualTo(StorageClientMetrics.NETWORK_PATH_DIRECTPATH);
  }

  @Test
  public void interceptCall_withoutStorageMetricsContext_asyncOnCloseUsesCallerContext()
      throws Exception {
    ContextKey<String> testKey = ContextKey.named("caller-trace-key");
    Context callerContext = Context.root().with(testKey, "caller-trace-value");
    Context callbackThreadContext = Context.root().with(testKey, "callback-thread-value");

    AtomicReference<Context> recordedContext = new AtomicReference<>();
    DoubleHistogram mockHistogram = Mockito.mock(DoubleHistogram.class);
    Mockito.doAnswer(
            invocation -> {
              recordedContext.set(invocation.getArgument(2));
              return null;
            })
        .when(mockHistogram)
        .record(Mockito.anyDouble(), Mockito.any(), Mockito.any(Context.class));

    DoubleHistogramBuilder mockHistBuilder =
        Mockito.mock(DoubleHistogramBuilder.class, Mockito.RETURNS_SELF);
    Mockito.when(mockHistBuilder.build()).thenReturn(mockHistogram);
    Mockito.when(mockHistBuilder.ofLongs())
        .thenReturn(Mockito.mock(LongHistogramBuilder.class, Mockito.RETURNS_DEEP_STUBS));

    Meter mockMeter = Mockito.mock(Meter.class, Mockito.RETURNS_DEEP_STUBS);
    Mockito.when(mockMeter.histogramBuilder(Mockito.anyString())).thenReturn(mockHistBuilder);

    MeterBuilder mockMeterBuilder = Mockito.mock(MeterBuilder.class, Mockito.RETURNS_SELF);
    Mockito.when(mockMeterBuilder.build()).thenReturn(mockMeter);

    MeterProvider mockMeterProvider = Mockito.mock(MeterProvider.class);
    Mockito.when(mockMeterProvider.meterBuilder(Mockito.anyString())).thenReturn(mockMeterBuilder);

    StorageClientMetrics mockClientMetrics =
        StorageOptions.grpc()
            .setProjectId("test-project")
            .setCredentials(NoCredentials.getInstance())
            .setEnableGrpcClientMetrics(false)
            .setEnableOtelMetrics(true)
            .setMeterProvider(mockMeterProvider)
            .build()
            .getStorageClientMetrics();
    StorageGrpcMetricsInterceptor mockInterceptor =
        new StorageGrpcMetricsInterceptor(mockClientMetrics, clock);

    TestClientCall<Void, Void> testCall = new TestClientCall<>(Attributes.EMPTY);
    TestChannel testChannel = new TestChannel(testCall);

    final ClientCall<Void, Void> call;
    try (Scope ignored = callerContext.makeCurrent()) {
      call = mockInterceptor.interceptCall(READ_OBJECT_METHOD, CallOptions.DEFAULT, testChannel);
    }
    call.start(new TestListener<>(), new Metadata());

    CountDownLatch latch = new CountDownLatch(1);
    Thread asyncCallbackThread =
        new Thread(
            () -> {
              try (Scope ignored = callbackThreadContext.makeCurrent()) {
                testCall.close(Status.OK, new Metadata());
              } finally {
                latch.countDown();
              }
            });
    asyncCallbackThread.start();
    assertThat(latch.await(5, TimeUnit.SECONDS)).isTrue();

    assertThat(recordedContext.get()).isSameInstanceAs(callerContext);
    assertThat(recordedContext.get().get(testKey)).isEqualTo("caller-trace-value");
  }

  @Test
  public void grpcStorageOptions_defaultInterceptorProvider_wiresStorageGrpcMetricsInterceptor()
      throws Exception {
    GrpcStorageOptions defaultOptions =
        StorageOptions.grpc()
            .setProjectId("test-project")
            .setCredentials(NoCredentials.getInstance())
            .setEnableGrpcClientMetrics(false)
            .setEnableOtelMetrics(true)
            .setMeterProvider(meterProvider)
            .build();
    InstantiatingGrpcChannelProvider defaultChannelProvider =
        (InstantiatingGrpcChannelProvider)
            defaultOptions.getStorageSettings().getTransportChannelProvider();
    GrpcInterceptorProvider defaultInterceptorProvider =
        extractInterceptorProvider(defaultChannelProvider);
    assertThat(defaultInterceptorProvider).isNotNull();
    assertThat(defaultInterceptorProvider.getInterceptors()).hasSize(1);
    ClientInterceptor wired = defaultInterceptorProvider.getInterceptors().get(0);
    assertThat(wired).isInstanceOf(StorageGrpcMetricsInterceptor.class);
    assertThat(((StorageGrpcMetricsInterceptor) wired).getClock())
        .isSameInstanceAs(NanoClock.getDefaultClock());
  }

  @Test
  public void grpcStorageOptions_customInterceptorProvider_appendsStorageGrpcMetricsInterceptor()
      throws Exception {
    ClientInterceptor customInterceptor = StorageGrpcMetricsInterceptorTest::passthroughCall;
    GrpcStorageOptions customOptions =
        StorageOptions.grpc()
            .setProjectId("test-project")
            .setCredentials(NoCredentials.getInstance())
            .setEnableGrpcClientMetrics(false)
            .setEnableOtelMetrics(true)
            .setMeterProvider(meterProvider)
            .setGrpcInterceptorProvider(() -> ImmutableList.of(customInterceptor))
            .build();
    InstantiatingGrpcChannelProvider customChannelProvider =
        (InstantiatingGrpcChannelProvider)
            customOptions.getStorageSettings().getTransportChannelProvider();
    GrpcInterceptorProvider combinedProvider = extractInterceptorProvider(customChannelProvider);
    assertThat(combinedProvider).isNotNull();
    assertThat(combinedProvider.getInterceptors()).hasSize(2);
    assertThat(combinedProvider.getInterceptors().get(0)).isSameInstanceAs(customInterceptor);
    assertThat(combinedProvider.getInterceptors().get(1))
        .isInstanceOf(StorageGrpcMetricsInterceptor.class);
  }

  @Test
  public void grpcStorageOptions_emptyCustomInterceptorProvider_wiresStorageGrpcMetricsInterceptor()
      throws Exception {
    GrpcStorageOptions emptyCustomOptions =
        StorageOptions.grpc()
            .setProjectId("test-project")
            .setCredentials(NoCredentials.getInstance())
            .setEnableGrpcClientMetrics(false)
            .setEnableOtelMetrics(true)
            .setMeterProvider(meterProvider)
            .setGrpcInterceptorProvider(Collections::emptyList)
            .build();
    InstantiatingGrpcChannelProvider emptyCustomChannelProvider =
        (InstantiatingGrpcChannelProvider)
            emptyCustomOptions.getStorageSettings().getTransportChannelProvider();
    GrpcInterceptorProvider emptyCombinedProvider =
        extractInterceptorProvider(emptyCustomChannelProvider);
    assertThat(emptyCombinedProvider).isNotNull();
    assertThat(emptyCombinedProvider.getInterceptors()).hasSize(1);
    assertThat(emptyCombinedProvider.getInterceptors().get(0))
        .isInstanceOf(StorageGrpcMetricsInterceptor.class);
  }

  @Test
  public void grpcStorageOptions_disabledWithCustomProvider_preservesUserProviderOnly()
      throws Exception {
    ClientInterceptor customInterceptor = StorageGrpcMetricsInterceptorTest::passthroughCall;
    GrpcInterceptorProvider userProvider = () -> ImmutableList.of(customInterceptor);
    GrpcStorageOptions disabledCustomOptions =
        StorageOptions.grpc()
            .setProjectId("test-project")
            .setCredentials(NoCredentials.getInstance())
            .setEnableGrpcClientMetrics(false)
            .setEnableOtelMetrics(false)
            .setGrpcInterceptorProvider(userProvider)
            .build();
    InstantiatingGrpcChannelProvider disabledCustomChannelProvider =
        (InstantiatingGrpcChannelProvider)
            disabledCustomOptions.getStorageSettings().getTransportChannelProvider();
    GrpcInterceptorProvider disabledCustomExtracted =
        extractInterceptorProvider(disabledCustomChannelProvider);
    assertThat(disabledCustomExtracted).isSameInstanceAs(userProvider);
    assertThat(disabledCustomExtracted.getInterceptors()).containsExactly(customInterceptor);
  }

  @Test
  public void grpcStorageOptions_disabledWithDefaultProvider_leavesInterceptorProviderNull()
      throws Exception {
    GrpcStorageOptions disabledDefaultOptions =
        StorageOptions.grpc()
            .setProjectId("test-project")
            .setCredentials(NoCredentials.getInstance())
            .setEnableGrpcClientMetrics(false)
            .setEnableOtelMetrics(false)
            .build();
    InstantiatingGrpcChannelProvider disabledDefaultChannelProvider =
        (InstantiatingGrpcChannelProvider)
            disabledDefaultOptions.getStorageSettings().getTransportChannelProvider();
    assertThat(extractInterceptorProvider(disabledDefaultChannelProvider)).isNull();
  }

  @Test
  public void fakeServer_get_recordsRpcCallDurationAndAttemptLabels() throws Exception {
    try (FakeServer fakeServer = FakeServer.of(fakeService());
        Storage storage =
            fakeServer.getGrpcStorageOptions().toBuilder()
                .setEnableGrpcClientMetrics(false)
                .setEnableOtelMetrics(true)
                .setMeterProvider(meterProvider)
                .build()
                .getService()) {
      assertThat(storage.get(BlobId.of("my-bucket", "my-obj"))).isNotNull();
    }
    assertFakeServerMetrics("google.storage.v2.Storage/GetObject", "GetObject");
  }

  @Test
  public void fakeServer_readAllBytes_recordsRpcCallDurationAndAttemptLabels() throws Exception {
    try (FakeServer fakeServer = FakeServer.of(fakeService());
        Storage storage =
            fakeServer.getGrpcStorageOptions().toBuilder()
                .setEnableGrpcClientMetrics(false)
                .setEnableOtelMetrics(true)
                .setMeterProvider(meterProvider)
                .build()
                .getService()) {
      assertThat(storage.readAllBytes(BlobId.of("my-bucket", "my-obj")))
          .isEqualTo("hello".getBytes(StandardCharsets.UTF_8));
    }
    assertFakeServerMetrics("google.storage.v2.Storage/ReadObject", "ReadObject");
  }

  @Test
  public void fakeServer_create_writeObjectPropagatesMetricsContext() throws Exception {
    Map<String, StorageMetricsContext> seenContexts = new ConcurrentHashMap<>();
    ClientInterceptor contextCapturingInterceptor =
        new ClientInterceptor() {
          @Override
          public <ReqT, RespT> ClientCall<ReqT, RespT> interceptCall(
              MethodDescriptor<ReqT, RespT> method, CallOptions callOptions, Channel next) {
            StorageMetricsContext ctx = StorageMetricsContext.from(callOptions);
            if (ctx != null) {
              seenContexts.put(method.getFullMethodName(), ctx);
            }
            return next.newCall(method, callOptions);
          }
        };

    try (FakeServer fakeServer = FakeServer.of(fakeService());
        Storage storage =
            fakeServer.getGrpcStorageOptions().toBuilder()
                .setEnableGrpcClientMetrics(false)
                .setEnableOtelMetrics(true)
                .setMeterProvider(meterProvider)
                .setGrpcInterceptorProvider(() -> ImmutableList.of(contextCapturingInterceptor))
                .build()
                .getService()) {
      assertThat(
              storage.create(
                  BlobInfo.newBuilder("my-bucket", "my-obj").build(),
                  "hello".getBytes(StandardCharsets.UTF_8)))
          .isNotNull();
    }

    assertThat(seenContexts).containsKey("google.storage.v2.Storage/WriteObject");
    assertFakeServerMetrics("google.storage.v2.Storage/WriteObject", "WriteObject");
  }

  @Test
  public void interceptCall_withoutCallOptionsContext_fallsBackToCurrentOtelContext()
      throws Exception {
    StorageMetricsContext fallbackContext = metrics.createContext("ReadObject");

    Attributes directPathAttrs =
        Attributes.newBuilder()
            .set(
                Grpc.TRANSPORT_ATTR_REMOTE_ADDR,
                new InetSocketAddress(InetAddress.getByName("34.126.1.2"), 443))
            .build();
    TestClientCall<Void, Void> testCall = new TestClientCall<>(directPathAttrs);
    TestChannel testChannel = new TestChannel(testCall);

    ClientCall<Void, Void> call;
    try (Scope ignored = fallbackContext.getOtelContext().makeCurrent()) {
      call = interceptor.interceptCall(READ_OBJECT_METHOD, CallOptions.DEFAULT, testChannel);
    }
    call.start(new TestListener<>(), new Metadata());
    testCall.close(Status.OK, new Metadata());
    fallbackContext.recordAttemptSuccess();

    MetricData attemptsData = findMetric(StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_ATTEMPTS);
    assertThat(attemptsData).isNotNull();
    assertThat(attemptsData.getLongSumData().getPoints()).hasSize(1);
    LongPointData attemptPoint = attemptsData.getLongSumData().getPoints().iterator().next();
    assertThat(attemptPoint.getAttributes().get(StorageClientMetrics.KEY_NETWORK_PATH))
        .isEqualTo(StorageClientMetrics.NETWORK_PATH_DIRECTPATH);
  }

  @Test
  public void interceptCall_callOptionsContextTakesPrecedenceOverCurrentOtelContext()
      throws Exception {
    StorageMetricsContext otelThreadContext = metrics.createContext("ListBuckets");
    StorageMetricsContext callOptionsContext = metrics.createContext("GetObject");

    Attributes directPathAttrs =
        Attributes.newBuilder()
            .set(
                Grpc.TRANSPORT_ATTR_REMOTE_ADDR,
                new InetSocketAddress(InetAddress.getByName("34.126.1.2"), 443))
            .build();
    TestClientCall<Void, Void> testCall = new TestClientCall<>(directPathAttrs);
    TestChannel testChannel = new TestChannel(testCall);

    ClientCall<Void, Void> call;
    try (Scope ignored = otelThreadContext.getOtelContext().makeCurrent()) {
      call =
          interceptor.interceptCall(
              READ_OBJECT_METHOD, callOptionsContext.attach(CallOptions.DEFAULT), testChannel);
    }
    call.start(new TestListener<>(), new Metadata());
    testCall.close(Status.OK, new Metadata());

    callOptionsContext.recordAttemptSuccess();
    otelThreadContext.recordAttemptSuccess();

    MetricData attemptsData = findMetric(StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_ATTEMPTS);
    assertThat(attemptsData).isNotNull();
    assertThat(attemptsData.getLongSumData().getPoints()).hasSize(2);
    for (LongPointData point : attemptsData.getLongSumData().getPoints()) {
      String op = point.getAttributes().get(StorageClientMetrics.KEY_GCP_STORAGE_OPERATION);
      String path = point.getAttributes().get(StorageClientMetrics.KEY_NETWORK_PATH);
      if ("GetObject".equals(op)) {
        assertThat(path).isEqualTo(StorageClientMetrics.NETWORK_PATH_DIRECTPATH);
      } else {
        assertThat(op).isEqualTo("ListBuckets");
        assertThat(path).isEqualTo(StorageClientMetrics.NETWORK_PATH_UNKNOWN);
      }
    }
  }

  @Test
  public void fakeServer_listBucketsPagination_attributesDurationAndNetworkPathViaOtelContext()
      throws Exception {
    List<StorageMetricsContext> callOptionsContexts =
        Collections.synchronizedList(new ArrayList<>());
    ClientInterceptor callOptionsInspector =
        new ClientInterceptor() {
          @Override
          public <ReqT, RespT> ClientCall<ReqT, RespT> interceptCall(
              MethodDescriptor<ReqT, RespT> method, CallOptions callOptions, Channel next) {
            if (method.getFullMethodName().endsWith("/ListBuckets")) {
              callOptionsContexts.add(StorageMetricsContext.from(callOptions));
            }
            return next.newCall(method, callOptions);
          }
        };

    StorageImplBase pagedBucketsService =
        new StorageImplBase() {
          @Override
          public void listBuckets(
              ListBucketsRequest request, StreamObserver<ListBucketsResponse> responseObserver) {
            if (request.getPageToken().isEmpty()) {
              responseObserver.onNext(
                  ListBucketsResponse.newBuilder()
                      .addBuckets(
                          com.google.storage.v2.Bucket.newBuilder()
                              .setName("projects/_/buckets/b1")
                              .build())
                      .setNextPageToken("token-2")
                      .build());
            } else {
              responseObserver.onNext(
                  ListBucketsResponse.newBuilder()
                      .addBuckets(
                          com.google.storage.v2.Bucket.newBuilder()
                              .setName("projects/_/buckets/b2")
                              .build())
                      .build());
            }
            responseObserver.onCompleted();
          }
        };

    try (FakeServer fakeServer = FakeServer.of(pagedBucketsService);
        Storage storage =
            fakeServer.getGrpcStorageOptions().toBuilder()
                .setEnableGrpcClientMetrics(false)
                .setEnableOtelMetrics(true)
                .setMeterProvider(meterProvider)
                .setGrpcInterceptorProvider(() -> ImmutableList.of(callOptionsInspector))
                .build()
                .getService()) {
      Page<Bucket> page1 = storage.list();
      assertThat(page1.getValues().iterator().next().getName()).isEqualTo("b1");
      Page<Bucket> page2 = page1.getNextPage();
      assertThat(page2).isNotNull();
      assertThat(page2.getValues().iterator().next().getName()).isEqualTo("b2");
    }

    assertThat(callOptionsContexts).containsExactly(null, null);

    MetricData rpcDurationData = findMetric(StorageClientMetrics.METRIC_RPC_CLIENT_CALL_DURATION);
    assertThat(rpcDurationData).isNotNull();
    assertThat(rpcDurationData.getHistogramData().getPoints()).hasSize(1);
    HistogramPointData durationPoint =
        rpcDurationData.getHistogramData().getPoints().iterator().next();
    assertThat(durationPoint.getCount()).isEqualTo(2L);
    assertThat(durationPoint.getAttributes().get(StorageClientMetrics.KEY_RPC_METHOD))
        .isEqualTo("google.storage.v2.Storage/ListBuckets");
    assertThat(durationPoint.getAttributes().get(StorageClientMetrics.KEY_NETWORK_PATH))
        .isEqualTo(StorageClientMetrics.NETWORK_PATH_CLOUDPATH);

    MetricData attemptsData = findMetric(StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_ATTEMPTS);
    assertThat(attemptsData).isNotNull();
    assertThat(attemptsData.getLongSumData().getPoints()).hasSize(1);
    LongPointData attemptPoint = attemptsData.getLongSumData().getPoints().iterator().next();
    assertThat(attemptPoint.getValue()).isEqualTo(2L);
    assertThat(attemptPoint.getAttributes().get(StorageClientMetrics.KEY_GCP_STORAGE_OPERATION))
        .isEqualTo("ListBuckets");
    assertThat(attemptPoint.getAttributes().get(StorageClientMetrics.KEY_NETWORK_PATH))
        .isEqualTo(StorageClientMetrics.NETWORK_PATH_CLOUDPATH);

    MetricData operationsData =
        findMetric(StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_OPERATIONS);
    assertThat(operationsData).isNotNull();
    assertThat(operationsData.getLongSumData().getPoints()).hasSize(1);
    assertThat(operationsData.getLongSumData().getPoints().iterator().next().getValue())
        .isEqualTo(1L);
  }

  private void assertFakeServerMetrics(String rpcMethod, String opName) {
    MetricData rpcDurationData = findMetric(StorageClientMetrics.METRIC_RPC_CLIENT_CALL_DURATION);
    assertThat(rpcDurationData).isNotNull();
    assertThat(rpcDurationData.getHistogramData().getPoints()).hasSize(1);
    HistogramPointData point = rpcDurationData.getHistogramData().getPoints().iterator().next();
    assertThat(point.getCount()).isEqualTo(1L);
    assertThat(point.getAttributes().get(StorageClientMetrics.KEY_RPC_METHOD)).isEqualTo(rpcMethod);
    assertThat(point.getAttributes().get(StorageClientMetrics.KEY_RPC_SYSTEM_NAME))
        .isEqualTo("grpc");
    assertThat(point.getAttributes().get(StorageClientMetrics.KEY_RPC_RESPONSE_STATUS_CODE))
        .isEqualTo("OK");
    assertThat(point.getAttributes().get(StorageClientMetrics.KEY_NETWORK_PATH))
        .isEqualTo(StorageClientMetrics.NETWORK_PATH_CLOUDPATH);
    assertThat(point.getAttributes().get(StorageClientMetrics.KEY_SERVER_ADDRESS))
        .isEqualTo("127.0.0.1");
    assertThat(point.getAttributes().get(StorageClientMetrics.KEY_ERROR_TYPE)).isEqualTo("OK");

    MetricData attemptsData = findMetric(StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_ATTEMPTS);
    assertThat(attemptsData).isNotNull();
    assertThat(attemptsData.getLongSumData().getPoints()).hasSize(1);
    LongPointData attemptPoint = attemptsData.getLongSumData().getPoints().iterator().next();
    assertThat(attemptPoint.getValue()).isEqualTo(1L);
    assertThat(attemptPoint.getAttributes().get(StorageClientMetrics.KEY_GCP_STORAGE_OPERATION))
        .isEqualTo(opName);
    assertThat(attemptPoint.getAttributes().get(StorageClientMetrics.KEY_NETWORK_PATH))
        .isEqualTo(StorageClientMetrics.NETWORK_PATH_CLOUDPATH);
    assertThat(attemptPoint.getAttributes().get(StorageClientMetrics.KEY_RPC_RESPONSE_STATUS_CODE))
        .isEqualTo("OK");
    assertThat(attemptPoint.getAttributes().get(StorageClientMetrics.KEY_ERROR_TYPE))
        .isEqualTo("OK");

    MetricData operationsData =
        findMetric(StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_OPERATIONS);
    assertThat(operationsData).isNotNull();
    assertThat(operationsData.getLongSumData().getPoints()).hasSize(1);
    LongPointData operationPoint = operationsData.getLongSumData().getPoints().iterator().next();
    assertThat(operationPoint.getValue()).isEqualTo(1L);
    assertThat(operationPoint.getAttributes().get(StorageClientMetrics.KEY_GCP_STORAGE_OPERATION))
        .isEqualTo(opName);
    assertThat(operationPoint.getAttributes().get(StorageClientMetrics.KEY_GCP_CLIENT_METHOD))
        .isEqualTo(opName);
    assertThat(operationPoint.getAttributes().get(StorageClientMetrics.KEY_ERROR_TYPE))
        .isEqualTo("OK");
  }

  private static StorageImplBase fakeService() {
    Object objectProto =
        Object.newBuilder()
            .setBucket("projects/_/buckets/my-bucket")
            .setName("my-obj")
            .setSize(5L)
            .build();
    return new StorageImplBase() {
      @Override
      public void getObject(GetObjectRequest request, StreamObserver<Object> responseObserver) {
        responseObserver.onNext(objectProto);
        responseObserver.onCompleted();
      }

      @Override
      public void readObject(
          ReadObjectRequest request, StreamObserver<ReadObjectResponse> responseObserver) {
        responseObserver.onNext(
            ReadObjectResponse.newBuilder()
                .setChecksummedData(
                    ChecksummedData.newBuilder()
                        .setContent(ByteString.copyFromUtf8("hello"))
                        .build())
                .setContentRange(
                    ContentRange.newBuilder().setStart(0).setEnd(5).setCompleteLength(5).build())
                .setMetadata(objectProto)
                .build());
        responseObserver.onCompleted();
      }

      @Override
      public StreamObserver<WriteObjectRequest> writeObject(
          StreamObserver<WriteObjectResponse> responseObserver) {
        return new StreamObserver<WriteObjectRequest>() {
          @Override
          public void onNext(WriteObjectRequest value) {}

          @Override
          public void onError(Throwable t) {
            responseObserver.onError(t);
          }

          @Override
          public void onCompleted() {
            responseObserver.onNext(
                WriteObjectResponse.newBuilder().setResource(objectProto).build());
            responseObserver.onCompleted();
          }
        };
      }
    };
  }

  private @Nullable MetricData findMetric(String name) {
    return reader.collectAllMetrics().stream()
        .filter(m -> m.getName().equals(name))
        .findFirst()
        .orElse(null);
  }

  private static <ReqT, RespT> ClientCall<ReqT, RespT> passthroughCall(
      MethodDescriptor<ReqT, RespT> method, CallOptions callOptions, Channel next) {
    return next.newCall(method, callOptions);
  }

  private static GrpcInterceptorProvider extractInterceptorProvider(
      InstantiatingGrpcChannelProvider channelProvider) throws Exception {
    Field field = InstantiatingGrpcChannelProvider.class.getDeclaredField("interceptorProvider");
    field.setAccessible(true);
    return (GrpcInterceptorProvider) field.get(channelProvider);
  }

  private static final class TestClientCall<ReqT, RespT> extends ClientCall<ReqT, RespT> {
    private Listener<RespT> listener;
    private final Attributes attributes;

    TestClientCall(Attributes attributes) {
      this.attributes = attributes;
    }

    @Override
    public void start(Listener<RespT> responseListener, Metadata headers) {
      this.listener = responseListener;
    }

    @Override
    public void request(int numMessages) {}

    @Override
    public void cancel(String message, Throwable cause) {}

    @Override
    public void halfClose() {}

    @Override
    public void sendMessage(ReqT message) {}

    @Override
    public Attributes getAttributes() {
      return attributes;
    }

    void receiveHeaders(Metadata headers) {
      if (listener != null) {
        listener.onHeaders(headers);
      }
    }

    void close(Status status, Metadata trailers) {
      if (listener != null) {
        listener.onClose(status, trailers);
      }
    }
  }

  private static final class TestChannel extends Channel {
    private final TestClientCall<?, ?> call;

    TestChannel(TestClientCall<?, ?> call) {
      this.call = call;
    }

    @SuppressWarnings("unchecked")
    @Override
    public <RequestT, ResponseT> ClientCall<RequestT, ResponseT> newCall(
        MethodDescriptor<RequestT, ResponseT> methodDescriptor, CallOptions callOptions) {
      return (ClientCall<RequestT, ResponseT>) call;
    }

    @Override
    public String authority() {
      return "storage.googleapis.com";
    }
  }

  private static final class TestListener<RespT> extends ClientCall.Listener<RespT> {
    boolean headersReceived = false;

    @Override
    public void onHeaders(Metadata headers) {
      headersReceived = true;
    }
  }

  private static final class NoopMarshaller implements MethodDescriptor.Marshaller<Void> {
    @Override
    public InputStream stream(Void value) {
      return new ByteArrayInputStream(new byte[0]);
    }

    @Override
    public Void parse(InputStream stream) {
      return null;
    }
  }

  private static final class FakeClock implements ApiClock {
    private final AtomicLong nanos = new AtomicLong(1_000_000_000L);

    @Override
    public long nanoTime() {
      return nanos.get();
    }

    @Override
    public long millisTime() {
      return nanos.get() / 1_000_000L;
    }

    void advanceNanos(long amount) {
      nanos.addAndGet(amount);
    }
  }
}

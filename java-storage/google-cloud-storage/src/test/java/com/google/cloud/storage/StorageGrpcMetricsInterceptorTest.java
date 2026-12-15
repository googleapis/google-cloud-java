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
import static com.google.common.truth.Truth.assertWithMessage;
import static org.junit.Assert.assertThrows;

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
import io.opentelemetry.api.metrics.Meter;
import io.opentelemetry.api.metrics.MeterBuilder;
import io.opentelemetry.api.metrics.MeterProvider;
import io.opentelemetry.api.trace.Span;
import io.opentelemetry.api.trace.SpanContext;
import io.opentelemetry.api.trace.TraceFlags;
import io.opentelemetry.api.trace.TraceState;
import io.opentelemetry.context.Context;
import io.opentelemetry.context.Scope;
import io.opentelemetry.sdk.metrics.SdkMeterProvider;
import io.opentelemetry.sdk.metrics.data.DoubleExemplarData;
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
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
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
  private TestApiClock clock;
  private StorageClientMetrics metrics;
  private StorageGrpcMetricsInterceptor interceptor;

  @Before
  public void setUp() {
    reader = InMemoryMetricReader.create();
    meterProvider = SdkMeterProvider.builder().registerMetricReader(reader).build();
    clock = TestApiClock.of(1_000_000_000L, ns -> ns);
    metrics =
        grpcOptions()
            .setEnableOtelMetrics(true)
            .setMeterProvider(meterProvider)
            .build()
            .getStorageClientMetrics();
    interceptor = new StorageGrpcMetricsInterceptor(metrics, clock);
  }

  @After
  public void tearDown() {
    meterProvider.close();
  }

  @Test
  public void isDirectPathIp_ipv4() throws Exception {
    assertDirectPathIp("34.125.255.255", false);
    assertDirectPathIp("34.126.0.0", true);
    assertDirectPathIp("34.126.0.1", true);
    assertDirectPathIp("34.126.63.255", true);
    assertDirectPathIp("34.126.64.0", false);
    assertDirectPathIp("34.126.128.0", false);
    assertDirectPathIp("34.127.0.0", false);
    assertDirectPathIp("35.190.1.1", false);
    assertDirectPathIp("142.250.1.1", false);
  }

  @Test
  public void isDirectPathIp_ipv6() throws Exception {
    assertDirectPathIp("2001:4860:803f:ffff::", false);
    assertDirectPathIp("2001:4860:8040:0000:0000:0000:0000:0001", true);
    assertDirectPathIp("2001:4860:8040:ffff:ffff:ffff:ffff:ffff", true);
    assertDirectPathIp("2001:4860:8041::1", true);
    assertDirectPathIp("2001:4860:8044::1", true);
    assertDirectPathIp("2001:4860:807f::1", true);
    assertDirectPathIp("2001:4860:8080:0000:0000:0000:0000:0001", false);
    assertDirectPathIp("2001:4860:80c0::1", false);
    assertDirectPathIp("2607:f8b0:4005:805::200e", false);
  }

  @Test
  public void detectNetworkPath_directPathAddress() throws Exception {
    Attributes directPathAttrs = remoteAddrAttributes("34.126.1.2");
    assertThat(StorageGrpcMetricsInterceptor.detectNetworkPath(directPathAttrs))
        .isEqualTo(StorageClientMetrics.NETWORK_PATH_DIRECTPATH);
  }

  @Test
  public void detectNetworkPath_cloudPathAddress() throws Exception {
    Attributes cloudPathAttrs = remoteAddrAttributes("142.250.1.1");
    assertThat(StorageGrpcMetricsInterceptor.detectNetworkPath(cloudPathAttrs))
        .isEqualTo(StorageClientMetrics.NETWORK_PATH_CLOUDPATH);
  }

  @Test
  public void detectNetworkPath_emptyAttributesReturnsUnknown() {
    assertThat(StorageGrpcMetricsInterceptor.detectNetworkPath(Attributes.EMPTY))
        .isEqualTo(StorageClientMetrics.NETWORK_PATH_UNKNOWN);
  }

  @Test
  public void detectNetworkPath_unresolvedAddressReturnsUnknown() {
    Attributes unresolvedAttrs =
        Attributes.newBuilder()
            .set(
                Grpc.TRANSPORT_ATTR_REMOTE_ADDR,
                InetSocketAddress.createUnresolved("storage.googleapis.com", 443))
            .build();
    assertThat(StorageGrpcMetricsInterceptor.detectNetworkPath(unresolvedAttrs))
        .isEqualTo(StorageClientMetrics.NETWORK_PATH_UNKNOWN);
  }

  @Test
  public void interceptCall_callSucceeds_recordsDurationAndAttributes() throws Exception {
    Attributes callAttrs = remoteAddrAttributes("142.250.1.1");
    TestClientCall<Void, Void> testCall = new TestClientCall<>(callAttrs);
    TestChannel testChannel = new TestChannel(testCall);

    ClientCall<Void, Void> call =
        interceptor.interceptCall(READ_OBJECT_METHOD, CallOptions.DEFAULT, testChannel);
    call.start(new TestListener<>(), new Metadata());

    clock.advance(500_000_000L);
    testCall.close(Status.OK, new Metadata());

    HistogramPointData point =
        singleHistogramPoint(StorageClientMetrics.METRIC_RPC_CLIENT_CALL_DURATION);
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

    clock.advance(100_000_000L);
    testCall.close(Status.NOT_FOUND, new Metadata());

    HistogramPointData point =
        singleHistogramPoint(StorageClientMetrics.METRIC_RPC_CLIENT_CALL_DURATION);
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
  public void interceptCall_withStorageMetricsContext_feedsDetectedNetworkPathToAttempts()
      throws Exception {
    StorageMetricsContext metricsContext = metrics.createContext("ReadObject");
    CallOptions callOptions = metricsContext.attach(CallOptions.DEFAULT);

    Attributes directPathAttrs = remoteAddrAttributes("34.126.1.2");
    TestClientCall<Void, Void> testCall = new TestClientCall<>(directPathAttrs);
    TestChannel testChannel = new TestChannel(testCall);

    ClientCall<Void, Void> call =
        interceptor.interceptCall(READ_OBJECT_METHOD, callOptions, testChannel);
    call.start(new TestListener<>(), new Metadata());
    testCall.close(Status.OK, new Metadata());

    metricsContext.recordAttemptSuccess();

    HistogramPointData durationPoint =
        singleHistogramPoint(StorageClientMetrics.METRIC_RPC_CLIENT_CALL_DURATION);
    assertThat(durationPoint.getAttributes().get(StorageClientMetrics.KEY_NETWORK_PATH))
        .isEqualTo(StorageClientMetrics.NETWORK_PATH_DIRECTPATH);

    LongPointData attemptPoint =
        singleLongPoint(StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_ATTEMPTS);
    assertThat(attemptPoint.getAttributes().get(StorageClientMetrics.KEY_NETWORK_PATH))
        .isEqualTo(StorageClientMetrics.NETWORK_PATH_DIRECTPATH);
  }

  @Test
  public void interceptCall_streamingReadOnHeaders_setsNetworkPathBeforeOnClose() throws Exception {
    StorageMetricsContext metricsContext = metrics.createContext("ReadObject");
    CallOptions callOptions = metricsContext.attach(CallOptions.DEFAULT);

    Attributes directPathAttrs = remoteAddrAttributes("34.126.0.1");
    TestClientCall<Void, Void> testCall = new TestClientCall<>(directPathAttrs);
    TestChannel testChannel = new TestChannel(testCall);

    ClientCall<Void, Void> call =
        interceptor.interceptCall(READ_OBJECT_METHOD, callOptions, testChannel);
    TestListener<Void> listener = new TestListener<>();
    call.start(listener, new Metadata());

    // Simulate streaming ReadObject where headers arrive and the attempt completes before onClose.
    testCall.receiveHeaders(new Metadata());
    assertThat(listener.headersReceived).isTrue();
    metricsContext.recordAttemptSuccess();

    LongPointData attemptPoint =
        singleLongPoint(StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_ATTEMPTS);
    assertThat(attemptPoint.getAttributes().get(StorageClientMetrics.KEY_NETWORK_PATH))
        .isEqualTo(StorageClientMetrics.NETWORK_PATH_DIRECTPATH);
  }

  @Test
  public void interceptCall_withoutStorageMetricsContext_asyncOnCloseUsesCallerContext()
      throws Exception {
    String traceId = "0123456789abcdef0123456789abcdef";
    String spanId = "0123456789abcdef";
    Context callerContext =
        Context.root()
            .with(
                Span.wrap(
                    SpanContext.create(
                        traceId, spanId, TraceFlags.getSampled(), TraceState.getDefault())));
    Context callbackThreadContext =
        Context.root()
            .with(
                Span.wrap(
                    SpanContext.create(
                        "fedcba9876543210fedcba9876543210",
                        "fedcba9876543210",
                        TraceFlags.getSampled(),
                        TraceState.getDefault())));

    TestClientCall<Void, Void> testCall = new TestClientCall<>(Attributes.EMPTY);
    TestChannel testChannel = new TestChannel(testCall);

    ClientCall<Void, Void> call;
    try (Scope ignored = callerContext.makeCurrent()) {
      call = interceptor.interceptCall(READ_OBJECT_METHOD, CallOptions.DEFAULT, testChannel);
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

    HistogramPointData point =
        singleHistogramPoint(StorageClientMetrics.METRIC_RPC_CLIENT_CALL_DURATION);
    assertThat(point.getExemplars()).hasSize(1);
    DoubleExemplarData exemplar = point.getExemplars().get(0);
    assertThat(exemplar.getSpanContext().getTraceId()).isEqualTo(traceId);
    assertThat(exemplar.getSpanContext().getSpanId()).isEqualTo(spanId);
  }

  @Test
  public void grpcStorageOptions_defaultInterceptorProvider_wiresStorageGrpcMetricsInterceptor()
      throws Exception {
    GrpcStorageOptions defaultOptions =
        grpcOptions().setEnableOtelMetrics(true).setMeterProvider(meterProvider).build();
    GrpcInterceptorProvider defaultInterceptorProvider = extractInterceptorProvider(defaultOptions);
    assertThat(defaultInterceptorProvider).isNotNull();
    assertThat(defaultInterceptorProvider.getInterceptors()).hasSize(1);
    ClientInterceptor wired = defaultInterceptorProvider.getInterceptors().get(0);
    assertThat(wired).isInstanceOf(StorageGrpcMetricsInterceptor.class);
  }

  @Test
  public void grpcStorageOptions_customInterceptorProvider_appendsStorageGrpcMetricsInterceptor()
      throws Exception {
    ClientInterceptor customInterceptor = StorageGrpcMetricsInterceptorTest::passthroughCall;
    GrpcStorageOptions customOptions =
        grpcOptions()
            .setEnableOtelMetrics(true)
            .setMeterProvider(meterProvider)
            .setGrpcInterceptorProvider(() -> ImmutableList.of(customInterceptor))
            .build();
    GrpcInterceptorProvider combinedProvider = extractInterceptorProvider(customOptions);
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
        grpcOptions()
            .setEnableOtelMetrics(true)
            .setMeterProvider(meterProvider)
            .setGrpcInterceptorProvider(Collections::emptyList)
            .build();
    GrpcInterceptorProvider emptyCombinedProvider = extractInterceptorProvider(emptyCustomOptions);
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
        grpcOptions().setEnableOtelMetrics(false).setGrpcInterceptorProvider(userProvider).build();
    GrpcInterceptorProvider disabledCustomExtracted =
        extractInterceptorProvider(disabledCustomOptions);
    assertThat(disabledCustomExtracted).isSameInstanceAs(userProvider);
    assertThat(disabledCustomExtracted.getInterceptors()).containsExactly(customInterceptor);
  }

  @Test
  public void grpcStorageOptions_disabledWithDefaultProvider_leavesInterceptorProviderNull()
      throws Exception {
    GrpcStorageOptions disabledDefaultOptions = grpcOptions().setEnableOtelMetrics(false).build();
    assertThat(extractInterceptorProvider(disabledDefaultOptions)).isNull();
  }

  @Test
  public void fakeServer_get_recordsRpcCallDurationAndAttemptLabels() throws Exception {
    try (FakeServer fakeServer = FakeServer.of(fakeService());
        Storage storage = metricsEnabledStorage(fakeServer)) {
      assertThat(storage.get(BlobId.of("my-bucket", "my-obj"))).isNotNull();
    }
    assertFakeServerMetrics("google.storage.v2.Storage/GetObject", "GetObject");
  }

  @Test
  public void fakeServer_readAllBytes_recordsRpcCallDurationAndAttemptLabels() throws Exception {
    try (FakeServer fakeServer = FakeServer.of(fakeService());
        Storage storage = metricsEnabledStorage(fakeServer)) {
      assertThat(storage.readAllBytes(BlobId.of("my-bucket", "my-obj")))
          .isEqualTo("hello".getBytes(StandardCharsets.UTF_8));
    }
    assertFakeServerMetrics("google.storage.v2.Storage/ReadObject", "ReadObject");
  }

  @Test
  public void fakeServer_create_writeObjectPropagatesMetricsContext() throws Exception {
    Set<String> seenMethods = ConcurrentHashMap.newKeySet();
    ClientInterceptor contextCapturingInterceptor =
        new ClientInterceptor() {
          @Override
          public <ReqT, RespT> ClientCall<ReqT, RespT> interceptCall(
              MethodDescriptor<ReqT, RespT> method, CallOptions callOptions, Channel next) {
            StorageMetricsContext ctx = StorageMetricsContext.from(callOptions);
            if (ctx == null) {
              ctx = StorageMetricsContext.fromContext(Context.current());
            }
            if (ctx != null) {
              seenMethods.add(method.getFullMethodName());
            }
            return next.newCall(method, callOptions);
          }
        };

    try (FakeServer fakeServer = FakeServer.of(fakeService());
        Storage storage = metricsEnabledStorage(fakeServer, contextCapturingInterceptor)) {
      assertThat(
              storage.create(
                  BlobInfo.newBuilder("my-bucket", "my-obj").build(),
                  "hello".getBytes(StandardCharsets.UTF_8)))
          .isNotNull();
    }

    assertThat(seenMethods).contains("google.storage.v2.Storage/WriteObject");
    assertFakeServerMetrics("google.storage.v2.Storage/WriteObject", "WriteObject");
  }

  @Test
  public void interceptCall_withoutCallOptionsContext_fallsBackToCurrentOtelContext()
      throws Exception {
    StorageMetricsContext fallbackContext = metrics.createContext("ReadObject");

    Attributes directPathAttrs = remoteAddrAttributes("34.126.1.2");
    TestClientCall<Void, Void> testCall = new TestClientCall<>(directPathAttrs);
    TestChannel testChannel = new TestChannel(testCall);

    ClientCall<Void, Void> call;
    try (Scope ignored = fallbackContext.getOtelContext().makeCurrent()) {
      call = interceptor.interceptCall(READ_OBJECT_METHOD, CallOptions.DEFAULT, testChannel);
    }
    call.start(new TestListener<>(), new Metadata());
    testCall.close(Status.OK, new Metadata());
    fallbackContext.recordAttemptSuccess();

    HistogramPointData durationPoint =
        singleHistogramPoint(StorageClientMetrics.METRIC_RPC_CLIENT_CALL_DURATION);
    assertThat(durationPoint.getCount()).isEqualTo(1L);
    assertThat(durationPoint.getAttributes().get(StorageClientMetrics.KEY_NETWORK_PATH))
        .isEqualTo(StorageClientMetrics.NETWORK_PATH_DIRECTPATH);

    LongPointData attemptPoint =
        singleLongPoint(StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_ATTEMPTS);
    assertThat(attemptPoint.getAttributes().get(StorageClientMetrics.KEY_NETWORK_PATH))
        .isEqualTo(StorageClientMetrics.NETWORK_PATH_DIRECTPATH);
  }

  @Test
  public void interceptCall_callOptionsContextTakesPrecedenceOverCurrentOtelContext()
      throws Exception {
    StorageMetricsContext otelThreadContext = metrics.createContext("ListBuckets");
    StorageMetricsContext callOptionsContext = metrics.createContext("GetObject");

    Attributes directPathAttrs = remoteAddrAttributes("34.126.1.2");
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
    assertThat(
            findPointByOperation(attemptsData, "GetObject")
                .getAttributes()
                .get(StorageClientMetrics.KEY_NETWORK_PATH))
        .isEqualTo(StorageClientMetrics.NETWORK_PATH_DIRECTPATH);
    assertThat(
            findPointByOperation(attemptsData, "ListBuckets")
                .getAttributes()
                .get(StorageClientMetrics.KEY_NETWORK_PATH))
        .isEqualTo(StorageClientMetrics.NETWORK_PATH_UNKNOWN);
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
        Storage storage = metricsEnabledStorage(fakeServer, callOptionsInspector)) {
      Page<Bucket> page1 = storage.list();
      assertThat(page1.getValues().iterator().next().getName()).isEqualTo("b1");
      Page<Bucket> page2 = page1.getNextPage();
      assertThat(page2).isNotNull();
      assertThat(page2.getValues().iterator().next().getName()).isEqualTo("b2");
    }

    assertThat(callOptionsContexts).containsExactly(null, null);

    HistogramPointData durationPoint =
        singleHistogramPoint(StorageClientMetrics.METRIC_RPC_CLIENT_CALL_DURATION);
    assertThat(durationPoint.getCount()).isEqualTo(2L);
    assertThat(durationPoint.getAttributes().get(StorageClientMetrics.KEY_RPC_METHOD))
        .isEqualTo("google.storage.v2.Storage/ListBuckets");
    assertThat(durationPoint.getAttributes().get(StorageClientMetrics.KEY_NETWORK_PATH))
        .isEqualTo(StorageClientMetrics.NETWORK_PATH_CLOUDPATH);

    LongPointData attemptPoint =
        singleLongPoint(StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_ATTEMPTS);
    assertThat(attemptPoint.getValue()).isEqualTo(2L);
    assertThat(attemptPoint.getAttributes().get(StorageClientMetrics.KEY_GCP_STORAGE_OPERATION))
        .isEqualTo("ListBuckets");
    assertThat(attemptPoint.getAttributes().get(StorageClientMetrics.KEY_NETWORK_PATH))
        .isEqualTo(StorageClientMetrics.NETWORK_PATH_CLOUDPATH);

    assertThat(
            singleLongPoint(StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_OPERATIONS).getValue())
        .isEqualTo(1L);
  }

  @Test
  public void interceptCall_recordRpcCallDurationThrows_stillClosesDelegateListener() {
    DoubleHistogram throwingHistogram = Mockito.mock(DoubleHistogram.class);
    Mockito.doThrow(new RuntimeException("meter failure"))
        .when(throwingHistogram)
        .record(Mockito.anyDouble(), Mockito.any(), Mockito.any(Context.class));

    DoubleHistogramBuilder histBuilder =
        Mockito.mock(DoubleHistogramBuilder.class, Mockito.RETURNS_SELF);
    Mockito.when(histBuilder.build()).thenReturn(throwingHistogram);
    Meter mockMeter = Mockito.mock(Meter.class, Mockito.RETURNS_DEEP_STUBS);
    Mockito.when(mockMeter.histogramBuilder(StorageClientMetrics.METRIC_RPC_CLIENT_CALL_DURATION))
        .thenReturn(histBuilder);
    MeterBuilder meterBuilder = Mockito.mock(MeterBuilder.class, Mockito.RETURNS_SELF);
    Mockito.when(meterBuilder.build()).thenReturn(mockMeter);
    MeterProvider mockProvider = Mockito.mock(MeterProvider.class);
    Mockito.when(mockProvider.meterBuilder(Mockito.anyString())).thenReturn(meterBuilder);

    StorageClientMetrics throwingMetrics =
        StorageClientMetrics.create(
            mockProvider, /* enableOtelMetrics= */ true, /* enableOtelDebugMetrics= */ false);
    StorageGrpcMetricsInterceptor throwingInterceptor =
        new StorageGrpcMetricsInterceptor(throwingMetrics, clock);

    TestClientCall<Void, Void> testCall = new TestClientCall<>(Attributes.EMPTY);
    TestListener<Void> listener = new TestListener<>();
    ClientCall<Void, Void> call =
        throwingInterceptor.interceptCall(
            READ_OBJECT_METHOD, CallOptions.DEFAULT, new TestChannel(testCall));
    call.start(listener, new Metadata());

    RuntimeException thrown =
        assertThrows(RuntimeException.class, () -> testCall.close(Status.OK, new Metadata()));
    assertThat(thrown).hasMessageThat().isEqualTo("meter failure");
    assertThat(listener.closedStatus).isEqualTo(Status.OK);
    Mockito.verify(throwingHistogram)
        .record(Mockito.anyDouble(), Mockito.any(), Mockito.any(Context.class));
  }

  private void assertFakeServerMetrics(String rpcMethod, String opName) {
    HistogramPointData point =
        singleHistogramPoint(StorageClientMetrics.METRIC_RPC_CLIENT_CALL_DURATION);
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

    LongPointData attemptPoint =
        singleLongPoint(StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_ATTEMPTS);
    assertThat(attemptPoint.getValue()).isEqualTo(1L);
    assertThat(attemptPoint.getAttributes().get(StorageClientMetrics.KEY_GCP_STORAGE_OPERATION))
        .isEqualTo(opName);
    assertThat(attemptPoint.getAttributes().get(StorageClientMetrics.KEY_NETWORK_PATH))
        .isEqualTo(StorageClientMetrics.NETWORK_PATH_CLOUDPATH);
    assertThat(attemptPoint.getAttributes().get(StorageClientMetrics.KEY_RPC_RESPONSE_STATUS_CODE))
        .isEqualTo("OK");
    assertThat(attemptPoint.getAttributes().get(StorageClientMetrics.KEY_ERROR_TYPE))
        .isEqualTo("OK");

    LongPointData operationPoint =
        singleLongPoint(StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_OPERATIONS);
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

  private static GrpcStorageOptions.Builder grpcOptions() {
    return StorageOptions.grpc()
        .setProjectId("test-project")
        .setCredentials(NoCredentials.getInstance())
        .setEnableGrpcClientMetrics(false);
  }

  private Storage metricsEnabledStorage(FakeServer fakeServer, ClientInterceptor... interceptors) {
    GrpcStorageOptions.Builder builder =
        fakeServer.getGrpcStorageOptions().toBuilder()
            .setEnableGrpcClientMetrics(false)
            .setEnableOtelMetrics(true)
            .setMeterProvider(meterProvider);
    if (interceptors.length > 0) {
      builder.setGrpcInterceptorProvider(() -> ImmutableList.copyOf(interceptors));
    }
    return builder.build().getService();
  }

  private static void assertDirectPathIp(String addr, boolean expected) throws Exception {
    assertWithMessage(addr)
        .that(StorageGrpcMetricsInterceptor.isDirectPathIp(InetAddress.getByName(addr)))
        .isEqualTo(expected);
  }

  private HistogramPointData singleHistogramPoint(String metricName) {
    MetricData metric = findMetric(metricName);
    assertThat(metric).isNotNull();
    assertThat(metric.getHistogramData().getPoints()).hasSize(1);
    return metric.getHistogramData().getPoints().iterator().next();
  }

  private LongPointData singleLongPoint(String metricName) {
    MetricData metric = findMetric(metricName);
    assertThat(metric).isNotNull();
    assertThat(metric.getLongSumData().getPoints()).hasSize(1);
    return metric.getLongSumData().getPoints().iterator().next();
  }

  private static LongPointData findPointByOperation(MetricData data, String operation) {
    return data.getLongSumData().getPoints().stream()
        .filter(
            p ->
                operation.equals(
                    p.getAttributes().get(StorageClientMetrics.KEY_GCP_STORAGE_OPERATION)))
        .findFirst()
        .orElseThrow(() -> new AssertionError("Missing point for operation: " + operation));
  }

  private static Attributes remoteAddrAttributes(String host) throws Exception {
    return Attributes.newBuilder()
        .set(
            Grpc.TRANSPORT_ATTR_REMOTE_ADDR,
            new InetSocketAddress(InetAddress.getByName(host), 443))
        .build();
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

  private static @Nullable GrpcInterceptorProvider extractInterceptorProvider(
      GrpcStorageOptions options) throws Exception {
    InstantiatingGrpcChannelProvider channelProvider =
        (InstantiatingGrpcChannelProvider)
            options.getStorageSettings().getTransportChannelProvider();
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
    @Nullable Status closedStatus;

    @Override
    public void onHeaders(Metadata headers) {
      headersReceived = true;
    }

    @Override
    public void onClose(Status status, Metadata trailers) {
      closedStatus = status;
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
}

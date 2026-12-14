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
import com.google.api.gax.rpc.ResponseObserver;
import com.google.api.gax.rpc.StreamController;
import com.google.api.gax.rpc.Watchdog;
import com.google.api.gax.rpc.WatchdogTimeoutException;
import com.google.cloud.NoCredentials;
import com.google.common.collect.ImmutableList;
import com.google.common.primitives.Bytes;
import com.google.protobuf.ByteString;
import com.google.storage.v2.BidiWriteObjectRequest;
import com.google.storage.v2.BidiWriteObjectResponse;
import com.google.storage.v2.ChecksummedData;
import com.google.storage.v2.ContentRange;
import com.google.storage.v2.GetObjectRequest;
import com.google.storage.v2.ListBucketsRequest;
import com.google.storage.v2.ListBucketsResponse;
import com.google.storage.v2.Object;
import com.google.storage.v2.ReadObjectRequest;
import com.google.storage.v2.ReadObjectResponse;
import com.google.storage.v2.StorageGrpc;
import com.google.storage.v2.StorageGrpc.StorageImplBase;
import com.google.storage.v2.WriteObjectRequest;
import com.google.storage.v2.WriteObjectResponse;
import io.grpc.Attributes;
import io.grpc.CallOptions;
import io.grpc.Channel;
import io.grpc.ClientCall;
import io.grpc.ClientInterceptor;
import io.grpc.ClientStreamTracer;
import io.grpc.Grpc;
import io.grpc.Metadata;
import io.grpc.MethodDescriptor;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import io.opentelemetry.api.metrics.DoubleHistogram;
import io.opentelemetry.api.metrics.DoubleHistogramBuilder;
import io.opentelemetry.api.metrics.LongCounter;
import io.opentelemetry.api.metrics.LongCounterBuilder;
import io.opentelemetry.api.metrics.LongHistogramBuilder;
import io.opentelemetry.api.metrics.LongUpDownCounter;
import io.opentelemetry.api.metrics.LongUpDownCounterBuilder;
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
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.UnknownHostException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;
import javax.net.ssl.SSLException;
import javax.security.sasl.AuthenticationException;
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

  private static final MethodDescriptor<Void, Void> GET_OBJECT_METHOD =
      MethodDescriptor.<Void, Void>newBuilder()
          .setType(MethodDescriptor.MethodType.UNARY)
          .setFullMethodName("google.storage.v2.Storage/GetObject")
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
  public void defaultOperationName_cases() {
    assertThat(StorageGrpcMetricsInterceptor.defaultOperationName("BidiReadObject"))
        .isEqualTo("ReadObject");
    assertThat(StorageGrpcMetricsInterceptor.defaultOperationName("BidiWriteObject"))
        .isEqualTo("WriteObject");
    assertThat(StorageGrpcMetricsInterceptor.defaultOperationName("StartResumableWrite"))
        .isEqualTo("WriteObject");
    assertThat(StorageGrpcMetricsInterceptor.defaultOperationName("QueryWriteStatus"))
        .isEqualTo("WriteObject");
    assertThat(StorageGrpcMetricsInterceptor.defaultOperationName("ReadObject"))
        .isEqualTo("ReadObject");
    assertThat(StorageGrpcMetricsInterceptor.defaultOperationName("GetBucket"))
        .isEqualTo("GetBucket");
  }

  @Test
  public void requestsWriteResponse_cases() {
    assertThat(
            StorageGrpcMetricsInterceptor.requestsWriteResponse(
                BidiWriteObjectRequest.newBuilder().setFlush(true).build()))
        .isFalse();
    assertThat(
            StorageGrpcMetricsInterceptor.requestsWriteResponse(
                BidiWriteObjectRequest.newBuilder().setStateLookup(true).build()))
        .isTrue();
    assertThat(
            StorageGrpcMetricsInterceptor.requestsWriteResponse(
                BidiWriteObjectRequest.newBuilder().setFlush(true).setStateLookup(true).build()))
        .isTrue();
    assertThat(
            StorageGrpcMetricsInterceptor.requestsWriteResponse(
                BidiWriteObjectRequest.newBuilder().setFinishWrite(true).build()))
        .isTrue();
    assertThat(
            StorageGrpcMetricsInterceptor.requestsWriteResponse(
                BidiWriteObjectRequest.getDefaultInstance()))
        .isFalse();
    assertThat(
            StorageGrpcMetricsInterceptor.requestsWriteResponse(
                WriteObjectRequest.newBuilder().setFinishWrite(true).build()))
        .isTrue();
    assertThat(
            StorageGrpcMetricsInterceptor.requestsWriteResponse(
                WriteObjectRequest.getDefaultInstance()))
        .isFalse();
    assertThat(
            StorageGrpcMetricsInterceptor.requestsWriteResponse(
                ReadObjectRequest.getDefaultInstance()))
        .isFalse();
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

    clock.advance(500_000_000L);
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
  public void interceptCall_readObject_recordsTtfbOnFirstMessageOnly() throws Exception {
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

    clock.advance(200_000_000L); // 0.2s: first response message triggers TTFB.
    testCall.deliverMessage(null);
    clock.advance(150_000_000L); // 0.35s: second message must not record TTFB again.
    testCall.deliverMessage(null);
    clock.advance(TestApiClock.addExact(150_000_000L)); // 0.5s total duration.
    testCall.close(Status.OK, new Metadata());

    MetricData ttfbData = findMetric(StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_TTFB);
    assertThat(ttfbData).isNotNull();
    assertThat(ttfbData.getHistogramData().getPoints()).hasSize(1);
    HistogramPointData ttfbPoint = ttfbData.getHistogramData().getPoints().iterator().next();
    assertThat(ttfbPoint.getCount()).isEqualTo(1L);
    assertThat(ttfbPoint.getSum()).isWithin(1e-6).of(0.2);
    assertThat(ttfbPoint.getAttributes().asMap())
        .containsExactly(
            StorageClientMetrics.KEY_GCP_CLIENT_SERVICE,
            StorageClientMetrics.SERVICE_STORAGE,
            StorageClientMetrics.KEY_GCP_CLIENT_VERSION,
            StorageOptions.version(),
            StorageClientMetrics.KEY_GCP_CLIENT_ARTIFACT,
            StorageClientMetrics.ARTIFACT_STORAGE,
            StorageClientMetrics.KEY_RPC_SYSTEM_NAME,
            "grpc",
            StorageClientMetrics.KEY_GCP_STORAGE_OPERATION,
            "ReadObject",
            StorageClientMetrics.KEY_NETWORK_PATH,
            StorageClientMetrics.NETWORK_PATH_CLOUDPATH,
            StorageClientMetrics.KEY_SERVER_ADDRESS,
            "storage.googleapis.com");
  }

  @Test
  public void interceptCall_readObjectHalfClose_doesNotReanchorTtfb() {
    TestClientCall<Void, Void> testCall = new TestClientCall<>(Attributes.EMPTY);
    TestChannel testChannel = new TestChannel(testCall);

    ClientCall<Void, Void> call =
        interceptor.interceptCall(READ_OBJECT_METHOD, CallOptions.DEFAULT, testChannel);
    call.start(new TestListener<>(), new Metadata());

    // t = 0.10s: halfClose on SERVER_STREAMING must not re-anchor.
    clock.advance(100_000_000L);
    call.halfClose();

    clock.advance(
        TestApiClock.addExact(150_000_000L)); // t = 0.25s: first response -> TTFB = 0.25s.
    testCall.deliverMessage(null);
    testCall.close(Status.OK, new Metadata());

    MetricData ttfbData = findMetric(StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_TTFB);
    assertThat(ttfbData).isNotNull();
    assertThat(ttfbData.getHistogramData().getPoints()).hasSize(1);
    HistogramPointData ttfbPoint = ttfbData.getHistogramData().getPoints().iterator().next();
    assertThat(ttfbPoint.getCount()).isEqualTo(1L);
    assertThat(ttfbPoint.getSum()).isWithin(1e-6).of(0.25);
  }

  @Test
  public void interceptCall_bidiWriteObjectSecondFlush_doesNotReanchorTtfb() {
    TestClientCall<BidiWriteObjectRequest, BidiWriteObjectResponse> writeCall =
        new TestClientCall<>(Attributes.EMPTY);
    TestChannel writeChannel = new TestChannel(writeCall);

    ClientCall<BidiWriteObjectRequest, BidiWriteObjectResponse> call =
        interceptor.interceptCall(
            StorageGrpc.getBidiWriteObjectMethod(), CallOptions.DEFAULT, writeChannel);
    call.start(new TestListener<>(), new Metadata());

    clock.advance(100_000_000L); // t = 0.10s: first flush+state_lookup re-anchors ttfbStartNanos.
    call.sendMessage(
        BidiWriteObjectRequest.newBuilder().setFlush(true).setStateLookup(true).build());

    clock.advance(100_000_000L); // t = 0.20s: second request before ack must not re-anchor.
    call.sendMessage(
        BidiWriteObjectRequest.newBuilder().setFlush(true).setStateLookup(true).build());

    clock.advance(TestApiClock.addExact(150_000_000L)); // t = 0.35s: first ack -> TTFB = 0.25s.
    writeCall.deliverMessage(BidiWriteObjectResponse.getDefaultInstance());
    writeCall.close(Status.OK, new Metadata());

    MetricData ttfbData = findMetric(StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_TTFB);
    assertThat(ttfbData).isNotNull();
    assertThat(ttfbData.getHistogramData().getPoints()).hasSize(1);
    HistogramPointData ttfbPoint = ttfbData.getHistogramData().getPoints().iterator().next();
    assertThat(ttfbPoint.getCount()).isEqualTo(1L);
    assertThat(ttfbPoint.getSum()).isWithin(1e-6).of(0.25);
  }

  @Test
  public void interceptCall_bidiWriteObject_recordsTtfbFromFlush() {
    TestClientCall<BidiWriteObjectRequest, BidiWriteObjectResponse> writeCall =
        new TestClientCall<>(Attributes.EMPTY);
    TestChannel writeChannel = new TestChannel(writeCall);

    ClientCall<BidiWriteObjectRequest, BidiWriteObjectResponse> call =
        interceptor.interceptCall(
            StorageGrpc.getBidiWriteObjectMethod(), CallOptions.DEFAULT, writeChannel);
    call.start(new TestListener<>(), new Metadata());

    clock.advance(100_000_000L); // t = 0.10s: flush+state_lookup re-anchors ttfbStartNanos.
    call.sendMessage(
        BidiWriteObjectRequest.newBuilder().setFlush(true).setStateLookup(true).build());

    clock.advance(100_000_000L); // t = 0.20s: trailing non-flush chunk must not re-anchor.
    call.sendMessage(BidiWriteObjectRequest.getDefaultInstance());

    clock.advance(
        TestApiClock.addExact(150_000_000L)); // t = 0.35s: first server ack -> TTFB = 0.25s.
    writeCall.deliverMessage(BidiWriteObjectResponse.getDefaultInstance());
    writeCall.close(Status.OK, new Metadata());

    MetricData ttfbData = findMetric(StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_TTFB);
    assertThat(ttfbData).isNotNull();
    assertThat(ttfbData.getHistogramData().getPoints()).hasSize(1);
    HistogramPointData ttfbPoint = ttfbData.getHistogramData().getPoints().iterator().next();
    assertThat(ttfbPoint.getCount()).isEqualTo(1L);
    assertThat(ttfbPoint.getSum()).isWithin(1e-6).of(0.25);
    assertThat(ttfbPoint.getAttributes().get(StorageClientMetrics.KEY_GCP_STORAGE_OPERATION))
        .isEqualTo("WriteObject");
    assertThat(ttfbPoint.getAttributes().get(StorageClientMetrics.KEY_RPC_SYSTEM_NAME))
        .isEqualTo("grpc");
    assertThat(ttfbPoint.getAttributes().get(StorageClientMetrics.KEY_SERVER_ADDRESS))
        .isEqualTo("storage.googleapis.com");
  }

  @Test
  public void interceptCall_writeObjectNonFinalizingHalfClose_recordsTtfbFromHalfClose() {
    TestClientCall<WriteObjectRequest, WriteObjectResponse> writeCall =
        new TestClientCall<>(Attributes.EMPTY);
    TestChannel writeChannel = new TestChannel(writeCall);

    ClientCall<WriteObjectRequest, WriteObjectResponse> call =
        interceptor.interceptCall(
            StorageGrpc.getWriteObjectMethod(), CallOptions.DEFAULT, writeChannel);
    call.start(new TestListener<>(), new Metadata());

    clock.advance(100_000_000L); // t = 0.10s: non-finalizing chunk does not re-anchor.
    call.sendMessage(WriteObjectRequest.getDefaultInstance());

    clock.advance(TestApiClock.addExact(100_000_000L)); // t = 0.20s: halfClose re-anchors.
    call.halfClose();

    clock.advance(150_000_000L); // t = 0.35s: server response -> TTFB = 0.35 - 0.20 = 0.15s.
    writeCall.deliverMessage(WriteObjectResponse.getDefaultInstance());
    writeCall.close(Status.OK, new Metadata());

    MetricData ttfbData = findMetric(StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_TTFB);
    assertThat(ttfbData).isNotNull();
    assertThat(ttfbData.getHistogramData().getPoints()).hasSize(1);
    HistogramPointData ttfbPoint = ttfbData.getHistogramData().getPoints().iterator().next();
    assertThat(ttfbPoint.getCount()).isEqualTo(1L);
    assertThat(ttfbPoint.getSum()).isWithin(1e-6).of(0.15);
    assertThat(ttfbPoint.getAttributes().get(StorageClientMetrics.KEY_GCP_STORAGE_OPERATION))
        .isEqualTo("WriteObject");
    assertThat(ttfbPoint.getAttributes().get(StorageClientMetrics.KEY_RPC_SYSTEM_NAME))
        .isEqualTo("grpc");
  }

  @Test
  public void interceptCall_writeObjectFinalizingSendMessage_halfCloseDoesNotReanchor() {
    TestClientCall<WriteObjectRequest, WriteObjectResponse> writeCall =
        new TestClientCall<>(Attributes.EMPTY);
    TestChannel writeChannel = new TestChannel(writeCall);

    ClientCall<WriteObjectRequest, WriteObjectResponse> call =
        interceptor.interceptCall(
            StorageGrpc.getWriteObjectMethod(), CallOptions.DEFAULT, writeChannel);
    call.start(new TestListener<>(), new Metadata());

    clock.advance(100_000_000L); // t = 0.10s: finish_write=true re-anchors ttfbStartNanos.
    call.sendMessage(WriteObjectRequest.newBuilder().setFinishWrite(true).build());

    clock.advance(100_000_000L); // t = 0.20s: subsequent halfClose must not re-anchor again.
    call.halfClose();

    clock.advance(
        TestApiClock.addExact(150_000_000L)); // t = 0.35s: server response -> TTFB = 0.25s.
    writeCall.deliverMessage(WriteObjectResponse.getDefaultInstance());
    writeCall.close(Status.OK, new Metadata());

    MetricData ttfbData = findMetric(StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_TTFB);
    assertThat(ttfbData).isNotNull();
    assertThat(ttfbData.getHistogramData().getPoints()).hasSize(1);
    HistogramPointData ttfbPoint = ttfbData.getHistogramData().getPoints().iterator().next();
    assertThat(ttfbPoint.getCount()).isEqualTo(1L);
    assertThat(ttfbPoint.getSum()).isWithin(1e-6).of(0.25);
  }

  @Test
  public void interceptCall_ttfbClockSkew_clampsToZero() {
    TestClientCall<Void, Void> testCall = new TestClientCall<>(Attributes.EMPTY);
    TestChannel testChannel = new TestChannel(testCall);

    ClientCall<Void, Void> call =
        interceptor.interceptCall(READ_OBJECT_METHOD, CallOptions.DEFAULT, testChannel);
    call.start(new TestListener<>(), new Metadata());

    clock.advance(-150_000_000L);
    testCall.deliverMessage(null);
    testCall.close(Status.OK, new Metadata());

    MetricData ttfbData = findMetric(StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_TTFB);
    assertThat(ttfbData).isNotNull();
    assertThat(ttfbData.getHistogramData().getPoints()).hasSize(1);
    HistogramPointData ttfbPoint = ttfbData.getHistogramData().getPoints().iterator().next();
    assertThat(ttfbPoint.getCount()).isEqualTo(1L);
    assertThat(ttfbPoint.getSum()).isEqualTo(0.0);
  }

  @Test
  public void interceptCall_negativeNanoClockOrigin_recordsPositiveTtfb() {
    TestApiClock negativeClock = TestApiClock.of(-500_000_000L, ns -> ns);
    StorageGrpcMetricsInterceptor negativeInterceptor =
        new StorageGrpcMetricsInterceptor(metrics, negativeClock);
    TestClientCall<Void, Void> testCall = new TestClientCall<>(Attributes.EMPTY);
    TestChannel testChannel = new TestChannel(testCall);

    ClientCall<Void, Void> call =
        negativeInterceptor.interceptCall(READ_OBJECT_METHOD, CallOptions.DEFAULT, testChannel);
    call.start(new TestListener<>(), new Metadata());

    negativeClock.advance(200_000_000L);
    testCall.deliverMessage(null);
    testCall.close(Status.OK, new Metadata());

    MetricData ttfbData = findMetric(StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_TTFB);
    assertThat(ttfbData).isNotNull();
    assertThat(ttfbData.getHistogramData().getPoints()).hasSize(1);
    assertThat(ttfbData.getHistogramData().getPoints().iterator().next().getSum())
        .isWithin(1e-6)
        .of(0.20);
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

    assertThat(findMetric(StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_TTFB)).isNull();
    assertThat(findMetric(StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_REQUEST_ACTIVE)).isNull();
  }

  @Test
  public void interceptCall_requestActive_tracksInFlightAndBalancesOnClose() {
    StorageGrpcMetricsInterceptor debugInterceptor = createDebugInterceptor();

    TestClientCall<Void, Void> okCall = new TestClientCall<>(Attributes.EMPTY);
    ClientCall<Void, Void> wrappedOk =
        debugInterceptor.interceptCall(
            READ_OBJECT_METHOD, CallOptions.DEFAULT, new TestChannel(okCall));
    wrappedOk.start(new TestListener<>(), new Metadata());

    LongPointData inFlightPoint = requestActivePoint();
    assertThat(inFlightPoint.getValue()).isEqualTo(1L);
    assertThat(inFlightPoint.getAttributes())
        .isEqualTo(
            io.opentelemetry.api.common.Attributes.builder()
                .put(
                    StorageClientMetrics.KEY_GCP_CLIENT_SERVICE,
                    StorageClientMetrics.SERVICE_STORAGE)
                .put(StorageClientMetrics.KEY_GCP_CLIENT_VERSION, StorageOptions.version())
                .put(
                    StorageClientMetrics.KEY_GCP_CLIENT_ARTIFACT,
                    StorageClientMetrics.ARTIFACT_STORAGE)
                .put(StorageClientMetrics.KEY_RPC_SYSTEM_NAME, "grpc")
                .put(StorageClientMetrics.KEY_SERVER_ADDRESS, "storage.googleapis.com")
                .put(StorageClientMetrics.KEY_GCP_STORAGE_OPERATION, "ReadObject")
                .build());

    // Start a second concurrent call and close both (OK + error) to verify gauge returns to 0.
    TestClientCall<Void, Void> errCall = new TestClientCall<>(Attributes.EMPTY);
    ClientCall<Void, Void> wrappedErr =
        debugInterceptor.interceptCall(
            READ_OBJECT_METHOD, CallOptions.DEFAULT, new TestChannel(errCall));
    wrappedErr.start(new TestListener<>(), new Metadata());
    assertThat(requestActivePoint().getValue()).isEqualTo(2L);

    okCall.close(Status.OK, new Metadata());
    errCall.close(Status.UNAVAILABLE, new Metadata());
    assertThat(requestActivePoint().getValue()).isEqualTo(0L);
  }

  @Test
  public void decodeServerDurationSeconds_cases() {
    java.lang.Object[][] cases = {
      {"valid 125ms", encodeServerStats(0, 0, 125_000_000L), 0.125},
      {
        "raw LE wire bytes 250ms",
        new byte[] {0, 0, (byte) 0x80, (byte) 0xB2, (byte) 0xE6, 0x0E, 0, 0, 0, 0},
        0.25
      },
      {"valid 0ns", encodeServerStats(0, 0, 0L), 0.0},
      {"absent trailer", null, -1.0},
      {"too short (9 bytes)", new byte[9], -1.0},
      {
        "trailing fields ignored (13 bytes)",
        Bytes.concat(encodeServerStats(0, 0, 125_000_000L), new byte[] {1, 0, 7}),
        0.125
      },
      {"wrong version", encodeServerStats(1, 0, 125_000_000L), -1.0},
      {"wrong field id", encodeServerStats(0, 1, 125_000_000L), -1.0},
      {"negative nanos overflow", encodeServerStats(0, 0, Long.MIN_VALUE), -1.0},
    };
    for (java.lang.Object[] testCase : cases) {
      String label = (String) testCase[0];
      byte[] payload = (byte[]) testCase[1];
      double expected = (double) testCase[2];
      Metadata trailers = new Metadata();
      if (payload != null) {
        trailers.put(StorageGrpcMetricsInterceptor.GRPC_SERVER_STATS_BIN_KEY, payload);
      }
      assertWithMessage(label)
          .that(StorageGrpcMetricsInterceptor.decodeServerDurationSeconds(trailers))
          .isWithin(1e-9)
          .of(expected);
    }
  }

  @Test
  public void interceptCall_serverDuration_notRecordedWhenDebugDisabled() throws Exception {
    closeCallWithServerStats(interceptor, Status.OK, encodeServerStats(0, 0, 250_000_000L));

    assertThat(findMetric(StorageClientMetrics.METRIC_RPC_CLIENT_CALL_DURATION)).isNotNull();
    assertThat(findMetric(StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_SERVER_DURATION)).isNull();
  }

  @Test
  public void interceptCall_serverDuration_notRecordedWhenTrailerAbsent() throws Exception {
    closeCallWithServerStats(createDebugInterceptor(), Status.OK, null);

    assertThat(findMetric(StorageClientMetrics.METRIC_RPC_CLIENT_CALL_DURATION)).isNotNull();
    assertThat(findMetric(StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_SERVER_DURATION)).isNull();
  }

  @Test
  public void interceptCall_serverDuration_recordsExactSevenAttributesOnValidTrailer()
      throws Exception {
    closeCallWithServerStats(
        createDebugInterceptor(), Status.OK, encodeServerStats(0, 0, 250_000_000L));

    HistogramPointData point = serverDurationPoint();
    assertThat(point.getSum()).isWithin(1e-6).of(0.25);
    assertThat(point.getAttributes().asMap())
        .containsExactly(
            StorageClientMetrics.KEY_GCP_CLIENT_SERVICE,
            StorageClientMetrics.SERVICE_STORAGE,
            StorageClientMetrics.KEY_GCP_CLIENT_VERSION,
            StorageOptions.version(),
            StorageClientMetrics.KEY_GCP_CLIENT_ARTIFACT,
            StorageClientMetrics.ARTIFACT_STORAGE,
            StorageClientMetrics.KEY_RPC_SYSTEM_NAME,
            "grpc",
            StorageClientMetrics.KEY_SERVER_ADDRESS,
            "storage.googleapis.com",
            StorageClientMetrics.KEY_GCP_STORAGE_OPERATION,
            "ReadObject",
            StorageClientMetrics.KEY_NETWORK_PATH,
            StorageClientMetrics.NETWORK_PATH_DIRECTPATH);
  }

  @Test
  public void interceptCall_serverDuration_recordsOnNonOkStatus() throws Exception {
    closeCallWithServerStats(
        createDebugInterceptor(), Status.UNAVAILABLE, encodeServerStats(0, 0, 250_000_000L));

    HistogramPointData point = serverDurationPoint();
    assertThat(point.getSum()).isWithin(1e-6).of(0.25);
  }

  @Test
  public void interceptCall_serverDuration_recordsZeroNanosTrailer() throws Exception {
    closeCallWithServerStats(createDebugInterceptor(), Status.OK, encodeServerStats(0, 0, 0L));

    HistogramPointData point = serverDurationPoint();
    assertThat(point.getSum()).isEqualTo(0.0);
  }

  @Test
  public void interceptCall_serverUnreached_directPathAndCloudPathRules() throws Exception {
    Attributes directPathAttrs =
        Attributes.newBuilder()
            .set(
                Grpc.TRANSPORT_ATTR_REMOTE_ADDR,
                new InetSocketAddress(InetAddress.getByName("34.126.1.2"), 443))
            .build();
    Attributes cloudPathAttrs =
        Attributes.newBuilder()
            .set(
                Grpc.TRANSPORT_ATTR_REMOTE_ADDR,
                new InetSocketAddress(InetAddress.getByName("142.250.1.1"), 443))
            .build();
    Metadata headerWithUploadId = new Metadata();
    headerWithUploadId.put(StorageGrpcMetricsInterceptor.UPLOADER_UPLOAD_ID_KEY, "upload-1");
    Metadata headerWithEmptyUploadId = new Metadata();
    headerWithEmptyUploadId.put(StorageGrpcMetricsInterceptor.UPLOADER_UPLOAD_ID_KEY, "");
    Metadata headerWithGfeTime = new Metadata();
    headerWithGfeTime.put(StorageGrpcMetricsInterceptor.GFE_SERVICE_TIME_KEY, "12.5");
    Metadata trailerWithStats = new Metadata();
    trailerWithStats.put(
        StorageGrpcMetricsInterceptor.GRPC_SERVER_STATS_BIN_KEY,
        encodeServerStats(0, 0, 50_000_000L));
    Metadata trailerNonEmpty = new Metadata();
    trailerNonEmpty.put(Metadata.Key.of("x-custom-trailer", Metadata.ASCII_STRING_MARSHALLER), "v");

    // DirectPath: only pre-server errors with no headers/trailers/stats/OK are unreached.
    assertServerUnreached(
        "dp connection error",
        directPathAttrs,
        null,
        new Metadata(),
        Status.UNAVAILABLE.withCause(new IOException("connect failed")),
        StorageClientMetrics.NETWORK_PATH_DIRECTPATH,
        StorageErrorTypeMapper.STATUS_CONNECTION_ERROR);
    assertServerUnreached(
        "dp dns failure",
        directPathAttrs,
        null,
        new Metadata(),
        Status.UNAVAILABLE.withCause(new UnknownHostException("dns")),
        StorageClientMetrics.NETWORK_PATH_DIRECTPATH,
        StorageErrorTypeMapper.STATUS_DNS_FAILURE);
    assertServerUnreached(
        "dp tls failure",
        directPathAttrs,
        null,
        new Metadata(),
        Status.UNAVAILABLE.withCause(new SSLException("tls")),
        StorageClientMetrics.NETWORK_PATH_DIRECTPATH,
        StorageErrorTypeMapper.STATUS_TLS_FAILURE);
    assertServerUnreached(
        "dp authentication error",
        directPathAttrs,
        null,
        new Metadata(),
        Status.UNAUTHENTICATED.withCause(new AuthenticationException("token failed")),
        StorageClientMetrics.NETWORK_PATH_DIRECTPATH,
        StorageErrorTypeMapper.STATUS_AUTHENTICATION_ERROR);
    assertServerUnreached(
        "dp bare UNAVAILABLE not pre-server",
        directPathAttrs,
        null,
        new Metadata(),
        Status.UNAVAILABLE,
        null,
        null);
    assertServerUnreached(
        "dp connection error after headers received",
        directPathAttrs,
        new Metadata(),
        new Metadata(),
        Status.UNAVAILABLE.withCause(new IOException("reset")),
        null,
        null);
    assertServerUnreached(
        "dp connection error with non-empty trailers",
        directPathAttrs,
        null,
        trailerNonEmpty,
        Status.UNAVAILABLE.withCause(new IOException("reset")),
        null,
        null);
    assertServerUnreached(
        "dp OK without headers", directPathAttrs, null, new Metadata(), Status.OK, null, null);

    // CloudPath & unknown: unreached when no stats-bin and no x-guploader-uploadid, excluding
    // client aborts (pre-connect failures have Attributes.EMPTY -> unknown).
    assertServerUnreached(
        "unknown path pre-connect error",
        Attributes.EMPTY,
        null,
        new Metadata(),
        Status.UNAVAILABLE.withCause(new IOException("connection refused")),
        StorageClientMetrics.NETWORK_PATH_UNKNOWN,
        StorageErrorTypeMapper.STATUS_CONNECTION_ERROR);
    assertServerUnreached(
        "unknown path bare UNAVAILABLE without markers",
        Attributes.EMPTY,
        null,
        new Metadata(),
        Status.UNAVAILABLE,
        StorageClientMetrics.NETWORK_PATH_UNKNOWN,
        StorageErrorTypeMapper.STATUS_UNAVAILABLE);
    assertServerUnreached(
        "cp UNAVAILABLE without markers",
        cloudPathAttrs,
        null,
        new Metadata(),
        Status.UNAVAILABLE,
        StorageClientMetrics.NETWORK_PATH_CLOUDPATH,
        StorageErrorTypeMapper.STATUS_UNAVAILABLE);
    assertServerUnreached(
        "cp empty upload id header treated as absent",
        cloudPathAttrs,
        headerWithEmptyUploadId,
        new Metadata(),
        Status.UNAVAILABLE,
        StorageClientMetrics.NETWORK_PATH_CLOUDPATH,
        StorageErrorTypeMapper.STATUS_UNAVAILABLE);
    assertServerUnreached(
        "cp reached via header upload id",
        cloudPathAttrs,
        headerWithUploadId,
        new Metadata(),
        Status.UNAVAILABLE,
        null,
        null);
    assertServerUnreached(
        "cp reached via trailer upload id",
        cloudPathAttrs,
        null,
        headerWithUploadId,
        Status.UNAVAILABLE,
        null,
        null);
    assertServerUnreached(
        "cp reached via server stats bin",
        cloudPathAttrs,
        null,
        trailerWithStats,
        Status.UNAVAILABLE,
        null,
        null);
    assertServerUnreached(
        "cp reached via gfe service time header",
        cloudPathAttrs,
        headerWithGfeTime,
        new Metadata(),
        Status.UNAVAILABLE,
        null,
        null);
    assertServerUnreached(
        "cp reached via gfe service time trailer",
        cloudPathAttrs,
        null,
        headerWithGfeTime,
        Status.UNAVAILABLE,
        null,
        null);
    assertServerUnreached(
        "cp CANCELLED ambiguous abort",
        cloudPathAttrs,
        null,
        new Metadata(),
        Status.CANCELLED,
        null,
        null);
    assertServerUnreached(
        "cp DEADLINE_EXCEEDED ambiguous abort",
        cloudPathAttrs,
        null,
        new Metadata(),
        Status.DEADLINE_EXCEEDED,
        null,
        null);
    assertServerUnreached(
        "cp TIMEOUT ambiguous abort",
        cloudPathAttrs,
        null,
        new Metadata(),
        Status.UNAVAILABLE.withCause(new TimeoutException("timed out")),
        null,
        null);
  }

  @Test
  public void interceptCall_networkIo_debugDisabled_doesNotAttachStreamTracer() {
    TestClientCall<Void, Void> standardCall = new TestClientCall<>(Attributes.EMPTY);
    TestChannel standardChannel = new TestChannel(standardCall);
    interceptor
        .interceptCall(READ_OBJECT_METHOD, CallOptions.DEFAULT, standardChannel)
        .start(new TestListener<>(), new Metadata());
    standardCall.close(Status.OK, new Metadata());

    assertThat(standardChannel.lastCallOptions.getStreamTracerFactories()).isEmpty();
    assertThat(findMetric(StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_NETWORK_IO)).isNull();
    assertThat(findMetric(StorageClientMetrics.METRIC_RPC_CLIENT_CALL_DURATION)).isNotNull();
  }

  @Test
  public void interceptCall_networkIo_debugEnabled_accumulatesWireBytesWithinAndAcrossStreams()
      throws Exception {
    StorageGrpcMetricsInterceptor debugInterceptor = createDebugInterceptor();
    Attributes directPathAttrs =
        Attributes.newBuilder()
            .set(
                Grpc.TRANSPORT_ATTR_REMOTE_ADDR,
                new InetSocketAddress(InetAddress.getByName("34.126.1.2"), 443))
            .build();
    TestClientCall<Void, Void> testCall = new TestClientCall<>(directPathAttrs);
    TestChannel testChannel = new TestChannel(testCall);

    debugInterceptor
        .interceptCall(READ_OBJECT_METHOD, CallOptions.DEFAULT, testChannel)
        .start(new TestListener<>(), new Metadata());
    List<ClientStreamTracer.Factory> factories =
        testChannel.lastCallOptions.getStreamTracerFactories();
    assertThat(factories).hasSize(1);
    ClientStreamTracer.StreamInfo streamInfo = ClientStreamTracer.StreamInfo.newBuilder().build();
    ClientStreamTracer stream1 = factories.get(0).newClientStreamTracer(streamInfo, new Metadata());
    stream1.streamCreated(directPathAttrs, new Metadata());
    stream1.outboundWireSize(128L);
    stream1.outboundWireSize(64L);
    stream1.outboundWireSize(0L);
    stream1.outboundWireSize(-10L);
    stream1.inboundWireSize(512L);
    stream1.inboundWireSize(256L);
    stream1.inboundWireSize(0L);
    stream1.inboundWireSize(-10L);
    stream1.streamClosed(Status.OK);
    ClientStreamTracer stream2 = factories.get(0).newClientStreamTracer(streamInfo, new Metadata());
    stream2.streamCreated(directPathAttrs, new Metadata());
    stream2.outboundWireSize(256L);
    stream2.inboundWireSize(1024L);
    stream2.streamClosed(Status.OK);
    testCall.close(Status.OK, new Metadata());

    io.opentelemetry.api.common.Attributes transmitAttrs =
        networkIoAttrs(
            StorageClientMetrics.NETWORK_PATH_DIRECTPATH,
            StorageClientMetrics.NETWORK_IO_DIRECTION_TRANSMIT);
    io.opentelemetry.api.common.Attributes receiveAttrs =
        networkIoAttrs(
            StorageClientMetrics.NETWORK_PATH_DIRECTPATH,
            StorageClientMetrics.NETWORK_IO_DIRECTION_RECEIVE);
    assertThat(networkIoPointsByAttributes())
        .containsExactly(transmitAttrs, 448L, receiveAttrs, 1792L);
  }

  @Test
  public void interceptCall_networkIo_zeroByteStream_skipsRecording() {
    StorageGrpcMetricsInterceptor debugInterceptor = createDebugInterceptor();
    TestClientCall<Void, Void> zeroCall = new TestClientCall<>(Attributes.EMPTY);
    TestChannel zeroChannel = new TestChannel(zeroCall);
    debugInterceptor
        .interceptCall(READ_OBJECT_METHOD, CallOptions.DEFAULT, zeroChannel)
        .start(new TestListener<>(), new Metadata());
    ClientStreamTracer zeroStream =
        zeroChannel
            .lastCallOptions
            .getStreamTracerFactories()
            .get(0)
            .newClientStreamTracer(
                ClientStreamTracer.StreamInfo.newBuilder().build(), new Metadata());
    zeroStream.streamCreated(Attributes.EMPTY, new Metadata());
    zeroStream.streamClosed(Status.UNAVAILABLE);
    zeroCall.close(Status.UNAVAILABLE, new Metadata());

    assertThat(findMetric(StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_NETWORK_IO)).isNull();
    assertThat(findMetric(StorageClientMetrics.METRIC_RPC_CLIENT_CALL_DURATION)).isNotNull();
  }

  @Test
  public void interceptCall_networkIo_meterThrowsInStreamClosed_doesNotAbortClose() {
    LongCounter throwingCounter = Mockito.mock(LongCounter.class);
    Mockito.doThrow(new RuntimeException("meter failure"))
        .when(throwingCounter)
        .add(Mockito.anyLong(), Mockito.any(), Mockito.any());
    LongCounterBuilder networkIoBuilder =
        Mockito.mock(LongCounterBuilder.class, Mockito.RETURNS_SELF);
    Mockito.when(networkIoBuilder.build()).thenReturn(throwingCounter);

    AtomicLong activeCount = new AtomicLong();
    LongUpDownCounter activeCounter = Mockito.mock(LongUpDownCounter.class);
    Mockito.doAnswer(inv -> activeCount.addAndGet(inv.getArgument(0)))
        .when(activeCounter)
        .add(Mockito.anyLong(), Mockito.any(), Mockito.any());
    LongUpDownCounterBuilder activeBuilder =
        Mockito.mock(LongUpDownCounterBuilder.class, Mockito.RETURNS_SELF);
    Mockito.when(activeBuilder.build()).thenReturn(activeCounter);

    Meter mockMeter = Mockito.mock(Meter.class, Mockito.RETURNS_DEEP_STUBS);
    Mockito.when(
            mockMeter.counterBuilder(StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_NETWORK_IO))
        .thenReturn(networkIoBuilder);
    Mockito.when(
            mockMeter.upDownCounterBuilder(
                StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_REQUEST_ACTIVE))
        .thenReturn(activeBuilder);
    MeterBuilder mockMeterBuilder = Mockito.mock(MeterBuilder.class, Mockito.RETURNS_SELF);
    Mockito.when(mockMeterBuilder.build()).thenReturn(mockMeter);
    MeterProvider mockMeterProvider = Mockito.mock(MeterProvider.class);
    Mockito.when(mockMeterProvider.meterBuilder(Mockito.anyString())).thenReturn(mockMeterBuilder);

    StorageGrpcMetricsInterceptor throwingInterceptor =
        new StorageGrpcMetricsInterceptor(
            StorageClientMetrics.create(mockMeterProvider, true, true), clock);
    TestClientCall<Void, Void> testCall = new TestClientCall<>(Attributes.EMPTY);
    TestChannel testChannel = new TestChannel(testCall);
    TestListener<Void> listener = new TestListener<>();
    throwingInterceptor
        .interceptCall(READ_OBJECT_METHOD, CallOptions.DEFAULT, testChannel)
        .start(listener, new Metadata());
    assertThat(activeCount.get()).isEqualTo(1L);

    ClientStreamTracer tracer =
        testChannel
            .lastCallOptions
            .getStreamTracerFactories()
            .get(0)
            .newClientStreamTracer(
                ClientStreamTracer.StreamInfo.newBuilder().build(), new Metadata());
    tracer.streamCreated(Attributes.EMPTY, new Metadata());
    tracer.outboundWireSize(128L);
    tracer.streamClosed(Status.OK);
    testCall.close(Status.OK, new Metadata());

    assertThat(listener.closed).isTrue();
    assertThat(activeCount.get()).isEqualTo(0L);
  }

  @Test
  public void interceptCall_watchdogTimeout_standardTier_tagsTimeoutAndOmitsStall()
      throws Exception {
    Attributes cloudPathAttrs = cloudPathAttrs();
    TestClientCall<Void, Void> stdCall = new TestClientCall<>(cloudPathAttrs);
    interceptor
        .interceptCall(READ_OBJECT_METHOD, CallOptions.DEFAULT, new TestChannel(stdCall))
        .start(
            new ClientCall.Listener<Void>() {
              @Override
              public void onClose(Status status, Metadata trailers) {
                StorageMetricsContext.notifyWatchdogResult(true);
              }
            },
            new Metadata());
    stdCall.close(Status.CANCELLED, new Metadata());
    assertThat(findMetric(StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_STALL_DURATION)).isNull();
    assertThat(findMetric(StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_SERVER_UNREACHED))
        .isNull();
    HistogramPointData stdRpcPoint = rpcCallDurationPoint();
    assertThat(stdRpcPoint.getCount()).isEqualTo(1L);
    assertThat(stdRpcPoint.getAttributes().get(StorageClientMetrics.KEY_ERROR_TYPE))
        .isEqualTo(StorageErrorTypeMapper.STATUS_TIMEOUT);
  }

  @Test
  public void interceptCall_watchdogTimeout_debugMidStream_recordsStallSinceLastMessage()
      throws Exception {
    ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
    try (Watchdog watchdog = Watchdog.createDuration(clock, Duration.ofHours(1), scheduler)) {
      Attributes cloudPathAttrs = cloudPathAttrs();
      StorageGrpcMetricsInterceptor debugInterceptor = createDebugInterceptor();
      TestClientCall<Void, Void> stallCall = new TestClientCall<>(cloudPathAttrs);
      AtomicBoolean observedBeforeReturn = new AtomicBoolean(false);
      ResponseObserver<Void> watched =
          watchdog.watchDuration(
              new ResponseObserver<Void>() {
                @Override
                public void onStart(StreamController controller) {}

                @Override
                public void onResponse(Void response) {}

                @Override
                public void onError(Throwable t) {
                  assertThat(t).isInstanceOf(WatchdogTimeoutException.class);
                  StorageMetricsContext.notifyWatchdogResult(true);
                  // Verify metrics are already recorded before observer unblocks caller thread.
                  assertThat(
                          findMetric(StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_STALL_DURATION))
                      .isNotNull();
                  observedBeforeReturn.set(true);
                }

                @Override
                public void onComplete() {}
              },
              Duration.ofSeconds(1),
              Duration.ofSeconds(2));

      ClientCall<Void, Void> intercepted =
          debugInterceptor.interceptCall(
              READ_OBJECT_METHOD, CallOptions.DEFAULT, new TestChannel(stallCall));
      intercepted.start(
          new ClientCall.Listener<Void>() {
            @Override
            public void onMessage(Void message) {
              // Simulate client queue blocking inside ReadObjectObserver; lastActivityNanos
              // must update after super.onMessage returns so this 1s is excluded from stall.
              clock.advance(1_000_000_000L);
              watched.onResponse(message);
            }

            @Override
            public void onClose(Status status, Metadata trailers) {
              watched.onError(new CancellationException(status.getCode().name()));
            }
          },
          new Metadata());
      watched.onStart(
          new StreamController() {
            @Override
            public void cancel() {
              stallCall.close(Status.CANCELLED, new Metadata());
            }

            @Override
            public void disableAutoInboundFlowControl() {}

            @Override
            public void request(int count) {}
          });

      clock.advance(1_000_000_000L);
      stallCall.deliverMessage(null);
      clock.advance(2_500_000_000L);
      watchdog.run();

      assertThat(observedBeforeReturn.get()).isTrue();
      MetricData stallMetric =
          findMetric(StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_STALL_DURATION);
      assertThat(stallMetric).isNotNull();
      assertThat(stallMetric.getUnit()).isEqualTo("s");
      assertThat(stallMetric.getHistogramData().getPoints()).hasSize(1);
      HistogramPointData stallPoint = stallMetric.getHistogramData().getPoints().iterator().next();
      assertThat(stallPoint.getSum()).isWithin(0.0001).of(2.5);
      assertThat(stallPoint.getAttributes())
          .isEqualTo(
              io.opentelemetry.api.common.Attributes.builder()
                  .put(
                      StorageClientMetrics.KEY_GCP_CLIENT_SERVICE,
                      StorageClientMetrics.SERVICE_STORAGE)
                  .put(StorageClientMetrics.KEY_GCP_CLIENT_VERSION, StorageOptions.version())
                  .put(
                      StorageClientMetrics.KEY_GCP_CLIENT_ARTIFACT,
                      StorageClientMetrics.ARTIFACT_STORAGE)
                  .put(StorageClientMetrics.KEY_RPC_SYSTEM_NAME, "grpc")
                  .put(StorageClientMetrics.KEY_SERVER_ADDRESS, "storage.googleapis.com")
                  .put(StorageClientMetrics.KEY_GCP_STORAGE_OPERATION, "ReadObject")
                  .put(StorageClientMetrics.KEY_RPC_METHOD, "google.storage.v2.Storage/ReadObject")
                  .put(
                      StorageClientMetrics.KEY_NETWORK_PATH,
                      StorageClientMetrics.NETWORK_PATH_CLOUDPATH)
                  .build());

      HistogramPointData rpcPoint = rpcCallDurationPoint();
      assertThat(rpcPoint.getCount()).isEqualTo(1L);
      assertThat(rpcPoint.getSum()).isWithin(0.0001).of(4.5);
      assertThat(rpcPoint.getAttributes().get(StorageClientMetrics.KEY_RPC_RESPONSE_STATUS_CODE))
          .isEqualTo("CANCELLED");
      assertThat(rpcPoint.getAttributes().get(StorageClientMetrics.KEY_ERROR_TYPE))
          .isEqualTo(StorageErrorTypeMapper.STATUS_TIMEOUT);
      assertThat(findMetric(StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_SERVER_UNREACHED))
          .isNull();
      assertThat(requestActivePoint().getValue()).isEqualTo(0L);
    } finally {
      scheduler.shutdownNow();
    }
  }

  @Test
  public void interceptCall_nonWatchdogCancelled_tagsCancelledAndOmitsStall() throws Exception {
    StorageGrpcMetricsInterceptor debugInterceptor = createDebugInterceptor();
    TestClientCall<Void, Void> cancelCall = new TestClientCall<>(cloudPathAttrs());
    debugInterceptor
        .interceptCall(READ_OBJECT_METHOD, CallOptions.DEFAULT, new TestChannel(cancelCall))
        .start(new TestListener<>(), new Metadata());
    cancelCall.close(Status.CANCELLED, new Metadata());

    assertThat(findMetric(StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_STALL_DURATION)).isNull();
    HistogramPointData rpcPoint = rpcCallDurationPoint();
    assertThat(rpcPoint.getAttributes().get(StorageClientMetrics.KEY_ERROR_TYPE))
        .isEqualTo(StorageErrorTypeMapper.STATUS_CANCELLED);
    assertThat(requestActivePoint().getValue()).isEqualTo(0L);
  }

  @Test
  public void interceptCall_serverStreamingNonWatchdogCancelled_recordsBeforeObserverUnblocks()
      throws Exception {
    StorageGrpcMetricsInterceptor debugInterceptor = createDebugInterceptor();
    TestClientCall<Void, Void> cancelCall = new TestClientCall<>(cloudPathAttrs());
    AtomicBoolean recordedBeforeObserverUnblocks = new AtomicBoolean(false);
    debugInterceptor
        .interceptCall(READ_OBJECT_METHOD, CallOptions.DEFAULT, new TestChannel(cancelCall))
        .start(
            new ClientCall.Listener<Void>() {
              @Override
              public void onClose(Status status, Metadata trailers) {
                StorageMetricsContext.notifyWatchdogResult(false);
                HistogramPointData rpcPoint = rpcCallDurationPoint();
                assertThat(rpcPoint.getAttributes().get(StorageClientMetrics.KEY_ERROR_TYPE))
                    .isEqualTo(StorageErrorTypeMapper.STATUS_CANCELLED);
                assertThat(requestActivePoint().getValue()).isEqualTo(0L);
                recordedBeforeObserverUnblocks.set(true);
              }
            },
            new Metadata());
    cancelCall.close(Status.CANCELLED, new Metadata());

    assertThat(recordedBeforeObserverUnblocks.get()).isTrue();
    assertThat(findMetric(StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_STALL_DURATION)).isNull();
    assertThat(rpcCallDurationPoint().getAttributes().get(StorageClientMetrics.KEY_ERROR_TYPE))
        .isEqualTo(StorageErrorTypeMapper.STATUS_CANCELLED);
    assertThat(requestActivePoint().getValue()).isEqualTo(0L);
  }

  @Test
  public void
      interceptCall_nonStreamingCancelled_recordsBeforeSuperOnCloseAndIgnoresWatchdogSignal()
          throws Exception {
    StorageGrpcMetricsInterceptor debugInterceptor = createDebugInterceptor();
    TestClientCall<Void, Void> unaryCall = new TestClientCall<>(cloudPathAttrs());
    AtomicBoolean recordedBeforeSuperOnClose = new AtomicBoolean(false);
    debugInterceptor
        .interceptCall(GET_OBJECT_METHOD, CallOptions.DEFAULT, new TestChannel(unaryCall))
        .start(
            new ClientCall.Listener<Void>() {
              @Override
              public void onClose(Status status, Metadata trailers) {
                HistogramPointData rpcPoint = rpcCallDurationPoint();
                assertThat(rpcPoint.getAttributes().get(StorageClientMetrics.KEY_ERROR_TYPE))
                    .isEqualTo(StorageErrorTypeMapper.STATUS_CANCELLED);
                assertThat(requestActivePoint().getValue()).isEqualTo(0L);
                recordedBeforeSuperOnClose.set(true);
                // Non-streaming calls do not enter a watchdog scope, so signals are ignored.
                StorageMetricsContext.notifyWatchdogResult(true);
              }
            },
            new Metadata());
    unaryCall.close(Status.CANCELLED, new Metadata());

    assertThat(recordedBeforeSuperOnClose.get()).isTrue();
    assertThat(findMetric(StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_STALL_DURATION)).isNull();
    assertThat(rpcCallDurationPoint().getAttributes().get(StorageClientMetrics.KEY_ERROR_TYPE))
        .isEqualTo(StorageErrorTypeMapper.STATUS_CANCELLED);
    assertThat(requestActivePoint().getValue()).isEqualTo(0L);
  }

  @Test
  public void interceptCall_nonCancelledClose_recordsBeforeSuperOnCloseAndIgnoresWatchdogSignal()
      throws Exception {
    StorageGrpcMetricsInterceptor debugInterceptor = createDebugInterceptor();
    TestClientCall<Void, Void> failedCall = new TestClientCall<>(cloudPathAttrs());
    AtomicBoolean recordedBeforeSuperOnClose = new AtomicBoolean(false);
    debugInterceptor
        .interceptCall(READ_OBJECT_METHOD, CallOptions.DEFAULT, new TestChannel(failedCall))
        .start(
            new ClientCall.Listener<Void>() {
              @Override
              public void onClose(Status status, Metadata trailers) {
                HistogramPointData rpcPoint = rpcCallDurationPoint();
                assertThat(rpcPoint.getAttributes().get(StorageClientMetrics.KEY_ERROR_TYPE))
                    .isEqualTo(StorageErrorTypeMapper.STATUS_UNAVAILABLE);
                assertThat(requestActivePoint().getValue()).isEqualTo(0L);
                recordedBeforeSuperOnClose.set(true);
                StorageMetricsContext.notifyWatchdogResult(true);
              }
            },
            new Metadata());
    failedCall.close(Status.UNAVAILABLE, new Metadata());

    assertThat(recordedBeforeSuperOnClose.get()).isTrue();
    assertThat(findMetric(StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_STALL_DURATION)).isNull();
    assertThat(rpcCallDurationPoint().getAttributes().get(StorageClientMetrics.KEY_ERROR_TYPE))
        .isEqualTo(StorageErrorTypeMapper.STATUS_UNAVAILABLE);
    assertThat(requestActivePoint().getValue()).isEqualTo(0L);
  }

  @Test
  public void
      interceptCall_watchdogCallbackMeterThrows_completesListenerAndRethrowsAfterSuperOnClose()
          throws Exception {
    DoubleHistogram throwingHist = Mockito.mock(DoubleHistogram.class);
    Mockito.doThrow(new IllegalStateException("meter boom"))
        .when(throwingHist)
        .record(Mockito.anyDouble(), Mockito.any(), Mockito.any());
    StorageGrpcMetricsInterceptor throwingInterceptor =
        new StorageGrpcMetricsInterceptor(metricsWithHistogram(throwingHist), clock);
    TestClientCall<Void, Void> stallCall = new TestClientCall<>(cloudPathAttrs());
    AtomicBoolean listenerCompleted = new AtomicBoolean(false);
    throwingInterceptor
        .interceptCall(READ_OBJECT_METHOD, CallOptions.DEFAULT, new TestChannel(stallCall))
        .start(
            new ClientCall.Listener<Void>() {
              @Override
              public void onClose(Status status, Metadata trailers) {
                StorageMetricsContext.notifyWatchdogResult(true);
                // Must still reach post-notification work (open.setException / queue.offer).
                listenerCompleted.set(true);
              }
            },
            new Metadata());

    IllegalStateException thrown =
        assertThrows(
            IllegalStateException.class, () -> stallCall.close(Status.CANCELLED, new Metadata()));
    assertThat(thrown).hasMessageThat().isEqualTo("meter boom");
    assertThat(listenerCompleted.get()).isTrue();
    Mockito.verify(throwingHist).record(Mockito.anyDouble(), Mockito.any(), Mockito.any());
  }

  @Test
  public void interceptCall_watchdogTimeout_debugBeforeFirstMessage_recordsStallFromStartTime()
      throws Exception {
    StorageGrpcMetricsInterceptor debugInterceptor = createDebugInterceptor();
    TestClientCall<Void, Void> stallCall = new TestClientCall<>(cloudPathAttrs());
    debugInterceptor
        .interceptCall(READ_OBJECT_METHOD, CallOptions.DEFAULT, new TestChannel(stallCall))
        .start(
            new ClientCall.Listener<Void>() {
              @Override
              public void onClose(Status status, Metadata trailers) {
                StorageMetricsContext.notifyWatchdogResult(true);
              }
            },
            new Metadata());
    clock.advance(2_250_000_000L);
    stallCall.close(Status.CANCELLED, new Metadata());

    MetricData stallMetric =
        findMetric(StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_STALL_DURATION);
    assertThat(stallMetric).isNotNull();
    assertThat(stallMetric.getHistogramData().getPoints()).hasSize(1);
    HistogramPointData stallPoint = stallMetric.getHistogramData().getPoints().iterator().next();
    assertThat(stallPoint.getCount()).isEqualTo(1L);
    assertThat(stallPoint.getSum()).isWithin(0.0001).of(2.25);
    assertThat(rpcCallDurationPoint().getAttributes().get(StorageClientMetrics.KEY_ERROR_TYPE))
        .isEqualTo(StorageErrorTypeMapper.STATUS_TIMEOUT);
    assertThat(requestActivePoint().getValue()).isEqualTo(0L);
  }

  @Test
  public void interceptCall_networkIo_attributesBytesPerStreamAcrossDirectPathAndCloudPath()
      throws Exception {
    StorageGrpcMetricsInterceptor debugInterceptor = createDebugInterceptor();
    Attributes cloudPathAttrs = cloudPathAttrs();
    Attributes directPathAttrs =
        Attributes.newBuilder()
            .set(
                Grpc.TRANSPORT_ATTR_REMOTE_ADDR,
                new InetSocketAddress(InetAddress.getByName("34.126.1.2"), 443))
            .build();
    // Call attributes differ from cloudStream's transportAttrs to prove per-stream attribution.
    TestClientCall<Void, Void> testCall = new TestClientCall<>(directPathAttrs);
    TestChannel testChannel = new TestChannel(testCall);
    debugInterceptor
        .interceptCall(READ_OBJECT_METHOD, CallOptions.DEFAULT, testChannel)
        .start(new TestListener<>(), new Metadata());
    ClientStreamTracer.Factory factory =
        testChannel.lastCallOptions.getStreamTracerFactories().get(0);
    ClientStreamTracer.StreamInfo streamInfo = ClientStreamTracer.StreamInfo.newBuilder().build();

    ClientStreamTracer cloudStream = factory.newClientStreamTracer(streamInfo, new Metadata());
    cloudStream.streamCreated(cloudPathAttrs, new Metadata());
    cloudStream.outboundWireSize(100L);
    cloudStream.inboundWireSize(200L);
    cloudStream.streamClosed(Status.UNAVAILABLE);

    ClientStreamTracer directStream = factory.newClientStreamTracer(streamInfo, new Metadata());
    directStream.streamCreated(directPathAttrs, new Metadata());
    directStream.outboundWireSize(300L);
    directStream.inboundWireSize(400L);
    directStream.streamClosed(Status.OK);

    ClientStreamTracer lateStream = factory.newClientStreamTracer(streamInfo, new Metadata());
    lateStream.streamCreated(cloudPathAttrs, new Metadata());
    lateStream.outboundWireSize(50L);
    lateStream.inboundWireSize(75L);

    io.opentelemetry.api.common.Attributes cloudTransmit =
        networkIoAttrs(
            StorageClientMetrics.NETWORK_PATH_CLOUDPATH,
            StorageClientMetrics.NETWORK_IO_DIRECTION_TRANSMIT);
    io.opentelemetry.api.common.Attributes cloudReceive =
        networkIoAttrs(
            StorageClientMetrics.NETWORK_PATH_CLOUDPATH,
            StorageClientMetrics.NETWORK_IO_DIRECTION_RECEIVE);
    io.opentelemetry.api.common.Attributes directTransmit =
        networkIoAttrs(
            StorageClientMetrics.NETWORK_PATH_DIRECTPATH,
            StorageClientMetrics.NETWORK_IO_DIRECTION_TRANSMIT);
    io.opentelemetry.api.common.Attributes directReceive =
        networkIoAttrs(
            StorageClientMetrics.NETWORK_PATH_DIRECTPATH,
            StorageClientMetrics.NETWORK_IO_DIRECTION_RECEIVE);

    // Bytes are flushed per stream on streamClosed before onClose runs.
    Map<io.opentelemetry.api.common.Attributes, Long> beforeClosePoints =
        networkIoPointsByAttributes();
    assertThat(beforeClosePoints)
        .containsExactly(
            cloudTransmit, 100L, cloudReceive, 200L, directTransmit, 300L, directReceive, 400L);

    // Closing the call must not flush lateStream prematurely; it flushes on its own streamClosed.
    testCall.close(Status.OK, new Metadata());
    assertThat(networkIoPointsByAttributes()).containsExactlyEntriesIn(beforeClosePoints);

    lateStream.streamClosed(Status.OK);
    assertThat(networkIoPointsByAttributes())
        .containsExactly(
            cloudTransmit, 150L, cloudReceive, 275L, directTransmit, 300L, directReceive, 400L);
  }

  @Test
  public void interceptCall_requestActive_balancesWhenStartThrows() {
    StorageGrpcMetricsInterceptor debugInterceptor = createDebugInterceptor();
    IllegalStateException failure = new IllegalStateException("start failed");
    Channel throwingChannel = Mockito.mock(Channel.class);
    @SuppressWarnings("unchecked")
    ClientCall<Void, Void> throwingCall = Mockito.mock(ClientCall.class);
    Mockito.doThrow(failure).when(throwingCall).start(Mockito.any(), Mockito.any());
    Mockito.when(throwingChannel.newCall(Mockito.eq(READ_OBJECT_METHOD), Mockito.any()))
        .thenReturn(throwingCall);
    ClientCall<Void, Void> wrapped =
        debugInterceptor.interceptCall(READ_OBJECT_METHOD, CallOptions.DEFAULT, throwingChannel);

    IllegalStateException thrown =
        assertThrows(
            IllegalStateException.class, () -> wrapped.start(new TestListener<>(), new Metadata()));

    assertThat(thrown).isSameInstanceAs(failure);
    assertThat(requestActivePoint().getValue()).isEqualTo(0L);
  }

  @Test
  public void interceptCall_requestActive_releasesOnceWhenClosedInlineBeforeStartThrows() {
    StorageGrpcMetricsInterceptor debugInterceptor = createDebugInterceptor();
    IllegalStateException failure = new IllegalStateException("start failed after close");
    Channel throwingChannel = Mockito.mock(Channel.class);
    @SuppressWarnings("unchecked")
    ClientCall<Void, Void> throwingCall = Mockito.mock(ClientCall.class);
    Mockito.when(throwingCall.getAttributes()).thenReturn(Attributes.EMPTY);
    Mockito.doAnswer(
            invocation -> {
              ClientCall.Listener<Void> listener = invocation.getArgument(0);
              listener.onClose(Status.UNAVAILABLE, new Metadata());
              throw failure;
            })
        .when(throwingCall)
        .start(Mockito.any(), Mockito.any());
    Mockito.when(throwingChannel.newCall(Mockito.eq(READ_OBJECT_METHOD), Mockito.any()))
        .thenReturn(throwingCall);
    ClientCall<Void, Void> wrapped =
        debugInterceptor.interceptCall(READ_OBJECT_METHOD, CallOptions.DEFAULT, throwingChannel);

    IllegalStateException thrown =
        assertThrows(
            IllegalStateException.class, () -> wrapped.start(new TestListener<>(), new Metadata()));

    assertThat(thrown).isSameInstanceAs(failure);
    assertThat(requestActivePoint().getValue()).isEqualTo(0L);
  }

  @Test
  public void interceptCall_withStorageMetricsContext_feedsDetectedNetworkPathToAttempts()
      throws Exception {
    StorageMetricsContext metricsContext = metrics.createContext("CustomOperation");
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
    clock.advance(150_000_000L);
    testCall.deliverMessage(null);
    testCall.close(Status.OK, new Metadata());

    metricsContext.recordAttemptSuccess(metrics);

    MetricData rpcDurationData = findMetric(StorageClientMetrics.METRIC_RPC_CLIENT_CALL_DURATION);
    assertThat(rpcDurationData).isNotNull();
    assertThat(rpcDurationData.getHistogramData().getPoints()).hasSize(1);
    HistogramPointData durationPoint =
        rpcDurationData.getHistogramData().getPoints().iterator().next();
    assertThat(durationPoint.getAttributes().get(StorageClientMetrics.KEY_NETWORK_PATH))
        .isEqualTo(StorageClientMetrics.NETWORK_PATH_DIRECTPATH);

    MetricData ttfbData = findMetric(StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_TTFB);
    assertThat(ttfbData).isNotNull();
    assertThat(ttfbData.getHistogramData().getPoints()).hasSize(1);
    HistogramPointData ttfbPoint = ttfbData.getHistogramData().getPoints().iterator().next();
    assertThat(ttfbPoint.getSum()).isWithin(1e-6).of(0.15);
    assertThat(ttfbPoint.getAttributes().get(StorageClientMetrics.KEY_GCP_STORAGE_OPERATION))
        .isEqualTo("CustomOperation");
    assertThat(ttfbPoint.getAttributes().get(StorageClientMetrics.KEY_NETWORK_PATH))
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
  public void interceptCall_withoutStorageMetricsContext_asyncCallbacksUseCallerContext()
      throws Exception {
    ContextKey<String> testKey = ContextKey.named("caller-trace-key");
    Context callerContext = Context.root().with(testKey, "caller-trace-value");
    Context callbackThreadContext = Context.root().with(testKey, "callback-thread-value");

    List<Context> recordedContexts = Collections.synchronizedList(new ArrayList<>());
    DoubleHistogram mockHistogram = Mockito.mock(DoubleHistogram.class);
    Mockito.doAnswer(
            invocation -> {
              recordedContexts.add(invocation.getArgument(2));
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
                testCall.deliverMessage(null);
                testCall.close(Status.OK, new Metadata());
              } finally {
                latch.countDown();
              }
            });
    asyncCallbackThread.start();
    assertThat(latch.await(5, TimeUnit.SECONDS)).isTrue();

    assertThat(recordedContexts).hasSize(2);
    for (Context ctx : recordedContexts) {
      assertThat(ctx).isSameInstanceAs(callerContext);
      assertThat(ctx.get(testKey)).isEqualTo("caller-trace-value");
    }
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
            if (ctx == null) {
              ctx = StorageMetricsContext.fromContext(Context.current());
            }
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

  @Test
  public void fakeServer_readAllBytes_recordsNetworkIoEndToEnd() throws Exception {
    try (FakeServer fakeServer = FakeServer.of(fakeService());
        Storage storage =
            fakeServer.getGrpcStorageOptions().toBuilder()
                .setEnableGrpcClientMetrics(false)
                .setEnableOtelMetrics(true)
                .setEnableOtelDebugMetrics(true)
                .setMeterProvider(meterProvider)
                .build()
                .getService()) {
      assertThat(storage.readAllBytes(BlobId.of("my-bucket", "my-obj")))
          .isEqualTo("hello".getBytes(StandardCharsets.UTF_8));
    }

    Map<io.opentelemetry.api.common.Attributes, Long> pointsByAttrs = networkIoPointsByAttributes();
    io.opentelemetry.api.common.Attributes expectedTransmit =
        networkIoAttrs(
            "127.0.0.1",
            StorageClientMetrics.NETWORK_PATH_CLOUDPATH,
            StorageClientMetrics.NETWORK_IO_DIRECTION_TRANSMIT);
    io.opentelemetry.api.common.Attributes expectedReceive =
        networkIoAttrs(
            "127.0.0.1",
            StorageClientMetrics.NETWORK_PATH_CLOUDPATH,
            StorageClientMetrics.NETWORK_IO_DIRECTION_RECEIVE);
    assertThat(pointsByAttrs.keySet()).containsExactly(expectedTransmit, expectedReceive);
    assertThat(pointsByAttrs.get(expectedTransmit)).isGreaterThan(0L);
    assertThat(pointsByAttrs.get(expectedReceive)).isGreaterThan(0L);
  }

  private Map<io.opentelemetry.api.common.Attributes, Long> networkIoPointsByAttributes() {
    MetricData metricData = findMetric(StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_NETWORK_IO);
    assertThat(metricData).isNotNull();
    assertThat(metricData.getUnit()).isEqualTo("By");
    return metricData.getLongSumData().getPoints().stream()
        .collect(Collectors.toMap(LongPointData::getAttributes, LongPointData::getValue));
  }

  private static io.opentelemetry.api.common.Attributes networkIoAttrs(
      String networkPath, String direction) {
    return networkIoAttrs("storage.googleapis.com", networkPath, direction);
  }

  private static io.opentelemetry.api.common.Attributes networkIoAttrs(
      String serverAddress, String networkPath, String direction) {
    return io.opentelemetry.api.common.Attributes.builder()
        .put(StorageClientMetrics.KEY_GCP_CLIENT_SERVICE, StorageClientMetrics.SERVICE_STORAGE)
        .put(StorageClientMetrics.KEY_GCP_CLIENT_VERSION, StorageOptions.version())
        .put(StorageClientMetrics.KEY_GCP_CLIENT_ARTIFACT, StorageClientMetrics.ARTIFACT_STORAGE)
        .put(StorageClientMetrics.KEY_RPC_SYSTEM_NAME, "grpc")
        .put(StorageClientMetrics.KEY_SERVER_ADDRESS, serverAddress)
        .put(StorageClientMetrics.KEY_NETWORK_PATH, networkPath)
        .put(StorageClientMetrics.KEY_NETWORK_IO_DIRECTION, direction)
        .build();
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

    MetricData ttfbData = findMetric(StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_TTFB);
    assertThat(ttfbData).isNotNull();
    assertThat(ttfbData.getHistogramData().getPoints()).hasSize(1);
    HistogramPointData ttfbPoint = ttfbData.getHistogramData().getPoints().iterator().next();
    assertThat(ttfbPoint.getCount()).isEqualTo(1L);
    assertThat(ttfbPoint.getAttributes().get(StorageClientMetrics.KEY_GCP_STORAGE_OPERATION))
        .isEqualTo(opName);
    assertThat(ttfbPoint.getAttributes().get(StorageClientMetrics.KEY_RPC_SYSTEM_NAME))
        .isEqualTo("grpc");
    assertThat(ttfbPoint.getAttributes().get(StorageClientMetrics.KEY_NETWORK_PATH))
        .isEqualTo(StorageClientMetrics.NETWORK_PATH_CLOUDPATH);
    assertThat(ttfbPoint.getAttributes().get(StorageClientMetrics.KEY_SERVER_ADDRESS))
        .isEqualTo("127.0.0.1");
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
    return findMetric(reader, name);
  }

  private static @Nullable MetricData findMetric(InMemoryMetricReader metricReader, String name) {
    return metricReader.collectAllMetrics().stream()
        .filter(m -> m.getName().equals(name))
        .findFirst()
        .orElse(null);
  }

  private void assertServerUnreached(
      String label,
      Attributes attrs,
      @Nullable Metadata headers,
      Metadata trailers,
      Status status,
      @Nullable String expectedNetworkPath,
      @Nullable String expectedErrorType) {
    InMemoryMetricReader caseReader = InMemoryMetricReader.create();
    try (SdkMeterProvider caseProvider =
        SdkMeterProvider.builder().registerMetricReader(caseReader).build()) {
      StorageClientMetrics caseMetrics =
          StorageOptions.grpc()
              .setProjectId("test-project")
              .setCredentials(NoCredentials.getInstance())
              .setEnableGrpcClientMetrics(false)
              .setEnableOtelMetrics(true)
              .setMeterProvider(caseProvider)
              .build()
              .getStorageClientMetrics();
      TestClientCall<Void, Void> testCall = new TestClientCall<>(attrs);
      new StorageGrpcMetricsInterceptor(caseMetrics, clock)
          .interceptCall(READ_OBJECT_METHOD, CallOptions.DEFAULT, new TestChannel(testCall))
          .start(new TestListener<>(), new Metadata());
      if (headers != null) {
        testCall.receiveHeaders(headers);
      }
      testCall.close(status, trailers);

      MetricData unreached =
          findMetric(caseReader, StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_SERVER_UNREACHED);
      if (expectedErrorType == null) {
        assertWithMessage(label).that(unreached).isNull();
        return;
      }
      assertWithMessage(label).that(unreached).isNotNull();
      assertWithMessage(label).that(unreached.getUnit()).isEqualTo("{request}");
      assertWithMessage(label).that(unreached.getLongSumData().getPoints()).hasSize(1);
      LongPointData point = unreached.getLongSumData().getPoints().iterator().next();
      assertWithMessage(label).that(point.getValue()).isEqualTo(1L);
      assertWithMessage(label)
          .that(point.getAttributes())
          .isEqualTo(
              io.opentelemetry.api.common.Attributes.builder()
                  .put(
                      StorageClientMetrics.KEY_GCP_CLIENT_SERVICE,
                      StorageClientMetrics.SERVICE_STORAGE)
                  .put(StorageClientMetrics.KEY_GCP_CLIENT_VERSION, StorageOptions.version())
                  .put(
                      StorageClientMetrics.KEY_GCP_CLIENT_ARTIFACT,
                      StorageClientMetrics.ARTIFACT_STORAGE)
                  .put(StorageClientMetrics.KEY_RPC_SYSTEM_NAME, "grpc")
                  .put(StorageClientMetrics.KEY_SERVER_ADDRESS, "storage.googleapis.com")
                  .put(StorageClientMetrics.KEY_GCP_STORAGE_OPERATION, "ReadObject")
                  .put(StorageClientMetrics.KEY_NETWORK_PATH, expectedNetworkPath)
                  .put(StorageClientMetrics.KEY_ERROR_TYPE, expectedErrorType)
                  .build());
    }
  }

  private StorageGrpcMetricsInterceptor createDebugInterceptor() {
    StorageClientMetrics debugMetrics =
        StorageOptions.grpc()
            .setProjectId("test-project")
            .setCredentials(NoCredentials.getInstance())
            .setEnableGrpcClientMetrics(false)
            .setEnableOtelMetrics(true)
            .setEnableOtelDebugMetrics(true)
            .setMeterProvider(meterProvider)
            .build()
            .getStorageClientMetrics();
    return new StorageGrpcMetricsInterceptor(debugMetrics, clock);
  }

  private LongPointData requestActivePoint() {
    MetricData metric = findMetric(StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_REQUEST_ACTIVE);
    assertThat(metric).isNotNull();
    assertThat(metric.getLongSumData().getPoints()).hasSize(1);
    return metric.getLongSumData().getPoints().iterator().next();
  }

  private HistogramPointData rpcCallDurationPoint() {
    MetricData metric = findMetric(StorageClientMetrics.METRIC_RPC_CLIENT_CALL_DURATION);
    assertThat(metric).isNotNull();
    assertThat(metric.getHistogramData().getPoints()).hasSize(1);
    HistogramPointData point = metric.getHistogramData().getPoints().iterator().next();
    assertThat(point.getCount()).isEqualTo(1L);
    return point;
  }

  private HistogramPointData serverDurationPoint() {
    MetricData metric = findMetric(StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_SERVER_DURATION);
    assertThat(metric).isNotNull();
    assertThat(metric.getUnit()).isEqualTo("s");
    assertThat(metric.getHistogramData().getPoints()).hasSize(1);
    HistogramPointData point = metric.getHistogramData().getPoints().iterator().next();
    assertThat(point.getCount()).isEqualTo(1L);
    return point;
  }

  private static Attributes cloudPathAttrs() throws UnknownHostException {
    return Attributes.newBuilder()
        .set(
            Grpc.TRANSPORT_ATTR_REMOTE_ADDR,
            new InetSocketAddress(InetAddress.getByName("142.250.1.1"), 443))
        .build();
  }
  private static byte[] encodeServerStats(int version, int fieldId, long nanos) {
    return ByteBuffer.allocate(10)
        .order(ByteOrder.LITTLE_ENDIAN)
        .put((byte) version)
        .put((byte) fieldId)
        .putLong(nanos)
        .array();
  }

  private static void closeCallWithServerStats(
      StorageGrpcMetricsInterceptor targetInterceptor, Status status, byte @Nullable [] serverStats)
      throws Exception {
    Attributes directPathAttrs =
        Attributes.newBuilder()
            .set(
                Grpc.TRANSPORT_ATTR_REMOTE_ADDR,
                new InetSocketAddress(InetAddress.getByName("34.126.1.2"), 443))
            .build();
    Metadata trailers = new Metadata();
    if (serverStats != null) {
      trailers.put(StorageGrpcMetricsInterceptor.GRPC_SERVER_STATS_BIN_KEY, serverStats);
    }
    TestClientCall<Void, Void> call = new TestClientCall<>(directPathAttrs);
    targetInterceptor
        .interceptCall(READ_OBJECT_METHOD, CallOptions.DEFAULT, new TestChannel(call))
        .start(new TestListener<>(), new Metadata());
    call.close(status, trailers);
  }

  private static StorageClientMetrics metricsWithHistogram(DoubleHistogram histogram) {
    DoubleHistogramBuilder mockHistBuilder =
        Mockito.mock(DoubleHistogramBuilder.class, Mockito.RETURNS_SELF);
    Mockito.when(mockHistBuilder.build()).thenReturn(histogram);
    Mockito.when(mockHistBuilder.ofLongs())
        .thenReturn(Mockito.mock(LongHistogramBuilder.class, Mockito.RETURNS_DEEP_STUBS));
    Meter mockMeter = Mockito.mock(Meter.class, Mockito.RETURNS_DEEP_STUBS);
    Mockito.when(mockMeter.histogramBuilder(Mockito.anyString())).thenReturn(mockHistBuilder);
    MeterBuilder mockMeterBuilder = Mockito.mock(MeterBuilder.class, Mockito.RETURNS_SELF);
    Mockito.when(mockMeterBuilder.build()).thenReturn(mockMeter);
    MeterProvider mockMeterProvider = Mockito.mock(MeterProvider.class);
    Mockito.when(mockMeterProvider.meterBuilder(Mockito.anyString())).thenReturn(mockMeterBuilder);
    return StorageOptions.grpc()
        .setProjectId("test-project")
        .setCredentials(NoCredentials.getInstance())
        .setEnableGrpcClientMetrics(false)
        .setEnableOtelMetrics(true)
        .setMeterProvider(mockMeterProvider)
        .build()
        .getStorageClientMetrics();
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

    void deliverMessage(@Nullable RespT message) {
      if (listener != null) {
        listener.onMessage(message);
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
    CallOptions lastCallOptions;

    TestChannel(TestClientCall<?, ?> call) {
      this.call = call;
    }

    @SuppressWarnings("unchecked")
    @Override
    public <RequestT, ResponseT> ClientCall<RequestT, ResponseT> newCall(
        MethodDescriptor<RequestT, ResponseT> methodDescriptor, CallOptions callOptions) {
      this.lastCallOptions = callOptions;
      return (ClientCall<RequestT, ResponseT>) call;
    }

    @Override
    public String authority() {
      return "storage.googleapis.com";
    }
  }

  private static final class TestListener<RespT> extends ClientCall.Listener<RespT> {
    boolean headersReceived = false;
    boolean messageReceived = false;
    boolean closed = false;

    @Override
    public void onHeaders(Metadata headers) {
      headersReceived = true;
    }

    @Override
    public void onMessage(RespT message) {
      messageReceived = true;
    }

    @Override
    public void onClose(Status status, Metadata trailers) {
      closed = true;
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

/*
 * Copyright 2026 Google LLC
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.google.cloud.bigtable.data.v2.internal.csm;

import static com.google.common.truth.Truth.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.withSettings;

import com.google.api.gax.tracing.ApiTracer;
import com.google.api.gax.tracing.ApiTracerFactory;
import com.google.api.gax.tracing.ApiTracerFactory.OperationType;
import com.google.api.gax.tracing.BaseApiTracerFactory;
import com.google.api.gax.tracing.SpanName;
import com.google.bigtable.v2.SessionReadRowRequest;
import com.google.bigtable.v2.VirtualRpcResponse;
import com.google.cloud.bigtable.data.v2.internal.api.InstanceName;
import com.google.cloud.bigtable.data.v2.internal.csm.NoopMetrics.NoopVrpcTracer;
import com.google.cloud.bigtable.data.v2.internal.csm.attributes.ClientInfo;
import com.google.cloud.bigtable.data.v2.internal.csm.attributes.TransportInfo;
import com.google.cloud.bigtable.data.v2.internal.csm.metrics.ClientTransportLatency;
import com.google.cloud.bigtable.data.v2.internal.csm.metrics.TableApplicationBlockingLatency;
import com.google.cloud.bigtable.data.v2.internal.csm.metrics.TableAttemptLatency;
import com.google.cloud.bigtable.data.v2.internal.csm.metrics.TableAttemptLatency2;
import com.google.cloud.bigtable.data.v2.internal.csm.metrics.TableClientBlockingLatency;
import com.google.cloud.bigtable.data.v2.internal.csm.metrics.TableConnectivityErrorCount;
import com.google.cloud.bigtable.data.v2.internal.csm.metrics.TableFirstResponseLatency;
import com.google.cloud.bigtable.data.v2.internal.csm.metrics.TableOperationLatency;
import com.google.cloud.bigtable.data.v2.internal.csm.metrics.TableRemainingDeadline;
import com.google.cloud.bigtable.data.v2.internal.csm.metrics.TableRetryCount;
import com.google.cloud.bigtable.data.v2.internal.csm.tracers.VRpcTracer;
import com.google.cloud.bigtable.data.v2.internal.middleware.VRpc.VRpcResult;
import com.google.cloud.bigtable.data.v2.internal.session.SessionPoolInfo;
import com.google.cloud.bigtable.data.v2.internal.session.VRpcDescriptor;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.Iterables;
import com.google.common.truth.Correspondence;
import io.grpc.Deadline;
import io.grpc.Status;
import io.opencensus.stats.StatsRecorder;
import io.opencensus.tags.Tagger;
import io.opentelemetry.api.OpenTelemetry;
import io.opentelemetry.sdk.OpenTelemetrySdk;
import io.opentelemetry.sdk.metrics.SdkMeterProvider;
import io.opentelemetry.sdk.metrics.data.MetricData;
import io.opentelemetry.sdk.testing.exporter.InMemoryMetricReader;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

class MetricsIsolationTest {
  private ScheduledExecutorService executor;
  private InMemoryMetricReader internalReader;
  private InMemoryMetricReader userReader;
  private MetricsImpl metrics;
  private ClientInfo clientInfo;

  private static final Correspondence<MetricData, String> METRIC_DATA_NAME =
      Correspondence.transforming(MetricData::getName, "metric data name");

  private static final List<String> PUBLIC_METRICS =
      ImmutableList.of(
          TableAttemptLatency.NAME,
          TableOperationLatency.NAME,
          TableFirstResponseLatency.NAME,
          TableRetryCount.NAME,
          TableConnectivityErrorCount.NAME,
          TableApplicationBlockingLatency.NAME,
          TableClientBlockingLatency.NAME);

  private static final List<String> INTERNAL_METRICS =
      ImmutableList.of(
          TableAttemptLatency2.NAME, ClientTransportLatency.NAME, TableRemainingDeadline.NAME);

  @BeforeEach
  void setUp() {
    executor = Executors.newSingleThreadScheduledExecutor();
    internalReader = InMemoryMetricReader.create();
    userReader = InMemoryMetricReader.create();

    clientInfo =
        ClientInfo.builder()
            .setInstanceName(InstanceName.of("project", "instance"))
            .setAppProfileId("profile")
            .build();

    SdkMeterProvider internalMeterProvider =
        SdkMeterProvider.builder().registerMetricReader(internalReader).build();
    OpenTelemetrySdk internalOtel =
        OpenTelemetrySdk.builder().setMeterProvider(internalMeterProvider).build();

    SdkMeterProvider userMeterProvider =
        SdkMeterProvider.builder().registerMetricReader(userReader).build();
    OpenTelemetry userOtel = OpenTelemetrySdk.builder().setMeterProvider(userMeterProvider).build();

    MetricRegistry registry = new MetricRegistry();

    metrics =
        new MetricsImpl(
            registry,
            clientInfo,
            BaseApiTracerFactory.getInstance(),
            internalOtel,
            userOtel,
            Mockito.mock(Tagger.class),
            Mockito.mock(StatsRecorder.class),
            executor);
  }

  @AfterEach
  void tearDown() {
    metrics.close();
    executor.shutdown();
  }

  @Test
  void testMetricsIsolation() {
    metrics.start();

    SessionPoolInfo poolInfo =
        SessionPoolInfo.create(
            ClientInfo.builder()
                .setClientName("fake-client")
                .setInstanceName(InstanceName.of("fake-project", "fake-instance"))
                .setAppProfileId("default")
                .build(),
            VRpcDescriptor.TABLE_SESSION,
            "fake-session");

    // 1. Trigger shared and attemptLatency2 metrics (VRpcTracer)
    VRpcTracer tracer =
        metrics
            .newTableTracerFactory(poolInfo, VRpcDescriptor.READ_ROW)
            .newTracer(Deadline.after(1, TimeUnit.MINUTES));

    tracer.onAttemptStart(null);
    tracer.onRequestSent(TransportInfo.UNKNOWN, 0L);
    tracer.onAttemptFinish(VRpcResult.createServerOk(VirtualRpcResponse.getDefaultInstance()));
    tracer.onOperationFinish(VRpcResult.createServerOk(VirtualRpcResponse.getDefaultInstance()));

    // user metric should have exactly PUBLIC_METRICS
    assertThat(userReader.collectAllMetrics())
        .comparingElementsUsing(METRIC_DATA_NAME)
        .containsAtLeastElementsIn(PUBLIC_METRICS);
    assertThat(userReader.collectAllMetrics())
        .comparingElementsUsing(METRIC_DATA_NAME)
        .containsNoneIn(INTERNAL_METRICS);

    // internal metric should have exactly PUBLIC_METRICS + INTERNAL_METRICS
    assertThat(internalReader.collectAllMetrics())
        .comparingElementsUsing(METRIC_DATA_NAME)
        .containsAtLeastElementsIn(Iterables.concat(PUBLIC_METRICS, INTERNAL_METRICS));
  }

  @Test
  void testNewTableTracerRecordsUserMetricsAndInvokesUserTracerWhenInternalOtelIsNull() {
    InMemoryMetricReader customUserReader = InMemoryMetricReader.create();
    OpenTelemetrySdk customUserOtel =
        OpenTelemetrySdk.builder()
            .setMeterProvider(
                SdkMeterProvider.builder().registerMetricReader(customUserReader).build())
            .build();
    ApiTracerFactory userTracerFactory =
        mock(ApiTracerFactory.class, withSettings().withoutAnnotations());
    ApiTracer userTracer = mock(ApiTracer.class, withSettings().withoutAnnotations());
    when(userTracerFactory.newTracer(null, SpanName.of("Bigtable", "ReadRow"), OperationType.Unary))
        .thenReturn(userTracer);

    MetricsImpl metricsWithoutInternal =
        new MetricsImpl(
            new MetricRegistry(),
            clientInfo,
            userTracerFactory,
            null,
            customUserOtel,
            mock(Tagger.class),
            mock(StatsRecorder.class),
            executor);
    try {
      metricsWithoutInternal.start();

      SessionPoolInfo poolInfo =
          SessionPoolInfo.create(
              ClientInfo.builder()
                  .setClientName("fake-client")
                  .setInstanceName(InstanceName.of("fake-project", "fake-instance"))
                  .setAppProfileId("default")
                  .build(),
              VRpcDescriptor.TABLE_SESSION,
              "fake-table");

      VRpcTracer tracer =
          metricsWithoutInternal
              .newTableTracerFactory(poolInfo, VRpcDescriptor.READ_ROW)
              .newTracer(Deadline.after(1, TimeUnit.MINUTES));

      tracer.onAttemptStart(SessionReadRowRequest.getDefaultInstance());
      tracer.onRequestSent(TransportInfo.UNKNOWN, 0L);
      tracer.onResponseReceived();
      tracer.onAttemptFinish(VRpcResult.createServerOk(VirtualRpcResponse.getDefaultInstance()));
      tracer.onOperationFinish(VRpcResult.createServerOk(VirtualRpcResponse.getDefaultInstance()));

      assertThat(customUserReader.collectAllMetrics())
          .comparingElementsUsing(METRIC_DATA_NAME)
          .containsAtLeastElementsIn(PUBLIC_METRICS);
      assertThat(customUserReader.collectAllMetrics())
          .comparingElementsUsing(METRIC_DATA_NAME)
          .containsNoneIn(INTERNAL_METRICS);

      verify(userTracerFactory)
          .newTracer(null, SpanName.of("Bigtable", "ReadRow"), OperationType.Unary);
      verify(userTracer).attemptStarted(any(), eq(0));
      verify(userTracer).requestSent();
      verify(userTracer).responseReceived();
      verify(userTracer).attemptSucceeded();
      verify(userTracer).operationSucceeded();
    } finally {
      metricsWithoutInternal.close();
      customUserOtel.close();
    }
  }

  @Test
  void testNewTableTracerInvokesUserTracerWhenBothOtelsAreNull() {
    ApiTracerFactory userTracerFactory =
        mock(ApiTracerFactory.class, withSettings().withoutAnnotations());
    ApiTracer userTracer = mock(ApiTracer.class, withSettings().withoutAnnotations());
    when(userTracerFactory.newTracer(null, SpanName.of("Bigtable", "ReadRow"), OperationType.Unary))
        .thenReturn(userTracer);

    MetricsImpl metricsWithOnlyUserTracer =
        new MetricsImpl(
            new MetricRegistry(),
            clientInfo,
            userTracerFactory,
            null,
            null,
            mock(Tagger.class),
            mock(StatsRecorder.class),
            executor);
    try {
      SessionPoolInfo poolInfo =
          SessionPoolInfo.create(
              ClientInfo.builder()
                  .setClientName("fake-client")
                  .setInstanceName(InstanceName.of("fake-project", "fake-instance"))
                  .setAppProfileId("default")
                  .build(),
              VRpcDescriptor.TABLE_SESSION,
              "fake-table");

      VRpcTracer tracer =
          metricsWithOnlyUserTracer
              .newTableTracerFactory(poolInfo, VRpcDescriptor.READ_ROW)
              .newTracer(Deadline.after(1, TimeUnit.MINUTES));

      VRpcResult errorResult = VRpcResult.createLocalTransportError(Status.UNAVAILABLE);
      tracer.onAttemptStart(SessionReadRowRequest.getDefaultInstance());
      tracer.onAttemptFinish(errorResult);
      tracer.onOperationFinish(errorResult);

      verify(userTracerFactory)
          .newTracer(null, SpanName.of("Bigtable", "ReadRow"), OperationType.Unary);
      verify(userTracer).attemptStarted(any(), eq(0));
      verify(userTracer).attemptFailedDuration(any(), eq(Duration.ZERO));
      verify(userTracer).operationFailed(any());
    } finally {
      metricsWithOnlyUserTracer.close();
    }
  }

  @Test
  void testNewTableTracerReturnsNoopWhenAllDisabled() {
    MetricsImpl noopMetrics =
        new MetricsImpl(
            new MetricRegistry(),
            clientInfo,
            BaseApiTracerFactory.getInstance(),
            null,
            null,
            mock(Tagger.class),
            mock(StatsRecorder.class),
            executor);
    try {
      SessionPoolInfo poolInfo =
          SessionPoolInfo.create(
              ClientInfo.builder()
                  .setClientName("fake-client")
                  .setInstanceName(InstanceName.of("fake-project", "fake-instance"))
                  .setAppProfileId("default")
                  .build(),
              VRpcDescriptor.TABLE_SESSION,
              "fake-table");

      VRpcTracer tracer =
          noopMetrics
              .newTableTracerFactory(poolInfo, VRpcDescriptor.READ_ROW)
              .newTracer(Deadline.after(1, TimeUnit.MINUTES));

      assertThat(tracer).isSameInstanceAs(NoopVrpcTracer.INSTANCE);
    } finally {
      noopMetrics.close();
    }
  }
}

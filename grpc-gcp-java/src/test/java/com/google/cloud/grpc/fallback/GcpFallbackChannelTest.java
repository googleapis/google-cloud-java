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

package com.google.cloud.grpc.fallback;

import static com.google.cloud.grpc.fallback.GcpFallbackChannel.INIT_FAILURE_REASON;
import static com.google.cloud.grpc.fallback.GcpFallbackOpenTelemetry.CALL_STATUS_METRIC;
import static com.google.cloud.grpc.fallback.GcpFallbackOpenTelemetry.CHANNEL_NAME;
import static com.google.cloud.grpc.fallback.GcpFallbackOpenTelemetry.CURRENT_CHANNEL_METRIC;
import static com.google.cloud.grpc.fallback.GcpFallbackOpenTelemetry.ERROR_RATIO_METRIC;
import static com.google.cloud.grpc.fallback.GcpFallbackOpenTelemetry.FALLBACK_COUNT_METRIC;
import static com.google.cloud.grpc.fallback.GcpFallbackOpenTelemetry.FROM_CHANNEL_NAME;
import static com.google.cloud.grpc.fallback.GcpFallbackOpenTelemetry.METRIC_PREFIX;
import static com.google.cloud.grpc.fallback.GcpFallbackOpenTelemetry.PROBE_RESULT;
import static com.google.cloud.grpc.fallback.GcpFallbackOpenTelemetry.PROBE_RESULT_METRIC;
import static com.google.cloud.grpc.fallback.GcpFallbackOpenTelemetry.STATUS_CODE;
import static com.google.cloud.grpc.fallback.GcpFallbackOpenTelemetry.TO_CHANNEL_NAME;
import static java.util.concurrent.TimeUnit.MILLISECONDS;
import static java.util.concurrent.TimeUnit.NANOSECONDS;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.clearInvocations;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import io.grpc.CallOptions;
import io.grpc.Channel;
import io.grpc.ClientCall;
import io.grpc.ConnectivityState;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import io.grpc.Metadata;
import io.grpc.MethodDescriptor;
import io.grpc.MethodDescriptor.Marshaller;
import io.grpc.Status;
import io.opentelemetry.api.common.AttributeKey;
import io.opentelemetry.api.common.Attributes;
import io.opentelemetry.sdk.OpenTelemetrySdk;
import io.opentelemetry.sdk.common.CompletableResultCode;
import io.opentelemetry.sdk.metrics.InstrumentType;
import io.opentelemetry.sdk.metrics.SdkMeterProvider;
import io.opentelemetry.sdk.metrics.data.AggregationTemporality;
import io.opentelemetry.sdk.metrics.data.DoublePointData;
import io.opentelemetry.sdk.metrics.data.LongPointData;
import io.opentelemetry.sdk.metrics.data.MetricData;
import io.opentelemetry.sdk.metrics.export.MetricExporter;
import io.opentelemetry.sdk.metrics.export.PeriodicMetricReader;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumSet;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Function;
import javax.annotation.Nonnull;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class GcpFallbackChannelTest {

  static class DummyMarshaller<T> implements Marshaller<Object> {
    @Override
    public InputStream stream(Object value) {
      return new ByteArrayInputStream(value.toString().getBytes());
    }

    @Override
    public Object parse(InputStream stream) {
      try {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        byte[] chunk = new byte[1024];
        int read;
        while ((read = stream.read(chunk)) != -1) {
          buffer.write(chunk, 0, read);
        }
        return new String(buffer.toByteArray(), StandardCharsets.UTF_8);
      } catch (IOException e) {
        return new Object();
      }
    }
  }

  private final DummyMarshaller<Object> dummyMarshaller = new DummyMarshaller<>();
  @Mock private ManagedChannel mockPrimaryDelegateChannel;
  @Mock private ManagedChannel mockFallbackDelegateChannel;
  private final MethodDescriptor<Object, Object> methodDescriptor =
      MethodDescriptor.newBuilder()
          .setType(MethodDescriptor.MethodType.UNARY)
          .setFullMethodName("testMethod")
          .setRequestMarshaller(dummyMarshaller)
          .setResponseMarshaller(dummyMarshaller)
          .build();

  private final CallOptions callOptions = CallOptions.DEFAULT;
  @Mock private ClientCall<Object, Object> mockPrimaryClientCall;
  @Mock private ClientCall<Object, Object> mockFallbackClientCall;
  @Mock private ScheduledExecutorService mockScheduledExecutorService;
  @Mock private ManagedChannelBuilder<?> mockPrimaryBuilder;
  @Mock private ManagedChannelBuilder<?> mockPrimaryInvalidBuilder;
  @Mock private ManagedChannelBuilder<?> mockFallbackBuilder;
  @Mock private ManagedChannelBuilder<?> mockFallbackInvalidBuilder;

  private GcpFallbackChannel gcpFallbackChannel;

  private final String primaryAuthority = "primary.authority.com";
  private final String fallbackAuthority = "fallback.authority.com";

  @Captor private ArgumentCaptor<Runnable> checkErrorRatesTaskCaptor;
  @Captor private ArgumentCaptor<Runnable> primaryProbingTaskCaptor;
  @Captor private ArgumentCaptor<Runnable> fallbackProbingTaskCaptor;

  private Runnable checkErrorRatesTask;
  private Runnable primaryProbingTask;
  private Runnable fallbackProbingTask;
  private final List<GcpFallbackChannel> channelsToShutdown = new ArrayList<>();

  @SuppressWarnings("unchecked")
  @Before
  public void setUp() {
    // Mock delegate channel behaviors.
    when(mockPrimaryDelegateChannel.newCall(any(MethodDescriptor.class), any(CallOptions.class)))
        .thenReturn(mockPrimaryClientCall);
    when(mockFallbackDelegateChannel.newCall(any(MethodDescriptor.class), any(CallOptions.class)))
        .thenReturn(mockFallbackClientCall);
    when(mockPrimaryDelegateChannel.authority()).thenReturn(primaryAuthority);
    when(mockFallbackDelegateChannel.authority()).thenReturn(fallbackAuthority);

    // For constructor with builders.
    when(mockPrimaryBuilder.build()).thenReturn(mockPrimaryDelegateChannel);
    when(mockPrimaryInvalidBuilder.build())
        .thenThrow(
            new IllegalArgumentException(
                "Could not find a NameResolverProvider for custom://some.domain"));
    when(mockFallbackInvalidBuilder.build())
        .thenThrow(
            new IllegalArgumentException(
                "Could not find a NameResolverProvider for dns://some.domain"));
    when(mockFallbackBuilder.build()).thenReturn(mockFallbackDelegateChannel);
  }

  @After
  public void tearDown() {
    // Ensure channel is shutdown if a test forgets, to prevent resource leaks in test environment.
    if (gcpFallbackChannel != null && !gcpFallbackChannel.isShutdown()) {
      gcpFallbackChannel.shutdownNow();
    }
    for (GcpFallbackChannel ch : channelsToShutdown) {
      ch.shutdownNow();
    }
    channelsToShutdown.clear();
  }

  private GcpFallbackChannel track(GcpFallbackChannel channel) {
    channelsToShutdown.add(channel);
    return channel;
  }

  private GcpFallbackChannel newChannel(GcpFallbackChannelOptions options) {
    return track(new GcpFallbackChannel(options, mockPrimaryBuilder, mockFallbackBuilder));
  }

  private GcpFallbackChannelOptions.Builder sharedRecoveryOptions(GcpFallbackState sharedState) {
    return getDefaultOptionsBuilder()
        .setSharedState(sharedState)
        .setEnableRecovery(true)
        .setMinPrimaryProbeSuccessCount(1)
        .setMinPrimaryProbeSuccessDuration(Duration.ZERO);
  }

  private Runnable captureEvalTask(ScheduledExecutorService exec, Duration period) {
    return captureLatestEvalTask(exec, period, 1);
  }

  private Runnable captureLatestEvalTask(
      ScheduledExecutorService exec, Duration period, int expectedInvocations) {
    ArgumentCaptor<Runnable> captor = ArgumentCaptor.forClass(Runnable.class);
    long periodMillis = period.toMillis();
    verify(exec, times(expectedInvocations))
        .scheduleAtFixedRate(
            captor.capture(), eq(periodMillis), eq(periodMillis), eq(MILLISECONDS));
    List<Runnable> tasks = captor.getAllValues();
    return tasks.get(tasks.size() - 1);
  }

  private List<Runnable> captureProbeTasks(
      ScheduledExecutorService exec, Duration interval, int count) {
    ArgumentCaptor<Runnable> captor = ArgumentCaptor.forClass(Runnable.class);
    ArgumentCaptor<Long> initialDelayCaptor = ArgumentCaptor.forClass(Long.class);
    long intervalMillis = interval.toMillis();
    verify(exec, times(count))
        .scheduleWithFixedDelay(
            captor.capture(), initialDelayCaptor.capture(), eq(intervalMillis), eq(MILLISECONDS));
    long minInitialDelay = intervalMillis < 2 ? intervalMillis : intervalMillis / 2;
    for (long initialDelay : initialDelayCaptor.getAllValues()) {
      assertTrue(
          "Primary probe initial delay "
              + initialDelay
              + "ms out of bounds ["
              + minInitialDelay
              + ", "
              + intervalMillis
              + "]",
          initialDelay >= minInitialDelay && initialDelay <= intervalMillis);
    }
    return captor.getAllValues();
  }

  private void simulateDefaultPrimaryCall(GcpFallbackChannel ch, Status status) {
    simulateCallOnChannel(
        ch,
        status,
        mockPrimaryDelegateChannel,
        mockFallbackDelegateChannel,
        mockPrimaryClientCall,
        mockFallbackClientCall,
        false);
  }

  private GcpFallbackChannelOptions.Builder getDefaultOptionsBuilder() {
    return GcpFallbackChannelOptions.newBuilder()
        .setEnableFallback(true)
        .setErrorRateThreshold(0.5f)
        .setMinFailedCalls(3)
        .setPeriod(Duration.ofMinutes(1))
        .setPrimaryProbingInterval(Duration.ofMinutes(5))
        .setErroneousStates(
            EnumSet.of(
                Status.Code.UNAVAILABLE,
                Status.Code.UNAUTHENTICATED,
                Status.Code.DEADLINE_EXCEEDED));
  }

  private GcpFallbackChannelOptions getDefaultOptions() {
    return getDefaultOptionsBuilder().build();
  }

  private void initializeChannelAndCaptureTasks(GcpFallbackChannelOptions options) {
    gcpFallbackChannel =
        new GcpFallbackChannel(
            options,
            mockPrimaryDelegateChannel,
            mockFallbackDelegateChannel,
            mockScheduledExecutorService);
    captureScheduledTasks(options);
  }

  private void initializeChannelWithBuildersAndCaptureTasks(GcpFallbackChannelOptions options) {
    gcpFallbackChannel =
        new GcpFallbackChannel(
            options, mockPrimaryBuilder, mockFallbackBuilder, mockScheduledExecutorService);
    captureScheduledTasks(options);
  }

  private void initializeChannelWithInvalidPrimaryBuilderAndCaptureTasks(
      GcpFallbackChannelOptions options) {
    gcpFallbackChannel =
        new GcpFallbackChannel(
            options, mockPrimaryInvalidBuilder, mockFallbackBuilder, mockScheduledExecutorService);
    captureScheduledTasks(options);
  }

  private void initializeChannelWithInvalidFallbackBuilderAndCaptureTasks(
      GcpFallbackChannelOptions options) {
    gcpFallbackChannel =
        new GcpFallbackChannel(
            options, mockPrimaryBuilder, mockFallbackInvalidBuilder, mockScheduledExecutorService);
    captureScheduledTasks(options);
  }

  private void captureScheduledTasks(GcpFallbackChannelOptions options) {
    if (options.isEnableFallback()
        && options.getPeriod() != null
        && options.getPeriod().toMillis() > 0) {
      verify(mockScheduledExecutorService)
          .scheduleAtFixedRate(
              checkErrorRatesTaskCaptor.capture(),
              eq(options.getPeriod().toMillis()),
              eq(options.getPeriod().toMillis()),
              eq(MILLISECONDS));
      checkErrorRatesTask = checkErrorRatesTaskCaptor.getValue();
    } else {
      verify(mockScheduledExecutorService, never())
          .scheduleAtFixedRate(
              checkErrorRatesTaskCaptor.capture(),
              eq(options.getPeriod().toMillis()),
              eq(options.getPeriod().toMillis()),
              eq(MILLISECONDS));
      checkErrorRatesTask = null;
    }
    if (options.getPrimaryProbingFunction() != null) {
      long intervalMillis = options.getPrimaryProbingInterval().toMillis();
      ArgumentCaptor<Long> initialDelayCaptor = ArgumentCaptor.forClass(Long.class);
      verify(mockScheduledExecutorService)
          .scheduleWithFixedDelay(
              primaryProbingTaskCaptor.capture(),
              initialDelayCaptor.capture(),
              eq(intervalMillis),
              eq(MILLISECONDS));
      long minInitialDelay = intervalMillis < 2 ? intervalMillis : intervalMillis / 2;
      long initialDelay = initialDelayCaptor.getValue();
      assertTrue(
          "Primary probe initial delay "
              + initialDelay
              + "ms out of bounds ["
              + minInitialDelay
              + ", "
              + intervalMillis
              + "]",
          initialDelay >= minInitialDelay && initialDelay <= intervalMillis);
      primaryProbingTask = primaryProbingTaskCaptor.getValue();
    } else {
      verify(mockScheduledExecutorService, never())
          .scheduleWithFixedDelay(
              any(Runnable.class),
              anyLong(),
              eq(options.getPrimaryProbingInterval().toMillis()),
              eq(MILLISECONDS));
      primaryProbingTask = null;
    }
    if (options.getFallbackProbingFunction() != null) {
      verify(mockScheduledExecutorService)
          .scheduleWithFixedDelay(
              fallbackProbingTaskCaptor.capture(),
              eq(options.getFallbackProbingInterval().toMillis()),
              eq(options.getFallbackProbingInterval().toMillis()),
              eq(MILLISECONDS));
      fallbackProbingTask = fallbackProbingTaskCaptor.getValue();
    } else {
      verify(mockScheduledExecutorService, never())
          .scheduleWithFixedDelay(
              any(Runnable.class),
              eq(options.getFallbackProbingInterval().toMillis()),
              eq(options.getFallbackProbingInterval().toMillis()),
              eq(MILLISECONDS));
      fallbackProbingTask = null;
    }
  }

  @SuppressWarnings({"unchecked"})
  private void simulateCall(Status statusToReturn, boolean expectFallbackRouting) {
    final ClientCall.Listener<Object> dummyCallListener = mock(ClientCall.Listener.class);
    final Metadata requestHeaders = new Metadata();

    // First, create a new call on gcpFallbackChannel. This simulates how an app would create a
    // call.
    ClientCall<Object, Object> testCall = gcpFallbackChannel.newCall(methodDescriptor, callOptions);
    assertNotNull(testCall);

    ClientCall<Object, Object> mockClientCall;
    // Make sure the correct channel was used by gcpFallbackChannel.
    if (expectFallbackRouting) {
      verify(mockFallbackDelegateChannel).newCall(methodDescriptor, callOptions);
      verify(mockPrimaryDelegateChannel, never()).newCall(methodDescriptor, callOptions);
      mockClientCall = mockFallbackClientCall;
    } else {
      verify(mockPrimaryDelegateChannel).newCall(methodDescriptor, callOptions);
      verify(mockFallbackDelegateChannel, never()).newCall(methodDescriptor, callOptions);
      mockClientCall = mockPrimaryClientCall;
    }

    // Then start this call with a dummy listener as we are not going to get real responses.
    // This simulates how an app would start a call.
    testCall.start(dummyCallListener, requestHeaders);

    ArgumentCaptor<ClientCall.Listener<Object>> delegateListenerCaptor =
        ArgumentCaptor.forClass(ClientCall.Listener.class);

    // Make sure the start method was called on the client call mock and capture the provided
    // listener. This listener is created by the channel created with ClientInterceptors
    // in the GcpFallbackChannel and wraps the dummy listener we provided above.
    verify(mockClientCall).start(delegateListenerCaptor.capture(), eq(requestHeaders));

    // Call onClose on the listener to simulate completion of the call with a desired status.
    delegateListenerCaptor.getValue().onClose(statusToReturn, new Metadata());

    clearInvocations(mockPrimaryDelegateChannel, mockFallbackDelegateChannel, mockClientCall);
  }

  private void simulateCanceledCall(boolean expectFallbackRouting) {
    ClientCall<Object, Object> testCall = gcpFallbackChannel.newCall(methodDescriptor, callOptions);
    assertNotNull(testCall);

    testCall.cancel("Test cancellation", null);

    ClientCall<Object, Object> mockClientCall;
    if (expectFallbackRouting) {
      verify(mockFallbackDelegateChannel).newCall(methodDescriptor, callOptions);
      verify(mockPrimaryDelegateChannel, never()).newCall(methodDescriptor, callOptions);
      mockClientCall = mockFallbackClientCall;
    } else {
      verify(mockPrimaryDelegateChannel).newCall(methodDescriptor, callOptions);
      verify(mockFallbackDelegateChannel, never()).newCall(methodDescriptor, callOptions);
      mockClientCall = mockPrimaryClientCall;
    }
    verify(mockClientCall).cancel(eq("Test cancellation"), isNull());
    clearInvocations(mockPrimaryDelegateChannel, mockFallbackDelegateChannel, mockClientCall);
  }

  private class TestMetricExporter implements MetricExporter {
    public final List<MetricData> exportedMetrics = new CopyOnWriteArrayList<>();

    @Override
    public CompletableResultCode export(@Nonnull Collection<MetricData> metrics) {
      exportedMetrics.addAll(metrics);
      return CompletableResultCode.ofSuccess();
    }

    @Override
    public CompletableResultCode flush() {
      return CompletableResultCode.ofSuccess();
    }

    @Override
    public CompletableResultCode shutdown() {
      exportedMetrics.clear();
      return CompletableResultCode.ofSuccess();
    }

    @Override
    public AggregationTemporality getAggregationTemporality(
        @Nonnull InstrumentType instrumentType) {
      return AggregationTemporality.DELTA;
    }

    public List<MetricData> getExportedMetrics() {
      return exportedMetrics;
    }
  }

  private OpenTelemetrySdk prepareOpenTelemetry(TestMetricExporter exporter) {
    SdkMeterProvider meterProvider =
        SdkMeterProvider.builder()
            .registerMetricReader(
                PeriodicMetricReader.builder(exporter).setInterval(Duration.ofMillis(100)).build())
            .build();

    OpenTelemetrySdk openTelemetry =
        OpenTelemetrySdk.builder().setMeterProvider(meterProvider).build();

    return openTelemetry;
  }

  private String fullMetricName(String metricName) {
    return String.format("%s.%s", METRIC_PREFIX, metricName);
  }

  private void assertSumMetrics(
      long value, List<MetricData> metrics, String metricName, Attributes attrs) {
    long actualValue = 0;
    for (MetricData metricData : metrics) {
      if (!metricData.getName().equals(metricName)) {
        continue;
      }

      pointsLoop:
      for (LongPointData point : metricData.getLongSumData().getPoints()) {
        for (AttributeKey<?> key : attrs.asMap().keySet()) {
          if (!attrs.get(key).equals(point.getAttributes().get(key))) {
            continue pointsLoop;
          }
        }

        actualValue += point.getValue();
      }
    }
    assertEquals(value, actualValue);
  }

  private void assertGaugeMetric(
      double value, double delta, List<MetricData> metrics, String metricName, Attributes attrs) {
    for (MetricData metricData : metrics) {
      if (!metricData.getName().equals(metricName)) {
        continue;
      }

      pointsLoop:
      for (DoublePointData point : metricData.getDoubleGaugeData().getPoints()) {
        for (AttributeKey<?> key : attrs.asMap().keySet()) {
          if (!attrs.get(key).equals(point.getAttributes().get(key))) {
            continue pointsLoop;
          }
        }

        assertEquals(value, point.getValue(), delta);
        return;
      }
    }

    fail("Gauge metric not found in exported metrics.");
  }

  @Test
  public void testFallback_whenConditionsMet() throws InterruptedException {
    TestMetricExporter exporter = new TestMetricExporter();
    GcpFallbackChannelOptions options =
        getDefaultOptionsBuilder()
            .setMinFailedCalls(3)
            .setErrorRateThreshold(0.42f) // 3 failures / 7 calls = 0.4285
            .setGcpFallbackOpenTelemetry(
                GcpFallbackOpenTelemetry.newBuilder()
                    .withSdk(prepareOpenTelemetry(exporter))
                    .build())
            .build();
    initializeChannelAndCaptureTasks(options);

    assertFalse("Should not be in fallback mode initially.", gcpFallbackChannel.isInFallbackMode());

    // Simulate 4 success, 3 failures on primary.
    // UNAVAILABLE, DEADLINE_EXCEEDED, and UNAUTHENTICATED must be the erroneous states by default.
    simulateCall(Status.OK, false);
    simulateCall(Status.UNAVAILABLE, false);
    simulateCall(Status.OK, false);
    simulateCall(Status.DEADLINE_EXCEEDED, false);
    simulateCall(Status.OK, false);
    simulateCall(Status.UNAUTHENTICATED, false);
    simulateCall(Status.OK, false);

    assertFalse(
        "Should not be in fallback mode until the check is ran.",
        gcpFallbackChannel.isInFallbackMode());

    assertNotNull("checkErrorRates must be scheduled.", checkErrorRatesTask);
    checkErrorRatesTask.run();

    assertTrue(
        "Should be in fallback mode after the check is ran.",
        gcpFallbackChannel.isInFallbackMode());

    // Verify new calls go to fallback channel.
    simulateCall(Status.OK, true);
    assertEquals(fallbackAuthority, gcpFallbackChannel.authority());

    TimeUnit.MILLISECONDS.sleep(200);

    List<MetricData> exportedMetrics = exporter.getExportedMetrics();

    assertSumMetrics(
        1,
        exportedMetrics,
        fullMetricName(CALL_STATUS_METRIC),
        Attributes.of(CHANNEL_NAME, "primary", STATUS_CODE, "DEADLINE_EXCEEDED"));
    assertSumMetrics(
        1,
        exportedMetrics,
        fullMetricName(CALL_STATUS_METRIC),
        Attributes.of(CHANNEL_NAME, "primary", STATUS_CODE, "UNAVAILABLE"));
    assertSumMetrics(
        1,
        exportedMetrics,
        fullMetricName(CALL_STATUS_METRIC),
        Attributes.of(CHANNEL_NAME, "primary", STATUS_CODE, "UNAUTHENTICATED"));
    assertSumMetrics(
        4,
        exportedMetrics,
        fullMetricName(CALL_STATUS_METRIC),
        Attributes.of(CHANNEL_NAME, "primary", STATUS_CODE, "OK"));
    assertSumMetrics(
        1,
        exportedMetrics,
        fullMetricName(CALL_STATUS_METRIC),
        Attributes.of(CHANNEL_NAME, "fallback", STATUS_CODE, "OK"));

    assertSumMetrics(
        0,
        exportedMetrics,
        fullMetricName(CURRENT_CHANNEL_METRIC),
        Attributes.of(CHANNEL_NAME, "primary"));
    assertSumMetrics(
        1,
        exportedMetrics,
        fullMetricName(CURRENT_CHANNEL_METRIC),
        Attributes.of(CHANNEL_NAME, "fallback"));

    assertSumMetrics(
        1,
        exportedMetrics,
        fullMetricName(FALLBACK_COUNT_METRIC),
        Attributes.of(FROM_CHANNEL_NAME, "primary", TO_CHANNEL_NAME, "fallback"));

    assertGaugeMetric(
        0.4285,
        0.001,
        exportedMetrics,
        fullMetricName(ERROR_RATIO_METRIC),
        Attributes.of(CHANNEL_NAME, "primary"));
    assertGaugeMetric(
        0,
        0.001,
        exportedMetrics,
        fullMetricName(ERROR_RATIO_METRIC),
        Attributes.of(CHANNEL_NAME, "fallback"));
  }

  @Test
  public void testFallback_whenConditionsMet_withCancelledCalls() {
    GcpFallbackChannelOptions options =
        getDefaultOptionsBuilder()
            .setMinFailedCalls(1)
            .setErrorRateThreshold(1f)
            .setErroneousStates(
                EnumSet.of(
                    Status.Code.UNAVAILABLE, Status.Code.CANCELLED, Status.Code.DEADLINE_EXCEEDED))
            .build();
    initializeChannelAndCaptureTasks(options);

    assertFalse("Should not be in fallback mode initially.", gcpFallbackChannel.isInFallbackMode());

    // Simulate 1 cancelled call on primary.
    simulateCanceledCall(false);

    assertNotNull("checkErrorRates must be scheduled.", checkErrorRatesTask);
    checkErrorRatesTask.run();

    assertTrue(
        "Should be in fallback mode after cancelled call meets threshold.",
        gcpFallbackChannel.isInFallbackMode());
    assertEquals(fallbackAuthority, gcpFallbackChannel.authority());

    // Verify new calls go to fallback channel.
    gcpFallbackChannel.newCall(methodDescriptor, callOptions);
    verify(mockFallbackDelegateChannel).newCall(methodDescriptor, callOptions);
    verify(mockPrimaryDelegateChannel, never()).newCall(methodDescriptor, callOptions);
    assertEquals(fallbackAuthority, gcpFallbackChannel.authority());
  }

  @Test
  public void testFallback_staysOnAfterPrimaryRecovers() {
    AtomicLong probeCalled = new AtomicLong(0);
    // Probing function returning no error.
    Function<Channel, String> primaryProbe =
        channel -> {
          probeCalled.incrementAndGet();
          return "";
        };
    GcpFallbackChannelOptions options =
        getDefaultOptionsBuilder()
            .setMinFailedCalls(1)
            .setErrorRateThreshold(0.1f)
            .setPrimaryProbingFunction(primaryProbe)
            .setPrimaryProbingInterval(Duration.ofSeconds(15))
            .setMinPrimaryProbeSuccessCount(1)
            .setMinPrimaryProbeSuccessDuration(Duration.ZERO)
            .build();
    initializeChannelAndCaptureTasks(options);

    // Trigger fallback.
    simulateCall(Status.UNAVAILABLE, false);
    assertNotNull("checkErrorRates must be scheduled.", checkErrorRatesTask);
    checkErrorRatesTask.run();
    assertTrue("Should be in fallback mode.", gcpFallbackChannel.isInFallbackMode());
    assertEquals(fallbackAuthority, gcpFallbackChannel.authority());

    // Run probing function in GcpFallbackChannel.
    assertNotNull("probePrimary must be scheduled", primaryProbingTask);
    primaryProbingTask.run();
    assertEquals(1, probeCalled.get());

    // Run more times successfully as if primary is recovered.
    primaryProbingTask.run();
    primaryProbingTask.run();
    primaryProbingTask.run();
    primaryProbingTask.run();
    primaryProbingTask.run();
    assertEquals(6, probeCalled.get());

    // Simulate calls that would have been successful on primary.
    // These calls will now go to fallback, so primary's counters won't change.
    // The checkErrorRates will operate on (likely) 0/0 for primary for the new period.
    simulateCall(Status.OK, true);
    simulateCall(Status.OK, true);

    checkErrorRatesTask.run(); // Check again.

    assertTrue(
        "Should remain in fallback mode even if primary is hypothetically recovered.",
        gcpFallbackChannel.isInFallbackMode());
    assertEquals(0, gcpFallbackChannel.getPrimaryProbeSuccesses());

    // Verify new calls still go to fallback.
    gcpFallbackChannel.newCall(methodDescriptor, callOptions);
    verify(mockFallbackDelegateChannel).newCall(methodDescriptor, callOptions);
    verify(mockPrimaryDelegateChannel, never()).newCall(methodDescriptor, callOptions);
    assertEquals(fallbackAuthority, gcpFallbackChannel.authority());
  }

  @Test
  public void testFallback_initiallyWhenPrimaryBuildFails() {
    GcpFallbackChannelOptions options =
        getDefaultOptionsBuilder().setMinFailedCalls(1).setErrorRateThreshold(0.1f).build();
    initializeChannelWithInvalidPrimaryBuilderAndCaptureTasks(options);

    verify(mockPrimaryInvalidBuilder).build();
    verify(mockFallbackBuilder).build();
    assertNotNull(gcpFallbackChannel);

    assertTrue("Should be in fallback mode initially.", gcpFallbackChannel.isInFallbackMode());

    // Verify new calls still go to fallback.
    gcpFallbackChannel.newCall(methodDescriptor, callOptions);
    verify(mockFallbackDelegateChannel).newCall(methodDescriptor, callOptions);
    verify(mockPrimaryDelegateChannel, never()).newCall(methodDescriptor, callOptions);
    assertEquals(fallbackAuthority, gcpFallbackChannel.authority());
  }

  @Test
  public void testNoFallback_whenDisabledInOptions() {
    GcpFallbackChannelOptions options =
        getDefaultOptionsBuilder()
            .setEnableFallback(false)
            // Conditions for fallback would otherwise be met.
            .setMinFailedCalls(1)
            .setErrorRateThreshold(0.1f)
            .build();
    initializeChannelAndCaptureTasks(options);

    assertFalse("Should not be in fallback mode initially.", gcpFallbackChannel.isInFallbackMode());
    simulateCall(Status.UNAVAILABLE, false); // 1 failure

    assertNull("checkErrorRates must not be scheduled.", checkErrorRatesTask);

    assertFalse(
        "Should not enter fallback mode when disabled.", gcpFallbackChannel.isInFallbackMode());

    // Verify new calls still go to primary.
    gcpFallbackChannel.newCall(methodDescriptor, callOptions);
    verify(mockPrimaryDelegateChannel).newCall(methodDescriptor, callOptions);
    verify(mockFallbackDelegateChannel, never()).newCall(methodDescriptor, callOptions);
    assertEquals(primaryAuthority, gcpFallbackChannel.authority());
  }

  @Test
  public void testNoFallback_minCallsNotMet() {
    GcpFallbackChannelOptions options =
        getDefaultOptionsBuilder()
            .setMinFailedCalls(3) // Need 3 failed calls.
            .setErrorRateThreshold(0.1f) // Low threshold, but minCalls is high.
            .build();
    initializeChannelAndCaptureTasks(options);

    assertFalse("Should not be in fallback mode initially.", gcpFallbackChannel.isInFallbackMode());

    simulateCall(Status.UNAVAILABLE, false);
    simulateCall(Status.UNAVAILABLE, false);
    simulateCall(Status.OK, false);
    simulateCall(Status.OK, false);
    // Total calls = 4, Failures = 2. Error rate = 0.5. MinFailedCalls = 3. Threshold = 0.1.
    // MinFailedCalls not met.

    assertNotNull("checkErrorRates must be scheduled.", checkErrorRatesTask);
    checkErrorRatesTask.run();

    assertFalse(
        "Should not be in fallback mode, minFailedCalls not met.",
        gcpFallbackChannel.isInFallbackMode());
    assertEquals(primaryAuthority, gcpFallbackChannel.authority());

    simulateCall(Status.UNAVAILABLE, false); // 3rd failure, but during the next period.
    // Total calls = 1, Failures = 1. Error rate = 1.0. MinFailedCalls = 3. Threshold = 0.1.
    // MinFailedCalls not met.

    checkErrorRatesTask.run();
    assertFalse(
        "Should not be in fallback mode, minFailedCalls not met.",
        gcpFallbackChannel.isInFallbackMode());
    assertEquals(primaryAuthority, gcpFallbackChannel.authority());
  }

  @Test
  public void testNoFallback_fallbackChannelBuildFails() {
    GcpFallbackChannelOptions options =
        getDefaultOptionsBuilder().setMinFailedCalls(1).setErrorRateThreshold(0.1f).build();
    initializeChannelWithInvalidFallbackBuilderAndCaptureTasks(options);

    assertFalse("Should not be in fallback mode initially.", gcpFallbackChannel.isInFallbackMode());

    simulateCall(Status.UNAVAILABLE, false);
    simulateCall(Status.UNAVAILABLE, false);
    simulateCall(Status.UNAVAILABLE, false);
    // Total calls = 3, Failures = 3. Error rate = 1.0. MinFailedCalls = 1. Threshold = 0.1.
    // Fallback conditions satisfied but we have nowhere to fail over to because the fallbackChannel
    // wasn't built.

    assertNotNull("checkErrorRates must be scheduled.", checkErrorRatesTask);
    checkErrorRatesTask.run();

    assertFalse("Should not be in fallback mode.", gcpFallbackChannel.isInFallbackMode());
    assertEquals(primaryAuthority, gcpFallbackChannel.authority());
  }

  @Test
  public void testNoFallback_errorRateNotMet() {
    GcpFallbackChannelOptions options =
        getDefaultOptionsBuilder()
            .setMinFailedCalls(1) // Min calls met.
            .setErrorRateThreshold(0.8f) // High threshold.
            .build();
    initializeChannelAndCaptureTasks(options);

    assertFalse("Should not be in fallback mode initially.", gcpFallbackChannel.isInFallbackMode());

    simulateCall(Status.OK, false);
    simulateCall(Status.UNAVAILABLE, false);
    // Total calls = 2, Failures = 1. Error rate = 0.5. MinFailedCalls = 1. Threshold = 0.8.
    // Error rate not met.

    assertNotNull("checkErrorRates must be scheduled.", checkErrorRatesTask);
    checkErrorRatesTask.run();

    assertFalse(
        "Should not be in fallback mode, errorRateThreshold is not met.",
        gcpFallbackChannel.isInFallbackMode());
    assertEquals(primaryAuthority, gcpFallbackChannel.authority());
  }

  @Test
  public void testNoFallback_zeroCalls() {
    GcpFallbackChannelOptions options =
        getDefaultOptionsBuilder().setMinFailedCalls(1).setErrorRateThreshold(0.1f).build();
    initializeChannelAndCaptureTasks(options);

    assertFalse("Should not be in fallback mode initially.", gcpFallbackChannel.isInFallbackMode());

    assertNotNull("checkErrorRates must be scheduled.", checkErrorRatesTask);
    checkErrorRatesTask.run();

    assertFalse(
        "Should not be in fallback mode, errorRateThreshold is not met.",
        gcpFallbackChannel.isInFallbackMode());
    assertEquals(primaryAuthority, gcpFallbackChannel.authority());
  }

  @Test
  public void testBadPrimary_noPrimaryProbes() {
    AtomicLong probeCalled = new AtomicLong(0);
    // Probing function returning no error.
    Function<Channel, String> primaryProbe =
        channel -> {
          probeCalled.incrementAndGet();
          return "";
        };
    GcpFallbackChannelOptions options =
        getDefaultOptionsBuilder()
            .setMinFailedCalls(1)
            .setErrorRateThreshold(0.1f)
            .setPrimaryProbingFunction(primaryProbe)
            .setPrimaryProbingInterval(Duration.ofSeconds(15))
            .build();
    initializeChannelWithInvalidPrimaryBuilderAndCaptureTasks(options);

    assertNotNull("probePrimary must be scheduled", primaryProbingTask);
    // Run probing function in GcpFallbackChannel.
    primaryProbingTask.run();
    // The probePrimary should not call the provided function because we have no primary channel.
    assertEquals(0, probeCalled.get());
  }

  @Test
  public void testShutdown_shutsDownAllComponents() {
    initializeChannelAndCaptureTasks(getDefaultOptions());
    gcpFallbackChannel.shutdown();

    verify(mockPrimaryDelegateChannel).shutdown();
    verify(mockFallbackDelegateChannel).shutdown();
    verify(mockScheduledExecutorService).shutdown();
  }

  @Test
  public void testShutdownNow_shutsDownAllComponents() {
    initializeChannelAndCaptureTasks(getDefaultOptions());
    gcpFallbackChannel.shutdownNow();

    verify(mockPrimaryDelegateChannel).shutdownNow();
    verify(mockFallbackDelegateChannel).shutdownNow();
    verify(mockScheduledExecutorService).shutdownNow();
  }

  @Test
  public void testAwaitTermination_success() throws InterruptedException {
    initializeChannelAndCaptureTasks(getDefaultOptions());
    long timeout = 10;
    TimeUnit unit = TimeUnit.SECONDS;

    when(mockPrimaryDelegateChannel.awaitTermination(timeout, unit)).thenReturn(true);

    ArgumentCaptor<Long> fallbackTimeoutCaptor = ArgumentCaptor.forClass(Long.class);
    when(mockFallbackDelegateChannel.awaitTermination(
            fallbackTimeoutCaptor.capture(), eq(NANOSECONDS)))
        .thenReturn(true);

    ArgumentCaptor<Long> execTimeoutCaptor = ArgumentCaptor.forClass(Long.class);
    when(mockScheduledExecutorService.awaitTermination(
            execTimeoutCaptor.capture(), eq(NANOSECONDS)))
        .thenReturn(true);

    assertTrue(gcpFallbackChannel.awaitTermination(timeout, unit));

    verify(mockPrimaryDelegateChannel).awaitTermination(timeout, unit);
    verify(mockFallbackDelegateChannel).awaitTermination(anyLong(), eq(NANOSECONDS));
    verify(mockScheduledExecutorService).awaitTermination(anyLong(), eq(NANOSECONDS));

    assertTrue(
        "Fallback timeout should be <= original.",
        fallbackTimeoutCaptor.getValue() <= unit.toNanos(timeout));
    assertTrue("Fallback timeout should be non-negative.", fallbackTimeoutCaptor.getValue() >= 0);
    assertTrue(
        "Executor timeout should be <= original (adjusted for fallback).",
        execTimeoutCaptor.getValue() <= unit.toNanos(timeout));
    assertTrue("Executor timeout should be non-negative.", execTimeoutCaptor.getValue() >= 0);
  }

  @Test
  public void testAwaitTermination_primaryTimesOut() throws InterruptedException {
    initializeChannelAndCaptureTasks(getDefaultOptions());
    long timeout = 10;
    TimeUnit unit = TimeUnit.SECONDS;

    when(mockPrimaryDelegateChannel.awaitTermination(timeout, unit)).thenReturn(false);

    assertFalse(gcpFallbackChannel.awaitTermination(timeout, unit));

    verify(mockPrimaryDelegateChannel).awaitTermination(timeout, unit);
    verify(mockFallbackDelegateChannel, never()).awaitTermination(anyLong(), any(TimeUnit.class));
    verify(mockScheduledExecutorService, never()).awaitTermination(anyLong(), any(TimeUnit.class));
  }

  @Test
  public void testAwaitTermination_fallbackTimesOut() throws InterruptedException {
    initializeChannelAndCaptureTasks(getDefaultOptions());
    long timeout = 10;
    TimeUnit unit = TimeUnit.SECONDS;

    when(mockPrimaryDelegateChannel.awaitTermination(timeout, unit)).thenReturn(true);
    when(mockFallbackDelegateChannel.awaitTermination(anyLong(), eq(NANOSECONDS)))
        .thenReturn(false);

    assertFalse(gcpFallbackChannel.awaitTermination(timeout, unit));

    verify(mockPrimaryDelegateChannel).awaitTermination(timeout, unit);
    verify(mockFallbackDelegateChannel).awaitTermination(anyLong(), eq(NANOSECONDS));
    verify(mockScheduledExecutorService, never()).awaitTermination(anyLong(), any(TimeUnit.class));
  }

  @Test
  public void testAwaitTermination_executorTimesOut() throws InterruptedException {
    initializeChannelAndCaptureTasks(getDefaultOptions());
    long timeout = 10;
    TimeUnit unit = TimeUnit.SECONDS;

    when(mockPrimaryDelegateChannel.awaitTermination(timeout, unit)).thenReturn(true);
    when(mockFallbackDelegateChannel.awaitTermination(anyLong(), eq(NANOSECONDS))).thenReturn(true);
    when(mockScheduledExecutorService.awaitTermination(anyLong(), eq(NANOSECONDS)))
        .thenReturn(false);

    assertFalse(gcpFallbackChannel.awaitTermination(timeout, unit));

    verify(mockPrimaryDelegateChannel).awaitTermination(timeout, unit);
    verify(mockFallbackDelegateChannel).awaitTermination(anyLong(), eq(NANOSECONDS));
    verify(mockScheduledExecutorService).awaitTermination(anyLong(), eq(NANOSECONDS));
  }

  @Test
  public void testAwaitTermination_primaryThrowsInterruptedException() throws InterruptedException {
    initializeChannelAndCaptureTasks(getDefaultOptions());
    InterruptedException interruptedException =
        new InterruptedException("Primary awaitTermination failed");
    when(mockPrimaryDelegateChannel.awaitTermination(anyLong(), any(TimeUnit.class)))
        .thenThrow(interruptedException);

    try {
      gcpFallbackChannel.awaitTermination(10, TimeUnit.SECONDS);
      fail("Should have thrown InterruptedException");
    } catch (InterruptedException e) {
      assertEquals(interruptedException, e);
    }
    verify(mockFallbackDelegateChannel, never()).awaitTermination(anyLong(), any(TimeUnit.class));
    verify(mockScheduledExecutorService, never()).awaitTermination(anyLong(), any(TimeUnit.class));
  }

  @Test
  public void testAwaitTermination_fallbackThrowsInterruptedException()
      throws InterruptedException {
    initializeChannelAndCaptureTasks(getDefaultOptions());
    InterruptedException interruptedException =
        new InterruptedException("Fallback awaitTermination failed");
    when(mockPrimaryDelegateChannel.awaitTermination(anyLong(), any(TimeUnit.class)))
        .thenReturn(true);
    when(mockFallbackDelegateChannel.awaitTermination(anyLong(), any(TimeUnit.class)))
        .thenThrow(interruptedException);

    try {
      gcpFallbackChannel.awaitTermination(10, TimeUnit.SECONDS);
      fail("Should have thrown InterruptedException");
    } catch (InterruptedException e) {
      assertEquals(interruptedException, e);
    }
    verify(mockScheduledExecutorService, never()).awaitTermination(anyLong(), any(TimeUnit.class));
  }

  @Test
  public void testAwaitTermination_executorThrowsInterruptedException()
      throws InterruptedException {
    initializeChannelAndCaptureTasks(getDefaultOptions());
    InterruptedException interruptedException =
        new InterruptedException("Executor awaitTermination failed");
    when(mockPrimaryDelegateChannel.awaitTermination(anyLong(), any(TimeUnit.class)))
        .thenReturn(true);
    when(mockFallbackDelegateChannel.awaitTermination(anyLong(), any(TimeUnit.class)))
        .thenReturn(true);
    when(mockScheduledExecutorService.awaitTermination(anyLong(), any(TimeUnit.class)))
        .thenThrow(interruptedException);

    try {
      gcpFallbackChannel.awaitTermination(10, TimeUnit.SECONDS);
      fail("Should have thrown InterruptedException");
    } catch (InterruptedException e) {
      assertEquals(interruptedException, e);
    }
  }

  @Test
  public void testIsShutdown_checksAllComponents() {
    initializeChannelAndCaptureTasks(getDefaultOptions());

    // Case 1: All shutdown.
    when(mockPrimaryDelegateChannel.isShutdown()).thenReturn(true);
    when(mockFallbackDelegateChannel.isShutdown()).thenReturn(true);
    when(mockScheduledExecutorService.isShutdown()).thenReturn(true);
    assertTrue(
        "All components shutdown -> isShutdown() should be true.", gcpFallbackChannel.isShutdown());

    // Case 2: Primary is not shutdown.
    when(mockPrimaryDelegateChannel.isShutdown()).thenReturn(false);
    // fallback and exec are still true from previous when().
    assertFalse(
        "Primary is not shutdown -> isShutdown() should be false.",
        gcpFallbackChannel.isShutdown());
    when(mockPrimaryDelegateChannel.isShutdown()).thenReturn(true); // Reset for next case.

    // Case 3: Fallback is not shutdown (primary is shutdown).
    when(mockFallbackDelegateChannel.isShutdown()).thenReturn(false);
    // exec is still true.
    assertFalse(
        "Fallback not shutdown -> isShutdown() should be false.", gcpFallbackChannel.isShutdown());
    when(mockFallbackDelegateChannel.isShutdown()).thenReturn(true); // Reset.

    // Case 4: Executor is not shutdown (primary and fallback are shutdown).
    when(mockScheduledExecutorService.isShutdown()).thenReturn(false);
    assertFalse(
        "Executor not shutdown -> isShutdown() should be false.", gcpFallbackChannel.isShutdown());
  }

  @Test
  public void testIsTerminated_checksAllComponents() {
    initializeChannelAndCaptureTasks(getDefaultOptions());

    // Case 1: All terminated.
    when(mockPrimaryDelegateChannel.isTerminated()).thenReturn(true);
    when(mockFallbackDelegateChannel.isTerminated()).thenReturn(true);
    when(mockScheduledExecutorService.isTerminated()).thenReturn(true);
    assertTrue(
        "All components terminated -> isTerminated() should be true.",
        gcpFallbackChannel.isTerminated());

    // Case 2: Primary not terminated.
    when(mockPrimaryDelegateChannel.isTerminated()).thenReturn(false);
    assertFalse(
        "Primary not terminated -> isTerminated() should be false.",
        gcpFallbackChannel.isTerminated());
    when(mockPrimaryDelegateChannel.isTerminated()).thenReturn(true);

    // Case 3: Fallback not terminated.
    when(mockFallbackDelegateChannel.isTerminated()).thenReturn(false);
    assertFalse(
        "Fallback not terminated -> isTerminated() should be false.",
        gcpFallbackChannel.isTerminated());
    when(mockFallbackDelegateChannel.isTerminated()).thenReturn(true);

    // Case 4: Executor not terminated.
    when(mockScheduledExecutorService.isTerminated()).thenReturn(false);
    assertFalse(
        "Executor not terminated -> isTerminated() should be false.",
        gcpFallbackChannel.isTerminated());
  }

  @Test
  public void testAuthority_usesPrimaryInitially() {
    initializeChannelAndCaptureTasks(getDefaultOptions());
    assertFalse(gcpFallbackChannel.isInFallbackMode());
    assertEquals(primaryAuthority, gcpFallbackChannel.authority());
  }

  @Test
  public void testAuthority_usesFallbackWhenInFallbackMode() {
    GcpFallbackChannelOptions options =
        getDefaultOptionsBuilder().setMinFailedCalls(1).setErrorRateThreshold(0.1f).build();

    initializeChannelAndCaptureTasks(options);

    simulateCall(Status.UNAVAILABLE, false); // Trigger fallback.
    checkErrorRatesTask.run();

    assertTrue(gcpFallbackChannel.isInFallbackMode());
    assertEquals(fallbackAuthority, gcpFallbackChannel.authority());
  }

  @Test
  public void testConstructorWithBuilders_initializesAndBuildsChannels() {
    initializeChannelWithBuildersAndCaptureTasks(
        getDefaultOptions()); // This uses the builder constructor.

    verify(mockPrimaryBuilder).build();
    verify(mockFallbackBuilder).build();
    assertNotNull(gcpFallbackChannel);
    assertFalse("Should not be in fallback mode initially.", gcpFallbackChannel.isInFallbackMode());
    assertEquals(primaryAuthority, gcpFallbackChannel.authority());
  }

  @SuppressWarnings("unchecked")
  @Test
  public void testProbingTasksScheduled_ifConfigured() {
    Function<Channel, String> mockPrimaryProber = mock(Function.class);
    Function<Channel, String> mockFallbackProber = mock(Function.class);

    GcpFallbackChannelOptions options =
        getDefaultOptionsBuilder()
            .setPrimaryProbingFunction(mockPrimaryProber)
            .setFallbackProbingFunction(mockFallbackProber)
            .setPrimaryProbingInterval(Duration.ofSeconds(5))
            .setFallbackProbingInterval(Duration.ofSeconds(10))
            .build();

    initializeChannelAndCaptureTasks(options);
    gcpFallbackChannel.getFallbackState().triggerFallback();

    assertNotNull(primaryProbingTask);
    assertNotNull(fallbackProbingTask);

    primaryProbingTask.run();
    verify(mockPrimaryProber).apply(mockPrimaryDelegateChannel);

    fallbackProbingTask.run();
    verify(mockFallbackProber).apply(mockFallbackDelegateChannel);

    gcpFallbackChannel.shutdown();
    clearInvocations(mockPrimaryProber, mockFallbackProber);
    primaryProbingTask.run();
    fallbackProbingTask.run();
    verify(mockPrimaryProber, never()).apply(any());
    verify(mockFallbackProber, never()).apply(any());
  }

  @Test
  public void testProbing_reportsMetrics() throws InterruptedException {
    Function<Channel, String> mockPrimaryProber =
        channel -> {
          return "test_error";
        };
    Function<Channel, String> mockFallbackProber =
        channel -> {
          return "";
        };

    TestMetricExporter exporter = new TestMetricExporter();
    GcpFallbackChannelOptions options =
        getDefaultOptionsBuilder()
            .setPrimaryProbingFunction(mockPrimaryProber)
            .setFallbackProbingFunction(mockFallbackProber)
            .setPrimaryProbingInterval(Duration.ofSeconds(5))
            .setFallbackProbingInterval(Duration.ofSeconds(10))
            .setGcpFallbackOpenTelemetry(
                GcpFallbackOpenTelemetry.newBuilder()
                    .withSdk(prepareOpenTelemetry(exporter))
                    .build())
            .build();

    initializeChannelAndCaptureTasks(options);
    gcpFallbackChannel.getFallbackState().triggerFallback();

    assertNotNull(primaryProbingTask);
    assertNotNull(fallbackProbingTask);

    primaryProbingTask.run();
    fallbackProbingTask.run();

    TimeUnit.MILLISECONDS.sleep(200);
    List<MetricData> exportedMetrics = exporter.getExportedMetrics();

    assertSumMetrics(
        1,
        exportedMetrics,
        fullMetricName(PROBE_RESULT_METRIC),
        Attributes.of(CHANNEL_NAME, "primary", PROBE_RESULT, "test_error"));
    assertSumMetrics(
        1,
        exportedMetrics,
        fullMetricName(PROBE_RESULT_METRIC),
        Attributes.of(CHANNEL_NAME, "fallback", PROBE_RESULT, ""));
  }

  @Test
  public void testProbing_reportsInitFailureForPrimary() throws InterruptedException {
    Function<Channel, String> mockPrimaryProber =
        channel -> {
          return "test_error";
        };
    Function<Channel, String> mockFallbackProber =
        channel -> {
          return "";
        };

    TestMetricExporter exporter = new TestMetricExporter();
    GcpFallbackChannelOptions options =
        getDefaultOptionsBuilder()
            .setPrimaryProbingFunction(mockPrimaryProber)
            .setFallbackProbingFunction(mockFallbackProber)
            .setPrimaryProbingInterval(Duration.ofSeconds(5))
            .setFallbackProbingInterval(Duration.ofSeconds(10))
            .setGcpFallbackOpenTelemetry(
                GcpFallbackOpenTelemetry.newBuilder()
                    .withSdk(prepareOpenTelemetry(exporter))
                    .build())
            .build();

    initializeChannelWithInvalidPrimaryBuilderAndCaptureTasks(options);

    assertNotNull(primaryProbingTask);
    assertNotNull(fallbackProbingTask);

    primaryProbingTask.run();
    fallbackProbingTask.run();

    TimeUnit.MILLISECONDS.sleep(200);
    List<MetricData> exportedMetrics = exporter.getExportedMetrics();

    assertSumMetrics(
        1,
        exportedMetrics,
        fullMetricName(PROBE_RESULT_METRIC),
        Attributes.of(CHANNEL_NAME, "primary", PROBE_RESULT, INIT_FAILURE_REASON));
    assertSumMetrics(
        1,
        exportedMetrics,
        fullMetricName(PROBE_RESULT_METRIC),
        Attributes.of(CHANNEL_NAME, "fallback", PROBE_RESULT, ""));
  }

  @Test
  public void testProbing_reportsInitFailureForFallback() throws InterruptedException {
    Function<Channel, String> mockPrimaryProber =
        channel -> {
          return "test_error";
        };
    Function<Channel, String> mockFallbackProber =
        channel -> {
          return "";
        };

    TestMetricExporter exporter = new TestMetricExporter();
    GcpFallbackChannelOptions options =
        getDefaultOptionsBuilder()
            .setPrimaryProbingFunction(mockPrimaryProber)
            .setFallbackProbingFunction(mockFallbackProber)
            .setPrimaryProbingInterval(Duration.ofSeconds(5))
            .setFallbackProbingInterval(Duration.ofSeconds(10))
            .setGcpFallbackOpenTelemetry(
                GcpFallbackOpenTelemetry.newBuilder()
                    .withSdk(prepareOpenTelemetry(exporter))
                    .build())
            .build();

    initializeChannelWithInvalidFallbackBuilderAndCaptureTasks(options);

    assertNotNull(primaryProbingTask);
    assertNotNull(fallbackProbingTask);

    primaryProbingTask.run();
    fallbackProbingTask.run();

    TimeUnit.MILLISECONDS.sleep(200);
    List<MetricData> exportedMetrics = exporter.getExportedMetrics();

    assertSumMetrics(
        0,
        exportedMetrics,
        fullMetricName(PROBE_RESULT_METRIC),
        Attributes.of(CHANNEL_NAME, "primary", PROBE_RESULT, "test_error"));
    assertSumMetrics(
        1,
        exportedMetrics,
        fullMetricName(PROBE_RESULT_METRIC),
        Attributes.of(CHANNEL_NAME, "fallback", PROBE_RESULT, INIT_FAILURE_REASON));
  }

  @Test
  public void testConstructor_failsWhenOptionsIsNull() {
    assertThrows(
        NullPointerException.class,
        () ->
            gcpFallbackChannel =
                new GcpFallbackChannel(
                    null, mockPrimaryDelegateChannel, mockFallbackDelegateChannel));
    assertThrows(
        NullPointerException.class,
        () ->
            gcpFallbackChannel =
                new GcpFallbackChannel(null, mockPrimaryBuilder, mockFallbackBuilder));
  }

  @Test
  public void testConstructor_failsWhenPrimaryIsNull() {
    assertThrows(
        NullPointerException.class,
        () ->
            gcpFallbackChannel =
                new GcpFallbackChannel(getDefaultOptions(), null, mockFallbackDelegateChannel));
    assertThrows(
        NullPointerException.class,
        () ->
            gcpFallbackChannel =
                new GcpFallbackChannel(getDefaultOptions(), null, mockFallbackBuilder));
  }

  @Test
  public void testConstructor_failsWhenFallbackIsNull() {
    assertThrows(
        NullPointerException.class,
        () ->
            gcpFallbackChannel =
                new GcpFallbackChannel(getDefaultOptions(), mockPrimaryBuilder, null));
    assertThrows(
        NullPointerException.class,
        () ->
            gcpFallbackChannel =
                new GcpFallbackChannel(getDefaultOptions(), mockPrimaryBuilder, null));
  }

  @Test
  public void testConstructor_failsWhenBothBuildersFail() {
    assertThrows(
        RuntimeException.class,
        () ->
            gcpFallbackChannel =
                new GcpFallbackChannel(
                    getDefaultOptions(), mockPrimaryInvalidBuilder, mockFallbackInvalidBuilder));
  }

  @SuppressWarnings({"unchecked"})
  private void simulateCallOnChannel(
      GcpFallbackChannel channel,
      Status statusToReturn,
      ManagedChannel primaryDelegate,
      ManagedChannel fallbackDelegate,
      ClientCall<Object, Object> primaryCall,
      ClientCall<Object, Object> fallbackCall,
      boolean expectFallbackRouting) {
    final ClientCall.Listener<Object> dummyCallListener = mock(ClientCall.Listener.class);
    final Metadata requestHeaders = new Metadata();

    ClientCall<Object, Object> testCall = channel.newCall(methodDescriptor, callOptions);
    assertNotNull(testCall);

    ClientCall<Object, Object> targetCall;
    if (expectFallbackRouting) {
      verify(fallbackDelegate).newCall(methodDescriptor, callOptions);
      verify(primaryDelegate, never()).newCall(methodDescriptor, callOptions);
      targetCall = fallbackCall;
    } else {
      verify(primaryDelegate).newCall(methodDescriptor, callOptions);
      verify(fallbackDelegate, never()).newCall(methodDescriptor, callOptions);
      targetCall = primaryCall;
    }

    testCall.start(dummyCallListener, requestHeaders);

    ArgumentCaptor<ClientCall.Listener<Object>> delegateListenerCaptor =
        ArgumentCaptor.forClass(ClientCall.Listener.class);
    verify(targetCall).start(delegateListenerCaptor.capture(), eq(requestHeaders));
    delegateListenerCaptor.getValue().onClose(statusToReturn, new Metadata());

    clearInvocations(primaryDelegate, fallbackDelegate, targetCall);
  }

  @Test
  public void testSharedState_coordinatedFailover() {
    ScheduledExecutorService mockExec = mock(ScheduledExecutorService.class);
    GcpFallbackState sharedState = new GcpFallbackState();
    GcpFallbackChannelOptions options =
        getDefaultOptionsBuilder()
            .setSharedState(sharedState)
            .setSharedExecutorService(mockExec)
            .setMinFailedCalls(3)
            .setErrorRateThreshold(0.5f)
            .build();

    ArgumentCaptor<Runnable> taskCaptor = ArgumentCaptor.forClass(Runnable.class);

    GcpFallbackChannel channel1 =
        new GcpFallbackChannel(options, mockPrimaryBuilder, mockFallbackBuilder);
    GcpFallbackChannel channel2 =
        new GcpFallbackChannel(options, mockPrimaryBuilder, mockFallbackBuilder);

    try {
      // Both channels share the same state, so only 1 evaluation loop is scheduled
      verify(mockExec)
          .scheduleAtFixedRate(
              taskCaptor.capture(),
              eq(options.getPeriod().toMillis()),
              eq(options.getPeriod().toMillis()),
              eq(MILLISECONDS));
      Runnable checkErrorRates = taskCaptor.getValue();

      assertFalse(channel1.isInFallbackMode());
      assertFalse(channel2.isInFallbackMode());

      simulateCallOnChannel(
          channel1,
          Status.UNAVAILABLE,
          mockPrimaryDelegateChannel,
          mockFallbackDelegateChannel,
          mockPrimaryClientCall,
          mockFallbackClientCall,
          false);
      simulateCallOnChannel(
          channel1,
          Status.UNAVAILABLE,
          mockPrimaryDelegateChannel,
          mockFallbackDelegateChannel,
          mockPrimaryClientCall,
          mockFallbackClientCall,
          false);
      simulateCallOnChannel(
          channel2,
          Status.UNAVAILABLE,
          mockPrimaryDelegateChannel,
          mockFallbackDelegateChannel,
          mockPrimaryClientCall,
          mockFallbackClientCall,
          false);

      checkErrorRates.run();

      assertTrue(channel1.isInFallbackMode());
      assertTrue(channel2.isInFallbackMode());

      // Subsequent call on Channel 2 routes to fallback channel
      simulateCallOnChannel(
          channel2,
          Status.OK,
          mockPrimaryDelegateChannel,
          mockFallbackDelegateChannel,
          mockPrimaryClientCall,
          mockFallbackClientCall,
          true);
    } finally {
      channel1.shutdownNow();
      channel2.shutdownNow();
    }
    verify(mockExec, never()).shutdown();
    verify(mockExec, never()).shutdownNow();
  }

  @Test
  public void testSharedState_channelShutdownLeavesSiblingChannelsFunctional()
      throws InterruptedException {
    ScheduledExecutorService mockExec1 = mock(ScheduledExecutorService.class);
    GcpFallbackState sharedState = new GcpFallbackState(mockExec1);
    GcpFallbackChannelOptions options =
        getDefaultOptionsBuilder().setSharedState(sharedState).build();

    when(mockPrimaryDelegateChannel.awaitTermination(anyLong(), any(TimeUnit.class)))
        .thenReturn(true);
    when(mockFallbackDelegateChannel.awaitTermination(anyLong(), any(TimeUnit.class)))
        .thenReturn(true);
    when(mockPrimaryDelegateChannel.isShutdown()).thenReturn(true);
    when(mockFallbackDelegateChannel.isShutdown()).thenReturn(true);
    when(mockPrimaryDelegateChannel.isTerminated()).thenReturn(true);
    when(mockFallbackDelegateChannel.isTerminated()).thenReturn(true);

    GcpFallbackChannel channel1 =
        new GcpFallbackChannel(options, mockPrimaryBuilder, mockFallbackBuilder);
    GcpFallbackChannel channel2 =
        new GcpFallbackChannel(options, mockPrimaryBuilder, mockFallbackBuilder);

    try {
      // Shutting down channel1 completes its lifecycle without shutting down the shared executor
      channel1.shutdown();
      assertTrue(channel1.isShutdown());
      assertTrue(channel1.isTerminated());
      assertTrue(channel1.awaitTermination(1, TimeUnit.SECONDS));
      verify(mockExec1, never()).shutdown();
      verify(mockExec1, never()).awaitTermination(anyLong(), any(TimeUnit.class));

      // Channel 2 can still transition and read shared fallback state
      sharedState.triggerFallback();
      assertTrue(channel2.isInFallbackMode());
    } finally {
      channel2.shutdownNow();
      sharedState.shutdown();
      verify(mockExec1).shutdown();
      assertNull(sharedState.scheduleTask(() -> {}, 1, 1, TimeUnit.SECONDS));
    }
  }

  @Test
  public void testSharedState_probingRequiresBothCountAndDurationToRecover() {
    ScheduledExecutorService mockExec = mock(ScheduledExecutorService.class);
    AtomicBoolean probeOk = new AtomicBoolean(true);
    AtomicLong fakeNanos = new AtomicLong(1_000_000_000L);
    Duration minDuration = Duration.ofMinutes(9);
    try (GcpFallbackState sharedState = new GcpFallbackState(mockExec)) {
      GcpFallbackChannelOptions options =
          sharedRecoveryOptions(sharedState)
              .setPrimaryProbingFunction(channel -> probeOk.get() ? "" : "UNAVAILABLE")
              .setMinPrimaryProbeSuccessCount(2)
              .setMinPrimaryProbeSuccessDuration(minDuration)
              .build();
      GcpFallbackChannel channel1 = newChannel(options);
      GcpFallbackChannel channel2 = newChannel(options);
      channel1.setNanoTimeSupplier(fakeNanos::get);
      channel2.setNanoTimeSupplier(fakeNanos::get);

      List<Runnable> probes = captureProbeTasks(mockExec, options.getPrimaryProbingInterval(), 2);
      Runnable probeTask1 = probes.get(0);
      Runnable probeTask2 = probes.get(1);

      assertFalse(channel1.isInFallbackMode());
      probeTask1.run();
      assertEquals(0, channel1.getPrimaryProbeSuccesses());

      sharedState.triggerFallback();
      assertTrue(channel1.isInFallbackMode());
      assertTrue(channel2.isInFallbackMode());

      probeTask1.run();
      assertEquals(1, channel1.getPrimaryProbeSuccesses());
      probeOk.set(false);
      probeTask2.run();
      assertEquals(1, channel1.getPrimaryProbeSuccesses());
      assertEquals(0, channel2.getPrimaryProbeSuccesses());

      probeTask1.run();
      assertEquals(0, channel1.getPrimaryProbeSuccesses());

      probeOk.set(true);
      probeTask1.run();
      fakeNanos.addAndGet(minDuration.toNanos() - 1);
      probeTask1.run();
      assertTrue(channel1.isInFallbackMode());
      assertEquals(2, channel1.getPrimaryProbeSuccesses());

      fakeNanos.addAndGet(1);
      probeTask1.run();
      assertFalse(channel1.isInFallbackMode());
      assertFalse(sharedState.isInFallbackMode());
      assertTrue(channel2.isInFallbackMode());
      assertEquals(0, channel1.getPrimaryProbeSuccesses());

      // Canary completes a Status.Code.OK RPC to unlock sibling recovery.
      simulateDefaultPrimaryCall(channel1, Status.OK);

      probeTask2.run();
      assertTrue(channel2.isInFallbackMode());
      fakeNanos.addAndGet(minDuration.toNanos());
      probeTask2.run();
      assertFalse(channel2.isInFallbackMode());
      assertEquals(0, channel2.getPrimaryProbeSuccesses());
    }
  }

  @Test
  public void testNotifyWhenStateChangedTriggeredOnFallbackAndRecovery() {
    GcpFallbackState sharedState = new GcpFallbackState(mockScheduledExecutorService);
    GcpFallbackChannelOptions options = sharedRecoveryOptions(sharedState).build();
    gcpFallbackChannel =
        new GcpFallbackChannel(options, mockPrimaryDelegateChannel, mockFallbackDelegateChannel);
    GcpFallbackChannel sibling =
        track(
            new GcpFallbackChannel(
                options, mock(ManagedChannel.class), mock(ManagedChannel.class)));

    AtomicLong callbackCount = new AtomicLong(0);
    AtomicLong siblingCallbackCount = new AtomicLong(0);
    ArgumentCaptor<Runnable> primaryCallbackCaptor = ArgumentCaptor.forClass(Runnable.class);

    gcpFallbackChannel.notifyWhenStateChanged(
        ConnectivityState.TRANSIENT_FAILURE, callbackCount::incrementAndGet);
    verify(mockPrimaryDelegateChannel)
        .notifyWhenStateChanged(
            eq(ConnectivityState.TRANSIENT_FAILURE), primaryCallbackCaptor.capture());
    assertEquals(0, callbackCount.get());

    sharedState.triggerFallback();
    assertEquals(1, callbackCount.get());
    primaryCallbackCaptor.getValue().run();
    assertEquals(1, callbackCount.get());

    ArgumentCaptor<Runnable> fallbackCallbackCaptor = ArgumentCaptor.forClass(Runnable.class);
    gcpFallbackChannel.notifyWhenStateChanged(
        ConnectivityState.READY, callbackCount::incrementAndGet);
    sibling.notifyWhenStateChanged(ConnectivityState.READY, siblingCallbackCount::incrementAndGet);
    verify(mockFallbackDelegateChannel)
        .notifyWhenStateChanged(eq(ConnectivityState.READY), fallbackCallbackCaptor.capture());

    gcpFallbackChannel.recordPrimaryProbeResult(true);
    assertEquals(2, callbackCount.get());
    assertEquals(0, siblingCallbackCount.get());
    fallbackCallbackCaptor.getValue().run();
    assertEquals(2, callbackCount.get());

    // Canary completes a Status.Code.OK RPC to unlock sibling recovery.
    simulateCall(Status.OK, false);

    sibling.recordPrimaryProbeResult(true);
    assertEquals(1, siblingCallbackCount.get());
  }

  @Test
  public void testCheckErrorRates_doesNotTriggerFallbackWhenFallbackChannelIsNull() {
    GcpFallbackChannelOptions options =
        getDefaultOptionsBuilder().setMinFailedCalls(1).setErrorRateThreshold(0.1f).build();
    initializeChannelWithInvalidFallbackBuilderAndCaptureTasks(options);

    simulateCall(Status.UNAVAILABLE, false);
    simulateCall(Status.UNAVAILABLE, false);

    assertNotNull("checkErrorRates must be scheduled.", checkErrorRatesTask);
    checkErrorRatesTask.run();

    assertFalse(
        "fallbackState must not transition to fallback mode if fallbackChannel is null",
        gcpFallbackChannel.getFallbackState().isInFallbackMode());
  }

  @Test
  public void testSharedState_probingRequiresMultipleRoundsNotParallelSum() {
    ScheduledExecutorService mockExec = mock(ScheduledExecutorService.class);
    try (GcpFallbackState sharedState = new GcpFallbackState(mockExec)) {
      GcpFallbackChannelOptions options =
          getDefaultOptionsBuilder()
              .setSharedState(sharedState)
              .setEnableRecovery(true)
              .setPrimaryProbingFunction(channel -> "")
              .setMinPrimaryProbeSuccessCount(2)
              .setMinPrimaryProbeSuccessDuration(Duration.ZERO)
              .build();
      GcpFallbackChannel channel1 =
          new GcpFallbackChannel(options, mockPrimaryBuilder, mockFallbackBuilder);
      GcpFallbackChannel channel2 =
          new GcpFallbackChannel(options, mockPrimaryBuilder, mockFallbackBuilder);

      try {
        List<Runnable> probes = captureProbeTasks(mockExec, options.getPrimaryProbingInterval(), 2);
        Runnable probeTask1 = probes.get(0);
        Runnable probeTask2 = probes.get(1);

        sharedState.triggerFallback();
        assertTrue(channel1.isInFallbackMode());
        assertTrue(channel2.isInFallbackMode());

        // Round 1: Channel 1 and Channel 2 each probe once
        probeTask1.run();
        probeTask2.run();

        assertTrue(
            "Channels should not recover after a single round of probing across channels",
            channel1.isInFallbackMode());
        assertTrue(channel2.isInFallbackMode());
        assertEquals(1, channel1.getPrimaryProbeSuccesses());
        assertEquals(1, channel2.getPrimaryProbeSuccesses());
      } finally {
        channel1.shutdownNow();
        channel2.shutdownNow();
      }
    }
    verify(mockExec).shutdown();
  }

  @Test
  public void testSharedState_reFailoverDuringPartialRecoveryResetsProbeCounts() {
    ScheduledExecutorService mockExec = mock(ScheduledExecutorService.class);
    TestMetricExporter exporter = new TestMetricExporter();
    try (OpenTelemetrySdk openTelemetry = prepareOpenTelemetry(exporter);
        GcpFallbackState sharedState = new GcpFallbackState(mockExec)) {
      GcpFallbackChannelOptions options =
          sharedRecoveryOptions(sharedState)
              .setMinFailedCalls(1)
              .setErrorRateThreshold(1.0f)
              .setPrimaryProbingFunction(channel -> "")
              .setMinPrimaryProbeSuccessCount(2)
              .setGcpFallbackOpenTelemetry(
                  GcpFallbackOpenTelemetry.newBuilder().withSdk(openTelemetry).build())
              .build();
      GcpFallbackChannel channel1 = newChannel(options);
      GcpFallbackChannel channel2 = newChannel(options);

      Runnable checkErrorRates = captureEvalTask(mockExec, options.getPeriod());
      List<Runnable> probes = captureProbeTasks(mockExec, options.getPrimaryProbingInterval(), 2);
      Runnable probeTask1 = probes.get(0);
      Runnable probeTask2 = probes.get(1);

      simulateDefaultPrimaryCall(channel1, Status.UNAVAILABLE);
      checkErrorRates.run();
      assertTrue(channel1.isInFallbackMode());
      assertTrue(channel2.isInFallbackMode());

      probeTask1.run();
      probeTask1.run();
      probeTask2.run();
      assertFalse(channel1.isInFallbackMode());
      assertFalse(sharedState.isInFallbackMode());
      assertTrue(channel2.isInFallbackMode());
      assertEquals(1, channel2.getPrimaryProbeSuccesses());

      simulateDefaultPrimaryCall(channel1, Status.UNAVAILABLE);
      checkErrorRates = captureLatestEvalTask(mockExec, options.getPeriod(), 2);
      checkErrorRates.run();
      assertTrue(channel1.isInFallbackMode());
      assertEquals(0, channel1.getPrimaryProbeSuccesses());
      assertTrue(channel2.isInFallbackMode());
      assertEquals(0, channel2.getPrimaryProbeSuccesses());

      probeTask2.run();
      assertTrue(channel2.isInFallbackMode());
      assertEquals(1, channel2.getPrimaryProbeSuccesses());
      probeTask2.run();
      assertFalse(channel2.isInFallbackMode());
      assertFalse(sharedState.isInFallbackMode());
      // Canary verifies recovery with Status.Code.OK before sibling can recover.
      simulateDefaultPrimaryCall(channel2, Status.OK);
      probeTask1.run();
      probeTask1.run();
      assertFalse(channel1.isInFallbackMode());

      openTelemetry.getSdkMeterProvider().forceFlush().join(5, TimeUnit.SECONDS);
      List<MetricData> metrics = exporter.getExportedMetrics();
      assertSumMetrics(
          2,
          metrics,
          fullMetricName(FALLBACK_COUNT_METRIC),
          Attributes.of(FROM_CHANNEL_NAME, "primary", TO_CHANNEL_NAME, "fallback"));
      assertSumMetrics(
          2,
          metrics,
          fullMetricName(FALLBACK_COUNT_METRIC),
          Attributes.of(FROM_CHANNEL_NAME, "fallback", TO_CHANNEL_NAME, "primary"));
    }
  }

  @Test
  public void testSharedState_inFlightProbeDoesNotRecoverIntoNewFallbackEpisode() {
    ScheduledExecutorService mockExec = mock(ScheduledExecutorService.class);
    AtomicReference<Runnable> duringNextProbe = new AtomicReference<>();
    try (GcpFallbackState sharedState = new GcpFallbackState(mockExec)) {
      GcpFallbackChannelOptions options =
          sharedRecoveryOptions(sharedState)
              .setMinFailedCalls(1)
              .setErrorRateThreshold(1.0f)
              .setPrimaryProbingFunction(
                  channel -> {
                    Runnable hook = duringNextProbe.getAndSet(null);
                    if (hook != null) {
                      hook.run();
                    }
                    return "";
                  })
              .setMinPrimaryProbeSuccessCount(2)
              .build();
      GcpFallbackChannel channel1 = newChannel(options);
      GcpFallbackChannel channel2 = newChannel(options);

      Runnable checkErrorRates = captureEvalTask(mockExec, options.getPeriod());
      List<Runnable> probes = captureProbeTasks(mockExec, options.getPrimaryProbingInterval(), 2);
      Runnable probeTask1 = probes.get(0);
      Runnable probeTask2 = probes.get(1);

      simulateDefaultPrimaryCall(channel1, Status.UNAVAILABLE);
      checkErrorRates.run();
      long episode1 = sharedState.getFallbackEpoch();
      probeTask1.run();
      probeTask1.run();
      probeTask2.run();
      assertFalse(channel1.isInFallbackMode());
      assertFalse(sharedState.isInFallbackMode());
      assertEquals(1, channel2.getPrimaryProbeSuccesses());

      Runnable rearmedCheckErrorRates = captureLatestEvalTask(mockExec, options.getPeriod(), 2);
      duringNextProbe.set(
          () -> {
            simulateDefaultPrimaryCall(channel1, Status.UNAVAILABLE);
            rearmedCheckErrorRates.run();
          });
      probeTask2.run();
      assertTrue(sharedState.getFallbackEpoch() > episode1);
      assertTrue(sharedState.isInFallbackMode());
      assertTrue(channel1.isInFallbackMode());
      assertTrue(channel2.isInFallbackMode());
      assertEquals(0, channel2.getPrimaryProbeSuccesses());

      probeTask2.run();
      assertTrue(channel2.isInFallbackMode());
      assertEquals(1, channel2.getPrimaryProbeSuccesses());
      probeTask2.run();
      assertFalse(channel2.isInFallbackMode());
      assertFalse(sharedState.isInFallbackMode());
    }
  }

  @Test
  public void testSharedState_registrationUnregistrationAndStaleRecovery() {
    ScheduledExecutorService mockExec = mock(ScheduledExecutorService.class);
    try (GcpFallbackState sharedState = new GcpFallbackState(mockExec)) {
      GcpFallbackChannelOptions options = sharedRecoveryOptions(sharedState).build();
      GcpFallbackChannel channel1 = newChannel(options);
      assertEquals(1, sharedState.getRegisteredChannelCount());

      sharedState.triggerFallback();
      long episode1Epoch = sharedState.getFallbackEpoch();
      GcpFallbackChannel channel2 = newChannel(options);
      assertEquals(2, sharedState.getRegisteredChannelCount());
      assertTrue(channel1.isInFallbackMode());
      assertTrue(channel2.isInFallbackMode());

      channel1.recordPrimaryProbeResult(true);
      simulateDefaultPrimaryCall(channel1, Status.OK);
      channel2.recordPrimaryProbeResult(true);
      assertFalse(sharedState.isInFallbackMode());
      sharedState.triggerFallback();
      long episode2Epoch = sharedState.getFallbackEpoch();
      assertTrue(episode2Epoch > episode1Epoch);
      sharedState.tryRecoverChannel(channel1, episode1Epoch);
      assertTrue(sharedState.isInFallbackMode());

      channel1.shutdownNow();
      assertEquals(1, sharedState.getRegisteredChannelCount());
      sharedState.tryRecoverChannel(channel1, episode2Epoch);
      assertTrue(sharedState.isInFallbackMode());

      channel2.recordPrimaryProbeResult(true);
      assertFalse(channel2.isInFallbackMode());
      assertFalse(sharedState.isInFallbackMode());
    }
  }

  @Test
  public void testGetState_delegatesToActiveChannel() {
    GcpFallbackChannelOptions options =
        getDefaultOptionsBuilder().setMinFailedCalls(1).setErrorRateThreshold(0.1f).build();
    initializeChannelAndCaptureTasks(options);

    when(mockPrimaryDelegateChannel.getState(true)).thenReturn(ConnectivityState.READY);
    when(mockFallbackDelegateChannel.getState(false)).thenReturn(ConnectivityState.IDLE);

    assertEquals(ConnectivityState.READY, gcpFallbackChannel.getState(true));
    verify(mockPrimaryDelegateChannel).getState(true);
    verify(mockFallbackDelegateChannel, never()).getState(any(Boolean.class));

    simulateCall(Status.UNAVAILABLE, false);
    checkErrorRatesTask.run();
    assertTrue(gcpFallbackChannel.isInFallbackMode());

    assertEquals(ConnectivityState.IDLE, gcpFallbackChannel.getState(false));
    verify(mockFallbackDelegateChannel).getState(false);
  }

  @Test
  public void testSharedState_inFlightFailedProbeFromStaleEpochDoesNotResetNewStreak() {
    ScheduledExecutorService mockExec = mock(ScheduledExecutorService.class);
    AtomicReference<Runnable> duringNextProbe = new AtomicReference<>();
    try (GcpFallbackState sharedState = new GcpFallbackState(mockExec)) {
      GcpFallbackChannelOptions options =
          sharedRecoveryOptions(sharedState)
              .setMinFailedCalls(1)
              .setErrorRateThreshold(1.0f)
              .setPrimaryProbingFunction(
                  channel -> {
                    Runnable hook = duringNextProbe.getAndSet(null);
                    if (hook != null) {
                      hook.run();
                      return "UNAVAILABLE";
                    }
                    return "";
                  })
              .setMinPrimaryProbeSuccessCount(2)
              .build();
      GcpFallbackChannel channel1 = newChannel(options);
      GcpFallbackChannel channel2 = newChannel(options);

      Runnable checkErrorRates = captureEvalTask(mockExec, options.getPeriod());
      List<Runnable> probes = captureProbeTasks(mockExec, options.getPrimaryProbingInterval(), 2);
      Runnable probeTask1 = probes.get(0);
      Runnable probeTask2 = probes.get(1);

      simulateDefaultPrimaryCall(channel1, Status.UNAVAILABLE);
      checkErrorRates.run();
      probeTask1.run();
      probeTask1.run();
      assertFalse(channel1.isInFallbackMode());

      Runnable rearmedCheckErrorRates = captureLatestEvalTask(mockExec, options.getPeriod(), 2);
      duringNextProbe.set(
          () -> {
            simulateDefaultPrimaryCall(channel1, Status.UNAVAILABLE);
            rearmedCheckErrorRates.run();
            channel2.recordPrimaryProbeResult(true);
          });
      probeTask2.run();

      assertTrue(channel2.isInFallbackMode());
      assertEquals(1, channel2.getPrimaryProbeSuccesses());
    }
  }

  @Test
  public void testSharedState_channelRegisteredDuringCanaryRecoveryStartsInFallbackUntilVerified() {
    ScheduledExecutorService mockExec = mock(ScheduledExecutorService.class);
    try (GcpFallbackState sharedState = new GcpFallbackState(mockExec)) {
      GcpFallbackChannelOptions options = sharedRecoveryOptions(sharedState).build();
      GcpFallbackChannel channel1 = newChannel(options);
      GcpFallbackChannel channel2 = newChannel(options);

      sharedState.triggerFallback();
      assertTrue(channel1.isInFallbackMode());
      assertTrue(channel2.isInFallbackMode());

      // Canary recovers, but recovery is not yet verified by a real Status.Code.OK RPC.
      channel1.recordPrimaryProbeResult(true);
      assertFalse(sharedState.isInFallbackMode());
      assertFalse(channel1.isInFallbackMode());
      assertTrue(channel2.isInFallbackMode());

      // Channel registered while canary is unverified starts in fallback mode.
      GcpFallbackChannel channel3 = newChannel(options);
      assertTrue(channel3.isInFallbackMode());

      // Once canary completes a Status.Code.OK RPC, newly registered channels start on primary.
      simulateDefaultPrimaryCall(channel1, Status.OK);
      GcpFallbackChannel channel4 = newChannel(options);
      assertFalse(channel4.isInFallbackMode());
    }
  }

  @Test
  public void testSharedState_probeAfterShutdownDoesNotRecoverOrFlipPool() {
    ScheduledExecutorService mockExec = mock(ScheduledExecutorService.class);
    try (GcpFallbackState sharedState = new GcpFallbackState(mockExec)) {
      GcpFallbackChannelOptions options = sharedRecoveryOptions(sharedState).build();
      GcpFallbackChannel channel1 = newChannel(options);
      GcpFallbackChannel channel2 = newChannel(options);

      sharedState.triggerFallback();
      assertTrue(sharedState.isInFallbackMode());

      channel1.shutdown();
      channel1.recordPrimaryProbeResult(true);
      assertTrue(sharedState.isInFallbackMode());
      assertTrue(channel2.isInFallbackMode());
    }
  }

  @Test
  @SuppressWarnings({"unchecked", "rawtypes"})
  public void testSharedState_firstRecoveryClearsPrimaryCountersAndRearmsEvaluation() {
    ScheduledExecutorService mockExec = mock(ScheduledExecutorService.class);
    ScheduledFuture<?> initialEvalFuture = mock(ScheduledFuture.class);
    ScheduledFuture<?> rearmedEvalFuture = mock(ScheduledFuture.class);
    when(mockExec.scheduleAtFixedRate(any(Runnable.class), anyLong(), anyLong(), eq(MILLISECONDS)))
        .thenReturn((ScheduledFuture) initialEvalFuture, (ScheduledFuture) rearmedEvalFuture);

    try (GcpFallbackState sharedState = new GcpFallbackState(mockExec)) {
      GcpFallbackChannelOptions options =
          sharedRecoveryOptions(sharedState)
              .setMinFailedCalls(1)
              .setErrorRateThreshold(1.0f)
              .build();
      GcpFallbackChannel channel1 = newChannel(options);

      sharedState.triggerFallback();
      sharedState.getPrimaryFailures().increment();
      assertEquals(1, sharedState.getPrimaryFailures().sum());

      channel1.recordPrimaryProbeResult(true);
      assertFalse(sharedState.isInFallbackMode());
      assertEquals(0, sharedState.getPrimaryFailures().sum());
      assertEquals(0, sharedState.getPrimarySuccesses().sum());

      verify(initialEvalFuture).cancel(false);
      verify(mockExec, times(2))
          .scheduleAtFixedRate(
              any(Runnable.class),
              eq(options.getPeriod().toMillis()),
              eq(options.getPeriod().toMillis()),
              eq(MILLISECONDS));
    }
  }

  @Test
  public void testSharedState_probeDurationUsesProbeStartTime() {
    ScheduledExecutorService mockExec = mock(ScheduledExecutorService.class);
    AtomicLong fakeNanos = new AtomicLong(1_000_000_000L);
    Duration minDuration = Duration.ofMinutes(10);
    AtomicLong probeCallNum = new AtomicLong(0);
    try (GcpFallbackState sharedState = new GcpFallbackState(mockExec)) {
      GcpFallbackChannelOptions options =
          sharedRecoveryOptions(sharedState)
              .setPrimaryProbingFunction(
                  channel -> {
                    long latencyMs = probeCallNum.incrementAndGet() == 1 ? 500L : 1L;
                    fakeNanos.addAndGet(TimeUnit.MILLISECONDS.toNanos(latencyMs));
                    return "";
                  })
              .setMinPrimaryProbeSuccessCount(2)
              .setMinPrimaryProbeSuccessDuration(minDuration)
              .build();
      GcpFallbackChannel channel = newChannel(options);
      channel.setNanoTimeSupplier(fakeNanos::get);
      Runnable probeTask =
          captureProbeTasks(mockExec, options.getPrimaryProbingInterval(), 1).get(0);

      sharedState.triggerFallback();

      long probe1Start = fakeNanos.get();
      probeTask.run();
      assertTrue(channel.isInFallbackMode());

      fakeNanos.set(probe1Start + minDuration.toNanos());
      probeTask.run();
      assertFalse(channel.isInFallbackMode());
    }
  }

  @Test
  public void
      testSharedState_unregisteringSoleRecoveredChannelRestoresFallbackWithoutDoubleCount() {
    ScheduledExecutorService mockExec = mock(ScheduledExecutorService.class);
    TestMetricExporter exporter = new TestMetricExporter();
    try (OpenTelemetrySdk openTelemetry = prepareOpenTelemetry(exporter);
        GcpFallbackState sharedState = new GcpFallbackState(mockExec)) {
      GcpFallbackChannelOptions options =
          sharedRecoveryOptions(sharedState)
              .setMinFailedCalls(1)
              .setErrorRateThreshold(1.0f)
              .setPrimaryProbingFunction(channel -> "")
              .setMinPrimaryProbeSuccessCount(2)
              .setGcpFallbackOpenTelemetry(
                  GcpFallbackOpenTelemetry.newBuilder().withSdk(openTelemetry).build())
              .build();
      GcpFallbackChannel channel1 = newChannel(options);
      GcpFallbackChannel channel2 = newChannel(options);

      Runnable checkErrorRates = captureEvalTask(mockExec, options.getPeriod());
      List<Runnable> probes = captureProbeTasks(mockExec, options.getPrimaryProbingInterval(), 2);
      Runnable probeTask1 = probes.get(0);
      Runnable probeTask2 = probes.get(1);

      simulateDefaultPrimaryCall(channel1, Status.UNAVAILABLE);
      checkErrorRates.run();
      long epoch1 = sharedState.getFallbackEpoch();
      assertTrue(sharedState.isInFallbackMode());
      assertTrue(channel1.isInFallbackMode());
      assertTrue(channel2.isInFallbackMode());

      probeTask1.run();
      probeTask1.run();
      probeTask2.run();
      assertFalse(channel1.isInFallbackMode());
      assertFalse(sharedState.isInFallbackMode());
      assertTrue(channel2.isInFallbackMode());
      assertEquals(1, channel2.getPrimaryProbeSuccesses());

      channel1.shutdown();
      assertTrue(sharedState.isInFallbackMode());
      assertEquals(epoch1, sharedState.getFallbackEpoch());
      assertEquals(1, channel2.getPrimaryProbeSuccesses());

      GcpFallbackChannel channel3 = newChannel(options);
      assertTrue(channel3.isInFallbackMode());

      probeTask2.run();
      assertFalse(channel2.isInFallbackMode());
      assertFalse(sharedState.isInFallbackMode());
      assertTrue(channel3.isInFallbackMode());

      openTelemetry.getSdkMeterProvider().forceFlush().join(5, TimeUnit.SECONDS);
      List<MetricData> metrics = exporter.getExportedMetrics();
      assertSumMetrics(
          1,
          metrics,
          fullMetricName(FALLBACK_COUNT_METRIC),
          Attributes.of(FROM_CHANNEL_NAME, "primary", TO_CHANNEL_NAME, "fallback"));
      assertSumMetrics(
          1,
          metrics,
          fullMetricName(FALLBACK_COUNT_METRIC),
          Attributes.of(FROM_CHANNEL_NAME, "fallback", TO_CHANNEL_NAME, "primary"));

      simulateDefaultPrimaryCall(channel2, Status.UNAVAILABLE);
      checkErrorRates = captureLatestEvalTask(mockExec, options.getPeriod(), 3);
      checkErrorRates.run();
      assertTrue(sharedState.getFallbackEpoch() > epoch1);
      assertTrue(sharedState.isInFallbackMode());
      probeTask2.run();
      probeTask2.run();
      assertFalse(channel2.isInFallbackMode());
      assertFalse(sharedState.isInFallbackMode());

      openTelemetry.getSdkMeterProvider().forceFlush().join(5, TimeUnit.SECONDS);
      List<MetricData> updatedMetrics = exporter.getExportedMetrics();
      assertSumMetrics(
          2,
          updatedMetrics,
          fullMetricName(FALLBACK_COUNT_METRIC),
          Attributes.of(FROM_CHANNEL_NAME, "primary", TO_CHANNEL_NAME, "fallback"));
      assertSumMetrics(
          2,
          updatedMetrics,
          fullMetricName(FALLBACK_COUNT_METRIC),
          Attributes.of(FROM_CHANNEL_NAME, "fallback", TO_CHANNEL_NAME, "primary"));
    }
  }

  @Test
  public void testExecutors_defaultOwnedSplitPoolsAndShutdown() {
    ScheduledExecutorService evalExec;
    ScheduledExecutorService probeExec;
    try (GcpFallbackState stateForShutdown = new GcpFallbackState()) {
      GcpFallbackChannelOptions options =
          getDefaultOptionsBuilder()
              .setSharedState(stateForShutdown)
              .setPrimaryProbingFunction(channel -> "")
              .setFallbackProbingFunction(channel -> "")
              .build();
      GcpFallbackChannel channel = newChannel(options);
      evalExec = stateForShutdown.getEvaluationExecutorService();
      probeExec = stateForShutdown.getProbeExecutorService();
      assertTrue(evalExec instanceof ScheduledThreadPoolExecutor);
      assertTrue(probeExec instanceof ScheduledThreadPoolExecutor);
      assertNotSame(evalExec, probeExec);
      assertEquals(1, ((ScheduledThreadPoolExecutor) evalExec).getCorePoolSize());
      assertTrue(((ScheduledThreadPoolExecutor) evalExec).getRemoveOnCancelPolicy());
      assertEquals(2, ((ScheduledThreadPoolExecutor) probeExec).getCorePoolSize());
      assertTrue(((ScheduledThreadPoolExecutor) probeExec).getRemoveOnCancelPolicy());

      channel.shutdown();
      stateForShutdown.shutdown();
      assertTrue(evalExec.isShutdown());
      assertTrue(probeExec.isShutdown());
      assertNull(stateForShutdown.scheduleProbeTask(() -> {}, 1, 1, TimeUnit.SECONDS));
    }

    try (GcpFallbackState stateForShutdownNow = new GcpFallbackState()) {
      GcpFallbackChannelOptions options =
          getDefaultOptionsBuilder()
              .setSharedState(stateForShutdownNow)
              .setPrimaryProbingFunction(channel -> "")
              .build();
      GcpFallbackChannel channel = newChannel(options);
      ScheduledExecutorService evalExecNow = stateForShutdownNow.getEvaluationExecutorService();
      ScheduledExecutorService probeExecNow = stateForShutdownNow.getProbeExecutorService();
      assertNotSame(evalExecNow, probeExecNow);
      channel.shutdownNow();
      stateForShutdownNow.shutdownNow();
      assertTrue(evalExecNow.isShutdown());
      assertTrue(probeExecNow.isShutdown());
    }
  }

  @Test
  public void testExecutors_sharedExecutorReusedWithFixedDelayAndJitter() {
    ScheduledExecutorService sharedMockExec = mock(ScheduledExecutorService.class);
    try (GcpFallbackState injectedState = new GcpFallbackState()) {
      GcpFallbackChannelOptions options =
          getDefaultOptionsBuilder()
              .setSharedState(injectedState)
              .setSharedExecutorService(sharedMockExec)
              .setPeriod(Duration.ofSeconds(60))
              .setPrimaryProbingFunction(channel -> "")
              .setPrimaryProbingInterval(Duration.ofSeconds(60))
              .setFallbackProbingFunction(channel -> "")
              .setFallbackProbingInterval(Duration.ofSeconds(120))
              .build();
      GcpFallbackChannel channel = newChannel(options);
      assertSame(sharedMockExec, injectedState.getEvaluationExecutorService());
      assertSame(sharedMockExec, injectedState.getProbeExecutorService());

      captureEvalTask(sharedMockExec, Duration.ofSeconds(60));
      captureProbeTasks(sharedMockExec, Duration.ofSeconds(60), 1);
      verify(sharedMockExec)
          .scheduleWithFixedDelay(
              any(Runnable.class), eq(120_000L), eq(120_000L), eq(MILLISECONDS));

      assertEquals(0L, GcpFallbackChannel.jitteredInitialDelayMillis(0L));
      assertEquals(1L, GcpFallbackChannel.jitteredInitialDelayMillis(1L));
      long twoMs = GcpFallbackChannel.jitteredInitialDelayMillis(2L);
      assertTrue(twoMs >= 1L && twoMs <= 2L);

      channel.shutdownNow();
      injectedState.shutdown();
      injectedState.shutdownNow();
    }
    verify(sharedMockExec, never()).shutdown();
    verify(sharedMockExec, never()).shutdownNow();
  }

  @Test
  public void testSharedState_canaryVerificationRequiresStatusOk() {
    ScheduledExecutorService mockExec = mock(ScheduledExecutorService.class);
    try (GcpFallbackState sharedState = new GcpFallbackState(mockExec)) {
      GcpFallbackChannelOptions options = sharedRecoveryOptions(sharedState).build();
      GcpFallbackChannel channel1 = newChannel(options);
      GcpFallbackChannel channel2 = newChannel(options);

      sharedState.triggerFallback();
      assertTrue(channel1.isInFallbackMode());
      assertTrue(channel2.isInFallbackMode());

      // Channel 1 recovers as canary; channel 2 stays gated in fallback.
      channel1.recordPrimaryProbeResult(true);
      assertFalse(channel1.isInFallbackMode());
      assertFalse(sharedState.isInFallbackMode());

      channel2.recordPrimaryProbeResult(true);
      assertTrue(channel2.isInFallbackMode());

      // Non-fallback error codes must NOT verify canary recovery.
      simulateDefaultPrimaryCall(channel1, Status.INTERNAL);
      channel2.recordPrimaryProbeResult(true);
      assertTrue(channel2.isInFallbackMode());

      simulateDefaultPrimaryCall(channel1, Status.PERMISSION_DENIED);
      channel2.recordPrimaryProbeResult(true);
      assertTrue(channel2.isInFallbackMode());

      simulateDefaultPrimaryCall(channel1, Status.CANCELLED);
      channel2.recordPrimaryProbeResult(true);
      assertTrue(channel2.isInFallbackMode());

      // Strict Status.Code.OK unlocks remaining channels.
      simulateDefaultPrimaryCall(channel1, Status.OK);
      channel2.recordPrimaryProbeResult(true);
      assertFalse(channel2.isInFallbackMode());
    }
  }

  @Test
  public void testSharedState_canaryUnregisterPromotesNextSiblingWithoutDoubleReport() {
    ScheduledExecutorService mockExec = mock(ScheduledExecutorService.class);
    TestMetricExporter exporter = new TestMetricExporter();
    try (OpenTelemetrySdk openTelemetry = prepareOpenTelemetry(exporter);
        GcpFallbackState sharedState = new GcpFallbackState(mockExec)) {
      GcpFallbackChannelOptions options =
          sharedRecoveryOptions(sharedState)
              .setMinFailedCalls(1)
              .setErrorRateThreshold(1.0f)
              .setMinPrimaryProbeSuccessCount(2)
              .setGcpFallbackOpenTelemetry(
                  GcpFallbackOpenTelemetry.newBuilder().withSdk(openTelemetry).build())
              .build();
      GcpFallbackChannel channel1 = newChannel(options);
      GcpFallbackChannel channel2 = newChannel(options);
      GcpFallbackChannel channel3 = newChannel(options);

      Runnable checkErrorRates = captureEvalTask(mockExec, options.getPeriod());
      simulateDefaultPrimaryCall(channel1, Status.UNAVAILABLE);
      checkErrorRates.run();
      long epoch1 = sharedState.getFallbackEpoch();

      // Channel 1 becomes canary (unverified); channel 2 has 1 probe success.
      channel1.recordPrimaryProbeResult(true);
      channel1.recordPrimaryProbeResult(true);
      channel2.recordPrimaryProbeResult(true);
      assertFalse(channel1.isInFallbackMode());
      assertFalse(sharedState.isInFallbackMode());
      assertTrue(channel2.isInFallbackMode());
      assertTrue(channel3.isInFallbackMode());

      // Canary shuts down before verifying; pool restores fallback without bumping epoch.
      channel1.shutdown();
      assertTrue(sharedState.isInFallbackMode());
      assertEquals(epoch1, sharedState.getFallbackEpoch());
      assertEquals(1, channel2.getPrimaryProbeSuccesses());

      // Channel 2 completes its 2nd probe and is promoted as the new canary.
      channel2.recordPrimaryProbeResult(true);
      assertFalse(channel2.isInFallbackMode());
      assertFalse(sharedState.isInFallbackMode());

      // Channel 3 is still gated until channel 2 verifies with Status.Code.OK.
      channel3.recordPrimaryProbeResult(true);
      channel3.recordPrimaryProbeResult(true);
      assertTrue(channel3.isInFallbackMode());

      simulateDefaultPrimaryCall(channel2, Status.OK);
      channel3.recordPrimaryProbeResult(true);
      assertFalse(channel3.isInFallbackMode());

      openTelemetry.getSdkMeterProvider().forceFlush().join(5, TimeUnit.SECONDS);
      List<MetricData> metrics = exporter.getExportedMetrics();
      assertSumMetrics(
          1,
          metrics,
          fullMetricName(FALLBACK_COUNT_METRIC),
          Attributes.of(FROM_CHANNEL_NAME, "fallback", TO_CHANNEL_NAME, "primary"));
    }
  }

  @Test
  @SuppressWarnings("unchecked")
  public void testSharedState_epochTaggedPreFallbackRpcsIgnoredAfterRecovery() {
    ScheduledExecutorService mockExec = mock(ScheduledExecutorService.class);
    try (GcpFallbackState sharedState = new GcpFallbackState(mockExec)) {
      GcpFallbackChannelOptions options = sharedRecoveryOptions(sharedState).build();
      GcpFallbackChannel channel1 = newChannel(options);
      GcpFallbackChannel channel2 = newChannel(options);

      ClientCall<Object, Object> mockCallFail = mock(ClientCall.class);
      ClientCall<Object, Object> mockCallOk = mock(ClientCall.class);
      when(mockPrimaryDelegateChannel.newCall(any(MethodDescriptor.class), any(CallOptions.class)))
          .thenReturn(mockCallFail, mockCallOk, mockPrimaryClientCall);

      // Start two primary RPCs in epoch 0 before fallback.
      ClientCall<Object, Object> preFailCall = channel1.newCall(methodDescriptor, callOptions);
      preFailCall.start(mock(ClientCall.Listener.class), new Metadata());
      ArgumentCaptor<ClientCall.Listener<Object>> failListenerCaptor =
          ArgumentCaptor.forClass(ClientCall.Listener.class);
      verify(mockCallFail).start(failListenerCaptor.capture(), any(Metadata.class));

      ClientCall<Object, Object> preOkCall = channel1.newCall(methodDescriptor, callOptions);
      preOkCall.start(mock(ClientCall.Listener.class), new Metadata());
      ArgumentCaptor<ClientCall.Listener<Object>> okListenerCaptor =
          ArgumentCaptor.forClass(ClientCall.Listener.class);
      verify(mockCallOk).start(okListenerCaptor.capture(), any(Metadata.class));

      clearInvocations(mockPrimaryDelegateChannel, mockPrimaryClientCall);

      // Trigger fallback (epoch 1) and recover channel1 as canary.
      sharedState.triggerFallback();
      channel1.recordPrimaryProbeResult(true);
      assertFalse(channel1.isInFallbackMode());
      assertTrue(channel2.isInFallbackMode());

      // Pre-fallback UNAVAILABLE completion must not count as a post-recovery failure.
      failListenerCaptor.getValue().onClose(Status.UNAVAILABLE, new Metadata());
      assertEquals(0, sharedState.getPrimaryFailures().sum());

      // Pre-fallback OK completion must not count as a post-recovery success or verify canary.
      okListenerCaptor.getValue().onClose(Status.OK, new Metadata());
      assertEquals(0, sharedState.getPrimarySuccesses().sum());
      channel2.recordPrimaryProbeResult(true);
      assertTrue(channel2.isInFallbackMode());

      // A fresh epoch-1 OK call verifies canary recovery and unlocks channel2.
      simulateDefaultPrimaryCall(channel1, Status.OK);
      assertEquals(1, sharedState.getPrimarySuccesses().sum());
      channel2.recordPrimaryProbeResult(true);
      assertFalse(channel2.isInFallbackMode());
    }
  }

  @Test
  @SuppressWarnings({"unchecked", "rawtypes"})
  public void testPrimaryProbing_exponentialBackoffWithJitterCapResetAndShutdown() {
    ScheduledExecutorService mockExec = mock(ScheduledExecutorService.class);
    List<ScheduledFuture<?>> futures = new ArrayList<>();
    when(mockExec.schedule(any(Runnable.class), anyLong(), eq(MILLISECONDS)))
        .thenAnswer(
            invocation -> {
              ScheduledFuture<?> f = mock(ScheduledFuture.class);
              futures.add(f);
              return f;
            });

    AtomicReference<String> probeResult = new AtomicReference<>("UNAVAILABLE");
    try (GcpFallbackState sharedState = new GcpFallbackState(mockExec)) {
      GcpFallbackChannelOptions options =
          sharedRecoveryOptions(sharedState)
              .setPrimaryProbingFunction(channel -> probeResult.get())
              .setPrimaryProbingInterval(Duration.ofMillis(1000))
              .setMaxPrimaryProbingInterval(Duration.ofMillis(4000))
              .setMinPrimaryProbeSuccessCount(2)
              .build();
      GcpFallbackChannel channel = newChannel(options);

      ArgumentCaptor<Runnable> runnableCaptor = ArgumentCaptor.forClass(Runnable.class);
      ArgumentCaptor<Long> delayCaptor = ArgumentCaptor.forClass(Long.class);
      verify(mockExec, times(1))
          .schedule(runnableCaptor.capture(), delayCaptor.capture(), eq(MILLISECONDS));
      long initialDelay = delayCaptor.getValue();
      assertTrue(
          "Initial delay out of bounds: " + initialDelay,
          initialDelay >= 500L && initialDelay <= 1000L);
      verify(mockExec, never())
          .scheduleWithFixedDelay(any(Runnable.class), anyLong(), anyLong(), any(TimeUnit.class));

      sharedState.triggerFallback();

      // Failure 1 -> doubled to 2000ms with jitter [1000, 2000].
      runnableCaptor.getValue().run();
      verify(mockExec, times(2))
          .schedule(runnableCaptor.capture(), delayCaptor.capture(), eq(MILLISECONDS));
      long delay1 = delayCaptor.getValue();
      assertTrue("Failure 1 delay out of bounds: " + delay1, delay1 >= 1000L && delay1 <= 2000L);

      // Failure 2 -> doubled to 4000ms with jitter [2000, 4000].
      runnableCaptor.getValue().run();
      verify(mockExec, times(3))
          .schedule(runnableCaptor.capture(), delayCaptor.capture(), eq(MILLISECONDS));
      long delay2 = delayCaptor.getValue();
      assertTrue("Failure 2 delay out of bounds: " + delay2, delay2 >= 2000L && delay2 <= 4000L);

      // Failure 3 -> capped at 4000ms with jitter [2000, 4000].
      runnableCaptor.getValue().run();
      verify(mockExec, times(4))
          .schedule(runnableCaptor.capture(), delayCaptor.capture(), eq(MILLISECONDS));
      long delay3 = delayCaptor.getValue();
      assertTrue("Failure 3 delay out of bounds: " + delay3, delay3 >= 2000L && delay3 <= 4000L);

      // Success -> resets delay back to base 1000ms.
      probeResult.set("");
      runnableCaptor.getValue().run();
      verify(mockExec, times(5))
          .schedule(runnableCaptor.capture(), delayCaptor.capture(), eq(MILLISECONDS));
      assertEquals(1000L, delayCaptor.getValue().longValue());

      // Back off once (2000ms), then start a new fallback episode to verify backoff resets to base.
      probeResult.set("UNAVAILABLE");
      runnableCaptor.getValue().run();
      verify(mockExec, times(6))
          .schedule(runnableCaptor.capture(), delayCaptor.capture(), eq(MILLISECONDS));
      long backedOffDelay = delayCaptor.getValue();
      assertTrue(backedOffDelay >= 1000L && backedOffDelay <= 2000L);

      // New fallback episode via markFallbackMode resets backoff to base 1000ms.
      channel.markFallbackMode(sharedState.getFallbackEpoch() + 1);
      runnableCaptor.getValue().run();
      verify(mockExec, times(7))
          .schedule(runnableCaptor.capture(), delayCaptor.capture(), eq(MILLISECONDS));
      long postResetDelay = delayCaptor.getValue();
      assertTrue(
          "Post-reset failure should double from base 1000ms to [1000, 2000]: " + postResetDelay,
          postResetDelay >= 1000L && postResetDelay <= 2000L);

      // Shutdown cancels the active future and prevents rescheduling.
      ScheduledFuture<?> lastFuture = futures.get(futures.size() - 1);
      Runnable capturedTask = runnableCaptor.getValue();
      channel.shutdown();
      verify(lastFuture).cancel(false);

      capturedTask.run();
      verify(mockExec, times(7)).schedule(any(Runnable.class), anyLong(), eq(MILLISECONDS));
    }
  }

  @Test
  @SuppressWarnings({"unchecked", "rawtypes"})
  public void testSharedState_staleCheckErrorRatesIgnoredAfterRearm() {
    ScheduledExecutorService mockExec = mock(ScheduledExecutorService.class);
    ScheduledFuture<?> initialEvalFuture = mock(ScheduledFuture.class);
    ScheduledFuture<?> rearmedEvalFuture = mock(ScheduledFuture.class);
    when(mockExec.scheduleAtFixedRate(any(Runnable.class), anyLong(), anyLong(), eq(MILLISECONDS)))
        .thenReturn((ScheduledFuture) initialEvalFuture, (ScheduledFuture) rearmedEvalFuture);

    try (GcpFallbackState sharedState = new GcpFallbackState(mockExec)) {
      GcpFallbackChannelOptions options =
          sharedRecoveryOptions(sharedState)
              .setMinFailedCalls(1)
              .setErrorRateThreshold(1.0f)
              .build();
      GcpFallbackChannel channel = newChannel(options);

      ArgumentCaptor<Runnable> evalCaptor = ArgumentCaptor.forClass(Runnable.class);
      verify(mockExec, times(1))
          .scheduleAtFixedRate(evalCaptor.capture(), anyLong(), anyLong(), eq(MILLISECONDS));
      Runnable staleEvalTask = evalCaptor.getValue();

      // Trigger fallback and recover to force rearmPeriodicEvaluation().
      sharedState.triggerFallback();
      channel.recordPrimaryProbeResult(true);
      assertFalse(channel.isInFallbackMode());

      verify(mockExec, times(2))
          .scheduleAtFixedRate(evalCaptor.capture(), anyLong(), anyLong(), eq(MILLISECONDS));
      Runnable currentEvalTask = evalCaptor.getValue();

      // Record a failure on primary, then run the stale evaluation task.
      simulateDefaultPrimaryCall(channel, Status.UNAVAILABLE);
      assertEquals(1, sharedState.getPrimaryFailures().sum());

      staleEvalTask.run();
      assertFalse("Stale evaluation must not trigger fallback", channel.isInFallbackMode());
      assertEquals(
          "Stale evaluation must not drain primary failure counter",
          1,
          sharedState.getPrimaryFailures().sum());

      // Running the current generation task evaluates the counter and triggers fallback.
      currentEvalTask.run();
      assertTrue(channel.isInFallbackMode());
    }
  }

  @Test
  public void testProbing_nullZeroAndSubMsIntervalsNotScheduled() {
    ScheduledExecutorService mockExec = mock(ScheduledExecutorService.class);
    try (GcpFallbackState sharedState = new GcpFallbackState(mockExec)) {
      Duration[] invalidIntervals =
          new Duration[] {null, Duration.ZERO, Duration.ofMillis(-5), Duration.ofNanos(500_000)};
      for (Duration interval : invalidIntervals) {
        GcpFallbackChannelOptions options =
            getDefaultOptionsBuilder()
                .setSharedState(sharedState)
                .setPrimaryProbingFunction(channel -> "")
                .setFallbackProbingFunction(channel -> "")
                .setPrimaryProbingInterval(interval)
                .setFallbackProbingInterval(interval)
                .build();
        newChannel(options);
      }

      verify(mockExec, never())
          .scheduleWithFixedDelay(any(Runnable.class), anyLong(), anyLong(), any(TimeUnit.class));
      verify(mockExec, never()).schedule(any(Runnable.class), anyLong(), any(TimeUnit.class));

      assertNull(sharedState.scheduleProbeTask(() -> {}, 1, 0, MILLISECONDS));
      assertNull(sharedState.scheduleProbeTask(() -> {}, 1, -1, MILLISECONDS));
      assertNull(sharedState.scheduleProbeOnce(() -> {}, 0, MILLISECONDS));
      assertNull(sharedState.scheduleProbeOnce(() -> {}, -1, MILLISECONDS));
    }
  }

  @Test
  public void testProbing_suppressesMetricsOnStaleAndPostShutdownProbes() {
    ScheduledExecutorService mockExec = mock(ScheduledExecutorService.class);
    TestMetricExporter exporter = new TestMetricExporter();
    AtomicReference<Runnable> duringProbe = new AtomicReference<>();
    try (OpenTelemetrySdk openTelemetry = prepareOpenTelemetry(exporter);
        GcpFallbackState sharedState = new GcpFallbackState(mockExec)) {
      GcpFallbackChannelOptions options =
          sharedRecoveryOptions(sharedState)
              .setPrimaryProbingFunction(
                  channel -> {
                    Runnable hook = duringProbe.getAndSet(null);
                    if (hook != null) {
                      hook.run();
                    }
                    return "stale_or_shutdown_err";
                  })
              .setGcpFallbackOpenTelemetry(
                  GcpFallbackOpenTelemetry.newBuilder().withSdk(openTelemetry).build())
              .build();
      GcpFallbackChannel channel1 = newChannel(options);
      GcpFallbackChannel channel2 = newChannel(options);
      List<Runnable> probes = captureProbeTasks(mockExec, options.getPrimaryProbingInterval(), 2);
      Runnable probeTask1 = probes.get(0);
      Runnable probeTask2 = probes.get(1);

      sharedState.triggerFallback();

      // Positive control: an accepted probe in the active fallback episode reports
      // eef.probe_result.
      probeTask2.run();
      openTelemetry.getSdkMeterProvider().forceFlush().join(5, TimeUnit.SECONDS);
      assertSumMetrics(
          1,
          exporter.getExportedMetrics(),
          fullMetricName(PROBE_RESULT_METRIC),
          Attributes.of(CHANNEL_NAME, "primary", PROBE_RESULT, "stale_or_shutdown_err"));

      // Case 1: New fallback episode begins while probeTask2 is in flight -> stale metric dropped.
      channel1.recordPrimaryProbeResult(true);
      duringProbe.set(sharedState::triggerFallback);
      probeTask2.run();

      // Case 2: Channel shuts down while probeTask1 is in flight -> post-shutdown metric dropped.
      duringProbe.set(channel1::shutdown);
      probeTask1.run();

      openTelemetry.getSdkMeterProvider().forceFlush().join(5, TimeUnit.SECONDS);
      assertSumMetrics(
          1,
          exporter.getExportedMetrics(),
          fullMetricName(PROBE_RESULT_METRIC),
          Attributes.of(CHANNEL_NAME, "primary", PROBE_RESULT, "stale_or_shutdown_err"));
    }
  }

  @Test
  public void testStandaloneChannel_ownedSplitExecutorsShutdownAndTermination()
      throws InterruptedException {
    when(mockPrimaryDelegateChannel.isShutdown()).thenReturn(true);
    when(mockFallbackDelegateChannel.isShutdown()).thenReturn(true);
    when(mockPrimaryDelegateChannel.isTerminated()).thenReturn(true);
    when(mockFallbackDelegateChannel.isTerminated()).thenReturn(true);
    when(mockPrimaryDelegateChannel.awaitTermination(anyLong(), any(TimeUnit.class)))
        .thenReturn(true);
    when(mockFallbackDelegateChannel.awaitTermination(anyLong(), any(TimeUnit.class)))
        .thenReturn(true);

    GcpFallbackChannelOptions options =
        getDefaultOptionsBuilder()
            .setPrimaryProbingFunction(channel -> "")
            .setFallbackProbingFunction(channel -> "")
            .build();
    GcpFallbackChannel standalone =
        new GcpFallbackChannel(options, mockPrimaryDelegateChannel, mockFallbackDelegateChannel);

    ScheduledExecutorService evalExec =
        standalone.getFallbackState().getEvaluationExecutorService();
    ScheduledExecutorService probeExec = standalone.getFallbackState().getProbeExecutorService();
    assertNotSame(evalExec, probeExec);
    assertFalse(standalone.isShutdown());
    assertFalse(standalone.isTerminated());

    standalone.shutdown();
    assertTrue(standalone.awaitTermination(5, TimeUnit.SECONDS));
    assertTrue(standalone.isShutdown());
    assertTrue(standalone.isTerminated());
    assertTrue(evalExec.isShutdown());
    assertTrue(probeExec.isShutdown());
    assertTrue(evalExec.isTerminated());
    assertTrue(probeExec.isTerminated());
  }

  @Test
  public void testSharedState_reTriggerFallbackCallbacksOnMixedRecoveredAndFallbackChannels() {
    ScheduledExecutorService mockExec = mock(ScheduledExecutorService.class);
    try (GcpFallbackState sharedState = new GcpFallbackState(mockExec)) {
      GcpFallbackChannelOptions options =
          sharedRecoveryOptions(sharedState)
              .setMinFailedCalls(1)
              .setErrorRateThreshold(1.0f)
              .build();
      GcpFallbackChannel channel1 = newChannel(options);
      GcpFallbackChannel channel2 =
          track(
              new GcpFallbackChannel(
                  options, mock(ManagedChannel.class), mock(ManagedChannel.class)));

      Runnable checkErrorRates = captureEvalTask(mockExec, options.getPeriod());

      // Enter fallback and recover only channel1.
      sharedState.triggerFallback();
      channel1.recordPrimaryProbeResult(true);
      assertFalse(channel1.isInFallbackMode());
      assertTrue(channel2.isInFallbackMode());

      AtomicLong ch1Callbacks = new AtomicLong(0);
      AtomicLong ch2Callbacks = new AtomicLong(0);
      channel1.notifyWhenStateChanged(ConnectivityState.READY, ch1Callbacks::incrementAndGet);
      channel2.notifyWhenStateChanged(ConnectivityState.READY, ch2Callbacks::incrementAndGet);

      // Re-trigger fallback: channel1 transitions primary -> fallback (callback fires);
      // channel2 was already in fallback (callback must not fire).
      simulateDefaultPrimaryCall(channel1, Status.UNAVAILABLE);
      checkErrorRates = captureLatestEvalTask(mockExec, options.getPeriod(), 2);
      checkErrorRates.run();
      assertTrue(channel1.isInFallbackMode());
      assertTrue(channel2.isInFallbackMode());
      assertEquals(1, ch1Callbacks.get());
      assertEquals(0, ch2Callbacks.get());
    }
  }

  @Test
  public void testRecovery_clampsNonPositiveMinCountAndHandlesHugeDuration() {
    ScheduledExecutorService mockExec = mock(ScheduledExecutorService.class);
    try (GcpFallbackState sharedState = new GcpFallbackState(mockExec)) {
      GcpFallbackChannelOptions zeroCountOptions =
          sharedRecoveryOptions(sharedState).setMinPrimaryProbeSuccessCount(0).build();
      GcpFallbackChannel ch1 = newChannel(zeroCountOptions);
      sharedState.triggerFallback();
      assertTrue(ch1.isInFallbackMode());
      ch1.recordPrimaryProbeResult(true);
      assertFalse("minPrimaryProbeSuccessCount <= 0 should clamp to 1", ch1.isInFallbackMode());
    }

    try (GcpFallbackState sharedState = new GcpFallbackState(mockExec)) {
      GcpFallbackChannelOptions hugeDurationOptions =
          sharedRecoveryOptions(sharedState)
              .setMinPrimaryProbeSuccessCount(1)
              .setMinPrimaryProbeSuccessDuration(Duration.ofDays(365L * 300))
              .build();
      GcpFallbackChannel ch2 = newChannel(hugeDurationOptions);
      sharedState.triggerFallback();
      ch2.recordPrimaryProbeResult(true);
      assertTrue(
          "Huge minPrimaryProbeSuccessDuration must not overflow or recover immediately",
          ch2.isInFallbackMode());
    }
  }
}

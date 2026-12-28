/*
 * Copyright 2026 Google LLC
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.google.cloud.bigquery.jdbc;

import static com.google.common.truth.Truth.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.withSettings;

import com.google.api.MonitoredResource;
import com.google.api.core.ApiFutures;
import com.google.api.core.SettableApiFuture;
import com.google.api.gax.batching.FlowController;
import com.google.api.gax.core.ExecutorProvider;
import com.google.api.gax.rpc.FixedHeaderProvider;
import com.google.api.gax.rpc.HeaderProvider;
import com.google.api.gax.rpc.TransportChannelProvider;
import com.google.api.gax.rpc.UnaryCallable;
import com.google.auth.CredentialTypeForMetrics;
import com.google.auth.Credentials;
import com.google.auth.RequestMetadataCallback;
import com.google.auth.oauth2.ComputeEngineCredentials;
import com.google.auth.oauth2.GoogleCredentials;
import com.google.auth.oauth2.ImpersonatedCredentials;
import com.google.auth.oauth2.ServiceAccountCredentials;
import com.google.cloud.bigquery.exception.BigQueryJdbcException;
import com.google.cloud.bigquery.jdbc.utils.TestUtilities;
import com.google.cloud.logging.v2.LoggingClient;
import com.google.cloud.logging.v2.LoggingSettings;
import com.google.logging.type.LogSeverity;
import com.google.logging.v2.LogEntry;
import com.google.logging.v2.WriteLogEntriesRequest;
import com.google.logging.v2.WriteLogEntriesResponse;
import io.grpc.Metadata;
import io.grpc.MethodDescriptor;
import io.grpc.Server;
import io.grpc.ServerCall;
import io.grpc.ServerCallHandler;
import io.grpc.ServerInterceptor;
import io.grpc.ServerInterceptors;
import io.grpc.ServerServiceDefinition;
import io.grpc.netty.shaded.io.grpc.netty.NettyServerBuilder;
import io.grpc.protobuf.ProtoUtils;
import io.grpc.stub.ServerCalls;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URI;
import java.time.Instant;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.LogRecord;
import java.util.logging.Logger;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

public class GcpLogWriterTest extends BigQueryJdbcLoggingBaseTest {

  private static final MonitoredResource GLOBAL_RESOURCE = testResource("test-project");

  private static MonitoredResource testResource(String projectId) {
    return MonitoredResource.newBuilder()
        .setType("global")
        .putLabels("project_id", projectId)
        .build();
  }

  @SuppressWarnings("unchecked")
  private static UnaryCallable<WriteLogEntriesRequest, WriteLogEntriesResponse> mockCallable() {
    return mock(UnaryCallable.class, withSettings().withoutAnnotations());
  }

  private static LoggingClient mockClient(
      UnaryCallable<WriteLogEntriesRequest, WriteLogEntriesResponse> callable) {
    LoggingClient client = mock(LoggingClient.class, withSettings().withoutAnnotations());
    when(client.writeLogEntriesCallable()).thenReturn(callable);
    return client;
  }

  private static GcpLogWriter newWriter(LoggingClient client, long flushTimeoutMillis) {
    return new GcpLogWriter(client, "test-project", GLOBAL_RESOURCE, flushTimeoutMillis);
  }

  private List<String> warnings() {
    return capturedLogs.stream()
        .filter(r -> r.getLevel().intValue() >= Level.WARNING.intValue())
        .map(LogRecord::getMessage)
        .collect(Collectors.toList());
  }

  @Test
  public void testWriteAfterClose_isNoOp_andDoubleCloseIsIdempotent() {
    UnaryCallable<WriteLogEntriesRequest, WriteLogEntriesResponse> callable = mockCallable();
    when(callable.futureCall(any()))
        .thenReturn(ApiFutures.immediateFuture(WriteLogEntriesResponse.getDefaultInstance()));
    LoggingClient client = mockClient(callable);

    GcpLogWriter writer = newWriter(client, 6_000L);
    writer.write(
        "log-a", LogSeverity.INFO, Instant.now(), "before-close", null, null, false, "conn-1");
    writer.close();
    writer.close();
    writer.write(
        "log-a", LogSeverity.INFO, Instant.now(), "after-close", null, null, false, "conn-1");

    verify(callable, times(1)).futureCall(any());
    verify(client, times(1)).close();
    verify(client, never()).shutdownNow();
  }

  @Test
  public void testWrite_setsTraceSpanAndTraceSampled() {
    UnaryCallable<WriteLogEntriesRequest, WriteLogEntriesResponse> callable = mockCallable();
    when(callable.futureCall(any()))
        .thenReturn(ApiFutures.immediateFuture(WriteLogEntriesResponse.getDefaultInstance()));
    LoggingClient client = mockClient(callable);

    GcpLogWriter writer = new GcpLogWriter(client, "my-proj", testResource("my-proj"), 6_000L);
    writer.write(
        "log-a",
        LogSeverity.INFO,
        Instant.ofEpochSecond(1_700_000_000L, 123),
        "hello",
        "0123456789abcdef0123456789abcdef",
        "0123456789abcdef",
        true,
        "conn-42");
    writer.close();

    ArgumentCaptor<WriteLogEntriesRequest> captor =
        ArgumentCaptor.forClass(WriteLogEntriesRequest.class);
    verify(callable).futureCall(captor.capture());
    LogEntry entry = captor.getValue().getEntries(0);
    assertEquals("projects/my-proj/traces/0123456789abcdef0123456789abcdef", entry.getTrace());
    assertEquals("0123456789abcdef", entry.getSpanId());
    assertTrue(entry.getTraceSampled());
    assertEquals("conn-42", entry.getLabelsMap().get("jdbc.connection_id"));
  }

  @Test
  public void testWrite_guardsAgainstReentrantLogging() {
    UnaryCallable<WriteLogEntriesRequest, WriteLogEntriesResponse> callable = mockCallable();
    LoggingClient client = mockClient(callable);

    AtomicReference<GcpLogWriter> writerRef = new AtomicReference<>();
    AtomicInteger invocations = new AtomicInteger(0);
    when(callable.futureCall(any()))
        .thenAnswer(
            invocation -> {
              if (invocations.incrementAndGet() == 1) {
                writerRef
                    .get()
                    .write(
                        "log-a", LogSeverity.INFO, Instant.now(), "nested", null, null, false, "c");
              }
              return ApiFutures.immediateFuture(WriteLogEntriesResponse.getDefaultInstance());
            });

    GcpLogWriter writer = newWriter(client, 6_000L);
    writerRef.set(writer);
    try {
      writer.write("log-a", LogSeverity.INFO, Instant.now(), "outer", null, null, false, "c1");
      assertEquals(1, invocations.get(), "Re-entrant write must be skipped");
    } finally {
      writer.close();
    }
  }

  @Test
  public void testWrite_flowControlOverflowAndUnclosedRejectionDropWithoutThrowing() {
    UnaryCallable<WriteLogEntriesRequest, WriteLogEntriesResponse> callable = mockCallable();
    when(callable.futureCall(any()))
        .thenThrow(
            FlowController.FlowControlRuntimeException.fromFlowControlException(
                new FlowController.MaxOutstandingElementCountReachedException(100L)))
        .thenThrow(new RejectedExecutionException("pool busy"));
    LoggingClient client = mockClient(callable);

    GcpLogWriter writer = newWriter(client, 6_000L);
    writer.write("log-a", LogSeverity.INFO, Instant.now(), "msg-1", null, null, false, "c1");
    writer.write("log-a", LogSeverity.INFO, Instant.now(), "msg-2", null, null, false, "c1");
    writer.close();

    List<String> warningMessages = warnings();
    assertEquals(2, warningMessages.size());
    assertThat(warningMessages.get(1)).contains("2");
  }

  @Test
  public void testClose_callsShutdownNowLogsAbortAndSuppressesPostCloseCancellationWarning() {
    UnaryCallable<WriteLogEntriesRequest, WriteLogEntriesResponse> callable = mockCallable();
    SettableApiFuture<WriteLogEntriesResponse> stalledFuture = SettableApiFuture.create();
    when(callable.futureCall(any())).thenReturn(stalledFuture);
    LoggingClient client = mockClient(callable);
    doAnswer(
            invocation -> {
              stalledFuture.setException(new RuntimeException("cancelled by shutdownNow"));
              return null;
            })
        .when(client)
        .shutdownNow();

    GcpLogWriter writer = newWriter(client, 50L);
    writer.write(
        "log-a", LogSeverity.WARNING, Instant.now(), "stalled", null, null, false, "conn-1");
    writer.close();

    verify(client, times(1)).shutdownNow();
    verify(client, never()).close();

    List<String> warningMessages = warnings();
    assertEquals(1, warningMessages.size());
    assertThat(warningMessages.get(0)).contains("aborting 1 pending write(s)");
    assertThat(warningMessages.get(0)).doesNotContain("summarized on close");
  }

  @Test
  public void testFlushAll_restoresInterruptFlagAndCloseCallsShutdownNow() {
    UnaryCallable<WriteLogEntriesRequest, WriteLogEntriesResponse> callable = mockCallable();
    when(callable.futureCall(any())).thenReturn(SettableApiFuture.create());
    LoggingClient client = mockClient(callable);

    GcpLogWriter writer = newWriter(client, 5_000L);
    writer.write("log-a", LogSeverity.INFO, Instant.now(), "pending", null, null, false, "conn-1");

    Thread.currentThread().interrupt();
    try {
      assertFalse(
          GcpLogWriter.flushAll(Collections.singletonList(writer), 5_000L),
          "flushAll() must return false when interrupted");
      assertTrue(Thread.currentThread().isInterrupted(), "flushAll() must restore interrupt flag");
    } finally {
      assertTrue(Thread.interrupted());
    }

    assertTrue(
        GcpLogWriter.flushAll(Collections.emptyList(), 5_000L),
        "flushAll() with no pending writes should return true");

    Thread.currentThread().interrupt();
    try {
      writer.close();
      assertTrue(Thread.currentThread().isInterrupted(), "close() must restore interrupt flag");
    } finally {
      assertTrue(Thread.interrupted());
    }
    verify(client, times(1)).shutdownNow();
  }

  @Test
  public void testConcurrentWriteAndClose_drainsInFlightWriteBeforeCloseAndHandlesUncheckedFailure()
      throws Exception {
    UnaryCallable<WriteLogEntriesRequest, WriteLogEntriesResponse> callable = mockCallable();
    LoggingClient client = mockClient(callable);

    CountDownLatch insideFutureCall = new CountDownLatch(1);
    CountDownLatch allowFutureCallFinish = new CountDownLatch(1);
    SettableApiFuture<WriteLogEntriesResponse> inFlightFuture = SettableApiFuture.create();
    when(callable.futureCall(any()))
        .thenAnswer(
            invocation -> {
              insideFutureCall.countDown();
              assertTrue(allowFutureCallFinish.await(5, TimeUnit.SECONDS));
              return inFlightFuture;
            });

    GcpLogWriter writer = newWriter(client, 5_000L);
    AtomicReference<Throwable> writerFailure = new AtomicReference<>();
    Thread writerThread =
        new Thread(
            () -> {
              try {
                writer.write(
                    "log-a", LogSeverity.INFO, Instant.now(), "msg", null, null, false, "c1");
              } catch (Throwable t) {
                writerFailure.set(t);
              }
            });
    writerThread.start();
    assertTrue(insideFutureCall.await(5, TimeUnit.SECONDS));

    CountDownLatch closeFinished = new CountDownLatch(1);
    Thread closeThread =
        new Thread(
            () -> {
              writer.close();
              closeFinished.countDown();
            });
    closeThread.start();

    // close() must wait for the in-flight write() barrier and its future before closing the client.
    assertFalse(closeFinished.await(50, TimeUnit.MILLISECONDS));
    verify(client, never()).close();

    allowFutureCallFinish.countDown();
    writerThread.join(5_000L);
    assertFalse(writerThread.isAlive());
    assertThat(writerFailure.get()).isNull();

    // Still awaiting inFlightFuture before closing loggingClient.
    assertFalse(closeFinished.await(50, TimeUnit.MILLISECONDS));
    verify(client, never()).close();

    inFlightFuture.set(WriteLogEntriesResponse.getDefaultInstance());
    assertTrue(closeFinished.await(5, TimeUnit.SECONDS));
    closeThread.join(5_000L);
    verify(client, times(1)).close();
    verify(client, never()).shutdownNow();

    // Unchecked RuntimeException from futureCall (e.g., IllegalStateException) is throttled and
    // swallowed rather than escaping to the logging caller.
    UnaryCallable<WriteLogEntriesRequest, WriteLogEntriesResponse> failingCallable = mockCallable();
    when(failingCallable.futureCall(any())).thenThrow(new IllegalStateException("channel closed"));
    LoggingClient failingClient = mockClient(failingCallable);
    GcpLogWriter failingWriter = newWriter(failingClient, 500L);
    failingWriter.write("log-a", LogSeverity.INFO, Instant.now(), "boom", null, null, false, "c2");
    failingWriter.close();
    assertEquals(1, warnings().size());
    assertThat(warnings().get(0)).contains("channel closed");
  }

  @Test
  public void testResolveProjectId_precedenceAndMissingProject() throws Exception {
    String saJson =
        BigQueryJdbcBaseTest.buildServiceAccountJson(
                "sa@sa-project.iam.gserviceaccount.com", "sa-project", null)
            .toString();
    ServiceAccountCredentials sa =
        (ServiceAccountCredentials)
            TelemetryTransportConfig.resolveCredentialsFromString(
                saJson, Collections.emptyMap(), null);

    TelemetryTransportConfig trimmedConfig =
        TelemetryTransportConfig.builder().setProjectId(" explicit-proj ").build();
    TelemetryTransportConfig blankConfig =
        TelemetryTransportConfig.builder().setProjectId("   ").build();
    TelemetryTransportConfig nullConfig = TelemetryTransportConfig.builder().build();
    assertEquals("explicit-proj", trimmedConfig.resolveProjectId(sa, () -> "default-proj"));
    assertEquals("sa-project", blankConfig.resolveProjectId(sa, () -> "default-proj"));
    assertEquals("default-proj", nullConfig.resolveProjectId(null, () -> "default-proj"));
    assertNull(nullConfig.resolveProjectId(null, () -> null));

    // GcpLogWriter.create fails cleanly when no project ID can be resolved.
    TelemetryTransportConfig missingProjectConfig =
        TelemetryTransportConfig.builder()
            .setFallbackCredentials(TestUtilities.createTokenCredentials("tok"))
            .setDefaultProjectIdSupplier(() -> null)
            .build();
    BigQueryJdbcException ex =
        assertThrows(
            BigQueryJdbcException.class,
            () ->
                GcpLogWriter.create(
                    null, missingProjectConfig, GcpLogWriterTest::testResource, 500L));
    assertThat(ex.getMessage()).contains("project ID");
  }

  @Test
  public void testWriteFailure_logsFirstErrorOnceAndSummarizesDroppedCountOnClose() {
    UnaryCallable<WriteLogEntriesRequest, WriteLogEntriesResponse> callable = mockCallable();
    when(callable.futureCall(any()))
        .thenReturn(ApiFutures.immediateFailedFuture(new RuntimeException("PERMISSION_DENIED")));
    LoggingClient client = mockClient(callable);

    GcpLogWriter writer = newWriter(client, 6_000L);
    writer.write("log-a", LogSeverity.INFO, Instant.now(), "msg-1", null, null, false, "conn-1");
    writer.write("log-a", LogSeverity.INFO, Instant.now(), "msg-2", null, null, false, "conn-1");
    writer.write("log-a", LogSeverity.INFO, Instant.now(), "msg-3", null, null, false, "conn-1");

    List<String> warningsBeforeClose = warnings();
    assertEquals(
        1, warningsBeforeClose.size(), "Only the first async failure should log a warning");
    assertThat(warningsBeforeClose.get(0)).contains("PERMISSION_DENIED");

    writer.close();
    List<String> warningsAfterClose = warnings();
    assertEquals(2, warningsAfterClose.size(), "close() should summarize total dropped writes");
    assertThat(warningsAfterClose.get(1)).contains("3");
  }

  @Test
  public void
      testAsyncEnvironmentDetection_fallsBackToGlobalThenStampsDetectedResourceAcrossProjects()
          throws Exception {
    GcpLogWriter.clearMonitoredResourceCacheForTest();
    CountDownLatch detectorStarted = new CountDownLatch(1);
    CountDownLatch allowDetectorFinish = new CountDownLatch(1);
    AtomicInteger detections = new AtomicInteger(0);
    try {
      GcpLogWriter.startAsyncEnvironmentDetection(
          () -> {
            detections.incrementAndGet();
            detectorStarted.countDown();
            try {
              allowDetectorFinish.await(5, TimeUnit.SECONDS);
            } catch (InterruptedException e) {
              Thread.currentThread().interrupt();
            }
            return MonitoredResource.newBuilder()
                .setType("gce_instance")
                .putLabels("project_id", "proj-a")
                .putLabels("zone", "us-central1-a")
                .build();
          });
      // Second call must be a no-op once detection has started.
      GcpLogWriter.startAsyncEnvironmentDetection(
          () -> {
            detections.incrementAndGet();
            return testResource("should-not-run");
          });
      assertTrue(detectorStarted.await(5, TimeUnit.SECONDS));

      UnaryCallable<WriteLogEntriesRequest, WriteLogEntriesResponse> callableA = mockCallable();
      when(callableA.futureCall(any()))
          .thenReturn(ApiFutures.immediateFuture(WriteLogEntriesResponse.getDefaultInstance()));
      LoggingClient clientA = mockClient(callableA);

      UnaryCallable<WriteLogEntriesRequest, WriteLogEntriesResponse> callableB = mockCallable();
      when(callableB.futureCall(any()))
          .thenReturn(ApiFutures.immediateFuture(WriteLogEntriesResponse.getDefaultInstance()));
      LoggingClient clientB = mockClient(callableB);

      try (GcpLogWriter writerA = new GcpLogWriter(clientA, "proj-a", null, 5_000L);
          GcpLogWriter writerB = new GcpLogWriter(clientB, "proj-b", null, 5_000L)) {
        // Before detection finishes, writes immediately use global resource without blocking.
        writerA.write("log-a", LogSeverity.INFO, Instant.now(), "before", null, null, false, "c1");
        ArgumentCaptor<WriteLogEntriesRequest> beforeCaptor =
            ArgumentCaptor.forClass(WriteLogEntriesRequest.class);
        verify(callableA, times(1)).futureCall(beforeCaptor.capture());
        assertEquals("global", beforeCaptor.getValue().getEntries(0).getResource().getType());
        assertEquals(
            "proj-a",
            beforeCaptor.getValue().getEntries(0).getResource().getLabelsMap().get("project_id"));

        // Release detector and wait for async publication.
        allowDetectorFinish.countDown();
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(5);
        MonitoredResource observedB = null;
        while (System.nanoTime() < deadline) {
          writerB.write("log-b", LogSeverity.INFO, Instant.now(), "after", null, null, false, "c2");
          ArgumentCaptor<WriteLogEntriesRequest> bCaptor =
              ArgumentCaptor.forClass(WriteLogEntriesRequest.class);
          verify(callableB, atLeastOnce()).futureCall(bCaptor.capture());
          observedB = bCaptor.getValue().getEntries(0).getResource();
          if ("gce_instance".equals(observedB.getType())) {
            break;
          }
          Thread.sleep(10L);
        }
        assertNotNull(observedB);
        assertEquals("gce_instance", observedB.getType());
        assertEquals("proj-b", observedB.getLabelsMap().get("project_id"));
        assertEquals("us-central1-a", observedB.getLabelsMap().get("zone"));
        assertEquals(1, detections.get(), "Environment detection should run only once");
      }
    } finally {
      allowDetectorFinish.countDown();
      GcpLogWriter.clearMonitoredResourceCacheForTest();
    }
  }

  @Test
  public void testCreate_propagatesUniverseDomainHeaderProviderAndExplicitOverrides()
      throws Exception {
    String customUniverseSa =
        BigQueryJdbcBaseTest.buildServiceAccountJson(
                "sa@tpc-log.iam.gserviceaccount.com", "tpc-log", "apis-tpczero.goog")
            .toString();
    HeaderProvider headerProvider =
        FixedHeaderProvider.create("user-agent", "jdbc-test", "x-goog-request-reason", "reason-1");
    TelemetryTransportConfig customConfig =
        TelemetryTransportConfig.builder()
            .setProjectId("tpc-log")
            .setTelemetryCredentials(customUniverseSa)
            .setUniverseDomain("apis-tpczero.goog")
            .setOverrideProperties(Collections.singletonMap("OAUTH2", "https://oauth.tpc/token"))
            .build();

    try (GcpLogWriter writer =
        GcpLogWriter.create(headerProvider, customConfig, GcpLogWriterTest::testResource, 500L)) {
      assertEquals(
          "apis-tpczero.goog", writer.getLoggingClient().getSettings().getUniverseDomain());
      assertThat(writer.getLoggingClient().getSettings().getHeaderProvider().getHeaders())
          .containsEntry("user-agent", "jdbc-test");
      assertThat(writer.getLoggingClient().getSettings().getHeaderProvider().getHeaders())
          .containsEntry("x-goog-request-reason", "reason-1");
      ServiceAccountCredentials resolved =
          (ServiceAccountCredentials)
              writer.getLoggingClient().getSettings().getCredentialsProvider().getCredentials();
      assertEquals(URI.create("https://oauth.tpc/token"), resolved.getTokenServerUri());
      assertThat(resolved.getScopes()).containsExactly(GcpLogWriter.LOGGING_WRITE_SCOPE);
      assertEquals(
          FlowController.LimitExceededBehavior.ThrowException,
          writer
              .getLoggingClient()
              .getSettings()
              .writeLogEntriesSettings()
              .getBatchingSettings()
              .getFlowControlSettings()
              .getLimitExceededBehavior());
    }

    TelemetryTransportConfig defaultConfig =
        TelemetryTransportConfig.builder()
            .setProjectId("default-log")
            .setFallbackCredentials(TestUtilities.createTokenCredentials("tok"))
            .build();
    try (GcpLogWriter writer =
        GcpLogWriter.create(null, defaultConfig, GcpLogWriterTest::testResource, 500L)) {
      assertEquals("googleapis.com", writer.getLoggingClient().getSettings().getUniverseDomain());
    }
  }

  @Test
  public void testCreate_rejectsInvalidAndMismatchedUniverseDomain() {
    TelemetryTransportConfig invalidUniverse =
        TelemetryTransportConfig.builder()
            .setProjectId("proj")
            .setFallbackCredentials(TestUtilities.createTokenCredentials("tok"))
            .setUniverseDomain("bad/domain")
            .build();
    assertThrows(
        BigQueryJdbcException.class,
        () -> GcpLogWriter.create(null, invalidUniverse, GcpLogWriterTest::testResource, 500L));

    String customUniverseSa =
        BigQueryJdbcBaseTest.buildServiceAccountJson(
                "sa@tpc.iam.gserviceaccount.com", "tpc", "apis-tpczero.goog")
            .toString();
    TelemetryTransportConfig mismatchedUniverse =
        TelemetryTransportConfig.builder()
            .setProjectId("tpc")
            .setTelemetryCredentials(customUniverseSa)
            .build();
    BigQueryJdbcException mismatchEx =
        assertThrows(
            BigQueryJdbcException.class,
            () ->
                GcpLogWriter.create(
                    null, mismatchedUniverse, GcpLogWriterTest::testResource, 500L));
    assertThat(mismatchEx.getMessage()).contains("googleapis.com");
    assertThat(mismatchEx.getMessage()).contains("apis-tpczero.goog");
  }

  @Test
  public void testCreate_wrapsClientInitializationFailureAsCheckedSqlException() throws Exception {
    TransportChannelProvider failingProvider =
        mock(TransportChannelProvider.class, withSettings().withoutAnnotations());
    when(failingProvider.needsEndpoint()).thenReturn(false);
    when(failingProvider.getTransportName()).thenReturn("grpc");
    when(failingProvider.withUseS2A(anyBoolean())).thenReturn(failingProvider);
    when(failingProvider.getTransportChannel()).thenThrow(new IOException("channel boom"));

    TelemetryTransportConfig config =
        TelemetryTransportConfig.builder()
            .setProjectId("test-project")
            .setFallbackCredentials(TestUtilities.createTokenCredentials("tok"))
            .setTransportChannelProvider(failingProvider)
            .build();

    BigQueryJdbcException ex =
        assertThrows(
            BigQueryJdbcException.class,
            () -> GcpLogWriter.create(null, config, GcpLogWriterTest::testResource, 500L));
    assertThat(ex.getMessage()).contains("Failed to initialize Logging client");
    assertThat(ex.getCause()).isInstanceOf(IOException.class);
    assertThat(ex.getCause().getMessage()).contains("channel boom");
  }

  @Test
  public void testCreate_derivesLoggingScopeOnlyWhenNeeded() throws Exception {
    String saJson =
        BigQueryJdbcBaseTest.buildServiceAccountJson(
                "sa@scoped-project.iam.gserviceaccount.com", "scoped-project", null)
            .toString();
    ServiceAccountCredentials baseSa =
        (ServiceAccountCredentials)
            TelemetryTransportConfig.resolveCredentialsFromString(
                saJson, Collections.emptyMap(), null);
    ServiceAccountCredentials bqScoped =
        (ServiceAccountCredentials)
            baseSa.createScoped(
                Collections.singletonList("https://www.googleapis.com/auth/bigquery"));

    TelemetryTransportConfig bqConfig =
        TelemetryTransportConfig.builder()
            .setProjectId("scoped-project")
            .setFallbackCredentials(bqScoped)
            .build();
    try (GcpLogWriter writer =
        GcpLogWriter.create(null, bqConfig, GcpLogWriterTest::testResource, 500L)) {
      ServiceAccountCredentials actual =
          (ServiceAccountCredentials)
              writer.getLoggingClient().getSettings().getCredentialsProvider().getCredentials();
      assertThat(actual.getScopes()).containsExactly(GcpLogWriter.LOGGING_WRITE_SCOPE);
      assertThat(bqScoped.getScopes()).containsExactly("https://www.googleapis.com/auth/bigquery");
    }

    ImpersonatedCredentials impersonatedBqOnly =
        ImpersonatedCredentials.create(
            baseSa,
            "target@scoped-project.iam.gserviceaccount.com",
            null,
            Collections.singletonList("https://www.googleapis.com/auth/bigquery"),
            3600);
    TelemetryTransportConfig impersonatedConfig =
        TelemetryTransportConfig.builder()
            .setProjectId("scoped-project")
            .setFallbackCredentials(impersonatedBqOnly)
            .build();
    try (GcpLogWriter writer =
        GcpLogWriter.create(null, impersonatedConfig, GcpLogWriterTest::testResource, 500L)) {
      Credentials actual =
          writer.getLoggingClient().getSettings().getCredentialsProvider().getCredentials();
      assertThat(actual).isInstanceOf(ImpersonatedCredentials.class);
      assertNotSame(impersonatedBqOnly, actual);
    }

    // When impersonation scopes already include logging.write, skip re-scoping.
    ImpersonatedCredentials impersonatedWithLogging =
        ImpersonatedCredentials.create(
            baseSa,
            "target@scoped-project.iam.gserviceaccount.com",
            null,
            Arrays.asList(
                "https://www.googleapis.com/auth/bigquery", GcpLogWriter.LOGGING_WRITE_SCOPE),
            3600);
    assertSame(
        impersonatedWithLogging,
        TelemetryTransportConfig.ensureTelemetryScope(
            impersonatedWithLogging, GcpLogWriter.LOGGING_WRITE_SCOPE));

    ComputeEngineCredentials gceCreds = ComputeEngineCredentials.create();
    assertSame(
        gceCreds,
        TelemetryTransportConfig.ensureTelemetryScope(gceCreds, GcpLogWriter.LOGGING_WRITE_SCOPE));
  }

  @Test
  public void testCreate_routesThroughAuthenticatedProxyAndTrustStoreEndToEnd() throws Exception {
    AtomicReference<WriteLogEntriesRequest> capturedRequest = new AtomicReference<>();
    AtomicReference<String> capturedAuthHeader = new AtomicReference<>();
    CountDownLatch receivedLatch = new CountDownLatch(1);

    MethodDescriptor<WriteLogEntriesRequest, WriteLogEntriesResponse> writeMethod =
        MethodDescriptor.<WriteLogEntriesRequest, WriteLogEntriesResponse>newBuilder()
            .setType(MethodDescriptor.MethodType.UNARY)
            .setFullMethodName("google.logging.v2.LoggingServiceV2/WriteLogEntries")
            .setRequestMarshaller(
                ProtoUtils.marshaller(WriteLogEntriesRequest.getDefaultInstance()))
            .setResponseMarshaller(
                ProtoUtils.marshaller(WriteLogEntriesResponse.getDefaultInstance()))
            .build();

    ServerServiceDefinition loggingService =
        ServerServiceDefinition.builder("google.logging.v2.LoggingServiceV2")
            .addMethod(
                writeMethod,
                ServerCalls.asyncUnaryCall(
                    (request, responseObserver) -> {
                      capturedRequest.set(request);
                      receivedLatch.countDown();
                      responseObserver.onNext(WriteLogEntriesResponse.getDefaultInstance());
                      responseObserver.onCompleted();
                    }))
            .build();

    Server grpcServer =
        NettyServerBuilder.forAddress(new InetSocketAddress("localhost", 0))
            .sslContext(TestUtilities.createLocalhostGrpcServerSslContext())
            .addService(
                ServerInterceptors.intercept(
                    loggingService,
                    TestUtilities.createAuthorizationCapturingInterceptor(capturedAuthHeader)))
            .build()
            .start();

    try (TestUtilities.LoopbackConnectProxy proxy =
        new TestUtilities.LoopbackConnectProxy("proxy-user", "proxy-pass")) {
      String trustStorePath = TestUtilities.getTestResourcePath("localhost-truststore.jks");
      Map<String, String> proxyProps = new HashMap<>();
      proxyProps.put(BigQueryJdbcUrlUtility.PROXY_HOST_PROPERTY_NAME, "127.0.0.1");
      proxyProps.put(
          BigQueryJdbcUrlUtility.PROXY_PORT_PROPERTY_NAME, String.valueOf(proxy.getPort()));
      proxyProps.put(BigQueryJdbcUrlUtility.PROXY_USER_ID_PROPERTY_NAME, "proxy-user");
      proxyProps.put(BigQueryJdbcUrlUtility.PROXY_PASSWORD_PROPERTY_NAME, "proxy-pass");

      TransportChannelProvider baseProvider =
          BigQueryJdbcProxyUtility.getTransportChannelProvider(
              proxyProps, trustStorePath, "changeit", "JKS", null, "Test");
      TransportChannelProvider localhostProvider =
          baseProvider.withEndpoint("localhost:" + grpcServer.getPort());

      GoogleCredentials tokenCreds = TestUtilities.createTokenCredentials("logging-proxy-token");
      TelemetryTransportConfig config =
          TelemetryTransportConfig.builder()
              .setProjectId("proxy-log-proj")
              .setFallbackCredentials(tokenCreds)
              .setProxyProperties(proxyProps)
              .setSslTrustStore(trustStorePath, "changeit", "JKS", null)
              .setTransportChannelProvider(localhostProvider)
              .build();

      try (GcpLogWriter writer =
          GcpLogWriter.create(null, config, GcpLogWriterTest::testResource, 5_000L)) {
        writer.write(
            "test-log",
            LogSeverity.INFO,
            Instant.now(),
            "proxied-gapic-log",
            "0123456789abcdef0123456789abcdef",
            "0123456789abcdef",
            true,
            "conn-proxy-1");
        assertTrue(
            receivedLatch.await(15, TimeUnit.SECONDS), "GAPIC log write should reach server");
      }

      assertTrue(proxy.getConnectCount() > 0, "GAPIC LoggingClient must tunnel through CONNECT");
      assertEquals("Bearer logging-proxy-token", capturedAuthHeader.get());
      assertNotNull(capturedRequest.get());
      LogEntry entry = capturedRequest.get().getEntries(0);
      assertEquals("proxied-gapic-log", entry.getTextPayload());
      assertEquals(
          "projects/proxy-log-proj/traces/0123456789abcdef0123456789abcdef", entry.getTrace());
      assertTrue(entry.getTraceSampled());
      assertEquals("conn-proxy-1", entry.getLabelsMap().get("jdbc.connection_id"));
    } finally {
      grpcServer.shutdownNow();
      grpcServer.awaitTermination(5, TimeUnit.SECONDS);
    }
  }

  @Test
  public void testCreate_computeEngineCredentials_defersUniverseCheckAndBlocksMismatch()
      throws Exception {
    ComputeEngineCredentials mismatchedGce = mockComputeEngineCredentials("gce-secret-token");
    when(mismatchedGce.getUniverseDomain()).thenReturn(BigQueryJdbcBaseTest.CUSTOM_UNIVERSE_DOMAIN);

    List<String> allThreadWarnings = new CopyOnWriteArrayList<>();
    Logger rootLogger = BigQueryJdbcRootLogger.getRootLogger();
    Handler allThreadHandler =
        new Handler() {
          @Override
          public void publish(LogRecord record) {
            if (record.getLevel().intValue() >= Level.WARNING.intValue()
                && record.getMessage() != null) {
              allThreadWarnings.add(record.getMessage());
            }
          }

          @Override
          public void flush() {}

          @Override
          public void close() {}
        };
    rootLogger.addHandler(allThreadHandler);

    try (LocalLoggingServer server = new LocalLoggingServer()) {
      TelemetryTransportConfig config =
          TelemetryTransportConfig.builder()
              .setProjectId("gce-log-proj")
              .setFallbackCredentials(mismatchedGce)
              .setTransportChannelProvider(server.channelProvider())
              .build();

      try (GcpLogWriter writer =
          GcpLogWriter.create(null, config, GcpLogWriterTest::testResource, 5_000L)) {
        verify(mismatchedGce, never()).getUniverseDomain();

        writer.write(
            "test-log", LogSeverity.INFO, Instant.now(), "blocked-1", null, null, false, "conn-1");
        assertTrue(GcpLogWriter.flushAll(Collections.singletonList(writer), 5_000L));

        // Second write after mismatch is latched must short-circuit without enqueuing a new batch.
        writer.write(
            "test-log", LogSeverity.INFO, Instant.now(), "blocked-2", null, null, false, "conn-1");
        assertEquals(
            0,
            writer.getPendingWriteCount(),
            "Latched universe mismatch must short-circuit before enqueuing a new pending write");
      }

      assertTrue(
          server.requests.isEmpty(),
          "Mismatched ComputeEngineCredentials must not send any WriteLogEntries RPC");
      verify(mismatchedGce, times(1)).getUniverseDomain();
      verify(mismatchedGce, never()).getRequestMetadata(any(), any(), any());
      verify(mismatchedGce, never()).getRequestMetadata(any());

      assertTrue(
          allThreadWarnings.stream()
              .anyMatch(msg -> msg.contains("does not match the universe domain")),
          "Expected universe-domain mismatch warning, got: " + allThreadWarnings);
      assertTrue(
          allThreadWarnings.stream().anyMatch(msg -> msg.contains("dropped 2 log write(s)")),
          "Expected dropped writes summary for both entries, got: " + allThreadWarnings);
    } finally {
      rootLogger.removeHandler(allThreadHandler);
    }
  }

  @Test
  public void testCreate_computeEngineCredentials_retriesTransientUniverseIoExceptionAndRecovers()
      throws Exception {
    ComputeEngineCredentials flakyGce = mockComputeEngineCredentials("gce-recovered-token");
    when(flakyGce.getUniverseDomain())
        .thenThrow(new IOException("MDS temporarily unavailable"))
        .thenReturn("GOOGLEAPIS.COM");

    try (LocalLoggingServer server = new LocalLoggingServer()) {
      TelemetryTransportConfig config =
          TelemetryTransportConfig.builder()
              .setProjectId("gce-retry-proj")
              .setFallbackCredentials(flakyGce)
              .setTransportChannelProvider(server.channelProvider())
              .build();

      try (GcpLogWriter writer =
          GcpLogWriter.create(null, config, GcpLogWriterTest::testResource, 5_000L)) {
        verify(flakyGce, never()).getUniverseDomain();

        writer.write(
            "test-log",
            LogSeverity.INFO,
            Instant.now(),
            "during-mds-outage",
            null,
            null,
            false,
            "conn-1");
        assertTrue(GcpLogWriter.flushAll(Collections.singletonList(writer), 5_000L));
        assertTrue(
            server.requests.isEmpty(),
            "Transient MDS IOException must not send unvalidated log entries");

        writer.write(
            "test-log",
            LogSeverity.INFO,
            Instant.now(),
            "after-mds-recovery",
            null,
            null,
            false,
            "conn-1");
        assertTrue(GcpLogWriter.flushAll(Collections.singletonList(writer), 5_000L));

        writer.write(
            "test-log",
            LogSeverity.INFO,
            Instant.now(),
            "third-cached-universe",
            null,
            null,
            false,
            "conn-1");
      }

      List<String> payloads = server.textPayloads();
      assertThat(payloads).containsExactly("after-mds-recovery", "third-cached-universe");
      assertEquals("Bearer gce-recovered-token", server.authHeader.get());
      verify(flakyGce, times(2)).getUniverseDomain();
    }
  }

  @Test
  public void testCreate_computeEngineCredentials_matchingUniverseExportsWithoutDroppingEarlyLogs()
      throws Exception {
    ComputeEngineCredentials matchingGce = mockComputeEngineCredentials("gce-match-token");
    when(matchingGce.getUniverseDomain()).thenReturn("googleapis.com");

    try (LocalLoggingServer server = new LocalLoggingServer()) {
      TelemetryTransportConfig config =
          TelemetryTransportConfig.builder()
              .setProjectId("gce-match-proj")
              .setFallbackCredentials(matchingGce)
              .setTransportChannelProvider(server.channelProvider())
              .build();

      try (GcpLogWriter writer =
          GcpLogWriter.create(null, config, GcpLogWriterTest::testResource, 5_000L)) {
        verify(matchingGce, never()).getUniverseDomain();

        writer.write(
            "test-log", LogSeverity.INFO, Instant.now(), "early-log-1", null, null, false, "c1");
        writer.write(
            "test-log", LogSeverity.INFO, Instant.now(), "early-log-2", null, null, false, "c1");
      }

      assertThat(server.textPayloads()).containsExactly("early-log-1", "early-log-2");
      assertEquals("Bearer gce-match-token", server.authHeader.get());
      assertThat(server.apiClientHeader.get()).contains("cred-type/mds");
      verify(matchingGce, times(1)).getUniverseDomain();
    }
  }

  @Test
  public void testCreate_impersonatedComputeEngineCredentials_defersAndBlocksMismatch()
      throws Exception {
    ComputeEngineCredentials sourceGce = mockComputeEngineCredentials("gce-source-token");
    when(sourceGce.getUniverseDomain()).thenReturn(BigQueryJdbcBaseTest.CUSTOM_UNIVERSE_DOMAIN);
    ImpersonatedCredentials impersonatedGce =
        ImpersonatedCredentials.create(
            sourceGce,
            "target@proj.iam.gserviceaccount.com",
            null,
            Collections.singletonList(GcpLogWriter.LOGGING_WRITE_SCOPE),
            3600);

    try (LocalLoggingServer server = new LocalLoggingServer()) {
      TelemetryTransportConfig config =
          TelemetryTransportConfig.builder()
              .setProjectId("gce-imp-proj")
              .setFallbackCredentials(impersonatedGce)
              .setTransportChannelProvider(server.channelProvider())
              .build();

      try (GcpLogWriter writer =
          GcpLogWriter.create(null, config, GcpLogWriterTest::testResource, 5_000L)) {
        verify(sourceGce, never()).getUniverseDomain();

        writer.write(
            "test-log",
            LogSeverity.INFO,
            Instant.now(),
            "blocked-impersonated",
            null,
            null,
            false,
            "conn-1");
      }

      assertTrue(
          server.requests.isEmpty(),
          "Mismatched GCE-backed ImpersonatedCredentials must not send any WriteLogEntries RPC");
      verify(sourceGce, times(1)).getUniverseDomain();
      verify(sourceGce, never()).getRequestMetadata(any(), any(), any());
      verify(sourceGce, never()).getRequestMetadata(any());
      verify(sourceGce, never()).getRequestMetadata();
    }
  }

  @Test
  public void testCreate_computeEngineCredentials_customUniverseMatchAndReverseMismatch()
      throws Exception {
    ComputeEngineCredentials matchingCustomGce = mockComputeEngineCredentials("gce-custom-token");
    when(matchingCustomGce.getUniverseDomain())
        .thenReturn(BigQueryJdbcBaseTest.CUSTOM_UNIVERSE_DOMAIN);

    try (LocalLoggingServer server = new LocalLoggingServer()) {
      TelemetryTransportConfig matchingConfig =
          TelemetryTransportConfig.builder()
              .setProjectId("gce-custom-proj")
              .setUniverseDomain(BigQueryJdbcBaseTest.CUSTOM_UNIVERSE_DOMAIN)
              .setFallbackCredentials(matchingCustomGce)
              .setTransportChannelProvider(server.channelProvider())
              .build();

      try (GcpLogWriter writer =
          GcpLogWriter.create(null, matchingConfig, GcpLogWriterTest::testResource, 5_000L)) {
        verify(matchingCustomGce, never()).getUniverseDomain();
        writer.write(
            "test-log", LogSeverity.INFO, Instant.now(), "custom-match-1", null, null, false, "c1");
      }

      assertThat(server.textPayloads()).containsExactly("custom-match-1");
      assertEquals("Bearer gce-custom-token", server.authHeader.get());
      verify(matchingCustomGce, times(1)).getUniverseDomain();
    }

    ComputeEngineCredentials defaultUniverseGce = mockComputeEngineCredentials("gce-default-token");
    when(defaultUniverseGce.getUniverseDomain()).thenReturn("googleapis.com");

    try (LocalLoggingServer server = new LocalLoggingServer()) {
      TelemetryTransportConfig reverseMismatchConfig =
          TelemetryTransportConfig.builder()
              .setProjectId("gce-custom-proj")
              .setUniverseDomain(BigQueryJdbcBaseTest.CUSTOM_UNIVERSE_DOMAIN)
              .setFallbackCredentials(defaultUniverseGce)
              .setTransportChannelProvider(server.channelProvider())
              .build();

      try (GcpLogWriter writer =
          GcpLogWriter.create(
              null, reverseMismatchConfig, GcpLogWriterTest::testResource, 5_000L)) {
        verify(defaultUniverseGce, never()).getUniverseDomain();
        writer.write(
            "test-log",
            LogSeverity.INFO,
            Instant.now(),
            "reverse-blocked",
            null,
            null,
            false,
            "c1");
      }

      assertTrue(
          server.requests.isEmpty(),
          "Default-universe GCE credentials against custom target universe must send 0 RPCs");
      verify(defaultUniverseGce, times(1)).getUniverseDomain();
      verify(defaultUniverseGce, never()).getRequestMetadata(any(), any(), any());
      verify(defaultUniverseGce, never()).getRequestMetadata(any());
    }
  }

  @Test
  public void testCreate_disablesStreamWatchdogAndCapsBackgroundExecutorToOneExpiringDaemonThread()
      throws Exception {
    TelemetryTransportConfig config =
        TelemetryTransportConfig.builder()
            .setProjectId("exec-test-proj")
            .setFallbackCredentials(TestUtilities.createTokenCredentials("tok"))
            .build();
    ScheduledThreadPoolExecutor executor;
    try (GcpLogWriter writer =
        GcpLogWriter.create(null, config, GcpLogWriterTest::testResource, 500L)) {
      LoggingSettings settings = writer.getLoggingClient().getSettings();
      assertNull(settings.getWatchdogProvider(), "Stream watchdog must be disabled");

      ExecutorProvider executorProvider = settings.getBackgroundExecutorProvider();
      assertNotNull(executorProvider);
      assertTrue(
          executorProvider.shouldAutoClose(),
          "Per-writer background executor must auto-close with LoggingClient");
      ScheduledExecutorService scheduled = executorProvider.getExecutor();
      assertTrue(scheduled instanceof ScheduledThreadPoolExecutor);
      executor = (ScheduledThreadPoolExecutor) scheduled;
      assertEquals(1, executor.getCorePoolSize());
      assertTrue(executor.allowsCoreThreadTimeOut());
      assertTrue(executor.getRemoveOnCancelPolicy());
      assertEquals(
          0,
          executor.getPoolSize(),
          "Disabling the stream watchdog should avoid spawning background threads while idle");

      AtomicReference<String> workerMdc = new AtomicReference<>("unset");
      Thread workerThread;
      try (BigQueryJdbcMdc.MdcCloseable ignored =
          BigQueryJdbcMdc.registerInstance("caller-conn-mdc")) {
        workerThread =
            executor
                .submit(
                    () -> {
                      workerMdc.set(BigQueryJdbcMdc.getConnectionId());
                      return Thread.currentThread();
                    })
                .get(5, TimeUnit.SECONDS);
      }
      assertTrue(workerThread.isDaemon(), "Background executor thread must be a daemon");
      assertThat(workerThread.getName()).startsWith("bigquery-jdbc-gcp-logging-");
      assertNull(
          workerMdc.get(), "Background executor thread must not inherit caller connection MDC");
    }
    assertTrue(
        executor.isShutdown(),
        "Closing GcpLogWriter must shut down its per-writer background executor");
  }

  @Test
  public void testCloseAll_isolatesPerWriterCloseException() {
    LoggingClient failingClient = mockClient(mockCallable());
    doThrow(new RuntimeException("simulated close failure")).when(failingClient).close();
    LoggingClient healthyClient = mockClient(mockCallable());

    GcpLogWriter failingWriter = newWriter(failingClient, 500L);
    GcpLogWriter healthyWriter = newWriter(healthyClient, 500L);

    GcpLogWriter.closeAll(Arrays.asList(failingWriter, healthyWriter), 500L);

    verify(failingClient, times(1)).close();
    verify(healthyClient, times(1)).close();
    assertThat(warnings()).hasSize(1);
    assertThat(warnings().get(0)).contains("simulated close failure");
  }

  @Test
  public void testCloseAll_sharesSingleBoundedDeadlineAndClosesFlushedWritersCleanly() {
    UnaryCallable<WriteLogEntriesRequest, WriteLogEntriesResponse> doneCallable = mockCallable();
    when(doneCallable.futureCall(any()))
        .thenReturn(ApiFutures.immediateFuture(WriteLogEntriesResponse.getDefaultInstance()));
    LoggingClient doneClient = mockClient(doneCallable);

    UnaryCallable<WriteLogEntriesRequest, WriteLogEntriesResponse> stuckCallable1 = mockCallable();
    when(stuckCallable1.futureCall(any())).thenReturn(SettableApiFuture.create());
    LoggingClient stuckClient1 = mockClient(stuckCallable1);

    UnaryCallable<WriteLogEntriesRequest, WriteLogEntriesResponse> stuckCallable2 = mockCallable();
    when(stuckCallable2.futureCall(any())).thenReturn(SettableApiFuture.create());
    LoggingClient stuckClient2 = mockClient(stuckCallable2);

    GcpLogWriter doneWriter = newWriter(doneClient, 5_000L);
    GcpLogWriter stuckWriter1 = newWriter(stuckClient1, 5_000L);
    GcpLogWriter stuckWriter2 = newWriter(stuckClient2, 5_000L);
    doneWriter.write("log-a", LogSeverity.INFO, Instant.now(), "done", null, null, false, "c1");
    stuckWriter1.write("log-a", LogSeverity.INFO, Instant.now(), "stuck1", null, null, false, "c2");
    stuckWriter2.write("log-a", LogSeverity.INFO, Instant.now(), "stuck2", null, null, false, "c3");

    long startNanos = System.nanoTime();
    GcpLogWriter.closeAll(Arrays.asList(doneWriter, stuckWriter1, stuckWriter2), 80L);
    long elapsedMillis = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - startNanos);

    assertTrue(
        elapsedMillis < 2_000L,
        "closeAll must share a single bounded deadline instead of waiting per writer; elapsed="
            + elapsedMillis
            + "ms");
    verify(doneClient, times(1)).close();
    verify(doneClient, never()).shutdownNow();
    verify(stuckClient1, times(1)).shutdownNow();
    verify(stuckClient1, never()).close();
    verify(stuckClient2, times(1)).shutdownNow();
    verify(stuckClient2, never()).close();

    // Zero-timeout closeAll closes idle writers cleanly and aborts stuck writers immediately.
    UnaryCallable<WriteLogEntriesRequest, WriteLogEntriesResponse> idleCallable = mockCallable();
    LoggingClient idleClient = mockClient(idleCallable);
    UnaryCallable<WriteLogEntriesRequest, WriteLogEntriesResponse> zeroStuckCallable =
        mockCallable();
    when(zeroStuckCallable.futureCall(any())).thenReturn(SettableApiFuture.create());
    LoggingClient zeroStuckClient = mockClient(zeroStuckCallable);

    GcpLogWriter idleWriter = newWriter(idleClient, 5_000L);
    GcpLogWriter zeroStuckWriter = newWriter(zeroStuckClient, 5_000L);
    zeroStuckWriter.write(
        "log-a", LogSeverity.INFO, Instant.now(), "stuck-zero", null, null, false, "c4");

    GcpLogWriter.closeAll(Arrays.asList(idleWriter, zeroStuckWriter), 0L);

    verify(idleClient, times(1)).close();
    verify(idleClient, never()).shutdownNow();
    verify(zeroStuckClient, times(1)).shutdownNow();
    verify(zeroStuckClient, never()).close();
  }

  private static ComputeEngineCredentials mockComputeEngineCredentials(String bearerToken)
      throws IOException {
    ComputeEngineCredentials gce =
        mock(ComputeEngineCredentials.class, withSettings().withoutAnnotations());
    when(gce.getAuthenticationType()).thenReturn("OAuth2");
    when(gce.getMetricsCredentialType()).thenReturn(CredentialTypeForMetrics.VM_CREDENTIALS);
    when(gce.hasRequestMetadata()).thenReturn(true);
    when(gce.hasRequestMetadataOnly()).thenReturn(true);
    Map<String, List<String>> headers =
        Collections.singletonMap(
            "Authorization", Collections.singletonList("Bearer " + bearerToken));
    when(gce.getRequestMetadata()).thenReturn(headers);
    when(gce.getRequestMetadata(any())).thenReturn(headers);
    doAnswer(
            invocation -> {
              RequestMetadataCallback callback = invocation.getArgument(2);
              callback.onSuccess(headers);
              return null;
            })
        .when(gce)
        .getRequestMetadata(any(), any(), any());
    return gce;
  }

  private static final class LocalLoggingServer implements AutoCloseable {
    final List<WriteLogEntriesRequest> requests = new CopyOnWriteArrayList<>();
    final AtomicReference<String> authHeader = new AtomicReference<>();
    final AtomicReference<String> apiClientHeader = new AtomicReference<>();
    private final Server server;

    private LocalLoggingServer() throws Exception {
      MethodDescriptor<WriteLogEntriesRequest, WriteLogEntriesResponse> writeMethod =
          MethodDescriptor.<WriteLogEntriesRequest, WriteLogEntriesResponse>newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName("google.logging.v2.LoggingServiceV2/WriteLogEntries")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(WriteLogEntriesRequest.getDefaultInstance()))
              .setResponseMarshaller(
                  ProtoUtils.marshaller(WriteLogEntriesResponse.getDefaultInstance()))
              .build();

      ServerServiceDefinition loggingService =
          ServerServiceDefinition.builder("google.logging.v2.LoggingServiceV2")
              .addMethod(
                  writeMethod,
                  ServerCalls.asyncUnaryCall(
                      (request, responseObserver) -> {
                        requests.add(request);
                        responseObserver.onNext(WriteLogEntriesResponse.getDefaultInstance());
                        responseObserver.onCompleted();
                      }))
              .build();

      ServerInterceptor headerCapture =
          new ServerInterceptor() {
            @Override
            public <ReqT, RespT> ServerCall.Listener<ReqT> interceptCall(
                ServerCall<ReqT, RespT> call,
                Metadata headers,
                ServerCallHandler<ReqT, RespT> next) {
              authHeader.set(
                  headers.get(Metadata.Key.of("authorization", Metadata.ASCII_STRING_MARSHALLER)));
              apiClientHeader.set(
                  headers.get(
                      Metadata.Key.of("x-goog-api-client", Metadata.ASCII_STRING_MARSHALLER)));
              return next.startCall(call, headers);
            }
          };

      this.server =
          NettyServerBuilder.forAddress(new InetSocketAddress("localhost", 0))
              .sslContext(TestUtilities.createLocalhostGrpcServerSslContext())
              .addService(ServerInterceptors.intercept(loggingService, headerCapture))
              .build()
              .start();
    }

    TransportChannelProvider channelProvider() throws Exception {
      String trustStorePath = TestUtilities.getTestResourcePath("localhost-truststore.jks");
      return BigQueryJdbcProxyUtility.getTransportChannelProvider(
              Collections.emptyMap(), trustStorePath, "changeit", "JKS", null, "Test")
          .withEndpoint("localhost:" + server.getPort());
    }

    List<String> textPayloads() {
      return requests.stream()
          .flatMap(req -> req.getEntriesList().stream())
          .map(LogEntry::getTextPayload)
          .collect(Collectors.toList());
    }

    @Override
    public void close() throws InterruptedException {
      server.shutdownNow();
      server.awaitTermination(5, TimeUnit.SECONDS);
    }
  }
}

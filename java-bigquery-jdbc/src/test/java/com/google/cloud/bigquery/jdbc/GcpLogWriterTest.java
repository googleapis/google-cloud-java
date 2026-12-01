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
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.google.api.MonitoredResource;
import com.google.api.core.ApiFutures;
import com.google.api.core.SettableApiFuture;
import com.google.api.gax.rpc.TransportChannelProvider;
import com.google.api.gax.rpc.UnaryCallable;
import com.google.auth.oauth2.AccessToken;
import com.google.auth.oauth2.GoogleCredentials;
import com.google.auth.oauth2.ServiceAccountCredentials;
import com.google.cloud.bigquery.exception.BigQueryJdbcRuntimeException;
import com.google.cloud.bigquery.jdbc.BigQueryJdbcOpenTelemetry.TelemetryTransportConfig;
import com.google.cloud.logging.v2.LoggingClient;
import com.google.logging.type.LogSeverity;
import com.google.logging.v2.WriteLogEntriesRequest;
import com.google.logging.v2.WriteLogEntriesResponse;
import java.io.IOException;
import java.time.Instant;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.logging.Level;
import java.util.logging.LogRecord;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;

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
    return mock(UnaryCallable.class);
  }

  @Test
  public void testWriteAfterClose_isNoOp_andDoubleCloseIsIdempotent() {
    LoggingClient client = mock(LoggingClient.class);
    UnaryCallable<WriteLogEntriesRequest, WriteLogEntriesResponse> callable = mockCallable();
    when(client.writeLogEntriesCallable()).thenReturn(callable);
    when(callable.futureCall(any()))
        .thenReturn(ApiFutures.immediateFuture(WriteLogEntriesResponse.getDefaultInstance()));

    GcpLogWriter writer = new GcpLogWriter(client, "test-project", GLOBAL_RESOURCE, 6_000L);
    writer.write("log-a", LogSeverity.INFO, Instant.now(), "before-close", null, null, "conn-1");
    writer.close();
    writer.close();
    writer.write("log-a", LogSeverity.INFO, Instant.now(), "after-close", null, null, "conn-1");

    verify(callable, times(1)).futureCall(any());
    verify(client, times(1)).close();
    verify(client, never()).shutdownNow();
  }

  @Test
  public void testWrite_guardsAgainstReentrantLogging() {
    LoggingClient client = mock(LoggingClient.class);
    UnaryCallable<WriteLogEntriesRequest, WriteLogEntriesResponse> callable = mockCallable();
    when(client.writeLogEntriesCallable()).thenReturn(callable);

    AtomicReference<GcpLogWriter> writerRef = new AtomicReference<>();
    AtomicInteger invocations = new AtomicInteger(0);
    when(callable.futureCall(any()))
        .thenAnswer(
            invocation -> {
              if (invocations.incrementAndGet() == 1) {
                writerRef
                    .get()
                    .write("log-a", LogSeverity.INFO, Instant.now(), "nested", null, null, "c1");
              }
              return ApiFutures.immediateFuture(WriteLogEntriesResponse.getDefaultInstance());
            });

    GcpLogWriter writer = new GcpLogWriter(client, "test-project", GLOBAL_RESOURCE, 6_000L);
    writerRef.set(writer);
    try {
      writer.write("log-a", LogSeverity.INFO, Instant.now(), "outer", null, null, "c1");
      assertEquals(1, invocations.get(), "Re-entrant write must be skipped");
    } finally {
      writer.close();
    }
  }

  @Test
  public void testClose_callsShutdownNowWhenFlushTimesOut() {
    LoggingClient client = mock(LoggingClient.class);
    UnaryCallable<WriteLogEntriesRequest, WriteLogEntriesResponse> callable = mockCallable();
    when(client.writeLogEntriesCallable()).thenReturn(callable);
    SettableApiFuture<WriteLogEntriesResponse> stalledFuture = SettableApiFuture.create();
    when(callable.futureCall(any())).thenReturn(stalledFuture);

    GcpLogWriter writer = new GcpLogWriter(client, "test-project", GLOBAL_RESOURCE, 50L);
    writer.write("log-a", LogSeverity.WARNING, Instant.now(), "stalled", null, null, "conn-1");
    writer.close();

    verify(client, times(1)).shutdownNow();
    verify(client, never()).close();
  }

  @Test
  public void testFlush_restoresInterruptFlagAndCloseCallsShutdownNow() {
    LoggingClient client = mock(LoggingClient.class);
    UnaryCallable<WriteLogEntriesRequest, WriteLogEntriesResponse> callable = mockCallable();
    when(client.writeLogEntriesCallable()).thenReturn(callable);
    SettableApiFuture<WriteLogEntriesResponse> stalledFuture = SettableApiFuture.create();
    when(callable.futureCall(any())).thenReturn(stalledFuture);

    GcpLogWriter writer = new GcpLogWriter(client, "test-project", GLOBAL_RESOURCE, 5_000L);
    writer.write("log-a", LogSeverity.INFO, Instant.now(), "pending", null, null, "conn-1");

    Thread.currentThread().interrupt();
    try {
      writer.flush();
      assertTrue(Thread.currentThread().isInterrupted(), "flush() must restore interrupt flag");
    } finally {
      assertTrue(Thread.interrupted());
    }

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
  public void testConcurrentWriteAndClose_shutsDownStalledWriterAndSwallowsPostCloseRejection()
      throws Exception {
    LoggingClient client = mock(LoggingClient.class);
    UnaryCallable<WriteLogEntriesRequest, WriteLogEntriesResponse> callable = mockCallable();
    when(client.writeLogEntriesCallable()).thenReturn(callable);

    CountDownLatch insideFutureCall = new CountDownLatch(1);
    CountDownLatch shutdownCalled = new CountDownLatch(1);
    when(callable.futureCall(any()))
        .thenAnswer(
            invocation -> {
              insideFutureCall.countDown();
              assertTrue(shutdownCalled.await(5, TimeUnit.SECONDS));
              throw new RejectedExecutionException("executor shut down during close");
            });
    doAnswer(
            invocation -> {
              shutdownCalled.countDown();
              return null;
            })
        .when(client)
        .shutdownNow();

    GcpLogWriter writer = new GcpLogWriter(client, "test-project", GLOBAL_RESOURCE, 50L);
    AtomicReference<Throwable> writerFailure = new AtomicReference<>();
    Thread writerThread =
        new Thread(
            () -> {
              try {
                writer.write("log-a", LogSeverity.INFO, Instant.now(), "msg", null, null, "c1");
              } catch (Throwable t) {
                writerFailure.set(t);
              }
            });
    writerThread.start();
    assertTrue(insideFutureCall.await(5, TimeUnit.SECONDS));

    writer.close();
    writerThread.join(5_000L);
    assertFalse(writerThread.isAlive());
    assertThat(writerFailure.get()).isNull();
    verify(client, times(1)).shutdownNow();
  }

  @Test
  public void testResolveLoggingProjectId_precedenceAndMissingProject() {
    String saJson =
        BigQueryJdbcBaseTest.buildServiceAccountJson(
                "sa@sa-project.iam.gserviceaccount.com", "sa-project", null)
            .toString();
    ServiceAccountCredentials sa =
        (ServiceAccountCredentials)
            BigQueryJdbcOpenTelemetry.resolveCredentialsFromString(saJson, null, null);

    assertEquals(
        "explicit-proj",
        GcpLogWriter.resolveLoggingProjectId(" explicit-proj ", sa, () -> "default-proj"));
    assertEquals(
        "sa-project", GcpLogWriter.resolveLoggingProjectId("   ", sa, () -> "default-proj"));
    assertEquals(
        "default-proj", GcpLogWriter.resolveLoggingProjectId(null, null, () -> "default-proj"));

    BigQueryJdbcRuntimeException ex =
        assertThrows(
            BigQueryJdbcRuntimeException.class,
            () -> GcpLogWriter.resolveLoggingProjectId(null, null, () -> null));
    assertThat(ex.getMessage()).contains("project ID");
  }

  @Test
  public void testWriteFailure_logsFirstErrorOnceAndSummarizesDroppedCountOnClose() {
    LoggingClient client = mock(LoggingClient.class);
    UnaryCallable<WriteLogEntriesRequest, WriteLogEntriesResponse> callable = mockCallable();
    when(client.writeLogEntriesCallable()).thenReturn(callable);
    when(callable.futureCall(any()))
        .thenReturn(ApiFutures.immediateFailedFuture(new RuntimeException("PERMISSION_DENIED")));

    GcpLogWriter writer = new GcpLogWriter(client, "test-project", GLOBAL_RESOURCE, 6_000L);
    writer.write("log-a", LogSeverity.INFO, Instant.now(), "msg-1", null, null, "conn-1");
    writer.write("log-a", LogSeverity.INFO, Instant.now(), "msg-2", null, null, "conn-1");
    writer.write("log-a", LogSeverity.INFO, Instant.now(), "msg-3", null, null, "conn-1");

    List<String> warningsBeforeClose =
        capturedLogs.stream()
            .filter(r -> r.getLevel().intValue() >= Level.WARNING.intValue())
            .map(LogRecord::getMessage)
            .collect(Collectors.toList());
    assertEquals(
        1, warningsBeforeClose.size(), "Only the first async failure should log a warning");
    assertThat(warningsBeforeClose.get(0)).contains("PERMISSION_DENIED");

    writer.close();
    List<String> warningsAfterClose =
        capturedLogs.stream()
            .filter(r -> r.getLevel().intValue() >= Level.WARNING.intValue())
            .map(LogRecord::getMessage)
            .collect(Collectors.toList());
    assertEquals(2, warningsAfterClose.size(), "close() should summarize total dropped batches");
    assertThat(warningsAfterClose.get(1)).contains("3");
  }

  @Test
  public void testGetOrDetectMonitoredResource_cachesPerProjectId() {
    GcpLogWriter.clearMonitoredResourceCacheForTest();
    try {
      AtomicInteger detections = new AtomicInteger(0);
      MonitoredResource first =
          GcpLogWriter.getOrDetectMonitoredResource(
              "proj-a",
              id -> {
                detections.incrementAndGet();
                return testResource(id);
              });
      MonitoredResource second =
          GcpLogWriter.getOrDetectMonitoredResource(
              "proj-a",
              id -> {
                detections.incrementAndGet();
                return testResource(id);
              });
      MonitoredResource otherProject =
          GcpLogWriter.getOrDetectMonitoredResource(
              "proj-b",
              id -> {
                detections.incrementAndGet();
                return testResource(id);
              });

      assertThat(first).isSameInstanceAs(second);
      assertThat(first).isNotSameInstanceAs(otherProject);
      assertEquals(2, detections.get());
    } finally {
      GcpLogWriter.clearMonitoredResourceCacheForTest();
    }
  }

  @Test
  public void testCreate_wrapsClientInitializationFailure() throws Exception {
    TransportChannelProvider failingProvider = mock(TransportChannelProvider.class);
    when(failingProvider.needsEndpoint()).thenReturn(false);
    when(failingProvider.getTransportName()).thenReturn("grpc");
    when(failingProvider.withUseS2A(anyBoolean())).thenReturn(failingProvider);
    when(failingProvider.getTransportChannel()).thenThrow(new IOException("channel boom"));

    TelemetryTransportConfig config =
        TelemetryTransportConfig.builder().setTransportChannelProvider(failingProvider).build();

    BigQueryJdbcRuntimeException ex =
        assertThrows(
            BigQueryJdbcRuntimeException.class,
            () ->
                GcpLogWriter.create(
                    null,
                    "test-project",
                    GoogleCredentials.newBuilder()
                        .setAccessToken(new AccessToken("tok", null))
                        .build(),
                    null,
                    config,
                    GcpLogWriterTest::testResource,
                    500L));
    assertThat(ex.getMessage()).contains("Failed to initialize Logging client");
    assertThat(ex.getCause()).isInstanceOf(IOException.class);
    assertThat(ex.getCause().getMessage()).contains("channel boom");
  }

  @Test
  public void testCreate_preservesPreScopedServiceAccountCredentials() throws Exception {
    String saJson =
        BigQueryJdbcBaseTest.buildServiceAccountJson(
                "sa@scoped-project.iam.gserviceaccount.com", "scoped-project", null)
            .toString();
    ServiceAccountCredentials preScoped =
        (ServiceAccountCredentials)
            ((ServiceAccountCredentials)
                    BigQueryJdbcOpenTelemetry.resolveCredentialsFromString(saJson, null, null))
                .createScoped(
                    Collections.singletonList("https://www.googleapis.com/auth/bigquery"));

    try (GcpLogWriter writer =
        GcpLogWriter.create(
            null,
            "scoped-project",
            preScoped,
            null,
            TelemetryTransportConfig.builder().build(),
            GcpLogWriterTest::testResource,
            500L)) {
      ServiceAccountCredentials actual =
          (ServiceAccountCredentials)
              writer.getLoggingClient().getSettings().getCredentialsProvider().getCredentials();
      assertThat(actual.getScopes()).containsExactly("https://www.googleapis.com/auth/bigquery");
      assertThat(writer.getResource().getLabelsMap()).containsEntry("project_id", "scoped-project");
    }
  }
}

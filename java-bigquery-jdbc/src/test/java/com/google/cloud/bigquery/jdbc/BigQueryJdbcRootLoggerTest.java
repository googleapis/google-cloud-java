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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.withSettings;

import com.google.api.MonitoredResource;
import com.google.api.core.ApiFutures;
import com.google.api.gax.rpc.UnaryCallable;
import com.google.cloud.bigquery.jdbc.utils.TestUtilities;
import com.google.cloud.bigquery.jdbc.utils.URIBuilder;
import com.google.cloud.logging.v2.LoggingClient;
import com.google.logging.type.LogSeverity;
import com.google.logging.v2.WriteLogEntriesRequest;
import com.google.logging.v2.WriteLogEntriesResponse;
import io.opentelemetry.api.OpenTelemetry;
import io.opentelemetry.api.trace.Span;
import io.opentelemetry.api.trace.SpanContext;
import io.opentelemetry.api.trace.TraceFlags;
import io.opentelemetry.api.trace.TraceState;
import io.opentelemetry.context.Scope;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Properties;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import java.util.logging.Formatter;
import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.LogRecord;
import java.util.logging.Logger;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

public class BigQueryJdbcRootLoggerTest {

  @AfterEach
  public void tearDown() {
    BigQueryJdbcMdc.clear();
    BigQueryJdbcRootLogger.resetForTest();
    BigQueryJdbcOpenTelemetry.shutdownAllSdks();
  }

  @Test
  public void testGetFormatterFormat() {
    Formatter formatter = BigQueryJdbcRootLogger.getFormatter();
    assertNotNull(formatter);

    LogRecord record = new LogRecord(Level.INFO, "Test message");
    record.setMillis(1713715200000L);
    record.setLoggerName("TestLogger");
    record.setSourceMethodName("testMethod");

    String formatted = formatter.format(record);

    assertTrue(formatted.contains("INFO"));
    assertTrue(formatted.contains("Test message"));
    assertTrue(formatted.contains("TestLogger"));
    assertTrue(formatted.contains("testMethod"));
    assertTrue(formatted.contains("---"));
  }

  @Test
  public void testThreadNameTruncation() {
    Formatter formatter = BigQueryJdbcRootLogger.getFormatter();
    LogRecord record = new LogRecord(Level.INFO, "Test message");

    String formatted = formatter.format(record);
    int startIndex = formatted.indexOf("--- [") + 5;
    int endIndex = formatted.indexOf("]", startIndex);
    String threadPart = formatted.substring(startIndex, endIndex).trim();

    assertTrue(threadPart.length() <= 15);
  }

  @Test
  public void testGetThreadName() {
    Thread current = Thread.currentThread();
    String name = BigQueryJdbcRootLogger.getThreadName(current.getId());
    assertEquals(current.getName(), name);
  }

  @Test
  public void testGetThreadNameNotFound() {
    String name = BigQueryJdbcRootLogger.getThreadName(-1);
    assertEquals("", name);
  }

  @Test
  public void testFormatterWithOpenTelemetrySpan() {
    SpanContext spanContext =
        SpanContext.create(
            "00000000000000000000000000000001",
            "0000000000000002",
            TraceFlags.getDefault(),
            TraceState.getDefault());
    Span span = Span.wrap(spanContext);
    try (Scope scope = span.makeCurrent()) {
      Formatter formatter = BigQueryJdbcRootLogger.getFormatter();
      LogRecord record = new LogRecord(Level.INFO, "Test message with span");
      String formatted = formatter.format(record);
      assertTrue(
          formatted.contains(
              "[trace_id=00000000000000000000000000000001 span_id=0000000000000002] "));
    }
  }

  @Test
  public void testConcurrentConnectionsIsolateLogLevelsAndDirectories(@TempDir Path tempDir)
      throws Exception {
    Path dirShared = tempDir.resolve("shared");
    Path dirOther = tempDir.resolve("other");
    Path dirOff = tempDir.resolve("off");
    String connFinest = "aaaa1111-0000-0000-0000-000000000001";
    String connSevere = "bbbb2222-0000-0000-0000-000000000002";
    String connInfoOther = "cccc3333-0000-0000-0000-000000000003";
    String connOff = "dddd4444-0000-0000-0000-000000000004";

    BigQueryJdbcRootLogger.registerConnection(connSevere, "1", dirShared.toString());
    BigQueryJdbcRootLogger.registerConnection(connFinest, "7", dirShared.toString());
    BigQueryJdbcRootLogger.registerConnection(connInfoOther, "3", dirOther.toString());
    BigQueryJdbcRootLogger.registerConnection(connOff, "0", dirOff.toString());

    assertEquals(Level.FINEST, BigQueryJdbcRootLogger.getEffectiveRootLevelForTest());
    assertEquals(2, countManagedFileHandlers());

    BigQueryJdbcCustomLogger customLogger =
        new BigQueryJdbcCustomLogger("com.google.cloud.bigquery.jdbc.IsolationTest");
    BigQueryJdbcResultSetLogger rsFinest =
        BigQueryJdbcResultSetLogger.getLogger(BigQueryBaseResultSet.class, connFinest);
    BigQueryJdbcResultSetLogger rsSevere =
        BigQueryJdbcResultSetLogger.getLogger(BigQueryBaseResultSet.class, connSevere);

    ExecutorService pool = BigQueryJdbcMdc.newFixedThreadPool("IsolationPool", 2);
    try {
      try (BigQueryJdbcMdc.MdcCloseable ignored = BigQueryJdbcMdc.registerInstance(connFinest)) {
        customLogger.finest("A-finest-msg");
        pool.submit(() -> customLogger.finer("A-async-finer-msg")).get(5, TimeUnit.SECONDS);
      }
      try (BigQueryJdbcMdc.MdcCloseable ignored = BigQueryJdbcMdc.registerInstance(connSevere)) {
        customLogger.info("B-info-should-drop");
        customLogger.severe("B-severe-msg");
        rsFinest.finestTrace("next", "A-rs-interleaved-finest");
        rsSevere.fineTrace("next", "B-rs-fine-should-drop");
      }
      try (BigQueryJdbcMdc.MdcCloseable ignored = BigQueryJdbcMdc.registerInstance(connInfoOther)) {
        customLogger.fine("C-fine-should-drop");
        customLogger.info("C-info-msg");
      }
      try (BigQueryJdbcMdc.MdcCloseable ignored = BigQueryJdbcMdc.registerInstance(connOff)) {
        customLogger.severe("D-off-should-drop");
      }
    } finally {
      pool.shutdownNow();
    }

    assertFalse(Files.exists(dirOff));
    String logA = readConnectionLog(dirShared, "aaaa");
    assertTrue(logA.contains("A-finest-msg") && logA.contains("A-async-finer-msg"));
    assertTrue(logA.contains("A-rs-interleaved-finest"));
    assertFalse(logA.contains("B-severe-msg") || logA.contains("C-info-msg"));

    String logB = readConnectionLog(dirShared, "bbbb");
    assertTrue(logB.contains("B-severe-msg"));
    assertFalse(logB.contains("B-info-should-drop") || logB.contains("B-rs-fine-should-drop"));
    assertFalse(logB.contains("A-finest-msg"));

    String logC = readConnectionLog(dirOther, "cccc");
    assertTrue(logC.contains("C-info-msg"));
    assertFalse(logC.contains("C-fine-should-drop") || logC.contains("A-finest-msg"));

    BigQueryJdbcRootLogger.closeConnectionHandler(connSevere);
    assertEquals(2, countManagedFileHandlers());
    try (BigQueryJdbcMdc.MdcCloseable ignored = BigQueryJdbcMdc.registerInstance(connFinest)) {
      customLogger.finest("A-after-B-closed");
    }
    assertTrue(readConnectionLog(dirShared, "aaaa").contains("A-after-B-closed"));

    BigQueryJdbcRootLogger.closeConnectionHandler(connFinest);
    assertEquals(Level.INFO, BigQueryJdbcRootLogger.getEffectiveRootLevelForTest());
    BigQueryJdbcRootLogger.closeConnectionHandler(connInfoOther);
    BigQueryJdbcRootLogger.closeConnectionHandler(connOff);
    assertEquals(Level.OFF, BigQueryJdbcRootLogger.getEffectiveRootLevelForTest());
    assertEquals(0, countManagedFileHandlers());
  }

  @Test
  public void testSecondConnectionWithLogLevelOffDoesNotSilenceActiveConnection(
      @TempDir Path tempDir) throws Exception {
    String verboseUrl =
        new URIBuilder(TestUtilities.getBaseConnectionUrl())
            .append("OAuthType", 2)
            .append("OAuthAccessToken", "RedactedToken")
            .append("ProjectId", "test-project")
            .append("LogLevel", "7")
            .append("LogPath", tempDir.toString())
            .toString();
    String silentUrl =
        new URIBuilder(TestUtilities.getBaseConnectionUrl())
            .append("OAuthType", 2)
            .append("OAuthAccessToken", "RedactedToken")
            .append("ProjectId", "test-project")
            .append("LogLevel", "0")
            .toString();

    BigQueryDriver driver = new BigQueryDriver();
    try (Connection conn1 = driver.connect(verboseUrl, new Properties())) {
      try (Connection conn2 = driver.connect(silentUrl, new Properties())) {
        assertFalse(conn2.isClosed());
      }
      conn1.getAutoCommit();
      String shortId = conn1.unwrap(BigQueryConnection.class).getConnectionId().substring(0, 4);
      String log1 = readConnectionLog(tempDir, shortId);
      assertTrue(log1.contains("Driver info :") && log1.contains("getAutoCommit"));
    }
    assertEquals(0, countManagedFileHandlers());
  }

  @Test
  public void testPreConnectScopeRoutesToTargetDirectoryAndCleansUpOnFailure(@TempDir Path tempDir)
      throws Exception {
    Path activeDir = tempDir.resolve("active");
    Path failingDir = tempDir.resolve("failing");
    BigQueryJdbcRootLogger.registerConnection(
        "eeee5555-0000-0000-0000-000000000005", "7", activeDir.toString());

    BigQueryJdbcCustomLogger logger =
        new BigQueryJdbcCustomLogger("com.google.cloud.bigquery.jdbc.PreConnectTest");
    try (BigQueryJdbcMdc.MdcCloseable pre =
        BigQueryJdbcRootLogger.openPreConnectScope(Level.INFO, failingDir.toString())) {
      logger.fine("preconnect-fine-should-drop");
      logger.warning("preconnect-url-warning");
    }

    assertEquals(1, countManagedFileHandlers());
    String globalFailingLog =
        new String(
            Files.readAllBytes(failingDir.resolve("BQ-JDBC-GLOBAL.log")), StandardCharsets.UTF_8);
    assertTrue(globalFailingLog.contains("preconnect-url-warning"));
    assertFalse(globalFailingLog.contains("preconnect-fine-should-drop"));
    assertFalse(Files.exists(activeDir.resolve("BQ-JDBC-GLOBAL.log")));
  }

  @Test
  @SuppressWarnings("unchecked")
  public void testCleanerReapsAbandonedConnectionTelemetryOutsideHandlerLock() throws Exception {
    String connId = "ffff6666-0000-0000-0000-000000000006";
    TelemetryTransportConfig logOnlyConfig =
        TelemetryTransportConfig.builder().setProjectId("cleaner-proj").build();
    OpenTelemetry sdk =
        BigQueryJdbcOpenTelemetry.getOpenTelemetry(false, false, true, null, logOnlyConfig);
    assertEquals(1, BigQueryJdbcOpenTelemetry.getSdkCacheSizeForTest());

    CountDownLatch closedLatch = new CountDownLatch(1);
    AtomicBoolean lockHeldDuringClose = new AtomicBoolean(true);
    UnaryCallable<WriteLogEntriesRequest, WriteLogEntriesResponse> callable =
        mock(UnaryCallable.class, withSettings().withoutAnnotations());
    LoggingClient client = mock(LoggingClient.class, withSettings().withoutAnnotations());
    when(client.writeLogEntriesCallable()).thenReturn(callable);
    doAnswer(
            invocation -> {
              lockHeldDuringClose.set(
                  BigQueryJdbcRootLogger.isHandlerLockHeldByCurrentThreadForTest());
              closedLatch.countDown();
              return null;
            })
        .when(client)
        .close();

    MonitoredResource resource =
        MonitoredResource.newBuilder()
            .setType("global")
            .putLabels("project_id", "cleaner-proj")
            .build();
    GcpLogWriter writer = new GcpLogWriter(client, "cleaner-proj", resource, 5_000L);

    BigQueryConnection mockConn =
        mock(BigQueryConnection.class, withSettings().withoutAnnotations());
    BigQueryJdbcRootLogger.registerConnection(connId, "4", null);
    BigQueryJdbcOpenTelemetry.registerConnection(connId, sdk, writer, true);
    BigQueryJdbcRootLogger.trackConnectionLifecycle(mockConn, connId);

    assertTrue(BigQueryJdbcRootLogger.enqueueCleanableForTest(connId));
    assertTrue(
        closedLatch.await(5, TimeUnit.SECONDS),
        "GC cleaner must close abandoned connection's GcpLogWriter");
    assertFalse(
        lockHeldDuringClose.get(),
        "GcpLogWriter.close() must not run while holding BigQueryJdbcRootLogger.HANDLER_LOCK");

    long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(5);
    while (BigQueryJdbcOpenTelemetry.getSdkCacheSizeForTest() > 0 && System.nanoTime() < deadline) {
      Thread.sleep(10L);
    }
    assertFalse(BigQueryJdbcRootLogger.isConnectionActive(connId));
    assertNull(BigQueryJdbcOpenTelemetry.getConnectionConfig(connId));
    assertEquals(0, BigQueryJdbcOpenTelemetry.getSdkCacheSizeForTest());
    verify(client, times(1)).close();
  }

  @Test
  @SuppressWarnings("unchecked")
  public void testReapedConnectionWarningsDoNotBleedIntoActiveConnectionMdc(@TempDir Path tempDir)
      throws Exception {
    String abandonedConnId = "1111aaaa-0000-0000-0000-000000000001";
    String activeConnId = "2222bbbb-0000-0000-0000-000000000002";

    UnaryCallable<WriteLogEntriesRequest, WriteLogEntriesResponse> failingCallable =
        mock(UnaryCallable.class, withSettings().withoutAnnotations());
    when(failingCallable.futureCall(any()))
        .thenReturn(ApiFutures.immediateFailedFuture(new RuntimeException("write failed")));
    LoggingClient client = mock(LoggingClient.class, withSettings().withoutAnnotations());
    when(client.writeLogEntriesCallable()).thenReturn(failingCallable);
    AtomicReference<Thread> closeThread = new AtomicReference<>();
    doAnswer(
            invocation -> {
              closeThread.set(Thread.currentThread());
              return null;
            })
        .when(client)
        .close();

    MonitoredResource resource =
        MonitoredResource.newBuilder()
            .setType("global")
            .putLabels("project_id", "bleed-proj")
            .build();
    GcpLogWriter writer = new GcpLogWriter(client, "bleed-proj", resource, 5_000L);
    // Record two failed writes so close() emits the dropped-writes summary WARNING.
    writer.write(
        "log-a", LogSeverity.INFO, Instant.now(), "fail-1", null, null, false, abandonedConnId);
    writer.write(
        "log-a", LogSeverity.INFO, Instant.now(), "fail-2", null, null, false, abandonedConnId);

    BigQueryJdbcOpenTelemetry.registerConnection(
        abandonedConnId, OpenTelemetry.noop(), writer, true);
    BigQueryJdbcRootLogger.registerConnection(activeConnId, "2", tempDir.toString());

    List<String> droppedSummaryMdcIds = new CopyOnWriteArrayList<>();
    Handler captureHandler =
        new Handler() {
          @Override
          public void publish(LogRecord record) {
            if (record.getMessage() != null
                && record.getMessage().contains("Cloud Logging export dropped 2 log write(s)")) {
              droppedSummaryMdcIds.add(String.valueOf(BigQueryJdbcMdc.getConnectionId()));
            }
          }

          @Override
          public void flush() {}

          @Override
          public void close() {}
        };
    BigQueryJdbcRootLogger.getRootLogger().addHandler(captureHandler);
    try {
      BigQueryJdbcCustomLogger activeLogger =
          new BigQueryJdbcCustomLogger("com.google.cloud.bigquery.jdbc.MdcBleedTest");
      try (BigQueryJdbcMdc.MdcCloseable ignored = BigQueryJdbcMdc.registerInstance(activeConnId)) {
        activeLogger.warning("active-conn-marker");
        BigQueryJdbcRootLogger.cleanupReapedTelemetry(
            Collections.singletonList(abandonedConnId), 0L);
        assertEquals(activeConnId, BigQueryJdbcMdc.getConnectionId());
      }
    } finally {
      BigQueryJdbcRootLogger.getRootLogger().removeHandler(captureHandler);
    }

    assertSame(
        Thread.currentThread(),
        closeThread.get(),
        "cleanupReapedTelemetry must have executed synchronously on the calling app thread");
    assertEquals(
        Collections.singletonList("null"),
        droppedSummaryMdcIds,
        "Dropped-writes summary warning must be emitted with cleared MDC");
    String activeLog = readConnectionLog(tempDir, "2222");
    assertTrue(activeLog.contains("active-conn-marker"));
    assertFalse(
        activeLog.contains("Cloud Logging export dropped"),
        "Abandoned connection's close warning must not bleed into another connection's log file");
  }

  @Test
  public void testExternalHandlerDoesNotActivateFileLoggingWhenLogLevelOmitted(
      @TempDir Path tempDir) throws Exception {
    Path omittedDir = tempDir.resolve("omitted_level_dir");
    Logger rootLogger = BigQueryJdbcRootLogger.getRootLogger();
    List<LogRecord> externalRecords = new ArrayList<>();
    Handler externalHandler =
        new Handler() {
          @Override
          public void publish(LogRecord record) {
            externalRecords.add(record);
          }

          @Override
          public void flush() {}

          @Override
          public void close() {}
        };
    rootLogger.addHandler(externalHandler);
    rootLogger.setLevel(Level.INFO);
    try {
      String url =
          BigQueryJdbcBaseTest.getUriOAuthToken()
              .append("ProjectId", "test-project")
              .append("LogPath", omittedDir.toString())
              .toString();
      BigQueryDriver driver = new BigQueryDriver();
      try (Connection conn = driver.connect(url, new Properties())) {
        assertFalse(conn.isClosed());
        assertEquals(0, countManagedFileHandlers());
        assertFalse(Files.exists(omittedDir));
        assertTrue(
            externalRecords.stream()
                .anyMatch(r -> r.getMessage() != null && r.getMessage().contains("Driver info :")));

        // Lowering the external level must not stay pinned by an omitted-LogLevel connection.
        rootLogger.setLevel(Level.OFF);
        int recordsBeforeSecond = externalRecords.size();
        try (Connection second = driver.connect(url, new Properties())) {
          assertFalse(second.isClosed());
          assertEquals(Level.OFF, BigQueryJdbcRootLogger.getEffectiveRootLevelForTest());
        }
        assertEquals(recordsBeforeSecond, externalRecords.size());
      }
      assertEquals(0, countManagedFileHandlers());
      assertFalse(Files.exists(omittedDir));
    } finally {
      rootLogger.removeHandler(externalHandler);
    }
  }

  @Test
  public void testSaveAndRestoreParentLevelAndExternalBoundaries(@TempDir Path tempDir)
      throws Exception {
    BigQueryDriver driver = new BigQueryDriver();
    Logger parent = driver.getParentLogger();
    String verboseUrl =
        BigQueryJdbcBaseTest.getUriOAuthToken()
            .append("ProjectId", "test-project")
            .append("LogLevel", "7")
            .append("LogPath", tempDir.toString())
            .toString();

    String connId;
    try (Connection conn = driver.connect(verboseUrl, new Properties())) {
      connId = conn.unwrap(BigQueryConnection.class).getConnectionId();
      assertNull(parent.getLevel());
      assertEquals(Level.FINEST, BigQueryJdbcRootLogger.getEffectiveRootLevelForTest());
      assertTrue(Logger.getLogger("com.google.cloud.bigquery.ChildCheck").isLoggable(Level.FINEST));

      // Save-and-restore must not latch FINEST; external OFF must not silence active LogLevel=7.
      Level saved = parent.getLevel();
      parent.setLevel(saved);
      parent.setLevel(Level.OFF);
      assertEquals(Level.FINEST, BigQueryJdbcRootLogger.getEffectiveRootLevelForTest());
      BigQueryJdbcCustomLogger activeLogger =
          new BigQueryJdbcCustomLogger("com.google.cloud.bigquery.jdbc.ActiveFileLogTest");
      try (BigQueryJdbcMdc.MdcCloseable ignored = BigQueryJdbcMdc.registerInstance(connId)) {
        activeLogger.finest("active-finest-survives-external-off");
      }
      parent.setLevel(saved);
    }
    assertEquals(Level.OFF, BigQueryJdbcRootLogger.getEffectiveRootLevelForTest());
    assertTrue(
        readConnectionLog(tempDir, connId.substring(0, 4))
            .contains("active-finest-survives-external-off"));

    // Verify omitted-LogLevel inheritance, explicit LogLevel=0 override, disarm, and parent level.
    String omittedId = "ffff6666-0000-0000-0000-000000000006";
    String explicitOffId = "ffff7777-0000-0000-0000-000000000007";
    BigQueryJdbcRootLogger.registerConnection(omittedId, null, null);
    BigQueryJdbcRootLogger.registerConnection(explicitOffId, "0", null);
    ConnectionLogContext omittedCtx = BigQueryJdbcRootLogger.getConnectionContext(omittedId);
    ConnectionLogContext offCtx = BigQueryJdbcRootLogger.getConnectionContext(explicitOffId);

    assertFalse(BigQueryJdbcRootLogger.isExternalLevelLoggable(null));
    assertFalse(BigQueryJdbcRootLogger.isExternalLevelLoggable(Level.OFF));
    parent.setLevel(Level.INFO);
    assertFalse(omittedCtx.isLoggable(Level.FINE));
    assertTrue(omittedCtx.isLoggable(Level.INFO));
    parent.setLevel(Level.ALL);
    assertTrue(omittedCtx.isLoggable(Level.ALL));
    assertFalse(offCtx.isLoggable(Level.SEVERE));
    BigQueryJdbcRootLogger.closeConnectionHandler(omittedId);
    assertFalse(omittedCtx.isLoggable(Level.SEVERE));

    Logger jvmRoot = Logger.getLogger("");
    Level originalJvmRoot = jvmRoot.getLevel();
    jvmRoot.setLevel(Level.INFO);
    try {
      parent.setLevel(null);
      assertFalse(BigQueryJdbcRootLogger.isExternalLevelLoggable(Level.SEVERE));
      parent.setUseParentHandlers(true);
      assertTrue(BigQueryJdbcRootLogger.isExternalLevelLoggable(Level.SEVERE));
      assertNull(BigQueryJdbcRootLogger.getEffectiveRootLevelForTest());
      parent.setUseParentHandlers(false);
      assertEquals(Level.OFF, BigQueryJdbcRootLogger.getEffectiveRootLevelForTest());
    } finally {
      jvmRoot.setLevel(originalJvmRoot);
    }
  }

  @Test
  public void testPlainLoggerFallbackTracksExternalChanges() {
    Logger syntheticParent = Logger.getAnonymousLogger();
    syntheticParent.setLevel(Level.INFO);
    Logger plain = Logger.getAnonymousLogger();
    plain.setParent(syntheticParent);
    plain.setUseParentHandlers(false);
    plain.setLevel(Level.FINE);
    BigQueryJdbcRootLogger.PlainLoggerLevelState state =
        new BigQueryJdbcRootLogger.PlainLoggerLevelState(plain);

    state.applyManagedLevelLocked(false, Level.FINEST);
    assertTrue(state.isExternalLevelLoggable(Level.FINE));
    assertFalse(state.isExternalLevelLoggable(Level.FINEST));

    // Equal-level fallback limit: setting external level equal to managed FINEST restores FINE.
    plain.setLevel(Level.FINEST);
    state.captureExternalLevelLocked();
    state.applyManagedLevelLocked(false, Level.OFF);
    assertEquals(Level.FINE, plain.getLevel());

    // Distinct external level is visible immediately via the seqlock read and survives close.
    plain.setLevel(Level.INFO);
    assertFalse(state.isExternalLevelLoggable(Level.FINE));
    assertTrue(state.isExternalLevelLoggable(Level.INFO));
    state.captureExternalLevelLocked();
    state.applyManagedLevelLocked(false, Level.OFF);
    assertEquals(Level.INFO, plain.getLevel());

    state.resetLocked(Level.OFF);
    plain.setLevel(null);
    plain.setUseParentHandlers(true);
    assertTrue(state.isExternalLevelLoggable(Level.SEVERE));
  }

  private static int countManagedFileHandlers() {
    int count = 0;
    for (Handler h : BigQueryJdbcRootLogger.getRootLogger().getHandlers()) {
      if (h instanceof PerConnectionFileHandler) {
        count++;
      }
    }
    return count;
  }

  private static String readConnectionLog(Path dir, String shortPrefix) throws IOException {
    try (Stream<Path> stream = Files.list(dir)) {
      List<Path> matches =
          stream
              .filter(p -> p.getFileName().toString().endsWith("-" + shortPrefix + ".log"))
              .collect(Collectors.toList());
      assertEquals(1, matches.size());
      return new String(Files.readAllBytes(matches.get(0)), StandardCharsets.UTF_8);
    }
  }
}

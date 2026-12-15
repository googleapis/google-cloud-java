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

package com.google.cloud.bigquery.jdbc;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.withSettings;

import com.google.api.MonitoredResource;
import com.google.api.core.SettableApiFuture;
import com.google.api.gax.rpc.UnaryCallable;
import com.google.cloud.bigquery.jdbc.utils.TestUtilities;
import com.google.cloud.bigquery.jdbc.utils.URIBuilder;
import com.google.cloud.logging.v2.LoggingClient;
import com.google.logging.type.LogSeverity;
import com.google.logging.v2.WriteLogEntriesRequest;
import com.google.logging.v2.WriteLogEntriesResponse;
import io.opentelemetry.api.baggage.Baggage;
import io.opentelemetry.api.common.AttributeKey;
import io.opentelemetry.api.logs.Severity;
import io.opentelemetry.api.trace.Span;
import io.opentelemetry.api.trace.SpanContext;
import io.opentelemetry.api.trace.TraceFlags;
import io.opentelemetry.api.trace.TraceState;
import io.opentelemetry.context.Scope;
import io.opentelemetry.sdk.logs.data.LogRecordData;
import io.opentelemetry.sdk.testing.junit5.OpenTelemetryExtension;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.logging.ErrorManager;
import java.util.logging.Level;
import java.util.logging.LogRecord;
import java.util.logging.Logger;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.junit.jupiter.api.io.TempDir;

public class OpenTelemetryJulHandlerTest {

  @RegisterExtension
  static final OpenTelemetryExtension otelTesting = OpenTelemetryExtension.create();

  private static final Logger logger = Logger.getLogger("com.google.cloud.bigquery");
  private static final MonitoredResource TEST_RESOURCE =
      MonitoredResource.newBuilder().setType("global").putLabels("project_id", "p").build();
  private Level originalLevel;

  @BeforeEach
  public void setUp() {
    originalLevel = logger.getLevel();
    logger.setLevel(Level.ALL);
    BigQueryJdbcOpenTelemetry.ensureGlobalHandlerAttached();
  }

  @AfterEach
  public void tearDown() {
    BigQueryJdbcOpenTelemetry.unregisterConnection("test-uuid");
    BigQueryJdbcOpenTelemetry.unregisterConnection("wrong-uuid");
    BigQueryJdbcOpenTelemetry.unregisterConnection("gcp-uuid");
    BigQueryJdbcOpenTelemetry.unregisterConnection("severe-only-uuid");
    BigQueryJdbcOpenTelemetry.unregisterConnection("flush-w1");
    BigQueryJdbcOpenTelemetry.unregisterConnection("flush-w2");
    BigQueryJdbcOpenTelemetry.unregisterConnection("flush-no-writer");
    BigQueryJdbcOpenTelemetry.unregisterConnection("flush-fail-w1");
    BigQueryJdbcMdc.clear();
    BigQueryJdbcRootLogger.resetForTest();
    logger.setLevel(originalLevel);
  }

  private static void verifyWrite(
      GcpLogWriter logWriter,
      String logId,
      LogSeverity severity,
      String message,
      String traceId,
      String spanId,
      boolean traceSampled) {
    verify(logWriter)
        .write(
            eq(logId),
            eq(severity),
            any(Instant.class),
            eq(message),
            traceId == null ? isNull() : eq(traceId),
            spanId == null ? isNull() : eq(spanId),
            eq(traceSampled),
            eq("gcp-uuid"));
  }

  @SuppressWarnings("unchecked")
  private static GcpLogWriter newWriterWithFuture(
      SettableApiFuture<WriteLogEntriesResponse> future) {
    LoggingClient client = mock(LoggingClient.class, withSettings().withoutAnnotations());
    UnaryCallable<WriteLogEntriesRequest, WriteLogEntriesResponse> callable =
        mock(UnaryCallable.class, withSettings().withoutAnnotations());
    when(client.writeLogEntriesCallable()).thenReturn(callable);
    when(callable.futureCall(any())).thenReturn(future);
    return new GcpLogWriter(client, "p", TEST_RESOURCE, 5_000L);
  }

  @Test
  public void testPublishToOTel() {
    BigQueryJdbcOpenTelemetry.registerConnection(
        "test-uuid", otelTesting.getOpenTelemetry(), null, false);

    Baggage baggage =
        Baggage.builder()
            .put(BigQueryJdbcOpenTelemetry.CONNECTION_ID_BAGGAGE_KEY, "test-uuid")
            .build();
    try (Scope scope = baggage.makeCurrent();
        BigQueryJdbcMdc.MdcCloseable mdcScope = BigQueryJdbcMdc.registerInstance("test-uuid")) {
      logger.info("Test message");
    }

    List<LogRecordData> logs = otelTesting.getLogRecords();
    assertEquals(1, logs.size());
    LogRecordData log = logs.get(0);
    assertEquals("Test message", log.getBody().asString());
    assertEquals(Severity.INFO, log.getSeverity());
    assertEquals(
        "test-uuid",
        log.getAttributes()
            .get(AttributeKey.stringKey(BigQueryJdbcOpenTelemetry.CONNECTION_ID_BAGGAGE_KEY)));
  }

  @Test
  public void testPublishWithFiltering() {
    BigQueryJdbcOpenTelemetry.registerConnection(
        "test-uuid", otelTesting.getOpenTelemetry(), null, false);

    Baggage baggage =
        Baggage.builder()
            .put(BigQueryJdbcOpenTelemetry.CONNECTION_ID_BAGGAGE_KEY, "wrong-uuid")
            .build();
    try (Scope scope = baggage.makeCurrent()) {
      logger.info("Test message");
    }

    List<LogRecordData> logs = otelTesting.getLogRecords();
    assertTrue(logs.isEmpty());
  }

  @Test
  public void testPublishToGcp_severityTraceAndSampledPropagation() {
    GcpLogWriter logWriter = mock(GcpLogWriter.class);
    BigQueryJdbcOpenTelemetry.registerConnection(
        "gcp-uuid", otelTesting.getOpenTelemetry(), logWriter, true);

    Baggage baggage =
        Baggage.builder()
            .put(BigQueryJdbcOpenTelemetry.CONNECTION_ID_BAGGAGE_KEY, "gcp-uuid")
            .build();
    try (Scope scope = baggage.makeCurrent();
        BigQueryJdbcMdc.MdcCloseable mdcScope = BigQueryJdbcMdc.registerInstance("gcp-uuid")) {
      logger.severe("Severe msg");
      logger.warning("Warning msg");
      logger.info("Test message");
      logger.config("Config msg");
      logger.fine("Fine msg");
      logger.finest("Finest msg");
      logger.log(new LogRecord(Level.INFO, null));

      SpanContext sampledSpan =
          SpanContext.create(
              "0123456789abcdef0123456789abcdef",
              "0123456789abcdef",
              TraceFlags.getSampled(),
              TraceState.getDefault());
      try (Scope spanScope = Span.wrap(sampledSpan).makeCurrent()) {
        logger.info("Sampled trace msg");
      }

      SpanContext unsampledSpan =
          SpanContext.create(
              "fedcba9876543210fedcba9876543210",
              "fedcba9876543210",
              TraceFlags.getDefault(),
              TraceState.getDefault());
      try (Scope spanScope = Span.wrap(unsampledSpan).makeCurrent()) {
        logger.info("Unsampled trace msg");
      }
    }

    verifyWrite(
        logWriter, "com.google.cloud.bigquery", LogSeverity.ERROR, "Severe msg", null, null, false);
    verifyWrite(
        logWriter,
        "com.google.cloud.bigquery",
        LogSeverity.WARNING,
        "Warning msg",
        null,
        null,
        false);
    verifyWrite(
        logWriter,
        "com.google.cloud.bigquery",
        LogSeverity.INFO,
        "Test message",
        null,
        null,
        false);
    verifyWrite(
        logWriter, "com.google.cloud.bigquery", LogSeverity.INFO, "Config msg", null, null, false);
    verifyWrite(
        logWriter, "com.google.cloud.bigquery", LogSeverity.DEBUG, "Fine msg", null, null, false);
    verifyWrite(
        logWriter, "com.google.cloud.bigquery", LogSeverity.DEBUG, "Finest msg", null, null, false);
    verifyWrite(
        logWriter,
        BigQueryJdbcOpenTelemetry.INSTRUMENTATION_SCOPE_NAME,
        LogSeverity.INFO,
        "",
        null,
        null,
        false);
    verifyWrite(
        logWriter,
        "com.google.cloud.bigquery",
        LogSeverity.INFO,
        "Sampled trace msg",
        "0123456789abcdef0123456789abcdef",
        "0123456789abcdef",
        true);
    verifyWrite(
        logWriter,
        "com.google.cloud.bigquery",
        LogSeverity.INFO,
        "Unsampled trace msg",
        "fedcba9876543210fedcba9876543210",
        "fedcba9876543210",
        false);
  }

  @Test
  public void testFlushAll_usesSingleSharedDeadlineAcrossMultipleWriters() {
    List<GcpLogWriter> writers = new ArrayList<>();
    for (int i = 0; i < 12; i++) {
      GcpLogWriter writer = newWriterWithFuture(SettableApiFuture.create());
      writer.write(
          "log-" + i, LogSeverity.INFO, Instant.now(), "m" + i, null, null, false, "c" + i);
      writers.add(writer);
    }

    long startNanos = System.nanoTime();
    GcpLogWriter.flushAll(writers, 100L);
    long elapsedMillis = (System.nanoTime() - startNanos) / 1_000_000L;

    // 12 sequential 100ms waits would take >= 1200ms; one shared 100ms deadline finishes well under
    // 700ms.
    assertTrue(
        elapsedMillis < 700L,
        "flushAll should wait against one shared deadline, took " + elapsedMillis + "ms");
  }

  @Test
  public void testHandlerFlush_awaitsRegisteredWritersAndIgnoresConfigsWithoutWriters()
      throws Exception {
    OpenTelemetryJulHandler handler = new OpenTelemetryJulHandler();
    // Empty registered configs early return.
    handler.flush();

    SettableApiFuture<WriteLogEntriesResponse> future1 = SettableApiFuture.create();
    SettableApiFuture<WriteLogEntriesResponse> future2 = SettableApiFuture.create();
    GcpLogWriter writer1 = newWriterWithFuture(future1);
    GcpLogWriter writer2 = newWriterWithFuture(future2);
    writer1.write("log-1", LogSeverity.INFO, Instant.now(), "m1", null, null, false, "flush-w1");
    writer2.write("log-2", LogSeverity.INFO, Instant.now(), "m2", null, null, false, "flush-w2");

    BigQueryJdbcOpenTelemetry.registerConnection(
        "flush-w1", otelTesting.getOpenTelemetry(), writer1, true);
    BigQueryJdbcOpenTelemetry.registerConnection(
        "flush-w2", otelTesting.getOpenTelemetry(), writer2, true);
    BigQueryJdbcOpenTelemetry.registerConnection(
        "flush-no-writer", otelTesting.getOpenTelemetry(), null, false);

    CountDownLatch flushStarted = new CountDownLatch(1);
    CountDownLatch flushFinished = new CountDownLatch(1);
    Thread flusher =
        new Thread(
            () -> {
              flushStarted.countDown();
              handler.flush();
              flushFinished.countDown();
            });
    flusher.start();

    assertTrue(flushStarted.await(5, TimeUnit.SECONDS));
    future1.set(WriteLogEntriesResponse.getDefaultInstance());
    assertFalse(
        flushFinished.await(50, TimeUnit.MILLISECONDS),
        "handler.flush() must remain blocked while writer2 still has a pending write");
    future2.set(WriteLogEntriesResponse.getDefaultInstance());
    assertTrue(
        flushFinished.await(5, TimeUnit.SECONDS),
        "handler.flush() should return once all registered writers' pending writes complete");
    flusher.join(5_000L);

    // Flushing again with zero pending writes completes immediately.
    handler.flush();
  }

  @Test
  public void testPublishToGcp_sanitizesForwardSlashInLoggerName() {
    GcpLogWriter logWriter = mock(GcpLogWriter.class);
    BigQueryJdbcOpenTelemetry.registerConnection(
        "gcp-uuid", otelTesting.getOpenTelemetry(), logWriter, true);

    OpenTelemetryJulHandler handler = new OpenTelemetryJulHandler();
    LogRecord slashRecord = new LogRecord(Level.INFO, "Slash logger msg");
    slashRecord.setLoggerName("com.google.cloud.bigquery/sub/path");
    Baggage baggage =
        Baggage.builder()
            .put(BigQueryJdbcOpenTelemetry.CONNECTION_ID_BAGGAGE_KEY, "gcp-uuid")
            .build();
    try (Scope scope = baggage.makeCurrent()) {
      handler.publish(slashRecord);
    }

    verifyWrite(
        logWriter,
        "com.google.cloud.bigquery_sub_path",
        LogSeverity.INFO,
        "Slash logger msg",
        null,
        null,
        false);
  }

  @Test
  public void testHandlerFlush_reportsFlushFailureWhenFlushDoesNotComplete() {
    OpenTelemetryJulHandler handler = new OpenTelemetryJulHandler();
    AtomicInteger reportedCode = new AtomicInteger(-1);
    handler.setErrorManager(
        new ErrorManager() {
          @Override
          public void error(String msg, Exception ex, int code) {
            reportedCode.set(code);
          }
        });

    GcpLogWriter stalledWriter = newWriterWithFuture(SettableApiFuture.create());
    stalledWriter.write(
        "log-fail", LogSeverity.INFO, Instant.now(), "pending", null, null, false, "flush-fail-w1");
    BigQueryJdbcOpenTelemetry.registerConnection(
        "flush-fail-w1", otelTesting.getOpenTelemetry(), stalledWriter, true);

    Thread.currentThread().interrupt();
    try {
      handler.flush();
      assertTrue(Thread.currentThread().isInterrupted());
    } finally {
      assertTrue(Thread.interrupted());
    }
    assertEquals(ErrorManager.FLUSH_FAILURE, reportedCode.get());
  }

  @Test
  public void testResultSetLoggerRoutingAndMessageFormatting() {
    BigQueryJdbcOpenTelemetry.registerConnection(
        "test-uuid", otelTesting.getOpenTelemetry(), null, false);
    BigQueryJdbcMdc.clear();

    BigQueryJdbcResultSetLogger rsLogger =
        BigQueryJdbcResultSetLogger.getLogger(BigQueryBaseResultSet.class, "test-uuid");
    rsLogger.fineTrace("getObject", "Column 'user_id' has unparsed {json}");

    LogRecord parameterized = new LogRecord(Level.INFO, "Processing job {0}");
    parameterized.setParameters(new Object[] {"job-999"});
    rsLogger.log(parameterized);

    Baggage baggage =
        Baggage.builder()
            .put(BigQueryJdbcOpenTelemetry.CONNECTION_ID_BAGGAGE_KEY, "test-uuid")
            .build();
    try (Scope scope = baggage.makeCurrent()) {
      LogRecord retryStyle = new LogRecord(Level.INFO, "Retrying 'getQueryResults'");
      retryStyle.setParameters(new Object[] {"attempt=1"});
      logger.log(retryStyle);

      LogRecord directPositional = new LogRecord(Level.INFO, "Direct {0} ok");
      directPositional.setParameters(new Object[] {"param0"});
      logger.log(directPositional);

      LogRecord malformedPattern = new LogRecord(Level.INFO, "Broken {0");
      malformedPattern.setParameters(new Object[] {"param0"});
      logger.log(malformedPattern);

      LogRecord nullMessage = new LogRecord(Level.INFO, null);
      logger.log(nullMessage);
    }

    List<LogRecordData> logs = otelTesting.getLogRecords();
    assertEquals(6, logs.size());
    assertEquals("Column 'user_id' has unparsed {json}", logs.get(0).getBody().asString());
    assertEquals("Processing job job-999", logs.get(1).getBody().asString());
    assertEquals("Retrying 'getQueryResults'", logs.get(2).getBody().asString());
    assertEquals("Direct param0 ok", logs.get(3).getBody().asString());
    assertEquals("Broken {0", logs.get(4).getBody().asString());
    assertTrue(logs.get(5).getBody().asString().isEmpty());
  }

  @Test
  public void testPerConnectionLogLevelFilteringWhenSiblingConnectionIsVerbose() {
    BigQueryJdbcRootLogger.registerConnection("verbose-sibling", "6", null);
    BigQueryJdbcRootLogger.registerConnection("severe-only-uuid", "1", null);
    BigQueryJdbcOpenTelemetry.registerConnection(
        "severe-only-uuid", otelTesting.getOpenTelemetry(), null, false);

    Baggage baggage =
        Baggage.builder()
            .put(BigQueryJdbcOpenTelemetry.CONNECTION_ID_BAGGAGE_KEY, "severe-only-uuid")
            .build();
    try (Scope scope = baggage.makeCurrent();
        BigQueryJdbcMdc.MdcCloseable mdc = BigQueryJdbcMdc.registerInstance("severe-only-uuid")) {
      logger.info("info-should-be-filtered");
      logger.severe("severe-should-export");
    }

    List<LogRecordData> logs = otelTesting.getLogRecords();
    assertEquals(1, logs.size());
    assertEquals("severe-should-export", logs.get(0).getBody().asString());
  }

  private static URIBuilder baseConnectionUri() {
    return new URIBuilder(TestUtilities.getBaseConnectionUrl())
        .append("OAuthType", 2)
        .append("OAuthAccessToken", "RedactedToken")
        .append("ProjectId", "test-project");
  }

  @Test
  public void testRuntimeSetLevelEnablesOtelExportWithoutFileLogging(@TempDir Path tempDir)
      throws Exception {
    BigQueryJdbcRootLogger.resetForTest();
    Path unusedLogDir = tempDir.resolve("otel_no_file");
    String baseUrl = baseConnectionUri().append("LogPath", unusedLogDir.toString()).toString();
    Properties otelProps = new Properties();
    otelProps.put("customOpenTelemetry", otelTesting.getOpenTelemetry());

    BigQueryDriver driver = new BigQueryDriver();
    BigQueryJdbcCustomLogger customLogger =
        new BigQueryJdbcCustomLogger("com.google.cloud.bigquery.jdbc.RuntimeOtelTest");
    try (Connection conn = driver.connect(baseUrl, otelProps)) {
      String connId = conn.unwrap(BigQueryConnection.class).getConnectionId();
      assertEquals(Level.OFF, logger.getLevel());
      assertTrue(otelTesting.getLogRecords().isEmpty());
      assertFalse(Files.exists(unusedLogDir));

      BigQueryJdbcResultSetLogger rsLogger =
          BigQueryJdbcResultSetLogger.getLogger(BigQueryBaseResultSet.class, connId);
      Baggage baggage =
          Baggage.builder()
              .put(BigQueryJdbcOpenTelemetry.CONNECTION_ID_BAGGAGE_KEY, connId)
              .build();

      // Raising JUL level at runtime enables OTel export immediately without activating file logs.
      logger.setLevel(Level.FINE);
      try (Scope scope = baggage.makeCurrent();
          BigQueryJdbcMdc.MdcCloseable mdc = BigQueryJdbcMdc.registerInstance(connId)) {
        customLogger.finer("runtime-finer-should-drop");
        customLogger.fine("runtime-fine-should-export");
        rsLogger.finestTrace("next", "runtime-rs-finest-should-drop");
        rsLogger.fineTrace("next", "runtime-rs-fine-should-export");
      }

      List<LogRecordData> exported = otelTesting.getLogRecords();
      assertEquals(2, exported.size());
      assertEquals("runtime-fine-should-export", exported.get(0).getBody().asString());
      assertEquals("runtime-rs-fine-should-export", exported.get(1).getBody().asString());
      assertFalse(Files.exists(unusedLogDir));

      // Opening and closing a sibling non-OTel connection must not clobber the runtime level.
      try (Connection plainSibling = driver.connect(baseUrl, new Properties())) {
        assertFalse(plainSibling.isClosed());
      }
      assertEquals(Level.FINE, logger.getLevel());
      assertFalse(Files.exists(unusedLogDir));

      // Lowering back to OFF immediately stops OTel export.
      logger.setLevel(Level.OFF);
      try (Scope scope = baggage.makeCurrent();
          BigQueryJdbcMdc.MdcCloseable mdc = BigQueryJdbcMdc.registerInstance(connId)) {
        customLogger.severe("runtime-off-should-drop");
      }
      assertEquals(2, otelTesting.getLogRecords().size());
    }
  }

  @Test
  public void testPreConnectSetLevelSurvivesNonOtelConnectionAndExportsToOtel() throws Exception {
    BigQueryJdbcRootLogger.resetForTest();
    String baseUrl = baseConnectionUri().toString();
    BigQueryDriver driver = new BigQueryDriver();

    logger.setLevel(Level.INFO);
    try (Connection plainConn = driver.connect(baseUrl, new Properties())) {
      assertFalse(plainConn.isClosed());
    }
    assertEquals(Level.INFO, logger.getLevel());

    Properties otelProps = new Properties();
    otelProps.put("customOpenTelemetry", otelTesting.getOpenTelemetry());
    try (Connection otelConn = driver.connect(baseUrl, otelProps)) {
      assertFalse(otelConn.isClosed());
    }
    assertTrue(
        otelTesting.getLogRecords().stream()
            .anyMatch(r -> r.getBody().asString().contains("Driver info :")));
  }

  @Test
  public void testOmittedLogLevelOtelConnectionIsolatedFromVerboseSibling(@TempDir Path tempDir)
      throws Exception {
    BigQueryJdbcRootLogger.resetForTest();
    Path siblingDir = tempDir.resolve("verbose_sibling");
    String otelUrl = baseConnectionUri().toString();
    String verboseUrl =
        baseConnectionUri()
            .append("LogLevel", "7")
            .append("LogPath", siblingDir.toString())
            .toString();

    Properties otelProps = new Properties();
    otelProps.put("customOpenTelemetry", otelTesting.getOpenTelemetry());
    BigQueryDriver driver = new BigQueryDriver();
    BigQueryJdbcCustomLogger customLogger =
        new BigQueryJdbcCustomLogger("com.google.cloud.bigquery.jdbc.SiblingIsolationOtelTest");

    try (Connection otelConn = driver.connect(otelUrl, otelProps);
        Connection verboseConn = driver.connect(verboseUrl, new Properties())) {
      assertFalse(verboseConn.isClosed());
      assertEquals(Level.FINEST, logger.getLevel());

      String otelConnId = otelConn.unwrap(BigQueryConnection.class).getConnectionId();
      Baggage baggage =
          Baggage.builder()
              .put(BigQueryJdbcOpenTelemetry.CONNECTION_ID_BAGGAGE_KEY, otelConnId)
              .build();
      try (Scope scope = baggage.makeCurrent();
          BigQueryJdbcMdc.MdcCloseable mdc = BigQueryJdbcMdc.registerInstance(otelConnId)) {
        assertFalse(customLogger.isLoggable(Level.FINEST));
        customLogger.info("custom-info-should-drop");
        logger.info("direct-jul-info-should-drop");
      }

      assertTrue(otelTesting.getLogRecords().isEmpty());
    }
  }
}

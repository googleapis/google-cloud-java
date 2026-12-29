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

package com.google.cloud.bigquery.jdbc;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockConstruction;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.withSettings;

import com.google.api.services.bigquery.model.QueryParameter;
import com.google.api.services.bigquery.model.QueryParameterType;
import com.google.cloud.bigquery.BigQuery;
import com.google.cloud.bigquery.BigQueryException;
import com.google.cloud.bigquery.ConnectionProperty;
import com.google.cloud.bigquery.Field;
import com.google.cloud.bigquery.FieldElementType;
import com.google.cloud.bigquery.FieldList;
import com.google.cloud.bigquery.Job;
import com.google.cloud.bigquery.JobInfo;
import com.google.cloud.bigquery.JobStatistics.QueryStatistics;
import com.google.cloud.bigquery.JobStatistics.QueryStatistics.StatementType;
import com.google.cloud.bigquery.QueryParameterValue;
import com.google.cloud.bigquery.Schema;
import com.google.cloud.bigquery.StandardSQLTypeName;
import com.google.cloud.bigquery.TableId;
import com.google.cloud.bigquery.exception.BigQueryJdbcException;
import com.google.cloud.bigquery.jdbc.BigQueryJdbcBulkInsertWriter.StreamValidationResult;
import com.google.cloud.bigquery.jdbc.telemetry.v1.TelemetryManager;
import com.google.cloud.bigquery.storage.v1.BatchCommitWriteStreamsRequest;
import com.google.cloud.bigquery.storage.v1.BatchCommitWriteStreamsResponse;
import com.google.cloud.bigquery.storage.v1.BigQueryWriteClient;
import com.google.cloud.bigquery.storage.v1.TableFieldSchema;
import com.google.cloud.bigquery.storage.v1.TableSchema;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.protobuf.Int64Value;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Date;
import java.sql.Time;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;
import java.util.logging.Level;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.ResourceLock;
import org.junit.jupiter.api.parallel.Resources;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.ArgumentCaptor;
import org.mockito.MockedConstruction;
import org.mockito.MockedStatic;

public class BigQueryPreparedStatementWriteApiTest extends BigQueryJdbcLoggingBaseTest {

  private static BigQueryConnection mockSwaConnection(BigQuery bigQuery) {
    BigQueryConnection conn = mock(BigQueryConnection.class);
    when(conn.getBigQuery()).thenReturn(bigQuery);
    when(conn.getQueryDialect()).thenReturn("SQL");
    when(conn.getConnectionId()).thenReturn("swa-test-conn");
    when(conn.isAutoCommitEnabled()).thenReturn(true);
    when(conn.isEnableWriteAPI()).thenReturn(true);
    when(conn.getWriteAPIActivationRowCount()).thenReturn(1);
    when(conn.getWriteAPIAppendRowCount()).thenReturn(100);
    doReturn(BigQueryConnection.SessionState.empty()).when(conn).getSessionStateSnapshot();
    return conn;
  }

  private static QueryStatistics insertStats(Schema schema, String project, String ds, String tbl) {
    QueryStatistics stats = mock(QueryStatistics.class);
    when(stats.getStatementType()).thenReturn(StatementType.INSERT);
    when(stats.getSchema()).thenReturn(schema);
    when(stats.getReferencedTables())
        .thenReturn(Collections.singletonList(TableId.of(project, ds, tbl)));
    when(stats.getQueryParameters())
        .thenReturn(Collections.nCopies(schema.getFields().size(), new QueryParameter()));
    return stats;
  }

  private static BigQueryPreparedStatement prepareInsert(
      BigQueryConnection conn, Schema schema, String sql) throws Exception {
    if (schema != null) {
      Job dryRunJob = mock(Job.class);
      QueryStatistics stats = insertStats(schema, "p", "ds", "t");
      when(dryRunJob.getStatistics()).thenReturn(stats);
      BigQuery bq = conn.getBigQuery();
      when(bq.create(any(JobInfo.class))).thenReturn(dryRunJob);
    }
    return new BigQueryPreparedStatement(conn, sql, schema == null);
  }

  private static ArrayList<BigQueryJdbcParameter> singleRow(
      Object value, StandardSQLTypeName sqlType) {
    BigQueryJdbcParameter param = new BigQueryJdbcParameter();
    param.setIndex(1);
    param.setValue(value);
    param.bindType(value != null ? value.getClass() : Object.class, sqlType);
    return new ArrayList<>(Collections.singletonList(param));
  }

  private long fallbackWarningCount() {
    return capturedLogs.stream()
        .filter(
            r ->
                r.getLevel() == Level.WARNING
                    && r.getMessage() != null
                    && r.getMessage().contains("Skipping Write API for batch"))
        .count();
  }

  @Test
  public void testUseWriteApi_blocksAutoCommitFalseTransactionSessionsAndLegacySql()
      throws Exception {
    Schema schema = Schema.of(Field.of("c", StandardSQLTypeName.INT64));
    BigQueryConnection conn = mockSwaConnection(mock(BigQuery.class));
    try (BigQueryPreparedStatement stmt =
        prepareInsert(conn, schema, "INSERT INTO ds.t VALUES (?)")) {
      stmt.setInt(1, 1);
      stmt.addBatch();
      assertTrue(stmt.useWriteAPI());

      when(conn.isAutoCommitEnabled()).thenReturn(false);
      assertFalse(stmt.useWriteAPI());
      when(conn.isAutoCommitEnabled()).thenReturn(true);

      when(conn.isTransactionStarted()).thenReturn(true);
      assertFalse(stmt.useWriteAPI());
      when(conn.isTransactionStarted()).thenReturn(false);

      when(conn.isSessionEnabled()).thenReturn(true);
      assertFalse(stmt.useWriteAPI());
      when(conn.isSessionEnabled()).thenReturn(false);

      ConnectionProperty sessionProp =
          ConnectionProperty.newBuilder().setKey("session_id").setValue("sid-1").build();
      doReturn(
              new BigQueryConnection.SessionState(
                  sessionProp, Collections.singletonList(sessionProp), false))
          .when(conn)
          .getSessionStateSnapshot();
      assertFalse(stmt.useWriteAPI());
      doReturn(BigQueryConnection.SessionState.empty()).when(conn).getSessionStateSnapshot();
      assertTrue(stmt.useWriteAPI());
    }

    BigQueryConnection legacyConn = mockSwaConnection(mock(BigQuery.class));
    when(legacyConn.getQueryDialect()).thenReturn("BIG_QUERY");
    try (BigQueryPreparedStatement legacyStmt =
        prepareInsert(legacyConn, schema, "INSERT INTO ds.t VALUES (?)")) {
      legacyStmt.setInt(1, 1);
      legacyStmt.addBatch();
      assertFalse(legacyStmt.useWriteAPI());
    }
  }

  @Test
  public void testRetryDryRunSkippedWhenSessionActiveAndWarningLoggedOnceWithoutValues()
      throws Exception {
    BigQuery bq = mock(BigQuery.class);
    when(bq.create(any(JobInfo.class))).thenThrow(new BigQueryException(503, "transient"));
    BigQueryConnection conn = mockSwaConnection(bq);
    when(conn.getWriteAPIActivationRowCount()).thenReturn(2);
    when(conn.isSessionEnabled()).thenReturn(true);

    try (BigQueryPreparedStatement stmt =
        spy(new BigQueryPreparedStatement(conn, "INSERT INTO ds.t VALUES (?)", false))) {
      doReturn(null).when(stmt).getStandardBatchJobConfiguration(anyString(), any());
      doNothing().when(stmt).runQuery(anyString(), any());
      doReturn(-1).when(stmt).getUpdateCount();

      // Below activation threshold: no warning, no retry dry-run.
      stmt.setString(1, "secret-below");
      stmt.addBatch();
      stmt.executeBatch();
      assertEquals(0L, fallbackWarningCount());

      // Two batches at threshold while session is active: no retry beyond initial prepare dry-run.
      for (int b = 0; b < 2; b++) {
        stmt.setString(1, "secret-value-" + b);
        stmt.addBatch();
        stmt.setString(1, "secret-other-" + b);
        stmt.addBatch();
        stmt.executeBatch();
      }
      verify(bq, times(1)).create(any(JobInfo.class));
      assertEquals(1L, fallbackWarningCount());
      assertFalse(
          capturedLogs.stream()
              .filter(r -> r.getLevel().intValue() >= Level.WARNING.intValue())
              .anyMatch(r -> r.getMessage() != null && r.getMessage().contains("secret-value")));

      // Once session clears, the next at-threshold batch retries dry-run and populates
      // insertSchema.
      when(conn.isSessionEnabled()).thenReturn(false);
      Job retryJob = mock(Job.class);
      QueryStatistics stats =
          insertStats(Schema.of(Field.of("c", StandardSQLTypeName.STRING)), "p", "ds", "t");
      when(retryJob.getStatistics()).thenReturn(stats);
      doReturn(retryJob).when(bq).create(any(JobInfo.class));
      doReturn(false).when(stmt).useWriteAPI();
      stmt.setString(1, "ok-1");
      stmt.addBatch();
      stmt.setString(1, "ok-2");
      stmt.addBatch();
      stmt.executeBatch();
      verify(bq, times(2)).create(any(JobInfo.class));
      assertNotNull(stmt.insertSchema);
    }
  }

  @Test
  public void testIncompatibleBatchPreservesInsertSchemaForSubsequentBatch() throws Exception {
    Schema schema = Schema.of(Field.of("c", StandardSQLTypeName.DATE));
    BigQueryConnection conn = mockSwaConnection(mock(BigQuery.class));
    try (BigQueryPreparedStatement stmt =
        spy(prepareInsert(conn, schema, "INSERT INTO ds.t VALUES (?)"))) {
      doReturn(null).when(stmt).getStandardBatchJobConfiguration(anyString(), any());
      doNothing().when(stmt).runQuery(anyString(), any());
      doReturn(-1).when(stmt).getUpdateCount();

      stmt.setDate(1, Date.valueOf("2026-01-01"));
      stmt.addBatch();
      assertFalse(stmt.useWriteAPI());
      stmt.executeBatch();
      assertNotNull(stmt.insertSchema);

      stmt.setNull(1, Types.DATE);
      stmt.addBatch();
      assertTrue(stmt.useWriteAPI());
    }
  }

  @Test
  public void testGetUseLegacySqlHandlesNullDialectAndAutoCommitReadableWhenClosed()
      throws Exception {
    BigQueryConnection mockConn = mock(BigQueryConnection.class);
    when(mockConn.getQueryDialect()).thenReturn(null);
    doReturn(BigQueryConnection.SessionState.empty()).when(mockConn).getSessionStateSnapshot();
    try (BigQueryStatement stmt = new BigQueryStatement(mockConn)) {
      assertFalse(stmt.getUseLegacySql());
    }

    DataSource ds = new DataSource();
    ds.setURL(getUriOAuthServiceAccount().append("ProjectId", "test-project").toString());
    try (BigQueryConnection realConn = ds.getConnection().unwrap(BigQueryConnection.class)) {
      assertTrue(realConn.isAutoCommitEnabled());
      realConn.close();
      assertTrue(realConn.isAutoCommitEnabled());
    }
  }

  static Stream<Arguments> phase1CompatibilityCases() {
    JsonObject json = new JsonObject();
    json.addProperty("k", "v");
    return Stream.of(
        Arguments.of(StandardSQLTypeName.BOOL, StandardSQLTypeName.BOOL, true, true),
        Arguments.of(StandardSQLTypeName.STRING, StandardSQLTypeName.STRING, "abc", true),
        Arguments.of(StandardSQLTypeName.JSON, StandardSQLTypeName.STRING, "{\"a\":1}", true),
        Arguments.of(StandardSQLTypeName.GEOGRAPHY, StandardSQLTypeName.STRING, "POINT(1 2)", true),
        Arguments.of(StandardSQLTypeName.INTERVAL, StandardSQLTypeName.STRING, "1-2 3 0:0:0", true),
        Arguments.of(StandardSQLTypeName.INT64, StandardSQLTypeName.INT64, (byte) 1, true),
        Arguments.of(StandardSQLTypeName.INT64, StandardSQLTypeName.INT64, (short) 2, true),
        Arguments.of(StandardSQLTypeName.INT64, StandardSQLTypeName.INT64, 3, true),
        Arguments.of(StandardSQLTypeName.INT64, StandardSQLTypeName.INT64, 4L, true),
        Arguments.of(StandardSQLTypeName.FLOAT64, StandardSQLTypeName.INT64, 4L, true),
        Arguments.of(StandardSQLTypeName.NUMERIC, StandardSQLTypeName.INT64, 4L, true),
        Arguments.of(StandardSQLTypeName.BIGNUMERIC, StandardSQLTypeName.INT64, 4L, true),
        Arguments.of(StandardSQLTypeName.FLOAT64, StandardSQLTypeName.FLOAT64, 0.1f, true),
        Arguments.of(StandardSQLTypeName.FLOAT64, StandardSQLTypeName.FLOAT64, 2.5d, true),
        Arguments.of(
            StandardSQLTypeName.NUMERIC,
            StandardSQLTypeName.NUMERIC,
            new BigDecimal("1.2300000000"),
            true),
        Arguments.of(
            StandardSQLTypeName.BIGNUMERIC,
            StandardSQLTypeName.NUMERIC,
            new BigDecimal("0E+50"),
            true),
        Arguments.of(
            StandardSQLTypeName.FLOAT64,
            StandardSQLTypeName.NUMERIC,
            new BigDecimal("99999999999999999999999999999.999999999"),
            true),
        Arguments.of(StandardSQLTypeName.TIMESTAMP, StandardSQLTypeName.TIMESTAMP, null, true),
        Arguments.of(StandardSQLTypeName.DATETIME, StandardSQLTypeName.STRING, null, true),
        Arguments.of(StandardSQLTypeName.BIGNUMERIC, StandardSQLTypeName.BIGNUMERIC, null, true),
        // Evicted types and cross-type coercions.
        Arguments.of(
            StandardSQLTypeName.DATE, StandardSQLTypeName.DATE, Date.valueOf("2026-01-01"), false),
        Arguments.of(
            StandardSQLTypeName.TIME, StandardSQLTypeName.TIME, Time.valueOf("12:00:00"), false),
        Arguments.of(
            StandardSQLTypeName.TIMESTAMP,
            StandardSQLTypeName.TIMESTAMP,
            Timestamp.from(Instant.EPOCH),
            false),
        Arguments.of(StandardSQLTypeName.BYTES, StandardSQLTypeName.BYTES, new byte[] {1}, false),
        Arguments.of(StandardSQLTypeName.JSON, StandardSQLTypeName.JSON, json, false),
        Arguments.of(StandardSQLTypeName.INT64, StandardSQLTypeName.INT64, BigInteger.ONE, false),
        Arguments.of(StandardSQLTypeName.FLOAT64, StandardSQLTypeName.FLOAT64, Double.NaN, false),
        Arguments.of(
            StandardSQLTypeName.FLOAT64,
            StandardSQLTypeName.FLOAT64,
            Float.POSITIVE_INFINITY,
            false),
        Arguments.of(
            StandardSQLTypeName.NUMERIC,
            StandardSQLTypeName.NUMERIC,
            new BigDecimal("1.0000000001"),
            false),
        Arguments.of(
            StandardSQLTypeName.NUMERIC,
            StandardSQLTypeName.NUMERIC,
            new BigDecimal("1E29"),
            false),
        Arguments.of(
            StandardSQLTypeName.NUMERIC,
            StandardSQLTypeName.NUMERIC,
            new BigDecimal("1E-1000000000"),
            false),
        Arguments.of(
            StandardSQLTypeName.NUMERIC,
            StandardSQLTypeName.NUMERIC,
            new BigDecimal(BigInteger.ONE.shiftLeft(431)),
            false),
        Arguments.of(StandardSQLTypeName.STRING, StandardSQLTypeName.INT64, 1, false),
        Arguments.of(StandardSQLTypeName.INT64, StandardSQLTypeName.STRING, "1", false),
        Arguments.of(StandardSQLTypeName.NUMERIC, StandardSQLTypeName.FLOAT64, 1.5d, false),
        Arguments.of(StandardSQLTypeName.INT64, StandardSQLTypeName.NUMERIC, BigDecimal.ONE, false),
        Arguments.of(StandardSQLTypeName.INT64, StandardSQLTypeName.STRING, null, false),
        Arguments.of(StandardSQLTypeName.RANGE, StandardSQLTypeName.RANGE, null, false));
  }

  @ParameterizedTest
  @MethodSource("phase1CompatibilityCases")
  public void testIsPhase1BatchCompatible(
      StandardSQLTypeName colType, StandardSQLTypeName paramType, Object value, boolean expected) {
    Field field =
        colType == StandardSQLTypeName.RANGE
            ? Field.newBuilder("c", StandardSQLTypeName.RANGE)
                .setRangeElementType(FieldElementType.newBuilder().setType("DATE").build())
                .build()
            : Field.of("c", colType);
    FieldList fields = FieldList.of(field);
    assertEquals(
        expected,
        BigQueryPreparedStatement.isPhase1BatchCompatible(
            fields, Collections.singletonList(singleRow(value, paramType))));
  }

  @Test
  public void testIsPhase1BatchCompatible_rejectsRequiredNullRepeatedAndMalformedRows() {
    Field structField =
        Field.of("c", StandardSQLTypeName.STRUCT, Field.of("sub", StandardSQLTypeName.INT64));
    assertFalse(
        BigQueryPreparedStatement.isPhase1BatchCompatible(
            FieldList.of(structField),
            Collections.singletonList(singleRow(null, StandardSQLTypeName.STRUCT))));
    Field required =
        Field.newBuilder("c", StandardSQLTypeName.STRING).setMode(Field.Mode.REQUIRED).build();
    assertFalse(
        BigQueryPreparedStatement.isPhase1BatchCompatible(
            FieldList.of(required),
            Collections.singletonList(singleRow(null, StandardSQLTypeName.STRING))));

    Field repeated =
        Field.newBuilder("c", StandardSQLTypeName.INT64).setMode(Field.Mode.REPEATED).build();
    assertFalse(
        BigQueryPreparedStatement.isPhase1BatchCompatible(
            FieldList.of(repeated),
            Collections.singletonList(singleRow(1L, StandardSQLTypeName.INT64))));

    FieldList nullable = FieldList.of(Field.of("c", StandardSQLTypeName.INT64));
    assertFalse(
        BigQueryPreparedStatement.isPhase1BatchCompatible(
            FieldList.of(), Collections.singletonList(new ArrayList<>())));
    assertFalse(
        BigQueryPreparedStatement.isPhase1BatchCompatible(
            nullable, Collections.singletonList(new ArrayList<>())));
    assertFalse(
        BigQueryPreparedStatement.isPhase1BatchCompatible(
            nullable, Collections.singletonList(new ArrayList<>(Collections.singletonList(null)))));

    BigQueryJdbcParameter unbound = new BigQueryJdbcParameter();
    unbound.setIndex(1);
    assertFalse(
        BigQueryPreparedStatement.isPhase1BatchCompatible(
            nullable,
            Collections.singletonList(new ArrayList<>(Collections.singletonList(unbound)))));
  }

  @Test
  public void testNormalizeNumericSourceAndCreateJsonRow() {
    assertEquals(
        BigDecimal.ZERO, BigQueryPreparedStatement.normalizeNumericSource(new BigDecimal("0E+50")));
    assertEquals(
        "1.23",
        BigQueryPreparedStatement.normalizeNumericSource(new BigDecimal("1.2300000000"))
            .toPlainString());
    assertEquals(
        "0.000000001",
        BigQueryPreparedStatement.normalizeNumericSource(new BigDecimal("0.0000000010"))
            .toPlainString());
    assertEquals(
        "100",
        BigQueryPreparedStatement.normalizeNumericSource(new BigDecimal("100")).toPlainString());
    assertNotNull(
        BigQueryPreparedStatement.normalizeNumericSource(
            new BigDecimal("-99999999999999999999999999999.999999999")));
    assertNull(BigQueryPreparedStatement.normalizeNumericSource(new BigDecimal("9E-10")));
    assertNull(BigQueryPreparedStatement.normalizeNumericSource(new BigDecimal("1E+1000000000")));

    FieldList fields =
        FieldList.of(
            Field.of("f", StandardSQLTypeName.FLOAT64),
            Field.of("n1", StandardSQLTypeName.NUMERIC),
            Field.of("n2", StandardSQLTypeName.NUMERIC),
            Field.of("n3", StandardSQLTypeName.NUMERIC),
            Field.of("j", StandardSQLTypeName.JSON));
    List<BigQueryJdbcParameter> row = new ArrayList<>();
    row.add(singleRow(0.1f, StandardSQLTypeName.FLOAT64).get(0));
    row.add(singleRow(new BigDecimal("1.2300000000"), StandardSQLTypeName.NUMERIC).get(0));
    row.add(singleRow(new BigDecimal("0E+50"), StandardSQLTypeName.NUMERIC).get(0));
    row.add(singleRow(new BigDecimal("1.0000000001"), StandardSQLTypeName.NUMERIC).get(0));
    row.add(singleRow("{\"a\":1}", StandardSQLTypeName.STRING).get(0));

    JsonObject json = BigQueryPreparedStatement.createJsonRow(fields, row, new Gson());
    assertEquals(Double.toString((double) 0.1f), json.get("f").getAsString());
    assertEquals("1.23", json.get("n1").getAsString());
    assertEquals("0", json.get("n2").getAsString());
    assertEquals("1.0000000001", json.get("n3").getAsString());
    assertEquals("{\"a\":1}", json.get("j").getAsString());
  }

  @Test
  @SuppressWarnings("unchecked")
  public void testSqlFallback_handlesBigIntegerOverflowIntegralFloatAndInvalidConversion()
      throws Exception {
    Schema intSchema = Schema.of(Field.of("c", StandardSQLTypeName.INT64));
    BigQueryConnection intConn = mockSwaConnection(mock(BigQuery.class));
    try (BigQueryPreparedStatement stmt =
        spy(prepareInsert(intConn, intSchema, "INSERT INTO ds.t VALUES (?)"))) {
      stmt.setObject(1, BigInteger.ONE.shiftLeft(64), Types.BIGINT);
      stmt.addBatch();
      BigQueryJdbcException ex = assertThrows(BigQueryJdbcException.class, stmt::executeBatch);
      assertNull(ex.getCause());
      assertFalse(ex.getMessage().contains("18446744073709551616"));
      verify(stmt, never()).runQuery(anyString(), any());
    }

    Schema floatSchema = Schema.of(Field.of("c", StandardSQLTypeName.FLOAT64));
    BigQueryConnection floatConn = mockSwaConnection(mock(BigQuery.class));
    try (BigQueryPreparedStatement stmt =
        spy(prepareInsert(floatConn, floatSchema, "INSERT INTO ds.t VALUES (?)"))) {
      ArgumentCaptor<List<QueryParameterValue>> paramsCaptor = ArgumentCaptor.forClass(List.class);
      doReturn(null)
          .when(stmt)
          .getStandardBatchJobConfiguration(anyString(), paramsCaptor.capture());
      doNothing().when(stmt).runQuery(anyString(), any());
      doReturn(-1).when(stmt).getUpdateCount();

      stmt.setObject(1, 7, Types.DOUBLE);
      stmt.addBatch();
      stmt.executeBatch();
      assertEquals("7.0", paramsCaptor.getValue().get(0).getValue());

      stmt.setObject(1, "secret-bad-double", Types.DOUBLE);
      stmt.addBatch();
      BigQueryJdbcException ex = assertThrows(BigQueryJdbcException.class, stmt::executeBatch);
      assertNull(ex.getCause());
      assertFalse(ex.getMessage().contains("secret-bad-double"));
    }
  }

  @Test
  public void testCaptureInsertMetadata_alignsExplicitColumnsAndRejectsIneligibleTargets()
      throws Exception {
    Schema twoCol =
        Schema.of(
            Field.of("b", StandardSQLTypeName.STRING), Field.of("a", StandardSQLTypeName.INT64));
    BigQueryConnection conn = mockSwaConnection(mock(BigQuery.class));
    try (BigQueryPreparedStatement stmt =
        prepareInsert(conn, twoCol, "INSERT INTO ds.t (A, B) VALUES (?, ?)")) {
      assertNotNull(stmt.insertSchema);
      assertEquals("a", stmt.insertSchema.getFields().get(0).getName());
      assertEquals("b", stmt.insertSchema.getFields().get(1).getName());
    }

    // UDF expression, partial column list, duplicate column, pseudocolumn -> rejected.
    BigQueryConnection rejectConn = mockSwaConnection(mock(BigQuery.class));
    try (BigQueryPreparedStatement udfStmt =
            prepareInsert(
                rejectConn,
                Schema.of(Field.of("a", StandardSQLTypeName.STRING)),
                "INSERT INTO ds.t (a) VALUES (UPPER(?))");
        BigQueryPreparedStatement dupStmt =
            prepareInsert(rejectConn, twoCol, "INSERT INTO ds.t (a, A) VALUES (?, ?)");
        BigQueryPreparedStatement pseudoStmt =
            prepareInsert(
                rejectConn,
                Schema.of(Field.of("_PARTITIONTIME", StandardSQLTypeName.TIMESTAMP)),
                "INSERT INTO ds.t (_partitiontime) VALUES (?)")) {
      assertNull(udfStmt.insertSchema);
      udfStmt.setString(1, "x");
      udfStmt.addBatch();
      assertFalse(udfStmt.useWriteAPI());
      assertNull(dupStmt.insertSchema);
      assertNull(pseudoStmt.insertSchema);
    }

    // Partial column list with 1 query parameter against a 2-column schema -> rejected.
    BigQuery partialBq = mock(BigQuery.class);
    BigQueryConnection partialConn = mockSwaConnection(partialBq);
    Job partialJob = mock(Job.class);
    QueryStatistics partialStats = insertStats(twoCol, "p", "ds", "t");
    when(partialStats.getQueryParameters())
        .thenReturn(Collections.singletonList(new QueryParameter()));
    when(partialJob.getStatistics()).thenReturn(partialStats);
    when(partialBq.create(any(JobInfo.class))).thenReturn(partialJob);
    try (BigQueryPreparedStatement partialStmt =
        new BigQueryPreparedStatement(partialConn, "INSERT INTO ds.t (a) VALUES (?)", false)) {
      assertEquals(1, partialStmt.parameterCount);
      assertNull(partialStmt.insertSchema);
    }

    // Missing project, dotted dataset, or Legacy SQL dry-run -> rejected / skipped.
    BigQuery badBq = mock(BigQuery.class);
    BigQueryConnection badConn = mockSwaConnection(badBq);
    Job badJob = mock(Job.class);
    QueryStatistics badStats = mock(QueryStatistics.class);
    when(badStats.getStatementType()).thenReturn(StatementType.INSERT);
    when(badStats.getSchema()).thenReturn(Schema.of(Field.of("a", StandardSQLTypeName.INT64)));
    when(badStats.getReferencedTables())
        .thenReturn(Collections.singletonList(TableId.of("", "ds", "t")));
    when(badStats.getQueryParameters()).thenReturn(Collections.singletonList(new QueryParameter()));
    when(badJob.getStatistics()).thenReturn(badStats);
    when(badBq.create(any(JobInfo.class))).thenReturn(badJob);
    try (BigQueryPreparedStatement noProj =
        new BigQueryPreparedStatement(badConn, "INSERT INTO ds.t VALUES (?)", false)) {
      assertNull(noProj.insertSchema);
    }

    when(badStats.getReferencedTables())
        .thenReturn(Collections.singletonList(TableId.of("p", "a.b", "t")));
    try (BigQueryPreparedStatement dottedDs =
        new BigQueryPreparedStatement(badConn, "INSERT INTO ds.t VALUES (?)", false)) {
      assertNull(dottedDs.insertSchema);
    }

    BigQuery legacyBq = mock(BigQuery.class);
    BigQueryConnection legacyConn = mockSwaConnection(legacyBq);
    when(legacyConn.getQueryDialect()).thenReturn("BIG_QUERY");
    try (BigQueryPreparedStatement legacyStmt =
        new BigQueryPreparedStatement(legacyConn, "INSERT INTO ds.t VALUES (?)", false)) {
      assertNull(legacyStmt.insertSchema);
      verify(legacyBq, never()).create(any(JobInfo.class));
    }
  }

  private static TableFieldSchema streamField(
      String name, TableFieldSchema.Type type, TableFieldSchema.Mode mode) {
    return TableFieldSchema.newBuilder().setName(name).setType(type).setMode(mode).build();
  }

  private static void stubCommittingClient(BigQueryConnection conn) throws Exception {
    BigQueryWriteClient client = committingClient();
    when(conn.getBigQueryWriteClient()).thenReturn(client);
  }

  private static BigQueryWriteClient committingClient() {
    BigQueryWriteClient client =
        mock(BigQueryWriteClient.class, withSettings().withoutAnnotations());
    BatchCommitWriteStreamsResponse resp = mock(BatchCommitWriteStreamsResponse.class);
    when(resp.hasCommitTime()).thenReturn(true);
    when(client.batchCommitWriteStreams(any(BatchCommitWriteStreamsRequest.class)))
        .thenReturn(resp);
    return client;
  }

  @SuppressWarnings("unchecked")
  private static MockedConstruction<BigQueryJdbcBulkInsertWriter> mockWriterWithStreamSchemas(
      TableSchema... schemas) {
    return mockConstruction(
        BigQueryJdbcBulkInsertWriter.class,
        (writer, ctx) -> {
          int idx = Math.min(ctx.getCount() - 1, schemas.length - 1);
          TableSchema streamSchema = schemas[idx];
          when(writer.initialize(any(), any(), any(), any()))
              .thenAnswer(
                  inv -> {
                    Function<TableSchema, StreamValidationResult> validator = inv.getArgument(3);
                    return validator.apply(streamSchema);
                  });
          when(writer.getStreamName()).thenReturn("projects/p/datasets/ds/tables/t/streams/s1");
          when(writer.cleanup(any())).thenReturn(1L);
        });
  }

  @Test
  public void testStreamValidation_explicitReorderCompatibleAndImplicitDriftLatchesOnce()
      throws Exception {
    Schema dryRunSchema =
        Schema.of(
            Field.of("a", StandardSQLTypeName.INT64), Field.of("b", StandardSQLTypeName.FLOAT64));
    TableSchema matchingStream =
        TableSchema.newBuilder()
            .addFields(
                streamField("a", TableFieldSchema.Type.INT64, TableFieldSchema.Mode.NULLABLE))
            .addFields(
                streamField("b", TableFieldSchema.Type.DOUBLE, TableFieldSchema.Mode.NULLABLE))
            .build();
    BigQueryWriteClient client = committingClient();
    BigQueryConnection conn = mockSwaConnection(mock(BigQuery.class));
    when(conn.getBigQueryWriteClient()).thenReturn(client);
    try (BigQueryPreparedStatement stmt =
            prepareInsert(conn, dryRunSchema, "INSERT INTO ds.t (B, A) VALUES (?, ?)");
        MockedConstruction<BigQueryJdbcBulkInsertWriter> writers =
            mockWriterWithStreamSchemas(matchingStream)) {
      stmt.setDouble(1, 2.5d);
      stmt.setInt(2, 7);
      stmt.addBatch();
      assertArrayEquals(new int[] {1}, stmt.executeBatch());
      assertTrue(assertLogContains("Using Write API for bulk INSERT operation."));
      ArgumentCaptor<JsonArray> payload = ArgumentCaptor.forClass(JsonArray.class);
      verify(writers.constructed().get(0)).append(payload.capture(), anyLong());
      assertEquals("2.5", payload.getValue().get(0).getAsJsonObject().get("b").getAsString());
      assertEquals("7", payload.getValue().get(0).getAsJsonObject().get("a").getAsString());
    }

    // Attempt 1 swaps names while keeping ordinal types identical; attempt 2 keeps names matching
    // while changing a scalar type. Permanent mismatch latches so batch 3 skips dry-run and stream.
    TableSchema swappedNamesStream =
        TableSchema.newBuilder()
            .addFields(
                streamField("b", TableFieldSchema.Type.INT64, TableFieldSchema.Mode.NULLABLE))
            .addFields(
                streamField("a", TableFieldSchema.Type.DOUBLE, TableFieldSchema.Mode.NULLABLE))
            .build();
    TableSchema changedTypeStream =
        TableSchema.newBuilder()
            .addFields(
                streamField("a", TableFieldSchema.Type.STRING, TableFieldSchema.Mode.NULLABLE))
            .addFields(
                streamField("b", TableFieldSchema.Type.DOUBLE, TableFieldSchema.Mode.NULLABLE))
            .build();
    BigQuery driftBq = mock(BigQuery.class);
    BigQueryConnection driftConn = mockSwaConnection(driftBq);
    stubCommittingClient(driftConn);
    try (BigQueryPreparedStatement stmt =
            spy(prepareInsert(driftConn, dryRunSchema, "INSERT INTO ds.t VALUES (?, ?)"));
        MockedConstruction<BigQueryJdbcBulkInsertWriter> writers =
            mockWriterWithStreamSchemas(swappedNamesStream, changedTypeStream);
        MockedStatic<TelemetryManager> telemetry = mockStatic(TelemetryManager.class)) {
      capturedLogs.clear();
      doReturn(null).when(stmt).getStandardBatchJobConfiguration(anyString(), any());
      doNothing().when(stmt).runQuery(anyString(), any());
      doReturn(-1).when(stmt).getUpdateCount();

      for (int i = 0; i < 3; i++) {
        stmt.setInt(1, i);
        stmt.setDouble(2, 1.0d);
        stmt.addBatch();
        stmt.executeBatch();
      }
      verify(driftBq, times(2)).create(any(JobInfo.class));
      assertEquals(2, writers.constructed().size());
      verify(stmt, times(3)).runQuery(anyString(), any());
      assertFalse(assertLogContains("Using Write API for bulk INSERT operation."));
      telemetry.verify(() -> TelemetryManager.recordStatementExecution(any(), anyLong()), never());
    }
  }

  @Test
  public void testStreamValidation_requiredNullPreservesSchemaAndStructuralTakesPrecedence()
      throws Exception {
    Schema dryRunSchema = Schema.of(Field.of("a", StandardSQLTypeName.STRING));
    TableSchema requiredStream =
        TableSchema.newBuilder()
            .addFields(
                streamField("a", TableFieldSchema.Type.STRING, TableFieldSchema.Mode.REQUIRED))
            .build();
    BigQuery bq = mock(BigQuery.class);
    BigQueryConnection conn = mockSwaConnection(bq);
    stubCommittingClient(conn);
    try (BigQueryPreparedStatement stmt =
            spy(prepareInsert(conn, dryRunSchema, "INSERT INTO ds.t VALUES (?)"));
        MockedConstruction<BigQueryJdbcBulkInsertWriter> writers =
            mockWriterWithStreamSchemas(requiredStream, requiredStream)) {
      doReturn(null).when(stmt).getStandardBatchJobConfiguration(anyString(), any());
      doNothing().when(stmt).runQuery(anyString(), any());
      doReturn(-1).when(stmt).getUpdateCount();

      stmt.setString(1, null);
      stmt.addBatch();
      stmt.executeBatch();
      assertNotNull(stmt.insertSchema);
      verify(stmt, times(1)).runQuery(anyString(), any());

      stmt.setString(1, "ok");
      stmt.addBatch();
      assertArrayEquals(new int[] {1}, stmt.executeBatch());
      verify(bq, times(1)).create(any(JobInfo.class));
      verify(writers.constructed().get(1), times(1)).append(any(), anyLong());
    }

    // Both REQUIRED null (col 0) and invalid TIMESTAMP precision (col 1) -> STRUCTURAL_MISMATCH.
    Schema twoCol =
        Schema.of(
            Field.of("a", StandardSQLTypeName.STRING),
            Field.of("ts", StandardSQLTypeName.TIMESTAMP));
    TableSchema badTs =
        TableSchema.newBuilder()
            .addFields(
                streamField("a", TableFieldSchema.Type.STRING, TableFieldSchema.Mode.REQUIRED))
            .addFields(
                TableFieldSchema.newBuilder()
                    .setName("ts")
                    .setType(TableFieldSchema.Type.TIMESTAMP)
                    .setMode(TableFieldSchema.Mode.NULLABLE)
                    .setTimestampPrecision(Int64Value.of(9L))
                    .build())
            .build();
    BigQueryConnection conn2 = mockSwaConnection(mock(BigQuery.class));
    stubCommittingClient(conn2);
    try (BigQueryPreparedStatement stmt =
            spy(prepareInsert(conn2, twoCol, "INSERT INTO ds.t VALUES (?, ?)"));
        MockedConstruction<BigQueryJdbcBulkInsertWriter> unused =
            mockWriterWithStreamSchemas(badTs)) {
      doReturn(null).when(stmt).getStandardBatchJobConfiguration(anyString(), any());
      doNothing().when(stmt).runQuery(anyString(), any());
      doReturn(-1).when(stmt).getUpdateCount();

      stmt.setString(1, null);
      stmt.setNull(2, Types.TIMESTAMP);
      stmt.addBatch();
      stmt.executeBatch();
      assertNull(stmt.insertSchema);
    }
  }

  private static void assertStreamRejectedAndFallsBack(Schema dryRunSchema, TableSchema candidate)
      throws Exception {
    BigQueryConnection conn = mockSwaConnection(mock(BigQuery.class));
    stubCommittingClient(conn);
    try (BigQueryPreparedStatement stmt =
            spy(prepareInsert(conn, dryRunSchema, "INSERT INTO ds.t VALUES (?)"));
        MockedConstruction<BigQueryJdbcBulkInsertWriter> writers =
            mockWriterWithStreamSchemas(candidate)) {
      doReturn(null).when(stmt).getStandardBatchJobConfiguration(anyString(), any());
      doNothing().when(stmt).runQuery(anyString(), any());
      doReturn(-1).when(stmt).getUpdateCount();
      stmt.setInt(1, 1);
      stmt.addBatch();
      stmt.executeBatch();
      assertNull(stmt.insertSchema);
      verify(writers.constructed().get(0), never()).append(any(), anyLong());
      verify(stmt, times(1)).runQuery(anyString(), any());
    }
  }

  @Test
  @ResourceLock(Resources.LOCALE)
  public void testStreamValidation_rejectsTurkishLocaleMismatchAndMalformedStream()
      throws Exception {
    Schema schema = Schema.of(Field.of("ID", StandardSQLTypeName.INT64));
    TableSchema upperIdStream =
        TableSchema.newBuilder()
            .addFields(
                streamField("ID", TableFieldSchema.Type.INT64, TableFieldSchema.Mode.NULLABLE))
            .build();
    // Recreated table with lowercase "id" still fails under tr-TR because JSON key "ID" -> "ıd".
    TableSchema lowerIdStream =
        TableSchema.newBuilder()
            .addFields(
                streamField("id", TableFieldSchema.Type.INT64, TableFieldSchema.Mode.NULLABLE))
            .build();
    Locale prev = Locale.getDefault();
    try {
      Locale.setDefault(Locale.forLanguageTag("tr-TR"));
      assertStreamRejectedAndFallsBack(schema, upperIdStream);
      assertStreamRejectedAndFallsBack(schema, lowerIdStream);
    } finally {
      Locale.setDefault(prev);
    }

    TableSchema repeatedStream =
        TableSchema.newBuilder()
            .addFields(
                streamField("ID", TableFieldSchema.Type.INT64, TableFieldSchema.Mode.REPEATED))
            .build();
    TableSchema wrongTypeStream =
        TableSchema.newBuilder()
            .addFields(
                streamField("ID", TableFieldSchema.Type.STRING, TableFieldSchema.Mode.NULLABLE))
            .build();
    assertStreamRejectedAndFallsBack(schema, repeatedStream);
    assertStreamRejectedAndFallsBack(schema, wrongTypeStream);
    assertStreamRejectedAndFallsBack(schema, null);
  }

  @Test
  public void testRetryDryRun_usesUnboundPositionalDescribeAndInfersTypes() throws Exception {
    BigQuery bq = mock(BigQuery.class);
    when(bq.create(any(JobInfo.class))).thenThrow(new BigQueryException(503, "transient"));
    BigQueryConnection conn = mockSwaConnection(bq);
    try (BigQueryPreparedStatement stmt =
        spy(new BigQueryPreparedStatement(conn, "INSERT INTO ds.t VALUES (?)", false))) {
      doReturn(null).when(stmt).getStandardBatchJobConfiguration(anyString(), any());
      doNothing().when(stmt).runQuery(anyString(), any());
      doReturn(-1).when(stmt).getUpdateCount();
      doReturn(false).when(stmt).useWriteAPI();

      // Still failing on batch 1 -> remains retryable.
      stmt.setInt(1, 1);
      stmt.addBatch();
      stmt.executeBatch();
      assertNull(stmt.insertSchema);

      // Batch 2 succeeds via unbound describePositionalParameterQuery and updates cleared slot.
      QueryParameter qp =
          new QueryParameter().setParameterType(new QueryParameterType().setType("FLOAT64"));
      QueryStatistics stats =
          insertStats(Schema.of(Field.of("c", StandardSQLTypeName.FLOAT64)), "p", "ds", "t");
      when(stats.getQueryParameters()).thenReturn(Collections.singletonList(qp));
      doReturn(stats).when(stmt).describePositionalParameterQuery("INSERT INTO ds.t VALUES (?)");

      stmt.setInt(1, 2);
      stmt.addBatch();
      stmt.clearParameters();
      stmt.executeBatch();
      assertNotNull(stmt.insertSchema);
      assertEquals("FLOAT64", stmt.getParameterMetaData().getParameterTypeName(1));
      verify(stmt, times(2)).describePositionalParameterQuery("INSERT INTO ds.t VALUES (?)");
    }
  }
}

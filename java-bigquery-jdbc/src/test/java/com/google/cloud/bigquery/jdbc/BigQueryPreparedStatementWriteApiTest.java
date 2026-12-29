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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.google.api.services.bigquery.model.QueryParameter;
import com.google.cloud.bigquery.BigQuery;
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
import com.google.gson.Gson;
import com.google.gson.JsonObject;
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
import java.util.logging.Level;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.ArgumentCaptor;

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
    BigQueryConnection conn = mockSwaConnection(bq);
    when(conn.getWriteAPIActivationRowCount()).thenReturn(2);
    when(conn.isSessionEnabled()).thenReturn(true);

    try (BigQueryPreparedStatement stmt =
        spy(prepareInsert(conn, null, "INSERT INTO ds.t VALUES (?)"))) {
      doReturn(null).when(stmt).getStandardBatchJobConfiguration(anyString(), any());
      doNothing().when(stmt).runQuery(anyString(), any());
      doReturn(-1).when(stmt).getUpdateCount();

      // Below activation threshold: no warning.
      stmt.setString(1, "secret-below");
      stmt.addBatch();
      stmt.executeBatch();
      assertEquals(0L, fallbackWarningCount());

      // Two batches at threshold: no retry dry-run, single warning, no parameter value leaked.
      for (int b = 0; b < 2; b++) {
        stmt.setString(1, "secret-value-" + b);
        stmt.addBatch();
        stmt.setString(1, "secret-other-" + b);
        stmt.addBatch();
        stmt.executeBatch();
      }
      verify(bq, never()).create(any(JobInfo.class));
      assertEquals(1L, fallbackWarningCount());
      assertFalse(
          capturedLogs.stream()
              .filter(r -> r.getLevel().intValue() >= Level.WARNING.intValue())
              .anyMatch(r -> r.getMessage() != null && r.getMessage().contains("secret-value")));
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
}

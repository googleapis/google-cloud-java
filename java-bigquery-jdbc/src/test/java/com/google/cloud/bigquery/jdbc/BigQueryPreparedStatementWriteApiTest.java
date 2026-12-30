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
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.clearInvocations;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doCallRealMethod;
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

import com.google.api.gax.core.NoCredentialsProvider;
import com.google.api.gax.grpc.GrpcTransportChannel;
import com.google.api.gax.rpc.FixedTransportChannelProvider;
import com.google.api.services.bigquery.model.QueryParameter;
import com.google.api.services.bigquery.model.QueryParameterType;
import com.google.cloud.bigquery.BigQuery;
import com.google.cloud.bigquery.BigQueryException;
import com.google.cloud.bigquery.ConnectionProperty;
import com.google.cloud.bigquery.Field;
import com.google.cloud.bigquery.FieldElementType;
import com.google.cloud.bigquery.FieldList;
import com.google.cloud.bigquery.Job;
import com.google.cloud.bigquery.JobId;
import com.google.cloud.bigquery.JobInfo;
import com.google.cloud.bigquery.JobStatistics.QueryStatistics;
import com.google.cloud.bigquery.JobStatistics.QueryStatistics.StatementType;
import com.google.cloud.bigquery.JobStatistics.ScriptStatistics;
import com.google.cloud.bigquery.QueryJobConfiguration;
import com.google.cloud.bigquery.QueryParameterValue;
import com.google.cloud.bigquery.Schema;
import com.google.cloud.bigquery.StandardSQLTypeName;
import com.google.cloud.bigquery.TableId;
import com.google.cloud.bigquery.TableResult;
import com.google.cloud.bigquery.exception.BigQueryJdbcException;
import com.google.cloud.bigquery.exception.BigQueryJdbcSqlFeatureNotSupportedException;
import com.google.cloud.bigquery.jdbc.BigQueryJdbcBulkInsertWriter.StreamValidation;
import com.google.cloud.bigquery.jdbc.BigQueryJdbcBulkInsertWriter.StreamValidationResult;
import com.google.cloud.bigquery.jdbc.WriteApiProtoEncoder.PreparedSchema;
import com.google.cloud.bigquery.jdbc.telemetry.v1.TelemetryManager;
import com.google.cloud.bigquery.storage.v1.AnnotationsProto;
import com.google.cloud.bigquery.storage.v1.AppendRowsRequest;
import com.google.cloud.bigquery.storage.v1.AppendRowsRequest.ProtoData;
import com.google.cloud.bigquery.storage.v1.AppendRowsResponse;
import com.google.cloud.bigquery.storage.v1.BatchCommitWriteStreamsRequest;
import com.google.cloud.bigquery.storage.v1.BatchCommitWriteStreamsResponse;
import com.google.cloud.bigquery.storage.v1.BigQueryWriteClient;
import com.google.cloud.bigquery.storage.v1.BigQueryWriteSettings;
import com.google.cloud.bigquery.storage.v1.CreateWriteStreamRequest;
import com.google.cloud.bigquery.storage.v1.FinalizeWriteStreamRequest;
import com.google.cloud.bigquery.storage.v1.FinalizeWriteStreamResponse;
import com.google.cloud.bigquery.storage.v1.ProtoRows;
import com.google.cloud.bigquery.storage.v1.StorageError;
import com.google.cloud.bigquery.storage.v1.StreamWriter;
import com.google.cloud.bigquery.storage.v1.TableFieldSchema;
import com.google.cloud.bigquery.storage.v1.TableSchema;
import com.google.cloud.bigquery.storage.v1.WriteStream;
import com.google.common.base.Strings;
import com.google.gson.JsonObject;
import com.google.protobuf.ByteString;
import com.google.protobuf.DescriptorProtos.FieldDescriptorProto;
import com.google.protobuf.DescriptorProtos.FileDescriptorProto;
import com.google.protobuf.Descriptors.Descriptor;
import com.google.protobuf.Descriptors.FileDescriptor;
import com.google.protobuf.DynamicMessage;
import com.google.protobuf.ExtensionRegistry;
import com.google.protobuf.Int64Value;
import com.google.protobuf.MessageLite;
import io.grpc.ManagedChannel;
import io.grpc.MethodDescriptor;
import io.grpc.Server;
import io.grpc.ServerServiceDefinition;
import io.grpc.netty.shaded.io.grpc.netty.NettyChannelBuilder;
import io.grpc.netty.shaded.io.grpc.netty.NettyServerBuilder;
import io.grpc.stub.ServerCalls;
import io.grpc.stub.StreamObserver;
import io.opentelemetry.api.OpenTelemetry;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.net.InetSocketAddress;
import java.nio.CharBuffer;
import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Time;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.StringJoiner;
import java.util.TimeZone;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Function;
import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.LogRecord;
import java.util.logging.Logger;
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
    List<ArrayList<BigQueryJdbcParameter>> oneInt =
        Collections.singletonList(singleRow(1, StandardSQLTypeName.INT64));
    try (BigQueryPreparedStatement stmt =
        prepareInsert(conn, schema, "INSERT INTO ds.t VALUES (?)")) {
      assertTrue(stmt.useWriteAPI(conn, oneInt));

      when(conn.isAutoCommitEnabled()).thenReturn(false);
      assertFalse(stmt.useWriteAPI(conn, oneInt));
      when(conn.isAutoCommitEnabled()).thenReturn(true);

      when(conn.isTransactionStarted()).thenReturn(true);
      assertFalse(stmt.useWriteAPI(conn, oneInt));
      when(conn.isTransactionStarted()).thenReturn(false);

      when(conn.isSessionEnabled()).thenReturn(true);
      assertFalse(stmt.useWriteAPI(conn, oneInt));
      when(conn.isSessionEnabled()).thenReturn(false);

      ConnectionProperty sessionProp =
          ConnectionProperty.newBuilder().setKey("session_id").setValue("sid-1").build();
      doReturn(
              new BigQueryConnection.SessionState(
                  sessionProp, Collections.singletonList(sessionProp), false))
          .when(conn)
          .getSessionStateSnapshot();
      assertFalse(stmt.useWriteAPI(conn, oneInt));
      doReturn(BigQueryConnection.SessionState.empty()).when(conn).getSessionStateSnapshot();
      assertTrue(stmt.useWriteAPI(conn, oneInt));
    }

    BigQueryConnection legacyConn = mockSwaConnection(mock(BigQuery.class));
    when(legacyConn.getQueryDialect()).thenReturn("BIG_QUERY");
    try (BigQueryPreparedStatement legacyStmt =
        prepareInsert(legacyConn, schema, "INSERT INTO ds.t VALUES (?)")) {
      assertFalse(legacyStmt.useWriteAPI(legacyConn, oneInt));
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
      doReturn(null).when(stmt).getStandardBatchJobConfiguration(anyString(), any(), any());
      doNothing().when(stmt).runQueryPreservingCancel(anyString(), any(), any());
      doReturn(-1L).when(stmt).getLargeUpdateCount();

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
              .anyMatch(r -> r.getMessage() != null && r.getMessage().contains("secret-value")));

      // Once session clears, the next at-threshold batch retries dry-run and populates
      // insertSchema.
      when(conn.isSessionEnabled()).thenReturn(false);
      Job retryJob = mock(Job.class);
      QueryStatistics stats =
          insertStats(Schema.of(Field.of("c", StandardSQLTypeName.STRING)), "p", "ds", "t");
      when(retryJob.getStatistics()).thenReturn(stats);
      doReturn(retryJob).when(bq).create(any(JobInfo.class));
      doReturn(false).when(stmt).useWriteAPI(any(), anyList());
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
    Schema schema = Schema.of(Field.of("c", StandardSQLTypeName.FLOAT64));
    BigQueryConnection conn = mockSwaConnection(mock(BigQuery.class));
    try (BigQueryPreparedStatement stmt =
        spy(prepareInsert(conn, schema, "INSERT INTO ds.t VALUES (?)"))) {
      doReturn(null).when(stmt).getStandardBatchJobConfiguration(anyString(), any(), any());
      doNothing().when(stmt).runQueryPreservingCancel(anyString(), any(), any());
      doReturn(-1L).when(stmt).getLargeUpdateCount();

      stmt.setDouble(1, Double.NaN);
      stmt.addBatch();
      assertFalse(
          stmt.useWriteAPI(
              conn, Collections.singletonList(singleRow(Double.NaN, StandardSQLTypeName.FLOAT64))));
      stmt.executeBatch();
      assertNotNull(stmt.insertSchema);

      assertTrue(
          stmt.useWriteAPI(
              conn, Collections.singletonList(singleRow(1.5d, StandardSQLTypeName.FLOAT64))));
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

  static Stream<Arguments> writeApiCompatibilityCases() {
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
        // Scalar temporal, BYTES, and JsonObject bindings are now supported by proto encoder.
        Arguments.of(
            StandardSQLTypeName.DATE, StandardSQLTypeName.DATE, Date.valueOf("2026-01-01"), true),
        Arguments.of(
            StandardSQLTypeName.TIME, StandardSQLTypeName.TIME, Time.valueOf("12:00:00"), true),
        Arguments.of(
            StandardSQLTypeName.TIMESTAMP,
            StandardSQLTypeName.TIMESTAMP,
            Timestamp.from(Instant.EPOCH),
            true),
        Arguments.of(StandardSQLTypeName.BYTES, StandardSQLTypeName.BYTES, new byte[] {1}, true),
        Arguments.of(StandardSQLTypeName.JSON, StandardSQLTypeName.JSON, json, true),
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
  @MethodSource("writeApiCompatibilityCases")
  public void testIsBatchCompatible(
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
        WriteApiProtoEncoder.isBatchCompatible(
            fields, Collections.singletonList(singleRow(value, paramType))));
  }

  @Test
  public void testIsBatchCompatible_rejectsRequiredNullRepeatedAndMalformedRows() {
    Field structField =
        Field.of("c", StandardSQLTypeName.STRUCT, Field.of("sub", StandardSQLTypeName.INT64));
    assertFalse(
        WriteApiProtoEncoder.isBatchCompatible(
            FieldList.of(structField),
            Collections.singletonList(singleRow(null, StandardSQLTypeName.STRUCT))));
    Field required =
        Field.newBuilder("c", StandardSQLTypeName.STRING).setMode(Field.Mode.REQUIRED).build();
    assertFalse(
        WriteApiProtoEncoder.isBatchCompatible(
            FieldList.of(required),
            Collections.singletonList(singleRow(null, StandardSQLTypeName.STRING))));

    Field repeated =
        Field.newBuilder("c", StandardSQLTypeName.INT64).setMode(Field.Mode.REPEATED).build();
    assertFalse(
        WriteApiProtoEncoder.isBatchCompatible(
            FieldList.of(repeated),
            Collections.singletonList(singleRow(1L, StandardSQLTypeName.INT64))));

    FieldList nullable = FieldList.of(Field.of("c", StandardSQLTypeName.INT64));
    assertFalse(
        WriteApiProtoEncoder.isBatchCompatible(
            FieldList.of(), Collections.singletonList(new ArrayList<>())));
    assertFalse(
        WriteApiProtoEncoder.isBatchCompatible(
            nullable, Collections.singletonList(new ArrayList<>())));
    assertFalse(
        WriteApiProtoEncoder.isBatchCompatible(
            nullable, Collections.singletonList(new ArrayList<>(Collections.singletonList(null)))));

    BigQueryJdbcParameter unbound = new BigQueryJdbcParameter();
    unbound.setIndex(1);
    assertFalse(
        WriteApiProtoEncoder.isBatchCompatible(
            nullable,
            Collections.singletonList(new ArrayList<>(Collections.singletonList(unbound)))));
  }

  @Test
  public void testStreamDecimalPrecisionOverflowFallsBackWithoutClearingSchema() throws Exception {
    Schema schema = Schema.of(Field.of("n", StandardSQLTypeName.NUMERIC));
    TableSchema narrowStream =
        TableSchema.newBuilder()
            .addFields(
                TableFieldSchema.newBuilder()
                    .setName("n")
                    .setType(TableFieldSchema.Type.NUMERIC)
                    .setMode(TableFieldSchema.Mode.NULLABLE)
                    .setPrecision(5)
                    .setScale(2)
                    .build())
            .build();
    BigQueryConnection conn = mockSwaConnection(mock(BigQuery.class));
    stubCommittingClient(conn);
    try (BigQueryPreparedStatement stmt =
            spy(prepareInsert(conn, schema, "INSERT INTO ds.t VALUES (?)"));
        MockedConstruction<BigQueryJdbcBulkInsertWriter> writers =
            mockWriterWithStreamSchemas(narrowStream, narrowStream)) {
      doReturn(null).when(stmt).getStandardBatchJobConfiguration(anyString(), any(), any());
      doNothing().when(stmt).runQueryPreservingCancel(anyString(), any(), any());
      doReturn(-1L).when(stmt).getLargeUpdateCount();

      stmt.setBigDecimal(1, new BigDecimal("1000.00"));
      stmt.addBatch();
      stmt.executeBatch();
      assertNotNull(stmt.insertSchema);
      verify(stmt, times(1)).runQueryPreservingCancel(anyString(), any(), any());

      stmt.setBigDecimal(1, new BigDecimal("999.99"));
      stmt.addBatch();
      assertArrayEquals(new int[] {1}, stmt.executeBatch());
      verify(writers.constructed().get(1), times(1)).append(any(), anyLong());
    }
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
      verify(stmt, never()).runQueryPreservingCancel(anyString(), any(), any());
    }

    Schema floatSchema = Schema.of(Field.of("c", StandardSQLTypeName.FLOAT64));
    BigQueryConnection floatConn = mockSwaConnection(mock(BigQuery.class));
    try (BigQueryPreparedStatement stmt =
        spy(prepareInsert(floatConn, floatSchema, "INSERT INTO ds.t VALUES (?)"))) {
      ArgumentCaptor<List<QueryParameterValue>> paramsCaptor = ArgumentCaptor.forClass(List.class);
      doReturn(null)
          .when(stmt)
          .getStandardBatchJobConfiguration(anyString(), paramsCaptor.capture(), any());
      doNothing().when(stmt).runQueryPreservingCancel(anyString(), any(), any());
      doReturn(-1L).when(stmt).getLargeUpdateCount();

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
      assertFalse(
          udfStmt.useWriteAPI(
              rejectConn, Collections.singletonList(singleRow("x", StandardSQLTypeName.STRING))));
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
          AtomicReference<PreparedSchema> preparedRef = new AtomicReference<>();
          when(writer.initialize(any(), any(), any(), any()))
              .thenAnswer(
                  inv -> {
                    Function<TableSchema, StreamValidation> validator = inv.getArgument(3);
                    StreamValidation validation = validator.apply(streamSchema);
                    preparedRef.set(validation.schema);
                    return validation.result;
                  });
          when(writer.getPreparedSchema()).thenAnswer(inv -> preparedRef.get());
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
      ArgumentCaptor<ProtoRows> payload = ArgumentCaptor.forClass(ProtoRows.class);
      verify(writers.constructed().get(0)).append(payload.capture(), anyLong());
      PreparedSchema prepared = writers.constructed().get(0).getPreparedSchema();
      DynamicMessage decoded =
          DynamicMessage.parseFrom(prepared.descriptor, payload.getValue().getSerializedRows(0));
      assertEquals(2.5d, decoded.getField(prepared.descriptor.findFieldByName("b")));
      assertEquals(7L, decoded.getField(prepared.descriptor.findFieldByName("a")));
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
      doReturn(null).when(stmt).getStandardBatchJobConfiguration(anyString(), any(), any());
      doNothing().when(stmt).runQueryPreservingCancel(anyString(), any(), any());
      doReturn(-1L).when(stmt).getLargeUpdateCount();

      for (int i = 0; i < 3; i++) {
        stmt.setInt(1, i);
        stmt.setDouble(2, 1.0d);
        stmt.addBatch();
        stmt.executeBatch();
      }
      verify(driftBq, times(2)).create(any(JobInfo.class));
      assertEquals(2, writers.constructed().size());
      verify(stmt, times(3)).runQueryPreservingCancel(anyString(), any(), any());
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
      doReturn(null).when(stmt).getStandardBatchJobConfiguration(anyString(), any(), any());
      doNothing().when(stmt).runQueryPreservingCancel(anyString(), any(), any());
      doReturn(-1L).when(stmt).getLargeUpdateCount();

      stmt.setString(1, null);
      stmt.addBatch();
      stmt.executeBatch();
      assertNotNull(stmt.insertSchema);
      verify(stmt, times(1)).runQueryPreservingCancel(anyString(), any(), any());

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
      doReturn(null).when(stmt).getStandardBatchJobConfiguration(anyString(), any(), any());
      doNothing().when(stmt).runQueryPreservingCancel(anyString(), any(), any());
      doReturn(-1L).when(stmt).getLargeUpdateCount();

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
      doReturn(null).when(stmt).getStandardBatchJobConfiguration(anyString(), any(), any());
      doNothing().when(stmt).runQueryPreservingCancel(anyString(), any(), any());
      doReturn(-1L).when(stmt).getLargeUpdateCount();
      stmt.setInt(1, 1);
      stmt.addBatch();
      stmt.executeBatch();
      assertNull(stmt.insertSchema);
      verify(writers.constructed().get(0), never()).append(any(), anyLong());
      verify(stmt, times(1)).runQueryPreservingCancel(anyString(), any(), any());
    }
  }

  @Test
  @ResourceLock(Resources.LOCALE)
  public void testStreamValidation_acceptsTurkishLocaleAndRejectsMalformedStream()
      throws Exception {
    Schema schema = Schema.of(Field.of("ID", StandardSQLTypeName.INT64));
    TableSchema upperIdStream =
        TableSchema.newBuilder()
            .addFields(WriteApiProtoEncoderTest.field("ID", TableFieldSchema.Type.INT64))
            .build();
    TableSchema lowerIdStream =
        TableSchema.newBuilder()
            .addFields(WriteApiProtoEncoderTest.field("id", TableFieldSchema.Type.INT64))
            .build();
    Locale prev = Locale.getDefault();
    try {
      Locale.setDefault(Locale.forLanguageTag("tr-TR"));
      // Proto encoder pre-lowercases with Locale.ROOT, so ID/id both succeed under tr-TR.
      for (TableSchema okStream : new TableSchema[] {upperIdStream, lowerIdStream}) {
        BigQueryConnection okConn = mockSwaConnection(mock(BigQuery.class));
        stubCommittingClient(okConn);
        try (BigQueryPreparedStatement stmt =
                prepareInsert(okConn, schema, "INSERT INTO ds.t VALUES (?)");
            MockedConstruction<BigQueryJdbcBulkInsertWriter> writers =
                mockWriterWithStreamSchemas(okStream)) {
          stmt.setInt(1, 7);
          stmt.addBatch();
          assertArrayEquals(new int[] {1}, stmt.executeBatch());
          verify(writers.constructed().get(0), times(1)).append(any(), anyLong());
        }
      }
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
      doReturn(null).when(stmt).getStandardBatchJobConfiguration(anyString(), any(), any());
      doNothing().when(stmt).runQueryPreservingCancel(anyString(), any(), any());
      doReturn(-1L).when(stmt).getLargeUpdateCount();
      doReturn(false).when(stmt).useWriteAPI(any(), anyList());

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
      doReturn(stats)
          .when(stmt)
          .describePositionalParameterQuery(eq("INSERT INTO ds.t VALUES (?)"), any());

      stmt.setInt(1, 2);
      stmt.addBatch();
      stmt.clearParameters();
      stmt.executeBatch();
      assertNotNull(stmt.insertSchema);
      assertEquals("FLOAT64", stmt.getParameterMetaData().getParameterTypeName(1));
      verify(stmt, times(2))
          .describePositionalParameterQuery(eq("INSERT INTO ds.t VALUES (?)"), any());
    }
  }

  private static void clearBatchWithoutThrows(BigQueryStatement stmt) {
    stmt.clearBatch();
  }

  @Test
  public void testBatchQueueLifecycleAndValidationAndRedaction() throws Exception {
    BigQueryConnection conn = mockSwaConnection(mock(BigQuery.class));
    when(conn.isEnableWriteAPI()).thenReturn(false);
    try (BigQueryPreparedStatement stmt =
        spy(new BigQueryPreparedStatement(conn, "INSERT INTO ds.t VALUES (?, ?)", true))) {
      doReturn(null).when(stmt).getStandardBatchJobConfiguration(anyString(), any(), any());
      doNothing().when(stmt).runQueryPreservingCancel(anyString(), any(), any());
      doReturn(-1L).when(stmt).getLargeUpdateCount();

      // Skip slot 1 so deepCopyParameterList preserves a null slot -> rejected, queue cleared.
      stmt.setString(2, "top-secret-val");
      stmt.addBatch();
      assertThrows(BigQueryJdbcException.class, stmt::executeBatch);
      assertArrayEquals(new int[0], stmt.executeBatch());

      // Redaction at FINEST and in BigQueryJdbcParameter.toString().
      String paramText = stmt.parameterHandler.parametersList.get(1).toString();
      assertTrue(paramText.contains("hasValue=true"));
      assertFalse(paramText.contains("top-secret-val"));
      assertFalse(
          capturedLogs.stream()
              .anyMatch(r -> r.getMessage() != null && r.getMessage().contains("top-secret-val")));

      // clearBatch() drops queued rows without throwing or clearing current bindings.
      stmt.setInt(1, 10);
      stmt.addBatch();
      clearBatchWithoutThrows(stmt);
      assertArrayEquals(new int[0], stmt.executeBatch());
      assertEquals(10, stmt.parameterHandler.getParameter(1));

      // clearParameters() leaves slot unbound -> rejected on executeBatch.
      stmt.clearParameters();
      stmt.addBatch();
      assertThrows(BigQueryJdbcException.class, stmt::executeBatch);

      // addBatch() after close() throws SQLException.
      stmt.setInt(1, 1);
      stmt.setString(2, "x");
      stmt.addBatch();
      stmt.close();
      assertThrows(SQLException.class, stmt::addBatch);
    }

    // Named, OUT, and INOUT (registerOutParameter followed by setInt/setNull) rejected in batch.
    try (BigQueryCallableStatement cs = new BigQueryCallableStatement(conn, "CALL p(?)");
        BigQueryCallableStatement csInOut = new BigQueryCallableStatement(conn, "CALL p(?)")) {
      cs.setString("p1", "v");
      cs.addBatch();
      assertThrows(BigQueryJdbcSqlFeatureNotSupportedException.class, cs::executeBatch);

      cs.registerOutParameter(1, Types.INTEGER);
      cs.addBatch();
      assertThrows(BigQueryJdbcSqlFeatureNotSupportedException.class, cs::executeBatch);

      csInOut.registerOutParameter(1, Types.INTEGER);
      csInOut.setInt(1, 42);
      csInOut.addBatch();
      assertThrows(BigQueryJdbcSqlFeatureNotSupportedException.class, csInOut::executeBatch);

      csInOut.setNull(1, Types.INTEGER);
      csInOut.addBatch();
      assertThrows(BigQueryJdbcSqlFeatureNotSupportedException.class, csInOut::executeBatch);
    }
  }

  @Test
  public void testParameterCopySnapshotsMutableValues() {
    byte[] bytes = {1, 2, 3};
    Timestamp ts = new Timestamp(-1000L);
    ts.setNanos(123_456_789);
    Date sqlDate = new Date(86_400_000L);
    Time sqlTime = new Time(3_600_000L);
    java.util.Date utilDate = new java.util.Date(12_345L);
    JsonObject json = new JsonObject();
    json.addProperty("k", "orig");
    AtomicInteger atomicNum = new AtomicInteger(1);
    json.addProperty("n", atomicNum);
    BigDecimal sharedDecimal = new BigDecimal("12.34");

    List<BigQueryJdbcParameter> origs =
        Arrays.asList(
            singleRow(bytes, StandardSQLTypeName.BYTES).get(0),
            singleRow(ts, StandardSQLTypeName.TIMESTAMP).get(0),
            singleRow(sqlDate, StandardSQLTypeName.DATE).get(0),
            singleRow(sqlTime, StandardSQLTypeName.TIME).get(0),
            singleRow(utilDate, StandardSQLTypeName.DATE).get(0),
            singleRow(json, StandardSQLTypeName.JSON).get(0),
            singleRow(json, StandardSQLTypeName.STRING).get(0),
            singleRow(bytes, StandardSQLTypeName.BYTES).get(0),
            singleRow(sharedDecimal, StandardSQLTypeName.STRING).get(0),
            singleRow(sharedDecimal, StandardSQLTypeName.NUMERIC).get(0));
    List<BigQueryJdbcParameter> copies = BigQueryJdbcParameter.copyAll(origs);

    bytes[0] = 99;
    ts.setTime(9_999L);
    sqlDate.setTime(0L);
    sqlTime.setTime(0L);
    utilDate.setTime(0L);
    json.addProperty("k", "mutated");
    atomicNum.set(2);

    assertEquals((byte) 1, ((byte[]) copies.get(0).getValue())[0]);
    assertNotSame(bytes, copies.get(0).getValue());
    assertSame(copies.get(0).getValue(), copies.get(7).getValue());
    Timestamp tsCopy = (Timestamp) copies.get(1).getValue();
    assertEquals(123_456_789, tsCopy.getNanos());
    assertEquals(-877L, tsCopy.getTime());
    assertEquals(86_400_000L, ((Date) copies.get(2).getValue()).getTime());
    assertEquals(3_600_000L, ((Time) copies.get(3).getValue()).getTime());
    assertEquals(java.util.Date.class, copies.get(4).getValue().getClass());
    assertEquals(12_345L, ((java.util.Date) copies.get(4).getValue()).getTime());
    assertEquals("{\"k\":\"orig\",\"n\":1}", copies.get(5).getValue());
    assertFalse(copies.get(6).getValue() instanceof String);
    assertEquals("{\"k\":\"orig\",\"n\":1}", copies.get(6).getValue().toString());
    assertFalse(copies.get(8).getValue() instanceof String);
    assertSame(sharedDecimal, copies.get(9).getValue());
  }

  @Test
  @SuppressWarnings("unchecked")
  public void testUntypedNullProvenanceAndRetryRefresh() throws Exception {
    // 1. Inferred type beats stale mismatched setter; without inference, last bound type wins.
    BigQueryParameterHandler handler = new BigQueryParameterHandler(2);
    handler.setInferredParameterType(1, StandardSQLTypeName.INT64);
    handler.setParameter(1, "stale", String.class);
    handler.setNullParameter(1, null);
    assertEquals(StandardSQLTypeName.INT64, handler.getSqlType(1));

    handler.setParameter(2, 5, Integer.class);
    handler.setNullParameter(2, null);
    assertEquals(StandardSQLTypeName.INT64, handler.getSqlType(2));

    // 2. Retry dry-run refreshes queued + current untyped nulls, leaving explicit VARCHAR intact.
    BigQuery bq = mock(BigQuery.class);
    when(bq.create(any(JobInfo.class))).thenThrow(new BigQueryException(503, "transient"));
    BigQueryConnection conn = mockSwaConnection(bq);
    try (BigQueryPreparedStatement stmt =
        spy(new BigQueryPreparedStatement(conn, "INSERT INTO ds.t VALUES (?, ?)", false))) {
      ArgumentCaptor<List<QueryParameterValue>> paramsCaptor = ArgumentCaptor.forClass(List.class);
      doReturn(null)
          .when(stmt)
          .getStandardBatchJobConfiguration(anyString(), paramsCaptor.capture(), any());
      doNothing().when(stmt).runQueryPreservingCancel(anyString(), any(), any());
      doReturn(-1L).when(stmt).getLargeUpdateCount();

      stmt.setObject(1, null);
      stmt.setNull(2, Types.VARCHAR);
      stmt.addBatch();

      QueryStatistics stats =
          insertStats(
              Schema.of(
                  Field.of("d", StandardSQLTypeName.DATE), Field.of("s", StandardSQLTypeName.DATE)),
              "p",
              "ds",
              "t");
      QueryParameter dateQp =
          new QueryParameter().setParameterType(new QueryParameterType().setType("DATE"));
      when(stats.getQueryParameters()).thenReturn(Arrays.asList(dateQp, dateQp));
      doReturn(stats)
          .when(stmt)
          .describePositionalParameterQuery(eq("INSERT INTO ds.t VALUES (?, ?)"), any());
      doReturn(false).when(stmt).useWriteAPI(any(), anyList());

      stmt.executeBatch();
      assertEquals(StandardSQLTypeName.DATE, paramsCaptor.getValue().get(0).getType());
      assertEquals(StandardSQLTypeName.STRING, paramsCaptor.getValue().get(1).getType());
      assertEquals(StandardSQLTypeName.DATE, stmt.parameterHandler.getSqlType(1));
      assertEquals(StandardSQLTypeName.STRING, stmt.parameterHandler.getSqlType(2));
    }
  }

  @Test
  public void testSqlBatch_rejectsResultSetsHandlesSurplusCountsAndMidChunkCancel()
      throws Exception {
    BigQueryConnection conn = mockSwaConnection(mock(BigQuery.class));
    when(conn.isEnableWriteAPI()).thenReturn(false);

    // Dry-run SELECT rejected before runQuery.
    try (BigQueryPreparedStatement stmt =
        spy(new BigQueryPreparedStatement(conn, "SELECT ?", true))) {
      stmt.resultSchema = Schema.of(Field.of("c", StandardSQLTypeName.INT64));
      stmt.setInt(1, 1);
      stmt.addBatch();
      BigQueryJdbcException ex = assertThrows(BigQueryJdbcException.class, stmt::executeBatch);
      assertEquals("Batch command cannot return a result set.", ex.getMessage());
      verify(stmt, never()).runQueryPreservingCancel(anyString(), any(), any());
    }

    // Surplus counts yield SUCCESS_NO_INFO; trailing ResultSet after surplus count is closed &
    // rejected.
    try (BigQueryPreparedStatement stmt =
        spy(new BigQueryPreparedStatement(conn, "INSERT INTO ds.t VALUES (?)", true))) {
      doReturn(null).when(stmt).getStandardBatchJobConfiguration(anyString(), any(), any());
      doNothing().when(stmt).runQueryPreservingCancel(anyString(), any(), any());
      doReturn(1L, 1L, -1L).when(stmt).getLargeUpdateCount();
      doReturn(false).when(stmt).getMoreResults();
      stmt.setInt(1, 1);
      stmt.addBatch();
      assertArrayEquals(new int[] {Statement.SUCCESS_NO_INFO}, stmt.executeBatch());

      // Short counts (0 < consumed < rowCount) also yield SUCCESS_NO_INFO for the whole chunk.
      doReturn(1L, -1L).when(stmt).getLargeUpdateCount();
      stmt.addBatch();
      stmt.addBatch();
      assertArrayEquals(
          new int[] {Statement.SUCCESS_NO_INFO, Statement.SUCCESS_NO_INFO}, stmt.executeBatch());

      ResultSet rs = mock(ResultSet.class);
      doReturn(1L, 1L, -1L).when(stmt).getLargeUpdateCount();
      doReturn(false)
          .doAnswer(
              inv -> {
                stmt.currentResultSet = rs;
                return true;
              })
          .when(stmt)
          .getMoreResults();
      stmt.addBatch();
      BigQueryJdbcException ex = assertThrows(BigQueryJdbcException.class, stmt::executeBatch);
      assertTrue(ex.getMessage().startsWith("Batch command returned a result set (first 0 of 1"));
      assertTrue(ex.getMessage().contains("unless a transaction is active"));
      verify(rs, times(1)).close();
      assertNull(stmt.currentResultSet);

      // Concurrent real cancel() during real processQueryResponse publication closes the
      // ResultSet exactly once and never leaves it published, and concurrent cancel() while
      // advancing getNextJob() returns null without IndexOutOfBoundsException.
      BigQueryJsonResultSet canceledRs = mock(BigQueryJsonResultSet.class);
      TableResult tableResult = mock(TableResult.class);
      doReturn(canceledRs).when(stmt).processJsonResultSet(any(), any());
      doReturn(1L, 1L, -1L).when(stmt).getLargeUpdateCount();
      ExecutorService executor = Executors.newSingleThreadExecutor();
      Future<?> cancelFuture = null;
      try {
        CountDownLatch inPublish = new CountDownLatch(1);
        CountDownLatch cancelDone = new CountDownLatch(1);
        cancelFuture =
            executor.submit(
                () -> {
                  assertTrue(inPublish.await(5, TimeUnit.SECONDS));
                  stmt.cancel();
                  cancelDone.countDown();
                  return null;
                });
        doAnswer(
                inv -> {
                  inPublish.countDown();
                  assertTrue(cancelDone.await(5, TimeUnit.SECONDS));
                  stmt.processQueryResponse("SELECT 1", tableResult, null);
                  return false;
                })
            .when(stmt)
            .getMoreResults();
        stmt.addBatch();
        clearInvocations(stmt);
        BigQueryJdbcException cancelEx =
            assertThrows(BigQueryJdbcException.class, stmt::executeBatch);
        assertTrue(
            cancelEx.getMessage().contains("Query was cancelled while reading batch results"));
        assertTrue(cancelEx.getMessage().contains("unless a transaction is active"));
        cancelFuture.get(5, TimeUnit.SECONDS);
        verify(stmt, times(1)).getMoreResults();
        verify(canceledRs, times(1)).close();
        assertNull(stmt.currentResultSet);

        // Concurrent cancel() while getNextJob() inspects an EXPRESSION child job returns null.
        Job exprJob = mock(Job.class);
        Job tailJob = mock(Job.class);
        QueryStatistics exprStats = mock(QueryStatistics.class);
        ScriptStatistics exprScript = mock(ScriptStatistics.class);
        when(exprJob.getStatistics()).thenReturn(exprStats);
        when(exprStats.getScriptStatistics()).thenReturn(exprScript);
        when(exprScript.getEvaluationKind())
            .thenAnswer(
                inv -> {
                  stmt.cancel();
                  return "EXPRESSION";
                });
        synchronized (stmt.cancelLock) {
          stmt.isCanceled = false;
          stmt.parentJobId =
              new BigQueryStatement.JobIdWrapper(
                  JobId.of("p", "parent"),
                  tableResult,
                  new ArrayList<>(Arrays.asList(exprJob, tailJob)));
          stmt.currentJobIdIndex = -1;
        }
        assertNull(stmt.getNextJob());
        assertFalse(stmt.hasMoreResults());

        // Real getMoreResults() returns false when cancel() fires during processQueryResponse().
        Job selectJob = mock(Job.class);
        QueryStatistics selectStats = mock(QueryStatistics.class);
        ScriptStatistics selectScript = mock(ScriptStatistics.class);
        when(selectScript.getEvaluationKind()).thenReturn("STATEMENT");
        when(selectStats.getScriptStatistics()).thenReturn(selectScript);
        when(selectStats.getStatementType()).thenReturn(StatementType.SELECT);
        when(selectJob.getStatistics()).thenReturn(selectStats);
        when(selectJob.getConfiguration()).thenReturn(QueryJobConfiguration.of("SELECT 1"));
        when(selectJob.getQueryResults(any())).thenReturn(tableResult);
        BigQueryJsonResultSet canceledRs2 = mock(BigQueryJsonResultSet.class);
        doAnswer(
                inv -> {
                  stmt.cancel();
                  return canceledRs2;
                })
            .when(stmt)
            .processJsonResultSet(any(), any());
        doCallRealMethod().when(stmt).getMoreResults();
        synchronized (stmt.cancelLock) {
          stmt.isCanceled = false;
          stmt.parentJobId =
              new BigQueryStatement.JobIdWrapper(
                  JobId.of("p", "parent2"),
                  tableResult,
                  new ArrayList<>(Collections.singletonList(selectJob)));
          stmt.currentJobIdIndex = -1;
        }
        assertFalse(stmt.getMoreResults());
        assertNull(stmt.getResultSet());
        verify(canceledRs2, times(1)).close();

        // Concurrent cancel() during executeQuery() reports cancellation instead of returning null.
        when(conn.getTracer()).thenReturn(OpenTelemetry.noop().getTracer("test"));
        synchronized (stmt.cancelLock) {
          stmt.isCanceled = false;
        }
        doAnswer(
                inv -> {
                  stmt.currentResultSet = mock(ResultSet.class);
                  stmt.cancel();
                  return null;
                })
            .when(stmt)
            .runQuery(anyString(), any());
        BigQueryJdbcException queryCancelEx =
            assertThrows(BigQueryJdbcException.class, () -> stmt.executeQuery("SELECT 1"));
        assertEquals("Query was cancelled.", queryCancelEx.getMessage());

        // Concurrent cancel() during plain Statement.executeBatch() throws instead of [count, 0].
        try (BigQueryStatement plain = spy(new BigQueryStatement(conn))) {
          doReturn(BigQueryStatement.SqlType.DML).when(plain).getQueryType(any(), any());
          plain.addBatch("INSERT INTO ds.t VALUES (1)");
          plain.addBatch("INSERT INTO ds.t VALUES (2)");
          doAnswer(
                  inv -> {
                    plain.setUpdateCount(1L);
                    return null;
                  })
              .when(plain)
              .runQuery(anyString(), any());
          doAnswer(
                  inv -> {
                    plain.cancel();
                    return false;
                  })
              .when(plain)
              .getMoreResults();
          BigQueryJdbcException batchCancelEx =
              assertThrows(BigQueryJdbcException.class, plain::executeBatch);
          assertEquals("Query was cancelled.", batchCancelEx.getMessage());
        }
      } finally {
        if (cancelFuture != null) {
          cancelFuture.cancel(true);
        }
        executor.shutdownNow();
      }
    }

    // Real getMoreResults() exhausting chunk 1 preserves isCanceled so chunk 2 is never submitted.
    String wide = Strings.repeat("a", 5_000_000);
    try (BigQueryPreparedStatement stmt =
        spy(new BigQueryPreparedStatement(conn, "INSERT INTO ds.t VALUES (?)", true))) {
      doReturn(null).when(stmt).getStandardBatchJobConfiguration(anyString(), any(), any());
      doNothing().when(stmt).runQueryPreservingCancel(anyString(), any(), any());
      doAnswer(
              inv -> {
                stmt.isCanceled = true;
                return 1L;
              })
          .doCallRealMethod()
          .when(stmt)
          .getLargeUpdateCount();
      stmt.setString(1, wide);
      stmt.addBatch();
      stmt.setString(1, wide);
      stmt.addBatch();
      BigQueryJdbcException ex = assertThrows(BigQueryJdbcException.class, stmt::executeBatch);
      assertTrue(ex.getMessage().contains("first 0 of 2 rows"));
      verify(stmt, times(1)).runQueryPreservingCancel(anyString(), any(), any());
    }
  }

  @Test
  @SuppressWarnings("unchecked")
  public void testBatchSnapshotsMutableTextAndRejectsInferredRangeNull() throws Exception {
    BigQueryConnection conn = mockSwaConnection(mock(BigQuery.class));
    when(conn.isEnableWriteAPI()).thenReturn(false);
    try (BigQueryPreparedStatement stmt =
        spy(new BigQueryPreparedStatement(conn, "INSERT INTO ds.t VALUES (?, ?, ?, ?)", true))) {
      ArgumentCaptor<List<QueryParameterValue>> paramsCaptor = ArgumentCaptor.forClass(List.class);
      doReturn(null)
          .when(stmt)
          .getStandardBatchJobConfiguration(anyString(), paramsCaptor.capture(), any());
      doNothing().when(stmt).runQueryPreservingCancel(anyString(), any(), any());
      doReturn(-1L).when(stmt).getLargeUpdateCount();

      StringBuilder sb = new StringBuilder("A");
      StringBuffer sbuf = new StringBuffer("X");
      CharBuffer cbuf = CharBuffer.wrap(new char[] {'C'});
      StringJoiner joiner = new StringJoiner(",").add("A");
      stmt.setObject(1, sb, Types.VARCHAR);
      stmt.setObject(2, sbuf, Types.VARCHAR);
      stmt.setObject(3, cbuf, Types.VARCHAR);
      stmt.setObject(4, joiner, Types.VARCHAR);
      stmt.addBatch();
      sb.setCharAt(0, 'B');
      sbuf.setCharAt(0, 'Y');
      cbuf.put(0, 'D');
      joiner.add("B");
      stmt.setObject(1, sb, Types.VARCHAR);
      stmt.setObject(2, sbuf, Types.VARCHAR);
      stmt.setObject(3, cbuf, Types.VARCHAR);
      stmt.setObject(4, joiner, Types.VARCHAR);
      stmt.addBatch();
      stmt.executeBatch();
      assertEquals("A", paramsCaptor.getValue().get(0).getValue());
      assertEquals("X", paramsCaptor.getValue().get(1).getValue());
      assertEquals("C", paramsCaptor.getValue().get(2).getValue());
      assertEquals("A", paramsCaptor.getValue().get(3).getValue());
      assertEquals("B", paramsCaptor.getValue().get(4).getValue());
      assertEquals("Y", paramsCaptor.getValue().get(5).getValue());
      assertEquals("D", paramsCaptor.getValue().get(6).getValue());
      assertEquals("A,B", paramsCaptor.getValue().get(7).getValue());
    }

    // Retry dry-run inferring RANGE on an untyped null is rejected before chunk 1 submission.
    BigQuery bq = mock(BigQuery.class);
    when(bq.create(any(JobInfo.class))).thenThrow(new BigQueryException(503, "transient"));
    BigQueryConnection rangeConn = mockSwaConnection(bq);
    try (BigQueryPreparedStatement stmt =
        spy(new BigQueryPreparedStatement(rangeConn, "INSERT INTO ds.t VALUES (?)", false))) {
      stmt.setObject(1, null);
      stmt.addBatch();
      QueryParameter rangeQp =
          new QueryParameter().setParameterType(new QueryParameterType().setType("RANGE"));
      QueryStatistics stats =
          insertStats(
              Schema.of(
                  Field.newBuilder("r", StandardSQLTypeName.RANGE)
                      .setRangeElementType(FieldElementType.newBuilder().setType("DATE").build())
                      .build()),
              "p",
              "ds",
              "t");
      when(stats.getQueryParameters()).thenReturn(Collections.singletonList(rangeQp));
      doReturn(stats)
          .when(stmt)
          .describePositionalParameterQuery(eq("INSERT INTO ds.t VALUES (?)"), any());
      doNothing().when(stmt).runQueryPreservingCancel(anyString(), any(), any());
      BigQueryJdbcException ex = assertThrows(BigQueryJdbcException.class, stmt::executeBatch);
      assertTrue(ex.getMessage().contains("RANGE"));
      verify(stmt, never()).runQueryPreservingCancel(anyString(), any(), any());
    }
  }

  @Test
  public void testWriteApi_invalidAppendCountDefaultsTo1000AndRowCountMismatchAbortsCommit()
      throws Exception {
    Schema schema = Schema.of(Field.of("c", StandardSQLTypeName.INT64));
    BigQueryWriteClient client = committingClient();
    BigQueryConnection conn = mockSwaConnection(mock(BigQuery.class));
    when(conn.getWriteAPIAppendRowCount()).thenReturn(0);
    when(conn.getBigQueryWriteClient()).thenReturn(client);
    try (BigQueryPreparedStatement stmt =
            prepareInsert(conn, schema, "INSERT INTO ds.t VALUES (?)");
        MockedConstruction<BigQueryJdbcBulkInsertWriter> writers =
            mockConstruction(
                BigQueryJdbcBulkInsertWriter.class,
                (writer, ctx) -> {
                  when(writer.initialize(any(), any(), any(), any()))
                      .thenReturn(StreamValidationResult.COMPATIBLE);
                  when(writer.getPreparedSchema())
                      .thenReturn(WriteApiProtoEncoderTest.singleIntPreparedSchema("c"));
                  when(writer.getStreamName())
                      .thenReturn("projects/p/datasets/ds/tables/t/streams/s1");
                  when(writer.cleanup(any())).thenReturn(1000L);
                })) {
      capturedLogs.clear();
      for (int i = 0; i < 1001; i++) {
        stmt.setInt(1, i);
        stmt.addBatch();
      }
      BigQueryJdbcException ex = assertThrows(BigQueryJdbcException.class, stmt::executeBatch);
      assertTrue(ex.getMessage().contains("1000") && ex.getMessage().contains("1001"));
      assertTrue(assertLogContains("Invalid SWA_AppendRowCount (0)"));
      ArgumentCaptor<ProtoRows> payloads = ArgumentCaptor.forClass(ProtoRows.class);
      ArgumentCaptor<Long> offsets = ArgumentCaptor.forClass(Long.class);
      verify(writers.constructed().get(0), times(2)).append(payloads.capture(), offsets.capture());
      assertEquals(1000, payloads.getAllValues().get(0).getSerializedRowsCount());
      assertEquals(1, payloads.getAllValues().get(1).getSerializedRowsCount());
      assertEquals(Arrays.asList(0L, 1000L), offsets.getAllValues());
      verify(client, never()).batchCommitWriteStreams(any(BatchCommitWriteStreamsRequest.class));
      verify(writers.constructed().get(0)).closeQuietly(ex);
    }
  }

  @Test
  public void testWriteApi_cancelDuringCleanupInterruptRestorationAndReuse() throws Exception {
    Schema schema = Schema.of(Field.of("c", StandardSQLTypeName.INT64));
    BigQueryWriteClient cancelClient = committingClient();
    BigQueryConnection cancelConn = mockSwaConnection(mock(BigQuery.class));
    when(cancelConn.getBigQueryWriteClient()).thenReturn(cancelClient);
    BigQueryPreparedStatement[] holder = new BigQueryPreparedStatement[1];
    try (BigQueryPreparedStatement stmt =
            prepareInsert(cancelConn, schema, "INSERT INTO ds.t VALUES (?)");
        MockedConstruction<BigQueryJdbcBulkInsertWriter> writers =
            mockConstruction(
                BigQueryJdbcBulkInsertWriter.class,
                (writer, ctx) -> {
                  when(writer.initialize(any(), any(), any(), any()))
                      .thenReturn(StreamValidationResult.COMPATIBLE);
                  when(writer.getPreparedSchema())
                      .thenReturn(WriteApiProtoEncoderTest.singleIntPreparedSchema("c"));
                  when(writer.getStreamName())
                      .thenReturn("projects/p/datasets/ds/tables/t/streams/s" + ctx.getCount());
                  doAnswer(
                          inv -> {
                            assertFalse(Thread.holdsLock(holder[0].cancelLock));
                            return null;
                          })
                      .when(writer)
                      .cancel();
                  doAnswer(
                          inv -> {
                            // Model ConnectionWorker#close() clearing the thread's interrupt flag.
                            Thread.interrupted();
                            return null;
                          })
                      .when(writer)
                      .closeQuietly(any());
                  when(writer.cleanup(any()))
                      .thenAnswer(
                          inv -> {
                            if (ctx.getCount() == 1) {
                              holder[0].cancel();
                              // Empty batch leaves isCanceled true; a non-empty replacement resets
                              // it so writer identity alone blocks committing s1.
                              assertArrayEquals(new int[0], holder[0].executeBatch());
                              holder[0].setInt(1, 99);
                              holder[0].addBatch();
                              assertArrayEquals(new int[] {1}, holder[0].executeBatch());
                              return 1L;
                            }
                            if (ctx.getCount() == 3) {
                              throw new InterruptedException("interrupted cleanup");
                            }
                            return 1L;
                          });
                })) {
      holder[0] = stmt;
      stmt.setInt(1, 1);
      stmt.addBatch();
      BigQueryJdbcException cancelEx =
          assertThrows(BigQueryJdbcException.class, stmt::executeBatch);
      assertTrue(cancelEx.getMessage().contains("Query was cancelled."));
      verify(writers.constructed().get(0), times(1)).cancel();
      ArgumentCaptor<BatchCommitWriteStreamsRequest> commitCaptor =
          ArgumentCaptor.forClass(BatchCommitWriteStreamsRequest.class);
      verify(cancelClient, times(1)).batchCommitWriteStreams(commitCaptor.capture());
      assertEquals(
          Collections.singletonList("projects/p/datasets/ds/tables/t/streams/s2"),
          commitCaptor.getValue().getWriteStreamsList());

      // Interrupt flag is restored after closeQuietly() runs (even when teardown clears it).
      stmt.setInt(1, 2);
      stmt.addBatch();
      try {
        BigQueryJdbcException intEx = assertThrows(BigQueryJdbcException.class, stmt::executeBatch);
        assertTrue(Thread.currentThread().isInterrupted());
        assertTrue(intEx.getCause() instanceof InterruptedException);
      } finally {
        Thread.interrupted();
      }

      // Subsequent batch succeeds cleanly without canceling its writer.
      stmt.setInt(1, 3);
      stmt.addBatch();
      assertArrayEquals(new int[] {1}, stmt.executeBatch());
      verify(writers.constructed().get(3), never()).cancel();
    }
  }

  @Test
  public void testWriteApi_commitErrorIncludesCodeAndEntityAndOmitsMessage() throws Exception {
    Schema schema = Schema.of(Field.of("c", StandardSQLTypeName.INT64));
    TableSchema streamSchema =
        TableSchema.newBuilder()
            .addFields(
                streamField("c", TableFieldSchema.Type.INT64, TableFieldSchema.Mode.NULLABLE))
            .build();
    BigQueryWriteClient errClient =
        mock(BigQueryWriteClient.class, withSettings().withoutAnnotations());
    BatchCommitWriteStreamsResponse errResp =
        BatchCommitWriteStreamsResponse.newBuilder()
            .addStreamErrors(
                StorageError.newBuilder()
                    .setCode(StorageError.StorageErrorCode.INVALID_STREAM_STATE)
                    .setEntity("projects/p/datasets/ds/tables/t/streams/s-bad")
                    .setErrorMessage("SECRET_COMMIT_DETAIL")
                    .build())
            .build();
    when(errClient.batchCommitWriteStreams(any(BatchCommitWriteStreamsRequest.class)))
        .thenReturn(errResp);
    BigQueryConnection errConn = mockSwaConnection(mock(BigQuery.class));
    when(errConn.getBigQueryWriteClient()).thenReturn(errClient);
    try (BigQueryPreparedStatement stmt =
            prepareInsert(errConn, schema, "INSERT INTO ds.t VALUES (?)");
        MockedConstruction<BigQueryJdbcBulkInsertWriter> unused =
            mockWriterWithStreamSchemas(streamSchema)) {
      stmt.setInt(1, 1);
      stmt.addBatch();
      BigQueryJdbcException commitEx =
          assertThrows(BigQueryJdbcException.class, stmt::executeBatch);
      assertTrue(commitEx.getMessage().contains("INVALID_STREAM_STATE"));
      assertTrue(commitEx.getMessage().contains("streams/s-bad"));
      assertFalse(commitEx.getMessage().contains("SECRET_COMMIT_DETAIL"));
    }
  }

  @Test
  public void testExecuteBatch_betweenChunkCancelReportsPriorCommittedCount() throws Exception {
    BigQueryConnection sqlConn = mockSwaConnection(mock(BigQuery.class));
    when(sqlConn.isEnableWriteAPI()).thenReturn(false);
    String wide = Strings.repeat("x", 5_000_000);
    try (BigQueryPreparedStatement stmt =
        spy(new BigQueryPreparedStatement(sqlConn, "INSERT INTO ds.t VALUES (?)", true))) {
      doReturn(null).when(stmt).getStandardBatchJobConfiguration(anyString(), any(), any());
      doNothing().when(stmt).runQueryPreservingCancel(anyString(), any(), any());
      doReturn(1L, 1L, -1L).when(stmt).getLargeUpdateCount();
      doReturn(false).when(stmt).getMoreResults();
      Logger psLogger = BigQueryJdbcRootLogger.getRootLogger();
      Handler betweenChunkCanceler =
          new Handler() {
            @Override
            public void publish(LogRecord record) {
              if (record.getMessage() != null
                  && record.getMessage().contains("produced 2 update counts")) {
                stmt.isCanceled = true;
              }
            }

            @Override
            public void flush() {}

            @Override
            public void close() {}
          };
      psLogger.addHandler(betweenChunkCanceler);
      try {
        stmt.setString(1, wide);
        stmt.addBatch();
        stmt.setString(1, wide);
        stmt.addBatch();
        BigQueryJdbcException midEx = assertThrows(BigQueryJdbcException.class, stmt::executeBatch);
        assertTrue(
            midEx
                .getMessage()
                .contains("first 1 of 2 rows in prior chunks were already committed"));
        verify(stmt, times(1)).runQueryPreservingCancel(anyString(), any(), any());
      } finally {
        psLogger.removeHandler(betweenChunkCanceler);
      }
    }
  }

  @Test
  public void testExecuteBatch_cancelDuringInitializeBlocksFallbackAndCommit() throws Exception {
    Schema schema = Schema.of(Field.of("c", StandardSQLTypeName.INT64));
    BigQueryConnection rejConn = mockSwaConnection(mock(BigQuery.class));
    BigQueryWriteClient client = committingClient();
    when(rejConn.getBigQueryWriteClient()).thenReturn(client);
    try (BigQueryPreparedStatement stmt =
            spy(prepareInsert(rejConn, schema, "INSERT INTO ds.t VALUES (?)"));
        MockedConstruction<BigQueryJdbcBulkInsertWriter> unused =
            mockConstruction(
                BigQueryJdbcBulkInsertWriter.class,
                (writer, ctx) -> {
                  int call = ctx.getCount();
                  when(writer.getStreamName())
                      .thenReturn("projects/p/datasets/ds/tables/t/streams/s" + call);
                  when(writer.getPreparedSchema())
                      .thenReturn(WriteApiProtoEncoderTest.singleIntPreparedSchema("c"));
                  when(writer.cleanup(any())).thenReturn(1L);
                  when(writer.initialize(any(), any(), any(), any()))
                      .thenAnswer(
                          inv -> {
                            if (call <= 2) {
                              stmt.cancel();
                              // Intervening empty batch must not clear isCanceled.
                              assertArrayEquals(new int[0], stmt.executeBatch());
                              return call == 1
                                  ? StreamValidationResult.BATCH_INCOMPATIBLE
                                  : StreamValidationResult.COMPATIBLE;
                            }
                            if (call == 3) {
                              stmt.cancel();
                              // Intervening non-empty replacement batch resets isCanceled; the
                              // canceled batch's stale generation must still reject commit.
                              stmt.setInt(1, 99);
                              stmt.addBatch();
                              assertArrayEquals(new int[] {1}, stmt.executeBatch());
                            }
                            return StreamValidationResult.COMPATIBLE;
                          });
                })) {
      stmt.setInt(1, 1);
      stmt.addBatch();
      BigQueryJdbcException rejEx = assertThrows(BigQueryJdbcException.class, stmt::executeBatch);
      assertTrue(rejEx.getMessage().contains("Query was cancelled."));
      verify(stmt, never()).runQueryPreservingCancel(anyString(), any(), any());

      stmt.setInt(1, 2);
      stmt.addBatch();
      BigQueryJdbcException compatEx =
          assertThrows(BigQueryJdbcException.class, stmt::executeBatch);
      assertTrue(compatEx.getMessage().contains("Query was cancelled."));
      verify(client, never()).batchCommitWriteStreams(any(BatchCommitWriteStreamsRequest.class));

      stmt.setInt(1, 3);
      stmt.addBatch();
      BigQueryJdbcException replacedEx =
          assertThrows(BigQueryJdbcException.class, stmt::executeBatch);
      assertTrue(replacedEx.getMessage().contains("Query was cancelled."));
      verify(client, times(1)).batchCommitWriteStreams(any(BatchCommitWriteStreamsRequest.class));
    }
  }

  private static <T extends MessageLite> MethodDescriptor.Marshaller<T> protoMarshaller(
      T defaultInstance, ExtensionRegistry registry) {
    return new MethodDescriptor.Marshaller<T>() {
      @Override
      public InputStream stream(T value) {
        return new ByteArrayInputStream(value.toByteArray());
      }

      @Override
      @SuppressWarnings("unchecked")
      public T parse(InputStream stream) {
        try {
          return (T) defaultInstance.getParserForType().parseFrom(stream, registry);
        } catch (IOException e) {
          throw new RuntimeException(e);
        }
      }
    };
  }

  @Test
  @ResourceLock(Resources.LOCALE)
  @ResourceLock(Resources.TIME_ZONE)
  public void testWriteApi_grpcParityAcrossLocalesTimeZonesAndPicosFlag() throws Exception {
    String streamName = "projects/p/datasets/ds/tables/t/streams/s-grpc";
    TableSchema tableSchema =
        TableSchema.newBuilder()
            .addFields(
                streamField("ID", TableFieldSchema.Type.INT64, TableFieldSchema.Mode.NULLABLE))
            .addFields(
                streamField(
                    "c-str-é", TableFieldSchema.Type.STRING, TableFieldSchema.Mode.NULLABLE))
            .addFields(
                streamField("by", TableFieldSchema.Type.BYTES, TableFieldSchema.Mode.NULLABLE))
            .addFields(
                streamField("ts", TableFieldSchema.Type.TIMESTAMP, TableFieldSchema.Mode.NULLABLE))
            .addFields(
                TableFieldSchema.newBuilder()
                    .setName("ts12")
                    .setType(TableFieldSchema.Type.TIMESTAMP)
                    .setMode(TableFieldSchema.Mode.NULLABLE)
                    .setTimestampPrecision(Int64Value.of(12L))
                    .build())
            .build();
    Schema dryRunSchema =
        Schema.of(
            Field.of("ID", StandardSQLTypeName.INT64),
            Field.of("c-str-é", StandardSQLTypeName.STRING),
            Field.of("by", StandardSQLTypeName.BYTES),
            Field.of("ts", StandardSQLTypeName.TIMESTAMP),
            Field.of("ts12", StandardSQLTypeName.TIMESTAMP));
    ExtensionRegistry registry = ExtensionRegistry.newInstance();
    AnnotationsProto.registerAllExtensions(registry);
    List<AppendRowsRequest> captured = new CopyOnWriteArrayList<>();

    ServerServiceDefinition service =
        ServerServiceDefinition.builder("google.cloud.bigquery.storage.v1.BigQueryWrite")
            .addMethod(
                MethodDescriptor.<CreateWriteStreamRequest, WriteStream>newBuilder()
                    .setType(MethodDescriptor.MethodType.UNARY)
                    .setFullMethodName(
                        "google.cloud.bigquery.storage.v1.BigQueryWrite/CreateWriteStream")
                    .setRequestMarshaller(
                        protoMarshaller(CreateWriteStreamRequest.getDefaultInstance(), registry))
                    .setResponseMarshaller(
                        protoMarshaller(WriteStream.getDefaultInstance(), registry))
                    .build(),
                ServerCalls.asyncUnaryCall(
                    (req, resp) -> {
                      resp.onNext(
                          WriteStream.newBuilder()
                              .setName(streamName)
                              .setType(WriteStream.Type.PENDING)
                              .setTableSchema(tableSchema)
                              .build());
                      resp.onCompleted();
                    }))
            .addMethod(
                MethodDescriptor.<AppendRowsRequest, AppendRowsResponse>newBuilder()
                    .setType(MethodDescriptor.MethodType.BIDI_STREAMING)
                    .setFullMethodName("google.cloud.bigquery.storage.v1.BigQueryWrite/AppendRows")
                    .setRequestMarshaller(
                        protoMarshaller(AppendRowsRequest.getDefaultInstance(), registry))
                    .setResponseMarshaller(
                        protoMarshaller(AppendRowsResponse.getDefaultInstance(), registry))
                    .build(),
                ServerCalls.asyncBidiStreamingCall(
                    resp ->
                        new StreamObserver<AppendRowsRequest>() {
                          @Override
                          public void onNext(AppendRowsRequest req) {
                            captured.add(req);
                            resp.onNext(
                                AppendRowsResponse.newBuilder()
                                    .setAppendResult(
                                        AppendRowsResponse.AppendResult.newBuilder()
                                            .setOffset(req.getOffset())
                                            .build())
                                    .build());
                          }

                          @Override
                          public void onError(Throwable t) {}

                          @Override
                          public void onCompleted() {
                            resp.onCompleted();
                          }
                        }))
            .addMethod(
                MethodDescriptor
                    .<FinalizeWriteStreamRequest, FinalizeWriteStreamResponse>newBuilder()
                    .setType(MethodDescriptor.MethodType.UNARY)
                    .setFullMethodName(
                        "google.cloud.bigquery.storage.v1.BigQueryWrite/FinalizeWriteStream")
                    .setRequestMarshaller(
                        protoMarshaller(FinalizeWriteStreamRequest.getDefaultInstance(), registry))
                    .setResponseMarshaller(
                        protoMarshaller(FinalizeWriteStreamResponse.getDefaultInstance(), registry))
                    .build(),
                ServerCalls.asyncUnaryCall(
                    (req, resp) -> {
                      resp.onNext(FinalizeWriteStreamResponse.newBuilder().setRowCount(1L).build());
                      resp.onCompleted();
                    }))
            .addMethod(
                MethodDescriptor
                    .<BatchCommitWriteStreamsRequest, BatchCommitWriteStreamsResponse>newBuilder()
                    .setType(MethodDescriptor.MethodType.UNARY)
                    .setFullMethodName(
                        "google.cloud.bigquery.storage.v1.BigQueryWrite/BatchCommitWriteStreams")
                    .setRequestMarshaller(
                        protoMarshaller(
                            BatchCommitWriteStreamsRequest.getDefaultInstance(), registry))
                    .setResponseMarshaller(
                        protoMarshaller(
                            BatchCommitWriteStreamsResponse.getDefaultInstance(), registry))
                    .build(),
                ServerCalls.asyncUnaryCall(
                    (req, resp) -> {
                      BatchCommitWriteStreamsResponse.Builder commitResp =
                          BatchCommitWriteStreamsResponse.newBuilder();
                      commitResp.getCommitTimeBuilder().setSeconds(1L);
                      resp.onNext(commitResp.build());
                      resp.onCompleted();
                    }))
            .build();

    Server server =
        NettyServerBuilder.forAddress(new InetSocketAddress("localhost", 0))
            .addService(service)
            .build()
            .start();
    try {
      ManagedChannel channel =
          NettyChannelBuilder.forAddress("localhost", server.getPort()).usePlaintext().build();
      try (BigQueryWriteClient writeClient =
          BigQueryWriteClient.create(
              BigQueryWriteSettings.newBuilder()
                  .setTransportChannelProvider(
                      FixedTransportChannelProvider.create(GrpcTransportChannel.create(channel)))
                  .setCredentialsProvider(NoCredentialsProvider.create())
                  .build())) {
        Locale[] locales = {Locale.US, Locale.FRANCE, Locale.JAPAN, Locale.forLanguageTag("tr-TR")};
        String[] zones = {"UTC", "America/New_York", "Asia/Tokyo", "Pacific/Kiritimati"};
        Instant instant = Instant.parse("2024-06-15T12:34:56.123456789Z");
        Locale prevLocale = Locale.getDefault();
        TimeZone prevZone = TimeZone.getDefault();
        ByteString baselineRow = null;
        try {
          for (int i = 0; i < locales.length; i++) {
            for (boolean picos : new boolean[] {false, true}) {
              Locale.setDefault(locales[i]);
              TimeZone.setDefault(TimeZone.getTimeZone(zones[i]));
              captured.clear();
              BigQueryConnection conn = mockSwaConnection(mock(BigQuery.class));
              when(conn.isEnableTimestampPicos()).thenReturn(picos);
              when(conn.getBigQueryWriteClient()).thenReturn(writeClient);
              try (BigQueryPreparedStatement stmt =
                  prepareInsert(
                      conn,
                      dryRunSchema,
                      "INSERT INTO ds.t (ID, `c-str-é`, by, ts, ts12) VALUES (?, ?, ?, ?, ?)")) {
                stmt.setInt(1, 7);
                stmt.setString(2, "café");
                stmt.setBytes(3, new byte[] {9, 8});
                stmt.setTimestamp(4, Timestamp.from(instant));
                stmt.setTimestamp(5, Timestamp.from(instant));
                stmt.addBatch();
                assertArrayEquals(new int[] {1}, stmt.executeBatch());
              }
              assertEquals(1, captured.size());
              AppendRowsRequest req = captured.get(0);
              FileDescriptor fileDesc =
                  FileDescriptor.buildFrom(
                      FileDescriptorProto.newBuilder()
                          .addMessageType(req.getProtoRows().getWriterSchema().getProtoDescriptor())
                          .build(),
                      new FileDescriptor[0]);
              Descriptor wireDesc = fileDesc.getMessageTypes().get(0);
              boolean foundAnnotated = false;
              for (FieldDescriptorProto fdp :
                  req.getProtoRows().getWriterSchema().getProtoDescriptor().getFieldList()) {
                if ("c-str-é".equals(fdp.getOptions().getExtension(AnnotationsProto.columnName))) {
                  foundAnnotated = true;
                }
              }
              assertTrue(foundAnnotated);
              ByteString wireRow = req.getProtoRows().getRows().getSerializedRows(0);
              if (baselineRow == null) {
                baselineRow = wireRow;
              } else {
                assertEquals(baselineRow, wireRow);
              }
              DynamicMessage decoded = DynamicMessage.parseFrom(wireDesc, wireRow);
              assertEquals(7L, decoded.getField(wireDesc.findFieldByName("id")));
              assertEquals(
                  "2024-06-15 12:34:56.123456Z",
                  decoded.getField(wireDesc.findFieldByName("ts12")));
            }
          }
        } finally {
          Locale.setDefault(prevLocale);
          TimeZone.setDefault(prevZone);
        }
      } finally {
        channel.shutdownNow();
      }
    } finally {
      server.shutdownNow();
      server.awaitTermination(5, TimeUnit.SECONDS);
    }
  }

  @Test
  public void testExecuteBatch_writeApi_splitsWideRowsUnderApiMaxRequestBytes() throws Exception {
    Schema dryRunSchema = Schema.of(Field.of("b", StandardSQLTypeName.BYTES));
    TableSchema streamSchema =
        TableSchema.newBuilder()
            .addFields(WriteApiProtoEncoderTest.field("b", TableFieldSchema.Type.BYTES))
            .build();
    PreparedSchema prepared =
        WriteApiProtoEncoder.prepareSchema(streamSchema, dryRunSchema.getFields());
    BigQueryWriteClient client = committingClient();
    BigQueryConnection conn = mockSwaConnection(mock(BigQuery.class));
    when(conn.getBigQueryWriteClient()).thenReturn(client);
    when(conn.getWriteAPIAppendRowCount()).thenReturn(1000);
    byte[] elevenMiB = new byte[11 * 1024 * 1024];
    byte[] sixMiB = new byte[6 * 1024 * 1024];
    try (BigQueryPreparedStatement stmt =
            prepareInsert(conn, dryRunSchema, "INSERT INTO ds.t VALUES (?)");
        MockedConstruction<BigQueryJdbcBulkInsertWriter> writers =
            mockConstruction(
                BigQueryJdbcBulkInsertWriter.class,
                (writer, ctx) -> {
                  when(writer.initialize(any(), any(), any(), any()))
                      .thenReturn(StreamValidationResult.COMPATIBLE);
                  when(writer.getPreparedSchema()).thenReturn(prepared);
                  when(writer.getStreamName())
                      .thenReturn("projects/p/datasets/ds/tables/t/streams/s1");
                  when(writer.cleanup(any())).thenReturn(3L);
                })) {
      stmt.setBytes(1, elevenMiB);
      stmt.addBatch();
      stmt.setBytes(1, sixMiB);
      stmt.addBatch();
      stmt.setBytes(1, sixMiB);
      stmt.addBatch();
      assertArrayEquals(new int[] {1, 1, 1}, stmt.executeBatch());
      BigQueryJdbcBulkInsertWriter writer = writers.constructed().get(0);
      ArgumentCaptor<ProtoRows> rowsCaptor = ArgumentCaptor.forClass(ProtoRows.class);
      ArgumentCaptor<Long> offsetCaptor = ArgumentCaptor.forClass(Long.class);
      verify(writer, times(2)).append(rowsCaptor.capture(), offsetCaptor.capture());
      assertEquals(Arrays.asList(0L, 2L), offsetCaptor.getAllValues());
      assertEquals(2, rowsCaptor.getAllValues().get(0).getSerializedRowsCount());
      assertEquals(1, rowsCaptor.getAllValues().get(1).getSerializedRowsCount());
      for (ProtoRows rows : rowsCaptor.getAllValues()) {
        int protoDataSize =
            ProtoData.newBuilder()
                .setWriterSchema(prepared.protoSchema)
                .setRows(rows)
                .build()
                .getSerializedSize();
        assertTrue(protoDataSize <= StreamWriter.getApiMaxRequestBytes());
      }
      verify(client, times(1)).batchCommitWriteStreams(any(BatchCommitWriteStreamsRequest.class));
    }

    // Repeated 3 MB byte[] shares one snapshot and is rejected before encodeRow() copies ~3 GB.
    List<Field> wideFields = new ArrayList<>(1_024);
    TableSchema.Builder wideStreamBuilder = TableSchema.newBuilder();
    for (int i = 0; i < 1_024; i++) {
      wideFields.add(Field.of("b" + i, StandardSQLTypeName.BYTES));
      wideStreamBuilder.addFields(
          WriteApiProtoEncoderTest.field("b" + i, TableFieldSchema.Type.BYTES));
    }
    Schema wideDryRun = Schema.of(wideFields);
    PreparedSchema widePrepared =
        WriteApiProtoEncoder.prepareSchema(wideStreamBuilder.build(), wideDryRun.getFields());
    byte[] sharedChunk = new byte[3_000_000];
    String wideSql =
        "INSERT INTO ds.t VALUES (" + String.join(",", Collections.nCopies(1_024, "?")) + ")";
    try (BigQueryPreparedStatement wideStmt = prepareInsert(conn, wideDryRun, wideSql);
        MockedConstruction<BigQueryJdbcBulkInsertWriter> wideWriters =
            mockConstruction(
                BigQueryJdbcBulkInsertWriter.class,
                (writer, ctx) -> {
                  when(writer.initialize(any(), any(), any(), any()))
                      .thenReturn(StreamValidationResult.COMPATIBLE);
                  when(writer.getPreparedSchema()).thenReturn(widePrepared);
                })) {
      for (int i = 1; i <= 1_024; i++) {
        wideStmt.setBytes(i, sharedChunk);
      }
      wideStmt.addBatch();
      BigQueryJdbcException ex = assertThrows(BigQueryJdbcException.class, wideStmt::executeBatch);
      assertTrue(ex.getMessage().contains("exceeds maximum Write API request size"));
      verify(wideWriters.constructed().get(0), never()).append(any(), anyLong());
      verify(client, times(1)).batchCommitWriteStreams(any(BatchCommitWriteStreamsRequest.class));
    }

    // DATETIME strings encode as packed INT64, so their 26-char text length must not trigger a
    // false rejection near StreamWriter.getApiMaxRequestBytes().
    int maxReq = (int) StreamWriter.getApiMaxRequestBytes();
    int dtCount = 500;
    String dtText = "2025-01-01 00:00:00.000000";
    int nearChunkLen = (maxReq - dtCount * dtText.length() + 80 + 2) / 3;
    assertTrue(3L * nearChunkLen + (long) dtCount * dtText.length() > maxReq);
    List<Field> mixedFields = new ArrayList<>(3 + dtCount);
    TableSchema.Builder mixedStreamBuilder = TableSchema.newBuilder();
    for (int i = 0; i < 3; i++) {
      mixedFields.add(Field.of("b" + i, StandardSQLTypeName.BYTES));
      mixedStreamBuilder.addFields(
          WriteApiProtoEncoderTest.field("b" + i, TableFieldSchema.Type.BYTES));
    }
    for (int i = 0; i < dtCount; i++) {
      mixedFields.add(Field.of("d" + i, StandardSQLTypeName.DATETIME));
      mixedStreamBuilder.addFields(
          WriteApiProtoEncoderTest.field("d" + i, TableFieldSchema.Type.DATETIME));
    }
    Schema mixedDryRun = Schema.of(mixedFields);
    PreparedSchema mixedPrepared =
        WriteApiProtoEncoder.prepareSchema(mixedStreamBuilder.build(), mixedDryRun.getFields());
    byte[] nearChunk = new byte[nearChunkLen];
    String mixedSql =
        "INSERT INTO ds.t VALUES (" + String.join(",", Collections.nCopies(3 + dtCount, "?")) + ")";
    try (BigQueryPreparedStatement mixedStmt = prepareInsert(conn, mixedDryRun, mixedSql);
        MockedConstruction<BigQueryJdbcBulkInsertWriter> mixedWriters =
            mockConstruction(
                BigQueryJdbcBulkInsertWriter.class,
                (writer, ctx) -> {
                  when(writer.initialize(any(), any(), any(), any()))
                      .thenReturn(StreamValidationResult.COMPATIBLE);
                  when(writer.getPreparedSchema()).thenReturn(mixedPrepared);
                  when(writer.getStreamName())
                      .thenReturn("projects/p/datasets/ds/tables/t/streams/s-mixed");
                  when(writer.cleanup(any())).thenReturn(1L);
                })) {
      for (int i = 1; i <= 3; i++) {
        mixedStmt.setBytes(i, nearChunk);
      }
      for (int i = 4; i <= 3 + dtCount; i++) {
        mixedStmt.setString(i, dtText);
      }
      mixedStmt.addBatch();
      assertArrayEquals(new int[] {1}, mixedStmt.executeBatch());
      ArgumentCaptor<ProtoRows> mixedRows = ArgumentCaptor.forClass(ProtoRows.class);
      verify(mixedWriters.constructed().get(0), times(1)).append(mixedRows.capture(), anyLong());
      assertTrue(
          ProtoData.newBuilder()
                  .setWriterSchema(mixedPrepared.protoSchema)
                  .setRows(mixedRows.getValue())
                  .build()
                  .getSerializedSize()
              <= maxReq);
      verify(client, times(2)).batchCommitWriteStreams(any(BatchCommitWriteStreamsRequest.class));
    }
  }
}

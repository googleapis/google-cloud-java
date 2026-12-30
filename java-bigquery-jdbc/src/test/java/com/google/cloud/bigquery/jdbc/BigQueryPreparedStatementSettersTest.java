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
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockConstruction;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.withSettings;

import com.google.api.gax.grpc.GrpcStatusCode;
import com.google.api.gax.rpc.ApiException;
import com.google.api.gax.rpc.ApiExceptionFactory;
import com.google.api.services.bigquery.model.QueryParameter;
import com.google.cloud.bigquery.BigQuery;
import com.google.cloud.bigquery.BigQueryError;
import com.google.cloud.bigquery.BigQueryException;
import com.google.cloud.bigquery.ConnectionProperty;
import com.google.cloud.bigquery.Field;
import com.google.cloud.bigquery.FieldList;
import com.google.cloud.bigquery.Job;
import com.google.cloud.bigquery.JobInfo;
import com.google.cloud.bigquery.JobStatistics.QueryStatistics;
import com.google.cloud.bigquery.JobStatistics.QueryStatistics.StatementType;
import com.google.cloud.bigquery.QueryJobConfiguration;
import com.google.cloud.bigquery.QueryParameterValue;
import com.google.cloud.bigquery.Schema;
import com.google.cloud.bigquery.StandardSQLTypeName;
import com.google.cloud.bigquery.TableId;
import com.google.cloud.bigquery.exception.BigQueryJdbcException;
import com.google.cloud.bigquery.jdbc.BigQueryJdbcBulkInsertWriter.StreamValidationResult;
import com.google.cloud.bigquery.jdbc.WriteApiProtoEncoder.PreparedSchema;
import com.google.cloud.bigquery.jdbc.telemetry.v1.DriverFeature;
import com.google.cloud.bigquery.jdbc.telemetry.v1.QueryApiType;
import com.google.cloud.bigquery.jdbc.telemetry.v1.StatementExecution;
import com.google.cloud.bigquery.jdbc.telemetry.v1.Status;
import com.google.cloud.bigquery.jdbc.telemetry.v1.TelemetryManager;
import com.google.cloud.bigquery.storage.v1.BatchCommitWriteStreamsRequest;
import com.google.cloud.bigquery.storage.v1.BatchCommitWriteStreamsResponse;
import com.google.cloud.bigquery.storage.v1.BigQueryWriteClient;
import com.google.cloud.bigquery.storage.v1.ProtoRows;
import com.google.cloud.bigquery.storage.v1.TableFieldSchema;
import com.google.cloud.bigquery.storage.v1.TableSchema;
import com.google.common.base.Strings;
import com.google.protobuf.ByteString;
import com.google.protobuf.DynamicMessage;
import java.io.IOException;
import java.sql.Array;
import java.sql.Date;
import java.sql.ParameterMetaData;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Time;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collections;
import java.util.List;
import java.util.TimeZone;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.MockedConstruction;
import org.mockito.MockedStatic;

public class BigQueryPreparedStatementSettersTest {

  private BigQueryConnection connection;
  private BigQueryPreparedStatement preparedStatement;

  @BeforeEach
  public void setUp() throws Exception {
    connection = mock(BigQueryConnection.class);
    when(connection.getQueryDialect()).thenReturn("SQL");
    when(connection.getConnectionId()).thenReturn("test-connection-id");
    doReturn(BigQueryConnection.SessionState.empty()).when(connection).getSessionStateSnapshot();

    preparedStatement = new BigQueryPreparedStatement(connection, "SELECT ?, ?, ?, ?, ?", false);
  }

  @Test
  public void testSetNullWithSqlType() throws Exception {
    preparedStatement.setNull(1, Types.VARCHAR);
    assertNull(preparedStatement.parameterHandler.getParameter(1));
    assertEquals(String.class, preparedStatement.parameterHandler.getType(1));
    assertEquals(StandardSQLTypeName.STRING, preparedStatement.parameterHandler.getSqlType(1));

    preparedStatement.setNull(2, Types.INTEGER);
    assertNull(preparedStatement.parameterHandler.getParameter(2));
    assertEquals(Integer.class, preparedStatement.parameterHandler.getType(2));
    assertEquals(StandardSQLTypeName.INT64, preparedStatement.parameterHandler.getSqlType(2));

    preparedStatement.setNull(3, Types.SMALLINT);
    assertNull(preparedStatement.parameterHandler.getParameter(3));
    assertEquals(Short.class, preparedStatement.parameterHandler.getType(3));
    assertEquals(StandardSQLTypeName.INT64, preparedStatement.parameterHandler.getSqlType(3));

    preparedStatement.setNull(4, Types.TINYINT);
    assertNull(preparedStatement.parameterHandler.getParameter(4));
    assertEquals(Byte.class, preparedStatement.parameterHandler.getType(4));
    assertEquals(StandardSQLTypeName.INT64, preparedStatement.parameterHandler.getSqlType(4));

    preparedStatement.setNull(5, Types.NULL);
    assertNull(preparedStatement.parameterHandler.getParameter(5));
    assertEquals(String.class, preparedStatement.parameterHandler.getType(5));
    assertEquals(StandardSQLTypeName.STRING, preparedStatement.parameterHandler.getSqlType(5));
  }

  @Test
  public void testSetNullWithTypeName() throws Exception {
    preparedStatement.setNull(1, Types.VARCHAR, "VARCHAR");
    assertNull(preparedStatement.parameterHandler.getParameter(1));
    assertEquals(String.class, preparedStatement.parameterHandler.getType(1));
    assertEquals(StandardSQLTypeName.STRING, preparedStatement.parameterHandler.getSqlType(1));
  }

  @Test
  public void testSetNullWithUnsupportedSqlTypeThrowsException() {
    assertThrows(java.sql.SQLException.class, () -> preparedStatement.setNull(1, 99999));
  }

  @Test
  public void testSetShort() throws Exception {
    preparedStatement.setShort(1, (short) 42);
    assertEquals((short) 42, preparedStatement.parameterHandler.getParameter(1));
    assertEquals(Short.class, preparedStatement.parameterHandler.getType(1));
    assertEquals(StandardSQLTypeName.INT64, preparedStatement.parameterHandler.getSqlType(1));
  }

  @Test
  public void testSetBytes() throws Exception {
    byte[] bytes = new byte[] {1, 2, 3, 4};
    preparedStatement.setBytes(1, bytes);
    assertArrayEquals(bytes, (byte[]) preparedStatement.parameterHandler.getParameter(1));
    assertEquals(byte[].class, preparedStatement.parameterHandler.getType(1));
    assertEquals(StandardSQLTypeName.BYTES, preparedStatement.parameterHandler.getSqlType(1));
  }

  @Test
  public void testSetObjectSingleArg() throws Exception {
    preparedStatement.setObject(1, "hello");
    assertEquals("hello", preparedStatement.parameterHandler.getParameter(1));
    assertEquals(String.class, preparedStatement.parameterHandler.getType(1));
    assertEquals(StandardSQLTypeName.STRING, preparedStatement.parameterHandler.getSqlType(1));

    preparedStatement.setObject(2, 100L);
    assertEquals(100L, preparedStatement.parameterHandler.getParameter(2));
    assertEquals(Long.class, preparedStatement.parameterHandler.getType(2));
    assertEquals(StandardSQLTypeName.INT64, preparedStatement.parameterHandler.getSqlType(2));

    preparedStatement.setObject(3, null);
    assertNull(preparedStatement.parameterHandler.getParameter(3));
    assertEquals(String.class, preparedStatement.parameterHandler.getType(3));
  }

  @Test
  public void testSetObjectWithTargetSqlType() throws Exception {
    preparedStatement.setObject(1, 123, Types.INTEGER);
    assertEquals(123, preparedStatement.parameterHandler.getParameter(1));
    assertEquals(Integer.class, preparedStatement.parameterHandler.getType(1));
    assertEquals(StandardSQLTypeName.INT64, preparedStatement.parameterHandler.getSqlType(1));

    preparedStatement.setObject(2, null, Types.INTEGER);
    assertNull(preparedStatement.parameterHandler.getParameter(2));
    assertEquals(Integer.class, preparedStatement.parameterHandler.getType(2));

    preparedStatement.setObject(3, 456, Types.INTEGER, 0);
    assertEquals(456, preparedStatement.parameterHandler.getParameter(3));
    assertEquals(Integer.class, preparedStatement.parameterHandler.getType(3));
  }

  @Test
  public void testSetArray() throws Exception {
    Array mockArray = mock(Array.class);
    preparedStatement.setArray(1, mockArray);
    assertEquals(mockArray, preparedStatement.parameterHandler.getParameter(1));
    assertEquals(Array.class, preparedStatement.parameterHandler.getType(1));
    assertEquals(StandardSQLTypeName.ARRAY, preparedStatement.parameterHandler.getSqlType(1));
  }

  @Test
  public void testGetParameterMetaData() throws Exception {
    preparedStatement.setString(1, "test");
    preparedStatement.setInt(2, 42);

    ParameterMetaData metaData = preparedStatement.getParameterMetaData();
    assertEquals(5, metaData.getParameterCount());
    assertEquals(Types.NVARCHAR, metaData.getParameterType(1));
    assertEquals("STRING", metaData.getParameterTypeName(1));
    assertEquals(String.class.getName(), metaData.getParameterClassName(1));

    assertEquals(Types.BIGINT, metaData.getParameterType(2));
    assertEquals("INT64", metaData.getParameterTypeName(2));
    assertEquals(Long.class.getName(), metaData.getParameterClassName(2));

    assertEquals(ParameterMetaData.parameterNullable, metaData.isNullable(1));
    assertEquals(ParameterMetaData.parameterModeIn, metaData.getParameterMode(1));

    assertThrows(SQLException.class, () -> metaData.getParameterType(0));
    assertThrows(SQLException.class, () -> metaData.getParameterType(6));
  }

  @Test
  public void testGetParameterModeWithInOutParameters() throws Exception {
    preparedStatement.parameterHandler.setParameter(
        1, "inParam", String.class, BigQueryParameterHandler.BigQueryStatementParameterType.IN, 0);
    preparedStatement.parameterHandler.setParameter(
        2, null, Integer.class, BigQueryParameterHandler.BigQueryStatementParameterType.OUT, 0);
    preparedStatement.parameterHandler.setParameter(
        3,
        "inoutParam",
        String.class,
        BigQueryParameterHandler.BigQueryStatementParameterType.INOUT,
        0);

    ParameterMetaData metaData = preparedStatement.getParameterMetaData();
    assertEquals(ParameterMetaData.parameterModeIn, metaData.getParameterMode(1));
    assertEquals(ParameterMetaData.parameterModeOut, metaData.getParameterMode(2));
    assertEquals(ParameterMetaData.parameterModeInOut, metaData.getParameterMode(3));
  }

  @Test
  public void testSetDateWithCalendar() throws Exception {
    Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
    cal.setTimeInMillis(1000000L);
    long originalMillis = cal.getTimeInMillis();
    Date date = new Date(1700000000000L); // 2023-11-14

    preparedStatement.setDate(1, date, cal);
    assertEquals(Date.class, preparedStatement.parameterHandler.getType(1));
    assertEquals(originalMillis, cal.getTimeInMillis());
  }

  @ParameterizedTest
  @ValueSource(strings = {"UTC", "America/New_York", "Asia/Tokyo"})
  public void testSetTimeWithCalendar(String zoneId) throws Exception {
    Calendar cal = Calendar.getInstance(TimeZone.getTimeZone(zoneId));
    cal.setTimeInMillis(1000000L);
    long originalMillis = cal.getTimeInMillis();
    Calendar sourceCal = Calendar.getInstance(TimeZone.getTimeZone(zoneId));
    sourceCal.clear();
    sourceCal.set(1970, Calendar.JANUARY, 1, 12, 34, 56);
    Time time = new Time(sourceCal.getTimeInMillis());

    preparedStatement.setTime(1, time, cal);
    assertEquals(Time.class, preparedStatement.parameterHandler.getType(1));
    assertEquals("12:34:56", preparedStatement.parameterHandler.getParameter(1).toString());
    assertEquals(originalMillis, cal.getTimeInMillis());
  }

  @ParameterizedTest
  @ValueSource(strings = {"America/New_York", "Asia/Tokyo"})
  public void testSetTimestampWithCalendar(String zoneId) throws Exception {
    Calendar cal = Calendar.getInstance(TimeZone.getTimeZone(zoneId));
    cal.setTimeInMillis(1000000L);
    long originalMillis = cal.getTimeInMillis();
    Timestamp ts = new Timestamp(1700000000000L);

    preparedStatement.setTimestamp(1, ts, cal);
    assertEquals(Timestamp.class, preparedStatement.parameterHandler.getType(1));
    assertEquals(ts, preparedStatement.parameterHandler.getParameter(1));
    assertEquals(originalMillis, cal.getTimeInMillis());
  }

  @Test
  public void testGetMetaData() throws Exception {
    // Until a dry run describes the query, there are no result columns to report.
    assertNull(preparedStatement.getMetaData());

    preparedStatement.resultSchema =
        Schema.of(
            Field.of("col1", StandardSQLTypeName.STRING),
            Field.of("col2", StandardSQLTypeName.INT64));

    ResultSetMetaData metaData = preparedStatement.getMetaData();
    assertNotNull(metaData);
    assertEquals(2, metaData.getColumnCount());
    assertEquals("col1", metaData.getColumnName(1));
    assertEquals(Types.NVARCHAR, metaData.getColumnType(1));
    assertEquals("col2", metaData.getColumnName(2));
    assertEquals(Types.BIGINT, metaData.getColumnType(2));
  }

  @Test
  public void testGetMetaDataReturnsNullForInsert() throws Exception {
    // An INSERT returns no ResultSet, so the columns it writes must not be reported as result
    // metadata even though the Storage Write API path has captured them.
    preparedStatement.insertSchema = Schema.of(Field.of("col1", StandardSQLTypeName.STRING));

    assertNull(preparedStatement.getMetaData());
  }

  @Test
  public void testSetObjectWithJavaTime() throws Exception {
    preparedStatement = new BigQueryPreparedStatement(connection, "SELECT ?, ?, ?, ?, ?, ?", false);
    // 1582-10-10 does not exist in java.sql's calendar; the time has sub-second digits.
    preparedStatement.setObject(1, LocalDate.of(1582, 10, 10));
    preparedStatement.setObject(2, LocalTime.of(12, 34, 56, 789_123_000));

    // LocalDateTime is bound as STRING so it is accepted by both DATETIME and TIMESTAMP columns.
    LocalDateTime localDateTime = LocalDateTime.of(2025, 12, 3, 12, 30, 0);
    preparedStatement.setObject(3, localDateTime);
    assertEquals(String.class, preparedStatement.parameterHandler.getType(3));
    assertEquals(
        BigQueryParameterHandler.formatDateTimeDigits(localDateTime),
        preparedStatement.parameterHandler.getParameter(3));

    Instant instant = Instant.now();
    preparedStatement.setObject(4, instant);
    assertEquals(Timestamp.class, preparedStatement.parameterHandler.getType(4));
    assertEquals(Timestamp.from(instant), preparedStatement.parameterHandler.getParameter(4));

    OffsetDateTime offsetDateTime = OffsetDateTime.now();
    preparedStatement.setObject(5, offsetDateTime);
    assertEquals(Timestamp.class, preparedStatement.parameterHandler.getType(5));
    assertEquals(
        Timestamp.from(offsetDateTime.toInstant()),
        preparedStatement.parameterHandler.getParameter(5));

    ZonedDateTime zonedDateTime = ZonedDateTime.now();
    preparedStatement.setObject(6, zonedDateTime);
    assertEquals(Timestamp.class, preparedStatement.parameterHandler.getType(6));
    assertEquals(
        Timestamp.from(zonedDateTime.toInstant()),
        preparedStatement.parameterHandler.getParameter(6));

    QueryJobConfiguration.Builder builder = QueryJobConfiguration.newBuilder("SELECT 1");
    List<QueryParameterValue> sent =
        preparedStatement
            .parameterHandler
            .configureParameters(builder)
            .build()
            .getPositionalParameters();
    assertEquals(StandardSQLTypeName.DATE, sent.get(0).getType());
    assertEquals("1582-10-10", sent.get(0).getValue());
    assertEquals(StandardSQLTypeName.TIME, sent.get(1).getType());
    assertEquals("12:34:56.789123", sent.get(1).getValue());
  }

  // Verifies standard DML QueryJobConfiguration creates positional parameters with null values when
  // setObject is called with null.
  @Test
  public void testBatchJobConfigurationWithSetObjectNull() throws Exception {
    preparedStatement.setObject(1, null);
    preparedStatement.setInt(2, 42);
    preparedStatement.setString(3, "test");
    preparedStatement.setDouble(4, 3.14);
    preparedStatement.setBoolean(5, true);
    preparedStatement.addBatch();

    ArrayList<BigQueryJdbcParameter> batchParams =
        preparedStatement.parameterHandler.parametersList;
    List<QueryParameterValue> converted = new ArrayList<>();
    for (int i = 0; i < batchParams.size(); i++) {
      converted.add(
          BigQueryParameterHandler.toQueryParameterValue(i + 1, batchParams.get(i), false));
    }
    QueryJobConfiguration config =
        preparedStatement.getStandardBatchJobConfiguration(
            preparedStatement.currentQuery, converted, connection);
    assertNotNull(config);
    assertEquals(5, config.getPositionalParameters().size());
    assertNull(config.getPositionalParameters().get(0).getValue());
    assertEquals(StandardSQLTypeName.STRING, config.getPositionalParameters().get(0).getType());
  }

  // Verifies Storage Write API proto row serialization omits null parameter values.
  @Test
  public void testEncodeRowWithSetObjectNull() throws Exception {
    preparedStatement.setObject(1, null);
    preparedStatement.setInt(2, 42);
    preparedStatement.setString(3, "test");
    preparedStatement.setDouble(4, 3.14);
    preparedStatement.setBoolean(5, true);

    FieldList fieldList =
        FieldList.of(
            Field.of("col1", StandardSQLTypeName.STRING),
            Field.of("col2", StandardSQLTypeName.INT64),
            Field.of("col3", StandardSQLTypeName.STRING),
            Field.of("col4", StandardSQLTypeName.FLOAT64),
            Field.of("col5", StandardSQLTypeName.BOOL));
    TableSchema streamSchema =
        TableSchema.newBuilder()
            .addFields(WriteApiProtoEncoderTest.field("col1", TableFieldSchema.Type.STRING))
            .addFields(WriteApiProtoEncoderTest.field("col2", TableFieldSchema.Type.INT64))
            .addFields(WriteApiProtoEncoderTest.field("col3", TableFieldSchema.Type.STRING))
            .addFields(WriteApiProtoEncoderTest.field("col4", TableFieldSchema.Type.DOUBLE))
            .addFields(WriteApiProtoEncoderTest.field("col5", TableFieldSchema.Type.BOOL))
            .build();
    PreparedSchema prepared = WriteApiProtoEncoder.prepareSchema(streamSchema, fieldList);

    ArrayList<BigQueryJdbcParameter> params = preparedStatement.parameterHandler.parametersList;
    ByteString encoded = WriteApiProtoEncoder.encodeRow(prepared, params);
    DynamicMessage decoded = DynamicMessage.parseFrom(prepared.descriptor, encoded);

    assertFalse(decoded.hasField(prepared.descriptor.findFieldByName("col1")));
    assertEquals(42L, decoded.getField(prepared.descriptor.findFieldByName("col2")));
    assertEquals("test", decoded.getField(prepared.descriptor.findFieldByName("col3")));
  }

  @Test
  public void testInferredParameterTypeKnownBeforeSetters() throws Exception {
    preparedStatement = new BigQueryPreparedStatement(connection, "SELECT ?", false);

    // 1. Inferred type is known immediately without calling setInt/setString
    preparedStatement.parameterHandler.setInferredParameterType(1, StandardSQLTypeName.INT64);

    ParameterMetaData pmd = preparedStatement.getParameterMetaData();
    assertEquals(Types.BIGINT, pmd.getParameterType(1));
    assertEquals("INT64", pmd.getParameterTypeName(1));

    // 2. configureParameters fails before value is supplied
    QueryJobConfiguration.Builder configBuilder = QueryJobConfiguration.newBuilder("SELECT ?");
    BigQueryJdbcException ex =
        assertThrows(
            BigQueryJdbcException.class,
            () -> preparedStatement.parameterHandler.configureParameters(configBuilder));
    assertTrue(ex.getMessage().contains("One or more parameters missing"));
    // 3. Once setter is called, configureParameters succeeds and populates QueryJobConfiguration

    preparedStatement.setLong(1, 42L);
    assertDoesNotThrow(() -> preparedStatement.parameterHandler.configureParameters(configBuilder));

    QueryJobConfiguration config = configBuilder.build();
    assertEquals(1, config.getPositionalParameters().size());
    assertEquals("42", config.getPositionalParameters().get(0).getValue());
    assertEquals(StandardSQLTypeName.INT64, config.getPositionalParameters().get(0).getType());
  }

  @Test
  public void testSetObjectWithTimestampStringAndTypesTimestamp_picosEnabled() throws Exception {
    BigQueryConnection picosConnection = mock(BigQueryConnection.class);
    doReturn(BigQueryConnection.SessionState.empty())
        .when(picosConnection)
        .getSessionStateSnapshot();
    doReturn(true).when(picosConnection).isEnableTimestampPicos();
    doReturn(BigQueryJdbcUrlUtility.DEFAULT_QUERY_DIALECT_VALUE)
        .when(picosConnection)
        .getQueryDialect();
    BigQueryPreparedStatement ps =
        new BigQueryPreparedStatement(picosConnection, "INSERT INTO t (col) VALUES (?)", false);

    ps.setObject(1, "2024-01-01 12:34:56.123456789012", Types.TIMESTAMP);
    assertEquals(Timestamp.class, ps.parameterHandler.getType(1));
    assertEquals(StandardSQLTypeName.TIMESTAMP, ps.parameterHandler.getSqlType(1));

    QueryJobConfiguration.Builder builder = QueryJobConfiguration.newBuilder("SELECT ?");
    ps.parameterHandler.configureParameters(builder);
    QueryJobConfiguration config = builder.build();

    assertEquals(1, config.getPositionalParameters().size());
    assertEquals(
        "2024-01-01 12:34:56.123456789012", config.getPositionalParameters().get(0).getValue());
    assertEquals(StandardSQLTypeName.TIMESTAMP, config.getPositionalParameters().get(0).getType());
  }

  @Test
  public void testSetTimestamp_picosEnabledPreservesNanoseconds() throws Exception {
    BigQueryConnection picosConnection = mock(BigQueryConnection.class);
    doReturn(BigQueryConnection.SessionState.empty())
        .when(picosConnection)
        .getSessionStateSnapshot();
    doReturn(true).when(picosConnection).isEnableTimestampPicos();
    doReturn(BigQueryJdbcUrlUtility.DEFAULT_QUERY_DIALECT_VALUE)
        .when(picosConnection)
        .getQueryDialect();
    BigQueryPreparedStatement ps =
        new BigQueryPreparedStatement(picosConnection, "INSERT INTO t (col) VALUES (?)", false);

    // Built from an Instant so the expected UTC rendering does not depend on the JVM zone.
    Timestamp ts = Timestamp.from(Instant.parse("2024-01-01T12:34:56.123456789Z"));
    ps.setTimestamp(1, ts);

    QueryJobConfiguration.Builder builder = QueryJobConfiguration.newBuilder("SELECT ?");
    ps.parameterHandler.configureParameters(builder);
    QueryJobConfiguration config = builder.build();

    assertEquals(1, config.getPositionalParameters().size());
    assertEquals(
        "2024-01-01 12:34:56.123456789Z", config.getPositionalParameters().get(0).getValue());
  }

  @Test
  public void testSetTimestamp_picosDisabledTruncatesToMicroseconds() throws Exception {
    BigQueryConnection nonPicosConnection = mock(BigQueryConnection.class);
    doReturn(BigQueryConnection.SessionState.empty())
        .when(nonPicosConnection)
        .getSessionStateSnapshot();
    doReturn(false).when(nonPicosConnection).isEnableTimestampPicos();
    doReturn(BigQueryJdbcUrlUtility.DEFAULT_QUERY_DIALECT_VALUE)
        .when(nonPicosConnection)
        .getQueryDialect();
    BigQueryPreparedStatement ps =
        new BigQueryPreparedStatement(nonPicosConnection, "INSERT INTO t (col) VALUES (?)", false);

    Timestamp ts = Timestamp.from(Instant.parse("2024-01-01T12:34:56.123456789Z"));
    ps.setTimestamp(1, ts);

    QueryJobConfiguration.Builder builder = QueryJobConfiguration.newBuilder("SELECT ?");
    ps.parameterHandler.configureParameters(builder);
    QueryJobConfiguration config = builder.build();

    assertEquals(1, config.getPositionalParameters().size());
    assertEquals("2024-01-01 12:34:56.123456Z", config.getPositionalParameters().get(0).getValue());
  }

  @Test
  public void testBatchConfiguration_withEnableTimestampPicos() throws Exception {
    BigQueryConnection picosConnection = mock(BigQueryConnection.class);
    doReturn(BigQueryConnection.SessionState.empty())
        .when(picosConnection)
        .getSessionStateSnapshot();
    doReturn(true).when(picosConnection).isEnableTimestampPicos();
    doReturn(BigQueryJdbcUrlUtility.DEFAULT_QUERY_DIALECT_VALUE)
        .when(picosConnection)
        .getQueryDialect();
    BigQueryPreparedStatement ps =
        spy(
            new BigQueryPreparedStatement(
                picosConnection, "INSERT INTO t (col) VALUES (?)", false));
    doNothing().when(ps).runQueryPreservingCancel(anyString(), any(), any());
    doReturn(-1L).when(ps).getLargeUpdateCount();

    ps.setTimestamp(1, Timestamp.from(Instant.parse("2024-01-01T12:34:56.123456789Z")));
    ps.addBatch();
    ps.executeBatch();

    ArgumentCaptor<QueryJobConfiguration> captor =
        ArgumentCaptor.forClass(QueryJobConfiguration.class);
    verify(ps).runQueryPreservingCancel(anyString(), captor.capture(), any());
    QueryJobConfiguration batchConfig = captor.getValue();
    assertEquals(1, batchConfig.getPositionalParameters().size());
    assertEquals(
        "2024-01-01 12:34:56.123456789Z", batchConfig.getPositionalParameters().get(0).getValue());
  }

  @ParameterizedTest
  @ValueSource(strings = {"UTC", "America/New_York", "Asia/Kolkata"})
  public void testSetObjectLocalDateTime_bindsDigitsAsString_inAnyJvmZone(String zone)
      throws SQLException {
    TimeZone previous = TimeZone.getDefault();
    try {
      TimeZone.setDefault(TimeZone.getTimeZone(zone));
      preparedStatement.setObject(1, LocalDateTime.of(2025, 1, 1, 12, 34, 56, 123_000_000));
      assertEquals(
          "2025-01-01 12:34:56.123000", preparedStatement.parameterHandler.getParameter(1));
      assertEquals(StandardSQLTypeName.STRING, preparedStatement.parameterHandler.getSqlType(1));
    } finally {
      TimeZone.setDefault(previous);
    }
  }

  @Test
  public void testSetObjectLocalDateTime_zeroSecondsStillHasFullDigits() throws SQLException {
    // LocalDateTime.toString() would print "2025-01-01T12:00"; BigQuery needs full HH:mm:ss.SSSSSS.
    preparedStatement.setObject(1, LocalDateTime.of(2025, 1, 1, 12, 0));
    assertEquals("2025-01-01 12:00:00.000000", preparedStatement.parameterHandler.getParameter(1));
  }

  @Test
  public void testSetters_recordParameterBindingFeatureOncePerStatement() throws SQLException {
    // DRIVER_FEATURE_PARAMETER_BINDING is an adoption signal: one record per prepared statement,
    // regardless of how many setX calls are made or which handler overload they use.
    try (MockedStatic<TelemetryManager> telemetry = mockStatic(TelemetryManager.class)) {
      preparedStatement.setInt(1, 42);
      preparedStatement.setLong(2, 42L);
      preparedStatement.setString(3, "x");
      preparedStatement.setNull(4, Types.VARCHAR);
      telemetry.verify(
          () -> TelemetryManager.recordFeatureUsage(DriverFeature.DRIVER_FEATURE_PARAMETER_BINDING),
          times(1));
    }
  }

  @Test
  public void testExecuteBatch_success_recordsBatchOperationsOnce() throws SQLException {
    // Standard (non-Write-API) batch path. Stub the query run so no BigQuery client is needed.
    BigQueryPreparedStatement spy = spy(preparedStatement);
    doReturn(null).when(spy).getStandardBatchJobConfiguration(anyString(), anyList(), any());
    doNothing().when(spy).runQueryPreservingCancel(anyString(), any(), any());
    doReturn(-1L).when(spy).getLargeUpdateCount();
    for (int i = 1; i <= 5; i++) {
      spy.setInt(i, i);
    }
    spy.addBatch();

    try (MockedStatic<TelemetryManager> telemetry = mockStatic(TelemetryManager.class)) {
      spy.executeBatch();
      telemetry.verify(
          () -> TelemetryManager.recordFeatureUsage(DriverFeature.DRIVER_FEATURE_BATCH_OPERATIONS),
          times(1));
    }
  }

  @Test
  public void testExecuteBatch_failure_doesNotRecordBatchOperations() throws SQLException {
    // Regression guard: BATCH_OPERATIONS is success-only; the failure is already captured by
    // the StatementExecution status, so recording the feature here would double-report it.
    BigQueryPreparedStatement spy = spy(preparedStatement);
    doReturn(null).when(spy).getStandardBatchJobConfiguration(anyString(), anyList(), any());
    BigQueryException root =
        new BigQueryException(
            429, "rate limited", new BigQueryError("rateLimitExceeded", null, "rate limited"));
    BigQueryJdbcException failure = new BigQueryJdbcException("simulated batch failure", root);
    doThrow(failure).when(spy).runQueryPreservingCancel(anyString(), any(), any());
    for (int i = 1; i <= 5; i++) {
      spy.setInt(i, i);
    }
    spy.addBatch();

    try (MockedStatic<TelemetryManager> telemetry = mockStatic(TelemetryManager.class)) {
      BigQueryJdbcException thrown = assertThrows(BigQueryJdbcException.class, spy::executeBatch);
      assertSame(failure, thrown.getCause());
      assertEquals("53000", thrown.getSQLState());
      assertSame(root, thrown.getBigQueryException());
      telemetry.verify(
          () -> TelemetryManager.recordFeatureUsage(DriverFeature.DRIVER_FEATURE_BATCH_OPERATIONS),
          never());
    }
  }

  @Test
  public void testExecuteBatch_writeApiFailure_recordsErrorStatusAndNoBatchFeature()
      throws SQLException {
    // Write API branch. When bulkInsertWithWriteAPI throws an unchecked ApiException, executeBatch
    // must wrap it in BigQueryJdbcException (JDBC 4.3), record STATUS_ERROR with the HTTP status
    // code, and not count as a BATCH_OPERATIONS feature use.
    BigQueryPreparedStatement spy = spy(preparedStatement);
    doReturn(true).when(spy).useWriteAPI(any(), anyList());
    ApiException apiException =
        ApiExceptionFactory.createException(
            "write failed", null, GrpcStatusCode.of(io.grpc.Status.Code.PERMISSION_DENIED), false);
    when(connection.getBigQueryWriteClient()).thenThrow(apiException);
    for (int i = 1; i <= 5; i++) {
      spy.setInt(i, i);
    }
    spy.addBatch();

    try (MockedStatic<TelemetryManager> telemetry =
        mockStatic(TelemetryManager.class, CALLS_REAL_METHODS)) {
      assertThrows(BigQueryJdbcException.class, spy::executeBatch);
      ArgumentCaptor<StatementExecution.Builder> execution =
          ArgumentCaptor.forClass(StatementExecution.Builder.class);
      telemetry.verify(
          () -> TelemetryManager.recordStatementExecution(execution.capture(), anyLong()),
          times(1));
      assertEquals(Status.STATUS_ERROR, execution.getValue().getStatus());
      assertEquals(403, execution.getValue().getErrorCode());
      assertEquals(QueryApiType.QUERY_API_TYPE_WRITE_API, execution.getValue().getQueryApiType());
      telemetry.verify(
          () -> TelemetryManager.recordFeatureUsage(DriverFeature.DRIVER_FEATURE_BATCH_OPERATIONS),
          never());
    }
  }

  private BigQueryPreparedStatement createSwaInsertStatement(
      BigQueryWriteClient writeClient, int appendRowCount) throws SQLException {
    BigQuery bigQuery = mock(BigQuery.class);
    Job dryRunJob = mock(Job.class);
    QueryStatistics stats = mock(QueryStatistics.class);
    when(stats.getStatementType()).thenReturn(StatementType.INSERT);
    when(stats.getSchema()).thenReturn(Schema.of(Field.of("c", StandardSQLTypeName.INT64)));
    when(stats.getReferencedTables())
        .thenReturn(Collections.singletonList(TableId.of("p", "ds", "t")));
    when(stats.getQueryParameters()).thenReturn(Collections.singletonList(new QueryParameter()));
    when(dryRunJob.getStatistics()).thenReturn(stats);
    when(bigQuery.create(any(JobInfo.class))).thenReturn(dryRunJob);

    when(connection.getBigQuery()).thenReturn(bigQuery);
    when(connection.isAutoCommitEnabled()).thenReturn(true);
    when(connection.isEnableWriteAPI()).thenReturn(true);
    when(connection.getWriteAPIActivationRowCount()).thenReturn(1);
    when(connection.getWriteAPIAppendRowCount()).thenReturn(appendRowCount);
    when(connection.getBigQueryWriteClient()).thenReturn(writeClient);
    return new BigQueryPreparedStatement(connection, "INSERT INTO ds.t VALUES (?)", false);
  }

  private static BigQueryWriteClient committingWriteClient() {
    BigQueryWriteClient writeClient =
        mock(BigQueryWriteClient.class, withSettings().withoutAnnotations());
    BatchCommitWriteStreamsResponse commitResponse = mock(BatchCommitWriteStreamsResponse.class);
    when(commitResponse.hasCommitTime()).thenReturn(true);
    when(writeClient.batchCommitWriteStreams(any(BatchCommitWriteStreamsRequest.class)))
        .thenReturn(commitResponse);
    return writeClient;
  }

  @Test
  public void testExecuteBatch_writeApi_doesNotCloseConnectionWriteClientAcrossCalls()
      throws Exception {
    BigQueryWriteClient writeClient = committingWriteClient();
    try (BigQueryPreparedStatement stmt = createSwaInsertStatement(writeClient, 500);
        MockedConstruction<BigQueryJdbcBulkInsertWriter> mocked =
            mockConstruction(
                BigQueryJdbcBulkInsertWriter.class,
                (mockWriter, context) -> {
                  when(mockWriter.initialize(any(), any(), any(), any()))
                      .thenReturn(StreamValidationResult.COMPATIBLE);
                  when(mockWriter.getPreparedSchema())
                      .thenReturn(WriteApiProtoEncoderTest.singleIntPreparedSchema("c"));
                  when(mockWriter.getStreamName())
                      .thenReturn("projects/p/datasets/ds/tables/t/streams/s" + context.getCount());
                  when(mockWriter.cleanup(any(BigQueryWriteClient.class))).thenReturn(1L);
                })) {
      stmt.setInt(1, 10);
      stmt.addBatch();
      assertArrayEquals(new int[] {1}, stmt.executeBatch());

      stmt.setInt(1, 20);
      stmt.addBatch();
      assertArrayEquals(new int[] {1}, stmt.executeBatch());

      assertEquals(2, mocked.constructed().size());
      verify(mocked.constructed().get(0), times(1)).closeQuietly(null);
      verify(mocked.constructed().get(1), times(1)).closeQuietly(null);
    }

    ArgumentCaptor<BatchCommitWriteStreamsRequest> commitCaptor =
        ArgumentCaptor.forClass(BatchCommitWriteStreamsRequest.class);
    verify(writeClient, times(2)).batchCommitWriteStreams(commitCaptor.capture());
    assertEquals(
        Collections.singletonList("projects/p/datasets/ds/tables/t/streams/s1"),
        commitCaptor.getAllValues().get(0).getWriteStreamsList());
    assertEquals(
        Collections.singletonList("projects/p/datasets/ds/tables/t/streams/s2"),
        commitCaptor.getAllValues().get(1).getWriteStreamsList());
    verify(writeClient, never()).close();
  }

  @Test
  public void testExecuteBatch_writeApi_appendFailureClosesWriterAndClearsRemainingBatch()
      throws Exception {
    BigQueryWriteClient writeClient = committingWriteClient();
    RuntimeException appendFailure = new RuntimeException("append failed");
    try (BigQueryPreparedStatement stmt = createSwaInsertStatement(writeClient, 2);
        MockedConstruction<BigQueryJdbcBulkInsertWriter> mocked =
            mockConstruction(
                BigQueryJdbcBulkInsertWriter.class,
                (mockWriter, context) -> {
                  when(mockWriter.initialize(any(), any(), any(), any()))
                      .thenReturn(StreamValidationResult.COMPATIBLE);
                  when(mockWriter.getPreparedSchema())
                      .thenReturn(WriteApiProtoEncoderTest.singleIntPreparedSchema("c"));
                  if (context.getCount() == 1) {
                    doThrow(appendFailure).when(mockWriter).append(any(ProtoRows.class), anyLong());
                  } else {
                    when(mockWriter.getStreamName())
                        .thenReturn("projects/p/datasets/ds/tables/t/streams/s2");
                    when(mockWriter.cleanup(any(BigQueryWriteClient.class))).thenReturn(1L);
                  }
                })) {
      stmt.setInt(1, 10);
      stmt.addBatch();
      stmt.setInt(1, 20);
      stmt.addBatch();
      stmt.setInt(1, 30);
      stmt.addBatch();

      BigQueryJdbcException thrown = assertThrows(BigQueryJdbcException.class, stmt::executeBatch);
      assertSame(appendFailure, thrown.getCause());
      assertEquals(1, mocked.constructed().size());
      verify(mocked.constructed().get(0), times(1)).closeQuietly(thrown);
      verify(writeClient, never()).close();
      verify(writeClient, never())
          .batchCommitWriteStreams(any(BatchCommitWriteStreamsRequest.class));

      // Unpolled rows from the failed batch must not remain queued for the next executeBatch().
      assertArrayEquals(new int[0], stmt.executeBatch());

      stmt.setInt(1, 99);
      stmt.addBatch();
      assertArrayEquals(new int[] {1}, stmt.executeBatch());

      assertEquals(2, mocked.constructed().size());
      ArgumentCaptor<ProtoRows> payloadCaptor = ArgumentCaptor.forClass(ProtoRows.class);
      verify(mocked.constructed().get(1)).append(payloadCaptor.capture(), anyLong());
      assertEquals(1, payloadCaptor.getValue().getSerializedRowsCount());
      PreparedSchema prepared = WriteApiProtoEncoderTest.singleIntPreparedSchema("c");
      DynamicMessage decoded =
          DynamicMessage.parseFrom(
              prepared.descriptor, payloadCaptor.getValue().getSerializedRows(0));
      assertEquals(99L, decoded.getField(prepared.descriptor.findFieldByName("c")));
      verify(mocked.constructed().get(1), times(1)).closeQuietly(null);
    }
  }

  @Test
  public void testExecuteBatch_writeApi_initializeFailureClosesWriterAndClearsBatch()
      throws Exception {
    BigQueryWriteClient writeClient =
        mock(BigQueryWriteClient.class, withSettings().withoutAnnotations());
    IOException initFailure = new IOException("createWriteStream failed");
    try (BigQueryPreparedStatement stmt = createSwaInsertStatement(writeClient, 500);
        MockedConstruction<BigQueryJdbcBulkInsertWriter> mocked =
            mockConstruction(
                BigQueryJdbcBulkInsertWriter.class,
                (mockWriter, context) ->
                    doThrow(initFailure).when(mockWriter).initialize(any(), any(), any(), any()))) {
      stmt.setInt(1, 10);
      stmt.addBatch();

      BigQueryJdbcException thrown = assertThrows(BigQueryJdbcException.class, stmt::executeBatch);
      assertSame(initFailure, thrown.getCause());
      assertEquals(1, mocked.constructed().size());
      verify(mocked.constructed().get(0), times(1)).closeQuietly(thrown);
      verify(writeClient, never()).close();

      assertArrayEquals(new int[0], stmt.executeBatch());
      assertEquals(1, mocked.constructed().size());
    }
  }

  @Test
  public void testExecuteBatch_internalStatement_recordsNothing() throws SQLException {
    BigQueryPreparedStatement spy =
        spy(new BigQueryPreparedStatement(connection, "SELECT ?", false, false));
    doReturn(null).when(spy).getStandardBatchJobConfiguration(anyString(), anyList(), any());
    doNothing().when(spy).runQueryPreservingCancel(anyString(), any(), any());
    doReturn(-1L).when(spy).getLargeUpdateCount();
    spy.setInt(1, 1);
    spy.addBatch();

    try (MockedStatic<TelemetryManager> telemetry = mockStatic(TelemetryManager.class)) {
      spy.executeBatch();
      telemetry.verifyNoInteractions();
    }
  }

  @Test
  public void testGetMetaData_recordsResultSetMetadataRetrievalOncePerStatement()
      throws SQLException {
    preparedStatement.resultSchema = Schema.of(Field.of("c", StandardSQLTypeName.INT64));
    try (MockedStatic<TelemetryManager> telemetry = mockStatic(TelemetryManager.class)) {
      preparedStatement.getMetaData();
      preparedStatement.getMetaData();
      telemetry.verify(
          () ->
              TelemetryManager.recordFeatureUsage(
                  DriverFeature.DRIVER_FEATURE_METADATA_RETRIEVAL,
                  "DRIVER_FEATURE_RESULTSET_METADATA_RETRIEVAL"),
          times(1));
    }
  }

  @Test
  public void testGetMetaData_noResultSchema_returnsNullAndRecordsNothing() throws SQLException {
    // JDBC: null for a statement that produces no result set. No metadata, no record.
    preparedStatement.resultSchema = null;
    try (MockedStatic<TelemetryManager> telemetry = mockStatic(TelemetryManager.class)) {
      assertNull(preparedStatement.getMetaData());
      telemetry.verifyNoInteractions();
    }
  }

  @Test
  public void testGetMetaData_internalStatement_recordsNothing() throws SQLException {
    BigQueryPreparedStatement internal =
        new BigQueryPreparedStatement(connection, "SELECT ?", false, false);
    internal.resultSchema = Schema.of(Field.of("c", StandardSQLTypeName.INT64));
    try (MockedStatic<TelemetryManager> telemetry = mockStatic(TelemetryManager.class)) {
      assertNotNull(internal.getMetaData());
      telemetry.verifyNoInteractions();
    }
  }

  @Test
  public void testSkipDryRun_bypassesDryRunAndResolvesParametersFromSql() throws SQLException {
    BigQuery mockBigQuery = mock(BigQuery.class);
    when(connection.getBigQuery()).thenReturn(mockBigQuery);

    BigQueryPreparedStatement skipDryRunStmt =
        new BigQueryPreparedStatement(connection, "SELECT ?, ?", true);
    verify(mockBigQuery, never()).create(any(JobInfo.class));
    assertEquals(2, skipDryRunStmt.parameterCount);

    skipDryRunStmt.setString(1, "first");
    skipDryRunStmt.setString(2, "second");
    QueryJobConfiguration.Builder configBuilder = QueryJobConfiguration.newBuilder("SELECT ?, ?");
    skipDryRunStmt.parameterHandler.configureParameters(configBuilder);
    QueryJobConfiguration config = configBuilder.build();
    assertEquals(2, config.getPositionalParameters().size());
    assertEquals("first", config.getPositionalParameters().get(0).getValue());
    assertEquals("second", config.getPositionalParameters().get(1).getValue());

    new BigQueryPreparedStatement(connection, "SELECT ?", false);
    verify(mockBigQuery).create(any(JobInfo.class));
  }

  @Test
  public void testConstructor_dryRunPreservesMetadataAndCountsNonLiteralPlaceholders()
      throws SQLException {
    BigQuery mockBigQuery = mock(BigQuery.class);
    Job dryRunJob = mock(Job.class);
    QueryStatistics stats = mock(QueryStatistics.class);
    when(stats.getStatementType()).thenReturn(StatementType.SELECT);
    when(stats.getSchema()).thenReturn(Schema.of(Field.of("marker", StandardSQLTypeName.STRING)));
    when(stats.getQueryParameters()).thenReturn(Collections.emptyList());
    when(dryRunJob.getStatistics()).thenReturn(stats);
    when(mockBigQuery.create(any(JobInfo.class))).thenReturn(dryRunJob);
    when(connection.getBigQuery()).thenReturn(mockBigQuery);

    try (BigQueryPreparedStatement selectLiteralQuestionMark =
        new BigQueryPreparedStatement(connection, "SELECT '?' AS marker", false)) {
      assertEquals(0, selectLiteralQuestionMark.getParameterMetaData().getParameterCount());
      assertEquals(1, selectLiteralQuestionMark.getMetaData().getColumnCount());
      verify(mockBigQuery, times(1)).create(any(JobInfo.class));
    }

    when(mockBigQuery.create(any(JobInfo.class))).thenThrow(new RuntimeException("dry run failed"));
    try (BigQueryPreparedStatement oneParam =
            new BigQueryPreparedStatement(connection, "SELECT '?', ? -- ?", false);
        BigQueryPreparedStatement literalOnly =
            new BigQueryPreparedStatement(connection, "SELECT '?' -- ?", false)) {
      assertEquals(1, oneParam.getParameterMetaData().getParameterCount());
      assertEquals(0, literalOnly.getParameterMetaData().getParameterCount());
    }
  }

  @Test
  public void testExecuteBatch_sqlPath_terminatesStatementsAndAssertsJobConfig()
      throws SQLException {
    String sqlWithComment = "INSERT INTO ds.t VALUES (?) -- tail";
    try (BigQueryPreparedStatement stmt =
        spy(new BigQueryPreparedStatement(connection, sqlWithComment, true))) {
      doNothing().when(stmt).runQueryPreservingCancel(anyString(), any(), any());
      doReturn(-1L).when(stmt).getLargeUpdateCount();
      stmt.setInt(1, 1);
      stmt.addBatch();
      stmt.setInt(1, 2);
      stmt.addBatch();
      stmt.executeBatch();

      ArgumentCaptor<QueryJobConfiguration> configCaptor =
          ArgumentCaptor.forClass(QueryJobConfiguration.class);
      verify(stmt).runQueryPreservingCancel(anyString(), configCaptor.capture(), any());
      assertEquals(
          sqlWithComment + "\n;" + sqlWithComment + "\n;", configCaptor.getValue().getQuery());
      assertEquals(2, configCaptor.getValue().getPositionalParameters().size());
    }
  }

  @Test
  public void testExecuteBatch_sqlPath_rejectsUnterminatedOrEmptySql() throws SQLException {
    try (BigQueryPreparedStatement unterminated =
        spy(new BigQueryPreparedStatement(connection, "INSERT INTO ds.t SELECT '", true))) {
      unterminated.addBatch();
      unterminated.addBatch();
      assertThrows(BigQueryJdbcException.class, unterminated::executeBatch);
      verify(unterminated, never()).runQueryPreservingCancel(anyString(), any(), any());
      assertArrayEquals(new int[0], unterminated.executeBatch());
    }

    try (BigQueryPreparedStatement empty =
        spy(new BigQueryPreparedStatement(connection, "", true))) {
      empty.addBatch();
      assertThrows(BigQueryJdbcException.class, empty::executeBatch);
      verify(empty, never()).runQueryPreservingCancel(anyString(), any(), any());
    }
  }

  @Test
  public void testPlanSqlChunks_enforcesSoftAndHardBounds() throws SQLException {
    assertThrows(
        BigQueryJdbcException.class,
        () ->
            BigQueryPreparedStatement.planSqlChunks(
                Strings.repeat("a", 1_048_577),
                Collections.singletonList(new ArrayList<>()),
                false));

    // Single row in (1 MB, 1,048,576] stays verbatim without adding a semicolon.
    String maxSql = "SELECT '" + Strings.repeat("a", 1_048_567) + "'";
    try (BigQueryPreparedStatement maxStmt =
        spy(new BigQueryPreparedStatement(connection, maxSql, true))) {
      doNothing().when(maxStmt).runQueryPreservingCancel(anyString(), any(), any());
      doReturn(-1L).when(maxStmt).getLargeUpdateCount();
      maxStmt.addBatch();
      maxStmt.executeBatch();
      ArgumentCaptor<String> sqlCaptor = ArgumentCaptor.forClass(String.class);
      verify(maxStmt).runQueryPreservingCancel(sqlCaptor.capture(), any(), any());
      assertEquals(maxSql, sqlCaptor.getValue());
    }

    // 6,000 parameter-free 400 KB rows plan as 3,000 2-row chunks without retaining 3,000 strings.
    String largeSql = "SELECT '" + Strings.repeat("b", 399_990) + "';";
    List<ArrayList<BigQueryJdbcParameter>> sixThousand =
        Collections.nCopies(6_000, new ArrayList<>());
    List<BigQueryPreparedStatement.SqlChunk> largeChunks =
        BigQueryPreparedStatement.planSqlChunks(largeSql, sixThousand, false);
    assertEquals(3_000, largeChunks.size());

    // > 10,000 params or > 10 MB estimated request size rejected before chunk 1.
    ArrayList<BigQueryJdbcParameter> tooManyParams = new ArrayList<>();
    for (int i = 0; i < 10_001; i++) {
      tooManyParams.add(boundParam(i, 1, Integer.class, StandardSQLTypeName.INT64));
    }
    assertThrows(
        BigQueryJdbcException.class,
        () ->
            BigQueryPreparedStatement.planSqlChunks(
                "SELECT ?", Collections.singletonList(tooManyParams), false));

    // Single row in (8 MB, 10 MB] is emitted alone; > 10 MB (base64 BYTES) is rejected.
    assertEquals(
        1,
        BigQueryPreparedStatement.planSqlChunks(
                "INSERT INTO t VALUES (?)",
                Collections.singletonList(
                    singleParamRow(
                        Strings.repeat("x", 9_000_000), String.class, StandardSQLTypeName.STRING)),
                false)
            .size());

    BigQueryJdbcException oversizeEx =
        assertThrows(
            BigQueryJdbcException.class,
            () ->
                BigQueryPreparedStatement.planSqlChunks(
                    "INSERT INTO t VALUES (?)",
                    Arrays.asList(
                        new ArrayList<>(),
                        singleParamRow(
                            new byte[7_600_000], byte[].class, StandardSQLTypeName.BYTES)),
                    false));
    assertTrue(oversizeEx.getMessage().contains("row 2"));

    // Repeated 3 MB byte[] shares one snapshot across addBatch() and stops before allocating ~3 GB.
    byte[] sharedChunk = new byte[3_000_000];
    String wideSql =
        "INSERT INTO ds.t VALUES (" + String.join(",", Collections.nCopies(1_024, "?")) + ")";
    try (BigQueryPreparedStatement wideStmt =
        spy(new BigQueryPreparedStatement(connection, wideSql, true))) {
      for (int i = 1; i <= 1_024; i++) {
        wideStmt.setBytes(i, sharedChunk);
      }
      wideStmt.addBatch();
      assertThrows(BigQueryJdbcException.class, wideStmt::executeBatch);
      verify(wideStmt, never()).runQueryPreservingCancel(anyString(), any(), any());
    }

    // 10,001 single-param rows split into 10,000 + 1.
    List<ArrayList<BigQueryJdbcParameter>> manyRows = new ArrayList<>(10_001);
    for (int i = 0; i < 10_001; i++) {
      manyRows.add(singleParamRow(i, Integer.class, StandardSQLTypeName.INT64));
    }
    List<BigQueryPreparedStatement.SqlChunk> paramChunks =
        BigQueryPreparedStatement.planSqlChunks("INSERT INTO t VALUES (?)", manyRows, false);
    assertEquals(2, paramChunks.size());
    assertEquals(10_000, paramChunks.get(0).rowCount);
    assertEquals(10_000, paramChunks.get(1).startRow);

    // 450 KB raw SQL (2 rows = 900 KB <= 1 MB) expands to 2.7 MB JSON + 1.5 MB param = 4.2 MB/row.
    String escapedSql = "INSERT INTO t VALUES (?) -- " + Strings.repeat("\u000B", 450_000);
    ArrayList<BigQueryJdbcParameter> mediumRow =
        singleParamRow(Strings.repeat("m", 1_500_000), String.class, StandardSQLTypeName.STRING);
    assertEquals(
        2,
        BigQueryPreparedStatement.planSqlChunks(
                escapedSql, Arrays.asList(mediumRow, mediumRow), false)
            .size());

    // Unregistered STRING-mapped types (e.g. StringBuilder) are sized by their wire string.
    ArrayList<BigQueryJdbcParameter> sbRow =
        singleParamRow(
            new StringBuilder(Strings.repeat("s", 5_000_000)),
            StringBuilder.class,
            StandardSQLTypeName.STRING);
    assertEquals(
        2,
        BigQueryPreparedStatement.planSqlChunks(
                "INSERT INTO t VALUES (?)", Arrays.asList(sbRow, sbRow), false)
            .size());

    // Gson escapes U+2028 and U+2029 as 6 bytes each; oversized row 2 fails before row 1 executes.
    try (BigQueryPreparedStatement stmt =
        spy(new BigQueryPreparedStatement(connection, "INSERT INTO ds.t VALUES (?)", true))) {
      stmt.setString(1, Strings.repeat("a", 3_000_000));
      stmt.addBatch();
      stmt.setString(1, Strings.repeat("\u2028\u2029", 1_000_000));
      stmt.addBatch();
      assertThrows(BigQueryJdbcException.class, stmt::executeBatch);
      verify(stmt, never()).runQueryPreservingCancel(anyString(), any(), any());
    }
  }

  private static BigQueryJdbcParameter boundParam(
      int index, Object value, Class<?> javaType, StandardSQLTypeName sqlType) {
    BigQueryJdbcParameter param = new BigQueryJdbcParameter();
    param.setIndex(index);
    param.setValue(value);
    param.bindType(javaType, sqlType);
    return param;
  }

  private static ArrayList<BigQueryJdbcParameter> singleParamRow(
      Object value, Class<?> javaType, StandardSQLTypeName sqlType) {
    return new ArrayList<>(Collections.singletonList(boundParam(0, value, javaType, sqlType)));
  }

  @Test
  public void testExecuteBatch_sqlPath_defersSessionAndClearsQueue() throws SQLException {
    BigQueryConnection sessionConn = mock(BigQueryConnection.class);
    doReturn(true).when(sessionConn).isSessionEnabled();
    doReturn(BigQueryJdbcUrlUtility.DEFAULT_QUERY_DIALECT_VALUE)
        .when(sessionConn)
        .getQueryDialect();
    BigQueryConnection.SessionState[] state = {BigQueryConnection.SessionState.empty()};
    doAnswer(inv -> state[0]).when(sessionConn).getSessionStateSnapshot();
    String widePayload = Strings.repeat("p", 5_000_000);
    try (BigQueryPreparedStatement stmt =
        spy(new BigQueryPreparedStatement(sessionConn, "INSERT INTO ds.t VALUES (?)", true))) {
      doAnswer(
              inv -> {
                state[0] =
                    new BigQueryConnection.SessionState(
                        ConnectionProperty.of("session_id", "sess-1"),
                        Collections.emptyList(),
                        true);
                return null;
              })
          .when(stmt)
          .runQueryPreservingCancel(anyString(), any(), any());
      doReturn(1L, -1L, 1L, -1L, 1L, -1L).when(stmt).getLargeUpdateCount();
      doReturn(false).when(stmt).getMoreResults();

      stmt.setString(1, widePayload);
      stmt.addBatch();
      stmt.setString(1, widePayload);
      stmt.addBatch();
      assertArrayEquals(new int[] {1, 1}, stmt.executeBatch());

      ArgumentCaptor<QueryJobConfiguration> captor =
          ArgumentCaptor.forClass(QueryJobConfiguration.class);
      verify(stmt, times(2)).runQueryPreservingCancel(anyString(), captor.capture(), any());
      assertEquals(Boolean.TRUE, captor.getAllValues().get(0).createSession());
      assertFalse(Boolean.TRUE.equals(captor.getAllValues().get(1).createSession()));
      assertTrue(
          captor.getAllValues().get(1).getConnectionProperties().stream()
              .anyMatch(cp -> "session_id".equals(cp.getKey()) && "sess-1".equals(cp.getValue())));

      stmt.setString(1, "next");
      stmt.addBatch();
      assertArrayEquals(new int[] {1}, stmt.executeBatch());
      verify(stmt, times(3)).runQueryPreservingCancel(anyString(), any(), any());
    }
  }

  @Test
  public void testExecuteBatch_sqlPath_chunkFailureReportsOffsetsAndPreservesSqlState()
      throws SQLException {
    String widePayload = Strings.repeat("p", 5_000_000);
    BigQueryException bqFailure =
        new BigQueryException(
            429, "rate limited", new BigQueryError("rateLimitExceeded", null, "rate limited"));
    try (BigQueryPreparedStatement stmt =
        spy(new BigQueryPreparedStatement(connection, "INSERT INTO ds.t VALUES (?)", true))) {
      doNothing().when(stmt).runQueryPreservingCancel(anyString(), any(), any());
      doReturn(1L, -1L, 1L).when(stmt).getLargeUpdateCount();
      doReturn(false).doThrow(bqFailure).when(stmt).getMoreResults();
      stmt.setString(1, widePayload);
      stmt.addBatch();
      stmt.setString(1, widePayload);
      stmt.addBatch();

      BigQueryJdbcException batchEx = assertThrows(BigQueryJdbcException.class, stmt::executeBatch);
      assertSame(bqFailure, batchEx.getCause());
      assertSame(bqFailure, batchEx.getBigQueryException());
      assertEquals("53000", batchEx.getSQLState());
      assertTrue(batchEx.getMessage().contains("first 1 of 2 rows executed in prior chunks"));
      assertTrue(batchEx.getMessage().contains("up to 1 more in the failing chunk"));
      assertTrue(batchEx.getMessage().contains("unless a transaction is active"));
    }
  }
}

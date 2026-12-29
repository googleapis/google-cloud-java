/*
 * Copyright 2024 Google LLC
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

import static com.google.cloud.bigquery.jdbc.utils.TestUtilities.assertColumnMetadata;
import static com.google.common.truth.Truth.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

import com.google.api.gax.paging.Page;
import com.google.cloud.bigquery.*;
import com.google.cloud.bigquery.BigQuery.DatasetField;
import com.google.cloud.bigquery.BigQuery.DatasetOption;
import com.google.cloud.bigquery.BigQuery.DatasetView;
import com.google.cloud.bigquery.exception.BigQueryJdbcException;
import com.google.cloud.bigquery.jdbc.BigQueryDatabaseMetaData.EffectiveScope;
import com.google.cloud.bigquery.jdbc.BigQueryTypeRegistry.ColumnTypeInfo;
import io.opentelemetry.api.common.AttributeKey;
import io.opentelemetry.api.trace.StatusCode;
import io.opentelemetry.context.Context;
import io.opentelemetry.sdk.testing.junit5.OpenTelemetryExtension;
import io.opentelemetry.sdk.trace.data.SpanData;
import java.io.IOException;
import java.io.InputStream;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class BigQueryDatabaseMetaDataTest {

  @RegisterExtension
  public static final OpenTelemetryExtension otelTesting = OpenTelemetryExtension.create();

  private static final DatasetOption CASE_INSENSITIVE_FIELD =
      DatasetOption.fields(DatasetField.IS_CASE_INSENSITIVE);
  private static final DatasetOption METADATA_VIEW =
      DatasetOption.datasetView(DatasetView.METADATA);

  private BigQueryConnection bigQueryConnection;
  private BigQueryDatabaseMetaData dbMetadata;
  private BigQuery bigqueryClient;
  private ExecutorService metadataExecutor;

  @BeforeEach
  public void setUp() throws SQLException {
    bigQueryConnection = mock(BigQueryConnection.class);
    bigqueryClient = mock(BigQuery.class);
    Statement mockStatement = mock(Statement.class);
    metadataExecutor = Executors.newCachedThreadPool();

    when(bigQueryConnection.getConnectionUrl()).thenReturn("jdbc:bigquery://test-project");
    when(bigQueryConnection.getBigQuery()).thenReturn(bigqueryClient);
    when(bigQueryConnection.createStatement()).thenReturn(mockStatement);
    when(bigQueryConnection.getConnectionId()).thenReturn("test-connection-id");
    when(bigQueryConnection.getTracer())
        .thenReturn(
            otelTesting
                .getOpenTelemetry()
                .getTracer(BigQueryJdbcOpenTelemetry.INSTRUMENTATION_SCOPE_NAME));
    when(bigQueryConnection.getOtelContext()).thenReturn(Context.current());

    Page<Dataset> datasetPageMock = mock(Page.class, withSettings().withoutAnnotations());
    when(bigqueryClient.listDatasets(anyString(), any())).thenReturn(datasetPageMock);

    Page<Table> tablePageMock = mock(Page.class, withSettings().withoutAnnotations());
    when(bigqueryClient.listTables(any(DatasetId.class), any())).thenReturn(tablePageMock);

    Table mockTable = mock(Table.class);
    when(bigqueryClient.getTable(any(TableId.class))).thenReturn(mockTable);
    when(bigQueryConnection.getMetadataExecutor()).thenReturn(metadataExecutor);
    when(bigQueryConnection.getExecutorService()).thenReturn(metadataExecutor);

    dbMetadata = new BigQueryDatabaseMetaData(bigQueryConnection);
  }

  @AfterEach
  public void tearDown() {
    if (metadataExecutor != null) {
      metadataExecutor.shutdownNow();
    }
  }

  private Table mockBigQueryTable(
      String project, String dataset, String table, TableDefinition.Type type, String description) {
    Table mockTable = mock(Table.class);
    TableId mockTableId = TableId.of(project, dataset, table);
    TableDefinition mockDefinition = mock(TableDefinition.class);

    when(mockTable.getTableId()).thenReturn(mockTableId);
    when(mockTable.getDefinition()).thenReturn(mockDefinition);
    when(mockDefinition.getType()).thenReturn(type);
    when(mockTable.getDescription()).thenReturn(description);

    return mockTable;
  }

  private StandardSQLDataType mockStandardSQLDataType(StandardSQLTypeName typeKind) {
    StandardSQLDataType mockDataType = mock(StandardSQLDataType.class);
    when(mockDataType.getTypeKind()).thenReturn(typeKind.name());
    return mockDataType;
  }

  private RoutineArgument mockRoutineArgument(String name, StandardSQLTypeName type, String mode) {
    RoutineArgument mockArg = mock(RoutineArgument.class);
    when(mockArg.getName()).thenReturn(name);
    StandardSQLDataType mockDataType = mockStandardSQLDataType(type);
    when(mockArg.getDataType()).thenReturn(mockDataType);
    when(mockArg.getMode()).thenReturn(mode); // "IN", "OUT", "INOUT", or null
    return mockArg;
  }

  private Routine mockBigQueryRoutineWithArgs(
      String project,
      String dataset,
      String routineName,
      String routineType,
      String description,
      List<RoutineArgument> arguments) {
    Routine mockRoutine = mock(Routine.class);
    RoutineId mockRoutineId = RoutineId.of(project, dataset, routineName);
    when(mockRoutine.getRoutineId()).thenReturn(mockRoutineId);
    when(mockRoutine.getRoutineType()).thenReturn(routineType);
    when(mockRoutine.getDescription()).thenReturn(description);
    if (arguments != null) {
      when(mockRoutine.getArguments()).thenReturn(arguments);
    } else {
      when(mockRoutine.getArguments()).thenReturn(Collections.emptyList());
    }
    return mockRoutine;
  }

  private StandardSQLTableType mockStandardSQLTableType(List<StandardSQLField> columns) {
    StandardSQLTableType mockTableType = mock(StandardSQLTableType.class);
    when(mockTableType.getColumns()).thenReturn(columns);
    return mockTableType;
  }

  private StandardSQLField mockStandardSQLField(String name, StandardSQLTypeName type) {
    StandardSQLField mockField = mock(StandardSQLField.class);
    StandardSQLDataType mockedDataType = mockStandardSQLDataType(type);
    when(mockField.getName()).thenReturn(name);
    when(mockField.getDataType()).thenReturn(mockedDataType);
    return mockField;
  }

  @Test
  public void testBigqueryDatabaseMetaDataGetters() throws SQLException {
    BigQueryDatabaseMetaData dbMetadata = new BigQueryDatabaseMetaData(bigQueryConnection);
    assertEquals("GoogleJDBCDriverForGoogleBigQuery", dbMetadata.getDriverName());
    assertEquals("Google BigQuery", dbMetadata.getDatabaseProductName());
    assertEquals("2.0", dbMetadata.getDatabaseProductVersion());
    assertEquals("Dataset", dbMetadata.getSchemaTerm());
    assertEquals("Procedure", dbMetadata.getProcedureTerm());
    assertEquals("Project", dbMetadata.getCatalogTerm());
  }

  @Test
  public void testMapBigQueryTypeToJdbc_ScalarTypes() {
    // INT64 -> BIGINT
    Field fieldInt64 =
        Field.newBuilder("test_int", StandardSQLTypeName.INT64)
            .setMode(Field.Mode.NULLABLE)
            .build();
    ColumnTypeInfo infoInt64 = dbMetadata.mapBigQueryTypeToJdbc(fieldInt64);
    assertEquals(Types.BIGINT, infoInt64.jdbcType);
    assertEquals("INT64", infoInt64.typeName);
    assertEquals(Integer.valueOf(19), infoInt64.columnSize);
    assertEquals(Integer.valueOf(0), infoInt64.decimalDigits);
    assertEquals(Integer.valueOf(10), infoInt64.numPrecRadix);

    // STRING -> NVARCHAR
    Field fieldString =
        Field.newBuilder("test_string", StandardSQLTypeName.STRING)
            .setMode(Field.Mode.NULLABLE)
            .build();
    ColumnTypeInfo infoString = dbMetadata.mapBigQueryTypeToJdbc(fieldString);
    assertEquals(Types.NVARCHAR, infoString.jdbcType);
    assertEquals("STRING", infoString.typeName);
    assertNull(infoString.columnSize);
    assertNull(infoString.decimalDigits);
    assertNull(infoString.numPrecRadix);

    // BOOL -> BOOLEAN
    Field fieldBool =
        Field.newBuilder("test_bool", StandardSQLTypeName.BOOL)
            .setMode(Field.Mode.NULLABLE)
            .build();
    ColumnTypeInfo infoBool = dbMetadata.mapBigQueryTypeToJdbc(fieldBool);
    assertEquals(Types.BOOLEAN, infoBool.jdbcType);
    assertEquals("BOOL", infoBool.typeName);
    assertEquals(Integer.valueOf(1), infoBool.columnSize);

    // BYTES -> VARBINARY
    Field fieldBytes =
        Field.newBuilder("test_bytes", StandardSQLTypeName.BYTES)
            .setMode(Field.Mode.NULLABLE)
            .build();
    ColumnTypeInfo infoBytes = dbMetadata.mapBigQueryTypeToJdbc(fieldBytes);
    assertEquals(Types.VARBINARY, infoBytes.jdbcType);
    assertEquals("BYTES", infoBytes.typeName);
    assertNull(infoBytes.columnSize);

    // TIMESTAMP -> TIMESTAMP
    Field fieldTimestamp =
        Field.newBuilder("test_ts", StandardSQLTypeName.TIMESTAMP)
            .setMode(Field.Mode.NULLABLE)
            .build();
    ColumnTypeInfo infoTimestamp = dbMetadata.mapBigQueryTypeToJdbc(fieldTimestamp);
    assertEquals(Types.TIMESTAMP, infoTimestamp.jdbcType);
    assertEquals("TIMESTAMP", infoTimestamp.typeName);
    assertEquals(Integer.valueOf(26), infoTimestamp.columnSize);
    assertEquals(Integer.valueOf(6), infoTimestamp.decimalDigits);
    assertNull(infoTimestamp.numPrecRadix);

    // DATETIME -> TIMESTAMP
    Field fieldDateTime =
        Field.newBuilder("test_dt", StandardSQLTypeName.DATETIME)
            .setMode(Field.Mode.NULLABLE)
            .build();
    ColumnTypeInfo infoDateTime = dbMetadata.mapBigQueryTypeToJdbc(fieldDateTime);
    assertEquals(Types.TIMESTAMP, infoDateTime.jdbcType);
    assertEquals("DATETIME", infoDateTime.typeName);
    assertEquals(Integer.valueOf(26), infoDateTime.columnSize);
    assertEquals(Integer.valueOf(6), infoDateTime.decimalDigits);
    assertNull(infoDateTime.numPrecRadix);

    // NUMERIC -> NUMERIC
    Field fieldNumeric =
        Field.newBuilder("test_num", StandardSQLTypeName.NUMERIC)
            .setMode(Field.Mode.NULLABLE)
            .build();
    ColumnTypeInfo infoNumeric = dbMetadata.mapBigQueryTypeToJdbc(fieldNumeric);
    assertEquals(Types.NUMERIC, infoNumeric.jdbcType);
    assertEquals("NUMERIC", infoNumeric.typeName);
    assertEquals(Integer.valueOf(38), infoNumeric.columnSize);
    assertEquals(Integer.valueOf(9), infoNumeric.decimalDigits);
    assertEquals(Integer.valueOf(10), infoNumeric.numPrecRadix);

    // BIGNUMERIC -> NUMERIC
    Field fieldBigNumeric =
        Field.newBuilder("test_bignum", StandardSQLTypeName.BIGNUMERIC)
            .setMode(Field.Mode.NULLABLE)
            .build();
    ColumnTypeInfo infoBigNumeric = dbMetadata.mapBigQueryTypeToJdbc(fieldBigNumeric);
    assertEquals(Types.NUMERIC, infoBigNumeric.jdbcType);
    assertEquals("BIGNUMERIC", infoBigNumeric.typeName);
    assertEquals(Integer.valueOf(77), infoBigNumeric.columnSize);
    assertEquals(Integer.valueOf(38), infoBigNumeric.decimalDigits);
    assertEquals(Integer.valueOf(10), infoBigNumeric.numPrecRadix);

    // GEOGRAPHY -> OTHER
    Field fieldGeo =
        Field.newBuilder("test_geo", StandardSQLTypeName.GEOGRAPHY)
            .setMode(Field.Mode.NULLABLE)
            .build();
    ColumnTypeInfo infoGeo = dbMetadata.mapBigQueryTypeToJdbc(fieldGeo);
    assertEquals(Types.OTHER, infoGeo.jdbcType);
    assertEquals("GEOGRAPHY", infoGeo.typeName);
    assertNull(infoGeo.columnSize);

    // JSON -> OTHER
    Field fieldJson =
        Field.newBuilder("test_json", StandardSQLTypeName.JSON)
            .setMode(Field.Mode.NULLABLE)
            .build();
    ColumnTypeInfo infoJson = dbMetadata.mapBigQueryTypeToJdbc(fieldJson);
    assertEquals(Types.OTHER, infoJson.jdbcType);
    assertEquals("JSON", infoJson.typeName);
    assertNull(infoJson.columnSize);

    // INTERVAL -> OTHER
    Field fieldInterval =
        Field.newBuilder("test_interval", StandardSQLTypeName.INTERVAL)
            .setMode(Field.Mode.NULLABLE)
            .build();
    ColumnTypeInfo infoInterval = dbMetadata.mapBigQueryTypeToJdbc(fieldInterval);
    assertEquals(Types.OTHER, infoInterval.jdbcType);
    assertEquals("INTERVAL", infoInterval.typeName);
    assertNull(infoInterval.columnSize);

    // DATE
    Field fieldDate =
        Field.newBuilder("test_date", StandardSQLTypeName.DATE)
            .setMode(Field.Mode.NULLABLE)
            .build();
    ColumnTypeInfo infoDate = dbMetadata.mapBigQueryTypeToJdbc(fieldDate);
    assertEquals(Types.DATE, infoDate.jdbcType);
    assertEquals("DATE", infoDate.typeName);
    assertEquals(Integer.valueOf(10), infoDate.columnSize);
    assertEquals(Integer.valueOf(0), infoDate.decimalDigits);

    // TIME
    Field fieldTime =
        Field.newBuilder("test_time", StandardSQLTypeName.TIME)
            .setMode(Field.Mode.NULLABLE)
            .build();
    ColumnTypeInfo infoTime = dbMetadata.mapBigQueryTypeToJdbc(fieldTime);
    assertEquals(Types.TIME, infoTime.jdbcType);
    assertEquals("TIME", infoTime.typeName);
    assertEquals(Integer.valueOf(15), infoTime.columnSize);
    assertEquals(Integer.valueOf(6), infoTime.decimalDigits);

    // STRUCT
    Field fieldStruct =
        Field.newBuilder(
                "test_struct",
                StandardSQLTypeName.STRUCT,
                Field.of("sub_field", StandardSQLTypeName.STRING))
            .setMode(Field.Mode.NULLABLE)
            .build();
    ColumnTypeInfo infoStruct = dbMetadata.mapBigQueryTypeToJdbc(fieldStruct);
    assertEquals(Types.STRUCT, infoStruct.jdbcType);
    assertEquals("STRUCT", infoStruct.typeName);
  }

  @ParameterizedTest
  @MethodSource("repeatedArrayFieldProvider")
  void testMapBigQueryTypeToJdbc_ArrayType(Field fieldArray) {
    ColumnTypeInfo infoArray = dbMetadata.mapBigQueryTypeToJdbc(fieldArray);
    assertEquals(Types.ARRAY, infoArray.jdbcType);
    assertEquals("ARRAY", infoArray.typeName);
    assertNull(infoArray.columnSize);
    assertNull(infoArray.decimalDigits);
    assertNull(infoArray.numPrecRadix);
  }

  private static Stream<Field> repeatedArrayFieldProvider() {
    return Stream.of(
        Field.newBuilder("test_array", StandardSQLTypeName.STRING)
            .setMode(Field.Mode.REPEATED)
            .build(),
        Field.newBuilder("test_array_bounded_str", StandardSQLTypeName.STRING)
            .setMode(Field.Mode.REPEATED)
            .setMaxLength(50L)
            .build(),
        Field.newBuilder("test_array_bounded_num", StandardSQLTypeName.NUMERIC)
            .setMode(Field.Mode.REPEATED)
            .setPrecision(10L)
            .setScale(2L)
            .build());
  }

  @ParameterizedTest
  @MethodSource("parameterizedFieldTypeProvider")
  void testMapBigQueryTypeToJdbc_parameterizedTypes(
      Field field,
      int expectedJdbcType,
      String expectedTypeName,
      Integer expectedColumnSize,
      Integer expectedDecimalDigits,
      Integer expectedRadix) {
    ColumnTypeInfo info = dbMetadata.mapBigQueryTypeToJdbc(field);
    assertEquals(expectedJdbcType, info.jdbcType);
    assertEquals(expectedTypeName, info.typeName);
    assertEquals(expectedColumnSize, info.columnSize);
    assertEquals(expectedDecimalDigits, info.decimalDigits);
    assertEquals(expectedRadix, info.numPrecRadix);
  }

  private static Stream<Arguments> parameterizedFieldTypeProvider() {
    return Stream.of(
        Arguments.of(
            Field.newBuilder("str_50", StandardSQLTypeName.STRING).setMaxLength(50L).build(),
            Types.NVARCHAR,
            "STRING",
            50,
            null,
            null),
        Arguments.of(
            Field.newBuilder("str_max", StandardSQLTypeName.STRING)
                .setMaxLength(Long.MAX_VALUE)
                .build(),
            Types.NVARCHAR,
            "STRING",
            Integer.MAX_VALUE,
            null,
            null),
        Arguments.of(
            Field.newBuilder("bytes_50", StandardSQLTypeName.BYTES).setMaxLength(50L).build(),
            Types.VARBINARY,
            "BYTES",
            50,
            null,
            null),
        Arguments.of(
            Field.newBuilder("bytes_huge", StandardSQLTypeName.BYTES)
                .setMaxLength(5_000_000_000L)
                .build(),
            Types.VARBINARY,
            "BYTES",
            Integer.MAX_VALUE,
            null,
            null),
        Arguments.of(
            Field.newBuilder("num_10_2", StandardSQLTypeName.NUMERIC)
                .setPrecision(10L)
                .setScale(2L)
                .build(),
            Types.NUMERIC,
            "NUMERIC",
            10,
            2,
            10),
        Arguments.of(
            Field.newBuilder("num_10", StandardSQLTypeName.NUMERIC).setPrecision(10L).build(),
            Types.NUMERIC,
            "NUMERIC",
            10,
            0,
            10),
        Arguments.of(
            Field.newBuilder("bignum_40_10", StandardSQLTypeName.BIGNUMERIC)
                .setPrecision(40L)
                .setScale(10L)
                .build(),
            Types.NUMERIC,
            "BIGNUMERIC",
            40,
            10,
            10),
        Arguments.of(
            Field.newBuilder("bignum_30", StandardSQLTypeName.BIGNUMERIC).setPrecision(30L).build(),
            Types.NUMERIC,
            "BIGNUMERIC",
            30,
            0,
            10));
  }

  @Test
  public void testMapBigQueryTypeToJdbc_timestampPicos_whenEnabled() {
    when(bigQueryConnection.isEnableTimestampPicos()).thenReturn(true);
    Field fieldTimestampPicos =
        Field.newBuilder("picos_ts", StandardSQLTypeName.TIMESTAMP)
            .setTimestampPrecision(12L)
            .build();
    ColumnTypeInfo info = dbMetadata.mapBigQueryTypeToJdbc(fieldTimestampPicos);
    assertEquals(Types.VARCHAR, info.jdbcType);
    assertEquals(BigQueryTemporalUtility.TIMESTAMP_PICOSECONDS_TYPE_NAME, info.typeName);
    assertEquals(Integer.valueOf(32), info.columnSize);
    assertEquals(Integer.valueOf(12), info.decimalDigits);
    assertNull(info.numPrecRadix);
  }

  @Test
  public void testMapBigQueryTypeToJdbc_timestampPicos_whenDisabled() {
    when(bigQueryConnection.isEnableTimestampPicos()).thenReturn(false);
    Field fieldTimestampPicos =
        Field.newBuilder("picos_ts", StandardSQLTypeName.TIMESTAMP)
            .setTimestampPrecision(12L)
            .build();
    ColumnTypeInfo info = dbMetadata.mapBigQueryTypeToJdbc(fieldTimestampPicos);
    assertEquals(Types.TIMESTAMP, info.jdbcType);
    assertEquals("TIMESTAMP", info.typeName);
    assertEquals(Integer.valueOf(26), info.columnSize);
    assertEquals(Integer.valueOf(6), info.decimalDigits);
    assertNull(info.numPrecRadix);
  }

  @Test
  public void testMapBigQueryTypeToJdbc_repeatedTimestampPicos_remainsArray() {
    when(bigQueryConnection.isEnableTimestampPicos()).thenReturn(true);
    Field fieldRepeatedTimestampPicos =
        Field.newBuilder("picos_array", StandardSQLTypeName.TIMESTAMP)
            .setMode(Field.Mode.REPEATED)
            .setTimestampPrecision(12L)
            .build();
    ColumnTypeInfo info = dbMetadata.mapBigQueryTypeToJdbc(fieldRepeatedTimestampPicos);
    assertEquals(Types.ARRAY, info.jdbcType);
    assertEquals("ARRAY", info.typeName);
    assertNull(info.columnSize);
    assertNull(info.decimalDigits);
    assertNull(info.numPrecRadix);
  }

  @Test
  public void testMapBigQueryTypeToJdbc_standardTimestamp_whenPicosEnabled() {
    when(bigQueryConnection.isEnableTimestampPicos()).thenReturn(true);
    Field fieldStandardTimestamp =
        Field.newBuilder("standard_ts", StandardSQLTypeName.TIMESTAMP)
            .setTimestampPrecision(6L)
            .build();
    ColumnTypeInfo info = dbMetadata.mapBigQueryTypeToJdbc(fieldStandardTimestamp);
    assertEquals(Types.TIMESTAMP, info.jdbcType);
    assertEquals("TIMESTAMP", info.typeName);
    assertEquals(Integer.valueOf(26), info.columnSize);
    assertEquals(Integer.valueOf(6), info.decimalDigits);
    assertNull(info.numPrecRadix);
  }

  @Test
  public void testCreateColumnRow() {
    Field realField =
        Field.newBuilder("user_name", StandardSQLTypeName.STRING)
            .setMode(Field.Mode.NULLABLE)
            .setDescription("Name of the user")
            .build();

    String catalog = "test-project";
    String schema = "test_dataset";
    String table = "users";
    int ordinalPos = 3;

    List<FieldValue> row =
        dbMetadata.createColumnRow(catalog, schema, table, realField, ordinalPos);

    assertNotNull(row);
    assertEquals(24, row.size());

    assertEquals(catalog, row.get(0).getStringValue()); // 1. TABLE_CAT
    assertEquals(schema, row.get(1).getStringValue()); // 2. TABLE_SCHEM
    assertEquals(table, row.get(2).getStringValue()); // 3. TABLE_NAME
    assertEquals("user_name", row.get(3).getStringValue()); // 4. COLUMN_NAME
    assertEquals(String.valueOf(Types.NVARCHAR), row.get(4).getStringValue()); // 5. DATA_TYPE
    assertEquals("STRING", row.get(5).getStringValue()); // 6. TYPE_NAME
    assertTrue(row.get(6).isNull()); // 7. COLUMN_SIZE (was null for STRING)
    assertTrue(row.get(7).isNull()); // 8. BUFFER_LENGTH (always null)
    assertTrue(row.get(8).isNull()); // 9. DECIMAL_DIGITS (null for STRING)
    assertTrue(row.get(9).isNull()); // 10. NUM_PREC_RADIX (null for STRING)
    assertEquals(
        String.valueOf(DatabaseMetaData.columnNullable),
        row.get(10).getStringValue()); // 11. NULLABLE
    assertEquals("Name of the user", row.get(11).getStringValue()); // 12. REMARKS
    assertTrue(row.get(12).isNull()); // 13. COLUMN_DEF (null)
    // 14, 15 unused
    assertTrue(row.get(15).isNull()); // 16. CHAR_OCTET_LENGTH (was null)
    assertEquals(String.valueOf(ordinalPos), row.get(16).getStringValue()); // 17. ORDINAL_POSITION
    assertEquals("YES", row.get(17).getStringValue()); // 18. IS_NULLABLE (YES for NULLABLE mode)
    // 19-22 SCOPE/SOURCE (null)
    assertEquals("NO", row.get(22).getStringValue()); // 23. IS_AUTOINCREMENT (NO)
    assertEquals("NO", row.get(23).getStringValue()); // 24. IS_GENERATEDCOLUMN (NO)
  }

  @Test
  public void testCreateColumnRow_RequiredInt() {
    Field realField =
        Field.newBuilder("user_id", StandardSQLTypeName.INT64).setMode(Field.Mode.REQUIRED).build();

    String catalog = "p";
    String schema = "d";
    String table = "t";
    int ordinalPos = 1;

    List<FieldValue> row =
        dbMetadata.createColumnRow(catalog, schema, table, realField, ordinalPos);

    assertEquals(24, row.size());
    assertEquals("user_id", row.get(3).getStringValue()); // COLUMN_NAME
    assertEquals(String.valueOf(Types.BIGINT), row.get(4).getStringValue()); // DATA_TYPE
    assertEquals("INT64", row.get(5).getStringValue()); // TYPE_NAME
    assertEquals("19", row.get(6).getStringValue()); // COLUMN_SIZE
    assertEquals("0", row.get(8).getStringValue()); // DECIMAL_DIGITS
    assertEquals("10", row.get(9).getStringValue()); // NUM_PREC_RADIX
    assertEquals(
        String.valueOf(DatabaseMetaData.columnNoNulls), row.get(10).getStringValue()); // NULLABLE
    assertTrue(row.get(11).isNull()); // REMARKS (null description)
    assertEquals(String.valueOf(ordinalPos), row.get(16).getStringValue()); // ORDINAL_POSITION
    assertEquals("NO", row.get(17).getStringValue()); // IS_NULLABLE (NO for REQUIRED mode)
  }

  @Test
  public void testDefineGetTablesSchema() {
    Schema schema = dbMetadata.defineGetTablesSchema();
    assertNotNull(schema);
    FieldList fields = schema.getFields();
    assertEquals(10, fields.size());

    Field tableCat = fields.get("TABLE_CAT");
    assertEquals("TABLE_CAT", tableCat.getName());
    assertEquals(StandardSQLTypeName.STRING, tableCat.getType().getStandardType());
    assertEquals(Field.Mode.NULLABLE, tableCat.getMode());

    Field tableName = fields.get("TABLE_NAME");
    assertEquals("TABLE_NAME", tableName.getName());
    assertEquals(StandardSQLTypeName.STRING, tableName.getType().getStandardType());
    assertEquals(Field.Mode.REQUIRED, tableName.getMode());

    Field tableType = fields.get("TABLE_TYPE");
    assertEquals("TABLE_TYPE", tableType.getName());
    assertEquals(StandardSQLTypeName.STRING, tableType.getType().getStandardType());
    assertEquals(Field.Mode.REQUIRED, tableType.getMode());

    Field remarks = fields.get("REMARKS");
    assertEquals("REMARKS", remarks.getName());
    assertEquals(StandardSQLTypeName.STRING, remarks.getType().getStandardType());
    assertEquals(Field.Mode.NULLABLE, remarks.getMode());

    Field refGeneration = fields.get("REF_GENERATION");
    assertEquals("REF_GENERATION", refGeneration.getName());
    assertEquals(StandardSQLTypeName.STRING, refGeneration.getType().getStandardType());
    assertEquals(Field.Mode.NULLABLE, refGeneration.getMode());
  }

  @Test
  public void testProcessTableInfo_Basic() {
    Schema resultSchema = dbMetadata.defineGetTablesSchema();
    FieldList resultSchemaFields = resultSchema.getFields();
    List<FieldValueList> collectedResults = Collections.synchronizedList(new ArrayList<>());

    String catalog = "proj";
    String schema = "ds";
    String name = "my_table";
    TableDefinition.Type type = TableDefinition.Type.TABLE;
    String description = "My test table";

    Table table = mockBigQueryTable(catalog, schema, name, type, description);

    dbMetadata.processTableInfo(table, null, collectedResults, resultSchemaFields);

    assertEquals(1, collectedResults.size());
    FieldValueList row = collectedResults.get(0);
    assertNotNull(row);
    assertEquals(10, row.size());
    assertEquals(catalog, row.get("TABLE_CAT").getStringValue());
    assertEquals(schema, row.get("TABLE_SCHEM").getStringValue());
    assertEquals(name, row.get("TABLE_NAME").getStringValue());
    assertEquals(type.toString(), row.get("TABLE_TYPE").getStringValue());
    assertEquals(description, row.get("REMARKS").getStringValue());
    assertTrue(row.get("TYPE_CAT").isNull());
    assertTrue(row.get("TYPE_SCHEM").isNull());
    assertTrue(row.get("TYPE_NAME").isNull());
    assertTrue(row.get("SELF_REFERENCING_COL_NAME").isNull());
    assertTrue(row.get("REF_GENERATION").isNull());
  }

  @Test
  public void testProcessTableInfo_TypeFilterMatch() {
    Schema resultSchema = dbMetadata.defineGetTablesSchema();
    FieldList resultSchemaFields = resultSchema.getFields();
    List<FieldValueList> collectedResults = Collections.synchronizedList(new ArrayList<>());
    Set<String> requestedTypes = new HashSet<>(Arrays.asList("VIEW", "TABLE"));

    Table table = mockBigQueryTable("p", "d", "t", TableDefinition.Type.TABLE, "Desc");

    dbMetadata.processTableInfo(table, requestedTypes, collectedResults, resultSchemaFields);

    assertEquals(1, collectedResults.size());
    assertEquals("TABLE", collectedResults.get(0).get("TABLE_TYPE").getStringValue());
  }

  @Test
  public void testProcessTableInfo_TypeFilterMismatch() {
    Schema resultSchema = dbMetadata.defineGetTablesSchema();
    FieldList resultSchemaFields = resultSchema.getFields();
    List<FieldValueList> collectedResults = Collections.synchronizedList(new ArrayList<>());
    Set<String> requestedTypes = new HashSet<>(Collections.singletonList("VIEW"));

    Table table = mockBigQueryTable("p", "d", "t", TableDefinition.Type.TABLE, "Desc");

    dbMetadata.processTableInfo(table, requestedTypes, collectedResults, resultSchemaFields);

    assertEquals(0, collectedResults.size());
  }

  @Test
  public void testProcessTableInfo_NullDescription() {
    Schema resultSchema = dbMetadata.defineGetTablesSchema();
    FieldList resultSchemaFields = resultSchema.getFields();
    List<FieldValueList> collectedResults = Collections.synchronizedList(new ArrayList<>());

    Table table = mockBigQueryTable("p", "d", "t_no_desc", TableDefinition.Type.TABLE, null);

    dbMetadata.processTableInfo(table, null, collectedResults, resultSchemaFields);

    assertEquals(1, collectedResults.size());
    FieldValueList row = collectedResults.get(0);
    assertTrue(row.get("REMARKS").isNull());
  }

  private FieldValueList createTableRow(
      String cat, String schem, String name, String type, FieldList schemaFields) {
    List<FieldValue> values = new ArrayList<>();
    values.add(dbMetadata.createStringFieldValue(cat)); // TABLE_CAT
    values.add(dbMetadata.createStringFieldValue(schem)); // TABLE_SCHEM
    values.add(dbMetadata.createStringFieldValue(name)); // TABLE_NAME
    values.add(dbMetadata.createStringFieldValue(type)); // TABLE_TYPE
    values.add(dbMetadata.createStringFieldValue("Remark for " + name)); // REMARKS
    values.add(dbMetadata.createNullFieldValue()); // TYPE_CAT
    values.add(dbMetadata.createNullFieldValue()); // TYPE_SCHEM
    values.add(dbMetadata.createNullFieldValue()); // TYPE_NAME
    values.add(dbMetadata.createNullFieldValue()); // SELF_REFERENCING_COL_NAME
    values.add(dbMetadata.createNullFieldValue()); // REF_GENERATION
    return FieldValueList.of(values, schemaFields);
  }

  @Test
  public void testSortResults_Tables() {
    Schema resultSchema = dbMetadata.defineGetTablesSchema();
    FieldList schemaFields = resultSchema.getFields();
    List<FieldValueList> results = new ArrayList<>();

    // Add rows in unsorted order (based on TYPE, CAT, SCHEM, NAME)
    results.add(createTableRow("cat_a", "sch_z", "table_1", "TABLE", schemaFields));
    results.add(createTableRow("cat_b", "sch_a", "view_1", "VIEW", schemaFields));
    results.add(createTableRow("cat_a", "sch_c", "table_2", "TABLE", schemaFields));
    results.add(createTableRow(null, "sch_b", "table_0", "TABLE", schemaFields));
    results.add(createTableRow("cat_a", "sch_z", "table_0", "TABLE", schemaFields));
    results.add(createTableRow("cat_a", null, "view_0", "VIEW", schemaFields));
    results.add(
        createTableRow("cat_a", "sch_a", "RetailGraph.Product", "GRAPH TABLE", schemaFields));

    Comparator<FieldValueList> comparator = dbMetadata.defineGetTablesComparator(schemaFields);
    dbMetadata.sortResults(results, comparator, "getTables", dbMetadata.LOG);

    // Expected order: GRAPH TABLE first, then TABLEs, then VIEWs. Within type, sort by CAT, SCHEM,
    // NAME
    assertEquals(7, results.size());

    // 1. cat_a, sch_a, RetailGraph.Product, GRAPH TABLE
    assertEquals("cat_a", results.get(0).get("TABLE_CAT").getStringValue());
    assertEquals("sch_a", results.get(0).get("TABLE_SCHEM").getStringValue());
    assertEquals("RetailGraph.Product", results.get(0).get("TABLE_NAME").getStringValue());
    assertEquals("GRAPH TABLE", results.get(0).get("TABLE_TYPE").getStringValue());

    // 2. Null cat, sch_b, table_0, TABLE
    assertTrue(results.get(1).get("TABLE_CAT").isNull(), "Row 1 TABLE_CAT should be null");
    assertEquals("sch_b", results.get(1).get("TABLE_SCHEM").getStringValue());
    assertEquals("table_0", results.get(1).get("TABLE_NAME").getStringValue());
    assertEquals("TABLE", results.get(1).get("TABLE_TYPE").getStringValue());

    // 3. cat_a, sch_c, table_2, TABLE
    assertEquals("cat_a", results.get(2).get("TABLE_CAT").getStringValue());
    assertEquals("sch_c", results.get(2).get("TABLE_SCHEM").getStringValue());
    assertEquals("table_2", results.get(2).get("TABLE_NAME").getStringValue());
    assertEquals("TABLE", results.get(2).get("TABLE_TYPE").getStringValue());

    // 4. cat_a, sch_z, table_0, TABLE
    assertEquals("cat_a", results.get(3).get("TABLE_CAT").getStringValue());
    assertEquals("sch_z", results.get(3).get("TABLE_SCHEM").getStringValue());
    assertEquals("table_0", results.get(3).get("TABLE_NAME").getStringValue());
    assertEquals("TABLE", results.get(3).get("TABLE_TYPE").getStringValue());

    // 5. cat_a, sch_z, table_1, TABLE
    assertEquals("cat_a", results.get(4).get("TABLE_CAT").getStringValue());
    assertEquals("sch_z", results.get(4).get("TABLE_SCHEM").getStringValue());
    assertEquals("table_1", results.get(4).get("TABLE_NAME").getStringValue());
    assertEquals("TABLE", results.get(4).get("TABLE_TYPE").getStringValue());

    // 6. cat_a, null, view_0, VIEW
    assertEquals("cat_a", results.get(5).get("TABLE_CAT").getStringValue());
    assertTrue(results.get(5).get("TABLE_SCHEM").isNull(), "Row 5 TABLE_SCHEM should be null");
    assertEquals("view_0", results.get(5).get("TABLE_NAME").getStringValue());
    assertEquals("VIEW", results.get(5).get("TABLE_TYPE").getStringValue());

    // 7. cat_b, sch_a, view_1, VIEW
    assertEquals("cat_b", results.get(6).get("TABLE_CAT").getStringValue());
    assertEquals("sch_a", results.get(6).get("TABLE_SCHEM").getStringValue());
    assertEquals("view_1", results.get(6).get("TABLE_NAME").getStringValue());
    assertEquals("VIEW", results.get(6).get("TABLE_TYPE").getStringValue());
  }

  @Test
  public void testSortResults_Tables_EmptyList() {
    Schema resultSchema = dbMetadata.defineGetTablesSchema();
    FieldList schemaFields = resultSchema.getFields();
    List<FieldValueList> results = new ArrayList<>();

    Comparator<FieldValueList> comparator = dbMetadata.defineGetTablesComparator(schemaFields);
    dbMetadata.sortResults(results, comparator, "getTables", dbMetadata.LOG);
    assertTrue(results.isEmpty());
  }

  @Test
  public void testDefineGetSchemasSchema() {
    Schema schema = dbMetadata.defineGetSchemasSchema();
    assertNotNull(schema);
    FieldList fields = schema.getFields();
    assertEquals(2, fields.size());

    Field tableSchem = fields.get("TABLE_SCHEM");
    assertEquals("TABLE_SCHEM", tableSchem.getName());
    assertEquals(StandardSQLTypeName.STRING, tableSchem.getType().getStandardType());
    assertEquals(Field.Mode.REQUIRED, tableSchem.getMode());

    Field tableCatalog = fields.get("TABLE_CATALOG");
    assertEquals("TABLE_CATALOG", tableCatalog.getName());
    assertEquals(StandardSQLTypeName.STRING, tableCatalog.getType().getStandardType());
    assertEquals(Field.Mode.NULLABLE, tableCatalog.getMode());
  }

  private Dataset mockBigQueryDataset(String project, String datasetName) {
    Dataset mockDataset = mock(Dataset.class);
    DatasetId mockDatasetId = DatasetId.of(project, datasetName);
    when(mockDataset.getDatasetId()).thenReturn(mockDatasetId);
    return mockDataset;
  }

  @Test
  public void testProcessSchemaInfo() {
    Schema resultSchema = dbMetadata.defineGetSchemasSchema();
    FieldList resultSchemaFields = resultSchema.getFields();
    List<FieldValueList> collectedResults = Collections.synchronizedList(new ArrayList<>());

    String catalog = "project-alpha";
    String schemaName = "dataset_beta";
    Dataset dataset = mockBigQueryDataset(catalog, schemaName);

    dbMetadata.processSchemaInfo(dataset.getDatasetId(), collectedResults, resultSchemaFields);

    assertEquals(1, collectedResults.size());
    FieldValueList row = collectedResults.get(0);
    assertNotNull(row);
    assertEquals(2, row.size());
    assertEquals(schemaName, row.get("TABLE_SCHEM").getStringValue());
    assertEquals(catalog, row.get("TABLE_CATALOG").getStringValue());
  }

  private FieldValueList createSchemaRow(String cat, String schem, FieldList schemaFields) {
    List<FieldValue> values = new ArrayList<>();
    values.add(dbMetadata.createStringFieldValue(schem)); // TABLE_SCHEM
    values.add(dbMetadata.createStringFieldValue(cat)); // TABLE_CATALOG
    return FieldValueList.of(values, schemaFields);
  }

  @Test
  public void testSortResults_Schemas() {
    Schema resultSchema = dbMetadata.defineGetSchemasSchema();
    FieldList schemaFields = resultSchema.getFields();
    List<FieldValueList> results = new ArrayList<>();

    results.add(createSchemaRow("proj_b", "schema_z", schemaFields));
    results.add(createSchemaRow("proj_a", "schema_y", schemaFields));
    results.add(createSchemaRow(null, "schema_x", schemaFields));
    results.add(createSchemaRow("proj_b", "schema_a", schemaFields));
    results.add(createSchemaRow("proj_a", "schema_c", schemaFields));

    Comparator<FieldValueList> comparator = dbMetadata.defineGetSchemasComparator(schemaFields);
    dbMetadata.sortResults(results, comparator, "getSchemas", dbMetadata.LOG);

    // Expected order: Sort by TABLE_CATALOG (nulls first), then TABLE_SCHEM
    assertEquals(5, results.size());

    // 1. Null catalog, schema_x
    assertTrue(results.get(0).get("TABLE_CATALOG").isNull(), "Row 0 TABLE_CATALOG should be null");
    assertEquals("schema_x", results.get(0).get("TABLE_SCHEM").getStringValue());

    // 2. proj_a, schema_c
    assertEquals("proj_a", results.get(1).get("TABLE_CATALOG").getStringValue());
    assertEquals("schema_c", results.get(1).get("TABLE_SCHEM").getStringValue());

    // 3. proj_a, schema_y
    assertEquals("proj_a", results.get(2).get("TABLE_CATALOG").getStringValue());
    assertEquals("schema_y", results.get(2).get("TABLE_SCHEM").getStringValue());

    // 4. proj_b, schema_a
    assertEquals("proj_b", results.get(3).get("TABLE_CATALOG").getStringValue());
    assertEquals("schema_a", results.get(3).get("TABLE_SCHEM").getStringValue());

    // 5. proj_b, schema_z
    assertEquals("proj_b", results.get(4).get("TABLE_CATALOG").getStringValue());
    assertEquals("schema_z", results.get(4).get("TABLE_SCHEM").getStringValue());
  }

  @Test
  public void testSortResults_Schemas_EmptyList() {
    Schema resultSchema = dbMetadata.defineGetSchemasSchema();
    FieldList schemaFields = resultSchema.getFields();
    List<FieldValueList> results = new ArrayList<>();

    Comparator<FieldValueList> comparator = dbMetadata.defineGetSchemasComparator(schemaFields);
    dbMetadata.sortResults(results, comparator, "getSchemas", dbMetadata.LOG);
    assertTrue(results.isEmpty());
  }

  private Routine mockBigQueryRoutine(
      String project, String dataset, String routineName, String routineType, String description) {
    Routine mockRoutine = mock(Routine.class);
    RoutineId mockRoutineId = RoutineId.of(project, dataset, routineName);
    when(mockRoutine.getRoutineId()).thenReturn(mockRoutineId);
    when(mockRoutine.getRoutineType()).thenReturn(routineType);
    when(mockRoutine.getDescription()).thenReturn(description);
    return mockRoutine;
  }

  @Test
  public void testDefineGetProceduresSchema() {
    Schema schema = dbMetadata.defineGetProceduresSchema();
    assertNotNull(schema);
    FieldList fields = schema.getFields();
    assertEquals(9, fields.size());

    Field procCat = fields.get("PROCEDURE_CAT");
    assertEquals("PROCEDURE_CAT", procCat.getName());
    assertEquals(StandardSQLTypeName.STRING, procCat.getType().getStandardType());
    assertEquals(Field.Mode.NULLABLE, procCat.getMode());

    Field procName = fields.get("PROCEDURE_NAME");
    assertEquals("PROCEDURE_NAME", procName.getName());
    assertEquals(StandardSQLTypeName.STRING, procName.getType().getStandardType());
    assertEquals(Field.Mode.REQUIRED, procName.getMode());

    Field remarks = fields.get("REMARKS");
    assertEquals("REMARKS", remarks.getName());
    assertEquals(StandardSQLTypeName.STRING, remarks.getType().getStandardType());
    assertEquals(Field.Mode.NULLABLE, remarks.getMode());

    Field procType = fields.get("PROCEDURE_TYPE");
    assertEquals("PROCEDURE_TYPE", procType.getName());
    assertEquals(StandardSQLTypeName.INT64, procType.getType().getStandardType());
    assertEquals(Field.Mode.REQUIRED, procType.getMode());

    Field specificName = fields.get("SPECIFIC_NAME");
    assertEquals("SPECIFIC_NAME", specificName.getName());
    assertEquals(StandardSQLTypeName.STRING, specificName.getType().getStandardType());
    assertEquals(Field.Mode.REQUIRED, specificName.getMode());
  }

  @Test
  public void testProcessProcedureInfo_BasicProcedure() {
    Schema resultSchema = dbMetadata.defineGetProceduresSchema();
    FieldList resultSchemaFields = resultSchema.getFields();
    List<FieldValueList> collectedResults = Collections.synchronizedList(new ArrayList<>());

    String catalog = "proj-1";
    String schema = "dataset_a";
    String name = "my_proc";
    String description = "A test procedure";

    Routine routine = mockBigQueryRoutine(catalog, schema, name, "PROCEDURE", description);

    dbMetadata.processProcedureInfo(routine, collectedResults, resultSchemaFields);

    assertEquals(1, collectedResults.size());
    FieldValueList row = collectedResults.get(0);
    assertNotNull(row);
    assertEquals(9, row.size());
    assertEquals(catalog, row.get("PROCEDURE_CAT").getStringValue());
    assertEquals(schema, row.get("PROCEDURE_SCHEM").getStringValue());
    assertEquals(name, row.get("PROCEDURE_NAME").getStringValue());
    assertTrue(row.get("reserved1").isNull());
    assertTrue(row.get("reserved2").isNull());
    assertTrue(row.get("reserved3").isNull());
    assertEquals(description, row.get("REMARKS").getStringValue());
    assertEquals(
        String.valueOf(DatabaseMetaData.procedureResultUnknown),
        row.get("PROCEDURE_TYPE").getStringValue());
    assertEquals(name, row.get("SPECIFIC_NAME").getStringValue());
  }

  @Test
  public void testProcessProcedureInfo_NullDescription() {
    Schema resultSchema = dbMetadata.defineGetProceduresSchema();
    FieldList resultSchemaFields = resultSchema.getFields();
    List<FieldValueList> collectedResults = Collections.synchronizedList(new ArrayList<>());

    String catalog = "proj-1";
    String schema = "dataset_a";
    String name = "proc_no_desc";

    Routine routine = mockBigQueryRoutine(catalog, schema, name, "PROCEDURE", null);

    dbMetadata.processProcedureInfo(routine, collectedResults, resultSchemaFields);

    assertEquals(1, collectedResults.size());
    FieldValueList row = collectedResults.get(0);
    assertTrue(row.get("REMARKS").isNull());
  }

  @Test
  public void testProcessProcedureInfo_SkipsNonProcedure() {
    Schema resultSchema = dbMetadata.defineGetProceduresSchema();
    FieldList resultSchemaFields = resultSchema.getFields();
    List<FieldValueList> collectedResults = Collections.synchronizedList(new ArrayList<>());

    Routine routine = mockBigQueryRoutine("p", "d", "my_func", "FUNCTION", "A function");

    dbMetadata.processProcedureInfo(routine, collectedResults, resultSchemaFields);

    assertTrue(collectedResults.isEmpty());
  }

  private FieldValueList createProcedureRow(
      String cat, String schem, String name, String specName, FieldList schemaFields) {
    List<FieldValue> values = new ArrayList<>();
    values.add(dbMetadata.createStringFieldValue(cat)); // PROCEDURE_CAT
    values.add(dbMetadata.createStringFieldValue(schem)); // PROCEDURE_SCHEM
    values.add(dbMetadata.createStringFieldValue(name)); // PROCEDURE_NAME
    values.add(dbMetadata.createNullFieldValue()); // reserved1
    values.add(dbMetadata.createNullFieldValue()); // reserved2
    values.add(dbMetadata.createNullFieldValue()); // reserved3
    values.add(dbMetadata.createStringFieldValue("Remark for " + name)); // REMARKS
    values.add(
        dbMetadata.createLongFieldValue(
            (long) DatabaseMetaData.procedureResultUnknown)); // PROCEDURE_TYPE
    values.add(dbMetadata.createStringFieldValue(specName)); // SPECIFIC_NAME
    return FieldValueList.of(values, schemaFields);
  }

  @Test
  public void testSortResults_Procedures() {
    Schema resultSchema = dbMetadata.defineGetProceduresSchema();
    FieldList schemaFields = resultSchema.getFields();
    List<FieldValueList> results = new ArrayList<>();

    // Add rows in unsorted order (Sort by CAT, SCHEM, NAME, SPECIFIC_NAME)
    results.add(createProcedureRow("cat_b", "sch_c", "proc_1", "proc_1_spec", schemaFields));
    results.add(
        createProcedureRow("cat_a", "sch_z", "proc_alpha", "proc_alpha_spec", schemaFields));
    results.add(createProcedureRow("cat_a", "sch_z", "proc_beta", "proc_beta_spec", schemaFields));
    results.add(createProcedureRow(null, "sch_y", "proc_gamma", "proc_gamma_spec", schemaFields));
    results.add(createProcedureRow("cat_a", null, "proc_delta", "proc_delta_spec", schemaFields));
    results.add(
        createProcedureRow("cat_a", "sch_z", "proc_alpha", "proc_alpha_spec_older", schemaFields));

    Comparator<FieldValueList> comparator = dbMetadata.defineGetProceduresComparator(schemaFields);
    dbMetadata.sortResults(results, comparator, "getProcedures", dbMetadata.LOG);

    // Expected Order: Null Cat, then Cat A (Null Schem, then sch_z), then Cat B. Within that, Name,
    // then Spec Name.
    assertEquals(6, results.size());

    // 1. Null cat, sch_y, proc_gamma, proc_gamma_spec
    assertTrue(results.get(0).get("PROCEDURE_CAT").isNull(), "Row 0 PROC_CAT should be null");
    assertEquals("sch_y", results.get(0).get("PROCEDURE_SCHEM").getStringValue());
    assertEquals("proc_gamma", results.get(0).get("PROCEDURE_NAME").getStringValue());
    assertEquals("proc_gamma_spec", results.get(0).get("SPECIFIC_NAME").getStringValue());

    // 2. cat_a, Null schem, proc_delta, proc_delta_spec
    assertEquals("cat_a", results.get(1).get("PROCEDURE_CAT").getStringValue());
    assertTrue(results.get(1).get("PROCEDURE_SCHEM").isNull(), "Row 1 PROC_SCHEM should be null");
    assertEquals("proc_delta", results.get(1).get("PROCEDURE_NAME").getStringValue());
    assertEquals("proc_delta_spec", results.get(1).get("SPECIFIC_NAME").getStringValue());

    // 3. cat_a, sch_z, proc_alpha, "proc_alpha_spec" (comes first lexicographically) <<< CORRECTED
    // EXPECTATION
    assertEquals("cat_a", results.get(2).get("PROCEDURE_CAT").getStringValue());
    assertEquals("sch_z", results.get(2).get("PROCEDURE_SCHEM").getStringValue());
    assertEquals("proc_alpha", results.get(2).get("PROCEDURE_NAME").getStringValue());
    assertEquals(
        "proc_alpha_spec", results.get(2).get("SPECIFIC_NAME").getStringValue()); // <<< CORRECTED

    // 4. cat_a, sch_z, proc_alpha, "proc_alpha_spec_older" (comes second lexicographically) <<<
    // CORRECTED EXPECTATION
    assertEquals("cat_a", results.get(3).get("PROCEDURE_CAT").getStringValue());
    assertEquals("sch_z", results.get(3).get("PROCEDURE_SCHEM").getStringValue());
    assertEquals("proc_alpha", results.get(3).get("PROCEDURE_NAME").getStringValue());
    assertEquals(
        "proc_alpha_spec_older",
        results.get(3).get("SPECIFIC_NAME").getStringValue()); // <<< CORRECTED

    // 5. cat_a, sch_z, proc_beta, proc_beta_spec
    assertEquals("cat_a", results.get(4).get("PROCEDURE_CAT").getStringValue());
    assertEquals("sch_z", results.get(4).get("PROCEDURE_SCHEM").getStringValue());
    assertEquals("proc_beta", results.get(4).get("PROCEDURE_NAME").getStringValue());
    assertEquals("proc_beta_spec", results.get(4).get("SPECIFIC_NAME").getStringValue());

    // 6. cat_b, sch_c, proc_1, proc_1_spec
    assertEquals("cat_b", results.get(5).get("PROCEDURE_CAT").getStringValue());
    assertEquals("sch_c", results.get(5).get("PROCEDURE_SCHEM").getStringValue());
    assertEquals("proc_1", results.get(5).get("PROCEDURE_NAME").getStringValue());
    assertEquals("proc_1_spec", results.get(5).get("SPECIFIC_NAME").getStringValue());
  }

  @Test
  public void testSortResults_Procedures_EmptyList() {
    Schema resultSchema = dbMetadata.defineGetProceduresSchema();
    FieldList schemaFields = resultSchema.getFields();
    List<FieldValueList> results = new ArrayList<>();

    Comparator<FieldValueList> comparator = dbMetadata.defineGetProceduresComparator(schemaFields);
    dbMetadata.sortResults(results, comparator, "getProcedures", dbMetadata.LOG);
    assertTrue(results.isEmpty());
  }

  @Test
  public void testFindMatchingBigQueryObjects_Routines_ListWithPattern() throws Exception {
    String catalog = "p-cat";
    String schema = "d-sch";
    String pattern = "proc_%";
    DatasetId datasetId = DatasetId.of(catalog, schema);

    Routine proc1 = mockBigQueryRoutine(catalog, schema, "proc_abc", "PROCEDURE", "p1");
    Routine proc2 = mockBigQueryRoutine(catalog, schema, "proc_xyz", "PROCEDURE", "p2");
    Routine func1 = mockBigQueryRoutine(catalog, schema, "func_123", "FUNCTION", "f1");
    Routine otherProc = mockBigQueryRoutine(catalog, schema, "another_proc", "PROCEDURE", "p3");

    Page<Routine> page = mock(Page.class, withSettings().withoutAnnotations());
    when(page.iterateAll()).thenReturn(Arrays.asList(proc1, func1, proc2, otherProc));
    when(bigqueryClient.listRoutines(eq(datasetId), any(BigQuery.RoutineListOption[].class)))
        .thenReturn(page);

    List<Routine> results =
        dbMetadata.findMatchingBigQueryObjects(
            "Routine",
            () -> bigqueryClient.listRoutines(datasetId, BigQuery.RoutineListOption.pageSize(500)),
            (name) ->
                bigqueryClient.getRoutine(
                    RoutineId.of(datasetId.getProject(), datasetId.getDataset(), name)),
            (rt) -> rt.getRoutineId().getRoutine(),
            pattern,
            null,
            SqlLikePattern.compileCaseSensitive(pattern),
            false);

    verify(bigqueryClient, times(1))
        .listRoutines(eq(datasetId), any(BigQuery.RoutineListOption[].class));
    verify(bigqueryClient, never()).getRoutine(any(RoutineId.class));

    assertNotNull(results);
    List<Routine> resultList = new ArrayList<>(results);

    assertEquals(2, resultList.size(), "Should contain only matching routines");
    assertTrue(resultList.contains(proc1), "Should contain proc_abc");
    assertTrue(resultList.contains(proc2), "Should contain proc_xyz");
    assertFalse(resultList.contains(func1), "Should not contain func_123");
    assertFalse(resultList.contains(otherProc), "Should not contain another_proc");
  }

  @Test
  public void testFindMatchingBigQueryObjects_Routines_ListNoPattern() throws Exception {
    String catalog = "p-cat";
    String schema = "d-sch";
    String pattern = null;
    DatasetId datasetId = DatasetId.of(catalog, schema);

    Routine proc1 = mockBigQueryRoutine(catalog, schema, "proc_abc", "PROCEDURE", "p1");
    Routine func1 = mockBigQueryRoutine(catalog, schema, "func_123", "FUNCTION", "f1");

    Page<Routine> page = mock(Page.class, withSettings().withoutAnnotations());
    when(page.iterateAll()).thenReturn(Arrays.asList(proc1, func1));
    when(bigqueryClient.listRoutines(eq(datasetId), any(BigQuery.RoutineListOption[].class)))
        .thenReturn(page);

    List<Routine> results =
        dbMetadata.findMatchingBigQueryObjects(
            "Routine",
            () -> bigqueryClient.listRoutines(datasetId, BigQuery.RoutineListOption.pageSize(500)),
            (name) ->
                bigqueryClient.getRoutine(
                    RoutineId.of(datasetId.getProject(), datasetId.getDataset(), name)),
            (rt) -> rt.getRoutineId().getRoutine(),
            pattern,
            null,
            SqlLikePattern.compileCaseSensitive(pattern),
            false);

    verify(bigqueryClient, times(1))
        .listRoutines(eq(datasetId), any(BigQuery.RoutineListOption[].class));

    assertNotNull(results);
    List<Routine> resultList = new ArrayList<>(results);

    assertEquals(2, resultList.size(), "Should contain all routines when pattern is null");
    assertTrue(resultList.contains(proc1), "Should contain proc_abc");
    assertTrue(resultList.contains(func1), "Should contain func_123");
  }

  @Test
  public void testFindMatchingBigQueryObjects_Routines_GetSpecific() throws Exception {
    String catalog = "p-cat";
    String schema = "d-sch";
    String procNameExact = "exactprocname";
    DatasetId datasetId = DatasetId.of(catalog, schema);
    RoutineId routineId = RoutineId.of(catalog, schema, procNameExact);
    Routine mockRoutine = mockBigQueryRoutine(catalog, schema, procNameExact, "PROCEDURE", "desc");

    when(bigqueryClient.getRoutine(eq(routineId))).thenReturn(mockRoutine);

    List<Routine> results =
        dbMetadata.findMatchingBigQueryObjects(
            "Routine",
            () -> bigqueryClient.listRoutines(datasetId, BigQuery.RoutineListOption.pageSize(500)),
            (name) ->
                bigqueryClient.getRoutine(
                    RoutineId.of(datasetId.getProject(), datasetId.getDataset(), name)),
            (rt) -> rt.getRoutineId().getRoutine(),
            procNameExact,
            procNameExact,
            null,
            false);

    verify(bigqueryClient, times(1)).getRoutine(eq(routineId));
    verify(bigqueryClient, never())
        .listRoutines(any(DatasetId.class), any(BigQuery.RoutineListOption[].class));

    assertNotNull(results);
    List<Routine> resultList = new ArrayList<>(results);
    assertEquals(1, resultList.size());
    assertSame(mockRoutine, resultList.get(0));
  }

  private List<Table> invokeFindMatchingObjectsWithException(
      BigQueryException bqe, String pattern, boolean throwOn404) throws Exception {
    String literal = SqlLikePattern.literalOrNull(pattern);
    SqlLikePattern matcher =
        (literal == null) ? SqlLikePattern.compileCaseSensitive(pattern) : null;
    return dbMetadata.findMatchingBigQueryObjects(
        "Table",
        () -> {
          throw bqe;
        },
        (name) -> {
          throw bqe;
        },
        (table) -> "name",
        pattern,
        literal,
        matcher,
        throwOn404);
  }

  @Test
  public void testFindMatchingBigQueryObjects_Swallows404_TargetedScan() throws Exception {
    List<Table> results =
        invokeFindMatchingObjectsWithException(
            new BigQueryException(404, "Not Found"), "exact_match", false);
    assertTrue(results.isEmpty());
  }

  @Test
  public void testFindMatchingBigQueryObjects_Throws404_BroadScan() {
    assertThrows(
        BigQueryException.class,
        () ->
            invokeFindMatchingObjectsWithException(
                new BigQueryException(404, "Not Found"), "%", true));
  }

  @Test
  public void testFindMatchingBigQueryObjects_Throws403_BroadScan() {
    assertThrows(
        BigQueryException.class,
        () ->
            invokeFindMatchingObjectsWithException(
                new BigQueryException(403, "Access Denied"), "%", true));
  }

  @Test
  public void testFindMatchingBigQueryObjects_Throws403_TargetedScan() {
    assertThrows(
        BigQueryException.class,
        () ->
            invokeFindMatchingObjectsWithException(
                new BigQueryException(403, "Access Denied"), "exact_match", false));
  }

  @Test
  public void testDefineGetProcedureColumnsSchema() {
    Schema schema = dbMetadata.defineGetProcedureColumnsSchema();
    assertNotNull(schema);
    FieldList fields = schema.getFields();
    assertEquals(20, fields.size());

    Field procCat = fields.get("PROCEDURE_CAT");
    assertEquals("PROCEDURE_CAT", procCat.getName());
    assertEquals(StandardSQLTypeName.STRING, procCat.getType().getStandardType());
    assertEquals(Field.Mode.NULLABLE, procCat.getMode());

    Field colName = fields.get("COLUMN_NAME");
    assertEquals("COLUMN_NAME", colName.getName());
    assertEquals(StandardSQLTypeName.STRING, colName.getType().getStandardType());
    assertEquals(Field.Mode.REQUIRED, colName.getMode());

    Field colType = fields.get("COLUMN_TYPE");
    assertEquals("COLUMN_TYPE", colType.getName());
    assertEquals(StandardSQLTypeName.INT64, colType.getType().getStandardType());
    assertEquals(Field.Mode.REQUIRED, colType.getMode());

    Field dataType = fields.get("DATA_TYPE");
    assertEquals("DATA_TYPE", dataType.getName());
    assertEquals(StandardSQLTypeName.INT64, dataType.getType().getStandardType());
    assertEquals(Field.Mode.REQUIRED, dataType.getMode());

    Field typeName = fields.get("TYPE_NAME");
    assertEquals("TYPE_NAME", typeName.getName());
    assertEquals(StandardSQLTypeName.STRING, typeName.getType().getStandardType());
    assertEquals(Field.Mode.REQUIRED, typeName.getMode());

    Field ordinalPos = fields.get("ORDINAL_POSITION");
    assertEquals("ORDINAL_POSITION", ordinalPos.getName());
    assertEquals(StandardSQLTypeName.INT64, ordinalPos.getType().getStandardType());
    assertEquals(Field.Mode.REQUIRED, ordinalPos.getMode());

    Field isNullable = fields.get("IS_NULLABLE");
    assertEquals("IS_NULLABLE", isNullable.getName());
    assertEquals(StandardSQLTypeName.STRING, isNullable.getType().getStandardType());
    assertEquals(Field.Mode.REQUIRED, isNullable.getMode());

    Field specificName = fields.get("SPECIFIC_NAME");
    assertEquals("SPECIFIC_NAME", specificName.getName());
    assertEquals(StandardSQLTypeName.STRING, specificName.getType().getStandardType());
    assertEquals(Field.Mode.REQUIRED, specificName.getMode());
  }

  @Test
  public void testDetermineTypeInfoFromDataType() {
    // INT64
    StandardSQLDataType sqlInt64 = mockStandardSQLDataType(StandardSQLTypeName.INT64);
    ColumnTypeInfo infoInt64 = dbMetadata.determineTypeInfoFromDataType(sqlInt64, "p", "c", 1);
    assertEquals(Types.BIGINT, infoInt64.jdbcType);
    assertEquals("INT64", infoInt64.typeName);

    // STRING
    StandardSQLDataType sqlString = mockStandardSQLDataType(StandardSQLTypeName.STRING);
    ColumnTypeInfo infoString = dbMetadata.determineTypeInfoFromDataType(sqlString, "p", "c", 1);
    assertEquals(Types.NVARCHAR, infoString.jdbcType);
    assertEquals("STRING", infoString.typeName);

    // BOOL
    StandardSQLDataType sqlBool = mockStandardSQLDataType(StandardSQLTypeName.BOOL);
    ColumnTypeInfo infoBool = dbMetadata.determineTypeInfoFromDataType(sqlBool, "p", "c", 1);
    assertEquals(Types.BOOLEAN, infoBool.jdbcType);
    assertEquals("BOOL", infoBool.typeName);

    // STRUCT
    StandardSQLDataType sqlStruct = mockStandardSQLDataType(StandardSQLTypeName.STRUCT);
    ColumnTypeInfo infoStruct = dbMetadata.determineTypeInfoFromDataType(sqlStruct, "p", "c", 1);
    assertEquals(Types.STRUCT, infoStruct.jdbcType);
    assertEquals("STRUCT", infoStruct.typeName);

    // Case: null typeKind from StandardSQLDataType (should default to STRING)
    StandardSQLDataType sqlNullKind = mock(StandardSQLDataType.class);
    when(sqlNullKind.getTypeKind()).thenReturn(null);
    ColumnTypeInfo infoNullKind =
        dbMetadata.determineTypeInfoFromDataType(sqlNullKind, "p", "c", 1);
    assertEquals(Types.NVARCHAR, infoNullKind.jdbcType);
    assertEquals("STRING", infoNullKind.typeName);

    // Case: unknown typeKind from StandardSQLDataType (should default to STRING)
    StandardSQLDataType sqlUnknownKind = mock(StandardSQLDataType.class);
    when(sqlUnknownKind.getTypeKind()).thenReturn("SUPER_DOOPER_TYPE");
    ColumnTypeInfo infoUnknownKind =
        dbMetadata.determineTypeInfoFromDataType(sqlUnknownKind, "p", "c", 1);
    assertEquals(Types.NVARCHAR, infoUnknownKind.jdbcType);
    assertEquals("STRING", infoUnknownKind.typeName);
  }

  @Test
  public void testCreateProcedureColumnRow_BasicInParam() {
    String catalog = "proj_x";
    String schema = "data_y";
    String procName = "proc_z";
    String specificName = "proc_z_specific";

    RoutineArgument arg = mockRoutineArgument("param_in", StandardSQLTypeName.STRING, "IN");
    int ordinalPos = 1;

    List<FieldValue> row =
        dbMetadata.createProcedureColumnRow(
            catalog, schema, procName, specificName, arg, ordinalPos, "param_in");

    assertNotNull(row);
    assertEquals(20, row.size());

    assertEquals(catalog, row.get(0).getStringValue()); // 1. PROCEDURE_CAT
    assertEquals(schema, row.get(1).getStringValue()); // 2. PROCEDURE_SCHEM
    assertEquals(procName, row.get(2).getStringValue()); // 3. PROCEDURE_NAME
    assertEquals("param_in", row.get(3).getStringValue()); // 4. COLUMN_NAME
    assertEquals(
        String.valueOf(DatabaseMetaData.procedureColumnIn),
        row.get(4).getStringValue()); // 5. COLUMN_TYPE
    assertEquals(String.valueOf(Types.NVARCHAR), row.get(5).getStringValue()); // 6. DATA_TYPE
    assertEquals("STRING", row.get(6).getStringValue()); // 7. TYPE_NAME
    assertTrue(row.get(7).isNull()); // 8. PRECISION
    assertTrue(row.get(8).isNull()); // 9. LENGTH
    assertTrue(row.get(9).isNull()); // 10. SCALE
    assertTrue(row.get(10).isNull()); // 11. RADIX
    assertEquals(
        String.valueOf(DatabaseMetaData.procedureNullable),
        row.get(11).getStringValue()); // 12. NULLABLE
    assertTrue(row.get(12).isNull()); // 13. REMARKS
    assertTrue(row.get(13).isNull()); // 14. COLUMN_DEF
    assertTrue(row.get(14).isNull()); // 15. SQL_DATA_TYPE
    assertTrue(row.get(15).isNull()); // 16. SQL_DATETIME_SUB
    assertTrue(row.get(16).isNull()); // 17. CHAR_OCTET_LENGTH
    assertEquals(String.valueOf(ordinalPos), row.get(17).getStringValue()); // 18. ORDINAL_POSITION
    assertEquals("YES", row.get(18).getStringValue()); // 19. IS_NULLABLE
    assertEquals(specificName, row.get(19).getStringValue()); // 20. SPECIFIC_NAME
  }

  @Test
  public void testCreateProcedureColumnRow_NumericOutParam() {
    RoutineArgument arg = mockRoutineArgument("param_out_num", StandardSQLTypeName.NUMERIC, "OUT");
    int ordinalPos = 2;

    List<FieldValue> row =
        dbMetadata.createProcedureColumnRow(
            "p", "d", "proc", "proc_spec", arg, ordinalPos, "param_out_num");

    assertEquals(
        String.valueOf(DatabaseMetaData.procedureColumnOut),
        row.get(4).getStringValue()); // COLUMN_TYPE
    assertEquals(String.valueOf(Types.NUMERIC), row.get(5).getStringValue()); // DATA_TYPE
    assertEquals("NUMERIC", row.get(6).getStringValue()); // TYPE_NAME
    assertEquals("38", row.get(7).getStringValue()); // PRECISION
    assertEquals("9", row.get(9).getStringValue()); // SCALE
    assertEquals("10", row.get(10).getStringValue()); // RADIX
  }

  @Test
  public void testCreateProcedureColumnRow_InOutTimestampParam() {
    RoutineArgument arg =
        mockRoutineArgument("param_inout_ts", StandardSQLTypeName.TIMESTAMP, "INOUT");
    List<FieldValue> row =
        dbMetadata.createProcedureColumnRow(
            "p", "d", "proc", "proc_spec", arg, 3, "param_inout_ts");

    assertEquals(
        String.valueOf(DatabaseMetaData.procedureColumnInOut), row.get(4).getStringValue());
    assertEquals(String.valueOf(Types.TIMESTAMP), row.get(5).getStringValue());
    assertEquals("TIMESTAMP", row.get(6).getStringValue());
    assertEquals("26", row.get(7).getStringValue()); // PRECISION for TIMESTAMP
  }

  @Test
  public void testCreateProcedureColumnRow_UnknownModeDefaultsToUnknownType() {
    RoutineArgument arg =
        mockRoutineArgument("param_unknown_mode", StandardSQLTypeName.BOOL, "UNKNOWN_MODE");
    List<FieldValue> row =
        dbMetadata.createProcedureColumnRow(
            "p", "d", "proc", "proc_spec", arg, 1, "param_unknown_mode");
    assertEquals(
        String.valueOf(DatabaseMetaData.procedureColumnUnknown), row.get(4).getStringValue());
  }

  @Test
  public void testCreateProcedureColumnRow_NullArgumentObject() {
    List<FieldValue> row =
        dbMetadata.createProcedureColumnRow(
            "cat", "schem", "proc", "spec", null, 1, "fallback_arg_name");

    assertNotNull(row);
    assertEquals(20, row.size());
    assertEquals("fallback_arg_name", row.get(3).getStringValue()); // COLUMN_NAME
    assertEquals(String.valueOf(Types.VARCHAR), row.get(5).getStringValue()); // DATA_TYPE
    assertEquals("VARCHAR", row.get(6).getStringValue()); // TYPE_NAME
    assertEquals(
        String.valueOf(DatabaseMetaData.procedureColumnUnknown), row.get(4).getStringValue());
  }

  @Test
  public void testCreateProcedureColumnRow_NullArgumentDataType() {
    RoutineArgument argWithNullDataType = mock(RoutineArgument.class);
    when(argWithNullDataType.getName()).thenReturn("arg_null_type");
    when(argWithNullDataType.getDataType()).thenReturn(null);
    when(argWithNullDataType.getMode()).thenReturn("IN");

    List<FieldValue> row =
        dbMetadata.createProcedureColumnRow(
            "cat", "schem", "proc", "spec", argWithNullDataType, 1, "arg_null_type");

    assertNotNull(row);
    assertEquals("arg_null_type", row.get(3).getStringValue());
    assertEquals(
        String.valueOf(Types.VARCHAR), row.get(5).getStringValue()); // DATA_TYPE should default
    assertEquals("VARCHAR", row.get(6).getStringValue()); // TYPE_NAME should default
  }

  @Test
  public void testProcessProcedureArguments_NoArguments() {
    Schema resultSchema = dbMetadata.defineGetProcedureColumnsSchema();
    FieldList resultFields = resultSchema.getFields();
    List<FieldValueList> collectedResults = Collections.synchronizedList(new ArrayList<>());
    SqlLikePattern noColumnNamePattern = null; // Match all columns

    Routine routine =
        mockBigQueryRoutineWithArgs(
            "p", "d", "proc_no_args", "PROCEDURE", "desc", Collections.emptyList()); // No arguments

    dbMetadata.processProcedureArguments(
        routine, noColumnNamePattern, collectedResults, resultFields);
    assertTrue(collectedResults.isEmpty());
  }

  @Test
  public void testProcessProcedureArguments_WithArgumentsNoFilter() {
    Schema resultSchema = dbMetadata.defineGetProcedureColumnsSchema();
    FieldList resultFields = resultSchema.getFields();
    List<FieldValueList> collectedResults = Collections.synchronizedList(new ArrayList<>());
    SqlLikePattern noColumnNamePattern = null;

    RoutineArgument arg1 = mockRoutineArgument("param1", StandardSQLTypeName.INT64, "IN");
    RoutineArgument arg2 = mockRoutineArgument("param2", StandardSQLTypeName.STRING, "OUT");
    Routine routine =
        mockBigQueryRoutineWithArgs(
            "p", "d", "proc_two_args", "PROCEDURE", "desc", Arrays.asList(arg1, arg2));

    dbMetadata.processProcedureArguments(
        routine, noColumnNamePattern, collectedResults, resultFields);
    assertEquals(2, collectedResults.size());
    assertEquals("param1", collectedResults.get(0).get("COLUMN_NAME").getStringValue());
    assertEquals("param2", collectedResults.get(1).get("COLUMN_NAME").getStringValue());
    assertEquals(
        String.valueOf(1), collectedResults.get(0).get("ORDINAL_POSITION").getStringValue());
    assertEquals(
        String.valueOf(2), collectedResults.get(1).get("ORDINAL_POSITION").getStringValue());
  }

  @Test
  public void testProcessProcedureArguments_WithColumnNameFilter() throws SQLException {
    Schema resultSchema = dbMetadata.defineGetProcedureColumnsSchema();
    FieldList resultFields = resultSchema.getFields();
    List<FieldValueList> collectedResults = Collections.synchronizedList(new ArrayList<>());
    SqlLikePattern columnNamePattern =
        SqlLikePattern.compileAsciiCaseInsensitive("%\\_id"); // Match columns ending with _id

    RoutineArgument arg1 = mockRoutineArgument("user_id", StandardSQLTypeName.INT64, "IN");
    RoutineArgument arg2 = mockRoutineArgument("user_name", StandardSQLTypeName.STRING, "IN");
    RoutineArgument arg3 = mockRoutineArgument("session_id", StandardSQLTypeName.STRING, "INOUT");

    Routine routine =
        mockBigQueryRoutineWithArgs(
            "p", "d", "proc_filtered_args", "PROCEDURE", "desc", Arrays.asList(arg1, arg2, arg3));

    dbMetadata.processProcedureArguments(
        routine, columnNamePattern, collectedResults, resultFields);
    assertEquals(2, collectedResults.size());
    assertEquals("user_id", collectedResults.get(0).get("COLUMN_NAME").getStringValue());
    assertEquals("session_id", collectedResults.get(1).get("COLUMN_NAME").getStringValue());
  }

  @Test
  public void testProcessProcedureArguments_HandlesNullArgumentInList() {
    Schema resultSchema = dbMetadata.defineGetProcedureColumnsSchema();
    FieldList resultFields = resultSchema.getFields();
    List<FieldValueList> collectedResults = Collections.synchronizedList(new ArrayList<>());
    SqlLikePattern noColumnNamePattern = null;

    RoutineArgument arg1 = mockRoutineArgument("valid_arg", StandardSQLTypeName.INT64, "IN");
    List<RoutineArgument> argsWithNull = new ArrayList<>();
    argsWithNull.add(arg1);
    argsWithNull.add(null); // Add a null argument
    RoutineArgument arg3 =
        mockRoutineArgument("another_valid_arg", StandardSQLTypeName.STRING, "OUT");
    argsWithNull.add(arg3);

    Routine routine = mock(Routine.class);
    RoutineId routineId = RoutineId.of("p", "d", "proc_with_null_arg_in_list");
    when(routine.getRoutineId()).thenReturn(routineId);
    when(routine.getRoutineType()).thenReturn("PROCEDURE");
    when(routine.getArguments()).thenReturn(argsWithNull);

    dbMetadata.processProcedureArguments(
        routine, noColumnNamePattern, collectedResults, resultFields);

    assertEquals(3, collectedResults.size());
    assertEquals("valid_arg", collectedResults.get(0).get("COLUMN_NAME").getStringValue());
    // The fallback name generated by processProcedureArguments when arg is null in list
    assertEquals(
        "arg_retrieval_err_2", collectedResults.get(1).get("COLUMN_NAME").getStringValue());
    assertEquals(
        String.valueOf(Types.VARCHAR),
        collectedResults.get(1).get("DATA_TYPE").getStringValue()); // Default type for null arg
    assertEquals("another_valid_arg", collectedResults.get(2).get("COLUMN_NAME").getStringValue());
  }

  private FieldValueList createProcedureColumnRowForSortTest(
      String cat,
      String schem,
      String procName,
      String specName,
      String colName,
      int ordinal,
      FieldList schemaFields) {
    List<FieldValue> values = new ArrayList<>(20);
    values.add(dbMetadata.createStringFieldValue(cat)); // 1. PROC_CAT
    values.add(dbMetadata.createStringFieldValue(schem)); // 2. PROC_SCHEM
    values.add(dbMetadata.createStringFieldValue(procName)); // 3. PROC_NAME
    values.add(dbMetadata.createStringFieldValue(colName)); // 4. COLUMN_NAME
    values.add(
        dbMetadata.createLongFieldValue(
            (long) DatabaseMetaData.procedureColumnIn)); // 5. COLUMN_TYPE
    values.add(dbMetadata.createLongFieldValue((long) Types.VARCHAR)); // 6. DATA_TYPE
    values.add(dbMetadata.createStringFieldValue("VARCHAR")); // 7. TYPE_NAME
    values.add(dbMetadata.createNullFieldValue()); // 8. PRECISION
    values.add(dbMetadata.createNullFieldValue()); // 9. LENGTH
    values.add(dbMetadata.createNullFieldValue()); // 10. SCALE
    values.add(dbMetadata.createNullFieldValue()); // 11. RADIX
    values.add(
        dbMetadata.createLongFieldValue((long) DatabaseMetaData.procedureNullable)); // 12. NULLABLE
    values.add(dbMetadata.createStringFieldValue("Remark for " + colName)); // 13. REMARKS
    values.add(dbMetadata.createNullFieldValue()); // 14. COLUMN_DEF
    values.add(dbMetadata.createNullFieldValue()); // 15. SQL_DATA_TYPE
    values.add(dbMetadata.createNullFieldValue()); // 16. SQL_DATETIME_SUB
    values.add(dbMetadata.createNullFieldValue()); // 17. CHAR_OCTET_LENGTH
    values.add(dbMetadata.createLongFieldValue((long) ordinal)); // 18. ORDINAL_POSITION
    values.add(dbMetadata.createStringFieldValue("YES")); // 19. IS_NULLABLE
    values.add(dbMetadata.createStringFieldValue(specName)); // 20. SPECIFIC_NAME
    return FieldValueList.of(values, schemaFields);
  }

  @Test
  public void testDefineGetProcedureColumnsComparator() {
    Schema resultSchema = dbMetadata.defineGetProcedureColumnsSchema();
    FieldList schemaFields = resultSchema.getFields();
    List<FieldValueList> results = new ArrayList<>();

    // Order: PROC_CAT, PROC_SCHEM, PROC_NAME, SPECIFIC_NAME, COLUMN_NAME
    results.add(
        createProcedureColumnRowForSortTest(
            "cat_b", "sch_y", "proc_1", "proc_1_spec", "param_a", 1, schemaFields));
    results.add(
        createProcedureColumnRowForSortTest(
            "cat_a", "sch_z", "proc_alpha", "proc_alpha_spec", "arg_z", 2, schemaFields));
    results.add(
        createProcedureColumnRowForSortTest(
            "cat_a",
            "sch_z",
            "proc_alpha",
            "proc_alpha_spec",
            "arg_m",
            1,
            schemaFields)); // Same proc, different col
    results.add(
        createProcedureColumnRowForSortTest(
            null, "sch_x", "proc_beta", "proc_beta_spec", "col_first", 1, schemaFields));
    results.add(
        createProcedureColumnRowForSortTest(
            "cat_a", null, "proc_gamma", "proc_gamma_spec", "input1", 1, schemaFields));

    Comparator<FieldValueList> comparator =
        dbMetadata.defineGetProcedureColumnsComparator(schemaFields);
    assertNotNull(comparator);
    dbMetadata.sortResults(results, comparator, "getProcedureColumns", dbMetadata.LOG);

    assertEquals(5, results.size());

    // 1. Null cat, sch_x, proc_beta, proc_beta_spec, col_first
    assertTrue(results.get(0).get("PROCEDURE_CAT").isNull());
    assertEquals("sch_x", results.get(0).get("PROCEDURE_SCHEM").getStringValue());
    assertEquals("proc_beta", results.get(0).get("PROCEDURE_NAME").getStringValue());
    assertEquals("proc_beta_spec", results.get(0).get("SPECIFIC_NAME").getStringValue());
    assertEquals("col_first", results.get(0).get("COLUMN_NAME").getStringValue());

    // 2. cat_a, Null schem, proc_gamma, proc_gamma_spec, input1
    assertEquals("cat_a", results.get(1).get("PROCEDURE_CAT").getStringValue());
    assertTrue(results.get(1).get("PROCEDURE_SCHEM").isNull());
    assertEquals("proc_gamma", results.get(1).get("PROCEDURE_NAME").getStringValue());
    assertEquals("proc_gamma_spec", results.get(1).get("SPECIFIC_NAME").getStringValue());
    assertEquals("input1", results.get(1).get("COLUMN_NAME").getStringValue());

    // 3. cat_a, sch_z, proc_alpha, proc_alpha_spec, arg_m (m before z)
    assertEquals("cat_a", results.get(2).get("PROCEDURE_CAT").getStringValue());
    assertEquals("sch_z", results.get(2).get("PROCEDURE_SCHEM").getStringValue());
    assertEquals("proc_alpha", results.get(2).get("PROCEDURE_NAME").getStringValue());
    assertEquals("proc_alpha_spec", results.get(2).get("SPECIFIC_NAME").getStringValue());
    assertEquals("arg_m", results.get(2).get("COLUMN_NAME").getStringValue());

    // 4. cat_a, sch_z, proc_alpha, proc_alpha_spec, arg_z
    assertEquals("cat_a", results.get(3).get("PROCEDURE_CAT").getStringValue());
    assertEquals("sch_z", results.get(3).get("PROCEDURE_SCHEM").getStringValue());
    assertEquals("proc_alpha", results.get(3).get("PROCEDURE_NAME").getStringValue());
    assertEquals("proc_alpha_spec", results.get(3).get("SPECIFIC_NAME").getStringValue());
    assertEquals("arg_z", results.get(3).get("COLUMN_NAME").getStringValue());

    // 5. cat_b, sch_y, proc_1, proc_1_spec, param_a
    assertEquals("cat_b", results.get(4).get("PROCEDURE_CAT").getStringValue());
    assertEquals("sch_y", results.get(4).get("PROCEDURE_SCHEM").getStringValue());
    assertEquals("proc_1", results.get(4).get("PROCEDURE_NAME").getStringValue());
    assertEquals("proc_1_spec", results.get(4).get("SPECIFIC_NAME").getStringValue());
    assertEquals("param_a", results.get(4).get("COLUMN_NAME").getStringValue());
  }

  @Test
  public void testDefineGetTableTypesSchema() {
    Schema schema = BigQueryDatabaseMetaData.defineGetTableTypesSchema();

    assertNotNull(schema, "Schema should not be null");
    FieldList fields = schema.getFields();
    assertEquals(1, fields.size(), "Should have one column");

    Field tableTypeField = fields.get("TABLE_TYPE");
    assertNotNull(tableTypeField, "TABLE_TYPE field should exist");
    assertEquals("TABLE_TYPE", tableTypeField.getName(), "Field name should be TABLE_TYPE");
    assertEquals(
        StandardSQLTypeName.STRING,
        tableTypeField.getType().getStandardType(),
        "Field type should be STRING");
    assertEquals(Field.Mode.REQUIRED, tableTypeField.getMode(), "Field mode should be REQUIRED");
  }

  @Test
  public void testPrepareGetTableTypesRows() {
    Schema schema = BigQueryDatabaseMetaData.defineGetTableTypesSchema();
    List<FieldValueList> rows = BigQueryDatabaseMetaData.prepareGetTableTypesRows(schema);

    assertNotNull(rows, "Rows list should not be null");
    String[] expectedTableTypes = {"EXTERNAL", "MATERIALIZED VIEW", "SNAPSHOT", "TABLE", "VIEW"};
    assertEquals(
        expectedTableTypes.length,
        rows.size(),
        "Should have " + expectedTableTypes.length + " rows");

    Set<String> foundTypes = new HashSet<>();
    for (int i = 0; i < rows.size(); i++) {
      FieldValueList row = rows.get(i);
      assertEquals(1, row.size(), "Row " + i + " should have 1 field value");
      assertFalse(row.get(0).isNull(), "FieldValue in row " + i + " should not be SQL NULL");

      String tableType = row.get(0).getStringValue();
      foundTypes.add(tableType);
    }

    assertEquals(
        new HashSet<>(Arrays.asList(expectedTableTypes)),
        foundTypes,
        "All expected table types should be present and correctly mapped");
  }

  @Test
  public void testGetTableTypes() throws SQLException {
    try (ResultSet rs = dbMetadata.getTableTypes()) {
      assertNotNull(rs, "ResultSet from getTableTypes() should not be null");

      ResultSetMetaData rsmd = rs.getMetaData();
      assertNotNull(rsmd, "ResultSetMetaData should not be null");
      assertEquals(1, rsmd.getColumnCount(), "Should have one column");
      assertEquals("TABLE_TYPE", rsmd.getColumnName(1), "Column name should be TABLE_TYPE");
      assertEquals(Types.NVARCHAR, rsmd.getColumnType(1), "Column type should be NVARCHAR");

      List<String> actualTableTypes = new ArrayList<>();
      while (rs.next()) {
        actualTableTypes.add(rs.getString("TABLE_TYPE"));
      }

      String[] expectedTableTypes = {"EXTERNAL", "MATERIALIZED VIEW", "SNAPSHOT", "TABLE", "VIEW"};
      assertEquals(
          expectedTableTypes.length, actualTableTypes.size(), "Number of table types should match");

      Set<String> expectedSet = new HashSet<>(Arrays.asList(expectedTableTypes));
      Set<String> actualSet = new HashSet<>(actualTableTypes);
      assertEquals(
          expectedSet, actualSet, "All expected table types should be present in the ResultSet");
    }
  }

  @Test
  public void testDefineGetSuperTablesSchema() {
    Schema schema = dbMetadata.defineGetSuperTablesSchema();
    assertNotNull(schema, "Schema should not be null");
    FieldList fields = schema.getFields();
    assertEquals(4, fields.size(), "Schema should have 4 fields");

    Field tableCat = fields.get("TABLE_CAT");
    assertNotNull(tableCat);
    assertEquals("TABLE_CAT", tableCat.getName());
    assertEquals(StandardSQLTypeName.STRING, tableCat.getType().getStandardType());
    assertEquals(Field.Mode.NULLABLE, tableCat.getMode());

    Field tableSchem = fields.get("TABLE_SCHEM");
    assertNotNull(tableSchem);
    assertEquals("TABLE_SCHEM", tableSchem.getName());
    assertEquals(StandardSQLTypeName.STRING, tableSchem.getType().getStandardType());
    assertEquals(Field.Mode.NULLABLE, tableSchem.getMode());

    Field tableName = fields.get("TABLE_NAME");
    assertNotNull(tableName);
    assertEquals("TABLE_NAME", tableName.getName());
    assertEquals(StandardSQLTypeName.STRING, tableName.getType().getStandardType());
    assertEquals(Field.Mode.REQUIRED, tableName.getMode());

    Field superTableName = fields.get("SUPERTABLE_NAME");
    assertNotNull(superTableName);
    assertEquals("SUPERTABLE_NAME", superTableName.getName());
    assertEquals(StandardSQLTypeName.STRING, superTableName.getType().getStandardType());
    assertEquals(Field.Mode.REQUIRED, superTableName.getMode());
  }

  @Test
  public void testGetSuperTables_ReturnsEmptyResultSetWithCorrectMetadata() throws SQLException {
    try (ResultSet rs =
        dbMetadata.getSuperTables("testCatalog", "testSchemaPattern", "testTableNamePattern")) {
      assertNotNull(rs, "ResultSet should not be null");
      assertFalse(rs.next(), "ResultSet should be empty (next() should return false)");

      ResultSetMetaData metaData = rs.getMetaData();
      assertNotNull(metaData, "ResultSetMetaData should not be null");
      assertEquals(4, metaData.getColumnCount(), "ResultSetMetaData should have 4 columns");

      // Column 1: TABLE_CAT
      assertEquals("TABLE_CAT", metaData.getColumnName(1));
      assertEquals(Types.NVARCHAR, metaData.getColumnType(1)); // Assuming STRING maps to VARCHAR
      assertEquals(ResultSetMetaData.columnNullable, metaData.isNullable(1));

      // Column 2: TABLE_SCHEM
      assertEquals("TABLE_SCHEM", metaData.getColumnName(2));
      assertEquals(Types.NVARCHAR, metaData.getColumnType(2));
      assertEquals(ResultSetMetaData.columnNullable, metaData.isNullable(2));

      // Column 3: TABLE_NAME
      assertEquals("TABLE_NAME", metaData.getColumnName(3));
      assertEquals(Types.NVARCHAR, metaData.getColumnType(3));
      assertEquals(ResultSetMetaData.columnNoNulls, metaData.isNullable(3)); // REQUIRED

      // Column 4: SUPERTABLE_NAME
      assertEquals("SUPERTABLE_NAME", metaData.getColumnName(4));
      assertEquals(Types.NVARCHAR, metaData.getColumnType(4));
      assertEquals(ResultSetMetaData.columnNoNulls, metaData.isNullable(4)); // REQUIRED
    }
  }

  @Test
  public void testDefineGetSuperTypesSchema() {
    Schema schema = dbMetadata.defineGetSuperTypesSchema();
    assertNotNull(schema, "Schema should not be null");
    FieldList fields = schema.getFields();
    assertEquals(6, fields.size(), "Schema should have 6 fields");

    Field typeCat = fields.get("TYPE_CAT");
    assertNotNull(typeCat);
    assertEquals("TYPE_CAT", typeCat.getName());
    assertEquals(StandardSQLTypeName.STRING, typeCat.getType().getStandardType());
    assertEquals(Field.Mode.NULLABLE, typeCat.getMode());

    Field typeSchem = fields.get("TYPE_SCHEM");
    assertNotNull(typeSchem);
    assertEquals("TYPE_SCHEM", typeSchem.getName());
    assertEquals(StandardSQLTypeName.STRING, typeSchem.getType().getStandardType());
    assertEquals(Field.Mode.NULLABLE, typeSchem.getMode());

    Field typeName = fields.get("TYPE_NAME");
    assertNotNull(typeName);
    assertEquals("TYPE_NAME", typeName.getName());
    assertEquals(StandardSQLTypeName.STRING, typeName.getType().getStandardType());
    assertEquals(Field.Mode.REQUIRED, typeName.getMode());

    Field superTypeCat = fields.get("SUPERTYPE_CAT");
    assertNotNull(superTypeCat);
    assertEquals("SUPERTYPE_CAT", superTypeCat.getName());
    assertEquals(StandardSQLTypeName.STRING, superTypeCat.getType().getStandardType());
    assertEquals(Field.Mode.NULLABLE, superTypeCat.getMode());

    Field superTypeSchem = fields.get("SUPERTYPE_SCHEM");
    assertNotNull(superTypeSchem);
    assertEquals("SUPERTYPE_SCHEM", superTypeSchem.getName());
    assertEquals(StandardSQLTypeName.STRING, superTypeSchem.getType().getStandardType());
    assertEquals(Field.Mode.NULLABLE, superTypeSchem.getMode());

    Field superTypeName = fields.get("SUPERTYPE_NAME");
    assertNotNull(superTypeName);
    assertEquals("SUPERTYPE_NAME", superTypeName.getName());
    assertEquals(StandardSQLTypeName.STRING, superTypeName.getType().getStandardType());
    assertEquals(Field.Mode.REQUIRED, superTypeName.getMode());
  }

  @Test
  public void testGetSuperTypes_ReturnsEmptyResultSetWithCorrectMetadata() throws SQLException {
    try (ResultSet rs =
        dbMetadata.getSuperTypes("testCatalog", "testSchemaPattern", "testTypeNamePattern")) {
      assertNotNull(rs, "ResultSet should not be null");
      assertFalse(rs.next(), "ResultSet should be empty (next() should return false)");

      ResultSetMetaData metaData = rs.getMetaData();
      assertNotNull(metaData, "ResultSetMetaData should not be null");
      assertEquals(6, metaData.getColumnCount(), "ResultSetMetaData should have 6 columns");

      // Column 1: TYPE_CAT
      assertEquals("TYPE_CAT", metaData.getColumnName(1));
      assertEquals(Types.NVARCHAR, metaData.getColumnType(1));
      assertEquals(ResultSetMetaData.columnNullable, metaData.isNullable(1));

      // Column 2: TYPE_SCHEM
      assertEquals("TYPE_SCHEM", metaData.getColumnName(2));
      assertEquals(Types.NVARCHAR, metaData.getColumnType(2));
      assertEquals(ResultSetMetaData.columnNullable, metaData.isNullable(2));

      // Column 3: TYPE_NAME
      assertEquals("TYPE_NAME", metaData.getColumnName(3));
      assertEquals(Types.NVARCHAR, metaData.getColumnType(3));
      assertEquals(ResultSetMetaData.columnNoNulls, metaData.isNullable(3));

      // Column 4: SUPERTYPE_CAT
      assertEquals("SUPERTYPE_CAT", metaData.getColumnName(4));
      assertEquals(Types.NVARCHAR, metaData.getColumnType(4));
      assertEquals(ResultSetMetaData.columnNullable, metaData.isNullable(4));

      // Column 5: SUPERTYPE_SCHEM
      assertEquals("SUPERTYPE_SCHEM", metaData.getColumnName(5));
      assertEquals(Types.NVARCHAR, metaData.getColumnType(5));
      assertEquals(ResultSetMetaData.columnNullable, metaData.isNullable(5));

      // Column 6: SUPERTYPE_NAME
      assertEquals("SUPERTYPE_NAME", metaData.getColumnName(6));
      assertEquals(Types.NVARCHAR, metaData.getColumnType(6));
      assertEquals(ResultSetMetaData.columnNoNulls, metaData.isNullable(6));
    }
  }

  @Test
  public void testDefineGetAttributesSchema() {
    Schema schema = dbMetadata.defineGetAttributesSchema();
    assertNotNull(schema, "Schema should not be null");
    FieldList fields = schema.getFields();
    assertEquals(21, fields.size(), "Schema should have 21 fields");

    assertEquals("TYPE_CAT", fields.get(0).getName());
    assertEquals(StandardSQLTypeName.STRING, fields.get(0).getType().getStandardType());
    assertEquals(Field.Mode.NULLABLE, fields.get(0).getMode());

    assertEquals("ATTR_NAME", fields.get(3).getName());
    assertEquals(StandardSQLTypeName.STRING, fields.get(3).getType().getStandardType());
    assertEquals(Field.Mode.REQUIRED, fields.get(3).getMode());

    assertEquals("DATA_TYPE", fields.get(4).getName());
    assertEquals(StandardSQLTypeName.INT64, fields.get(4).getType().getStandardType());
    assertEquals(Field.Mode.REQUIRED, fields.get(4).getMode());

    assertEquals("ORDINAL_POSITION", fields.get(15).getName());
    assertEquals(StandardSQLTypeName.INT64, fields.get(15).getType().getStandardType());
    assertEquals(Field.Mode.REQUIRED, fields.get(15).getMode());

    assertEquals("IS_NULLABLE", fields.get(16).getName());
    assertEquals(StandardSQLTypeName.STRING, fields.get(16).getType().getStandardType());
    assertEquals(Field.Mode.REQUIRED, fields.get(16).getMode());

    assertEquals("SOURCE_DATA_TYPE", fields.get(20).getName());
    assertEquals(StandardSQLTypeName.INT64, fields.get(20).getType().getStandardType());
    assertEquals(Field.Mode.NULLABLE, fields.get(20).getMode());
  }

  @Test
  public void testGetAttributes_ReturnsEmptyResultSet() throws SQLException {
    try (ResultSet rs =
        dbMetadata.getAttributes("testCat", "testSchema", "testType", "testAttr%")) {
      assertNotNull(rs, "ResultSet should not be null");
      assertFalse(rs.next(), "ResultSet should be empty");

      ResultSetMetaData metaData = rs.getMetaData();
      assertEquals(21, metaData.getColumnCount(), "ResultSetMetaData should have 21 columns");

      assertEquals("TYPE_CAT", metaData.getColumnName(1));
      assertEquals(Types.NVARCHAR, metaData.getColumnType(1));
      assertEquals(ResultSetMetaData.columnNullable, metaData.isNullable(1));

      assertEquals("ATTR_NAME", metaData.getColumnName(4));
      assertEquals(Types.NVARCHAR, metaData.getColumnType(4));
      assertEquals(ResultSetMetaData.columnNoNulls, metaData.isNullable(4));

      assertEquals("DATA_TYPE", metaData.getColumnName(5));
      assertEquals(Types.BIGINT, metaData.getColumnType(5));
      assertEquals(ResultSetMetaData.columnNoNulls, metaData.isNullable(5));

      assertEquals("ORDINAL_POSITION", metaData.getColumnName(16));
      assertEquals(Types.BIGINT, metaData.getColumnType(16));
      assertEquals(ResultSetMetaData.columnNoNulls, metaData.isNullable(16));

      assertEquals("IS_NULLABLE", metaData.getColumnName(17));
      assertEquals(Types.NVARCHAR, metaData.getColumnType(17));
      assertEquals(ResultSetMetaData.columnNoNulls, metaData.isNullable(17));

      assertEquals("SOURCE_DATA_TYPE", metaData.getColumnName(21));
      assertEquals(Types.BIGINT, metaData.getColumnType(21));
      assertEquals(ResultSetMetaData.columnNullable, metaData.isNullable(21));
    }
  }

  @Test
  public void testDefineGetBestRowIdentifierSchema() {
    Schema schema = dbMetadata.defineGetBestRowIdentifierSchema();
    assertNotNull(schema, "Schema should not be null");
    FieldList fields = schema.getFields();
    assertEquals(8, fields.size(), "Schema should have 8 fields");

    assertEquals("SCOPE", fields.get(0).getName());
    assertEquals(StandardSQLTypeName.INT64, fields.get(0).getType().getStandardType());
    assertEquals(Field.Mode.REQUIRED, fields.get(0).getMode());

    assertEquals("COLUMN_NAME", fields.get(1).getName());
    assertEquals(StandardSQLTypeName.STRING, fields.get(1).getType().getStandardType());
    assertEquals(Field.Mode.REQUIRED, fields.get(1).getMode());

    assertEquals("DATA_TYPE", fields.get(2).getName());
    assertEquals(StandardSQLTypeName.INT64, fields.get(2).getType().getStandardType());
    assertEquals(Field.Mode.REQUIRED, fields.get(2).getMode());

    assertEquals("BUFFER_LENGTH", fields.get(5).getName());
    assertEquals(StandardSQLTypeName.INT64, fields.get(5).getType().getStandardType());
    assertEquals(Field.Mode.NULLABLE, fields.get(5).getMode());

    assertEquals("DECIMAL_DIGITS", fields.get(6).getName());
    assertEquals(StandardSQLTypeName.INT64, fields.get(6).getType().getStandardType());
    assertEquals(Field.Mode.NULLABLE, fields.get(6).getMode());

    assertEquals("PSEUDO_COLUMN", fields.get(7).getName());
    assertEquals(StandardSQLTypeName.INT64, fields.get(7).getType().getStandardType());
    assertEquals(Field.Mode.REQUIRED, fields.get(7).getMode());
  }

  @Test
  public void testGetBestRowIdentifier_ReturnsEmptyResultSetWithCorrectMetadata()
      throws SQLException {
    int testScope = DatabaseMetaData.bestRowSession;
    boolean testNullable = true;

    try (ResultSet rs =
        dbMetadata.getBestRowIdentifier(
            "testCat", "testSchema", "testTable", testScope, testNullable)) {
      assertNotNull(rs, "ResultSet should not be null");
      assertFalse(rs.next(), "ResultSet should be empty");

      ResultSetMetaData metaData = rs.getMetaData();
      assertEquals(8, metaData.getColumnCount(), "ResultSetMetaData should have 8 columns");

      assertEquals("SCOPE", metaData.getColumnName(1));
      assertEquals(Types.BIGINT, metaData.getColumnType(1));
      assertEquals(ResultSetMetaData.columnNoNulls, metaData.isNullable(1));

      assertEquals("COLUMN_NAME", metaData.getColumnName(2));
      assertEquals(Types.NVARCHAR, metaData.getColumnType(2));
      assertEquals(ResultSetMetaData.columnNoNulls, metaData.isNullable(2));

      assertEquals("DATA_TYPE", metaData.getColumnName(3));
      assertEquals(Types.BIGINT, metaData.getColumnType(3));
      assertEquals(ResultSetMetaData.columnNoNulls, metaData.isNullable(3));

      assertEquals("BUFFER_LENGTH", metaData.getColumnName(6));
      assertEquals(Types.BIGINT, metaData.getColumnType(6));
      assertEquals(ResultSetMetaData.columnNullable, metaData.isNullable(6));

      assertEquals("PSEUDO_COLUMN", metaData.getColumnName(8));
      assertEquals(Types.BIGINT, metaData.getColumnType(8));
      assertEquals(ResultSetMetaData.columnNoNulls, metaData.isNullable(8));
    }
  }

  @Test
  public void testDefineGetUDTsSchema() {
    Schema schema = dbMetadata.defineGetUDTsSchema();
    assertNotNull(schema, "Schema should not be null");
    FieldList fields = schema.getFields();
    assertEquals(7, fields.size(), "Schema should have 7 fields");

    assertEquals("TYPE_NAME", fields.get("TYPE_NAME").getName());
    assertEquals(StandardSQLTypeName.STRING, fields.get("TYPE_NAME").getType().getStandardType());
    assertEquals(Field.Mode.REQUIRED, fields.get("TYPE_NAME").getMode());

    assertEquals("CLASS_NAME", fields.get("CLASS_NAME").getName());
    assertEquals(StandardSQLTypeName.STRING, fields.get("CLASS_NAME").getType().getStandardType());
    assertEquals(Field.Mode.REQUIRED, fields.get("CLASS_NAME").getMode());

    assertEquals("DATA_TYPE", fields.get("DATA_TYPE").getName());
    assertEquals(StandardSQLTypeName.INT64, fields.get("DATA_TYPE").getType().getStandardType());
    assertEquals(Field.Mode.REQUIRED, fields.get("DATA_TYPE").getMode());

    assertEquals("BASE_TYPE", fields.get("BASE_TYPE").getName());
    assertEquals(StandardSQLTypeName.INT64, fields.get("BASE_TYPE").getType().getStandardType());
    assertEquals(Field.Mode.NULLABLE, fields.get("BASE_TYPE").getMode());
  }

  @Test
  public void testGetUDTs_ReturnsEmptyResultSet() throws SQLException {
    int[] types = {Types.STRUCT, Types.DISTINCT};
    try (ResultSet rs = dbMetadata.getUDTs("testCat", "testSchema%", "testType%", types)) {
      assertNotNull(rs, "ResultSet should not be null");
      assertFalse(rs.next(), "ResultSet should be empty");

      ResultSetMetaData metaData = rs.getMetaData();
      assertEquals(7, metaData.getColumnCount(), "ResultSetMetaData should have 7 columns");

      assertEquals("TYPE_NAME", metaData.getColumnName(3));
      assertEquals(Types.NVARCHAR, metaData.getColumnType(3));
      assertEquals(ResultSetMetaData.columnNoNulls, metaData.isNullable(3));

      assertEquals("DATA_TYPE", metaData.getColumnName(5));
      assertEquals(Types.BIGINT, metaData.getColumnType(5));
      assertEquals(ResultSetMetaData.columnNoNulls, metaData.isNullable(5));

      assertEquals("BASE_TYPE", metaData.getColumnName(7));
      assertEquals(Types.BIGINT, metaData.getColumnType(7));
      assertEquals(ResultSetMetaData.columnNullable, metaData.isNullable(7));
    }
  }

  @Test
  public void testDefineGetIndexInfoSchema() {
    Schema schema = dbMetadata.defineGetIndexInfoSchema();
    assertNotNull(schema, "Schema should not be null");
    FieldList fields = schema.getFields();
    assertEquals(13, fields.size(), "Schema should have 13 fields");

    assertEquals("TABLE_NAME", fields.get(2).getName());
    assertEquals(StandardSQLTypeName.STRING, fields.get(2).getType().getStandardType());
    assertEquals(Field.Mode.REQUIRED, fields.get(2).getMode());

    assertEquals("NON_UNIQUE", fields.get(3).getName());
    assertEquals(StandardSQLTypeName.BOOL, fields.get(3).getType().getStandardType());
    assertEquals(Field.Mode.REQUIRED, fields.get(3).getMode());

    assertEquals("TYPE", fields.get(6).getName());
    assertEquals(StandardSQLTypeName.INT64, fields.get(6).getType().getStandardType());
    assertEquals(Field.Mode.REQUIRED, fields.get(6).getMode());

    assertEquals("CARDINALITY", fields.get(10).getName());
    assertEquals(StandardSQLTypeName.INT64, fields.get(10).getType().getStandardType());
    assertEquals(Field.Mode.NULLABLE, fields.get(10).getMode());
  }

  @Test
  public void testGetIndexInfo_ReturnsEmptyResultSetWithCorrectMetadata() throws SQLException {
    try (ResultSet rs = dbMetadata.getIndexInfo("testCat", "testSchema", "testTable", true, true)) {
      assertNotNull(rs, "ResultSet should not be null");
      assertFalse(rs.next(), "ResultSet should be empty");

      ResultSetMetaData metaData = rs.getMetaData();
      assertEquals(13, metaData.getColumnCount(), "ResultSetMetaData should have 13 columns");

      assertEquals("TABLE_NAME", metaData.getColumnName(3));
      assertEquals(Types.NVARCHAR, metaData.getColumnType(3));
      assertEquals(ResultSetMetaData.columnNoNulls, metaData.isNullable(3));

      assertEquals("NON_UNIQUE", metaData.getColumnName(4));
      assertEquals(Types.BOOLEAN, metaData.getColumnType(4));
      assertEquals(ResultSetMetaData.columnNoNulls, metaData.isNullable(4));

      assertEquals("TYPE", metaData.getColumnName(7));
      assertEquals(Types.BIGINT, metaData.getColumnType(7));
      assertEquals(ResultSetMetaData.columnNoNulls, metaData.isNullable(7));

      assertEquals("CARDINALITY", metaData.getColumnName(11));
      assertEquals(Types.BIGINT, metaData.getColumnType(11));
      assertEquals(ResultSetMetaData.columnNullable, metaData.isNullable(11));
    }
  }

  @Test
  public void testDefineGetTablePrivilegesSchema() {
    Schema schema = dbMetadata.defineGetTablePrivilegesSchema();
    assertNotNull(schema, "Schema should not be null");
    FieldList fields = schema.getFields();
    assertEquals(7, fields.size(), "Schema should have 7 fields");

    assertEquals("TABLE_CAT", fields.get(0).getName());
    assertEquals(StandardSQLTypeName.STRING, fields.get(0).getType().getStandardType());
    assertEquals(Field.Mode.NULLABLE, fields.get(0).getMode());

    assertEquals("TABLE_NAME", fields.get(2).getName());
    assertEquals(StandardSQLTypeName.STRING, fields.get(2).getType().getStandardType());
    assertEquals(Field.Mode.REQUIRED, fields.get(2).getMode());

    assertEquals("GRANTEE", fields.get(4).getName());
    assertEquals(StandardSQLTypeName.STRING, fields.get(4).getType().getStandardType());
    assertEquals(Field.Mode.REQUIRED, fields.get(4).getMode());

    assertEquals("PRIVILEGE", fields.get(5).getName());
    assertEquals(StandardSQLTypeName.STRING, fields.get(5).getType().getStandardType());
    assertEquals(Field.Mode.REQUIRED, fields.get(5).getMode());

    assertEquals("IS_GRANTABLE", fields.get(6).getName());
    assertEquals(StandardSQLTypeName.STRING, fields.get(6).getType().getStandardType());
    assertEquals(Field.Mode.NULLABLE, fields.get(6).getMode());
  }

  @Test
  public void testGetTablePrivileges_ReturnsEmptyResultSetWithCorrectMetadata()
      throws SQLException {
    try (ResultSet rs = dbMetadata.getTablePrivileges("testCat", "testSchema%", "testTable%")) {
      assertNotNull(rs, "ResultSet should not be null");
      assertFalse(rs.next(), "ResultSet should be empty");

      ResultSetMetaData metaData = rs.getMetaData();
      assertEquals(7, metaData.getColumnCount(), "ResultSetMetaData should have 7 columns");

      assertEquals("TABLE_CAT", metaData.getColumnName(1));
      assertEquals(Types.NVARCHAR, metaData.getColumnType(1));
      assertEquals(ResultSetMetaData.columnNullable, metaData.isNullable(1));

      assertEquals("TABLE_NAME", metaData.getColumnName(3));
      assertEquals(Types.NVARCHAR, metaData.getColumnType(3));
      assertEquals(ResultSetMetaData.columnNoNulls, metaData.isNullable(3));

      assertEquals("GRANTEE", metaData.getColumnName(5));
      assertEquals(Types.NVARCHAR, metaData.getColumnType(5));
      assertEquals(ResultSetMetaData.columnNoNulls, metaData.isNullable(5));

      assertEquals("PRIVILEGE", metaData.getColumnName(6));
      assertEquals(Types.NVARCHAR, metaData.getColumnType(6));
      assertEquals(ResultSetMetaData.columnNoNulls, metaData.isNullable(6));

      assertEquals("IS_GRANTABLE", metaData.getColumnName(7));
      assertEquals(Types.NVARCHAR, metaData.getColumnType(7));
      assertEquals(ResultSetMetaData.columnNullable, metaData.isNullable(7));
    }
  }

  @Test
  public void testDefineGetColumnPrivilegesSchema() {
    Schema schema = dbMetadata.defineGetColumnPrivilegesSchema();
    assertNotNull(schema, "Schema should not be null");
    FieldList fields = schema.getFields();
    assertEquals(8, fields.size(), "Schema should have 8 fields");

    assertEquals("TABLE_SCHEM", fields.get(1).getName());
    assertEquals(StandardSQLTypeName.STRING, fields.get(1).getType().getStandardType());
    assertEquals(Field.Mode.NULLABLE, fields.get(1).getMode());

    assertEquals("COLUMN_NAME", fields.get(3).getName());
    assertEquals(StandardSQLTypeName.STRING, fields.get(3).getType().getStandardType());
    assertEquals(Field.Mode.REQUIRED, fields.get(3).getMode());

    assertEquals("GRANTOR", fields.get(4).getName());
    assertEquals(StandardSQLTypeName.STRING, fields.get(4).getType().getStandardType());
    assertEquals(Field.Mode.NULLABLE, fields.get(4).getMode());

    assertEquals("PRIVILEGE", fields.get(6).getName());
    assertEquals(StandardSQLTypeName.STRING, fields.get(6).getType().getStandardType());
    assertEquals(Field.Mode.REQUIRED, fields.get(6).getMode());

    assertEquals("IS_GRANTABLE", fields.get(7).getName());
    assertEquals(StandardSQLTypeName.STRING, fields.get(7).getType().getStandardType());
    assertEquals(Field.Mode.NULLABLE, fields.get(7).getMode());
  }

  @Test
  public void testGetColumnPrivileges_ReturnsEmptyResultSetWithCorrectMetadata()
      throws SQLException {
    try (ResultSet rs =
        dbMetadata.getColumnPrivileges("testCat", "testSchema", "testTable", "testCol%")) {
      assertNotNull(rs, "ResultSet should not be null");
      assertFalse(rs.next(), "ResultSet should be empty");

      ResultSetMetaData metaData = rs.getMetaData();
      assertEquals(8, metaData.getColumnCount(), "ResultSetMetaData should have 8 columns");

      assertEquals("TABLE_SCHEM", metaData.getColumnName(2));
      assertEquals(Types.NVARCHAR, metaData.getColumnType(2));
      assertEquals(ResultSetMetaData.columnNullable, metaData.isNullable(2));

      assertEquals("COLUMN_NAME", metaData.getColumnName(4));
      assertEquals(Types.NVARCHAR, metaData.getColumnType(4));
      assertEquals(ResultSetMetaData.columnNoNulls, metaData.isNullable(4));

      assertEquals("GRANTOR", metaData.getColumnName(5));
      assertEquals(Types.NVARCHAR, metaData.getColumnType(5));
      assertEquals(ResultSetMetaData.columnNullable, metaData.isNullable(5));

      assertEquals("PRIVILEGE", metaData.getColumnName(7));
      assertEquals(Types.NVARCHAR, metaData.getColumnType(7));
      assertEquals(ResultSetMetaData.columnNoNulls, metaData.isNullable(7));

      assertEquals("IS_GRANTABLE", metaData.getColumnName(8));
      assertEquals(Types.NVARCHAR, metaData.getColumnType(8));
      assertEquals(ResultSetMetaData.columnNullable, metaData.isNullable(8));
    }
  }

  @Test
  public void testDefineGetVersionColumnsSchema() {
    Schema schema = dbMetadata.defineGetVersionColumnsSchema();
    assertNotNull(schema, "Schema should not be null");
    FieldList fields = schema.getFields();
    assertEquals(8, fields.size(), "Schema should have 8 fields");

    assertEquals("SCOPE", fields.get(0).getName());
    assertEquals(StandardSQLTypeName.INT64, fields.get(0).getType().getStandardType());
    assertEquals(Field.Mode.NULLABLE, fields.get(0).getMode());

    assertEquals("COLUMN_NAME", fields.get(1).getName());
    assertEquals(StandardSQLTypeName.STRING, fields.get(1).getType().getStandardType());
    assertEquals(Field.Mode.REQUIRED, fields.get(1).getMode());

    assertEquals("DATA_TYPE", fields.get(2).getName());
    assertEquals(StandardSQLTypeName.INT64, fields.get(2).getType().getStandardType());
    assertEquals(Field.Mode.REQUIRED, fields.get(2).getMode());

    assertEquals("BUFFER_LENGTH", fields.get(5).getName());
    assertEquals(StandardSQLTypeName.INT64, fields.get(5).getType().getStandardType());
    assertEquals(Field.Mode.REQUIRED, fields.get(5).getMode());

    assertEquals("PSEUDO_COLUMN", fields.get(7).getName());
    assertEquals(StandardSQLTypeName.INT64, fields.get(7).getType().getStandardType());
    assertEquals(Field.Mode.REQUIRED, fields.get(7).getMode());
  }

  @Test
  public void testGetVersionColumns_ReturnsEmptyResultSetWithCorrectMetadata() throws SQLException {
    try (ResultSet rs = dbMetadata.getVersionColumns("testCat", "testSchema", "testTable")) {
      assertNotNull(rs, "ResultSet should not be null");
      assertFalse(rs.next(), "ResultSet should be empty");

      ResultSetMetaData metaData = rs.getMetaData();
      assertEquals(8, metaData.getColumnCount(), "ResultSetMetaData should have 8 columns");

      assertEquals("SCOPE", metaData.getColumnName(1));
      assertEquals(Types.BIGINT, metaData.getColumnType(1));
      assertEquals(ResultSetMetaData.columnNullable, metaData.isNullable(1));

      assertEquals("COLUMN_NAME", metaData.getColumnName(2));
      assertEquals(Types.NVARCHAR, metaData.getColumnType(2));
      assertEquals(ResultSetMetaData.columnNoNulls, metaData.isNullable(2));

      assertEquals("DATA_TYPE", metaData.getColumnName(3));
      assertEquals(Types.BIGINT, metaData.getColumnType(3));
      assertEquals(ResultSetMetaData.columnNoNulls, metaData.isNullable(3));

      assertEquals("BUFFER_LENGTH", metaData.getColumnName(6));
      assertEquals(Types.BIGINT, metaData.getColumnType(6));
      assertEquals(ResultSetMetaData.columnNoNulls, metaData.isNullable(6));

      assertEquals("PSEUDO_COLUMN", metaData.getColumnName(8));
      assertEquals(Types.BIGINT, metaData.getColumnType(8));
      assertEquals(ResultSetMetaData.columnNoNulls, metaData.isNullable(8));
    }
  }

  @Test
  public void testDefineGetPseudoColumnsSchema() {
    Schema schema = dbMetadata.defineGetPseudoColumnsSchema();
    assertNotNull(schema, "Schema should not be null");
    FieldList fields = schema.getFields();
    assertEquals(12, fields.size(), "Schema should have 12 fields");

    assertEquals("TABLE_NAME", fields.get(2).getName());
    assertEquals(StandardSQLTypeName.STRING, fields.get(2).getType().getStandardType());
    assertEquals(Field.Mode.REQUIRED, fields.get(2).getMode());

    assertEquals("COLUMN_NAME", fields.get(3).getName());
    assertEquals(StandardSQLTypeName.STRING, fields.get(3).getType().getStandardType());
    assertEquals(Field.Mode.REQUIRED, fields.get(3).getMode());

    assertEquals("DATA_TYPE", fields.get(4).getName());
    assertEquals(StandardSQLTypeName.INT64, fields.get(4).getType().getStandardType());
    assertEquals(Field.Mode.REQUIRED, fields.get(4).getMode());

    assertEquals("COLUMN_SIZE", fields.get(5).getName());
    assertEquals(StandardSQLTypeName.INT64, fields.get(5).getType().getStandardType());
    assertEquals(Field.Mode.REQUIRED, fields.get(5).getMode());

    assertEquals("COLUMN_USAGE", fields.get(8).getName());
    assertEquals(StandardSQLTypeName.STRING, fields.get(8).getType().getStandardType());
    assertEquals(Field.Mode.REQUIRED, fields.get(8).getMode());

    assertEquals("IS_NULLABLE", fields.get(11).getName());
    assertEquals(StandardSQLTypeName.STRING, fields.get(11).getType().getStandardType());
    assertEquals(Field.Mode.REQUIRED, fields.get(11).getMode());
  }

  @Test
  public void testGetPseudoColumns_ReturnsEmptyResultSet() throws SQLException {
    try (ResultSet rs = dbMetadata.getPseudoColumns("testCat", "testSchema%", "testTable%", "%")) {
      assertNotNull(rs, "ResultSet should not be null");
      assertFalse(rs.next(), "ResultSet should be empty");

      ResultSetMetaData metaData = rs.getMetaData();
      assertEquals(12, metaData.getColumnCount(), "ResultSetMetaData should have 12 columns");

      assertEquals("TABLE_NAME", metaData.getColumnName(3));
      assertEquals(Types.NVARCHAR, metaData.getColumnType(3));
      assertEquals(ResultSetMetaData.columnNoNulls, metaData.isNullable(3));

      assertEquals("COLUMN_NAME", metaData.getColumnName(4));
      assertEquals(Types.NVARCHAR, metaData.getColumnType(4));
      assertEquals(ResultSetMetaData.columnNoNulls, metaData.isNullable(4));

      assertEquals("DATA_TYPE", metaData.getColumnName(5));
      assertEquals(Types.BIGINT, metaData.getColumnType(5));
      assertEquals(ResultSetMetaData.columnNoNulls, metaData.isNullable(5));

      assertEquals("COLUMN_SIZE", metaData.getColumnName(6));
      assertEquals(Types.BIGINT, metaData.getColumnType(6));
      assertEquals(ResultSetMetaData.columnNoNulls, metaData.isNullable(6));

      assertEquals("COLUMN_USAGE", metaData.getColumnName(9));
      assertEquals(Types.NVARCHAR, metaData.getColumnType(9));
      assertEquals(ResultSetMetaData.columnNoNulls, metaData.isNullable(9));

      assertEquals("IS_NULLABLE", metaData.getColumnName(12));
      assertEquals(Types.NVARCHAR, metaData.getColumnType(12));
      assertEquals(ResultSetMetaData.columnNoNulls, metaData.isNullable(12));
    }
  }

  @Test
  public void testDefineGetFunctionsSchema() {
    Schema schema = dbMetadata.defineGetFunctionsSchema();
    assertNotNull(schema);
    FieldList fields = schema.getFields();
    assertEquals(6, fields.size());

    Field funcCat = fields.get("FUNCTION_CAT");
    assertEquals("FUNCTION_CAT", funcCat.getName());
    assertEquals(StandardSQLTypeName.STRING, funcCat.getType().getStandardType());
    assertEquals(Field.Mode.NULLABLE, funcCat.getMode());

    Field funcSchem = fields.get("FUNCTION_SCHEM");
    assertEquals("FUNCTION_SCHEM", funcSchem.getName());
    assertEquals(StandardSQLTypeName.STRING, funcSchem.getType().getStandardType());
    assertEquals(Field.Mode.NULLABLE, funcSchem.getMode());

    Field funcName = fields.get("FUNCTION_NAME");
    assertEquals("FUNCTION_NAME", funcName.getName());
    assertEquals(StandardSQLTypeName.STRING, funcName.getType().getStandardType());
    assertEquals(Field.Mode.REQUIRED, funcName.getMode());

    Field remarks = fields.get("REMARKS");
    assertEquals("REMARKS", remarks.getName());
    assertEquals(StandardSQLTypeName.STRING, remarks.getType().getStandardType());
    assertEquals(Field.Mode.NULLABLE, remarks.getMode());

    Field funcType = fields.get("FUNCTION_TYPE");
    assertEquals("FUNCTION_TYPE", funcType.getName());
    assertEquals(StandardSQLTypeName.INT64, funcType.getType().getStandardType());
    assertEquals(Field.Mode.REQUIRED, funcType.getMode());

    Field specificName = fields.get("SPECIFIC_NAME");
    assertEquals("SPECIFIC_NAME", specificName.getName());
    assertEquals(StandardSQLTypeName.STRING, specificName.getType().getStandardType());
    assertEquals(Field.Mode.REQUIRED, specificName.getMode());
  }

  @Test
  public void testProcessFunctionInfo_ScalarFunction() {
    Schema resultSchema = dbMetadata.defineGetFunctionsSchema();
    FieldList resultSchemaFields = resultSchema.getFields();
    List<FieldValueList> collectedResults = Collections.synchronizedList(new ArrayList<>());

    String catalog = "proj-func";
    String schema = "dataset_func";
    String name = "my_scalar_func";
    String description = "A test scalar function";

    Routine routine = mockBigQueryRoutine(catalog, schema, name, "SCALAR_FUNCTION", description);

    dbMetadata.processFunctionInfo(routine, collectedResults, resultSchemaFields);

    assertEquals(1, collectedResults.size());
    FieldValueList row = collectedResults.get(0);
    assertNotNull(row);
    assertEquals(6, row.size());
    assertEquals(catalog, row.get("FUNCTION_CAT").getStringValue());
    assertEquals(schema, row.get("FUNCTION_SCHEM").getStringValue());
    assertEquals(name, row.get("FUNCTION_NAME").getStringValue());
    assertEquals(description, row.get("REMARKS").getStringValue());
    assertEquals(
        String.valueOf(DatabaseMetaData.functionResultUnknown),
        row.get("FUNCTION_TYPE").getStringValue());
    assertEquals(name, row.get("SPECIFIC_NAME").getStringValue());
  }

  @Test
  public void testProcessFunctionInfo_TableFunction() {
    Schema resultSchema = dbMetadata.defineGetFunctionsSchema();
    FieldList resultSchemaFields = resultSchema.getFields();
    List<FieldValueList> collectedResults = Collections.synchronizedList(new ArrayList<>());

    String catalog = "proj-func";
    String schema = "dataset_func";
    String name = "my_table_func";
    String description = "A test Table function";

    Routine routine = mockBigQueryRoutine(catalog, schema, name, "TABLE_FUNCTION", description);

    dbMetadata.processFunctionInfo(routine, collectedResults, resultSchemaFields);

    assertEquals(1, collectedResults.size());
    FieldValueList row = collectedResults.get(0);
    assertNotNull(row);
    assertEquals(6, row.size());
    assertEquals(catalog, row.get("FUNCTION_CAT").getStringValue());
    assertEquals(schema, row.get("FUNCTION_SCHEM").getStringValue());
    assertEquals(name, row.get("FUNCTION_NAME").getStringValue());
    assertEquals(description, row.get("REMARKS").getStringValue());
    assertEquals(
        String.valueOf(DatabaseMetaData.functionReturnsTable),
        row.get("FUNCTION_TYPE").getStringValue());
    assertEquals(name, row.get("SPECIFIC_NAME").getStringValue());
  }

  private FieldValueList createFunctionRow(
      String cat,
      String schem,
      String name,
      String specName,
      int funcType,
      FieldList schemaFields) {
    List<FieldValue> values = new ArrayList<>();
    values.add(dbMetadata.createStringFieldValue(cat)); // FUNCTION_CAT
    values.add(dbMetadata.createStringFieldValue(schem)); // FUNCTION_SCHEM
    values.add(dbMetadata.createStringFieldValue(name)); // FUNCTION_NAME
    values.add(dbMetadata.createStringFieldValue("Remark for " + name)); // REMARKS
    values.add(dbMetadata.createLongFieldValue((long) funcType)); // FUNCTION_TYPE
    values.add(dbMetadata.createStringFieldValue(specName)); // SPECIFIC_NAME
    return FieldValueList.of(values, schemaFields);
  }

  @Test
  public void testSortResults_Functions() {
    Schema resultSchema = dbMetadata.defineGetFunctionsSchema();
    FieldList schemaFields = resultSchema.getFields();
    List<FieldValueList> results = new ArrayList<>();

    // Add rows in unsorted order
    results.add(
        createFunctionRow(
            "cat_b",
            "sch_c",
            "func_1",
            "func_1_spec",
            DatabaseMetaData.functionResultUnknown,
            schemaFields));
    results.add(
        createFunctionRow(
            "cat_a",
            "sch_z",
            "func_alpha",
            "func_alpha_spec",
            DatabaseMetaData.functionReturnsTable,
            schemaFields));
    results.add(
        createFunctionRow(
            "cat_a",
            "sch_z",
            "func_beta",
            "func_beta_spec",
            DatabaseMetaData.functionResultUnknown,
            schemaFields));
    results.add(
        createFunctionRow(
            null,
            "sch_y",
            "func_gamma",
            "func_gamma_spec",
            DatabaseMetaData.functionReturnsTable,
            schemaFields));
    results.add(
        createFunctionRow(
            "cat_a",
            null,
            "func_delta",
            "func_delta_spec",
            DatabaseMetaData.functionResultUnknown,
            schemaFields));
    results.add(
        createFunctionRow(
            "cat_a",
            "sch_z",
            "func_alpha",
            "func_alpha_spec_older",
            DatabaseMetaData.functionReturnsTable,
            schemaFields));

    Comparator<FieldValueList> comparator = dbMetadata.defineGetFunctionsComparator(schemaFields);
    dbMetadata.sortResults(results, comparator, "getFunctions", dbMetadata.LOG);

    // Expected Order: Null Cat, then Cat A (Null Schem, then sch_z), then Cat B. Within that, Name,
    // then Spec Name.
    assertEquals(6, results.size());

    // Check order based on the comparator (CAT, SCHEM, NAME, SPECIFIC_NAME)
    assertEquals("func_gamma", results.get(0).get("FUNCTION_NAME").getStringValue()); // null cat
    assertEquals(
        "func_delta", results.get(1).get("FUNCTION_NAME").getStringValue()); // cat_a, null schem
    assertEquals(
        "func_alpha",
        results.get(2).get("FUNCTION_NAME").getStringValue()); // cat_a, sch_z, alpha, spec
    assertEquals(
        "func_alpha",
        results.get(3).get("FUNCTION_NAME").getStringValue()); // cat_a, sch_z, alpha, spec_older
    assertEquals(
        "func_beta", results.get(4).get("FUNCTION_NAME").getStringValue()); // cat_a, sch_z, beta
    assertEquals("func_1", results.get(5).get("FUNCTION_NAME").getStringValue()); // cat_b
  }

  @Test
  public void testDefineGetTypeInfoSchema() {
    Schema schema = dbMetadata.defineGetTypeInfoSchema();
    assertNotNull(schema, "Schema should not be null");
    FieldList fields = schema.getFields();
    assertEquals(18, fields.size(), "Schema should have 18 fields");

    Field typeName = fields.get("TYPE_NAME");
    assertNotNull(typeName);
    assertEquals("TYPE_NAME", typeName.getName());
    assertEquals(StandardSQLTypeName.STRING, typeName.getType().getStandardType());
    assertEquals(Field.Mode.REQUIRED, typeName.getMode());

    Field dataType = fields.get("DATA_TYPE");
    assertNotNull(dataType);
    assertEquals("DATA_TYPE", dataType.getName());
    assertEquals(StandardSQLTypeName.INT64, dataType.getType().getStandardType());
    assertEquals(Field.Mode.REQUIRED, dataType.getMode());

    Field precision = fields.get("PRECISION");
    assertNotNull(precision);
    assertEquals("PRECISION", precision.getName());
    assertEquals(StandardSQLTypeName.INT64, precision.getType().getStandardType());
    assertEquals(Field.Mode.NULLABLE, precision.getMode());

    Field caseSensitive = fields.get("CASE_SENSITIVE");
    assertNotNull(caseSensitive);
    assertEquals("CASE_SENSITIVE", caseSensitive.getName());
    assertEquals(StandardSQLTypeName.BOOL, caseSensitive.getType().getStandardType());
    assertEquals(Field.Mode.REQUIRED, caseSensitive.getMode());

    Field numPrecRadix = fields.get("NUM_PREC_RADIX");
    assertNotNull(numPrecRadix);
    assertEquals("NUM_PREC_RADIX", numPrecRadix.getName());
    assertEquals(StandardSQLTypeName.INT64, numPrecRadix.getType().getStandardType());
    assertEquals(Field.Mode.NULLABLE, numPrecRadix.getMode());
  }

  @Test
  public void testPrepareGetTypeInfoRows() {
    Schema typeInfoSchema = dbMetadata.defineGetTypeInfoSchema();
    FieldList schemaFields = typeInfoSchema.getFields();
    List<FieldValueList> rows = dbMetadata.prepareGetTypeInfoRows(schemaFields);

    assertNotNull(rows, "Rows list should not be null");
    assertEquals(17, rows.size(), "Should have 17 rows for 17 types");

    // INT64 (should be BIGINT in JDBC)
    Optional<FieldValueList> int64RowOpt =
        rows.stream()
            .filter(row -> "INT64".equals(row.get("TYPE_NAME").getStringValue()))
            .findFirst();
    assertTrue(int64RowOpt.isPresent(), "INT64 type info row should exist");
    FieldValueList int64Row = int64RowOpt.get();
    assertEquals(String.valueOf(Types.BIGINT), int64Row.get("DATA_TYPE").getStringValue());
    assertEquals("19", int64Row.get("PRECISION").getStringValue());
    assertEquals(
        String.valueOf(DatabaseMetaData.typeNullable), int64Row.get("NULLABLE").getStringValue());
    assertEquals("0", int64Row.get("CASE_SENSITIVE").getStringValue());
    assertEquals("10", int64Row.get("NUM_PREC_RADIX").getStringValue());

    // BOOL (should be BOOLEAN in JDBC)
    Optional<FieldValueList> boolRowOpt =
        rows.stream()
            .filter(row -> "BOOL".equals(row.get("TYPE_NAME").getStringValue()))
            .findFirst();
    assertTrue(boolRowOpt.isPresent(), "BOOL type info row should exist");
    FieldValueList boolRow = boolRowOpt.get();
    assertEquals(String.valueOf(Types.BOOLEAN), boolRow.get("DATA_TYPE").getStringValue());
    assertEquals("1", boolRow.get("PRECISION").getStringValue());
    assertEquals(
        String.valueOf(DatabaseMetaData.typeNullable), boolRow.get("NULLABLE").getStringValue());
    assertEquals("0", boolRow.get("CASE_SENSITIVE").getStringValue()); // false
    assertTrue(boolRow.get("NUM_PREC_RADIX").isNull());

    // STRING (should be NVARCHAR in JDBC)
    Optional<FieldValueList> stringRowOpt =
        rows.stream()
            .filter(row -> "STRING".equals(row.get("TYPE_NAME").getStringValue()))
            .findFirst();
    assertTrue(stringRowOpt.isPresent(), "STRING type info row should exist");
    FieldValueList stringRow = stringRowOpt.get();
    assertEquals(String.valueOf(Types.NVARCHAR), stringRow.get("DATA_TYPE").getStringValue());
    assertTrue(stringRow.get("PRECISION").isNull()); // Precision is null for STRING
    assertEquals("'", stringRow.get("LITERAL_PREFIX").getStringValue());
    assertEquals("'", stringRow.get("LITERAL_SUFFIX").getStringValue());
    assertEquals("LENGTH", stringRow.get("CREATE_PARAMS").getStringValue());
    assertEquals(
        String.valueOf(DatabaseMetaData.typeNullable), stringRow.get("NULLABLE").getStringValue());
    assertEquals("1", stringRow.get("CASE_SENSITIVE").getStringValue()); // true
    assertTrue(stringRow.get("NUM_PREC_RADIX").isNull());
  }

  @Test
  public void testGetTypeInfo() throws SQLException {
    try (ResultSet rs = dbMetadata.getTypeInfo()) {
      assertNotNull(rs, "ResultSet from getTypeInfo() should not be null");

      ResultSetMetaData rsmd = rs.getMetaData();
      assertNotNull(rsmd, "ResultSetMetaData should not be null");
      assertEquals(18, rsmd.getColumnCount(), "Should have 18 columns");
      assertEquals("TYPE_NAME", rsmd.getColumnName(1));
      assertEquals("DATA_TYPE", rsmd.getColumnName(2));
      assertEquals("PRECISION", rsmd.getColumnName(3));

      List<Integer> dataTypes = new ArrayList<>();
      int rowCount = 0;
      while (rs.next()) {
        rowCount++;
        dataTypes.add(rs.getInt("DATA_TYPE"));
        if ("INT64".equals(rs.getString("TYPE_NAME"))) {
          assertEquals(Types.BIGINT, rs.getInt("DATA_TYPE"));
          assertEquals(19, rs.getInt("PRECISION"));
        }
      }
      assertEquals(17, rowCount, "Should have 17 rows for 17 types");

      // Verify sorting by DATA_TYPE
      List<Integer> sortedDataTypes = new ArrayList<>(dataTypes);
      Collections.sort(sortedDataTypes);
      assertEquals(sortedDataTypes, dataTypes, "Results should be sorted by DATA_TYPE");
    }
  }

  @Test
  public void testDefineGetFunctionColumnsSchema() {
    Schema schema = dbMetadata.defineGetFunctionColumnsSchema();
    assertNotNull(schema);
    FieldList fields = schema.getFields();
    assertEquals(17, fields.size());

    assertEquals("FUNCTION_CAT", fields.get(0).getName());
    assertEquals(StandardSQLTypeName.STRING, fields.get(0).getType().getStandardType());
    assertEquals(Field.Mode.NULLABLE, fields.get(0).getMode());

    assertEquals("COLUMN_NAME", fields.get(3).getName());
    assertEquals(StandardSQLTypeName.STRING, fields.get(3).getType().getStandardType());
    assertEquals(Field.Mode.REQUIRED, fields.get(3).getMode());

    assertEquals("COLUMN_TYPE", fields.get(4).getName());
    assertEquals(StandardSQLTypeName.INT64, fields.get(4).getType().getStandardType());
    assertEquals(Field.Mode.REQUIRED, fields.get(4).getMode());

    assertEquals("ORDINAL_POSITION", fields.get(14).getName());
    assertEquals(StandardSQLTypeName.INT64, fields.get(14).getType().getStandardType());
    assertEquals(Field.Mode.REQUIRED, fields.get(14).getMode());

    assertEquals("SPECIFIC_NAME", fields.get(16).getName());
    assertEquals(StandardSQLTypeName.STRING, fields.get(16).getType().getStandardType());
    assertEquals(Field.Mode.REQUIRED, fields.get(16).getMode());
  }

  @Test
  public void testCreateFunctionColumnRow() {
    StandardSQLDataType stringType = mockStandardSQLDataType(StandardSQLTypeName.STRING);
    List<FieldValue> row =
        dbMetadata.createFunctionColumnRow(
            "cat",
            "sch",
            "func",
            "func_spec",
            "param_in",
            DatabaseMetaData.functionColumnIn,
            stringType,
            1);

    assertEquals(17, row.size());
    assertEquals("cat", row.get(0).getStringValue());
    assertEquals("sch", row.get(1).getStringValue());
    assertEquals("func", row.get(2).getStringValue());
    assertEquals("param_in", row.get(3).getStringValue());
    assertEquals(String.valueOf(DatabaseMetaData.functionColumnIn), row.get(4).getStringValue());
    assertEquals(String.valueOf(Types.NVARCHAR), row.get(5).getStringValue()); // DATA_TYPE
    assertEquals("STRING", row.get(6).getStringValue()); // TYPE_NAME
    assertTrue(row.get(7).isNull()); // PRECISION
    assertTrue(row.get(8).isNull()); // LENGTH
    assertTrue(row.get(9).isNull()); // SCALE
    assertTrue(row.get(10).isNull()); // RADIX
    assertEquals(
        String.valueOf(DatabaseMetaData.functionNullableUnknown),
        row.get(11).getStringValue()); // NULLABLE
    assertTrue(row.get(12).isNull()); // REMARKS
    assertTrue(row.get(13).isNull()); // CHAR_OCTET_LENGTH (should be columnSize)
    assertEquals("1", row.get(14).getStringValue()); // ORDINAL_POSITION
    assertEquals("", row.get(15).getStringValue()); // IS_NULLABLE
    assertEquals("func_spec", row.get(16).getStringValue()); // SPECIFIC_NAME
  }

  @Test
  public void testProcessFunctionParametersAndReturnValue_ScalarFunctionWithArgs() {
    Schema resultSchema = dbMetadata.defineGetFunctionColumnsSchema();
    FieldList resultFields = resultSchema.getFields();
    List<FieldValueList> collectedResults = Collections.synchronizedList(new ArrayList<>());

    RoutineArgument arg1 = mockRoutineArgument("in_str", StandardSQLTypeName.STRING, "IN");
    RoutineArgument arg2 = mockRoutineArgument("in_int", StandardSQLTypeName.INT64, "IN");
    Routine scalarFunc =
        mockBigQueryRoutineWithArgs(
            "cat", "ds", "my_scalar", "SCALAR_FUNCTION", "desc", Arrays.asList(arg1, arg2));
    when(scalarFunc.getReturnTableType()).thenReturn(null); // No return table for scalar

    dbMetadata.processFunctionParametersAndReturnValue(
        scalarFunc, null, collectedResults, resultFields);

    assertEquals(2, collectedResults.size());
    // First argument
    assertEquals("in_str", collectedResults.get(0).get("COLUMN_NAME").getStringValue());
    assertEquals(
        String.valueOf(DatabaseMetaData.functionColumnIn),
        collectedResults.get(0).get("COLUMN_TYPE").getStringValue());
    assertEquals("1", collectedResults.get(0).get("ORDINAL_POSITION").getStringValue());
    // Second argument
    assertEquals("in_int", collectedResults.get(1).get("COLUMN_NAME").getStringValue());
    assertEquals(
        String.valueOf(DatabaseMetaData.functionColumnIn),
        collectedResults.get(1).get("COLUMN_TYPE").getStringValue());
    assertEquals("2", collectedResults.get(1).get("ORDINAL_POSITION").getStringValue());
  }

  @Test
  public void testProcessFunctionParametersAndReturnValue_TableFunctionWithReturnTable() {
    Schema resultSchema = dbMetadata.defineGetFunctionColumnsSchema();
    FieldList resultFields = resultSchema.getFields();
    List<FieldValueList> collectedResults = Collections.synchronizedList(new ArrayList<>());

    StandardSQLField returnCol1 = mockStandardSQLField("out_id", StandardSQLTypeName.INT64);
    StandardSQLField returnCol2 = mockStandardSQLField("out_val", StandardSQLTypeName.STRING);
    StandardSQLTableType returnTable =
        mockStandardSQLTableType(Arrays.asList(returnCol1, returnCol2));

    Routine tableFunc =
        mockBigQueryRoutineWithArgs(
            "cat", "ds", "my_table_func", "TABLE_FUNCTION", "desc", Collections.emptyList());
    when(tableFunc.getReturnTableType()).thenReturn(returnTable);

    dbMetadata.processFunctionParametersAndReturnValue(
        tableFunc, null, collectedResults, resultFields);

    assertEquals(2, collectedResults.size());
    // First return column
    assertEquals("out_id", collectedResults.get(0).get("COLUMN_NAME").getStringValue());
    assertEquals(
        String.valueOf(DatabaseMetaData.functionColumnResult),
        collectedResults.get(0).get("COLUMN_TYPE").getStringValue());
    assertEquals("1", collectedResults.get(0).get("ORDINAL_POSITION").getStringValue());
    // Second return column
    assertEquals("out_val", collectedResults.get(1).get("COLUMN_NAME").getStringValue());
    assertEquals(
        String.valueOf(DatabaseMetaData.functionColumnResult),
        collectedResults.get(1).get("COLUMN_TYPE").getStringValue());
    assertEquals("2", collectedResults.get(1).get("ORDINAL_POSITION").getStringValue());
  }

  @Test
  public void testProcessFunctionParametersAndReturnValue_ColumnNameFilter() throws SQLException {
    Schema resultSchema = dbMetadata.defineGetFunctionColumnsSchema();
    FieldList resultFields = resultSchema.getFields();
    List<FieldValueList> collectedResults = Collections.synchronizedList(new ArrayList<>());
    SqlLikePattern columnNamePattern =
        SqlLikePattern.compileAsciiCaseInsensitive("id\\_%"); // Match columns starting with "id_"

    RoutineArgument arg1 = mockRoutineArgument("id_arg", StandardSQLTypeName.INT64, "IN");
    RoutineArgument arg2 = mockRoutineArgument("name_arg", StandardSQLTypeName.STRING, "IN");
    StandardSQLField returnCol1 = mockStandardSQLField("id_return", StandardSQLTypeName.BOOL);
    StandardSQLField returnCol2 = mockStandardSQLField("value_return", StandardSQLTypeName.FLOAT64);
    StandardSQLTableType returnTable =
        mockStandardSQLTableType(Arrays.asList(returnCol1, returnCol2));

    Routine tableFunc =
        mockBigQueryRoutineWithArgs(
            "cat", "ds", "filter_func", "TABLE_FUNCTION", "desc", Arrays.asList(arg1, arg2));
    when(tableFunc.getReturnTableType()).thenReturn(returnTable);

    dbMetadata.processFunctionParametersAndReturnValue(
        tableFunc, columnNamePattern, collectedResults, resultFields);

    assertEquals(2, collectedResults.size()); // Should match id_arg and id_return
    assertEquals("id_return", collectedResults.get(0).get("COLUMN_NAME").getStringValue());
    assertEquals("id_arg", collectedResults.get(1).get("COLUMN_NAME").getStringValue());
  }

  @Test
  public void testDefineGetClientInfoPropertiesSchema() {
    Schema schema = dbMetadata.defineGetClientInfoPropertiesSchema();
    assertNotNull(schema, "Schema should not be null");
    FieldList fields = schema.getFields();
    assertEquals(4, fields.size(), "Schema should have 4 fields");

    Field nameField = fields.get("NAME");
    assertNotNull(nameField);
    assertEquals("NAME", nameField.getName());
    assertEquals(StandardSQLTypeName.STRING, nameField.getType().getStandardType());
    assertEquals(Field.Mode.REQUIRED, nameField.getMode());

    Field maxLenField = fields.get("MAX_LEN");
    assertNotNull(maxLenField);
    assertEquals("MAX_LEN", maxLenField.getName());
    assertEquals(StandardSQLTypeName.INT64, maxLenField.getType().getStandardType());
    assertEquals(Field.Mode.NULLABLE, maxLenField.getMode());

    Field defaultValueField = fields.get("DEFAULT_VALUE");
    assertNotNull(defaultValueField);
    assertEquals("DEFAULT_VALUE", defaultValueField.getName());
    assertEquals(StandardSQLTypeName.STRING, defaultValueField.getType().getStandardType());
    assertEquals(Field.Mode.NULLABLE, defaultValueField.getMode());

    Field descriptionField = fields.get("DESCRIPTION");
    assertNotNull(descriptionField);
    assertEquals("DESCRIPTION", descriptionField.getName());
    assertEquals(StandardSQLTypeName.STRING, descriptionField.getType().getStandardType());
    assertEquals(Field.Mode.NULLABLE, descriptionField.getMode());
  }

  @Test
  public void testGetClientInfoProperties() throws SQLException {
    try (ResultSet rs = dbMetadata.getClientInfoProperties()) {
      assertNotNull(rs, "ResultSet from getClientInfoProperties() should not be null");

      ResultSetMetaData rsmd = rs.getMetaData();
      assertNotNull(rsmd, "ResultSetMetaData should not be null");
      assertEquals(4, rsmd.getColumnCount(), "Should have 4 columns");
      assertEquals("NAME", rsmd.getColumnName(1));
      assertEquals(Types.NVARCHAR, rsmd.getColumnType(1));
      assertEquals("MAX_LEN", rsmd.getColumnName(2));
      assertEquals(Types.BIGINT, rsmd.getColumnType(2));
      assertEquals("DEFAULT_VALUE", rsmd.getColumnName(3));
      assertEquals(Types.NVARCHAR, rsmd.getColumnType(3));
      assertEquals("DESCRIPTION", rsmd.getColumnName(4));
      assertEquals(Types.NVARCHAR, rsmd.getColumnType(4));

      List<Map<String, Object>> actualRows = new ArrayList<>();
      while (rs.next()) {
        Map<String, Object> row = new HashMap<>();
        row.put("NAME", rs.getString("NAME"));
        row.put("MAX_LEN", rs.getLong("MAX_LEN"));
        row.put("DEFAULT_VALUE", rs.getObject("DEFAULT_VALUE"));
        row.put("DESCRIPTION", rs.getString("DESCRIPTION"));
        actualRows.add(row);
      }

      assertEquals(3, actualRows.size(), "Should return 3 client info properties");

      Map<String, Object> appNameRow = actualRows.get(0);
      assertEquals("ApplicationName", appNameRow.get("NAME"));
      assertEquals(25L, appNameRow.get("MAX_LEN"));
      assertNull(appNameRow.get("DEFAULT_VALUE"));
      assertEquals(
          "The name of the application currently utilizing the connection.",
          appNameRow.get("DESCRIPTION"));

      Map<String, Object> clientHostnameRow = actualRows.get(1);
      assertEquals("ClientHostname", clientHostnameRow.get("NAME"));

      Map<String, Object> clientUserRow = actualRows.get(2);
      assertEquals("ClientUser", clientUserRow.get("NAME"));
    }
  }

  @Test
  public void testDefineGetCatalogsSchema() {
    Schema schema = dbMetadata.defineGetCatalogsSchema();
    assertNotNull(schema, "Schema should not be null");
    FieldList fields = schema.getFields();
    assertEquals(1, fields.size(), "Should have one column");

    Field tableCatField = fields.get("TABLE_CAT");
    assertNotNull(tableCatField, "TABLE_CAT field should exist");
    assertEquals("TABLE_CAT", tableCatField.getName(), "Field name should be TABLE_CAT");
    assertEquals(
        StandardSQLTypeName.STRING,
        tableCatField.getType().getStandardType(),
        "Field type should be STRING");
    assertEquals(Field.Mode.REQUIRED, tableCatField.getMode(), "Field mode should be REQUIRED");
  }

  @Test
  public void testPrepareGetCatalogsRows() {
    Schema catalogsSchema = dbMetadata.defineGetCatalogsSchema();
    FieldList schemaFields = catalogsSchema.getFields();

    // Test with a valid catalog name
    List<String> testCatalogName = new ArrayList<>();
    testCatalogName.add("test_catalog");

    List<FieldValueList> rowsWithCatalog =
        dbMetadata.prepareGetCatalogsRows(schemaFields, testCatalogName);

    assertNotNull(rowsWithCatalog, "Rows list should not be null when catalog name is provided");
    assertEquals(1, rowsWithCatalog.size(), "Should have one row when a catalog name is provided");
    FieldValueList row = rowsWithCatalog.get(0);
    assertEquals(1, row.size(), "Row should have 1 field value");
    assertFalse(row.get(0).isNull(), "FieldValue in row should not be SQL NULL");
    assertEquals(
        testCatalogName.get(0),
        row.get(0).getStringValue(),
        "TABLE_CAT should match the provided catalog name");

    // Test with empty catalog name list
    List<String> testEmptyCatalogList = new ArrayList<>();
    List<FieldValueList> rowsWithNullCatalog =
        dbMetadata.prepareGetCatalogsRows(schemaFields, testEmptyCatalogList);
    assertNotNull(rowsWithNullCatalog, "Rows list should not be null when catalog name is null");
    assertTrue(rowsWithNullCatalog.isEmpty(), "Should have zero rows when catalog name is null");
  }

  @Test
  public void testGetSchemas_NoArgs_DelegatesCorrectly() throws Exception {
    BigQueryDatabaseMetaData spiedDbMetadata = spy(dbMetadata);
    ResultSet mockResultSet = mock(ResultSet.class);
    doReturn(mockResultSet).when(spiedDbMetadata).getSchemas(null, null);

    try (ResultSet rs = spiedDbMetadata.getSchemas()) {

      assertSame(
          mockResultSet,
          rs,
          "The returned ResultSet should be the one from the two-argument method");
      verify(spiedDbMetadata, times(1)).getSchemas(null, null);
    }
  }

  // Non-Resultset DatabaseMetadata tests

  @Test
  public void testIdentifierQuoteString() {
    String actual = dbMetadata.getIdentifierQuoteString();
    assertEquals(BigQueryDatabaseMetaData.GOOGLE_SQL_QUOTED_IDENTIFIER, actual);
  }

  @Test
  public void testSQLKeyWords() {
    String actual = dbMetadata.getSQLKeywords();
    assertEquals(BigQueryDatabaseMetaData.GOOGLE_SQL_RESERVED_KEYWORDS, actual);
  }

  @Test
  public void testNumericFunctions() {
    String actual = dbMetadata.getNumericFunctions();
    assertEquals(BigQueryDatabaseMetaData.GOOGLE_SQL_NUMERIC_FNS, actual);
  }

  @Test
  public void testStringFunctions() {
    String actual = dbMetadata.getStringFunctions();
    assertEquals(BigQueryDatabaseMetaData.GOOGLE_SQL_STRING_FNS, actual);
  }

  @Test
  public void testTimeAndDateFunctions() {
    String actual = dbMetadata.getTimeDateFunctions();
    assertEquals(BigQueryDatabaseMetaData.GOOGLE_SQL_TIME_DATE_FNS, actual);
  }

  @Test
  public void testSystemFunctions() {
    String actual = dbMetadata.getSystemFunctions();
    assertNull(actual);
  }

  @Test
  public void testSearchStringEscape() {
    String actual = dbMetadata.getSearchStringEscape();
    assertEquals(BigQueryDatabaseMetaData.GOOGLE_SQL_ESCAPE, actual);
  }

  @Test
  public void testExtraNameChars() {
    String actual = dbMetadata.getExtraNameCharacters();
    assertNull(actual);
  }

  @Test
  public void testCatalogSeparator() {
    String actual = dbMetadata.getCatalogSeparator();
    assertEquals(BigQueryDatabaseMetaData.GOOGLE_SQL_CATALOG_SEPARATOR, actual);
  }

  @Test
  public void testMaxCharLiteralLength() {
    int actual = dbMetadata.getMaxCharLiteralLength();
    assertEquals(0, actual);
  }

  @Test
  public void testMaxBinaryLiteralLength() {
    int actual = dbMetadata.getMaxBinaryLiteralLength();
    assertEquals(0, actual);
  }

  @Test
  public void testMaxColumnNameLength() {
    int actual = dbMetadata.getMaxColumnNameLength();
    assertEquals(BigQueryDatabaseMetaData.GOOGLE_SQL_MAX_COL_NAME_LEN, actual);
  }

  @Test
  public void testMaxColumnsInTable() {
    int actual = dbMetadata.getMaxColumnsInTable();
    assertEquals(BigQueryDatabaseMetaData.GOOGLE_SQL_MAX_COLS_PER_TABLE, actual);
  }

  @Test
  public void testMaxColumnsInSelect() {
    int actual = dbMetadata.getMaxColumnsInSelect();
    assertEquals(0, actual);
  }

  @Test
  public void testMaxColumnsInGroupBy() {
    int actual = dbMetadata.getMaxColumnsInGroupBy();
    assertEquals(0, actual);
  }

  @Test
  public void testMaxColumnsInOrderBy() {
    int actual = dbMetadata.getMaxColumnsInOrderBy();
    assertEquals(0, actual);
  }

  @Test
  public void testMaxColumnsInIndex() {
    int actual = dbMetadata.getMaxColumnsInIndex();
    assertEquals(0, actual);
  }

  @Test
  public void testSupportsResultSetHoldabilitySupported() {
    assertTrue(dbMetadata.supportsResultSetHoldability(ResultSet.CLOSE_CURSORS_AT_COMMIT));
  }

  @Test
  public void testSupportsResultSetHoldabilityNotSupported() {
    assertFalse(dbMetadata.supportsResultSetHoldability(ResultSet.HOLD_CURSORS_OVER_COMMIT));
  }

  @Test
  public void testSupportsResultSetHoldabilityInvalid() {
    assertFalse(dbMetadata.supportsResultSetHoldability(-1));
  }

  @Test
  public void testResultSetHoldability() {
    int actual = dbMetadata.getResultSetHoldability();
    assertEquals(ResultSet.CLOSE_CURSORS_AT_COMMIT, actual);
  }

  @Test
  public void testDatabaseMajorVersion() {
    int actual = dbMetadata.getDatabaseMajorVersion();
    assertEquals(2, actual);
  }

  @Test
  public void testDatabaseMinorVersion() {
    int actual = dbMetadata.getDatabaseMinorVersion();
    assertEquals(0, actual);
  }

  @Test
  public void testAllProceduresAreCallable() throws SQLException {
    assertFalse(dbMetadata.allProceduresAreCallable());
  }

  @Test
  public void testAllTablesAreSelectable() throws SQLException {
    assertTrue(dbMetadata.allTablesAreSelectable());
  }

  @Test
  public void testGetDriverVersionInfoFromProperties() {
    Properties props = new Properties();
    String expectedVersionString = "0.0.0";
    int expectedMajor = 0;
    int expectedMinor = 0;

    try (InputStream input =
        getClass().getResourceAsStream("/com/google/cloud/bigquery/jdbc/dependencies.properties")) {
      if (input != null) {
        props.load(input);
        expectedVersionString = props.getProperty("version.jdbc");
        if (expectedVersionString != null) {
          String[] parts = expectedVersionString.split("\\.");
          expectedMajor = Integer.parseInt(parts[0]);
          expectedMinor = Integer.parseInt(parts[1].replaceAll("[^0-9].*", ""));
        }
      }
    } catch (IOException | NumberFormatException e) {
      fail(
          "Error reading or parsing dependencies.properties for testing driver version: "
              + e.getMessage());
    }
    assertEquals(expectedVersionString, dbMetadata.getDriverVersion());
    assertEquals(expectedMajor, dbMetadata.getDriverMajorVersion());
    assertEquals(expectedMinor, dbMetadata.getDriverMinorVersion());
  }

  @Test
  public void testSupportsUnion() throws SQLException {
    assertTrue(dbMetadata.supportsUnion());
  }

  @Test
  public void testSupportsUnionAll() throws SQLException {
    assertTrue(dbMetadata.supportsUnionAll());
  }

  @Test
  public void testGetMaxConnections() throws SQLException {
    assertEquals(0, dbMetadata.getMaxConnections());
  }

  @Test
  public void testGetMaxCursorNameLength() throws SQLException {
    assertEquals(0, dbMetadata.getMaxCursorNameLength());
  }

  @Test
  public void testGetMaxIndexLength() throws SQLException {
    assertEquals(0, dbMetadata.getMaxIndexLength());
  }

  @Test
  public void testGetMaxSchemaNameLength() throws SQLException {
    assertEquals(1024, dbMetadata.getMaxSchemaNameLength());
  }

  @Test
  public void testGetMaxProcedureNameLength() throws SQLException {
    assertEquals(256, dbMetadata.getMaxProcedureNameLength());
  }

  @Test
  public void testGetMaxCatalogNameLength() throws SQLException {
    assertEquals(30, dbMetadata.getMaxCatalogNameLength());
  }

  @Test
  public void testGetMaxRowSize() throws SQLException {
    assertEquals(0, dbMetadata.getMaxRowSize());
  }

  @Test
  public void testDoesMaxRowSizeIncludeBlobs() {
    assertFalse(dbMetadata.doesMaxRowSizeIncludeBlobs());
  }

  @Test
  public void testGetMaxStatementLength() throws SQLException {
    assertEquals(0, dbMetadata.getMaxStatementLength());
  }

  @Test
  public void testGetMaxStatements() throws SQLException {
    assertEquals(0, dbMetadata.getMaxStatements());
  }

  @Test
  public void testGetMaxTableNameLength() throws SQLException {
    assertEquals(1024, dbMetadata.getMaxTableNameLength());
  }

  @Test
  public void testGetMaxTablesInSelect() throws SQLException {
    assertEquals(1000, dbMetadata.getMaxTablesInSelect());
  }

  @Test
  public void testGetDefaultTransactionIsolation() throws SQLException {
    assertEquals(8, dbMetadata.getDefaultTransactionIsolation());
  }

  @Test
  public void testSupportsResultSetType() throws SQLException {
    assertTrue(dbMetadata.supportsResultSetType(ResultSet.TYPE_FORWARD_ONLY));
    assertFalse(dbMetadata.supportsResultSetType(ResultSet.TYPE_SCROLL_INSENSITIVE));
    assertFalse(dbMetadata.supportsResultSetType(ResultSet.TYPE_SCROLL_SENSITIVE));
  }

  @Test
  public void testSupportsResultSetConcurrency() throws SQLException {
    assertTrue(
        dbMetadata.supportsResultSetConcurrency(
            ResultSet.TYPE_FORWARD_ONLY, ResultSet.CONCUR_READ_ONLY));
    assertFalse(
        dbMetadata.supportsResultSetConcurrency(
            ResultSet.TYPE_FORWARD_ONLY, ResultSet.CONCUR_UPDATABLE));
    assertFalse(
        dbMetadata.supportsResultSetConcurrency(
            ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_READ_ONLY));
    assertFalse(
        dbMetadata.supportsResultSetConcurrency(
            ResultSet.TYPE_SCROLL_SENSITIVE, ResultSet.CONCUR_UPDATABLE));
  }

  @Test
  public void testGetSQLStateType() throws SQLException {
    assertEquals(DatabaseMetaData.sqlStateSQL, dbMetadata.getSQLStateType());
  }

  @ParameterizedTest
  @MethodSource("metadataOperationProvider")
  public void testMetadataOperation_generatesSpan(
      MetadataOperation operation, String expectedSpanName) throws Exception {
    operation.run();

    SpanData span =
        OpenTelemetryTestUtility.findSpanByName(otelTesting.getSpans(), expectedSpanName);
    OpenTelemetryTestUtility.assertSpanStatus(span, StatusCode.UNSET);

    OpenTelemetryTestUtility.assertSpanHasAttribute(
        span,
        AttributeKey.stringKey(BigQueryJdbcOpenTelemetry.DB_SYSTEM_KEY),
        BigQueryJdbcOpenTelemetry.DB_SYSTEM_VALUE);
    OpenTelemetryTestUtility.assertSpanHasAttribute(
        span,
        AttributeKey.stringKey(BigQueryJdbcOpenTelemetry.DB_CONNECTION_ID_KEY),
        "test-connection-id");
  }

  @FunctionalInterface
  interface MetadataOperation {
    void run() throws SQLException;
  }

  Stream<Arguments> metadataOperationProvider() {
    return Stream.of(
        Arguments.of(
            (MetadataOperation) () -> dbMetadata.getCatalogs(),
            "BigQueryDatabaseMetaData.getCatalogs"),
        Arguments.of(
            (MetadataOperation) () -> dbMetadata.getSchemas("catalog", "schema"),
            "BigQueryDatabaseMetaData.getSchemas"),
        Arguments.of(
            (MetadataOperation)
                () -> dbMetadata.getTables("catalog", "schema", "table", new String[] {"TABLE"}),
            "BigQueryDatabaseMetaData.getTables"),
        Arguments.of(
            (MetadataOperation) () -> dbMetadata.getColumns("catalog", "schema", "table", "column"),
            "BigQueryDatabaseMetaData.getColumns"));
  }

  @Test
  public void testWrapperMethods() throws SQLException {
    assertTrue(dbMetadata.isWrapperFor(DatabaseMetaData.class));
    assertTrue(dbMetadata.isWrapperFor(BigQueryDatabaseMetaData.class));
    assertFalse(dbMetadata.isWrapperFor(java.sql.Connection.class));
    assertFalse(dbMetadata.isWrapperFor(null));

    assertSame(dbMetadata, dbMetadata.unwrap(DatabaseMetaData.class));
    assertSame(dbMetadata, dbMetadata.unwrap(BigQueryDatabaseMetaData.class));

    BigQueryJdbcException e =
        assertThrows(
            BigQueryJdbcException.class, () -> dbMetadata.unwrap(java.sql.Connection.class));
    assertThat((Throwable) e).hasMessageThat().contains("Cannot unwrap to java.sql.Connection");
  }

  @ParameterizedTest
  @EnumSource(StandardSQLTypeName.class)
  public void testMetadataAndResultSetMetadataTypeMappingConsistency(StandardSQLTypeName type) {
    Field field;
    if (type == StandardSQLTypeName.STRUCT) {
      field =
          Field.of("col", StandardSQLTypeName.STRUCT, Field.of("sub", StandardSQLTypeName.STRING));
    } else if (type == StandardSQLTypeName.ARRAY) {
      field =
          Field.newBuilder("col", StandardSQLTypeName.STRING).setMode(Field.Mode.REPEATED).build();
    } else {
      field = Field.of("col", type);
    }

    ColumnTypeInfo metadataTypeInfo = dbMetadata.mapBigQueryTypeToJdbc(field);
    ColumnTypeInfo graphTypeInfo = dbMetadata.getColumnTypeInfoForTypeKind(type.name());
    Integer resultSetType = BigQueryTypeRegistry.toJdbcType(type);

    assertNotNull(resultSetType, "ResultSet mapping should exist for " + type);
    assertEquals(
        metadataTypeInfo.jdbcType, (int) resultSetType, "Type mapping mismatch for " + type);
    assertEquals(metadataTypeInfo.jdbcType, graphTypeInfo.jdbcType);
    assertEquals(metadataTypeInfo.typeName, graphTypeInfo.typeName);
  }

  @Test
  public void testGetCatalogs_WithProjectDiscovery() throws SQLException {
    when(bigQueryConnection.getCatalog()).thenReturn("primary-project");
    when(bigQueryConnection.isEnableProjectDiscovery()).thenReturn(true);
    when(bigQueryConnection.getDiscoveredProjects())
        .thenReturn(Arrays.asList("discovered-1", "discovered-2"));
    when(bigQueryConnection.getAdditionalProjects()).thenReturn("additional-1,additional-2");

    try (ResultSet rs = dbMetadata.getCatalogs()) {
      assertNotNull(rs);

      List<String> catalogs = new ArrayList<>();
      while (rs.next()) {
        catalogs.add(rs.getString("TABLE_CAT"));
      }

      assertThat(catalogs)
          .containsExactly(
              "additional-1", "additional-2", "discovered-1", "discovered-2", "primary-project")
          .inOrder();
    }
  }

  @Test
  public void testGetCatalogs_WithoutProjectDiscovery() throws SQLException {
    when(bigQueryConnection.getCatalog()).thenReturn("primary-project");
    when(bigQueryConnection.isEnableProjectDiscovery()).thenReturn(false);
    when(bigQueryConnection.getDiscoveredProjects())
        .thenReturn(Arrays.asList("discovered-1", "discovered-2"));
    when(bigQueryConnection.getAdditionalProjects()).thenReturn("additional-1,additional-2");

    try (ResultSet rs = dbMetadata.getCatalogs()) {
      assertNotNull(rs);

      List<String> catalogs = new ArrayList<>();
      while (rs.next()) {
        catalogs.add(rs.getString("TABLE_CAT"));
      }

      assertThat(catalogs)
          .containsExactly("additional-1", "additional-2", "primary-project")
          .inOrder();
    }
  }

  @Test
  public void testGetSchemas_WithProjectDiscovery() throws SQLException {
    when(bigQueryConnection.getCatalog()).thenReturn("primary-project");
    when(bigQueryConnection.isEnableProjectDiscovery()).thenReturn(true);
    when(bigQueryConnection.getDiscoveredProjects()).thenReturn(Arrays.asList("discovered-1"));
    when(bigQueryConnection.getAdditionalProjects()).thenReturn("additional-1");

    Page<Dataset> pagePrimary = mock(Page.class, withSettings().withoutAnnotations());
    Dataset dsPrimary = mockBigQueryDataset("primary-project", "dataset_p");
    when(pagePrimary.iterateAll()).thenReturn(Collections.singletonList(dsPrimary));
    when(bigqueryClient.listDatasets(
            eq("primary-project"), any(BigQuery.DatasetListOption[].class)))
        .thenReturn(pagePrimary);

    Page<Dataset> pageAdditional = mock(Page.class, withSettings().withoutAnnotations());
    Dataset dsAdditional = mockBigQueryDataset("additional-1", "dataset_a");
    when(pageAdditional.iterateAll()).thenReturn(Collections.singletonList(dsAdditional));
    when(bigqueryClient.listDatasets(eq("additional-1"), any(BigQuery.DatasetListOption[].class)))
        .thenReturn(pageAdditional);

    Page<Dataset> pageDiscovered = mock(Page.class, withSettings().withoutAnnotations());
    Dataset dsDiscovered = mockBigQueryDataset("discovered-1", "dataset_d");
    when(pageDiscovered.iterateAll()).thenReturn(Collections.singletonList(dsDiscovered));
    when(bigqueryClient.listDatasets(eq("discovered-1"), any(BigQuery.DatasetListOption[].class)))
        .thenReturn(pageDiscovered);

    try (ResultSet rs = dbMetadata.getSchemas(null, null)) {
      assertNotNull(rs);

      List<String> schemas = new ArrayList<>();
      List<String> catalogs = new ArrayList<>();
      while (rs.next()) {
        schemas.add(rs.getString("TABLE_SCHEM"));
        catalogs.add(rs.getString("TABLE_CATALOG"));
      }

      // Results are sorted by catalog (TABLE_CATALOG) then schema (TABLE_SCHEM)
      // alphabetical catalog: "additional-1", "discovered-1", "primary-project"
      assertThat(catalogs)
          .containsExactly("additional-1", "discovered-1", "primary-project")
          .inOrder();
      assertThat(schemas).containsExactly("dataset_a", "dataset_d", "dataset_p").inOrder();
    }
  }

  @Test
  public void testGetSchemas_WithoutProjectDiscovery() throws SQLException {
    when(bigQueryConnection.getCatalog()).thenReturn("primary-project");
    when(bigQueryConnection.isEnableProjectDiscovery()).thenReturn(false);
    when(bigQueryConnection.getDiscoveredProjects()).thenReturn(Arrays.asList("discovered-1"));
    when(bigQueryConnection.getAdditionalProjects()).thenReturn("additional-1");

    Page<Dataset> pagePrimary = mock(Page.class, withSettings().withoutAnnotations());
    Dataset dsPrimary = mockBigQueryDataset("primary-project", "dataset_p");
    when(pagePrimary.iterateAll()).thenReturn(Collections.singletonList(dsPrimary));
    when(bigqueryClient.listDatasets(
            eq("primary-project"), any(BigQuery.DatasetListOption[].class)))
        .thenReturn(pagePrimary);

    Page<Dataset> pageAdditional = mock(Page.class, withSettings().withoutAnnotations());
    Dataset dsAdditional = mockBigQueryDataset("additional-1", "dataset_a");
    when(pageAdditional.iterateAll()).thenReturn(Collections.singletonList(dsAdditional));
    when(bigqueryClient.listDatasets(eq("additional-1"), any(BigQuery.DatasetListOption[].class)))
        .thenReturn(pageAdditional);

    try (ResultSet rs = dbMetadata.getSchemas(null, null)) {
      assertNotNull(rs);

      List<String> schemas = new ArrayList<>();
      List<String> catalogs = new ArrayList<>();
      while (rs.next()) {
        schemas.add(rs.getString("TABLE_SCHEM"));
        catalogs.add(rs.getString("TABLE_CATALOG"));
      }

      // Results are sorted by catalog (TABLE_CATALOG) then schema (TABLE_SCHEM)
      // alphabetical catalog: "additional-1", "primary-project" (discovered-1 is ignored)
      assertThat(catalogs).containsExactly("additional-1", "primary-project").inOrder();
      assertThat(schemas).containsExactly("dataset_a", "dataset_p").inOrder();

      verify(bigqueryClient, never())
          .listDatasets(eq("discovered-1"), any(BigQuery.DatasetListOption[].class));
    }
  }

  private void mockDatasetIteration(DatasetId datasetId) {
    Page<Dataset> pagePrimary = mock(Page.class, withSettings().withoutAnnotations());
    Dataset dsPrimary = mock(Dataset.class);
    when(dsPrimary.getDatasetId()).thenReturn(datasetId);
    when(pagePrimary.iterateAll()).thenReturn(Collections.singletonList(dsPrimary));
    when(bigqueryClient.listDatasets(
            eq(datasetId.getProject()), any(BigQuery.DatasetListOption[].class)))
        .thenReturn(pagePrimary);
  }

  private void mockDatasetCaseInsensitive(DatasetId datasetId, Boolean isCaseInsensitive) {
    Dataset dataset = mock(Dataset.class);
    when(dataset.getIsCaseInsensitive()).thenReturn(isCaseInsensitive);
    when(bigqueryClient.getDataset(eq(datasetId), eq(CASE_INSENSITIVE_FIELD), eq(METADATA_VIEW)))
        .thenReturn(dataset);
  }

  private List<String> tableNames(String catalog, String schemaPattern, String tableNamePattern)
      throws SQLException {
    try (ResultSet rs =
        dbMetadata.getTables(catalog, schemaPattern, tableNamePattern, new String[] {"TABLE"})) {
      return readColumnValues(rs, "TABLE_NAME");
    }
  }

  private void verifyFlagReads(DatasetId datasetId, int count) {
    verify(bigqueryClient, times(count))
        .getDataset(eq(datasetId), eq(CASE_INSENSITIVE_FIELD), eq(METADATA_VIEW));
  }

  private void mockRoutineIteration(DatasetId datasetId, Routine... routines) {
    Page<Routine> page = mock(Page.class, withSettings().withoutAnnotations());
    when(page.iterateAll()).thenReturn(Arrays.asList(routines));
    when(bigqueryClient.listRoutines(eq(datasetId), any(BigQuery.RoutineListOption[].class)))
        .thenReturn(page);
    for (Routine routine : routines) {
      when(bigqueryClient.getRoutine(
              eq(routine.getRoutineId()), any(BigQuery.RoutineOption[].class)))
          .thenReturn(routine);
    }
  }

  private Table mockBigQueryTableWithColumns(
      String project, String dataset, String tableName, Field... fields) {
    Table table =
        mockBigQueryTable(project, dataset, tableName, TableDefinition.Type.TABLE, "desc");
    when(table.getDefinition().getSchema()).thenReturn(Schema.of(fields));
    when(bigqueryClient.getTable(eq(table.getTableId()), any(BigQuery.TableOption[].class)))
        .thenReturn(table);
    return table;
  }

  private static List<String> readColumnValues(ResultSet rs, String columnName)
      throws SQLException {
    List<String> values = new ArrayList<>();
    while (rs.next()) {
      values.add(rs.getString(columnName));
    }
    return values;
  }

  private Table mockTableWithConstraints(TableId tableId, TableConstraints constraints) {
    Table mockTable = mock(Table.class);
    when(mockTable.getTableId()).thenReturn(tableId);
    TableDefinition mockDef = mock(TableDefinition.class);
    when(mockDef.getType()).thenReturn(TableDefinition.Type.TABLE);
    when(mockTable.getDefinition()).thenReturn(mockDef);
    if (constraints != null) {
      when(mockTable.getTableConstraints()).thenReturn(constraints);
    }
    when(bigqueryClient.getTable(eq(tableId))).thenReturn(mockTable);
    return mockTable;
  }

  private void mockTableIteration(DatasetId datasetId, Table... tables) {
    Page<Table> pageTables = mock(Page.class, withSettings().withoutAnnotations());
    when(pageTables.iterateAll()).thenReturn(Arrays.asList(tables));
    when(bigqueryClient.listTables(eq(datasetId), any(BigQuery.TableListOption[].class)))
        .thenReturn(pageTables);
  }

  @Test
  public void testGetPrimaryKeys_hasKey() throws SQLException {
    DatasetId datasetId = DatasetId.of("test-project", "dataset_p");
    TableId tableId = TableId.of("test-project", "dataset_p", "table_p");

    TableConstraints mockConstraints = mock(TableConstraints.class);
    PrimaryKey mockPk = mock(PrimaryKey.class);
    when(mockPk.getColumns()).thenReturn(Arrays.asList("id_col1", "id_col2"));
    when(mockConstraints.getPrimaryKey()).thenReturn(mockPk);

    mockTableWithConstraints(tableId, mockConstraints);

    try (ResultSet rs = dbMetadata.getPrimaryKeys("test-project", "dataset_p", "table_p")) {
      assertTrue(rs.next());
      assertEquals("test-project", rs.getString("TABLE_CAT"));
      assertEquals("dataset_p", rs.getString("TABLE_SCHEM"));
      assertEquals("table_p", rs.getString("TABLE_NAME"));
      assertEquals("id_col1", rs.getString("COLUMN_NAME"));
      assertEquals(1, rs.getInt("KEY_SEQ"));
      assertNull(rs.getString("PK_NAME"));
      assertTrue(rs.next());
      assertEquals("test-project", rs.getString("TABLE_CAT"));
      assertEquals("dataset_p", rs.getString("TABLE_SCHEM"));
      assertEquals("table_p", rs.getString("TABLE_NAME"));
      assertEquals("id_col2", rs.getString("COLUMN_NAME"));
      assertEquals(2, rs.getInt("KEY_SEQ"));
      assertNull(rs.getString("PK_NAME"));
      assertFalse(rs.next());
    }
  }

  @Test
  public void testGetPrimaryKeys_noKeys() throws SQLException {
    DatasetId datasetId = DatasetId.of("test-project", "dataset_p");
    TableId tableId = TableId.of("test-project", "dataset_p", "table_p");

    mockTableWithConstraints(tableId, null);

    try (ResultSet rs = dbMetadata.getPrimaryKeys("test-project", "dataset_p", "table_p")) {
      assertFalse(rs.next());
    }
  }

  @Test
  public void testGetImportedKeys_hasKeys() throws SQLException {
    DatasetId datasetId = DatasetId.of("test-project", "dataset_p");
    TableId tableId = TableId.of("test-project", "dataset_p", "table_p");

    TableConstraints mockConstraints = mock(TableConstraints.class);
    ForeignKey mockFk = mock(ForeignKey.class);
    when(mockFk.getName()).thenReturn("fk_name");
    when(mockFk.getReferencedTable())
        .thenReturn(TableId.of("test-project", "dataset_p", "ref_table"));

    ColumnReference mockRef1 = mock(ColumnReference.class);
    when(mockRef1.getReferencingColumn()).thenReturn("fk_col1");
    when(mockRef1.getReferencedColumn()).thenReturn("pk_col1");
    ColumnReference mockRef2 = mock(ColumnReference.class);
    when(mockRef2.getReferencingColumn()).thenReturn("fk_col2");
    when(mockRef2.getReferencedColumn()).thenReturn("pk_col2");
    when(mockFk.getColumnReferences()).thenReturn(Arrays.asList(mockRef1, mockRef2));

    when(mockConstraints.getForeignKeys()).thenReturn(Collections.singletonList(mockFk));
    mockTableWithConstraints(tableId, mockConstraints);

    try (ResultSet rs = dbMetadata.getImportedKeys("test-project", "dataset_p", "table_p")) {
      assertTrue(rs.next());
      assertEquals("test-project", rs.getString("PKTABLE_CAT"));
      assertEquals("dataset_p", rs.getString("PKTABLE_SCHEM"));
      assertEquals("ref_table", rs.getString("PKTABLE_NAME"));
      assertEquals("pk_col1", rs.getString("PKCOLUMN_NAME"));
      assertEquals("test-project", rs.getString("FKTABLE_CAT"));
      assertEquals("dataset_p", rs.getString("FKTABLE_SCHEM"));
      assertEquals("table_p", rs.getString("FKTABLE_NAME"));
      assertEquals("fk_col1", rs.getString("FKCOLUMN_NAME"));
      assertEquals(1, rs.getInt("KEY_SEQ"));
      assertEquals("fk_name", rs.getString("FK_NAME"));
      assertTrue(rs.next());
      assertEquals("test-project", rs.getString("PKTABLE_CAT"));
      assertEquals("dataset_p", rs.getString("PKTABLE_SCHEM"));
      assertEquals("ref_table", rs.getString("PKTABLE_NAME"));
      assertEquals("pk_col2", rs.getString("PKCOLUMN_NAME"));
      assertEquals("test-project", rs.getString("FKTABLE_CAT"));
      assertEquals("dataset_p", rs.getString("FKTABLE_SCHEM"));
      assertEquals("table_p", rs.getString("FKTABLE_NAME"));
      assertEquals("fk_col2", rs.getString("FKCOLUMN_NAME"));
      assertEquals(2, rs.getInt("KEY_SEQ"));
      assertEquals("fk_name", rs.getString("FK_NAME"));
      assertFalse(rs.next());
    }
  }

  @Test
  public void testGetImportedKeys_noKeys() throws SQLException {
    DatasetId datasetId = DatasetId.of("test-project", "dataset_p");
    TableId tableId = TableId.of("test-project", "dataset_p", "table_p");

    mockTableWithConstraints(tableId, null);

    try (ResultSet rs = dbMetadata.getImportedKeys("test-project", "dataset_p", "table_p")) {
      assertFalse(rs.next());
    }
  }

  @Test
  public void testGraphMetadataQueries_useInternalPreparedStatements() throws SQLException {
    // The PROPERTY_GRAPHS lookups behind getTables, getColumns and getPrimaryKeys are
    // driver-internal and must not be reported as user PREPARED_STATEMENT / PARAMETER_BINDING /
    // SELECT telemetry: they must go through prepareStatementInternal, never prepareStatement.
    when(bigQueryConnection.isEnableGraphMetadata()).thenReturn(true);
    BigQueryPreparedStatement mockStmt = mock(BigQueryPreparedStatement.class);
    ResultSet emptyRs = mock(ResultSet.class);
    when(emptyRs.next()).thenReturn(false);
    when(mockStmt.executeQuery()).thenReturn(emptyRs);
    when(bigQueryConnection.prepareStatementInternal(anyString(), eq(true))).thenReturn(mockStmt);

    List<FieldValueList> rows = new ArrayList<>();
    dbMetadata.appendGraphTableRows(
        "test-project",
        "dataset_p",
        "Graph.%",
        Collections.singleton("GRAPH TABLE"),
        rows,
        dbMetadata.defineGetTablesSchema().getFields());
    dbMetadata.appendGraphColumnRows(
        "test-project",
        "dataset_p",
        "Graph.Node",
        "%",
        rows,
        dbMetadata.defineGetColumnsSchema().getFields());
    try (ResultSet rs = dbMetadata.getPrimaryKeys("test-project", "dataset_p", "Graph.Node")) {
      assertFalse(rs.next());
    }

    verify(bigQueryConnection, times(3)).prepareStatementInternal(anyString(), eq(true));
    verify(bigQueryConnection, never()).prepareStatement(anyString());
    verify(bigQueryConnection, never()).prepareStatement(anyString(), anyBoolean());
  }

  private void assertExportedKeysPreparedQuery(String catalog, String schema, String table)
      throws SQLException {
    BigQueryPreparedStatement mockStmt = mock(BigQueryPreparedStatement.class);
    ResultSet mockRs = mock(ResultSet.class);
    when(bigQueryConnection.prepareStatementInternal(anyString(), eq(true))).thenReturn(mockStmt);
    when(mockStmt.executeQuery()).thenReturn(mockRs);

    ResultSet rs = dbMetadata.getExportedKeys(catalog, schema, table);
    assertSame(mockRs, rs);

    ArgumentCaptor<String> sqlCaptor = ArgumentCaptor.forClass(String.class);
    verify(bigQueryConnection).prepareStatementInternal(sqlCaptor.capture(), eq(true));
    verify(bigQueryConnection, never()).prepareStatement(anyString());
    verify(bigQueryConnection, never()).prepareStatement(anyString(), anyBoolean());
    String preparedSql = sqlCaptor.getValue();
    assertThat(preparedSql)
        .contains(String.format("`%s.%s.INFORMATION_SCHEMA.KEY_COLUMN_USAGE`", catalog, schema));
    assertThat(preparedSql)
        .contains(
            String.format("`%s.%s.INFORMATION_SCHEMA.CONSTRAINT_COLUMN_USAGE`", catalog, schema));
    assertThat(preparedSql)
        .contains(String.format("`%s.%s.INFORMATION_SCHEMA.TABLE_CONSTRAINTS`", catalog, schema));
    assertThat(preparedSql).contains("WHERE CASE WHEN pk.table_name = ? THEN 1 ELSE 0 END = 1");
    assertEquals(1L, preparedSql.chars().filter(ch -> ch == '?').count());
    assertThat(preparedSql).doesNotContain(table);

    InOrder inOrder = inOrder(mockStmt);
    inOrder.verify(mockStmt).closeOnCompletion();
    inOrder.verify(mockStmt).setString(1, table);
    inOrder.verify(mockStmt).executeQuery();
    verify(mockStmt, never()).close();
  }

  static Stream<Arguments> exportedKeysFlexibleTableAndCatalogProvider() {
    return Stream.of(
        Arguments.of("custom-universe:my-project", "_dataset_1", "my-table 01"),
        Arguments.of("domain.com:project-1", "dataset_p", "00_お客様"));
  }

  @Test
  public void testGetExportedKeys_infoSchema() throws SQLException {
    assertExportedKeysPreparedQuery("test-project", "dataset_p", "ref_table");
  }

  @ParameterizedTest
  @MethodSource("exportedKeysFlexibleTableAndCatalogProvider")
  public void testGetExportedKeys_flexibleTableNamesAndPrefixedCatalog(
      String catalog, String schema, String table) throws SQLException {
    assertExportedKeysPreparedQuery(catalog, schema, table);
  }

  @Test
  public void testGetPrimaryKeys_graphTableSkipsPreparedStatementDryRun() throws SQLException {
    when(bigQueryConnection.isEnableGraphMetadata()).thenReturn(true);
    BigQueryPreparedStatement mockStmt = mock(BigQueryPreparedStatement.class);
    ResultSet mockRs = mock(ResultSet.class);
    when(bigQueryConnection.prepareStatementInternal(anyString(), eq(true))).thenReturn(mockStmt);
    when(mockStmt.executeQuery()).thenReturn(mockRs);
    when(mockRs.next()).thenReturn(false);

    try (ResultSet rs =
        dbMetadata.getPrimaryKeys("test-project", "dataset_p", "RetailGraph.Product")) {
      assertFalse(rs.next());
    }
    verify(bigQueryConnection).prepareStatementInternal(anyString(), eq(true));
    verify(mockStmt).setString(1, "RetailGraph.Product");
  }

  @Test
  public void testGetExportedKeys_closesStatementWhenBindingFails() throws SQLException {
    BigQueryPreparedStatement mockStmt = mock(BigQueryPreparedStatement.class);
    SQLException bindFailure = new SQLException("parameter failure");
    when(bigQueryConnection.prepareStatementInternal(anyString(), eq(true))).thenReturn(mockStmt);
    doThrow(bindFailure).when(mockStmt).setString(1, "ref_table");

    BigQueryJdbcException ex =
        assertThrows(
            BigQueryJdbcException.class,
            () -> dbMetadata.getExportedKeys("test-project", "dataset_p", "ref_table"));
    assertSame(bindFailure, ex.getCause());
    verify(mockStmt, never()).executeQuery();
    verify(mockStmt).close();
  }

  @Test
  public void testGetExportedKeys_closesStatementWhenExecutionFails() throws SQLException {
    BigQueryPreparedStatement mockStmt = mock(BigQueryPreparedStatement.class);
    SQLException execFailure = new SQLException("query failure");
    when(bigQueryConnection.prepareStatementInternal(anyString(), eq(true))).thenReturn(mockStmt);
    when(mockStmt.executeQuery()).thenThrow(execFailure);

    BigQueryJdbcException ex =
        assertThrows(
            BigQueryJdbcException.class,
            () -> dbMetadata.getExportedKeys("test-project", "dataset_p", "ref_table"));
    assertSame(execFailure, ex.getCause());
    verify(mockStmt).close();
  }

  @Test
  public void testGetExportedKeys_closesStatementOnUncheckedException() throws SQLException {
    BigQueryPreparedStatement mockStmt = mock(BigQueryPreparedStatement.class);
    IllegalStateException unexpected = new IllegalStateException("unexpected state");
    when(bigQueryConnection.prepareStatementInternal(anyString(), eq(true))).thenReturn(mockStmt);
    when(mockStmt.executeQuery()).thenThrow(unexpected);

    IllegalStateException ex =
        assertThrows(
            IllegalStateException.class,
            () -> dbMetadata.getExportedKeys("test-project", "dataset_p", "ref_table"));
    assertSame(unexpected, ex);
    verify(mockStmt).close();
  }

  @Test
  public void testGetExportedKeys_invalidIdentifiersThrowException() throws SQLException {
    List<String> invalidCatalogs =
        Arrays.asList("bad`project", "bad'project", "bad project", "-leading-hyphen", "proj\nname");
    for (String invalidCatalog : invalidCatalogs) {
      assertThrows(
          BigQueryJdbcException.class,
          () -> dbMetadata.getExportedKeys(invalidCatalog, "dataset_p", "ref_table"));
    }

    List<String> invalidSchemas =
        Arrays.asList("bad`schema", "bad'schema", "bad schema", "region-us", "schema\nname");
    for (String invalidSchema : invalidSchemas) {
      assertThrows(
          BigQueryJdbcException.class,
          () -> dbMetadata.getExportedKeys("test-project", invalidSchema, "ref_table"));
    }

    verify(bigQueryConnection, never()).prepareStatementInternal(anyString(), anyBoolean());
    verify(bigQueryConnection, never()).prepareStatement(anyString(), anyBoolean());
  }

  @Test
  public void testGetExportedKeys_pcntSchema() throws SQLException {
    try (ResultSet rs = dbMetadata.getExportedKeys("test-project", "dataset.p", "ref_table")) {
      assertFalse(rs.next());
    }
  }

  @Test
  public void testGetExportedKeys_fallback_hasKeys() throws SQLException {
    DatasetId datasetId = DatasetId.of("test-project", "dataset_p");
    TableId tableId = TableId.of("test-project", "dataset_p", "table_p");
    TableId refTableId = TableId.of("test-project", "dataset_p", "ref_table");

    TableConstraints mockConstraints = mock(TableConstraints.class);
    ForeignKey mockFk = mock(ForeignKey.class);
    when(mockFk.getName()).thenReturn("fk_name");
    when(mockFk.getReferencedTable()).thenReturn(refTableId);
    ColumnReference mockRef1 = mock(ColumnReference.class);
    when(mockRef1.getReferencingColumn()).thenReturn("fk_col1");
    when(mockRef1.getReferencedColumn()).thenReturn("pk_col1");
    ColumnReference mockRef2 = mock(ColumnReference.class);
    when(mockRef2.getReferencingColumn()).thenReturn("fk_col2");
    when(mockRef2.getReferencedColumn()).thenReturn("pk_col2");
    when(mockFk.getColumnReferences()).thenReturn(Arrays.asList(mockRef1, mockRef2));
    when(mockConstraints.getForeignKeys()).thenReturn(Collections.singletonList(mockFk));

    Table mockTableP = mockTableWithConstraints(tableId, mockConstraints);
    mockDatasetIteration(datasetId);
    mockTableIteration(datasetId, mockTableP);

    try (ResultSet rs = dbMetadata.getExportedKeys("test-project", null, "ref_table")) {
      assertTrue(rs.next());
      assertEquals("test-project", rs.getString("PKTABLE_CAT"));
      assertEquals("dataset_p", rs.getString("PKTABLE_SCHEM"));
      assertEquals("ref_table", rs.getString("PKTABLE_NAME"));
      assertEquals("pk_col1", rs.getString("PKCOLUMN_NAME"));
      assertEquals("test-project", rs.getString("FKTABLE_CAT"));
      assertEquals("dataset_p", rs.getString("FKTABLE_SCHEM"));
      assertEquals("table_p", rs.getString("FKTABLE_NAME"));
      assertEquals("fk_col1", rs.getString("FKCOLUMN_NAME"));
      assertEquals(1, rs.getInt("KEY_SEQ"));
      assertEquals("fk_name", rs.getString("FK_NAME"));
      assertTrue(rs.next());
      assertEquals("test-project", rs.getString("PKTABLE_CAT"));
      assertEquals("dataset_p", rs.getString("PKTABLE_SCHEM"));
      assertEquals("ref_table", rs.getString("PKTABLE_NAME"));
      assertEquals("pk_col2", rs.getString("PKCOLUMN_NAME"));
      assertEquals("test-project", rs.getString("FKTABLE_CAT"));
      assertEquals("dataset_p", rs.getString("FKTABLE_SCHEM"));
      assertEquals("table_p", rs.getString("FKTABLE_NAME"));
      assertEquals("fk_col2", rs.getString("FKCOLUMN_NAME"));
      assertEquals(2, rs.getInt("KEY_SEQ"));
      assertEquals("fk_name", rs.getString("FK_NAME"));
      assertFalse(rs.next());
    }
  }

  @Test
  public void testGetExportedKeys_fallback_noKeys() throws SQLException {
    DatasetId datasetId = DatasetId.of("test-project", "dataset_p");
    TableId tableId = TableId.of("test-project", "dataset_p", "table_p");

    Table mockTableP = mockTableWithConstraints(tableId, null);
    mockDatasetIteration(datasetId);
    mockTableIteration(datasetId, mockTableP);

    try (ResultSet rs = dbMetadata.getExportedKeys("test-project", null, "ref_table")) {
      assertFalse(rs.next());
    }
  }

  @Test
  public void testGetCrossReference_hasKeys() throws SQLException {
    TableId fkTableId = TableId.of("test-project", "dataset_p", "fk_table");
    TableId pkTableId = TableId.of("test-project", "dataset_p", "pk_table");

    TableConstraints mockConstraints = mock(TableConstraints.class);
    ForeignKey mockFk = mock(ForeignKey.class);
    when(mockFk.getName()).thenReturn("fk_name");
    when(mockFk.getReferencedTable()).thenReturn(pkTableId);

    ColumnReference mockRef1 = mock(ColumnReference.class);
    when(mockRef1.getReferencingColumn()).thenReturn("fk_col1");
    when(mockRef1.getReferencedColumn()).thenReturn("pk_col1");
    ColumnReference mockRef2 = mock(ColumnReference.class);
    when(mockRef2.getReferencingColumn()).thenReturn("fk_col2");
    when(mockRef2.getReferencedColumn()).thenReturn("pk_col2");
    when(mockFk.getColumnReferences()).thenReturn(Arrays.asList(mockRef1, mockRef2));
    when(mockConstraints.getForeignKeys()).thenReturn(Collections.singletonList(mockFk));

    mockTableWithConstraints(fkTableId, mockConstraints);

    try (ResultSet rs =
        dbMetadata.getCrossReference(
            "test-project", "dataset_p", "pk_table", "test-project", "dataset_p", "fk_table")) {
      assertTrue(rs.next());
      assertEquals("test-project", rs.getString("PKTABLE_CAT"));
      assertEquals("dataset_p", rs.getString("PKTABLE_SCHEM"));
      assertEquals("pk_table", rs.getString("PKTABLE_NAME"));
      assertEquals("pk_col1", rs.getString("PKCOLUMN_NAME"));
      assertEquals("test-project", rs.getString("FKTABLE_CAT"));
      assertEquals("dataset_p", rs.getString("FKTABLE_SCHEM"));
      assertEquals("fk_table", rs.getString("FKTABLE_NAME"));
      assertEquals("fk_col1", rs.getString("FKCOLUMN_NAME"));
      assertEquals(1, rs.getInt("KEY_SEQ"));
      assertEquals("fk_name", rs.getString("FK_NAME"));
      assertTrue(rs.next());
      assertEquals("test-project", rs.getString("PKTABLE_CAT"));
      assertEquals("dataset_p", rs.getString("PKTABLE_SCHEM"));
      assertEquals("pk_table", rs.getString("PKTABLE_NAME"));
      assertEquals("pk_col2", rs.getString("PKCOLUMN_NAME"));
      assertEquals("test-project", rs.getString("FKTABLE_CAT"));
      assertEquals("dataset_p", rs.getString("FKTABLE_SCHEM"));
      assertEquals("fk_table", rs.getString("FKTABLE_NAME"));
      assertEquals("fk_col2", rs.getString("FKCOLUMN_NAME"));
      assertEquals(2, rs.getInt("KEY_SEQ"));
      assertEquals("fk_name", rs.getString("FK_NAME"));
      assertFalse(rs.next());
    }
  }

  @Test
  public void testGetCrossReference_noKeys() throws SQLException {
    TableId fkTableId = TableId.of("test-project", "dataset_p", "fk_table");

    mockTableWithConstraints(fkTableId, null);

    try (ResultSet rs =
        dbMetadata.getCrossReference(
            "test-project", "dataset_p", "pk_table", "test-project", "dataset_p", "fk_table")) {
      assertFalse(rs.next());
    }
  }

  @Test
  public void testDetermineEffectiveCatalogAndSchema_withDefaultDatasetProject()
      throws SQLException {
    when(bigQueryConnection.isFilterTablesOnDefaultDataset()).thenReturn(true);
    when(bigQueryConnection.getCatalog()).thenReturn("primary-project");
    when(bigQueryConnection.getDefaultDataset())
        .thenReturn(DatasetId.of("custom-project", "warehouse.namespace"));

    dbMetadata = new BigQueryDatabaseMetaData(bigQueryConnection);
    EffectiveScope result = dbMetadata.determineEffectiveCatalogAndSchema(null, null);

    assertEquals("custom-project", result.catalog);
    assertEquals("warehouse.namespace", result.schema);
    assertFalse(result.schemaIsPattern);
  }

  @Test
  public void testDetermineEffectiveCatalogAndSchema_withDefaultDatasetNoProject()
      throws BigQueryJdbcException {
    when(bigQueryConnection.isFilterTablesOnDefaultDataset()).thenReturn(true);
    when(bigQueryConnection.getCatalog()).thenReturn("primary-project");
    when(bigQueryConnection.getDefaultDataset()).thenReturn(DatasetId.of("my_dataset"));

    dbMetadata = new BigQueryDatabaseMetaData(bigQueryConnection);
    EffectiveScope result = dbMetadata.determineEffectiveCatalogAndSchema(null, null);

    assertEquals("primary-project", result.catalog);
    assertEquals("my_dataset", result.schema);
    assertFalse(result.schemaIsPattern);

    EffectiveScope explicitCatalog =
        dbMetadata.determineEffectiveCatalogAndSchema("user-project", "%");
    assertEquals("user-project", explicitCatalog.catalog);
    assertEquals("my_dataset", explicitCatalog.schema);
    assertFalse(explicitCatalog.schemaIsPattern);

    EffectiveScope explicitSchema = dbMetadata.determineEffectiveCatalogAndSchema(null, "user_%");
    assertNull(explicitSchema.catalog);
    assertEquals("user_%", explicitSchema.schema);
    assertTrue(explicitSchema.schemaIsPattern);
  }

  @Test
  public void testGetAccessibleCatalogNames_includesDefaultDatasetProject() throws SQLException {
    when(bigQueryConnection.getCatalog()).thenReturn("primary-project");
    when(bigQueryConnection.getDefaultDataset())
        .thenReturn(DatasetId.of("pcnt-warehouse", "pcnt_ns"));
    when(bigQueryConnection.getAdditionalProjects()).thenReturn("extra-proj1,extra-proj2");
    when(bigQueryConnection.isEnableProjectDiscovery()).thenReturn(false);

    dbMetadata = new BigQueryDatabaseMetaData(bigQueryConnection);
    List<String> catalogs = dbMetadata.getAccessibleCatalogNames();

    assertEquals(
        Arrays.asList("extra-proj1", "extra-proj2", "pcnt-warehouse", "primary-project"), catalogs);
  }

  @Test
  public void testPrepareGetTableTypesRows_withGraphTablesEnabled() {
    Schema schema = BigQueryDatabaseMetaData.defineGetTableTypesSchema();
    List<FieldValueList> rows = BigQueryDatabaseMetaData.prepareGetTableTypesRows(schema, true);

    List<String> actualTypes = new ArrayList<>();
    for (FieldValueList row : rows) {
      actualTypes.add(row.get(0).getStringValue());
    }
    assertThat(actualTypes)
        .containsExactly(
            "EXTERNAL", "GRAPH TABLE", "MATERIALIZED VIEW", "SNAPSHOT", "TABLE", "VIEW")
        .inOrder();
  }

  @Test
  public void testGetTableTypes_withGraphTablesEnabled() throws SQLException {
    when(bigQueryConnection.isEnableGraphMetadata()).thenReturn(true);
    try (ResultSet rs = dbMetadata.getTableTypes()) {
      List<String> actualTypes = new ArrayList<>();
      while (rs.next()) {
        actualTypes.add(rs.getString("TABLE_TYPE"));
      }
      assertThat(actualTypes)
          .containsExactly(
              "EXTERNAL", "GRAPH TABLE", "MATERIALIZED VIEW", "SNAPSHOT", "TABLE", "VIEW")
          .inOrder();
    }
  }

  @Test
  public void testShouldSkipGraphColumns() {
    when(bigQueryConnection.isEnableGraphMetadata()).thenReturn(false);
    assertTrue(dbMetadata.shouldSkipGraphColumns("%"));
    assertTrue(dbMetadata.shouldSkipGraphColumns("RetailGraph.Product"));

    when(bigQueryConnection.isEnableGraphMetadata()).thenReturn(true);
    assertTrue(dbMetadata.shouldSkipGraphColumns("plainTableWithoutDot"));
    assertFalse(dbMetadata.shouldSkipGraphColumns("RetailGraph.Product"));
    assertFalse(dbMetadata.shouldSkipGraphColumns("Retail_Graph.Product"));
    assertFalse(dbMetadata.shouldSkipGraphColumns("Retail_Graph.Product_Node"));
    assertFalse(dbMetadata.shouldSkipGraphColumns("RetailGraph.Product_Node"));
    assertFalse(dbMetadata.shouldSkipGraphColumns("Retail%.Product_Node"));
    assertFalse(dbMetadata.shouldSkipGraphColumns("RetailGraph.Product%"));
    assertFalse(dbMetadata.shouldSkipGraphColumns("%"));
    assertFalse(dbMetadata.shouldSkipGraphColumns("Retail%"));
    assertTrue(dbMetadata.shouldSkipGraphColumns("Graph_Node"));
    assertFalse(dbMetadata.shouldSkipGraphColumns(null));
  }

  @Test
  public void testCreateGraphColumnRow_StandardProperty() {
    FieldList schemaFields = dbMetadata.defineGetColumnsSchema().getFields();

    FieldValueList propRow =
        FieldValueList.of(
            dbMetadata.createGraphColumnRow(
                "test-project",
                "my_dataset",
                "RetailGraph.Product",
                "list_price",
                "NUMERIC",
                "list_price",
                "COLUMN",
                "List price in USD",
                1),
            schemaFields);

    assertEquals("test-project", propRow.get("TABLE_CAT").getStringValue());
    assertEquals("my_dataset", propRow.get("TABLE_SCHEM").getStringValue());
    assertEquals("RetailGraph.Product", propRow.get("TABLE_NAME").getStringValue());
    assertEquals("list_price", propRow.get("COLUMN_NAME").getStringValue());
    assertEquals(Types.NUMERIC, propRow.get("DATA_TYPE").getLongValue());
    assertEquals("NUMERIC", propRow.get("TYPE_NAME").getStringValue());
    assertEquals(38L, propRow.get("COLUMN_SIZE").getLongValue());
    assertTrue(propRow.get("BUFFER_LENGTH").isNull());
    assertEquals(9L, propRow.get("DECIMAL_DIGITS").getLongValue());
    assertEquals(10L, propRow.get("NUM_PREC_RADIX").getLongValue());
    assertEquals(DatabaseMetaData.columnNullableUnknown, propRow.get("NULLABLE").getLongValue());
    assertEquals("List price in USD", propRow.get("REMARKS").getStringValue());
    assertTrue(propRow.get("COLUMN_DEF").isNull());
    assertEquals(1L, propRow.get("ORDINAL_POSITION").getLongValue());
    assertEquals("", propRow.get("IS_NULLABLE").getStringValue());
    assertEquals("NO", propRow.get("IS_AUTOINCREMENT").getStringValue());
    assertEquals("NO", propRow.get("IS_GENERATEDCOLUMN").getStringValue());
  }

  @Test
  public void testCreateGraphColumnRow_MeasureAndComputedProperty() {
    FieldList schemaFields = dbMetadata.defineGetColumnsSchema().getFields();

    // Measure without description
    FieldValueList measureRow =
        FieldValueList.of(
            dbMetadata.createGraphColumnRow(
                "test-project",
                "my_dataset",
                "RetailGraph.Product",
                "avg_list_price",
                "NUMERIC",
                "AVG(list_price)",
                "MEASURE",
                null,
                2),
            schemaFields);
    assertEquals(Types.NUMERIC, measureRow.get("DATA_TYPE").getLongValue());
    assertEquals("NUMERIC", measureRow.get("TYPE_NAME").getStringValue());
    assertEquals(38L, measureRow.get("COLUMN_SIZE").getLongValue());
    assertEquals(9L, measureRow.get("DECIMAL_DIGITS").getLongValue());
    assertEquals("MEASURE: AVG(list_price)", measureRow.get("REMARKS").getStringValue());
    assertEquals("YES", measureRow.get("IS_GENERATEDCOLUMN").getStringValue());

    // Measure with description
    FieldValueList measureWithDescRow =
        FieldValueList.of(
            dbMetadata.createGraphColumnRow(
                "test-project",
                "my_dataset",
                "RetailGraph.Product",
                "avg_list_price",
                "NUMERIC",
                "AVG(list_price)",
                "MEASURE",
                "Average list price",
                3),
            schemaFields);
    assertEquals(
        "MEASURE: AVG(list_price) - Average list price",
        measureWithDescRow.get("REMARKS").getStringValue());
    assertEquals("YES", measureWithDescRow.get("IS_GENERATEDCOLUMN").getStringValue());

    // Computed property (non-measure, expression differs from column name)
    FieldValueList computedRow =
        FieldValueList.of(
            dbMetadata.createGraphColumnRow(
                "test-project",
                "my_dataset",
                "RetailGraph.Sale",
                "line_total",
                "NUMERIC",
                "quantity * unit_price",
                "EXPRESSION",
                "Total line amount",
                4),
            schemaFields);
    assertEquals("Total line amount", computedRow.get("REMARKS").getStringValue());
    assertEquals("YES", computedRow.get("IS_GENERATEDCOLUMN").getStringValue());
  }

  @Test
  public void testShouldSkipGraphTables() {
    Set<String> tableOnly = Collections.singleton("TABLE");
    Set<String> graphIncluded = new HashSet<>(Arrays.asList("TABLE", "GRAPH TABLE"));

    // Disabled connection property -> always skip
    when(bigQueryConnection.isEnableGraphMetadata()).thenReturn(false);
    assertTrue(dbMetadata.shouldSkipGraphTables(null, null));
    assertTrue(dbMetadata.shouldSkipGraphTables("%", graphIncluded));
    assertTrue(dbMetadata.shouldSkipGraphTables("RetailGraph.Product", graphIncluded));

    // Enabled connection property
    when(bigQueryConnection.isEnableGraphMetadata()).thenReturn(true);
    // Requested types exclude GRAPH TABLE -> skip
    assertTrue(dbMetadata.shouldSkipGraphTables("%", tableOnly));
    // Plain table names without '%' or '.' (including snake_case with '_') -> skip
    assertTrue(dbMetadata.shouldSkipGraphTables("my_normal_table", null));
    assertTrue(dbMetadata.shouldSkipGraphTables("plain_table", graphIncluded));

    // Wildcard '%', null pattern, or dot-qualified graph table names -> do not skip
    assertFalse(dbMetadata.shouldSkipGraphTables(null, null));
    assertFalse(dbMetadata.shouldSkipGraphTables("%", null));
    assertFalse(dbMetadata.shouldSkipGraphTables("RetailGraph.Product", null));
    assertFalse(dbMetadata.shouldSkipGraphTables("Graph_.Person", graphIncluded));
    assertFalse(dbMetadata.shouldSkipGraphTables("my_graph.%", graphIncluded));
  }

  @Test
  public void testResolveGraphRegion() throws SQLException {
    when(bigQueryConnection.getLocation()).thenReturn(null);
    assertEquals("region-us", dbMetadata.resolveGraphRegion());

    when(bigQueryConnection.getLocation()).thenReturn("   ");
    assertEquals("region-us", dbMetadata.resolveGraphRegion());

    when(bigQueryConnection.getLocation()).thenReturn("US");
    assertEquals("region-us", dbMetadata.resolveGraphRegion());

    when(bigQueryConnection.getLocation()).thenReturn("us-central1");
    assertEquals("region-us-central1", dbMetadata.resolveGraphRegion());

    when(bigQueryConnection.getLocation()).thenReturn("region-eu");
    assertEquals("region-eu", dbMetadata.resolveGraphRegion());
    assertThrows(
        BigQueryJdbcException.class,
        () -> BigQueryDatabaseMetaData.validateRegionScopeIdentifier("region-US"));
  }

  @Test
  public void testGraphTablesSqlContent() {
    String datasetSql =
        BigQueryDatabaseMetaData.replaceSqlParameters(
            BigQueryDatabaseMetaData.getGraphTablesSqlContent(), "my-project", "my_dataset");
    assertThat(datasetSql).contains("`my-project.my_dataset.INFORMATION_SCHEMA.PROPERTY_GRAPHS`");

    String regionSql =
        BigQueryDatabaseMetaData.replaceSqlParameters(
            BigQueryDatabaseMetaData.getGraphTablesSqlContent(), "my-project", "region-us");
    assertThat(regionSql).contains("`my-project.region-us.INFORMATION_SCHEMA.PROPERTY_GRAPHS`");
  }

  @Test
  public void testGraphPrimaryKeysSqlContent() {
    String datasetSql =
        BigQueryDatabaseMetaData.replaceSqlParameters(
            BigQueryDatabaseMetaData.getGraphPrimaryKeysSqlContent(), "my-project", "my_dataset");
    assertThat(datasetSql).contains("`my-project.my_dataset.INFORMATION_SCHEMA.PROPERTY_GRAPHS`");

    String regionSql =
        BigQueryDatabaseMetaData.replaceSqlParameters(
            BigQueryDatabaseMetaData.getGraphPrimaryKeysSqlContent(), "my-project", "region-us");
    assertThat(regionSql).contains("`my-project.region-us.INFORMATION_SCHEMA.PROPERTY_GRAPHS`");

    // getPrimaryKeys takes exact names: no LIKE, one bound parameter, key columns + 1-based seq.
    assertThat(regionSql).doesNotContain("LIKE");
    assertThat(regionSql).contains("'$.keyColumns'");
    assertThat(regionSql).contains("kc_off + 1 AS KEY_SEQ");
  }

  @FunctionalInterface
  private interface MetadataResultSetSupplier {
    ResultSet get(BigQueryDatabaseMetaData metadata) throws SQLException;
  }

  static Stream<Arguments> emptyArgumentMetadataProvider() {
    return Stream.of(
        Arguments.of(
            10,
            "TABLE_CAT",
            "REF_GENERATION",
            Arrays.<MetadataResultSetSupplier>asList(
                m -> m.getTables("", null, "%", null),
                m -> m.getTables(null, "", "%", null),
                m -> m.getTables(null, null, "", null))),
        Arguments.of(
            24,
            "TABLE_CAT",
            "IS_GENERATEDCOLUMN",
            Arrays.<MetadataResultSetSupplier>asList(
                m -> m.getColumns("", null, "%", "%"),
                m -> m.getColumns(null, "", "%", "%"),
                m -> m.getColumns(null, null, "", "%"),
                m -> m.getColumns(null, null, "%", ""))),
        Arguments.of(
            2,
            "TABLE_SCHEM",
            "TABLE_CATALOG",
            Arrays.<MetadataResultSetSupplier>asList(
                m -> m.getSchemas("", null), m -> m.getSchemas(null, ""))),
        Arguments.of(
            9,
            "PROCEDURE_CAT",
            "SPECIFIC_NAME",
            Arrays.<MetadataResultSetSupplier>asList(
                m -> m.getProcedures("", null, "%"),
                m -> m.getProcedures(null, "", "%"),
                m -> m.getProcedures(null, null, ""))),
        Arguments.of(
            20,
            "PROCEDURE_CAT",
            "SPECIFIC_NAME",
            Arrays.<MetadataResultSetSupplier>asList(
                m -> m.getProcedureColumns("", null, "%", "%"),
                m -> m.getProcedureColumns(null, "", "%", "%"),
                m -> m.getProcedureColumns(null, null, "", "%"),
                m -> m.getProcedureColumns(null, null, "%", ""))),
        Arguments.of(
            6,
            "FUNCTION_CAT",
            "SPECIFIC_NAME",
            Arrays.<MetadataResultSetSupplier>asList(
                m -> m.getFunctions("", null, "%"),
                m -> m.getFunctions(null, "", "%"),
                m -> m.getFunctions(null, null, ""))),
        Arguments.of(
            17,
            "FUNCTION_CAT",
            "SPECIFIC_NAME",
            Arrays.<MetadataResultSetSupplier>asList(
                m -> m.getFunctionColumns("", null, "%", "%"),
                m -> m.getFunctionColumns(null, "", "%", "%"),
                m -> m.getFunctionColumns(null, null, "", "%"),
                m -> m.getFunctionColumns(null, null, "%", ""))),
        Arguments.of(
            6,
            "TABLE_CAT",
            "PK_NAME",
            Arrays.<MetadataResultSetSupplier>asList(
                m -> m.getPrimaryKeys("", "dataset", "table"),
                m -> m.getPrimaryKeys("project", "", "table"),
                m -> m.getPrimaryKeys("project", "dataset", ""),
                m -> m.getPrimaryKeys("project", "dataset", null))),
        Arguments.of(
            14,
            "PKTABLE_CAT",
            "DEFERRABILITY",
            Arrays.<MetadataResultSetSupplier>asList(
                m -> m.getImportedKeys("", "dataset", "table"),
                m -> m.getImportedKeys("project", "", "table"),
                m -> m.getImportedKeys("project", "dataset", ""),
                m -> m.getImportedKeys("project", "dataset", null))),
        Arguments.of(
            14,
            "PKTABLE_CAT",
            "DEFERRABILITY",
            Arrays.<MetadataResultSetSupplier>asList(
                m -> m.getExportedKeys("", "dataset", "table"),
                m -> m.getExportedKeys("project", "", "table"),
                m -> m.getExportedKeys("project", "dataset", ""),
                m -> m.getExportedKeys("project", "dataset", null))),
        Arguments.of(
            14,
            "PKTABLE_CAT",
            "DEFERRABILITY",
            Arrays.<MetadataResultSetSupplier>asList(
                m -> m.getCrossReference("", "pSchema", "pTable", "fCat", "fSchema", "fTable"),
                m -> m.getCrossReference("pCat", "", "pTable", "fCat", "fSchema", "fTable"),
                m -> m.getCrossReference("pCat", "pSchema", "", "fCat", "fSchema", "fTable"),
                m -> m.getCrossReference("pCat", "pSchema", null, "fCat", "fSchema", "fTable"),
                m -> m.getCrossReference("pCat", "pSchema", "pTable", "", "fSchema", "fTable"),
                m -> m.getCrossReference("pCat", "pSchema", "pTable", "fCat", "", "fTable"),
                m -> m.getCrossReference("pCat", "pSchema", "pTable", "fCat", "fSchema", ""),
                m -> m.getCrossReference("pCat", "pSchema", "pTable", "fCat", "fSchema", null))));
  }

  @ParameterizedTest
  @MethodSource("emptyArgumentMetadataProvider")
  public void testEmptyOrNullArguments_ReturnsEmptyResultSetWithMetadata(
      int expectedColumnCount,
      String firstColumnName,
      String lastColumnName,
      List<MetadataResultSetSupplier> suppliers)
      throws SQLException {
    for (MetadataResultSetSupplier supplier : suppliers) {
      try (ResultSet rs = supplier.get(dbMetadata)) {
        assertNotNull(rs, "ResultSet should not be null");
        ResultSetMetaData metaData = rs.getMetaData();
        assertNotNull(metaData, "ResultSetMetaData should not be null");
        assertEquals(expectedColumnCount, metaData.getColumnCount());
        assertEquals(firstColumnName, metaData.getColumnName(1));
        assertEquals(lastColumnName, metaData.getColumnName(expectedColumnCount));
        assertEquals(1, rs.findColumn(firstColumnName));
        assertEquals(expectedColumnCount, rs.findColumn(lastColumnName));
        assertFalse(rs.next(), "ResultSet should have 0 rows");
      }
    }
  }

  @Test
  public void testGetTables_escapedUnderscoreUsesDirectLookup() throws SQLException {
    TableId expectedTableId = TableId.of("test-project", "my_dataset", "my_table");
    Table matchingTable =
        mockBigQueryTable(
            "test-project", "my_dataset", "my_table", TableDefinition.Type.TABLE, "desc");
    when(bigqueryClient.getTable(eq(expectedTableId), any(BigQuery.TableOption[].class)))
        .thenReturn(matchingTable);

    try (ResultSet rs =
        dbMetadata.getTables(
            "test-project", "my\\_dataset", "my\\_table", new String[] {"TABLE"})) {
      assertTrue(rs.next());
      assertEquals("my_dataset", rs.getString("TABLE_SCHEM"));
      assertEquals("my_table", rs.getString("TABLE_NAME"));
      assertFalse(rs.next());
    }

    verify(bigqueryClient, never())
        .listDatasets(anyString(), any(BigQuery.DatasetListOption[].class));
    verify(bigqueryClient, never())
        .listTables(any(DatasetId.class), any(BigQuery.TableListOption[].class));
  }

  @Test
  public void testGetTables_unescapedUnderscoreListsAndMatchesCaseSensitively()
      throws SQLException {
    DatasetId datasetId = DatasetId.of("test-project", "my_dataset");
    Table exactCaseTable =
        mockBigQueryTable(
            "test-project", "my_dataset", "my_table", TableDefinition.Type.TABLE, "desc");
    Table matchingCaseWildcardTable =
        mockBigQueryTable(
            "test-project", "my_dataset", "myXtable", TableDefinition.Type.TABLE, "desc2");
    Table differentCaseTable =
        mockBigQueryTable(
            "test-project", "my_dataset", "MYXTABLE", TableDefinition.Type.TABLE, "desc3");
    Table otherTable =
        mockBigQueryTable(
            "test-project", "my_dataset", "other_table", TableDefinition.Type.TABLE, "desc4");
    mockDatasetIteration(datasetId);
    mockTableIteration(
        datasetId, exactCaseTable, matchingCaseWildcardTable, differentCaseTable, otherTable);

    try (ResultSet wrongCaseSchema =
        dbMetadata.getTables("test-project", "MY_DATASET", "my_table", new String[] {"TABLE"})) {
      assertThat(readColumnValues(wrongCaseSchema, "TABLE_NAME")).isEmpty();
    }

    try (ResultSet matchingSchema =
        dbMetadata.getTables("test-project", "my_dataset", "my_table", new String[] {"TABLE"})) {
      assertThat(readColumnValues(matchingSchema, "TABLE_NAME"))
          .containsExactly("myXtable", "my_table")
          .inOrder();
    }
  }

  @Test
  public void testGetSchemasAndProcedures_escapedUnderscoreUsesDirectLookup() throws SQLException {
    DatasetId datasetId = DatasetId.of("test-project", "my_dataset");
    Dataset mockDataset = mock(Dataset.class);
    when(mockDataset.getDatasetId()).thenReturn(datasetId);
    when(bigqueryClient.getDataset(eq(datasetId))).thenReturn(mockDataset);

    try (ResultSet schemasRs = dbMetadata.getSchemas("test-project", "my\\_dataset")) {
      assertTrue(schemasRs.next());
      assertEquals("my_dataset", schemasRs.getString("TABLE_SCHEM"));
      assertFalse(schemasRs.next());
    }
    verify(bigqueryClient, never())
        .listDatasets(anyString(), any(BigQuery.DatasetListOption[].class));

    RoutineId routineId = RoutineId.of("test-project", "my_dataset", "my_proc");
    Routine mockProc =
        mockBigQueryRoutineWithArgs(
            "test-project", "my_dataset", "my_proc", "PROCEDURE", "desc", Collections.emptyList());
    when(bigqueryClient.getRoutine(eq(routineId), any(BigQuery.RoutineOption[].class)))
        .thenReturn(mockProc);

    try (ResultSet procRs = dbMetadata.getProcedures("test-project", "my\\_dataset", "my\\_proc")) {
      assertTrue(procRs.next());
      assertEquals("my_proc", procRs.getString("PROCEDURE_NAME"));
      assertFalse(procRs.next());
    }
    verify(bigqueryClient, never())
        .listRoutines(any(DatasetId.class), any(BigQuery.RoutineListOption[].class));
  }

  @Test
  public void testGetPrimaryKeys_exactIdentifierDoesNotUnescapeBackslash() throws SQLException {
    String rawSchema = "raw\\_schema";
    String rawTable = "raw\\_table";
    TableId exactTableId = TableId.of("test-project", rawSchema, rawTable);
    mockTableWithConstraints(exactTableId, null);

    try (ResultSet rs = dbMetadata.getPrimaryKeys("test-project", rawSchema, rawTable)) {
      assertFalse(rs.next());
    }
    verify(bigqueryClient).getTable(eq(exactTableId), any(BigQuery.TableOption[].class));
  }

  static Stream<Arguments> overMaxPatternLengthProvider() {
    String tooLong =
        String.join("", Collections.nCopies(SqlLikePattern.MAX_SQL_LIKE_PATTERN_LENGTH + 1, "a"));
    return Stream.of(
        Arguments.of(
            "getSchemas.schemaPattern",
            (MetadataResultSetSupplier) m -> m.getSchemas("test-project", tooLong)),
        Arguments.of(
            "getSchemas.schemaPattern(nullCatalog)",
            (MetadataResultSetSupplier) m -> m.getSchemas(null, tooLong)),
        Arguments.of(
            "getTables.schemaPattern",
            (MetadataResultSetSupplier) m -> m.getTables("test-project", tooLong, "%", null)),
        Arguments.of(
            "getTables.tableNamePattern",
            (MetadataResultSetSupplier) m -> m.getTables("test-project", "%", tooLong, null)),
        Arguments.of(
            "getTables.tableNamePattern(graphOnly)",
            (MetadataResultSetSupplier)
                m -> m.getTables("test-project", "%", tooLong, new String[] {"GRAPH TABLE"})),
        Arguments.of(
            "getTables.tableNamePattern(dotQualified)",
            (MetadataResultSetSupplier)
                m -> m.getTables("test-project", "%", "g." + tooLong, null)),
        Arguments.of(
            "getColumns.schemaPattern",
            (MetadataResultSetSupplier) m -> m.getColumns("test-project", tooLong, "%", "%")),
        Arguments.of(
            "getColumns.tableNamePattern",
            (MetadataResultSetSupplier) m -> m.getColumns("test-project", "%", tooLong, "%")),
        Arguments.of(
            "getColumns.tableNamePattern(dotQualified)",
            (MetadataResultSetSupplier)
                m -> m.getColumns("test-project", "%", "g." + tooLong, "%")),
        Arguments.of(
            "getColumns.columnNamePattern",
            (MetadataResultSetSupplier) m -> m.getColumns("test-project", "%", "tbl", tooLong)),
        Arguments.of(
            "getProcedures.schemaPattern",
            (MetadataResultSetSupplier) m -> m.getProcedures("test-project", tooLong, "%")),
        Arguments.of(
            "getProcedures.procedureNamePattern",
            (MetadataResultSetSupplier) m -> m.getProcedures("test-project", "%", tooLong)),
        Arguments.of(
            "getProcedureColumns.schemaPattern",
            (MetadataResultSetSupplier)
                m -> m.getProcedureColumns("test-project", tooLong, "%", "%")),
        Arguments.of(
            "getProcedureColumns.procedureNamePattern",
            (MetadataResultSetSupplier)
                m -> m.getProcedureColumns("test-project", "%", tooLong, "%")),
        Arguments.of(
            "getProcedureColumns.columnNamePattern",
            (MetadataResultSetSupplier)
                m -> m.getProcedureColumns("test-project", "%", "proc", tooLong)),
        Arguments.of(
            "getFunctions.schemaPattern",
            (MetadataResultSetSupplier) m -> m.getFunctions("test-project", tooLong, "%")),
        Arguments.of(
            "getFunctions.functionNamePattern",
            (MetadataResultSetSupplier) m -> m.getFunctions("test-project", "%", tooLong)),
        Arguments.of(
            "getFunctionColumns.schemaPattern",
            (MetadataResultSetSupplier)
                m -> m.getFunctionColumns("test-project", tooLong, "%", "%")),
        Arguments.of(
            "getFunctionColumns.functionNamePattern",
            (MetadataResultSetSupplier)
                m -> m.getFunctionColumns("test-project", "%", tooLong, "%")),
        Arguments.of(
            "getFunctionColumns.columnNamePattern",
            (MetadataResultSetSupplier)
                m -> m.getFunctionColumns("test-project", "%", "fn", tooLong)));
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("overMaxPatternLengthProvider")
  public void testPatternMethodsRejectOverlyLongPatternsBeforeApiCalls(
      String caseName, MetadataResultSetSupplier call) {
    assertThrows(BigQueryJdbcException.class, () -> call.get(dbMetadata), caseName);
    verifyNoInteractions(bigqueryClient);
  }

  @Test
  public void testPatternMethodsRejectTrailingUnescapedBackslash() {
    assertThrows(BigQueryJdbcException.class, () -> dbMetadata.getSchemas("test-project", "ds\\"));
    assertThrows(BigQueryJdbcException.class, () -> dbMetadata.getSchemas(null, "ds\\"));
    assertThrows(
        BigQueryJdbcException.class,
        () -> dbMetadata.getTables("test-project", "%", "tbl\\", null));
    assertThrows(
        BigQueryJdbcException.class,
        () -> dbMetadata.getTables("test-project", "%", "%tbl\\", null));
    assertThrows(
        BigQueryJdbcException.class,
        () -> dbMetadata.getTables("test-project", "%", "v1.0\\", null));
    assertThrows(
        BigQueryJdbcException.class,
        () -> dbMetadata.getTables("test-project", "%", "tbl\\", new String[] {"GRAPH TABLE"}));
    assertThrows(
        BigQueryJdbcException.class,
        () -> dbMetadata.getColumns("test-project", "%", "v1.0\\", "%"));
    assertThrows(
        BigQueryJdbcException.class,
        () -> dbMetadata.getColumns("test-project", "%", "tbl", "col\\"));
    assertThrows(
        BigQueryJdbcException.class, () -> dbMetadata.getProcedures("test-project", "%", "proc\\"));
    assertThrows(
        BigQueryJdbcException.class,
        () -> dbMetadata.getProcedureColumns("test-project", "%", "proc\\", "%"));
    assertThrows(
        BigQueryJdbcException.class,
        () -> dbMetadata.getProcedureColumns("test-project", "%", "proc", "col\\"));
    assertThrows(
        BigQueryJdbcException.class, () -> dbMetadata.getFunctions("test-project", "%", "fn\\"));
    assertThrows(
        BigQueryJdbcException.class,
        () -> dbMetadata.getFunctionColumns("test-project", "%", "fn\\", "%"));
    assertThrows(
        BigQueryJdbcException.class,
        () -> dbMetadata.getFunctionColumns("test-project", "%", "fn", "col\\"));
    verifyNoInteractions(bigqueryClient);
  }

  @Test
  public void testIdentifierCaseSensitivityFlags() {
    assertTrue(dbMetadata.supportsMixedCaseIdentifiers());
    assertFalse(dbMetadata.storesUpperCaseIdentifiers());
    assertFalse(dbMetadata.storesLowerCaseIdentifiers());
    assertFalse(dbMetadata.storesMixedCaseIdentifiers());

    assertTrue(dbMetadata.supportsMixedCaseQuotedIdentifiers());
    assertFalse(dbMetadata.storesUpperCaseQuotedIdentifiers());
    assertFalse(dbMetadata.storesLowerCaseQuotedIdentifiers());
    assertFalse(dbMetadata.storesMixedCaseQuotedIdentifiers());
  }

  @Test
  public void testGetSchemas_matchesCaseSensitively() throws SQLException {
    mockDatasetIteration(DatasetId.of("test-project", "ds_cs"));

    try (ResultSet rs = dbMetadata.getSchemas("test-project", "ds_c%")) {
      assertThat(readColumnValues(rs, "TABLE_SCHEM")).containsExactly("ds_cs");
    }
    try (ResultSet rs = dbMetadata.getSchemas("test-project", "DS_%")) {
      assertThat(readColumnValues(rs, "TABLE_SCHEM")).isEmpty();
    }
  }

  @Test
  void testGetColumns_parameterizedColumnSizes() throws SQLException {
    mockBigQueryTableWithColumns(
        "test-project",
        "ds",
        "metadataexample",
        Field.newBuilder("bounded", StandardSQLTypeName.STRING).setMaxLength(50L).build(),
        Field.of("unbounded", StandardSQLTypeName.STRING),
        Field.newBuilder("huge", StandardSQLTypeName.STRING).setMaxLength(Long.MAX_VALUE).build(),
        Field.newBuilder("num_p", StandardSQLTypeName.NUMERIC).setPrecision(10L).build());

    try (ResultSet rs = dbMetadata.getColumns("test-project", "ds", "metadataexample", null)) {
      assertColumnMetadata(rs, "bounded", 50, null);
      assertColumnMetadata(rs, "unbounded", null, null);
      assertColumnMetadata(rs, "huge", Integer.MAX_VALUE, null);
      assertColumnMetadata(rs, "num_p", 10, 0);
      assertFalse(rs.next());
    }
  }

  @Test
  public void testGetColumns_tableCaseSensitiveAndColumnAsciiCaseInsensitive() throws SQLException {
    DatasetId datasetId = DatasetId.of("test-project", "ds_cs");
    Field userId = Field.of("UserId", StandardSQLTypeName.INT64);
    Table upperSales = mockBigQueryTableWithColumns("test-project", "ds_cs", "Sales_1", userId);
    Table lowerSales = mockBigQueryTableWithColumns("test-project", "ds_cs", "sales_1", userId);
    mockTableIteration(datasetId, upperSales, lowerSales);

    try (ResultSet rs = dbMetadata.getColumns("test-project", "ds\\_cs", "Sales%", "userid")) {
      assertThat(readColumnValues(rs, "TABLE_NAME")).containsExactly("Sales_1");
    }
  }

  @Test
  public void testGetProceduresAndFunctions_routineCaseSensitiveAndArgAsciiCaseInsensitive()
      throws SQLException {
    DatasetId datasetId = DatasetId.of("test-project", "ds_cs");
    List<RoutineArgument> args =
        Collections.singletonList(mockRoutineArgument("InArg", StandardSQLTypeName.INT64, "IN"));
    Routine upperProc =
        mockBigQueryRoutineWithArgs("test-project", "ds_cs", "MyProc", "PROCEDURE", "desc", args);
    Routine lowerProc =
        mockBigQueryRoutineWithArgs("test-project", "ds_cs", "myproc", "PROCEDURE", "desc", args);
    Routine upperFunc =
        mockBigQueryRoutineWithArgs(
            "test-project", "ds_cs", "MyFunc", "SCALAR_FUNCTION", "desc", args);
    Routine lowerFunc =
        mockBigQueryRoutineWithArgs(
            "test-project", "ds_cs", "myfunc", "SCALAR_FUNCTION", "desc", args);
    mockRoutineIteration(datasetId, upperProc, lowerProc, upperFunc, lowerFunc);

    try (ResultSet rs = dbMetadata.getProcedures("test-project", "ds\\_cs", "MyP%")) {
      assertThat(readColumnValues(rs, "PROCEDURE_NAME")).containsExactly("MyProc");
    }
    try (ResultSet rs =
        dbMetadata.getProcedureColumns("test-project", "ds\\_cs", "MyP%", "inarg")) {
      assertThat(readColumnValues(rs, "PROCEDURE_NAME")).containsExactly("MyProc");
    }
    try (ResultSet rs = dbMetadata.getFunctions("test-project", "ds\\_cs", "MyF%")) {
      assertThat(readColumnValues(rs, "FUNCTION_NAME")).containsExactly("MyFunc");
    }
    try (ResultSet rs = dbMetadata.getFunctionColumns("test-project", "ds\\_cs", "MyF%", "inarg")) {
      assertThat(readColumnValues(rs, "FUNCTION_NAME")).containsExactly("MyFunc");
    }
    verify(bigqueryClient, never()).getDataset(any(DatasetId.class), any(DatasetOption[].class));
  }

  @Test
  public void testFilterTablesOnDefaultDataset_treatsDefaultDatasetLiterally() throws SQLException {
    DatasetId defaultDatasetId = DatasetId.of("test-project", "my_dataset");
    Table ordersTable =
        mockBigQueryTableWithColumns(
            "test-project", "my_dataset", "Orders", Field.of("UserId", StandardSQLTypeName.INT64));
    when(bigQueryConnection.isFilterTablesOnDefaultDataset()).thenReturn(true);
    when(bigQueryConnection.getCatalog()).thenReturn("test-project");
    when(bigQueryConnection.getDefaultDataset()).thenReturn(DatasetId.of("my_dataset"));
    mockTableIteration(defaultDatasetId, ordersTable);

    try (ResultSet rs = dbMetadata.getTables(null, null, "%", new String[] {"TABLE"})) {
      assertThat(readColumnValues(rs, "TABLE_NAME")).containsExactly("Orders");
    }
    try (ResultSet rs = dbMetadata.getColumns(null, "%", "%", "%")) {
      assertThat(readColumnValues(rs, "COLUMN_NAME")).containsExactly("UserId");
    }

    verify(bigqueryClient, never())
        .listDatasets(anyString(), any(BigQuery.DatasetListOption[].class));
  }

  @Test
  public void testGetTables_directLookupDoesNotRefilterCanonicalCase() throws SQLException {
    Table canonicalTable =
        mockBigQueryTable(
            "test-project", "my_ci_ds", "Sales_1", TableDefinition.Type.TABLE, "desc");
    when(bigqueryClient.getTable(
            eq(TableId.of("test-project", "MY_CI_DS", "sales_1")),
            any(BigQuery.TableOption[].class)))
        .thenReturn(canonicalTable);

    try (ResultSet rs =
        dbMetadata.getTables("test-project", "MY\\_CI\\_DS", "sales\\_1", new String[] {"TABLE"})) {
      assertTrue(rs.next());
      assertEquals("my_ci_ds", rs.getString("TABLE_SCHEM"));
      assertEquals("Sales_1", rs.getString("TABLE_NAME"));
      assertFalse(rs.next());
    }
  }

  @Test
  public void testGetTables_caseInsensitiveLiteralDatasetMatchesWildcardPerCall()
      throws SQLException {
    DatasetId ciDatasetId = DatasetId.of("test-project", "MY_CI_DS");
    mockDatasetCaseInsensitive(ciDatasetId, Boolean.TRUE);
    mockTableIteration(
        ciDatasetId,
        mockBigQueryTable("test-project", "my_ci_ds", "Sales_1", TableDefinition.Type.TABLE, "d"),
        mockBigQueryTable("test-project", "my_ci_ds", "SALES_2", TableDefinition.Type.TABLE, "d"),
        mockBigQueryTable("test-project", "my_ci_ds", "Straße_1", TableDefinition.Type.TABLE, "d"),
        mockBigQueryTable("test-project", "my_ci_ds", "SALES_ID", TableDefinition.Type.TABLE, "d"),
        mockBigQueryTable("test-project", "my_ci_ds", "Other", TableDefinition.Type.TABLE, "d"));

    assertThat(tableNames("test-project", "MY\\_CI\\_DS", "sales%"))
        .containsExactly("Sales_1", "SALES_2", "SALES_ID");
    verifyFlagReads(ciDatasetId, 1);
    assertThat(tableNames("test-project", "MY\\_CI\\_DS", "STRASSE%")).containsExactly("Straße_1");
    assertThat(tableNames("test-project", "MY\\_CI\\_DS", "Stra_e_1")).containsExactly("Straße_1");
    assertThat(tableNames("test-project", "MY\\_CI\\_DS", "stra__e_1")).containsExactly("Straße_1");
    assertThat(tableNames("test-project", "MY\\_CI\\_DS", "stra_e_1")).isEmpty();
    Locale previous = Locale.getDefault();
    try {
      Locale.setDefault(Locale.forLanguageTag("tr-TR"));
      assertThat(tableNames("test-project", "MY\\_CI\\_DS", "sales_id%"))
          .containsExactly("SALES_ID");
    } finally {
      Locale.setDefault(previous);
    }
    verifyFlagReads(ciDatasetId, 4);
  }

  @Test
  public void testGetTablesAndColumns_caseInsensitiveDefaultDatasetMatchesWildcard()
      throws SQLException {
    DatasetId defaultDatasetId = DatasetId.of("test-project", "MY_CI_DS");
    mockDatasetCaseInsensitive(defaultDatasetId, Boolean.TRUE);
    Table sales =
        mockBigQueryTableWithColumns(
            "test-project", "MY_CI_DS", "Sales_1", Field.of("UserId", StandardSQLTypeName.INT64));
    when(bigQueryConnection.isFilterTablesOnDefaultDataset()).thenReturn(true);
    when(bigQueryConnection.getCatalog()).thenReturn("test-project");
    when(bigQueryConnection.getDefaultDataset()).thenReturn(DatasetId.of("MY_CI_DS"));
    mockTableIteration(defaultDatasetId, sales);

    assertThat(tableNames(null, null, "sales%")).containsExactly("Sales_1");
    try (ResultSet rs = dbMetadata.getColumns(null, "%", "sales%", "userid")) {
      assertThat(readColumnValues(rs, "COLUMN_NAME")).containsExactly("UserId");
    }
    verify(bigqueryClient, never())
        .listDatasets(anyString(), any(BigQuery.DatasetListOption[].class));
  }

  @Test
  public void testGetTables_unsetOrMissingDatasetStaysCaseSensitive() throws SQLException {
    DatasetId csDatasetId = DatasetId.of("test-project", "ds_cs");
    mockTableIteration(
        csDatasetId,
        mockBigQueryTable("test-project", "ds_cs", "Sales_1", TableDefinition.Type.TABLE, "d"));

    mockDatasetCaseInsensitive(csDatasetId, null);
    assertThat(tableNames("test-project", "ds\\_cs", "sales%")).isEmpty();

    when(bigqueryClient.getDataset(eq(csDatasetId), eq(CASE_INSENSITIVE_FIELD), eq(METADATA_VIEW)))
        .thenReturn(null);
    assertThat(tableNames("test-project", "ds\\_cs", "sales%")).isEmpty();
    verifyFlagReads(csDatasetId, 2);
  }

  @Test
  public void testGetTables_skipsGetDatasetWhenUnneeded() throws SQLException {
    DatasetId datasetId = DatasetId.of("test-project", "ds_ci");
    mockDatasetIteration(datasetId);
    mockTableIteration(
        datasetId,
        mockBigQueryTable("test-project", "ds_ci", "Sales_1", TableDefinition.Type.TABLE, "d"),
        mockBigQueryTable("test-project", "ds_ci", "other", TableDefinition.Type.TABLE, "d"));

    assertThat(tableNames("test-project", "ds\\_ci", "Sales%")).containsExactly("Sales_1");
    assertThat(tableNames("test-project", "ds\\_ci", "%")).containsExactly("Sales_1", "other");
    assertThat(tableNames("test-project", "ds\\_ci", null)).containsExactly("Sales_1", "other");
    // Unescaped '_' in schemaPattern goes through datasets.list (out of scope for getDataset).
    assertThat(tableNames("test-project", "ds_ci", "sales%")).isEmpty();
    verify(bigqueryClient, never()).getDataset(any(DatasetId.class), any(DatasetOption[].class));
  }

  @Test
  public void testGetTables_skipsGetDatasetForExcludedTableTypes() throws SQLException {
    DatasetId datasetId = DatasetId.of("test-project", "ds_cs");
    Table noType = mock(Table.class);
    when(noType.getDefinition()).thenReturn(mock(TableDefinition.class));
    mockTableIteration(
        datasetId,
        mockBigQueryTable("test-project", "ds_cs", "Sales_1", TableDefinition.Type.VIEW, "d"),
        mock(Table.class),
        noType,
        mockBigQueryTable("test-project", "ds_cs", "sales_exact", TableDefinition.Type.TABLE, "d"));

    assertThat(tableNames("test-project", "ds\\_cs", "sales%")).containsExactly("sales_exact");
    verify(bigqueryClient, never()).getDataset(any(DatasetId.class), any(DatasetOption[].class));
  }

  @Test
  public void testGetTables_multiProjectLiteralSchemaChecksEachDatasetIndependently()
      throws SQLException {
    DatasetId ciDatasetId = DatasetId.of("proj-ci", "my_ds");
    DatasetId csDatasetId = DatasetId.of("proj-cs", "my_ds");
    when(bigQueryConnection.getCatalog()).thenReturn("proj-ci");
    when(bigQueryConnection.getAdditionalProjects()).thenReturn("proj-cs");
    mockDatasetCaseInsensitive(ciDatasetId, Boolean.TRUE);
    mockDatasetCaseInsensitive(csDatasetId, Boolean.FALSE);
    mockTableIteration(
        ciDatasetId,
        mockBigQueryTable("proj-ci", "my_ds", "Sales_1", TableDefinition.Type.TABLE, "d"));
    mockTableIteration(
        csDatasetId,
        mockBigQueryTable("proj-cs", "my_ds", "Sales_1", TableDefinition.Type.TABLE, "d"),
        mockBigQueryTable("proj-cs", "my_ds", "sales_exact", TableDefinition.Type.TABLE, "d"));

    List<String> matched = new ArrayList<>();
    try (ResultSet rs = dbMetadata.getTables(null, "my\\_ds", "sales%", new String[] {"TABLE"})) {
      while (rs.next()) {
        matched.add(rs.getString("TABLE_CAT") + "." + rs.getString("TABLE_NAME"));
      }
    }
    assertThat(matched).containsExactly("proj-ci.Sales_1", "proj-cs.sales_exact");
    verifyFlagReads(ciDatasetId, 1);
    verifyFlagReads(csDatasetId, 1);
  }

  @Test
  public void testGetTables_getDatasetErrorThrowsBigQueryJdbcException() {
    DatasetId datasetId = DatasetId.of("test-project", "ds_ci");
    BigQueryException cause = new BigQueryException(403, "Access Denied");
    mockTableIteration(
        datasetId,
        mockBigQueryTable("test-project", "ds_ci", "Sales_1", TableDefinition.Type.TABLE, "d"));
    when(bigqueryClient.getDataset(eq(datasetId), eq(CASE_INSENSITIVE_FIELD), eq(METADATA_VIEW)))
        .thenThrow(cause);

    BigQueryJdbcException thrown =
        assertThrows(
            BigQueryJdbcException.class, () -> tableNames("test-project", "ds\\_ci", "sales%"));
    assertSame(cause, thrown.getCause());
    assertThat(thrown.getMessage())
        .isEqualTo("Error while fetching dataset metadata for '" + datasetId + "'\nAccess Denied");
  }

  @Test
  public void testGetTables_complexWildcardPatternsCompletePromptly() {
    DatasetId datasetId = DatasetId.of("test-project", "analytics_dataset");
    Table nonMatchingLongTable =
        mockBigQueryTable(
            "test-project",
            "analytics_dataset",
            "enterprise_ecommerce_event_revenue_ledger_segmented_archive",
            TableDefinition.Type.TABLE,
            "summary");
    Table matchingTable =
        mockBigQueryTable(
            "test-project",
            "analytics_dataset",
            "enterprise_ecommerce_event_revenue_ledger_segmented_archive!",
            TableDefinition.Type.TABLE,
            "matching");
    mockTableIteration(datasetId, nonMatchingLongTable, matchingTable);

    List<String> patterns =
        Arrays.asList(
            "%%%%%%%%%%%%%%%%%%%%%!",
            "%_%_%_%_%_%_%_%_%_%_%_%_%_%_%!", "%e%e%e%e%e%e%e%e%e%e%e%e!");

    assertTimeoutPreemptively(
        Duration.ofSeconds(10),
        () -> {
          for (String pattern : patterns) {
            try (ResultSet rs =
                dbMetadata.getTables(
                    "test-project", "analytics\\_dataset", pattern, new String[] {"TABLE"})) {
              assertTrue(rs.next(), "Expected matching table for pattern: " + pattern);
              assertEquals(
                  "enterprise_ecommerce_event_revenue_ledger_segmented_archive!",
                  rs.getString("TABLE_NAME"));
              assertFalse(rs.next());
            }
          }
        });
  }
}

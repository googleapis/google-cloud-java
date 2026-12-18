/*
 * Copyright 2023 Google LLC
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

import static com.google.cloud.bigquery.jdbc.utils.TestUtilities.arraySchemaAndValue;
import static com.google.cloud.bigquery.jdbc.utils.TestUtilities.arrowArraySchemaAndValue;
import static com.google.common.truth.Truth.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.google.cloud.Tuple;
import com.google.cloud.bigquery.Field;
import com.google.cloud.bigquery.FieldList;
import com.google.cloud.bigquery.FieldValue;
import com.google.cloud.bigquery.LegacySQLTypeName;
import com.google.cloud.bigquery.Schema;
import com.google.cloud.bigquery.StandardSQLTypeName;
import com.google.cloud.bigquery.exception.BigQueryJdbcException;
import java.sql.Array;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.concurrent.Future;
import java.util.stream.Stream;
import org.apache.arrow.vector.util.JsonStringArrayList;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
public class BigQueryResultSetMetadataTest {

  private BigQueryStatement statement;

  private static Field tenthField =
      Field.newBuilder("tenth", LegacySQLTypeName.NUMERIC)
          .setName("tenth")
          .setType(StandardSQLTypeName.NUMERIC)
          .setPrecision(12L)
          .setScale(9L)
          .build();
  private static final FieldList fieldList =
      FieldList.of(
          Field.of("first", StandardSQLTypeName.BOOL),
          Field.of("second", StandardSQLTypeName.INT64),
          Field.of("third", StandardSQLTypeName.FLOAT64),
          Field.of("fourth", StandardSQLTypeName.STRING),
          Field.of("fifth", StandardSQLTypeName.TIMESTAMP),
          Field.of("sixth", StandardSQLTypeName.BYTES),
          Field.of("seventh", StandardSQLTypeName.STRING),
          Field.newBuilder("eight", StandardSQLTypeName.STRING)
              .setMode(Field.Mode.REPEATED)
              .build(),
          Field.of(
              "ninth",
              StandardSQLTypeName.STRUCT,
              Field.of("first", StandardSQLTypeName.FLOAT64),
              Field.of("second", StandardSQLTypeName.TIMESTAMP)),
          tenthField,
          Field.of("eleventh", StandardSQLTypeName.BIGNUMERIC),
          Field.of("twelfth", LegacySQLTypeName.TIME),
          Field.of("thirteenth", LegacySQLTypeName.DATE));

  private static final Schema QUERY_SCHEMA = Schema.of(fieldList);

  private ResultSetMetaData resultSetMetaData;

  private ResultSetMetaData resultSetMetaDataNested;

  @BeforeEach
  public void setUp() throws SQLException {
    statement = mock(BigQueryStatement.class);
    Future<?>[] workerTasks = {mock(Future.class)};
    BigQueryJsonResultSet bigQueryJsonResultSet =
        BigQueryJsonResultSet.of(QUERY_SCHEMA, 1L, null, statement, workerTasks);
    // values for nested types
    resultSetMetaData = bigQueryJsonResultSet.getMetaData();

    // values for nested types
    Field fieldEight = fieldList.get("eight");
    // The schema for the nested result set should describe the elements of the array.
    Field elementField = fieldEight.toBuilder().setMode(Field.Mode.NULLABLE).build();
    FieldList nestedFieldList = FieldList.of(elementField);
    BigQueryFieldValueListWrapper bigQueryFieldValueListWrapperNested =
        BigQueryFieldValueListWrapper.getNestedFieldValueListWrapper(nestedFieldList, null);
    BigQueryJsonResultSet bigQueryJsonResultSetNested =
        BigQueryJsonResultSet.getNestedResultSet(
            Schema.of(nestedFieldList), bigQueryFieldValueListWrapperNested, -1, -1, false);
    resultSetMetaDataNested = bigQueryJsonResultSetNested.getMetaData();
  }

  @ParameterizedTest
  @MethodSource("columnMetadataProvider")
  public void testColumnMetadata(
      int columnIndex,
      int expectedSqlType,
      String expectedColumnTypeName,
      String expectedClassName,
      int expectedPrecision,
      int expectedScale)
      throws SQLException {
    assertThat(resultSetMetaData.getColumnType(columnIndex)).isEqualTo(expectedSqlType);
    assertThat(resultSetMetaData.getColumnTypeName(columnIndex)).isEqualTo(expectedColumnTypeName);
    assertThat(resultSetMetaData.getColumnClassName(columnIndex)).isEqualTo(expectedClassName);
    assertThat(resultSetMetaData.getPrecision(columnIndex)).isEqualTo(expectedPrecision);
    assertThat(resultSetMetaData.getScale(columnIndex)).isEqualTo(expectedScale);
  }

  private static Stream<Arguments> columnMetadataProvider() {
    return Stream.of(
        arguments(1, Types.BOOLEAN, "BOOL", "java.lang.Boolean", 1, 0),
        arguments(2, Types.BIGINT, "INT64", "java.lang.Long", 19, 0),
        arguments(3, Types.DOUBLE, "FLOAT64", "java.lang.Double", 15, 0),
        arguments(4, Types.NVARCHAR, "STRING", "java.lang.String", 0, 0),
        arguments(5, Types.TIMESTAMP, "TIMESTAMP", "java.sql.Timestamp", 26, 6),
        arguments(6, Types.VARBINARY, "BYTES", byte[].class.getName(), 0, 0),
        arguments(7, Types.NVARCHAR, "STRING", "java.lang.String", 0, 0),
        arguments(8, Types.ARRAY, "ARRAY", Array.class.getName(), 0, 0),
        arguments(9, Types.STRUCT, "STRUCT", "java.sql.Struct", 0, 0),
        arguments(10, Types.NUMERIC, "NUMERIC", "java.math.BigDecimal", 12, 9),
        arguments(11, Types.NUMERIC, "BIGNUMERIC", "java.math.BigDecimal", 77, 38),
        arguments(12, Types.TIME, "TIME", "java.sql.Time", 15, 6),
        arguments(13, Types.DATE, "DATE", "java.sql.Date", 10, 0));
  }

  @Test
  public void testResultSetMetadataProperties() throws SQLException {
    assertThat(resultSetMetaData).isNotNull();
    assertThat(resultSetMetaData.getColumnCount()).isEqualTo(13);
    assertThat(resultSetMetaData.isAutoIncrement(1)).isFalse();
    assertThat(resultSetMetaData.isSearchable(4)).isTrue();
    assertThat(resultSetMetaData.isCurrency(4)).isFalse();
    assertThat(resultSetMetaData.isReadOnly(4)).isFalse();
    assertThat(resultSetMetaData.isDefinitelyWritable(4)).isFalse();
    assertThat(resultSetMetaData.isWritable(4)).isTrue();
    assertThat(resultSetMetaData.isNullable(4)).isEqualTo(ResultSetMetaData.columnNullableUnknown);
  }

  @Test
  public void testSigned() throws SQLException {
    assertThat(resultSetMetaData.isSigned(4)).isFalse();
    assertThat(resultSetMetaData.isSigned(2)).isTrue();
  }

  @Test
  public void testCheckNameLabelCatalog() throws SQLException {
    assertThat(resultSetMetaData.getColumnLabel(1)).isEqualTo("first");
    assertThat(resultSetMetaData.getColumnName(10)).isEqualTo("tenth");
    assertThat(resultSetMetaData.getColumnName(10)).isEqualTo("tenth");
    assertThat(resultSetMetaData.getSchemaName(10)).isEqualTo("");
    assertThat(resultSetMetaData.getCatalogName(10)).isEqualTo("");
  }

  @Test
  public void testCheckCaseSensitive() throws SQLException {
    assertThat(resultSetMetaData.isCaseSensitive(2)).isFalse();
    assertThat(resultSetMetaData.isCaseSensitive(4)).isTrue();
  }

  @Test
  public void testScale() throws SQLException {
    assertThat(resultSetMetaData.getScale(1)).isEqualTo(0);
    assertThat(resultSetMetaData.getScale(2)).isEqualTo(0);
    assertThat(resultSetMetaData.getScale(3)).isEqualTo(0);
    assertThat(resultSetMetaData.getScale(4)).isEqualTo(0);
    assertThat(resultSetMetaData.getScale(5)).isEqualTo(6);
    assertThat(resultSetMetaData.getScale(6)).isEqualTo(0);
    assertThat(resultSetMetaData.getScale(7)).isEqualTo(0);
    assertThat(resultSetMetaData.getScale(8)).isEqualTo(0);
    assertThat(resultSetMetaData.getScale(9)).isEqualTo(0);
    assertThat(resultSetMetaData.getScale(10)).isEqualTo(9);
    assertThat(resultSetMetaData.getScale(11)).isEqualTo(38);
    assertThat(resultSetMetaData.getScale(12)).isEqualTo(6);
    assertThat(resultSetMetaData.getScale(13)).isEqualTo(0);
  }

  @Test
  public void testColumnDisplaySize() throws SQLException {
    assertThat(resultSetMetaData.getColumnDisplaySize(1)).isEqualTo(5);
    assertThat(resultSetMetaData.getColumnDisplaySize(13)).isEqualTo(10);
    assertThat(resultSetMetaData.getColumnDisplaySize(2)).isEqualTo(10);
    assertThat(resultSetMetaData.getColumnDisplaySize(3)).isEqualTo(14);
    assertThat(resultSetMetaData.getColumnDisplaySize(12)).isEqualTo(50);
    assertThat(resultSetMetaData.getColumnDisplaySize(5)).isEqualTo(26);
  }

  // Nested Types

  private static Stream<Arguments> timestampArrays() {
    Tuple<Field, FieldValue> json = arraySchemaAndValue(StandardSQLTypeName.TIMESTAMP, "1", "2");
    Tuple<Field, JsonStringArrayList<Long>> arrow =
        arrowArraySchemaAndValue(StandardSQLTypeName.TIMESTAMP, 1_000_000L, 2_000_000L);
    Field samples = json.x().toBuilder().setName("samples").build();
    Field dottedIndex = json.x().toBuilder().setName("İndex").build();
    Field value = json.x().toBuilder().setName("value").build();
    return Stream.of(
        arguments(new BigQueryJsonArray(samples, json.y()), "samples", 1),
        arguments(new BigQueryArrowArray(samples, arrow.y()), "samples", 1),
        arguments(new BigQueryJsonArray(dottedIndex, json.y()), "İndex", 1),
        arguments(new BigQueryArrowArray(dottedIndex, arrow.y()), "İndex", 1),
        arguments(new BigQueryJsonArray(value, json.y()), "value", 2),
        arguments(new BigQueryArrowArray(value, arrow.y()), "value", 2));
  }

  @ParameterizedTest
  @MethodSource("timestampArrays")
  void arrayResultSetMetadata(Array array, String sourceName, int expectedColumn)
      throws SQLException {
    try (ResultSet full = array.getResultSet();
        ResultSet slice = array.getResultSet(2, 1)) {
      assertTimestampArrayColumns(full, 1);
      assertTimestampArrayColumns(slice, 2);
      assertThat(full.findColumn(sourceName)).isEqualTo(expectedColumn);
    }
  }

  private static void assertTimestampArrayColumns(ResultSet rows, int index) throws SQLException {
    assertThat(rows.next()).isTrue();
    assertThat(rows.getLong(1)).isEqualTo(index);
    assertThat(rows.getTimestamp(2)).isEqualTo(new Timestamp(index * 1000L));
    ResultSetMetaData metadata = rows.getMetaData();
    assertThat(metadata.getColumnCount()).isEqualTo(2);
    assertThat(metadata.getColumnClassName(1)).isEqualTo(rows.getObject(1).getClass().getName());
    assertThat(metadata.getColumnName(1)).isEqualTo("INDEX");
    assertThat(metadata.getColumnType(1)).isEqualTo(Types.BIGINT);
    assertThat(metadata.getColumnTypeName(1)).isEqualTo("INT64");
    assertThat(metadata.getColumnClassName(2)).isEqualTo(rows.getObject(2).getClass().getName());
    assertThat(metadata.getColumnName(2)).isEqualTo("VALUE");
    assertThat(metadata.getColumnType(2)).isEqualTo(Types.TIMESTAMP);
    assertThat(metadata.getColumnTypeName(2)).isEqualTo("TIMESTAMP");
    assertThat(rows.findColumn(metadata.getColumnLabel(1))).isEqualTo(1);
    assertThat(rows.findColumn(metadata.getColumnLabel(2))).isEqualTo(2);
  }

  private static Stream<Array> emptyDecimalArrays() {
    Field field = tenthField.toBuilder().setMode(Field.Mode.REPEATED).build();
    return Stream.of(
        new BigQueryJsonArray(field, arraySchemaAndValue(StandardSQLTypeName.NUMERIC).y()),
        new BigQueryJsonArray(field, null),
        new BigQueryArrowArray(field, new JsonStringArrayList<>()),
        new BigQueryArrowArray(field, null));
  }

  @ParameterizedTest
  @MethodSource("emptyDecimalArrays")
  void emptyArrayRetainsElementPrecisionAndScale(Array array) throws SQLException {
    try (ResultSet rows = array.getResultSet()) {
      ResultSetMetaData metadata = rows.getMetaData();
      assertThat(metadata.getColumnCount()).isEqualTo(2);
      assertThat(metadata.getColumnType(2)).isEqualTo(Types.NUMERIC);
      assertThat(metadata.getPrecision(2)).isEqualTo(12);
      assertThat(metadata.getScale(2)).isEqualTo(9);
      assertThat(rows.next()).isFalse();
    }
  }

  @Test
  public void testResultSetMetaDataNestedColType() throws SQLException {
    assertThat(resultSetMetaDataNested).isNotNull();
    assertThat(resultSetMetaDataNested.getColumnType(2)).isEqualTo(Types.NVARCHAR);
    assertThat(resultSetMetaDataNested.getColumnClassName(2)).isEqualTo("java.lang.String");
  }

  @Test
  public void testNestedresultSetMetaDataNestedProperties() throws SQLException {
    assertThat(resultSetMetaDataNested.getColumnCount()).isEqualTo(2);
    assertThat(resultSetMetaDataNested.isAutoIncrement(2)).isFalse();
    assertThat(resultSetMetaDataNested.isSearchable(2)).isTrue();
    assertThat(resultSetMetaDataNested.isCurrency(2)).isFalse();
    assertThat(resultSetMetaDataNested.isReadOnly(2)).isFalse();
    assertThat(resultSetMetaDataNested.isDefinitelyWritable(2)).isFalse();
    assertThat(resultSetMetaDataNested.isWritable(2)).isTrue();
    assertThat(resultSetMetaDataNested.isNullable(2)).isEqualTo(ResultSetMetaData.columnNullable);
  }

  @Test
  public void testNestedPrecision() throws SQLException {
    assertThat(resultSetMetaDataNested.getPrecision(2))
        .isEqualTo(0); // schema doesn't have this info, should be defaulted to 0
  }

  @Test
  public void testNestedSigned() throws SQLException {
    assertThat(resultSetMetaDataNested.isSigned(2)).isFalse();
  }

  @Test
  public void testNestedCheckNameLabelCatalog() throws SQLException {
    assertThat(resultSetMetaDataNested.getColumnLabel(2)).isEqualTo("VALUE");
    assertThat(resultSetMetaDataNested.getColumnName(2)).isEqualTo("VALUE");
    assertThat(resultSetMetaDataNested.getSchemaName(2)).isEqualTo("");
    assertThat(resultSetMetaDataNested.getCatalogName(2)).isEqualTo("");
  }

  @Test
  public void testNestedCheckCaseSensitive() throws SQLException {
    assertThat(resultSetMetaDataNested.isCaseSensitive(2)).isTrue();
  }

  @Test
  public void testNestedScale() throws SQLException {
    assertThat(resultSetMetaDataNested.getScale(2)).isEqualTo(0L);
  }

  @Test
  public void testNestedColumnDisplaySize() throws SQLException {
    assertThat(resultSetMetaDataNested.getColumnDisplaySize(2)).isEqualTo(50);
  }

  @Test
  public void testWrapperMethods() throws SQLException {
    assertThat(resultSetMetaData.isWrapperFor(ResultSetMetaData.class)).isTrue();
    assertThat(resultSetMetaData.isWrapperFor(BigQueryResultSetMetadata.class)).isTrue();
    assertThat(resultSetMetaData.isWrapperFor(java.sql.Connection.class)).isFalse();
    assertThat(resultSetMetaData.isWrapperFor(null)).isFalse();

    Object unwrappedMeta = resultSetMetaData.unwrap(ResultSetMetaData.class);
    assertThat(unwrappedMeta).isNotSameInstanceAs(resultSetMetaData);
    assertThat(unwrappedMeta).isInstanceOf(BigQueryResultSetMetadata.class);

    Object unwrappedImpl = resultSetMetaData.unwrap(BigQueryResultSetMetadata.class);
    assertThat(unwrappedImpl).isNotSameInstanceAs(resultSetMetaData);
    assertThat(unwrappedImpl).isInstanceOf(BigQueryResultSetMetadata.class);

    BigQueryResultSetMetadata bqMetaData =
        resultSetMetaData.unwrap(BigQueryResultSetMetadata.class);
    assertThat(bqMetaData.getField(1)).isEqualTo(fieldList.get(0));
    assertThat(bqMetaData.getField(8).getMode()).isEqualTo(Field.Mode.REPEATED);
    assertThrows(SQLException.class, () -> bqMetaData.getField(0));
    assertThrows(SQLException.class, () -> bqMetaData.getField(fieldList.size() + 1));

    BigQueryJdbcException e =
        assertThrows(
            BigQueryJdbcException.class, () -> resultSetMetaData.unwrap(java.sql.Connection.class));
    assertThat((Throwable) e).hasMessageThat().contains("Cannot unwrap to java.sql.Connection");
  }

  @ParameterizedTest
  @EnumSource(StandardSQLTypeName.class)
  public void testIsSearchableForAllTypes(StandardSQLTypeName type) throws SQLException {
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
    FieldList schemaFields = FieldList.of(field);
    BigQueryJsonResultSet resultSet =
        BigQueryJsonResultSet.of(
            Schema.of(schemaFields), 1L, null, statement, new Future<?>[] {mock(Future.class)});
    ResultSetMetaData metaData = resultSet.getMetaData();
    assertThat(metaData.isSearchable(1)).isTrue();
  }

  @Test
  public void testTimestampPicosecondsMetadata_whenEnabled() throws SQLException {
    Field picosTimestampField =
        Field.newBuilder("picosTs", StandardSQLTypeName.TIMESTAMP)
            .setTimestampPrecision(12L)
            .build();
    Schema schema = Schema.of(FieldList.of(picosTimestampField));
    when(statement.isEnableTimestampPicos()).thenReturn(true);
    BigQueryJsonResultSet jsonRs =
        BigQueryJsonResultSet.of(schema, 1L, null, statement, (Future<?>[]) null);
    ResultSetMetaData metadata = jsonRs.getMetaData();

    assertThat(metadata.getColumnType(1)).isEqualTo(Types.VARCHAR);
    assertThat(metadata.getColumnTypeName(1))
        .isEqualTo(BigQueryTemporalUtility.TIMESTAMP_PICOSECONDS_TYPE_NAME);
    assertThat(metadata.getColumnClassName(1)).isEqualTo(String.class.getName());
    assertThat(metadata.getColumnDisplaySize(1)).isEqualTo(32);
    assertThat(metadata.getPrecision(1)).isEqualTo(32);
    assertThat(metadata.getScale(1)).isEqualTo(12);
  }

  @Test
  public void testTimestampPicosecondsMetadata_whenDisabled() throws SQLException {
    Field picosTimestampField =
        Field.newBuilder("picosTs", StandardSQLTypeName.TIMESTAMP)
            .setTimestampPrecision(12L)
            .build();
    Schema schema = Schema.of(FieldList.of(picosTimestampField));
    when(statement.isEnableTimestampPicos()).thenReturn(false);
    BigQueryJsonResultSet jsonRs =
        BigQueryJsonResultSet.of(schema, 1L, null, statement, (Future<?>[]) null);
    ResultSetMetaData metadata = jsonRs.getMetaData();

    assertThat(metadata.getColumnType(1)).isEqualTo(Types.TIMESTAMP);
    assertThat(metadata.getColumnTypeName(1)).isEqualTo("TIMESTAMP");
    assertThat(metadata.getColumnClassName(1)).isEqualTo(Timestamp.class.getName());
    assertThat(metadata.getColumnDisplaySize(1)).isEqualTo(26);
    assertThat(metadata.getPrecision(1)).isEqualTo(26);
    assertThat(metadata.getScale(1)).isEqualTo(6);
  }

  @Test
  public void testRepeatedTimestampPicosecondsMetadata_remainsArray() throws SQLException {
    Field repeatedPicosTimestampField =
        Field.newBuilder("picosArray", StandardSQLTypeName.TIMESTAMP)
            .setMode(Field.Mode.REPEATED)
            .setTimestampPrecision(12L)
            .build();
    Schema schema = Schema.of(FieldList.of(repeatedPicosTimestampField));
    when(statement.isEnableTimestampPicos()).thenReturn(true);
    BigQueryJsonResultSet jsonRs =
        BigQueryJsonResultSet.of(schema, 1L, null, statement, (Future<?>[]) null);
    ResultSetMetaData metadata = jsonRs.getMetaData();

    assertThat(metadata.getColumnType(1)).isEqualTo(Types.ARRAY);
    assertThat(metadata.getColumnTypeName(1)).isEqualTo("ARRAY");
    assertThat(metadata.getColumnClassName(1)).isEqualTo(Array.class.getName());
  }

  @Test
  public void testStandardTimestampMetadata_whenPicosEnabled() throws SQLException {
    Field standardTimestampField =
        Field.newBuilder("standardTs", StandardSQLTypeName.TIMESTAMP)
            .setTimestampPrecision(6L)
            .build();
    Schema schema = Schema.of(FieldList.of(standardTimestampField));
    when(statement.isEnableTimestampPicos()).thenReturn(true);
    BigQueryJsonResultSet jsonRs =
        BigQueryJsonResultSet.of(schema, 1L, null, statement, (Future<?>[]) null);
    ResultSetMetaData metadata = jsonRs.getMetaData();

    assertThat(metadata.getColumnType(1)).isEqualTo(Types.TIMESTAMP);
    assertThat(metadata.getColumnTypeName(1)).isEqualTo("TIMESTAMP");
    assertThat(metadata.getColumnClassName(1)).isEqualTo(Timestamp.class.getName());
    assertThat(metadata.getColumnDisplaySize(1)).isEqualTo(26);
    assertThat(metadata.getPrecision(1)).isEqualTo(26);
    assertThat(metadata.getScale(1)).isEqualTo(6);
  }
}

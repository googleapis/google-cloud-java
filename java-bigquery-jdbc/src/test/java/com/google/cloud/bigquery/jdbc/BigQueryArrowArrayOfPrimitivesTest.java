/*
 * Copyright 2023 Google LLC
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.google.cloud.bigquery.jdbc;

import static com.google.cloud.bigquery.StandardSQLTypeName.BIGNUMERIC;
import static com.google.cloud.bigquery.StandardSQLTypeName.BOOL;
import static com.google.cloud.bigquery.StandardSQLTypeName.BYTES;
import static com.google.cloud.bigquery.StandardSQLTypeName.DATE;
import static com.google.cloud.bigquery.StandardSQLTypeName.DATETIME;
import static com.google.cloud.bigquery.StandardSQLTypeName.FLOAT64;
import static com.google.cloud.bigquery.StandardSQLTypeName.GEOGRAPHY;
import static com.google.cloud.bigquery.StandardSQLTypeName.INT64;
import static com.google.cloud.bigquery.StandardSQLTypeName.NUMERIC;
import static com.google.cloud.bigquery.StandardSQLTypeName.STRING;
import static com.google.cloud.bigquery.StandardSQLTypeName.TIME;
import static com.google.cloud.bigquery.StandardSQLTypeName.TIMESTAMP;
import static com.google.cloud.bigquery.jdbc.BigQueryErrorMessage.CUSTOMER_TYPE_MAPPING_NOT_SUPPORTED;
import static com.google.cloud.bigquery.jdbc.BigQueryErrorMessage.INVALID_ARRAY;
import static com.google.cloud.bigquery.jdbc.utils.TestUtilities.arrowArraySchemaAndValue;
import static com.google.cloud.bigquery.jdbc.utils.TestUtilities.nestedResultSetToColumnLists;
import static com.google.common.truth.Truth.assertThat;
import static java.lang.Boolean.FALSE;
import static java.lang.Boolean.TRUE;
import static java.time.Month.MARCH;
import static java.util.Arrays.copyOfRange;
import static java.util.Collections.emptyMap;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.google.cloud.Tuple;
import com.google.cloud.bigquery.Field;
import com.google.cloud.bigquery.StandardSQLTypeName;
import com.google.cloud.bigquery.jdbc.rules.TimeZoneRule;
import java.math.BigDecimal;
import java.sql.Array;
import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLFeatureNotSupportedException;
import java.sql.Time;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;
import org.apache.arrow.vector.util.JsonStringArrayList;
import org.apache.arrow.vector.util.Text;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

public class BigQueryArrowArrayOfPrimitivesTest {

  @RegisterExtension public static final TimeZoneRule timeZoneRule = new TimeZoneRule("UTC");

  public static Collection<Object[]> data() {
    timeZoneRule.enforce();
    LocalDateTime aTimeStamp = LocalDateTime.of(2023, MARCH, 30, 11, 14, 19, 820227000);
    LocalDate aDate = LocalDate.of(2023, MARCH, 30);
    LocalTime aTime = LocalTime.of(11, 14, 19, 820227000);
    return Arrays.asList(
        new Object[][] {
          {
            INT64,
            arrowArraySchemaAndValue(INT64, 10L, 20L, 30L, 40L),
            new Long[] {10L, 20L, 30L, 40L},
            Types.BIGINT
          },
          {
            BOOL,
            arrowArraySchemaAndValue(BOOL, TRUE, FALSE, FALSE, TRUE),
            new Boolean[] {true, false, false, true},
            Types.BOOLEAN
          },
          {
            FLOAT64,
            arrowArraySchemaAndValue(
                FLOAT64,
                Double.valueOf("11.2"),
                Double.valueOf("33.4"),
                Double.valueOf("55.6"),
                Double.valueOf("77.8")),
            new Double[] {11.2, 33.4, 55.6, 77.8},
            Types.DOUBLE
          },
          {
            NUMERIC,
            arrowArraySchemaAndValue(
                NUMERIC,
                new BigDecimal("11.2657"),
                new BigDecimal("33.4657"),
                new BigDecimal("55.6657"),
                new BigDecimal("77.8657")),
            new BigDecimal[] {
              new BigDecimal("11.2657"),
              new BigDecimal("33.4657"),
              new BigDecimal("55.6657"),
              new BigDecimal("77.8657")
            },
            Types.NUMERIC
          },
          {
            BIGNUMERIC,
            arrowArraySchemaAndValue(
                BIGNUMERIC,
                new BigDecimal("11.2657"),
                new BigDecimal("33.4657"),
                new BigDecimal("55.6657"),
                new BigDecimal("77.8657")),
            new BigDecimal[] {
              new BigDecimal("11.2657"),
              new BigDecimal("33.4657"),
              new BigDecimal("55.6657"),
              new BigDecimal("77.8657")
            },
            Types.NUMERIC
          },
          {
            STRING,
            arrowArraySchemaAndValue(
                STRING, new Text("one"), new Text("two"), new Text("three"), new Text("four")),
            new String[] {"one", "two", "three", "four"},
            Types.NVARCHAR
          },
          {
            TIMESTAMP,
            arrowArraySchemaAndValue(
                TIMESTAMP,
                Long.valueOf("1680174859820227"),
                Long.valueOf("1680261259820227"),
                Long.valueOf("1680347659820227"),
                Long.valueOf("1680434059820227")),
            new Timestamp[] {
              Timestamp.valueOf(aTimeStamp), // 2023-03-30 16:44:19.82
              Timestamp.valueOf(aTimeStamp.plusDays(1)),
              Timestamp.valueOf(aTimeStamp.plusDays(2)),
              Timestamp.valueOf(aTimeStamp.plusDays(3))
            },
            Types.TIMESTAMP
          },
          {
            DATE,
            arrowArraySchemaAndValue(DATE, 19446, 19447, 19448, 19449),
            new Date[] {
              Date.valueOf(aDate),
              Date.valueOf(aDate.plusDays(1)),
              Date.valueOf(aDate.plusDays(2)),
              Date.valueOf(aDate.plusDays(3))
            },
            Types.DATE
          },
          {
            TIME,
            arrowArraySchemaAndValue(
                TIME,
                Long.valueOf("40459820227"), // 11:14:19.820227
                Long.valueOf("40460820227"),
                Long.valueOf("40461820227"),
                Long.valueOf("40462820227")),
            new Time[] {
              new Time(TimeUnit.NANOSECONDS.toMillis(aTime.toNanoOfDay())),
              new Time(TimeUnit.NANOSECONDS.toMillis(aTime.plusSeconds(1).toNanoOfDay())),
              new Time(TimeUnit.NANOSECONDS.toMillis(aTime.plusSeconds(2).toNanoOfDay())),
              new Time(TimeUnit.NANOSECONDS.toMillis(aTime.plusSeconds(3).toNanoOfDay()))
            },
            Types.TIME
          },
          {
            DATETIME,
            arrowArraySchemaAndValue(
                DATETIME,
                LocalDateTime.parse("2023-03-30T11:14:19.820227"),
                LocalDateTime.parse("2023-03-30T11:15:19.820227"),
                LocalDateTime.parse("2023-03-30T11:16:19.820227"),
                LocalDateTime.parse("2023-03-30T11:17:19.820227")),
            new Timestamp[] {
              Timestamp.valueOf(LocalDateTime.parse("2023-03-30T11:14:19.820227")),
              Timestamp.valueOf(LocalDateTime.parse("2023-03-30T11:15:19.820227")),
              Timestamp.valueOf(LocalDateTime.parse("2023-03-30T11:16:19.820227")),
              Timestamp.valueOf(LocalDateTime.parse("2023-03-30T11:17:19.820227"))
            },
            Types.TIMESTAMP
          },
          {
            GEOGRAPHY,
            arrowArraySchemaAndValue(
                GEOGRAPHY,
                new Text("POINT(-122 47)"),
                new Text("POINT(-122 48)"),
                new Text("POINT(-121 47)"),
                new Text("POINT(-123 48)")),
            new String[] {"POINT(-122 47)", "POINT(-122 48)", "POINT(-121 47)", "POINT(-123 48)"},
            Types.OTHER
          },
          {
            BYTES,
            arrowArraySchemaAndValue(
                BYTES,
                Stream.of("one", "two", "three", "four")
                    .map(String::getBytes)
                    .toArray(byte[][]::new)), // array of bytes array
            new byte[][] {
              "one".getBytes(), "two".getBytes(), "three".getBytes(), "four".getBytes()
            },
            Types.VARBINARY
          }
        });
  }

  @ParameterizedTest(name = "{index}: primitive array of {0}")
  @MethodSource("data")
  public void getArray(
      StandardSQLTypeName currentType,
      Tuple<Field, JsonStringArrayList<?>> schemaAndValue,
      Object[] expected,
      int javaSqlTypeCode)
      throws SQLException {
    Array array = new BigQueryArrowArray(schemaAndValue.x(), schemaAndValue.y());
    assertThat(array.getArray()).isEqualTo(expected);
  }

  @ParameterizedTest(name = "{index}: primitive array of {0}")
  @MethodSource("data")
  public void getSlicedArray(
      StandardSQLTypeName currentType,
      Tuple<Field, JsonStringArrayList<?>> schemaAndValue,
      Object[] expected,
      int javaSqlTypeCode)
      throws SQLException {
    Array array = new BigQueryArrowArray(schemaAndValue.x(), schemaAndValue.y());
    int fromIndex = 1;
    int toIndexExclusive = 3;
    Object[] expectedSlicedArray =
        copyOfRange(expected, fromIndex, toIndexExclusive); // copying index(1,2)

    // the first element is at index 1
    assertThat(array.getArray(fromIndex + 1, 2)).isEqualTo(expectedSlicedArray);
  }

  @ParameterizedTest(name = "{index}: primitive array of {0}")
  @MethodSource("data")
  public void getSlicedArrayWhenCountIsGreaterThanOriginalArrayLength(
      StandardSQLTypeName currentType,
      Tuple<Field, JsonStringArrayList<?>> schemaAndValue,
      Object[] expected,
      int javaSqlTypeCode) {
    Array array = new BigQueryArrowArray(schemaAndValue.x(), schemaAndValue.y());
    IllegalArgumentException illegalArgumentException =
        assertThrows(IllegalArgumentException.class, () -> array.getArray(2, 10));
    assertThat(illegalArgumentException.getMessage())
        .isEqualTo("The array index is out of range: 12, number of elements: 4.");
  }

  @ParameterizedTest(name = "{index}: primitive array of {0}")
  @MethodSource("data")
  public void getResultSet(
      StandardSQLTypeName currentType,
      Tuple<Field, JsonStringArrayList<?>> schemaAndValue,
      Object[] expected,
      int javaSqlTypeCode)
      throws SQLException {
    Array array = new BigQueryArrowArray(schemaAndValue.x(), schemaAndValue.y());
    ResultSet resultSet = array.getResultSet();
    Tuple<ArrayList<Object>, ArrayList<Object>> indexAndValues =
        nestedResultSetToColumnLists(resultSet);
    ArrayList<Object> indexList = indexAndValues.x();
    ArrayList<Object> columnValues = indexAndValues.y();

    assertThat(indexList.toArray()).isEqualTo(new Object[] {1, 2, 3, 4});
    assertThat(columnValues.toArray()).isEqualTo(expected);
  }

  @ParameterizedTest(name = "{index}: primitive array of {0}")
  @MethodSource("data")
  public void getSlicedResultSet(
      StandardSQLTypeName currentType,
      Tuple<Field, JsonStringArrayList<?>> schemaAndValue,
      Object[] expected,
      int javaSqlTypeCode)
      throws SQLException {
    Array array = new BigQueryArrowArray(schemaAndValue.x(), schemaAndValue.y());
    int fromIndex = 1;
    int toIndexExclusive = 3;
    Object[] expectedSlicedArray =
        copyOfRange(expected, fromIndex, toIndexExclusive); // copying index(1,2)

    // the first element is at index 1
    ResultSet resultSet = array.getResultSet(fromIndex + 1, 2);

    Tuple<ArrayList<Object>, ArrayList<Object>> indexAndValues =
        nestedResultSetToColumnLists(resultSet);
    ArrayList<Object> indexList = indexAndValues.x();
    ArrayList<Object> columnValues = indexAndValues.y();

    assertThat(indexList.toArray()).isEqualTo(new Object[] {2, 3});
    assertThat(columnValues.toArray()).isEqualTo(expectedSlicedArray);
  }

  @ParameterizedTest(name = "{index}: primitive array of {0}")
  @MethodSource("data")
  public void getSlicedResultSetWhenCountIsGreaterThanOriginalArrayLength(
      StandardSQLTypeName currentType,
      Tuple<Field, JsonStringArrayList<?>> schemaAndValue,
      Object[] expected,
      int javaSqlTypeCode) {
    Array array = new BigQueryArrowArray(schemaAndValue.x(), schemaAndValue.y());
    IllegalArgumentException illegalArgumentException =
        assertThrows(IllegalArgumentException.class, () -> array.getResultSet(2, 10));
    assertThat(illegalArgumentException.getMessage())
        .isEqualTo("The array index is out of range: 12, number of elements: 4.");
  }

  @ParameterizedTest(name = "{index}: primitive array of {0}")
  @MethodSource("data")
  public void getBaseTypeName(
      StandardSQLTypeName currentType,
      Tuple<Field, JsonStringArrayList<?>> schemaAndValue,
      Object[] expected,
      int javaSqlTypeCode)
      throws SQLException {
    Array array = new BigQueryArrowArray(schemaAndValue.x(), schemaAndValue.y());
    assertThat(array.getBaseTypeName()).isEqualTo(currentType.name());
  }

  @ParameterizedTest(name = "{index}: primitive array of {0}")
  @MethodSource("data")
  public void getBaseType(
      StandardSQLTypeName currentType,
      Tuple<Field, JsonStringArrayList<?>> schemaAndValue,
      Object[] expected,
      int javaSqlTypeCode)
      throws SQLException {
    Array array = new BigQueryArrowArray(schemaAndValue.x(), schemaAndValue.y());
    assertThat(array.getBaseType()).isEqualTo(javaSqlTypeCode);
  }

  @ParameterizedTest(name = "{index}: primitive array of {0}")
  @MethodSource("data")
  public void free(
      StandardSQLTypeName currentType,
      Tuple<Field, JsonStringArrayList<?>> schemaAndValue,
      Object[] expected,
      int javaSqlTypeCode)
      throws SQLException {
    Array array = new BigQueryArrowArray(schemaAndValue.x(), schemaAndValue.y());
    array.free();

    ensureArrayIsInvalid(() -> array.getArray());
    ensureArrayIsInvalid(() -> array.getArray(1, 2));
    ensureArrayIsInvalid(() -> array.getResultSet());
    ensureArrayIsInvalid(() -> array.getResultSet(1, 2));
    ensureArrayIsInvalid(() -> array.getBaseTypeName());
    ensureArrayIsInvalid(() -> array.getBaseType());
  }

  @ParameterizedTest(name = "{index}: primitive array of {0}")
  @MethodSource("data")
  public void getArrayWithCustomTypeMappingsIsNotSupported(
      StandardSQLTypeName currentType,
      Tuple<Field, JsonStringArrayList<?>> schemaAndValue,
      Object[] expected,
      int javaSqlTypeCode) {
    Array array = new BigQueryArrowArray(schemaAndValue.x(), schemaAndValue.y());
    Exception exception1 =
        assertThrows(SQLFeatureNotSupportedException.class, () -> array.getArray(emptyMap()));
    Exception exception2 =
        assertThrows(SQLFeatureNotSupportedException.class, () -> array.getArray(1, 2, emptyMap()));
    assertThat(exception1.getMessage()).isEqualTo(CUSTOMER_TYPE_MAPPING_NOT_SUPPORTED);
    assertThat(exception2.getMessage()).isEqualTo(CUSTOMER_TYPE_MAPPING_NOT_SUPPORTED);
  }

  @ParameterizedTest(name = "{index}: primitive array of {0}")
  @MethodSource("data")
  public void getResultSetWithCustomTypeMappingsIsNotSupported(
      StandardSQLTypeName currentType,
      Tuple<Field, JsonStringArrayList<?>> schemaAndValue,
      Object[] expected,
      int javaSqlTypeCode) {
    Array array = new BigQueryArrowArray(schemaAndValue.x(), schemaAndValue.y());
    Exception exception1 =
        assertThrows(SQLFeatureNotSupportedException.class, () -> array.getResultSet(emptyMap()));
    Exception exception2 =
        assertThrows(
            SQLFeatureNotSupportedException.class, () -> array.getResultSet(1, 2, emptyMap()));
    assertThat(exception1.getMessage()).isEqualTo(CUSTOMER_TYPE_MAPPING_NOT_SUPPORTED);
    assertThat(exception2.getMessage()).isEqualTo(CUSTOMER_TYPE_MAPPING_NOT_SUPPORTED);
  }

  private void ensureArrayIsInvalid(Executable block) {
    Exception exception = assertThrows(IllegalStateException.class, block);
    assertThat(exception.getMessage()).isEqualTo(INVALID_ARRAY);
  }

  @Test
  public void testArrowArrayTimestampPicosEnabled() throws SQLException {
    Field field =
        Field.newBuilder("picosArray", StandardSQLTypeName.TIMESTAMP)
            .setMode(Field.Mode.REPEATED)
            .setTimestampPrecision(12L)
            .build();
    JsonStringArrayList<Text> values = new JsonStringArrayList<>();
    values.add(new Text("2026-04-08T10:00:00.123456789123Z"));
    values.add(new Text("2026-04-08T11:00:00.987654321012Z"));

    BigQueryArrowArray array =
        new BigQueryArrowArray(
            field, values, true, BigQueryJdbcResultSetLogger.getLogger(BigQueryArrowArray.class));

    assertThat(array.getBaseTypeName()).isEqualTo("TIMESTAMP");
    assertThat(array.getBaseType()).isEqualTo(Types.TIMESTAMP);

    Object result = array.getArray();
    assertThat(result).isInstanceOf(String[].class);
    assertThat((String[]) result)
        .asList()
        .containsExactly("2026-04-08 10:00:00.123456789123", "2026-04-08 11:00:00.987654321012")
        .inOrder();

    ResultSet rs = array.getResultSet();
    assertThat(rs.getMetaData().getColumnType(2)).isEqualTo(Types.VARCHAR);
    assertThat(rs.getMetaData().getScale(2)).isEqualTo(12);
    assertThat(rs.next()).isTrue();
    assertThat(rs.getInt(1)).isEqualTo(1);
    assertThat(rs.getString(2)).isEqualTo("2026-04-08 10:00:00.123456789123");
    assertThat(rs.getObject(2)).isEqualTo("2026-04-08 10:00:00.123456789123");

    assertThat(rs.next()).isTrue();
    assertThat(rs.getInt(1)).isEqualTo(2);
    assertThat(rs.getString(2)).isEqualTo("2026-04-08 11:00:00.987654321012");
    assertThat(rs.getObject(2)).isEqualTo("2026-04-08 11:00:00.987654321012");
  }

  @Test
  public void testArrowArrayTimestampPicosDisabled() throws SQLException {
    Field field =
        Field.newBuilder("picosArray", StandardSQLTypeName.TIMESTAMP)
            .setMode(Field.Mode.REPEATED)
            .setTimestampPrecision(12L)
            .build();
    JsonStringArrayList<Text> values = new JsonStringArrayList<>();
    values.add(new Text("2026-04-08T10:00:00.123456789123Z"));

    BigQueryArrowArray array =
        new BigQueryArrowArray(
            field, values, false, BigQueryJdbcResultSetLogger.getLogger(BigQueryArrowArray.class));

    Object result = array.getArray();
    assertThat(result).isInstanceOf(Timestamp[].class);
    Timestamp expectedTs = Timestamp.valueOf("2026-04-08 10:00:00.123456789");
    assertThat((Timestamp[]) result).asList().containsExactly(expectedTs);

    ResultSet rs = array.getResultSet();
    assertThat(rs.next()).isTrue();
    assertThat(rs.getString(2)).isEqualTo("2026-04-08 10:00:00.123456");
    assertThat(rs.getObject(2)).isEqualTo(expectedTs);
  }

  @Test
  public void testArrowArrayTimePreservesMicroseconds() throws SQLException {
    long t1Micros = (14L * 3600 + 30L * 60) * 1_000_000L + 123_456L;
    long t2Micros = (23L * 3600 + 59L * 60 + 59L) * 1_000_000L + 999_999L;
    long t3Micros = 3600L * 1_000_000L; // 01:00:00
    Tuple<Field, JsonStringArrayList<Object>> schemaAndValue =
        arrowArraySchemaAndValue(TIME, t1Micros, t2Micros, t3Micros);
    BigQueryArrowArray array = new BigQueryArrowArray(schemaAndValue.x(), schemaAndValue.y());

    assertThat(array.toString()).isEqualTo("[14:30:00.123456, 23:59:59.999999, 01:00:00]");

    try (ResultSet rs = array.getResultSet()) {
      assertThat(rs.next()).isTrue();
      assertThat(rs.getString(2)).isEqualTo("14:30:00.123456");
      assertThat(rs.getObject(2, LocalTime.class)).isEqualTo(LocalTime.of(14, 30, 0, 123_456_000));

      assertThat(rs.next()).isTrue();
      assertThat(rs.getString(2)).isEqualTo("23:59:59.999999");
      assertThat(rs.getObject(2, LocalTime.class)).isEqualTo(LocalTime.of(23, 59, 59, 999_999_000));

      assertThat(rs.next()).isTrue();
      assertThat(rs.getString(2)).isEqualTo("01:00:00");
      assertThat(rs.getObject(2, LocalTime.class)).isEqualTo(LocalTime.of(1, 0, 0));
    }
  }
}

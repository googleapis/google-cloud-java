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

import com.google.cloud.bigquery.Field;
import com.google.cloud.bigquery.FieldList;
import com.google.cloud.bigquery.StandardSQLTypeName;
import com.google.cloud.bigquery.exception.BigQueryJdbcException;
import com.google.cloud.bigquery.jdbc.WriteApiProtoEncoder.PreparedSchema;
import com.google.cloud.bigquery.storage.v1.BigDecimalByteStringEncoder;
import com.google.cloud.bigquery.storage.v1.BigQuerySchemaUtil;
import com.google.cloud.bigquery.storage.v1.CivilTimeEncoder;
import com.google.cloud.bigquery.storage.v1.TableFieldSchema;
import com.google.cloud.bigquery.storage.v1.TableSchema;
import com.google.gson.JsonObject;
import com.google.protobuf.ByteString;
import com.google.protobuf.DynamicMessage;
import com.google.protobuf.Int64Value;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Date;
import java.sql.Time;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.ResourceLock;
import org.junit.jupiter.api.parallel.Resources;

public class WriteApiProtoEncoderTest {

  private static BigQueryJdbcParameter param(Object value, StandardSQLTypeName sqlType) {
    BigQueryJdbcParameter p = new BigQueryJdbcParameter();
    p.setValue(value);
    p.bindType(value == null ? Object.class : value.getClass(), sqlType);
    return p;
  }

  static TableFieldSchema field(String name, TableFieldSchema.Type type) {
    return TableFieldSchema.newBuilder()
        .setName(name)
        .setType(type)
        .setMode(TableFieldSchema.Mode.NULLABLE)
        .build();
  }

  static PreparedSchema singleIntPreparedSchema(String name) {
    return WriteApiProtoEncoder.prepareSchema(
        TableSchema.newBuilder().addFields(field(name, TableFieldSchema.Type.INT64)).build(),
        FieldList.of(Field.of(name, StandardSQLTypeName.INT64)));
  }

  @Test
  public void testEncodeRow_allSupportedScalarTypesAndReorderedColumns() throws Exception {
    TableSchema streamSchema =
        TableSchema.newBuilder()
            .addFields(field("c_bool", TableFieldSchema.Type.BOOL))
            .addFields(field("c-str-é", TableFieldSchema.Type.STRING))
            .addFields(field("c_bytes", TableFieldSchema.Type.BYTES))
            .addFields(field("c_int", TableFieldSchema.Type.INT64))
            .addFields(field("c_flt", TableFieldSchema.Type.DOUBLE))
            .addFields(
                field("c_num", TableFieldSchema.Type.NUMERIC).toBuilder()
                    .setPrecision(10)
                    .setScale(2)
                    .build())
            .addFields(field("c_bignum", TableFieldSchema.Type.BIGNUMERIC))
            .addFields(field("c_date", TableFieldSchema.Type.DATE))
            .addFields(field("c_time", TableFieldSchema.Type.TIME))
            .addFields(field("c_dt", TableFieldSchema.Type.DATETIME))
            .addFields(field("c_ts6", TableFieldSchema.Type.TIMESTAMP))
            .addFields(
                field("c_ts12", TableFieldSchema.Type.TIMESTAMP).toBuilder()
                    .setTimestampPrecision(Int64Value.of(12L))
                    .build())
            .addFields(field("c_json", TableFieldSchema.Type.JSON))
            .addFields(field("c_geo", TableFieldSchema.Type.GEOGRAPHY))
            .addFields(field("c_iv", TableFieldSchema.Type.INTERVAL))
            .addFields(field("c_null", TableFieldSchema.Type.STRING))
            .build();
    // Reorder c-str-é ahead of c_bool to verify 1-to-1 alignment.
    FieldList insertFields =
        FieldList.of(
            Field.of("c-str-é", StandardSQLTypeName.STRING),
            Field.of("c_bool", StandardSQLTypeName.BOOL),
            Field.of("c_bytes", StandardSQLTypeName.BYTES),
            Field.of("c_int", StandardSQLTypeName.INT64),
            Field.of("c_flt", StandardSQLTypeName.FLOAT64),
            Field.of("c_num", StandardSQLTypeName.NUMERIC),
            Field.of("c_bignum", StandardSQLTypeName.BIGNUMERIC),
            Field.of("c_date", StandardSQLTypeName.DATE),
            Field.of("c_time", StandardSQLTypeName.TIME),
            Field.of("c_dt", StandardSQLTypeName.DATETIME),
            Field.of("c_ts6", StandardSQLTypeName.TIMESTAMP),
            Field.of("c_ts12", StandardSQLTypeName.TIMESTAMP),
            Field.of("c_json", StandardSQLTypeName.JSON),
            Field.of("c_geo", StandardSQLTypeName.GEOGRAPHY),
            Field.of("c_iv", StandardSQLTypeName.INTERVAL),
            Field.of("c_null", StandardSQLTypeName.STRING));

    JsonObject json = new JsonObject();
    json.addProperty("k", 7);
    Instant preEpoch = Instant.parse("1969-12-31T23:59:59.123456789Z");
    Instant postEpoch = Instant.parse("2024-06-15T12:34:56.123456789Z");
    ArrayList<BigQueryJdbcParameter> row =
        new ArrayList<>(
            Arrays.asList(
                param("héllo", StandardSQLTypeName.STRING),
                param(true, StandardSQLTypeName.BOOL),
                param(new byte[] {1, 2, -1}, StandardSQLTypeName.BYTES),
                param(42, StandardSQLTypeName.INT64),
                param(0.1f, StandardSQLTypeName.FLOAT64),
                param(new BigDecimal("123.4500"), StandardSQLTypeName.NUMERIC),
                param(new BigDecimal("9.876543210"), StandardSQLTypeName.NUMERIC),
                param(LocalDate.of(1, 1, 1), StandardSQLTypeName.DATE),
                param(LocalTime.of(12, 34, 56, 123_456_789), StandardSQLTypeName.TIME),
                param("2025-02-28 23:59:59.654321", StandardSQLTypeName.STRING),
                param(Timestamp.from(preEpoch), StandardSQLTypeName.TIMESTAMP),
                param(Timestamp.from(postEpoch), StandardSQLTypeName.TIMESTAMP),
                param(json, StandardSQLTypeName.JSON),
                param("POINT(1 2)", StandardSQLTypeName.STRING),
                param("1-2 3 4:5:6", StandardSQLTypeName.STRING),
                param(null, StandardSQLTypeName.STRING)));

    List<ArrayList<BigQueryJdbcParameter>> batch = Collections.singletonList(row);
    assertTrue(WriteApiProtoEncoder.isBatchCompatible(insertFields, batch));
    PreparedSchema prepared = WriteApiProtoEncoder.prepareSchema(streamSchema, insertFields);
    assertNotNull(prepared);
    assertTrue(WriteApiProtoEncoder.areStreamDecimalsCompatible(prepared, batch));
    assertEquals("c-str-é", BigQuerySchemaUtil.getFieldName(prepared.columns[0].fieldDescriptor));

    ByteString bytes = WriteApiProtoEncoder.encodeRow(prepared, row);
    DynamicMessage msg = DynamicMessage.parseFrom(prepared.descriptor, bytes);
    assertEquals("héllo", msg.getField(prepared.columns[0].fieldDescriptor));
    assertEquals(true, msg.getField(prepared.columns[1].fieldDescriptor));
    assertArrayEquals(
        new byte[] {1, 2, -1},
        ((ByteString) msg.getField(prepared.columns[2].fieldDescriptor)).toByteArray());
    assertEquals(42L, msg.getField(prepared.columns[3].fieldDescriptor));
    assertEquals((double) 0.1f, msg.getField(prepared.columns[4].fieldDescriptor));
    assertEquals(
        0,
        new BigDecimal("123.45")
            .compareTo(
                BigDecimalByteStringEncoder.decodeNumericByteString(
                    (ByteString) msg.getField(prepared.columns[5].fieldDescriptor))));
    // BIGNUMERIC uses 38-scale encoding (decodeBigNumericByteString), not 9-scale NUMERIC.
    assertEquals(
        0,
        new BigDecimal("9.87654321")
            .compareTo(
                BigDecimalByteStringEncoder.decodeBigNumericByteString(
                    (ByteString) msg.getField(prepared.columns[6].fieldDescriptor))));
    assertEquals(
        (int) LocalDate.of(1, 1, 1).toEpochDay(),
        msg.getField(prepared.columns[7].fieldDescriptor));
    assertEquals(
        CivilTimeEncoder.encodePacked64TimeMicrosLocalTime(LocalTime.of(12, 34, 56, 123_456_000)),
        msg.getField(prepared.columns[8].fieldDescriptor));
    assertEquals(
        CivilTimeEncoder.encodePacked64DatetimeMicrosLocalDateTime(
            LocalDateTime.of(2025, 2, 28, 23, 59, 59, 654_321_000)),
        msg.getField(prepared.columns[9].fieldDescriptor));
    assertEquals(-876_544L, msg.getField(prepared.columns[10].fieldDescriptor));
    assertEquals("2024-06-15 12:34:56.123456Z", msg.getField(prepared.columns[11].fieldDescriptor));
    assertEquals("{\"k\":7}", msg.getField(prepared.columns[12].fieldDescriptor));
    assertEquals("POINT(1 2)", msg.getField(prepared.columns[13].fieldDescriptor));
    assertEquals("1-2 3 4:5:6", msg.getField(prepared.columns[14].fieldDescriptor));
    assertFalse(msg.hasField(prepared.columns[15].fieldDescriptor));

    // Snapshotted rows (including JSON serialized to String) stay compatible and encode
    // identically;
    // a JsonObject bound as STRING stays non-String and falls back to SQL DML.
    ArrayList<BigQueryJdbcParameter> copiedRow = BigQueryJdbcParameter.copyAll(row);
    assertTrue(
        WriteApiProtoEncoder.isBatchCompatible(insertFields, Collections.singletonList(copiedRow)));
    assertEquals(bytes, WriteApiProtoEncoder.encodeRow(prepared, copiedRow));
    assertFalse(
        WriteApiProtoEncoder.isBatchCompatible(
            FieldList.of(Field.of("s", StandardSQLTypeName.STRING)),
            Collections.singletonList(
                BigQueryJdbcParameter.copyAll(
                    Collections.singletonList(param(json, StandardSQLTypeName.STRING))))));
  }

  @Test
  public void testTemporalAndDecimalBoundsAndRejections() {
    FieldList dateCol = FieldList.of(Field.of("d", StandardSQLTypeName.DATE));
    assertTrue(
        WriteApiProtoEncoder.isBatchCompatible(
            dateCol,
            Collections.singletonList(
                new ArrayList<>(
                    Collections.singletonList(
                        param(Date.valueOf("2026-02-28"), StandardSQLTypeName.DATE))))));
    assertFalse(
        WriteApiProtoEncoder.isBatchCompatible(
            dateCol,
            Collections.singletonList(
                new ArrayList<>(
                    Collections.singletonList(
                        param(
                            Date.valueOf(LocalDate.of(10000, 1, 1)), StandardSQLTypeName.DATE))))));
    assertFalse(
        WriteApiProtoEncoder.isBatchCompatible(
            dateCol,
            Collections.singletonList(
                new ArrayList<>(
                    Collections.singletonList(param("2026-01-01", StandardSQLTypeName.DATE))))));

    FieldList timeCol = FieldList.of(Field.of("t", StandardSQLTypeName.TIME));
    assertTrue(
        WriteApiProtoEncoder.isBatchCompatible(
            timeCol,
            Collections.singletonList(
                new ArrayList<>(
                    Collections.singletonList(
                        param(Time.valueOf("08:09:10"), StandardSQLTypeName.TIME))))));

    FieldList dtCol = FieldList.of(Field.of("dt", StandardSQLTypeName.DATETIME));
    assertFalse(
        WriteApiProtoEncoder.isBatchCompatible(
            dtCol,
            Collections.singletonList(
                new ArrayList<>(
                    Collections.singletonList(
                        param("2024-02-30 00:00:00.000000", StandardSQLTypeName.STRING))))));
    assertFalse(
        WriteApiProtoEncoder.isBatchCompatible(
            dtCol,
            Collections.singletonList(
                new ArrayList<>(
                    Collections.singletonList(
                        param("2024-01-01 00:00:00", StandardSQLTypeName.STRING))))));
    assertFalse(
        WriteApiProtoEncoder.isBatchCompatible(
            dtCol,
            Collections.singletonList(
                new ArrayList<>(
                    Collections.singletonList(
                        param(Timestamp.from(Instant.EPOCH), StandardSQLTypeName.TIMESTAMP))))));

    FieldList tsCol = FieldList.of(Field.of("ts", StandardSQLTypeName.TIMESTAMP));
    assertFalse(
        WriteApiProtoEncoder.isBatchCompatible(
            tsCol,
            Collections.singletonList(
                new ArrayList<>(
                    Collections.singletonList(
                        param(
                            Timestamp.from(Instant.parse("0000-12-31T23:59:59Z")),
                            StandardSQLTypeName.TIMESTAMP))))));
    assertFalse(
        WriteApiProtoEncoder.isBatchCompatible(
            tsCol,
            Collections.singletonList(
                new ArrayList<>(
                    Collections.singletonList(
                        param("2024-01-01T00:00:00Z", StandardSQLTypeName.TIMESTAMP))))));

    // Decimal bounds and malformed specs.
    assertEquals(
        BigDecimal.ZERO,
        WriteApiProtoEncoder.normalizeIfValidDecimal(
            new BigDecimal("0E+50"),
            StandardSQLTypeName.NUMERIC,
            StandardSQLTypeName.NUMERIC,
            0L,
            0L));
    assertNull(
        WriteApiProtoEncoder.normalizeIfValidDecimal(
            new BigDecimal(BigInteger.ONE.shiftLeft(431)),
            StandardSQLTypeName.NUMERIC,
            StandardSQLTypeName.NUMERIC,
            0L,
            0L));
    assertNull(
        WriteApiProtoEncoder.normalizeIfValidDecimal(
            new BigDecimal("1E-1000000000"),
            StandardSQLTypeName.NUMERIC,
            StandardSQLTypeName.NUMERIC,
            0L,
            0L));
    assertNull(
        WriteApiProtoEncoder.normalizeIfValidDecimal(
            new BigDecimal("0.0000000001"),
            StandardSQLTypeName.NUMERIC,
            StandardSQLTypeName.BIGNUMERIC,
            76L,
            38L));
    assertNotNull(
        WriteApiProtoEncoder.normalizeIfValidDecimal(
            new BigDecimal("999.99"),
            StandardSQLTypeName.NUMERIC,
            StandardSQLTypeName.NUMERIC,
            5L,
            2L));
    assertNull(
        WriteApiProtoEncoder.normalizeIfValidDecimal(
            new BigDecimal("1000"),
            StandardSQLTypeName.INT64,
            StandardSQLTypeName.NUMERIC,
            5L,
            2L));
    assertNull(
        WriteApiProtoEncoder.normalizeIfValidDecimal(
            new BigDecimal("1.234"),
            StandardSQLTypeName.NUMERIC,
            StandardSQLTypeName.NUMERIC,
            5L,
            2L));
    assertNull(
        WriteApiProtoEncoder.normalizeIfValidDecimal(
            new BigDecimal("0.5"),
            StandardSQLTypeName.NUMERIC,
            StandardSQLTypeName.NUMERIC,
            5L,
            0L));
    assertNull(
        WriteApiProtoEncoder.normalizeIfValidDecimal(
            BigDecimal.ZERO, StandardSQLTypeName.NUMERIC, StandardSQLTypeName.NUMERIC, 5L, 5L));
    assertNull(
        WriteApiProtoEncoder.normalizeIfValidDecimal(
            BigDecimal.ZERO, StandardSQLTypeName.NUMERIC, StandardSQLTypeName.NUMERIC, 0L, 1L));
    assertNull(
        WriteApiProtoEncoder.normalizeIfValidDecimal(
            BigDecimal.ZERO, StandardSQLTypeName.NUMERIC, StandardSQLTypeName.NUMERIC, -1L, 0L));
    assertNotNull(
        WriteApiProtoEncoder.normalizeIfValidDecimal(
            BigDecimal.ONE, StandardSQLTypeName.NUMERIC, StandardSQLTypeName.BIGNUMERIC, 76L, 38L));
    assertNull(
        WriteApiProtoEncoder.normalizeIfValidDecimal(
            BigDecimal.ONE, StandardSQLTypeName.NUMERIC, StandardSQLTypeName.BIGNUMERIC, 77L, 38L));
  }

  @Test
  @ResourceLock(Resources.LOCALE)
  public void testPrepareSchema_localeFlexibleNamesAndCollisions() {
    Locale prev = Locale.getDefault();
    try {
      Locale.setDefault(Locale.forLanguageTag("tr-TR"));
      TableSchema upperId =
          TableSchema.newBuilder().addFields(field("ID", TableFieldSchema.Type.INT64)).build();
      assertNotNull(
          WriteApiProtoEncoder.prepareSchema(
              upperId, FieldList.of(Field.of("ID", StandardSQLTypeName.INT64))));

      // Mixed-case flexible name, dotted-I length change, placeholder collision, empty, duplicate.
      TableSchema mixedFlex =
          TableSchema.newBuilder()
              .addFields(field("c-str-É", TableFieldSchema.Type.STRING))
              .build();
      assertNull(
          WriteApiProtoEncoder.prepareSchema(
              mixedFlex, FieldList.of(Field.of("c-str-É", StandardSQLTypeName.STRING))));

      TableSchema dottedI =
          TableSchema.newBuilder().addFields(field("\u0130", TableFieldSchema.Type.STRING)).build();
      assertNull(
          WriteApiProtoEncoder.prepareSchema(
              dottedI, FieldList.of(Field.of("\u0130", StandardSQLTypeName.STRING))));

      String placeholder = BigQuerySchemaUtil.generatePlaceholderFieldName("a-b");
      TableSchema collision =
          TableSchema.newBuilder()
              .addFields(field("a-b", TableFieldSchema.Type.STRING))
              .addFields(field(placeholder.toUpperCase(Locale.ROOT), TableFieldSchema.Type.STRING))
              .build();
      assertNull(
          WriteApiProtoEncoder.prepareSchema(
              collision,
              FieldList.of(
                  Field.of("a-b", StandardSQLTypeName.STRING),
                  Field.of(placeholder, StandardSQLTypeName.STRING))));

      TableSchema empty =
          TableSchema.newBuilder().addFields(field("", TableFieldSchema.Type.INT64)).build();
      assertNull(
          WriteApiProtoEncoder.prepareSchema(
              empty, FieldList.of(Field.of("x", StandardSQLTypeName.INT64))));

      TableSchema req =
          TableSchema.newBuilder()
              .addFields(
                  field("r", TableFieldSchema.Type.STRING).toBuilder()
                      .setMode(TableFieldSchema.Mode.REQUIRED)
                      .build())
              .build();
      PreparedSchema preparedReq =
          WriteApiProtoEncoder.prepareSchema(
              req, FieldList.of(Field.of("r", StandardSQLTypeName.STRING)));
      assertNotNull(preparedReq);
      assertThrows(
          BigQueryJdbcException.class,
          () ->
              WriteApiProtoEncoder.encodeRow(
                  preparedReq, Collections.singletonList(param(null, StandardSQLTypeName.STRING))));
    } finally {
      Locale.setDefault(prev);
    }
  }
}

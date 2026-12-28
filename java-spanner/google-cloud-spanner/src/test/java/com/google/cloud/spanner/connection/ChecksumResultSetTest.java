/*
 * Copyright 2022 Google LLC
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

package com.google.cloud.spanner.connection;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doCallRealMethod;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.google.cloud.ByteArray;
import com.google.cloud.Date;
import com.google.cloud.Timestamp;
import com.google.cloud.spanner.AbortedDueToConcurrentModificationException;
import com.google.cloud.spanner.AbortedException;
import com.google.cloud.spanner.ErrorCode;
import com.google.cloud.spanner.Interval;
import com.google.cloud.spanner.ResultSet;
import com.google.cloud.spanner.ResultSets;
import com.google.cloud.spanner.SingerProto.Genre;
import com.google.cloud.spanner.SingerProto.SingerInfo;
import com.google.cloud.spanner.SpannerException;
import com.google.cloud.spanner.SpannerExceptionFactory;
import com.google.cloud.spanner.Statement;
import com.google.cloud.spanner.Struct;
import com.google.cloud.spanner.Struct.Builder;
import com.google.cloud.spanner.Type;
import com.google.cloud.spanner.Type.StructField;
import com.google.cloud.spanner.Value;
import com.google.cloud.spanner.connection.AbstractStatementParser.ParsedStatement;
import com.google.common.collect.ImmutableList;
import com.google.protobuf.Value.KindCase;
import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.Callable;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.JUnit4;

@RunWith(JUnit4.class)
public class ChecksumResultSetTest {
  private static final Struct DIFFERENT_NON_NULL_VALUES =
      Struct.newBuilder()
          .set("boolVal")
          .to(false)
          .set("longVal")
          .to(2 * 2)
          .set("doubleVal")
          .to(Value.float64(3.14d * 2d))
          .set("floatVal")
          .to(Value.float32(3.14f * 3f))
          .set("bigDecimalVal")
          .to(Value.numeric(BigDecimal.valueOf(123 * 2, 2)))
          .set("pgNumericVal")
          .to(Value.pgNumeric("2.46"))
          .set("stringVal")
          .to("testtest")
          .set("jsonVal")
          .to(Value.json("{\"color\":\"red\",\"value\":\"#ff0\"}"))
          .set("pgJsonbVal")
          .to(Value.pgJsonb("{\"color\":\"red\",\"value\":\"#00f\"}"))
          .set("pgOidVal")
          .to(Value.pgOid(2 * 2))
          .set("protoMessageVal")
          .to(SingerInfo.newBuilder().setSingerId(23).build())
          .set("protoEnumVal")
          .to(Genre.JAZZ)
          .set("byteVal")
          .to(Value.bytes(ByteArray.copyFrom("bytes".getBytes(StandardCharsets.UTF_8))))
          .set("timestamp")
          .to(Timestamp.parseTimestamp("2022-08-04T11:20:00.123456789Z"))
          .set("date")
          .to(Date.fromYearMonthDay(2022, 8, 3))
          .set("uuid")
          .to(UUID.randomUUID())
          .set("interval")
          .to(Interval.parseFromString("P8Y2M3DT4H5M6.789123456S"))
          .set("boolArray")
          .to(Value.boolArray(Arrays.asList(Boolean.FALSE, null, Boolean.TRUE)))
          .set("longArray")
          .to(Value.int64Array(Arrays.asList(2L, null, 1L, 0L)))
          .set("doubleArray")
          .to(Value.float64Array(Arrays.asList(3.14d, null, 6.6626d, 10.1d)))
          .set("floatArray")
          .to(Value.float32Array(Arrays.asList(2.71f, null, 6.6626f, 10.1f)))
          .set("bigDecimalArray")
          .to(Value.numericArray(Arrays.asList(BigDecimal.TEN, null, BigDecimal.ONE)))
          .set("pgNumericArray")
          .to(Value.pgNumericArray(Arrays.asList("10", null, "1", "NaN")))
          .set("byteArray")
          .to(
              Value.bytesArray(
                  Arrays.asList(ByteArray.copyFrom("test2"), null, ByteArray.copyFrom("test1"))))
          .set("timestampArray")
          .to(
              Value.timestampArray(
                  Arrays.asList(
                      Timestamp.parseTimestamp("2000-01-01T00:00:00Z"),
                      null,
                      Timestamp.parseTimestamp("2022-07-04T10:24:00.123456789Z"))))
          .set("dateArray")
          .to(
              Value.dateArray(
                  Arrays.asList(Date.parseDate("2000-01-01"), null, Date.parseDate("2022-08-03"))))
          .set("uuidArray")
          .to(Value.uuidArray(Arrays.asList(UUID.randomUUID(), UUID.randomUUID())))
          .set("intervalArray")
          .to(
              Value.intervalArray(
                  Arrays.asList(
                      Interval.parseFromString("P1Y2M-3DT4H5M6.789123456S"),
                      null,
                      Interval.parseFromString("P-1Y-2M-3DT-4H-5M-6.789123456S"))))
          .set("stringArray")
          .to(Value.stringArray(Arrays.asList("test2", null, "test1")))
          .set("jsonArray")
          .to(Value.jsonArray(Arrays.asList("{\"color\":\"red\",\"value\":\"#f00\"}", null, "[]")))
          .set("pgJsonbArray")
          .to(
              Value.pgJsonbArray(
                  Arrays.asList("{\"color\":\"red\",\"value\":\"#f00\"}", null, "[]")))
          .set("pgOidArray")
          .to(Value.pgOidArray(Arrays.asList(2L, null, 1L, 0L)))
          .set("protoMessageArray")
          .to(
              Value.protoMessageArray(
                  Arrays.asList(
                      SingerInfo.newBuilder().setSingerId(23).build(),
                      SingerInfo.getDefaultInstance()),
                  SingerInfo.getDescriptor()))
          .set("protoEnumArray")
          .to(Value.protoEnumArray(Arrays.asList(Genre.JAZZ, Genre.ROCK), Genre.getDescriptor()))
          .build();

  @Test
  public void testRetry() {
    Type type =
        Type.struct(
            Type.StructField.of("boolVal", Type.bool()),
            Type.StructField.of("longVal", Type.int64()),
            Type.StructField.of("doubleVal", Type.float64()),
            Type.StructField.of("floatVal", Type.float32()),
            Type.StructField.of("bigDecimalVal", Type.numeric()),
            Type.StructField.of("pgNumericVal", Type.pgNumeric()),
            Type.StructField.of("stringVal", Type.string()),
            Type.StructField.of("jsonVal", Type.json()),
            Type.StructField.of("pgJsonbVal", Type.pgJsonb()),
            Type.StructField.of("pgOidVal", Type.pgOid()),
            Type.StructField.of(
                "protoMessageVal", Type.proto(SingerInfo.getDescriptor().getFullName())),
            Type.StructField.of(
                "protoEnumVal", Type.protoEnum(Genre.getDescriptor().getFullName())),
            Type.StructField.of("byteVal", Type.bytes()),
            Type.StructField.of("timestamp", Type.timestamp()),
            Type.StructField.of("date", Type.date()),
            Type.StructField.of("uuid", Type.uuid()),
            Type.StructField.of("interval", Type.interval()),
            Type.StructField.of("boolArray", Type.array(Type.bool())),
            Type.StructField.of("longArray", Type.array(Type.int64())),
            Type.StructField.of("doubleArray", Type.array(Type.float64())),
            Type.StructField.of("floatArray", Type.array(Type.float32())),
            Type.StructField.of("bigDecimalArray", Type.array(Type.numeric())),
            Type.StructField.of("pgNumericArray", Type.array(Type.pgNumeric())),
            Type.StructField.of("byteArray", Type.array(Type.bytes())),
            Type.StructField.of("timestampArray", Type.array(Type.timestamp())),
            Type.StructField.of("dateArray", Type.array(Type.date())),
            Type.StructField.of("uuidArray", Type.array(Type.uuid())),
            Type.StructField.of("intervalArray", Type.array(Type.interval())),
            Type.StructField.of("stringArray", Type.array(Type.string())),
            Type.StructField.of("jsonArray", Type.array(Type.json())),
            Type.StructField.of("pgJsonbArray", Type.array(Type.pgJsonb())),
            Type.StructField.of("pgOidArray", Type.array(Type.pgOid())),
            Type.StructField.of(
                "protoMessageArray",
                Type.array(Type.proto(SingerInfo.getDescriptor().getFullName()))),
            Type.StructField.of(
                "protoEnumArray", Type.array(Type.protoEnum(Genre.getDescriptor().getFullName()))));
    Struct rowNonNullValues =
        Struct.newBuilder()
            .set("boolVal")
            .to(true)
            .set("longVal")
            .to(2)
            .set("doubleVal")
            .to(Value.float64(3.14d))
            .set("floatVal")
            .to(Value.float32(2.71f))
            .set("bigDecimalVal")
            .to(Value.numeric(BigDecimal.valueOf(123, 2)))
            .set("pgNumericVal")
            .to(Value.pgNumeric("1.23"))
            .set("stringVal")
            .to("test")
            .set("jsonVal")
            .to(Value.json("{\"color\":\"red\",\"value\":\"#f00\"}"))
            .set("pgJsonbVal")
            .to(Value.pgJsonb("{\"color\":\"red\",\"value\":\"#f00\"}"))
            .set("pgOidVal")
            .to(Value.pgOid(2))
            .set("protoMessageVal")
            .to(SingerInfo.newBuilder().setSingerId(98).setNationality("C1").build())
            .set("protoEnumVal")
            .to(Genre.POP)
            .set("byteVal")
            .to(Value.bytes(ByteArray.copyFrom("test".getBytes(StandardCharsets.UTF_8))))
            .set("timestamp")
            .to(Timestamp.parseTimestamp("2022-08-04T10:19:00.123456789Z"))
            .set("date")
            .to(Date.fromYearMonthDay(2022, 8, 4))
            .set("uuid")
            .to(UUID.randomUUID())
            .set("interval")
            .to(Interval.parseFromString("P1Y2M3DT4H5M6.789123456S"))
            .set("boolArray")
            .to(Value.boolArray(Arrays.asList(Boolean.TRUE, null, Boolean.FALSE)))
            .set("longArray")
            .to(Value.int64Array(Arrays.asList(1L, null, 2L)))
            .set("doubleArray")
            .to(Value.float64Array(Arrays.asList(3.14d, null, 6.6626d)))
            .set("floatArray")
            .to(Value.float32Array(Arrays.asList(2.71f, null, 6.6626f)))
            .set("bigDecimalArray")
            .to(Value.numericArray(Arrays.asList(BigDecimal.ONE, null, BigDecimal.TEN)))
            .set("pgNumericArray")
            .to(Value.pgNumericArray(Arrays.asList("1", null, "10")))
            .set("byteArray")
            .to(
                Value.bytesArray(
                    Arrays.asList(ByteArray.copyFrom("test1"), null, ByteArray.copyFrom("test2"))))
            .set("timestampArray")
            .to(
                Value.timestampArray(
                    Arrays.asList(
                        Timestamp.parseTimestamp("2000-01-01T00:00:00Z"),
                        null,
                        Timestamp.parseTimestamp("2022-08-04T10:24:00.123456789Z"))))
            .set("dateArray")
            .to(
                Value.dateArray(
                    Arrays.asList(
                        Date.parseDate("2000-01-01"), null, Date.parseDate("2022-08-04"))))
            .set("uuidArray")
            .to(Value.uuidArray(Arrays.asList(UUID.randomUUID(), UUID.randomUUID())))
            .set("intervalArray")
            .to(
                Value.intervalArray(
                    Arrays.asList(
                        Interval.parseFromString("P1Y2M3DT4H5M6.789123456S"),
                        null,
                        Interval.parseFromString("P-1Y-2M-3DT-4H-5M-6.789123456S"))))
            .set("stringArray")
            .to(Value.stringArray(Arrays.asList("test1", null, "test2")))
            .set("jsonArray")
            .to(
                Value.jsonArray(
                    Arrays.asList("{\"color\":\"red\",\"value\":\"#f00\"}", null, "{}")))
            .set("pgJsonbArray")
            .to(
                Value.pgJsonbArray(
                    Arrays.asList("{\"color\":\"red\",\"value\":\"#f00\"}", null, "{}")))
            .set("pgOidArray")
            .to(Value.pgOidArray(Arrays.asList(1L, null, 2L)))
            .set("protoMessageArray")
            .to(
                Value.protoMessageArray(
                    Arrays.asList(
                        SingerInfo.newBuilder().setSingerId(11).setNationality("C1").build(),
                        SingerInfo.getDefaultInstance()),
                    SingerInfo.getDescriptor()))
            .set("protoEnumArray")
            .to(Value.protoEnumArray(Arrays.asList(Genre.POP, Genre.ROCK), Genre.getDescriptor()))
            .build();
    Struct rowNullValues =
        Struct.newBuilder()
            .set("boolVal")
            .to((Boolean) null)
            .set("longVal")
            .to((Long) null)
            .set("doubleVal")
            .to((Double) null)
            .set("floatVal")
            .to((Float) null)
            .set("bigDecimalVal")
            .to((BigDecimal) null)
            .set("pgNumericVal")
            .to(Value.pgNumeric(null))
            .set("stringVal")
            .to((String) null)
            .set("jsonVal")
            .to(Value.json(null))
            .set("pgJsonbVal")
            .to(Value.pgJsonb(null))
            .set("pgOidVal")
            .to(Value.pgOid(null))
            .set("protoMessageVal")
            .to(Value.protoMessage(null, SingerInfo.getDescriptor().getFullName()))
            .set("protoEnumVal")
            .to(Value.protoEnum(null, Genre.getDescriptor().getFullName()))
            .set("byteVal")
            .to((ByteArray) null)
            .set("timestamp")
            .to((Timestamp) null)
            .set("date")
            .to((Date) null)
            .set("uuid")
            .to((UUID) null)
            .set("interval")
            .to((Interval) null)
            .set("boolArray")
            .toBoolArray((Iterable<Boolean>) null)
            .set("longArray")
            .toInt64Array((Iterable<Long>) null)
            .set("doubleArray")
            .toFloat64Array((Iterable<Double>) null)
            .set("floatArray")
            .toFloat32Array((Iterable<Float>) null)
            .set("bigDecimalArray")
            .toNumericArray(null)
            .set("pgNumericArray")
            .toPgNumericArray(null)
            .set("byteArray")
            .toBytesArray(null)
            .set("timestampArray")
            .toTimestampArray(null)
            .set("dateArray")
            .toDateArray(null)
            .set("uuidArray")
            .toUuidArray(null)
            .set("intervalArray")
            .toIntervalArray(null)
            .set("stringArray")
            .toStringArray(null)
            .set("jsonArray")
            .toJsonArray(null)
            .set("pgJsonbArray")
            .toPgJsonbArray(null)
            .set("pgOidArray")
            .toPgOidArray((Iterable<Long>) null)
            .set("protoMessageArray")
            .to(Value.protoMessageArray(null, SingerInfo.getDescriptor()))
            .set("protoEnumArray")
            .to(Value.protoEnumArray(null, Genre.getDescriptor()))
            .build();

    ParsedStatement parsedStatement = mock(ParsedStatement.class);
    Statement statement = Statement.of("select * from foo");
    when(parsedStatement.getStatement()).thenReturn(statement);
    AbortedException abortedException = mock(AbortedException.class);
    ReadWriteTransaction transaction = mock(ReadWriteTransaction.class);
    when(transaction.runWithRetry(any(Callable.class)))
        .thenAnswer(invocationOnMock -> ((Callable<?>) invocationOnMock.getArgument(0)).call());
    when(transaction.getStatementExecutor()).thenReturn(mock(StatementExecutor.class));

    ResultSet queryResult =
        ResultSets.forRows(type, ImmutableList.of(rowNonNullValues, rowNullValues));
    ChecksumResultSet resultSet =
        new ChecksumResultSet(
            transaction,
            DirectExecuteResultSet.ofResultSet(queryResult),
            parsedStatement,
            AnalyzeMode.NONE);
    assertTrue(resultSet.next());
    assertTrue(resultSet.next());

    // Ensure that retrying will return the same result.
    ResultSet retryResult =
        ResultSets.forRows(type, ImmutableList.of(rowNonNullValues, rowNullValues));
    when(transaction.internalExecuteQuery(parsedStatement, AnalyzeMode.NONE))
        .thenReturn(retryResult);

    // There have been no changes, so the retry should succeed.
    resultSet.retry(abortedException);

    // Change field value from one non-null value to another non-null value.
    for (StructField fieldToChange : rowNonNullValues.getType().getStructFields()) {
      Builder builder = Struct.newBuilder();
      for (StructField field : rowNonNullValues.getType().getStructFields()) {
        if (field.equals(fieldToChange)) {
          builder.set(field.getName()).to(DIFFERENT_NON_NULL_VALUES.getValue(field.getName()));
        } else {
          builder.set(field.getName()).to(rowNonNullValues.getValue(field.getName()));
        }
      }
      ResultSet newRetryResult =
          ResultSets.forRows(type, ImmutableList.of(builder.build(), rowNullValues));
      when(transaction.internalExecuteQuery(parsedStatement, AnalyzeMode.NONE))
          .thenReturn(newRetryResult);
      // The query result has changed, so this should now fail.
      assertThrows(
          "Missing exception for " + fieldToChange.getName(),
          AbortedDueToConcurrentModificationException.class,
          () -> resultSet.retry(abortedException));
    }

    // Change field value from non-null value to null value.
    for (StructField fieldToChange : rowNonNullValues.getType().getStructFields()) {
      Builder builder = Struct.newBuilder();
      for (StructField field : rowNonNullValues.getType().getStructFields()) {
        if (field.equals(fieldToChange)) {
          builder.set(field.getName()).to(rowNullValues.getValue(field.getName()));
        } else {
          builder.set(field.getName()).to(rowNonNullValues.getValue(field.getName()));
        }
      }
      ResultSet newRetryResult =
          ResultSets.forRows(type, ImmutableList.of(builder.build(), rowNullValues));
      when(transaction.internalExecuteQuery(parsedStatement, AnalyzeMode.NONE))
          .thenReturn(newRetryResult);
      // The query result has changed, so this should now fail.
      assertThrows(
          "Missing exception for " + fieldToChange.getName(),
          AbortedDueToConcurrentModificationException.class,
          () -> resultSet.retry(abortedException));
    }

    // Change field value from null value to non-null value.
    for (StructField fieldToChange : rowNonNullValues.getType().getStructFields()) {
      Builder builder = Struct.newBuilder();
      for (StructField field : rowNullValues.getType().getStructFields()) {
        if (field.equals(fieldToChange)) {
          builder.set(field.getName()).to(rowNonNullValues.getValue(field.getName()));
        } else {
          builder.set(field.getName()).to(rowNullValues.getValue(field.getName()));
        }
      }
      // In this case the modified values are in the second row that first only contained null
      // values.
      ResultSet newRetryResult =
          ResultSets.forRows(type, ImmutableList.of(rowNonNullValues, builder.build()));
      when(transaction.internalExecuteQuery(parsedStatement, AnalyzeMode.NONE))
          .thenReturn(newRetryResult);
      // The query result has changed, so this should now fail.
      assertThrows(
          "Missing exception for " + fieldToChange.getName(),
          AbortedDueToConcurrentModificationException.class,
          () -> resultSet.retry(abortedException));
    }
  }

  @Test
  public void testEmptyString() {
    ChecksumResultSet resultSet = createStringValChecksumResultSet("");
    assertTrue(resultSet.next());
  }

  @Test
  public void testSingleCharMultiByteString() {
    ChecksumResultSet resultSet = createStringValChecksumResultSet("ä");
    assertTrue(resultSet.next());
  }

  @Test
  public void testLongMixedUtf8String() {
    ChecksumResultSet resultSet = createStringValChecksumResultSet("aaa\uD841\uDF0E");
    assertTrue(resultSet.next());
  }

  @Test
  public void testUnpairedSurrogatesAndBoundaryCodeUnitsProduceDistinctChecksums() {
    String[] inputs = {
      null,
      "",
      "\u0000",
      "\u007F",
      "\u0080",
      "\u07FF",
      "\u0800",
      "\uD7FF",
      "\uD800",
      "\uD801",
      "\uDBFF",
      "\uDC00",
      "\uDFFF",
      "\uE000",
      "\uFFFF",
      "?",
      "\uFFFD",
      "a\uD800",
      "a?",
      "\uD800a",
      "a\uDC00b",
      "\uDC00\uD800",
      "??",
      "ää",
      "ää\uD800",
      "ää\uD841\uDF0E",
      "ää\uD841\uDF0F",
      "\u20AC"
    };
    Set<ByteBuffer> seenChecksums = new HashSet<>();
    for (String input : inputs) {
      try (ChecksumResultSet first = createStringValChecksumResultSet(input);
          ChecksumResultSet second = createStringValChecksumResultSet(input)) {
        assertTrue(first.next());
        assertTrue(second.next());
        byte[] checksum = first.getChecksum();
        assertArrayEquals(
            "Expected identical checksum for input: " + input, checksum, second.getChecksum());
        assertTrue(
            "Expected unique checksum for input: " + input,
            seenChecksums.add(ByteBuffer.wrap(checksum)));
      }
    }
  }

  @Test
  public void testEncodingMatchesExactBytesAcrossThresholdsAndBufferSizes() throws Exception {
    // All BMP non-surrogate characters match standard UTF-8 byte-for-byte, independently verifying
    // the 1-, 2-, and 3-byte thresholds and mid-buffer flushes.
    String[] bmpInputs = {
      "\u0000\u007F\u0080\u07FF\u0800\uD7FF\uE000\uFFFF",
      // 30 chars (< 64 initial buffer) encoding to 90 bytes, forcing a flush inside the 64 B
      // buffer.
      repeatChar('\u20AC', 30),
      // Spans >2 chunks (> 8 KiB) with non-ASCII boundary characters at the end.
      repeatChar('a', 10_000) + "\u0080\u0800"
    };
    for (String input : bmpInputs) {
      try (ChecksumResultSet resultSet = createStringValChecksumResultSet(input)) {
        assertTrue(resultSet.next());
        assertArrayEquals(
            expectedStringRowsChecksum(input.getBytes(StandardCharsets.UTF_8)),
            resultSet.getChecksum());
      }
    }

    // 4093 ASCII bytes + high surrogate (3 bytes = 4096) splits the surrogate pair \uD841\uDF0E
    // across the 4096-byte flush boundary.
    String splitSurrogatePrefix = repeatChar('a', 4093);
    byte[] surrogatePairBytes =
        new byte[] {(byte) 0xED, (byte) 0xA1, (byte) 0x81, (byte) 0xED, (byte) 0xBC, (byte) 0x8E};
    ByteArrayOutputStream splitExpected = new ByteArrayOutputStream();
    splitExpected.write(splitSurrogatePrefix.getBytes(StandardCharsets.UTF_8));
    splitExpected.write(surrogatePairBytes);
    try (ChecksumResultSet resultSet =
        createStringValChecksumResultSet(splitSurrogatePrefix + "\uD841\uDF0E")) {
      assertTrue(resultSet.next());
      assertArrayEquals(
          expectedStringRowsChecksum(splitExpected.toByteArray()), resultSet.getChecksum());
    }

    // Verify buffer-size invariance: hashing a 30-char multi-byte string with an already-grown
    // 4096 B buffer matches the exact unchunked UTF-8 digest.
    String largeFirstRow = repeatChar('a', 5_000);
    String multiByteSecondRow = repeatChar('\u20AC', 30);
    try (ChecksumResultSet resultSet =
        createStringValChecksumResultSet(largeFirstRow, multiByteSecondRow)) {
      assertTrue(resultSet.next());
      assertTrue(resultSet.next());
      assertArrayEquals(
          expectedStringRowsChecksum(
              largeFirstRow.getBytes(StandardCharsets.UTF_8),
              multiByteSecondRow.getBytes(StandardCharsets.UTF_8)),
          resultSet.getChecksum());
    }
  }

  @Test
  public void testBufferGrowthChunkBoundariesAndReuseAcrossMultipleRows() {
    String chunkBoundaryPrefix = repeatChar('a', 4095);
    String[] rows = {
      "",
      "short",
      repeatChar('a', 100),
      "",
      repeatChar('\u20AC', 30),
      repeatChar('a', 4096) + "b",
      chunkBoundaryPrefix + "ä",
      repeatChar('a', 4093) + "\uD841\uDF0E",
      repeatChar('a', 4094) + "\uD841\uDF0E",
      chunkBoundaryPrefix + "\uD800",
      repeatChar('a', 10_000)
    };
    try (ChecksumResultSet first = createStringValChecksumResultSet(rows);
        ChecksumResultSet second = createStringValChecksumResultSet(rows)) {
      byte[] previousChecksum = first.getChecksum();
      while (first.next()) {
        assertTrue(second.next());
        byte[] currentChecksum = first.getChecksum();
        assertArrayEquals(currentChecksum, second.getChecksum());
        assertFalse(Arrays.equals(previousChecksum, currentChecksum));
        previousChecksum = currentChecksum;
      }
      assertFalse(second.next());
    }

    // Verify characters written across the 4 KiB chunk boundary affect the checksum.
    try (ChecksumResultSet prefixOnly = createStringValChecksumResultSet(chunkBoundaryPrefix);
        ChecksumResultSet withTwoByte =
            createStringValChecksumResultSet(chunkBoundaryPrefix + "ä");
        ChecksumResultSet withHighSurrogate1 =
            createStringValChecksumResultSet(chunkBoundaryPrefix + "\uD800");
        ChecksumResultSet withHighSurrogate2 =
            createStringValChecksumResultSet(chunkBoundaryPrefix + "\uD801")) {
      assertTrue(prefixOnly.next());
      assertTrue(withTwoByte.next());
      assertTrue(withHighSurrogate1.next());
      assertTrue(withHighSurrogate2.next());
      assertFalse(Arrays.equals(prefixOnly.getChecksum(), withTwoByte.getChecksum()));
      assertFalse(Arrays.equals(prefixOnly.getChecksum(), withHighSurrogate1.getChecksum()));
      assertFalse(
          Arrays.equals(withHighSurrogate1.getChecksum(), withHighSurrogate2.getChecksum()));
    }
  }

  @Test
  public void testRetryWithUnpairedSurrogatesAndChunkBoundaries() {
    String longBoundaryValue = repeatChar('a', 4093) + "\uD841\uDF0E";
    ParsedStatement parsedStatement = mockParsedStatement();
    ReadWriteTransaction transaction = mockTransaction();
    AbortedException abortedException = mock(AbortedException.class);
    ResultSet initialResult = spy(createStringResultSet("a\uD800", longBoundaryValue));
    ResultSet matchingRetryResult = spy(createStringResultSet("a\uD800", longBoundaryValue));
    ResultSet modifiedRetryResult = spy(createStringResultSet("a\uD801", longBoundaryValue));
    when(transaction.internalExecuteQuery(parsedStatement, AnalyzeMode.NONE))
        .thenReturn(matchingRetryResult, modifiedRetryResult);

    try (ChecksumResultSet resultSet =
        new ChecksumResultSet(
            transaction,
            DirectExecuteResultSet.ofResultSet(initialResult),
            parsedStatement,
            AnalyzeMode.NONE)) {
      assertTrue(resultSet.next());
      assertTrue(resultSet.next());

      resultSet.retry(abortedException);
      verify(initialResult).close();
      verify(matchingRetryResult, never()).close();

      assertThrows(
          AbortedDueToConcurrentModificationException.class,
          () -> resultSet.retry(abortedException));
      verify(modifiedRetryResult).close();
    }
    verify(matchingRetryResult).close();
  }

  @Test
  public void testRetryClosesResultSetOnChecksumMismatch() {
    ParsedStatement parsedStatement = mockParsedStatement();
    ReadWriteTransaction transaction = mockTransaction();
    AbortedException abortedException = mock(AbortedException.class);
    ResultSet initialResult = spy(createStringResultSet("value1", "value2"));
    ResultSet retryResult = spy(createStringResultSet("different", "value2"));
    when(transaction.internalExecuteQuery(parsedStatement, AnalyzeMode.NONE))
        .thenReturn(retryResult);

    try (ChecksumResultSet resultSet =
        new ChecksumResultSet(
            transaction,
            DirectExecuteResultSet.ofResultSet(initialResult),
            parsedStatement,
            AnalyzeMode.NONE)) {
      assertTrue(resultSet.next());
      assertThrows(
          AbortedDueToConcurrentModificationException.class,
          () -> resultSet.retry(abortedException));
      verify(retryResult).close();
    }
    verify(initialResult).close();
  }

  @Test
  public void testRetryClosesResultSetOnFewerRows() {
    ParsedStatement parsedStatement = mockParsedStatement();
    ReadWriteTransaction transaction = mockTransaction();
    AbortedException abortedException = mock(AbortedException.class);
    // Initial consumes 2 rows + EOF; retry returns only 1 row before hitting EOF.
    ResultSet initialResult = spy(createStringResultSet("value1", "value2"));
    ResultSet retryResult = spy(createStringResultSet("value1"));
    when(transaction.internalExecuteQuery(parsedStatement, AnalyzeMode.NONE))
        .thenReturn(retryResult);

    try (ChecksumResultSet resultSet =
        new ChecksumResultSet(
            transaction,
            DirectExecuteResultSet.ofResultSet(initialResult),
            parsedStatement,
            AnalyzeMode.NONE)) {
      assertTrue(resultSet.next());
      assertTrue(resultSet.next());
      assertFalse(resultSet.next());
      assertThrows(
          AbortedDueToConcurrentModificationException.class,
          () -> resultSet.retry(abortedException));
      verify(retryResult).close();
    }
    verify(initialResult).close();
  }

  @Test
  public void testRetryClosesResultSetOnMoreRowsWithUnreadData() {
    ParsedStatement parsedStatement = mockParsedStatement();
    ReadWriteTransaction transaction = mockTransaction();
    AbortedException abortedException = mock(AbortedException.class);
    // Initial consumes 1 row + EOF; retry returns 3 rows, so retryResult still has an unread 3rd
    // row when the mismatch is detected.
    ResultSet initialResult = spy(createStringResultSet("value1"));
    ResultSet retryResult = spy(createStringResultSet("value1", "value2", "value3"));
    when(transaction.internalExecuteQuery(parsedStatement, AnalyzeMode.NONE))
        .thenReturn(retryResult);

    try (ChecksumResultSet resultSet =
        new ChecksumResultSet(
            transaction,
            DirectExecuteResultSet.ofResultSet(initialResult),
            parsedStatement,
            AnalyzeMode.NONE)) {
      assertTrue(resultSet.next());
      assertFalse(resultSet.next());
      assertThrows(
          AbortedDueToConcurrentModificationException.class,
          () -> resultSet.retry(abortedException));
      verify(retryResult).close();
    }
    verify(initialResult).close();
  }

  @Test
  public void testRetrySucceedsAfterRepeatedNextCallsPastEofOnNonEmptyResultSet() {
    ParsedStatement parsedStatement = mockParsedStatement();
    ReadWriteTransaction transaction = mockTransaction();
    AbortedException abortedException = mock(AbortedException.class);
    ResultSet initialResult = spy(createStringResultSet("value1", "value2"));
    ResultSet firstMatchingRetry = spy(createStringResultSet("value1", "value2"));
    ResultSet secondMatchingRetry = spy(createStringResultSet("value1", "value2"));
    ResultSet fewerRowsRetry = spy(createStringResultSet("value1"));
    ResultSet moreRowsRetry = spy(createStringResultSet("value1", "value2", "value3"));
    ResultSet modifiedRetry = spy(createStringResultSet("value1", "changed"));
    when(transaction.internalExecuteQuery(parsedStatement, AnalyzeMode.NONE))
        .thenReturn(
            firstMatchingRetry, secondMatchingRetry, fewerRowsRetry, moreRowsRetry, modifiedRetry);

    try (ChecksumResultSet resultSet =
        new ChecksumResultSet(
            transaction,
            DirectExecuteResultSet.ofResultSet(initialResult),
            parsedStatement,
            AnalyzeMode.NONE)) {
      assertTrue(resultSet.next());
      assertTrue(resultSet.next());
      assertFalse(resultSet.next());
      // Calling next() again past EOF should not affect retry matching.
      assertFalse(resultSet.next());

      resultSet.retry(abortedException);
      verify(initialResult).close();
      verify(firstMatchingRetry, never()).close();

      assertFalse(resultSet.next());
      resultSet.retry(abortedException);
      verify(firstMatchingRetry).close();
      verify(secondMatchingRetry, never()).close();

      assertThrows(
          AbortedDueToConcurrentModificationException.class,
          () -> resultSet.retry(abortedException));
      verify(fewerRowsRetry).close();

      assertThrows(
          AbortedDueToConcurrentModificationException.class,
          () -> resultSet.retry(abortedException));
      verify(moreRowsRetry).close();

      assertThrows(
          AbortedDueToConcurrentModificationException.class,
          () -> resultSet.retry(abortedException));
      verify(modifiedRetry).close();
    }
    verify(secondMatchingRetry).close();
  }

  @Test
  public void testRetrySucceedsAfterRepeatedNextCallsPastEofOnEmptyResultSet() {
    ParsedStatement parsedStatement = mockParsedStatement();
    ReadWriteTransaction transaction = mockTransaction();
    AbortedException abortedException = mock(AbortedException.class);
    ResultSet initialResult = spy(createStringResultSet());
    ResultSet matchingRetry = spy(createStringResultSet());
    ResultSet nonEmptyRetry = spy(createStringResultSet("inserted"));
    when(transaction.internalExecuteQuery(parsedStatement, AnalyzeMode.NONE))
        .thenReturn(matchingRetry, nonEmptyRetry);

    try (ChecksumResultSet resultSet =
        new ChecksumResultSet(
            transaction,
            DirectExecuteResultSet.ofResultSet(initialResult),
            parsedStatement,
            AnalyzeMode.NONE)) {
      assertFalse(resultSet.next());
      assertFalse(resultSet.next());
      assertFalse(resultSet.next());

      resultSet.retry(abortedException);
      verify(initialResult).close();
      verify(matchingRetry, never()).close();
      assertFalse(resultSet.next());

      assertThrows(
          AbortedDueToConcurrentModificationException.class,
          () -> resultSet.retry(abortedException));
      verify(nonEmptyRetry).close();
    }
    verify(matchingRetry).close();
  }

  @Test
  public void testRetrySucceedsAfterRepeatedNextCallsPastEofWhenClosed() {
    ParsedStatement parsedStatement = mockParsedStatement();
    ReadWriteTransaction transaction = mockTransaction();
    AbortedException abortedException = mock(AbortedException.class);
    ResultSet initialResult = spy(createStringResultSet("value1"));
    ResultSet retryResult = spy(createStringResultSet("value1"));
    when(transaction.internalExecuteQuery(parsedStatement, AnalyzeMode.NONE))
        .thenReturn(retryResult);

    try (ChecksumResultSet resultSet =
        new ChecksumResultSet(
            transaction,
            DirectExecuteResultSet.ofResultSet(initialResult),
            parsedStatement,
            AnalyzeMode.NONE)) {
      assertTrue(resultSet.next());
      assertFalse(resultSet.next());
      assertFalse(resultSet.next());
      resultSet.close();
      verify(initialResult).close();

      SpannerException closedException = assertThrows(SpannerException.class, resultSet::next);
      assertEquals(ErrorCode.FAILED_PRECONDITION, closedException.getErrorCode());

      resultSet.retry(abortedException);
      verify(retryResult).close();
    }
  }

  @Test
  public void testRetryClosesResultSetWhenAlreadyClosed() {
    ParsedStatement parsedStatement = mockParsedStatement();
    ReadWriteTransaction transaction = mockTransaction();
    AbortedException abortedException = mock(AbortedException.class);
    ResultSet initialResult = spy(createStringResultSet("value1"));
    ResultSet retryResult = spy(createStringResultSet("value1"));
    when(transaction.internalExecuteQuery(parsedStatement, AnalyzeMode.NONE))
        .thenReturn(retryResult);

    try (ChecksumResultSet resultSet =
        new ChecksumResultSet(
            transaction,
            DirectExecuteResultSet.ofResultSet(initialResult),
            parsedStatement,
            AnalyzeMode.NONE)) {
      assertTrue(resultSet.next());
      resultSet.close();
      verify(initialResult).close();

      resultSet.retry(abortedException);
      verify(retryResult).close();
    }
  }

  @Test
  public void testRetryClosesResultSetOnMismatchWhenAlreadyClosed() {
    ParsedStatement parsedStatement = mockParsedStatement();
    ReadWriteTransaction transaction = mockTransaction();
    AbortedException abortedException = mock(AbortedException.class);
    ResultSet initialResult = spy(createStringResultSet("value1"));
    ResultSet retryResult = spy(createStringResultSet("different"));
    when(transaction.internalExecuteQuery(parsedStatement, AnalyzeMode.NONE))
        .thenReturn(retryResult);

    try (ChecksumResultSet resultSet =
        new ChecksumResultSet(
            transaction,
            DirectExecuteResultSet.ofResultSet(initialResult),
            parsedStatement,
            AnalyzeMode.NONE)) {
      assertTrue(resultSet.next());
      resultSet.close();
      verify(initialResult).close();

      assertThrows(
          AbortedDueToConcurrentModificationException.class,
          () -> resultSet.retry(abortedException));
      verify(retryResult).close();
    }
  }

  @Test
  public void testRetryReplacesDelegateWhenOpenAndMatching() {
    ParsedStatement parsedStatement = mockParsedStatement();
    ReadWriteTransaction transaction = mockTransaction();
    AbortedException abortedException = mock(AbortedException.class);
    ResultSet initialResult = spy(createStringResultSet("value1", "value2"));
    ResultSet retryResult = spy(createStringResultSet("value1", "value2"));
    when(transaction.internalExecuteQuery(parsedStatement, AnalyzeMode.NONE))
        .thenReturn(retryResult);

    try (ChecksumResultSet resultSet =
        new ChecksumResultSet(
            transaction,
            DirectExecuteResultSet.ofResultSet(initialResult),
            parsedStatement,
            AnalyzeMode.NONE)) {
      assertTrue(resultSet.next());
      resultSet.retry(abortedException);
      verify(initialResult).close();
      verify(retryResult, never()).close();

      assertTrue(resultSet.next());
      assertEquals("value2", resultSet.getString(0));
      assertFalse(resultSet.next());
    }
    verify(retryResult).close();
  }

  @Test
  public void testRetryClosesResultSetOnMidRetrySpannerException() {
    ParsedStatement parsedStatement = mockParsedStatement();
    ReadWriteTransaction transaction = mockTransaction();
    AbortedException abortedException = mock(AbortedException.class);
    ResultSet initialResult = spy(createStringResultSet("value1", "value2"));
    ResultSet retryResult = spy(createStringResultSet("value1", "value2"));
    doCallRealMethod()
        .doThrow(
            SpannerExceptionFactory.newSpannerException(ErrorCode.INVALID_ARGUMENT, "query error"))
        .when(retryResult)
        .next();
    when(transaction.internalExecuteQuery(parsedStatement, AnalyzeMode.NONE))
        .thenReturn(retryResult);

    try (ChecksumResultSet resultSet =
        new ChecksumResultSet(
            transaction,
            DirectExecuteResultSet.ofResultSet(initialResult),
            parsedStatement,
            AnalyzeMode.NONE)) {
      assertTrue(resultSet.next());
      assertTrue(resultSet.next());
      assertThrows(
          AbortedDueToConcurrentModificationException.class,
          () -> resultSet.retry(abortedException));
      verify(retryResult).close();
    }
    verify(initialResult).close();
  }

  @Test
  public void testRetryClosesResultSetOnMidRetryAbortedException() {
    ParsedStatement parsedStatement = mockParsedStatement();
    ReadWriteTransaction transaction = mockTransaction();
    AbortedException initialAborted = mock(AbortedException.class);
    AbortedException retryAborted = mock(AbortedException.class);
    ResultSet initialResult = spy(createStringResultSet("value1", "value2"));
    ResultSet retryResult = spy(createStringResultSet("value1", "value2"));
    doCallRealMethod().doThrow(retryAborted).when(retryResult).next();
    when(transaction.internalExecuteQuery(parsedStatement, AnalyzeMode.NONE))
        .thenReturn(retryResult);

    try (ChecksumResultSet resultSet =
        new ChecksumResultSet(
            transaction,
            DirectExecuteResultSet.ofResultSet(initialResult),
            parsedStatement,
            AnalyzeMode.NONE)) {
      assertTrue(resultSet.next());
      assertTrue(resultSet.next());
      AbortedException thrown =
          assertThrows(AbortedException.class, () -> resultSet.retry(initialAborted));
      assertSame(retryAborted, thrown);
      verify(retryResult).close();
    }
    verify(initialResult).close();
  }

  private static String repeatChar(char character, int count) {
    char[] chars = new char[count];
    Arrays.fill(chars, character);
    return new String(chars);
  }

  private static byte[] expectedStringRowsChecksum(byte[]... encodedRows) throws Exception {
    MessageDigest digest = MessageDigest.getInstance("MD5");
    digest.update(Type.string().toString().getBytes(StandardCharsets.UTF_8));
    for (byte[] encodedRow : encodedRows) {
      digest.update((byte) KindCase.STRING_VALUE.getNumber());
      digest.update(encodedRow);
    }
    return digest.digest();
  }

  private ChecksumResultSet createStringValChecksumResultSet(String... values) {
    ParsedStatement parsedStatement = mockParsedStatement();
    ReadWriteTransaction transaction = mockTransaction();
    ResultSet queryResult = createStringResultSet(values);
    return new ChecksumResultSet(
        transaction,
        DirectExecuteResultSet.ofResultSet(queryResult),
        parsedStatement,
        AnalyzeMode.NONE);
  }

  private static ResultSet createStringResultSet(String... values) {
    Type type = Type.struct(StructField.of("stringVal", Type.string()));
    ImmutableList.Builder<Struct> rows = ImmutableList.builder();
    for (String value : values) {
      rows.add(Struct.newBuilder().set("stringVal").to(value).build());
    }
    return ResultSets.forRows(type, rows.build());
  }

  private static ParsedStatement mockParsedStatement() {
    ParsedStatement parsedStatement = mock(ParsedStatement.class);
    Statement statement = Statement.of("select * from foo");
    when(parsedStatement.getStatement()).thenReturn(statement);
    return parsedStatement;
  }

  private static ReadWriteTransaction mockTransaction() {
    ReadWriteTransaction transaction = mock(ReadWriteTransaction.class);
    when(transaction.runWithRetry(any(Callable.class)))
        .thenAnswer(invocationOnMock -> ((Callable<?>) invocationOnMock.getArgument(0)).call());
    when(transaction.getStatementExecutor()).thenReturn(mock(StatementExecutor.class));
    return transaction;
  }
}

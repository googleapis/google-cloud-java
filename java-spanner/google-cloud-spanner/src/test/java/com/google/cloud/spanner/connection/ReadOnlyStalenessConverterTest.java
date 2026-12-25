/*
 * Copyright 2019 Google LLC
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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

import com.google.cloud.Timestamp;
import com.google.cloud.spanner.Dialect;
import com.google.cloud.spanner.TimestampBound;
import com.google.cloud.spanner.connection.ClientSideStatementImpl.CompileException;
import com.google.cloud.spanner.connection.ClientSideStatementValueConverters.ReadOnlyStalenessConverter;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;
import org.junit.runners.Parameterized.Parameter;
import org.junit.runners.Parameterized.Parameters;

@RunWith(Parameterized.class)
public class ReadOnlyStalenessConverterTest {
  @Parameter public Dialect dialect;

  @Parameters(name = "dialect = {0}")
  public static Object[] data() {
    return Dialect.values();
  }

  static String getAllowedValues(
      Class<? extends ClientSideStatementValueConverter<?>> converterClass, Dialect dialect)
      throws CompileException {
    Set<ClientSideStatementImpl> statements =
        ClientSideStatements.getInstance(dialect).getCompiledStatements();
    for (ClientSideStatementImpl statement : statements) {
      if (statement.getSetStatement() != null
          && converterClass.getName().endsWith(statement.getSetStatement().getConverterName())) {
        return statement.getSetStatement().getAllowedValues();
      }
    }
    return null;
  }

  @Test
  public void testConvert() throws CompileException {
    String allowedValues = getAllowedValues(ReadOnlyStalenessConverter.class, dialect);
    assertNotNull(allowedValues);
    assertEquals(allowedValues, ReadOnlyStalenessConverter.ALLOWED_VALUES);

    assertConvert(new ReadOnlyStalenessConverter(allowedValues));
    assertConvert(ReadOnlyStalenessConverter.INSTANCE);
  }

  private static void assertConvert(ReadOnlyStalenessConverter converter) {
    assertEquals(TimestampBound.strong(), converter.convert("strong"));
    assertEquals(TimestampBound.strong(), converter.convert("Strong"));
    assertEquals(TimestampBound.strong(), converter.convert("STRONG"));

    assertEquals(
        TimestampBound.ofReadTimestamp(Timestamp.parseTimestamp("2018-10-01T23:11:15.10001Z")),
        converter.convert("read_timestamp 2018-10-01T23:11:15.10001Z"));
    assertEquals(
        TimestampBound.ofReadTimestamp(Timestamp.parseTimestamp("2018-10-01T23:11:15.999Z")),
        converter.convert("Read_Timestamp 2018-10-01T23:11:15.999Z"));
    assertEquals(
        TimestampBound.ofReadTimestamp(Timestamp.parseTimestamp("2018-10-01T23:11:15.1000Z")),
        converter.convert("READ_TIMESTAMP 2018-10-01T23:11:15.1000Z"));
    assertEquals(
        TimestampBound.ofReadTimestamp(Timestamp.parseTimestamp("2018-10-01T23:11:15Z")),
        converter.convert("READ_TIMESTAMP 2018-10-01t23:11:15z"));
    assertEquals(
        TimestampBound.ofReadTimestamp(Timestamp.parseTimestamp("2018-10-01T21:11:15Z")),
        converter.convert("READ_TIMESTAMP 2018-10-01T23:11:15+02:00"));
    assertEquals(
        TimestampBound.ofReadTimestamp(Timestamp.parseTimestamp("2018-10-02T04:41:15Z")),
        converter.convert("READ_TIMESTAMP 2018-10-01T23:11:15-05:30"));
    assertEquals(
        TimestampBound.ofReadTimestamp(Timestamp.parseTimestamp("2018-10-01T23:11:15.999999999Z")),
        converter.convert("read_timestamp    2018-10-01T23:11:15.999999999Z"));
    assertEquals(
        TimestampBound.ofReadTimestamp(Timestamp.parseTimestamp("2018-10-01T23:11:15.10001Z")),
        converter.convert("read_timestamp\t2018-10-01T23:11:15.10001Z"));
    assertNull(converter.convert("read_timestamp\n2018-10-01T23:11:15.10001Z"));
    assertNull(converter.convert("read_timestamp 2018-10-01T23:11:    15.10001Z"));

    assertEquals(
        TimestampBound.ofMinReadTimestamp(Timestamp.parseTimestamp("2018-10-01T23:11:15.10001Z")),
        converter.convert("min_read_timestamp 2018-10-01T23:11:15.10001Z"));
    assertEquals(
        TimestampBound.ofMinReadTimestamp(Timestamp.parseTimestamp("2018-10-01T23:11:15.999Z")),
        converter.convert("Min_Read_Timestamp 2018-10-01T23:11:15.999Z"));
    assertEquals(
        TimestampBound.ofMinReadTimestamp(Timestamp.parseTimestamp("2018-10-01T23:11:15.1000Z")),
        converter.convert("MIN_READ_TIMESTAMP 2018-10-01T23:11:15.1000Z"));
    assertEquals(
        TimestampBound.ofMinReadTimestamp(Timestamp.parseTimestamp("2018-10-01T23:11:15Z")),
        converter.convert("MIN_READ_TIMESTAMP 2018-10-01t23:11:15z"));
    assertEquals(
        TimestampBound.ofMinReadTimestamp(Timestamp.parseTimestamp("2018-10-01T21:11:15Z")),
        converter.convert("MIN_READ_TIMESTAMP 2018-10-01T23:11:15+02:00"));
    assertEquals(
        TimestampBound.ofMinReadTimestamp(
            Timestamp.parseTimestamp("2018-10-01T23:11:15.999999999Z")),
        converter.convert("min_read_timestamp    2018-10-01T23:11:15.999999999Z"));
    assertEquals(
        TimestampBound.ofMinReadTimestamp(Timestamp.parseTimestamp("2018-10-01T23:11:15.10001Z")),
        converter.convert("min_read_timestamp\t2018-10-01T23:11:15.10001Z"));
    assertNull(converter.convert("min_read_timestamp\n2018-10-01T23:11:15.10001Z"));

    assertEquals(
        TimestampBound.ofExactStaleness(10L, TimeUnit.SECONDS),
        converter.convert("exact_staleness 10s"));
    assertEquals(
        TimestampBound.ofExactStaleness(10L, TimeUnit.SECONDS),
        converter.convert("exact_staleness\t10s"));
    assertEquals(
        TimestampBound.ofExactStaleness(100L, TimeUnit.MILLISECONDS),
        converter.convert("Exact_Staleness 100ms"));
    assertEquals(
        TimestampBound.ofExactStaleness(99999L, TimeUnit.MICROSECONDS),
        converter.convert("EXACT_STALENESS 99999us"));
    assertEquals(
        TimestampBound.ofExactStaleness(999999999L, TimeUnit.NANOSECONDS),
        converter.convert("exact_staleness 999999999ns"));
    assertEquals(
        TimestampBound.ofExactStaleness(Long.MAX_VALUE, TimeUnit.NANOSECONDS),
        converter.convert("exact_staleness " + Long.MAX_VALUE + "ns"));

    assertEquals(
        TimestampBound.ofMaxStaleness(10L, TimeUnit.SECONDS),
        converter.convert("max_staleness 10s"));
    assertEquals(
        TimestampBound.ofMaxStaleness(10L, TimeUnit.SECONDS),
        converter.convert("max_staleness\t10s"));
    assertEquals(
        TimestampBound.ofMaxStaleness(100L, TimeUnit.MILLISECONDS),
        converter.convert("Max_Staleness 100ms"));
    assertEquals(
        TimestampBound.ofMaxStaleness(99999L, TimeUnit.MICROSECONDS),
        converter.convert("MAX_STALENESS 99999us"));
    assertEquals(
        TimestampBound.ofMaxStaleness(999999999L, TimeUnit.NANOSECONDS),
        converter.convert("max_staleness 999999999ns"));
    assertEquals(
        TimestampBound.ofMaxStaleness(Long.MAX_VALUE, TimeUnit.NANOSECONDS),
        converter.convert("max_staleness " + Long.MAX_VALUE + "ns"));

    assertNull(converter.convert(""));
    assertNull(converter.convert(" "));
    assertNull(converter.convert("'STRONG'"));
    assertNull(converter.convert("random string"));
    assertNull(converter.convert("read_timestamp"));
    assertNull(converter.convert("min_read_timestamp"));
    assertNull(converter.convert("exact_staleness"));
    assertNull(converter.convert("max_staleness"));
  }
}

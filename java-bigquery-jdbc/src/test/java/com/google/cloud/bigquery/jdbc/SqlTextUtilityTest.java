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
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.google.cloud.bigquery.exception.BigQueryJdbcException;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

public class SqlTextUtilityTest {

  private static Stream<Arguments> placeholderCases() {
    return Stream.of(
        Arguments.of("", 0),
        Arguments.of("SELECT ?", 1),
        Arguments.of("UPDATE t SET a = a - ?, b = b / ? WHERE id = ?", 3),
        Arguments.of("SELECT '?', \"?\", `?`", 0),
        Arguments.of("SELECT '\\'?', '\\\\'?, ?", 2),
        Arguments.of("SELECT r'\\'?', ?", 1),
        Arguments.of("SELECT r'a\\\n?', ?", 1),
        Arguments.of("SELECT r'a\\\r\n?', ?", 1),
        Arguments.of("SELECT '''a'b?''', \"\"\"c\"d?\"\"\", ?", 1),
        Arguments.of("SELECT '''\\'''?''', ?", 1),
        Arguments.of("SELECT ? -- ?\n, ? # ?\r\n, /* ? /* inner */ ?", 3),
        Arguments.of("SELECT * FROM t WHERE name = 'O'Brien' AND id = ? AND kind = 'x'", 1),
        Arguments.of("SELECT 'unterminated ?", 1),
        Arguments.of("SELECT /* unterminated ?", 1));
  }

  @ParameterizedTest
  @MethodSource("placeholderCases")
  public void testCountPositionalPlaceholders(String sql, int expectedCount) {
    assertEquals(expectedCount, SqlTextUtility.countPositionalPlaceholders(sql));
  }

  private static Stream<Arguments> validTerminationCases() {
    return Stream.of(
        Arguments.of("INSERT INTO t VALUES (?)", "INSERT INTO t VALUES (?);"),
        Arguments.of("INSERT INTO t VALUES (?);", "INSERT INTO t VALUES (?);"),
        Arguments.of(
            "INSERT INTO t VALUES (?); /* comment */", "INSERT INTO t VALUES (?); /* comment */"),
        Arguments.of("INSERT INTO t VALUES (?) -- note;", "INSERT INTO t VALUES (?) -- note;\n;"),
        Arguments.of("INSERT INTO t VALUES (?); -- note", "INSERT INTO t VALUES (?); -- note\n"),
        Arguments.of("INSERT INTO t VALUES (?); -- note\n", "INSERT INTO t VALUES (?); -- note\n"),
        Arguments.of(
            "INSERT INTO t VALUES (?) -- note\r\n", "INSERT INTO t VALUES (?) -- note\r\n;"),
        Arguments.of("INSERT INTO t VALUES (?) # hash", "INSERT INTO t VALUES (?) # hash\n;"),
        Arguments.of("SELECT '--', '#', ';'", "SELECT '--', '#', ';';"),
        Arguments.of("SELECT ''", "SELECT '';"),
        Arguments.of("SELECT '''\\\\'''", "SELECT '''\\\\''';"),
        Arguments.of("SELECT '''a\nb'''", "SELECT '''a\nb''';"));
  }

  @ParameterizedTest
  @MethodSource("validTerminationCases")
  public void testTerminateStatement_valid(String sql, String expected) throws Exception {
    assertEquals(expected, SqlTextUtility.terminateStatement(sql));
  }

  @ParameterizedTest
  @MethodSource("unterminatedCases")
  public void testTerminateStatement_rejectsUnterminatedConstructs(String sql) {
    assertThrows(BigQueryJdbcException.class, () -> SqlTextUtility.terminateStatement(sql));
  }

  private static Stream<Arguments> unterminatedCases() {
    return Stream.of(
        Arguments.of("INSERT INTO t SELECT '"),
        Arguments.of("INSERT INTO t SELECT 'abc\\"),
        Arguments.of("INSERT INTO t SELECT 'abc\\'"),
        Arguments.of("INSERT INTO t SELECT 'abc\n-- '"),
        Arguments.of("INSERT INTO t SELECT \"abc\rdef\""),
        Arguments.of("INSERT INTO t SELECT \"unclosed"),
        Arguments.of("INSERT INTO t SELECT `unclosed"),
        Arguments.of("INSERT INTO t SELECT '''unclosed"),
        Arguments.of("INSERT INTO t SELECT '''\\'''"),
        Arguments.of("INSERT INTO t VALUES (?) /* unclosed"));
  }
}

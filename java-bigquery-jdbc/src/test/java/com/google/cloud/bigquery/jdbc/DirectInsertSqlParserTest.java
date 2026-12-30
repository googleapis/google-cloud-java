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
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.ResourceLock;
import org.junit.jupiter.api.parallel.Resources;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

public class DirectInsertSqlParserTest {

  static Stream<Arguments> validStatements() {
    return Stream.of(
        Arguments.of("INSERT INTO t VALUES (?)", 1, null),
        Arguments.of("insert t values (?, ?)", 2, null),
        Arguments.of("INSERT INTOt VALUES (?)", 1, null),
        Arguments.of("INSERT INTO 123ds.456t-1 VALUES (?)", 1, null),
        Arguments.of("INSERT INTO `p.ds`.t VALUES (?)", 1, null),
        Arguments.of("INSERT INTO `p.ds.t` VALUES (?)", 1, null),
        Arguments.of("INSERT INTO p.`ds`.`t` VALUES (?)", 1, null),
        Arguments.of("INSERT INTO t(b, a)VALUES(?,?);", 2, Arrays.asList("b", "a")),
        Arguments.of(
            "/* lead */ INSERT -- c1\n INTO ds.t # c2\n (`c-1`, `c.2`, `c-é`) VALUES (?, ?, ?) ;"
                + " -- tail",
            3,
            Arrays.asList("c-1", "c.2", "c-é")),
        Arguments.of("INSERT INTO ds.t-- (b,a)\nVALUES (?,?)", 2, null),
        Arguments.of("INSERT INTO ds.t VALUES (?); /* done */", 1, null),
        Arguments.of("INSERT INTO ds.t (a) VALUES (?/*c*/)", 1, Collections.singletonList("a")));
  }

  @ParameterizedTest
  @MethodSource("validStatements")
  public void testParse_acceptsDirectInsert(
      String sql, int expectedPlaceholders, List<String> expectedColumns) {
    DirectInsertSqlParser.Shape shape = DirectInsertSqlParser.parse(sql);
    assertNotNull(shape, sql);
    assertEquals(expectedPlaceholders, shape.placeholderCount);
    assertEquals(expectedColumns, shape.columnNames);
  }

  @ParameterizedTest
  @ValueSource(
      strings = {
        "",
        "SELECT ?",
        "INSERT INTO",
        "INSERT INTO t VALUES ()",
        "INSERT INTO t () VALUES ()",
        "INSERT INTO t VALUES (UDF(CAST(? AS STRING), 'XXXXXX'))",
        "INSERT INTO t (a) VALUES (UPPER(RTRIM(?)))",
        "INSERT INTO t VALUES ((?))",
        "INSERT INTO t VALUES (1)",
        "INSERT INTO t VALUES (NULL)",
        "INSERT INTO t VALUES (DEFAULT)",
        "INSERT INTO t VALUES (@p)",
        "INSERT INTO t VALUES (:p)",
        "INSERT INTO t VALUES ($1)",
        "INSERT INTO t VALUES (??)",
        "INSERT INTO t VALUES (?,)",
        "INSERT INTO t VALUES (?), (?)",
        "INSERT INTO t SELECT ?",
        "INSERT INTO t (a, b) VALUES (?)",
        "INSERT INTO t (a) VALUES (?, ?)",
        "INSERT INTO t (a,) VALUES (?)",
        "INSERT INTO t (s.a) VALUES (?)",
        "INSERT INTO t (1a) VALUES (?)",
        "INSERT INTO t (``) VALUES (?)",
        "INSERT INTO t (`a\\b`) VALUES (?)",
        "INSERT INTO t (`a\nb`) VALUES (?)",
        "INSERT INTO t (`unclosed) VALUES (?)",
        "INSERT INTO _SESSION.t VALUES (?)",
        "INSERT INTO p._session.t VALUES (?)",
        "INSERT INTO `p._SESSION.t` VALUES (?)",
        "INSERT INTO `_SeSsIoN` VALUES (?)",
        "INSERT INTO a.b.c.d VALUES (?)",
        "INSERT INTO `a.b.c.d` VALUES (?)",
        "INSERT INTO `a.b.c`.d VALUES (?)",
        "INSERT INTO `a..b` VALUES (?)",
        "INSERT INTO `` VALUES (?)",
        "INSERT INTO ds. t VALUES (?)",
        "INSERT INTO ds .t VALUES (?)",
        "INSERT INTO `a:b.ds.t` VALUES (?)",
        "INSERT INTO `ds.t$20260101` VALUES (?)",
        "INSERT INTO ds.t$20260101 VALUES (?)",
        "INSERT INTO `ds.t@123` VALUES (?)",
        "INSERT INTO ds.t@123 VALUES (?)",
        "INSERT INTO `ds\\t` VALUES (?)",
        "INSERT INTO ds.t /* unclosed",
        "INSERT INTO ds.t VALUES (?) /* unclosed",
        "INSERT INTO ds.t VALUES (?);;",
        "INSERT INTO ds.t VALUES (?); SELECT 1",
        "\u0130NSERT INTO ds.t VALUES (?)"
      })
  public void testParse_rejectsNonDirectInsert(String sql) {
    assertNull(DirectInsertSqlParser.parse(sql), sql);
  }

  @Test
  @ResourceLock(Resources.LOCALE)
  public void testParse_asciiKeywordMatchingUnderTurkishLocale() {
    Locale previous = Locale.getDefault();
    try {
      Locale.setDefault(Locale.forLanguageTag("tr-TR"));
      assertNotNull(DirectInsertSqlParser.parse("insert into ds.t values (?)"));
      assertNull(DirectInsertSqlParser.parse("\u0131nsert into ds.t values (?)"));
      assertNull(DirectInsertSqlParser.parse("\u0130NSERT INTO ds.t VALUES (?)"));
    } finally {
      Locale.setDefault(previous);
    }
  }
}

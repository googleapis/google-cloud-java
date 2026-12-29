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

import com.google.cloud.bigquery.exception.BigQueryJdbcException;
import java.util.OptionalInt;

/**
 * Lexical SQL scanning utilities for BigQuery GoogleSQL statements.
 *
 * <p>Covers quoted literals, backticked identifiers, {@code --} / {@code #} line comments, and
 * non-nested {@code /* ... * /} block comments. Does not interpret SQL grammar constructs such as
 * {@code MATCH_RECOGNIZE} pattern quantifiers.
 */
final class SqlTextUtility {

  private SqlTextUtility() {}

  static int countPositionalPlaceholders(String sql) {
    int count = 0;
    int len = sql.length();
    for (int i = 0; i < len; ) {
      char ch = sql.charAt(i);
      if (isLineCommentStart(sql, i, ch)) {
        i = skipLineComment(sql, i, ch);
      } else if (isBlockCommentStart(sql, i, ch) || isDelimitedStart(ch)) {
        OptionalInt next =
            isDelimitedStart(ch) ? skipDelimited(sql, i, ch) : skipBlockComment(sql, i + 2);
        if (!next.isPresent()) {
          // Malformed quotes/comments can invert later string delimiters; preserve the legacy
          // raw '?' count in linear time instead of miscounting later '?' placeholders.
          return (int) sql.chars().filter(c -> c == '?').count();
        }
        i = next.getAsInt();
      } else {
        if (ch == '?') {
          count++;
        }
        i++;
      }
    }
    return count;
  }

  static String terminateStatement(String sql) throws BigQueryJdbcException {
    int len = sql.length();
    boolean endsWithSemicolon = false;
    for (int i = 0; i < len; ) {
      char ch = sql.charAt(i);
      if (Character.isWhitespace(ch)) {
        i++;
      } else if (isLineCommentStart(sql, i, ch)) {
        int next = skipLineComment(sql, i, ch);
        if (next == len) {
          // Only add a newline when an open EOF line comment (-- or #) would swallow what follows.
          return endsWithSemicolon ? sql + "\n" : sql + "\n;";
        }
        i = next;
      } else if (isBlockCommentStart(sql, i, ch)) {
        i =
            skipBlockComment(sql, i + 2)
                .orElseThrow(
                    () ->
                        new BigQueryJdbcException(
                            "Unterminated block comment in SQL batch statement."));
      } else if (isDelimitedStart(ch)) {
        i =
            skipDelimited(sql, i, ch)
                .orElseThrow(
                    () ->
                        new BigQueryJdbcException(
                            "Unterminated string or identifier literal in SQL batch statement."));
        endsWithSemicolon = false;
      } else {
        endsWithSemicolon = (ch == ';');
        i++;
      }
    }
    return endsWithSemicolon ? sql : sql + ";";
  }

  private static boolean isLineCommentStart(String sql, int i, char ch) {
    return (ch == '-' && i + 1 < sql.length() && sql.charAt(i + 1) == '-') || ch == '#';
  }

  private static boolean isBlockCommentStart(String sql, int i, char ch) {
    return ch == '/' && i + 1 < sql.length() && sql.charAt(i + 1) == '*';
  }

  private static boolean isDelimitedStart(char ch) {
    return ch == '\'' || ch == '"' || ch == '`';
  }

  private static boolean isTripleQuoted(String sql, int i, char ch) {
    return (ch == '\'' || ch == '"')
        && i + 2 < sql.length()
        && sql.charAt(i + 1) == ch
        && sql.charAt(i + 2) == ch;
  }

  private static int skipLineComment(String sql, int i, char ch) {
    int len = sql.length();
    int j = i + (ch == '#' ? 1 : 2);
    while (j < len) {
      char c = sql.charAt(j);
      if (c == '\r' || c == '\n') {
        return j;
      }
      j++;
    }
    return len;
  }

  private static OptionalInt skipBlockComment(String sql, int contentStart) {
    int close = sql.indexOf("*/", contentStart);
    return close == -1 ? OptionalInt.empty() : OptionalInt.of(close + 2);
  }

  // r, b, rb, and br literals need no special case: they close on the same delimiter, and a
  // backslash-escaped delimiter does not close them.
  private static OptionalInt skipDelimited(String sql, int i, char ch) {
    int len = sql.length();
    if (isTripleQuoted(sql, i, ch)) {
      for (int j = i + 3; j < len; ) {
        char c = sql.charAt(j);
        if (c == '\\') {
          j += 2;
        } else if (c == ch && j + 2 < len && sql.charAt(j + 1) == ch && sql.charAt(j + 2) == ch) {
          return OptionalInt.of(j + 3);
        } else {
          j++;
        }
      }
      return OptionalInt.empty();
    }
    // Single-line literals and quoted identifiers cannot contain unescaped newlines; escaped
    // newlines remain valid in raw strings (r'...', r"...").
    for (int j = i + 1; j < len; ) {
      char c = sql.charAt(j);
      if (c == '\r' || c == '\n') {
        return OptionalInt.empty();
      }
      if (c == '\\') {
        j += sql.startsWith("\r\n", j + 1) ? 3 : 2;
      } else if (c == ch) {
        return OptionalInt.of(j + 1);
      } else {
        j++;
      }
    }
    return OptionalInt.empty();
  }
}

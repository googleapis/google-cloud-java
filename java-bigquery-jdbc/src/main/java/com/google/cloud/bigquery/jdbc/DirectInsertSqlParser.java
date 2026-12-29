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

import com.google.common.base.Ascii;
import com.google.common.base.Splitter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.OptionalInt;

/**
 * Strict, regex-free recognizer for single-row {@code INSERT [INTO] table [(cols)] VALUES (?, ...)}
 * statements eligible for Storage Write API routing. Returns {@code null} for expressions, UDFs,
 * literals, {@code _SESSION} targets, decorators, backslash escapes, or multi-row statements.
 */
final class DirectInsertSqlParser {
  static final class Shape {
    final int placeholderCount;
    final List<String> columnNames;

    Shape(int placeholderCount, List<String> columnNames) {
      this.placeholderCount = placeholderCount;
      this.columnNames = columnNames;
    }
  }

  private static final Splitter DOT_SPLITTER = Splitter.on('.');
  private final String sql;
  private int pos;

  private DirectInsertSqlParser(String sql) {
    this.sql = sql;
  }

  static Shape parse(String sql) {
    return new DirectInsertSqlParser(sql).parseInsert();
  }

  private Shape parseInsert() {
    if (!matchKeyword("INSERT")) {
      return null;
    }
    matchKeyword("INTO");
    if (!parseTablePath()) {
      return null;
    }
    List<String> columns = null;
    if (consume('(')) {
      columns = parseColumnList();
      if (columns == null) {
        return null;
      }
    }
    if (!matchKeyword("VALUES") || !consume('(')) {
      return null;
    }
    int placeholders = 0;
    do {
      if (!consume('?')) {
        return null;
      }
      placeholders++;
    } while (consume(','));
    if (!consume(')') || (columns != null && columns.size() != placeholders)) {
      return null;
    }
    consume(';');
    return skipTrivia() && pos == sql.length() ? new Shape(placeholders, columns) : null;
  }

  private boolean parseTablePath() {
    if (!skipTrivia()) {
      return false;
    }
    int parts = 0;
    while (true) {
      int added = readTableSegment();
      parts += added;
      if (added == 0 || parts > 3) {
        return false;
      }
      if (pos >= sql.length() || sql.charAt(pos) != '.') {
        return true;
      }
      pos++;
    }
  }

  private int readTableSegment() {
    if (pos >= sql.length()) {
      return 0;
    }
    if (sql.charAt(pos) == '`') {
      String quoted = readBacktick(true);
      if (quoted == null) {
        return 0;
      }
      int count = 0;
      for (String part : DOT_SPLITTER.split(quoted)) {
        if (part.isEmpty() || Ascii.equalsIgnoreCase(part, "_SESSION")) {
          return 0;
        }
        count++;
      }
      return count;
    }
    String ident = readUnquoted(true);
    return ident == null || Ascii.equalsIgnoreCase(ident, "_SESSION") ? 0 : 1;
  }

  private List<String> parseColumnList() {
    List<String> cols = new ArrayList<>();
    do {
      if (!skipTrivia() || pos >= sql.length()) {
        return null;
      }
      String col = sql.charAt(pos) == '`' ? readBacktick(false) : readUnquoted(false);
      if (col == null) {
        return null;
      }
      cols.add(col);
    } while (consume(','));
    return consume(')') ? Collections.unmodifiableList(cols) : null;
  }

  private String readUnquoted(boolean tablePart) {
    char first = sql.charAt(pos);
    if (tablePart ? !isIdentPart(first) : !isColStart(first)) {
      return null;
    }
    int start = pos++;
    while (pos < sql.length()) {
      char c = sql.charAt(pos);
      if (tablePart && c == '-' && pos + 1 < sql.length() && sql.charAt(pos + 1) == '-') {
        break;
      }
      if (!isIdentPart(c) && (!tablePart || c != '-')) {
        break;
      }
      pos++;
    }
    return sql.substring(start, pos);
  }

  private String readBacktick(boolean tablePath) {
    int start = ++pos;
    while (pos < sql.length()) {
      char c = sql.charAt(pos);
      if (c == '`') {
        return pos == start ? null : sql.substring(start, pos++);
      }
      if (c == '\\'
          || c == '\r'
          || c == '\n'
          || (tablePath && (c == ':' || c == '$' || c == '@'))) {
        return null;
      }
      pos++;
    }
    return null;
  }

  private boolean consume(char expected) {
    if (!skipTrivia() || pos >= sql.length() || sql.charAt(pos) != expected) {
      return false;
    }
    pos++;
    return true;
  }

  private boolean skipTrivia() {
    int len = sql.length();
    while (pos < len) {
      char ch = sql.charAt(pos);
      if (Character.isWhitespace(ch)) {
        pos++;
      } else if (SqlTextUtility.isLineCommentStart(sql, pos, ch)) {
        pos = SqlTextUtility.skipLineComment(sql, pos, ch);
      } else if (SqlTextUtility.isBlockCommentStart(sql, pos, ch)) {
        OptionalInt end = SqlTextUtility.skipBlockComment(sql, pos + 2);
        if (!end.isPresent()) {
          return false;
        }
        pos = end.getAsInt();
      } else {
        return true;
      }
    }
    return true;
  }

  private boolean matchKeyword(String upperKeyword) {
    if (!skipTrivia() || pos + upperKeyword.length() > sql.length()) {
      return false;
    }
    int end = pos + upperKeyword.length();
    if (!Ascii.equalsIgnoreCase(sql.substring(pos, end), upperKeyword)
        || (end < sql.length() && isIdentPart(sql.charAt(end)))) {
      return false;
    }
    pos = end;
    return true;
  }

  private static boolean isColStart(char c) {
    return (c >= 'A' && c <= 'Z') || (c >= 'a' && c <= 'z') || c == '_';
  }

  private static boolean isIdentPart(char c) {
    return isColStart(c) || (c >= '0' && c <= '9');
  }
}

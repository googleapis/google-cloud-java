/*
 * Copyright 2026 Google LLC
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

package com.google.cloud.spanner.jdbc;

import com.google.common.collect.ImmutableList;
import com.google.rpc.Code;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.List;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

/** Represents the generated-key columns requested for a JDBC statement execution. */
@NullMarked
final class GeneratedKeysColumns {
  private enum Mode {
    NONE,
    ALL,
    COLUMNS
  }

  static final GeneratedKeysColumns NONE = new GeneratedKeysColumns(Mode.NONE, ImmutableList.of());
  static final GeneratedKeysColumns ALL = new GeneratedKeysColumns(Mode.ALL, ImmutableList.of());

  private final Mode mode;
  private final ImmutableList<String> columnNames;

  private GeneratedKeysColumns(Mode mode, ImmutableList<String> columnNames) {
    this.mode = mode;
    this.columnNames = columnNames;
  }

  static GeneratedKeysColumns of(@Nullable String @Nullable [] columnNames) throws SQLException {
    return columnNames == null ? NONE : of(Arrays.asList(columnNames));
  }

  static GeneratedKeysColumns of(List<? extends @Nullable String> columnNames) throws SQLException {
    if (columnNames.isEmpty()) {
      return NONE;
    }
    ImmutableList.Builder<String> builder =
        ImmutableList.builderWithExpectedSize(columnNames.size());
    for (String columnName : columnNames) {
      builder.add(validateColumnName(columnName));
    }
    return new GeneratedKeysColumns(Mode.COLUMNS, builder.build());
  }

  private static String validateColumnName(@Nullable String columnName) throws SQLException {
    if (columnName == null || columnName.isEmpty()) {
      throw JdbcSqlExceptionFactory.of(
          "Generated key column name cannot be null or empty", Code.INVALID_ARGUMENT);
    }
    if (columnName.indexOf('\0') >= 0) {
      throw JdbcSqlExceptionFactory.of(
          "Generated key column name cannot contain a NUL character", Code.INVALID_ARGUMENT);
    }
    return columnName;
  }

  boolean isNone() {
    return mode == Mode.NONE;
  }

  boolean isAll() {
    return mode == Mode.ALL;
  }

  ImmutableList<String> getColumnNames() {
    return columnNames;
  }
}

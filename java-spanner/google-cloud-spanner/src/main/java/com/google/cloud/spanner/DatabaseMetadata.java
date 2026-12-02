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

package com.google.cloud.spanner;

import com.google.spanner.v1.TransactionOptions.IsolationLevel;
import com.google.spanner.v1.TransactionOptions.ReadWrite.ReadLockMode;
import java.util.Locale;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

/** Database options that are read from {@code information_schema.database_options}. */
@NullMarked
final class DatabaseMetadata {
  static final String DATABASE_DIALECT_OPTION = "database_dialect";
  static final String DEFAULT_TRANSACTION_ISOLATION_OPTION = "default_transaction_isolation";
  static final String DEFAULT_READ_LOCK_MODE_OPTION = "default_read_lock_mode";

  // The values of default_transaction_isolation. Spanner accepts any case when the option is set,
  // and stores and returns these lower-case values for both GoogleSQL and PostgreSQL databases.
  static final String SERIALIZABLE_VALUE = "serializable";
  static final String REPEATABLE_READ_VALUE = "repeatable read";

  // The values of default_read_lock_mode. Spanner stores and returns these lower-case values.
  static final String OPTIMISTIC_VALUE = "optimistic";
  static final String PESSIMISTIC_VALUE = "pessimistic";

  /** Reads all the options in {@link DatabaseMetadata} with a single query. */
  static final Statement STATEMENT =
      Statement.of(
          String.format(
              "select option_name, option_value from information_schema.database_options "
                  + "where option_name in ('%s', '%s', '%s')",
              DATABASE_DIALECT_OPTION,
              DEFAULT_TRANSACTION_ISOLATION_OPTION,
              DEFAULT_READ_LOCK_MODE_OPTION));

  private final String dialect;
  private final IsolationLevel defaultIsolationLevel;
  private final @Nullable String defaultIsolationLevelValue;
  private final ReadLockMode defaultReadLockMode;
  private final @Nullable String defaultReadLockModeValue;

  private DatabaseMetadata(
      String dialect,
      IsolationLevel defaultIsolationLevel,
      @Nullable String defaultIsolationLevelValue,
      ReadLockMode defaultReadLockMode,
      @Nullable String defaultReadLockModeValue) {
    this.dialect = dialect;
    this.defaultIsolationLevel = defaultIsolationLevel;
    this.defaultIsolationLevelValue = defaultIsolationLevelValue;
    this.defaultReadLockMode = defaultReadLockMode;
    this.defaultReadLockModeValue = defaultReadLockModeValue;
  }

  /**
   * Creates a {@link DatabaseMetadata} from the result of {@link #STATEMENT}. Options that are not
   * in the result have not been set.
   */
  static DatabaseMetadata fromResultSet(ResultSet resultSet) {
    String dialect = Dialect.GOOGLE_STANDARD_SQL.name();
    IsolationLevel defaultIsolationLevel = IsolationLevel.ISOLATION_LEVEL_UNSPECIFIED;
    String defaultIsolationLevelValue = null;
    ReadLockMode defaultReadLockMode = ReadLockMode.READ_LOCK_MODE_UNSPECIFIED;
    String defaultReadLockModeValue = null;
    while (resultSet.next()) {
      switch (resultSet.getString(0)) {
        case DATABASE_DIALECT_OPTION:
          dialect = resultSet.getString(1);
          break;
        case DEFAULT_TRANSACTION_ISOLATION_OPTION:
          defaultIsolationLevelValue = resultSet.isNull(1) ? null : resultSet.getString(1);
          defaultIsolationLevel = parseIsolationLevel(defaultIsolationLevelValue);
          break;
        case DEFAULT_READ_LOCK_MODE_OPTION:
          defaultReadLockModeValue = resultSet.isNull(1) ? null : resultSet.getString(1);
          defaultReadLockMode = parseReadLockMode(defaultReadLockModeValue);
          break;
        default:
          break;
      }
    }
    return new DatabaseMetadata(
        dialect,
        defaultIsolationLevel,
        defaultIsolationLevelValue,
        defaultReadLockMode,
        defaultReadLockModeValue);
  }

  /**
   * Parses the value of the {@code default_transaction_isolation} option. {@code null} means that
   * the option has not been set and returns {@link IsolationLevel#ISOLATION_LEVEL_UNSPECIFIED}.
   * Values that are not known to this version of the client return {@link
   * IsolationLevel#UNRECOGNIZED}.
   */
  private static IsolationLevel parseIsolationLevel(@Nullable String optionValue) {
    if (optionValue == null) {
      return IsolationLevel.ISOLATION_LEVEL_UNSPECIFIED;
    }
    switch (optionValue.toLowerCase(Locale.ROOT)) {
      case SERIALIZABLE_VALUE:
        return IsolationLevel.SERIALIZABLE;
      case REPEATABLE_READ_VALUE:
        return IsolationLevel.REPEATABLE_READ;
      default:
        return IsolationLevel.UNRECOGNIZED;
    }
  }

  /**
   * Parses the value of the {@code default_read_lock_mode} option. {@code null} means that the
   * option has not been set and returns {@link ReadLockMode#READ_LOCK_MODE_UNSPECIFIED}. Values
   * that are not known to this version of the client return {@link ReadLockMode#UNRECOGNIZED}.
   */
  private static ReadLockMode parseReadLockMode(@Nullable String optionValue) {
    if (optionValue == null) {
      return ReadLockMode.READ_LOCK_MODE_UNSPECIFIED;
    }
    switch (optionValue.toLowerCase(Locale.ROOT)) {
      case OPTIMISTIC_VALUE:
        return ReadLockMode.OPTIMISTIC;
      case PESSIMISTIC_VALUE:
        return ReadLockMode.PESSIMISTIC;
      default:
        return ReadLockMode.UNRECOGNIZED;
    }
  }

  Dialect getDialect() {
    return Dialect.fromName(dialect);
  }

  IsolationLevel getDefaultIsolationLevel() {
    return defaultIsolationLevel;
  }

  @Nullable String getDefaultIsolationLevelValue() {
    return defaultIsolationLevelValue;
  }

  ReadLockMode getDefaultReadLockMode() {
    return defaultReadLockMode;
  }

  @Nullable String getDefaultReadLockModeValue() {
    return defaultReadLockModeValue;
  }

  @Override
  public String toString() {
    return String.format(
        "DatabaseMetadata{dialect=%s, defaultIsolationLevel=%s, defaultReadLockMode=%s}",
        dialect, defaultIsolationLevel, defaultReadLockMode);
  }
}

/*
 * Copyright 2024 Google LLC
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.google.cloud.bigquery.exception;

import com.google.cloud.bigquery.BigQueryException;
import java.sql.SQLException;

public class BigQueryJdbcException extends SQLException {
  private BigQueryException bigQueryException = null;

  /**
   * Constructs a new BigQueryJdbcException with the given message.
   *
   * @param message The detail message.
   */
  public BigQueryJdbcException(String message) {
    super(message, BigQueryJdbcSqlStates.GENERAL_ERROR);
  }

  /**
   * Constructs a new BigQueryJdbcException from InterruptedException
   *
   * @param ex The InterruptedException to be thrown.
   */
  public BigQueryJdbcException(InterruptedException ex) {
    super(ex.getMessage(), BigQueryJdbcSqlStates.QUERY_CANCELED, ex);
  }

  /**
   * Constructs a new BigQueryJdbcException from BigQueryException
   *
   * @param message Specific message that is being added to the Exception.
   * @param ex The BigQueryException to be thrown.
   */
  public BigQueryJdbcException(String message, BigQueryException ex) {
    super(
        BigQueryJdbcExceptionUtils.formatMessage(message, ex),
        BigQueryJdbcExceptionUtils.sqlStateForCause(ex),
        ex);
    this.bigQueryException = ex;
  }

  /**
   * Construct a new BigQueryJdbcException with the cause.
   *
   * @param message Specific message that is being added to the Exception.
   * @param cause Throwable that is being converted.
   */
  public BigQueryJdbcException(String message, Throwable cause) {
    super(
        BigQueryJdbcExceptionUtils.formatMessage(message, cause),
        BigQueryJdbcExceptionUtils.sqlStateForCause(cause),
        cause);
    if (cause instanceof BigQueryJdbcException) {
      this.bigQueryException = ((BigQueryJdbcException) cause).bigQueryException;
    } else if (cause instanceof BigQueryException) {
      this.bigQueryException = (BigQueryException) cause;
    }
  }

  /**
   * Constructs a new BigQueryJdbcException with the specified cause and a detail message of {@code
   * cause.toString()}. If {@code cause} is already a BigQueryJdbcException it is copied rather than
   * wrapped, so re-throwing through this constructor does not nest the exception a second time.
   *
   * @param cause Throwable that is being converted.
   */
  public BigQueryJdbcException(Throwable cause) {
    super(
        cause == null
            ? null
            : (cause instanceof BigQueryJdbcException
                ? cause.getMessage()
                : (cause.getMessage() != null ? cause.getMessage() : cause.toString())),
        cause instanceof SQLException && ((SQLException) cause).getSQLState() != null
            ? ((SQLException) cause).getSQLState()
            : BigQueryJdbcExceptionUtils.sqlStateForCause(cause),
        cause instanceof SQLException
            ? ((SQLException) cause).getErrorCode()
            : (cause instanceof BigQueryException ? ((BigQueryException) cause).getCode() : 0),
        cause instanceof BigQueryJdbcException ? cause.getCause() : cause);
    if (cause instanceof BigQueryJdbcException) {
      this.bigQueryException = ((BigQueryJdbcException) cause).bigQueryException;
      setStackTrace(cause.getStackTrace());
    } else if (cause instanceof BigQueryException) {
      this.bigQueryException = (BigQueryException) cause;
    }
  }

  public BigQueryException getBigQueryException() {
    return bigQueryException;
  }
}

/*
 * Copyright 2024 Google LLC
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

import com.google.api.services.bigquery.model.QueryParameter;
import com.google.cloud.Tuple;
import com.google.cloud.bigquery.BigQueryException;
import com.google.cloud.bigquery.Field;
import com.google.cloud.bigquery.FieldList;
import com.google.cloud.bigquery.JobStatistics.QueryStatistics;
import com.google.cloud.bigquery.JobStatistics.QueryStatistics.StatementType;
import com.google.cloud.bigquery.QueryJobConfiguration;
import com.google.cloud.bigquery.QueryParameterValue;
import com.google.cloud.bigquery.Schema;
import com.google.cloud.bigquery.StandardSQLTypeName;
import com.google.cloud.bigquery.TableId;
import com.google.cloud.bigquery.exception.BigQueryJdbcException;
import com.google.cloud.bigquery.exception.BigQueryJdbcSqlFeatureNotSupportedException;
import com.google.cloud.bigquery.jdbc.BigQueryJdbcBulkInsertWriter.StreamValidationResult;
import com.google.cloud.bigquery.jdbc.BigQueryParameterHandler.BigQueryStatementParameterType;
import com.google.cloud.bigquery.jdbc.telemetry.v1.DriverFeature;
import com.google.cloud.bigquery.jdbc.telemetry.v1.StatementExecution;
import com.google.cloud.bigquery.jdbc.telemetry.v1.Status;
import com.google.cloud.bigquery.jdbc.telemetry.v1.TelemetryManager;
import com.google.cloud.bigquery.storage.v1.BatchCommitWriteStreamsRequest;
import com.google.cloud.bigquery.storage.v1.BatchCommitWriteStreamsResponse;
import com.google.cloud.bigquery.storage.v1.BigQueryWriteClient;
import com.google.cloud.bigquery.storage.v1.StorageError;
import com.google.cloud.bigquery.storage.v1.TableFieldSchema;
import com.google.cloud.bigquery.storage.v1.TableName;
import com.google.cloud.bigquery.storage.v1.TableSchema;
import com.google.common.base.Strings;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import com.google.protobuf.Descriptors.DescriptorValidationException;
import java.io.IOException;
import java.io.InputStream;
import java.io.Reader;
import java.math.BigDecimal;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.sql.Array;
import java.sql.Blob;
import java.sql.Clob;
import java.sql.Date;
import java.sql.NClob;
import java.sql.ParameterMetaData;
import java.sql.PreparedStatement;
import java.sql.Ref;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.RowId;
import java.sql.SQLException;
import java.sql.SQLXML;
import java.sql.Statement;
import java.sql.Time;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Queue;

class BigQueryPreparedStatement extends BigQueryStatement implements PreparedStatement {
  private static final BigQueryJdbcCustomLogger LOG =
      new BigQueryJdbcCustomLogger(BigQueryPreparedStatement.class.getName());
  private static final char POSITIONAL_PARAMETER_CHAR = '?';
  private static final long MAX_SQL_BATCH_RAW_BYTES_SOFT = 1_000_000L;
  private static final long MAX_SQL_BATCH_RAW_BYTES_HARD = 1_048_576L;
  private static final long MAX_SQL_BATCH_PARAMS = 10_000L;
  // Conservative estimate for the JSON jobs.insert request; extra labels/properties add overhead.
  private static final long MAX_SQL_BATCH_REQUEST_BYTES_SOFT = 8_000_000L;
  private static final long MAX_SQL_BATCH_REQUEST_BYTES_HARD = 10_000_000L;
  private static final long SQL_BATCH_CONFIG_OVERHEAD_BYTES = 4_096L;
  static final int MAX_DECIMAL_UNSCALED_BITS = 430;
  // parameterHandler is inherited from BigQueryStatement
  protected final int parameterCount;
  protected String currentQuery;
  private final Queue<ArrayList<BigQueryJdbcParameter>> batchParameters = new LinkedList<>();
  private BigQueryJdbcBulkInsertWriter activeBulkInsertWriter;
  private long cancelGeneration;
  // Both hold statistics.getSchema(), which reports different things per statement type: the rows
  // a SELECT returns, versus the columns an INSERT writes.
  Schema resultSchema = null; // Feeds getMetaData().
  Schema insertSchema = null; // Feeds the Storage Write API.
  private TableName insertTableName = null;
  private final DirectInsertSqlParser.Shape directInsertShape;
  private boolean insertMetadataEvaluated;
  private boolean insertMetadataRedescriptionAttempted;
  // Per-object adoption signal for getMetaData(); see BigQueryParameterHandler#bindingRecorded.
  private boolean resultSetMetadataRecorded;
  private boolean fallbackReasonLogged;

  BigQueryPreparedStatement(BigQueryConnection connection, String query) throws SQLException {
    this(connection, query, false, true);
  }

  BigQueryPreparedStatement(BigQueryConnection connection, String query, boolean skipDryRun)
      throws SQLException {
    this(connection, query, skipDryRun, true);
  }

  BigQueryPreparedStatement(
      BigQueryConnection connection, String query, boolean skipDryRun, boolean recordTelemetry)
      throws SQLException {
    super(connection, recordTelemetry);
    this.currentQuery = query;
    this.directInsertShape =
        (!skipDryRun && this.querySettings.isUseWriteAPI() && !getUseLegacySql())
            ? DirectInsertSqlParser.parse(query)
            : null;
    QueryStatistics queryStatistics = skipDryRun ? null : describeQueryQuietly();
    this.parameterCount = resolveParameterCount(query, queryStatistics);
    this.parameterHandler =
        new BigQueryParameterHandler(
            this.parameterCount, this.isEnableTimestampPicos(), recordTelemetry);
    if (queryStatistics != null) {
      applyInferredParameterTypes(queryStatistics);
      captureInsertMetadata(queryStatistics);
      captureResultSchema(queryStatistics);
    }
  }

  private int resolveParameterCount(String query, QueryStatistics queryStatistics) {
    if (queryStatistics != null) {
      return queryStatistics.getQueryParameters() == null
          ? 0
          : queryStatistics.getQueryParameters().size();
    }
    return SqlTextUtility.countPositionalPlaceholders(query);
  }

  /**
   * Failures are logged and swallowed. Nothing a dry run supplies is required for correctness: the
   * types are defaults the caller's {@code setXxx} calls refine, and the count falls back to a scan
   * of the query text, so a statement stays usable against a service that refuses the dry run.
   */
  private QueryStatistics describeQueryQuietly() {
    if (this.currentQuery.indexOf(POSITIONAL_PARAMETER_CHAR) == -1 || getUseLegacySql()) {
      return null;
    }
    try {
      return describePositionalParameterQuery(this.currentQuery);
    } catch (SQLException | RuntimeException ex) {
      LOG.warning(
          ex,
          "Could not describe query via dry run; parameter types will be derived from the values"
              + " supplied by the caller, and the parameter count from the query text.");
      return null;
    }
  }

  private void applyInferredParameterTypes(QueryStatistics statistics) {
    List<QueryParameter> undeclaredParameters = statistics.getQueryParameters();
    if (undeclaredParameters == null) {
      return;
    }
    int index = 1;
    for (QueryParameter parameter : undeclaredParameters) {
      if (parameter.getParameterType() != null) {
        StandardSQLTypeName sqlType = toStandardSqlType(parameter.getParameterType().getType());
        if (sqlType != null) {
          this.parameterHandler.setInferredParameterType(index, sqlType);
        }
      }
      index++;
    }
  }

  // Returning null costs one parameter its inferred type; letting the exception propagate would
  // abandon inference for every parameter after it.
  private static StandardSQLTypeName toStandardSqlType(String typeName) {
    if (typeName == null) {
      return null;
    }
    try {
      return StandardSQLTypeName.valueOf(typeName);
    } catch (IllegalArgumentException ex) {
      return null;
    }
  }

  // Remembers the table and schema of single-table INSERT targets, for the Storage Write API.
  // Failure is delegated to executeBatch instead of the constructor.
  private void captureInsertMetadata(QueryStatistics statistics) {
    this.insertMetadataEvaluated = true;
    if (this.directInsertShape == null
        || !StatementType.INSERT.equals(statistics.getStatementType())
        || statistics.getSchema() == null
        || statistics.getReferencedTables() == null
        || statistics.getReferencedTables().stream().distinct().count() != 1) {
      return;
    }
    TableId tableId = statistics.getReferencedTables().get(0);
    if (Strings.isNullOrEmpty(tableId.getProject())
        || Strings.isNullOrEmpty(tableId.getDataset())
        || Strings.isNullOrEmpty(tableId.getTable())
        || tableId.getDataset().indexOf('.') >= 0
        || tableId.getDataset().indexOf(':') >= 0) {
      return;
    }
    Schema resolved = resolveInsertSchema(statistics.getSchema(), this.directInsertShape);
    if (resolved == null) {
      return;
    }
    this.insertSchema = resolved;
    this.insertTableName =
        TableName.of(tableId.getProject(), tableId.getDataset(), tableId.getTable());
    LOG.finer("insertTableName: %s, insertSchema: %s", this.insertTableName, this.insertSchema);
  }

  private Schema resolveInsertSchema(Schema schema, DirectInsertSqlParser.Shape shape) {
    FieldList tableFields = schema.getFields();
    if (shape.placeholderCount != this.parameterCount
        || tableFields.size() != shape.placeholderCount) {
      return null;
    }
    if (shape.columnNames == null) {
      return schema;
    }
    Map<String, Field> byLower = new HashMap<>(tableFields.size());
    for (Field field : tableFields) {
      if (byLower.put(field.getName().toLowerCase(Locale.ROOT), field) != null) {
        return null;
      }
    }
    List<Field> ordered = new ArrayList<>(shape.columnNames.size());
    for (String col : shape.columnNames) {
      String lower = col.toLowerCase(Locale.ROOT);
      Field matched = isPseudocolumn(lower) ? null : byLower.remove(lower);
      if (matched == null) {
        return null;
      }
      ordered.add(matched);
    }
    return Schema.of(ordered);
  }

  private static boolean isPseudocolumn(String lowerName) {
    return lowerName.startsWith("_partition")
        || lowerName.startsWith("_table_")
        || lowerName.startsWith("_file_")
        || lowerName.startsWith("_row_timestamp")
        || lowerName.startsWith("_change_");
  }

  // This populates the schema of the ResultSet that is being returned by the query.
  // The column names are as they are returned from the query dryRun and may not match the actual
  // table column names.
  private void captureResultSchema(QueryStatistics statistics) {
    if (StatementType.SELECT.equals(statistics.getStatementType())) {
      this.resultSchema = statistics.getSchema();
    }
  }

  @Override
  public ResultSet executeQuery() throws SQLException {
    validateExecution();
    return BigQueryJdbcOpenTelemetry.withTracing(
        "BigQueryPreparedStatement.executeQuery",
        this.connection,
        this.currentQuery,
        () -> super.executeQuery(this.currentQuery));
  }

  @Override
  public long executeLargeUpdate() throws SQLException {
    validateExecution();
    return BigQueryJdbcOpenTelemetry.withTracing(
        "BigQueryPreparedStatement.executeLargeUpdate",
        this.connection,
        this.currentQuery,
        () -> super.executeLargeUpdate(this.currentQuery));
  }

  @Override
  public int executeUpdate() throws SQLException {
    return super.executeUpdate(this.currentQuery);
  }

  @Override
  public boolean execute() throws SQLException {
    validateExecution();
    return BigQueryJdbcOpenTelemetry.withTracing(
        "BigQueryPreparedStatement.execute",
        this.connection,
        this.currentQuery,
        () -> super.execute(this.currentQuery));
  }

  @Override
  public void clearParameters() {
    this.parameterHandler.clearParameters();
  }

  @Override
  public void setNull(int parameterIndex, int sqlType) throws SQLException {
    checkClosed();
    this.parameterHandler.setNullParameter(parameterIndex, declaredJavaType(sqlType));
  }

  // Types.NULL is what setObject(index, null) synthesizes when the caller named no type, and
  // Types.OTHER names none either. Both defer to whatever the slot already knows.
  private static Class<?> declaredJavaType(int jdbcType)
      throws BigQueryJdbcSqlFeatureNotSupportedException {
    if (jdbcType == Types.NULL || jdbcType == Types.OTHER) {
      return null;
    }
    return BigQueryTypeRegistry.toJavaClass(jdbcType);
  }

  @Override
  public void setBoolean(int parameterIndex, boolean value) throws SQLException {
    checkClosed();
    this.parameterHandler.setParameter(parameterIndex, value, Boolean.class);
  }

  @Override
  public void setByte(int parameterIndex, byte value) throws SQLException {
    checkClosed();
    this.parameterHandler.setParameter(parameterIndex, value, Byte.class);
  }

  @Override
  public void setShort(int parameterIndex, short value) throws SQLException {
    checkClosed();
    this.parameterHandler.setParameter(parameterIndex, value, Short.class);
  }

  @Override
  public void setInt(int parameterIndex, int value) throws SQLException {
    checkClosed();
    this.parameterHandler.setParameter(parameterIndex, value, Integer.class);
  }

  @Override
  public void setLong(int parameterIndex, long value) throws SQLException {
    checkClosed();
    this.parameterHandler.setParameter(parameterIndex, value, Long.class);
  }

  @Override
  public void setFloat(int parameterIndex, float value) throws SQLException {
    checkClosed();
    this.parameterHandler.setParameter(parameterIndex, value, Float.class);
  }

  @Override
  public void setDouble(int parameterIndex, double value) throws SQLException {
    checkClosed();
    this.parameterHandler.setParameter(parameterIndex, value, Double.class);
  }

  @Override
  public void setBigDecimal(int parameterIndex, BigDecimal value) throws SQLException {
    checkClosed();
    this.parameterHandler.setParameter(parameterIndex, value, BigDecimal.class);
  }

  @Override
  public void setString(int parameterIndex, String value) throws SQLException {
    checkClosed();
    this.parameterHandler.setParameter(parameterIndex, value, String.class);
  }

  @Override
  public void setBytes(int parameterIndex, byte[] value) throws SQLException {
    checkClosed();
    this.parameterHandler.setParameter(parameterIndex, value, byte[].class);
  }

  @Override
  public void setDate(int parameterIndex, Date value) throws SQLException {
    checkClosed();
    this.parameterHandler.setParameter(parameterIndex, value, Date.class);
  }

  @Override
  public void setTime(int parameterIndex, Time value) throws SQLException {
    checkClosed();
    this.parameterHandler.setParameter(parameterIndex, value, Time.class);
  }

  @Override
  public void setTimestamp(int parameterIndex, Timestamp value) throws SQLException {
    checkClosed();
    this.parameterHandler.setParameter(parameterIndex, value, Timestamp.class);
  }

  @Override
  public void setAsciiStream(int parameterIndex, InputStream value, int length)
      throws SQLException {
    throw new BigQueryJdbcSqlFeatureNotSupportedException("setAsciiStream is not supported.");
  }

  @Override
  @Deprecated
  @SuppressWarnings("deprecation")
  public void setUnicodeStream(int parameterIndex, InputStream value, int length)
      throws SQLException {
    throw new BigQueryJdbcSqlFeatureNotSupportedException("setUnicodeStream is not supported.");
  }

  @Override
  public void setBinaryStream(int parameterIndex, InputStream value, int length)
      throws SQLException {
    throw new BigQueryJdbcSqlFeatureNotSupportedException("setBinaryStream is not supported.");
  }

  @Override
  public void setObject(int parameterIndex, Object value, int targetSqlType) throws SQLException {
    checkClosed();
    if (value == null) {
      setNull(parameterIndex, targetSqlType);
      return;
    }
    if (setTemporalObject(parameterIndex, value)) {
      return;
    }
    Class<?> javaType = BigQueryTypeRegistry.toJavaClass(targetSqlType);
    this.parameterHandler.setParameter(parameterIndex, value, javaType);
  }

  @Override
  public void setObject(int parameterIndex, Object value) throws SQLException {
    checkClosed();
    if (value == null) {
      setNull(parameterIndex, Types.NULL);
      return;
    }
    if (setTemporalObject(parameterIndex, value)) {
      return;
    }
    this.parameterHandler.setParameter(parameterIndex, value, value.getClass());
  }

  private boolean setTemporalObject(int parameterIndex, Object value) {
    Tuple<Object, Class<?>> binding = BigQueryParameterHandler.bindingForJavaTime(value);
    if (binding == null) {
      return false;
    }
    this.parameterHandler.setParameter(parameterIndex, binding.x(), binding.y());
    return true;
  }

  @Override
  public void addBatch() throws SQLException {
    synchronized (this.cancelLock) {
      checkClosed();
      this.batchParameters.add(deepCopyParameterList(this.parameterHandler.parametersList));
    }
  }

  @Override
  public void clearBatch() {
    synchronized (this.cancelLock) {
      super.clearBatch();
      this.batchParameters.clear();
    }
  }

  @Override
  public void close() throws SQLException {
    try {
      super.close();
    } finally {
      synchronized (this.cancelLock) {
        this.batchParameters.clear();
      }
    }
  }

  private ArrayList<BigQueryJdbcParameter> deepCopyParameterList(
      ArrayList<BigQueryJdbcParameter> parametersList) {
    ArrayList<BigQueryJdbcParameter> copiedParameterList = new ArrayList<>(parametersList.size());
    for (BigQueryJdbcParameter parameter : parametersList) {
      copiedParameterList.add(parameter == null ? null : new BigQueryJdbcParameter(parameter));
    }
    return copiedParameterList;
  }

  @Override
  Runnable onCancelLocked() {
    this.cancelGeneration++;
    BigQueryJdbcBulkInsertWriter writer = this.activeBulkInsertWriter;
    this.activeBulkInsertWriter = null;
    return writer != null ? writer::cancel : () -> {};
  }

  private void clearActiveWriter(BigQueryJdbcBulkInsertWriter writer) {
    synchronized (this.cancelLock) {
      if (this.activeBulkInsertWriter == writer) {
        this.activeBulkInsertWriter = null;
      }
    }
  }

  private boolean isCanceledLocked(long expectedCancelGeneration) {
    synchronized (this.cancelLock) {
      return this.isCanceled || this.cancelGeneration != expectedCancelGeneration;
    }
  }

  @Override
  public int[] executeBatch() throws SQLException {
    final BigQueryConnection conn;
    final List<ArrayList<BigQueryJdbcParameter>> batch;
    final long batchCancelGen;
    synchronized (this.cancelLock) {
      validateExecution();
      conn = this.connection;
      if (this.batchParameters.isEmpty()) {
        return new int[0];
      }
      this.isCanceled = false;
      batchCancelGen = this.cancelGeneration;
      batch = new ArrayList<>(this.batchParameters);
      this.batchParameters.clear();
    }
    validateBatchParameters(batch);
    final int submittedCount = batch.size();

    // The constructor's dry run may have happened before the target table existed.
    if (!this.insertMetadataEvaluated
        && this.directInsertShape != null
        && this.querySettings.isUseWriteAPI()
        && sessionOrTransactionBlockReason(conn) == null
        && submittedCount >= this.querySettings.getWriteAPIActivationRowCount()) {
      try {
        QueryStatistics stats = describePositionalParameterQuery(this.currentQuery, conn);
        if (stats != null) {
          applyInferredParameterTypes(stats);
          refreshUntypedNulls(batch);
          captureInsertMetadata(stats);
        }
      } catch (SQLException | RuntimeException ex) {
        LOG.warning(ex, "Could not describe INSERT target; using the standard batch path.");
      }
      if (isCanceledLocked(batchCancelGen)) {
        throw new BigQueryJdbcException("Query was cancelled.");
      }
    }

    if (useWriteAPI(conn, batch)) {
      long startTime = System.currentTimeMillis();
      boolean recordWriteApiTelemetry = true;
      StatementExecution.Builder writeApiExecutionBuilder =
          StatementExecution.newBuilder()
              .setStatementType(
                  com.google.cloud.bigquery.jdbc.telemetry.v1.StatementType.STATEMENT_TYPE_INSERT)
              .setQueryApiType(
                  com.google.cloud.bigquery.jdbc.telemetry.v1.QueryApiType
                      .QUERY_API_TYPE_WRITE_API);
      BigQueryJdbcBulkInsertWriter bulkInsertWriter = new BigQueryJdbcBulkInsertWriter();
      Throwable primary = null;
      boolean interrupted = false;
      try {
        // Owned and closed by BigQueryConnection#closeImpl(), not per batch.
        BigQueryWriteClient writeClient = conn.getBigQueryWriteClient();
        if (!openCompatibleWriteStream(bulkInsertWriter, writeClient, conn, batch)) {
          recordWriteApiTelemetry = false;
        } else {
          LOG.info("Using Write API for bulk INSERT operation.");
          appendAndCommit(bulkInsertWriter, writeClient, batch, submittedCount, batchCancelGen);
          int[] insertArray = new int[submittedCount];
          Arrays.fill(insertArray, 1);
          writeApiExecutionBuilder.setStatus(Status.STATUS_SUCCESS);
          // Success-only, matching BigQueryStatement.executeBatch; failures are already captured
          // by the StatementExecution status recorded in the finally block.
          recordFeature(DriverFeature.DRIVER_FEATURE_BATCH_OPERATIONS);
          return insertArray;
        }
      } catch (InterruptedException e) {
        interrupted = true;
        primary =
            recordWriteApiFailure(
                writeApiExecutionBuilder,
                e,
                new BigQueryJdbcException("Interrupted during Write API batch", e),
                batchCancelGen);
        throw (BigQueryJdbcException) primary;
      } catch (SQLException e) {
        primary = recordWriteApiFailure(writeApiExecutionBuilder, e, e, batchCancelGen);
        throw e;
      } catch (DescriptorValidationException | IOException | RuntimeException e) {
        primary =
            recordWriteApiFailure(
                writeApiExecutionBuilder,
                e,
                new BigQueryJdbcException("Failed to execute batch with Write API", e),
                batchCancelGen);
        throw (BigQueryJdbcException) primary;
      } catch (Error e) {
        primary = e;
        throw e;
      } finally {
        try {
          clearActiveWriter(bulkInsertWriter);
          bulkInsertWriter.closeQuietly(primary);
          if (recordWriteApiTelemetry) {
            if (writeApiExecutionBuilder.getStatus() == Status.STATUS_UNSPECIFIED) {
              writeApiExecutionBuilder.setStatus(Status.STATUS_ERROR).setErrorCode(1000);
            }
            long durationMs = System.currentTimeMillis() - startTime;
            recordExecution(writeApiExecutionBuilder, durationMs);
          }
        } finally {
          // Restore after teardown because ConnectionWorker#close() joins and clears interrupts.
          if (interrupted) {
            Thread.currentThread().interrupt();
          }
        }
      }
      if (isCanceledLocked(batchCancelGen)) {
        throw new BigQueryJdbcException("Query was cancelled.");
      }
    }

    if (this.resultSchema != null) {
      throw new BigQueryJdbcException("Batch command cannot return a result set.");
    }
    int totalRows = batch.size();
    int[] result = new int[totalRows];
    Arrays.fill(result, Statement.SUCCESS_NO_INFO);
    List<SqlChunk> chunks = planSqlChunks(this.currentQuery, batch, this.isEnableTimestampPicos());
    LOG.info("Using individual INSERT query runs.");
    // executeBatch in PreparedStatement is used for BulkInsert/DML.
    // If not correct Type, fails later.
    // Materialize chunk SQL lazily (at most one active script <= 1 MB) to avoid OOM on large
    // multi-chunk batches, reusing the last string when consecutive chunks have equal row count.
    String terminated = null;
    int lastSqlRows = 0;
    String lastChunkSql = null;
    for (SqlChunk chunk : chunks) {
      if (isCanceledLocked(batchCancelGen)) {
        throw new BigQueryJdbcException(
            chunk.startRow == 0
                ? "Query was cancelled."
                : String.format(
                    "Query was cancelled during batch execution (first %d of %d rows in prior"
                        + " chunks were already committed unless a transaction is active).",
                    chunk.startRow, submittedCount));
      }
      boolean cancelled = false;
      boolean returnedResultSet = false;
      try {
        if (chunk.rowCount != lastSqlRows) {
          if (chunk.rowCount == 1) {
            lastChunkSql = this.currentQuery;
          } else {
            if (terminated == null) {
              terminated = SqlTextUtility.terminateStatement(this.currentQuery);
            }
            lastChunkSql = Strings.repeat(terminated, chunk.rowCount);
          }
          lastSqlRows = chunk.rowCount;
        }
        QueryJobConfiguration config =
            getStandardBatchJobConfiguration(lastChunkSql, chunk.parameters, conn);
        runQueryPreservingCancel(lastChunkSql, config, conn);
        int consumed = 0;
        boolean surplusCounts = false;
        while (true) {
          if (consumeIfCanceled()) {
            cancelled = true;
            break;
          }
          ResultSet rs = detachCurrentResultSet();
          if (rs != null) {
            rs.close();
            returnedResultSet = true;
            break;
          }
          long updateCount = getLargeUpdateCount();
          if (updateCount == -1L) {
            cancelled = consumeIfCanceled();
            break;
          }
          if (consumed < chunk.rowCount) {
            result[chunk.startRow + consumed] = checkUpdateCount(updateCount);
          } else {
            surplusCounts = true;
          }
          consumed++;
          getMoreResults();
        }
        if (!cancelled && !returnedResultSet && surplusCounts) {
          Arrays.fill(
              result, chunk.startRow, chunk.startRow + chunk.rowCount, Statement.SUCCESS_NO_INFO);
          LOG.warning(
              "Batch chunk starting at row %d produced %d update counts for %d queued rows;"
                  + " reporting SUCCESS_NO_INFO for that chunk.",
              chunk.startRow + 1, consumed, chunk.rowCount);
        }
      } catch (SQLException | BigQueryException ex) {
        throw new BigQueryJdbcException(
            String.format(
                "SQL error during batch execution (first %d of %d rows executed in prior chunks;"
                    + " up to %d more in the failing chunk may have executed; executed rows are"
                    + " committed unless a transaction is active).",
                chunk.startRow, totalRows, chunk.rowCount),
            ex);
      }
      if (cancelled) {
        throw new BigQueryJdbcException(
            String.format(
                "Query was cancelled while reading batch results (first %d of %d rows executed in"
                    + " prior chunks; up to %d more in this chunk may have executed; executed rows"
                    + " are committed unless a transaction is active).",
                chunk.startRow, totalRows, chunk.rowCount));
      }
      if (returnedResultSet) {
        throw new BigQueryJdbcException(
            String.format(
                "Batch command returned a result set (first %d of %d rows executed in prior"
                    + " chunks; up to %d more in this chunk may have executed; executed rows are"
                    + " committed unless a transaction is active).",
                chunk.startRow, totalRows, chunk.rowCount));
      }
    }
    recordFeature(DriverFeature.DRIVER_FEATURE_BATCH_OPERATIONS);
    return result;
  }

  private boolean consumeIfCanceled() throws SQLException {
    ResultSet rsToClose;
    synchronized (this.cancelLock) {
      if (!this.isCanceled) {
        return false;
      }
      rsToClose = detachCurrentResultSet();
    }
    if (rsToClose != null) {
      rsToClose.close();
    }
    return true;
  }

  private void validateBatchParameters(List<ArrayList<BigQueryJdbcParameter>> batch)
      throws SQLException {
    for (int rowIndex = 0; rowIndex < batch.size(); rowIndex++) {
      ArrayList<BigQueryJdbcParameter> row = batch.get(rowIndex);
      for (BigQueryJdbcParameter param : row) {
        if (param == null) {
          continue;
        }
        BigQueryStatementParameterType mode = param.getParamType();
        if (param.getIndex() == -1
            || mode == BigQueryStatementParameterType.OUT
            || mode == BigQueryStatementParameterType.INOUT) {
          throw new BigQueryJdbcSqlFeatureNotSupportedException(
              "Named, OUT, and INOUT parameters are not supported in executeBatch().");
        }
      }
      for (int i = 1; i <= this.parameterCount; i++) {
        if (row.size() < i || row.get(i - 1) == null || !row.get(i - 1).isBound()) {
          throw new BigQueryJdbcException(
              String.format(
                  "One or more parameters missing in batch row %d. No value was set for parameter"
                      + " %d of %d.",
                  rowIndex + 1, i, this.parameterCount));
        }
      }
    }
  }

  private void refreshUntypedNulls(List<ArrayList<BigQueryJdbcParameter>> batch) {
    ArrayList<BigQueryJdbcParameter> slots = this.parameterHandler.parametersList;
    int limit = Math.min(slots.size(), this.parameterCount);
    for (int i = 0; i < limit; i++) {
      BigQueryJdbcParameter slot = slots.get(i);
      StandardSQLTypeName sqlType = slot == null ? null : slot.getInferredSqlType();
      if (sqlType == null) {
        continue;
      }
      Class<?> javaType = BigQueryTypeRegistry.toJavaClass(sqlType);
      for (ArrayList<BigQueryJdbcParameter> row : batch) {
        BigQueryJdbcParameter param = row.get(i);
        if (param.isUntypedNull()) {
          param.refreshUntypedNull(javaType, sqlType);
        }
      }
    }
  }

  static final class SqlChunk {
    final List<QueryParameterValue> parameters;
    final int startRow;
    final int rowCount;

    SqlChunk(List<QueryParameterValue> parameters, int startRow, int rowCount) {
      this.parameters = parameters;
      this.startRow = startRow;
      this.rowCount = rowCount;
    }
  }

  static List<SqlChunk> planSqlChunks(
      String sql, List<ArrayList<BigQueryJdbcParameter>> rows, boolean enableTimestampPicos)
      throws BigQueryJdbcException {
    if (sql.isEmpty()) {
      throw new BigQueryJdbcException("SQL batch statement cannot be empty.");
    }
    long singleRawBytes = sql.getBytes(StandardCharsets.UTF_8).length;
    if (singleRawBytes > MAX_SQL_BATCH_RAW_BYTES_HARD) {
      throw new BigQueryJdbcException(
          String.format(
              "Batch row 1 SQL length exceeds maximum %d UTF-8 bytes (%d bytes).",
              MAX_SQL_BATCH_RAW_BYTES_HARD, singleRawBytes));
    }
    long singleJsonBytes = jsonEscapedUtf8Bytes(sql);
    boolean multiRow = rows.size() > 1;
    String terminated = multiRow ? SqlTextUtility.terminateStatement(sql) : sql;
    long terminatedRawBytes =
        multiRow ? terminated.getBytes(StandardCharsets.UTF_8).length : singleRawBytes;
    long terminatedJsonBytes = multiRow ? jsonEscapedUtf8Bytes(terminated) : singleJsonBytes;

    List<SqlChunk> chunks = new ArrayList<>();
    List<QueryParameterValue> chunkParams = new ArrayList<>();
    int chunkStart = 0;
    int chunkRows = 0;
    long chunkParamBytes = 0L;

    for (int rowIndex = 0; rowIndex < rows.size(); rowIndex++) {
      ArrayList<BigQueryJdbcParameter> row = rows.get(rowIndex);
      if (row.size() > MAX_SQL_BATCH_PARAMS) {
        throw new BigQueryJdbcException(
            String.format(
                "Batch row %d parameter count exceeds maximum %d (%d parameters).",
                rowIndex + 1, MAX_SQL_BATCH_PARAMS, row.size()));
      }
      List<QueryParameterValue> rowParams = new ArrayList<>(row.size());
      long rowParamBytes = 0L;
      for (int p = 0; p < row.size(); p++) {
        QueryParameterValue paramValue =
            BigQueryParameterHandler.toQueryParameterValue(p + 1, row.get(p), enableTimestampPicos);
        String wire = paramValue.getValue();
        rowParamBytes += wire == null ? 64L : jsonEscapedUtf8Bytes(wire) + 128L;
        long singleRequestBytes = SQL_BATCH_CONFIG_OVERHEAD_BYTES + singleJsonBytes + rowParamBytes;
        if (singleRequestBytes > MAX_SQL_BATCH_REQUEST_BYTES_HARD) {
          throw new BigQueryJdbcException(
              String.format(
                  "Batch row %d estimated request size exceeds maximum %d bytes (at least %d"
                      + " bytes).",
                  rowIndex + 1, MAX_SQL_BATCH_REQUEST_BYTES_HARD, singleRequestBytes));
        }
        rowParams.add(paramValue);
      }

      if (chunkRows > 0) {
        int nextRows = chunkRows + 1;
        long nextRawBytes = terminatedRawBytes * nextRows;
        long nextParamCount = (long) chunkParams.size() + rowParams.size();
        long nextRequestBytes =
            SQL_BATCH_CONFIG_OVERHEAD_BYTES
                + (terminatedJsonBytes * nextRows)
                + chunkParamBytes
                + rowParamBytes;
        if (nextRawBytes > MAX_SQL_BATCH_RAW_BYTES_SOFT
            || nextParamCount > MAX_SQL_BATCH_PARAMS
            || nextRequestBytes > MAX_SQL_BATCH_REQUEST_BYTES_SOFT) {
          chunks.add(new SqlChunk(chunkParams, chunkStart, chunkRows));
          chunkParams = new ArrayList<>();
          chunkStart = rowIndex;
          chunkRows = 0;
          chunkParamBytes = 0L;
        }
      }

      chunkParams.addAll(rowParams);
      chunkRows++;
      chunkParamBytes += rowParamBytes;
    }

    if (chunkRows > 0) {
      chunks.add(new SqlChunk(chunkParams, chunkStart, chunkRows));
    }
    return chunks;
  }

  private static long jsonEscapedUtf8Bytes(String value) {
    long bytes = 0L;
    int len = value.length();
    for (int i = 0; i < len; i++) {
      char c = value.charAt(i);
      if (c < 0x80) {
        if (c == '"' || c == '\\' || c == '\b' || c == '\f' || c == '\n' || c == '\r'
            || c == '\t') {
          bytes += 2L;
        } else if (c < 0x20) {
          bytes += 6L;
        } else {
          bytes += 1L;
        }
      } else if (c < 0x800) {
        bytes += 2L;
      } else if (c == '\u2028' || c == '\u2029') {
        bytes += 6L;
      } else if (Character.isHighSurrogate(c)
          && i + 1 < len
          && Character.isLowSurrogate(value.charAt(i + 1))) {
        bytes += 4L;
        i++;
      } else {
        bytes += 3L;
      }
    }
    return bytes;
  }

  private boolean openCompatibleWriteStream(
      BigQueryJdbcBulkInsertWriter writer,
      BigQueryWriteClient writeClient,
      BigQueryConnection conn,
      List<ArrayList<BigQueryJdbcParameter>> batch)
      throws DescriptorValidationException, IOException, InterruptedException {
    StreamValidationResult validation =
        writer.initialize(
            this.insertTableName,
            writeClient,
            conn.getRetrySettings(),
            schema -> validateStreamSchema(schema, batch));
    if (validation == StreamValidationResult.COMPATIBLE) {
      return true;
    }
    if (validation == StreamValidationResult.STRUCTURAL_MISMATCH) {
      this.insertSchema = null;
      this.insertTableName = null;
      if (!this.insertMetadataRedescriptionAttempted) {
        this.insertMetadataEvaluated = false;
        this.insertMetadataRedescriptionAttempted = true;
      }
      logWriteApiFallbackOnce("write stream schema does not match INSERT target schema");
    } else {
      logWriteApiFallbackOnce("batch contains a NULL value for a REQUIRED column");
    }
    return false;
  }

  private StreamValidationResult validateStreamSchema(
      TableSchema streamSchema, List<ArrayList<BigQueryJdbcParameter>> batch) {
    FieldList insertFields = this.insertSchema.getFields();
    if (streamSchema == null || streamSchema.getFieldsCount() != insertFields.size()) {
      return StreamValidationResult.STRUCTURAL_MISMATCH;
    }
    Map<String, TableFieldSchema> byLower = null;
    if (this.directInsertShape.columnNames != null) {
      byLower = new HashMap<>(streamSchema.getFieldsCount());
      for (TableFieldSchema sf : streamSchema.getFieldsList()) {
        if (byLower.put(sf.getName().toLowerCase(Locale.ROOT), sf) != null) {
          return StreamValidationResult.STRUCTURAL_MISMATCH;
        }
      }
    }
    boolean hasRequiredNull = false;
    for (int i = 0; i < insertFields.size(); i++) {
      Field insertField = insertFields.get(i);
      String expectedLower = insertField.getName().toLowerCase(Locale.ROOT);
      TableFieldSchema sf =
          byLower != null ? byLower.get(expectedLower) : streamSchema.getFields(i);
      if (sf == null) {
        return StreamValidationResult.STRUCTURAL_MISMATCH;
      }
      String streamLower = sf.getName().toLowerCase(Locale.ROOT);
      if (!streamLower.equals(expectedLower)
          || (sf.getMode() != TableFieldSchema.Mode.NULLABLE
              && sf.getMode() != TableFieldSchema.Mode.REQUIRED)
          || sf.getFieldsCount() != 0
          || !streamTypeMatches(sf.getType(), insertField.getType().getStandardType())) {
        return StreamValidationResult.STRUCTURAL_MISMATCH;
      }
      if (sf.getType() == TableFieldSchema.Type.TIMESTAMP) {
        long precision = sf.getTimestampPrecision().getValue();
        if (precision != 0L && precision != 6L && precision != 12L) {
          return StreamValidationResult.STRUCTURAL_MISMATCH;
        }
      }
      // JsonToProtoMessage lowercases both stream and JSON key names with the default locale.
      Locale defaultLocale = Locale.getDefault();
      if (!sf.getName().toLowerCase(defaultLocale).equals(streamLower)
          || !insertField.getName().toLowerCase(defaultLocale).equals(expectedLower)) {
        return StreamValidationResult.STRUCTURAL_MISMATCH;
      }
      if (sf.getMode() == TableFieldSchema.Mode.REQUIRED && !hasRequiredNull) {
        for (ArrayList<BigQueryJdbcParameter> row : batch) {
          if (row.get(i).getValue() == null) {
            hasRequiredNull = true;
            break;
          }
        }
      }
    }
    return hasRequiredNull
        ? StreamValidationResult.BATCH_INCOMPATIBLE
        : StreamValidationResult.COMPATIBLE;
  }

  private static boolean streamTypeMatches(
      TableFieldSchema.Type streamType, StandardSQLTypeName bqType) {
    // Non-scalar and null types are already rejected by isPhase1BatchCompatible.
    return streamType == TableFieldSchema.Type.DOUBLE
        ? bqType == StandardSQLTypeName.FLOAT64
        : streamType.name().equals(bqType.name());
  }

  private SQLException recordWriteApiFailure(
      StatementExecution.Builder builder,
      Throwable cause,
      SQLException toThrow,
      long expectedCancelGeneration) {
    builder
        .setStatus(
            isCanceledLocked(expectedCancelGeneration)
                ? Status.STATUS_CANCELLED
                : Status.STATUS_ERROR)
        .setErrorCode(TelemetryManager.extractErrorCode(cause));
    return toThrow;
  }

  private void appendAndCommit(
      BigQueryJdbcBulkInsertWriter bulkInsertWriter,
      BigQueryWriteClient bigQueryWriteClient,
      List<ArrayList<BigQueryJdbcParameter>> batch,
      int submittedCount,
      long expectedCancelGeneration)
      throws DescriptorValidationException,
          IOException,
          InterruptedException,
          BigQueryJdbcException {
    LOG.finer("++enter++");
    synchronized (this.cancelLock) {
      if (this.isCanceled || this.cancelGeneration != expectedCancelGeneration) {
        throw new BigQueryJdbcException("Query was cancelled.");
      }
      this.activeBulkInsertWriter = bulkInsertWriter;
    }
    int appendRowCount = this.querySettings.getWriteAPIAppendRowCount();
    if (appendRowCount <= 0) {
      LOG.warning(
          "Invalid SWA_AppendRowCount (%d); using default %d.",
          appendRowCount, BigQueryJdbcUrlUtility.DEFAULT_SWA_APPEND_ROW_COUNT_VALUE);
      appendRowCount = BigQueryJdbcUrlUtility.DEFAULT_SWA_APPEND_ROW_COUNT_VALUE;
    }
    long offset = 0;
    JsonArray jsonArray = new JsonArray();
    Gson gson = new Gson();
    FieldList fieldLists = this.insertSchema.getFields();
    for (int i = 0; i < submittedCount; i++) {
      ArrayList<BigQueryJdbcParameter> parameterList = batch.get(i);
      if (fieldLists.size() != parameterList.size()) {
        throw new BigQueryJdbcException("Mismatch between field count and parameter count.");
      }
      jsonArray.add(createJsonRow(fieldLists, parameterList, gson));
      if (jsonArray.size() == appendRowCount || i == submittedCount - 1) {
        bulkInsertWriter.append(jsonArray, offset);
        LOG.finer("Append called ");
        offset += jsonArray.size();
        jsonArray = new JsonArray();
      }
    }

    long finalizedRowCount = bulkInsertWriter.cleanup(bigQueryWriteClient);
    if (finalizedRowCount != submittedCount) {
      throw new BigQueryJdbcException(
          String.format(
              "Finalized Write API stream row count (%d) does not match submitted batch size (%d);"
                  + " stream was not committed.",
              finalizedRowCount, submittedCount));
    }
    BatchCommitWriteStreamsRequest commitRequest =
        BatchCommitWriteStreamsRequest.newBuilder()
            .setParent(this.insertTableName.toString())
            .addWriteStreams(bulkInsertWriter.getStreamName())
            .build();
    synchronized (this.cancelLock) {
      if (this.isCanceled || this.activeBulkInsertWriter != bulkInsertWriter) {
        throw new BigQueryJdbcException("Query was cancelled.");
      }
    }
    BatchCommitWriteStreamsResponse commitResponse =
        bigQueryWriteClient.batchCommitWriteStreams(commitRequest);
    if (!commitResponse.hasCommitTime()) {
      StringBuilder details = new StringBuilder();
      for (StorageError streamError : commitResponse.getStreamErrorsList()) {
        if (details.length() > 0) {
          details.append(", ");
        }
        details.append(streamError.getCode());
        if (!streamError.getEntity().isEmpty()) {
          details.append(" (").append(streamError.getEntity()).append(')');
        }
      }
      throw new BigQueryJdbcException(
          details.length() > 0
              ? "Error committing the Write API stream: " + details
              : "Error committing the Write API stream");
    }
    LOG.finer("Commit called.");
  }

  static JsonObject createJsonRow(
      FieldList fieldLists, List<BigQueryJdbcParameter> parameterList, Gson gson) {
    JsonObject rowObject = new JsonObject();
    for (int j = 0; j < parameterList.size(); j++) {
      BigQueryJdbcParameter parameter = parameterList.get(j);
      String columnName = fieldLists.get(j).getName();
      Object value = parameter.getValue();
      if (value == null) {
        rowObject.add(columnName, JsonNull.INSTANCE);
      } else if (parameter.getSqlType() == StandardSQLTypeName.STRING) {
        rowObject.addProperty(columnName, value.toString());
      } else if (value instanceof Float) {
        rowObject.addProperty(columnName, gson.toJson(((Float) value).doubleValue()));
      } else if (value instanceof BigDecimal) {
        BigDecimal normalized = normalizeNumericSource((BigDecimal) value);
        rowObject.addProperty(
            columnName, normalized != null ? normalized.toPlainString() : gson.toJson(value));
      } else {
        rowObject.addProperty(columnName, gson.toJson(value));
      }
    }
    return rowObject;
  }

  QueryJobConfiguration getStandardBatchJobConfiguration(
      String query, List<QueryParameterValue> parameters, BigQueryConnection conn)
      throws BigQueryJdbcException {
    LOG.finer("++enter++");
    QueryJobConfiguration.Builder jobConfiguration = getJobConfig(query, conn);
    jobConfiguration.setParameterMode("POSITIONAL");
    jobConfiguration.setPriority(QueryJobConfiguration.Priority.BATCH);
    jobConfiguration.setPositionalParameters(parameters);
    return jobConfiguration.build();
  }

  boolean useWriteAPI(BigQueryConnection conn, List<ArrayList<BigQueryJdbcParameter>> batch) {
    LOG.finer("++enter++");
    if (!this.querySettings.isUseWriteAPI()
        || batch.size() < this.querySettings.getWriteAPIActivationRowCount()) {
      return false;
    }
    String reason = sessionOrTransactionBlockReason(conn);
    if (reason != null) {
      logWriteApiFallbackOnce(reason);
      return false;
    }
    // insertSchema is populated only for eligible direct single-row INSERT ... VALUES (?, ...).
    if (this.insertSchema == null) {
      logWriteApiFallbackOnce(
          "statement is not a single-row INSERT ... VALUES (?, ...) covering every column, or its"
              + " target schema is unavailable");
      return false;
    }
    if (!isPhase1BatchCompatible(this.insertSchema.getFields(), batch)) {
      logWriteApiFallbackOnce("batch contains bindings routed to standard SQL DML");
      return false;
    }
    return true;
  }

  private void logWriteApiFallbackOnce(String reason) {
    if (!this.fallbackReasonLogged) {
      this.fallbackReasonLogged = true;
      LOG.warning("Skipping Write API for batch (%s); using standard SQL DML.", reason);
    }
  }

  private static boolean hasActiveSession(BigQueryConnection conn) {
    return conn.isSessionEnabled() || conn.getSessionStateSnapshot().sessionInfo != null;
  }

  private String sessionOrTransactionBlockReason(BigQueryConnection conn) {
    if (conn == null) {
      return "connection is unavailable";
    }
    if (!conn.isAutoCommitEnabled() || conn.isTransactionStarted()) {
      return "transaction or autoCommit=false is active";
    }
    if (hasActiveSession(conn)) {
      return "BigQuery session is active";
    }
    if (getUseLegacySql()) {
      return "legacy SQL dialect is enabled";
    }
    return null;
  }

  // Conservative allowlist of bindings JsonStreamWriter encodes compatibly with SQL DML.
  static boolean isPhase1BatchCompatible(
      FieldList insertFields, Iterable<ArrayList<BigQueryJdbcParameter>> batch) {
    if (insertFields == null || insertFields.isEmpty()) {
      return false;
    }
    for (ArrayList<BigQueryJdbcParameter> row : batch) {
      if (row.size() != insertFields.size()) {
        return false;
      }
      for (int i = 0; i < row.size(); i++) {
        BigQueryJdbcParameter param = row.get(i);
        Field field = insertFields.get(i);
        if (param == null
            || !param.isBound()
            || field.getMode() == Field.Mode.REPEATED
            || field.getType() == null) {
          return false;
        }
        StandardSQLTypeName colType = field.getType().getStandardType();
        StandardSQLTypeName paramType = param.getSqlType();
        Object value = param.getValue();
        if (colType == null || paramType == null) {
          return false;
        }
        if (value == null) {
          if (field.getMode() == Field.Mode.REQUIRED
              || !isPhase1NullAssignable(colType, paramType)) {
            return false;
          }
        } else if (!isPhase1ValueCompatible(colType, paramType, value)) {
          return false;
        }
      }
    }
    return true;
  }

  private static boolean isPhase1NullAssignable(
      StandardSQLTypeName colType, StandardSQLTypeName paramType) {
    switch (colType) {
      case BOOL:
      case STRING:
      case BYTES:
      case INT64:
      case DATE:
      case TIME:
      case TIMESTAMP:
        return paramType == colType;
      case FLOAT64:
        return paramType == StandardSQLTypeName.FLOAT64
            || paramType == StandardSQLTypeName.INT64
            || paramType == StandardSQLTypeName.NUMERIC;
      case NUMERIC:
        return paramType == StandardSQLTypeName.NUMERIC || paramType == StandardSQLTypeName.INT64;
      case BIGNUMERIC:
        return paramType == StandardSQLTypeName.BIGNUMERIC
            || paramType == StandardSQLTypeName.NUMERIC
            || paramType == StandardSQLTypeName.INT64;
      case DATETIME:
      case JSON:
      case GEOGRAPHY:
      case INTERVAL:
        return paramType == colType || paramType == StandardSQLTypeName.STRING;
      default:
        return false;
    }
  }

  private static boolean isPhase1ValueCompatible(
      StandardSQLTypeName colType, StandardSQLTypeName paramType, Object value) {
    switch (colType) {
      case BOOL:
        return paramType == StandardSQLTypeName.BOOL && value instanceof Boolean;
      case STRING:
      case JSON:
      case GEOGRAPHY:
      case INTERVAL:
        return paramType == StandardSQLTypeName.STRING && value instanceof String;
      case INT64:
        return paramType == StandardSQLTypeName.INT64 && isWholeInt64(value);
      case FLOAT64:
        if (paramType == StandardSQLTypeName.FLOAT64) {
          return (value instanceof Double || value instanceof Float)
              && Double.isFinite(((Number) value).doubleValue());
        }
        return (paramType == StandardSQLTypeName.INT64 && isWholeInt64(value))
            || (paramType == StandardSQLTypeName.NUMERIC
                && value instanceof BigDecimal
                && normalizeNumericSource((BigDecimal) value) != null);
      case NUMERIC:
      case BIGNUMERIC:
        return (paramType == StandardSQLTypeName.INT64 && isWholeInt64(value))
            || (paramType == StandardSQLTypeName.NUMERIC
                && value instanceof BigDecimal
                && normalizeNumericSource((BigDecimal) value) != null);
      default:
        return false;
    }
  }

  static boolean isWholeInt64(Object value) {
    return value instanceof Long
        || value instanceof Integer
        || value instanceof Short
        || value instanceof Byte;
  }

  static BigDecimal normalizeNumericSource(BigDecimal value) {
    if (value.signum() == 0) {
      return BigDecimal.ZERO;
    }
    if (value.unscaledValue().bitLength() > MAX_DECIMAL_UNSCALED_BITS) {
      return null;
    }
    long intDigits = (long) value.precision() - (long) value.scale();
    if (intDigits > 29L || intDigits <= -9L) {
      return null;
    }
    BigDecimal normalized = value.stripTrailingZeros();
    return normalized.scale() <= 9 ? normalized : null;
  }

  @Override
  public void setCharacterStream(int parameterIndex, Reader reader, int length)
      throws SQLException {
    throw new BigQueryJdbcSqlFeatureNotSupportedException("setCharacterStream is not supported.");
  }

  @Override
  public void setRef(int parameterIndex, Ref x) throws SQLException {
    throw new BigQueryJdbcSqlFeatureNotSupportedException("setRef is not supported.");
  }

  @Override
  public void setBlob(int parameterIndex, Blob x) throws SQLException {
    throw new BigQueryJdbcSqlFeatureNotSupportedException("setBlob is not supported.");
  }

  @Override
  public void setClob(int parameterIndex, Clob x) throws SQLException {
    throw new BigQueryJdbcSqlFeatureNotSupportedException("setClob is not supported.");
  }

  @Override
  public void setArray(int parameterIndex, Array value) throws SQLException {
    checkClosed();
    this.parameterHandler.setParameter(parameterIndex, value, Array.class);
  }

  @Override
  public ResultSetMetaData getMetaData() throws SQLException {
    checkClosed();
    // Null is the spec's answer for a statement that returns no rows.
    if (this.resultSchema == null) {
      return null;
    }

    if (!this.resultSetMetadataRecorded && isRecordingTelemetry()) {
      this.resultSetMetadataRecorded = true;
      TelemetryManager.recordFeatureUsage(
          DriverFeature.DRIVER_FEATURE_METADATA_RETRIEVAL,
          "DRIVER_FEATURE_RESULTSET_METADATA_RETRIEVAL");
    }

    return BigQueryResultSetMetadata.of(this.resultSchema.getFields(), this);
  }

  @Override
  public void setDate(int parameterIndex, Date value, Calendar calendar) throws SQLException {
    checkClosed();
    setDate(parameterIndex, BigQueryTemporalUtility.convertDateToCalendar(value, calendar));
  }

  @Override
  public void setTime(int parameterIndex, Time value, Calendar calendar) throws SQLException {
    checkClosed();
    setTime(parameterIndex, BigQueryTemporalUtility.convertTimeToCalendar(value, calendar));
  }

  @Override
  public void setTimestamp(int parameterIndex, Timestamp value, Calendar calendar)
      throws SQLException {
    checkClosed();
    setTimestamp(parameterIndex, value);
  }

  @Override
  public void setNull(int parameterIndex, int sqlType, String typeName) throws SQLException {
    setNull(parameterIndex, sqlType);
  }

  @Override
  public void setURL(int parameterIndex, URL x) throws SQLException {
    throw new BigQueryJdbcSqlFeatureNotSupportedException("setURL is not supported.");
  }

  @Override
  public ParameterMetaData getParameterMetaData() throws SQLException {
    checkClosed();
    return new BigQueryParameterMetaData(this.parameterCount, this.parameterHandler);
  }

  @Override
  public void setRowId(int parameterIndex, RowId x) throws SQLException {
    throw new BigQueryJdbcSqlFeatureNotSupportedException("setRowId is not supported.");
  }

  @Override
  public void setNString(int parameterIndex, String value) throws SQLException {
    throw new BigQueryJdbcSqlFeatureNotSupportedException("setNString is not supported.");
  }

  @Override
  public void setNCharacterStream(int parameterIndex, Reader value, long length)
      throws SQLException {
    throw new BigQueryJdbcSqlFeatureNotSupportedException("setNCharacterStream is not supported.");
  }

  @Override
  public void setNClob(int parameterIndex, NClob value) throws SQLException {
    throw new BigQueryJdbcSqlFeatureNotSupportedException("setNClob is not supported.");
  }

  @Override
  public void setClob(int parameterIndex, Reader reader, long length) throws SQLException {
    throw new BigQueryJdbcSqlFeatureNotSupportedException("setClob is not supported.");
  }

  @Override
  public void setBlob(int parameterIndex, InputStream inputStream, long length)
      throws SQLException {
    throw new BigQueryJdbcSqlFeatureNotSupportedException("setBlob is not supported.");
  }

  @Override
  public void setNClob(int parameterIndex, Reader reader, long length) throws SQLException {
    throw new BigQueryJdbcSqlFeatureNotSupportedException("setNClob is not supported.");
  }

  @Override
  public void setSQLXML(int parameterIndex, SQLXML xmlObject) throws SQLException {
    throw new BigQueryJdbcSqlFeatureNotSupportedException("setSQLXML is not supported.");
  }

  /**
   * Note: BigQuery handles numeric scale and precision dynamically for NUMERIC (DECIMAL) and
   * BIGNUMERIC data types. The scaleOrLength parameter is ignored and delegates directly to {@link
   * #setObject(int, Object, int)}.
   */
  @Override
  public void setObject(int parameterIndex, Object value, int targetSqlType, int scaleOrLength)
      throws SQLException {
    checkClosed();
    setObject(parameterIndex, value, targetSqlType);
  }

  @Override
  public void setAsciiStream(int parameterIndex, InputStream x, long length) throws SQLException {
    throw new BigQueryJdbcSqlFeatureNotSupportedException("setAsciiStream is not supported.");
  }

  @Override
  public void setBinaryStream(int parameterIndex, InputStream x, long length) throws SQLException {
    throw new BigQueryJdbcSqlFeatureNotSupportedException("setBinaryStream is not supported.");
  }

  @Override
  public void setCharacterStream(int parameterIndex, Reader reader, long length)
      throws SQLException {
    throw new BigQueryJdbcSqlFeatureNotSupportedException("setCharacterStream is not supported.");
  }

  @Override
  public void setAsciiStream(int parameterIndex, InputStream x) throws SQLException {
    throw new BigQueryJdbcSqlFeatureNotSupportedException("setAsciiStream is not supported.");
  }

  @Override
  public void setBinaryStream(int parameterIndex, InputStream x) throws SQLException {
    throw new BigQueryJdbcSqlFeatureNotSupportedException("setBinaryStream is not supported.");
  }

  @Override
  public void setCharacterStream(int parameterIndex, Reader reader) throws SQLException {
    throw new BigQueryJdbcSqlFeatureNotSupportedException("setCharacterStream is not supported.");
  }

  @Override
  public void setNCharacterStream(int parameterIndex, Reader value) throws SQLException {
    throw new BigQueryJdbcSqlFeatureNotSupportedException("setNCharacterStream is not supported.");
  }

  @Override
  public void setClob(int parameterIndex, Reader reader) throws SQLException {
    throw new BigQueryJdbcSqlFeatureNotSupportedException("setClob is not supported.");
  }

  @Override
  public void setBlob(int parameterIndex, InputStream inputStream) throws SQLException {
    throw new BigQueryJdbcSqlFeatureNotSupportedException("setBlob is not supported.");
  }

  @Override
  public void setNClob(int parameterIndex, Reader reader) throws SQLException {
    throw new BigQueryJdbcSqlFeatureNotSupportedException("setNClob is not supported.");
  }
}

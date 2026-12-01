/*
 * Copyright 2023 Google LLC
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

package com.google.cloud.bigquery.jdbc;

import com.google.api.core.InternalApi;
import com.google.api.gax.paging.Page;
import com.google.api.gax.rpc.ApiException;
import com.google.api.gax.rpc.ServerStream;
import com.google.api.gax.rpc.StatusCode;
import com.google.cloud.Tuple;
import com.google.cloud.bigquery.BigQuery;
import com.google.cloud.bigquery.BigQuery.JobListOption;
import com.google.cloud.bigquery.BigQuery.QueryResultsOption;
import com.google.cloud.bigquery.BigQuery.TableDataListOption;
import com.google.cloud.bigquery.BigQueryException;
import com.google.cloud.bigquery.ConnectionProperty;
import com.google.cloud.bigquery.DatasetId;
import com.google.cloud.bigquery.EncryptionConfiguration;
import com.google.cloud.bigquery.FieldValueList;
import com.google.cloud.bigquery.Job;
import com.google.cloud.bigquery.JobConfiguration;
import com.google.cloud.bigquery.JobId;
import com.google.cloud.bigquery.JobInfo;
import com.google.cloud.bigquery.JobStatistics;
import com.google.cloud.bigquery.JobStatistics.QueryStatistics;
import com.google.cloud.bigquery.JobStatistics.QueryStatistics.StatementType;
import com.google.cloud.bigquery.JobStatistics.ScriptStatistics;
import com.google.cloud.bigquery.QueryJobConfiguration;
import com.google.cloud.bigquery.Schema;
import com.google.cloud.bigquery.TableId;
import com.google.cloud.bigquery.TableResult;
import com.google.cloud.bigquery.exception.BigQueryJdbcException;
import com.google.cloud.bigquery.exception.BigQueryJdbcSqlFeatureNotSupportedException;
import com.google.cloud.bigquery.exception.BigQueryJdbcSqlSyntaxErrorException;
import com.google.cloud.bigquery.jdbc.telemetry.v1.DriverFeature;
import com.google.cloud.bigquery.jdbc.telemetry.v1.QueryApiType;
import com.google.cloud.bigquery.jdbc.telemetry.v1.StatementExecution;
import com.google.cloud.bigquery.jdbc.telemetry.v1.TelemetryManager;
import com.google.cloud.bigquery.storage.v1.ArrowRecordBatch;
import com.google.cloud.bigquery.storage.v1.ArrowSchema;
import com.google.cloud.bigquery.storage.v1.ArrowSerializationOptions;
import com.google.cloud.bigquery.storage.v1.BigQueryReadClient;
import com.google.cloud.bigquery.storage.v1.CreateReadSessionRequest;
import com.google.cloud.bigquery.storage.v1.DataFormat;
import com.google.cloud.bigquery.storage.v1.ReadRowsRequest;
import com.google.cloud.bigquery.storage.v1.ReadRowsResponse;
import com.google.cloud.bigquery.storage.v1.ReadSession;
import com.google.cloud.bigquery.storage.v1.ReadSession.TableReadOptions;
import com.google.common.annotations.VisibleForTesting;
import io.grpc.Status;
import io.grpc.StatusRuntimeException;
import io.opentelemetry.api.common.AttributeKey;
import io.opentelemetry.api.trace.Span;
import io.opentelemetry.api.trace.SpanBuilder;
import io.opentelemetry.api.trace.SpanContext;
import io.opentelemetry.context.Context;
import io.opentelemetry.context.Scope;
import java.lang.ref.ReferenceQueue;
import java.net.HttpURLConnection;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLWarning;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;
import java.util.concurrent.LinkedBlockingDeque;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.logging.Level;

/**
 * An implementation of {@link java.sql.Statement} for executing BigQuery SQL statement and
 * returning the results it produces.
 *
 * @see BigQueryConnection#createStatement
 * @see ResultSet
 */
public class BigQueryStatement extends BigQueryNoOpsStatement {

  private static final BigQueryJdbcCustomLogger LOG =
      new BigQueryJdbcCustomLogger(BigQueryStatement.class.getName());
  public static final int DEFAULT_BUFFER_SIZE = BigQuerySettings.DEFAULT_NUM_BUFFERED_ROWS * 2;
  // Bounds in-memory ArrowRecordBatch buffering per ResultSet (~15-20 MB of in-flight batches),
  // keeping the gRPC ReadRows stream saturated while preventing unbounded heap accumulation.
  static final int DEFAULT_ARROW_BUFFER_SIZE = 32;
  private static final String DEFAULT_DATASET_NAME = "_google_jdbc";
  private static final String DEFAULT_TABLE_NAME = "temp_table_";
  private static final String JDBC_JOB_PREFIX = "google-jdbc-";
  private static final int MAX_RETRY_COUNT = 5;
  private static final long RETRY_DELAY_MS = 2000L;
  // Reported when a failure carries no BigQuery or SQL error code, matching the fallback used by
  // TelemetryManager#extractErrorCode.
  private static final int UNKNOWN_ERROR_CODE = 1000;
  protected volatile ResultSet currentResultSet;
  protected volatile long currentUpdateCount = -1;
  protected List<JobId> jobIds = new ArrayList<>();
  protected volatile JobIdWrapper parentJobId = null;
  protected volatile int currentJobIdIndex = -1;
  protected List<String> batchQueries = new ArrayList<>();
  protected volatile BigQueryConnection connection;
  private volatile Connection logicalConnection;
  private volatile Statement logicalStatementProxy;
  protected BigQueryParameterHandler parameterHandler = null;
  protected String connectionId;
  protected int maxFieldSize = 0;
  protected int maxRows = 0;
  protected volatile boolean isClosed = false;
  protected volatile boolean closeOnCompletion = false;
  protected Object cancelLock = new Object();
  protected volatile boolean isCanceled = false;
  protected boolean poolable;
  protected int queryTimeout = 0;
  protected SQLWarning warning;
  private int fetchDirection = ResultSet.FETCH_FORWARD;
  private int fetchSize;
  private String scriptQuery;
  private Map<String, String> extraLabels = new HashMap<>();

  private BigQueryReadClient bigQueryReadClient = null;
  private final BigQuery bigQuery;

  final BigQuerySettings querySettings;
  private final LargeResultDestinations largeResultDestinations;

  // Variables Required for the ReferenceQueue implementation
  static ReferenceQueue<BigQueryArrowResultSet> referenceQueueArrowRs = new ReferenceQueue<>();
  static ReferenceQueue<BigQueryJsonResultSet> referenceQueueJsonRs = new ReferenceQueue<>();
  static List<BigQueryResultSetFinalizers.ArrowResultSetFinalizer> arrowResultSetFinalizers =
      Collections.synchronizedList(new ArrayList<>());
  static List<BigQueryResultSetFinalizers.JsonResultSetFinalizer> jsonResultSetFinalizers =
      Collections.synchronizedList(new ArrayList<>());

  private static final ThreadFactory JDBC_THREAD_FACTORY =
      new BigQueryThreadFactory("BigQuery-Thread-");

  protected StatementExecution.Builder currentExecutionBuilder = StatementExecution.newBuilder();

  /**
   * False for statements the driver creates for its own purposes (connection validation, metadata
   * queries). Those must not be reported as user activity, neither as feature usage nor as
   * statement executions.
   */
  private final boolean recordTelemetry;

  // Statement#cancel() is cross-thread per JDBC 4.3; AtomicBoolean ensures once-per-object
  // recording.
  private final AtomicBoolean cancelRecorded = new AtomicBoolean();

  boolean isRecordingTelemetry() {
    return this.recordTelemetry;
  }

  boolean isInternal() {
    return !this.recordTelemetry;
  }

  /** Single choke point for execution records so internal statements never reach the batcher. */
  protected void recordExecution(StatementExecution.Builder builder, long durationMs) {
    if (this.recordTelemetry) {
      TelemetryManager.recordStatementExecution(builder, durationMs);
    }
  }

  /** Records {@code feature} unless this statement is internal. */
  protected void recordFeature(DriverFeature feature) {
    if (this.recordTelemetry) {
      TelemetryManager.recordFeatureUsage(feature);
    }
  }

  static {
    BigQueryDaemonPollingTask.startGcDaemonTask(
        referenceQueueArrowRs,
        referenceQueueJsonRs,
        arrowResultSetFinalizers,
        jsonResultSetFinalizers);
  }

  @VisibleForTesting
  public BigQueryStatement(BigQueryConnection connection) throws SQLException {
    this(connection, true);
  }

  BigQueryStatement(BigQueryConnection connection, boolean recordTelemetry) throws SQLException {
    this.connection = connection;
    this.recordTelemetry = recordTelemetry;
    this.connectionId = connection.getConnectionId();
    this.bigQuery = connection.getBigQuery();
    this.largeResultDestinations =
        connection.getLargeResultDestinations() != null
            ? connection.getLargeResultDestinations()
            : new LargeResultDestinations();
    this.querySettings = generateBigQuerySettings();
  }

  private void resetStatementFields() {
    this.scriptQuery = null;
    this.parentJobId = null;
    this.currentJobIdIndex = -1;
    this.currentUpdateCount = -1;

    this.currentExecutionBuilder = StatementExecution.newBuilder();
  }

  private BigQuerySettings generateBigQuerySettings() throws SQLException {
    LOG.finer("++enter++");
    BigQuerySettings.Builder querySettings = BigQuerySettings.newBuilder();
    DatasetId defaultDataset = this.connection.getDefaultDataset();
    if (defaultDataset != null) {
      querySettings.setDefaultDataset(this.connection.defaultDataset);
    }
    Long maxBytesBilled = this.connection.getMaxBytesBilled();
    if (maxBytesBilled > 0) {
      querySettings.setMaxBytesBilled(maxBytesBilled);
    }
    if (this.connection.getLabels() != null && !this.connection.getLabels().isEmpty()) {
      querySettings.setLabels(this.connection.getLabels());
    }
    querySettings.setMaxResultPerPage(this.connection.getMaxResults());
    querySettings.setUseReadAPI(this.connection.isEnableHighThroughputAPI());
    querySettings.setHighThroughputMinTableSize(this.connection.getHighThroughputMinTableSize());
    querySettings.setHighThroughputActivationRatio(
        this.connection.getHighThroughputActivationRatio());
    querySettings.setUnsupportedHTAPIFallback(this.connection.isUnsupportedHTAPIFallback());
    querySettings.setUseQueryCache(this.connection.isUseQueryCache());
    querySettings.setQueryDialect(this.connection.getQueryDialect());
    querySettings.setKmsKeyName(this.connection.getKmsKeyName());
    BigQueryConnection.SessionState snapshot = this.connection.getSessionStateSnapshot();
    querySettings.setQueryProperties(snapshot.queryProperties);
    querySettings.setAllowLargeResults(this.connection.isAllowLargeResults());
    if (this.connection.getJobTimeoutInSeconds() > 0) {
      querySettings.setJobTimeoutMs(this.connection.getJobTimeoutInSeconds() * 1000L);
    }
    if (!isInternal()) {
      if (this.connection.getDestinationTable() != null) {
        querySettings.setDestinationTable(this.connection.getDestinationTable());
      }
      if (this.connection.getDestinationDataset() != null) {
        querySettings.setDestinationDataset(this.connection.getDestinationDataset());
      }
    }
    if (this.connection.getDestinationDatasetExpirationTime() > 0) {
      querySettings.setDestinationDatasetExpirationTime(
          this.connection.getDestinationDatasetExpirationTime());
    }
    // only create session if enable session and session info is null
    if (this.connection.isSessionEnabled()) {
      querySettings.setEnableSession(this.connection.isSessionEnabled());
      querySettings.setSessionInfoConnectionProperty(snapshot.sessionInfo);
    }
    querySettings.setUseWriteAPI(this.connection.isEnableWriteAPI());
    querySettings.setWriteAPIActivationRowCount(this.connection.getWriteAPIActivationRowCount());
    querySettings.setWriteAPIAppendRowCount(this.connection.getWriteAPIAppendRowCount());
    querySettings.setEnableTimestampPicos(this.connection.isEnableTimestampPicos());

    return querySettings.build();
  }

  /**
   * This method executes a BigQuery SQL query, return a single {@code ResultSet} object.
   *
   * <p>Example of running a query:
   *
   * <pre>
   *  Connection connection = DriverManager.getConnection(CONNECTION_URL);
   *  Statement bigQueryStatement = bigQueryConnection.createStatement();
   *  ResultSet result = bigQueryStatement.executeQuery(QUERY);
   * </pre>
   *
   * @param sql BigQuery SQL query
   * @return {@code ResultSet} containing the output of the query
   * @throws SQLException if a BigQuery access error occurs, this method is called on a closed
   *     {@code Statement}, the given SQL statement produces multiple or no result sets.
   * @see java.sql.Statement#executeQuery(String)
   */
  @Override
  public ResultSet executeQuery(String sql) throws SQLException {
    validateExecution();
    return BigQueryJdbcOpenTelemetry.withTracing(
        "BigQueryStatement.executeQuery", this.connection, sql, () -> executeQueryImpl(sql));
  }

  private ResultSet executeQueryImpl(String sql) throws SQLException {
    prepareForExecution();
    logQueryExecutionStart(sql);
    QueryJobConfiguration.Builder jobConfiguration = getJobConfig(sql);
    jobConfiguration = applyParametersIfPresent(jobConfiguration);
    LargeResultDestinations.TempTablePlan tempTablePlan =
        configureDestinationDatasetAndTable(jobConfiguration);
    runQuery(sql, jobConfiguration.build(), tempTablePlan);

    checkNotClosedOrCanceled();
    if (!isSingularResultSet()) {
      closeCurrentResultSet(/* honorCloseOnCompletion= */ false);
      throw new BigQueryJdbcException(
          "Query returned more than one or didn't return any ResultSet.");
    }
    return getCurrentResultSet();
  }

  @Override
  public long executeLargeUpdate(String sql) throws SQLException {
    validateExecution();
    return BigQueryJdbcOpenTelemetry.withTracing(
        "BigQueryStatement.executeLargeUpdate",
        this.connection,
        sql,
        () -> executeLargeUpdateImpl(sql));
  }

  private long executeLargeUpdateImpl(String sql) throws SQLException {
    prepareForExecution();
    logQueryExecutionStart(sql);
    QueryJobConfiguration.Builder jobConfiguration = getJobConfig(sql);
    jobConfiguration = applyParametersIfPresent(jobConfiguration);
    runQuery(sql, jobConfiguration.build());
    if (this.currentUpdateCount == -1) {
      throw new BigQueryJdbcException(
          "Update query expected to return affected row count. Double check query type.");
    }
    return this.currentUpdateCount;
  }

  @Override
  public int executeUpdate(String sql) throws SQLException {
    return checkUpdateCount(executeLargeUpdate(sql));
  }

  int checkUpdateCount(long updateCount) {
    LOG.finer("++enter++");
    if (updateCount > Integer.MAX_VALUE) {
      LOG.warning("Warning: Table update exceeded maximum limit!");
      // Update count is -2 if update is successful but the update count exceeds Integer.MAX_VALUE
      return -2;
    }
    return (int) updateCount;
  }

  @Override
  public boolean execute(String sql) throws SQLException {
    validateExecution();
    return BigQueryJdbcOpenTelemetry.withTracing(
        "BigQueryStatement.execute", this.connection, sql, () -> executeImpl(sql));
  }

  private boolean executeImpl(String sql) throws SQLException {
    prepareForExecution();
    logQueryExecutionStart(sql);
    QueryJobConfiguration.Builder jobConfiguration = getJobConfig(sql);
    jobConfiguration = applyParametersIfPresent(jobConfiguration);
    LargeResultDestinations.TempTablePlan tempTablePlan =
        LargeResultDestinations.TempTablePlan.NONE;
    if (isLargeResultsEnabled()) {
      validateLargeResultsDestinationConfig();
      if (getQueryType(jobConfiguration.build(), null) == SqlType.SELECT) {
        tempTablePlan = configureDestinationDatasetAndTable(jobConfiguration);
      }
    }
    runQuery(sql, jobConfiguration.build(), tempTablePlan);
    return getCurrentResultSet() != null;
  }

  StatementType getStatementType(QueryJobConfiguration queryJobConfiguration) throws SQLException {
    LOG.finer("++enter++");
    // BQ Read-only tokens are not recommended to use, they have a lot of known flaws.
    // We're supporting them in a limited capacity, for pure SELECT statements.
    BigQueryConnection activeConn = requireOpenConnection();
    if (activeConn.isReadOnlyTokenUsed()) {
      LOG.warning(
          "Read-only token detected, skipping dry run and assuming StatementType is SELECT.");
      return StatementType.SELECT;
    }
    QueryJobConfiguration dryRunJobConfiguration =
        queryJobConfiguration.toBuilder().setDryRun(true).build();
    Job job;
    try {
      job = bigQuery.create(JobInfo.of(dryRunJobConfiguration));
    } catch (BigQueryException ex) {
      if (isSyntaxError(ex)) {
        throw new BigQueryJdbcSqlSyntaxErrorException(
            "BigQueryException during getStatementType", ex);
      }
      throw new BigQueryJdbcException("BigQueryException during getStatementType", ex);
    }
    QueryStatistics statistics = job.getStatistics();
    return statistics.getStatementType();
  }

  SqlType getQueryType(QueryJobConfiguration jobConfiguration, StatementType statementType)
      throws SQLException {
    LOG.finer("++enter++");
    if (statementType == null) {
      statementType = getStatementType(jobConfiguration);
    }

    SqlType sqlType = BigQuerySqlTypeConverter.getSqlTypeFromStatementType(statementType);
    LOG.fine(
        "Query: %s, Statement Type: %s, SQL Type: %s",
        jobConfiguration.getQuery(), statementType, sqlType);
    return sqlType;
  }

  QueryStatistics getQueryStatistics(QueryJobConfiguration queryJobConfiguration)
      throws BigQueryJdbcSqlSyntaxErrorException, BigQueryJdbcException {
    LOG.finer("++enter++");
    QueryJobConfiguration dryRunJobConfiguration =
        queryJobConfiguration.toBuilder().setDryRun(true).build();
    Job job;
    try {
      job = this.bigQuery.create(JobInfo.of(dryRunJobConfiguration));
      return job.getStatistics();
    } catch (BigQueryException ex) {
      if (isSyntaxError(ex)) {
        throw new BigQueryJdbcSqlSyntaxErrorException(
            "BigQueryException during getQueryStatistics", ex);
      }
      throw new BigQueryJdbcException("BigQueryException during getQueryStatistics", ex);
    }
  }

  /**
   * Releases this Statement's BigQuery and JDBC resources immediately instead of waiting for this
   * to happen when it is automatically closed. These resources include the {@code ResultSet}
   * object, batch queries, job IDs, and BigQuery connection <br>
   *
   * <p>Calling the method close on a Statement object that is already closed has no effect.
   *
   * @throws SQLException if a BigQuery access error occurs
   */
  @Override
  public void close() throws SQLException {
    synchronized (cancelLock) {
      if (this.isClosed) {
        return;
      }
      this.isClosed = true;
      this.isCanceled = true;
    }
    LOG.fine("Closing Statement %s.", this);

    try {
      cancelRunningJobs();
    } catch (SQLException e) {
      LOG.warning(e, "Failed to cancel statement during close().");
    } finally {
      try {
        closeStatementResources();
      } finally {
        this.connection = null;
        this.logicalConnection = null;
        this.logicalStatementProxy = null;
      }
    }
  }

  @Override
  public int getMaxFieldSize() {
    return this.maxFieldSize;
  }

  @Override
  public void setMaxFieldSize(int max) {
    this.maxFieldSize = max;
  }

  @Override
  public int getMaxRows() {
    return this.maxRows;
  }

  @Override
  public void setMaxRows(int max) {
    this.maxRows = max;
  }

  @Override
  public void setEscapeProcessing(boolean enable) {
    // TODO: verify how to implement this method
  }

  @Override
  public int getQueryTimeout() {
    return this.queryTimeout;
  }

  @Override
  public void setQueryTimeout(int seconds) {
    if (seconds < 0) {
      IllegalArgumentException ex = new IllegalArgumentException("Query Timeout should be >= 0.");
      LOG.severe(ex.getMessage(), ex);
      throw ex;
    }
    this.queryTimeout = seconds;
  }

  /**
   * Cancels this {@code Statement} object, the running threads, and BigQuery jobs.
   *
   * @throws SQLException if a BigQuery access error occurs or this method is called on a closed
   *     {@code Statement}
   */
  @Override
  public void cancel() throws SQLException {
    LOG.finer("Statement %s cancelled", this);
    cancelRunningJobs();
    closeCurrentResultSet(/* honorCloseOnCompletion= */ false);
    synchronized (cancelLock) {
      this.currentUpdateCount = -1;
      this.parentJobId = null;
      this.currentJobIdIndex = -1;
    }
    if (this.cancelRecorded.compareAndSet(false, true)) {
      recordFeature(DriverFeature.DRIVER_FEATURE_STATEMENT_CANCEL);
    }
  }

  /**
   * Cancels running jobs without recording telemetry or closing statement-level tracking. Shared by
   * {@link #cancel()} and {@link #close()}.
   */
  private void cancelRunningJobs() throws SQLException {
    LOG.finer("Statement %s cancelled internally", this);
    synchronized (cancelLock) {
      this.isCanceled = true;
      for (JobId jobId : this.jobIds) {
        try {
          this.bigQuery.cancel(jobId);
          LOG.info("Job " + jobId + "cancelled.");
        } catch (BigQueryException e) {
          if (e.getMessage() != null
              && (e.getMessage().contains("Job is already in state DONE")
                  || e.getMessage().contains("Error: 3848323"))) {
            LOG.warning("Attempted to cancel a job that was already done: " + jobId);
          } else {
            throw new BigQueryJdbcException(e);
          }
        }
      }
      jobIds.clear();
    }
  }

  @Override
  public SQLWarning getWarnings() {
    return this.warning;
  }

  @Override
  public void clearWarnings() {
    this.warning = null;
  }

  @Override
  public ResultSet getResultSet() {
    return this.currentResultSet;
  }

  @VisibleForTesting
  void setUpdateCount(long count) {
    this.currentUpdateCount = count;
  }

  @Override
  public int getUpdateCount() {
    return (int) this.currentUpdateCount;
  }

  @Override
  public long getLargeUpdateCount() {
    return this.currentUpdateCount;
  }

  @Override
  public boolean getMoreResults() throws SQLException {
    return getMoreResults(CLOSE_CURRENT_RESULT);
  }

  private void closeStatementResources() throws SQLException {
    LOG.finer("++enter++");
    BigQueryConnection conn = this.connection;
    closeCurrentResultSet(/* honorCloseOnCompletion= */ false);
    this.batchQueries.clear();
    synchronized (cancelLock) {
      this.currentUpdateCount = -1;
      this.parentJobId = null;
      this.currentJobIdIndex = -1;
    }
    if (conn != null) {
      conn.removeStatement(this);
    }
  }

  void prepareForExecution() throws SQLException {
    synchronized (cancelLock) {
      checkClosed();
      this.isCanceled = false;
    }
    closeCurrentResultSet(/* honorCloseOnCompletion= */ false);
    checkNotClosedOrCanceled();
  }

  private void closeCurrentResultSet(boolean honorCloseOnCompletion) throws SQLException {
    ResultSet resultSetToClose;
    synchronized (cancelLock) {
      resultSetToClose = this.currentResultSet;
      if (!honorCloseOnCompletion) {
        // Clear currentResultSet before close() so onResultSetClosed does not trigger
        // closeOnCompletion() when replacing, cancelling, or closing the Statement itself.
        this.currentResultSet = null;
      }
    }
    if (resultSetToClose == null) {
      return;
    }
    if (!honorCloseOnCompletion) {
      resultSetToClose.close();
      return;
    }
    // Keep currentResultSet assigned during close() so onResultSetClosed honors
    // closeOnCompletion() when advancing past the final ResultSet via getMoreResults().
    try {
      resultSetToClose.close();
    } finally {
      synchronized (cancelLock) {
        if (this.currentResultSet == resultSetToClose) {
          this.currentResultSet = null;
        }
      }
    }
  }

  void onResultSetClosed(ResultSet closedResultSet) {
    if (this.connectionId != null) {
      try (BigQueryJdbcMdc.MdcCloseable mdc = BigQueryJdbcMdc.registerInstance(this.connectionId)) {
        onResultSetClosedInternal(closedResultSet);
      }
      return;
    }
    onResultSetClosedInternal(closedResultSet);
  }

  private void onResultSetClosedInternal(ResultSet closedResultSet) {
    if (closedResultSet instanceof BigQueryBaseResultSet) {
      TableId tempTableId = ((BigQueryBaseResultSet) closedResultSet).claimGeneratedTempTable();
      if (tempTableId != null) {
        this.largeResultDestinations.deleteTempTableAsync(
            this.bigQuery, this.connectionId, tempTableId, false, 0L);
      }
    }
    boolean willCloseStatement =
        closedResultSet == this.currentResultSet
            && !this.isClosed
            && isCloseOnCompletion()
            && !hasMoreResults();
    if (willCloseStatement) {
      try {
        close();
      } catch (SQLException ex) {
        LOG.warning(ex, "Exception during ResultSet.close() operation.");
      }
    }
  }

  private static boolean isSyntaxError(BigQueryException ex) {
    return ex.getMessage() != null && ex.getMessage().contains("Syntax error");
  }

  private static boolean isTerminalJobError(BigQueryException ex) {
    int code = ex.getCode();
    return code == HttpURLConnection.HTTP_BAD_REQUEST || (code == 0 && ex.getError() != null);
  }

  private boolean isSingularResultSet() {
    JobIdWrapper parent = this.parentJobId;
    return this.currentResultSet != null && (parent == null || parent.getJobs().size() == 1);
  }

  private String generateJobId() {
    return JDBC_JOB_PREFIX + UUID.randomUUID().toString();
  }

  private void cancelJobBestEffort(Job job) {
    try {
      job.cancel();
    } catch (RuntimeException cancelEx) {
      LOG.fine("Best-effort job cancellation failed: %s", cancelEx.getMessage());
    }
  }

  private void cancelJobIdBestEffort(JobId jobId) {
    if (this.bigQuery == null || jobId.getJob() == null) {
      return;
    }
    try {
      this.bigQuery.cancel(jobId);
    } catch (RuntimeException cancelEx) {
      LOG.fine("Best-effort job cancellation failed for %s: %s", jobId, cancelEx.getMessage());
    }
  }

  void checkNotClosedOrCanceled() throws BigQueryJdbcException {
    if (this.isClosed) {
      throw new BigQueryJdbcException("Statement was closed.");
    }
    if (this.isCanceled) {
      throw new BigQueryJdbcException("Query was cancelled.");
    }
  }

  BigQueryConnection requireOpenConnection() throws BigQueryJdbcException {
    BigQueryConnection activeConn = this.connection;
    if (activeConn == null || this.isClosed) {
      throw new BigQueryJdbcException("Statement was closed.");
    }
    return activeConn;
  }

  private class ExecuteResult {
    public final TableResult tableResult;
    public final Job job;

    ExecuteResult(TableResult tableResult, Job job) {
      this.tableResult = tableResult;
      this.job = job;
    }
  }

  @InternalApi
  ExecuteResult executeJob(QueryJobConfiguration jobConfiguration)
      throws InterruptedException, BigQueryException, BigQueryJdbcException {
    return executeJob(jobConfiguration, this.connection);
  }

  private ExecuteResult executeJob(QueryJobConfiguration jobConfiguration, BigQueryConnection conn)
      throws InterruptedException, BigQueryException, BigQueryJdbcException {
    LOG.finer("++enter++");
    Job job = null;
    if (conn == null) {
      throw new BigQueryJdbcException("Statement was closed.");
    }
    // Location is not properly passed from the connection, so we need to explicitly set it.
    // Only populate a client JobId when destinationTable != null (which already disables jobless
    // fast query), making jobs.insert retries idempotent for WRITE_EMPTY temp tables.
    JobId.Builder jobIdBuilder = JobId.newBuilder().setLocation(conn.getLocation());
    if (jobConfiguration.getDestinationTable() != null) {
      jobIdBuilder.setJob(generateJobId());
    }
    JobId jobId = jobIdBuilder.build();
    Object result;
    try {
      result = bigQuery.queryWithTimeout(jobConfiguration, jobId, null);
    } catch (InterruptedException | RuntimeException ex) {
      if (!(ex instanceof BigQueryException && isTerminalJobError((BigQueryException) ex))) {
        cancelJobIdBestEffort(jobId);
      }
      throw ex;
    }
    if (result instanceof TableResult) {
      TableResult tableResult = (TableResult) result;
      saveSessionIdIfPresent(tableResult, conn);
      this.currentExecutionBuilder.setQueryApiType(QueryApiType.QUERY_API_TYPE_JOBLESS_QUERY);
      return new ExecuteResult(tableResult, null);
    }

    if (result instanceof Job) {
      job = (Job) result;
    } else {
      throw new BigQueryJdbcException("Unexpected result type from queryWithTimeout");
    }

    boolean abortedBeforeRegister;
    synchronized (cancelLock) {
      abortedBeforeRegister = this.isClosed || this.isCanceled;
      if (!abortedBeforeRegister) {
        jobId = job.getJobId();
        jobIds.add(jobId);
      }
    }
    if (abortedBeforeRegister) {
      cancelJobBestEffort(job);
      checkNotClosedOrCanceled();
    }
    LOG.info("Query submitted with Job ID: %s", jobId != null ? jobId.getJob() : null);
    TableResult tableResult;
    try {
      tableResult =
          job.getQueryResults(QueryResultsOption.pageSize(querySettings.getMaxResultPerPage()));
    } catch (InterruptedException | RuntimeException ex) {
      if (!(ex instanceof BigQueryException && isTerminalJobError((BigQueryException) ex))) {
        cancelJobBestEffort(job);
      }
      throw ex;
    } finally {
      synchronized (cancelLock) {
        jobIds.remove(jobId);
      }
    }
    synchronized (cancelLock) {
      checkNotClosedOrCanceled();
    }
    saveSessionIdIfPresent(tableResult, conn);
    if (jobId != null && bigQuery != null) {
      Job refreshedJob = bigQuery.getJob(jobId);
      if (refreshedJob != null) {
        job = refreshedJob;
      }
    }
    this.currentExecutionBuilder.setQueryApiType(QueryApiType.QUERY_API_TYPE_STANDARD_REST_API);
    return new ExecuteResult(tableResult, job);
  }

  private void saveSessionIdIfPresent(TableResult tableResult, BigQueryConnection conn) {
    if (conn == null || tableResult == null) {
      return;
    }
    if (tableResult.getSessionInfo() != null) {
      String sessionId = tableResult.getSessionInfo().getSessionId();
      if (sessionId != null && !sessionId.isEmpty()) {
        conn.initSessionInfo(sessionId);
      }
    }
  }

  private StatementType getStatementType(ExecuteResult executeResult) {
    // Fast path: Read statementType directly from TableResult
    if (executeResult.tableResult.getStatementType() != null) {
      return executeResult.tableResult.getStatementType();
    }
    // Jobful path: Read statementType from Job statistics when executed via JobCreationMode=1 or
    // jobs.insert
    if (executeResult.job != null && executeResult.job.getStatistics() instanceof QueryStatistics) {
      return ((QueryStatistics) executeResult.job.getStatistics()).getStatementType();
    }
    // Fallback path: Lazily fetch completed Job metadata to resolve statementType without dry
    // runs if omitted in TableResult
    if (executeResult.tableResult.getJobId() != null && this.bigQuery != null) {
      Job job = this.bigQuery.getJob(executeResult.tableResult.getJobId());
      if (job != null && job.getStatistics() instanceof QueryStatistics) {
        return ((QueryStatistics) job.getStatistics()).getStatementType();
      }
    }
    return null;
  }

  /**
   * Execute the SQL script and sets the reference of the underlying job, passing null querySettings
   * will result in the FastQueryPath
   */
  @InternalApi
  void runQuery(String query, QueryJobConfiguration jobConfiguration) throws SQLException {
    runQuery(query, jobConfiguration, LargeResultDestinations.TempTablePlan.NONE);
  }

  private void runQuery(
      String query,
      QueryJobConfiguration jobConfiguration,
      LargeResultDestinations.TempTablePlan tempTablePlan)
      throws SQLException {
    LOG.finer("++enter++");
    LOG.fine("Run Query started");

    if (queryTimeout > 0) {
      jobConfiguration =
          jobConfiguration.toBuilder().setJobTimeoutMs(Long.valueOf(queryTimeout) * 1000).build();
    }

    TableId executionTempTableId = tempTablePlan.tempTableId;
    boolean applyTempTableExpiration = tempTablePlan.needsTableExpiration;
    boolean tempTableExpirationApplied = false;
    boolean tempTableHandedToResultSet = false;
    boolean jobSucceeded = false;
    boolean terminalJobError = false;
    boolean executionStarted = false;
    BigQueryConnection conn = null;

    long startTime = System.currentTimeMillis();
    // Overwritten by the catch blocks below. The initial value covers failures that reach none of
    // them, such as an uncaught RuntimeException, so a failure is never reported without a code.
    int errorCode = UNKNOWN_ERROR_CODE;

    try {
      synchronized (cancelLock) {
        checkClosed();
        if (this.isCanceled) {
          throw new BigQueryJdbcException("Query was cancelled.");
        }
        executionStarted = true;
        conn = this.connection;
        resetStatementFields();
      }
      ExecuteResult executeResult = executeJob(jobConfiguration, conn);
      jobSucceeded = true;
      checkNotClosedOrCanceled();
      if (executionTempTableId != null && applyTempTableExpiration) {
        this.largeResultDestinations.applyTempTableExpirationBestEffort(
            this.bigQuery,
            executionTempTableId,
            this.querySettings.getDestinationDatasetExpirationTime());
        tempTableExpirationApplied = true;
        checkNotClosedOrCanceled();
      }
      StatementType statementType = getStatementType(executeResult);

      this.currentExecutionBuilder.setStatementType(
          TelemetryManager.toStatementType(statementType));

      SqlType queryType = getQueryType(jobConfiguration, statementType);
      checkNotClosedOrCanceled();
      handleQueryResult(query, executeResult.tableResult, queryType, executeResult.job);
      boolean aborted;
      synchronized (cancelLock) {
        aborted = this.isClosed || this.isCanceled;
        if (!aborted
            && executionTempTableId != null
            && this.currentResultSet instanceof BigQueryBaseResultSet) {
          ((BigQueryBaseResultSet) this.currentResultSet)
              .attachGeneratedTempTable(executionTempTableId);
          tempTableHandedToResultSet = true;
        }
      }
      if (aborted) {
        closeCurrentResultSet(/* honorCloseOnCompletion= */ false);
        checkNotClosedOrCanceled();
      }

      this.currentExecutionBuilder.setStatus(
          com.google.cloud.bigquery.jdbc.telemetry.v1.Status.STATUS_SUCCESS);

    } catch (InterruptedException ex) {
      errorCode = TelemetryManager.extractErrorCode(ex);
      Thread.currentThread().interrupt();
      throw new BigQueryJdbcException("Interrupted during runQuery", ex);
    } catch (BigQueryException ex) {
      errorCode = TelemetryManager.extractErrorCode(ex);
      if (!jobSucceeded && !this.isCanceled && isTerminalJobError(ex)) {
        terminalJobError = true;
      }
      if (isSyntaxError(ex)) {
        throw new BigQueryJdbcSqlSyntaxErrorException("BigQueryException during runQuery", ex);
      }
      throw new BigQueryJdbcException("BigQueryException during runQuery", ex);
    } catch (SQLException | RuntimeException ex) {
      errorCode = TelemetryManager.extractErrorCode(ex);
      throw ex;
    } finally {
      if (executionStarted
          && executionTempTableId != null
          && !tempTableHandedToResultSet
          && !terminalJobError) {
        this.largeResultDestinations.deleteTempTableAsync(
            this.bigQuery,
            this.connectionId,
            executionTempTableId,
            applyTempTableExpiration && !tempTableExpirationApplied,
            this.querySettings.getDestinationDatasetExpirationTime());
      }
      long durationMs = System.currentTimeMillis() - startTime;

      if (executionStarted) {
        // Any path that did not reach STATUS_SUCCESS is a failure, whether it was caught above or
        // propagated as an uncaught RuntimeException, so failures are never reported as
        // UNSPECIFIED.
        if (this.currentExecutionBuilder.getStatus()
            == com.google.cloud.bigquery.jdbc.telemetry.v1.Status.STATUS_UNSPECIFIED) {
          this.currentExecutionBuilder
              .setStatus(
                  isCanceled
                      ? com.google.cloud.bigquery.jdbc.telemetry.v1.Status.STATUS_CANCELLED
                      : com.google.cloud.bigquery.jdbc.telemetry.v1.Status.STATUS_ERROR)
              .setErrorCode(errorCode);
        }

        recordExecution(this.currentExecutionBuilder, durationMs);
      }
    }
  }

  protected QueryJobConfiguration.Builder applyParametersIfPresent(
      QueryJobConfiguration.Builder jobConfigurationBuilder) throws SQLException {
    if (this.parameterHandler != null && this.parameterHandler.getParametersArraySize() > 0) {
      jobConfigurationBuilder.setParameterMode("POSITIONAL");
      jobConfigurationBuilder = this.parameterHandler.configureParameters(jobConfigurationBuilder);
    }
    return jobConfigurationBuilder;
  }

  boolean isLargeResultsEnabled() {
    String destinationTable = this.querySettings.getDestinationTable();
    String destinationDataset = this.querySettings.getDestinationDataset();
    return destinationDataset != null || destinationTable != null;
  }

  private void validateLargeResultsDestinationConfig() throws BigQueryJdbcException {
    if (this.querySettings.getDestinationDataset() == null
        && this.querySettings.getDestinationTable() != null
        && !getUseLegacySql()) {
      throw new BigQueryJdbcException(
          "LargeResultDataset must be specified when LargeResultTable is set with Standard SQL.");
    }
  }

  QueryJobConfiguration.Builder setDestinationDatasetAndTableInJobConfig(
      QueryJobConfiguration.Builder jobConfigurationBuilder) throws BigQueryJdbcException {
    configureDestinationDatasetAndTable(jobConfigurationBuilder);
    return jobConfigurationBuilder;
  }

  private LargeResultDestinations.TempTablePlan configureDestinationDatasetAndTable(
      QueryJobConfiguration.Builder jobConfigurationBuilder) throws BigQueryJdbcException {
    String configuredDestinationTable = this.querySettings.getDestinationTable();
    String destinationDataset = this.querySettings.getDestinationDataset();
    if (destinationDataset == null && configuredDestinationTable == null) {
      return LargeResultDestinations.TempTablePlan.NONE;
    }

    validateLargeResultsDestinationConfig();
    String targetDataset = destinationDataset != null ? destinationDataset : DEFAULT_DATASET_NAME;
    boolean needsTableExpiration = ensureDatasetAndCheckNeedsTableExpiration(targetDataset);

    boolean isGeneratedTempTable = (configuredDestinationTable == null);
    String targetTableName =
        isGeneratedTempTable ? getDefaultDestinationTable() : configuredDestinationTable;
    TableId targetTableId = TableId.of(targetDataset, targetTableName);
    JobInfo.WriteDisposition writeDisposition =
        isGeneratedTempTable
            ? JobInfo.WriteDisposition.WRITE_EMPTY
            : JobInfo.WriteDisposition.WRITE_TRUNCATE;

    jobConfigurationBuilder
        .setAllowLargeResults(this.querySettings.getAllowLargeResults())
        .setDestinationTable(targetTableId)
        .setCreateDisposition(JobInfo.CreateDisposition.CREATE_IF_NEEDED)
        .setWriteDisposition(writeDisposition);

    if (isGeneratedTempTable) {
      return new LargeResultDestinations.TempTablePlan(targetTableId, needsTableExpiration);
    }
    return LargeResultDestinations.TempTablePlan.NONE;
  }

  Job getNextJob() {
    JobIdWrapper parent = this.parentJobId;
    if (parent == null) {
      return null;
    }

    List<Job> jobs = parent.getJobs();
    while (true) {
      int nextIndex;
      synchronized (cancelLock) {
        if (this.isClosed || this.isCanceled) {
          return null;
        }
        nextIndex = this.currentJobIdIndex + 1;
        if (nextIndex < 0 || nextIndex >= jobs.size()) {
          return null;
        }
        this.currentJobIdIndex = nextIndex;
      }
      Job currentJob = jobs.get(nextIndex);
      QueryStatistics queryStatistics = currentJob.getStatistics();
      ScriptStatistics scriptStatistics = queryStatistics.getScriptStatistics();
      // EXPRESSION jobs are not relevant for customer query and can be
      // created by BQ depending on various conditions. We will just ignore
      // them when presenting results.
      if (!"expression".equalsIgnoreCase(scriptStatistics.getEvaluationKind())) {
        return currentJob;
      }
    }
  }

  SqlType handleQueryResult(String query, Job job) throws SQLException, InterruptedException {
    JobStatistics statistics = job.getStatistics();
    StatementType statementType =
        (statistics instanceof QueryStatistics)
            ? ((QueryStatistics) statistics).getStatementType()
            : null;
    SqlType sqlType = getQueryType(job.getConfiguration(), statementType);
    TableResult results =
        job.getQueryResults(QueryResultsOption.pageSize(querySettings.getMaxResultPerPage()));
    handleQueryResult(query, results, sqlType, job);
    return sqlType;
  }

  void handleQueryResult(String query, TableResult results, SqlType queryType, Job job)
      throws SQLException, InterruptedException {
    LOG.finer("++enter++");
    switch (queryType) {
      case SELECT:
        processQueryResponse(query, results, job);
        break;
      case DML:
      case DML_EXTRA:
        Long dmlRowCount;
        if (results.getNumDmlAffectedRows() != null) {
          dmlRowCount = results.getNumDmlAffectedRows();
        } else {
          QueryStatistics dmlStats = getQueryStatisticsFromJob(results, job);
          dmlRowCount =
              (dmlStats != null && dmlStats.getNumDmlAffectedRows() != null)
                  ? dmlStats.getNumDmlAffectedRows()
                  : 0L;
        }
        updateAffectedRowCount(dmlRowCount);
        break;
      case TCL:
      case DDL:
        updateAffectedRowCount(results.getTotalRows());
        break;
      case SCRIPT:
        try {
          Page<Job> childJobs =
              this.bigQuery.listJobs(JobListOption.parentJobId(results.getJobId().getJob()));

          ArrayList<Job> childJobList = new ArrayList<>();
          Iterator<Job> iterableJobs = childJobs.iterateAll().iterator();
          iterableJobs.forEachRemaining(childJobList::add);
          Collections.reverse(childJobList);

          this.scriptQuery = query;
          this.parentJobId = new JobIdWrapper(results.getJobId(), results, childJobList);
          this.currentJobIdIndex = -1;

          Job currentJob = getNextJob();
          if (currentJob == null) {
            return;
          }
          handleQueryResult(query, currentJob);
        } catch (NullPointerException ex) {
          throw new BigQueryJdbcException(ex);
        }
        break;
      case EXPORT:
        QueryStatistics exportStats = getQueryStatisticsFromJob(results, job);
        Long exportRowCount = 0L;
        if (exportStats != null) {
          QueryStatistics.ExportDataStats dataStats = exportStats.getExportDataStats();
          if (dataStats != null && dataStats.getRowCount() != null) {
            exportRowCount = dataStats.getRowCount();
          }
        }
        updateAffectedRowCount(exportRowCount);
        break;
      case OTHER:
        String truncatedQuery = truncateQuery(query);
        String id =
            (results.getJobId() != null) ? results.getJobId().getJob() : results.getQueryId();
        LOG.warning(
            "Encountered unmapped SQL statement type [Job/Query ID: %s]. Treating as update"
                + " statement: %s",
            id, truncatedQuery);
        updateAffectedRowCount(results.getTotalRows());
        break;
    }
  }

  private QueryStatistics getQueryStatisticsFromJob(TableResult results, Job job)
      throws SQLException {
    try {
      Job activeJob = job;
      if (activeJob == null && results.getJobId() != null) {
        activeJob = this.bigQuery.getJob(results.getJobId());
      }
      Job completedJob = (activeJob != null) ? activeJob.waitFor() : null;
      JobStatistics stats = (completedJob != null) ? completedJob.getStatistics() : null;
      if (stats instanceof QueryStatistics) {
        return (QueryStatistics) stats;
      }
      return null;
    } catch (InterruptedException ex) {
      Thread.currentThread().interrupt();
      throw new BigQueryJdbcException("Interrupted while waiting for job completion", ex);
    } catch (BigQueryException ex) {
      throw new BigQueryJdbcException("BigQueryException while waiting for job completion", ex);
    }
  }

  private void updateAffectedRowCount(Long count) throws SQLException {
    if (this.currentResultSet != null) {
      try {
        this.currentResultSet.close();
        this.currentResultSet = null;
      } catch (SQLException ex) {
        throw new BigQueryJdbcException(ex);
      }
    }
    this.currentUpdateCount = count;
  }

  @InternalApi
  BigQueryReadClient getBigQueryReadClient() throws BigQueryJdbcException {
    BigQueryConnection activeConn = requireOpenConnection();
    if (this.bigQueryReadClient == null) {
      this.bigQueryReadClient = activeConn.getBigQueryReadClient();
    }
    return this.bigQueryReadClient;
  }

  @InternalApi
  ReadSession getReadSession(CreateReadSessionRequest readSessionRequest)
      throws BigQueryJdbcException {
    LOG.finer("++enter++");
    return getBigQueryReadClient().createReadSession(readSessionRequest);
  }

  @InternalApi
  ArrowSchema getArrowSchema(ReadSession readSession) {
    return readSession.getArrowSchema();
  }

  @InternalApi
  ResultSet processArrowResultSet(TableResult results, Job job) throws SQLException {
    LOG.finer("++enter++");

    // set the resultset
    long totalRows = getEffectiveTotalRows(results);
    JobId currentJobId = results.getJobId();
    TableId destinationTable = getDestinationTable(currentJobId);
    Schema schema = results.getSchema();
    Future<?> populateBufferWorker = null;
    try {
      String parent = String.format("projects/%s", destinationTable.getProject());
      String srcTable =
          String.format(
              "projects/%s/datasets/%s/tables/%s",
              destinationTable.getProject(),
              destinationTable.getDataset(),
              destinationTable.getTable());

      // Read all the columns if the source table (temp table) and stream the data back in Arrow
      // format
      ReadSession.Builder sessionBuilder =
          ReadSession.newBuilder().setTable(srcTable).setDataFormat(DataFormat.ARROW);
      TableReadOptions readOptions = buildTableReadOptions();
      if (readOptions != null) {
        sessionBuilder.setReadOptions(readOptions);
      }

      CreateReadSessionRequest.Builder builder =
          CreateReadSessionRequest.newBuilder()
              .setParent(parent)
              .setReadSession(sessionBuilder)
              .setMaxStreamCount(1);

      ReadSession readSession = getReadSession(builder.build());
      BlockingQueue<BigQueryArrowBatchWrapper> arrowBatchQueue =
          new LinkedBlockingDeque<>(getArrowBufferSize());
      // deserialize and populate the buffer async, so that the client isn't blocked
      populateBufferWorker =
          populateArrowBufferedQueue(readSession, arrowBatchQueue, getBigQueryReadClient());

      BigQueryArrowResultSet arrowResultSet =
          BigQueryArrowResultSet.of(
              schema,
              getArrowSchema(readSession),
              totalRows,
              this,
              arrowBatchQueue,
              populateBufferWorker,
              this.bigQuery,
              job);
      arrowResultSetFinalizers.add(
          new BigQueryResultSetFinalizers.ArrowResultSetFinalizer(
              arrowResultSet, referenceQueueArrowRs, populateBufferWorker));
      arrowResultSet.setJobId(currentJobId);
      arrowResultSet.setQueryId(results.getQueryId());
      if (job == null && currentJobId == null) {
        arrowResultSet.setQueryStatistics(results.extractQueryStatistics());
      }
      return arrowResultSet;

    } catch (Exception | OutOfMemoryError ex) {
      if (populateBufferWorker != null) {
        populateBufferWorker.cancel(true);
      }
      if (ex instanceof OutOfMemoryError) {
        throw new BigQueryJdbcException(
            "Failed to execute query: Unable to allocate background threads to process the query"
                + " results. Connection-scoped thread pool limit of 100 threads was reached or"
                + " system is out of memory.",
            ex);
      }
      if (this.isClosed) {
        if (ex instanceof BigQueryJdbcException
            && "Statement was closed.".equals(ex.getMessage())) {
          throw (BigQueryJdbcException) ex;
        }
        throw new BigQueryJdbcException("Statement was closed.", ex);
      }
      if (ex instanceof RejectedExecutionException) {
        throw new BigQueryJdbcException(
            "Failed to execute query: Unable to allocate background threads to process the query"
                + " results. Connection-scoped thread pool limit of 100 threads was reached or"
                + " system is out of memory.",
            ex);
      }
      if (ex instanceof BigQueryJdbcException) {
        throw (BigQueryJdbcException) ex;
      }
      throw new BigQueryJdbcException(ex.getMessage(), ex);
    }
  }

  private TableReadOptions buildTableReadOptions() {
    if (!isEnableTimestampPicos()) {
      return null;
    }
    return TableReadOptions.newBuilder()
        .setArrowSerializationOptions(
            ArrowSerializationOptions.newBuilder()
                .setPicosTimestampPrecision(
                    ArrowSerializationOptions.PicosTimestampPrecision.TIMESTAMP_PRECISION_PICOS)
                .build())
        .build();
  }

  /** Asynchronously reads results and populates an arrow record queue */
  @InternalApi
  Future<?> populateArrowBufferedQueue(
      ReadSession readSession,
      BlockingQueue<BigQueryArrowBatchWrapper> arrowBatchWrapperBlockingQueue,
      BigQueryReadClient bqReadClient)
      throws BigQueryJdbcException {
    LOG.finer("++enter++");

    ExecutorService executor = requireOpenConnection().getExecutorService();

    Runnable arrowStreamProcessor =
        Context.current()
            .wrap(
                () -> {
                  long rowsRead = 0;
                  int retryCount = 0;
                  try {
                    // Use the first stream to perform reading.
                    String streamName = readSession.getStreams(0).getName();

                    while (true) {
                      ServerStream<ReadRowsResponse> stream = null;
                      boolean streamCompleted = false;
                      try {
                        ReadRowsRequest readRowsRequest =
                            ReadRowsRequest.newBuilder()
                                .setReadStream(streamName)
                                .setOffset(rowsRead)
                                .build();

                        // Process each block of rows as they arrive and decode using our simple row
                        // reader.
                        stream = bqReadClient.readRowsCallable().call(readRowsRequest);
                        for (ReadRowsResponse response : stream) {
                          if (isWorkerShuttingDown()) {
                            throw new InterruptedException(
                                "Arrow stream reading was interrupted or shut down before"
                                    + " completion.");
                          }

                          ArrowRecordBatch currentBatch = response.getArrowRecordBatch();
                          arrowBatchWrapperBlockingQueue.put(
                              BigQueryArrowBatchWrapper.of(currentBatch));
                          rowsRead += response.getRowCount();
                        }
                        if (isWorkerShuttingDown()) {
                          throw new InterruptedException(
                              "Arrow stream reading was interrupted or shut down before"
                                  + " completion.");
                        }
                        streamCompleted = true;
                        break;
                      } catch (ApiException e) {
                        if (e.getStatusCode().getCode() == StatusCode.Code.NOT_FOUND) {
                          LOG.warning("Read session expired or not found: %s", e.getMessage());
                          enqueueError(arrowBatchWrapperBlockingQueue, e);
                          break;
                        }
                        if (retryCount >= MAX_RETRY_COUNT) {
                          LOG.log(
                              Level.SEVERE,
                              "\n"
                                  + Thread.currentThread().getName()
                                  + " Interrupted @ arrowStreamProcessor, max retries exceeded",
                              e);
                          enqueueError(arrowBatchWrapperBlockingQueue, e);
                          break;
                        }
                        retryCount++;
                        LOG.warning(
                            "Connection interrupted during arrow stream read, retrying. attempt:"
                                + " %d",
                            retryCount);
                        Thread.sleep(RETRY_DELAY_MS);
                      } finally {
                        if (stream != null && !streamCompleted) {
                          stream.cancel();
                        }
                      }
                    }

                  } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    arrowBatchWrapperBlockingQueue.clear();
                    LOG.log(
                        Level.WARNING,
                        "\n"
                            + Thread.currentThread().getName()
                            + " Interrupted @ arrowStreamProcessor",
                        e);
                    enqueueError(arrowBatchWrapperBlockingQueue, e);
                  } catch (Throwable e) {
                    if (e.getCause() instanceof InterruptedException
                        || Thread.currentThread().isInterrupted()) {
                      Thread.currentThread().interrupt();
                      arrowBatchWrapperBlockingQueue.clear();
                      LOG.log(
                          Level.WARNING,
                          "\n"
                              + Thread.currentThread().getName()
                              + " Interrupted @ arrowStreamProcessor",
                          e);
                      enqueueError(arrowBatchWrapperBlockingQueue, e);
                    } else {
                      enqueueError(arrowBatchWrapperBlockingQueue, e);
                      LOG.log(
                          Level.WARNING,
                          "\n" + Thread.currentThread().getName() + " Error @ arrowStreamProcessor",
                          e);
                    }
                    if (e instanceof Error) {
                      throw (Error) e;
                    }
                  } finally { // logic needed for graceful shutdown
                    enqueueEndOfStream(arrowBatchWrapperBlockingQueue);
                  }
                });

    return executor.submit(arrowStreamProcessor);
  }

  /** Executes SQL query using either fast query path or read API */
  void processQueryResponse(String query, TableResult results) throws SQLException {
    processQueryResponse(query, results, null);
  }

  void processQueryResponse(String query, TableResult results, Job job) throws SQLException {
    JobId jobId = results.getJobId();
    String queryId = results.getQueryId();
    LOG.info(
        "Processing query response. JobId: %s, QueryId: %s, Total rows: %s",
        jobId, queryId, results.getTotalRows());
    LOG.fine("Processing query response. Query: %s", query);

    ResultSet resultSet = null;
    if (jobId != null && useReadAPI(results)) {
      try {
        LOG.info("Using ReadAPI to read the data.");
        resultSet = processArrowResultSet(results, job);
        this.currentExecutionBuilder.setQueryApiType(QueryApiType.QUERY_API_TYPE_READ_API);
      } catch (SQLException e) {
        if (!isPermissionDeniedException(e)) {
          throw e;
        }
        LOG.log(Level.WARNING, "Permission denied for Read API, falling back to JSON API", e);
      }
    }

    if (resultSet == null) {
      LOG.info("Using Standard API to read the data.");
      resultSet = processJsonResultSet(results, job);

      // Jobless vs Standard REST
      if (jobId == null) {
        this.currentExecutionBuilder.setQueryApiType(QueryApiType.QUERY_API_TYPE_JOBLESS_QUERY);
      } else {
        this.currentExecutionBuilder.setQueryApiType(QueryApiType.QUERY_API_TYPE_STANDARD_REST_API);
      }
    }
    this.currentResultSet = resultSet;
    this.currentUpdateCount = -1;
  }

  private boolean isPermissionDeniedException(Throwable t) {
    while (t != null) {
      if (t instanceof StatusRuntimeException) {
        return ((StatusRuntimeException) t).getStatus().getCode() == Status.Code.PERMISSION_DENIED;
      }
      if (t instanceof ApiException) {
        return ((ApiException) t).getStatusCode().getCode() == StatusCode.Code.PERMISSION_DENIED;
      }
      t = t.getCause();
    }
    return false;
  }

  // The read Ratio should be met
  // AND the User must not have disabled the Read API
  @VisibleForTesting
  boolean useReadAPI(TableResult results) throws BigQueryJdbcSqlFeatureNotSupportedException {
    LOG.finer("++enter++");
    if (!meetsReadRatio(results)) {
      return false;
    }
    LOG.fine("Read API threshold is met.");
    return querySettings.getUseReadAPI();
  }

  private boolean meetsReadRatio(TableResult results) {
    LOG.finer("++enter++");
    long totalRows = results.getTotalRows();

    // SAFEGUARD: If all data has already been retrieved in the first page,
    // NEVER switch to the Read API as it would discard in-memory data and cause a double-fetch.
    if (totalRows == 0
        || totalRows < querySettings.getHighThroughputMinTableSize()
        || !results.hasNextPage()) {
      return false;
    }

    Long rowsInPage = results.getRowsInPage();
    long pageSize =
        (rowsInPage != null && rowsInPage > 0) ? rowsInPage : querySettings.getMaxResultPerPage();

    // Prevent division by zero due to potential overflows/empty sets:
    if (pageSize <= 0) {
      pageSize = 1;
    }

    return totalRows / pageSize > querySettings.getHighThroughputActivationRatio();
  }

  /**
   * Number of rows the result set returns: the query's total, capped by {@link #setMaxRows(int)}.
   */
  @VisibleForTesting
  long getEffectiveTotalRows(TableResult results) {
    long totalRows = results.getTotalRows();
    return getMaxRows() > 0 ? Math.min(getMaxRows(), totalRows) : totalRows;
  }

  BigQueryJsonResultSet processJsonResultSet(TableResult results, Job job) throws SQLException {
    List<Future<?>> taskList = new ArrayList<>();

    Schema schema = results.getSchema();
    long totalRows = getEffectiveTotalRows(results);
    BlockingQueue<BigQueryFieldValueListWrapper> fieldValueListQueue =
        new LinkedBlockingDeque<>(getBufferSize());
    BlockingQueue<Tuple<TableResult, Boolean>> rpcResponseQueue =
        new LinkedBlockingDeque<>(getPageCacheSize(getBufferSize(), schema));

    JobId jobId = results.getJobId();
    try {
      if (jobId != null) {
        // Task to make rpc calls to fetch data from the server
        Future<?> nextPageWorker =
            runNextPageTaskAsync(
                results, results.getNextPageToken(), jobId, rpcResponseQueue, fieldValueListQueue);
        taskList.add(nextPageWorker);
      } else {
        try {
          populateFirstPage(results, rpcResponseQueue);
          rpcResponseQueue.put(Tuple.of(null, false));
        } catch (InterruptedException e) {
          LOG.warning(
              "%s Interrupted @ processJsonQueryResponseResults: %s",
              Thread.currentThread().getName(), e.getMessage());
          Thread.currentThread().interrupt();
          throw new BigQueryJdbcException("Query execution was interrupted.", e);
        }
      }

      // Task to parse data received from the server to client library objects
      Future<?> populateBufferWorker =
          parseAndPopulateRpcDataAsync(schema, fieldValueListQueue, rpcResponseQueue);
      taskList.add(populateBufferWorker);
    } catch (Exception | OutOfMemoryError e) {
      for (Future<?> task : taskList) {
        if (task != null) {
          task.cancel(true);
        }
      }
      if (e instanceof OutOfMemoryError) {
        throw new BigQueryJdbcException(
            "Failed to execute query: Unable to allocate background threads to process the query"
                + " results. Connection-scoped thread pool limit of 100 threads was reached or"
                + " system is out of memory.",
            e);
      }
      if (this.isClosed) {
        if (e instanceof BigQueryJdbcException && "Statement was closed.".equals(e.getMessage())) {
          throw (BigQueryJdbcException) e;
        }
        throw new BigQueryJdbcException("Statement was closed.", e);
      }
      if (e instanceof RejectedExecutionException) {
        throw new BigQueryJdbcException(
            "Failed to execute query: Unable to allocate background threads to process the query"
                + " results. Connection-scoped thread pool limit of 100 threads was reached or"
                + " system is out of memory.",
            e);
      }
      if (e instanceof SQLException) {
        throw (e instanceof BigQueryJdbcException)
            ? (BigQueryJdbcException) e
            : new BigQueryJdbcException(e);
      }
      throw new BigQueryJdbcException(e.getMessage(), e);
    }

    Future<?>[] jsonWorkers = taskList.toArray(new Future<?>[0]);

    BigQueryJsonResultSet jsonResultSet =
        BigQueryJsonResultSet.of(
            schema, totalRows, fieldValueListQueue, this, jsonWorkers, this.bigQuery, job);
    jsonResultSet.setJobId(jobId);
    jsonResultSet.setQueryId(results.getQueryId());
    if (job == null && jobId == null) {
      jsonResultSet.setQueryStatistics(results.extractQueryStatistics());
    }
    jsonResultSetFinalizers.add(
        new BigQueryResultSetFinalizers.JsonResultSetFinalizer(
            jsonResultSet, referenceQueueJsonRs, jsonWorkers));
    return jsonResultSet;
  }

  void populateFirstPage(
      TableResult result, BlockingQueue<Tuple<TableResult, Boolean>> rpcResponseQueue) {
    LOG.finer("++enter++");
    // parse and put the first page in the pageCache before the other pages are parsed from the RPC
    // calls
    try {
      // this is the first page which we have received.
      rpcResponseQueue.put(Tuple.of(result, true));
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      LOG.warning(
          "%s Interrupted @ populateFirstPage: %s",
          Thread.currentThread().getName(), e.getMessage());
    }
  }

  @Override
  public void setFetchDirection(int direction) throws SQLException {
    if (direction != ResultSet.FETCH_FORWARD) {
      throw new BigQueryJdbcSqlFeatureNotSupportedException("Only FETCH_FORWARD is supported.");
    }
    this.fetchDirection = direction;
  }

  @VisibleForTesting
  Future<?> runNextPageTaskAsync(
      TableResult result,
      String firstPageToken,
      JobId jobId,
      BlockingQueue<Tuple<TableResult, Boolean>> rpcResponseQueue,
      BlockingQueue<BigQueryFieldValueListWrapper> bigQueryFieldValueListWrapperBlockingQueue)
      throws BigQueryJdbcException {
    LOG.finest("++enter++");
    // parse and put the first page in the pageCache before the other pages are parsed from the RPC
    // calls
    populateFirstPage(result, rpcResponseQueue);
    SpanContext parentSpanContext = Span.current().getSpanContext();

    BigQueryConnection activeConn = requireOpenConnection();
    ExecutorService executor = activeConn.getExecutorService();

    // This thread makes the RPC calls and paginates
    Runnable nextPageTask =
        Context.current()
            .wrap(
                () -> {
                  String currentPageToken = firstPageToken;
                  TableResult currentResults = result;
                  TableId destinationTable = null;

                  try {
                    if (firstPageToken != null) {
                      destinationTable = getDestinationTable(jobId);
                    }
                    while (currentPageToken != null) {
                      // do not process further pages and shutdown
                      if (isWorkerShuttingDown()) {
                        throw new InterruptedException(
                            "Pagination was interrupted or shut down before completion.");
                      }

                      SpanBuilder spanBuilder =
                          activeConn.getTracer().spanBuilder("BigQueryStatement.pagination");
                      if (parentSpanContext.isValid()) {
                        spanBuilder.addLink(parentSpanContext);
                      }
                      Span paginationSpan = spanBuilder.startSpan();
                      try (Scope scope = paginationSpan.makeCurrent()) {
                        paginationSpan.setAttribute("db.pagination.page_token", currentPageToken);

                        long startTime = System.nanoTime();
                        currentResults =
                            this.bigQuery.listTableData(
                                destinationTable,
                                TableDataListOption.pageSize(querySettings.getMaxResultPerPage()),
                                TableDataListOption.pageToken(currentPageToken));

                        currentPageToken = currentResults.getNextPageToken();
                        // this will be parsed asynchronously without blocking the current
                        // thread
                        rpcResponseQueue.put(Tuple.of(currentResults, true));
                        LOG.fine(
                            "Fetched %d results from the server in %d ms.",
                            querySettings.getMaxResultPerPage(),
                            (int) ((System.nanoTime() - startTime) / 1000000));
                      } finally {
                        paginationSpan.end();
                      }
                    }
                  } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    LOG.warning(
                        "%s Interrupted @ runNextPageTaskAsync: %s",
                        Thread.currentThread().getName(), ex.getMessage());
                    enqueueBufferError(bigQueryFieldValueListWrapperBlockingQueue, ex);
                  } catch (Throwable ex) {
                    if (ex.getCause() instanceof InterruptedException
                        || Thread.currentThread().isInterrupted()) {
                      Thread.currentThread().interrupt();
                    }
                    enqueueBufferError(bigQueryFieldValueListWrapperBlockingQueue, ex);
                    if (ex instanceof Error) {
                      throw (Error) ex;
                    }
                  } finally {
                    // this will stop the parseDataTask as well when the pagination
                    // completes
                    enqueueMarker(rpcResponseQueue, Tuple.of(null, false));
                  }
                  // We cannot do queryTaskExecutor.shutdownNow() here as populate buffer method may
                  // not
                  // have finished processing the records and even that will be interrupted
                });

    return executor.submit(nextPageTask);
  }

  /**
   * Takes TableResult from rpcResponseQueue and populates
   * bigQueryFieldValueListWrapperBlockingQueue with FieldValueList
   */
  @VisibleForTesting
  Future<?> parseAndPopulateRpcDataAsync(
      Schema schema,
      BlockingQueue<BigQueryFieldValueListWrapper> bigQueryFieldValueListWrapperBlockingQueue,
      BlockingQueue<Tuple<TableResult, Boolean>> rpcResponseQueue)
      throws BigQueryJdbcException {
    LOG.finer("++enter++");

    ExecutorService executor = requireOpenConnection().getExecutorService();

    Runnable populateBufferRunnable =
        Context.current()
            .wrap(
                () -> { // producer thread populating the buffer
                  try {
                    Iterable<FieldValueList> fieldValueLists;
                    boolean[] isComplexColumn =
                        BigQueryFieldValueListWrapper.createComplexColumnFlags(
                            schema != null ? schema.getFields() : null);
                    // as we have to process the first page
                    boolean hasRows = true;
                    while (hasRows) {
                      Tuple<TableResult, Boolean> nextPageTuple = rpcResponseQueue.take();
                      if (nextPageTuple.x() != null) {
                        fieldValueLists = nextPageTuple.x().getValues();
                      } else {
                        fieldValueLists = null;
                      }
                      hasRows = nextPageTuple.y();

                      if (isWorkerShuttingDown()) {
                        throw new InterruptedException(
                            "Buffer population was interrupted or shut down before completion.");
                      }
                      if (fieldValueLists == null) {
                        // do not process further pages and shutdown (outerloop)
                        break;
                      }

                      long startTime = System.nanoTime();
                      long results = 0;
                      for (FieldValueList fieldValueList : fieldValueLists) {

                        if (isWorkerShuttingDown()) {
                          throw new InterruptedException(
                              "Buffer population was interrupted or shut down before completion.");
                        }
                        bigQueryFieldValueListWrapperBlockingQueue.put(
                            BigQueryFieldValueListWrapper.of(
                                schema.getFields(), fieldValueList, isComplexColumn));
                        results += 1;
                      }
                      LOG.fine(
                          "Processed %d results in %d ms.",
                          results, (int) ((System.nanoTime() - startTime) / 1000000));
                    }

                  } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    bigQueryFieldValueListWrapperBlockingQueue.clear();
                    LOG.log(
                        Level.WARNING,
                        "\n"
                            + Thread.currentThread().getName()
                            + " Interrupted @ populateBufferAsync",
                        ex);
                    enqueueBufferError(bigQueryFieldValueListWrapperBlockingQueue, ex);
                  } catch (Throwable ex) {
                    if (ex.getCause() instanceof InterruptedException
                        || Thread.currentThread().isInterrupted()) {
                      Thread.currentThread().interrupt();
                      bigQueryFieldValueListWrapperBlockingQueue.clear();
                      LOG.log(
                          Level.WARNING,
                          "\n"
                              + Thread.currentThread().getName()
                              + " Interrupted @ populateBufferAsync",
                          ex);
                      enqueueBufferError(bigQueryFieldValueListWrapperBlockingQueue, ex);
                    } else {
                      enqueueBufferError(bigQueryFieldValueListWrapperBlockingQueue, ex);
                      LOG.log(
                          Level.WARNING,
                          "\n" + Thread.currentThread().getName() + " Error @ populateBufferAsync",
                          ex);
                    }
                  } finally {
                    enqueueBufferEndOfStream(bigQueryFieldValueListWrapperBlockingQueue);
                  }
                });

    return executor.submit(populateBufferRunnable);
  }

  /**
   * Helper method that determines the optimal number of caches pages to improve read performance
   */
  @VisibleForTesting
  int getPageCacheSize(int numBufferedRows, Schema schema) {
    LOG.finer("++enter++");
    // Min number of pages to cache
    final int MIN_CACHE_SIZE = 3;
    // Min number of pages to cache
    final int MAX_CACHE_SIZE = 20;
    int numColumns = schema.getFields().size();
    int numCachedPages;
    long numCachedRows = numBufferedRows;

    // TODO: Further enhance this logic depending on customer feedback on memory consumption
    if (numCachedRows > 10000) {
      // the size of numBufferedRows is quite large and as per our tests we should be able to
      // do enough even with low
      numCachedPages = 2;
    }
    // too many fields are being read, setting the page size on the lower end
    else if (numColumns > 15 && numCachedRows > 5000) {
      numCachedPages = 3;
    }
    // low pagesize with fewer number of columns, we can cache more pages
    else if (numCachedRows < 2000 && numColumns < 15) {
      numCachedPages = 20;
    }
    // default - under 10K numCachedRows with any number of columns
    else {
      numCachedPages = 5;
    }
    return numCachedPages < MIN_CACHE_SIZE
        ? MIN_CACHE_SIZE
        : (Math.min(numCachedPages, MAX_CACHE_SIZE));
  }

  @Override
  public int getFetchDirection() {
    return this.fetchDirection;
  }

  // TODO(neenu): Fix this value
  // getNumBufferedRows in querySettings is always the same withDefaultValues - 20000 buffer size
  // So, getBufferSize is also 20000.
  private int getBufferSize() {
    return (this.querySettings.getNumBufferedRows() < BigQuerySettings.DEFAULT_NUM_BUFFERED_ROWS
        ? DEFAULT_BUFFER_SIZE
        : Math.min(this.querySettings.getNumBufferedRows() * 2, 100000));
  }

  int getArrowBufferSize() {
    return DEFAULT_ARROW_BUFFER_SIZE;
  }

  /** Returns the destinationTable from jobId by calling `jobs.get` API */
  TableId getDestinationTable(JobId jobId) {
    Job job = this.bigQuery.getJob(jobId);
    LOG.finer("Destination Table retrieved from %s", job.getJobId());
    return ((QueryJobConfiguration) job.getConfiguration()).getDestinationTable();
  }

  QueryJobConfiguration.Builder getJobConfig(String query) throws BigQueryJdbcException {
    LOG.finer("++enter++");
    QueryJobConfiguration.Builder queryConfigBuilder = QueryJobConfiguration.newBuilder(query);
    if (this.querySettings.getJobTimeoutMs() > 0) {
      queryConfigBuilder.setJobTimeoutMs(this.querySettings.getJobTimeoutMs());
    }
    if (this.querySettings.getMaxBytesBilled() > 0) {
      queryConfigBuilder.setMaximumBytesBilled(this.querySettings.getMaxBytesBilled());
    }
    if (this.querySettings.getDefaultDataset() != null) {
      queryConfigBuilder.setDefaultDataset(this.querySettings.getDefaultDataset());
    }
    Map<String, String> mergedLabels = new HashMap<>();
    if (this.querySettings.getLabels() != null) {
      mergedLabels.putAll(this.querySettings.getLabels());
    }
    if (this.extraLabels != null) {
      mergedLabels.putAll(this.extraLabels);
    }
    queryConfigBuilder.setLabels(mergedLabels);
    queryConfigBuilder.setUseQueryCache(this.querySettings.getUseQueryCache());
    queryConfigBuilder.setMaxResults(this.querySettings.getMaxResultPerPage());

    BigQueryConnection activeConn = requireOpenConnection();
    BigQueryConnection.SessionState snapshot = activeConn.getSessionStateSnapshot();
    ConnectionProperty sessionProperty = snapshot.sessionInfo;
    boolean isSessionEnabled = activeConn.isSessionEnabled();
    List<ConnectionProperty> queryProperties = snapshot.queryProperties;

    List<ConnectionProperty> props =
        queryProperties != null ? new ArrayList<>(queryProperties) : new ArrayList<>();

    if (sessionProperty != null) {
      boolean hasSessionId =
          props.stream()
              .anyMatch(cp -> BigQueryConnection.SESSION_ID_KEY.equalsIgnoreCase(cp.getKey()));
      if (!hasSessionId) {
        props.add(sessionProperty);
      }
    } else if (isSessionEnabled) {
      queryConfigBuilder.setCreateSession(true);
      activeConn.markSessionCreatedByDriver();
    }

    if (!props.isEmpty()) {
      queryConfigBuilder.setConnectionProperties(props);
    }
    if (this.querySettings.getKmsKeyName() != null) {
      EncryptionConfiguration encryption =
          EncryptionConfiguration.newBuilder()
              .setKmsKeyName(this.querySettings.getKmsKeyName())
              .build();
      queryConfigBuilder.setDestinationEncryptionConfiguration(encryption);
    }
    queryConfigBuilder.setUseLegacySql(getUseLegacySql());

    return queryConfigBuilder;
  }

  private boolean getUseLegacySql() {
    return QueryDialectType.BIG_QUERY.equals(
        QueryDialectType.valueOf(this.querySettings.getQueryDialect()));
  }

  boolean isEnableTimestampPicos() {
    return this.querySettings.isEnableTimestampPicos();
  }

  private boolean ensureDatasetAndCheckNeedsTableExpiration(String datasetName)
      throws BigQueryJdbcException {
    BigQueryConnection activeConn = requireOpenConnection();
    return this.largeResultDestinations.ensureDatasetAndCheckNeedsTableExpiration(
        this.bigQuery,
        activeConn,
        datasetName,
        this.querySettings.getDestinationDatasetExpirationTime(),
        this::checkNotClosedOrCanceled);
  }

  private String getDefaultDestinationTable() {
    return DEFAULT_TABLE_NAME + UUID.randomUUID().toString().replace("-", "_");
  }

  @InternalApi
  JobIdWrapper insertJob(JobConfiguration jobConfiguration) throws SQLException {
    LOG.finer("++enter++");
    Job job;
    JobInfo jobInfo = JobInfo.of(jobConfiguration);
    try {
      job = this.bigQuery.create(jobInfo);
    } catch (BigQueryException ex) {
      throw new BigQueryJdbcException(ex);
    }
    return new JobIdWrapper(job.getJobId(), null, null);
  }

  @Override
  public void setFetchSize(int rows) throws SQLException {
    if (rows < 0) {
      throw new SQLException("Fetch size must be >= 0");
    }
    this.fetchSize = rows;
  }

  @Override
  public int getFetchSize() {
    return this.fetchSize;
  }

  /**
   * Gets the extra labels for this statement.
   *
   * @return A map of the extra labels.
   */
  public Map<String, String> getExtraLabels() {
    return this.extraLabels;
  }

  /**
   * Sets the extra labels for this statement.
   *
   * @param extraLabels A map of the extra labels.
   */
  public void setExtraLabels(Map<String, String> extraLabels) {
    this.extraLabels = extraLabels;
  }

  @Override
  public int getResultSetConcurrency() {
    return ResultSet.CONCUR_READ_ONLY;
  }

  ResultSet getCurrentResultSet() {
    return this.currentResultSet;
  }

  @Override
  public int getResultSetType() {
    return ResultSet.TYPE_FORWARD_ONLY;
  }

  /**
   * Wraps jobId and the firstPage of QueryResponse, so that we can avoid RPC to fetch the first
   * page again
   */
  static class JobIdWrapper {

    private JobId jobId;
    private TableResult firstPage;
    private ArrayList<Job> jobs;

    public JobIdWrapper(JobId jobId, TableResult firstPage, ArrayList<Job> jobs) {
      this.jobId = jobId;
      this.firstPage = firstPage;
      this.jobs = jobs;
    }

    JobId getJobId() {
      return this.jobId;
    }

    void setJobId(JobId jobId) {
      this.jobId = jobId;
    }

    TableResult getResults() {
      return this.firstPage;
    }

    void setResults(TableResult firstPage) {
      this.firstPage = firstPage;
    }

    ArrayList<Job> getJobs() {
      return jobs;
    }

    void setJobs(ArrayList<Job> jobs) {
      this.jobs = jobs;
    }
  }

  @Override
  public void addBatch(String sql) throws SQLException {
    if (sql == null || sql.isEmpty()) {
      return;
    }
    sql = sql.trim();
    if (!sql.endsWith(";")) {
      sql += "; ";
    }
    SqlType sqlType = getQueryType(QueryJobConfiguration.newBuilder(sql).build(), null);
    if (!SqlType.DML.equals(sqlType)) {
      IllegalArgumentException ex =
          new IllegalArgumentException("addBatch currently supports DML operations.");
      LOG.severe(ex.getMessage(), ex);
      throw ex;
    }
    this.batchQueries.add(sql);
  }

  @Override
  public void clearBatch() {
    this.batchQueries.clear();
  }

  @Override
  public int[] executeBatch() throws SQLException {
    LOG.finest("++enter++");
    validateExecution();
    return BigQueryJdbcOpenTelemetry.withTracing(
        "BigQueryStatement.executeBatch",
        this.connection,
        null,
        () -> {
          Span span = Span.current();
          span.setAttribute(
              BigQueryJdbcOpenTelemetry.DB_STATEMENT_COUNT_KEY, this.batchQueries.size());
          span.setAttribute(
              AttributeKey.stringArrayKey(BigQueryJdbcOpenTelemetry.DB_BATCH_STATEMENTS_KEY),
              new ArrayList<>(this.batchQueries));

          String combinedQueries = String.join("", this.batchQueries);

          return executeBatchImpl(combinedQueries);
        });
  }

  private int[] executeBatchImpl(String combinedQueries) throws SQLException {
    prepareForExecution();
    int[] result = new int[this.batchQueries.size()];
    if (this.batchQueries.isEmpty()) {
      return result;
    }

    QueryJobConfiguration.Builder jobConfiguration = getJobConfig(combinedQueries);
    jobConfiguration.setPriority(QueryJobConfiguration.Priority.BATCH);
    runQuery(combinedQueries, jobConfiguration.build());

    int i = 0;
    while (getUpdateCount() != -1 && i < this.batchQueries.size()) {
      result[i] = getUpdateCount();
      getMoreResults();
      i++;
    }

    clearBatch();

    recordFeature(DriverFeature.DRIVER_FEATURE_BATCH_OPERATIONS);

    return result;
  }

  void attachPooledProxies(Connection logicalConnection, Statement logicalStatementProxy) {
    this.logicalConnection = logicalConnection;
    this.logicalStatementProxy = logicalStatementProxy;
  }

  Statement getLogicalStatementProxy() {
    return this.logicalStatementProxy;
  }

  @Override
  public Connection getConnection() {
    Connection owner = this.logicalConnection;
    return owner != null ? owner : this.connection;
  }

  public boolean hasMoreResults() {
    JobIdWrapper parent = this.parentJobId;
    if (parent == null) {
      return false;
    }
    return this.currentJobIdIndex + 1 < parent.getJobs().size();
  }

  @Override
  public boolean getMoreResults(int current) throws SQLException {
    checkClosed();
    return getMoreResultsImpl(current);
  }

  private boolean getMoreResultsImpl(int current) throws SQLException {
    if (current != CLOSE_CURRENT_RESULT) {
      throw new BigQueryJdbcSqlFeatureNotSupportedException(
          "The JDBC driver only supports Statement.CLOSE_CURRENT_RESULT.");
    }

    try {
      closeCurrentResultSet(/* honorCloseOnCompletion= */ true);
      // Statement can be closed if it was the last result
      if (isClosed) {
        return false;
      }

      Job currentJob = getNextJob();
      if (currentJob != null) {
        return handleQueryResult(this.scriptQuery, currentJob) == SqlType.SELECT;
      } else {
        resetStatementFields();
        return false;
      }
    } catch (InterruptedException ex) {
      Thread.currentThread().interrupt();
      throw new BigQueryJdbcException("Interrupted during getMoreResults", ex);
    }
  }

  @Override
  public int getResultSetHoldability() {
    return ResultSet.CLOSE_CURSORS_AT_COMMIT;
  }

  @Override
  public boolean isClosed() {
    return this.isClosed;
  }

  @Override
  public void setPoolable(boolean poolable) {
    this.poolable = poolable;
  }

  @Override
  public boolean isPoolable() {
    return this.poolable;
  }

  @Override
  public void closeOnCompletion() {
    this.closeOnCompletion = true;
  }

  @Override
  public boolean isCloseOnCompletion() {
    return this.closeOnCompletion;
  }

  @Override
  public <T> T unwrap(Class<T> iface) throws SQLException {
    if (iface.isInstance(this)) {
      return iface.cast(this);
    }
    throw new BigQueryJdbcException("Cannot unwrap to " + iface.getName());
  }

  @Override
  public boolean isWrapperFor(Class<?> iface) throws SQLException {
    return iface != null && iface.isInstance(this);
  }

  protected void logQueryExecutionStart(String sql) {
    if (sql == null) {
      return;
    }
    String truncatedSql = truncateQuery(sql);
    LOG.info("Executing query: %s", truncatedSql);
    LOG.info(
        "Using query settings: %s",
        BigQueryConnection.sanitizeForLog(this.querySettings.toString()));
  }

  private String truncateQuery(String sql) {
    if (sql == null) {
      return null;
    }
    String sanitizedSql = sql.trim().replaceAll("\\s+", " ");
    return sanitizedSql.length() > 256 ? sanitizedSql.substring(0, 256) + "..." : sanitizedSql;
  }

  /** Throws a {@link BigQueryJdbcException} if this object is closed */
  void checkClosed() throws SQLException {
    if (isClosed()) {
      throw new BigQueryJdbcException("This " + getClass().getName() + " has been closed");
    }
  }

  /**
   * Validates that the statement is open and that execution configuration settings are compatible.
   *
   * @throws SQLException if the statement is closed or settings are incompatible
   */
  void validateExecution() throws SQLException {
    checkClosed();
    if (isEnableTimestampPicos() && getUseLegacySql()) {
      throw new BigQueryJdbcException(
          "Picosecond data is incompatible with Legacy SQL. "
              + "To query your Picosecond data, please set QueryDialect to SQL "
              + "and restructure your query as a Standard SQL query.");
    }
  }

  enum SqlType {
    SELECT,
    DML,
    DML_EXTRA,
    DDL,
    SCRIPT,
    TCL,
    EXPORT,
    OTHER
  }

  enum QueryDialectType {
    SQL,
    BIG_QUERY
  }

  private boolean isWorkerShuttingDown() {
    if (Thread.currentThread().isInterrupted()) {
      return true;
    }
    BigQueryConnection conn = this.connection;
    if (conn == null) {
      return true;
    }
    ExecutorService executor = conn.getExecutorService();
    return executor != null && executor.isShutdown();
  }

  private <T> void enqueueMarker(BlockingQueue<T> queue, T marker) {
    if (isWorkerShuttingDown()) {
      queue.offer(marker);
      return;
    }
    try {
      queue.put(marker);
    } catch (InterruptedException ie) {
      Thread.currentThread().interrupt();
    }
  }

  private void enqueueError(BlockingQueue<BigQueryArrowBatchWrapper> queue, Throwable e) {
    enqueueMarker(queue, BigQueryArrowBatchWrapper.ofError(e));
  }

  private void enqueueEndOfStream(BlockingQueue<BigQueryArrowBatchWrapper> queue) {
    enqueueMarker(queue, BigQueryArrowBatchWrapper.of(null, true));
  }

  private void enqueueBufferError(BlockingQueue<BigQueryFieldValueListWrapper> queue, Throwable e) {
    enqueueMarker(queue, BigQueryFieldValueListWrapper.ofError(e));
  }

  private void enqueueBufferEndOfStream(BlockingQueue<BigQueryFieldValueListWrapper> queue) {
    enqueueMarker(queue, BigQueryFieldValueListWrapper.ofEndOfStream(null));
  }

  QueryStatistics describePositionalParameterQuery(String query)
      throws BigQueryJdbcException, BigQueryJdbcSqlSyntaxErrorException {
    LOG.finer("++enter++");
    return getQueryStatistics(getJobConfig(query).setParameterMode("POSITIONAL").build());
  }
}

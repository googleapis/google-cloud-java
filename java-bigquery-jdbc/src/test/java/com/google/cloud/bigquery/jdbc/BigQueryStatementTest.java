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

import static com.google.cloud.bigquery.jdbc.utils.ArrowUtilities.serializeSchema;
import static com.google.common.truth.Truth.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.withSettings;

import com.google.api.gax.paging.Page;
import com.google.api.gax.rpc.ApiException;
import com.google.api.gax.rpc.ServerStream;
import com.google.api.gax.rpc.ServerStreamingCallable;
import com.google.api.gax.rpc.StatusCode;
import com.google.cloud.ServiceOptions;
import com.google.cloud.Tuple;
import com.google.cloud.bigquery.Acl;
import com.google.cloud.bigquery.BigQuery;
import com.google.cloud.bigquery.BigQuery.JobListOption;
import com.google.cloud.bigquery.BigQuery.QueryResultsOption;
import com.google.cloud.bigquery.BigQuery.TableDataListOption;
import com.google.cloud.bigquery.BigQueryError;
import com.google.cloud.bigquery.BigQueryException;
import com.google.cloud.bigquery.BigQueryOptions;
import com.google.cloud.bigquery.Dataset;
import com.google.cloud.bigquery.DatasetId;
import com.google.cloud.bigquery.DatasetInfo;
import com.google.cloud.bigquery.Field;
import com.google.cloud.bigquery.FieldList;
import com.google.cloud.bigquery.FieldValue;
import com.google.cloud.bigquery.FieldValueList;
import com.google.cloud.bigquery.Job;
import com.google.cloud.bigquery.JobId;
import com.google.cloud.bigquery.JobInfo;
import com.google.cloud.bigquery.JobStatistics;
import com.google.cloud.bigquery.JobStatistics.QueryStatistics;
import com.google.cloud.bigquery.JobStatistics.QueryStatistics.StatementType;
import com.google.cloud.bigquery.JobStatistics.ScriptStatistics;
import com.google.cloud.bigquery.JobStatistics.SessionInfo;
import com.google.cloud.bigquery.QueryJobConfiguration;
import com.google.cloud.bigquery.QueryJobConfiguration.Priority;
import com.google.cloud.bigquery.Schema;
import com.google.cloud.bigquery.StandardSQLTypeName;
import com.google.cloud.bigquery.TableId;
import com.google.cloud.bigquery.TableInfo;
import com.google.cloud.bigquery.TableResult;
import com.google.cloud.bigquery.exception.BigQueryJdbcException;
import com.google.cloud.bigquery.exception.BigQueryJdbcSqlSyntaxErrorException;
import com.google.cloud.bigquery.jdbc.BigQueryStatement.JobIdWrapper;
import com.google.cloud.bigquery.jdbc.telemetry.v1.DriverFeature;
import com.google.cloud.bigquery.jdbc.telemetry.v1.TelemetryManager;
import com.google.cloud.bigquery.spi.BigQueryRpcFactory;
import com.google.cloud.bigquery.storage.v1.ArrowRecordBatch;
import com.google.cloud.bigquery.storage.v1.ArrowSchema;
import com.google.cloud.bigquery.storage.v1.ArrowSerializationOptions;
import com.google.cloud.bigquery.storage.v1.BigQueryReadClient;
import com.google.cloud.bigquery.storage.v1.CreateReadSessionRequest;
import com.google.cloud.bigquery.storage.v1.ReadRowsRequest;
import com.google.cloud.bigquery.storage.v1.ReadRowsResponse;
import com.google.cloud.bigquery.storage.v1.ReadSession;
import com.google.cloud.bigquery.storage.v1.ReadStream;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.Maps;
import io.opentelemetry.api.baggage.Baggage;
import io.opentelemetry.api.common.AttributeKey;
import io.opentelemetry.api.trace.Span;
import io.opentelemetry.api.trace.Tracer;
import io.opentelemetry.context.Context;
import io.opentelemetry.context.Scope;
import io.opentelemetry.sdk.testing.junit5.OpenTelemetryExtension;
import io.opentelemetry.sdk.trace.data.SpanData;
import java.io.IOException;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.LinkedBlockingDeque;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.apache.arrow.memory.RootAllocator;
import org.apache.arrow.vector.BitVector;
import org.apache.arrow.vector.FieldVector;
import org.apache.arrow.vector.IntVector;
import org.apache.arrow.vector.VectorSchemaRoot;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class BigQueryStatementTest {

  @RegisterExtension
  public static final OpenTelemetryExtension otelTesting = OpenTelemetryExtension.create();

  private BigQueryConnection bigQueryConnection;
  private static final String PROJECT = "project";

  private BigQueryRpcFactory rpcFactoryMock;

  private BigQueryReadClient storageReadClient;

  private BigQuery bigquery;

  private BigQueryStatement bigQueryStatement;

  private final String query = "select * from test";

  private final String jobIdVal = UUID.randomUUID().toString();

  private JobId jobId;

  private static final FieldList fieldList =
      FieldList.of(
          Field.of("first", StandardSQLTypeName.BOOL),
          Field.of("second", StandardSQLTypeName.INT64));

  private static final String DEFAULT_TEST_DATASET = "bigquery_test_dataset";

  private static final TableId TABLE_ID = TableId.of(DEFAULT_TEST_DATASET, PROJECT);

  private static ArrowSchema arrowSchema;

  private final Map<String, String> LABELS =
      new HashMap<String, String>() {
        {
          put("key1", "val1");
          put("key2", "val2");
          put("key3", "val3");
        }
      };

  private Job getJobMock(
      TableResult result, QueryJobConfiguration configuration, StatementType type)
      throws InterruptedException {
    Job job = mock(Job.class);
    JobStatistics.QueryStatistics statistics = mock(QueryStatistics.class);
    JobId jobId = mock(JobId.class);
    doReturn(result).when(job).getQueryResults(any(QueryResultsOption.class));
    doReturn(jobId).when(job).getJobId();
    doReturn(configuration).when(job).getConfiguration();
    doReturn(statistics).when(job).getStatistics();
    doReturn(type).when(statistics).getStatementType();
    return job;
  }

  private TableResult setupMockQueryResults(JobId jobId, StatementType type, Long affectedRows)
      throws Exception {
    doReturn(true).when(bigQueryConnection).getUseStatelessQueryMode();
    TableResult tableResultMock = mock(TableResult.class);
    doReturn(jobId).when(tableResultMock).getJobId();
    doReturn(Schema.of()).when(tableResultMock).getSchema();
    doReturn(type).when(tableResultMock).getStatementType();
    if (affectedRows != null) {
      doReturn(affectedRows).when(tableResultMock).getNumDmlAffectedRows();
    }
    doReturn(tableResultMock)
        .when(bigquery)
        .queryWithTimeout(any(QueryJobConfiguration.class), any(), any());

    Job jobMock = getJobMock(tableResultMock, null, type);
    if (affectedRows != null) {
      JobStatistics.QueryStatistics stats = (JobStatistics.QueryStatistics) jobMock.getStatistics();
      doReturn(affectedRows).when(stats).getNumDmlAffectedRows();
    }
    doReturn(jobMock).when(bigquery).getJob(any(JobId.class));
    doReturn(jobMock).when(jobMock).waitFor();

    Job dryRunJobMock = getJobMock(null, null, type);
    doReturn(dryRunJobMock).when(bigquery).create(any(JobInfo.class));
    return tableResultMock;
  }

  private ExecutorService testExecutorService;

  @BeforeEach
  public void setUp() throws IOException, SQLException {
    bigQueryConnection = mock(BigQueryConnection.class);
    doReturn(
            otelTesting
                .getOpenTelemetry()
                .getTracer(BigQueryJdbcOpenTelemetry.INSTRUMENTATION_SCOPE_NAME))
        .when(bigQueryConnection)
        .getTracer();
    doReturn(Context.current()).when(bigQueryConnection).getOtelContext();
    rpcFactoryMock = mock(BigQueryRpcFactory.class);
    bigquery = mock(BigQuery.class);
    bigQueryConnection.bigQuery = bigquery;
    storageReadClient = mock(BigQueryReadClient.class);
    jobId = JobId.newBuilder().setJob(jobIdVal).build();

    doReturn(bigquery).when(bigQueryConnection).getBigQuery();
    doReturn("test-connection-id").when(bigQueryConnection).getConnectionId();
    doReturn(10L).when(bigQueryConnection).getJobTimeoutInSeconds();
    doReturn(10L).when(bigQueryConnection).getMaxBytesBilled();
    doReturn(LABELS).when(bigQueryConnection).getLabels();
    doReturn(BigQueryJdbcUrlUtility.DEFAULT_QUERY_DIALECT_VALUE)
        .when(bigQueryConnection)
        .getQueryDialect();
    doReturn(1000L).when(bigQueryConnection).getMaxResults();
    testExecutorService = Executors.newSingleThreadExecutor();
    doReturn(testExecutorService).when(bigQueryConnection).getExecutorService();
    doReturn(BigQueryConnection.SessionState.empty())
        .when(bigQueryConnection)
        .getSessionStateSnapshot();
    doReturn(new LargeResultDestinations(Runnable::run))
        .when(bigQueryConnection)
        .getLargeResultDestinations();

    bigQueryStatement = new BigQueryStatement(bigQueryConnection);
    VectorSchemaRoot vectorSchemaRoot = getTestVectorSchemaRoot();
    arrowSchema =
        ArrowSchema.newBuilder()
            .setSerializedSchema(serializeSchema(vectorSchemaRoot.getSchema()))
            .build();
    // bigQueryConnection.addOpenStatements(bigQueryStatement);

  }

  @AfterEach
  public void tearDown() {
    if (testExecutorService != null) {
      testExecutorService.shutdownNow();
    }
  }

  private VectorSchemaRoot getTestVectorSchemaRoot() {
    RootAllocator allocator = new RootAllocator();
    BitVector boolField =
        new BitVector("boolField", allocator); // Mapped with StandardSQLTypeName.BOOL
    boolField.allocateNew(2);
    boolField.set(0, 0);
    boolField.setValueCount(1);
    IntVector int64Filed =
        new IntVector("int64Filed", allocator); // Mapped with StandardSQLTypeName.INT64
    int64Filed.allocateNew(2);
    int64Filed.set(0, 1);
    int64Filed.setValueCount(1);
    List<FieldVector> fieldVectors = ImmutableList.of(boolField, int64Filed);
    return new VectorSchemaRoot(fieldVectors);
  }

  private BigQueryOptions createBigQueryOptionsForProject(
      String project, BigQueryRpcFactory rpcFactory) {
    return BigQueryOptions.newBuilder()
        .setProjectId(project)
        .setServiceRpcFactory(rpcFactory)
        .setRetrySettings(ServiceOptions.getNoRetrySettings())
        .build();
  }

  @Test
  public void testStatementNonNull() {
    assertThat(bigQueryStatement).isNotNull();
  }

  @Disabled
  public void testExecFastQueryPath() throws SQLException, InterruptedException {
    JobIdWrapper jobIdWrapper = new JobIdWrapper(jobId, null, null);
    BigQueryStatement bigQueryStatementSpy = Mockito.spy(bigQueryStatement);

    TableResult result = Mockito.mock(TableResult.class);
    BigQueryJsonResultSet jsonResultSet = mock(BigQueryJsonResultSet.class);
    QueryJobConfiguration jobConfiguration = QueryJobConfiguration.newBuilder(query).build();

    doReturn(result).when(bigquery).query(jobConfiguration);
    doReturn(jsonResultSet).when(bigQueryStatementSpy).processJsonResultSet(eq(result), any());

    bigQueryStatementSpy.runQuery(query, jobConfiguration);
    // verify the statement's state
    assertThat(bigQueryStatementSpy.jobIds.size()).isEqualTo(1); // job id should be created
    assertThat(bigQueryStatementSpy.jobIds.get(0)).isNotNull();
    // assertThat(bigQueryStatementSpy.currentResultSet).isNotNull();

  }

  @Test
  public void testExecSlowQueryPath() throws SQLException, InterruptedException {
    JobIdWrapper jobIdWrapper = new JobIdWrapper(jobId, null, null);
    BigQueryStatement bigQueryStatementSpy = Mockito.spy(bigQueryStatement);
    TableResult tableResult = mock(TableResult.class);
    QueryJobConfiguration queryJobConfiguration =
        QueryJobConfiguration.newBuilder(query)
            .setPriority(Priority.BATCH) // query settings for slow query path
            .build();
    Job job = getJobMock(tableResult, queryJobConfiguration, StatementType.SELECT);

    doReturn(job).when(bigquery).queryWithTimeout(any(), any(), any());

    doReturn(jobIdWrapper)
        .when(bigQueryStatementSpy)
        .insertJob(any(com.google.cloud.bigquery.JobConfiguration.class));
    doReturn(false).when(bigQueryStatementSpy).useReadAPI(eq(tableResult));
    doReturn(mock(JobId.class)).when(tableResult).getJobId();

    ResultSet bigQueryJsonResultSet = mock(BigQueryJsonResultSet.class);

    doReturn(bigQueryJsonResultSet)
        .when(bigQueryStatementSpy)
        .processJsonResultSet(any(TableResult.class), any());

    bigQueryStatementSpy.runQuery(query, queryJobConfiguration);
    // verify the statement's state
    // job id is created during runQuery, but cleaned up after function completes.
    assertThat(bigQueryStatementSpy.jobIds.size()).isEqualTo(0);
    assertThat(bigQueryStatementSpy.getResultSet()).isEqualTo(bigQueryJsonResultSet);
  }

  @Test
  public void getArrowResultSetTest() throws SQLException {
    BigQueryStatement bigQueryStatementSpy = Mockito.spy(bigQueryStatement);
    BigQueryReadClient bigQueryReadClient = Mockito.spy(mock(BigQueryReadClient.class));
    Schema schema = Schema.of(fieldList);
    ReadSession readSession = ReadSession.getDefaultInstance();
    doReturn(bigQueryReadClient).when(bigQueryStatementSpy).getBigQueryReadClient();
    doReturn(readSession)
        .when(bigQueryStatementSpy)
        .getReadSession(any(CreateReadSessionRequest.class));
    Future<?> mockWorker = mock(Future.class);
    doReturn(mockWorker)
        .when(bigQueryStatementSpy)
        .populateArrowBufferedQueue(
            any(ReadSession.class), any(BlockingQueue.class), any(BigQueryReadClient.class));

    doReturn(arrowSchema).when(bigQueryStatementSpy).getArrowSchema(any(ReadSession.class));

    JobId jobId = JobId.of("123");
    TableResult result = Mockito.mock(TableResult.class);
    doReturn(schema).when(result).getSchema();
    doReturn(10L).when(result).getTotalRows();
    doReturn(TABLE_ID).when(bigQueryStatementSpy).getDestinationTable(any());
    doReturn(jobId).when(result).getJobId();
    Job job = mock(Job.class);
    doReturn(mock(QueryStatistics.class)).when(job).getStatistics();
    doReturn(job).when(bigquery).getJob(jobId);

    ResultSet resultSet = bigQueryStatementSpy.processArrowResultSet(result, null);
    assertThat(resultSet).isNotNull();
    assertThat(resultSet).isInstanceOf(BigQueryArrowResultSet.class);
    assertThat(resultSet.isLast()).isFalse(); // as we have 10 rows

    ArgumentCaptor<CreateReadSessionRequest> requestCaptor =
        ArgumentCaptor.forClass(CreateReadSessionRequest.class);
    verify(bigQueryStatementSpy).getReadSession(requestCaptor.capture());
    assertThat(
            requestCaptor
                .getValue()
                .getReadSession()
                .getReadOptions()
                .hasArrowSerializationOptions())
        .isFalse();
  }

  @Test
  public void testProcessArrowResultSetWithTimestampPicos() throws SQLException {
    doReturn(true).when(bigQueryConnection).isEnableTimestampPicos();
    BigQueryStatement stmt = new BigQueryStatement(bigQueryConnection);
    BigQueryStatement bigQueryStatementSpy = Mockito.spy(stmt);
    BigQueryReadClient bigQueryReadClient = Mockito.spy(mock(BigQueryReadClient.class));
    Schema schema = Schema.of(fieldList);
    ReadSession readSession = ReadSession.getDefaultInstance();
    doReturn(bigQueryReadClient).when(bigQueryStatementSpy).getBigQueryReadClient();
    doReturn(readSession)
        .when(bigQueryStatementSpy)
        .getReadSession(any(CreateReadSessionRequest.class));
    Future<?> mockWorker = mock(Future.class);
    doReturn(mockWorker)
        .when(bigQueryStatementSpy)
        .populateArrowBufferedQueue(
            any(ReadSession.class), any(BlockingQueue.class), any(BigQueryReadClient.class));

    doReturn(arrowSchema).when(bigQueryStatementSpy).getArrowSchema(any(ReadSession.class));

    JobId jobId = JobId.of("123");
    TableResult result = Mockito.mock(TableResult.class);
    doReturn(schema).when(result).getSchema();
    doReturn(10L).when(result).getTotalRows();
    doReturn(TABLE_ID).when(bigQueryStatementSpy).getDestinationTable(any());
    doReturn(jobId).when(result).getJobId();
    Job job = mock(Job.class);
    doReturn(mock(QueryStatistics.class)).when(job).getStatistics();
    doReturn(job).when(bigquery).getJob(jobId);

    ResultSet resultSet = bigQueryStatementSpy.processArrowResultSet(result, null);
    assertThat(resultSet).isNotNull();

    ArgumentCaptor<CreateReadSessionRequest> requestCaptor =
        ArgumentCaptor.forClass(CreateReadSessionRequest.class);
    verify(bigQueryStatementSpy).getReadSession(requestCaptor.capture());
    assertThat(
            requestCaptor
                .getValue()
                .getReadSession()
                .getReadOptions()
                .getArrowSerializationOptions()
                .getPicosTimestampPrecision())
        .isEqualTo(ArrowSerializationOptions.PicosTimestampPrecision.TIMESTAMP_PRECISION_PICOS);
  }

  @Test
  public void getJobTimeoutTest() throws Exception {
    QueryJobConfiguration jobConfig = bigQueryStatement.getJobConfig("select 1").build();
    assertEquals(10000L, jobConfig.getJobTimeoutMs().longValue());
  }

  @Test
  public void getMaxBytesBilledTest() throws Exception {
    QueryJobConfiguration jobConfig = bigQueryStatement.getJobConfig("select 1").build();
    assertEquals(10L, jobConfig.getMaximumBytesBilled().longValue());
  }

  @Test
  public void testSetMaxRowsJson() throws SQLException {
    assertEquals(0, bigQueryStatement.getMaxRows());
    bigQueryStatement.setMaxRows(10);
    assertEquals(10, bigQueryStatement.getMaxRows());
  }

  @Test
  public void testGetEffectiveTotalRowsIsCappedByMaxRows() throws SQLException {
    TableResult result = mock(TableResult.class);
    doReturn(10L).when(result).getTotalRows();

    assertEquals(10, bigQueryStatement.getEffectiveTotalRows(result));
    // A limit larger than the result must not inflate the total (isLast() relies on it).
    bigQueryStatement.setMaxRows(1000);
    assertEquals(10, bigQueryStatement.getEffectiveTotalRows(result));
    bigQueryStatement.setMaxRows(5);
    assertEquals(5, bigQueryStatement.getEffectiveTotalRows(result));
  }

  @Test
  public void setQueryTimeoutTest() throws Exception {
    bigQueryStatement.setQueryTimeout(3);
    BigQueryStatement bigQueryStatementSpy = Mockito.spy(bigQueryStatement);

    TableResult result = Mockito.mock(TableResult.class);
    BigQueryJsonResultSet jsonResultSet = mock(BigQueryJsonResultSet.class);
    QueryJobConfiguration jobConfiguration =
        QueryJobConfiguration.newBuilder(query).setJobTimeoutMs(10000L).build();

    Job job = getJobMock(result, jobConfiguration, StatementType.SELECT);
    doReturn(job).when(bigquery).queryWithTimeout(any(), any(), any());

    doReturn(jsonResultSet).when(bigQueryStatementSpy).processJsonResultSet(eq(result), any());
    ArgumentCaptor<QueryJobConfiguration> captor =
        ArgumentCaptor.forClass(QueryJobConfiguration.class);

    bigQueryStatementSpy.runQuery(query, jobConfiguration);
    verify(bigquery).queryWithTimeout(captor.capture(), any(), any());
    QueryJobConfiguration jobConfig = captor.getValue();
    assertEquals(3000L, jobConfig.getJobTimeoutMs().longValue());
  }

  @Test
  public void getLabelsTest() throws Exception {
    QueryJobConfiguration jobConfig = bigQueryStatement.getJobConfig("select 1").build();
    Map<String, String> expected =
        new HashMap<String, String>() {
          {
            put("key1", "val1");
            put("key2", "val2");
            put("key3", "val3");
          }
        };

    assertTrue(Maps.difference(expected, jobConfig.getLabels()).areEqual());
  }

  @Test
  public void getUpdateCountTest() {
    bigQueryStatement.setUpdateCount(100L);
    assertEquals(100, bigQueryStatement.getUpdateCount());
    assertEquals(100L, bigQueryStatement.getLargeUpdateCount());
  }

  @Test
  public void testSetExtraLabels() {
    Map<String, String> extraLabels = new HashMap<>();
    extraLabels.put("extraKey1", "extraVal1");
    bigQueryStatement.setExtraLabels(extraLabels);
    assertEquals(extraLabels, bigQueryStatement.getExtraLabels());
  }

  @Test
  public void testGetJobConfigWithExtraLabels() throws SQLException {
    Map<String, String> extraLabels = new HashMap<>();
    extraLabels.put("extraKey1", "extraVal1");
    extraLabels.put("key1", "overrideVal1"); // Override connection label
    bigQueryStatement.setExtraLabels(extraLabels);

    QueryJobConfiguration jobConfig = bigQueryStatement.getJobConfig("select 1").build();
    Map<String, String> expectedLabels = new HashMap<>();
    expectedLabels.put("key1", "overrideVal1");
    expectedLabels.put("key2", "val2");
    expectedLabels.put("key3", "val3");
    expectedLabels.put("extraKey1", "extraVal1");

    assertTrue(Maps.difference(expectedLabels, jobConfig.getLabels()).areEqual());
  }

  @Test
  public void testExecute_legacySqlWithEnableTimestampPicos_throwsException() throws SQLException {
    BigQueryConnection mockConn = mock(BigQueryConnection.class);
    doReturn(BigQueryConnection.SessionState.empty()).when(mockConn).getSessionStateSnapshot();
    doReturn("BIG_QUERY").when(mockConn).getQueryDialect();
    doReturn(true).when(mockConn).isEnableTimestampPicos();

    BigQueryStatement statement = new BigQueryStatement(mockConn);

    BigQueryJdbcException ex =
        assertThrows(BigQueryJdbcException.class, () -> statement.execute("select 1"));
    assertTrue(ex.getMessage().contains("Picosecond data is incompatible with Legacy SQL"));
    assertTrue(ex.getMessage().contains("please set QueryDialect to SQL"));
  }

  @Test
  public void testGetJobConfig_standardSql_setsUseLegacySqlFalse() throws SQLException {
    BigQueryConnection mockConn = mock(BigQueryConnection.class);
    doReturn(BigQueryConnection.SessionState.empty()).when(mockConn).getSessionStateSnapshot();
    doReturn("SQL").when(mockConn).getQueryDialect();

    BigQueryStatement statement = new BigQueryStatement(mockConn);

    QueryJobConfiguration jobConfig = statement.getJobConfig("select 1").build();
    assertNotNull(jobConfig);
    assertFalse(jobConfig.useLegacySql());
  }

  @Test
  public void testGetJobConfig_legacySql_setsUseLegacySqlTrue() throws SQLException {
    BigQueryConnection mockConn = mock(BigQueryConnection.class);
    doReturn(BigQueryConnection.SessionState.empty()).when(mockConn).getSessionStateSnapshot();
    doReturn("BIG_QUERY").when(mockConn).getQueryDialect();

    BigQueryStatement statement = new BigQueryStatement(mockConn);

    QueryJobConfiguration jobConfig = statement.getJobConfig("select 1").build();
    assertNotNull(jobConfig);
    assertTrue(jobConfig.useLegacySql());
  }

  @Test
  public void testJoblessQuery() throws SQLException, InterruptedException {
    // 1. Test JobCreationMode=2 (jobless)
    doReturn(true).when(bigQueryConnection).getUseStatelessQueryMode();
    BigQueryStatement joblessStatement = new BigQueryStatement(bigQueryConnection);
    BigQueryStatement joblessStatementSpy = Mockito.spy(joblessStatement);

    TableResult tableResultMock = mock(TableResult.class);
    doReturn("queryId").when(tableResultMock).getQueryId();
    doReturn(null).when(tableResultMock).getJobId();
    doReturn(StatementType.SELECT).when(tableResultMock).getStatementType();
    doReturn(tableResultMock)
        .when(bigquery)
        .queryWithTimeout(any(QueryJobConfiguration.class), any(), any());
    doReturn(mock(BigQueryJsonResultSet.class))
        .when(joblessStatementSpy)
        .processJsonResultSet(eq(tableResultMock), any());

    joblessStatementSpy.executeQuery("SELECT 1");

    verify(bigquery).queryWithTimeout(any(QueryJobConfiguration.class), any(), any());
    verify(bigquery, Mockito.never()).create(any(JobInfo.class));

    // 2. Test JobCreationMode=1 (jobful)
    Mockito.reset(bigquery);
    doReturn(false).when(bigQueryConnection).getUseStatelessQueryMode();
    BigQueryStatement jobfulStatement = new BigQueryStatement(bigQueryConnection);
    BigQueryStatement jobfulStatementSpy = Mockito.spy(jobfulStatement);

    TableResult tableResultJobfulMock = mock(TableResult.class);
    QueryJobConfiguration jobConf = QueryJobConfiguration.newBuilder("SELECT 1").build();
    Job jobMock = getJobMock(tableResultJobfulMock, jobConf, StatementType.SELECT);
    doReturn(jobMock)
        .when(bigquery)
        .queryWithTimeout(any(QueryJobConfiguration.class), any(), any());
    doReturn(mock(BigQueryJsonResultSet.class))
        .when(jobfulStatementSpy)
        .processJsonResultSet(eq(tableResultJobfulMock), any());

    jobfulStatementSpy.executeQuery("SELECT 1");

    verify(bigquery).queryWithTimeout(any(QueryJobConfiguration.class), any(), any());
  }

  @Test
  public void testCloseCancelsJob() throws SQLException, InterruptedException {
    BigQueryStatement bigQueryStatementSpy = Mockito.spy(bigQueryStatement);
    TableResult tableResult = mock(TableResult.class);
    Schema mockSchema = Schema.of(FieldList.of());
    doReturn(mockSchema).when(tableResult).getSchema();
    QueryJobConfiguration queryJobConfiguration =
        QueryJobConfiguration.newBuilder(query).setPriority(Priority.BATCH).build();
    Job job = getJobMock(tableResult, queryJobConfiguration, StatementType.SELECT);

    doReturn(job).when(bigquery).queryWithTimeout(any(), any(), any());
    doReturn(false).when(bigQueryStatementSpy).useReadAPI(eq(tableResult));
    doReturn(mock(JobId.class)).when(tableResult).getJobId();
    Mockito.when(job.getQueryResults(any(QueryResultsOption.class)))
        .thenAnswer(
            invocation -> {
              Thread.sleep(2000);
              return null;
            });
    Thread t =
        new Thread(
            () -> {
              try {
                bigQueryStatementSpy.runQuery(query, queryJobConfiguration);
              } catch (Exception e) {
              }
            });

    t.start();
    // Sleep to allow background thread to call "create".
    Thread.sleep(500);
    bigQueryStatementSpy.close();
    t.join();
    verify(bigquery, Mockito.times(1)).cancel(any(JobId.class));
  }

  @Test
  public void testCancelWithJoblessQuery() throws Exception {
    TableResult tableResultMock = setupMockQueryResults(null, StatementType.SELECT, null);
    BigQueryStatement joblessStatement = new BigQueryStatement(bigQueryConnection);
    BigQueryStatement joblessStatementSpy = Mockito.spy(joblessStatement);

    BigQueryJsonResultSet resultSetMock = mock(BigQueryJsonResultSet.class);
    doReturn(resultSetMock)
        .when(joblessStatementSpy)
        .processJsonResultSet(eq(tableResultMock), any());

    joblessStatementSpy.executeQuery("SELECT 1");

    // Pre-check: statement has a result set
    assertTrue(joblessStatementSpy.currentResultSet != null);

    joblessStatementSpy.cancel();

    // Post-check: The result set's close() method was called
    verify(resultSetMock).close();

    // And no backend cancellation was attempted
    verify(bigquery, Mockito.never()).cancel(any(JobId.class));
  }

  @Test
  public void testFetchNextPages_addsLinkToParent() throws Exception {
    Tracer testTracer = otelTesting.getOpenTelemetry().getTracer("test");
    Span parentSpan = testTracer.spanBuilder("parent-span").startSpan();

    try (Scope scope = parentSpan.makeCurrent()) {

      BlockingQueue<Tuple<TableResult, Boolean>> rpcResponseQueue = new LinkedBlockingDeque<>();
      BlockingQueue<BigQueryFieldValueListWrapper> bigQueryFieldValueListWrapperBlockingQueue =
          new LinkedBlockingDeque<>();
      TableResult mockResult = mock(TableResult.class);
      JobId mockJobId = JobId.of("job");

      Job mockJob = mock(Job.class);
      QueryJobConfiguration realConfig =
          QueryJobConfiguration.newBuilder("SELECT 1")
              .setDestinationTable(TableId.of("project", "dataset", "table"))
              .build();
      doReturn(mockJob).when(bigquery).getJob(any(JobId.class));
      doReturn(realConfig).when(mockJob).getConfiguration();

      TableResult mockNextResult = mock(TableResult.class);
      doReturn(mockNextResult)
          .when(bigquery)
          .listTableData(
              any(TableId.class), any(TableDataListOption.class), any(TableDataListOption.class));
      doReturn(null).when(mockNextResult).getNextPageToken();

      Future<?> workerThread =
          bigQueryStatement.runNextPageTaskAsync(
              mockResult,
              "token",
              mockJobId,
              rpcResponseQueue,
              bigQueryFieldValueListWrapperBlockingQueue);

      Assertions.assertNotNull(workerThread, "Worker thread should not be null");
      workerThread.get();

      OpenTelemetryTestUtility.assertSpanLinkedToParent(
          otelTesting.getSpans(), "BigQueryStatement.pagination", parentSpan);
    } finally {
      parentSpan.end();
    }
  }

  @ParameterizedTest
  @MethodSource("statementOperationProvider")
  public void testExecuteOperation_generatesSpan(
      StatementOperation operation,
      String expectedSpanName,
      StatementType type,
      Map<AttributeKey<?>, Object> expectedAttributes)
      throws Exception {
    setupMockQueryResults(JobId.of("job"), type, 1L);
    operation.run();

    SpanData span =
        OpenTelemetryTestUtility.findSpanByName(otelTesting.getSpans(), expectedSpanName);
    OpenTelemetryTestUtility.assertSpanStatus(span, io.opentelemetry.api.trace.StatusCode.UNSET);

    if (expectedAttributes != null) {
      for (Map.Entry<AttributeKey<?>, Object> entry : expectedAttributes.entrySet()) {
        OpenTelemetryTestUtility.assertSpanHasAttribute(
            span, (AttributeKey<Object>) entry.getKey(), entry.getValue());
      }
    }

    OpenTelemetryTestUtility.assertSpanHasAttribute(
        span,
        AttributeKey.stringKey(BigQueryJdbcOpenTelemetry.DB_SYSTEM_KEY),
        BigQueryJdbcOpenTelemetry.DB_SYSTEM_VALUE);
    OpenTelemetryTestUtility.assertSpanHasAttribute(
        span,
        AttributeKey.stringKey(BigQueryJdbcOpenTelemetry.DB_CONNECTION_ID_KEY),
        "test-connection-id");
  }

  Stream<Arguments> statementOperationProvider() {
    return Stream.of(
        Arguments.of(
            (StatementOperation) () -> bigQueryStatement.executeQuery("SELECT 1"),
            "BigQueryStatement.executeQuery",
            StatementType.SELECT,
            Collections.singletonMap(AttributeKey.stringKey("db.statement"), "SELECT 1")),
        Arguments.of(
            (StatementOperation) () -> bigQueryStatement.execute("SELECT 1"),
            "BigQueryStatement.execute",
            StatementType.SELECT,
            Collections.singletonMap(AttributeKey.stringKey("db.statement"), "SELECT 1")),
        Arguments.of(
            (StatementOperation)
                () -> bigQueryStatement.executeLargeUpdate("UPDATE table SET col = 1"),
            "BigQueryStatement.executeLargeUpdate",
            StatementType.UPDATE,
            Collections.singletonMap(
                AttributeKey.stringKey("db.statement"), "UPDATE table SET col = 1")),
        Arguments.of(
            (StatementOperation)
                () -> {
                  bigQueryStatement.addBatch("UPDATE table SET col = 1");
                  bigQueryStatement.executeBatch();
                },
            "BigQueryStatement.executeBatch",
            StatementType.UPDATE,
            new HashMap<AttributeKey<?>, Object>() {
              {
                put(AttributeKey.longKey("db.statement.count"), 1L);
                put(
                    AttributeKey.stringArrayKey("db.batch.statements"),
                    Collections.singletonList("UPDATE table SET col = 1; "));
              }
            }));
  }

  @FunctionalInterface
  interface StatementOperation {
    void run() throws Exception;
  }

  @Test
  public void testCancelDoesNotRollbackTransaction() throws SQLException {
    doReturn(true).when(bigQueryConnection).isTransactionStarted();
    BigQueryStatement statementSpy = Mockito.spy(bigQueryStatement);
    statementSpy.jobIds.add(jobId);

    statementSpy.cancel();

    // Cancel should call bigquery.cancel(), keep the open statement tracked, and not rollback
    verify(bigquery).cancel(eq(jobId));
    verify(bigQueryConnection, Mockito.never()).rollback();
    verify(bigQueryConnection, Mockito.never()).removeStatement(statementSpy);

    statementSpy.close();
    verify(bigQueryConnection, Mockito.never()).rollback();
    verify(bigQueryConnection).removeStatement(statementSpy);
  }

  @ParameterizedTest
  @ValueSource(booleans = {true, false})
  public void testGetStatementType(boolean isReadOnlyTokenUsed) throws Exception {
    doReturn(isReadOnlyTokenUsed).when(bigQueryConnection).isReadOnlyTokenUsed();

    Job dryRunJobMock = getJobMock(null, null, StatementType.SELECT);
    doReturn(dryRunJobMock).when(bigquery).create(any(JobInfo.class));

    BigQueryStatement statementSpy = Mockito.spy(bigQueryStatement);
    QueryJobConfiguration queryJobConfiguration = QueryJobConfiguration.newBuilder(query).build();

    StatementType type = statementSpy.getStatementType(queryJobConfiguration);

    assertThat(type).isEqualTo(StatementType.SELECT);
    verify(bigquery, isReadOnlyTokenUsed ? Mockito.never() : Mockito.times(1))
        .create(any(JobInfo.class));
  }

  @Test
  public void testProcessQueryResponseFallbackToJsonOnReadApiFailure() throws SQLException {
    BigQueryStatement statementSpy = Mockito.spy(bigQueryStatement);
    TableResult tableResultMock = mockTableResultWithJob("job-id");

    // Force useReadAPI to return true to enter the HTAPI block
    doReturn(true).when(statementSpy).useReadAPI(tableResultMock);

    // Mock a permission denied ApiException
    ApiException apiExceptionMock = mockApiException(StatusCode.Code.PERMISSION_DENIED);

    BigQueryJdbcException exceptionToThrow =
        new BigQueryJdbcException("Simulated permission denied", apiExceptionMock);

    // Force processArrowResultSet to throw the permission exception
    Mockito.doThrow(exceptionToThrow)
        .when(statementSpy)
        .processArrowResultSet(eq(tableResultMock), any());

    BigQueryJsonResultSet jsonResultSetMock = mock(BigQueryJsonResultSet.class);
    // Mock processJsonResultSet to return our mock JSON result set
    doReturn(jsonResultSetMock).when(statementSpy).processJsonResultSet(eq(tableResultMock), any());

    statementSpy.processQueryResponse("SELECT 1", tableResultMock);

    // Verify that processJsonResultSet was indeed called as a fallback
    verify(statementSpy).processJsonResultSet(eq(tableResultMock), any());
    // Verify that currentResultSet is set to the mocked JSON result set
    assertThat(statementSpy.currentResultSet).isEqualTo(jsonResultSetMock);
  }

  @Test
  public void testProcessQueryResponseNoFallbackOnNonPermissionFailure() throws SQLException {
    BigQueryStatement statementSpy = Mockito.spy(bigQueryStatement);
    TableResult tableResultMock = mockTableResultWithJob("job-id");

    // Force useReadAPI to return true to enter the HTAPI block
    doReturn(true).when(statementSpy).useReadAPI(tableResultMock);

    // Mock a non-permission ApiException (e.g., INTERNAL)
    ApiException apiExceptionMock = mockApiException(StatusCode.Code.INTERNAL);

    BigQueryJdbcException exceptionToThrow =
        new BigQueryJdbcException("Simulated internal error", apiExceptionMock);

    // Force processArrowResultSet to throw the non-permission exception
    Mockito.doThrow(exceptionToThrow)
        .when(statementSpy)
        .processArrowResultSet(eq(tableResultMock), any());

    BigQueryJsonResultSet jsonResultSetMock = mock(BigQueryJsonResultSet.class);
    doReturn(jsonResultSetMock).when(statementSpy).processJsonResultSet(eq(tableResultMock), any());

    // Assert that the exception is propagated
    try {
      statementSpy.processQueryResponse("SELECT 1", tableResultMock);
      fail("Expected SQLException to be thrown");
    } catch (SQLException e) {
      assertEquals(exceptionToThrow, e);
    }

    // Verify that processJsonResultSet was NOT called
    verify(statementSpy, Mockito.never()).processJsonResultSet(eq(tableResultMock), any());
  }

  private TableResult mockTableResultWithJob(String jobId) {
    TableResult tableResult = mock(TableResult.class);
    doReturn(JobId.of(jobId)).when(tableResult).getJobId();
    return tableResult;
  }

  private ApiException mockApiException(StatusCode.Code code) {
    ApiException apiExceptionMock = mock(ApiException.class, withSettings().withoutAnnotations());
    StatusCode statusCodeMock = mock(StatusCode.class, withSettings().withoutAnnotations());
    doReturn(statusCodeMock).when(apiExceptionMock).getStatusCode();
    doReturn(code).when(statusCodeMock).getCode();
    return apiExceptionMock;
  }

  @Test
  public void testUseReadAPI_SafeguardSmallDataset() throws SQLException {
    // Setup: totalRows < MinTableSize, so it should not activate the Read API
    doReturn(true).when(bigQueryConnection).isEnableHighThroughputAPI();
    doReturn(100).when(bigQueryConnection).getHighThroughputMinTableSize();
    doReturn(2).when(bigQueryConnection).getHighThroughputActivationRatio();
    doReturn(1000L).when(bigQueryConnection).getMaxResults();

    BigQueryStatement statement = new BigQueryStatement(bigQueryConnection);
    TableResult tableResult = mock(TableResult.class);
    doReturn(50L).when(tableResult).getTotalRows();

    // Standard java collection in values
    List<FieldValueList> valuesList = new ArrayList<>();
    for (int i = 0; i < 50; i++) {
      valuesList.add(mock(FieldValueList.class));
    }
    doReturn(valuesList).when(tableResult).getValues();

    boolean useReadApi = statement.useReadAPI(tableResult);
    assertThat(useReadApi).isFalse();
  }

  @Test
  public void testUseReadAPI_SafeguardNoNextPage() throws SQLException {
    // Setup: totalRows = 500 > MinTableSize (100), but hasNextPage() is false.
    // Safeguard should prevent double-fetching and not activate the Read API.
    doReturn(true).when(bigQueryConnection).isEnableHighThroughputAPI();
    doReturn(100).when(bigQueryConnection).getHighThroughputMinTableSize();
    doReturn(2).when(bigQueryConnection).getHighThroughputActivationRatio();
    doReturn(1000L).when(bigQueryConnection).getMaxResults();

    BigQueryStatement statement = new BigQueryStatement(bigQueryConnection);
    TableResult tableResult = mock(TableResult.class);
    doReturn(500L).when(tableResult).getTotalRows();
    doReturn(false).when(tableResult).hasNextPage();

    boolean useReadApi = statement.useReadAPI(tableResult);
    assertThat(useReadApi).isFalse();
  }

  @Test
  public void testUseReadAPI_MeetsRatio() throws SQLException {
    // Setup: totalRows = 500, maxResultPerPage = 100, MinTableSize = 100, ActivationRatio = 2
    // ratio = 5 > 2, should activate Read API
    doReturn(true).when(bigQueryConnection).isEnableHighThroughputAPI();
    doReturn(100).when(bigQueryConnection).getHighThroughputMinTableSize();
    doReturn(2).when(bigQueryConnection).getHighThroughputActivationRatio();
    doReturn(100L).when(bigQueryConnection).getMaxResults();

    BigQueryStatement statement = new BigQueryStatement(bigQueryConnection);
    TableResult tableResult = mock(TableResult.class);
    doReturn(500L).when(tableResult).getTotalRows();
    doReturn(true).when(tableResult).hasNextPage();

    boolean useReadApi = statement.useReadAPI(tableResult);
    assertThat(useReadApi).isTrue();
  }

  @Test
  public void testUseReadAPI_FailsMinTableSize() throws SQLException {
    // Setup: totalRows = 80 < MinTableSize (100)
    doReturn(true).when(bigQueryConnection).isEnableHighThroughputAPI();
    doReturn(100).when(bigQueryConnection).getHighThroughputMinTableSize();
    doReturn(2).when(bigQueryConnection).getHighThroughputActivationRatio();
    doReturn(1000L).when(bigQueryConnection).getMaxResults();

    BigQueryStatement statement = new BigQueryStatement(bigQueryConnection);
    TableResult tableResult = mock(TableResult.class);
    doReturn(80L).when(tableResult).getTotalRows();

    boolean useReadApi = statement.useReadAPI(tableResult);
    assertThat(useReadApi).isFalse();
  }

  @Test
  public void testUseReadAPI_ZeroPageSizeDivisionByZeroSafeguard() throws SQLException {
    // Setup: totalRows = 500, MinTableSize = 100, ActivationRatio = 2, maxResultPerPage = 0
    // Verify that the division by zero check safely guards and falls back to pageSize = 1
    doReturn(true).when(bigQueryConnection).isEnableHighThroughputAPI();
    doReturn(100).when(bigQueryConnection).getHighThroughputMinTableSize();
    doReturn(2).when(bigQueryConnection).getHighThroughputActivationRatio();
    doReturn(0L).when(bigQueryConnection).getMaxResults(); // maxResultPerPage = 0

    BigQueryStatement statement = new BigQueryStatement(bigQueryConnection);
    TableResult tableResult = mock(TableResult.class);
    doReturn(500L).when(tableResult).getTotalRows();
    doReturn(true).when(tableResult).hasNextPage();

    // This should not throw ArithmeticException (/ by zero) and should evaluate safely
    boolean useReadApi = statement.useReadAPI(tableResult);
    assertThat(useReadApi).isTrue(); // ratio = 500 / 1 = 500 > 2 -> true
  }

  @Test
  public void testExecute_registersException() throws Exception {
    // Mock bigquery to throw a backend exception
    BigQueryException expectedException = new BigQueryException(500, "Backend Error");
    Mockito.doThrow(expectedException)
        .when(bigquery)
        .queryWithTimeout(Mockito.any(QueryJobConfiguration.class), Mockito.any(), Mockito.any());

    BigQueryStatement spiedStatement = Mockito.spy(bigQueryStatement);

    // Execute and expect the exception to be propagated to JDBC
    Assertions.assertThrows(SQLException.class, () -> spiedStatement.executeQuery("SELECT 1"));

    // Retrieve the exported span from OTel extension
    List<SpanData> spans = otelTesting.getSpans();
    SpanData span =
        OpenTelemetryTestUtility.findSpanByName(spans, "BigQueryStatement.executeQuery");

    // Assert that the span recorded the error correctly
    OpenTelemetryTestUtility.assertSpanStatus(span, io.opentelemetry.api.trace.StatusCode.ERROR);
    OpenTelemetryTestUtility.assertSpanHasException(span, BigQueryJdbcException.class);
  }

  @Test
  public void testExecute_propagatesContextAndBaggage() throws Exception {
    // Mock bigquery using thenAnswer to hook into the call and assert Context/Baggage
    Mockito.doAnswer(
            invocation -> {
              // This code runs on the execution thread during the SDK call
              String connectionIdBaggage =
                  Baggage.current()
                      .getEntryValue(BigQueryJdbcOpenTelemetry.CONNECTION_ID_BAGGAGE_KEY);
              assertEquals("test-connection-id", connectionIdBaggage);

              Span currentSpan = Span.current();
              assertTrue(currentSpan.getSpanContext().isValid());

              // Return a mock TableResult to allow the execution to proceed
              TableResult tableResultMock = mock(TableResult.class);
              doReturn(jobId).when(tableResultMock).getJobId();
              doReturn(Schema.of()).when(tableResultMock).getSchema();
              doReturn(StatementType.SELECT).when(tableResultMock).getStatementType();
              return tableResultMock;
            })
        .when(bigquery)
        .queryWithTimeout(Mockito.any(QueryJobConfiguration.class), Mockito.any(), Mockito.any());

    BigQueryStatement spiedStatement = Mockito.spy(bigQueryStatement);

    // Setup connection mocks to allow the statement to execute successfully
    doReturn(true).when(bigQueryConnection).getUseStatelessQueryMode();

    BigQueryJsonResultSet resultSetMock = mock(BigQueryJsonResultSet.class);
    doReturn(resultSetMock)
        .when(spiedStatement)
        .processJsonResultSet(Mockito.any(TableResult.class), Mockito.any());

    // Execute query
    spiedStatement.executeQuery("SELECT 1");

    // Verify the SDK call actually occurred
    verify(bigquery)
        .queryWithTimeout(Mockito.any(QueryJobConfiguration.class), Mockito.any(), Mockito.any());
    verify(bigquery, Mockito.never()).create(Mockito.any(JobInfo.class));
  }

  @Test
  public void testWrapperMethods() throws SQLException {
    assertTrue(bigQueryStatement.isWrapperFor(java.sql.Statement.class));
    assertTrue(bigQueryStatement.isWrapperFor(BigQueryStatement.class));
    assertFalse(bigQueryStatement.isWrapperFor(java.sql.Connection.class));
    assertFalse(bigQueryStatement.isWrapperFor(null));

    Object unwrappedStmt = bigQueryStatement.unwrap(java.sql.Statement.class);
    org.junit.jupiter.api.Assertions.assertSame(unwrappedStmt, bigQueryStatement);

    Object unwrappedImpl = bigQueryStatement.unwrap(BigQueryStatement.class);
    org.junit.jupiter.api.Assertions.assertSame(unwrappedImpl, bigQueryStatement);

    BigQueryJdbcException e =
        org.junit.jupiter.api.Assertions.assertThrows(
            BigQueryJdbcException.class, () -> bigQueryStatement.unwrap(java.sql.Connection.class));
    assertTrue(e.getMessage().contains("Cannot unwrap to java.sql.Connection"));
  }

  @Test
  public void testPreparedStatementExecuteQueryWithLargeResults() throws Exception {
    // Setup connection mocks to return large results settings
    doReturn(true).when(bigQueryConnection).isAllowLargeResults();
    doReturn("test_dataset").when(bigQueryConnection).getDestinationDataset();
    doReturn("test_table").when(bigQueryConnection).getDestinationTable();

    com.google.cloud.bigquery.Dataset dataset = mock(com.google.cloud.bigquery.Dataset.class);
    doReturn(dataset).when(bigquery).getDataset(any(com.google.cloud.bigquery.DatasetId.class));

    // Create PreparedStatement
    BigQueryPreparedStatement preparedStatement =
        new BigQueryPreparedStatement(bigQueryConnection, query, false);
    BigQueryPreparedStatement preparedStatementSpy = Mockito.spy(preparedStatement);

    TableResult result = Mockito.mock(TableResult.class);
    BigQueryJsonResultSet jsonResultSet = mock(BigQueryJsonResultSet.class);
    QueryJobConfiguration jobConfiguration = QueryJobConfiguration.newBuilder(query).build();
    Job job = getJobMock(result, jobConfiguration, StatementType.SELECT);

    doReturn(job).when(bigquery).queryWithTimeout(any(), any(), any());
    doReturn(jsonResultSet).when(preparedStatementSpy).processJsonResultSet(eq(result), any());

    Job dryRunJob = getJobMock(null, jobConfiguration, StatementType.SELECT);
    doReturn(dryRunJob).when(bigquery).create(any(JobInfo.class));

    // Act
    preparedStatementSpy.executeQuery();

    // Assert
    ArgumentCaptor<QueryJobConfiguration> captor =
        ArgumentCaptor.forClass(QueryJobConfiguration.class);
    verify(bigquery).queryWithTimeout(captor.capture(), any(), any());
    QueryJobConfiguration capturedConfig = captor.getValue();

    assertThat(capturedConfig.getDestinationTable())
        .isEqualTo(TableId.of("test_dataset", "test_table"));
    assertThat(capturedConfig.allowLargeResults()).isTrue();
  }

  @Test
  public void testPreparedStatementExecuteWithLargeResults() throws Exception {
    // Setup connection mocks to return large results settings
    doReturn(true).when(bigQueryConnection).isAllowLargeResults();
    doReturn("test_dataset").when(bigQueryConnection).getDestinationDataset();
    doReturn("test_table").when(bigQueryConnection).getDestinationTable();

    com.google.cloud.bigquery.Dataset dataset = mock(com.google.cloud.bigquery.Dataset.class);
    doReturn(dataset).when(bigquery).getDataset(any(com.google.cloud.bigquery.DatasetId.class));

    // Create PreparedStatement
    BigQueryPreparedStatement preparedStatement =
        new BigQueryPreparedStatement(bigQueryConnection, query, false);
    BigQueryPreparedStatement preparedStatementSpy = Mockito.spy(preparedStatement);

    TableResult result = Mockito.mock(TableResult.class);
    BigQueryJsonResultSet jsonResultSet = mock(BigQueryJsonResultSet.class);
    QueryJobConfiguration jobConfiguration = QueryJobConfiguration.newBuilder(query).build();
    Job job = getJobMock(result, jobConfiguration, StatementType.SELECT);

    doReturn(job).when(bigquery).queryWithTimeout(any(), any(), any());
    doReturn(jsonResultSet).when(preparedStatementSpy).processJsonResultSet(eq(result), any());

    Job dryRunJob = getJobMock(null, jobConfiguration, StatementType.SELECT);
    doReturn(dryRunJob).when(bigquery).create(any(JobInfo.class));

    // Act
    preparedStatementSpy.execute();

    // Assert
    ArgumentCaptor<QueryJobConfiguration> captor =
        ArgumentCaptor.forClass(QueryJobConfiguration.class);
    verify(bigquery).queryWithTimeout(captor.capture(), any(), any());
    QueryJobConfiguration capturedConfig = captor.getValue();

    assertThat(capturedConfig.getDestinationTable())
        .isEqualTo(TableId.of("test_dataset", "test_table"));
    assertThat(capturedConfig.allowLargeResults()).isTrue();
  }

  @Test
  public void testSetFetchSizeNegativeThrows() {
    org.junit.jupiter.api.Assertions.assertThrows(
        SQLException.class, () -> bigQueryStatement.setFetchSize(-1));
  }

  @Test
  public void testSetAndGetFetchSize() throws SQLException {
    bigQueryStatement.setFetchSize(100);
    assertEquals(100, bigQueryStatement.getFetchSize());
  }

  @Test
  public void testTemporaryDatasetCreationRespectsConnectionLocation()
      throws SQLException, InterruptedException {
    // 1. Setup mock connection with location, owner email, and destination dataset
    doReturn("europe-west3").when(bigQueryConnection).getLocation();
    doReturn("temp_dataset").when(bigQueryConnection).getDestinationDataset();
    doReturn("owner@project.iam.gserviceaccount.com").when(bigQueryConnection).resolveOwnerEmail();

    // Re-instantiate bigQueryStatement so it regenerates querySettings with these mocked connection
    // values
    BigQueryStatement statement = new BigQueryStatement(bigQueryConnection);
    BigQueryStatement statementSpy = Mockito.spy(statement);

    // 2. Mock bigQuery.getDataset to return null (triggering creation)
    doReturn(null).when(bigquery).getDataset(eq(DatasetId.of("temp_dataset")));

    // 3. Mock bigquery.queryWithTimeout(...) to return tableResult (so execution doesn't fail on
    // query execution)
    TableResult result = mock(TableResult.class);
    doReturn(StatementType.SELECT).when(result).getStatementType();
    doReturn(result)
        .when(bigquery)
        .queryWithTimeout(any(QueryJobConfiguration.class), any(JobId.class), any());
    doReturn(mock(BigQueryJsonResultSet.class))
        .when(statementSpy)
        .processJsonResultSet(eq(result), any());

    // 4. Capture DatasetInfo passed to bigQuery.create()
    ArgumentCaptor<DatasetInfo> datasetInfoCaptor = ArgumentCaptor.forClass(DatasetInfo.class);

    // 5. Execute query
    statementSpy.executeQuery("SELECT 1");

    // 6. Verify dataset was created with correct location, 1h minimum TTL, and creator-only ACL
    verify(bigquery).create(datasetInfoCaptor.capture());
    DatasetInfo createdDatasetInfo = datasetInfoCaptor.getValue();
    assertEquals("temp_dataset", createdDatasetInfo.getDatasetId().getDataset());
    assertEquals("europe-west3", createdDatasetInfo.getLocation());
    assertEquals(DEFAULT_DATASET_EXPIRATION_MS, createdDatasetInfo.getDefaultTableLifetime());
    assertEquals(
        Collections.singletonList(
            Acl.of(new Acl.User("owner@project.iam.gserviceaccount.com"), Acl.Role.OWNER)),
        createdDatasetInfo.getAcl());
  }

  @Test
  public void testSessionIdSavedFromTableResult() throws Exception {
    TableResult tableResult = mock(TableResult.class);
    SessionInfo sessionInfo = mock(SessionInfo.class);

    doReturn("session_xyz_123").when(sessionInfo).getSessionId();
    doReturn(sessionInfo).when(tableResult).getSessionInfo();

    doReturn(tableResult)
        .when(bigquery)
        .queryWithTimeout(any(QueryJobConfiguration.class), any(), any());

    QueryJobConfiguration jobConfig =
        QueryJobConfiguration.newBuilder("CREATE TEMP TABLE t1 (id INT64)").build();
    bigQueryStatement.executeJob(jobConfig);

    verify(bigQueryConnection).initSessionInfo("session_xyz_123");
  }

  @Test
  public void testStatelessQueryExecutionDoesNotInvokeDryRun() throws Exception {
    TableResult tableResultMock = setupMockQueryResults(null, StatementType.SELECT, null);
    BigQueryStatement statementSpy = Mockito.spy(bigQueryStatement);
    doReturn(mock(BigQueryJsonResultSet.class))
        .when(statementSpy)
        .processJsonResultSet(eq(tableResultMock), any());

    boolean hasResultSet = statementSpy.execute("SELECT 1");

    assertTrue(hasResultSet);
    assertNotNull(statementSpy.getResultSet());
    verify(bigquery, Mockito.never()).create(any(JobInfo.class));
  }

  @Test
  public void testStatelessDmlExecutionUsesTableResultWithoutDryRunOrGetJob() throws Exception {
    setupMockQueryResults(null, StatementType.UPDATE, 15L);

    int updatedCount = bigQueryStatement.executeUpdate("UPDATE dataset.table SET col = 1");

    assertEquals(15, updatedCount);
    assertEquals(15L, bigQueryStatement.getLargeUpdateCount());
    assertNull(bigQueryStatement.getResultSet());
    verify(bigquery, Mockito.never()).create(any(JobInfo.class));
    verify(bigquery, Mockito.never()).getJob(any(JobId.class));
  }

  @Test
  public void testNullStatementTypeInTableResultFallsBackToGetJobWithoutDryRun() throws Exception {
    TableResult tableResultMock = mock(TableResult.class);
    doReturn(this.jobId).when(tableResultMock).getJobId();
    doReturn(null).when(tableResultMock).getStatementType();
    doReturn(0L).when(tableResultMock).getTotalRows();
    doReturn(Schema.of()).when(tableResultMock).getSchema();

    doReturn(tableResultMock)
        .when(bigquery)
        .queryWithTimeout(any(QueryJobConfiguration.class), any(), any());

    Job jobMock = getJobMock(null, null, StatementType.CREATE_TABLE);
    doReturn(jobMock).when(bigquery).getJob(eq(this.jobId));

    boolean result = bigQueryStatement.execute("CREATE TABLE dataset.my_table (x INT64)");

    assertFalse(result);
    assertNull(bigQueryStatement.getResultSet());
    verify(bigquery, Mockito.times(1)).getJob(eq(this.jobId));
    verify(bigquery, Mockito.never()).create(any(JobInfo.class));
  }

  @Test
  public void testEnableTimestampPicosPropagation() throws SQLException {
    doReturn(true).when(bigQueryConnection).isEnableTimestampPicos();
    BigQueryStatement statement = new BigQueryStatement(bigQueryConnection);
    assertTrue(statement.isEnableTimestampPicos());
  }

  @Test
  public void testJoblessQueryPopulatesQueryStatistics() throws Exception {
    doReturn(true).when(bigQueryConnection).getUseStatelessQueryMode();
    BigQueryStatement joblessStatement = new BigQueryStatement(bigQueryConnection);

    Schema expectedSchema = Schema.of(fieldList);
    SessionInfo expectedSessionInfo = mock(SessionInfo.class);
    doReturn("session_abc").when(expectedSessionInfo).getSessionId();
    TableResult tableResultMock = mock(TableResult.class);
    doReturn("stateless-query-id").when(tableResultMock).getQueryId();
    doReturn(null).when(tableResultMock).getJobId();
    doReturn(expectedSchema).when(tableResultMock).getSchema();
    doReturn(1L).when(tableResultMock).getTotalRows();
    doReturn(ImmutableList.<FieldValueList>of()).when(tableResultMock).getValues();
    doReturn(StatementType.SELECT).when(tableResultMock).getStatementType();
    QueryStatistics expectedStats = mock(QueryStatistics.class);
    doReturn(10485760L).when(expectedStats).getTotalBytesProcessed();
    doReturn(10485760L).when(expectedStats).getTotalBytesBilled();
    doReturn(320L).when(expectedStats).getTotalSlotMs();
    doReturn(false).when(expectedStats).getCacheHit();
    doReturn(StatementType.SELECT).when(expectedStats).getStatementType();
    doReturn(expectedSessionInfo).when(expectedStats).getSessionInfo();
    doReturn(expectedSchema).when(expectedStats).getSchema();
    doReturn(expectedStats).when(tableResultMock).extractQueryStatistics();

    doReturn(tableResultMock)
        .when(bigquery)
        .queryWithTimeout(any(QueryJobConfiguration.class), any(), any());

    ResultSet rs = joblessStatement.executeQuery("SELECT * FROM test");
    assertNotNull(rs);
    BigQueryResultSet bqRs = rs.unwrap(BigQueryResultSet.class);
    assertNull(bqRs.getJobId());
    assertEquals("stateless-query-id", bqRs.getQueryId());

    QueryStatistics stats = bqRs.getQueryStatistics();
    assertNotNull(stats);
    assertEquals(10485760L, stats.getTotalBytesProcessed().longValue());
    assertEquals(10485760L, stats.getTotalBytesBilled().longValue());
    assertEquals(320L, stats.getTotalSlotMs().longValue());
    assertFalse(stats.getCacheHit());
    assertEquals(StatementType.SELECT, stats.getStatementType());
    assertEquals(expectedSessionInfo, stats.getSessionInfo());
    assertEquals(expectedSchema, stats.getSchema());

    verify(bigquery, Mockito.never()).getJob(any(JobId.class));
  }

  @Test
  public void testProcessArrowResultSetUsesBoundedQueueCapacity() throws SQLException {
    BigQueryStatement defaultStmtSpy = Mockito.spy(bigQueryStatement);
    BigQueryReadClient bigQueryReadClient = mock(BigQueryReadClient.class);
    Schema schema = Schema.of(fieldList);
    ReadSession readSession = ReadSession.getDefaultInstance();
    doReturn(bigQueryReadClient).when(defaultStmtSpy).getBigQueryReadClient();
    doReturn(readSession).when(defaultStmtSpy).getReadSession(any(CreateReadSessionRequest.class));
    Future<?> mockWorker = mock(Future.class);
    @SuppressWarnings("unchecked")
    ArgumentCaptor<BlockingQueue<BigQueryArrowBatchWrapper>> defaultQueueCaptor =
        ArgumentCaptor.forClass(BlockingQueue.class);
    doReturn(mockWorker)
        .when(defaultStmtSpy)
        .populateArrowBufferedQueue(
            any(ReadSession.class), defaultQueueCaptor.capture(), any(BigQueryReadClient.class));
    doReturn(arrowSchema).when(defaultStmtSpy).getArrowSchema(any(ReadSession.class));

    TableResult result = mock(TableResult.class);
    doReturn(schema).when(result).getSchema();
    doReturn(10L).when(result).getTotalRows();
    doReturn(TABLE_ID).when(defaultStmtSpy).getDestinationTable(any());

    defaultStmtSpy.processArrowResultSet(result, null);
    assertEquals(
        BigQueryStatement.DEFAULT_ARROW_BUFFER_SIZE,
        defaultQueueCaptor.getValue().remainingCapacity());
  }

  @Test
  public void testPopulateArrowBufferedQueueStopsAndCancelsStreamWhenResultSetClosedWhileQueueFull()
      throws Exception {
    BlockingQueue<BigQueryArrowBatchWrapper> boundedQueue = new LinkedBlockingDeque<>(1);
    ReadSession readSession =
        ReadSession.newBuilder()
            .addStreams(
                ReadStream.newBuilder().setName("projects/p/locations/l/sessions/s/streams/0"))
            .build();

    ReadRowsResponse batchResponse =
        ReadRowsResponse.newBuilder()
            .setArrowRecordBatch(ArrowRecordBatch.getDefaultInstance())
            .build();

    CountDownLatch secondBatchReturnedLatch = new CountDownLatch(1);
    AtomicBoolean streamCancelled = new AtomicBoolean(false);

    @SuppressWarnings("unchecked")
    ServerStream<ReadRowsResponse> serverStream = mock(ServerStream.class);
    Mockito.doAnswer(
            invocation -> {
              streamCancelled.set(true);
              return null;
            })
        .when(serverStream)
        .cancel();

    Iterator<ReadRowsResponse> responseIterator =
        new Iterator<ReadRowsResponse>() {
          private int count = 0;

          @Override
          public boolean hasNext() {
            return true;
          }

          @Override
          public ReadRowsResponse next() {
            count++;
            if (count == 2) {
              secondBatchReturnedLatch.countDown();
            }
            return batchResponse;
          }
        };
    doReturn(responseIterator).when(serverStream).iterator();

    @SuppressWarnings("unchecked")
    ServerStreamingCallable<ReadRowsRequest, ReadRowsResponse> callable =
        mock(ServerStreamingCallable.class);
    doReturn(serverStream).when(callable).call(any(ReadRowsRequest.class));

    BigQueryReadClient readClient = mock(BigQueryReadClient.class);
    doReturn(callable).when(readClient).readRowsCallable();

    Future<?> producerFuture =
        bigQueryStatement.populateArrowBufferedQueue(readSession, boundedQueue, readClient);

    // Wait until the first batch is in the queue and the second batch has been yielded by the
    // stream iterator (so the producer thread is blocked or about to block on boundedQueue.put()).
    assertTrue(secondBatchReturnedLatch.await(5, TimeUnit.SECONDS));
    assertEquals(1, boundedQueue.size());

    BigQueryArrowResultSet rs =
        BigQueryArrowResultSet.of(
            Schema.of(fieldList),
            arrowSchema,
            100L,
            bigQueryStatement,
            boundedQueue,
            producerFuture,
            bigquery);

    // Closing the ResultSet while the queue is full must cancel the producer task,
    // unblock the producer thread, cancel the underlying ServerStream, and clear the buffer.
    rs.close();

    assertTrue(producerFuture.isCancelled());
    testExecutorService.shutdown();
    assertTrue(
        testExecutorService.awaitTermination(5, TimeUnit.SECONDS),
        "Producer thread should terminate promptly after ResultSet.close()");
    assertTrue(streamCancelled.get(), "ServerStream.cancel() should be called on early close");
    assertTrue(
        boundedQueue.stream().allMatch(w -> w.getCurrentArrowBatch() == null),
        "No ArrowRecordBatch should remain buffered after ResultSet.close()");
  }

  @Test
  public void testCancelStatementUnblocksConcurrentArrowResultSetNext() throws Exception {
    BlockingQueue<BigQueryArrowBatchWrapper> emptyQueue = new LinkedBlockingDeque<>(4);
    Future<?> producerFuture = mock(Future.class);
    BigQueryArrowResultSet rs =
        BigQueryArrowResultSet.of(
            Schema.of(fieldList),
            arrowSchema,
            100L,
            bigQueryStatement,
            emptyQueue,
            producerFuture,
            bigquery);
    bigQueryStatement.currentResultSet = rs;

    CountDownLatch readerEnteredNext = new CountDownLatch(1);
    Future<Void> readerFuture =
        testExecutorService.submit(
            () -> {
              readerEnteredNext.countDown();
              rs.next();
              return null;
            });

    assertTrue(readerEnteredNext.await(5, TimeUnit.SECONDS));
    // Give the reader thread a brief moment to block inside emptyQueue.take()
    Thread.sleep(50);

    bigQueryStatement.cancel();

    ExecutionException ex =
        assertThrows(ExecutionException.class, () -> readerFuture.get(5, TimeUnit.SECONDS));
    assertTrue(ex.getCause() instanceof SQLException);
  }

  @Test
  public void testCancelStatementUnblocksConcurrentJsonResultSetNext() throws Exception {
    BlockingQueue<BigQueryFieldValueListWrapper> emptyQueue = new LinkedBlockingDeque<>(4);
    BigQueryJsonResultSet rs =
        BigQueryJsonResultSet.of(
            Schema.of(fieldList), 100L, emptyQueue, bigQueryStatement, null, bigquery);
    bigQueryStatement.currentResultSet = rs;

    CountDownLatch readerEnteredNext = new CountDownLatch(1);
    Future<Void> readerFuture =
        testExecutorService.submit(
            () -> {
              readerEnteredNext.countDown();
              rs.next();
              return null;
            });

    assertTrue(readerEnteredNext.await(5, TimeUnit.SECONDS));
    Thread.sleep(50);

    bigQueryStatement.cancel();

    ExecutionException ex =
        assertThrows(ExecutionException.class, () -> readerFuture.get(5, TimeUnit.SECONDS));
    assertTrue(ex.getCause() instanceof SQLException);
  }

  @Test
  public void testPopulateArrowBufferedQueueEnqueuesErrorWhenWorkerShuttingDown() throws Exception {
    BlockingQueue<BigQueryArrowBatchWrapper> boundedQueue = new LinkedBlockingDeque<>(4);
    ReadSession readSession =
        ReadSession.newBuilder()
            .addStreams(
                ReadStream.newBuilder().setName("projects/p/locations/l/sessions/s/streams/0"))
            .build();

    ReadRowsResponse batchResponse =
        ReadRowsResponse.newBuilder()
            .setArrowRecordBatch(ArrowRecordBatch.getDefaultInstance())
            .build();

    @SuppressWarnings("unchecked")
    ServerStream<ReadRowsResponse> serverStream = mock(ServerStream.class);
    Iterator<ReadRowsResponse> responseIterator =
        new Iterator<ReadRowsResponse>() {
          @Override
          public boolean hasNext() {
            // Simulate executor shutdown mid-stream before the next batch is processed
            testExecutorService.shutdownNow();
            return true;
          }

          @Override
          public ReadRowsResponse next() {
            return batchResponse;
          }
        };
    doReturn(responseIterator).when(serverStream).iterator();

    @SuppressWarnings("unchecked")
    ServerStreamingCallable<ReadRowsRequest, ReadRowsResponse> callable =
        mock(ServerStreamingCallable.class);
    doReturn(serverStream).when(callable).call(any(ReadRowsRequest.class));

    BigQueryReadClient readClient = mock(BigQueryReadClient.class);
    doReturn(callable).when(readClient).readRowsCallable();

    Future<?> producerFuture =
        bigQueryStatement.populateArrowBufferedQueue(readSession, boundedQueue, readClient);
    producerFuture.get(5, TimeUnit.SECONDS);

    BigQueryArrowBatchWrapper marker = boundedQueue.poll(5, TimeUnit.SECONDS);
    assertNotNull(marker);
    assertNotNull(
        marker.getException(),
        "Stopping early due to worker shutdown must enqueue an error marker rather than normal"
            + " end-of-stream");
  }

  private static FieldValueList createTestRow(boolean first, long second) {
    return FieldValueList.of(
        Arrays.asList(
            FieldValue.of(FieldValue.Attribute.PRIMITIVE, Boolean.toString(first)),
            FieldValue.of(FieldValue.Attribute.PRIMITIVE, Long.toString(second))),
        fieldList);
  }

  @Test
  public void testRunNextPageTaskAsyncPropagatesOutOfMemoryErrorInsteadOfTruncating()
      throws Exception {
    JobId testJobId = JobId.of("project", "job_oom_next_page");
    TableId destTable = TableId.of("project", "dataset", "dest_table");

    Job mockJob = mock(Job.class);
    QueryJobConfiguration jobConfig =
        QueryJobConfiguration.newBuilder("SELECT first, second FROM test")
            .setDestinationTable(destTable)
            .build();
    doReturn(mockJob).when(bigquery).getJob(testJobId);
    doReturn(jobConfig).when(mockJob).getConfiguration();

    Schema schema = Schema.of(fieldList);
    TableResult firstPage = mock(TableResult.class);
    doReturn(schema).when(firstPage).getSchema();
    doReturn(10L).when(firstPage).getTotalRows();
    doReturn(testJobId).when(firstPage).getJobId();
    doReturn("page_2_token").when(firstPage).getNextPageToken();
    doReturn(Arrays.asList(createTestRow(true, 1L), createTestRow(false, 2L)))
        .when(firstPage)
        .getValues();

    Mockito.doThrow(new OutOfMemoryError("Simulated OOM allocating TableResult for page 2"))
        .when(bigquery)
        .listTableData(
            any(TableId.class), any(TableDataListOption.class), any(TableDataListOption.class));

    try (ResultSet rs = bigQueryStatement.processJsonResultSet(firstPage, mockJob)) {
      SQLException thrown =
          assertThrows(
              SQLException.class,
              () -> {
                while (rs.next()) {
                  // consume until error
                }
              });
      assertTrue(thrown.getCause() instanceof OutOfMemoryError);
    }
  }

  @Test
  public void testParseAndPopulateRpcDataAsyncPropagatesOutOfMemoryErrorInsteadOfTruncating()
      throws Exception {
    Iterable<FieldValueList> oomOnThirdRowIterable =
        () ->
            new Iterator<FieldValueList>() {
              private int index = 0;

              @Override
              public boolean hasNext() {
                return index < 10;
              }

              @Override
              public FieldValueList next() {
                index++;
                if (index <= 2) {
                  return createTestRow(true, index);
                }
                throw new OutOfMemoryError("Simulated OOM unpacking row " + index);
              }
            };

    Schema schema = Schema.of(fieldList);
    TableResult firstPage = mock(TableResult.class);
    doReturn(schema).when(firstPage).getSchema();
    doReturn(10L).when(firstPage).getTotalRows();
    doReturn(null).when(firstPage).getJobId();
    doReturn(oomOnThirdRowIterable).when(firstPage).getValues();

    try (ResultSet rs = bigQueryStatement.processJsonResultSet(firstPage, null)) {
      SQLException thrown =
          assertThrows(
              SQLException.class,
              () -> {
                while (rs.next()) {
                  // consume until error
                }
              });
      assertTrue(thrown.getCause() instanceof OutOfMemoryError);
    }
  }

  @Test
  public void testPopulateArrowBufferedQueuePropagatesOutOfMemoryErrorInsteadOfTruncating()
      throws Exception {
    BlockingQueue<BigQueryArrowBatchWrapper> boundedQueue = new LinkedBlockingDeque<>(4);
    ReadSession readSession =
        ReadSession.newBuilder()
            .setArrowSchema(arrowSchema)
            .addStreams(
                ReadStream.newBuilder().setName("projects/p/locations/l/sessions/s/streams/0"))
            .build();

    @SuppressWarnings("unchecked")
    ServerStream<ReadRowsResponse> serverStream = mock(ServerStream.class);
    Iterator<ReadRowsResponse> responseIterator =
        new Iterator<ReadRowsResponse>() {
          @Override
          public boolean hasNext() {
            return true;
          }

          @Override
          public ReadRowsResponse next() {
            throw new OutOfMemoryError("Simulated OOM reading Arrow batch");
          }
        };
    doReturn(responseIterator).when(serverStream).iterator();

    @SuppressWarnings("unchecked")
    ServerStreamingCallable<ReadRowsRequest, ReadRowsResponse> callable =
        mock(ServerStreamingCallable.class);
    doReturn(serverStream).when(callable).call(any(ReadRowsRequest.class));

    BigQueryReadClient readClient = mock(BigQueryReadClient.class);
    doReturn(callable).when(readClient).readRowsCallable();

    Future<?> producerFuture =
        bigQueryStatement.populateArrowBufferedQueue(readSession, boundedQueue, readClient);

    try (BigQueryArrowResultSet rs =
        BigQueryArrowResultSet.of(
            Schema.of(fieldList),
            arrowSchema,
            10L,
            bigQueryStatement,
            boundedQueue,
            producerFuture,
            bigquery)) {
      SQLException thrown =
          assertThrows(
              SQLException.class,
              () -> {
                while (rs.next()) {
                  // consume until error
                }
              });
      assertNotNull(thrown.getCause());
      assertTrue(thrown.getCause().getCause() instanceof OutOfMemoryError);
    }
  }

  @Test
  public void testScriptAppliesMaxResultsPageSizeAndUsesReadApiAcrossChildJobs() throws Exception {
    BigQueryStatement stmtSpy = createReadApiStatementSpy();

    TableResult parentResult = mockTableResultWithJob("parent-script-job");
    doReturn(StatementType.SCRIPT).when(parentResult).getStatementType();
    doReturn(parentResult)
        .when(bigquery)
        .queryWithTimeout(any(QueryJobConfiguration.class), any(), any());

    Job childJob1 =
        createScriptChildJobMock("child-select-1", StatementType.SELECT, 5000L, 1000L, true, null);
    Job childJob2 =
        createScriptChildJobMock("child-dml-2", StatementType.INSERT, 0L, 0L, false, 4L);
    Job childJob3 =
        createScriptChildJobMock("child-select-3", StatementType.SELECT, 7000L, 1000L, true, null);

    @SuppressWarnings("unchecked")
    Page<Job> childJobsPage = mock(Page.class);
    // BigQuery jobs.list returns child jobs in reverse chronological order; handleQueryResult
    // reverses them into execution order.
    doReturn(Arrays.asList(childJob3, childJob2, childJob1)).when(childJobsPage).iterateAll();
    doReturn(childJobsPage)
        .when(bigquery)
        .listJobs(eq(JobListOption.parentJobId("parent-script-job")));

    String scriptSql =
        "SELECT * FROM UNNEST(GENERATE_ARRAY(1, 5000));"
            + "INSERT INTO t VALUES (1),(2),(3),(4);"
            + "SELECT * FROM UNNEST(GENERATE_ARRAY(1, 7000));";

    assertTrue(stmtSpy.execute(scriptSql));
    verify(childJob1).getQueryResults(QueryResultsOption.pageSize(1000L));
    verify(childJob1, Mockito.never()).getQueryResults();
    ResultSet rs1 = stmtSpy.getResultSet();
    assertThat(rs1).isInstanceOf(BigQueryArrowResultSet.class);
    assertEquals(-1, stmtSpy.getUpdateCount());

    assertFalse(stmtSpy.getMoreResults());
    verify(childJob2).getQueryResults(QueryResultsOption.pageSize(1000L));
    verify(childJob2, Mockito.never()).getQueryResults();
    assertNull(stmtSpy.getResultSet());
    assertEquals(4, stmtSpy.getUpdateCount());

    assertTrue(stmtSpy.getMoreResults());
    verify(childJob3).getQueryResults(QueryResultsOption.pageSize(1000L));
    verify(childJob3, Mockito.never()).getQueryResults();
    ResultSet rs3 = stmtSpy.getResultSet();
    assertThat(rs3).isInstanceOf(BigQueryArrowResultSet.class);
    assertEquals(-1, stmtSpy.getUpdateCount());

    assertFalse(stmtSpy.getMoreResults());
    assertNull(stmtSpy.getResultSet());
    assertEquals(-1, stmtSpy.getUpdateCount());
    verify(stmtSpy, Mockito.times(2)).getReadSession(any(CreateReadSessionRequest.class));
  }

  @Test
  public void testScriptUsesJsonForSmallSelectAndReadApiForLargeSelect() throws Exception {
    BigQueryStatement stmtSpy = createReadApiStatementSpy();

    TableResult parentResult = mockTableResultWithJob("parent-mixed-script-job");
    doReturn(StatementType.SCRIPT).when(parentResult).getStatementType();
    doReturn(parentResult)
        .when(bigquery)
        .queryWithTimeout(any(QueryJobConfiguration.class), any(), any());

    Job smallChildJob =
        createScriptChildJobMock("child-small-select", StatementType.SELECT, 10L, 10L, false, null);
    Job largeChildJob =
        createScriptChildJobMock(
            "child-large-select", StatementType.SELECT, 5000L, 1000L, true, null);

    @SuppressWarnings("unchecked")
    Page<Job> childJobsPage = mock(Page.class);
    doReturn(Arrays.asList(largeChildJob, smallChildJob)).when(childJobsPage).iterateAll();
    doReturn(childJobsPage)
        .when(bigquery)
        .listJobs(eq(JobListOption.parentJobId("parent-mixed-script-job")));

    assertTrue(stmtSpy.execute("SELECT 1; SELECT * FROM UNNEST(GENERATE_ARRAY(1, 5000));"));
    verify(smallChildJob).getQueryResults(QueryResultsOption.pageSize(1000L));
    assertThat(stmtSpy.getResultSet()).isInstanceOf(BigQueryJsonResultSet.class);

    assertTrue(stmtSpy.getMoreResults());
    verify(largeChildJob).getQueryResults(QueryResultsOption.pageSize(1000L));
    assertThat(stmtSpy.getResultSet()).isInstanceOf(BigQueryArrowResultSet.class);

    assertFalse(stmtSpy.getMoreResults());
    verify(stmtSpy, Mockito.times(1)).getReadSession(any(CreateReadSessionRequest.class));
  }

  @Test
  public void testHandleQueryResultFromJobCalculatesSqlTypeAndAppliesMaxResults() throws Exception {
    doReturn(500L).when(bigQueryConnection).getMaxResults();
    BigQueryStatement stmtSpy = createReadApiStatementSpy();

    Job selectJob =
        createScriptChildJobMock("job-select", StatementType.SELECT, 2000L, 500L, true, null);
    assertEquals(
        BigQueryStatement.SqlType.SELECT, stmtSpy.handleQueryResult("SELECT * FROM t", selectJob));
    verify(selectJob).getQueryResults(QueryResultsOption.pageSize(500L));
    assertThat(stmtSpy.getResultSet()).isInstanceOf(BigQueryArrowResultSet.class);

    Job dmlJob = createScriptChildJobMock("job-insert", StatementType.INSERT, 0L, 0L, false, 7L);
    assertEquals(
        BigQueryStatement.SqlType.DML,
        stmtSpy.handleQueryResult("INSERT INTO t VALUES (1)", dmlJob));
    verify(dmlJob).getQueryResults(QueryResultsOption.pageSize(500L));
    assertNull(stmtSpy.getResultSet());
    assertEquals(7, stmtSpy.getUpdateCount());
  }

  private BigQueryStatement createReadApiStatementSpy() throws SQLException {
    doReturn(true).when(bigQueryConnection).isEnableHighThroughputAPI();
    doReturn(100).when(bigQueryConnection).getHighThroughputMinTableSize();
    doReturn(2).when(bigQueryConnection).getHighThroughputActivationRatio();

    BigQueryStatement stmtSpy = Mockito.spy(new BigQueryStatement(bigQueryConnection));
    doReturn(storageReadClient).when(stmtSpy).getBigQueryReadClient();
    doReturn(ReadSession.getDefaultInstance())
        .when(stmtSpy)
        .getReadSession(any(CreateReadSessionRequest.class));
    doReturn(arrowSchema).when(stmtSpy).getArrowSchema(any(ReadSession.class));
    doReturn(mock(Future.class))
        .when(stmtSpy)
        .populateArrowBufferedQueue(
            any(ReadSession.class), any(BlockingQueue.class), any(BigQueryReadClient.class));
    doReturn(TABLE_ID).when(stmtSpy).getDestinationTable(any());
    return stmtSpy;
  }

  private Job createScriptChildJobMock(
      String childId,
      StatementType statementType,
      long totalRows,
      long rowsInPage,
      boolean hasNextPage,
      Long dmlAffectedRows)
      throws InterruptedException {
    TableResult childResult = mockTableResultWithJob(childId);
    doReturn(Schema.of(fieldList)).when(childResult).getSchema();
    doReturn(totalRows).when(childResult).getTotalRows();
    doReturn(rowsInPage).when(childResult).getRowsInPage();
    doReturn(hasNextPage).when(childResult).hasNextPage();
    if (dmlAffectedRows != null) {
      doReturn(dmlAffectedRows).when(childResult).getNumDmlAffectedRows();
    }

    Job childJob =
        getJobMock(childResult, QueryJobConfiguration.newBuilder(query).build(), statementType);
    QueryStatistics stats = childJob.getStatistics();
    doReturn(mock(ScriptStatistics.class)).when(stats).getScriptStatistics();
    return childJob;
  }

  @Test
  public void testClose_doesNotRecordStatementCancelFeature() throws SQLException {
    // close() cancels jobs as housekeeping; that must not count as a user-initiated cancel.
    assertFeatureRecorded(
        () -> bigQueryStatement.close(), DriverFeature.DRIVER_FEATURE_STATEMENT_CANCEL, 0);
  }

  @Test
  public void testCancel_recordsStatementCancelFeatureOnce() throws SQLException {
    assertFeatureRecorded(
        () -> {
          bigQueryStatement.cancel();
          bigQueryStatement.cancel();
        },
        DriverFeature.DRIVER_FEATURE_STATEMENT_CANCEL,
        1);
  }

  @Test
  public void testInternalStatement_recordsNoTelemetryForExecutionOrCancel() throws Exception {
    // Statements the driver creates for itself (isValid, metadata queries) must not be reported
    // as user activity: no StatementExecution, no feature usage.
    TableResult tableResultMock = setupMockQueryResults(null, StatementType.SELECT, null);
    BigQueryStatement internalStatement = new BigQueryStatement(bigQueryConnection, false);
    BigQueryStatement internalSpy = Mockito.spy(internalStatement);
    doReturn(mock(BigQueryJsonResultSet.class))
        .when(internalSpy)
        .processJsonResultSet(eq(tableResultMock), any());

    // CALLS_REAL_METHODS keeps TelemetryManager's pure helpers (toStatementType etc.) working;
    // the record* methods are no-ops without an initialized instance but are still counted.
    try (MockedStatic<TelemetryManager> telemetry =
        Mockito.mockStatic(TelemetryManager.class, Mockito.CALLS_REAL_METHODS)) {
      internalSpy.executeQuery("SELECT 1");
      internalSpy.cancel();
      telemetry.verify(
          () -> TelemetryManager.recordStatementExecution(any(), anyLong()), Mockito.never());
      telemetry.verify(() -> TelemetryManager.recordFeatureUsage(any()), Mockito.never());
      telemetry.verify(() -> TelemetryManager.recordFeatureUsage(any(), any()), Mockito.never());
    }
  }

  @Test
  public void testUserStatement_recordsExecution() throws Exception {
    // Control for the test above: the same flow on a regular statement does reach the batcher.
    TableResult tableResultMock = setupMockQueryResults(null, StatementType.SELECT, null);
    BigQueryStatement userSpy = Mockito.spy(new BigQueryStatement(bigQueryConnection));
    doReturn(mock(BigQueryJsonResultSet.class))
        .when(userSpy)
        .processJsonResultSet(eq(tableResultMock), any());

    try (MockedStatic<TelemetryManager> telemetry =
        Mockito.mockStatic(TelemetryManager.class, Mockito.CALLS_REAL_METHODS)) {
      userSpy.executeQuery("SELECT 1");
      telemetry.verify(
          () -> TelemetryManager.recordStatementExecution(any(), anyLong()), Mockito.times(1));
    }
  }

  /** Runs {@code action} and asserts how many times {@code feature} was recorded by it. */
  private static void assertFeatureRecorded(
      SqlRunnable action, DriverFeature feature, int expectedCount) throws SQLException {
    try (MockedStatic<TelemetryManager> telemetry = Mockito.mockStatic(TelemetryManager.class)) {
      action.run();
      telemetry.verify(
          () -> TelemetryManager.recordFeatureUsage(feature), Mockito.times(expectedCount));
    }
  }

  @FunctionalInterface
  private interface SqlRunnable {
    void run() throws SQLException;
  }

  private static final Pattern GENERATED_TEMP_TABLE_PATTERN =
      Pattern.compile("^temp_table_[0-9a-f]{8}_[0-9a-f]{4}_[0-9a-f]{4}_[0-9a-f]{4}_[0-9a-f]{12}$");
  private static final String SCRATCH_DATASET = "scratch_dataset";
  private static final long DEFAULT_DATASET_EXPIRATION_MS =
      BigQueryJdbcUrlUtility.DEFAULT_DESTINATION_DATASET_EXPIRATION_TIME_VALUE;

  private void configureLargeResults(
      String datasetName, String tableName, long expirationMs, Long existingDatasetDefaultTtlMs) {
    doReturn(true).when(bigQueryConnection).isAllowLargeResults();
    doReturn(datasetName).when(bigQueryConnection).getDestinationDataset();
    doReturn(tableName).when(bigQueryConnection).getDestinationTable();
    doReturn(expirationMs).when(bigQueryConnection).getDestinationDatasetExpirationTime();
    Dataset dataset = mock(Dataset.class);
    doReturn(existingDatasetDefaultTtlMs).when(dataset).getDefaultTableLifetime();
    doReturn(dataset).when(bigquery).getDataset(eq(DatasetId.of(datasetName)));
  }

  private static final class StubbedLargeResultJob {
    private final Job job;
    private final AtomicReference<JobId> jobIdRef;
    private final AtomicReference<QueryJobConfiguration> configRef;

    private StubbedLargeResultJob(
        Job job,
        AtomicReference<JobId> jobIdRef,
        AtomicReference<QueryJobConfiguration> configRef) {
      this.job = job;
      this.jobIdRef = jobIdRef;
      this.configRef = configRef;
    }

    private void bind(QueryJobConfiguration config, JobId effectiveJobId) {
      this.jobIdRef.set(effectiveJobId);
      this.configRef.set(config);
    }
  }

  private StubbedLargeResultJob createStubbedLargeResultJob(
      StatementType type, Long dmlAffectedRows) throws Exception {
    AtomicReference<JobId> jobIdRef = new AtomicReference<>();
    AtomicReference<QueryJobConfiguration> configRef = new AtomicReference<>();

    Job jobMock = mock(Job.class);
    QueryStatistics statistics = mock(QueryStatistics.class);
    doReturn(statistics).when(jobMock).getStatistics();
    doReturn(type).when(statistics).getStatementType();
    if (dmlAffectedRows != null) {
      doReturn(dmlAffectedRows).when(statistics).getNumDmlAffectedRows();
    }
    TableResult tableResultMock = mock(TableResult.class);
    doReturn(Schema.of()).when(tableResultMock).getSchema();
    doReturn(type).when(tableResultMock).getStatementType();
    if (dmlAffectedRows != null) {
      doReturn(dmlAffectedRows).when(tableResultMock).getNumDmlAffectedRows();
    }
    Mockito.doAnswer(invocation -> jobIdRef.get()).when(tableResultMock).getJobId();
    Mockito.doAnswer(invocation -> jobIdRef.get()).when(jobMock).getJobId();
    Mockito.doAnswer(invocation -> configRef.get()).when(jobMock).getConfiguration();
    doReturn(tableResultMock).when(jobMock).getQueryResults(any(QueryResultsOption.class));
    doReturn(jobMock).when(jobMock).waitFor();
    return new StubbedLargeResultJob(jobMock, jobIdRef, configRef);
  }

  private Job setupMockLargeResultJobQuery(StatementType type, Long dmlAffectedRows)
      throws Exception {
    StubbedLargeResultJob stubbedJob = createStubbedLargeResultJob(type, dmlAffectedRows);
    Map<JobId, Job> jobsById = new ConcurrentHashMap<>();
    Mockito.doAnswer(invocation -> jobsById.get(invocation.getArgument(0)))
        .when(bigquery)
        .getJob(any(JobId.class));

    Mockito.doAnswer(
            invocation -> {
              QueryJobConfiguration config = invocation.getArgument(0);
              JobId submittedJobId = invocation.getArgument(1);
              JobId effectiveJobId =
                  submittedJobId != null && submittedJobId.getJob() != null
                      ? submittedJobId
                      : JobId.of("server-generated-" + UUID.randomUUID());
              stubbedJob.bind(config, effectiveJobId);
              jobsById.put(effectiveJobId, stubbedJob.job);
              return stubbedJob.job;
            })
        .when(bigquery)
        .queryWithTimeout(any(QueryJobConfiguration.class), any(), any());

    Job dryRunJobMock = getJobMock(null, null, type);
    doReturn(dryRunJobMock).when(bigquery).create(any(JobInfo.class));
    return stubbedJob.job;
  }

  private BigQueryConnection createConnectionWithMockedBigQuery(String url) throws SQLException {
    BigQueryConnection conn = new BigQueryConnection(url, DataSource.fromUrl(url), Runnable::run);
    conn.bigQuery = this.bigquery;
    return conn;
  }

  @Test
  public void testLargeResultDataset_usesUuidNameWriteEmptyAndClientJobId() throws Exception {
    // 1. Without destinationTable, executeJob must leave JobId.job unset so jobless fast-query
    // remains eligible.
    setupMockQueryResults(null, StatementType.SELECT, null);
    try (BigQueryStatement joblessStmt = new BigQueryStatement(bigQueryConnection);
        ResultSet rs = joblessStmt.executeQuery("SELECT 0")) {
      assertNotNull(rs);
    }
    ArgumentCaptor<JobId> joblessIdCaptor = ArgumentCaptor.forClass(JobId.class);
    verify(bigquery)
        .queryWithTimeout(any(QueryJobConfiguration.class), joblessIdCaptor.capture(), any());
    assertNull(joblessIdCaptor.getValue().getJob());

    // 2. With LargeResultDataset, executeJob takes the Job path with a client JobId so
    // WRITE_EMPTY retries are idempotent.
    Mockito.clearInvocations(bigquery);
    configureLargeResults(
        SCRATCH_DATASET, null, DEFAULT_DATASET_EXPIRATION_MS, DEFAULT_DATASET_EXPIRATION_MS);
    setupMockLargeResultJobQuery(StatementType.SELECT, null);

    try (BigQueryStatement statement = new BigQueryStatement(bigQueryConnection)) {
      try (ResultSet rs1 = statement.executeQuery("SELECT 1")) {
        assertNotNull(rs1);
      }
      assertTrue(statement.execute("SELECT 2"));
      try (ResultSet rs2 = statement.getResultSet()) {
        assertNotNull(rs2);
      }
    }

    ArgumentCaptor<QueryJobConfiguration> configCaptor =
        ArgumentCaptor.forClass(QueryJobConfiguration.class);
    ArgumentCaptor<JobId> jobIdCaptor = ArgumentCaptor.forClass(JobId.class);
    verify(bigquery, times(2))
        .queryWithTimeout(configCaptor.capture(), jobIdCaptor.capture(), any());
    List<QueryJobConfiguration> configs = configCaptor.getAllValues();
    List<JobId> jobIds = jobIdCaptor.getAllValues();

    for (int i = 0; i < configs.size(); i++) {
      QueryJobConfiguration config = configs.get(i);
      assertEquals(SCRATCH_DATASET, config.getDestinationTable().getDataset());
      assertTrue(
          GENERATED_TEMP_TABLE_PATTERN.matcher(config.getDestinationTable().getTable()).matches());
      assertEquals(JobInfo.WriteDisposition.WRITE_EMPTY, config.getWriteDisposition());
      assertEquals(JobInfo.CreateDisposition.CREATE_IF_NEEDED, config.getCreateDisposition());
      assertNotNull(jobIds.get(i).getJob());
      assertTrue(jobIds.get(i).getJob().startsWith("google-jdbc-"));
    }
    assertNotEquals(
        configs.get(0).getDestinationTable().getTable(),
        configs.get(1).getDestinationTable().getTable());
    assertNotEquals(jobIds.get(0).getJob(), jobIds.get(1).getJob());
  }

  @Test
  public void testLargeResultTable_explicitTableUsesWriteTruncate() throws Exception {
    configureLargeResults(
        SCRATCH_DATASET, "explicit_results_table", DEFAULT_DATASET_EXPIRATION_MS, null);
    setupMockLargeResultJobQuery(StatementType.SELECT, null);

    try (BigQueryStatement statement = new BigQueryStatement(bigQueryConnection);
        ResultSet rs = statement.executeQuery("SELECT 1")) {
      assertNotNull(rs);
    }

    ArgumentCaptor<QueryJobConfiguration> captor =
        ArgumentCaptor.forClass(QueryJobConfiguration.class);
    ArgumentCaptor<JobId> jobIdCaptor = ArgumentCaptor.forClass(JobId.class);
    verify(bigquery).queryWithTimeout(captor.capture(), jobIdCaptor.capture(), any());
    QueryJobConfiguration capturedConfig = captor.getValue();
    assertEquals(
        TableId.of(SCRATCH_DATASET, "explicit_results_table"),
        capturedConfig.getDestinationTable());
    assertEquals(JobInfo.WriteDisposition.WRITE_TRUNCATE, capturedConfig.getWriteDisposition());
    assertNotNull(jobIdCaptor.getValue().getJob());
    assertTrue(jobIdCaptor.getValue().getJob().startsWith("google-jdbc-"));
    verify(bigquery, never()).update(any(TableInfo.class));
    verify(bigquery, never()).delete(any(TableId.class));
  }

  @Test
  public void testInternalStatement_ignoresLargeResultDatasetAndLargeResultTable()
      throws Exception {
    String url =
        BigQueryJdbcBaseTest.getUriOAuthServiceAccount()
            .append("ProjectId", PROJECT)
            .append("LargeResultDataset", SCRATCH_DATASET)
            .append("LargeResultTable", "explicit_user_table")
            .toString();
    TableResult validResult = setupMockQueryResults(null, StatementType.SELECT, null);
    FieldList oneIntField = FieldList.of(Field.of("f0_", StandardSQLTypeName.INT64));
    FieldValueList oneRow =
        FieldValueList.of(
            Collections.singletonList(FieldValue.of(FieldValue.Attribute.PRIMITIVE, "1")),
            oneIntField);
    doReturn(Schema.of(oneIntField)).when(validResult).getSchema();
    doReturn(1L).when(validResult).getTotalRows();
    doReturn(1L).when(validResult).getRowsInPage();
    doReturn(Collections.singletonList(oneRow)).when(validResult).getValues();

    try (BigQueryConnection conn = createConnectionWithMockedBigQuery(url)) {
      assertTrue(conn.isValid(5));
      try (BigQueryStatement internalStmt = conn.createStatementInternal();
          ResultSet rs = internalStmt.executeQuery("SELECT 1")) {
        assertNotNull(rs);
      }
    }

    verify(bigquery, never()).getDataset(any(DatasetId.class));
    ArgumentCaptor<QueryJobConfiguration> configCaptor =
        ArgumentCaptor.forClass(QueryJobConfiguration.class);
    ArgumentCaptor<JobId> jobIdCaptor = ArgumentCaptor.forClass(JobId.class);
    verify(bigquery, times(2))
        .queryWithTimeout(configCaptor.capture(), jobIdCaptor.capture(), any());
    for (int i = 0; i < 2; i++) {
      assertNull(configCaptor.getAllValues().get(i).getDestinationTable());
      assertNull(jobIdCaptor.getAllValues().get(i).getJob());
    }
  }

  @Test
  public void testLargeResultTable_withoutLargeResultDatasetUnderStandardSqlThrowsJdbcException()
      throws Exception {
    String url =
        BigQueryJdbcBaseTest.getUriOAuthServiceAccount()
            .append("ProjectId", PROJECT)
            .append("LargeResultTable", "explicit_only_table")
            .toString();

    try (BigQueryConnection conn = createConnectionWithMockedBigQuery(url);
        Statement stmt = conn.createStatement()) {
      BigQueryJdbcException queryEx =
          assertThrows(BigQueryJdbcException.class, () -> stmt.executeQuery("SELECT 1"));
      assertThat(queryEx.getMessage()).contains("LargeResultDataset");
      BigQueryJdbcException executeEx =
          assertThrows(BigQueryJdbcException.class, () -> stmt.execute("SELECT 1"));
      assertThat(executeEx.getMessage()).contains("LargeResultDataset");
    }
    verify(bigquery, never()).create(any(JobInfo.class));
    verify(bigquery, never()).queryWithTimeout(any(QueryJobConfiguration.class), any(), any());
  }

  @Test
  public void testStatement_closeOnCompletionAndReexecution() throws Exception {
    configureLargeResults(
        SCRATCH_DATASET, null, DEFAULT_DATASET_EXPIRATION_MS, DEFAULT_DATASET_EXPIRATION_MS);
    setupMockLargeResultJobQuery(StatementType.SELECT, null);

    BigQueryStatement statement = new BigQueryStatement(bigQueryConnection);
    statement.closeOnCompletion();

    ResultSet rs1 = statement.executeQuery("SELECT 1");
    ResultSet rs2 = statement.executeQuery("SELECT 2");
    assertFalse(statement.isClosed());
    assertTrue(rs1.isClosed());
    assertFalse(rs2.isClosed());

    rs2.close();
    assertTrue(statement.isClosed());
  }

  @Test
  public void testPreparedStatement_executeBatchClosesOpenResultSet() throws Exception {
    configureLargeResults(
        SCRATCH_DATASET, null, DEFAULT_DATASET_EXPIRATION_MS, DEFAULT_DATASET_EXPIRATION_MS);
    setupMockLargeResultJobQuery(StatementType.SELECT, null);

    try (BigQueryPreparedStatement ps =
        new BigQueryPreparedStatement(bigQueryConnection, "SELECT 1", true)) {
      ResultSet psRs = ps.executeQuery();
      assertFalse(psRs.isClosed());
      assertEquals(0, ps.executeBatch().length);
      assertTrue(psRs.isClosed());
    }
  }

  @Test
  public void testStatement_scriptCloseOnCompletionAdvancesUntilFinalResult() throws Exception {
    Job childJob1 =
        createScriptChildJobMock("script-child-1", StatementType.SELECT, 1L, 1L, false, null);
    Job childJob2 =
        createScriptChildJobMock("script-child-2", StatementType.SELECT, 1L, 1L, false, null);
    @SuppressWarnings("unchecked")
    Page<Job> childJobsPage = mock(Page.class);
    doReturn(Arrays.asList(childJob2, childJob1)).when(childJobsPage).iterateAll();
    doReturn(childJobsPage).when(bigquery).listJobs(any(JobListOption.class));
    setupMockQueryResults(JobId.of("script-parent-job"), StatementType.SCRIPT, null);

    BigQueryStatement scriptStmt = new BigQueryStatement(bigQueryConnection);
    scriptStmt.closeOnCompletion();
    assertTrue(scriptStmt.execute("SELECT 1; SELECT 2;"));
    assertFalse(scriptStmt.isClosed());
    assertTrue(scriptStmt.getMoreResults());
    assertFalse(scriptStmt.isClosed());
    assertFalse(scriptStmt.getMoreResults());
    assertTrue(scriptStmt.isClosed());
  }

  @Test
  public void testStatement_bestEffortJobCancelFailureDoesNotMaskQueryException() throws Exception {
    configureLargeResults(
        SCRATCH_DATASET, null, DEFAULT_DATASET_EXPIRATION_MS, DEFAULT_DATASET_EXPIRATION_MS);
    Job failingCancelJob = setupMockLargeResultJobQuery(StatementType.SELECT, null);
    doThrow(new BigQueryException(500, "Query failed"))
        .when(failingCancelJob)
        .getQueryResults(any(QueryResultsOption.class));
    doThrow(new BigQueryException(400, "Job is already in state DONE"))
        .when(failingCancelJob)
        .cancel();
    try (BigQueryStatement cancelFailStmt = new BigQueryStatement(bigQueryConnection)) {
      BigQueryJdbcException ex =
          assertThrows(BigQueryJdbcException.class, () -> cancelFailStmt.executeQuery("SELECT 9"));
      assertTrue(ex.getCause().getMessage().contains("Query failed"));
    }
  }

  @Test
  public void testStatement_concurrentCancelKeepsStatementOpenUntilConnectionClose()
      throws Exception {
    String url =
        BigQueryJdbcBaseTest.getUriOAuthServiceAccount()
            .append("ProjectId", PROJECT)
            .append("LargeResultDataset", SCRATCH_DATASET)
            .toString();
    Dataset datasetWithTtl = mock(Dataset.class);
    doReturn(DEFAULT_DATASET_EXPIRATION_MS).when(datasetWithTtl).getDefaultTableLifetime();
    doReturn(datasetWithTtl).when(bigquery).getDataset(eq(DatasetId.of(SCRATCH_DATASET)));

    Job jobMock = setupMockLargeResultJobQuery(StatementType.SELECT, null);
    TableResult completedResult = mock(TableResult.class);
    doReturn(Schema.of()).when(completedResult).getSchema();
    doReturn(StatementType.SELECT).when(completedResult).getStatementType();

    CountDownLatch enteredGetQueryResults = new CountDownLatch(1);
    CountDownLatch allowGetQueryResultsReturn = new CountDownLatch(1);
    Mockito.when(jobMock.getQueryResults(any(QueryResultsOption.class)))
        .thenAnswer(
            invocation -> {
              enteredGetQueryResults.countDown();
              assertTrue(allowGetQueryResultsReturn.await(5, TimeUnit.SECONDS));
              return completedResult;
            });

    ExecutorService callerPool = Executors.newSingleThreadExecutor();
    try (BigQueryConnection conn = createConnectionWithMockedBigQuery(url)) {
      Statement stmt = conn.createStatement();
      BigQueryStatement unwrappedStmt = stmt.unwrap(BigQueryStatement.class);

      Future<ResultSet> queryFuture = callerPool.submit(() -> stmt.executeQuery("SELECT 1"));
      assertTrue(enteredGetQueryResults.await(5, TimeUnit.SECONDS));

      stmt.cancel();
      verify(bigquery).cancel(any(JobId.class));
      assertTrue(conn.openStatements.contains(stmt));
      assertFalse(unwrappedStmt.isClosed());

      allowGetQueryResultsReturn.countDown();
      ExecutionException execEx =
          assertThrows(ExecutionException.class, () -> queryFuture.get(5, TimeUnit.SECONDS));
      assertThat(execEx.getCause()).isInstanceOf(BigQueryJdbcException.class);
      assertNull(unwrappedStmt.getResultSet());

      conn.close();
      assertTrue(unwrappedStmt.isClosed());
    } finally {
      callerPool.shutdownNow();
    }
  }

  @ParameterizedTest
  @ValueSource(booleans = {true, false})
  public void testStatement_concurrentCloseOrCancelDuringHandleQueryResultCancelsWorker(
      boolean closeStatement) throws Exception {
    configureLargeResults(
        SCRATCH_DATASET, null, DEFAULT_DATASET_EXPIRATION_MS, DEFAULT_DATASET_EXPIRATION_MS);
    setupMockLargeResultJobQuery(StatementType.SELECT, null);

    BigQueryStatement stmtSpy = Mockito.spy(new BigQueryStatement(bigQueryConnection));
    Future<?> workerFuture = mock(Future.class);
    doReturn(workerFuture).when(stmtSpy).runNextPageTaskAsync(any(), any(), any(), any(), any());
    CountDownLatch enteredResultSetCreation = new CountDownLatch(1);
    CountDownLatch abortFinished = new CountDownLatch(1);
    Mockito.doAnswer(
            invocation -> {
              BigQueryJsonResultSet resultSet = (BigQueryJsonResultSet) invocation.callRealMethod();
              enteredResultSetCreation.countDown();
              assertTrue(abortFinished.await(5, TimeUnit.SECONDS));
              return resultSet;
            })
        .when(stmtSpy)
        .processJsonResultSet(any(TableResult.class), any());

    ExecutorService callerPool = Executors.newSingleThreadExecutor();
    try {
      Future<ResultSet> queryFuture = callerPool.submit(() -> stmtSpy.executeQuery("SELECT 1"));
      assertTrue(enteredResultSetCreation.await(5, TimeUnit.SECONDS));

      if (closeStatement) {
        stmtSpy.close();
      } else {
        stmtSpy.cancel();
      }
      abortFinished.countDown();

      ExecutionException execEx =
          assertThrows(ExecutionException.class, () -> queryFuture.get(5, TimeUnit.SECONDS));
      assertThat(execEx.getCause()).isInstanceOf(BigQueryJdbcException.class);
      assertThat(execEx.getCause().getMessage()).contains(closeStatement ? "closed" : "cancelled");
      assertEquals(closeStatement, stmtSpy.isClosed());
      assertNull(stmtSpy.getResultSet());
      verify(workerFuture).cancel(true);
    } finally {
      callerPool.shutdownNow();
    }
  }

  @Test
  public void testStatement_concurrentCloseBeforeRunQueryAbortsWithoutSubmittingJob()
      throws Exception {
    configureLargeResults(
        SCRATCH_DATASET, null, DEFAULT_DATASET_EXPIRATION_MS, DEFAULT_DATASET_EXPIRATION_MS);
    Dataset datasetWithTtl = mock(Dataset.class);
    doReturn(DEFAULT_DATASET_EXPIRATION_MS).when(datasetWithTtl).getDefaultTableLifetime();

    CountDownLatch enteredGetDataset = new CountDownLatch(1);
    CountDownLatch closeFinished = new CountDownLatch(1);
    Mockito.when(bigquery.getDataset(eq(DatasetId.of(SCRATCH_DATASET))))
        .thenAnswer(
            invocation -> {
              enteredGetDataset.countDown();
              assertTrue(closeFinished.await(5, TimeUnit.SECONDS));
              return datasetWithTtl;
            });

    BigQueryStatement statement = Mockito.spy(new BigQueryStatement(bigQueryConnection));
    ExecutorService callerPool = Executors.newSingleThreadExecutor();
    try {
      Future<ResultSet> queryFuture = callerPool.submit(() -> statement.executeQuery("SELECT 1"));
      assertTrue(enteredGetDataset.await(5, TimeUnit.SECONDS));

      statement.close();
      closeFinished.countDown();

      ExecutionException execEx =
          assertThrows(ExecutionException.class, () -> queryFuture.get(5, TimeUnit.SECONDS));
      assertThat(execEx.getCause()).isInstanceOf(BigQueryJdbcException.class);
      verify(bigquery, never()).queryWithTimeout(any(QueryJobConfiguration.class), any(), any());
      verify(statement, never()).recordExecution(any(), anyLong());
    } finally {
      callerPool.shutdownNow();
    }
  }

  @ParameterizedTest
  @ValueSource(booleans = {true, false})
  public void testStatement_concurrentCloseDuringGetJobOrTableExpirationThrowsClosedNoNpe(
      boolean closeDuringGetJob) throws Exception {
    String url =
        BigQueryJdbcBaseTest.getUriOAuthServiceAccount()
            .append("ProjectId", PROJECT)
            .append("LargeResultDataset", SCRATCH_DATASET)
            .toString();
    Dataset datasetWithoutTtl = mock(Dataset.class);
    doReturn(null).when(datasetWithoutTtl).getDefaultTableLifetime();
    doReturn(datasetWithoutTtl).when(bigquery).getDataset(eq(DatasetId.of(SCRATCH_DATASET)));

    StubbedLargeResultJob stubbedJob = createStubbedLargeResultJob(StatementType.SELECT, null);
    Map<JobId, Job> jobsById = new ConcurrentHashMap<>();
    CountDownLatch enteredTargetRpc = new CountDownLatch(1);
    CountDownLatch closeFinished = new CountDownLatch(1);

    Mockito.doAnswer(
            invocation -> {
              QueryJobConfiguration config = invocation.getArgument(0);
              JobId submittedJobId = invocation.getArgument(1);
              stubbedJob.bind(config, submittedJobId);
              jobsById.put(submittedJobId, stubbedJob.job);
              return stubbedJob.job;
            })
        .when(bigquery)
        .queryWithTimeout(any(QueryJobConfiguration.class), any(), any());
    Mockito.doAnswer(
            invocation -> {
              if (closeDuringGetJob) {
                enteredTargetRpc.countDown();
                assertTrue(closeFinished.await(5, TimeUnit.SECONDS));
              }
              return jobsById.get(invocation.getArgument(0));
            })
        .when(bigquery)
        .getJob(any(JobId.class));
    if (!closeDuringGetJob) {
      Mockito.doAnswer(
              invocation -> {
                enteredTargetRpc.countDown();
                assertTrue(closeFinished.await(5, TimeUnit.SECONDS));
                return null;
              })
          .when(bigquery)
          .update(any(TableInfo.class));
    }

    ExecutorService callerPool = Executors.newSingleThreadExecutor();
    try (BigQueryConnection conn = createConnectionWithMockedBigQuery(url)) {
      Statement stmt = conn.createStatement();
      Future<ResultSet> queryFuture = callerPool.submit(() -> stmt.executeQuery("SELECT 1"));
      assertTrue(enteredTargetRpc.await(5, TimeUnit.SECONDS));

      stmt.close();
      closeFinished.countDown();

      ExecutionException execEx =
          assertThrows(ExecutionException.class, () -> queryFuture.get(5, TimeUnit.SECONDS));
      assertThat(execEx.getCause()).isInstanceOf(BigQueryJdbcException.class);
      assertEquals("Statement was closed.", execEx.getCause().getMessage());
      assertTrue(stmt.isClosed());
      assertNull(stmt.getResultSet());
      if (closeDuringGetJob) {
        verify(bigquery, never()).update(any(TableInfo.class));
      } else {
        verify(bigquery, times(1)).update(any(TableInfo.class));
      }
    } finally {
      callerPool.shutdownNow();
    }
  }

  @Test
  public void testStatement_concurrentCloseInsideResultSetCreationThrowsClosedNoNpe()
      throws Exception {
    configureLargeResults(
        SCRATCH_DATASET, null, DEFAULT_DATASET_EXPIRATION_MS, DEFAULT_DATASET_EXPIRATION_MS);

    // 1. JSON path: Statement.close() lands inside processJsonResultSet before
    // requireOpenConnection() runs in runNextPageTaskAsync() -> clean "Statement was closed."
    // with no NPE and no leaked background worker.
    setupMockLargeResultJobQuery(StatementType.SELECT, null);
    BigQueryStatement jsonStmtSpy = Mockito.spy(new BigQueryStatement(bigQueryConnection));
    Mockito.doAnswer(
            invocation -> {
              jsonStmtSpy.close();
              return invocation.callRealMethod();
            })
        .when(jsonStmtSpy)
        .getEffectiveTotalRows(any(TableResult.class));

    BigQueryJdbcException jsonEx =
        assertThrows(BigQueryJdbcException.class, () -> jsonStmtSpy.executeQuery("SELECT 1"));
    assertEquals("Statement was closed.", jsonEx.getMessage());
    assertTrue(jsonStmtSpy.isClosed());
    assertNull(jsonStmtSpy.getResultSet());

    // 2. Arrow path: Statement.close() lands inside processArrowResultSet before
    // getBigQueryReadClient() -> requireOpenConnection() throws "Statement was closed." without
    // opening a Storage Read API session or NPE.
    Mockito.clearInvocations(bigquery);
    doReturn(true).when(bigQueryConnection).isEnableHighThroughputAPI();
    doReturn(100).when(bigQueryConnection).getHighThroughputMinTableSize();
    doReturn(2).when(bigQueryConnection).getHighThroughputActivationRatio();
    BigQueryReadClient readClient = mock(BigQueryReadClient.class);
    doReturn(readClient).when(bigQueryConnection).getBigQueryReadClient();

    Job arrowJob = setupMockLargeResultJobQuery(StatementType.SELECT, null);
    TableResult arrowTableResult = arrowJob.getQueryResults(QueryResultsOption.pageSize(1000L));
    doReturn(Schema.of(fieldList)).when(arrowTableResult).getSchema();
    doReturn(2000L).when(arrowTableResult).getTotalRows();
    doReturn(500L).when(arrowTableResult).getRowsInPage();
    doReturn(true).when(arrowTableResult).hasNextPage();

    BigQueryStatement arrowStmtSpy = Mockito.spy(new BigQueryStatement(bigQueryConnection));
    Mockito.doAnswer(
            invocation -> {
              arrowStmtSpy.close();
              return TABLE_ID;
            })
        .when(arrowStmtSpy)
        .getDestinationTable(any());

    BigQueryJdbcException arrowEx =
        assertThrows(BigQueryJdbcException.class, () -> arrowStmtSpy.executeQuery("SELECT 2"));
    assertEquals("Statement was closed.", arrowEx.getMessage());
    assertTrue(arrowStmtSpy.isClosed());
    verify(readClient, never()).createReadSession(any(CreateReadSessionRequest.class));
  }

  @Test
  public void testStatement_oomDuringResultSetCreationNotSwallowedOnClose() throws Exception {
    setupMockQueryResults(JobId.of("oom-job"), StatementType.SELECT, null);
    BigQueryStatement stmtSpy = Mockito.spy(new BigQueryStatement(bigQueryConnection));
    OutOfMemoryError oom = new OutOfMemoryError("heap exhausted");
    Mockito.doAnswer(
            invocation -> {
              stmtSpy.close();
              throw oom;
            })
        .when(stmtSpy)
        .runNextPageTaskAsync(any(), any(), any(), any(), any());

    BigQueryJdbcException ex =
        assertThrows(BigQueryJdbcException.class, () -> stmtSpy.executeQuery("SELECT 1"));
    assertThat(ex.getCause()).isSameInstanceAs(oom);
  }

  @Test
  public void testStatement_scriptHasNoMoreResultsAfterCancelOrClose() throws Exception {
    Job childJob1 =
        createScriptChildJobMock(
            "script-cancel-child-1", StatementType.SELECT, 1L, 1L, false, null);
    Job childJob2 =
        createScriptChildJobMock(
            "script-cancel-child-2", StatementType.SELECT, 1L, 1L, false, null);
    @SuppressWarnings("unchecked")
    Page<Job> childJobsPage = mock(Page.class);
    doReturn(Arrays.asList(childJob2, childJob1)).when(childJobsPage).iterateAll();
    doReturn(childJobsPage).when(bigquery).listJobs(any(JobListOption.class));
    setupMockQueryResults(JobId.of("script-parent-job"), StatementType.SCRIPT, null);

    // 1. After cancel(), both hasMoreResults() and getMoreResults() return false.
    try (BigQueryStatement cancelStmt = new BigQueryStatement(bigQueryConnection)) {
      assertTrue(cancelStmt.execute("SELECT 1; SELECT 2;"));
      assertTrue(cancelStmt.hasMoreResults());
      cancelStmt.cancel();
      assertFalse(cancelStmt.hasMoreResults());
      assertFalse(cancelStmt.getMoreResults());
    }

    // 2. After close(), hasMoreResults() returns false and getNextJob() returns null.
    BigQueryStatement closeStmt = new BigQueryStatement(bigQueryConnection);
    assertTrue(closeStmt.execute("SELECT 1; SELECT 2;"));
    closeStmt.close();
    assertFalse(closeStmt.hasMoreResults());
    assertNull(closeStmt.getNextJob());
  }

  @Test
  public void testStatement_nonTerminalQueryWithTimeoutFailureCancelsClientJobId()
      throws Exception {
    configureLargeResults(
        SCRATCH_DATASET, null, DEFAULT_DATASET_EXPIRATION_MS, DEFAULT_DATASET_EXPIRATION_MS);

    // 1. Non-terminal 503 during queryWithTimeout -> best-effort cancel using client JobId and
    // best-effort temp table delete.
    doThrow(new BigQueryException(503, "Backend timeout"))
        .when(bigquery)
        .queryWithTimeout(any(QueryJobConfiguration.class), any(JobId.class), any());
    try (BigQueryStatement stmt = new BigQueryStatement(bigQueryConnection)) {
      assertThrows(BigQueryJdbcException.class, () -> stmt.executeQuery("SELECT 1"));
    }
    ArgumentCaptor<QueryJobConfiguration> nonTerminalConfigCaptor =
        ArgumentCaptor.forClass(QueryJobConfiguration.class);
    ArgumentCaptor<JobId> nonTerminalJobIdCaptor = ArgumentCaptor.forClass(JobId.class);
    verify(bigquery)
        .queryWithTimeout(
            nonTerminalConfigCaptor.capture(), nonTerminalJobIdCaptor.capture(), any());
    verify(bigquery, times(1)).cancel(eq(nonTerminalJobIdCaptor.getValue()));
    verify(bigquery, times(1)).delete(eq(nonTerminalConfigCaptor.getValue().getDestinationTable()));

    // 2. Terminal 400 during queryWithTimeout -> must NOT call bigquery.cancel(jobId),
    // tables.delete, or tables.update (table was never created).
    Mockito.clearInvocations(bigquery);
    doThrow(new BigQueryException(400, "Syntax error: invalid SQL"))
        .when(bigquery)
        .queryWithTimeout(any(QueryJobConfiguration.class), any(JobId.class), any());
    try (BigQueryStatement stmt = new BigQueryStatement(bigQueryConnection)) {
      assertThrows(
          BigQueryJdbcSqlSyntaxErrorException.class, () -> stmt.executeQuery("SELECT BAD"));
    }
    verify(bigquery, never()).cancel(any(JobId.class));
    verify(bigquery, never()).delete(any(TableId.class));
    verify(bigquery, never()).update(any(TableInfo.class));
  }

  private static Stream<Arguments> autoCreatedServiceAccountDatasetCases() {
    return Stream.of(
        Arguments.of(
            BigQueryJdbcBaseTest.getUriOAuthServiceAccount()
                .append("ProjectId", PROJECT)
                .append("Location", "EU")
                .append("LargeResultDataset", "auto_sa_dataset")
                .toString(),
            "auto_sa_dataset",
            "EU",
            "service@account",
            DEFAULT_DATASET_EXPIRATION_MS),
        Arguments.of(
            BigQueryJdbcBaseTest.getUriOAuthToken()
                .append("ProjectId", PROJECT)
                .append(
                    "ServiceAccountImpersonationEmail",
                    "impersonated@project.iam.gserviceaccount.com")
                .append("LargeResultDataset", "auto_impersonated_dataset")
                .append("LargeResultsDatasetExpirationTime", "600000")
                .toString(),
            "auto_impersonated_dataset",
            null,
            "impersonated@project.iam.gserviceaccount.com",
            DEFAULT_DATASET_EXPIRATION_MS),
        Arguments.of(
            BigQueryJdbcBaseTest.getUriOAuthServiceAccount()
                .append("ProjectId", PROJECT)
                .append("LargeResultDataset", "auto_sa_long_ttl_dataset")
                .append("LargeResultsDatasetExpirationTime", "7200000")
                .toString(),
            "auto_sa_long_ttl_dataset",
            null,
            "service@account",
            7_200_000L),
        Arguments.of(
            BigQueryJdbcBaseTest.getUriOAuthServiceAccount()
                .append("ProjectId", PROJECT)
                .append("QueryDialect", "BIG_QUERY")
                .append("AllowLargeResults", 1)
                .append("LargeResultTable", "explicit_legacy_table")
                .toString(),
            "_google_jdbc",
            null,
            "service@account",
            DEFAULT_DATASET_EXPIRATION_MS));
  }

  @ParameterizedTest
  @MethodSource("autoCreatedServiceAccountDatasetCases")
  public void testAutoCreatedDataset_serviceAccountAtomicOwnerAclAndSubHourClamp(
      String url,
      String expectedDatasetName,
      String expectedLocation,
      String expectedOwnerEmail,
      long expectedDatasetDefaultLifetimeMs)
      throws Exception {
    doReturn(null).when(bigquery).getDataset(eq(DatasetId.of(expectedDatasetName)));
    setupMockLargeResultJobQuery(StatementType.SELECT, null);

    try (BigQueryConnection conn = createConnectionWithMockedBigQuery(url);
        Statement stmt = conn.createStatement();
        ResultSet rs = stmt.executeQuery("SELECT 1")) {
      assertNotNull(rs);
    }

    ArgumentCaptor<DatasetInfo> datasetCaptor = ArgumentCaptor.forClass(DatasetInfo.class);
    verify(bigquery).create(datasetCaptor.capture());
    DatasetInfo createdDataset = datasetCaptor.getValue();
    assertEquals(expectedDatasetName, createdDataset.getDatasetId().getDataset());
    assertEquals(expectedLocation, createdDataset.getLocation());
    assertEquals(expectedDatasetDefaultLifetimeMs, createdDataset.getDefaultTableLifetime());
    assertEquals(
        Collections.singletonList(Acl.of(new Acl.User(expectedOwnerEmail), Acl.Role.OWNER)),
        createdDataset.getAcl());
    verify(bigquery, never()).update(any(DatasetInfo.class));
    verify(bigquery, never()).update(any(TableInfo.class));
  }

  @Test
  public void testAutoCreatedDataset_nonServiceAccountStripsDefaultGroupAclsBeforeQuery()
      throws Exception {
    String datasetName = "auto_user_oauth_dataset";
    String url =
        BigQueryJdbcBaseTest.getUriOAuthToken()
            .append("ProjectId", PROJECT)
            .append("LargeResultDataset", datasetName)
            .toString();
    doReturn(null).when(bigquery).getDataset(eq(DatasetId.of(datasetName)));
    Dataset serverCreatedDataset = mock(Dataset.class);
    Acl creatorUserAcl = Acl.of(new Acl.User("alice@example.com"), Acl.Role.OWNER);
    Acl explicitEmailGroupAcl = Acl.of(new Acl.Group("analysts@example.com"), Acl.Role.READER);
    Acl creatorIamMemberAcl =
        Acl.of(
            new Acl.IamMember(
                "principal://iam.googleapis.com/projects/123/locations/global/workloadIdentityPools/p/subject/sub"),
            Acl.Role.OWNER);
    doReturn(
            Arrays.asList(
                Acl.of(new Acl.Group("projectOwners"), Acl.Role.OWNER),
                Acl.of(new Acl.Group("projectWriters"), Acl.Role.WRITER),
                Acl.of(new Acl.Group("projectReaders"), Acl.Role.READER),
                explicitEmailGroupAcl,
                creatorUserAcl,
                creatorIamMemberAcl))
        .when(serverCreatedDataset)
        .getAcl();
    doReturn(serverCreatedDataset).when(bigquery).create(any(DatasetInfo.class));
    setupMockLargeResultJobQuery(StatementType.SELECT, null);

    try (BigQueryConnection conn = createConnectionWithMockedBigQuery(url);
        Statement stmt = conn.createStatement();
        ResultSet rs = stmt.executeQuery("SELECT 1")) {
      assertNotNull(rs);
    }

    InOrder inOrder = Mockito.inOrder(bigquery);
    ArgumentCaptor<DatasetInfo> createCaptor = ArgumentCaptor.forClass(DatasetInfo.class);
    ArgumentCaptor<DatasetInfo> updateCaptor = ArgumentCaptor.forClass(DatasetInfo.class);
    inOrder.verify(bigquery).create(createCaptor.capture());
    inOrder.verify(bigquery).update(updateCaptor.capture());
    inOrder.verify(bigquery).queryWithTimeout(any(QueryJobConfiguration.class), any(), any());

    assertNull(createCaptor.getValue().getAcl());
    assertEquals(
        Arrays.asList(explicitEmailGroupAcl, creatorUserAcl, creatorIamMemberAcl),
        updateCaptor.getValue().getAcl());
  }

  private static Stream<Arguments> nonServiceAccountPatchRollbackCases() {
    return Stream.of(
        Arguments.of(
            "bq_500_with_rollback_delete_error",
            new BigQueryException(500, "Failed to patch dataset ACL"),
            new BigQueryException(503, "Rollback delete failed"),
            "Failed to patch dataset ACL"),
        Arguments.of(
            "unexpected_runtime_exception_wrapped_as_jdbc_exception",
            new IllegalStateException("Unexpected ACL patch failure"),
            null,
            "Unexpected ACL patch failure"));
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("nonServiceAccountPatchRollbackCases")
  public void testAutoCreatedDataset_nonServiceAccountRollsBackEmptyDatasetAndWrapsError(
      String caseName,
      RuntimeException patchFailure,
      RuntimeException rollbackDeleteFailure,
      String expectedCauseMessage)
      throws Exception {
    String datasetName = "auto_user_rollback_" + caseName;
    String url =
        BigQueryJdbcBaseTest.getUriOAuthToken()
            .append("ProjectId", PROJECT)
            .append("LargeResultDataset", datasetName)
            .toString();
    Dataset serverCreatedDataset = mock(Dataset.class);
    doReturn(
            Arrays.asList(
                Acl.of(Acl.Group.ofProjectReaders(), Acl.Role.READER),
                Acl.of(new Acl.User("alice@example.com"), Acl.Role.OWNER)))
        .when(serverCreatedDataset)
        .getAcl();
    doReturn(null).when(bigquery).getDataset(eq(DatasetId.of(datasetName)));
    doReturn(serverCreatedDataset).when(bigquery).create(any(DatasetInfo.class));
    doThrow(patchFailure).when(bigquery).update(any(DatasetInfo.class));
    if (rollbackDeleteFailure != null) {
      doThrow(rollbackDeleteFailure).when(bigquery).delete(eq(DatasetId.of(datasetName)));
    } else {
      doReturn(true).when(bigquery).delete(eq(DatasetId.of(datasetName)));
    }

    try (BigQueryConnection conn = createConnectionWithMockedBigQuery(url);
        Statement stmt = conn.createStatement()) {
      BigQueryJdbcException ex =
          assertThrows(BigQueryJdbcException.class, () -> stmt.executeQuery("SELECT 1"));
      assertThat(ex.getCause().getMessage()).contains(expectedCauseMessage);
    }
    verify(bigquery).delete(eq(DatasetId.of(datasetName)));
    verify(bigquery, never()).queryWithTimeout(any(QueryJobConfiguration.class), any(), any());
  }

  @Test
  public void testAutoCreatedDataset_conflictRaceAndDatasetRpcErrors() throws Exception {
    String datasetName = "conflict_dataset";
    String url =
        BigQueryJdbcBaseTest.getUriOAuthServiceAccount()
            .append("ProjectId", PROJECT)
            .append("LargeResultDataset", datasetName)
            .toString();
    setupMockLargeResultJobQuery(StatementType.SELECT, null);

    // 1. 409 Conflict where reload succeeds with finite TTL -> proceeds without tables.update.
    Dataset reloadedWithTtl = mock(Dataset.class);
    doReturn(DEFAULT_DATASET_EXPIRATION_MS).when(reloadedWithTtl).getDefaultTableLifetime();
    Mockito.when(bigquery.getDataset(eq(DatasetId.of(datasetName))))
        .thenReturn(null)
        .thenReturn(reloadedWithTtl);
    doThrow(new BigQueryException(409, "Already Exists"))
        .when(bigquery)
        .create(any(DatasetInfo.class));

    try (BigQueryConnection conn = createConnectionWithMockedBigQuery(url);
        Statement stmt = conn.createStatement();
        ResultSet rs = stmt.executeQuery("SELECT 1")) {
      assertNotNull(rs);
    }
    verify(bigquery, never()).update(any(TableInfo.class));

    // 1b. 409 Conflict where reload fails for SA -> proceeds and falls back to per-table TTL.
    Mockito.reset(bigquery);
    setupMockLargeResultJobQuery(StatementType.SELECT, null);
    Mockito.when(bigquery.getDataset(eq(DatasetId.of(datasetName))))
        .thenReturn(null)
        .thenThrow(new BigQueryException(503, "Reload failed"));
    doThrow(new BigQueryException(409, "Already Exists"))
        .when(bigquery)
        .create(any(DatasetInfo.class));

    try (BigQueryConnection conn = createConnectionWithMockedBigQuery(url);
        Statement stmt = conn.createStatement();
        ResultSet rs = stmt.executeQuery("SELECT 1")) {
      assertNotNull(rs);
    }
    verify(bigquery, times(1)).update(any(TableInfo.class));

    // 2. Non-409 BigQueryException on dataset create -> wrapped as BigQueryJdbcException.
    Mockito.reset(bigquery);
    doReturn(null).when(bigquery).getDataset(eq(DatasetId.of(datasetName)));
    doThrow(new BigQueryException(403, "Dataset create denied"))
        .when(bigquery)
        .create(any(DatasetInfo.class));
    try (BigQueryConnection conn = createConnectionWithMockedBigQuery(url);
        Statement stmt = conn.createStatement()) {
      assertThrows(BigQueryJdbcException.class, () -> stmt.executeQuery("SELECT 1"));
    }

    // 3. BigQueryException on initial getDataset -> wrapped as BigQueryJdbcException.
    Mockito.reset(bigquery);
    doThrow(new BigQueryException(403, "Dataset get denied"))
        .when(bigquery)
        .getDataset(eq(DatasetId.of(datasetName)));
    try (BigQueryConnection conn = createConnectionWithMockedBigQuery(url);
        Statement stmt = conn.createStatement()) {
      assertThrows(BigQueryJdbcException.class, () -> stmt.executeQuery("SELECT 1"));
    }
  }

  private static Stream<Arguments> nonServiceAccountFailClosedAclCases() {
    return Stream.of(
        Arguments.of("null_dataset", false, null),
        Arguments.of("null_acl", true, null),
        Arguments.of("empty_acl", true, Collections.emptyList()),
        Arguments.of(
            "group_only_acl",
            true,
            Arrays.asList(
                Acl.of(new Acl.Group("projectOwners"), Acl.Role.OWNER),
                Acl.of(new Acl.Group("projectReaders"), Acl.Role.READER))),
        Arguments.of(
            "non_group_reader_without_owner",
            true,
            Arrays.asList(
                Acl.of(Acl.Group.ofProjectOwners(), Acl.Role.OWNER),
                Acl.of(new Acl.Group("analysts@example.com"), Acl.Role.READER))));
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("nonServiceAccountFailClosedAclCases")
  public void testAutoCreatedDataset_nonServiceAccountFailsClosedWhenCreatorAclUnverifiable(
      String caseName, boolean returnDataset, List<Acl> returnedAcl) throws Exception {
    String datasetName = "auto_user_fail_closed_" + caseName;
    String url =
        BigQueryJdbcBaseTest.getUriOAuthToken()
            .append("ProjectId", PROJECT)
            .append("LargeResultDataset", datasetName)
            .toString();
    doReturn(null).when(bigquery).getDataset(eq(DatasetId.of(datasetName)));
    Dataset createdDataset = null;
    if (returnDataset) {
      createdDataset = mock(Dataset.class);
      doReturn(returnedAcl).when(createdDataset).getAcl();
    }
    doReturn(createdDataset).when(bigquery).create(any(DatasetInfo.class));

    try (BigQueryConnection conn = createConnectionWithMockedBigQuery(url);
        Statement stmt = conn.createStatement()) {
      assertThrows(BigQueryJdbcException.class, () -> stmt.executeQuery("SELECT 1"));
    }
    verify(bigquery).delete(eq(DatasetId.of(datasetName)));
    verify(bigquery, never()).update(any(DatasetInfo.class));
    verify(bigquery, never()).queryWithTimeout(any(QueryJobConfiguration.class), any(), any());
  }

  private static Stream<Arguments> nonServiceAccountConflictCases() {
    Acl creatorAcl = Acl.of(new Acl.User("alice@example.com"), Acl.Role.OWNER);
    return Stream.of(
        Arguments.of(
            "project_owners_and_reader_fails_closed",
            Arrays.asList(
                Acl.of(Acl.Group.ofProjectOwners(), Acl.Role.OWNER),
                Acl.of(new Acl.Group("analysts@example.com"), Acl.Role.READER)),
            false,
            false),
        Arguments.of(
            "default_group_alongside_creator_fails_closed",
            Arrays.asList(Acl.of(Acl.Group.ofProjectReaders(), Acl.Role.READER), creatorAcl),
            false,
            false),
        Arguments.of(
            "already_restricted_proceeds", Collections.singletonList(creatorAcl), false, true),
        Arguments.of("reload_error_fails_closed", null, true, false));
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("nonServiceAccountConflictCases")
  public void testAutoCreatedDataset_nonServiceAccountConflictBehavior(
      String caseName, List<Acl> reloadedAcl, boolean reloadThrows, boolean expectSuccess)
      throws Exception {
    String datasetName = "conflict_user_" + caseName;
    String url =
        BigQueryJdbcBaseTest.getUriOAuthToken()
            .append("ProjectId", PROJECT)
            .append("LargeResultDataset", datasetName)
            .toString();
    setupMockLargeResultJobQuery(StatementType.SELECT, null);
    doThrow(new BigQueryException(409, "Already Exists"))
        .when(bigquery)
        .create(any(DatasetInfo.class));

    if (reloadThrows) {
      Mockito.when(bigquery.getDataset(eq(DatasetId.of(datasetName))))
          .thenReturn(null)
          .thenThrow(new BigQueryException(503, "Reload failed"));
    } else {
      Dataset reloaded = mock(Dataset.class);
      doReturn(DEFAULT_DATASET_EXPIRATION_MS).when(reloaded).getDefaultTableLifetime();
      doReturn(reloadedAcl).when(reloaded).getAcl();
      Mockito.when(bigquery.getDataset(eq(DatasetId.of(datasetName))))
          .thenReturn(null)
          .thenReturn(reloaded);
    }

    try (BigQueryConnection conn = createConnectionWithMockedBigQuery(url);
        Statement stmt = conn.createStatement()) {
      if (expectSuccess) {
        try (ResultSet rs = stmt.executeQuery("SELECT 1")) {
          assertNotNull(rs);
        }
        verify(bigquery, times(1)).queryWithTimeout(any(QueryJobConfiguration.class), any(), any());
      } else {
        assertThrows(BigQueryJdbcException.class, () -> stmt.executeQuery("SELECT 1"));
        verify(bigquery, never()).queryWithTimeout(any(QueryJobConfiguration.class), any(), any());
      }
    }
    verify(bigquery, never()).update(any(DatasetInfo.class));
  }

  @ParameterizedTest
  @ValueSource(booleans = {true, false})
  public void testAutoCreatedDataset_concurrentCancelDuringDatasetCheckAbortsWithoutSubmittingJob(
      boolean datasetExists) throws Exception {
    configureLargeResults(
        SCRATCH_DATASET, null, DEFAULT_DATASET_EXPIRATION_MS, DEFAULT_DATASET_EXPIRATION_MS);
    Dataset datasetWithTtl = mock(Dataset.class);
    doReturn(DEFAULT_DATASET_EXPIRATION_MS).when(datasetWithTtl).getDefaultTableLifetime();

    CountDownLatch enteredGetDataset = new CountDownLatch(1);
    CountDownLatch cancelFinished = new CountDownLatch(1);
    Mockito.doAnswer(
            invocation -> {
              enteredGetDataset.countDown();
              assertTrue(cancelFinished.await(5, TimeUnit.SECONDS));
              return datasetExists ? datasetWithTtl : null;
            })
        .when(bigquery)
        .getDataset(eq(DatasetId.of(SCRATCH_DATASET)));

    ExecutorService callerPool = Executors.newSingleThreadExecutor();
    try (BigQueryStatement statement = new BigQueryStatement(bigQueryConnection)) {
      Future<ResultSet> queryFuture = callerPool.submit(() -> statement.executeQuery("SELECT 1"));
      assertTrue(enteredGetDataset.await(5, TimeUnit.SECONDS));

      statement.cancel();
      cancelFinished.countDown();

      ExecutionException execEx =
          assertThrows(ExecutionException.class, () -> queryFuture.get(5, TimeUnit.SECONDS));
      assertThat(execEx.getCause()).isInstanceOf(BigQueryJdbcException.class);
      assertEquals("Query was cancelled.", execEx.getCause().getMessage());
      assertFalse(statement.isClosed());
      verify(bigquery, never()).create(any(DatasetInfo.class));
      verify(bigquery, never()).queryWithTimeout(any(QueryJobConfiguration.class), any(), any());

      // A subsequent execution on the same open Statement clears isCanceled and succeeds.
      doReturn(datasetWithTtl).when(bigquery).getDataset(eq(DatasetId.of(SCRATCH_DATASET)));
      setupMockLargeResultJobQuery(StatementType.SELECT, null);
      try (ResultSet rs = statement.executeQuery("SELECT 2")) {
        assertNotNull(rs);
      }
      verify(bigquery, times(1)).queryWithTimeout(any(QueryJobConfiguration.class), any(), any());
    } finally {
      callerPool.shutdownNow();
    }
  }

  private static Stream<Arguments> perTableExpirationCases() {
    return Stream.of(
        Arguments.of("null_ttl_uses_default_1h", null, null, DEFAULT_DATASET_EXPIRATION_MS),
        Arguments.of("zero_ttl_uses_default_1h", 0L, null, DEFAULT_DATASET_EXPIRATION_MS),
        Arguments.of(
            "zero_url_expiration_falls_back_to_1h", null, "0", DEFAULT_DATASET_EXPIRATION_MS),
        Arguments.of("null_ttl_uses_configured_4h", null, "14400000", 14_400_000L),
        Arguments.of(
            "finite_dataset_ttl_preserved_over_url_setting", 86_400_000L, "3600000", null));
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("perTableExpirationCases")
  public void testLargeResultDataset_perTableExpirationAppliedOnlyWhenDatasetHasNoDefaultTtl(
      String caseName, Long datasetDefaultTtlMs, String urlExpirationMs, Long expectedPerTableTtlMs)
      throws Exception {
    String url =
        urlExpirationMs != null
            ? BigQueryJdbcBaseTest.getUriOAuthServiceAccount()
                .append("ProjectId", PROJECT)
                .append("LargeResultDataset", SCRATCH_DATASET)
                .append("LargeResultsDatasetExpirationTime", urlExpirationMs)
                .toString()
            : BigQueryJdbcBaseTest.getUriOAuthServiceAccount()
                .append("ProjectId", PROJECT)
                .append("LargeResultDataset", SCRATCH_DATASET)
                .toString();
    Dataset existingDataset = mock(Dataset.class);
    doReturn(datasetDefaultTtlMs).when(existingDataset).getDefaultTableLifetime();
    doReturn(existingDataset).when(bigquery).getDataset(eq(DatasetId.of(SCRATCH_DATASET)));
    setupMockLargeResultJobQuery(StatementType.SELECT, null);

    long beforeMs = System.currentTimeMillis();
    try (BigQueryConnection conn = createConnectionWithMockedBigQuery(url);
        Statement stmt = conn.createStatement();
        ResultSet rs = stmt.executeQuery("SELECT 1")) {
      assertNotNull(rs);
    }
    long afterMs = System.currentTimeMillis();

    if (expectedPerTableTtlMs == null) {
      verify(bigquery, never()).update(any(TableInfo.class));
      return;
    }

    ArgumentCaptor<QueryJobConfiguration> configCaptor =
        ArgumentCaptor.forClass(QueryJobConfiguration.class);
    verify(bigquery).queryWithTimeout(configCaptor.capture(), any(), any());
    ArgumentCaptor<TableInfo> updateCaptor = ArgumentCaptor.forClass(TableInfo.class);
    verify(bigquery, times(1)).update(updateCaptor.capture());
    TableInfo patchedTable = updateCaptor.getValue();
    assertEquals(configCaptor.getValue().getDestinationTable(), patchedTable.getTableId());
    assertNotNull(patchedTable.getExpirationTime());
    assertTrue(patchedTable.getExpirationTime() >= beforeMs + expectedPerTableTtlMs);
    assertTrue(patchedTable.getExpirationTime() <= afterMs + expectedPerTableTtlMs);
  }

  @Test
  public void testLargeResultDataset_memoizes403OnTableUpdateAndResetsForReuse() throws Exception {
    String url =
        BigQueryJdbcBaseTest.getUriOAuthServiceAccount()
            .append("ProjectId", PROJECT)
            .append("LargeResultDataset", SCRATCH_DATASET)
            .toString();
    Dataset datasetWithoutTtl = mock(Dataset.class);
    doReturn(null).when(datasetWithoutTtl).getDefaultTableLifetime();
    doReturn(datasetWithoutTtl).when(bigquery).getDataset(eq(DatasetId.of(SCRATCH_DATASET)));
    setupMockLargeResultJobQuery(StatementType.SELECT, null);
    doThrow(
            new BigQueryException(
                403, "Access Denied", new BigQueryError("accessDenied", "global", "Access Denied")))
        .when(bigquery)
        .update(any(TableInfo.class));

    try (BigQueryConnection conn = createConnectionWithMockedBigQuery(url)) {
      try (Statement stmt = conn.createStatement();
          ResultSet rs1 = stmt.executeQuery("SELECT 1")) {
        assertNotNull(rs1);
      }
      assertTrue(conn.getLargeResultDestinations().isTempTableUpdateForbidden());

      // Second query on the same connection skips tables.update.
      try (Statement stmt = conn.createStatement();
          ResultSet rs2 = stmt.executeQuery("SELECT 2")) {
        assertNotNull(rs2);
      }
      verify(bigquery, times(1)).update(any(TableInfo.class));

      // Pooled connection reset clears the memoized 403 flag.
      conn.resetForReuse();
      assertFalse(conn.getLargeResultDestinations().isTempTableUpdateForbidden());

      try (Statement stmt = conn.createStatement();
          ResultSet rs3 = stmt.executeQuery("SELECT 3")) {
        assertNotNull(rs3);
      }
      verify(bigquery, times(2)).update(any(TableInfo.class));
    }
  }

  private static Stream<Arguments> nonAccessDeniedTableUpdateErrors() {
    return Stream.of(
        Arguments.of(
            "http_503_backend_error",
            new BigQueryException(
                503, "Backend error", new BigQueryError("backendError", "global", "Backend"))),
        Arguments.of(
            "http_403_rate_limit_exceeded",
            new BigQueryException(
                403,
                "Rate Limit Exceeded",
                new BigQueryError("rateLimitExceeded", "usageLimits", "Rate limit"))));
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("nonAccessDeniedTableUpdateErrors")
  public void testLargeResultDataset_nonAccessDeniedUpdateFailureDoesNotPoisonConnection(
      String caseName, BigQueryException updateError) throws Exception {
    String url =
        BigQueryJdbcBaseTest.getUriOAuthServiceAccount()
            .append("ProjectId", PROJECT)
            .append("LargeResultDataset", SCRATCH_DATASET)
            .toString();
    Dataset datasetWithoutTtl = mock(Dataset.class);
    doReturn(null).when(datasetWithoutTtl).getDefaultTableLifetime();
    doReturn(datasetWithoutTtl).when(bigquery).getDataset(eq(DatasetId.of(SCRATCH_DATASET)));
    setupMockLargeResultJobQuery(StatementType.SELECT, null);
    doThrow(updateError).when(bigquery).update(any(TableInfo.class));

    try (BigQueryConnection conn = createConnectionWithMockedBigQuery(url);
        Statement stmt = conn.createStatement()) {
      try (ResultSet rs1 = stmt.executeQuery("SELECT 1")) {
        assertNotNull(rs1);
      }
      try (ResultSet rs2 = stmt.executeQuery("SELECT 2")) {
        assertNotNull(rs2);
      }
      assertFalse(conn.getLargeResultDestinations().isTempTableUpdateForbidden());
    }
    verify(bigquery, times(2)).update(any(TableInfo.class));
  }

  @Test
  public void testLargeResultDataset_deletesTempTableOnceAfterCancellingWorkerOnJsonAndArrowClose()
      throws Exception {
    configureLargeResults(
        SCRATCH_DATASET, null, DEFAULT_DATASET_EXPIRATION_MS, DEFAULT_DATASET_EXPIRATION_MS);

    // 1. JSON ResultSet: background page worker cancelled before tables.delete; double-close and
    // Statement.close() delete at most once.
    setupMockLargeResultJobQuery(StatementType.SELECT, null);
    BigQueryStatement jsonStmtSpy = Mockito.spy(new BigQueryStatement(bigQueryConnection));
    Future<?> jsonWorker = mock(Future.class);
    doReturn(jsonWorker).when(jsonStmtSpy).runNextPageTaskAsync(any(), any(), any(), any(), any());

    try (BigQueryStatement stmt = jsonStmtSpy) {
      ResultSet rs = stmt.executeQuery("SELECT 1");
      ArgumentCaptor<QueryJobConfiguration> configCaptor =
          ArgumentCaptor.forClass(QueryJobConfiguration.class);
      verify(bigquery).queryWithTimeout(configCaptor.capture(), any(), any());
      TableId jsonTempTable = configCaptor.getValue().getDestinationTable();

      verify(bigquery, never()).delete(any(TableId.class));
      rs.close();
      rs.close();
      stmt.close();

      InOrder jsonOrder = Mockito.inOrder(jsonWorker, bigquery);
      jsonOrder.verify(jsonWorker).cancel(true);
      jsonOrder.verify(bigquery, times(1)).delete(eq(jsonTempTable));
    }

    // 2. Arrow ResultSet: Storage Read API worker cancelled before tables.delete.
    Mockito.clearInvocations(bigquery);
    doReturn(true).when(bigQueryConnection).isEnableHighThroughputAPI();
    doReturn(100).when(bigQueryConnection).getHighThroughputMinTableSize();
    doReturn(2).when(bigQueryConnection).getHighThroughputActivationRatio();
    doReturn(storageReadClient).when(bigQueryConnection).getBigQueryReadClient();

    Job arrowJob = setupMockLargeResultJobQuery(StatementType.SELECT, null);
    TableResult arrowTableResult = arrowJob.getQueryResults(QueryResultsOption.pageSize(1000L));
    doReturn(Schema.of(fieldList)).when(arrowTableResult).getSchema();
    doReturn(2000L).when(arrowTableResult).getTotalRows();
    doReturn(500L).when(arrowTableResult).getRowsInPage();
    doReturn(true).when(arrowTableResult).hasNextPage();

    BigQueryStatement arrowStmtSpy = Mockito.spy(new BigQueryStatement(bigQueryConnection));
    Future<?> arrowWorker = mock(Future.class);
    ReadSession readSession =
        ReadSession.newBuilder()
            .setName("session-1")
            .setArrowSchema(arrowSchema)
            .addStreams(ReadStream.newBuilder().setName("stream-1"))
            .build();
    doReturn(TABLE_ID).when(arrowStmtSpy).getDestinationTable(any());
    doReturn(readSession).when(arrowStmtSpy).getReadSession(any(CreateReadSessionRequest.class));
    doReturn(arrowWorker).when(arrowStmtSpy).populateArrowBufferedQueue(any(), any(), any());

    try (BigQueryStatement stmt = arrowStmtSpy) {
      ResultSet rs = stmt.executeQuery("SELECT 2");
      ArgumentCaptor<QueryJobConfiguration> configCaptor =
          ArgumentCaptor.forClass(QueryJobConfiguration.class);
      verify(bigquery).queryWithTimeout(configCaptor.capture(), any(), any());
      TableId arrowTempTable = configCaptor.getValue().getDestinationTable();

      verify(bigquery, never()).delete(any(TableId.class));
      rs.close();
      rs.close();

      InOrder arrowOrder = Mockito.inOrder(arrowWorker, bigquery);
      arrowOrder.verify(arrowWorker).cancel(true);
      arrowOrder.verify(bigquery, times(1)).delete(eq(arrowTempTable));
    }
  }

  @Test
  public void
      testLargeResultDataset_deletesTempTableOnReExecutionCloseOnCompletionNonSingularAndBatch()
          throws Exception {
    String url =
        BigQueryJdbcBaseTest.getUriOAuthServiceAccount()
            .append("ProjectId", PROJECT)
            .append("LargeResultDataset", SCRATCH_DATASET)
            .toString();
    Dataset datasetWithTtl = mock(Dataset.class);
    doReturn(DEFAULT_DATASET_EXPIRATION_MS).when(datasetWithTtl).getDefaultTableLifetime();
    doReturn(datasetWithTtl).when(bigquery).getDataset(eq(DatasetId.of(SCRATCH_DATASET)));
    setupMockLargeResultJobQuery(StatementType.SELECT, null);

    try (BigQueryConnection conn = createConnectionWithMockedBigQuery(url)) {
      // 1. Re-execution deletes prior ResultSet's temp table; closeOnCompletion deletes second
      // temp table once and closes the statement.
      Statement stmt = conn.createStatement();
      ResultSet rs1 = stmt.executeQuery("SELECT 1");
      ArgumentCaptor<QueryJobConfiguration> configCaptor =
          ArgumentCaptor.forClass(QueryJobConfiguration.class);
      verify(bigquery, times(1)).queryWithTimeout(configCaptor.capture(), any(), any());
      TableId table1 = configCaptor.getValue().getDestinationTable();
      verify(bigquery, never()).delete(any(TableId.class));

      ResultSet rs2 = stmt.executeQuery("SELECT 2");
      assertTrue(rs1.isClosed());
      verify(bigquery, times(1)).delete(eq(table1));

      verify(bigquery, times(2)).queryWithTimeout(configCaptor.capture(), any(), any());
      TableId table2 = configCaptor.getAllValues().get(1).getDestinationTable();

      stmt.closeOnCompletion();
      rs2.close();
      assertTrue(stmt.isClosed());
      verify(bigquery, times(1)).delete(eq(table2));

      // 2. Non-singular DML executeQuery deletes its generated temp table on unwind.
      Mockito.clearInvocations(bigquery);
      setupMockLargeResultJobQuery(StatementType.INSERT, 1L);
      try (Statement dmlStmt = conn.createStatement()) {
        assertThrows(
            BigQueryJdbcException.class, () -> dmlStmt.executeQuery("INSERT INTO t VALUES (1)"));
      }
      ArgumentCaptor<QueryJobConfiguration> dmlConfigCaptor =
          ArgumentCaptor.forClass(QueryJobConfiguration.class);
      verify(bigquery).queryWithTimeout(dmlConfigCaptor.capture(), any(), any());
      verify(bigquery, times(1)).delete(eq(dmlConfigCaptor.getValue().getDestinationTable()));

      // 3. PreparedStatement.executeBatch() closes prior ResultSet and deletes its temp table.
      Mockito.clearInvocations(bigquery);
      setupMockLargeResultJobQuery(StatementType.SELECT, null);
      try (PreparedStatement ps = conn.prepareStatement("SELECT 1")) {
        ResultSet psRs = ps.executeQuery();
        ArgumentCaptor<QueryJobConfiguration> psConfigCaptor =
            ArgumentCaptor.forClass(QueryJobConfiguration.class);
        verify(bigquery).queryWithTimeout(psConfigCaptor.capture(), any(), any());
        TableId psTempTable = psConfigCaptor.getValue().getDestinationTable();
        verify(bigquery, never()).delete(any(TableId.class));

        ps.executeBatch();
        assertTrue(psRs.isClosed());
        verify(bigquery, times(1)).delete(eq(psTempTable));
      }
    }
  }

  @ParameterizedTest
  @ValueSource(booleans = {true, false})
  public void testLargeResultDataset_concurrentAbortDeletesOnUnwindWithExpirationFallback(
      boolean closeStatement) throws Exception {
    String url =
        BigQueryJdbcBaseTest.getUriOAuthServiceAccount()
            .append("ProjectId", PROJECT)
            .append("LargeResultDataset", SCRATCH_DATASET)
            .toString();
    Dataset datasetWithoutTtl = mock(Dataset.class);
    doReturn(null).when(datasetWithoutTtl).getDefaultTableLifetime();
    doReturn(datasetWithoutTtl).when(bigquery).getDataset(eq(DatasetId.of(SCRATCH_DATASET)));

    Job jobMock = setupMockLargeResultJobQuery(StatementType.SELECT, null);
    TableResult completedResult = mock(TableResult.class);
    doReturn(Schema.of()).when(completedResult).getSchema();
    doReturn(StatementType.SELECT).when(completedResult).getStatementType();

    CountDownLatch enteredGetQueryResults = new CountDownLatch(1);
    CountDownLatch allowReturn = new CountDownLatch(1);
    Mockito.when(jobMock.getQueryResults(any(QueryResultsOption.class)))
        .thenAnswer(
            invocation -> {
              enteredGetQueryResults.countDown();
              assertTrue(allowReturn.await(5, TimeUnit.SECONDS));
              return completedResult;
            });
    doThrow(
            new BigQueryException(
                403, "Delete denied", new BigQueryError("accessDenied", "global", "Denied")))
        .when(bigquery)
        .delete(any(TableId.class));

    ExecutorService callerPool = Executors.newSingleThreadExecutor();
    try (BigQueryConnection conn = createConnectionWithMockedBigQuery(url);
        Statement stmt = conn.createStatement()) {
      Future<ResultSet> queryFuture = callerPool.submit(() -> stmt.executeQuery("SELECT 1"));
      assertTrue(enteredGetQueryResults.await(5, TimeUnit.SECONDS));

      if (closeStatement) {
        stmt.close();
      } else {
        stmt.cancel();
      }
      // Must not delete temp table prematurely while getQueryResults is still running.
      verify(bigquery, never()).delete(any(TableId.class));

      allowReturn.countDown();
      ExecutionException execEx =
          assertThrows(ExecutionException.class, () -> queryFuture.get(5, TimeUnit.SECONDS));
      assertThat(execEx.getCause()).isInstanceOf(BigQueryJdbcException.class);

      ArgumentCaptor<QueryJobConfiguration> configCaptor =
          ArgumentCaptor.forClass(QueryJobConfiguration.class);
      verify(bigquery).queryWithTimeout(configCaptor.capture(), any(), any());
      TableId tempTable = configCaptor.getValue().getDestinationTable();
      verify(bigquery, times(1)).delete(eq(tempTable));
      assertTrue(conn.getLargeResultDestinations().isTempTableDeleteForbidden());

      // Delete failed with 403 on a no-TTL dataset before normal expiration ran -> fallback
      // applies per-table expiration once.
      ArgumentCaptor<TableInfo> updateCaptor = ArgumentCaptor.forClass(TableInfo.class);
      verify(bigquery, times(1)).update(updateCaptor.capture());
      assertEquals(tempTable, updateCaptor.getValue().getTableId());
      assertNotNull(updateCaptor.getValue().getExpirationTime());
    } finally {
      callerPool.shutdownNow();
    }
  }

  @Test
  public void testLargeResultDataset_memoizes403OnDeleteAndResetsForReuse() throws Exception {
    String url =
        BigQueryJdbcBaseTest.getUriOAuthServiceAccount()
            .append("ProjectId", PROJECT)
            .append("LargeResultDataset", SCRATCH_DATASET)
            .toString();
    Dataset datasetWithTtl = mock(Dataset.class);
    doReturn(DEFAULT_DATASET_EXPIRATION_MS).when(datasetWithTtl).getDefaultTableLifetime();
    doReturn(datasetWithTtl).when(bigquery).getDataset(eq(DatasetId.of(SCRATCH_DATASET)));
    setupMockLargeResultJobQuery(StatementType.SELECT, null);
    doThrow(
            new BigQueryException(
                403, "Delete denied", new BigQueryError("accessDenied", "global", "Denied")))
        .when(bigquery)
        .delete(any(TableId.class));

    try (BigQueryConnection conn = createConnectionWithMockedBigQuery(url)) {
      try (Statement stmt = conn.createStatement();
          ResultSet rs1 = stmt.executeQuery("SELECT 1")) {
        assertNotNull(rs1);
      }
      assertTrue(conn.getLargeResultDestinations().isTempTableDeleteForbidden());

      try (Statement stmt = conn.createStatement();
          ResultSet rs2 = stmt.executeQuery("SELECT 2")) {
        assertNotNull(rs2);
      }
      verify(bigquery, times(1)).delete(any(TableId.class));

      conn.resetForReuse();
      assertFalse(conn.getLargeResultDestinations().isTempTableDeleteForbidden());

      try (Statement stmt = conn.createStatement();
          ResultSet rs3 = stmt.executeQuery("SELECT 3")) {
        assertNotNull(rs3);
      }
      verify(bigquery, times(2)).delete(any(TableId.class));
    }
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("nonAccessDeniedTableUpdateErrors")
  public void testLargeResultDataset_nonAccessDeniedDeleteFailureDoesNotPoisonOrRetry(
      String caseName, BigQueryException deleteError) throws Exception {
    String url =
        BigQueryJdbcBaseTest.getUriOAuthServiceAccount()
            .append("ProjectId", PROJECT)
            .append("LargeResultDataset", SCRATCH_DATASET)
            .toString();
    Dataset datasetWithTtl = mock(Dataset.class);
    doReturn(DEFAULT_DATASET_EXPIRATION_MS).when(datasetWithTtl).getDefaultTableLifetime();
    doReturn(datasetWithTtl).when(bigquery).getDataset(eq(DatasetId.of(SCRATCH_DATASET)));
    setupMockLargeResultJobQuery(StatementType.SELECT, null);
    doThrow(deleteError).when(bigquery).delete(any(TableId.class));

    try (BigQueryConnection conn = createConnectionWithMockedBigQuery(url);
        Statement stmt = conn.createStatement()) {
      try (ResultSet rs1 = stmt.executeQuery("SELECT 1")) {
        assertNotNull(rs1);
      }
      try (ResultSet rs2 = stmt.executeQuery("SELECT 2")) {
        assertNotNull(rs2);
      }
      assertFalse(conn.getLargeResultDestinations().isTempTableDeleteForbidden());
    }
    ArgumentCaptor<QueryJobConfiguration> configCaptor =
        ArgumentCaptor.forClass(QueryJobConfiguration.class);
    verify(bigquery, times(2)).queryWithTimeout(configCaptor.capture(), any(), any());
    TableId table1 = configCaptor.getAllValues().get(0).getDestinationTable();
    TableId table2 = configCaptor.getAllValues().get(1).getDestinationTable();
    verify(bigquery, times(1)).delete(eq(table1));
    verify(bigquery, times(1)).delete(eq(table2));
  }

  @Test
  public void testLargeResultDataset_asyncCleanupDoesNotBlockCloseOrResetAndBindsMdc()
      throws Exception {
    String url =
        BigQueryJdbcBaseTest.getUriOAuthServiceAccount()
            .append("ProjectId", PROJECT)
            .append("LargeResultDataset", SCRATCH_DATASET)
            .toString();
    Dataset datasetWithTtl = mock(Dataset.class);
    doReturn(DEFAULT_DATASET_EXPIRATION_MS).when(datasetWithTtl).getDefaultTableLifetime();
    doReturn(datasetWithTtl).when(bigquery).getDataset(eq(DatasetId.of(SCRATCH_DATASET)));
    setupMockLargeResultJobQuery(StatementType.SELECT, null);

    CountDownLatch deleteStarted = new CountDownLatch(1);
    CountDownLatch allowDeleteFinish = new CountDownLatch(1);
    CountDownLatch deleteFinished = new CountDownLatch(1);
    AtomicBoolean ranOnDaemonThread = new AtomicBoolean(false);
    AtomicReference<String> cleanupThreadName = new AtomicReference<>();
    AtomicReference<String> capturedMdcConnectionId = new AtomicReference<>();
    AtomicReference<TableId> deletedTableId = new AtomicReference<>();

    Mockito.doAnswer(
            invocation -> {
              deletedTableId.set(invocation.getArgument(0));
              ranOnDaemonThread.set(Thread.currentThread().isDaemon());
              cleanupThreadName.set(Thread.currentThread().getName());
              capturedMdcConnectionId.set(BigQueryJdbcMdc.getConnectionId());
              deleteStarted.countDown();
              try {
                assertTrue(allowDeleteFinish.await(5, TimeUnit.SECONDS));
              } finally {
                deleteFinished.countDown();
              }
              return true;
            })
        .when(bigquery)
        .delete(any(TableId.class));

    // Use the default real BigQueryConnection constructor backed by CLEANUP_EXECUTOR.
    BigQueryConnection conn = new BigQueryConnection(url);
    conn.bigQuery = this.bigquery;
    String expectedConnectionId = conn.getConnectionId();
    TableId expectedTableId;
    try {
      Statement stmt = conn.createStatement();
      ResultSet rs = stmt.executeQuery("SELECT 1");
      ArgumentCaptor<QueryJobConfiguration> configCaptor =
          ArgumentCaptor.forClass(QueryJobConfiguration.class);
      verify(bigquery).queryWithTimeout(configCaptor.capture(), any(), any());
      expectedTableId = configCaptor.getValue().getDestinationTable();

      // rs.close(), conn.resetForReuse(), and conn.close() must all return without waiting for
      // the blocked background tables.delete RPC.
      rs.close();
      assertTrue(deleteStarted.await(5, TimeUnit.SECONDS));
      conn.resetForReuse();
      conn.close();
      assertEquals(1L, allowDeleteFinish.getCount());
    } finally {
      allowDeleteFinish.countDown();
    }

    assertTrue(deleteFinished.await(5, TimeUnit.SECONDS));
    assertEquals(expectedTableId, deletedTableId.get());
    assertTrue(ranOnDaemonThread.get());
    assertThat(cleanupThreadName.get()).startsWith("bq-jdbc-temp-table-cleanup-");
    assertEquals(expectedConnectionId, capturedMdcConnectionId.get());
  }
}

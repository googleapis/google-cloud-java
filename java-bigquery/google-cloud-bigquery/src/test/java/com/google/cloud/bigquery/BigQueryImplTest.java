/*
 * Copyright 2015 Google LLC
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

package com.google.cloud.bigquery;

import static com.google.cloud.bigquery.BigQuery.JobField.STATISTICS;
import static com.google.cloud.bigquery.BigQuery.JobField.USER_EMAIL;
import static com.google.cloud.bigquery.BigQueryImpl.optionMap;
import static com.google.common.truth.Truth.assertThat;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.nullable;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.withSettings;

import com.google.api.client.googleapis.json.GoogleJsonError;
import com.google.api.client.googleapis.json.GoogleJsonResponseException;
import com.google.api.client.http.HttpHeaders;
import com.google.api.client.http.HttpResponseException;
import com.google.api.gax.paging.Page;
import com.google.api.gax.retrying.ResultRetryAlgorithm;
import com.google.api.gax.retrying.TimedAttemptSettings;
import com.google.api.gax.rpc.ServerStream;
import com.google.api.gax.rpc.ServerStreamingCallable;
import com.google.api.services.bigquery.model.ErrorProto;
import com.google.api.services.bigquery.model.GetQueryResultsResponse;
import com.google.api.services.bigquery.model.JobConfigurationQuery;
import com.google.api.services.bigquery.model.JobStatistics;
import com.google.api.services.bigquery.model.ProjectList;
import com.google.api.services.bigquery.model.ProjectReference;
import com.google.api.services.bigquery.model.QueryRequest;
import com.google.api.services.bigquery.model.SessionInfo;
import com.google.api.services.bigquery.model.TableCell;
import com.google.api.services.bigquery.model.TableDataInsertAllRequest;
import com.google.api.services.bigquery.model.TableDataInsertAllResponse;
import com.google.api.services.bigquery.model.TableDataList;
import com.google.api.services.bigquery.model.TableRow;
import com.google.cloud.Policy;
import com.google.cloud.RetryOption;
import com.google.cloud.ServiceOptions;
import com.google.cloud.Tuple;
import com.google.cloud.bigquery.BigQuery.DatasetOption;
import com.google.cloud.bigquery.BigQuery.JobOption;
import com.google.cloud.bigquery.BigQuery.QueryResultsOption;
import com.google.cloud.bigquery.InsertAllRequest.RowToInsert;
import com.google.cloud.bigquery.JobStatistics.QueryStatistics.StatementType;
import com.google.cloud.bigquery.spi.BigQueryRpcFactory;
import com.google.cloud.bigquery.spi.v2.BigQueryRpc;
import com.google.cloud.bigquery.spi.v2.HttpBigQueryRpc;
import com.google.cloud.bigquery.storage.v1.BigQueryReadClient;
import com.google.cloud.bigquery.storage.v1.CreateReadSessionRequest;
import com.google.cloud.bigquery.storage.v1.ReadRowsRequest;
import com.google.cloud.bigquery.storage.v1.ReadRowsResponse;
import com.google.cloud.bigquery.storage.v1.ReadSession;
import com.google.cloud.bigquery.storage.v1.ReadStream;
import com.google.common.base.Function;
import com.google.common.base.Supplier;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Iterables;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.io.BaseEncoding;
import com.google.protobuf.ByteString;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigInteger;
import java.net.ConnectException;
import java.net.UnknownHostException;
import java.nio.channels.Channels;
import java.time.Duration;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import org.apache.arrow.memory.BufferAllocator;
import org.apache.arrow.memory.RootAllocator;
import org.apache.arrow.vector.BigIntVector;
import org.apache.arrow.vector.VectorSchemaRoot;
import org.apache.arrow.vector.VectorUnloader;
import org.apache.arrow.vector.ipc.WriteChannel;
import org.apache.arrow.vector.ipc.message.ArrowRecordBatch;
import org.apache.arrow.vector.ipc.message.MessageSerializer;
import org.apache.arrow.vector.types.pojo.ArrowType;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class BigQueryImplTest {

  private static final String PROJECT = "project";
  private static final String LOCATION = "US";
  private static final String OTHER_PROJECT = "otherProject";
  private static final String DATASET = "dataset";
  private static final String TABLE = "table";
  private static final String MODEL = "model";
  private static final String OTHER_MODEL = "otherModel";
  private static final String JOB = "job";
  private static final String OTHER_TABLE = "otherTable";
  private static final String OTHER_DATASET = "otherDataset";
  private static final String ROUTINE = "routine";
  private static final RoutineId ROUTINE_ID = RoutineId.of(DATASET, ROUTINE);
  private static final String ETAG = "etag";
  private static final String ROUTINE_TYPE = "SCALAR_FUNCTION";
  private static final Long CREATION_TIME = 10L;
  private static final Long LAST_MODIFIED_TIME = 20L;
  private static final String LANGUAGE = "SQL";
  private static final String UPLOAD_ID = "uploadid";
  private static final int MIN_CHUNK_SIZE = 256 * 1024;
  private static final List<Acl> ACCESS_RULES =
      ImmutableList.of(
          Acl.of(Acl.Group.ofAllAuthenticatedUsers(), Acl.Role.READER),
          Acl.of(new Acl.View(TableId.of("dataset", "table")), Acl.Role.WRITER));
  private static final List<Acl> ACCESS_RULES_WITH_PROJECT =
      ImmutableList.of(
          Acl.of(Acl.Group.ofAllAuthenticatedUsers(), Acl.Role.READER),
          Acl.of(new Acl.View(TableId.of(PROJECT, "dataset", "table"))));
  private static final DatasetInfo DATASET_INFO =
      DatasetInfo.newBuilder(DATASET)
          .setAcl(ACCESS_RULES)
          .setDescription("description")
          .setLocation(LOCATION)
          .build();
  private static final DatasetInfo DATASET_INFO_WITH_PROJECT =
      DatasetInfo.newBuilder(PROJECT, DATASET)
          .setAcl(ACCESS_RULES_WITH_PROJECT)
          .setDescription("description")
          .setLocation(LOCATION)
          .build();
  private static final DatasetInfo OTHER_DATASET_INFO =
      DatasetInfo.newBuilder(PROJECT, OTHER_DATASET)
          .setAcl(ACCESS_RULES)
          .setDescription("other description")
          .setLocation(LOCATION)
          .build();
  private static final TableId TABLE_ID = TableId.of(DATASET, TABLE);
  private static final TableId OTHER_TABLE_ID = TableId.of(PROJECT, DATASET, OTHER_TABLE);
  private static final TableId TABLE_ID_WITH_PROJECT = TableId.of(PROJECT, DATASET, TABLE);
  private static final Field FIELD_SCHEMA1 =
      Field.newBuilder("BooleanField", LegacySQLTypeName.BOOLEAN)
          .setMode(Field.Mode.NULLABLE)
          .setDescription("FieldDescription1")
          .build();
  private static final Field FIELD_SCHEMA2 =
      Field.newBuilder("IntegerField", LegacySQLTypeName.INTEGER)
          .setMode(Field.Mode.NULLABLE)
          .setDescription("FieldDescription2")
          .build();
  private static final Schema TABLE_SCHEMA = Schema.of(FIELD_SCHEMA1, FIELD_SCHEMA2);
  private static final StandardTableDefinition TABLE_DEFINITION =
      StandardTableDefinition.of(TABLE_SCHEMA);
  private static final ModelTableDefinition MODEL_TABLE_DEFINITION =
      ModelTableDefinition.newBuilder().build();
  private static final Long EXPIRATION_MS = 86400000L;
  private static final Long TABLE_CREATION_TIME = 1546275600000L;
  private static final TimePartitioning TIME_PARTITIONING =
      TimePartitioning.of(TimePartitioning.Type.DAY, EXPIRATION_MS);
  private static final com.google.api.services.bigquery.model.TimePartitioning PB_TIMEPARTITIONING =
      new com.google.api.services.bigquery.model.TimePartitioning()
          .setType(null)
          .setField("timestampField");
  private static final TimePartitioning TIME_PARTITIONING_NULL_TYPE =
      TimePartitioning.fromPb(PB_TIMEPARTITIONING);
  private static final String SESSION_ID = "test-session-id";
  private static final SessionInfo PB_SESSION_INFO = new SessionInfo().setSessionId(SESSION_ID);
  private static final ImmutableMap<String, String> LABELS = ImmutableMap.of("key", "value");
  private static final StandardTableDefinition TABLE_DEFINITION_WITH_PARTITIONING =
      StandardTableDefinition.newBuilder()
          .setSchema(TABLE_SCHEMA)
          .setTimePartitioning(TIME_PARTITIONING)
          .build();
  private static final StandardTableDefinition TABLE_DEFINITION_WITH_PARTITIONING_NULL_TYPE =
      StandardTableDefinition.newBuilder()
          .setSchema(TABLE_SCHEMA)
          .setTimePartitioning(TIME_PARTITIONING_NULL_TYPE)
          .build();
  private static final RangePartitioning.Range RANGE =
      RangePartitioning.Range.newBuilder().setStart(1L).setInterval(2L).setEnd(10L).build();
  private static final RangePartitioning RANGE_PARTITIONING =
      RangePartitioning.newBuilder().setField("IntegerField").setRange(RANGE).build();
  private static final StandardTableDefinition TABLE_DEFINITION_WITH_RANGE_PARTITIONING =
      StandardTableDefinition.newBuilder()
          .setSchema(TABLE_SCHEMA)
          .setRangePartitioning(RANGE_PARTITIONING)
          .build();
  private static final TableInfo TABLE_INFO_RANGE_PARTITIONING =
      TableInfo.of(TABLE_ID, TABLE_DEFINITION_WITH_RANGE_PARTITIONING);
  private static final TableInfo TABLE_INFO = TableInfo.of(TABLE_ID, TABLE_DEFINITION);
  private static final TableInfo OTHER_TABLE_INFO = TableInfo.of(OTHER_TABLE_ID, TABLE_DEFINITION);
  private static final TableInfo OTHER_TABLE_WITH_LABELS_INFO =
      TableInfo.newBuilder(OTHER_TABLE_ID, TABLE_DEFINITION).setLabels(LABELS).build();
  private static final TableInfo TABLE_INFO_WITH_PROJECT =
      TableInfo.of(TABLE_ID_WITH_PROJECT, TABLE_DEFINITION);
  private static final TableInfo MODEL_TABLE_INFO_WITH_PROJECT =
      TableInfo.of(TABLE_ID_WITH_PROJECT, MODEL_TABLE_DEFINITION);
  private static final TableInfo TABLE_INFO_WITH_PARTITIONS =
      TableInfo.newBuilder(TABLE_ID, TABLE_DEFINITION_WITH_PARTITIONING)
          .setCreationTime(TABLE_CREATION_TIME)
          .build();
  private static final TableInfo TABLE_INFO_WITH_PARTITIONS_NULL_TYPE =
      TableInfo.newBuilder(TABLE_ID, TABLE_DEFINITION_WITH_PARTITIONING_NULL_TYPE)
          .setCreationTime(TABLE_CREATION_TIME)
          .build();
  private static final ModelId OTHER_MODEL_ID = ModelId.of(DATASET, OTHER_MODEL);
  private static final ModelId MODEL_ID_WITH_PROJECT = ModelId.of(PROJECT, DATASET, MODEL);

  private static final ModelInfo OTHER_MODEL_INFO = ModelInfo.of(OTHER_MODEL_ID);
  private static final ModelInfo MODEL_INFO_WITH_PROJECT = ModelInfo.of(MODEL_ID_WITH_PROJECT);

  private static final LoadJobConfiguration LOAD_JOB_CONFIGURATION_WITH_PROJECT =
      LoadJobConfiguration.of(TABLE_ID_WITH_PROJECT, "URI");
  private static final JobInfo COMPLETE_LOAD_JOB =
      JobInfo.of(JobId.of(PROJECT, JOB), LOAD_JOB_CONFIGURATION_WITH_PROJECT);
  private static final CopyJobConfiguration COPY_JOB_CONFIGURATION =
      CopyJobConfiguration.of(TABLE_ID, ImmutableList.of(TABLE_ID, TABLE_ID));
  private static final CopyJobConfiguration COPY_JOB_CONFIGURATION_WITH_PROJECT =
      CopyJobConfiguration.of(
          TABLE_ID_WITH_PROJECT, ImmutableList.of(TABLE_ID_WITH_PROJECT, TABLE_ID_WITH_PROJECT));
  private static final JobInfo COPY_JOB = JobInfo.of(COPY_JOB_CONFIGURATION);
  private static final JobInfo COMPLETE_COPY_JOB =
      JobInfo.of(JobId.of(PROJECT, JOB), COPY_JOB_CONFIGURATION_WITH_PROJECT);
  private static final QueryJobConfiguration QUERY_JOB_CONFIGURATION =
      QueryJobConfiguration.newBuilder("SQL")
          .setDefaultDataset(DatasetId.of(DATASET))
          .setDestinationTable(TABLE_ID)
          .build();
  private static final QueryJobConfiguration QUERY_JOB_CONFIGURATION_WITH_PROJECT =
      QueryJobConfiguration.newBuilder("SQL")
          .setDefaultDataset(DatasetId.of(PROJECT, DATASET))
          .setDestinationTable(TABLE_ID_WITH_PROJECT)
          .build();
  private static final JobInfo COMPLETE_QUERY_JOB =
      JobInfo.of(JobId.of(PROJECT, JOB), QUERY_JOB_CONFIGURATION_WITH_PROJECT);
  private static final TableCell BOOLEAN_FIELD = new TableCell().setV("false");
  private static final TableCell INTEGER_FIELD = new TableCell().setV("1");
  private static final TableRow TABLE_ROW =
      new TableRow().setF(ImmutableList.of(BOOLEAN_FIELD, INTEGER_FIELD));

  private static final QueryJobConfiguration QUERY_JOB_CONFIGURATION_FOR_QUERY =
      QueryJobConfiguration.newBuilder("SQL")
          .setDefaultDataset(DatasetId.of(PROJECT, DATASET))
          .setUseQueryCache(false)
          .build();
  private static final QueryJobConfiguration QUERY_JOB_CONFIGURATION_WITH_TIMEOUT =
      QueryJobConfiguration.newBuilder("SQL")
          .setDefaultDataset(DatasetId.of(PROJECT, DATASET))
          .setUseQueryCache(false)
          .setJobTimeoutMs(1000L)
          .build();
  private static final QueryJobConfiguration QUERY_JOB_CONFIGURATION_FOR_DMLQUERY =
      QueryJobConfiguration.newBuilder("DML")
          .setDefaultDataset(DatasetId.of(PROJECT, DATASET))
          .setUseQueryCache(false)
          .build();
  private static final QueryJobConfiguration QUERY_JOB_CONFIGURATION_FOR_DDLQUERY =
      QueryJobConfiguration.newBuilder("DDL")
          .setDefaultDataset(DatasetId.of(PROJECT, DATASET))
          .setUseQueryCache(false)
          .build();
  private static final JobInfo JOB_INFO =
      JobInfo.newBuilder(QUERY_JOB_CONFIGURATION_FOR_QUERY)
          .setJobId(JobId.of(PROJECT, JOB))
          .build();
  private static final String CURSOR = "cursor";
  private static final TableCell CELL_PB1 = new TableCell().setV("Value1");
  private static final TableCell CELL_PB2 = new TableCell().setV("Value2");
  private static final ImmutableList<FieldValueList> TABLE_DATA =
      ImmutableList.of(
          FieldValueList.of(ImmutableList.of(FieldValue.fromPb(CELL_PB1))),
          FieldValueList.of(ImmutableList.of(FieldValue.fromPb(CELL_PB2))));
  private static final TableDataList TABLE_DATA_PB =
      new TableDataList()
          .setPageToken(CURSOR)
          .setTotalRows(3L)
          .setRows(
              ImmutableList.of(
                  new TableRow().setF(ImmutableList.of(new TableCell().setV("Value1"))),
                  new TableRow().setF(ImmutableList.of(new TableCell().setV("Value2")))));

  // Empty BigQueryRpc options
  private static final Map<BigQueryRpc.Option, ?> EMPTY_RPC_OPTIONS = ImmutableMap.of();

  // Dataset options
  private static final BigQuery.DatasetOption DATASET_OPTION_FIELDS =
      BigQuery.DatasetOption.fields(BigQuery.DatasetField.ACCESS, BigQuery.DatasetField.ETAG);

  // Dataset list options
  private static final BigQuery.DatasetListOption DATASET_LIST_ALL =
      BigQuery.DatasetListOption.all();
  private static final BigQuery.DatasetListOption DATASET_LIST_PAGE_TOKEN =
      BigQuery.DatasetListOption.pageToken(CURSOR);
  private static final BigQuery.DatasetListOption DATASET_LIST_PAGE_SIZE =
      BigQuery.DatasetListOption.pageSize(42L);
  private static final Map<BigQueryRpc.Option, ?> DATASET_LIST_OPTIONS =
      ImmutableMap.of(
          BigQueryRpc.Option.ALL_DATASETS,
          true,
          BigQueryRpc.Option.PAGE_TOKEN,
          CURSOR,
          BigQueryRpc.Option.MAX_RESULTS,
          42L);

  // Dataset delete options
  private static final BigQuery.DatasetDeleteOption DATASET_DELETE_CONTENTS =
      BigQuery.DatasetDeleteOption.deleteContents();
  private static final Map<BigQueryRpc.Option, ?> DATASET_DELETE_OPTIONS =
      ImmutableMap.of(BigQueryRpc.Option.DELETE_CONTENTS, true);

  // Table options
  private static final BigQuery.TableOption TABLE_OPTION_FIELDS =
      BigQuery.TableOption.fields(BigQuery.TableField.SCHEMA, BigQuery.TableField.ETAG);

  // Table list partitions
  private static final Field PROJECT_ID_FIELD =
      Field.newBuilder("project_id", LegacySQLTypeName.STRING).setMode(Field.Mode.NULLABLE).build();
  private static final Field DATASET_ID_FIELD =
      Field.newBuilder("dataset_id", LegacySQLTypeName.STRING).setMode(Field.Mode.NULLABLE).build();
  private static final Field TABLE_ID_FIELD =
      Field.newBuilder("table_id", LegacySQLTypeName.STRING).setMode(Field.Mode.NULLABLE).build();
  private static final Field PARTITION_ID_FIELD =
      Field.newBuilder("partition_id", LegacySQLTypeName.STRING)
          .setMode(Field.Mode.NULLABLE)
          .build();
  private static final Field CREATION_TIME_FIELD =
      Field.newBuilder("creation_time", LegacySQLTypeName.INTEGER)
          .setMode(Field.Mode.NULLABLE)
          .build();
  private static final Field CREATION_TIMESTAMP_FIELD =
      Field.newBuilder("creation_timestamp", LegacySQLTypeName.TIMESTAMP)
          .setMode(Field.Mode.NULLABLE)
          .build();
  private static final Field LAST_MODIFIED_FIELD =
      Field.newBuilder("last_modified_time", LegacySQLTypeName.INTEGER)
          .setMode(Field.Mode.NULLABLE)
          .build();
  private static final Field LAST_MODIFIED_TIMESTAMP_FIELD =
      Field.newBuilder("last_modified_timestamp", LegacySQLTypeName.TIMESTAMP)
          .setMode(Field.Mode.NULLABLE)
          .build();
  private static final Schema SCHEMA_PARTITIONS =
      Schema.of(
          PROJECT_ID_FIELD,
          DATASET_ID_FIELD,
          TABLE_ID_FIELD,
          PARTITION_ID_FIELD,
          CREATION_TIME_FIELD,
          CREATION_TIMESTAMP_FIELD,
          LAST_MODIFIED_FIELD,
          LAST_MODIFIED_TIMESTAMP_FIELD);
  private static final TableDefinition TABLE_DEFINITION_PARTITIONS =
      StandardTableDefinition.newBuilder()
          .setSchema(SCHEMA_PARTITIONS)
          .setNumBytes(0L)
          .setNumLongTermBytes(0L)
          .setNumRows(3L)
          .setLocation("unknown")
          .build();
  private static final TableInfo TABLE_INFO_PARTITIONS =
      TableInfo.newBuilder(TABLE_ID, TABLE_DEFINITION_PARTITIONS)
          .setEtag("ETAG")
          .setCreationTime(1553689573240L)
          .setLastModifiedTime(1553841163438L)
          .setNumBytes(0L)
          .setNumLongTermBytes(0L)
          .setNumRows(BigInteger.valueOf(3L))
          .build();
  private static final TableCell TABLE_CELL1_PROJECT_ID = new TableCell().setV(PROJECT);
  private static final TableCell TABLE_CELL1_DATASET_ID = new TableCell().setV(DATASET);
  private static final TableCell TABLE_CELL1_TABLE_ID = new TableCell().setV(TABLE);
  private static final TableCell TABLE_CELL1_PARTITION_ID = new TableCell().setV("20190327");
  private static final TableCell TABLE_CELL1_CREATION_TIME = new TableCell().setV("1553694932498");
  private static final TableCell TABLE_CELL1_CREATION_TIMESTAMP =
      new TableCell().setV("1553694932.498");
  private static final TableCell TABLE_CELL1_LAST_MODIFIED_TIME =
      new TableCell().setV("1553694932989");
  private static final TableCell TABLE_CELL1_LAST_MODIFIED_TIMESTAMP =
      new TableCell().setV("1553694932.989");

  private static final TableCell TABLE_CELL2_PARTITION_ID = new TableCell().setV("20190328");
  private static final TableCell TABLE_CELL2_CREATION_TIME = new TableCell().setV("1553754224760");
  private static final TableCell TABLE_CELL2_CREATION_TIMESTAMP =
      new TableCell().setV("1553754224.76");
  private static final TableCell TABLE_CELL2_LAST_MODIFIED_TIME =
      new TableCell().setV("1553754225587");
  private static final TableCell TABLE_CELL2_LAST_MODIFIED_TIMESTAMP =
      new TableCell().setV("1553754225.587");

  private static final TableCell TABLE_CELL3_PARTITION_ID = new TableCell().setV("20190329");
  private static final TableCell TABLE_CELL3_CREATION_TIME = new TableCell().setV("1553841162879");
  private static final TableCell TABLE_CELL3_CREATION_TIMESTAMP =
      new TableCell().setV("1553841162.879");
  private static final TableCell TABLE_CELL3_LAST_MODIFIED_TIME =
      new TableCell().setV("1553841163438");
  private static final TableCell TABLE_CELL3_LAST_MODIFIED_TIMESTAMP =
      new TableCell().setV("1553841163.438");

  private static final TableDataList TABLE_DATA_WITH_PARTITIONS =
      new TableDataList()
          .setTotalRows(3L)
          .setRows(
              ImmutableList.of(
                  new TableRow()
                      .setF(
                          ImmutableList.of(
                              TABLE_CELL1_PROJECT_ID,
                              TABLE_CELL1_DATASET_ID,
                              TABLE_CELL1_TABLE_ID,
                              TABLE_CELL1_PARTITION_ID,
                              TABLE_CELL1_CREATION_TIME,
                              TABLE_CELL1_CREATION_TIMESTAMP,
                              TABLE_CELL1_LAST_MODIFIED_TIME,
                              TABLE_CELL1_LAST_MODIFIED_TIMESTAMP)),
                  new TableRow()
                      .setF(
                          ImmutableList.of(
                              TABLE_CELL1_PROJECT_ID,
                              TABLE_CELL1_DATASET_ID,
                              TABLE_CELL1_TABLE_ID,
                              TABLE_CELL2_PARTITION_ID,
                              TABLE_CELL2_CREATION_TIME,
                              TABLE_CELL2_CREATION_TIMESTAMP,
                              TABLE_CELL2_LAST_MODIFIED_TIME,
                              TABLE_CELL2_LAST_MODIFIED_TIMESTAMP)),
                  new TableRow()
                      .setF(
                          ImmutableList.of(
                              TABLE_CELL1_PROJECT_ID,
                              TABLE_CELL1_DATASET_ID,
                              TABLE_CELL1_TABLE_ID,
                              TABLE_CELL3_PARTITION_ID,
                              TABLE_CELL3_CREATION_TIME,
                              TABLE_CELL3_CREATION_TIMESTAMP,
                              TABLE_CELL3_LAST_MODIFIED_TIME,
                              TABLE_CELL3_LAST_MODIFIED_TIMESTAMP))));
  // Table list options
  private static final BigQuery.TableListOption TABLE_LIST_PAGE_SIZE =
      BigQuery.TableListOption.pageSize(42L);
  private static final BigQuery.TableListOption TABLE_LIST_PAGE_TOKEN =
      BigQuery.TableListOption.pageToken(CURSOR);
  private static final Map<BigQueryRpc.Option, ?> TABLE_LIST_OPTIONS =
      ImmutableMap.of(BigQueryRpc.Option.MAX_RESULTS, 42L, BigQueryRpc.Option.PAGE_TOKEN, CURSOR);

  // TableData list options
  private static final BigQuery.TableDataListOption TABLE_DATA_LIST_PAGE_SIZE =
      BigQuery.TableDataListOption.pageSize(42L);
  private static final BigQuery.TableDataListOption TABLE_DATA_LIST_PAGE_TOKEN =
      BigQuery.TableDataListOption.pageToken(CURSOR);
  private static final BigQuery.TableDataListOption TABLE_DATA_LIST_START_INDEX =
      BigQuery.TableDataListOption.startIndex(0L);
  private static final Map<BigQueryRpc.Option, ?> TABLE_DATA_LIST_OPTIONS =
      ImmutableMap.of(
          BigQueryRpc.Option.MAX_RESULTS, 42L,
          BigQueryRpc.Option.PAGE_TOKEN, CURSOR,
          BigQueryRpc.Option.START_INDEX, 0L);

  // Job options
  private static final JobOption JOB_OPTION_FIELDS = JobOption.fields(USER_EMAIL);

  // Job list options
  private static final BigQuery.JobListOption JOB_LIST_OPTION_FIELD =
      BigQuery.JobListOption.fields(STATISTICS);
  private static final BigQuery.JobListOption JOB_LIST_ALL_USERS =
      BigQuery.JobListOption.allUsers();
  private static final BigQuery.JobListOption JOB_LIST_STATE_FILTER =
      BigQuery.JobListOption.stateFilter(JobStatus.State.DONE, JobStatus.State.PENDING);
  private static final BigQuery.JobListOption JOB_LIST_PAGE_TOKEN =
      BigQuery.JobListOption.pageToken(CURSOR);
  private static final BigQuery.JobListOption JOB_LIST_PAGE_SIZE =
      BigQuery.JobListOption.pageSize(42L);
  private static final Map<BigQueryRpc.Option, ?> JOB_LIST_OPTIONS =
      ImmutableMap.of(
          BigQueryRpc.Option.ALL_USERS,
          true,
          BigQueryRpc.Option.STATE_FILTER,
          ImmutableList.of("done", "pending"),
          BigQueryRpc.Option.PAGE_TOKEN,
          CURSOR,
          BigQueryRpc.Option.MAX_RESULTS,
          42L);

  // Query Results options
  private static final BigQuery.QueryResultsOption QUERY_RESULTS_OPTION_TIME =
      BigQuery.QueryResultsOption.maxWaitTime(42L);
  private static final BigQuery.QueryResultsOption QUERY_RESULTS_OPTION_INDEX =
      BigQuery.QueryResultsOption.startIndex(1024L);
  private static final BigQuery.QueryResultsOption QUERY_RESULTS_OPTION_PAGE_TOKEN =
      BigQuery.QueryResultsOption.pageToken(CURSOR);
  private static final BigQuery.QueryResultsOption QUERY_RESULTS_OPTION_PAGE_SIZE =
      BigQuery.QueryResultsOption.pageSize(0L);
  private static final Map<BigQueryRpc.Option, ?> QUERY_RESULTS_OPTIONS =
      ImmutableMap.of(
          BigQueryRpc.Option.TIMEOUT, 42L,
          BigQueryRpc.Option.START_INDEX, 1024L,
          BigQueryRpc.Option.PAGE_TOKEN, CURSOR,
          BigQueryRpc.Option.MAX_RESULTS, 0L);

  private static final RoutineArgument ARG_1 =
      RoutineArgument.newBuilder()
          .setDataType(StandardSQLDataType.newBuilder("STRING").build())
          .setName("arg1")
          .build();

  private static final List<RoutineArgument> ARGUMENT_LIST = ImmutableList.of(ARG_1);

  private static final StandardSQLDataType RETURN_TYPE =
      StandardSQLDataType.newBuilder("FLOAT64").build();

  private static final List<String> IMPORTED_LIBRARIES =
      ImmutableList.of("gs://foo", "gs://bar", "gs://baz");

  private static final String BODY = "body";

  private static final RoutineInfo ROUTINE_INFO =
      RoutineInfo.newBuilder(ROUTINE_ID)
          .setEtag(ETAG)
          .setRoutineType(ROUTINE_TYPE)
          .setCreationTime(CREATION_TIME)
          .setLastModifiedTime(LAST_MODIFIED_TIME)
          .setLanguage(LANGUAGE)
          .setArguments(ARGUMENT_LIST)
          .setReturnType(RETURN_TYPE)
          .setImportedLibraries(IMPORTED_LIBRARIES)
          .setBody(BODY)
          .build();
  private static final WriteChannelConfiguration LOAD_CONFIGURATION =
      WriteChannelConfiguration.newBuilder(TABLE_ID)
          .setCreateDisposition(JobInfo.CreateDisposition.CREATE_IF_NEEDED)
          .setWriteDisposition(JobInfo.WriteDisposition.WRITE_APPEND)
          .setFormatOptions(FormatOptions.json())
          .setIgnoreUnknownValues(true)
          .setMaxBadRecords(10)
          .build();

  private static final Policy SAMPLE_IAM_POLICY =
      Policy.newBuilder()
          .addIdentity(
              com.google.cloud.Role.of("roles/bigquery.dataViewer"),
              com.google.cloud.Identity.allUsers())
          .setEtag(ETAG)
          .setVersion(1)
          .build();
  private BigQueryOptions options;
  private BigQueryRpcFactory rpcFactoryMock;
  private HttpBigQueryRpc bigqueryRpcMock;
  private BigQuery bigquery;
  private static final String RATE_LIMIT_ERROR_MSG =
      "Job exceeded rate limits: Your table exceeded quota for table update operations. For more"
          + " information, see https://cloud.google.com/bigquery/docs/troubleshoot-quotas";

  @Captor private ArgumentCaptor<Map<BigQueryRpc.Option, Object>> capturedOptions;
  @Captor private ArgumentCaptor<com.google.api.services.bigquery.model.Job> jobCapture;
  @Captor private ArgumentCaptor<byte[]> capturedBuffer;

  @Captor
  private ArgumentCaptor<com.google.api.services.bigquery.model.QueryRequest> requestPbCapture;

  private TableDataWriteChannel writer;

  private BigQueryOptions createBigQueryOptionsForProject(
      String project, BigQueryRpcFactory rpcFactory) {
    return BigQueryOptions.newBuilder()
        .setProjectId(project)
        .setServiceRpcFactory(rpcFactory)
        .setRetrySettings(ServiceOptions.getNoRetrySettings())
        .build();
  }

  private BigQueryOptions createBigQueryOptionsForProjectWithLocation(
      String project, BigQueryRpcFactory rpcFactory) {
    return BigQueryOptions.newBuilder()
        .setProjectId(project)
        .setLocation(LOCATION)
        .setServiceRpcFactory(rpcFactory)
        .setRetrySettings(ServiceOptions.getNoRetrySettings())
        .build();
  }

  @BeforeEach
  void setUp() {
    rpcFactoryMock = mock(BigQueryRpcFactory.class);
    bigqueryRpcMock = mock(HttpBigQueryRpc.class);
    when(rpcFactoryMock.create(any(BigQueryOptions.class))).thenReturn(bigqueryRpcMock);
    options = createBigQueryOptionsForProject(PROJECT, rpcFactoryMock);
  }

  @Test
  void testGetOptions() {
    bigquery = options.getService();
    assertSame(options, bigquery.getOptions());
  }

  @Test
  void testCreateDataset() throws IOException {
    DatasetInfo datasetInfo = DATASET_INFO.setProjectId(OTHER_PROJECT);
    when(bigqueryRpcMock.createSkipExceptionTranslation(datasetInfo.toPb(), EMPTY_RPC_OPTIONS))
        .thenReturn(datasetInfo.toPb());
    BigQueryOptions bigQueryOptions =
        createBigQueryOptionsForProject(OTHER_PROJECT, rpcFactoryMock);
    bigquery = bigQueryOptions.getService();
    Dataset dataset = bigquery.create(datasetInfo);
    assertEquals(new Dataset(bigquery, new DatasetInfo.BuilderImpl(datasetInfo)), dataset);
    verify(bigqueryRpcMock).createSkipExceptionTranslation(datasetInfo.toPb(), EMPTY_RPC_OPTIONS);
  }

  @Test
  void testCreateDatasetWithSelectedFields() throws IOException {
    when(bigqueryRpcMock.createSkipExceptionTranslation(
            eq(DATASET_INFO_WITH_PROJECT.toPb()), capturedOptions.capture()))
        .thenReturn(DATASET_INFO_WITH_PROJECT.toPb());
    bigquery = options.getService();
    Dataset dataset = bigquery.create(DATASET_INFO, DATASET_OPTION_FIELDS);
    String selector = (String) capturedOptions.getValue().get(DATASET_OPTION_FIELDS.getRpcOption());
    assertTrue(selector.contains("datasetReference"));
    assertTrue(selector.contains("access"));
    assertTrue(selector.contains("etag"));
    assertEquals(28, selector.length());
    assertEquals(
        new Dataset(bigquery, new DatasetInfo.BuilderImpl(DATASET_INFO_WITH_PROJECT)), dataset);
    verify(bigqueryRpcMock)
        .createSkipExceptionTranslation(
            eq(DATASET_INFO_WITH_PROJECT.toPb()), capturedOptions.capture());
  }

  @Test
  void testCreateDatasetWithAccessPolicy() throws IOException {
    DatasetInfo datasetInfo = DATASET_INFO.setProjectId(OTHER_PROJECT);
    DatasetOption datasetOption = DatasetOption.accessPolicyVersion(3);
    when(bigqueryRpcMock.createSkipExceptionTranslation(
            datasetInfo.toPb(), optionMap(datasetOption)))
        .thenReturn(datasetInfo.toPb());
    BigQueryOptions bigQueryOptions =
        createBigQueryOptionsForProject(OTHER_PROJECT, rpcFactoryMock);
    bigquery = bigQueryOptions.getService();
    Dataset dataset = bigquery.create(datasetInfo, datasetOption);
    assertEquals(new Dataset(bigquery, new DatasetInfo.BuilderImpl(datasetInfo)), dataset);
    verify(bigqueryRpcMock)
        .createSkipExceptionTranslation(datasetInfo.toPb(), optionMap(datasetOption));
  }

  @Test
  void testGetDataset() throws IOException {
    when(bigqueryRpcMock.getDatasetSkipExceptionTranslation(PROJECT, DATASET, EMPTY_RPC_OPTIONS))
        .thenReturn(DATASET_INFO_WITH_PROJECT.toPb());
    bigquery = options.getService();
    Dataset dataset = bigquery.getDataset(DATASET);
    assertEquals(
        new Dataset(bigquery, new DatasetInfo.BuilderImpl(DATASET_INFO_WITH_PROJECT)), dataset);
    verify(bigqueryRpcMock).getDatasetSkipExceptionTranslation(PROJECT, DATASET, EMPTY_RPC_OPTIONS);
  }

  @Test
  void testGetDatasetNotFoundWhenThrowIsDisabled() throws IOException {
    when(bigqueryRpcMock.getDatasetSkipExceptionTranslation(PROJECT, DATASET, EMPTY_RPC_OPTIONS))
        .thenReturn(DATASET_INFO_WITH_PROJECT.toPb());
    options.setThrowNotFound(false);
    bigquery = options.getService();
    Dataset dataset = bigquery.getDataset(DATASET);
    assertEquals(
        new Dataset(bigquery, new DatasetInfo.BuilderImpl(DATASET_INFO_WITH_PROJECT)), dataset);
    verify(bigqueryRpcMock).getDatasetSkipExceptionTranslation(PROJECT, DATASET, EMPTY_RPC_OPTIONS);
  }

  @Test
  void testGetDatasetNotFoundWhenThrowIsEnabled() throws IOException {
    when(bigqueryRpcMock.getDatasetSkipExceptionTranslation(
            PROJECT, "dataset-not-found", EMPTY_RPC_OPTIONS))
        .thenThrow(new BigQueryException(404, "Dataset not found"));
    options.setThrowNotFound(true);
    bigquery = options.getService();
    BigQueryException ex =
        Assertions.assertThrows(
            BigQueryException.class, () -> bigquery.getDataset("dataset-not-found"));
    Assertions.assertNotNull(ex.getMessage());
    verify(bigqueryRpcMock)
        .getDatasetSkipExceptionTranslation(PROJECT, "dataset-not-found", EMPTY_RPC_OPTIONS);
  }

  @Test
  void testGetDatasetFromDatasetId() throws IOException {
    when(bigqueryRpcMock.getDatasetSkipExceptionTranslation(PROJECT, DATASET, EMPTY_RPC_OPTIONS))
        .thenReturn(DATASET_INFO_WITH_PROJECT.toPb());
    bigquery = options.getService();
    Dataset dataset = bigquery.getDataset(DatasetId.of(DATASET));
    assertEquals(
        new Dataset(bigquery, new DatasetInfo.BuilderImpl(DATASET_INFO_WITH_PROJECT)), dataset);
    verify(bigqueryRpcMock).getDatasetSkipExceptionTranslation(PROJECT, DATASET, EMPTY_RPC_OPTIONS);
  }

  @Test
  void testGetDatasetFromDatasetIdWithProject() throws IOException {
    DatasetInfo datasetInfo = DATASET_INFO.setProjectId(OTHER_PROJECT);
    DatasetId datasetId = DatasetId.of(OTHER_PROJECT, DATASET);
    when(bigqueryRpcMock.getDatasetSkipExceptionTranslation(
            OTHER_PROJECT, DATASET, EMPTY_RPC_OPTIONS))
        .thenReturn(datasetInfo.toPb());
    bigquery = options.getService();
    Dataset dataset = bigquery.getDataset(datasetId);
    assertEquals(new Dataset(bigquery, new DatasetInfo.BuilderImpl(datasetInfo)), dataset);
    verify(bigqueryRpcMock)
        .getDatasetSkipExceptionTranslation(OTHER_PROJECT, DATASET, EMPTY_RPC_OPTIONS);
  }

  @Test
  void testGetDatasetWithSelectedFields() throws IOException {
    when(bigqueryRpcMock.getDatasetSkipExceptionTranslation(
            eq(PROJECT), eq(DATASET), capturedOptions.capture()))
        .thenReturn(DATASET_INFO_WITH_PROJECT.toPb());
    bigquery = options.getService();
    Dataset dataset = bigquery.getDataset(DATASET, DATASET_OPTION_FIELDS);
    String selector = (String) capturedOptions.getValue().get(DATASET_OPTION_FIELDS.getRpcOption());
    assertTrue(selector.contains("datasetReference"));
    assertTrue(selector.contains("access"));
    assertTrue(selector.contains("etag"));
    assertEquals(28, selector.length());
    assertEquals(
        new Dataset(bigquery, new DatasetInfo.BuilderImpl(DATASET_INFO_WITH_PROJECT)), dataset);
    verify(bigqueryRpcMock)
        .getDatasetSkipExceptionTranslation(eq(PROJECT), eq(DATASET), capturedOptions.capture());
  }

  @Test
  void testGetDatasetWithIsCaseInsensitiveField() throws IOException {
    DatasetInfo expectedInfo =
        DATASET_INFO_WITH_PROJECT.toBuilder().setIsCaseInsensitive(true).build();
    BigQuery.DatasetOption option =
        BigQuery.DatasetOption.fields(BigQuery.DatasetField.IS_CASE_INSENSITIVE);
    when(bigqueryRpcMock.getDatasetSkipExceptionTranslation(
            eq(PROJECT), eq(DATASET), capturedOptions.capture()))
        .thenReturn(expectedInfo.toPb());
    bigquery = options.getService();
    Dataset dataset = bigquery.getDataset(DATASET, option);
    String selector = (String) capturedOptions.getValue().get(option.getRpcOption());
    assertThat(selector.split(",", -1))
        .asList()
        .containsExactly("datasetReference", "isCaseInsensitive");
    assertEquals(Boolean.TRUE, dataset.getIsCaseInsensitive());
  }

  @Test
  void testListDatasets() throws IOException {
    bigquery = options.getService();
    ImmutableList<Dataset> datasetList =
        ImmutableList.of(
            new Dataset(bigquery, new DatasetInfo.BuilderImpl(DATASET_INFO_WITH_PROJECT)),
            new Dataset(bigquery, new DatasetInfo.BuilderImpl(OTHER_DATASET_INFO)));
    Tuple<String, Iterable<com.google.api.services.bigquery.model.Dataset>> result =
        Tuple.of(CURSOR, Iterables.transform(datasetList, DatasetInfo.TO_PB_FUNCTION));
    when(bigqueryRpcMock.listDatasetsSkipExceptionTranslation(PROJECT, EMPTY_RPC_OPTIONS))
        .thenReturn(result);
    Page<Dataset> page = bigquery.listDatasets();
    assertEquals(CURSOR, page.getNextPageToken());
    assertArrayEquals(
        datasetList.toArray(), Iterables.toArray(page.getValues(), DatasetInfo.class));
    verify(bigqueryRpcMock).listDatasetsSkipExceptionTranslation(PROJECT, EMPTY_RPC_OPTIONS);
  }

  @Test
  void testListDatasetsWithProjects() throws IOException {
    bigquery = options.getService();
    ImmutableList<Dataset> datasetList =
        ImmutableList.of(
            new Dataset(
                bigquery, new DatasetInfo.BuilderImpl(DATASET_INFO.setProjectId(OTHER_PROJECT))));
    Tuple<String, Iterable<com.google.api.services.bigquery.model.Dataset>> result =
        Tuple.of(CURSOR, Iterables.transform(datasetList, DatasetInfo.TO_PB_FUNCTION));
    when(bigqueryRpcMock.listDatasetsSkipExceptionTranslation(OTHER_PROJECT, EMPTY_RPC_OPTIONS))
        .thenReturn(result);
    Page<Dataset> page = bigquery.listDatasets(OTHER_PROJECT);
    assertEquals(CURSOR, page.getNextPageToken());
    assertArrayEquals(
        datasetList.toArray(), Iterables.toArray(page.getValues(), DatasetInfo.class));
    verify(bigqueryRpcMock).listDatasetsSkipExceptionTranslation(OTHER_PROJECT, EMPTY_RPC_OPTIONS);
  }

  @Test
  void testListEmptyDatasets() throws IOException {
    ImmutableList<com.google.api.services.bigquery.model.Dataset> datasets = ImmutableList.of();
    Tuple<String, Iterable<com.google.api.services.bigquery.model.Dataset>> result =
        Tuple.<String, Iterable<com.google.api.services.bigquery.model.Dataset>>of(null, datasets);
    when(bigqueryRpcMock.listDatasetsSkipExceptionTranslation(PROJECT, EMPTY_RPC_OPTIONS))
        .thenReturn(result);
    bigquery = options.getService();
    Page<Dataset> page = bigquery.listDatasets();
    assertNull(page.getNextPageToken());
    assertArrayEquals(
        ImmutableList.of().toArray(), Iterables.toArray(page.getValues(), Dataset.class));
    verify(bigqueryRpcMock).listDatasetsSkipExceptionTranslation(PROJECT, EMPTY_RPC_OPTIONS);
  }

  @Test
  void testListDatasetsWithOptions() throws IOException {
    bigquery = options.getService();
    ImmutableList<Dataset> datasetList =
        ImmutableList.of(
            new Dataset(bigquery, new DatasetInfo.BuilderImpl(DATASET_INFO_WITH_PROJECT)),
            new Dataset(bigquery, new DatasetInfo.BuilderImpl(OTHER_DATASET_INFO)));
    Tuple<String, Iterable<com.google.api.services.bigquery.model.Dataset>> result =
        Tuple.of(CURSOR, Iterables.transform(datasetList, DatasetInfo.TO_PB_FUNCTION));
    when(bigqueryRpcMock.listDatasetsSkipExceptionTranslation(PROJECT, DATASET_LIST_OPTIONS))
        .thenReturn(result);
    Page<Dataset> page =
        bigquery.listDatasets(DATASET_LIST_ALL, DATASET_LIST_PAGE_TOKEN, DATASET_LIST_PAGE_SIZE);
    assertEquals(CURSOR, page.getNextPageToken());
    assertArrayEquals(
        datasetList.toArray(), Iterables.toArray(page.getValues(), DatasetInfo.class));
    verify(bigqueryRpcMock).listDatasetsSkipExceptionTranslation(PROJECT, DATASET_LIST_OPTIONS);
  }

  @Test
  void testListProjects() {
    bigquery = options.getService();
    ProjectList.Projects p1 =
        new ProjectList.Projects()
            .setId("id1")
            .setNumericId(BigInteger.valueOf(111L))
            .setProjectReference(new ProjectReference().setProjectId("p-1"))
            .setFriendlyName("fn1");
    ProjectList.Projects p2 =
        new ProjectList.Projects()
            .setId("id2")
            .setNumericId(BigInteger.valueOf(222L))
            .setProjectReference(new ProjectReference().setProjectId("p-2"))
            .setFriendlyName("fn2");
    ImmutableList<ProjectList.Projects> projectsPb = ImmutableList.of(p1, p2);
    Tuple<String, Iterable<ProjectList.Projects>> result = Tuple.of(CURSOR, projectsPb);

    when(bigqueryRpcMock.listProjects(EMPTY_RPC_OPTIONS)).thenReturn(result);

    Page<Project> page = bigquery.listProjects();
    assertEquals(CURSOR, page.getNextPageToken());

    Project expected1 = new Project("id1", "111", "p-1", "fn1");
    Project expected2 = new Project("id2", "222", "p-2", "fn2");
    assertArrayEquals(
        new Project[] {expected1, expected2}, Iterables.toArray(page.getValues(), Project.class));
    verify(bigqueryRpcMock).listProjects(EMPTY_RPC_OPTIONS);
  }

  @Test
  void testListEmptyProjects() {
    bigquery = options.getService();
    ImmutableList<ProjectList.Projects> projectsPb = ImmutableList.of();
    Tuple<String, Iterable<ProjectList.Projects>> result = Tuple.of(null, projectsPb);

    when(bigqueryRpcMock.listProjects(EMPTY_RPC_OPTIONS)).thenReturn(result);

    Page<Project> page = bigquery.listProjects();
    assertNull(page.getNextPageToken());
    assertArrayEquals(new Project[0], Iterables.toArray(page.getValues(), Project.class));
    verify(bigqueryRpcMock).listProjects(EMPTY_RPC_OPTIONS);
  }

  @Test
  void testDeleteDataset() throws IOException {
    when(bigqueryRpcMock.deleteDatasetSkipExceptionTranslation(PROJECT, DATASET, EMPTY_RPC_OPTIONS))
        .thenReturn(true);
    bigquery = options.getService();
    assertTrue(bigquery.delete(DATASET));
    verify(bigqueryRpcMock)
        .deleteDatasetSkipExceptionTranslation(PROJECT, DATASET, EMPTY_RPC_OPTIONS);
  }

  @Test
  void testDeleteDatasetFromDatasetId() throws IOException {
    when(bigqueryRpcMock.deleteDatasetSkipExceptionTranslation(PROJECT, DATASET, EMPTY_RPC_OPTIONS))
        .thenReturn(true);
    bigquery = options.getService();
    assertTrue(bigquery.delete(DatasetId.of(DATASET)));
    verify(bigqueryRpcMock)
        .deleteDatasetSkipExceptionTranslation(PROJECT, DATASET, EMPTY_RPC_OPTIONS);
  }

  @Test
  void testDeleteDatasetFromDatasetIdWithProject() throws IOException {
    DatasetId datasetId = DatasetId.of(OTHER_PROJECT, DATASET);
    when(bigqueryRpcMock.deleteDatasetSkipExceptionTranslation(
            OTHER_PROJECT, DATASET, EMPTY_RPC_OPTIONS))
        .thenReturn(true);
    bigquery = options.getService();
    assertTrue(bigquery.delete(datasetId));
    verify(bigqueryRpcMock)
        .deleteDatasetSkipExceptionTranslation(OTHER_PROJECT, DATASET, EMPTY_RPC_OPTIONS);
  }

  @Test
  void testDeleteDatasetWithOptions() throws IOException {
    when(bigqueryRpcMock.deleteDatasetSkipExceptionTranslation(
            PROJECT, DATASET, DATASET_DELETE_OPTIONS))
        .thenReturn(true);
    bigquery = options.getService();
    assertTrue(bigquery.delete(DATASET, DATASET_DELETE_CONTENTS));
    verify(bigqueryRpcMock)
        .deleteDatasetSkipExceptionTranslation(PROJECT, DATASET, DATASET_DELETE_OPTIONS);
  }

  @Test
  void testUpdateDataset() throws IOException {
    DatasetInfo updatedDatasetInfo =
        DATASET_INFO.setProjectId(OTHER_PROJECT).toBuilder()
            .setDescription("newDescription")
            .build();
    when(bigqueryRpcMock.patchSkipExceptionTranslation(
            updatedDatasetInfo.toPb(), EMPTY_RPC_OPTIONS))
        .thenReturn(updatedDatasetInfo.toPb());
    bigquery = options.getService();
    Dataset dataset = bigquery.update(updatedDatasetInfo);
    assertEquals(new Dataset(bigquery, new DatasetInfo.BuilderImpl(updatedDatasetInfo)), dataset);
    verify(bigqueryRpcMock)
        .patchSkipExceptionTranslation(updatedDatasetInfo.toPb(), EMPTY_RPC_OPTIONS);
  }

  @Test
  void testUpdateDatasetWithSelectedFields() throws IOException {
    DatasetInfo updatedDatasetInfo =
        DATASET_INFO.toBuilder().setDescription("newDescription").build();
    DatasetInfo updatedDatasetInfoWithProject =
        DATASET_INFO_WITH_PROJECT.toBuilder().setDescription("newDescription").build();
    when(bigqueryRpcMock.patchSkipExceptionTranslation(
            eq(updatedDatasetInfoWithProject.toPb()), capturedOptions.capture()))
        .thenReturn(updatedDatasetInfoWithProject.toPb());
    bigquery = options.getService();
    Dataset dataset = bigquery.update(updatedDatasetInfo, DATASET_OPTION_FIELDS);
    String selector = (String) capturedOptions.getValue().get(DATASET_OPTION_FIELDS.getRpcOption());
    assertTrue(selector.contains("datasetReference"));
    assertTrue(selector.contains("access"));
    assertTrue(selector.contains("etag"));
    assertEquals(28, selector.length());
    assertEquals(
        new Dataset(bigquery, new DatasetInfo.BuilderImpl(updatedDatasetInfoWithProject)), dataset);
    verify(bigqueryRpcMock)
        .patchSkipExceptionTranslation(
            eq(updatedDatasetInfoWithProject.toPb()), capturedOptions.capture());
  }

  @Test
  void testCreateTable() throws IOException {
    TableInfo tableInfo = TABLE_INFO.setProjectId(OTHER_PROJECT);
    when(bigqueryRpcMock.createSkipExceptionTranslation(tableInfo.toPb(), EMPTY_RPC_OPTIONS))
        .thenReturn(tableInfo.toPb());
    BigQueryOptions bigQueryOptions =
        createBigQueryOptionsForProject(OTHER_PROJECT, rpcFactoryMock);
    bigquery = bigQueryOptions.getService();
    Table table = bigquery.create(tableInfo);
    assertEquals(new Table(bigquery, new TableInfo.BuilderImpl(tableInfo)), table);
    verify(bigqueryRpcMock).createSkipExceptionTranslation(tableInfo.toPb(), EMPTY_RPC_OPTIONS);
  }

  @Test
  void tesCreateExternalTable() throws IOException {
    TableInfo createTableInfo =
        TableInfo.of(TABLE_ID, ExternalTableDefinition.newBuilder().setSchema(TABLE_SCHEMA).build())
            .setProjectId(OTHER_PROJECT);

    com.google.api.services.bigquery.model.Table expectedCreateInput =
        createTableInfo.toPb().setSchema(TABLE_SCHEMA.toPb());
    expectedCreateInput.getExternalDataConfiguration().setSchema(null);
    when(bigqueryRpcMock.createSkipExceptionTranslation(expectedCreateInput, EMPTY_RPC_OPTIONS))
        .thenReturn(createTableInfo.toPb());
    BigQueryOptions bigQueryOptions =
        createBigQueryOptionsForProject(OTHER_PROJECT, rpcFactoryMock);
    bigquery = bigQueryOptions.getService();
    Table table = bigquery.create(createTableInfo);
    assertEquals(new Table(bigquery, new TableInfo.BuilderImpl(createTableInfo)), table);
    verify(bigqueryRpcMock).createSkipExceptionTranslation(expectedCreateInput, EMPTY_RPC_OPTIONS);
  }

  @Test
  void testCreateTableWithoutProject() throws IOException {
    TableInfo tableInfo = TABLE_INFO.setProjectId(PROJECT);
    TableId tableId = TableId.of("", TABLE_ID.getDataset(), TABLE_ID.getTable());
    tableInfo.toBuilder().setTableId(tableId);
    when(bigqueryRpcMock.createSkipExceptionTranslation(tableInfo.toPb(), EMPTY_RPC_OPTIONS))
        .thenReturn(tableInfo.toPb());
    BigQueryOptions bigQueryOptions = createBigQueryOptionsForProject(PROJECT, rpcFactoryMock);
    bigquery = bigQueryOptions.getService();
    Table table = bigquery.create(tableInfo);
    assertEquals(new Table(bigquery, new TableInfo.BuilderImpl(tableInfo)), table);
    verify(bigqueryRpcMock).createSkipExceptionTranslation(tableInfo.toPb(), EMPTY_RPC_OPTIONS);
  }

  @Test
  void testCreateTableWithSelectedFields() throws IOException {
    when(bigqueryRpcMock.createSkipExceptionTranslation(
            eq(TABLE_INFO_WITH_PROJECT.toPb()), capturedOptions.capture()))
        .thenReturn(TABLE_INFO_WITH_PROJECT.toPb());
    bigquery = options.getService();
    Table table = bigquery.create(TABLE_INFO, TABLE_OPTION_FIELDS);
    String selector = (String) capturedOptions.getValue().get(TABLE_OPTION_FIELDS.getRpcOption());
    assertTrue(selector.contains("tableReference"));
    assertTrue(selector.contains("schema"));
    assertTrue(selector.contains("etag"));
    assertEquals(31, selector.length());
    assertEquals(new Table(bigquery, new TableInfo.BuilderImpl(TABLE_INFO_WITH_PROJECT)), table);
    verify(bigqueryRpcMock)
        .createSkipExceptionTranslation(
            eq(TABLE_INFO_WITH_PROJECT.toPb()), capturedOptions.capture());
  }

  @Test
  void testGetTable() throws IOException {
    when(bigqueryRpcMock.getTableSkipExceptionTranslation(
            PROJECT, DATASET, TABLE, EMPTY_RPC_OPTIONS))
        .thenReturn(TABLE_INFO_WITH_PROJECT.toPb());
    bigquery = options.getService();
    Table table = bigquery.getTable(DATASET, TABLE);
    assertEquals(new Table(bigquery, new TableInfo.BuilderImpl(TABLE_INFO_WITH_PROJECT)), table);
    verify(bigqueryRpcMock)
        .getTableSkipExceptionTranslation(PROJECT, DATASET, TABLE, EMPTY_RPC_OPTIONS);
  }

  @Test
  void testGetTableFailureShouldRetryServerErrors() throws IOException {
    GoogleJsonError error = new GoogleJsonError();
    error.setMessage("Visibility check was unavailable. Please retry the request");
    error.setCode(503);
    GoogleJsonError.ErrorInfo errorInfo = new GoogleJsonError.ErrorInfo();
    errorInfo.setReason("backendError");
    error.setErrors(ImmutableList.of(errorInfo));

    when(bigqueryRpcMock.getTableSkipExceptionTranslation(
            PROJECT, DATASET, TABLE, EMPTY_RPC_OPTIONS))
        .thenThrow(new GoogleJsonResponseException(serverErrorResponse(), error))
        .thenReturn(TABLE_INFO_WITH_PROJECT.toPb());

    bigquery =
        options.toBuilder()
            .setRetrySettings(ServiceOptions.getDefaultRetrySettings())
            .build()
            .getService();

    Table table = bigquery.getTable(DATASET, TABLE);

    assertEquals(new Table(bigquery, new TableInfo.BuilderImpl(TABLE_INFO_WITH_PROJECT)), table);
    verify(bigqueryRpcMock, times(2))
        .getTableSkipExceptionTranslation(PROJECT, DATASET, TABLE, EMPTY_RPC_OPTIONS);
  }

  @Test
  void testGetTableFailureWithCustomRetryAlgorithmShouldNotRetry() throws IOException {
    GoogleJsonError error = new GoogleJsonError();
    error.setMessage("Visibility check was unavailable. Please retry the request");
    error.setCode(503);
    GoogleJsonError.ErrorInfo errorInfo = new GoogleJsonError.ErrorInfo();
    errorInfo.setReason("backendError");
    error.setErrors(ImmutableList.of(errorInfo));

    when(bigqueryRpcMock.getTableSkipExceptionTranslation(
            PROJECT, DATASET, TABLE, EMPTY_RPC_OPTIONS))
        .thenThrow(new GoogleJsonResponseException(serverErrorResponse(), error));

    ResultRetryAlgorithm<?> customAlgorithm =
        new ResultRetryAlgorithm<Object>() {
          @Override
          public TimedAttemptSettings createNextAttempt(
              Throwable previousThrowable,
              Object previousResponse,
              TimedAttemptSettings previousSettings) {
            return null;
          }

          @Override
          public boolean shouldRetry(Throwable previousThrowable, Object previousResponse) {
            return false;
          }
        };

    bigquery =
        options.toBuilder()
            .setRetrySettings(ServiceOptions.getDefaultRetrySettings())
            .setResultRetryAlgorithm(customAlgorithm)
            .build()
            .getService();

    assertThrows(
        BigQueryException.class,
        () -> {
          bigquery.getTable(DATASET, TABLE);
        });

    verify(bigqueryRpcMock, times(1))
        .getTableSkipExceptionTranslation(PROJECT, DATASET, TABLE, EMPTY_RPC_OPTIONS);
  }

  private static HttpResponseException.Builder serverErrorResponse() {
    return new HttpResponseException.Builder(503, "Service Unavailable", new HttpHeaders());
  }

  @Test
  void testGetModel() throws IOException {
    when(bigqueryRpcMock.getModelSkipExceptionTranslation(
            PROJECT, DATASET, MODEL, EMPTY_RPC_OPTIONS))
        .thenReturn(MODEL_INFO_WITH_PROJECT.toPb());
    bigquery = options.getService();
    Model model = bigquery.getModel(DATASET, MODEL);
    assertEquals(new Model(bigquery, new ModelInfo.BuilderImpl(MODEL_INFO_WITH_PROJECT)), model);
    verify(bigqueryRpcMock)
        .getModelSkipExceptionTranslation(PROJECT, DATASET, MODEL, EMPTY_RPC_OPTIONS);
  }

  @Test
  void testGetModelNotFoundWhenThrowIsEnabled() throws IOException {
    String expected = "Model not found";
    when(bigqueryRpcMock.getModelSkipExceptionTranslation(
            PROJECT, DATASET, MODEL, EMPTY_RPC_OPTIONS))
        .thenThrow(new BigQueryException(404, expected));
    options.setThrowNotFound(true);
    bigquery = options.getService();
    try {
      bigquery.getModel(DATASET, MODEL);
    } catch (BigQueryException ex) {
      assertEquals(expected, ex.getMessage());
    }
    verify(bigqueryRpcMock)
        .getModelSkipExceptionTranslation(PROJECT, DATASET, MODEL, EMPTY_RPC_OPTIONS);
  }

  @Test
  void testListPartition() throws IOException {
    when(bigqueryRpcMock.getTableSkipExceptionTranslation(
            PROJECT, DATASET, "table$__PARTITIONS_SUMMARY__", EMPTY_RPC_OPTIONS))
        .thenReturn(TABLE_INFO_PARTITIONS.toPb());
    when(bigqueryRpcMock.listTableDataSkipExceptionTranslation(
            PROJECT, DATASET, TABLE, EMPTY_RPC_OPTIONS))
        .thenReturn(TABLE_DATA_WITH_PARTITIONS);
    bigquery = options.getService();
    List<String> partition = bigquery.listPartitions(TABLE_ID_WITH_PROJECT);
    assertEquals(3, partition.size());
    verify(bigqueryRpcMock)
        .getTableSkipExceptionTranslation(
            PROJECT, DATASET, "table$__PARTITIONS_SUMMARY__", EMPTY_RPC_OPTIONS);
    verify(bigqueryRpcMock)
        .listTableDataSkipExceptionTranslation(PROJECT, DATASET, TABLE, EMPTY_RPC_OPTIONS);
  }

  @Test
  void testGetTableNotFoundWhenThrowIsDisabled() throws IOException {
    when(bigqueryRpcMock.getTableSkipExceptionTranslation(
            PROJECT, DATASET, TABLE, EMPTY_RPC_OPTIONS))
        .thenReturn(TABLE_INFO_WITH_PROJECT.toPb());
    options.setThrowNotFound(false);
    bigquery = options.getService();
    Table table = bigquery.getTable(DATASET, TABLE);
    assertEquals(new Table(bigquery, new TableInfo.BuilderImpl(TABLE_INFO_WITH_PROJECT)), table);
    verify(bigqueryRpcMock)
        .getTableSkipExceptionTranslation(PROJECT, DATASET, TABLE, EMPTY_RPC_OPTIONS);
  }

  @Test
  void testGetTableNotFoundWhenThrowIsEnabled() throws IOException {
    when(bigqueryRpcMock.getTableSkipExceptionTranslation(
            PROJECT, DATASET, "table-not-found", EMPTY_RPC_OPTIONS))
        .thenThrow(new BigQueryException(404, "Table not found"));
    options.setThrowNotFound(true);
    bigquery = options.getService();
    try {
      bigquery.getTable(DATASET, "table-not-found");
      Assertions.fail();
    } catch (BigQueryException ex) {
      Assertions.assertNotNull(ex.getMessage());
    }
    verify(bigqueryRpcMock)
        .getTableSkipExceptionTranslation(PROJECT, DATASET, "table-not-found", EMPTY_RPC_OPTIONS);
  }

  @Test
  void testGetTableFromTableId() throws IOException {
    when(bigqueryRpcMock.getTableSkipExceptionTranslation(
            PROJECT, DATASET, TABLE, EMPTY_RPC_OPTIONS))
        .thenReturn(TABLE_INFO_WITH_PROJECT.toPb());
    bigquery = options.getService();
    Table table = bigquery.getTable(TABLE_ID);
    assertEquals(new Table(bigquery, new TableInfo.BuilderImpl(TABLE_INFO_WITH_PROJECT)), table);
    verify(bigqueryRpcMock)
        .getTableSkipExceptionTranslation(PROJECT, DATASET, TABLE, EMPTY_RPC_OPTIONS);
  }

  @Test
  void testGetTableFromTableIdWithProject() throws IOException {
    TableInfo tableInfo = TABLE_INFO.setProjectId(OTHER_PROJECT);
    TableId tableId = TABLE_ID.setProjectId(OTHER_PROJECT);
    when(bigqueryRpcMock.getTableSkipExceptionTranslation(
            OTHER_PROJECT, DATASET, TABLE, EMPTY_RPC_OPTIONS))
        .thenReturn(tableInfo.toPb());
    BigQueryOptions bigQueryOptions =
        createBigQueryOptionsForProject(OTHER_PROJECT, rpcFactoryMock);
    bigquery = bigQueryOptions.getService();
    Table table = bigquery.getTable(tableId);
    assertEquals(new Table(bigquery, new TableInfo.BuilderImpl(tableInfo)), table);
    verify(bigqueryRpcMock)
        .getTableSkipExceptionTranslation(OTHER_PROJECT, DATASET, TABLE, EMPTY_RPC_OPTIONS);
  }

  @Test
  void testGetTableFromTableIdWithoutProject() throws IOException {
    TableInfo tableInfo = TABLE_INFO.setProjectId(PROJECT);
    TableId tableId = TableId.of("", TABLE_ID.getDataset(), TABLE_ID.getTable());
    when(bigqueryRpcMock.getTableSkipExceptionTranslation(
            PROJECT, DATASET, TABLE, EMPTY_RPC_OPTIONS))
        .thenReturn(tableInfo.toPb());
    BigQueryOptions bigQueryOptions = createBigQueryOptionsForProject(PROJECT, rpcFactoryMock);
    bigquery = bigQueryOptions.getService();
    Table table = bigquery.getTable(tableId);
    assertEquals(new Table(bigquery, new TableInfo.BuilderImpl(tableInfo)), table);
    verify(bigqueryRpcMock)
        .getTableSkipExceptionTranslation(PROJECT, DATASET, TABLE, EMPTY_RPC_OPTIONS);
  }

  @Test
  void testGetTableWithSelectedFields() throws IOException {
    when(bigqueryRpcMock.getTableSkipExceptionTranslation(
            eq(PROJECT), eq(DATASET), eq(TABLE), capturedOptions.capture()))
        .thenReturn(TABLE_INFO_WITH_PROJECT.toPb());
    bigquery = options.getService();
    Table table = bigquery.getTable(TABLE_ID, TABLE_OPTION_FIELDS);
    String selector = (String) capturedOptions.getValue().get(TABLE_OPTION_FIELDS.getRpcOption());
    assertTrue(selector.contains("tableReference"));
    assertTrue(selector.contains("schema"));
    assertTrue(selector.contains("etag"));
    assertEquals(31, selector.length());
    assertEquals(new Table(bigquery, new TableInfo.BuilderImpl(TABLE_INFO_WITH_PROJECT)), table);
    verify(bigqueryRpcMock)
        .getTableSkipExceptionTranslation(
            eq(PROJECT), eq(DATASET), eq(TABLE), capturedOptions.capture());
  }

  @Test
  void testListTables() throws IOException {
    bigquery = options.getService();
    ImmutableList<Table> tableList =
        ImmutableList.of(
            new Table(bigquery, new TableInfo.BuilderImpl(TABLE_INFO_WITH_PROJECT)),
            new Table(bigquery, new TableInfo.BuilderImpl(OTHER_TABLE_INFO)),
            new Table(bigquery, new TableInfo.BuilderImpl(MODEL_TABLE_INFO_WITH_PROJECT)));
    Tuple<String, Iterable<com.google.api.services.bigquery.model.Table>> result =
        Tuple.of(CURSOR, Iterables.transform(tableList, TableInfo.TO_PB_FUNCTION));
    when(bigqueryRpcMock.listTablesSkipExceptionTranslation(PROJECT, DATASET, EMPTY_RPC_OPTIONS))
        .thenReturn(result);
    Page<Table> page = bigquery.listTables(DATASET);
    assertEquals(CURSOR, page.getNextPageToken());
    assertArrayEquals(tableList.toArray(), Iterables.toArray(page.getValues(), Table.class));
    verify(bigqueryRpcMock).listTablesSkipExceptionTranslation(PROJECT, DATASET, EMPTY_RPC_OPTIONS);
  }

  @Test
  void testListTablesReturnedParameters() throws IOException {
    bigquery = options.getService();
    ImmutableList<Table> tableList =
        ImmutableList.of(
            new Table(bigquery, new TableInfo.BuilderImpl(TABLE_INFO_WITH_PARTITIONS)));
    Tuple<String, Iterable<com.google.api.services.bigquery.model.Table>> result =
        Tuple.of(CURSOR, Iterables.transform(tableList, TableInfo.TO_PB_FUNCTION));
    when(bigqueryRpcMock.listTablesSkipExceptionTranslation(PROJECT, DATASET, TABLE_LIST_OPTIONS))
        .thenReturn(result);
    Page<Table> page = bigquery.listTables(DATASET, TABLE_LIST_PAGE_SIZE, TABLE_LIST_PAGE_TOKEN);
    assertEquals(CURSOR, page.getNextPageToken());
    assertArrayEquals(tableList.toArray(), Iterables.toArray(page.getValues(), Table.class));
    verify(bigqueryRpcMock)
        .listTablesSkipExceptionTranslation(PROJECT, DATASET, TABLE_LIST_OPTIONS);
  }

  @Test
  void testListTablesReturnedParametersNullType() throws IOException {
    bigquery = options.getService();
    ImmutableList<Table> tableList =
        ImmutableList.of(
            new Table(bigquery, new TableInfo.BuilderImpl(TABLE_INFO_WITH_PARTITIONS_NULL_TYPE)));
    Tuple<String, Iterable<com.google.api.services.bigquery.model.Table>> result =
        Tuple.of(CURSOR, Iterables.transform(tableList, TableInfo.TO_PB_FUNCTION));
    when(bigqueryRpcMock.listTablesSkipExceptionTranslation(PROJECT, DATASET, TABLE_LIST_OPTIONS))
        .thenReturn(result);
    Page<Table> page = bigquery.listTables(DATASET, TABLE_LIST_PAGE_SIZE, TABLE_LIST_PAGE_TOKEN);
    assertEquals(CURSOR, page.getNextPageToken());
    assertArrayEquals(tableList.toArray(), Iterables.toArray(page.getValues(), Table.class));
    verify(bigqueryRpcMock)
        .listTablesSkipExceptionTranslation(PROJECT, DATASET, TABLE_LIST_OPTIONS);
  }

  @Test
  void testListTablesWithRangePartitioning() throws IOException {
    bigquery = options.getService();
    ImmutableList<Table> tableList =
        ImmutableList.of(
            new Table(bigquery, new TableInfo.BuilderImpl(TABLE_INFO_RANGE_PARTITIONING)));
    Tuple<String, Iterable<com.google.api.services.bigquery.model.Table>> result =
        Tuple.of(CURSOR, Iterables.transform(tableList, TableInfo.TO_PB_FUNCTION));
    when(bigqueryRpcMock.listTablesSkipExceptionTranslation(PROJECT, DATASET, TABLE_LIST_OPTIONS))
        .thenReturn(result);
    Page<Table> page = bigquery.listTables(DATASET, TABLE_LIST_PAGE_SIZE, TABLE_LIST_PAGE_TOKEN);
    assertEquals(CURSOR, page.getNextPageToken());
    assertArrayEquals(tableList.toArray(), Iterables.toArray(page.getValues(), Table.class));
    verify(bigqueryRpcMock)
        .listTablesSkipExceptionTranslation(PROJECT, DATASET, TABLE_LIST_OPTIONS);
  }

  @Test
  void testListTablesFromDatasetId() throws IOException {
    bigquery = options.getService();
    ImmutableList<Table> tableList =
        ImmutableList.of(
            new Table(bigquery, new TableInfo.BuilderImpl(TABLE_INFO_WITH_PROJECT)),
            new Table(bigquery, new TableInfo.BuilderImpl(OTHER_TABLE_INFO)));
    Tuple<String, Iterable<com.google.api.services.bigquery.model.Table>> result =
        Tuple.of(CURSOR, Iterables.transform(tableList, TableInfo.TO_PB_FUNCTION));
    when(bigqueryRpcMock.listTablesSkipExceptionTranslation(PROJECT, DATASET, EMPTY_RPC_OPTIONS))
        .thenReturn(result);
    Page<Table> page = bigquery.listTables(DatasetId.of(DATASET));
    assertEquals(CURSOR, page.getNextPageToken());
    assertArrayEquals(tableList.toArray(), Iterables.toArray(page.getValues(), Table.class));
    verify(bigqueryRpcMock).listTablesSkipExceptionTranslation(PROJECT, DATASET, EMPTY_RPC_OPTIONS);
  }

  @Test
  void testListTablesFromDatasetIdWithProject() throws IOException {
    bigquery = options.getService();
    ImmutableList<Table> tableList =
        ImmutableList.of(
            new Table(bigquery, new TableInfo.BuilderImpl(TABLE_INFO.setProjectId(OTHER_PROJECT))));
    Tuple<String, Iterable<com.google.api.services.bigquery.model.Table>> result =
        Tuple.of(CURSOR, Iterables.transform(tableList, TableInfo.TO_PB_FUNCTION));
    when(bigqueryRpcMock.listTablesSkipExceptionTranslation(
            OTHER_PROJECT, DATASET, EMPTY_RPC_OPTIONS))
        .thenReturn(result);
    Page<Table> page = bigquery.listTables(DatasetId.of(OTHER_PROJECT, DATASET));
    assertEquals(CURSOR, page.getNextPageToken());
    assertArrayEquals(tableList.toArray(), Iterables.toArray(page.getValues(), Table.class));
    verify(bigqueryRpcMock)
        .listTablesSkipExceptionTranslation(OTHER_PROJECT, DATASET, EMPTY_RPC_OPTIONS);
  }

  @Test
  void testListTablesWithLabels() throws IOException {
    bigquery = options.getService();
    ImmutableList<Table> tableList =
        ImmutableList.of(
            new Table(bigquery, new TableInfo.BuilderImpl(OTHER_TABLE_WITH_LABELS_INFO)));
    Tuple<String, Iterable<com.google.api.services.bigquery.model.Table>> result =
        Tuple.of(CURSOR, Iterables.transform(tableList, TableInfo.TO_PB_FUNCTION));
    when(bigqueryRpcMock.listTablesSkipExceptionTranslation(PROJECT, DATASET, EMPTY_RPC_OPTIONS))
        .thenReturn(result);
    Page<Table> page = bigquery.listTables(DATASET);
    assertEquals(CURSOR, page.getNextPageToken());
    assertArrayEquals(tableList.toArray(), Iterables.toArray(page.getValues(), Table.class));
    verify(bigqueryRpcMock).listTablesSkipExceptionTranslation(PROJECT, DATASET, EMPTY_RPC_OPTIONS);
    assertEquals(LABELS, page.getValues().iterator().next().getLabels());
  }

  @Test
  void testListTablesWithOptions() throws IOException {
    bigquery = options.getService();
    ImmutableList<Table> tableList =
        ImmutableList.of(
            new Table(bigquery, new TableInfo.BuilderImpl(TABLE_INFO_WITH_PROJECT)),
            new Table(bigquery, new TableInfo.BuilderImpl(OTHER_TABLE_INFO)));
    Tuple<String, Iterable<com.google.api.services.bigquery.model.Table>> result =
        Tuple.of(CURSOR, Iterables.transform(tableList, TableInfo.TO_PB_FUNCTION));
    when(bigqueryRpcMock.listTablesSkipExceptionTranslation(PROJECT, DATASET, TABLE_LIST_OPTIONS))
        .thenReturn(result);
    Page<Table> page = bigquery.listTables(DATASET, TABLE_LIST_PAGE_SIZE, TABLE_LIST_PAGE_TOKEN);
    assertEquals(CURSOR, page.getNextPageToken());
    assertArrayEquals(tableList.toArray(), Iterables.toArray(page.getValues(), Table.class));
    verify(bigqueryRpcMock)
        .listTablesSkipExceptionTranslation(PROJECT, DATASET, TABLE_LIST_OPTIONS);
  }

  @Test
  void testListModels() throws IOException {
    bigquery = options.getService();
    ImmutableList<Model> modelList =
        ImmutableList.of(
            new Model(bigquery, new ModelInfo.BuilderImpl(MODEL_INFO_WITH_PROJECT)),
            new Model(bigquery, new ModelInfo.BuilderImpl(OTHER_MODEL_INFO)));
    Tuple<String, Iterable<com.google.api.services.bigquery.model.Model>> result =
        Tuple.of(CURSOR, Iterables.transform(modelList, ModelInfo.TO_PB_FUNCTION));
    when(bigqueryRpcMock.listModelsSkipExceptionTranslation(PROJECT, DATASET, EMPTY_RPC_OPTIONS))
        .thenReturn(result);
    Page<Model> page = bigquery.listModels(DATASET);
    assertEquals(CURSOR, page.getNextPageToken());
    assertArrayEquals(modelList.toArray(), Iterables.toArray(page.getValues(), Model.class));
    verify(bigqueryRpcMock).listModelsSkipExceptionTranslation(PROJECT, DATASET, EMPTY_RPC_OPTIONS);
  }

  @Test
  void testListModelsWithModelId() throws IOException {
    bigquery = options.getService();
    ImmutableList<Model> modelList =
        ImmutableList.of(
            new Model(bigquery, new ModelInfo.BuilderImpl(MODEL_INFO_WITH_PROJECT)),
            new Model(bigquery, new ModelInfo.BuilderImpl(OTHER_MODEL_INFO)));
    Tuple<String, Iterable<com.google.api.services.bigquery.model.Model>> result =
        Tuple.of(CURSOR, Iterables.transform(modelList, ModelInfo.TO_PB_FUNCTION));
    when(bigqueryRpcMock.listModelsSkipExceptionTranslation(PROJECT, DATASET, EMPTY_RPC_OPTIONS))
        .thenReturn(result);
    Page<Model> page = bigquery.listModels(DatasetId.of(DATASET));
    assertEquals(CURSOR, page.getNextPageToken());
    assertArrayEquals(modelList.toArray(), Iterables.toArray(page.getValues(), Model.class));
    verify(bigqueryRpcMock).listModelsSkipExceptionTranslation(PROJECT, DATASET, EMPTY_RPC_OPTIONS);
  }

  @Test
  void testDeleteTable() throws IOException {
    when(bigqueryRpcMock.deleteTableSkipExceptionTranslation(PROJECT, DATASET, TABLE))
        .thenReturn(true);
    bigquery = options.getService();
    assertTrue(bigquery.delete(TABLE_ID));
    verify(bigqueryRpcMock).deleteTableSkipExceptionTranslation(PROJECT, DATASET, TABLE);
  }

  @Test
  void testDeleteTableFromTableId() throws IOException {
    when(bigqueryRpcMock.deleteTableSkipExceptionTranslation(PROJECT, DATASET, TABLE))
        .thenReturn(true);
    bigquery = options.getService();
    assertTrue(bigquery.delete(TABLE_ID));
    verify(bigqueryRpcMock).deleteTableSkipExceptionTranslation(PROJECT, DATASET, TABLE);
  }

  @Test
  void testDeleteTableFromTableIdWithProject() throws IOException {
    TableId tableId = TABLE_ID.setProjectId(OTHER_PROJECT);
    when(bigqueryRpcMock.deleteTableSkipExceptionTranslation(OTHER_PROJECT, DATASET, TABLE))
        .thenReturn(true);
    BigQueryOptions bigQueryOptions =
        createBigQueryOptionsForProject(OTHER_PROJECT, rpcFactoryMock);
    bigquery = bigQueryOptions.getService();
    assertTrue(bigquery.delete(tableId));
    verify(bigqueryRpcMock).deleteTableSkipExceptionTranslation(OTHER_PROJECT, DATASET, TABLE);
  }

  @Test
  void testDeleteTableFromTableIdWithoutProject() throws IOException {
    TableId tableId = TableId.of("", TABLE_ID.getDataset(), TABLE_ID.getTable());
    when(bigqueryRpcMock.deleteTableSkipExceptionTranslation(PROJECT, DATASET, TABLE))
        .thenReturn(true);
    BigQueryOptions bigQueryOptions = createBigQueryOptionsForProject(PROJECT, rpcFactoryMock);
    bigquery = bigQueryOptions.getService();
    assertTrue(bigquery.delete(tableId));
    verify(bigqueryRpcMock).deleteTableSkipExceptionTranslation(PROJECT, DATASET, TABLE);
  }

  @Test
  void testDeleteModel() throws IOException {
    when(bigqueryRpcMock.deleteModelSkipExceptionTranslation(PROJECT, DATASET, MODEL))
        .thenReturn(true);
    bigquery = options.getService();
    assertTrue(bigquery.delete(ModelId.of(DATASET, MODEL)));
    verify(bigqueryRpcMock).deleteModelSkipExceptionTranslation(PROJECT, DATASET, MODEL);
  }

  @Test
  void testUpdateModel() throws IOException {
    ModelInfo updateModelInfo =
        MODEL_INFO_WITH_PROJECT.setProjectId(OTHER_PROJECT).toBuilder()
            .setDescription("newDescription")
            .build();
    when(bigqueryRpcMock.patchSkipExceptionTranslation(updateModelInfo.toPb(), EMPTY_RPC_OPTIONS))
        .thenReturn(updateModelInfo.toPb());
    BigQueryOptions bigQueryOptions =
        createBigQueryOptionsForProject(OTHER_PROJECT, rpcFactoryMock);
    bigquery = bigQueryOptions.getService();
    Model actualModel = bigquery.update(updateModelInfo);
    assertEquals(new Model(bigquery, new ModelInfo.BuilderImpl(updateModelInfo)), actualModel);
    verify(bigqueryRpcMock)
        .patchSkipExceptionTranslation(updateModelInfo.toPb(), EMPTY_RPC_OPTIONS);
  }

  @Test
  void testUpdateTable() throws IOException {
    TableInfo updatedTableInfo =
        TABLE_INFO.setProjectId(OTHER_PROJECT).toBuilder().setDescription("newDescription").build();
    when(bigqueryRpcMock.patchSkipExceptionTranslation(updatedTableInfo.toPb(), EMPTY_RPC_OPTIONS))
        .thenReturn(updatedTableInfo.toPb());
    BigQueryOptions bigQueryOptions =
        createBigQueryOptionsForProject(OTHER_PROJECT, rpcFactoryMock);
    bigquery = bigQueryOptions.getService();
    Table table = bigquery.update(updatedTableInfo);
    assertEquals(new Table(bigquery, new TableInfo.BuilderImpl(updatedTableInfo)), table);
    verify(bigqueryRpcMock)
        .patchSkipExceptionTranslation(updatedTableInfo.toPb(), EMPTY_RPC_OPTIONS);
  }

  @Test
  void testUpdateExternalTableWithNewSchema() throws IOException {
    TableInfo updatedTableInfo =
        TableInfo.of(TABLE_ID, ExternalTableDefinition.newBuilder().setSchema(TABLE_SCHEMA).build())
            .setProjectId(OTHER_PROJECT);

    com.google.api.services.bigquery.model.Table expectedPatchInput =
        updatedTableInfo.toPb().setSchema(TABLE_SCHEMA.toPb());
    expectedPatchInput.getExternalDataConfiguration().setSchema(null);
    when(bigqueryRpcMock.patchSkipExceptionTranslation(expectedPatchInput, EMPTY_RPC_OPTIONS))
        .thenReturn(updatedTableInfo.toPb());
    BigQueryOptions bigQueryOptions =
        createBigQueryOptionsForProject(OTHER_PROJECT, rpcFactoryMock);
    bigquery = bigQueryOptions.getService();
    Table table = bigquery.update(updatedTableInfo);
    assertEquals(new Table(bigquery, new TableInfo.BuilderImpl(updatedTableInfo)), table);
    verify(bigqueryRpcMock).patchSkipExceptionTranslation(expectedPatchInput, EMPTY_RPC_OPTIONS);
  }

  @Test
  void testUpdateTableWithoutProject() throws IOException {
    TableInfo tableInfo = TABLE_INFO.setProjectId(PROJECT);
    TableId tableId = TableId.of("", TABLE_ID.getDataset(), TABLE_ID.getTable());
    tableInfo.toBuilder().setTableId(tableId);
    when(bigqueryRpcMock.patchSkipExceptionTranslation(tableInfo.toPb(), EMPTY_RPC_OPTIONS))
        .thenReturn(tableInfo.toPb());
    BigQueryOptions bigQueryOptions = createBigQueryOptionsForProject(PROJECT, rpcFactoryMock);
    bigquery = bigQueryOptions.getService();
    Table table = bigquery.update(tableInfo);
    assertEquals(new Table(bigquery, new TableInfo.BuilderImpl(tableInfo)), table);
    verify(bigqueryRpcMock).patchSkipExceptionTranslation(tableInfo.toPb(), EMPTY_RPC_OPTIONS);
  }

  @Test
  void testUpdateTableWithSelectedFields() throws IOException {
    TableInfo updatedTableInfo = TABLE_INFO.toBuilder().setDescription("newDescription").build();
    TableInfo updatedTableInfoWithProject =
        TABLE_INFO_WITH_PROJECT.toBuilder().setDescription("newDescription").build();
    when(bigqueryRpcMock.patchSkipExceptionTranslation(
            eq(updatedTableInfoWithProject.toPb()), capturedOptions.capture()))
        .thenReturn(updatedTableInfoWithProject.toPb());
    bigquery = options.getService();
    Table table = bigquery.update(updatedTableInfo, TABLE_OPTION_FIELDS);
    String selector = (String) capturedOptions.getValue().get(TABLE_OPTION_FIELDS.getRpcOption());
    assertTrue(selector.contains("tableReference"));
    assertTrue(selector.contains("schema"));
    assertTrue(selector.contains("etag"));
    assertEquals(31, selector.length());
    assertEquals(
        new Table(bigquery, new TableInfo.BuilderImpl(updatedTableInfoWithProject)), table);
    verify(bigqueryRpcMock)
        .patchSkipExceptionTranslation(
            eq(updatedTableInfoWithProject.toPb()), capturedOptions.capture());
  }

  @Test
  void testUpdateTableWithAutoDetectSchema() throws IOException {
    TableInfo updatedTableInfo = TABLE_INFO.toBuilder().setDescription("newDescription").build();
    TableInfo updatedTableInfoWithProject =
        TABLE_INFO_WITH_PROJECT.toBuilder().setDescription("newDescription").build();
    when(bigqueryRpcMock.patchSkipExceptionTranslation(
            eq(updatedTableInfoWithProject.toPb()), capturedOptions.capture()))
        .thenReturn(updatedTableInfoWithProject.toPb());
    bigquery = options.getService();
    Table table = bigquery.update(updatedTableInfo, BigQuery.TableOption.autodetectSchema(true));
    Boolean selector =
        (Boolean) capturedOptions.getValue().get(BigQueryRpc.Option.AUTODETECT_SCHEMA);
    assertTrue(selector);
    assertEquals(
        new Table(bigquery, new TableInfo.BuilderImpl(updatedTableInfoWithProject)), table);
    verify(bigqueryRpcMock)
        .patchSkipExceptionTranslation(
            eq(updatedTableInfoWithProject.toPb()), capturedOptions.capture());
  }

  @Test
  void testInsertAllWithRowIdShouldRetry() throws IOException {
    Map<String, Object> row1 = ImmutableMap.<String, Object>of("field", "value1");
    Map<String, Object> row2 = ImmutableMap.<String, Object>of("field", "value2");
    List<RowToInsert> rows =
        ImmutableList.of(new RowToInsert("row1", row1), new RowToInsert("row2", row2));
    InsertAllRequest request =
        InsertAllRequest.newBuilder(TABLE_ID)
            .setRows(rows)
            .setSkipInvalidRows(false)
            .setIgnoreUnknownValues(true)
            .setTemplateSuffix("suffix")
            .build();
    TableDataInsertAllRequest requestPb =
        new TableDataInsertAllRequest()
            .setRows(
                Lists.transform(
                    rows,
                    new Function<RowToInsert, TableDataInsertAllRequest.Rows>() {
                      @Override
                      public TableDataInsertAllRequest.Rows apply(RowToInsert rowToInsert) {
                        return new TableDataInsertAllRequest.Rows()
                            .setInsertId(rowToInsert.getId())
                            .setJson(rowToInsert.getContent());
                      }
                    }))
            .setSkipInvalidRows(false)
            .setIgnoreUnknownValues(true)
            .setTemplateSuffix("suffix");
    TableDataInsertAllResponse responsePb =
        new TableDataInsertAllResponse()
            .setInsertErrors(
                ImmutableList.of(
                    new TableDataInsertAllResponse.InsertErrors()
                        .setIndex(0L)
                        .setErrors(ImmutableList.of(new ErrorProto().setMessage("ErrorMessage")))));
    when(bigqueryRpcMock.insertAllSkipExceptionTranslation(PROJECT, DATASET, TABLE, requestPb))
        .thenThrow(new BigQueryException(500, "InternalError"))
        .thenReturn(responsePb);
    bigquery =
        options.toBuilder()
            .setRetrySettings(ServiceOptions.getDefaultRetrySettings())
            .build()
            .getService();
    InsertAllResponse response = bigquery.insertAll(request);
    assertNotNull(response.getErrorsFor(0L));
    assertNull(response.getErrorsFor(1L));
    assertEquals(1, response.getErrorsFor(0L).size());
    assertEquals("ErrorMessage", response.getErrorsFor(0L).get(0).getMessage());
    verify(bigqueryRpcMock, times(2))
        .insertAllSkipExceptionTranslation(PROJECT, DATASET, TABLE, requestPb);
  }

  @Test
  void testInsertAllWithoutRowIdShouldNotRetry() {
    Map<String, Object> row1 = ImmutableMap.<String, Object>of("field", "value1");
    Map<String, Object> row2 = ImmutableMap.<String, Object>of("field", "value2");
    List<RowToInsert> rows = ImmutableList.of(RowToInsert.of(row1), RowToInsert.of(row2));
    InsertAllRequest request =
        InsertAllRequest.newBuilder(TABLE_ID)
            .setRows(rows)
            .setSkipInvalidRows(false)
            .setIgnoreUnknownValues(true)
            .setTemplateSuffix("suffix")
            .build();
    TableDataInsertAllRequest requestPb =
        new TableDataInsertAllRequest()
            .setRows(
                Lists.transform(
                    rows,
                    new Function<RowToInsert, TableDataInsertAllRequest.Rows>() {
                      @Override
                      public TableDataInsertAllRequest.Rows apply(RowToInsert rowToInsert) {
                        return new TableDataInsertAllRequest.Rows()
                            .setInsertId(rowToInsert.getId())
                            .setJson(rowToInsert.getContent());
                      }
                    }))
            .setSkipInvalidRows(false)
            .setIgnoreUnknownValues(true)
            .setTemplateSuffix("suffix");
    when(bigqueryRpcMock.insertAll(PROJECT, DATASET, TABLE, requestPb))
        .thenThrow(new BigQueryException(500, "InternalError"));
    bigquery =
        options.toBuilder()
            .setRetrySettings(ServiceOptions.getDefaultRetrySettings())
            .build()
            .getService();
    try {
      bigquery.insertAll(request);
      Assertions.fail();
    } catch (BigQueryException ex) {
      Assertions.assertNotNull(ex.getMessage());
    }
    verify(bigqueryRpcMock).insertAll(PROJECT, DATASET, TABLE, requestPb);
  }

  @Test
  void testInsertAllWithProject() throws IOException {
    Map<String, Object> row1 = ImmutableMap.<String, Object>of("field", "value1");
    Map<String, Object> row2 = ImmutableMap.<String, Object>of("field", "value2");
    List<RowToInsert> rows =
        ImmutableList.of(new RowToInsert("row1", row1), new RowToInsert("row2", row2));
    TableId tableId = TableId.of(OTHER_PROJECT, DATASET, TABLE);
    InsertAllRequest request =
        InsertAllRequest.newBuilder(tableId)
            .setRows(rows)
            .setSkipInvalidRows(false)
            .setIgnoreUnknownValues(true)
            .setTemplateSuffix("suffix")
            .build();
    TableDataInsertAllRequest requestPb =
        new TableDataInsertAllRequest()
            .setRows(
                Lists.transform(
                    rows,
                    new Function<RowToInsert, TableDataInsertAllRequest.Rows>() {
                      @Override
                      public TableDataInsertAllRequest.Rows apply(RowToInsert rowToInsert) {
                        return new TableDataInsertAllRequest.Rows()
                            .setInsertId(rowToInsert.getId())
                            .setJson(rowToInsert.getContent());
                      }
                    }))
            .setSkipInvalidRows(false)
            .setIgnoreUnknownValues(true)
            .setTemplateSuffix("suffix");
    TableDataInsertAllResponse responsePb =
        new TableDataInsertAllResponse()
            .setInsertErrors(
                ImmutableList.of(
                    new TableDataInsertAllResponse.InsertErrors()
                        .setIndex(0L)
                        .setErrors(ImmutableList.of(new ErrorProto().setMessage("ErrorMessage")))));
    when(bigqueryRpcMock.insertAllSkipExceptionTranslation(
            OTHER_PROJECT, DATASET, TABLE, requestPb))
        .thenReturn(responsePb);
    BigQueryOptions bigQueryOptions =
        createBigQueryOptionsForProject(OTHER_PROJECT, rpcFactoryMock);
    bigquery = bigQueryOptions.getService();
    InsertAllResponse response = bigquery.insertAll(request);
    assertNotNull(response.getErrorsFor(0L));
    assertNull(response.getErrorsFor(1L));
    assertEquals(1, response.getErrorsFor(0L).size());
    assertEquals("ErrorMessage", response.getErrorsFor(0L).get(0).getMessage());
    verify(bigqueryRpcMock)
        .insertAllSkipExceptionTranslation(OTHER_PROJECT, DATASET, TABLE, requestPb);
  }

  @Test
  void testInsertAllWithProjectInTable() throws IOException {
    Map<String, Object> row1 = ImmutableMap.<String, Object>of("field", "value1");
    Map<String, Object> row2 = ImmutableMap.<String, Object>of("field", "value2");
    List<RowToInsert> rows =
        ImmutableList.of(new RowToInsert("row1", row1), new RowToInsert("row2", row2));
    TableId tableId = TableId.of("project-different-from-option", DATASET, TABLE);
    InsertAllRequest request =
        InsertAllRequest.newBuilder(tableId)
            .setRows(rows)
            .setSkipInvalidRows(false)
            .setIgnoreUnknownValues(true)
            .setTemplateSuffix("suffix")
            .build();
    TableDataInsertAllRequest requestPb =
        new TableDataInsertAllRequest()
            .setRows(
                Lists.transform(
                    rows,
                    new Function<RowToInsert, TableDataInsertAllRequest.Rows>() {
                      @Override
                      public TableDataInsertAllRequest.Rows apply(RowToInsert rowToInsert) {
                        return new TableDataInsertAllRequest.Rows()
                            .setInsertId(rowToInsert.getId())
                            .setJson(rowToInsert.getContent());
                      }
                    }))
            .setSkipInvalidRows(false)
            .setIgnoreUnknownValues(true)
            .setTemplateSuffix("suffix");
    TableDataInsertAllResponse responsePb =
        new TableDataInsertAllResponse()
            .setInsertErrors(
                ImmutableList.of(
                    new TableDataInsertAllResponse.InsertErrors()
                        .setIndex(0L)
                        .setErrors(ImmutableList.of(new ErrorProto().setMessage("ErrorMessage")))));
    when(bigqueryRpcMock.insertAllSkipExceptionTranslation(
            "project-different-from-option", DATASET, TABLE, requestPb))
        .thenReturn(responsePb);
    BigQueryOptions bigQueryOptions =
        createBigQueryOptionsForProject(OTHER_PROJECT, rpcFactoryMock);
    bigquery = bigQueryOptions.getService();
    InsertAllResponse response = bigquery.insertAll(request);
    assertNotNull(response.getErrorsFor(0L));
    assertNull(response.getErrorsFor(1L));
    assertEquals(1, response.getErrorsFor(0L).size());
    assertEquals("ErrorMessage", response.getErrorsFor(0L).get(0).getMessage());
    verify(bigqueryRpcMock)
        .insertAllSkipExceptionTranslation(
            "project-different-from-option", DATASET, TABLE, requestPb);
  }

  @Test
  void testListTableData() throws IOException {
    when(bigqueryRpcMock.listTableDataSkipExceptionTranslation(
            PROJECT, DATASET, TABLE, EMPTY_RPC_OPTIONS))
        .thenReturn(TABLE_DATA_PB);
    bigquery = options.getService();
    Page<FieldValueList> page = bigquery.listTableData(DATASET, TABLE);
    assertEquals(CURSOR, page.getNextPageToken());
    assertArrayEquals(TABLE_DATA.toArray(), Iterables.toArray(page.getValues(), List.class));
    verify(bigqueryRpcMock)
        .listTableDataSkipExceptionTranslation(PROJECT, DATASET, TABLE, EMPTY_RPC_OPTIONS);
  }

  @Test
  void testListTableDataWithInt64TimestampFormat() throws IOException {
    TableDataList tableDataPb =
        new TableDataList()
            .setTotalRows(1L)
            .setRows(
                ImmutableList.of(
                    new TableRow()
                        .setF(ImmutableList.of(new TableCell().setV("253402300799999999")))));
    when(bigqueryRpcMock.listTableDataSkipExceptionTranslation(
            PROJECT, DATASET, TABLE, EMPTY_RPC_OPTIONS))
        .thenReturn(tableDataPb);
    bigquery =
        options.toBuilder()
            .setDataFormatOptions(
                DataFormatOptions.newBuilder()
                    .timestampFormatOptions(DataFormatOptions.TimestampFormatOptions.INT64)
                    .build())
            .build()
            .getService();

    Page<FieldValueList> page = bigquery.listTableData(DATASET, TABLE);
    assertEquals(
        253402300799999999L, page.getValues().iterator().next().get(0).getTimestampValue());
    verify(bigqueryRpcMock)
        .listTableDataSkipExceptionTranslation(PROJECT, DATASET, TABLE, EMPTY_RPC_OPTIONS);
  }

  @Test
  void testListTableDataFromTableId() throws IOException {
    when(bigqueryRpcMock.listTableDataSkipExceptionTranslation(
            PROJECT, DATASET, TABLE, EMPTY_RPC_OPTIONS))
        .thenReturn(TABLE_DATA_PB);
    bigquery = options.getService();
    Page<FieldValueList> page = bigquery.listTableData(TableId.of(DATASET, TABLE));
    assertEquals(CURSOR, page.getNextPageToken());
    assertArrayEquals(TABLE_DATA.toArray(), Iterables.toArray(page.getValues(), List.class));
    verify(bigqueryRpcMock)
        .listTableDataSkipExceptionTranslation(PROJECT, DATASET, TABLE, EMPTY_RPC_OPTIONS);
  }

  @Test
  void testListTableDataFromTableIdWithProject() throws IOException {
    TableId tableId = TABLE_ID.setProjectId(OTHER_PROJECT);
    when(bigqueryRpcMock.listTableDataSkipExceptionTranslation(
            OTHER_PROJECT, DATASET, TABLE, EMPTY_RPC_OPTIONS))
        .thenReturn(TABLE_DATA_PB);
    BigQueryOptions bigQueryOptions = createBigQueryOptionsForProject(PROJECT, rpcFactoryMock);
    bigquery = bigQueryOptions.getService();
    Page<FieldValueList> page = bigquery.listTableData(tableId);
    assertEquals(CURSOR, page.getNextPageToken());
    assertArrayEquals(TABLE_DATA.toArray(), Iterables.toArray(page.getValues(), List.class));
    verify(bigqueryRpcMock)
        .listTableDataSkipExceptionTranslation(OTHER_PROJECT, DATASET, TABLE, EMPTY_RPC_OPTIONS);
  }

  @Test
  void testListTableDataWithOptions() throws IOException {
    when(bigqueryRpcMock.listTableDataSkipExceptionTranslation(
            PROJECT, DATASET, TABLE, TABLE_DATA_LIST_OPTIONS))
        .thenReturn(TABLE_DATA_PB);
    bigquery = options.getService();
    Page<FieldValueList> page =
        bigquery.listTableData(
            DATASET,
            TABLE,
            TABLE_DATA_LIST_PAGE_SIZE,
            TABLE_DATA_LIST_PAGE_TOKEN,
            TABLE_DATA_LIST_START_INDEX);
    assertEquals(CURSOR, page.getNextPageToken());
    assertArrayEquals(TABLE_DATA.toArray(), Iterables.toArray(page.getValues(), List.class));
    verify(bigqueryRpcMock)
        .listTableDataSkipExceptionTranslation(PROJECT, DATASET, TABLE, TABLE_DATA_LIST_OPTIONS);
  }

  @Test
  void testListTableDataWithNextPage() throws IOException {
    doReturn(TABLE_DATA_PB)
        .when(bigqueryRpcMock)
        .listTableDataSkipExceptionTranslation(PROJECT, DATASET, TABLE, TABLE_DATA_LIST_OPTIONS);
    bigquery = options.getService();
    TableResult page =
        bigquery.listTableData(
            DATASET,
            TABLE,
            TABLE_DATA_LIST_PAGE_SIZE,
            TABLE_DATA_LIST_PAGE_TOKEN,
            TABLE_DATA_LIST_START_INDEX);
    assertEquals(CURSOR, page.getNextPageToken());
    verify(bigqueryRpcMock)
        .listTableDataSkipExceptionTranslation(PROJECT, DATASET, TABLE, TABLE_DATA_LIST_OPTIONS);
    assertArrayEquals(TABLE_DATA.toArray(), Iterables.toArray(page.getValues(), List.class));
    Map<BigQueryRpc.Option, ?> SECOND_TABLE_DATA_LIST_OPTIONS =
        ImmutableMap.of(BigQueryRpc.Option.PAGE_TOKEN, CURSOR, BigQueryRpc.Option.START_INDEX, 0L);
    doReturn(
            new TableDataList()
                .setPageToken(null)
                .setTotalRows(1L)
                .setRows(
                    ImmutableList.of(
                        new TableRow().setF(ImmutableList.of(new TableCell().setV("Value3"))),
                        new TableRow().setF(ImmutableList.of(new TableCell().setV("Value4"))))))
        .when(bigqueryRpcMock)
        .listTableDataSkipExceptionTranslation(
            PROJECT, DATASET, TABLE, SECOND_TABLE_DATA_LIST_OPTIONS);
    assertTrue(page.hasNextPage());
    page = page.getNextPage();
    assertNull(page.getNextPageToken());
    verify(bigqueryRpcMock)
        .listTableDataSkipExceptionTranslation(
            PROJECT, DATASET, TABLE, SECOND_TABLE_DATA_LIST_OPTIONS);
  }

  // The "minimally initialized" Job that lets Job.fromPb run without throwing.
  private static com.google.api.services.bigquery.model.Job newJobPb() {
    return new com.google.api.services.bigquery.model.Job()
        .setConfiguration(
            new com.google.api.services.bigquery.model.JobConfiguration()
                .setQuery(new JobConfigurationQuery().setQuery("FOO")));
  }

  @Test
  void testCreateJobSuccess() throws IOException {
    String id = "testCreateJobSuccess-id";
    JobId jobId = JobId.of(id);
    String query = "SELECT * in FOO";

    when(bigqueryRpcMock.createSkipExceptionTranslation(
            jobCapture.capture(), eq(EMPTY_RPC_OPTIONS)))
        .thenReturn(newJobPb());

    bigquery = options.getService();
    assertThat(bigquery.create(JobInfo.of(jobId, QueryJobConfiguration.of(query)))).isNotNull();
    assertThat(jobCapture.getValue().getJobReference().getJobId()).isEqualTo(id);
    verify(bigqueryRpcMock)
        .createSkipExceptionTranslation(jobCapture.capture(), eq(EMPTY_RPC_OPTIONS));
  }

  @Test
  void testCreateJobFailureShouldRetryExceptionHandlerExceptions() throws IOException {
    when(bigqueryRpcMock.createSkipExceptionTranslation(
            jobCapture.capture(), eq(EMPTY_RPC_OPTIONS)))
        .thenThrow(new UnknownHostException())
        .thenThrow(new ConnectException())
        .thenReturn(newJobPb());

    bigquery = options.getService();
    bigquery =
        options.toBuilder()
            .setRetrySettings(ServiceOptions.getDefaultRetrySettings())
            .build()
            .getService();

    ((BigQueryImpl) bigquery).create(JobInfo.of(QUERY_JOB_CONFIGURATION_FOR_DMLQUERY));
    verify(bigqueryRpcMock, times(3))
        .createSkipExceptionTranslation(jobCapture.capture(), eq(EMPTY_RPC_OPTIONS));
  }

  @Test
  void testCreateJobFailureShouldRetry() throws IOException {
    when(bigqueryRpcMock.createSkipExceptionTranslation(
            jobCapture.capture(), eq(EMPTY_RPC_OPTIONS)))
        .thenThrow(new BigQueryException(500, "InternalError"))
        .thenThrow(new BigQueryException(502, "Bad Gateway"))
        .thenThrow(new BigQueryException(503, "Service Unavailable"))
        .thenThrow(
            new BigQueryException(
                400, RATE_LIMIT_ERROR_MSG)) // retrial on based on RATE_LIMIT_EXCEEDED_MSG
        .thenThrow(new BigQueryException(200, RATE_LIMIT_ERROR_MSG))
        .thenReturn(newJobPb());

    bigquery = options.getService();
    bigquery =
        options.toBuilder()
            .setRetrySettings(ServiceOptions.getDefaultRetrySettings())
            .build()
            .getService();

    ((BigQueryImpl) bigquery).create(JobInfo.of(QUERY_JOB_CONFIGURATION_FOR_DMLQUERY));
    verify(bigqueryRpcMock, times(6))
        .createSkipExceptionTranslation(jobCapture.capture(), eq(EMPTY_RPC_OPTIONS));
  }

  @Test
  void testCreateJobWithBigQueryRetryConfigFailureShouldRetry() throws IOException {
    // Validate create job with BigQueryRetryConfig that retries on rate limit error message.
    JobOption bigQueryRetryConfigOption =
        JobOption.bigQueryRetryConfig(
            BigQueryRetryConfig.newBuilder()
                .retryOnMessage(BigQueryErrorMessages.RATE_LIMIT_EXCEEDED_MSG)
                .retryOnMessage(BigQueryErrorMessages.JOB_RATE_LIMIT_EXCEEDED_MSG)
                .retryOnRegEx(BigQueryErrorMessages.RetryRegExPatterns.RATE_LIMIT_EXCEEDED_REGEX)
                .build());

    Map<BigQueryRpc.Option, ?> bigQueryRpcOptions = optionMap(bigQueryRetryConfigOption);
    when(bigqueryRpcMock.createSkipExceptionTranslation(
            jobCapture.capture(), eq(bigQueryRpcOptions)))
        .thenThrow(
            new BigQueryException(
                400, RATE_LIMIT_ERROR_MSG)) // retrial on based on RATE_LIMIT_EXCEEDED_MSG
        .thenThrow(new BigQueryException(200, RATE_LIMIT_ERROR_MSG))
        .thenReturn(newJobPb());

    bigquery = options.getService();
    bigquery =
        options.toBuilder()
            .setRetrySettings(ServiceOptions.getDefaultRetrySettings())
            .build()
            .getService();

    ((BigQueryImpl) bigquery)
        .create(JobInfo.of(QUERY_JOB_CONFIGURATION_FOR_DMLQUERY), bigQueryRetryConfigOption);
    verify(bigqueryRpcMock, times(3))
        .createSkipExceptionTranslation(jobCapture.capture(), eq(bigQueryRpcOptions));
  }

  @Test
  void testCreateJobWithBigQueryRetryConfigFailureShouldNotRetry() throws IOException {
    // Validate create job with BigQueryRetryConfig that does not retry on rate limit error message.
    JobOption bigQueryRetryConfigOption =
        JobOption.bigQueryRetryConfig(BigQueryRetryConfig.newBuilder().build());

    Map<BigQueryRpc.Option, ?> bigQueryRpcOptions = optionMap(bigQueryRetryConfigOption);
    when(bigqueryRpcMock.createSkipExceptionTranslation(
            jobCapture.capture(), eq(bigQueryRpcOptions)))
        .thenThrow(new BigQueryException(400, RATE_LIMIT_ERROR_MSG));

    // Job create will attempt to retrieve the job even in the case when the job is created in a
    // returned failure.
    when(bigqueryRpcMock.getJobSkipExceptionTranslation(
            nullable(String.class), nullable(String.class), nullable(String.class), any()))
        .thenThrow(new BigQueryException(500, "InternalError"));

    bigquery = options.getService();
    bigquery =
        options.toBuilder()
            .setRetrySettings(ServiceOptions.getDefaultRetrySettings())
            .build()
            .getService();

    BigQueryException e =
        Assertions.assertThrows(
            BigQueryException.class,
            () ->
                ((BigQueryImpl) bigquery)
                    .create(
                        JobInfo.of(QUERY_JOB_CONFIGURATION_FOR_DMLQUERY),
                        bigQueryRetryConfigOption));
    assertNotNull(e.getMessage());
    // Verify that getQueryResults is attempted only once and not retried since the error message
    // does not match.
    verify(bigqueryRpcMock, times(1))
        .createSkipExceptionTranslation(jobCapture.capture(), eq(bigQueryRpcOptions));
  }

  @Test
  void testCreateJobWithRetryOptionsFailureShouldRetry() throws IOException {
    // Validate create job with RetryOptions.
    JobOption retryOptions = JobOption.retryOptions(RetryOption.maxAttempts(4));
    Map<BigQueryRpc.Option, ?> bigQueryRpcOptions = optionMap(retryOptions);
    when(bigqueryRpcMock.createSkipExceptionTranslation(
            jobCapture.capture(), eq(bigQueryRpcOptions)))
        .thenThrow(new BigQueryException(500, "InternalError"))
        .thenThrow(new BigQueryException(502, "Bad Gateway"))
        .thenThrow(new BigQueryException(503, "Service Unavailable"))
        .thenReturn(newJobPb());

    bigquery = options.getService();
    bigquery =
        options.toBuilder()
            .setRetrySettings(ServiceOptions.getDefaultRetrySettings())
            .build()
            .getService();

    ((BigQueryImpl) bigquery)
        .create(JobInfo.of(QUERY_JOB_CONFIGURATION_FOR_DMLQUERY), retryOptions);
    verify(bigqueryRpcMock, times(4))
        .createSkipExceptionTranslation(jobCapture.capture(), eq(bigQueryRpcOptions));
  }

  @Test
  void testCreateJobWithRetryOptionsFailureShouldNotRetry() throws IOException {
    // Validate create job with RetryOptions that only attempts once (no retry).
    JobOption retryOptions = JobOption.retryOptions(RetryOption.maxAttempts(1));
    Map<BigQueryRpc.Option, ?> bigQueryRpcOptions = optionMap(retryOptions);
    when(bigqueryRpcMock.createSkipExceptionTranslation(
            jobCapture.capture(), eq(bigQueryRpcOptions)))
        .thenThrow(new BigQueryException(500, "InternalError"))
        .thenReturn(newJobPb());

    // Job create will attempt to retrieve the job even in the case when the job is created in a
    // returned failure.
    when(bigqueryRpcMock.getJobSkipExceptionTranslation(
            nullable(String.class), nullable(String.class), nullable(String.class), any()))
        .thenThrow(new BigQueryException(500, "InternalError"));

    bigquery = options.getService();
    bigquery =
        options.toBuilder()
            .setRetrySettings(ServiceOptions.getDefaultRetrySettings())
            .build()
            .getService();

    BigQueryException e =
        Assertions.assertThrows(
            BigQueryException.class,
            () ->
                ((BigQueryImpl) bigquery)
                    .create(JobInfo.of(QUERY_JOB_CONFIGURATION_FOR_DMLQUERY), retryOptions));
    assertNotNull(e.getMessage());
    verify(bigqueryRpcMock, times(1))
        .createSkipExceptionTranslation(jobCapture.capture(), eq(bigQueryRpcOptions));
  }

  @Test
  void testCreateJobWithSelectedFields() throws IOException {
    when(bigqueryRpcMock.createSkipExceptionTranslation(
            any(com.google.api.services.bigquery.model.Job.class), capturedOptions.capture()))
        .thenReturn(newJobPb());

    JobOption jobOptions = JobOption.fields(USER_EMAIL);

    bigquery = options.getService();
    bigquery.create(JobInfo.of(QueryJobConfiguration.of("SOME QUERY")), jobOptions);
    String selector = (String) capturedOptions.getValue().get(jobOptions.getRpcOption());

    // jobReference and configuration are always sent; the RPC call won't succeed otherwise.
    assertThat(selector.split(","))
        .asList()
        .containsExactly("jobReference", "configuration", "user_email");
    verify(bigqueryRpcMock)
        .createSkipExceptionTranslation(
            any(com.google.api.services.bigquery.model.Job.class), capturedOptions.capture());
  }

  @Test
  void testCreateJobNoGet() throws IOException {
    String id = "testCreateJobNoGet-id";
    JobId jobId = JobId.of(id);
    String query = "SELECT * in FOO";

    when(bigqueryRpcMock.createSkipExceptionTranslation(
            jobCapture.capture(), eq(EMPTY_RPC_OPTIONS)))
        .thenThrow(new BigQueryException(409, "already exists, for some reason"));

    bigquery = options.getService();
    BigQueryException e =
        Assertions.assertThrows(
            BigQueryException.class,
            () -> bigquery.create(JobInfo.of(jobId, QueryJobConfiguration.of(query))));
    assertThat(jobCapture.getValue().getJobReference().getJobId()).isEqualTo(id);
    verify(bigqueryRpcMock)
        .createSkipExceptionTranslation(jobCapture.capture(), eq(EMPTY_RPC_OPTIONS));
  }

  @Test
  void testCreateJobTryGet() throws IOException {
    final String id = "testCreateJobTryGet-id";
    String query = "SELECT * in FOO";
    Supplier<JobId> idProvider =
        new Supplier<JobId>() {
          @Override
          public JobId get() {
            return JobId.of(id);
          }
        };

    when(bigqueryRpcMock.createSkipExceptionTranslation(
            jobCapture.capture(), eq(EMPTY_RPC_OPTIONS)))
        .thenThrow(new BigQueryException(409, "already exists, for some reason"));
    when(bigqueryRpcMock.getJobSkipExceptionTranslation(
            any(String.class), eq(id), eq((String) null), eq(EMPTY_RPC_OPTIONS)))
        .thenReturn(newJobPb());

    bigquery = options.getService();
    ((BigQueryImpl) bigquery).create(JobInfo.of(QueryJobConfiguration.of(query)), idProvider);
    assertThat(jobCapture.getValue().getJobReference().getJobId()).isEqualTo(id);
    verify(bigqueryRpcMock)
        .createSkipExceptionTranslation(jobCapture.capture(), eq(EMPTY_RPC_OPTIONS));
    verify(bigqueryRpcMock)
        .getJobSkipExceptionTranslation(
            any(String.class), eq(id), eq((String) null), eq(EMPTY_RPC_OPTIONS));
  }

  @Test
  void testCreateJobTryGetNotRandom() throws IOException {
    Map<BigQueryRpc.Option, ?> withStatisticOption = optionMap(JobOption.fields(STATISTICS));
    final String id = "testCreateJobTryGet-id";
    String query = "SELECT * in FOO";

    when(bigqueryRpcMock.createSkipExceptionTranslation(
            jobCapture.capture(), eq(EMPTY_RPC_OPTIONS)))
        .thenThrow(
            new BigQueryException(
                409,
                "already exists, for some reason",
                new RuntimeException("Already Exists: Job")));
    when(bigqueryRpcMock.getJobSkipExceptionTranslation(
            any(String.class), eq(id), eq((String) null), eq(withStatisticOption)))
        .thenReturn(
            newJobPb()
                .setId(id)
                .setStatistics(new JobStatistics().setCreationTime(System.currentTimeMillis())));

    bigquery = options.getService();
    Job job =
        ((BigQueryImpl) bigquery).create(JobInfo.of(JobId.of(id), QueryJobConfiguration.of(query)));
    assertThat(job).isNotNull();
    assertThat(jobCapture.getValue().getJobReference().getJobId()).isEqualTo(id);
    verify(bigqueryRpcMock)
        .createSkipExceptionTranslation(jobCapture.capture(), eq(EMPTY_RPC_OPTIONS));
    verify(bigqueryRpcMock)
        .getJobSkipExceptionTranslation(
            any(String.class), eq(id), eq((String) null), eq(withStatisticOption));
  }

  @Test
  void testCreateJobWithProjectId() throws IOException {
    JobInfo jobInfo =
        JobInfo.newBuilder(QUERY_JOB_CONFIGURATION.setProjectId(OTHER_PROJECT))
            .setJobId(JobId.of(OTHER_PROJECT, JOB))
            .build();
    when(bigqueryRpcMock.createSkipExceptionTranslation(
            eq(jobInfo.toPb()), capturedOptions.capture()))
        .thenReturn(jobInfo.toPb());
    BigQueryOptions bigQueryOptions =
        createBigQueryOptionsForProject(OTHER_PROJECT, rpcFactoryMock);
    bigquery = bigQueryOptions.getService();
    Job job = bigquery.create(jobInfo, JOB_OPTION_FIELDS);
    assertEquals(new Job(bigquery, new JobInfo.BuilderImpl(jobInfo)), job);
    String selector = (String) capturedOptions.getValue().get(JOB_OPTION_FIELDS.getRpcOption());
    assertTrue(selector.contains("jobReference"));
    assertTrue(selector.contains("configuration"));
    assertTrue(selector.contains("user_email"));
    assertEquals(37, selector.length());
    verify(bigqueryRpcMock)
        .createSkipExceptionTranslation(eq(jobInfo.toPb()), capturedOptions.capture());
  }

  @Test
  void testDeleteJob() throws IOException {
    JobId jobId = JobId.newBuilder().setJob(JOB).setProject(PROJECT).setLocation(LOCATION).build();
    when(bigqueryRpcMock.deleteJobSkipExceptionTranslation(PROJECT, JOB, LOCATION))
        .thenReturn(true);
    bigquery = options.getService();
    assertTrue(bigquery.delete(jobId));
    verify(bigqueryRpcMock).deleteJobSkipExceptionTranslation(PROJECT, JOB, LOCATION);
  }

  @Test
  void testGetJob() throws IOException {
    when(bigqueryRpcMock.getJobSkipExceptionTranslation(PROJECT, JOB, null, EMPTY_RPC_OPTIONS))
        .thenReturn(COMPLETE_COPY_JOB.toPb());
    bigquery = options.getService();
    Job job = bigquery.getJob(JOB);
    assertEquals(new Job(bigquery, new JobInfo.BuilderImpl(COMPLETE_COPY_JOB)), job);
    verify(bigqueryRpcMock).getJobSkipExceptionTranslation(PROJECT, JOB, null, EMPTY_RPC_OPTIONS);
  }

  @Test
  void testGetJobWithLocation() throws IOException {
    when(bigqueryRpcMock.getJobSkipExceptionTranslation(PROJECT, JOB, LOCATION, EMPTY_RPC_OPTIONS))
        .thenReturn(COMPLETE_COPY_JOB.toPb());
    BigQueryOptions options = createBigQueryOptionsForProjectWithLocation(PROJECT, rpcFactoryMock);
    bigquery = options.getService();
    Job job = bigquery.getJob(JOB);
    assertEquals(new Job(bigquery, new JobInfo.BuilderImpl(COMPLETE_COPY_JOB)), job);
    verify(bigqueryRpcMock)
        .getJobSkipExceptionTranslation(PROJECT, JOB, LOCATION, EMPTY_RPC_OPTIONS);
  }

  @Test
  void testGetJobNotFoundWhenThrowIsDisabled() throws IOException {
    when(bigqueryRpcMock.getJobSkipExceptionTranslation(PROJECT, JOB, null, EMPTY_RPC_OPTIONS))
        .thenReturn(COMPLETE_COPY_JOB.toPb());
    options.setThrowNotFound(false);
    bigquery = options.getService();
    Job job = bigquery.getJob(JOB);
    assertEquals(new Job(bigquery, new JobInfo.BuilderImpl(COMPLETE_COPY_JOB)), job);
    verify(bigqueryRpcMock).getJobSkipExceptionTranslation(PROJECT, JOB, null, EMPTY_RPC_OPTIONS);
  }

  @Test
  void testGetJobNotFoundWhenThrowIsEnabled() throws IOException {
    when(bigqueryRpcMock.getJobSkipExceptionTranslation(
            PROJECT, "job-not-found", null, EMPTY_RPC_OPTIONS))
        .thenThrow(new IOException("Job not found"));
    options.setThrowNotFound(true);
    bigquery = options.getService();
    BigQueryException ex =
        Assertions.assertThrows(BigQueryException.class, () -> bigquery.getJob("job-not-found"));
    Assertions.assertNotNull(ex.getMessage());
    verify(bigqueryRpcMock)
        .getJobSkipExceptionTranslation(PROJECT, "job-not-found", null, EMPTY_RPC_OPTIONS);
  }

  @Test
  void testGetJobFromJobId() throws IOException {
    when(bigqueryRpcMock.getJobSkipExceptionTranslation(PROJECT, JOB, null, EMPTY_RPC_OPTIONS))
        .thenReturn(COMPLETE_COPY_JOB.toPb());
    bigquery = options.getService();
    Job job = bigquery.getJob(JobId.of(JOB));
    assertEquals(new Job(bigquery, new JobInfo.BuilderImpl(COMPLETE_COPY_JOB)), job);
    verify(bigqueryRpcMock).getJobSkipExceptionTranslation(PROJECT, JOB, null, EMPTY_RPC_OPTIONS);
  }

  @Test
  void testGetJobFromJobIdWithLocation() throws IOException {
    when(bigqueryRpcMock.getJobSkipExceptionTranslation(PROJECT, JOB, LOCATION, EMPTY_RPC_OPTIONS))
        .thenReturn(COMPLETE_COPY_JOB.toPb());
    BigQueryOptions options = createBigQueryOptionsForProjectWithLocation(PROJECT, rpcFactoryMock);
    bigquery = options.getService();
    Job job = bigquery.getJob(JobId.of(JOB));
    assertEquals(new Job(bigquery, new JobInfo.BuilderImpl(COMPLETE_COPY_JOB)), job);
    verify(bigqueryRpcMock)
        .getJobSkipExceptionTranslation(PROJECT, JOB, LOCATION, EMPTY_RPC_OPTIONS);
  }

  @Test
  void testGetJobFromJobIdWithProject() throws IOException {
    JobId jobId = JobId.of(OTHER_PROJECT, JOB);
    JobInfo jobInfo = COPY_JOB.setProjectId(OTHER_PROJECT);
    when(bigqueryRpcMock.getJobSkipExceptionTranslation(
            OTHER_PROJECT, JOB, null, EMPTY_RPC_OPTIONS))
        .thenReturn(jobInfo.toPb());
    bigquery = options.getService();
    Job job = bigquery.getJob(jobId);
    assertEquals(new Job(bigquery, new JobInfo.BuilderImpl(jobInfo)), job);
    verify(bigqueryRpcMock)
        .getJobSkipExceptionTranslation(OTHER_PROJECT, JOB, null, EMPTY_RPC_OPTIONS);
  }

  @Test
  void testGetJobFromJobIdWithProjectWithLocation() throws IOException {
    JobId jobId = JobId.of(OTHER_PROJECT, JOB);
    JobInfo jobInfo = COPY_JOB.setProjectId(OTHER_PROJECT);
    when(bigqueryRpcMock.getJobSkipExceptionTranslation(
            OTHER_PROJECT, JOB, LOCATION, EMPTY_RPC_OPTIONS))
        .thenReturn(jobInfo.toPb());
    BigQueryOptions options = createBigQueryOptionsForProjectWithLocation(PROJECT, rpcFactoryMock);
    bigquery = options.getService();
    Job job = bigquery.getJob(jobId);
    assertEquals(new Job(bigquery, new JobInfo.BuilderImpl(jobInfo)), job);
    verify(bigqueryRpcMock)
        .getJobSkipExceptionTranslation(OTHER_PROJECT, JOB, LOCATION, EMPTY_RPC_OPTIONS);
  }

  @Test
  void testListJobs() throws IOException {
    bigquery = options.getService();
    ImmutableList<Job> jobList =
        ImmutableList.of(
            new Job(bigquery, new JobInfo.BuilderImpl(COMPLETE_QUERY_JOB)),
            new Job(bigquery, new JobInfo.BuilderImpl(COMPLETE_LOAD_JOB)));
    Tuple<String, Iterable<com.google.api.services.bigquery.model.Job>> result =
        Tuple.of(
            CURSOR,
            Iterables.transform(
                jobList,
                new Function<Job, com.google.api.services.bigquery.model.Job>() {
                  @Override
                  public com.google.api.services.bigquery.model.Job apply(Job job) {
                    return job.toPb();
                  }
                }));
    when(bigqueryRpcMock.listJobsSkipExceptionTranslation(PROJECT, EMPTY_RPC_OPTIONS))
        .thenReturn(result);
    Page<Job> page = bigquery.listJobs();
    assertEquals(CURSOR, page.getNextPageToken());
    assertArrayEquals(jobList.toArray(), Iterables.toArray(page.getValues(), Job.class));
    verify(bigqueryRpcMock).listJobsSkipExceptionTranslation(PROJECT, EMPTY_RPC_OPTIONS);
  }

  @Test
  void testListJobsWithOptions() throws IOException {
    bigquery = options.getService();
    ImmutableList<Job> jobList =
        ImmutableList.of(
            new Job(bigquery, new JobInfo.BuilderImpl(COMPLETE_QUERY_JOB)),
            new Job(bigquery, new JobInfo.BuilderImpl(COMPLETE_LOAD_JOB)));
    Tuple<String, Iterable<com.google.api.services.bigquery.model.Job>> result =
        Tuple.of(
            CURSOR,
            Iterables.transform(
                jobList,
                new Function<Job, com.google.api.services.bigquery.model.Job>() {
                  @Override
                  public com.google.api.services.bigquery.model.Job apply(Job job) {
                    return job.toPb();
                  }
                }));
    when(bigqueryRpcMock.listJobsSkipExceptionTranslation(PROJECT, JOB_LIST_OPTIONS))
        .thenReturn(result);
    Page<Job> page =
        bigquery.listJobs(
            JOB_LIST_ALL_USERS, JOB_LIST_STATE_FILTER, JOB_LIST_PAGE_TOKEN, JOB_LIST_PAGE_SIZE);
    assertEquals(CURSOR, page.getNextPageToken());
    assertArrayEquals(jobList.toArray(), Iterables.toArray(page.getValues(), Job.class));
    verify(bigqueryRpcMock).listJobsSkipExceptionTranslation(PROJECT, JOB_LIST_OPTIONS);
  }

  @Test
  void testListJobsWithSelectedFields() throws IOException {
    bigquery = options.getService();
    ImmutableList<Job> jobList =
        ImmutableList.of(
            new Job(bigquery, new JobInfo.BuilderImpl(COMPLETE_QUERY_JOB)),
            new Job(bigquery, new JobInfo.BuilderImpl(COMPLETE_LOAD_JOB)));
    Tuple<String, Iterable<com.google.api.services.bigquery.model.Job>> result =
        Tuple.of(
            CURSOR,
            Iterables.transform(
                jobList,
                new Function<Job, com.google.api.services.bigquery.model.Job>() {
                  @Override
                  public com.google.api.services.bigquery.model.Job apply(Job job) {
                    return job.toPb();
                  }
                }));
    when(bigqueryRpcMock.listJobsSkipExceptionTranslation(eq(PROJECT), capturedOptions.capture()))
        .thenReturn(result);
    Page<Job> page = bigquery.listJobs(JOB_LIST_OPTION_FIELD);
    assertEquals(CURSOR, page.getNextPageToken());
    assertArrayEquals(jobList.toArray(), Iterables.toArray(page.getValues(), Job.class));
    String selector = (String) capturedOptions.getValue().get(JOB_OPTION_FIELDS.getRpcOption());
    assertTrue(selector.contains("nextPageToken,jobs("));
    assertTrue(selector.contains("configuration"));
    assertTrue(selector.contains("jobReference"));
    assertTrue(selector.contains("statistics"));
    assertTrue(selector.contains("state"));
    assertTrue(selector.contains("errorResult"));
    assertTrue(selector.contains(")"));
    assertEquals(75, selector.length());
    verify(bigqueryRpcMock)
        .listJobsSkipExceptionTranslation(eq(PROJECT), capturedOptions.capture());
  }

  @Test
  void testCancelJob() throws IOException {
    when(bigqueryRpcMock.cancelSkipExceptionTranslation(PROJECT, JOB, null)).thenReturn(true);
    bigquery = options.getService();
    assertTrue(bigquery.cancel(JOB));
    verify(bigqueryRpcMock).cancelSkipExceptionTranslation(PROJECT, JOB, null);
  }

  @Test
  void testCancelJobFromJobId() throws IOException {
    when(bigqueryRpcMock.cancelSkipExceptionTranslation(PROJECT, JOB, null)).thenReturn(true);
    bigquery = options.getService();
    assertTrue(bigquery.cancel(JobId.of(PROJECT, JOB)));
    verify(bigqueryRpcMock).cancelSkipExceptionTranslation(PROJECT, JOB, null);
  }

  @Test
  void testCancelJobFromJobIdWithProject() throws IOException {
    JobId jobId = JobId.of(OTHER_PROJECT, JOB);
    when(bigqueryRpcMock.cancelSkipExceptionTranslation(OTHER_PROJECT, JOB, null)).thenReturn(true);
    bigquery = options.getService();
    assertTrue(bigquery.cancel(jobId));
    verify(bigqueryRpcMock).cancelSkipExceptionTranslation(OTHER_PROJECT, JOB, null);
  }

  @Test
  void testQueryRequestCompleted() throws InterruptedException, IOException {
    JobId queryJob = JobId.of(PROJECT, JOB);
    com.google.api.services.bigquery.model.Job jobResponsePb =
        new com.google.api.services.bigquery.model.Job()
            .setConfiguration(QUERY_JOB_CONFIGURATION_FOR_QUERY.toPb())
            .setJobReference(queryJob.toPb())
            .setId(JOB)
            .setStatus(new com.google.api.services.bigquery.model.JobStatus().setState("DONE"));
    jobResponsePb.getConfiguration().getQuery().setDestinationTable(TABLE_ID.toPb());
    GetQueryResultsResponse responsePb =
        new GetQueryResultsResponse()
            .setJobReference(queryJob.toPb())
            .setRows(ImmutableList.of(TABLE_ROW))
            .setJobComplete(true)
            .setCacheHit(false)
            .setPageToken(CURSOR)
            .setTotalBytesProcessed(42L)
            .setTotalRows(BigInteger.valueOf(1L))
            .setSchema(TABLE_SCHEMA.toPb());

    when(bigqueryRpcMock.createSkipExceptionTranslation(
            JOB_INFO.toPb(), Collections.<BigQueryRpc.Option, Object>emptyMap()))
        .thenReturn(jobResponsePb);
    when(bigqueryRpcMock.getQueryResultsSkipExceptionTranslation(
            PROJECT, JOB, null, optionMap(Job.DEFAULT_QUERY_WAIT_OPTIONS)))
        .thenReturn(responsePb);
    when(bigqueryRpcMock.listTableDataSkipExceptionTranslation(
            PROJECT, DATASET, TABLE, Collections.<BigQueryRpc.Option, Object>emptyMap()))
        .thenReturn(
            new TableDataList()
                .setPageToken("")
                .setRows(ImmutableList.of(TABLE_ROW))
                .setTotalRows(1L));

    bigquery = options.getService();
    TableResult result = bigquery.query(QUERY_JOB_CONFIGURATION_FOR_QUERY, queryJob);
    assertThat(result.getSchema()).isEqualTo(TABLE_SCHEMA);
    assertThat(result.getTotalRows()).isEqualTo(1);
    for (FieldValueList row : result.getValues()) {
      assertThat(row.get(0).getBooleanValue()).isFalse();
      assertThat(row.get(1).getLongValue()).isEqualTo(1);
    }
    verify(bigqueryRpcMock)
        .createSkipExceptionTranslation(
            JOB_INFO.toPb(), Collections.<BigQueryRpc.Option, Object>emptyMap());
    verify(bigqueryRpcMock)
        .getQueryResultsSkipExceptionTranslation(
            PROJECT, JOB, null, optionMap(Job.DEFAULT_QUERY_WAIT_OPTIONS));

    verify(bigqueryRpcMock)
        .listTableDataSkipExceptionTranslation(
            PROJECT, DATASET, TABLE, Collections.<BigQueryRpc.Option, Object>emptyMap());
  }

  @Test
  void testFastQueryRequestCompleted() throws InterruptedException, IOException {
    com.google.api.services.bigquery.model.QueryResponse queryResponsePb =
        new com.google.api.services.bigquery.model.QueryResponse()
            .setCacheHit(false)
            .setJobComplete(true)
            .setKind("bigquery#queryResponse")
            .setPageToken(null)
            .setRows(ImmutableList.of(TABLE_ROW))
            .setSchema(TABLE_SCHEMA.toPb())
            .setTotalBytesProcessed(42L)
            .setTotalRows(BigInteger.valueOf(1L));

    when(bigqueryRpcMock.queryRpcSkipExceptionTranslation(eq(PROJECT), requestPbCapture.capture()))
        .thenReturn(queryResponsePb);

    bigquery = options.getService();
    TableResult result = bigquery.query(QUERY_JOB_CONFIGURATION_FOR_QUERY);
    assertNull(result.getNextPage());
    assertNull(result.getNextPageToken());
    assertFalse(result.hasNextPage());
    assertThat(result.getSchema()).isEqualTo(TABLE_SCHEMA);
    assertThat(result.getTotalRows()).isEqualTo(1);
    for (FieldValueList row : result.getValues()) {
      assertThat(row.get(0).getBooleanValue()).isFalse();
      assertThat(row.get(1).getLongValue()).isEqualTo(1);
    }

    QueryRequest requestPb = requestPbCapture.getValue();
    assertEquals(QUERY_JOB_CONFIGURATION_FOR_QUERY.getQuery(), requestPb.getQuery());
    assertEquals(
        QUERY_JOB_CONFIGURATION_FOR_QUERY.getDefaultDataset().getDataset(),
        requestPb.getDefaultDataset().getDatasetId());
    assertEquals(QUERY_JOB_CONFIGURATION_FOR_QUERY.useQueryCache(), requestPb.getUseQueryCache());
    assertNull(requestPb.getLocation());

    verify(bigqueryRpcMock)
        .queryRpcSkipExceptionTranslation(eq(PROJECT), requestPbCapture.capture());
  }

  @Test
  void testFastQueryRequestCompletedWithTimeout() throws InterruptedException, IOException {
    com.google.api.services.bigquery.model.QueryResponse queryResponsePb =
        new com.google.api.services.bigquery.model.QueryResponse()
            .setCacheHit(false)
            .setJobComplete(true)
            .setKind("bigquery#queryResponse")
            .setPageToken(null)
            .setRows(ImmutableList.of(TABLE_ROW))
            .setSchema(TABLE_SCHEMA.toPb())
            .setTotalBytesProcessed(42L)
            .setTotalRows(BigInteger.valueOf(1L));

    when(bigqueryRpcMock.queryRpcSkipExceptionTranslation(eq(PROJECT), requestPbCapture.capture()))
        .thenReturn(queryResponsePb);

    bigquery = options.getService();
    TableResult result = bigquery.query(QUERY_JOB_CONFIGURATION_WITH_TIMEOUT);
    assertNull(result.getNextPage());
    assertNull(result.getNextPageToken());
    assertFalse(result.hasNextPage());
    assertThat(result.getSchema()).isEqualTo(TABLE_SCHEMA);
    assertThat(result.getTotalRows()).isEqualTo(1);
    for (FieldValueList row : result.getValues()) {
      assertThat(row.get(0).getBooleanValue()).isFalse();
      assertThat(row.get(1).getLongValue()).isEqualTo(1);
    }

    QueryRequest requestPb = requestPbCapture.getValue();
    assertEquals(QUERY_JOB_CONFIGURATION_WITH_TIMEOUT.getQuery(), requestPb.getQuery());
    assertEquals(
        QUERY_JOB_CONFIGURATION_WITH_TIMEOUT.getDefaultDataset().getDataset(),
        requestPb.getDefaultDataset().getDatasetId());
    assertEquals(
        QUERY_JOB_CONFIGURATION_WITH_TIMEOUT.useQueryCache(), requestPb.getUseQueryCache());
    assertEquals(
        QUERY_JOB_CONFIGURATION_WITH_TIMEOUT.getJobTimeoutMs(), requestPb.getJobTimeoutMs());
    assertNull(requestPb.getLocation());

    verify(bigqueryRpcMock)
        .queryRpcSkipExceptionTranslation(eq(PROJECT), requestPbCapture.capture());
  }

  @Test
  void testQueryRequestRequiredJobCreationCompleted() throws InterruptedException, IOException {
    JobId queryJob = JobId.of(PROJECT, JOB);
    com.google.api.services.bigquery.model.QueryResponse queryResponsePb =
        new com.google.api.services.bigquery.model.QueryResponse()
            .setCacheHit(false)
            .setJobComplete(true)
            .setKind("bigquery#queryResponse")
            .setPageToken(null)
            .setRows(ImmutableList.of(TABLE_ROW))
            .setSchema(TABLE_SCHEMA.toPb())
            .setTotalBytesProcessed(42L)
            .setTotalRows(BigInteger.valueOf(1L))
            .setJobReference(queryJob.toPb());

    QueryJobConfiguration config =
        QUERY_JOB_CONFIGURATION_FOR_QUERY.toBuilder()
            .setJobCreationMode(QueryJobConfiguration.JobCreationMode.JOB_CREATION_REQUIRED)
            .build();

    when(bigqueryRpcMock.queryRpcSkipExceptionTranslation(eq(PROJECT), requestPbCapture.capture()))
        .thenReturn(queryResponsePb);

    bigquery = options.getService();
    TableResult result = bigquery.query(config);
    assertNull(result.getNextPage());
    assertNull(result.getNextPageToken());
    assertFalse(result.hasNextPage());
    assertThat(result.getSchema()).isEqualTo(TABLE_SCHEMA);
    assertThat(result.getTotalRows()).isEqualTo(1);
    assertThat(result.getJobId()).isEqualTo(queryJob);
    for (FieldValueList row : result.getValues()) {
      assertThat(row.get(0).getBooleanValue()).isFalse();
      assertThat(row.get(1).getLongValue()).isEqualTo(1);
    }

    QueryRequest requestPb = requestPbCapture.getValue();
    assertEquals(config.getQuery(), requestPb.getQuery());
    assertEquals(
        config.getDefaultDataset().getDataset(), requestPb.getDefaultDataset().getDatasetId());
    assertEquals(config.useQueryCache(), requestPb.getUseQueryCache());
    assertNull(requestPb.getLocation());

    verify(bigqueryRpcMock)
        .queryRpcSkipExceptionTranslation(eq(PROJECT), requestPbCapture.capture());
    verify(bigqueryRpcMock, never())
        .createSkipExceptionTranslation(
            any(com.google.api.services.bigquery.model.Job.class), any());
  }

  @Test
  void testFastQueryRequestCompletedWithLocation() throws InterruptedException, IOException {
    com.google.api.services.bigquery.model.QueryResponse queryResponsePb =
        new com.google.api.services.bigquery.model.QueryResponse()
            .setCacheHit(false)
            .setJobComplete(true)
            .setKind("bigquery#queryResponse")
            .setPageToken(null)
            .setRows(ImmutableList.of(TABLE_ROW))
            .setSchema(TABLE_SCHEMA.toPb())
            .setTotalBytesProcessed(42L)
            .setTotalRows(BigInteger.valueOf(1L));

    when(bigqueryRpcMock.queryRpcSkipExceptionTranslation(eq(PROJECT), requestPbCapture.capture()))
        .thenReturn(queryResponsePb);

    BigQueryOptions options = createBigQueryOptionsForProjectWithLocation(PROJECT, rpcFactoryMock);
    bigquery = options.getService();
    TableResult result = bigquery.query(QUERY_JOB_CONFIGURATION_FOR_QUERY);
    assertNull(result.getNextPage());
    assertNull(result.getNextPageToken());
    assertFalse(result.hasNextPage());
    assertThat(result.getSchema()).isEqualTo(TABLE_SCHEMA);
    assertThat(result.getTotalRows()).isEqualTo(1);
    assertThat(result.getTotalBytesProcessed()).isEqualTo(42L);
    assertThat(result.getCacheHit()).isFalse();
    for (FieldValueList row : result.getValues()) {
      assertThat(row.get(0).getBooleanValue()).isFalse();
      assertThat(row.get(1).getLongValue()).isEqualTo(1);
    }

    QueryRequest requestPb = requestPbCapture.getValue();
    assertEquals(QUERY_JOB_CONFIGURATION_FOR_QUERY.getQuery(), requestPb.getQuery());
    assertEquals(
        QUERY_JOB_CONFIGURATION_FOR_QUERY.getDefaultDataset().getDataset(),
        requestPb.getDefaultDataset().getDatasetId());
    assertEquals(QUERY_JOB_CONFIGURATION_FOR_QUERY.useQueryCache(), requestPb.getUseQueryCache());
    assertEquals(LOCATION, requestPb.getLocation());

    verify(bigqueryRpcMock)
        .queryRpcSkipExceptionTranslation(eq(PROJECT), requestPbCapture.capture());
  }

  @Test
  void testFastQueryMultiplePages() throws InterruptedException, IOException {
    JobId queryJob = JobId.of(PROJECT, JOB);
    com.google.api.services.bigquery.model.Job responseJob =
        new com.google.api.services.bigquery.model.Job()
            .setConfiguration(QUERY_JOB_CONFIGURATION_FOR_QUERY.toPb())
            .setJobReference(queryJob.toPb())
            .setId(JOB)
            .setStatus(new com.google.api.services.bigquery.model.JobStatus().setState("DONE"));
    responseJob.getConfiguration().getQuery().setDestinationTable(TABLE_ID.toPb());
    when(bigqueryRpcMock.getJobSkipExceptionTranslation(PROJECT, JOB, null, EMPTY_RPC_OPTIONS))
        .thenReturn(responseJob);
    when(bigqueryRpcMock.listTableDataSkipExceptionTranslation(
            PROJECT, DATASET, TABLE, optionMap(BigQuery.TableDataListOption.pageToken(CURSOR))))
        .thenReturn(
            new TableDataList()
                .setPageToken(CURSOR)
                .setRows(ImmutableList.of(TABLE_ROW))
                .setTotalRows(1L));

    com.google.api.services.bigquery.model.QueryResponse queryResponsePb =
        new com.google.api.services.bigquery.model.QueryResponse()
            .setCacheHit(false)
            .setJobReference(queryJob.toPb())
            .setJobComplete(true)
            .setKind("bigquery#queryResponse")
            .setPageToken(CURSOR)
            .setRows(ImmutableList.of(TABLE_ROW))
            .setSchema(TABLE_SCHEMA.toPb())
            .setTotalBytesProcessed(42L)
            .setTotalRows(BigInteger.valueOf(1L));

    when(bigqueryRpcMock.queryRpcSkipExceptionTranslation(eq(PROJECT), requestPbCapture.capture()))
        .thenReturn(queryResponsePb);

    bigquery = options.getService();
    TableResult result = bigquery.query(QUERY_JOB_CONFIGURATION_FOR_QUERY);
    assertTrue(result.hasNextPage());
    assertNotNull(result.getNextPageToken());
    verify(bigqueryRpcMock, never())
        .getJobSkipExceptionTranslation(PROJECT, JOB, null, EMPTY_RPC_OPTIONS);
    assertNotNull(result.getNextPage());

    QueryRequest requestPb = requestPbCapture.getValue();
    assertEquals(QUERY_JOB_CONFIGURATION_FOR_QUERY.getQuery(), requestPb.getQuery());
    assertEquals(
        QUERY_JOB_CONFIGURATION_FOR_QUERY.getDefaultDataset().getDataset(),
        requestPb.getDefaultDataset().getDatasetId());
    assertEquals(QUERY_JOB_CONFIGURATION_FOR_QUERY.useQueryCache(), requestPb.getUseQueryCache());

    verify(bigqueryRpcMock).getJobSkipExceptionTranslation(PROJECT, JOB, null, EMPTY_RPC_OPTIONS);
    verify(bigqueryRpcMock)
        .listTableDataSkipExceptionTranslation(
            PROJECT, DATASET, TABLE, optionMap(BigQuery.TableDataListOption.pageToken(CURSOR)));
    verify(bigqueryRpcMock)
        .queryRpcSkipExceptionTranslation(eq(PROJECT), requestPbCapture.capture());
  }

  @Test
  void testFastQueryMultiplePagesFirstPageOnlySkipsGetJob()
      throws InterruptedException, IOException {
    JobId queryJob = JobId.of(PROJECT, JOB);
    com.google.api.services.bigquery.model.QueryResponse queryResponsePb =
        new com.google.api.services.bigquery.model.QueryResponse()
            .setCacheHit(false)
            .setJobReference(queryJob.toPb())
            .setJobComplete(true)
            .setKind("bigquery#queryResponse")
            .setPageToken(CURSOR)
            .setRows(ImmutableList.of(TABLE_ROW))
            .setSchema(TABLE_SCHEMA.toPb())
            .setTotalBytesProcessed(42L)
            .setTotalRows(BigInteger.valueOf(2L));

    when(bigqueryRpcMock.queryRpcSkipExceptionTranslation(eq(PROJECT), requestPbCapture.capture()))
        .thenReturn(queryResponsePb);

    bigquery = options.getService();
    TableResult result = bigquery.query(QUERY_JOB_CONFIGURATION_FOR_QUERY);
    assertTrue(result.hasNextPage());
    assertEquals(CURSOR, result.getNextPageToken());
    assertThat(result.getSchema()).isEqualTo(TABLE_SCHEMA);
    assertThat(result.getTotalRows()).isEqualTo(2L);
    for (FieldValueList row : result.getValues()) {
      assertThat(row.get(0).getBooleanValue()).isFalse();
      assertThat(row.get(1).getLongValue()).isEqualTo(1);
    }

    verify(bigqueryRpcMock)
        .queryRpcSkipExceptionTranslation(eq(PROJECT), requestPbCapture.capture());
    verify(bigqueryRpcMock, never()).getJobSkipExceptionTranslation(any(), any(), any(), any());
    verify(bigqueryRpcMock, never())
        .listTableDataSkipExceptionTranslation(any(), any(), any(), any());
  }

  @Test
  void testFastQueryMultiplePagesCachesDestinationTable() throws InterruptedException, IOException {
    JobId queryJob = JobId.of(PROJECT, JOB);
    when(bigqueryRpcMock.getJobSkipExceptionTranslation(PROJECT, JOB, null, EMPTY_RPC_OPTIONS))
        .thenReturn(COMPLETE_QUERY_JOB.toPb());
    when(bigqueryRpcMock.listTableDataSkipExceptionTranslation(
            PROJECT, DATASET, TABLE, optionMap(BigQuery.TableDataListOption.pageToken(CURSOR))))
        .thenReturn(
            new TableDataList()
                .setPageToken(null)
                .setRows(ImmutableList.of(TABLE_ROW))
                .setTotalRows(2L));

    com.google.api.services.bigquery.model.QueryResponse queryResponsePb =
        new com.google.api.services.bigquery.model.QueryResponse()
            .setCacheHit(false)
            .setJobReference(queryJob.toPb())
            .setJobComplete(true)
            .setKind("bigquery#queryResponse")
            .setPageToken(CURSOR)
            .setRows(ImmutableList.of(TABLE_ROW))
            .setSchema(TABLE_SCHEMA.toPb())
            .setTotalBytesProcessed(42L)
            .setTotalRows(BigInteger.valueOf(2L));

    when(bigqueryRpcMock.queryRpcSkipExceptionTranslation(eq(PROJECT), requestPbCapture.capture()))
        .thenReturn(queryResponsePb);

    bigquery = options.getService();
    TableResult firstPage = bigquery.query(QUERY_JOB_CONFIGURATION_FOR_QUERY);
    assertNotNull(firstPage.getNextPage());
    assertNotNull(firstPage.getNextPage());

    // Destination table is cached after the first getNextPage() call, so jobs.get is only called
    // once even if getNextPage() is invoked multiple times on the first page.
    verify(bigqueryRpcMock, times(1))
        .getJobSkipExceptionTranslation(PROJECT, JOB, null, EMPTY_RPC_OPTIONS);
    verify(bigqueryRpcMock, times(2))
        .listTableDataSkipExceptionTranslation(
            PROJECT, DATASET, TABLE, optionMap(BigQuery.TableDataListOption.pageToken(CURSOR)));
  }

  @Test
  void testFastQuerySlowDdl() throws InterruptedException, IOException {
    // mock new fast query path response when running a query that takes more than 10s
    JobId queryJob = JobId.of(PROJECT, JOB);
    com.google.api.services.bigquery.model.QueryResponse queryResponsePb =
        new com.google.api.services.bigquery.model.QueryResponse()
            .setJobComplete(false) // false when query does not complete in 10s
            .setJobReference(queryJob.toPb()) // backend sends back a jobReference
            .setRows(ImmutableList.of(TABLE_ROW))
            .setSchema(TABLE_SCHEMA.toPb());

    // mock job response from backend
    com.google.api.services.bigquery.model.Job responseJob =
        new com.google.api.services.bigquery.model.Job()
            .setConfiguration(QUERY_JOB_CONFIGURATION_FOR_QUERY.toPb())
            .setJobReference(queryJob.toPb())
            .setId(JOB)
            .setStatus(new com.google.api.services.bigquery.model.JobStatus().setState("DONE"));

    // mock old query path response when falling back
    GetQueryResultsResponse queryResultsResponsePb =
        new GetQueryResultsResponse()
            .setJobReference(responseJob.getJobReference())
            .setRows(ImmutableList.of(TABLE_ROW))
            .setJobComplete(true)
            .setTotalRows(BigInteger.valueOf(1L))
            .setSchema(TABLE_SCHEMA.toPb());

    when(bigqueryRpcMock.queryRpcSkipExceptionTranslation(eq(PROJECT), requestPbCapture.capture()))
        .thenReturn(queryResponsePb);
    responseJob.getConfiguration().getQuery().setDestinationTable(TABLE_ID.toPb());
    when(bigqueryRpcMock.getJobSkipExceptionTranslation(PROJECT, JOB, null, EMPTY_RPC_OPTIONS))
        .thenReturn(responseJob);
    when(bigqueryRpcMock.getQueryResultsSkipExceptionTranslation(
            PROJECT, JOB, null, optionMap(Job.DEFAULT_QUERY_WAIT_OPTIONS)))
        .thenReturn(queryResultsResponsePb);
    when(bigqueryRpcMock.listTableDataSkipExceptionTranslation(
            PROJECT, DATASET, TABLE, EMPTY_RPC_OPTIONS))
        .thenReturn(new TableDataList().setRows(ImmutableList.of(TABLE_ROW)).setTotalRows(1L));

    bigquery = options.getService();
    TableResult result = bigquery.query(QUERY_JOB_CONFIGURATION_FOR_QUERY);
    assertThat(result.getSchema()).isEqualTo(TABLE_SCHEMA);
    assertThat(result.getTotalRows()).isEqualTo(1);
    for (FieldValueList row : result.getValues()) {
      assertThat(row.get(0).getBooleanValue()).isFalse();
      assertThat(row.get(1).getLongValue()).isEqualTo(1);
    }

    QueryRequest requestPb = requestPbCapture.getValue();
    assertEquals(QUERY_JOB_CONFIGURATION_FOR_QUERY.getQuery(), requestPb.getQuery());
    assertEquals(
        QUERY_JOB_CONFIGURATION_FOR_QUERY.getDefaultDataset().getDataset(),
        requestPb.getDefaultDataset().getDatasetId());
    assertEquals(QUERY_JOB_CONFIGURATION_FOR_QUERY.useQueryCache(), requestPb.getUseQueryCache());

    verify(bigqueryRpcMock)
        .queryRpcSkipExceptionTranslation(eq(PROJECT), requestPbCapture.capture());
    verify(bigqueryRpcMock).getJobSkipExceptionTranslation(PROJECT, JOB, null, EMPTY_RPC_OPTIONS);
    verify(bigqueryRpcMock)
        .getQueryResultsSkipExceptionTranslation(
            PROJECT, JOB, null, optionMap(Job.DEFAULT_QUERY_WAIT_OPTIONS));
    verify(bigqueryRpcMock)
        .listTableDataSkipExceptionTranslation(PROJECT, DATASET, TABLE, EMPTY_RPC_OPTIONS);
  }

  @Test
  void testQueryRequestCompletedOptions() throws InterruptedException, IOException {
    JobId queryJob = JobId.of(PROJECT, JOB);
    com.google.api.services.bigquery.model.Job jobResponsePb =
        new com.google.api.services.bigquery.model.Job()
            .setConfiguration(QUERY_JOB_CONFIGURATION_FOR_QUERY.toPb())
            .setJobReference(queryJob.toPb())
            .setId(JOB)
            .setStatus(new com.google.api.services.bigquery.model.JobStatus().setState("DONE"));
    jobResponsePb.getConfiguration().getQuery().setDestinationTable(TABLE_ID.toPb());
    GetQueryResultsResponse responsePb =
        new GetQueryResultsResponse()
            .setJobReference(queryJob.toPb())
            .setRows(ImmutableList.of(TABLE_ROW))
            .setJobComplete(true)
            .setCacheHit(false)
            .setPageToken(CURSOR)
            .setTotalBytesProcessed(42L)
            .setTotalRows(BigInteger.valueOf(1L))
            .setSchema(TABLE_SCHEMA.toPb());

    when(bigqueryRpcMock.createSkipExceptionTranslation(
            JOB_INFO.toPb(), Collections.<BigQueryRpc.Option, Object>emptyMap()))
        .thenReturn(jobResponsePb);

    Map<BigQueryRpc.Option, Object> optionMap = Maps.newEnumMap(BigQueryRpc.Option.class);
    QueryResultsOption pageSizeOption = QueryResultsOption.pageSize(42L);
    optionMap.put(pageSizeOption.getRpcOption(), pageSizeOption.getValue());

    when(bigqueryRpcMock.getQueryResultsSkipExceptionTranslation(
            PROJECT, JOB, null, optionMap(Job.DEFAULT_QUERY_WAIT_OPTIONS)))
        .thenReturn(responsePb);
    when(bigqueryRpcMock.listTableDataSkipExceptionTranslation(PROJECT, DATASET, TABLE, optionMap))
        .thenReturn(
            new TableDataList()
                .setPageToken("")
                .setRows(ImmutableList.of(TABLE_ROW))
                .setTotalRows(1L));

    bigquery = options.getService();
    Job job = bigquery.create(JobInfo.of(queryJob, QUERY_JOB_CONFIGURATION_FOR_QUERY));
    TableResult result = job.getQueryResults(pageSizeOption);
    assertThat(result.getSchema()).isEqualTo(TABLE_SCHEMA);
    assertThat(result.getTotalRows()).isEqualTo(1);
    for (FieldValueList row : result.getValues()) {
      assertThat(row.get(0).getBooleanValue()).isFalse();
      assertThat(row.get(1).getLongValue()).isEqualTo(1);
    }
    verify(bigqueryRpcMock)
        .createSkipExceptionTranslation(
            JOB_INFO.toPb(), Collections.<BigQueryRpc.Option, Object>emptyMap());
    verify(bigqueryRpcMock)
        .getQueryResultsSkipExceptionTranslation(
            PROJECT, JOB, null, optionMap(Job.DEFAULT_QUERY_WAIT_OPTIONS));
    verify(bigqueryRpcMock)
        .listTableDataSkipExceptionTranslation(PROJECT, DATASET, TABLE, optionMap);
  }

  @Test
  void testQueryRequestCompletedOnSecondAttempt() throws InterruptedException, IOException {
    JobId queryJob = JobId.of(PROJECT, JOB);
    com.google.api.services.bigquery.model.Job jobResponsePb1 =
        new com.google.api.services.bigquery.model.Job()
            .setConfiguration(QUERY_JOB_CONFIGURATION_FOR_QUERY.toPb())
            .setJobReference(queryJob.toPb())
            .setId(JOB);
    jobResponsePb1.setStatus(
        new com.google.api.services.bigquery.model.JobStatus().setState("DONE"));
    jobResponsePb1.getConfiguration().getQuery().setDestinationTable(TABLE_ID.toPb());

    GetQueryResultsResponse responsePb1 =
        new GetQueryResultsResponse().setJobReference(queryJob.toPb()).setJobComplete(false);

    GetQueryResultsResponse responsePb2 =
        new GetQueryResultsResponse()
            .setJobReference(queryJob.toPb())
            .setRows(ImmutableList.of(TABLE_ROW))
            .setJobComplete(true)
            .setCacheHit(false)
            .setPageToken(CURSOR)
            .setTotalBytesProcessed(42L)
            .setTotalRows(BigInteger.valueOf(1L))
            .setSchema(TABLE_SCHEMA.toPb());

    when(bigqueryRpcMock.createSkipExceptionTranslation(
            JOB_INFO.toPb(), Collections.<BigQueryRpc.Option, Object>emptyMap()))
        .thenReturn(jobResponsePb1);
    when(bigqueryRpcMock.getQueryResultsSkipExceptionTranslation(
            PROJECT, JOB, null, optionMap(Job.DEFAULT_QUERY_WAIT_OPTIONS)))
        .thenReturn(responsePb1);
    when(bigqueryRpcMock.getQueryResultsSkipExceptionTranslation(
            PROJECT, JOB, null, optionMap(Job.DEFAULT_QUERY_WAIT_OPTIONS)))
        .thenReturn(responsePb2);
    when(bigqueryRpcMock.listTableDataSkipExceptionTranslation(
            PROJECT, DATASET, TABLE, Collections.<BigQueryRpc.Option, Object>emptyMap()))
        .thenReturn(
            new TableDataList()
                .setPageToken("")
                .setRows(ImmutableList.of(TABLE_ROW))
                .setTotalRows(1L));

    bigquery = options.getService();
    TableResult result = bigquery.query(QUERY_JOB_CONFIGURATION_FOR_QUERY, queryJob);
    assertThat(result.getSchema()).isEqualTo(TABLE_SCHEMA);
    assertThat(result.getTotalRows()).isEqualTo(1);
    for (FieldValueList row : result.getValues()) {
      assertThat(row.get(0).getBooleanValue()).isFalse();
      assertThat(row.get(1).getLongValue()).isEqualTo(1);
    }
    verify(bigqueryRpcMock)
        .createSkipExceptionTranslation(
            JOB_INFO.toPb(), Collections.<BigQueryRpc.Option, Object>emptyMap());
    verify(bigqueryRpcMock)
        .getQueryResultsSkipExceptionTranslation(
            PROJECT, JOB, null, optionMap(Job.DEFAULT_QUERY_WAIT_OPTIONS));
    verify(bigqueryRpcMock)
        .getQueryResultsSkipExceptionTranslation(
            PROJECT, JOB, null, optionMap(Job.DEFAULT_QUERY_WAIT_OPTIONS));
    verify(bigqueryRpcMock)
        .listTableDataSkipExceptionTranslation(
            PROJECT, DATASET, TABLE, Collections.<BigQueryRpc.Option, Object>emptyMap());
  }

  @Test
  void testQueryWithTimeoutSetsTimeout() throws InterruptedException, IOException {
    com.google.api.services.bigquery.model.QueryResponse queryResponsePb =
        new com.google.api.services.bigquery.model.QueryResponse()
            .setCacheHit(false)
            .setJobComplete(true)
            .setKind("bigquery#queryResponse")
            .setPageToken(null)
            .setRows(ImmutableList.of(TABLE_ROW))
            .setSchema(TABLE_SCHEMA.toPb())
            .setStatementType("SELECT")
            .setTotalBytesBilled(100L)
            .setTotalBytesProcessed(42L)
            .setTotalSlotMs(50L)
            .setNumDmlAffectedRows(0L)
            .setSessionInfo(PB_SESSION_INFO)
            .setTotalRows(BigInteger.valueOf(1L));

    when(bigqueryRpcMock.queryRpcSkipExceptionTranslation(eq(PROJECT), requestPbCapture.capture()))
        .thenReturn(queryResponsePb);

    bigquery = options.getService();
    Object result = bigquery.queryWithTimeout(QUERY_JOB_CONFIGURATION_FOR_QUERY, null, 1000L);
    assertTrue(result instanceof TableResult);
    TableResult tableResult = (TableResult) result;
    assertEquals(StatementType.SELECT, tableResult.getStatementType());
    assertEquals((Long) 100L, tableResult.getTotalBytesBilled());
    assertEquals((Long) 42L, tableResult.getTotalBytesProcessed());
    assertEquals((Long) 50L, tableResult.getTotalSlotMs());
    assertEquals((Long) 0L, tableResult.getNumDmlAffectedRows());
    assertNotNull(tableResult.getSessionInfo());
    assertEquals(SESSION_ID, tableResult.getSessionInfo().getSessionId());
    QueryRequest requestPb = requestPbCapture.getValue();
    assertEquals((Long) 1000L, requestPb.getTimeoutMs());
  }

  @Test
  void testQueryArrowDefaultsToJobCreationOptional() throws IOException, InterruptedException {
    QueryJobConfiguration config =
        QueryJobConfiguration.newBuilder("SELECT 1")
            .setQueryResultsFormat(QueryResultsFormat.ARROW)
            .build();
    com.google.api.services.bigquery.model.QueryResponse queryResponsePb =
        new com.google.api.services.bigquery.model.QueryResponse()
            .setQueryId("q-optional-1")
            .setJobComplete(true)
            .setTotalRows(BigInteger.ZERO);

    ArgumentCaptor<QueryRequest> requestPbCapture = ArgumentCaptor.forClass(QueryRequest.class);
    when(bigqueryRpcMock.queryRpcSkipExceptionTranslation(eq(PROJECT), requestPbCapture.capture()))
        .thenReturn(queryResponsePb);

    bigquery = options.getService();
    ArrowQueryResult result = bigquery.queryArrow(config);
    assertNotNull(result);
    assertEquals("q-optional-1", result.getQueryId());
    assertNull(result.getJobId());

    QueryRequest requestPb = requestPbCapture.getValue();
    assertEquals("JOB_CREATION_OPTIONAL", requestPb.getJobCreationMode());
    assertEquals("ARROW", requestPb.getQueryResultsFormat());
  }

  @Test
  void testQueryArrowDefaultsToUSLocationWhenUnspecified() throws Exception {
    org.apache.arrow.vector.types.pojo.Schema arrowSchema =
        new org.apache.arrow.vector.types.pojo.Schema(
            ImmutableList.of(
                org.apache.arrow.vector.types.pojo.Field.nullable(
                    "id", new ArrowType.Int(64, true))));

    byte[] schemaBytes;
    try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
      MessageSerializer.serialize(new WriteChannel(Channels.newChannel(out)), arrowSchema);
      schemaBytes = out.toByteArray();
    }

    QueryJobConfiguration config =
        QueryJobConfiguration.newBuilder("SELECT 1")
            .setQueryResultsFormat(QueryResultsFormat.ARROW)
            .build();
    com.google.api.services.bigquery.model.JobReference jobRef =
        new com.google.api.services.bigquery.model.JobReference()
            .setProjectId(PROJECT)
            .setJobId(JOB); // No location set
    com.google.api.services.bigquery.model.QueryResponse queryResponsePb =
        new com.google.api.services.bigquery.model.QueryResponse()
            .setJobReference(jobRef)
            .setJobComplete(true)
            .setTotalRows(BigInteger.ONE)
            .setArrowSchema(
                new com.google.api.services.bigquery.model.ArrowSchema()
                    .setSerializedSchema(BaseEncoding.base64().encode(schemaBytes)));

    BigQueryReadClient mockReadClient =
        mock(BigQueryReadClient.class, withSettings().withoutAnnotations());
    @SuppressWarnings("unchecked")
    ServerStreamingCallable<ReadRowsRequest, ReadRowsResponse> mockCallable =
        mock(ServerStreamingCallable.class, withSettings().withoutAnnotations());
    @SuppressWarnings("unchecked")
    ServerStream<ReadRowsResponse> mockServerStream =
        mock(ServerStream.class, withSettings().withoutAnnotations());
    ArgumentCaptor<ReadRowsRequest> requestCapture = ArgumentCaptor.forClass(ReadRowsRequest.class);
    when(mockCallable.call(requestCapture.capture())).thenReturn(mockServerStream);
    when(mockServerStream.iterator()).thenReturn(Collections.emptyIterator());
    when(mockReadClient.readRowsCallable()).thenReturn(mockCallable);

    when(bigqueryRpcMock.queryRpcSkipExceptionTranslation(eq(PROJECT), any(QueryRequest.class)))
        .thenReturn(queryResponsePb);

    bigquery = options.getService();
    ((BigQueryImpl) bigquery).setBigQueryReadClient(mockReadClient);

    ArrowQueryResult result = bigquery.queryArrow(config);
    assertNotNull(result);
    result.iterator().hasNext();

    assertEquals(
        "projects/" + PROJECT + "/locations/US/jobs/" + JOB + "/streams/_default",
        requestCapture.getValue().getReadStream());
  }

  @Test
  void testQueryWithArrowFormatSlowPathFallback() throws Exception {
    JobId queryJob = JobId.of(PROJECT, JOB).toBuilder().setLocation(LOCATION).build();
    com.google.api.services.bigquery.model.JobStatus jobStatus =
        new com.google.api.services.bigquery.model.JobStatus().setState("DONE");

    com.google.api.services.bigquery.model.Job jobResponsePb =
        new com.google.api.services.bigquery.model.Job()
            .setJobReference(queryJob.toPb())
            .setStatus(jobStatus)
            .setConfiguration(
                new com.google.api.services.bigquery.model.JobConfiguration()
                    .setQuery(
                        new JobConfigurationQuery()
                            .setQuery("SELECT id FROM test")
                            .setDestinationTable(TABLE_ID.toPb())))
            .setStatistics(
                new com.google.api.services.bigquery.model.JobStatistics()
                    .setTotalSlotMs(50L)
                    .setQuery(
                        new com.google.api.services.bigquery.model.JobStatistics2()
                            .setStatementType("SELECT")
                            .setTotalBytesBilled(100L)
                            .setTotalBytesProcessed(200L)));

    when(bigqueryRpcMock.createSkipExceptionTranslation(
            any(com.google.api.services.bigquery.model.Job.class), any()))
        .thenReturn(jobResponsePb);
    when(bigqueryRpcMock.getJobSkipExceptionTranslation(eq(PROJECT), eq(JOB), any(), any()))
        .thenReturn(jobResponsePb);
    when(bigqueryRpcMock.getQueryResultsSkipExceptionTranslation(
            eq(PROJECT), eq(JOB), any(), any()))
        .thenReturn(
            new GetQueryResultsResponse().setJobComplete(true).setJobReference(queryJob.toPb()));

    org.apache.arrow.vector.types.pojo.Schema arrowSchema =
        new org.apache.arrow.vector.types.pojo.Schema(
            ImmutableList.of(
                org.apache.arrow.vector.types.pojo.Field.nullable(
                    "id", new ArrowType.Int(64, true))));

    byte[] schemaBytes;
    try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
      MessageSerializer.serialize(new WriteChannel(Channels.newChannel(out)), arrowSchema);
      schemaBytes = out.toByteArray();
    }

    byte[] batchBytes;
    try (BufferAllocator allocator = new RootAllocator(Long.MAX_VALUE)) {
      BigIntVector idVector = new BigIntVector("id", allocator);
      idVector.allocateNew(1);
      idVector.set(0, 42L);
      idVector.setValueCount(1);
      try (VectorSchemaRoot root = new VectorSchemaRoot(ImmutableList.of(idVector))) {
        VectorUnloader unloader = new VectorUnloader(root);
        try (ArrowRecordBatch recordBatch = unloader.getRecordBatch();
            ByteArrayOutputStream out = new ByteArrayOutputStream()) {
          WriteChannel channel = new WriteChannel(Channels.newChannel(out));
          MessageSerializer.serialize(channel, recordBatch);
          batchBytes = out.toByteArray();
        }
      } finally {
        idVector.close();
      }
    }

    com.google.cloud.bigquery.storage.v1.ArrowRecordBatch protoBatch =
        com.google.cloud.bigquery.storage.v1.ArrowRecordBatch.newBuilder()
            .setSerializedRecordBatch(ByteString.copyFrom(batchBytes))
            .build();
    ReadRowsResponse streamResponse =
        ReadRowsResponse.newBuilder().setArrowRecordBatch(protoBatch).build();

    @SuppressWarnings("unchecked")
    ServerStreamingCallable<ReadRowsRequest, ReadRowsResponse> mockCallable =
        mock(ServerStreamingCallable.class, withSettings().withoutAnnotations());
    @SuppressWarnings("unchecked")
    ServerStream<ReadRowsResponse> mockServerStream =
        mock(ServerStream.class, withSettings().withoutAnnotations());
    when(mockCallable.call(any(ReadRowsRequest.class))).thenReturn(mockServerStream);
    when(mockServerStream.iterator()).thenReturn(ImmutableList.of(streamResponse).iterator());

    ReadSession readSession =
        ReadSession.newBuilder()
            .setName("projects/" + PROJECT + "/locations/" + LOCATION + "/sessions/session-1")
            .setArrowSchema(
                com.google.cloud.bigquery.storage.v1.ArrowSchema.newBuilder()
                    .setSerializedSchema(ByteString.copyFrom(schemaBytes)))
            .addStreams(ReadStream.newBuilder().setName("stream-1"))
            .build();

    BigQueryReadClient mockReadClient =
        mock(BigQueryReadClient.class, withSettings().withoutAnnotations());
    when(mockReadClient.createReadSession(any(CreateReadSessionRequest.class)))
        .thenReturn(readSession);
    when(mockReadClient.readRowsCallable()).thenReturn(mockCallable);

    bigquery = options.getService();
    ((BigQueryImpl) bigquery).setBigQueryReadClient(mockReadClient);

    QueryJobConfiguration config =
        QueryJobConfiguration.newBuilder("SELECT id FROM test")
            .setQueryResultsFormat(QueryResultsFormat.ARROW)
            .setDestinationTable(TABLE_ID)
            .build();

    TableResult result = bigquery.query(config);
    assertNotNull(result);
    assertEquals(1, Iterables.size(result.getValues()));
    assertEquals(queryJob, result.getJobId());
    assertEquals("42", result.getValues().iterator().next().get(0).getStringValue());
    assertEquals(StatementType.SELECT, result.getStatementType());
    assertEquals(100L, result.getTotalBytesBilled());
    assertEquals(200L, result.getTotalBytesProcessed());
    assertEquals(50L, result.getTotalSlotMs());

    verify(bigqueryRpcMock)
        .createSkipExceptionTranslation(
            any(com.google.api.services.bigquery.model.Job.class), any());
    verify(mockReadClient).createReadSession(any(CreateReadSessionRequest.class));
    verify(mockCallable).call(any(ReadRowsRequest.class));
  }

  @Test
  void testQueryWithArrowFormatFastPath() throws IOException, InterruptedException {
    org.apache.arrow.vector.types.pojo.Schema arrowSchema =
        new org.apache.arrow.vector.types.pojo.Schema(
            ImmutableList.of(
                org.apache.arrow.vector.types.pojo.Field.nullable(
                    "id", new ArrowType.Int(64, true))));

    byte[] schemaBytes;
    try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
      MessageSerializer.serialize(new WriteChannel(Channels.newChannel(out)), arrowSchema);
      schemaBytes = out.toByteArray();
    }

    com.google.api.services.bigquery.model.QueryResponse queryResponsePb =
        new com.google.api.services.bigquery.model.QueryResponse()
            .setQueryId("q-arrow-1")
            .setJobComplete(true)
            .setTotalRows(BigInteger.ONE)
            .setArrowSchema(
                new com.google.api.services.bigquery.model.ArrowSchema()
                    .setSerializedSchema(BaseEncoding.base64().encode(schemaBytes)));

    ArgumentCaptor<QueryRequest> requestPbCapture = ArgumentCaptor.forClass(QueryRequest.class);
    when(bigqueryRpcMock.queryRpcSkipExceptionTranslation(eq(PROJECT), requestPbCapture.capture()))
        .thenReturn(queryResponsePb);

    QueryJobConfiguration config =
        QueryJobConfiguration.newBuilder("SELECT 1 as id")
            .setQueryResultsFormat(QueryResultsFormat.ARROW)
            .build();
    bigquery = options.getService();
    TableResult result = bigquery.query(config);
    assertNotNull(result);
    assertEquals("q-arrow-1", result.getQueryId());
    assertNotNull(result.getSchema());
    assertEquals(1, result.getSchema().getFields().size());
    assertEquals("id", result.getSchema().getFields().get(0).getName());

    QueryRequest requestPb = requestPbCapture.getValue();
    assertEquals("ARROW", requestPb.getQueryResultsFormat());
  }

  @Test
  void testQueryWithArrowFormatMultiplePages() throws IOException, InterruptedException {
    org.apache.arrow.vector.types.pojo.Schema arrowSchema =
        new org.apache.arrow.vector.types.pojo.Schema(
            ImmutableList.of(
                org.apache.arrow.vector.types.pojo.Field.nullable(
                    "id", new ArrowType.Int(64, true))));

    byte[] schemaBytes;
    try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
      MessageSerializer.serialize(new WriteChannel(Channels.newChannel(out)), arrowSchema);
      schemaBytes = out.toByteArray();
    }

    // Prepare page 2 Arrow batch for streaming
    byte[] page2BatchBytes;
    try (BufferAllocator allocator = new RootAllocator(Long.MAX_VALUE);
        BigIntVector idVector = new BigIntVector("id", allocator)) {
      idVector.allocateNew(1);
      idVector.set(0, 2L);
      idVector.setValueCount(1);
      try (VectorSchemaRoot root = new VectorSchemaRoot(ImmutableList.of(idVector))) {
        VectorUnloader unloader = new VectorUnloader(root);
        try (ArrowRecordBatch recordBatch = unloader.getRecordBatch();
            ByteArrayOutputStream out = new ByteArrayOutputStream()) {
          WriteChannel channel = new WriteChannel(Channels.newChannel(out));
          MessageSerializer.serialize(channel, recordBatch);
          page2BatchBytes = out.toByteArray();
        }
      }
    }

    JobId queryJob = JobId.of(PROJECT, JOB).toBuilder().setLocation(LOCATION).build();
    com.google.api.services.bigquery.model.QueryResponse queryResponsePb =
        new com.google.api.services.bigquery.model.QueryResponse()
            .setQueryId("q-arrow-multipage")
            .setJobComplete(true)
            .setJobReference(queryJob.toPb())
            .setTotalRows(BigInteger.valueOf(2L))
            .setPageToken("1")
            .setArrowSchema(
                new com.google.api.services.bigquery.model.ArrowSchema()
                    .setSerializedSchema(BaseEncoding.base64().encode(schemaBytes)));

    when(bigqueryRpcMock.queryRpcSkipExceptionTranslation(eq(PROJECT), any(QueryRequest.class)))
        .thenReturn(queryResponsePb);

    // Mock BigQueryReadClient for page 2
    @SuppressWarnings("unchecked")
    ServerStreamingCallable<ReadRowsRequest, ReadRowsResponse> mockCallable =
        mock(ServerStreamingCallable.class, withSettings().withoutAnnotations());
    @SuppressWarnings("unchecked")
    ServerStream<ReadRowsResponse> mockServerStream =
        mock(ServerStream.class, withSettings().withoutAnnotations());
    when(mockCallable.call(any(ReadRowsRequest.class))).thenReturn(mockServerStream);

    com.google.cloud.bigquery.storage.v1.ArrowRecordBatch protoBatch =
        com.google.cloud.bigquery.storage.v1.ArrowRecordBatch.newBuilder()
            .setSerializedRecordBatch(ByteString.copyFrom(page2BatchBytes))
            .build();
    ReadRowsResponse streamResponse =
        ReadRowsResponse.newBuilder().setArrowRecordBatch(protoBatch).build();
    when(mockServerStream.iterator()).thenReturn(ImmutableList.of(streamResponse).iterator());

    BigQueryReadClient mockReadClient =
        mock(BigQueryReadClient.class, withSettings().withoutAnnotations());
    when(mockReadClient.readRowsCallable()).thenReturn(mockCallable);

    bigquery = options.getService();
    ((BigQueryImpl) bigquery).setBigQueryReadClient(mockReadClient);

    QueryJobConfiguration config =
        QueryJobConfiguration.newBuilder("SELECT id FROM test")
            .setQueryResultsFormat(QueryResultsFormat.ARROW)
            .build();
    TableResult result = bigquery.query(config);
    assertNotNull(result);
    assertEquals("q-arrow-multipage", result.getQueryId());
    assertTrue(result.hasNextPage());
    assertEquals("1", result.getNextPageToken());

    Page<FieldValueList> page2 = result.getNextPage();
    assertNotNull(page2);
    List<FieldValueList> page2Rows = ImmutableList.copyOf(page2.getValues());
    assertEquals(1, page2Rows.size());
    assertEquals("2", page2Rows.get(0).get(0).getStringValue());

    verify(mockCallable).call(any(ReadRowsRequest.class));
  }

  @Test
  void testQueryWithArrowFormatMultiplePagesWithMaxResults()
      throws IOException, InterruptedException {
    org.apache.arrow.vector.types.pojo.Schema arrowSchema =
        new org.apache.arrow.vector.types.pojo.Schema(
            ImmutableList.of(
                org.apache.arrow.vector.types.pojo.Field.nullable(
                    "id", new ArrowType.Int(64, true))));

    byte[] schemaBytes;
    try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
      MessageSerializer.serialize(new WriteChannel(Channels.newChannel(out)), arrowSchema);
      schemaBytes = out.toByteArray();
    }

    // Prepare page 1 Arrow batch for initial response with 1 row
    byte[] page1BatchBytes;
    try (BufferAllocator allocator = new RootAllocator(Long.MAX_VALUE);
        BigIntVector idVector = new BigIntVector("id", allocator)) {
      idVector.allocateNew(1);
      idVector.set(0, 1L);
      idVector.setValueCount(1);
      try (VectorSchemaRoot root = new VectorSchemaRoot(ImmutableList.of(idVector))) {
        VectorUnloader unloader = new VectorUnloader(root);
        try (ArrowRecordBatch recordBatch = unloader.getRecordBatch();
            ByteArrayOutputStream out = new ByteArrayOutputStream()) {
          WriteChannel channel = new WriteChannel(Channels.newChannel(out));
          MessageSerializer.serialize(channel, recordBatch);
          page1BatchBytes = out.toByteArray();
        }
      }
    }

    // Prepare page 2 Arrow batch for streaming with 2 rows
    byte[] page2BatchBytes;
    try (BufferAllocator allocator = new RootAllocator(Long.MAX_VALUE);
        BigIntVector idVector = new BigIntVector("id", allocator)) {
      idVector.allocateNew(2);
      idVector.set(0, 2L);
      idVector.set(1, 3L);
      idVector.setValueCount(2);
      try (VectorSchemaRoot root = new VectorSchemaRoot(ImmutableList.of(idVector))) {
        VectorUnloader unloader = new VectorUnloader(root);
        try (ArrowRecordBatch recordBatch = unloader.getRecordBatch();
            ByteArrayOutputStream out = new ByteArrayOutputStream()) {
          WriteChannel channel = new WriteChannel(Channels.newChannel(out));
          MessageSerializer.serialize(channel, recordBatch);
          page2BatchBytes = out.toByteArray();
        }
      }
    }

    JobId queryJob = JobId.of(PROJECT, JOB).toBuilder().setLocation(LOCATION).build();
    com.google.api.services.bigquery.model.QueryResponse queryResponsePb =
        new com.google.api.services.bigquery.model.QueryResponse()
            .setQueryId("q-arrow-multipage-maxresults")
            .setJobComplete(true)
            .setJobReference(queryJob.toPb())
            .setTotalRows(BigInteger.valueOf(3L))
            .setPageToken("BG4QSSWFUAAQAAASA4EAAEEAQCAAKGQIBAABB7X7777QOIFQVYKQ====")
            .setArrowSchema(
                new com.google.api.services.bigquery.model.ArrowSchema()
                    .setSerializedSchema(BaseEncoding.base64().encode(schemaBytes)))
            .setArrowRecordBatch(
                new com.google.api.services.bigquery.model.ArrowRecordBatch()
                    .setSerializedRecordBatch(BaseEncoding.base64().encode(page1BatchBytes)));

    when(bigqueryRpcMock.queryRpcSkipExceptionTranslation(eq(PROJECT), any(QueryRequest.class)))
        .thenReturn(queryResponsePb);

    // Mock BigQueryReadClient for page 2
    @SuppressWarnings("unchecked")
    ServerStreamingCallable<ReadRowsRequest, ReadRowsResponse> mockCallable =
        mock(ServerStreamingCallable.class, withSettings().withoutAnnotations());
    @SuppressWarnings("unchecked")
    ServerStream<ReadRowsResponse> mockServerStream =
        mock(ServerStream.class, withSettings().withoutAnnotations());
    when(mockCallable.call(any(ReadRowsRequest.class))).thenReturn(mockServerStream);

    com.google.cloud.bigquery.storage.v1.ArrowRecordBatch protoBatch =
        com.google.cloud.bigquery.storage.v1.ArrowRecordBatch.newBuilder()
            .setSerializedRecordBatch(ByteString.copyFrom(page2BatchBytes))
            .build();
    ReadRowsResponse streamResponse =
        ReadRowsResponse.newBuilder().setArrowRecordBatch(protoBatch).build();
    when(mockServerStream.iterator())
        .thenAnswer(invocation -> ImmutableList.of(streamResponse).iterator());

    BigQueryReadClient mockReadClient =
        mock(BigQueryReadClient.class, withSettings().withoutAnnotations());
    when(mockReadClient.readRowsCallable()).thenReturn(mockCallable);

    bigquery = options.getService();
    ((BigQueryImpl) bigquery).setBigQueryReadClient(mockReadClient);

    QueryJobConfiguration config =
        QueryJobConfiguration.newBuilder("SELECT id FROM test")
            .setQueryResultsFormat(QueryResultsFormat.ARROW)
            .setMaxResults(2L)
            .build();
    TableResult result = bigquery.query(config);
    assertNotNull(result);
    assertTrue(result.hasNextPage());

    Page<FieldValueList> page2 = result.getNextPage();
    assertNotNull(page2);
    List<FieldValueList> page2Rows = ImmutableList.copyOf(page2.getValues());
    // Since maxResults configures the page size (2 rows), page2 contains the 2 rows from the stream
    assertEquals(2, page2Rows.size());
    assertEquals("2", page2Rows.get(0).get(0).getStringValue());
    assertEquals("3", page2Rows.get(1).get(0).getStringValue());
    // End of stream reached (total 3 rows read across pages 1 and 2), hasNextPage must be false
    assertFalse(page2.hasNextPage());
    assertNull(page2.getNextPage());

    // When maxResults is 1, page token is still preserved for subsequent pages
    QueryJobConfiguration configMax1 =
        QueryJobConfiguration.newBuilder("SELECT id FROM test")
            .setQueryResultsFormat(QueryResultsFormat.ARROW)
            .setMaxResults(1L)
            .build();
    TableResult resultMax1 = bigquery.query(configMax1);
    assertNotNull(resultMax1);
    assertTrue(resultMax1.hasNextPage());
    Page<FieldValueList> page2Max1 = resultMax1.getNextPage();
    assertNotNull(page2Max1);
    List<FieldValueList> page2Max1Rows = ImmutableList.copyOf(page2Max1.getValues());
    assertEquals(1, page2Max1Rows.size());
    assertEquals("2", page2Max1Rows.get(0).get(0).getStringValue());
  }

  @Test
  void testArrowQueryPageFetcherSerialization() throws Exception {
    org.apache.arrow.vector.types.pojo.Schema arrowSchema =
        new org.apache.arrow.vector.types.pojo.Schema(
            ImmutableList.of(
                org.apache.arrow.vector.types.pojo.Field.nullable(
                    "id", new ArrowType.Int(64, true))));

    byte[] schemaBytes;
    try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
      MessageSerializer.serialize(new WriteChannel(Channels.newChannel(out)), arrowSchema);
      schemaBytes = out.toByteArray();
    }

    JobId queryJob = JobId.of(PROJECT, JOB).toBuilder().setLocation(LOCATION).build();
    com.google.api.services.bigquery.model.QueryResponse queryResponsePb =
        new com.google.api.services.bigquery.model.QueryResponse()
            .setQueryId("q-arrow-multipage-ser")
            .setJobComplete(true)
            .setJobReference(queryJob.toPb())
            .setTotalRows(BigInteger.valueOf(2L))
            .setPageToken("1")
            .setArrowSchema(
                new com.google.api.services.bigquery.model.ArrowSchema()
                    .setSerializedSchema(BaseEncoding.base64().encode(schemaBytes)));

    when(bigqueryRpcMock.queryRpcSkipExceptionTranslation(eq(PROJECT), any(QueryRequest.class)))
        .thenReturn(queryResponsePb);

    bigquery = options.getService();

    QueryJobConfiguration config =
        QueryJobConfiguration.newBuilder("SELECT id FROM test")
            .setQueryResultsFormat(QueryResultsFormat.ARROW)
            .build();
    TableResult result = bigquery.query(config);
    assertNotNull(result);
    assertTrue(result.hasNextPage());
    assertEquals("1", result.getNextPageToken());

    // Serialize and deserialize TableResult
    ByteArrayOutputStream baos = new ByteArrayOutputStream();
    try (java.io.ObjectOutputStream oos = new java.io.ObjectOutputStream(baos)) {
      oos.writeObject(result);
    }

    TableResult deserializedResult;
    try (java.io.ObjectInputStream ois =
        new java.io.ObjectInputStream(new ByteArrayInputStream(baos.toByteArray()))) {
      deserializedResult = (TableResult) ois.readObject();
    }

    assertNotNull(deserializedResult);
    assertEquals(result.getSchema(), deserializedResult.getSchema());
    assertEquals(result.getTotalRows(), deserializedResult.getTotalRows());
    assertEquals(result.getQueryId(), deserializedResult.getQueryId());
    assertEquals("1", deserializedResult.getNextPageToken());
    assertTrue(deserializedResult.hasNextPage());
  }

  @Test
  void testQueryWithArrowFormatMissingSerializedSchema() throws Exception {
    JobId queryJob = JobId.of(PROJECT, JOB).toBuilder().setLocation(LOCATION).build();
    com.google.api.services.bigquery.model.QueryResponse queryResponsePb =
        new com.google.api.services.bigquery.model.QueryResponse()
            .setQueryId("q-arrow-missing-schema")
            .setJobComplete(true)
            .setJobReference(queryJob.toPb())
            .setTotalRows(BigInteger.valueOf(2L))
            .setSchema(TABLE_SCHEMA.toPb())
            .setArrowSchema(new com.google.api.services.bigquery.model.ArrowSchema());

    when(bigqueryRpcMock.queryRpcSkipExceptionTranslation(eq(PROJECT), any(QueryRequest.class)))
        .thenReturn(queryResponsePb);

    bigquery = options.getService();

    QueryJobConfiguration config =
        QueryJobConfiguration.newBuilder("SELECT id FROM test")
            .setQueryResultsFormat(QueryResultsFormat.ARROW)
            .build();
    BigQueryException e = assertThrows(BigQueryException.class, () -> bigquery.query(config));
    assertTrue(e.getMessage().contains("Arrow schema is missing from the response"));
  }

  @Test
  void testQueryWithArrowFormatIncompleteJob() throws Exception {
    JobId queryJob = JobId.of(PROJECT, JOB).toBuilder().setLocation(LOCATION).build();
    com.google.api.services.bigquery.model.QueryResponse queryResponsePb =
        new com.google.api.services.bigquery.model.QueryResponse()
            .setQueryId("q-arrow-incomplete")
            .setJobComplete(false)
            .setJobReference(queryJob.toPb());

    com.google.api.services.bigquery.model.JobStatus jobStatus =
        new com.google.api.services.bigquery.model.JobStatus().setState("DONE");

    com.google.api.services.bigquery.model.Job jobResponsePb =
        new com.google.api.services.bigquery.model.Job()
            .setJobReference(queryJob.toPb())
            .setStatus(jobStatus)
            .setConfiguration(
                new com.google.api.services.bigquery.model.JobConfiguration()
                    .setQuery(
                        new JobConfigurationQuery()
                            .setQuery("SELECT id FROM test")
                            .setDestinationTable(TABLE_ID.toPb())))
            .setStatistics(
                new com.google.api.services.bigquery.model.JobStatistics()
                    .setTotalSlotMs(50L)
                    .setQuery(
                        new com.google.api.services.bigquery.model.JobStatistics2()
                            .setStatementType("SELECT")
                            .setCacheHit(true)
                            .setTotalBytesBilled(100L)
                            .setTotalBytesProcessed(200L)));

    when(bigqueryRpcMock.queryRpcSkipExceptionTranslation(eq(PROJECT), any(QueryRequest.class)))
        .thenReturn(queryResponsePb);
    when(bigqueryRpcMock.getJobSkipExceptionTranslation(eq(PROJECT), eq(JOB), any(), any()))
        .thenReturn(jobResponsePb);
    when(bigqueryRpcMock.getQueryResultsSkipExceptionTranslation(
            eq(PROJECT), eq(JOB), any(), any()))
        .thenReturn(
            new GetQueryResultsResponse().setJobComplete(true).setJobReference(queryJob.toPb()));

    org.apache.arrow.vector.types.pojo.Schema arrowSchema =
        new org.apache.arrow.vector.types.pojo.Schema(
            ImmutableList.of(
                org.apache.arrow.vector.types.pojo.Field.nullable(
                    "id", new ArrowType.Int(64, true))));

    byte[] schemaBytes;
    try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
      MessageSerializer.serialize(new WriteChannel(Channels.newChannel(out)), arrowSchema);
      schemaBytes = out.toByteArray();
    }

    byte[] batchBytes;
    try (BufferAllocator allocator = new RootAllocator(Long.MAX_VALUE)) {
      BigIntVector idVector = new BigIntVector("id", allocator);
      idVector.allocateNew(1);
      idVector.set(0, 42L);
      idVector.setValueCount(1);
      try (VectorSchemaRoot root = new VectorSchemaRoot(ImmutableList.of(idVector))) {
        VectorUnloader unloader = new VectorUnloader(root);
        try (ArrowRecordBatch recordBatch = unloader.getRecordBatch();
            ByteArrayOutputStream out = new ByteArrayOutputStream()) {
          WriteChannel channel = new WriteChannel(Channels.newChannel(out));
          MessageSerializer.serialize(channel, recordBatch);
          batchBytes = out.toByteArray();
        }
      } finally {
        idVector.close();
      }
    }

    com.google.cloud.bigquery.storage.v1.ArrowRecordBatch protoBatch =
        com.google.cloud.bigquery.storage.v1.ArrowRecordBatch.newBuilder()
            .setSerializedRecordBatch(ByteString.copyFrom(batchBytes))
            .build();
    ReadRowsResponse streamResponse =
        ReadRowsResponse.newBuilder().setArrowRecordBatch(protoBatch).build();

    @SuppressWarnings("unchecked")
    ServerStreamingCallable<ReadRowsRequest, ReadRowsResponse> mockCallable =
        mock(ServerStreamingCallable.class, withSettings().withoutAnnotations());
    @SuppressWarnings("unchecked")
    ServerStream<ReadRowsResponse> mockServerStream =
        mock(ServerStream.class, withSettings().withoutAnnotations());
    when(mockCallable.call(any(ReadRowsRequest.class))).thenReturn(mockServerStream);
    when(mockServerStream.iterator()).thenReturn(ImmutableList.of(streamResponse).iterator());

    ReadSession readSession =
        ReadSession.newBuilder()
            .setName("projects/" + PROJECT + "/locations/" + LOCATION + "/sessions/session-1")
            .setArrowSchema(
                com.google.cloud.bigquery.storage.v1.ArrowSchema.newBuilder()
                    .setSerializedSchema(ByteString.copyFrom(schemaBytes)))
            .addStreams(ReadStream.newBuilder().setName("stream-1"))
            .build();

    BigQueryReadClient mockReadClient =
        mock(BigQueryReadClient.class, withSettings().withoutAnnotations());
    when(mockReadClient.createReadSession(any(CreateReadSessionRequest.class)))
        .thenReturn(readSession);
    when(mockReadClient.readRowsCallable()).thenReturn(mockCallable);

    bigquery = options.getService();
    ((BigQueryImpl) bigquery).setBigQueryReadClient(mockReadClient);

    QueryJobConfiguration config =
        QueryJobConfiguration.newBuilder("SELECT id FROM test")
            .setQueryResultsFormat(QueryResultsFormat.ARROW)
            .build();

    TableResult result = bigquery.query(config);

    assertNotNull(result);
    assertEquals(1, Iterables.size(result.iterateAll()));
    FieldValueList row = result.iterateAll().iterator().next();
    assertEquals(42L, row.get("id").getLongValue());
    assertEquals(50L, result.getTotalSlotMs().longValue());
    assertEquals(100L, result.getTotalBytesBilled().longValue());
    assertEquals(200L, result.getTotalBytesProcessed().longValue());
    assertTrue(result.getCacheHit());
    assertEquals(StatementType.SELECT, result.getStatementType());
  }

  @Test
  void testQueryWithArrowFormatIncompleteJobMissingJobReference() throws Exception {
    com.google.api.services.bigquery.model.QueryResponse queryResponsePb =
        new com.google.api.services.bigquery.model.QueryResponse()
            .setQueryId("q-arrow-incomplete-no-job")
            .setJobComplete(false);

    when(bigqueryRpcMock.queryRpcSkipExceptionTranslation(eq(PROJECT), any(QueryRequest.class)))
        .thenReturn(queryResponsePb);

    bigquery = options.getService();

    QueryJobConfiguration config =
        QueryJobConfiguration.newBuilder("SELECT id FROM test")
            .setQueryResultsFormat(QueryResultsFormat.ARROW)
            .build();

    BigQueryException e = assertThrows(BigQueryException.class, () -> bigquery.query(config));
    assertTrue(
        e.getMessage()
            .contains(
                "Query is incomplete, but no job reference was returned to await completion."));
  }

  @Test
  void testQueryWithArrowFormatIncompleteJobJobNotFound() throws Exception {
    JobId queryJob = JobId.of(PROJECT, JOB).toBuilder().setLocation(LOCATION).build();
    com.google.api.services.bigquery.model.QueryResponse queryResponsePb =
        new com.google.api.services.bigquery.model.QueryResponse()
            .setQueryId("q-arrow-incomplete")
            .setJobComplete(false)
            .setJobReference(queryJob.toPb());

    when(bigqueryRpcMock.queryRpcSkipExceptionTranslation(eq(PROJECT), any(QueryRequest.class)))
        .thenReturn(queryResponsePb);
    when(bigqueryRpcMock.getJobSkipExceptionTranslation(eq(PROJECT), eq(JOB), any(), any()))
        .thenThrow(new BigQueryException(404, "Not Found"));

    bigquery = options.getService();

    QueryJobConfiguration config =
        QueryJobConfiguration.newBuilder("SELECT id FROM test")
            .setQueryResultsFormat(QueryResultsFormat.ARROW)
            .build();

    BigQueryException e = assertThrows(BigQueryException.class, () -> bigquery.query(config));
    assertTrue(e.getMessage().contains("Job no longer exists or could not be retrieved"));
  }

  @Test
  void testQueryWithArrowFormatOpaquePageToken() throws Exception {
    org.apache.arrow.vector.types.pojo.Schema arrowSchema =
        new org.apache.arrow.vector.types.pojo.Schema(
            ImmutableList.of(
                org.apache.arrow.vector.types.pojo.Field.nullable(
                    "id", new ArrowType.Int(64, true))));

    byte[] schemaBytes;
    try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
      MessageSerializer.serialize(new WriteChannel(Channels.newChannel(out)), arrowSchema);
      schemaBytes = out.toByteArray();
    }

    JobId queryJob = JobId.of(PROJECT, JOB).toBuilder().setLocation(LOCATION).build();
    com.google.api.services.bigquery.model.QueryResponse queryResponsePb =
        new com.google.api.services.bigquery.model.QueryResponse()
            .setQueryId("q-arrow-opaque-token")
            .setJobComplete(true)
            .setJobReference(queryJob.toPb())
            .setTotalRows(BigInteger.valueOf(2L))
            .setPageToken("BG4QSSWFUAAQAAASA4EAAEEAQCAAKGQIBAABB7X7777QOIFQVYKQ====")
            .setArrowSchema(
                new com.google.api.services.bigquery.model.ArrowSchema()
                    .setSerializedSchema(BaseEncoding.base64().encode(schemaBytes)));

    when(bigqueryRpcMock.queryRpcSkipExceptionTranslation(eq(PROJECT), any(QueryRequest.class)))
        .thenReturn(queryResponsePb);

    bigquery = options.getService();

    QueryJobConfiguration config =
        QueryJobConfiguration.newBuilder("SELECT id FROM test")
            .setQueryResultsFormat(QueryResultsFormat.ARROW)
            .build();
    TableResult result = bigquery.query(config);
    assertNotNull(result);
    assertTrue(result.hasNextPage());
    assertEquals(
        "BG4QSSWFUAAQAAASA4EAAEEAQCAAKGQIBAABB7X7777QOIFQVYKQ====", result.getNextPageToken());
  }

  @Test
  void testGetQueryResults() throws IOException {
    JobId queryJob = JobId.of(JOB);
    GetQueryResultsResponse responsePb =
        new GetQueryResultsResponse()
            .setEtag("etag")
            .setJobReference(queryJob.toPb())
            .setRows(ImmutableList.of(TABLE_ROW))
            .setJobComplete(true)
            .setCacheHit(false)
            .setPageToken(CURSOR)
            .setTotalBytesProcessed(42L)
            .setTotalRows(BigInteger.valueOf(1L));
    when(bigqueryRpcMock.getQueryResultsSkipExceptionTranslation(
            PROJECT, JOB, null, EMPTY_RPC_OPTIONS))
        .thenReturn(responsePb);
    bigquery = options.getService();
    QueryResponse response = bigquery.getQueryResults(queryJob);
    assertEquals(true, response.getCompleted());
    assertEquals(null, response.getSchema());
    verify(bigqueryRpcMock)
        .getQueryResultsSkipExceptionTranslation(PROJECT, JOB, null, EMPTY_RPC_OPTIONS);
  }

  @Test
  void testGetQueryResultsRetry() throws IOException {
    JobId queryJob = JobId.of(JOB);
    GetQueryResultsResponse responsePb =
        new GetQueryResultsResponse()
            .setEtag("etag")
            .setJobReference(queryJob.toPb())
            .setRows(ImmutableList.of(TABLE_ROW))
            .setJobComplete(true)
            .setCacheHit(false)
            .setPageToken(CURSOR)
            .setTotalBytesProcessed(42L)
            .setTotalRows(BigInteger.valueOf(1L));

    when(bigqueryRpcMock.getQueryResultsSkipExceptionTranslation(
            PROJECT, JOB, null, EMPTY_RPC_OPTIONS))
        .thenThrow(new BigQueryException(500, "InternalError"))
        .thenThrow(new BigQueryException(502, "Bad Gateway"))
        .thenThrow(new BigQueryException(503, "Service Unavailable"))
        .thenThrow(new BigQueryException(504, "Gateway Timeout"))
        .thenThrow(
            new BigQueryException(
                400,
                BigQueryErrorMessages
                    .RATE_LIMIT_EXCEEDED_MSG)) // retrial on based on RATE_LIMIT_EXCEEDED_MSG
        .thenReturn(responsePb);

    bigquery =
        options.toBuilder()
            .setRetrySettings(ServiceOptions.getDefaultRetrySettings())
            .build()
            .getService();

    QueryResponse response = bigquery.getQueryResults(queryJob);
    assertEquals(true, response.getCompleted());
    assertEquals(null, response.getSchema());
    // IMP: Unable to test for idempotency of the requests using getQueryResults(PROJECT, JOB, null,
    // EMPTY_RPC_OPTIONS) as there is no
    // identifier in this method which will can potentially differ and which can be used to
    // establish idempotency
    verify(bigqueryRpcMock, times(6))
        .getQueryResultsSkipExceptionTranslation(PROJECT, JOB, null, EMPTY_RPC_OPTIONS);
  }

  @Test
  void testGetQueryResultsWithProject() throws IOException {
    JobId queryJob = JobId.of(OTHER_PROJECT, JOB);
    GetQueryResultsResponse responsePb =
        new GetQueryResultsResponse()
            .setEtag("etag")
            .setJobReference(queryJob.toPb())
            .setRows(ImmutableList.of(TABLE_ROW))
            .setJobComplete(true)
            .setCacheHit(false)
            .setPageToken(CURSOR)
            .setTotalBytesProcessed(42L)
            .setTotalRows(BigInteger.valueOf(1L));
    when(bigqueryRpcMock.getQueryResultsSkipExceptionTranslation(
            OTHER_PROJECT, JOB, null, EMPTY_RPC_OPTIONS))
        .thenReturn(responsePb);
    bigquery = options.getService();
    QueryResponse response = bigquery.getQueryResults(queryJob);
    assertTrue(response.getCompleted());
    assertEquals(null, response.getSchema());
    verify(bigqueryRpcMock)
        .getQueryResultsSkipExceptionTranslation(OTHER_PROJECT, JOB, null, EMPTY_RPC_OPTIONS);
  }

  @Test
  void testGetQueryResultsWithOptions() throws IOException {
    JobId queryJob = JobId.of(PROJECT, JOB);
    GetQueryResultsResponse responsePb =
        new GetQueryResultsResponse()
            .setJobReference(queryJob.toPb())
            .setRows(ImmutableList.of(TABLE_ROW))
            .setJobComplete(true)
            .setCacheHit(false)
            .setPageToken(CURSOR)
            .setTotalBytesProcessed(42L)
            .setTotalRows(BigInteger.valueOf(1L));
    when(bigqueryRpcMock.getQueryResultsSkipExceptionTranslation(
            PROJECT, JOB, null, QUERY_RESULTS_OPTIONS))
        .thenReturn(responsePb);
    bigquery = options.getService();
    QueryResponse response =
        bigquery.getQueryResults(
            queryJob,
            QUERY_RESULTS_OPTION_TIME,
            QUERY_RESULTS_OPTION_INDEX,
            QUERY_RESULTS_OPTION_PAGE_SIZE,
            QUERY_RESULTS_OPTION_PAGE_TOKEN);
    assertEquals(true, response.getCompleted());
    assertEquals(null, response.getSchema());
    verify(bigqueryRpcMock)
        .getQueryResultsSkipExceptionTranslation(PROJECT, JOB, null, QUERY_RESULTS_OPTIONS);
  }

  @Test
  void testGetDatasetRetryableException() throws IOException {
    when(bigqueryRpcMock.getDatasetSkipExceptionTranslation(PROJECT, DATASET, EMPTY_RPC_OPTIONS))
        .thenThrow(new BigQueryException(500, "InternalError"))
        .thenReturn(DATASET_INFO_WITH_PROJECT.toPb());
    bigquery =
        options.toBuilder()
            .setRetrySettings(ServiceOptions.getDefaultRetrySettings())
            .build()
            .getService();
    Dataset dataset = bigquery.getDataset(DATASET);
    assertEquals(
        new Dataset(bigquery, new DatasetInfo.BuilderImpl(DATASET_INFO_WITH_PROJECT)), dataset);
    verify(bigqueryRpcMock, times(2))
        .getDatasetSkipExceptionTranslation(PROJECT, DATASET, EMPTY_RPC_OPTIONS);
  }

  @Test
  void testNonRetryableException() throws IOException {
    String exceptionMessage = "Not Implemented";
    when(bigqueryRpcMock.getDatasetSkipExceptionTranslation(PROJECT, DATASET, EMPTY_RPC_OPTIONS))
        .thenThrow(new BigQueryException(501, exceptionMessage));
    bigquery =
        options.toBuilder()
            .setRetrySettings(ServiceOptions.getDefaultRetrySettings())
            .build()
            .getService();
    BigQueryException ex =
        Assertions.assertThrows(
            BigQueryException.class, () -> bigquery.getDataset(DatasetId.of(DATASET)));
    assertEquals(exceptionMessage, ex.getMessage());
    verify(bigqueryRpcMock).getDatasetSkipExceptionTranslation(PROJECT, DATASET, EMPTY_RPC_OPTIONS);
  }

  @Test
  void testRuntimeException() throws IOException {
    String exceptionMessage = "Artificial runtime exception";
    when(bigqueryRpcMock.getDatasetSkipExceptionTranslation(PROJECT, DATASET, EMPTY_RPC_OPTIONS))
        .thenThrow(new RuntimeException(exceptionMessage));
    bigquery =
        options.toBuilder()
            .setRetrySettings(ServiceOptions.getDefaultRetrySettings())
            .build()
            .getService();
    BigQueryException ex =
        Assertions.assertThrows(BigQueryException.class, () -> bigquery.getDataset(DATASET));
    assertTrue(ex.getMessage().endsWith(exceptionMessage));
    verify(bigqueryRpcMock).getDatasetSkipExceptionTranslation(PROJECT, DATASET, EMPTY_RPC_OPTIONS);
  }

  @Test
  void testQueryDryRun() throws Exception {
    // https://github.com/googleapis/google-cloud-java/issues/2479
    UnsupportedOperationException ex =
        Assertions.assertThrows(
            UnsupportedOperationException.class,
            () ->
                options.toBuilder()
                    .setRetrySettings(ServiceOptions.getDefaultRetrySettings())
                    .build()
                    .getService()
                    .query(QueryJobConfiguration.newBuilder("foo").setDryRun(true).build()));
    Assertions.assertNotNull(ex.getMessage());
  }

  @Test
  void testFastQuerySQLShouldRetry() throws Exception {
    com.google.api.services.bigquery.model.QueryResponse responsePb =
        new com.google.api.services.bigquery.model.QueryResponse()
            .setCacheHit(false)
            .setJobComplete(true)
            .setRows(ImmutableList.of(TABLE_ROW))
            .setPageToken(null)
            .setTotalBytesProcessed(42L)
            .setTotalRows(BigInteger.valueOf(1L))
            .setSchema(TABLE_SCHEMA.toPb());

    when(bigqueryRpcMock.queryRpcSkipExceptionTranslation(eq(PROJECT), requestPbCapture.capture()))
        .thenThrow(new BigQueryException(500, "InternalError"))
        .thenThrow(new BigQueryException(502, "Bad Gateway"))
        .thenThrow(new BigQueryException(503, "Service Unavailable"))
        .thenThrow(new BigQueryException(504, "Gateway Timeout"))
        .thenReturn(responsePb);

    bigquery =
        options.toBuilder()
            .setRetrySettings(ServiceOptions.getDefaultRetrySettings())
            .build()
            .getService();

    TableResult response = bigquery.query(QUERY_JOB_CONFIGURATION_FOR_QUERY);
    assertEquals(TABLE_SCHEMA, response.getSchema());
    assertEquals(1, response.getTotalRows());

    List<QueryRequest> allRequests = requestPbCapture.getAllValues();
    boolean idempotent = true;
    String firstRequestId = allRequests.get(0).getRequestId();
    for (QueryRequest request : allRequests) {
      idempotent = request.getRequestId().equals(firstRequestId);
    }
    assertTrue(idempotent);

    verify(bigqueryRpcMock, times(5))
        .queryRpcSkipExceptionTranslation(eq(PROJECT), requestPbCapture.capture());
  }

  @Test
  void testFastQueryDMLShouldRetry() throws Exception {
    com.google.api.services.bigquery.model.QueryResponse responsePb =
        new com.google.api.services.bigquery.model.QueryResponse()
            .setCacheHit(false)
            .setJobComplete(true)
            .setRows(ImmutableList.of(TABLE_ROW))
            .setPageToken(null)
            .setTotalBytesProcessed(42L)
            .setNumDmlAffectedRows(1L)
            .setSchema(TABLE_SCHEMA.toPb());

    when(bigqueryRpcMock.queryRpcSkipExceptionTranslation(eq(PROJECT), requestPbCapture.capture()))
        .thenThrow(new BigQueryException(500, "InternalError"))
        .thenThrow(new BigQueryException(502, "Bad Gateway"))
        .thenThrow(new BigQueryException(503, "Service Unavailable"))
        .thenThrow(new BigQueryException(504, "Gateway Timeout"))
        .thenReturn(responsePb);

    bigquery =
        options.toBuilder()
            .setRetrySettings(ServiceOptions.getDefaultRetrySettings())
            .build()
            .getService();

    TableResult response = bigquery.query(QUERY_JOB_CONFIGURATION_FOR_DMLQUERY);
    assertEquals(TABLE_SCHEMA, response.getSchema());
    assertEquals(1, response.getTotalRows());

    List<QueryRequest> allRequests = requestPbCapture.getAllValues();
    boolean idempotent = true;
    String firstRequestId = allRequests.get(0).getRequestId();
    for (QueryRequest request : allRequests) {
      idempotent = request.getRequestId().equals(firstRequestId);
    }
    assertTrue(idempotent);

    verify(bigqueryRpcMock, times(5))
        .queryRpcSkipExceptionTranslation(eq(PROJECT), requestPbCapture.capture());
  }

  @Test
  void testFastQueryRateLimitIdempotency() throws Exception {
    com.google.api.services.bigquery.model.QueryResponse responsePb =
        new com.google.api.services.bigquery.model.QueryResponse()
            .setCacheHit(false)
            .setJobComplete(true)
            .setRows(ImmutableList.of(TABLE_ROW))
            .setPageToken(null)
            .setTotalBytesProcessed(42L)
            .setNumDmlAffectedRows(1L)
            .setSchema(TABLE_SCHEMA.toPb());

    when(bigqueryRpcMock.queryRpcSkipExceptionTranslation(eq(PROJECT), requestPbCapture.capture()))
        .thenThrow(new BigQueryException(500, "InternalError"))
        .thenThrow(new BigQueryException(502, "Bad Gateway"))
        .thenThrow(new BigQueryException(503, "Service Unavailable"))
        .thenThrow(new BigQueryException(504, "Gateway Timeout"))
        .thenThrow(
            new BigQueryException(
                400, RATE_LIMIT_ERROR_MSG)) // retrial on based on RATE_LIMIT_EXCEEDED_MSG
        .thenReturn(responsePb);

    bigquery =
        options.toBuilder()
            .setRetrySettings(ServiceOptions.getDefaultRetrySettings())
            .build()
            .getService();

    TableResult response = bigquery.query(QUERY_JOB_CONFIGURATION_FOR_DMLQUERY);
    assertEquals(TABLE_SCHEMA, response.getSchema());
    assertEquals(1, response.getTotalRows());

    List<QueryRequest> allRequests = requestPbCapture.getAllValues();
    boolean idempotent = true;
    String firstRequestId = allRequests.get(0).getRequestId();
    for (QueryRequest request : allRequests) {
      idempotent =
          idempotent
              && request
                  .getRequestId()
                  .equals(firstRequestId); // all the requestIds should be the same
    }

    assertTrue(idempotent);
    verify(bigqueryRpcMock, times(6))
        .queryRpcSkipExceptionTranslation(eq(PROJECT), requestPbCapture.capture());
  }

  @Test
  void testRateLimitRegEx() throws Exception {
    String msg2 =
        "Job eceeded rate limits: Your table exceeded quota for table update operations. For more"
            + " information, see https://cloud.google.com/bigquery/docs/troubleshoot-quotas";
    String msg3 = "exceeded rate exceeded quota for table update";
    String msg4 = "exceeded rate limits";
    assertTrue(
        BigQueryRetryAlgorithm.matchRegEx(
            BigQueryErrorMessages.RetryRegExPatterns.RATE_LIMIT_EXCEEDED_REGEX,
            RATE_LIMIT_ERROR_MSG));
    assertFalse(
        BigQueryRetryAlgorithm.matchRegEx(
            BigQueryErrorMessages.RetryRegExPatterns.RATE_LIMIT_EXCEEDED_REGEX,
            msg2.toLowerCase()));
    assertFalse(
        BigQueryRetryAlgorithm.matchRegEx(
            BigQueryErrorMessages.RetryRegExPatterns.RATE_LIMIT_EXCEEDED_REGEX,
            msg3.toLowerCase()));
    assertTrue(
        BigQueryRetryAlgorithm.matchRegEx(
            BigQueryErrorMessages.RetryRegExPatterns.RATE_LIMIT_EXCEEDED_REGEX,
            msg4.toLowerCase()));
  }

  @Test
  void testFastQueryDDLShouldRetry() throws Exception {
    com.google.api.services.bigquery.model.QueryResponse responsePb =
        new com.google.api.services.bigquery.model.QueryResponse()
            .setCacheHit(false)
            .setJobComplete(true)
            .setRows(ImmutableList.of(TABLE_ROW))
            .setPageToken(null)
            .setTotalBytesProcessed(42L)
            .setSchema(TABLE_SCHEMA.toPb());

    when(bigqueryRpcMock.queryRpcSkipExceptionTranslation(eq(PROJECT), requestPbCapture.capture()))
        .thenThrow(new BigQueryException(500, "InternalError"))
        .thenThrow(new BigQueryException(502, "Bad Gateway"))
        .thenThrow(new BigQueryException(503, "Service Unavailable"))
        .thenThrow(new BigQueryException(504, "Gateway Timeout"))
        .thenReturn(responsePb);

    bigquery =
        options.toBuilder()
            .setRetrySettings(ServiceOptions.getDefaultRetrySettings())
            .build()
            .getService();

    TableResult response = bigquery.query(QUERY_JOB_CONFIGURATION_FOR_DDLQUERY);
    assertEquals(TABLE_SCHEMA, response.getSchema());
    assertEquals(0, response.getTotalRows());

    List<QueryRequest> allRequests = requestPbCapture.getAllValues();
    boolean idempotent = true;
    String firstRequestId = allRequests.get(0).getRequestId();
    for (QueryRequest request : allRequests) {
      idempotent = request.getRequestId().equals(firstRequestId);
    }
    assertTrue(idempotent);

    verify(bigqueryRpcMock, times(5))
        .queryRpcSkipExceptionTranslation(eq(PROJECT), requestPbCapture.capture());
  }

  @Test
  void testFastQueryBigQueryException() throws InterruptedException, IOException {
    List<ErrorProto> errorProtoList =
        ImmutableList.of(
            new ErrorProto()
                .setMessage("Backend error1")
                .setLocation("testLocation1")
                .setReason("Backend issue1"),
            new ErrorProto()
                .setMessage("Backend error2")
                .setLocation("testLocation2")
                .setReason("Backend issue2"));
    com.google.api.services.bigquery.model.QueryResponse responsePb =
        new com.google.api.services.bigquery.model.QueryResponse()
            .setJobComplete(true)
            .setPageToken(null)
            .setErrors(errorProtoList);

    when(bigqueryRpcMock.queryRpcSkipExceptionTranslation(eq(PROJECT), requestPbCapture.capture()))
        .thenReturn(responsePb);

    bigquery = options.getService();
    BigQueryException ex =
        Assertions.assertThrows(
            BigQueryException.class, () -> bigquery.query(QUERY_JOB_CONFIGURATION_FOR_QUERY));
    assertEquals(Lists.transform(errorProtoList, BigQueryError.FROM_PB_FUNCTION), ex.getErrors());

    QueryRequest requestPb = requestPbCapture.getValue();
    assertEquals(QUERY_JOB_CONFIGURATION_FOR_QUERY.getQuery(), requestPb.getQuery());
    assertEquals(
        QUERY_JOB_CONFIGURATION_FOR_QUERY.getDefaultDataset().getDataset(),
        requestPb.getDefaultDataset().getDatasetId());
    assertEquals(QUERY_JOB_CONFIGURATION_FOR_QUERY.useQueryCache(), requestPb.getUseQueryCache());
    verify(bigqueryRpcMock)
        .queryRpcSkipExceptionTranslation(eq(PROJECT), requestPbCapture.capture());
  }

  @Test
  void testCreateRoutine() throws IOException {
    RoutineInfo routineInfo = ROUTINE_INFO.setProjectId(OTHER_PROJECT);
    when(bigqueryRpcMock.createSkipExceptionTranslation(routineInfo.toPb(), EMPTY_RPC_OPTIONS))
        .thenReturn(routineInfo.toPb());
    BigQueryOptions bigQueryOptions =
        createBigQueryOptionsForProject(OTHER_PROJECT, rpcFactoryMock);
    bigquery = bigQueryOptions.getService();
    Routine actualRoutine = bigquery.create(routineInfo);
    assertEquals(new Routine(bigquery, new RoutineInfo.BuilderImpl(routineInfo)), actualRoutine);
    verify(bigqueryRpcMock).createSkipExceptionTranslation(routineInfo.toPb(), EMPTY_RPC_OPTIONS);
  }

  @Test
  void testGetRoutine() throws IOException {
    when(bigqueryRpcMock.getRoutineSkipExceptionTranslation(
            PROJECT, DATASET, ROUTINE, EMPTY_RPC_OPTIONS))
        .thenReturn(ROUTINE_INFO.toPb());
    bigquery = options.getService();
    Routine routine = bigquery.getRoutine(DATASET, ROUTINE);
    assertEquals(new Routine(bigquery, new RoutineInfo.BuilderImpl(ROUTINE_INFO)), routine);
    verify(bigqueryRpcMock)
        .getRoutineSkipExceptionTranslation(PROJECT, DATASET, ROUTINE, EMPTY_RPC_OPTIONS);
  }

  @Test
  void testGetRoutineWithRountineId() throws IOException {
    when(bigqueryRpcMock.getRoutineSkipExceptionTranslation(
            PROJECT, DATASET, ROUTINE, EMPTY_RPC_OPTIONS))
        .thenReturn(ROUTINE_INFO.toPb());
    bigquery = options.getService();
    Routine routine = bigquery.getRoutine(ROUTINE_ID);
    assertEquals(new Routine(bigquery, new RoutineInfo.BuilderImpl(ROUTINE_INFO)), routine);
    verify(bigqueryRpcMock)
        .getRoutineSkipExceptionTranslation(PROJECT, DATASET, ROUTINE, EMPTY_RPC_OPTIONS);
  }

  @Test
  void testGetRoutineWithEnabledThrowNotFoundException() throws IOException {
    when(bigqueryRpcMock.getRoutineSkipExceptionTranslation(
            PROJECT, DATASET, ROUTINE, EMPTY_RPC_OPTIONS))
        .thenThrow(new BigQueryException(404, "Routine not found"));
    options.setThrowNotFound(true);
    bigquery = options.getService();
    BigQueryException ex =
        Assertions.assertThrows(BigQueryException.class, () -> bigquery.getRoutine(ROUTINE_ID));
    assertEquals("Routine not found", ex.getMessage());
    verify(bigqueryRpcMock)
        .getRoutineSkipExceptionTranslation(PROJECT, DATASET, ROUTINE, EMPTY_RPC_OPTIONS);
  }

  @Test
  void testUpdateRoutine() throws IOException {
    RoutineInfo updatedRoutineInfo =
        ROUTINE_INFO.setProjectId(OTHER_PROJECT).toBuilder()
            .setDescription("newDescription")
            .build();
    when(bigqueryRpcMock.updateSkipExceptionTranslation(
            updatedRoutineInfo.toPb(), EMPTY_RPC_OPTIONS))
        .thenReturn(updatedRoutineInfo.toPb());
    BigQueryOptions bigQueryOptions =
        createBigQueryOptionsForProject(OTHER_PROJECT, rpcFactoryMock);
    bigquery = bigQueryOptions.getService();
    Routine routine = bigquery.update(updatedRoutineInfo);
    assertEquals(new Routine(bigquery, new RoutineInfo.BuilderImpl(updatedRoutineInfo)), routine);
    verify(bigqueryRpcMock)
        .updateSkipExceptionTranslation(updatedRoutineInfo.toPb(), EMPTY_RPC_OPTIONS);
  }

  @Test
  void testListRoutines() throws IOException {
    bigquery = options.getService();
    ImmutableList<Routine> routineList =
        ImmutableList.of(new Routine(bigquery, new RoutineInfo.BuilderImpl(ROUTINE_INFO)));
    Tuple<String, Iterable<com.google.api.services.bigquery.model.Routine>> result =
        Tuple.of(CURSOR, Iterables.transform(routineList, RoutineInfo.TO_PB_FUNCTION));
    when(bigqueryRpcMock.listRoutinesSkipExceptionTranslation(PROJECT, DATASET, EMPTY_RPC_OPTIONS))
        .thenReturn(result);
    Page<Routine> page = bigquery.listRoutines(DATASET);
    assertEquals(CURSOR, page.getNextPageToken());
    assertArrayEquals(routineList.toArray(), Iterables.toArray(page.getValues(), Routine.class));
    verify(bigqueryRpcMock)
        .listRoutinesSkipExceptionTranslation(PROJECT, DATASET, EMPTY_RPC_OPTIONS);
  }

  @Test
  void testListRoutinesWithDatasetId() throws IOException {
    bigquery = options.getService();
    ImmutableList<Routine> routineList =
        ImmutableList.of(new Routine(bigquery, new RoutineInfo.BuilderImpl(ROUTINE_INFO)));
    Tuple<String, Iterable<com.google.api.services.bigquery.model.Routine>> result =
        Tuple.of(CURSOR, Iterables.transform(routineList, RoutineInfo.TO_PB_FUNCTION));
    when(bigqueryRpcMock.listRoutinesSkipExceptionTranslation(PROJECT, DATASET, EMPTY_RPC_OPTIONS))
        .thenReturn(result);
    Page<Routine> page = bigquery.listRoutines(DatasetId.of(PROJECT, DATASET));
    assertEquals(CURSOR, page.getNextPageToken());
    assertArrayEquals(routineList.toArray(), Iterables.toArray(page.getValues(), Routine.class));
    verify(bigqueryRpcMock)
        .listRoutinesSkipExceptionTranslation(PROJECT, DATASET, EMPTY_RPC_OPTIONS);
  }

  @Test
  void testDeleteRoutine() throws IOException {
    when(bigqueryRpcMock.deleteRoutineSkipExceptionTranslation(PROJECT, DATASET, ROUTINE))
        .thenReturn(true);
    bigquery = options.getService();
    assertTrue(bigquery.delete(ROUTINE_ID));
    verify(bigqueryRpcMock).deleteRoutineSkipExceptionTranslation(PROJECT, DATASET, ROUTINE);
  }

  @Test
  void testWriteWithJob() throws IOException {
    bigquery = options.getService();
    Job job = new Job(bigquery, new JobInfo.BuilderImpl(JOB_INFO));
    when(bigqueryRpcMock.openSkipExceptionTranslation(
            new com.google.api.services.bigquery.model.Job()
                .setJobReference(JOB_INFO.getJobId().toPb())
                .setConfiguration(LOAD_CONFIGURATION.toPb())))
        .thenReturn(UPLOAD_ID);
    when(bigqueryRpcMock.writeSkipExceptionTranslation(
            eq(UPLOAD_ID), capturedBuffer.capture(), eq(0), eq(0L), eq(0), eq(true)))
        .thenReturn(job.toPb());
    writer = new TableDataWriteChannel(options, JOB_INFO.getJobId(), LOAD_CONFIGURATION);
    writer.close();
    assertEquals(job, writer.getJob());
    bigquery.writer(JOB_INFO.getJobId(), LOAD_CONFIGURATION);
    verify(bigqueryRpcMock)
        .openSkipExceptionTranslation(
            new com.google.api.services.bigquery.model.Job()
                .setJobReference(JOB_INFO.getJobId().toPb())
                .setConfiguration(LOAD_CONFIGURATION.toPb()));
    verify(bigqueryRpcMock)
        .writeSkipExceptionTranslation(
            eq(UPLOAD_ID), capturedBuffer.capture(), eq(0), eq(0L), eq(0), eq(true));
  }

  @Test
  void testWriteChannel() throws IOException {
    bigquery = options.getService();
    Job job = new Job(bigquery, new JobInfo.BuilderImpl(JOB_INFO));
    when(bigqueryRpcMock.openSkipExceptionTranslation(
            new com.google.api.services.bigquery.model.Job()
                .setJobReference(JOB_INFO.getJobId().toPb())
                .setConfiguration(LOAD_CONFIGURATION.toPb())))
        .thenReturn(UPLOAD_ID);
    when(bigqueryRpcMock.writeSkipExceptionTranslation(
            eq(UPLOAD_ID), capturedBuffer.capture(), eq(0), eq(0L), eq(0), eq(true)))
        .thenReturn(job.toPb());
    writer = new TableDataWriteChannel(options, JOB_INFO.getJobId(), LOAD_CONFIGURATION);
    writer.close();
    assertEquals(job, writer.getJob());
    bigquery.writer(LOAD_CONFIGURATION);
    verify(bigqueryRpcMock)
        .openSkipExceptionTranslation(
            new com.google.api.services.bigquery.model.Job()
                .setJobReference(JOB_INFO.getJobId().toPb())
                .setConfiguration(LOAD_CONFIGURATION.toPb()));
    verify(bigqueryRpcMock)
        .writeSkipExceptionTranslation(
            eq(UPLOAD_ID), capturedBuffer.capture(), eq(0), eq(0L), eq(0), eq(true));
  }

  @Test
  void testGetIamPolicy() throws IOException {
    final String resourceId =
        String.format("projects/%s/datasets/%s/tables/%s", PROJECT, DATASET, TABLE);
    final com.google.api.services.bigquery.model.Policy apiPolicy =
        PolicyHelper.convertToApiPolicy(SAMPLE_IAM_POLICY);
    when(bigqueryRpcMock.getIamPolicySkipExceptionTranslation(resourceId, EMPTY_RPC_OPTIONS))
        .thenReturn(apiPolicy);
    bigquery = options.getService();
    Policy policy = bigquery.getIamPolicy(TABLE_ID);
    assertEquals(policy, SAMPLE_IAM_POLICY);
    verify(bigqueryRpcMock).getIamPolicySkipExceptionTranslation(resourceId, EMPTY_RPC_OPTIONS);
  }

  @Test
  void testSetIamPolicy() throws IOException {
    final String resourceId =
        String.format("projects/%s/datasets/%s/tables/%s", PROJECT, DATASET, TABLE);
    final com.google.api.services.bigquery.model.Policy apiPolicy =
        PolicyHelper.convertToApiPolicy(SAMPLE_IAM_POLICY);
    when(bigqueryRpcMock.setIamPolicySkipExceptionTranslation(
            resourceId, apiPolicy, EMPTY_RPC_OPTIONS))
        .thenReturn(apiPolicy);
    bigquery = options.getService();
    Policy returnedPolicy = bigquery.setIamPolicy(TABLE_ID, SAMPLE_IAM_POLICY);
    assertEquals(returnedPolicy, SAMPLE_IAM_POLICY);
    verify(bigqueryRpcMock)
        .setIamPolicySkipExceptionTranslation(resourceId, apiPolicy, EMPTY_RPC_OPTIONS);
  }

  @Test
  void testTestIamPermissions() throws IOException {
    final String resourceId =
        String.format("projects/%s/datasets/%s/tables/%s", PROJECT, DATASET, TABLE);
    final List<String> checkedPermissions = ImmutableList.<String>of("foo", "bar", "baz");
    final List<String> grantedPermissions = ImmutableList.<String>of("foo", "bar");
    final com.google.api.services.bigquery.model.TestIamPermissionsResponse response =
        new com.google.api.services.bigquery.model.TestIamPermissionsResponse()
            .setPermissions(grantedPermissions);
    when(bigqueryRpcMock.testIamPermissionsSkipExceptionTranslation(
            resourceId, checkedPermissions, EMPTY_RPC_OPTIONS))
        .thenReturn(response);
    bigquery = options.getService();
    List<String> perms = bigquery.testIamPermissions(TABLE_ID, checkedPermissions);
    assertEquals(perms, grantedPermissions);
    verify(bigqueryRpcMock)
        .testIamPermissionsSkipExceptionTranslation(
            resourceId, checkedPermissions, EMPTY_RPC_OPTIONS);
  }

  @Test
  void testTestIamPermissionsWhenNoPermissionsGranted() throws IOException {
    final String resourceId =
        String.format("projects/%s/datasets/%s/tables/%s", PROJECT, DATASET, TABLE);
    final List<String> checkedPermissions = ImmutableList.<String>of("foo", "bar", "baz");
    // If caller has no permissions, TestIamPermissionsResponse.permissions will be null
    final com.google.api.services.bigquery.model.TestIamPermissionsResponse response =
        new com.google.api.services.bigquery.model.TestIamPermissionsResponse()
            .setPermissions(null);
    when(bigqueryRpcMock.testIamPermissionsSkipExceptionTranslation(
            resourceId, checkedPermissions, EMPTY_RPC_OPTIONS))
        .thenReturn(response);
    bigquery = options.getService();
    List<String> perms = bigquery.testIamPermissions(TABLE_ID, checkedPermissions);
    assertEquals(perms, ImmutableList.of());
    verify(bigqueryRpcMock)
        .testIamPermissionsSkipExceptionTranslation(
            resourceId, checkedPermissions, EMPTY_RPC_OPTIONS);
  }

  @Test
  void testCloseClosesBigQueryReadClient() {
    BigQueryReadClient mockReadClient =
        mock(BigQueryReadClient.class, withSettings().withoutAnnotations());
    bigquery = options.getService();
    ((BigQueryImpl) bigquery).setBigQueryReadClient(mockReadClient);

    bigquery.close();

    verify(mockReadClient, times(1)).close();
  }

  @Test
  void testCloseIsIdempotent() {
    BigQueryReadClient mockReadClient =
        mock(BigQueryReadClient.class, withSettings().withoutAnnotations());
    bigquery = options.getService();
    ((BigQueryImpl) bigquery).setBigQueryReadClient(mockReadClient);

    bigquery.close();
    bigquery.close();

    verify(mockReadClient, times(1)).close();
  }

  @Test
  void testCloseWithoutReadClientDoesNotThrow() {
    bigquery = options.getService();
    bigquery.close();
  }

  @Test
  void testTryWithResources() {
    BigQueryReadClient mockReadClient =
        mock(BigQueryReadClient.class, withSettings().withoutAnnotations());
    try (BigQuery bq = options.getService()) {
      ((BigQueryImpl) bq).setBigQueryReadClient(mockReadClient);
      assertNotNull(bq);
    }
    verify(mockReadClient, times(1)).close();
  }

  @Test
  void testGetBigQueryReadClientAfterCloseThrows() {
    bigquery = options.getService();
    bigquery.close();
    assertThrows(
        IllegalStateException.class, () -> ((BigQueryImpl) bigquery).getBigQueryReadClient());
  }

  @Test
  void testCloseClosesAllRegionalBigQueryReadClients() {
    BigQueryReadClient mockReadClientUs =
        mock(BigQueryReadClient.class, withSettings().withoutAnnotations());
    BigQueryReadClient mockReadClientEu =
        mock(BigQueryReadClient.class, withSettings().withoutAnnotations());
    bigquery = options.getService();
    ((BigQueryImpl) bigquery).setBigQueryReadClient("us", mockReadClientUs);
    ((BigQueryImpl) bigquery).setBigQueryReadClient("eu", mockReadClientEu);

    bigquery.close();

    verify(mockReadClientUs, times(1)).close();
    verify(mockReadClientEu, times(1)).close();
  }

  private BigQuery fastRetryBigQuery() {
    return options.toBuilder()
        .setRetrySettings(
            ServiceOptions.getDefaultRetrySettings().toBuilder()
                .setInitialRetryDelayDuration(Duration.ofMillis(1))
                .setMaxRetryDelayDuration(Duration.ofMillis(1))
                .build())
        .build()
        .getService();
  }

  private static com.google.api.services.bigquery.model.QueryResponse completedQueryResponse() {
    return new com.google.api.services.bigquery.model.QueryResponse()
        .setCacheHit(false)
        .setJobComplete(true)
        .setKind("bigquery#queryResponse")
        .setPageToken(null)
        .setRows(ImmutableList.of(TABLE_ROW))
        .setSchema(TABLE_SCHEMA.toPb())
        .setTotalBytesProcessed(42L)
        .setTotalRows(BigInteger.valueOf(1L));
  }

  private static com.google.api.services.bigquery.model.QueryResponse completedArrowQueryResponse(
      String queryId) throws IOException {
    org.apache.arrow.vector.types.pojo.Schema arrowSchema =
        new org.apache.arrow.vector.types.pojo.Schema(
            ImmutableList.of(
                org.apache.arrow.vector.types.pojo.Field.nullable(
                    "id", new ArrowType.Int(64, true))));
    byte[] schemaBytes;
    try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
      MessageSerializer.serialize(new WriteChannel(Channels.newChannel(out)), arrowSchema);
      schemaBytes = out.toByteArray();
    }
    return new com.google.api.services.bigquery.model.QueryResponse()
        .setQueryId(queryId)
        .setJobComplete(true)
        .setTotalRows(BigInteger.ONE)
        .setArrowSchema(
            new com.google.api.services.bigquery.model.ArrowSchema()
                .setSerializedSchema(BaseEncoding.base64().encode(schemaBytes)));
  }

  @Test
  void testFastQueryWithBigQueryRetryConfigRetriesCustomMessage()
      throws IOException, InterruptedException {
    JobOption retryConfigOption =
        JobOption.bigQueryRetryConfig(
            BigQueryRetryConfig.newBuilder().retryOnMessage("custom transient error").build());
    when(bigqueryRpcMock.queryRpcSkipExceptionTranslation(eq(PROJECT), any(QueryRequest.class)))
        .thenThrow(new BigQueryException(400, "custom transient error"))
        .thenThrow(new BigQueryException(400, "custom transient error"))
        .thenReturn(completedQueryResponse());

    bigquery = fastRetryBigQuery();
    TableResult result = bigquery.query(QUERY_JOB_CONFIGURATION_FOR_QUERY, retryConfigOption);

    assertThat(result.getTotalRows()).isEqualTo(1L);
    verify(bigqueryRpcMock, times(3))
        .queryRpcSkipExceptionTranslation(eq(PROJECT), any(QueryRequest.class));
    verify(bigqueryRpcMock, never())
        .createSkipExceptionTranslation(
            any(com.google.api.services.bigquery.model.Job.class), any());
  }

  @Test
  void testFastQueryWithEmptyBigQueryRetryConfigDoesNotRetryRateLimit() throws IOException {
    JobOption emptyRetryConfig =
        JobOption.bigQueryRetryConfig(BigQueryRetryConfig.newBuilder().build());
    when(bigqueryRpcMock.queryRpcSkipExceptionTranslation(eq(PROJECT), any(QueryRequest.class)))
        .thenThrow(new BigQueryException(400, RATE_LIMIT_ERROR_MSG));

    bigquery = fastRetryBigQuery();
    assertThrows(
        BigQueryException.class,
        () -> bigquery.query(QUERY_JOB_CONFIGURATION_FOR_QUERY, emptyRetryConfig));

    verify(bigqueryRpcMock, times(1))
        .queryRpcSkipExceptionTranslation(eq(PROJECT), any(QueryRequest.class));
  }

  @Test
  void testFastQueryWithRetryOptionsShouldRetry() throws IOException, InterruptedException {
    JobOption retryOptions = JobOption.retryOptions(RetryOption.maxAttempts(4));
    when(bigqueryRpcMock.queryRpcSkipExceptionTranslation(eq(PROJECT), any(QueryRequest.class)))
        .thenThrow(new BigQueryException(500, "InternalError"))
        .thenThrow(new BigQueryException(502, "Bad Gateway"))
        .thenThrow(new BigQueryException(503, "Service Unavailable"))
        .thenReturn(completedQueryResponse());

    bigquery = fastRetryBigQuery();
    TableResult result = bigquery.query(QUERY_JOB_CONFIGURATION_FOR_QUERY, retryOptions);

    assertThat(result.getTotalRows()).isEqualTo(1L);
    verify(bigqueryRpcMock, times(4))
        .queryRpcSkipExceptionTranslation(eq(PROJECT), any(QueryRequest.class));
  }

  @Test
  void testFastQueryWithRetryOptionsMaxAttemptsOneDoesNotRetry() throws IOException {
    JobOption retryOptions = JobOption.retryOptions(RetryOption.maxAttempts(1));
    when(bigqueryRpcMock.queryRpcSkipExceptionTranslation(eq(PROJECT), any(QueryRequest.class)))
        .thenThrow(new BigQueryException(500, "InternalError"))
        .thenReturn(completedQueryResponse());

    bigquery = fastRetryBigQuery();
    assertThrows(
        BigQueryException.class,
        () -> bigquery.query(QUERY_JOB_CONFIGURATION_FOR_QUERY, retryOptions));

    verify(bigqueryRpcMock, times(1))
        .queryRpcSkipExceptionTranslation(eq(PROJECT), any(QueryRequest.class));
  }

  @Test
  void testFastQueryArrowFormatHonorsRetryOptionsAndBigQueryRetryConfig()
      throws IOException, InterruptedException {
    QueryJobConfiguration config =
        QueryJobConfiguration.newBuilder("SELECT 1 as id")
            .setQueryResultsFormat(QueryResultsFormat.ARROW)
            .build();
    JobOption retryConfigOption =
        JobOption.bigQueryRetryConfig(
            BigQueryRetryConfig.newBuilder().retryOnMessage("custom arrow retry").build());
    JobOption retryOptions = JobOption.retryOptions(RetryOption.maxAttempts(3));

    when(bigqueryRpcMock.queryRpcSkipExceptionTranslation(eq(PROJECT), any(QueryRequest.class)))
        .thenThrow(new BigQueryException(400, "custom arrow retry"))
        .thenThrow(new BigQueryException(400, "custom arrow retry"))
        .thenReturn(completedArrowQueryResponse("q-arrow-retry"));

    bigquery = fastRetryBigQuery();
    TableResult result = bigquery.query(config, retryConfigOption, retryOptions);

    assertEquals("q-arrow-retry", result.getQueryId());
    verify(bigqueryRpcMock, times(3))
        .queryRpcSkipExceptionTranslation(eq(PROJECT), any(QueryRequest.class));
    verify(bigqueryRpcMock, never())
        .createSkipExceptionTranslation(
            any(com.google.api.services.bigquery.model.Job.class), any());
  }

  @Test
  void testFastQueryArrowFormatWithEmptyBigQueryRetryConfigDoesNotRetryRateLimit()
      throws IOException {
    QueryJobConfiguration config =
        QueryJobConfiguration.newBuilder("SELECT 1 as id")
            .setQueryResultsFormat(QueryResultsFormat.ARROW)
            .build();
    JobOption emptyRetryConfig =
        JobOption.bigQueryRetryConfig(BigQueryRetryConfig.newBuilder().build());

    when(bigqueryRpcMock.queryRpcSkipExceptionTranslation(eq(PROJECT), any(QueryRequest.class)))
        .thenThrow(new BigQueryException(400, RATE_LIMIT_ERROR_MSG));

    bigquery = fastRetryBigQuery();
    assertThrows(BigQueryException.class, () -> bigquery.query(config, emptyRetryConfig));

    verify(bigqueryRpcMock, times(1))
        .queryRpcSkipExceptionTranslation(eq(PROJECT), any(QueryRequest.class));
  }

  @Test
  void testQueryArrowWithRetryJobOptionsStaysOnFastPathAndHonorsRetries()
      throws IOException, InterruptedException {
    QueryJobConfiguration config =
        QueryJobConfiguration.newBuilder("SELECT 1 as id")
            .setQueryResultsFormat(QueryResultsFormat.ARROW)
            .build();
    JobOption retryConfigOption =
        JobOption.bigQueryRetryConfig(
            BigQueryRetryConfig.newBuilder().retryOnMessage("custom queryArrow retry").build());
    JobOption retryOptions = JobOption.retryOptions(RetryOption.maxAttempts(3));

    when(bigqueryRpcMock.queryRpcSkipExceptionTranslation(eq(PROJECT), any(QueryRequest.class)))
        .thenThrow(new BigQueryException(400, "custom queryArrow retry"))
        .thenThrow(new BigQueryException(400, "custom queryArrow retry"))
        .thenReturn(completedArrowQueryResponse("q-arrow-direct-retry"));

    bigquery = fastRetryBigQuery();
    try (ArrowQueryResult result = bigquery.queryArrow(config, retryConfigOption, retryOptions)) {
      assertNotNull(result);
      assertEquals("q-arrow-direct-retry", result.getQueryId());
    }

    verify(bigqueryRpcMock, times(3))
        .queryRpcSkipExceptionTranslation(eq(PROJECT), any(QueryRequest.class));
    verify(bigqueryRpcMock, never())
        .createSkipExceptionTranslation(
            any(com.google.api.services.bigquery.model.Job.class), any());
  }

  @Test
  void testQueryArrowWithEmptyBigQueryRetryConfigDoesNotRetryRateLimit() throws IOException {
    QueryJobConfiguration config =
        QueryJobConfiguration.newBuilder("SELECT 1 as id")
            .setQueryResultsFormat(QueryResultsFormat.ARROW)
            .build();
    JobOption emptyRetryConfig =
        JobOption.bigQueryRetryConfig(BigQueryRetryConfig.newBuilder().build());

    when(bigqueryRpcMock.queryRpcSkipExceptionTranslation(eq(PROJECT), any(QueryRequest.class)))
        .thenThrow(new BigQueryException(400, RATE_LIMIT_ERROR_MSG));

    bigquery = fastRetryBigQuery();
    assertThrows(BigQueryException.class, () -> bigquery.queryArrow(config, emptyRetryConfig));

    verify(bigqueryRpcMock, times(1))
        .queryRpcSkipExceptionTranslation(eq(PROJECT), any(QueryRequest.class));
    verify(bigqueryRpcMock, never())
        .createSkipExceptionTranslation(
            any(com.google.api.services.bigquery.model.Job.class), any());
  }

  @Test
  void testQueryArrowWithNonRetryJobOptionFallsBackToCreate() throws IOException {
    QueryJobConfiguration config =
        QueryJobConfiguration.newBuilder("SELECT 1 as id")
            .setQueryResultsFormat(QueryResultsFormat.ARROW)
            .build();
    JobOption fieldsOption = JobOption.fields(USER_EMAIL);
    when(bigqueryRpcMock.createSkipExceptionTranslation(
            any(com.google.api.services.bigquery.model.Job.class), any()))
        .thenThrow(new BigQueryException(400, "fallback invoked"));
    when(bigqueryRpcMock.getJobSkipExceptionTranslation(
            nullable(String.class), nullable(String.class), nullable(String.class), any()))
        .thenThrow(new BigQueryException(404, "Not found"));

    bigquery = options.getService();
    assertThrows(BigQueryException.class, () -> bigquery.queryArrow(config, fieldsOption));

    verify(bigqueryRpcMock, never())
        .queryRpcSkipExceptionTranslation(eq(PROJECT), any(QueryRequest.class));
    verify(bigqueryRpcMock, times(1))
        .createSkipExceptionTranslation(
            any(com.google.api.services.bigquery.model.Job.class), any());
  }

  @Test
  void testQueryArrowWithNullOptionsArrayStaysOnFastPath()
      throws IOException, InterruptedException {
    QueryJobConfiguration config =
        QueryJobConfiguration.newBuilder("SELECT 1 as id")
            .setQueryResultsFormat(QueryResultsFormat.ARROW)
            .build();
    when(bigqueryRpcMock.queryRpcSkipExceptionTranslation(eq(PROJECT), any(QueryRequest.class)))
        .thenReturn(completedArrowQueryResponse("q-arrow-null-opts"));

    bigquery = options.getService();
    try (ArrowQueryResult result = bigquery.queryArrow(config, null, (JobOption[]) null)) {
      assertNotNull(result);
      assertEquals("q-arrow-null-opts", result.getQueryId());
    }

    verify(bigqueryRpcMock, times(1))
        .queryRpcSkipExceptionTranslation(eq(PROJECT), any(QueryRequest.class));
    verify(bigqueryRpcMock, never())
        .createSkipExceptionTranslation(
            any(com.google.api.services.bigquery.model.Job.class), any());
  }
}

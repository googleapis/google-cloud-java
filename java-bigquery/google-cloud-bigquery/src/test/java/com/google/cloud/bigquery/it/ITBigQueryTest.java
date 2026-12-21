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

package com.google.cloud.bigquery.it;

import static com.google.cloud.bigquery.JobStatus.State.DONE;
import static com.google.common.truth.Truth.assertThat;
import static java.lang.System.currentTimeMillis;
import static java.net.HttpURLConnection.HTTP_UNAUTHORIZED;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import com.google.api.client.util.IOUtils;
import com.google.api.gax.paging.Page;
import com.google.auth.Credentials;
import com.google.auth.oauth2.GoogleCredentials;
import com.google.auth.oauth2.ServiceAccountCredentials;
import com.google.cloud.Date;
import com.google.cloud.Identity;
import com.google.cloud.Policy;
import com.google.cloud.RetryOption;
import com.google.cloud.Role;
import com.google.cloud.ServiceOptions;
import com.google.cloud.bigquery.Acl;
import com.google.cloud.bigquery.Acl.DatasetAclEntity;
import com.google.cloud.bigquery.Acl.Expr;
import com.google.cloud.bigquery.Acl.User;
import com.google.cloud.bigquery.ArrowQueryResult;
import com.google.cloud.bigquery.BigQuery;
import com.google.cloud.bigquery.BigQuery.DatasetField;
import com.google.cloud.bigquery.BigQuery.DatasetListOption;
import com.google.cloud.bigquery.BigQuery.DatasetOption;
import com.google.cloud.bigquery.BigQuery.DatasetUpdateMode;
import com.google.cloud.bigquery.BigQuery.DatasetView;
import com.google.cloud.bigquery.BigQuery.JobField;
import com.google.cloud.bigquery.BigQuery.JobListOption;
import com.google.cloud.bigquery.BigQuery.JobOption;
import com.google.cloud.bigquery.BigQuery.TableField;
import com.google.cloud.bigquery.BigQuery.TableMetadataView;
import com.google.cloud.bigquery.BigQuery.TableOption;
import com.google.cloud.bigquery.BigQueryDryRunResult;
import com.google.cloud.bigquery.BigQueryError;
import com.google.cloud.bigquery.BigQueryException;
import com.google.cloud.bigquery.BigQueryOptions;
import com.google.cloud.bigquery.BigQueryResult;
import com.google.cloud.bigquery.BigQueryRetryConfig;
import com.google.cloud.bigquery.BigQuerySQLException;
import com.google.cloud.bigquery.CloneDefinition;
import com.google.cloud.bigquery.Clustering;
import com.google.cloud.bigquery.ColumnReference;
import com.google.cloud.bigquery.Connection;
import com.google.cloud.bigquery.ConnectionProperty;
import com.google.cloud.bigquery.ConnectionSettings;
import com.google.cloud.bigquery.CopyJobConfiguration;
import com.google.cloud.bigquery.CsvOptions;
import com.google.cloud.bigquery.DataFormatOptions;
import com.google.cloud.bigquery.Dataset;
import com.google.cloud.bigquery.DatasetId;
import com.google.cloud.bigquery.DatasetInfo;
import com.google.cloud.bigquery.ExecuteSelectResponse;
import com.google.cloud.bigquery.ExternalTableDefinition;
import com.google.cloud.bigquery.ExtractJobConfiguration;
import com.google.cloud.bigquery.Field;
import com.google.cloud.bigquery.Field.Mode;
import com.google.cloud.bigquery.FieldElementType;
import com.google.cloud.bigquery.FieldList;
import com.google.cloud.bigquery.FieldValue;
import com.google.cloud.bigquery.FieldValue.Attribute;
import com.google.cloud.bigquery.FieldValueList;
import com.google.cloud.bigquery.ForeignKey;
import com.google.cloud.bigquery.FormatOptions;
import com.google.cloud.bigquery.HivePartitioningOptions;
import com.google.cloud.bigquery.InsertAllRequest;
import com.google.cloud.bigquery.InsertAllRequest.RowToInsert;
import com.google.cloud.bigquery.InsertAllResponse;
import com.google.cloud.bigquery.Job;
import com.google.cloud.bigquery.JobConfiguration;
import com.google.cloud.bigquery.JobCreationReason;
import com.google.cloud.bigquery.JobId;
import com.google.cloud.bigquery.JobInfo;
import com.google.cloud.bigquery.JobStatistics;
import com.google.cloud.bigquery.JobStatistics.CopyStatistics;
import com.google.cloud.bigquery.JobStatistics.ExtractStatistics;
import com.google.cloud.bigquery.JobStatistics.LoadStatistics;
import com.google.cloud.bigquery.JobStatistics.QueryStatistics;
import com.google.cloud.bigquery.JobStatistics.QueryStatistics.StatementType;
import com.google.cloud.bigquery.JobStatistics.SessionInfo;
import com.google.cloud.bigquery.JobStatistics.TransactionInfo;
import com.google.cloud.bigquery.LegacySQLTypeName;
import com.google.cloud.bigquery.LoadJobConfiguration;
import com.google.cloud.bigquery.MaterializedViewDefinition;
import com.google.cloud.bigquery.Model;
import com.google.cloud.bigquery.ModelId;
import com.google.cloud.bigquery.ModelInfo;
import com.google.cloud.bigquery.Parameter;
import com.google.cloud.bigquery.ParquetOptions;
import com.google.cloud.bigquery.PrimaryKey;
import com.google.cloud.bigquery.QueryJobConfiguration;
import com.google.cloud.bigquery.QueryJobConfiguration.JobCreationMode;
import com.google.cloud.bigquery.QueryJobConfiguration.Priority;
import com.google.cloud.bigquery.QueryParameterValue;
import com.google.cloud.bigquery.QueryResultsFormat;
import com.google.cloud.bigquery.Range;
import com.google.cloud.bigquery.RangePartitioning;
import com.google.cloud.bigquery.Routine;
import com.google.cloud.bigquery.RoutineArgument;
import com.google.cloud.bigquery.RoutineId;
import com.google.cloud.bigquery.RoutineInfo;
import com.google.cloud.bigquery.Schema;
import com.google.cloud.bigquery.SnapshotTableDefinition;
import com.google.cloud.bigquery.StandardSQLDataType;
import com.google.cloud.bigquery.StandardSQLField;
import com.google.cloud.bigquery.StandardSQLTableType;
import com.google.cloud.bigquery.StandardSQLTypeName;
import com.google.cloud.bigquery.StandardTableDefinition;
import com.google.cloud.bigquery.Table;
import com.google.cloud.bigquery.TableConstraints;
import com.google.cloud.bigquery.TableDataWriteChannel;
import com.google.cloud.bigquery.TableDefinition;
import com.google.cloud.bigquery.TableId;
import com.google.cloud.bigquery.TableInfo;
import com.google.cloud.bigquery.TableMetadataCacheUsage.UnusedReason;
import com.google.cloud.bigquery.TableResult;
import com.google.cloud.bigquery.TimePartitioning;
import com.google.cloud.bigquery.TimePartitioning.Type;
import com.google.cloud.bigquery.ViewDefinition;
import com.google.cloud.bigquery.WriteChannelConfiguration;
import com.google.cloud.bigquery.testing.RemoteBigQueryHelper;
import com.google.cloud.storage.BlobInfo;
import com.google.cloud.storage.BucketInfo;
import com.google.cloud.storage.Storage;
import com.google.cloud.storage.testing.RemoteStorageHelper;
import com.google.common.base.Optional;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Iterables;
import com.google.common.collect.Sets;
import com.google.common.io.BaseEncoding;
import com.google.common.util.concurrent.ListenableFuture;
import com.google.gson.JsonObject;
import io.opentelemetry.api.OpenTelemetry;
import io.opentelemetry.api.common.AttributeKey;
import io.opentelemetry.api.trace.Span;
import io.opentelemetry.api.trace.Tracer;
import io.opentelemetry.context.Scope;
import io.opentelemetry.sdk.OpenTelemetrySdk;
import io.opentelemetry.sdk.common.CompletableResultCode;
import io.opentelemetry.sdk.trace.SdkTracerProvider;
import io.opentelemetry.sdk.trace.data.SpanData;
import io.opentelemetry.sdk.trace.export.SimpleSpanProcessor;
import io.opentelemetry.sdk.trace.samplers.Sampler;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.nio.ByteBuffer;
import java.nio.channels.Channels;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileSystems;
import java.nio.file.Path;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalTime;
import java.time.Period;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.apache.arrow.vector.VectorSchemaRoot;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.threeten.extra.PeriodDuration;

@Timeout(value = 300)
class ITBigQueryTest {

  private static final byte[] BYTES = {0xD, 0xE, 0xA, 0xD};
  private static final String BYTES_BASE64 = BaseEncoding.base64().encode(BYTES);
  private static final Logger LOG = Logger.getLogger(ITBigQueryTest.class.getName());
  private static final String DATASET = RemoteBigQueryHelper.generateDatasetName();
  private static final String UK_DATASET = RemoteBigQueryHelper.generateDatasetName();
  private static final String DESCRIPTION = "Test dataset";
  private static final String MODEL_DATASET = RemoteBigQueryHelper.generateDatasetName();
  private static final String ROUTINE_DATASET = RemoteBigQueryHelper.generateDatasetName();
  private static final String PROJECT_ID = ServiceOptions.getDefaultProjectId();
  private static final String RANDOM_ID = UUID.randomUUID().toString().substring(0, 8);
  private static final String STORAGE_BILLING_MODEL = "LOGICAL";
  private static final Long MAX_TIME_TRAVEL_HOURS = 120L;
  private static final Long MAX_TIME_TRAVEL_HOURS_DEFAULT = 168L;
  private static final Map<String, Map<AttributeKey<?>, Object>> OTEL_ATTRIBUTES =
      new HashMap<String, Map<AttributeKey<?>, Object>>();
  private static final Map<String, String> OTEL_PARENT_SPAN_IDS = new HashMap<>();
  private static final Map<String, String> OTEL_SPAN_IDS_TO_NAMES = new HashMap<>();
  private static final String OTEL_PARENT_SPAN_ID = "0000000000000000";
  private static final String CLOUD_SAMPLES_DATA =
      Optional.fromNullable(System.getenv("CLOUD_SAMPLES_DATA_BUCKET")).or("cloud-samples-data");
  private static final Map<String, String> LABELS =
      ImmutableMap.of(
          "example-label1", "example-value1",
          "example-label2", "example-value2");
  private static final Field TIMESTAMP_FIELD_SCHEMA =
      Field.newBuilder("TimestampField", LegacySQLTypeName.TIMESTAMP)
          .setMode(Field.Mode.NULLABLE)
          .setDescription("TimestampDescription")
          .build();
  private static final Field STRING_FIELD_SCHEMA =
      Field.newBuilder("StringField", LegacySQLTypeName.STRING)
          .setMode(Field.Mode.NULLABLE)
          .setDescription("StringDescription")
          .build();
  private static final Field INTEGER_ARRAY_FIELD_SCHEMA =
      Field.newBuilder("IntegerArrayField", LegacySQLTypeName.INTEGER)
          .setMode(Field.Mode.REPEATED)
          .setDescription("IntegerArrayDescription")
          .build();
  private static final Field BOOLEAN_FIELD_SCHEMA =
      Field.newBuilder("BooleanField", LegacySQLTypeName.BOOLEAN)
          .setMode(Field.Mode.NULLABLE)
          .setDescription("BooleanDescription")
          .build();
  private static final Field BYTES_FIELD_SCHEMA =
      Field.newBuilder("BytesField", LegacySQLTypeName.BYTES)
          .setMode(Field.Mode.NULLABLE)
          .setDescription("BytesDescription")
          .build();
  private static final Field RECORD_FIELD_SCHEMA =
      Field.newBuilder(
              "RecordField",
              LegacySQLTypeName.RECORD,
              TIMESTAMP_FIELD_SCHEMA,
              STRING_FIELD_SCHEMA,
              INTEGER_ARRAY_FIELD_SCHEMA,
              BOOLEAN_FIELD_SCHEMA,
              BYTES_FIELD_SCHEMA)
          .setMode(Field.Mode.REQUIRED)
          .setDescription("RecordDescription")
          .build();

  private static final Field REPEATED_RECORD_FIELD_SCHEMA =
      Field.newBuilder(
              "Addresses",
              LegacySQLTypeName.RECORD,
              Field.newBuilder("Status", LegacySQLTypeName.STRING)
                  .setMode(Field.Mode.NULLABLE)
                  .build(),
              Field.newBuilder("Address", LegacySQLTypeName.STRING)
                  .setMode(Field.Mode.NULLABLE)
                  .build(),
              Field.newBuilder("City", LegacySQLTypeName.STRING)
                  .setMode(Field.Mode.NULLABLE)
                  .build(),
              Field.newBuilder("State", LegacySQLTypeName.STRING)
                  .setMode(Field.Mode.NULLABLE)
                  .build(),
              Field.newBuilder("Zip", LegacySQLTypeName.STRING)
                  .setMode(Field.Mode.NULLABLE)
                  .build(),
              Field.newBuilder("NumberOfYears", LegacySQLTypeName.STRING)
                  .setMode(Field.Mode.NULLABLE)
                  .build())
          .setMode(Field.Mode.REPEATED)
          .build();
  private static final Field INTEGER_FIELD_SCHEMA =
      Field.newBuilder("IntegerField", LegacySQLTypeName.INTEGER)
          .setMode(Field.Mode.NULLABLE)
          .setDescription("IntegerDescription")
          .build();
  private static final Field FLOAT_FIELD_SCHEMA =
      Field.newBuilder("FloatField", LegacySQLTypeName.FLOAT)
          .setMode(Field.Mode.NULLABLE)
          .setDescription("FloatDescription")
          .build();
  private static final Field GEOGRAPHY_FIELD_SCHEMA =
      Field.newBuilder("GeographyField", LegacySQLTypeName.GEOGRAPHY)
          .setMode(Field.Mode.NULLABLE)
          .setDescription("GeographyDescription")
          .build();
  private static final Field NUMERIC_FIELD_SCHEMA =
      Field.newBuilder("NumericField", LegacySQLTypeName.NUMERIC)
          .setMode(Field.Mode.NULLABLE)
          .setDescription("NumericDescription")
          .build();
  private static final Field BIGNUMERIC_FIELD_SCHEMA =
      Field.newBuilder("BigNumericField", LegacySQLTypeName.BIGNUMERIC)
          .setMode(Field.Mode.NULLABLE)
          .setDescription("BigNumericDescription")
          .build();
  private static final Field BIGNUMERIC_FIELD_SCHEMA1 =
      Field.newBuilder("BigNumericField1", LegacySQLTypeName.BIGNUMERIC)
          .setMode(Field.Mode.NULLABLE)
          .setDescription("BigNumeric1Description")
          .build();
  private static final Field BIGNUMERIC_FIELD_SCHEMA2 =
      Field.newBuilder("BigNumericField2", LegacySQLTypeName.BIGNUMERIC)
          .setMode(Field.Mode.NULLABLE)
          .setDescription("BigNumeric2Description")
          .build();
  private static final Field BIGNUMERIC_FIELD_SCHEMA3 =
      Field.newBuilder("BigNumericField3", LegacySQLTypeName.BIGNUMERIC)
          .setMode(Field.Mode.NULLABLE)
          .setDescription("BigNumeric3Description")
          .build();
  private static final Field BIGNUMERIC_FIELD_SCHEMA4 =
      Field.newBuilder("BigNumericField4", LegacySQLTypeName.BIGNUMERIC)
          .setMode(Field.Mode.NULLABLE)
          .setDescription("BigNumeric4Description")
          .build();
  private static final Schema TABLE_SCHEMA =
      Schema.of(
          TIMESTAMP_FIELD_SCHEMA,
          STRING_FIELD_SCHEMA,
          INTEGER_ARRAY_FIELD_SCHEMA,
          BOOLEAN_FIELD_SCHEMA,
          BYTES_FIELD_SCHEMA,
          RECORD_FIELD_SCHEMA,
          INTEGER_FIELD_SCHEMA,
          FLOAT_FIELD_SCHEMA,
          GEOGRAPHY_FIELD_SCHEMA,
          NUMERIC_FIELD_SCHEMA,
          BIGNUMERIC_FIELD_SCHEMA,
          BIGNUMERIC_FIELD_SCHEMA1,
          BIGNUMERIC_FIELD_SCHEMA2,
          BIGNUMERIC_FIELD_SCHEMA3,
          BIGNUMERIC_FIELD_SCHEMA4);

  private static final Schema BQ_RESULTSET_SCHEMA =
      Schema.of(
          Field.newBuilder("TimestampField", StandardSQLTypeName.TIMESTAMP)
              .setMode(Field.Mode.NULLABLE)
              .setDescription("TimestampDescription")
              .build(),
          Field.newBuilder("StringField", StandardSQLTypeName.STRING)
              .setMode(Field.Mode.NULLABLE)
              .setDescription("StringDescription")
              .build(),
          Field.newBuilder("IntegerArrayField", StandardSQLTypeName.NUMERIC)
              .setMode(Field.Mode.REPEATED)
              .setDescription("IntegerArrayDescription")
              .build(),
          Field.newBuilder("BooleanField", StandardSQLTypeName.BOOL)
              .setMode(Field.Mode.NULLABLE)
              .setDescription("BooleanDescription")
              .build(),
          Field.newBuilder("BytesField", StandardSQLTypeName.BYTES)
              .setMode(Field.Mode.NULLABLE)
              .setDescription("BytesDescription")
              .build(),
          Field.newBuilder(
                  "RecordField",
                  StandardSQLTypeName.STRUCT,
                  Field.newBuilder("TimestampField", StandardSQLTypeName.TIMESTAMP)
                      .setMode(Field.Mode.NULLABLE)
                      .setDescription("TimestampDescription")
                      .build(),
                  Field.newBuilder("StringField", StandardSQLTypeName.STRING)
                      .setMode(Field.Mode.NULLABLE)
                      .setDescription("StringDescription")
                      .build(),
                  Field.newBuilder("IntegerArrayField", StandardSQLTypeName.NUMERIC)
                      .setMode(Field.Mode.REPEATED)
                      .setDescription("IntegerArrayDescription")
                      .build(),
                  Field.newBuilder("BooleanField", StandardSQLTypeName.BOOL)
                      .setMode(Field.Mode.NULLABLE)
                      .setDescription("BooleanDescription")
                      .build(),
                  Field.newBuilder("BytesField", StandardSQLTypeName.BYTES)
                      .setMode(Field.Mode.NULLABLE)
                      .setDescription("BytesDescription")
                      .build())
              .setMode(Field.Mode.REQUIRED)
              .setDescription("RecordDescription")
              .build(),
          Field.newBuilder("IntegerField", StandardSQLTypeName.NUMERIC)
              .setMode(Field.Mode.NULLABLE)
              .setDescription("IntegerDescription")
              .build(),
          Field.newBuilder("FloatField", StandardSQLTypeName.NUMERIC)
              .setMode(Field.Mode.NULLABLE)
              .setDescription("FloatDescription")
              .build(),
          Field.newBuilder("GeographyField", StandardSQLTypeName.GEOGRAPHY)
              .setMode(Field.Mode.NULLABLE)
              .setDescription("GeographyDescription")
              .build(),
          Field.newBuilder("NumericField", StandardSQLTypeName.NUMERIC)
              .setMode(Field.Mode.NULLABLE)
              .setDescription("NumericDescription")
              .build(),
          Field.newBuilder("BigNumericField", StandardSQLTypeName.BIGNUMERIC)
              .setMode(Field.Mode.NULLABLE)
              .setDescription("BigNumericDescription")
              .build(),
          Field.newBuilder("BigNumericField1", StandardSQLTypeName.BIGNUMERIC)
              .setMode(Field.Mode.NULLABLE)
              .setDescription("BigNumeric1Description")
              .build(),
          Field.newBuilder("BigNumericField2", StandardSQLTypeName.BIGNUMERIC)
              .setMode(Field.Mode.NULLABLE)
              .setDescription("BigNumeric2Description")
              .build(),
          Field.newBuilder("BigNumericField3", StandardSQLTypeName.BIGNUMERIC)
              .setMode(Field.Mode.NULLABLE)
              .setDescription("BigNumeric3Description")
              .build(),
          Field.newBuilder("BigNumericField4", StandardSQLTypeName.BIGNUMERIC)
              .setMode(Field.Mode.NULLABLE)
              .setDescription("BigNumeric4Description")
              .build(),
          Field.newBuilder("TimeField", StandardSQLTypeName.TIME)
              .setMode(Field.Mode.NULLABLE)
              .setDescription("TimeDescription")
              .build(),
          Field.newBuilder("DateField", StandardSQLTypeName.DATE)
              .setMode(Field.Mode.NULLABLE)
              .setDescription("DateDescription")
              .build(),
          Field.newBuilder("DateTimeField", StandardSQLTypeName.DATETIME)
              .setMode(Field.Mode.NULLABLE)
              .setDescription("DateTimeDescription")
              .build());

  private static final Field DDL_TIMESTAMP_FIELD_SCHEMA =
      Field.newBuilder("TimestampField", LegacySQLTypeName.TIMESTAMP)
          .setDescription("TimestampDescription")
          .build();
  private static final Field DDL_STRING_FIELD_SCHEMA =
      Field.newBuilder("StringField", LegacySQLTypeName.STRING)
          .setDescription("StringDescription")
          .build();
  private static final Field DDL_BOOLEAN_FIELD_SCHEMA =
      Field.newBuilder("BooleanField", LegacySQLTypeName.BOOLEAN)
          .setDescription("BooleanDescription")
          .build();
  private static final Schema SIMPLE_TABLE_SCHEMA =
      Schema.of(DDL_TIMESTAMP_FIELD_SCHEMA, DDL_STRING_FIELD_SCHEMA, DDL_BOOLEAN_FIELD_SCHEMA);
  private static final Schema LARGE_TABLE_SCHEMA =
      Schema.of(
          Field.newBuilder("date", LegacySQLTypeName.DATE).setMode(Field.Mode.NULLABLE).build(),
          Field.newBuilder("county", LegacySQLTypeName.STRING).setMode(Field.Mode.NULLABLE).build(),
          Field.newBuilder("state_name", LegacySQLTypeName.STRING)
              .setMode(Field.Mode.NULLABLE)
              .build(),
          Field.newBuilder("county_fips_code", LegacySQLTypeName.STRING)
              .setMode(Field.Mode.NULLABLE)
              .build(),
          Field.newBuilder("confirmed_cases", LegacySQLTypeName.INTEGER)
              .setMode(Field.Mode.NULLABLE)
              .build(),
          Field.newBuilder("deaths", LegacySQLTypeName.INTEGER)
              .setMode(Field.Mode.NULLABLE)
              .build());

  private static final Schema REPEATED_RECORD_TABLE_SCHEMA =
      Schema.of(
          Field.newBuilder("ID", LegacySQLTypeName.STRING).setMode(Field.Mode.NULLABLE).build(),
          Field.newBuilder("FirstName", LegacySQLTypeName.STRING)
              .setMode(Field.Mode.NULLABLE)
              .build(),
          Field.newBuilder("LastName", LegacySQLTypeName.STRING)
              .setMode(Field.Mode.NULLABLE)
              .build(),
          Field.newBuilder("DOB", LegacySQLTypeName.DATE).setMode(Field.Mode.NULLABLE).build(),
          REPEATED_RECORD_FIELD_SCHEMA);

  private static final Schema SIMPLE_SCHEMA = Schema.of(STRING_FIELD_SCHEMA);
  private static final Schema QUERY_RESULT_SCHEMA =
      Schema.of(
          Field.newBuilder("TimestampField", LegacySQLTypeName.TIMESTAMP)
              .setMode(Field.Mode.NULLABLE)
              .build(),
          Field.newBuilder("StringField", LegacySQLTypeName.STRING)
              .setMode(Field.Mode.NULLABLE)
              .build(),
          Field.newBuilder("BooleanField", LegacySQLTypeName.BOOLEAN)
              .setMode(Field.Mode.NULLABLE)
              .build());

  private static final Schema BQ_RESULTSET_EXPECTED_SCHEMA =
      Schema.of(
          Field.newBuilder("StringField", StandardSQLTypeName.STRING)
              .setMode(Field.Mode.NULLABLE)
              .build(),
          Field.newBuilder("BigNumericField", StandardSQLTypeName.BIGNUMERIC)
              .setMode(Field.Mode.NULLABLE)
              .build(),
          Field.newBuilder("BooleanField", StandardSQLTypeName.BOOL)
              .setMode(Field.Mode.NULLABLE)
              .build(),
          Field.newBuilder("BytesField", StandardSQLTypeName.BYTES)
              .setMode(Field.Mode.NULLABLE)
              .build(),
          Field.newBuilder("IntegerField", StandardSQLTypeName.NUMERIC)
              .setMode(Field.Mode.NULLABLE)
              .build(),
          Field.newBuilder("TimestampField", StandardSQLTypeName.TIMESTAMP)
              .setMode(Field.Mode.NULLABLE)
              .build(),
          Field.newBuilder("FloatField", StandardSQLTypeName.NUMERIC)
              .setMode(Field.Mode.NULLABLE)
              .build(),
          Field.newBuilder("NumericField", StandardSQLTypeName.NUMERIC)
              .setMode(Field.Mode.NULLABLE)
              .build(),
          Field.newBuilder("TimeField", StandardSQLTypeName.TIME)
              .setMode(Field.Mode.NULLABLE)
              .build(),
          Field.newBuilder("DateField", StandardSQLTypeName.DATE)
              .setMode(Field.Mode.NULLABLE)
              .build(),
          Field.newBuilder("DateTimeField", StandardSQLTypeName.DATETIME)
              .setMode(Field.Mode.NULLABLE)
              .build(),
          Field.newBuilder("GeographyField", StandardSQLTypeName.GEOGRAPHY)
              .setMode(Field.Mode.NULLABLE)
              .build(),
          Field.newBuilder("BytesField_1", StandardSQLTypeName.BYTES)
              .setMode(Field.Mode.NULLABLE)
              .build(),
          Field.newBuilder("BooleanField_1", StandardSQLTypeName.BOOL)
              .setMode(Field.Mode.NULLABLE)
              .build(),
          Field.newBuilder("IntegerArrayField", StandardSQLTypeName.NUMERIC)
              .setMode(Field.Mode.REPEATED)
              .build());

  private static final Schema QUERY_RESULT_SCHEMA_BIGNUMERIC =
      Schema.of(
          Field.newBuilder("TimestampField", LegacySQLTypeName.TIMESTAMP)
              .setMode(Field.Mode.NULLABLE)
              .build(),
          Field.newBuilder("StringField", LegacySQLTypeName.STRING)
              .setMode(Field.Mode.NULLABLE)
              .build(),
          Field.newBuilder("BooleanField", LegacySQLTypeName.BOOLEAN)
              .setMode(Field.Mode.NULLABLE)
              .build(),
          Field.newBuilder("BigNumericField", LegacySQLTypeName.BIGNUMERIC)
              .setMode(Field.Mode.NULLABLE)
              .build(),
          Field.newBuilder("BigNumericField1", LegacySQLTypeName.BIGNUMERIC)
              .setMode(Field.Mode.NULLABLE)
              .build(),
          Field.newBuilder("BigNumericField2", LegacySQLTypeName.BIGNUMERIC)
              .setMode(Field.Mode.NULLABLE)
              .build(),
          Field.newBuilder("BigNumericField3", LegacySQLTypeName.BIGNUMERIC)
              .setMode(Field.Mode.NULLABLE)
              .build(),
          Field.newBuilder("BigNumericField4", LegacySQLTypeName.BIGNUMERIC)
              .setMode(Field.Mode.NULLABLE)
              .build());
  private static final Schema VIEW_SCHEMA =
      Schema.of(
          Field.newBuilder("TimestampField", LegacySQLTypeName.TIMESTAMP)
              .setMode(Field.Mode.NULLABLE)
              .build(),
          Field.newBuilder("StringField", LegacySQLTypeName.STRING)
              .setMode(Field.Mode.NULLABLE)
              .build(),
          Field.newBuilder("BooleanField", LegacySQLTypeName.BOOLEAN)
              .setMode(Field.Mode.NULLABLE)
              .build());
  private static final RangePartitioning.Range RANGE =
      RangePartitioning.Range.newBuilder().setStart(1L).setInterval(2L).setEnd(20L).build();
  private static final RangePartitioning RANGE_PARTITIONING =
      RangePartitioning.newBuilder().setField("IntegerField").setRange(RANGE).build();
  private static final String LOAD_FILE = "load.csv";
  private static final String LOAD_FILE_LARGE = "load_large.csv";

  private static final String LOAD_FILE_FLEXIBLE_COLUMN_NAME = "load_flexible_column_name.csv";
  private static final String LOAD_FILE_NULL = "load_null.csv";
  private static final String JSON_LOAD_FILE = "load.json";
  private static final String JSON_LOAD_FILE_BQ_RESULTSET = "load_bq_resultset.json";
  private static final String JSON_LOAD_FILE_SIMPLE = "load_simple.json";
  private static final String EXTRACT_FILE = "extract.csv";
  private static final String EXTRACT_MODEL_FILE = "extract_model.csv";
  private static final String BUCKET = RemoteStorageHelper.generateBucketName();
  private static final TableId TABLE_ID = TableId.of(DATASET, generateRandomName("testing_table"));
  private static final TableId TABLE_ID_SIMPLE =
      TableId.of(DATASET, generateRandomName("ddl_testing_table"));
  private static final TableId TABLE_ID_FAST_QUERY =
      TableId.of(DATASET, generateRandomName("fast_query_testing_table"));
  private static final TableId TABLE_ID_LARGE =
      TableId.of(DATASET, generateRandomName("large_data_testing_table"));
  private static final TableId TABLE_ID_FAST_QUERY_BQ_RESULTSET =
      TableId.of(DATASET, generateRandomName("fast_query_testing_bq_resultset"));

  private static final String CSV_CONTENT = "StringValue1\nStringValue2\n";
  private static final String CSV_CONTENT_NULL = "String\0Value1\n";
  private static final String CSV_CONTENT_FLEXIBLE_COLUMN = "name,&ampersand\nrow_name,1";

  private static final String JSON_CONTENT =
      "{"
          + "  \"TimestampField\": \"2014-08-19 07:41:35.220 -05:00\","
          + "  \"StringField\": \"stringValue\","
          + "  \"IntegerArrayField\": [\"0\", \"1\"],"
          + "  \"BooleanField\": \"false\","
          + "  \"BytesField\": \""
          + BYTES_BASE64
          + "\","
          + "  \"RecordField\": {"
          + "    \"TimestampField\": \"1969-07-20 20:18:04 UTC\","
          + "    \"StringField\": null,"
          + "    \"IntegerArrayField\": [\"1\",\"0\"],"
          + "    \"BooleanField\": \"true\","
          + "    \"BytesField\": \""
          + BYTES_BASE64
          + "\"  },  \"IntegerField\": \"3\",  \"FloatField\": \"1.2\",  \"GeographyField\":"
          + " \"POINT(-122.35022 47.649154)\",  \"NumericField\": \"123456.789012345\", "
          + " \"BigNumericField\": \"0.33333333333333333333333333333333333333\", "
          + " \"BigNumericField1\": \"1e-38\",  \"BigNumericField2\": \"-1e38\", "
          + " \"BigNumericField3\":"
          + " \"578960446186580977117854925043439539266.34992332820282019728792003956564819967\", "
          + " \"BigNumericField4\":"
          + " \"-578960446186580977117854925043439539266.34992332820282019728792003956564819968\"}\n"
          + "{  \"TimestampField\": \"2014-08-19 07:41:35.220 -05:00\",  \"StringField\":"
          + " \"stringValue\",  \"IntegerArrayField\": [\"0\", \"1\"],  \"BooleanField\":"
          + " \"false\",  \"BytesField\": \""
          + BYTES_BASE64
          + "\","
          + "  \"RecordField\": {"
          + "    \"TimestampField\": \"1969-07-20 20:18:04 UTC\","
          + "    \"StringField\": null,"
          + "    \"IntegerArrayField\": [\"1\",\"0\"],"
          + "    \"BooleanField\": \"true\","
          + "    \"BytesField\": \""
          + BYTES_BASE64
          + "\"  },  \"IntegerField\": \"3\",  \"FloatField\": \"1.2\",  \"GeographyField\":"
          + " \"POINT(-122.35022 47.649154)\",  \"NumericField\": \"123456.789012345\", "
          + " \"BigNumericField\": \"0.33333333333333333333333333333333333333\", "
          + " \"BigNumericField1\": \"1e-38\",  \"BigNumericField2\": \"-1e38\", "
          + " \"BigNumericField3\":"
          + " \"578960446186580977117854925043439539266.34992332820282019728792003956564819967\", "
          + " \"BigNumericField4\":"
          + " \"-578960446186580977117854925043439539266.34992332820282019728792003956564819968\"}";

  private static final String JSON_CONTENT_BQ_RESULTSET =
      "{"
          + "  \"TimestampField\": null,"
          + "  \"StringField\": null,"
          + "  \"IntegerArrayField\": null,"
          + "  \"BooleanField\": null,"
          + "  \"BytesField\": null,"
          + "  \"RecordField\": {"
          + "    \"TimestampField\": null,"
          + "    \"StringField\": null,"
          + "    \"IntegerArrayField\": null,"
          + "    \"BooleanField\": null,"
          + "    \"BytesField\": null"
          + "  },"
          + "  \"IntegerField\": null,"
          + "  \"FloatField\": null,"
          + "  \"GeographyField\": null,"
          + "  \"NumericField\": null,"
          + "  \"BigNumericField\": null,"
          + "  \"BigNumericField1\": null,"
          + "  \"BigNumericField2\": null,"
          + "  \"BigNumericField3\": null,"
          + "  \"BigNumericField4\": null,"
          + "  \"TimeField\": null,"
          + "  \"DateField\": null,"
          + "  \"DateTimeField\": null"
          + "}\n"
          + "{"
          + "  \"TimestampField\": \"2018-08-19 12:11:35.123456 UTC\","
          + "  \"StringField\": \"StringValue1\","
          + "  \"IntegerArrayField\": [1,2,3,4],"
          + "  \"BooleanField\": \"false\","
          + "  \"BytesField\": \""
          + BYTES_BASE64
          + "\","
          + "  \"RecordField\": {"
          + "    \"TimestampField\": \"1969-07-20 20:18:04 UTC\","
          + "    \"StringField\": null,"
          + "    \"IntegerArrayField\": [1,0],"
          + "    \"BooleanField\": \"true\","
          + "    \"BytesField\": \""
          + BYTES_BASE64
          + "\"  },  \"IntegerField\": \"1\",  \"FloatField\": \"10.1\",  \"GeographyField\":"
          + " \"POINT(-122.35022 47.649154)\",  \"NumericField\": \"100\",  \"BigNumericField\":"
          + " \"0.33333333333333333333333333333333333333\",  \"BigNumericField1\": \"1e-38\", "
          + " \"BigNumericField2\": \"-1e38\",  \"BigNumericField3\":"
          + " \"578960446186580977117854925043439539266.34992332820282019728792003956564819967\", "
          + " \"BigNumericField4\":"
          + " \"-578960446186580977117854925043439539266.34992332820282019728792003956564819968\", "
          + " \"TimeField\": \"12:11:35.123456\",  \"DateField\": \"2018-08-19\", "
          + " \"DateTimeField\": \"2018-08-19 12:11:35.123456\"}";
  private static final String JSON_CONTENT_SIMPLE =
      "{"
          + "  \"TimestampField\": \"2014-08-19 07:41:35.220 -05:00\","
          + "  \"StringField\": \"stringValue\","
          + "  \"BooleanField\": \"false\""
          + "}\n"
          + "{"
          + "  \"TimestampField\": \"2014-08-19 07:41:35.220 -05:00\","
          + "  \"StringField\": \"stringValue\","
          + "  \"BooleanField\": \"false\""
          + "}";
  private static final String KEY = "time_zone";
  private static final String VALUE = "US/Eastern";
  private static final ConnectionProperty CONNECTION_PROPERTY =
      ConnectionProperty.newBuilder().setKey(KEY).setValue(VALUE).build();
  private static final List<ConnectionProperty> CONNECTION_PROPERTIES =
      ImmutableList.of(CONNECTION_PROPERTY);

  private static final Field ID_SCHEMA =
      Field.newBuilder("id", LegacySQLTypeName.STRING)
          .setMode(Mode.REQUIRED)
          .setDescription("id")
          .build();
  private static final Field FIRST_NAME_SCHEMA =
      Field.newBuilder("firstname", LegacySQLTypeName.STRING)
          .setMode(Field.Mode.NULLABLE)
          .setDescription("First Name")
          .build();
  private static final Field LAST_NAME_SCHEMA =
      Field.newBuilder("lastname", LegacySQLTypeName.STRING)
          .setMode(Field.Mode.NULLABLE)
          .setDescription("LAST NAME")
          .build();
  private static final Field EMAIL_SCHEMA =
      Field.newBuilder("email", LegacySQLTypeName.STRING)
          .setMode(Field.Mode.NULLABLE)
          .setDescription("email")
          .build();
  private static final Field PROFESSION_SCHEMA =
      Field.newBuilder("profession", LegacySQLTypeName.STRING)
          .setMode(Field.Mode.NULLABLE)
          .setDescription("profession")
          .build();
  private static final Schema SESSION_TABLE_SCHEMA =
      Schema.of(ID_SCHEMA, FIRST_NAME_SCHEMA, LAST_NAME_SCHEMA, EMAIL_SCHEMA, PROFESSION_SCHEMA);

  private static final Schema CONSTRAINTS_TABLE_SCHEMA =
      Schema.of(
          Field.newBuilder("ID", LegacySQLTypeName.STRING).setMode(Mode.REQUIRED).build(),
          Field.newBuilder("FirstName", LegacySQLTypeName.STRING)
              .setMode(Field.Mode.NULLABLE)
              .build(),
          Field.newBuilder("LastName", LegacySQLTypeName.STRING)
              .setMode(Field.Mode.NULLABLE)
              .build());
  private static final Path csvPath =
      FileSystems.getDefault().getPath("src/test/resources", "sessionTest.csv").toAbsolutePath();

  private static final Set<String> PUBLIC_DATASETS =
      ImmutableSet.of("github_repos", "hacker_news", "noaa_gsod", "samples", "usa_names");
  private static final Map<String, String> PUBLIC_DATASETS_LOCATION =
      ImmutableMap.<String, String>builder()
          .put("github_repos", "US")
          .put("hacker_news", "US")
          .put("noaa_gsod", "US")
          .put("samples", "US")
          .put("usa_names", "US")
          // Dataset url:
          // https://console.cloud.google.com/bigquery?project=bigquery-public-data&ws=!1m4!1m3!3m2!1sbigquery-public-data!2sgnomAD_asiane1
          .put("gnomAD_asiane1", "asia-northeast1")
          // Dataset url:
          // https://console.cloud.google.com/bigquery?project=bigquery-public-data&ws=!1m4!1m3!3m2!1sbigquery-public-data!2sgnomAD_eu
          .put("gnomAD_eu", "EU")
          .build();

  private static final String PUBLIC_PROJECT = "bigquery-public-data";
  private static final String PUBLIC_DATASET = "census_bureau_international";

  private static final String FAKE_JSON_CRED_WITH_GOOGLE_DOMAIN =
      "{\n"
          + "  \"private_key_id\": \"somekeyid\",\n"
          + "  \"private_key\": \"-----BEGIN PRIVATE KEY-----\\n"
          + "MIIEvgIBADANBgkqhkiG9w0BAQEFAASCBKgwggSkAgEAAoIBAQC+K2hSuFpAdrJI\\n"
          + "nCgcDz2M7t7bjdlsadsasad+fvRSW6TjNQZ3p5LLQY1kSZRqBqylRkzteMOyHgaR\\n"
          + "0Pmxh3ILCND5men43j3h4eDbrhQBuxfEMalkG92sL+PNQSETY2tnvXryOvmBRwa/\\n"
          + "QP/9dJfIkIDJ9Fw9N4Bhhhp6mCcRpdQjV38H7JsyJ7lih/oNjECgYAt\\n"
          + "knddadwkwewcVxHFhcZJO+XWf6ofLUXpRwiTZakGMn8EE1uVa2LgczOjwWHGi99MFjxSer5m9\\n"
          + "1tCa3/KEGKiS/YL71JvjwX3mb+cewlkcmweBKZHM2JPTk0ZednFSpVZMtycjkbLa\\n"
          + "dYOS8V85AgMBewECggEBAKksaldajfDZDV6nGqbFjMiizAKJolr/M3OQw16K6o3/\\n"
          + "0S31xIe3sSlgW0+UbYlF4U8KifhManD1apVSC3csafaspP4RZUHFhtBywLO9pR5c\\n"
          + "r6S5aLp+gPWFyIp1pfXbWGvc5VY/v9x7ya1VEa6rXvLsKupSeWAW4tMj3eo/64ge\\n"
          + "sdaceaLYw52KeBYiT6+vpsnYrEkAHO1fF/LavbLLOFJmFTMxmsNaG0tuiJHgjshB\\n"
          + "82DpMCbXG9YcCgI/DbzuIjsdj2JC1cascSP//3PmefWysucBQe7Jryb6NQtASmnv\\n"
          + "CdDw/0jmZTEjpe4S1lxfHplAhHFtdgYTvyYtaLZiVVkCgYEA8eVpof2rceecw/I6\\n"
          + "5ng1q3Hl2usdWV/4mZMvR0fOemacLLfocX6IYxT1zA1FFJlbXSRsJMf/Qq39mOR2\\n"
          + "SpW+hr4jCoHeRVYLgsbggtrevGmILAlNoqCMpGZ6vDmJpq6ECV9olliDvpPgWOP+\\n"
          + "mYPDreFBGxWvQrADNbRt2dmGsrsCgYEAyUHqB2wvJHFqdmeBsaacewzV8x9WgmeX\\n"
          + "gUIi9REwXlGDW0Mz50dxpxcKCAYn65+7TCnY5O/jmL0VRxU1J2mSWyWTo1C+17L0\\n"
          + "3fUqjxL1pkefwecxwecvC+gFFYdJ4CQ/MHHXU81Lwl1iWdFCd2UoGddYaOF+KNeM\\n"
          + "HC7cmqra+JsCgYEAlUNywzq8nUg7282E+uICfCB0LfwejuymR93CtsFgb7cRd6ak\\n"
          + "ECR8FGfCpH8ruWJINllbQfcHVCX47ndLZwqv3oVFKh6pAS/vVI4dpOepP8++7y1u\\n"
          + "coOvtreXCX6XqfrWDtKIvv0vjlHBhhhp6mCcRpdQjV38H7JsyJ7lih/oNjECgYAt\\n"
          + "kndj5uNl5SiuVxHFhcZJO+XWf6ofLUregtevZakGMn8EE1uVa2AY7eafmoU/nZPT\\n"
          + "00YB0TBATdCbn/nBSuKDESkhSg9s2GEKQZG5hBmL5uCMfo09z3SfxZIhJdlerreP\\n"
          + "J7gSidI12N+EZxYd4xIJh/HFDgp7RRO87f+WJkofMQKBgGTnClK1VMaCRbJZPriw\\n"
          + "EfeFCoOX75MxKwXs6xgrw4W//AYGGUjDt83lD6AZP6tws7gJ2IwY/qP7+lyhjEqN\\n"
          + "HtfPZRGFkGZsdaksdlaksd323423d+15/UvrlRSFPNj1tWQmNKkXyRDW4IG1Oa2p\\n"
          + "rALStNBx5Y9t0/LQnFI4w3aG\\n"
          + "-----END PRIVATE KEY-----\\n"
          + "\",\n"
          + "  \"project_id\": \"someprojectid\",\n"
          + "  \"client_email\": \"someclientid@developer.gserviceaccount.com\",\n"
          + "  \"client_id\": \"someclientid.apps.googleusercontent.com\",\n"
          + "  \"type\": \"service_account\",\n"
          + "  \"universe_domain\": \"googleapis.com\"\n"
          + "}";
  private static final String FAKE_JSON_CRED_WITH_INVALID_DOMAIN =
      "{\n"
          + "  \"private_key_id\": \"somekeyid\",\n"
          + "  \"private_key\": \"-----BEGIN PRIVATE KEY-----\\n"
          + "MIIEvgIBADANBgkqhkiG9w0BAQEFAASCBKgwggSkAgEAAoIBAQC+K2hSuFpAdrJI\\n"
          + "nCgcDz2M7t7bjdlsadsasad+fvRSW6TjNQZ3p5LLQY1kSZRqBqylRkzteMOyHgaR\\n"
          + "0Pmxh3ILCND5men43j3h4eDbrhQBuxfEMalkG92sL+PNQSETY2tnvXryOvmBRwa/\\n"
          + "QP/9dJfIkIDJ9Fw9N4Bhhhp6mCcRpdQjV38H7JsyJ7lih/oNjECgYAt\\n"
          + "knddadwkwewcVxHFhcZJO+XWf6ofLUXpRwiTZakGMn8EE1uVa2LgczOjwWHGi99MFjxSer5m9\\n"
          + "1tCa3/KEGKiS/YL71JvjwX3mb+cewlkcmweBKZHM2JPTk0ZednFSpVZMtycjkbLa\\n"
          + "dYOS8V85AgMBewECggEBAKksaldajfDZDV6nGqbFjMiizAKJolr/M3OQw16K6o3/\\n"
          + "0S31xIe3sSlgW0+UbYlF4U8KifhManD1apVSC3csafaspP4RZUHFhtBywLO9pR5c\\n"
          + "r6S5aLp+gPWFyIp1pfXbWGvc5VY/v9x7ya1VEa6rXvLsKupSeWAW4tMj3eo/64ge\\n"
          + "sdaceaLYw52KeBYiT6+vpsnYrEkAHO1fF/LavbLLOFJmFTMxmsNaG0tuiJHgjshB\\n"
          + "82DpMCbXG9YcCgI/DbzuIjsdj2JC1cascSP//3PmefWysucBQe7Jryb6NQtASmnv\\n"
          + "CdDw/0jmZTEjpe4S1lxfHplAhHFtdgYTvyYtaLZiVVkCgYEA8eVpof2rceecw/I6\\n"
          + "5ng1q3Hl2usdWV/4mZMvR0fOemacLLfocX6IYxT1zA1FFJlbXSRsJMf/Qq39mOR2\\n"
          + "SpW+hr4jCoHeRVYLgsbggtrevGmILAlNoqCMpGZ6vDmJpq6ECV9olliDvpPgWOP+\\n"
          + "mYPDreFBGxWvQrADNbRt2dmGsrsCgYEAyUHqB2wvJHFqdmeBsaacewzV8x9WgmeX\\n"
          + "gUIi9REwXlGDW0Mz50dxpxcKCAYn65+7TCnY5O/jmL0VRxU1J2mSWyWTo1C+17L0\\n"
          + "3fUqjxL1pkefwecxwecvC+gFFYdJ4CQ/MHHXU81Lwl1iWdFCd2UoGddYaOF+KNeM\\n"
          + "HC7cmqra+JsCgYEAlUNywzq8nUg7282E+uICfCB0LfwejuymR93CtsFgb7cRd6ak\\n"
          + "ECR8FGfCpH8ruWJINllbQfcHVCX47ndLZwqv3oVFKh6pAS/vVI4dpOepP8++7y1u\\n"
          + "coOvtreXCX6XqfrWDtKIvv0vjlHBhhhp6mCcRpdQjV38H7JsyJ7lih/oNjECgYAt\\n"
          + "kndj5uNl5SiuVxHFhcZJO+XWf6ofLUregtevZakGMn8EE1uVa2AY7eafmoU/nZPT\\n"
          + "00YB0TBATdCbn/nBSuKDESkhSg9s2GEKQZG5hBmL5uCMfo09z3SfxZIhJdlerreP\\n"
          + "J7gSidI12N+EZxYd4xIJh/HFDgp7RRO87f+WJkofMQKBgGTnClK1VMaCRbJZPriw\\n"
          + "EfeFCoOX75MxKwXs6xgrw4W//AYGGUjDt83lD6AZP6tws7gJ2IwY/qP7+lyhjEqN\\n"
          + "HtfPZRGFkGZsdaksdlaksd323423d+15/UvrlRSFPNj1tWQmNKkXyRDW4IG1Oa2p\\n"
          + "rALStNBx5Y9t0/LQnFI4w3aG\\n"
          + "-----END PRIVATE KEY-----\\n"
          + "\",\n"
          + "  \"project_id\": \"someprojectid\",\n"
          + "  \"client_email\": \"someclientid@developer.gserviceaccount.com\",\n"
          + "  \"client_id\": \"someclientid.apps.googleusercontent.com\",\n"
          + "  \"type\": \"service_account\",\n"
          + "  \"universe_domain\": \"fake.domain\"\n"
          + "}";

  private static final Schema RANGE_SCHEMA =
      Schema.of(
          Field.newBuilder("name", StandardSQLTypeName.STRING)
              .setMode(Field.Mode.NULLABLE)
              .setDescription("Name of the row")
              .build(),
          Field.newBuilder("date", StandardSQLTypeName.RANGE)
              .setMode(Field.Mode.NULLABLE)
              .setDescription("Range field with DATE")
              .setRangeElementType(FieldElementType.newBuilder().setType("DATE").build())
              .build(),
          Field.newBuilder("datetime", StandardSQLTypeName.RANGE)
              .setMode(Field.Mode.NULLABLE)
              .setDescription("Range field with DATETIME")
              .setRangeElementType(FieldElementType.newBuilder().setType("DATETIME").build())
              .build(),
          Field.newBuilder("timestamp", StandardSQLTypeName.RANGE)
              .setMode(Field.Mode.NULLABLE)
              .setDescription("Range field with TIMESTAMP")
              .setRangeElementType(FieldElementType.newBuilder().setType("TIMESTAMP").build())
              .build());

  private static final ImmutableMap<String, Range> RANGE_TEST_VALUES_DATES =
      new ImmutableMap.Builder<String, Range>()
          .put(
              "bounded",
              Range.newBuilder()
                  .setStart("2020-01-01")
                  .setEnd("2020-12-31")
                  .setType(FieldElementType.newBuilder().setType("DATE").build())
                  .build())
          .put(
              "unboundedStart",
              Range.newBuilder()
                  .setStart(null)
                  .setEnd("2020-12-31")
                  .setType(FieldElementType.newBuilder().setType("DATE").build())
                  .build())
          .put(
              "unboundedEnd",
              Range.newBuilder()
                  .setStart("2020-01-01")
                  .setEnd(null)
                  .setType(FieldElementType.newBuilder().setType("DATE").build())
                  .build())
          .put(
              "unbounded",
              Range.newBuilder()
                  .setStart(null)
                  .setEnd(null)
                  .setType(FieldElementType.newBuilder().setType("DATE").build())
                  .build())
          .build();

  private static final ImmutableMap<String, Range> RANGE_TEST_VALUES_DATETIME =
      new ImmutableMap.Builder<String, Range>()
          .put(
              "bounded",
              Range.newBuilder()
                  .setStart("2014-08-19T05:41:35.220000")
                  .setEnd("2015-09-20T06:41:35.220000")
                  .setType(FieldElementType.newBuilder().setType("DATETIME").build())
                  .build())
          .put(
              "unboundedStart",
              Range.newBuilder()
                  .setStart(null)
                  .setEnd("2015-09-20T06:41:35.220000")
                  .setType(FieldElementType.newBuilder().setType("DATETIME").build())
                  .build())
          .put(
              "unboundedEnd",
              Range.newBuilder()
                  .setStart("2014-08-19T05:41:35.220000")
                  .setEnd(null)
                  .setType(FieldElementType.newBuilder().setType("DATETIME").build())
                  .build())
          .put(
              "unbounded",
              Range.newBuilder()
                  .setStart(null)
                  .setEnd(null)
                  .setType(FieldElementType.newBuilder().setType("DATETIME").build())
                  .build())
          .build();

  private static final ImmutableMap<String, Range> RANGE_TEST_VALUES_TIMESTAMP =
      new ImmutableMap.Builder<String, Range>()
          .put(
              "bounded",
              Range.newBuilder()
                  .setStart("2014-08-19 12:41:35.220000+00:00")
                  .setEnd("2015-09-20 13:41:35.220000+01:00")
                  .setType(FieldElementType.newBuilder().setType("TIMESTAMP").build())
                  .build())
          .put(
              "unboundedStart",
              Range.newBuilder()
                  .setStart(null)
                  .setEnd("2015-09-20 13:41:35.220000+01:00")
                  .setType(FieldElementType.newBuilder().setType("TIMESTAMP").build())
                  .build())
          .put(
              "unboundedEnd",
              Range.newBuilder()
                  .setStart("2014-08-19 12:41:35.220000+00:00")
                  .setEnd(null)
                  .setType(FieldElementType.newBuilder().setType("TIMESTAMP").build())
                  .build())
          .put(
              "unbounded",
              Range.newBuilder()
                  .setStart(null)
                  .setEnd(null)
                  .setType(FieldElementType.newBuilder().setType("TIMESTAMP").build())
                  .build())
          .build();

  // timestamps are returned as seconds since epoch
  private static final ImmutableMap<String, Range> RANGE_TEST_VALUES_EXPECTED_TIMESTAMP =
      new ImmutableMap.Builder<String, Range>()
          .put(
              "bounded",
              Range.newBuilder()
                  .setStart("1408452095.220000")
                  .setEnd("1442752895.220000")
                  .setType(FieldElementType.newBuilder().setType("TIMESTAMP").build())
                  .build())
          .put(
              "unboundedStart",
              Range.newBuilder()
                  .setStart(null)
                  .setEnd("1442752895.220000")
                  .setType(FieldElementType.newBuilder().setType("TIMESTAMP").build())
                  .build())
          .put(
              "unboundedEnd",
              Range.newBuilder()
                  .setStart("1408452095.220000")
                  .setEnd(null)
                  .setType(FieldElementType.newBuilder().setType("TIMESTAMP").build())
                  .build())
          .put(
              "unbounded",
              Range.newBuilder()
                  .setStart(null)
                  .setEnd(null)
                  .setType(FieldElementType.newBuilder().setType("TIMESTAMP").build())
                  .build())
          .build();

  /**
   * Primary client configured dynamically via RemoteBigQueryHelper. Targets the endpoint under test
   * (e.g., regional canary endpoint us-east7 in regional CI runs).
   */
  private static BigQuery bigquery;

  /**
   * Fallback client explicitly targeting the default global endpoint (bigquery.googleapis.com).
   * Used for tests accessing global public datasets (bigquery-public-data) or cross-region
   * resources.
   */
  private static BigQuery globalBigQuery;

  private static Storage storage;
  private static OpenTelemetry otel;

  private static class TestSpanExporter implements io.opentelemetry.sdk.trace.export.SpanExporter {
    @Override
    public CompletableResultCode export(Collection<SpanData> collection) {
      if (collection.isEmpty()) {
        return CompletableResultCode.ofFailure();
      }
      for (SpanData data : collection) {
        OTEL_ATTRIBUTES.put(data.getName(), data.getAttributes().asMap());
        OTEL_PARENT_SPAN_IDS.put(data.getName(), data.getParentSpanId());
        OTEL_SPAN_IDS_TO_NAMES.put(data.getSpanId(), data.getName());
      }
      return CompletableResultCode.ofSuccess();
    }

    @Override
    public CompletableResultCode flush() {
      return CompletableResultCode.ofSuccess();
    }

    @Override
    public CompletableResultCode shutdown() {
      return CompletableResultCode.ofSuccess();
    }
  }

  private static String generateRandomName(String prefix) {
    return prefix + UUID.randomUUID().toString().substring(0, 8);
  }

  private static Identity getTestIamIdentity() {
    Credentials credentials = bigquery.getOptions().getCredentials();
    if (credentials instanceof ServiceAccountCredentials) {
      return Identity.serviceAccount(((ServiceAccountCredentials) credentials).getClientEmail());
    }
    return Identity.projectViewer(PROJECT_ID);
  }

  @BeforeAll
  static void beforeClass() throws InterruptedException, IOException {
    RemoteBigQueryHelper bigqueryHelper = RemoteBigQueryHelper.create();
    RemoteStorageHelper storageHelper = RemoteStorageHelper.create();
    Map<String, String> labels = ImmutableMap.of("test-job-name", "test-load-job");
    SdkTracerProvider tracerProvider =
        SdkTracerProvider.builder()
            .addSpanProcessor(SimpleSpanProcessor.create(new TestSpanExporter()))
            .setSampler(Sampler.alwaysOn())
            .build();
    otel = OpenTelemetrySdk.builder().setTracerProvider(tracerProvider).buildAndRegisterGlobal();

    bigquery = bigqueryHelper.getOptions().getService();
    globalBigQuery =
        BigQueryOptions.newBuilder()
            .setProjectId(bigqueryHelper.getOptions().getProjectId())
            .setCredentials(bigqueryHelper.getOptions().getCredentials())
            .build()
            .getService();
    storage = storageHelper.getOptions().getService();
    storage.create(BucketInfo.of(BUCKET));
    storage.create(
        BlobInfo.newBuilder(BUCKET, LOAD_FILE).setContentType("text/plain").build(),
        CSV_CONTENT.getBytes(StandardCharsets.UTF_8));
    storage.create(
        BlobInfo.newBuilder(BUCKET, LOAD_FILE_NULL).setContentType("text/plain").build(),
        CSV_CONTENT_NULL.getBytes(StandardCharsets.UTF_8));
    storage.create(
        BlobInfo.newBuilder(BUCKET, LOAD_FILE_FLEXIBLE_COLUMN_NAME)
            .setContentType("text/plain")
            .build(),
        CSV_CONTENT_FLEXIBLE_COLUMN.getBytes(StandardCharsets.UTF_8));
    storage.create(
        BlobInfo.newBuilder(BUCKET, JSON_LOAD_FILE).setContentType("application/json").build(),
        JSON_CONTENT.getBytes(StandardCharsets.UTF_8));
    storage.create(
        BlobInfo.newBuilder(BUCKET, JSON_LOAD_FILE_SIMPLE)
            .setContentType("application/json")
            .build(),
        JSON_CONTENT_SIMPLE.getBytes(StandardCharsets.UTF_8));
    try (InputStream stream =
        ITBigQueryTest.class.getClassLoader().getResourceAsStream("QueryTestData.csv")) {
      storage.createFrom(
          BlobInfo.newBuilder(BUCKET, LOAD_FILE_LARGE).setContentType("text/plain").build(),
          stream);
    }
    storage.create(
        BlobInfo.newBuilder(BUCKET, JSON_LOAD_FILE_BQ_RESULTSET)
            .setContentType("application/json")
            .build(),
        JSON_CONTENT_BQ_RESULTSET.getBytes(StandardCharsets.UTF_8));
    DatasetInfo info =
        DatasetInfo.newBuilder(DATASET).setDescription(DESCRIPTION).setLabels(LABELS).build();
    bigquery.create(info);
    DatasetInfo info2 =
        DatasetInfo.newBuilder(MODEL_DATASET).setDescription("java model lifecycle").build();
    bigquery.create(info2);
    DatasetInfo info3 =
        DatasetInfo.newBuilder(ROUTINE_DATASET).setDescription("java routine lifecycle").build();
    bigquery.create(info3);

    LoadJobConfiguration configuration =
        LoadJobConfiguration.newBuilder(
                TABLE_ID, "gs://" + BUCKET + "/" + JSON_LOAD_FILE, FormatOptions.json())
            .setCreateDisposition(JobInfo.CreateDisposition.CREATE_IF_NEEDED)
            .setSchema(TABLE_SCHEMA)
            .setLabels(labels)
            .build();
    Job job = bigquery.create(JobInfo.of(configuration));
    job = job.waitFor();
    assertNull(job.getStatus().getError());
    LoadJobConfiguration loadJobConfiguration = job.getConfiguration();
    assertEquals(labels, loadJobConfiguration.getLabels());

    LoadJobConfiguration configurationFastQuery =
        LoadJobConfiguration.newBuilder(
                TABLE_ID_FAST_QUERY, "gs://" + BUCKET + "/" + JSON_LOAD_FILE, FormatOptions.json())
            .setCreateDisposition(JobInfo.CreateDisposition.CREATE_IF_NEEDED)
            .setSchema(TABLE_SCHEMA)
            .setLabels(labels)
            .build();
    Job jobFastQuery = bigquery.create(JobInfo.of(configurationFastQuery));
    jobFastQuery = jobFastQuery.waitFor();
    assertNull(jobFastQuery.getStatus().getError());

    LoadJobConfiguration configFastQueryBQResultset =
        LoadJobConfiguration.newBuilder(
                TABLE_ID_FAST_QUERY_BQ_RESULTSET,
                "gs://" + BUCKET + "/" + JSON_LOAD_FILE_BQ_RESULTSET,
                FormatOptions.json())
            .setCreateDisposition(JobInfo.CreateDisposition.CREATE_IF_NEEDED)
            .setSchema(BQ_RESULTSET_SCHEMA)
            .setLabels(labels)
            .build();
    Job jobFastQueryBQResultSet = bigquery.create(JobInfo.of(configFastQueryBQResultset));
    jobFastQueryBQResultSet = jobFastQueryBQResultSet.waitFor();
    assertNull(jobFastQueryBQResultSet.getStatus().getError());

    LoadJobConfiguration configurationDDL =
        LoadJobConfiguration.newBuilder(
                TABLE_ID_SIMPLE,
                "gs://" + BUCKET + "/" + JSON_LOAD_FILE_SIMPLE,
                FormatOptions.json())
            .setCreateDisposition(JobInfo.CreateDisposition.CREATE_IF_NEEDED)
            .setSchema(SIMPLE_TABLE_SCHEMA)
            .setLabels(labels)
            .build();
    Job jobDDL = bigquery.create(JobInfo.of(configurationDDL));
    jobDDL = jobDDL.waitFor();
    assertNull(jobDDL.getStatus().getError());

    LoadJobConfiguration configurationLargeTable =
        LoadJobConfiguration.newBuilder(
                TABLE_ID_LARGE, "gs://" + BUCKET + "/" + LOAD_FILE_LARGE, FormatOptions.csv())
            .setCreateDisposition(JobInfo.CreateDisposition.CREATE_IF_NEEDED)
            .setSchema(LARGE_TABLE_SCHEMA)
            .setLabels(labels)
            .build();
    Job jobLargeTable = bigquery.create(JobInfo.of(configurationLargeTable));
    jobLargeTable = jobLargeTable.waitFor();
    assertNull(jobLargeTable.getStatus().getError());

    // Warmup query to initialize connection and avoid cold start timeout in subsequent tests
    bigquery.query(QueryJobConfiguration.of("SELECT 1"));
  }

  @AfterAll
  static void afterClass() throws Exception {
    if (bigquery != null) {
      RemoteBigQueryHelper.forceDelete(bigquery, DATASET);
      RemoteBigQueryHelper.forceDelete(bigquery, UK_DATASET);
      RemoteBigQueryHelper.forceDelete(bigquery, MODEL_DATASET);
      RemoteBigQueryHelper.forceDelete(bigquery, ROUTINE_DATASET);
    }
    if (storage != null) {
      boolean wasDeleted = RemoteStorageHelper.forceDelete(storage, BUCKET, 10, TimeUnit.SECONDS);
      if (!wasDeleted && LOG.isLoggable(Level.WARNING)) {
        LOG.log(Level.WARNING, "Deletion of bucket {0} timed out, bucket is not empty", BUCKET);
      }
      storage.close();
    }

    if (otel instanceof OpenTelemetrySdk) {
      ((OpenTelemetrySdk) otel).close();
    }
  }

  static GoogleCredentials loadCredentials(String credentialFile) {
    try (InputStream keyStream = new ByteArrayInputStream(credentialFile.getBytes())) {
      return GoogleCredentials.fromStream(keyStream);
    } catch (IOException e) {
      throw new RuntimeException("Couldn't create fake JSON credentials.", e);
    }
  }

  @Test
  void testLosslessMaxTimestampIntegration() throws InterruptedException {
    // Two rows, one per page, so the second page is read through tabledata.list.
    String query =
        "SELECT max_ts FROM UNNEST([TIMESTAMP '9999-12-31 23:59:59.999999 UTC',"
            + " TIMESTAMP '9999-12-31 23:59:59.999999 UTC']) AS max_ts";
    QueryJobConfiguration config =
        QueryJobConfiguration.newBuilder(query).setMaxResults(1L).build();

    // 1. Test lossless 64-bit integer parsing (useInt64Timestamps = true)
    DataFormatOptions losslessOptions =
        DataFormatOptions.newBuilder().useInt64Timestamp(true).build();
    BigQuery losslessBigQuery =
        bigquery.getOptions().toBuilder()
            .setDataFormatOptions(losslessOptions)
            .build()
            .getService();

    TableResult losslessResult = losslessBigQuery.query(config);
    assertEquals(2L, losslessResult.getTotalRows());
    for (FieldValueList row : losslessResult.iterateAll()) {
      long exactMicros = row.get("max_ts").getTimestampValue();
      assertEquals(253402300799999999L, exactMicros);
    }

    // 2. Test lossy FLOAT64 rounding behavior (useInt64Timestamps = false)
    DataFormatOptions floatOptions =
        DataFormatOptions.newBuilder().useInt64Timestamp(false).build();
    BigQuery floatBigQuery =
        bigquery.getOptions().toBuilder().setDataFormatOptions(floatOptions).build().getService();

    TableResult floatResult = floatBigQuery.query(config);
    assertEquals(2L, floatResult.getTotalRows());
    for (FieldValueList row : floatResult.iterateAll()) {
      long roundedMicros = row.get("max_ts").getTimestampValue();
      assertEquals(253402300800000000L, roundedMicros);
    }

    // 3. Test ISO8601 timestamp formatting
    DataFormatOptions isoOptions =
        DataFormatOptions.newBuilder()
            .timestampFormatOptions(DataFormatOptions.TimestampFormatOptions.ISO8601_STRING)
            .build();
    BigQuery isoBigQuery =
        bigquery.getOptions().toBuilder().setDataFormatOptions(isoOptions).build().getService();

    TableResult isoResult = isoBigQuery.query(config);
    assertEquals(2L, isoResult.getTotalRows());
    for (FieldValueList row : isoResult.iterateAll()) {
      String isoValue = row.get("max_ts").getStringValue();
      assertEquals("9999-12-31T23:59:59.999999Z", isoValue);
    }

    // 4. Test INT64 timestamp output format
    DataFormatOptions int64Options =
        DataFormatOptions.newBuilder()
            .timestampFormatOptions(DataFormatOptions.TimestampFormatOptions.INT64)
            .build();
    BigQuery int64BigQuery =
        bigquery.getOptions().toBuilder().setDataFormatOptions(int64Options).build().getService();

    TableResult int64Result = int64BigQuery.query(config);
    assertEquals(2L, int64Result.getTotalRows());
    for (FieldValueList row : int64Result.iterateAll()) {
      long exactMicros = row.get("max_ts").getTimestampValue();
      assertEquals(253402300799999999L, exactMicros);
    }
  }

  @Test
  void testListDatasets() {
    Page<Dataset> datasets = globalBigQuery.listDatasets("bigquery-public-data");
    Iterator<Dataset> iterator = datasets.iterateAll().iterator();
    Set<String> datasetNames = new HashSet<>();
    Map<String, String> datasetLocation = new HashMap<>();
    while (iterator.hasNext()) {
      Dataset dataset = iterator.next();
      String name = dataset.getDatasetId().getDataset();
      datasetNames.add(name);
      datasetLocation.put(name, dataset.getLocation());
    }
    for (String type : PUBLIC_DATASETS) {
      assertTrue(datasetNames.contains(type));
      assertEquals(PUBLIC_DATASETS_LOCATION.get(type), datasetLocation.get(type));
    }
  }

  @Test
  void testListDatasetsWithFilter() {
    String labelFilter = "labels.example-label1:example-value1";
    Page<Dataset> datasets = bigquery.listDatasets(DatasetListOption.labelFilter(labelFilter));
    int count = 0;
    for (Dataset dataset : datasets.getValues()) {
      assertTrue(
          dataset.getLabels().containsKey("example-label1"), "failed to find label key in dataset");
      assertEquals(
          "example-value1",
          dataset.getLabels().get("example-label1"),
          "failed to find label value in dataset");
      count++;
    }
    assertTrue(count > 0);
  }

  @Test
  void testGetDataset() {
    Dataset dataset = bigquery.getDataset(DATASET);
    assertEquals(bigquery.getOptions().getProjectId(), dataset.getDatasetId().getProject());
    assertEquals(DATASET, dataset.getDatasetId().getDataset());
    assertEquals(DESCRIPTION, dataset.getDescription());
    assertEquals(LABELS, dataset.getLabels());
    assertNotNull(dataset.getAcl());
    assertNotNull(dataset.getEtag());
    assertNotNull(dataset.getGeneratedId());
    assertNotNull(dataset.getLastModified());
    assertNotNull(dataset.getSelfLink());
  }

  @Test
  void testDatasetUpdateAccess() throws IOException {
    Dataset dataset = bigquery.getDataset(DATASET);
    ServiceAccountCredentials credentials =
        (ServiceAccountCredentials) GoogleCredentials.getApplicationDefault();
    List<Acl> acl =
        ImmutableList.of(
            Acl.of(new Acl.Group("projectOwners"), Acl.Role.OWNER),
            Acl.of(new Acl.User(credentials.getClientEmail()), Acl.Role.OWNER),
            Acl.of(Acl.Group.ofProjectReaders(), Acl.Role.READER));
    Dataset remoteDataset = dataset.toBuilder().setAcl(acl).build().update();
    assertNotNull(remoteDataset);
    assertEquals(3, remoteDataset.getAcl().size());
  }

  @Test
  void testGetDatasetWithSelectedFields() {
    Dataset dataset =
        bigquery.getDataset(
            DATASET, DatasetOption.fields(DatasetField.CREATION_TIME, DatasetField.LABELS));
    assertEquals(bigquery.getOptions().getProjectId(), dataset.getDatasetId().getProject());
    assertEquals(DATASET, dataset.getDatasetId().getDataset());
    assertEquals(LABELS, dataset.getLabels());
    assertNotNull(dataset.getCreationTime());
    assertNull(dataset.getDescription());
    assertNull(dataset.getDefaultTableLifetime());
    assertNull(dataset.getAcl());
    assertNull(dataset.getEtag());
    assertNull(dataset.getFriendlyName());
    assertNull(dataset.getGeneratedId());
    assertNull(dataset.getLastModified());
    assertNull(dataset.getLocation());
    assertNull(dataset.getSelfLink());
    assertNull(dataset.getStorageBillingModel());
    assertNull(dataset.getMaxTimeTravelHours());
    assertNull(dataset.getIsCaseInsensitive());
  }

  @Test
  void testCreateAndGetCaseInsensitiveDataset() {
    String datasetName = RemoteBigQueryHelper.generateDatasetName();
    Dataset created =
        bigquery.create(DatasetInfo.newBuilder(datasetName).setIsCaseInsensitive(true).build());
    try {
      assertTrue(created.getIsCaseInsensitive());
      Dataset projected =
          bigquery.getDataset(
              created.getDatasetId(), DatasetOption.fields(DatasetField.IS_CASE_INSENSITIVE));
      assertTrue(projected.getIsCaseInsensitive());
      assertNull(projected.getCreationTime());
    } finally {
      created.delete();
    }
  }

  @Test
  void testGetDatasetWithAccessPolicyVersion() throws IOException {
    String accessPolicyDataset = RemoteBigQueryHelper.generateDatasetName();
    ServiceAccountCredentials credentials =
        (ServiceAccountCredentials) GoogleCredentials.getApplicationDefault();
    User user = new User(credentials.getClientEmail());
    Acl.Role role = Acl.Role.WRITER;
    Acl.Expr condition =
        new Expr(
            "request.time > timestamp('2024-01-01T00:00:00Z')",
            "test condition",
            "requests after the year 2024",
            "location");
    Acl acl = Acl.of(user, role, condition);
    DatasetOption accessPolicyOption = DatasetOption.accessPolicyVersion(3);
    DatasetOption viewOption = DatasetOption.datasetView(DatasetView.FULL);

    Dataset dataset =
        bigquery.create(
            DatasetInfo.newBuilder(accessPolicyDataset)
                .setDescription("Some Description")
                .setAcl(ImmutableList.of(acl))
                .build(),
            accessPolicyOption);
    assertThat(dataset).isNotNull();

    Dataset remoteDataset =
        bigquery.getDataset(accessPolicyDataset, accessPolicyOption, viewOption);
    assertNotNull(remoteDataset);
    assertEquals(dataset.getDescription(), remoteDataset.getDescription());
    assertNotNull(remoteDataset.getCreationTime());

    Acl remoteAclWithCond = null;
    for (Acl remoteAcl : remoteDataset.getAcl()) {
      if (remoteAcl.getCondition() != null) {
        remoteAclWithCond = remoteAcl;
      }
    }
    assertNotNull(remoteAclWithCond);
    assertEquals(remoteAclWithCond.getCondition(), condition);

    RemoteBigQueryHelper.forceDelete(bigquery, accessPolicyDataset);
  }

  @Test
  void testUpdateDataset() {
    String datasetName = RemoteBigQueryHelper.generateDatasetName();
    Dataset dataset =
        bigquery.create(
            DatasetInfo.newBuilder(datasetName)
                .setDescription("Some Description")
                .setLabels(Collections.singletonMap("a", "b"))
                .build());
    try {
      assertThat(dataset).isNotNull();
      assertThat(dataset.getDatasetId().getProject())
          .isEqualTo(bigquery.getOptions().getProjectId());
      assertThat(dataset.getDatasetId().getDataset()).isEqualTo(datasetName);
      assertThat(dataset.getDescription()).isEqualTo("Some Description");
      assertThat(dataset.getLabels()).containsExactly("a", "b");
      assertThat(dataset.getStorageBillingModel()).isNull();
      assertThat(dataset.getMaxTimeTravelHours()).isNull();

      Map<String, String> updateLabels = new HashMap<>();
      updateLabels.put("x", "y");
      updateLabels.put("a", null);
      Dataset updatedDataset =
          bigquery.update(
              dataset.toBuilder()
                  .setDescription("Updated Description")
                  .setLabels(updateLabels)
                  .setStorageBillingModel("LOGICAL")
                  .setMaxTimeTravelHours(MAX_TIME_TRAVEL_HOURS)
                  .build());
      assertThat(updatedDataset.getDescription()).isEqualTo("Updated Description");
      assertThat(updatedDataset.getLabels()).containsExactly("x", "y");
      assertThat(updatedDataset.getStorageBillingModel()).isEqualTo("LOGICAL");
      assertThat(updatedDataset.getMaxTimeTravelHours()).isEqualTo(MAX_TIME_TRAVEL_HOURS);

      updatedDataset = bigquery.update(updatedDataset.toBuilder().setLabels(null).build());
      assertThat(updatedDataset.getLabels()).isEmpty();
    } finally {
      dataset.delete();
    }
  }

  @Test
  void testUpdateDatasetWithSelectedFields() {
    String datasetName = RemoteBigQueryHelper.generateDatasetName();
    Dataset dataset =
        bigquery.create(
            DatasetInfo.newBuilder(datasetName).setDescription("Some Description").build());
    try {
      assertNotNull(dataset);
      assertEquals(bigquery.getOptions().getProjectId(), dataset.getDatasetId().getProject());
      assertEquals(datasetName, dataset.getDatasetId().getDataset());
      assertEquals("Some Description", dataset.getDescription());
      Dataset updatedDataset =
          bigquery.update(
              dataset.toBuilder().setDescription("Updated Description").build(),
              DatasetOption.fields(DatasetField.DESCRIPTION));
      assertEquals("Updated Description", updatedDataset.getDescription());
      assertNull(updatedDataset.getCreationTime());
      assertNull(updatedDataset.getDefaultTableLifetime());
      assertNull(updatedDataset.getAcl());
      assertNull(updatedDataset.getEtag());
      assertNull(updatedDataset.getFriendlyName());
      assertNull(updatedDataset.getGeneratedId());
      assertNull(updatedDataset.getLastModified());
      assertNull(updatedDataset.getLocation());
      assertNull(updatedDataset.getSelfLink());
      assertNull(updatedDataset.getStorageBillingModel());
      assertNull(updatedDataset.getMaxTimeTravelHours());
      assertNull(updatedDataset.getIsCaseInsensitive());
    } finally {
      dataset.delete();
    }
  }

  @Test
  void testUpdateDatasetWithAccessPolicyVersion() throws IOException {
    String accessPolicyDataset = RemoteBigQueryHelper.generateDatasetName();
    ServiceAccountCredentials credentials =
        (ServiceAccountCredentials) GoogleCredentials.getApplicationDefault();
    Dataset dataset =
        bigquery.create(
            DatasetInfo.newBuilder(accessPolicyDataset)
                .setDescription("Some Description")
                .setLabels(Collections.singletonMap("a", "b"))
                .build());
    assertThat(dataset).isNotNull();

    User user = new User(credentials.getClientEmail());
    Acl.Role role = Acl.Role.WRITER;
    Acl.Expr condition =
        new Expr(
            "request.time > timestamp('2024-01-01T00:00:00Z')",
            "test condition",
            "requests after the year 2024",
            "location");
    Acl acl = Acl.of(user, role, condition);
    List<Acl> acls = new ArrayList<>();
    acls.addAll(dataset.getAcl());
    acls.add(acl);

    DatasetOption datasetOption = DatasetOption.accessPolicyVersion(3);
    DatasetOption updateModeOption = DatasetOption.updateMode(DatasetUpdateMode.UPDATE_FULL);
    Dataset updatedDataset =
        bigquery.update(
            dataset.toBuilder()
                .setDescription("Updated Description")
                .setLabels(null)
                .setAcl(acls)
                .build(),
            datasetOption,
            updateModeOption);
    assertNotNull(updatedDataset);
    assertEquals("Updated Description", updatedDataset.getDescription());
    assertTrue(updatedDataset.getLabels().isEmpty());

    Acl updatedAclWithCond = null;
    for (Acl updatedAcl : updatedDataset.getAcl()) {
      if (updatedAcl.getCondition() != null) {
        updatedAclWithCond = updatedAcl;
      }
    }
    assertNotNull(updatedAclWithCond);
    assertEquals(updatedAclWithCond.getCondition(), condition);

    RemoteBigQueryHelper.forceDelete(bigquery, accessPolicyDataset);
  }

  @Test
  void testGetNonExistingTable() {
    assertNull(bigquery.getTable(DATASET, "test_get_non_existing_table"));
  }

  @Test
  void testCreateTableWithRangePartitioning() {
    String tableName = "test_create_table_rangepartitioning";
    TableId tableId = TableId.of(DATASET, tableName);
    try {
      StandardTableDefinition tableDefinition =
          StandardTableDefinition.newBuilder()
              .setSchema(TABLE_SCHEMA)
              .setRangePartitioning(RANGE_PARTITIONING)
              .build();
      Table createdTable = bigquery.create(TableInfo.of(tableId, tableDefinition));
      assertNotNull(createdTable);
      Table remoteTable = bigquery.getTable(DATASET, tableName);
      assertEquals(
          RANGE,
          remoteTable.<StandardTableDefinition>getDefinition().getRangePartitioning().getRange());
      assertEquals(
          RANGE_PARTITIONING,
          remoteTable.<StandardTableDefinition>getDefinition().getRangePartitioning());
    } finally {
      bigquery.delete(tableId);
    }
  }

  /* TODO(prasmish): replicate this test case for executeSelect on the relevant part */
  @Test
  void testJsonType() throws InterruptedException {
    String tableName = "test_create_table_jsontype";
    TableId tableId = TableId.of(DATASET, tableName);
    Schema schema = Schema.of(Field.of("jsonField", StandardSQLTypeName.JSON));
    StandardTableDefinition standardTableDefinition = StandardTableDefinition.of(schema);
    try {
      // Create a table with a JSON column
      Table createdTable = bigquery.create(TableInfo.of(tableId, standardTableDefinition));
      assertNotNull(createdTable);

      // Insert 4 rows of JSON data into the JSON column
      Map<String, Object> jsonRow1 =
          Collections.singletonMap(
              "jsonField", "{\"student\" : {\"name\" : \"Jane\", \"id\": 10}}");
      Map<String, Object> jsonRow2 =
          Collections.singletonMap("jsonField", "{\"student\" : {\"name\" : \"Joy\", \"id\": 11}}");
      Map<String, Object> jsonRow3 =
          Collections.singletonMap(
              "jsonField", "{\"student\" : {\"name\" : \"Alice\", \"id\": 12}}");
      Map<String, Object> jsonRow4 =
          Collections.singletonMap(
              "jsonField", "{\"student\" : {\"name\" : \"Bijoy\", \"id\": 14}}");
      InsertAllRequest request =
          InsertAllRequest.newBuilder(tableId)
              .addRow(jsonRow1)
              .addRow(jsonRow2)
              .addRow(jsonRow3)
              .addRow(jsonRow4)
              .build();
      InsertAllResponse response = bigquery.insertAll(request);
      assertFalse(response.hasErrors());
      assertEquals(0, response.getInsertErrors().size());

      // Query the JSON column with string positional query parameter
      String sql =
          "SELECT jsonField.class.student.id FROM "
              + tableId.getTable()
              + " WHERE JSON_VALUE(jsonField, \"$.class.student.name\")  = ? ";
      QueryParameterValue stringParameter = QueryParameterValue.string("Jane");
      QueryJobConfiguration queryJobConfiguration =
          QueryJobConfiguration.newBuilder(sql)
              .setDefaultDataset(DatasetId.of(DATASET))
              .setUseLegacySql(false)
              .addPositionalParameter(stringParameter)
              .build();
      TableResult result = bigquery.query(queryJobConfiguration);
      assertNotNull(result.getJobId());
      for (FieldValueList values : result.iterateAll()) {
        assertEquals("10", values.get(0).getValue());
      }

      // Insert another JSON row parsed from a String with json positional query parameter
      String dml = "INSERT INTO " + tableId.getTable() + " (jsonField) VALUES(?)";
      QueryParameterValue jsonParameter =
          QueryParameterValue.json("{\"class\" : {\"student\" : [{\"name\" : \"Amy\"}]}}");
      QueryJobConfiguration dmlQueryJobConfiguration =
          QueryJobConfiguration.newBuilder(dml)
              .setDefaultDataset(DatasetId.of(DATASET))
              .setUseLegacySql(false)
              .addPositionalParameter(jsonParameter)
              .build();
      bigquery.query(dmlQueryJobConfiguration);
      Page<FieldValueList> rows = bigquery.listTableData(tableId);
      assertEquals(5, Iterables.size(rows.getValues()));

      // Insert another JSON row parsed from a JsonObject with json positional query parameter
      JsonObject jsonObject = new JsonObject();
      jsonObject.addProperty("class", "student");
      QueryParameterValue jsonParameter1 = QueryParameterValue.json(jsonObject);
      QueryJobConfiguration dmlQueryJobConfiguration1 =
          QueryJobConfiguration.newBuilder(dml)
              .setDefaultDataset(DatasetId.of(DATASET))
              .setUseLegacySql(false)
              .addPositionalParameter(jsonParameter1)
              .build();
      bigquery.query(dmlQueryJobConfiguration1);
      Page<FieldValueList> rows1 = bigquery.listTableData(tableId);
      assertEquals(6, Iterables.size(rows1.getValues()));
      int rowCount = 0;
      for (FieldValueList row : rows1.iterateAll()) {
        FieldValue jsonCell = row.get(0);
        if (rowCount == 1) assertEquals("{\"class\":\"student\"}", jsonCell.getStringValue());
        rowCount++;
      }

      // Try inserting a malformed JSON
      QueryParameterValue badJsonParameter =
          QueryParameterValue.json("{\"class\" : {\"student\" : [{\"name\" : \"BadBoy\"}}");
      QueryJobConfiguration dmlQueryJobConfiguration2 =
          QueryJobConfiguration.newBuilder(dml)
              .setDefaultDataset(DatasetId.of(DATASET))
              .setUseLegacySql(false)
              .addPositionalParameter(badJsonParameter)
              .build();
      BigQueryException exception =
          assertThrows(
              BigQueryException.class,
              () -> bigquery.query(dmlQueryJobConfiguration2),
              "Querying with malformed JSON shouldn't work");
      BigQueryError error = exception.getError();
      assertNotNull(error);
      assertEquals("invalidQuery", error.getReason());
    } finally {
      assertTrue(bigquery.delete(tableId));
    }
  }

  /* TODO(prasmish): replicate this test case for executeSelect on the relevant part */
  @Test
  void testIntervalType() throws InterruptedException {
    String tableName = "test_create_table_intervaltype";
    TableId tableId = TableId.of(DATASET, tableName);
    Schema schema = Schema.of(Field.of("intervalField", StandardSQLTypeName.INTERVAL));
    StandardTableDefinition standardTableDefinition = StandardTableDefinition.of(schema);
    try {
      // Create a table with a JSON column
      Table createdTable = bigquery.create(TableInfo.of(tableId, standardTableDefinition));
      assertNotNull(createdTable);

      // Insert 3 rows of Interval data into the Interval column
      Map<String, Object> intervalRow1 =
          Collections.singletonMap("intervalField", "123-7 -19 0:24:12.000006");
      Map<String, Object> intervalRow2 =
          Collections.singletonMap("intervalField", "P123Y7M-19DT0H24M12.000006S");

      InsertAllRequest request =
          InsertAllRequest.newBuilder(tableId).addRow(intervalRow1).addRow(intervalRow2).build();
      InsertAllResponse response = bigquery.insertAll(request);
      assertFalse(response.hasErrors());
      assertEquals(0, response.getInsertErrors().size());

      // Insert another Interval row parsed from a String with Interval positional query parameter
      String dml = "INSERT INTO " + tableId.getTable() + " (intervalField) VALUES(?)";
      // Parsing from ISO 8610 format String
      QueryParameterValue intervalParameter =
          QueryParameterValue.interval("P125Y7M-19DT0H24M12.000006S");
      QueryJobConfiguration dmlQueryJobConfiguration =
          QueryJobConfiguration.newBuilder(dml)
              .setDefaultDataset(DatasetId.of(DATASET))
              .setUseLegacySql(false)
              .addPositionalParameter(intervalParameter)
              .build();
      bigquery.query(dmlQueryJobConfiguration);
      Page<FieldValueList> rows = bigquery.listTableData(tableId);
      assertEquals(3, Iterables.size(rows.getValues()));

      // Parsing from threeten-extra PeriodDuration
      QueryParameterValue intervalParameter1 =
          QueryParameterValue.interval(
              PeriodDuration.of(Period.of(1, 2, 25), java.time.Duration.ofHours(8)));
      QueryJobConfiguration dmlQueryJobConfiguration1 =
          QueryJobConfiguration.newBuilder(dml)
              .setDefaultDataset(DatasetId.of(DATASET))
              .setUseLegacySql(false)
              .addPositionalParameter(intervalParameter1)
              .build();
      bigquery.query(dmlQueryJobConfiguration1);
      Page<FieldValueList> rows1 = bigquery.listTableData(tableId);
      assertEquals(4, Iterables.size(rows1.getValues()));

      // Query the Interval column with Interval positional query parameter
      String sql = "SELECT intervalField FROM " + tableId.getTable() + " WHERE intervalField = ? ";
      QueryParameterValue intervalParameter2 =
          QueryParameterValue.interval("P125Y7M-19DT0H24M12.000006S");
      QueryJobConfiguration queryJobConfiguration =
          QueryJobConfiguration.newBuilder(sql)
              .setDefaultDataset(DatasetId.of(DATASET))
              .setUseLegacySql(false)
              .addPositionalParameter(intervalParameter2)
              .build();
      TableResult result = bigquery.query(queryJobConfiguration);
      assertNotNull(result.getJobId());
      PeriodDuration periodDuration =
          PeriodDuration.of(Period.of(125, 7, -19), java.time.Duration.parse("PT24M12.000006S"));
      for (FieldValueList values : result.iterateAll()) {
        assertEquals("125-7 -19 0:24:12.000006", values.get(0).getValue());
        assertEquals(periodDuration, values.get(0).getPeriodDuration());
      }
    } finally {
      assertTrue(bigquery.delete(tableId));
    }
  }

  @Test
  void testRangeType() throws InterruptedException {
    String tableName = "test_range_type_table";
    TableId tableId = TableId.of(DATASET, tableName);

    StandardTableDefinition standardTableDefinition = StandardTableDefinition.of(RANGE_SCHEMA);
    try {
      // Create a table with a RANGE columns and verify the result.
      Table createdTable = bigquery.create(TableInfo.of(tableId, standardTableDefinition));
      assertNotNull(createdTable);

      Table remoteTable = bigquery.getTable(DATASET, tableName);
      Schema remoteSchema = remoteTable.<StandardTableDefinition>getDefinition().getSchema();
      assertEquals(RANGE_SCHEMA, remoteSchema);

      // Insert range values to the table.
      InsertAllRequest.Builder request = InsertAllRequest.newBuilder(tableId);
      for (String name : RANGE_TEST_VALUES_DATES.keySet()) {
        ImmutableMap.Builder<String, Object> builder = ImmutableMap.builder();
        builder.put("name", name);
        builder.put("date", RANGE_TEST_VALUES_DATES.get(name).getValues());
        builder.put("datetime", RANGE_TEST_VALUES_DATETIME.get(name).getValues());
        builder.put("timestamp", RANGE_TEST_VALUES_TIMESTAMP.get(name).getValues());
        request.addRow(builder.build());
      }
      bigquery.insertAll(request.build());

      // Test listTableData
      TableResult result = bigquery.listTableData(DATASET, tableName, RANGE_SCHEMA);
      assertEquals(RANGE_TEST_VALUES_DATES.size(), Iterables.size(result.getValues()));
      for (FieldValueList values : result.iterateAll()) {
        String name = values.get("name").getStringValue();
        assertEquals(RANGE_TEST_VALUES_DATES.get(name), values.get("date").getRangeValue());
        assertEquals(RANGE_TEST_VALUES_DATETIME.get(name), values.get("datetime").getRangeValue());
        assertEquals(
            RANGE_TEST_VALUES_EXPECTED_TIMESTAMP.get(name),
            values.get("timestamp").getRangeValue());
      }

      // Test Query Parameter by selecting for the bounded Range entry only.
      String query =
          String.format(
              "SELECT name, date, datetime, timestamp\n"
                  + "FROM %s.%s\n"
                  + "WHERE date = @dateParam\n"
                  + "AND datetime = @datetimeParam\n"
                  + "AND timestamp = @timestampParam",
              DATASET, tableName);

      QueryJobConfiguration config =
          QueryJobConfiguration.newBuilder(query)
              .setDefaultDataset(DatasetId.of(DATASET))
              .addNamedParameter(
                  "dateParam", QueryParameterValue.range(RANGE_TEST_VALUES_DATES.get("bounded")))
              .addNamedParameter(
                  "datetimeParam",
                  QueryParameterValue.range(RANGE_TEST_VALUES_DATETIME.get("bounded")))
              .addNamedParameter(
                  "timestampParam",
                  QueryParameterValue.range(RANGE_TEST_VALUES_TIMESTAMP.get("bounded")))
              .build();
      result = bigquery.query(config);

      assertEquals(1, Iterables.size(result.getValues()));
      for (FieldValueList values : result.iterateAll()) {
        String name = values.get("name").getStringValue();
        assertEquals(RANGE_TEST_VALUES_DATES.get(name), values.get("date").getRangeValue());
        assertEquals(RANGE_TEST_VALUES_DATETIME.get(name), values.get("datetime").getRangeValue());
        assertEquals(
            RANGE_TEST_VALUES_EXPECTED_TIMESTAMP.get(name),
            values.get("timestamp").getRangeValue());
      }
    } finally {
      assertTrue(bigquery.delete(tableId));
    }
  }

  @Test
  void testCreateTableWithConstraints() {
    String tableName = "test_create_table_with_constraints";
    TableId tableId = TableId.of(DATASET, tableName);
    Field stringFieldWithConstraint =
        Field.newBuilder("stringFieldWithConstraint", StandardSQLTypeName.STRING)
            .setMode(Field.Mode.NULLABLE)
            .setDescription("field has a constraint")
            .setMaxLength(10L)
            .build();
    Field byteFieldWithConstraint =
        Field.newBuilder("byteFieldWithConstraint", StandardSQLTypeName.BYTES)
            .setMode(Field.Mode.NULLABLE)
            .setDescription("field has a constraint")
            .setMaxLength(150L)
            .build();
    Field numericFieldWithConstraint =
        Field.newBuilder("numericFieldWithConstraint", StandardSQLTypeName.NUMERIC)
            .setMode(Field.Mode.NULLABLE)
            .setDescription("field has a constraint")
            .setPrecision(20L)
            .build();
    Field bigNumericFieldWithConstraint =
        Field.newBuilder("bigNumericFieldWithConstraint", StandardSQLTypeName.BIGNUMERIC)
            .setMode(Field.Mode.NULLABLE)
            .setDescription("field has a constraint")
            .setPrecision(30L)
            .setScale(5L)
            .build();
    Schema schema =
        Schema.of(
            stringFieldWithConstraint,
            byteFieldWithConstraint,
            numericFieldWithConstraint,
            bigNumericFieldWithConstraint);
    StandardTableDefinition tableDefinition =
        StandardTableDefinition.newBuilder().setSchema(schema).build();
    Table createdTable = bigquery.create(TableInfo.of(tableId, tableDefinition));
    assertNotNull(createdTable);
    Table remoteTable = bigquery.getTable(DATASET, tableName);
    assertEquals(schema, remoteTable.<StandardTableDefinition>getDefinition().getSchema());
    bigquery.delete(tableId);
  }

  @Test
  void testCreateDatasetWithSpecifiedStorageBillingModel() {
    String billingModelDataset = RemoteBigQueryHelper.generateDatasetName();
    DatasetInfo info =
        DatasetInfo.newBuilder(billingModelDataset)
            .setDescription(DESCRIPTION)
            .setStorageBillingModel(STORAGE_BILLING_MODEL)
            .setLabels(LABELS)
            .build();
    bigquery.create(info);

    Dataset dataset = bigquery.getDataset(DatasetId.of(billingModelDataset));
    assertEquals(STORAGE_BILLING_MODEL, dataset.getStorageBillingModel());

    RemoteBigQueryHelper.forceDelete(bigquery, billingModelDataset);
  }

  @Test
  void testCreateDatasetWithSpecificMaxTimeTravelHours() {
    String timeTravelDataset = RemoteBigQueryHelper.generateDatasetName();
    DatasetInfo info =
        DatasetInfo.newBuilder(timeTravelDataset)
            .setDescription(DESCRIPTION)
            .setMaxTimeTravelHours(MAX_TIME_TRAVEL_HOURS)
            .setLabels(LABELS)
            .build();
    bigquery.create(info);

    Dataset dataset = bigquery.getDataset(DatasetId.of(timeTravelDataset));
    assertEquals(MAX_TIME_TRAVEL_HOURS, dataset.getMaxTimeTravelHours());

    RemoteBigQueryHelper.forceDelete(bigquery, timeTravelDataset);
  }

  @Test
  void testCreateDatasetWithDefaultMaxTimeTravelHours() {
    String timeTravelDataset = RemoteBigQueryHelper.generateDatasetName();
    DatasetInfo info =
        DatasetInfo.newBuilder(timeTravelDataset)
            .setDescription(DESCRIPTION)
            .setLabels(LABELS)
            .build();
    bigquery.create(info);

    Dataset dataset = bigquery.getDataset(DatasetId.of(timeTravelDataset));
    // In the backend, BigQuery sets the default Time Travel Window to be 168 hours (7 days).
    assertEquals(MAX_TIME_TRAVEL_HOURS_DEFAULT, dataset.getMaxTimeTravelHours());

    RemoteBigQueryHelper.forceDelete(bigquery, timeTravelDataset);
  }

  @Test
  void testCreateDatasetWithDefaultCollation() {
    String collationDataset = RemoteBigQueryHelper.generateDatasetName();
    DatasetInfo info =
        DatasetInfo.newBuilder(collationDataset)
            .setDescription(DESCRIPTION)
            .setDefaultCollation("und:ci")
            .setLabels(LABELS)
            .build();
    bigquery.create(info);

    Dataset dataset = bigquery.getDataset(DatasetId.of(collationDataset));
    assertEquals("und:ci", dataset.getDefaultCollation());

    RemoteBigQueryHelper.forceDelete(bigquery, collationDataset);
  }

  @Test
  void testCreateDatasetWithAccessPolicyVersion() throws IOException {
    String accessPolicyDataset = RemoteBigQueryHelper.generateDatasetName();
    ServiceAccountCredentials credentials =
        (ServiceAccountCredentials) GoogleCredentials.getApplicationDefault();
    User user = new User(credentials.getClientEmail());
    Acl.Role role = Acl.Role.OWNER;
    Acl.Expr condition =
        new Expr(
            "request.time > timestamp('2024-01-01T00:00:00Z')",
            "test condition",
            "requests after the year 2024",
            "location");
    Acl acl = Acl.of(user, role, condition);
    DatasetInfo info =
        DatasetInfo.newBuilder(accessPolicyDataset)
            .setDescription(DESCRIPTION)
            .setLabels(LABELS)
            .setAcl(ImmutableList.of(acl))
            .build();
    DatasetOption datasetOption = DatasetOption.accessPolicyVersion(3);
    Dataset dataset = bigquery.create(info, datasetOption);
    assertNotNull(dataset);
    assertEquals(DESCRIPTION, dataset.getDescription());

    Acl remoteAclWithCond = null;
    for (Acl remoteAcl : dataset.getAcl()) {
      if (remoteAcl.getCondition() != null) {
        remoteAclWithCond = remoteAcl;
      }
    }
    assertNotNull(remoteAclWithCond);
    assertEquals(remoteAclWithCond.getCondition(), condition);

    RemoteBigQueryHelper.forceDelete(bigquery, accessPolicyDataset);
  }

  @Test
  void testCreateDatasetWithInvalidAccessPolicyVersion() throws IOException {
    String accessPolicyDataset = RemoteBigQueryHelper.generateDatasetName();
    ServiceAccountCredentials credentials =
        (ServiceAccountCredentials) GoogleCredentials.getApplicationDefault();
    User user = new User(credentials.getClientEmail());
    Acl.Role role = Acl.Role.READER;
    Acl.Expr condition =
        new Expr(
            "request.time > timestamp('2024-01-01T00:00:00Z')",
            "test condition",
            "requests after the year 2024",
            "location");
    Acl acl = Acl.of(user, role, condition);
    DatasetInfo info =
        DatasetInfo.newBuilder(accessPolicyDataset)
            .setDescription(DESCRIPTION)
            .setLabels(LABELS)
            .setAcl(ImmutableList.of(acl))
            .build();
    DatasetOption datasetOption = DatasetOption.accessPolicyVersion(4);
    assertThrows(BigQueryException.class, () -> bigquery.create(info, datasetOption));

    RemoteBigQueryHelper.forceDelete(bigquery, accessPolicyDataset);
  }

  @Test
  void testCreateTableWithDefaultCollation() {
    String tableName = "test_create_table_with_default_collation";
    TableId tableId = TableId.of(DATASET, tableName);
    Field stringFieldWithoutCollation =
        Field.newBuilder("stringFieldWithoutDefaultCollation", StandardSQLTypeName.STRING)
            .setMode(Field.Mode.NULLABLE)
            .setDescription("String field")
            .setMaxLength(150L)
            .build();

    Schema schema = Schema.of(stringFieldWithoutCollation);
    StandardTableDefinition tableDefinition =
        StandardTableDefinition.newBuilder().setSchema(schema).build();
    TableInfo tableInfo =
        TableInfo.newBuilder(tableId, tableDefinition).setDefaultCollation("und:ci").build();

    // Create table with default collation but fields do not have collation.
    Table createdTable = bigquery.create(tableInfo);
    assertNotNull(createdTable);

    // Fetch the created table and its metadata
    // to verify default collation is assigned to fields
    Table remoteTable = bigquery.getTable(DATASET, tableName);
    Schema remoteSchema = remoteTable.<StandardTableDefinition>getDefinition().getSchema();
    // Schema should not be equal because default collation has been added to the fields.
    assertNotEquals(schema, remoteSchema);
    assertEquals("und:ci", remoteTable.getDefaultCollation());
    FieldList fieldList = remoteSchema.getFields();
    for (Field field : fieldList) {
      if (field.getName().equals("stringFieldWithoutDefaultCollation")) {
        assertEquals("und:ci", field.getCollation());
      }
    }

    bigquery.delete(tableId);
  }

  @Test
  void testCreateFieldWithDefaultCollation() {
    String tableName = "test_create_field_with_default_collation";
    TableId tableId = TableId.of(DATASET, tableName);
    Field stringFieldWithCollation =
        Field.newBuilder("stringFieldWithDefaultCollation", StandardSQLTypeName.STRING)
            .setMode(Field.Mode.NULLABLE)
            .setDescription("String field")
            .setCollation("und:ci")
            .setMaxLength(150L)
            .build();

    Schema schema = Schema.of(stringFieldWithCollation);
    StandardTableDefinition tableDefinition =
        StandardTableDefinition.newBuilder().setSchema(schema).build();
    TableInfo tableInfo = TableInfo.newBuilder(tableId, tableDefinition).build();

    // Create table with not default collation and fields that have collation
    Table createdTable = bigquery.create(tableInfo);
    assertNotNull(createdTable);

    // Fetch the created table and its metadata
    // to verify collation is assigned to fields
    Table remoteTable = bigquery.getTable(DATASET, tableName);
    Schema remoteSchema = remoteTable.<StandardTableDefinition>getDefinition().getSchema();
    // Schema should be equal because collation has been added to the fields.
    assertEquals(schema, remoteSchema);
    assertNull(remoteTable.getDefaultCollation());
    FieldList fieldList = remoteSchema.getFields();
    for (Field field : fieldList) {
      if (field.getName().equals("stringFieldWithoutDefaultCollation")) {
        assertEquals("und:ci", field.getCollation());
      }
    }
    bigquery.delete(tableId);
  }

  @Test
  void testCreateTableWithDefaultValueExpression() {
    String tableName = "test_create_table_with_default_value_expression";
    TableId tableId = TableId.of(DATASET, tableName);
    Field stringFieldWithDefaultValueExpression =
        Field.newBuilder("stringFieldWithDefaultValueExpression", StandardSQLTypeName.STRING)
            .setMode(Field.Mode.NULLABLE)
            .setDescription("String field with default value expression")
            .setDefaultValueExpression("'FOO'")
            .setMaxLength(150L)
            .build();
    Field timestampFieldWithDefaultValueExpression =
        Field.newBuilder("timestampFieldWithDefaultValueExpression", StandardSQLTypeName.TIMESTAMP)
            .setMode(Field.Mode.NULLABLE)
            .setDescription("Timestamp field with default value expression")
            .setDefaultValueExpression("CURRENT_TIMESTAMP")
            .build();
    Schema schema =
        Schema.of(stringFieldWithDefaultValueExpression, timestampFieldWithDefaultValueExpression);
    StandardTableDefinition tableDefinition =
        StandardTableDefinition.newBuilder().setSchema(schema).build();

    // Create table with fields that have default value expression
    Table createdTable = bigquery.create(TableInfo.of(tableId, tableDefinition));
    assertNotNull(createdTable);

    // Fetch the created table and its metadata
    // to verify default value expression is assigned to fields
    Table remoteTable = bigquery.getTable(DATASET, tableName);
    Schema remoteSchema = remoteTable.<StandardTableDefinition>getDefinition().getSchema();
    assertEquals(schema, remoteSchema);
    FieldList fieldList = remoteSchema.getFields();
    for (Field field : fieldList) {
      if (field.getName().equals("timestampFieldWithDefaultValueExpression")) {
        assertEquals("CURRENT_TIMESTAMP", field.getDefaultValueExpression());
      }
      if (field.getName().equals("stringFieldWithDefaultValueExpression")) {
        assertEquals("'FOO'", field.getDefaultValueExpression());
      }
    }

    // Insert value into the created table
    // to verify default values are inserted when value is missing
    String rowId1 = "rowId1";
    String rowId2 = "rowId2";
    List<RowToInsert> rows = new ArrayList<>();
    Map<String, Object> row1 = new HashMap<>();
    row1.put("timestampFieldWithDefaultValueExpression", "2022-08-22 00:45:12 UTC");
    Map<String, Object> row2 = new HashMap<>();
    row2.put("timestampFieldWithDefaultValueExpression", "2022-08-23 00:44:33 UTC");
    rows.add(RowToInsert.of(rowId1, row1));
    rows.add(RowToInsert.of(rowId2, row2));
    InsertAllResponse response1 = remoteTable.insert(rows);

    TableResult tableData = bigquery.listTableData(DATASET, tableName, schema);
    String insertedField = "stringFieldWithDefaultValueExpression";
    for (FieldValueList row : tableData.iterateAll()) {
      assertEquals("FOO", row.get(insertedField).getValue());
    }
    bigquery.delete(tableId);
  }

  @Test
  void testCreateAndGetTable() {
    String tableName = "test_create_and_get_table";
    TableId tableId = TableId.of(DATASET, tableName);
    TimePartitioning partitioning = TimePartitioning.of(Type.DAY);
    Clustering clustering =
        Clustering.newBuilder().setFields(ImmutableList.of(STRING_FIELD_SCHEMA.getName())).build();
    StandardTableDefinition tableDefinition =
        StandardTableDefinition.newBuilder()
            .setSchema(TABLE_SCHEMA)
            .setTimePartitioning(partitioning)
            .setClustering(clustering)
            .build();
    Table createdTable = bigquery.create(TableInfo.of(tableId, tableDefinition));
    assertNotNull(createdTable);
    assertEquals(DATASET, createdTable.getTableId().getDataset());
    assertEquals(tableName, createdTable.getTableId().getTable());
    Table remoteTable = bigquery.getTable(DATASET, tableName);
    assertNotNull(remoteTable);
    assertTrue(remoteTable.getDefinition() instanceof StandardTableDefinition);
    assertEquals(createdTable.getTableId(), remoteTable.getTableId());
    assertEquals(TableDefinition.Type.TABLE, remoteTable.getDefinition().getType());
    assertEquals(TABLE_SCHEMA, remoteTable.getDefinition().getSchema());
    assertNotNull(remoteTable.getCreationTime());
    assertNotNull(remoteTable.getLastModifiedTime());
    assertNotNull(remoteTable.<StandardTableDefinition>getDefinition().getNumBytes());
    assertNotNull(remoteTable.<StandardTableDefinition>getDefinition().getNumLongTermBytes());
    assertNotNull(remoteTable.<StandardTableDefinition>getDefinition().getNumTotalLogicalBytes());
    assertNotNull(remoteTable.<StandardTableDefinition>getDefinition().getNumActiveLogicalBytes());
    assertNotNull(
        remoteTable.<StandardTableDefinition>getDefinition().getNumLongTermLogicalBytes());
    assertNotNull(remoteTable.<StandardTableDefinition>getDefinition().getNumRows());
    assertEquals(
        partitioning, remoteTable.<StandardTableDefinition>getDefinition().getTimePartitioning());
    assertEquals(clustering, remoteTable.<StandardTableDefinition>getDefinition().getClustering());
    assertTrue(remoteTable.delete());
  }

  @Test
  void testCreateAndListTable() {
    String tableName = "test_create_and_list_table";
    TableId tableId = TableId.of(DATASET, tableName);
    TimePartitioning partitioning = TimePartitioning.of(Type.DAY);
    Clustering clustering =
        Clustering.newBuilder().setFields(ImmutableList.of(STRING_FIELD_SCHEMA.getName())).build();
    StandardTableDefinition tableDefinition =
        StandardTableDefinition.newBuilder()
            .setSchema(TABLE_SCHEMA)
            .setTimePartitioning(partitioning)
            .setClustering(clustering)
            .build();
    Table createdTable = bigquery.create(TableInfo.of(tableId, tableDefinition));
    assertNotNull(createdTable);
    assertEquals(DATASET, createdTable.getTableId().getDataset());
    assertEquals(tableName, createdTable.getTableId().getTable());

    Page<Table> tables = bigquery.listTables(DATASET);
    boolean found = false;
    Iterator<Table> tableIterator = tables.getValues().iterator();
    // Find createdTable and validate the table definition.
    while (tableIterator.hasNext() && !found) {
      Table table = tableIterator.next();
      if (table.getTableId().equals(createdTable.getTableId())) {
        StandardTableDefinition definition = table.getDefinition();
        assertThat(definition.getClustering()).isNotNull();
        assertThat(definition.getTimePartitioning()).isNotNull();
        found = true;
      }
    }
    assertTrue(found);
    assertTrue(createdTable.delete());
  }

  @Test
  void testCreateAndGetTableWithBasicTableMetadataView() {
    String tableName = "test_create_and_get_table_with_basic_metadata_view";
    TableId tableId = TableId.of(DATASET, tableName);
    TimePartitioning partitioning = TimePartitioning.of(Type.DAY);
    Clustering clustering =
        Clustering.newBuilder().setFields(ImmutableList.of(STRING_FIELD_SCHEMA.getName())).build();
    StandardTableDefinition tableDefinition =
        StandardTableDefinition.newBuilder()
            .setSchema(TABLE_SCHEMA)
            .setTimePartitioning(partitioning)
            .setClustering(clustering)
            .build();
    Table createdTable = bigquery.create(TableInfo.of(tableId, tableDefinition));
    assertNotNull(createdTable);
    assertEquals(DATASET, createdTable.getTableId().getDataset());
    assertEquals(tableName, createdTable.getTableId().getTable());
    TableOption tableOption = BigQuery.TableOption.tableMetadataView(TableMetadataView.BASIC);
    Table remoteTable = bigquery.getTable(DATASET, tableName, tableOption);
    assertNotNull(remoteTable);
    assertTrue(remoteTable.getDefinition() instanceof StandardTableDefinition);
    assertEquals(createdTable.getTableId(), remoteTable.getTableId());
    assertEquals(TableDefinition.Type.TABLE, remoteTable.getDefinition().getType());
    assertEquals(TABLE_SCHEMA, remoteTable.getDefinition().getSchema());
    // Next four values are considered transient fields that should not be calculated
    assertNull(remoteTable.getLastModifiedTime());
    assertNull(remoteTable.<StandardTableDefinition>getDefinition().getNumBytes());
    assertNull(remoteTable.<StandardTableDefinition>getDefinition().getNumLongTermBytes());
    assertNull(remoteTable.<StandardTableDefinition>getDefinition().getNumRows());
    assertTrue(remoteTable.delete());
  }

  @Test
  void testCreateAndGetTableWithFullTableMetadataView() {
    String tableName = "test_create_and_get_table_with_full_metadata_view";
    TableId tableId = TableId.of(DATASET, tableName);
    TimePartitioning partitioning = TimePartitioning.of(Type.DAY);
    Clustering clustering =
        Clustering.newBuilder().setFields(ImmutableList.of(STRING_FIELD_SCHEMA.getName())).build();
    StandardTableDefinition tableDefinition =
        StandardTableDefinition.newBuilder()
            .setSchema(TABLE_SCHEMA)
            .setTimePartitioning(partitioning)
            .setClustering(clustering)
            .build();
    Table createdTable = bigquery.create(TableInfo.of(tableId, tableDefinition));
    assertNotNull(createdTable);
    assertEquals(DATASET, createdTable.getTableId().getDataset());
    assertEquals(tableName, createdTable.getTableId().getTable());
    TableOption tableOption = BigQuery.TableOption.tableMetadataView(TableMetadataView.FULL);
    Table remoteTable = bigquery.getTable(DATASET, tableName, tableOption);
    assertNotNull(remoteTable);
    assertTrue(remoteTable.getDefinition() instanceof StandardTableDefinition);
    assertEquals(createdTable.getTableId(), remoteTable.getTableId());
    assertEquals(TableDefinition.Type.TABLE, remoteTable.getDefinition().getType());
    assertEquals(TABLE_SCHEMA, remoteTable.getDefinition().getSchema());
    assertNotNull(remoteTable.getLastModifiedTime());
    assertNotNull(remoteTable.<StandardTableDefinition>getDefinition().getNumBytes());
    assertNotNull(remoteTable.<StandardTableDefinition>getDefinition().getNumLongTermBytes());
    assertNotNull(remoteTable.<StandardTableDefinition>getDefinition().getNumRows());
    assertTrue(remoteTable.delete());
  }

  @Test
  void testCreateAndGetTableWithStorageStatsTableMetadataView() {
    String tableName = "test_create_and_get_table_with_storage_stats_metadata_view";
    TableId tableId = TableId.of(DATASET, tableName);
    TimePartitioning partitioning = TimePartitioning.of(Type.DAY);
    Clustering clustering =
        Clustering.newBuilder().setFields(ImmutableList.of(STRING_FIELD_SCHEMA.getName())).build();
    StandardTableDefinition tableDefinition =
        StandardTableDefinition.newBuilder()
            .setSchema(TABLE_SCHEMA)
            .setTimePartitioning(partitioning)
            .setClustering(clustering)
            .build();
    Table createdTable = bigquery.create(TableInfo.of(tableId, tableDefinition));
    assertNotNull(createdTable);
    assertEquals(DATASET, createdTable.getTableId().getDataset());
    assertEquals(tableName, createdTable.getTableId().getTable());
    TableOption tableOption =
        BigQuery.TableOption.tableMetadataView(TableMetadataView.STORAGE_STATS);
    Table remoteTable = bigquery.getTable(DATASET, tableName, tableOption);
    assertNotNull(remoteTable);
    assertTrue(remoteTable.getDefinition() instanceof StandardTableDefinition);
    assertEquals(createdTable.getTableId(), remoteTable.getTableId());
    assertEquals(TableDefinition.Type.TABLE, remoteTable.getDefinition().getType());
    assertEquals(TABLE_SCHEMA, remoteTable.getDefinition().getSchema());
    assertNotNull(remoteTable.getLastModifiedTime());
    assertNotNull(remoteTable.<StandardTableDefinition>getDefinition().getNumBytes());
    assertNotNull(remoteTable.<StandardTableDefinition>getDefinition().getNumLongTermBytes());
    assertNotNull(remoteTable.<StandardTableDefinition>getDefinition().getNumRows());
    assertTrue(remoteTable.delete());
  }

  @Test
  void testCreateAndGetTableWithUnspecifiedTableMetadataView() {
    String tableName = "test_create_and_get_table_with_unspecified_metadata_view";
    TableId tableId = TableId.of(DATASET, tableName);
    TimePartitioning partitioning = TimePartitioning.of(Type.DAY);
    Clustering clustering =
        Clustering.newBuilder().setFields(ImmutableList.of(STRING_FIELD_SCHEMA.getName())).build();
    StandardTableDefinition tableDefinition =
        StandardTableDefinition.newBuilder()
            .setSchema(TABLE_SCHEMA)
            .setTimePartitioning(partitioning)
            .setClustering(clustering)
            .build();
    Table createdTable = bigquery.create(TableInfo.of(tableId, tableDefinition));
    assertNotNull(createdTable);
    assertEquals(DATASET, createdTable.getTableId().getDataset());
    assertEquals(tableName, createdTable.getTableId().getTable());
    TableOption tableOption =
        BigQuery.TableOption.tableMetadataView(TableMetadataView.TABLE_METADATA_VIEW_UNSPECIFIED);
    Table remoteTable = bigquery.getTable(DATASET, tableName, tableOption);
    assertNotNull(remoteTable);
    assertTrue(remoteTable.getDefinition() instanceof StandardTableDefinition);
    assertEquals(createdTable.getTableId(), remoteTable.getTableId());
    assertEquals(TableDefinition.Type.TABLE, remoteTable.getDefinition().getType());
    assertEquals(TABLE_SCHEMA, remoteTable.getDefinition().getSchema());
    assertNotNull(remoteTable.getLastModifiedTime());
    assertNotNull(remoteTable.<StandardTableDefinition>getDefinition().getNumBytes());
    assertNotNull(remoteTable.<StandardTableDefinition>getDefinition().getNumLongTermBytes());
    assertNotNull(remoteTable.<StandardTableDefinition>getDefinition().getNumRows());
    assertTrue(remoteTable.delete());
  }

  @Test
  void testCreateAndGetTableWithSelectedField() {
    String tableName = "test_create_and_get_selected_fields_table";
    TableId tableId = TableId.of(DATASET, tableName);
    StandardTableDefinition tableDefinition = StandardTableDefinition.of(TABLE_SCHEMA);
    Table createdTable =
        bigquery.create(
            TableInfo.newBuilder(tableId, tableDefinition)
                .setLabels(Collections.singletonMap("a", "b"))
                .build());
    assertNotNull(createdTable);
    assertEquals(DATASET, createdTable.getTableId().getDataset());
    assertEquals(tableName, createdTable.getTableId().getTable());
    Table remoteTable =
        bigquery.getTable(
            DATASET, tableName, TableOption.fields(TableField.CREATION_TIME, TableField.LABELS));
    assertNotNull(remoteTable);
    assertTrue(remoteTable.getDefinition() instanceof StandardTableDefinition);
    assertEquals(createdTable.getTableId(), remoteTable.getTableId());
    assertEquals(TableDefinition.Type.TABLE, remoteTable.getDefinition().getType());
    assertThat(remoteTable.getLabels()).containsExactly("a", "b");
    assertNotNull(remoteTable.getCreationTime());
    assertNull(remoteTable.getDefinition().getSchema());
    assertNull(remoteTable.getLastModifiedTime());
    assertNull(remoteTable.<StandardTableDefinition>getDefinition().getNumBytes());
    assertNull(remoteTable.<StandardTableDefinition>getDefinition().getNumLongTermBytes());
    assertNull(
        remoteTable.<StandardTableDefinition>getDefinition().getNumTimeTravelPhysicalBytes());
    assertNull(remoteTable.<StandardTableDefinition>getDefinition().getNumTotalLogicalBytes());
    assertNull(remoteTable.<StandardTableDefinition>getDefinition().getNumActiveLogicalBytes());
    assertNull(remoteTable.<StandardTableDefinition>getDefinition().getNumLongTermLogicalBytes());
    assertNull(remoteTable.<StandardTableDefinition>getDefinition().getNumTotalPhysicalBytes());
    assertNull(remoteTable.<StandardTableDefinition>getDefinition().getNumActivePhysicalBytes());
    assertNull(remoteTable.<StandardTableDefinition>getDefinition().getNumLongTermPhysicalBytes());
    assertNull(remoteTable.<StandardTableDefinition>getDefinition().getNumRows());
    assertNull(remoteTable.<StandardTableDefinition>getDefinition().getTimePartitioning());
    assertNull(remoteTable.<StandardTableDefinition>getDefinition().getClustering());
    assertTrue(remoteTable.delete());
  }

  @Test
  void testCreateExternalTable() throws InterruptedException {
    String tableName = "test_create_external_table";
    TableId tableId = TableId.of(DATASET, tableName);

    ExternalTableDefinition externalTableDefinition =
        ExternalTableDefinition.of(
                "gs://" + BUCKET + "/" + JSON_LOAD_FILE, TABLE_SCHEMA, FormatOptions.json())
            .toBuilder()
            .setMaxStaleness("INTERVAL 15 MINUTE")
            .build();
    TableInfo tableInfo = TableInfo.of(tableId, externalTableDefinition);
    Table createdTable = bigquery.create(tableInfo);
    assertNotNull(createdTable);
    assertEquals(DATASET, createdTable.getTableId().getDataset());
    assertEquals(tableName, createdTable.getTableId().getTable());
    Table remoteTable = bigquery.getTable(DATASET, tableName);
    assertNotNull(remoteTable);
    assertTrue(remoteTable.getDefinition() instanceof ExternalTableDefinition);
    assertEquals(createdTable.getTableId(), remoteTable.getTableId());
    assertEquals(TABLE_SCHEMA, remoteTable.getDefinition().getSchema());
    QueryJobConfiguration config =
        QueryJobConfiguration.newBuilder(
                "SELECT TimestampField, StringField, IntegerArrayField, BooleanField FROM "
                    + DATASET
                    + "."
                    + tableName)
            .setDefaultDataset(DatasetId.of(DATASET))
            .setUseLegacySql(true)
            .build();
    TableResult result = bigquery.query(config);
    long integerValue = 0;
    int rowCount = 0;
    for (FieldValueList row : result.getValues()) {
      FieldValue timestampCell = row.get(0);
      assertEquals(timestampCell, row.get("TimestampField"));
      FieldValue stringCell = row.get(1);
      assertEquals(stringCell, row.get("StringField"));
      FieldValue integerCell = row.get(2);
      assertEquals(integerCell, row.get("IntegerArrayField"));
      FieldValue booleanCell = row.get(3);
      assertEquals(booleanCell, row.get("BooleanField"));

      assertEquals(FieldValue.Attribute.PRIMITIVE, timestampCell.getAttribute());
      assertEquals(FieldValue.Attribute.PRIMITIVE, stringCell.getAttribute());
      assertEquals(FieldValue.Attribute.PRIMITIVE, integerCell.getAttribute());
      assertEquals(FieldValue.Attribute.PRIMITIVE, booleanCell.getAttribute());
      assertEquals(1408452095220000L, timestampCell.getTimestampValue());
      assertEquals("stringValue", stringCell.getStringValue());
      assertEquals(integerValue, integerCell.getLongValue());
      assertFalse(booleanCell.getBooleanValue());
      integerValue = ~integerValue & 0x1;
      rowCount++;
    }
    assertEquals(4, rowCount);
    assertTrue(remoteTable.delete());
  }

  @Test
  void testSetPermExternalTableSchema() {
    String tempDataset = "extconnset_" + UUID.randomUUID().toString().replace("-", "_");
    globalBigQuery.create(DatasetInfo.newBuilder(tempDataset).setLocation("US").build());
    try {
      String tableName = "test_create_external_table_perm";
      TableId tableId = TableId.of(tempDataset, tableName);
      ExternalTableDefinition externalTableDefinition =
          ExternalTableDefinition.newBuilder(
                  "gs://" + BUCKET + "/" + JSON_LOAD_FILE, FormatOptions.json())
              .setSchema(TABLE_SCHEMA)
              .setConnectionId(
                  "projects/java-docs-samples-testing/locations/us/connections/DEVREL_TEST_CONNECTION")
              .build();
      TableInfo tableInfo = TableInfo.of(tableId, externalTableDefinition);
      Table createdTable = globalBigQuery.create(tableInfo);

      assertNotNull(createdTable);
      assertEquals(tempDataset, createdTable.getTableId().getDataset());
      assertEquals(tableName, createdTable.getTableId().getTable());
      Table remoteTable = globalBigQuery.getTable(tempDataset, tableName);
      assertNotNull(remoteTable);
      assertTrue(remoteTable.delete());
    } finally {
      RemoteBigQueryHelper.forceDelete(globalBigQuery, tempDataset);
    }
  }

  @Test
  void testUpdatePermExternableTableWithAutodetectSchemaUpdatesSchema() {
    String tableName = "test_create_external_table_perm_with_auto_detect";
    TableId tableId = TableId.of(DATASET, tableName);
    Schema setSchema = Schema.of(TIMESTAMP_FIELD_SCHEMA, STRING_FIELD_SCHEMA);

    ExternalTableDefinition externalTableDefinition =
        ExternalTableDefinition.newBuilder(
                "gs://" + BUCKET + "/" + JSON_LOAD_FILE, FormatOptions.json())
            .setSchema(setSchema)
            .build();
    TableInfo tableInfo = TableInfo.of(tableId, externalTableDefinition);
    Table createdTable = bigquery.create(tableInfo);

    assertNotNull(createdTable);
    assertEquals(DATASET, createdTable.getTableId().getDataset());
    assertEquals(tableName, createdTable.getTableId().getTable());
    Table remoteTable = bigquery.getTable(DATASET, tableName);
    assertNotNull(remoteTable);
    assertEquals(setSchema, remoteTable.getDefinition().getSchema());

    Table updatedTable =
        bigquery.update(
            createdTable.toBuilder()
                .setDefinition(
                    ((ExternalTableDefinition) createdTable.getDefinition())
                        .toBuilder().setSchema(null).setAutodetect(true).build())
                .build(),
            BigQuery.TableOption.autodetectSchema(true));
    // Schema should change.
    assertTrue(!updatedTable.getDefinition().getSchema().equals(setSchema));

    assertTrue(remoteTable.delete());
  }

  @Test
  void testCreateViewTable() throws InterruptedException {
    String tableName = "test_create_view_table";
    TableId tableId = TableId.of(DATASET, tableName);
    ViewDefinition viewDefinition =
        ViewDefinition.newBuilder(
                String.format(
                    "SELECT TimestampField, StringField, BooleanField FROM %s.%s",
                    DATASET, TABLE_ID.getTable()))
            .setUseLegacySql(true)
            .build();
    TableInfo tableInfo = TableInfo.of(tableId, viewDefinition);
    Table createdTable = bigquery.create(tableInfo);
    assertNotNull(createdTable);
    assertEquals(DATASET, createdTable.getTableId().getDataset());
    assertEquals(tableName, createdTable.getTableId().getTable());
    Table remoteTable = bigquery.getTable(DATASET, tableName);
    assertNotNull(remoteTable);
    assertEquals(createdTable.getTableId(), remoteTable.getTableId());
    assertTrue(remoteTable.getDefinition() instanceof ViewDefinition);
    assertEquals(VIEW_SCHEMA, remoteTable.getDefinition().getSchema());
    QueryJobConfiguration config =
        QueryJobConfiguration.newBuilder("SELECT * FROM " + tableName)
            .setDefaultDataset(DatasetId.of(DATASET))
            .setUseLegacySql(true)
            .build();
    TableResult result = bigquery.query(config);
    assertNotNull(result.getJobId());
    int rowCount = 0;
    for (FieldValueList row : result.getValues()) {
      FieldValue timestampCell = row.get(0);
      assertEquals(timestampCell, row.get("TimestampField"));
      FieldValue stringCell = row.get(1);
      assertEquals(stringCell, row.get("StringField"));
      FieldValue booleanCell = row.get(2);
      assertEquals(booleanCell, row.get("BooleanField"));
      assertEquals(FieldValue.Attribute.PRIMITIVE, timestampCell.getAttribute());
      assertEquals(FieldValue.Attribute.PRIMITIVE, stringCell.getAttribute());
      assertEquals(FieldValue.Attribute.PRIMITIVE, booleanCell.getAttribute());
      assertEquals(1408452095220000L, timestampCell.getTimestampValue());
      assertEquals("stringValue", stringCell.getStringValue());
      assertFalse(booleanCell.getBooleanValue());
      rowCount++;
    }
    assertEquals(2, rowCount);
    assertTrue(remoteTable.delete());
  }

  @Test
  void testCreateMaterializedViewTable() {
    String tableName = "test_materialized_view_table";
    TableId tableId = TableId.of(DATASET, tableName);
    MaterializedViewDefinition viewDefinition =
        MaterializedViewDefinition.newBuilder(
                String.format(
                    "SELECT MAX(TimestampField) AS TimestampField,StringField, MAX(BooleanField) AS"
                        + " BooleanField FROM %s.%s.%s GROUP BY StringField",
                    PROJECT_ID, DATASET, TABLE_ID.getTable()))
            .build();
    TableInfo tableInfo = TableInfo.of(tableId, viewDefinition);
    Table createdTable = bigquery.create(tableInfo);
    assertNotNull(createdTable);
    assertEquals(DATASET, createdTable.getTableId().getDataset());
    assertEquals(tableName, createdTable.getTableId().getTable());
    Table remoteTable = bigquery.getTable(DATASET, tableName);
    assertNotNull(remoteTable);
    assertEquals(createdTable.getTableId(), remoteTable.getTableId());
    assertEquals(createdTable.getTableId(), remoteTable.getTableId());
    assertTrue(remoteTable.getDefinition() instanceof MaterializedViewDefinition);
    assertEquals(VIEW_SCHEMA, remoteTable.getDefinition().getSchema());
    assertTrue(remoteTable.delete());
  }

  @Test
  void testTableIAM() {
    String tableName = "test_iam_table";
    TableId tableId = TableId.of(DATASET, tableName);
    StandardTableDefinition tableDefinition =
        StandardTableDefinition.newBuilder().setSchema(TABLE_SCHEMA).build();

    bigquery.create(TableInfo.of(tableId, tableDefinition));
    try {
      // Check we have some of the expected default permissions as we created the table.
      List<String> checkedPerms =
          ImmutableList.<String>of(
              "bigquery.tables.get", "bigquery.tables.getData", "bigquery.tables.update");
      List<String> grantedPerms = bigquery.testIamPermissions(tableId, checkedPerms);
      assertEquals(checkedPerms, grantedPerms);

      // get and modify policy
      Policy policy = bigquery.getIamPolicy(tableId);
      Policy editedPolicy =
          policy.toBuilder()
              .addIdentity(Role.of("roles/bigquery.dataViewer"), getTestIamIdentity())
              .build();
      Policy updatedPolicy = bigquery.setIamPolicy(tableId, editedPolicy);
      // We should have a different etag, so the policies aren't strictly equal
      assertNotEquals(updatedPolicy, editedPolicy);
      // However, the bindings should be.
      assertEquals(updatedPolicy.getBindingsList(), editedPolicy.getBindingsList());
    } finally {
      bigquery.delete(tableId);
    }
  }

  @Test
  void testListTables() {
    String tableName = "test_list_tables";
    StandardTableDefinition tableDefinition = StandardTableDefinition.of(TABLE_SCHEMA);
    TableInfo tableInfo = TableInfo.of(TableId.of(DATASET, tableName), tableDefinition);
    Table createdTable = bigquery.create(tableInfo);
    assertNotNull(createdTable);
    Page<Table> tables = bigquery.listTables(DATASET);
    boolean found = false;
    Iterator<Table> tableIterator = tables.getValues().iterator();
    while (tableIterator.hasNext() && !found) {
      if (tableIterator.next().getTableId().equals(createdTable.getTableId())) {
        found = true;
      }
    }
    assertTrue(found);
    assertTrue(createdTable.delete());
  }

  @Test
  void testListTablesWithPartitioning() {
    long expirationMs = 86400000L;
    Type partitionType = Type.DAY;
    String tableName = "test_list_tables_partitioning";
    StandardTableDefinition tableDefinition =
        StandardTableDefinition.newBuilder()
            .setSchema(TABLE_SCHEMA)
            .setTimePartitioning(TimePartitioning.of(partitionType, expirationMs))
            .build();
    TableInfo tableInfo = TableInfo.of(TableId.of(DATASET, tableName), tableDefinition);
    Table createdPartitioningTable = bigquery.create(tableInfo);
    assertNotNull(createdPartitioningTable);
    try {
      Page<Table> tables = bigquery.listTables(DATASET);
      boolean found = false;
      for (Table table : tables.getValues()) {
        // Look for the table that matches the newly partitioned table. Other tables in the
        // dataset may not be partitioned or may be partitioned but may not be expiring
        // (e.g. `null` expirationMs).
        if (!table
            .getTableId()
            .getTable()
            .equals(createdPartitioningTable.getTableId().getTable())) {
          continue;
        }

        StandardTableDefinition standardTableDefinition = table.getDefinition();
        TimePartitioning timePartitioning = standardTableDefinition.getTimePartitioning();
        assertNotNull(timePartitioning);
        assertNotNull(timePartitioning.getExpirationMs());
        if (timePartitioning.getType().equals(partitionType)
            && timePartitioning.getExpirationMs().equals(expirationMs)) {
          found = true;
          break;
        }
      }
      assertTrue(found);
    } finally {
      createdPartitioningTable.delete();
    }
  }

  @Test
  void testListTablesWithRangePartitioning() {
    String tableName = "test_list_tables_range_partitioning";
    StandardTableDefinition tableDefinition =
        StandardTableDefinition.newBuilder()
            .setSchema(TABLE_SCHEMA)
            .setRangePartitioning(RANGE_PARTITIONING)
            .build();
    TableInfo tableInfo = TableInfo.of(TableId.of(DATASET, tableName), tableDefinition);
    Table createdRangePartitioningTable = bigquery.create(tableInfo);
    assertNotNull(createdRangePartitioningTable);
    try {
      Page<Table> tables = bigquery.listTables(DATASET);
      boolean found = false;
      for (Table table : tables.getValues()) {
        // Look for the table that matches the newly partitioned table. Other tables in the
        // dataset may not be partitioned and cannot match to them.
        if (!table
            .getTableId()
            .getTable()
            .equals(createdRangePartitioningTable.getTableId().getTable())) {
          continue;
        }

        StandardTableDefinition standardTableDefinition = table.getDefinition();
        RangePartitioning rangePartitioning = standardTableDefinition.getRangePartitioning();
        assertNotNull(rangePartitioning);
        assertEquals(RANGE_PARTITIONING, rangePartitioning);
        assertEquals(RANGE, rangePartitioning.getRange());
        assertEquals("IntegerField", rangePartitioning.getField());
        found = true;
        break;
      }
      assertTrue(found, "Created range partitioned table was not found in the dataset list.");
    } finally {
      createdRangePartitioningTable.delete();
    }
  }

  @Test
  void testListPartitions() throws InterruptedException {
    String tableName = generateRandomName("test_table_partitions_");
    Date date = Date.fromJavaUtilDate(new java.util.Date());
    String partitionDate = date.toString().replaceAll("-", "");
    TableId tableId = TableId.of(DATASET, tableName + "$" + partitionDate);
    String query =
        String.format(
            "CREATE OR REPLACE TABLE  %s.%s ( StringField STRING )"
                + " PARTITION BY DATE(_PARTITIONTIME) "
                + "OPTIONS( partition_expiration_days=1)",
            DATASET, tableName);
    Job job = bigquery.create(JobInfo.of(QueryJobConfiguration.newBuilder(query).build()));
    job.waitFor();
    assertTrue(job.isDone());
    Map<String, Object> row = new HashMap<>();
    row.put("StringField", "StringValue");
    InsertAllRequest request = InsertAllRequest.newBuilder(tableId).addRow(row).build();
    InsertAllResponse response = bigquery.insertAll(request);
    assertFalse(response.hasErrors());
    assertEquals(0, response.getInsertErrors().size());
    List<String> partitions = bigquery.listPartitions(TableId.of(DATASET, tableName));
    assertEquals(1, partitions.size());
    bigquery.delete(tableId);
  }

  @Test
  void testUpdateTable() {
    String tableName = "test_update_table";
    StandardTableDefinition tableDefinition = StandardTableDefinition.of(TABLE_SCHEMA);
    TableInfo tableInfo =
        TableInfo.newBuilder(TableId.of(DATASET, tableName), tableDefinition)
            .setDescription("Some Description")
            .setLabels(Collections.singletonMap("a", "b"))
            .build();
    Table createdTable = bigquery.create(tableInfo);
    assertThat(createdTable.getDescription()).isEqualTo("Some Description");
    assertThat(createdTable.getLabels()).containsExactly("a", "b");

    Map<String, String> updateLabels = new HashMap<>();
    updateLabels.put("x", "y");
    updateLabels.put("a", null);
    Table updatedTable =
        bigquery.update(
            createdTable.toBuilder()
                .setDescription("Updated Description")
                .setLabels(updateLabels)
                .build());
    assertThat(updatedTable.getDescription()).isEqualTo("Updated Description");
    assertThat(updatedTable.getLabels()).containsExactly("x", "y");

    updatedTable = bigquery.update(updatedTable.toBuilder().setLabels(null).build());
    assertThat(updatedTable.getLabels()).isEmpty();
    assertThat(createdTable.delete()).isTrue();
  }

  @Test
  void testUpdateTimePartitioning() {
    String tableName = "testUpdateTimePartitioning";
    TableId tableId = TableId.of(DATASET, tableName);
    StandardTableDefinition tableDefinition =
        StandardTableDefinition.newBuilder()
            .setSchema(TABLE_SCHEMA)
            .setTimePartitioning(TimePartitioning.of(Type.DAY))
            .build();

    Table table = bigquery.create(TableInfo.of(tableId, tableDefinition));
    TableDefinition definition = table.getDefinition();
    assertThat(definition).isInstanceOf(StandardTableDefinition.class);
    assertThat(((StandardTableDefinition) definition).getTimePartitioning().getExpirationMs())
        .isNull();

    table =
        table.toBuilder()
            .setDefinition(
                tableDefinition.toBuilder()
                    .setTimePartitioning(TimePartitioning.of(Type.DAY, 42L))
                    .build())
            .build()
            .update(BigQuery.TableOption.fields(BigQuery.TableField.TIME_PARTITIONING));
    TableDefinition updatedDefinition = table.getDefinition();
    assertThat(
            ((StandardTableDefinition) updatedDefinition).getTimePartitioning().getExpirationMs())
        .isEqualTo(42L);

    table =
        table.toBuilder()
            .setDefinition(
                tableDefinition.toBuilder()
                    .setTimePartitioning(TimePartitioning.of(Type.DAY))
                    .build())
            .build()
            .update(BigQuery.TableOption.fields(BigQuery.TableField.TIME_PARTITIONING));
    assertThat(((StandardTableDefinition) definition).getTimePartitioning().getExpirationMs())
        .isNull();

    table.delete();
  }

  void testUpdateTableWithSelectedFields() {
    String tableName = "test_update_with_selected_fields_table";
    StandardTableDefinition tableDefinition = StandardTableDefinition.of(TABLE_SCHEMA);
    TableInfo tableInfo = TableInfo.of(TableId.of(DATASET, tableName), tableDefinition);
    Table createdTable = bigquery.create(tableInfo);
    assertNotNull(createdTable);
    Table updatedTable =
        bigquery.update(
            tableInfo.toBuilder().setDescription("newDescr").build(),
            TableOption.fields(TableField.DESCRIPTION));
    assertTrue(updatedTable.getDefinition() instanceof StandardTableDefinition);
    assertEquals(DATASET, updatedTable.getTableId().getDataset());
    assertEquals(tableName, updatedTable.getTableId().getTable());
    assertEquals("newDescr", updatedTable.getDescription());
    assertNull(updatedTable.getDefinition().getSchema());
    assertNull(updatedTable.getLastModifiedTime());
    assertNull(updatedTable.<StandardTableDefinition>getDefinition().getNumBytes());
    assertNull(updatedTable.<StandardTableDefinition>getDefinition().getNumLongTermBytes());
    assertNull(
        updatedTable.<StandardTableDefinition>getDefinition().getNumTimeTravelPhysicalBytes());
    assertNull(updatedTable.<StandardTableDefinition>getDefinition().getNumTotalLogicalBytes());
    assertNull(updatedTable.<StandardTableDefinition>getDefinition().getNumActiveLogicalBytes());
    assertNull(updatedTable.<StandardTableDefinition>getDefinition().getNumLongTermLogicalBytes());
    assertNull(updatedTable.<StandardTableDefinition>getDefinition().getNumTotalPhysicalBytes());
    assertNull(updatedTable.<StandardTableDefinition>getDefinition().getNumActivePhysicalBytes());
    assertNull(updatedTable.<StandardTableDefinition>getDefinition().getNumLongTermPhysicalBytes());
    assertNull(updatedTable.<StandardTableDefinition>getDefinition().getNumRows());
    assertTrue(createdTable.delete());
  }

  @Test
  void testUpdateNonExistingTable() {
    TableInfo tableInfo =
        TableInfo.of(
            TableId.of(DATASET, "test_update_non_existing_table"),
            StandardTableDefinition.of(SIMPLE_SCHEMA));
    BigQueryException exception =
        assertThrows(
            BigQueryException.class,
            () -> bigquery.update(tableInfo),
            "BigQueryException was expected");
    BigQueryError error = exception.getError();
    assertNotNull(error);
    assertEquals("notFound", error.getReason());
    assertNotNull(error.getMessage());
  }

  @Test
  void testDeleteNonExistingTable() {
    assertFalse(bigquery.delete("test_delete_non_existing_table"));
  }

  @Test
  void testDeleteJob() {
    String query = "SELECT 17 as foo";
    QueryJobConfiguration config = QueryJobConfiguration.of(query);
    String jobName = "jobId_" + UUID.randomUUID().toString();
    JobId jobId =
        JobId.newBuilder().setLocation("us-east1").setJob(jobName).setProject(PROJECT_ID).build();
    Job createdJob = globalBigQuery.create(JobInfo.of(jobId, config));
    Job remoteJob = globalBigQuery.getJob(createdJob.getJobId());
    assertEquals(createdJob.getJobId(), remoteJob.getJobId());
    assertTrue(globalBigQuery.delete(jobId));
    assertNull(globalBigQuery.getJob(jobId));
  }

  @Test
  void testInsertAll() throws IOException {
    String tableName = "test_insert_all_table";
    StandardTableDefinition tableDefinition = StandardTableDefinition.of(TABLE_SCHEMA);
    TableInfo tableInfo = TableInfo.of(TableId.of(DATASET, tableName), tableDefinition);
    assertNotNull(bigquery.create(tableInfo));
    ImmutableMap.Builder<String, Object> builder1 = ImmutableMap.builder();
    builder1.put("TimestampField", "2014-08-19 07:41:35.220 -05:00");
    builder1.put("StringField", "stringValue");
    builder1.put("IntegerArrayField", ImmutableList.of(0, 1));
    builder1.put("BooleanField", false);
    builder1.put("BytesField", BYTES_BASE64);
    builder1.put(
        "RecordField",
        ImmutableMap.of(
            "TimestampField",
            "1969-07-20 20:18:04 UTC",
            "IntegerArrayField",
            ImmutableList.of(1, 0),
            "BooleanField",
            true,
            "BytesField",
            BYTES_BASE64));
    builder1.put("IntegerField", 5);
    builder1.put("FloatField", 1.2);
    builder1.put("GeographyField", "POINT(-122.350220 47.649154)");
    builder1.put("NumericField", new BigDecimal("123456789.123456789"));
    ImmutableMap.Builder<String, Object> builder2 = ImmutableMap.builder();
    builder2.put("TimestampField", "2014-08-19 07:41:35.220 -05:00");
    builder2.put("StringField", "stringValue");
    builder2.put("IntegerArrayField", ImmutableList.of(0, 1));
    builder2.put("BooleanField", false);
    builder2.put("BytesField", BYTES_BASE64);
    builder2.put(
        "RecordField",
        ImmutableMap.of(
            "TimestampField",
            "1969-07-20 20:18:04 UTC",
            "IntegerArrayField",
            ImmutableList.of(1, 0),
            "BooleanField",
            true,
            "BytesField",
            BYTES_BASE64));
    builder2.put("IntegerField", 5);
    builder2.put("FloatField", 1.2);
    builder2.put("GeographyField", "POINT(-122.350220 47.649154)");
    builder2.put("NumericField", new BigDecimal("123456789.123456789"));
    // Set insertId on all rows to enable automatic retries by the client library on transient
    // errors.
    InsertAllRequest request =
        InsertAllRequest.newBuilder(tableInfo.getTableId())
            .addRow(UUID.randomUUID().toString(), builder1.build())
            .addRow(UUID.randomUUID().toString(), builder2.build())
            .build();
    InsertAllResponse response = bigquery.insertAll(request);
    assertFalse(response.hasErrors());
    assertEquals(0, response.getInsertErrors().size());
    assertTrue(bigquery.delete(TableId.of(DATASET, tableName)));
  }

  @Test
  void testInsertAllWithSuffix() throws InterruptedException {
    String tableName = "test_insert_all_with_suffix_table";
    StandardTableDefinition tableDefinition = StandardTableDefinition.of(TABLE_SCHEMA);
    TableInfo tableInfo = TableInfo.of(TableId.of(DATASET, tableName), tableDefinition);
    assertNotNull(bigquery.create(tableInfo));
    ImmutableMap.Builder<String, Object> builder1 = ImmutableMap.builder();
    builder1.put("TimestampField", "2014-08-19 07:41:35.220 -05:00");
    builder1.put("StringField", "stringValue");
    builder1.put("IntegerArrayField", ImmutableList.of(0, 1));
    builder1.put("BooleanField", false);
    builder1.put("BytesField", BYTES_BASE64);
    builder1.put(
        "RecordField",
        ImmutableMap.of(
            "TimestampField",
            "1969-07-20 20:18:04 UTC",
            "IntegerArrayField",
            ImmutableList.of(1, 0),
            "BooleanField",
            true,
            "BytesField",
            BYTES_BASE64));
    builder1.put("IntegerField", 5);
    builder1.put("FloatField", 1.2);
    builder1.put("GeographyField", "POINT(-122.350220 47.649154)");
    builder1.put("NumericField", new BigDecimal("123456789.123456789"));
    ImmutableMap.Builder<String, Object> builder2 = ImmutableMap.builder();
    builder2.put("TimestampField", "2014-08-19 07:41:35.220 -05:00");
    builder2.put("StringField", "stringValue");
    builder2.put("IntegerArrayField", ImmutableList.of(0, 1));
    builder2.put("BooleanField", false);
    builder2.put("BytesField", BYTES_BASE64);
    builder2.put(
        "RecordField",
        ImmutableMap.of(
            "TimestampField",
            "1969-07-20 20:18:04 UTC",
            "IntegerArrayField",
            ImmutableList.of(1, 0),
            "BooleanField",
            true,
            "BytesField",
            BYTES_BASE64));
    builder2.put("IntegerField", 5);
    builder2.put("FloatField", 1.2);
    builder2.put("GeographyField", "POINT(-122.350220 47.649154)");
    builder2.put("NumericField", new BigDecimal("123456789.123456789"));
    // Set insertId on all rows to enable automatic retries by the client library on transient
    // errors.
    InsertAllRequest request =
        InsertAllRequest.newBuilder(tableInfo.getTableId())
            .addRow(UUID.randomUUID().toString(), builder1.build())
            .addRow(UUID.randomUUID().toString(), builder2.build())
            .setTemplateSuffix("_suffix")
            .build();
    InsertAllResponse response = bigquery.insertAll(request);
    assertFalse(response.hasErrors());
    assertEquals(0, response.getInsertErrors().size());
    String newTableName = tableName + "_suffix";
    Table suffixTable = bigquery.getTable(DATASET, newTableName, TableOption.fields());
    // wait until the new table is created. If the table is never created the test will time-out
    while (suffixTable == null) {
      Thread.sleep(1000L);
      suffixTable = bigquery.getTable(DATASET, newTableName, TableOption.fields());
    }
    assertTrue(bigquery.delete(TableId.of(DATASET, tableName)));
    assertTrue(suffixTable.delete());
  }

  @Test
  void testInsertAllWithErrors() {
    String tableName = "test_insert_all_with_errors_table";
    StandardTableDefinition tableDefinition = StandardTableDefinition.of(TABLE_SCHEMA);
    TableInfo tableInfo = TableInfo.of(TableId.of(DATASET, tableName), tableDefinition);
    assertNotNull(bigquery.create(tableInfo));
    ImmutableMap.Builder<String, Object> builder1 = ImmutableMap.builder();
    builder1.put("TimestampField", "2014-08-19 07:41:35.220 -05:00");
    builder1.put("StringField", "stringValue");
    builder1.put("IntegerArrayField", ImmutableList.of(0, 1));
    builder1.put("BooleanField", false);
    builder1.put("BytesField", BYTES_BASE64);
    builder1.put(
        "RecordField",
        ImmutableMap.of(
            "TimestampField",
            "1969-07-20 20:18:04 UTC",
            "IntegerArrayField",
            ImmutableList.of(1, 0),
            "BooleanField",
            true,
            "BytesField",
            BYTES_BASE64));
    builder1.put("IntegerField", 5);
    builder1.put("FloatField", 1.2);
    builder1.put("GeographyField", "POINT(-122.350220 47.649154)");
    builder1.put("NumericField", new BigDecimal("123456789.123456789"));
    ImmutableMap.Builder<String, Object> builder2 = ImmutableMap.builder();
    builder2.put("TimestampField", "invalidDate");
    builder2.put("StringField", "stringValue");
    builder2.put("IntegerArrayField", ImmutableList.of(0, 1));
    builder2.put("BooleanField", false);
    builder2.put("BytesField", BYTES_BASE64);
    builder2.put(
        "RecordField",
        ImmutableMap.of(
            "TimestampField",
            "1969-07-20 20:18:04 UTC",
            "IntegerArrayField",
            ImmutableList.of(1, 0),
            "BooleanField",
            true,
            "BytesField",
            BYTES_BASE64));
    builder2.put("IntegerField", 5);
    builder2.put("FloatField", 1.2);
    builder2.put("GeographyField", "POINT(-122.350220 47.649154)");
    builder2.put("NumericField", new BigDecimal("123456789.123456789"));
    ImmutableMap.Builder<String, Object> builder3 = ImmutableMap.builder();
    builder3.put("TimestampField", "2014-08-19 07:41:35.220 -05:00");
    builder3.put("StringField", "stringValue");
    builder3.put("IntegerArrayField", ImmutableList.of(0, 1));
    builder3.put("BooleanField", false);
    builder3.put("BytesField", BYTES_BASE64);
    // Set insertId on all rows to enable automatic retries by the client library on transient
    // errors.
    InsertAllRequest request =
        InsertAllRequest.newBuilder(tableInfo.getTableId())
            .addRow(UUID.randomUUID().toString(), builder1.build())
            .addRow(UUID.randomUUID().toString(), builder2.build())
            .addRow(UUID.randomUUID().toString(), builder3.build())
            .setSkipInvalidRows(true)
            .build();
    InsertAllResponse response = bigquery.insertAll(request);
    assertTrue(response.hasErrors());
    assertEquals(2, response.getInsertErrors().size());
    assertNotNull(response.getErrorsFor(1L));
    assertNotNull(response.getErrorsFor(2L));
    assertTrue(bigquery.delete(TableId.of(DATASET, tableName)));
  }

  /* TODO(prasmish): replicate the entire test case for executeSelect */
  @Test
  void testListAllTableData() {
    Page<FieldValueList> rows = bigquery.listTableData(TABLE_ID);
    int rowCount = 0;
    for (FieldValueList row : rows.getValues()) {
      FieldValue timestampCell = row.get(0);
      FieldValue stringCell = row.get(1);
      FieldValue integerArrayCell = row.get(2);
      FieldValue booleanCell = row.get(3);
      FieldValue bytesCell = row.get(4);
      FieldValue recordCell = row.get(5);
      FieldValue integerCell = row.get(6);
      FieldValue floatCell = row.get(7);
      FieldValue geographyCell = row.get(8);
      FieldValue numericCell = row.get(9);
      assertEquals(FieldValue.Attribute.PRIMITIVE, timestampCell.getAttribute());
      assertEquals(FieldValue.Attribute.PRIMITIVE, stringCell.getAttribute());
      assertEquals(FieldValue.Attribute.REPEATED, integerArrayCell.getAttribute());
      assertEquals(FieldValue.Attribute.PRIMITIVE, booleanCell.getAttribute());
      assertEquals(FieldValue.Attribute.PRIMITIVE, bytesCell.getAttribute());
      assertEquals(FieldValue.Attribute.RECORD, recordCell.getAttribute());
      assertEquals(FieldValue.Attribute.PRIMITIVE, integerCell.getAttribute());
      assertEquals(FieldValue.Attribute.PRIMITIVE, floatCell.getAttribute());
      assertEquals(FieldValue.Attribute.PRIMITIVE, geographyCell.getAttribute());
      assertEquals(FieldValue.Attribute.PRIMITIVE, numericCell.getAttribute());
      assertEquals(1408452095220000L, timestampCell.getTimestampValue());
      assertEquals("stringValue", stringCell.getStringValue());
      assertEquals(0, integerArrayCell.getRepeatedValue().get(0).getLongValue());
      assertEquals(1, integerArrayCell.getRepeatedValue().get(1).getLongValue());
      assertFalse(booleanCell.getBooleanValue());
      assertArrayEquals(BYTES, bytesCell.getBytesValue());
      assertEquals(-14182916000000L, recordCell.getRecordValue().get(0).getTimestampValue());
      assertTrue(recordCell.getRecordValue().get(1).isNull());
      assertEquals(1, recordCell.getRecordValue().get(2).getRepeatedValue().get(0).getLongValue());
      assertEquals(0, recordCell.getRecordValue().get(2).getRepeatedValue().get(1).getLongValue());
      assertTrue(recordCell.getRecordValue().get(3).getBooleanValue());
      assertEquals(3, integerCell.getLongValue());
      assertEquals(1.2, floatCell.getDoubleValue(), 0.0001);
      assertEquals("POINT(-122.35022 47.649154)", geographyCell.getStringValue());
      assertEquals(new BigDecimal("123456.789012345"), numericCell.getNumericValue());
      rowCount++;
    }
    assertEquals(2, rowCount);
  }

  @Test
  void testListPageWithStartIndex() {
    String tableName = "midyear_population_agespecific";
    TableId tableId = TableId.of(PUBLIC_PROJECT, PUBLIC_DATASET, tableName);
    Table table = globalBigQuery.getTable(tableId);
    long numRows = table.getNumRows().longValue();
    Page<FieldValueList> tableResult =
        globalBigQuery.listTableData(
            tableId,
            BigQuery.TableDataListOption.startIndex(numRows - 300_000L),
            BigQuery.TableDataListOption.pageSize(600_000L));
    assertNotNull(tableResult.getNextPageToken());
    long totalRows = ((Collection<?>) tableResult.getValues()).size();
    tableResult = tableResult.getNextPage();
    totalRows = totalRows + ((Collection<?>) tableResult.getValues()).size();
    assertNull(tableResult.getNextPageToken());
    assertEquals(300_000L, totalRows);
  }

  @Test
  void testModelLifecycle() throws InterruptedException {

    String modelName = RemoteBigQueryHelper.generateModelName();

    // Create a model using SQL.
    String sql =
        "CREATE MODEL `"
            + MODEL_DATASET
            + "."
            + modelName
            + "`"
            + "OPTIONS ( "
            + "model_type='linear_reg', "
            + "max_iterations=1, "
            + "learn_rate=0.4, "
            + "learn_rate_strategy='constant' "
            + ") AS ( "
            + "	SELECT 'a' AS f1, 2.0 AS label "
            + "UNION ALL "
            + "SELECT 'b' AS f1, 3.8 AS label "
            + ")";

    QueryJobConfiguration config = QueryJobConfiguration.newBuilder(sql).build();
    Job job = bigquery.create(JobInfo.of(JobId.of(), config));
    job.waitFor();
    assertNull(job.getStatus().getError());

    // Model is created.  Fetch.
    ModelId modelId = ModelId.of(MODEL_DATASET, modelName);
    Model model = bigquery.getModel(modelId);
    assertNotNull(model);
    assertEquals("LINEAR_REGRESSION", model.getModelType());
    // Compare the extended model metadata.
    assertEquals("f1", model.getFeatureColumns().get(0).getName());
    assertEquals("predicted_label", model.getLabelColumns().get(0).getName());
    assertEquals(
        "CONSTANT", model.getTrainingRuns().get(0).getTrainingOptions().getLearnRateStrategy());

    // Mutate metadata.
    ModelInfo info = model.toBuilder().setDescription("TEST").build();
    Model afterUpdate = bigquery.update(info);
    assertEquals("TEST", afterUpdate.getDescription());

    // Ensure model is present in listModels.
    Page<Model> models = bigquery.listModels(MODEL_DATASET);
    boolean found = false;
    for (Model m : models.getValues()) {
      if (m.getModelId().getModel().equals(modelName)) {
        found = true;
        break;
      }
    }
    assertTrue(found);

    // Delete the model.
    assertTrue(bigquery.delete(modelId));
  }

  @Test
  void testEmptyListModels() {
    String datasetId = "test_empty_dataset_list_models_" + RANDOM_ID;
    assertNotNull(bigquery.create(DatasetInfo.of(datasetId)));
    Page<Model> models = bigquery.listModels(datasetId, BigQuery.ModelListOption.pageSize(100));
    assertEquals(0, Iterables.size(models.getValues()));
    assertFalse(models.hasNextPage());
    assertNull(models.getNextPageToken());
    RemoteBigQueryHelper.forceDelete(bigquery, datasetId);
  }

  @Test
  void testEmptyListRoutines() {
    String datasetId = "test_empty_dataset_list_routines_" + RANDOM_ID;
    assertNotNull(bigquery.create(DatasetInfo.of(datasetId)));
    Page<Routine> routines =
        bigquery.listRoutines(datasetId, BigQuery.RoutineListOption.pageSize(100));
    assertEquals(0, Iterables.size(routines.getValues()));
    assertFalse(routines.hasNextPage());
    assertNull(routines.getNextPageToken());
    RemoteBigQueryHelper.forceDelete(bigquery, datasetId);
  }

  @Test
  void testRoutineLifecycle() throws InterruptedException {
    String routineName = RemoteBigQueryHelper.generateRoutineName();
    // Create a routine using SQL.
    String sql =
        "CREATE FUNCTION `" + ROUTINE_DATASET + "." + routineName + "`" + "(x INT64) AS (x * 3)";
    QueryJobConfiguration config = QueryJobConfiguration.newBuilder(sql).build();
    Job job = bigquery.create(JobInfo.of(JobId.of(), config));
    job.waitFor();
    assertNull(job.getStatus().getError());

    // Routine is created.  Fetch.
    RoutineId routineId = RoutineId.of(ROUTINE_DATASET, routineName);
    Routine routine = bigquery.getRoutine(routineId);
    assertNotNull(routine);
    assertEquals("SCALAR_FUNCTION", routine.getRoutineType());

    // Mutate metadata.
    RoutineInfo newInfo =
        routine.toBuilder()
            .setBody("x * 4")
            .setReturnType(routine.getReturnType())
            .setArguments(routine.getArguments())
            .setRoutineType(routine.getRoutineType())
            .build();
    Routine afterUpdate = bigquery.update(newInfo);
    assertEquals("x * 4", afterUpdate.getBody());

    // Ensure routine is present in listRoutines.
    Page<Routine> routines = bigquery.listRoutines(ROUTINE_DATASET);
    boolean found = false;
    for (Routine r : routines.getValues()) {
      if (r.getRoutineId().getRoutine().equals(routineName)) {
        found = true;
        break;
      }
    }
    assertTrue(found);

    // Delete the routine.
    assertTrue(bigquery.delete(routineId));
  }

  @Test
  void testRoutineAPICreation() {
    String routineName = RemoteBigQueryHelper.generateRoutineName();
    RoutineId routineId = RoutineId.of(ROUTINE_DATASET, routineName);
    RoutineInfo routineInfo =
        RoutineInfo.newBuilder(routineId)
            .setRoutineType("SCALAR_FUNCTION")
            .setBody("x * 3")
            .setLanguage("SQL")
            .setArguments(
                ImmutableList.of(
                    RoutineArgument.newBuilder()
                        .setName("x")
                        .setDataType(StandardSQLDataType.newBuilder("INT64").build())
                        .build()))
            .build();

    Routine routine = bigquery.create(routineInfo);
    assertNotNull(routine);
    assertEquals("SCALAR_FUNCTION", routine.getRoutineType());
  }

  @Test
  void testRoutineAPICreationJavascriptUDF() {
    String routineName = RemoteBigQueryHelper.generateRoutineName();
    RoutineId routineId = RoutineId.of(ROUTINE_DATASET, routineName);
    RoutineInfo routineInfo =
        RoutineInfo.newBuilder(routineId)
            .setLanguage("JAVASCRIPT")
            .setRoutineType("SCALAR_FUNCTION")
            .setDeterminismLevel("DETERMINISTIC")
            .setArguments(
                ImmutableList.of(
                    RoutineArgument.newBuilder()
                        .setName("instr")
                        .setKind("FIXED_TYPE")
                        .setDataType(StandardSQLDataType.newBuilder("STRING").build())
                        .build()))
            .setReturnType(StandardSQLDataType.newBuilder("STRING").build())
            .setBody("return instr.toUpperCase();")
            .build();

    Routine routine = bigquery.create(routineInfo);
    assertNotNull(routine);
    assertEquals("JAVASCRIPT", routine.getLanguage());
    assertEquals("DETERMINISTIC", routine.getDeterminismLevel());
    assertEquals("SCALAR_FUNCTION", routine.getRoutineType());
    assertEquals(StandardSQLDataType.newBuilder("STRING").build(), routine.getReturnType());
  }

  @Test
  void testRoutineAPICreationTVF() {
    String routineName = RemoteBigQueryHelper.generateRoutineName();
    RoutineId routineId = RoutineId.of(ROUTINE_DATASET, routineName);
    List<StandardSQLField> columns =
        ImmutableList.of(
            StandardSQLField.newBuilder("x", StandardSQLDataType.newBuilder("INT64").build())
                .build());
    StandardSQLTableType returnTableType = StandardSQLTableType.newBuilder(columns).build();
    RoutineInfo routineInfo =
        RoutineInfo.newBuilder(routineId)
            .setRoutineType("TABLE_VALUED_FUNCTION")
            .setLanguage("SQL")
            .setArguments(
                ImmutableList.of(
                    RoutineArgument.newBuilder()
                        .setName("filter")
                        .setDataType(StandardSQLDataType.newBuilder("INT64").build())
                        .build()))
            .setReturnTableType(returnTableType)
            .setBody("SELECT x FROM UNNEST([1,2,3]) x WHERE x = filter")
            .build();
    Routine routine = bigquery.create(routineInfo);
    assertNotNull(routine);
    assertEquals("TABLE_VALUED_FUNCTION", routine.getRoutineType());
    assertEquals(returnTableType, routine.getReturnTableType());
  }

  @Test
  void testRoutineDataGovernanceType() {
    String routineName = RemoteBigQueryHelper.generateRoutineName();
    RoutineId routineId = RoutineId.of(ROUTINE_DATASET, routineName);
    RoutineInfo routineInfo =
        RoutineInfo.newBuilder(routineId)
            .setLanguage("SQL")
            .setRoutineType("SCALAR_FUNCTION")
            .setBody("x")
            .setArguments(
                ImmutableList.of(
                    RoutineArgument.newBuilder()
                        .setName("x")
                        .setDataType(StandardSQLDataType.newBuilder("INT64").build())
                        .build()))
            .setReturnType(StandardSQLDataType.newBuilder("INT64").build())
            .setDataGovernanceType("DATA_MASKING")
            .build();

    Routine routine = bigquery.create(routineInfo);
    assertNotNull(routine);
    assertEquals("SQL", routine.getLanguage());
    assertEquals("SCALAR_FUNCTION", routine.getRoutineType());
    assertEquals(StandardSQLDataType.newBuilder("INT64").build(), routine.getReturnType());
    assertEquals("DATA_MASKING", routine.getDataGovernanceType());
  }

  @Test
  void testAuthorizeRoutine() {
    String routineName = RemoteBigQueryHelper.generateRoutineName();
    RoutineId routineId = RoutineId.of(PROJECT_ID, ROUTINE_DATASET, routineName);
    RoutineInfo routineInfo =
        RoutineInfo.newBuilder(routineId)
            .setRoutineType("SCALAR_FUNCTION")
            .setBody("x * 3")
            .setLanguage("SQL")
            .setArguments(
                ImmutableList.of(
                    RoutineArgument.newBuilder()
                        .setName("x")
                        .setDataType(StandardSQLDataType.newBuilder("INT64").build())
                        .build()))
            .build();
    Routine routine = bigquery.create(routineInfo);
    assertNotNull(routine);
    assertEquals("SCALAR_FUNCTION", routine.getRoutineType());
    Dataset routineDataset = bigquery.getDataset(ROUTINE_DATASET);
    List<Acl> routineAcl = new ArrayList<>(routineDataset.getAcl());
    routineAcl.add(Acl.of(new Acl.Routine(routineId)));
    routineDataset = routineDataset.toBuilder().setAcl(routineAcl).build().update();
    assertEquals(routineAcl, routineDataset.getAcl());
  }

  @Test
  void testAuthorizeDataset() {
    String datasetName = RemoteBigQueryHelper.generateDatasetName();
    DatasetId datasetId = DatasetId.of(PROJECT_ID, datasetName);
    String authorizedDatasetName = RemoteBigQueryHelper.generateDatasetName();
    DatasetId authorizedDatasetId = DatasetId.of(PROJECT_ID, authorizedDatasetName);
    List<String> targetTypes = ImmutableList.of("VIEWS");
    // Specify the acl which will be shared to the authorized dataset
    List<Acl> acl =
        ImmutableList.of(
            Acl.of(new Acl.Group("projectOwners"), Acl.Role.OWNER),
            Acl.of(Acl.Group.ofProjectReaders(), Acl.Role.READER));
    try {
      DatasetInfo datasetInfo =
          DatasetInfo.newBuilder(datasetId).setAcl(acl).setDescription("shared Dataset").build();
      Dataset sharedDataset = bigquery.create(datasetInfo);
      assertNotNull(sharedDataset);
      assertEquals("shared Dataset", sharedDataset.getDescription());
      // Get the current metadata for the dataset you want to share by calling the datasets.get
      // method
      List<Acl> sharedDatasetAcl = new ArrayList<>(sharedDataset.getAcl());

      // Create a new dataset to be authorized
      DatasetInfo authorizedDatasetInfo =
          DatasetInfo.newBuilder(authorizedDatasetId)
              .setDescription("new Dataset to be authorized by the sharedDataset")
              .build();
      Dataset authorizedDataset = bigquery.create(authorizedDatasetInfo);
      assertNotNull(authorizedDataset);
      assertEquals(
          "new Dataset to be authorized by the sharedDataset", authorizedDataset.getDescription());

      // Add the new DatasetAccessEntry object to the existing sharedDatasetAcl list
      DatasetAclEntity datasetEntity = new DatasetAclEntity(authorizedDatasetId, targetTypes);
      sharedDatasetAcl.add(Acl.of(datasetEntity));

      // Update the dataset with the added authorization
      Dataset updatedDataset = sharedDataset.toBuilder().setAcl(sharedDatasetAcl).build().update();

      // Verify that the authorized dataset has been added
      assertEquals(sharedDatasetAcl, updatedDataset.getAcl());
    } finally {
      RemoteBigQueryHelper.forceDelete(bigquery, datasetName);
      RemoteBigQueryHelper.forceDelete(bigquery, authorizedDatasetName);
    }
  }

  /* TODO(prasmish): replicate the entire test case for executeSelect */
  @Test
  void testSingleStatementsQueryException() throws InterruptedException {
    String invalidQuery =
        String.format("INSERT %s.%s VALUES('3', 10);", DATASET, TABLE_ID.getTable());
    BigQueryException exception =
        assertThrows(
            BigQueryException.class,
            () -> bigquery.create(JobInfo.of(QueryJobConfiguration.of(invalidQuery))).waitFor(),
            "BigQueryException was expected");
    assertEquals("invalidQuery", exception.getReason());
    assertNotNull(exception.getMessage());
    BigQueryError error = exception.getError();
    assertEquals("invalidQuery", error.getReason());
    assertNotNull(error.getMessage());
  }

  /* TODO(prasmish): replicate the entire test case for executeSelect */
  @Test
  void testMultipleStatementsQueryException() throws InterruptedException {
    String invalidQuery =
        String.format(
            "INSERT %s.%s VALUES('3', 10); DELETE %s.%s where c2=3;",
            DATASET, TABLE_ID.getTable(), DATASET, TABLE_ID.getTable());
    BigQueryException exception =
        assertThrows(
            BigQueryException.class,
            () -> bigquery.create(JobInfo.of(QueryJobConfiguration.of(invalidQuery))).waitFor(),
            "BigQueryException was expected");
    assertEquals("invalidQuery", exception.getReason());
    assertNotNull(exception.getMessage());
    BigQueryError error = exception.getError();
    assertEquals("invalidQuery", error.getReason());
    assertNotNull(error.getMessage());
  }

  @Test
  void testTimestamp() throws InterruptedException {
    String query = "SELECT TIMESTAMP '2022-01-24T23:54:25.095574Z'";
    String timestampStringValueExpected = "2022-01-24T23:54:25.095574Z";

    TableResult resultInteractive =
        bigquery.query(
            QueryJobConfiguration.newBuilder(query)
                .setDefaultDataset(DatasetId.of(DATASET))
                .build());
    assertNotNull(resultInteractive.getJobId());
    for (FieldValueList row : resultInteractive.getValues()) {
      FieldValue timeStampCell = row.get(0);
      Instant timestampStringValueActual = timeStampCell.getTimestampInstant();
      assertEquals(timestampStringValueExpected, timestampStringValueActual.toString());
    }
  }

  @Test
  void testLosslessTimestamp() throws InterruptedException {
    String query = "SELECT TIMESTAMP '2022-01-24T23:54:25.095574Z'";
    long expectedTimestamp = 1643068465095574L;

    TableResult result =
        bigquery.query(
            QueryJobConfiguration.newBuilder(query)
                .setDefaultDataset(DatasetId.of(DATASET))
                .build());
    assertNotNull(result.getJobId());
    for (FieldValueList row : result.getValues()) {
      FieldValue timeStampCell = row.get(0);
      assertFalse(timeStampCell.getUseInt64Timestamps());
      assertEquals(expectedTimestamp, timeStampCell.getTimestampValue());
    }

    // Create new BQ object to toggle lossless timestamps without affecting
    // other tests.
    RemoteBigQueryHelper bigqueryHelper = RemoteBigQueryHelper.create();
    DataFormatOptions dataFormatOptions =
        DataFormatOptions.newBuilder().useInt64Timestamp(true).build();
    BigQueryOptions options =
        bigqueryHelper.getOptions().toBuilder().setDataFormatOptions(dataFormatOptions).build();
    BigQuery bigqueryLossless = options.getService();

    TableResult resultLossless =
        bigqueryLossless.query(
            QueryJobConfiguration.newBuilder(query)
                .setDefaultDataset(DatasetId.of(DATASET))
                .build());
    assertNotNull(resultLossless.getJobId());
    for (FieldValueList row : resultLossless.getValues()) {
      FieldValue timeStampCellLossless = row.get(0);
      assertTrue(timeStampCellLossless.getUseInt64Timestamps());
      assertEquals(expectedTimestamp, timeStampCellLossless.getTimestampValue());
    }
  }

  /* TODO(prasmish): replicate the entire test case for executeSelect */
  @Test
  void testQuery() throws InterruptedException {
    String query = "SELECT TimestampField, StringField, BooleanField FROM " + TABLE_ID.getTable();
    QueryJobConfiguration config =
        QueryJobConfiguration.newBuilder(query)
            // Disable the cache as query plans do not exist from cached results
            // This will force generation of execution plan
            .setUseQueryCache(false)
            .setDefaultDataset(DatasetId.of(DATASET))
            .build();
    Job job = bigquery.create(JobInfo.of(JobId.of(), config));
    job = job.waitFor();
    assertNotNull(job);

    TableResult result = job.getQueryResults();
    assertNotNull(result.getJobId());
    assertEquals(QUERY_RESULT_SCHEMA, result.getSchema());
    int rowCount = 0;
    for (FieldValueList row : result.getValues()) {
      FieldValue timestampCell = row.get(0);
      assertEquals(timestampCell, row.get("TimestampField"));
      FieldValue stringCell = row.get(1);
      assertEquals(stringCell, row.get("StringField"));
      FieldValue booleanCell = row.get(2);
      assertEquals(booleanCell, row.get("BooleanField"));
      assertEquals(FieldValue.Attribute.PRIMITIVE, timestampCell.getAttribute());
      assertEquals(FieldValue.Attribute.PRIMITIVE, stringCell.getAttribute());
      assertEquals(FieldValue.Attribute.PRIMITIVE, booleanCell.getAttribute());
      assertEquals(1408452095220000L, timestampCell.getTimestampValue());
      assertEquals("stringValue", stringCell.getStringValue());
      assertFalse(booleanCell.getBooleanValue());
      rowCount++;
    }
    assertEquals(2, rowCount);

    // Query Plan will exist for a completed job
    Job job2 = bigquery.getJob(job.getJobId());
    JobStatistics.QueryStatistics statistics = job2.getStatistics();
    assertNotNull(statistics.getQueryPlan());
  }

  @Test
  void testQueryStatistics() throws InterruptedException {
    // Run a lightweight, self-contained 0-byte compute query with caching disabled so BigQuery
    // executes real slot work. A scalar-only query such as SELECT CURRENT_TIMESTAMP() can finish
    // in under 1 ms of slot time on BigQuery's short-query path and legitimately report 0
    // totalSlotMs.
    String query = "SELECT SUM(x) AS total FROM UNNEST(GENERATE_ARRAY(1, 1000000)) AS x";
    QueryJobConfiguration config =
        QueryJobConfiguration.newBuilder(query)
            .setDefaultDataset(DatasetId.of(DATASET))
            .setUseQueryCache(false)
            .build();
    Job job = bigquery.create(JobInfo.of(JobId.of(), config));
    job = job.waitFor();

    JobStatistics.QueryStatistics statistics = job.getStatistics();
    assertNotNull(statistics.getQueryPlan());
    assertThat(statistics.getTotalSlotMs()).isGreaterThan(0L);
  }

  @Test
  void testExecuteSelectDefaultConnectionSettings() throws SQLException {
    // Use the default connection settings
    Connection connection = globalBigQuery.createConnection();
    String query = "SELECT corpus FROM `bigquery-public-data.samples.shakespeare` GROUP BY corpus;";
    BigQueryResult bigQueryResult = connection.executeSelect(query);
    assertEquals(42, bigQueryResult.getTotalRows());
    assertFalse(bigQueryResult.getBigQueryResultStats().getQueryStatistics().getUseReadApi());
  }

  @Test
  void testExecuteSelectWithReadApi() throws SQLException {
    final int rowLimit = 5000;
    final String QUERY =
        "SELECT * FROM bigquery-public-data.new_york_taxi_trips.tlc_yellow_trips_2017 LIMIT %s";
    globalBigQuery.getOptions().setDefaultJobCreationMode(JobCreationMode.JOB_CREATION_REQUIRED);
    // Set priority explicitly to ensure that fast query is not used.
    // min result size and page row count ratio ensure that the ReadAPI is used.
    ConnectionSettings connectionSettingsReadAPIEnabledFastQueryDisabled =
        ConnectionSettings.newBuilder()
            .setUseReadAPI(true)
            .setPriority(Priority.INTERACTIVE)
            .setMinResultSize(500)
            .setTotalToPageRowCountRatio(1)
            .build();

    Connection connectionReadAPIEnabled =
        globalBigQuery.createConnection(connectionSettingsReadAPIEnabledFastQueryDisabled);

    String selectQuery = String.format(QUERY, rowLimit);

    BigQueryResult bigQueryResultSet = connectionReadAPIEnabled.executeSelect(selectQuery);
    ResultSet rs = bigQueryResultSet.getResultSet();
    // Paginate results to avoid an InterruptedException
    while (rs.next()) {}

    assertTrue(bigQueryResultSet.getBigQueryResultStats().getQueryStatistics().getUseReadApi());
    connectionReadAPIEnabled.close();
  }

  @Test
  void testExecuteSelectWithFastQueryReadApi() throws SQLException {
    final int rowLimit = 5000;
    final String QUERY =
        "SELECT * FROM bigquery-public-data.new_york_taxi_trips.tlc_yellow_trips_2017 LIMIT %s";
    // min result size and page row count ratio ensure that the ReadAPI is used.
    ConnectionSettings connectionSettingsReadAPIEnabledFastQueryDisabled =
        ConnectionSettings.newBuilder()
            .setUseReadAPI(true)
            .setMinResultSize(500)
            .setTotalToPageRowCountRatio(1)
            .build();

    Connection connectionReadAPIEnabled =
        globalBigQuery.createConnection(connectionSettingsReadAPIEnabledFastQueryDisabled);

    String selectQuery = String.format(QUERY, rowLimit);

    BigQueryResult bigQueryResultSet = connectionReadAPIEnabled.executeSelect(selectQuery);
    ResultSet rs = bigQueryResultSet.getResultSet();
    // Paginate results to avoid an InterruptedException
    while (rs.next()) {}

    assertTrue(bigQueryResultSet.getBigQueryResultStats().getQueryStatistics().getUseReadApi());
    connectionReadAPIEnabled.close();
  }

  @Test
  void testExecuteSelectReadApiEmptyResultSet() throws SQLException {
    ConnectionSettings connectionSettings =
        ConnectionSettings.newBuilder()
            .setPriority(
                Priority.INTERACTIVE) // Force executeSelect to use ReadAPI instead of fast query.
            .setUseReadAPI(true)
            .setUseQueryCache(false)
            .build();
    Connection connection = bigquery.createConnection(connectionSettings);
    String query = "SELECT TIMESTAMP '2022-01-24T23:54:25.095574Z' LIMIT 0";
    BigQueryResult bigQueryResult = connection.executeSelect(query);

    ResultSet rs = bigQueryResult.getResultSet();
    assertThat(rs.next()).isFalse();
    assertThat(bigQueryResult.getTotalRows()).isEqualTo(0);
  }

  @Test
  void testExecuteSelectWithCredentials() throws SQLException {
    // This test validate that executeSelect uses the same credential provided by the BigQuery
    // object used to create the Connection client.
    // This is done the following scenarios:
    // 1. Validate that setting a valid credential executes the query.
    // 2. Validate that setting an invalid credential causes failure.

    // Scenario 1.
    // Create a new bigQuery object but explicitly set the credentials.
    RemoteBigQueryHelper bigqueryHelper = RemoteBigQueryHelper.create();
    BigQueryOptions bigQueryOptions =
        bigqueryHelper.getOptions().toBuilder()
            .setCredentials(bigquery.getOptions().getCredentials())
            .build();
    BigQuery bigQueryGoodCredentials = bigQueryOptions.getService();

    ConnectionSettings connectionSettings =
        ConnectionSettings.newBuilder()
            .setPriority(Priority.INTERACTIVE) //  Force non-fast query to use BigQueryReadClient.
            .setDefaultDataset(DatasetId.of(DATASET))
            .build();
    Connection connectionGoodCredentials =
        bigQueryGoodCredentials.createConnection(connectionSettings);
    String query =
        "SELECT * FROM "
            + TABLE_ID_LARGE.getTable(); // Large query result is needed to use BigQueryReadClient.
    BigQueryResult bigQueryResult = connectionGoodCredentials.executeSelect(query);
    assertEquals(313348, bigQueryResult.getTotalRows());
    assertTrue(bigQueryResult.getBigQueryResultStats().getQueryStatistics().getUseReadApi());

    // Scenario 2.
    // Create a new bigQuery object but explicitly an invalid credential.
    BigQueryOptions bigQueryOptionsBadCredentials =
        bigqueryHelper.getOptions().toBuilder()
            .setCredentials(loadCredentials(FAKE_JSON_CRED_WITH_GOOGLE_DOMAIN))
            .build();
    BigQuery bigQueryBadCredentials = bigQueryOptionsBadCredentials.getService();
    Connection connectionBadCredentials =
        bigQueryBadCredentials.createConnection(connectionSettings);
    assertThrows(BigQuerySQLException.class, () -> connectionBadCredentials.executeSelect(query));
  }

  /* TODO(prasmish): replicate the entire test case for executeSelect */
  @Test
  void testQueryTimeStamp() throws InterruptedException {
    String query = "SELECT TIMESTAMP '2022-01-24T23:54:25.095574Z'";
    Instant beforeQueryInstant = Instant.parse("2022-01-24T23:54:25.095574Z");
    long microsBeforeQuery =
        TimeUnit.SECONDS.toMicros(beforeQueryInstant.getEpochSecond())
            + TimeUnit.NANOSECONDS.toMicros(beforeQueryInstant.getNano());

    // Verify that timestamp remains the same when priority is set to INTERACTIVE
    TableResult result =
        bigquery.query(
            QueryJobConfiguration.newBuilder(query)
                .setDefaultDataset(DatasetId.of(DATASET))
                .setPriority(QueryJobConfiguration.Priority.INTERACTIVE)
                .build());
    assertNotNull(result.getJobId());
    for (FieldValueList row : result.getValues()) {
      FieldValue timeStampCell = row.get(0);
      long microsAfterQuery = timeStampCell.getTimestampValue();
      assertEquals(microsBeforeQuery, microsAfterQuery);
    }

    // Verify that timestamp remains the same without priority set to INTERACTIVE
    TableResult resultInteractive =
        bigquery.query(
            QueryJobConfiguration.newBuilder(query)
                .setDefaultDataset(DatasetId.of(DATASET))
                .build());
    assertNotNull(resultInteractive.getJobId());
    for (FieldValueList row : resultInteractive.getValues()) {
      FieldValue timeStampCell = row.get(0);
      long microsAfterQuery = timeStampCell.getTimestampValue();
      assertEquals(microsBeforeQuery, microsAfterQuery);
    }
  }

  /* TODO(prasmish): replicate the entire test case for executeSelect */
  @Test
  void testQueryCaseInsensitiveSchemaFieldByGetName() throws InterruptedException {
    String query = "SELECT TimestampField, StringField, BooleanField FROM " + TABLE_ID.getTable();
    QueryJobConfiguration config =
        QueryJobConfiguration.newBuilder(query).setDefaultDataset(DatasetId.of(DATASET)).build();
    Job job = bigquery.create(JobInfo.of(JobId.of(), config));

    TableResult result = job.getQueryResults();
    assertNotNull(result.getJobId());
    assertEquals(QUERY_RESULT_SCHEMA, result.getSchema());
    int rowCount = 0;
    for (FieldValueList row : result.getValues()) {
      FieldValue timestampCell = row.get(0);
      assertEquals(timestampCell, row.get("TimestampField"));
      assertEquals(timestampCell, row.get("timestampfield"));
      assertEquals(timestampCell, row.get("timeStampfIeld"));
      FieldValue stringCell = row.get(1);
      assertEquals(stringCell, row.get("StringField"));
      assertEquals(stringCell, row.get("stringfield"));
      assertEquals(stringCell, row.get("sTrinGfield"));
      FieldValue booleanCell = row.get(2);
      assertEquals(booleanCell, row.get("BooleanField"));
      assertEquals(booleanCell, row.get("booleanfield"));
      assertEquals(booleanCell, row.get("booLeanfielD"));
      rowCount++;
    }
    assertEquals(2, rowCount);
  }

  /* TODO(prasmish): replicate bigquery.query part of the test case for executeSelect - modify this test case */
  @Test
  void testQueryExternalHivePartitioningOptionAutoLayout() throws InterruptedException {
    String tableName = "test_queryexternalhivepartition_autolayout_table";
    String sourceUri =
        "gs://" + CLOUD_SAMPLES_DATA + "/bigquery/hive-partitioning-samples/autolayout/*";
    String sourceUriPrefix =
        "gs://" + CLOUD_SAMPLES_DATA + "/bigquery/hive-partitioning-samples/autolayout/";
    HivePartitioningOptions hivePartitioningOptions =
        HivePartitioningOptions.newBuilder()
            .setMode("AUTO")
            .setRequirePartitionFilter(true)
            .setSourceUriPrefix(sourceUriPrefix)
            .build();
    TableId tableId = TableId.of(DATASET, tableName);
    ParquetOptions parquetOptions =
        ParquetOptions.newBuilder().setEnableListInference(true).setEnumAsString(true).build();
    ExternalTableDefinition externalTable =
        ExternalTableDefinition.newBuilder(sourceUri, FormatOptions.parquet())
            .setAutodetect(true)
            .setHivePartitioningOptions(hivePartitioningOptions)
            .setFormatOptions(parquetOptions)
            .build();
    assertNotNull(bigquery.create(TableInfo.of(tableId, externalTable)));
    String query =
        String.format(
            "SELECT COUNT(*) as ct FROM %s.%s WHERE dt=\"2020-11-15\"", DATASET, tableName);
    TableResult result = bigquery.query(QueryJobConfiguration.of(query));
    assertNotNull(result.getJobId());
    for (FieldValueList fieldValues : result.iterateAll()) {
      assertEquals(50, fieldValues.get("ct").getLongValue());
    }
    assertEquals(1, result.getTotalRows());
    assertTrue(bigquery.delete(tableId));
  }

  /* TODO(prasmish): replicate bigquery.query part of the test case for executeSelect - modify this test case */
  @Test
  void testQueryExternalHivePartitioningOptionCustomLayout() throws InterruptedException {
    String tableName = "test_queryexternalhivepartition_customlayout_table";
    String sourceUri =
        "gs://" + CLOUD_SAMPLES_DATA + "/bigquery/hive-partitioning-samples/customlayout/*";
    String sourceUriPrefix =
        "gs://"
            + CLOUD_SAMPLES_DATA
            + "/bigquery/hive-partitioning-samples/customlayout/{pkey:STRING}/";
    ParquetOptions parquetOptions =
        ParquetOptions.newBuilder().setEnableListInference(true).setEnumAsString(true).build();
    HivePartitioningOptions hivePartitioningOptions =
        HivePartitioningOptions.newBuilder()
            .setMode("CUSTOM")
            .setRequirePartitionFilter(true)
            .setSourceUriPrefix(sourceUriPrefix)
            .build();
    TableId tableId = TableId.of(DATASET, tableName);
    ExternalTableDefinition externalTable =
        ExternalTableDefinition.newBuilder(sourceUri, FormatOptions.parquet())
            .setAutodetect(true)
            .setHivePartitioningOptions(hivePartitioningOptions)
            .setFormatOptions(parquetOptions)
            .build();
    assertNotNull(bigquery.create(TableInfo.of(tableId, externalTable)));
    String query =
        String.format("SELECT COUNT(*) as ct FROM %s.%s WHERE pkey=\"foo\"", DATASET, tableName);
    TableResult result = bigquery.query(QueryJobConfiguration.of(query));
    assertNotNull(result.getJobId());
    for (FieldValueList fieldValues : result.iterateAll()) {
      assertEquals(50, fieldValues.get("ct").getLongValue());
    }
    assertEquals(1, result.getTotalRows());
    assertTrue(bigquery.delete(tableId));
  }

  @Test
  void testConnectionImplDryRun() throws SQLException {
    String query =
        String.format(
            "select StringField,  BigNumericField, BooleanField, BytesField, IntegerField,"
                + " TimestampField, FloatField, NumericField, TimeField, DateField,  DateTimeField"
                + " , GeographyField, RecordField.BytesField, RecordField.BooleanField,"
                + " IntegerArrayField from %s where StringField = ? order by TimestampField",
            TABLE_ID_FAST_QUERY_BQ_RESULTSET.getTable());
    ConnectionSettings connectionSettings =
        ConnectionSettings.newBuilder()
            .setDefaultDataset(DatasetId.of(DATASET))
            .setCreateSession(true)
            .build();
    Connection connection = bigquery.createConnection(connectionSettings);
    BigQueryDryRunResult bigQueryDryRunResultSet = connection.dryRun(query);
    assertNotNull(bigQueryDryRunResultSet.getSchema());
    assertEquals(
        BQ_RESULTSET_EXPECTED_SCHEMA, bigQueryDryRunResultSet.getSchema()); // match the schema
    List<Parameter> queryParameters = bigQueryDryRunResultSet.getQueryParameters();
    assertEquals(StandardSQLTypeName.STRING, queryParameters.get(0).getValue().getType());
    QueryStatistics queryStatistics = bigQueryDryRunResultSet.getStatistics().getQueryStatistics();
    assertNotNull(queryStatistics);
    SessionInfo sessionInfo = bigQueryDryRunResultSet.getStatistics().getSessionInfo();
    assertNotNull(sessionInfo.getSessionId());
    assertEquals(StatementType.SELECT, queryStatistics.getStatementType());
  }

  @Test
  void testConnectionImplDryRunNoQueryParameters() throws SQLException {
    String query =
        String.format(
            "select StringField,  BigNumericField, BooleanField, BytesField, IntegerField, "
                + "TimestampField, FloatField, NumericField, TimeField, DateField,  DateTimeField, "
                + "GeographyField, RecordField.BytesField, RecordField.BooleanField, "
                + "IntegerArrayField from %s order by TimestampField",
            TABLE_ID_FAST_QUERY_BQ_RESULTSET.getTable());
    ConnectionSettings connectionSettings =
        ConnectionSettings.newBuilder()
            .setDefaultDataset(DatasetId.of(DATASET))
            .setCreateSession(true)
            .build();
    Connection connection = bigquery.createConnection(connectionSettings);
    BigQueryDryRunResult bigQueryDryRunResultSet = connection.dryRun(query);
    assertNotNull(bigQueryDryRunResultSet.getSchema());
    assertEquals(
        BQ_RESULTSET_EXPECTED_SCHEMA, bigQueryDryRunResultSet.getSchema()); // match the schema
    List<Parameter> queryParameters = bigQueryDryRunResultSet.getQueryParameters();
    assertEquals(0, queryParameters.size());
    QueryStatistics queryStatistics = bigQueryDryRunResultSet.getStatistics().getQueryStatistics();
    assertNotNull(queryStatistics);
    SessionInfo sessionInfo = bigQueryDryRunResultSet.getStatistics().getSessionInfo();
    assertNotNull(sessionInfo.getSessionId());
    assertEquals(StatementType.SELECT, queryStatistics.getStatementType());
  }

  @Test
  // This test case test the order of the records, making sure that the result is not jumbled up due
  // to the multithreaded BigQueryResult implementation
  void testBQResultSetMultiThreadedOrder() throws SQLException {
    String query =
        "SELECT date FROM "
            + TABLE_ID_LARGE.getTable()
            + " where date is not null order by date asc limit 300000";
    ConnectionSettings connectionSettings =
        ConnectionSettings.newBuilder()
            .setDefaultDataset(DatasetId.of(DATASET))
            .setNumBufferedRows(10000) // page size
            .build();
    Connection connection = bigquery.createConnection(connectionSettings);
    BigQueryResult bigQueryResult = connection.executeSelect(query);
    ResultSet rs = bigQueryResult.getResultSet();
    int cnt = 0;
    assertTrue(rs.next());
    ++cnt;
    java.sql.Date lastDate = rs.getDate(0);
    while (rs.next()) {
      assertNotNull(rs.getDate(0));
      assertTrue(rs.getDate(0).getTime() >= lastDate.getTime()); // sorted order is maintained
      lastDate = rs.getDate(0);
      ++cnt;
    }
    assertEquals(300000, cnt); // total 300000 rows should be read
  }

  @Test
  void testBQResultSetPaginationSlowQuery() throws SQLException {
    String query =
        "SELECT date, county, state_name, confirmed_cases, deaths FROM "
            + TABLE_ID_LARGE.getTable()
            + " where date is not null and county is not null and state_name is not null order by"
            + " date limit 300000";
    ConnectionSettings connectionSettings =
        ConnectionSettings.newBuilder()
            .setDefaultDataset(DatasetId.of(DATASET))
            .setNumBufferedRows(10000) // page size
            .setJobTimeoutMs(
                15000L) // So that ConnectionImpl.isFastQuerySupported returns false, and the slow
            // query route gets executed
            .build();
    Connection connection = bigquery.createConnection(connectionSettings);
    BigQueryResult bigQueryResult = connection.executeSelect(query);
    ResultSet rs = bigQueryResult.getResultSet();
    int cnt = 0;
    while (rs.next()) { // pagination starts after approx 120,000 records
      assertNotNull(rs.getDate(0));
      assertNotNull(rs.getString(1));
      assertNotNull(rs.getString(2));
      assertTrue(rs.getInt(3) >= 0);
      assertTrue(rs.getInt(4) >= 0);
      ++cnt;
    }
    assertEquals(300000, cnt); // total 300000 rows should be read
  }

  @Test
  void testExecuteSelectSinglePageTableRow() throws SQLException {
    String query =
        "select StringField,  BigNumericField, BooleanField, BytesField, IntegerField,"
            + " TimestampField, FloatField, NumericField, TimeField, DateField,  DateTimeField ,"
            + " GeographyField, RecordField.BytesField, RecordField.BooleanField, IntegerArrayField"
            + " from "
            + TABLE_ID_FAST_QUERY_BQ_RESULTSET.getTable()
            + " order by TimestampField";
    ConnectionSettings connectionSettings =
        ConnectionSettings.newBuilder().setDefaultDataset(DatasetId.of(DATASET)).build();
    Connection connection = bigquery.createConnection(connectionSettings);
    BigQueryResult bigQueryResult = connection.executeSelect(query);
    ResultSet rs = bigQueryResult.getResultSet();
    Schema sc = bigQueryResult.getSchema();

    assertEquals(BQ_RESULTSET_EXPECTED_SCHEMA, sc); // match the schema
    assertEquals(2, bigQueryResult.getTotalRows()); // Expecting 2 rows

    assertTrue(rs.next()); // first row
    // checking for the null or 0 column values
    assertNull(rs.getString("StringField"));
    assertEquals(0.0d, rs.getDouble("BigNumericField"), 1e-9);
    assertFalse(rs.getBoolean("BooleanField"));
    assertNull(rs.getBytes("BytesField"));
    assertEquals(0, rs.getInt("IntegerField"));
    assertNull(rs.getTimestamp("TimestampField"));
    assertNull(rs.getDate("DateField"));
    assertEquals(0.0d, rs.getDouble("FloatField"), 1e-9);
    assertEquals(0.0d, rs.getDouble("NumericField"), 1e-9);
    assertNull(rs.getTime("TimeField"));
    assertNull(rs.getString("DateTimeField"));
    assertNull(rs.getString("GeographyField"));
    assertNull(rs.getBytes("BytesField_1"));
    assertFalse(rs.getBoolean("BooleanField_1"));

    assertTrue(rs.next()); // second row
    // second row is non null, comparing the values
    assertEquals("StringValue1", rs.getString("StringField"));
    assertEquals(0.3333333333333333d, rs.getDouble("BigNumericField"), 1e-9);
    assertFalse(rs.getBoolean("BooleanField"));
    assertNotNull(rs.getBytes("BytesField"));
    assertEquals(1, rs.getInt("IntegerField"));
    assertEquals(1534680695123L, rs.getTimestamp("TimestampField").getTime());
    assertEquals(java.sql.Date.valueOf("2018-08-19"), rs.getDate("DateField"));
    assertEquals(10.1d, rs.getDouble("FloatField"), 1e-9);
    assertEquals(100.0d, rs.getDouble("NumericField"), 1e-9);
    assertEquals(Time.valueOf(LocalTime.of(12, 11, 35, 123456)), rs.getTime("TimeField"));
    assertEquals("2018-08-19T12:11:35.123456", rs.getString("DateTimeField"));
    assertEquals("POINT(-122.35022 47.649154)", rs.getString("GeographyField"));
    assertNotNull(rs.getBytes("BytesField_1"));
    assertTrue(rs.getBoolean("BooleanField_1"));
    assertTrue(
        rs.getObject("IntegerArrayField") instanceof com.google.cloud.bigquery.FieldValueList);
    FieldValueList integerArrayFieldValue =
        (com.google.cloud.bigquery.FieldValueList) rs.getObject("IntegerArrayField");
    assertEquals(4, integerArrayFieldValue.size()); // Array has 4 elements
    assertEquals(3, (integerArrayFieldValue.get(2).getNumericValue()).intValue());
    List<FieldValue> integerArrayFieldValueList =
        (List<FieldValue>) rs.getArray("IntegerArrayField").getArray();
    assertEquals(4, integerArrayFieldValueList.size());
    assertEquals(3, integerArrayFieldValueList.get(2).getNumericValue().intValue());

    assertFalse(rs.next()); // no 3rd row in the table
  }

  @Test
  void testExecuteSelectSinglePageTableRowWithReadAPI() throws SQLException {
    String query =
        "select StringField,  BigNumericField, BooleanField, BytesField, IntegerField,"
            + " TimestampField, FloatField, NumericField, TimeField, DateField,  DateTimeField ,"
            + " GeographyField, RecordField.BytesField, RecordField.BooleanField, IntegerArrayField"
            + " from "
            + TABLE_ID_FAST_QUERY_BQ_RESULTSET.getTable()
            + " order by TimestampField";
    ConnectionSettings connectionSettings =
        ConnectionSettings.newBuilder()
            .setDefaultDataset(DatasetId.of(DATASET))
            .setUseReadAPI(true)
            .setMinResultSize(1)
            .setTotalToPageRowCountRatio(1)
            .build();
    Connection connection = bigquery.createConnection(connectionSettings);
    BigQueryResult bigQueryResult = connection.executeSelect(query);
    assertTrue(bigQueryResult.getBigQueryResultStats().getQueryStatistics().getUseReadApi());
    ResultSet rs = bigQueryResult.getResultSet();
    Schema sc = bigQueryResult.getSchema();

    assertEquals(BQ_RESULTSET_EXPECTED_SCHEMA, sc); // match the schema
    assertEquals(2, bigQueryResult.getTotalRows()); // Expecting 2 rows

    assertTrue(rs.next()); // first row
    // checking for the null or 0 column values
    assertNull(rs.getString("StringField"));
    assertEquals(0.0d, rs.getDouble("BigNumericField"), 1e-9);
    assertFalse(rs.getBoolean("BooleanField"));
    assertNull(rs.getBytes("BytesField"));
    assertEquals(0, rs.getInt("IntegerField"));
    assertNull(rs.getTimestamp("TimestampField"));
    assertNull(rs.getDate("DateField"));
    assertEquals(0.0d, rs.getDouble("FloatField"), 1e-9);
    assertEquals(0.0d, rs.getDouble("NumericField"), 1e-9);
    assertNull(rs.getTime("TimeField"));
    assertNull(rs.getString("DateTimeField"));
    assertNull(rs.getString("GeographyField"));
    assertNull(rs.getBytes("BytesField_1"));
    assertFalse(rs.getBoolean("BooleanField_1"));

    assertTrue(rs.next()); // second row
    // second row is non null, comparing the values
    assertEquals("StringValue1", rs.getString("StringField"));
    assertEquals(0.3333333333333333d, rs.getDouble("BigNumericField"), 1e-9);
    assertFalse(rs.getBoolean("BooleanField"));
    assertNotNull(rs.getBytes("BytesField"));
    assertEquals(1, rs.getInt("IntegerField"));
    assertEquals(1534680695123L, rs.getTimestamp("TimestampField").getTime());
    assertEquals(java.sql.Date.valueOf("2018-08-19"), rs.getDate("DateField"));
    assertEquals(10.1d, rs.getDouble("FloatField"), 1e-9);
    assertEquals(100.0d, rs.getDouble("NumericField"), 1e-9);
    assertEquals(
        Time.valueOf(LocalTime.of(12, 11, 35, 123456)).toString(),
        rs.getTime("TimeField").toString());
    assertEquals("2018-08-19T12:11:35.123456", rs.getString("DateTimeField"));
    assertEquals("POINT(-122.35022 47.649154)", rs.getString("GeographyField"));
    assertNotNull(rs.getBytes("BytesField_1"));
    assertTrue(rs.getBoolean("BooleanField_1"));
    List<BigDecimal> integerArray = (List<BigDecimal>) rs.getArray("IntegerArrayField").getArray();
    assertEquals(4, integerArray.size());
    assertEquals(3, integerArray.get(2).intValue());

    assertFalse(rs.next()); // no 3rd row in the table
  }

  @Test
  void testConnectionClose() throws SQLException {
    String query =
        "SELECT date, county, state_name, confirmed_cases, deaths FROM "
            + TABLE_ID_LARGE.getTable()
            + " where date is not null and county is not null and state_name is not null order by"
            + " date limit 300000";
    ConnectionSettings connectionSettings =
        ConnectionSettings.newBuilder()
            .setDefaultDataset(DatasetId.of(DATASET))
            .setNumBufferedRows(10000) // page size
            .build();
    Connection connection = bigquery.createConnection(connectionSettings);
    BigQueryResult bigQueryResult = connection.executeSelect(query);
    ResultSet rs = bigQueryResult.getResultSet();
    int cnt = 0;
    while (rs.next()) {
      ++cnt;
      if (cnt == 57000) { // breaking at 57000th record, query reads 300K
        assertTrue(connection.close()); // we should be able to cancel the connection
      }
    }
    assertTrue(cnt < 100000); // Extra records are still read even after canceling, as
    // the backgrounds threads are still active while the interrupt occurs and the
    // buffer and pageCache are cleared
  }

  @Test
  void testBQResultSetPagination() throws SQLException {
    String query =
        "SELECT date, county, state_name, confirmed_cases, deaths FROM "
            + TABLE_ID_LARGE.getTable()
            + " where date is not null and county is not null and state_name is not null order by"
            + " date limit 300000";
    ConnectionSettings connectionSettings =
        ConnectionSettings.newBuilder()
            .setDefaultDataset(DatasetId.of(DATASET))
            .setNumBufferedRows(10000) // page size
            .build();
    Connection connection = bigquery.createConnection(connectionSettings);
    BigQueryResult bigQueryResult = connection.executeSelect(query);
    ResultSet rs = bigQueryResult.getResultSet();
    int cnt = 0;
    while (rs.next()) { // pagination starts after approx 120,000 records
      assertNotNull(rs.getDate(0));
      assertNotNull(rs.getString(1));
      assertNotNull(rs.getString(2));
      assertTrue(rs.getInt(3) >= 0);
      assertTrue(rs.getInt(4) >= 0);
      ++cnt;
    }
    assertEquals(300000, cnt); // total 300000 rows should be read
  }

  @Test
  void testReadAPIIterationAndOrder()
      throws SQLException { // use read API to read 300K records and check the order
    String query =
        "SELECT date, county, state_name, confirmed_cases, deaths FROM "
            + TABLE_ID_LARGE.getTable()
            + " where date is not null and county is not null and state_name is not null order by"
            + " confirmed_cases asc limit 300000";

    ConnectionSettings connectionSettings =
        ConnectionSettings.newBuilder()
            .setDefaultDataset(DatasetId.of(DATASET))
            .setPriority(
                QueryJobConfiguration.Priority
                    .INTERACTIVE) // required for this integration test so that isFastQuerySupported
            // returns false
            .build();
    Connection connection = bigquery.createConnection(connectionSettings);
    BigQueryResult bigQueryResult = connection.executeSelect(query);
    ResultSet rs = bigQueryResult.getResultSet();
    int cnt = 0;
    int lasConfirmedCases = Integer.MIN_VALUE;
    while (rs.next()) { // pagination starts after approx 120,000 records
      assertNotNull(rs.getDate(0));
      assertNotNull(rs.getString(1));
      assertNotNull(rs.getString(2));
      assertTrue(rs.getInt(3) >= 0);
      assertTrue(rs.getInt(4) >= 0);

      // check if the records are sorted
      assertTrue(rs.getInt(3) >= lasConfirmedCases);
      lasConfirmedCases = rs.getInt(3);
      ++cnt;
    }
    assertEquals(300000, cnt); // total 300000 rows should be read
    connection.close();
  }

  @Test
  void testReadAPIIterationAndOrderAsync()
      throws SQLException,
          ExecutionException,
          InterruptedException { // use read API to read 300K records and check the order
    String query =
        "SELECT date, county, state_name, confirmed_cases, deaths / 10 FROM "
            + TABLE_ID_LARGE.getTable()
            + " where date is not null and county is not null and state_name is not null order by"
            + " confirmed_cases asc limit 300000";

    ConnectionSettings connectionSettings =
        ConnectionSettings.newBuilder()
            .setDefaultDataset(DatasetId.of(DATASET))
            .setPriority(
                QueryJobConfiguration.Priority
                    .INTERACTIVE) // required for this integration test so that isFastQuerySupported
            // returns false
            .build();
    Connection connection = bigquery.createConnection(connectionSettings);

    ListenableFuture<ExecuteSelectResponse> executeSelectFut = connection.executeSelectAsync(query);
    ExecuteSelectResponse exSelRes = executeSelectFut.get();
    BigQueryResult bigQueryResult = exSelRes.getResultSet();
    ResultSet rs = bigQueryResult.getResultSet();
    int cnt = 0;
    int lasConfirmedCases = Integer.MIN_VALUE;
    while (rs.next()) { // pagination starts after approx 120,000 records
      assertNotNull(rs.getDate(0));
      assertNotNull(rs.getString(1));
      assertNotNull(rs.getString(2));
      assertTrue(rs.getInt(3) >= 0);
      assertTrue(rs.getDouble(3) >= 0);
      assertTrue(rs.getDouble(4) >= 0);

      // check if the records are sorted
      assertTrue(rs.getInt(3) >= lasConfirmedCases);
      lasConfirmedCases = rs.getInt(3);
      ++cnt;
    }
    assertEquals(300000, cnt); // total 300000 rows should be read
    connection.close();
  }

  @Test
  // Cancel the future and check if the operations got cancelled. Tests the wiring of future
  // callback.
  // TODO(prasmish): Remove this test case if it turns out to be flaky, as expecting the process to
  // be uncompleted in 1000ms is nondeterministic! Though very likely it won't be complete in the
  // specified amount of time
  void testExecuteSelectAsyncCancel()
      throws SQLException,
          ExecutionException,
          InterruptedException { // use read API to read 300K records and check the order
    String query =
        "SELECT date, county, state_name, confirmed_cases, deaths FROM "
            + TABLE_ID_LARGE.getTable()
            + " where date is not null and county is not null and state_name is not null order by"
            + " confirmed_cases asc limit 300000";

    ConnectionSettings connectionSettings =
        ConnectionSettings.newBuilder()
            .setDefaultDataset(DatasetId.of(DATASET))
            .setPriority(
                QueryJobConfiguration.Priority
                    .INTERACTIVE) // required for this integration test so that isFastQuerySupported
            // returns false
            .build();
    Connection connection = bigquery.createConnection(connectionSettings);

    ListenableFuture<ExecuteSelectResponse> executeSelectFut = connection.executeSelectAsync(query);

    // Cancel the future with 1000ms delay
    Thread testCloseAsync =
        new Thread(
            () -> {
              try {
                Thread.sleep(1000);
                executeSelectFut.cancel(true);
              } catch (InterruptedException e) {
                assertNotNull(e);
              }
            });
    testCloseAsync.start();

    assertThrows(CancellationException.class, executeSelectFut::get);
  }

  @Test
  // Timeouts the future and check if the operations got cancelled.
  // TODO(prasmish): Remove this test case if it turns out to be flaky, as expecting the process to
  // be uncompleted in 1000ms is nondeterministic! Though very likely it won't be complete in the
  // specified amount of time
  void testExecuteSelectAsyncTimeout()
      throws SQLException,
          ExecutionException,
          InterruptedException { // use read API to read 300K records and check the order
    String query =
        "SELECT date, county, state_name, confirmed_cases, deaths FROM "
            + TABLE_ID_LARGE.getTable()
            + " where date is not null and county is not null and state_name is not null order by"
            + " confirmed_cases asc limit 300000";

    ConnectionSettings connectionSettings =
        ConnectionSettings.newBuilder()
            .setDefaultDataset(DatasetId.of(DATASET))
            .setPriority(
                QueryJobConfiguration.Priority
                    .INTERACTIVE) // required for this integration test so that isFastQuerySupported
            // returns false
            .build();
    Connection connection = bigquery.createConnection(connectionSettings);

    ListenableFuture<ExecuteSelectResponse> executeSelectFut = connection.executeSelectAsync(query);

    try {
      executeSelectFut.get(1000, TimeUnit.MILLISECONDS);
      fail(); // this line should not be reached
    } catch (CancellationException | TimeoutException e) {
      assertNotNull(e);
    }
  }

  @Test
  void testExecuteSelectWithNamedQueryParametersAsync()
      throws BigQuerySQLException, ExecutionException, InterruptedException {
    String query =
        "SELECT TimestampField, StringField, BooleanField FROM "
            + TABLE_ID.getTable()
            + " WHERE StringField = @stringParam"
            + " AND IntegerField IN UNNEST(@integerList)";
    QueryParameterValue stringParameter = QueryParameterValue.string("stringValue");
    QueryParameterValue intArrayParameter =
        QueryParameterValue.array(new Integer[] {3, 4}, Integer.class);
    Parameter stringParam =
        Parameter.newBuilder().setName("stringParam").setValue(stringParameter).build();
    Parameter intArrayParam =
        Parameter.newBuilder().setName("integerList").setValue(intArrayParameter).build();

    ConnectionSettings connectionSettings =
        ConnectionSettings.newBuilder().setDefaultDataset(DatasetId.of(DATASET)).build();
    Connection connection = bigquery.createConnection(connectionSettings);
    List<Parameter> parameters = ImmutableList.of(stringParam, intArrayParam);

    ListenableFuture<ExecuteSelectResponse> executeSelectFut =
        connection.executeSelectAsync(query, parameters);
    ExecuteSelectResponse exSelRes = executeSelectFut.get();
    BigQueryResult rs = exSelRes.getResultSet();
    assertEquals(2, rs.getTotalRows());
  }

  // Ref: https://github.com/googleapis/java-bigquery/issues/2070. Adding a pre-submit test to see
  // if bigquery.createConnection() returns null
  @Test
  void testCreateDefaultConnection() throws BigQuerySQLException {
    Connection connection = bigquery.createConnection();
    assertNotNull(connection, "bigquery.createConnection() returned null");
    assertTrue(connection.close());
  }

  @Test
  void testReadAPIConnectionMultiClose()
      throws
          SQLException { // use read API to read 300K records, then closes the connection. This test
    // repeats it multiple times and assets if the connection was closed
    String query =
        "SELECT date, county, state_name, confirmed_cases, deaths FROM "
            + TABLE_ID_LARGE.getTable()
            + " where date is not null and county is not null and state_name is not null order by"
            + " confirmed_cases asc limit 300000";

    ConnectionSettings connectionSettings =
        ConnectionSettings.newBuilder()
            .setDefaultDataset(DatasetId.of(DATASET))
            .setPriority(
                QueryJobConfiguration.Priority
                    .INTERACTIVE) // required for this integration test so that isFastQuerySupported
            // returns false
            .build();
    int closeCnt = 0, runCnt = 3;
    for (int run = 0; run < runCnt; run++) {
      Connection connection = bigquery.createConnection(connectionSettings);
      BigQueryResult bigQueryResult = connection.executeSelect(query);
      ResultSet rs = bigQueryResult.getResultSet();
      int cnt = 0;
      while (rs.next()) { // pagination starts after approx 120,000 records
        assertNotNull(rs.getDate(0));
        ++cnt;
      }
      assertEquals(300000, cnt); // total 300000 rows should be read
      assertTrue(connection.close()); // check if connection closed
      closeCnt++;
    }
    assertEquals(
        closeCnt, runCnt); // check if the connection closed for the required number of times
  }

  @Test
  void testExecuteSelectSinglePageTableRowColInd() throws SQLException {
    String query =
        "select StringField,  BigNumericField, BooleanField, BytesField, IntegerField,"
            + " TimestampField, FloatField, NumericField, TimeField, DateField,  DateTimeField ,"
            + " GeographyField, RecordField.BytesField, RecordField.BooleanField, IntegerArrayField"
            + " from "
            + TABLE_ID_FAST_QUERY_BQ_RESULTSET.getTable()
            + " order by TimestampField";
    /*
    Column Index mapping for ref:
    StringField,  0    BigNumericField, 1    BooleanField,  2   BytesField,  3    IntegerField, 4   TimestampField, 5   FloatField, " 6
    NumericField, 7    TimeField, 8     DateField,  9    DateTimeField , 10   GeographyField, 11    RecordField.BytesField, 12     RecordField.BooleanField, 13   IntegerArrayField 14
         */
    ConnectionSettings connectionSettings =
        ConnectionSettings.newBuilder().setDefaultDataset(DatasetId.of(DATASET)).build();
    Connection connection = bigquery.createConnection(connectionSettings);
    BigQueryResult bigQueryResult = connection.executeSelect(query);
    ResultSet rs = bigQueryResult.getResultSet();
    Schema sc = bigQueryResult.getSchema();

    assertEquals(BQ_RESULTSET_EXPECTED_SCHEMA, sc); // match the schema
    assertEquals(2, bigQueryResult.getTotalRows()); // Expecting 2 rows
    while (rs.next()) {
      assertEquals(rs.getString(0), rs.getString("StringField"));
      assertEquals(rs.getDouble(1), rs.getDouble("BigNumericField"), 1e-9);
      assertEquals(rs.getBoolean(2), rs.getBoolean("BooleanField"));
      if (rs.getBytes(3) == null) { // both overloads should be null
        assertEquals(rs.getBytes(3), rs.getBytes("BytesField"));
      } else { // value in String representation should be the same
        assertEquals(
            new String(rs.getBytes(3), StandardCharsets.UTF_8),
            new String(rs.getBytes("BytesField"), StandardCharsets.UTF_8));
      }
      assertEquals(rs.getInt(4), rs.getInt("IntegerField"));
      assertEquals(rs.getTimestamp(5), rs.getTimestamp("TimestampField"));
      assertEquals(rs.getDate(9), rs.getDate("DateField"));
      assertEquals(rs.getDouble("FloatField"), rs.getDouble(6), 1e-9);
      assertEquals(rs.getDouble("NumericField"), rs.getDouble(7), 1e-9);
      assertEquals(rs.getTime(8), rs.getTime("TimeField"));
      assertEquals(rs.getString(10), rs.getString("DateTimeField"));
      assertEquals(rs.getString(11), rs.getString("GeographyField"));
      if (rs.getBytes(12) == null) { // both overloads should be null
        assertEquals(rs.getBytes(12), rs.getBytes("BytesField_1"));
      } else { // value in String representation should be the same
        assertEquals(
            new String(rs.getBytes(12), StandardCharsets.UTF_8),
            new String(rs.getBytes("BytesField_1"), StandardCharsets.UTF_8));
      }
      assertEquals(rs.getBoolean(13), rs.getBoolean("BooleanField_1"));
      assertTrue(
          rs.getObject("IntegerArrayField") instanceof com.google.cloud.bigquery.FieldValueList);
      FieldValueList integerArrayFieldValue =
          (com.google.cloud.bigquery.FieldValueList) rs.getObject("IntegerArrayField");
      assertTrue(rs.getObject(14) instanceof com.google.cloud.bigquery.FieldValueList);
      FieldValueList integerArrayFieldValueColInd =
          (com.google.cloud.bigquery.FieldValueList) rs.getObject(14);
      assertEquals(
          integerArrayFieldValue.size(),
          integerArrayFieldValueColInd.size()); // Array has 4 elements
      if (integerArrayFieldValue.size() == 4) { // as we are picking the third index
        assertEquals(
            (integerArrayFieldValue.get(2).getNumericValue()).intValue(),
            (integerArrayFieldValueColInd.get(2).getNumericValue()).intValue());
      }

      List<FieldValue> integerArrayFieldValueList =
          (List<FieldValue>) rs.getArray("IntegerArrayField").getArray();
      List<FieldValue> integerArrayFieldValueListColInd =
          (List<FieldValue>) rs.getArray(14).getArray();
      assertEquals(
          integerArrayFieldValueList.size(),
          integerArrayFieldValueListColInd.size()); // Array has 4 elements
      if (integerArrayFieldValueList.size() == 4) { // as we are picking the third index
        assertEquals(
            (integerArrayFieldValueList.get(2).getNumericValue()).intValue(),
            (integerArrayFieldValueListColInd.get(2).getNumericValue()).intValue());
      }
    }
  }

  @Test
  void testExecuteSelectStruct() throws SQLException {
    String query = "select (STRUCT(\"Vancouver\" as city, 5 as years)) as address";
    ConnectionSettings connectionSettings =
        ConnectionSettings.newBuilder().setDefaultDataset(DatasetId.of(DATASET)).build();
    Connection connection = bigquery.createConnection(connectionSettings);
    BigQueryResult bigQueryResult = connection.executeSelect(query);
    assertEquals(1, bigQueryResult.getTotalRows());

    Schema schema = bigQueryResult.getSchema();
    assertEquals("address", schema.getFields().get(0).getName());
    assertEquals(Field.Mode.NULLABLE, schema.getFields().get(0).getMode());
    // Backend is currently returning LegacySQLTypeName. Tracking bug: b/202977620
    assertEquals(LegacySQLTypeName.RECORD, schema.getFields().get(0).getType());
    assertEquals("city", schema.getFields().get(0).getSubFields().get(0).getName());
    assertEquals(
        LegacySQLTypeName.STRING, schema.getFields().get(0).getSubFields().get(0).getType());
    assertEquals(Field.Mode.NULLABLE, schema.getFields().get(0).getSubFields().get(0).getMode());
    assertEquals("years", schema.getFields().get(0).getSubFields().get(1).getName());
    assertEquals(
        LegacySQLTypeName.INTEGER, schema.getFields().get(0).getSubFields().get(1).getType());
    assertEquals(Field.Mode.NULLABLE, schema.getFields().get(0).getSubFields().get(1).getMode());

    ResultSet rs = bigQueryResult.getResultSet();
    assertTrue(rs.next());
    FieldValueList addressFieldValue =
        (com.google.cloud.bigquery.FieldValueList) rs.getObject("address");
    assertEquals(rs.getObject("address"), rs.getObject(0));
    assertEquals("Vancouver", addressFieldValue.get(0).getStringValue());
    assertEquals(5, addressFieldValue.get(1).getLongValue());
    assertFalse(rs.next()); // only 1 row of data
  }

  @Test
  void testExecuteSelectStructSubField() throws SQLException {
    String query =
        "select address.city from (select (STRUCT(\"Vancouver\" as city, 5 as years)) as address)";
    ConnectionSettings connectionSettings =
        ConnectionSettings.newBuilder().setDefaultDataset(DatasetId.of(DATASET)).build();
    Connection connection = bigquery.createConnection(connectionSettings);
    BigQueryResult bigQueryResult = connection.executeSelect(query);
    assertEquals(1, bigQueryResult.getTotalRows());

    Schema schema = bigQueryResult.getSchema();
    assertEquals("city", schema.getFields().get(0).getName());
    assertEquals(Field.Mode.NULLABLE, schema.getFields().get(0).getMode());
    // Backend is currently returning LegacySQLTypeName. Tracking bug: b/202977620
    assertEquals(LegacySQLTypeName.STRING, schema.getFields().get(0).getType());
    assertNull(
        schema.getFields().get(0).getSubFields()); // this is a String field without any subfields

    ResultSet rs = bigQueryResult.getResultSet();
    assertTrue(rs.next());
    String cityFieldValue = rs.getString("city");
    assertEquals(rs.getString("city"), rs.getObject(0));
    assertEquals("Vancouver", cityFieldValue);
    assertFalse(rs.next()); // only 1 row of data
  }

  @Test
  void testExecuteSelectArray() throws SQLException {
    String query = "SELECT [1,2,3]";
    ConnectionSettings connectionSettings =
        ConnectionSettings.newBuilder().setDefaultDataset(DatasetId.of(DATASET)).build();
    Connection connection = bigquery.createConnection(connectionSettings);
    BigQueryResult bigQueryResult = connection.executeSelect(query);
    assertEquals(1, bigQueryResult.getTotalRows());

    Schema schema = bigQueryResult.getSchema();
    assertEquals("f0_", schema.getFields().get(0).getName());
    assertEquals(Field.Mode.REPEATED, schema.getFields().get(0).getMode());
    assertEquals(LegacySQLTypeName.INTEGER, schema.getFields().get(0).getType());
    assertNull(schema.getFields().get(0).getSubFields()); // no subfields for Integers

    ResultSet rs = bigQueryResult.getResultSet();
    assertTrue(rs.next());
    FieldValueList arrayFieldValue = (com.google.cloud.bigquery.FieldValueList) rs.getObject(0);
    assertEquals(1, arrayFieldValue.get(0).getLongValue());
    assertEquals(2, arrayFieldValue.get(1).getLongValue());
    assertEquals(3, arrayFieldValue.get(2).getLongValue());
  }

  @Test
  void testExecuteSelectArrayOfStruct() throws SQLException {
    String query =
        "SELECT [STRUCT(\"Vancouver\" as city, 5 as years), STRUCT(\"Boston\" as city, 10 as"
            + " years)]";
    ConnectionSettings connectionSettings =
        ConnectionSettings.newBuilder().setDefaultDataset(DatasetId.of(DATASET)).build();
    Connection connection = bigquery.createConnection(connectionSettings);
    BigQueryResult bigQueryResult = connection.executeSelect(query);
    assertEquals(1, bigQueryResult.getTotalRows());

    Schema schema = bigQueryResult.getSchema();
    assertEquals("f0_", schema.getFields().get(0).getName());
    assertEquals(Field.Mode.REPEATED, schema.getFields().get(0).getMode());
    // Backend is currently returning LegacySQLTypeName. Tracking bug: b/202977620
    // Verify the field metadata of the two subfields of the struct
    assertEquals(LegacySQLTypeName.RECORD, schema.getFields().get(0).getType());
    assertEquals("city", schema.getFields().get(0).getSubFields().get(0).getName());
    assertEquals(
        LegacySQLTypeName.STRING, schema.getFields().get(0).getSubFields().get(0).getType());
    assertEquals(Field.Mode.NULLABLE, schema.getFields().get(0).getSubFields().get(0).getMode());
    assertEquals("years", schema.getFields().get(0).getSubFields().get(1).getName());
    assertEquals(
        LegacySQLTypeName.INTEGER, schema.getFields().get(0).getSubFields().get(1).getType());
    assertEquals(Field.Mode.NULLABLE, schema.getFields().get(0).getSubFields().get(1).getMode());

    ResultSet rs = bigQueryResult.getResultSet();
    assertTrue(rs.next());
    FieldValueList arrayOfStructFieldValue =
        (com.google.cloud.bigquery.FieldValueList) rs.getObject(0);
    // Verify the values of the two structs in the array
    assertEquals(Attribute.RECORD, arrayOfStructFieldValue.get(0).getAttribute());
    assertEquals(
        "Vancouver", arrayOfStructFieldValue.get(0).getRecordValue().get(0).getStringValue());
    assertEquals(5, arrayOfStructFieldValue.get(0).getRecordValue().get(1).getLongValue());
    assertEquals(Attribute.RECORD, arrayOfStructFieldValue.get(1).getAttribute());
    assertEquals("Boston", arrayOfStructFieldValue.get(1).getRecordValue().get(0).getStringValue());
    assertEquals(10, arrayOfStructFieldValue.get(1).getRecordValue().get(1).getLongValue());
  }

  /* TODO(prasmish): replicate the entire test case for executeSelect */
  @Test
  void testFastQueryMultipleRuns() throws InterruptedException {
    String query =
        "SELECT TimestampField, StringField, BooleanField FROM " + TABLE_ID_FAST_QUERY.getTable();
    QueryJobConfiguration config =
        QueryJobConfiguration.newBuilder(query).setDefaultDataset(DatasetId.of(DATASET)).build();
    TableResult result = bigquery.query(config);
    assertNotNull(result.getJobId());
    assertEquals(QUERY_RESULT_SCHEMA, result.getSchema());
    assertEquals(2, result.getTotalRows());
    assertNull(result.getNextPage());
    assertNull(result.getNextPageToken());
    assertFalse(result.hasNextPage());

    // running the same QueryJobConfiguration with the same query again
    TableResult result1Duplicate = bigquery.query(config);
    assertNotNull(result1Duplicate.getJobId());
    assertNotEquals(result.getJobId(), result1Duplicate.getJobId());
    assertEquals(QUERY_RESULT_SCHEMA, result1Duplicate.getSchema());
    assertEquals(2, result.getTotalRows());
    assertNull(result1Duplicate.getNextPage());
    assertNull(result1Duplicate.getNextPageToken());
    assertFalse(result1Duplicate.hasNextPage());

    // running a new QueryJobConfiguration with the same query
    QueryJobConfiguration config2 =
        QueryJobConfiguration.newBuilder(query).setDefaultDataset(DatasetId.of(DATASET)).build();
    TableResult result2 = bigquery.query(config2);
    assertNotNull(result2.getJobId());
    assertEquals(QUERY_RESULT_SCHEMA, result2.getSchema());
    assertEquals(2, result2.getTotalRows());
    assertNull(result2.getNextPage());
    assertNull(result2.getNextPageToken());
    assertFalse(result2.hasNextPage());
  }

  /* TODO(prasmish): replicate the entire test case for executeSelect */
  @Test
  void testFastQuerySinglePageDuplicateRequestIds() throws InterruptedException {
    String query =
        "SELECT TimestampField, StringField, BooleanField FROM " + TABLE_ID_FAST_QUERY.getTable();
    QueryJobConfiguration config =
        QueryJobConfiguration.newBuilder(query).setDefaultDataset(DatasetId.of(DATASET)).build();
    TableResult result = bigquery.query(config);
    assertNotNull(result.getJobId());
    assertEquals(QUERY_RESULT_SCHEMA, result.getSchema());
    assertEquals(2, result.getTotalRows());
    assertNull(result.getNextPage());
    assertNull(result.getNextPageToken());
    assertFalse(result.hasNextPage());

    TableResult result1 = bigquery.query(config);
    assertNotNull(result1.getJobId());
    assertEquals(QUERY_RESULT_SCHEMA, result1.getSchema());
    assertEquals(2, result1.getTotalRows());
    assertNull(result1.getNextPage());
    assertNull(result1.getNextPageToken());
    assertFalse(result1.hasNextPage());

    config.toBuilder().setQuery(query).build();
    TableResult result2 = bigquery.query(config);
    assertNotNull(result2.getJobId());
    assertEquals(QUERY_RESULT_SCHEMA, result2.getSchema());
    assertEquals(2, result2.getTotalRows());
    assertNull(result2.getNextPage());
    assertNull(result2.getNextPageToken());
    assertFalse(result2.hasNextPage());
  }

  /* TODO(prasmish): replicate the entire test case for executeSelect */
  @Test
  void testFastSQLQuery() throws InterruptedException {
    String query =
        "SELECT TimestampField, StringField, BooleanField FROM " + TABLE_ID_FAST_QUERY.getTable();
    QueryJobConfiguration config =
        QueryJobConfiguration.newBuilder(query).setDefaultDataset(DatasetId.of(DATASET)).build();
    TableResult result = bigquery.query(config);
    assertNotNull(result.getJobId());
    assertEquals(QUERY_RESULT_SCHEMA, result.getSchema());
    assertEquals(2, result.getTotalRows());
    assertNull(result.getNextPage());
    assertNull(result.getNextPageToken());
    assertFalse(result.hasNextPage());
    // Verify correctness of table content
    for (FieldValueList row : result.getValues()) {
      FieldValue timestampCell = row.get(0);
      assertEquals(timestampCell, row.get("TimestampField"));
      FieldValue stringCell = row.get(1);
      assertEquals(stringCell, row.get("StringField"));
      FieldValue booleanCell = row.get(2);
      assertEquals(booleanCell, row.get("BooleanField"));
      assertEquals(FieldValue.Attribute.PRIMITIVE, timestampCell.getAttribute());
      assertEquals(FieldValue.Attribute.PRIMITIVE, stringCell.getAttribute());
      assertEquals(FieldValue.Attribute.PRIMITIVE, booleanCell.getAttribute());
      assertEquals(1408452095220000L, timestampCell.getTimestampValue());
      assertEquals("stringValue", stringCell.getStringValue());
      assertFalse(booleanCell.getBooleanValue());
    }
  }

  @Test
  void testProjectIDFastSQLQueryWithJobId() {
    String invalidProjectId = generateRandomName("RANDOM_PROJECT_").replace('-', '_');
    String query =
        "SELECT TimestampField, StringField, BooleanField FROM " + TABLE_ID_FAST_QUERY.getTable();
    // With incorrect projectID in jobid
    // The job will be created with the specified(incorrect) projectID
    // hence failing the operation
    JobId jobIdWithProjectId = JobId.newBuilder().setProject(invalidProjectId).build();
    QueryJobConfiguration configSelect =
        QueryJobConfiguration.newBuilder(query).setDefaultDataset(DatasetId.of(DATASET)).build();
    BigQueryException bqException =
        assertThrows(
            BigQueryException.class, () -> bigquery.query(configSelect, jobIdWithProjectId));
    assertEquals(400, bqException.getCode());
  }

  @Test
  void testLocationFastSQLQueryWithJobId() throws InterruptedException {
    TableId tableIdFastQueryUk = TableId.of(UK_DATASET, "fastquery_testing_table");
    DatasetInfo infoUK =
        DatasetInfo.newBuilder(UK_DATASET)
            .setDescription(DESCRIPTION)
            .setLocation("europe-west1")
            .setLabels(LABELS)
            .build();
    globalBigQuery.create(infoUK);

    TableDefinition tableDefinition = StandardTableDefinition.of(SIMPLE_SCHEMA);
    TableInfo tableInfo = TableInfo.newBuilder(tableIdFastQueryUk, tableDefinition).build();
    globalBigQuery.create(tableInfo);

    String insert =
        "INSERT " + UK_DATASET + "." + tableIdFastQueryUk.getTable() + " VALUES('Anna');";

    QueryJobConfiguration config =
        QueryJobConfiguration.newBuilder(insert)
            .setDefaultDataset(DatasetId.of(UK_DATASET))
            .build();
    TableResult result = globalBigQuery.query(config);
    assertNotNull(result.getJobId());
    assertEquals(SIMPLE_SCHEMA, result.getSchema());
    // Use `getNumDmlAffectedRows()` for DML operations
    Job queryJob = globalBigQuery.getJob(result.getJobId());
    queryJob = queryJob.waitFor();
    assertNull(
        queryJob.getStatus().getError(),
        "Job failed with error: " + queryJob.getStatus().getError());

    JobStatistics.QueryStatistics statistics = queryJob.getStatistics();
    assertNotNull(
        statistics.getNumDmlAffectedRows(), "DML affected rows statistics should not be null");
    assertEquals(1L, statistics.getNumDmlAffectedRows().longValue());

    // Verify correctness of table content
    for (FieldValueList row : result.getValues()) {
      FieldValue stringCell = row.get(0);
      assertEquals(stringCell, row.get("StringField"));
      assertEquals("Anna", stringCell.getStringValue());
    }
    // With incorrect location in jobid
    // The job will be created with the specified(incorrect) location
    // hence failing the operation
    String query = "SELECT StringField FROM " + tableIdFastQueryUk.getTable();
    JobId jobIdWithLocation = JobId.newBuilder().setLocation("us-west1").build();
    QueryJobConfiguration configSelect =
        QueryJobConfiguration.newBuilder(query).setDefaultDataset(DatasetId.of(UK_DATASET)).build();
    try {
      globalBigQuery.query(configSelect, jobIdWithLocation);
    } catch (BigQueryException exception) {
      assertTrue(exception.getMessage().contains("Not found"));
      assertEquals(BigQueryException.class, exception.getClass());
    }

    // Without location in jobID, the query job defaults to the location of the dataset
    JobId jobIdNoLocation = JobId.newBuilder().build();
    QueryJobConfiguration configNoLocation =
        QueryJobConfiguration.newBuilder(query).setDefaultDataset(DatasetId.of(UK_DATASET)).build();
    TableResult resultNoLocation = globalBigQuery.query(configNoLocation, jobIdNoLocation);
    for (FieldValueList row : resultNoLocation.getValues()) {
      FieldValue stringCell = row.get(0);
      assertEquals(stringCell, row.get("StringField"));
      assertEquals("Anna", stringCell.getStringValue());
    }
  }

  /* TODO(prasmish): replicate the entire test case for executeSelect */
  @Test
  void testFastSQLQueryMultiPage() throws InterruptedException {
    String query =
        "SELECT date, county, state_name, county_fips_code, confirmed_cases, deaths FROM "
            + TABLE_ID_LARGE.getTable();
    QueryJobConfiguration config =
        QueryJobConfiguration.newBuilder(query).setDefaultDataset(DatasetId.of(DATASET)).build();
    TableResult result = bigquery.query(config);
    assertNotNull(result.getJobId());
    assertEquals(LARGE_TABLE_SCHEMA, result.getSchema());
    assertEquals(313348, result.getTotalRows());
    assertNotNull(result.getNextPage());
    assertNotNull(result.getNextPageToken());
    assertTrue(result.hasNextPage());

    TableResult result1 = bigquery.query(config);
    assertNotNull(result1.getJobId());
    assertEquals(LARGE_TABLE_SCHEMA, result.getSchema());
    assertEquals(313348, result.getTotalRows());
    assertNotNull(result1.getNextPage());
    assertNotNull(result1.getNextPageToken());
    assertTrue(result1.hasNextPage());

    config.toBuilder().setQuery(query).build();
    TableResult result2 = bigquery.query(config);
    assertNotNull(result2.getJobId());
    assertEquals(LARGE_TABLE_SCHEMA, result2.getSchema());
    assertEquals(313348, result2.getTotalRows());
    assertNotNull(result2.getNextPage());
    assertNotNull(result2.getNextPageToken());
    assertTrue(result2.hasNextPage());
  }

  @Test
  void testFastDMLQuery() throws InterruptedException {
    // The test runs an update query. Clone the table to ensure that this doesn't impact
    // other tests.
    String tableName = generateRandomName("test_table_fast_query_dml");
    String tableNameFastQuery = TABLE_ID_SIMPLE.getTable();
    String ddlQuery =
        String.format(
            "CREATE OR REPLACE TABLE %s ("
                + "TimestampField TIMESTAMP OPTIONS(description='TimestampDescription'), "
                + "StringField STRING OPTIONS(description='StringDescription'), "
                + "BooleanField BOOLEAN OPTIONS(description='BooleanDescription') "
                + ") AS SELECT DISTINCT * FROM %s",
            tableName, tableNameFastQuery);
    QueryJobConfiguration ddlConfig =
        QueryJobConfiguration.newBuilder(ddlQuery).setDefaultDataset(DatasetId.of(DATASET)).build();
    TableResult result = bigquery.query(ddlConfig);
    assertNotNull(result.getJobId());

    String dmlQuery =
        String.format("UPDATE %s.%s SET StringField = 'hello' WHERE TRUE", DATASET, tableName);
    QueryJobConfiguration dmlConfig = QueryJobConfiguration.newBuilder(dmlQuery).build();
    TableResult resultAfterDML = bigquery.query(dmlConfig);
    assertNotNull(resultAfterDML.getJobId());
    assertEquals(SIMPLE_TABLE_SCHEMA, resultAfterDML.getSchema());
    // Using the job reference on the TableResult, lookup and verify DML statistics.
    Job queryJob = bigquery.getJob(resultAfterDML.getJobId());
    queryJob = queryJob.waitFor();
    JobStatistics.QueryStatistics statistics = queryJob.getStatistics();
    assertEquals(1L, statistics.getNumDmlAffectedRows().longValue());
    assertEquals(1L, statistics.getDmlStats().getUpdatedRowCount().longValue());
  }

  @Test
  void testFastDDLQuery() throws InterruptedException {
    String tableName = generateRandomName("test_table_fast_query_ddl");
    String tableNameFastQuery = TABLE_ID_SIMPLE.getTable();
    String ddlQuery =
        String.format(
            "CREATE OR REPLACE TABLE %s ("
                + "TimestampField TIMESTAMP OPTIONS(description='TimestampDescription'), "
                + "StringField STRING OPTIONS(description='StringDescription'), "
                + "BooleanField BOOLEAN OPTIONS(description='BooleanDescription') "
                + ") AS SELECT * FROM %s",
            tableName, tableNameFastQuery);
    QueryJobConfiguration ddlConfig =
        QueryJobConfiguration.newBuilder(ddlQuery).setDefaultDataset(DatasetId.of(DATASET)).build();
    TableResult result = bigquery.query(ddlConfig);
    assertNotNull(result.getJobId());
    assertEquals(SIMPLE_TABLE_SCHEMA, result.getSchema());
    assertEquals(0, result.getTotalRows());
    // Verify correctness of table content
    String sqlQuery = String.format("SELECT * FROM %s.%s", DATASET, tableName);
    QueryJobConfiguration sqlConfig = QueryJobConfiguration.newBuilder(sqlQuery).build();
    TableResult resultAfterDDL = bigquery.query(sqlConfig);
    assertNotNull(resultAfterDDL.getJobId());
    for (FieldValueList row : resultAfterDDL.getValues()) {
      FieldValue timestampCell = row.get(0);
      assertEquals(timestampCell, row.get("TimestampField"));
      FieldValue stringCell = row.get(1);
      assertEquals(stringCell, row.get("StringField"));
      FieldValue booleanCell = row.get(2);
      assertEquals(booleanCell, row.get("BooleanField"));
      assertEquals(FieldValue.Attribute.PRIMITIVE, timestampCell.getAttribute());
      assertEquals(FieldValue.Attribute.PRIMITIVE, stringCell.getAttribute());
      assertEquals(FieldValue.Attribute.PRIMITIVE, booleanCell.getAttribute());
      assertEquals(1408452095220000L, timestampCell.getTimestampValue());
      assertEquals("stringValue", stringCell.getStringValue());
      assertFalse(booleanCell.getBooleanValue());
    }
  }

  @Test
  void testFastQuerySlowDDL() throws InterruptedException {
    String tempDataset = "slowddlset_" + UUID.randomUUID().toString().replace("-", "_");
    globalBigQuery.create(DatasetInfo.newBuilder(tempDataset).setLocation("US").build());
    try {
      String tableName = generateRandomName("test_table_fast_query_ddl_slow_");
      // This query take more than 10s to run and should fall back on the old query path
      String slowDdlQuery =
          String.format(
              "CREATE OR REPLACE TABLE %s AS SELECT unique_key, agency, complaint_type, descriptor,"
                  + " street_name, city, landmark FROM"
                  + " `bigquery-public-data.new_york.311_service_requests`",
              tableName);
      QueryJobConfiguration ddlConfig =
          QueryJobConfiguration.newBuilder(slowDdlQuery)
              .setDefaultDataset(DatasetId.of(tempDataset))
              .build();
      TableResult result = globalBigQuery.query(ddlConfig);
      assertNotNull(result.getJobId());
      assertEquals(0, result.getTotalRows());
      assertNotNull(result.getSchema());
      // Verify correctness of table content
      String sqlQuery = String.format("SELECT * FROM %s.%s", tempDataset, tableName);
      QueryJobConfiguration sqlConfig = QueryJobConfiguration.newBuilder(sqlQuery).build();
      TableResult resultAfterDDL = globalBigQuery.query(sqlConfig);
      assertNotNull(resultAfterDDL.getJobId());
      for (FieldValueList row : resultAfterDDL.getValues()) {
        FieldValue unique_key = row.get(0);
        assertEquals(unique_key, row.get("unique_key"));
        FieldValue agency = row.get(1);
        assertEquals(agency, row.get("agency"));
        FieldValue complaint_type = row.get(2);
        assertEquals(complaint_type, row.get("complaint_type"));
      }
    } finally {
      RemoteBigQueryHelper.forceDelete(globalBigQuery, tempDataset);
    }
  }

  /* TODO(prasmish): replicate the entire test case for executeSelect */
  @Test
  void testFastQueryHTTPException() throws InterruptedException {
    String queryInvalid =
        "CREATE OR REPLACE SELECT * FROM UPDATE TABLE SET " + TABLE_ID_FAST_QUERY.getTable();
    QueryJobConfiguration configInvalidQuery =
        QueryJobConfiguration.newBuilder(queryInvalid)
            .setDefaultDataset(DatasetId.of(DATASET))
            .build();
    BigQueryException exception =
        assertThrows(
            BigQueryException.class,
            () -> bigquery.query(configInvalidQuery),
            "BigQueryException was expected");
    BigQueryError error = exception.getError();
    assertNotNull(error.getMessage());
    assertEquals("invalidQuery", error.getReason());

    String queryMissingTable =
        "SELECT * FROM " + TableId.of(DATASET, "non_existing_table").getTable();
    QueryJobConfiguration configMissingTable =
        QueryJobConfiguration.newBuilder(queryMissingTable)
            .setDefaultDataset(DatasetId.of(DATASET))
            .build();

    BigQueryException exception1 =
        assertThrows(
            BigQueryException.class,
            () -> bigquery.query(configMissingTable),
            "BigQueryException was expected");
    BigQueryError error1 = exception1.getError();
    assertNotNull(error1.getMessage());
    assertEquals("notFound", error1.getReason());
  }

  @Test
  void testQuerySessionSupport() throws InterruptedException {
    String query = "CREATE TEMPORARY TABLE temptable AS SELECT 17 as foo";
    QueryJobConfiguration queryJobConfiguration =
        QueryJobConfiguration.newBuilder(query)
            .setDefaultDataset(DatasetId.of(DATASET))
            .setCreateSession(true)
            .build();
    Job remoteJob = bigquery.create(JobInfo.of(queryJobConfiguration));
    remoteJob = remoteJob.waitFor();
    assertNull(remoteJob.getStatus().getError());

    Job queryJob = bigquery.getJob(remoteJob.getJobId());
    JobStatistics.QueryStatistics statistics = queryJob.getStatistics();
    String sessionId = statistics.getSessionInfo().getSessionId();
    assertNotNull(sessionId);

    String queryTempTable = "SELECT * FROM temptable";
    ConnectionProperty connectionProperty =
        ConnectionProperty.newBuilder().setKey("session_id").setValue(sessionId).build();
    QueryJobConfiguration queryJobConfigurationWithSession =
        QueryJobConfiguration.newBuilder(queryTempTable)
            .setDefaultDataset(DatasetId.of(DATASET))
            .setConnectionProperties(ImmutableList.of(connectionProperty))
            .build();
    Job remoteJobWithSession = bigquery.create(JobInfo.of(queryJobConfigurationWithSession));
    remoteJobWithSession = remoteJobWithSession.waitFor();
    assertNull(remoteJobWithSession.getStatus().getError());
    Job queryJobWithSession = bigquery.getJob(remoteJobWithSession.getJobId());
    QueryStatistics statisticsWithSession = queryJobWithSession.getStatistics();
    assertEquals(sessionId, statisticsWithSession.getSessionInfo().getSessionId());
  }

  @Test
  void testLoadSessionSupportWriteChannelConfiguration() throws InterruptedException {
    TableId sessionTableId = TableId.of("_SESSION", "test_temp_destination_table_from_file");

    WriteChannelConfiguration configuration =
        WriteChannelConfiguration.newBuilder(sessionTableId)
            .setFormatOptions(CsvOptions.newBuilder().setFieldDelimiter(",").build())
            .setCreateDisposition(JobInfo.CreateDisposition.CREATE_IF_NEEDED)
            .setSchema(SESSION_TABLE_SCHEMA)
            .setCreateSession(true)
            .build();
    String jobName = "jobId_" + UUID.randomUUID().toString();
    JobId jobId = JobId.newBuilder().setLocation("us").setJob(jobName).build();
    String sessionId;

    // Imports a local file into a table.
    try (TableDataWriteChannel writer = globalBigQuery.writer(jobId, configuration);
        OutputStream stream = Channels.newOutputStream(writer)) {
      InputStream inputStream =
          ITBigQueryTest.class.getClassLoader().getResourceAsStream("sessionTest.csv");
      // Can use `Files.copy(csvPath, stream);` instead.
      // Using IOUtils here because graalvm can't handle resource files.
      IOUtils.copy(inputStream, stream);

    } catch (IOException e) {
      throw new RuntimeException(e);
    }
    Job loadJob = globalBigQuery.getJob(jobId);
    Job completedJob = loadJob.waitFor();

    assertNotNull(completedJob);
    assertEquals(jobId.getJob(), completedJob.getJobId().getJob());
    JobStatistics.LoadStatistics statistics = completedJob.getStatistics();

    sessionId = statistics.getSessionInfo().getSessionId();
    assertNotNull(sessionId);

    // Load job in the same session.
    // Should load the data to a temp table.
    ConnectionProperty sessionConnectionProperty =
        ConnectionProperty.newBuilder().setKey("session_id").setValue(sessionId).build();
    WriteChannelConfiguration sessionConfiguration =
        WriteChannelConfiguration.newBuilder(sessionTableId)
            .setConnectionProperties(ImmutableList.of(sessionConnectionProperty))
            .setFormatOptions(CsvOptions.newBuilder().setFieldDelimiter(",").build())
            .setCreateDisposition(JobInfo.CreateDisposition.CREATE_IF_NEEDED)
            .setSchema(SESSION_TABLE_SCHEMA)
            .build();
    String sessionJobName = "jobId_" + UUID.randomUUID().toString();
    JobId sessionJobId = JobId.newBuilder().setLocation("us").setJob(sessionJobName).build();
    try (TableDataWriteChannel writer = globalBigQuery.writer(sessionJobId, sessionConfiguration);
        OutputStream stream = Channels.newOutputStream(writer)) {
      InputStream inputStream =
          ITBigQueryTest.class.getClassLoader().getResourceAsStream("sessionTest.csv");
      IOUtils.copy(inputStream, stream);
    } catch (IOException e) {
      throw new RuntimeException(e);
    }
    Job queryJobWithSession = globalBigQuery.getJob(sessionJobId);
    queryJobWithSession = queryJobWithSession.waitFor();
    LoadStatistics statisticsWithSession = queryJobWithSession.getStatistics();
    assertNotNull(statisticsWithSession.getSessionInfo().getSessionId());

    // Checking if the data loaded to the temp table in the session
    String queryTempTable = "SELECT * FROM _SESSION.test_temp_destination_table_from_file;";
    QueryJobConfiguration queryJobConfigurationWithSession =
        QueryJobConfiguration.newBuilder(queryTempTable)
            .setConnectionProperties(ImmutableList.of(sessionConnectionProperty))
            .build();
    Job queryTempTableJob = globalBigQuery.create(JobInfo.of(queryJobConfigurationWithSession));
    queryTempTableJob = queryTempTableJob.waitFor();
    assertNotNull(queryTempTableJob.getQueryResults());
  }

  @Test
  void testLoadSessionSupport() throws InterruptedException {
    // Start the session
    TableId sessionTableId = TableId.of("_SESSION", "test_temp_destination_table");
    LoadJobConfiguration configuration =
        LoadJobConfiguration.newBuilder(
                sessionTableId, "gs://" + BUCKET + "/" + JSON_LOAD_FILE, FormatOptions.json())
            .setCreateDisposition(JobInfo.CreateDisposition.CREATE_IF_NEEDED)
            .setSchema(TABLE_SCHEMA)
            .setCreateSession(true)
            .build();
    Job job = bigquery.create(JobInfo.of(configuration));
    job = job.waitFor();
    assertNull(job.getStatus().getError());

    Job loadJob = bigquery.getJob(job.getJobId());
    JobStatistics.LoadStatistics statistics = loadJob.getStatistics();
    assertThat(statistics.getTotalSlotMs()).isGreaterThan(0L);
    String sessionId = statistics.getSessionInfo().getSessionId();
    assertNotNull(sessionId);

    // Load job in the same session.
    // Should load the data to a temp table.
    ConnectionProperty sessionConnectionProperty =
        ConnectionProperty.newBuilder().setKey("session_id").setValue(sessionId).build();
    LoadJobConfiguration loadJobConfigurationWithSession =
        LoadJobConfiguration.newBuilder(
                sessionTableId, "gs://" + BUCKET + "/" + JSON_LOAD_FILE, FormatOptions.json())
            .setCreateDisposition(JobInfo.CreateDisposition.CREATE_IF_NEEDED)
            .setSchema(TABLE_SCHEMA)
            .setConnectionProperties(ImmutableList.of(sessionConnectionProperty))
            .build();
    Job remoteJobWithSession = bigquery.create(JobInfo.of(loadJobConfigurationWithSession));
    remoteJobWithSession = remoteJobWithSession.waitFor();
    assertNull(remoteJobWithSession.getStatus().getError());
    Job queryJobWithSession = bigquery.getJob(remoteJobWithSession.getJobId());
    LoadStatistics statisticsWithSession = queryJobWithSession.getStatistics();
    assertNotNull(statisticsWithSession.getSessionInfo().getSessionId());

    // Checking if the data loaded to the temp table in the session
    String queryTempTable = "SELECT * FROM _SESSION.test_temp_destination_table;";
    QueryJobConfiguration queryJobConfigurationWithSession =
        QueryJobConfiguration.newBuilder(queryTempTable)
            .setConnectionProperties(ImmutableList.of(sessionConnectionProperty))
            .build();
    Job queryTempTableJob = bigquery.create(JobInfo.of(queryJobConfigurationWithSession));
    queryTempTableJob = queryTempTableJob.waitFor();
    assertNull(queryTempTableJob.getStatus().getError());
    assertNotNull(queryTempTableJob.getQueryResults());
  }

  // TODO: uncomment this testcase when executeUpdate is implemented
  // @Test
  // public void testExecuteSelectWithSession() throws BigQuerySQLException {
  //   String query = "CREATE TEMPORARY TABLE temptable AS SELECT 17 as foo";
  //   ConnectionSettings connectionSettings =
  // ConnectionSettings.newBuilder().setDefaultDataset(DatasetId.of(DATASET)).setCreateSession(true).build();
  //   Connection connection = bigquery.createConnection(connectionSettings);
  //   BigQueryResult bigQueryResult = connection.execute(query);
  //   BigQueryResultStats stats = bigQueryResult.getBigQueryResultStats();
  //   assertNotNull(stats.getSessionInfo().getSessionId());
  // }

  @Test
  void testExecuteSelectSessionSupport() throws BigQuerySQLException {
    String query = "SELECT 17 as foo";
    ConnectionSettings connectionSettings =
        ConnectionSettings.newBuilder()
            .setDefaultDataset(DatasetId.of(DATASET))
            .setCreateSession(true)
            .build();
    Connection connection = bigquery.createConnection(connectionSettings);
    BigQueryResult bigQueryResult = connection.executeSelect(query);
    String sessionId = bigQueryResult.getBigQueryResultStats().getSessionInfo().getSessionId();
    assertNotNull(sessionId);
  }

  @Test
  void testDmlStatistics() throws InterruptedException {
    // This runs an update SQL query. Clone the table to ensure that this doesn't impact
    // other tests.
    String tableName = generateRandomName("test_table_dml_stats");
    String tableNameSimple = TABLE_ID_SIMPLE.getTable();
    String ddlQuery =
        String.format(
            "CREATE OR REPLACE TABLE %s ("
                + "TimestampField TIMESTAMP OPTIONS(description='TimestampDescription'), "
                + "StringField STRING OPTIONS(description='StringDescription'), "
                + "BooleanField BOOLEAN OPTIONS(description='BooleanDescription') "
                + ") AS SELECT DISTINCT * FROM %s",
            tableName, tableNameSimple);
    QueryJobConfiguration ddlConfig =
        QueryJobConfiguration.newBuilder(ddlQuery).setDefaultDataset(DatasetId.of(DATASET)).build();
    TableResult result = bigquery.query(ddlConfig);
    assertNotNull(result.getJobId());

    String dmlQuery =
        String.format("UPDATE %s.%s SET StringField = 'hello' WHERE TRUE", DATASET, tableName);
    QueryJobConfiguration dmlConfig = QueryJobConfiguration.newBuilder(dmlQuery).build();
    Job remoteJob = bigquery.create(JobInfo.of(dmlConfig));
    remoteJob = remoteJob.waitFor();
    assertNull(remoteJob.getStatus().getError());

    TableResult resultAfterUpdate = remoteJob.getQueryResults();
    assertNotNull(resultAfterUpdate.getJobId());
    assertEquals(SIMPLE_TABLE_SCHEMA, resultAfterUpdate.getSchema());

    Job queryJob = bigquery.getJob(remoteJob.getJobId());
    queryJob = queryJob.waitFor();
    JobStatistics.QueryStatistics statistics = queryJob.getStatistics();
    assertEquals(1L, statistics.getNumDmlAffectedRows().longValue());
    assertEquals(1L, statistics.getDmlStats().getUpdatedRowCount().longValue());
  }

  /* TODO(prasmish): replicate the entire test case for executeSelect */
  @Test
  void testTransactionInfo() throws InterruptedException {
    // The transaction runs an update query. Clone the table to ensure that this doesn't impact
    // other tests.
    String tableName = generateRandomName("test_table_transaction_info");
    String tableNameSimple = TABLE_ID_SIMPLE.getTable();
    String ddlQuery =
        String.format(
            "CREATE OR REPLACE TABLE %s ("
                + "TimestampField TIMESTAMP OPTIONS(description='TimestampDescription'), "
                + "StringField STRING OPTIONS(description='StringDescription'), "
                + "BooleanField BOOLEAN OPTIONS(description='BooleanDescription') "
                + ") AS SELECT DISTINCT * FROM %s",
            tableName, tableNameSimple);
    QueryJobConfiguration ddlConfig =
        QueryJobConfiguration.newBuilder(ddlQuery).setDefaultDataset(DatasetId.of(DATASET)).build();
    TableResult result = bigquery.query(ddlConfig);
    assertNotNull(result.getJobId());

    String transaction =
        String.format(
            "BEGIN TRANSACTION;\n"
                + "  UPDATE %s.%s SET StringField = 'hello' WHERE TRUE;\n"
                + "  COMMIT TRANSACTION;\n",
            DATASET, tableName);
    QueryJobConfiguration config = QueryJobConfiguration.of(transaction);
    Job remoteJob = bigquery.create(JobInfo.of(config));
    JobInfo parentJobInfo = remoteJob.waitFor();
    String parentJobId = parentJobInfo.getJobId().getJob();
    Page<Job> childJobs = bigquery.listJobs(JobListOption.parentJobId(parentJobId));
    for (Job job : childJobs.iterateAll()) {
      // only those child jobs inside the transaction would have transactionInfo populated
      TransactionInfo transactionInfo = job.getStatistics().getTransactionInfo();
      assertNotNull(transactionInfo.getTransactionId());
    }
  }

  /* TODO(prasmish): replicate the entire test case for executeSelect */
  @Test
  void testScriptStatistics() throws InterruptedException {
    String script =
        "-- Declare a variable to hold names as an array.\n"
            + "DECLARE top_names ARRAY<STRING>;\n"
            + "-- Build an array of the top 100 names from the year 2017.\n"
            + "SET top_names = (\n"
            + "  SELECT ARRAY_AGG(name ORDER BY number DESC LIMIT 100)\n"
            + "  FROM `bigquery-public-data`.usa_names.usa_1910_current\n"
            + "  WHERE year = 2017\n"
            + ");\n"
            + "-- Which names appear as words in Shakespeare's plays?\n"
            + "SELECT\n"
            + "  name AS shakespeare_name\n"
            + "FROM UNNEST(top_names) AS name\n"
            + "WHERE name IN (\n"
            + "  SELECT word\n"
            + "  FROM `bigquery-public-data`.samples.shakespeare\n"
            + ");";
    QueryJobConfiguration config = QueryJobConfiguration.of(script);
    Job remoteJob = globalBigQuery.create(JobInfo.of(config));
    JobInfo info = remoteJob.waitFor();
    JobStatistics jobStatistics = info.getStatistics();
    String parentJobId = info.getJobId().getJob();
    assertEquals(2, jobStatistics.getNumChildJobs().longValue());
    Page<Job> page = globalBigQuery.listJobs(JobListOption.parentJobId(parentJobId));
    for (Job job : page.iterateAll()) {
      JobStatistics.ScriptStatistics scriptStatistics = job.getStatistics().getScriptStatistics();
      if (scriptStatistics != null) {
        if (scriptStatistics.getEvaluationKind().equals("STATEMENT")) {
          assertEquals("STATEMENT", scriptStatistics.getEvaluationKind());
          for (JobStatistics.ScriptStatistics.ScriptStackFrame stackFrame :
              scriptStatistics.getStackFrames()) {
            assertEquals(2, stackFrame.getEndColumn().intValue());
            assertEquals(16, stackFrame.getEndLine().intValue());
            assertEquals(1, stackFrame.getStartColumn().intValue());
            assertEquals(10, stackFrame.getStartLine().intValue());
          }

        } else {
          assertEquals("EXPRESSION", scriptStatistics.getEvaluationKind());
          for (JobStatistics.ScriptStatistics.ScriptStackFrame stackFrame :
              scriptStatistics.getStackFrames()) {
            assertEquals(2, stackFrame.getEndColumn().intValue());
            assertEquals(8, stackFrame.getEndLine().intValue());
            assertEquals(17, stackFrame.getStartColumn().intValue());
            assertEquals(4, stackFrame.getStartLine().intValue());
          }
        }
      }
    }
  }

  @Test
  void testQueryParameterModeWithDryRun() {
    String query =
        "SELECT TimestampField, StringField, BooleanField, BigNumericField, BigNumericField1,"
            + " BigNumericField2, BigNumericField3, BigNumericField4 FROM "
            + TABLE_ID.getTable()
            + " WHERE StringField = ?"
            + " AND TimestampField > ?"
            + " AND IntegerField IN UNNEST(?)"
            + " AND IntegerField < ?"
            + " AND FloatField > ?"
            + " AND NumericField < ?"
            + " AND BigNumericField = ?";

    QueryJobConfiguration queryConfig =
        QueryJobConfiguration.newBuilder(query)
            .setDefaultDataset(DatasetId.of(DATASET))
            .setParameterMode("POSITIONAL")
            .setUseLegacySql(false)
            .setDryRun(true)
            .build();

    Job job = bigquery.create(JobInfo.of(queryConfig));
    JobStatistics.QueryStatistics statistics = job.getStatistics();

    assertNotNull(statistics.getQueryParameters());
    assertEquals(7, statistics.getQueryParameters().size());
    assertNotNull(statistics.getTotalBytesProcessed());
  }

  @Test
  void testPositionalQueryParameters() throws InterruptedException {
    String query =
        "SELECT TimestampField, StringField, BooleanField, BigNumericField, BigNumericField1,"
            + " BigNumericField2, BigNumericField3, BigNumericField4 FROM "
            + TABLE_ID.getTable()
            + " WHERE StringField = ?"
            + " AND TimestampField > ?"
            + " AND IntegerField IN UNNEST(?)"
            + " AND IntegerField < ?"
            + " AND FloatField > ?"
            + " AND NumericField < ?"
            + " AND BigNumericField = ?";
    QueryParameterValue stringParameter = QueryParameterValue.string("stringValue");
    QueryParameterValue timestampParameter =
        QueryParameterValue.timestamp("2014-01-01 07:00:00.000000+00:00");
    QueryParameterValue intArrayParameter =
        QueryParameterValue.array(new Integer[] {3, 4}, Integer.class);
    QueryParameterValue int64Parameter = QueryParameterValue.int64(5);
    QueryParameterValue float64Parameter = QueryParameterValue.float64(0.5);
    QueryParameterValue numericParameter =
        QueryParameterValue.numeric(new BigDecimal("234567890.123456"));
    QueryParameterValue bigNumericParameter =
        QueryParameterValue.bigNumeric(new BigDecimal("0.33333333333333333333333333333333333333"));
    QueryParameterValue bigNumericParameter1 =
        QueryParameterValue.bigNumeric(new BigDecimal("1e-38"));
    QueryParameterValue bigNumericParameter2 =
        QueryParameterValue.bigNumeric(new BigDecimal("-1e38"));
    QueryParameterValue bigNumericParameter3 =
        QueryParameterValue.bigNumeric(
            new BigDecimal(
                "578960446186580977117854925043439539266.34992332820282019728792003956564819967"));
    QueryParameterValue bigNumericParameter4 =
        QueryParameterValue.bigNumeric(
            new BigDecimal(
                "-578960446186580977117854925043439539266.34992332820282019728792003956564819968"));
    QueryJobConfiguration config =
        QueryJobConfiguration.newBuilder(query)
            .setDefaultDataset(DatasetId.of(DATASET))
            .setUseLegacySql(false)
            .addPositionalParameter(stringParameter)
            .addPositionalParameter(timestampParameter)
            .addPositionalParameter(intArrayParameter)
            .addPositionalParameter(int64Parameter)
            .addPositionalParameter(float64Parameter)
            .addPositionalParameter(numericParameter)
            .addPositionalParameter(bigNumericParameter)
            .addPositionalParameter(bigNumericParameter1)
            .addPositionalParameter(bigNumericParameter2)
            .addPositionalParameter(bigNumericParameter3)
            .addPositionalParameter(bigNumericParameter4)
            .build();
    TableResult result = bigquery.query(config);
    assertNotNull(result.getJobId());
    assertEquals(QUERY_RESULT_SCHEMA_BIGNUMERIC, result.getSchema());
    assertEquals(2, Iterables.size(result.getValues()));
    for (FieldValueList values : result.iterateAll()) {
      // https://github.com/googleapis/java-bigquery/issues/2056. String comparison of values, eg
      // 1.40845209522E9 vs 1408452095.22 seems to be failing, so comparing the values as epoc
      // (Long) instead
      assertEquals(
          (long) Double.parseDouble("1.40845209522E9"),
          (long) Double.parseDouble(values.get(0).getValue().toString()));
      assertEquals("stringValue", values.get(1).getValue());
      assertFalse(values.get(2).getBooleanValue());
      assertEquals("0.33333333333333333333333333333333333333", values.get(3).getValue());
      assertEquals("0.00000000000000000000000000000000000001", values.get(4).getValue());
      assertEquals("-100000000000000000000000000000000000000", values.get(5).getValue());
      assertEquals(
          "578960446186580977117854925043439539266.34992332820282019728792003956564819967",
          values.get(6).getValue());
      assertEquals(
          "-578960446186580977117854925043439539266.34992332820282019728792003956564819968",
          values.get(7).getValue());
    }
  }

  /* TODO(prasmish): expand below test case with all the fields shown in the above test case */
  @Test
  void testExecuteSelectWithPositionalQueryParameters() throws BigQuerySQLException {
    String query =
        "SELECT TimestampField, StringField FROM "
            + TABLE_ID.getTable()
            + " WHERE StringField = ?"
            + " AND TimestampField > ?";
    QueryParameterValue stringParameter = QueryParameterValue.string("stringValue");
    QueryParameterValue timestampParameter =
        QueryParameterValue.timestamp("2014-01-01 07:00:00.000000+00:00");
    Parameter stringParam = Parameter.newBuilder().setValue(stringParameter).build();
    Parameter timeStampParam = Parameter.newBuilder().setValue(timestampParameter).build();
    ConnectionSettings connectionSettings =
        ConnectionSettings.newBuilder().setDefaultDataset(DatasetId.of(DATASET)).build();
    Connection connection = bigquery.createConnection(connectionSettings);
    List<Parameter> parameters = ImmutableList.of(stringParam, timeStampParam);
    BigQueryResult rs = connection.executeSelect(query, parameters);
    assertEquals(2, rs.getTotalRows());
  }

  @Test
  void testNamedQueryParameters() throws InterruptedException {
    String query =
        "SELECT TimestampField, StringField, BooleanField FROM "
            + TABLE_ID.getTable()
            + " WHERE StringField = @stringParam"
            + " AND IntegerField IN UNNEST(@integerList)";
    QueryParameterValue stringParameter = QueryParameterValue.string("stringValue");
    QueryParameterValue intArrayParameter =
        QueryParameterValue.array(new Integer[] {3, 4}, Integer.class);
    QueryJobConfiguration config =
        QueryJobConfiguration.newBuilder(query)
            .setDefaultDataset(DatasetId.of(DATASET))
            .setUseLegacySql(false)
            .addNamedParameter("stringParam", stringParameter)
            .addNamedParameter("integerList", intArrayParameter)
            .build();
    TableResult result = bigquery.query(config);
    assertNotNull(result.getJobId());
    assertEquals(QUERY_RESULT_SCHEMA, result.getSchema());
    assertEquals(2, Iterables.size(result.getValues()));
  }

  @Test
  void testExecuteSelectWithNamedQueryParameters() throws BigQuerySQLException {
    String query =
        "SELECT TimestampField, StringField, BooleanField FROM "
            + TABLE_ID.getTable()
            + " WHERE StringField = @stringParam"
            + " AND IntegerField IN UNNEST(@integerList)";
    QueryParameterValue stringParameter = QueryParameterValue.string("stringValue");
    QueryParameterValue intArrayParameter =
        QueryParameterValue.array(new Integer[] {3, 4}, Integer.class);
    Parameter stringParam =
        Parameter.newBuilder().setName("stringParam").setValue(stringParameter).build();
    Parameter intArrayParam =
        Parameter.newBuilder().setName("integerList").setValue(intArrayParameter).build();

    ConnectionSettings connectionSettings =
        ConnectionSettings.newBuilder().setDefaultDataset(DatasetId.of(DATASET)).build();
    Connection connection = bigquery.createConnection(connectionSettings);
    List<Parameter> parameters = ImmutableList.of(stringParam, intArrayParam);
    BigQueryResult rs = connection.executeSelect(query, parameters);
    assertEquals(2, rs.getTotalRows());
  }

  /* TODO(prasmish): replicate relevant parts of the test case for executeSelect */
  @Test
  void testStructNamedQueryParameters() throws InterruptedException {
    QueryParameterValue booleanValue = QueryParameterValue.bool(true);
    QueryParameterValue stringValue = QueryParameterValue.string("test-stringField");
    QueryParameterValue integerValue = QueryParameterValue.int64(10);
    Map<String, QueryParameterValue> struct = new HashMap<>();
    struct.put("booleanField", booleanValue);
    struct.put("integerField", integerValue);
    struct.put("stringField", stringValue);
    QueryParameterValue recordValue = QueryParameterValue.struct(struct);
    String query = "SELECT @recordField AS record";
    QueryJobConfiguration config =
        QueryJobConfiguration.newBuilder(query)
            .setDefaultDataset(DATASET)
            .setUseLegacySql(false)
            .addNamedParameter("recordField", recordValue)
            .build();
    TableResult result = bigquery.query(config);
    assertNotNull(result.getJobId());
    assertEquals(1, Iterables.size(result.getValues()));
    for (FieldValueList values : result.iterateAll()) {
      for (FieldValue value : values) {
        assertsFieldValue(value);
      }
    }
  }

  @Test
  void testRepeatedRecordNamedQueryParameters() throws InterruptedException {
    String[] stringValues = new String[] {"test-stringField", "test-stringField2"};
    List<QueryParameterValue> tuples = new ArrayList<>();
    for (int i = 0; i < 2; i++) {
      QueryParameterValue stringValue = QueryParameterValue.string(stringValues[i]);
      Map<String, QueryParameterValue> struct = new HashMap<>();
      struct.put("stringField", stringValue);
      QueryParameterValue recordValue = QueryParameterValue.struct(struct);
      tuples.add(recordValue);
    }

    QueryParameterValue repeatedRecord =
        QueryParameterValue.array(tuples.toArray(), StandardSQLTypeName.STRUCT);
    String query = "SELECT @repeatedRecordField AS repeatedRecord";
    QueryJobConfiguration config =
        QueryJobConfiguration.newBuilder(query)
            .setDefaultDataset(DATASET)
            .setUseLegacySql(false)
            .addNamedParameter("repeatedRecordField", repeatedRecord)
            .build();
    TableResult result = bigquery.query(config);
    assertEquals(1, Iterables.size(result.getValues()));

    FieldList subSchema = result.getSchema().getFields().get("repeatedRecord").getSubFields();
    for (FieldValueList values : result.iterateAll()) {
      for (FieldValue value : values) {
        assertEquals(FieldValue.Attribute.REPEATED, value.getAttribute());
        assertEquals(2, value.getRepeatedValue().size());
        for (int i = 0; i < 2; i++) {
          FieldValue record = value.getRepeatedValue().get(i);
          assertEquals(FieldValue.Attribute.RECORD, record.getAttribute());
          FieldValueList recordValue = record.getRecordValue();
          assertEquals(
              stringValues[i],
              FieldValueList.of(recordValue, subSchema).get("stringField").getValue());
        }
      }
    }
  }

  @Test
  void testUnnestRepeatedRecordNamedQueryParameter() throws InterruptedException {
    Boolean[] boolValues = new Boolean[] {true, false};
    List<QueryParameterValue> tuples = new ArrayList<>();
    for (int i = 0; i < 2; i++) {
      QueryParameterValue boolValue = QueryParameterValue.bool(boolValues[i]);
      Map<String, QueryParameterValue> struct = new HashMap<>();
      struct.put("boolField", boolValue);
      QueryParameterValue recordValue = QueryParameterValue.struct(struct);
      tuples.add(recordValue);
    }

    QueryParameterValue repeatedRecord =
        QueryParameterValue.array(tuples.toArray(), StandardSQLTypeName.STRUCT);
    String query =
        "SELECT * FROM (SELECT STRUCT("
            + boolValues[0]
            + " AS boolField) AS repeatedRecord) WHERE repeatedRecord IN"
            + " UNNEST(@repeatedRecordField)";
    QueryJobConfiguration config =
        QueryJobConfiguration.newBuilder(query)
            .setDefaultDataset(DATASET)
            .setUseLegacySql(false)
            .addNamedParameter("repeatedRecordField", repeatedRecord)
            .build();
    TableResult result = bigquery.query(config);
    assertEquals(1, Iterables.size(result.getValues()));

    FieldList subSchema = result.getSchema().getFields().get("repeatedRecord").getSubFields();
    for (FieldValueList values : result.iterateAll()) {
      for (FieldValue value : values) {
        assertEquals(FieldValue.Attribute.RECORD, value.getAttribute());
        FieldValueList recordValue = value.getRecordValue();
        assertEquals(
            boolValues[0],
            FieldValueList.of(recordValue, subSchema).get("boolField").getBooleanValue());
      }
    }
  }

  @Test
  void testUnnestRepeatedRecordNamedQueryParameterFromDataset() throws InterruptedException {
    TableId tableId = TableId.of(DATASET, "test_repeated_record_table");
    setUpRepeatedRecordTable(tableId);

    List<QueryParameterValue> tuples = new ArrayList<>();
    QueryParameterValue statusValue = QueryParameterValue.string("single");
    QueryParameterValue addressValue = QueryParameterValue.string("123 this lane");
    QueryParameterValue cityValue = QueryParameterValue.string("Toronto");
    QueryParameterValue stateValue = QueryParameterValue.string("ON");
    QueryParameterValue zipValue = QueryParameterValue.string("1h2j34");
    QueryParameterValue numberOfYearsValue = QueryParameterValue.string("3");

    Map<String, QueryParameterValue> struct = new LinkedHashMap<>();
    struct.put("statusValue", statusValue);
    struct.put("addressValue", addressValue);
    struct.put("cityValue", cityValue);
    struct.put("stateValue", stateValue);
    struct.put("zipValue", zipValue);
    struct.put("numberOfYearsValue", numberOfYearsValue);
    QueryParameterValue recordValue = QueryParameterValue.struct(struct);
    tuples.add(recordValue);

    QueryParameterValue repeatedRecord =
        QueryParameterValue.array(tuples.toArray(), StandardSQLTypeName.STRUCT);

    String query =
        "SELECT * FROM "
            + tableId.getTable()
            + ", UNNEST(@repeatedRecord) AS TEMP where TEMP IN UNNEST(addresses);";
    QueryJobConfiguration queryConfig =
        QueryJobConfiguration.newBuilder(query)
            .setDefaultDataset(DATASET)
            .setUseLegacySql(false)
            .addNamedParameter("repeatedRecord", repeatedRecord)
            .build();
    TableResult results = bigquery.query(queryConfig);

    assertEquals(1, Iterables.size(results.getValues()));
    for (FieldValueList values : results.iterateAll()) {
      assertEquals("1", values.get("ID").getStringValue());
      assertEquals("first_name1", values.get("FirstName").getStringValue());
      assertEquals(2, values.get("Addresses").getRecordValue().size());
    }
  }

  private void setUpRepeatedRecordTable(TableId tableId) {
    StandardTableDefinition tableDefinition =
        StandardTableDefinition.of(REPEATED_RECORD_TABLE_SCHEMA);
    TableInfo tableInfo = TableInfo.of(tableId, tableDefinition);
    bigquery.create(tableInfo);

    ImmutableMap.Builder<String, Object> builder1 = ImmutableMap.builder();
    builder1.put("ID", "1");
    builder1.put("FirstName", "first_name1");
    builder1.put("LastName", "last_name1");
    builder1.put("DOB", "1995-08-09");
    builder1.put(
        "Addresses",
        ImmutableList.of(
            ImmutableMap.of(
                "Status", "single",
                "Address", "123 this lane",
                "City", "Toronto",
                "State", "ON",
                "Zip", "1h2j34",
                "NumberOfYears", "3"),
            ImmutableMap.of(
                "Status", "couple",
                "Address", "345 that lane",
                "City", "Maple",
                "State", "ON",
                "Zip", "1h2j34",
                "NumberOfYears", "5")));

    ImmutableMap.Builder<String, Object> builder2 = ImmutableMap.builder();
    builder2.put("ID", "2");
    builder2.put("FirstName", "first_name2");
    builder2.put("LastName", "last_name2");
    builder2.put("DOB", "1992-03-19");
    builder2.put(
        "Addresses",
        ImmutableList.of(
            ImmutableMap.of(
                "Status", "single",
                "Address", "97 Kota lane",
                "City", "Ottawa",
                "State", "ON",
                "Zip", "1h2j34",
                "NumberOfYears", "3"),
            ImmutableMap.of(
                "Status", "couple",
                "Address", "75 Malta lane",
                "City", "Victoria",
                "State", "AL",
                "Zip", "1h2j34",
                "NumberOfYears", "5")));

    InsertAllRequest request =
        InsertAllRequest.newBuilder(tableInfo.getTableId())
            .addRow(builder1.build())
            .addRow(builder2.build())
            .build();
    bigquery.insertAll(request);
  }

  @Test
  void testEmptyRepeatedRecordNamedQueryParameters() throws InterruptedException {
    QueryParameterValue[] tuples = {};

    QueryParameterValue repeatedRecord =
        QueryParameterValue.array(tuples, StandardSQLTypeName.STRUCT);
    String query =
        "SELECT * FROM (SELECT STRUCT(false AS boolField) AS repeatedRecord) WHERE repeatedRecord"
            + " IN UNNEST(@repeatedRecordField)";
    QueryJobConfiguration config =
        QueryJobConfiguration.newBuilder(query)
            .setDefaultDataset(DATASET)
            .setUseLegacySql(false)
            .addNamedParameter("repeatedRecordField", repeatedRecord)
            .build();

    assertThrows(
        BigQueryException.class,
        () -> bigquery.query(config),
        "an empty array of struct query parameter shouldn't work with 'IN UNNEST'");
  }

  @Test
  void testStructQuery() throws InterruptedException {
    // query into a table
    String query = String.format("SELECT RecordField FROM %s.%s", DATASET, TABLE_ID.getTable());
    QueryJobConfiguration config =
        QueryJobConfiguration.newBuilder(query)
            .setDefaultDataset(DATASET)
            .setUseLegacySql(false)
            .build();
    TableResult result = bigquery.query(config);
    assertNotNull(result.getJobId());
    assertEquals(2, Iterables.size(result.getValues()));
    for (FieldValueList values : result.iterateAll()) {
      for (FieldValue value : values) {
        assertNull(value.getRecordValue().get("StringField").getValue());
        assertTrue(value.getRecordValue().get("BooleanField").getBooleanValue());
      }
    }
  }

  private static void assertsFieldValue(FieldValue record) {
    assertEquals(FieldValue.Attribute.RECORD, record.getAttribute());
    assertTrue(record.getRecordValue().get("booleanField").getBooleanValue());
    assertEquals(10, record.getRecordValue().get("integerField").getLongValue());
    assertEquals("test-stringField", record.getRecordValue().get("stringField").getStringValue());
  }

  /* TODO(prasmish): replicate relevant parts of the test case for executeSelect */
  @Test
  void testNestedStructNamedQueryParameters() throws InterruptedException {
    QueryParameterValue booleanValue = QueryParameterValue.bool(true);
    QueryParameterValue stringValue = QueryParameterValue.string("test-stringField");
    QueryParameterValue integerValue = QueryParameterValue.int64(10);
    Map<String, QueryParameterValue> struct = new HashMap<>();
    struct.put("booleanField", booleanValue);
    struct.put("integerField", integerValue);
    struct.put("stringField", stringValue);
    QueryParameterValue recordValue = QueryParameterValue.struct(struct);
    Map<String, QueryParameterValue> structValue = new HashMap<>();
    structValue.put("bool", booleanValue);
    structValue.put("int", integerValue);
    structValue.put("string", stringValue);
    structValue.put("struct", recordValue);
    QueryParameterValue nestedRecordField = QueryParameterValue.struct(structValue);
    String query = "SELECT @nestedRecordField AS record";
    QueryJobConfiguration config =
        QueryJobConfiguration.newBuilder(query)
            .setDefaultDataset(DATASET)
            .setUseLegacySql(false)
            .addNamedParameter("nestedRecordField", nestedRecordField)
            .build();
    TableResult result = bigquery.query(config);
    assertNotNull(result.getJobId());
    assertEquals(1, Iterables.size(result.getValues()));
    for (FieldValueList values : result.iterateAll()) {
      for (FieldValue value : values) {
        assertEquals(Attribute.RECORD, value.getAttribute());
        assertTrue(value.getRecordValue().get(0).getRecordValue().get(0).getBooleanValue());
        assertEquals(10, value.getRecordValue().get(0).getRecordValue().get(1).getLongValue());
        assertEquals(
            "test-stringField",
            value.getRecordValue().get(0).getRecordValue().get(2).getStringValue());
        assertTrue(value.getRecordValue().get(1).getBooleanValue());
        assertEquals("test-stringField", value.getRecordValue().get(2).getStringValue());
        assertEquals(10, value.getRecordValue().get(3).getLongValue());
      }
    }
  }

  /* TODO(prasmish): replicate relevant parts of the test case for executeSelect */
  @Test
  void testBytesParameter() throws Exception {
    String query = "SELECT BYTE_LENGTH(@p) AS length";
    QueryParameterValue bytesParameter = QueryParameterValue.bytes(new byte[] {1, 3});
    QueryJobConfiguration config =
        QueryJobConfiguration.newBuilder(query)
            .setDefaultDataset(DatasetId.of(DATASET))
            .setUseLegacySql(false)
            .addNamedParameter("p", bytesParameter)
            .build();
    TableResult result = bigquery.query(config);
    assertNotNull(result.getJobId());
    int rowCount = 0;
    for (FieldValueList row : result.getValues()) {
      rowCount++;
      assertEquals(2, row.get(0).getLongValue());
      assertEquals(2, row.get("length").getLongValue());
    }
    assertEquals(1, rowCount);
  }

  @Test
  void testGeographyParameter() throws Exception {
    // Issues a simple ST_DISTANCE using two geopoints, one being a named geography parameter.
    String query =
        "SELECT ST_DISTANCE(ST_GEOGFROMTEXT(\"POINT(-122.335503 47.625536)\"), @geo) < 3000 as"
            + " within3k";
    QueryParameterValue geoParameterValue =
        QueryParameterValue.geography("POINT(-122.3509153 47.6495389)");
    QueryJobConfiguration config =
        QueryJobConfiguration.newBuilder(query)
            .setDefaultDataset(DatasetId.of(DATASET))
            .setUseLegacySql(false)
            .addNamedParameter("geo", geoParameterValue)
            .build();
    TableResult result = bigquery.query(config);
    assertNotNull(result.getJobId());
    int rowCount = 0;
    for (FieldValueList row : result.getValues()) {
      rowCount++;
      assertTrue(row.get(0).getBooleanValue());
    }
    assertEquals(1, rowCount);
  }

  @Test
  void testListJobs() {
    Page<Job> jobs = bigquery.listJobs();
    for (Job job : jobs.getValues()) {
      assertNotNull(job.getJobId());
      assertNotNull(job.getStatistics());
      assertNotNull(job.getStatus());
      assertNotNull(job.getUserEmail());
      assertNotNull(job.getGeneratedId());
    }
  }

  @Test
  void testListJobsWithSelectedFields() {
    Page<Job> jobs = bigquery.listJobs(JobListOption.fields(JobField.USER_EMAIL));
    for (Job job : jobs.getValues()) {
      assertNotNull(job.getJobId());
      assertNotNull(job.getStatus());
      assertNotNull(job.getUserEmail());
      assertNull(job.getStatistics());
      assertNull(job.getGeneratedId());
    }
  }

  @Test
  void testListJobsWithCreationBounding() {
    long currentMillis = currentTimeMillis();
    long lowerBound = currentMillis - 3600 * 1000;
    long upperBound = currentMillis;
    Page<Job> jobs =
        bigquery.listJobs(
            JobListOption.minCreationTime(lowerBound), JobListOption.maxCreationTime(upperBound));
    long foundMin = upperBound;
    long foundMax = lowerBound;
    long jobCount = 0;
    for (Job job : jobs.getValues()) {
      jobCount++;
      foundMin = Math.min(job.getStatistics().getCreationTime(), foundMin);
      foundMax = Math.max(job.getStatistics().getCreationTime(), foundMax);
    }
    assertTrue(
        foundMin >= lowerBound, "Found min job time " + foundMin + " earlier than " + lowerBound);
    assertTrue(
        foundMax <= upperBound, "Found max job time " + foundMax + " later than " + upperBound);
    assertTrue(jobCount > 0, "no jobs listed");
  }

  @Test
  void testCreateAndGetJob() throws InterruptedException, TimeoutException {
    String sourceTableName = generateRandomName("test_create_and_get_job_source_table");
    String destinationTableName = generateRandomName("test_create_and_get_job_destination_table");
    TableId sourceTable = TableId.of(DATASET, sourceTableName);
    StandardTableDefinition tableDefinition = StandardTableDefinition.of(TABLE_SCHEMA);
    TableInfo tableInfo = TableInfo.of(sourceTable, tableDefinition);
    Table createdTable = bigquery.create(tableInfo);
    assertNotNull(createdTable);
    assertEquals(DATASET, createdTable.getTableId().getDataset());
    assertEquals(sourceTableName, createdTable.getTableId().getTable());
    TableId destinationTable = TableId.of(DATASET, destinationTableName);
    CopyJobConfiguration copyJobConfiguration =
        CopyJobConfiguration.of(destinationTable, sourceTable);
    Job createdJob = bigquery.create(JobInfo.of(copyJobConfiguration));
    Job remoteJob = bigquery.getJob(createdJob.getJobId());
    assertEquals(createdJob.getJobId(), remoteJob.getJobId());
    CopyJobConfiguration createdConfiguration = createdJob.getConfiguration();
    CopyJobConfiguration remoteConfiguration = remoteJob.getConfiguration();
    assertEquals(createdConfiguration.getSourceTables(), remoteConfiguration.getSourceTables());
    assertEquals(
        createdConfiguration.getDestinationTable(), remoteConfiguration.getDestinationTable());
    assertEquals(
        createdConfiguration.getCreateDisposition(), remoteConfiguration.getCreateDisposition());
    assertEquals(
        createdConfiguration.getWriteDisposition(), remoteConfiguration.getWriteDisposition());
    assertNotNull(remoteJob.getEtag());
    assertNotNull(remoteJob.getStatistics());
    assertNotNull(remoteJob.getStatus());
    assertEquals(createdJob.getSelfLink(), remoteJob.getSelfLink());
    assertEquals(createdJob.getUserEmail(), remoteJob.getUserEmail());

    Job completedJob = remoteJob.waitFor(RetryOption.totalTimeoutDuration(Duration.ofMinutes(1)));
    assertNotNull(completedJob);
    assertNull(completedJob.getStatus().getError());
    assertTrue(createdTable.delete());
    assertTrue(bigquery.delete(destinationTable));
  }

  @Test
  void testCreateJobAndWaitForWithRetryOptions() throws InterruptedException, TimeoutException {
    // Note: This only tests the non failure/retry case. For retry cases, see unit tests with mocked
    // RPC calls.
    QueryJobConfiguration config =
        QueryJobConfiguration.newBuilder("SELECT CURRENT_TIMESTAMP() as ts")
            .setDefaultDataset(DATASET)
            .setUseLegacySql(false)
            .build();

    BigQueryRetryConfig bigQueryRetryConfig = BigQueryRetryConfig.newBuilder().build();
    JobOption bigQueryRetryConfigOption = JobOption.bigQueryRetryConfig(bigQueryRetryConfig);
    JobOption retryOptions = JobOption.retryOptions(RetryOption.maxAttempts(1));

    Job job = bigquery.create(JobInfo.of(config), bigQueryRetryConfigOption, retryOptions);
    job = job.waitFor(bigQueryRetryConfig);
    assertEquals(DONE, job.getStatus().getState());
  }

  @Test
  void testCreateAndGetJobWithSelectedFields() throws InterruptedException, TimeoutException {
    String sourceTableName =
        generateRandomName("test_create_and_get_job_with_selected_fields_source_table");
    String destinationTableName =
        generateRandomName("test_create_and_get_job_with_selected_fields_destination_table");
    TableId sourceTable = TableId.of(DATASET, sourceTableName);
    StandardTableDefinition tableDefinition = StandardTableDefinition.of(TABLE_SCHEMA);
    TableInfo tableInfo = TableInfo.of(sourceTable, tableDefinition);
    Table createdTable = bigquery.create(tableInfo);
    assertNotNull(createdTable);
    assertEquals(DATASET, createdTable.getTableId().getDataset());
    assertEquals(sourceTableName, createdTable.getTableId().getTable());
    TableId destinationTable = TableId.of(DATASET, destinationTableName);
    CopyJobConfiguration configuration = CopyJobConfiguration.of(destinationTable, sourceTable);
    Job createdJob = bigquery.create(JobInfo.of(configuration), JobOption.fields(JobField.ETAG));
    CopyJobConfiguration createdConfiguration = createdJob.getConfiguration();
    assertNotNull(createdJob.getJobId());
    assertNotNull(createdConfiguration.getSourceTables());
    assertNotNull(createdConfiguration.getDestinationTable());
    assertNotNull(createdJob.getEtag());
    assertNull(createdJob.getStatistics());
    assertNull(createdJob.getStatus());
    assertNull(createdJob.getSelfLink());
    assertNull(createdJob.getUserEmail());
    Job remoteJob = bigquery.getJob(createdJob.getJobId(), JobOption.fields(JobField.ETAG));
    CopyJobConfiguration remoteConfiguration = remoteJob.getConfiguration();
    assertEquals(createdJob.getJobId(), remoteJob.getJobId());
    assertEquals(createdConfiguration.getSourceTables(), remoteConfiguration.getSourceTables());
    assertEquals(
        createdConfiguration.getDestinationTable(), remoteConfiguration.getDestinationTable());
    assertEquals(
        createdConfiguration.getCreateDisposition(), remoteConfiguration.getCreateDisposition());
    assertEquals(
        createdConfiguration.getWriteDisposition(), remoteConfiguration.getWriteDisposition());
    assertNotNull(remoteJob.getEtag());
    assertNull(remoteJob.getStatistics());
    assertNull(remoteJob.getStatus());
    assertNull(remoteJob.getSelfLink());
    assertNull(remoteJob.getUserEmail());
    Job completedJob =
        remoteJob.waitFor(
            RetryOption.initialRetryDelayDuration(Duration.ofSeconds(1)),
            RetryOption.totalTimeoutDuration(Duration.ofMinutes(1)));
    assertNotNull(completedJob);
    assertTrue(createdTable.delete());
    assertNull(completedJob.getStatus().getError());
    assertTrue(bigquery.delete(destinationTable));
  }

  @Test
  void testCopyJob() throws InterruptedException, TimeoutException {
    String sourceTableName = generateRandomName("test_copy_job_source_table");
    String destinationTableName = generateRandomName("test_copy_job_destination_table");
    TableId sourceTable = TableId.of(DATASET, sourceTableName);
    StandardTableDefinition tableDefinition = StandardTableDefinition.of(TABLE_SCHEMA);
    TableInfo tableInfo = TableInfo.of(sourceTable, tableDefinition);
    Table createdTable = bigquery.create(tableInfo);
    assertNotNull(createdTable);
    assertEquals(DATASET, createdTable.getTableId().getDataset());
    assertEquals(sourceTableName, createdTable.getTableId().getTable());

    TableId destinationTable = TableId.of(DATASET, destinationTableName);
    CopyJobConfiguration configuration = CopyJobConfiguration.of(destinationTable, sourceTable);
    Job remoteJob = bigquery.create(JobInfo.of(configuration));
    remoteJob = remoteJob.waitFor();
    assertNull(remoteJob.getStatus().getError());

    CopyStatistics copyStatistics = remoteJob.getStatistics();
    assertNotNull(copyStatistics);
    assertEquals(0, copyStatistics.getCopiedRows().longValue());
    assertEquals(0, copyStatistics.getCopiedLogicalBytes().longValue());

    Table remoteTable = bigquery.getTable(DATASET, destinationTableName);
    assertNotNull(remoteTable);
    assertEquals(destinationTable.getDataset(), remoteTable.getTableId().getDataset());
    assertEquals(destinationTableName, remoteTable.getTableId().getTable());
    assertEquals(TABLE_SCHEMA, remoteTable.getDefinition().getSchema());
    assertTrue(createdTable.delete());
    assertTrue(remoteTable.delete());
  }

  @Test
  void testCopyJobStatistics() throws InterruptedException, TimeoutException {
    String sourceTableName = generateRandomName("test_copy_job_statistics_source_table");
    String destinationTableName = generateRandomName("test_copy_job_statistics_destination_table");

    QueryJobConfiguration createTable =
        QueryJobConfiguration.newBuilder(
                String.format(
                    "CREATE TABLE %s AS SELECT num FROM UNNEST(GENERATE_ARRAY(0,5)) as num",
                    sourceTableName))
            .setDefaultDataset(DatasetId.of(DATASET))
            .setUseLegacySql(false)
            .build();
    bigquery.query(createTable);

    // Copy the created table.
    TableId sourceTable = TableId.of(DATASET, sourceTableName);
    TableId destinationTable = TableId.of(DATASET, destinationTableName);
    CopyJobConfiguration configuration = CopyJobConfiguration.of(destinationTable, sourceTable);
    Job remoteJob = bigquery.create(JobInfo.of(configuration));
    remoteJob = remoteJob.waitFor();
    assertNull(remoteJob.getStatus().getError());

    CopyStatistics copyStatistics = remoteJob.getStatistics();
    assertNotNull(copyStatistics);
    assertEquals(6, copyStatistics.getCopiedRows().longValue());
    // Assert != 0 since copied logical bytes is may return non-deterministic value due to how the
    // data is represented.
    assertNotEquals(0, copyStatistics.getCopiedLogicalBytes().longValue());
  }

  @Test
  void testSnapshotTableCopyJob() throws InterruptedException {
    String sourceTableName = generateRandomName("test_copy_job_base_table");
    String ddlTableName = TABLE_ID_SIMPLE.getTable();
    // this creates a snapshot table at specified snapshotTime
    String snapshotTableName = generateRandomName("test_snapshot_table");
    // Create source table with some data in it
    String ddlQuery =
        String.format(
            "CREATE OR REPLACE TABLE %s ("
                + "TimestampField TIMESTAMP OPTIONS(description='TimestampDescription'), "
                + "StringField STRING OPTIONS(description='StringDescription'), "
                + "BooleanField BOOLEAN OPTIONS(description='BooleanDescription') "
                + ") AS SELECT * FROM %s",
            sourceTableName, ddlTableName);
    QueryJobConfiguration ddlConfig =
        QueryJobConfiguration.newBuilder(ddlQuery).setDefaultDataset(DatasetId.of(DATASET)).build();
    TableId sourceTableId = TableId.of(DATASET, sourceTableName);
    TableResult result = bigquery.query(ddlConfig);
    assertNotNull(result.getJobId());
    assertEquals(SIMPLE_TABLE_SCHEMA, result.getSchema());
    Table remoteTable = bigquery.getTable(DATASET, sourceTableName);
    assertNotNull(remoteTable);

    // Create snapshot table using source table as the base table
    TableId snapshotTableId = TableId.of(DATASET, snapshotTableName);
    CopyJobConfiguration snapshotConfiguration =
        CopyJobConfiguration.newBuilder(snapshotTableId, sourceTableId)
            .setOperationType("SNAPSHOT")
            .build();
    Job createdJob = bigquery.create(JobInfo.of(snapshotConfiguration));
    CopyJobConfiguration createdConfiguration = createdJob.getConfiguration();
    assertNotNull(createdConfiguration.getSourceTables());
    assertNotNull(createdConfiguration.getOperationType());
    assertNotNull(createdConfiguration.getDestinationTable());
    Job completedJob = createdJob.waitFor();
    assertNull(completedJob.getStatus().getError());
    Table snapshotTable = bigquery.getTable(DATASET, snapshotTableName);
    assertNotNull(snapshotTable);
    assertEquals(snapshotTableId.getDataset(), snapshotTable.getTableId().getDataset());
    assertEquals(snapshotTableName, snapshotTable.getTableId().getTable());
    assertTrue(snapshotTable.getDefinition() instanceof SnapshotTableDefinition);
    assertEquals(SIMPLE_TABLE_SCHEMA, snapshotTable.getDefinition().getSchema());
    assertNotNull(((SnapshotTableDefinition) snapshotTable.getDefinition()).getSnapshotTime());
    assertEquals(
        sourceTableName,
        ((SnapshotTableDefinition) snapshotTable.getDefinition()).getBaseTableId().getTable());

    // Restore base table to a new table
    String restoredTableName = generateRandomName("test_restore_table");
    TableId restoredTableId = TableId.of(DATASET, restoredTableName);
    CopyJobConfiguration restoreConfiguration =
        CopyJobConfiguration.newBuilder(restoredTableId, snapshotTableId)
            .setOperationType("RESTORE")
            .build();
    Job createdRestoreJob = bigquery.create(JobInfo.of(restoreConfiguration));
    CopyJobConfiguration createdRestoreConfiguration = createdRestoreJob.getConfiguration();
    assertEquals(
        restoreConfiguration.getOperationType(), createdRestoreConfiguration.getOperationType());
    assertEquals(
        restoreConfiguration.getDestinationTable().getTable(),
        createdRestoreConfiguration.getDestinationTable().getTable());
    Job completedRestoreJob = createdRestoreJob.waitFor();
    assertNull(completedRestoreJob.getStatus().getError());
    Table restoredTable = bigquery.getTable(DATASET, restoredTableName);
    assertNotNull(restoredTable);
    assertEquals(restoredTableId.getDataset(), restoredTable.getTableId().getDataset());
    assertEquals(restoredTableName, restoredTable.getTableId().getTable());
    assertEquals(SIMPLE_TABLE_SCHEMA, restoredTable.getDefinition().getSchema());
    assertEquals(snapshotTable.getNumBytes(), restoredTable.getNumBytes());
    assertEquals(snapshotTable.getNumRows(), restoredTable.getNumRows());

    // Clean up
    assertTrue(remoteTable.delete());
    assertTrue(restoredTable.delete());
    assertTrue(snapshotTable.delete());
  }

  @Test
  void testCopyJobWithLabelsAndExpTime() throws InterruptedException {
    String destExpiryTime = "2099-12-31T23:59:59.999999999Z";
    String sourceTableName = generateRandomName("test_copy_job_source_table_label");
    String destinationTableName = generateRandomName("test_copy_job_destination_table_label");
    Map<String, String> labels = ImmutableMap.of("test_job_name", "test_copy_job");
    TableId sourceTable = TableId.of(DATASET, sourceTableName);
    StandardTableDefinition tableDefinition = StandardTableDefinition.of(TABLE_SCHEMA);
    TableInfo tableInfo = TableInfo.of(sourceTable, tableDefinition);
    Table createdTable = bigquery.create(tableInfo);
    assertNotNull(createdTable);
    TableId destinationTable = TableId.of(DATASET, destinationTableName);
    CopyJobConfiguration configuration =
        CopyJobConfiguration.newBuilder(destinationTable, sourceTable)
            .setLabels(labels)
            .setDestinationExpirationTime(destExpiryTime)
            .build();
    Job remoteJob = bigquery.create(JobInfo.of(configuration));
    remoteJob = remoteJob.waitFor();
    assertNull(remoteJob.getStatus().getError());
    CopyJobConfiguration copyJobConfiguration = remoteJob.getConfiguration();
    assertEquals(labels, copyJobConfiguration.getLabels());
    assertNotNull(copyJobConfiguration.getDestinationExpirationTime());
    assertEquals(destExpiryTime, copyJobConfiguration.getDestinationExpirationTime());
    Table remoteTable = bigquery.getTable(DATASET, destinationTableName);
    assertNotNull(remoteTable);
    assertTrue(createdTable.delete());
    assertTrue(remoteTable.delete());
  }

  /* TODO(prasmish): replicate the entire test case for executeSelect */
  @Test
  public void testQueryJob() throws InterruptedException, TimeoutException {
    String tableName = generateRandomName("test_query_job_table");
    String query = "SELECT TimestampField, StringField, BooleanField FROM " + TABLE_ID.getTable();
    TableId destinationTable = TableId.of(DATASET, tableName);
    QueryJobConfiguration configuration =
        QueryJobConfiguration.newBuilder(query)
            .setDefaultDataset(DatasetId.of(DATASET))
            .setDestinationTable(destinationTable)
            .build();
    Job remoteJob = bigquery.create(JobInfo.of(configuration));
    remoteJob = remoteJob.waitFor();
    assertNull(remoteJob.getStatus().getError());

    TableResult result = remoteJob.getQueryResults();
    assertNotNull(result.getJobId());
    assertEquals(QUERY_RESULT_SCHEMA, result.getSchema());
    int rowCount = 0;
    for (FieldValueList row : result.getValues()) {
      FieldValue timestampCell = row.get(0);
      FieldValue stringCell = row.get(1);
      FieldValue booleanCell = row.get(2);
      assertEquals(FieldValue.Attribute.PRIMITIVE, timestampCell.getAttribute());
      assertEquals(FieldValue.Attribute.PRIMITIVE, stringCell.getAttribute());
      assertEquals(FieldValue.Attribute.PRIMITIVE, booleanCell.getAttribute());
      assertEquals(1408452095220000L, timestampCell.getTimestampValue());
      assertEquals("stringValue", stringCell.getStringValue());
      assertFalse(booleanCell.getBooleanValue());
      rowCount++;
    }
    assertEquals(2, rowCount);
    assertTrue(bigquery.delete(destinationTable));
    Job queryJob = bigquery.getJob(remoteJob.getJobId());
    JobStatistics.QueryStatistics statistics = queryJob.getStatistics();
    if (statistics.getBiEngineStats() != null) {
      assertEquals("DISABLED", statistics.getBiEngineStats().getBiEngineMode());
      assertEquals(
          "OTHER_REASON", statistics.getBiEngineStats().getBiEngineReasons().get(0).getCode());
      assertEquals(
          "Only SELECT queries without a destination table can be accelerated.",
          statistics.getBiEngineStats().getBiEngineReasons().get(0).getMessage());
    }
    assertNotNull(statistics.getQueryPlan());
  }

  /* TODO(prasmish): replicate the entire test case for executeSelect */
  @Test
  void testQueryJobWithConnectionProperties() throws InterruptedException {
    String tableName = generateRandomName("test_query_job_table_connection_properties");
    String query = "SELECT TimestampField, StringField, BooleanField FROM " + TABLE_ID.getTable();
    TableId destinationTable = TableId.of(DATASET, tableName);
    QueryJobConfiguration configuration =
        QueryJobConfiguration.newBuilder(query)
            .setDefaultDataset(DatasetId.of(DATASET))
            .setDestinationTable(destinationTable)
            .setConnectionProperties(CONNECTION_PROPERTIES)
            .build();
    Job remoteJob = bigquery.create(JobInfo.of(configuration));
    remoteJob = remoteJob.waitFor();
    assertNull(remoteJob.getStatus().getError());
    QueryJobConfiguration jobConfiguration = remoteJob.getConfiguration();
    assertEquals(CONNECTION_PROPERTIES, jobConfiguration.getConnectionProperties());
    assertTrue(bigquery.delete(destinationTable));
  }

  /* TODO(prasmish): replicate the entire test case for executeSelect */
  @Test
  void testQueryJobWithLabels() throws InterruptedException, TimeoutException {
    String tableName = generateRandomName("test_query_job_table");
    String query = "SELECT TimestampField, StringField, BooleanField FROM " + TABLE_ID.getTable();
    Map<String, String> labels = ImmutableMap.of("test-job-name", "test-query-job");
    TableId destinationTable = TableId.of(DATASET, tableName);
    try {
      QueryJobConfiguration configuration =
          QueryJobConfiguration.newBuilder(query)
              .setDefaultDataset(DatasetId.of(DATASET))
              .setDestinationTable(destinationTable)
              .setLabels(labels)
              .build();
      Job remoteJob = bigquery.create(JobInfo.of(configuration));
      remoteJob = remoteJob.waitFor();
      assertNull(remoteJob.getStatus().getError());
      QueryJobConfiguration queryJobConfiguration = remoteJob.getConfiguration();
      assertEquals(labels, queryJobConfiguration.getLabels());
    } finally {
      bigquery.delete(destinationTable);
    }
  }

  @Test
  void testQueryJobWithSearchReturnsSearchStatisticsUnused() throws InterruptedException {
    String tableName = generateRandomName("test_query_job_table");
    String query =
        "SELECT * FROM " + TABLE_ID.getTable() + " WHERE search(StringField, \"stringValue\")";
    TableId destinationTable = TableId.of(DATASET, tableName);
    try {
      QueryJobConfiguration configuration =
          QueryJobConfiguration.newBuilder(query)
              .setDefaultDataset(DatasetId.of(DATASET))
              .setDestinationTable(destinationTable)
              .build();
      Job remoteJob = bigquery.create(JobInfo.of(configuration));
      remoteJob = remoteJob.waitFor();
      assertNull(remoteJob.getStatus().getError());
      JobStatistics.QueryStatistics stats = remoteJob.getStatistics();
      assertNotNull(stats.getSearchStats());
      assertEquals("UNUSED", stats.getSearchStats().getIndexUsageMode());
      assertNotNull(stats.getSearchStats().getIndexUnusedReasons());
      assertEquals(
          "INDEX_CONFIG_NOT_AVAILABLE",
          stats.getSearchStats().getIndexUnusedReasons().get(0).getCode());
    } finally {
      bigquery.delete(destinationTable);
    }
  }

  /* TODO(prasmish): replicate the entire test case for executeSelect */
  @Test
  void testQueryJobWithRangePartitioning() throws InterruptedException {
    String tableName = generateRandomName("test_query_job_table_rangepartitioning");
    String query =
        "SELECT IntegerField, TimestampField, StringField, BooleanField FROM "
            + TABLE_ID.getTable();
    TableId destinationTable = TableId.of(DATASET, tableName);
    try {
      QueryJobConfiguration configuration =
          QueryJobConfiguration.newBuilder(query)
              .setDefaultDataset(DatasetId.of(DATASET))
              .setDestinationTable(destinationTable)
              .setRangePartitioning(RANGE_PARTITIONING)
              .build();
      Job remoteJob = bigquery.create(JobInfo.of(configuration));
      remoteJob = remoteJob.waitFor();
      assertNull(remoteJob.getStatus().getError());
      QueryJobConfiguration queryJobConfiguration = remoteJob.getConfiguration();
      assertEquals(RANGE, queryJobConfiguration.getRangePartitioning().getRange());
      assertEquals(RANGE_PARTITIONING, queryJobConfiguration.getRangePartitioning());
    } finally {
      bigquery.delete(destinationTable);
    }
  }

  @Test
  void testLoadJobWithRangePartitioning() throws InterruptedException {
    String tableName = generateRandomName("test_load_job_table_rangepartitioning");
    TableId destinationTable = TableId.of(DATASET, tableName);
    try {
      LoadJobConfiguration configuration =
          LoadJobConfiguration.newBuilder(
                  TABLE_ID, "gs://" + BUCKET + "/" + JSON_LOAD_FILE, FormatOptions.json())
              .setCreateDisposition(JobInfo.CreateDisposition.CREATE_IF_NEEDED)
              .setSchema(TABLE_SCHEMA)
              .setRangePartitioning(RANGE_PARTITIONING)
              .setDestinationTable(destinationTable)
              .build();
      Job job = bigquery.create(JobInfo.of(configuration));
      job = job.waitFor();
      assertNull(job.getStatus().getError());
      LoadJobConfiguration loadJobConfiguration = job.getConfiguration();
      assertEquals(RANGE, loadJobConfiguration.getRangePartitioning().getRange());
      assertEquals(RANGE_PARTITIONING, loadJobConfiguration.getRangePartitioning());
    } finally {
      bigquery.delete(destinationTable);
    }
  }

  @Test
  void testLoadJobWithDecimalTargetTypes() throws InterruptedException {
    String tableName = generateRandomName("test_load_job_table_parquet_decimalTargetTypes");
    TableId destinationTable = TableId.of(DATASET, tableName);
    String sourceUri = "gs://" + CLOUD_SAMPLES_DATA + "/bigquery/numeric/numeric_38_12.parquet";
    try {
      LoadJobConfiguration configuration =
          LoadJobConfiguration.newBuilder(destinationTable, sourceUri, FormatOptions.parquet())
              .setCreateDisposition(JobInfo.CreateDisposition.CREATE_IF_NEEDED)
              .setDecimalTargetTypes(ImmutableList.of("NUMERIC", "BIGNUMERIC", "STRING"))
              .build();
      Job job = bigquery.create(JobInfo.of(configuration));
      job = job.waitFor();
      assertNull(job.getStatus().getError());
      LoadJobConfiguration loadJobConfiguration = job.getConfiguration();
      assertEquals(
          ImmutableList.of("NUMERIC", "BIGNUMERIC", "STRING"),
          loadJobConfiguration.getDecimalTargetTypes());
      Table remoteTable = bigquery.getTable(DATASET, tableName);
      assertNotNull(remoteTable);
      assertEquals(
          "BIGNUMERIC",
          remoteTable.getDefinition().getSchema().getFields().get(0).getType().toString());
    } finally {
      bigquery.delete(destinationTable);
    }
  }

  @Test
  void testExternalTableWithDecimalTargetTypes() throws InterruptedException {
    String tableName = generateRandomName("test_create_external_table_parquet_decimalTargetTypes");
    TableId destinationTable = TableId.of(DATASET, tableName);
    String sourceUri = "gs://" + CLOUD_SAMPLES_DATA + "/bigquery/numeric/numeric_38_12.parquet";
    ExternalTableDefinition externalTableDefinition =
        ExternalTableDefinition.newBuilder(sourceUri, FormatOptions.parquet())
            .setDecimalTargetTypes(ImmutableList.of("NUMERIC", "BIGNUMERIC", "STRING"))
            .build();
    TableInfo tableInfo = TableInfo.of(destinationTable, externalTableDefinition);
    Table createdTable = bigquery.create(tableInfo);
    assertNotNull(createdTable);
    Table remoteTable = bigquery.getTable(DATASET, tableName);
    assertNotNull(remoteTable);
    assertEquals(
        "BIGNUMERIC",
        remoteTable.getDefinition().getSchema().getFields().get(0).getType().toString());
    assertTrue(remoteTable.delete());
  }

  @Test
  void testQueryJobWithDryRun() throws InterruptedException, TimeoutException {
    String tableName = generateRandomName("test_query_job_table");
    String query = "SELECT TimestampField, StringField, BooleanField FROM " + TABLE_ID.getTable();
    TableId destinationTable = TableId.of(DATASET, tableName);
    QueryJobConfiguration configuration =
        QueryJobConfiguration.newBuilder(query)
            .setDefaultDataset(DatasetId.of(DATASET))
            .setDestinationTable(destinationTable)
            .setDryRun(true)
            .build();
    Job remoteJob = bigquery.create(JobInfo.of(configuration));
    assertNull(remoteJob.getJobId().getJob());
    remoteJob.getStatistics();
    assertEquals(DONE, remoteJob.getStatus().getState());
    assertNotNull(remoteJob.getConfiguration());
  }

  @Test
  void testExtractJob() throws InterruptedException, TimeoutException {
    String tableName = generateRandomName("test_export_job_table");
    TableId destinationTable = TableId.of(DATASET, tableName);
    Map<String, String> labels = ImmutableMap.of("test-job-name", "test-load-extract-job");
    LoadJobConfiguration configuration =
        LoadJobConfiguration.newBuilder(destinationTable, "gs://" + BUCKET + "/" + LOAD_FILE)
            .setSchema(SIMPLE_SCHEMA)
            .setLabels(labels)
            .build();
    Job remoteLoadJob = bigquery.create(JobInfo.of(configuration));
    remoteLoadJob = remoteLoadJob.waitFor();
    assertNull(remoteLoadJob.getStatus().getError());
    LoadJobConfiguration loadJobConfiguration = remoteLoadJob.getConfiguration();
    assertEquals(labels, loadJobConfiguration.getLabels());
    LoadStatistics loadStatistics = remoteLoadJob.getStatistics();
    assertNotNull(loadStatistics);

    ExtractJobConfiguration extractConfiguration =
        ExtractJobConfiguration.newBuilder(destinationTable, "gs://" + BUCKET + "/" + EXTRACT_FILE)
            .setPrintHeader(false)
            .build();
    Job remoteExtractJob = bigquery.create(JobInfo.of(extractConfiguration));
    remoteExtractJob = remoteExtractJob.waitFor();
    assertNull(remoteExtractJob.getStatus().getError());

    ExtractStatistics extractStatistics = remoteExtractJob.getStatistics();
    assertNotNull(extractStatistics);
    assertEquals(1L, extractStatistics.getDestinationUriFileCounts().size());
    assertEquals(
        loadStatistics.getOutputBytes().longValue(), extractStatistics.getInputBytes().longValue());
    assertThat(extractStatistics.getTotalSlotMs()).isGreaterThan(0L);

    String extractedCsv =
        new String(storage.readAllBytes(BUCKET, EXTRACT_FILE), StandardCharsets.UTF_8);
    assertEquals(
        Sets.newHashSet(CSV_CONTENT.split("\n")), Sets.newHashSet(extractedCsv.split("\n")));
    assertTrue(bigquery.delete(destinationTable));
  }

  @Test
  void testExtractJobWithModel() throws InterruptedException {
    String modelName = RemoteBigQueryHelper.generateModelName();
    String sql =
        "CREATE MODEL `"
            + MODEL_DATASET
            + "."
            + modelName
            + "`"
            + "OPTIONS ( "
            + "model_type='linear_reg', "
            + "max_iterations=1, "
            + "learn_rate=0.4, "
            + "learn_rate_strategy='constant' "
            + ") AS ( "
            + "	SELECT 'a' AS f1, 2.0 AS label "
            + "UNION ALL "
            + "SELECT 'b' AS f1, 3.8 AS label "
            + ")";

    QueryJobConfiguration config = QueryJobConfiguration.newBuilder(sql).build();
    Job job = bigquery.create(JobInfo.of(JobId.of(), config));
    job.waitFor();
    assertNull(job.getStatus().getError());
    ModelId destinationModel = ModelId.of(MODEL_DATASET, modelName);
    assertNotNull(destinationModel);
    ExtractJobConfiguration extractConfiguration =
        ExtractJobConfiguration.newBuilder(
                destinationModel, "gs://" + BUCKET + "/" + EXTRACT_MODEL_FILE)
            .setPrintHeader(false)
            .build();
    Job remoteExtractJob = bigquery.create(JobInfo.of(extractConfiguration));
    remoteExtractJob = remoteExtractJob.waitFor();
    assertNull(remoteExtractJob.getStatus().getError());
    assertTrue(bigquery.delete(destinationModel));
  }

  @Test
  void testExtractJobWithLabels() throws InterruptedException, TimeoutException {
    String tableName = generateRandomName("test_export_job_table_label");
    Map<String, String> labels = ImmutableMap.of("test_job_name", "test_export_job");
    TableId destinationTable = TableId.of(DATASET, tableName);
    LoadJobConfiguration configuration =
        LoadJobConfiguration.newBuilder(destinationTable, "gs://" + BUCKET + "/" + LOAD_FILE)
            .setSchema(SIMPLE_SCHEMA)
            .build();
    Job remoteLoadJob = bigquery.create(JobInfo.of(configuration));
    remoteLoadJob = remoteLoadJob.waitFor();
    assertNull(remoteLoadJob.getStatus().getError());

    ExtractJobConfiguration extractConfiguration =
        ExtractJobConfiguration.newBuilder(destinationTable, "gs://" + BUCKET + "/" + EXTRACT_FILE)
            .setLabels(labels)
            .setPrintHeader(false)
            .build();
    Job remoteExtractJob = bigquery.create(JobInfo.of(extractConfiguration));
    remoteExtractJob = remoteExtractJob.waitFor();
    assertNull(remoteExtractJob.getStatus().getError());
    ExtractJobConfiguration extractJobConfiguration = remoteExtractJob.getConfiguration();
    assertEquals(labels, extractJobConfiguration.getLabels());
    assertTrue(bigquery.delete(destinationTable));
  }

  @Test
  void testCancelJob() throws InterruptedException, TimeoutException {
    String destinationTableName = generateRandomName("test_cancel_query_job_table");
    String query = "SELECT TimestampField, StringField, BooleanField FROM " + TABLE_ID.getTable();
    TableId destinationTable = TableId.of(DATASET, destinationTableName);
    QueryJobConfiguration configuration =
        QueryJobConfiguration.newBuilder(query)
            .setDefaultDataset(DatasetId.of(DATASET))
            .setDestinationTable(destinationTable)
            .build();
    Job remoteJob = bigquery.create(JobInfo.of(configuration));
    assertTrue(remoteJob.cancel());
  }

  @Test
  void testCancelNonExistingJob() {
    assertFalse(globalBigQuery.cancel("test_cancel_non_existing_job"));
  }

  @Test
  void testInsertFromFile() throws InterruptedException, IOException, TimeoutException {
    String destinationTableName = generateRandomName("test_insert_from_file_table");
    TableId tableId = TableId.of(DATASET, destinationTableName);
    WriteChannelConfiguration configuration =
        WriteChannelConfiguration.newBuilder(tableId)
            .setFormatOptions(FormatOptions.json())
            .setCreateDisposition(JobInfo.CreateDisposition.CREATE_IF_NEEDED)
            .setSchema(TABLE_SCHEMA)
            .build();
    try (TableDataWriteChannel channel = bigquery.writer(configuration)) {
      // A zero byte write should not throw an exception.
      assertEquals(0, channel.write(ByteBuffer.wrap("".getBytes(StandardCharsets.UTF_8))));
    }
    TableDataWriteChannel channel = bigquery.writer(configuration);
    try {
      channel.write(ByteBuffer.wrap(JSON_CONTENT.getBytes(StandardCharsets.UTF_8)));
    } finally {
      channel.close();
    }
    // Channel must close before retrieving the job
    Job job = channel.getJob().waitFor();
    LoadStatistics statistics = job.getStatistics();
    assertEquals(1L, statistics.getInputFiles().longValue());
    assertEquals(2L, statistics.getOutputRows().longValue());
    LoadJobConfiguration jobConfiguration = job.getConfiguration();
    assertEquals(TABLE_SCHEMA, jobConfiguration.getSchema());
    assertNull(jobConfiguration.getSourceUris());
    assertNull(job.getStatus().getError());
    Page<FieldValueList> rows = bigquery.listTableData(tableId);
    int rowCount = 0;
    for (FieldValueList row : rows.getValues()) {
      FieldValue timestampCell = row.get(0);
      FieldValue stringCell = row.get(1);
      FieldValue integerArrayCell = row.get(2);
      FieldValue booleanCell = row.get(3);
      FieldValue bytesCell = row.get(4);
      FieldValue recordCell = row.get(5);
      FieldValue integerCell = row.get(6);
      FieldValue floatCell = row.get(7);
      FieldValue geographyCell = row.get(8);
      FieldValue numericCell = row.get(9);
      assertEquals(FieldValue.Attribute.PRIMITIVE, timestampCell.getAttribute());
      assertEquals(FieldValue.Attribute.PRIMITIVE, stringCell.getAttribute());
      assertEquals(FieldValue.Attribute.REPEATED, integerArrayCell.getAttribute());
      assertEquals(FieldValue.Attribute.PRIMITIVE, booleanCell.getAttribute());
      assertEquals(FieldValue.Attribute.PRIMITIVE, bytesCell.getAttribute());
      assertEquals(FieldValue.Attribute.RECORD, recordCell.getAttribute());
      assertEquals(FieldValue.Attribute.PRIMITIVE, integerCell.getAttribute());
      assertEquals(FieldValue.Attribute.PRIMITIVE, floatCell.getAttribute());
      assertEquals(FieldValue.Attribute.PRIMITIVE, geographyCell.getAttribute());
      assertEquals(FieldValue.Attribute.PRIMITIVE, numericCell.getAttribute());
      assertEquals(1408452095220000L, timestampCell.getTimestampValue());
      assertEquals("stringValue", stringCell.getStringValue());
      assertEquals(0, integerArrayCell.getRepeatedValue().get(0).getLongValue());
      assertEquals(1, integerArrayCell.getRepeatedValue().get(1).getLongValue());
      assertFalse(booleanCell.getBooleanValue());
      assertArrayEquals(BYTES, bytesCell.getBytesValue());
      assertEquals(-14182916000000L, recordCell.getRecordValue().get(0).getTimestampValue());
      assertTrue(recordCell.getRecordValue().get(1).isNull());
      assertEquals(1, recordCell.getRecordValue().get(2).getRepeatedValue().get(0).getLongValue());
      assertEquals(0, recordCell.getRecordValue().get(2).getRepeatedValue().get(1).getLongValue());
      assertTrue(recordCell.getRecordValue().get(3).getBooleanValue());
      assertEquals(3, integerCell.getLongValue());
      assertEquals(1.2, floatCell.getDoubleValue(), 0.0001);
      assertEquals("POINT(-122.35022 47.649154)", geographyCell.getStringValue());
      assertEquals(new BigDecimal("123456.789012345"), numericCell.getNumericValue());
      rowCount++;
    }
    assertEquals(2, rowCount);
    assertTrue(bigquery.delete(tableId));
  }

  @Test
  void testInsertFromFileWithLabels() throws InterruptedException, IOException, TimeoutException {
    String destinationTableName = generateRandomName("test_insert_from_file_table_with_labels");
    TableId tableId = TableId.of(DATASET, destinationTableName);
    WriteChannelConfiguration configuration =
        WriteChannelConfiguration.newBuilder(tableId)
            .setFormatOptions(FormatOptions.json())
            .setCreateDisposition(JobInfo.CreateDisposition.CREATE_IF_NEEDED)
            .setSchema(TABLE_SCHEMA)
            .setLabels(LABELS)
            .build();
    try (TableDataWriteChannel channel = bigquery.writer(configuration)) {
      // A zero byte write should not throw an exception.
      assertEquals(0, channel.write(ByteBuffer.wrap("".getBytes(StandardCharsets.UTF_8))));
    }
    TableDataWriteChannel channel = bigquery.writer(configuration);
    try {
      channel.write(ByteBuffer.wrap(JSON_CONTENT.getBytes(StandardCharsets.UTF_8)));
    } finally {
      channel.close();
    }
    // Channel must close before retrieving the job
    Job job = channel.getJob().waitFor();
    LoadJobConfiguration jobConfiguration = job.getConfiguration();
    assertEquals(TABLE_SCHEMA, jobConfiguration.getSchema());
    assertEquals(LABELS, jobConfiguration.getLabels());
    assertNull(job.getStatus().getError());
    assertTrue(bigquery.delete(tableId));
  }

  @Test
  void testInsertWithDecimalTargetTypes()
      throws InterruptedException, IOException, TimeoutException {
    String destinationTableName =
        generateRandomName("test_insert_from_file_table_with_decimal_target_type");
    TableId tableId = TableId.of(DATASET, destinationTableName);
    WriteChannelConfiguration configuration =
        WriteChannelConfiguration.newBuilder(tableId)
            .setCreateDisposition(JobInfo.CreateDisposition.CREATE_IF_NEEDED)
            .setAutodetect(true)
            .setDecimalTargetTypes(ImmutableList.of("STRING", "NUMERIC", "BIGNUMERIC"))
            .build();
    TableDataWriteChannel channel = bigquery.writer(configuration);
    try {
      channel.write(ByteBuffer.wrap("foo".getBytes(StandardCharsets.UTF_8)));
    } finally {
      channel.close();
    }
    // Channel must close before retrieving the job
    Job job = channel.getJob().waitFor();
    LoadJobConfiguration jobConfiguration = job.getConfiguration();
    assertNull(job.getStatus().getError());
    assertEquals(
        ImmutableList.of("STRING", "NUMERIC", "BIGNUMERIC"),
        jobConfiguration.getDecimalTargetTypes());
    assertTrue(bigquery.delete(tableId));
  }

  @Test
  void testLocation() throws Exception {
    String location = "EU";
    String wrongLocation = "US";

    assertThat(location).isNotEqualTo(wrongLocation);

    Tracer tracer = otel.getTracer("Test Tracer");
    BigQuery otelBigquery =
        globalBigQuery.getOptions().toBuilder()
            .setEnableOpenTelemetryTracing(true)
            .setOpenTelemetryTracer(tracer)
            .build()
            .getService();

    String datasetName = "locationset_" + UUID.randomUUID().toString().replace("-", "_");
    Dataset dataset =
        globalBigQuery.create(DatasetInfo.newBuilder(datasetName).setLocation(location).build());
    try {
      TableId tableId = TableId.of(dataset.getDatasetId().getDataset(), "sometable");
      Schema schema = Schema.of(Field.of("name", LegacySQLTypeName.STRING));
      TableDefinition tableDef = StandardTableDefinition.of(schema);
      Table table = globalBigQuery.create(TableInfo.newBuilder(tableId, tableDef).build());

      String query =
          String.format(
              "SELECT * FROM `%s.%s.%s`",
              table.getTableId().getProject(),
              table.getTableId().getDataset(),
              table.getTableId().getTable());

      // Test create/get
      Job job =
          otelBigquery.create(
              JobInfo.of(
                  JobId.newBuilder().setLocation(location).build(),
                  QueryJobConfiguration.of(query)));
      job = job.waitFor();
      assertThat(job.getStatus().getError()).isNull();

      assertThat(job.getJobId().getLocation()).isEqualTo(location);

      JobId jobId = job.getJobId();
      JobId wrongId = jobId.toBuilder().setLocation(wrongLocation).build();

      // Getting with location should work.
      assertThat(otelBigquery.getJob(jobId)).isNotNull();
      // Getting with wrong location shouldn't work.
      assertThat(otelBigquery.getJob(wrongId)).isNull();

      // Cancelling with location should work. (Cancelling already finished job is fine.)
      assertThat(otelBigquery.cancel(jobId)).isTrue();
      // Cancelling with wrong location shouldn't work.
      assertThat(otelBigquery.cancel(wrongId)).isFalse();

      // Test query
      assertThat(
              otelBigquery
                  .query(
                      QueryJobConfiguration.of(query),
                      JobId.newBuilder().setLocation(location).build())
                  .iterateAll())
          .isEmpty();

      assertThrows(
          BigQueryException.class,
          () ->
              otelBigquery
                  .query(
                      QueryJobConfiguration.of(query),
                      JobId.newBuilder().setLocation(wrongLocation).build())
                  .iterateAll(),
          "querying a table with wrong location shouldn't work");

      // Test write
      {
        WriteChannelConfiguration writeChannelConfiguration =
            WriteChannelConfiguration.newBuilder(tableId)
                .setFormatOptions(FormatOptions.csv())
                .build();
        try (TableDataWriteChannel writer =
            otelBigquery.writer(
                JobId.newBuilder().setLocation(location).build(), writeChannelConfiguration)) {
          writer.write(ByteBuffer.wrap("foo".getBytes()));
          assertEquals(
              OTEL_ATTRIBUTES
                  .get("com.google.cloud.bigquery.TableDataWriteChannel.open")
                  .get(AttributeKey.stringKey("bq.job.location")),
              location);
        }

        assertThrows(
            BigQueryException.class,
            () -> {
              try (TableDataWriteChannel ignore =
                  otelBigquery.writer(
                      JobId.newBuilder().setLocation(wrongLocation).build(),
                      writeChannelConfiguration)) {}
            },
            "writing to a table with wrong location shouldn't work");
      }
    } finally {
      RemoteBigQueryHelper.forceDelete(globalBigQuery, datasetName);
    }
  }

  @Test
  void testWriteChannelPreserveAsciiControlCharacters()
      throws InterruptedException, IOException, TimeoutException {
    String destinationTableName =
        generateRandomName("test_write_channel_preserve_ascii_control_characters");
    TableId tableId = TableId.of(DATASET, destinationTableName);
    WriteChannelConfiguration configuration =
        WriteChannelConfiguration.newBuilder(tableId)
            .setFormatOptions(
                FormatOptions.csv().toBuilder().setPreserveAsciiControlCharacters(true).build())
            .setCreateDisposition(JobInfo.CreateDisposition.CREATE_IF_NEEDED)
            .setSchema(SIMPLE_SCHEMA)
            .build();
    TableDataWriteChannel channel = bigquery.writer(configuration);
    try {
      channel.write(ByteBuffer.wrap("\u0000".getBytes(StandardCharsets.UTF_8)));
    } finally {
      channel.close();
    }
    // Channel must close before retrieving the job
    Job job = channel.getJob().waitFor();
    assertNull(job.getStatus().getError());
    Page<FieldValueList> rows = bigquery.listTableData(tableId);
    FieldValueList row = rows.getValues().iterator().next();
    assertEquals("\u0000", row.get(0).getStringValue());
    assertTrue(bigquery.delete(tableId));
  }

  @Test
  void testLoadJobPreserveAsciiControlCharacters() throws InterruptedException {
    String destinationTableName =
        generateRandomName("test_load_job_preserve_ascii_control_characters");
    TableId destinationTable = TableId.of(DATASET, destinationTableName);

    try {
      LoadJobConfiguration configuration =
          LoadJobConfiguration.newBuilder(destinationTable, "gs://" + BUCKET + "/" + LOAD_FILE_NULL)
              .setFormatOptions(
                  CsvOptions.newBuilder().setPreserveAsciiControlCharacters(true).build())
              .setSchema(SIMPLE_SCHEMA)
              .build();
      Job remoteLoadJob = bigquery.create(JobInfo.of(configuration));
      remoteLoadJob = remoteLoadJob.waitFor();
      assertNull(remoteLoadJob.getStatus().getError());
    } finally {
      assertTrue(bigquery.delete(destinationTable));
    }
  }

  @Test
  void testReferenceFileSchemaUriForAvro() {
    try {
      String destinationTableName = generateRandomName("test_reference_file_schema_avro");
      TableId tableId = TableId.of(DATASET, destinationTableName);
      Schema expectedSchema =
          Schema.of(
              Field.newBuilder("username", StandardSQLTypeName.STRING)
                  .setMode(Mode.NULLABLE)
                  .build(),
              Field.newBuilder("tweet", StandardSQLTypeName.STRING).setMode(Mode.NULLABLE).build(),
              Field.newBuilder("timestamp", StandardSQLTypeName.STRING)
                  .setMode(Mode.NULLABLE)
                  .build(),
              Field.newBuilder("likes", StandardSQLTypeName.INT64).setMode(Mode.NULLABLE).build());

      // By default, the table should have c-twitter schema because it is lexicographically last.
      // a-twitter schema (username, tweet, timestamp, likes)
      // b-twitter schema (username, tweet, timestamp)
      // c-twitter schema (username, tweet)
      List<String> SOURCE_URIS =
          ImmutableList.of(
              "gs://"
                  + CLOUD_SAMPLES_DATA
                  + "/bigquery/federated-formats-reference-file-schema/a-twitter.avro",
              "gs://"
                  + CLOUD_SAMPLES_DATA
                  + "/bigquery/federated-formats-reference-file-schema/b-twitter.avro",
              "gs://"
                  + CLOUD_SAMPLES_DATA
                  + "/bigquery/federated-formats-reference-file-schema/c-twitter.avro");

      // Because referenceFileSchemaUri is set as a-twitter, the table will have a-twitter schema
      String referenceFileSchema =
          "gs://"
              + CLOUD_SAMPLES_DATA
              + "/bigquery/federated-formats-reference-file-schema/a-twitter.avro";

      LoadJobConfiguration loadJobConfiguration =
          LoadJobConfiguration.newBuilder(tableId, SOURCE_URIS, FormatOptions.avro())
              .setReferenceFileSchemaUri(referenceFileSchema)
              .build();

      Job job = bigquery.create(JobInfo.of(loadJobConfiguration));
      // Blocks until this load table job completes its execution, either failing or succeeding.
      job = job.waitFor();
      assertTrue(job.isDone());

      LoadJobConfiguration actualLoadJobConfiguration = job.getConfiguration();
      Table generatedTable = bigquery.getTable(actualLoadJobConfiguration.getDestinationTable());

      assertEquals(expectedSchema, generatedTable.getDefinition().getSchema());
      // clean up after test to avoid conflict with other tests
      assertTrue(bigquery.delete(tableId));
    } catch (BigQueryException | InterruptedException e) {
      System.out.println("Column not added during load append \n" + e);
    }
  }

  @Test
  void testReferenceFileSchemaUriForParquet() {
    try {
      String destinationTableName = generateRandomName("test_reference_file_schema_parquet");
      TableId tableId = TableId.of(DATASET, destinationTableName);
      Schema expectedSchema =
          Schema.of(
              Field.newBuilder("username", StandardSQLTypeName.STRING)
                  .setMode(Mode.NULLABLE)
                  .build(),
              Field.newBuilder("tweet", StandardSQLTypeName.STRING).setMode(Mode.NULLABLE).build(),
              Field.newBuilder("timestamp", StandardSQLTypeName.STRING)
                  .setMode(Mode.NULLABLE)
                  .build(),
              Field.newBuilder("likes", StandardSQLTypeName.INT64).setMode(Mode.NULLABLE).build());

      // By default, the table should have c-twitter schema because it is lexicographically last.
      // a-twitter schema (username, tweet, timestamp, likes)
      // b-twitter schema (username, tweet, timestamp)
      // c-twitter schema (username, tweet)
      List<String> SOURCE_URIS =
          ImmutableList.of(
              "gs://"
                  + CLOUD_SAMPLES_DATA
                  + "/bigquery/federated-formats-reference-file-schema/a-twitter.parquet",
              "gs://"
                  + CLOUD_SAMPLES_DATA
                  + "/bigquery/federated-formats-reference-file-schema/b-twitter.parquet",
              "gs://"
                  + CLOUD_SAMPLES_DATA
                  + "/bigquery/federated-formats-reference-file-schema/c-twitter.parquet");

      // Because referenceFileSchemaUri is set as a-twitter, the table will have a-twitter schema
      String referenceFileSchema =
          "gs://"
              + CLOUD_SAMPLES_DATA
              + "/bigquery/federated-formats-reference-file-schema/a-twitter.parquet";

      LoadJobConfiguration loadJobConfiguration =
          LoadJobConfiguration.newBuilder(tableId, SOURCE_URIS, FormatOptions.parquet())
              .setReferenceFileSchemaUri(referenceFileSchema)
              .build();

      Job job = bigquery.create(JobInfo.of(loadJobConfiguration));
      // Blocks until this load table job completes its execution, either failing or succeeding.
      job = job.waitFor();
      assertTrue(job.isDone());
      LoadJobConfiguration actualLoadJobConfiguration = job.getConfiguration();
      Table generatedTable = bigquery.getTable(actualLoadJobConfiguration.getDestinationTable());

      assertEquals(expectedSchema, generatedTable.getDefinition().getSchema());
      // clean up after test to avoid conflict with other tests
      assertTrue(bigquery.delete(tableId));
    } catch (BigQueryException | InterruptedException e) {
      System.out.println("Column not added during load append \n" + e);
    }
  }

  @Test
  void testCreateExternalTableWithReferenceFileSchemaAvro() {
    String destinationTableName =
        generateRandomName("test_create_external_table_reference_file_schema_avro");
    TableId tableId = TableId.of(DATASET, destinationTableName);
    Schema expectedSchema =
        Schema.of(
            Field.newBuilder("username", StandardSQLTypeName.STRING).setMode(Mode.NULLABLE).build(),
            Field.newBuilder("tweet", StandardSQLTypeName.STRING).setMode(Mode.NULLABLE).build(),
            Field.newBuilder("timestamp", StandardSQLTypeName.STRING)
                .setMode(Mode.NULLABLE)
                .build(),
            Field.newBuilder("likes", StandardSQLTypeName.INT64).setMode(Mode.NULLABLE).build());
    String CLOUD_SAMPLES_DATA = "cloud-samples-data";

    // By default, the table should have c-twitter schema because it is lexicographically last.
    // a-twitter schema (username, tweet, timestamp, likes)
    // b-twitter schema (username, tweet, timestamp)
    // c-twitter schema (username, tweet)
    String SOURCE_URI =
        "gs://" + CLOUD_SAMPLES_DATA + "/bigquery/federated-formats-reference-file-schema/*.avro";

    // Because referenceFileSchemaUri is set as a-twitter, the table will have a-twitter schema
    String referenceFileSchema =
        "gs://"
            + CLOUD_SAMPLES_DATA
            + "/bigquery/federated-formats-reference-file-schema/a-twitter.avro";

    ExternalTableDefinition externalTableDefinition =
        ExternalTableDefinition.newBuilder(SOURCE_URI, FormatOptions.avro())
            .setReferenceFileSchemaUri(referenceFileSchema)
            .build();
    TableInfo tableInfo = TableInfo.of(tableId, externalTableDefinition);
    Table createdTable = bigquery.create(tableInfo);
    Table generatedTable = bigquery.getTable(createdTable.getTableId());
    assertEquals(expectedSchema, generatedTable.getDefinition().getSchema());
    // clean up after test to avoid conflict with other tests
    assertTrue(bigquery.delete(tableId));
  }

  @Test
  void testCreateExternalTableWithReferenceFileSchemaParquet() {
    String destinationTableName =
        generateRandomName("test_create_external_table_reference_file_schema_parquet");
    TableId tableId = TableId.of(DATASET, destinationTableName);
    Schema expectedSchema =
        Schema.of(
            Field.newBuilder("username", StandardSQLTypeName.STRING).setMode(Mode.NULLABLE).build(),
            Field.newBuilder("tweet", StandardSQLTypeName.STRING).setMode(Mode.NULLABLE).build(),
            Field.newBuilder("timestamp", StandardSQLTypeName.STRING)
                .setMode(Mode.NULLABLE)
                .build(),
            Field.newBuilder("likes", StandardSQLTypeName.INT64).setMode(Mode.NULLABLE).build());
    String CLOUD_SAMPLES_DATA = "cloud-samples-data";

    // By default, the table should have c-twitter schema because it is lexicographically last.
    // a-twitter schema (username, tweet, timestamp, likes)
    // b-twitter schema (username, tweet, timestamp)
    // c-twitter schema (username, tweet)
    String SOURCE_URI =
        "gs://"
            + CLOUD_SAMPLES_DATA
            + "/bigquery/federated-formats-reference-file-schema/*.parquet";

    // Because referenceFileSchemaUri is set as a-twitter, the table will have a-twitter schema
    String referenceFileSchema =
        "gs://"
            + CLOUD_SAMPLES_DATA
            + "/bigquery/federated-formats-reference-file-schema/a-twitter.parquet";

    ExternalTableDefinition externalTableDefinition =
        ExternalTableDefinition.newBuilder(SOURCE_URI, FormatOptions.parquet())
            .setReferenceFileSchemaUri(referenceFileSchema)
            .build();
    TableInfo tableInfo = TableInfo.of(tableId, externalTableDefinition);
    Table createdTable = bigquery.create(tableInfo);
    Table generatedTable = bigquery.getTable(createdTable.getTableId());
    assertEquals(expectedSchema, generatedTable.getDefinition().getSchema());
    // clean up after test to avoid conflict with other tests
    assertTrue(bigquery.delete(tableId));
  }

  @Test
  void testCloneTableCopyJob() throws InterruptedException {
    String sourceTableName = generateRandomName("test_copy_job_base_table");
    String ddlTableName = TABLE_ID_SIMPLE.getTable();
    String cloneTableName = generateRandomName("test_clone_table");
    // Create source table with some data in it
    String ddlQuery =
        String.format(
            "CREATE OR REPLACE TABLE %s ("
                + "TimestampField TIMESTAMP OPTIONS(description='TimestampDescription'), "
                + "StringField STRING OPTIONS(description='StringDescription'), "
                + "BooleanField BOOLEAN OPTIONS(description='BooleanDescription') "
                + ") AS SELECT * FROM %s",
            sourceTableName, ddlTableName);
    QueryJobConfiguration ddlConfig =
        QueryJobConfiguration.newBuilder(ddlQuery).setDefaultDataset(DatasetId.of(DATASET)).build();
    TableId sourceTableId = TableId.of(DATASET, sourceTableName);
    TableResult result = bigquery.query(ddlConfig);
    assertNotNull(result.getJobId());
    assertEquals(SIMPLE_TABLE_SCHEMA, result.getSchema());
    Table remoteTable = bigquery.getTable(DATASET, sourceTableName);
    assertNotNull(remoteTable);

    // Create clone table using source table as the base table
    TableId cloneTableId = TableId.of(DATASET, cloneTableName);
    CopyJobConfiguration cloneConfiguration =
        CopyJobConfiguration.newBuilder(cloneTableId, sourceTableId)
            .setOperationType("CLONE")
            .build();
    Job createdJob = bigquery.create(JobInfo.of(cloneConfiguration));
    CopyJobConfiguration createdConfiguration = createdJob.getConfiguration();
    assertNotNull(createdConfiguration.getSourceTables());
    assertNotNull(createdConfiguration.getOperationType());
    assertNotNull(createdConfiguration.getDestinationTable());
    Job completedJob = createdJob.waitFor();
    assertNull(completedJob.getStatus().getError());

    Table cloneTable = bigquery.getTable(DATASET, cloneTableName);
    assertNotNull(cloneTable);
    assertEquals(cloneTableId.getDataset(), cloneTable.getTableId().getDataset());
    assertEquals(cloneTableName, cloneTable.getTableId().getTable());
    assertEquals(TableDefinition.Type.TABLE, cloneTable.getDefinition().getType());
    assertTrue(cloneTable.getDefinition() instanceof StandardTableDefinition);
    assertEquals(SIMPLE_TABLE_SCHEMA, cloneTable.getDefinition().getSchema());
    assertTrue(cloneTable.getCloneDefinition() instanceof CloneDefinition);
    assertEquals(sourceTableName, cloneTable.getCloneDefinition().getBaseTableId().getTable());
    assertNotNull(cloneTable.getCloneDefinition().getCloneTime());

    // Clean up
    assertTrue(remoteTable.delete());
    assertTrue(cloneTable.delete());
  }

  @Test
  void testHivePartitioningOptionsFieldsFieldExistence() throws InterruptedException {
    String tableName = "hive_partitioned_external_table";

    // Create data on GCS
    String sourceDirectory = "bigquery/hive-partitioning-table/example";
    BlobInfo blobInfo = BlobInfo.newBuilder(BUCKET, sourceDirectory + "/key=foo/data.json").build();
    assertNotNull(
        storage.create(blobInfo, "{\"name\":\"bar\"}".getBytes(StandardCharsets.UTF_8)),
        "Failed to upload JSON to GCS");
    String sourceUri = "gs://" + BUCKET + "/" + sourceDirectory + "/*";
    String sourceUriPrefix = "gs://" + BUCKET + "/" + sourceDirectory + "/";

    // Create the external table
    HivePartitioningOptions hivePartitioningOptions =
        HivePartitioningOptions.newBuilder()
            .setMode("AUTO")
            .setRequirePartitionFilter(true)
            .setSourceUriPrefix(sourceUriPrefix)
            .build();

    TableId tableId = TableId.of(DATASET, tableName);
    ExternalTableDefinition customTable =
        ExternalTableDefinition.newBuilder(sourceUri, FormatOptions.json())
            .setAutodetect(true)
            .setHivePartitioningOptions(hivePartitioningOptions)
            .build();
    bigquery.create(TableInfo.of(tableId, customTable));

    // Validate the existence of the field HivePartitioningOptions.fields
    Table table = bigquery.getTable(tableId);
    assertThat(table).isNotNull();
    HivePartitioningOptions options =
        ((ExternalTableDefinition) table.getDefinition()).getHivePartitioningOptions();
    List<String> fields = options.getFields();
    assertThat(fields).isNotNull();
    assertThat(fields).hasSize(1);
    assertThat(fields).contains("key");

    // Clean up
    assertTrue(table.delete());
    assertTrue(storage.delete(blobInfo.getBlobId()));
  }

  @Test
  void testPrimaryKey() {
    String tableName = "test_primary_key";
    TableId tableId = TableId.of(DATASET, tableName);
    PrimaryKey primaryKey = PrimaryKey.newBuilder().setColumns(Arrays.asList("ID")).build();
    TableConstraints tableConstraintsPk =
        TableConstraints.newBuilder().setPrimaryKey(primaryKey).build();

    try {
      StandardTableDefinition tableDefinition =
          StandardTableDefinition.newBuilder()
              .setSchema(CONSTRAINTS_TABLE_SCHEMA)
              .setTableConstraints(tableConstraintsPk)
              .build();
      Table createdTable = bigquery.create(TableInfo.of(tableId, tableDefinition));
      assertNotNull(createdTable);
      Table remoteTable = bigquery.getTable(DATASET, tableName);
      assertEquals(
          tableConstraintsPk,
          remoteTable.<StandardTableDefinition>getDefinition().getTableConstraints());
    } finally {
      bigquery.delete(tableId);
    }
  }

  @Test
  void testPrimaryKeyUpdate() {
    String tableName = "test_primary_key_update";
    TableId tableId = TableId.of(DATASET, tableName);
    PrimaryKey primaryKey =
        PrimaryKey.newBuilder().setColumns(Arrays.asList("FirstName", "LastName")).build();
    TableConstraints tableConstraintsPk =
        TableConstraints.newBuilder().setPrimaryKey(primaryKey).build();

    try {
      StandardTableDefinition tableDefinition =
          StandardTableDefinition.newBuilder().setSchema(CONSTRAINTS_TABLE_SCHEMA).build();
      Table createdTable = bigquery.create(TableInfo.of(tableId, tableDefinition));
      assertNotNull(createdTable);
      Table remoteTable = bigquery.getTable(DATASET, tableName);
      assertNull(remoteTable.<StandardTableDefinition>getDefinition().getTableConstraints());

      Table updatedTable =
          remoteTable.toBuilder().setTableConstraints(tableConstraintsPk).build().update();
      assertNotNull(updatedTable);
      Table remoteUpdatedTable = bigquery.getTable(DATASET, tableName);
      assertEquals(
          tableConstraintsPk,
          remoteUpdatedTable.<StandardTableDefinition>getDefinition().getTableConstraints());
    } finally {
      bigquery.delete(tableId);
    }
  }

  @Test
  void testForeignKeys() {
    String tableNamePk = "test_foreign_key";
    String tableNameFk = "test_foreign_key2";
    // TableIds referenced by foreign keys need project id to be specified
    TableId tableIdPk = TableId.of(PROJECT_ID, DATASET, tableNamePk);
    TableId tableIdFk = TableId.of(DATASET, tableNameFk);
    ColumnReference columnReference =
        ColumnReference.newBuilder().setReferencingColumn("ID").setReferencedColumn("ID").build();

    PrimaryKey primaryKey =
        PrimaryKey.newBuilder().setColumns(Collections.singletonList("ID")).build();
    TableConstraints tableConstraintsPk =
        TableConstraints.newBuilder().setPrimaryKey(primaryKey).build();

    ForeignKey foreignKey =
        ForeignKey.newBuilder()
            .setName("foreign_key")
            .setReferencedTable(tableIdPk)
            .setColumnReferences(Collections.singletonList(columnReference))
            .build();
    TableConstraints tableConstraintsFk =
        TableConstraints.newBuilder().setForeignKeys(Collections.singletonList(foreignKey)).build();

    try {
      StandardTableDefinition tableDefinitionPk =
          StandardTableDefinition.newBuilder()
              .setSchema(CONSTRAINTS_TABLE_SCHEMA)
              .setTableConstraints(tableConstraintsPk)
              .build();
      Table createdTablePk = bigquery.create(TableInfo.of(tableIdPk, tableDefinitionPk));
      assertNotNull(createdTablePk);

      StandardTableDefinition tableDefinitionFk =
          StandardTableDefinition.newBuilder()
              .setSchema(CONSTRAINTS_TABLE_SCHEMA)
              .setTableConstraints(tableConstraintsFk)
              .build();
      Table createdTableFk = bigquery.create(TableInfo.of(tableIdFk, tableDefinitionFk));
      assertNotNull(createdTableFk);
      Table remoteTable = bigquery.getTable(DATASET, tableNameFk);
      assertEquals(
          tableConstraintsFk,
          remoteTable.<StandardTableDefinition>getDefinition().getTableConstraints());
    } finally {
      bigquery.delete(tableIdPk);
      bigquery.delete(tableIdFk);
    }
  }

  @Test
  void testForeignKeysUpdate() {
    String tableNameFk = "test_foreign_key";
    String tableNamePk1 = "test_foreign_key2";
    String tableNamePk2 = "test_foreign_key3";
    TableId tableIdFk = TableId.of(DATASET, tableNameFk);
    // TableIds referenced by foreign keys need project id to be specified
    TableId tableIdPk1 = TableId.of(PROJECT_ID, DATASET, tableNamePk1);
    TableId tableIdPk2 = TableId.of(PROJECT_ID, DATASET, tableNamePk2);

    ArrayList<ForeignKey> foreignKeys = new ArrayList<>();

    // set up ID in tableFk as a foreign key to tablePk1
    ColumnReference columnReferencePk1 =
        ColumnReference.newBuilder().setReferencingColumn("ID").setReferencedColumn("ID").build();
    PrimaryKey primaryKey1 =
        PrimaryKey.newBuilder().setColumns(Collections.singletonList("ID")).build();
    TableConstraints tableConstraintsPk1 =
        TableConstraints.newBuilder().setPrimaryKey(primaryKey1).build();

    ForeignKey foreignKey1 =
        ForeignKey.newBuilder()
            .setName("foreign_key1")
            .setReferencedTable(tableIdPk1)
            .setColumnReferences(Collections.singletonList(columnReferencePk1))
            .build();
    foreignKeys.add(foreignKey1);

    // set up First and last names in tableFk as foreign keys to TablePk2
    ArrayList<ColumnReference> columnReferencesPk2 = new ArrayList<>();
    columnReferencesPk2.add(
        ColumnReference.newBuilder()
            .setReferencingColumn("FirstName")
            .setReferencedColumn("FirstName")
            .build());
    columnReferencesPk2.add(
        ColumnReference.newBuilder()
            .setReferencingColumn("LastName")
            .setReferencedColumn("LastName")
            .build());

    ArrayList<String> primaryKey2Columns = new ArrayList<>();
    primaryKey2Columns.add("FirstName");
    primaryKey2Columns.add("LastName");

    PrimaryKey primaryKey2 = PrimaryKey.newBuilder().setColumns(primaryKey2Columns).build();
    TableConstraints tableConstraintsPk2 =
        TableConstraints.newBuilder().setPrimaryKey(primaryKey2).build();
    ForeignKey foreignKey2 =
        ForeignKey.newBuilder()
            .setName("foreign_key2")
            .setReferencedTable(tableIdPk2)
            .setColumnReferences(columnReferencesPk2)
            .build();
    foreignKeys.add(foreignKey2);
    TableConstraints tableConstraintsFk =
        TableConstraints.newBuilder().setForeignKeys(foreignKeys).build();

    try {
      StandardTableDefinition tableDefinitionFk =
          StandardTableDefinition.newBuilder().setSchema(CONSTRAINTS_TABLE_SCHEMA).build();
      Table createdTableFk = bigquery.create(TableInfo.of(tableIdFk, tableDefinitionFk));
      assertNotNull(createdTableFk);

      StandardTableDefinition tableDefinitionPk1 =
          StandardTableDefinition.newBuilder()
              .setSchema(CONSTRAINTS_TABLE_SCHEMA)
              .setTableConstraints(tableConstraintsPk1)
              .build();
      Table createdTablePk1 = bigquery.create(TableInfo.of(tableIdPk1, tableDefinitionPk1));
      assertNotNull(createdTablePk1);

      StandardTableDefinition tableDefinitionPk2 =
          StandardTableDefinition.newBuilder()
              .setSchema(CONSTRAINTS_TABLE_SCHEMA)
              .setTableConstraints(tableConstraintsPk2)
              .build();
      Table createdTablePk2 = bigquery.create(TableInfo.of(tableIdPk2, tableDefinitionPk2));
      assertNotNull(createdTablePk2);

      Table remoteTable = bigquery.getTable(DATASET, tableNameFk);
      assertNull(remoteTable.<StandardTableDefinition>getDefinition().getTableConstraints());

      Table updatedTable =
          remoteTable.toBuilder().setTableConstraints(tableConstraintsFk).build().update();

      assertNotNull(updatedTable);
      Table remoteUpdatedTable = bigquery.getTable(DATASET, tableNameFk);
      assertEquals(
          tableConstraintsFk,
          remoteUpdatedTable.<StandardTableDefinition>getDefinition().getTableConstraints());
    } finally {
      bigquery.delete(tableIdFk);
      bigquery.delete(tableIdPk1);
      bigquery.delete(tableIdPk2);
    }
  }

  @Test
  void testAlreadyExistJobExceptionHandling() throws InterruptedException {
    String query =
        "SELECT TimestampField, StringField, BooleanField FROM "
            + DATASET
            + "."
            + TABLE_ID.getTable();
    JobId jobId = JobId.newBuilder().setRandomJob().build();

    JobConfiguration queryJobConfiguration = QueryJobConfiguration.newBuilder(query).build();
    // Creating the job with the explicit jobID
    bigquery.create(JobInfo.of(jobId, queryJobConfiguration));
    // Calling the query method with the job that has already been created.
    // This should throw ALREADY_EXISTS error without the exception handling added
    // or if the job is older than 24 hours.
    try {
      bigquery.query(QueryJobConfiguration.newBuilder(query).build(), jobId);
      // Test succeeds if Exception is not thrown and code flow reaches this statement.
      assertTrue(true);
    } catch (BigQueryException ex) {
      // test fails if an exception is thrown
      if (ex.getCause() != null && ex.getCause().getMessage().contains("Already Exists: Job")) {
        fail("Already exists error should not be thrown");
      }
    }
  }

  @Test
  void testStatelessQueries() throws InterruptedException {
    // Create local BigQuery to not contaminate global test parameters.
    RemoteBigQueryHelper bigqueryHelper = RemoteBigQueryHelper.create();
    BigQuery bigQuery = bigqueryHelper.getOptions().getService();

    // Stateless query should have no job id.
    bigQuery.getOptions().setDefaultJobCreationMode(JobCreationMode.JOB_CREATION_OPTIONAL);
    TableResult tableResult = executeSimpleQuery(bigQuery);
    // Use XOR: We accept EITHER a QueryId (fast path) OR a JobId (slow fallback), but not both.
    // Ideally Stateless query will return queryId but in some cases it would return jobId instead
    // of queryId based on the query complexity or other factors (job timeout configs).
    assertTrue(
        (tableResult.getJobId() != null) ^ (tableResult.getQueryId() != null),
        "Exactly one of jobId or queryId should be non-null");

    bigQuery.getOptions().setDefaultJobCreationMode(JobCreationMode.JOB_CREATION_REQUIRED);
    tableResult = executeSimpleQuery(bigQuery);
    assertNotNull(tableResult.getQueryId());
    assertNotNull(tableResult.getJobId());

    bigQuery.getOptions().setDefaultJobCreationMode(JobCreationMode.JOB_CREATION_MODE_UNSPECIFIED);
    tableResult = executeSimpleQuery(bigQuery);
    assertNotNull(tableResult.getQueryId());
    assertNotNull(tableResult.getJobId());
  }

  private TableResult executeSimpleQuery(BigQuery bigQuery) throws InterruptedException {
    String query = "SELECT CURRENT_TIMESTAMP() as ts";
    QueryJobConfiguration config = QueryJobConfiguration.newBuilder(query).build();
    return bigQuery.query(config);
  }

  @Test
  void testTableResultJobIdAndQueryId() throws InterruptedException {
    // For stateless queries, jobId and queryId are populated based on the following criteria:
    // 1. For stateless queries, then queryId is populated.
    // 2. For queries that fails the requirements to be stateless, then jobId is populated and
    // queryId is not.
    // 3. For explicitly created jobs, then jobId is populated and queryId is not populated.
    // 4. If QueryJobConfiguration explicitly sets Job Creation Mode to Required.

    // Test scenario 1.
    // Create local BigQuery for test scenario 1 to not contaminate global test parameters.
    RemoteBigQueryHelper bigqueryHelper = RemoteBigQueryHelper.create();
    BigQuery bigQuery = bigqueryHelper.getOptions().getService();
    // Allow queries to be stateless.
    bigQuery.getOptions().setDefaultJobCreationMode(JobCreationMode.JOB_CREATION_OPTIONAL);
    String query = "SELECT 1 as one";
    QueryJobConfiguration configStateless = QueryJobConfiguration.newBuilder(query).build();
    TableResult result = bigQuery.query(configStateless);
    // This should trigger a stateless query due to the query simplicity. However, BQ's engine
    // may configure this to be a job due a variety of factors. The QueryID is autopopulated and
    // may also return a JobId if changed to a job. For the query above, the Job Creation Reason
    // would always be `OTHER` as it is not request, a large result, or due to a timeout.
    assertNotNull(result.getQueryId());
    if (result.getJobCreationReason() != null) {
      assertNotNull(result.getJobId());
      assertEquals(result.getQueryId(), result.getJobId().getJob());
      assertEquals(JobCreationReason.Code.OTHER, result.getJobCreationReason().getCode());
    }

    // Test scenario 2 by failing stateless check by setting priority.
    QueryJobConfiguration configQueryWithJob =
        QueryJobConfiguration.newBuilder(query).setPriority(Priority.INTERACTIVE).build();
    result = bigQuery.query(configQueryWithJob);
    assertNotNull(result.getJobId());
    assertNull(result.getQueryId());

    // Test scenario 3.
    QueryJobConfiguration configWithJob = QueryJobConfiguration.newBuilder(query).build();
    Job job = bigQuery.create(JobInfo.of(JobId.of(), configWithJob));
    result = job.getQueryResults();
    assertNotNull(result.getJobId());
    assertNull(result.getQueryId());

    // Test scenario 4.
    configWithJob =
        QueryJobConfiguration.newBuilder(query)
            .setJobCreationMode(JobCreationMode.JOB_CREATION_REQUIRED)
            .build();
    result = bigQuery.query(configWithJob);
    assertNotNull(result.getJobId());
    assertNotNull(result.getQueryId());
  }

  @Test
  void testStatelessQueriesWithLocation() throws Exception {
    // This test validates BigQueryOption location is used for stateless query by verifying that the
    // stateless query fails when the BigQueryOption location does not match the dataset location.
    String location = "EU";
    String wrongLocation = "US";

    BigQuery bigQuery =
        globalBigQuery.getOptions().toBuilder().setLocation(location).build().getService();

    String datasetName = "locationset_" + UUID.randomUUID().toString().replace("-", "_");
    Dataset dataset =
        bigQuery.create(DatasetInfo.newBuilder(datasetName).setLocation(location).build());
    try {
      TableId tableId = TableId.of(dataset.getDatasetId().getDataset(), "sometable");
      Schema schema = Schema.of(Field.of("name", LegacySQLTypeName.STRING));
      TableDefinition tableDef = StandardTableDefinition.of(schema);
      Table table = bigQuery.create(TableInfo.newBuilder(tableId, tableDef).build());

      String query =
          String.format(
              "SELECT * FROM `%s.%s.%s`",
              table.getTableId().getProject(),
              table.getTableId().getDataset(),
              table.getTableId().getTable());

      // Test stateless query when BigQueryOption location matches dataset location.
      bigQuery.getOptions().setDefaultJobCreationMode(JobCreationMode.JOB_CREATION_OPTIONAL);
      TableResult tb = bigQuery.query(QueryJobConfiguration.of(query));
      assertNull(tb.getJobId());

      // Test stateless query when BigQueryOption location does not match dataset location.
      assertThrows(
          BigQueryException.class,
          () -> {
            BigQuery bigQueryWrongLocation =
                globalBigQuery.getOptions().toBuilder()
                    .setLocation(wrongLocation)
                    .build()
                    .getService();
            bigQueryWrongLocation
                .getOptions()
                .setDefaultJobCreationMode(JobCreationMode.JOB_CREATION_OPTIONAL);
            bigQueryWrongLocation.query(QueryJobConfiguration.of(query));
          },
          "querying a table with wrong location shouldn't work");
    } finally {
      RemoteBigQueryHelper.forceDelete(bigQuery, datasetName);
    }
  }

  @Test
  void testQueryWithTimeout() throws InterruptedException {
    // Validate that queryWithTimeout returns either TableResult or Job object

    RemoteBigQueryHelper bigqueryHelper = RemoteBigQueryHelper.create();
    BigQuery bigQuery = bigqueryHelper.getOptions().getService();
    bigQuery.getOptions().setDefaultJobCreationMode(JobCreationMode.JOB_CREATION_OPTIONAL);
    String largeQuery =
        "SELECT * FROM UNNEST(GENERATE_ARRAY(1, 20000)) CROSS JOIN UNNEST(GENERATE_ARRAY(1,"
            + " 20000))";
    String query = "SELECT 1 as one";
    // Test scenario 1.
    // Stateless query returns TableResult
    QueryJobConfiguration config = QueryJobConfiguration.newBuilder(query).build();
    Object result = bigQuery.queryWithTimeout(config, null, null);
    assertInstanceOf(TableResult.class, result);
    // This should trigger a stateless query due to the query simplicity. However, BQ's engine
    // may configure this to be a job due a variety of factors. The QueryID is autopopulated and
    // may also return a JobId if changed to a Job. For the query above, the Job Creation Reason
    // would always be `OTHER` as it is not request, a large result, or due to a timeout.
    TableResult tableResult = (TableResult) result;
    assertNotNull(tableResult.getQueryId());
    if (tableResult.getJobCreationReason() != null) {
      assertNotNull(tableResult.getJobId());
      assertEquals(tableResult.getQueryId(), tableResult.getJobId().getJob());
      assertEquals(JobCreationReason.Code.OTHER, tableResult.getJobCreationReason().getCode());
    }

    // Stateful query returns Job
    // Test scenario 2 to ensure job is created if Query is long running.
    // Explicitly disable cache to ensure it is long-running query;
    config = QueryJobConfiguration.newBuilder(largeQuery).setUseQueryCache(false).build();
    long millis = System.currentTimeMillis();
    result = bigQuery.queryWithTimeout(config, null, 1000L);
    millis = System.currentTimeMillis() - millis;
    assertTrue(result instanceof Job);
    // Cancel the job as we don't need results.
    ((Job) result).cancel();
    // Allow 2 seconds of timeout value to account for random delays
    assertTrue(millis < 1_000_000 * 2);

    // Test scenario 3 to ensure TableResult is returned with JobId if JobCreationMode is REQUIRED
    config =
        QueryJobConfiguration.newBuilder(query)
            .setJobCreationMode(JobCreationMode.JOB_CREATION_REQUIRED)
            .build();
    result = bigQuery.queryWithTimeout(config, null, null);
    assertTrue(result instanceof TableResult);
    assertNotNull(((TableResult) result).getJobId());

    // Stateful query returns Job
    // Test scenario 4 to ensure job is created if Query is long running.
    // Explicitly disable cache to ensure it is long-running query;
    config =
        QueryJobConfiguration.newBuilder(largeQuery)
            .setJobCreationMode(JobCreationMode.JOB_CREATION_REQUIRED)
            .setUseQueryCache(false)
            .build();
    millis = System.currentTimeMillis();
    result = bigQuery.queryWithTimeout(config, null, 1000L);
    millis = System.currentTimeMillis() - millis;
    assertTrue(result instanceof Job);
    // Cancel the job as we don't need results.
    ((Job) result).cancel();
    // Allow 2 seconds of timeout value to account for random delays
    assertTrue(millis < 1_000_000 * 2);
  }

  @Test
  void testQueryResultsFormatArrow() throws InterruptedException {
    String query = "SELECT 1 as id, 'hello' as name, TIMESTAMP('2026-08-10T12:00:00Z') as ts";
    QueryJobConfiguration config =
        QueryJobConfiguration.newBuilder(query)
            .setQueryResultsFormat(QueryResultsFormat.ARROW)
            .setJobCreationMode(JobCreationMode.JOB_CREATION_OPTIONAL)
            .build();
    try (ArrowQueryResult result = bigquery.queryArrow(config)) {
      assertNotNull(result);
      int batchCount = 0;
      long totalRows = 0;
      for (VectorSchemaRoot root : result) {
        batchCount++;
        totalRows += root.getRowCount();
        assertEquals(1, root.getRowCount());
      }
      assertEquals(1, batchCount);
      assertEquals(1, totalRows);
    }
  }

  @Test
  void testQueryResultsFormatArrowMultiPage() throws InterruptedException {
    // Under fast-query execution, the initial REST response defaults to a 10 MB payload limit.
    // Setting maxResults limits the initial page to 5,000 rows, forcing the remaining 10,000 rows
    // to stream across multiple batches via the BigQuery Storage Read API.
    String query = "SELECT x FROM UNNEST(GENERATE_ARRAY(1, 15000)) AS x";
    QueryJobConfiguration config =
        QueryJobConfiguration.newBuilder(query)
            .setQueryResultsFormat(QueryResultsFormat.ARROW)
            .setJobCreationMode(JobCreationMode.JOB_CREATION_OPTIONAL)
            .setMaxResults(5000L)
            .build();
    try (ArrowQueryResult result = bigquery.queryArrow(config)) {
      assertNotNull(result);
      int batchCount = 0;
      long totalRows = 0;
      for (VectorSchemaRoot root : result) {
        batchCount++;
        totalRows += root.getRowCount();
      }
      assertTrue(batchCount > 1);
      assertEquals(15000, totalRows);
    }
  }

  @Test
  void testQueryRowBasedWithArrowFormat() throws InterruptedException {
    String query = "SELECT 1 as id, 'hello' as name, TIMESTAMP('2026-08-10T12:00:00Z') as ts";
    QueryJobConfiguration config =
        QueryJobConfiguration.newBuilder(query)
            .setQueryResultsFormat(QueryResultsFormat.ARROW)
            .setJobCreationMode(JobCreationMode.JOB_CREATION_OPTIONAL)
            .build();
    TableResult result = bigquery.query(config);
    assertNotNull(result);
    assertEquals(1, result.getTotalRows());
    List<FieldValueList> rows = ImmutableList.copyOf(result.iterateAll());
    assertEquals(1, rows.size());
    FieldValueList row = rows.get(0);
    assertEquals(1L, row.get("id").getLongValue());
    assertEquals("hello", row.get("name").getStringValue());
    assertEquals(1786363200000000L, row.get("ts").getTimestampValue());
  }

  @Test
  void testQueryRowBasedWithArrowFormatMultiPage() throws InterruptedException {
    // Under fast-query execution, the initial REST response defaults to a 10 MB payload limit.
    // Setting maxResults limits the initial page to 5,000 rows, forcing the remaining 10,000 rows
    // to stream across multiple pages via tabledata.list with Arrow format.
    String query = "SELECT x FROM UNNEST(GENERATE_ARRAY(1, 15000)) AS x";
    QueryJobConfiguration config =
        QueryJobConfiguration.newBuilder(query)
            .setQueryResultsFormat(QueryResultsFormat.ARROW)
            .setJobCreationMode(JobCreationMode.JOB_CREATION_OPTIONAL)
            .setMaxResults(5000L)
            .build();
    TableResult result = bigquery.query(config);
    assertNotNull(result);
    assertEquals(15000, result.getTotalRows());

    int pageCount = 0;
    long count = 0;
    TableResult currentPage = result;
    while (currentPage != null) {
      pageCount++;
      for (FieldValueList row : currentPage.getValues()) {
        count++;
        assertEquals(count, row.get("x").getLongValue());
      }
      currentPage = currentPage.hasNextPage() ? currentPage.getNextPage() : null;
    }
    assertTrue(pageCount > 1);
    assertEquals(15000, count);
  }

  @Test
  void testQueryResultsFormatArrowFallback() throws InterruptedException {
    String query = "SELECT 1 as id, 'fallback' as name, TIMESTAMP('2026-08-10T12:00:00Z') as ts";
    QueryJobConfiguration config =
        QueryJobConfiguration.newBuilder(query)
            .setQueryResultsFormat(QueryResultsFormat.ARROW)
            .build();
    JobId customJobId =
        JobId.of("arrow_it_fallback_" + UUID.randomUUID().toString().replace("-", "_"));
    try (ArrowQueryResult result = bigquery.queryArrow(config, customJobId)) {
      assertNotNull(result);
      assertNotNull(result.getArrowSchema());
      assertNotNull(result.getJobId());
      assertEquals(customJobId.getJob(), result.getJobId().getJob());
      int batchCount = 0;
      long totalRows = 0;
      for (VectorSchemaRoot root : result) {
        batchCount++;
        totalRows += root.getRowCount();
        assertEquals(1, root.getRowCount());
      }
      assertEquals(1, batchCount);
      assertEquals(1, totalRows);
    }
  }

  @Test
  void testQueryRowBasedWithArrowFormatFallback() throws InterruptedException {
    String query = "SELECT 1 as id, 'fallback' as name, TIMESTAMP('2026-08-10T12:00:00Z') as ts";
    QueryJobConfiguration config =
        QueryJobConfiguration.newBuilder(query)
            .setQueryResultsFormat(QueryResultsFormat.ARROW)
            .build();
    JobId customJobId =
        JobId.of("row_it_fallback_" + UUID.randomUUID().toString().replace("-", "_"));
    TableResult result = bigquery.query(config, customJobId);
    assertNotNull(result);
    assertNotNull(result.getJobId());
    assertEquals(customJobId.getJob(), result.getJobId().getJob());
    assertEquals(1, result.getTotalRows());
    List<FieldValueList> rows = ImmutableList.copyOf(result.iterateAll());
    assertEquals(1, rows.size());
    FieldValueList row = rows.get(0);
    assertEquals(1L, row.get("id").getLongValue());
    assertEquals("fallback", row.get("name").getStringValue());
    assertEquals(1786363200000000L, row.get("ts").getTimestampValue());
  }

  @Test
  void testQueryResultsFormatArrowFallbackMultiPage() throws InterruptedException {
    String query = "SELECT x FROM UNNEST(GENERATE_ARRAY(1, 15000)) AS x";
    QueryJobConfiguration config =
        QueryJobConfiguration.newBuilder(query)
            .setQueryResultsFormat(QueryResultsFormat.ARROW)
            .setMaxResults(5000L)
            .build();
    JobId customJobId =
        JobId.of("arrow_it_fallback_mp_" + UUID.randomUUID().toString().replace("-", "_"));
    try (ArrowQueryResult result = bigquery.queryArrow(config, customJobId)) {
      assertNotNull(result);
      assertNotNull(result.getJobId());
      assertEquals(customJobId.getJob(), result.getJobId().getJob());
      int batchCount = 0;
      long totalRows = 0;
      for (VectorSchemaRoot root : result) {
        batchCount++;
        totalRows += root.getRowCount();
      }
      assertTrue(batchCount > 1);
      assertEquals(15000, totalRows);
    }
  }

  @Test
  void testQueryRowBasedWithArrowFormatFallbackMultiPage() throws InterruptedException {
    String query = "SELECT x FROM UNNEST(GENERATE_ARRAY(1, 15000)) AS x";
    QueryJobConfiguration config =
        QueryJobConfiguration.newBuilder(query)
            .setQueryResultsFormat(QueryResultsFormat.ARROW)
            .setMaxResults(5000L)
            .build();
    JobId customJobId =
        JobId.of("row_it_fallback_mp_" + UUID.randomUUID().toString().replace("-", "_"));
    TableResult result = bigquery.query(config, customJobId);
    assertNotNull(result);
    assertNotNull(result.getJobId());
    assertEquals(customJobId.getJob(), result.getJobId().getJob());
    assertEquals(15000, result.getTotalRows());

    int pageCount = 0;
    long count = 0;
    TableResult currentPage = result;
    while (currentPage != null) {
      pageCount++;
      for (FieldValueList row : currentPage.getValues()) {
        count++;
        assertEquals(count, row.get("x").getLongValue());
      }
      currentPage = currentPage.hasNextPage() ? currentPage.getNextPage() : null;
    }
    assertTrue(pageCount > 1);
    assertEquals(15000, count);
  }

  @Test
  void testUniverseDomainWithInvalidUniverseDomain() {
    RemoteBigQueryHelper bigqueryHelper = RemoteBigQueryHelper.create();
    BigQueryOptions bigQueryOptions =
        bigqueryHelper.getOptions().toBuilder()
            .setCredentials(loadCredentials(FAKE_JSON_CRED_WITH_GOOGLE_DOMAIN))
            .setUniverseDomain("invalid.domain")
            .build();
    BigQuery bigQuery = bigQueryOptions.getService();

    BigQueryException exception =
        assertThrows(
            BigQueryException.class,
            () -> bigQuery.listDatasets("bigquery-public-data"),
            "RPCs to invalid universe domain should fail");
    assertEquals(HTTP_UNAUTHORIZED, exception.getCode());
    assertNotNull(exception.getMessage());
    assertTrue(
        exception
            .getMessage()
            .contains("does not match the universe domain found in the credentials"));
  }

  @Test
  void testInvalidUniverseDomainWithMismatchCredentials() {
    RemoteBigQueryHelper bigqueryHelper = RemoteBigQueryHelper.create();
    BigQueryOptions bigQueryOptions =
        bigqueryHelper.getOptions().toBuilder()
            .setCredentials(loadCredentials(FAKE_JSON_CRED_WITH_INVALID_DOMAIN))
            .build();
    BigQuery bigQuery = bigQueryOptions.getService();

    BigQueryException exception =
        assertThrows(
            BigQueryException.class,
            () -> bigQuery.listDatasets("bigquery-public-data"),
            "RPCs to invalid universe domain should fail");
    assertEquals(HTTP_UNAUTHORIZED, exception.getCode());
    assertNotNull(exception.getMessage());
    assertTrue(
        exception
            .getMessage()
            .contains("does not match the universe domain found in the credentials"));
  }

  @Test
  void testUniverseDomainWithMatchingDomain() {
    // Test a valid domain using the default credentials and Google default universe domain.
    BigQueryOptions bigQueryOptions =
        globalBigQuery.getOptions().toBuilder().setUniverseDomain("googleapis.com").build();
    BigQuery bigQuery = bigQueryOptions.getService();

    // Verify that all is well by listing a dataset.
    Page<Dataset> datasets = bigQuery.listDatasets("bigquery-public-data");
    Iterator<Dataset> iterator = datasets.iterateAll().iterator();
    Set<String> datasetNames = new HashSet<>();
    Map<String, String> datasetLocation = new HashMap<>();
    while (iterator.hasNext()) {
      Dataset dataset = iterator.next();
      String name = dataset.getDatasetId().getDataset();
      datasetNames.add(name);
      datasetLocation.put(name, dataset.getLocation());
    }
    for (String type : PUBLIC_DATASETS) {
      assertTrue(datasetNames.contains(type));
      assertEquals(PUBLIC_DATASETS_LOCATION.get(type), datasetLocation.get(type));
    }
  }

  @Test
  void testExternalTableMetadataCachingNotEnable() throws InterruptedException {
    String tableName = generateRandomName("test_metadata_cache_not_enable");
    TableId tableId = TableId.of(DATASET, tableName);
    ExternalTableDefinition externalTableDefinition =
        ExternalTableDefinition.of(
            "gs://" + BUCKET + "/" + JSON_LOAD_FILE, TABLE_SCHEMA, FormatOptions.json());
    TableInfo tableInfo = TableInfo.of(tableId, externalTableDefinition);
    Table createdTable = bigquery.create(tableInfo);
    assertNotNull(createdTable);
    assertEquals(DATASET, createdTable.getTableId().getDataset());
    assertEquals(tableName, createdTable.getTableId().getTable());
    Table remoteTable = bigquery.getTable(DATASET, tableName);
    assertNotNull(remoteTable);
    assertTrue(remoteTable.getDefinition() instanceof ExternalTableDefinition);
    assertEquals(createdTable.getTableId(), remoteTable.getTableId());
    assertEquals(TABLE_SCHEMA, remoteTable.getDefinition().getSchema());

    String query = String.format("SELECT * FROM  %s.%s", DATASET, tableName);
    QueryJobConfiguration config = QueryJobConfiguration.newBuilder(query).build();

    Job remoteJob = bigquery.create(JobInfo.of(config));
    remoteJob = remoteJob.waitFor();
    assertNull(remoteJob.getStatus().getError());

    Job queryJob = bigquery.getJob(remoteJob.getJobId());
    JobStatistics.QueryStatistics statistics = queryJob.getStatistics();
    assertNotNull(statistics);
    assertNotNull(statistics.getMetadataCacheStats());
    assertThat(statistics.getMetadataCacheStats().getTableMetadataCacheUsage().size()).isEqualTo(1);
    assertThat(
            statistics
                .getMetadataCacheStats()
                .getTableMetadataCacheUsage()
                .get(0)
                .getUnusedReason())
        .isEqualTo(UnusedReason.METADATA_CACHING_NOT_ENABLED);

    assertTrue(remoteTable.delete());
  }

  @Test
  void testExternalMetadataCacheModeFailForNonBiglake() {
    // Validate that MetadataCacheMode is passed to the backend.
    // TODO: Enhance this test after BigLake testing infrastructure is inplace.
    String tableName = generateRandomName("test_metadata_cache_mode_fail_for_non_biglake");
    TableId tableId = TableId.of(DATASET, tableName);
    ExternalTableDefinition externalTableDefinition =
        ExternalTableDefinition.newBuilder(
                "gs://" + BUCKET + "/" + JSON_LOAD_FILE, TABLE_SCHEMA, FormatOptions.json())
            .setMetadataCacheMode("AUTOMATIC")
            .build();
    TableInfo tableInfo = TableInfo.of(tableId, externalTableDefinition);

    BigQueryException exception =
        assertThrows(
            BigQueryException.class,
            () -> bigquery.create(tableInfo),
            "BigQueryException was expected");
    BigQueryError error = exception.getError();
    assertNotNull(error);
    assertEquals("invalid", error.getReason());
    assertTrue(
        exception
            .getMessage()
            .contains("metadataCacheMode provided for non BigLake external table"));
  }

  @Test
  void testObjectTable() throws InterruptedException {
    String tempDataset = "objectset_" + UUID.randomUUID().toString().replace("-", "_");
    globalBigQuery.create(DatasetInfo.newBuilder(tempDataset).setLocation("US").build());
    try {
      String tableName = generateRandomName("test_object_table");
      TableId tableId = TableId.of(tempDataset, tableName);

      String sourceUri = "gs://" + BUCKET + "/" + JSON_LOAD_FILE;
      ExternalTableDefinition externalTableDefinition =
          ExternalTableDefinition.newBuilder(sourceUri)
              .setConnectionId(
                  "projects/java-docs-samples-testing/locations/us/connections/DEVREL_TEST_CONNECTION")
              .setObjectMetadata("SIMPLE")
              .build();
      TableInfo tableInfo = TableInfo.of(tableId, externalTableDefinition);
      Table createdTable = globalBigQuery.create(tableInfo);
      assertNotNull(createdTable);
      assertEquals(tempDataset, createdTable.getTableId().getDataset());
      assertEquals(tableName, createdTable.getTableId().getTable());
      Table remoteTable = globalBigQuery.getTable(tempDataset, tableName);
      assertNotNull(remoteTable);

      try {
        assertTrue(remoteTable.getDefinition() instanceof ExternalTableDefinition);
        assertEquals(createdTable.getTableId(), remoteTable.getTableId());
        assertEquals(
            "SIMPLE", ((ExternalTableDefinition) remoteTable.getDefinition()).getObjectMetadata());
        assertNotNull(remoteTable.getDefinition().getSchema().getFields().get("uri"));

        String query = String.format("SELECT * FROM  %s.%s", tempDataset, tableName);
        QueryJobConfiguration config = QueryJobConfiguration.newBuilder(query).build();

        Job remoteJob = globalBigQuery.create(JobInfo.of(config));
        remoteJob = remoteJob.waitFor();
        assertNull(remoteJob.getStatus().getError());

        Job queryJob = globalBigQuery.getJob(remoteJob.getJobId());
        JobStatistics.QueryStatistics statistics = queryJob.getStatistics();
        assertNotNull(statistics);
        assertThat(statistics.getTotalBytesProcessed()).isGreaterThan(0);
      } finally {
        assertTrue(remoteTable.delete());
      }
    } finally {
      RemoteBigQueryHelper.forceDelete(globalBigQuery, tempDataset);
    }
  }

  @Test
  void testQueryExportStatistics() throws InterruptedException {
    String query =
        String.format(
            "EXPORT DATA OPTIONS(\n"
                + "  uri='gs://%s/*.csv',\n"
                + "  format='CSV',\n"
                + "  overwrite=true,\n"
                + "  header=true,\n"
                + "  field_delimiter=';') AS\n"
                + "SELECT num FROM UNNEST([1,2,3]) AS num",
            BUCKET);
    QueryJobConfiguration config =
        QueryJobConfiguration.newBuilder(query).setDefaultDataset(DatasetId.of(DATASET)).build();
    Job job = bigquery.create(JobInfo.of(JobId.of(), config));
    job = job.waitFor();

    QueryStatistics queryStatistics = job.getStatistics();
    assertNotNull(queryStatistics);
    assertNotNull(queryStatistics.getExportDataStats());
    assertEquals(1L, queryStatistics.getExportDataStats().getFileCount().longValue());
    assertEquals(3L, queryStatistics.getExportDataStats().getRowCount().longValue());
  }

  @Test
  void testLoadConfigurationFlexibleColumnName() throws InterruptedException {
    // See https://cloud.google.com/bigquery/docs/reference/rest/v2/Job#columnnamecharactermap for
    // mapping.

    // Test v1 mapping.
    String v1TableName = generateRandomName("flexible_column_name_data_testing_table_v1");
    TableId v1TableId = TableId.of(DATASET, v1TableName);
    try {
      LoadJobConfiguration loadJobConfigurationV1 =
          LoadJobConfiguration.newBuilder(
                  v1TableId,
                  "gs://" + BUCKET + "/" + LOAD_FILE_FLEXIBLE_COLUMN_NAME,
                  FormatOptions.csv())
              .setCreateDisposition(JobInfo.CreateDisposition.CREATE_IF_NEEDED)
              .setAutodetect(true)
              .setColumnNameCharacterMap("V1")
              .build();
      Job jobV1 = bigquery.create(JobInfo.of(loadJobConfigurationV1));
      jobV1 = jobV1.waitFor();
      assertNull(jobV1.getStatus().getError());

      Table remoteTableV1 = bigquery.getTable(DATASET, v1TableName);
      assertNotNull(remoteTableV1);
      assertEquals(
          "_ampersand", remoteTableV1.getDefinition().getSchema().getFields().get(1).getName());
    } finally {
      bigquery.delete(v1TableId);
    }

    // Test v2 mapping.
    String v2TableName = generateRandomName("flexible_column_name_data_testing_table_v2");
    TableId v2TableId = TableId.of(DATASET, v2TableName);
    try {
      LoadJobConfiguration loadJobConfigurationV2 =
          LoadJobConfiguration.newBuilder(
                  v2TableId,
                  "gs://" + BUCKET + "/" + LOAD_FILE_FLEXIBLE_COLUMN_NAME,
                  FormatOptions.csv())
              .setCreateDisposition(JobInfo.CreateDisposition.CREATE_IF_NEEDED)
              .setAutodetect(true)
              .setColumnNameCharacterMap("V2")
              .build();
      Job jobV2 = bigquery.create(JobInfo.of(loadJobConfigurationV2));
      jobV2 = jobV2.waitFor();
      assertNull(jobV2.getStatus().getError());

      Table remoteTableV2 = bigquery.getTable(DATASET, v2TableName);
      assertNotNull(remoteTableV2);
      assertEquals(
          "&ampersand", remoteTableV2.getDefinition().getSchema().getFields().get(1).getName());
    } finally {
      bigquery.delete(v2TableId);
    }
  }

  @Test
  void testStatementType() throws InterruptedException {
    String tableName = "test_materialized_view_table_statemnt_type";
    String createQuery =
        String.format(
            "CREATE MATERIALIZED VIEW %s.%s.%s AS (SELECT MAX(TimestampField) AS"
                + " TimestampField,StringField, MAX(BooleanField) AS BooleanField FROM %s.%s.%s"
                + " GROUP BY StringField)",
            PROJECT_ID, DATASET, tableName, PROJECT_ID, DATASET, TABLE_ID.getTable());
    TableResult result = bigquery.query(QueryJobConfiguration.of(createQuery));
    assertNotNull(result);
    Job job = bigquery.getJob(result.getJobId());
    JobStatistics.QueryStatistics stats = job.getStatistics();
    assertEquals(StatementType.CREATE_MATERIALIZED_VIEW, stats.getStatementType());

    // cleanup
    Table remoteTable = bigquery.getTable(DATASET, tableName);
    assertNotNull(remoteTable);
    assertTrue(remoteTable.getDefinition() instanceof MaterializedViewDefinition);
    assertTrue(remoteTable.delete());
  }

  @Test
  public void testOpenTelemetryTracingDatasets() {
    Tracer tracer = otel.getTracer("Test Tracer");
    BigQueryOptions otelOptions =
        globalBigQuery.getOptions().toBuilder()
            .setEnableOpenTelemetryTracing(true)
            .setOpenTelemetryTracer(tracer)
            .setLocation("US")
            .build();
    BigQuery otelBigquery = otelOptions.getService();

    Span parentSpan =
        tracer
            .spanBuilder("Test Parent Span")
            .setNoParent()
            .setAttribute("test-attribute", "test-value")
            .startSpan();
    String billingModelDataset = RemoteBigQueryHelper.generateDatasetName();

    try (Scope parentScope = parentSpan.makeCurrent()) {
      DatasetInfo info =
          DatasetInfo.newBuilder(billingModelDataset)
              .setDescription(DESCRIPTION)
              .setMaxTimeTravelHours(72L)
              .setLabels(LABELS)
              .setLocation("US")
              .build();

      Dataset dataset = otelBigquery.create(info);
      assertNotNull(dataset);
      dataset = otelBigquery.getDataset(dataset.getDatasetId().getDataset());
      assertNotNull(dataset);

      DatasetInfo updatedInfo =
          DatasetInfo.newBuilder(billingModelDataset)
              .setDescription("Updated Description")
              .setMaxTimeTravelHours(96L)
              .setLabels(LABELS)
              .build();

      dataset = otelBigquery.update(updatedInfo, DatasetOption.accessPolicyVersion(2));
      assertEquals("Updated Description", dataset.getDescription());
      assertTrue(otelBigquery.delete(dataset.getDatasetId()));
    } finally {
      parentSpan.end();
      Map<AttributeKey<?>, Object> createMap =
          OTEL_ATTRIBUTES.get("com.google.cloud.bigquery.BigQuery.createDataset");
      assertEquals("US", createMap.get(AttributeKey.stringKey("bq.dataset.location")));
      assertEquals(
          "DatasetService",
          OTEL_ATTRIBUTES
              .get("com.google.cloud.bigquery.BigQueryRpc.createDataset")
              .get(AttributeKey.stringKey("bq.rpc.service")));

      Map<AttributeKey<?>, Object> getMap =
          OTEL_ATTRIBUTES.get("com.google.cloud.bigquery.BigQuery.getDataset");
      assertEquals(billingModelDataset, getMap.get(AttributeKey.stringKey("bq.dataset.id")));

      Map<AttributeKey<?>, Object> updateMap =
          OTEL_ATTRIBUTES.get("com.google.cloud.bigquery.BigQuery.updateDataset");
      assertEquals("2", updateMap.get(AttributeKey.stringKey("bq.option.ACCESS_POLICY_VERSION")));

      Map<AttributeKey<?>, Object> deleteMap =
          OTEL_ATTRIBUTES.get("com.google.cloud.bigquery.BigQuery.deleteDataset");
      assertEquals(billingModelDataset, deleteMap.get(AttributeKey.stringKey("bq.dataset.id")));

      // All should be children spans of parentSpan
      String testParentSpanName = "Test Parent Span";
      assertEquals(
          testParentSpanName,
          OTEL_SPAN_IDS_TO_NAMES.get(
              OTEL_PARENT_SPAN_IDS.get("com.google.cloud.bigquery.BigQuery.getDataset")));
      assertEquals(
          testParentSpanName,
          OTEL_SPAN_IDS_TO_NAMES.get(
              OTEL_PARENT_SPAN_IDS.get("com.google.cloud.bigquery.BigQuery.createDataset")));
      assertEquals(
          testParentSpanName,
          OTEL_SPAN_IDS_TO_NAMES.get(
              OTEL_PARENT_SPAN_IDS.get("com.google.cloud.bigquery.BigQuery.deleteDataset")));
      assertEquals(
          OTEL_SPAN_IDS_TO_NAMES.get(
              OTEL_PARENT_SPAN_IDS.get("com.google.cloud.bigquery.BigQueryRpc.createDataset")),
          "com.google.cloud.bigquery.BigQueryRetryHelper.runWithRetries");
      assertEquals(OTEL_PARENT_SPAN_ID, OTEL_PARENT_SPAN_IDS.get(testParentSpanName));
      RemoteBigQueryHelper.forceDelete(bigquery, billingModelDataset);
    }
  }

  @Test
  public void testOpenTelemetryTracingTables() {
    Tracer tracer = otel.getTracer("Test Tracer");
    BigQueryOptions otelOptions =
        BigQueryOptions.newBuilder()
            .setEnableOpenTelemetryTracing(true)
            .setOpenTelemetryTracer(tracer)
            .build();
    BigQuery bigquery = otelOptions.getService();

    String tableName = "test_otel_table";
    StandardTableDefinition tableDefinition = StandardTableDefinition.of(TABLE_SCHEMA);
    TableInfo tableInfo =
        TableInfo.newBuilder(TableId.of(DATASET, tableName), tableDefinition)
            .setDescription("Some Description")
            .build();
    Table createdTable = bigquery.create(tableInfo);
    assertEquals("Some Description", createdTable.getDescription());

    assertEquals(
        OTEL_PARENT_SPAN_ID,
        OTEL_PARENT_SPAN_IDS.get("com.google.cloud.bigquery.BigQuery.createTable"));
    assertEquals(
        tableName,
        OTEL_ATTRIBUTES
            .get("com.google.cloud.bigquery.BigQuery.createTable")
            .get(AttributeKey.stringKey("bq.table.id")));
    assertEquals(
        "null",
        OTEL_ATTRIBUTES
            .get("com.google.cloud.bigquery.BigQuery.createTable")
            .get(AttributeKey.stringKey("bq.table.creation_time")));
    assertEquals(
        "InsertTable",
        OTEL_ATTRIBUTES
            .get("com.google.cloud.bigquery.BigQueryRpc.createTable")
            .get(AttributeKey.stringKey("bq.rpc.method")));

    Table updatedTable =
        bigquery.update(createdTable.toBuilder().setDescription("Updated Description").build());
    assertThat(updatedTable.getDescription()).isEqualTo("Updated Description");

    assertNotNull(OTEL_ATTRIBUTES.get("com.google.cloud.bigquery.BigQuery.updateTable"));
    assertNotNull(OTEL_ATTRIBUTES.get("com.google.cloud.bigquery.BigQueryRpc.patchTable"));
    assertEquals(
        OTEL_PARENT_SPAN_ID,
        OTEL_PARENT_SPAN_IDS.get("com.google.cloud.bigquery.BigQuery.updateTable"));
    assertTrue(bigquery.delete(updatedTable.getTableId()));
  }

  @Test
  public void testOpenTelemetryTracingQuery() throws InterruptedException {
    Tracer tracer = otel.getTracer("Test Tracer");
    BigQueryOptions otelOptions =
        BigQueryOptions.newBuilder()
            .setEnableOpenTelemetryTracing(true)
            .setOpenTelemetryTracer(tracer)
            .build();
    BigQuery bigquery = otelOptions.getService();

    // Stateless query
    bigquery.getOptions().setDefaultJobCreationMode(JobCreationMode.JOB_CREATION_OPTIONAL);
    TableResult tableResult = executeSimpleQuery(bigquery);
    assertNotNull(tableResult.getQueryId());

    // Safely handle the fallback where BigQuery determines a job must be created
    // even if the mode is optional. Most requests will be stateless, but it is still
    // possible that the BQ engine will create a job even for tiny requests.
    if (tableResult.getJobCreationReason() != null) {
      assertNotNull(tableResult.getJobId());
      assertEquals(tableResult.getQueryId(), tableResult.getJobId().getJob());
      assertEquals(JobCreationReason.Code.OTHER, tableResult.getJobCreationReason().getCode());
    } else {
      assertNull(tableResult.getJobId());
    }

    assertNotNull(OTEL_ATTRIBUTES.get("com.google.cloud.bigquery.BigQuery.queryRpc"));
    assertNotNull(
        OTEL_ATTRIBUTES.get("com.google.cloud.bigquery.BigQueryRetryHelper.runWithRetries"));
    assertNotNull(OTEL_ATTRIBUTES.get("com.google.cloud.bigquery.BigQueryRpc.queryRpc"));
    assertTrue(OTEL_ATTRIBUTES.containsKey("com.google.cloud.bigquery.BigQuery.queryWithTimeout"));

    // Query job
    String query = "SELECT TimestampField, StringField, BooleanField FROM " + TABLE_ID.getTable();
    QueryJobConfiguration config =
        QueryJobConfiguration.newBuilder(query).setDefaultDataset(DatasetId.of(DATASET)).build();
    Job job = bigquery.create(JobInfo.of(JobId.of(), config));

    TableResult result = job.getQueryResults();
    assertNotNull(result.getJobId());
    assertEquals(QUERY_RESULT_SCHEMA, result.getSchema());

    assertNotNull(OTEL_ATTRIBUTES.get("com.google.cloud.bigquery.BigQuery.getQueryResults"));
    assertNotNull(OTEL_ATTRIBUTES.get("com.google.cloud.bigquery.BigQuery.listTableData"));
    assertNotNull(OTEL_ATTRIBUTES.get("com.google.cloud.bigquery.BigQueryRpc.listTableData"));
    assertNotNull(OTEL_ATTRIBUTES.get("com.google.cloud.bigquery.BigQuery.createJob"));
    assertNotNull(OTEL_ATTRIBUTES.get("com.google.cloud.bigquery.BigQueryRpc.createJob"));
    // Key exists, but value is null because no options were supplied in the request.
    assertTrue(OTEL_ATTRIBUTES.containsKey("com.google.cloud.bigquery.Job.getQueryResults"));
    assertNotNull(OTEL_ATTRIBUTES.get("com.google.cloud.bigquery.BigQueryRpc.getQueryResults"));
    assertTrue(OTEL_ATTRIBUTES.containsKey("com.google.cloud.bigquery.Job.waitForQueryResults"));
  }
}

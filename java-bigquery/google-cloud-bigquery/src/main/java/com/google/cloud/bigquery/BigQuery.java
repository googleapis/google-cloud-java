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

import static com.google.common.base.Preconditions.checkArgument;

import com.google.api.core.BetaApi;
import com.google.api.core.InternalApi;
import com.google.api.gax.paging.Page;
import com.google.cloud.FieldSelector;
import com.google.cloud.FieldSelector.Helper;
import com.google.cloud.Policy;
import com.google.cloud.RetryOption;
import com.google.cloud.Service;
import com.google.cloud.bigquery.spi.v2.BigQueryRpc;
import com.google.common.base.Function;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import org.checkerframework.checker.nullness.qual.NonNull;

/**
 * An interface for Google Cloud BigQuery.
 *
 * <p>Provides synchronous operations to manage BigQuery resources ({@link Dataset}, {@link Table},
 * {@link Model}, {@link Routine}), run SQL queries ({@link #query}), submit and monitor
 * asynchronous {@link Job}s, and ingest data ({@link #writer}, {@link #insertAll}).
 *
 * <p>Typically, create one {@code BigQuery} instance per application via {@link
 * BigQueryOptions#getService()} and reuse it across threads. Call {@link #close()} on application
 * shutdown to release cached background resources (such as Storage Read API clients used for query
 * streaming). Operations on {@code BigQuery} are thread-safe, except for stateful helpers returned
 * by this client such as {@link Connection} and {@link TableDataWriteChannel}.
 *
 * @see <a href="https://docs.cloud.google.com/bigquery/docs/introduction">Google Cloud BigQuery</a>
 */
public interface BigQuery extends Service<BigQueryOptions>, AutoCloseable {

  /**
   * Fields of a BigQuery Dataset resource.
   *
   * @see <a href=
   *     "https://docs.cloud.google.com/bigquery/docs/reference/rest/v2/datasets#resource:-dataset">Dataset
   *     Resource</a>
   */
  enum DatasetField implements FieldSelector {
    ACCESS("access"),
    CREATION_TIME("creationTime"),
    DATASET_REFERENCE("datasetReference"),
    DEFAULT_TABLE_EXPIRATION_MS("defaultTableExpirationMsS"),
    DESCRIPTION("description"),
    ETAG("etag"),
    FRIENDLY_NAME("friendlyName"),
    ID("id"),
    IS_CASE_INSENSITIVE("isCaseInsensitive"),
    LABELS("labels"),
    LAST_MODIFIED_TIME("lastModifiedTime"),
    LOCATION("location"),
    SELF_LINK("selfLink");

    static final List<? extends FieldSelector> REQUIRED_FIELDS =
        ImmutableList.of(DATASET_REFERENCE);

    private final String selector;

    DatasetField(String selector) {
      this.selector = selector;
    }

    @Override
    public String getSelector() {
      return selector;
    }
  }

  enum DatasetView {
    DATASET_VIEW_UNSPECIFIED("DATASET_VIEW_UNSPECIFIED"),
    FULL("FULL"),
    METADATA("METADATA"),
    ACL("ACL");

    private final String view;

    DatasetView(String view) {
      this.view = view;
    }

    @Override
    public String toString() {
      return view;
    }
  }

  enum DatasetUpdateMode {
    UPDATE_MODE_UNSPECIFIED("UPDATE_MODE_UNSPECIFIED"),
    UPDATE_FULL("UPDATE_FULL"),
    UPDATE_METADATA("UPDATE_METADATA"),
    UPDATE_ACL("UPDATE_ACL");

    private final String updateMode;

    DatasetUpdateMode(String updateMode) {
      this.updateMode = updateMode;
    }

    @Override
    public String toString() {
      return updateMode;
    }
  }

  /**
   * Fields of a BigQuery Table resource.
   *
   * @see <a href=
   *     "https://docs.cloud.google.com/bigquery/docs/reference/rest/v2/tables#resource:-table">Table
   *     Resource</a>
   */
  enum TableField implements FieldSelector {
    CREATION_TIME("creationTime"),
    DESCRIPTION("description"),
    ETAG("etag"),
    EXPIRATION_TIME("expirationTime"),
    EXTERNAL_DATA_CONFIGURATION("externalDataConfiguration"),
    FRIENDLY_NAME("friendlyName"),
    ID("id"),
    LABELS("labels"),
    LAST_MODIFIED_TIME("lastModifiedTime"),
    LOCATION("location"),
    NUM_BYTES("numBytes"),
    NUM_LONG_TERM_BYTES("numLongTermBytes"),
    NUM_ROWS("numRows"),
    SCHEMA("schema"),
    SELF_LINK("selfLink"),
    STREAMING_BUFFER("streamingBuffer"),
    TABLE_REFERENCE("tableReference"),
    TIME_PARTITIONING("timePartitioning"),
    RANGE_PARTITIONING("rangePartitioning"),
    TYPE("type"),
    VIEW("view");

    static final List<? extends FieldSelector> REQUIRED_FIELDS =
        ImmutableList.of(TABLE_REFERENCE, TYPE);

    private final String selector;

    TableField(String selector) {
      this.selector = selector;
    }

    @Override
    public String getSelector() {
      return selector;
    }
  }

  /**
   * Metadata of a BigQuery Table.
   *
   * @see <a
   *     href="https://docs.cloud.google.com/bigquery/docs/reference/rest/v2/tables/get#tablemetadataview">TableMetadataView</a>
   */
  enum TableMetadataView {
    BASIC,
    FULL,
    STORAGE_STATS,
    TABLE_METADATA_VIEW_UNSPECIFIED;
  }

  /**
   * Fields of a BigQuery Model resource.
   *
   * @see <a href=
   *     "https://docs.cloud.google.com/bigquery/docs/reference/rest/v2/models#Model">Model
   *     Resource</a>
   */
  enum ModelField implements FieldSelector {
    CREATION_TIME("creationTime"),
    DESCRIPTION("description"),
    ETAG("etag"),
    EXPIRATION_TIME("expirationTime"),
    FRIENDLY_NAME("friendlyName"),
    LABELS("labels"),
    LAST_MODIFIED_TIME("lastModifiedTime"),
    LOCATION("location"),
    MODEL_REFERENCE("modelReference"),
    TRAINING_RUNS("trainingRuns"),
    LABEL_COLUMNS("labelColumns"),
    FEATURE_COLUMNS("featureColumns"),
    TYPE("modelType");

    static final List<? extends FieldSelector> REQUIRED_FIELDS = ImmutableList.of(MODEL_REFERENCE);

    private final String selector;

    ModelField(String selector) {
      this.selector = selector;
    }

    @Override
    public String getSelector() {
      return selector;
    }
  }

  /**
   * Fields of a BigQuery Routine resource.
   *
   * @see <a href=
   *     "https://docs.cloud.google.com/bigquery/docs/reference/rest/v2/routines#resource:-routine">Routine
   *     Resource</a>
   */
  enum RoutineField implements FieldSelector {
    ARGUMENTS("arguments"),
    CREATION_TIME("creationTime"),
    DEFINITION_BODY("definitionBody"),
    ETAG("etag"),
    IMPORTED_LIBRARIES("importedLibraries"),
    LANGUAGE("language"),
    LAST_MODIFIED_TIME("lastModifiedTime"),
    RETURN_TYPE("returnType"),
    ROUTINE_REFERENCE("routineReference"),
    ROUTINE_TYPE("routineType");

    static final List<? extends FieldSelector> REQUIRED_FIELDS =
        ImmutableList.of(ROUTINE_REFERENCE);

    private final String selector;

    RoutineField(String selector) {
      this.selector = selector;
    }

    @Override
    public String getSelector() {
      return selector;
    }
  }

  /**
   * Fields of a BigQuery Job resource.
   *
   * @see <a href="https://docs.cloud.google.com/bigquery/docs/reference/rest/v2/Job">Job
   *     Resource</a>
   */
  enum JobField implements FieldSelector {
    CONFIGURATION("configuration"),
    ETAG("etag"),
    ID("id"),
    JOB_REFERENCE("jobReference"),
    SELF_LINK("selfLink"),
    STATISTICS("statistics"),
    STATUS("status"),
    USER_EMAIL("user_email");

    static final List<? extends FieldSelector> REQUIRED_FIELDS =
        ImmutableList.of(JOB_REFERENCE, CONFIGURATION);

    private final String selector;

    JobField(String selector) {
      this.selector = selector;
    }

    @Override
    public String getSelector() {
      return selector;
    }
  }

  /** Class for specifying dataset list options. */
  class DatasetListOption extends Option {

    private static final long serialVersionUID = 8660294969063340498L;

    private DatasetListOption(BigQueryRpc.Option option, Object value) {
      super(option, value);
    }

    /**
     * Returns an option to specify a label filter. @see <a href=
     * "https://docs.cloud.google.com/bigquery/docs/filtering-labels#filtering_datasets_using_labels">Filtering
     * using labels</a>
     *
     * @param labelFilter In the form "labels.key:value"
     */
    public static DatasetListOption labelFilter(String labelFilter) {
      return new DatasetListOption(BigQueryRpc.Option.LABEL_FILTER, labelFilter);
    }

    /** Returns an option to specify the maximum number of datasets returned per page. */
    public static DatasetListOption pageSize(long pageSize) {
      return new DatasetListOption(BigQueryRpc.Option.MAX_RESULTS, pageSize);
    }

    /** Returns an option to specify the page token from which to start listing datasets. */
    public static DatasetListOption pageToken(String pageToken) {
      return new DatasetListOption(BigQueryRpc.Option.PAGE_TOKEN, pageToken);
    }

    /** Returns an options to list all datasets, even hidden ones. */
    public static DatasetListOption all() {
      return new DatasetListOption(BigQueryRpc.Option.ALL_DATASETS, true);
    }
  }

  /** Class for specifying project list options. */
  @BetaApi
  class ProjectListOption extends Option {
    private static final long serialVersionUID = -7256063598324265038L;

    private ProjectListOption(BigQueryRpc.Option option, Object value) {
      super(option, value);
    }

    public static ProjectListOption pageSize(long pageSize) {
      return new ProjectListOption(BigQueryRpc.Option.MAX_RESULTS, pageSize);
    }

    public static ProjectListOption pageToken(String pageToken) {
      return new ProjectListOption(BigQueryRpc.Option.PAGE_TOKEN, pageToken);
    }
  }

  /** Class for specifying dataset get, create and update options. */
  class DatasetOption extends Option {

    private static final long serialVersionUID = 1674133909259913250L;

    private DatasetOption(BigQueryRpc.Option option, Object value) {
      super(option, value);
    }

    /**
     * Returns an option to specify the dataset's fields to be returned by the RPC call. If this
     * option is not provided all dataset's fields are returned. {@code DatasetOption.fields} can be
     * used to specify only the fields of interest. {@link DatasetInfo#getDatasetId()} is always
     * returned, even if not specified.
     */
    public static DatasetOption fields(DatasetField... fields) {
      return new DatasetOption(
          BigQueryRpc.Option.FIELDS, Helper.selector(DatasetField.REQUIRED_FIELDS, fields));
    }

    /**
     * Returns an option to specify the dataset's access policy version for conditional access. If
     * this option is not provided the field remains unset and conditional access cannot be used.
     * Valid values are 0, 1, and 3. Requests specifying an invalid value will be rejected. Requests
     * for conditional access policy binding in datasets must specify version 3. Datasets with no
     * conditional role bindings in access policy may specify any valid value or leave the field
     * unset. This field will be mapped to <a
     * href="https://docs.cloud.google.com/iam/docs/allow-policies#versions">IAM Policy version</a>
     * and will be used to fetch the policy from IAM. If unset or if 0 or 1 the value is used for a
     * dataset with conditional bindings, access entry with condition will have role string appended
     * by 'withcond' string followed by a hash value. Please refer to <a
     * href="https://docs.cloud.google.com/iam/docs/troubleshooting-withcond">Troubleshooting
     * withcond</a> for more details.
     */
    public static DatasetOption accessPolicyVersion(Integer accessPolicyVersion) {
      return new DatasetOption(BigQueryRpc.Option.ACCESS_POLICY_VERSION, accessPolicyVersion);
    }

    /**
     * Returns an option to specify the view that determines which dataset information is returned.
     * By default, metadata and ACL information are returned.
     */
    public static DatasetOption datasetView(DatasetView datasetView) {
      return new DatasetOption(BigQueryRpc.Option.DATASET_VIEW, datasetView);
    }

    /**
     * Returns an option to specify the fields of dataset that update/patch operation is targeting.
     * By default, both metadata and ACL fields are updated.
     */
    public static DatasetOption updateMode(DatasetUpdateMode updateMode) {
      return new DatasetOption(BigQueryRpc.Option.DATASET_UPDATE_MODE, updateMode);
    }
  }

  /** Class for specifying dataset delete options. */
  class DatasetDeleteOption extends Option {

    private static final long serialVersionUID = -7166083569900951337L;

    private DatasetDeleteOption(BigQueryRpc.Option option, Object value) {
      super(option, value);
    }

    /**
     * Returns an option to delete a dataset even if non-empty. If not provided, attempting to
     * delete a non-empty dataset will result in a {@link BigQueryException} being thrown.
     */
    public static DatasetDeleteOption deleteContents() {
      return new DatasetDeleteOption(BigQueryRpc.Option.DELETE_CONTENTS, true);
    }
  }

  /** Class for specifying model list options. */
  class ModelListOption extends Option {

    private static final long serialVersionUID = 8660294969063322498L;

    private ModelListOption(BigQueryRpc.Option option, Object value) {
      super(option, value);
    }

    /** Returns an option to specify the maximum number of models returned per page. */
    public static ModelListOption pageSize(long pageSize) {
      checkArgument(pageSize >= 0);
      return new ModelListOption(BigQueryRpc.Option.MAX_RESULTS, pageSize);
    }

    /** Returns an option to specify the page token from which to start listing models. */
    public static ModelListOption pageToken(String pageToken) {
      return new ModelListOption(BigQueryRpc.Option.PAGE_TOKEN, pageToken);
    }
  }

  /** Class for specifying routine list options. */
  class RoutineListOption extends Option {

    private static final long serialVersionUID = 8660294969063312498L;

    private RoutineListOption(BigQueryRpc.Option option, Object value) {
      super(option, value);
    }

    /** Returns an option to specify the maximum number of routines returned per page. */
    public static RoutineListOption pageSize(long pageSize) {
      checkArgument(pageSize >= 0);
      return new RoutineListOption(BigQueryRpc.Option.MAX_RESULTS, pageSize);
    }

    /** Returns an option to specify the page token from which to start listing routines. */
    public static RoutineListOption pageToken(String pageToken) {
      return new RoutineListOption(BigQueryRpc.Option.PAGE_TOKEN, pageToken);
    }
  }

  /** Class for specifying table list options. */
  class TableListOption extends Option {

    private static final long serialVersionUID = 8660294969063340498L;

    private TableListOption(BigQueryRpc.Option option, Object value) {
      super(option, value);
    }

    /** Returns an option to specify the maximum number of tables returned per page. */
    public static TableListOption pageSize(long pageSize) {
      checkArgument(pageSize >= 0);
      return new TableListOption(BigQueryRpc.Option.MAX_RESULTS, pageSize);
    }

    /** Returns an option to specify the page token from which to start listing tables. */
    public static TableListOption pageToken(String pageToken) {
      return new TableListOption(BigQueryRpc.Option.PAGE_TOKEN, pageToken);
    }
  }

  /** Class for specifying table get, create and update options. */
  class TableOption extends Option {

    private static final long serialVersionUID = -1723870134095936772L;

    private TableOption(BigQueryRpc.Option option, Object value) {
      super(option, value);
    }

    /**
     * Returns an option to specify the table's fields to be returned by the RPC call. If this
     * option is not provided all table's fields are returned. {@code TableOption.fields} can be
     * used to specify only the fields of interest. {@link TableInfo#getTableId()} and type (which
     * is part of {@link com.google.cloud.bigquery.TableInfo#getDefinition()
     * TableInfo#getDefinition()}) are always returned, even if not specified.
     */
    public static TableOption fields(TableField... fields) {
      return new TableOption(
          BigQueryRpc.Option.FIELDS, Helper.selector(TableField.REQUIRED_FIELDS, fields));
    }

    /**
     * Returns an option to specify the schema of the table (only applicable for external tables)
     * should be autodetected when updating the table from the underlying source.
     */
    public static TableOption autodetectSchema(boolean autodetect) {
      return new TableOption(BigQueryRpc.Option.AUTODETECT_SCHEMA, autodetect);
    }

    /** Returns an option to specify the metadata of the table. */
    public static TableOption tableMetadataView(TableMetadataView tableMetadataView) {
      return new TableOption(BigQueryRpc.Option.TABLE_METADATA_VIEW, tableMetadataView);
    }
  }

  /*  Class for specifying IAM options. */
  class IAMOption extends Option {

    private static final long serialVersionUID = 8607992885371024269L;

    private IAMOption(BigQueryRpc.Option option, Object value) {
      super(option, value);
    }

    public static IAMOption requestedPolicyVersion(long version) {
      return new IAMOption(BigQueryRpc.Option.REQUESTED_POLICY_VERSION, version);
    }
  }

  /** Class for specifying model get, create and update options. */
  class ModelOption extends Option {

    private static final long serialVersionUID = -1723870134095226772L;

    private ModelOption(BigQueryRpc.Option option, Object value) {
      super(option, value);
    }

    /**
     * Returns an option to specify the model's fields to be returned by the RPC call. If this
     * option is not provided all model's fields are returned. {@code ModelOption.fields} can be
     * used to specify only the fields of interest.
     */
    public static ModelOption fields(ModelField... fields) {
      return new ModelOption(
          BigQueryRpc.Option.FIELDS, Helper.selector(ModelField.REQUIRED_FIELDS, fields));
    }
  }

  /** Class for specifying routine get, create and update options. */
  class RoutineOption extends Option {

    private static final long serialVersionUID = -1723870122095226772L;

    private RoutineOption(BigQueryRpc.Option option, Object value) {
      super(option, value);
    }

    /**
     * Returns an option to specify the routine's fields to be returned by the RPC call. If this
     * option is not provided all routine's fields are returned. {@code RoutineOption.fields} can be
     * used to specify only the fields of interest.
     */
    public static RoutineOption fields(RoutineField... fields) {
      return new RoutineOption(
          BigQueryRpc.Option.FIELDS, Helper.selector(RoutineField.REQUIRED_FIELDS, fields));
    }
  }

  /** Class for specifying table data list options. */
  class TableDataListOption extends Option {

    private static final long serialVersionUID = 8488823381738864434L;

    private TableDataListOption(BigQueryRpc.Option option, Object value) {
      super(option, value);
    }

    /** Returns an option to specify the maximum number of rows returned per page. */
    public static TableDataListOption pageSize(long pageSize) {
      checkArgument(pageSize >= 0);
      return new TableDataListOption(BigQueryRpc.Option.MAX_RESULTS, pageSize);
    }

    /** Returns an option to specify the page token from which to start listing table data. */
    public static TableDataListOption pageToken(String pageToken) {
      return new TableDataListOption(BigQueryRpc.Option.PAGE_TOKEN, pageToken);
    }

    /**
     * Returns an option that sets the zero-based index of the row from which to start listing table
     * data.
     */
    public static TableDataListOption startIndex(long index) {
      checkArgument(index >= 0);
      return new TableDataListOption(BigQueryRpc.Option.START_INDEX, index);
    }
  }

  /** Class for specifying job list options. */
  class JobListOption extends Option {

    private static final long serialVersionUID = -8207122131226481423L;

    private JobListOption(BigQueryRpc.Option option, Object value) {
      super(option, value);
    }

    /** Returns an option to list all jobs, even the ones issued by other users. */
    public static JobListOption allUsers() {
      return new JobListOption(BigQueryRpc.Option.ALL_USERS, true);
    }

    /** Returns an option to list only jobs that match the provided state filters. */
    public static JobListOption stateFilter(JobStatus.State... stateFilters) {
      List<String> stringFilters =
          Lists.transform(
              ImmutableList.copyOf(stateFilters),
              new Function<JobStatus.State, String>() {
                @Override
                public String apply(JobStatus.State state) {
                  return state.name().toLowerCase();
                }
              });
      return new JobListOption(BigQueryRpc.Option.STATE_FILTER, stringFilters);
    }

    /** Returns an option to filter out jobs before the given minimum creation time. */
    public static JobListOption minCreationTime(long minCreationTime) {
      return new JobListOption(BigQueryRpc.Option.MIN_CREATION_TIME, minCreationTime);
    }

    /** Returns an option to filter out jobs after the given maximum creation time. */
    public static JobListOption maxCreationTime(long maxCreationTime) {
      return new JobListOption(BigQueryRpc.Option.MAX_CREATION_TIME, maxCreationTime);
    }

    /** Returns an option to specify the maximum number of jobs returned per page. */
    public static JobListOption pageSize(long pageSize) {
      checkArgument(pageSize >= 0);
      return new JobListOption(BigQueryRpc.Option.MAX_RESULTS, pageSize);
    }

    /** Returns an option to specify the page token from which to start listing jobs. */
    public static JobListOption pageToken(String pageToken) {
      return new JobListOption(BigQueryRpc.Option.PAGE_TOKEN, pageToken);
    }

    /** Returns an option to list only child job from specify parent job id. */
    public static JobListOption parentJobId(String parentJobId) {
      return new JobListOption(BigQueryRpc.Option.PARENT_JOB_ID, parentJobId);
    }

    /**
     * Returns an option to specify the job's fields to be returned by the RPC call. If this option
     * is not provided all job's fields are returned. {@code JobListOption.fields()} can be used to
     * specify only the fields of interest. {@link JobInfo#getJobId()}, {@link
     * JobStatus#getState()}, {@link JobStatus#getError()} as well as type-specific configuration
     * (e.g. {@link QueryJobConfiguration#getQuery()} for Query Jobs) are always returned, even if
     * not specified. {@link JobField#SELF_LINK} and {@link JobField#ETAG} can not be selected when
     * listing jobs.
     */
    public static JobListOption fields(JobField... fields) {
      return new JobListOption(
          BigQueryRpc.Option.FIELDS,
          Helper.listSelector("jobs", JobField.REQUIRED_FIELDS, fields, "state", "errorResult"));
    }
  }

  /**
   * Per-call options for job RPCs.
   *
   * <ul>
   *   <li>REST parameter: {@link #fields(JobField...)} sets the REST {@code fields}
   *       partial-response query parameter on {@code jobs.insert} and {@code jobs.get} (see <a
   *       href="https://docs.cloud.google.com/bigquery/docs/api-performance#partial-response">Partial
   *       response</a>).
   *   <li>Client-side retry overrides (never sent over HTTP): {@link #retryOptions(RetryOption...)}
   *       and {@link #bigQueryRetryConfig(BigQueryRetryConfig)} override retries on job creation
   *       and initial query submission. Prefer {@link
   *       BigQueryOptions.Builder#setRetrySettings(com.google.api.gax.retrying.RetrySettings)} for
   *       client-wide retry timing. See {@link BigQueryOptions} for layer interactions.
   * </ul>
   */
  class JobOption extends Option {

    private static final long serialVersionUID = -3111736712316353664L;

    private JobOption(BigQueryRpc.Option option, Object value) {
      super(option, value);
    }

    /**
     * Restricts returned {@link Job} fields via the REST {@code fields} partial-response parameter
     * (for example, {@link JobField#STATUS} with {@link Job#reload(JobOption...)}, or no fields
     * with {@link BigQuery#getJob(JobId, JobOption...)} to check existence without fetching {@link
     * JobField#STATISTICS}). {@link Job#reload(JobOption...)} requires {@link JobField#STATUS} and
     * throws {@link NullPointerException} without it.
     *
     * <p>If omitted, all fields are returned. {@link JobField#JOB_REFERENCE} ({@link
     * JobInfo#getJobId()}) and {@link JobField#CONFIGURATION} are always included. Applies to
     * {@code jobs.insert} and {@code jobs.get} rather than {@code jobs.query} (passing {@code
     * fields} to {@link BigQuery#queryArrow(QueryJobConfiguration, JobOption...)} forces the {@code
     * jobs.insert} fallback path).
     */
    public static JobOption fields(JobField... fields) {
      return new JobOption(
          BigQueryRpc.Option.FIELDS, Helper.selector(JobField.REQUIRED_FIELDS, fields));
    }

    /**
     * Client-side option setting {@link BigQueryRetryConfig} for job creation ({@link
     * BigQuery#create(JobInfo, JobOption...)}, {@link Table} job helpers) and initial query
     * submission ({@link BigQuery#query(QueryJobConfiguration, JobOption...)}, {@link
     * BigQuery#queryWithTimeout(QueryJobConfiguration, JobId, Long, JobOption...)}, {@link
     * BigQuery#queryArrow(QueryJobConfiguration, JobOption...)}). Never sent over HTTP, and ignored
     * by {@link BigQuery#getJob(JobId, JobOption...)}, {@link Job#reload(JobOption...)}, and
     * polling (use {@link Job#waitFor(BigQueryRetryConfig, RetryOption...)} for query polling).
     *
     * <p>Replaces default rate-limit rules from {@link BigQueryErrorMessages}. Pass {@code
     * BigQueryRetryConfig.newBuilder().build()} to disable message-based retries on that call.
     */
    public static JobOption bigQueryRetryConfig(BigQueryRetryConfig bigQueryRetryConfig) {
      return new JobOption(BigQueryRpc.Option.BIGQUERY_RETRY_CONFIG, bigQueryRetryConfig);
    }

    /**
     * Client-side option merging {@link RetryOption} overrides onto {@link
     * BigQueryOptions#getRetrySettings()} for a single job creation ({@link
     * BigQuery#create(JobInfo, JobOption...)}, {@link Table} job helpers) or initial query
     * submission ({@link BigQuery#query(QueryJobConfiguration, JobOption...)}, {@link
     * BigQuery#queryWithTimeout(QueryJobConfiguration, JobId, Long, JobOption...)}, {@link
     * BigQuery#queryArrow(QueryJobConfiguration, JobOption...)}). Never sent over HTTP, and ignored
     * by {@link BigQuery#getJob(JobId, JobOption...)}, {@link Job#reload(JobOption...)}, and
     * polling. A timeout here does not bound {@code query(...)} execution or polling. Use {@link
     * BigQuery#create(JobInfo, JobOption...)} with {@link Job#waitFor(BigQueryRetryConfig,
     * RetryOption...)} to bound polling.
     *
     * <p>Prefer {@link
     * BigQueryOptions.Builder#setRetrySettings(com.google.api.gax.retrying.RetrySettings)} for
     * client-wide retry bounds. Use this option for per-call overrides on a shared client (such as
     * {@code RetryOption.maxAttempts(1)} or a per-request deadline). Unspecified fields inherit
     * from {@link BigQueryOptions#getRetrySettings()}, and whichever bound ({@link
     * RetryOption#totalTimeoutDuration(java.time.Duration)} or {@link
     * RetryOption#maxAttempts(int)}) is reached first stops retries. Pass all overrides in one
     * {@code JobOption.retryOptions(...)} call. Configure per-attempt HTTP timeouts on the client
     * via {@link com.google.cloud.http.HttpTransportOptions}. See {@link BigQueryOptions} for layer
     * interactions.
     */
    public static JobOption retryOptions(RetryOption... options) {
      return new JobOption(BigQueryRpc.Option.RETRY_OPTIONS, options);
    }
  }

  /** Class for specifying query results options. */
  class QueryResultsOption extends Option {

    private static final long serialVersionUID = 3788898503226985525L;

    private QueryResultsOption(BigQueryRpc.Option option, Object value) {
      super(option, value);
    }

    /** Returns an option to specify the maximum number of rows returned per page. */
    public static QueryResultsOption pageSize(long pageSize) {
      checkArgument(pageSize >= 0);
      return new QueryResultsOption(BigQueryRpc.Option.MAX_RESULTS, pageSize);
    }

    /** Returns an option to specify the page token from which to start getting query results. */
    public static QueryResultsOption pageToken(String pageToken) {
      return new QueryResultsOption(BigQueryRpc.Option.PAGE_TOKEN, pageToken);
    }

    /**
     * Returns an option that sets the zero-based index of the row from which to start getting query
     * results.
     */
    public static QueryResultsOption startIndex(long startIndex) {
      checkArgument(startIndex >= 0);
      return new QueryResultsOption(BigQueryRpc.Option.START_INDEX, startIndex);
    }

    /**
     * Returns an option that sets how long to wait for the query to complete, in milliseconds,
     * before returning. Default is 10 seconds.
     */
    public static QueryResultsOption maxWaitTime(long maxWaitTime) {
      checkArgument(maxWaitTime >= 0);
      return new QueryResultsOption(BigQueryRpc.Option.TIMEOUT, maxWaitTime);
    }
  }

  class QueryOption implements Serializable {
    private static final long serialVersionUID = 6206193419355824689L;

    private final Object option;

    private QueryOption(Object option) {
      this.option = option;
    }

    public QueryResultsOption getQueryResultsOption() {
      return option instanceof QueryResultsOption ? (QueryResultsOption) option : null;
    }

    public RetryOption getRetryOption() {
      return option instanceof RetryOption ? (RetryOption) option : null;
    }

    static QueryResultsOption[] filterQueryResultsOptions(QueryOption... options) {
      List<QueryResultsOption> queryResultOptions = new ArrayList<>(options.length);
      for (QueryOption opt : options) {
        if (opt.getQueryResultsOption() != null) {
          queryResultOptions.add(opt.getQueryResultsOption());
        }
      }
      return queryResultOptions.toArray(new QueryResultsOption[queryResultOptions.size()]);
    }

    static RetryOption[] filterRetryOptions(QueryOption... options) {
      List<RetryOption> retryOptions = new ArrayList<>(options.length);
      for (QueryOption opt : options) {
        if (opt.getRetryOption() != null) {
          retryOptions.add(opt.getRetryOption());
        }
      }
      return retryOptions.toArray(new RetryOption[retryOptions.size()]);
    }

    public static QueryOption of(QueryResultsOption resultsOption) {
      return new QueryOption(resultsOption);
    }

    public static QueryOption of(RetryOption waitOption) {
      return new QueryOption(waitOption);
    }

    @Override
    public boolean equals(Object o) {
      if (this == o) {
        return true;
      }
      if (o == null || getClass() != o.getClass()) {
        return false;
      }

      QueryOption that = (QueryOption) o;

      return option != null ? option.equals(that.option) : that.option == null;
    }

    @Override
    public int hashCode() {
      return option != null ? option.hashCode() : 0;
    }
  }

  /**
   * Creates a new dataset.
   *
   * <p>Example of creating a dataset.
   *
   * <pre>{@code
   * String datasetName = "my_dataset_name";
   * Dataset dataset = null;
   * DatasetInfo datasetInfo = DatasetInfo.newBuilder(datasetName).build();
   * try {
   *   // the dataset was created
   *   dataset = bigquery.create(datasetInfo);
   * } catch (BigQueryException e) {
   *   // the dataset was not created
   * }
   * }</pre>
   *
   * @throws BigQueryException upon failure
   */
  Dataset create(DatasetInfo datasetInfo, DatasetOption... options);

  /**
   * Creates a new table.
   *
   * <p>Example of creating a table.
   *
   * <pre>{@code
   * String datasetName = "my_dataset_name";
   * String tableName = "my_table_name";
   * String fieldName = "string_field";
   * TableId tableId = TableId.of(datasetName, tableName);
   * // Table field definition
   * Field field = Field.of(fieldName, LegacySQLTypeName.STRING);
   * // Table schema definition
   * Schema schema = Schema.of(field);
   * TableDefinition tableDefinition = StandardTableDefinition.of(schema);
   * TableInfo tableInfo = TableInfo.newBuilder(tableId, tableDefinition).build();
   * Table table = bigquery.create(tableInfo);
   * }</pre>
   *
   * @throws BigQueryException upon failure
   */
  Table create(TableInfo tableInfo, TableOption... options);

  /**
   * Creates a new routine.
   *
   * @throws BigQueryException upon failure
   */
  Routine create(RoutineInfo routineInfo, RoutineOption... options);

  /**
   * Creates a new job.
   *
   * <p>Retries follow {@link BigQueryOptions#getRetrySettings()} for transient transport errors and
   * default rate-limit messages from {@link BigQueryErrorMessages} (HTTP 5xx responses are not
   * retried under the default exception handler). Use {@link
   * JobOption#bigQueryRetryConfig(BigQueryRetryConfig)} and {@link
   * JobOption#retryOptions(RetryOption...)} to customize creation retries.
   *
   * <p>When {@code jobInfo.getJobId()} is {@code null}, each retry generates a new random {@link
   * JobId}. Supplying a {@link JobId} (including {@link JobId#of()}) reuses it across retries. Once
   * a job finishes with an error, its {@link JobId} is terminal, so retry transient job failures by
   * submitting a new {@link JobId} (see <a
   * href="https://docs.cloud.google.com/bigquery/docs/managing-jobs#repeat_jobs">Repeat jobs</a>
   * and <a href="https://docs.cloud.google.com/bigquery/docs/errors">BigQuery error codes</a>).
   *
   * <p>Example of loading a newline-delimited-json file with textual fields from GCS to a table.
   *
   * <pre>{@code
   * String datasetName = "my_dataset_name";
   * String tableName = "my_table_name";
   * String sourceUri = "gs://cloud-samples-data/bigquery/us-states/us-states.json";
   * TableId tableId = TableId.of(datasetName, tableName);
   * // Table field definition
   * Field[] fields = new Field[] { Field.of("name", LegacySQLTypeName.STRING),
   * Field.of("post_abbr", LegacySQLTypeName.STRING) };
   * // Table schema definition
   * Schema schema = Schema.of(fields);
   * LoadJobConfiguration configuration = LoadJobConfiguration.builder(tableId, sourceUri)
   *     .setFormatOptions(FormatOptions.json())
   *     .setCreateDisposition(CreateDisposition.CREATE_IF_NEEDED)
   *     .setSchema(schema).build();
   * // Load the table
   * Job loadJob = bigquery.create(JobInfo.of(configuration));
   * loadJob = loadJob.waitFor();
   * // Check the table
   * System.out.println("State: " + loadJob.getStatus().getState());
   * return ((StandardTableDefinition) bigquery.getTable(tableId).getDefinition()).getNumRows();
   * }</pre>
   *
   * <p>Example of creating a query job.
   *
   * <pre>{@code
   * String query = "SELECT field FROM my_dataset_name.my_table_name";
   * Job job = null;
   * JobConfiguration jobConfiguration = QueryJobConfiguration.of(query);
   * JobInfo jobInfo = JobInfo.of(jobConfiguration);
   * try {
   *   job = bigquery.create(jobInfo);
   * } catch (BigQueryException e) {
   *   // the job was not created
   * }
   * }</pre>
   *
   * @throws BigQueryException upon failure
   */
  Job create(JobInfo jobInfo, JobOption... options);

  /**
   * Creates a new BigQuery query connection used for executing queries (not the same as BigQuery
   * connection properties). It uses the BigQuery Storage Read API for high throughput queries by
   * default.
   *
   * <p>Example of creating a query connection.
   *
   * <pre>{@code
   * ConnectionSettings connectionSettings =
   *     ConnectionSettings.newBuilder()
   *         .setRequestTimeout(10L)
   *         .setMaxResults(100L)
   *         .setUseQueryCache(true)
   *         .build();
   * Connection connection = bigquery.createConnection(connectionSettings);
   * }</pre>
   *
   * @throws BigQueryException upon failure
   * @param connectionSettings
   */
  @BetaApi
  Connection createConnection(@NonNull ConnectionSettings connectionSettings);

  /**
   * Creates a new BigQuery query connection used for executing queries (not the same as BigQuery
   * connection properties). It uses the BigQuery Storage Read API for high throughput queries by
   * default. This overloaded method creates a Connection with default ConnectionSettings for query
   * execution where default values are set for numBufferedRows (20000), useReadApi (true),
   * useLegacySql (false).
   *
   * <p>Example of creating a query connection.
   *
   * <pre>{@code
   * Connection connection = bigquery.createConnection();
   * }</pre>
   *
   * @throws BigQueryException upon failure
   */
  @BetaApi
  Connection createConnection();

  /**
   * Returns the requested dataset or {@code null} if not found.
   *
   * <p>Example of getting a dataset.
   *
   * <pre>{@code
   * String datasetName = "my_dataset";
   * Dataset dataset = bigquery.getDataset(datasetName);
   * }</pre>
   *
   * @throws BigQueryException upon failure
   */
  Dataset getDataset(String datasetId, DatasetOption... options);

  /**
   * Returns the requested dataset or {@code null} if not found.
   *
   * <p>Example of getting a dataset.
   *
   * <pre>{@code
   * String projectId = "my_project_id";
   * String datasetName = "my_dataset_name";
   * DatasetId datasetId = DatasetId.of(projectId, datasetName);
   * Dataset dataset = bigquery.getDataset(datasetId);
   * }</pre>
   *
   * @throws BigQueryException upon failure
   */
  Dataset getDataset(DatasetId datasetId, DatasetOption... options);

  /**
   * Lists the project's datasets. This method returns partial information on each dataset: ({@link
   * DatasetInfo#getDatasetId()}, {@link DatasetInfo#getFriendlyName()} and {@link
   * DatasetInfo#getGeneratedId()}). To get complete information use {@link #getDataset}.
   *
   * <p>Example of listing datasets, specifying the page size.
   *
   * <pre>{@code
   * // List datasets in the default project
   * Page<Dataset> datasets = bigquery.listDatasets(DatasetListOption.pageSize(100));
   * for (Dataset dataset : datasets.iterateAll()) {
   *   // do something with the dataset
   * }
   * }</pre>
   *
   * @throws BigQueryException upon failure
   */
  Page<Dataset> listDatasets(DatasetListOption... options);

  /**
   * Lists the projects accessible to the caller.
   *
   * @param options options for listing projects
   * @return a page of projects
   */
  @BetaApi
  Page<Project> listProjects(ProjectListOption... options);

  /**
   * Lists the datasets in the provided project. This method returns partial information on each
   * dataset: ({@link DatasetInfo#getDatasetId()}, {@link DatasetInfo#getFriendlyName()} and {@link
   * DatasetInfo#getGeneratedId()}). To get complete information use either {@link #getDataset}.
   *
   * <p>Example of listing datasets in a project, specifying the page size.
   *
   * <pre>{@code
   * String projectId = "my_project_id";
   * // List datasets in a specified project
   * Page<Dataset> datasets = bigquery.listDatasets(projectId, DatasetListOption.pageSize(100));
   * for (Dataset dataset : datasets.iterateAll()) {
   *   // do something with the dataset
   * }
   * }</pre>
   *
   * @throws BigQueryException upon failure
   */
  Page<Dataset> listDatasets(String projectId, DatasetListOption... options);

  /**
   * Deletes the requested dataset.
   *
   * <p>Example of deleting a dataset from its id, even if non-empty.
   *
   * <pre>{@code
   * String datasetName = "my_dataset_name";
   * boolean deleted = bigquery.delete(datasetName, DatasetDeleteOption.deleteContents());
   * if (deleted) {
   *   // the dataset was deleted
   * } else {
   *   // the dataset was not found
   * }
   * }</pre>
   *
   * @return {@code true} if dataset was deleted, {@code false} if it was not found
   * @throws BigQueryException upon failure
   */
  boolean delete(String datasetId, DatasetDeleteOption... options);

  /**
   * Deletes the requested dataset.
   *
   * <p>Example of deleting a dataset, even if non-empty.
   *
   * <pre>{@code
   * String projectId = "my_project_id";
   * String datasetName = "my_dataset_name";
   * DatasetId datasetId = DatasetId.of(projectId, datasetName);
   * boolean deleted = bigquery.delete(datasetId, DatasetDeleteOption.deleteContents());
   * if (deleted) {
   *   // the dataset was deleted
   * } else {
   *   // the dataset was not found
   * }
   * }</pre>
   *
   * @return {@code true} if dataset was deleted, {@code false} if it was not found
   * @throws BigQueryException upon failure
   */
  boolean delete(DatasetId datasetId, DatasetDeleteOption... options);

  /**
   * Deletes the requested table.
   *
   * @deprecated Now that BigQuery datasets contain multiple resource types, this invocation is
   *     ambiguous. Please use more strongly typed version of {@code #delete} that leverages an
   *     non-ambiguous resource type identifier such as {@code TableId}.
   * @return {@code true} if table was deleted, {@code false} if it was not found
   * @throws BigQueryException upon failure
   */
  @Deprecated
  boolean delete(String datasetId, String tableId);

  /**
   * Deletes the requested table.
   *
   * <p>Example of deleting a table.
   *
   * <pre>{@code
   * String projectId = "my_project_id";
   * String datasetName = "my_dataset_name";
   * String tableName = "my_table_name";
   * TableId tableId = TableId.of(projectId, datasetName, tableName);
   * boolean deleted = bigquery.delete(tableId);
   * if (deleted) {
   *   // the table was deleted
   * } else {
   *   // the table was not found
   * }
   * }</pre>
   *
   * @return {@code true} if table was deleted, {@code false} if it was not found
   * @throws BigQueryException upon failure
   */
  boolean delete(TableId tableId);

  /**
   * Deletes the requested model.
   *
   * <p>Example of deleting a model.
   *
   * <pre>{@code
   * String projectId = "my_project_id";
   * String datasetName = "my_dataset_name";
   * String modelName = "my_model_name";
   * ModelId modelId = ModelId.of(projectId, datasetName, modelName);
   * boolean deleted = bigquery.delete(modelId);
   * if (deleted) {
   *   // the model was deleted
   * } else {
   *   // the model was not found
   * }
   * }</pre>
   *
   * @return {@code true} if model was deleted, {@code false} if it was not found
   * @throws BigQueryException upon failure
   */
  boolean delete(ModelId modelId);

  /**
   * Deletes the requested routine.
   *
   * <p>Example of deleting a routine.
   *
   * <pre>{@code
   * String projectId = "my_project_id";
   * String datasetId = "my_dataset_id";
   * String routineName = "my_routine_id";
   * RoutineId routineId = RoutineId.of(projectId, datasetId, routineName);
   * boolean deleted = bigquery.delete(routineId);
   * if (deleted) {
   *   // the routine was deleted
   * } else {
   *   // the routine was not found
   * }
   * }</pre>
   *
   * @return {@code true} if routine was deleted, {@code false} if it was not found
   * @throws BigQueryException upon failure
   */
  boolean delete(RoutineId routineId);

  /**
   * Deletes the requested job.
   *
   * @return {@code true} if job was deleted, {@code false} if it was not found
   * @throws BigQueryException upon failure
   */
  boolean delete(JobId jobId);

  /**
   * Updates dataset information.
   *
   * <p>Example of updating a dataset by changing its description.
   *
   * <pre>{@code
   * String datasetName = "my_dataset_name";
   * String newDescription = "new_description";
   * Dataset beforeDataset = bigquery.getDataset(datasetName);
   * DatasetInfo datasetInfo = beforeDataset.toBuilder().setDescription(newDescription).build();
   * Dataset afterDataset = bigquery.update(datasetInfo);
   * }</pre>
   *
   * @throws BigQueryException upon failure
   */
  Dataset update(DatasetInfo datasetInfo, DatasetOption... options);

  /**
   * Updates table information.
   *
   * <p>Example of updating a table by changing its description.
   *
   * <pre>{@code
   * String datasetName = "my_dataset_name";
   * String tableName = "my_table_name";
   * String newDescription = "new_description";
   * Table beforeTable = bigquery.getTable(datasetName, tableName);
   * TableInfo tableInfo = beforeTable.toBuilder().setDescription(newDescription).build();
   * Table afterTable = bigquery.update(tableInfo);
   * }</pre>
   *
   * <p>Example of updating a table by changing its expiration.
   *
   * <pre>{@code
   * String datasetName = "my_dataset_name";
   * String tableName = "my_table_name";
   * Table beforeTable = bigquery.getTable(datasetName, tableName);
   *
   * // Set table to expire 5 days from now.
   * long expirationMillis = DateTime.now().plusDays(5).getMillis();
   * TableInfo tableInfo = beforeTable.toBuilder().setExpirationTime(expirationMillis).build();
   * Table afterTable = bigquery.update(tableInfo);
   * }</pre>
   *
   * @throws BigQueryException upon failure
   */
  Table update(TableInfo tableInfo, TableOption... options);

  /**
   * Updates model information.
   *
   * <p>Example of updating a model by changing its description.
   *
   * <pre>{@code
   * String datasetName = "my_dataset_name";
   * String modelName = "my_model_name";
   * String newDescription = "new_description";
   * Model beforeModel = bigquery.getModel(datasetName, modelName);
   * ModelInfo modelInfo = beforeModel.toBuilder().setDescription(newDescription).build();
   * Model afterModel = bigquery.update(modelInfo);
   * }</pre>
   *
   * <p>Example of updating a model by changing its expiration.
   *
   * <pre>{@code
   * String datasetName = "my_dataset_name";
   * String modelName = "my_model_name";
   * Model beforeModel = bigquery.getModel(datasetName, modelName);
   *
   * // Set model to expire 5 days from now.
   * long expirationMillis = DateTime.now().plusDays(5).getMillis();
   * ModelInfo modelInfo = beforeModel.toBuilder().setExpirationTime(expirationMillis).build();
   * Model afterModel = bigquery.update(modelInfo);
   * }</pre>
   *
   * @throws BigQueryException upon failure
   */
  Model update(ModelInfo modelInfo, ModelOption... options);

  /**
   * Updates routine information.
   *
   * @throws BigQueryException upon failure
   */
  Routine update(RoutineInfo routineInfo, RoutineOption... options);

  /**
   * Returns the requested table or {@code null} if not found.
   *
   * <p>Example of getting a table.
   *
   * <pre>{@code
   * String datasetName = "my_dataset_name";
   * String tableName = "my_table_name";
   * Table table = bigquery.getTable(datasetName, tableName);
   * }</pre>
   *
   * @throws BigQueryException upon failure
   */
  Table getTable(String datasetId, String tableId, TableOption... options);

  /**
   * Returns the requested table or {@code null} if not found.
   *
   * <p>Example of getting a table.
   *
   * <pre>{@code
   * String projectId = "my_project_id";
   * String datasetName = "my_dataset_name";
   * String tableName = "my_table_name";
   * TableId tableId = TableId.of(projectId, datasetName, tableName);
   * Table table = bigquery.getTable(tableId);
   * }</pre>
   *
   * @throws BigQueryException upon failure
   */
  Table getTable(TableId tableId, TableOption... options);

  /**
   * Returns the requested model or {@code null} if not found.
   *
   * @throws BigQueryException upon failure
   */
  Model getModel(String datasetId, String modelId, ModelOption... options);

  /**
   * Returns the requested model or {@code null} if not found.
   *
   * <p>Example of getting a model.
   *
   * <pre>{@code
   * String projectId = "my_project_id";
   * String datasetName = "my_dataset_name";
   * String modelName = "my_model_name";
   * ModelId modelId = ModelId.of(projectId, datasetName, modelName);
   * Model model = bigquery.getModel(modelId);
   * }</pre>
   *
   * @throws BigQueryException upon failure
   */
  Model getModel(ModelId tableId, ModelOption... options);

  /**
   * Returns the requested routine or {@code null} if not found.
   *
   * @throws BigQueryException upon failure
   */
  Routine getRoutine(String datasetId, String routineId, RoutineOption... options);

  /**
   * Returns the requested routine or {@code null} if not found.
   *
   * @throws BigQueryException upon failure
   */
  Routine getRoutine(RoutineId routineId, RoutineOption... options);

  /** Lists the routines in the specified dataset. */
  Page<Routine> listRoutines(String datasetId, RoutineListOption... options);

  /** Lists the routines in the specified dataset. */
  Page<Routine> listRoutines(DatasetId datasetId, RoutineListOption... options);

  /**
   * Lists the tables in the dataset. This method returns partial information on each table: ({@link
   * TableInfo#getTableId()}, {@link TableInfo#getFriendlyName()}, {@link
   * TableInfo#getGeneratedId()} and type, which is part of {@link
   * com.google.cloud.bigquery.TableInfo#getDefinition() TableInfo#getDefinition()}). To get
   * complete information use either {@link #getTable}.
   *
   * <p>Example of listing the tables in a dataset, specifying the page size.
   *
   * <pre>{@code
   * String datasetName = "my_dataset_name";
   * Page<Table> tables = bigquery.listTables(datasetName, TableListOption.pageSize(100));
   * for (Table table : tables.iterateAll()) {
   *   // do something with the table
   * }
   * }</pre>
   *
   * @throws BigQueryException upon failure
   */
  Page<Table> listTables(String datasetId, TableListOption... options);

  /**
   * Lists the tables in the dataset. This method returns partial information on each table: ({@link
   * TableInfo#getTableId()}, {@link TableInfo#getFriendlyName()}, {@link
   * TableInfo#getGeneratedId()} and type, which is part of {@link
   * com.google.cloud.bigquery.TableInfo#getDefinition() TableInfo#getDefinition()}). To get
   * complete information use either {@link #getTable}.
   *
   * <p>Example of listing the tables in a dataset.
   *
   * <pre>{@code
   * String projectId = "my_project_id";
   * String datasetName = "my_dataset_name";
   * DatasetId datasetId = DatasetId.of(projectId, datasetName);
   * Page<Table> tables = bigquery.listTables(datasetId, TableListOption.pageSize(100));
   * for (Table table : tables.iterateAll()) {
   *   // do something with the table
   * }
   * }</pre>
   *
   * @throws BigQueryException upon failure
   */
  Page<Table> listTables(DatasetId datasetId, TableListOption... options);

  /** Lists the models in the dataset. */
  Page<Model> listModels(String datasetId, ModelListOption... options);

  /** Lists the models in the dataset. */
  Page<Model> listModels(DatasetId datasetId, ModelListOption... options);

  /**
   * @param tableId
   * @return A list of the partition ids present in the partitioned table
   */
  List<String> listPartitions(TableId tableId);

  /**
   * Sends an insert all request.
   *
   * <p>Example of inserting rows into a table without running a load job. To prevent duplicate
   * rows, this method does not perform automatic retries unless insert IDs are provided. Transient
   * service errors (such as UNAVAILABLE) may be thrown and should be handled by the caller when
   * insert IDs are not provided.
   *
   * <pre>{@code
   * String datasetName = "my_dataset_name";
   * String tableName = "my_table_name";
   * TableId tableId = TableId.of(datasetName, tableName);
   * // Values of the row to insert
   * Map<String, Object> rowContent = new HashMap<>();
   * rowContent.put("booleanField", true);
   * // Bytes are passed in base64
   * rowContent.put("bytesField", "Cg0NDg0="); // 0xA, 0xD, 0xD, 0xE, 0xD in base64
   * // Records are passed as a map
   * Map<String, Object> recordsContent = new HashMap<>();
   * recordsContent.put("stringField", "Hello, World!");
   * rowContent.put("recordField", recordsContent);
   * InsertAllResponse response = bigquery.insertAll(InsertAllRequest.newBuilder(tableId).addRow("rowId", rowContent)
   *     // More rows can be added in the same RPC by invoking .addRow() on the
   *     // builder
   *     .build());
   * if (response.hasErrors()) {
   *   // If any of the insertions failed, this lets you inspect the errors
   *   for (Entry<Long, List<BigQueryError>> entry : response.getInsertErrors().entrySet()) {
   *     // inspect row error
   *   }
   * }
   * }</pre>
   *
   * @throws BigQueryException upon failure
   */
  InsertAllResponse insertAll(InsertAllRequest request);

  /**
   * Lists the table's rows.
   *
   * <p>Example of listing table rows, specifying the page size.
   *
   * <pre>{@code
   * String datasetName = "my_dataset_name";
   * String tableName = "my_table_name";
   * // This example reads the result 100 rows per RPC call. If there's no need
   * // to limit the number,
   * // simply omit the option.
   * TableResult tableData = bigquery.listTableData(datasetName, tableName, TableDataListOption.pageSize(100));
   * for (FieldValueList row : tableData.iterateAll()) {
   *   // do something with the row
   * }
   * }</pre>
   *
   * @throws BigQueryException upon failure
   */
  TableResult listTableData(String datasetId, String tableId, TableDataListOption... options);

  /**
   * Lists the table's rows.
   *
   * <p>Example of listing table rows, specifying the page size.
   *
   * <pre>{@code
   * String datasetName = "my_dataset_name";
   * String tableName = "my_table_name";
   * TableId tableIdObject = TableId.of(datasetName, tableName);
   * // This example reads the result 100 rows per RPC call. If there's no need
   * // to limit the number,
   * // simply omit the option.
   * TableResult tableData = bigquery.listTableData(tableIdObject, TableDataListOption.pageSize(100));
   * for (FieldValueList row : tableData.iterateAll()) {
   *   // do something with the row
   * }
   * }</pre>
   *
   * @throws BigQueryException upon failure
   */
  TableResult listTableData(TableId tableId, TableDataListOption... options);

  /**
   * Lists the table's rows. If the {@code schema} is not {@code null}, it is available to the
   * {@link FieldValueList} iterated over.
   *
   * <p>Example of listing table rows with schema.
   *
   * <pre>{@code
   * String datasetName = "my_dataset_name";
   * String tableName = "my_table_name";
   * Schema schema = ...;
   * String field = "field";
   * TableResult tableData = bigquery.listTableData(datasetName, tableName, schema);
   * for (FieldValueList row : tableData.iterateAll()) {
   *   row.get(field);
   * }
   * }</pre>
   *
   * @throws BigQueryException upon failure
   */
  TableResult listTableData(
      String datasetId, String tableId, Schema schema, TableDataListOption... options);

  /**
   * Lists the table's rows. If the {@code schema} is not {@code null}, it is available to the
   * {@link FieldValueList} iterated over.
   *
   * <p>Example of listing table rows with schema.
   *
   * <pre>{@code
   * Schema schema = Schema.of(Field.of("word", LegacySQLTypeName.STRING),
   *     Field.of("word_count", LegacySQLTypeName.STRING), Field.of("corpus", LegacySQLTypeName.STRING),
   *     Field.of("corpus_date", LegacySQLTypeName.STRING));
   * TableResult tableData = bigquery.listTableData(TableId.of("bigquery-public-data", "samples", "shakespeare"),
   *     schema);
   * FieldValueList row = tableData.getValues().iterator().next();
   * System.out.println(row.get("word").getStringValue());
   * }</pre>
   *
   * @throws BigQueryException upon failure
   */
  TableResult listTableData(TableId tableId, Schema schema, TableDataListOption... options);

  /**
   * Returns the requested job or {@code null} if not found. If the location of the job is not "US"
   * or "EU", {@link #getJob(JobId, BigQuery.JobOption[])} must be used instead.
   *
   * <p>Example of getting a job.
   *
   * <pre>{@code
   * String jobName = "my_job_name";
   * Job job = bigquery.getJob(jobName);
   * if (job == null) {
   *   // job was not found
   * }
   * }</pre>
   *
   * @throws BigQueryException upon failure
   */
  Job getJob(String jobId, JobOption... options);

  /**
   * Returns the requested job or {@code null} if not found. If the location of the job is not "US"
   * or "EU", the {@code jobId} must specify the job location.
   *
   * <p>Example of getting a job.
   *
   * <pre>{@code
   * String jobName = "my_job_name";
   * JobId jobIdObject = JobId.of(jobName);
   * Job job = bigquery.getJob(jobIdObject);
   * if (job == null) {
   *   // job was not found
   * }
   * }</pre>
   *
   * @throws BigQueryException upon failure
   */
  Job getJob(JobId jobId, JobOption... options);

  /**
   * Lists the jobs.
   *
   * <p>Example of listing jobs, specifying the page size.
   *
   * <pre>{@code
   * Page<Job> jobs = bigquery.listJobs(JobListOption.pageSize(100));
   * for (Job job : jobs.iterateAll()) {
   *   // do something with the job
   * }
   * }</pre>
   *
   * @throws BigQueryException upon failure
   */
  Page<Job> listJobs(JobListOption... options);

  /**
   * Sends a job cancel request. This call will return immediately. The job status can then be
   * checked by using {@link #getJob}.
   *
   * <p>If the location of the job is not "US" or "EU", {@link #cancel(JobId)} must be used instead.
   *
   * <p>Example of cancelling a job.
   *
   * <pre>{@code
   * String jobName = "my_job_name";
   * boolean success = bigquery.cancel(jobName);
   * if (success) {
   *   // job was cancelled
   * } else {
   *   // job was not found
   * }
   * }</pre>
   *
   * @return {@code true} if cancel was requested successfully, {@code false} if the job was not
   *     found
   * @throws BigQueryException upon failure
   */
  boolean cancel(String jobId);

  /**
   * Sends a job cancel request. This call will return immediately. The job status can then be
   * checked using {@link #getJob}.
   *
   * <p>If the location of the job is not "US" or "EU", the {@code jobId} must specify the job
   * location.
   *
   * <p>Example of cancelling a job.
   *
   * <pre>{@code
   * String jobName = "my_job_name";
   * JobId jobId = JobId.of(jobName);
   * boolean success = bigquery.cancel(jobId);
   * if (success) {
   *   // job was cancelled
   * } else {
   *   // job was not found
   * }
   * }</pre>
   *
   * @return {@code true} if cancel was requested successfully, {@code false} if the job was not
   *     found
   * @throws BigQueryException upon failure
   */
  boolean cancel(JobId jobId);

  /**
   * Runs the query associated with the request, using an internally-generated random JobId.
   *
   * <p>If the location of the job is not "US" or "EU", specify the job location via {@link
   * #query(QueryJobConfiguration, JobId, BigQuery.JobOption[])} instead.
   *
   * <p>This method cannot be used in conjuction with {@link QueryJobConfiguration#dryRun()}
   * queries. Since dry-run queries are not actually executed, there's no way to retrieve results.
   *
   * <p>For per-call job creation and polling retry control, submit the job with {@link
   * #create(JobInfo, JobOption...)} and wait with {@link Job#waitFor(BigQueryRetryConfig,
   * RetryOption...)}.
   *
   * <p>Example of running a query.
   *
   * <pre>{@code
   * // BigQuery bigquery = BigQueryOptions.getDefaultInstance().getService();
   * String query = "SELECT corpus FROM `bigquery-public-data.samples.shakespeare` GROUP BY corpus;";
   * QueryJobConfiguration queryConfig = QueryJobConfiguration.newBuilder(query).build();
   *
   * // Print the results.
   * for (FieldValueList row : bigquery.query(queryConfig).iterateAll()) {
   *   for (FieldValue val : row) {
   *     System.out.printf("%s,", val.toString());
   *   }
   *   System.out.printf("\n");
   * }
   * }</pre>
   *
   * @throws BigQueryException upon failure
   * @throws InterruptedException if the current thread gets interrupted while waiting for the query
   *     to complete
   * @throws JobException if the job completes unsuccessfully
   */
  TableResult query(QueryJobConfiguration configuration, JobOption... options)
      throws InterruptedException, JobException;

  /**
   * Runs the query associated with the request, using the given JobId.
   *
   * <p>If the location of the job is not "US" or "EU", the {@code jobId} must specify the job
   * location.
   *
   * <p>This method cannot be used in conjunction with {@link QueryJobConfiguration#dryRun()}
   * queries. Since dry-run queries are not actually executed, there's no way to retrieve results.
   *
   * <p>See {@link #query(QueryJobConfiguration, BigQuery.JobOption[])} for examples on populating a
   * {@link QueryJobConfiguration}.
   *
   * @throws BigQueryException upon failure
   * @throws InterruptedException if the current thread gets interrupted while waiting for the query
   *     to complete
   * @throws JobException if the job completes unsuccessfully
   */
  TableResult query(QueryJobConfiguration configuration, JobId jobId, JobOption... options)
      throws InterruptedException, JobException;

  /**
   * <b>[Beta]</b> Runs the query associated with the request and returns an {@link
   * ArrowQueryResult} yielding Apache Arrow {@code VectorSchemaRoot} batches directly for zero-copy
   * vector access.
   *
   * <p>Callers must manage off-heap native memory by closing the returned {@link ArrowQueryResult}
   * (e.g. via a {@code try-with-resources} block).
   *
   * <p><b>Prerequisite:</b> Requires the BigQuery Storage Read API ({@code
   * bigquerystorage.googleapis.com}) to be enabled on your GCP project.
   *
   * <p><b>JVM Requirements (Java 16+):</b> Apache Arrow uses internal {@code java.nio}
   * DirectByteBuffer access for off-heap buffer management. Applications running on Java 16 or
   * newer must supply the following JVM argument:
   *
   * <pre>{@code
   * --add-opens=java.base/java.nio=org.apache.arrow.memory.core,ALL-UNNAMED
   * }</pre>
   *
   * @param configuration the query configuration
   * @param options query options
   * @return an {@link ArrowQueryResult} streaming Arrow vectors
   * @throws BigQueryException upon failure
   * @throws InterruptedException if the current thread gets interrupted while waiting for the query
   *     to complete
   * @throws JobException if the job completes unsuccessfully
   */
  @BetaApi
  default ArrowQueryResult queryArrow(QueryJobConfiguration configuration, JobOption... options)
      throws InterruptedException, JobException {
    throw new UnsupportedOperationException("queryArrow is not implemented");
  }

  /**
   * <b>[Beta]</b> Runs the query associated with the request, using the given JobId, and returns an
   * {@link ArrowQueryResult} yielding Apache Arrow {@code VectorSchemaRoot} batches directly for
   * zero-copy vector access.
   *
   * <p>Callers must manage off-heap native memory by closing the returned {@link ArrowQueryResult}
   * (e.g. via a {@code try-with-resources} block).
   *
   * <p><b>Prerequisite:</b> Requires the BigQuery Storage Read API ({@code
   * bigquerystorage.googleapis.com}) to be enabled on your GCP project.
   *
   * <p><b>JVM Requirements (Java 16+):</b> Apache Arrow uses internal {@code java.nio}
   * DirectByteBuffer access for off-heap buffer management. Applications running on Java 16 or
   * newer must supply the following JVM argument:
   *
   * <pre>{@code
   * --add-opens=java.base/java.nio=org.apache.arrow.memory.core,ALL-UNNAMED
   * }</pre>
   *
   * @param configuration the query configuration
   * @param jobId the job ID to use
   * @param options query options
   * @return an {@link ArrowQueryResult} streaming Arrow vectors
   * @throws BigQueryException upon failure
   * @throws InterruptedException if the current thread gets interrupted while waiting for the query
   *     to complete
   * @throws JobException if the job completes unsuccessfully
   */
  @BetaApi
  default ArrowQueryResult queryArrow(
      QueryJobConfiguration configuration, JobId jobId, JobOption... options)
      throws InterruptedException, JobException {
    throw new UnsupportedOperationException("queryArrow is not implemented");
  }

  /**
   * Starts the query associated with the request, using the given JobId. It returns either
   * TableResult for quick queries or Job object for long-running queries.
   *
   * <p>If the location of the job is not "US" or "EU", the {@code jobId} must specify the job
   * location.
   *
   * <p>This method cannot be used in conjunction with {@link QueryJobConfiguration#dryRun()}
   * queries. Since dry-run queries are not actually executed, there's no way to retrieve results.
   *
   * <p>See {@link #query(QueryJobConfiguration, BigQuery.JobOption[])} for examples on populating a
   * {@link QueryJobConfiguration}.
   *
   * @throws BigQueryException upon failure
   * @throws InterruptedException if the current thread gets interrupted while waiting for the query
   *     to complete
   * @throws JobException if the job completes unsuccessfully
   */
  Object queryWithTimeout(
      QueryJobConfiguration configuration, JobId jobId, Long timeoutMs, JobOption... options)
      throws InterruptedException, JobException;

  /**
   * Returns results of the query associated with the provided job.
   *
   * <p>Users are encouraged to use {@link Job#getQueryResults(QueryResultsOption...)} instead.
   */
  @InternalApi
  QueryResponse getQueryResults(JobId jobId, QueryResultsOption... options);

  /**
   * Returns a channel to write data to be inserted into a BigQuery table. Data format and other
   * options can be configured using the {@link WriteChannelConfiguration} parameter. If the job is
   * not in "US" or "EU", {@link #writer(JobId, WriteChannelConfiguration)} must be used instead.
   *
   * <p>Example of creating a channel with which to write to a table.
   *
   * <pre>{@code
   * String datasetName = "my_dataset_name";
   * String tableName = "my_table_name";
   * String csvData = "StringValue1\nStringValue2\n";
   * TableId tableId = TableId.of(datasetName, tableName);
   * WriteChannelConfiguration writeChannelConfiguration = WriteChannelConfiguration.newBuilder(tableId)
   *     .setFormatOptions(FormatOptions.csv()).build();
   * TableDataWriteChannel writer = bigquery.writer(writeChannelConfiguration);
   * // Write data to writer
   * try {
   *   writer.write(ByteBuffer.wrap(csvData.getBytes(Charsets.UTF_8)));
   * } finally {
   *   writer.close();
   * }
   * // Get load job
   * Job job = writer.getJob();
   * job = job.waitFor();
   * LoadStatistics stats = job.getStatistics();
   * return stats.getOutputRows();
   * }</pre>
   *
   * <p>Example of writing a local file to a table.
   *
   * <pre>{@code
   * String datasetName = "my_dataset_name";
   * String tableName = "my_table_name";
   * Path csvPath = FileSystems.getDefault().getPath(".", "my-data.csv");
   * String location = "us";
   * TableId tableId = TableId.of(datasetName, tableName);
   * WriteChannelConfiguration writeChannelConfiguration = WriteChannelConfiguration.newBuilder(tableId)
   *     .setFormatOptions(FormatOptions.csv()).build();
   * // The location must be specified; other fields can be auto-detected.
   * JobId jobId = JobId.newBuilder().setLocation(location).build();
   * TableDataWriteChannel writer = bigquery.writer(jobId, writeChannelConfiguration);
   * // Write data to writer
   * try (OutputStream stream = Channels.newOutputStream(writer)) {
   *   Files.copy(csvPath, stream);
   * }
   * // Get load job
   * Job job = writer.getJob();
   * job = job.waitFor();
   * LoadStatistics stats = job.getStatistics();
   * return stats.getOutputRows();
   * }</pre>
   *
   * @throws BigQueryException upon failure
   */
  TableDataWriteChannel writer(WriteChannelConfiguration writeChannelConfiguration);

  /**
   * Returns a channel to write data to be inserted into a BigQuery table. Data format and other
   * options can be configured using the {@link WriteChannelConfiguration} parameter. If the job is
   * not in "US" or "EU", the {@code jobId} must contain the location of the job.
   *
   * <p>Example of creating a channel with which to write to a table.
   *
   * <pre>{@code
   * String datasetName = "my_dataset_name";
   * String tableName = "my_table_name";
   * String csvData = "StringValue1\nStringValue2\n";
   * String location = "us";
   * TableId tableId = TableId.of(datasetName, tableName);
   * WriteChannelConfiguration writeChannelConfiguration = WriteChannelConfiguration.newBuilder(tableId)
   *     .setFormatOptions(FormatOptions.csv()).build();
   * // The location must be specified; other fields can be auto-detected.
   * JobId jobId = JobId.newBuilder().setLocation(location).build();
   * TableDataWriteChannel writer = bigquery.writer(jobId, writeChannelConfiguration);
   * // Write data to writer
   * try {
   *   writer.write(ByteBuffer.wrap(csvData.getBytes(Charsets.UTF_8)));
   * } finally {
   *   writer.close();
   * }
   * // Get load job
   * Job job = writer.getJob();
   * job = job.waitFor();
   * LoadStatistics stats = job.getStatistics();
   * return stats.getOutputRows();
   * }</pre>
   */
  TableDataWriteChannel writer(JobId jobId, WriteChannelConfiguration writeChannelConfiguration);

  /** Gets the IAM policy for a specified table. */
  Policy getIamPolicy(TableId tableId, IAMOption... options);

  /** Sets the IAM policy for a specified table. */
  Policy setIamPolicy(TableId tableId, Policy policy, IAMOption... options);

  /**
   * Tests whether the caller holds specific permissions on a BigQuery table. The returned list
   * represents the subset of granted permissions.
   */
  List<String> testIamPermissions(TableId table, List<String> permissions, IAMOption... options);

  /**
   * Closes any background resources and transport channels held by this service.
   *
   * <p>The default implementation does nothing. Implementations that manage background resources
   * (such as gRPC channels or storage clients) should override this method to release them
   * deterministically.
   */
  @Override
  default void close() {}
}

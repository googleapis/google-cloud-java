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

import static com.google.cloud.bigquery.PolicyHelper.convertFromApiPolicy;
import static com.google.cloud.bigquery.PolicyHelper.convertToApiPolicy;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;
import static java.net.HttpURLConnection.HTTP_NOT_FOUND;

import com.google.api.core.BetaApi;
import com.google.api.core.InternalApi;
import com.google.api.gax.core.FixedCredentialsProvider;
import com.google.api.gax.core.NoCredentialsProvider;
import com.google.api.gax.paging.Page;
import com.google.api.gax.retrying.RetrySettings;
import com.google.api.gax.rpc.HeaderProvider;
import com.google.api.gax.rpc.NoHeaderProvider;
import com.google.api.gax.rpc.ServerStream;
import com.google.api.services.bigquery.model.ErrorProto;
import com.google.api.services.bigquery.model.GetQueryResultsResponse;
import com.google.api.services.bigquery.model.ProjectList;
import com.google.api.services.bigquery.model.QueryRequest;
import com.google.api.services.bigquery.model.TableDataInsertAllRequest;
import com.google.api.services.bigquery.model.TableDataInsertAllRequest.Rows;
import com.google.api.services.bigquery.model.TableDataInsertAllResponse;
import com.google.api.services.bigquery.model.TableDataList;
import com.google.api.services.bigquery.model.TableRow;
import com.google.api.services.bigquery.model.TableSchema;
import com.google.cloud.BaseService;
import com.google.cloud.PageImpl;
import com.google.cloud.PageImpl.NextPageFetcher;
import com.google.cloud.Policy;
import com.google.cloud.RetryOption;
import com.google.cloud.Tuple;
import com.google.cloud.bigquery.BigQueryRetryHelper.BigQueryRetryHelperException;
import com.google.cloud.bigquery.InsertAllRequest.RowToInsert;
import com.google.cloud.bigquery.JobStatistics.QueryStatistics.StatementType;
import com.google.cloud.bigquery.JobStatistics.SessionInfo;
import com.google.cloud.bigquery.spi.v2.BigQueryRpc;
import com.google.cloud.bigquery.spi.v2.HttpBigQueryRpc;
import com.google.cloud.bigquery.storage.v1.BigQueryReadClient;
import com.google.cloud.bigquery.storage.v1.BigQueryReadSettings;
import com.google.cloud.bigquery.storage.v1.CreateReadSessionRequest;
import com.google.cloud.bigquery.storage.v1.DataFormat;
import com.google.cloud.bigquery.storage.v1.ReadRowsRequest;
import com.google.cloud.bigquery.storage.v1.ReadRowsResponse;
import com.google.cloud.bigquery.storage.v1.ReadSession;
import com.google.common.annotations.VisibleForTesting;
import com.google.common.base.Function;
import com.google.common.base.Strings;
import com.google.common.base.Supplier;
import com.google.common.collect.FluentIterable;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.Iterables;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import io.opentelemetry.api.common.Attributes;
import io.opentelemetry.api.trace.Span;
import io.opentelemetry.context.Scope;
import java.io.IOException;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.concurrent.Callable;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.checkerframework.checker.nullness.qual.NonNull;

final class BigQueryImpl extends BaseService<BigQueryOptions> implements BigQuery {

  private static class ProjectPageFetcher implements NextPageFetcher<Project> {

    private static final long serialVersionUID = 1L;
    private final Map<BigQueryRpc.Option, ?> requestOptions;
    private final BigQueryOptions serviceOptions;

    ProjectPageFetcher(
        BigQueryOptions serviceOptions, String cursor, Map<BigQueryRpc.Option, ?> optionMap) {
      this.requestOptions =
          PageImpl.nextRequestOptions(BigQueryRpc.Option.PAGE_TOKEN, cursor, optionMap);
      this.serviceOptions = serviceOptions;
    }

    @Override
    public Page<Project> getNextPage() {
      return listProjects(serviceOptions, requestOptions);
    }
  }

  private static class DatasetPageFetcher implements NextPageFetcher<Dataset> {

    private static final long serialVersionUID = -3057564042439021278L;
    private final Map<BigQueryRpc.Option, ?> requestOptions;
    private final BigQueryOptions serviceOptions;
    private final String projectId;

    DatasetPageFetcher(
        String projectId,
        BigQueryOptions serviceOptions,
        String cursor,
        Map<BigQueryRpc.Option, ?> optionMap) {
      this.projectId = projectId;
      this.requestOptions =
          PageImpl.nextRequestOptions(BigQueryRpc.Option.PAGE_TOKEN, cursor, optionMap);
      this.serviceOptions = serviceOptions;
    }

    @Override
    public Page<Dataset> getNextPage() {
      return listDatasets(projectId, serviceOptions, requestOptions);
    }
  }

  private static class TablePageFetcher implements NextPageFetcher<Table> {

    private static final long serialVersionUID = 8611248840504201187L;
    private final Map<BigQueryRpc.Option, ?> requestOptions;
    private final BigQueryOptions serviceOptions;
    private final DatasetId datasetId;

    TablePageFetcher(
        DatasetId datasetId,
        BigQueryOptions serviceOptions,
        String cursor,
        Map<BigQueryRpc.Option, ?> optionMap) {
      this.requestOptions =
          PageImpl.nextRequestOptions(BigQueryRpc.Option.PAGE_TOKEN, cursor, optionMap);
      this.serviceOptions = serviceOptions;
      this.datasetId = datasetId;
    }

    @Override
    public Page<Table> getNextPage() {
      return listTables(datasetId, serviceOptions, requestOptions);
    }
  }

  private static class ModelPageFetcher implements NextPageFetcher<Model> {

    private static final long serialVersionUID = 8611248811504201187L;
    private final Map<BigQueryRpc.Option, ?> requestOptions;
    private final BigQueryOptions serviceOptions;
    private final DatasetId datasetId;

    ModelPageFetcher(
        DatasetId datasetId,
        BigQueryOptions serviceOptions,
        String cursor,
        Map<BigQueryRpc.Option, ?> optionMap) {
      this.requestOptions =
          PageImpl.nextRequestOptions(BigQueryRpc.Option.PAGE_TOKEN, cursor, optionMap);
      this.serviceOptions = serviceOptions;
      this.datasetId = datasetId;
    }

    @Override
    public Page<Model> getNextPage() {
      return listModels(datasetId, serviceOptions, requestOptions);
    }
  }

  private static class RoutinePageFetcher implements NextPageFetcher<Routine> {

    private static final long serialVersionUID = 8611242311504201187L;
    private final Map<BigQueryRpc.Option, ?> requestOptions;
    private final BigQueryOptions serviceOptions;
    private final DatasetId datasetId;

    RoutinePageFetcher(
        DatasetId datasetId,
        BigQueryOptions serviceOptions,
        String cursor,
        Map<BigQueryRpc.Option, ?> optionMap) {
      this.requestOptions =
          PageImpl.nextRequestOptions(BigQueryRpc.Option.PAGE_TOKEN, cursor, optionMap);
      this.serviceOptions = serviceOptions;
      this.datasetId = datasetId;
    }

    @Override
    public Page<Routine> getNextPage() {
      return listRoutines(datasetId, serviceOptions, requestOptions);
    }
  }

  private static class JobPageFetcher implements NextPageFetcher<Job> {

    private static final long serialVersionUID = 8536533282558245472L;
    private final Map<BigQueryRpc.Option, ?> requestOptions;
    private final BigQueryOptions serviceOptions;

    JobPageFetcher(
        BigQueryOptions serviceOptions, String cursor, Map<BigQueryRpc.Option, ?> optionMap) {
      this.requestOptions =
          PageImpl.nextRequestOptions(BigQueryRpc.Option.PAGE_TOKEN, cursor, optionMap);
      this.serviceOptions = serviceOptions;
    }

    @Override
    public Page<Job> getNextPage() {
      return listJobs(serviceOptions, requestOptions);
    }
  }

  private static class TableDataPageFetcher implements NextPageFetcher<FieldValueList> {

    private static final long serialVersionUID = -8501991114794410114L;
    private final Map<BigQueryRpc.Option, ?> requestOptions;
    private final BigQueryOptions serviceOptions;
    private final TableId table;
    private final Schema schema;

    TableDataPageFetcher(
        TableId table,
        Schema schema,
        BigQueryOptions serviceOptions,
        String cursor,
        Map<BigQueryRpc.Option, ?> optionMap) {
      this.requestOptions =
          PageImpl.nextRequestOptions(BigQueryRpc.Option.PAGE_TOKEN, cursor, optionMap);
      this.serviceOptions = serviceOptions;
      this.table = table;
      this.schema = schema;
    }

    @Override
    public Page<FieldValueList> getNextPage() {
      return listTableData(table, schema, serviceOptions, requestOptions).x();
    }
  }

  private class QueryPageFetcher implements NextPageFetcher<FieldValueList> {

    private static final long serialVersionUID = -8501991114794410114L;
    private final Map<BigQueryRpc.Option, ?> requestOptions;
    private final BigQueryOptions serviceOptions;
    private final JobId jobId;
    private TableId table;
    private final Schema schema;

    QueryPageFetcher(
        JobId jobId,
        Schema schema,
        BigQueryOptions serviceOptions,
        String cursor,
        Map<BigQueryRpc.Option, ?> optionMap) {
      this.requestOptions =
          PageImpl.nextRequestOptions(BigQueryRpc.Option.PAGE_TOKEN, cursor, optionMap);
      this.serviceOptions = serviceOptions;
      this.jobId = jobId;
      this.schema = schema;
    }

    @Override
    public Page<FieldValueList> getNextPage() {
      // Lazily resolve the destination table on the first getNextPage() call rather than in the
      // constructor. All first-page rows and metadata on TableResult are already populated from
      // QueryResponse (jobs.query), and the destination table is only ever used here to call
      // listTableData() for subsequent pages. Deferring getJob(jobId) is therefore behaviorally
      // identical when iterating multiple pages while avoiding an unused blocking jobs.get RPC
      // when only the first page is consumed.
      //
      // Historically, getNextPage() also polled job.reload() with a 5s sleep until State.DONE
      // (from before queryRpc() checked results.getJobComplete()). Because QueryPageFetcher is
      // only created when results.getJobComplete() is true, the job is already complete and does
      // not need status polling.
      if (table == null) {
        Job job = getJob(jobId);
        table = ((QueryJobConfiguration) job.getConfiguration()).getDestinationTable();
      }
      return listTableData(table, schema, serviceOptions, requestOptions).x();
    }
  }

  /**
   * NextPageFetcher implementation for queries returning results in Arrow format. Reads subsequent
   * pages from the job's default gRPC storage read stream. Rows are buffered and converted on
   * demand from Arrow record batches into FieldValueList instances in batches up to {@code
   * pageSize}.
   *
   * <p>Note: Neither {@link Page} nor {@link TableResult} implements {@link AutoCloseable}. The
   * underlying gRPC stream is automatically canceled and resources released when iteration reaches
   * the end (or maximum results requested) or when an error occurs. Callers that do not iterate to
   * completion rely on server-side stream timeouts and garbage collection to release stream
   * resources.
   */
  static class ArrowQueryPageFetcher implements NextPageFetcher<FieldValueList> {
    private static final long serialVersionUID = 1L;
    private static final long DEFAULT_PAGE_SIZE = 10000L;

    private final JobId jobId;
    private final String customStreamName;
    private final Schema schema;
    private final byte[] arrowSchemaBytes;
    private final BigQueryOptions serviceOptions;
    private final long maxResults;
    private final long pageSize;
    private final Map<BigQueryRpc.Option, ?> optionsMap;

    private transient org.apache.arrow.vector.types.pojo.Schema arrowSchemaPojo;
    private transient BigQueryReadClient bqReadClient;
    private transient ServerStream<ReadRowsResponse> stream;
    private transient Iterator<ReadRowsResponse> streamIterator;
    private transient Queue<FieldValueList> buffer = new ArrayDeque<>();
    private long totalRowsReturned = 0L;
    private boolean streamClosed = false;

    ArrowQueryPageFetcher(
        JobId jobId,
        Schema schema,
        byte[] arrowSchemaBytes,
        org.apache.arrow.vector.types.pojo.Schema arrowSchemaPojo,
        BigQueryOptions serviceOptions,
        long initialRowOffset,
        Long maxResults,
        Map<BigQueryRpc.Option, ?> optionsMap) {
      this(
          jobId,
          null,
          schema,
          arrowSchemaBytes,
          arrowSchemaPojo,
          serviceOptions,
          initialRowOffset,
          maxResults,
          optionsMap);
    }

    ArrowQueryPageFetcher(
        JobId jobId,
        String customStreamName,
        Schema schema,
        byte[] arrowSchemaBytes,
        org.apache.arrow.vector.types.pojo.Schema arrowSchemaPojo,
        BigQueryOptions serviceOptions,
        long initialRowOffset,
        Long maxResults,
        Map<BigQueryRpc.Option, ?> optionsMap) {
      this.jobId = jobId;
      this.customStreamName = customStreamName;
      this.schema = schema;
      this.arrowSchemaBytes = arrowSchemaBytes;
      this.arrowSchemaPojo = arrowSchemaPojo;
      this.serviceOptions = serviceOptions;
      this.totalRowsReturned = initialRowOffset;
      this.maxResults = maxResults != null ? maxResults : Long.MAX_VALUE;
      this.optionsMap = optionsMap;
      Number optionPageSize =
          optionsMap != null ? (Number) optionsMap.get(BigQueryRpc.Option.MAX_RESULTS) : null;
      this.pageSize =
          optionPageSize != null && optionPageSize.longValue() > 0
              ? optionPageSize.longValue()
              : DEFAULT_PAGE_SIZE;
    }

    @Override
    public Page<FieldValueList> getNextPage() {
      // Re-initialize transient buffer if the page fetcher was deserialized.
      if (buffer == null) {
        buffer = new ArrayDeque<>();
      }
      if (streamClosed || totalRowsReturned >= maxResults) {
        return null;
      }

      List<FieldValueList> rowBatch = new ArrayList<>((int) Math.min(pageSize, 10000L));

      try {
        // Resolve job location in order: JobId location -> BigQueryOptions location -> "US"
        // default.
        // The Storage Read API stream resource name requires a location component (e.g.
        // projects/{project}/locations/{location}/jobs/{job}/streams/_default). If no specific
        // location was provided on the job or service options, defaulting to "US" (the standard
        // BigQuery default multi-region) allows queries created without an explicit location
        // to stream results from default datasets without failing.
        String location = jobId.getLocation();
        if (location == null) {
          location = serviceOptions.getLocation();
        }
        if (location == null) {
          location = "US";
        }

        if (streamIterator == null) {
          if (bqReadClient == null) {
            BigQuery service = serviceOptions.getService();
            if (!(service instanceof BigQueryImpl)) {
              // Arrow pagination relies on BigQueryImpl to manage and cache the underlying
              // BigQueryReadClient across page fetches. Custom BigQuery implementations that do
              // not extend BigQueryImpl cannot provide the managed gRPC storage read client.
              throw new IllegalStateException(
                  "Arrow query result pagination requires an instance of BigQueryImpl to manage"
                      + " BigQueryReadClient lifecycle");
            }
            bqReadClient = ((BigQueryImpl) service).getBigQueryReadClient(location);
          }

          String streamName;
          if (customStreamName != null) {
            streamName = customStreamName;
          } else {
            // Construct the default stream path for reading job query results via Storage Read API.
            streamName =
                String.format(
                    "projects/%s/locations/%s/jobs/%s/streams/_default",
                    jobId.getProject() != null ? jobId.getProject() : serviceOptions.getProjectId(),
                    location,
                    jobId.getJob());
          }

          ReadRowsRequest readRowsRequest =
              ReadRowsRequest.newBuilder()
                  .setReadStream(streamName)
                  .setOffset(totalRowsReturned)
                  .build();

          // Open the server-streaming RPC and obtain the response iterator.
          stream = bqReadClient.readRowsCallable().call(readRowsRequest);
          streamIterator = stream.iterator();
        }

        // Lazily deserialize the Arrow schema from serialized bytes on the first page fetch (e.g.,
        // after fetcher deserialization) and cache the POJO schema for subsequent batches.
        if (arrowSchemaPojo == null && arrowSchemaBytes != null) {
          arrowSchemaPojo = ArrowDeserializer.deserializeSchema(arrowSchemaBytes);
        }

        boolean hasMore =
            ArrowDeserializer.loadArrowRows(
                streamIterator,
                arrowSchemaPojo,
                schema,
                rowBatch,
                buffer,
                pageSize,
                totalRowsReturned,
                maxResults);

        // If no rows were read (e.g., EOF reached on an empty stream or after all results
        // were exhausted), terminate pagination. Note: when hasMore is false, rowBatch may
        // still contain the final page of data to return, so we only return null if rowBatch
        // is empty.
        if (rowBatch.isEmpty()) {
          streamClosed = true;
          closeClient();
          return null;
        }

        totalRowsReturned += rowBatch.size();

        // Generate nextPageToken only if there are more rows in the stream and maxResults
        // has not been reached. Otherwise, close the stream early to free resources.
        String nextPageToken = null;
        if (hasMore && totalRowsReturned < maxResults) {
          nextPageToken = String.valueOf(totalRowsReturned);
        } else {
          streamClosed = true;
          closeClient();
        }

        return new PageImpl<>(this, nextPageToken, rowBatch);

      } catch (BigQueryException e) {
        streamClosed = true;
        closeClient();
        throw e;
      } catch (Exception e) {
        streamClosed = true;
        closeClient();
        throw new BigQueryException(0, "Failed to read Arrow rows from storage stream", e);
      }
    }

    /**
     * Cancels the active Storage Read API server stream (if any) and clears transient references so
     * gRPC stream resources can be reclaimed immediately.
     */
    private void closeClient() {
      if (stream != null) {
        try {
          stream.cancel();
        } catch (Exception e) {
          // Ignore cancellation exceptions during teardown
        }
      }
      bqReadClient = null;
      streamIterator = null;
      stream = null;
    }
  }

  private static final int MAX_CACHED_READ_CLIENTS = 100;

  private transient ConcurrentHashMap<String, BigQueryReadClient> bqReadClients;
  private transient boolean isGlobalClientUserProvided;
  private transient volatile boolean closed = false;

  /**
   * Lazily creates or retrieves the shared {@link BigQueryReadClient} instance used for streaming
   * Arrow query results, reusing credentials and channel configuration from this {@link
   * BigQueryImpl}.
   *
   * @return the active BigQueryReadClient instance
   * @throws BigQueryException if initializing the storage read client fails
   */
  BigQueryReadClient getBigQueryReadClient() {
    return getBigQueryReadClient(getOptions().getLocation());
  }

  /**
   * Lazily creates or retrieves the shared {@link BigQueryReadClient} instance for the specified
   * location used for streaming Arrow query results, reusing credentials and channel configuration
   * from this {@link BigQueryImpl}.
   *
   * @param location the regional location of the dataset/query
   * @return the active BigQueryReadClient instance
   * @throws BigQueryException if initializing the storage read client fails
   */
  BigQueryReadClient getBigQueryReadClient(String location) {
    if (closed) {
      throw new IllegalStateException("BigQuery service has been closed");
    }
    String cacheKey = location != null ? location.toLowerCase() : "global";
    if (bqReadClients == null) {
      synchronized (this) {
        if (bqReadClients == null) {
          bqReadClients = new ConcurrentHashMap<>();
        }
      }
    }
    BigQueryReadClient client = bqReadClients.get(cacheKey);
    if (client == null && isGlobalClientUserProvided) {
      client = bqReadClients.get("global");
    }
    if (client != null) {
      return client;
    }
    synchronized (this) {
      if (closed) {
        throw new IllegalStateException("BigQuery service has been closed");
      }
      client = bqReadClients.get(cacheKey);
      if (client == null && isGlobalClientUserProvided) {
        client = bqReadClients.get("global");
      }
      if (client == null) {
        BigQueryReadSettings.Builder settingsBuilder = BigQueryReadSettings.newBuilder();
        configureReadSettings(settingsBuilder, getOptions());
        try {
          client = BigQueryReadClient.create(settingsBuilder.build());
          if (closed) {
            client.close();
            throw new IllegalStateException("BigQuery service has been closed");
          }
          if (bqReadClients.size() < MAX_CACHED_READ_CLIENTS) {
            bqReadClients.put(cacheKey, client);
          }
        } catch (IOException e) {
          throw new BigQueryException(
              0, "Failed to initialize BigQueryReadClient for location " + location, e);
        }
      }
      return client;
    }
  }

  void setBigQueryReadClient(BigQueryReadClient client) {
    setBigQueryReadClient(null, client);
  }

  void setBigQueryReadClient(String location, BigQueryReadClient client) {
    String cacheKey = location != null ? location.toLowerCase() : "global";
    if (bqReadClients == null) {
      synchronized (this) {
        if (bqReadClients == null) {
          bqReadClients = new ConcurrentHashMap<>();
        }
      }
    }
    bqReadClients.put(cacheKey, client);
    if ("global".equals(cacheKey)) {
      isGlobalClientUserProvided = true;
    }
  }

  /**
   * Closes any background resources and transport channels held by this {@link BigQueryImpl},
   * including the underlying {@link BigQueryReadClient} instances used for Arrow query streaming.
   */
  @Override
  public void close() {
    synchronized (this) {
      if (closed) {
        return;
      }
      closed = true;
    }
    if (bqReadClients != null) {
      for (BigQueryReadClient client : bqReadClients.values()) {
        try {
          client.close();
        } catch (Exception e) {
          // Ignore exceptions during teardown
        }
      }
      bqReadClients.clear();
    }
  }

  /**
   * Configures a {@link BigQueryReadSettings.Builder} with credentials, header provider, and
   * universe domain mapped from the given {@link BigQueryOptions}.
   *
   * @param settingsBuilder the builder to configure
   * @param options the source BigQueryOptions
   */
  private static void configureReadSettings(
      BigQueryReadSettings.Builder settingsBuilder, BigQueryOptions options) {
    if (options.getCredentials() != null) {
      settingsBuilder.setCredentialsProvider(
          FixedCredentialsProvider.create(options.getCredentials()));
    } else {
      settingsBuilder.setCredentialsProvider(NoCredentialsProvider.create());
    }
    HeaderProvider headerProvider = options.getMergedHeaderProvider(new NoHeaderProvider());
    if (headerProvider != null) {
      settingsBuilder.setHeaderProvider(headerProvider);
    }
    if (options.getUniverseDomain() != null) {
      settingsBuilder.setUniverseDomain(options.getUniverseDomain());
    }
  }

  private final HttpBigQueryRpc bigQueryRpc;

  private static final BigQueryRetryConfig EMPTY_RETRY_CONFIG =
      BigQueryRetryConfig.newBuilder().build();

  private static final BigQueryRetryConfig DEFAULT_RETRY_CONFIG =
      BigQueryRetryConfig.newBuilder()
          .retryOnMessage(BigQueryErrorMessages.RATE_LIMIT_EXCEEDED_MSG)
          .retryOnMessage(BigQueryErrorMessages.JOB_RATE_LIMIT_EXCEEDED_MSG)
          .retryOnRegEx(BigQueryErrorMessages.RetryRegExPatterns.RATE_LIMIT_EXCEEDED_REGEX)
          .build(); // retry config with Error Messages and RegEx for RateLimitExceeded Error

  BigQueryImpl(BigQueryOptions options) {
    super(options);
    bigQueryRpc = options.getBigQueryRpcV2();
  }

  @Override
  public Dataset create(DatasetInfo datasetInfo, DatasetOption... options) {
    final com.google.api.services.bigquery.model.Dataset datasetPb =
        datasetInfo
            .setProjectId(
                Strings.isNullOrEmpty(datasetInfo.getDatasetId().getProject())
                    ? getOptions().getProjectId()
                    : datasetInfo.getDatasetId().getProject())
            .toPb();
    final Map<BigQueryRpc.Option, ?> optionsMap = optionMap(options);
    Span datasetCreate = null;
    if (getOptions().isOpenTelemetryTracingEnabled()
        && getOptions().getOpenTelemetryTracer() != null) {
      datasetCreate =
          getOptions()
              .getOpenTelemetryTracer()
              .spanBuilder("com.google.cloud.bigquery.BigQuery.createDataset")
              .setAllAttributes(datasetInfo.getOtelAttributes())
              .setAllAttributes(otelAttributesFromOptions(options))
              .startSpan();
    }
    try (Scope datasetCreateScope = datasetCreate != null ? datasetCreate.makeCurrent() : null) {
      return Dataset.fromPb(
          this,
          BigQueryRetryHelper.runWithRetries(
              new Callable<com.google.api.services.bigquery.model.Dataset>() {
                @Override
                public com.google.api.services.bigquery.model.Dataset call() throws IOException {
                  return bigQueryRpc.createSkipExceptionTranslation(datasetPb, optionsMap);
                }
              },
              getOptions().getRetrySettings(),
              getOptions().getResultRetryAlgorithm(),
              getOptions().getClock(),
              EMPTY_RETRY_CONFIG,
              getOptions().isOpenTelemetryTracingEnabled(),
              getOptions().getOpenTelemetryTracer()));
    } catch (BigQueryRetryHelperException e) {
      throw BigQueryException.translateAndThrow(e);
    } finally {
      if (datasetCreate != null) {
        datasetCreate.end();
      }
    }
  }

  @Override
  @BetaApi
  public Page<Project> listProjects(ProjectListOption... options) {
    Span projectsList = null;
    if (getOptions().isOpenTelemetryTracingEnabled()
        && getOptions().getOpenTelemetryTracer() != null) {
      projectsList =
          getOptions()
              .getOpenTelemetryTracer()
              .spanBuilder("com.google.cloud.bigquery.BigQuery.listProjects")
              .setAllAttributes(otelAttributesFromOptions(options))
              .startSpan();
    }
    try (Scope projectsListScope = projectsList != null ? projectsList.makeCurrent() : null) {
      return listProjects(getOptions(), optionMap(options));
    } finally {
      if (projectsList != null) {
        projectsList.end();
      }
    }
  }

  private static Page<Project> listProjects(
      final BigQueryOptions serviceOptions, final Map<BigQueryRpc.Option, ?> optionsMap) {
    try {
      Tuple<String, Iterable<ProjectList.Projects>> result =
          BigQueryRetryHelper.runWithRetries(
              new Callable<Tuple<String, Iterable<ProjectList.Projects>>>() {
                @Override
                public Tuple<String, Iterable<ProjectList.Projects>> call() {
                  return serviceOptions.getBigQueryRpcV2().listProjects(optionsMap);
                }
              },
              serviceOptions.getRetrySettings(),
              serviceOptions.getResultRetryAlgorithm(),
              serviceOptions.getClock(),
              EMPTY_RETRY_CONFIG,
              serviceOptions.isOpenTelemetryTracingEnabled(),
              serviceOptions.getOpenTelemetryTracer());
      String nextPageToken = result.x();
      Iterable<Project> projects =
          Iterables.transform(
              result.y() != null ? result.y() : ImmutableList.<ProjectList.Projects>of(),
              new Function<ProjectList.Projects, Project>() {
                @Override
                public Project apply(ProjectList.Projects projectPb) {
                  return new Project(
                      projectPb.getId(),
                      projectPb.getNumericId() != null
                          ? String.valueOf(projectPb.getNumericId())
                          : null,
                      projectPb.getProjectReference() != null
                          ? projectPb.getProjectReference().getProjectId()
                          : null,
                      projectPb.getFriendlyName());
                }
              });
      return new PageImpl<>(
          new ProjectPageFetcher(serviceOptions, nextPageToken, optionsMap),
          nextPageToken,
          projects);
    } catch (BigQueryRetryHelperException e) {
      throw BigQueryException.translateAndThrow(e);
    }
  }

  @Override
  public Table create(TableInfo tableInfo, TableOption... options) {
    final com.google.api.services.bigquery.model.Table tablePb =
        tableInfo
            .setProjectId(
                Strings.isNullOrEmpty(tableInfo.getTableId().getProject())
                    ? getOptions().getProjectId()
                    : tableInfo.getTableId().getProject())
            .toPb();
    handleExternalTableSchema(tablePb);
    final Map<BigQueryRpc.Option, ?> optionsMap = optionMap(options);
    Span tableCreate = null;
    if (getOptions().isOpenTelemetryTracingEnabled()
        && getOptions().getOpenTelemetryTracer() != null) {
      tableCreate =
          getOptions()
              .getOpenTelemetryTracer()
              .spanBuilder("com.google.cloud.bigquery.BigQuery.createTable")
              .setAllAttributes(tableInfo.getOtelAttributes())
              .setAllAttributes(otelAttributesFromOptions(options))
              .startSpan();
    }
    try (Scope tableCreateScope = tableCreate != null ? tableCreate.makeCurrent() : null) {
      return Table.fromPb(
          this,
          BigQueryRetryHelper.runWithRetries(
              new Callable<com.google.api.services.bigquery.model.Table>() {
                @Override
                public com.google.api.services.bigquery.model.Table call() throws IOException {
                  return bigQueryRpc.createSkipExceptionTranslation(tablePb, optionsMap);
                }
              },
              getOptions().getRetrySettings(),
              getOptions().getResultRetryAlgorithm(),
              getOptions().getClock(),
              EMPTY_RETRY_CONFIG,
              getOptions().isOpenTelemetryTracingEnabled(),
              getOptions().getOpenTelemetryTracer()));
    } catch (BigQueryRetryHelperException e) {
      throw BigQueryException.translateAndThrow(e);
    } finally {
      if (tableCreate != null) {
        tableCreate.end();
      }
    }
  }

  private void handleExternalTableSchema(
      final com.google.api.services.bigquery.model.Table tablePb) {
    // Set schema on the Table for permanent external table
    if (tablePb.getExternalDataConfiguration() != null) {
      tablePb.setSchema(tablePb.getExternalDataConfiguration().getSchema());
      // clear table schema on ExternalDataConfiguration
      tablePb.getExternalDataConfiguration().setSchema(null);
    }
  }

  @Override
  public Routine create(RoutineInfo routineInfo, RoutineOption... options) {
    final com.google.api.services.bigquery.model.Routine routinePb =
        routineInfo
            .setProjectId(
                Strings.isNullOrEmpty(routineInfo.getRoutineId().getProject())
                    ? getOptions().getProjectId()
                    : routineInfo.getRoutineId().getProject())
            .toPb();
    final Map<BigQueryRpc.Option, ?> optionsMap = optionMap(options);
    Span routineCreate = null;
    if (getOptions().isOpenTelemetryTracingEnabled()
        && getOptions().getOpenTelemetryTracer() != null) {
      routineCreate =
          getOptions()
              .getOpenTelemetryTracer()
              .spanBuilder("com.google.cloud.bigquery.BigQuery.createRoutine")
              .setAllAttributes(routineInfo.getOtelAttributes())
              .setAllAttributes(otelAttributesFromOptions(options))
              .startSpan();
    }
    try (Scope createRoutineScope = routineCreate != null ? routineCreate.makeCurrent() : null) {
      return Routine.fromPb(
          this,
          BigQueryRetryHelper.runWithRetries(
              new Callable<com.google.api.services.bigquery.model.Routine>() {
                @Override
                public com.google.api.services.bigquery.model.Routine call() throws IOException {
                  return bigQueryRpc.createSkipExceptionTranslation(routinePb, optionsMap);
                }
              },
              getOptions().getRetrySettings(),
              BigQueryRetryHelper.maybeWrapForHttpRetry(getOptions().getResultRetryAlgorithm()),
              getOptions().getClock(),
              EMPTY_RETRY_CONFIG,
              getOptions().isOpenTelemetryTracingEnabled(),
              getOptions().getOpenTelemetryTracer()));
    } catch (BigQueryRetryHelperException e) {
      throw BigQueryException.translateAndThrow(e);
    } finally {
      if (routineCreate != null) {
        routineCreate.end();
      }
    }
  }

  @Override
  public Job create(JobInfo jobInfo, JobOption... options) {
    Supplier<JobId> idProvider =
        new Supplier<JobId>() {
          @Override
          public JobId get() {
            // Explicitly set the location for a new job when provided in options.
            // Otherwise, the job may be created with an incorrect location
            // (e.g. in transaction mode outside the US).
            return JobId.of().setLocation(getOptions().getLocation());
          }
        };
    return create(jobInfo, idProvider, options);
  }

  @Override
  @BetaApi
  public Connection createConnection(@NonNull ConnectionSettings connectionSettings)
      throws BigQueryException {
    return new ConnectionImpl(connectionSettings, getOptions(), bigQueryRpc, DEFAULT_RETRY_CONFIG);
  }

  @Override
  @BetaApi
  public Connection createConnection() throws BigQueryException {
    ConnectionSettings defaultConnectionSettings = ConnectionSettings.newBuilder().build();
    return new ConnectionImpl(
        defaultConnectionSettings, getOptions(), bigQueryRpc, DEFAULT_RETRY_CONFIG);
  }

  @InternalApi("visible for testing")
  Job create(JobInfo jobInfo, Supplier<JobId> idProvider, JobOption... options) {
    final boolean idRandom = (jobInfo.getJobId() == null);

    final Map<BigQueryRpc.Option, ?> optionsMap = optionMap(options);
    Span jobCreate = null;
    if (getOptions().isOpenTelemetryTracingEnabled()
        && getOptions().getOpenTelemetryTracer() != null) {
      jobCreate =
          getOptions()
              .getOpenTelemetryTracer()
              .spanBuilder("com.google.cloud.bigquery.BigQuery.createJob")
              .setAllAttributes(
                  jobInfo.getJobId() != null
                      ? jobInfo.getJobId().getOtelAttributes()
                      : Attributes.empty())
              .setAllAttributes(otelAttributesFromOptions(options))
              .startSpan();
    }
    BigQueryException createException;
    // NOTE(pongad): This double-try structure is admittedly odd.
    // translateAndThrow itself throws, and pretends to return an exception only
    // so users can pretend to throw.
    // This makes it difficult to translate without throwing.
    // Fixing this entails some work on BaseServiceException.translate.
    // Since that affects a bunch of APIs, we should fix this as a separate change.
    final JobId[] finalJobId = new JobId[1];
    try (Scope jobCreateScope = jobCreate != null ? jobCreate.makeCurrent() : null) {
      try {
        try {
          return Job.fromPb(
              this,
              BigQueryRetryHelper.runWithRetries(
                  new Callable<com.google.api.services.bigquery.model.Job>() {
                    @Override
                    public com.google.api.services.bigquery.model.Job call() throws IOException {
                      if (idRandom) {
                        // re-generate a new random job with the same jobInfo when jobId is not
                        // provided by the user
                        JobInfo recreatedJobInfo =
                            jobInfo.toBuilder().setJobId(idProvider.get()).build();
                        com.google.api.services.bigquery.model.Job newJobPb =
                            recreatedJobInfo.setProjectId(getOptions().getProjectId()).toPb();
                        finalJobId[0] = recreatedJobInfo.getJobId();
                        return bigQueryRpc.createSkipExceptionTranslation(newJobPb, optionsMap);
                      } else {
                        com.google.api.services.bigquery.model.Job jobPb =
                            jobInfo.setProjectId(getOptions().getProjectId()).toPb();
                        return bigQueryRpc.createSkipExceptionTranslation(jobPb, optionsMap);
                      }
                    }
                  },
                  resolveRetrySettings(optionsMap),
                  getOptions().getResultRetryAlgorithm(),
                  getOptions().getClock(),
                  resolveBigQueryRetryConfig(optionsMap),
                  getOptions().isOpenTelemetryTracingEnabled(),
                  getOptions().getOpenTelemetryTracer()));
        } catch (BigQueryRetryHelperException e) {
          throw BigQueryException.translateAndThrow(e);
        }
      } catch (BigQueryException e) {
        createException = e;
      }

      if (!idRandom) {
        if (createException instanceof BigQueryException
            && createException.getCause() != null
            && createException.getCause().getMessage() != null) {

          Pattern pattern = Pattern.compile(".*Already.*Exists:.*Job.*", Pattern.CASE_INSENSITIVE);
          Matcher matcher = pattern.matcher(createException.getCause().getMessage());

          if (matcher.find()) {
            // If the Job ALREADY EXISTS, retrieve it.
            Job job = this.getJob(jobInfo.getJobId(), JobOption.fields(JobField.STATISTICS));

            long jobCreationTime = job.getStatistics().getCreationTime();
            long jobMinStaleTime = System.currentTimeMillis();
            long jobMaxStaleTime =
                java.time.Instant.ofEpochMilli(jobMinStaleTime)
                    .minus(1, java.time.temporal.ChronoUnit.DAYS)
                    .toEpochMilli();

            // Only return the job if it has been created in the past 24 hours.
            // This is assuming any job older than 24 hours is a valid duplicate JobID
            // and not a false positive like b/290419183
            if (jobCreationTime >= jobMaxStaleTime && jobCreationTime <= jobMinStaleTime) {
              return job;
            }
          }
        }
        throw createException;
      }

      // If create RPC fails, it's still possible that the job has been successfully
      // created, and get might work.
      // We can only do this if we randomly generated the ID. Otherwise we might
      // mistakenly fetch a job created by someone else.
      Job job;
      try {
        job = getJob(finalJobId[0]);
      } catch (BigQueryException e) {
        throw createException;
      }
      if (job == null) {
        throw createException;
      }
      return job;
    } finally {
      if (jobCreate != null) {
        jobCreate.end();
      }
    }
  }

  @Override
  public Dataset getDataset(String datasetId, DatasetOption... options) {
    return getDataset(DatasetId.of(datasetId), options);
  }

  @Override
  public Dataset getDataset(final DatasetId datasetId, DatasetOption... options) {
    final DatasetId completeDatasetId = datasetId.setProjectId(getOptions().getProjectId());
    final Map<BigQueryRpc.Option, ?> optionsMap = optionMap(options);
    Span datasetGet = null;
    if (getOptions().isOpenTelemetryTracingEnabled()
        && getOptions().getOpenTelemetryTracer() != null) {
      datasetGet =
          getOptions()
              .getOpenTelemetryTracer()
              .spanBuilder("com.google.cloud.bigquery.BigQuery.getDataset")
              .setAllAttributes(completeDatasetId.getOtelAttributes())
              .setAllAttributes(otelAttributesFromOptions(options))
              .startSpan();
    }
    try (Scope datasetGetScope = datasetGet != null ? datasetGet.makeCurrent() : null) {
      com.google.api.services.bigquery.model.Dataset answer =
          BigQueryRetryHelper.runWithRetries(
              new Callable<com.google.api.services.bigquery.model.Dataset>() {
                @Override
                public com.google.api.services.bigquery.model.Dataset call() throws IOException {
                  return bigQueryRpc.getDatasetSkipExceptionTranslation(
                      completeDatasetId.getProject(), completeDatasetId.getDataset(), optionsMap);
                }
              },
              getOptions().getRetrySettings(),
              BigQueryRetryHelper.maybeWrapForHttpRetry(getOptions().getResultRetryAlgorithm()),
              getOptions().getClock(),
              EMPTY_RETRY_CONFIG,
              getOptions().isOpenTelemetryTracingEnabled(),
              getOptions().getOpenTelemetryTracer());
      return Dataset.fromPb(this, answer);
    } catch (BigQueryRetryHelperException e) {
      if (isRetryErrorCodeHttpNotFound(e)) {
        if (getOptions().getThrowNotFound()) {
          throw new BigQueryException(HTTP_NOT_FOUND, "Dataset not found");
        }
        return null;
      }
      throw BigQueryException.translateAndThrow(e);
    } finally {
      if (datasetGet != null) {
        datasetGet.end();
      }
    }
  }

  @Override
  public Page<Dataset> listDatasets(DatasetListOption... options) {
    return listDatasets(getOptions().getProjectId(), options);
  }

  @Override
  public Page<Dataset> listDatasets(String projectId, DatasetListOption... options) {
    Span datasetsList = null;
    if (getOptions().isOpenTelemetryTracingEnabled()
        && getOptions().getOpenTelemetryTracer() != null) {
      datasetsList =
          getOptions()
              .getOpenTelemetryTracer()
              .spanBuilder("com.google.cloud.bigquery.BigQuery.listDatasets")
              .setAttribute("bq.dataset.project_id", projectId)
              .setAllAttributes(otelAttributesFromOptions(options))
              .startSpan();
    }
    try (Scope datasetsListScope = datasetsList != null ? datasetsList.makeCurrent() : null) {
      return listDatasets(projectId, getOptions(), optionMap(options));
    } finally {
      if (datasetsList != null) {
        datasetsList.end();
      }
    }
  }

  private static Page<Dataset> listDatasets(
      final String projectId,
      final BigQueryOptions serviceOptions,
      final Map<BigQueryRpc.Option, ?> optionsMap) {
    try {
      Tuple<String, Iterable<com.google.api.services.bigquery.model.Dataset>> result =
          BigQueryRetryHelper.runWithRetries(
              new Callable<
                  Tuple<String, Iterable<com.google.api.services.bigquery.model.Dataset>>>() {
                @Override
                public Tuple<String, Iterable<com.google.api.services.bigquery.model.Dataset>>
                    call() throws IOException {
                  return serviceOptions
                      .getBigQueryRpcV2()
                      .listDatasetsSkipExceptionTranslation(projectId, optionsMap);
                }
              },
              serviceOptions.getRetrySettings(),
              BigQueryRetryHelper.maybeWrapForHttpRetry(serviceOptions.getResultRetryAlgorithm()),
              serviceOptions.getClock(),
              EMPTY_RETRY_CONFIG,
              serviceOptions.isOpenTelemetryTracingEnabled(),
              serviceOptions.getOpenTelemetryTracer());
      String cursor = result.x();
      return new PageImpl<>(
          new DatasetPageFetcher(projectId, serviceOptions, cursor, optionsMap),
          cursor,
          Iterables.transform(
              result.y(),
              new Function<com.google.api.services.bigquery.model.Dataset, Dataset>() {
                @Override
                public Dataset apply(com.google.api.services.bigquery.model.Dataset dataset) {
                  return Dataset.fromPb(serviceOptions.getService(), dataset);
                }
              }));
    } catch (BigQueryRetryHelperException e) {
      throw BigQueryException.translateAndThrow(e);
    }
  }

  @Override
  public boolean delete(String datasetId, DatasetDeleteOption... options) {
    return delete(DatasetId.of(datasetId), options);
  }

  @Override
  public boolean delete(DatasetId datasetId, DatasetDeleteOption... options) {
    final DatasetId completeDatasetId = datasetId.setProjectId(getOptions().getProjectId());
    final Map<BigQueryRpc.Option, ?> optionsMap = optionMap(options);
    Span datasetDelete = null;
    if (getOptions().isOpenTelemetryTracingEnabled()
        && getOptions().getOpenTelemetryTracer() != null) {
      datasetDelete =
          getOptions()
              .getOpenTelemetryTracer()
              .spanBuilder("com.google.cloud.bigquery.BigQuery.deleteDataset")
              .setAllAttributes(datasetId.getOtelAttributes())
              .setAllAttributes(otelAttributesFromOptions(options))
              .startSpan();
    }
    try (Scope datasetDeleteScope = datasetDelete != null ? datasetDelete.makeCurrent() : null) {
      return BigQueryRetryHelper.runWithRetries(
          new Callable<Boolean>() {
            @Override
            public Boolean call() throws IOException {
              return bigQueryRpc.deleteDatasetSkipExceptionTranslation(
                  completeDatasetId.getProject(), completeDatasetId.getDataset(), optionsMap);
            }
          },
          getOptions().getRetrySettings(),
          getOptions().getResultRetryAlgorithm(),
          getOptions().getClock(),
          EMPTY_RETRY_CONFIG,
          getOptions().isOpenTelemetryTracingEnabled(),
          getOptions().getOpenTelemetryTracer());
    } catch (BigQueryRetryHelperException e) {
      if (isRetryErrorCodeHttpNotFound(e)) {
        return false;
      }
      throw BigQueryException.translateAndThrow(e);
    } finally {
      if (datasetDelete != null) {
        datasetDelete.end();
      }
    }
  }

  @Override
  public boolean delete(String datasetId, String tableId) {
    return delete(TableId.of(datasetId, tableId));
  }

  @Override
  public boolean delete(TableId tableId) {
    final TableId completeTableId =
        tableId.setProjectId(
            Strings.isNullOrEmpty(tableId.getProject())
                ? getOptions().getProjectId()
                : tableId.getProject());
    Span tableDelete = null;
    if (getOptions().isOpenTelemetryTracingEnabled()
        && getOptions().getOpenTelemetryTracer() != null) {
      tableDelete =
          getOptions()
              .getOpenTelemetryTracer()
              .spanBuilder("com.google.cloud.bigquery.BigQuery.deleteTable")
              .setAllAttributes(tableId.getOtelAttributes())
              .startSpan();
    }
    try (Scope tableDeleteScope = tableDelete != null ? tableDelete.makeCurrent() : null) {
      return BigQueryRetryHelper.runWithRetries(
          new Callable<Boolean>() {
            @Override
            public Boolean call() throws IOException {
              return bigQueryRpc.deleteTableSkipExceptionTranslation(
                  completeTableId.getProject(),
                  completeTableId.getDataset(),
                  completeTableId.getTable());
            }
          },
          getOptions().getRetrySettings(),
          getOptions().getResultRetryAlgorithm(),
          getOptions().getClock(),
          EMPTY_RETRY_CONFIG,
          getOptions().isOpenTelemetryTracingEnabled(),
          getOptions().getOpenTelemetryTracer());
    } catch (BigQueryRetryHelperException e) {
      if (isRetryErrorCodeHttpNotFound(e)) {
        return false;
      }
      throw BigQueryException.translateAndThrow(e);
    } finally {
      if (tableDelete != null) {
        tableDelete.end();
      }
    }
  }

  @Override
  public boolean delete(ModelId modelId) {
    final ModelId completeModelId =
        modelId.setProjectId(
            Strings.isNullOrEmpty(modelId.getProject())
                ? getOptions().getProjectId()
                : modelId.getProject());
    Span modelDelete = null;
    if (getOptions().isOpenTelemetryTracingEnabled()
        && getOptions().getOpenTelemetryTracer() != null) {
      modelDelete =
          getOptions()
              .getOpenTelemetryTracer()
              .spanBuilder("com.google.cloud.bigquery.BigQuery.deleteModel")
              .setAllAttributes(modelId.getOtelAttributes())
              .startSpan();
    }
    try (Scope modelDeleteScope = modelDelete != null ? modelDelete.makeCurrent() : null) {
      return BigQueryRetryHelper.runWithRetries(
          new Callable<Boolean>() {
            @Override
            public Boolean call() throws IOException {
              return bigQueryRpc.deleteModelSkipExceptionTranslation(
                  completeModelId.getProject(),
                  completeModelId.getDataset(),
                  completeModelId.getModel());
            }
          },
          getOptions().getRetrySettings(),
          getOptions().getResultRetryAlgorithm(),
          getOptions().getClock(),
          EMPTY_RETRY_CONFIG,
          getOptions().isOpenTelemetryTracingEnabled(),
          getOptions().getOpenTelemetryTracer());
    } catch (BigQueryRetryHelperException e) {
      if (isRetryErrorCodeHttpNotFound(e)) {
        return false;
      }
      throw BigQueryException.translateAndThrow(e);
    } finally {
      if (modelDelete != null) {
        modelDelete.end();
      }
    }
  }

  @Override
  public boolean delete(RoutineId routineId) {
    final RoutineId completeRoutineId =
        routineId.setProjectId(
            Strings.isNullOrEmpty(routineId.getProject())
                ? getOptions().getProjectId()
                : routineId.getProject());
    Span routineDelete = null;
    if (getOptions().isOpenTelemetryTracingEnabled()
        && getOptions().getOpenTelemetryTracer() != null) {
      routineDelete =
          getOptions()
              .getOpenTelemetryTracer()
              .spanBuilder("com.google.cloud.bigquery.BigQuery.deleteRoutine")
              .setAllAttributes(routineId.getOtelAttributes())
              .startSpan();
    }
    try (Scope routineDeleteScope = routineDelete != null ? routineDelete.makeCurrent() : null) {
      return BigQueryRetryHelper.runWithRetries(
          new Callable<Boolean>() {
            @Override
            public Boolean call() throws IOException {
              return bigQueryRpc.deleteRoutineSkipExceptionTranslation(
                  completeRoutineId.getProject(),
                  completeRoutineId.getDataset(),
                  completeRoutineId.getRoutine());
            }
          },
          getOptions().getRetrySettings(),
          getOptions().getResultRetryAlgorithm(),
          getOptions().getClock(),
          EMPTY_RETRY_CONFIG,
          getOptions().isOpenTelemetryTracingEnabled(),
          getOptions().getOpenTelemetryTracer());
    } catch (BigQueryRetryHelperException e) {
      if (isRetryErrorCodeHttpNotFound(e)) {
        return false;
      }
      throw BigQueryException.translateAndThrow(e);
    } finally {
      if (routineDelete != null) {
        routineDelete.end();
      }
    }
  }

  @Override
  public boolean delete(JobId jobId) {
    final JobId completeJobId =
        jobId.setProjectId(
            Strings.isNullOrEmpty(jobId.getProject())
                ? getOptions().getProjectId()
                : jobId.getProject());
    Span jobDelete = null;
    if (getOptions().isOpenTelemetryTracingEnabled()
        && getOptions().getOpenTelemetryTracer() != null) {
      jobDelete =
          getOptions()
              .getOpenTelemetryTracer()
              .spanBuilder("com.google.cloud.bigquery.BigQuery.deleteJob")
              .setAllAttributes(completeJobId.getOtelAttributes())
              .startSpan();
    }
    try {
      return BigQueryRetryHelper.runWithRetries(
          new Callable<Boolean>() {
            @Override
            public Boolean call() throws IOException {
              return bigQueryRpc.deleteJobSkipExceptionTranslation(
                  completeJobId.getProject(), completeJobId.getJob(), completeJobId.getLocation());
            }
          },
          getOptions().getRetrySettings(),
          getOptions().getResultRetryAlgorithm(),
          getOptions().getClock(),
          EMPTY_RETRY_CONFIG,
          getOptions().isOpenTelemetryTracingEnabled(),
          getOptions().getOpenTelemetryTracer());
    } catch (BigQueryRetryHelperException e) {
      throw BigQueryException.translateAndThrow(e);
    } finally {
      if (jobDelete != null) {
        jobDelete.end();
      }
    }
  }

  @Override
  public Dataset update(DatasetInfo datasetInfo, DatasetOption... options) {
    final com.google.api.services.bigquery.model.Dataset datasetPb =
        datasetInfo.setProjectId(getOptions().getProjectId()).toPb();
    final Map<BigQueryRpc.Option, ?> optionsMap = optionMap(options);
    Span datasetUpdate = null;
    if (getOptions().isOpenTelemetryTracingEnabled()
        && getOptions().getOpenTelemetryTracer() != null) {
      datasetUpdate =
          getOptions()
              .getOpenTelemetryTracer()
              .spanBuilder("com.google.cloud.bigquery.BigQuery.updateDataset")
              .setAllAttributes(datasetInfo.getOtelAttributes())
              .setAllAttributes(otelAttributesFromOptions(options))
              .startSpan();
    }
    try (Scope datasetUpdateScope = datasetUpdate != null ? datasetUpdate.makeCurrent() : null) {
      return Dataset.fromPb(
          this,
          BigQueryRetryHelper.runWithRetries(
              new Callable<com.google.api.services.bigquery.model.Dataset>() {
                @Override
                public com.google.api.services.bigquery.model.Dataset call() throws IOException {
                  return bigQueryRpc.patchSkipExceptionTranslation(datasetPb, optionsMap);
                }
              },
              getOptions().getRetrySettings(),
              getOptions().getResultRetryAlgorithm(),
              getOptions().getClock(),
              EMPTY_RETRY_CONFIG,
              getOptions().isOpenTelemetryTracingEnabled(),
              getOptions().getOpenTelemetryTracer()));
    } catch (BigQueryRetryHelperException e) {
      throw BigQueryException.translateAndThrow(e);
    } finally {
      if (datasetUpdate != null) {
        datasetUpdate.end();
      }
    }
  }

  @Override
  public Table update(TableInfo tableInfo, TableOption... options) {
    final com.google.api.services.bigquery.model.Table tablePb =
        tableInfo
            .setProjectId(
                Strings.isNullOrEmpty(tableInfo.getTableId().getProject())
                    ? getOptions().getProjectId()
                    : tableInfo.getTableId().getProject())
            .toPb();
    handleExternalTableSchema(tablePb);
    final Map<BigQueryRpc.Option, ?> optionsMap = optionMap(options);
    Span tableUpdate = null;
    if (getOptions().isOpenTelemetryTracingEnabled()
        && getOptions().getOpenTelemetryTracer() != null) {
      tableUpdate =
          getOptions()
              .getOpenTelemetryTracer()
              .spanBuilder("com.google.cloud.bigquery.BigQuery.updateTable")
              .setAllAttributes(tableInfo.getOtelAttributes())
              .setAllAttributes(otelAttributesFromOptions(options))
              .startSpan();
    }
    try (Scope tableUpdateScope = tableUpdate != null ? tableUpdate.makeCurrent() : null) {
      return Table.fromPb(
          this,
          BigQueryRetryHelper.runWithRetries(
              new Callable<com.google.api.services.bigquery.model.Table>() {
                @Override
                public com.google.api.services.bigquery.model.Table call() throws IOException {
                  return bigQueryRpc.patchSkipExceptionTranslation(tablePb, optionsMap);
                }
              },
              getOptions().getRetrySettings(),
              getOptions().getResultRetryAlgorithm(),
              getOptions().getClock(),
              EMPTY_RETRY_CONFIG,
              getOptions().isOpenTelemetryTracingEnabled(),
              getOptions().getOpenTelemetryTracer()));
    } catch (BigQueryRetryHelperException e) {
      throw BigQueryException.translateAndThrow(e);
    } finally {
      if (tableUpdate != null) {
        tableUpdate.end();
      }
    }
  }

  @Override
  public Model update(ModelInfo modelInfo, ModelOption... options) {
    final com.google.api.services.bigquery.model.Model modelPb =
        modelInfo
            .setProjectId(
                Strings.isNullOrEmpty(modelInfo.getModelId().getProject())
                    ? getOptions().getProjectId()
                    : modelInfo.getModelId().getProject())
            .toPb();
    final Map<BigQueryRpc.Option, ?> optionsMap = optionMap(options);
    Span modelUpdate = null;
    if (getOptions().isOpenTelemetryTracingEnabled()
        && getOptions().getOpenTelemetryTracer() != null) {
      modelUpdate =
          getOptions()
              .getOpenTelemetryTracer()
              .spanBuilder("com.google.cloud.bigquery.BigQuery.updateModel")
              .setAllAttributes(modelInfo.getOtelAttributes())
              .setAllAttributes(otelAttributesFromOptions(options))
              .startSpan();
    }
    try (Scope modelUpdateScope = modelUpdate != null ? modelUpdate.makeCurrent() : null) {
      return Model.fromPb(
          this,
          BigQueryRetryHelper.runWithRetries(
              new Callable<com.google.api.services.bigquery.model.Model>() {
                @Override
                public com.google.api.services.bigquery.model.Model call() throws IOException {
                  return bigQueryRpc.patchSkipExceptionTranslation(modelPb, optionsMap);
                }
              },
              getOptions().getRetrySettings(),
              getOptions().getResultRetryAlgorithm(),
              getOptions().getClock(),
              EMPTY_RETRY_CONFIG,
              getOptions().isOpenTelemetryTracingEnabled(),
              getOptions().getOpenTelemetryTracer()));
    } catch (BigQueryRetryHelperException e) {
      throw BigQueryException.translateAndThrow(e);
    } finally {
      if (modelUpdate != null) {
        modelUpdate.end();
      }
    }
  }

  @Override
  public Routine update(RoutineInfo routineInfo, RoutineOption... options) {
    final com.google.api.services.bigquery.model.Routine routinePb =
        routineInfo
            .setProjectId(
                Strings.isNullOrEmpty(routineInfo.getRoutineId().getProject())
                    ? getOptions().getProjectId()
                    : routineInfo.getRoutineId().getProject())
            .toPb();
    final Map<BigQueryRpc.Option, ?> optionsMap = optionMap(options);
    Span routineUpdate = null;
    if (getOptions().isOpenTelemetryTracingEnabled()
        && getOptions().getOpenTelemetryTracer() != null) {
      routineUpdate =
          getOptions()
              .getOpenTelemetryTracer()
              .spanBuilder("com.google.cloud.bigquery.BigQuery.updateRoutine")
              .setAllAttributes(routineInfo.getOtelAttributes())
              .setAllAttributes(otelAttributesFromOptions(options))
              .startSpan();
    }
    try (Scope routineUpdateScope = routineUpdate != null ? routineUpdate.makeCurrent() : null) {
      return Routine.fromPb(
          this,
          BigQueryRetryHelper.runWithRetries(
              new Callable<com.google.api.services.bigquery.model.Routine>() {
                @Override
                public com.google.api.services.bigquery.model.Routine call() throws IOException {
                  return bigQueryRpc.updateSkipExceptionTranslation(routinePb, optionsMap);
                }
              },
              getOptions().getRetrySettings(),
              getOptions().getResultRetryAlgorithm(),
              getOptions().getClock(),
              EMPTY_RETRY_CONFIG,
              getOptions().isOpenTelemetryTracingEnabled(),
              getOptions().getOpenTelemetryTracer()));
    } catch (BigQueryRetryHelperException e) {
      throw BigQueryException.translateAndThrow(e);
    } finally {
      if (routineUpdate != null) {
        routineUpdate.end();
      }
    }
  }

  @Override
  public Table getTable(final String datasetId, final String tableId, TableOption... options) {
    return getTable(TableId.of(datasetId, tableId), options);
  }

  @Override
  public Table getTable(TableId tableId, TableOption... options) {
    // More context about why this:
    // https://github.com/googleapis/google-cloud-java/issues/3808
    final TableId completeTableId =
        tableId.setProjectId(
            Strings.isNullOrEmpty(tableId.getProject())
                ? getOptions().getProjectId()
                : tableId.getProject());
    final Map<BigQueryRpc.Option, ?> optionsMap = optionMap(options);
    Span tableGet = null;
    if (getOptions().isOpenTelemetryTracingEnabled()
        && getOptions().getOpenTelemetryTracer() != null) {
      tableGet =
          getOptions()
              .getOpenTelemetryTracer()
              .spanBuilder("com.google.cloud.bigquery.BigQuery.getTable")
              .setAllAttributes(tableId.getOtelAttributes())
              .setAllAttributes(otelAttributesFromOptions(options))
              .startSpan();
    }
    try (Scope tableGetScope = tableGet != null ? tableGet.makeCurrent() : null) {
      com.google.api.services.bigquery.model.Table answer =
          BigQueryRetryHelper.runWithRetries(
              new Callable<com.google.api.services.bigquery.model.Table>() {
                @Override
                public com.google.api.services.bigquery.model.Table call() throws IOException {
                  return bigQueryRpc.getTableSkipExceptionTranslation(
                      completeTableId.getProject(),
                      completeTableId.getDataset(),
                      completeTableId.getTable(),
                      optionsMap);
                }
              },
              getOptions().getRetrySettings(),
              BigQueryRetryHelper.maybeWrapForHttpRetry(getOptions().getResultRetryAlgorithm()),
              getOptions().getClock(),
              EMPTY_RETRY_CONFIG,
              getOptions().isOpenTelemetryTracingEnabled(),
              getOptions().getOpenTelemetryTracer());
      return Table.fromPb(this, answer);
    } catch (BigQueryRetryHelperException e) {
      if (isRetryErrorCodeHttpNotFound(e)) {
        if (getOptions().getThrowNotFound()) {
          throw new BigQueryException(HTTP_NOT_FOUND, "Table not found");
        }
        return null;
      }
      throw BigQueryException.translateAndThrow(e);
    } finally {
      if (tableGet != null) {
        tableGet.end();
      }
    }
  }

  @Override
  public Model getModel(String datasetId, String modelId, ModelOption... options) {
    return getModel(ModelId.of(datasetId, modelId), options);
  }

  @Override
  public Model getModel(ModelId modelId, ModelOption... options) {
    final ModelId completeModelId =
        modelId.setProjectId(
            Strings.isNullOrEmpty(modelId.getProject())
                ? getOptions().getProjectId()
                : modelId.getProject());
    final Map<BigQueryRpc.Option, ?> optionsMap = optionMap(options);
    Span modelGet = null;
    if (getOptions().isOpenTelemetryTracingEnabled()
        && getOptions().getOpenTelemetryTracer() != null) {
      modelGet =
          getOptions()
              .getOpenTelemetryTracer()
              .spanBuilder("com.google.cloud.bigquery.BigQuery.getModel")
              .setAllAttributes(modelId.getOtelAttributes())
              .setAllAttributes(otelAttributesFromOptions(options))
              .startSpan();
    }
    try (Scope modelGetScope = modelGet != null ? modelGet.makeCurrent() : null) {
      com.google.api.services.bigquery.model.Model answer =
          BigQueryRetryHelper.runWithRetries(
              new Callable<com.google.api.services.bigquery.model.Model>() {
                @Override
                public com.google.api.services.bigquery.model.Model call() throws IOException {
                  return bigQueryRpc.getModelSkipExceptionTranslation(
                      completeModelId.getProject(),
                      completeModelId.getDataset(),
                      completeModelId.getModel(),
                      optionsMap);
                }
              },
              getOptions().getRetrySettings(),
              BigQueryRetryHelper.maybeWrapForHttpRetry(getOptions().getResultRetryAlgorithm()),
              getOptions().getClock(),
              EMPTY_RETRY_CONFIG,
              getOptions().isOpenTelemetryTracingEnabled(),
              getOptions().getOpenTelemetryTracer());
      return Model.fromPb(this, answer);
    } catch (BigQueryRetryHelperException e) {
      if (isRetryErrorCodeHttpNotFound(e)) {
        if (getOptions().getThrowNotFound()) {
          throw new BigQueryException(HTTP_NOT_FOUND, "Model not found");
        }
        return null;
      }
      throw BigQueryException.translateAndThrow(e);
    } finally {
      if (modelGet != null) {
        modelGet.end();
      }
    }
  }

  @Override
  public Routine getRoutine(String datasetId, String routineId, RoutineOption... options) {
    return getRoutine(RoutineId.of(datasetId, routineId), options);
  }

  @Override
  public Routine getRoutine(RoutineId routineId, RoutineOption... options) {
    final RoutineId completeRoutineId =
        routineId.setProjectId(
            Strings.isNullOrEmpty(routineId.getProject())
                ? getOptions().getProjectId()
                : routineId.getProject());
    final Map<BigQueryRpc.Option, ?> optionsMap = optionMap(options);
    Span routineGet = null;
    if (getOptions().isOpenTelemetryTracingEnabled()
        && getOptions().getOpenTelemetryTracer() != null) {
      routineGet =
          getOptions()
              .getOpenTelemetryTracer()
              .spanBuilder("com.google.cloud.bigquery.BigQuery.getRoutine")
              .setAllAttributes(routineId.getOtelAttributes())
              .setAllAttributes(otelAttributesFromOptions(options))
              .startSpan();
    }
    try (Scope routineGetScope = routineGet != null ? routineGet.makeCurrent() : null) {
      com.google.api.services.bigquery.model.Routine answer =
          BigQueryRetryHelper.runWithRetries(
              new Callable<com.google.api.services.bigquery.model.Routine>() {
                @Override
                public com.google.api.services.bigquery.model.Routine call() throws IOException {
                  return bigQueryRpc.getRoutineSkipExceptionTranslation(
                      completeRoutineId.getProject(),
                      completeRoutineId.getDataset(),
                      completeRoutineId.getRoutine(),
                      optionsMap);
                }
              },
              getOptions().getRetrySettings(),
              BigQueryRetryHelper.maybeWrapForHttpRetry(getOptions().getResultRetryAlgorithm()),
              getOptions().getClock(),
              EMPTY_RETRY_CONFIG,
              getOptions().isOpenTelemetryTracingEnabled(),
              getOptions().getOpenTelemetryTracer());
      return Routine.fromPb(this, answer);
    } catch (BigQueryRetryHelperException e) {
      if (isRetryErrorCodeHttpNotFound(e)) {
        if (getOptions().getThrowNotFound()) {
          throw new BigQueryException(HTTP_NOT_FOUND, "Routine not found");
        }
        return null;
      }
      throw BigQueryException.translateAndThrow(e);
    } finally {
      if (routineGet != null) {
        routineGet.end();
      }
    }
  }

  @Override
  public Page<Table> listTables(String datasetId, TableListOption... options) {
    Span tablesList = null;
    if (getOptions().isOpenTelemetryTracingEnabled()
        && getOptions().getOpenTelemetryTracer() != null) {
      tablesList =
          getOptions()
              .getOpenTelemetryTracer()
              .spanBuilder("com.google.cloud.bigquery.BigQuery.listTables")
              .setAllAttributes(DatasetId.of(datasetId).getOtelAttributes())
              .setAllAttributes(otelAttributesFromOptions(options))
              .startSpan();
    }
    try (Scope tablesListScope = tablesList != null ? tablesList.makeCurrent() : null) {
      return listTables(
          DatasetId.of(getOptions().getProjectId(), datasetId), getOptions(), optionMap(options));
    } finally {
      if (tablesList != null) {
        tablesList.end();
      }
    }
  }

  @Override
  public Page<Table> listTables(DatasetId datasetId, TableListOption... options) {
    DatasetId completeDatasetId = datasetId.setProjectId(getOptions().getProjectId());
    Span tablesList = null;
    if (getOptions().isOpenTelemetryTracingEnabled()
        && getOptions().getOpenTelemetryTracer() != null) {
      tablesList =
          getOptions()
              .getOpenTelemetryTracer()
              .spanBuilder("com.google.cloud.bigquery.BigQuery.listTables")
              .setAllAttributes(completeDatasetId.getOtelAttributes())
              .setAllAttributes(otelAttributesFromOptions(options))
              .startSpan();
    }
    try (Scope tablesListScope = tablesList != null ? tablesList.makeCurrent() : null) {
      return listTables(completeDatasetId, getOptions(), optionMap(options));
    } finally {
      if (tablesList != null) {
        tablesList.end();
      }
    }
  }

  @Override
  public Page<Model> listModels(String datasetId, ModelListOption... options) {
    Span modelsList = null;
    if (getOptions().isOpenTelemetryTracingEnabled()
        && getOptions().getOpenTelemetryTracer() != null) {
      modelsList =
          getOptions()
              .getOpenTelemetryTracer()
              .spanBuilder("com.google.cloud.bigquery.BigQuery.listModels")
              .setAllAttributes(DatasetId.of(datasetId).getOtelAttributes())
              .setAllAttributes(otelAttributesFromOptions(options))
              .startSpan();
    }
    try (Scope modelsListScope = modelsList != null ? modelsList.makeCurrent() : null) {
      return listModels(
          DatasetId.of(getOptions().getProjectId(), datasetId), getOptions(), optionMap(options));
    } finally {
      if (modelsList != null) {
        modelsList.end();
      }
    }
  }

  @Override
  public Page<Model> listModels(DatasetId datasetId, ModelListOption... options) {
    DatasetId completeDatasetId = datasetId.setProjectId(getOptions().getProjectId());
    Span modelsList = null;
    if (getOptions().isOpenTelemetryTracingEnabled()
        && getOptions().getOpenTelemetryTracer() != null) {
      modelsList =
          getOptions()
              .getOpenTelemetryTracer()
              .spanBuilder("com.google.cloud.bigquery.BigQuery.listModels")
              .setAllAttributes(datasetId.getOtelAttributes())
              .setAllAttributes(otelAttributesFromOptions(options))
              .startSpan();
    }
    try (Scope modelsListScope = modelsList != null ? modelsList.makeCurrent() : null) {
      return listModels(completeDatasetId, getOptions(), optionMap(options));
    } finally {
      if (modelsList != null) {
        modelsList.end();
      }
    }
  }

  @Override
  public Page<Routine> listRoutines(String datasetId, RoutineListOption... options) {
    Span routinesList = null;
    if (getOptions().isOpenTelemetryTracingEnabled()
        && getOptions().getOpenTelemetryTracer() != null) {
      routinesList =
          getOptions()
              .getOpenTelemetryTracer()
              .spanBuilder("com.google.cloud.bigquery.BigQuery.listRoutines")
              .setAllAttributes(DatasetId.of(datasetId).getOtelAttributes())
              .setAllAttributes(otelAttributesFromOptions(options))
              .startSpan();
    }
    try (Scope routinesListScope = routinesList != null ? routinesList.makeCurrent() : null) {
      return listRoutines(
          DatasetId.of(getOptions().getProjectId(), datasetId), getOptions(), optionMap(options));
    } finally {
      if (routinesList != null) {
        routinesList.end();
      }
    }
  }

  @Override
  public Page<Routine> listRoutines(DatasetId datasetId, RoutineListOption... options) {
    DatasetId completeDatasetId = datasetId.setProjectId(getOptions().getProjectId());
    Span routinesList = null;
    if (getOptions().isOpenTelemetryTracingEnabled()
        && getOptions().getOpenTelemetryTracer() != null) {
      routinesList =
          getOptions()
              .getOpenTelemetryTracer()
              .spanBuilder("com.google.cloud.bigquery.BigQuery.listRoutines")
              .setAllAttributes(datasetId.getOtelAttributes())
              .setAllAttributes(otelAttributesFromOptions(options))
              .startSpan();
    }
    try (Scope routinesListScope = routinesList != null ? routinesList.makeCurrent() : null) {
      return listRoutines(completeDatasetId, getOptions(), optionMap(options));
    } finally {
      if (routinesList != null) {
        routinesList.end();
      }
    }
  }

  @Override
  public List<String> listPartitions(TableId tableId) {
    Span listPartitions = null;
    if (getOptions().isOpenTelemetryTracingEnabled()
        && getOptions().getOpenTelemetryTracer() != null) {
      listPartitions =
          getOptions()
              .getOpenTelemetryTracer()
              .spanBuilder("com.google.cloud.bigquery.BigQuery.listPartitions")
              .setAllAttributes(tableId.getOtelAttributes())
              .startSpan();
    }
    try (Scope listPartitionsScope = listPartitions != null ? listPartitions.makeCurrent() : null) {
      List<String> partitions = new ArrayList<String>();
      String partitionsTable = tableId.getTable() + "$__PARTITIONS_SUMMARY__";
      TableId metaTableId =
          tableId.getProject() == null
              ? TableId.of(tableId.getDataset(), partitionsTable)
              : TableId.of(tableId.getProject(), tableId.getDataset(), partitionsTable);
      Table metaTable = getTable(metaTableId);
      Schema metaSchema = metaTable.getDefinition().getSchema();
      String partition_id = null;
      for (Field field : metaSchema.getFields()) {
        if (field.getName().equals("partition_id")) {
          partition_id = field.getName();
          break;
        }
      }
      TableResult result = metaTable.list(metaSchema);
      for (FieldValueList list : result.iterateAll()) {
        partitions.add(list.get(partition_id).getStringValue());
      }
      return partitions;
    } finally {
      if (listPartitions != null) {
        listPartitions.end();
      }
    }
  }

  private static Page<Table> listTables(
      final DatasetId datasetId,
      final BigQueryOptions serviceOptions,
      final Map<BigQueryRpc.Option, ?> optionsMap) {
    try {
      Tuple<String, Iterable<com.google.api.services.bigquery.model.Table>> result =
          BigQueryRetryHelper.runWithRetries(
              new Callable<
                  Tuple<String, Iterable<com.google.api.services.bigquery.model.Table>>>() {
                @Override
                public Tuple<String, Iterable<com.google.api.services.bigquery.model.Table>> call()
                    throws IOException {
                  return serviceOptions
                      .getBigQueryRpcV2()
                      .listTablesSkipExceptionTranslation(
                          datasetId.getProject(), datasetId.getDataset(), optionsMap);
                }
              },
              serviceOptions.getRetrySettings(),
              BigQueryRetryHelper.maybeWrapForHttpRetry(serviceOptions.getResultRetryAlgorithm()),
              serviceOptions.getClock(),
              EMPTY_RETRY_CONFIG,
              serviceOptions.isOpenTelemetryTracingEnabled(),
              serviceOptions.getOpenTelemetryTracer());
      String cursor = result.x();
      Iterable<Table> tables =
          Iterables.transform(
              result.y(),
              new Function<com.google.api.services.bigquery.model.Table, Table>() {
                @Override
                public Table apply(com.google.api.services.bigquery.model.Table table) {
                  return Table.fromPb(serviceOptions.getService(), table);
                }
              });
      return new PageImpl<>(
          new TablePageFetcher(datasetId, serviceOptions, cursor, optionsMap), cursor, tables);
    } catch (BigQueryRetryHelperException e) {
      throw BigQueryException.translateAndThrow(e);
    }
  }

  private static Page<Model> listModels(
      final DatasetId datasetId,
      final BigQueryOptions serviceOptions,
      final Map<BigQueryRpc.Option, ?> optionsMap) {
    try {
      Tuple<String, Iterable<com.google.api.services.bigquery.model.Model>> result =
          BigQueryRetryHelper.runWithRetries(
              new Callable<
                  Tuple<String, Iterable<com.google.api.services.bigquery.model.Model>>>() {
                @Override
                public Tuple<String, Iterable<com.google.api.services.bigquery.model.Model>> call()
                    throws IOException {
                  return serviceOptions
                      .getBigQueryRpcV2()
                      .listModelsSkipExceptionTranslation(
                          datasetId.getProject(), datasetId.getDataset(), optionsMap);
                }
              },
              serviceOptions.getRetrySettings(),
              BigQueryRetryHelper.maybeWrapForHttpRetry(serviceOptions.getResultRetryAlgorithm()),
              serviceOptions.getClock(),
              EMPTY_RETRY_CONFIG,
              serviceOptions.isOpenTelemetryTracingEnabled(),
              serviceOptions.getOpenTelemetryTracer());
      String cursor = result.x();
      Iterable<Model> models =
          Iterables.transform(
              result.y(),
              new Function<com.google.api.services.bigquery.model.Model, Model>() {
                @Override
                public Model apply(com.google.api.services.bigquery.model.Model model) {
                  return Model.fromPb(serviceOptions.getService(), model);
                }
              });
      return new PageImpl<>(
          new ModelPageFetcher(datasetId, serviceOptions, cursor, optionsMap), cursor, models);
    } catch (BigQueryRetryHelperException e) {
      throw BigQueryException.translateAndThrow(e);
    }
  }

  private static Page<Routine> listRoutines(
      final DatasetId datasetId,
      final BigQueryOptions serviceOptions,
      final Map<BigQueryRpc.Option, ?> optionsMap) {
    try {
      Tuple<String, Iterable<com.google.api.services.bigquery.model.Routine>> result =
          BigQueryRetryHelper.runWithRetries(
              new Callable<
                  Tuple<String, Iterable<com.google.api.services.bigquery.model.Routine>>>() {
                @Override
                public Tuple<String, Iterable<com.google.api.services.bigquery.model.Routine>>
                    call() throws IOException {
                  return serviceOptions
                      .getBigQueryRpcV2()
                      .listRoutinesSkipExceptionTranslation(
                          datasetId.getProject(), datasetId.getDataset(), optionsMap);
                }
              },
              serviceOptions.getRetrySettings(),
              BigQueryRetryHelper.maybeWrapForHttpRetry(serviceOptions.getResultRetryAlgorithm()),
              serviceOptions.getClock(),
              EMPTY_RETRY_CONFIG,
              serviceOptions.isOpenTelemetryTracingEnabled(),
              serviceOptions.getOpenTelemetryTracer());
      String cursor = result.x();
      Iterable<Routine> routines =
          Iterables.transform(
              result.y(),
              new Function<com.google.api.services.bigquery.model.Routine, Routine>() {
                @Override
                public Routine apply(com.google.api.services.bigquery.model.Routine routinePb) {
                  return Routine.fromPb(serviceOptions.getService(), routinePb);
                }
              });
      return new PageImpl<>(
          new RoutinePageFetcher(datasetId, serviceOptions, cursor, optionsMap), cursor, routines);
    } catch (BigQueryRetryHelperException e) {
      throw BigQueryException.translateAndThrow(e);
    }
  }

  @Override
  public InsertAllResponse insertAll(InsertAllRequest request) {
    // This API inserts the specified rows into a table using the BigQuery insertAll API.
    // Note: To prevent duplicate rows, this method does not perform automatic retries unless
    // insert IDs are provided. Transient service errors (such as UNAVAILABLE) may be thrown and
    // should be handled by the caller.
    final TableId tableId =
        request
            .getTable()
            .setProjectId(
                Strings.isNullOrEmpty(request.getTable().getProject())
                    ? getOptions().getProjectId()
                    : request.getTable().getProject());
    final TableDataInsertAllRequest requestPb = new TableDataInsertAllRequest();
    requestPb.setIgnoreUnknownValues(request.ignoreUnknownValues());
    requestPb.setSkipInvalidRows(request.skipInvalidRows());
    requestPb.setTemplateSuffix(request.getTemplateSuffix());
    // Using an array of size 1 here to have a mutable boolean variable, which can
    // be modified in
    // an anonymous inner class.
    final boolean[] allInsertIdsSet = {true};
    List<Rows> rowsPb =
        FluentIterable.from(request.getRows())
            .transform(
                new Function<RowToInsert, Rows>() {
                  @Override
                  public Rows apply(RowToInsert rowToInsert) {
                    allInsertIdsSet[0] &= rowToInsert.getId() != null;
                    return new Rows()
                        .setInsertId(rowToInsert.getId())
                        .setJson(rowToInsert.getContent());
                  }
                })
            .toList();
    requestPb.setRows(rowsPb);

    TableDataInsertAllResponse responsePb;
    Span insertAll = null;
    if (getOptions().isOpenTelemetryTracingEnabled()
        && getOptions().getOpenTelemetryTracer() != null) {
      insertAll =
          getOptions()
              .getOpenTelemetryTracer()
              .spanBuilder("com.google.cloud.bigquery.BigQuery.insertAll")
              .setAllAttributes(request.getOtelAttributes())
              .startSpan();
    }
    try (Scope insertAllScope = insertAll != null ? insertAll.makeCurrent() : null) {
      if (allInsertIdsSet[0]) {
        // allowing retries only if all row insertIds are set (used for deduplication)
        try {
          responsePb =
              BigQueryRetryHelper.runWithRetries(
                  new Callable<TableDataInsertAllResponse>() {
                    @Override
                    public TableDataInsertAllResponse call() throws Exception {
                      return bigQueryRpc.insertAllSkipExceptionTranslation(
                          tableId.getProject(),
                          tableId.getDataset(),
                          tableId.getTable(),
                          requestPb);
                    }
                  },
                  getOptions().getRetrySettings(),
                  getOptions().getResultRetryAlgorithm(),
                  getOptions().getClock(),
                  EMPTY_RETRY_CONFIG,
                  getOptions().isOpenTelemetryTracingEnabled(),
                  getOptions().getOpenTelemetryTracer());
        } catch (BigQueryRetryHelperException e) {
          throw BigQueryException.translateAndThrow(e);
        }
      } else {
        // Use insertAll that translate the exception as we are not retrying.
        responsePb =
            bigQueryRpc.insertAll(
                tableId.getProject(), tableId.getDataset(), tableId.getTable(), requestPb);
      }

      return InsertAllResponse.fromPb(responsePb);
    } finally {
      if (insertAll != null) {
        insertAll.end();
      }
    }
  }

  @Override
  public TableResult listTableData(
      String datasetId, String tableId, TableDataListOption... options) {
    return listTableData(TableId.of(datasetId, tableId), options);
  }

  @Override
  public TableResult listTableData(TableId tableId, TableDataListOption... options) {
    return listTableData(tableId, null, options);
  }

  @Override
  public TableResult listTableData(
      String datasetId, String tableId, Schema schema, TableDataListOption... options) {
    return listTableData(TableId.of(datasetId, tableId), schema, options);
  }

  @Override
  public TableResult listTableData(TableId tableId, Schema schema, TableDataListOption... options) {
    Tuple<? extends Page<FieldValueList>, Long> data =
        listTableData(tableId, schema, getOptions(), optionMap(options));
    Span tableDataList = null;
    if (getOptions().isOpenTelemetryTracingEnabled()
        && getOptions().getOpenTelemetryTracer() != null) {
      tableDataList =
          getOptions()
              .getOpenTelemetryTracer()
              .spanBuilder("com.google.cloud.bigquery.BigQuery.listTableData")
              .setAllAttributes(tableId.getOtelAttributes())
              .setAllAttributes(otelAttributesFromOptions(options))
              .startSpan();
    }
    try (Scope tableDataListScope = tableDataList != null ? tableDataList.makeCurrent() : null) {
      return TableResult.newBuilder()
          .setSchema(schema)
          .setTotalRows(data.y())
          .setPageNoSchema(data.x())
          .setRowsInPage((long) Iterables.size(data.x().getValues()))
          .build();
    } finally {
      if (tableDataList != null) {
        tableDataList.end();
      }
    }
  }

  private static Tuple<? extends Page<FieldValueList>, Long> listTableData(
      final TableId tableId,
      final Schema schema,
      final BigQueryOptions serviceOptions,
      final Map<BigQueryRpc.Option, ?> optionsMap) {
    try {
      final TableId completeTableId =
          tableId.setProjectId(
              Strings.isNullOrEmpty(tableId.getProject())
                  ? serviceOptions.getProjectId()
                  : tableId.getProject());
      TableDataList result =
          BigQueryRetryHelper.runWithRetries(
              new Callable<TableDataList>() {
                @Override
                public TableDataList call() throws IOException {
                  return serviceOptions
                      .getBigQueryRpcV2()
                      .listTableDataSkipExceptionTranslation(
                          completeTableId.getProject(),
                          completeTableId.getDataset(),
                          completeTableId.getTable(),
                          optionsMap);
                }
              },
              serviceOptions.getRetrySettings(),
              BigQueryRetryHelper.maybeWrapForHttpRetry(serviceOptions.getResultRetryAlgorithm()),
              serviceOptions.getClock(),
              EMPTY_RETRY_CONFIG,
              serviceOptions.isOpenTelemetryTracingEnabled(),
              serviceOptions.getOpenTelemetryTracer());
      String cursor = result.getPageToken();
      Map<BigQueryRpc.Option, ?> pageOptionMap =
          Strings.isNullOrEmpty(cursor) ? optionsMap : optionMap(TableDataListOption.startIndex(0));
      return Tuple.of(
          new PageImpl<>(
              new TableDataPageFetcher(tableId, schema, serviceOptions, cursor, pageOptionMap),
              cursor,
              transformTableData(result.getRows(), schema, serviceOptions.getDataFormatOptions())),
          result.getTotalRows());
    } catch (BigQueryRetryHelperException e) {
      throw BigQueryException.translateAndThrow(e);
    }
  }

  private static Iterable<FieldValueList> transformTableData(
      Iterable<TableRow> tableDataPb, final Schema schema, DataFormatOptions dataFormatOptions) {
    final boolean useInt64Timestamps =
        dataFormatOptions.useInt64Timestamp()
            || dataFormatOptions.timestampFormatOptions()
                == DataFormatOptions.TimestampFormatOptions.INT64;
    return ImmutableList.copyOf(
        Iterables.transform(
            tableDataPb != null ? tableDataPb : ImmutableList.<TableRow>of(),
            new Function<TableRow, FieldValueList>() {
              FieldList fields = schema != null ? schema.getFields() : null;

              @Override
              public FieldValueList apply(TableRow rowPb) {
                return FieldValueList.fromPb(rowPb.getF(), fields, useInt64Timestamps);
              }
            }));
  }

  @Override
  public Job getJob(String jobId, JobOption... options) {
    return getJob(JobId.of(jobId), options);
  }

  @Override
  public Job getJob(JobId jobId, JobOption... options) {
    final Map<BigQueryRpc.Option, ?> optionsMap = optionMap(options);
    final JobId completeJobId =
        jobId
            .setProjectId(getOptions().getProjectId())
            .setLocation(
                jobId.getLocation() == null && getOptions().getLocation() != null
                    ? getOptions().getLocation()
                    : jobId.getLocation());
    Span jobGet = null;
    if (getOptions().isOpenTelemetryTracingEnabled()
        && getOptions().getOpenTelemetryTracer() != null) {
      jobGet =
          getOptions()
              .getOpenTelemetryTracer()
              .spanBuilder("com.google.cloud.bigquery.BigQuery.getJob")
              .setAllAttributes(completeJobId.getOtelAttributes())
              .setAllAttributes(otelAttributesFromOptions(options))
              .startSpan();
    }
    try (Scope jobGetScope = jobGet != null ? jobGet.makeCurrent() : null) {
      com.google.api.services.bigquery.model.Job answer =
          BigQueryRetryHelper.runWithRetries(
              new Callable<com.google.api.services.bigquery.model.Job>() {
                @Override
                public com.google.api.services.bigquery.model.Job call() throws IOException {
                  return bigQueryRpc.getJobSkipExceptionTranslation(
                      completeJobId.getProject(),
                      completeJobId.getJob(),
                      completeJobId.getLocation(),
                      optionsMap);
                }
              },
              getOptions().getRetrySettings(),
              BigQueryRetryHelper.maybeWrapForHttpRetry(getOptions().getResultRetryAlgorithm()),
              getOptions().getClock(),
              EMPTY_RETRY_CONFIG,
              getOptions().isOpenTelemetryTracingEnabled(),
              getOptions().getOpenTelemetryTracer());
      return Job.fromPb(this, answer);
    } catch (BigQueryRetryHelperException e) {
      if (isRetryErrorCodeHttpNotFound(e)) {
        if (getOptions().getThrowNotFound()) {
          throw new BigQueryException(HTTP_NOT_FOUND, "Job not found");
        }
        return null;
      }
      throw BigQueryException.translateAndThrow(e);
    } finally {
      if (jobGet != null) {
        jobGet.end();
      }
    }
  }

  @Override
  public Page<Job> listJobs(JobListOption... options) {
    Span jobsList = null;
    if (getOptions().isOpenTelemetryTracingEnabled()
        && getOptions().getOpenTelemetryTracer() != null) {
      jobsList =
          getOptions()
              .getOpenTelemetryTracer()
              .spanBuilder("com.google.cloud.bigquery.BigQuery.listJobs")
              .setAllAttributes(otelAttributesFromOptions(options))
              .startSpan();
    }
    try (Scope jobsListScope = jobsList != null ? jobsList.makeCurrent() : null) {
      return listJobs(getOptions(), optionMap(options));
    } finally {
      if (jobsList != null) {
        jobsList.end();
      }
    }
  }

  private static Page<Job> listJobs(
      final BigQueryOptions serviceOptions, final Map<BigQueryRpc.Option, ?> optionsMap) {
    try {
      Tuple<String, Iterable<com.google.api.services.bigquery.model.Job>> result =
          BigQueryRetryHelper.runWithRetries(
              new Callable<Tuple<String, Iterable<com.google.api.services.bigquery.model.Job>>>() {
                @Override
                public Tuple<String, Iterable<com.google.api.services.bigquery.model.Job>> call()
                    throws IOException {
                  return serviceOptions
                      .getBigQueryRpcV2()
                      .listJobsSkipExceptionTranslation(serviceOptions.getProjectId(), optionsMap);
                }
              },
              serviceOptions.getRetrySettings(),
              BigQueryRetryHelper.maybeWrapForHttpRetry(serviceOptions.getResultRetryAlgorithm()),
              serviceOptions.getClock(),
              EMPTY_RETRY_CONFIG,
              serviceOptions.isOpenTelemetryTracingEnabled(),
              serviceOptions.getOpenTelemetryTracer());
      String cursor = result.x();
      Iterable<Job> jobs =
          Iterables.transform(
              result.y(),
              new Function<com.google.api.services.bigquery.model.Job, Job>() {
                @Override
                public Job apply(com.google.api.services.bigquery.model.Job job) {
                  return Job.fromPb(serviceOptions.getService(), job);
                }
              });
      return new PageImpl<>(new JobPageFetcher(serviceOptions, cursor, optionsMap), cursor, jobs);
    } catch (BigQueryRetryHelperException e) {
      throw BigQueryException.translateAndThrow(e);
    }
  }

  @Override
  public boolean cancel(String jobId) {
    return cancel(JobId.of(jobId));
  }

  @Override
  public boolean cancel(JobId jobId) {
    final JobId completeJobId =
        jobId
            .setProjectId(getOptions().getProjectId())
            .setLocation(
                jobId.getLocation() == null && getOptions().getLocation() != null
                    ? getOptions().getLocation()
                    : jobId.getLocation());
    Span jobCancel = null;
    if (getOptions().isOpenTelemetryTracingEnabled()
        && getOptions().getOpenTelemetryTracer() != null) {
      jobCancel =
          getOptions()
              .getOpenTelemetryTracer()
              .spanBuilder("com.google.cloud.bigquery.BigQuery.cancelJob")
              .setAllAttributes(completeJobId.getOtelAttributes())
              .startSpan();
    }
    try (Scope jobCancelScope = jobCancel != null ? jobCancel.makeCurrent() : null) {
      return BigQueryRetryHelper.runWithRetries(
          new Callable<Boolean>() {
            @Override
            public Boolean call() throws IOException {
              return bigQueryRpc.cancelSkipExceptionTranslation(
                  completeJobId.getProject(), completeJobId.getJob(), completeJobId.getLocation());
            }
          },
          getOptions().getRetrySettings(),
          BigQueryRetryHelper.maybeWrapForHttpRetry(getOptions().getResultRetryAlgorithm()),
          getOptions().getClock(),
          EMPTY_RETRY_CONFIG,
          getOptions().isOpenTelemetryTracingEnabled(),
          getOptions().getOpenTelemetryTracer());
    } catch (BigQueryRetryHelperException e) {
      if (isRetryErrorCodeHttpNotFound(e)) {
        return false;
      }
      throw BigQueryException.translateAndThrow(e);
    } finally {
      if (jobCancel != null) {
        jobCancel.end();
      }
    }
  }

  @Override
  public TableResult query(QueryJobConfiguration configuration, JobOption... options)
      throws InterruptedException, JobException {
    return query(configuration, null, options);
  }

  /**
   * Executes a fast-path query RPC via {@code jobs.query}.
   *
   * <p>Per-call retry options ({@link BigQuery.JobOption#retryOptions(RetryOption...)} and {@link
   * BigQuery.JobOption#bigQueryRetryConfig(BigQueryRetryConfig)}) govern this initial submission
   * RPC so fast-path queries match {@link #create(JobInfo, JobOption...)}. Retries reuse the
   * request's {@code requestId} for server-side idempotency. If the query does not finish within
   * the RPC timeout, callers still transition to default polling rather than applying RPC attempt
   * caps to the polling loop.
   */
  private Object queryRpc(final String projectId, final QueryRequest content, JobOption... options)
      throws InterruptedException {
    final Map<BigQueryRpc.Option, ?> optionsMap = optionMap(options);
    com.google.api.services.bigquery.model.QueryResponse results;
    Span queryRpc = null;
    if (getOptions().isOpenTelemetryTracingEnabled()
        && getOptions().getOpenTelemetryTracer() != null) {
      queryRpc =
          getOptions()
              .getOpenTelemetryTracer()
              .spanBuilder("com.google.cloud.bigquery.BigQuery.queryRpc")
              .setAttribute("bq.query.project_id", projectId)
              .setAllAttributes(otelAttributesFromQueryRequest(content))
              .setAllAttributes(otelAttributesFromOptions(options))
              .startSpan();
    }
    try (Scope queryRpcScope = queryRpc != null ? queryRpc.makeCurrent() : null) {
      results =
          BigQueryRetryHelper.runWithRetries(
              new Callable<com.google.api.services.bigquery.model.QueryResponse>() {
                @Override
                public com.google.api.services.bigquery.model.QueryResponse call()
                    throws IOException {
                  return bigQueryRpc.queryRpcSkipExceptionTranslation(projectId, content);
                }
              },
              resolveRetrySettings(optionsMap),
              getOptions().getResultRetryAlgorithm(),
              getOptions().getClock(),
              resolveBigQueryRetryConfig(optionsMap),
              getOptions().isOpenTelemetryTracingEnabled(),
              getOptions().getOpenTelemetryTracer());
    } catch (BigQueryRetryHelper.BigQueryRetryHelperException e) {
      throw BigQueryException.translateAndThrow(e);
    } finally {
      if (queryRpc != null) {
        queryRpc.end();
      }
    }

    if (results.getErrors() != null) {
      List<BigQueryError> bigQueryErrors =
          Lists.transform(results.getErrors(), BigQueryError.FROM_PB_FUNCTION);
      // Throwing BigQueryException since there may be no JobId and we want to stay consistent
      // with the case where there is an HTTP error
      throw new BigQueryException(bigQueryErrors);
    }

    long numRows;
    Schema schema;
    if (Boolean.TRUE.equals(results.getJobComplete()) && results.getSchema() != null) {
      schema = Schema.fromPb(results.getSchema());
      if (results.getNumDmlAffectedRows() == null && results.getTotalRows() == null) {
        numRows = 0L;
      } else if (results.getNumDmlAffectedRows() != null) {
        numRows = results.getNumDmlAffectedRows();
      } else {
        numRows = results.getTotalRows().longValue();
      }
    } else {
      // Query is long running (> 10s) and hasn't completed yet, or query completed but didn't
      // return the schema, fallback. Some operations don't return the schema and can be optimized
      // here, but this is left as future work.
      JobId jobId = JobId.fromPb(results.getJobReference());
      return getJob(jobId, options);
    }

    if (results.getPageToken() != null) {
      JobId jobId = JobId.fromPb(results.getJobReference());
      String cursor = results.getPageToken();
      return newTableResultBuilder(results)
          .setSchema(schema)
          .setPageNoSchema(
              new PageImpl<>(
                  // fetch next pages of results
                  new QueryPageFetcher(jobId, schema, getOptions(), cursor, optionsMap),
                  cursor,
                  transformTableData(
                      results.getRows(), schema, getOptions().getDataFormatOptions())))
          .setJobId(jobId)
          .setRowsInPage(results.getRows() != null ? (long) results.getRows().size() : 0L)
          .build();
    }
    // only 1 page of result
    return newTableResultBuilder(results)
        .setSchema(schema)
        .setPageNoSchema(
            new PageImpl<>(
                new TableDataPageFetcher(null, schema, getOptions(), null, optionsMap),
                null,
                transformTableData(results.getRows(), schema, getOptions().getDataFormatOptions())))
        // Return the JobID of the successful job
        .setJobId(
            results.getJobReference() != null ? JobId.fromPb(results.getJobReference()) : null)
        .setRowsInPage(results.getRows() != null ? (long) results.getRows().size() : 0L)
        .build();
  }

  private static TableResult.Builder newTableResultBuilder(
      com.google.api.services.bigquery.model.QueryResponse results) {
    StatementType statementType =
        results.getStatementType() != null
            ? StatementType.valueOf(results.getStatementType())
            : null;
    return TableResult.newBuilder()
        .setTotalRows(getNumRows(results))
        .setQueryId(results.getQueryId())
        .setJobCreationReason(
            results.getJobCreationReason() != null
                ? JobCreationReason.fromPb(results.getJobCreationReason())
                : null)
        .setStatementType(statementType)
        .setTotalBytesBilled(results.getTotalBytesBilled())
        .setTotalBytesProcessed(results.getTotalBytesProcessed())
        .setTotalSlotMs(results.getTotalSlotMs())
        .setNumDmlAffectedRows(results.getNumDmlAffectedRows())
        .setSessionInfo(
            results.getSessionInfo() != null ? SessionInfo.fromPb(results.getSessionInfo()) : null)
        .setCacheHit(results.getCacheHit());
  }

  private static long getNumRows(com.google.api.services.bigquery.model.QueryResponse results) {
    if (results.getNumDmlAffectedRows() == null && results.getTotalRows() == null) {
      return 0L;
    } else if (results.getNumDmlAffectedRows() != null) {
      return results.getNumDmlAffectedRows();
    } else {
      return results.getTotalRows().longValue();
    }
  }

  /**
   * Executes a fast-path query RPC request expecting Arrow-formatted wire response.
   *
   * <p>Deserializes the returned Arrow IPC schema and record batch into standard {@link
   * TableResult} row-based representations, configuring {@link ArrowQueryPageFetcher} for
   * subsequent pages when pagination tokens are returned. Per-call retry options in {@code options}
   * govern this initial {@code jobs.query} RPC (matching {@link #create(JobInfo, JobOption...)} and
   * {@link #queryRpc(String, QueryRequest, JobOption...)}) rather than subsequent polling if the
   * query is incomplete.
   *
   * @param projectId project ID in which to execute the query
   * @param content query request content PB
   * @param options job options
   * @return either a {@link Job} if incomplete/fallback is required, or {@link TableResult}
   * @throws InterruptedException if interrupted while awaiting RPC execution
   */
  private Object queryRpcArrow(
      final String projectId, final QueryRequest content, JobOption... options)
      throws InterruptedException {
    final Map<BigQueryRpc.Option, ?> optionsMap = optionMap(options);
    com.google.api.services.bigquery.model.QueryResponse results;
    Span queryRpc = null;
    if (getOptions().isOpenTelemetryTracingEnabled()
        && getOptions().getOpenTelemetryTracer() != null) {
      queryRpc =
          getOptions()
              .getOpenTelemetryTracer()
              .spanBuilder("com.google.cloud.bigquery.BigQuery.queryRpc")
              .setAttribute("bq.query.project_id", projectId)
              .setAllAttributes(otelAttributesFromQueryRequest(content))
              .setAllAttributes(otelAttributesFromOptions(options))
              .startSpan();
    }
    try (Scope queryRpcScope = queryRpc != null ? queryRpc.makeCurrent() : null) {
      results =
          BigQueryRetryHelper.runWithRetries(
              () -> bigQueryRpc.queryRpcSkipExceptionTranslation(projectId, content),
              resolveRetrySettings(optionsMap),
              getOptions().getResultRetryAlgorithm(),
              getOptions().getClock(),
              resolveBigQueryRetryConfig(optionsMap),
              getOptions().isOpenTelemetryTracingEnabled(),
              getOptions().getOpenTelemetryTracer());
    } catch (BigQueryRetryHelper.BigQueryRetryHelperException e) {
      throw BigQueryException.translateAndThrow(e);
    } finally {
      if (queryRpc != null) {
        queryRpc.end();
      }
    }

    if (results.getErrors() != null) {
      List<BigQueryError> bigQueryErrors =
          Lists.transform(results.getErrors(), BigQueryError.FROM_PB_FUNCTION);
      throw new BigQueryException(bigQueryErrors);
    }

    // If the query is incomplete (took longer than the fast-path timeout), transition
    // to the slow path: retrieve the created job, wait for completion, and read the
    // results using the Storage Read API in Arrow format.
    if (!Boolean.TRUE.equals(results.getJobComplete())) {
      if (results.getJobReference() == null) {
        throw new BigQueryException(
            0, "Query is incomplete, but no job reference was returned to await completion.");
      }
      JobId jobId = JobId.fromPb(results.getJobReference());
      Job job = getJob(jobId, options);
      if (job == null) {
        throw new BigQueryException(0, "Job no longer exists or could not be retrieved: " + jobId);
      }
      Job completedJob = job.waitFor();
      Long maxResults =
          content.getMaxResults() != null ? content.getMaxResults().longValue() : null;
      return readArrowTableResultFromJob(completedJob, maxResults, null, options);
    }

    // If the query completed but the Arrow schema is missing from the response, fail fast.
    if (results.getArrowSchema() == null
        || results.getArrowSchema().getSerializedSchema() == null) {
      throw new BigQueryException(0, "Arrow schema is missing from the response");
    }

    // Deserialize Arrow IPC schema and convert to veneer BigQuery Schema.
    byte[] arrowSchemaBytes = results.getArrowSchema().decodeSerializedSchema();
    org.apache.arrow.vector.types.pojo.Schema arrowSchemaPojo;
    try {
      arrowSchemaPojo = ArrowDeserializer.deserializeSchema(arrowSchemaBytes);
    } catch (IOException e) {
      throw new BigQueryException(0, "Failed to deserialize Arrow schema from response", e);
    }
    Schema schema = ArrowPojoUtils.arrowSchemaToBigQuerySchema(arrowSchemaPojo);

    // Deserialize first page of rows from the Arrow record batch (if present).
    List<FieldValueList> firstPageRows;
    if (results.getArrowRecordBatch() == null
        || results.getArrowRecordBatch().getSerializedRecordBatch() == null) {
      firstPageRows = ImmutableList.of();
    } else {
      try {
        firstPageRows =
            ArrowDeserializer.deserializeRecordBatch(
                results.getArrowRecordBatch().decodeSerializedRecordBatch(),
                schema,
                arrowSchemaPojo);
      } catch (IOException e) {
        throw new BigQueryException(0, "Failed to deserialize Arrow record batch", e);
      }
    }

    // Enforce maxResults limit on the first page if requested.
    if (content.getMaxResults() != null && firstPageRows.size() > content.getMaxResults()) {
      firstPageRows =
          ImmutableList.copyOf(Iterables.limit(firstPageRows, content.getMaxResults().intValue()));
    }

    // Calculate row offset and determine if subsequent pages exist.
    boolean hasMorePages = results.getPageToken() != null;
    long initialRowOffset = (long) firstPageRows.size();

    // Multi-page results: configure ArrowQueryPageFetcher for subsequent tabledata.list calls.
    if (hasMorePages) {
      if (results.getJobReference() == null) {
        throw new BigQueryException(
            0, "More pages exist, but no job reference was returned to fetch them.");
      }
      JobId jobId = JobId.fromPb(results.getJobReference());
      String cursor = results.getPageToken();
      Map<BigQueryRpc.Option, Object> fetcherOptions = new HashMap<>(optionsMap);
      if (content.getMaxResults() != null
          && !fetcherOptions.containsKey(BigQueryRpc.Option.MAX_RESULTS)) {
        fetcherOptions.put(BigQueryRpc.Option.MAX_RESULTS, content.getMaxResults());
      }
      NextPageFetcher<FieldValueList> pageFetcher =
          new ArrowQueryPageFetcher(
              jobId,
              schema,
              arrowSchemaBytes,
              arrowSchemaPojo,
              getOptions(),
              initialRowOffset,
              null,
              fetcherOptions);

      return newTableResultBuilder(results)
          .setSchema(schema)
          .setPageNoSchema(new PageImpl<>(pageFetcher, cursor, firstPageRows))
          .setJobId(jobId)
          .setRowsInPage((long) firstPageRows.size())
          .build();
    }

    // only 1 page of result
    return newTableResultBuilder(results)
        .setSchema(schema)
        .setPageNoSchema(
            new PageImpl<>(
                new TableDataPageFetcher(null, schema, getOptions(), null, optionsMap),
                null,
                firstPageRows))
        .setJobId(
            results.getJobReference() != null ? JobId.fromPb(results.getJobReference()) : null)
        .setRowsInPage((long) firstPageRows.size())
        .build();
  }

  @Override
  public TableResult query(QueryJobConfiguration configuration, JobId jobId, JobOption... options)
      throws InterruptedException, JobException {
    Object result = queryWithTimeout(configuration, jobId, null, options);
    if (result instanceof Job) {
      return ((Job) result).getQueryResults();
    }
    return (TableResult) result;
  }

  @Override
  public Object queryWithTimeout(
      QueryJobConfiguration configuration, JobId jobId, Long timeoutMs, JobOption... options)
      throws InterruptedException, JobException {
    Job.checkNotDryRun(configuration, "query");

    // If JobCreationMode is not explicitly set, update it with default value;
    if (configuration.getJobCreationMode() == null) {
      configuration =
          configuration.toBuilder()
              .setJobCreationMode(getOptions().getDefaultJobCreationMode())
              .build();
    }

    Span querySpan = null;
    if (getOptions().isOpenTelemetryTracingEnabled()
        && getOptions().getOpenTelemetryTracer() != null) {
      querySpan =
          getOptions()
              .getOpenTelemetryTracer()
              .spanBuilder("com.google.cloud.bigquery.BigQuery.queryWithTimeout")
              .setAllAttributes(jobId != null ? jobId.getOtelAttributes() : Attributes.empty())
              .setAllAttributes(otelAttributesFromOptions(options))
              .startSpan();
    }
    try (Scope queryScope = querySpan != null ? querySpan.makeCurrent() : null) {
      // The fast query path (jobs.query API) is preferred to reduce latency by avoiding
      // the slow fallback path (jobs.insert API). We will opt to use it if the configuration
      // and JobId allow (i.e. if all parameters passed in configuration are supported).
      QueryRequestInfo requestInfo =
          new QueryRequestInfo(configuration, getOptions().getDataFormatOptions());
      // Fast query path is not possible if job is specified in the JobID object.
      // Respect Job field value in JobId specified by user.
      // Specifying it will force the query to take the slower path.
      if (requestInfo.isFastQuerySupported() && (jobId == null || jobId.getJob() == null)) {
        // Be careful when setting the projectID in JobId, if a projectID is specified in the JobId,
        // the job created by the query method will use that project. This may cause the query to
        // fail with "Access denied" if the project do not have enough permissions to run the job.

        String projectId =
            jobId != null && jobId.getProject() != null
                ? jobId.getProject()
                : getOptions().getProjectId();
        QueryRequest content = requestInfo.toPb();
        // Be careful when setting the location, if a location is specified in the BigQueryOption or
        // JobId the job created by the query method will be in that location, even if the table to
        // be
        // queried is in a different location. This may cause the query to fail with
        // "BigQueryException: Not found"
        if (jobId != null && jobId.getLocation() != null) {
          content.setLocation(jobId.getLocation());
        } else if (getOptions().getLocation() != null) {
          content.setLocation(getOptions().getLocation());
        }
        if (timeoutMs != null) {
          content.setTimeoutMs(timeoutMs);
        }

        if (configuration.getQueryResultsFormat() == QueryResultsFormat.ARROW) {
          return queryRpcArrow(projectId, content, options);
        }
        return queryRpc(projectId, content, options);
      }
      if (configuration.getQueryResultsFormat() == QueryResultsFormat.ARROW) {
        return queryFallbackArrow(jobId, configuration, options);
      }
      return create(JobInfo.of(jobId, configuration), options);
    } finally {
      if (querySpan != null) {
        querySpan.end();
      }
    }
  }

  @Override
  public ArrowQueryResult queryArrow(QueryJobConfiguration configuration, JobOption... options)
      throws InterruptedException, JobException {
    return queryArrow(configuration, (JobId) null, options);
  }

  @Override
  public ArrowQueryResult queryArrow(
      QueryJobConfiguration configuration, JobId jobId, JobOption... options)
      throws InterruptedException, JobException {
    checkNotNull(configuration, "configuration cannot be null");
    Job.checkNotDryRun(configuration, "queryArrow");
    if (configuration.getQueryResultsFormat() != QueryResultsFormat.ARROW) {
      throw new IllegalArgumentException(
          "QueryResultsFormat must be set to ARROW when calling queryArrow().");
    }
    Span querySpan = null;
    if (getOptions().isOpenTelemetryTracingEnabled()
        && getOptions().getOpenTelemetryTracer() != null) {
      querySpan =
          getOptions()
              .getOpenTelemetryTracer()
              .spanBuilder("com.google.cloud.bigquery.BigQuery.queryArrow")
              .setAllAttributes(jobId != null ? jobId.getOtelAttributes() : Attributes.empty())
              .setAllAttributes(otelAttributesFromOptions(options))
              .startSpan();
    }
    try (Scope queryScope = querySpan != null ? querySpan.makeCurrent() : null) {
      // Ensure default JobCreationMode is JOB_CREATION_OPTIONAL
      QueryJobConfiguration arrowConfig = configuration;
      if (arrowConfig.getJobCreationMode() == null) {
        arrowConfig =
            configuration.toBuilder()
                .setJobCreationMode(QueryJobConfiguration.JobCreationMode.JOB_CREATION_OPTIONAL)
                .build();
      }

      QueryRequestInfo requestInfo =
          new QueryRequestInfo(arrowConfig, getOptions().getDataFormatOptions());

      Map<BigQueryRpc.Option, ?> optionsMap =
          options != null ? optionMap(options) : Collections.emptyMap();

      // 2. Check if fast-path query execution is supported. Retry JobOptions are handled purely on
      // the client side and stay on jobs.query, whereas wire options like JobOption.fields() are
      // specific to jobs.insert and force the fallback path.
      boolean hasOnlyRetryOptions = true;
      for (BigQueryRpc.Option rpcOption : optionsMap.keySet()) {
        if (rpcOption != BigQueryRpc.Option.BIGQUERY_RETRY_CONFIG
            && rpcOption != BigQueryRpc.Option.RETRY_OPTIONS) {
          hasOnlyRetryOptions = false;
          break;
        }
      }
      boolean useFastPath =
          requestInfo.isFastQuerySupported()
              && (jobId == null || jobId.getJob() == null)
              && hasOnlyRetryOptions;

      if (useFastPath) {
        // Fast Path: Execute query directly via the jobs.query REST RPC, honoring per-call retry
        // options on this initial RPC to stay consistent with the jobs.insert fallback path.
        String projectId =
            jobId != null && jobId.getProject() != null
                ? jobId.getProject()
                : getOptions().getProjectId();
        QueryRequest content = requestInfo.toPb();
        if (jobId != null && jobId.getLocation() != null) {
          content.setLocation(jobId.getLocation());
        } else if (getOptions().getLocation() != null) {
          content.setLocation(getOptions().getLocation());
        }
        com.google.api.services.bigquery.model.QueryResponse results;
        try {
          results =
              BigQueryRetryHelper.runWithRetries(
                  () -> bigQueryRpc.queryRpcSkipExceptionTranslation(projectId, content),
                  resolveRetrySettings(optionsMap),
                  getOptions().getResultRetryAlgorithm(),
                  getOptions().getClock(),
                  resolveBigQueryRetryConfig(optionsMap),
                  getOptions().isOpenTelemetryTracingEnabled(),
                  getOptions().getOpenTelemetryTracer());
        } catch (BigQueryRetryHelper.BigQueryRetryHelperException e) {
          throw BigQueryException.translateAndThrow(e);
        }

        if (results.getErrors() != null && !results.getErrors().isEmpty()) {
          List<BigQueryError> bigQueryErrors =
              Lists.transform(results.getErrors(), BigQueryError.FROM_PB_FUNCTION);
          throw new BigQueryException(bigQueryErrors);
        }

        JobId actualJobId =
            results.getJobReference() != null ? JobId.fromPb(results.getJobReference()) : jobId;

        // If the query didn't complete within the fast-query timeout, wait for the job and stream
        // from table
        if (results.getJobComplete() != null && !results.getJobComplete()) {
          if (actualJobId == null) {
            throw new BigQueryException(
                0, "Query is incomplete but no job reference was returned.");
          }
          Job job = getJob(actualJobId);
          if (job == null) {
            throw new BigQueryException(
                0, "Query is incomplete and job could not be retrieved: " + actualJobId);
          }
          job = job.waitFor();
          if (job == null) {
            throw new BigQueryException(0, "Job no longer exists or could not be retrieved.");
          }
          if (job.getStatus().getError() != null) {
            throw new BigQueryException(Collections.singletonList(job.getStatus().getError()));
          }
          TableId destinationTable = null;
          if (job.getConfiguration() instanceof QueryJobConfiguration) {
            destinationTable =
                ((QueryJobConfiguration) job.getConfiguration()).getDestinationTable();
          }
          if (destinationTable == null) {
            throw new BigQueryException(
                0, "Unable to resolve destination table for completed query");
          }
          return createArrowQueryResultFromTable(
              destinationTable, job.getJobId(), "completed query");
        }

        // Deserialize Arrow schema and record batch from fast-path query response
        org.apache.arrow.vector.types.pojo.Schema arrowSchema = null;
        if (results.getArrowSchema() != null) {
          try {
            arrowSchema =
                ArrowDeserializer.deserializeSchema(
                    results.getArrowSchema().decodeSerializedSchema());
          } catch (IOException | IllegalArgumentException e) {
            throw new BigQueryException(0, "Failed to deserialize Arrow schema from response", e);
          }
        }

        long numRows = -1L;
        if (results.getNumDmlAffectedRows() != null) {
          numRows = results.getNumDmlAffectedRows();
        } else if (results.getTotalRows() != null) {
          numRows = results.getTotalRows().longValue();
        }

        byte[] initialBatchBytes = null;
        if (results.getArrowRecordBatch() != null
            && results.getArrowRecordBatch().getSerializedRecordBatch() != null) {
          try {
            initialBatchBytes = results.getArrowRecordBatch().decodeSerializedRecordBatch();
          } catch (IllegalArgumentException e) {
            throw new BigQueryException(0, "Failed to decode Arrow record batch from response", e);
          }
        }

        // Construct default Storage Read API stream name for streaming subsequent pages (if job
        // created)
        String streamName = null;
        String jobLocation = null;
        if (actualJobId != null && actualJobId.getJob() != null) {
          String jobProject =
              actualJobId.getProject() != null ? actualJobId.getProject() : projectId;
          jobLocation = actualJobId.getLocation();
          if (jobLocation == null) {
            jobLocation = content.getLocation();
          }
          if (jobLocation == null) {
            jobLocation = getOptions().getLocation();
          }
          if (jobLocation == null) {
            jobLocation = "US";
          }
          streamName =
              String.format(
                  "projects/%s/locations/%s/jobs/%s/streams/_default",
                  jobProject, jobLocation, actualJobId.getJob());
        }

        BigQueryReadClient client = null;
        if (streamName != null) {
          client = getBigQueryReadClient(jobLocation);
        }

        JobCreationReason jobCreationReason =
            results.getJobCreationReason() != null
                ? JobCreationReason.fromPb(results.getJobCreationReason())
                : null;

        return new ArrowQueryResultImpl(
            arrowSchema,
            actualJobId,
            results.getQueryId(),
            jobCreationReason,
            numRows,
            initialBatchBytes,
            streamName,
            client);
      } else {
        // Fallback Path: Submit query job via jobs.insert and stream destination table via Storage
        // Read API
        Job job = create(JobInfo.of(jobId, arrowConfig), options);
        Job completedJob = job.waitFor();

        if (completedJob == null) {
          throw new BigQueryException(0, "Job no longer exists or could not be retrieved.");
        }

        if (completedJob.getStatus().getError() != null) {
          throw new BigQueryException(
              Collections.singletonList(completedJob.getStatus().getError()));
        }

        TableId destinationTable = null;
        if (completedJob.getConfiguration() instanceof QueryJobConfiguration) {
          destinationTable =
              ((QueryJobConfiguration) completedJob.getConfiguration()).getDestinationTable();
        }
        if (destinationTable == null) {
          destinationTable = arrowConfig.getDestinationTable();
        }
        if (destinationTable == null) {
          throw new BigQueryException(0, "Unable to resolve destination table for fallback query");
        }

        return createArrowQueryResultFromTable(
            destinationTable, completedJob.getJobId(), "fallback query");
      }
    } finally {
      if (querySpan != null) {
        querySpan.end();
      }
    }
  }

  /**
   * Creates an {@link ArrowQueryResult} backed by a BigQuery Storage Read API session on the given
   * destination table.
   *
   * @param destinationTable the destination table containing query results
   * @param jobId the ID of the BigQuery query job
   * @param contextMessage context describing why the ReadSession is being created (for error
   *     messages)
   * @return a new {@link ArrowQueryResult} instance
   * @throws BigQueryException if ReadSession creation fails
   */
  private ArrowQueryResult createArrowQueryResultFromTable(
      TableId destinationTable, JobId jobId, String contextMessage) {
    String destProject =
        destinationTable.getProject() != null
            ? destinationTable.getProject()
            : (jobId != null && jobId.getProject() != null
                ? jobId.getProject()
                : getOptions().getProjectId());
    String parent = String.format("projects/%s", destProject);
    String srcTable =
        String.format(
            "projects/%s/datasets/%s/tables/%s",
            destProject, destinationTable.getDataset(), destinationTable.getTable());

    String location =
        (jobId != null && jobId.getLocation() != null)
            ? jobId.getLocation()
            : getOptions().getLocation();
    BigQueryReadClient client = getBigQueryReadClient(location);

    CreateReadSessionRequest request =
        CreateReadSessionRequest.newBuilder()
            .setParent(parent)
            .setReadSession(
                ReadSession.newBuilder().setTable(srcTable).setDataFormat(DataFormat.ARROW))
            .setMaxStreamCount(1)
            .build();
    ReadSession readSession;
    try {
      readSession = client.createReadSession(request);
    } catch (Exception e) {
      throw new BigQueryException(0, "Failed to create ReadSession for " + contextMessage, e);
    }

    return ArrowQueryResultImpl.fromReadSession(readSession, jobId, client);
  }

  /**
   * Reads query result rows from a completed query job's destination table using the Storage Read
   * API in Arrow format, returning a populated {@link TableResult}.
   *
   * @param completedJob the completed query job
   * @param maxResults maximum results requested, or {@code null}
   * @param fallbackDestinationTable fallback destination table if not present on the job
   * @param options query job options
   * @return a {@link TableResult} containing decoded rows and execution metadata
   * @throws BigQueryException if job failed or ReadSession creation fails
   */
  private TableResult readArrowTableResultFromJob(
      Job completedJob, Long maxResults, TableId fallbackDestinationTable, JobOption... options) {
    if (completedJob == null) {
      throw new BigQueryException(0, "Job no longer exists or could not be retrieved.");
    }

    if (completedJob.getStatus().getError() != null) {
      throw new BigQueryException(Collections.singletonList(completedJob.getStatus().getError()));
    }

    // Resolve the destination table containing the query results.
    TableId destinationTable = null;
    if (completedJob.getConfiguration() instanceof QueryJobConfiguration) {
      destinationTable =
          ((QueryJobConfiguration) completedJob.getConfiguration()).getDestinationTable();
    }
    if (destinationTable == null) {
      destinationTable = fallbackDestinationTable;
    }
    if (destinationTable == null) {
      throw new BigQueryException(0, "Unable to resolve destination table for query job");
    }

    // Extract query execution statistics from the completed job metadata.
    JobStatistics.QueryStatistics stats =
        completedJob.getStatistics() instanceof JobStatistics.QueryStatistics
            ? (JobStatistics.QueryStatistics) completedJob.getStatistics()
            : null;

    StatementType statementType = stats != null ? stats.getStatementType() : null;
    Long totalBytesBilled = stats != null ? stats.getTotalBytesBilled() : null;
    Long totalBytesProcessed = stats != null ? stats.getTotalBytesProcessed() : null;
    Long totalSlotMs = stats != null ? stats.getTotalSlotMs() : null;
    Long numDmlAffectedRows = stats != null ? stats.getNumDmlAffectedRows() : null;
    Boolean cacheHit = stats != null ? stats.getCacheHit() : null;
    SessionInfo sessionInfo = stats != null ? stats.getSessionInfo() : null;

    // If the completed job is a DDL or DML statement, return immediately without
    // making a Storage Read API createReadSession network call.
    boolean isDml = numDmlAffectedRows != null;
    boolean isDdl = stats != null && stats.getDdlOperationPerformed() != null;
    if (isDml || isDdl) {
      return TableResult.newBuilder()
          .setSchema(stats != null ? stats.getSchema() : null)
          .setTotalRows(isDml ? numDmlAffectedRows : 0L)
          .setPageNoSchema(new PageImpl<>(null, null, ImmutableList.of()))
          .setJobId(completedJob.getJobId())
          .setRowsInPage(0L)
          .setStatementType(statementType)
          .setTotalBytesBilled(totalBytesBilled)
          .setTotalBytesProcessed(totalBytesProcessed)
          .setTotalSlotMs(totalSlotMs)
          .setNumDmlAffectedRows(numDmlAffectedRows)
          .setCacheHit(cacheHit)
          .setSessionInfo(sessionInfo)
          .build();
    }

    // Create a Storage Read API ReadSession targeting the destination table in Arrow format.
    String destProject = destinationTable.getProject();
    if (destProject == null && completedJob.getJobId() != null) {
      destProject = completedJob.getJobId().getProject();
    }
    if (destProject == null) {
      destProject = getOptions().getProjectId();
    }
    String parent = String.format("projects/%s", destProject);
    String srcTable =
        String.format(
            "projects/%s/datasets/%s/tables/%s",
            destProject, destinationTable.getDataset(), destinationTable.getTable());

    BigQueryReadClient client = getBigQueryReadClient();
    CreateReadSessionRequest request =
        CreateReadSessionRequest.newBuilder()
            .setParent(parent)
            .setReadSession(
                ReadSession.newBuilder().setTable(srcTable).setDataFormat(DataFormat.ARROW))
            .setMaxStreamCount(1)
            .build();
    ReadSession readSession;
    try {
      readSession = client.createReadSession(request);
    } catch (Exception e) {
      throw new BigQueryException(0, "Failed to create ReadSession for query job", e);
    }

    // Deserialize the Arrow schema and convert to BigQuery Schema for TableResult metadata.
    org.apache.arrow.vector.types.pojo.Schema arrowSchemaPojo = null;
    byte[] arrowSchemaBytes = null;
    if (readSession.hasArrowSchema()) {
      arrowSchemaBytes = readSession.getArrowSchema().getSerializedSchema().toByteArray();
      try {
        arrowSchemaPojo = ArrowDeserializer.deserializeSchema(arrowSchemaBytes);
      } catch (IOException e) {
        throw new BigQueryException(0, "Failed to deserialize Arrow schema from ReadSession", e);
      }
    }
    Schema schema =
        arrowSchemaPojo != null
            ? ArrowPojoUtils.arrowSchemaToBigQuerySchema(arrowSchemaPojo)
            : (stats != null ? stats.getSchema() : null);

    String streamName =
        readSession.getStreamsCount() > 0 ? readSession.getStreams(0).getName() : null;

    // If the destination table has no data streams (e.g. empty SELECT query results),
    // return an empty TableResult populated with execution statistics.
    if (streamName == null) {
      return TableResult.newBuilder()
          .setSchema(schema)
          .setTotalRows(numDmlAffectedRows != null ? numDmlAffectedRows : 0L)
          .setPageNoSchema(new PageImpl<>(null, null, ImmutableList.of()))
          .setJobId(completedJob.getJobId())
          .setRowsInPage(0L)
          .setStatementType(statementType)
          .setTotalBytesBilled(totalBytesBilled)
          .setTotalBytesProcessed(totalBytesProcessed)
          .setTotalSlotMs(totalSlotMs)
          .setNumDmlAffectedRows(numDmlAffectedRows)
          .setCacheHit(cacheHit)
          .setSessionInfo(sessionInfo)
          .build();
    }

    // Initialize the page fetcher targeting the ReadSession stream to load the first page of rows.
    Map<BigQueryRpc.Option, Object> fetcherOptions = new HashMap<>(optionMap(options));
    if (maxResults != null && !fetcherOptions.containsKey(BigQueryRpc.Option.MAX_RESULTS)) {
      fetcherOptions.put(BigQueryRpc.Option.MAX_RESULTS, maxResults);
    }
    ArrowQueryPageFetcher pageFetcher =
        new ArrowQueryPageFetcher(
            completedJob.getJobId(),
            streamName,
            schema,
            arrowSchemaBytes,
            arrowSchemaPojo,
            getOptions(),
            0L,
            null,
            fetcherOptions);

    Page<FieldValueList> firstPage = pageFetcher.getNextPage();
    List<FieldValueList> firstPageRows =
        firstPage != null ? ImmutableList.copyOf(firstPage.getValues()) : ImmutableList.of();
    long rowsInPage = (long) firstPageRows.size();

    // Determine total row count: prefer DML affected rows, fallback to estimated row count,
    // or actual first page rows returned.
    long totalRows =
        numDmlAffectedRows != null
            ? numDmlAffectedRows
            : (readSession.getEstimatedRowCount() > 0
                ? readSession.getEstimatedRowCount()
                : rowsInPage);

    // Assemble and return the complete TableResult.
    return TableResult.newBuilder()
        .setSchema(schema)
        .setTotalRows(totalRows)
        .setPageNoSchema(
            firstPage != null ? firstPage : new PageImpl<>(null, null, ImmutableList.of()))
        .setJobId(completedJob.getJobId())
        .setRowsInPage(rowsInPage)
        .setStatementType(statementType)
        .setTotalBytesBilled(totalBytesBilled)
        .setTotalBytesProcessed(totalBytesProcessed)
        .setTotalSlotMs(totalSlotMs)
        .setNumDmlAffectedRows(numDmlAffectedRows)
        .setCacheHit(cacheHit)
        .setSessionInfo(sessionInfo)
        .build();
  }

  /**
   * Executes a slow-path query job using {@code jobs.insert}, awaits its completion, and streams
   * the result rows via the BigQuery Storage Read API in Arrow format, wrapping the decoded rows in
   * a {@link TableResult}.
   *
   * @param jobId the job ID, or {@code null}
   * @param configuration the query job configuration
   * @param options query job options
   * @return a {@link TableResult} containing the decoded rows and job execution metadata
   * @throws InterruptedException if interrupted while awaiting job completion
   * @throws BigQueryException if job execution or ReadSession creation fails
   */
  private TableResult queryFallbackArrow(
      JobId jobId, QueryJobConfiguration configuration, JobOption... options)
      throws InterruptedException {
    // Submit the query job via jobs.insert and poll until completion.
    Job job = create(JobInfo.of(jobId, configuration), options);
    Job completedJob = job.waitFor();
    return readArrowTableResultFromJob(
        completedJob, configuration.getMaxResults(), configuration.getDestinationTable(), options);
  }

  @Override
  public QueryResponse getQueryResults(JobId jobId, QueryResultsOption... options) {
    Map<BigQueryRpc.Option, ?> optionsMap = optionMap(options);
    Span getQueryResults = null;
    if (getOptions().isOpenTelemetryTracingEnabled()
        && getOptions().getOpenTelemetryTracer() != null) {
      getQueryResults =
          getOptions()
              .getOpenTelemetryTracer()
              .spanBuilder("com.google.cloud.bigquery.BigQuery.getQueryResults")
              .setAllAttributes(jobId != null ? jobId.getOtelAttributes() : Attributes.empty())
              .setAllAttributes(otelAttributesFromOptions(options))
              .startSpan();
    }
    try (Scope getQueryResultsScope =
        getQueryResults != null ? getQueryResults.makeCurrent() : null) {
      return getQueryResults(jobId, getOptions(), optionsMap);
    } finally {
      if (getQueryResults != null) {
        getQueryResults.end();
      }
    }
  }

  private static QueryResponse getQueryResults(
      JobId jobId,
      final BigQueryOptions serviceOptions,
      final Map<BigQueryRpc.Option, ?> optionsMap) {
    final JobId completeJobId =
        jobId
            .setProjectId(serviceOptions.getProjectId())
            .setLocation(
                jobId.getLocation() == null && serviceOptions.getLocation() != null
                    ? serviceOptions.getLocation()
                    : jobId.getLocation());
    try {
      GetQueryResultsResponse results =
          BigQueryRetryHelper.runWithRetries(
              new Callable<GetQueryResultsResponse>() {
                @Override
                public GetQueryResultsResponse call() throws IOException {
                  return serviceOptions
                      .getBigQueryRpcV2()
                      .getQueryResultsSkipExceptionTranslation(
                          completeJobId.getProject(),
                          completeJobId.getJob(),
                          completeJobId.getLocation(),
                          optionsMap);
                }
              },
              serviceOptions.getRetrySettings(),
              BigQueryRetryHelper.maybeWrapForHttpRetry(serviceOptions.getResultRetryAlgorithm()),
              serviceOptions.getClock(),
              DEFAULT_RETRY_CONFIG,
              serviceOptions.isOpenTelemetryTracingEnabled(),
              serviceOptions.getOpenTelemetryTracer());

      TableSchema schemaPb = results.getSchema();

      ImmutableList.Builder<BigQueryError> errors = ImmutableList.builder();
      if (results.getErrors() != null) {
        for (ErrorProto error : results.getErrors()) {
          errors.add(BigQueryError.fromPb(error));
        }
      }

      return QueryResponse.newBuilder()
          .setCompleted(results.getJobComplete())
          .setSchema(schemaPb == null ? null : Schema.fromPb(schemaPb))
          .setTotalRows(results.getTotalRows() == null ? 0 : results.getTotalRows().longValue())
          .setErrors(errors.build())
          .build();
    } catch (BigQueryRetryHelperException e) {
      throw BigQueryException.translateAndThrow(e);
    }
  }

  @Override
  public TableDataWriteChannel writer(WriteChannelConfiguration writeChannelConfiguration) {
    return writer(JobId.of(), writeChannelConfiguration);
  }

  @Override
  public TableDataWriteChannel writer(
      JobId jobId, WriteChannelConfiguration writeChannelConfiguration) {
    return new TableDataWriteChannel(
        getOptions(),
        jobId.setProjectId(getOptions().getProjectId()),
        writeChannelConfiguration.setProjectId(getOptions().getProjectId()));
  }

  @Override
  public Policy getIamPolicy(TableId tableId, IAMOption... options) {
    final TableId completeTableId =
        tableId.setProjectId(
            Strings.isNullOrEmpty(tableId.getProject())
                ? getOptions().getProjectId()
                : tableId.getProject());

    final Map<BigQueryRpc.Option, ?> optionsMap = optionMap(options);
    Span iamPolicyGet = null;
    if (getOptions().isOpenTelemetryTracingEnabled()
        && getOptions().getOpenTelemetryTracer() != null) {
      iamPolicyGet =
          getOptions()
              .getOpenTelemetryTracer()
              .spanBuilder("com.google.cloud.bigquery.BigQuery.getIamPolicy")
              .setAllAttributes(tableId.getOtelAttributes())
              .setAllAttributes(otelAttributesFromOptions(options))
              .startSpan();
    }
    try (Scope iamPolicyGetScope = iamPolicyGet != null ? iamPolicyGet.makeCurrent() : null) {
      return convertFromApiPolicy(
          BigQueryRetryHelper.runWithRetries(
              new Callable<com.google.api.services.bigquery.model.Policy>() {
                @Override
                public com.google.api.services.bigquery.model.Policy call() throws IOException {
                  return bigQueryRpc.getIamPolicySkipExceptionTranslation(
                      completeTableId.getIAMResourceName(), optionsMap);
                }
              },
              getOptions().getRetrySettings(),
              BigQueryRetryHelper.maybeWrapForHttpRetry(getOptions().getResultRetryAlgorithm()),
              getOptions().getClock(),
              EMPTY_RETRY_CONFIG,
              getOptions().isOpenTelemetryTracingEnabled(),
              getOptions().getOpenTelemetryTracer()));
    } catch (BigQueryRetryHelperException e) {
      throw BigQueryException.translateAndThrow(e);
    } finally {
      if (iamPolicyGet != null) {
        iamPolicyGet.end();
      }
    }
  }

  @Override
  public Policy setIamPolicy(TableId tableId, final Policy policy, IAMOption... options) {
    final TableId completeTableId =
        tableId.setProjectId(
            Strings.isNullOrEmpty(tableId.getProject())
                ? getOptions().getProjectId()
                : tableId.getProject());

    final Map<BigQueryRpc.Option, ?> optionsMap = optionMap(options);
    Span iamPolicySet = null;
    if (getOptions().isOpenTelemetryTracingEnabled()
        && getOptions().getOpenTelemetryTracer() != null) {
      iamPolicySet =
          getOptions()
              .getOpenTelemetryTracer()
              .spanBuilder("com.google.cloud.bigquery.BigQuery.setIamPolicy")
              .setAllAttributes(tableId.getOtelAttributes())
              .setAllAttributes(otelAttributesFromPolicy(policy))
              .setAllAttributes(otelAttributesFromOptions(options))
              .startSpan();
    }
    try (Scope iamPolicySetScope = iamPolicySet != null ? iamPolicySet.makeCurrent() : null) {
      return convertFromApiPolicy(
          BigQueryRetryHelper.runWithRetries(
              new Callable<com.google.api.services.bigquery.model.Policy>() {
                @Override
                public com.google.api.services.bigquery.model.Policy call() throws IOException {
                  return bigQueryRpc.setIamPolicySkipExceptionTranslation(
                      completeTableId.getIAMResourceName(), convertToApiPolicy(policy), optionsMap);
                }
              },
              getOptions().getRetrySettings(),
              getOptions().getResultRetryAlgorithm(),
              getOptions().getClock(),
              EMPTY_RETRY_CONFIG,
              getOptions().isOpenTelemetryTracingEnabled(),
              getOptions().getOpenTelemetryTracer()));
    } catch (BigQueryRetryHelperException e) {
      throw BigQueryException.translateAndThrow(e);
    } finally {
      if (iamPolicySet != null) {
        iamPolicySet.end();
      }
    }
  }

  @Override
  public List<String> testIamPermissions(
      TableId tableId, final List<String> permissions, IAMOption... options) {
    final TableId completeTableId =
        tableId.setProjectId(
            Strings.isNullOrEmpty(tableId.getProject())
                ? getOptions().getProjectId()
                : tableId.getProject());
    final Map<BigQueryRpc.Option, ?> optionsMap = optionMap(options);
    Span testIamPermissions = null;
    if (getOptions().isOpenTelemetryTracingEnabled()
        && getOptions().getOpenTelemetryTracer() != null) {
      testIamPermissions =
          getOptions()
              .getOpenTelemetryTracer()
              .spanBuilder("com.google.cloud.bigquery.BigQuery.testIamPermissions")
              .setAllAttributes(tableId.getOtelAttributes())
              .setAttribute("bq.iam.permissions", permissions.toString())
              .setAllAttributes(otelAttributesFromOptions(options))
              .startSpan();
    }
    try (Scope testIamPermissionsScope =
        testIamPermissions != null ? testIamPermissions.makeCurrent() : null) {
      com.google.api.services.bigquery.model.TestIamPermissionsResponse response =
          BigQueryRetryHelper.runWithRetries(
              new Callable<com.google.api.services.bigquery.model.TestIamPermissionsResponse>() {
                @Override
                public com.google.api.services.bigquery.model.TestIamPermissionsResponse call()
                    throws IOException {
                  return bigQueryRpc.testIamPermissionsSkipExceptionTranslation(
                      completeTableId.getIAMResourceName(), permissions, optionsMap);
                }
              },
              getOptions().getRetrySettings(),
              BigQueryRetryHelper.maybeWrapForHttpRetry(getOptions().getResultRetryAlgorithm()),
              getOptions().getClock(),
              EMPTY_RETRY_CONFIG,
              getOptions().isOpenTelemetryTracingEnabled(),
              getOptions().getOpenTelemetryTracer());
      return response.getPermissions() == null
          ? ImmutableList.of()
          : ImmutableList.copyOf(response.getPermissions());
    } catch (BigQueryRetryHelperException e) {
      throw BigQueryException.translateAndThrow(e);
    } finally {
      if (testIamPermissions != null) {
        testIamPermissions.end();
      }
    }
  }

  @VisibleForTesting
  static Map<BigQueryRpc.Option, ?> optionMap(Option... options) {
    Map<BigQueryRpc.Option, Object> optionMap = Maps.newEnumMap(BigQueryRpc.Option.class);
    for (Option option : options) {
      Object prev = optionMap.put(option.getRpcOption(), option.getValue());
      checkArgument(prev == null, "Duplicate option %s", option);
    }
    return optionMap;
  }

  private static String getFieldAsString(Object field) {
    return field == null ? "null" : field.toString();
  }

  private static Attributes otelAttributesFromOptions(Option... options) {
    Attributes attributes = Attributes.builder().build();
    for (Option option : options) {
      attributes =
          attributes.toBuilder()
              .put("bq.option." + option.getRpcOption().toString(), option.getValue().toString())
              .build();
    }
    return attributes;
  }

  private static Attributes otelAttributesFromQueryRequest(QueryRequest request) {
    return Attributes.builder()
        .put("bq.query.dry_run", getFieldAsString(request.getDryRun()))
        .put("bq.query.job_creation_mode", getFieldAsString(request.getJobCreationMode()))
        .put("bq.query.kind", getFieldAsString(request.getKind()))
        .put("bq.query.location", getFieldAsString(request.getLocation()))
        .put("bq.query.request_id", getFieldAsString(request.getRequestId()))
        .put("bq.query.use_query_cache", getFieldAsString(request.getUseQueryCache()))
        .build();
  }

  private static Attributes otelAttributesFromPolicy(Policy policy) {
    return Attributes.builder()
        .put("bq.policy.version", getFieldAsString(policy.getVersion()))
        .put("bq.policy.bindings", getFieldAsString(policy.getBindings()))
        .build();
  }

  /**
   * Resolves the effective {@link RetrySettings} for a job creation or fast-path query RPC.
   *
   * <p>{@link RetrySettings} is the complete client-wide retry timing configuration on {@link
   * BigQueryOptions} (attempt limits, backoff delays, and total timeout). {@link RetryOption}
   * values passed via {@link BigQuery.JobOption#retryOptions(RetryOption...)} are per-call partial
   * overrides that patch only the specified fields onto the client's {@link RetrySettings} via
   * {@link RetryOption#mergeToSettings}. Both {@code jobs.insert} and fast-path {@code jobs.query}
   * share this helper so per-call timing overrides behave identically regardless of execution path.
   */
  private RetrySettings resolveRetrySettings(Map<BigQueryRpc.Option, ?> optionsMap) {
    RetryOption[] retryOptions = getRetryOptions(optionsMap);
    return retryOptions != null
        ? RetryOption.mergeToSettings(getOptions().getRetrySettings(), retryOptions)
        : getOptions().getRetrySettings();
  }

  /**
   * Resolves the effective {@link BigQueryRetryConfig} for a job creation or fast-path query RPC.
   *
   * <p>Unlike {@link RetrySettings} (which controls retry timing and attempt counts), {@link
   * BigQueryRetryConfig} controls which BigQuery error messages or regexes trigger a retry. A
   * caller-supplied config from {@link BigQuery.JobOption#bigQueryRetryConfig(BigQueryRetryConfig)}
   * replaces {@link #DEFAULT_RETRY_CONFIG} in full (passing an empty config disables message-based
   * retries instead of falling back to defaults).
   */
  private static BigQueryRetryConfig resolveBigQueryRetryConfig(
      Map<BigQueryRpc.Option, ?> optionsMap) {
    BigQueryRetryConfig retryConfig = getBigQueryRetryConfig(optionsMap);
    return retryConfig != null ? retryConfig : DEFAULT_RETRY_CONFIG;
  }

  static BigQueryRetryConfig getBigQueryRetryConfig(Map<BigQueryRpc.Option, ?> options) {
    return (BigQueryRetryConfig)
        options.getOrDefault(BigQueryRpc.Option.BIGQUERY_RETRY_CONFIG, null);
  }

  static RetryOption[] getRetryOptions(Map<BigQueryRpc.Option, ?> options) {
    return (RetryOption[]) options.getOrDefault(BigQueryRpc.Option.RETRY_OPTIONS, null);
  }

  private static boolean isRetryErrorCodeHttpNotFound(BigQueryRetryHelperException e) {
    if (e.getCause() instanceof BigQueryException) {
      if (((BigQueryException) e.getCause()).getCode() == HTTP_NOT_FOUND) {
        return true;
      }
    }
    return false;
  }
}

/*
 * Copyright 2020 Google LLC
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
package com.google.cloud.bigquery.storage.v1;

import com.google.api.core.ApiFuture;
import com.google.api.gax.batching.FlowControlSettings;
import com.google.api.gax.core.CredentialsProvider;
import com.google.api.gax.core.ExecutorProvider;
import com.google.api.gax.retrying.RetrySettings;
import com.google.api.gax.rpc.TransportChannelProvider;
import com.google.gson.JsonArray;
import com.google.protobuf.Descriptors;
import java.io.IOException;
import java.time.Duration;
import java.util.Map;
import org.json.JSONArray;

/**
 * A StreamWriter that can write JSON data (JSONObjects) to BigQuery tables. The JsonStreamWriter is
 * built on top of a StreamWriter, and it simply converts all JSON data to protobuf messages then
 * calls StreamWriter's append() method to write to BigQuery tables. It maintains all StreamWriter
 * functions, but also provides an additional feature: schema update support, where if the BigQuery
 * table schema is updated, users will be able to ingest data on the new schema after some time (in
 * order of minutes).
 */
public class JsonStreamWriter implements AutoCloseable {
  private final SchemaAwareStreamWriter<Object> schemaAwareStreamWriter;
  private static final String CLIENT_ID = "java-jsonwriter";

  /**
   * Constructs the JsonStreamWriter
   *
   * @param builder The Builder object for the JsonStreamWriter
   */
  private JsonStreamWriter(SchemaAwareStreamWriter.Builder<Object> builder)
      throws Descriptors.DescriptorValidationException,
          IllegalArgumentException,
          IOException,
          InterruptedException {
    this.schemaAwareStreamWriter = builder.build();
  }

  /**
   * Writes a JSONArray that contains JSONObjects to the BigQuery table by first converting the JSON
   * data to protobuf messages, then using StreamWriter's append() to write the data at current end
   * of stream. If there is a schema update, the current StreamWriter is closed. A new StreamWriter
   * is created with the updated TableSchema.
   *
   * @param jsonArr The JSON array that contains JSONObjects to be written
   * @return {@code ApiFuture<AppendRowsResponse>} returns an AppendRowsResponse message wrapped in
   *     an ApiFuture
   */
  public ApiFuture<AppendRowsResponse> append(JSONArray jsonArr)
      throws IOException, Descriptors.DescriptorValidationException {
    return this.schemaAwareStreamWriter.append(jsonArr);
  }

  /**
   * Writes a JSONArray that contains JSONObjects to the BigQuery table by first converting the JSON
   * data to protobuf messages, then using StreamWriter's append() to write the data at the
   * specified offset. If there is a schema update, the current StreamWriter is closed. A new
   * StreamWriter is created with the updated TableSchema.
   *
   * @param jsonArr The JSON array that contains JSONObjects to be written
   * @param offset Offset for deduplication
   * @return {@code ApiFuture<AppendRowsResponse>} returns an AppendRowsResponse message wrapped in
   *     an ApiFuture
   */
  public ApiFuture<AppendRowsResponse> append(JSONArray jsonArr, long offset)
      throws IOException, Descriptors.DescriptorValidationException {
    return this.schemaAwareStreamWriter.append(jsonArr, offset);
  }

  private JSONArray gsonToOrgJSON(JsonArray jsonArr) {
    return new JSONArray(jsonArr.toString());
  }

  /**
   * Writes a JsonArray that contains JsonObjects to the BigQuery table by first converting the JSON
   * data to protobuf messages, then using StreamWriter's append() to write the data at current end
   * of stream. If there is a schema update, the current StreamWriter is closed. A new StreamWriter
   * is created with the updated TableSchema.
   *
   * @param jsonArr The JSON array that contains JsonObjects to be written
   * @return {@code ApiFuture<AppendRowsResponse>} returns an AppendRowsResponse message wrapped in
   *     an ApiFuture
   */
  public ApiFuture<AppendRowsResponse> append(JsonArray jsonArr)
      throws IOException, Descriptors.DescriptorValidationException {
    return this.append(jsonArr, -1);
  }

  /**
   * Writes a JsonArray that contains JsonObjects to the BigQuery table by first converting the JSON
   * data to protobuf messages, then using StreamWriter's append() to write the data at the
   * specified offset. If there is a schema update, the current StreamWriter is closed. A new
   * StreamWriter is created with the updated TableSchema.
   *
   * @param jsonArr The JSON array that contains JSONObjects to be written
   * @param offset Offset for deduplication
   * @return {@code ApiFuture<AppendRowsResponse>} returns an AppendRowsResponse message wrapped in
   *     an ApiFuture
   */
  public ApiFuture<AppendRowsResponse> append(JsonArray jsonArr, long offset)
      throws IOException, Descriptors.DescriptorValidationException {
    return this.append(gsonToOrgJSON(jsonArr), offset);
  }

  public String getStreamName() {
    return this.schemaAwareStreamWriter.getStreamName();
  }

  /**
   * @return A unique Id for this writer.
   */
  public String getWriterId() {
    return this.schemaAwareStreamWriter.getWriterId();
  }

  /**
   * Gets current descriptor
   *
   * @return Descriptor
   */
  public Descriptors.Descriptor getDescriptor() {
    return this.schemaAwareStreamWriter.getDescriptor();
  }

  /**
   * Gets the location of the destination
   *
   * @return Descriptor
   */
  public String getLocation() {
    return this.schemaAwareStreamWriter.getLocation();
  }

  /**
   * Returns the wait of a request in Client side before sending to the Server. Request could wait
   * in Client because it reached the client side inflight request limit (adjustable when
   * constructing the Writer). The value is the wait time for the last sent request. A constant high
   * wait value indicates a need for more throughput, you can create a new Stream for to increase
   * the throughput in exclusive stream case, or create a new Writer in the default stream case.
   */
  public long getInflightWaitSeconds() {
    return this.schemaAwareStreamWriter.getInflightWaitSeconds();
  }

  /**
   * @return the missing value interpretation map used for the writer.
   */
  public Map<String, AppendRowsRequest.MissingValueInterpretation>
      getMissingValueInterpretationMap() {
    return this.schemaAwareStreamWriter.getMissingValueInterpretationMap();
  }

  /**
   * newBuilder that constructs a JsonStreamWriter builder with BigQuery client being initialized by
   * StreamWriter by default.
   *
   * <p>Automatic schema updates are disabled when an explicit {@link TableSchema} is passed in; the
   * caller is responsible for providing the latest schema and recreating the writer if the table
   * schema changes. To enable automatic schema refresh on schema update events, use {@link
   * #newBuilder(String, BigQueryWriteClient)} instead. See <a
   * href="https://docs.cloud.google.com/bigquery/docs/write-api-best-practices#handle_schema_updates">Handle
   * schema updates</a> for how BigQuery detects out-of-band table schema changes and how automatic
   * writer reconnection works.
   *
   * @param streamOrTableName name of the stream that must follow
   *     "projects/[^/]+/datasets/[^/]+/tables/[^/]+/streams/[^/]+" or table name
   *     "projects/[^/]+/datasets/[^/]+/tables/[^/]+"
   * @param tableSchema The schema of the table when the stream was created, which is passed back
   *     through {@code WriteStream}
   * @return Builder
   */
  public static Builder newBuilder(String streamOrTableName, TableSchema tableSchema) {
    return new Builder(
        SchemaAwareStreamWriter.newBuilder(
            streamOrTableName, tableSchema, JsonToProtoMessage.INSTANCE));
  }

  /**
   * newBuilder that constructs a JsonStreamWriter builder.
   *
   * <p>Automatic schema updates are disabled when an explicit {@link TableSchema} is passed in; the
   * caller is responsible for providing the latest schema and recreating the writer if the table
   * schema changes. To enable automatic schema refresh on schema update events, use {@link
   * #newBuilder(String, BigQueryWriteClient)} instead. See <a
   * href="https://docs.cloud.google.com/bigquery/docs/write-api-best-practices#handle_schema_updates">Handle
   * schema updates</a> for how BigQuery detects out-of-band table schema changes and how automatic
   * writer reconnection works.
   *
   * @param streamOrTableName name of the stream that must follow
   *     "projects/[^/]+/datasets/[^/]+/tables/[^/]+/streams/[^/]+"
   * @param tableSchema The schema of the table when the stream was created, which is passed back
   *     through {@code WriteStream}
   * @param client
   * @return Builder
   */
  public static Builder newBuilder(
      String streamOrTableName, TableSchema tableSchema, BigQueryWriteClient client) {
    return new Builder(
        SchemaAwareStreamWriter.newBuilder(
            streamOrTableName, tableSchema, client, JsonToProtoMessage.INSTANCE));
  }

  /**
   * newBuilder that constructs a JsonStreamWriter builder with TableSchema being initialized by
   * StreamWriter by default.
   *
   * @param streamOrTableName name of the stream that must follow
   *     "projects/[^/]+/datasets/[^/]+/tables/[^/]+/streams/[^/]+"
   * @param client BigQueryWriteClient
   * @return Builder
   */
  public static Builder newBuilder(String streamOrTableName, BigQueryWriteClient client) {
    return new Builder(
        SchemaAwareStreamWriter.newBuilder(streamOrTableName, client, JsonToProtoMessage.INSTANCE));
  }

  /**
   * Sets the maximum time a request is allowed to wait in the request waiting queue. Under rare
   * conditions, an append request may wait indefinitely for a callback when the underlying network
   * layer does not detect a broken connection. The default timeout is 5 minutes (lowered from 15
   * minutes in <a
   * href="https://github.com/googleapis/java-bigquerystorage/pull/2084">java-bigquerystorage#2084</a>);
   * when exceeded, the connection closes with {@link
   * Exceptions.MaximumRequestCallbackWaitTimeExceededException}. See <a
   * href="https://docs.cloud.google.com/bigquery/docs/write-api-grpc#connections">Storage Write API
   * connections</a> for how client connections handle failures and reconnect.
   */
  public static void setMaxRequestCallbackWaitTime(Duration waitTime) {
    ConnectionWorker.MAXIMUM_REQUEST_CALLBACK_WAIT_TIME = waitTime;
  }

  @Override
  public void close() {
    this.schemaAwareStreamWriter.close();
  }

  /**
   * @return if a Json writer can no longer be used for writing. It is due to either the
   *     JsonStreamWriter is explicitly closed or the underlying connection is broken when
   *     connection pool is not used. Client should recreate JsonStreamWriter in this case.
   */
  public boolean isClosed() {
    return this.schemaAwareStreamWriter.isClosed();
  }

  /**
   * @return if user explicitly closed the writer.
   */
  public boolean isUserClosed() {
    return this.schemaAwareStreamWriter.isUserClosed();
  }

  public static final class Builder {
    private final SchemaAwareStreamWriter.Builder<Object> schemaAwareStreamWriterBuilder;

    private Builder(SchemaAwareStreamWriter.Builder<Object> schemaAwareStreamWriterBuilder) {
      this.schemaAwareStreamWriterBuilder = schemaAwareStreamWriterBuilder.setClientId(CLIENT_ID);
    }

    /**
     * Setter for the underlying StreamWriter's TransportChannelProvider.
     *
     * @param channelProvider
     * @return Builder
     */
    public Builder setChannelProvider(TransportChannelProvider channelProvider) {
      this.schemaAwareStreamWriterBuilder.setChannelProvider(channelProvider);
      return this;
    }

    /**
     * Setter for the underlying StreamWriter's CredentialsProvider.
     *
     * @param credentialsProvider
     * @return Builder
     */
    public Builder setCredentialsProvider(CredentialsProvider credentialsProvider) {
      this.schemaAwareStreamWriterBuilder.setCredentialsProvider(credentialsProvider);
      return this;
    }

    /**
     * Setter for the underlying StreamWriter's ExecutorProvider.
     *
     * @param executorProvider
     * @return
     */
    public Builder setExecutorProvider(ExecutorProvider executorProvider) {
      this.schemaAwareStreamWriterBuilder.setExecutorProvider(executorProvider);
      return this;
    }

    /**
     * Setter for the underlying StreamWriter's FlowControlSettings.
     *
     * @param flowControlSettings
     * @return Builder
     */
    public Builder setFlowControlSettings(FlowControlSettings flowControlSettings) {
      this.schemaAwareStreamWriterBuilder.setFlowControlSettings(flowControlSettings);
      return this;
    }

    /**
     * Stream name on the builder.
     *
     * @return Builder
     */
    public String getStreamName() {
      return this.schemaAwareStreamWriterBuilder.getStreamName();
    }

    /**
     * Setter for the underlying StreamWriter's Endpoint.
     *
     * @param endpoint
     * @return Builder
     */
    public Builder setEndpoint(String endpoint) {
      this.schemaAwareStreamWriterBuilder.setEndpoint(endpoint);
      return this;
    }

    /**
     * Setter for the underlying StreamWriter's universe domain.
     *
     * @param universeDomain the universe domain to use
     * @return Builder
     */
    public Builder setUniverseDomain(String universeDomain) {
      this.schemaAwareStreamWriterBuilder.setUniverseDomain(universeDomain);
      return this;
    }

    /**
     * Setter for a traceId to help identify traffic origin.
     *
     * @param traceId
     * @return Builder
     */
    public Builder setTraceId(String traceId) {
      this.schemaAwareStreamWriterBuilder.setTraceId(traceId);
      return this;
    }

    /**
     * Setter for a ignoreUnkownFields, if true, unknown Json fields to BigQuery will be ignored
     * instead of error out.
     *
     * @param ignoreUnknownFields
     * @return Builder
     */
    public Builder setIgnoreUnknownFields(boolean ignoreUnknownFields) {
      this.schemaAwareStreamWriterBuilder.setIgnoreUnknownFields(ignoreUnknownFields);
      return this;
    }

    /** This parameter is not used. It will be removed soon. */
    public Builder setReconnectAfter10M(boolean reconnectAfter10M) {
      return this;
    }

    /**
     * Enables a static shared bidi-streaming connection pool that would dynamically scale up
     * connections based on backlog within each individual connection. A single table's traffic
     * might be splitted into multiple connections if needed. Different tables' traffic can also be
     * multiplexed within the same connection.
     *
     * <p>Connection pooling is supported only for the {@code _default} stream. Enabling it on an
     * application-created stream throws {@link IllegalArgumentException}. Each pool scales active
     * connections between a lower limit (default 2, configured via {@link
     * ConnectionWorkerPool.Settings.Builder#setMinConnectionsPerRegion(int)}) and an upper limit
     * (default 20, configured via {@link
     * ConnectionWorkerPool.Settings.Builder#setMaxConnectionsPerRegion(int)}), tuned through {@link
     * ConnectionWorkerPool#setOptions(ConnectionWorkerPool.Settings)}. See <a
     * href="https://docs.cloud.google.com/bigquery/docs/write-api-streaming#use_multiplexing">Use
     * multiplexing</a> for enabling connection pooling on default streams in Java, and <a
     * href="https://docs.cloud.google.com/bigquery/docs/write-api-best-practices#connection_pool_management">Connection
     * pool management</a> for multiplexing guidance and per-project concurrent connection limits.
     *
     * <p>Example:
     *
     * <pre>{@code
     * ConnectionWorkerPool.setOptions(
     *     ConnectionWorkerPool.Settings.builder()
     *         .setMinConnectionsPerRegion(4)
     *         .setMaxConnectionsPerRegion(10)
     *         .build());
     * }</pre>
     *
     * @param enableConnectionPool
     * @return Builder
     */
    public Builder setEnableConnectionPool(boolean enableConnectionPool) {
      this.schemaAwareStreamWriterBuilder.setEnableConnectionPool(enableConnectionPool);
      return this;
    }

    /**
     * Location of the table this stream writer is targeting. Connection pools are shared by
     * location.
     *
     * @param location
     * @return Builder
     */
    public Builder setLocation(String location) {
      this.schemaAwareStreamWriterBuilder.setLocation(location);
      return this;
    }

    /**
     * Sets the compression to use for the calls. The compressor must be of type gzip.
     *
     * @param compressorName
     * @return Builder
     */
    public Builder setCompressorName(String compressorName) {
      this.schemaAwareStreamWriterBuilder.setCompressorName(compressorName);
      return this;
    }

    /**
     * Enables client-library automatic retries for individual append requests that BigQuery rejects
     * in {@link AppendRowsResponse#getError()} while the bidirectional gRPC connection remains open
     * (disabled by default).
     *
     * <p>Immediate retry codes: {@code ABORTED}, {@code UNAVAILABLE}, {@code CANCELLED}, {@code
     * DEADLINE_EXCEEDED}, {@code UNKNOWN}, and {@code INTERNAL} on application-created streams.
     *
     * <p>Backoff retry codes: {@code RESOURCE_EXHAUSTED}, and {@code INTERNAL} on the {@code
     * _default} stream.
     *
     * <p>Note that {@link RetrySettings#getMaxAttempts()} sets the maximum number of retry attempts
     * rather than total send attempts ({@code 0} disables retries). This is separate from automatic
     * reconnection when the underlying gRPC connection itself closes or fails to connect, which is
     * enabled by default. See {@link StreamWriter.Builder#setMaxRetryDuration(java.time.Duration)}
     * for connection-level reconnect retries, <a
     * href="https://docs.cloud.google.com/bigquery/docs/reference/storage/rpc/google.cloud.bigquery.storage.v1#google.cloud.bigquery.storage.v1.AppendRowsResponse">AppendRowsResponse</a>
     * for per-request errors returned on an open connection, <a
     * href="https://docs.cloud.google.com/java/docs/client-retries">Configure client-side
     * retries</a> for {@link RetrySettings} backoff delay parameters, <a
     * href="https://docs.cloud.google.com/bigquery/docs/reference/storage/rpc/google.rpc#google.rpc.Code">google.rpc.Code</a>
     * for gRPC status code definitions, <a
     * href="https://docs.cloud.google.com/bigquery/docs/write-api-grpc#connections">Storage Write
     * API connections</a> for how connections handle errors and reconnect, and <a
     * href="https://github.com/googleapis/google-cloud-java/blob/main/java-bigquerystorage/google-cloud-bigquerystorage/src/main/java/com/google/cloud/bigquery/storage/v1/ConnectionWorker.java">ConnectionWorker.java</a>
     * for the client-library implementation of the retryable status code and backoff rules.
     *
     * <p>Example:
     *
     * <pre>{@code
     * RetrySettings retrySettings =
     *     RetrySettings.newBuilder()
     *         .setInitialRetryDelayDuration(java.time.Duration.ofMillis(500)) // applies to backoff retry
     *         .setRetryDelayMultiplier(1.1) // applies to backoff retry
     *         .setMaxAttempts(5) // applies to both immediate and backoff retries (up to 5 retries)
     *         .setMaxRetryDelayDuration(java.time.Duration.ofMinutes(1)) // applies to backoff retry
     *         .build();
     * }</pre>
     *
     * @param retrySettings the retry settings to apply to per-request {@link
     *     AppendRowsResponse#getError()} retries
     * @return this builder
     */
    public Builder setRetrySettings(RetrySettings retrySettings) {
      this.schemaAwareStreamWriterBuilder.setRetrySettings(retrySettings);
      return this;
    }

    /**
     * Enable a latency profiler that would periodically generate a detailed latency report for the
     * top latency requests. This is currently an experimental API.
     */
    public Builder setEnableLatencyProfiler(boolean enableLatencyProfiler) {
      this.schemaAwareStreamWriterBuilder.setEnableLatencyProfiler(enableLatencyProfiler);
      return this;
    }

    /** Enable generation of metrics for OpenTelemetry. */
    public Builder setEnableOpenTelemetry(boolean enableOpenTelemetry) {
      this.schemaAwareStreamWriterBuilder.setEnableOpenTelemetry(enableOpenTelemetry);
      return this;
    }

    /**
     * Sets the default missing value interpretation value if the column is not presented in the
     * missing_value_interpretations map.
     *
     * <p>If this value is set to `DEFAULT_VALUE`, we will always populate default value if the
     * field is missing from json and default value is defined in the column.
     *
     * <p>If this value is set to `NULL_VALUE`, we will always not populate default value.
     */
    public Builder setDefaultMissingValueInterpretation(
        AppendRowsRequest.MissingValueInterpretation defaultMissingValueInterpretation) {
      this.schemaAwareStreamWriterBuilder.setDefaultMissingValueInterpretation(
          defaultMissingValueInterpretation);
      return this;
    }

    /**
     * Sets the missing value interpretation map for the JsonStreamWriter. The input
     * missingValueInterpretationMap is used for all append requests unless otherwise changed.
     *
     * @param missingValueInterpretationMap the missing value interpretation map used by the
     *     JsonStreamWriter.
     * @return Builder
     */
    public Builder setMissingValueInterpretationMap(
        Map<String, AppendRowsRequest.MissingValueInterpretation> missingValueInterpretationMap) {
      this.schemaAwareStreamWriterBuilder.setMissingValueInterpretationMap(
          missingValueInterpretationMap);
      return this;
    }

    /**
     * Builds JsonStreamWriter
     *
     * @return JsonStreamWriter
     */
    public JsonStreamWriter build()
        throws Descriptors.DescriptorValidationException,
            IllegalArgumentException,
            IOException,
            InterruptedException {
      return new JsonStreamWriter(this.schemaAwareStreamWriterBuilder);
    }
  }
}

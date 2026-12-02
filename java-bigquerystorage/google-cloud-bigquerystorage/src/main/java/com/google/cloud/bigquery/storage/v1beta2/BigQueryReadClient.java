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
package com.google.cloud.bigquery.storage.v1beta2;

import com.google.api.core.BetaApi;
import com.google.api.gax.core.BackgroundResource;
import com.google.api.gax.rpc.ServerStreamingCallable;
import com.google.api.gax.rpc.UnaryCallable;
import com.google.cloud.bigquery.storage.v1beta2.stub.EnhancedBigQueryReadStub;
import java.io.IOException;
import java.util.concurrent.TimeUnit;

/**
 * Service Description: BigQuery Read API.
 *
 * <p>The Read API can be used to read data from BigQuery. For new applications, prefer the stable
 * {@link com.google.cloud.bigquery.storage.v1.BigQueryReadClient} in {@code v1}.
 *
 * <p>Reading a table with the Storage Read API is a two-step workflow: first call {@link
 * #createReadSession(CreateReadSessionRequest)} to divide the table into one or more read streams,
 * then iterate through each stream's rows with {@link #readRowsCallable()}. Sample code to get
 * started:
 *
 * <pre>{@code
 * try (BigQueryReadClient bigQueryReadClient = BigQueryReadClient.create()) {
 *   String parent = ProjectName.of("my-project").toString();
 *   String table = TableName.of("my-project", "my-dataset", "my-table").toString();
 *   ReadSession readSession =
 *       ReadSession.newBuilder()
 *           .setTable(table)
 *           .setDataFormat(DataFormat.AVRO)
 *           .build();
 *   // maxStreamCount = 0 lets BigQuery choose an appropriate number of parallel streams.
 *   ReadSession session = bigQueryReadClient.createReadSession(parent, readSession, 0);
 *   if (session.getStreamsCount() > 0) {
 *     ReadRowsRequest readRequest =
 *         ReadRowsRequest.newBuilder()
 *             .setReadStream(session.getStreams(0).getName())
 *             .build();
 *     for (ReadRowsResponse response : bigQueryReadClient.readRowsCallable().call(readRequest)) {
 *       // Deserialize response.getAvroRows() using session.getAvroSchema().
 *     }
 *   }
 * }
 * }</pre>
 *
 * <p>Note: close() needs to be called on the BigQueryReadClient object to clean up resources such
 * as threads. In the example above, try-with-resources is used, which automatically calls close().
 *
 * <p>The surface of this class includes several types of Java methods for each of the API's
 * methods:
 *
 * <ol>
 *   <li>A "flattened" method. With this type of method, the fields of the request type have been
 *       converted into function parameters. It may be the case that not all fields are available as
 *       parameters, and not every API method will have a flattened method entry point.
 *   <li>A "request object" method. This type of method only takes one parameter, a request object,
 *       which must be constructed before the call. Not every API method will have a request object
 *       method.
 *   <li>A "callable" method. This type of method takes no parameters and returns an immutable API
 *       callable object, which can be used to initiate calls to the service.
 * </ol>
 *
 * <p>See the individual methods for example code.
 *
 * <p>Many parameters require resource names to be formatted in a particular way. Use the generated
 * resource-name helper classes (such as {@link ProjectName}, {@link TableName}, and {@link
 * ReadStreamName}) to format and parse resource names.
 *
 * <p>This class can be customized by passing in a custom instance of BigQueryReadSettings to
 * create(). For example:
 *
 * <p>To customize credentials:
 *
 * <pre>{@code
 * BigQueryReadSettings bigQueryReadSettings =
 *     BigQueryReadSettings.newBuilder()
 *         .setCredentialsProvider(FixedCredentialsProvider.create(myCredentials))
 *         .build();
 * try (BigQueryReadClient bigQueryReadClient = BigQueryReadClient.create(bigQueryReadSettings)) {
 *   // Use bigQueryReadClient.
 * }
 * }</pre>
 *
 * <p>To customize the endpoint:
 *
 * <pre>{@code
 * BigQueryReadSettings bigQueryReadSettings =
 *     BigQueryReadSettings.newBuilder().setEndpoint(myEndpoint).build();
 * try (BigQueryReadClient bigQueryReadClient = BigQueryReadClient.create(bigQueryReadSettings)) {
 *   // Use bigQueryReadClient.
 * }
 * }</pre>
 */
@BetaApi
public class BigQueryReadClient implements BackgroundResource {
  private final BigQueryReadSettings settings;
  private final EnhancedBigQueryReadStub stub;

  /** Constructs an instance of BigQueryReadClient with default settings. */
  public static final BigQueryReadClient create() throws IOException {
    return create(BigQueryReadSettings.newBuilder().build());
  }

  /**
   * Constructs an instance of BigQueryReadClient, using the given settings. The channels are
   * created based on the settings passed in, or defaults for any settings that are not set.
   */
  public static final BigQueryReadClient create(BigQueryReadSettings settings) throws IOException {
    return new BigQueryReadClient(settings);
  }

  /**
   * Constructs an instance of BigQueryReadClient, using the given stub for making calls. This is
   * for advanced usage. Prefer {@link BigQueryReadSettings} for standard configuration.
   */
  @BetaApi("A restructuring of stub classes is planned, so this may break in the future")
  public static final BigQueryReadClient create(EnhancedBigQueryReadStub stub) {
    return new BigQueryReadClient(stub);
  }

  /**
   * Constructs an instance of BigQueryReadClient, using the given settings. This is protected so
   * that it is easy to make a subclass, but otherwise, the static factory methods should be
   * preferred.
   */
  protected BigQueryReadClient(BigQueryReadSettings settings) throws IOException {
    this.settings = settings;
    this.stub =
        EnhancedBigQueryReadStub.create(
            settings.getTypedStubSettings(), settings.getReadRowsRetryAttemptListener());
  }

  @BetaApi("A restructuring of stub classes is planned, so this may break in the future")
  protected BigQueryReadClient(EnhancedBigQueryReadStub stub) {
    this.settings = null;
    this.stub = stub;
  }

  public final BigQueryReadSettings getSettings() {
    return settings;
  }

  @BetaApi("A restructuring of stub classes is planned, so this may break in the future")
  public EnhancedBigQueryReadStub getStub() {
    return stub;
  }

  /**
   * Creates a new read session. A read session divides the contents of a BigQuery table into one or
   * more streams, which can then be used to read data from the table. The read session also
   * specifies properties of the data to be read, such as a list of columns or a push-down filter
   * describing the rows to be returned.
   *
   * <p>A particular row can be read by at most one stream. When the caller has reached the end of
   * each stream in the session, then all the data in the table has been read.
   *
   * <p>Data is assigned to each stream such that roughly the same number of rows can be read from
   * each stream. Because the server-side unit for assigning data is collections of rows, the API
   * does not guarantee that each stream will return the same number of rows. Additionally, the
   * limits are enforced based on the number of pre-filtered rows, so some filters can lead to
   * lopsided assignments.
   *
   * <p>Read sessions automatically expire 6 hours after they are created and do not require manual
   * clean-up by the caller. See the <a
   * href="https://docs.cloud.google.com/bigquery/docs/reference/storage/rpc/google.cloud.bigquery.storage.v1beta2#google.cloud.bigquery.storage.v1beta2.BigQueryRead.CreateReadSession">CreateReadSession
   * RPC reference</a> for the 6-hour session expiration behavior and RPC fields, and <a
   * href="https://docs.cloud.google.com/bigquery/docs/reference/storage#create_a_session">Create a
   * session</a> for how read sessions and their expiration window are initialized.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * try (BigQueryReadClient bigQueryReadClient = BigQueryReadClient.create()) {
   *   String parent = ProjectName.of("my-project").toString();
   *   String table = TableName.of("my-project", "my-dataset", "my-table").toString();
   *   ReadSession readSession =
   *       ReadSession.newBuilder()
   *           .setTable(table)
   *           .setDataFormat(DataFormat.AVRO)
   *           .build();
   *   int maxStreamCount = 0;
   *   ReadSession response =
   *       bigQueryReadClient.createReadSession(parent, readSession, maxStreamCount);
   * }
   * }</pre>
   *
   * @param parent Required. The request project that owns the session, in the form of {@code
   *     projects/{project_id}}.
   * @param readSession Required. Session to be created.
   * @param maxStreamCount Max initial number of streams. If unset or zero, the server will provide
   *     a value of streams so as to produce reasonable throughput. Must be non-negative. The number
   *     of streams may be lower than the requested number, depending on the amount parallelism that
   *     is reasonable for the table. Error will be returned if the max count is greater than the
   *     current system max limit of 1,000.
   *     <p>Streams must be read starting from offset 0.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ReadSession createReadSession(
      String parent, ReadSession readSession, int maxStreamCount) {

    CreateReadSessionRequest request =
        CreateReadSessionRequest.newBuilder()
            .setParent(parent)
            .setReadSession(readSession)
            .setMaxStreamCount(maxStreamCount)
            .build();
    return createReadSession(request);
  }

  /**
   * Creates a new read session. A read session divides the contents of a BigQuery table into one or
   * more streams, which can then be used to read data from the table. The read session also
   * specifies properties of the data to be read, such as a list of columns or a push-down filter
   * describing the rows to be returned.
   *
   * <p>A particular row can be read by at most one stream. When the caller has reached the end of
   * each stream in the session, then all the data in the table has been read.
   *
   * <p>Data is assigned to each stream such that roughly the same number of rows can be read from
   * each stream. Because the server-side unit for assigning data is collections of rows, the API
   * does not guarantee that each stream will return the same number of rows. Additionally, the
   * limits are enforced based on the number of pre-filtered rows, so some filters can lead to
   * lopsided assignments.
   *
   * <p>Read sessions automatically expire 6 hours after they are created and do not require manual
   * clean-up by the caller. See the <a
   * href="https://docs.cloud.google.com/bigquery/docs/reference/storage/rpc/google.cloud.bigquery.storage.v1beta2#google.cloud.bigquery.storage.v1beta2.BigQueryRead.CreateReadSession">CreateReadSession
   * RPC reference</a> for the 6-hour session expiration behavior and RPC fields, and <a
   * href="https://docs.cloud.google.com/bigquery/docs/reference/storage#create_a_session">Create a
   * session</a> for how read sessions and their expiration window are initialized.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * try (BigQueryReadClient bigQueryReadClient = BigQueryReadClient.create()) {
   *   CreateReadSessionRequest request =
   *       CreateReadSessionRequest.newBuilder()
   *           .setParent(ProjectName.of("my-project").toString())
   *           .setReadSession(
   *               ReadSession.newBuilder()
   *                   .setTable(TableName.of("my-project", "my-dataset", "my-table").toString())
   *                   .setDataFormat(DataFormat.AVRO)
   *                   .build())
   *           .build();
   *   ReadSession response = bigQueryReadClient.createReadSession(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ReadSession createReadSession(CreateReadSessionRequest request) {
    return createReadSessionCallable().call(request);
  }

  /**
   * Creates a new read session. A read session divides the contents of a BigQuery table into one or
   * more streams, which can then be used to read data from the table. The read session also
   * specifies properties of the data to be read, such as a list of columns or a push-down filter
   * describing the rows to be returned.
   *
   * <p>A particular row can be read by at most one stream. When the caller has reached the end of
   * each stream in the session, then all the data in the table has been read.
   *
   * <p>Data is assigned to each stream such that roughly the same number of rows can be read from
   * each stream. Because the server-side unit for assigning data is collections of rows, the API
   * does not guarantee that each stream will return the same number of rows. Additionally, the
   * limits are enforced based on the number of pre-filtered rows, so some filters can lead to
   * lopsided assignments.
   *
   * <p>Read sessions automatically expire 6 hours after they are created and do not require manual
   * clean-up by the caller. See the <a
   * href="https://docs.cloud.google.com/bigquery/docs/reference/storage/rpc/google.cloud.bigquery.storage.v1beta2#google.cloud.bigquery.storage.v1beta2.BigQueryRead.CreateReadSession">CreateReadSession
   * RPC reference</a> for the 6-hour session expiration behavior and RPC fields, and <a
   * href="https://docs.cloud.google.com/bigquery/docs/reference/storage#create_a_session">Create a
   * session</a> for how read sessions and their expiration window are initialized.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * try (BigQueryReadClient bigQueryReadClient = BigQueryReadClient.create()) {
   *   CreateReadSessionRequest request =
   *       CreateReadSessionRequest.newBuilder()
   *           .setParent(ProjectName.of("my-project").toString())
   *           .setReadSession(
   *               ReadSession.newBuilder()
   *                   .setTable(TableName.of("my-project", "my-dataset", "my-table").toString())
   *                   .setDataFormat(DataFormat.AVRO)
   *                   .build())
   *           .build();
   *   ApiFuture<ReadSession> future =
   *       bigQueryReadClient.createReadSessionCallable().futureCall(request);
   *   // Do something
   *   ReadSession response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<CreateReadSessionRequest, ReadSession> createReadSessionCallable() {
    return stub.createReadSessionCallable();
  }

  /**
   * Reads rows from the stream in the format prescribed by the ReadSession. Each response contains
   * one or more table rows, up to a maximum of 100 MiB per response; read requests which attempt to
   * read individual rows larger than 100 MiB will fail.
   *
   * <p>Each request also returns a set of stream statistics reflecting the current state of the
   * stream.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * try (BigQueryReadClient bigQueryReadClient = BigQueryReadClient.create()) {
   *   ReadRowsRequest request =
   *       ReadRowsRequest.newBuilder().setReadStream(streamName).build();
   *   ServerStream<ReadRowsResponse> stream = bigQueryReadClient.readRowsCallable().call(request);
   *   for (ReadRowsResponse response : stream) {
   *     // Process each batch of rows in response.
   *   }
   * }
   * }</pre>
   */
  public final ServerStreamingCallable<ReadRowsRequest, ReadRowsResponse> readRowsCallable() {
    return stub.readRowsCallable();
  }

  /**
   * Splits a given {@code ReadStream} into two {@code ReadStream} objects. These {@code ReadStream}
   * objects are referred to as the primary and the residual streams of the split. The original
   * {@code ReadStream} can still be read from in the same manner as before. Both of the returned
   * {@code ReadStream} objects can also be read from, and the rows returned by both child streams
   * will be the same as the rows read from the original stream.
   *
   * <p>Additionally, the two child streams will be allocated back-to-back in the original {@code
   * ReadStream}. Concretely, it is guaranteed that for streams original, primary, and residual,
   * that original[0-j] = primary[0-j] and original[j-n] = residual[0-m] once the streams have been
   * read to completion.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * try (BigQueryReadClient bigQueryReadClient = BigQueryReadClient.create()) {
   *   SplitReadStreamRequest request =
   *       SplitReadStreamRequest.newBuilder().setName(streamName).setFraction(0.5f).build();
   *   SplitReadStreamResponse response = bigQueryReadClient.splitReadStream(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SplitReadStreamResponse splitReadStream(SplitReadStreamRequest request) {
    return splitReadStreamCallable().call(request);
  }

  /**
   * Splits a given {@code ReadStream} into two {@code ReadStream} objects. These {@code ReadStream}
   * objects are referred to as the primary and the residual streams of the split. The original
   * {@code ReadStream} can still be read from in the same manner as before. Both of the returned
   * {@code ReadStream} objects can also be read from, and the rows returned by both child streams
   * will be the same as the rows read from the original stream.
   *
   * <p>Additionally, the two child streams will be allocated back-to-back in the original {@code
   * ReadStream}. Concretely, it is guaranteed that for streams original, primary, and residual,
   * that original[0-j] = primary[0-j] and original[j-n] = residual[0-m] once the streams have been
   * read to completion.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * try (BigQueryReadClient bigQueryReadClient = BigQueryReadClient.create()) {
   *   SplitReadStreamRequest request =
   *       SplitReadStreamRequest.newBuilder().setName(streamName).setFraction(0.5f).build();
   *   ApiFuture<SplitReadStreamResponse> future =
   *       bigQueryReadClient.splitReadStreamCallable().futureCall(request);
   *   // Do something
   *   SplitReadStreamResponse response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<SplitReadStreamRequest, SplitReadStreamResponse>
      splitReadStreamCallable() {
    return stub.splitReadStreamCallable();
  }

  @Override
  public final void close() {
    stub.close();
  }

  @Override
  public void shutdown() {
    stub.shutdown();
  }

  @Override
  public boolean isShutdown() {
    return stub.isShutdown();
  }

  @Override
  public boolean isTerminated() {
    return stub.isTerminated();
  }

  @Override
  public void shutdownNow() {
    stub.shutdownNow();
  }

  @Override
  public boolean awaitTermination(long duration, TimeUnit unit) throws InterruptedException {
    return stub.awaitTermination(duration, unit);
  }
}

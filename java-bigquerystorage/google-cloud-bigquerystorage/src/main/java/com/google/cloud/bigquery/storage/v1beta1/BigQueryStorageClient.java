/*
 * Copyright 2018 Google LLC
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
package com.google.cloud.bigquery.storage.v1beta1;

import com.google.api.core.BetaApi;
import com.google.api.gax.core.BackgroundResource;
import com.google.api.gax.rpc.ServerStreamingCallable;
import com.google.api.gax.rpc.UnaryCallable;
import com.google.cloud.bigquery.storage.v1beta1.Storage.BatchCreateReadSessionStreamsRequest;
import com.google.cloud.bigquery.storage.v1beta1.Storage.BatchCreateReadSessionStreamsResponse;
import com.google.cloud.bigquery.storage.v1beta1.Storage.CreateReadSessionRequest;
import com.google.cloud.bigquery.storage.v1beta1.Storage.FinalizeStreamRequest;
import com.google.cloud.bigquery.storage.v1beta1.Storage.ReadRowsRequest;
import com.google.cloud.bigquery.storage.v1beta1.Storage.ReadRowsResponse;
import com.google.cloud.bigquery.storage.v1beta1.Storage.ReadSession;
import com.google.cloud.bigquery.storage.v1beta1.Storage.SplitReadStreamRequest;
import com.google.cloud.bigquery.storage.v1beta1.Storage.SplitReadStreamResponse;
import com.google.cloud.bigquery.storage.v1beta1.Storage.Stream;
import com.google.cloud.bigquery.storage.v1beta1.TableReferenceProto.TableReference;
import com.google.cloud.bigquery.storage.v1beta1.stub.EnhancedBigQueryStorageStub;
import com.google.protobuf.Empty;
import java.io.IOException;
import java.util.concurrent.TimeUnit;

/**
 * Service Description: BigQuery storage API.
 *
 * <p>The BigQuery storage API can be used to read data stored in BigQuery. For new applications,
 * prefer the stable {@link com.google.cloud.bigquery.storage.v1.BigQueryReadClient} in {@code v1}.
 *
 * <p>Reading a table with the Storage Read API is a two-step workflow: first call {@link
 * #createReadSession(CreateReadSessionRequest)} to divide the table into one or more read streams,
 * then iterate through each stream's rows with {@link #readRowsCallable()}. Sample code to get
 * started:
 *
 * <pre>{@code
 * try (BigQueryStorageClient bigQueryStorageClient = BigQueryStorageClient.create()) {
 *   TableReference tableReference =
 *       TableReference.newBuilder()
 *           .setProjectId("my-project")
 *           .setDatasetId("my-dataset")
 *           .setTableId("my-table")
 *           .build();
 *   String parent = ProjectName.of("my-project").toString();
 *   // requestedStreams = 0 lets BigQuery choose an appropriate number of parallel streams.
 *   ReadSession session =
 *       bigQueryStorageClient.createReadSession(tableReference, parent, 0);
 *   if (session.getStreamsCount() > 0) {
 *     StreamPosition readPosition =
 *         StreamPosition.newBuilder().setStream(session.getStreams(0)).build();
 *     ReadRowsRequest readRequest =
 *         ReadRowsRequest.newBuilder().setReadPosition(readPosition).build();
 *     for (ReadRowsResponse response :
 *         bigQueryStorageClient.readRowsCallable().call(readRequest)) {
 *       // Deserialize response.getAvroRows() using session.getAvroSchema().
 *     }
 *   }
 * }
 * }</pre>
 *
 * <p>Note: close() needs to be called on the bigQueryStorageClient object to clean up resources
 * such as threads. In the example above, try-with-resources is used, which automatically calls
 * close().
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
 * <p>Many parameters require resource names to be formatted in a particular way. Use generated
 * resource-name helper classes such as {@link ProjectName} to format and parse resource names.
 *
 * <p>This class can be customized by passing in a custom instance of BigQueryStorageSettings to
 * create(). For example:
 *
 * <p>To customize credentials:
 *
 * <pre>{@code
 * BigQueryStorageSettings bigQueryStorageSettings =
 *     BigQueryStorageSettings.newBuilder()
 *         .setCredentialsProvider(FixedCredentialsProvider.create(myCredentials))
 *         .build();
 * try (BigQueryStorageClient bigQueryStorageClient =
 *     BigQueryStorageClient.create(bigQueryStorageSettings)) {
 *   // Use bigQueryStorageClient.
 * }
 * }</pre>
 *
 * <p>To customize the endpoint:
 *
 * <pre>{@code
 * BigQueryStorageSettings bigQueryStorageSettings =
 *     BigQueryStorageSettings.newBuilder().setEndpoint(myEndpoint).build();
 * try (BigQueryStorageClient bigQueryStorageClient =
 *     BigQueryStorageClient.create(bigQueryStorageSettings)) {
 *   // Use bigQueryStorageClient.
 * }
 * }</pre>
 */
@BetaApi
public class BigQueryStorageClient implements BackgroundResource {

  private final BigQueryStorageSettings settings;
  private final EnhancedBigQueryStorageStub stub;

  /** Constructs an instance of {@link BigQueryStorageClient} with default settings. */
  public static final BigQueryStorageClient create() throws IOException {
    return create(BigQueryStorageSettings.newBuilder().build());
  }

  /**
   * Constructs an instance of {@link BigQueryStorageClient}, using the given settings. The channels
   * are created based on the settings passed in, or defaults for any settings that are not set.
   */
  public static final BigQueryStorageClient create(BigQueryStorageSettings settings)
      throws IOException {
    return new BigQueryStorageClient(settings);
  }

  /**
   * Constructs an instance of {@link BigQueryStorageClient}, using the given stub for making calls.
   * This is for advanced usage. Prefer {@link BigQueryStorageSettings} for standard configuration.
   */
  @BetaApi("A restructuring of stub classes is planned, so this may break in the future")
  public static final BigQueryStorageClient create(EnhancedBigQueryStorageStub stub) {
    return new BigQueryStorageClient(stub);
  }

  /**
   * Constructs an instance of {@link BigQueryStorageClient}, using the given settings. This is
   * protected so that it is easy to make a subclass, but otherwise, the static factory methods
   * should be preferred.
   */
  protected BigQueryStorageClient(BigQueryStorageSettings settings) throws IOException {
    this.settings = settings;
    this.stub =
        EnhancedBigQueryStorageStub.create(
            settings.getTypedStubSettings(), settings.getReadRowsRetryAttemptListener());
  }

  @BetaApi("A restructuring of stub classes is planned, so this may break in the future")
  protected BigQueryStorageClient(EnhancedBigQueryStorageStub stub) {
    this.settings = null;
    this.stub = stub;
  }

  public final BigQueryStorageSettings getSettings() {
    return settings;
  }

  @BetaApi("A restructuring of stub classes is planned, so this may break in the future")
  public EnhancedBigQueryStorageStub getStub() {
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
   * <p>Read sessions automatically expire 6 hours after they are created and do not require manual
   * clean-up by the caller. See the <a
   * href="https://docs.cloud.google.com/bigquery/docs/reference/storage/rpc/google.cloud.bigquery.storage.v1beta1#google.cloud.bigquery.storage.v1beta1.BigQueryStorage.CreateReadSession">CreateReadSession
   * RPC reference</a> for the 6-hour session expiration behavior and RPC fields, and <a
   * href="https://docs.cloud.google.com/bigquery/docs/reference/storage#create_a_session">Create a
   * session</a> for how read sessions and their expiration window are initialized.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * try (BigQueryStorageClient bigQueryStorageClient = BigQueryStorageClient.create()) {
   *   TableReference tableReference =
   *       TableReference.newBuilder()
   *           .setProjectId("my-project")
   *           .setDatasetId("my-dataset")
   *           .setTableId("my-table")
   *           .build();
   *   String parent = ProjectName.of("my-project").toString();
   *   int requestedStreams = 0;
   *   ReadSession response =
   *       bigQueryStorageClient.createReadSession(tableReference, parent, requestedStreams);
   * }
   * }</pre>
   *
   * @param tableReference Required. Reference to the table to read.
   * @param parent Required. String of the form "projects/your-project-id" indicating the project
   *     this ReadSession is associated with. This is the project that will be billed for usage.
   * @param requestedStreams Optional. Initial number of streams. If unset or 0, we will provide a
   *     value of streams so as to produce reasonable throughput. Must be non-negative. The number
   *     of streams may be lower than the requested number, depending on the amount parallelism that
   *     is reasonable for the table and the maximum amount of parallelism allowed by the system.
   *     <p>Streams must be read starting from offset 0.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ReadSession createReadSession(
      TableReference tableReference, String parent, int requestedStreams) {

    CreateReadSessionRequest request =
        CreateReadSessionRequest.newBuilder()
            .setTableReference(tableReference)
            .setParent(parent)
            .setRequestedStreams(requestedStreams)
            .build();
    return createReadSession(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD
  /**
   * Creates a new read session. A read session divides the contents of a BigQuery table into one or
   * more streams, which can then be used to read data from the table. The read session also
   * specifies properties of the data to be read, such as a list of columns or a push-down filter
   * describing the rows to be returned.
   *
   * <p>A particular row can be read by at most one stream. When the caller has reached the end of
   * each stream in the session, then all the data in the table has been read.
   *
   * <p>Read sessions automatically expire 6 hours after they are created and do not require manual
   * clean-up by the caller. See the <a
   * href="https://docs.cloud.google.com/bigquery/docs/reference/storage/rpc/google.cloud.bigquery.storage.v1beta1#google.cloud.bigquery.storage.v1beta1.BigQueryStorage.CreateReadSession">CreateReadSession
   * RPC reference</a> for the 6-hour session expiration behavior and RPC fields, and <a
   * href="https://docs.cloud.google.com/bigquery/docs/reference/storage#create_a_session">Create a
   * session</a> for how read sessions and their expiration window are initialized.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * try (BigQueryStorageClient bigQueryStorageClient = BigQueryStorageClient.create()) {
   *   TableReference tableReference =
   *       TableReference.newBuilder()
   *           .setProjectId("my-project")
   *           .setDatasetId("my-dataset")
   *           .setTableId("my-table")
   *           .build();
   *   String parent = ProjectName.of("my-project").toString();
   *   CreateReadSessionRequest request =
   *       CreateReadSessionRequest.newBuilder()
   *           .setTableReference(tableReference)
   *           .setParent(parent)
   *           .build();
   *   ReadSession response = bigQueryStorageClient.createReadSession(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ReadSession createReadSession(CreateReadSessionRequest request) {
    return createReadSessionCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD
  /**
   * Creates a new read session. A read session divides the contents of a BigQuery table into one or
   * more streams, which can then be used to read data from the table. The read session also
   * specifies properties of the data to be read, such as a list of columns or a push-down filter
   * describing the rows to be returned.
   *
   * <p>A particular row can be read by at most one stream. When the caller has reached the end of
   * each stream in the session, then all the data in the table has been read.
   *
   * <p>Read sessions automatically expire 6 hours after they are created and do not require manual
   * clean-up by the caller. See the <a
   * href="https://docs.cloud.google.com/bigquery/docs/reference/storage/rpc/google.cloud.bigquery.storage.v1beta1#google.cloud.bigquery.storage.v1beta1.BigQueryStorage.CreateReadSession">CreateReadSession
   * RPC reference</a> for the 6-hour session expiration behavior and RPC fields, and <a
   * href="https://docs.cloud.google.com/bigquery/docs/reference/storage#create_a_session">Create a
   * session</a> for how read sessions and their expiration window are initialized.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * try (BigQueryStorageClient bigQueryStorageClient = BigQueryStorageClient.create()) {
   *   TableReference tableReference =
   *       TableReference.newBuilder()
   *           .setProjectId("my-project")
   *           .setDatasetId("my-dataset")
   *           .setTableId("my-table")
   *           .build();
   *   String parent = ProjectName.of("my-project").toString();
   *   CreateReadSessionRequest request =
   *       CreateReadSessionRequest.newBuilder()
   *           .setTableReference(tableReference)
   *           .setParent(parent)
   *           .build();
   *   ApiFuture<ReadSession> future =
   *       bigQueryStorageClient.createReadSessionCallable().futureCall(request);
   *   // Do something
   *   ReadSession response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<CreateReadSessionRequest, ReadSession> createReadSessionCallable() {
    return stub.createReadSessionCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD
  /**
   * Reads rows from the table in the format prescribed by the read session. Each response contains
   * one or more table rows, up to a maximum of 10 MiB per response; read requests which attempt to
   * read individual rows larger than this will fail.
   *
   * <p>Each request also returns a set of stream statistics reflecting the estimated total number
   * of rows in the read stream. This number is computed based on the total table size and the
   * number of active streams in the read session, and may change as other streams continue to read
   * data.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * try (BigQueryStorageClient bigQueryStorageClient = BigQueryStorageClient.create()) {
   *   StreamPosition readPosition = StreamPosition.newBuilder().setStream(stream).build();
   *   ReadRowsRequest request =
   *       ReadRowsRequest.newBuilder().setReadPosition(readPosition).build();
   *   ServerStream<ReadRowsResponse> responses =
   *       bigQueryStorageClient.readRowsCallable().call(request);
   *   for (ReadRowsResponse response : responses) {
   *     // Process each batch of rows in response.
   *   }
   * }
   * }</pre>
   */
  public final ServerStreamingCallable<ReadRowsRequest, ReadRowsResponse> readRowsCallable() {
    return stub.readRowsCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD
  /**
   * Creates additional streams for a ReadSession. This API can be used to dynamically adjust the
   * parallelism of a batch processing task upwards by adding additional workers.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * try (BigQueryStorageClient bigQueryStorageClient = BigQueryStorageClient.create()) {
   *   ReadSession session = ReadSession.newBuilder().setName(sessionName).build();
   *   int requestedStreams = 1;
   *   BatchCreateReadSessionStreamsResponse response =
   *       bigQueryStorageClient.batchCreateReadSessionStreams(session, requestedStreams);
   * }
   * }</pre>
   *
   * @param session Required. Must be a non-expired session obtained from a call to
   *     CreateReadSession. Only the name field needs to be set.
   * @param requestedStreams Required. Number of new streams requested. Must be positive. Number of
   *     added streams may be less than this, see CreateReadSessionRequest for more information.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final BatchCreateReadSessionStreamsResponse batchCreateReadSessionStreams(
      ReadSession session, int requestedStreams) {

    BatchCreateReadSessionStreamsRequest request =
        BatchCreateReadSessionStreamsRequest.newBuilder()
            .setSession(session)
            .setRequestedStreams(requestedStreams)
            .build();
    return batchCreateReadSessionStreams(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD
  /**
   * Creates additional streams for a ReadSession. This API can be used to dynamically adjust the
   * parallelism of a batch processing task upwards by adding additional workers.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * try (BigQueryStorageClient bigQueryStorageClient = BigQueryStorageClient.create()) {
   *   ReadSession session = ReadSession.newBuilder().setName(sessionName).build();
   *   int requestedStreams = 1;
   *   BatchCreateReadSessionStreamsRequest request =
   *       BatchCreateReadSessionStreamsRequest.newBuilder()
   *           .setSession(session)
   *           .setRequestedStreams(requestedStreams)
   *           .build();
   *   BatchCreateReadSessionStreamsResponse response =
   *       bigQueryStorageClient.batchCreateReadSessionStreams(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final BatchCreateReadSessionStreamsResponse batchCreateReadSessionStreams(
      BatchCreateReadSessionStreamsRequest request) {
    return batchCreateReadSessionStreamsCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD
  /**
   * Creates additional streams for a ReadSession. This API can be used to dynamically adjust the
   * parallelism of a batch processing task upwards by adding additional workers.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * try (BigQueryStorageClient bigQueryStorageClient = BigQueryStorageClient.create()) {
   *   ReadSession session = ReadSession.newBuilder().setName(sessionName).build();
   *   int requestedStreams = 1;
   *   BatchCreateReadSessionStreamsRequest request =
   *       BatchCreateReadSessionStreamsRequest.newBuilder()
   *           .setSession(session)
   *           .setRequestedStreams(requestedStreams)
   *           .build();
   *   ApiFuture<BatchCreateReadSessionStreamsResponse> future =
   *       bigQueryStorageClient.batchCreateReadSessionStreamsCallable().futureCall(request);
   *   // Do something
   *   BatchCreateReadSessionStreamsResponse response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<
          BatchCreateReadSessionStreamsRequest, BatchCreateReadSessionStreamsResponse>
      batchCreateReadSessionStreamsCallable() {
    return stub.batchCreateReadSessionStreamsCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD
  /**
   * Triggers the graceful termination of a single stream in a ReadSession. This API can be used to
   * dynamically adjust the parallelism of a batch processing task downwards without losing data.
   *
   * <p>This API does not delete the stream. It remains visible in the ReadSession, and any data
   * processed by the stream is not released to other streams. However, no additional data will be
   * assigned to the stream once this call completes. Callers must continue reading data on the
   * stream until the end of the stream is reached so that data which has already been assigned to
   * the stream will be processed.
   *
   * <p>This method will return an error if there are no other live streams in the Session, or if
   * SplitReadStream() has been called on the given Stream.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * try (BigQueryStorageClient bigQueryStorageClient = BigQueryStorageClient.create()) {
   *   Stream stream = Stream.newBuilder().setName(streamName).build();
   *   bigQueryStorageClient.finalizeStream(stream);
   * }
   * }</pre>
   *
   * @param stream Stream to finalize.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final void finalizeStream(Stream stream) {
    FinalizeStreamRequest request = FinalizeStreamRequest.newBuilder().setStream(stream).build();
    finalizeStream(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD
  /**
   * Triggers the graceful termination of a single stream in a ReadSession. This API can be used to
   * dynamically adjust the parallelism of a batch processing task downwards without losing data.
   *
   * <p>This API does not delete the stream. It remains visible in the ReadSession, and any data
   * processed by the stream is not released to other streams. However, no additional data will be
   * assigned to the stream once this call completes. Callers must continue reading data on the
   * stream until the end of the stream is reached so that data which has already been assigned to
   * the stream will be processed.
   *
   * <p>This method will return an error if there are no other live streams in the Session, or if
   * SplitReadStream() has been called on the given Stream.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * try (BigQueryStorageClient bigQueryStorageClient = BigQueryStorageClient.create()) {
   *   Stream stream = Stream.newBuilder().setName(streamName).build();
   *   FinalizeStreamRequest request = FinalizeStreamRequest.newBuilder().setStream(stream).build();
   *   bigQueryStorageClient.finalizeStream(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final void finalizeStream(FinalizeStreamRequest request) {
    finalizeStreamCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD
  /**
   * Triggers the graceful termination of a single stream in a ReadSession. This API can be used to
   * dynamically adjust the parallelism of a batch processing task downwards without losing data.
   *
   * <p>This API does not delete the stream. It remains visible in the ReadSession, and any data
   * processed by the stream is not released to other streams. However, no additional data will be
   * assigned to the stream once this call completes. Callers must continue reading data on the
   * stream until the end of the stream is reached so that data which has already been assigned to
   * the stream will be processed.
   *
   * <p>This method will return an error if there are no other live streams in the Session, or if
   * SplitReadStream() has been called on the given Stream.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * try (BigQueryStorageClient bigQueryStorageClient = BigQueryStorageClient.create()) {
   *   Stream stream = Stream.newBuilder().setName(streamName).build();
   *   FinalizeStreamRequest request = FinalizeStreamRequest.newBuilder().setStream(stream).build();
   *   ApiFuture<Empty> future = bigQueryStorageClient.finalizeStreamCallable().futureCall(request);
   *   // Do something
   *   future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<FinalizeStreamRequest, Empty> finalizeStreamCallable() {
    return stub.finalizeStreamCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD
  /**
   * Splits a given read stream into two Streams. These streams are referred to as the primary and
   * the residual of the split. The original stream can still be read from in the same manner as
   * before. Both of the returned streams can also be read from, and the total rows returned by both
   * child streams will be the same as the rows read from the original stream.
   *
   * <p>Additionally, the two child streams will be allocated back to back in the original Stream.
   * Concretely, it is guaranteed that for streams Original, Primary, and Residual, that
   * Original[0-j] = Primary[0-j] and Original[j-n] = Residual[0-m] once the streams have been read
   * to completion.
   *
   * <p>This method is guaranteed to be idempotent.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * try (BigQueryStorageClient bigQueryStorageClient = BigQueryStorageClient.create()) {
   *   Stream originalStream = Stream.newBuilder().setName(streamName).build();
   *   SplitReadStreamResponse response = bigQueryStorageClient.splitReadStream(originalStream);
   * }
   * }</pre>
   *
   * @param originalStream Stream to split.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SplitReadStreamResponse splitReadStream(Stream originalStream) {
    SplitReadStreamRequest request =
        SplitReadStreamRequest.newBuilder().setOriginalStream(originalStream).build();
    return splitReadStream(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD
  /**
   * Splits a given read stream into two Streams. These streams are referred to as the primary and
   * the residual of the split. The original stream can still be read from in the same manner as
   * before. Both of the returned streams can also be read from, and the total rows returned by both
   * child streams will be the same as the rows read from the original stream.
   *
   * <p>Additionally, the two child streams will be allocated back to back in the original Stream.
   * Concretely, it is guaranteed that for streams Original, Primary, and Residual, that
   * Original[0-j] = Primary[0-j] and Original[j-n] = Residual[0-m] once the streams have been read
   * to completion.
   *
   * <p>This method is guaranteed to be idempotent.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * try (BigQueryStorageClient bigQueryStorageClient = BigQueryStorageClient.create()) {
   *   Stream originalStream = Stream.newBuilder().setName(streamName).build();
   *   SplitReadStreamRequest request =
   *       SplitReadStreamRequest.newBuilder().setOriginalStream(originalStream).build();
   *   SplitReadStreamResponse response = bigQueryStorageClient.splitReadStream(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SplitReadStreamResponse splitReadStream(SplitReadStreamRequest request) {
    return splitReadStreamCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD
  /**
   * Splits a given read stream into two Streams. These streams are referred to as the primary and
   * the residual of the split. The original stream can still be read from in the same manner as
   * before. Both of the returned streams can also be read from, and the total rows returned by both
   * child streams will be the same as the rows read from the original stream.
   *
   * <p>Additionally, the two child streams will be allocated back to back in the original Stream.
   * Concretely, it is guaranteed that for streams Original, Primary, and Residual, that
   * Original[0-j] = Primary[0-j] and Original[j-n] = Residual[0-m] once the streams have been read
   * to completion.
   *
   * <p>This method is guaranteed to be idempotent.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * try (BigQueryStorageClient bigQueryStorageClient = BigQueryStorageClient.create()) {
   *   Stream originalStream = Stream.newBuilder().setName(streamName).build();
   *   SplitReadStreamRequest request =
   *       SplitReadStreamRequest.newBuilder().setOriginalStream(originalStream).build();
   *   ApiFuture<SplitReadStreamResponse> future =
   *       bigQueryStorageClient.splitReadStreamCallable().futureCall(request);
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

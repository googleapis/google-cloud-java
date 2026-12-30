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

import static com.google.common.truth.Truth.assertThat;
import static java.nio.charset.StandardCharsets.UTF_8;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.api.client.util.Sleeper;
import com.google.api.core.ApiFuture;
import com.google.api.core.ApiFutureCallback;
import com.google.api.core.ApiFutures;
import com.google.api.gax.batching.FlowController;
import com.google.api.gax.core.BackgroundResource;
import com.google.api.gax.core.CredentialsProvider;
import com.google.api.gax.core.ExecutorProvider;
import com.google.api.gax.core.FixedCredentialsProvider;
import com.google.api.gax.core.FixedExecutorProvider;
import com.google.api.gax.core.GoogleCredentialsProvider;
import com.google.api.gax.core.InstantiatingExecutorProvider;
import com.google.api.gax.core.NoCredentialsProvider;
import com.google.api.gax.grpc.ChannelPoolSettings;
import com.google.api.gax.grpc.GrpcTransportChannel;
import com.google.api.gax.grpc.InstantiatingGrpcChannelProvider;
import com.google.api.gax.grpc.testing.MockGrpcService;
import com.google.api.gax.grpc.testing.MockServiceHelper;
import com.google.api.gax.retrying.RetrySettings;
import com.google.api.gax.rpc.AbortedException;
import com.google.api.gax.rpc.ApiException;
import com.google.api.gax.rpc.InvalidArgumentException;
import com.google.api.gax.rpc.NotFoundException;
import com.google.api.gax.rpc.StatusCode.Code;
import com.google.api.gax.rpc.TransportChannel;
import com.google.api.gax.rpc.TransportChannelProvider;
import com.google.api.gax.rpc.UnknownException;
import com.google.auth.oauth2.UserCredentials;
import com.google.cloud.bigquery.storage.test.Test.FooType;
import com.google.cloud.bigquery.storage.v1.AppendRowsRequest.MissingValueInterpretation;
import com.google.cloud.bigquery.storage.v1.ConnectionWorkerPool.Settings;
import com.google.cloud.bigquery.storage.v1.Exceptions.StreamWriterClosedException;
import com.google.cloud.bigquery.storage.v1.StorageError.StorageErrorCode;
import com.google.cloud.bigquery.storage.v1.StreamWriter.SingleConnectionOrConnectionPool.Kind;
import com.google.common.base.Strings;
import com.google.common.util.concurrent.MoreExecutors;
import com.google.common.util.concurrent.UncheckedExecutionException;
import com.google.protobuf.Any;
import com.google.protobuf.ByteString;
import com.google.protobuf.DescriptorProtos;
import com.google.protobuf.Descriptors;
import com.google.protobuf.Descriptors.DescriptorValidationException;
import com.google.protobuf.Int64Value;
import com.google.protobuf.Timestamp;
import io.grpc.CallOptions;
import io.grpc.ClientCall;
import io.grpc.ManagedChannel;
import io.grpc.MethodDescriptor;
import io.grpc.Status;
import io.grpc.StatusRuntimeException;
import io.opentelemetry.api.common.Attributes;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Proxy;
import java.nio.channels.Channels;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;
import java.util.logging.Logger;
import org.apache.arrow.memory.BufferAllocator;
import org.apache.arrow.memory.RootAllocator;
import org.apache.arrow.vector.VarCharVector;
import org.apache.arrow.vector.VectorSchemaRoot;
import org.apache.arrow.vector.VectorUnloader;
import org.apache.arrow.vector.compression.CompressionCodec;
import org.apache.arrow.vector.compression.CompressionUtil;
import org.apache.arrow.vector.compression.NoCompressionCodec;
import org.apache.arrow.vector.ipc.WriteChannel;
import org.apache.arrow.vector.ipc.message.ArrowRecordBatch;
import org.apache.arrow.vector.ipc.message.MessageSerializer;
import org.apache.arrow.vector.types.pojo.ArrowType;
import org.apache.arrow.vector.types.pojo.Field;
import org.apache.arrow.vector.types.pojo.FieldType;
import org.apache.arrow.vector.types.pojo.Schema;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.ExecutionMode;

@Execution(ExecutionMode.SAME_THREAD)
class StreamWriterTest {

  private static final Logger log = Logger.getLogger(StreamWriterTest.class.getName());
  private static final String TEST_STREAM_1 = "projects/p/datasets/d1/tables/t1/streams/_default";
  private static final String TEST_STREAM_2 = "projects/p/datasets/d2/tables/t2/streams/_default";
  private static final String TEST_STREAM_3 = "projects/p/datasets/d3/tables/t3/streams/_default";
  private static final String TEST_STREAM_SHORTEN = "projects/p/datasets/d2/tables/t2/_default";
  private static final String EXPLICIT_STREAM = "projects/p/datasets/d1/tables/t1/streams/s1";
  private static final String TEST_TRACE_ID = "DATAFLOW:job_id";
  private static final int MAX_RETRY_NUM_ATTEMPTS = 3;
  private static final long INITIAL_RETRY_MILLIS = 500;
  private static final double RETRY_MULTIPLIER = 1.3;
  private static final int MAX_RETRY_DELAY_MINUTES = 5;
  private static final RetrySettings retrySettings =
      RetrySettings.newBuilder()
          .setInitialRetryDelayDuration(java.time.Duration.ofMillis(INITIAL_RETRY_MILLIS))
          .setRetryDelayMultiplier(RETRY_MULTIPLIER)
          .setMaxAttempts(MAX_RETRY_NUM_ATTEMPTS)
          .setMaxRetryDelayDuration(java.time.Duration.ofMinutes(MAX_RETRY_DELAY_MINUTES))
          .build();
  private FakeScheduledExecutorService fakeExecutor;
  private FakeBigQueryWrite testBigQueryWrite;
  private static MockServiceHelper serviceHelper;
  private BigQueryWriteClient client;
  private final TableFieldSchema FOO =
      TableFieldSchema.newBuilder()
          .setType(TableFieldSchema.Type.STRING)
          .setMode(TableFieldSchema.Mode.NULLABLE)
          .setName("foo")
          .build();
  private final TableFieldSchema BAR =
      TableFieldSchema.newBuilder()
          .setType(TableFieldSchema.Type.STRING)
          .setMode(TableFieldSchema.Mode.NULLABLE)
          .setName("bar")
          .build();
  private final TableSchema TABLE_SCHEMA = TableSchema.newBuilder().addFields(0, FOO).build();
  private final ProtoSchema PROTO_SCHEMA =
      ProtoSchemaConverter.convert(
          BQTableSchemaToProtoDescriptor.convertBQTableSchemaToProtoDescriptor(TABLE_SCHEMA));

  private final Schema ARROW_SCHEMA;
  private final ArrowSchema SERIALIZED_ARROW_SCHEMA;

  private final TableSchema UPDATED_TABLE_SCHEMA =
      TableSchema.newBuilder().addFields(0, FOO).addFields(1, BAR).build();
  private final ProtoSchema UPDATED_PROTO_SCHEMA =
      ProtoSchemaConverter.convert(
          BQTableSchemaToProtoDescriptor.convertBQTableSchemaToProtoDescriptor(
              UPDATED_TABLE_SCHEMA));
  private static final BufferAllocator allocator = new RootAllocator();

  StreamWriterTest() throws DescriptorValidationException {
    Field foo = new Field("foo", FieldType.nullable(new ArrowType.Utf8()), null);
    ARROW_SCHEMA = new Schema(Arrays.asList(foo));
    final ByteArrayOutputStream out = new ByteArrayOutputStream();
    try {
      MessageSerializer.serialize(new WriteChannel(Channels.newChannel(out)), ARROW_SCHEMA);
    } catch (IOException e) {
      throw new IllegalStateException("Failed to serialize arrow schema.", e);
    }
    byte[] bytes = out.toByteArray();
    SERIALIZED_ARROW_SCHEMA =
        ArrowSchema.newBuilder().setSerializedSchema(ByteString.copyFrom(bytes)).build();
  }

  @BeforeEach
  void setUp() throws Exception {
    testBigQueryWrite = new FakeBigQueryWrite();
    StreamWriter.setMaxRequestCallbackWaitTime(java.time.Duration.ofSeconds(10000));
    ConnectionWorker.setMaxInflightQueueWaitTime(300000);
    serviceHelper =
        new MockServiceHelper(
            UUID.randomUUID().toString(), Arrays.<MockGrpcService>asList(testBigQueryWrite));
    serviceHelper.start();
    fakeExecutor = new FakeScheduledExecutorService();
    testBigQueryWrite.setExecutor(fakeExecutor);
    client =
        BigQueryWriteClient.create(
            BigQueryWriteSettings.newBuilder()
                .setCredentialsProvider(NoCredentialsProvider.create())
                .setTransportChannelProvider(serviceHelper.createChannelProvider())
                .build());
    StreamWriter.cleanUp();
  }

  @AfterEach
  void tearDown() throws Exception {
    log.info("tearDown called");
    // Close pooled writers before stopping the mock server so teardown does not wait on a stopped
    // transport.
    StreamWriter.cleanUp();
    serviceHelper.stop();

    client.close();
    client.awaitTermination(10, TimeUnit.SECONDS);
  }

  private StreamWriter getMultiplexingTestStreamWriter() throws IOException {
    return StreamWriter.newBuilder(TEST_STREAM_1, client)
        .setWriterSchema(createProtoSchema())
        .setTraceId(TEST_TRACE_ID)
        .setLocation("US")
        .setEnableConnectionPool(true)
        .setMaxRetryDuration(java.time.Duration.ofSeconds(5))
        // We won't test profiler behavior in this test, it's a sanity check.
        .setEnableLatencyProfiler(true)
        .build();
  }

  private StreamWriter.Builder getTestStreamWriterBuilder() throws IOException {
    return StreamWriter.newBuilder(TEST_STREAM_1, client)
        .setWriterSchema(createProtoSchema())
        .setTraceId(TEST_TRACE_ID)
        .setMaxRetryDuration(java.time.Duration.ofSeconds(5));
  }

  private StreamWriter getTestStreamWriter() throws IOException {
    return getTestStreamWriterBuilder().build();
  }

  private StreamWriter getTestStreamWriterRetryEnabled() throws IOException {
    return StreamWriter.newBuilder(TEST_STREAM_1, client)
        .setWriterSchema(createProtoSchema())
        .setTraceId(TEST_TRACE_ID)
        .setMaxRetryDuration(java.time.Duration.ofSeconds(5))
        .setRetrySettings(retrySettings)
        .build();
  }

  private StreamWriter getTestStreamWriterExclusiveRetryEnabled() throws IOException {
    return StreamWriter.newBuilder(EXPLICIT_STREAM, client)
        .setWriterSchema(createProtoSchema())
        .setTraceId(TEST_TRACE_ID)
        .setMaxRetryDuration(java.time.Duration.ofSeconds(5))
        .setRetrySettings(retrySettings)
        .build();
  }

  private StreamWriter getTestStreamWriterExclusiveRetryEnabledWithArrowSchema()
      throws IOException {
    return StreamWriter.newBuilder(EXPLICIT_STREAM, client)
        .setWriterSchema(SERIALIZED_ARROW_SCHEMA)
        .setTraceId(TEST_TRACE_ID)
        .setMaxRetryDuration(java.time.Duration.ofSeconds(5))
        .setRetrySettings(retrySettings)
        .build();
  }

  private StreamWriter getTestStreamWriterExclusiveRetryEnabledWithUnserialiedArrowSchema()
      throws IOException {
    return StreamWriter.newBuilder(EXPLICIT_STREAM, client)
        .setWriterSchema(ARROW_SCHEMA)
        .setTraceId(TEST_TRACE_ID)
        .setMaxRetryDuration(java.time.Duration.ofSeconds(5))
        .setRetrySettings(retrySettings)
        .build();
  }

  private ProtoSchema createProtoSchema() {
    return createProtoSchema("foo");
  }

  private ProtoSchema createProtoSchema(String fieldName) {
    return ProtoSchema.newBuilder()
        .setProtoDescriptor(
            DescriptorProtos.DescriptorProto.newBuilder()
                .setName("Message")
                .addField(
                    DescriptorProtos.FieldDescriptorProto.newBuilder()
                        .setName(fieldName)
                        .setType(DescriptorProtos.FieldDescriptorProto.Type.TYPE_STRING)
                        .setNumber(1)
                        .build())
                .build())
        .build();
  }

  private ProtoRows createProtoRows(String[] messages) {
    ProtoRows.Builder rowsBuilder = ProtoRows.newBuilder();
    for (String message : messages) {
      FooType foo = FooType.newBuilder().setFoo(message).build();
      rowsBuilder.addSerializedRows(foo.toByteString());
    }
    return rowsBuilder.build();
  }

  private com.google.cloud.bigquery.storage.v1.ArrowRecordBatch createArrowRecordBatch(
      String[] messages) {
    // Mostly copied from arrow public doc, however we can't directly use the ArrowStreamWriter
    // as we need the raw record batch instead of IPC stream format.
    try (VectorSchemaRoot vectorSchemaRoot = VectorSchemaRoot.create(ARROW_SCHEMA, allocator)) {
      VarCharVector fooVector = (VarCharVector) vectorSchemaRoot.getVector("foo");
      fooVector.allocateNew(messages.length);
      for (int i = 0; i < messages.length; i++) {
        fooVector.set(i, messages[i].getBytes(UTF_8));
      }
      vectorSchemaRoot.setRowCount(messages.length);

      CompressionCodec codec =
          NoCompressionCodec.Factory.INSTANCE.createCodec(CompressionUtil.CodecType.NO_COMPRESSION);
      VectorUnloader vectorUnloader =
          new VectorUnloader(
              vectorSchemaRoot, /* includeNullCount= */ true, codec, /* alignBuffers= */ true);
      ArrowRecordBatch recordBatch = vectorUnloader.getRecordBatch();
      final ByteArrayOutputStream out = new ByteArrayOutputStream();
      try {
        MessageSerializer.serialize(new WriteChannel(Channels.newChannel(out)), recordBatch);
      } catch (IOException e) {
        throw new IllegalStateException("Failed to serialize arrow rows.", e);
      }
      ByteString serializedArrowRows = ByteString.copyFrom(out.toByteArray());
      com.google.cloud.bigquery.storage.v1.ArrowRecordBatch.Builder recordBatchBuilder =
          com.google.cloud.bigquery.storage.v1.ArrowRecordBatch.newBuilder()
              .setSerializedRecordBatch(serializedArrowRows);

      return recordBatchBuilder.build();
    }
  }

  private com.google.cloud.bigquery.storage.v1.ArrowRecordBatch createArrowRecordBatch(
      Schema arrowSchema, BufferAllocator allocator, String[] messages) {
    try (VectorSchemaRoot vectorSchemaRoot = VectorSchemaRoot.create(arrowSchema, allocator)) {
      VarCharVector varCharVector = (VarCharVector) vectorSchemaRoot.getVector(0);
      varCharVector.allocateNew(messages.length);
      for (int i = 0; i < messages.length; i++) {
        varCharVector.set(i, messages[i].getBytes(UTF_8));
      }
      vectorSchemaRoot.setRowCount(messages.length);

      VectorUnloader vectorUnloader = new VectorUnloader(vectorSchemaRoot);
      try (final ArrowRecordBatch recordBatch = vectorUnloader.getRecordBatch()) {
        final ByteArrayOutputStream out = new ByteArrayOutputStream();
        MessageSerializer.serialize(new WriteChannel(Channels.newChannel(out)), recordBatch);
        ByteString serialized = ByteString.copyFrom(out.toByteArray());
        return com.google.cloud.bigquery.storage.v1.ArrowRecordBatch.newBuilder()
            .setSerializedRecordBatch(serialized)
            .build();
      }
    } catch (IOException e) {
      throw new RuntimeException(e);
    }
  }

  private AppendRowsResponse createAppendResponse(long offset) {
    return AppendRowsResponse.newBuilder()
        .setAppendResult(
            AppendRowsResponse.AppendResult.newBuilder().setOffset(Int64Value.of(offset)).build())
        .build();
  }

  private AppendRowsResponse createAppendResponseWithError(Status.Code code, String message) {
    return AppendRowsResponse.newBuilder()
        .setError(com.google.rpc.Status.newBuilder().setCode(code.value()).setMessage(message))
        .build();
  }

  private ApiFuture<AppendRowsResponse> sendTestMessage(StreamWriter writer, String[] messages) {
    return writer.append(createProtoRows(messages));
  }

  private ApiFuture<AppendRowsResponse> sendTestMessage(
      StreamWriter writer, String[] messages, long offset) {
    return writer.append(createProtoRows(messages), offset);
  }

  private static <T extends Throwable> T assertFutureException(
      Class<T> expectedThrowable, final Future<?> future) {
    return assertThrows(
        expectedThrowable,
        () -> {
          try {
            future.get();
          } catch (ExecutionException ex) {
            // Future wraps exception with ExecutionException. So unwrapper it here.
            throw ex.getCause();
          }
        });
  }

  private void verifyAppendIsBlocked(final StreamWriter writer) throws Exception {
    Thread appendThread =
        new Thread(
            new Runnable() {
              @Override
              public void run() {
                sendTestMessage(writer, new String[] {"A"});
              }
            });
    // Start a separate thread to append and verify that it is still alive after 2 seoncds.
    appendThread.start();
    TimeUnit.SECONDS.sleep(2);
    assertTrue(appendThread.isAlive());
    appendThread.interrupt();
  }

  private void verifyAppendRequests(long appendCount) {
    assertEquals(appendCount, testBigQueryWrite.getAppendRequests().size());
    for (int i = 0; i < appendCount; i++) {
      AppendRowsRequest serverRequest = testBigQueryWrite.getAppendRequests().get(i);
      assertTrue(serverRequest.getProtoRows().getRows().getSerializedRowsCount() > 0);
      assertEquals(i, serverRequest.getOffset().getValue());
      if (i == 0) {
        // First request received by server should have schema and stream name.
        assertTrue(serverRequest.getProtoRows().hasWriterSchema());
        assertEquals(TEST_STREAM_1, serverRequest.getWriteStream());
        // The trace ID would look like "java-streamwriter:3.23.0 DATAFLOW:job_id" if
        // StreamWriter.getFullTraceId contains the version (non SNAPSHOT version);
        // otherwise it's "java-streamwriter DATAFLOW:job_id".
        assertThat(serverRequest.getTraceId()).matches("java-streamwriter(:.+)? " + TEST_TRACE_ID);
      } else {
        // Following request should not have schema and stream name.
        assertFalse(serverRequest.getProtoRows().hasWriterSchema());
        assertEquals("", serverRequest.getWriteStream());
        assertEquals("", serverRequest.getTraceId());
      }
    }
  }

  void testBuildBigQueryWriteClientInWriter() throws Exception {
    StreamWriter writer =
        StreamWriter.newBuilder(TEST_STREAM_1)
            .setCredentialsProvider(NoCredentialsProvider.create())
            .setChannelProvider(serviceHelper.createChannelProvider())
            .setWriterSchema(createProtoSchema())
            .build();

    testBigQueryWrite.addResponse(createAppendResponse(0));
    ApiFuture<AppendRowsResponse> appendFuture1 = sendTestMessage(writer, new String[] {"A"});
    assertEquals(0, appendFuture1.get().getAppendResult().getOffset().getValue());
    writer.close();
  }

  /* DummyResponseSupplierWillFailThenSucceed is used to mock repeated failures, such as retriable
   * in-stream errors.  This Supplier will fail up to totalFailCount with status failStatus.  Once
   * totalFailCount is reached, then the provided Response will be returned instead.
   */
  private static class DummyResponseSupplierWillFailThenSucceed
      implements Supplier<FakeBigQueryWriteImpl.Response> {

    private final int totalFailCount;
    private int failCount;
    private final com.google.rpc.Status failStatus;
    private final FakeBigQueryWriteImpl.Response response;

    DummyResponseSupplierWillFailThenSucceed(
        FakeBigQueryWriteImpl.Response response,
        int totalFailCount,
        com.google.rpc.Status failStatus) {
      this.totalFailCount = totalFailCount;
      this.response = response;
      this.failStatus = failStatus;
      this.failCount = 0;
    }

    @Override
    public FakeBigQueryWriteImpl.Response get() {
      if (failCount >= totalFailCount) {
        return response;
      }
      failCount++;
      return new FakeBigQueryWriteImpl.Response(
          AppendRowsResponse.newBuilder().setError(this.failStatus).build());
    }
  }

  @Test
  void testAppendSuccess() throws Exception {
    StreamWriter writer = getTestStreamWriter();

    long appendCount = 100;
    for (int i = 0; i < appendCount; i++) {
      testBigQueryWrite.addResponse(createAppendResponse(i));
    }

    List<ApiFuture<AppendRowsResponse>> futures = new ArrayList<>();
    for (int i = 0; i < appendCount; i++) {
      futures.add(writer.append(createProtoRows(new String[] {String.valueOf(i)}), i));
    }

    for (int i = 0; i < appendCount; i++) {
      assertEquals(i, futures.get(i).get().getAppendResult().getOffset().getValue());
    }

    verifyAppendRequests(appendCount);

    writer.close();
  }

  @Test
  void testAppendSuccess_RetryDirectlyInCallback() throws Exception {
    // Set a relatively small in flight request counts.
    StreamWriter writer =
        StreamWriter.newBuilder(TEST_STREAM_1, client)
            .setWriterSchema(createProtoSchema())
            .setTraceId(TEST_TRACE_ID)
            .setMaxRetryDuration(java.time.Duration.ofSeconds(5))
            .setMaxInflightRequests(5)
            .build();

    // Fail the first request, in the request callback of the first request we will insert another
    // 10 requests. Those requests can't be processed until the previous request callback has
    // been finished.
    long appendCount = 20;
    for (int i = 0; i < appendCount; i++) {
      if (i == 0) {
        testBigQueryWrite.addResponse(
            createAppendResponseWithError(Status.INVALID_ARGUMENT.getCode(), "test message"));
      }
      testBigQueryWrite.addResponse(createAppendResponse(i));
    }

    // We will trigger 10 more requests in the request callback of the following request.
    ProtoRows protoRows = createProtoRows(new String[] {String.valueOf(-1)});
    ApiFuture<AppendRowsResponse> future = writer.append(protoRows, -1);
    ApiFutures.addCallback(
        future, new AppendCompleteCallback(writer, protoRows), MoreExecutors.directExecutor());

    StatusRuntimeException actualError =
        assertFutureException(StatusRuntimeException.class, future);

    Sleeper.DEFAULT.sleep(1000);
    writer.close();
  }

  static class AppendCompleteCallback implements ApiFutureCallback<AppendRowsResponse> {

    private final StreamWriter mainStreamWriter;
    private final ProtoRows protoRows;
    private int retryCount = 0;

    public AppendCompleteCallback(StreamWriter mainStreamWriter, ProtoRows protoRows) {
      this.mainStreamWriter = mainStreamWriter;
      this.protoRows = protoRows;
    }

    public void onSuccess(AppendRowsResponse response) {
      // Donothing
    }

    public void onFailure(Throwable throwable) {
      for (int i = 0; i < 10; i++) {
        this.mainStreamWriter.append(protoRows);
      }
    }
  }

  @Test
  void testUpdatedSchemaFetch_multiplexing() throws Exception {
    testUpdatedSchemaFetch(/* enableMultiplexing= */ true);
  }

  @Test
  void testUpdatedSchemaFetch_nonMultiplexing() throws Exception {
    testUpdatedSchemaFetch(/* enableMultiplexing= */ false);
  }

  private void testUpdatedSchemaFetch(boolean enableMultiplexing)
      throws IOException, ExecutionException, InterruptedException {
    StreamWriter writer =
        StreamWriter.newBuilder(TEST_STREAM_1)
            .setCredentialsProvider(NoCredentialsProvider.create())
            .setChannelProvider(serviceHelper.createChannelProvider())
            .setWriterSchema(PROTO_SCHEMA)
            .setEnableConnectionPool(enableMultiplexing)
            .setLocation("us")
            .build();
    testBigQueryWrite.addResponse(
        AppendRowsResponse.newBuilder()
            .setAppendResult(
                AppendRowsResponse.AppendResult.newBuilder().setOffset(Int64Value.of(0)).build())
            .setUpdatedSchema(UPDATED_TABLE_SCHEMA)
            .setWriteStream(TEST_STREAM_1)
            .build());

    assertEquals(writer.getUpdatedSchema(), null);
    AppendRowsResponse response =
        writer.append(createProtoRows(new String[] {String.valueOf(0)}), 0).get();
    assertEquals(writer.getUpdatedSchema(), UPDATED_TABLE_SCHEMA);

    // Create another writer, although it's the same stream name but the time stamp is newer, thus
    // the old updated schema won't get returned.
    StreamWriter writer2 =
        StreamWriter.newBuilder(TEST_STREAM_1)
            .setCredentialsProvider(NoCredentialsProvider.create())
            .setChannelProvider(serviceHelper.createChannelProvider())
            .setWriterSchema(PROTO_SCHEMA)
            .setEnableConnectionPool(enableMultiplexing)
            .setLocation("us")
            .build();
    assertEquals(writer2.getUpdatedSchema(), null);
  }

  @Test
  void testNoSchema() throws Exception {
    StatusRuntimeException ex =
        assertThrows(
            StatusRuntimeException.class,
            () -> {
              StreamWriter.newBuilder(TEST_STREAM_1, client).build();
            });
    assertEquals(ex.getStatus().getCode(), Status.INVALID_ARGUMENT.getCode());
    assertTrue(ex.getStatus().getDescription().contains("Writer schema must be provided"));
  }

  @Test
  void testInvalidTraceId() throws Exception {
    assertThrows(
        IllegalArgumentException.class,
        () -> {
          StreamWriter.newBuilder(TEST_STREAM_1).setTraceId("abc");
        });
    assertThrows(
        IllegalArgumentException.class,
        () -> {
          StreamWriter.newBuilder(TEST_STREAM_1).setTraceId("abc:");
        });
    assertThrows(
        IllegalArgumentException.class,
        () -> {
          StreamWriter.newBuilder(TEST_STREAM_1).setTraceId(":abc");
        });
  }

  @Test
  void testEnableConnectionPoolOnExplicitStream() throws Exception {
    IllegalArgumentException ex =
        assertThrows(
            IllegalArgumentException.class,
            () -> {
              StreamWriter.newBuilder(EXPLICIT_STREAM, client)
                  .setEnableConnectionPool(true)
                  .build();
            });
    assertTrue(ex.getMessage().contains("Trying to enable connection pool in non-default stream."));
  }

  @Test
  void testShortenStreamNameAllowed() throws Exception {
    // no exception is thrown.
    StreamWriter.newBuilder(TEST_STREAM_SHORTEN, client)
        .setEnableConnectionPool(true)
        .setLocation("us")
        .build();
  }

  @Test
  void testAppendSuccessAndConnectionError() throws Exception {
    StreamWriter writer =
        StreamWriter.newBuilder(TEST_STREAM_1, client)
            .setWriterSchema(createProtoSchema())
            .setTraceId(TEST_TRACE_ID)
            // Retry expire immediately.
            .setMaxRetryDuration(java.time.Duration.ofMillis(1L))
            .build();
    testBigQueryWrite.addResponse(createAppendResponse(0));
    testBigQueryWrite.addException(Status.INTERNAL.asException());
    testBigQueryWrite.addException(Status.INTERNAL.asException());
    testBigQueryWrite.addException(Status.INTERNAL.asException());

    ApiFuture<AppendRowsResponse> appendFuture1 = sendTestMessage(writer, new String[] {"A"});
    ApiFuture<AppendRowsResponse> appendFuture2 = sendTestMessage(writer, new String[] {"B"});

    assertEquals(0, appendFuture1.get().getAppendResult().getOffset().getValue());
    ApiException actualError = assertFutureException(ApiException.class, appendFuture2);
    assertEquals(Code.INTERNAL, actualError.getStatusCode().getCode());

    writer.close();
  }

  @Test
  void testAppendSuccessAndInStreamError() throws Exception {
    StreamWriter writer = getTestStreamWriter();
    testBigQueryWrite.addResponse(createAppendResponse(0));
    testBigQueryWrite.addResponse(
        createAppendResponseWithError(Status.INVALID_ARGUMENT.getCode(), "test message"));
    testBigQueryWrite.addResponse(createAppendResponse(1));

    ApiFuture<AppendRowsResponse> appendFuture1 = sendTestMessage(writer, new String[] {"A"});
    ApiFuture<AppendRowsResponse> appendFuture2 = sendTestMessage(writer, new String[] {"B"});
    ApiFuture<AppendRowsResponse> appendFuture3 = sendTestMessage(writer, new String[] {"C"});

    assertEquals(0, appendFuture1.get().getAppendResult().getOffset().getValue());
    StatusRuntimeException actualError =
        assertFutureException(StatusRuntimeException.class, appendFuture2);
    assertEquals(Status.Code.INVALID_ARGUMENT, actualError.getStatus().getCode());
    assertEquals("test message", actualError.getStatus().getDescription());
    assertEquals(1, appendFuture3.get().getAppendResult().getOffset().getValue());

    writer.close();
  }

  @Test
  void testAppendFailedSchemaError() throws Exception {
    StreamWriter writer = getTestStreamWriter();

    StorageError storageError =
        StorageError.newBuilder()
            .setCode(StorageErrorCode.SCHEMA_MISMATCH_EXTRA_FIELDS)
            .setEntity("foobar")
            .build();
    com.google.rpc.Status statusProto =
        com.google.rpc.Status.newBuilder()
            .setCode(Code.INVALID_ARGUMENT.ordinal())
            .addDetails(Any.pack(storageError))
            .build();

    testBigQueryWrite.addResponse(createAppendResponse(0));
    testBigQueryWrite.addResponse(AppendRowsResponse.newBuilder().setError(statusProto).build());
    testBigQueryWrite.addResponse(createAppendResponse(1));

    ApiFuture<AppendRowsResponse> appendFuture1 = sendTestMessage(writer, new String[] {"A"});
    ApiFuture<AppendRowsResponse> appendFuture2 = sendTestMessage(writer, new String[] {"B"});
    ApiFuture<AppendRowsResponse> appendFuture3 = sendTestMessage(writer, new String[] {"C"});

    assertEquals(0, appendFuture1.get().getAppendResult().getOffset().getValue());
    Exceptions.SchemaMismatchedException actualError =
        assertFutureException(Exceptions.SchemaMismatchedException.class, appendFuture2);
    assertEquals("foobar", actualError.getStreamName());
    assertEquals(1, appendFuture3.get().getAppendResult().getOffset().getValue());

    writer.close();
  }

  @Test
  void testAppendFailRandomException() throws Exception {
    StreamWriter writer = getTestStreamWriter();
    // Trigger a non-StatusRuntimeException for append operation (although grpc API should not
    // return anything other than StatusRuntimeException)
    IllegalArgumentException illegalArgumentException =
        new IllegalArgumentException("Illegal argument");
    testBigQueryWrite.addException(illegalArgumentException);
    ApiFuture<AppendRowsResponse> appendFuture1 = sendTestMessage(writer, new String[] {"A"});
    UnknownException actualError = assertFutureException(UnknownException.class, appendFuture1);
    assertEquals(Code.UNKNOWN, actualError.getStatusCode().getCode());

    writer.close();
  }

  @Test
  void longIdleBetweenAppends() throws Exception {
    StreamWriter writer = getTestStreamWriter();
    testBigQueryWrite.addResponse(createAppendResponse(0));
    testBigQueryWrite.addResponse(createAppendResponse(1));

    ApiFuture<AppendRowsResponse> appendFuture1 = sendTestMessage(writer, new String[] {"A"});
    assertEquals(0, appendFuture1.get().getAppendResult().getOffset().getValue());

    // Sleep to create a long idle between appends.
    TimeUnit.SECONDS.sleep(3);

    ApiFuture<AppendRowsResponse> appendFuture2 = sendTestMessage(writer, new String[] {"B"});
    assertEquals(1, appendFuture2.get().getAppendResult().getOffset().getValue());

    writer.close();
  }

  @Test
  void testAppendAfterUserClose() throws Exception {
    StreamWriter writer = getTestStreamWriter();
    testBigQueryWrite.addResponse(createAppendResponse(0));

    ApiFuture<AppendRowsResponse> appendFuture1 = sendTestMessage(writer, new String[] {"A"});
    writer.close();
    ApiFuture<AppendRowsResponse> appendFuture2 = sendTestMessage(writer, new String[] {"B"});

    assertEquals(0, appendFuture1.get().getAppendResult().getOffset().getValue());
    assertTrue(appendFuture2.isDone());
    StatusRuntimeException actualError =
        assertFutureException(StatusRuntimeException.class, appendFuture2);
    assertEquals(Status.Code.FAILED_PRECONDITION, actualError.getStatus().getCode());
  }

  @Test
  void testAppendAfterServerClose() throws Exception {
    StreamWriter writer = getTestStreamWriter();
    testBigQueryWrite.addException(Status.INVALID_ARGUMENT.asException());

    ApiFuture<AppendRowsResponse> appendFuture1 = sendTestMessage(writer, new String[] {"A"});
    ApiException error1 = assertFutureException(ApiException.class, appendFuture1);
    assertEquals(Code.INVALID_ARGUMENT, error1.getStatusCode().getCode());

    ApiFuture<AppendRowsResponse> appendFuture2 = sendTestMessage(writer, new String[] {"B"});
    assertTrue(appendFuture2.isDone());
    StatusRuntimeException error2 =
        assertFutureException(StatusRuntimeException.class, appendFuture2);
    assertEquals(Status.Code.FAILED_PRECONDITION, error2.getStatus().getCode());

    writer.close();
  }

  @Test
  void userCloseWhileRequestInflight() throws Exception {
    final StreamWriter writer = getTestStreamWriter();
    // Server will sleep 2 seconds before sending back the response.
    testBigQueryWrite.setResponseSleep(java.time.Duration.ofSeconds(2));
    testBigQueryWrite.addResponse(createAppendResponse(0));

    // Send a request and close the stream in separate thread while the request is inflight.
    final ApiFuture<AppendRowsResponse> appendFuture1 = sendTestMessage(writer, new String[] {"A"});
    Thread closeThread =
        new Thread(
            new Runnable() {
              @Override
              public void run() {
                writer.close();
              }
            });
    closeThread.start();

    // Due to the sleep on server, the append won't finish within 1 second even though stream
    // is being closed.
    assertThrows(
        TimeoutException.class,
        () -> {
          appendFuture1.get(1, TimeUnit.SECONDS);
        });

    // Within 2 seconds, the request should be done and stream should be closed.
    closeThread.join(2000);
    assertTrue(appendFuture1.isDone());
    assertEquals(0, appendFuture1.get().getAppendResult().getOffset().getValue());
  }

  @Test
  void serverCloseWhileRequestsInflight() throws Exception {
    StreamWriter writer = getTestStreamWriter();
    // Server will sleep 2 seconds before closing the connection.
    testBigQueryWrite.setResponseSleep(java.time.Duration.ofSeconds(2));
    testBigQueryWrite.addException(Status.INVALID_ARGUMENT.asException());

    // Send 10 requests, so that there are 10 inflight requests.
    int appendCount = 10;
    List<ApiFuture<AppendRowsResponse>> futures = new ArrayList<>();
    for (int i = 0; i < appendCount; i++) {
      futures.add(sendTestMessage(writer, new String[] {String.valueOf(i)}));
    }

    // Server close should properly handle all inflight requests.
    for (int i = 0; i < appendCount; i++) {
      if (i == 0) {
        ApiException actualError = assertFutureException(ApiException.class, futures.get(i));
        assertEquals(Code.INVALID_ARGUMENT, actualError.getStatusCode().getCode());
      } else {
        assertFutureException(StreamWriterClosedException.class, futures.get(i));
      }
    }

    writer.close();
  }

  @Test
  void testZeroMaxInflightRequests() throws Exception {
    StreamWriter writer =
        StreamWriter.newBuilder(TEST_STREAM_1, client)
            .setWriterSchema(createProtoSchema())
            .setMaxInflightRequests(0)
            .build();
    testBigQueryWrite.addResponse(createAppendResponse(0));
    verifyAppendIsBlocked(writer);
    writer.close();
  }

  @Test
  void testZeroMaxInflightBytes() throws Exception {
    StreamWriter writer =
        StreamWriter.newBuilder(TEST_STREAM_1, client)
            .setWriterSchema(createProtoSchema())
            .setMaxInflightBytes(0)
            .build();
    testBigQueryWrite.addResponse(createAppendResponse(0));
    verifyAppendIsBlocked(writer);
    writer.close();
  }

  @Test
  void testOneMaxInflightRequests() throws Exception {
    StreamWriter writer =
        StreamWriter.newBuilder(TEST_STREAM_1, client)
            .setWriterSchema(createProtoSchema())
            .setMaxInflightRequests(1)
            .build();
    // Server will sleep 1 second before every response.
    testBigQueryWrite.setResponseSleep(java.time.Duration.ofSeconds(1));
    testBigQueryWrite.addResponse(createAppendResponse(0));

    ApiFuture<AppendRowsResponse> appendFuture1 = sendTestMessage(writer, new String[] {"A"});
    assertTrue(writer.getInflightWaitSeconds() >= 1);
    assertEquals(0, appendFuture1.get().getAppendResult().getOffset().getValue());
    writer.close();
  }

  @Test
  void testOneMaxInflightRequests_MultiplexingCase() throws Exception {
    ConnectionWorkerPool.setOptions(Settings.builder().setMaxConnectionsPerRegion(2).build());
    StreamWriter writer1 =
        StreamWriter.newBuilder(TEST_STREAM_1, client)
            .setWriterSchema(createProtoSchema())
            .setLocation("US")
            .setEnableConnectionPool(true)
            .setMaxInflightRequests(1)
            .build();
    StreamWriter writer2 =
        StreamWriter.newBuilder(TEST_STREAM_2, client)
            .setWriterSchema(createProtoSchema())
            .setMaxInflightRequests(1)
            .setEnableConnectionPool(true)
            .setMaxInflightRequests(1)
            .setLocation("US")
            .build();

    // Server will sleep 1 second before every response.
    testBigQueryWrite.setResponseSleep(java.time.Duration.ofSeconds(1));
    testBigQueryWrite.addResponse(createAppendResponse(0));
    testBigQueryWrite.addResponse(createAppendResponse(1));

    ApiFuture<AppendRowsResponse> appendFuture1 = sendTestMessage(writer1, new String[] {"A"});
    ApiFuture<AppendRowsResponse> appendFuture2 = sendTestMessage(writer2, new String[] {"A"});

    assertTrue(writer1.getInflightWaitSeconds() >= 1);
    assertTrue(writer2.getInflightWaitSeconds() >= 1);
    assertEquals(0, appendFuture1.get().getAppendResult().getOffset().getValue());
    assertEquals(1, appendFuture2.get().getAppendResult().getOffset().getValue());
    writer1.close();
    writer2.close();
  }

  @Test
  void testOpenTelemetryAttributes_MultiplexingCase() throws Exception {
    ConnectionWorkerPool.setOptions(
        Settings.builder().setMinConnectionsPerRegion(1).setMaxConnectionsPerRegion(1).build());
    StreamWriter writer1 =
        StreamWriter.newBuilder(TEST_STREAM_1, client)
            .setWriterSchema(createProtoSchema())
            .setLocation("US")
            .setEnableConnectionPool(true)
            .setEnableOpenTelemetry(true)
            .build();
    StreamWriter writer2 =
        StreamWriter.newBuilder(TEST_STREAM_2, client)
            .setWriterSchema(createProtoSchema())
            .setLocation("US")
            .setEnableConnectionPool(true)
            .setEnableOpenTelemetry(true)
            .build();

    testBigQueryWrite.addResponse(createAppendResponse(0));
    testBigQueryWrite.addResponse(createAppendResponse(1));

    ApiFuture<AppendRowsResponse> appendFuture1 = sendTestMessage(writer1, new String[] {"A"});
    assertEquals(0, appendFuture1.get().getAppendResult().getOffset().getValue());
    Attributes attributes = writer1.getTelemetryAttributes();
    String attributesTableId = attributes.get(TelemetryMetrics.telemetryKeyTableId);
    assertEquals("projects/p/datasets/d1/tables/t1", attributesTableId);

    ApiFuture<AppendRowsResponse> appendFuture2 = sendTestMessage(writer2, new String[] {"A"});
    assertEquals(1, appendFuture2.get().getAppendResult().getOffset().getValue());
    attributes = writer2.getTelemetryAttributes();
    attributesTableId = attributes.get(TelemetryMetrics.telemetryKeyTableId);
    assertEquals("projects/p/datasets/d2/tables/t2", attributesTableId);

    writer1.close();
    writer2.close();
  }

  @Test
  void testProtoSchemaPiping_nonMultiplexingCase() throws Exception {
    ProtoSchema protoSchema = createProtoSchema();
    StreamWriter writer =
        StreamWriter.newBuilder(TEST_STREAM_1, client)
            .setWriterSchema(protoSchema)
            .setMaxInflightBytes(1)
            .build();
    long appendCount = 5;
    for (int i = 0; i < appendCount; i++) {
      testBigQueryWrite.addResponse(createAppendResponse(i));
    }

    List<ApiFuture<AppendRowsResponse>> futures = new ArrayList<>();
    for (int i = 0; i < appendCount; i++) {
      futures.add(writer.append(createProtoRows(new String[] {String.valueOf(i)}), i));
    }

    for (int i = 0; i < appendCount; i++) {
      assertEquals(i, futures.get(i).get().getAppendResult().getOffset().getValue());
    }
    assertEquals(appendCount, testBigQueryWrite.getAppendRequests().size());
    for (int i = 0; i < appendCount; i++) {
      AppendRowsRequest appendRowsRequest = testBigQueryWrite.getAppendRequests().get(i);
      assertEquals(i, appendRowsRequest.getOffset().getValue());
      if (i == 0) {
        appendRowsRequest.getProtoRows().getWriterSchema().equals(protoSchema);
        assertEquals(appendRowsRequest.getWriteStream(), TEST_STREAM_1);
      } else {
        appendRowsRequest.getProtoRows().getWriterSchema().equals(ProtoSchema.getDefaultInstance());
      }
    }
    writer.close();
  }

  @Test
  void testProtoSchemaPiping_multiplexingCase() throws Exception {
    // Use the shared connection mode.
    ConnectionWorkerPool.setOptions(
        Settings.builder().setMinConnectionsPerRegion(1).setMaxConnectionsPerRegion(1).build());
    ProtoSchema schema1 = createProtoSchema("Schema1");
    ProtoSchema schema2 = createProtoSchema("Schema2");
    StreamWriter writer1 =
        StreamWriter.newBuilder(TEST_STREAM_1, client)
            .setWriterSchema(schema1)
            .setLocation("US")
            .setEnableConnectionPool(true)
            .setMaxInflightRequests(1)
            .build();
    StreamWriter writer2 =
        StreamWriter.newBuilder(TEST_STREAM_2, client)
            .setWriterSchema(schema2)
            .setMaxInflightRequests(1)
            .setEnableConnectionPool(true)
            .setLocation("US")
            .build();

    long appendCountPerStream = 5;
    for (int i = 0; i < appendCountPerStream * 4; i++) {
      testBigQueryWrite.addResponse(createAppendResponse(i));
    }

    List<ApiFuture<AppendRowsResponse>> futures = new ArrayList<>();
    // In total insert append `appendCountPerStream` * 4 requests.
    // We insert using the pattern of streamWriter1, streamWriter1, streamWriter2, streamWriter2
    for (int i = 0; i < appendCountPerStream; i++) {
      futures.add(writer1.append(createProtoRows(new String[] {String.valueOf(i)}), i * 4));
      futures.add(writer1.append(createProtoRows(new String[] {String.valueOf(i)}), i * 4 + 1));
      futures.add(writer2.append(createProtoRows(new String[] {String.valueOf(i)}), i * 4 + 2));
      futures.add(writer2.append(createProtoRows(new String[] {String.valueOf(i)}), i * 4 + 3));
    }

    for (int i = 0; i < appendCountPerStream * 4; i++) {
      AppendRowsRequest appendRowsRequest = testBigQueryWrite.getAppendRequests().get(i);
      assertEquals(i, appendRowsRequest.getOffset().getValue());
      if (i % 4 == 0) {
        assertEquals(appendRowsRequest.getProtoRows().getWriterSchema(), schema1);
        assertEquals(appendRowsRequest.getWriteStream(), TEST_STREAM_1);
      } else if (i % 4 == 1) {
        assertEquals(
            appendRowsRequest.getProtoRows().getWriterSchema(), ProtoSchema.getDefaultInstance());
        // Before entering multiplexing (i == 1) case, the write stream won't be populated.
        assertEquals(appendRowsRequest.getWriteStream(), TEST_STREAM_1);
      } else if (i % 4 == 2) {
        assertEquals(appendRowsRequest.getProtoRows().getWriterSchema(), schema2);
        assertEquals(appendRowsRequest.getWriteStream(), TEST_STREAM_2);
      } else {
        assertEquals(
            appendRowsRequest.getProtoRows().getWriterSchema(), ProtoSchema.getDefaultInstance());
        assertEquals(appendRowsRequest.getWriteStream(), TEST_STREAM_2);
      }
      assertEquals(
          appendRowsRequest.getDefaultMissingValueInterpretation(),
          MissingValueInterpretation.MISSING_VALUE_INTERPRETATION_UNSPECIFIED);
    }

    writer1.close();
    writer2.close();
  }

  @Test
  void testMultiplexingWithDifferentStreamAndArrowSchema() throws Exception {
    // Use the shared connection mode.
    ConnectionWorkerPool.setOptions(
        Settings.builder().setMinConnectionsPerRegion(1).setMaxConnectionsPerRegion(1).build());
    Field col1 = new Field("col1", FieldType.nullable(new ArrowType.Utf8()), null);
    Schema arrowSchema1 = new Schema(Arrays.asList(col1));
    final ByteArrayOutputStream out1 = new ByteArrayOutputStream();
    MessageSerializer.serialize(new WriteChannel(Channels.newChannel(out1)), arrowSchema1);
    ArrowSchema serializedArrowSchema1 =
        ArrowSchema.newBuilder()
            .setSerializedSchema(ByteString.copyFrom(out1.toByteArray()))
            .build();

    Field col2 = new Field("col2", FieldType.nullable(new ArrowType.Utf8()), null);
    Schema arrowSchema2 = new Schema(Arrays.asList(col2));
    final ByteArrayOutputStream out2 = new ByteArrayOutputStream();
    MessageSerializer.serialize(new WriteChannel(Channels.newChannel(out2)), arrowSchema2);
    ArrowSchema serializedArrowSchema2 =
        ArrowSchema.newBuilder()
            .setSerializedSchema(ByteString.copyFrom(out2.toByteArray()))
            .build();

    try (StreamWriter writer1 =
            StreamWriter.newBuilder(TEST_STREAM_1, client)
                .setWriterSchema(serializedArrowSchema1)
                .setLocation("US")
                .setEnableConnectionPool(true)
                .build();
        StreamWriter writer2 =
            StreamWriter.newBuilder(TEST_STREAM_2, client)
                .setWriterSchema(serializedArrowSchema2)
                .setEnableConnectionPool(true)
                .setLocation("US")
                .build(); ) {

      // Verify they are sharing the same connection pool.
      assertEquals(
          writer1.getTestOnlyConnectionWorkerPool(), writer2.getTestOnlyConnectionWorkerPool());

      testBigQueryWrite.addResponse(createAppendResponse(0));
      testBigQueryWrite.addResponse(createAppendResponse(1));

      com.google.cloud.bigquery.storage.v1.ArrowRecordBatch batch1 =
          createArrowRecordBatch(arrowSchema1, allocator, new String[] {"val1"});
      com.google.cloud.bigquery.storage.v1.ArrowRecordBatch batch2 =
          createArrowRecordBatch(arrowSchema2, allocator, new String[] {"val2"});

      ApiFuture<AppendRowsResponse> future1 = writer1.append(batch1, 0L);
      ApiFuture<AppendRowsResponse> future2 = writer2.append(batch2, 1L);

      assertEquals(0, future1.get().getAppendResult().getOffset().getValue());
      assertEquals(1, future2.get().getAppendResult().getOffset().getValue());

      assertEquals(2, testBigQueryWrite.getAppendRequests().size());

      // Verify both requests sent to backend contain stream and schema.
      AppendRowsRequest request1 = testBigQueryWrite.getAppendRequests().get(0);
      assertEquals(TEST_STREAM_1, request1.getWriteStream());
      assertEquals(serializedArrowSchema1, request1.getArrowRows().getWriterSchema());
      assertEquals(
          batch1.getSerializedRecordBatch(),
          request1.getArrowRows().getRows().getSerializedRecordBatch());

      AppendRowsRequest request2 = testBigQueryWrite.getAppendRequests().get(1);
      assertEquals(TEST_STREAM_2, request2.getWriteStream());
      assertEquals(serializedArrowSchema2, request2.getArrowRows().getWriterSchema());
      assertEquals(
          batch2.getSerializedRecordBatch(),
          request2.getArrowRows().getRows().getSerializedRecordBatch());
    }
  }

  @Test
  void testFixedCredentialProvider_nullProvider() throws Exception {
    // Use the shared connection mode.
    ConnectionWorkerPool.setOptions(
        Settings.builder().setMinConnectionsPerRegion(1).setMaxConnectionsPerRegion(1).build());
    ProtoSchema schema1 = createProtoSchema("Schema1");
    ProtoSchema schema2 = createProtoSchema("Schema2");
    CredentialsProvider credentialsProvider1 = FixedCredentialsProvider.create(null);
    CredentialsProvider credentialsProvider2 = FixedCredentialsProvider.create(null);
    StreamWriter writer1 =
        StreamWriter.newBuilder(TEST_STREAM_1, client)
            .setWriterSchema(schema1)
            .setLocation("US")
            .setEnableConnectionPool(true)
            .setMaxInflightRequests(1)
            .setCredentialsProvider(credentialsProvider1)
            .build();
    StreamWriter writer2 =
        StreamWriter.newBuilder(TEST_STREAM_2, client)
            .setWriterSchema(schema2)
            .setMaxInflightRequests(1)
            .setEnableConnectionPool(true)
            .setCredentialsProvider(credentialsProvider2)
            .setLocation("US")
            .build();
    // Null credential provided belong to the same connection pool.
    assertEquals(writer1.getTestOnlyConnectionPoolMap().size(), 1);
  }

  @Test
  void testFixedCredentialProvider_twoCredentialsSplitPool() throws Exception {
    // Use the shared connection mode.
    ConnectionWorkerPool.setOptions(
        Settings.builder().setMinConnectionsPerRegion(1).setMaxConnectionsPerRegion(1).build());
    ProtoSchema schema1 = createProtoSchema("Schema1");
    ProtoSchema schema2 = createProtoSchema("Schema2");
    UserCredentials userCredentials1 =
        UserCredentials.newBuilder()
            .setClientId("CLIENT_ID_1")
            .setClientSecret("CLIENT_SECRET_1")
            .setRefreshToken("REFRESH_TOKEN_1")
            .build();
    CredentialsProvider credentialsProvider1 = FixedCredentialsProvider.create(userCredentials1);
    UserCredentials userCredentials2 =
        UserCredentials.newBuilder()
            .setClientId("CLIENT_ID_2")
            .setClientSecret("CLIENT_SECRET_2")
            .setRefreshToken("REFRESH_TOKEN_2")
            .build();
    CredentialsProvider credentialsProvider2 = FixedCredentialsProvider.create(userCredentials2);
    StreamWriter writer1 =
        StreamWriter.newBuilder(TEST_STREAM_1)
            .setWriterSchema(schema1)
            .setLocation("US")
            .setEnableConnectionPool(true)
            .setMaxInflightRequests(1)
            .setCredentialsProvider(credentialsProvider1)
            .build();
    StreamWriter writer2 =
        StreamWriter.newBuilder(TEST_STREAM_2)
            .setWriterSchema(schema2)
            .setMaxInflightRequests(1)
            .setEnableConnectionPool(true)
            .setLocation("US")
            .setCredentialsProvider(credentialsProvider2)
            .build();
    assertEquals(writer1.getTestOnlyConnectionPoolMap().size(), 2);
  }

  @Test
  void testFixedCredentialProvider_twoProviderSameCredentialSharePool() throws Exception {
    // Use the shared connection mode.
    ConnectionWorkerPool.setOptions(
        Settings.builder().setMinConnectionsPerRegion(1).setMaxConnectionsPerRegion(1).build());
    ProtoSchema schema1 = createProtoSchema("Schema1");
    ProtoSchema schema2 = createProtoSchema("Schema2");
    UserCredentials userCredentials =
        UserCredentials.newBuilder()
            .setClientId("CLIENT_ID_1")
            .setClientSecret("CLIENT_SECRET_1")
            .setRefreshToken("REFRESH_TOKEN_1")
            .build();
    CredentialsProvider credentialsProvider1 = FixedCredentialsProvider.create(userCredentials);
    CredentialsProvider credentialsProvider2 = FixedCredentialsProvider.create(userCredentials);
    StreamWriter writer1 =
        StreamWriter.newBuilder(TEST_STREAM_1)
            .setWriterSchema(schema1)
            .setLocation("US")
            .setEnableConnectionPool(true)
            .setMaxInflightRequests(1)
            .setCredentialsProvider(credentialsProvider1)
            .build();
    StreamWriter writer2 =
        StreamWriter.newBuilder(TEST_STREAM_2)
            .setWriterSchema(schema2)
            .setMaxInflightRequests(1)
            .setEnableConnectionPool(true)
            .setLocation("US")
            .setCredentialsProvider(credentialsProvider2)
            .build();
    assertEquals(writer1.getTestOnlyConnectionPoolMap().size(), 1);
  }

  @Test
  void testDefaultValueInterpretation_multiplexingCase() throws Exception {
    // Use the shared connection mode.
    ConnectionWorkerPool.setOptions(
        Settings.builder().setMinConnectionsPerRegion(1).setMaxConnectionsPerRegion(1).build());
    ProtoSchema schema1 = createProtoSchema("Schema1");
    ProtoSchema schema2 = createProtoSchema("Schema2");
    StreamWriter writer1 =
        StreamWriter.newBuilder(TEST_STREAM_1, client)
            .setWriterSchema(schema1)
            .setLocation("US")
            .setEnableConnectionPool(true)
            .setMaxInflightRequests(1)
            .setDefaultMissingValueInterpretation(MissingValueInterpretation.DEFAULT_VALUE)
            .build();
    StreamWriter writer2 =
        StreamWriter.newBuilder(TEST_STREAM_2, client)
            .setWriterSchema(schema2)
            .setMaxInflightRequests(1)
            .setEnableConnectionPool(true)
            .setLocation("US")
            .setDefaultMissingValueInterpretation(MissingValueInterpretation.NULL_VALUE)
            .build();

    long appendCountPerStream = 5;
    for (int i = 0; i < appendCountPerStream * 4; i++) {
      testBigQueryWrite.addResponse(createAppendResponse(i));
    }

    // In total insert append `appendCountPerStream` * 4 requests.
    // We insert using the pattern of streamWriter1, streamWriter1, streamWriter2, streamWriter2
    for (int i = 0; i < appendCountPerStream; i++) {
      ApiFuture<AppendRowsResponse> appendFuture1 =
          writer1.append(createProtoRows(new String[] {String.valueOf(i)}), i * 4);
      ApiFuture<AppendRowsResponse> appendFuture2 =
          writer1.append(createProtoRows(new String[] {String.valueOf(i)}), i * 4 + 1);
      ApiFuture<AppendRowsResponse> appendFuture3 =
          writer2.append(createProtoRows(new String[] {String.valueOf(i)}), i * 4 + 2);
      ApiFuture<AppendRowsResponse> appendFuture4 =
          writer2.append(createProtoRows(new String[] {String.valueOf(i)}), i * 4 + 3);
      appendFuture1.get();
      appendFuture2.get();
      appendFuture3.get();
      appendFuture4.get();
    }

    for (int i = 0; i < appendCountPerStream * 4; i++) {
      AppendRowsRequest appendRowsRequest = testBigQueryWrite.getAppendRequests().get(i);
      assertEquals(i, appendRowsRequest.getOffset().getValue());
      if (i % 4 <= 1) {
        assertEquals(
            appendRowsRequest.getDefaultMissingValueInterpretation(),
            MissingValueInterpretation.DEFAULT_VALUE);
      } else {
        assertEquals(
            appendRowsRequest.getDefaultMissingValueInterpretation(),
            MissingValueInterpretation.NULL_VALUE);
      }
    }

    writer1.close();
    writer2.close();
  }

  @Test
  void testAppendsWithTinyMaxInflightBytes() throws Exception {
    StreamWriter writer =
        StreamWriter.newBuilder(TEST_STREAM_1, client)
            .setWriterSchema(createProtoSchema())
            .setMaxInflightBytes(1)
            .build();
    // Server will sleep 100ms before every response.
    testBigQueryWrite.setResponseSleep(java.time.Duration.ofMillis(100));
    long appendCount = 10;
    for (int i = 0; i < appendCount; i++) {
      testBigQueryWrite.addResponse(createAppendResponse(i));
    }

    List<ApiFuture<AppendRowsResponse>> futures = new ArrayList<>();
    long appendStartTimeMs = System.currentTimeMillis();
    for (int i = 0; i < appendCount; i++) {
      futures.add(writer.append(createProtoRows(new String[] {String.valueOf(i)}), i));
    }
    long appendElapsedMs = System.currentTimeMillis() - appendStartTimeMs;
    assertTrue(appendElapsedMs >= 1000);

    for (int i = 0; i < appendCount; i++) {
      assertEquals(i, futures.get(i).get().getAppendResult().getOffset().getValue());
    }
    assertEquals(appendCount, testBigQueryWrite.getAppendRequests().size());
    for (int i = 0; i < appendCount; i++) {
      assertEquals(i, testBigQueryWrite.getAppendRequests().get(i).getOffset().getValue());
    }
    writer.close();
  }

  @Test
  void testAppendsWithTinyMaxInflightBytesThrow() throws Exception {
    StreamWriter writer =
        StreamWriter.newBuilder(TEST_STREAM_1, client)
            .setWriterSchema(createProtoSchema())
            .setMaxInflightBytes(1)
            .setLimitExceededBehavior(FlowController.LimitExceededBehavior.ThrowException)
            .build();
    Exceptions.InflightBytesLimitExceededException ex =
        assertThrows(
            Exceptions.InflightBytesLimitExceededException.class,
            () -> {
              writer.append(createProtoRows(new String[] {String.valueOf(10)}), -1);
            });
    assertEquals(ex.getStatus().getCode(), Status.RESOURCE_EXHAUSTED.getCode());
    assertTrue(
        ex.getStatus()
            .getDescription()
            .contains(
                "Exceeds client side inflight buffer, consider add more buffer or open more"
                    + " connections"));

    assertEquals(ex.getWriterId(), writer.getWriterId());
    assertEquals(1, ex.getCurrentLimit());
    writer.close();
  }

  @Test
  void testLimitBehaviorIgnoreNotAccepted() throws Exception {
    StatusRuntimeException ex =
        assertThrows(
            StatusRuntimeException.class,
            () -> {
              StreamWriter writer =
                  StreamWriter.newBuilder(TEST_STREAM_1, client)
                      .setWriterSchema(createProtoSchema())
                      .setMaxInflightBytes(1)
                      .setLimitExceededBehavior(FlowController.LimitExceededBehavior.Ignore)
                      .build();
            });
    assertEquals(ex.getStatus().getCode(), Status.INVALID_ARGUMENT.getCode());
    assertTrue(
        ex.getStatus()
            .getDescription()
            .contains("LimitExceededBehavior.Ignore is not supported on StreamWriter."));
  }

  @Test
  void testMessageTooLarge() throws Exception {
    StreamWriter writer = getTestStreamWriter();

    // There is an oppotunity to allow 20MB requests.
    String oversized =
        Strings.repeat("a", (int) (ConnectionWorker.getApiMaxRequestBytes() * 2 + 1));
    ApiFuture<AppendRowsResponse> appendFuture1 = sendTestMessage(writer, new String[] {oversized});
    assertTrue(appendFuture1.isDone());
    StatusRuntimeException actualError =
        assertFutureException(StatusRuntimeException.class, appendFuture1);
    assertEquals(Status.Code.INVALID_ARGUMENT, actualError.getStatus().getCode());
    assertTrue(actualError.getStatus().getDescription().contains("MessageSize is too large"));

    writer.close();
  }

  @Test
  void testWrongCompressionType() throws Exception {
    IllegalArgumentException ex =
        assertThrows(
            IllegalArgumentException.class,
            () -> {
              StreamWriter.newBuilder(TEST_STREAM_1, client).setCompressorName("not-gzip").build();
            });
    assertTrue(
        ex.getMessage()
            .contains(
                "Compression of type \"not-gzip\" isn't supported, only \"gzip\" compression is"
                    + " supported."));
  }

  @Test
  void testThrowExceptionWhileWithinAppendLoop_MaxWaitTimeExceed() throws Exception {
    ProtoSchema schema1 = createProtoSchema("foo");
    StreamWriter.setMaxRequestCallbackWaitTime(java.time.Duration.ofSeconds(1));
    StreamWriter writer =
        StreamWriter.newBuilder(TEST_STREAM_1, client).setWriterSchema(schema1).build();
    testBigQueryWrite.setResponseSleep(java.time.Duration.ofSeconds(3));

    long appendCount = 10;
    for (int i = 0; i < appendCount; i++) {
      testBigQueryWrite.addResponse(createAppendResponse(i));
    }

    // In total insert 5 requests,
    List<ApiFuture<AppendRowsResponse>> futures = new ArrayList<>();
    for (int i = 0; i < appendCount; i++) {
      futures.add(writer.append(createProtoRows(new String[] {String.valueOf(i)}), i));
    }

    for (int i = 0; i < appendCount; i++) {
      int finalI = i;
      ExecutionException ex =
          assertThrows(
              ExecutionException.class,
              () -> futures.get(finalI).get().getAppendResult().getOffset().getValue());
      if (i == 0) {
        assertThat(ex.getCause()).hasMessageThat().contains("Request has waited in inflight queue");
        assertThat(ex.getCause()).hasMessageThat().contains("requestReceivedTime:");
        assertThat(ex.getCause()).hasMessageThat().contains("placedInWaitingQueueTime:");
        assertThat(ex.getCause()).hasMessageThat().contains("placedInInflightQueueTime:");
        assertThat(ex.getCause()).hasMessageThat().contains("dispatchTimes:");
        assertThat(ex.getCause())
            .isInstanceOf(Exceptions.MaximumRequestCallbackWaitTimeExceededException.class);
        Exceptions.MaximumRequestCallbackWaitTimeExceededException mace =
            (Exceptions.MaximumRequestCallbackWaitTimeExceededException) ex.getCause();
        assertThat(mace.getRequestReceivedTime()).isNotNull();
        assertThat(mace.getPlacedInWaitingQueueTime()).isNotNull();
        assertThat(mace.getPlacedInInflightQueueTime()).isNotNull();
        assertThat(mace.getDispatchTimes()).isNotNull();
        assertThat(mace.getDispatchTimes()).isNotEmpty();
        assertThat(mace.getRequestReceivedTime().isAfter(mace.getPlacedInWaitingQueueTime()))
            .isFalse();
        assertThat(mace.getPlacedInWaitingQueueTime().isAfter(mace.getPlacedInInflightQueueTime()))
            .isFalse();
        assertThat(mace.getPlacedInInflightQueueTime().isAfter(mace.getDispatchTimes().get(0)))
            .isFalse();
      } else {
        assertThat(ex.getCause())
            .hasMessageThat()
            .contains("Connection is aborted due to an unrecoverable");
      }
    }
  }

  @Test
  void testAppendWithResetSuccess() throws Exception {
    try (StreamWriter writer = getTestStreamWriter()) {
      testBigQueryWrite.setCloseEveryNAppends(113);
      long appendCount = 10000;
      for (long i = 0; i < appendCount; i++) {
        testBigQueryWrite.addResponse(createAppendResponse(i));
      }
      List<ApiFuture<AppendRowsResponse>> futures = new ArrayList<>();
      for (long i = 0; i < appendCount; i++) {
        futures.add(sendTestMessage(writer, new String[] {String.valueOf(i)}, i));
      }
      for (int i = 0; i < appendCount; i++) {
        assertEquals(futures.get(i).get().getAppendResult().getOffset().getValue(), (long) i);
      }
      assertTrue(testBigQueryWrite.getConnectionCount() >= (int) (appendCount / 113.0));
    }
  }

  @Test
  void testAppendWithResetNeverSuccess() throws Exception {
    try (StreamWriter writer = getTestStreamWriter()) {
      testBigQueryWrite.setCloseForeverAfter(1);
      long appendCount = 100;
      for (long i = 0; i < appendCount; i++) {
        testBigQueryWrite.addResponse(createAppendResponse(i));
      }
      List<ApiFuture<AppendRowsResponse>> futures = new ArrayList<>();
      for (long i = 0; i < appendCount; i++) {
        futures.add(sendTestMessage(writer, new String[] {String.valueOf(i)}, i));
      }
      // first request succeeded.
      assertEquals(futures.get(0).get().getAppendResult().getOffset().getValue(), 0);
      // after 5 seconds, the requests will bail out.
      for (int i = 1; i < appendCount; i++) {
        if (i == 1) {
          assertFutureException(AbortedException.class, futures.get(i));
        } else {
          assertFutureException(StreamWriterClosedException.class, futures.get(i));
        }
      }
    }
  }

  @Test
  void testAppendWithResetNeverSuccessWithMultiplexing() throws Exception {
    try (StreamWriter writer = getMultiplexingTestStreamWriter()) {
      testBigQueryWrite.setCloseForeverAfter(1);
      long appendCount = 100;
      for (long i = 0; i < appendCount; i++) {
        testBigQueryWrite.addResponse(createAppendResponse(i));
      }
      List<ApiFuture<AppendRowsResponse>> futures = new ArrayList<>();
      for (long i = 0; i < appendCount; i++) {
        futures.add(sendTestMessage(writer, new String[] {String.valueOf(i)}, i));
      }
      // first request succeeded.
      assertEquals(futures.get(0).get().getAppendResult().getOffset().getValue(), 0);
      // after 5 seconds, the requests will bail out.
      for (int i = 1; i < appendCount; i++) {
        if (i == 1) {
          assertFutureException(AbortedException.class, futures.get(i));
        } else {
          assertFutureException(StreamWriterClosedException.class, futures.get(i));
        }
      }
    }
  }

  // This test is setup for the server to force a retry after all records are sent. Ensure the
  // records are resent, even if no new records are appeneded.
  @Test
  void testRetryAfterAllRecordsInflight() throws Exception {
    try (StreamWriter writer = getTestStreamWriter()) {
      testBigQueryWrite.setCloseEveryNAppends(2);
      testBigQueryWrite.setTimesToClose(1);
      testBigQueryWrite.addResponse(createAppendResponse(0));
      testBigQueryWrite.addResponse(createAppendResponse(1));

      ApiFuture<AppendRowsResponse> appendFuture1 = sendTestMessage(writer, new String[] {"A"}, 0);
      ApiFuture<AppendRowsResponse> appendFuture2 = sendTestMessage(writer, new String[] {"B"}, 1);
      TimeUnit.SECONDS.sleep(1);
      assertEquals(0, appendFuture1.get().getAppendResult().getOffset().getValue());
      assertEquals(1, appendFuture2.get().getAppendResult().getOffset().getValue());
    }
  }

  @Test
  void testWriterClosedStream() throws Exception {
    try (StreamWriter writer = getTestStreamWriter()) {
      // Writer is closed without any traffic.
      TimeUnit.SECONDS.sleep(1);
    }
  }

  @Test
  void testWriterAlreadyClosedException() throws Exception {
    StreamWriter writer = getTestStreamWriter();
    writer.close();
    ApiFuture<AppendRowsResponse> appendFuture1 = sendTestMessage(writer, new String[] {"A"}, 0);
    Exceptions.StreamWriterClosedException actualError =
        assertFutureException(Exceptions.StreamWriterClosedException.class, appendFuture1);
    // The basic StatusRuntimeException API is not changed.
    assertTrue(actualError instanceof StatusRuntimeException);
    assertEquals(Status.Code.FAILED_PRECONDITION, actualError.getStatus().getCode());
    assertTrue(actualError.getStatus().getDescription().contains("User closed StreamWriter"));
    assertEquals(actualError.getWriterId(), writer.getWriterId());
    assertEquals(actualError.getStreamName(), writer.getStreamName());
  }

  @Test
  void testWriterClosedException() throws Exception {
    StreamWriter writer = getTestStreamWriter();
    testBigQueryWrite.addException(Status.INTERNAL.asException());
    ApiFuture<AppendRowsResponse> appendFuture1 = sendTestMessage(writer, new String[] {"A"}, 0);
    try {
      appendFuture1.get();
    } catch (Exception e) {
    }
    ApiFuture<AppendRowsResponse> appendFuture2 = sendTestMessage(writer, new String[] {"A"}, 0);
    Exceptions.StreamWriterClosedException actualError =
        assertFutureException(Exceptions.StreamWriterClosedException.class, appendFuture2);
    // The basic StatusRuntimeException API is not changed.
    assertTrue(actualError instanceof StatusRuntimeException);
    assertEquals(Status.Code.FAILED_PRECONDITION, actualError.getStatus().getCode());
    assertTrue(actualError.getStatus().getDescription().contains("Connection is closed"));
    assertEquals(actualError.getWriterId(), writer.getWriterId());
    assertEquals(actualError.getStreamName(), writer.getStreamName());
  }

  @Test
  void testWriterId()
      throws Descriptors.DescriptorValidationException, IOException, InterruptedException {
    StreamWriter writer1 = getTestStreamWriter();
    assertFalse(writer1.getWriterId().isEmpty());
    StreamWriter writer2 = getTestStreamWriter();
    assertFalse(writer2.getWriterId().isEmpty());
    assertNotEquals(writer1.getWriterId(), writer2.getWriterId());
  }

  @Test
  void testInitialization_operationKind() throws Exception {
    try (StreamWriter streamWriter = getMultiplexingTestStreamWriter()) {
      assertEquals(streamWriter.getConnectionOperationType(), Kind.CONNECTION_WORKER_POOL);
    }
    try (StreamWriter streamWriter = getTestStreamWriter()) {
      assertEquals(streamWriter.getConnectionOperationType(), Kind.CONNECTION_WORKER);
    }
  }

  @Test
  void testExtractDatasetName() throws Exception {
    assertEquals(
        StreamWriter.extractDatasetAndProjectName(
            "projects/project1/datasets/dataset2/tables/something"),
        "projects/project1/datasets/dataset2/");

    IllegalStateException ex =
        assertThrows(
            IllegalStateException.class,
            () -> {
              StreamWriter.extractDatasetAndProjectName(
                  "wrong/projects/project1/wrong/datasets/dataset2/tables/something");
            });
    assertTrue(ex.getMessage().contains("The passed in stream name does not match"));
  }

  @Test
  void testRetryInUnrecoverableStatus_MultiplexingCase() throws Exception {
    ConnectionWorkerPool.setOptions(
        Settings.builder().setMinConnectionsPerRegion(1).setMaxConnectionsPerRegion(4).build());
    ConnectionWorkerPool.enableTestingLogic();

    // Setup: create three stream writers, two of them are writing to the same stream.
    // Those four stream writers should be assigned to the same connection.
    // 1. Submit three requests at first to trigger connection retry limitation.
    // 2. At this point the connection should be entering a unrecoverable state.
    // 3. Further submit requests to those stream writers would trigger connection reassignment.
    StreamWriter writer1 = getMultiplexingStreamWriter(TEST_STREAM_1);
    StreamWriter writer2 = getMultiplexingStreamWriter(TEST_STREAM_2);
    StreamWriter writer3 = getMultiplexingStreamWriter(TEST_STREAM_3);
    StreamWriter writer4 = getMultiplexingStreamWriter(TEST_STREAM_3);

    testBigQueryWrite.setCloseForeverAfter(2);
    testBigQueryWrite.setTimesToClose(1);
    testBigQueryWrite.addResponse(createAppendResponse(0));
    testBigQueryWrite.addResponse(createAppendResponse(1));

    // Connection will be failed after triggering the third append.
    ApiFuture<AppendRowsResponse> appendFuture1 = sendTestMessage(writer1, new String[] {"A"}, 0);
    ApiFuture<AppendRowsResponse> appendFuture2 = sendTestMessage(writer2, new String[] {"B"}, 1);
    ApiFuture<AppendRowsResponse> appendFuture3 = sendTestMessage(writer3, new String[] {"C"}, 2);
    TimeUnit.SECONDS.sleep(1);
    assertEquals(0, appendFuture1.get().getAppendResult().getOffset().getValue());
    assertEquals(1, appendFuture2.get().getAppendResult().getOffset().getValue());
    assertThrows(
        ExecutionException.class,
        () -> {
          assertEquals(2, appendFuture3.get().getAppendResult().getOffset().getValue());
        });
    assertEquals(writer1.getTestOnlyConnectionWorkerPool().getTotalConnectionCount(), 1);
    assertEquals(writer1.getTestOnlyConnectionWorkerPool().getCreateConnectionCount(), 1);

    // Insert another request to the writer attached to closed connection would create another
    // connection.

    testBigQueryWrite.setCloseForeverAfter(0);
    testBigQueryWrite.addResponse(createAppendResponse(4));
    testBigQueryWrite.addResponse(createAppendResponse(5));
    testBigQueryWrite.addResponse(createAppendResponse(6));
    ApiFuture<AppendRowsResponse> appendFuture4 = sendTestMessage(writer4, new String[] {"A"}, 2);
    ApiFuture<AppendRowsResponse> appendFuture5 = sendTestMessage(writer1, new String[] {"A"}, 3);
    ApiFuture<AppendRowsResponse> appendFuture6 = sendTestMessage(writer2, new String[] {"B"}, 4);
    assertEquals(4, appendFuture4.get().getAppendResult().getOffset().getValue());
    assertEquals(5, appendFuture5.get().getAppendResult().getOffset().getValue());
    assertEquals(6, appendFuture6.get().getAppendResult().getOffset().getValue());
    assertEquals(writer1.getTestOnlyConnectionWorkerPool().getTotalConnectionCount(), 1);
    assertEquals(writer1.getTestOnlyConnectionWorkerPool().getCreateConnectionCount(), 2);

    writer1.close();
    writer2.close();
    writer3.close();
    writer4.close();
    assertEquals(writer1.getTestOnlyConnectionWorkerPool().getTotalConnectionCount(), 0);
  }

  @Test
  void testCloseWhileInUnrecoverableState() throws Exception {
    ConnectionWorkerPool.setOptions(
        Settings.builder().setMinConnectionsPerRegion(1).setMaxConnectionsPerRegion(4).build());
    ConnectionWorkerPool.enableTestingLogic();

    // Setup: create three stream writers
    // 1. Submit three requests at first to trigger connection retry limitation.
    // 2. Submit request to writer3 to trigger reassignment
    // 3. Close the previous two writers would be succesful
    StreamWriter writer1 = getMultiplexingStreamWriter(TEST_STREAM_1);
    StreamWriter writer2 = getMultiplexingStreamWriter(TEST_STREAM_2);
    StreamWriter writer3 = getMultiplexingStreamWriter(TEST_STREAM_3);

    testBigQueryWrite.setCloseForeverAfter(2);
    testBigQueryWrite.setTimesToClose(1);
    testBigQueryWrite.addResponse(createAppendResponse(0));
    testBigQueryWrite.addResponse(createAppendResponse(1));

    // Connection will be failed after triggering the third append.
    ApiFuture<AppendRowsResponse> appendFuture1 = sendTestMessage(writer1, new String[] {"A"}, 0);
    ApiFuture<AppendRowsResponse> appendFuture2 = sendTestMessage(writer2, new String[] {"B"}, 1);
    ApiFuture<AppendRowsResponse> appendFuture3 = sendTestMessage(writer3, new String[] {"C"}, 2);
    TimeUnit.SECONDS.sleep(1);
    assertEquals(0, appendFuture1.get().getAppendResult().getOffset().getValue());
    assertEquals(1, appendFuture2.get().getAppendResult().getOffset().getValue());
    assertThrows(
        ExecutionException.class,
        () -> {
          assertEquals(2, appendFuture3.get().getAppendResult().getOffset().getValue());
        });
    assertEquals(writer1.getTestOnlyConnectionWorkerPool().getTotalConnectionCount(), 1);
    assertEquals(writer1.getTestOnlyConnectionWorkerPool().getCreateConnectionCount(), 1);

    writer1.close();
    writer2.close();
    // We will still be left with one request
    assertEquals(writer1.getTestOnlyConnectionWorkerPool().getCreateConnectionCount(), 1);
  }

  public StreamWriter getMultiplexingStreamWriter(String streamName) throws IOException {
    return StreamWriter.newBuilder(streamName, client)
        .setWriterSchema(createProtoSchema())
        .setEnableConnectionPool(true)
        .setMaxInflightRequests(10)
        .setLocation("US")
        .setMaxRetryDuration(java.time.Duration.ofMillis(100))
        .setRetrySettings(retrySettings)
        .build();
  }

  // Timeout to ensure close() doesn't wait for done callback timeout.
  @org.junit.jupiter.api.Timeout(10000)
  void testCloseDisconnectedStream() throws Exception {
    StreamWriter writer =
        StreamWriter.newBuilder(TEST_STREAM_1)
            .setCredentialsProvider(NoCredentialsProvider.create())
            .setChannelProvider(serviceHelper.createChannelProvider())
            .setWriterSchema(createProtoSchema())
            .build();

    testBigQueryWrite.addResponse(createAppendResponse(0));
    ApiFuture<AppendRowsResponse> appendFuture1 = sendTestMessage(writer, new String[] {"A"});
    assertEquals(0, appendFuture1.get().getAppendResult().getOffset().getValue());
    serviceHelper.stop();
    // Ensure closing the writer after disconnect succeeds.
    writer.close();
  }

  @Test
  void testSetAndGetMissingValueInterpretationMap() throws Exception {
    StreamWriter.Builder writerBuilder = getTestStreamWriterBuilder();
    Map<String, AppendRowsRequest.MissingValueInterpretation> missingValueMap = new HashMap();
    missingValueMap.put("col1", AppendRowsRequest.MissingValueInterpretation.NULL_VALUE);
    missingValueMap.put("col3", AppendRowsRequest.MissingValueInterpretation.DEFAULT_VALUE);
    writerBuilder.setMissingValueInterpretationMap(missingValueMap);
    StreamWriter writer = writerBuilder.build();
    assertEquals(missingValueMap, writer.getMissingValueInterpretationMap());
  }

  @Test
  void testAppendWithoutMissingValueMap() throws Exception {
    try (StreamWriter writer = getTestStreamWriter()) {

      testBigQueryWrite.addResponse(createAppendResponse(0));

      ApiFuture<AppendRowsResponse> responseFuture =
          writer.append(createProtoRows(new String[] {String.valueOf(0)}), 0);

      assertEquals(0, responseFuture.get().getAppendResult().getOffset().getValue());

      verifyAppendRequests(1);
      assertTrue(
          testBigQueryWrite.getAppendRequests().get(0).getMissingValueInterpretations().isEmpty());
    }
  }

  @Test
  void testAppendWithMissingValueMap() throws Exception {
    Map<String, AppendRowsRequest.MissingValueInterpretation> missingValueMap = new HashMap();
    missingValueMap.put("col1", AppendRowsRequest.MissingValueInterpretation.NULL_VALUE);
    missingValueMap.put("col3", AppendRowsRequest.MissingValueInterpretation.DEFAULT_VALUE);

    try (StreamWriter writer =
        getTestStreamWriterBuilder().setMissingValueInterpretationMap(missingValueMap).build()) {

      testBigQueryWrite.addResponse(createAppendResponse(0));

      ApiFuture<AppendRowsResponse> responseFuture =
          writer.append(createProtoRows(new String[] {String.valueOf(0)}), 0);

      assertEquals(0, responseFuture.get().getAppendResult().getOffset().getValue());

      verifyAppendRequests(1);

      assertEquals(
          testBigQueryWrite.getAppendRequests().get(0).getMissingValueInterpretations(),
          missingValueMap);
    }
  }

  @org.junit.jupiter.api.Timeout(10000)
  void testStreamWriterUserCloseMultiplexing() throws Exception {
    StreamWriter writer =
        StreamWriter.newBuilder(TEST_STREAM_1, client)
            .setWriterSchema(createProtoSchema())
            .setEnableConnectionPool(true)
            .setLocation("us")
            .build();

    writer.close();
    assertTrue(writer.isClosed());
    ApiFuture<AppendRowsResponse> appendFuture1 = sendTestMessage(writer, new String[] {"A"});
    ExecutionException ex =
        assertThrows(
            ExecutionException.class,
            () -> {
              appendFuture1.get();
            });
    assertEquals(
        Status.Code.FAILED_PRECONDITION,
        ((StatusRuntimeException) ex.getCause()).getStatus().getCode());
    assertTrue(writer.isUserClosed());
  }

  @org.junit.jupiter.api.Timeout(10000)
  void testStreamWriterUserCloseNoMultiplexing() throws Exception {
    StreamWriter writer =
        StreamWriter.newBuilder(TEST_STREAM_1, client).setWriterSchema(createProtoSchema()).build();

    writer.close();
    assertTrue(writer.isClosed());
    ApiFuture<AppendRowsResponse> appendFuture1 = sendTestMessage(writer, new String[] {"A"});
    ExecutionException ex =
        assertThrows(
            ExecutionException.class,
            () -> {
              appendFuture1.get();
            });
    assertEquals(
        Status.Code.FAILED_PRECONDITION,
        ((StatusRuntimeException) ex.getCause()).getStatus().getCode());
    assertTrue(writer.isUserClosed());
  }

  @org.junit.jupiter.api.Timeout(10000)
  void testStreamWriterPermanentErrorMultiplexing() throws Exception {
    StreamWriter writer =
        StreamWriter.newBuilder(TEST_STREAM_1, client)
            .setWriterSchema(createProtoSchema())
            .setEnableConnectionPool(true)
            .setLocation("us")
            .build();
    testBigQueryWrite.setCloseForeverAfter(1);
    // Permenant errror.
    testBigQueryWrite.setFailedStatus(Status.INVALID_ARGUMENT);
    testBigQueryWrite.addResponse(createAppendResponse(0));
    ApiFuture<AppendRowsResponse> appendFuture1 = sendTestMessage(writer, new String[] {"A"});
    appendFuture1.get();
    ApiFuture<AppendRowsResponse> appendFuture2 = sendTestMessage(writer, new String[] {"A"});
    ExecutionException ex =
        assertThrows(
            ExecutionException.class,
            () -> {
              appendFuture2.get();
            });
    assertTrue(ex.getCause() instanceof InvalidArgumentException);
    assertFalse(writer.isClosed());
    assertFalse(writer.isUserClosed());
  }

  @org.junit.jupiter.api.Timeout(10000)
  void testStreamWriterPermanentErrorNoMultiplexing() throws Exception {
    StreamWriter writer =
        StreamWriter.newBuilder(TEST_STREAM_1, client).setWriterSchema(createProtoSchema()).build();
    testBigQueryWrite.setCloseForeverAfter(1);
    // Permenant errror.
    testBigQueryWrite.setFailedStatus(Status.INVALID_ARGUMENT);
    testBigQueryWrite.addResponse(createAppendResponse(0));
    ApiFuture<AppendRowsResponse> appendFuture1 = sendTestMessage(writer, new String[] {"A"});
    appendFuture1.get();
    ApiFuture<AppendRowsResponse> appendFuture2 = sendTestMessage(writer, new String[] {"A"});
    ExecutionException ex =
        assertThrows(
            ExecutionException.class,
            () -> {
              appendFuture2.get();
            });
    assertTrue(writer.isClosed());
    assertTrue(ex.getCause() instanceof InvalidArgumentException);
    assertFalse(writer.isUserClosed());
  }

  @org.junit.jupiter.api.Timeout(10000)
  void testBuilderDefaultSetting() throws Exception {
    StreamWriter.Builder writerBuilder = StreamWriter.newBuilder(TEST_STREAM_1);
    BigQueryWriteSettings writeSettings = StreamWriter.getBigQueryWriteSettings(writerBuilder);
    assertEquals(
        BigQueryWriteSettings.defaultExecutorProviderBuilder().build().toString(),
        writeSettings.getBackgroundExecutorProvider().toString());
    assertEquals(
        BigQueryWriteSettings.defaultCredentialsProviderBuilder().build().toString(),
        writeSettings.getCredentialsProvider().toString());
    assertTrue(
        writeSettings.getTransportChannelProvider() instanceof InstantiatingGrpcChannelProvider);
    assertTrue(
        ((InstantiatingGrpcChannelProvider) writeSettings.getTransportChannelProvider())
            .getKeepAliveWithoutCalls());
    assertEquals(
        ((InstantiatingGrpcChannelProvider) writeSettings.getTransportChannelProvider())
            .getKeepAliveTimeoutDuration(),
        java.time.Duration.ofMinutes(1));
    assertEquals(
        ((InstantiatingGrpcChannelProvider) writeSettings.getTransportChannelProvider())
            .getKeepAliveTimeDuration(),
        java.time.Duration.ofMinutes(1));
    assertEquals(
        BigQueryWriteSettings.getDefaultEndpoint(), writeSettings.getEndpoint().toString());
  }

  @org.junit.jupiter.api.Timeout(10000)
  void testBuilderExplicitSetting() throws Exception {
    // Client has special seetings.
    BigQueryWriteSettings clientSettings =
        BigQueryWriteSettings.newBuilder()
            .setEndpoint("xxx:345")
            .setBackgroundExecutorProvider(
                InstantiatingExecutorProvider.newBuilder().setExecutorThreadCount(4).build())
            .setTransportChannelProvider(serviceHelper.createChannelProvider())
            .setCredentialsProvider(NoCredentialsProvider.create())
            .build();
    BigQueryWriteClient client = BigQueryWriteClient.create(clientSettings);
    StreamWriter.Builder writerWithClient = StreamWriter.newBuilder(TEST_STREAM_1, client);
    BigQueryWriteSettings writerSettings = StreamWriter.getBigQueryWriteSettings(writerWithClient);
    assertEquals("xxx:345", writerSettings.getEndpoint());
    assertTrue(
        writerSettings.getBackgroundExecutorProvider() instanceof InstantiatingExecutorProvider);
    assertEquals(
        4,
        ((InstantiatingExecutorProvider) writerSettings.getBackgroundExecutorProvider())
            .getExecutorThreadCount());

    // Explicit setting on StreamWriter is respected.
    StreamWriter.Builder writerWithClientWithOverrides =
        StreamWriter.newBuilder(TEST_STREAM_1, client)
            .setEndpoint("yyy:345")
            .setExecutorProvider(
                InstantiatingExecutorProvider.newBuilder().setExecutorThreadCount(14).build())
            .setChannelProvider(
                BigQueryWriteSettings.defaultGrpcTransportProviderBuilder()
                    .setKeepAliveTimeoutDuration(java.time.Duration.ofSeconds(500))
                    .build())
            .setCredentialsProvider(
                BigQueryWriteSettings.defaultCredentialsProviderBuilder()
                    .setScopesToApply(Arrays.asList("A", "B"))
                    .build());
    BigQueryWriteSettings writerSettings2 =
        StreamWriter.getBigQueryWriteSettings(writerWithClientWithOverrides);
    assertEquals("yyy:345", writerSettings2.getEndpoint());
    assertTrue(
        writerSettings2.getBackgroundExecutorProvider() instanceof InstantiatingExecutorProvider);
    assertEquals(
        14,
        ((InstantiatingExecutorProvider) writerSettings2.getBackgroundExecutorProvider())
            .getExecutorThreadCount());
    assertTrue(
        writerSettings2.getTransportChannelProvider() instanceof InstantiatingGrpcChannelProvider);
    assertEquals(
        java.time.Duration.ofSeconds(500),
        ((InstantiatingGrpcChannelProvider) writerSettings2.getTransportChannelProvider())
            .getKeepAliveTimeoutDuration());
    assertTrue(writerSettings2.getCredentialsProvider() instanceof GoogleCredentialsProvider);
    assertEquals(
        2,
        ((GoogleCredentialsProvider) writerSettings2.getCredentialsProvider())
            .getScopesToApply()
            .size());

    client.close();
    client.awaitTermination(10, TimeUnit.SECONDS);
  }

  @Test
  void testAppendSuccessAndInternalErrorRetrySuccess() throws Exception {
    StreamWriter writer = getTestStreamWriterRetryEnabled();
    testBigQueryWrite.addResponse(createAppendResponse(0));
    testBigQueryWrite.addStatusException(
        com.google.rpc.Status.newBuilder().setCode(Code.INTERNAL.ordinal()).build());
    testBigQueryWrite.addResponse(createAppendResponse(0));
    testBigQueryWrite.addResponse(createAppendResponse(0));

    ApiFuture<AppendRowsResponse> appendFuture1 =
        writer.append(createProtoRows(new String[] {"A"}));
    ApiFuture<AppendRowsResponse> appendFuture2 =
        writer.append(createProtoRows(new String[] {"B"}));
    ApiFuture<AppendRowsResponse> appendFuture3 =
        writer.append(createProtoRows(new String[] {"C"}));

    assertEquals(0, appendFuture1.get().getAppendResult().getOffset().getValue());
    assertEquals(0, appendFuture2.get().getAppendResult().getOffset().getValue());
    assertEquals(0, appendFuture3.get().getAppendResult().getOffset().getValue());

    writer.close();
  }

  @Test
  void testAppendSuccessAndInternalQuotaErrorRetrySuccess() throws Exception {
    StreamWriter writer = getTestStreamWriterRetryEnabled();
    testBigQueryWrite.addResponse(createAppendResponse(0));
    testBigQueryWrite.addStatusException(
        com.google.rpc.Status.newBuilder().setCode(Code.RESOURCE_EXHAUSTED.ordinal()).build());
    testBigQueryWrite.addResponse(createAppendResponse(0));
    testBigQueryWrite.addResponse(createAppendResponse(0));

    ApiFuture<AppendRowsResponse> appendFuture1 =
        writer.append(createProtoRows(new String[] {"A"}));
    ApiFuture<AppendRowsResponse> appendFuture2 =
        writer.append(createProtoRows(new String[] {"B"}));
    ApiFuture<AppendRowsResponse> appendFuture3 =
        writer.append(createProtoRows(new String[] {"C"}));

    assertEquals(0, appendFuture1.get().getAppendResult().getOffset().getValue());
    assertEquals(0, appendFuture2.get().getAppendResult().getOffset().getValue());
    assertEquals(0, appendFuture3.get().getAppendResult().getOffset().getValue());

    writer.close();
  }

  /* temporarily disable test as static variable is interfering with other tests
  @Test
  void testInternalQuotaError_MaxWaitTimeExceed_RetrySuccess() throws Exception {
    // In order for the test to succeed, the given request must complete successfully even after all
    // the retries. The fake server is configured to fail 3 times with a quota error. This means the
    // client will perform retry with exponential backoff. The fake server injects 1 second of delay
    // for each response. In addition, the exponential backoff injects a couple of seconds of delay.
    // This yields an overall delay of about 5 seconds before the request succeeds. If the request
    // send timestamp was being set only once, this would eventually exceed the 4 second timeout
    // limit, and throw an exception. With the current behavior, the request send timestamp is reset
    // each time a retry is performed, so we never exceed the 4 second timeout limit.
    StreamWriter.setMaxRequestCallbackWaitTime(java.time.Duration.ofSeconds(4));
    testBigQueryWrite.setResponseSleep(Duration.ofSeconds(1));
    StreamWriter writer = getTestStreamWriterRetryEnabled();
    testBigQueryWrite.addStatusException(
        com.google.rpc.Status.newBuilder().setCode(Code.RESOURCE_EXHAUSTED.ordinal()).build());
    testBigQueryWrite.addStatusException(
        com.google.rpc.Status.newBuilder().setCode(Code.RESOURCE_EXHAUSTED.ordinal()).build());
    testBigQueryWrite.addStatusException(
        com.google.rpc.Status.newBuilder().setCode(Code.RESOURCE_EXHAUSTED.ordinal()).build());
    testBigQueryWrite.addResponse(createAppendResponse(0));

    ApiFuture<AppendRowsResponse> appendFuture1 =
        writer.append(createProtoRows(new String[] {"A"}));
    assertEquals(0, appendFuture1.get().getAppendResult().getOffset().getValue());
    writer.close();
  }
  */

  @Test
  void testAppendSuccessAndInternalErrorRetrySuccessExclusive() throws Exception {
    // Ensure we return an error from the fake server when a retry is in progress
    testBigQueryWrite.setReturnErrorDuringExclusiveStreamRetry(true);
    // Ensure messages will be in the inflight queue
    testBigQueryWrite.setVerifyOffset(true);
    StreamWriter writer = getTestStreamWriterExclusiveRetryEnabled();
    testBigQueryWrite.addResponse(createAppendResponse(0));
    testBigQueryWrite.addResponse(
        new DummyResponseSupplierWillFailThenSucceed(
            new FakeBigQueryWriteImpl.Response(createAppendResponse(1)),
            /* totalFailCount= */ MAX_RETRY_NUM_ATTEMPTS,
            com.google.rpc.Status.newBuilder().setCode(Code.INTERNAL.ordinal()).build()));
    testBigQueryWrite.addResponse(createAppendResponse(2));

    ApiFuture<AppendRowsResponse> appendFuture1 =
        writer.append(createProtoRows(new String[] {"A"}), 0);
    ApiFuture<AppendRowsResponse> appendFuture2 =
        writer.append(createProtoRows(new String[] {"B"}), 1);
    ApiFuture<AppendRowsResponse> appendFuture3 =
        writer.append(createProtoRows(new String[] {"C"}), 2);

    assertEquals(0, appendFuture1.get().getAppendResult().getOffset().getValue());
    assertEquals(1, appendFuture2.get().getAppendResult().getOffset().getValue());
    assertEquals(2, appendFuture3.get().getAppendResult().getOffset().getValue());

    writer.close();
  }

  @Test
  void testAppendSuccessAndInternalErrorRetryNoOffsetSuccessExclusive() throws Exception {
    StreamWriter writer = getTestStreamWriterExclusiveRetryEnabled();
    testBigQueryWrite.addResponse(createAppendResponse(0));
    testBigQueryWrite.addStatusException(
        com.google.rpc.Status.newBuilder().setCode(Code.INTERNAL.ordinal()).build());
    testBigQueryWrite.addResponse(createAppendResponse(1));

    ApiFuture<AppendRowsResponse> appendFuture1 =
        writer.append(createProtoRows(new String[] {"A"}));
    ApiFuture<AppendRowsResponse> appendFuture2 =
        writer.append(createProtoRows(new String[] {"B"}));

    assertEquals(0, appendFuture1.get().getAppendResult().getOffset().getValue());
    assertEquals(1, appendFuture2.get().getAppendResult().getOffset().getValue());

    writer.close();
  }

  @Test
  void testAppendSuccessAndQuotaErrorRetryNoOffsetSuccessExclusive() throws Exception {
    StreamWriter writer = getTestStreamWriterExclusiveRetryEnabled();
    testBigQueryWrite.addResponse(createAppendResponse(0));
    testBigQueryWrite.addStatusException(
        com.google.rpc.Status.newBuilder().setCode(Code.RESOURCE_EXHAUSTED.ordinal()).build());
    testBigQueryWrite.addResponse(createAppendResponse(1));

    ApiFuture<AppendRowsResponse> appendFuture1 =
        writer.append(createProtoRows(new String[] {"A"}));
    ApiFuture<AppendRowsResponse> appendFuture2 =
        writer.append(createProtoRows(new String[] {"B"}));

    assertEquals(0, appendFuture1.get().getAppendResult().getOffset().getValue());
    assertEquals(1, appendFuture2.get().getAppendResult().getOffset().getValue());

    writer.close();
  }

  @Test
  void testExclusiveAppendSuccessAndInternalErrorRetrySuccess() throws Exception {
    // Ensure we return an error from the fake server when a retry is in progress
    testBigQueryWrite.setReturnErrorDuringExclusiveStreamRetry(true);
    // Ensure messages will be in the inflight queue
    testBigQueryWrite.setVerifyOffset(true);
    // fakeBigQueryWrite.setResponseSleep(Duration.ofSeconds(3));
    StreamWriter writer = getTestStreamWriterExclusiveRetryEnabled();
    long appendCount = 20;
    for (long i = 0; i < appendCount; i++) {
      // Add a retriable error every 3 messages
      if (i % 3 == 0) {
        testBigQueryWrite.addResponse(
            new DummyResponseSupplierWillFailThenSucceed(
                new FakeBigQueryWriteImpl.Response(createAppendResponse(i)),
                /* totalFailCount= */ MAX_RETRY_NUM_ATTEMPTS,
                com.google.rpc.Status.newBuilder().setCode(Code.INTERNAL.ordinal()).build()));
      } else {
        testBigQueryWrite.addResponse(createAppendResponse(i));
      }
    }

    List<ApiFuture<AppendRowsResponse>> futures = new ArrayList<>();
    for (long i = 0; i < appendCount; i++) {
      futures.add(writer.append(createProtoRows(new String[] {String.valueOf(i)}), i));
    }

    for (int i = 0; i < appendCount; i++) {
      assertThat(futures.get(i).get().getAppendResult().getOffset().getValue()).isEqualTo((long) i);
    }
  }

  @Test
  void testExclusiveAppendSuccessAndQuotaErrorRetrySuccess() throws Exception {
    // Ensure we return an error from the fake server when a retry is in progress
    testBigQueryWrite.setReturnErrorDuringExclusiveStreamRetry(true);
    // Ensure messages will be in the inflight queue
    testBigQueryWrite.setVerifyOffset(true);
    // fakeBigQueryWrite.setResponseSleep(Duration.ofSeconds(3));
    StreamWriter writer = getTestStreamWriterExclusiveRetryEnabled();
    long appendCount = 20;
    for (long i = 0; i < appendCount; i++) {
      // Add a retriable error every 3 messages
      if (i % 3 == 0) {
        testBigQueryWrite.addResponse(
            new DummyResponseSupplierWillFailThenSucceed(
                new FakeBigQueryWriteImpl.Response(createAppendResponse(i)),
                /* totalFailCount= */ MAX_RETRY_NUM_ATTEMPTS,
                com.google.rpc.Status.newBuilder()
                    .setCode(Code.RESOURCE_EXHAUSTED.ordinal())
                    .build()));
      } else {
        testBigQueryWrite.addResponse(createAppendResponse(i));
      }
    }

    List<ApiFuture<AppendRowsResponse>> futures = new ArrayList<>();
    for (long i = 0; i < appendCount; i++) {
      futures.add(writer.append(createProtoRows(new String[] {String.valueOf(i)}), i));
    }

    for (int i = 0; i < appendCount; i++) {
      assertThat(futures.get(i).get().getAppendResult().getOffset().getValue()).isEqualTo((long) i);
    }
  }

  @Test
  void testAppendSuccessAndQuotaErrorRetrySuccessExclusive() throws Exception {
    StreamWriter writer = getTestStreamWriterExclusiveRetryEnabled();
    testBigQueryWrite.addResponse(createAppendResponse(0));
    testBigQueryWrite.addResponse(
        new DummyResponseSupplierWillFailThenSucceed(
            new FakeBigQueryWriteImpl.Response(createAppendResponse(1)),
            /* totalFailCount= */ MAX_RETRY_NUM_ATTEMPTS,
            com.google.rpc.Status.newBuilder().setCode(Code.RESOURCE_EXHAUSTED.ordinal()).build()));

    ApiFuture<AppendRowsResponse> appendFuture1 =
        writer.append(createProtoRows(new String[] {"A"}), 0);
    ApiFuture<AppendRowsResponse> appendFuture2 =
        writer.append(createProtoRows(new String[] {"B"}), 1);

    assertEquals(0, appendFuture1.get().getAppendResult().getOffset().getValue());
    assertEquals(1, appendFuture2.get().getAppendResult().getOffset().getValue());

    writer.close();
  }

  @Test
  void testAppendSuccessWithArrowSerializedData() throws Exception {
    StreamWriter writer = getTestStreamWriterExclusiveRetryEnabledWithArrowSchema();
    testBigQueryWrite.addResponse(createAppendResponse(0));
    testBigQueryWrite.addResponse(createAppendResponse(1));

    ApiFuture<AppendRowsResponse> appendFuture1 =
        writer.append(createArrowRecordBatch(new String[] {"A"}), 0L);
    ApiFuture<AppendRowsResponse> appendFuture2 =
        writer.append(createArrowRecordBatch(new String[] {"B"}), 1L);

    assertEquals(0, appendFuture1.get().getAppendResult().getOffset().getValue());
    assertEquals(1, appendFuture2.get().getAppendResult().getOffset().getValue());

    writer.close();
  }

  @Test
  void testAppendSuccessWithUnserializedArrowRecordBatch() throws Exception {
    StreamWriter writer = getTestStreamWriterExclusiveRetryEnabledWithUnserialiedArrowSchema();
    testBigQueryWrite.addResponse(createAppendResponse(0));
    testBigQueryWrite.addResponse(createAppendResponse(1));

    ApiFuture<AppendRowsResponse> appendFuture1;
    ApiFuture<AppendRowsResponse> appendFuture2;

    try (VectorSchemaRoot vectorSchemaRoot1 = VectorSchemaRoot.create(ARROW_SCHEMA, allocator)) {
      VarCharVector fooVector1 = (VarCharVector) vectorSchemaRoot1.getVector("foo");
      fooVector1.allocateNew(1);
      fooVector1.set(0, "A".getBytes(UTF_8));
      vectorSchemaRoot1.setRowCount(1);
      VectorUnloader vectorUnloader1 = new VectorUnloader(vectorSchemaRoot1);
      try (ArrowRecordBatch recordBatch1 = vectorUnloader1.getRecordBatch()) {
        appendFuture1 = writer.append(recordBatch1, 0L);
      }
    }

    try (VectorSchemaRoot vectorSchemaRoot2 = VectorSchemaRoot.create(ARROW_SCHEMA, allocator)) {
      VarCharVector fooVector2 = (VarCharVector) vectorSchemaRoot2.getVector("foo");
      fooVector2.allocateNew(1);
      fooVector2.set(0, "B".getBytes(UTF_8));
      vectorSchemaRoot2.setRowCount(1);
      VectorUnloader vectorUnloader2 = new VectorUnloader(vectorSchemaRoot2);
      try (ArrowRecordBatch recordBatch2 = vectorUnloader2.getRecordBatch()) {
        appendFuture2 = writer.append(recordBatch2, 1L);
      }
    }

    assertEquals(0, appendFuture1.get().getAppendResult().getOffset().getValue());
    assertEquals(1, appendFuture2.get().getAppendResult().getOffset().getValue());

    writer.close();
  }

  @Test
  void testAppendSuccessAndInternalErrorMaxRetryNumAttempts() throws Exception {
    StreamWriter writer = getTestStreamWriterRetryEnabled();
    testBigQueryWrite.addResponse(createAppendResponse(0));
    testBigQueryWrite.addStatusException(
        com.google.rpc.Status.newBuilder().setCode(Code.INTERNAL.ordinal()).build());
    testBigQueryWrite.addStatusException(
        com.google.rpc.Status.newBuilder().setCode(Code.INTERNAL.ordinal()).build());
    testBigQueryWrite.addStatusException(
        com.google.rpc.Status.newBuilder().setCode(Code.INTERNAL.ordinal()).build());
    testBigQueryWrite.addStatusException(
        com.google.rpc.Status.newBuilder().setCode(Code.INTERNAL.ordinal()).build());
    testBigQueryWrite.addResponse(createAppendResponse(1));

    ApiFuture<AppendRowsResponse> appendFuture1 =
        writer.append(createProtoRows(new String[] {"A"}));
    ApiFuture<AppendRowsResponse> appendFuture2 =
        writer.append(createProtoRows(new String[] {"B"}));

    assertEquals(0, appendFuture1.get().getAppendResult().getOffset().getValue());
    ExecutionException ex =
        assertThrows(
            ExecutionException.class,
            () -> {
              appendFuture2.get();
            });
    assertEquals(
        Status.Code.INTERNAL, ((StatusRuntimeException) ex.getCause()).getStatus().getCode());
  }

  @Test
  void testAppendSuccessAndQuotaErrorMaxRetryNumAttempts() throws Exception {
    StreamWriter writer = getTestStreamWriterRetryEnabled();
    testBigQueryWrite.addResponse(createAppendResponse(0));
    testBigQueryWrite.addStatusException(
        com.google.rpc.Status.newBuilder().setCode(Code.RESOURCE_EXHAUSTED.ordinal()).build());
    testBigQueryWrite.addStatusException(
        com.google.rpc.Status.newBuilder().setCode(Code.RESOURCE_EXHAUSTED.ordinal()).build());
    testBigQueryWrite.addStatusException(
        com.google.rpc.Status.newBuilder().setCode(Code.RESOURCE_EXHAUSTED.ordinal()).build());
    testBigQueryWrite.addStatusException(
        com.google.rpc.Status.newBuilder().setCode(Code.RESOURCE_EXHAUSTED.ordinal()).build());
    testBigQueryWrite.addResponse(createAppendResponse(1));

    ApiFuture<AppendRowsResponse> appendFuture1 =
        writer.append(createProtoRows(new String[] {"A"}));
    ApiFuture<AppendRowsResponse> appendFuture2 =
        writer.append(createProtoRows(new String[] {"B"}));

    assertEquals(0, appendFuture1.get().getAppendResult().getOffset().getValue());
    ExecutionException ex =
        assertThrows(
            ExecutionException.class,
            () -> {
              appendFuture2.get();
            });
    assertEquals(
        Status.Code.RESOURCE_EXHAUSTED,
        ((StatusRuntimeException) ex.getCause()).getStatus().getCode());
  }

  @Test
  void testExclusiveAppendSuccessAndInternalErrorRetryMaxRetry() throws Exception {
    testBigQueryWrite.setReturnErrorDuringExclusiveStreamRetry(true);
    // Ensure messages will be in the inflight queue
    testBigQueryWrite.setResponseSleep(java.time.Duration.ofSeconds(1));
    StreamWriter writer = getTestStreamWriterExclusiveRetryEnabled();

    int appendCount = 10;
    for (long i = 0; i < appendCount - 1; i++) {
      testBigQueryWrite.addResponse(createAppendResponse(i));
    }

    testBigQueryWrite.addResponse(
        new DummyResponseSupplierWillFailThenSucceed(
            new FakeBigQueryWriteImpl.Response(createAppendResponse(appendCount)),
            /* totalFailCount= */ MAX_RETRY_NUM_ATTEMPTS + 1,
            com.google.rpc.Status.newBuilder().setCode(Code.INTERNAL.ordinal()).build()));

    List<ApiFuture<AppendRowsResponse>> futures = new ArrayList<>();
    for (long i = 0; i < appendCount; i++) {
      futures.add(writer.append(createProtoRows(new String[] {String.valueOf(i)}), i));
    }

    for (int i = 0; i < appendCount - 1; i++) {
      assertThat(futures.get(i).get().getAppendResult().getOffset().getValue()).isEqualTo((long) i);
    }
    ExecutionException ex =
        assertThrows(
            ExecutionException.class,
            () -> {
              futures.get(appendCount - 1).get();
            });
    assertEquals(
        Status.Code.INTERNAL, ((StatusRuntimeException) ex.getCause()).getStatus().getCode());
  }

  @Test
  void testExclusiveAppendSuccessAndQuotaErrorRetryMaxRetry() throws Exception {
    testBigQueryWrite.setReturnErrorDuringExclusiveStreamRetry(true);
    // Ensure messages will be in the inflight queue
    testBigQueryWrite.setResponseSleep(java.time.Duration.ofSeconds(1));
    StreamWriter writer = getTestStreamWriterExclusiveRetryEnabled();

    int appendCount = 10;
    for (long i = 0; i < appendCount - 1; i++) {
      testBigQueryWrite.addResponse(createAppendResponse(i));
    }

    testBigQueryWrite.addResponse(
        new DummyResponseSupplierWillFailThenSucceed(
            new FakeBigQueryWriteImpl.Response(createAppendResponse(appendCount)),
            /* totalFailCount= */ MAX_RETRY_NUM_ATTEMPTS + 1,
            com.google.rpc.Status.newBuilder().setCode(Code.RESOURCE_EXHAUSTED.ordinal()).build()));

    List<ApiFuture<AppendRowsResponse>> futures = new ArrayList<>();
    for (long i = 0; i < appendCount; i++) {
      futures.add(writer.append(createProtoRows(new String[] {String.valueOf(i)}), i));
    }

    for (int i = 0; i < appendCount - 1; i++) {
      assertThat(futures.get(i).get().getAppendResult().getOffset().getValue()).isEqualTo((long) i);
    }
    ExecutionException ex =
        assertThrows(
            ExecutionException.class,
            () -> {
              futures.get(appendCount - 1).get();
            });
    assertEquals(
        Status.Code.RESOURCE_EXHAUSTED,
        ((StatusRuntimeException) ex.getCause()).getStatus().getCode());
  }

  @Test
  void testExclusiveAppendQuotaErrorRetryExponentialBackoff() throws Exception {
    testBigQueryWrite.setReturnErrorDuringExclusiveStreamRetry(true);
    StreamWriter writer = getTestStreamWriterExclusiveRetryEnabled();

    testBigQueryWrite.addResponse(
        new DummyResponseSupplierWillFailThenSucceed(
            new FakeBigQueryWriteImpl.Response(createAppendResponse(0)),
            /* totalFailCount= */ MAX_RETRY_NUM_ATTEMPTS + 1,
            com.google.rpc.Status.newBuilder().setCode(Code.RESOURCE_EXHAUSTED.ordinal()).build()));

    ApiFuture<AppendRowsResponse> future =
        writer.append(createProtoRows(new String[] {String.valueOf(0)}), 0);

    ExecutionException ex =
        assertThrows(
            ExecutionException.class,
            () -> {
              future.get();
            });
    assertEquals(
        Status.Code.RESOURCE_EXHAUSTED,
        ((StatusRuntimeException) ex.getCause()).getStatus().getCode());

    ArrayList<Instant> instants = testBigQueryWrite.getLatestRequestReceivedInstants();
    Instant previousInstant = instants.get(0);
    // Include initial attempt
    assertEquals(instants.size(), MAX_RETRY_NUM_ATTEMPTS + 1);
    double minExpectedDelay = INITIAL_RETRY_MILLIS * 0.95;
    for (int i = 1; i < instants.size(); i++) {
      Instant currentInstant = instants.get(i);
      double differenceInMillis =
          java.time.Duration.between(previousInstant, currentInstant).toMillis();
      assertThat(differenceInMillis).isAtLeast((double) INITIAL_RETRY_MILLIS);
      assertThat(differenceInMillis).isGreaterThan(minExpectedDelay);
      minExpectedDelay = minExpectedDelay * RETRY_MULTIPLIER;
      previousInstant = currentInstant;
    }
  }

  @Test
  void testAppendInternalErrorRetryExponentialBackoff() throws Exception {
    StreamWriter writer = getTestStreamWriterRetryEnabled();

    testBigQueryWrite.addResponse(
        new DummyResponseSupplierWillFailThenSucceed(
            new FakeBigQueryWriteImpl.Response(createAppendResponse(0)),
            /* totalFailCount= */ MAX_RETRY_NUM_ATTEMPTS + 1,
            com.google.rpc.Status.newBuilder().setCode(Code.INTERNAL.ordinal()).build()));

    ApiFuture<AppendRowsResponse> future =
        writer.append(createProtoRows(new String[] {String.valueOf(0)}), 0);

    ExecutionException ex =
        assertThrows(
            ExecutionException.class,
            () -> {
              future.get();
            });
    assertEquals(
        Status.Code.INTERNAL, ((StatusRuntimeException) ex.getCause()).getStatus().getCode());

    ArrayList<Instant> instants = testBigQueryWrite.getLatestRequestReceivedInstants();
    Instant previousInstant = instants.get(0);
    // Include initial attempt
    assertEquals(instants.size(), MAX_RETRY_NUM_ATTEMPTS + 1);
    double minExpectedDelay = INITIAL_RETRY_MILLIS * 0.95;
    for (int i = 1; i < instants.size(); i++) {
      Instant currentInstant = instants.get(i);
      double differenceInMillis =
          java.time.Duration.between(previousInstant, currentInstant).toMillis();
      assertThat(differenceInMillis).isAtLeast((double) INITIAL_RETRY_MILLIS);
      assertThat(differenceInMillis).isGreaterThan(minExpectedDelay);
      minExpectedDelay = minExpectedDelay * RETRY_MULTIPLIER;
      previousInstant = currentInstant;
    }
  }

  @Test
  void testAppendSuccessAndNonRetryableError() throws Exception {
    StreamWriter writer = getTestStreamWriterRetryEnabled();
    testBigQueryWrite.addResponse(createAppendResponse(0));
    testBigQueryWrite.addStatusException(
        com.google.rpc.Status.newBuilder().setCode(Code.INVALID_ARGUMENT.ordinal()).build());
    testBigQueryWrite.addResponse(createAppendResponse(1));

    ApiFuture<AppendRowsResponse> appendFuture1 =
        writer.append(createProtoRows(new String[] {"A"}));
    ApiFuture<AppendRowsResponse> appendFuture2 =
        writer.append(createProtoRows(new String[] {"B"}));

    assertEquals(0, appendFuture1.get().getAppendResult().getOffset().getValue());
    ExecutionException ex =
        assertThrows(
            ExecutionException.class,
            () -> {
              appendFuture2.get();
            });
    assertEquals(
        Status.Code.INVALID_ARGUMENT,
        ((StatusRuntimeException) ex.getCause()).getStatus().getCode());
  }

  @Test
  void testExclusiveAppendSuccessAndNonRetryableError() throws Exception {
    StreamWriter writer = getTestStreamWriterExclusiveRetryEnabled();
    testBigQueryWrite.addResponse(createAppendResponse(0));
    testBigQueryWrite.addStatusException(
        com.google.rpc.Status.newBuilder().setCode(Code.INVALID_ARGUMENT.ordinal()).build());
    testBigQueryWrite.addResponse(createAppendResponse(1));

    ApiFuture<AppendRowsResponse> appendFuture1 =
        writer.append(createProtoRows(new String[] {"A"}), 0);
    ApiFuture<AppendRowsResponse> appendFuture2 =
        writer.append(createProtoRows(new String[] {"B"}), 1);

    assertEquals(0, appendFuture1.get().getAppendResult().getOffset().getValue());
    ExecutionException ex =
        assertThrows(
            ExecutionException.class,
            () -> {
              appendFuture2.get();
            });
    assertEquals(
        Status.Code.INVALID_ARGUMENT,
        ((StatusRuntimeException) ex.getCause()).getStatus().getCode());
  }

  @Test
  void testGetDefaultStreamName() {
    TableName tableName = TableName.of("projectId", "datasetId", "tableId");

    String actualDefaultName = StreamWriter.getDefaultStreamName(tableName);

    assertEquals(
        "projects/projectId/datasets/datasetId/tables/tableId/_default", actualDefaultName);
  }

  @Test
  void testLocationCacheIsHit() throws Exception {
    WriteStream expectedResponse =
        WriteStream.newBuilder()
            .setName(WriteStreamName.of("[PROJECT]", "[DATASET]", "[TABLE]", "[STREAM]").toString())
            .setCreateTime(Timestamp.newBuilder().build())
            .setCommitTime(Timestamp.newBuilder().build())
            .setTableSchema(TableSchema.newBuilder().build())
            .setLocation("oklahoma")
            .build();
    testBigQueryWrite.addResponse(expectedResponse);

    // first stream will result in call to getWriteStream for location lookup
    StreamWriter writer1 =
        StreamWriter.newBuilder(TEST_STREAM_1, client)
            .setWriterSchema(createProtoSchema())
            .setEnableConnectionPool(true)
            .build();

    // second stream will hit the location cache
    StreamWriter writer2 =
        StreamWriter.newBuilder(TEST_STREAM_1, client)
            .setWriterSchema(createProtoSchema())
            .setEnableConnectionPool(true)
            .build();
    assertEquals(1, testBigQueryWrite.getWriteStreamRequests().size());
  }

  @Test
  void testLocationCacheExpires() throws Exception {
    // force cache to expire in 1000 millis
    StreamWriter.recreateProjectLocationCache(1000);
    WriteStream expectedResponse =
        WriteStream.newBuilder()
            .setName(WriteStreamName.of("[PROJECT]", "[DATASET]", "[TABLE]", "[STREAM]").toString())
            .setCreateTime(Timestamp.newBuilder().build())
            .setCommitTime(Timestamp.newBuilder().build())
            .setTableSchema(TableSchema.newBuilder().build())
            .setLocation("oklahoma")
            .build();
    testBigQueryWrite.addResponse(expectedResponse);
    testBigQueryWrite.addResponse(expectedResponse);

    // first stream will result in call to getWriteStream for location lookup
    StreamWriter writer1 =
        StreamWriter.newBuilder(TEST_STREAM_1, client)
            .setWriterSchema(createProtoSchema())
            .setEnableConnectionPool(true)
            .build();

    // force cache to expire
    TimeUnit.SECONDS.sleep(2);

    // second stream will result in call to getWriteStream for location lookup
    StreamWriter writer2 =
        StreamWriter.newBuilder(TEST_STREAM_1, client)
            .setWriterSchema(createProtoSchema())
            .setEnableConnectionPool(true)
            .build();
    assertEquals(2, testBigQueryWrite.getWriteStreamRequests().size());
  }

  @Test
  void testGetBigQueryWriteSettingsResolvesUniverseDomainEndpoint() throws Exception {
    StreamWriter.Builder builder =
        StreamWriter.newBuilder(TEST_STREAM_1)
            .setCredentialsProvider(NoCredentialsProvider.create())
            .setUniverseDomain("custom.example.com");

    BigQueryWriteSettings settings = StreamWriter.getBigQueryWriteSettings(builder);

    assertEquals("custom.example.com", settings.getUniverseDomain());
    assertEquals("bigquerystorage.custom.example.com:443", settings.getEndpoint());
  }

  @Test
  void testGetBigQueryWriteSettingsRespectsExplicitEndpoint() throws Exception {
    StreamWriter.Builder builder =
        StreamWriter.newBuilder(TEST_STREAM_1)
            .setCredentialsProvider(NoCredentialsProvider.create())
            .setEndpoint("custom-endpoint.example.com:443");

    BigQueryWriteSettings settings = StreamWriter.getBigQueryWriteSettings(builder);

    assertEquals("custom-endpoint.example.com:443", settings.getEndpoint());
  }

  @Test
  void testConnectionPoolKeyDistinguishesEndpointAndUniverseDomain() {
    StreamWriter.ConnectionPoolKey defaultKey =
        StreamWriter.ConnectionPoolKey.create(
            "us", null, "bigquerystorage.googleapis.com:443", "googleapis.com");
    StreamWriter.ConnectionPoolKey customUniverseKey =
        StreamWriter.ConnectionPoolKey.create(
            "us", null, "bigquerystorage.custom.example.com:443", "custom.example.com");
    StreamWriter.ConnectionPoolKey customEndpointKey =
        StreamWriter.ConnectionPoolKey.create(
            "us", null, "custom.example.com:443", "googleapis.com");

    assertNotEquals(defaultKey, customUniverseKey);
    assertNotEquals(defaultKey, customEndpointKey);
    assertNotEquals(customUniverseKey, customEndpointKey);
  }

  @Test
  void testGetBigQueryWriteSettingsThrowsOnMismatchedClientUniverseDomain() throws Exception {
    BigQueryWriteSettings clientSettings =
        BigQueryWriteSettings.newBuilder()
            .setCredentialsProvider(NoCredentialsProvider.create())
            .setUniverseDomain("googleapis.com")
            .build();
    try (BigQueryWriteClient writeClient = BigQueryWriteClient.create(clientSettings)) {
      StreamWriter.Builder builder =
          StreamWriter.newBuilder(TEST_STREAM_1, writeClient)
              .setUniverseDomain("custom.example.com");

      IllegalArgumentException ex =
          assertThrows(
              IllegalArgumentException.class, () -> StreamWriter.getBigQueryWriteSettings(builder));
      assertTrue(ex.getMessage().contains("custom.example.com"));
      assertTrue(ex.getMessage().contains("googleapis.com"));
    }
  }

  @Test
  void testGetBigQueryWriteSettingsAllowsMatchingClientUniverseDomain() throws Exception {
    BigQueryWriteSettings clientSettings =
        BigQueryWriteSettings.newBuilder()
            .setCredentialsProvider(NoCredentialsProvider.create())
            .setUniverseDomain("custom.example.com")
            .build();
    try (BigQueryWriteClient writeClient = BigQueryWriteClient.create(clientSettings)) {
      StreamWriter.Builder builder =
          StreamWriter.newBuilder(TEST_STREAM_1, writeClient)
              .setUniverseDomain("custom.example.com");

      BigQueryWriteSettings settings = StreamWriter.getBigQueryWriteSettings(builder);
      assertEquals("custom.example.com", settings.getUniverseDomain());
    }
  }

  @Test
  void testLocationLookupFailure_shutsDownLookupClient() {
    try (LocationLookupFixture fixture = new LocationLookupFixture()) {
      fixture.enqueueError(Status.NOT_FOUND.withDescription("no such table"));
      String streamName = "projects/p/datasets/d_lookup_failure/tables/t/_default";

      UncheckedExecutionException ex =
          assertThrows(
              UncheckedExecutionException.class,
              () -> fixture.newPooledBuilder(streamName).build());
      assertTrue(ex.getCause() instanceof NotFoundException);
      fixture.assertLookupClientsTerminated(1);
    }
  }

  @Test
  void testLocationLookupEmptyLocation_throwsAndShutsDownLookupClient() {
    try (LocationLookupFixture fixture = new LocationLookupFixture()) {
      String streamName = "projects/p/datasets/d_lookup_empty_shutdown/tables/t/_default";
      fixture.enqueueLocation(streamName, "");

      IllegalStateException ex =
          assertThrows(
              IllegalStateException.class, () -> fixture.newPooledBuilder(streamName).build());
      assertTrue(ex.getMessage().contains("The location is empty"));
      fixture.assertLookupClientsTerminated(1);
    }
  }

  @Test
  void testLocationLookupEmptyLocation_isNotCached() throws Exception {
    try (LocationLookupFixture fixture = new LocationLookupFixture()) {
      String streamName = "projects/p/datasets/d_lookup_empty_not_cached/tables/t/_default";
      fixture.enqueueLocation(streamName, "");
      fixture.enqueueLocation(streamName, "US");

      assertThrows(IllegalStateException.class, () -> fixture.newPooledBuilder(streamName).build());
      try (StreamWriter writer = fixture.newPooledBuilder(streamName).build()) {
        assertEquals("US", writer.getLocation());
      }
      assertEquals(2, fixture.mockService.getRequests().size());
      fixture.assertLookupClientsTerminated(2);
    }
  }

  @Test
  void testLocationLookupFailure_doesNotShutDownExternalClient() throws Exception {
    try (LocationLookupFixture fixture = new LocationLookupFixture();
        BigQueryWriteClient externalClient =
            BigQueryWriteClient.create(
                BigQueryWriteSettings.newBuilder()
                    .setCredentialsProvider(NoCredentialsProvider.create())
                    .setTransportChannelProvider(fixture.localHelper.createChannelProvider())
                    .build())) {
      fixture.enqueueError(Status.NOT_FOUND.withDescription("no such table"));
      String streamName = "projects/p/datasets/d_lookup_external_client/tables/t/_default";

      UncheckedExecutionException ex =
          assertThrows(
              UncheckedExecutionException.class,
              () ->
                  StreamWriter.newBuilder(streamName, externalClient)
                      .setWriterSchema(createProtoSchema())
                      .setEnableConnectionPool(true)
                      .build());
      assertTrue(ex.getCause() instanceof NotFoundException);
      assertFalse(externalClient.isShutdown());
      externalClient.close();
      assertTrue(externalClient.awaitTermination(10, TimeUnit.SECONDS));
    }
  }

  @Test
  void testExplicitLocation_skipsLookupClientCreation() throws Exception {
    try (LocationLookupFixture fixture = new LocationLookupFixture()) {
      String streamName = "projects/p/datasets/d_explicit_location/tables/t/_default";

      try (StreamWriter writer = fixture.newPooledBuilder(streamName).setLocation("US").build()) {
        assertEquals("US", writer.getLocation());
      }
      fixture.assertNoLookupClientCreated();
    }
  }

  @Test
  void testCachedLocation_skipsLookupClientCreation() throws Exception {
    try (LocationLookupFixture fixture = new LocationLookupFixture()) {
      String streamName = "projects/p/datasets/d_cached_location/tables/t/_default";
      fixture.enqueueLocation(streamName, "US");

      try (StreamWriter firstWriter = fixture.newPooledBuilder(streamName).build();
          StreamWriter cachedWriter = fixture.newPooledBuilder(streamName).build()) {
        assertEquals("US", firstWriter.getLocation());
        assertEquals("US", cachedWriter.getLocation());
      }
      assertEquals(1, fixture.mockService.getRequests().size());
      fixture.assertLookupClientsTerminated(1);
    }
  }

  @Test
  void testConnectionPoolValidationFailure_doesNotCreateLookupClient() throws Exception {
    try (LocationLookupFixture fixture = new LocationLookupFixture()) {
      String streamName = "projects/p/datasets/d_pool_validation_mismatch/tables/t/_default";
      fixture.enqueueLocation(streamName, "US");

      try (StreamWriter firstWriter =
          fixture
              .newPooledBuilder(streamName)
              .setLimitExceededBehavior(FlowController.LimitExceededBehavior.Block)
              .build()) {
        assertThrows(
            IllegalArgumentException.class,
            () ->
                fixture
                    .newPooledBuilder(streamName)
                    .setLimitExceededBehavior(FlowController.LimitExceededBehavior.ThrowException)
                    .build());
      }
      fixture.assertLookupClientsTerminated(1);
    }
  }

  @Test
  void testConnectionPoolValidationFailureOnCacheMiss_shutsDownLookupClient() throws Exception {
    try (LocationLookupFixture fixture = new LocationLookupFixture()) {
      String existingStream = "projects/p/datasets/d_pool_existing/tables/t/_default";
      String coldStream = "projects/p/datasets/d_pool_validation_miss/tables/t/_default";
      fixture.enqueueLocation(coldStream, "US");

      try (StreamWriter firstWriter =
          fixture
              .newPooledBuilder(existingStream)
              .setLocation("US")
              .setLimitExceededBehavior(FlowController.LimitExceededBehavior.Block)
              .build()) {
        assertThrows(
            IllegalArgumentException.class,
            () ->
                fixture
                    .newPooledBuilder(coldStream)
                    .setLimitExceededBehavior(FlowController.LimitExceededBehavior.ThrowException)
                    .build());
      }
      fixture.assertLookupClientsTerminated(1);
    }
  }

  @Test
  void testLocationLookupClientInitFailure_propagatesIOExceptionAndShutsDownExecutor() {
    try (LocationLookupFixture fixture = new LocationLookupFixture()) {
      fixture.getChannelThrowable = new IOException("channel init failed");
      String streamName = "projects/p/datasets/d_lookup_io_error/tables/t/_default";

      IOException ex =
          assertThrows(IOException.class, () -> fixture.newPooledBuilder(streamName).build());
      assertEquals("channel init failed", ex.getMessage());
      assertEquals(0, fixture.channels.size());
      fixture.assertExecutorsTerminated(1);
    }
  }

  @Test
  void testLocationLookupCredentialsInitFailure_propagatesIOExceptionAndShutsDownExecutor() {
    try (LocationLookupFixture fixture = new LocationLookupFixture()) {
      String streamName = "projects/p/datasets/d_lookup_creds_error/tables/t/_default";
      CredentialsProvider failingCredentialsProvider =
          () -> {
            throw new IOException("credentials failed");
          };

      IOException ex =
          assertThrows(
              IOException.class,
              () ->
                  fixture
                      .newPooledBuilder(streamName)
                      .setCredentialsProvider(failingCredentialsProvider)
                      .build());
      assertEquals("credentials failed", ex.getMessage());
      assertEquals(0, fixture.channels.size());
      fixture.assertExecutorsTerminated(1);
    }
  }

  @Test
  void testLocationLookupError_unwrapsExecutionErrorAndShutsDownExecutor() {
    try (LocationLookupFixture fixture = new LocationLookupFixture()) {
      fixture.getChannelThrowable = new AssertionError("boom");
      String streamName = "projects/p/datasets/d_lookup_error/tables/t/_default";

      AssertionError err =
          assertThrows(AssertionError.class, () -> fixture.newPooledBuilder(streamName).build());
      assertEquals("boom", err.getMessage());
      assertEquals(0, fixture.channels.size());
      fixture.assertExecutorsTerminated(1);
    }
  }

  @Test
  void testLocationLookupNonAutoCloseExecutor_isNotShutDown() throws Exception {
    ScheduledExecutorService sharedExecutor = Executors.newSingleThreadScheduledExecutor();
    try (LocationLookupFixture fixture = new LocationLookupFixture()) {
      String streamName = "projects/p/datasets/d_lookup_shared_executor/tables/t/_default";
      fixture.enqueueError(Status.NOT_FOUND.withDescription("no such table"));
      fixture.enqueueLocation(streamName, "US");

      UncheckedExecutionException ex =
          assertThrows(
              UncheckedExecutionException.class,
              () ->
                  fixture
                      .newPooledBuilder(streamName)
                      .setExecutorProvider(FixedExecutorProvider.create(sharedExecutor))
                      .build());
      assertTrue(ex.getCause() instanceof NotFoundException);
      assertFalse(sharedExecutor.isShutdown());
      assertEquals(1, fixture.channels.size());
      assertTrue(fixture.channels.get(0).isShutdown());
      assertTrue(fixture.channels.get(0).isTerminated());

      try (StreamWriter writer =
          fixture
              .newPooledBuilder(streamName)
              .setExecutorProvider(FixedExecutorProvider.create(sharedExecutor))
              .build()) {
        assertEquals("US", writer.getLocation());
      }
      assertFalse(sharedExecutor.isShutdown());
      assertEquals(2, fixture.channels.size());
      assertTrue(fixture.channels.get(1).isShutdown());
      assertTrue(fixture.channels.get(1).isTerminated());
    } finally {
      sharedExecutor.shutdownNow();
      sharedExecutor.awaitTermination(5, TimeUnit.SECONDS);
    }
  }

  @Test
  void testLocationLookupFailure_teardownRuntimeExceptionDoesNotMaskLookupError() {
    try (LocationLookupFixture fixture = new LocationLookupFixture()) {
      fixture.enqueueError(Status.NOT_FOUND.withDescription("no such table"));
      fixture.channelShutdownException = new RuntimeException("channel shutdown failed");
      String streamName = "projects/p/datasets/d_lookup_teardown_error/tables/t/_default";

      UncheckedExecutionException ex =
          assertThrows(
              UncheckedExecutionException.class,
              () -> fixture.newPooledBuilder(streamName).build());
      assertTrue(ex.getCause() instanceof NotFoundException);
      assertEquals(1, fixture.channels.size());
      assertTrue(fixture.channels.get(0).isShutdown());
      assertTrue(fixture.channels.get(0).isTerminated());
      fixture.assertExecutorsTerminated(1);
    }
  }

  @Test
  void testLocationLookupTeardown_doesNotHoldCacheLockForConcurrentWriters() throws Exception {
    // Pause teardown on the loading thread and verify a second writer for the same dataset hits
    // the cache immediately instead of blocking until teardown completes.
    ExecutorService callerPool = Executors.newSingleThreadExecutor();
    CountDownLatch teardownEntered = new CountDownLatch(1);
    CountDownLatch releaseTeardown = new CountDownLatch(1);
    try (LocationLookupFixture fixture = new LocationLookupFixture()) {
      String stream1 = "projects/p/datasets/d_concurrent_teardown/tables/t1/_default";
      String stream2 = "projects/p/datasets/d_concurrent_teardown/tables/t2/_default";
      fixture.enqueueLocation(stream1, "US");
      fixture.onChannelAwaitTermination =
          () -> {
            teardownEntered.countDown();
            try {
              releaseTeardown.await(10, TimeUnit.SECONDS);
            } catch (InterruptedException e) {
              Thread.currentThread().interrupt();
            }
          };

      Future<StreamWriter> firstWriterFuture =
          callerPool.submit(() -> fixture.newPooledBuilder(stream1).build());
      try {
        assertTrue(teardownEntered.await(10, TimeUnit.SECONDS));
        try (StreamWriter secondWriter = fixture.newPooledBuilder(stream2).build()) {
          assertEquals("US", secondWriter.getLocation());
        }
        assertEquals(1, fixture.mockService.getRequests().size());
      } finally {
        releaseTeardown.countDown();
      }

      try (StreamWriter firstWriter = firstWriterFuture.get(10, TimeUnit.SECONDS)) {
        assertEquals("US", firstWriter.getLocation());
      }
      fixture.assertLookupClientsTerminated(1);
    } finally {
      releaseTeardown.countDown();
      callerPool.shutdownNow();
      callerPool.awaitTermination(5, TimeUnit.SECONDS);
    }
  }

  @Test
  void testCleanUp_resetsLocationCacheAndTtl() throws Exception {
    try (LocationLookupFixture fixture = new LocationLookupFixture()) {
      String streamName = "projects/p/datasets/d_cleanup_reset/tables/t/_default";
      StreamWriter.recreateProjectLocationCache(0);
      fixture.enqueueLocation(streamName, "US");
      fixture.enqueueLocation(streamName, "US");
      fixture.enqueueLocation(streamName, "EU");

      try (StreamWriter first = fixture.newPooledBuilder(streamName).build();
          StreamWriter second = fixture.newPooledBuilder(streamName).build()) {
        assertEquals("US", first.getLocation());
        assertEquals("US", second.getLocation());
      }
      assertEquals(2, fixture.mockService.getRequests().size());

      StreamWriter.cleanUp();

      try (StreamWriter afterCleanUp = fixture.newPooledBuilder(streamName).build();
          StreamWriter cachedAfterCleanUp = fixture.newPooledBuilder(streamName).build()) {
        assertEquals("EU", afterCleanUp.getLocation());
        assertEquals("EU", cachedAfterCleanUp.getLocation());
      }
      assertEquals(3, fixture.mockService.getRequests().size());
      fixture.assertLookupClientsTerminated(3);
    }
  }

  @Test
  void testLocationLookupSettings_usesSingleChannelSingleThreadAndDisablesWatchdog()
      throws Exception {
    StreamWriter.Builder defaultBuilder =
        StreamWriter.newBuilder(TEST_STREAM_1)
            .setCredentialsProvider(NoCredentialsProvider.create())
            .setUniverseDomain("custom.example.com");
    BigQueryWriteSettings streamingSettings = StreamWriter.getBigQueryWriteSettings(defaultBuilder);
    InstantiatingGrpcChannelProvider streamingProvider =
        (InstantiatingGrpcChannelProvider) streamingSettings.getTransportChannelProvider();

    BigQueryWriteSettings lookupSettings =
        StreamWriter.getLocationLookupSettings(streamingSettings, defaultBuilder);
    InstantiatingGrpcChannelProvider lookupProvider =
        (InstantiatingGrpcChannelProvider) lookupSettings.getTransportChannelProvider();
    InstantiatingExecutorProvider lookupExecutorProvider =
        (InstantiatingExecutorProvider) lookupSettings.getBackgroundExecutorProvider();
    assertEquals(ChannelPoolSettings.staticallySized(1), lookupProvider.getChannelPoolSettings());
    assertEquals(1, lookupExecutorProvider.getExecutorThreadCount());
    assertNull(lookupSettings.getWatchdogProvider());
    assertEquals("bigquerystorage.custom.example.com:443", lookupSettings.getEndpoint());
    assertEquals("custom.example.com", lookupSettings.getUniverseDomain());
    assertSame(streamingSettings.getCredentialsProvider(), lookupSettings.getCredentialsProvider());
    assertEquals(
        streamingProvider.getKeepAliveTimeDuration(), lookupProvider.getKeepAliveTimeDuration());
    assertEquals(
        streamingProvider.getKeepAliveTimeoutDuration(),
        lookupProvider.getKeepAliveTimeoutDuration());
    assertEquals(
        streamingProvider.getKeepAliveWithoutCalls(), lookupProvider.getKeepAliveWithoutCalls());

    StreamWriter.Builder explicitEndpointBuilder =
        StreamWriter.newBuilder(TEST_STREAM_1)
            .setCredentialsProvider(NoCredentialsProvider.create())
            .setEndpoint("custom-endpoint.example.com:443");
    BigQueryWriteSettings explicitEndpointSettings =
        StreamWriter.getBigQueryWriteSettings(explicitEndpointBuilder);
    BigQueryWriteSettings explicitEndpointLookupSettings =
        StreamWriter.getLocationLookupSettings(explicitEndpointSettings, explicitEndpointBuilder);
    assertEquals("custom-endpoint.example.com:443", explicitEndpointLookupSettings.getEndpoint());
  }

  @Test
  void testLocationLookupSettings_preservesCustomChannelAndExecutorProviders() throws Exception {
    // Exercise a custom InstantiatingGrpcChannelProvider separately from LocalChannelProvider so
    // the builder.channelProvider == null guard is tested independently of the instanceof check.
    InstantiatingGrpcChannelProvider customGrpcChannelProvider =
        BigQueryWriteSettings.defaultGrpcTransportProviderBuilder()
            .setChannelPoolSettings(ChannelPoolSettings.staticallySized(4))
            .build();
    ExecutorProvider customExecutorProvider =
        InstantiatingExecutorProvider.newBuilder().setExecutorThreadCount(2).build();
    StreamWriter.Builder customGrpcProviderBuilder =
        StreamWriter.newBuilder(TEST_STREAM_1)
            .setCredentialsProvider(NoCredentialsProvider.create())
            .setChannelProvider(customGrpcChannelProvider)
            .setExecutorProvider(customExecutorProvider);
    BigQueryWriteSettings customGrpcSettings =
        StreamWriter.getBigQueryWriteSettings(customGrpcProviderBuilder);

    BigQueryWriteSettings customGrpcLookupSettings =
        StreamWriter.getLocationLookupSettings(customGrpcSettings, customGrpcProviderBuilder);
    assertSame(customGrpcChannelProvider, customGrpcLookupSettings.getTransportChannelProvider());
    assertEquals(
        ChannelPoolSettings.staticallySized(4),
        ((InstantiatingGrpcChannelProvider) customGrpcLookupSettings.getTransportChannelProvider())
            .getChannelPoolSettings());
    assertSame(customExecutorProvider, customGrpcLookupSettings.getBackgroundExecutorProvider());
    assertNull(customGrpcLookupSettings.getWatchdogProvider());

    TransportChannelProvider localChannelProvider = serviceHelper.createChannelProvider();
    StreamWriter.Builder localProviderBuilder =
        StreamWriter.newBuilder(TEST_STREAM_1)
            .setCredentialsProvider(NoCredentialsProvider.create())
            .setChannelProvider(localChannelProvider);
    BigQueryWriteSettings localSettings =
        StreamWriter.getBigQueryWriteSettings(localProviderBuilder);

    BigQueryWriteSettings localLookupSettings =
        StreamWriter.getLocationLookupSettings(localSettings, localProviderBuilder);
    assertSame(localChannelProvider, localLookupSettings.getTransportChannelProvider());
    assertNull(localLookupSettings.getWatchdogProvider());
  }

  @Test
  void testShutdownBackgroundResource_timeoutFallsBackToShutdownNow() {
    FakeBackgroundResource resource = new FakeBackgroundResource();
    resource.awaitTerminationResult = false;

    StreamWriter.shutdownBackgroundResource(resource, TimeUnit.SECONDS.toNanos(1), "test resource");

    assertEquals(1, resource.shutdownCalls.get());
    assertEquals(1, resource.awaitTerminationCalls.get());
    assertEquals(1, resource.shutdownNowCalls.get());
  }

  @Test
  void testShutdownBackgroundResource_expiredBudgetCallsShutdownNowWithoutWaiting() {
    FakeBackgroundResource resource = new FakeBackgroundResource();

    StreamWriter.shutdownBackgroundResource(resource, 0L, "test resource");

    assertEquals(1, resource.shutdownCalls.get());
    assertEquals(0, resource.awaitTerminationCalls.get());
    assertEquals(1, resource.shutdownNowCalls.get());
  }

  @Test
  void testShutdownBackgroundResource_interruptedRestoresFlagAndCallsShutdownNow() {
    FakeBackgroundResource resource = new FakeBackgroundResource();
    resource.awaitTerminationInterrupted = true;

    try {
      StreamWriter.shutdownBackgroundResource(
          resource, TimeUnit.SECONDS.toNanos(1), "test resource");
      assertTrue(Thread.currentThread().isInterrupted());
    } finally {
      Thread.interrupted();
    }

    assertEquals(1, resource.shutdownCalls.get());
    assertEquals(1, resource.awaitTerminationCalls.get());
    assertEquals(1, resource.shutdownNowCalls.get());
  }

  @Test
  void testShutdownBackgroundResource_shutdownExceptionFallsBackToShutdownNowWithoutThrowing() {
    FakeBackgroundResource resource = new FakeBackgroundResource();
    resource.shutdownException = new RuntimeException("shutdown failed");

    StreamWriter.shutdownBackgroundResource(resource, TimeUnit.SECONDS.toNanos(1), "test resource");

    assertEquals(1, resource.shutdownCalls.get());
    assertEquals(0, resource.awaitTerminationCalls.get());
    assertEquals(1, resource.shutdownNowCalls.get());
  }

  @Test
  void testShutdownBackgroundResource_shutdownNowExceptionDoesNotThrow() {
    FakeBackgroundResource resource = new FakeBackgroundResource();
    resource.awaitTerminationResult = false;
    resource.shutdownNowException = new RuntimeException("shutdownNow failed");

    StreamWriter.shutdownBackgroundResource(resource, TimeUnit.SECONDS.toNanos(1), "test resource");

    assertEquals(1, resource.shutdownCalls.get());
    assertEquals(1, resource.awaitTerminationCalls.get());
    assertEquals(1, resource.shutdownNowCalls.get());
  }

  private static final class FakeBackgroundResource implements BackgroundResource {
    final AtomicInteger shutdownCalls = new AtomicInteger();
    final AtomicInteger shutdownNowCalls = new AtomicInteger();
    final AtomicInteger awaitTerminationCalls = new AtomicInteger();
    boolean awaitTerminationResult = true;
    boolean awaitTerminationInterrupted = false;
    RuntimeException shutdownException;
    RuntimeException shutdownNowException;

    @Override
    public void shutdown() {
      shutdownCalls.incrementAndGet();
      if (shutdownException != null) {
        throw shutdownException;
      }
    }

    @Override
    public boolean isShutdown() {
      return shutdownCalls.get() > 0 || shutdownNowCalls.get() > 0;
    }

    @Override
    public boolean isTerminated() {
      return isShutdown();
    }

    @Override
    public void shutdownNow() {
      shutdownNowCalls.incrementAndGet();
      if (shutdownNowException != null) {
        throw shutdownNowException;
      }
    }

    @Override
    public boolean awaitTermination(long duration, TimeUnit unit) throws InterruptedException {
      awaitTerminationCalls.incrementAndGet();
      if (awaitTerminationInterrupted) {
        throw new InterruptedException("interrupted");
      }
      return awaitTerminationResult;
    }

    @Override
    public void close() {
      shutdown();
    }
  }

  private final class LocationLookupFixture implements AutoCloseable {
    final MockBigQueryWrite mockService = new MockBigQueryWrite();
    final MockServiceHelper localHelper =
        new MockServiceHelper(UUID.randomUUID().toString(), Arrays.asList(mockService));
    final List<TransportChannel> channels = new CopyOnWriteArrayList<>();
    final List<ScheduledExecutorService> executors = new CopyOnWriteArrayList<>();
    final TransportChannelProvider channelProvider;
    Throwable getChannelThrowable;
    RuntimeException channelShutdownException;
    Runnable onChannelAwaitTermination;
    final ExecutorProvider executorProvider =
        new ExecutorProvider() {
          @Override
          public boolean shouldAutoClose() {
            return true;
          }

          @Override
          public ScheduledExecutorService getExecutor() {
            ScheduledExecutorService executor = Executors.newSingleThreadScheduledExecutor();
            executors.add(executor);
            return executor;
          }
        };

    LocationLookupFixture() {
      localHelper.start();
      channelProvider = wrapChannelProvider(localHelper.createChannelProvider());
    }

    // Wrap the delegate so chained with* copies keep recording every created TransportChannel.
    private TransportChannelProvider wrapChannelProvider(TransportChannelProvider delegate) {
      return (TransportChannelProvider)
          Proxy.newProxyInstance(
              TransportChannelProvider.class.getClassLoader(),
              new Class<?>[] {TransportChannelProvider.class},
              (proxy, method, args) -> {
                if ("getTransportChannel".equals(method.getName())) {
                  if (getChannelThrowable != null) {
                    throw getChannelThrowable;
                  }
                  TransportChannel rawChannel = delegate.getTransportChannel();
                  channels.add(rawChannel);
                  return wrapChannelIfNeeded(rawChannel);
                }
                try {
                  Object result = method.invoke(delegate, args);
                  return result instanceof TransportChannelProvider
                      ? wrapChannelProvider((TransportChannelProvider) result)
                      : result;
                } catch (InvocationTargetException e) {
                  throw e.getCause();
                }
              });
    }

    private TransportChannel wrapChannelIfNeeded(TransportChannel delegate) {
      if (channelShutdownException == null && onChannelAwaitTermination == null) {
        return delegate;
      }
      ManagedChannel managedChannel =
          (ManagedChannel) ((GrpcTransportChannel) delegate).getChannel();
      return GrpcTransportChannel.create(
          new ManagedChannel() {
            @Override
            public ManagedChannel shutdown() {
              if (channelShutdownException != null) {
                throw channelShutdownException;
              }
              return managedChannel.shutdown();
            }

            @Override
            public boolean isShutdown() {
              return managedChannel.isShutdown();
            }

            @Override
            public boolean isTerminated() {
              return managedChannel.isTerminated();
            }

            @Override
            public ManagedChannel shutdownNow() {
              return managedChannel.shutdownNow();
            }

            @Override
            public boolean awaitTermination(long timeout, TimeUnit unit)
                throws InterruptedException {
              if (onChannelAwaitTermination != null) {
                onChannelAwaitTermination.run();
              }
              return managedChannel.awaitTermination(timeout, unit);
            }

            @Override
            public <RequestT, ResponseT> ClientCall<RequestT, ResponseT> newCall(
                MethodDescriptor<RequestT, ResponseT> methodDescriptor, CallOptions callOptions) {
              return managedChannel.newCall(methodDescriptor, callOptions);
            }

            @Override
            public String authority() {
              return managedChannel.authority();
            }
          });
    }

    void enqueueLocation(String streamName, String location) {
      mockService.addResponse(
          WriteStream.newBuilder().setName(streamName).setLocation(location).build());
    }

    void enqueueError(Status status) {
      mockService.addException(status.asRuntimeException());
    }

    void assertNoLookupClientCreated() {
      assertEquals(0, channels.size());
      assertEquals(0, executors.size());
    }

    void assertExecutorsTerminated(int expectedCount) {
      assertEquals(expectedCount, executors.size());
      for (ScheduledExecutorService executor : executors) {
        assertTrue(executor.isShutdown());
        assertTrue(executor.isTerminated());
      }
    }

    void assertLookupClientsTerminated(int expectedCount) {
      assertEquals(expectedCount, channels.size());
      for (TransportChannel channel : channels) {
        assertTrue(channel.isShutdown());
        assertTrue(channel.isTerminated());
      }
      assertExecutorsTerminated(expectedCount);
    }

    StreamWriter.Builder newPooledBuilder(String streamName) {
      return StreamWriter.newBuilder(streamName)
          .setWriterSchema(createProtoSchema())
          .setEnableConnectionPool(true)
          .setCredentialsProvider(NoCredentialsProvider.create())
          .setChannelProvider(channelProvider)
          .setExecutorProvider(executorProvider);
    }

    @Override
    public void close() {
      for (TransportChannel channel : channels) {
        channel.shutdownNow();
      }
      for (ScheduledExecutorService executor : executors) {
        executor.shutdownNow();
      }
      for (TransportChannel channel : channels) {
        try {
          channel.awaitTermination(5, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
          Thread.currentThread().interrupt();
        }
      }
      for (ScheduledExecutorService executor : executors) {
        try {
          executor.awaitTermination(5, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
          Thread.currentThread().interrupt();
        }
      }
      localHelper.stop();
    }
  }
}

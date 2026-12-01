/*
 * Copyright 2026 Google LLC
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.google.cloud.executor.spanner;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import com.google.cloud.Timestamp;
import com.google.cloud.spanner.BatchClient;
import com.google.cloud.spanner.BatchReadOnlyTransaction;
import com.google.cloud.spanner.BatchTransactionId;
import com.google.cloud.spanner.ErrorCode;
import com.google.cloud.spanner.KeySet;
import com.google.cloud.spanner.Options;
import com.google.cloud.spanner.Partition;
import com.google.cloud.spanner.PartitionOptions;
import com.google.cloud.spanner.SpannerException;
import com.google.cloud.spanner.SpannerExceptionFactory;
import com.google.cloud.spanner.Statement;
import com.google.protobuf.ByteString;
import com.google.spanner.executor.v1.BatchPartition;
import com.google.spanner.executor.v1.ColumnMetadata;
import com.google.spanner.executor.v1.ExecutePartitionAction;
import com.google.spanner.executor.v1.GenerateDbPartitionsForQueryAction;
import com.google.spanner.executor.v1.GenerateDbPartitionsForReadAction;
import com.google.spanner.executor.v1.QueryAction;
import com.google.spanner.executor.v1.ReadAction;
import com.google.spanner.executor.v1.SpannerActionOutcome;
import com.google.spanner.executor.v1.SpannerAsyncActionResponse;
import com.google.spanner.executor.v1.StartBatchTransactionAction;
import com.google.spanner.executor.v1.TableMetadata;
import com.google.spanner.executor.v1.ValueList;
import com.google.spanner.v1.StructType;
import com.google.spanner.v1.Type;
import com.google.spanner.v1.TypeCode;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.lang.reflect.Proxy;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.JUnit4;

@RunWith(JUnit4.class)
public class CloudClientExecutorTest {

  private static final String SENTINEL_EXECUTE_MESSAGE = "sentinel-partition-executed";

  private static final class DeserializationCanary implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final AtomicBoolean EXECUTED = new AtomicBoolean(false);

    private void readObject(ObjectInputStream in) throws IOException, ClassNotFoundException {
      in.defaultReadObject();
      EXECUTED.set(true);
    }
  }

  private static final class RecordingResponseObserver
      implements StreamObserver<SpannerAsyncActionResponse> {
    private final List<SpannerAsyncActionResponse> responses = new ArrayList<>();

    @Override
    public void onNext(SpannerAsyncActionResponse value) {
      responses.add(value);
    }

    @Override
    public void onError(Throwable t) {}

    @Override
    public void onCompleted() {}

    SpannerActionOutcome lastOutcome() {
      assertFalse("Expected at least one response", responses.isEmpty());
      return responses.get(responses.size() - 1).getOutcome();
    }
  }

  private static final class FakeBatchHarness {
    private final AtomicReference<BatchTransactionId> configuredTxnId = new AtomicReference<>();
    private final AtomicReference<BatchTransactionId> receivedTxnId = new AtomicReference<>();
    private final AtomicReference<Partition> generatedPartition = new AtomicReference<>();
    private final AtomicReference<Partition> executedPartition = new AtomicReference<>();
    private final ByteString partitionToken = ByteString.copyFromUtf8("partition-token-1");

    final BatchReadOnlyTransaction batchTxn;
    final BatchClient batchClient;

    FakeBatchHarness() {
      this.batchTxn =
          (BatchReadOnlyTransaction)
              Proxy.newProxyInstance(
                  BatchReadOnlyTransaction.class.getClassLoader(),
                  new Class<?>[] {BatchReadOnlyTransaction.class},
                  (proxy, method, args) -> {
                    switch (method.getName()) {
                      case "getBatchTransactionId":
                        return configuredTxnId.get();
                      case "partitionRead":
                        {
                          @SuppressWarnings("unchecked")
                          Iterable<String> columns = (Iterable<String>) args[3];
                          Options.ReadOption[] options =
                              args.length > 4 && args[4] != null
                                  ? (Options.ReadOption[]) args[4]
                                  : new Options.ReadOption[0];
                          Partition p =
                              Partition.createReadPartition(
                                  partitionToken,
                                  (PartitionOptions) args[0],
                                  (String) args[1],
                                  null,
                                  (KeySet) args[2],
                                  columns,
                                  options);
                          generatedPartition.set(p);
                          return Collections.singletonList(p);
                        }
                      case "partitionReadUsingIndex":
                        {
                          @SuppressWarnings("unchecked")
                          Iterable<String> columns = (Iterable<String>) args[4];
                          Options.ReadOption[] options =
                              args.length > 5 && args[5] != null
                                  ? (Options.ReadOption[]) args[5]
                                  : new Options.ReadOption[0];
                          Partition p =
                              Partition.createReadPartition(
                                  partitionToken,
                                  (PartitionOptions) args[0],
                                  (String) args[1],
                                  (String) args[2],
                                  (KeySet) args[3],
                                  columns,
                                  options);
                          generatedPartition.set(p);
                          return Collections.singletonList(p);
                        }
                      case "partitionQuery":
                        {
                          Options.QueryOption[] options =
                              args.length > 2 && args[2] != null
                                  ? (Options.QueryOption[]) args[2]
                                  : new Options.QueryOption[0];
                          Partition p =
                              Partition.createQueryPartition(
                                  partitionToken,
                                  (PartitionOptions) args[0],
                                  (Statement) args[1],
                                  options);
                          generatedPartition.set(p);
                          return Collections.singletonList(p);
                        }
                      case "execute":
                        executedPartition.set((Partition) args[0]);
                        throw SpannerExceptionFactory.newSpannerException(
                            ErrorCode.ABORTED, SENTINEL_EXECUTE_MESSAGE);
                      default:
                        throw new UnsupportedOperationException(
                            "Unexpected BatchReadOnlyTransaction method: " + method.getName());
                    }
                  });

      this.batchClient =
          (BatchClient)
              Proxy.newProxyInstance(
                  BatchClient.class.getClassLoader(),
                  new Class<?>[] {BatchClient.class},
                  (proxy, method, args) -> {
                    if ("batchReadOnlyTransaction".equals(method.getName())) {
                      if (args[0] instanceof BatchTransactionId) {
                        receivedTxnId.set((BatchTransactionId) args[0]);
                      }
                      return batchTxn;
                    }
                    throw new UnsupportedOperationException(
                        "Unexpected BatchClient method: " + method.getName());
                  });
    }
  }

  private CloudClientExecutor executor;

  @Before
  public void setUp() {
    DeserializationCanary.EXECUTED.set(false);
    executor = new CloudClientExecutor(/* enableGrpcFaultInjector= */ false);
  }

  private static ByteString serializeJavaObject(Serializable obj) throws IOException {
    ByteArrayOutputStream baos = new ByteArrayOutputStream();
    try (ObjectOutputStream oos = new ObjectOutputStream(baos)) {
      oos.writeObject(obj);
    }
    return ByteString.copyFrom(baos.toByteArray());
  }

  private static GenerateDbPartitionsForReadAction sampleReadAction(boolean withIndex) {
    TableMetadata tableMetadata =
        TableMetadata.newBuilder()
            .setName("Users")
            .addColumn(
                ColumnMetadata.newBuilder()
                    .setName("Id")
                    .setType(Type.newBuilder().setCode(TypeCode.INT64).build())
                    .build())
            .addColumn(
                ColumnMetadata.newBuilder()
                    .setName("Name")
                    .setType(Type.newBuilder().setCode(TypeCode.STRING).build())
                    .build())
            .build();
    com.google.spanner.executor.v1.KeySet protoKeySet =
        com.google.spanner.executor.v1.KeySet.newBuilder()
            .addPoint(
                ValueList.newBuilder()
                    .addValue(
                        com.google.spanner.executor.v1.Value.newBuilder().setIntValue(42L).build())
                    .build())
            .addRange(
                com.google.spanner.executor.v1.KeyRange.newBuilder()
                    .setStart(
                        ValueList.newBuilder()
                            .addValue(
                                com.google.spanner.executor.v1.Value.newBuilder()
                                    .setIntValue(1L)
                                    .build())
                            .build())
                    .setLimit(
                        ValueList.newBuilder()
                            .addValue(
                                com.google.spanner.executor.v1.Value.newBuilder()
                                    .setIntValue(100L)
                                    .build())
                            .build())
                    .setType(com.google.spanner.executor.v1.KeyRange.Type.CLOSED_OPEN)
                    .build())
            .build();
    ReadAction.Builder readBuilder =
        ReadAction.newBuilder()
            .setTable("Users")
            .addColumn("Id")
            .addColumn("Name")
            .setKeys(protoKeySet);
    if (withIndex) {
      readBuilder.setIndex("UsersByName");
    }
    GenerateDbPartitionsForReadAction.Builder builder =
        GenerateDbPartitionsForReadAction.newBuilder()
            .setRead(readBuilder.build())
            .addTable(tableMetadata)
            .setDesiredBytesPerPartition(1024L);
    if (withIndex) {
      builder.setMaxPartitionCount(4L);
    }
    return builder.build();
  }

  private static GenerateDbPartitionsForQueryAction sampleQueryAction() {
    Type structType =
        Type.newBuilder()
            .setCode(TypeCode.STRUCT)
            .setStructType(
                StructType.newBuilder()
                    .addFields(
                        StructType.Field.newBuilder()
                            .setName("f1")
                            .setType(Type.newBuilder().setCode(TypeCode.STRING).build())
                            .build())
                    .build())
            .build();
    Type intArrayType =
        Type.newBuilder()
            .setCode(TypeCode.ARRAY)
            .setArrayElementType(Type.newBuilder().setCode(TypeCode.INT64).build())
            .build();

    QueryAction query =
        QueryAction.newBuilder()
            .setSql("SELECT * FROM Users WHERE id = @id AND name = @name")
            .addParams(
                QueryAction.Parameter.newBuilder()
                    .setName("id")
                    .setType(Type.newBuilder().setCode(TypeCode.INT64).build())
                    .setValue(
                        com.google.spanner.executor.v1.Value.newBuilder().setIntValue(7L).build())
                    .build())
            .addParams(
                QueryAction.Parameter.newBuilder()
                    .setName("name")
                    .setType(Type.newBuilder().setCode(TypeCode.STRING).build())
                    .setValue(
                        com.google.spanner.executor.v1.Value.newBuilder()
                            .setStringValue("alice")
                            .build())
                    .build())
            .addParams(
                QueryAction.Parameter.newBuilder()
                    .setName("meta")
                    .setType(structType)
                    .setValue(
                        com.google.spanner.executor.v1.Value.newBuilder()
                            .setStructValue(
                                ValueList.newBuilder()
                                    .addValue(
                                        com.google.spanner.executor.v1.Value.newBuilder()
                                            .setStringValue("tag")
                                            .build())
                                    .build())
                            .build())
                    .build())
            .addParams(
                QueryAction.Parameter.newBuilder()
                    .setName("ids")
                    .setType(intArrayType)
                    .setValue(
                        com.google.spanner.executor.v1.Value.newBuilder()
                            .setArrayValue(
                                ValueList.newBuilder()
                                    .addValue(
                                        com.google.spanner.executor.v1.Value.newBuilder()
                                            .setIntValue(1L)
                                            .build())
                                    .addValue(
                                        com.google.spanner.executor.v1.Value.newBuilder()
                                            .setIntValue(2L)
                                            .build())
                                    .build())
                            .build())
                    .build())
            .putSecureContext(
                "user",
                com.google.spanner.executor.v1.Value.newBuilder()
                    .setStringValue("principal-1")
                    .build())
            .putSecureContext(
                "empty_key",
                com.google.spanner.executor.v1.Value.newBuilder().setIsNull(true).build())
            .build();
    return GenerateDbPartitionsForQueryAction.newBuilder()
        .setQuery(query)
        .setDesiredBytesPerPartition(2048L)
        .build();
  }

  private static ByteString encodeRaw(RawWriter writer) throws IOException {
    ByteString.Output out = ByteString.newOutput();
    try (DataOutputStream dos = new DataOutputStream(out)) {
      writer.write(dos);
    }
    return out.toByteString();
  }

  @FunctionalInterface
  private interface RawWriter {
    void write(DataOutputStream dos) throws IOException;
  }

  private static void writePrefixed(DataOutputStream dos, byte[] bytes) throws IOException {
    dos.writeInt(bytes.length);
    dos.write(bytes);
  }

  private static void assertInvalidArgument(Runnable action) {
    SpannerException ex = assertThrows(SpannerException.class, action::run);
    assertEquals(ErrorCode.INVALID_ARGUMENT, ex.getErrorCode());
  }

  private static void assertInvalidArgumentContains(Runnable action, String expectedSubstring) {
    SpannerException ex = assertThrows(SpannerException.class, action::run);
    assertEquals(ErrorCode.INVALID_ARGUMENT, ex.getErrorCode());
    assertTrue(
        "Expected message containing '" + expectedSubstring + "', got: " + ex.getMessage(),
        ex.getMessage().contains(expectedSubstring));
  }

  @Test
  public void startBatchTxn_rejectsJavaSerializedPayloadWithoutExecutingReadObject()
      throws IOException {
    ByteString maliciousTid = serializeJavaObject(new DeserializationCanary());
    FakeBatchHarness harness = new FakeBatchHarness();
    RecordingResponseObserver observer = new RecordingResponseObserver();
    CloudClientExecutor.ExecutionFlowContext ctx = executor.new ExecutionFlowContext(observer);
    CloudExecutor.OutcomeSender sender = executor.new OutcomeSender(1, ctx);

    Status status =
        ctx.startBatchTxn(
            StartBatchTransactionAction.newBuilder().setTid(maliciousTid).build(),
            harness.batchClient,
            sender);

    assertEquals(Status.Code.OK, status.getCode());
    assertFalse(
        "Java ObjectInputStream.readObject must never execute on request bytes",
        DeserializationCanary.EXECUTED.get());
    assertEquals(
        Status.Code.INVALID_ARGUMENT.value(), observer.lastOutcome().getStatus().getCode());
  }

  @Test
  public void executeExecutePartition_rejectsJavaSerializedPayloadWithoutExecutingReadObject()
      throws IOException {
    FakeBatchHarness harness = new FakeBatchHarness();
    harness.configuredTxnId.set(
        BatchTransactionId.create(
            "projects/p/instances/i/databases/d/sessions/s1",
            ByteString.copyFromUtf8("txn-1"),
            Timestamp.ofTimeSecondsAndNanos(1000L, 500)));

    RecordingResponseObserver observer = new RecordingResponseObserver();
    CloudClientExecutor.ExecutionFlowContext ctx = executor.new ExecutionFlowContext(observer);
    CloudExecutor.OutcomeSender startSender = executor.new OutcomeSender(1, ctx);
    ctx.startBatchTxn(
        StartBatchTransactionAction.newBuilder()
            .setBatchTxnTime(com.google.protobuf.Timestamp.newBuilder().setSeconds(1000L).build())
            .build(),
        harness.batchClient,
        startSender);
    assertEquals(Status.Code.OK.value(), observer.lastOutcome().getStatus().getCode());

    ByteString maliciousPartition = serializeJavaObject(new DeserializationCanary());
    CloudExecutor.OutcomeSender execSender = executor.new OutcomeSender(2, ctx);
    executor.executeExecutePartition(
        /* useMultiplexedSession= */ false,
        ExecutePartitionAction.newBuilder()
            .setPartition(BatchPartition.newBuilder().setPartition(maliciousPartition).build())
            .build(),
        execSender,
        ctx);

    assertFalse(
        "Java ObjectInputStream.readObject must never execute on partition bytes",
        DeserializationCanary.EXECUTED.get());
    assertEquals(
        Status.Code.INVALID_ARGUMENT.value(), observer.lastOutcome().getStatus().getCode());
  }

  @Test
  public void batchTransactionId_roundTripThroughStartBatchTxn() {
    List<Timestamp> timestamps =
        Arrays.asList(Timestamp.ofTimeSecondsAndNanos(0L, 0), Timestamp.MAX_VALUE);

    for (Timestamp ts : timestamps) {
      FakeBatchHarness harness = new FakeBatchHarness();
      BatchTransactionId original =
          BatchTransactionId.create(
              "projects/p/instances/i/databases/d/sessions/s-rt",
              ByteString.copyFromUtf8("txn-rt"),
              ts);
      harness.configuredTxnId.set(original);

      RecordingResponseObserver observerA = new RecordingResponseObserver();
      CloudClientExecutor.ExecutionFlowContext ctxA = executor.new ExecutionFlowContext(observerA);
      ctxA.startBatchTxn(
          StartBatchTransactionAction.newBuilder().setBatchTxnTime(ts.toProto()).build(),
          harness.batchClient,
          executor.new OutcomeSender(1, ctxA));
      SpannerActionOutcome outcomeA = observerA.lastOutcome();
      assertEquals(Status.Code.OK.value(), outcomeA.getStatus().getCode());
      ByteString encodedTid = outcomeA.getBatchTxnId();
      assertFalse(encodedTid.isEmpty());

      RecordingResponseObserver observerB = new RecordingResponseObserver();
      CloudClientExecutor.ExecutionFlowContext ctxB = executor.new ExecutionFlowContext(observerB);
      ctxB.startBatchTxn(
          StartBatchTransactionAction.newBuilder().setTid(encodedTid).build(),
          harness.batchClient,
          executor.new OutcomeSender(2, ctxB));
      assertEquals(Status.Code.OK.value(), observerB.lastOutcome().getStatus().getCode());
      assertEquals(original, harness.receivedTxnId.get());
      assertEquals(original.getSessionId(), harness.receivedTxnId.get().getSessionId());
      assertEquals(original.getTransactionId(), harness.receivedTxnId.get().getTransactionId());
      assertEquals(original.getTimestamp(), harness.receivedTxnId.get().getTimestamp());
    }
  }

  @Test
  public void readPartition_roundTripOnFreshExecutionFlowContext() {
    for (boolean withIndex : new boolean[] {false, true}) {
      FakeBatchHarness harness = new FakeBatchHarness();
      BatchTransactionId txnId =
          BatchTransactionId.create(
              "projects/p/instances/i/databases/d/sessions/s-read",
              ByteString.copyFromUtf8("txn-read"),
              Timestamp.ofTimeSecondsAndNanos(1700000000L, 42));
      harness.configuredTxnId.set(txnId);

      // Worker A: start batch txn and generate read partitions.
      RecordingResponseObserver observerA = new RecordingResponseObserver();
      CloudClientExecutor.ExecutionFlowContext ctxA = executor.new ExecutionFlowContext(observerA);
      ctxA.startBatchTxn(
          StartBatchTransactionAction.newBuilder()
              .setBatchTxnTime(txnId.getTimestamp().toProto())
              .build(),
          harness.batchClient,
          executor.new OutcomeSender(1, ctxA));
      ByteString encodedTid = observerA.lastOutcome().getBatchTxnId();

      executor.executeGenerateDbPartitionsRead(
          sampleReadAction(withIndex), executor.new OutcomeSender(2, ctxA), ctxA);
      SpannerActionOutcome genOutcome = observerA.lastOutcome();
      assertEquals(Status.Code.OK.value(), genOutcome.getStatus().getCode());
      assertEquals(1, genOutcome.getDbPartitionCount());
      BatchPartition batchPartition = genOutcome.getDbPartition(0);

      // Worker B: fresh context opened only via tid (never ran Generate), then execute partition.
      RecordingResponseObserver observerB = new RecordingResponseObserver();
      CloudClientExecutor.ExecutionFlowContext ctxB = executor.new ExecutionFlowContext(observerB);
      ctxB.startBatchTxn(
          StartBatchTransactionAction.newBuilder().setTid(encodedTid).build(),
          harness.batchClient,
          executor.new OutcomeSender(3, ctxB));
      assertEquals(Status.Code.OK.value(), observerB.lastOutcome().getStatus().getCode());

      executor.executeExecutePartition(
          /* useMultiplexedSession= */ false,
          ExecutePartitionAction.newBuilder().setPartition(batchPartition).build(),
          executor.new OutcomeSender(4, ctxB),
          ctxB);

      assertEquals(Status.Code.ABORTED.value(), observerB.lastOutcome().getStatus().getCode());
      assertTrue(
          observerB.lastOutcome().getStatus().getMessage().contains(SENTINEL_EXECUTE_MESSAGE));
      assertNotNull(harness.executedPartition.get());
      assertEquals(harness.generatedPartition.get(), harness.executedPartition.get());
    }
  }

  @Test
  public void queryPartition_roundTripWithParamsAndSecureContext() {
    FakeBatchHarness harness = new FakeBatchHarness();
    BatchTransactionId txnId =
        BatchTransactionId.create(
            "projects/p/instances/i/databases/d/sessions/s-query",
            ByteString.copyFromUtf8("txn-query"),
            Timestamp.ofTimeSecondsAndNanos(1700000000L, 99));
    harness.configuredTxnId.set(txnId);

    // Worker A: start batch txn and generate query partitions.
    RecordingResponseObserver observerA = new RecordingResponseObserver();
    CloudClientExecutor.ExecutionFlowContext ctxA = executor.new ExecutionFlowContext(observerA);
    ctxA.startBatchTxn(
        StartBatchTransactionAction.newBuilder()
            .setBatchTxnTime(txnId.getTimestamp().toProto())
            .build(),
        harness.batchClient,
        executor.new OutcomeSender(1, ctxA));
    ByteString encodedTid = observerA.lastOutcome().getBatchTxnId();

    executor.executeGenerateDbPartitionsQuery(
        sampleQueryAction(), executor.new OutcomeSender(2, ctxA), ctxA);
    SpannerActionOutcome genOutcome = observerA.lastOutcome();
    assertEquals(Status.Code.OK.value(), genOutcome.getStatus().getCode());
    assertEquals(1, genOutcome.getDbPartitionCount());
    BatchPartition batchPartition = genOutcome.getDbPartition(0);

    // Worker B: fresh context opened via tid, then execute query partition.
    RecordingResponseObserver observerB = new RecordingResponseObserver();
    CloudClientExecutor.ExecutionFlowContext ctxB = executor.new ExecutionFlowContext(observerB);
    ctxB.startBatchTxn(
        StartBatchTransactionAction.newBuilder().setTid(encodedTid).build(),
        harness.batchClient,
        executor.new OutcomeSender(3, ctxB));
    assertEquals(Status.Code.OK.value(), observerB.lastOutcome().getStatus().getCode());

    executor.executeExecutePartition(
        /* useMultiplexedSession= */ false,
        ExecutePartitionAction.newBuilder().setPartition(batchPartition).build(),
        executor.new OutcomeSender(4, ctxB),
        ctxB);

    assertEquals(Status.Code.ABORTED.value(), observerB.lastOutcome().getStatus().getCode());
    assertTrue(observerB.lastOutcome().getStatus().getMessage().contains(SENTINEL_EXECUTE_MESSAGE));
    assertNotNull(harness.executedPartition.get());
    assertEquals(harness.generatedPartition.get(), harness.executedPartition.get());
  }

  @Test
  public void unmarshallBatchTransactionId_rejectsMalformedAndBoundaryInputs() throws IOException {
    byte[] sessionBytes = "s".getBytes(StandardCharsets.UTF_8);
    byte[] txnBytes = "t".getBytes(StandardCharsets.UTF_8);

    // Null, empty, and oversized (> 64 KiB) inputs.
    assertInvalidArgument(() -> BatchSerializationHelper.unmarshallBatchTransactionId(null));
    assertInvalidArgument(
        () -> BatchSerializationHelper.unmarshallBatchTransactionId(ByteString.EMPTY));
    ByteString oversized = ByteString.copyFrom(new byte[64 * 1024 + 1]);
    assertInvalidArgument(() -> BatchSerializationHelper.unmarshallBatchTransactionId(oversized));

    // Wrong header bytes ('R', 'Q', 0xAC Java serialization magic).
    for (byte badHeader : new byte[] {'R', 'Q', (byte) 0xAC}) {
      ByteString wrongHeader =
          encodeRaw(
              dos -> {
                dos.writeByte(badHeader);
                writePrefixed(dos, sessionBytes);
                writePrefixed(dos, txnBytes);
                dos.writeLong(1L);
                dos.writeInt(0);
              });
      assertInvalidArgument(
          () -> BatchSerializationHelper.unmarshallBatchTransactionId(wrongHeader));
    }

    // Truncated frame (header + partial session field).
    ByteString truncated =
        encodeRaw(
            dos -> {
              dos.writeByte('T');
              dos.writeInt(5);
              dos.writeByte('a');
            });
    assertInvalidArgument(() -> BatchSerializationHelper.unmarshallBatchTransactionId(truncated));

    // Trailing bytes after a valid frame.
    ByteString trailing =
        encodeRaw(
            dos -> {
              dos.writeByte('T');
              writePrefixed(dos, sessionBytes);
              writePrefixed(dos, txnBytes);
              dos.writeLong(1L);
              dos.writeInt(0);
              dos.writeByte(0x7F);
            });
    assertInvalidArgumentContains(
        () -> BatchSerializationHelper.unmarshallBatchTransactionId(trailing),
        "Unexpected trailing bytes");

    // Empty sessionId and empty transactionId (length 0).
    ByteString emptySession =
        encodeRaw(
            dos -> {
              dos.writeByte('T');
              dos.writeInt(0);
              writePrefixed(dos, txnBytes);
              dos.writeLong(1L);
              dos.writeInt(0);
            });
    assertInvalidArgumentContains(
        () -> BatchSerializationHelper.unmarshallBatchTransactionId(emptySession),
        "Invalid length prefix");

    ByteString emptyTxnId =
        encodeRaw(
            dos -> {
              dos.writeByte('T');
              writePrefixed(dos, sessionBytes);
              dos.writeInt(0);
              dos.writeLong(1L);
              dos.writeInt(0);
            });
    assertInvalidArgumentContains(
        () -> BatchSerializationHelper.unmarshallBatchTransactionId(emptyTxnId),
        "Invalid length prefix");

    // Negative length prefix and oversized length prefix (Integer.MAX_VALUE) without OOM.
    ByteString negativeLen =
        encodeRaw(
            dos -> {
              dos.writeByte('T');
              dos.writeInt(-1);
            });
    assertInvalidArgumentContains(
        () -> BatchSerializationHelper.unmarshallBatchTransactionId(negativeLen),
        "Invalid length prefix");

    ByteString hugeLen =
        encodeRaw(
            dos -> {
              dos.writeByte('T');
              dos.writeInt(Integer.MAX_VALUE);
              dos.writeInt(0);
            });
    assertInvalidArgumentContains(
        () -> BatchSerializationHelper.unmarshallBatchTransactionId(hugeLen),
        "Invalid length prefix");

    // Out-of-range timestamps (nanos >= 1e9, negative nanos, seconds = Long.MAX_VALUE).
    ByteString badNanos =
        encodeRaw(
            dos -> {
              dos.writeByte('T');
              writePrefixed(dos, sessionBytes);
              writePrefixed(dos, txnBytes);
              dos.writeLong(1L);
              dos.writeInt(1_000_000_000);
            });
    assertInvalidArgument(() -> BatchSerializationHelper.unmarshallBatchTransactionId(badNanos));

    ByteString negativeNanos =
        encodeRaw(
            dos -> {
              dos.writeByte('T');
              writePrefixed(dos, sessionBytes);
              writePrefixed(dos, txnBytes);
              dos.writeLong(1L);
              dos.writeInt(-1);
            });
    assertInvalidArgument(
        () -> BatchSerializationHelper.unmarshallBatchTransactionId(negativeNanos));

    ByteString badSeconds =
        encodeRaw(
            dos -> {
              dos.writeByte('T');
              writePrefixed(dos, sessionBytes);
              writePrefixed(dos, txnBytes);
              dos.writeLong(Long.MAX_VALUE);
              dos.writeInt(0);
            });
    assertInvalidArgument(() -> BatchSerializationHelper.unmarshallBatchTransactionId(badSeconds));

    // Cross-type: Partition frame sent as tid.
    ByteString partitionBytes =
        BatchSerializationHelper.marshallQueryPartition(
            ByteString.copyFromUtf8("tok"), sampleQueryAction());
    assertInvalidArgument(
        () -> BatchSerializationHelper.unmarshallBatchTransactionId(partitionBytes));
  }

  @Test
  public void unmarshallPartition_rejectsMalformedAndBoundaryInputs() throws IOException {
    ByteString token = ByteString.copyFromUtf8("tok");
    byte[] tokenBytes = token.toByteArray();
    byte[] validReadBytes = sampleReadAction(false).toByteArray();
    byte[] validQueryBytes = sampleQueryAction().toByteArray();

    // Null and empty.
    assertInvalidArgument(() -> BatchSerializationHelper.unmarshallPartition(null));
    assertInvalidArgument(() -> BatchSerializationHelper.unmarshallPartition(ByteString.EMPTY));

    // Unknown header byte and Java serialization magic (0xAC).
    for (byte badHeader : new byte[] {0, 'X', (byte) 0xAC}) {
      ByteString unknownHeader =
          encodeRaw(
              dos -> {
                dos.writeByte(badHeader);
                writePrefixed(dos, tokenBytes);
                writePrefixed(dos, validReadBytes);
              });
      assertInvalidArgument(() -> BatchSerializationHelper.unmarshallPartition(unknownHeader));
    }

    // Empty token, negative length, and oversized (Integer.MAX_VALUE) token/payload lengths.
    ByteString emptyToken =
        encodeRaw(
            dos -> {
              dos.writeByte('R');
              dos.writeInt(0);
              writePrefixed(dos, validReadBytes);
            });
    assertInvalidArgumentContains(
        () -> BatchSerializationHelper.unmarshallPartition(emptyToken), "Invalid length prefix");

    ByteString negativeTokenLen =
        encodeRaw(
            dos -> {
              dos.writeByte('R');
              dos.writeInt(-5);
            });
    assertInvalidArgumentContains(
        () -> BatchSerializationHelper.unmarshallPartition(negativeTokenLen),
        "Invalid length prefix");

    ByteString hugeTokenLen =
        encodeRaw(
            dos -> {
              dos.writeByte('R');
              dos.writeInt(Integer.MAX_VALUE);
              dos.writeInt(0);
            });
    assertInvalidArgumentContains(
        () -> BatchSerializationHelper.unmarshallPartition(hugeTokenLen), "Invalid length prefix");

    ByteString hugePayloadLen =
        encodeRaw(
            dos -> {
              dos.writeByte('Q');
              writePrefixed(dos, tokenBytes);
              dos.writeInt(Integer.MAX_VALUE);
            });
    assertInvalidArgumentContains(
        () -> BatchSerializationHelper.unmarshallPartition(hugePayloadLen),
        "Invalid length prefix");

    // Truncated frame and trailing bytes.
    ByteString truncated =
        encodeRaw(
            dos -> {
              dos.writeByte('R');
              writePrefixed(dos, tokenBytes);
              dos.writeInt(validReadBytes.length);
              dos.write(validReadBytes, 0, 2);
            });
    assertInvalidArgument(() -> BatchSerializationHelper.unmarshallPartition(truncated));

    ByteString trailing =
        encodeRaw(
            dos -> {
              dos.writeByte('R');
              writePrefixed(dos, tokenBytes);
              writePrefixed(dos, validReadBytes);
              dos.writeByte(0x01);
            });
    assertInvalidArgumentContains(
        () -> BatchSerializationHelper.unmarshallPartition(trailing), "Unexpected trailing bytes");

    // Mismatched kind-vs-payload: read header with query payload, and query header with read.
    ByteString readWithQueryPayload =
        encodeRaw(
            dos -> {
              dos.writeByte('R');
              writePrefixed(dos, tokenBytes);
              writePrefixed(dos, validQueryBytes);
            });
    assertInvalidArgument(() -> BatchSerializationHelper.unmarshallPartition(readWithQueryPayload));

    ByteString queryWithReadPayload =
        encodeRaw(
            dos -> {
              dos.writeByte('Q');
              writePrefixed(dos, tokenBytes);
              writePrefixed(dos, validReadBytes);
            });
    assertInvalidArgument(() -> BatchSerializationHelper.unmarshallPartition(queryWithReadPayload));

    // Read action with empty table or missing column metadata.
    ByteString emptyTableRead =
        BatchSerializationHelper.marshallReadPartition(
            token,
            GenerateDbPartitionsForReadAction.newBuilder()
                .setDesiredBytesPerPartition(1024L)
                .build());
    assertInvalidArgument(() -> BatchSerializationHelper.unmarshallPartition(emptyTableRead));

    GenerateDbPartitionsForReadAction missingColMetadata =
        GenerateDbPartitionsForReadAction.newBuilder()
            .setRead(ReadAction.newBuilder().setTable("Users").addColumn("MissingCol").build())
            .addTable(TableMetadata.newBuilder().setName("Users").build())
            .build();
    ByteString missingColBytes =
        BatchSerializationHelper.marshallReadPartition(token, missingColMetadata);
    assertInvalidArgument(() -> BatchSerializationHelper.unmarshallPartition(missingColBytes));

    // Query action with empty SQL or desired_bytes_per_partition unset / <= 0 (HEAD semantics).
    ByteString emptySqlQuery =
        BatchSerializationHelper.marshallQueryPartition(
            token,
            GenerateDbPartitionsForQueryAction.newBuilder()
                .setDesiredBytesPerPartition(1024L)
                .build());
    assertInvalidArgument(() -> BatchSerializationHelper.unmarshallPartition(emptySqlQuery));

    GenerateDbPartitionsForQueryAction unsetSizeQuery =
        GenerateDbPartitionsForQueryAction.newBuilder()
            .setQuery(QueryAction.newBuilder().setSql("SELECT 1").build())
            .build();
    ByteString unsetSizeBytes =
        BatchSerializationHelper.marshallQueryPartition(token, unsetSizeQuery);
    assertInvalidArgument(() -> BatchSerializationHelper.unmarshallPartition(unsetSizeBytes));

    GenerateDbPartitionsForQueryAction negativeSizeQuery =
        GenerateDbPartitionsForQueryAction.newBuilder()
            .setQuery(QueryAction.newBuilder().setSql("SELECT 1").build())
            .setDesiredBytesPerPartition(-10L)
            .build();
    ByteString negativeSizeBytes =
        BatchSerializationHelper.marshallQueryPartition(token, negativeSizeQuery);
    assertInvalidArgument(() -> BatchSerializationHelper.unmarshallPartition(negativeSizeBytes));

    // Corrupted inner protobuf bytes.
    ByteString corruptInner =
        encodeRaw(
            dos -> {
              dos.writeByte('Q');
              writePrefixed(dos, tokenBytes);
              writePrefixed(dos, new byte[] {(byte) 0xFF, (byte) 0xFF});
            });
    assertInvalidArgument(() -> BatchSerializationHelper.unmarshallPartition(corruptInner));

    // Deeply nested inner proto (> 100 levels) rejected by protobuf's default recursion limit.
    com.google.spanner.executor.v1.Value deepValue =
        com.google.spanner.executor.v1.Value.newBuilder().setIntValue(1L).build();
    for (int i = 0; i < 110; i++) {
      deepValue =
          com.google.spanner.executor.v1.Value.newBuilder()
              .setArrayValue(ValueList.newBuilder().addValue(deepValue))
              .build();
    }
    GenerateDbPartitionsForQueryAction deepQueryAction =
        GenerateDbPartitionsForQueryAction.newBuilder()
            .setQuery(
                QueryAction.newBuilder()
                    .setSql("SELECT @p")
                    .addParams(
                        QueryAction.Parameter.newBuilder()
                            .setName("p")
                            .setType(Type.newBuilder().setCode(TypeCode.INT64).build())
                            .setValue(deepValue)))
            .setDesiredBytesPerPartition(1024L)
            .build();
    ByteString deepEnvelope =
        BatchSerializationHelper.marshallQueryPartition(token, deepQueryAction);
    SpannerException deepError =
        assertThrows(
            SpannerException.class,
            () -> BatchSerializationHelper.unmarshallPartition(deepEnvelope));
    assertEquals(ErrorCode.INVALID_ARGUMENT, deepError.getErrorCode());
    assertTrue(
        "Expected protobuf recursion-limit error, got: " + deepError.getMessage(),
        deepError.getMessage().contains("too many levels of nesting"));

    // Cross-type: BatchTransactionId frame sent as a partition.
    ByteString tidBytes =
        BatchSerializationHelper.marshallBatchTransactionId(
            BatchTransactionId.create(
                "projects/p/instances/i/databases/d/sessions/s1",
                ByteString.copyFromUtf8("txn-1"),
                Timestamp.ofTimeSecondsAndNanos(1L, 0)));
    assertInvalidArgument(() -> BatchSerializationHelper.unmarshallPartition(tidBytes));
  }
}

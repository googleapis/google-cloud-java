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

import com.google.cloud.Timestamp;
import com.google.cloud.executor.spanner.CloudExecutor.Metadata;
import com.google.cloud.spanner.BatchTransactionId;
import com.google.cloud.spanner.ErrorCode;
import com.google.cloud.spanner.KeySet;
import com.google.cloud.spanner.Partition;
import com.google.cloud.spanner.PartitionOptions;
import com.google.cloud.spanner.SpannerExceptionFactory;
import com.google.protobuf.ByteString;
import com.google.spanner.executor.v1.GenerateDbPartitionsForQueryAction;
import com.google.spanner.executor.v1.GenerateDbPartitionsForReadAction;
import com.google.spanner.executor.v1.ReadAction;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;

/**
 * Encodes and decodes executor-internal {@link BatchTransactionId} and {@link Partition} tokens
 * using fixed-order, length-prefixed binary envelopes instead of Java serialization.
 */
final class BatchSerializationHelper {

  // Distinct 1-byte headers reject legacy Java serialization (0xAC 0xED) and cross-type confusion
  // on the first byte.
  private static final int MAX_BATCH_TXN_ID_BYTES = 64 * 1024;
  private static final byte ENVELOPE_BATCH_TXN_ID = 'T';
  private static final byte ENVELOPE_READ_PARTITION = 'R';
  private static final byte ENVELOPE_QUERY_PARTITION = 'Q';

  private BatchSerializationHelper() {}

  private static void writeLengthPrefixed(DataOutputStream dos, byte[] bytes) throws IOException {
    dos.writeInt(bytes.length);
    dos.write(bytes);
  }

  private static byte[] readLengthPrefixed(DataInputStream dis, int maxLength) throws IOException {
    int length = dis.readInt();
    // Validate against total input size before allocation to prevent OOM DoS.
    if (length <= 0 || length > maxLength) {
      throw new IllegalArgumentException("Invalid length prefix: " + length);
    }
    byte[] bytes = new byte[length];
    dis.readFully(bytes);
    return bytes;
  }

  /** Encodes a {@link BatchTransactionId} into explicit length-prefixed binary bytes. */
  static ByteString marshallBatchTransactionId(BatchTransactionId batchTransactionId)
      throws IOException {
    ByteString.Output output = ByteString.newOutput();
    try (DataOutputStream dos = new DataOutputStream(output)) {
      dos.writeByte(ENVELOPE_BATCH_TXN_ID);
      writeLengthPrefixed(dos, batchTransactionId.getSessionId().getBytes(StandardCharsets.UTF_8));
      writeLengthPrefixed(dos, batchTransactionId.getTransactionId().toByteArray());
      dos.writeLong(batchTransactionId.getTimestamp().getSeconds());
      dos.writeInt(batchTransactionId.getTimestamp().getNanos());
    }
    return output.toByteString();
  }

  /**
   * Decodes a {@link BatchTransactionId} from explicit length-prefixed binary bytes, rejecting
   * malformed, oversized, or legacy Java-serialized inputs with {@link ErrorCode#INVALID_ARGUMENT}.
   */
  static BatchTransactionId unmarshallBatchTransactionId(ByteString input) {
    if (input == null || input.isEmpty() || input.size() > MAX_BATCH_TXN_ID_BYTES) {
      throw SpannerExceptionFactory.newSpannerException(
          ErrorCode.INVALID_ARGUMENT, "Invalid BatchTransactionId byte length");
    }
    try (DataInputStream dis = new DataInputStream(input.newInput())) {
      byte kind = dis.readByte();
      if (kind != ENVELOPE_BATCH_TXN_ID) {
        throw new IllegalArgumentException("Unexpected BatchTransactionId header: " + kind);
      }
      String sessionId = new String(readLengthPrefixed(dis, input.size()), StandardCharsets.UTF_8);
      ByteString transactionId = ByteString.copyFrom(readLengthPrefixed(dis, input.size()));
      long seconds = dis.readLong();
      int nanos = dis.readInt();
      if (dis.read() != -1) {
        throw new IllegalArgumentException("Unexpected trailing bytes in BatchTransactionId");
      }
      return BatchTransactionId.create(
          sessionId, transactionId, Timestamp.ofTimeSecondsAndNanos(seconds, nanos));
    } catch (IOException | IllegalArgumentException e) {
      throw SpannerExceptionFactory.newSpannerException(
          ErrorCode.INVALID_ARGUMENT, "Invalid BatchTransactionId encoding: " + e.getMessage(), e);
    }
  }

  private static ByteString marshallPartitionEnvelope(
      byte kind, ByteString partitionToken, byte[] actionBytes) throws IOException {
    ByteString.Output output = ByteString.newOutput();
    try (DataOutputStream dos = new DataOutputStream(output)) {
      dos.writeByte(kind);
      writeLengthPrefixed(dos, partitionToken.toByteArray());
      writeLengthPrefixed(dos, actionBytes);
    }
    return output.toByteString();
  }

  /** Encodes a read {@link Partition} token and originating request proto into binary bytes. */
  static ByteString marshallReadPartition(
      ByteString partitionToken, GenerateDbPartitionsForReadAction action) throws IOException {
    return marshallPartitionEnvelope(ENVELOPE_READ_PARTITION, partitionToken, action.toByteArray());
  }

  /** Encodes a query {@link Partition} token and originating request proto into binary bytes. */
  static ByteString marshallQueryPartition(
      ByteString partitionToken, GenerateDbPartitionsForQueryAction action) throws IOException {
    return marshallPartitionEnvelope(
        ENVELOPE_QUERY_PARTITION, partitionToken, action.toByteArray());
  }

  /**
   * Decodes a read or query {@link Partition} from explicit length-prefixed binary bytes without
   * touching {@link CloudClientExecutor.ExecutionFlowContext}, rejecting malformed or legacy
   * Java-serialized inputs with {@link ErrorCode#INVALID_ARGUMENT}.
   */
  static Partition unmarshallPartition(ByteString input) {
    if (input == null || input.isEmpty()) {
      throw SpannerExceptionFactory.newSpannerException(
          ErrorCode.INVALID_ARGUMENT, "Partition bytes must not be empty");
    }
    try (DataInputStream dis = new DataInputStream(input.newInput())) {
      byte kind = dis.readByte();
      if (kind != ENVELOPE_READ_PARTITION && kind != ENVELOPE_QUERY_PARTITION) {
        throw new IllegalArgumentException("Unknown Partition header: " + kind);
      }
      ByteString partitionToken = ByteString.copyFrom(readLengthPrefixed(dis, input.size()));
      byte[] actionBytes = readLengthPrefixed(dis, input.size());
      if (dis.read() != -1) {
        throw new IllegalArgumentException("Unexpected trailing bytes in Partition");
      }
      if (kind == ENVELOPE_READ_PARTITION) {
        GenerateDbPartitionsForReadAction readAction =
            GenerateDbPartitionsForReadAction.parseFrom(actionBytes);
        ReadAction read = readAction.getRead();
        if (read.getTable().isEmpty()) {
          throw new IllegalArgumentException("Read Partition action is missing table name");
        }
        PartitionOptions partitionOptions =
            CloudClientExecutor.buildReadPartitionOptions(readAction);
        // Build fresh metadata from the envelope so cross-worker execution never depends on
        // prior Generate calls on the executing ExecutionFlowContext.
        Metadata metadata = new Metadata(readAction.getTableList());
        KeySet keySet = CloudClientExecutor.buildReadKeySet(read, metadata);
        String index = read.hasIndex() ? read.getIndex() : null;
        return Partition.createReadPartition(
            partitionToken,
            partitionOptions,
            read.getTable(),
            index,
            keySet,
            new ArrayList<>(read.getColumnList()));
      }
      GenerateDbPartitionsForQueryAction queryAction =
          GenerateDbPartitionsForQueryAction.parseFrom(actionBytes);
      if (queryAction.getQuery().getSql().isEmpty()) {
        throw new IllegalArgumentException("Query Partition action is missing SQL");
      }
      return Partition.createQueryPartition(
          partitionToken,
          CloudClientExecutor.buildQueryPartitionOptions(queryAction),
          CloudClientExecutor.buildQueryStatement(queryAction),
          CloudClientExecutor.buildQueryOptions(queryAction));
    } catch (IOException | IllegalArgumentException e) {
      throw SpannerExceptionFactory.newSpannerException(
          ErrorCode.INVALID_ARGUMENT, "Invalid Partition encoding: " + e.getMessage(), e);
    }
  }
}

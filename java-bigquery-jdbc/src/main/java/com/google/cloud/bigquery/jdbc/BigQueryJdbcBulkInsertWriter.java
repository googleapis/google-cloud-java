/*
 * Copyright 2025 Google LLC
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

package com.google.cloud.bigquery.jdbc;

import com.google.api.core.ApiFuture;
import com.google.api.core.ApiFutureCallback;
import com.google.api.core.ApiFutures;
import com.google.api.gax.retrying.RetrySettings;
import com.google.cloud.bigquery.exception.BigQueryJdbcException;
import com.google.cloud.bigquery.storage.v1.AppendRowsResponse;
import com.google.cloud.bigquery.storage.v1.BigQueryWriteClient;
import com.google.cloud.bigquery.storage.v1.CreateWriteStreamRequest;
import com.google.cloud.bigquery.storage.v1.Exceptions;
import com.google.cloud.bigquery.storage.v1.Exceptions.StorageException;
import com.google.cloud.bigquery.storage.v1.FinalizeWriteStreamResponse;
import com.google.cloud.bigquery.storage.v1.ProtoRows;
import com.google.cloud.bigquery.storage.v1.StreamWriter;
import com.google.cloud.bigquery.storage.v1.TableName;
import com.google.cloud.bigquery.storage.v1.TableSchema;
import com.google.cloud.bigquery.storage.v1.WriteStream;
import com.google.common.util.concurrent.MoreExecutors;
import io.grpc.Status;
import java.io.IOException;
import java.util.Objects;
import java.util.concurrent.Phaser;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Function;
import java.util.logging.Level;
import javax.annotation.concurrent.GuardedBy;

class BigQueryJdbcBulkInsertWriter {
  enum StreamValidationResult {
    COMPATIBLE,
    STRUCTURAL_MISMATCH,
    BATCH_INCOMPATIBLE
  }

  static final class StreamValidation {
    final StreamValidationResult result;
    final WriteApiProtoEncoder.PreparedSchema schema;

    private StreamValidation(
        StreamValidationResult result, WriteApiProtoEncoder.PreparedSchema schema) {
      this.result = result;
      this.schema = schema;
    }

    static StreamValidation compatible(WriteApiProtoEncoder.PreparedSchema schema) {
      return new StreamValidation(
          StreamValidationResult.COMPATIBLE, Objects.requireNonNull(schema, "schema"));
    }

    static StreamValidation structuralMismatch() {
      return new StreamValidation(StreamValidationResult.STRUCTURAL_MISMATCH, null);
    }

    static StreamValidation batchIncompatible() {
      return new StreamValidation(StreamValidationResult.BATCH_INCOMPATIBLE, null);
    }
  }

  private static final BigQueryJdbcCustomLogger LOG =
      new BigQueryJdbcCustomLogger(BigQueryJdbcBulkInsertWriter.class.getName());
  StreamWriter streamWriter;
  private WriteApiProtoEncoder.PreparedSchema preparedSchema;
  private final Phaser openRequestCount = new Phaser(1);
  private final Object streamLock = new Object();
  private final AtomicBoolean writerClosed = new AtomicBoolean();
  private volatile String streamName;
  private volatile boolean canceled;

  @GuardedBy("streamLock")
  private RuntimeException error;

  StreamValidationResult initialize(
      TableName parentTable,
      BigQueryWriteClient client,
      RetrySettings retrySettings,
      Function<TableSchema, StreamValidation> schemaValidator)
      throws IOException {
    LOG.finer("++enter++");
    LOG.fine("Initializing bulk insert writer for table: %s", parentTable);
    WriteStream stream = WriteStream.newBuilder().setType(WriteStream.Type.PENDING).build();

    CreateWriteStreamRequest createWriteStreamRequest =
        CreateWriteStreamRequest.newBuilder()
            .setParent(parentTable.toString())
            .setWriteStream(stream)
            .build();
    WriteStream writeStream = client.createWriteStream(createWriteStreamRequest);
    StreamValidation validation =
        schemaValidator.apply(writeStream.hasTableSchema() ? writeStream.getTableSchema() : null);
    if (validation.result != StreamValidationResult.COMPATIBLE) {
      return validation.result;
    }

    this.streamName = writeStream.getName();
    this.preparedSchema = validation.schema;
    StreamWriter.Builder streamWriterBuilder =
        StreamWriter.newBuilder(this.streamName, client)
            .setWriterSchema(validation.schema.protoSchema);

    if (retrySettings != null) {
      streamWriterBuilder.setRetrySettings(retrySettings);
    }

    this.streamWriter = buildStreamWriter(streamWriterBuilder);
    return StreamValidationResult.COMPATIBLE;
  }

  StreamWriter buildStreamWriter(StreamWriter.Builder builder) throws IOException {
    return builder.build();
  }

  WriteApiProtoEncoder.PreparedSchema getPreparedSchema() {
    return this.preparedSchema;
  }

  void append(ProtoRows data, long offset) throws BigQueryJdbcException {
    if (LOG.isLoggable(Level.FINER)) {
      LOG.finer("Appending %d rows at offset %d", data.getSerializedRowsCount(), offset);
    }
    synchronized (this.streamLock) {
      if (this.error != null) {
        throw this.error;
      }
    }
    if (this.canceled) {
      throw new BigQueryJdbcException("Query was cancelled.");
    }

    AppendCompleteCallback callback = new AppendCompleteCallback(this);
    this.openRequestCount.register();
    try {
      ApiFuture<AppendRowsResponse> future = this.streamWriter.append(data, offset);
      ApiFutures.addCallback(future, callback, MoreExecutors.directExecutor());
    } catch (Throwable t) {
      callback.done();
      throw t;
    }
  }

  void cancel() {
    this.canceled = true;
    this.openRequestCount.forceTermination();
  }

  long cleanup(BigQueryWriteClient client) throws InterruptedException, BigQueryJdbcException {
    LOG.finer("++enter++");
    String currentStreamName = this.streamName;
    LOG.fine("Cleaning up bulk insert writer for stream: %s", currentStreamName);
    int phase = this.openRequestCount.arrive();
    int next = this.openRequestCount.awaitAdvanceInterruptibly(phase);

    RuntimeException savedError;
    synchronized (this.streamLock) {
      savedError = this.error;
    }
    if (savedError != null) {
      throw savedError;
    }
    if (this.canceled || next < 0) {
      throw new BigQueryJdbcException("Query was cancelled.");
    }

    closeWriter();
    if (this.canceled) {
      throw new BigQueryJdbcException("Query was cancelled.");
    }

    FinalizeWriteStreamResponse finalizeResponse = client.finalizeWriteStream(currentStreamName);
    LOG.finer("Rows written: %d", finalizeResponse.getRowCount());
    return finalizeResponse.getRowCount();
  }

  String getStreamName() {
    return this.streamName;
  }

  private void closeWriter() {
    // StreamWriter#close() does not short-circuit on userClosed; guard avoids duplicate teardown.
    if (this.writerClosed.compareAndSet(false, true)
        && this.streamWriter != null
        && !this.streamWriter.isUserClosed()) {
      this.streamWriter.close();
    }
  }

  void closeQuietly(Throwable primary) {
    try {
      closeWriter();
    } catch (Throwable ex) {
      if (primary != null && ex != primary) {
        primary.addSuppressed(ex);
      } else if (ex instanceof Error) {
        throw (Error) ex;
      } else if (primary == null) {
        LOG.warning(
            "Failed to close bulk insert writer for stream %s: %s",
            this.streamName, ex.getClass().getSimpleName());
      }
    }
  }

  private void recordError(RuntimeException ex) {
    synchronized (this.streamLock) {
      if (this.error == null) {
        this.error = ex;
      }
    }
  }

  static class AppendCompleteCallback implements ApiFutureCallback<AppendRowsResponse> {

    private final BigQueryJdbcBulkInsertWriter parent;
    private final AtomicBoolean deregistered = new AtomicBoolean();

    AppendCompleteCallback(BigQueryJdbcBulkInsertWriter parent) {
      this.parent = parent;
    }

    @Override
    public void onSuccess(AppendRowsResponse response) {
      try {
        if (response != null && response.hasError()) {
          int code = response.getError().getCode();
          RuntimeException fallback =
              Status.fromCodeValue(code)
                  .withDescription(response.getError().getMessage())
                  .asRuntimeException();
          StorageException storageException = null;
          try {
            storageException = Exceptions.toStorageException(response.getError(), null);
          } finally {
            this.parent.recordError(storageException != null ? storageException : fallback);
          }
          LOG.warning("Append failed for stream %s: status=%d", this.parent.streamName, code);
        }
      } finally {
        done();
      }
    }

    @Override
    public void onFailure(Throwable throwable) {
      try {
        StorageException storageException = null;
        try {
          storageException = Exceptions.toStorageException(throwable);
        } finally {
          this.parent.recordError(
              storageException != null ? storageException : new RuntimeException(throwable));
        }
        LOG.warning(
            "Append failed for stream %s: type=%s, status=%s",
            this.parent.streamName,
            throwable.getClass().getSimpleName(),
            Status.fromThrowable(throwable).getCode().name());
      } finally {
        done();
      }
    }

    private void done() {
      if (this.deregistered.compareAndSet(false, true)) {
        this.parent.openRequestCount.arriveAndDeregister();
      }
    }
  }
}

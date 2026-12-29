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
import com.google.cloud.bigquery.storage.v1.JsonStreamWriter;
import com.google.cloud.bigquery.storage.v1.TableName;
import com.google.cloud.bigquery.storage.v1.TableSchema;
import com.google.cloud.bigquery.storage.v1.WriteStream;
import com.google.common.util.concurrent.MoreExecutors;
import com.google.gson.JsonArray;
import com.google.protobuf.Descriptors.DescriptorValidationException;
import io.grpc.Status;
import java.io.IOException;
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

  private static final BigQueryJdbcCustomLogger LOG =
      new BigQueryJdbcCustomLogger(BigQueryJdbcBulkInsertWriter.class.getName());
  JsonStreamWriter jsonStreamWriter;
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
      Function<TableSchema, StreamValidationResult> schemaValidator)
      throws IOException, DescriptorValidationException, InterruptedException {
    LOG.finer("++enter++");
    LOG.fine("Initializing bulk insert writer for table: %s", parentTable);
    WriteStream stream = WriteStream.newBuilder().setType(WriteStream.Type.PENDING).build();

    CreateWriteStreamRequest createWriteStreamRequest =
        CreateWriteStreamRequest.newBuilder()
            .setParent(parentTable.toString())
            .setWriteStream(stream)
            .build();
    WriteStream writeStream = client.createWriteStream(createWriteStreamRequest);
    StreamValidationResult validation =
        schemaValidator.apply(writeStream.hasTableSchema() ? writeStream.getTableSchema() : null);
    if (validation != StreamValidationResult.COMPATIBLE) {
      return validation;
    }

    this.streamName = writeStream.getName();
    JsonStreamWriter.Builder jsonStreamWriterBuilder =
        JsonStreamWriter.newBuilder(this.streamName, writeStream.getTableSchema(), client);

    if (retrySettings != null) {
      jsonStreamWriterBuilder.setRetrySettings(retrySettings);
    }

    this.jsonStreamWriter = buildJsonStreamWriter(jsonStreamWriterBuilder);
    return StreamValidationResult.COMPATIBLE;
  }

  JsonStreamWriter buildJsonStreamWriter(JsonStreamWriter.Builder builder)
      throws IOException, DescriptorValidationException, InterruptedException {
    return builder.build();
  }

  void append(JsonArray data, long offset)
      throws DescriptorValidationException, IOException, BigQueryJdbcException {
    if (LOG.isLoggable(Level.FINER)) {
      LOG.finer("Appending %d rows at offset %d", data.size(), offset);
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
      ApiFuture<AppendRowsResponse> future = this.jsonStreamWriter.append(data, offset);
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
        && this.jsonStreamWriter != null
        && !this.jsonStreamWriter.isUserClosed()) {
      this.jsonStreamWriter.close();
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

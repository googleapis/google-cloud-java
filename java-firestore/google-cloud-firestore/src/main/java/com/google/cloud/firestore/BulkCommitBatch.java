/*
 * Copyright 2020 Google LLC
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

package com.google.cloud.firestore;

import com.google.api.core.ApiFuture;
import com.google.api.core.ApiFutures;
import com.google.api.gax.rpc.ApiException;
import com.google.cloud.Timestamp;
import com.google.common.base.Preconditions;
import com.google.common.util.concurrent.MoreExecutors;
import com.google.firestore.v1.BatchWriteRequest;
import com.google.firestore.v1.BatchWriteResponse;
import com.google.firestore.v1.RequestOptions;
import com.google.protobuf.CodedOutputStream;
import io.grpc.Status;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.Executor;

/** Used to represent a batch that contains scheduled BulkWriterOperations. */
class BulkCommitBatch {

  private final FirestoreImpl firestore;
  final List<BulkWriterOperation> pendingOperations = new ArrayList<>();
  private final Set<DocumentReference> documents = new HashSet<>();
  private final Executor executor;
  private int maxBatchSize;
  private long currentByteSize;
  private volatile boolean committed;

  BulkCommitBatch(FirestoreImpl firestore, Executor executor, int maxBatchSize) {
    this.firestore = firestore;
    this.executor = executor;
    this.maxBatchSize = maxBatchSize;
    this.currentByteSize = computeBaseByteSize(firestore);
  }

  /**
   * Returns the serialized size of the fields that every {@link BatchWriteRequest} sent by this
   * batch carries in addition to its writes: the database name and the client-level request
   * options, if any.
   */
  private static int computeBaseByteSize(FirestoreImpl firestore) {
    int size = 0;
    String databaseName = firestore.getDatabaseName();
    if (databaseName != null && !databaseName.isEmpty()) {
      size +=
          CodedOutputStream.computeStringSize(
              BatchWriteRequest.DATABASE_FIELD_NUMBER, databaseName);
    }
    RequestOptions requestOptions =
        RequestOptionsHelper.createRequestOptions(
            firestore.getOptions(), /* executionOptions= */ null);
    if (!requestOptions.equals(RequestOptions.getDefaultInstance())) {
      size +=
          CodedOutputStream.computeMessageSize(
              BatchWriteRequest.REQUEST_OPTIONS_FIELD_NUMBER, requestOptions);
    }
    return size;
  }

  int getMaxBatchSize() {
    return maxBatchSize;
  }

  void setMaxBatchSize(int size) {
    Preconditions.checkState(
        getMutationsSize() <= size,
        "New batch size cannot be less than the number of enqueued writes");
    this.maxBatchSize = size;
  }

  int getMutationsSize() {
    return pendingOperations.size();
  }

  long getCurrentByteSize() {
    return currentByteSize;
  }

  /**
   * Commits all pending operations to the database and verifies all preconditions.
   *
   * <p>The writes in the batch are not applied atomically and can be applied out of order.
   */
  ApiFuture<Void> bulkCommit() {
    // BulkCommitBatch is mutated exclusively under BulkWriter.lock and detached from BulkWriter
    // before bulkCommit() runs.
    committed = true;
    BatchWriteRequest request = buildBatchWriteRequest();

    ApiFuture<BatchWriteResponse> response =
        processExceptions(
            firestore.sendRequest(request, firestore.getClient().batchWriteCallable()));

    return ApiFutures.transformAsync(
        response,
        batchWriteResponse -> {
          List<ApiFuture<Void>> pendingUserCallbacks = new ArrayList<>();

          List<com.google.firestore.v1.WriteResult> writeResults =
              batchWriteResponse.getWriteResultsList();
          List<com.google.rpc.Status> statuses = batchWriteResponse.getStatusList();

          for (int i = 0; i < writeResults.size(); ++i) {
            com.google.firestore.v1.WriteResult writeResult = writeResults.get(i);
            com.google.rpc.Status status = statuses.get(i);
            BulkWriterOperation operation = pendingOperations.get(i);
            Status code = Status.fromCodeValue(status.getCode());
            if (code == Status.OK) {
              pendingUserCallbacks.add(
                  operation.onSuccess(
                      new WriteResult(Timestamp.fromProto(writeResult.getUpdateTime()))));
            } else {
              pendingUserCallbacks.add(
                  operation.onException(
                      FirestoreException.forServerRejection(code, status.getMessage())));
            }
          }
          return BulkWriter.silenceFuture(ApiFutures.allAsList(pendingUserCallbacks));
        },
        executor);
  }

  private BatchWriteRequest buildBatchWriteRequest() {
    BatchWriteRequest.Builder builder = BatchWriteRequest.newBuilder();
    builder.setDatabase(firestore.getDatabaseName());
    for (BulkWriterOperation operation : pendingOperations) {
      builder.addWrites(operation.getWrite());
    }
    RequestOptionsHelper.setRequestOptions(
        firestore.getOptions(), /* executionOptions= */ null, builder::setRequestOptions);
    return builder.build();
  }

  /** Maps an RPC failure to each individual write's result. */
  private ApiFuture<BatchWriteResponse> processExceptions(ApiFuture<BatchWriteResponse> response) {
    return ApiFutures.catching(
        response,
        ApiException.class,
        exception -> {
          com.google.rpc.Status.Builder status =
              com.google.rpc.Status.newBuilder()
                  .setCode(exception.getStatusCode().getCode().ordinal())
                  .setMessage(exception.getMessage());
          BatchWriteResponse.Builder responseBuilder = BatchWriteResponse.newBuilder();
          for (int i = 0; i < pendingOperations.size(); ++i) {
            responseBuilder.addWriteResults(
                com.google.firestore.v1.WriteResult.getDefaultInstance());
            responseBuilder.addStatus(status);
          }
          return responseBuilder.build();
        },
        MoreExecutors.directExecutor());
  }

  void enqueueOperation(BulkWriterOperation operation) {
    Preconditions.checkState(
        !committed, "Cannot modify a BulkCommitBatch that has already been committed.");
    boolean added = documents.add(operation.getDocumentReference());
    Preconditions.checkState(added, "Batch should not contain writes to the same document");
    pendingOperations.add(operation);
    currentByteSize += operation.getWireByteSize();
  }

  boolean has(DocumentReference documentReference) {
    return documents.contains(documentReference);
  }
}

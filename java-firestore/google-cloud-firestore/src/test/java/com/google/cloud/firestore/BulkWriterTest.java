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

import static com.google.cloud.firestore.LocalFirestoreHelper.batchWrite;
import static com.google.cloud.firestore.LocalFirestoreHelper.create;
import static com.google.cloud.firestore.LocalFirestoreHelper.delete;
import static com.google.cloud.firestore.LocalFirestoreHelper.map;
import static com.google.cloud.firestore.LocalFirestoreHelper.set;
import static com.google.cloud.firestore.LocalFirestoreHelper.update;
import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.mockito.Mockito.*;

import com.google.api.core.ApiFuture;
import com.google.api.core.ApiFutures;
import com.google.api.core.SettableApiFuture;
import com.google.api.gax.grpc.GrpcStatusCode;
import com.google.api.gax.rpc.ApiException;
import com.google.api.gax.rpc.UnaryCallable;
import com.google.cloud.Timestamp;
import com.google.cloud.firestore.LocalFirestoreHelper.ResponseStubber;
import com.google.cloud.firestore.spi.v1.FirestoreRpc;
import com.google.common.util.concurrent.MoreExecutors;
import com.google.firestore.v1.BatchWriteRequest;
import com.google.firestore.v1.BatchWriteResponse;
import com.google.firestore.v1.RequestOptions;
import com.google.firestore.v1.Value;
import com.google.firestore.v1.Write;
import com.google.protobuf.CodedOutputStream;
import com.google.protobuf.Message;
import com.google.rpc.Code;
import io.grpc.Status;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import javax.annotation.Nonnull;
import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Ignore;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.Timeout;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.ArgumentMatchers;
import org.mockito.Captor;
import org.mockito.Mockito;
import org.mockito.Spy;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class BulkWriterTest {

  public static final ApiFuture<Message> FAILED_FUTURE =
      ApiFutures.immediateFailedFuture(
          new ApiException(
              new IllegalStateException("Mock batchWrite failed in test"),
              GrpcStatusCode.of(Status.Code.UNKNOWN),
              false));

  private static final ApiFuture<Message> RETRYABLE_FAILED_FUTURE =
      ApiFutures.immediateFailedFuture(
          new ApiException(
              new IllegalStateException("Mock batchWrite failed in test"),
              GrpcStatusCode.of(Status.Code.ABORTED),
              true));

  private static final ApiFuture<Message> RESOURCE_EXHAUSTED_FAILED_FUTURE =
      ApiFutures.immediateFailedFuture(
          new ApiException(
              new IllegalStateException("Mock batchWrite failed in test"),
              GrpcStatusCode.of(Status.Code.RESOURCE_EXHAUSTED),
              true));

  @Rule public Timeout timeout = new Timeout(2, TimeUnit.SECONDS);

  private ScheduledExecutorService testExecutor;

  @Spy
  private final FirestoreImpl firestoreMock =
      new FirestoreImpl(
          FirestoreOptions.newBuilder().setProjectId("test-project").build(),
          Mockito.mock(FirestoreRpc.class));

  @Captor private ArgumentCaptor<BatchWriteRequest> batchWriteCapture;

  private BulkWriter bulkWriter;
  private DocumentReference doc1;
  private DocumentReference doc2;

  private ScheduledExecutorService timeoutExecutor;

  public static ApiFuture<BatchWriteResponse> successResponse(int updateTimeSeconds) {
    BatchWriteResponse.Builder response = BatchWriteResponse.newBuilder();
    response.addWriteResultsBuilder().getUpdateTimeBuilder().setSeconds(updateTimeSeconds).build();
    response.addStatusBuilder().build();
    return ApiFutures.immediateFuture(response.build());
  }

  public static ApiFuture<BatchWriteResponse> failedResponse(int code) {
    BatchWriteResponse.Builder response = BatchWriteResponse.newBuilder();
    response.addWriteResultsBuilder().build();
    response.addStatusBuilder().setCode(code).build();
    return ApiFutures.immediateFuture(response.build());
  }

  private ApiFuture<BatchWriteResponse> failedResponse() {
    return failedResponse(Code.DEADLINE_EXCEEDED_VALUE);
  }

  public static ApiFuture<BatchWriteResponse> mergeResponses(
      ApiFuture<BatchWriteResponse>... responses) throws Exception {
    BatchWriteResponse.Builder response = BatchWriteResponse.newBuilder();
    for (ApiFuture<BatchWriteResponse> future : responses) {
      BatchWriteResponse res = future.get();
      response.addStatus(res.getStatus(0));
      response.addWriteResults(res.getWriteResults(0));
    }
    return ApiFutures.immediateFuture(response.build());
  }

  @Before
  public void before() {
    testExecutor = Executors.newSingleThreadScheduledExecutor();

    timeoutExecutor =
        new ScheduledThreadPoolExecutor(1) {
          @Override
          @Nonnull
          public ScheduledFuture<?> schedule(Runnable command, long delay, TimeUnit unit) {
            return super.schedule(command, 0, TimeUnit.MILLISECONDS);
          }
        };

    bulkWriter =
        firestoreMock.bulkWriter(BulkWriterOptions.builder().setExecutor(timeoutExecutor).build());

    doc1 = firestoreMock.document("coll/doc1");
    doc2 = firestoreMock.document("coll/doc2");
  }

  @After
  public void after() throws InterruptedException {
    shutdownScheduledExecutorService(testExecutor);
    shutdownScheduledExecutorService(timeoutExecutor);
  }

  void shutdownScheduledExecutorService(ScheduledExecutorService executorService)
      throws InterruptedException {
    executorService.shutdown();
    // Wait for the executor to finish after each test.
    //
    // This ensures the executor service is shut down properly within the given timeout, and thereby
    // avoids potential hangs caused by lingering threads. Note that if a given thread is terminated
    // because of the timeout, the associated test will fail, which is what we want.
    executorService.awaitTermination(100, TimeUnit.MILLISECONDS);
    assertTrue(executorService.isTerminated());
  }

  @Test
  public void hasSetMethod() throws Exception {
    ResponseStubber responseStubber =
        new ResponseStubber() {
          {
            put(
                batchWrite(set(LocalFirestoreHelper.SINGLE_FIELD_PROTO, "coll/doc1")),
                successResponse(2));
          }
        };
    responseStubber.initializeStub(batchWriteCapture, firestoreMock);

    ApiFuture<WriteResult> result =
        bulkWriter.set(doc1, (Object) LocalFirestoreHelper.SINGLE_FIELD_MAP);
    bulkWriter.close();

    responseStubber.verifyAllRequestsSent();
    assertEquals(Timestamp.ofTimeSecondsAndNanos(2, 0), result.get().getUpdateTime());
  }

  @Test
  public void hasUpdateMethod() throws Exception {
    ResponseStubber responseStubber =
        new ResponseStubber() {
          {
            put(
                batchWrite(
                    update(
                        LocalFirestoreHelper.SINGLE_FIELD_PROTO,
                        Collections.singletonList("foo"),
                        com.google.firestore.v1.Precondition.newBuilder()
                            .setUpdateTime(com.google.protobuf.Timestamp.newBuilder().build())
                            .build(),
                        "coll/doc1")),
                successResponse(2));
          }
        };
    responseStubber.initializeStub(batchWriteCapture, firestoreMock);

    ApiFuture<WriteResult> result =
        bulkWriter.update(
            doc1,
            LocalFirestoreHelper.SINGLE_FIELD_MAP,
            Precondition.updatedAt(Timestamp.ofTimeSecondsAndNanos(0, 0)));
    bulkWriter.flush().get();

    responseStubber.verifyAllRequestsSent();
    assertEquals(Timestamp.ofTimeSecondsAndNanos(2, 0), result.get().getUpdateTime());
  }

  @Test
  public void hasDeleteMethod() throws Exception {
    ResponseStubber responseStubber =
        new ResponseStubber() {
          {
            put(batchWrite(delete("coll/doc1")), successResponse(2));
          }
        };
    responseStubber.initializeStub(batchWriteCapture, firestoreMock);

    ApiFuture<WriteResult> result = bulkWriter.delete(doc1, Precondition.NONE);
    bulkWriter.close();

    responseStubber.verifyAllRequestsSent();
    assertEquals(Timestamp.ofTimeSecondsAndNanos(2, 0), result.get().getUpdateTime());
  }

  @Test
  public void hasCreateMethod() throws Exception {
    ResponseStubber responseStubber =
        new ResponseStubber() {
          {
            put(
                batchWrite(create(LocalFirestoreHelper.SINGLE_FIELD_PROTO, "coll/doc1")),
                successResponse(2));
          }
        };
    responseStubber.initializeStub(batchWriteCapture, firestoreMock);

    ApiFuture<WriteResult> result =
        bulkWriter.create(doc1, (Object) LocalFirestoreHelper.SINGLE_FIELD_MAP);
    bulkWriter.flush().get();

    responseStubber.verifyAllRequestsSent();
    assertEquals(Timestamp.ofTimeSecondsAndNanos(2, 0), result.get().getUpdateTime());
  }

  @Test
  public void surfacesErrors() throws Exception {
    ResponseStubber responseStubber =
        new ResponseStubber() {
          {
            put(
                batchWrite(set(LocalFirestoreHelper.SINGLE_FIELD_PROTO, "coll/doc1")),
                failedResponse());
          }
        };
    responseStubber.initializeStub(batchWriteCapture, firestoreMock);

    ApiFuture<WriteResult> result = bulkWriter.set(doc1, LocalFirestoreHelper.SINGLE_FIELD_MAP);
    bulkWriter.close();

    responseStubber.verifyAllRequestsSent();
    try {
      result.get();
      fail("set() should have failed");
    } catch (Exception e) {
      assertTrue(e.getCause() instanceof BulkWriterException);
      assertEquals(Status.DEADLINE_EXCEEDED, ((BulkWriterException) e.getCause()).getStatus());
    }
  }

  @Test
  public void flushResolvesImmediatelyIfNoWrites() throws Exception {
    bulkWriter.flush().get();
  }

  @Test
  public void addsWritesToNewBatchAfterFlush() throws Exception {
    ResponseStubber responseStubber =
        new ResponseStubber() {
          {
            put(
                batchWrite(create(LocalFirestoreHelper.SINGLE_FIELD_PROTO, "coll/doc1")),
                successResponse(1));
            put(
                batchWrite(
                    set(
                        LocalFirestoreHelper.SINGLE_FIELD_PROTO,
                        Collections.singletonList("foo"),
                        "coll/doc2")),
                successResponse(2));
          }
        };
    responseStubber.initializeStub(batchWriteCapture, firestoreMock);

    ApiFuture<WriteResult> result1 = bulkWriter.create(doc1, LocalFirestoreHelper.SINGLE_FIELD_MAP);
    bulkWriter.flush();
    ApiFuture<WriteResult> result2 =
        bulkWriter.set(doc2, LocalFirestoreHelper.SINGLE_FIELD_MAP, SetOptions.merge());
    bulkWriter.close();

    responseStubber.verifyAllRequestsSent();
    assertEquals(Timestamp.ofTimeSecondsAndNanos(1, 0), result1.get().getUpdateTime());
    assertEquals(Timestamp.ofTimeSecondsAndNanos(2, 0), result2.get().getUpdateTime());
  }

  @Test
  public void cannotCallMethodsAfterClose() throws Exception {
    String expected = "BulkWriter has already been closed.";
    bulkWriter.close();
    try {
      bulkWriter.set(doc1, LocalFirestoreHelper.SINGLE_FIELD_MAP);
      fail("set() should have failed");
    } catch (Exception e) {
      assertEquals(expected, e.getMessage());
    }
    try {
      bulkWriter.create(doc1, LocalFirestoreHelper.SINGLE_FIELD_MAP);
      fail("create() should have failed");
    } catch (Exception e) {
      assertEquals(expected, e.getMessage());
    }
    try {
      bulkWriter.update(doc1, LocalFirestoreHelper.SINGLE_FIELD_MAP);
      fail("update() should have failed");
    } catch (Exception e) {
      assertEquals(expected, e.getMessage());
    }
    try {
      bulkWriter.delete(doc1);
      fail("delete() should have failed");
    } catch (Exception e) {
      assertEquals(expected, e.getMessage());
    }
    try {
      bulkWriter.flush();
      fail("flush() should have failed");
    } catch (Exception e) {
      assertEquals(expected, e.getMessage());
    }
    // Close is idempotent and can be called multiple time.
    bulkWriter.close();
  }

  @Test
  public void closeWillShutdownExecutor() throws Exception {
    // We ONLY shutdown executor when the executor was created within the BulkWriter.
    // To simulate this, we set the autoShutdownBulkWriterExecutor field to true.
    bulkWriter.autoShutdownBulkWriterExecutor = true;

    assertFalse(timeoutExecutor.isShutdown());
    bulkWriter.close();
    assertTrue(timeoutExecutor.isShutdown());
  }

  @Test
  public void sendsWritesToSameDocInDifferentBatches() throws Exception {
    ResponseStubber responseStubber =
        new ResponseStubber() {
          {
            put(
                batchWrite(set(LocalFirestoreHelper.SINGLE_FIELD_PROTO, "coll/doc1")),
                successResponse(1));
            put(
                batchWrite(
                    update(
                        map(
                            "foo",
                            Value.newBuilder().setStringValue("bar").build(),
                            "boo",
                            Value.newBuilder().setStringValue("far").build()),
                        Arrays.asList("boo", "foo"),
                        com.google.firestore.v1.Precondition.newBuilder().setExists(true).build(),
                        "coll/doc1")),
                successResponse(2));
          }
        };
    responseStubber.initializeStub(batchWriteCapture, firestoreMock);

    // Create another document reference pointing to the same document.
    DocumentReference sameDoc = firestoreMock.document(doc1.getPath());
    ApiFuture<WriteResult> result1 = bulkWriter.set(doc1, LocalFirestoreHelper.SINGLE_FIELD_MAP);
    ApiFuture<WriteResult> result2 = bulkWriter.update(sameDoc, "foo", "bar", "boo", "far");
    bulkWriter.close();

    assertEquals(Timestamp.ofTimeSecondsAndNanos(1, 0), result1.get().getUpdateTime());
    assertEquals(Timestamp.ofTimeSecondsAndNanos(2, 0), result2.get().getUpdateTime());

    responseStubber.verifyAllRequestsSent();
  }

  @Test
  public void sendWritesToDifferentDocsInSameBatch() throws Exception {
    ResponseStubber responseStubber =
        new ResponseStubber() {
          {
            put(
                batchWrite(
                    set(LocalFirestoreHelper.SINGLE_FIELD_PROTO, "coll/doc1"),
                    update(LocalFirestoreHelper.SINGLE_FIELD_PROTO, "coll/doc2")),
                mergeResponses(successResponse(1), successResponse(2)));
          }
        };
    responseStubber.initializeStub(batchWriteCapture, firestoreMock);

    ApiFuture<WriteResult> result1 = bulkWriter.set(doc1, LocalFirestoreHelper.SINGLE_FIELD_MAP);
    ApiFuture<WriteResult> result2 = bulkWriter.update(doc2, LocalFirestoreHelper.SINGLE_FIELD_MAP);
    bulkWriter.close();

    responseStubber.verifyAllRequestsSent();
    assertEquals(Timestamp.ofTimeSecondsAndNanos(1, 0), result1.get().getUpdateTime());
    assertEquals(Timestamp.ofTimeSecondsAndNanos(2, 0), result2.get().getUpdateTime());
  }

  @Test
  public void buffersSubsequentOpsAfterReachingMaxPendingOpCount() throws Exception {
    ResponseStubber responseStubber =
        new ResponseStubber() {
          {
            put(
                batchWrite(
                    set(LocalFirestoreHelper.SINGLE_FIELD_PROTO, "coll/doc1"),
                    set(LocalFirestoreHelper.SINGLE_FIELD_PROTO, "coll/doc2"),
                    set(LocalFirestoreHelper.SINGLE_FIELD_PROTO, "coll/doc3")),
                mergeResponses(
                    successResponse(1),
                    successResponse(2),
                    failedResponse(Code.FAILED_PRECONDITION_VALUE)));
            put(
                batchWrite(
                    set(LocalFirestoreHelper.SINGLE_FIELD_PROTO, "coll/doc4"),
                    set(LocalFirestoreHelper.SINGLE_FIELD_PROTO, "coll/doc5")),
                mergeResponses(successResponse(4), successResponse(5)));
          }
        };
    responseStubber.initializeStub(batchWriteCapture, firestoreMock);

    bulkWriter.setMaxPendingOpCount(3);
    bulkWriter.set(doc1, LocalFirestoreHelper.SINGLE_FIELD_MAP);
    bulkWriter.set(doc2, LocalFirestoreHelper.SINGLE_FIELD_MAP);
    bulkWriter.set(firestoreMock.document("coll/doc3"), LocalFirestoreHelper.SINGLE_FIELD_MAP);
    bulkWriter.set(firestoreMock.document("coll/doc4"), LocalFirestoreHelper.SINGLE_FIELD_MAP);
    assertEquals(1, bulkWriter.getBufferedOperationsCount());
    bulkWriter.set(firestoreMock.document("coll/doc5"), LocalFirestoreHelper.SINGLE_FIELD_MAP);
    assertEquals(2, bulkWriter.getBufferedOperationsCount());
    bulkWriter.close();
    responseStubber.verifyAllRequestsSent();
  }

  @Test
  public void runsSuccessHandler() throws Exception {
    ResponseStubber responseStubber =
        new ResponseStubber() {
          {
            put(
                batchWrite(
                    create(LocalFirestoreHelper.SINGLE_FIELD_PROTO, "coll/doc1"),
                    set(LocalFirestoreHelper.SINGLE_FIELD_PROTO, "coll/doc2"),
                    update(LocalFirestoreHelper.SINGLE_FIELD_PROTO, "coll/doc3"),
                    delete("coll/doc4")),
                mergeResponses(
                    successResponse(1),
                    successResponse(2),
                    successResponse(3),
                    successResponse(4)));
          }
        };
    responseStubber.initializeStub(batchWriteCapture, firestoreMock);

    final List<Integer> writeResults = new ArrayList();
    DocumentReference doc3 = firestoreMock.document("coll/doc3");
    DocumentReference doc4 = firestoreMock.document("coll/doc4");
    bulkWriter.addWriteResultListener(
        (documentReference, result) -> writeResults.add((int) result.getUpdateTime().getSeconds()));
    bulkWriter.create(doc1, LocalFirestoreHelper.SINGLE_FIELD_MAP);
    bulkWriter.set(doc2, LocalFirestoreHelper.SINGLE_FIELD_MAP);
    bulkWriter.update(doc3, LocalFirestoreHelper.SINGLE_FIELD_MAP);
    bulkWriter.delete(doc4);
    bulkWriter.close();
    assertArrayEquals(new Integer[] {1, 2, 3, 4}, writeResults.toArray());
  }

  @Test
  public void retriesFailedOperationsWithGlobalErrorCallback() throws Exception {
    ResponseStubber responseStubber =
        new ResponseStubber() {
          {
            put(
                batchWrite(
                    create(LocalFirestoreHelper.SINGLE_FIELD_PROTO, "coll/doc1"),
                    set(LocalFirestoreHelper.SINGLE_FIELD_PROTO, "coll/doc2"),
                    update(LocalFirestoreHelper.SINGLE_FIELD_PROTO, "coll/doc3"),
                    delete("coll/doc4")),
                mergeResponses(
                    successResponse(1),
                    failedResponse(Code.INTERNAL_VALUE),
                    failedResponse(Code.INTERNAL_VALUE),
                    failedResponse(Code.INTERNAL_VALUE)));
            put(
                batchWrite(
                    set(LocalFirestoreHelper.SINGLE_FIELD_PROTO, "coll/doc2"),
                    update(LocalFirestoreHelper.SINGLE_FIELD_PROTO, "coll/doc3"),
                    delete("coll/doc4")),
                mergeResponses(successResponse(2), successResponse(3), successResponse(4)));
          }
        };
    responseStubber.initializeStub(batchWriteCapture, firestoreMock);

    final List<Integer> writeResults = new ArrayList<>();
    final List<String> operations = new ArrayList<>();
    DocumentReference doc3 = firestoreMock.document("coll/doc3");
    DocumentReference doc4 = firestoreMock.document("coll/doc4");
    Executor userCallbackExecutor = Executors.newSingleThreadExecutor();
    bulkWriter.addWriteErrorListener(
        userCallbackExecutor,
        error -> {
          operations.add(error.getOperationType().name());
          return true;
        });
    bulkWriter.addWriteResultListener(
        (documentReference, result) -> {
          operations.add("SUCCESS");
          writeResults.add((int) result.getUpdateTime().getSeconds());
        });
    bulkWriter.create(doc1, LocalFirestoreHelper.SINGLE_FIELD_MAP);
    bulkWriter.set(doc2, LocalFirestoreHelper.SINGLE_FIELD_MAP);
    bulkWriter.update(doc3, LocalFirestoreHelper.SINGLE_FIELD_MAP);
    bulkWriter.delete(doc4);
    bulkWriter.close();
    assertArrayEquals(new Integer[] {1, 2, 3, 4}, writeResults.toArray());
    assertArrayEquals(
        new String[] {"SUCCESS", "SET", "UPDATE", "DELETE", "SUCCESS", "SUCCESS", "SUCCESS"},
        operations.toArray());
  }

  @Test
  public void errorSurfacedEvenWithRetryFunction() throws Exception {
    ResponseStubber responseStubber =
        new ResponseStubber() {
          {
            put(
                batchWrite(update(LocalFirestoreHelper.SINGLE_FIELD_PROTO, "coll/doc1")),
                failedResponse(Code.INTERNAL_VALUE));
          }
        };
    responseStubber.initializeStub(batchWriteCapture, firestoreMock);

    final boolean[] errorListenerCalled = {false};
    bulkWriter.addWriteErrorListener(
        error -> {
          errorListenerCalled[0] = true;
          assertEquals(Status.INTERNAL, error.getStatus());
          return false;
        });

    ApiFuture<WriteResult> result = bulkWriter.update(doc1, FieldPath.of("foo"), "bar");
    bulkWriter.close();
    assertTrue(errorListenerCalled[0]);
    try {
      result.get();
      fail("Operation should have failed in test");
    } catch (Exception e) {
      assertEquals(Status.INTERNAL, ((BulkWriterException) e.getCause()).getStatus());
    }
  }

  @Test
  public void surfacesExceptionsThrownByUserProvidedErrorListener() throws Exception {
    ResponseStubber responseStubber =
        new ResponseStubber() {
          {
            put(
                batchWrite(set(LocalFirestoreHelper.SINGLE_FIELD_PROTO, "coll/doc1")),
                failedResponse(Code.INTERNAL_VALUE));
          }
        };
    responseStubber.initializeStub(batchWriteCapture, firestoreMock);

    bulkWriter.addWriteErrorListener(
        error -> {
          throw new UnsupportedOperationException("Test code threw UnsupportedOperationException");
        });

    ApiFuture<WriteResult> result = bulkWriter.set(doc1, LocalFirestoreHelper.SINGLE_FIELD_MAP);
    bulkWriter.close();
    try {
      result.get();
      fail("Operation should have failed in test");
    } catch (Exception e) {
      assertTrue(e.getMessage().contains("Test code threw UnsupportedOperationException"));
    }
  }

  @Test
  public void writeFailsIfUserProvidedSuccessListenerFails() throws Exception {
    ResponseStubber responseStubber =
        new ResponseStubber() {
          {
            put(
                batchWrite(
                    update(
                        LocalFirestoreHelper.SINGLE_FIELD_PROTO,
                        Collections.singletonList("foo"),
                        com.google.firestore.v1.Precondition.newBuilder()
                            .setUpdateTime(com.google.protobuf.Timestamp.newBuilder().build())
                            .build(),
                        "coll/doc1")),
                successResponse(1));
          }
        };
    responseStubber.initializeStub(batchWriteCapture, firestoreMock);

    bulkWriter.addWriteResultListener(
        (documentReference, result) -> {
          throw new UnsupportedOperationException("Test code threw UnsupportedOperationException");
        });

    ApiFuture<WriteResult> result =
        bulkWriter.update(
            doc1, Precondition.updatedAt(Timestamp.ofTimeSecondsAndNanos(0, 0)), "foo", "bar");
    bulkWriter.close();
    try {
      result.get();
      fail("Operation should have failed in test");
    } catch (Exception e) {
      assertTrue(e.getMessage().contains("Test code threw UnsupportedOperationException"));
    }
  }

  @Test
  public void cannotChangeExecutorOnceWriteEnqueued() throws Exception {
    ResponseStubber responseStubber =
        new ResponseStubber() {
          {
            put(
                batchWrite(set(LocalFirestoreHelper.SINGLE_FIELD_PROTO, "coll/doc1")),
                successResponse(2));
          }
        };
    responseStubber.initializeStub(batchWriteCapture, firestoreMock);
    bulkWriter.set(doc1, LocalFirestoreHelper.SINGLE_FIELD_MAP);
    try {
      bulkWriter.addWriteResultListener(
          MoreExecutors.directExecutor(), (documentReference, result) -> {});
      fail("Operation should have failed in test");
    } catch (Exception e) {
      assertTrue(
          e.getMessage().contains("The executor cannot be changed once writes have been enqueued"));
    }

    try {
      bulkWriter.addWriteErrorListener(MoreExecutors.directExecutor(), error -> false);
      fail("Operation should have failed in test");
    } catch (Exception e) {
      assertTrue(
          e.getMessage().contains("The executor cannot be changed once writes have been enqueued"));
    }

    bulkWriter.close();
  }

  @Test
  public void retriesMultipleTimes() throws Exception {
    ResponseStubber responseStubber =
        new ResponseStubber() {
          {
            put(
                batchWrite(set(LocalFirestoreHelper.SINGLE_FIELD_PROTO, "coll/doc1")),
                failedResponse(Code.INTERNAL_VALUE));
            put(
                batchWrite(set(LocalFirestoreHelper.SINGLE_FIELD_PROTO, "coll/doc1")),
                failedResponse(Code.INTERNAL_VALUE));
            put(
                batchWrite(set(LocalFirestoreHelper.SINGLE_FIELD_PROTO, "coll/doc1")),
                failedResponse(Code.INTERNAL_VALUE));
            put(
                batchWrite(set(LocalFirestoreHelper.SINGLE_FIELD_PROTO, "coll/doc1")),
                successResponse(1));
          }
        };
    responseStubber.initializeStub(batchWriteCapture, firestoreMock);

    bulkWriter.addWriteErrorListener(error -> true);

    ApiFuture<WriteResult> result1 = bulkWriter.set(doc1, LocalFirestoreHelper.SINGLE_FIELD_MAP);
    bulkWriter.close();
    assertEquals(Timestamp.ofTimeSecondsAndNanos(1, 0), result1.get().getUpdateTime());
  }

  @Test
  public void retriesWithSmallerBatchSize() throws Exception {

    final List<Write> writes = new ArrayList<>();
    final List<ApiFuture<BatchWriteResponse>> successResponses = new ArrayList<>();
    final List<ApiFuture<BatchWriteResponse>> failedResponses = new ArrayList<>();
    for (int i = 0; i < 15; i++) {
      writes.add(set(LocalFirestoreHelper.SINGLE_FIELD_PROTO, "coll/doc" + i));
      failedResponses.add(failedResponse(Code.ABORTED_VALUE));
      successResponses.add(successResponse(1));
    }

    ResponseStubber responseStubber =
        new ResponseStubber() {
          {
            put(
                batchWrite(writes.toArray(new Write[0])),
                mergeResponses(failedResponses.toArray(new ApiFuture[0])));
            put(
                batchWrite(
                    writes.subList(0, BulkWriter.RETRY_MAX_BATCH_SIZE).toArray(new Write[0])),
                mergeResponses(successResponses.subList(0, 10).toArray(new ApiFuture[0])));
            put(
                batchWrite(
                    writes.subList(BulkWriter.RETRY_MAX_BATCH_SIZE, 15).toArray(new Write[0])),
                mergeResponses(successResponses.subList(10, 15).toArray(new ApiFuture[0])));
          }
        };
    responseStubber.initializeStub(batchWriteCapture, firestoreMock);

    for (int i = 0; i < 15; i++) {
      bulkWriter.set(firestoreMock.document("coll/doc" + i), LocalFirestoreHelper.SINGLE_FIELD_MAP);
    }
    bulkWriter.close();
  }

  @Test
  public void retryResolvesBeforeFlush() throws Exception {
    ResponseStubber responseStubber =
        new ResponseStubber() {
          {
            put(
                batchWrite(set(LocalFirestoreHelper.SINGLE_FIELD_PROTO, "coll/doc1")),
                failedResponse(Code.INTERNAL_VALUE));
            put(
                batchWrite(set(LocalFirestoreHelper.SINGLE_FIELD_PROTO, "coll/doc1")),
                successResponse(1));
          }
        };
    responseStubber.initializeStub(batchWriteCapture, firestoreMock);

    // Use separate futures to track listener completion since the callbacks are run on a different
    // thread than the BulkWriter operations.
    final SettableApiFuture<Void> flushComplete = SettableApiFuture.create();

    final List<String> operations = new ArrayList<>();
    bulkWriter.addWriteErrorListener(testExecutor, error -> true);
    bulkWriter.addWriteResultListener(testExecutor, (reference, result) -> operations.add("DOC"));

    bulkWriter.set(doc1, LocalFirestoreHelper.SINGLE_FIELD_MAP);
    bulkWriter
        .flush()
        .addListener(
            () -> {
              operations.add("FLUSH");
              flushComplete.set(null);
            },
            testExecutor);
    flushComplete.get();

    assertArrayEquals(new String[] {"DOC", "FLUSH"}, operations.toArray());
  }

  @Test
  public void returnsTheErrorIfNoRetrySpecified() throws Exception {
    ResponseStubber responseStubber =
        new ResponseStubber() {
          {
            put(
                batchWrite(set(LocalFirestoreHelper.SINGLE_FIELD_PROTO, "coll/doc1")),
                failedResponse(Code.INTERNAL_VALUE));
            put(
                batchWrite(set(LocalFirestoreHelper.SINGLE_FIELD_PROTO, "coll/doc1")),
                failedResponse(Code.INTERNAL_VALUE));
            put(
                batchWrite(set(LocalFirestoreHelper.SINGLE_FIELD_PROTO, "coll/doc1")),
                failedResponse(Code.INTERNAL_VALUE));
            put(
                batchWrite(set(LocalFirestoreHelper.SINGLE_FIELD_PROTO, "coll/doc1")),
                failedResponse(Code.INTERNAL_VALUE));
          }
        };
    responseStubber.initializeStub(batchWriteCapture, firestoreMock);

    bulkWriter.addWriteErrorListener(error -> error.getFailedAttempts() < 3);

    ApiFuture<WriteResult> result1 = bulkWriter.set(doc1, LocalFirestoreHelper.SINGLE_FIELD_MAP);
    bulkWriter.close();
    try {
      result1.get();
      fail("Operation should have failed");
    } catch (Exception e) {
      assertEquals(Status.INTERNAL, ((BulkWriterException) e.getCause()).getStatus());
    }
  }

  @Test
  public void sendBatchesWhenSizeLimitIsReached() throws Exception {
    ResponseStubber responseStubber =
        new ResponseStubber() {
          {
            put(
                batchWrite(
                    set(LocalFirestoreHelper.SINGLE_FIELD_PROTO, "coll/doc1"),
                    update(
                        LocalFirestoreHelper.SINGLE_FIELD_PROTO,
                        Collections.singletonList("foo"),
                        com.google.firestore.v1.Precondition.newBuilder()
                            .setUpdateTime(com.google.protobuf.Timestamp.newBuilder().build())
                            .build(),
                        "coll/doc2"),
                    create(LocalFirestoreHelper.SINGLE_FIELD_PROTO, "coll/doc3")),
                mergeResponses(successResponse(1), successResponse(2), successResponse(3)));
          }
        };
    responseStubber.initializeStub(batchWriteCapture, firestoreMock);

    bulkWriter.setMaxBatchSize(3);
    ApiFuture<WriteResult> result1 = bulkWriter.set(doc1, LocalFirestoreHelper.SINGLE_FIELD_MAP);
    ApiFuture<WriteResult> result2 =
        bulkWriter.update(
            doc2,
            Precondition.updatedAt(Timestamp.ofTimeSecondsAndNanos(0, 0)),
            FieldPath.of("foo"),
            "bar");
    ApiFuture<WriteResult> result3 =
        bulkWriter.create(
            firestoreMock.document("coll/doc3"), LocalFirestoreHelper.SINGLE_FIELD_MAP);

    // The 4th write should not be sent because it should be in a new batch.
    bulkWriter.delete(firestoreMock.document("coll/doc4"));

    assertEquals(Timestamp.ofTimeSecondsAndNanos(1, 0), result1.get().getUpdateTime());
    assertEquals(Timestamp.ofTimeSecondsAndNanos(2, 0), result2.get().getUpdateTime());
    assertEquals(Timestamp.ofTimeSecondsAndNanos(3, 0), result3.get().getUpdateTime());
  }

  @Test
  public void retriesIndividualWritesThatFailWithAbortedOrUnavailable() throws Exception {
    ResponseStubber responseStubber =
        new ResponseStubber() {
          {
            put(
                batchWrite(
                    set(LocalFirestoreHelper.SINGLE_FIELD_PROTO, "coll/doc1"),
                    set(LocalFirestoreHelper.UPDATED_FIELD_PROTO, "coll/doc2"),
                    set(LocalFirestoreHelper.SINGLE_FIELD_PROTO, "coll/doc3")),
                mergeResponses(
                    failedResponse(),
                    failedResponse(Code.UNAVAILABLE_VALUE),
                    failedResponse(Code.ABORTED_VALUE)));
            put(
                batchWrite(
                    set(LocalFirestoreHelper.UPDATED_FIELD_PROTO, "coll/doc2"),
                    set(LocalFirestoreHelper.SINGLE_FIELD_PROTO, "coll/doc3")),
                mergeResponses(successResponse(2), failedResponse(Code.ABORTED_VALUE)));
            put(
                batchWrite(set(LocalFirestoreHelper.SINGLE_FIELD_PROTO, "coll/doc3")),
                successResponse(3));
          }
        };
    responseStubber.initializeStub(batchWriteCapture, firestoreMock);

    // Test writes to the same document in order to verify that retry logic unaffected by document
    // key.
    ApiFuture<WriteResult> result1 = bulkWriter.set(doc1, LocalFirestoreHelper.SINGLE_FIELD_MAP);
    ApiFuture<WriteResult> result2 = bulkWriter.set(doc2, LocalFirestoreHelper.UPDATED_FIELD_MAP);
    ApiFuture<WriteResult> result3 =
        bulkWriter.set(firestoreMock.document("coll/doc3"), LocalFirestoreHelper.SINGLE_FIELD_MAP);
    bulkWriter.close();

    try {
      result1.get();
      fail("set() should have failed");
    } catch (Exception e) {
      assertTrue(e.getCause() instanceof BulkWriterException);
      assertEquals(Status.DEADLINE_EXCEEDED, ((BulkWriterException) e.getCause()).getStatus());
    }
    assertEquals(Timestamp.ofTimeSecondsAndNanos(2, 0), result2.get().getUpdateTime());
    assertEquals(Timestamp.ofTimeSecondsAndNanos(3, 0), result3.get().getUpdateTime());

    responseStubber.verifyAllRequestsSent();
  }

  @Test
  public void writesCompleteInCorrectOrderBeforeFlush() throws Exception {
    ResponseStubber responseStubber =
        new ResponseStubber() {
          {
            put(
                batchWrite(
                    set(
                        LocalFirestoreHelper.SINGLE_FIELD_PROTO,
                        Collections.singletonList("foo"),
                        "coll/doc1"),
                    set(LocalFirestoreHelper.SINGLE_FIELD_PROTO, "coll/doc2")),
                mergeResponses(successResponse(1), failedResponse(Code.ABORTED_VALUE)));
            put(
                batchWrite(set(LocalFirestoreHelper.SINGLE_FIELD_PROTO, "coll/doc2")),
                successResponse(2));
          }
        };
    responseStubber.initializeStub(batchWriteCapture, firestoreMock);
    final List<String> completions = new ArrayList<>();
    final SettableApiFuture<Void> flushComplete = SettableApiFuture.create();

    bulkWriter
        .set(doc1, (Object) LocalFirestoreHelper.SINGLE_FIELD_MAP, SetOptions.merge())
        .addListener(() -> completions.add("doc1"), testExecutor);
    bulkWriter
        .set(doc2, LocalFirestoreHelper.SINGLE_FIELD_MAP)
        .addListener(() -> completions.add("doc2"), testExecutor);

    ApiFuture<Void> flush = bulkWriter.flush();
    flush.addListener(
        () -> {
          completions.add("flush");
          flushComplete.set(null);
        },
        testExecutor);

    flushComplete.get();
    assertEquals("doc1", completions.get(0));
    assertEquals("doc2", completions.get(1));
    assertEquals("flush", completions.get(2));
  }

  @Test
  public void flushCompletesWhenAllWritesComplete() throws Exception {
    ResponseStubber responseStubber =
        new ResponseStubber() {
          {
            put(
                batchWrite(
                    set(LocalFirestoreHelper.SINGLE_FIELD_PROTO, "coll/doc1"),
                    set(LocalFirestoreHelper.SINGLE_FIELD_PROTO, "coll/doc2"),
                    set(LocalFirestoreHelper.SINGLE_FIELD_PROTO, "coll/doc3")),
                mergeResponses(failedResponse(), successResponse(1), successResponse(1)));
          }
        };
    responseStubber.initializeStub(batchWriteCapture, firestoreMock);

    ApiFuture<WriteResult> result1 = bulkWriter.set(doc1, LocalFirestoreHelper.SINGLE_FIELD_MAP);
    ApiFuture<WriteResult> result2 = bulkWriter.set(doc2, LocalFirestoreHelper.SINGLE_FIELD_MAP);
    ApiFuture<WriteResult> result3 =
        bulkWriter.set(firestoreMock.document("coll/doc3"), LocalFirestoreHelper.SINGLE_FIELD_MAP);
    ApiFuture<Void> flush = bulkWriter.flush();
    try {
      result1.get();
    } catch (ExecutionException e) {
      // Ignore
    }
    result2.get();
    result3.get();
    // `flush()` should now be complete, but it might resolve a tick later since we wrap flush
    // in another future to suppress any errors.
    flush.get(100, TimeUnit.MILLISECONDS);
  }

  @Test
  public void doesNotSendBatchesIfDoingSoExceedsRateLimit() throws Exception {
    // This future is completed when the BulkWriter schedules a timeout. This test waits on the
    // future at the end of the test to ensure that the timeout was called.
    final SettableApiFuture<Void> timeoutCalledFuture = SettableApiFuture.create();

    final ScheduledExecutorService customExecutor =
        new ScheduledThreadPoolExecutor(1) {
          @Override
          @Nonnull
          public ScheduledFuture<?> schedule(Runnable command, long delay, TimeUnit unit) {
            if (delay > 0) {
              timeoutCalledFuture.set(null);
            }
            return super.schedule(command, 0, TimeUnit.MILLISECONDS);
          }
        };

    // Stub responses for the BulkWriter batches.
    ResponseStubber responseStubber =
        new ResponseStubber() {
          {
            put(
                batchWrite(set(LocalFirestoreHelper.SINGLE_FIELD_PROTO, "coll/doc")),
                successResponse(5));
          }
        };
    responseStubber.initializeStub(batchWriteCapture, firestoreMock);
    BulkWriter bulkWriter =
        firestoreMock.bulkWriter(
            BulkWriterOptions.builder()
                .setInitialOpsPerSecond(5)
                .setExecutor(customExecutor)
                .build());

    for (int i = 0; i < 600; ++i) {
      bulkWriter.set(firestoreMock.document("coll/doc"), LocalFirestoreHelper.SINGLE_FIELD_MAP);
    }
    bulkWriter.flush();
    timeoutCalledFuture.get();
    shutdownScheduledExecutorService(customExecutor);
  }

  @Test
  public void flushSucceedsEvenIfBulkCommitFails() throws Exception {
    doReturn(FAILED_FUTURE)
        .when(firestoreMock)
        .sendRequest(
            batchWriteCapture.capture(),
            ArgumentMatchers.<UnaryCallable<BatchWriteRequest, BatchWriteResponse>>any());
    bulkWriter.set(doc1, LocalFirestoreHelper.SINGLE_FIELD_MAP);
    bulkWriter.set(doc2, LocalFirestoreHelper.SINGLE_FIELD_MAP);
    bulkWriter.flush().get();
  }

  @Test
  public void closeSucceedsEvenIfBulkCommitFails() throws Exception {
    doReturn(FAILED_FUTURE)
        .when(firestoreMock)
        .sendRequest(
            batchWriteCapture.capture(),
            ArgumentMatchers.<UnaryCallable<BatchWriteRequest, BatchWriteResponse>>any());
    bulkWriter.set(doc1, LocalFirestoreHelper.SINGLE_FIELD_MAP);
    bulkWriter.set(doc2, LocalFirestoreHelper.SINGLE_FIELD_MAP);
    bulkWriter.close();
  }

  @Test
  public void individualWritesErrorIfBulkCommitFails() throws Exception {
    doReturn(FAILED_FUTURE)
        .when(firestoreMock)
        .sendRequest(
            batchWriteCapture.capture(),
            ArgumentMatchers.<UnaryCallable<BatchWriteRequest, BatchWriteResponse>>any());
    int opCount = 0;
    ApiFuture<WriteResult> result1 = bulkWriter.set(doc1, LocalFirestoreHelper.SINGLE_FIELD_MAP);
    ApiFuture<WriteResult> result2 = bulkWriter.set(doc2, LocalFirestoreHelper.SINGLE_FIELD_MAP);
    bulkWriter.close();

    for (ApiFuture<WriteResult> result : Arrays.asList(result1, result2)) {
      try {
        result.get();
      } catch (Exception e) {
        assertTrue(e.getMessage().contains("Mock batchWrite failed in test"));
        ++opCount;
      }
    }
    assertEquals(2, opCount);
  }

  @Test
  public void individualWritesErrorIfBulkCommitFailsWithNonFirestoreException() throws Exception {
    doReturn(FAILED_FUTURE)
        .when(firestoreMock)
        .sendRequest(
            batchWriteCapture.capture(),
            ArgumentMatchers.<UnaryCallable<BatchWriteRequest, BatchWriteResponse>>any());
    int opCount = 0;
    ApiFuture<WriteResult> result1 = bulkWriter.set(doc1, LocalFirestoreHelper.SINGLE_FIELD_MAP);
    ApiFuture<WriteResult> result2 = bulkWriter.set(doc2, LocalFirestoreHelper.SINGLE_FIELD_MAP);
    bulkWriter.close();

    for (ApiFuture<WriteResult> result : Arrays.asList(result1, result2)) {
      try {
        result.get();
      } catch (Exception e) {
        assertTrue(
            e.getMessage()
                .contains("java.lang.IllegalStateException: Mock batchWrite failed in test"));
        ++opCount;
      }
    }
    assertEquals(2, opCount);
  }

  @Test
  public void retriesWritesWhenBatchWriteFailsWithRetryableError() throws Exception {
    doReturn(RETRYABLE_FAILED_FUTURE)
        .doReturn(RETRYABLE_FAILED_FUTURE)
        .doReturn(RETRYABLE_FAILED_FUTURE)
        .doReturn(successResponse(3))
        .when(firestoreMock)
        .sendRequest(
            batchWriteCapture.capture(),
            ArgumentMatchers.<UnaryCallable<BatchWriteRequest, BatchWriteResponse>>any());

    ApiFuture<WriteResult> result = bulkWriter.set(doc1, LocalFirestoreHelper.SINGLE_FIELD_MAP);
    bulkWriter.close();

    assertEquals(Timestamp.ofTimeSecondsAndNanos(3, 0), result.get().getUpdateTime());
  }

  @Test
  public void failsWritesAfterAllRetryAttemptsFail() throws Exception {
    final int[] retryAttempts = {0};
    final int[] scheduleWithDelayCount = {0};
    final ScheduledExecutorService customExecutor =
        new ScheduledThreadPoolExecutor(1) {
          @Override
          @Nonnull
          public ScheduledFuture<?> schedule(Runnable command, long delay, TimeUnit unit) {
            if (delay > 0) {
              int expected =
                  (int)
                      (BulkWriterOperation.DEFAULT_BACKOFF_INITIAL_DELAY_MS
                          * Math.pow(1.5, retryAttempts[0] - 1));

              assertTrue(delay >= (1 - BulkWriter.DEFAULT_JITTER_FACTOR) * expected);
              assertTrue(delay <= (1 + BulkWriter.DEFAULT_JITTER_FACTOR) * expected);
              scheduleWithDelayCount[0]++;
            }
            return super.schedule(command, 0, TimeUnit.MILLISECONDS);
          }
        };

    doAnswer(
            mock -> {
              retryAttempts[0]++;
              return RETRYABLE_FAILED_FUTURE;
            })
        .when(firestoreMock)
        .sendRequest(
            batchWriteCapture.capture(),
            ArgumentMatchers.<UnaryCallable<BatchWriteRequest, BatchWriteResponse>>any());

    bulkWriter =
        firestoreMock.bulkWriter(BulkWriterOptions.builder().setExecutor(customExecutor).build());
    ApiFuture<WriteResult> result = bulkWriter.set(doc1, LocalFirestoreHelper.SINGLE_FIELD_MAP);
    bulkWriter.flush().get();

    try {
      result.get();
      Assert.fail("Expected set() operation to fail");
    } catch (Exception e) {
      assertTrue(e.getMessage().contains("Mock batchWrite failed in test"));
      assertEquals(BulkWriter.MAX_RETRY_ATTEMPTS + 1, retryAttempts[0]);
      // The first attempt should not have a delay.
      assertEquals(BulkWriter.MAX_RETRY_ATTEMPTS, scheduleWithDelayCount[0]);
    } finally {
      shutdownScheduledExecutorService(customExecutor);
    }
  }

  @Test
  public void appliesMaxBackoffOnRetriesForResourceExhausted() throws Exception {
    final int[] retryAttempts = {0};
    final int[] scheduleWithDelayCount = {0};
    final ScheduledExecutorService customExecutor =
        new ScheduledThreadPoolExecutor(1) {
          @Override
          @Nonnull
          public ScheduledFuture<?> schedule(Runnable command, long delay, TimeUnit unit) {
            if (delay > 0) {
              assertTrue(
                  delay
                      >= (1 - BulkWriter.DEFAULT_JITTER_FACTOR)
                          * BulkWriterOperation.DEFAULT_BACKOFF_MAX_DELAY_MS);
              assertTrue(
                  delay
                      <= (1 + BulkWriter.DEFAULT_JITTER_FACTOR)
                          * BulkWriterOperation.DEFAULT_BACKOFF_MAX_DELAY_MS);
              scheduleWithDelayCount[0]++;
            }
            return super.schedule(command, 0, TimeUnit.MILLISECONDS);
          }
        };

    doAnswer(
            mock -> {
              retryAttempts[0]++;
              return RESOURCE_EXHAUSTED_FAILED_FUTURE;
            })
        .when(firestoreMock)
        .sendRequest(
            batchWriteCapture.capture(),
            ArgumentMatchers.<UnaryCallable<BatchWriteRequest, BatchWriteResponse>>any());

    bulkWriter =
        firestoreMock.bulkWriter(BulkWriterOptions.builder().setExecutor(customExecutor).build());
    bulkWriter.addWriteErrorListener(error -> error.getFailedAttempts() < 5);

    ApiFuture<WriteResult> result = bulkWriter.create(doc1, LocalFirestoreHelper.SINGLE_FIELD_MAP);
    bulkWriter.flush().get();

    try {
      result.get();
      Assert.fail("Expected create() operation to fail");
    } catch (Exception e) {
      assertTrue(e.getMessage().contains("Mock batchWrite failed in test"));
      assertEquals(5, retryAttempts[0]);
      // The first attempt should not have a delay.
      assertEquals(4, scheduleWithDelayCount[0]);
    } finally {
      shutdownScheduledExecutorService(customExecutor);
    }
  }

  @Test
  public void usesHighestBackoffFoundInBatch() throws Exception {
    final int[] expected = {
      BulkWriterOperation.DEFAULT_BACKOFF_MAX_DELAY_MS,
      (int)
          (BulkWriterOperation.DEFAULT_BACKOFF_INITIAL_DELAY_MS
              * BulkWriterOperation.DEFAULT_BACKOFF_FACTOR)
    };
    final int[] retryAttempts = {0};
    final ScheduledExecutorService customExecutor =
        new ScheduledThreadPoolExecutor(1) {
          @Override
          @Nonnull
          public ScheduledFuture<?> schedule(Runnable command, long delay, TimeUnit unit) {
            if (delay > 0) {
              // The 1st batch should have max backoff. 2nd batch should have 1 round of backoff
              // applied.
              assertTrue(
                  delay >= (1 - BulkWriter.DEFAULT_JITTER_FACTOR) * expected[retryAttempts[0]]);
              assertTrue(
                  delay <= (1 + BulkWriter.DEFAULT_JITTER_FACTOR) * expected[retryAttempts[0]]);
              retryAttempts[0]++;
            }
            return super.schedule(command, 0, TimeUnit.MILLISECONDS);
          }
        };

    ResponseStubber responseStubber =
        new ResponseStubber() {
          {
            put(
                batchWrite(
                    create(LocalFirestoreHelper.SINGLE_FIELD_PROTO, "coll/doc1"),
                    set(LocalFirestoreHelper.SINGLE_FIELD_PROTO, "coll/doc2")),
                mergeResponses(
                    failedResponse(Code.RESOURCE_EXHAUSTED_VALUE),
                    failedResponse(Code.UNAVAILABLE_VALUE)));
            put(
                batchWrite(
                    create(LocalFirestoreHelper.SINGLE_FIELD_PROTO, "coll/doc1"),
                    set(LocalFirestoreHelper.SINGLE_FIELD_PROTO, "coll/doc2")),
                mergeResponses(successResponse(1), failedResponse(Code.UNAVAILABLE_VALUE)));
            put(
                batchWrite(set(LocalFirestoreHelper.SINGLE_FIELD_PROTO, "coll/doc2")),
                successResponse(2));
          }
        };
    responseStubber.initializeStub(batchWriteCapture, firestoreMock);

    bulkWriter =
        firestoreMock.bulkWriter(BulkWriterOptions.builder().setExecutor(customExecutor).build());
    bulkWriter.addWriteErrorListener(error -> error.getFailedAttempts() < 5);

    bulkWriter.create(doc1, LocalFirestoreHelper.SINGLE_FIELD_MAP);
    bulkWriter.set(doc2, LocalFirestoreHelper.SINGLE_FIELD_MAP);
    bulkWriter.close();
    responseStubber.verifyAllRequestsSent();
    assertEquals(2, retryAttempts[0]);
    shutdownScheduledExecutorService(customExecutor);
  }

  @Test
  @Ignore("b/329596806")
  public void sendsBackoffBatchAfterOtherEnqueuedBatches() throws Exception {
    ResponseStubber responseStubber =
        new ResponseStubber() {
          {
            put(
                batchWrite(create(LocalFirestoreHelper.SINGLE_FIELD_PROTO, "coll/doc1")),
                failedResponse(Code.RESOURCE_EXHAUSTED_VALUE));
            put(
                batchWrite(set(LocalFirestoreHelper.SINGLE_FIELD_PROTO, "coll/doc2")),
                successResponse(0));
            put(
                batchWrite(create(LocalFirestoreHelper.SINGLE_FIELD_PROTO, "coll/doc1")),
                successResponse(0));
          }
        };
    responseStubber.initializeStub(batchWriteCapture, firestoreMock);

    bulkWriter.addWriteErrorListener(error -> error.getFailedAttempts() < 5);
    bulkWriter.create(doc1, LocalFirestoreHelper.SINGLE_FIELD_MAP);
    bulkWriter.flush();
    bulkWriter.set(doc2, LocalFirestoreHelper.SINGLE_FIELD_MAP);
    bulkWriter.close();
    responseStubber.verifyAllRequestsSent();
  }

  @Test
  public void optionsRequiresPositiveInteger() throws Exception {
    try {
      firestoreMock.bulkWriter(BulkWriterOptions.builder().setInitialOpsPerSecond(-1).build());
      fail("bulkWriter() call should have failed");
    } catch (Exception e) {
      assertEquals(
          e.getMessage(),
          "Value for argument 'initialOpsPerSecond' must be greater than 1, but was: -1");
    }

    try {
      firestoreMock.bulkWriter(BulkWriterOptions.builder().setMaxOpsPerSecond(-1).build());
      fail("bulkWriter() call should have failed");
    } catch (Exception e) {
      assertEquals(
          e.getMessage(),
          "Value for argument 'maxOpsPerSecond' must be greater than 1, but was: -1");
    }
  }

  @Test
  public void optionsRequiresMaxGreaterThanInitial() throws Exception {
    try {
      firestoreMock.bulkWriter(
          BulkWriterOptions.builder().setInitialOpsPerSecond(550).setMaxOpsPerSecond(500).build());
      fail("bulkWriter() call should have failed");
    } catch (Exception e) {
      assertEquals(e.getMessage(), "'maxOpsPerSecond' cannot be less than 'initialOpsPerSecond'.");
    }
  }

  @Test
  public void cannotSetThrottlingOptionsWithThrottlingDisabled() throws Exception {
    try {
      firestoreMock.bulkWriter(
          BulkWriterOptions.builder()
              .setThrottlingEnabled(false)
              .setInitialOpsPerSecond(500)
              .build());
      fail("bulkWriter() call should have failed");
    } catch (Exception e) {
      assertEquals(
          e.getMessage(),
          "Cannot set 'initialOpsPerSecond' or 'maxOpsPerSecond' when 'throttlingEnabled' is set to"
              + " false.");
    }

    try {
      firestoreMock.bulkWriter(
          BulkWriterOptions.builder().setThrottlingEnabled(false).setMaxOpsPerSecond(500).build());
      fail("bulkWriter() call should have failed");
    } catch (Exception e) {
      assertEquals(
          e.getMessage(),
          "Cannot set 'initialOpsPerSecond' or 'maxOpsPerSecond' when 'throttlingEnabled' is set to"
              + " false.");
    }
  }

  @Test
  public void optionsInitialAndMaxRatesAreProperlySet() throws Exception {
    BulkWriter bulkWriter =
        firestoreMock.bulkWriter(
            BulkWriterOptions.builder()
                .setInitialOpsPerSecond(500)
                .setMaxOpsPerSecond(550)
                .build());
    assertEquals(bulkWriter.getRateLimiter().getInitialCapacity(), 500);
    assertEquals(bulkWriter.getRateLimiter().getMaximumRate(), 550);

    bulkWriter =
        firestoreMock.bulkWriter(BulkWriterOptions.builder().setMaxOpsPerSecond(1000).build());
    assertEquals(bulkWriter.getRateLimiter().getInitialCapacity(), 500);
    assertEquals(bulkWriter.getRateLimiter().getMaximumRate(), 1000);

    bulkWriter =
        firestoreMock.bulkWriter(BulkWriterOptions.builder().setInitialOpsPerSecond(100).build());
    assertEquals(bulkWriter.getRateLimiter().getInitialCapacity(), 100);
    assertEquals(bulkWriter.getRateLimiter().getMaximumRate(), Integer.MAX_VALUE);

    bulkWriter =
        firestoreMock.bulkWriter(BulkWriterOptions.builder().setMaxOpsPerSecond(100).build());
    assertEquals(bulkWriter.getRateLimiter().getInitialCapacity(), 100);
    assertEquals(bulkWriter.getRateLimiter().getMaximumRate(), 100);

    bulkWriter = firestoreMock.bulkWriter();
    assertEquals(
        bulkWriter.getRateLimiter().getInitialCapacity(),
        BulkWriter.DEFAULT_STARTING_MAXIMUM_OPS_PER_SECOND);
    assertEquals(bulkWriter.getRateLimiter().getMaximumRate(), Integer.MAX_VALUE);

    bulkWriter =
        firestoreMock.bulkWriter(BulkWriterOptions.builder().setThrottlingEnabled(false).build());
    assertEquals(bulkWriter.getRateLimiter().getInitialCapacity(), Integer.MAX_VALUE);
    assertEquals(bulkWriter.getRateLimiter().getMaximumRate(), Integer.MAX_VALUE);
  }

  @Test
  public void closeHandlesLargeNumberOfBufferedOps() throws Exception {
    final int numOps = 100;

    bulkWriter.setMaxPendingOpCount(5);
    bulkWriter.setMaxBatchSize(1);
    bulkWriter.autoShutdownBulkWriterExecutor = true;

    ResponseStubber responseStubber = new ResponseStubber();

    for (int i = 0; i < numOps; i += 1) {
      responseStubber.put(
          batchWrite(set(LocalFirestoreHelper.SINGLE_FIELD_PROTO, "coll/doc" + i)),
          successResponse(1));
    }

    responseStubber.initializeStub(batchWriteCapture, firestoreMock);

    for (int i = 0; i < numOps; ++i) {
      bulkWriter.set(firestoreMock.document("coll/doc" + i), LocalFirestoreHelper.SINGLE_FIELD_MAP);
    }
    bulkWriter.close();
    responseStubber.verifyAllRequestsSent();
    assertEquals(numOps, responseStubber.actualRequestList.size());
  }

  private static Map<String, Object> createStringPayload(int sizeChars, char fillChar) {
    char[] chars = new char[sizeChars];
    Arrays.fill(chars, fillChar);
    return Collections.singletonMap("data", new String(chars));
  }

  private static Map<String, Object> createBlobPayload(int sizeBytes, byte fillByte) {
    byte[] bytes = new byte[sizeBytes];
    Arrays.fill(bytes, fillByte);
    return Collections.singletonMap("data", Blob.fromBytes(bytes));
  }

  private static BatchWriteResponse buildSuccessBatchResponse(int count, int baseSeconds) {
    BatchWriteResponse.Builder response = BatchWriteResponse.newBuilder();
    for (int i = 0; i < count; i++) {
      response.addWriteResultsBuilder().getUpdateTimeBuilder().setSeconds(baseSeconds + i);
      response.addStatusBuilder().setCode(Code.OK_VALUE);
    }
    return response.build();
  }

  private static BatchWriteResponse buildFailedBatchResponse(int count, int statusCode) {
    BatchWriteResponse.Builder response = BatchWriteResponse.newBuilder();
    for (int i = 0; i < count; i++) {
      response.addWriteResultsBuilder();
      response.addStatusBuilder().setCode(statusCode);
    }
    return response.build();
  }

  private void stubBatchWriteSuccess(final List<BatchWriteRequest> capturedRequests) {
    final AtomicInteger batchCounter = new AtomicInteger(1);
    doAnswer(
            invocation -> {
              BatchWriteRequest req = invocation.getArgument(0);
              capturedRequests.add(req);
              int base = batchCounter.getAndIncrement() * 100;
              return ApiFutures.immediateFuture(
                  buildSuccessBatchResponse(req.getWritesCount(), base));
            })
        .when(firestoreMock)
        .sendRequest(
            batchWriteCapture.capture(),
            ArgumentMatchers.<UnaryCallable<BatchWriteRequest, BatchWriteResponse>>any());
  }

  @Test
  public void splitsInitialBatchesAtTenMiBTwoSixMiBDocs() throws Exception {
    final List<BatchWriteRequest> capturedRequests = new CopyOnWriteArrayList<>();
    stubBatchWriteSuccess(capturedRequests);

    int sixMiB = 6 * 1024 * 1024;
    ApiFuture<WriteResult> res1 = bulkWriter.set(doc1, createStringPayload(sixMiB, 'a'));
    ApiFuture<WriteResult> res2 = bulkWriter.set(doc2, createStringPayload(sixMiB, 'b'));
    bulkWriter.close();

    assertEquals(2, capturedRequests.size());
    assertEquals(1, capturedRequests.get(0).getWritesCount());
    assertEquals(1, capturedRequests.get(1).getWritesCount());
    assertEquals(doc1.getName(), capturedRequests.get(0).getWrites(0).getUpdate().getName());
    assertEquals(doc2.getName(), capturedRequests.get(1).getWrites(0).getUpdate().getName());
    assertTrue(capturedRequests.get(0).getSerializedSize() > sixMiB);
    assertTrue(capturedRequests.get(0).getSerializedSize() <= BulkWriter.MAX_BATCH_PAYLOAD_BYTES);
    assertTrue(capturedRequests.get(1).getSerializedSize() > sixMiB);
    assertTrue(capturedRequests.get(1).getSerializedSize() <= BulkWriter.MAX_BATCH_PAYLOAD_BYTES);
    assertEquals(Timestamp.ofTimeSecondsAndNanos(100, 0), res1.get().getUpdateTime());
    assertEquals(Timestamp.ofTimeSecondsAndNanos(200, 0), res2.get().getUpdateTime());
  }

  @Test
  public void splitsInitialBatchesAtTenMiBElevenOneMiBDocs() throws Exception {
    final List<BatchWriteRequest> capturedRequests = new CopyOnWriteArrayList<>();
    stubBatchWriteSuccess(capturedRequests);

    int oneMiB = 1024 * 1024;
    List<ApiFuture<WriteResult>> futures = new ArrayList<>();
    for (int i = 0; i < 11; i++) {
      futures.add(
          bulkWriter.set(
              firestoreMock.document("coll/doc" + i), createBlobPayload(oneMiB, (byte) (i + 1))));
    }
    bulkWriter.close();

    assertEquals(2, capturedRequests.size());
    BatchWriteRequest firstBatch = capturedRequests.get(0);
    BatchWriteRequest secondBatch = capturedRequests.get(1);
    assertEquals(9, firstBatch.getWritesCount());
    assertEquals(2, secondBatch.getWritesCount());
    assertTrue(firstBatch.getSerializedSize() <= BulkWriter.MAX_BATCH_PAYLOAD_BYTES);
    assertTrue(secondBatch.getSerializedSize() <= BulkWriter.MAX_BATCH_PAYLOAD_BYTES);

    int nextWriteWireSize =
        CodedOutputStream.computeMessageSize(
            BatchWriteRequest.WRITES_FIELD_NUMBER, secondBatch.getWrites(0));
    assertTrue(
        firstBatch.getSerializedSize() + nextWriteWireSize > BulkWriter.MAX_BATCH_PAYLOAD_BYTES);

    for (ApiFuture<WriteResult> future : futures) {
      future.get();
    }
  }

  @Test
  public void batchesTwentySmallDocsInSingleBatch() throws Exception {
    final List<BatchWriteRequest> capturedRequests = new CopyOnWriteArrayList<>();
    stubBatchWriteSuccess(capturedRequests);

    List<ApiFuture<WriteResult>> futures = new ArrayList<>();
    for (int i = 0; i < BulkWriter.MAX_BATCH_SIZE; i++) {
      futures.add(
          bulkWriter.set(
              firestoreMock.document("coll/small" + i),
              Collections.singletonMap("field", "value-" + i)));
    }
    bulkWriter.close();

    assertEquals(1, capturedRequests.size());
    assertEquals(BulkWriter.MAX_BATCH_SIZE, capturedRequests.get(0).getWritesCount());
    assertTrue(capturedRequests.get(0).getSerializedSize() <= BulkWriter.MAX_BATCH_PAYLOAD_BYTES);
    for (ApiFuture<WriteResult> future : futures) {
      future.get();
    }
  }

  @Test
  public void exactByteBudgetBoundaryIncludesDatabaseOverhead() throws Exception {
    Map<String, Object> data1 = Collections.singletonMap("k1", "value-one");
    Map<String, Object> data2 = Collections.singletonMap("k2", "value-two");
    Map<String, Object> data3 = Collections.singletonMap("k3", "value-three");
    DocumentReference doc3 = firestoreMock.document("coll/doc3");

    Write write1 = UpdateBuilder.buildSetWrite(firestoreMock, doc1, data1, SetOptions.OVERWRITE);
    Write write2 = UpdateBuilder.buildSetWrite(firestoreMock, doc2, data2, SetOptions.OVERWRITE);
    int baseSize =
        CodedOutputStream.computeStringSize(
            BatchWriteRequest.DATABASE_FIELD_NUMBER, firestoreMock.getDatabaseName());
    int exactTwoDocBatchSize =
        baseSize
            + CodedOutputStream.computeMessageSize(BatchWriteRequest.WRITES_FIELD_NUMBER, write1)
            + CodedOutputStream.computeMessageSize(BatchWriteRequest.WRITES_FIELD_NUMBER, write2);

    // Exact fit: doc1 + doc2 fit in Batch 1 (flushed immediately at >= budget), doc3 in Batch 2.
    final List<BatchWriteRequest> exactFitRequests = new CopyOnWriteArrayList<>();
    stubBatchWriteSuccess(exactFitRequests);
    bulkWriter.setMaxBatchByteSize(exactTwoDocBatchSize);
    ApiFuture<WriteResult> r1 = bulkWriter.set(doc1, data1);
    ApiFuture<WriteResult> r2 = bulkWriter.set(doc2, data2);
    timeoutExecutor.submit(() -> {}).get();
    // Must flush immediately upon reaching == maxBatchByteSize (before doc3 or close()).
    assertEquals(1, exactFitRequests.size());
    assertEquals(2, exactFitRequests.get(0).getWritesCount());
    assertEquals(exactTwoDocBatchSize, exactFitRequests.get(0).getSerializedSize());

    ApiFuture<WriteResult> r3 = bulkWriter.set(doc3, data3);
    bulkWriter.close();

    assertEquals(2, exactFitRequests.size());
    assertEquals(1, exactFitRequests.get(1).getWritesCount());
    r1.get();
    r2.get();
    r3.get();

    // One byte under exact fit: doc1 and doc2 must split into 2 separate batches.
    final List<BatchWriteRequest> oneUnderRequests = new CopyOnWriteArrayList<>();
    stubBatchWriteSuccess(oneUnderRequests);
    BulkWriter tightWriter =
        firestoreMock.bulkWriter(BulkWriterOptions.builder().setExecutor(timeoutExecutor).build());
    tightWriter.setMaxBatchByteSize(exactTwoDocBatchSize - 1);
    ApiFuture<WriteResult> t1 = tightWriter.set(doc1, data1);
    ApiFuture<WriteResult> t2 = tightWriter.set(doc2, data2);
    tightWriter.close();

    assertEquals(2, oneUnderRequests.size());
    assertEquals(1, oneUnderRequests.get(0).getWritesCount());
    assertEquals(1, oneUnderRequests.get(1).getWritesCount());
    t1.get();
    t2.get();
  }

  @Test
  public void retryBatchSplitsAtTenMiB() throws Exception {
    final List<BatchWriteRequest> capturedRequests = new CopyOnWriteArrayList<>();
    final SettableApiFuture<BatchWriteResponse> firstBatchResp = SettableApiFuture.create();
    final SettableApiFuture<BatchWriteResponse> secondBatchResp = SettableApiFuture.create();
    final CountDownLatch initialBatchesSent = new CountDownLatch(2);
    final AtomicInteger requestIndex = new AtomicInteger(0);

    doAnswer(
            invocation -> {
              BatchWriteRequest req = invocation.getArgument(0);
              capturedRequests.add(req);
              int idx = requestIndex.getAndIncrement();
              if (idx == 0) {
                initialBatchesSent.countDown();
                return firstBatchResp;
              } else if (idx == 1) {
                initialBatchesSent.countDown();
                return secondBatchResp;
              }
              return ApiFutures.immediateFuture(
                  buildSuccessBatchResponse(req.getWritesCount(), (idx + 1) * 10));
            })
        .when(firestoreMock)
        .sendRequest(
            batchWriteCapture.capture(),
            ArgumentMatchers.<UnaryCallable<BatchWriteRequest, BatchWriteResponse>>any());

    // 3 writes of 3.2 MB (~9.6 MB) fit within 10 MiB; 4 writes (~12.8 MB) exceed 10 MiB.
    // Enqueue 7 writes so Batch 1 (docs 0..2) and Batch 2 (docs 3..5) are sent immediately while
    // doc 6 stays in the pending batch.
    int payloadSize = 3_200_000;
    List<ApiFuture<WriteResult>> futures = new ArrayList<>();
    for (int i = 0; i < 7; i++) {
      futures.add(
          bulkWriter.set(
              firestoreMock.document("coll/retry" + i),
              createBlobPayload(payloadSize, (byte) (i + 1))));
    }

    assertTrue(initialBatchesSent.await(1, TimeUnit.SECONDS));
    assertEquals(3, capturedRequests.get(0).getWritesCount());
    assertEquals(3, capturedRequests.get(1).getWritesCount());

    // Fail all 6 writes across Batch 1 and Batch 2 with ABORTED so all 6 retry concurrently
    // (6 <= RETRY_MAX_BATCH_SIZE, so only the 10 MiB byte budget forces the retry batches to
    // split).
    firstBatchResp.set(buildFailedBatchResponse(3, Code.ABORTED_VALUE));
    secondBatchResp.set(buildFailedBatchResponse(3, Code.ABORTED_VALUE));
    timeoutExecutor.submit(() -> {}).get();

    bulkWriter.close();

    for (ApiFuture<WriteResult> future : futures) {
      future.get();
    }

    // Every batch (initial and retry) must respect the 10 MiB budget.
    int totalWritesSent = 0;
    for (BatchWriteRequest req : capturedRequests) {
      assertTrue(
          "Batch exceeded 10 MiB: " + req.getSerializedSize(),
          req.getSerializedSize() <= BulkWriter.MAX_BATCH_PAYLOAD_BYTES);
      totalWritesSent += req.getWritesCount();
    }
    // 7 initial writes + 6 retried writes = 13 total writes sent across >= 5 batches.
    assertEquals(13, totalWritesSent);
    assertTrue(capturedRequests.size() >= 5);
  }

  @Test
  public void retryNeverInflatesMaxBatchSizeAboveConfiguredLimit() throws Exception {
    final List<BatchWriteRequest> capturedRequests = new CopyOnWriteArrayList<>();
    final List<SettableApiFuture<BatchWriteResponse>> initialResponses =
        Arrays.asList(
            SettableApiFuture.create(), SettableApiFuture.create(), SettableApiFuture.create());
    final CountDownLatch initialBatchesSent = new CountDownLatch(3);
    final AtomicInteger requestIndex = new AtomicInteger(0);

    doAnswer(
            invocation -> {
              BatchWriteRequest req = invocation.getArgument(0);
              capturedRequests.add(req);
              int idx = requestIndex.getAndIncrement();
              if (idx < 3) {
                initialBatchesSent.countDown();
                return initialResponses.get(idx);
              }
              return ApiFutures.immediateFuture(
                  buildSuccessBatchResponse(req.getWritesCount(), (idx + 1) * 10));
            })
        .when(firestoreMock)
        .sendRequest(
            batchWriteCapture.capture(),
            ArgumentMatchers.<UnaryCallable<BatchWriteRequest, BatchWriteResponse>>any());

    bulkWriter.setMaxBatchSize(1);
    ApiFuture<WriteResult> f0 =
        bulkWriter.set(firestoreMock.document("coll/min0"), Collections.singletonMap("v", "zero"));
    ApiFuture<WriteResult> f1 =
        bulkWriter.set(firestoreMock.document("coll/min1"), Collections.singletonMap("v", "one"));
    ApiFuture<WriteResult> f2 =
        bulkWriter.set(firestoreMock.document("coll/min2"), Collections.singletonMap("v", "two"));

    assertTrue(initialBatchesSent.await(1, TimeUnit.SECONDS));

    // Fail all 3 before close(); if retry inflated maxBatchSize above the configured limit (1),
    // retries would either group together or leave the final retry unflushed until close().
    for (SettableApiFuture<BatchWriteResponse> resp : initialResponses) {
      resp.set(buildFailedBatchResponse(1, Code.ABORTED_VALUE));
    }
    // Drain two single-threaded executor hops: hop 1 runs the retry callbacks (scheduling each
    // 1-op retry batch); hop 2 runs those scheduled sendBatchLocked tasks before close().
    timeoutExecutor.submit(() -> {}).get();
    timeoutExecutor.submit(() -> {}).get();

    assertEquals(6, capturedRequests.size());
    f0.get(1, TimeUnit.SECONDS);
    f1.get(1, TimeUnit.SECONDS);
    f2.get(1, TimeUnit.SECONDS);

    bulkWriter.close();

    assertEquals(6, capturedRequests.size());
    for (BatchWriteRequest req : capturedRequests) {
      assertEquals(1, req.getWritesCount());
    }
  }

  @Test
  public void sameDocConflictDuringRetryPreservesRetryMaxBatchSize() throws Exception {
    final List<BatchWriteRequest> capturedRequests = new CopyOnWriteArrayList<>();
    final SettableApiFuture<BatchWriteResponse> resp1 = SettableApiFuture.create();
    final SettableApiFuture<BatchWriteResponse> resp2 = SettableApiFuture.create();
    final CountDownLatch initialBatchesSent = new CountDownLatch(2);
    final CountDownLatch flushedRetryBatchSent = new CountDownLatch(1);
    final AtomicInteger requestIndex = new AtomicInteger(0);

    doAnswer(
            invocation -> {
              BatchWriteRequest req = invocation.getArgument(0);
              capturedRequests.add(req);
              int idx = requestIndex.getAndIncrement();
              if (idx == 0) {
                initialBatchesSent.countDown();
                return resp1;
              } else if (idx == 1) {
                initialBatchesSent.countDown();
                return resp2;
              }
              if (idx == 2) {
                flushedRetryBatchSent.countDown();
              }
              return ApiFutures.immediateFuture(
                  buildSuccessBatchResponse(req.getWritesCount(), (idx + 1) * 10));
            })
        .when(firestoreMock)
        .sendRequest(
            batchWriteCapture.capture(),
            ArgumentMatchers.<UnaryCallable<BatchWriteRequest, BatchWriteResponse>>any());

    List<ApiFuture<WriteResult>> futures = new ArrayList<>();
    // Batch 1: [doc1/A], flushed immediately by same-doc write doc1/B.
    futures.add(bulkWriter.set(doc1, Collections.singletonMap("ver", "A")));
    futures.add(bulkWriter.set(doc1, Collections.singletonMap("ver", "B")));
    // Fill Batch 2 to MAX_BATCH_SIZE (20) so it schedules immediately without flush().
    for (int i = 0; i < BulkWriter.MAX_BATCH_SIZE - 1; i++) {
      futures.add(
          bulkWriter.set(firestoreMock.document("coll/pad" + i), Collections.singletonMap("p", i)));
    }
    assertTrue(initialBatchesSent.await(1, TimeUnit.SECONDS));

    // Fail doc1/A so its retry sits in bulkCommitBatch.
    resp1.set(buildFailedBatchResponse(1, Code.ABORTED_VALUE));
    timeoutExecutor.submit(() -> {}).get();

    // Fail only doc1/B in Batch 2; its retry triggers a same-doc flush of [doc1/A] and starts a
    // new batch that MUST keep RETRY_MAX_BATCH_SIZE (10).
    BatchWriteResponse.Builder batch2Response = BatchWriteResponse.newBuilder();
    batch2Response.addWriteResultsBuilder();
    batch2Response.addStatusBuilder().setCode(Code.ABORTED_VALUE);
    for (int i = 1; i < BulkWriter.MAX_BATCH_SIZE; i++) {
      batch2Response.addWriteResultsBuilder().getUpdateTimeBuilder().setSeconds(i);
      batch2Response.addStatusBuilder().setCode(Code.OK_VALUE);
    }
    resp2.set(batch2Response.build());
    assertTrue(flushedRetryBatchSent.await(1, TimeUnit.SECONDS));

    // Enqueue 12 fresh non-retry writes; the batch containing retry doc1/B must flush at 10.
    for (int i = 0; i < 12; i++) {
      futures.add(
          bulkWriter.set(
              firestoreMock.document("coll/fresh" + i), Collections.singletonMap("f", i)));
    }
    bulkWriter.close();

    for (ApiFuture<WriteResult> future : futures) {
      future.get();
    }

    // Expected batches: [doc1/A], [doc1/B + 19 pads], [retry doc1/A], [retry doc1/B + 9 fresh],
    // [3 remaining fresh].
    assertEquals(5, capturedRequests.size());
    assertEquals(1, capturedRequests.get(2).getWritesCount());
    assertEquals(BulkWriter.RETRY_MAX_BATCH_SIZE, capturedRequests.get(3).getWritesCount());
    assertEquals(doc1.getName(), capturedRequests.get(3).getWrites(0).getUpdate().getName());
    assertEquals(3, capturedRequests.get(4).getWritesCount());
  }

  @Test
  public void byteOverflowDuringRetryPreservesRetryMaxBatchSize() throws Exception {
    final List<BatchWriteRequest> capturedRequests = new CopyOnWriteArrayList<>();
    final SettableApiFuture<BatchWriteResponse> resp1 = SettableApiFuture.create();
    final SettableApiFuture<BatchWriteResponse> resp2 = SettableApiFuture.create();
    final CountDownLatch initialBatchesSent = new CountDownLatch(2);
    final CountDownLatch flushedRetryBatchSent = new CountDownLatch(1);
    final AtomicInteger requestIndex = new AtomicInteger(0);

    doAnswer(
            invocation -> {
              BatchWriteRequest req = invocation.getArgument(0);
              capturedRequests.add(req);
              int idx = requestIndex.getAndIncrement();
              if (idx == 0) {
                initialBatchesSent.countDown();
                return resp1;
              } else if (idx == 1) {
                initialBatchesSent.countDown();
                return resp2;
              }
              if (idx == 2) {
                flushedRetryBatchSent.countDown();
              }
              return ApiFutures.immediateFuture(
                  buildSuccessBatchResponse(req.getWritesCount(), (idx + 1) * 10));
            })
        .when(firestoreMock)
        .sendRequest(
            batchWriteCapture.capture(),
            ArgumentMatchers.<UnaryCallable<BatchWriteRequest, BatchWriteResponse>>any());

    DocumentReference big1 = firestoreMock.document("coll/big1");
    DocumentReference big2 = firestoreMock.document("coll/big2");
    List<ApiFuture<WriteResult>> futures = new ArrayList<>();

    // 9.9 MB + 1.0 MB > 10 MiB: big2 triggers a byte-overflow flush of Batch 1 ([big1]).
    futures.add(bulkWriter.set(big1, createBlobPayload(9_900_000, (byte) 1)));
    futures.add(bulkWriter.set(big2, createBlobPayload(1_000_000, (byte) 2)));
    // Fill Batch 2 to MAX_BATCH_SIZE (20) with tiny docs so Batch 2 stays well under 10 MiB.
    for (int i = 0; i < BulkWriter.MAX_BATCH_SIZE - 1; i++) {
      futures.add(
          bulkWriter.set(firestoreMock.document("coll/pad" + i), Collections.singletonMap("p", i)));
    }
    assertTrue(initialBatchesSent.await(1, TimeUnit.SECONDS));

    // Fail big1 so its retry sits in bulkCommitBatch (~9.9 MB).
    resp1.set(buildFailedBatchResponse(1, Code.ABORTED_VALUE));
    timeoutExecutor.submit(() -> {}).get();

    // Fail only big2 in Batch 2; its retry overflows 10 MiB, flushes [big1], and starts a fresh
    // batch containing retry big2 (~1.0 MB) that MUST preserve RETRY_MAX_BATCH_SIZE (10).
    BatchWriteResponse.Builder batch2Response = BatchWriteResponse.newBuilder();
    batch2Response.addWriteResultsBuilder();
    batch2Response.addStatusBuilder().setCode(Code.ABORTED_VALUE);
    for (int i = 1; i < BulkWriter.MAX_BATCH_SIZE; i++) {
      batch2Response.addWriteResultsBuilder().getUpdateTimeBuilder().setSeconds(i);
      batch2Response.addStatusBuilder().setCode(Code.OK_VALUE);
    }
    resp2.set(batch2Response.build());
    assertTrue(flushedRetryBatchSent.await(1, TimeUnit.SECONDS));

    // Enqueue 12 tiny fresh writes (~1 MB total << 10 MiB); batch with retry big2 must flush at 10.
    for (int i = 0; i < 12; i++) {
      futures.add(
          bulkWriter.set(
              firestoreMock.document("coll/fresh" + i), Collections.singletonMap("f", i)));
    }
    bulkWriter.close();

    for (ApiFuture<WriteResult> future : futures) {
      future.get();
    }

    // Expected batches: [big1], [big2 + 19 pads], [retry big1], [retry big2 + 9 fresh],
    // [3 remaining fresh].
    assertEquals(5, capturedRequests.size());
    assertEquals(1, capturedRequests.get(2).getWritesCount());
    assertEquals(BulkWriter.RETRY_MAX_BATCH_SIZE, capturedRequests.get(3).getWritesCount());
    assertEquals(big2.getName(), capturedRequests.get(3).getWrites(0).getUpdate().getName());
    assertEquals(3, capturedRequests.get(4).getWritesCount());
    for (BatchWriteRequest req : capturedRequests) {
      assertTrue(req.getSerializedSize() <= BulkWriter.MAX_BATCH_PAYLOAD_BYTES);
    }
  }

  @Test
  public void soloOperationExceedingTenMiBSucceedsInitiallyAndOnRetry() throws Exception {
    final List<BatchWriteRequest> capturedRequests = new CopyOnWriteArrayList<>();
    final AtomicInteger largeDocAttempts = new AtomicInteger(0);
    final DocumentReference largeDoc = firestoreMock.document("coll/large16MiB");

    doAnswer(
            invocation -> {
              BatchWriteRequest req = invocation.getArgument(0);
              capturedRequests.add(req);
              if (req.getWritesCount() == 1
                  && req.getWrites(0).getUpdate().getName().equals(largeDoc.getName())
                  && largeDocAttempts.getAndIncrement() == 0) {
                return ApiFutures.immediateFuture(buildFailedBatchResponse(1, Code.ABORTED_VALUE));
              }
              return ApiFutures.immediateFuture(buildSuccessBatchResponse(req.getWritesCount(), 5));
            })
        .when(firestoreMock)
        .sendRequest(
            batchWriteCapture.capture(),
            ArgumentMatchers.<UnaryCallable<BatchWriteRequest, BatchWriteResponse>>any());

    int sixteenMiB = 16 * 1024 * 1024;
    ApiFuture<WriteResult> smallBefore =
        bulkWriter.set(doc1, Collections.singletonMap("stage", "before"));
    ApiFuture<WriteResult> huge =
        bulkWriter.set(largeDoc, createBlobPayload(sixteenMiB, (byte) 0x5A));
    ApiFuture<WriteResult> smallAfter =
        bulkWriter.set(doc2, Collections.singletonMap("stage", "after"));

    bulkWriter.flush().get();
    bulkWriter.close();

    assertEquals(Timestamp.ofTimeSecondsAndNanos(5, 0), smallBefore.get().getUpdateTime());
    assertEquals(Timestamp.ofTimeSecondsAndNanos(5, 0), huge.get().getUpdateTime());
    assertEquals(Timestamp.ofTimeSecondsAndNanos(5, 0), smallAfter.get().getUpdateTime());
    assertEquals(2, largeDocAttempts.get());

    int soloHugeBatches = 0;
    for (BatchWriteRequest req : capturedRequests) {
      boolean containsLarge = false;
      for (Write w : req.getWritesList()) {
        if (w.getUpdate().getName().equals(largeDoc.getName())) {
          containsLarge = true;
        }
      }
      if (containsLarge) {
        assertEquals(1, req.getWritesCount());
        assertTrue(req.getSerializedSize() > sixteenMiB);
        assertTrue(req.getSerializedSize() > BulkWriter.MAX_BATCH_PAYLOAD_BYTES);
        soloHugeBatches++;
      }
    }
    assertEquals(2, soloHugeBatches);
    assertEquals(4, capturedRequests.size());
  }

  @Test
  public void mutatingUserMapAfterSetDoesNotAlterRetriedOrBufferedPayload() throws Exception {
    final List<BatchWriteRequest> capturedRequests = new CopyOnWriteArrayList<>();
    final AtomicInteger attempts = new AtomicInteger(0);

    doAnswer(
            invocation -> {
              BatchWriteRequest req = invocation.getArgument(0);
              capturedRequests.add(req);
              if (attempts.getAndIncrement() == 0) {
                return ApiFutures.immediateFuture(buildFailedBatchResponse(1, Code.ABORTED_VALUE));
              }
              return ApiFutures.immediateFuture(buildSuccessBatchResponse(req.getWritesCount(), 7));
            })
        .when(firestoreMock)
        .sendRequest(
            batchWriteCapture.capture(),
            ArgumentMatchers.<UnaryCallable<BatchWriteRequest, BatchWriteResponse>>any());

    Map<String, Object> mutableData = new HashMap<>();
    mutableData.put("foo", "initial");
    ApiFuture<WriteResult> res = bulkWriter.set(doc1, mutableData);
    // Mutate the caller's Map immediately after enqueuing.
    mutableData.put("foo", "mutated");
    mutableData.put("extra", "unexpected");

    bulkWriter.flush().get();
    res.get();

    assertEquals(2, capturedRequests.size());
    for (BatchWriteRequest req : capturedRequests) {
      Map<String, Value> fields = req.getWrites(0).getUpdate().getFieldsMap();
      assertEquals("initial", fields.get("foo").getStringValue());
      assertFalse(fields.containsKey("extra"));
    }

    // Also verify buffered writes snapshot the immutable Write before buffering.
    final List<BatchWriteRequest> bufferedRequests = new CopyOnWriteArrayList<>();
    final SettableApiFuture<BatchWriteResponse> firstResp = SettableApiFuture.create();
    final CountDownLatch firstSent = new CountDownLatch(1);
    final AtomicInteger bufferedCall = new AtomicInteger(0);
    doAnswer(
            invocation -> {
              BatchWriteRequest req = invocation.getArgument(0);
              bufferedRequests.add(req);
              if (bufferedCall.getAndIncrement() == 0) {
                firstSent.countDown();
                return firstResp;
              }
              return ApiFutures.immediateFuture(buildSuccessBatchResponse(req.getWritesCount(), 9));
            })
        .when(firestoreMock)
        .sendRequest(
            batchWriteCapture.capture(),
            ArgumentMatchers.<UnaryCallable<BatchWriteRequest, BatchWriteResponse>>any());

    bulkWriter.setMaxPendingOpCount(1);
    ApiFuture<WriteResult> first = bulkWriter.set(doc1, Collections.singletonMap("k", "first-op"));
    Map<String, Object> bufferedMap = new HashMap<>();
    bufferedMap.put("foo", "buffered-initial");
    ApiFuture<WriteResult> second = bulkWriter.set(doc2, bufferedMap);
    assertEquals(1, bulkWriter.getBufferedOperationsCount());
    bufferedMap.put("foo", "buffered-mutated");
    bufferedMap.put("extra", "unexpected");

    bulkWriter.flush();
    assertTrue(firstSent.await(1, TimeUnit.SECONDS));
    firstResp.set(buildSuccessBatchResponse(1, 8));
    bulkWriter.close();
    first.get();
    second.get();

    assertEquals(2, bufferedRequests.size());
    Map<String, Value> doc2Fields = bufferedRequests.get(1).getWrites(0).getUpdate().getFieldsMap();
    assertEquals("buffered-initial", doc2Fields.get("foo").getStringValue());
    assertFalse(doc2Fields.containsKey("extra"));
  }

  @Test
  public void invalidInputThrowsSynchronouslyWithoutFlushingPriorBatch() throws Exception {
    final List<BatchWriteRequest> capturedRequests = new CopyOnWriteArrayList<>();
    stubBatchWriteSuccess(capturedRequests);

    ApiFuture<WriteResult> valid1 = bulkWriter.set(doc1, LocalFirestoreHelper.SINGLE_FIELD_MAP);
    timeoutExecutor.submit(() -> {}).get();
    assertEquals(0, capturedRequests.size());

    // Invalid update to the SAME doc as the pending batch must throw synchronously without
    // flushing doc1 or corrupting BulkWriter state.
    try {
      bulkWriter.update(doc1, Collections.emptyMap());
      fail("Expected IllegalArgumentException for empty update()");
    } catch (IllegalArgumentException e) {
      assertEquals("Data for update() cannot be empty.", e.getMessage());
    }

    // Invalid primitive POJO for set() and create() must throw synchronously.
    try {
      bulkWriter.set(doc2, (Object) "primitive-value");
      fail("Expected IllegalArgumentException for primitive set()");
    } catch (IllegalArgumentException e) {
      assertTrue(e.getMessage().contains("Can't set a document's data to an array or primitive"));
    }

    try {
      bulkWriter.create(doc1, (Object) 123);
      fail("Expected FirestoreException for primitive create()");
    } catch (FirestoreException e) {
      assertTrue(e.getMessage().contains("Can't set a document's data to an array or primitive"));
    }

    timeoutExecutor.submit(() -> {}).get();
    assertEquals(0, capturedRequests.size());

    // Subsequent valid write should still batch together with doc1 and close cleanly.
    ApiFuture<WriteResult> valid2 = bulkWriter.set(doc2, LocalFirestoreHelper.UPDATED_FIELD_MAP);
    bulkWriter.close();

    assertEquals(1, capturedRequests.size());
    assertEquals(2, capturedRequests.get(0).getWritesCount());
    valid1.get();
    valid2.get();

    // Closed check must still take precedence over invalid input validation.
    try {
      bulkWriter.update(doc1, Collections.emptyMap());
      fail("Expected IllegalStateException on closed BulkWriter");
    } catch (IllegalStateException e) {
      assertEquals("BulkWriter has already been closed.", e.getMessage());
    }
  }

  @Test
  public void initialOpsPerSecondLessThanMaxBatchSizeClampsInitialBatch() throws Exception {
    final List<Long> scheduledDelays = new CopyOnWriteArrayList<>();
    final ScheduledExecutorService delayRecordingExecutor =
        new ScheduledThreadPoolExecutor(1) {
          @Override
          @Nonnull
          public ScheduledFuture<?> schedule(Runnable command, long delay, TimeUnit unit) {
            scheduledDelays.add(delay);
            return super.schedule(command, delay, unit);
          }
        };

    try {
      final List<BatchWriteRequest> capturedRequests = new CopyOnWriteArrayList<>();
      stubBatchWriteSuccess(capturedRequests);

      BulkWriter throttledWriter =
          firestoreMock.bulkWriter(
              BulkWriterOptions.builder()
                  .setInitialOpsPerSecond(10)
                  .setMaxOpsPerSecond(10)
                  .setExecutor(delayRecordingExecutor)
                  .build());

      List<ApiFuture<WriteResult>> futures = new ArrayList<>();
      for (int i = 0; i < 11; i++) {
        futures.add(
            throttledWriter.set(
                firestoreMock.document("coll/throttled" + i), Collections.singletonMap("idx", i)));
      }
      throttledWriter.close();

      for (ApiFuture<WriteResult> future : futures) {
        future.get();
      }

      assertEquals(2, capturedRequests.size());
      assertEquals(10, capturedRequests.get(0).getWritesCount());
      assertEquals(1, capturedRequests.get(1).getWritesCount());
      boolean sawPositiveDelay = false;
      for (long delay : scheduledDelays) {
        assertTrue("Expected non-negative rate-limiter delay, got: " + delay, delay >= 0);
        if (delay > 0) {
          sawPositiveDelay = true;
        }
      }
      assertTrue("Expected rate limiter to delay second batch", sawPositiveDelay);
    } finally {
      shutdownScheduledExecutorService(delayRecordingExecutor);
    }
  }

  @Test
  public void maxOpsPerSecondLessThanMaxBatchSizeClampsInitialBatch() throws Exception {
    final List<Long> scheduledDelays = new CopyOnWriteArrayList<>();
    final ScheduledExecutorService delayRecordingExecutor =
        new ScheduledThreadPoolExecutor(1) {
          @Override
          @Nonnull
          public ScheduledFuture<?> schedule(Runnable command, long delay, TimeUnit unit) {
            scheduledDelays.add(delay);
            return super.schedule(command, delay, unit);
          }
        };

    try {
      final List<BatchWriteRequest> capturedRequests = new CopyOnWriteArrayList<>();
      stubBatchWriteSuccess(capturedRequests);

      BulkWriter maxOnlyWriter =
          firestoreMock.bulkWriter(
              BulkWriterOptions.builder()
                  .setMaxOpsPerSecond(10)
                  .setExecutor(delayRecordingExecutor)
                  .build());

      List<ApiFuture<WriteResult>> maxOnlyFutures = new ArrayList<>();
      for (int i = 0; i < 11; i++) {
        maxOnlyFutures.add(
            maxOnlyWriter.set(
                firestoreMock.document("coll/maxonly" + i), Collections.singletonMap("idx", i)));
      }
      maxOnlyWriter.close();

      for (ApiFuture<WriteResult> future : maxOnlyFutures) {
        future.get();
      }

      assertEquals(2, capturedRequests.size());
      assertEquals(10, capturedRequests.get(0).getWritesCount());
      assertEquals(1, capturedRequests.get(1).getWritesCount());
      boolean sawPositiveDelay = false;
      for (long delay : scheduledDelays) {
        assertTrue("Expected non-negative rate-limiter delay, got: " + delay, delay >= 0);
        if (delay > 0) {
          sawPositiveDelay = true;
        }
      }
      assertTrue("Expected rate limiter to delay second batch", sawPositiveDelay);
    } finally {
      shutdownScheduledExecutorService(delayRecordingExecutor);
    }
  }

  @Test
  public void retryArrivingWithMoreThanRetryMaxNonRetryWritesFlushesNonRetryBatchFirst()
      throws Exception {
    final List<BatchWriteRequest> capturedRequests = new CopyOnWriteArrayList<>();
    final SettableApiFuture<BatchWriteResponse> firstBatchResp = SettableApiFuture.create();
    final CountDownLatch firstBatchSent = new CountDownLatch(1);
    final CountDownLatch secondBatchSent = new CountDownLatch(1);
    final AtomicInteger requestIndex = new AtomicInteger(0);

    doAnswer(
            invocation -> {
              BatchWriteRequest req = invocation.getArgument(0);
              capturedRequests.add(req);
              int idx = requestIndex.getAndIncrement();
              if (idx == 0) {
                firstBatchSent.countDown();
                return firstBatchResp;
              }
              if (idx == 1) {
                secondBatchSent.countDown();
              }
              return ApiFutures.immediateFuture(
                  buildSuccessBatchResponse(req.getWritesCount(), (idx + 1) * 10));
            })
        .when(firestoreMock)
        .sendRequest(
            batchWriteCapture.capture(),
            ArgumentMatchers.<UnaryCallable<BatchWriteRequest, BatchWriteResponse>>any());

    List<ApiFuture<WriteResult>> futures = new ArrayList<>();
    // Batch 1: 20 small writes -> flushes immediately at MAX_BATCH_SIZE (20).
    for (int i = 0; i < BulkWriter.MAX_BATCH_SIZE; i++) {
      futures.add(
          bulkWriter.set(
              firestoreMock.document("coll/init" + i), Collections.singletonMap("i", i)));
    }
    assertTrue(firstBatchSent.await(1, TimeUnit.SECONDS));

    // Queue 15 (> RETRY_MAX_BATCH_SIZE, < MAX_BATCH_SIZE) fresh non-retry writes in
    // bulkCommitBatch.
    int bufferedNonRetryCount = 15;
    for (int i = 0; i < bufferedNonRetryCount; i++) {
      futures.add(
          bulkWriter.set(
              firestoreMock.document("coll/fresh" + i), Collections.singletonMap("f", i)));
    }
    timeoutExecutor.submit(() -> {}).get();
    assertEquals(1, capturedRequests.size());

    // Fail only init0 in Batch 1 so its retry arrives while 15 non-retry writes sit in
    // bulkCommitBatch. It must flush the 15-write batch first and start a RETRY_MAX_BATCH_SIZE
    // capped batch without throwing IllegalStateException.
    BatchWriteResponse.Builder batch1Response = BatchWriteResponse.newBuilder();
    batch1Response.addWriteResultsBuilder();
    batch1Response.addStatusBuilder().setCode(Code.ABORTED_VALUE);
    for (int i = 1; i < BulkWriter.MAX_BATCH_SIZE; i++) {
      batch1Response.addWriteResultsBuilder().getUpdateTimeBuilder().setSeconds(i);
      batch1Response.addStatusBuilder().setCode(Code.OK_VALUE);
    }
    firstBatchResp.set(batch1Response.build());
    assertTrue(secondBatchSent.await(1, TimeUnit.SECONDS));

    // The 15 non-retry writes should now have been flushed as Batch 2, while init0 sits in a new
    // RETRY_MAX_BATCH_SIZE-capped batch.
    assertEquals(2, capturedRequests.size());
    assertEquals(bufferedNonRetryCount, capturedRequests.get(1).getWritesCount());

    // Enqueue 11 more non-retry writes; retry init0 + first 9 must flush at RETRY_MAX_BATCH_SIZE
    // (10), leaving 2 for close().
    for (int i = 0; i < 11; i++) {
      futures.add(
          bulkWriter.set(
              firestoreMock.document("coll/after" + i), Collections.singletonMap("a", i)));
    }
    bulkWriter.close();

    for (ApiFuture<WriteResult> future : futures) {
      future.get();
    }

    assertEquals(4, capturedRequests.size());
    assertEquals(BulkWriter.MAX_BATCH_SIZE, capturedRequests.get(0).getWritesCount());
    assertEquals(bufferedNonRetryCount, capturedRequests.get(1).getWritesCount());
    assertEquals(BulkWriter.RETRY_MAX_BATCH_SIZE, capturedRequests.get(2).getWritesCount());
    assertEquals(
        firestoreMock.document("coll/init0").getName(),
        capturedRequests.get(2).getWrites(0).getUpdate().getName());
    assertEquals(2, capturedRequests.get(3).getWritesCount());
  }

  @Test
  public void preCloseByteSplitBatchRetriesAndCompletesClose() throws Exception {
    final List<BatchWriteRequest> capturedRequests = new CopyOnWriteArrayList<>();
    final SettableApiFuture<BatchWriteResponse> batch1Resp = SettableApiFuture.create();
    final CountDownLatch batch1Sent = new CountDownLatch(1);
    final CountDownLatch batch2Sent = new CountDownLatch(1);
    final AtomicInteger requestIndex = new AtomicInteger(0);

    doAnswer(
            invocation -> {
              BatchWriteRequest req = invocation.getArgument(0);
              capturedRequests.add(req);
              int idx = requestIndex.getAndIncrement();
              if (idx == 0) {
                batch1Sent.countDown();
                return batch1Resp;
              }
              if (idx == 1) {
                batch2Sent.countDown();
              }
              return ApiFutures.immediateFuture(
                  buildSuccessBatchResponse(req.getWritesCount(), (idx + 1) * 10));
            })
        .when(firestoreMock)
        .sendRequest(
            batchWriteCapture.capture(),
            ArgumentMatchers.<UnaryCallable<BatchWriteRequest, BatchWriteResponse>>any());

    int sixMiB = 6 * 1024 * 1024;
    // doc2 causes Batch 1 ([doc1]) to flush BEFORE close(), while lastFlushOperation.isDone().
    ApiFuture<WriteResult> res1 = bulkWriter.set(doc1, createBlobPayload(sixMiB, (byte) 1));
    ApiFuture<WriteResult> res2 = bulkWriter.set(doc2, createBlobPayload(sixMiB, (byte) 2));
    assertTrue(batch1Sent.await(1, TimeUnit.SECONDS));

    Future<?> closeFuture =
        testExecutor.submit(
            () -> {
              bulkWriter.close();
              return null;
            });
    // Wait until close() has set lastFlushOperation and Batch 2 ([doc2]) plus its completion
    // listener have finished before failing Batch 1.
    assertTrue(batch2Sent.await(1, TimeUnit.SECONDS));
    res2.get(1, TimeUnit.SECONDS);
    timeoutExecutor.submit(() -> {}).get();

    // Now fail pre-close Batch 1 with ABORTED; its retry must be scheduled and close() must
    // complete instead of hanging.
    batch1Resp.set(buildFailedBatchResponse(1, Code.ABORTED_VALUE));

    closeFuture.get(1, TimeUnit.SECONDS);
    res1.get();

    assertEquals(3, capturedRequests.size());
    assertEquals(doc1.getName(), capturedRequests.get(0).getWrites(0).getUpdate().getName());
    assertEquals(doc2.getName(), capturedRequests.get(1).getWrites(0).getUpdate().getName());
    assertEquals(doc1.getName(), capturedRequests.get(2).getWrites(0).getUpdate().getName());
  }

  @Test
  public void preCloseSoloLargeBatchDrainsBufferedSmallOpAfterClose() throws Exception {
    final List<BatchWriteRequest> capturedRequests = new CopyOnWriteArrayList<>();
    final SettableApiFuture<BatchWriteResponse> batch1Resp = SettableApiFuture.create();
    final CountDownLatch batch1Sent = new CountDownLatch(1);
    final AtomicInteger requestIndex = new AtomicInteger(0);

    doAnswer(
            invocation -> {
              BatchWriteRequest req = invocation.getArgument(0);
              capturedRequests.add(req);
              int idx = requestIndex.getAndIncrement();
              if (idx == 0) {
                batch1Sent.countDown();
                return batch1Resp;
              }
              return ApiFutures.immediateFuture(
                  buildSuccessBatchResponse(req.getWritesCount(), (idx + 1) * 10));
            })
        .when(firestoreMock)
        .sendRequest(
            batchWriteCapture.capture(),
            ArgumentMatchers.<UnaryCallable<BatchWriteRequest, BatchWriteResponse>>any());

    bulkWriter.setMaxPendingOpCount(1);
    int elevenMiB = 11 * 1024 * 1024;
    // Solo >10 MiB doc1 flushes BEFORE close() while lastFlushOperation.isDone(); doc2 buffers.
    ApiFuture<WriteResult> res1 = bulkWriter.set(doc1, createBlobPayload(elevenMiB, (byte) 3));
    ApiFuture<WriteResult> res2 = bulkWriter.set(doc2, createBlobPayload(1024, (byte) 4));
    assertEquals(1, bulkWriter.getBufferedOperationsCount());
    assertTrue(batch1Sent.await(1, TimeUnit.SECONDS));

    Future<?> closeFuture =
        testExecutor.submit(
            () -> {
              bulkWriter.close();
              return null;
            });
    // Wait until close() has entered synchronized(lock), run flushLocked() on the empty batch,
    // and marked BulkWriter closed.
    while (true) {
      try {
        bulkWriter.verifyNotClosed();
        Thread.sleep(1);
      } catch (IllegalStateException expectedClosed) {
        break;
      }
    }

    // Completing pre-close Batch 1 pops buffered doc2 into bulkCommitBatch; Batch 1's listener
    // must flush doc2 so close() completes instead of hanging.
    batch1Resp.set(buildSuccessBatchResponse(1, 10));

    closeFuture.get(1, TimeUnit.SECONDS);
    res1.get();
    res2.get();

    assertEquals(2, capturedRequests.size());
    assertEquals(1, capturedRequests.get(0).getWritesCount());
    assertEquals(doc1.getName(), capturedRequests.get(0).getWrites(0).getUpdate().getName());
    assertTrue(capturedRequests.get(0).getSerializedSize() > BulkWriter.MAX_BATCH_PAYLOAD_BYTES);
    assertEquals(1, capturedRequests.get(1).getWritesCount());
    assertEquals(doc2.getName(), capturedRequests.get(1).getWrites(0).getUpdate().getName());
  }

  @Test
  public void sendsClientLevelRequestTags() throws Exception {
    doReturn(
            FirestoreOptions.newBuilder()
                .setProjectId("test-project")
                .setRequestTags(Collections.singletonList("client-tag"))
                .build())
        .when(firestoreMock)
        .getOptions();
    doReturn(successResponse(2))
        .when(firestoreMock)
        .sendRequest(
            batchWriteCapture.capture(),
            ArgumentMatchers.<UnaryCallable<BatchWriteRequest, BatchWriteResponse>>any());

    ApiFuture<WriteResult> result = bulkWriter.set(doc1, LocalFirestoreHelper.SINGLE_FIELD_MAP);
    bulkWriter.close();

    assertEquals(Timestamp.ofTimeSecondsAndNanos(2, 0), result.get().getUpdateTime());
    assertEquals(
        Collections.singletonList("client-tag"),
        batchWriteCapture.getValue().getRequestOptions().getRequestTagsList());
  }

  @Test
  public void doesNotSetRequestOptionsWithoutTags() throws Exception {
    doReturn(successResponse(2))
        .when(firestoreMock)
        .sendRequest(
            batchWriteCapture.capture(),
            ArgumentMatchers.<UnaryCallable<BatchWriteRequest, BatchWriteResponse>>any());

    ApiFuture<WriteResult> result = bulkWriter.set(doc1, LocalFirestoreHelper.SINGLE_FIELD_MAP);
    bulkWriter.close();

    assertEquals(Timestamp.ofTimeSecondsAndNanos(2, 0), result.get().getUpdateTime());
    assertFalse(batchWriteCapture.getValue().hasRequestOptions());
  }

  @Test
  public void byteBudgetIncludesClientLevelRequestTags() throws Exception {
    doReturn(
            FirestoreOptions.newBuilder()
                .setProjectId("test-project")
                .setRequestTags(Collections.singletonList("client-tag"))
                .build())
        .when(firestoreMock)
        .getOptions();
    BulkWriter taggedBulkWriter =
        firestoreMock.bulkWriter(BulkWriterOptions.builder().setExecutor(timeoutExecutor).build());

    Map<String, Object> data1 = Collections.singletonMap("k1", "value-one");
    Map<String, Object> data2 = Collections.singletonMap("k2", "value-two");
    Write write1 = UpdateBuilder.buildSetWrite(firestoreMock, doc1, data1, SetOptions.OVERWRITE);
    Write write2 = UpdateBuilder.buildSetWrite(firestoreMock, doc2, data2, SetOptions.OVERWRITE);
    int exactTwoDocBatchSize =
        CodedOutputStream.computeStringSize(
                BatchWriteRequest.DATABASE_FIELD_NUMBER, firestoreMock.getDatabaseName())
            + CodedOutputStream.computeMessageSize(
                BatchWriteRequest.REQUEST_OPTIONS_FIELD_NUMBER,
                RequestOptions.newBuilder().addRequestTags("client-tag").build())
            + CodedOutputStream.computeMessageSize(BatchWriteRequest.WRITES_FIELD_NUMBER, write1)
            + CodedOutputStream.computeMessageSize(BatchWriteRequest.WRITES_FIELD_NUMBER, write2);

    // One byte under the exact size of a batch with both writes. The two writes alone would fit,
    // so they are only split into two batches if the request tags are counted.
    final List<BatchWriteRequest> capturedRequests = new CopyOnWriteArrayList<>();
    stubBatchWriteSuccess(capturedRequests);
    taggedBulkWriter.setMaxBatchByteSize(exactTwoDocBatchSize - 1);
    ApiFuture<WriteResult> result1 = taggedBulkWriter.set(doc1, data1);
    ApiFuture<WriteResult> result2 = taggedBulkWriter.set(doc2, data2);
    taggedBulkWriter.close();

    assertEquals(2, capturedRequests.size());
    for (BatchWriteRequest request : capturedRequests) {
      assertEquals(1, request.getWritesCount());
      assertEquals(
          Collections.singletonList("client-tag"),
          request.getRequestOptions().getRequestTagsList());
      assertTrue(request.getSerializedSize() < exactTwoDocBatchSize);
    }
    result1.get();
    result2.get();
  }
}

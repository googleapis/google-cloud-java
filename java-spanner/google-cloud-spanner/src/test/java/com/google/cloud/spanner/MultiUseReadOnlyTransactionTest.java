/*
 * Copyright 2026 Google LLC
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

package com.google.cloud.spanner;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.google.api.core.ApiFuture;
import com.google.cloud.Timestamp;
import com.google.cloud.spanner.SpannerOptions.CloseableExecutorProvider;
import com.google.cloud.spanner.spi.v1.SpannerRpc;
import com.google.common.util.concurrent.MoreExecutors;
import com.google.protobuf.ByteString;
import com.google.spanner.v1.BeginTransactionRequest;
import com.google.spanner.v1.Transaction;
import com.google.spanner.v1.TransactionSelector;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.JUnit4;

/** Unit tests for {@link MultiUseReadOnlyTransaction}. */
@RunWith(JUnit4.class)
public class MultiUseReadOnlyTransactionTest {

  private static final com.google.protobuf.Timestamp READ_TIMESTAMP_PROTO =
      com.google.protobuf.Timestamp.newBuilder().setSeconds(1234L).setNanos(567).build();

  private SessionImpl session;
  private SpannerRpc rpc;
  private ISpan span;
  private TraceWrapper tracer;

  @Before
  public void setUp() {
    session = mock(SessionImpl.class);
    rpc = mock(SpannerRpc.class);
    span = mock(ISpan.class);
    tracer = mock(TraceWrapper.class);
    SpannerImpl spanner = mock(SpannerImpl.class);
    SpannerOptions spannerOptions = mock(SpannerOptions.class);
    when(session.getName()).thenReturn("projects/p/instances/i/databases/d/sessions/s");
    when(session.getSpanner()).thenReturn(spanner);
    when(spanner.getOptions()).thenReturn(spannerOptions);
  }

  private MultiUseReadOnlyTransaction createInlineReadOnlyTransaction() {
    return MultiUseReadOnlyTransaction.newBuilder()
        .setSession(session)
        .setRpc(rpc)
        .setSpan(span)
        .setTracer(tracer)
        .setTimestampBound(TimestampBound.strong())
        .setBeginTransactionOption(Options.BeginTransactionOption.INLINE)
        .build();
  }

  private MultiUseReadOnlyTransaction createExplicitReadOnlyTransaction() {
    return MultiUseReadOnlyTransaction.newBuilder()
        .setSession(session)
        .setRpc(rpc)
        .setSpan(span)
        .setTracer(tracer)
        .setTimestampBound(TimestampBound.strong())
        .setBeginTransactionOption(Options.BeginTransactionOption.EXPLICIT)
        .build();
  }

  private MultiUseReadOnlyTransaction createPreInitializedReadOnlyTransaction(
      ByteString transactionId) {
    return MultiUseReadOnlyTransaction.newBuilder()
        .setSession(session)
        .setRpc(rpc)
        .setSpan(span)
        .setTracer(tracer)
        .setTransactionId(transactionId)
        .setTimestamp(Timestamp.fromProto(READ_TIMESTAMP_PROTO))
        .build();
  }

  @Test
  public void testGetTransactionSelectorSyncFastPathWithExistingTransactionId() {
    ByteString expectedTransactionId = ByteString.copyFromUtf8("ro-tx-sync-1");
    try (MultiUseReadOnlyTransaction transaction =
        createPreInitializedReadOnlyTransaction(expectedTransactionId)) {
      TransactionSelector syncSelector = transaction.getTransactionSelector();
      assertNotNull(syncSelector);
      assertEquals(expectedTransactionId, syncSelector.getId());
      assertFalse(syncSelector.hasBegin());
    }
  }

  @Test
  public void testGetTransactionSelectorAsyncFastPathWithExistingTransactionId() throws Exception {
    ByteString expectedTransactionId = ByteString.copyFromUtf8("ro-tx-async-1");
    try (CloseableExecutorProvider executorProvider =
            SpannerOptions.createAsyncExecutorProvider(1, 60L, TimeUnit.SECONDS);
        MultiUseReadOnlyTransaction transaction =
            createPreInitializedReadOnlyTransaction(expectedTransactionId)) {
      ScheduledThreadPoolExecutor scheduler =
          (ScheduledThreadPoolExecutor) executorProvider.getExecutor();

      ApiFuture<TransactionSelector> asyncSelectorFuture =
          transaction.getTransactionSelectorAsync(scheduler);
      assertTrue(asyncSelectorFuture.isDone());
      assertEquals(expectedTransactionId, asyncSelectorFuture.get(1, TimeUnit.SECONDS).getId());
      assertTrue(scheduler.getQueue().isEmpty());
    }
  }

  @Test(timeout = 10_000L)
  public void testGetTransactionSelectorAsyncInlineClaimantAndPendingSiblingResolution()
      throws Exception {
    ByteString expectedTransactionId = ByteString.copyFromUtf8("ro-inline-1");
    try (CloseableExecutorProvider executorProvider =
            SpannerOptions.createAsyncExecutorProvider(1, 60L, TimeUnit.SECONDS);
        MultiUseReadOnlyTransaction transaction = createInlineReadOnlyTransaction()) {
      ScheduledThreadPoolExecutor scheduler =
          (ScheduledThreadPoolExecutor) executorProvider.getExecutor();

      ApiFuture<TransactionSelector> claimantSelectorFuture =
          transaction.getTransactionSelectorAsync(scheduler);
      assertTrue(claimantSelectorFuture.isDone());
      TransactionSelector claimantSelector = claimantSelectorFuture.get(1, TimeUnit.SECONDS);
      assertTrue(claimantSelector.hasBegin());
      assertTrue(claimantSelector.getBegin().hasReadOnly());
      assertTrue(scheduler.getQueue().isEmpty());

      ApiFuture<TransactionSelector> siblingSelectorFuture =
          transaction.getTransactionSelectorAsync(scheduler);
      assertFalse(siblingSelectorFuture.isDone());
      assertEquals(1, scheduler.getQueue().size());

      transaction.onTransactionMetadata(
          Transaction.newBuilder()
              .setId(expectedTransactionId)
              .setReadTimestamp(READ_TIMESTAMP_PROTO)
              .build(),
          /* shouldIncludeId= */ true);

      assertTrue(siblingSelectorFuture.isDone());
      assertEquals(expectedTransactionId, siblingSelectorFuture.get(1, TimeUnit.SECONDS).getId());
      assertTrue(scheduler.getQueue().isEmpty());
      assertEquals(Timestamp.fromProto(READ_TIMESTAMP_PROTO), transaction.getReadTimestamp());
    }
  }

  @Test(timeout = 10_000L)
  public void testGetTransactionSelectorAsyncInlineSiblingTimeoutDoesNotFailClaimant()
      throws Exception {
    ByteString expectedTransactionId = ByteString.copyFromUtf8("ro-inline-after-timeout");
    try (CloseableExecutorProvider executorProvider =
            SpannerOptions.createAsyncExecutorProvider(1, 60L, TimeUnit.SECONDS);
        MultiUseReadOnlyTransaction transaction = createInlineReadOnlyTransaction()) {
      transaction.waitForInlineBeginTimeoutMillis = 0L;
      ScheduledThreadPoolExecutor scheduler =
          (ScheduledThreadPoolExecutor) executorProvider.getExecutor();

      transaction.getTransactionSelectorAsync(scheduler);
      ApiFuture<TransactionSelector> siblingSelectorFuture =
          transaction.getTransactionSelectorAsync(scheduler);

      ExecutionException executionException =
          assertThrows(
              ExecutionException.class, () -> siblingSelectorFuture.get(5, TimeUnit.SECONDS));
      assertTrue(executionException.getCause() instanceof SpannerException);
      assertEquals(
          ErrorCode.DEADLINE_EXCEEDED,
          ((SpannerException) executionException.getCause()).getErrorCode());

      // The claimant can still complete normally after a sibling times out.
      transaction.onTransactionMetadata(
          Transaction.newBuilder()
              .setId(expectedTransactionId)
              .setReadTimestamp(READ_TIMESTAMP_PROTO)
              .build(),
          /* shouldIncludeId= */ true);
      assertEquals(expectedTransactionId, transaction.getTransactionId());
      assertEquals(expectedTransactionId, transaction.getTransactionSelector().getId());
    }
  }

  @Test(timeout = 10_000L)
  public void testGetTransactionSelectorAsyncCancelIgnoresLateTimeoutTask() {
    List<Runnable> capturedTasks = new ArrayList<>();
    ScheduledThreadPoolExecutor customScheduler =
        new ScheduledThreadPoolExecutor(1) {
          @Override
          public ScheduledFuture<?> schedule(Runnable command, long delay, TimeUnit unit) {
            capturedTasks.add(command);
            return super.schedule(command, delay, unit);
          }
        };
    customScheduler.setRemoveOnCancelPolicy(false);
    try (MultiUseReadOnlyTransaction transaction = createInlineReadOnlyTransaction()) {
      transaction.getTransactionSelectorAsync(customScheduler);
      ApiFuture<TransactionSelector> cancelledSiblingFuture =
          transaction.getTransactionSelectorAsync(customScheduler);

      assertEquals(1, capturedTasks.size());
      assertTrue(cancelledSiblingFuture.cancel(false));

      capturedTasks.get(0).run();
      assertTrue(cancelledSiblingFuture.isCancelled());
      transaction.onDone(/* withBeginTransaction= */ true);
    } finally {
      customScheduler.shutdownNow();
    }
  }

  @Test(timeout = 10_000L)
  public void testGetTransactionSelectorAsyncResolveIgnoresLateTimeoutTask() throws Exception {
    List<Runnable> capturedTasks = new ArrayList<>();
    ScheduledThreadPoolExecutor customScheduler =
        new ScheduledThreadPoolExecutor(1) {
          @Override
          public ScheduledFuture<?> schedule(Runnable command, long delay, TimeUnit unit) {
            capturedTasks.add(command);
            return super.schedule(command, delay, unit);
          }
        };
    customScheduler.setRemoveOnCancelPolicy(false);
    try (MultiUseReadOnlyTransaction transaction = createInlineReadOnlyTransaction()) {
      ByteString expectedTransactionId = ByteString.copyFromUtf8("tx-resolved");
      transaction.getTransactionSelectorAsync(customScheduler);
      ApiFuture<TransactionSelector> resolvedSiblingFuture =
          transaction.getTransactionSelectorAsync(customScheduler);
      assertEquals(1, capturedTasks.size());

      transaction.onTransactionMetadata(
          Transaction.newBuilder()
              .setId(expectedTransactionId)
              .setReadTimestamp(READ_TIMESTAMP_PROTO)
              .build(),
          /* shouldIncludeId= */ true);
      assertTrue(resolvedSiblingFuture.isDone());

      capturedTasks.get(0).run();
      assertEquals(expectedTransactionId, resolvedSiblingFuture.get(1, TimeUnit.SECONDS).getId());
    } finally {
      customScheduler.shutdownNow();
    }
  }

  @Test(timeout = 10_000L)
  public void testOnTransactionMetadataCompletesTransactionIdFutureOutsideTxnLock()
      throws Exception {
    ByteString expectedTransactionId = ByteString.copyFromUtf8("ro-inline-lock-probe");
    ExecutorService probeExecutor = Executors.newSingleThreadExecutor();
    try (CloseableExecutorProvider executorProvider =
            SpannerOptions.createAsyncExecutorProvider(1, 60L, TimeUnit.SECONDS);
        MultiUseReadOnlyTransaction transaction = createInlineReadOnlyTransaction()) {
      ScheduledThreadPoolExecutor scheduler =
          (ScheduledThreadPoolExecutor) executorProvider.getExecutor();

      transaction.getTransactionSelectorAsync(scheduler);
      ApiFuture<TransactionSelector> siblingSelectorFuture =
          transaction.getTransactionSelectorAsync(scheduler);

      AtomicBoolean probeExecuted = new AtomicBoolean();
      AtomicReference<Throwable> probeFailure = new AtomicReference<>();
      siblingSelectorFuture.addListener(
          () -> {
            probeExecuted.set(true);
            try {
              // Runs synchronously from transactionIdFuture's directExecutor() callback. Acquiring
              // txnLock from another thread would deadlock if txnLock were still held.
              assertEquals(
                  Timestamp.fromProto(READ_TIMESTAMP_PROTO),
                  probeExecutor.submit(transaction::getReadTimestamp).get(2, TimeUnit.SECONDS));
            } catch (Throwable throwable) {
              probeFailure.set(throwable);
            }
          },
          MoreExecutors.directExecutor());

      transaction.onTransactionMetadata(
          Transaction.newBuilder()
              .setId(expectedTransactionId)
              .setReadTimestamp(READ_TIMESTAMP_PROTO)
              .build(),
          /* shouldIncludeId= */ true);

      assertTrue(probeExecuted.get());
      assertNull(probeFailure.get());
      assertEquals(expectedTransactionId, siblingSelectorFuture.get(1, TimeUnit.SECONDS).getId());
    } finally {
      probeExecutor.shutdownNow();
    }
  }

  @Test(timeout = 10_000L)
  public void testOnDoneCompletesTransactionIdFutureOutsideTxnLock() {
    ExecutorService probeExecutor = Executors.newSingleThreadExecutor();
    try (CloseableExecutorProvider executorProvider =
            SpannerOptions.createAsyncExecutorProvider(1, 60L, TimeUnit.SECONDS);
        MultiUseReadOnlyTransaction transaction = createInlineReadOnlyTransaction()) {
      ScheduledThreadPoolExecutor scheduler =
          (ScheduledThreadPoolExecutor) executorProvider.getExecutor();

      transaction.getTransactionSelectorAsync(scheduler);
      ApiFuture<TransactionSelector> siblingSelectorFuture =
          transaction.getTransactionSelectorAsync(scheduler);

      AtomicBoolean probeExecuted = new AtomicBoolean();
      AtomicReference<Throwable> probeFailure = new AtomicReference<>();
      siblingSelectorFuture.addListener(
          () -> {
            probeExecuted.set(true);
            try {
              // getReadTimestamp() acquires txnLock, so running it on another thread verifies
              // failTransactionIdFuture did not complete transactionIdFuture while holding txnLock.
              probeExecutor
                  .submit(
                      () -> {
                        assertThrows(IllegalStateException.class, transaction::getReadTimestamp);
                        return null;
                      })
                  .get(2, TimeUnit.SECONDS);
            } catch (Throwable throwable) {
              probeFailure.set(throwable);
            }
          },
          MoreExecutors.directExecutor());

      transaction.onDone(/* withBeginTransaction= */ true);

      assertTrue(probeExecuted.get());
      assertNull(probeFailure.get());
      ExecutionException executionException =
          assertThrows(
              ExecutionException.class, () -> siblingSelectorFuture.get(1, TimeUnit.SECONDS));
      assertEquals(
          ErrorCode.FAILED_PRECONDITION,
          ((SpannerException) executionException.getCause()).getErrorCode());
    } finally {
      probeExecutor.shutdownNow();
    }
  }

  @Test(timeout = 10_000L)
  public void testLateOnTransactionMetadataIgnoredAfterOnDoneFailsTransaction() {
    try (MultiUseReadOnlyTransaction transaction = createInlineReadOnlyTransaction()) {
      transaction.getTransactionSelector();
      transaction.onDone(/* withBeginTransaction= */ true);

      // A late onTransactionMetadata after failure already claimed transactionIdFuture must not
      // populate either transactionId or timestamp.
      transaction.onTransactionMetadata(
          Transaction.newBuilder()
              .setId(ByteString.copyFromUtf8("late-id"))
              .setReadTimestamp(READ_TIMESTAMP_PROTO)
              .build(),
          /* shouldIncludeId= */ true);
      assertNull(transaction.getTransactionId());
      assertThrows(IllegalStateException.class, transaction::getReadTimestamp);
    }
  }

  @Test(timeout = 10_000L)
  public void testLateOnTransactionMetadataWithoutIdIgnoredAfterOnDoneFailsTransaction() {
    try (MultiUseReadOnlyTransaction transaction = createInlineReadOnlyTransaction()) {
      transaction.getTransactionSelector();
      transaction.onDone(/* withBeginTransaction= */ true);

      // Even if a late metadata callback arrives with shouldIncludeId = false after failure already
      // claimed transactionIdFuture, it must not populate timestamp while transactionId is null.
      transaction.onTransactionMetadata(
          Transaction.newBuilder().setReadTimestamp(READ_TIMESTAMP_PROTO).build(),
          /* shouldIncludeId= */ false);
      assertNull(transaction.getTransactionId());
      assertThrows(IllegalStateException.class, transaction::getReadTimestamp);
    }
  }

  @Test
  public void testExplicitModeUninitializedThrowsIllegalState() {
    try (CloseableExecutorProvider executorProvider =
            SpannerOptions.createAsyncExecutorProvider(1, 60L, TimeUnit.SECONDS);
        MultiUseReadOnlyTransaction transaction = createExplicitReadOnlyTransaction()) {
      ScheduledThreadPoolExecutor scheduler =
          (ScheduledThreadPoolExecutor) executorProvider.getExecutor();
      assertThrows(IllegalStateException.class, transaction::getTransactionSelector);
      assertThrows(
          IllegalStateException.class, () -> transaction.getTransactionSelectorAsync(scheduler));
    }
  }

  @Test(timeout = 10_000L)
  public void testInitTransactionAllowsConcurrentCloseAsync() throws Exception {
    ByteString expectedTransactionId = ByteString.copyFromUtf8("ro-explicit-1");
    ExecutorService probeExecutor = Executors.newSingleThreadExecutor();
    try (MultiUseReadOnlyTransaction transaction = createExplicitReadOnlyTransaction()) {
      AtomicReference<ApiFuture<Void>> closeFutureReference = new AtomicReference<>();
      AtomicBoolean closeListenerExecuted = new AtomicBoolean();
      AtomicReference<Throwable> probeFailure = new AtomicReference<>();
      when(rpc.beginTransaction(any(BeginTransactionRequest.class), any(), anyBoolean()))
          .thenAnswer(
              invocation -> {
                ApiFuture<Void> closeFuture = transaction.closeAsync();
                closeFutureReference.set(closeFuture);
                assertFalse(closeFuture.isDone());
                closeFuture.addListener(
                    () -> {
                      closeListenerExecuted.set(true);
                      try {
                        assertEquals(
                            Timestamp.fromProto(READ_TIMESTAMP_PROTO),
                            probeExecutor
                                .submit(transaction::getReadTimestamp)
                                .get(2, TimeUnit.SECONDS));
                      } catch (Throwable throwable) {
                        probeFailure.set(throwable);
                      }
                    },
                    MoreExecutors.directExecutor());
                return Transaction.newBuilder()
                    .setId(expectedTransactionId)
                    .setReadTimestamp(READ_TIMESTAMP_PROTO)
                    .build();
              });

      transaction.initTransaction();

      assertEquals(expectedTransactionId, transaction.getTransactionId());
      assertNotNull(closeFutureReference.get());
      closeFutureReference.get().get(2, TimeUnit.SECONDS);
      assertTrue(closeFutureReference.get().isDone());
      assertTrue(closeListenerExecuted.get());
      assertNull(probeFailure.get());
    } finally {
      probeExecutor.shutdownNow();
    }
  }

  @Test(timeout = 10_000L)
  public void testOnErrorFailsPendingInlineSibling() {
    try (CloseableExecutorProvider executorProvider =
            SpannerOptions.createAsyncExecutorProvider(1, 60L, TimeUnit.SECONDS);
        MultiUseReadOnlyTransaction transaction = createInlineReadOnlyTransaction()) {
      ScheduledThreadPoolExecutor scheduler =
          (ScheduledThreadPoolExecutor) executorProvider.getExecutor();

      transaction.getTransactionSelectorAsync(scheduler);
      ApiFuture<TransactionSelector> pendingSiblingFuture =
          transaction.getTransactionSelectorAsync(scheduler);
      assertFalse(pendingSiblingFuture.isDone());

      transaction.onError(
          SpannerExceptionFactory.newSpannerException(ErrorCode.UNAVAILABLE, "backend unavailable"),
          /* withBeginTransaction= */ true,
          /* lastStatement= */ false);

      ExecutionException executionException =
          assertThrows(
              ExecutionException.class, () -> pendingSiblingFuture.get(1, TimeUnit.SECONDS));
      assertEquals(
          ErrorCode.UNAVAILABLE, ((SpannerException) executionException.getCause()).getErrorCode());
      assertTrue(scheduler.getQueue().isEmpty());
    }
  }

  @Test(timeout = 10_000L)
  public void testConcurrentGetTransactionSelectorAsyncElectsSingleClaimant() throws Exception {
    int workerCount = 8;
    ByteString expectedTransactionId = ByteString.copyFromUtf8("ro-concurrent-inline");
    ExecutorService workerPool = Executors.newFixedThreadPool(workerCount);
    try (CloseableExecutorProvider executorProvider =
            SpannerOptions.createAsyncExecutorProvider(1, 60L, TimeUnit.SECONDS);
        MultiUseReadOnlyTransaction transaction = createInlineReadOnlyTransaction()) {
      ScheduledThreadPoolExecutor scheduler =
          (ScheduledThreadPoolExecutor) executorProvider.getExecutor();
      CyclicBarrier startBarrier = new CyclicBarrier(workerCount);
      List<Future<ApiFuture<TransactionSelector>>> selectorFutureCalls = new ArrayList<>();
      for (int index = 0; index < workerCount; index++) {
        selectorFutureCalls.add(
            workerPool.submit(
                () -> {
                  startBarrier.await(5, TimeUnit.SECONDS);
                  return transaction.getTransactionSelectorAsync(scheduler);
                }));
      }

      AtomicInteger claimantCount = new AtomicInteger();
      List<ApiFuture<TransactionSelector>> siblingSelectorFutures = new ArrayList<>();
      for (Future<ApiFuture<TransactionSelector>> selectorFutureCall : selectorFutureCalls) {
        ApiFuture<TransactionSelector> selectorFuture = selectorFutureCall.get(5, TimeUnit.SECONDS);
        if (selectorFuture.isDone()) {
          TransactionSelector selector = selectorFuture.get(1, TimeUnit.SECONDS);
          assertTrue(selector.hasBegin());
          claimantCount.incrementAndGet();
        } else {
          siblingSelectorFutures.add(selectorFuture);
        }
      }
      assertEquals(1, claimantCount.get());
      assertEquals(workerCount - 1, siblingSelectorFutures.size());
      assertEquals(workerCount - 1, scheduler.getQueue().size());

      transaction.onTransactionMetadata(
          Transaction.newBuilder()
              .setId(expectedTransactionId)
              .setReadTimestamp(READ_TIMESTAMP_PROTO)
              .build(),
          /* shouldIncludeId= */ true);

      for (ApiFuture<TransactionSelector> siblingSelectorFuture : siblingSelectorFutures) {
        assertTrue(siblingSelectorFuture.isDone());
        assertEquals(expectedTransactionId, siblingSelectorFuture.get(1, TimeUnit.SECONDS).getId());
      }
      assertTrue(scheduler.getQueue().isEmpty());
    } finally {
      workerPool.shutdownNow();
    }
  }

  @Test(timeout = 10_000L)
  public void testSyncGetTransactionSelectorInlineAfterMetadataReturnsTransactionId() {
    ByteString expectedTransactionId = ByteString.copyFromUtf8("ro-sync-inline");
    try (MultiUseReadOnlyTransaction transaction = createInlineReadOnlyTransaction()) {
      TransactionSelector claimantSelector = transaction.getTransactionSelector();
      assertNotNull(claimantSelector);
      assertTrue(claimantSelector.hasBegin());
      assertTrue(claimantSelector.getBegin().hasReadOnly());

      transaction.onTransactionMetadata(
          Transaction.newBuilder()
              .setId(expectedTransactionId)
              .setReadTimestamp(READ_TIMESTAMP_PROTO)
              .build(),
          /* shouldIncludeId= */ true);

      TransactionSelector siblingSelector = transaction.getTransactionSelector();
      assertEquals(expectedTransactionId, siblingSelector.getId());
      assertFalse(siblingSelector.hasBegin());
    }
  }

  @Test(timeout = 10_000L)
  public void testSyncGetTransactionSelectorInlineClaimantFailurePropagates() {
    try (MultiUseReadOnlyTransaction transaction = createInlineReadOnlyTransaction()) {
      assertTrue(transaction.getTransactionSelector().hasBegin());
      transaction.onDone(/* withBeginTransaction= */ true);

      SpannerException exception =
          assertThrows(SpannerException.class, transaction::getTransactionSelector);
      assertEquals(ErrorCode.FAILED_PRECONDITION, exception.getErrorCode());
    }
  }

  @Test(timeout = 10_000L)
  public void testSyncGetTransactionSelectorInlineTimeoutThrowsDeadlineExceeded() {
    try (MultiUseReadOnlyTransaction transaction = createInlineReadOnlyTransaction()) {
      transaction.waitForInlineBeginTimeoutMillis = 0L;
      assertTrue(transaction.getTransactionSelector().hasBegin());

      SpannerException timeoutException =
          assertThrows(SpannerException.class, transaction::getTransactionSelector);
      assertEquals(ErrorCode.DEADLINE_EXCEEDED, timeoutException.getErrorCode());
      transaction.onDone(/* withBeginTransaction= */ true);
    }
  }
}

/*
 * Copyright 2019 Google LLC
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
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.anyMap;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.google.api.core.ApiFuture;
import com.google.api.core.ApiFutures;
import com.google.api.core.SettableApiFuture;
import com.google.cloud.spanner.SpannerOptions.CloseableExecutorProvider;
import com.google.cloud.spanner.TransactionManager.TransactionState;
import com.google.cloud.spanner.TransactionRunnerImpl.TransactionContextImpl;
import com.google.cloud.spanner.XGoogSpannerRequestId.NoopRequestIdCreator;
import com.google.cloud.spanner.spi.v1.SpannerRpc;
import com.google.cloud.spanner.v1.stub.SpannerStubSettings;
import com.google.common.util.concurrent.MoreExecutors;
import com.google.protobuf.ByteString;
import com.google.protobuf.Timestamp;
import com.google.rpc.Code;
import com.google.rpc.Status;
import com.google.spanner.v1.CommitRequest;
import com.google.spanner.v1.ExecuteBatchDmlRequest;
import com.google.spanner.v1.ExecuteBatchDmlResponse;
import com.google.spanner.v1.ExecuteSqlRequest;
import com.google.spanner.v1.MultiplexedSessionPrecommitToken;
import com.google.spanner.v1.ResultSetMetadata;
import com.google.spanner.v1.ResultSetStats;
import com.google.spanner.v1.Transaction;
import com.google.spanner.v1.TransactionOptions;
import com.google.spanner.v1.TransactionSelector;
import io.opentelemetry.api.common.Attributes;
import java.util.ArrayList;
import java.util.Collections;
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
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

@RunWith(JUnit4.class)
public class TransactionContextImplTest {

  @Mock private SpannerRpc rpc;

  @Mock private SessionImpl session;

  @Mock private ISpan span;
  @Mock private TraceWrapper tracer;

  @SuppressWarnings("unchecked")
  @Before
  public void setup() {
    MockitoAnnotations.initMocks(this);
    when(rpc.commitAsync(any(CommitRequest.class), anyMap()))
        .thenReturn(
            ApiFutures.immediateFuture(
                com.google.spanner.v1.CommitResponse.newBuilder()
                    .setCommitTimestamp(Timestamp.newBuilder().setSeconds(99L).setNanos(10).build())
                    .build()));
    when(rpc.getRequestIdCreator()).thenReturn(NoopRequestIdCreator.INSTANCE);
    when(session.getName()).thenReturn("test");
    when(session.getRequestIdCreator()).thenReturn(NoopRequestIdCreator.INSTANCE);
    when(session.defaultTransactionOptions()).thenReturn(TransactionOptions.getDefaultInstance());
    SpannerImpl spanner = mock(SpannerImpl.class);
    SpannerOptions spannerOptions = mock(SpannerOptions.class);
    when(spanner.getOptions()).thenReturn(spannerOptions);
    when(session.getSpanner()).thenReturn(spanner);
    doNothing().when(span).setStatus(any(Throwable.class));
    doNothing().when(span).end();
    doNothing().when(span).addAnnotation("Starting Commit");
    when(tracer.createStatementAttributes(any(Statement.class), any()))
        .thenReturn(Attributes.empty());
    when(tracer.createStatementBatchAttributes(any(Iterable.class), any()))
        .thenReturn(Attributes.empty());
    when(tracer.spanBuilderWithExplicitParent(SpannerImpl.COMMIT, span)).thenReturn(span);
    when(tracer.spanBuilderWithExplicitParent(
            eq(SpannerImpl.COMMIT), eq(span), any(Attributes.class)))
        .thenReturn(span);
    when(tracer.spanBuilderWithExplicitParent(
            eq(SpannerImpl.BATCH_UPDATE), eq(span), any(Attributes.class)))
        .thenReturn(span);
    when(tracer.spanBuilderWithExplicitParent(
            eq(SpannerImpl.UPDATE), eq(span), any(Attributes.class)))
        .thenReturn(span);
    when(rpc.getCommitRetrySettings())
        .thenReturn(SpannerStubSettings.newBuilder().commitSettings().getRetrySettings());
  }

  private TransactionContextImpl createContext() {
    return TransactionContextImpl.newBuilder()
        .setSession(session)
        .setRpc(rpc)
        .setSpan(span)
        .setTracer(tracer)
        .setTransactionId(ByteString.copyFromUtf8("test"))
        .setOptions(Options.fromTransactionOptions())
        .build();
  }

  private TransactionContextImpl createInlineBeginContext() {
    return TransactionContextImpl.newBuilder()
        .setSession(session)
        .setRpc(rpc)
        .setSpan(span)
        .setTracer(tracer)
        .setOptions(Options.fromTransactionOptions())
        .build();
  }

  @Test
  public void testCanBufferBeforeCommit() {
    try (TransactionContextImpl context = createContext()) {
      context.buffer(Mutation.delete("test", KeySet.all()));
    }
  }

  @Test
  public void testCanBufferAsyncBeforeCommit() {
    try (TransactionContextImpl context = createContext()) {
      context.bufferAsync(Mutation.delete("test", KeySet.all()));
    }
  }

  @Test
  public void testCanBufferIterableBeforeCommit() {
    try (TransactionContextImpl context = createContext()) {
      context.buffer(Collections.singleton(Mutation.delete("test", KeySet.all())));
    }
  }

  @Test
  public void testCanBufferIterableAsyncBeforeCommit() {
    try (TransactionContextImpl context = createContext()) {
      context.bufferAsync(Collections.singleton(Mutation.delete("test", KeySet.all())));
    }
  }

  @Test
  public void testCannotBufferAfterCommit() {
    try (TransactionContextImpl context = createContext()) {
      context.commit();
      assertThrows(
          IllegalStateException.class, () -> context.buffer(Mutation.delete("test", KeySet.all())));
    }
  }

  @Test
  public void testCannotBufferAsyncAfterCommit() {
    try (TransactionContextImpl context = createContext()) {
      context.commit();
      assertThrows(
          IllegalStateException.class,
          () -> context.bufferAsync(Mutation.delete("test", KeySet.all())));
    }
  }

  @Test
  public void testCannotBufferIterableAfterCommit() {
    try (TransactionContextImpl context = createContext()) {
      context.commit();
      assertThrows(
          IllegalStateException.class,
          () -> context.buffer(Collections.singleton(Mutation.delete("test", KeySet.all()))));
    }
  }

  @Test
  public void testCannotBufferIterableAsyncAfterCommit() {
    try (TransactionContextImpl context = createContext()) {
      context.commit();
      assertThrows(
          IllegalStateException.class,
          () -> context.bufferAsync(Collections.singleton(Mutation.delete("test", KeySet.all()))));
    }
  }

  @Test
  public void testCannotCommitTwice() {
    try (TransactionContextImpl context = createContext()) {
      context.commit();
      assertThrows(IllegalStateException.class, () -> context.commit());
    }
  }

  @Test(expected = AbortedException.class)
  public void batchDmlAborted() {
    batchDml(Code.ABORTED_VALUE);
  }

  @Test(expected = SpannerBatchUpdateException.class)
  public void batchDmlException() {
    batchDml(Code.FAILED_PRECONDITION_VALUE);
  }

  @SuppressWarnings("unchecked")
  @Test
  public void testReturnCommitStats() {
    ByteString transactionId = ByteString.copyFromUtf8("test");

    try (TransactionContextImpl context =
        TransactionContextImpl.newBuilder()
            .setSession(session)
            .setRpc(rpc)
            .setSpan(span)
            .setTracer(tracer)
            .setTransactionId(transactionId)
            .setOptions(Options.fromTransactionOptions(Options.commitStats()))
            .build()) {
      context.commitAsync();
      CommitRequest request =
          CommitRequest.newBuilder()
              .setReturnCommitStats(true)
              .setSession(session.getName())
              .setTransactionId(transactionId)
              .build();
      verify(rpc).commitAsync(eq(request), anyMap());
    }
  }

  @SuppressWarnings("unchecked")
  private void batchDml(int status) {
    SessionImpl session = mock(SessionImpl.class);
    when(session.getName()).thenReturn("test");
    when(session.getRequestIdCreator()).thenReturn(NoopRequestIdCreator.INSTANCE);
    SpannerImpl spanner = mock(SpannerImpl.class);
    SpannerOptions spannerOptions = mock(SpannerOptions.class);
    when(spanner.getOptions()).thenReturn(spannerOptions);
    when(session.getSpanner()).thenReturn(spanner);
    SpannerRpc rpc = mock(SpannerRpc.class);
    ExecuteBatchDmlResponse response =
        ExecuteBatchDmlResponse.newBuilder()
            .setStatus(Status.newBuilder().setCode(status).build())
            .build();
    Statement statement = Statement.of("UPDATE FOO SET BAR=1");

    when(rpc.executeBatchDml(Mockito.any(ExecuteBatchDmlRequest.class), Mockito.anyMap()))
        .thenReturn(response);
    try (TransactionContextImpl impl =
        TransactionContextImpl.newBuilder()
            .setSession(session)
            .setRpc(rpc)
            .setTransactionId(ByteString.copyFromUtf8("test"))
            .setOptions(Options.fromTransactionOptions())
            .setTracer(tracer)
            .setSpan(span)
            .build()) {
      impl.batchUpdate(Collections.singletonList(statement));
    }
  }

  @SuppressWarnings("unchecked")
  @Test
  public void testExecuteUpdateAsyncRecordsTransactionMetadataBeforeFutureCompletes() {
    SettableApiFuture<com.google.spanner.v1.ResultSet> rpcFuture = SettableApiFuture.create();
    when(rpc.executeQueryAsync(any(ExecuteSqlRequest.class), any(), anyBoolean()))
        .thenReturn(rpcFuture);
    ByteString expectedTxId = ByteString.copyFromUtf8("tx-1");
    MultiplexedSessionPrecommitToken expectedToken =
        MultiplexedSessionPrecommitToken.newBuilder()
            .setSeqNum(1)
            .setPrecommitToken(ByteString.copyFromUtf8("token-1"))
            .build();
    try (TransactionContextImpl context =
        TransactionContextImpl.newBuilder()
            .setSession(session)
            .setRpc(rpc)
            .setSpan(span)
            .setTracer(tracer)
            .setOptions(Options.fromTransactionOptions())
            .build()) {
      ApiFuture<Long> updateCount =
          context.executeUpdateAsync(Statement.of("UPDATE FOO SET BAR=1"));
      AtomicBoolean updateDoneWhenIdSet = new AtomicBoolean(true);
      context.transactionIdFuture.addListener(
          () -> updateDoneWhenIdSet.set(updateCount.isDone()), MoreExecutors.directExecutor());

      rpcFuture.set(
          com.google.spanner.v1.ResultSet.newBuilder()
              .setMetadata(
                  ResultSetMetadata.newBuilder()
                      .setTransaction(Transaction.newBuilder().setId(expectedTxId).build())
                      .build())
              .setStats(ResultSetStats.newBuilder().setRowCountExact(1L).build())
              .setPrecommitToken(expectedToken)
              .build());

      assertFalse(updateDoneWhenIdSet.get());
      assertEquals(Long.valueOf(1L), SpannerApiFutures.get(updateCount));
      assertEquals(expectedTxId, context.transactionId);
      assertEquals(expectedToken, context.getLatestPrecommitToken());
    }
  }

  @SuppressWarnings("unchecked")
  @Test
  public void testExecuteUpdateAsyncMissingStatsStillRecordsTransactionId() {
    SettableApiFuture<com.google.spanner.v1.ResultSet> rpcFuture = SettableApiFuture.create();
    when(rpc.executeQueryAsync(any(ExecuteSqlRequest.class), any(), anyBoolean()))
        .thenReturn(rpcFuture);
    ByteString expectedTxId = ByteString.copyFromUtf8("tx-2");
    try (TransactionContextImpl context =
        TransactionContextImpl.newBuilder()
            .setSession(session)
            .setRpc(rpc)
            .setSpan(span)
            .setTracer(tracer)
            .setOptions(Options.fromTransactionOptions())
            .build()) {
      ApiFuture<Long> updateCount = context.executeUpdateAsync(Statement.of("SELECT 1"));

      rpcFuture.set(
          com.google.spanner.v1.ResultSet.newBuilder()
              .setMetadata(
                  ResultSetMetadata.newBuilder()
                      .setTransaction(Transaction.newBuilder().setId(expectedTxId).build())
                      .build())
              .build());

      SpannerException exception =
          assertThrows(SpannerException.class, () -> SpannerApiFutures.get(updateCount));
      assertEquals(ErrorCode.INVALID_ARGUMENT, exception.getErrorCode());
      assertEquals(expectedTxId, context.transactionId);
      assertEquals(expectedTxId, SpannerApiFutures.get(context.transactionIdFuture));
    }
  }

  @Test
  public void testGetTransactionSelectorAsyncFastPathWithExistingTransactionId() throws Exception {
    try (CloseableExecutorProvider executorProvider =
            SpannerOptions.createAsyncExecutorProvider(1, 60L, TimeUnit.SECONDS);
        TransactionContextImpl context = createContext()) {
      ScheduledThreadPoolExecutor scheduler =
          (ScheduledThreadPoolExecutor) executorProvider.getExecutor();

      ApiFuture<TransactionSelector> selectorFuture =
          context.getTransactionSelectorAsync(scheduler);

      assertTrue(selectorFuture.isDone());
      TransactionSelector selector = selectorFuture.get(1, TimeUnit.SECONDS);
      assertEquals(ByteString.copyFromUtf8("test"), selector.getId());
      assertFalse(selector.hasBegin());
      assertTrue(scheduler.getQueue().isEmpty());
    }
  }

  @Test
  public void testGetTransactionSelectorAsyncNullSchedulerThrowsNullPointerException() {
    try (TransactionContextImpl context = createInlineBeginContext()) {
      assertThrows(NullPointerException.class, () -> context.getTransactionSelectorAsync(null));
    }
  }

  @Test
  public void testGetTransactionSelectorAsyncClaimantAndPendingSiblingResolution()
      throws Exception {
    ByteString expectedTransactionId = ByteString.copyFromUtf8("tx-inline-1");
    try (CloseableExecutorProvider executorProvider =
            SpannerOptions.createAsyncExecutorProvider(1, 60L, TimeUnit.SECONDS);
        TransactionContextImpl context = createInlineBeginContext()) {
      ScheduledThreadPoolExecutor scheduler =
          (ScheduledThreadPoolExecutor) executorProvider.getExecutor();

      ApiFuture<TransactionSelector> claimantSelectorFuture =
          context.getTransactionSelectorAsync(scheduler);
      assertTrue(claimantSelectorFuture.isDone());
      assertTrue(claimantSelectorFuture.get(1, TimeUnit.SECONDS).hasBegin());
      assertTrue(scheduler.getQueue().isEmpty());

      ApiFuture<TransactionSelector> siblingSelectorFuture =
          context.getTransactionSelectorAsync(scheduler);
      assertFalse(siblingSelectorFuture.isDone());
      assertEquals(1, scheduler.getQueue().size());

      context.onTransactionMetadata(
          Transaction.newBuilder().setId(expectedTransactionId).build(),
          /* shouldIncludeId= */ true);

      assertTrue(siblingSelectorFuture.isDone());
      assertEquals(expectedTransactionId, siblingSelectorFuture.get(1, TimeUnit.SECONDS).getId());
      assertTrue(scheduler.getQueue().isEmpty());
    }
  }

  @Test
  public void testGetTransactionSelectorAsyncSiblingCancelRemovesTimeoutTask() {
    ByteString expectedTransactionId = ByteString.copyFromUtf8("tx-inline-cancel");
    try (CloseableExecutorProvider executorProvider =
            SpannerOptions.createAsyncExecutorProvider(1, 60L, TimeUnit.SECONDS);
        TransactionContextImpl context = createInlineBeginContext()) {
      ScheduledThreadPoolExecutor scheduler =
          (ScheduledThreadPoolExecutor) executorProvider.getExecutor();

      context.getTransactionSelectorAsync(scheduler);
      ApiFuture<TransactionSelector> siblingSelectorFuture =
          context.getTransactionSelectorAsync(scheduler);
      assertFalse(siblingSelectorFuture.isDone());
      assertEquals(1, scheduler.getQueue().size());

      assertTrue(siblingSelectorFuture.cancel(false));
      assertTrue(siblingSelectorFuture.isCancelled());
      assertTrue(scheduler.getQueue().isEmpty());

      // Claimant metadata arrival after sibling cancellation still records the transaction ID.
      context.onTransactionMetadata(
          Transaction.newBuilder().setId(expectedTransactionId).build(),
          /* shouldIncludeId= */ true);
      assertEquals(expectedTransactionId, context.transactionId);
    }
  }

  @Test
  public void testGetTransactionSelectorAsyncComposedTransformCancelRemovesTimeoutTask() {
    try (CloseableExecutorProvider executorProvider =
            SpannerOptions.createAsyncExecutorProvider(1, 60L, TimeUnit.SECONDS);
        TransactionContextImpl context = createInlineBeginContext()) {
      ScheduledThreadPoolExecutor scheduler =
          (ScheduledThreadPoolExecutor) executorProvider.getExecutor();

      context.getTransactionSelectorAsync(scheduler);
      ApiFuture<TransactionSelector> siblingSelectorFuture =
          context.getTransactionSelectorAsync(scheduler);
      ApiFuture<ByteString> transformedFuture =
          ApiFutures.transform(
              siblingSelectorFuture, TransactionSelector::getId, MoreExecutors.directExecutor());
      assertEquals(1, scheduler.getQueue().size());

      assertTrue(transformedFuture.cancel(false));
      assertTrue(siblingSelectorFuture.isCancelled());
      assertTrue(scheduler.getQueue().isEmpty());
    }
  }

  @Test
  public void testGetTransactionSelectorAsyncSiblingAbortedFailureViaOnError() throws Exception {
    ByteString previousTransactionId = ByteString.copyFromUtf8("previous-tx-1");
    ExecutorService probeExecutor = Executors.newSingleThreadExecutor();
    try (CloseableExecutorProvider executorProvider =
            SpannerOptions.createAsyncExecutorProvider(1, 60L, TimeUnit.SECONDS);
        TransactionContextImpl context =
            TransactionContextImpl.newBuilder()
                .setSession(session)
                .setRpc(rpc)
                .setSpan(span)
                .setTracer(tracer)
                .setPreviousTransactionId(previousTransactionId)
                .setOptions(Options.fromTransactionOptions())
                .build()) {
      ScheduledThreadPoolExecutor scheduler =
          (ScheduledThreadPoolExecutor) executorProvider.getExecutor();

      context.getTransactionSelectorAsync(scheduler);
      ApiFuture<TransactionSelector> pendingSiblingFuture =
          context.getTransactionSelectorAsync(scheduler);
      assertFalse(pendingSiblingFuture.isDone());

      AtomicBoolean probeExecuted = new AtomicBoolean();
      AtomicReference<Throwable> probeFailure = new AtomicReference<>();
      pendingSiblingFuture.addListener(
          () -> {
            probeExecuted.set(true);
            try {
              // Runs synchronously on directExecutor() when onError fails transactionIdFuture:
              // lock must not be held, and aborted/transactionID/retryDelay must already be set.
              assertTrue(probeExecutor.submit(context::isAborted).get(2, TimeUnit.SECONDS));
              ExecutionException executionException =
                  assertThrows(
                      ExecutionException.class,
                      () -> pendingSiblingFuture.get(1, TimeUnit.SECONDS));
              assertTrue(executionException.getCause() instanceof AbortedException);
              AbortedException receivedAborted = (AbortedException) executionException.getCause();
              assertEquals(previousTransactionId, receivedAborted.getTransactionID());
              assertEquals(2000L, receivedAborted.getRetryDelayInMillis());
            } catch (Throwable throwable) {
              probeFailure.set(throwable);
            }
          },
          MoreExecutors.directExecutor());

      AbortedException abortedException =
          (AbortedException)
              SpannerExceptionFactory.asSpannerException(
                  SpannerExceptionFactory.createAbortedExceptionWithRetryDelay(
                      "aborted claimant", null, 2, 0));
      context.onError(
          abortedException, /* withBeginTransaction= */ true, /* lastStatement= */ false);

      assertTrue(probeExecuted.get());
      assertNull(probeFailure.get());
      assertTrue(context.isAborted());
      assertTrue(scheduler.getQueue().isEmpty());
    } finally {
      probeExecutor.shutdownNow();
    }
  }

  @Test
  public void testGetTransactionSelectorAsyncReturnsImmediateFailureAfterInitialStatementAborts() {
    try (CloseableExecutorProvider executorProvider =
            SpannerOptions.createAsyncExecutorProvider(1, 60L, TimeUnit.SECONDS);
        TransactionContextImpl context = createInlineBeginContext()) {
      ScheduledThreadPoolExecutor scheduler =
          (ScheduledThreadPoolExecutor) executorProvider.getExecutor();
      context.getTransactionSelectorAsync(scheduler);
      context.onError(
          SpannerExceptionFactory.newSpannerException(ErrorCode.ABORTED, "aborted claimant"),
          /* withBeginTransaction= */ true,
          /* lastStatement= */ false);

      ApiFuture<TransactionSelector> alreadyFailedSiblingFuture =
          context.getTransactionSelectorAsync(scheduler);
      assertTrue(alreadyFailedSiblingFuture.isDone());
      assertTrue(scheduler.getQueue().isEmpty());
      ExecutionException fastPathExecutionException =
          assertThrows(
              ExecutionException.class, () -> alreadyFailedSiblingFuture.get(1, TimeUnit.SECONDS));
      assertTrue(fastPathExecutionException.getCause() instanceof AbortedException);
    }
  }

  @Test
  public void testGetTransactionSelectorAsyncOnStartFailedPopulatesAbortedStateBeforeListeners()
      throws Exception {
    ByteString previousTransactionId = ByteString.copyFromUtf8("previous-tx-start-failed");
    ExecutorService probeExecutor = Executors.newSingleThreadExecutor();
    try (CloseableExecutorProvider executorProvider =
            SpannerOptions.createAsyncExecutorProvider(1, 60L, TimeUnit.SECONDS);
        TransactionContextImpl context =
            TransactionContextImpl.newBuilder()
                .setSession(session)
                .setRpc(rpc)
                .setSpan(span)
                .setTracer(tracer)
                .setPreviousTransactionId(previousTransactionId)
                .setOptions(Options.fromTransactionOptions())
                .build()) {
      ScheduledThreadPoolExecutor scheduler =
          (ScheduledThreadPoolExecutor) executorProvider.getExecutor();

      context.getTransactionSelectorAsync(scheduler);
      ApiFuture<TransactionSelector> pendingSiblingFuture =
          context.getTransactionSelectorAsync(scheduler);

      AtomicBoolean probeExecuted = new AtomicBoolean();
      AtomicReference<Throwable> probeFailure = new AtomicReference<>();
      pendingSiblingFuture.addListener(
          () -> {
            probeExecuted.set(true);
            try {
              assertTrue(probeExecutor.submit(context::isAborted).get(2, TimeUnit.SECONDS));
              ExecutionException executionException =
                  assertThrows(
                      ExecutionException.class,
                      () -> pendingSiblingFuture.get(1, TimeUnit.SECONDS));
              assertTrue(executionException.getCause() instanceof AbortedException);
              AbortedException receivedAborted = (AbortedException) executionException.getCause();
              assertEquals(previousTransactionId, receivedAborted.getTransactionID());
              assertEquals(3000L, receivedAborted.getRetryDelayInMillis());
            } catch (Throwable throwable) {
              probeFailure.set(throwable);
            }
          },
          MoreExecutors.directExecutor());

      context.onStartFailed(
          /* withBeginTransaction= */ true,
          /* lastStatement= */ false,
          SpannerExceptionFactory.createAbortedExceptionWithRetryDelay(
              "aborted on start", null, 3, 0));

      assertTrue(probeExecuted.get());
      assertNull(probeFailure.get());
      assertTrue(context.isAborted());
      assertTrue(scheduler.getQueue().isEmpty());
    } finally {
      probeExecutor.shutdownNow();
    }
  }

  @Test
  public void testGetTransactionSelectorAsyncSiblingTimeoutMarksAbortedWithTransactionStarter() {
    try (CloseableExecutorProvider executorProvider =
            SpannerOptions.createAsyncExecutorProvider(1, 60L, TimeUnit.SECONDS);
        TransactionContextImpl context =
            TransactionContextImpl.newBuilder()
                .setSession(session)
                .setRpc(rpc)
                .setSpan(span)
                .setTracer(tracer)
                .setTrackTransactionStarter(true)
                .setOptions(Options.fromTransactionOptions())
                .build()) {
      context.waitForTransactionTimeoutMillis = 0L;
      ScheduledThreadPoolExecutor scheduler =
          (ScheduledThreadPoolExecutor) executorProvider.getExecutor();

      context.getTransactionSelectorAsync(scheduler);
      ApiFuture<TransactionSelector> siblingSelectorFuture =
          context.getTransactionSelectorAsync(scheduler);

      ExecutionException executionException =
          assertThrows(
              ExecutionException.class, () -> siblingSelectorFuture.get(5, TimeUnit.SECONDS));
      assertTrue(executionException.getCause() instanceof AbortedException);
      SpannerException timeoutException = (SpannerException) executionException.getCause();
      assertEquals(ErrorCode.ABORTED, timeoutException.getErrorCode());
      assertEquals(1, timeoutException.getSuppressed().length);
      assertTrue(
          timeoutException.getSuppressed()[0].getMessage().contains("Requesting new transaction"));
      assertTrue(context.isAborted());
    }
  }

  @Test
  public void testGetTransactionSelectorAsyncCancelledSiblingTimeoutDoesNotMarkAborted() {
    List<Runnable> capturedTimeoutTasks = new ArrayList<>();
    ScheduledThreadPoolExecutor customScheduler =
        new ScheduledThreadPoolExecutor(1) {
          @Override
          public ScheduledFuture<?> schedule(Runnable command, long delay, TimeUnit unit) {
            capturedTimeoutTasks.add(command);
            return super.schedule(command, delay, unit);
          }
        };
    customScheduler.setRemoveOnCancelPolicy(false);
    try (TransactionContextImpl context = createInlineBeginContext()) {
      context.getTransactionSelectorAsync(customScheduler);
      ApiFuture<TransactionSelector> cancelledSiblingFuture =
          context.getTransactionSelectorAsync(customScheduler);
      assertEquals(1, capturedTimeoutTasks.size());
      assertTrue(cancelledSiblingFuture.cancel(false));

      capturedTimeoutTasks.get(0).run();
      assertFalse(context.isAborted());
    } finally {
      customScheduler.shutdownNow();
    }
  }

  @Test
  public void testGetTransactionSelectorAsyncNonAbortedTerminalFailureDoesNotMarkAborted() {
    try (CloseableExecutorProvider executorProvider =
            SpannerOptions.createAsyncExecutorProvider(1, 60L, TimeUnit.SECONDS);
        TransactionContextImpl context = createInlineBeginContext()) {
      ScheduledThreadPoolExecutor scheduler =
          (ScheduledThreadPoolExecutor) executorProvider.getExecutor();
      context.getTransactionSelectorAsync(scheduler);
      ApiFuture<TransactionSelector> failedSiblingFuture =
          context.getTransactionSelectorAsync(scheduler);

      context.onError(
          SpannerExceptionFactory.newSpannerException(
              ErrorCode.INVALID_ARGUMENT, "invalid statement"),
          /* withBeginTransaction= */ true,
          /* lastStatement= */ true);
      ExecutionException executionException =
          assertThrows(
              ExecutionException.class, () -> failedSiblingFuture.get(1, TimeUnit.SECONDS));
      assertEquals(
          ErrorCode.INVALID_ARGUMENT,
          ((SpannerException) executionException.getCause()).getErrorCode());
      assertFalse(context.isAborted());
      assertTrue(scheduler.getQueue().isEmpty());
    }
  }

  @Test
  public void testGetTransactionSelectorAsyncNonAbortedInitialFailureMarksAborted() {
    try (CloseableExecutorProvider executorProvider =
            SpannerOptions.createAsyncExecutorProvider(1, 60L, TimeUnit.SECONDS);
        TransactionContextImpl context = createInlineBeginContext()) {
      ScheduledThreadPoolExecutor scheduler =
          (ScheduledThreadPoolExecutor) executorProvider.getExecutor();
      context.getTransactionSelectorAsync(scheduler);
      ApiFuture<TransactionSelector> pendingSiblingFuture =
          context.getTransactionSelectorAsync(scheduler);

      context.onError(
          SpannerExceptionFactory.newSpannerException(
              ErrorCode.INVALID_ARGUMENT, "invalid initial statement"),
          /* withBeginTransaction= */ true,
          /* lastStatement= */ false);

      ExecutionException executionException =
          assertThrows(
              ExecutionException.class, () -> pendingSiblingFuture.get(1, TimeUnit.SECONDS));
      assertTrue(executionException.getCause() instanceof AbortedException);
      assertEquals(
          ErrorCode.ABORTED, ((SpannerException) executionException.getCause()).getErrorCode());
      assertTrue(context.isAborted());
      assertTrue(scheduler.getQueue().isEmpty());
    }
  }

  @Test
  public void testOnTransactionMetadataRecordsTransactionIdWhenFutureIsNull() {
    ByteString expectedTransactionId = ByteString.copyFromUtf8("tx-null-future");
    try (TransactionContextImpl context = createInlineBeginContext()) {
      context.onTransactionMetadata(
          Transaction.newBuilder().setId(expectedTransactionId).build(),
          /* shouldIncludeId= */ false);
      assertEquals(expectedTransactionId, context.transactionId);
    }
  }

  @Test
  public void testOnTransactionMetadataCompletesFutureOutsideLock() throws Exception {
    ByteString expectedTransactionId = ByteString.copyFromUtf8("tx-outside-lock");
    ExecutorService probeExecutor = Executors.newSingleThreadExecutor();
    try (TransactionContextImpl context = createInlineBeginContext()) {
      context.getTransactionSelector();
      AtomicReference<Throwable> probeFailure = new AtomicReference<>();
      AtomicBoolean probeExecuted = new AtomicBoolean();
      context.transactionIdFuture.addListener(
          () -> {
            probeExecuted.set(true);
            try {
              assertFalse(probeExecutor.submit(context::isAborted).get(2, TimeUnit.SECONDS));
            } catch (Throwable throwable) {
              probeFailure.set(throwable);
            }
          },
          MoreExecutors.directExecutor());
      context.onTransactionMetadata(
          Transaction.newBuilder().setId(expectedTransactionId).build(),
          /* shouldIncludeId= */ true);
      assertTrue(probeExecuted.get());
      assertNull(probeFailure.get());
    } finally {
      probeExecutor.shutdownNow();
    }
  }

  @Test
  public void testOnTransactionMetadataIgnoredAfterOnDoneFailsFuture() {
    ByteString expectedTransactionId = ByteString.copyFromUtf8("tx-after-done");
    try (TransactionContextImpl context = createInlineBeginContext()) {
      context.getTransactionSelector();
      context.onDone(/* withBeginTransaction= */ true);
      context.onTransactionMetadata(
          Transaction.newBuilder().setId(expectedTransactionId).build(),
          /* shouldIncludeId= */ true);
      assertNull(context.transactionId);
      ExecutionException executionException =
          assertThrows(
              ExecutionException.class, () -> context.transactionIdFuture.get(1, TimeUnit.SECONDS));
      assertEquals(
          ErrorCode.FAILED_PRECONDITION,
          ((SpannerException) executionException.getCause()).getErrorCode());
    }
  }

  @Test
  public void testSyncDmlSiblingTimeoutCloseSkipsRollbackInTransactionManager() {
    try (TransactionContextImpl abortedContext = createInlineBeginContext();
        TransactionManagerImpl manager = new TransactionManagerImpl(session, span, tracer)) {
      abortedContext.waitForTransactionTimeoutMillis = 0L;
      when(session.newTransaction(eq(Options.fromTransactionOptions()), any(ByteString.class)))
          .thenReturn(abortedContext);
      TransactionContext transaction = manager.begin();
      assertTrue(((TransactionContextImpl) transaction).getTransactionSelector().hasBegin());
      assertThrows(
          AbortedException.class,
          () -> transaction.executeUpdate(Statement.of("UPDATE FOO SET BAR = 1")));
      assertTrue(abortedContext.isAborted());
    }
    verify(rpc, never()).rollbackAsync(any(), anyMap());
  }

  @Test
  public void testSyncDmlSiblingTimeoutAllowsResetForRetryInTransactionManager() {
    try (TransactionContextImpl abortedContext = createInlineBeginContext();
        TransactionContextImpl retryContext = createContext();
        TransactionManagerImpl manager = new TransactionManagerImpl(session, span, tracer)) {
      abortedContext.waitForTransactionTimeoutMillis = 0L;
      when(session.newTransaction(eq(Options.fromTransactionOptions()), any(ByteString.class)))
          .thenReturn(abortedContext, retryContext);
      TransactionContext transaction = manager.begin();
      assertTrue(((TransactionContextImpl) transaction).getTransactionSelector().hasBegin());
      assertThrows(
          AbortedException.class,
          () -> transaction.executeUpdate(Statement.of("UPDATE FOO SET BAR = 1")));
      assertTrue(abortedContext.isAborted());

      assertThrows(AbortedException.class, manager::commit);
      assertEquals(TransactionState.ABORTED, manager.getState());
      verify(rpc, never()).commitAsync(any(CommitRequest.class), anyMap());

      assertEquals(retryContext, manager.resetForRetry());
      assertEquals(TransactionState.STARTED, manager.getState());
      manager.commit();
      assertEquals(TransactionState.COMMITTED, manager.getState());
    }
    verify(rpc, never()).rollbackAsync(any(), anyMap());
  }

  @Test(timeout = 10_000L)
  public void testConcurrentGetTransactionSelectorAsyncElectsSingleClaimant() throws Exception {
    int workerCount = 8;
    ByteString expectedTransactionId = ByteString.copyFromUtf8("rw-concurrent-inline");
    ExecutorService workerPool = Executors.newFixedThreadPool(workerCount);
    try (CloseableExecutorProvider executorProvider =
            SpannerOptions.createAsyncExecutorProvider(1, 60L, TimeUnit.SECONDS);
        TransactionContextImpl context = createInlineBeginContext()) {
      ScheduledThreadPoolExecutor scheduler =
          (ScheduledThreadPoolExecutor) executorProvider.getExecutor();
      CyclicBarrier startBarrier = new CyclicBarrier(workerCount);
      List<Future<ApiFuture<TransactionSelector>>> selectorFutureCalls = new ArrayList<>();
      for (int index = 0; index < workerCount; index++) {
        selectorFutureCalls.add(
            workerPool.submit(
                () -> {
                  startBarrier.await(5, TimeUnit.SECONDS);
                  return context.getTransactionSelectorAsync(scheduler);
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

      context.onTransactionMetadata(
          Transaction.newBuilder().setId(expectedTransactionId).build(),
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
}

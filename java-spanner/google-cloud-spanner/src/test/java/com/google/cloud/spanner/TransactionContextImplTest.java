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

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.anyMap;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.google.api.core.ApiFuture;
import com.google.api.core.ApiFutures;
import com.google.api.core.ListenableFutureToApiFuture;
import com.google.api.core.SettableApiFuture;
import com.google.api.gax.core.ExecutorProvider;
import com.google.api.gax.rpc.StatusCode;
import com.google.cloud.spanner.SpannerOptions.CloseableExecutorProvider;
import com.google.cloud.spanner.TransactionManager.TransactionState;
import com.google.cloud.spanner.TransactionRunnerImpl.TransactionContextImpl;
import com.google.cloud.spanner.XGoogSpannerRequestId.NoopRequestIdCreator;
import com.google.cloud.spanner.spi.v1.SpannerRpc;
import com.google.cloud.spanner.spi.v1.SpannerRpc.ResultStreamConsumer;
import com.google.cloud.spanner.spi.v1.SpannerRpc.StreamingCall;
import com.google.cloud.spanner.v1.stub.SpannerStubSettings;
import com.google.common.util.concurrent.MoreExecutors;
import com.google.common.util.concurrent.SettableFuture;
import com.google.protobuf.ByteString;
import com.google.protobuf.Empty;
import com.google.protobuf.Timestamp;
import com.google.rpc.Code;
import com.google.rpc.Status;
import com.google.spanner.v1.CommitRequest;
import com.google.spanner.v1.ExecuteBatchDmlRequest;
import com.google.spanner.v1.ExecuteBatchDmlResponse;
import com.google.spanner.v1.ExecuteSqlRequest;
import com.google.spanner.v1.MultiplexedSessionPrecommitToken;
import com.google.spanner.v1.PartialResultSet;
import com.google.spanner.v1.ResultSetMetadata;
import com.google.spanner.v1.ResultSetStats;
import com.google.spanner.v1.RollbackRequest;
import com.google.spanner.v1.StructType;
import com.google.spanner.v1.Transaction;
import com.google.spanner.v1.TransactionOptions;
import com.google.spanner.v1.TransactionSelector;
import io.grpc.Context;
import io.opentelemetry.api.common.Attributes;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Supplier;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.JUnit4;
import org.mockito.ArgumentCaptor;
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
    when(rpc.commitAsync(any(CommitRequest.class), anyMap(), eq(true)))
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
    return createInlineBeginContext(null);
  }

  private TransactionContextImpl createInlineBeginContext(ExecutorProvider executorProvider) {
    return TransactionContextImpl.newBuilder()
        .setSession(session)
        .setRpc(rpc)
        .setSpan(span)
        .setTracer(tracer)
        .setExecutorProvider(executorProvider)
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
      verify(rpc).commitAsync(eq(request), anyMap(), eq(true));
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

    when(rpc.executeBatchDml(Mockito.any(ExecuteBatchDmlRequest.class), Mockito.anyMap(), eq(true)))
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
    verify(rpc, never()).rollbackAsync(any(), anyMap(), anyBoolean());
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
      verify(rpc, never()).commitAsync(any(CommitRequest.class), anyMap(), anyBoolean());

      assertEquals(retryContext, manager.resetForRetry());
      assertEquals(TransactionState.STARTED, manager.getState());
      manager.commit();
      assertEquals(TransactionState.COMMITTED, manager.getState());
    }
    verify(rpc, never()).rollbackAsync(any(), anyMap(), anyBoolean());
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

  private static final class ObservingScheduler extends ScheduledThreadPoolExecutor {
    private final Context.Key<String> contextKey;
    private final List<String> submitContextValues = new CopyOnWriteArrayList<>();

    ObservingScheduler(int corePoolSize, Context.Key<String> contextKey) {
      super(corePoolSize);
      setRemoveOnCancelPolicy(true);
      this.contextKey = contextKey;
    }

    @Override
    public void execute(Runnable command) {
      submitContextValues.add(contextKey.get());
      super.execute(command);
    }
  }

  private static final class RecordingCancelApiFuture<V> extends ListenableFutureToApiFuture<V> {
    private final AtomicReference<Boolean> interruptRequested = new AtomicReference<>();

    RecordingCancelApiFuture() {
      super(SettableFuture.create());
    }

    @Override
    public boolean cancel(boolean mayInterruptIfRunning) {
      interruptRequested.set(mayInterruptIfRunning);
      return super.cancel(mayInterruptIfRunning);
    }
  }

  private static com.google.spanner.v1.ResultSet updateResult(long rowCount) {
    return com.google.spanner.v1.ResultSet.newBuilder()
        .setStats(ResultSetStats.newBuilder().setRowCountExact(rowCount).build())
        .build();
  }

  // Avoid Mockito mocks of ExecutorProvider: it carries @NullMarked, which triggers a JDK 8
  // ArrayStoreException when ByteBuddy reads ElementType.MODULE from @Target reflectively.
  private static ExecutorProvider executorProvider(
      ScheduledExecutorService scheduler, boolean shouldAutoClose) {
    return executorProvider(() -> scheduler, shouldAutoClose);
  }

  private static ExecutorProvider executorProvider(
      Supplier<ScheduledExecutorService> schedulerSupplier, boolean shouldAutoClose) {
    return new ExecutorProvider() {
      @Override
      public boolean shouldAutoClose() {
        return shouldAutoClose;
      }

      @Override
      public ScheduledExecutorService getExecutor() {
        return schedulerSupplier.get();
      }
    };
  }

  private static ExecutorProvider unusedExecutorProvider(AtomicInteger callCount) {
    return new ExecutorProvider() {
      @Override
      public boolean shouldAutoClose() {
        callCount.incrementAndGet();
        throw new AssertionError("ExecutorProvider.shouldAutoClose() should not be called");
      }

      @Override
      public ScheduledExecutorService getExecutor() {
        callCount.incrementAndGet();
        throw new AssertionError("ExecutorProvider.getExecutor() should not be called");
      }
    };
  }

  @SuppressWarnings("unchecked")
  private static ScheduledExecutorService createCapturingScheduler(
      List<Runnable> timeoutTasks, List<Runnable> executedTasks) {
    ScheduledExecutorService scheduler = mock(ScheduledExecutorService.class);
    when(scheduler.schedule(any(Runnable.class), any(Long.class), any(TimeUnit.class)))
        .thenAnswer(
            invocation -> {
              timeoutTasks.add(invocation.getArgument(0, Runnable.class));
              return mock(ScheduledFuture.class);
            });
    doAnswer(
            invocation -> {
              executedTasks.add(invocation.getArgument(0, Runnable.class));
              return null;
            })
        .when(scheduler)
        .execute(any(Runnable.class));
    return scheduler;
  }

  @Test(timeout = 10_000L)
  @SuppressWarnings("unchecked")
  public void testExecuteUpdateAsyncSiblingSuspendsAndRestoresCallerContextAndSpan()
      throws Exception {
    Context.Key<String> contextKey = Context.key("test-dml-resume-key");
    Context siblingContext = Context.ROOT.withValue(contextKey, "sibling");
    Context claimantContext = Context.ROOT.withValue(contextKey, "claimant");
    ByteString expectedTransactionId = ByteString.copyFromUtf8("tx-dml-1");
    ISpan operationSpan = mock(ISpan.class);
    AtomicBoolean spanActive = new AtomicBoolean();
    AtomicBoolean spanActiveDuringRpc = new AtomicBoolean();
    AtomicReference<String> rpcContextValue = new AtomicReference<>();
    AtomicReference<Thread> rpcThread = new AtomicReference<>();
    AtomicReference<Thread> resolvingThread = new AtomicReference<>();
    when(tracer.spanBuilderWithExplicitParent(
            eq(SpannerImpl.UPDATE), eq(span), any(Attributes.class)))
        .thenReturn(operationSpan);
    when(tracer.withSpan(operationSpan))
        .thenAnswer(
            invocation -> {
              spanActive.set(true);
              return (IScope) () -> spanActive.set(false);
            });
    SettableApiFuture<com.google.spanner.v1.ResultSet> rpcFuture = SettableApiFuture.create();
    when(rpc.executeQueryAsync(any(ExecuteSqlRequest.class), anyMap(), anyBoolean()))
        .thenAnswer(
            invocation -> {
              rpcThread.set(Thread.currentThread());
              rpcContextValue.set(contextKey.get());
              spanActiveDuringRpc.set(spanActive.get());
              return rpcFuture;
            });

    ObservingScheduler observingScheduler = new ObservingScheduler(1, contextKey);
    ExecutorProvider provider = executorProvider(observingScheduler, false);

    try (TransactionContextImpl context = createInlineBeginContext(provider)) {
      assertTrue(context.getTransactionSelector().hasBegin());

      AtomicReference<ApiFuture<Long>> updateFutureReference = new AtomicReference<>();
      siblingContext.run(
          () ->
              updateFutureReference.set(
                  context.executeUpdateAsync(Statement.of("UPDATE FOO SET BAR = 1"))));
      ApiFuture<Long> updateFuture = updateFutureReference.get();
      assertFalse(updateFuture.isDone());
      assertEquals(1, observingScheduler.getQueue().size());
      verify(rpc, never()).executeQueryAsync(any(ExecuteSqlRequest.class), anyMap(), anyBoolean());

      claimantContext.run(
          () -> {
            resolvingThread.set(Thread.currentThread());
            context.onTransactionMetadata(
                Transaction.newBuilder().setId(expectedTransactionId).build(),
                /* shouldIncludeId= */ true);
            assertEquals("claimant", contextKey.get());
          });

      ArgumentCaptor<ExecuteSqlRequest> requestCaptor =
          ArgumentCaptor.forClass(ExecuteSqlRequest.class);
      verify(rpc).executeQueryAsync(requestCaptor.capture(), anyMap(), eq(true));
      assertEquals(expectedTransactionId, requestCaptor.getValue().getTransaction().getId());
      assertFalse(requestCaptor.getValue().getTransaction().hasBegin());
      assertSame(resolvingThread.get(), rpcThread.get());
      assertTrue(observingScheduler.submitContextValues.isEmpty());
      assertEquals("sibling", rpcContextValue.get());
      assertTrue(spanActiveDuringRpc.get());
      assertTrue(observingScheduler.getQueue().isEmpty());

      rpcFuture.set(updateResult(3L));
      assertEquals(Long.valueOf(3L), updateFuture.get(5, TimeUnit.SECONDS));
      verify(operationSpan).end();
    } finally {
      observingScheduler.shutdownNow();
    }
  }

  @Test(timeout = 10_000L)
  @SuppressWarnings("unchecked")
  public void testBatchUpdateAsyncSiblingSuspendsUntilTransactionIdResolves() throws Exception {
    ByteString expectedTransactionId = ByteString.copyFromUtf8("tx-batch-dml-1");
    SettableApiFuture<ExecuteBatchDmlResponse> rpcFuture = SettableApiFuture.create();
    when(rpc.executeBatchDmlAsync(any(ExecuteBatchDmlRequest.class), anyMap(), eq(true)))
        .thenReturn(rpcFuture);
    try (CloseableExecutorProvider provider =
            SpannerOptions.createAsyncExecutorProvider(1, 60L, TimeUnit.SECONDS);
        TransactionContextImpl context = createInlineBeginContext(provider)) {
      ScheduledThreadPoolExecutor scheduler = (ScheduledThreadPoolExecutor) provider.getExecutor();
      assertTrue(context.getTransactionSelector().hasBegin());

      ApiFuture<long[]> batchFuture =
          context.batchUpdateAsync(
              Collections.singletonList(Statement.of("UPDATE FOO SET BAR = 1")));
      assertFalse(batchFuture.isDone());
      assertEquals(1, scheduler.getQueue().size());
      verify(rpc, never())
          .executeBatchDmlAsync(any(ExecuteBatchDmlRequest.class), anyMap(), anyBoolean());

      context.onTransactionMetadata(
          Transaction.newBuilder().setId(expectedTransactionId).build(),
          /* shouldIncludeId= */ true);
      assertTrue(scheduler.submit(() -> true).get(5, TimeUnit.SECONDS));

      ArgumentCaptor<ExecuteBatchDmlRequest> requestCaptor =
          ArgumentCaptor.forClass(ExecuteBatchDmlRequest.class);
      verify(rpc).executeBatchDmlAsync(requestCaptor.capture(), anyMap(), eq(true));
      assertEquals(expectedTransactionId, requestCaptor.getValue().getTransaction().getId());
      assertFalse(requestCaptor.getValue().getTransaction().hasBegin());

      rpcFuture.set(
          ExecuteBatchDmlResponse.newBuilder()
              .setStatus(Status.newBuilder().setCode(Code.OK_VALUE).build())
              .addResultSets(
                  com.google.spanner.v1.ResultSet.newBuilder()
                      .setStats(ResultSetStats.newBuilder().setRowCountExact(2L).build())
                      .build())
              .build());
      assertArrayEquals(new long[] {2L}, batchFuture.get(5, TimeUnit.SECONDS));
      verify(span).end();
    }
  }

  @Test(timeout = 10_000L)
  @SuppressWarnings("unchecked")
  public void testExecuteUpdateAsyncSiblingCancelWhileSuspendedRemovesTimerAndAllowsCommit()
      throws Exception {
    ByteString expectedTransactionId = ByteString.copyFromUtf8("tx-dml-cancel");
    try (CloseableExecutorProvider provider =
            SpannerOptions.createAsyncExecutorProvider(1, 60L, TimeUnit.SECONDS);
        TransactionContextImpl context = createInlineBeginContext(provider)) {
      ScheduledThreadPoolExecutor scheduler = (ScheduledThreadPoolExecutor) provider.getExecutor();
      assertTrue(context.getTransactionSelector().hasBegin());

      ApiFuture<Long> updateFuture =
          context.executeUpdateAsync(Statement.of("UPDATE FOO SET BAR = 1"));
      assertEquals(1, scheduler.getQueue().size());

      assertTrue(updateFuture.cancel(true));
      assertTrue(updateFuture.isCancelled());
      assertFalse(context.transactionIdFuture.isCancelled());
      assertTrue(scheduler.getQueue().isEmpty());
      verify(span).end();
      verify(rpc, never()).executeQueryAsync(any(ExecuteSqlRequest.class), anyMap(), anyBoolean());

      context.onTransactionMetadata(
          Transaction.newBuilder().setId(expectedTransactionId).build(),
          /* shouldIncludeId= */ true);
      assertTrue(scheduler.submit(() -> true).get(5, TimeUnit.SECONDS));
      verify(rpc, never()).executeQueryAsync(any(ExecuteSqlRequest.class), anyMap(), anyBoolean());

      CommitResponse commitResponse = context.commitAsync().get(5, TimeUnit.SECONDS);
      assertEquals(99L, commitResponse.getCommitTimestamp().getSeconds());
    }
  }

  @Test(timeout = 10_000L)
  @SuppressWarnings("unchecked")
  public void testExecuteUpdateAsyncSiblingCancelAfterRpcStartsCancelsUnderlyingRpc()
      throws Exception {
    ByteString expectedTransactionId = ByteString.copyFromUtf8("tx-dml-cancel-inflight");
    SettableApiFuture<com.google.spanner.v1.ResultSet> rpcFuture = SettableApiFuture.create();
    when(rpc.executeQueryAsync(any(ExecuteSqlRequest.class), anyMap(), anyBoolean()))
        .thenReturn(rpcFuture);
    try (CloseableExecutorProvider provider =
            SpannerOptions.createAsyncExecutorProvider(1, 60L, TimeUnit.SECONDS);
        TransactionContextImpl context = createInlineBeginContext(provider)) {
      ScheduledThreadPoolExecutor scheduler = (ScheduledThreadPoolExecutor) provider.getExecutor();
      assertTrue(context.getTransactionSelector().hasBegin());

      ApiFuture<Long> updateFuture =
          context.executeUpdateAsync(Statement.of("UPDATE FOO SET BAR = 1"));
      context.onTransactionMetadata(
          Transaction.newBuilder().setId(expectedTransactionId).build(),
          /* shouldIncludeId= */ true);
      assertTrue(scheduler.submit(() -> true).get(5, TimeUnit.SECONDS));
      assertFalse(rpcFuture.isCancelled());

      assertTrue(updateFuture.cancel(true));
      assertTrue(rpcFuture.isCancelled());
    }
  }

  @Test(timeout = 10_000L)
  @SuppressWarnings("unchecked")
  public void testExecuteUpdateAsyncSiblingShutsDownAutoCloseScheduler() throws Exception {
    ScheduledThreadPoolExecutor autoCloseScheduler = new ScheduledThreadPoolExecutor(1);
    autoCloseScheduler.setRemoveOnCancelPolicy(true);
    AtomicInteger getExecutorCalls = new AtomicInteger();
    ExecutorProvider provider =
        executorProvider(
            () -> {
              getExecutorCalls.incrementAndGet();
              return autoCloseScheduler;
            },
            true);
    SettableApiFuture<com.google.spanner.v1.ResultSet> claimantRpcFuture =
        SettableApiFuture.create();
    SettableApiFuture<com.google.spanner.v1.ResultSet> siblingRpcFuture =
        SettableApiFuture.create();
    when(rpc.executeQueryAsync(any(ExecuteSqlRequest.class), anyMap(), anyBoolean()))
        .thenReturn(claimantRpcFuture, siblingRpcFuture);
    try (TransactionContextImpl context = createInlineBeginContext(provider)) {
      context.executeUpdateAsync(Statement.of("UPDATE FOO SET BAR = 1"));
      assertEquals(0, getExecutorCalls.get());

      ApiFuture<Long> siblingFuture =
          context.executeUpdateAsync(Statement.of("UPDATE FOO SET BAR = 2"));
      assertEquals(1, getExecutorCalls.get());
      assertFalse(autoCloseScheduler.isShutdown());

      claimantRpcFuture.set(
          com.google.spanner.v1.ResultSet.newBuilder()
              .setMetadata(
                  ResultSetMetadata.newBuilder()
                      .setTransaction(
                          Transaction.newBuilder().setId(ByteString.copyFromUtf8("tx-ac")).build())
                      .build())
              .setStats(ResultSetStats.newBuilder().setRowCountExact(1L).build())
              .build());
      assertTrue(autoCloseScheduler.awaitTermination(5, TimeUnit.SECONDS));
      assertTrue(autoCloseScheduler.isShutdown());

      siblingRpcFuture.set(
          com.google.spanner.v1.ResultSet.newBuilder()
              .setStats(ResultSetStats.newBuilder().setRowCountExact(1L).build())
              .build());
      assertEquals(Long.valueOf(1L), siblingFuture.get(5, TimeUnit.SECONDS));
    } finally {
      autoCloseScheduler.shutdownNow();
    }
  }

  @Test(timeout = 10_000L)
  @SuppressWarnings("unchecked")
  public void
      testExecuteUpdateAsyncAlreadyFailedTransactionIdReturnsFailedFutureWithoutScheduler() {
    AtomicInteger providerCalls = new AtomicInteger();
    ExecutorProvider provider = unusedExecutorProvider(providerCalls);
    try (TransactionContextImpl context = createInlineBeginContext(provider)) {
      assertTrue(context.getTransactionSelector().hasBegin());
      context.onDone(/* withBeginTransaction= */ true);

      ApiFuture<Long> updateFuture =
          context.executeUpdateAsync(Statement.of("UPDATE FOO SET BAR = 1"));
      assertTrue(updateFuture.isDone());
      ExecutionException executionException =
          assertThrows(ExecutionException.class, () -> updateFuture.get(1, TimeUnit.SECONDS));
      assertEquals(
          ErrorCode.FAILED_PRECONDITION,
          ((SpannerException) executionException.getCause()).getErrorCode());
      verify(rpc, never()).executeQueryAsync(any(ExecuteSqlRequest.class), anyMap(), anyBoolean());
      verify(span).end();
    }
    assertEquals(0, providerCalls.get());
  }

  @Test(timeout = 10_000L)
  @SuppressWarnings("unchecked")
  public void testExecuteUpdateAsyncRunsDirectlyWhenSchedulerIsShutDownAfterRegistration()
      throws Exception {
    Context.Key<String> contextKey = Context.key("test-dml-direct-key");
    Context siblingContext = Context.ROOT.withValue(contextKey, "sibling");
    Context claimantContext = Context.ROOT.withValue(contextKey, "claimant");
    ISpan operationSpan = mock(ISpan.class);
    AtomicReference<String> rpcContextValue = new AtomicReference<>();
    when(tracer.spanBuilderWithExplicitParent(
            eq(SpannerImpl.UPDATE), eq(span), any(Attributes.class)))
        .thenReturn(operationSpan);
    when(rpc.executeQueryAsync(any(ExecuteSqlRequest.class), anyMap(), anyBoolean()))
        .thenAnswer(
            invocation -> {
              rpcContextValue.set(contextKey.get());
              return ApiFutures.immediateFuture(updateResult(4L));
            });
    ScheduledThreadPoolExecutor scheduler = new ScheduledThreadPoolExecutor(1);
    ExecutorProvider provider = executorProvider(scheduler, false);
    try (TransactionContextImpl context = createInlineBeginContext(provider)) {
      assertTrue(context.getTransactionSelector().hasBegin());
      AtomicReference<ApiFuture<Long>> updateFutureReference = new AtomicReference<>();
      siblingContext.run(
          () ->
              updateFutureReference.set(
                  context.executeUpdateAsync(Statement.of("UPDATE FOO SET BAR = 1"))));
      scheduler.shutdownNow();

      claimantContext.run(
          () -> {
            context.onTransactionMetadata(
                Transaction.newBuilder().setId(ByteString.copyFromUtf8("tx-direct")).build(),
                /* shouldIncludeId= */ true);
            assertEquals("claimant", contextKey.get());
          });

      ApiFuture<Long> updateFuture = updateFutureReference.get();
      assertTrue(updateFuture.isDone());
      assertEquals(Long.valueOf(4L), updateFuture.get(1, TimeUnit.SECONDS));
      assertEquals("sibling", rpcContextValue.get());
      verify(operationSpan).end();

      CommitResponse commitResponse = context.commitAsync().get(5, TimeUnit.SECONDS);
      assertEquals(99L, commitResponse.getCommitTimestamp().getSeconds());
    } finally {
      scheduler.shutdownNow();
    }
  }

  @Test(timeout = 10_000L)
  @SuppressWarnings("unchecked")
  public void testExecuteUpdateAsyncClaimantSyncFailureFailsTransactionIdFuture() {
    RuntimeException expectedFailure = new IllegalStateException("rpc start failed");
    when(rpc.executeQueryAsync(any(ExecuteSqlRequest.class), anyMap(), anyBoolean()))
        .thenThrow(expectedFailure);
    try (TransactionContextImpl context = createInlineBeginContext()) {
      IllegalStateException thrown =
          assertThrows(
              IllegalStateException.class,
              () -> context.executeUpdateAsync(Statement.of("UPDATE FOO SET BAR = 1")));
      assertSame(expectedFailure, thrown);
      assertTrue(context.transactionIdFuture.isDone());
      ExecutionException executionException =
          assertThrows(
              ExecutionException.class, () -> context.transactionIdFuture.get(1, TimeUnit.SECONDS));
      assertEquals(
          ErrorCode.ABORTED, ((SpannerException) executionException.getCause()).getErrorCode());
      verify(span).end();
    }
  }

  @Test(timeout = 10_000L)
  public void testExecuteUpdateAsyncSiblingWithoutExecutorProviderFailsFutureAndEndsSpan()
      throws Exception {
    try (TransactionContextImpl context = createInlineBeginContext()) {
      assertTrue(context.getTransactionSelector().hasBegin());
      ApiFuture<Long> updateFuture =
          context.executeUpdateAsync(Statement.of("UPDATE FOO SET BAR = 1"));
      assertTrue(updateFuture.isDone());
      ExecutionException executionException =
          assertThrows(ExecutionException.class, () -> updateFuture.get(1, TimeUnit.SECONDS));
      assertTrue(executionException.getCause() instanceof SpannerException);
      assertTrue(executionException.getCause().getCause() instanceof IllegalStateException);
      verify(span).end();

      context.onTransactionMetadata(
          Transaction.newBuilder().setId(ByteString.copyFromUtf8("tx-no-exec")).build(),
          /* shouldIncludeId= */ true);
      assertEquals(
          99L, context.commitAsync().get(5, TimeUnit.SECONDS).getCommitTimestamp().getSeconds());
    }
  }

  @Test(timeout = 10_000L)
  @SuppressWarnings("unchecked")
  public void testCommitAsyncSuspendsWhileTransactionIdPendingAndRestoresCallerContext()
      throws Exception {
    Context.Key<String> contextKey = Context.key("test-commit-resume-key");
    Context commitContext = Context.ROOT.withValue(contextKey, "commit");
    Context claimantContext = Context.ROOT.withValue(contextKey, "claimant");
    ByteString expectedTransactionId = ByteString.copyFromUtf8("tx-commit-pending");
    AtomicReference<String> rpcContextValue = new AtomicReference<>();
    AtomicReference<Thread> rpcThread = new AtomicReference<>();
    AtomicReference<Thread> resolvingThread = new AtomicReference<>();
    when(rpc.commitAsync(any(CommitRequest.class), anyMap(), eq(true)))
        .thenAnswer(
            invocation -> {
              rpcThread.set(Thread.currentThread());
              rpcContextValue.set(contextKey.get());
              return ApiFutures.immediateFuture(
                  com.google.spanner.v1.CommitResponse.newBuilder()
                      .setCommitTimestamp(
                          Timestamp.newBuilder().setSeconds(123L).setNanos(0).build())
                      .build());
            });
    ObservingScheduler observingScheduler = new ObservingScheduler(1, contextKey);
    ExecutorProvider provider = executorProvider(observingScheduler, false);

    try (TransactionContextImpl context = createInlineBeginContext(provider)) {
      assertTrue(context.getTransactionSelector().hasBegin());

      AtomicReference<ApiFuture<CommitResponse>> commitFutureReference = new AtomicReference<>();
      commitContext.run(() -> commitFutureReference.set(context.commitAsync()));
      ApiFuture<CommitResponse> commitFuture = commitFutureReference.get();
      assertFalse(commitFuture.isDone());
      assertEquals(1, observingScheduler.getQueue().size());
      verify(rpc, never()).commitAsync(any(CommitRequest.class), anyMap(), anyBoolean());

      claimantContext.run(
          () -> {
            resolvingThread.set(Thread.currentThread());
            context.onTransactionMetadata(
                Transaction.newBuilder().setId(expectedTransactionId).build(),
                /* shouldIncludeId= */ true);
            assertEquals("claimant", contextKey.get());
          });

      assertTrue(commitFuture.isDone());
      CommitResponse response = commitFuture.get(5, TimeUnit.SECONDS);
      assertEquals(123L, response.getCommitTimestamp().getSeconds());
      ArgumentCaptor<CommitRequest> requestCaptor = ArgumentCaptor.forClass(CommitRequest.class);
      verify(rpc).commitAsync(requestCaptor.capture(), anyMap(), eq(true));
      assertEquals(expectedTransactionId, requestCaptor.getValue().getTransactionId());
      assertSame(resolvingThread.get(), rpcThread.get());
      assertTrue(observingScheduler.submitContextValues.isEmpty());
      assertEquals("commit", rpcContextValue.get());
      assertTrue(observingScheduler.getQueue().isEmpty());
    } finally {
      observingScheduler.shutdownNow();
    }
  }

  @Test(timeout = 10_000L)
  @SuppressWarnings("unchecked")
  public void testCommitAsyncCancelWhilePendingRemovesTimerAndShutsDownAutoCloseScheduler()
      throws Exception {
    ScheduledThreadPoolExecutor autoCloseScheduler = new ScheduledThreadPoolExecutor(1);
    autoCloseScheduler.setRemoveOnCancelPolicy(true);
    ExecutorProvider provider = executorProvider(autoCloseScheduler, true);
    try (TransactionContextImpl context = createInlineBeginContext(provider)) {
      assertTrue(context.getTransactionSelector().hasBegin());

      ApiFuture<CommitResponse> commitFuture = context.commitAsync();
      assertFalse(commitFuture.isDone());
      assertEquals(1, autoCloseScheduler.getQueue().size());

      assertTrue(commitFuture.cancel(false));
      assertFalse(context.transactionIdFuture.isCancelled());
      assertTrue(autoCloseScheduler.getQueue().isEmpty());
      assertTrue(autoCloseScheduler.awaitTermination(5, TimeUnit.SECONDS));

      context.onTransactionMetadata(
          Transaction.newBuilder().setId(ByteString.copyFromUtf8("tx-commit-cancelled")).build(),
          /* shouldIncludeId= */ true);
      verify(rpc, never()).commitAsync(any(CommitRequest.class), anyMap(), anyBoolean());
    } finally {
      autoCloseScheduler.shutdownNow();
    }
  }

  @Test(timeout = 10_000L)
  @SuppressWarnings("unchecked")
  public void testCommitAsyncCommitsDirectlyWhenSchedulerIsShutDownAfterRegistration()
      throws Exception {
    ScheduledThreadPoolExecutor scheduler = new ScheduledThreadPoolExecutor(1);
    ExecutorProvider provider = executorProvider(scheduler, false);
    try (TransactionContextImpl context = createInlineBeginContext(provider)) {
      assertTrue(context.getTransactionSelector().hasBegin());
      ApiFuture<CommitResponse> commitFuture = context.commitAsync();
      scheduler.shutdownNow();

      context.onTransactionMetadata(
          Transaction.newBuilder().setId(ByteString.copyFromUtf8("tx-commit-direct")).build(),
          /* shouldIncludeId= */ true);

      assertTrue(commitFuture.isDone());
      assertEquals(99L, commitFuture.get(1, TimeUnit.SECONDS).getCommitTimestamp().getSeconds());
      verify(rpc).commitAsync(any(CommitRequest.class), anyMap(), eq(true));
    } finally {
      scheduler.shutdownNow();
    }
  }

  @Test(timeout = 10_000L)
  @SuppressWarnings("unchecked")
  public void testCommitAsyncWithAlreadyFailedTransactionIdFailsWithoutScheduler() {
    AtomicInteger providerCalls = new AtomicInteger();
    ExecutorProvider provider = unusedExecutorProvider(providerCalls);
    try (TransactionContextImpl context = createInlineBeginContext(provider)) {
      assertTrue(context.getTransactionSelector().hasBegin());
      context.onDone(/* withBeginTransaction= */ true);

      ApiFuture<CommitResponse> commitFuture = context.commitAsync();
      assertTrue(commitFuture.isDone());
      ExecutionException executionException =
          assertThrows(ExecutionException.class, () -> commitFuture.get(1, TimeUnit.SECONDS));
      assertEquals(
          ErrorCode.FAILED_PRECONDITION,
          ((SpannerException) executionException.getCause()).getErrorCode());
      verify(rpc, never()).commitAsync(any(CommitRequest.class), anyMap(), anyBoolean());
    }
    assertEquals(0, providerCalls.get());
  }

  @Test(timeout = 10_000L)
  @SuppressWarnings("unchecked")
  public void testExecuteUpdateAsyncComposedCancelWhileSuspendedSkipsRpcAndCleansUp()
      throws Exception {
    ISpan operationSpan = mock(ISpan.class);
    when(tracer.spanBuilderWithExplicitParent(
            eq(SpannerImpl.UPDATE), eq(span), any(Attributes.class)))
        .thenReturn(operationSpan);
    ScheduledThreadPoolExecutor autoCloseScheduler = new ScheduledThreadPoolExecutor(1);
    autoCloseScheduler.setRemoveOnCancelPolicy(true);
    ExecutorProvider provider = executorProvider(autoCloseScheduler, true);
    try (TransactionContextImpl context = createInlineBeginContext(provider)) {
      assertTrue(context.getTransactionSelector().hasBegin());
      ApiFuture<Long> updateFuture =
          context.executeUpdateAsync(Statement.of("UPDATE FOO SET BAR = 1"));
      AtomicBoolean queueEmptyInCallerListener = new AtomicBoolean();
      AtomicBoolean schedulerShutdownInCallerListener = new AtomicBoolean();
      updateFuture.addListener(
          () -> {
            queueEmptyInCallerListener.set(autoCloseScheduler.getQueue().isEmpty());
            schedulerShutdownInCallerListener.set(autoCloseScheduler.isShutdown());
          },
          MoreExecutors.directExecutor());
      ApiFuture<String> derivedFuture =
          ApiFutures.transform(updateFuture, Object::toString, MoreExecutors.directExecutor());

      assertTrue(derivedFuture.cancel(true));
      assertTrue(updateFuture.isCancelled());
      assertFalse(context.transactionIdFuture.isCancelled());
      assertTrue(queueEmptyInCallerListener.get());
      assertTrue(schedulerShutdownInCallerListener.get());
      assertTrue(autoCloseScheduler.awaitTermination(5, TimeUnit.SECONDS));
      verify(operationSpan).end();

      context.onTransactionMetadata(
          Transaction.newBuilder().setId(ByteString.copyFromUtf8("tx-derived-cancel")).build(),
          /* shouldIncludeId= */ true);
      verify(rpc, never()).executeQueryAsync(any(ExecuteSqlRequest.class), anyMap(), anyBoolean());
      assertEquals(
          99L, context.commitAsync().get(5, TimeUnit.SECONDS).getCommitTimestamp().getSeconds());
    } finally {
      autoCloseScheduler.shutdownNow();
    }
  }

  @Test(timeout = 10_000L)
  public void testExecuteUpdateAsyncComposedCancelTrueAfterRpcStartsInterruptsRpc()
      throws Exception {
    assertComposedCancelAfterRpcStartsForwardsInterruptFlag(true);
  }

  @Test(timeout = 10_000L)
  public void testExecuteUpdateAsyncComposedCancelFalseAfterRpcStartsDoesNotInterruptRpc()
      throws Exception {
    assertComposedCancelAfterRpcStartsForwardsInterruptFlag(false);
  }

  @SuppressWarnings("unchecked")
  private void assertComposedCancelAfterRpcStartsForwardsInterruptFlag(
      boolean mayInterruptIfRunning) throws Exception {
    RecordingCancelApiFuture<com.google.spanner.v1.ResultSet> rpcFuture =
        new RecordingCancelApiFuture<>();
    when(rpc.executeQueryAsync(any(ExecuteSqlRequest.class), anyMap(), anyBoolean()))
        .thenReturn(rpcFuture);
    try (CloseableExecutorProvider provider =
            SpannerOptions.createAsyncExecutorProvider(1, 60L, TimeUnit.SECONDS);
        TransactionContextImpl context = createInlineBeginContext(provider)) {
      ScheduledThreadPoolExecutor scheduler = (ScheduledThreadPoolExecutor) provider.getExecutor();
      assertTrue(context.getTransactionSelector().hasBegin());
      ApiFuture<Long> updateFuture =
          context.executeUpdateAsync(Statement.of("UPDATE FOO SET BAR = 1"));
      ApiFuture<String> derivedFuture =
          ApiFutures.transform(updateFuture, Object::toString, MoreExecutors.directExecutor());

      context.onTransactionMetadata(
          Transaction.newBuilder().setId(ByteString.copyFromUtf8("tx-cancel-flag")).build(),
          /* shouldIncludeId= */ true);
      assertTrue(scheduler.submit(() -> true).get(5, TimeUnit.SECONDS));

      assertTrue(derivedFuture.cancel(mayInterruptIfRunning));
      assertTrue(updateFuture.isCancelled());
      assertTrue(rpcFuture.isCancelled());
      assertEquals(Boolean.valueOf(mayInterruptIfRunning), rpcFuture.interruptRequested.get());
    }
  }

  @Test(timeout = 10_000L)
  @SuppressWarnings("unchecked")
  public void testExecuteUpdateAsyncComposedCancelDuringRpcStartForwardsInterruptFlag()
      throws Exception {
    RecordingCancelApiFuture<com.google.spanner.v1.ResultSet> rpcFuture =
        new RecordingCancelApiFuture<>();
    AtomicReference<ApiFuture<String>> derivedFutureReference = new AtomicReference<>();
    when(rpc.executeQueryAsync(any(ExecuteSqlRequest.class), anyMap(), anyBoolean()))
        .thenAnswer(
            invocation -> {
              assertTrue(derivedFutureReference.get().cancel(true));
              return rpcFuture;
            });
    try (CloseableExecutorProvider provider =
            SpannerOptions.createAsyncExecutorProvider(1, 60L, TimeUnit.SECONDS);
        TransactionContextImpl context = createInlineBeginContext(provider)) {
      ScheduledThreadPoolExecutor scheduler = (ScheduledThreadPoolExecutor) provider.getExecutor();
      assertTrue(context.getTransactionSelector().hasBegin());
      ApiFuture<Long> updateFuture =
          context.executeUpdateAsync(Statement.of("UPDATE FOO SET BAR = 1"));
      derivedFutureReference.set(
          ApiFutures.transform(updateFuture, Object::toString, MoreExecutors.directExecutor()));

      context.onTransactionMetadata(
          Transaction.newBuilder().setId(ByteString.copyFromUtf8("tx-cancel-race")).build(),
          /* shouldIncludeId= */ true);
      assertTrue(scheduler.submit(() -> true).get(5, TimeUnit.SECONDS));

      assertTrue(updateFuture.isCancelled());
      assertTrue(rpcFuture.isCancelled());
      assertEquals(Boolean.TRUE, rpcFuture.interruptRequested.get());
    }
  }

  @Test(timeout = 10_000L)
  @SuppressWarnings("unchecked")
  public void testExecuteUpdateAsyncExternalRpcCancellationMatchesImmediatePath() throws Exception {
    SettableApiFuture<com.google.spanner.v1.ResultSet> immediateRpcFuture =
        SettableApiFuture.create();
    SettableApiFuture<com.google.spanner.v1.ResultSet> suspendedRpcFuture =
        SettableApiFuture.create();
    when(rpc.executeQueryAsync(any(ExecuteSqlRequest.class), anyMap(), anyBoolean()))
        .thenReturn(immediateRpcFuture, suspendedRpcFuture);
    ErrorCode immediateErrorCode;
    try (TransactionContextImpl immediateContext = createContext()) {
      ApiFuture<Long> immediateUpdateFuture =
          immediateContext.executeUpdateAsync(Statement.of("UPDATE FOO SET BAR = 1"));
      assertTrue(immediateRpcFuture.cancel(false));
      assertFalse(immediateUpdateFuture.isCancelled());
      ExecutionException immediateException =
          assertThrows(
              ExecutionException.class, () -> immediateUpdateFuture.get(1, TimeUnit.SECONDS));
      immediateErrorCode = ((SpannerException) immediateException.getCause()).getErrorCode();
      assertEquals(ErrorCode.CANCELLED, immediateErrorCode);
    }

    ISpan operationSpan = mock(ISpan.class);
    when(tracer.spanBuilderWithExplicitParent(
            eq(SpannerImpl.UPDATE), eq(span), any(Attributes.class)))
        .thenReturn(operationSpan);
    try (CloseableExecutorProvider provider =
            SpannerOptions.createAsyncExecutorProvider(1, 60L, TimeUnit.SECONDS);
        TransactionContextImpl context = createInlineBeginContext(provider)) {
      ScheduledThreadPoolExecutor scheduler = (ScheduledThreadPoolExecutor) provider.getExecutor();
      assertTrue(context.getTransactionSelector().hasBegin());
      ApiFuture<Long> updateFuture =
          context.executeUpdateAsync(Statement.of("UPDATE FOO SET BAR = 1"));

      context.onTransactionMetadata(
          Transaction.newBuilder().setId(ByteString.copyFromUtf8("tx-ext-cancel")).build(),
          /* shouldIncludeId= */ true);
      assertTrue(scheduler.submit(() -> true).get(5, TimeUnit.SECONDS));

      assertTrue(suspendedRpcFuture.cancel(false));
      assertFalse(updateFuture.isCancelled());
      ExecutionException suspendedException =
          assertThrows(ExecutionException.class, () -> updateFuture.get(1, TimeUnit.SECONDS));
      assertEquals(
          immediateErrorCode, ((SpannerException) suspendedException.getCause()).getErrorCode());
      verify(operationSpan).end();
      assertEquals(
          99L, context.commitAsync().get(5, TimeUnit.SECONDS).getCommitTimestamp().getSeconds());
    }
  }

  @Test(timeout = 10_000L)
  @SuppressWarnings("unchecked")
  public void
      testPendingAsyncDmlDispatchesStrictlyInSubmissionOrderWithCallerContextsOnMultiThreadPool()
          throws Exception {
    Context.Key<String> contextKey = Context.key("test-dml-order-key");
    List<String> dispatched = new CopyOnWriteArrayList<>();
    AtomicBoolean dispatchActive = new AtomicBoolean();
    when(rpc.executeQueryAsync(any(ExecuteSqlRequest.class), anyMap(), anyBoolean()))
        .thenAnswer(
            invocation -> {
              assertTrue(dispatchActive.compareAndSet(false, true));
              try {
                ExecuteSqlRequest request = invocation.getArgument(0, ExecuteSqlRequest.class);
                dispatched.add(
                    request.getSql() + ":" + request.getSeqno() + ":" + contextKey.get());
                return ApiFutures.immediateFuture(updateResult(1L));
              } finally {
                dispatchActive.set(false);
              }
            });
    when(rpc.executeBatchDmlAsync(any(ExecuteBatchDmlRequest.class), anyMap(), eq(true)))
        .thenAnswer(
            invocation -> {
              assertTrue(dispatchActive.compareAndSet(false, true));
              try {
                ExecuteBatchDmlRequest request =
                    invocation.getArgument(0, ExecuteBatchDmlRequest.class);
                dispatched.add(
                    request.getStatements(0).getSql()
                        + ":"
                        + request.getSeqno()
                        + ":"
                        + contextKey.get());
                return ApiFutures.immediateFuture(
                    ExecuteBatchDmlResponse.newBuilder()
                        .setStatus(Status.newBuilder().setCode(Code.OK_VALUE).build())
                        .addResultSets(updateResult(2L))
                        .build());
              } finally {
                dispatchActive.set(false);
              }
            });

    ScheduledThreadPoolExecutor autoCloseScheduler = new ScheduledThreadPoolExecutor(4);
    autoCloseScheduler.setRemoveOnCancelPolicy(true);
    AtomicInteger getExecutorCalls = new AtomicInteger();
    ExecutorProvider provider =
        executorProvider(
            () -> {
              getExecutorCalls.incrementAndGet();
              return autoCloseScheduler;
            },
            true);
    try (TransactionContextImpl context = createInlineBeginContext(provider)) {
      assertTrue(context.getTransactionSelector().hasBegin());
      AtomicReference<ApiFuture<Long>> updateTwo = new AtomicReference<>();
      AtomicReference<ApiFuture<Long>> updateThree = new AtomicReference<>();
      AtomicReference<ApiFuture<long[]>> batchFour = new AtomicReference<>();
      Context.ROOT
          .withValue(contextKey, "ctx-2")
          .run(() -> updateTwo.set(context.executeUpdateAsync(Statement.of("U2"))));
      Context.ROOT
          .withValue(contextKey, "ctx-3")
          .run(() -> updateThree.set(context.executeUpdateAsync(Statement.of("U3"))));
      Context.ROOT
          .withValue(contextKey, "ctx-4")
          .run(
              () ->
                  batchFour.set(
                      context.batchUpdateAsync(Collections.singletonList(Statement.of("B4")))));
      assertEquals(1, getExecutorCalls.get());

      Context.ROOT
          .withValue(contextKey, "claimant")
          .run(
              () ->
                  context.onTransactionMetadata(
                      Transaction.newBuilder().setId(ByteString.copyFromUtf8("tx-fifo")).build(),
                      /* shouldIncludeId= */ true));

      assertTrue(autoCloseScheduler.awaitTermination(5, TimeUnit.SECONDS));
      assertEquals(Long.valueOf(1L), updateTwo.get().get(5, TimeUnit.SECONDS));
      assertEquals(Long.valueOf(1L), updateThree.get().get(5, TimeUnit.SECONDS));
      assertArrayEquals(new long[] {2L}, batchFour.get().get(5, TimeUnit.SECONDS));
      assertEquals(Arrays.asList("U2:1:ctx-2", "U3:2:ctx-3", "B4:3:ctx-4"), dispatched);
    } finally {
      autoCloseScheduler.shutdownNow();
    }
  }

  @Test(timeout = 10_000L)
  @SuppressWarnings("unchecked")
  public void testExecuteUpdateAsyncSubmittedDuringDrainDoesNotOvertakeQueuedDml()
      throws Exception {
    List<String> dispatched = new CopyOnWriteArrayList<>();
    CountDownLatch updateTwoStartedLatch = new CountDownLatch(1);
    CountDownLatch releaseUpdateTwoLatch = new CountDownLatch(1);
    when(rpc.executeQueryAsync(any(ExecuteSqlRequest.class), anyMap(), anyBoolean()))
        .thenAnswer(
            invocation -> {
              ExecuteSqlRequest request = invocation.getArgument(0, ExecuteSqlRequest.class);
              dispatched.add(request.getSql());
              if ("U2".equals(request.getSql())) {
                updateTwoStartedLatch.countDown();
                assertTrue(releaseUpdateTwoLatch.await(5, TimeUnit.SECONDS));
              }
              return ApiFutures.immediateFuture(updateResult(1L));
            });

    ScheduledThreadPoolExecutor autoCloseScheduler = new ScheduledThreadPoolExecutor(1);
    autoCloseScheduler.setRemoveOnCancelPolicy(true);
    ExecutorService resolverExecutor = Executors.newSingleThreadExecutor();
    ExecutorProvider provider = executorProvider(autoCloseScheduler, true);
    try (TransactionContextImpl context = createInlineBeginContext(provider)) {
      assertTrue(context.getTransactionSelector().hasBegin());
      ApiFuture<Long> updateTwo = context.executeUpdateAsync(Statement.of("U2"));
      ApiFuture<Long> updateThree = context.executeUpdateAsync(Statement.of("U3"));

      Future<?> resolverFuture =
          resolverExecutor.submit(
              () ->
                  context.onTransactionMetadata(
                      Transaction.newBuilder().setId(ByteString.copyFromUtf8("tx-drain")).build(),
                      /* shouldIncludeId= */ true));
      assertTrue(updateTwoStartedLatch.await(5, TimeUnit.SECONDS));

      // transactionId is now set, but U2 is actively draining and U3 is still queued behind it.
      ApiFuture<Long> updateFour = context.executeUpdateAsync(Statement.of("U4"));
      assertFalse(updateFour.isDone());
      assertEquals(Collections.singletonList("U2"), dispatched);

      releaseUpdateTwoLatch.countDown();
      resolverFuture.get(5, TimeUnit.SECONDS);
      assertTrue(autoCloseScheduler.awaitTermination(5, TimeUnit.SECONDS));
      assertEquals(Long.valueOf(1L), updateTwo.get(5, TimeUnit.SECONDS));
      assertEquals(Long.valueOf(1L), updateThree.get(5, TimeUnit.SECONDS));
      assertEquals(Long.valueOf(1L), updateFour.get(5, TimeUnit.SECONDS));
      assertEquals(Arrays.asList("U2", "U3", "U4"), dispatched);
    } finally {
      releaseUpdateTwoLatch.countDown();
      resolverExecutor.shutdownNow();
      autoCloseScheduler.shutdownNow();
    }
  }

  @Test(timeout = 10_000L)
  @SuppressWarnings("unchecked")
  public void testPendingAsyncDmlSingleQueueTimeoutFailsAllQueuedEntries() {
    ISpan firstSpan = mock(ISpan.class);
    ISpan secondSpan = mock(ISpan.class);
    when(tracer.spanBuilderWithExplicitParent(
            eq(SpannerImpl.UPDATE), eq(span), any(Attributes.class)))
        .thenReturn(firstSpan, secondSpan);
    List<Runnable> timeoutTasks = new ArrayList<>();
    List<Runnable> queuedDrainTasks = new ArrayList<>();
    ScheduledExecutorService scheduler = createCapturingScheduler(timeoutTasks, queuedDrainTasks);

    try (TransactionContextImpl context =
        createInlineBeginContext(executorProvider(scheduler, true))) {
      assertTrue(context.getTransactionSelector().hasBegin());
      ApiFuture<Long> updateTwo = context.executeUpdateAsync(Statement.of("U2"));
      ApiFuture<Long> updateThree = context.executeUpdateAsync(Statement.of("U3"));
      assertEquals(1, timeoutTasks.size());
      verify(scheduler)
          .schedule(
              any(Runnable.class),
              eq(context.waitForTransactionTimeoutMillis),
              eq(TimeUnit.MILLISECONDS));

      timeoutTasks.get(0).run();
      assertTrue(context.isAborted());
      assertTrue(queuedDrainTasks.isEmpty());
      assertTrue(updateTwo.isDone());
      assertTrue(updateThree.isDone());

      ExecutionException firstException =
          assertThrows(ExecutionException.class, () -> updateTwo.get(1, TimeUnit.SECONDS));
      assertEquals(
          ErrorCode.ABORTED, ((SpannerException) firstException.getCause()).getErrorCode());
      ExecutionException secondException =
          assertThrows(ExecutionException.class, () -> updateThree.get(1, TimeUnit.SECONDS));
      assertEquals(
          ErrorCode.ABORTED, ((SpannerException) secondException.getCause()).getErrorCode());
      verify(firstSpan).end();
      verify(secondSpan).end();
      verify(scheduler, times(1)).shutdown();

      context.onTransactionMetadata(
          Transaction.newBuilder().setId(ByteString.copyFromUtf8("tx-late")).build(),
          /* shouldIncludeId= */ true);
      verify(rpc, never()).executeQueryAsync(any(ExecuteSqlRequest.class), anyMap(), anyBoolean());
    }
  }

  @Test(timeout = 10_000L)
  @SuppressWarnings("unchecked")
  public void testExecuteUpdateAsyncTimedOutBeforeDrainRunsIsNotSent() {
    List<Runnable> timeoutTasks = new ArrayList<>();
    List<Runnable> queuedDrainTasks = new ArrayList<>();
    ScheduledExecutorService scheduler = createCapturingScheduler(timeoutTasks, queuedDrainTasks);
    try (TransactionContextImpl context =
        createInlineBeginContext(executorProvider(scheduler, false))) {
      assertTrue(context.getTransactionSelector().hasBegin());
      ApiFuture<Long> updateFuture = context.executeUpdateAsync(Statement.of("U2"));
      assertEquals(1, timeoutTasks.size());

      timeoutTasks.get(0).run();
      assertTrue(queuedDrainTasks.isEmpty());
      assertTrue(updateFuture.isDone());

      context.onTransactionMetadata(
          Transaction.newBuilder().setId(ByteString.copyFromUtf8("tx-late")).build(),
          /* shouldIncludeId= */ true);
      ExecutionException executionException =
          assertThrows(ExecutionException.class, () -> updateFuture.get(1, TimeUnit.SECONDS));
      assertEquals(
          ErrorCode.ABORTED, ((SpannerException) executionException.getCause()).getErrorCode());
      verify(rpc, never()).executeQueryAsync(any(ExecuteSqlRequest.class), anyMap(), anyBoolean());
    }
  }

  @Test(timeout = 10_000L)
  @SuppressWarnings("unchecked")
  public void testExecuteUpdateAsyncResumeScopeCloseFailureDoesNotDoubleDecrement()
      throws Exception {
    ISpan firstSpan = mock(ISpan.class);
    ISpan secondSpan = mock(ISpan.class);
    when(tracer.spanBuilderWithExplicitParent(
            eq(SpannerImpl.UPDATE), eq(span), any(Attributes.class)))
        .thenReturn(firstSpan, secondSpan);
    when(tracer.withSpan(firstSpan))
        .thenReturn(
            () -> {},
            () -> {
              throw new RuntimeException("scope close failed");
            });
    SettableApiFuture<com.google.spanner.v1.ResultSet> firstRpcFuture = SettableApiFuture.create();
    SettableApiFuture<com.google.spanner.v1.ResultSet> secondRpcFuture = SettableApiFuture.create();
    when(rpc.executeQueryAsync(any(ExecuteSqlRequest.class), anyMap(), anyBoolean()))
        .thenReturn(firstRpcFuture, secondRpcFuture);
    try (CloseableExecutorProvider provider =
            SpannerOptions.createAsyncExecutorProvider(1, 60L, TimeUnit.SECONDS);
        TransactionContextImpl context = createInlineBeginContext(provider)) {
      ScheduledThreadPoolExecutor scheduler = (ScheduledThreadPoolExecutor) provider.getExecutor();
      assertTrue(context.getTransactionSelector().hasBegin());
      ApiFuture<Long> firstUpdate = context.executeUpdateAsync(Statement.of("U2"));

      context.onTransactionMetadata(
          Transaction.newBuilder().setId(ByteString.copyFromUtf8("tx-scope-fail")).build(),
          /* shouldIncludeId= */ true);
      assertTrue(scheduler.submit(() -> true).get(5, TimeUnit.SECONDS));

      firstRpcFuture.set(updateResult(4L));
      assertEquals(Long.valueOf(4L), firstUpdate.get(5, TimeUnit.SECONDS));
      verify(firstSpan).end();

      // If runningAsyncOperations had been decremented to -1, a second update would leave it at 0
      // and commitAsync() would run immediately instead of waiting for secondRpcFuture.
      ApiFuture<Long> secondUpdate = context.executeUpdateAsync(Statement.of("U3"));
      ApiFuture<CommitResponse> commitFuture = context.commitAsync();
      assertFalse(commitFuture.isDone());
      verify(rpc, never()).commitAsync(any(CommitRequest.class), anyMap(), anyBoolean());

      secondRpcFuture.set(updateResult(1L));
      assertEquals(Long.valueOf(1L), secondUpdate.get(5, TimeUnit.SECONDS));
      assertEquals(99L, commitFuture.get(5, TimeUnit.SECONDS).getCommitTimestamp().getSeconds());
    }
  }

  @Test(timeout = 10_000L)
  @SuppressWarnings("unchecked")
  public void testExecuteUpdateAsyncImmediateSpanEndErrorDoesNotDoubleDecrement() throws Exception {
    ISpan firstSpan = mock(ISpan.class);
    ISpan secondSpan = mock(ISpan.class);
    AssertionError spanEndError = new AssertionError("span end error");
    doThrow(spanEndError).when(firstSpan).end();
    when(tracer.spanBuilderWithExplicitParent(
            eq(SpannerImpl.UPDATE), eq(span), any(Attributes.class)))
        .thenReturn(firstSpan, secondSpan);
    SettableApiFuture<com.google.spanner.v1.ResultSet> secondRpcFuture = SettableApiFuture.create();
    when(rpc.executeQueryAsync(any(ExecuteSqlRequest.class), anyMap(), anyBoolean()))
        .thenReturn(ApiFutures.immediateFuture(updateResult(2L)), secondRpcFuture);
    try (TransactionContextImpl context = createContext()) {
      AssertionError thrown =
          assertThrows(AssertionError.class, () -> context.executeUpdateAsync(Statement.of("U1")));
      assertSame(spanEndError, thrown);

      ApiFuture<Long> secondUpdate = context.executeUpdateAsync(Statement.of("U2"));
      ApiFuture<CommitResponse> commitFuture = context.commitAsync();
      assertFalse(commitFuture.isDone());
      verify(rpc, never()).commitAsync(any(CommitRequest.class), anyMap(), anyBoolean());

      secondRpcFuture.set(updateResult(1L));
      assertEquals(Long.valueOf(1L), secondUpdate.get(5, TimeUnit.SECONDS));
      assertEquals(99L, commitFuture.get(5, TimeUnit.SECONDS).getCommitTimestamp().getSeconds());
    }
  }

  @Test(timeout = 10_000L)
  @SuppressWarnings("unchecked")
  public void
      testExecuteUpdateAsyncUnusedAutoCloseSchedulerShutdownFailureStillCompletesAndEndsSpan()
          throws Exception {
    ISpan operationSpan = mock(ISpan.class);
    when(tracer.spanBuilderWithExplicitParent(
            eq(SpannerImpl.UPDATE), eq(span), any(Attributes.class)))
        .thenReturn(operationSpan);
    when(rpc.executeQueryAsync(any(ExecuteSqlRequest.class), anyMap(), anyBoolean()))
        .thenReturn(ApiFutures.immediateFuture(updateResult(5L)));
    ScheduledExecutorService failingScheduler = mock(ScheduledExecutorService.class);
    when(failingScheduler.schedule(any(Runnable.class), any(Long.class), any(TimeUnit.class)))
        .thenReturn(mock(ScheduledFuture.class));
    doThrow(new RuntimeException("shutdown failed")).when(failingScheduler).shutdown();
    AtomicReference<TransactionContextImpl> contextReference = new AtomicReference<>();
    ExecutorProvider provider =
        executorProvider(
            () -> {
              contextReference
                  .get()
                  .onTransactionMetadata(
                      Transaction.newBuilder().setId(ByteString.copyFromUtf8("tx-unused")).build(),
                      /* shouldIncludeId= */ true);
              return failingScheduler;
            },
            true);
    try (TransactionContextImpl context = createInlineBeginContext(provider)) {
      contextReference.set(context);
      assertTrue(context.getTransactionSelector().hasBegin());
      ApiFuture<Long> updateFuture = context.executeUpdateAsync(Statement.of("U2"));
      assertEquals(Long.valueOf(5L), updateFuture.get(1, TimeUnit.SECONDS));
      verify(failingScheduler, times(1)).shutdown();
      verify(operationSpan).end();
      assertEquals(
          99L, context.commitAsync().get(5, TimeUnit.SECONDS).getCommitTimestamp().getSeconds());
    }
  }

  @Test(timeout = 10_000L)
  @SuppressWarnings("unchecked")
  public void testCommitAsyncWaitsForResumedDmlRpcToComplete() throws Exception {
    SettableApiFuture<com.google.spanner.v1.ResultSet> rpcFuture = SettableApiFuture.create();
    when(rpc.executeQueryAsync(any(ExecuteSqlRequest.class), anyMap(), anyBoolean()))
        .thenReturn(rpcFuture);
    try (CloseableExecutorProvider provider =
            SpannerOptions.createAsyncExecutorProvider(1, 60L, TimeUnit.SECONDS);
        TransactionContextImpl context = createInlineBeginContext(provider)) {
      ScheduledThreadPoolExecutor scheduler = (ScheduledThreadPoolExecutor) provider.getExecutor();
      assertTrue(context.getTransactionSelector().hasBegin());
      ApiFuture<Long> updateFuture = context.executeUpdateAsync(Statement.of("U2"));

      context.onTransactionMetadata(
          Transaction.newBuilder().setId(ByteString.copyFromUtf8("tx-commit-wait")).build(),
          /* shouldIncludeId= */ true);
      assertTrue(scheduler.submit(() -> true).get(5, TimeUnit.SECONDS));
      verify(rpc).executeQueryAsync(any(ExecuteSqlRequest.class), anyMap(), eq(true));

      ApiFuture<CommitResponse> commitFuture = context.commitAsync();
      assertFalse(commitFuture.isDone());
      verify(rpc, never()).commitAsync(any(CommitRequest.class), anyMap(), anyBoolean());

      rpcFuture.set(updateResult(1L));
      assertEquals(Long.valueOf(1L), updateFuture.get(5, TimeUnit.SECONDS));
      assertEquals(99L, commitFuture.get(5, TimeUnit.SECONDS).getCommitTimestamp().getSeconds());
    }
  }

  @Test(timeout = 10_000L)
  @SuppressWarnings("unchecked")
  public void testExecuteUpdateAsyncCapturedTimeoutMarksAbortedAndReleasesOperation()
      throws Exception {
    ISpan operationSpan = mock(ISpan.class);
    when(tracer.spanBuilderWithExplicitParent(
            eq(SpannerImpl.UPDATE), eq(span), any(Attributes.class)))
        .thenReturn(operationSpan);
    List<Runnable> timeoutTasks = new ArrayList<>();
    List<Runnable> queuedDrainTasks = new ArrayList<>();
    ScheduledExecutorService scheduler = createCapturingScheduler(timeoutTasks, queuedDrainTasks);
    try (TransactionContextImpl context =
        createInlineBeginContext(executorProvider(scheduler, false))) {
      assertTrue(context.getTransactionSelector().hasBegin());
      ApiFuture<Long> updateFuture = context.executeUpdateAsync(Statement.of("U2"));
      assertEquals(1, timeoutTasks.size());

      timeoutTasks.get(0).run();
      assertTrue(queuedDrainTasks.isEmpty());
      assertTrue(updateFuture.isDone());

      ExecutionException executionException =
          assertThrows(ExecutionException.class, () -> updateFuture.get(1, TimeUnit.SECONDS));
      assertEquals(
          ErrorCode.ABORTED, ((SpannerException) executionException.getCause()).getErrorCode());
      assertTrue(context.isAborted());
      verify(operationSpan).end();
      context.onTransactionMetadata(
          Transaction.newBuilder().setId(ByteString.copyFromUtf8("tx-timeout-done")).build(),
          /* shouldIncludeId= */ true);
      assertEquals(
          99L, context.commitAsync().get(5, TimeUnit.SECONDS).getCommitTimestamp().getSeconds());
      verify(rpc, never()).executeQueryAsync(any(ExecuteSqlRequest.class), anyMap(), anyBoolean());
    }
  }

  @Test(timeout = 10_000L)
  @SuppressWarnings("unchecked")
  public void testCommitAsyncCapturedTimeoutFailsWithDeadlineExceededWithoutMarkingAborted() {
    List<Runnable> timeoutTasks = new ArrayList<>();
    List<Runnable> queuedTasks = new ArrayList<>();
    ScheduledExecutorService scheduler = createCapturingScheduler(timeoutTasks, queuedTasks);
    try (TransactionContextImpl context =
        createInlineBeginContext(executorProvider(scheduler, false))) {
      assertTrue(context.getTransactionSelector().hasBegin());
      ApiFuture<CommitResponse> commitFuture = context.commitAsync();
      assertEquals(1, timeoutTasks.size());

      timeoutTasks.get(0).run();
      assertTrue(queuedTasks.isEmpty());

      ExecutionException executionException =
          assertThrows(ExecutionException.class, () -> commitFuture.get(1, TimeUnit.SECONDS));
      assertEquals(
          ErrorCode.DEADLINE_EXCEEDED,
          ((SpannerException) executionException.getCause()).getErrorCode());
      assertFalse(context.isAborted());
      verify(rpc, never()).commitAsync(any(CommitRequest.class), anyMap(), anyBoolean());
    }
  }

  @Test(timeout = 10_000L)
  @SuppressWarnings("unchecked")
  public void testCommitAsyncPendingFailsWhenTransactionIdFutureFails() {
    try (CloseableExecutorProvider provider =
            SpannerOptions.createAsyncExecutorProvider(1, 60L, TimeUnit.SECONDS);
        TransactionContextImpl context = createInlineBeginContext(provider)) {
      assertTrue(context.getTransactionSelector().hasBegin());
      ApiFuture<CommitResponse> commitFuture = context.commitAsync();
      assertFalse(commitFuture.isDone());

      context.onDone(/* withBeginTransaction= */ true);
      ExecutionException executionException =
          assertThrows(ExecutionException.class, () -> commitFuture.get(5, TimeUnit.SECONDS));
      assertEquals(
          ErrorCode.FAILED_PRECONDITION,
          ((SpannerException) executionException.getCause()).getErrorCode());
      verify(rpc, never()).commitAsync(any(CommitRequest.class), anyMap(), anyBoolean());
    }
  }

  @Test(timeout = 10_000L)
  @SuppressWarnings("unchecked")
  public void testCommitAsyncPendingWithoutExecutorProviderFailsFuture() {
    try (TransactionContextImpl context = createInlineBeginContext()) {
      assertTrue(context.getTransactionSelector().hasBegin());
      ApiFuture<CommitResponse> commitFuture = context.commitAsync();
      assertTrue(commitFuture.isDone());
      ExecutionException executionException =
          assertThrows(ExecutionException.class, () -> commitFuture.get(1, TimeUnit.SECONDS));
      assertTrue(executionException.getCause() instanceof SpannerException);
      assertTrue(executionException.getCause().getCause() instanceof IllegalStateException);
      verify(rpc, never()).commitAsync(any(CommitRequest.class), anyMap(), anyBoolean());
    }
  }

  @Test(timeout = 10_000L)
  @SuppressWarnings("unchecked")
  public void testCommitAsyncAlreadyCancelledBeforeAwaitDoesNotAcquireExecutor() {
    AtomicInteger providerCalls = new AtomicInteger();
    ExecutorProvider provider = unusedExecutorProvider(providerCalls);
    try (TransactionContextImpl context = createInlineBeginContext(provider)) {
      assertTrue(context.getTransactionSelector().hasBegin());
      context.increaseAsyncOperations();
      ApiFuture<CommitResponse> commitFuture = context.commitAsync();
      assertTrue(commitFuture.cancel(false));

      context.decreaseAsyncOperations();
      assertFalse(context.transactionIdFuture.isDone());
      verify(rpc, never()).commitAsync(any(CommitRequest.class), anyMap(), anyBoolean());
    }
    assertEquals(0, providerCalls.get());
  }

  @Test(timeout = 10_000L)
  public void testCommitAsyncPendingShutsDownAutoCloseSchedulerOnCompletion() throws Exception {
    ScheduledThreadPoolExecutor autoCloseScheduler = new ScheduledThreadPoolExecutor(1);
    autoCloseScheduler.setRemoveOnCancelPolicy(true);
    ExecutorProvider provider = executorProvider(autoCloseScheduler, true);
    try (TransactionContextImpl context = createInlineBeginContext(provider)) {
      assertTrue(context.getTransactionSelector().hasBegin());
      ApiFuture<CommitResponse> commitFuture = context.commitAsync();
      assertFalse(autoCloseScheduler.isShutdown());

      context.onTransactionMetadata(
          Transaction.newBuilder().setId(ByteString.copyFromUtf8("tx-commit-ac")).build(),
          /* shouldIncludeId= */ true);
      assertEquals(99L, commitFuture.get(5, TimeUnit.SECONDS).getCommitTimestamp().getSeconds());
      assertTrue(autoCloseScheduler.awaitTermination(5, TimeUnit.SECONDS));
    } finally {
      autoCloseScheduler.shutdownNow();
    }
  }

  @Test(timeout = 10_000L)
  @SuppressWarnings("unchecked")
  public void testExecuteUpdateAsyncResumeSyncFailureStillDrainsSubsequentSibling()
      throws Exception {
    ISpan firstSpan = mock(ISpan.class);
    ISpan secondSpan = mock(ISpan.class);
    when(tracer.spanBuilderWithExplicitParent(
            eq(SpannerImpl.UPDATE), eq(span), any(Attributes.class)))
        .thenReturn(firstSpan, secondSpan);
    IllegalStateException expectedFailure = new IllegalStateException("u2 boom");
    when(rpc.executeQueryAsync(any(ExecuteSqlRequest.class), anyMap(), anyBoolean()))
        .thenThrow(expectedFailure)
        .thenReturn(ApiFutures.immediateFuture(updateResult(7L)));
    ScheduledThreadPoolExecutor autoCloseScheduler = new ScheduledThreadPoolExecutor(1);
    autoCloseScheduler.setRemoveOnCancelPolicy(true);
    ExecutorProvider provider = executorProvider(autoCloseScheduler, true);
    try (TransactionContextImpl context = createInlineBeginContext(provider)) {
      assertTrue(context.getTransactionSelector().hasBegin());
      ApiFuture<Long> updateTwo = context.executeUpdateAsync(Statement.of("U2"));
      ApiFuture<Long> updateThree = context.executeUpdateAsync(Statement.of("U3"));

      context.onTransactionMetadata(
          Transaction.newBuilder().setId(ByteString.copyFromUtf8("tx-sync-fail")).build(),
          /* shouldIncludeId= */ true);
      ExecutionException executionException =
          assertThrows(ExecutionException.class, () -> updateTwo.get(5, TimeUnit.SECONDS));
      assertTrue(executionException.getCause() instanceof SpannerException);
      assertSame(expectedFailure, executionException.getCause().getCause());
      assertEquals(Long.valueOf(7L), updateThree.get(5, TimeUnit.SECONDS));
      assertTrue(autoCloseScheduler.awaitTermination(5, TimeUnit.SECONDS));
      verify(firstSpan).end();
      verify(secondSpan).end();
      assertEquals(
          99L, context.commitAsync().get(5, TimeUnit.SECONDS).getCommitTimestamp().getSeconds());
    } finally {
      autoCloseScheduler.shutdownNow();
    }
  }

  @Test(timeout = 10_000L)
  @SuppressWarnings("unchecked")
  public void testBatchUpdateAsyncSiblingCancelWhileSuspendedSkipsRpcAndAllowsCommit()
      throws Exception {
    ISpan operationSpan = mock(ISpan.class);
    when(tracer.spanBuilderWithExplicitParent(
            eq(SpannerImpl.BATCH_UPDATE), eq(span), any(Attributes.class)))
        .thenReturn(operationSpan);
    try (CloseableExecutorProvider provider =
            SpannerOptions.createAsyncExecutorProvider(1, 60L, TimeUnit.SECONDS);
        TransactionContextImpl context = createInlineBeginContext(provider)) {
      ScheduledThreadPoolExecutor scheduler = (ScheduledThreadPoolExecutor) provider.getExecutor();
      assertTrue(context.getTransactionSelector().hasBegin());
      ApiFuture<long[]> batchFuture =
          context.batchUpdateAsync(Collections.singletonList(Statement.of("U2")));
      assertEquals(1, scheduler.getQueue().size());

      assertTrue(batchFuture.cancel(true));
      assertTrue(batchFuture.isCancelled());
      assertFalse(context.transactionIdFuture.isCancelled());
      assertTrue(scheduler.getQueue().isEmpty());
      verify(operationSpan).end();

      context.onTransactionMetadata(
          Transaction.newBuilder().setId(ByteString.copyFromUtf8("tx-batch-cancel")).build(),
          /* shouldIncludeId= */ true);
      assertTrue(scheduler.submit(() -> true).get(5, TimeUnit.SECONDS));
      verify(rpc, never())
          .executeBatchDmlAsync(any(ExecuteBatchDmlRequest.class), anyMap(), anyBoolean());
      assertEquals(
          99L, context.commitAsync().get(5, TimeUnit.SECONDS).getCommitTimestamp().getSeconds());
    }
  }

  @Test(timeout = 10_000L)
  @SuppressWarnings("unchecked")
  public void testRollbackAsyncCancelsQueuedPendingDmlAndReleasesAutoCloseScheduler()
      throws Exception {
    ISpan updateSpan = mock(ISpan.class);
    ISpan batchSpan = mock(ISpan.class);
    when(tracer.spanBuilderWithExplicitParent(
            eq(SpannerImpl.UPDATE), eq(span), any(Attributes.class)))
        .thenReturn(updateSpan);
    when(tracer.spanBuilderWithExplicitParent(
            eq(SpannerImpl.BATCH_UPDATE), eq(span), any(Attributes.class)))
        .thenReturn(batchSpan);
    when(rpc.rollbackAsync(any(RollbackRequest.class), anyMap(), eq(true)))
        .thenReturn(ApiFutures.immediateFuture(Empty.getDefaultInstance()));
    ScheduledThreadPoolExecutor autoCloseScheduler = new ScheduledThreadPoolExecutor(1);
    autoCloseScheduler.setRemoveOnCancelPolicy(true);
    try (TransactionContextImpl context =
        createInlineBeginContext(executorProvider(autoCloseScheduler, true))) {
      assertTrue(context.getTransactionSelector().hasBegin());
      ApiFuture<Long> updateFuture = context.executeUpdateAsync(Statement.of("U2"));
      ApiFuture<long[]> batchFuture =
          context.batchUpdateAsync(Collections.singletonList(Statement.of("B3")));
      assertEquals(1, autoCloseScheduler.getQueue().size());

      ApiFuture<Empty> rollbackFuture = context.rollbackAsync();
      assertTrue(updateFuture.isCancelled());
      assertTrue(batchFuture.isCancelled());
      assertFalse(context.transactionIdFuture.isCancelled());
      assertTrue(autoCloseScheduler.getQueue().isEmpty());
      assertTrue(autoCloseScheduler.awaitTermination(5, TimeUnit.SECONDS));
      verify(updateSpan).end();
      verify(batchSpan).end();

      context.onTransactionMetadata(
          Transaction.newBuilder().setId(ByteString.copyFromUtf8("tx-rollback")).build(),
          /* shouldIncludeId= */ true);
      rollbackFuture.get(5, TimeUnit.SECONDS);
      verify(rpc).rollbackAsync(any(RollbackRequest.class), anyMap(), eq(true));
      verify(rpc, never()).executeQueryAsync(any(ExecuteSqlRequest.class), anyMap(), anyBoolean());
      verify(rpc, never())
          .executeBatchDmlAsync(any(ExecuteBatchDmlRequest.class), anyMap(), anyBoolean());
    } finally {
      autoCloseScheduler.shutdownNow();
    }
  }

  @Test(timeout = 10_000L)
  @SuppressWarnings("unchecked")
  public void
      testExecuteUpdateAsyncRacingWithRollbackDuringLeaseAcquisitionCancelsAndReleasesLease()
          throws Exception {
    ISpan operationSpan = mock(ISpan.class);
    when(tracer.spanBuilderWithExplicitParent(
            eq(SpannerImpl.UPDATE), eq(span), any(Attributes.class)))
        .thenReturn(operationSpan);
    when(rpc.rollbackAsync(any(RollbackRequest.class), anyMap(), eq(true)))
        .thenReturn(ApiFutures.immediateFuture(Empty.getDefaultInstance()));
    ScheduledThreadPoolExecutor autoCloseScheduler = new ScheduledThreadPoolExecutor(1);
    autoCloseScheduler.setRemoveOnCancelPolicy(true);
    AtomicReference<TransactionContextImpl> contextReference = new AtomicReference<>();
    ExecutorProvider provider =
        executorProvider(
            () -> {
              contextReference.get().rollbackAsync();
              return autoCloseScheduler;
            },
            true);
    try (TransactionContextImpl context = createInlineBeginContext(provider)) {
      contextReference.set(context);
      assertTrue(context.getTransactionSelector().hasBegin());
      ApiFuture<Long> updateFuture = context.executeUpdateAsync(Statement.of("U2"));
      assertTrue(updateFuture.isCancelled());
      assertTrue(autoCloseScheduler.getQueue().isEmpty());
      assertTrue(autoCloseScheduler.awaitTermination(5, TimeUnit.SECONDS));
      verify(operationSpan).end();

      context.onTransactionMetadata(
          Transaction.newBuilder().setId(ByteString.copyFromUtf8("tx-closed-race")).build(),
          /* shouldIncludeId= */ true);
      verify(rpc, never()).executeQueryAsync(any(ExecuteSqlRequest.class), anyMap(), anyBoolean());
    } finally {
      autoCloseScheduler.shutdownNow();
    }
  }

  @Test(timeout = 10_000L)
  @SuppressWarnings("unchecked")
  public void testCommitAsyncWhenScheduleRejectsReleasesAutoCloseSchedulerAndFails() {
    ScheduledExecutorService scheduler = mock(ScheduledExecutorService.class);
    when(scheduler.schedule(any(Runnable.class), any(Long.class), any(TimeUnit.class)))
        .thenThrow(new RejectedExecutionException("schedule rejected"));
    try (TransactionContextImpl context =
        createInlineBeginContext(executorProvider(scheduler, true))) {
      assertTrue(context.getTransactionSelector().hasBegin());
      ApiFuture<CommitResponse> commitFuture = context.commitAsync();
      assertTrue(commitFuture.isDone());
      ExecutionException executionException =
          assertThrows(ExecutionException.class, () -> commitFuture.get(1, TimeUnit.SECONDS));
      assertTrue(executionException.getCause() instanceof SpannerException);
      assertTrue(executionException.getCause().getCause() instanceof RejectedExecutionException);
      verify(scheduler, times(1)).shutdown();
      verify(rpc, never()).commitAsync(any(CommitRequest.class), anyMap(), anyBoolean());
    }
  }

  @Test(timeout = 10_000L)
  @SuppressWarnings("unchecked")
  public void testCommitAsyncWhenTransactionIdResolvesDuringScheduleReleasesLeaseAndCommits()
      throws Exception {
    ScheduledExecutorService scheduler = mock(ScheduledExecutorService.class);
    AtomicReference<TransactionContextImpl> contextReference = new AtomicReference<>();
    when(scheduler.schedule(any(Runnable.class), any(Long.class), any(TimeUnit.class)))
        .thenAnswer(
            invocation -> {
              contextReference
                  .get()
                  .onTransactionMetadata(
                      Transaction.newBuilder().setId(ByteString.copyFromUtf8("tx-sched")).build(),
                      /* shouldIncludeId= */ true);
              return mock(ScheduledFuture.class);
            });
    try (TransactionContextImpl context =
        createInlineBeginContext(executorProvider(scheduler, true))) {
      contextReference.set(context);
      assertTrue(context.getTransactionSelector().hasBegin());
      ApiFuture<CommitResponse> commitFuture = context.commitAsync();
      assertEquals(99L, commitFuture.get(5, TimeUnit.SECONDS).getCommitTimestamp().getSeconds());
      verify(scheduler, times(1)).shutdown();
      verify(scheduler, never()).execute(any(Runnable.class));
    }
  }

  @Test(timeout = 10_000L)
  @SuppressWarnings("unchecked")
  public void testExecuteUpdateAsyncWhenScheduleRejectsFailsFutureAndReleasesAutoCloseScheduler()
      throws Exception {
    ISpan operationSpan = mock(ISpan.class);
    when(tracer.spanBuilderWithExplicitParent(
            eq(SpannerImpl.UPDATE), eq(span), any(Attributes.class)))
        .thenReturn(operationSpan);
    ScheduledExecutorService scheduler = mock(ScheduledExecutorService.class);
    when(scheduler.schedule(any(Runnable.class), any(Long.class), any(TimeUnit.class)))
        .thenThrow(new RejectedExecutionException("schedule rejected"));
    try (TransactionContextImpl context =
        createInlineBeginContext(executorProvider(scheduler, true))) {
      assertTrue(context.getTransactionSelector().hasBegin());
      ApiFuture<Long> updateFuture = context.executeUpdateAsync(Statement.of("U2"));
      assertTrue(updateFuture.isDone());
      ExecutionException executionException =
          assertThrows(ExecutionException.class, () -> updateFuture.get(1, TimeUnit.SECONDS));
      assertTrue(executionException.getCause() instanceof SpannerException);
      assertTrue(executionException.getCause().getCause() instanceof RejectedExecutionException);
      verify(operationSpan).end();
      verify(scheduler, times(1)).shutdown();

      context.onTransactionMetadata(
          Transaction.newBuilder().setId(ByteString.copyFromUtf8("tx-sched-rej")).build(),
          /* shouldIncludeId= */ true);
      assertEquals(
          99L, context.commitAsync().get(5, TimeUnit.SECONDS).getCommitTimestamp().getSeconds());
      verify(rpc, never()).executeQueryAsync(any(ExecuteSqlRequest.class), anyMap(), anyBoolean());
    }
  }

  @Test(timeout = 10_000L)
  public void testExecuteOnSchedulerRethrowsErrorThrownInlineAfterTaskStarts() {
    Executor directExecutor = Runnable::run;
    AssertionError expectedError = new AssertionError("inline boom");
    AtomicBoolean onRejectedCalled = new AtomicBoolean();
    AssertionError thrown =
        assertThrows(
            AssertionError.class,
            () ->
                AbstractReadContext.executeOnScheduler(
                    directExecutor,
                    Context.ROOT,
                    () -> {
                      throw expectedError;
                    },
                    ignored -> onRejectedCalled.set(true)));
    assertSame(expectedError, thrown);
    assertFalse(onRejectedCalled.get());
  }

  @Test(timeout = 10_000L)
  public void testExecuteUpdateAsyncPreconditionFailureEndsSpan() {
    ISpan operationSpan = mock(ISpan.class);
    when(tracer.spanBuilderWithExplicitParent(
            eq(SpannerImpl.UPDATE), eq(span), any(Attributes.class)))
        .thenReturn(operationSpan);
    try (TransactionContextImpl context = createInlineBeginContext()) {
      SpannerException thrown =
          assertThrows(
              SpannerException.class,
              () ->
                  context.executeUpdateAsync(
                      Statement.of("U1"), Options.excludeTxnFromChangeStreams()));
      assertEquals(ErrorCode.INVALID_ARGUMENT, thrown.getErrorCode());
      assertNull(context.transactionIdFuture);
      verify(operationSpan).setStatus(thrown);
      verify(operationSpan).end();
    }
  }

  @Test(timeout = 10_000L)
  @SuppressWarnings("unchecked")
  public void testBatchUpdateAsyncClaimantSyncFailureFailsTransactionIdFuture() {
    ISpan operationSpan = mock(ISpan.class);
    when(tracer.spanBuilderWithExplicitParent(
            eq(SpannerImpl.BATCH_UPDATE), eq(span), any(Attributes.class)))
        .thenReturn(operationSpan);
    RuntimeException expectedFailure = new IllegalStateException("batch start failed");
    when(rpc.executeBatchDmlAsync(any(ExecuteBatchDmlRequest.class), anyMap(), eq(true)))
        .thenThrow(expectedFailure);
    try (TransactionContextImpl context = createInlineBeginContext()) {
      IllegalStateException thrown =
          assertThrows(
              IllegalStateException.class,
              () -> context.batchUpdateAsync(Collections.singletonList(Statement.of("B1"))));
      assertSame(expectedFailure, thrown);
      assertTrue(context.transactionIdFuture.isDone());
      ExecutionException executionException =
          assertThrows(
              ExecutionException.class, () -> context.transactionIdFuture.get(1, TimeUnit.SECONDS));
      assertEquals(
          ErrorCode.ABORTED, ((SpannerException) executionException.getCause()).getErrorCode());
      verify(operationSpan).end();
    }
  }

  @Test(timeout = 10_000L)
  @SuppressWarnings("unchecked")
  public void testSyncCommitInterruptedWhilePendingCancelsWaitAndReleasesAutoCloseScheduler()
      throws Exception {
    ScheduledThreadPoolExecutor autoCloseScheduler = new ScheduledThreadPoolExecutor(1);
    autoCloseScheduler.setRemoveOnCancelPolicy(true);
    try (TransactionContextImpl context =
        createInlineBeginContext(executorProvider(autoCloseScheduler, true))) {
      assertTrue(context.getTransactionSelector().hasBegin());
      SpannerException thrown;
      try {
        Thread.currentThread().interrupt();
        thrown = assertThrows(SpannerException.class, context::commit);
        assertTrue(Thread.interrupted());
      } finally {
        Thread.interrupted();
      }
      assertEquals(ErrorCode.CANCELLED, thrown.getErrorCode());
      assertTrue(autoCloseScheduler.getQueue().isEmpty());
      assertTrue(autoCloseScheduler.awaitTermination(5, TimeUnit.SECONDS));

      context.onTransactionMetadata(
          Transaction.newBuilder().setId(ByteString.copyFromUtf8("tx-sync-interrupt")).build(),
          /* shouldIncludeId= */ true);
      verify(rpc, never()).commitAsync(any(CommitRequest.class), anyMap(), anyBoolean());
    } finally {
      autoCloseScheduler.shutdownNow();
    }
  }

  @Test(timeout = 10_000L)
  @SuppressWarnings("unchecked")
  public void testExecuteUpdateAsyncCancelledAfterDrainPopsSkipsRpcAndReleasesOperation()
      throws Exception {
    ISpan operationSpan = mock(ISpan.class);
    when(tracer.spanBuilderWithExplicitParent(
            eq(SpannerImpl.UPDATE), eq(span), any(Attributes.class)))
        .thenReturn(operationSpan);
    AtomicReference<ApiFuture<Long>> updateFutureReference = new AtomicReference<>();
    AtomicBoolean scopeClosed = new AtomicBoolean();
    when(tracer.withSpan(operationSpan))
        .thenAnswer(invocation -> (IScope) () -> {})
        .thenAnswer(
            invocation -> {
              assertTrue(updateFutureReference.get().cancel(false));
              return (IScope) () -> scopeClosed.set(true);
            });
    List<Runnable> queuedDrainTasks = new ArrayList<>();
    ScheduledExecutorService scheduler =
        createCapturingScheduler(new ArrayList<>(), queuedDrainTasks);
    try (TransactionContextImpl context =
        createInlineBeginContext(executorProvider(scheduler, false))) {
      assertTrue(context.getTransactionSelector().hasBegin());
      ApiFuture<Long> updateFuture = context.executeUpdateAsync(Statement.of("U2"));
      updateFutureReference.set(updateFuture);

      context.onTransactionMetadata(
          Transaction.newBuilder().setId(ByteString.copyFromUtf8("tx-cancel-popped")).build(),
          /* shouldIncludeId= */ true);
      assertTrue(queuedDrainTasks.isEmpty());

      assertTrue(updateFuture.isCancelled());
      assertTrue(scopeClosed.get());
      verify(rpc, never()).executeQueryAsync(any(ExecuteSqlRequest.class), anyMap(), anyBoolean());
      verify(operationSpan, never()).setStatus(any(Throwable.class));
      verify(operationSpan).end();
      assertEquals(
          99L, context.commitAsync().get(5, TimeUnit.SECONDS).getCommitTimestamp().getSeconds());
    }
  }

  @Test(timeout = 10_000L)
  @SuppressWarnings("unchecked")
  public void testExecuteUpdateAsyncSurfacesTransactionIdFailureAndMarksAbortedWithoutExecute()
      throws Exception {
    ISpan operationSpan = mock(ISpan.class);
    when(tracer.spanBuilderWithExplicitParent(
            eq(SpannerImpl.UPDATE), eq(span), any(Attributes.class)))
        .thenReturn(operationSpan);
    AtomicInteger executeCalls = new AtomicInteger();
    ScheduledThreadPoolExecutor rejectingScheduler =
        new ScheduledThreadPoolExecutor(1) {
          @Override
          public void execute(Runnable command) {
            executeCalls.incrementAndGet();
            throw new RejectedExecutionException("rejected");
          }
        };
    rejectingScheduler.setRemoveOnCancelPolicy(true);
    try (TransactionContextImpl context =
        createInlineBeginContext(executorProvider(rejectingScheduler, true))) {
      assertTrue(context.getTransactionSelector().hasBegin());
      ApiFuture<Long> updateFuture = context.executeUpdateAsync(Statement.of("U2"));

      context.onError(
          SpannerExceptionFactory.newSpannerException(
              ErrorCode.ABORTED,
              "claimant aborted",
              SpannerExceptionFactory.createAbortedExceptionWithRetryDelay(
                  "claimant aborted", /* cause= */ null, 0, 1)),
          /* withBeginTransaction= */ true,
          /* lastStatement= */ true);
      assertEquals(0, executeCalls.get());
      assertTrue(context.isAborted());
      assertTrue(updateFuture.isDone());
      ExecutionException executionException =
          assertThrows(ExecutionException.class, () -> updateFuture.get(1, TimeUnit.SECONDS));
      assertTrue(executionException.getCause() instanceof AbortedException);
      assertTrue(rejectingScheduler.awaitTermination(5, TimeUnit.SECONDS));
      verify(operationSpan).setStatus(any(AbortedException.class));
      verify(operationSpan).end();
      verify(rpc, never()).executeQueryAsync(any(ExecuteSqlRequest.class), anyMap(), anyBoolean());
    } finally {
      rejectingScheduler.shutdownNow();
    }
  }

  @Test(timeout = 10_000L)
  @SuppressWarnings("unchecked")
  public void testRollbackAsyncSpanEndFailureStillCancelsQueuedDmlReleasesLeaseAndRollsBack()
      throws Exception {
    ISpan firstSpan = mock(ISpan.class);
    ISpan secondSpan = mock(ISpan.class);
    doThrow(new RuntimeException("span end failed")).when(firstSpan).end();
    when(tracer.spanBuilderWithExplicitParent(
            eq(SpannerImpl.UPDATE), eq(span), any(Attributes.class)))
        .thenReturn(firstSpan, secondSpan);
    when(rpc.rollbackAsync(any(RollbackRequest.class), anyMap(), eq(true)))
        .thenReturn(ApiFutures.immediateFuture(Empty.getDefaultInstance()));
    ScheduledThreadPoolExecutor autoCloseScheduler = new ScheduledThreadPoolExecutor(1);
    autoCloseScheduler.setRemoveOnCancelPolicy(true);
    try (TransactionContextImpl context =
        createInlineBeginContext(executorProvider(autoCloseScheduler, true))) {
      assertTrue(context.getTransactionSelector().hasBegin());
      ApiFuture<Long> firstUpdate = context.executeUpdateAsync(Statement.of("U2"));
      ApiFuture<Long> secondUpdate = context.executeUpdateAsync(Statement.of("U3"));

      ApiFuture<Empty> rollbackFuture = context.rollbackAsync();
      assertFalse(rollbackFuture.isDone());
      assertTrue(firstUpdate.isCancelled());
      assertTrue(secondUpdate.isCancelled());
      assertTrue(autoCloseScheduler.getQueue().isEmpty());
      assertTrue(autoCloseScheduler.awaitTermination(5, TimeUnit.SECONDS));
      verify(firstSpan).end();
      verify(secondSpan).end();

      ByteString expectedTransactionId = ByteString.copyFromUtf8("tx-rb-span-fail");
      context.onTransactionMetadata(
          Transaction.newBuilder().setId(expectedTransactionId).build(),
          /* shouldIncludeId= */ true);
      assertEquals(Empty.getDefaultInstance(), rollbackFuture.get(1, TimeUnit.SECONDS));
      ArgumentCaptor<RollbackRequest> rollbackCaptor =
          ArgumentCaptor.forClass(RollbackRequest.class);
      verify(rpc).rollbackAsync(rollbackCaptor.capture(), anyMap(), eq(true));
      assertEquals(expectedTransactionId, rollbackCaptor.getValue().getTransactionId());
      verify(rpc, never()).executeQueryAsync(any(ExecuteSqlRequest.class), anyMap(), anyBoolean());
    } finally {
      autoCloseScheduler.shutdownNow();
    }
  }

  @Test(timeout = 10_000L)
  @SuppressWarnings("unchecked")
  public void testCommitAsyncRestoresCallerContextWhenPendingAsyncOperationsFinish()
      throws Exception {
    Context.Key<String> contextKey = Context.key("test-commit-finish-ops-key");
    Context commitContext = Context.ROOT.withValue(contextKey, "commit");
    Context workerContext = Context.ROOT.withValue(contextKey, "worker");
    AtomicReference<String> rpcContextValue = new AtomicReference<>();
    when(rpc.commitAsync(any(CommitRequest.class), anyMap(), eq(true)))
        .thenAnswer(
            invocation -> {
              rpcContextValue.set(contextKey.get());
              return ApiFutures.immediateFuture(
                  com.google.spanner.v1.CommitResponse.newBuilder()
                      .setCommitTimestamp(
                          Timestamp.newBuilder().setSeconds(99L).setNanos(0).build())
                      .build());
            });
    try (TransactionContextImpl context = createContext()) {
      context.increaseAsyncOperations();
      AtomicReference<ApiFuture<CommitResponse>> commitFutureReference = new AtomicReference<>();
      commitContext.run(() -> commitFutureReference.set(context.commitAsync()));
      assertFalse(commitFutureReference.get().isDone());

      workerContext.run(
          () -> {
            context.decreaseAsyncOperations();
            assertEquals("worker", contextKey.get());
          });

      assertEquals(
          99L,
          commitFutureReference.get().get(1, TimeUnit.SECONDS).getCommitTimestamp().getSeconds());
      assertEquals("commit", rpcContextValue.get());
    }
  }

  @Test(timeout = 10_000L)
  @SuppressWarnings("unchecked")
  public void testSyncExecuteUpdateWaitsForActiveAsyncDmlDrainAndPreservesSeqnos()
      throws Exception {
    List<String> dispatched = new CopyOnWriteArrayList<>();
    CountDownLatch asyncStartedLatch = new CountDownLatch(1);
    CountDownLatch releaseAsyncLatch = new CountDownLatch(1);
    when(rpc.executeQueryAsync(any(ExecuteSqlRequest.class), anyMap(), anyBoolean()))
        .thenAnswer(
            invocation -> {
              ExecuteSqlRequest request = invocation.getArgument(0, ExecuteSqlRequest.class);
              dispatched.add(request.getSql() + ":" + request.getSeqno());
              asyncStartedLatch.countDown();
              assertTrue(releaseAsyncLatch.await(5, TimeUnit.SECONDS));
              return ApiFutures.immediateFuture(updateResult(2L));
            });
    when(rpc.executeQuery(any(ExecuteSqlRequest.class), anyMap(), anyBoolean()))
        .thenAnswer(
            invocation -> {
              ExecuteSqlRequest request = invocation.getArgument(0, ExecuteSqlRequest.class);
              dispatched.add(request.getSql() + ":" + request.getSeqno());
              return updateResult(1L);
            });
    ScheduledThreadPoolExecutor autoCloseScheduler = new ScheduledThreadPoolExecutor(1);
    autoCloseScheduler.setRemoveOnCancelPolicy(true);
    ExecutorService resolverExecutor = Executors.newSingleThreadExecutor();
    AtomicReference<Long> syncResultReference = new AtomicReference<>();
    AtomicReference<Throwable> syncFailureReference = new AtomicReference<>();
    Thread syncThread = null;
    try (TransactionContextImpl context =
        createInlineBeginContext(executorProvider(autoCloseScheduler, true))) {
      assertTrue(context.getTransactionSelector().hasBegin());
      ApiFuture<Long> queuedUpdate = context.executeUpdateAsync(Statement.of("U2"));

      Future<?> resolverFuture =
          resolverExecutor.submit(
              () ->
                  context.onTransactionMetadata(
                      Transaction.newBuilder().setId(ByteString.copyFromUtf8("tx-seqno")).build(),
                      /* shouldIncludeId= */ true));
      assertTrue(asyncStartedLatch.await(5, TimeUnit.SECONDS));

      syncThread =
          new Thread(
              () -> {
                try {
                  syncResultReference.set(context.executeUpdate(Statement.of("U3")));
                } catch (Throwable throwable) {
                  syncFailureReference.set(throwable);
                }
              });
      syncThread.start();
      while (syncThread.isAlive() && syncThread.getState() != Thread.State.TIMED_WAITING) {
        Thread.yield();
      }
      verify(rpc, never()).executeQuery(any(ExecuteSqlRequest.class), anyMap(), anyBoolean());

      releaseAsyncLatch.countDown();
      resolverFuture.get(5, TimeUnit.SECONDS);
      syncThread.join(5_000L);
      assertFalse(syncThread.isAlive());
      assertNull(syncFailureReference.get());
      assertEquals(Long.valueOf(1L), syncResultReference.get());
      assertEquals(Long.valueOf(2L), queuedUpdate.get(1, TimeUnit.SECONDS));
      assertEquals(Arrays.asList("U2:1", "U3:2"), dispatched);
      assertTrue(autoCloseScheduler.awaitTermination(5, TimeUnit.SECONDS));
    } finally {
      releaseAsyncLatch.countDown();
      if (syncThread != null) {
        syncThread.interrupt();
      }
      resolverExecutor.shutdownNow();
      autoCloseScheduler.shutdownNow();
    }
  }

  @Test(timeout = 10_000L)
  @SuppressWarnings("unchecked")
  public void testCancelledQueuedAsyncUpdateDoesNotConsumeSeqnoForLaterBatchUpdate()
      throws Exception {
    List<Runnable> queuedDrainTasks = new ArrayList<>();
    ScheduledExecutorService scheduler =
        createCapturingScheduler(new ArrayList<>(), queuedDrainTasks);
    when(rpc.executeBatchDmlAsync(any(ExecuteBatchDmlRequest.class), anyMap(), eq(true)))
        .thenReturn(
            ApiFutures.immediateFuture(
                ExecuteBatchDmlResponse.newBuilder()
                    .addResultSets(updateResult(3L))
                    .setStatus(Status.newBuilder().setCode(Code.OK_VALUE).build())
                    .build()));
    try (TransactionContextImpl context =
        createInlineBeginContext(executorProvider(scheduler, false))) {
      assertTrue(context.getTransactionSelector().hasBegin());
      ApiFuture<Long> cancelledUpdate = context.executeUpdateAsync(Statement.of("U2"));
      ApiFuture<long[]> batchUpdate =
          context.batchUpdateAsync(Collections.singletonList(Statement.of("B3")));
      assertTrue(cancelledUpdate.cancel(false));

      context.onTransactionMetadata(
          Transaction.newBuilder().setId(ByteString.copyFromUtf8("tx-seqno-batch")).build(),
          /* shouldIncludeId= */ true);
      assertTrue(queuedDrainTasks.isEmpty());
      assertArrayEquals(new long[] {3L}, batchUpdate.get(1, TimeUnit.SECONDS));

      ArgumentCaptor<ExecuteBatchDmlRequest> batchCaptor =
          ArgumentCaptor.forClass(ExecuteBatchDmlRequest.class);
      verify(rpc).executeBatchDmlAsync(batchCaptor.capture(), anyMap(), eq(true));
      assertEquals(1L, batchCaptor.getValue().getSeqno());
      verify(rpc, never()).executeQueryAsync(any(ExecuteSqlRequest.class), anyMap(), anyBoolean());
    }
  }

  @Test(timeout = 10_000L)
  @SuppressWarnings("unchecked")
  public void testStreamingQueryAssignsSeqnoAtStartAndSkipsWhenClosedEarly() {
    when(tracer.spanBuilderWithExplicitParent(
            eq(SpannerImpl.QUERY), eq(span), any(Attributes.class)))
        .thenReturn(span);
    when(rpc.getExecuteQueryRetrySettings())
        .thenReturn(SpannerStubSettings.newBuilder().executeSqlSettings().getRetrySettings());
    when(rpc.getExecuteQueryRetryableCodes()).thenReturn(Collections.emptySet());
    when(rpc.executeQuery(any(ExecuteSqlRequest.class), anyMap(), anyBoolean()))
        .thenReturn(updateResult(1L));
    when(rpc.executeQuery(
            any(ExecuteSqlRequest.class),
            any(ResultStreamConsumer.class),
            anyMap(),
            any(),
            anyBoolean()))
        .thenAnswer(
            invocation -> {
              ResultStreamConsumer consumer = invocation.getArgument(1, ResultStreamConsumer.class);
              consumer.onPartialResultSet(
                  PartialResultSet.newBuilder()
                      .setMetadata(
                          ResultSetMetadata.newBuilder()
                              .setRowType(StructType.getDefaultInstance())
                              .build())
                      .build());
              consumer.onCompleted();
              return mock(StreamingCall.class);
            });
    try (TransactionContextImpl context = createContext()) {
      try (ResultSet unusedQuery = context.executeQuery(Statement.of("SELECT 1"))) {
        assertEquals(1L, context.executeUpdate(Statement.of("UPDATE FOO SET BAR = 1")));
      }
      try (ResultSet startedQuery = context.executeQuery(Statement.of("SELECT 2"))) {
        assertEquals(1L, context.executeUpdate(Statement.of("UPDATE FOO SET BAR = 2")));
        assertFalse(startedQuery.next());
      }

      ArgumentCaptor<ExecuteSqlRequest> updateCaptor =
          ArgumentCaptor.forClass(ExecuteSqlRequest.class);
      verify(rpc, times(2)).executeQuery(updateCaptor.capture(), anyMap(), eq(true));
      assertEquals(1L, updateCaptor.getAllValues().get(0).getSeqno());
      assertEquals(2L, updateCaptor.getAllValues().get(1).getSeqno());

      ArgumentCaptor<ExecuteSqlRequest> queryCaptor =
          ArgumentCaptor.forClass(ExecuteSqlRequest.class);
      verify(rpc, times(1))
          .executeQuery(
              queryCaptor.capture(), any(ResultStreamConsumer.class), anyMap(), any(), eq(true));
      assertEquals("SELECT 2", queryCaptor.getValue().getSql());
      assertEquals(3L, queryCaptor.getValue().getSeqno());
    }
  }

  @Test(timeout = 10_000L)
  @SuppressWarnings("unchecked")
  public void testStreamingQueryRetryKeepsInitialSeqno() {
    when(tracer.spanBuilderWithExplicitParent(
            eq(SpannerImpl.QUERY), eq(span), any(Attributes.class)))
        .thenReturn(span);
    when(tracer.getCurrentSpan()).thenReturn(span);
    when(rpc.getExecuteQueryRetrySettings())
        .thenReturn(
            SpannerStubSettings.newBuilder().executeSqlSettings().getRetrySettings().toBuilder()
                .setInitialRetryDelayDuration(Duration.ZERO)
                .setMaxRetryDelayDuration(Duration.ZERO)
                .setJittered(false)
                .build());
    when(rpc.getExecuteQueryRetryableCodes())
        .thenReturn(Collections.singleton(StatusCode.Code.UNAVAILABLE));
    ByteString resumeToken = ByteString.copyFromUtf8("resume-1");
    AtomicInteger attempts = new AtomicInteger();
    when(rpc.executeQuery(
            any(ExecuteSqlRequest.class),
            any(ResultStreamConsumer.class),
            anyMap(),
            any(),
            anyBoolean()))
        .thenAnswer(
            invocation -> {
              ResultStreamConsumer consumer = invocation.getArgument(1, ResultStreamConsumer.class);
              if (attempts.incrementAndGet() == 1) {
                consumer.onPartialResultSet(
                    PartialResultSet.newBuilder()
                        .setMetadata(
                            ResultSetMetadata.newBuilder()
                                .setRowType(StructType.getDefaultInstance())
                                .build())
                        .setResumeToken(resumeToken)
                        .build());
                consumer.onError(
                    SpannerExceptionFactory.newSpannerException(
                        ErrorCode.UNAVAILABLE, "transient"));
              } else {
                consumer.onCompleted();
              }
              return mock(StreamingCall.class);
            });
    try (TransactionContextImpl context = createContext();
        ResultSet resultSet = context.executeQuery(Statement.of("SELECT 1"))) {
      assertFalse(resultSet.next());
      ArgumentCaptor<ExecuteSqlRequest> queryCaptor =
          ArgumentCaptor.forClass(ExecuteSqlRequest.class);
      verify(rpc, times(2))
          .executeQuery(
              queryCaptor.capture(), any(ResultStreamConsumer.class), anyMap(), any(), eq(true));
      assertEquals(1L, queryCaptor.getAllValues().get(0).getSeqno());
      assertEquals(1L, queryCaptor.getAllValues().get(1).getSeqno());
      assertEquals(resumeToken, queryCaptor.getAllValues().get(1).getResumeToken());
    }
  }

  @Test(timeout = 10_000L)
  @SuppressWarnings("unchecked")
  public void testExecuteUpdateAsyncClaimantCancelFailsTransactionIdFutureWithFailedPrecondition() {
    SettableApiFuture<com.google.spanner.v1.ResultSet> claimantRpcFuture =
        SettableApiFuture.create();
    when(rpc.executeQueryAsync(any(ExecuteSqlRequest.class), anyMap(), anyBoolean()))
        .thenReturn(claimantRpcFuture);
    List<Runnable> queuedDrainTasks = new ArrayList<>();
    ScheduledExecutorService scheduler =
        createCapturingScheduler(new ArrayList<>(), queuedDrainTasks);
    try (TransactionContextImpl context =
        createInlineBeginContext(executorProvider(scheduler, false))) {
      ApiFuture<Long> claimantUpdate = context.executeUpdateAsync(Statement.of("U1"));
      ApiFuture<Long> siblingUpdate = context.executeUpdateAsync(Statement.of("U2"));
      ApiFuture<CommitResponse> commitFuture = context.commitAsync();

      assertTrue(claimantUpdate.cancel(true));
      assertTrue(claimantRpcFuture.isCancelled());
      assertTrue(context.transactionIdFuture.isDone());
      assertTrue(queuedDrainTasks.isEmpty());

      ExecutionException siblingException =
          assertThrows(ExecutionException.class, () -> siblingUpdate.get(1, TimeUnit.SECONDS));
      SpannerException siblingCause = (SpannerException) siblingException.getCause();
      assertEquals(ErrorCode.FAILED_PRECONDITION, siblingCause.getErrorCode());
      assertTrue(
          siblingCause
              .getMessage()
              .contains("DML statement was cancelled before a transaction id was returned"));

      ExecutionException commitException =
          assertThrows(ExecutionException.class, () -> commitFuture.get(1, TimeUnit.SECONDS));
      SpannerException commitCause = (SpannerException) commitException.getCause();
      assertEquals(ErrorCode.FAILED_PRECONDITION, commitCause.getErrorCode());
      assertTrue(
          commitCause
              .getMessage()
              .contains("DML statement was cancelled before a transaction id was returned"));
      assertFalse(context.isAborted());
      verify(rpc, times(1)).executeQueryAsync(any(ExecuteSqlRequest.class), anyMap(), anyBoolean());
      verify(rpc, never()).commitAsync(any(CommitRequest.class), anyMap(), anyBoolean());
    }
  }

  @Test(timeout = 10_000L)
  @SuppressWarnings("unchecked")
  public void
      testBatchUpdateAsyncClaimantDerivedCancelFailsTransactionIdFutureWithFailedPrecondition() {
    SettableApiFuture<ExecuteBatchDmlResponse> claimantRpcFuture = SettableApiFuture.create();
    when(rpc.executeBatchDmlAsync(any(ExecuteBatchDmlRequest.class), anyMap(), eq(true)))
        .thenReturn(claimantRpcFuture);
    AtomicInteger providerCalls = new AtomicInteger();
    ExecutorProvider provider = unusedExecutorProvider(providerCalls);
    try (TransactionContextImpl context = createInlineBeginContext(provider)) {
      ApiFuture<long[]> claimantBatch =
          context.batchUpdateAsync(Collections.singletonList(Statement.of("B1")));
      ApiFuture<Integer> derivedFuture =
          ApiFutures.transform(
              claimantBatch, counts -> counts.length, MoreExecutors.directExecutor());
      ApiFuture<CommitResponse> commitFuture = context.commitAsync();

      assertTrue(derivedFuture.cancel(true));
      assertTrue(claimantBatch.isCancelled());
      assertTrue(claimantRpcFuture.isCancelled());
      assertTrue(context.transactionIdFuture.isDone());
      assertTrue(commitFuture.isDone());

      ExecutionException commitException =
          assertThrows(ExecutionException.class, () -> commitFuture.get(1, TimeUnit.SECONDS));
      SpannerException commitCause = (SpannerException) commitException.getCause();
      assertEquals(ErrorCode.FAILED_PRECONDITION, commitCause.getErrorCode());
      assertTrue(
          commitCause
              .getMessage()
              .contains("DML statement was cancelled before a transaction id was returned"));
      assertFalse(context.isAborted());
      verify(rpc, never()).commitAsync(any(CommitRequest.class), anyMap(), anyBoolean());
    }
    assertEquals(0, providerCalls.get());
  }

  @Test(timeout = 10_000L)
  @SuppressWarnings("unchecked")
  public void testExecuteUpdateAsyncConcurrentCallerReusesQueueInstalledBeforeGetExecutor()
      throws Exception {
    ISpan outerSpan = mock(ISpan.class);
    ISpan innerSpan = mock(ISpan.class);
    when(tracer.spanBuilderWithExplicitParent(
            eq(SpannerImpl.UPDATE), eq(span), any(Attributes.class)))
        .thenReturn(outerSpan, innerSpan);
    when(rpc.executeQueryAsync(any(ExecuteSqlRequest.class), anyMap(), anyBoolean()))
        .thenReturn(
            ApiFutures.immediateFuture(updateResult(2L)),
            ApiFutures.immediateFuture(updateResult(3L)));
    ScheduledThreadPoolExecutor activeScheduler = new ScheduledThreadPoolExecutor(1);
    activeScheduler.setRemoveOnCancelPolicy(true);
    AtomicReference<TransactionContextImpl> contextReference = new AtomicReference<>();
    AtomicReference<ApiFuture<Long>> innerUpdateReference = new AtomicReference<>();
    AtomicInteger getExecutorCalls = new AtomicInteger();
    ExecutorProvider racingProvider =
        new ExecutorProvider() {
          @Override
          public boolean shouldAutoClose() {
            return true;
          }

          @Override
          public ScheduledExecutorService getExecutor() {
            assertEquals(1, getExecutorCalls.incrementAndGet());
            innerUpdateReference.set(contextReference.get().executeUpdateAsync(Statement.of("U3")));
            return activeScheduler;
          }
        };
    try (TransactionContextImpl context = createInlineBeginContext(racingProvider)) {
      contextReference.set(context);
      assertTrue(context.getTransactionSelector().hasBegin());

      ApiFuture<Long> outerUpdate = context.executeUpdateAsync(Statement.of("U2"));
      assertEquals(1, getExecutorCalls.get());
      assertFalse(activeScheduler.isShutdown());
      assertEquals(1, activeScheduler.getQueue().size());
      verify(outerSpan, never()).end();
      verify(innerSpan, never()).end();

      context.onTransactionMetadata(
          Transaction.newBuilder().setId(ByteString.copyFromUtf8("tx-race")).build(),
          /* shouldIncludeId= */ true);
      assertEquals(Long.valueOf(2L), outerUpdate.get(5, TimeUnit.SECONDS));
      assertEquals(Long.valueOf(3L), innerUpdateReference.get().get(5, TimeUnit.SECONDS));
      assertTrue(activeScheduler.awaitTermination(5, TimeUnit.SECONDS));
      verify(outerSpan).end();
      verify(innerSpan).end();

      ArgumentCaptor<ExecuteSqlRequest> requestCaptor =
          ArgumentCaptor.forClass(ExecuteSqlRequest.class);
      verify(rpc, times(2)).executeQueryAsync(requestCaptor.capture(), anyMap(), eq(true));
      assertEquals("U2", requestCaptor.getAllValues().get(0).getSql());
      assertEquals(1L, requestCaptor.getAllValues().get(0).getSeqno());
      assertEquals("U3", requestCaptor.getAllValues().get(1).getSql());
      assertEquals(2L, requestCaptor.getAllValues().get(1).getSeqno());
    } finally {
      activeScheduler.shutdownNow();
    }
  }

  @Test(timeout = 10_000L)
  @SuppressWarnings("unchecked")
  public void testExecuteUpdateAsyncConcurrentCallerFailsWhenQueueStartThrows() throws Exception {
    ISpan outerSpan = mock(ISpan.class);
    ISpan innerSpan = mock(ISpan.class);
    when(tracer.spanBuilderWithExplicitParent(
            eq(SpannerImpl.UPDATE), eq(span), any(Attributes.class)))
        .thenReturn(outerSpan, innerSpan);
    RuntimeException providerFailure = new IllegalStateException("provider failed");
    AtomicReference<TransactionContextImpl> contextReference = new AtomicReference<>();
    AtomicReference<ApiFuture<Long>> innerUpdateReference = new AtomicReference<>();
    ExecutorProvider failingProvider =
        executorProvider(
            () -> {
              innerUpdateReference.set(
                  contextReference.get().executeUpdateAsync(Statement.of("U3")));
              throw providerFailure;
            },
            true);
    try (TransactionContextImpl context = createInlineBeginContext(failingProvider)) {
      contextReference.set(context);
      assertTrue(context.getTransactionSelector().hasBegin());

      ApiFuture<Long> outerUpdate = context.executeUpdateAsync(Statement.of("U2"));
      assertTrue(outerUpdate.isDone());
      assertTrue(innerUpdateReference.get().isDone());
      assertSame(
          providerFailure,
          assertThrows(ExecutionException.class, () -> outerUpdate.get(1, TimeUnit.SECONDS))
              .getCause()
              .getCause());
      assertSame(
          providerFailure,
          assertThrows(
                  ExecutionException.class,
                  () -> innerUpdateReference.get().get(1, TimeUnit.SECONDS))
              .getCause()
              .getCause());
      verify(outerSpan).end();
      verify(innerSpan).end();

      context.onTransactionMetadata(
          Transaction.newBuilder().setId(ByteString.copyFromUtf8("tx-start-fail")).build(),
          /* shouldIncludeId= */ true);
      assertEquals(
          99L, context.commitAsync().get(5, TimeUnit.SECONDS).getCommitTimestamp().getSeconds());
    }
  }

  @Test(timeout = 10_000L)
  @SuppressWarnings("unchecked")
  public void testCommitAsyncIncludesPrecommitTokenFromSyncExecuteUpdateClaimant()
      throws Exception {
    when(session.getIsMultiplexed()).thenReturn(true);
    MultiplexedSessionPrecommitToken expectedToken =
        MultiplexedSessionPrecommitToken.newBuilder()
            .setPrecommitToken(ByteString.copyFromUtf8("tok-sync-update"))
            .setSeqNum(1)
            .build();
    CountDownLatch updateStartedLatch = new CountDownLatch(1);
    CountDownLatch releaseUpdateLatch = new CountDownLatch(1);
    when(rpc.executeQuery(any(ExecuteSqlRequest.class), anyMap(), anyBoolean()))
        .thenAnswer(
            invocation -> {
              updateStartedLatch.countDown();
              assertTrue(releaseUpdateLatch.await(5, TimeUnit.SECONDS));
              return updateResult(1L).toBuilder()
                  .setMetadata(
                      ResultSetMetadata.newBuilder()
                          .setTransaction(
                              Transaction.newBuilder()
                                  .setId(ByteString.copyFromUtf8("tx-precommit-u"))
                                  .build())
                          .build())
                  .setPrecommitToken(expectedToken)
                  .build();
            });
    ScheduledThreadPoolExecutor scheduler = new ScheduledThreadPoolExecutor(1);
    scheduler.setRemoveOnCancelPolicy(true);
    ExecutorService worker = Executors.newSingleThreadExecutor();
    try (TransactionContextImpl context =
        createInlineBeginContext(executorProvider(scheduler, false))) {
      Future<Long> updateFuture =
          worker.submit(() -> context.executeUpdate(Statement.of("UPDATE FOO SET BAR = 1")));
      assertTrue(updateStartedLatch.await(5, TimeUnit.SECONDS));

      ApiFuture<CommitResponse> commitFuture = context.commitAsync();
      assertFalse(commitFuture.isDone());
      assertEquals(1, scheduler.getQueue().size());

      releaseUpdateLatch.countDown();
      assertEquals(Long.valueOf(1L), updateFuture.get(5, TimeUnit.SECONDS));
      assertEquals(99L, commitFuture.get(5, TimeUnit.SECONDS).getCommitTimestamp().getSeconds());

      ArgumentCaptor<CommitRequest> commitCaptor = ArgumentCaptor.forClass(CommitRequest.class);
      verify(rpc).commitAsync(commitCaptor.capture(), anyMap(), eq(true));
      assertTrue(commitCaptor.getValue().hasPrecommitToken());
      assertEquals(expectedToken, commitCaptor.getValue().getPrecommitToken());
    } finally {
      releaseUpdateLatch.countDown();
      worker.shutdownNow();
      scheduler.shutdownNow();
    }
  }

  @Test(timeout = 10_000L)
  @SuppressWarnings("unchecked")
  public void testCommitAsyncIncludesPrecommitTokenFromSyncBatchUpdateClaimant() throws Exception {
    when(session.getIsMultiplexed()).thenReturn(true);
    MultiplexedSessionPrecommitToken expectedToken =
        MultiplexedSessionPrecommitToken.newBuilder()
            .setPrecommitToken(ByteString.copyFromUtf8("tok-sync-batch"))
            .setSeqNum(2)
            .build();
    CountDownLatch batchStartedLatch = new CountDownLatch(1);
    CountDownLatch releaseBatchLatch = new CountDownLatch(1);
    when(rpc.executeBatchDml(any(ExecuteBatchDmlRequest.class), anyMap(), eq(true)))
        .thenAnswer(
            invocation -> {
              batchStartedLatch.countDown();
              assertTrue(releaseBatchLatch.await(5, TimeUnit.SECONDS));
              return ExecuteBatchDmlResponse.newBuilder()
                  .setStatus(Status.newBuilder().setCode(Code.OK_VALUE).build())
                  .addResultSets(
                      updateResult(3L).toBuilder()
                          .setMetadata(
                              ResultSetMetadata.newBuilder()
                                  .setTransaction(
                                      Transaction.newBuilder()
                                          .setId(ByteString.copyFromUtf8("tx-precommit-b"))
                                          .build())
                                  .build())
                          .build())
                  .setPrecommitToken(expectedToken)
                  .build();
            });
    ScheduledThreadPoolExecutor scheduler = new ScheduledThreadPoolExecutor(1);
    scheduler.setRemoveOnCancelPolicy(true);
    ExecutorService worker = Executors.newSingleThreadExecutor();
    try (TransactionContextImpl context =
        createInlineBeginContext(executorProvider(scheduler, false))) {
      Future<long[]> batchFuture =
          worker.submit(
              () ->
                  context.batchUpdate(
                      Collections.singletonList(Statement.of("UPDATE FOO SET BAR = 1"))));
      assertTrue(batchStartedLatch.await(5, TimeUnit.SECONDS));

      ApiFuture<CommitResponse> commitFuture = context.commitAsync();
      assertFalse(commitFuture.isDone());
      assertEquals(1, scheduler.getQueue().size());

      releaseBatchLatch.countDown();
      assertArrayEquals(new long[] {3L}, batchFuture.get(5, TimeUnit.SECONDS));
      assertEquals(99L, commitFuture.get(5, TimeUnit.SECONDS).getCommitTimestamp().getSeconds());

      ArgumentCaptor<CommitRequest> commitCaptor = ArgumentCaptor.forClass(CommitRequest.class);
      verify(rpc).commitAsync(commitCaptor.capture(), anyMap(), eq(true));
      assertTrue(commitCaptor.getValue().hasPrecommitToken());
      assertEquals(expectedToken, commitCaptor.getValue().getPrecommitToken());
    } finally {
      releaseBatchLatch.countDown();
      worker.shutdownNow();
      scheduler.shutdownNow();
    }
  }

  @Test(timeout = 10_000L)
  @SuppressWarnings("unchecked")
  public void testSyncExecuteUpdateHelpsDrainQueuedAsyncDmlWhenTransactionIdSetBeforeListeners()
      throws Exception {
    List<String> dispatched = new CopyOnWriteArrayList<>();
    when(rpc.executeQueryAsync(any(ExecuteSqlRequest.class), anyMap(), anyBoolean()))
        .thenAnswer(
            invocation -> {
              ExecuteSqlRequest request = invocation.getArgument(0, ExecuteSqlRequest.class);
              dispatched.add(request.getSql() + ":" + request.getSeqno());
              return ApiFutures.immediateFuture(updateResult(2L));
            });
    when(rpc.executeQuery(any(ExecuteSqlRequest.class), anyMap(), anyBoolean()))
        .thenAnswer(
            invocation -> {
              ExecuteSqlRequest request = invocation.getArgument(0, ExecuteSqlRequest.class);
              dispatched.add(request.getSql() + ":" + request.getSeqno());
              return updateResult(1L);
            });
    ScheduledThreadPoolExecutor autoCloseScheduler = new ScheduledThreadPoolExecutor(1);
    autoCloseScheduler.setRemoveOnCancelPolicy(true);
    try (TransactionContextImpl context =
        createInlineBeginContext(executorProvider(autoCloseScheduler, true))) {
      assertTrue(context.getTransactionSelector().hasBegin());
      ApiFuture<Long> queuedUpdate = context.executeUpdateAsync(Statement.of("U2"));

      // Simulate transactionId becoming visible under lock before transactionIdFuture.set() fires.
      context.transactionId = ByteString.copyFromUtf8("tx-help");
      assertEquals(1L, context.executeUpdate(Statement.of("U3")));
      assertEquals(Long.valueOf(2L), queuedUpdate.get(1, TimeUnit.SECONDS));
      assertEquals(Arrays.asList("U2:1", "U3:2"), dispatched);
      assertTrue(autoCloseScheduler.awaitTermination(5, TimeUnit.SECONDS));
    } finally {
      autoCloseScheduler.shutdownNow();
    }
  }

  @Test(timeout = 10_000L)
  @SuppressWarnings("unchecked")
  public void testSyncBatchUpdateDrainsQueuedAsyncDmlBeforeSending() throws Exception {
    List<String> dispatched = new CopyOnWriteArrayList<>();
    when(rpc.executeQueryAsync(any(ExecuteSqlRequest.class), anyMap(), anyBoolean()))
        .thenAnswer(
            invocation -> {
              ExecuteSqlRequest request = invocation.getArgument(0, ExecuteSqlRequest.class);
              dispatched.add(request.getSql() + ":" + request.getSeqno());
              return ApiFutures.immediateFuture(updateResult(2L));
            });
    when(rpc.executeBatchDml(any(ExecuteBatchDmlRequest.class), anyMap(), eq(true)))
        .thenAnswer(
            invocation -> {
              ExecuteBatchDmlRequest request =
                  invocation.getArgument(0, ExecuteBatchDmlRequest.class);
              dispatched.add(request.getStatements(0).getSql() + ":" + request.getSeqno());
              return ExecuteBatchDmlResponse.newBuilder()
                  .setStatus(Status.newBuilder().setCode(Code.OK_VALUE).build())
                  .addResultSets(updateResult(4L))
                  .build();
            });
    ScheduledThreadPoolExecutor autoCloseScheduler = new ScheduledThreadPoolExecutor(1);
    autoCloseScheduler.setRemoveOnCancelPolicy(true);
    try (TransactionContextImpl context =
        createInlineBeginContext(executorProvider(autoCloseScheduler, true))) {
      assertTrue(context.getTransactionSelector().hasBegin());
      ApiFuture<Long> queuedUpdate = context.executeUpdateAsync(Statement.of("U2"));

      context.transactionId = ByteString.copyFromUtf8("tx-help-batch");
      assertArrayEquals(
          new long[] {4L}, context.batchUpdate(Collections.singletonList(Statement.of("B3"))));
      assertEquals(Long.valueOf(2L), queuedUpdate.get(1, TimeUnit.SECONDS));
      assertEquals(Arrays.asList("U2:1", "B3:2"), dispatched);
      assertTrue(autoCloseScheduler.awaitTermination(5, TimeUnit.SECONDS));
    } finally {
      autoCloseScheduler.shutdownNow();
    }
  }

  @Test(timeout = 10_000L)
  @SuppressWarnings("unchecked")
  public void testSyncExecuteQueryDrainsQueuedAsyncDmlBeforeSending() throws Exception {
    List<String> dispatched = new CopyOnWriteArrayList<>();
    when(tracer.spanBuilderWithExplicitParent(
            eq(SpannerImpl.QUERY), eq(span), any(Attributes.class)))
        .thenReturn(span);
    when(rpc.getExecuteQueryRetrySettings())
        .thenReturn(SpannerStubSettings.newBuilder().executeSqlSettings().getRetrySettings());
    when(rpc.getExecuteQueryRetryableCodes()).thenReturn(Collections.emptySet());
    when(rpc.executeQueryAsync(any(ExecuteSqlRequest.class), anyMap(), anyBoolean()))
        .thenAnswer(
            invocation -> {
              ExecuteSqlRequest request = invocation.getArgument(0, ExecuteSqlRequest.class);
              dispatched.add(request.getSql() + ":" + request.getSeqno());
              return ApiFutures.immediateFuture(updateResult(2L));
            });
    when(rpc.executeQuery(
            any(ExecuteSqlRequest.class),
            any(ResultStreamConsumer.class),
            anyMap(),
            any(),
            anyBoolean()))
        .thenAnswer(
            invocation -> {
              ExecuteSqlRequest request = invocation.getArgument(0, ExecuteSqlRequest.class);
              dispatched.add(request.getSql() + ":" + request.getSeqno());
              ResultStreamConsumer consumer = invocation.getArgument(1, ResultStreamConsumer.class);
              consumer.onPartialResultSet(
                  PartialResultSet.newBuilder()
                      .setMetadata(
                          ResultSetMetadata.newBuilder()
                              .setRowType(StructType.getDefaultInstance())
                              .build())
                      .build());
              consumer.onCompleted();
              return mock(StreamingCall.class);
            });
    ScheduledThreadPoolExecutor autoCloseScheduler = new ScheduledThreadPoolExecutor(1);
    autoCloseScheduler.setRemoveOnCancelPolicy(true);
    String returningDml = "INSERT INTO FOO VALUES (1) THEN RETURN 1";
    try (TransactionContextImpl context =
        createInlineBeginContext(executorProvider(autoCloseScheduler, true))) {
      assertTrue(context.getTransactionSelector().hasBegin());
      ApiFuture<Long> queuedUpdate = context.executeUpdateAsync(Statement.of("U2"));

      context.transactionId = ByteString.copyFromUtf8("tx-help-query");
      try (ResultSet resultSet = context.executeQuery(Statement.of(returningDml))) {
        assertFalse(resultSet.next());
      }
      assertEquals(Long.valueOf(2L), queuedUpdate.get(1, TimeUnit.SECONDS));
      assertEquals(Arrays.asList("U2:1", returningDml + ":2"), dispatched);
      assertTrue(autoCloseScheduler.awaitTermination(5, TimeUnit.SECONDS));
    } finally {
      autoCloseScheduler.shutdownNow();
    }
  }

  @Test(timeout = 10_000L)
  @SuppressWarnings("unchecked")
  public void testSyncExecuteUpdateReenteredDuringDrainDoesNotDeadlock() throws Exception {
    List<String> dispatched = new CopyOnWriteArrayList<>();
    AtomicReference<TransactionContextImpl> contextReference = new AtomicReference<>();
    when(rpc.executeQuery(any(ExecuteSqlRequest.class), anyMap(), anyBoolean()))
        .thenAnswer(
            invocation -> {
              ExecuteSqlRequest request = invocation.getArgument(0, ExecuteSqlRequest.class);
              dispatched.add(request.getSql() + ":" + request.getSeqno());
              return updateResult(9L);
            });
    when(rpc.executeQueryAsync(any(ExecuteSqlRequest.class), anyMap(), anyBoolean()))
        .thenAnswer(
            invocation -> {
              ExecuteSqlRequest request = invocation.getArgument(0, ExecuteSqlRequest.class);
              dispatched.add(request.getSql() + ":" + request.getSeqno());
              assertEquals(9L, contextReference.get().executeUpdate(Statement.of("U3")));
              return ApiFutures.immediateFuture(updateResult(2L));
            });
    ScheduledThreadPoolExecutor scheduler = new ScheduledThreadPoolExecutor(1);
    scheduler.setRemoveOnCancelPolicy(true);
    try (TransactionContextImpl context =
        createInlineBeginContext(executorProvider(scheduler, false))) {
      contextReference.set(context);
      assertTrue(context.getTransactionSelector().hasBegin());
      ApiFuture<Long> queuedUpdate = context.executeUpdateAsync(Statement.of("U2"));

      context.onTransactionMetadata(
          Transaction.newBuilder().setId(ByteString.copyFromUtf8("tx-reenter")).build(),
          /* shouldIncludeId= */ true);
      assertEquals(Long.valueOf(2L), queuedUpdate.get(1, TimeUnit.SECONDS));
      assertEquals(Arrays.asList("U2:1", "U3:2"), dispatched);
    } finally {
      scheduler.shutdownNow();
    }
  }

  @Test(timeout = 10_000L)
  @SuppressWarnings("unchecked")
  public void testPendingAsyncDmlQueueConcurrentEnqueueDrainAndCancel() throws Exception {
    List<Long> dispatchedSeqnos = Collections.synchronizedList(new ArrayList<>());
    when(rpc.executeQueryAsync(any(ExecuteSqlRequest.class), anyMap(), anyBoolean()))
        .thenAnswer(
            invocation -> {
              ExecuteSqlRequest request = invocation.getArgument(0, ExecuteSqlRequest.class);
              dispatchedSeqnos.add(request.getSeqno());
              return ApiFutures.immediateFuture(updateResult(1L));
            });
    ScheduledThreadPoolExecutor autoCloseScheduler = new ScheduledThreadPoolExecutor(1);
    autoCloseScheduler.setRemoveOnCancelPolicy(true);
    int preQueuedCount = 8;
    int concurrentEnqueueCount = 8;
    int cancelCount = 4;
    int totalThreads = concurrentEnqueueCount + cancelCount + 1;
    ExecutorService workerPool = Executors.newFixedThreadPool(totalThreads);
    CyclicBarrier startBarrier = new CyclicBarrier(totalThreads);
    try (TransactionContextImpl context =
        createInlineBeginContext(executorProvider(autoCloseScheduler, true))) {
      assertTrue(context.getTransactionSelector().hasBegin());
      List<ApiFuture<Long>> allFutures = Collections.synchronizedList(new ArrayList<>());
      List<ApiFuture<Long>> preQueuedFutures = new ArrayList<>();
      for (int index = 0; index < preQueuedCount; index++) {
        ApiFuture<Long> future = context.executeUpdateAsync(Statement.of("PRE-" + index));
        preQueuedFutures.add(future);
        allFutures.add(future);
      }

      List<Future<?>> workerTasks = new ArrayList<>();
      for (int index = 0; index < concurrentEnqueueCount; index++) {
        final int updateIndex = index;
        workerTasks.add(
            workerPool.submit(
                () -> {
                  try {
                    startBarrier.await(5, TimeUnit.SECONDS);
                    allFutures.add(context.executeUpdateAsync(Statement.of("CONC-" + updateIndex)));
                  } catch (Exception exception) {
                    throw new AssertionError(exception);
                  }
                }));
      }
      for (int index = 0; index < cancelCount; index++) {
        final ApiFuture<Long> target = preQueuedFutures.get(index);
        workerTasks.add(
            workerPool.submit(
                () -> {
                  try {
                    startBarrier.await(5, TimeUnit.SECONDS);
                    target.cancel(false);
                  } catch (Exception exception) {
                    throw new AssertionError(exception);
                  }
                }));
      }
      workerTasks.add(
          workerPool.submit(
              () -> {
                try {
                  startBarrier.await(5, TimeUnit.SECONDS);
                  context.onTransactionMetadata(
                      Transaction.newBuilder().setId(ByteString.copyFromUtf8("tx-mt")).build(),
                      /* shouldIncludeId= */ true);
                } catch (Exception exception) {
                  throw new AssertionError(exception);
                }
              }));

      for (Future<?> workerTask : workerTasks) {
        workerTask.get(5, TimeUnit.SECONDS);
      }
      int completedCount = 0;
      for (ApiFuture<Long> future : allFutures) {
        if (!future.isCancelled()) {
          assertEquals(Long.valueOf(1L), future.get(5, TimeUnit.SECONDS));
          completedCount++;
        }
      }
      // An update cancelled right after executeQueryAsync() starts can still be recorded in
      // dispatchedSeqnos before setFuture() finishes, so dispatched count may exceed completed.
      assertTrue(completedCount <= dispatchedSeqnos.size());
      assertTrue(dispatchedSeqnos.size() <= allFutures.size());
      List<Long> sortedSeqnos = new ArrayList<>(dispatchedSeqnos);
      Collections.sort(sortedSeqnos);
      for (int index = 0; index < sortedSeqnos.size(); index++) {
        assertEquals(Long.valueOf(index + 1L), sortedSeqnos.get(index));
      }
      assertTrue(autoCloseScheduler.awaitTermination(5, TimeUnit.SECONDS));
      assertEquals(
          99L, context.commitAsync().get(5, TimeUnit.SECONDS).getCommitTimestamp().getSeconds());
    } finally {
      workerPool.shutdownNow();
      autoCloseScheduler.shutdownNow();
    }
  }

  @Test(timeout = 10_000L)
  @SuppressWarnings("unchecked")
  public void testSyncExecuteUpdateTimesOutWhenActiveAsyncDmlDrainBlocks() throws Exception {
    when(rpc.executeQueryAsync(any(ExecuteSqlRequest.class), anyMap(), anyBoolean()))
        .thenReturn(ApiFutures.immediateFuture(updateResult(2L)));
    CountDownLatch listenerEntered = new CountDownLatch(1);
    CountDownLatch releaseListener = new CountDownLatch(1);
    ScheduledThreadPoolExecutor autoCloseScheduler = new ScheduledThreadPoolExecutor(1);
    autoCloseScheduler.setRemoveOnCancelPolicy(true);
    ExecutorService drainerExecutor = Executors.newSingleThreadExecutor();
    try (TransactionContextImpl context =
        createInlineBeginContext(executorProvider(autoCloseScheduler, true))) {
      assertTrue(context.getTransactionSelector().hasBegin());
      ApiFuture<Long> queuedUpdate = context.executeUpdateAsync(Statement.of("U2"));
      queuedUpdate.addListener(
          () -> {
            listenerEntered.countDown();
            try {
              releaseListener.await(5, TimeUnit.SECONDS);
            } catch (InterruptedException interruptedException) {
              Thread.currentThread().interrupt();
            }
          },
          MoreExecutors.directExecutor());

      Future<?> drainTask =
          drainerExecutor.submit(
              () ->
                  context.onTransactionMetadata(
                      Transaction.newBuilder()
                          .setId(ByteString.copyFromUtf8("tx-drain-timeout"))
                          .build(),
                      /* shouldIncludeId= */ true));
      try {
        assertTrue(listenerEntered.await(5, TimeUnit.SECONDS));
        context.waitForTransactionTimeoutMillis = 1L;
        SpannerException thrown =
            assertThrows(SpannerException.class, () -> context.executeUpdate(Statement.of("U3")));
        assertEquals(ErrorCode.DEADLINE_EXCEEDED, thrown.getErrorCode());
        assertFalse(context.isAborted());
        verify(rpc, never()).executeQuery(any(ExecuteSqlRequest.class), anyMap(), anyBoolean());
      } finally {
        releaseListener.countDown();
      }
      drainTask.get(5, TimeUnit.SECONDS);
      assertEquals(Long.valueOf(2L), queuedUpdate.get(5, TimeUnit.SECONDS));
      assertTrue(autoCloseScheduler.awaitTermination(5, TimeUnit.SECONDS));
    } finally {
      releaseListener.countDown();
      drainerExecutor.shutdownNow();
      autoCloseScheduler.shutdownNow();
    }
  }

  @Test(timeout = 10_000L)
  @SuppressWarnings("unchecked")
  public void testPendingAsyncDmlQueueEnqueueRacingDrainCompletionNeverDropsUpdates()
      throws Exception {
    when(rpc.executeQueryAsync(any(ExecuteSqlRequest.class), anyMap(), anyBoolean()))
        .thenReturn(ApiFutures.immediateFuture(updateResult(1L)));
    ScheduledThreadPoolExecutor scheduler = new ScheduledThreadPoolExecutor(1);
    scheduler.setRemoveOnCancelPolicy(true);
    ExecutorService workerPool = Executors.newFixedThreadPool(2);
    int iterations = 500;
    int concurrentUpdatesPerIteration = 10;
    try {
      for (int iteration = 0; iteration < iterations; iteration++) {
        CyclicBarrier barrier = new CyclicBarrier(2);
        List<ApiFuture<Long>> allFutures = new ArrayList<>(concurrentUpdatesPerIteration + 1);
        ByteString transactionId = ByteString.copyFromUtf8("tx-race-" + iteration);
        try (TransactionContextImpl context =
            createInlineBeginContext(executorProvider(scheduler, false))) {
          assertTrue(context.getTransactionSelector().hasBegin());
          allFutures.add(context.executeUpdateAsync(Statement.of("U0")));
          Future<List<ApiFuture<Long>>> enqueueTask =
              workerPool.submit(
                  () -> {
                    barrier.await(5, TimeUnit.SECONDS);
                    List<ApiFuture<Long>> futures = new ArrayList<>(concurrentUpdatesPerIteration);
                    for (int index = 0; index < concurrentUpdatesPerIteration; index++) {
                      futures.add(context.executeUpdateAsync(Statement.of("U" + (index + 1))));
                    }
                    return futures;
                  });
          Future<?> resolveTask =
              workerPool.submit(
                  () -> {
                    try {
                      barrier.await(5, TimeUnit.SECONDS);
                    } catch (Exception exception) {
                      throw new AssertionError(exception);
                    }
                    context.onTransactionMetadata(
                        Transaction.newBuilder().setId(transactionId).build(),
                        /* shouldIncludeId= */ true);
                  });
          allFutures.addAll(enqueueTask.get(5, TimeUnit.SECONDS));
          resolveTask.get(5, TimeUnit.SECONDS);
          for (ApiFuture<Long> future : allFutures) {
            assertEquals(Long.valueOf(1L), future.get(5, TimeUnit.SECONDS));
          }
          assertEquals(
              99L,
              context.commitAsync().get(5, TimeUnit.SECONDS).getCommitTimestamp().getSeconds());
        }
      }
    } finally {
      workerPool.shutdownNow();
      scheduler.shutdownNow();
    }
  }

  @Test(timeout = 10_000L)
  @SuppressWarnings("unchecked")
  public void testCommitAsyncCancelledWhileWaitingForAsyncOpsDoesNotSendCommitRpc() {
    try (TransactionContextImpl context = createContext()) {
      context.increaseAsyncOperations();
      ApiFuture<CommitResponse> commitFuture = context.commitAsync();
      assertTrue(commitFuture.cancel(true));

      context.decreaseAsyncOperations();
      verify(rpc, never()).commitAsync(any(CommitRequest.class), anyMap(), anyBoolean());
    }
  }

  @Test(timeout = 10_000L)
  @SuppressWarnings("unchecked")
  public void testCommitAsyncCancelledBeforePrecommitTokenRetryDoesNotSendSecondCommitRpc() {
    when(session.getIsMultiplexed()).thenReturn(true);
    SettableApiFuture<com.google.spanner.v1.CommitResponse> firstRpcFuture =
        SettableApiFuture.create();
    when(rpc.commitAsync(any(CommitRequest.class), anyMap(), eq(true))).thenReturn(firstRpcFuture);
    try (TransactionContextImpl context = createContext()) {
      ApiFuture<CommitResponse> commitFuture = context.commitAsync();
      verify(rpc, times(1)).commitAsync(any(CommitRequest.class), anyMap(), eq(true));
      assertTrue(commitFuture.cancel(true));

      firstRpcFuture.set(
          com.google.spanner.v1.CommitResponse.newBuilder()
              .setPrecommitToken(
                  MultiplexedSessionPrecommitToken.newBuilder()
                      .setSeqNum(2)
                      .setPrecommitToken(ByteString.copyFromUtf8("retry-token"))
                      .build())
              .build());
      verify(rpc, times(1)).commitAsync(any(CommitRequest.class), anyMap(), eq(true));
    }
  }

  @Test(timeout = 10_000L)
  @SuppressWarnings("unchecked")
  public void testCommitAsyncWhenTransactionIdResolvesDuringScheduleAndShutdownThrowsStillCommits()
      throws Exception {
    ScheduledExecutorService scheduler = mock(ScheduledExecutorService.class);
    AtomicReference<TransactionContextImpl> contextReference = new AtomicReference<>();
    when(scheduler.schedule(any(Runnable.class), any(Long.class), any(TimeUnit.class)))
        .thenAnswer(
            invocation -> {
              contextReference
                  .get()
                  .onTransactionMetadata(
                      Transaction.newBuilder().setId(ByteString.copyFromUtf8("tx-sched")).build(),
                      /* shouldIncludeId= */ true);
              return mock(ScheduledFuture.class);
            });
    doThrow(new RuntimeException("shutdown failed")).when(scheduler).shutdown();
    try (TransactionContextImpl context =
        createInlineBeginContext(executorProvider(scheduler, true))) {
      contextReference.set(context);
      assertTrue(context.getTransactionSelector().hasBegin());
      ApiFuture<CommitResponse> commitFuture = context.commitAsync();
      assertEquals(99L, commitFuture.get(5, TimeUnit.SECONDS).getCommitTimestamp().getSeconds());
      verify(scheduler, times(1)).shutdown();
      verify(rpc, times(1)).commitAsync(any(CommitRequest.class), anyMap(), eq(true));
    }
  }

  @Test(timeout = 10_000L)
  @SuppressWarnings("unchecked")
  public void testCommitAsyncWhenScheduleThrowsAndShutdownThrowsPreservesOriginalFailure() {
    ScheduledExecutorService scheduler = mock(ScheduledExecutorService.class);
    when(scheduler.schedule(any(Runnable.class), any(Long.class), any(TimeUnit.class)))
        .thenThrow(new IllegalStateException("schedule failed"));
    doThrow(new RuntimeException("shutdown failed")).when(scheduler).shutdown();
    try (TransactionContextImpl context =
        createInlineBeginContext(executorProvider(scheduler, true))) {
      assertTrue(context.getTransactionSelector().hasBegin());
      ApiFuture<CommitResponse> commitFuture = context.commitAsync();
      ExecutionException executionException =
          assertThrows(ExecutionException.class, () -> commitFuture.get(5, TimeUnit.SECONDS));
      assertTrue(executionException.getCause() instanceof SpannerException);
      assertTrue(executionException.getCause().getMessage().contains("schedule failed"));
      verify(scheduler, times(1)).shutdown();
      verify(rpc, never()).commitAsync(any(CommitRequest.class), anyMap(), anyBoolean());
    }
  }
}

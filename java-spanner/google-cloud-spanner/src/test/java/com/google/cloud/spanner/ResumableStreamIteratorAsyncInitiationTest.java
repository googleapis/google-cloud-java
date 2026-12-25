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
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.google.api.core.ApiFuture;
import com.google.api.core.ApiFutures;
import com.google.api.core.SettableApiFuture;
import com.google.api.gax.retrying.RetrySettings;
import com.google.cloud.spanner.AbstractResultSet.CloseableIterator;
import com.google.cloud.spanner.AsyncResultSet.StreamMessageListener;
import com.google.cloud.spanner.XGoogSpannerRequestId.NoopRequestIdCreator;
import com.google.cloud.spanner.spi.v1.SpannerRpc;
import com.google.protobuf.ByteString;
import com.google.spanner.v1.PartialResultSet;
import com.google.spanner.v1.TransactionOptions;
import com.google.spanner.v1.TransactionSelector;
import io.grpc.Context;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;
import java.util.function.Supplier;
import org.jspecify.annotations.Nullable;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.JUnit4;
import org.mockito.Mockito;

/** Unit tests for non-blocking async stream initiation in {@link ResumableStreamIterator}. */
@RunWith(JUnit4.class)
public class ResumableStreamIteratorAsyncInitiationTest {

  @FunctionalInterface
  private interface StreamStarter {
    CloseableIterator<PartialResultSet> start(
        @Nullable StreamMessageListener streamMessageListener);
  }

  private static TraceWrapper createMockTracer(ISpan span) {
    TraceWrapper tracer = mock(TraceWrapper.class);
    when(tracer.spanBuilderWithExplicitParent(Mockito.any(), Mockito.any(), Mockito.any()))
        .thenReturn(span);
    when(tracer.withSpan(span)).thenReturn(() -> {});
    when(tracer.getCurrentSpan()).thenReturn(span);
    return tracer;
  }

  private static ResumableStreamIterator createIterator(
      ISpan span,
      Supplier<@Nullable ApiFuture<@Nullable TransactionSelector>> selectorSupplier,
      Consumer<@Nullable TransactionSelector> selectorConsumer,
      StreamStarter streamStarter) {
    return new ResumableStreamIterator(
        10,
        "query",
        span,
        createMockTracer(span),
        RetrySettings.newBuilder().build(),
        Collections.emptySet(),
        NoopRequestIdCreator.INSTANCE) {
      @Override
      @Nullable ApiFuture<@Nullable TransactionSelector> resolveTransactionSelectorAsync(
          ScheduledExecutorService ignored) {
        return selectorSupplier.get();
      }

      @Override
      void applyResolvedTransactionSelector(@Nullable TransactionSelector selector) {
        selectorConsumer.accept(selector);
      }

      @Override
      CloseableIterator<PartialResultSet> startStream(
          @Nullable ByteString resumeToken,
          @Nullable StreamMessageListener streamMessageListener,
          XGoogSpannerRequestId requestId) {
        return streamStarter.start(streamMessageListener);
      }
    };
  }

  private static ResumableStreamIterator createIterator(
      ISpan span,
      Supplier<@Nullable ApiFuture<@Nullable TransactionSelector>> selectorSupplier,
      StreamStarter streamStarter) {
    return createIterator(span, selectorSupplier, selector -> {}, streamStarter);
  }

  private static void awaitThreadWaiting(Thread thread) {
    long deadlineNanos = System.nanoTime() + TimeUnit.SECONDS.toNanos(5);
    while (thread.getState() != Thread.State.WAITING) {
      if (System.nanoTime() > deadlineNanos) {
        fail("Timed out waiting for thread to enter WAITING state; current=" + thread.getState());
      }
      Thread.yield();
    }
  }

  @Test(timeout = 10_000L)
  public void testInitiateStreamingAsyncSuspendsUntilSelectorResolvesAndStartsOnScheduler()
      throws Exception {
    ISpan span = mock(ISpan.class);
    SpannerRpc.StreamingCall streamingCall = mock(SpannerRpc.StreamingCall.class);
    SettableApiFuture<TransactionSelector> pendingSelectorFuture = SettableApiFuture.create();
    AtomicInteger startStreamCalls = new AtomicInteger();
    AtomicReference<TransactionSelector> appliedSelector = new AtomicReference<>();
    AtomicReference<Thread> applyThread = new AtomicReference<>();
    AtomicReference<Thread> startStreamThread = new AtomicReference<>();
    AtomicReference<Thread> schedulerThread = new AtomicReference<>();

    ScheduledThreadPoolExecutor scheduler = new ScheduledThreadPoolExecutor(1);
    try {
      scheduler.submit(() -> schedulerThread.set(Thread.currentThread())).get(5, TimeUnit.SECONDS);
      ResumableStreamIterator iterator =
          createIterator(
              span,
              () -> pendingSelectorFuture,
              selector -> {
                applyThread.set(Thread.currentThread());
                appliedSelector.set(selector);
              },
              streamMessageListener -> {
                startStreamThread.set(Thread.currentThread());
                startStreamCalls.incrementAndGet();
                GrpcStreamIterator stream = new GrpcStreamIterator(false, 4, false);
                if (streamMessageListener != null) {
                  stream.registerListener(streamMessageListener);
                }
                stream.setCall(streamingCall);
                return stream;
              });
      try {
        ApiFuture<Boolean> initiationFuture =
            iterator.initiateStreamingAsync((chunk, full) -> {}, scheduler);
        assertFalse(initiationFuture.isDone());
        assertEquals(0, startStreamCalls.get());
        assertFalse(iterator.isDataAvailable());

        TransactionSelector expectedSelector =
            TransactionSelector.newBuilder().setId(ByteString.copyFromUtf8("tx-async-1")).build();
        pendingSelectorFuture.set(expectedSelector);

        assertTrue(initiationFuture.get(5, TimeUnit.SECONDS));
        assertEquals(1, startStreamCalls.get());
        assertEquals(expectedSelector, appliedSelector.get());
        assertSame(schedulerThread.get(), applyThread.get());
        assertSame(schedulerThread.get(), startStreamThread.get());
        verify(streamingCall).request(4);
      } finally {
        iterator.close("done");
      }
    } finally {
      scheduler.shutdownNow();
    }
  }

  @Test(timeout = 10_000L)
  public void testInitiateStreamingAsyncCloseWhileSuspendedCancelsSelectorAndCompletesFalse()
      throws Exception {
    ISpan span = mock(ISpan.class);
    SettableApiFuture<TransactionSelector> pendingSelectorFuture = SettableApiFuture.create();
    AtomicInteger startStreamCalls = new AtomicInteger();
    ScheduledExecutorService scheduler = mock(ScheduledExecutorService.class);
    ResumableStreamIterator iterator =
        createIterator(
            span,
            () -> pendingSelectorFuture,
            ignored -> {
              startStreamCalls.incrementAndGet();
              throw new AssertionError("startStream must not be invoked after close");
            });

    ApiFuture<Boolean> initiationFuture =
        iterator.initiateStreamingAsync((chunk, full) -> {}, scheduler);
    assertFalse(initiationFuture.isDone());

    iterator.close("cancelled while waiting for transaction id");

    assertTrue(pendingSelectorFuture.isCancelled());
    assertTrue(initiationFuture.isDone());
    assertFalse(initiationFuture.get(1, TimeUnit.SECONDS));
    assertEquals(0, startStreamCalls.get());
    verify(span).end();
    verifyNoInteractions(scheduler);
  }

  @Test(timeout = 10_000L)
  public void testInitiateStreamingAsyncCloseCompletesFutureWhenSpanEndThrows() throws Exception {
    ISpan span = mock(ISpan.class);
    RuntimeException spanFailure = new IllegalStateException("span end failed");
    doThrow(spanFailure).when(span).end();
    SettableApiFuture<TransactionSelector> pendingSelectorFuture = SettableApiFuture.create();
    ScheduledExecutorService scheduler = mock(ScheduledExecutorService.class);
    ResumableStreamIterator iterator =
        createIterator(
            span,
            () -> pendingSelectorFuture,
            ignored -> {
              throw new AssertionError("startStream must not be invoked after close");
            });

    ApiFuture<Boolean> initiationFuture =
        iterator.initiateStreamingAsync((chunk, full) -> {}, scheduler);
    IllegalStateException thrown =
        assertThrows(IllegalStateException.class, () -> iterator.close("closing"));

    assertSame(spanFailure, thrown);
    assertTrue(pendingSelectorFuture.isCancelled());
    assertTrue(initiationFuture.isDone());
    assertFalse(initiationFuture.get(1, TimeUnit.SECONDS));
    verifyNoInteractions(scheduler);
  }

  @Test(timeout = 10_000L)
  public void testInitiateStreamingAsyncSelectorFailureRecordsStartFailureWithoutStartingStream() {
    ISpan span = mock(ISpan.class);
    SettableApiFuture<TransactionSelector> pendingSelectorFuture = SettableApiFuture.create();
    AtomicInteger startStreamCalls = new AtomicInteger();
    ScheduledThreadPoolExecutor scheduler = new ScheduledThreadPoolExecutor(1);
    try {
      ResumableStreamIterator iterator =
          createIterator(
              span,
              () -> pendingSelectorFuture,
              ignored -> {
                startStreamCalls.incrementAndGet();
                throw new AssertionError("startStream must not be invoked on selector failure");
              });

      ApiFuture<Boolean> initiationFuture =
          iterator.initiateStreamingAsync((chunk, full) -> {}, scheduler);
      SpannerException expectedAborted =
          SpannerExceptionFactory.newSpannerException(ErrorCode.ABORTED, "claimant aborted");
      pendingSelectorFuture.setException(expectedAborted);

      ExecutionException executionException =
          assertThrows(ExecutionException.class, () -> initiationFuture.get(5, TimeUnit.SECONDS));
      assertSame(expectedAborted, executionException.getCause());
      assertEquals(0, startStreamCalls.get());
      assertTrue(iterator.isDataAvailable());
      SpannerException hasNextException = assertThrows(SpannerException.class, iterator::hasNext);
      assertSame(expectedAborted, hasNextException);
      assertEquals(0, startStreamCalls.get());
      verify(span).end();
    } finally {
      scheduler.shutdownNow();
    }
  }

  @Test(timeout = 10_000L)
  public void testInitiateStreamingAsyncStartStreamFailureAfterResumeFailsInitiationAndEndsSpan() {
    ISpan span = mock(ISpan.class);
    SettableApiFuture<TransactionSelector> pendingSelectorFuture = SettableApiFuture.create();
    SpannerException expectedFailure =
        SpannerExceptionFactory.newSpannerException(ErrorCode.INTERNAL, "startStream failed");
    ScheduledThreadPoolExecutor scheduler = new ScheduledThreadPoolExecutor(1);
    try {
      ResumableStreamIterator iterator =
          createIterator(
              span,
              () -> pendingSelectorFuture,
              ignored -> {
                throw expectedFailure;
              });

      ApiFuture<Boolean> initiationFuture =
          iterator.initiateStreamingAsync((chunk, full) -> {}, scheduler);
      pendingSelectorFuture.set(
          TransactionSelector.newBuilder()
              .setId(ByteString.copyFromUtf8("tx-start-failure"))
              .build());

      ExecutionException executionException =
          assertThrows(ExecutionException.class, () -> initiationFuture.get(5, TimeUnit.SECONDS));
      assertSame(expectedFailure, executionException.getCause());
      assertSame(expectedFailure, assertThrows(SpannerException.class, iterator::hasNext));
      verify(span).end();
    } finally {
      scheduler.shutdownNow();
    }
  }

  @Test(timeout = 10_000L)
  public void testInitiateStreamingAsyncFinishAsyncStartCompletesFutureWhenSpanEndThrows() {
    ISpan span = mock(ISpan.class);
    RuntimeException spanFailure = new IllegalStateException("span end failed");
    doThrow(spanFailure).when(span).end();
    SettableApiFuture<TransactionSelector> pendingSelectorFuture = SettableApiFuture.create();
    ScheduledThreadPoolExecutor scheduler = new ScheduledThreadPoolExecutor(1);
    try {
      ResumableStreamIterator iterator =
          createIterator(
              span,
              () -> pendingSelectorFuture,
              ignored -> {
                throw new AssertionError("startStream must not be invoked on selector failure");
              });

      ApiFuture<Boolean> initiationFuture =
          iterator.initiateStreamingAsync((chunk, full) -> {}, scheduler);
      pendingSelectorFuture.setException(
          SpannerExceptionFactory.newSpannerException(ErrorCode.ABORTED, "claimant aborted"));

      ExecutionException executionException =
          assertThrows(ExecutionException.class, () -> initiationFuture.get(5, TimeUnit.SECONDS));
      assertSame(spanFailure, executionException.getCause());
      verify(span).end();
    } finally {
      scheduler.shutdownNow();
    }
  }

  @Test(timeout = 10_000L)
  public void testInitiateStreamingAsyncShutdownSchedulerFailsInitiationImmediately() {
    ISpan span = mock(ISpan.class);
    SettableApiFuture<TransactionSelector> pendingSelectorFuture = SettableApiFuture.create();
    ScheduledThreadPoolExecutor scheduler = new ScheduledThreadPoolExecutor(1);
    try {
      ResumableStreamIterator iterator =
          createIterator(
              span,
              () -> pendingSelectorFuture,
              ignored -> {
                throw new AssertionError("startStream must not run on shutdown scheduler");
              });

      ApiFuture<Boolean> initiationFuture =
          iterator.initiateStreamingAsync((chunk, full) -> {}, scheduler);
      scheduler.shutdownNow();

      pendingSelectorFuture.set(
          TransactionSelector.newBuilder().setId(ByteString.copyFromUtf8("tx-shutdown")).build());

      assertTrue(initiationFuture.isDone());
      ExecutionException executionException =
          assertThrows(ExecutionException.class, () -> initiationFuture.get(1, TimeUnit.SECONDS));
      assertTrue(executionException.getCause() instanceof SpannerException);
      assertTrue(executionException.getCause().getCause() instanceof RejectedExecutionException);
      verify(span).end();
    } finally {
      scheduler.shutdownNow();
    }
  }

  @Test(timeout = 10_000L)
  public void testInitiateStreamingAsyncFailAsyncStartCompletesFutureWhenSpanEndThrows() {
    ISpan span = mock(ISpan.class);
    doThrow(new IllegalStateException("span end failed")).when(span).end();
    SettableApiFuture<TransactionSelector> pendingSelectorFuture = SettableApiFuture.create();
    ScheduledExecutorService rejectingScheduler = mock(ScheduledExecutorService.class);
    doThrow(new RejectedExecutionException("shutdown"))
        .when(rejectingScheduler)
        .execute(Mockito.any(Runnable.class));
    ResumableStreamIterator iterator =
        createIterator(
            span,
            () -> pendingSelectorFuture,
            ignored -> {
              throw new AssertionError("startStream must not run when scheduler rejects task");
            });

    ApiFuture<Boolean> initiationFuture =
        iterator.initiateStreamingAsync((chunk, full) -> {}, rejectingScheduler);
    pendingSelectorFuture.set(
        TransactionSelector.newBuilder().setId(ByteString.copyFromUtf8("tx-rejected")).build());

    assertTrue(initiationFuture.isDone());
    ExecutionException executionException =
        assertThrows(ExecutionException.class, () -> initiationFuture.get(1, TimeUnit.SECONDS));
    assertTrue(executionException.getCause() instanceof SpannerException);
    assertTrue(executionException.getCause().getCause() instanceof RejectedExecutionException);
    verify(span).end();
  }

  @Test(timeout = 10_000L)
  public void testInitiateStreamingAsyncAlreadyDoneSelectorStartsSynchronously() throws Exception {
    ISpan span = mock(ISpan.class);
    SpannerRpc.StreamingCall streamingCall = mock(SpannerRpc.StreamingCall.class);
    TransactionSelector expectedSelector =
        TransactionSelector.newBuilder().setId(ByteString.copyFromUtf8("tx-immediate")).build();
    AtomicReference<Thread> startStreamThread = new AtomicReference<>();
    ScheduledExecutorService scheduler = mock(ScheduledExecutorService.class);
    ResumableStreamIterator iterator =
        createIterator(
            span,
            () -> ApiFutures.immediateFuture(expectedSelector),
            ignored -> {
              startStreamThread.set(Thread.currentThread());
              GrpcStreamIterator stream = new GrpcStreamIterator(false, 4, false);
              stream.setCall(streamingCall);
              return stream;
            });
    try {
      ApiFuture<Boolean> initiationFuture =
          iterator.initiateStreamingAsync((chunk, full) -> {}, scheduler);
      assertTrue(initiationFuture.isDone());
      assertTrue(initiationFuture.get(1, TimeUnit.SECONDS));
      assertSame(Thread.currentThread(), startStreamThread.get());
      verifyNoInteractions(scheduler);
    } finally {
      iterator.close("done");
    }
  }

  @Test(timeout = 10_000L)
  public void testInitiateStreamingAsyncCloseRacingBeforePendingRegistrationCancelsSelector()
      throws Exception {
    ISpan span = mock(ISpan.class);
    SettableApiFuture<TransactionSelector> pendingSelectorFuture = SettableApiFuture.create();
    AtomicReference<ResumableStreamIterator> iteratorReference = new AtomicReference<>();
    ScheduledExecutorService scheduler = mock(ScheduledExecutorService.class);
    ResumableStreamIterator iterator =
        createIterator(
            span,
            () -> {
              iteratorReference.get().close("closed during selector resolution");
              return pendingSelectorFuture;
            },
            ignored -> {
              throw new AssertionError("startStream must not run when closed concurrently");
            });
    iteratorReference.set(iterator);

    ApiFuture<Boolean> initiationFuture =
        iterator.initiateStreamingAsync((chunk, full) -> {}, scheduler);
    assertTrue(initiationFuture.isDone());
    assertFalse(initiationFuture.get(1, TimeUnit.SECONDS));
    assertTrue(pendingSelectorFuture.isCancelled());
    verifyNoInteractions(scheduler);
  }

  @Test(timeout = 10_000L)
  public void testInitiateStreamingAsyncConcurrentCallerWhileSuspendedReceivesPendingFuture()
      throws Exception {
    ISpan span = mock(ISpan.class);
    SettableApiFuture<TransactionSelector> pendingSelectorFuture = SettableApiFuture.create();
    CountDownLatch resolveEnteredLatch = new CountDownLatch(1);
    CountDownLatch releaseResolveLatch = new CountDownLatch(1);
    CountDownLatch secondCallerEnteredLatch = new CountDownLatch(1);
    AtomicReference<Thread> secondCallerThread = new AtomicReference<>();
    ScheduledThreadPoolExecutor scheduler = new ScheduledThreadPoolExecutor(1);
    ExecutorService callerPool = Executors.newFixedThreadPool(2);
    try {
      ResumableStreamIterator iterator =
          createIterator(
              span,
              () -> {
                resolveEnteredLatch.countDown();
                try {
                  assertTrue(releaseResolveLatch.await(5, TimeUnit.SECONDS));
                } catch (InterruptedException interruptedException) {
                  Thread.currentThread().interrupt();
                  throw new AssertionError(interruptedException);
                }
                return pendingSelectorFuture;
              },
              ignored -> {
                GrpcStreamIterator stream = new GrpcStreamIterator(false, 4, false);
                stream.setCall(mock(SpannerRpc.StreamingCall.class));
                return stream;
              });
      try {
        Future<ApiFuture<Boolean>> firstCall =
            callerPool.submit(
                () -> iterator.initiateStreamingAsync((chunk, full) -> {}, scheduler));
        assertTrue(resolveEnteredLatch.await(5, TimeUnit.SECONDS));

        Future<ApiFuture<Boolean>> secondCall =
            callerPool.submit(
                () -> {
                  secondCallerThread.set(Thread.currentThread());
                  secondCallerEnteredLatch.countDown();
                  return iterator.initiateStreamingAsync((chunk, full) -> {}, scheduler);
                });
        assertTrue(secondCallerEnteredLatch.await(5, TimeUnit.SECONDS));
        awaitThreadWaiting(secondCallerThread.get());

        releaseResolveLatch.countDown();

        // Both callers must return the same pending initiation future immediately without waiting
        // for pendingSelectorFuture to resolve.
        ApiFuture<Boolean> firstInitiationFuture = firstCall.get(5, TimeUnit.SECONDS);
        ApiFuture<Boolean> secondInitiationFuture = secondCall.get(5, TimeUnit.SECONDS);
        assertSame(firstInitiationFuture, secondInitiationFuture);
        assertFalse(firstInitiationFuture.isDone());

        pendingSelectorFuture.set(
            TransactionSelector.newBuilder()
                .setId(ByteString.copyFromUtf8("tx-concurrent"))
                .build());
        assertTrue(firstInitiationFuture.get(5, TimeUnit.SECONDS));
      } finally {
        releaseResolveLatch.countDown();
        iterator.close("done");
      }
    } finally {
      callerPool.shutdownNow();
      scheduler.shutdownNow();
    }
  }

  @Test(timeout = 10_000L)
  public void testInitiateStreamingAsyncAlreadyDoneFailedSelectorFailsAndRecordsStartFailure() {
    ISpan span = mock(ISpan.class);
    SpannerException expectedFailure =
        SpannerExceptionFactory.newSpannerException(ErrorCode.ABORTED, "already aborted");
    AtomicInteger startStreamCalls = new AtomicInteger();
    ScheduledExecutorService scheduler = mock(ScheduledExecutorService.class);
    ResumableStreamIterator iterator =
        createIterator(
            span,
            () -> ApiFutures.immediateFailedFuture(expectedFailure),
            ignored -> {
              startStreamCalls.incrementAndGet();
              throw new AssertionError("startStream must not run on already-failed selector");
            });

    ApiFuture<Boolean> initiationFuture =
        iterator.initiateStreamingAsync((chunk, full) -> {}, scheduler);
    assertTrue(initiationFuture.isDone());
    ExecutionException executionException =
        assertThrows(ExecutionException.class, () -> initiationFuture.get(1, TimeUnit.SECONDS));
    assertSame(expectedFailure, executionException.getCause());
    assertEquals(0, startStreamCalls.get());
    assertTrue(iterator.isDataAvailable());
    assertSame(expectedFailure, assertThrows(SpannerException.class, iterator::hasNext));
    verify(span).end();
    verifyNoInteractions(scheduler);
  }

  @Test(timeout = 10_000L)
  public void
      testInitiateStreamingAsyncCloseAfterSelectorResolvesBeforeSchedulerRunsSkipsStartStream()
          throws Exception {
    ISpan span = mock(ISpan.class);
    SettableApiFuture<TransactionSelector> pendingSelectorFuture = SettableApiFuture.create();
    AtomicInteger startStreamCalls = new AtomicInteger();
    List<Runnable> queuedTasks = new ArrayList<>();
    ScheduledExecutorService queuedScheduler = mock(ScheduledExecutorService.class);
    doAnswer(
            invocation -> {
              queuedTasks.add(invocation.getArgument(0));
              return null;
            })
        .when(queuedScheduler)
        .execute(Mockito.any(Runnable.class));

    ResumableStreamIterator iterator =
        createIterator(
            span,
            () -> pendingSelectorFuture,
            ignored -> {
              startStreamCalls.incrementAndGet();
              throw new AssertionError("startStream must not run after close");
            });

    ApiFuture<Boolean> initiationFuture =
        iterator.initiateStreamingAsync((chunk, full) -> {}, queuedScheduler);
    pendingSelectorFuture.set(
        TransactionSelector.newBuilder().setId(ByteString.copyFromUtf8("tx-queued")).build());
    assertEquals(1, queuedTasks.size());

    // Close before the queued finishAsyncStart task executes.
    iterator.close("closed before resume");
    assertTrue(initiationFuture.isDone());
    assertFalse(initiationFuture.get(1, TimeUnit.SECONDS));

    // Running the stale queued task must be a safe no-op and must not call startStream.
    queuedTasks.get(0).run();
    assertEquals(0, startStreamCalls.get());
  }

  @Test(timeout = 10_000L)
  public void testInitiateStreamingAsyncDoneClaimantClosedBeforeSetStreamInvokesStartStream()
      throws Exception {
    ISpan span = mock(ISpan.class);
    TransactionSelector beginSelector =
        TransactionSelector.newBuilder()
            .setBegin(
                TransactionOptions.newBuilder()
                    .setReadWrite(TransactionOptions.ReadWrite.getDefaultInstance()))
            .build();
    AtomicReference<ResumableStreamIterator> iteratorReference = new AtomicReference<>();
    AtomicBoolean closedBeforeStreamStartedCalled = new AtomicBoolean();
    ScheduledExecutorService scheduler = mock(ScheduledExecutorService.class);
    ResumableStreamIterator iterator =
        createIterator(
            span,
            () -> {
              iteratorReference.get().close("closed right after claiming inline begin");
              return ApiFutures.immediateFuture(beginSelector);
            },
            ignored -> {
              GrpcStreamIterator stream = new GrpcStreamIterator(false, 4, false, true);
              if (!iteratorReference.get().setStream(stream)) {
                closedBeforeStreamStartedCalled.set(true);
              }
              return stream;
            });
    iteratorReference.set(iterator);

    ApiFuture<Boolean> initiationFuture =
        iterator.initiateStreamingAsync((chunk, full) -> {}, scheduler);
    assertTrue(initiationFuture.isDone());
    assertTrue(initiationFuture.get(1, TimeUnit.SECONDS));
    assertTrue(closedBeforeStreamStartedCalled.get());
    verifyNoInteractions(scheduler);
  }

  @Test(timeout = 10_000L)
  public void testInitiateStreamingAsyncWhenAlreadyClosedReturnsFalseWithoutResolvingSelector()
      throws Exception {
    ISpan span = mock(ISpan.class);
    AtomicInteger resolveCalls = new AtomicInteger();
    ScheduledExecutorService scheduler = mock(ScheduledExecutorService.class);
    ResumableStreamIterator iterator =
        createIterator(
            span,
            () -> {
              resolveCalls.incrementAndGet();
              return null;
            },
            ignored -> {
              throw new AssertionError("startStream must not run when already closed");
            });

    iterator.close("already closed");
    ApiFuture<Boolean> initiationFuture =
        iterator.initiateStreamingAsync((chunk, full) -> {}, scheduler);
    assertTrue(initiationFuture.isDone());
    assertFalse(initiationFuture.get(1, TimeUnit.SECONDS));
    assertEquals(0, resolveCalls.get());
    verifyNoInteractions(scheduler);
  }

  @Test(timeout = 10_000L)
  public void testInitiateStreamingAsyncRestoresCallerGrpcContextOnResume() throws Exception {
    Context.Key<String> contextKey = Context.key("test-async-initiation-resume-key");
    Context siblingContext = Context.ROOT.withValue(contextKey, "sibling");
    Context claimantContext = Context.ROOT.withValue(contextKey, "claimant");
    ISpan span = mock(ISpan.class);
    SettableApiFuture<TransactionSelector> pendingSelectorFuture = SettableApiFuture.create();
    AtomicReference<String> submitContextValue = new AtomicReference<>();
    AtomicReference<String> startStreamContextValue = new AtomicReference<>();
    AtomicReference<ApiFuture<Boolean>> initiationFutureReference = new AtomicReference<>();

    ScheduledThreadPoolExecutor backingScheduler = new ScheduledThreadPoolExecutor(1);
    ScheduledExecutorService observingScheduler = mock(ScheduledExecutorService.class);
    doAnswer(
            invocation -> {
              submitContextValue.set(contextKey.get());
              backingScheduler.execute(invocation.getArgument(0));
              return null;
            })
        .when(observingScheduler)
        .execute(Mockito.any(Runnable.class));
    try {
      ResumableStreamIterator iterator =
          createIterator(
              span,
              () -> pendingSelectorFuture,
              ignored -> {
                startStreamContextValue.set(contextKey.get());
                GrpcStreamIterator stream = new GrpcStreamIterator(false, 4, false);
                stream.setCall(mock(SpannerRpc.StreamingCall.class));
                return stream;
              });
      try {
        siblingContext.run(
            () ->
                initiationFutureReference.set(
                    iterator.initiateStreamingAsync((chunk, full) -> {}, observingScheduler)));
        claimantContext.run(
            () -> {
              pendingSelectorFuture.set(
                  TransactionSelector.newBuilder()
                      .setId(ByteString.copyFromUtf8("tx-context"))
                      .build());
              assertEquals("claimant", contextKey.get());
            });

        assertTrue(initiationFutureReference.get().get(5, TimeUnit.SECONDS));
        assertEquals("sibling", submitContextValue.get());
        assertEquals("sibling", startStreamContextValue.get());
      } finally {
        iterator.close("done");
      }
    } finally {
      backingScheduler.shutdownNow();
    }
  }

  @Test(timeout = 10_000L)
  public void testInitiateStreamingAsyncRestoresCallerGrpcContextWhenSchedulerRejects() {
    Context.Key<String> contextKey = Context.key("test-async-initiation-reject-key");
    Context siblingContext = Context.ROOT.withValue(contextKey, "sibling");
    Context claimantContext = Context.ROOT.withValue(contextKey, "claimant");
    ISpan span = mock(ISpan.class);
    AtomicReference<String> spanEndContextValue = new AtomicReference<>();
    doAnswer(
            invocation -> {
              spanEndContextValue.set(contextKey.get());
              return null;
            })
        .when(span)
        .end();
    SettableApiFuture<TransactionSelector> pendingSelectorFuture = SettableApiFuture.create();
    AtomicReference<String> submitContextValue = new AtomicReference<>();
    AtomicReference<ApiFuture<Boolean>> initiationFutureReference = new AtomicReference<>();
    ScheduledExecutorService rejectingScheduler = mock(ScheduledExecutorService.class);
    doAnswer(
            invocation -> {
              submitContextValue.set(contextKey.get());
              throw new RejectedExecutionException("shutdown");
            })
        .when(rejectingScheduler)
        .execute(Mockito.any(Runnable.class));

    ResumableStreamIterator iterator =
        createIterator(
            span,
            () -> pendingSelectorFuture,
            ignored -> {
              throw new AssertionError("startStream must not run when scheduler rejects task");
            });
    siblingContext.run(
        () ->
            initiationFutureReference.set(
                iterator.initiateStreamingAsync((chunk, full) -> {}, rejectingScheduler)));
    claimantContext.run(
        () -> {
          pendingSelectorFuture.set(
              TransactionSelector.newBuilder()
                  .setId(ByteString.copyFromUtf8("tx-context-rejected"))
                  .build());
          assertEquals("claimant", contextKey.get());
        });

    assertThrows(
        ExecutionException.class, () -> initiationFutureReference.get().get(1, TimeUnit.SECONDS));
    assertEquals("sibling", submitContextValue.get());
    assertEquals("sibling", spanEndContextValue.get());
  }
}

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

import static com.google.common.base.Preconditions.checkNotNull;
import static com.google.common.base.Preconditions.checkState;

import com.google.api.core.ApiFuture;
import com.google.api.core.ApiFutureToListenableFuture;
import com.google.api.core.ListenableFutureToApiFuture;
import com.google.cloud.spanner.TransactionRunnerImpl.TransactionContextImpl;
import com.google.common.util.concurrent.MoreExecutors;
import com.google.common.util.concurrent.SettableFuture;
import com.google.protobuf.ByteString;
import com.google.spanner.v1.TransactionSelector;
import io.grpc.Context;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.function.Function;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.annotation.concurrent.GuardedBy;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

/**
 * FIFO queue of async DML operations waiting on an inlined {@code BeginTransaction} ID (or waiting
 * behind an active drain) so updates are dispatched strictly in submission order without blocking
 * the caller or the async executor pool.
 *
 * <p>The queue is installed under {@link TransactionContextImpl#lock} before any scheduler is
 * acquired; {@link #start()} then arms a single shared timeout wait outside the lock via {@link
 * AbstractReadContext#awaitTransactionIdAsync}. Once the transaction ID settles (or times out),
 * queued entries drain inline on a direct listener (or on a synchronous caller waiting ahead of
 * dispatch) with each entry's original {@link Context} restored, avoiding a scheduler-pool hop for
 * non-blocking RPC dispatch.
 */
@NullMarked
final class PendingAsyncDmlQueue {
  private static final Logger logger = Logger.getLogger(PendingAsyncDmlQueue.class.getName());

  private final TransactionContextImpl context;
  private final Object lock;
  private final ApiFuture<ByteString> transactionIdFuture;

  @GuardedBy("lock")
  private final ArrayDeque<Entry<?>> entries = new ArrayDeque<>();

  @GuardedBy("lock")
  @Nullable
  private ScheduledExecutorLease schedulerLease;

  @GuardedBy("lock")
  @Nullable
  private ApiFuture<ByteString> transactionIdWaitFuture;

  @GuardedBy("lock")
  private boolean draining;

  @GuardedBy("lock")
  @Nullable
  private Thread drainingThread;

  @GuardedBy("lock")
  private boolean closed;

  PendingAsyncDmlQueue(TransactionContextImpl context, ApiFuture<ByteString> transactionIdFuture) {
    this.context = context;
    this.lock = context.lock;
    this.transactionIdFuture = transactionIdFuture;
  }

  private static final class Entry<R> {
    // Expose a SettableFuture via ListenableFutureToApiFuture instead of subclassing
    // AbstractApiFuture: ApiFutures combinators unwrap AbstractApiFuture subclasses to their inner
    // future and would bypass a custom cancel() override.
    final SettableFuture<R> resultFuture = SettableFuture.create();
    final ISpan operationSpan;
    final Context callerContext;
    final Function<TransactionSelector, ApiFuture<R>> operationStarter;
    // Guarded by the enclosing queue's lock while active is true; flipped to false when removed
    // from entries so concurrent cancel() and drain() calls cannot clean up the same entry twice.
    boolean active = true;

    Entry(
        ISpan operationSpan,
        Context callerContext,
        Function<TransactionSelector, ApiFuture<R>> operationStarter) {
      this.operationSpan = operationSpan;
      this.callerContext = callerContext;
      this.operationStarter = operationStarter;
    }
  }

  @GuardedBy("lock")
  <R> ApiFuture<R> enqueueLocked(
      ISpan operationSpan, Function<TransactionSelector, ApiFuture<R>> operationStarter) {
    checkState(!closed, "Pending async DML queue is already closed");
    // Register the update before returning so commitAsync() waits for suspended siblings too.
    context.increaseAsyncOperations();
    Entry<R> entry = new Entry<>(operationSpan, Context.current(), operationStarter);
    entry.resultFuture.addListener(
        () -> {
          if (entry.resultFuture.isCancelled()) {
            cancel(entry);
          }
        },
        MoreExecutors.directExecutor());
    entries.addLast(entry);
    return new ListenableFutureToApiFuture<>(entry.resultFuture);
  }

  /**
   * Arms the shared timeout wait and direct completion listener outside {@link
   * TransactionContextImpl#lock}. If the transaction ID already settled, drains inline without
   * touching the executor provider. If acquiring or arming the scheduler throws, detaches the queue
   * and fails all queued entries.
   */
  void start() {
    boolean shouldDrainNow;
    synchronized (lock) {
      if (closed || draining || entries.isEmpty()) {
        return;
      }
      shouldDrainNow = context.transactionId != null || transactionIdFuture.isDone();
    }
    if (shouldDrainNow) {
      drain(/* resolvedTransactionId= */ null, /* completedWaitFuture= */ null);
      return;
    }

    ScheduledExecutorLease lease = null;
    ApiFuture<ByteString> waitFuture;
    try {
      lease = ScheduledExecutorLease.acquire(context.executorProvider);
      waitFuture = context.awaitPendingDmlTransactionIdAsync(transactionIdFuture, lease.scheduler);
    } catch (Throwable throwable) {
      failStart(throwable, lease);
      return;
    }

    boolean installed = false;
    shouldDrainNow = false;
    synchronized (lock) {
      if (!closed
          && !draining
          && !entries.isEmpty()
          && context.transactionId == null
          && !transactionIdFuture.isDone()
          && !waitFuture.isDone()) {
        this.schedulerLease = lease;
        this.transactionIdWaitFuture = waitFuture;
        installed = true;
      } else {
        shouldDrainNow = !closed && !draining && !entries.isEmpty();
      }
    }
    if (!installed) {
      try {
        if (shouldDrainNow) {
          drain(/* resolvedTransactionId= */ null, waitFuture);
        }
      } finally {
        rethrowIfPresent(releaseResources(waitFuture, lease, /* pendingError= */ null));
      }
      return;
    }
    ApiFuture<ByteString> activeWaitFuture = waitFuture;
    activeWaitFuture.addListener(
        () -> drain(/* resolvedTransactionId= */ null, activeWaitFuture),
        MoreExecutors.directExecutor());
  }

  /**
   * Ensures all queued async DML operations are dispatched before a synchronous statement obtains
   * its sequence number and sends its RPC. Helps drain inline if no drain is active, or waits up to
   * the transaction wait timeout for an active drain on another thread to finish.
   */
  void drainBeforeSyncOperation(ByteString resolvedTransactionId) {
    drain(checkNotNull(resolvedTransactionId), /* completedWaitFuture= */ null);
    synchronized (lock) {
      if (!draining || drainingThread == Thread.currentThread()) {
        return;
      }
      long deadlineNanos =
          System.nanoTime()
              + TimeUnit.MILLISECONDS.toNanos(
                  Math.max(0L, context.waitForTransactionTimeoutMillis));
      while (draining) {
        long remainingNanos = deadlineNanos - System.nanoTime();
        if (remainingNanos <= 0L) {
          throw SpannerExceptionFactory.propagateTimeout(
              new TimeoutException(
                  "Timed out waiting for pending async DML statements to be dispatched"));
        }
        try {
          // remainingNanos > 0 guarantees we never call wait(0, 0) (which waits indefinitely).
          lock.wait(remainingNanos / 1_000_000L, (int) (remainingNanos % 1_000_000L));
        } catch (InterruptedException interruptedException) {
          throw SpannerExceptionFactory.propagateInterrupt(interruptedException);
        }
      }
    }
  }

  void cancelAll() {
    List<Entry<?>> toCancel;
    ScheduledExecutorLease leaseToRelease = null;
    ApiFuture<ByteString> waitFutureToCancel = null;
    synchronized (lock) {
      if (entries.isEmpty()) {
        return;
      }
      toCancel = drainEntriesLocked();
      if (!draining) {
        leaseToRelease = takeLeaseLocked();
        waitFutureToCancel = takeWaitFutureLocked();
        detachLocked();
      }
    }
    discardEntries(toCancel, /* failure= */ null, leaseToRelease, waitFutureToCancel);
  }

  private void cancel(Entry<?> entry) {
    ScheduledExecutorLease leaseToRelease = null;
    ApiFuture<ByteString> waitFutureToCancel = null;
    synchronized (lock) {
      if (!removeLocked(entry)) {
        return;
      }
      if (entries.isEmpty() && !draining) {
        leaseToRelease = takeLeaseLocked();
        waitFutureToCancel = takeWaitFutureLocked();
        detachLocked();
      }
    }
    discardEntries(
        Collections.singletonList(entry), /* failure= */ null, leaseToRelease, waitFutureToCancel);
  }

  private void failStart(Throwable throwable, @Nullable ScheduledExecutorLease lease) {
    List<Entry<?>> toFail;
    synchronized (lock) {
      if (closed || draining) {
        toFail = Collections.emptyList();
      } else {
        toFail = drainEntriesLocked();
        detachLocked();
      }
    }
    discardEntries(
        toFail, TransactionRunnerImpl.toAsyncFailure(throwable), lease, /* waitFuture= */ null);
    if (throwable instanceof Error) {
      throw (Error) throwable;
    }
  }

  private void drain(
      @Nullable ByteString resolvedTransactionId,
      @Nullable ApiFuture<ByteString> completedWaitFuture) {
    ByteString transactionIdToUse;
    ApiFuture<ByteString> futureToRead;
    synchronized (lock) {
      if (closed || draining || entries.isEmpty()) {
        return;
      }
      if (completedWaitFuture != null && completedWaitFuture.isDone()) {
        transactionIdToUse = null;
        futureToRead = completedWaitFuture;
      } else if (resolvedTransactionId != null) {
        transactionIdToUse = resolvedTransactionId;
        futureToRead = null;
      } else if (transactionIdWaitFuture != null && transactionIdWaitFuture.isDone()) {
        transactionIdToUse = null;
        futureToRead = transactionIdWaitFuture;
      } else if (context.transactionId != null) {
        transactionIdToUse = context.transactionId;
        futureToRead = null;
      } else if (transactionIdFuture.isDone()) {
        transactionIdToUse = null;
        futureToRead = transactionIdFuture;
      } else {
        return;
      }
      draining = true;
      drainingThread = Thread.currentThread();
    }
    boolean translateRawFailure = futureToRead == transactionIdFuture;
    ScheduledExecutorLease leaseToRelease = null;
    ApiFuture<ByteString> waitFutureToCancel = null;
    Error pendingError = null;
    boolean detached = false;
    Throwable abortFailure = null;
    try {
      while (true) {
        Entry<?> next;
        synchronized (lock) {
          next = entries.pollFirst();
          if (next == null) {
            // Check empty and detach in the same critical section so a concurrent enqueue cannot
            // land in entries right before detachLocked() clears pendingDmlQueue.
            leaseToRelease = takeLeaseLocked();
            waitFutureToCancel = takeWaitFutureLocked();
            finishDrainLocked();
            detached = true;
            break;
          }
          next.active = false;
        }
        pendingError =
            runLogged(
                () ->
                    next.callerContext.run(
                        () ->
                            runEntry(next, transactionIdToUse, futureToRead, translateRawFailure)),
                "Unexpected error while draining pending async DML",
                pendingError);
      }
    } catch (Throwable throwable) {
      abortFailure = throwable;
      throw throwable;
    } finally {
      if (!detached) {
        abortDrain(abortFailure, pendingError);
      }
    }
    rethrowIfPresent(releaseResources(waitFutureToCancel, leaseToRelease, pendingError));
  }

  private void abortDrain(@Nullable Throwable abortFailure, @Nullable Error pendingError) {
    List<Entry<?>> remainingEntries;
    ScheduledExecutorLease leaseToRelease;
    ApiFuture<ByteString> waitFutureToCancel;
    synchronized (lock) {
      remainingEntries = drainEntriesLocked();
      leaseToRelease = takeLeaseLocked();
      waitFutureToCancel = takeWaitFutureLocked();
      finishDrainLocked();
    }
    Throwable failure =
        abortFailure != null ? TransactionRunnerImpl.toAsyncFailure(abortFailure) : null;
    Error cleanupError =
        runLogged(
            () -> discardEntries(remainingEntries, failure, leaseToRelease, waitFutureToCancel),
            "Unexpected error while cleaning up aborted async DML drain",
            pendingError);
    if (cleanupError != null) {
      if (abortFailure == null) {
        throw cleanupError;
      }
      if (cleanupError != abortFailure) {
        abortFailure.addSuppressed(cleanupError);
      }
    }
  }

  private <R> void runEntry(
      Entry<R> entry,
      @Nullable ByteString resolvedTransactionId,
      @Nullable ApiFuture<ByteString> futureToRead,
      boolean translateRawFailure) {
    ByteString transactionIdToUse = resolvedTransactionId;
    if (transactionIdToUse == null) {
      try {
        transactionIdToUse =
            TransactionRunnerImpl.unwrapCompletedTransactionId(
                checkNotNull(futureToRead),
                translateRawFailure
                    ? context::translateTransactionIdFailure
                    : SpannerExceptionFactory::asSpannerException);
      } catch (Throwable throwable) {
        completeEntry(entry, TransactionRunnerImpl.toAsyncFailure(throwable));
        return;
      }
    }
    ApiFuture<R> operationFuture = null;
    boolean cancelledBeforeStart = false;
    Error scopeCloseError = null;
    try (IScope ignore = context.tracer.withSpan(entry.operationSpan)) {
      if (entry.resultFuture.isCancelled()) {
        cancelledBeforeStart = true;
      } else {
        operationFuture =
            checkNotNull(
                entry.operationStarter.apply(
                    AbstractReadContext.transactionSelectorForId(transactionIdToUse)));
      }
    } catch (Throwable throwable) {
      if (operationFuture == null && !cancelledBeforeStart) {
        completeEntry(entry, TransactionRunnerImpl.toAsyncFailure(throwable));
        return;
      }
      // operationStarter already started the RPC (or entry was cancelled before starting), so
      // IScope.close() threw. Still finalize outside the scope so runningAsyncOperations is
      // decremented once and any caller receives the RPC outcome.
      if (throwable instanceof Error) {
        scopeCloseError = (Error) throwable;
      } else {
        logger.log(
            Level.WARNING, "Failed to close tracing scope after starting async DML", throwable);
      }
    }
    if (cancelledBeforeStart) {
      context.finishAsyncDmlOperation(entry.operationSpan, /* failure= */ null);
    } else {
      try {
        context.attachAsyncDmlCompletionListener(operationFuture, entry.operationSpan);
      } finally {
        entry.resultFuture.setFuture(new ApiFutureToListenableFuture<>(operationFuture));
      }
    }
    if (scopeCloseError != null) {
      throw scopeCloseError;
    }
  }

  private void completeEntry(Entry<?> entry, @Nullable Throwable failure) {
    try {
      context.finishAsyncDmlOperation(entry.operationSpan, failure);
    } finally {
      if (failure != null) {
        entry.resultFuture.setException(failure);
      } else {
        entry.resultFuture.cancel(false);
      }
    }
  }

  private void discardEntries(
      List<Entry<?>> toDiscard,
      @Nullable Throwable failure,
      @Nullable ScheduledExecutorLease leaseToRelease,
      @Nullable ApiFuture<?> waitFutureToCancel) {
    Error pendingError = null;
    for (Entry<?> entry : toDiscard) {
      pendingError =
          runLogged(
              () -> entry.callerContext.run(() -> completeEntry(entry, failure)),
              "Unexpected error while discarding pending async DML",
              pendingError);
    }
    rethrowIfPresent(releaseResources(waitFutureToCancel, leaseToRelease, pendingError));
  }

  private static @Nullable Error releaseResources(
      @Nullable ApiFuture<?> waitFutureToCancel,
      @Nullable ScheduledExecutorLease leaseToRelease,
      @Nullable Error pendingError) {
    Error error = pendingError;
    if (waitFutureToCancel != null) {
      error =
          runLogged(
              () -> waitFutureToCancel.cancel(false),
              "Unexpected error while cancelling DML wait future",
              error);
    }
    if (leaseToRelease != null) {
      try {
        leaseToRelease.release(error);
      } catch (Error releaseError) {
        error = releaseError;
      }
    }
    return error;
  }

  private static @Nullable Error runLogged(
      Runnable action, String message, @Nullable Error pendingError) {
    try {
      action.run();
    } catch (Throwable unexpected) {
      logger.log(Level.WARNING, message, unexpected);
      if (unexpected instanceof Error) {
        if (pendingError == null) {
          return (Error) unexpected;
        }
        if (unexpected != pendingError) {
          pendingError.addSuppressed(unexpected);
        }
      }
    }
    return pendingError;
  }

  private static void rethrowIfPresent(@Nullable Error error) {
    if (error != null) {
      throw error;
    }
  }

  @GuardedBy("lock")
  @Nullable
  private ScheduledExecutorLease takeLeaseLocked() {
    ScheduledExecutorLease lease = schedulerLease;
    schedulerLease = null;
    return lease;
  }

  @GuardedBy("lock")
  @Nullable
  private ApiFuture<ByteString> takeWaitFutureLocked() {
    ApiFuture<ByteString> waitFuture = transactionIdWaitFuture;
    transactionIdWaitFuture = null;
    return waitFuture;
  }

  @GuardedBy("lock")
  private boolean removeLocked(Entry<?> entry) {
    if (!entry.active) {
      return false;
    }
    entry.active = false;
    entries.remove(entry);
    return true;
  }

  @GuardedBy("lock")
  private List<Entry<?>> drainEntriesLocked() {
    if (entries.isEmpty()) {
      return Collections.emptyList();
    }
    List<Entry<?>> drained = new ArrayList<>(entries);
    entries.clear();
    for (Entry<?> entry : drained) {
      entry.active = false;
    }
    return drained;
  }

  @GuardedBy("lock")
  private void finishDrainLocked() {
    draining = false;
    drainingThread = null;
    detachLocked();
    lock.notifyAll();
  }

  @GuardedBy("lock")
  private void detachLocked() {
    closed = true;
    context.clearPendingDmlQueueLocked(this);
  }
}

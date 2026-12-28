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

import static com.google.cloud.spanner.SpannerExceptionFactory.newSpannerBatchUpdateException;
import static com.google.cloud.spanner.SpannerExceptionFactory.newSpannerException;
import static com.google.cloud.spanner.SpannerImpl.BATCH_UPDATE;
import static com.google.cloud.spanner.SpannerImpl.UPDATE;
import static com.google.common.base.Preconditions.checkNotNull;
import static com.google.common.base.Preconditions.checkState;

import com.google.api.core.ApiFuture;
import com.google.api.core.ApiFutures;
import com.google.api.core.SettableApiFuture;
import com.google.cloud.Timestamp;
import com.google.cloud.spanner.Options.QueryOption;
import com.google.cloud.spanner.Options.ReadOption;
import com.google.cloud.spanner.Options.TransactionOption;
import com.google.cloud.spanner.Options.UpdateOption;
import com.google.cloud.spanner.SessionImpl.SessionTransaction;
import com.google.cloud.spanner.spi.v1.SpannerRpc;
import com.google.cloud.spanner.spi.v1.SpannerRpc.Option;
import com.google.common.annotations.VisibleForTesting;
import com.google.common.base.Preconditions;
import com.google.common.collect.ImmutableMap;
import com.google.common.util.concurrent.MoreExecutors;
import com.google.common.util.concurrent.Uninterruptibles;
import com.google.protobuf.ByteString;
import com.google.protobuf.Empty;
import com.google.rpc.Code;
import com.google.spanner.v1.CommitRequest;
import com.google.spanner.v1.ExecuteBatchDmlRequest;
import com.google.spanner.v1.ExecuteBatchDmlResponse;
import com.google.spanner.v1.ExecuteSqlRequest;
import com.google.spanner.v1.ExecuteSqlRequest.QueryMode;
import com.google.spanner.v1.MultiplexedSessionPrecommitToken;
import com.google.spanner.v1.RequestOptions;
import com.google.spanner.v1.ResultSet;
import com.google.spanner.v1.ResultSetMetadata;
import com.google.spanner.v1.ResultSetStats;
import com.google.spanner.v1.RollbackRequest;
import com.google.spanner.v1.Transaction;
import com.google.spanner.v1.TransactionOptions;
import com.google.spanner.v1.TransactionOptions.IsolationLevel;
import com.google.spanner.v1.TransactionOptions.ReadWrite.ReadLockMode;
import com.google.spanner.v1.TransactionSelector;
import io.grpc.Context;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.concurrent.Callable;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executor;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.annotation.concurrent.GuardedBy;
import org.jspecify.annotations.Nullable;

/** Default implementation of {@link TransactionRunner}. */
class TransactionRunnerImpl implements SessionTransaction, TransactionRunner {
  private static final Logger txnLogger = Logger.getLogger(TransactionRunner.class.getName());

  /**
   * (Part of) the error message that is returned by Cloud Spanner if a transaction is cancelled
   * because it was invalidated by a later transaction in the same session.
   */
  private static final String TRANSACTION_CANCELLED_MESSAGE = "invalidated by a later transaction";

  private static final String TRANSACTION_ALREADY_COMMITTED_MESSAGE =
      "Transaction has already committed";

  private static final String DML_INVALID_EXCLUDE_CHANGE_STREAMS_OPTION_MESSAGE =
      "Options.excludeTxnFromChangeStreams() cannot be specified for individual DML requests. "
          + "This option should be set at the transaction level.";

  private static final String DML_CANCELLED_BEFORE_ID_RETURNED_MESSAGE =
      "DML statement was cancelled before a transaction id was returned";

  static Throwable toAsyncFailure(Throwable throwable) {
    Throwable cause =
        throwable instanceof ExecutionException && throwable.getCause() != null
            ? throwable.getCause()
            : throwable;
    return cause instanceof Error ? cause : SpannerExceptionFactory.asSpannerException(cause);
  }

  static ByteString unwrapCompletedTransactionId(
      ApiFuture<ByteString> completedFuture,
      Function<Throwable, SpannerException> errorTranslator) {
    try {
      return Uninterruptibles.getUninterruptibly(completedFuture);
    } catch (ExecutionException executionException) {
      Throwable cause =
          executionException.getCause() != null
              ? executionException.getCause()
              : executionException;
      throw errorTranslator.apply(cause);
    } catch (CancellationException cancellationException) {
      throw errorTranslator.apply(cancellationException);
    }
  }

  private static void endSpan(ISpan operationSpan, @Nullable Throwable failure) {
    try {
      if (failure != null) {
        operationSpan.setStatus(failure);
      }
    } finally {
      operationSpan.end();
    }
  }

  @VisibleForTesting
  static class TransactionContextImpl extends AbstractReadContext implements TransactionContext {

    static class Builder extends AbstractReadContext.Builder<Builder, TransactionContextImpl> {

      private Clock clock = new Clock();
      private ByteString transactionId;
      // This field is set only when the transaction is created during a retry and uses a
      // multiplexed session.
      private ByteString previousTransactionId;
      private Options options;
      private boolean trackTransactionStarter;

      private Builder() {}

      Builder setClock(Clock clock) {
        this.clock = Preconditions.checkNotNull(clock);
        return self();
      }

      Builder setTransactionId(ByteString transactionId) {
        this.transactionId = transactionId;
        return self();
      }

      Builder setOptions(Options options) {
        this.options = Preconditions.checkNotNull(options);
        return self();
      }

      Builder setTrackTransactionStarter(boolean trackTransactionStarter) {
        this.trackTransactionStarter = trackTransactionStarter;
        return self();
      }

      Builder setPreviousTransactionId(ByteString previousTransactionId) {
        this.previousTransactionId = previousTransactionId;
        return self();
      }

      @Override
      TransactionContextImpl build() {
        Preconditions.checkState(this.options != null, "Options must be set");
        return new TransactionContextImpl(this);
      }
    }

    static Builder newBuilder() {
      return new Builder();
    }

    /**
     * {@link AsyncResultSet} implementation that keeps track of the async operations that are still
     * running for this {@link TransactionContext} and that should finish before the {@link
     * TransactionContext} can commit and release its session back into the pool.
     */
    private class TransactionContextAsyncResultSetImpl extends ForwardingAsyncResultSet
        implements ListenableAsyncResultSet {

      private TransactionContextAsyncResultSetImpl(ListenableAsyncResultSet delegate) {
        super(delegate);
      }

      @Override
      public ApiFuture<Void> setCallback(Executor exec, ReadyCallback cb) {
        Runnable listener = TransactionContextImpl.this::decreaseAsyncOperations;
        try {
          increaseAsyncOperations();
          addListener(listener);
          return super.setCallback(exec, cb);
        } catch (Throwable t) {
          removeListener(listener);
          decreaseAsyncOperations();
          throw t;
        }
      }

      @Override
      public void addListener(Runnable listener) {
        ((ListenableAsyncResultSet) getDelegate()).addListener(listener);
      }

      @Override
      public void removeListener(Runnable listener) {
        ((ListenableAsyncResultSet) getDelegate()).removeListener(listener);
      }
    }

    private final Object committingLock = new Object();

    @GuardedBy("committingLock")
    private volatile boolean committing;

    private final Object precommitTokenLock = new Object();

    @GuardedBy("precommitTokenLock")
    private MultiplexedSessionPrecommitToken latestPrecommitToken;

    @GuardedBy("lock")
    private volatile SettableApiFuture<Void> finishedAsyncOperations = SettableApiFuture.create();

    @GuardedBy("lock")
    private volatile int runningAsyncOperations;

    private final Queue<Mutation> mutations = new ConcurrentLinkedQueue<>();

    @GuardedBy("lock")
    private boolean aborted;

    private final Options options;
    private volatile String cachedTransactionTag;

    /** Default to -1 to indicate not available. */
    @GuardedBy("lock")
    private long retryDelayInMillis = -1L;

    /**
     * transactionIdFuture will return the transaction id returned by the first statement in the
     * transaction if the BeginTransaction option is included with the first statement of the
     * transaction.
     */
    @VisibleForTesting volatile SettableApiFuture<ByteString> transactionIdFuture = null;

    /**
     * Tracks whether {@link #transactionIdFuture} has been claimed for completion so that
     * concurrent success and failure paths cannot both complete it after releasing {@link #lock}.
     */
    @GuardedBy("lock")
    private boolean transactionIdFutureResolved;

    @Nullable private volatile PendingAsyncDmlQueue pendingDmlQueue;

    @VisibleForTesting
    volatile long waitForTransactionTimeoutMillis = DEFAULT_WAIT_FOR_TRANSACTION_TIMEOUT_MILLIS;

    private final boolean trackTransactionStarter;
    private volatile Exception transactionStarter;

    volatile ByteString transactionId;

    final ByteString previousTransactionId;

    private CommitResponse commitResponse;
    private final Clock clock;

    /**
     * Whether requests in this transaction must be routed to the leader. This is resolved when the
     * transaction attempt is created. It can only change to true, and only for the first request: a
     * transaction that only buffers mutations, or whose first statement is also its last, gains
     * nothing from the nearest region and is started on the leader. All later requests of the
     * attempt, including the commit, then use the same routing. A retry creates a new {@link
     * TransactionContextImpl} and resolves the routing again.
     */
    private volatile boolean routeToLeader;

    private final Map<SpannerRpc.Option, ?> channelHint;

    private TransactionContextImpl(Builder builder) {
      super(builder);
      this.transactionId = builder.transactionId;
      this.trackTransactionStarter = builder.trackTransactionStarter;
      this.options = builder.options;
      this.finishedAsyncOperations.set(null);
      this.clock = builder.clock;
      this.channelHint =
          getChannelHintOptions(
              session.getOptions(),
              ThreadLocalRandom.current().nextLong(Long.MAX_VALUE),
              session.getSpanner().getOptions().isGrpcGcpExtensionEnabled());
      this.previousTransactionId = builder.previousTransactionId;
      // Local Read-Your-Writes is opt-in, and is only supported for multiplexed sessions.
      this.routeToLeader =
          !(session.getSpanner().getOptions().isLocalReadYourWritesEnabled()
              && session.getIsMultiplexed()
              && canUseLocalReadYourWrites(resolveEffectiveReadLockMode()));
    }

    /**
     * Resolves the effective read lock mode of this transaction. The effective isolation level and
     * read lock mode are resolved with the following precedence:
     *
     * <ol>
     *   <li>The options that were passed in for this transaction.
     *   <li>The default transaction options of {@link SpannerOptions}.
     *   <li>The database options that were read from {@code information_schema.database_options}.
     *   <li>The Spanner defaults: {@code SERIALIZABLE} and {@code PESSIMISTIC}, or {@code
     *       OPTIMISTIC} for {@code REPEATABLE_READ}.
     * </ol>
     *
     * <p>The database options are read in the background after the session has been created. The
     * transaction falls back to the Spanner defaults as long as they are not yet available.
     */
    @VisibleForTesting
    ReadLockMode resolveEffectiveReadLockMode() {
      IsolationLevel isolationLevel = this.options.isolationLevel();
      ReadLockMode readLockMode = this.options.readLockMode();

      TransactionOptions defaultTransactionOptions =
          session.getSpanner().getOptions().getDefaultTransactionOptions();
      if (defaultTransactionOptions != null) {
        if (isUnspecified(isolationLevel)) {
          isolationLevel = defaultTransactionOptions.getIsolationLevel();
        }
        if (isUnspecified(readLockMode) && defaultTransactionOptions.hasReadWrite()) {
          readLockMode = defaultTransactionOptions.getReadWrite().getReadLockMode();
        }
      }

      DatabaseMetadata databaseMetadata =
          session.getSessionReference() == null
              ? null
              : session.getSessionReference().getDatabaseMetadata();
      if (databaseMetadata != null) {
        if (isUnspecified(isolationLevel)) {
          isolationLevel = databaseMetadata.getDefaultIsolationLevel();
        }
        if (isUnspecified(readLockMode)) {
          readLockMode = databaseMetadata.getDefaultReadLockMode();
        }
      }

      if (isUnspecified(readLockMode)) {
        // Spanner uses optimistic locking for REPEATABLE_READ and pessimistic locking for all other
        // isolation levels (including unknown ones) if no read lock mode has been set.
        readLockMode =
            isolationLevel == IsolationLevel.REPEATABLE_READ
                ? ReadLockMode.OPTIMISTIC
                : ReadLockMode.PESSIMISTIC;
      }
      return readLockMode;
    }

    private static boolean isUnspecified(@Nullable IsolationLevel isolationLevel) {
      return isolationLevel == null || isolationLevel == IsolationLevel.ISOLATION_LEVEL_UNSPECIFIED;
    }

    private static boolean isUnspecified(@Nullable ReadLockMode readLockMode) {
      return readLockMode == null || readLockMode == ReadLockMode.READ_LOCK_MODE_UNSPECIFIED;
    }

    /**
     * Local Read-Your-Writes allows the requests of an optimistic read/write transaction to be sent
     * to the nearest region instead of the leader region. Only transactions with an effective read
     * lock mode of {@link ReadLockMode#OPTIMISTIC} can use it; unknown read lock modes are routed
     * to the leader.
     */
    private static boolean canUseLocalReadYourWrites(ReadLockMode effectiveReadLockMode) {
      return effectiveReadLockMode == ReadLockMode.OPTIMISTIC;
    }

    @Override
    protected boolean isReadOnly() {
      return false;
    }

    @Override
    protected boolean isRouteToLeader() {
      return routeToLeader;
    }

    /**
     * A statement that both begins the transaction and is marked as its last statement is the only
     * statement of the transaction, so it is sent to the leader.
     */
    private void routeToLeaderIfOnlyStatement(boolean beginsTransaction, boolean last) {
      if (beginsTransaction && last) {
        routeToLeader = true;
      }
    }

    @Override
    void onBeforeStreamStart(boolean withBeginTransaction, boolean lastStatement) {
      routeToLeaderIfOnlyStatement(withBeginTransaction, lastStatement);
    }

    void increaseAsyncOperations() {
      synchronized (lock) {
        if (runningAsyncOperations == 0) {
          finishedAsyncOperations = SettableApiFuture.create();
        }
        runningAsyncOperations++;
      }
    }

    void decreaseAsyncOperations() {
      SettableApiFuture<Void> futureToComplete = null;
      synchronized (lock) {
        runningAsyncOperations--;
        if (runningAsyncOperations == 0) {
          futureToComplete = finishedAsyncOperations;
        }
      }
      if (futureToComplete != null) {
        futureToComplete.set(null);
      }
    }

    ByteString getPreviousTransactionId() {
      return this.previousTransactionId;
    }

    @Override
    public void close() {
      // Only mark the context as closed, but do not end the tracer span, as that is done by the
      // commit and rollback methods.
      synchronized (lock) {
        isClosed = true;
      }
    }

    void ensureTxn() {
      try {
        ensureTxnAsync().get();
      } catch (ExecutionException e) {
        throw SpannerExceptionFactory.asSpannerException(e.getCause() == null ? e : e.getCause());
      } catch (InterruptedException e) {
        throw SpannerExceptionFactory.propagateInterrupt(e);
      }
    }

    ApiFuture<Void> ensureTxnAsync() {
      final SettableApiFuture<Void> res = SettableApiFuture.create();
      if (transactionId == null || isAborted()) {
        createTxnAsync(res, null);
      } else {
        span.addAnnotation("Transaction Initialized", "Id", transactionId.toStringUtf8());
        txnLogger.log(
            Level.FINER,
            "Using prepared transaction {0}",
            txnLogger.isLoggable(Level.FINER) ? transactionId.asReadOnlyByteBuffer() : null);
        res.set(null);
      }
      return res;
    }

    private void createTxnAsync(
        final SettableApiFuture<Void> res, com.google.spanner.v1.Mutation mutation) {
      span.addAnnotation("Creating Transaction");
      final ApiFuture<Transaction> fut =
          session.beginTransactionAsync(
              options,
              isRouteToLeader(),
              getTransactionChannelHint(),
              getPreviousTransactionId(),
              mutation);
      fut.addListener(
          () -> {
            try {
              Transaction txn = fut.get();
              transactionId = txn.getId();
              span.addAnnotation("Transaction Creation Done", "Id", transactionId.toStringUtf8());
              txnLogger.log(
                  Level.FINER,
                  "Started transaction {0}",
                  txnLogger.isLoggable(Level.FINER) ? transactionId.asReadOnlyByteBuffer() : null);
              if (txn.hasPrecommitToken()) {
                onPrecommitToken(txn.getPrecommitToken());
              }
              res.set(null);
            } catch (ExecutionException e) {
              SpannerException spannerException = SpannerExceptionFactory.asSpannerException(e);
              if (spannerException.getErrorCode() == ErrorCode.ABORTED
                  && session.getIsMultiplexed()
                  && mutation != null) {
                // Begin transaction can return ABORTED errors. This can only happen if it included
                // a mutation key, which again means that this is a mutation-only transaction on a
                // multiplexed session.
                span.addAnnotation(
                    "Transaction Creation Failed with ABORT. Retrying",
                    e.getCause() == null ? e : e.getCause());
                createTxnAsync(res, mutation);
                return;
              }
              span.addAnnotation(
                  "Transaction Creation Failed", e.getCause() == null ? e : e.getCause());
              res.setException(e.getCause() == null ? e : e.getCause());
            } catch (InterruptedException e) {
              res.setException(SpannerExceptionFactory.propagateInterrupt(e));
            }
          },
          MoreExecutors.directExecutor());
    }

    void commit() {
      ApiFuture<CommitResponse> commitFuture = null;
      try {
        // Normally, Gax will take care of any timeouts, but we add a timeout for getting the value
        // from the future here as well to make sure the call always finishes, even if the future
        // never resolves.
        commitFuture = commitAsync();
        commitResponse =
            commitFuture.get(
                rpc.getCommitRetrySettings().getTotalTimeout().getSeconds() + 5, TimeUnit.SECONDS);
      } catch (InterruptedException | TimeoutException e) {
        if (commitFuture != null) {
          commitFuture.cancel(true);
        }
        if (e instanceof InterruptedException) {
          throw SpannerExceptionFactory.propagateInterrupt((InterruptedException) e);
        } else {
          throw SpannerExceptionFactory.propagateTimeout((TimeoutException) e);
        }
      } catch (ExecutionException e) {
        throw SpannerExceptionFactory.asSpannerException(e.getCause() == null ? e : e.getCause());
      }
    }

    ApiFuture<CommitResponse> commitAsync() {
      close();

      List<com.google.spanner.v1.Mutation> mutationsProto = new ArrayList<>();
      com.google.spanner.v1.Mutation randomMutation = null;
      synchronized (committingLock) {
        if (committing) {
          throw new IllegalStateException(TRANSACTION_ALREADY_COMMITTED_MESSAGE);
        }
        committing = true;
        if (!mutations.isEmpty()) {
          randomMutation = Mutation.toProtoAndReturnRandomMutation(mutations, mutationsProto);
        }
      }
      final SettableApiFuture<CommitResponse> res = SettableApiFuture.create();
      final SettableApiFuture<Void> finishOps;
      CommitRequest.Builder builder =
          CommitRequest.newBuilder()
              .setSession(session.getName())
              .setReturnCommitStats(options.withCommitStats());
      if (options.hasPriority() || getTransactionTag() != null) {
        RequestOptions.Builder requestOptionsBuilder = RequestOptions.newBuilder();
        if (options.hasPriority()) {
          requestOptionsBuilder.setPriority(options.priority());
        }
        if (getTransactionTag() != null) {
          requestOptionsBuilder.setTransactionTag(getTransactionTag());
        }
        builder.setRequestOptions(requestOptionsBuilder.build());
      }
      if (options.hasMaxCommitDelay()) {
        builder.setMaxCommitDelay(
            com.google.protobuf.Duration.newBuilder()
                .setSeconds(options.maxCommitDelay().getSeconds())
                .setNanos(options.maxCommitDelay().getNano())
                .build());
      }
      synchronized (lock) {
        if (transactionIdFuture == null && transactionId == null && runningAsyncOperations == 0) {
          finishOps = SettableApiFuture.create();
          // No statement has been executed, so this transaction only has buffered mutations.
          routeToLeader = true;
          createTxnAsync(finishOps, randomMutation);
        } else {
          finishOps = finishedAsyncOperations;
        }
      }
      builder.addAllMutations(mutationsProto);
      Context callerContext = Context.current();
      finishOps.addListener(
          new CommitRunnable(
              res,
              finishOps,
              builder,
              /* retryAttemptDueToCommitProtocolExtension= */ false,
              callerContext),
          MoreExecutors.directExecutor());
      return res;
    }

    private final class CommitRunnable implements Runnable {

      private final SettableApiFuture<CommitResponse> res;
      private final ApiFuture<Void> prev;
      private final CommitRequest.Builder requestBuilder;
      private final boolean retryAttemptDueToCommitProtocolExtension;
      private final Context callerContext;

      CommitRunnable(
          SettableApiFuture<CommitResponse> res,
          ApiFuture<Void> prev,
          CommitRequest.Builder requestBuilder,
          boolean retryAttemptDueToCommitProtocolExtension,
          Context callerContext) {
        this.res = res;
        this.prev = prev;
        this.requestBuilder = requestBuilder;
        this.retryAttemptDueToCommitProtocolExtension = retryAttemptDueToCommitProtocolExtension;
        this.callerContext = callerContext;
      }

      @Override
      public void run() {
        callerContext.run(this::runInCallerContext);
      }

      private void runInCallerContext() {
        if (res.isCancelled()) {
          return;
        }
        ByteString resolvedTransactionId;
        ApiFuture<ByteString> pendingTransactionIdFuture = null;
        try {
          Uninterruptibles.getUninterruptibly(prev);
          synchronized (lock) {
            resolvedTransactionId = transactionId;
            if (resolvedTransactionId == null) {
              pendingTransactionIdFuture = transactionIdFuture;
            }
          }
          if (resolvedTransactionId == null && pendingTransactionIdFuture != null) {
            if (!pendingTransactionIdFuture.isDone()) {
              awaitTransactionIdAndCommit(pendingTransactionIdFuture);
              return;
            }
            resolvedTransactionId =
                unwrapCompletedTransactionId(
                    pendingTransactionIdFuture, SpannerExceptionFactory::asSpannerException);
          }
        } catch (Throwable throwable) {
          failCommit(throwable);
          return;
        }
        sendCommit(resolvedTransactionId);
      }

      private void awaitTransactionIdAndCommit(ApiFuture<ByteString> pendingTransactionIdFuture) {
        if (res.isCancelled()) {
          return;
        }
        ScheduledExecutorLease schedulerLease = ScheduledExecutorLease.acquire(executorProvider);
        ApiFuture<ByteString> transactionIdWaitFuture;
        try {
          transactionIdWaitFuture =
              awaitTransactionIdAsync(
                  pendingTransactionIdFuture,
                  waitForTransactionTimeoutMillis,
                  schedulerLease.scheduler,
                  SpannerExceptionFactory::asSpannerException,
                  SpannerExceptionFactory::propagateTimeout);
        } catch (Throwable throwable) {
          schedulerLease.release(throwable);
          throw throwable;
        }
        if (transactionIdWaitFuture.isDone()) {
          Throwable actionFailure = null;
          try {
            completeFromWaitFuture(transactionIdWaitFuture);
          } catch (Throwable throwable) {
            actionFailure = throwable;
            throw throwable;
          } finally {
            schedulerLease.release(actionFailure);
          }
          return;
        }
        ScheduledExecutorLease activeLease = schedulerLease;
        AtomicBoolean completedOrCancelled = new AtomicBoolean(false);
        res.addListener(
            () -> {
              if (res.isCancelled()) {
                runOnceAndRelease(
                    completedOrCancelled, activeLease, () -> transactionIdWaitFuture.cancel(false));
              }
            },
            MoreExecutors.directExecutor());
        transactionIdWaitFuture.addListener(
            () ->
                runOnceAndRelease(
                    completedOrCancelled,
                    activeLease,
                    () -> callerContext.run(() -> completeFromWaitFuture(transactionIdWaitFuture))),
            MoreExecutors.directExecutor());
      }

      private void completeFromWaitFuture(ApiFuture<ByteString> transactionIdWaitFuture) {
        ByteString resolvedTransactionId;
        try {
          resolvedTransactionId = Uninterruptibles.getUninterruptibly(transactionIdWaitFuture);
        } catch (Throwable throwable) {
          failCommit(throwable);
          return;
        }
        sendCommit(resolvedTransactionId);
      }

      private void runOnceAndRelease(
          AtomicBoolean claimed, ScheduledExecutorLease lease, Runnable action) {
        if (!claimed.compareAndSet(false, true)) {
          return;
        }
        Throwable actionFailure = null;
        try {
          action.run();
        } catch (Throwable throwable) {
          actionFailure = throwable;
          throw throwable;
        } finally {
          lease.release(actionFailure);
        }
      }

      private void failCommit(Throwable throwable) {
        res.setException(toAsyncFailure(throwable));
      }

      private void sendCommit(@Nullable ByteString resolvedTransactionId) {
        if (res.isCancelled()) {
          return;
        }
        try {
          if (resolvedTransactionId == null) {
            requestBuilder.setSingleUseTransaction(
                TransactionOptions.newBuilder()
                    .setReadWrite(TransactionOptions.ReadWrite.getDefaultInstance())
                    .setExcludeTxnFromChangeStreams(
                        options.withExcludeTxnFromChangeStreams() == Boolean.TRUE));
          } else {
            requestBuilder.setTransactionId(resolvedTransactionId);
          }
          RequestOptions requestOptions = options.toRequestOptionsProto(true);
          if (!requestOptions.equals(RequestOptions.getDefaultInstance())) {
            requestBuilder.setRequestOptions(requestOptions);
          }
          if (session.getIsMultiplexed() && getLatestPrecommitToken() != null) {
            // Set the precommit token in the CommitRequest for multiplexed sessions.
            requestBuilder.setPrecommitToken(getLatestPrecommitToken());
          }
          if (retryAttemptDueToCommitProtocolExtension) {
            // When a retry occurs due to the commit protocol extension, clear all mutations because
            // they were already buffered in SpanFE during the previous attempt.
            requestBuilder.clearMutations();
            span.addAnnotation(
                "Retrying commit operation with a new precommit token obtained from the previous"
                    + " CommitResponse");
          }
          final CommitRequest commitRequest = requestBuilder.build();
          span.addAnnotation("Starting Commit");
          final ApiFuture<com.google.spanner.v1.CommitResponse> commitFuture;
          final ISpan opSpan = tracer.spanBuilderWithExplicitParent(SpannerImpl.COMMIT, span);
          try (IScope ignore = tracer.withSpan(opSpan)) {
            // The commit uses the same routing as the other requests of this attempt, so it reaches
            // the server that owns the transaction without a hop through the leader region. A
            // commit that is not part of a transaction has no such server and goes to the leader.
            boolean routeToLeader = commitRequest.hasSingleUseTransaction() || isRouteToLeader();
            commitFuture =
                rpc.commitAsync(commitRequest, getTransactionChannelHint(), routeToLeader);
          }
          session.markUsed(clock.instant());
          commitFuture.addListener(
              () -> {
                try (IScope ignore = tracer.withSpan(opSpan)) {
                  if (!commitFuture.isDone()) {
                    // This should not be possible, considering that we are in a listener for the
                    // future, but we add a result here as well as a safety precaution.
                    res.setException(
                        SpannerExceptionFactory.newSpannerException(
                            ErrorCode.INTERNAL, "commitFuture is not done"));
                    return;
                  }
                  com.google.spanner.v1.CommitResponse proto = commitFuture.get();

                  // If the CommitResponse includes a precommit token, the client will retry the
                  // commit RPC once with the new token and clear any existing mutations.
                  // This case is applicable only when the read-write transaction uses multiplexed
                  // session.
                  if (proto.hasPrecommitToken() && !retryAttemptDueToCommitProtocolExtension) {
                    // track the latest pre commit token
                    onPrecommitToken(proto.getPrecommitToken());
                    span.addAnnotation(
                        "Commit operation will be retried with new precommit token as the"
                            + " CommitResponse includes a MultiplexedSessionRetry field");
                    opSpan.end();

                    // Retry the commit RPC with the latest precommit token from CommitResponse.
                    new CommitRunnable(
                            res,
                            prev,
                            requestBuilder,
                            /* retryAttemptDueToCommitProtocolExtension= */ true,
                            callerContext)
                        .run();

                    // Exit to prevent further processing in this attempt.
                    return;
                  }
                  if (!proto.hasCommitTimestamp()) {
                    if (proto.hasPrecommitToken() && retryAttemptDueToCommitProtocolExtension) {
                      txnLogger.log(
                          Level.FINE,
                          "Missing commitTimestamp, response has precommit token "
                              + "and client has already attempted commit retry");
                      span.addAnnotation(
                          "Missing commitTimestamp, response has precommit token "
                              + "and client has already attempted commit retry");
                    } else if (!proto.hasPrecommitToken()) {
                      txnLogger.log(
                          Level.FINE, "Missing commitTimestamp, response has no precommit token");
                      span.addAnnotation(
                          "Missing commitTimestamp, " + "response has no precommit token");
                    }
                    throw newSpannerException(
                        ErrorCode.INTERNAL,
                        "Missing commitTimestamp:\n"
                            + session.getName()
                            + "\nHas precommit token: "
                            + proto.hasPrecommitToken()
                            + "\nAlready attempted commit retry: "
                            + retryAttemptDueToCommitProtocolExtension);
                  }
                  span.addAnnotation("Commit Done");
                  opSpan.end();
                  res.set(new CommitResponse(proto));
                } catch (Throwable throwable) {
                  SpannerException resultException;
                  try {
                    if (throwable instanceof ExecutionException) {
                      resultException =
                          SpannerExceptionFactory.asSpannerException(
                              throwable.getCause() == null ? throwable : throwable.getCause());
                    } else if (throwable instanceof InterruptedException) {
                      resultException =
                          SpannerExceptionFactory.propagateInterrupt(
                              (InterruptedException) throwable);
                    } else {
                      resultException = SpannerExceptionFactory.asSpannerException(throwable);
                    }
                    span.addAnnotation("Commit Failed", resultException);
                    opSpan.setStatus(resultException);
                    opSpan.end();
                    res.setException(
                        onError(
                            resultException,
                            /* withBeginTransaction= */ false,
                            /* lastStatement= */ true));
                  } catch (Throwable unexpectedError) {
                    // This is a safety precaution to make sure that a result is always returned.
                    res.setException(unexpectedError);
                  }
                }
              },
              MoreExecutors.directExecutor());
        } catch (Throwable throwable) {
          failCommit(throwable);
        }
      }
    }

    CommitResponse getCommitResponse() {
      checkState(commitResponse != null, "run() has not yet returned normally");
      return commitResponse;
    }

    boolean isAborted() {
      synchronized (lock) {
        return aborted;
      }
    }

    void rollback() {
      try {
        rollbackAsync().get();
      } catch (ExecutionException e) {
        txnLogger.log(Level.FINE, "Exception during rollback", e);
        span.addAnnotation("Rollback Failed", e);
      } catch (InterruptedException e) {
        throw SpannerExceptionFactory.propagateInterrupt(e);
      }
    }

    ApiFuture<Empty> rollbackAsync() {
      close();
      PendingAsyncDmlQueue pendingQueue = pendingDmlQueue;
      if (pendingQueue != null) {
        pendingQueue.cancelAll();
      }

      // It could be that there is no transaction if the transaction has been marked
      // withInlineBegin, and there has not been any query/update statement that has been executed.
      // In that case, we do not need to do anything, as there is no transaction.
      //
      // We do not take the transactionLock before trying to rollback to prevent a rollback call
      // from blocking if an async query or update statement that is trying to begin the transaction
      // is still in flight. That transaction will then automatically be terminated by the server.
      if (transactionId != null) {
        span.addAnnotation("Starting Rollback");
        ApiFuture<Empty> apiFuture =
            rpc.rollbackAsync(
                RollbackRequest.newBuilder()
                    .setSession(session.getName())
                    .setTransactionId(transactionId)
                    .build(),
                getTransactionChannelHint(),
                isRouteToLeader());
        session.markUsed(clock.instant());
        return apiFuture;
      } else if (transactionIdFuture != null) {
        ApiFuture<ByteString> transactionIdOrEmptyFuture =
            ApiFutures.catching(
                transactionIdFuture,
                Throwable.class,
                input -> ByteString.empty(),
                MoreExecutors.directExecutor());
        return ApiFutures.transformAsync(
            transactionIdOrEmptyFuture,
            transactionId ->
                transactionId.isEmpty()
                    ? ApiFutures.immediateFuture(Empty.getDefaultInstance())
                    : rpc.rollbackAsync(
                        RollbackRequest.newBuilder()
                            .setSession(session.getName())
                            .setTransactionId(transactionId)
                            .build(),
                        getTransactionChannelHint(),
                        isRouteToLeader()),
            MoreExecutors.directExecutor());
      } else {
        return ApiFutures.immediateFuture(Empty.getDefaultInstance());
      }
    }

    private TransactionSelector createBeginTransactionSelector() {
      return TransactionSelector.newBuilder()
          .setBegin(
              this.session.defaultTransactionOptions().toBuilder()
                  .mergeFrom(
                      SessionImpl.createReadWriteTransactionOptions(
                          options, getPreviousTransactionId())))
          .build();
    }

    SpannerException translateTransactionIdFailure(Throwable cause) {
      if (cause instanceof AbortedException) {
        synchronized (lock) {
          aborted = true;
        }
      }
      return SpannerExceptionFactory.asSpannerException(cause);
    }

    private SpannerException createWaitForTransactionTimeoutException(
        TimeoutException timeoutException) {
      synchronized (lock) {
        aborted = true;
      }
      // Throw an ABORTED exception to force a retry of the transaction if no transaction
      // has been returned by the first statement.
      SpannerException spannerException =
          SpannerExceptionFactory.newSpannerException(
              ErrorCode.ABORTED,
              "Timeout while waiting for a transaction to be returned by another statement."
                  + (trackTransactionStarter
                      ? " See the suppressed exception for the stacktrace of the caller that"
                          + " should return a transaction"
                      : ""),
              timeoutException);
      Exception starter = transactionStarter;
      if (starter != null) {
        spannerException.addSuppressed(starter);
      }
      return spannerException;
    }

    /**
     * Checks for an existing transaction ID or claims the inlined {@code BeginTransaction}. Returns
     * {@code null} if this caller claimed {@code BeginTransaction}; otherwise returns a future
     * holding the existing or pending transaction ID.
     */
    @Nullable
    private ApiFuture<ByteString> claimOrGetPendingTransactionIdFuture() {
      synchronized (lock) {
        if (transactionId != null) {
          return ApiFutures.immediateFuture(transactionId);
        }
        // The first statement of a transaction that gets here will be the one that includes
        // BeginTransaction with the statement. The others will be waiting on the
        // transactionIdFuture until an actual transactionId is available.
        if (transactionIdFuture == null) {
          transactionIdFuture = SettableApiFuture.create();
          if (trackTransactionStarter) {
            transactionStarter = new Exception("Requesting new transaction");
          }
          return null;
        }
        return transactionIdFuture;
      }
    }

    @Override
    @Nullable TransactionSelector getTransactionSelector() {
      // Check if there is already a transactionId available. That is the case if this transaction
      // has already been prepared by the session pool, or if this transaction has been marked
      // withInlineBegin and an earlier statement has already started a transaction.
      ByteString existingTransactionId = transactionId;
      if (existingTransactionId != null) {
        drainPendingDmlBeforeSyncOperation(existingTransactionId);
        return transactionSelectorForId(existingTransactionId);
      }
      ApiFuture<ByteString> pendingTransactionIdFuture = claimOrGetPendingTransactionIdFuture();
      if (pendingTransactionIdFuture == null) {
        return createBeginTransactionSelector();
      }
      // Wait for the transaction to come available. The future will fail with an Aborted error if
      // the initial statement fails, causing the transaction to retry with a separate
      // BeginTransaction RPC.
      TransactionSelector selector =
          awaitTransactionSelector(
              pendingTransactionIdFuture,
              waitForTransactionTimeoutMillis,
              this::translateTransactionIdFailure,
              this::createWaitForTransactionTimeoutException);
      if (selector != null && selector.hasId()) {
        drainPendingDmlBeforeSyncOperation(selector.getId());
      }
      return selector;
    }

    @Override
    ApiFuture<@Nullable TransactionSelector> getTransactionSelectorAsync(
        ScheduledExecutorService scheduler) {
      checkNotNull(scheduler);
      ByteString existingTransactionId = transactionId;
      if (existingTransactionId != null) {
        return ApiFutures.immediateFuture(transactionSelectorForId(existingTransactionId));
      }
      ApiFuture<ByteString> pendingTransactionIdFuture = claimOrGetPendingTransactionIdFuture();
      if (pendingTransactionIdFuture == null) {
        return ApiFutures.immediateFuture(createBeginTransactionSelector());
      }
      return awaitTransactionSelectorAsync(
          pendingTransactionIdFuture,
          waitForTransactionTimeoutMillis,
          scheduler,
          this::translateTransactionIdFailure,
          this::createWaitForTransactionTimeoutException);
    }

    @Override
    Map<Option, ?> getTransactionChannelHint() {
      return channelHint;
    }

    @Override
    public void onTransactionMetadata(Transaction transaction, boolean shouldIncludeId) {
      Preconditions.checkNotNull(transaction);
      if (!transaction.getId().isEmpty()) {
        if (this.transactionId != null) {
          return;
        }
        // A transaction has been returned by a statement that was executed. Record the id under
        // lock and complete transactionIdFuture outside the lock so directExecutor() listeners
        // never run while holding lock.
        ByteString resolvedTransactionId = transaction.getId();
        SettableApiFuture<ByteString> futureToComplete = null;
        synchronized (lock) {
          if (this.transactionId == null) {
            SettableApiFuture<ByteString> currentFuture = this.transactionIdFuture;
            if (currentFuture == null) {
              this.transactionId = resolvedTransactionId;
            } else if (!this.transactionIdFutureResolved && !currentFuture.isDone()) {
              this.transactionId = resolvedTransactionId;
              this.transactionIdFutureResolved = true;
              futureToComplete = currentFuture;
            }
          }
        }
        if (futureToComplete != null) {
          futureToComplete.set(resolvedTransactionId);
        }
      } else if (shouldIncludeId) {
        // The statement should have returned a transaction.
        throw SpannerExceptionFactory.newSpannerException(
            ErrorCode.FAILED_PRECONDITION, AbstractReadContext.NO_TRANSACTION_RETURNED_MSG);
      }
    }

    private boolean hasNonEmptyTransactionId(ResultSetMetadata metadata) {
      return metadata.hasTransaction() && !metadata.getTransaction().getId().isEmpty();
    }

    private void throwIfBeginDidNotReturnTransaction(
        TransactionSelector transactionSelector, boolean sawNonEmptyTransactionId) {
      if (transactionSelector.hasBegin() && !sawNonEmptyTransactionId) {
        throw SpannerExceptionFactory.newSpannerException(
            ErrorCode.FAILED_PRECONDITION, NO_TRANSACTION_RETURNED_MSG);
      }
    }

    /**
     * In read-write transactions, the precommit token with the highest sequence number from this
     * transaction attempt will be tracked and included in the
     * [Commit][google.spanner.v1.Spanner.Commit] request for the transaction.
     */
    @Override
    public void onPrecommitToken(MultiplexedSessionPrecommitToken token) {
      if (token == null) {
        return;
      }
      synchronized (precommitTokenLock) {
        if (this.latestPrecommitToken == null
            || token.getSeqNum() > this.latestPrecommitToken.getSeqNum()) {
          this.latestPrecommitToken = token;
          txnLogger.log(Level.FINE, "Updating precommit token to " + this.latestPrecommitToken);
        }
      }
    }

    @Nullable String getTransactionTag() {
      if (this.options.hasTag()) {
        return this.options.tag();
      }
      if (session.getSpanner().getOptions().isAutoTaggingEnabled()) {
        if (this.cachedTransactionTag == null) {
          this.cachedTransactionTag = AutoTagHelper.getAutoTag(session.getSpanner().getOptions());
          if (this.cachedTransactionTag == null) {
            this.cachedTransactionTag = "";
          }
        }
        return this.cachedTransactionTag;
      }
      return null;
    }

    @Nullable MultiplexedSessionPrecommitToken getLatestPrecommitToken() {
      synchronized (precommitTokenLock) {
        return this.latestPrecommitToken;
      }
    }

    @Override
    public SpannerException onError(
        SpannerException e, boolean withBeginTransaction, boolean lastStatement) {
      e = super.onError(e, withBeginTransaction, lastStatement);

      // If the statement that caused an error was the statement that included a BeginTransaction
      // option, we simulate an aborted transaction to force a retry of the entire transaction. This
      // will cause the retry to execute an explicit BeginTransaction RPC and then the actual
      // statements of the transaction. This is needed as the first statement of the transaction
      // must be included with the transaction to ensure that any locks that are taken by the
      // statement are included in the transaction, even if the statement again causes an error
      // during the retry.
      SpannerException exceptionToThrow = e;
      if (withBeginTransaction) {
        exceptionToThrow = translateInitialStatementError(e);
      }

      recordAbortedError(exceptionToThrow);
      if (withBeginTransaction) {
        failTransactionIdFutureForInitialStatement(exceptionToThrow, lastStatement);
      }
      return exceptionToThrow;
    }

    private void recordAbortedError(SpannerException exception) {
      if (exception.getErrorCode() == ErrorCode.ABORTED) {
        long delay = -1L;
        if (exception instanceof AbortedException) {
          delay = exception.getRetryDelayInMillis();
          ((AbortedException) exception)
              .setTransactionID(
                  this.transactionId != null
                      ? this.transactionId
                      : this.getPreviousTransactionId());
        }
        if (delay == -1L) {
          txnLogger.log(Level.FINE, "Retry duration is missing from the exception.", exception);
        }

        synchronized (lock) {
          retryDelayInMillis = delay;
          aborted = true;
        }
      }
    }

    private SpannerException translateInitialStatementError(SpannerException exception) {
      if (exception.getErrorCode() == ErrorCode.CANCELLED
          && exception.getMessage().contains(TRANSACTION_CANCELLED_MESSAGE)) {
        // If the first statement of a transaction fails because it was invalidated by a later
        // transaction, then the transaction should be retried with an explicit BeginTransaction
        // RPC. It could be that this occurred because of a previous transaction that timed out or
        // was cancelled by the client, but that was sent to Cloud Spanner and that was still active
        // on the backend.
        return SpannerExceptionFactory.newSpannerException(
            ErrorCode.ABORTED,
            exception.getMessage(),
            SpannerExceptionFactory.createAbortedExceptionWithRetryDelay(
                "Aborted due to failed initial statement", exception, 0, 1));
      }
      return exception;
    }

    @Nullable
    private SettableApiFuture<ByteString> claimTransactionIdFutureForFailure() {
      synchronized (lock) {
        SettableApiFuture<ByteString> currentFuture = this.transactionIdFuture;
        if (this.transactionId != null
            || currentFuture == null
            || this.transactionIdFutureResolved
            || currentFuture.isDone()) {
          return null;
        }
        this.transactionIdFutureResolved = true;
        return currentFuture;
      }
    }

    /**
     * Completes {@link #transactionIdFuture} with an exception when the initial statement that
     * carried an inlined {@code BeginTransaction} fails. This method is idempotent because a
     * synchronous stream-start failure invokes {@link #onStartFailed} immediately and then {@link
     * #onError} when {@link GrpcResultSet} catches the thrown exception.
     */
    private void failTransactionIdFutureForInitialStatement(
        SpannerException exception, boolean lastStatement) {
      SettableApiFuture<ByteString> futureToFail = claimTransactionIdFutureForFailure();
      if (futureToFail == null) {
        return;
      }
      if (lastStatement || exception instanceof AbortedException) {
        futureToFail.setException(exception);
      } else {
        // Simulate an aborted transaction to force a retry with a new transaction.
        futureToFail.setException(
            SpannerExceptionFactory.newSpannerException(
                ErrorCode.ABORTED,
                "Aborted due to failed initial statement",
                SpannerExceptionFactory.createAbortedExceptionWithRetryDelay(
                    "Aborted due to failed initial statement", exception, 0, 1)));
      }
    }

    private void failTransactionIdFuture(ErrorCode errorCode, String message) {
      SettableApiFuture<ByteString> futureToFail = claimTransactionIdFutureForFailure();
      if (futureToFail != null) {
        futureToFail.setException(SpannerExceptionFactory.newSpannerException(errorCode, message));
      }
    }

    @Override
    public void onDone(boolean withBeginTransaction) {
      if (withBeginTransaction) {
        // Context was done (closed) before a transaction id was returned.
        failTransactionIdFuture(
            ErrorCode.FAILED_PRECONDITION, RESULT_SET_CLOSED_BEFORE_ID_RETURNED_MESSAGE);
      }
    }

    @Override
    void onClosedBeforeStreamStarted(boolean withBeginTransaction) {
      onDone(withBeginTransaction);
    }

    @Override
    void onStartFailed(boolean withBeginTransaction, boolean lastStatement, Throwable throwable) {
      if (withBeginTransaction) {
        SpannerException exception =
            translateInitialStatementError(SpannerExceptionFactory.asSpannerException(throwable));
        recordAbortedError(exception);
        failTransactionIdFutureForInitialStatement(exception, lastStatement);
      }
    }

    @Override
    public void buffer(Mutation mutation) {
      synchronized (committingLock) {
        if (committing) {
          throw new IllegalStateException(TRANSACTION_ALREADY_COMMITTED_MESSAGE);
        }
        mutations.add(checkNotNull(mutation));
      }
    }

    @Override
    public ApiFuture<Void> bufferAsync(Mutation mutation) {
      // Normally, we would call the async method from the sync method, but this is also safe as
      // both are non-blocking anyways, and this prevents the creation of an ApiFuture that is not
      // really used when the sync method is called.
      buffer(mutation);
      return ApiFutures.immediateFuture(null);
    }

    @Override
    public void buffer(Iterable<Mutation> mutations) {
      synchronized (committingLock) {
        if (committing) {
          throw new IllegalStateException(TRANSACTION_ALREADY_COMMITTED_MESSAGE);
        }
        for (Mutation mutation : mutations) {
          this.mutations.add(checkNotNull(mutation));
        }
      }
    }

    @Override
    public ApiFuture<Void> bufferAsync(Iterable<Mutation> mutations) {
      // Normally, we would call the async method from the sync method, but this is also safe as
      // both are non-blocking anyways, and this prevents the creation of an ApiFuture that is not
      // really used when the sync method is called.
      buffer(mutations);
      return ApiFutures.immediateFuture(null);
    }

    @Override
    public ResultSetStats analyzeUpdate(
        Statement statement, QueryAnalyzeMode analyzeMode, UpdateOption... options) {
      return internalAnalyzeStatement(statement, analyzeMode, options).getStats();
    }

    @Override
    public com.google.cloud.spanner.ResultSet analyzeUpdateStatement(
        Statement statement, QueryAnalyzeMode analyzeMode, UpdateOption... options) {
      return new NoRowsResultSet(internalAnalyzeStatement(statement, analyzeMode, options));
    }

    private ResultSet internalAnalyzeStatement(
        Statement statement, QueryAnalyzeMode analyzeMode, UpdateOption... updateOptions) {
      Preconditions.checkNotNull(analyzeMode);
      QueryMode queryMode;
      switch (analyzeMode) {
        case PLAN:
          queryMode = QueryMode.PLAN;
          break;
        case PROFILE:
          queryMode = QueryMode.PROFILE;
          break;
        default:
          throw SpannerExceptionFactory.newSpannerException(
              ErrorCode.INVALID_ARGUMENT, "Unknown analyze mode: " + analyzeMode);
      }
      final Options options = Options.fromUpdateOptions(updateOptions);
      return internalExecuteUpdate(statement, queryMode, options);
    }

    @Override
    public long executeUpdate(Statement statement, UpdateOption... updateOptions) {
      final Options options = Options.fromUpdateOptions(updateOptions);
      ISpan span =
          tracer.spanBuilderWithExplicitParent(
              UPDATE, this.span, this.tracer.createStatementAttributes(statement, options));
      try (IScope ignore = tracer.withSpan(span)) {
        ResultSet resultSet = internalExecuteUpdate(statement, QueryMode.NORMAL, options);
        // For standard DML, using the exact row count.
        return resultSet.getStats().getRowCountExact();
      } finally {
        span.end();
      }
    }

    private ResultSet internalExecuteUpdate(
        Statement statement, QueryMode queryMode, Options options) {
      beforeReadOrQuery();
      if (options.withExcludeTxnFromChangeStreams() != null) {
        throw newSpannerException(
            ErrorCode.INVALID_ARGUMENT, DML_INVALID_EXCLUDE_CHANGE_STREAMS_OPTION_MESSAGE);
      }
      final ExecuteSqlRequest.Builder builder =
          getExecuteSqlRequestBuilder(statement, queryMode, options);
      TransactionSelector selector = getTransactionSelector();
      if (selector != null) {
        builder.setTransaction(selector);
      }
      builder.setSeqno(getSeqNo());
      try {
        routeToLeaderIfOnlyStatement(
            builder.getTransaction().hasBegin(), builder.getLastStatement());
        com.google.spanner.v1.ResultSet resultSet =
            rpc.executeQuery(builder.build(), getTransactionChannelHint(), isRouteToLeader());
        session.markUsed(clock.instant());
        // Record the precommit token before publishing transaction metadata so any commitAsync()
        // waiting inline on transactionIdFuture includes it in CommitRequest.
        if (resultSet.hasPrecommitToken()) {
          onPrecommitToken(resultSet.getPrecommitToken());
        }
        boolean sawNonEmptyTransactionId = hasNonEmptyTransactionId(resultSet.getMetadata());
        if (sawNonEmptyTransactionId) {
          onTransactionMetadata(
              resultSet.getMetadata().getTransaction(), builder.getTransaction().hasBegin());
        }
        if (!resultSet.hasStats()) {
          throw new IllegalArgumentException(
              "DML response missing stats possibly due to non-DML statement as input");
        }
        throwIfBeginDidNotReturnTransaction(builder.getTransaction(), sawNonEmptyTransactionId);
        return resultSet;
      } catch (Throwable t) {
        throw onError(
            SpannerExceptionFactory.asSpannerException(t),
            builder.getTransaction().hasBegin(),
            builder.getLastStatement());
      }
    }

    private <R> ApiFuture<R> executeAsyncDmlWithTransactionSelector(
        ISpan operationSpan,
        boolean lastStatement,
        Function<TransactionSelector, ApiFuture<R>> operationStarter) {
      // Read transactionId before pendingDmlQueue. Because onTransactionMetadata writes
      // transactionId under lock and pendingDmlQueue transitions null -> non-null under lock while
      // transactionId is null, observing a non-null transactionId ensures any earlier pending DML
      // enqueue is visible here so callers cannot overtake queued or draining DML.
      ByteString existingTransactionId = transactionId;
      if (existingTransactionId != null && pendingDmlQueue == null) {
        return startImmediateAsyncDml(
            operationSpan,
            /* withBeginTransaction= */ false,
            /* lastStatement= */ false,
            transactionSelectorForId(existingTransactionId),
            operationStarter);
      }
      return enqueueOrStartAsyncDml(operationSpan, lastStatement, operationStarter);
    }

    private void drainPendingDmlBeforeSyncOperation(ByteString resolvedTransactionId) {
      PendingAsyncDmlQueue queue = pendingDmlQueue;
      if (queue != null) {
        queue.drainBeforeSyncOperation(resolvedTransactionId);
      }
    }

    private <R> ApiFuture<R> enqueueOrStartAsyncDml(
        ISpan operationSpan,
        boolean lastStatement,
        Function<TransactionSelector, ApiFuture<R>> operationStarter) {
      PendingAsyncDmlQueue queueToStart = null;
      ApiFuture<R> queuedFuture = null;
      ByteString immediateTransactionId = null;
      boolean claimedBeginTransaction = false;
      ApiFuture<ByteString> completedTransactionIdFuture = null;
      try {
        synchronized (lock) {
          beforeReadOrQueryLocked();
          PendingAsyncDmlQueue queue = pendingDmlQueue;
          if (queue != null) {
            queuedFuture = queue.enqueueLocked(operationSpan, operationStarter);
          } else if (transactionId != null) {
            immediateTransactionId = transactionId;
          } else {
            ApiFuture<ByteString> pendingFuture = claimOrGetPendingTransactionIdFuture();
            if (pendingFuture == null) {
              claimedBeginTransaction = true;
            } else if (pendingFuture.isDone()) {
              completedTransactionIdFuture = pendingFuture;
            } else {
              // Install the queue under lock so concurrent callers reuse it directly, then arm the
              // shared timeout outside lock in start().
              queue = new PendingAsyncDmlQueue(this, pendingFuture);
              queuedFuture = queue.enqueueLocked(operationSpan, operationStarter);
              pendingDmlQueue = queue;
              queueToStart = queue;
            }
          }
        }
      } catch (Throwable throwable) {
        endSpan(operationSpan, throwable);
        throw throwable;
      }
      if (queuedFuture != null) {
        if (queueToStart != null) {
          queueToStart.start();
        }
        return queuedFuture;
      }
      if (immediateTransactionId != null) {
        return startImmediateAsyncDml(
            operationSpan,
            /* withBeginTransaction= */ false,
            /* lastStatement= */ false,
            transactionSelectorForId(immediateTransactionId),
            operationStarter);
      }
      if (claimedBeginTransaction) {
        return startImmediateAsyncDml(
            operationSpan,
            /* withBeginTransaction= */ true,
            lastStatement,
            createBeginTransactionSelector(),
            operationStarter);
      }
      return completeWithResolvedTransactionId(
          operationSpan, completedTransactionIdFuture, operationStarter);
    }

    ApiFuture<ByteString> awaitPendingDmlTransactionIdAsync(
        ApiFuture<ByteString> pendingFutureToAwait, ScheduledExecutorService scheduler) {
      return awaitTransactionIdAsync(
          pendingFutureToAwait,
          waitForTransactionTimeoutMillis,
          scheduler,
          this::translateTransactionIdFailure,
          this::createWaitForTransactionTimeoutException);
    }

    @GuardedBy("lock")
    void clearPendingDmlQueueLocked(PendingAsyncDmlQueue queue) {
      if (pendingDmlQueue == queue) {
        pendingDmlQueue = null;
      }
    }

    private <R> ApiFuture<R> completeWithResolvedTransactionId(
        ISpan operationSpan,
        ApiFuture<ByteString> completedTransactionIdFuture,
        Function<TransactionSelector, ApiFuture<R>> operationStarter) {
      ByteString resolvedTransactionId;
      try {
        resolvedTransactionId =
            unwrapCompletedTransactionId(
                completedTransactionIdFuture, this::translateTransactionIdFailure);
      } catch (Throwable throwable) {
        Throwable failure = toAsyncFailure(throwable);
        endSpan(operationSpan, failure);
        return ApiFutures.immediateFailedFuture(failure);
      }
      return startImmediateAsyncDml(
          operationSpan,
          /* withBeginTransaction= */ false,
          /* lastStatement= */ false,
          transactionSelectorForId(resolvedTransactionId),
          operationStarter);
    }

    private <R> ApiFuture<R> startImmediateAsyncDml(
        ISpan operationSpan,
        boolean withBeginTransaction,
        boolean lastStatement,
        TransactionSelector selector,
        Function<TransactionSelector, ApiFuture<R>> operationStarter) {
      // Register the update as an async operation that must finish before the transaction may
      // commit.
      increaseAsyncOperations();
      ApiFuture<R> operationFuture;
      try {
        operationFuture = operationStarter.apply(selector);
      } catch (Throwable throwable) {
        try {
          if (withBeginTransaction) {
            onStartFailed(true, lastStatement, throwable);
          }
        } finally {
          finishAsyncDmlOperation(operationSpan, throwable);
        }
        throw throwable;
      }
      if (withBeginTransaction) {
        // Register before attachAsyncDmlCompletionListener so transactionIdFuture settles before
        // decreaseAsyncOperations() triggers a waiting commitAsync().
        operationFuture.addListener(
            () -> {
              if (operationFuture.isCancelled()) {
                failTransactionIdFuture(
                    ErrorCode.FAILED_PRECONDITION, DML_CANCELLED_BEFORE_ID_RETURNED_MESSAGE);
              }
            },
            MoreExecutors.directExecutor());
      }
      attachAsyncDmlCompletionListener(operationFuture, operationSpan);
      return operationFuture;
    }

    void attachAsyncDmlCompletionListener(ApiFuture<?> operationFuture, ISpan operationSpan) {
      operationFuture.addListener(
          () -> {
            try {
              operationSpan.end();
            } finally {
              decreaseAsyncOperations();
            }
          },
          MoreExecutors.directExecutor());
    }

    void finishAsyncDmlOperation(ISpan operationSpan, @Nullable Throwable failure) {
      try {
        endSpan(operationSpan, failure);
      } finally {
        decreaseAsyncOperations();
      }
    }

    private void validateAsyncDmlPreconditions(Options options) {
      beforeReadOrQuery();
      if (options.withExcludeTxnFromChangeStreams() != null) {
        throw newSpannerException(
            ErrorCode.INVALID_ARGUMENT, DML_INVALID_EXCLUDE_CHANGE_STREAMS_OPTION_MESSAGE);
      }
    }

    @Override
    public ApiFuture<Long> executeUpdateAsync(Statement statement, UpdateOption... updateOptions) {
      final Options options = Options.fromUpdateOptions(updateOptions);
      ISpan span =
          tracer.spanBuilderWithExplicitParent(
              UPDATE, this.span, this.tracer.createStatementAttributes(statement, options));
      try (IScope ignore = tracer.withSpan(span)) {
        final ExecuteSqlRequest.Builder builder;
        try {
          validateAsyncDmlPreconditions(options);
          builder = getExecuteSqlRequestBuilder(statement, QueryMode.NORMAL, options);
        } catch (Throwable throwable) {
          endSpan(span, throwable);
          throw throwable;
        }
        return executeAsyncDmlWithTransactionSelector(
            span,
            builder.getLastStatement(),
            selector -> startExecuteUpdateAsync(builder, selector, span));
      }
    }

    private ApiFuture<Long> startExecuteUpdateAsync(
        ExecuteSqlRequest.Builder builder, TransactionSelector selector, ISpan span) {
      final boolean withBeginTransaction = selector.hasBegin();
      final boolean lastStatement = builder.getLastStatement();
      builder.setTransaction(selector);
      builder.setSeqno(getSeqNo());
      routeToLeaderIfOnlyStatement(withBeginTransaction, lastStatement);
      ApiFuture<ResultSet> resultSet =
          rpc.executeQueryAsync(builder.build(), getTransactionChannelHint(), isRouteToLeader());
      session.markUsed(clock.instant());
      ApiFuture<Long> updateCount =
          ApiFutures.transform(
              resultSet,
              input -> {
                if (input.hasPrecommitToken()) {
                  onPrecommitToken(input.getPrecommitToken());
                }
                boolean sawNonEmptyTransactionId = hasNonEmptyTransactionId(input.getMetadata());
                if (sawNonEmptyTransactionId) {
                  onTransactionMetadata(input.getMetadata().getTransaction(), withBeginTransaction);
                }
                if (!input.hasStats()) {
                  throw SpannerExceptionFactory.newSpannerException(
                      ErrorCode.INVALID_ARGUMENT,
                      "DML response missing stats possibly due to non-DML statement as input");
                }
                throwIfBeginDidNotReturnTransaction(selector, sawNonEmptyTransactionId);
                // For standard DML, using the exact row count.
                return input.getStats().getRowCountExact();
              },
              MoreExecutors.directExecutor());
      return ApiFutures.catching(
          updateCount,
          Throwable.class,
          input -> {
            SpannerException e = SpannerExceptionFactory.asSpannerException(input);
            SpannerException exceptionToThrow = onError(e, withBeginTransaction, lastStatement);
            span.setStatus(exceptionToThrow);
            throw exceptionToThrow;
          },
          MoreExecutors.directExecutor());
    }

    private SpannerException createAbortedExceptionForBatchDml(ExecuteBatchDmlResponse response) {
      // Manually construct an AbortedException with a 10ms retry delay for BatchDML responses that
      // return an Aborted status (and not an AbortedException).
      return newSpannerException(
          ErrorCode.fromRpcStatus(response.getStatus()),
          response.getStatus().getMessage(),
          SpannerExceptionFactory.createAbortedExceptionWithRetryDelay(
              response.getStatus().getMessage(),
              /* cause= */ null,
              /* retryDelaySeconds= */ 0,
              /* retryDelayNanos= */ (int) TimeUnit.MILLISECONDS.toNanos(10L)));
    }

    @Override
    public long[] batchUpdate(Iterable<Statement> statements, UpdateOption... updateOptions) {
      final Options options = Options.fromUpdateOptions(updateOptions);
      ISpan span =
          tracer.spanBuilderWithExplicitParent(
              BATCH_UPDATE,
              this.span,
              this.tracer.createStatementBatchAttributes(statements, options));
      try (IScope ignore = tracer.withSpan(span)) {
        beforeReadOrQuery();
        if (options.withExcludeTxnFromChangeStreams() != null) {
          throw newSpannerException(
              ErrorCode.INVALID_ARGUMENT, DML_INVALID_EXCLUDE_CHANGE_STREAMS_OPTION_MESSAGE);
        }
        final ExecuteBatchDmlRequest.Builder builder =
            getExecuteBatchDmlRequestBuilder(statements, options);
        TransactionSelector selector = getTransactionSelector();
        if (selector != null) {
          builder.setTransaction(selector);
        }
        builder.setSeqno(getSeqNo());
        try {
          routeToLeaderIfOnlyStatement(
              builder.getTransaction().hasBegin(), builder.getLastStatements());
          com.google.spanner.v1.ExecuteBatchDmlResponse response =
              rpc.executeBatchDml(builder.build(), getTransactionChannelHint(), isRouteToLeader());
          session.markUsed(clock.instant());
          if (response.hasPrecommitToken()) {
            onPrecommitToken(response.getPrecommitToken());
          }
          long[] results = new long[response.getResultSetsCount()];
          boolean sawNonEmptyTransactionId = false;
          for (int i = 0; i < response.getResultSetsCount(); ++i) {
            results[i] = response.getResultSets(i).getStats().getRowCountExact();
            if (hasNonEmptyTransactionId(response.getResultSets(i).getMetadata())) {
              sawNonEmptyTransactionId = true;
              onTransactionMetadata(
                  response.getResultSets(i).getMetadata().getTransaction(),
                  builder.getTransaction().hasBegin());
            }
          }

          // If one of the DML statements was aborted, we should throw an aborted exception.
          // In all other cases, we should throw a BatchUpdateException.
          if (response.getStatus().getCode() == Code.ABORTED_VALUE) {
            throw createAbortedExceptionForBatchDml(response);
          } else if (response.getStatus().getCode() != Code.OK_VALUE) {
            throw newSpannerBatchUpdateException(
                ErrorCode.fromRpcStatus(response.getStatus()),
                response.getStatus().getMessage(),
                results);
          }
          throwIfBeginDidNotReturnTransaction(builder.getTransaction(), sawNonEmptyTransactionId);
          return results;
        } catch (Throwable e) {
          throw onError(
              SpannerExceptionFactory.asSpannerException(e),
              builder.getTransaction().hasBegin(),
              builder.getLastStatements());
        }
      } catch (Throwable throwable) {
        span.setStatus(throwable);
        throw throwable;
      } finally {
        span.end();
      }
    }

    @Override
    public ApiFuture<long[]> batchUpdateAsync(
        Iterable<Statement> statements, UpdateOption... updateOptions) {
      final Options options = Options.fromUpdateOptions(updateOptions);
      ISpan span =
          tracer.spanBuilderWithExplicitParent(
              BATCH_UPDATE,
              this.span,
              this.tracer.createStatementBatchAttributes(statements, options));
      try (IScope ignore = tracer.withSpan(span)) {
        final ExecuteBatchDmlRequest.Builder builder;
        try {
          validateAsyncDmlPreconditions(options);
          builder = getExecuteBatchDmlRequestBuilder(statements, options);
        } catch (Throwable throwable) {
          endSpan(span, throwable);
          throw throwable;
        }
        return executeAsyncDmlWithTransactionSelector(
            span,
            builder.getLastStatements(),
            selector -> startBatchUpdateAsync(builder, selector, span));
      }
    }

    private ApiFuture<long[]> startBatchUpdateAsync(
        ExecuteBatchDmlRequest.Builder builder, TransactionSelector selector, ISpan span) {
      final boolean withBeginTransaction = selector.hasBegin();
      final boolean lastStatements = builder.getLastStatements();
      builder.setTransaction(selector);
      builder.setSeqno(getSeqNo());
      routeToLeaderIfOnlyStatement(withBeginTransaction, lastStatements);
      ApiFuture<ExecuteBatchDmlResponse> response =
          rpc.executeBatchDmlAsync(builder.build(), getTransactionChannelHint(), isRouteToLeader());
      session.markUsed(clock.instant());
      ApiFuture<long[]> updateCounts =
          ApiFutures.transform(
              response,
              batchDmlResponse -> {
                if (batchDmlResponse.hasPrecommitToken()) {
                  onPrecommitToken(batchDmlResponse.getPrecommitToken());
                }
                long[] results = new long[batchDmlResponse.getResultSetsCount()];
                boolean sawNonEmptyTransactionId = false;
                for (int i = 0; i < batchDmlResponse.getResultSetsCount(); ++i) {
                  results[i] = batchDmlResponse.getResultSets(i).getStats().getRowCountExact();
                  if (hasNonEmptyTransactionId(batchDmlResponse.getResultSets(i).getMetadata())) {
                    sawNonEmptyTransactionId = true;
                    onTransactionMetadata(
                        batchDmlResponse.getResultSets(i).getMetadata().getTransaction(),
                        withBeginTransaction);
                  }
                }
                // If one of the DML statements was aborted, we should throw an aborted exception.
                // In all other cases, we should throw a BatchUpdateException.
                if (batchDmlResponse.getStatus().getCode() == Code.ABORTED_VALUE) {
                  throw createAbortedExceptionForBatchDml(batchDmlResponse);
                } else if (batchDmlResponse.getStatus().getCode() != Code.OK_VALUE) {
                  throw newSpannerBatchUpdateException(
                      ErrorCode.fromRpcStatus(batchDmlResponse.getStatus()),
                      batchDmlResponse.getStatus().getMessage(),
                      results);
                }
                throwIfBeginDidNotReturnTransaction(selector, sawNonEmptyTransactionId);
                return results;
              },
              MoreExecutors.directExecutor());
      return ApiFutures.catching(
          updateCounts,
          Throwable.class,
          input -> {
            SpannerException e = SpannerExceptionFactory.asSpannerException(input);
            SpannerException exceptionToThrow = onError(e, withBeginTransaction, lastStatements);
            span.setStatus(exceptionToThrow);
            throw exceptionToThrow;
          },
          MoreExecutors.directExecutor());
    }

    private ListenableAsyncResultSet wrap(ListenableAsyncResultSet delegate) {
      return new TransactionContextAsyncResultSetImpl(delegate);
    }

    @Override
    public ListenableAsyncResultSet readAsync(
        String table, KeySet keys, Iterable<String> columns, ReadOption... options) {
      return wrap(super.readAsync(table, keys, columns, options));
    }

    @Override
    public ListenableAsyncResultSet readUsingIndexAsync(
        String table, String index, KeySet keys, Iterable<String> columns, ReadOption... options) {
      return wrap(super.readUsingIndexAsync(table, index, keys, columns, options));
    }

    @Override
    public ListenableAsyncResultSet executeQueryAsync(
        final Statement statement, final QueryOption... options) {
      return wrap(super.executeQueryAsync(statement, options));
    }
  }

  private boolean blockNestedTxn = true;
  private final SessionImpl session;
  private final Options options;
  private ISpan span;
  private final TraceWrapper tracer;
  private TransactionContextImpl txn;
  private volatile boolean isValid = true;

  @Override
  public TransactionRunner allowNestedTransaction() {
    blockNestedTxn = false;
    return this;
  }

  TransactionRunnerImpl(SessionImpl session, TransactionOption... options) {
    this.session = session;
    this.options = Options.fromTransactionOptions(options);
    this.txn = session.newTransaction(this.options, /* previousTransactionId= */ ByteString.EMPTY);
    this.tracer = session.getTracer();
  }

  @Override
  public void setSpan(ISpan span) {
    this.span = span;
  }

  @Nullable
  @Override
  public <T> T run(TransactionCallable<T> callable) {
    try (IScope s = tracer.withSpan(span)) {
      if (blockNestedTxn) {
        SessionImpl.hasPendingTransaction.set(Boolean.TRUE);
      }
      return runInternal(callable);
    } catch (RuntimeException e) {
      span.setStatus(e);
      throw e;
    } finally {
      // Remove threadLocal rather than set to FALSE to avoid a possible memory leak.
      // We also do this unconditionally in case a user has modified the flag when the transaction
      // was running.
      SessionImpl.hasPendingTransaction.remove();
      span.end();
      session.onTransactionDone();
    }
  }

  private <T> T runInternal(final TransactionCallable<T> txCallable) {
    final AtomicInteger attempt = new AtomicInteger();
    Callable<T> retryCallable =
        () -> {
          boolean useInlinedBegin = true;
          if (attempt.get() > 0) {
            // Do not inline the BeginTransaction during a retry if the initial attempt did not
            // actually start a transaction.
            useInlinedBegin = txn.transactionId != null;

            // Determine the latest transactionId when using a multiplexed session.
            ByteString multiplexedSessionPreviousTransactionId = ByteString.EMPTY;
            if (session.getIsMultiplexed()) {
              // Use the current transactionId if available, otherwise fallback to the previous
              // transactionId.
              multiplexedSessionPreviousTransactionId =
                  txn.transactionId != null ? txn.transactionId : txn.getPreviousTransactionId();
            }

            txn =
                session.newTransaction(
                    options, /* previousTransactionId= */ multiplexedSessionPreviousTransactionId);
          }
          checkState(
              isValid, "TransactionRunner has been invalidated by a new operation on the session");
          attempt.incrementAndGet();
          span.addAnnotation("Starting Transaction Attempt", "Attempt", attempt.longValue());
          // Only ensure that there is a transaction if we should not inline the beginTransaction
          // with the first statement.
          if (!useInlinedBegin) {
            txn.ensureTxn();
          }

          T result;
          boolean shouldRollback = true;
          try {
            result = txCallable.run(txn);
            shouldRollback = false;
          } catch (Exception e) {
            txnLogger.log(Level.FINE, "User-provided TransactionCallable raised exception", e);
            if (txn.isAborted() || (e instanceof AbortedException)) {
              span.addAnnotation(
                  "Transaction Attempt Aborted in user operation. Retrying",
                  "Attempt",
                  attempt.longValue());
              shouldRollback = false;
              if (e instanceof AbortedException) {
                throw e;
              }
              throw SpannerExceptionFactory.newSpannerException(
                  ErrorCode.ABORTED, e.getMessage(), e);
            }
            SpannerException toThrow;
            if (e instanceof SpannerException) {
              toThrow = (SpannerException) e;
            } else {
              toThrow = newSpannerException(ErrorCode.UNKNOWN, e.getMessage(), e);
            }
            span.addAnnotation(
                "Transaction Attempt Failed in user operation",
                ImmutableMap.of(
                    "Attempt", attempt.longValue(), "Status", toThrow.getErrorCode().toString()));
            throw toThrow;
          } finally {
            if (shouldRollback) {
              txn.rollback();
            }
          }

          try {
            txn.commit();
            span.addAnnotation("Transaction Attempt Succeeded", "Attempt", attempt.longValue());
            return result;
          } catch (AbortedException e) {
            txnLogger.log(Level.FINE, "Commit aborted", e);
            span.addAnnotation(
                "Transaction Attempt Aborted in Commit. Retrying", "Attempt", attempt.longValue());
            throw e;
          } catch (SpannerException e) {
            span.addAnnotation(
                "Transaction Attempt Failed in Commit",
                ImmutableMap.of(
                    "Attempt", attempt.longValue(), "Status", e.getErrorCode().toString()));
            if (shouldRollbackOnCommitFailure(e)) {
              rollbackBestEffort(txn, e);
            }
            throw e;
          }
        };
    return SpannerRetryHelper.runTxWithRetriesOnAborted(retryCallable);
  }

  @Override
  public Timestamp getCommitTimestamp() {
    checkState(txn != null, "run() has not yet returned normally");
    return txn.getCommitResponse().getCommitTimestamp();
  }

  public CommitResponse getCommitResponse() {
    checkState(txn != null, "run() has not yet returned normally");
    return txn.getCommitResponse();
  }

  @Override
  public void invalidate() {
    isValid = false;
  }

  @Override
  public void close() {}

  static boolean shouldRollbackOnCommitFailure(Throwable t) {
    SpannerException e = SpannerExceptionFactory.asSpannerException(t);
    switch (e.getErrorCode()) {
      case DEADLINE_EXCEEDED:
      case CANCELLED:
      case UNAVAILABLE:
        return true;
      case RESOURCE_EXHAUSTED:
        return e.getRetryDelayInMillis() > -1L;
      default:
        return false;
    }
  }

  @SuppressWarnings("FutureReturnValueIgnored")
  static void rollbackBestEffort(TransactionContextImpl txn, Throwable commitError) {
    try {
      txn.rollbackAsync();
    } catch (RuntimeException rollbackError) {
      commitError.addSuppressed(rollbackError);
    }
  }
}

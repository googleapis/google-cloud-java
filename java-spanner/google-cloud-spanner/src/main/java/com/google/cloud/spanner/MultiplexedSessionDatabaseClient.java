/*
 * Copyright 2024 Google LLC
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

import static com.google.cloud.spanner.SessionImpl.NO_CHANNEL_HINT;

import com.google.api.core.ApiFuture;
import com.google.api.core.ApiFutures;
import com.google.api.core.NanoClock;
import com.google.api.core.SettableApiFuture;
import com.google.api.gax.retrying.BasicResultRetryAlgorithm;
import com.google.api.gax.retrying.ExponentialRetryAlgorithm;
import com.google.api.gax.retrying.RetryAlgorithm;
import com.google.api.gax.retrying.RetrySettings;
import com.google.api.gax.retrying.RetryingExecutor;
import com.google.api.gax.retrying.RetryingFuture;
import com.google.api.gax.retrying.ScheduledRetryingExecutor;
import com.google.api.gax.rpc.ServerStream;
import com.google.cloud.Timestamp;
import com.google.cloud.spanner.Options.ReadOnlyTransactionOption;
import com.google.cloud.spanner.Options.TransactionOption;
import com.google.cloud.spanner.Options.UpdateOption;
import com.google.cloud.spanner.SessionClient.SessionConsumer;
import com.google.cloud.spanner.SpannerException.ResourceNotFoundException;
import com.google.cloud.spanner.spi.v1.SpannerRpc.ChannelPrimeSessionSource;
import com.google.common.annotations.VisibleForTesting;
import com.google.common.base.Preconditions;
import com.google.common.util.concurrent.Futures;
import com.google.spanner.v1.BatchWriteResponse;
import com.google.spanner.v1.TransactionOptions.IsolationLevel;
import com.google.spanner.v1.TransactionOptions.ReadWrite.ReadLockMode;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.BitSet;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;
import javax.annotation.Nullable;

/**
 * {@link DatabaseClient} implementation that uses a single multiplexed session to execute
 * transactions.
 */
final class MultiplexedSessionDatabaseClient extends AbstractMultiplexedSessionDatabaseClient
    implements ChannelPrimeSessionSource {
  /**
   * The maximum number of attempts that the client will try to execute CreateSession for the
   * initial multiplexed session. This value is only used for the very first multiplexed session
   * that is created, and it is only used if the application has not set a waitForMinSessions value.
   * If waitForMinSessions has been set, then the client will retry until the duration in
   * waitForMinSessions has been reached.
   */
  private static final int MAX_INITIAL_CREATE_SESSION_ATTEMPTS = 10;

  /**
   * Represents a single transaction on a multiplexed session. This can be both a single-use or
   * multi-use transaction, and both read/write or read-only transaction. This can be compared to a
   * 'checked out session' of a pool, except as multiplexed sessions support multiple parallel
   * transactions, we do not need to actually check out and exclusively reserve a single session for
   * a transaction. This class therefore only contains context information about the current
   * transaction, such as the current span, and a reference to the multiplexed session that is used
   * for the transaction.
   */
  static class MultiplexedSessionTransaction extends SessionImpl {
    private final MultiplexedSessionDatabaseClient client;

    private final boolean singleUse;

    private final int singleUseChannelHint;

    private boolean done;

    MultiplexedSessionTransaction(
        MultiplexedSessionDatabaseClient client,
        ISpan span,
        SessionReference sessionReference,
        int singleUseChannelHint,
        boolean singleUse) {
      super(client.sessionClient.getSpanner(), sessionReference, singleUseChannelHint);
      this.client = client;
      this.singleUse = singleUse;
      this.singleUseChannelHint = singleUseChannelHint;
      this.client.numSessionsAcquired.incrementAndGet();
      setCurrentSpan(span);
    }

    @Override
    void onError(SpannerException spannerException) {
      if (this.client.resourceNotFoundException.get() == null
          && (spannerException instanceof DatabaseNotFoundException
              || spannerException instanceof InstanceNotFoundException
              || spannerException instanceof SessionNotFoundException)) {
        // This could in theory set this field more than once, but we don't want to bother with
        // synchronizing, as it does not really matter exactly which error is set.
        this.client.resourceNotFoundException.set((ResourceNotFoundException) spannerException);
      }
    }

    @Override
    void onReadDone() {
      // This method is called whenever a ResultSet that was returned by this transaction is closed.
      // Close the active transaction if this is a single-use transaction. This ensures that the
      // active span is ended.
      if (this.singleUse && getActiveTransaction() != null) {
        getActiveTransaction().close();
        setActive(null);
        if (this.singleUseChannelHint != NO_CHANNEL_HINT) {
          this.client.channelUsage.clear(this.singleUseChannelHint);
        }
        this.client.numCurrentSingleUseTransactions.decrementAndGet();
      }
    }

    @Override
    public CommitResponse writeAtLeastOnceWithOptions(
        Iterable<Mutation> mutations, TransactionOption... options) throws SpannerException {
      CommitResponse response = super.writeAtLeastOnceWithOptions(mutations, options);
      onTransactionDone();
      return response;
    }

    @Override
    void onTransactionDone() {
      boolean markedDone = false;
      synchronized (this) {
        if (!this.done) {
          this.done = true;
          markedDone = true;
        }
      }
      if (markedDone) {
        client.numSessionsReleased.incrementAndGet();
      }
    }

    @Override
    public void close() {
      // no-op, we don't want to delete the multiplexed session.
    }
  }

  /**
   * Keeps track of which channels have been 'given' to single-use transactions for a given Spanner
   * instance.
   */
  private static final class SharedChannelUsage {
    private final BitSet channelUsage;
    private int referenceCount;

    private SharedChannelUsage(int numChannels) {
      this.channelUsage = new BitSet(numChannels);
      this.referenceCount = 0;
    }
  }

  private static final Map<SpannerImpl, SharedChannelUsage> CHANNEL_USAGE = new HashMap<>();

  private static final EnumSet<ErrorCode> RETRYABLE_ERROR_CODES =
      EnumSet.of(ErrorCode.DEADLINE_EXCEEDED, ErrorCode.RESOURCE_EXHAUSTED, ErrorCode.UNAVAILABLE);

  static boolean shouldCacheDialectError(Exception e) {
    if (e instanceof SpannerException) {
      return !RETRYABLE_ERROR_CODES.contains(((SpannerException) e).getErrorCode());
    }
    return true;
  }

  private final BitSet channelUsage;

  private final int numChannels;

  /**
   * The number of single-use read-only transactions currently running on this multiplexed session.
   */
  private final AtomicInteger numCurrentSingleUseTransactions = new AtomicInteger();

  private volatile boolean isClosed;

  /** The duration before we try to replace the multiplexed session. The default is 7 days. */
  private final Duration sessionExpirationDuration;

  private final SessionClient sessionClient;

  private final SpannerImpl spanner;

  private final TraceWrapper tracer;

  /** The current multiplexed session that is used by this client. */
  private final AtomicReference<ApiFuture<SessionReference>> multiplexedSessionReference;

  /** The expiration date/time of the current multiplexed session. */
  private final AtomicReference<Instant> expirationDate;

  /**
   * The maintainer runs every 10 minutes to check whether the multiplexed session should be
   * refreshed.
   */
  private final MultiplexedSessionMaintainer maintainer;

  /**
   * If a {@link DatabaseNotFoundException} or {@link InstanceNotFoundException} is returned by the
   * server, then we set this field to mark the client as invalid.
   */
  private final AtomicReference<ResourceNotFoundException> resourceNotFoundException =
      new AtomicReference<>();

  /**
   * The retries of a failed background load of the database metadata: at most six retries, with a
   * delay that doubles from one second. Tests can replace these settings.
   */
  @VisibleForTesting
  static volatile RetrySettings databaseMetadataRetrySettings =
      RetrySettings.newBuilder()
          .setInitialRetryDelayDuration(Duration.ofSeconds(1L))
          .setRetryDelayMultiplier(2.0)
          .setMaxRetryDelayDuration(Duration.ofSeconds(32L))
          .setMaxAttempts(7)
          .build();

  private final AtomicLong numSessionsAcquired = new AtomicLong();

  private final AtomicLong numSessionsReleased = new AtomicLong();

  MultiplexedSessionDatabaseClient(SessionClient sessionClient) {
    this(sessionClient, Clock.systemUTC());
  }

  @VisibleForTesting
  MultiplexedSessionDatabaseClient(SessionClient sessionClient, Clock clock) {
    this.spanner = sessionClient.getSpanner();
    this.numChannels = spanner.getOptions().getNumChannels();
    synchronized (CHANNEL_USAGE) {
      SharedChannelUsage sharedChannelUsage = CHANNEL_USAGE.get(this.spanner);
      if (sharedChannelUsage == null) {
        sharedChannelUsage = new SharedChannelUsage(numChannels);
        CHANNEL_USAGE.put(this.spanner, sharedChannelUsage);
      }
      sharedChannelUsage.referenceCount++;
      this.channelUsage = sharedChannelUsage.channelUsage;
    }
    this.sessionExpirationDuration =
        Duration.ofMillis(
            spanner
                .getOptions()
                .getSessionPoolOptions()
                .getMultiplexedSessionMaintenanceDuration()
                .toMillis());
    // Initialize the expiration date to the current time + 7 days to avoid unnecessary null checks.
    // The time difference with the actual creation is small enough that it does not matter.
    this.expirationDate = new AtomicReference<>(Instant.now().plus(this.sessionExpirationDuration));
    this.sessionClient = sessionClient;
    this.maintainer = new MultiplexedSessionMaintainer(clock);
    this.tracer = sessionClient.getSpanner().getTracer();
    final SettableApiFuture<SessionReference> initialSessionReferenceFuture =
        SettableApiFuture.create();
    this.multiplexedSessionReference = new AtomicReference<>(initialSessionReferenceFuture);
    spanner.getRpc().registerChannelPrimeSessionSource(this);

    try {
      Duration waitDuration =
          sessionClient.getSpanner().getOptions().getSessionPoolOptions().getWaitForMinSessions();
      int initialAttempts =
          waitDuration == null || waitDuration.isZero() ? MAX_INITIAL_CREATE_SESSION_ATTEMPTS : 1;
      asyncCreateMultiplexedSession(initialSessionReferenceFuture, initialAttempts);
      maybeWaitForSessionCreation(
          sessionClient.getSpanner().getOptions().getSessionPoolOptions(),
          initialSessionReferenceFuture);
    } catch (Throwable t) {
      // The caller never receives this client, so it will never be closed; close() therefore undoes
      // the registrations.
      close();
      throw t;
    }
  }

  private void asyncCreateMultiplexedSession(
      SettableApiFuture<SessionReference> sessionReferenceFuture, int remainingAttempts) {
    if (isClosed || sessionReferenceFuture.isDone()) {
      sessionReferenceFuture.setException(newClosedException());
      return;
    }
    this.sessionClient.asyncCreateMultiplexedSession(
        new SessionConsumer() {
          @Override
          public void onSessionReady(SessionImpl session) {
            synchronized (MultiplexedSessionDatabaseClient.this) {
              if (isClosed) {
                // The client was closed while the session was being created. Ignore the session:
                // it must neither be handed to waiters of a closed client nor keep a maintainer
                // running for a client that no longer exists.
                sessionReferenceFuture.setException(newClosedException());
                return;
              }
              // only start the maintainer if we actually managed to create a session in the first
              // place. Starting it under the lock guarantees that a concurrent close() stops it.
              maintainer.start();
            }
            SessionReference sessionReference = session.getSessionReference();
            sessionReferenceFuture.set(sessionReference);
            attachDatabaseMetadataInBackground(sessionReference);
          }

          @Override
          public void onSessionCreateFailure(Throwable t, int createFailureForSessionCount) {
            SpannerException spannerException = SpannerExceptionFactory.asSpannerException(t);
            if (MultiplexedSessionDatabaseClient.this.resourceNotFoundException.get() == null
                && (spannerException instanceof DatabaseNotFoundException
                    || spannerException instanceof InstanceNotFoundException
                    || spannerException instanceof SessionNotFoundException)) {
              // This could in theory set this field more than once, but we don't want to bother
              // with synchronizing, as it does not really matter exactly which error is set.
              MultiplexedSessionDatabaseClient.this.resourceNotFoundException.set(
                  (ResourceNotFoundException) spannerException);
            }
            SettableApiFuture<SessionReference> retryFuture = null;
            if (remainingAttempts > 1
                && !isClientClosed()
                && RETRYABLE_ERROR_CODES.contains(spannerException.getErrorCode())) {
              final SettableApiFuture<SessionReference> nextFuture = SettableApiFuture.create();
              if (MultiplexedSessionDatabaseClient.this.multiplexedSessionReference.compareAndSet(
                  sessionReferenceFuture, nextFuture)) {
                retryFuture = nextFuture;
              }
            }

            // 1. Unblock all waiters of the failed attempt first.
            // This is executed OUTSIDE any lock to avoid deadlocks in foreign listener callbacks.
            // Because the retryFuture was installed into multiplexedSessionReference above,
            // any waking waiter that retries immediately is guaranteed to observe the retry future.
            sessionReferenceFuture.setException(t);

            // 2. If a retry was scheduled, initiate it:
            if (retryFuture != null) {
              // Guard against concurrent client close that happened while waking waiters.
              if (isClientClosed() || retryFuture.isDone()) {
                retryFuture.setException(newClosedException());
                return;
              }
              try {
                asyncCreateMultiplexedSession(retryFuture, remainingAttempts - 1);
              } catch (Throwable e) {
                // Failsafe: ensure waiting threads never hang if RPC scheduling throws
                // synchronously.
                retryFuture.setException(e);
              }
            }
          }
        });
  }

  private void maybeWaitForSessionCreation(
      SessionPoolOptions sessionPoolOptions,
      SettableApiFuture<SessionReference> initialSessionReferenceFuture) {
    Duration waitDuration = sessionPoolOptions.getWaitForMinSessions();
    if (waitDuration != null && !waitDuration.isZero()) {

      SpannerException lastException = null;
      SettableApiFuture<SessionReference> sessionReferenceFuture = initialSessionReferenceFuture;
      Duration remainingTime;

      Instant endTime = Instant.now().plus(waitDuration);
      while ((remainingTime = Duration.between(Instant.now(), endTime)).toMillis() > 0) {
        // If any exception is thrown, then retry the multiplexed session creation
        if (sessionReferenceFuture == null) {
          sessionReferenceFuture = SettableApiFuture.create();
          asyncCreateMultiplexedSession(sessionReferenceFuture, 1);
          this.multiplexedSessionReference.set(sessionReferenceFuture);
        }
        try {
          sessionReferenceFuture.get(remainingTime.toMillis(), TimeUnit.MILLISECONDS);
          lastException = null;
          break;
        } catch (ExecutionException executionException) {
          lastException = SpannerExceptionFactory.asSpannerException(executionException.getCause());
        } catch (InterruptedException interruptedException) {
          lastException = SpannerExceptionFactory.propagateInterrupt(interruptedException);
        } catch (TimeoutException timeoutException) {
          lastException =
              SpannerExceptionFactory.newSpannerException(
                  ErrorCode.DEADLINE_EXCEEDED,
                  "Timed out after waiting "
                      + waitDuration.toMillis()
                      + "ms for multiplexed session creation");
        }
        // if any exception is thrown, then set the session reference to null to retry the
        // multiplexed session creation only if the error code is DEADLINE EXCEEDED, UNAVAILABLE or
        // RESOURCE_EXHAUSTED
        if (RETRYABLE_ERROR_CODES.contains(lastException.getErrorCode())) {
          sessionReferenceFuture = null;
        } else {
          break;
        }
      }
      // if the wait time elapsed and multiplexed session fetch failed then throw the last exception
      // that we have received
      if (lastException != null) {
        throw lastException;
      }
    }
  }

  boolean isValid() {
    return resourceNotFoundException.get() == null;
  }

  private boolean isClientClosed() {
    return isClosed;
  }

  private static SpannerException newClosedException() {
    return SpannerExceptionFactory.newSpannerException(
        ErrorCode.FAILED_PRECONDITION, "This client has been closed");
  }

  AtomicLong getNumSessionsAcquired() {
    return this.numSessionsAcquired;
  }

  AtomicLong getNumSessionsReleased() {
    return this.numSessionsReleased;
  }

  @VisibleForTesting
  int getChannelUsageCardinality() {
    synchronized (this.channelUsage) {
      return this.channelUsage.cardinality();
    }
  }

  @VisibleForTesting
  int getNumCurrentSingleUseTransactions() {
    return this.numCurrentSingleUseTransactions.get();
  }

  @Override
  @Nullable
  public String getChannelPrimeSessionName() {
    if (isClosed || !isValid()) {
      return null;
    }
    ApiFuture<SessionReference> future = multiplexedSessionReference.get();
    if (!future.isDone() || future.isCancelled()) {
      return null;
    }
    try {
      SessionReference session = Futures.getDone(future);
      return isClosed || !isValid() ? null : session.getName();
    } catch (CancellationException | ExecutionException e) {
      return null;
    }
  }

  void close() {
    boolean releaseChannelUsage = false;
    ApiFuture<SessionReference> currentSessionFuture = null;
    synchronized (this) {
      if (!this.isClosed) {
        this.isClosed = true;
        this.maintainer.stop();
        releaseChannelUsage = true;
        currentSessionFuture = this.multiplexedSessionReference.get();
      }
    }
    if (releaseChannelUsage) {
      // If a session creation or retry is currently in flight, fail it immediately so
      // transactions waiting on the closed client do not hang.
      if (currentSessionFuture instanceof SettableApiFuture && !currentSessionFuture.isDone()) {
        ((SettableApiFuture<SessionReference>) currentSessionFuture)
            .setException(newClosedException());
      }
      // The multiplexed session is no longer maintained, so this client must no longer be asked
      // for a session when priming dynamic channel pool channels.
      spanner.getRpc().unregisterChannelPrimeSessionSource(this);
      synchronized (CHANNEL_USAGE) {
        SharedChannelUsage sharedChannelUsage = CHANNEL_USAGE.get(this.spanner);
        if (sharedChannelUsage != null) {
          sharedChannelUsage.referenceCount--;
          if (sharedChannelUsage.referenceCount == 0) {
            CHANNEL_USAGE.remove(this.spanner);
          }
        }
      }
    }
  }

  @VisibleForTesting
  ApiFuture<SessionReference> getMultiplexedSessionFuture() {
    return this.multiplexedSessionReference.get();
  }

  @VisibleForTesting
  MultiplexedSessionMaintainer getMaintainer() {
    return this.maintainer;
  }

  @VisibleForTesting
  SessionReference getCurrentSessionReference() {
    try {
      return this.multiplexedSessionReference.get().get();
    } catch (ExecutionException executionException) {
      throw SpannerExceptionFactory.asSpannerException(executionException.getCause());
    } catch (InterruptedException interruptedException) {
      throw SpannerExceptionFactory.propagateInterrupt(interruptedException);
    }
  }

  /**
   * Returns true if the multiplexed session has been created. This client can be used before the
   * session has been created, and will in that case use a delayed transaction that contains a
   * future reference to the multiplexed session. The delayed transaction will block at the first
   * actual statement that is being executed (e.g. the first query that is sent to Spanner).
   */
  private boolean isMultiplexedSessionCreated() {
    return multiplexedSessionReference.get().isDone();
  }

  private DatabaseClient createMultiplexedSessionTransaction(boolean singleUse) {
    Preconditions.checkState(!isClosed, "This client has been closed");
    return isMultiplexedSessionCreated()
        ? createDirectMultiplexedSessionTransaction(singleUse)
        : createDelayedMultiplexSessionTransaction();
  }

  private MultiplexedSessionTransaction createDirectMultiplexedSessionTransaction(
      boolean singleUse) {
    try {
      int singleUseChannelHint =
          singleUse && !sessionClient.getSpanner().getOptions().isGrpcGcpExtensionEnabled()
              ? getSingleUseChannelHint()
              : NO_CHANNEL_HINT;
      return new MultiplexedSessionTransaction(
          this,
          tracer.getCurrentSpan(),
          // Getting the result of the SettableApiFuture that contains the multiplexed session will
          // also automatically propagate any error that happened during the creation of the
          // session, such as for example a DatabaseNotFound exception. We therefore do not need
          // any special handling of such errors.
          multiplexedSessionReference.get().get(),
          singleUseChannelHint,
          singleUse);
    } catch (ExecutionException executionException) {
      throw SpannerExceptionFactory.asSpannerException(executionException.getCause());
    } catch (InterruptedException interruptedException) {
      throw SpannerExceptionFactory.propagateInterrupt(interruptedException);
    }
  }

  private DelayedMultiplexedSessionTransaction createDelayedMultiplexSessionTransaction() {
    return new DelayedMultiplexedSessionTransaction(
        this, tracer.getCurrentSpan(), multiplexedSessionReference.get());
  }

  private int getSingleUseChannelHint() {
    if (this.numCurrentSingleUseTransactions.incrementAndGet() > this.numChannels) {
      return NO_CHANNEL_HINT;
    }
    synchronized (this.channelUsage) {
      // Get the first unused channel.
      int channel = this.channelUsage.nextClearBit(/* fromIndex= */ 0);
      // BitSet returns an index larger than its original size if all the bits are set.
      // This then means that all channels have already been assigned to single-use transactions,
      // and that we should not use a specific channel, but rather pick a random one.
      if (channel == this.numChannels) {
        return NO_CHANNEL_HINT;
      }
      this.channelUsage.set(channel);
      return channel;
    }
  }

  /**
   * Reads the {@link DatabaseMetadata} with a single query the first time that it is needed, and
   * caches it for the lifetime of this client. The metadata is not refreshed when the multiplexed
   * session is replaced. The supplier is replaced when a background load fails, so the next attempt
   * loads the metadata again.
   */
  private volatile AbstractLazyInitializer<DatabaseMetadata> databaseMetadataSupplier =
      newDatabaseMetadataSupplier();

  private AbstractLazyInitializer<DatabaseMetadata> newDatabaseMetadataSupplier() {
    return new AbstractLazyInitializer<DatabaseMetadata>() {
      @Override
      protected DatabaseMetadata initialize() {
        try (ResultSet resultSet = singleUse().executeQuery(DatabaseMetadata.STATEMENT)) {
          DatabaseMetadata databaseMetadata = DatabaseMetadata.fromResultSet(resultSet);
          // Also attach the metadata to the session here, so the session receives it when the
          // background load failed and a later call loads it.
          getCurrentSessionReference().setDatabaseMetadata(databaseMetadata);
          return databaseMetadata;
        }
      }

      @Override
      protected boolean shouldCacheError(Exception e) {
        return shouldCacheDialectError(e);
      }
    };
  }

  @Override
  public Dialect getDialect() {
    try {
      return databaseMetadataSupplier.get().getDialect();
    } catch (Exception exception) {
      throw SpannerExceptionFactory.asSpannerException(exception);
    }
  }

  Future<Dialect> getDialectAsync() {
    try {
      return MAINTAINER_SERVICE.submit(() -> databaseMetadataSupplier.get().getDialect());
    } catch (Exception exception) {
      throw SpannerExceptionFactory.asSpannerException(exception);
    }
  }

  @Override
  public IsolationLevel getDatabaseDefaultIsolationLevel() {
    try {
      return databaseMetadataSupplier.get().getDefaultIsolationLevel();
    } catch (Exception exception) {
      throw SpannerExceptionFactory.asSpannerException(exception);
    }
  }

  @Override
  @Nullable
  public String getDatabaseDefaultIsolationLevelValue() {
    try {
      return databaseMetadataSupplier.get().getDefaultIsolationLevelValue();
    } catch (Exception exception) {
      throw SpannerExceptionFactory.asSpannerException(exception);
    }
  }

  @Override
  public ReadLockMode getDatabaseDefaultReadLockMode() {
    try {
      return databaseMetadataSupplier.get().getDefaultReadLockMode();
    } catch (Exception exception) {
      throw SpannerExceptionFactory.asSpannerException(exception);
    }
  }

  /**
   * Reads the {@link DatabaseMetadata} in the background and attaches it to the given multiplexed
   * session, so read/write transactions on that session can resolve their effective isolation level
   * and read lock mode for Leader-Aware Routing decisions. Runs when a multiplexed session is
   * created or replaced, and only if Local Read-Your-Writes or dialect auto-detection is enabled.
   * Errors are ignored here: transactions keep routing to the leader until the metadata is
   * available. A failed load is retried in the background with {@link
   * #databaseMetadataRetrySettings}, and a later call to {@link #getDialect()} or similar loads the
   * metadata again.
   */
  private void attachDatabaseMetadataInBackground(SessionReference sessionReference) {
    SpannerOptions options = sessionClient.getSpanner().getOptions();
    if (options.isLocalReadYourWritesEnabled()
        || options.getSessionPoolOptions().isAutoDetectDialect()) {
      // Errors that are normally cached for the lifetime of the client are also retried, as their
      // cause can be fixed while the client is running.
      RetryingExecutor<DatabaseMetadata> executor =
          new ScheduledRetryingExecutor<>(
              new RetryAlgorithm<>(
                  new BasicResultRetryAlgorithm<DatabaseMetadata>() {
                    @Override
                    public boolean shouldRetry(Throwable error, DatabaseMetadata metadata) {
                      return error != null && !isClosed;
                    }
                  },
                  new ExponentialRetryAlgorithm(
                      databaseMetadataRetrySettings, NanoClock.getDefaultClock())),
              MAINTAINER_SERVICE);
      RetryingFuture<DatabaseMetadata> future =
          executor.createFuture(() -> attachDatabaseMetadata(sessionReference));
      future.setAttemptFuture(executor.submit(future));
    }
  }

  private DatabaseMetadata attachDatabaseMetadata(SessionReference sessionReference)
      throws Exception {
    try {
      DatabaseMetadata databaseMetadata = databaseMetadataSupplier.get();
      sessionReference.setDatabaseMetadata(databaseMetadata);
      return databaseMetadata;
    } catch (Exception exception) {
      // Do not keep a cached error, so the next attempt loads the metadata again.
      databaseMetadataSupplier = newDatabaseMetadataSupplier();
      throw exception;
    }
  }

  @Override
  public String getDatabaseRole() {
    return this.sessionClient.getSpanner().getOptions().getDatabaseRole();
  }

  @Override
  public Timestamp write(Iterable<Mutation> mutations) throws SpannerException {
    return createMultiplexedSessionTransaction(/* singleUse= */ false).write(mutations);
  }

  @Override
  public CommitResponse writeWithOptions(
      final Iterable<Mutation> mutations, final TransactionOption... options)
      throws SpannerException {
    return createMultiplexedSessionTransaction(/* singleUse= */ false)
        .writeWithOptions(mutations, options);
  }

  @Override
  public CommitResponse writeAtLeastOnceWithOptions(
      Iterable<Mutation> mutations, TransactionOption... options) throws SpannerException {
    return createMultiplexedSessionTransaction(/* singleUse= */ true)
        .writeAtLeastOnceWithOptions(mutations, options);
  }

  @Override
  public ServerStream<BatchWriteResponse> batchWriteAtLeastOnce(
      Iterable<MutationGroup> mutationGroups, TransactionOption... options)
      throws SpannerException {
    List<MutationGroup> materializedGroups = SessionImpl.materializeMutationGroups(mutationGroups);
    return createMultiplexedSessionTransaction(/* singleUse= */ false)
        .batchWriteAtLeastOnce(materializedGroups, options);
  }

  @Override
  public ReadContext singleUse() {
    return createMultiplexedSessionTransaction(/* singleUse= */ true).singleUse();
  }

  @Override
  public ReadContext singleUse(TimestampBound bound) {
    return createMultiplexedSessionTransaction(/* singleUse= */ true).singleUse(bound);
  }

  @Override
  public ReadOnlyTransaction singleUseReadOnlyTransaction() {
    return createMultiplexedSessionTransaction(/* singleUse= */ true)
        .singleUseReadOnlyTransaction();
  }

  @Override
  public ReadOnlyTransaction singleUseReadOnlyTransaction(TimestampBound bound) {
    return createMultiplexedSessionTransaction(/* singleUse= */ true)
        .singleUseReadOnlyTransaction(bound);
  }

  @Override
  public ReadOnlyTransaction readOnlyTransaction() {
    return readOnlyTransaction(TimestampBound.strong());
  }

  @Override
  public ReadOnlyTransaction readOnlyTransaction(ReadOnlyTransactionOption... options) {
    return readOnlyTransaction(TimestampBound.strong(), options);
  }

  @Override
  public ReadOnlyTransaction readOnlyTransaction(TimestampBound bound) {
    return readOnlyTransaction(
        bound, Options.beginTransactionOption(Options.BeginTransactionOption.EXPLICIT));
  }

  @Override
  public ReadOnlyTransaction readOnlyTransaction(
      TimestampBound bound, ReadOnlyTransactionOption... options) {
    return createMultiplexedSessionTransaction(/* singleUse= */ false)
        .readOnlyTransaction(bound, options);
  }

  @Override
  public TransactionRunner readWriteTransaction(TransactionOption... options) {
    return createMultiplexedSessionTransaction(/* singleUse= */ false)
        .readWriteTransaction(options);
  }

  @Override
  public TransactionManager transactionManager(TransactionOption... options) {
    return createMultiplexedSessionTransaction(/* singleUse= */ false).transactionManager(options);
  }

  @Override
  public AsyncRunner runAsync(TransactionOption... options) {
    return createMultiplexedSessionTransaction(/* singleUse= */ false).runAsync(options);
  }

  @Override
  public AsyncTransactionManager transactionManagerAsync(TransactionOption... options) {
    return createMultiplexedSessionTransaction(/* singleUse= */ false)
        .transactionManagerAsync(options);
  }

  @Override
  public long executePartitionedUpdate(Statement stmt, UpdateOption... options) {
    return createMultiplexedSessionTransaction(/* singleUse= */ false)
        .executePartitionedUpdate(stmt, options);
  }

  private static final long MAINTAINER_KEEP_ALIVE_TIME_SECONDS = 60L;

  /**
   * It is enough with one executor to maintain the multiplexed sessions in all the clients, as they
   * do not need to be updated often, and the maintenance task is light. The core pool size is set
   * to 1 to prevent continuous creating and tearing down threads, and to avoid high CPU usage when
   * running on Java 8 due to <a href="https://bugs.openjdk.org/browse/JDK-8129861">
   * https://bugs.openjdk.org/browse/JDK-8129861</a>. Remove-on-cancel and core-thread timeout are
   * enabled so cancelled tasks are purged immediately and the idle worker exits after 60 seconds
   * once all clients close, allowing the client's class loader to be garbage collected. While
   * clients remain active, the worker polls once per minute without exiting or churning threads.
   */
  private static final ScheduledThreadPoolExecutor MAINTAINER_SERVICE =
      createMaintainerService(MAINTAINER_KEEP_ALIVE_TIME_SECONDS, TimeUnit.SECONDS);

  /**
   * Creates the single-threaded maintainer executor with immediate task removal on cancel and idle
   * core-thread expiration.
   */
  @VisibleForTesting
  static ScheduledThreadPoolExecutor createMaintainerService(
      long keepAliveTime, TimeUnit timeUnit) {
    Preconditions.checkArgument(keepAliveTime > 0, "keepAliveTime must be > 0");
    Preconditions.checkNotNull(timeUnit, "timeUnit must not be null");
    ScheduledThreadPoolExecutor executor =
        new ScheduledThreadPoolExecutor(
            /* corePoolSize= */ 1,
            ThreadFactoryUtil.createVirtualOrPlatformDaemonThreadFactory(
                "multiplexed-session-maintainer", /* tryVirtual= */ false));
    executor.setRemoveOnCancelPolicy(true);
    // Keep-alive time must be set before enabling core-thread timeout on Java 8, where the default
    // keep-alive is 0 and allowCoreThreadTimeOut(true) otherwise throws IllegalArgumentException.
    executor.setKeepAliveTime(keepAliveTime, timeUnit);
    executor.allowCoreThreadTimeOut(true);
    return executor;
  }

  @VisibleForTesting
  static ScheduledThreadPoolExecutor getMaintainerService() {
    return MAINTAINER_SERVICE;
  }

  final class MultiplexedSessionMaintainer {
    private final Clock clock;

    private ScheduledFuture<?> scheduledFuture;

    MultiplexedSessionMaintainer(Clock clock) {
      this.clock = clock;
    }

    private synchronized void start() {
      // Schedule the maintainer to run once every ten minutes (by default).
      long loopFrequencyMillis =
          MultiplexedSessionDatabaseClient.this
              .sessionClient
              .getSpanner()
              .getOptions()
              .getSessionPoolOptions()
              .getMultiplexedSessionMaintenanceLoopFrequency()
              .toMillis();
      this.scheduledFuture =
          MAINTAINER_SERVICE.scheduleAtFixedRate(
              this::maintain, loopFrequencyMillis, loopFrequencyMillis, TimeUnit.MILLISECONDS);
    }

    private synchronized void stop() {
      if (this.scheduledFuture != null) {
        this.scheduledFuture.cancel(false);
      }
    }

    @VisibleForTesting
    synchronized ScheduledFuture<?> getScheduledFuture() {
      return this.scheduledFuture;
    }

    void maintain() {
      if (clock.instant().isAfter(expirationDate.get())) {
        sessionClient.asyncCreateMultiplexedSession(
            new SessionConsumer() {
              @Override
              public void onSessionReady(SessionImpl session) {
                synchronized (MultiplexedSessionDatabaseClient.this) {
                  if (isClosed) {
                    // The client was closed while the session was being refreshed. The refreshed
                    // session belongs to a client that no longer exists and is ignored.
                    return;
                  }
                  SessionReference sessionReference = session.getSessionReference();
                  multiplexedSessionReference.set(ApiFutures.immediateFuture(sessionReference));
                  attachDatabaseMetadataInBackground(sessionReference);
                  expirationDate.set(
                      clock
                          .instant()
                          .plus(MultiplexedSessionDatabaseClient.this.sessionExpirationDuration));
                }
              }

              @Override
              public void onSessionCreateFailure(Throwable t, int createFailureForSessionCount) {
                // ignore any errors during re-creation of the multiplexed session. This means that
                // we continue to use the session that has passed its expiration date for now, and
                // that a new attempt at creating a new session will be done in 10 minutes from now.
              }
            });
      }
    }
  }
}

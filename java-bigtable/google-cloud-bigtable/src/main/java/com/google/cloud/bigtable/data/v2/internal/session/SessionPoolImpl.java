/*
 * Copyright 2026 Google LLC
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

package com.google.cloud.bigtable.data.v2.internal.session;

import com.google.bigtable.v2.ClientConfiguration;
import com.google.bigtable.v2.CloseSessionRequest;
import com.google.bigtable.v2.CloseSessionRequest.CloseSessionReason;
import com.google.bigtable.v2.FeatureFlags;
import com.google.bigtable.v2.GoAwayResponse;
import com.google.bigtable.v2.LoadBalancingOptions;
import com.google.bigtable.v2.OpenSessionRequest;
import com.google.bigtable.v2.OpenSessionResponse;
import com.google.bigtable.v2.SessionClientConfiguration;
import com.google.bigtable.v2.TelemetryConfiguration;
import com.google.cloud.bigtable.data.v2.internal.api.Util;
import com.google.cloud.bigtable.data.v2.internal.channels.ChannelPool;
import com.google.cloud.bigtable.data.v2.internal.channels.SessionStream;
import com.google.cloud.bigtable.data.v2.internal.csm.Metrics;
import com.google.cloud.bigtable.data.v2.internal.csm.attributes.ClientInfo;
import com.google.cloud.bigtable.data.v2.internal.csm.tracers.DebugTagTracer;
import com.google.cloud.bigtable.data.v2.internal.middleware.ForwardingVRpc;
import com.google.cloud.bigtable.data.v2.internal.middleware.VRpc;
import com.google.cloud.bigtable.data.v2.internal.middleware.VRpc.VRpcResult;
import com.google.cloud.bigtable.data.v2.internal.session.Session.Listener;
import com.google.cloud.bigtable.data.v2.internal.session.Session.OpenParams;
import com.google.cloud.bigtable.data.v2.internal.session.Session.SessionState;
import com.google.cloud.bigtable.data.v2.internal.session.SessionList.SessionHandle;
import com.google.cloud.bigtable.data.v2.internal.session.VRpcDescriptor.SessionDescriptor;
import com.google.cloud.bigtable.data.v2.internal.util.ClientConfigurationManager;
import com.google.common.annotations.VisibleForTesting;
import com.google.common.base.Preconditions;
import com.google.common.base.Stopwatch;
import com.google.common.base.Ticker;
import com.google.protobuf.ByteString;
import com.google.protobuf.Message;
import io.grpc.CallOptions;
import io.grpc.Context;
import io.grpc.Deadline;
import io.grpc.Metadata;
import io.grpc.Status;
import io.grpc.protobuf.StatusProto;
import io.opentelemetry.context.Scope;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.locks.ReentrantLock;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.annotation.Nullable;
import javax.annotation.concurrent.GuardedBy;

public class SessionPoolImpl<OpenReqT extends Message> implements SessionPool<OpenReqT> {
  private static final Logger DEFAULT_LOGGER = Logger.getLogger(SessionPoolImpl.class.getName());
  private Logger logger = DEFAULT_LOGGER;

  private enum PoolState {
    NEW,
    STARTED,
    CLOSED
  }

  private static final int PROTOCOL_VERSION = 0;

  // Pool-wide polling granularity (matching the previous 100 ms cadence), intentionally decoupled
  // from SessionImpl.DEFAULT_HEARTBEAT_INTERVAL and per-session server-sent keep_alive so tuning
  // scan frequency does not change the fallback deadline and raising keep_alive does not widen
  // detection jitter to 1x-2x.
  @VisibleForTesting static final Duration HEARTBEAT_SCAN_INTERVAL = Duration.ofMillis(100);

  @VisibleForTesting static final Duration HEARTBEAT_LAG_GRACE_THRESHOLD = Duration.ofMillis(50);

  // Pool-wide lock. Replaces the previous `synchronized (this)` monitor. Kept as an explicit
  // ReentrantLock so the request-serving hot path can acquire it with a bounded timeout
  // (tryLock) instead of blocking forever. In production we observed a pool whose monitor had
  // no owner but many waiters (an orphaned monitor, e.g. after a thread died mid-critical-section
  // during native-thread OOM): every incoming RPC probe (hasSession/newCall) blocked on it
  // permanently, which piled up threads and shed 100% of traffic. With a ReentrantLock, a wedged
  // pool degrades to a bounded fast-fail on the request path rather than an unbounded hang.
  //
  // Reentrancy note: several internal callbacks (createSession, onSessionGoAway, ...) acquire the
  // lock while an outer critical section already holds it. ReentrantLock preserves the reentrant
  // semantics the old `synchronized` relied on.
  private final ReentrantLock poolLock = new ReentrantLock();

  // How long the request-serving hot path (hasSession/newCall/PendingVRpc.start) waits to acquire
  // the pool lock before giving up and degrading. Healthy critical sections are microseconds long,
  // so this is only ever exhausted when the pool is wedged; keeping it bounded turns a permanent
  // hang into a recoverable fast-fail.
  private static final long HOT_PATH_LOCK_TIMEOUT_MILLIS = 1000;

  private final Metrics metrics;
  private final FeatureFlags featureFlags;
  private final SessionPoolInfo info;
  private long sessionNum = 0;
  private final SessionFactory factory;
  private final SessionDescriptor<OpenReqT> descriptor;

  // Set once by start(), and read by both user & grpc threads
  private volatile OpenParams openParams;

  @GuardedBy("poolLock")
  private PoolState poolState = PoolState.NEW;

  @VisibleForTesting
  @GuardedBy("poolLock")
  final SessionList sessions;

  // Points to the ConcurrentHashMap.newKeySet() owned by SessionList so the heartbeat scanner can
  // iterate without holding poolLock.
  private final Set<SessionHandle> allSessions;

  @GuardedBy("poolLock")
  private final DynamicPicker picker;

  @GuardedBy("poolLock")
  private final PoolSizer poolSizer;

  // TODO: we need to close pendingVRpcs when deadline expires
  @GuardedBy("poolLock")
  private final Deque<PendingVRpc<?, ?>> pendingRpcs = new ArrayDeque<>();

  // Shared by every SessionImpl, PendingVRpc, AFE pruner, and retry-create-session in
  // this pool. One tick thread per Client (owned by Client); O(1) insert / O(1) cancel.
  private final BigtableTimer timer;

  // Executor for timer-scheduled pool maintenance bodies (AFE prune, retry-create-session,
  // deadline monitor). The timer's tick thread hands work here so it doesn't
  // run pool-lock-holding work inline.
  private final Executor backgroundExecutor;

  private final Ticker ticker;

  @GuardedBy("poolLock")
  private int consecutiveFailures = 0;

  @GuardedBy("poolLock")
  @Nullable
  private VRpcResult lastFailureResult = null;

  /**
   * When the client fallback to a non-session AFE session creation will return unimplemented
   * errors. In which case the requests should fallback to classic client instead of waiting for an
   * available session.
   */
  private volatile int consecutiveUnimplementedFailures = 0;

  // Self-rescheduling AFE-prune chain. Set by scheduleNextAfePrune; cancelled by close.
  @GuardedBy("poolLock")
  @Nullable
  private BigtableTimer.Timeout afeListPruneTimeout;

  // Self-rescheduling lock-free heartbeat-scan chain. Set by scheduleNextHeartbeatScan; cancelled
  // once the pool is closed and all sessions have drained.
  @GuardedBy("poolLock")
  @Nullable
  private BigtableTimer.Timeout heartbeatScanTimeout;

  private volatile long lastHeartbeatScanScheduledNanos;

  @GuardedBy("poolLock")
  private boolean closed = false;

  // Completed when this pool has been close()d AND every session has reached the CLOSED terminal
  // state. Drives Client.close()'s drain barrier so that listener.onClose tasks finish queueing
  // onto userCallbackExecutor before that executor is shut down.
  private final CompletableFuture<Void> drainedFuture = new CompletableFuture<>();

  @GuardedBy("poolLock")
  private BigtableTimer.Timeout retryCreateSessionTimeout = null;

  // TODO: get the max from ClientConfiguration
  @GuardedBy("poolLock")
  private final SessionCreationBudget budget;

  // Handles that reserved a session-creation budget slot in createSession() and have not yet
  // released it. A slot is released exactly once: as a success when the session reaches READY
  // (onSessionReady), or as a failure when the session terminates without ever becoming READY
  // (onSessionClose). Tracking the reservation on the handle -- instead of inferring it from the
  // close-time prevState -- is what makes the release exactly-once: a session that goes
  // STARTING -> WAIT_SERVER_CLOSE (e.g. a server GO_AWAY before the open handshake completes)
  // closes with prevState == WAIT_SERVER_CLOSE, which the abnormal-close branch skips, so the
  // prevState == STARTING check alone would leak the slot forever. SessionHandle uses identity
  // equality, so a plain HashSet keys on the handle instance.
  @GuardedBy("poolLock")
  private final Set<SessionHandle> sessionsHoldingBudget = new HashSet<>();

  private final ClientConfigurationManager configManager;
  private final ClientConfigurationManager.ListenerHandle configListenerHandle;

  private final DebugTagTracer debugTagTracer;

  // @SuppressWarnings("GuardedBy"): error-prone flags writes to @GuardedBy("poolLock") fields
  // (sessions, picker, poolSizer, pendingRpcs, budget, retryCreateSessionTimeout) inside the
  // constructor without holding the monitor. This is safe because the object is not yet published
  // to other threads — no external reference exists until the constructor returns.
  @SuppressWarnings("GuardedBy")
  public SessionPoolImpl(
      Metrics metrics,
      FeatureFlags featureFlags,
      ClientInfo clientInfo,
      ClientConfigurationManager configManager,
      ChannelPool channelPool,
      CallOptions callOptions,
      SessionDescriptor<OpenReqT> sessionDescriptor,
      String name,
      BigtableTimer timer,
      Executor backgroundExecutor) {
    this(
        metrics,
        featureFlags,
        clientInfo,
        configManager,
        channelPool,
        callOptions,
        sessionDescriptor,
        name,
        timer,
        backgroundExecutor,
        createInitialBudget(configManager.getClientConfiguration()));
  }

  // @SuppressWarnings("GuardedBy"): same rationale as the public constructor above.
  @SuppressWarnings("GuardedBy")
  @VisibleForTesting
  SessionPoolImpl(
      Metrics metrics,
      FeatureFlags featureFlags,
      ClientInfo clientInfo,
      ClientConfigurationManager configManager,
      ChannelPool channelPool,
      CallOptions callOptions,
      SessionDescriptor<OpenReqT> sessionDescriptor,
      String name,
      BigtableTimer timer,
      Executor backgroundExecutor,
      SessionCreationBudget budget) {
    this(
        metrics,
        featureFlags,
        clientInfo,
        configManager,
        channelPool,
        callOptions,
        sessionDescriptor,
        name,
        timer,
        backgroundExecutor,
        budget,
        Ticker.systemTicker());
  }

  // @SuppressWarnings("GuardedBy"): same rationale as the public constructor above.
  @SuppressWarnings("GuardedBy")
  @VisibleForTesting
  SessionPoolImpl(
      Metrics metrics,
      FeatureFlags featureFlags,
      ClientInfo clientInfo,
      ClientConfigurationManager configManager,
      ChannelPool channelPool,
      CallOptions callOptions,
      SessionDescriptor<OpenReqT> sessionDescriptor,
      String name,
      BigtableTimer timer,
      Executor backgroundExecutor,
      SessionCreationBudget budget,
      Ticker ticker) {
    this.metrics = metrics;
    this.featureFlags = featureFlags;
    this.info = SessionPoolInfo.create(clientInfo, sessionDescriptor, name);
    this.factory =
        new SessionFactory(channelPool, sessionDescriptor.getMethodDescriptor(), callOptions);
    this.descriptor = sessionDescriptor;
    // Timer is owned by the caller (typically Client) and shared across pools — do NOT stop it
    // in close().
    this.timer = timer;
    this.backgroundExecutor = backgroundExecutor;
    this.ticker = Preconditions.checkNotNull(ticker, "ticker");

    sessions = new SessionList();
    this.allSessions = sessions.getAllSessions();
    LoadBalancingOptions lbOptions =
        configManager
            .getClientConfiguration()
            .getSessionConfiguration()
            .getSessionPoolConfiguration()
            .getLoadBalancingOptions();
    picker = new DynamicPicker(sessions, lbOptions);
    poolSizer =
        new PoolSizer(
            sessions.getStats(),
            pendingRpcs::size,
            configManager
                .getClientConfiguration()
                .getSessionConfiguration()
                .getSessionPoolConfiguration());

    debugTagTracer = metrics.getDebugTagTracer();

    scheduleNextAfePrune();

    this.budget = budget;

    this.configManager = configManager;
    this.configListenerHandle =
        configManager.addListener(
            clientConfig -> clientConfig.getSessionConfiguration().getSessionPoolConfiguration(),
            newConfig -> {
              List<PendingVRpc<?, ?>> toCancel = new ArrayList<>();
              poolLock.lock();
              try {
                budget.updateConfig(newConfig);
                poolSizer.updateConfig(newConfig);
                picker.updateConfig(newConfig);
                if (poolSizer.isDisabled()) {
                  resetConsecutiveFailures();
                  if (retryCreateSessionTimeout != null) {
                    retryCreateSessionTimeout.cancel();
                    retryCreateSessionTimeout = null;
                  }
                  toCancel = popClosableRpcs();
                  CloseSessionRequest closeReq =
                      CloseSessionRequest.newBuilder()
                          .setReason(CloseSessionReason.CLOSE_SESSION_REASON_DOWNSIZE)
                          .setDescription("SessionPool configuration disabled")
                          .build();
                  for (SessionHandle handle : new ArrayList<>(sessions.getAllSessions())) {
                    handle.onSessionClosing();
                    handle.getSession().close(closeReq);
                  }
                } else if (poolState == PoolState.STARTED) {
                  while (poolSizer.getScaleDelta() > 0) {
                    if (!createSession(openParams)) {
                      break;
                    }
                  }
                }
              } finally {
                poolLock.unlock();
              }

              if (!toCancel.isEmpty()) {
                VRpcResult cancelResult =
                    VRpcResult.createRejectedError(
                        Status.UNAVAILABLE.withDescription("SessionPool configuration disabled"));
                for (PendingVRpc<?, ?> vrpc : toCancel) {
                  try {
                    vrpc.cancelWithResult(cancelResult);
                  } catch (Throwable t) {
                    logger.log(Level.WARNING, "Exception dispatching close to op executor", t);
                  }
                }
              }
            });

    // Heartbeat scanning is managed at the pool level via runHeartbeatScanAndReschedule, while
    // open-handshake and graceful-close (WAIT_SERVER_CLOSE) timeouts remain per-session in
    // SessionImpl (offloaded onto backgroundExecutor). Schedule last so throwing during listener
    // registration cannot leak the scan timer and all final fields are initialized first.
    scheduleNextHeartbeatScan();
  }

  @GuardedBy("poolLock")
  private void scheduleNextAfePrune() {
    if (closed) {
      return;
    }
    afeListPruneTimeout =
        timer.newTimeout(
            this::runAfePruneAndReschedule,
            backgroundExecutor,
            SessionList.SESSION_LIST_PRUNE_INTERVAL.toMillis(),
            TimeUnit.MILLISECONDS);
  }

  private void runAfePruneAndReschedule() {
    poolLock.lock();
    try {
      try {
        if (closed) {
          return;
        }
        sessions.prune();
      } catch (Throwable t) {
        logger.log(Level.WARNING, "AFE prune tick threw; continuing", t);
      } finally {
        scheduleNextAfePrune();
      }
    } finally {
      poolLock.unlock();
    }
  }

  @GuardedBy("poolLock")
  private void scheduleNextHeartbeatScan() {
    if (closed && sessions.getAllSessions().isEmpty()) {
      return;
    }
    // Record right before scheduling so scan duration is not counted as wakeup lag.
    lastHeartbeatScanScheduledNanos = ticker.read();
    heartbeatScanTimeout =
        timer.newTimeout(
            this::runHeartbeatScanAndReschedule,
            backgroundExecutor,
            HEARTBEAT_SCAN_INTERVAL.toMillis(),
            TimeUnit.MILLISECONDS);
  }

  @GuardedBy("poolLock")
  private void cancelHeartbeatScan() {
    if (heartbeatScanTimeout != null) {
      heartbeatScanTimeout.cancel();
      heartbeatScanTimeout = null;
    }
  }

  private void runHeartbeatScanAndReschedule() {
    try {
      long now = ticker.read();
      long lagNanos = (now - lastHeartbeatScanScheduledNanos) - HEARTBEAT_SCAN_INTERVAL.toNanos();
      if (lagNanos >= HEARTBEAT_LAG_GRACE_THRESHOLD.toNanos()) {
        logger.log(
            Level.FINE,
            () ->
                String.format(
                    "%s Skipping heartbeat scan due to wakeup lag of %d ms",
                    info.getLogName(), TimeUnit.NANOSECONDS.toMillis(lagNanos)));
        return;
      }
      for (SessionHandle handle : allSessions) {
        Session session = handle.getSession();
        if (session.isHeartbeatExpired(now)) {
          session.checkHeartbeatIfExpired();
        }
      }
    } catch (Throwable t) {
      logger.log(Level.WARNING, "Heartbeat scan tick threw; continuing", t);
    } finally {
      poolLock.lock();
      try {
        scheduleNextHeartbeatScan();
      } finally {
        poolLock.unlock();
      }
    }
  }

  @Override
  public SessionPoolInfo getInfo() {
    return info;
  }

  @Override
  public void close(CloseSessionRequest req) {
    configListenerHandle.close();

    List<PendingVRpc<?, ?>> toCancel;
    poolLock.lock();
    try {
      if (poolState == PoolState.CLOSED) {
        logger.fine(String.format("Tried to close a closed SessionPool %s", info.getLogName()));
        return;
      }
      logger.fine(String.format("Closing session pool %s for reason %s", info.getLogName(), req));

      poolState = PoolState.CLOSED;
      closed = true;

      toCancel = new ArrayList<>(pendingRpcs);
      pendingRpcs.clear();
      if (afeListPruneTimeout != null) {
        afeListPruneTimeout.cancel();
        afeListPruneTimeout = null;
      }
      if (retryCreateSessionTimeout != null) {
        retryCreateSessionTimeout.cancel();
        retryCreateSessionTimeout = null;
      }
      sessions.close(req);
      // If the pool had no sessions (or all closed inline above), stop the heartbeat scanner and
      // complete drainedFuture because onSessionClose will not run for them. Otherwise keep the
      // scanner running until the last session drains so in-flight vRPCs in CLOSING remain covered
      // until they reach WAIT_SERVER_CLOSE (where closeTimeout takes over).
      if (sessions.getAllSessions().isEmpty()) {
        cancelHeartbeatScan();
        drainedFuture.complete(null);
      }
    } finally {
      poolLock.unlock();
    }

    // cancelWithResult trampolines through ctx.getExecutor() — required because the public
    // cancel(String, Throwable) path asserts opExecutor affinity, but close() runs on the
    // caller thread.
    VRpcResult closeResult =
        VRpcResult.createRejectedError(
            Status.CANCELLED.withDescription("SessionPool closed: " + req));
    for (PendingVRpc<?, ?> pendingRpc : toCancel) {
      pendingRpc.cancelWithResult(closeResult);
    }
  }

  @Override
  public boolean awaitTerminated(Duration timeout) throws InterruptedException {
    try {
      drainedFuture.get(timeout.toNanos(), TimeUnit.NANOSECONDS);
      return true;
    } catch (TimeoutException e) {
      return false;
    } catch (ExecutionException e) {
      // drainedFuture is only completed via .complete(null), never .completeExceptionally —
      // a CancellationException would still be wrapped here. Treat as a bug.
      debugTagTracer.record(
          TelemetryConfiguration.Level.ERROR, "session_pool_drained_future_failed");
      throw new IllegalStateException("drainedFuture failed unexpectedly", e);
    }
  }

  @Override
  public void start(OpenReqT openReq, Metadata md) {
    poolLock.lock();
    try {
      Preconditions.checkState(poolState == PoolState.NEW);

      Metadata mergedMd = new Metadata();
      mergedMd.merge(md);
      mergedMd.merge(Util.composeMetadata(featureFlags, descriptor.extractHeaderParams(openReq)));

      openParams =
          OpenParams.create(
              mergedMd,
              OpenSessionRequest.newBuilder()
                  .setProtocolVersion(PROTOCOL_VERSION)
                  .setFlags(featureFlags)
                  .setConsecutiveFailedConnectionAttempts(
                      0) // will be updated each handshake attempt
                  .setRoutingCookie(ByteString.EMPTY) // set when each session is renegotiated
                  .setPayload(openReq.toByteString()) // will be set on start
                  .build());
      poolState = PoolState.STARTED; // TODO: maybe need a READY state as well?

      // Pre-start
      while (poolSizer.getScaleDelta() > 0) {
        if (!createSession(openParams)) {
          break;
        }
      }
    } finally {
      poolLock.unlock();
    }
  }

  private static SessionCreationBudget createInitialBudget(
      ClientConfiguration clientConfiguration) {
    SessionClientConfiguration.SessionPoolConfiguration sessionPoolConfig =
        clientConfiguration.getSessionConfiguration().getSessionPoolConfiguration();
    // Always use the config from the server. The budget should only be 0 when the
    // session load is 0.
    return SessionCreationBudget.create(
        sessionPoolConfig.getNewSessionCreationBudget(),
        SessionUtil.toJavaDuration(sessionPoolConfig.getNewSessionCreationPenalty()));
  }

  private int getMaxConsecutiveFailures(ClientConfigurationManager configManager) {
    return configManager
        .getClientConfiguration()
        .getSessionConfiguration()
        .getSessionPoolConfiguration()
        .getConsecutiveSessionFailureThreshold();
  }

  @GuardedBy("poolLock")
  private boolean createSession(OpenParams openParams) {
    if (!budget.tryReserveSession()) {
      debugTagTracer.record(TelemetryConfiguration.Level.WARN, "session_pool_no_budget");
      logger.fine(
          String.format(
              "Refusing to add a new session due to exhausted %s concurrent create session"
                  + " requests",
              budget.getMaxConcurrentRequest()));
      // Retry create session if we run out of budget. In the edge case where we get a new VRpc
      // after failing to create any sessions and exhausting all the budget, we'll retry session
      // creation once the budget becomes available so the VRpc still has a chance to succeed.
      maybeScheduleCreateSessionRetry();
      return false;
    }

    // Explicit create session streams in a detached context
    // We don't want to propagate the rpc deadline nor the trace context
    Context prevContext = Context.ROOT.attach();
    // Tracks the handle once registered so the catch below can tell whether the reservation was
    // ever bound to a handle (and therefore what cleanup is required).
    SessionHandle handle = null;
    try {
      try (Scope ignored = io.opentelemetry.context.Context.root().makeCurrent()) {

        // Build the metadata before registering the handle so the only step between newHandle and
        // session.start (whose own failures are handled by the session's abort path once the
        // listener is published) is the non-throwing sessionsHoldingBudget.add.
        Metadata localMd = new Metadata();
        localMd.merge(openParams.metadata());

        SessionStream stream = factory.createNew();
        Session session =
            new SessionImpl(
                metrics,
                Clock.systemUTC(),
                ticker,
                info,
                sessionNum++,
                stream,
                timer,
                backgroundExecutor);
        handle = sessions.newHandle(session);
        // Bind the budget reservation made by tryReserveSession() above to this handle so it is
        // released exactly once when the session becomes READY or terminates.
        sessionsHoldingBudget.add(handle);

        final SessionHandle startedHandle = handle;
        session.start(
            openParams.request(),
            localMd,
            new Listener() {
              @Override
              public void onReady(OpenSessionResponse msg) {
                SessionPoolImpl.this.onSessionReady(startedHandle, msg);
              }

              @Override
              public void onGoAway(GoAwayResponse msg) {
                SessionPoolImpl.this.onSessionGoAway(startedHandle, msg);
              }

              @Override
              public void onClose(SessionState prevState, Status status, Metadata trailers) {
                SessionPoolImpl.this.onSessionClose(startedHandle, prevState, status, trailers);
              }
            });
      }
      return true;
    } catch (RuntimeException | Error e) {
      // A synchronous failure here (e.g. factory.createNew, the SessionImpl constructor, or
      // metadata merge) means no terminal session callback will ever run for this reservation, so
      // the budget slot and any partially-registered handle would leak for the life of the pool.
      // Release the slot as a failure and unwind the handle ourselves. Note session.start's own
      // failures do NOT land here: it publishes the listener first and routes exceptions through
      // the session's abort path, which fires onClose -> onSessionClose (the normal release path).
      debugTagTracer.record(TelemetryConfiguration.Level.WARN, "session_create_failed");
      logger.log(Level.WARNING, "Failed to create session, releasing reserved budget", e);
      // If a handle was registered it owns the reservation via the set; otherwise the reservation
      // was never bound to a handle and must be released directly.
      if (handle == null || sessionsHoldingBudget.remove(handle)) {
        budget.onSessionCreationFailure();
      }
      if (handle != null) {
        sessions.removeUnstartedHandle(handle);
      }
      // Let the pool recover instead of running permanently short a session.
      maybeScheduleCreateSessionRetry();
      return false;
    } finally {
      Context.ROOT.detach(prevContext);
    }
  }

  @GuardedBy("poolLock")
  private void maybeScheduleCreateSessionRetry() {
    if (retryCreateSessionTimeout != null || poolSizer.isDisabled()) {
      return;
    }
    // This interval could be 0 or negative if nextAvailableBudget is now. In which case
    // we'll retry after 1 millisecond to avoid retrying in a busy loop.
    long retryIntervalMs =
        Duration.between(Instant.now(), budget.getNextAvailableBudget()).toMillis();
    if (retryIntervalMs < 1) {
      retryIntervalMs = 1;
    }
    retryCreateSessionTimeout =
        timer.newTimeout(
            () -> {
              poolLock.lock();
              try {
                retryCreateSessionTimeout = null;
                while (poolState != PoolState.CLOSED && poolSizer.getScaleDelta() > 0) {
                  if (!createSession(openParams)) {
                    break;
                  }
                }
              } finally {
                poolLock.unlock();
              }
            },
            backgroundExecutor,
            retryIntervalMs,
            TimeUnit.MILLISECONDS);
  }

  private void onSessionReady(SessionHandle handle, OpenSessionResponse ignored) {
    poolLock.lock();
    try {
      logger.log(
          Level.FINE,
          "Session {0} in state {1}",
          new Object[] {handle.getSession().getLogName(), handle.getSession().getState()});

      resetConsecutiveFailures();

      if (poolState != PoolState.STARTED) {
        logger.fine(
            String.format(
                "%s Session became ready after pool transitioned to %s, ignoring",
                handle.getSession().getLogName(), poolState));
        // The session will be closed as part of SessionList#close
        return;
      }
      handle.onSessionStarted();

      // Release the reservation as a success. Guarded by the set so we release exactly once even if
      // onSessionReady were ever delivered more than once.
      if (sessionsHoldingBudget.remove(handle)) {
        budget.onSessionCreationSuccess();
      }

      // handle pending rpcs
      tryDrainPendingRpcs();
    } finally {
      poolLock.unlock();
    }
  }

  private void onVRpcComplete(SessionHandle handle, Duration elapsed, VRpcResult result) {
    poolLock.lock();
    try {
      handle.onVRpcFinish(elapsed, result);
      afterRelease(handle);
    } finally {
      poolLock.unlock();
    }
  }

  // Called when a pending vRPC was drained but cancelled before it attached to a real call.
  // Mirrors onVRpcComplete; the handle reports no latency because nothing ran on it.
  private void onPendingVRpcCancelled(SessionHandle handle) {
    poolLock.lock();
    try {
      handle.onPendingVRpcCancelled();
      afterRelease(handle);
    } finally {
      poolLock.unlock();
    }
  }

  @GuardedBy("poolLock")
  private void afterRelease(SessionHandle handle) {
    // pool is shutting down, dont try to drain vrpcs
    if (poolState != PoolState.STARTED) {
      return;
    }
    // Session is shutting down, don't try to drain vrpcs
    if (handle.getSession().getState() != SessionState.READY) {
      return;
    }
    tryDrainPendingRpcs();
  }

  private void onSessionGoAway(SessionHandle handle, GoAwayResponse msg) {
    poolLock.lock();
    try {
      handle.onSessionClosing();
      if (poolState == PoolState.CLOSED) {
        return;
      }

      // If the session received refresh config or pool requires a replacement, keep the current
      // session and request a replacement.
      // TODO: remove the check on if the open params is updated. In the future, server should
      // broadcast session refresh config to all the sessions that needs reconnect and client
      // just need to recreate sessions when pool sizer requries a replacement.
      if (!poolSizer.isDisabled()
          && (handle.getSession().isOpenParamsUpdated() || poolSizer.handleGoAway(msg))) {
        logger.fine(
            String.format(
                "Adding new session to replace a going away session %s",
                handle.getSession().getLogName()));
        createSession(handle.getSession().getOpenParams());
      }
    } finally {
      poolLock.unlock();
    }
  }

  private void onSessionClose(
      SessionHandle handle, SessionState prevState, Status status, Metadata trailers) {

    List<PendingVRpc<?, ?>> toBeClosed = new ArrayList<>();
    VRpcResult failureResult = null;

    poolLock.lock();
    try {
      // Release the budget reservation FIRST, before any code below that can throw. This is the
      // session's terminal callback, so there is no later backstop: if the reservation is not
      // released here it leaks forever. In particular handle.onSessionClosed(prevState) below can
      // throw (e.g. IllegalStateException on an unexpected NEW / double-CLOSED prevState), which
      // would otherwise strand the slot -- the same leak this fix exists to prevent.
      //
      // Release as a failure if this session still holds a slot, i.e. it terminated without ever
      // reaching READY; sessions that reached READY were already removed from the set in
      // onSessionReady, so this never double-releases. Keying off the reservation instead of the
      // close-time prevState is also what covers the STARTING -> WAIT_SERVER_CLOSE (GO_AWAY) path
      // that the abnormal-close branch below skips.
      if (sessionsHoldingBudget.remove(handle)) {
        budget.onSessionCreationFailure();
      }

      logger.fine(
          String.format("Removing closed session from pool %s", handle.getSession().getLogName()));

      handle.onSessionClosed(prevState);

      // If the pool is closed then there is nothing else to do
      // dont need to create a replacement session and pending vRpcs get cleaned up in close()
      if (poolState == PoolState.CLOSED) {
        // Cancel the heartbeat scanner and signal awaitTerminated() once the last session drains.
        if (sessions.getAllSessions().isEmpty()) {
          cancelHeartbeatScan();
          drainedFuture.complete(null);
        }
        return;
      }

      // Handle abnormal close. This can happen if the Session was aborted due to underlying stream
      // termination
      if (prevState != SessionState.WAIT_SERVER_CLOSE) {
        // Only count failures during STARTING against the consecutive failure budget.
        // Drops of established READY sessions (e.g. heartbeat misses) are transport failures
        // rather than session establishment failures and should not fail pending vRPCs.
        if (prevState == SessionState.STARTING) {
          consecutiveFailures++;
          lastFailureResult = createConsecutiveFailureResult(status, trailers);
          if (status.getCode() == Status.Code.UNIMPLEMENTED) {
            consecutiveUnimplementedFailures++;
          } else {
            consecutiveUnimplementedFailures = 0;
          }
          // TODO: decide if max consecutive failures should be capped per client
          if (isFailingWithNoEstablishedSessions()) {
            failureResult = lastFailureResult;
            toBeClosed = popClosableRpcs();
          }
        }

        // Budget release for STARTING-phase closes is handled above via sessionsHoldingBudget,
        // which also covers the STARTING -> WAIT_SERVER_CLOSE (GO_AWAY) path this branch skips.

        // TODO: backoff creating a new session when consecutive failures > max?
        if (poolSizer.handleSessionClose(StatusProto.fromStatusAndTrailers(status, trailers))) {
          logger.fine(
              String.format(
                  "Replacing abnormally closed session %s", handle.getSession().getLogName()));
          createSession(openParams.withIncrementedAttempts());
        }
      }
    } finally {
      poolLock.unlock();
    }

    if (!toBeClosed.isEmpty()) {
      // vRPCs failing with consecutive failures should fail
      for (PendingVRpc<?, ?> vrpc : toBeClosed) {
        try {
          vrpc.cancelWithResult(failureResult);
        } catch (Throwable t) {
          logger.log(Level.WARNING, "Exception dispatching close to op executor", t);
        }
      }
    }
  }

  @GuardedBy("poolLock")
  private void resetConsecutiveFailures() {
    consecutiveFailures = 0;
    lastFailureResult = null;
    consecutiveUnimplementedFailures = 0;
  }

  @GuardedBy("poolLock")
  private boolean hasEstablishedSession() {
    return sessions.getStats().getReadyCount() + sessions.getStats().getInUseCount() > 0;
  }

  @GuardedBy("poolLock")
  private boolean isFailingWithNoEstablishedSessions() {
    return consecutiveFailures >= getMaxConsecutiveFailures(configManager)
        && lastFailureResult != null
        && !hasEstablishedSession();
  }

  private static VRpcResult createConsecutiveFailureResult(
      Status status, @Nullable Metadata trailers) {
    Status errorStatus = status.isOk() ? Status.UNAVAILABLE : Status.fromCode(status.getCode());
    return VRpcResult.createRejectedError(
        errorStatus.withDescription(
            String.format(
                "Session failed with consecutive failures. Most recent server status: %s,"
                    + " metadata: %s.",
                status, trailers)));
  }

  @GuardedBy("poolLock")
  private void tryDrainPendingRpcs() {
    while (!pendingRpcs.isEmpty()) {
      Optional<SessionHandle> handle = picker.pickSession();
      if (!handle.isPresent()) {
        break;
      }
      PendingVRpc<?, ?> rpc = pendingRpcs.removeFirst();
      rpc.drainTo(handle.get());
    }
  }

  @GuardedBy("poolLock")
  private List<PendingVRpc<?, ?>> popClosableRpcs() {
    List<PendingVRpc<?, ?>> toBeClosed = new ArrayList<>();
    Iterator<PendingVRpc<?, ?>> iter = pendingRpcs.iterator();
    while (iter.hasNext()) {
      PendingVRpc<?, ?> vrpc = iter.next();
      iter.remove();
      toBeClosed.add(vrpc);
    }
    return toBeClosed;
  }

  @Override
  // @SuppressWarnings("GuardedBy"): error-prone can't see that the guarded fields are only touched
  // inside the tryLock()-guarded region. Bounded acquisition on the request hot path; see poolLock.
  @SuppressWarnings("GuardedBy")
  public <ReqT extends Message, RespT extends Message> VRpc<ReqT, RespT> newCall(
      VRpcDescriptor<?, ReqT, RespT> desc) {
    if (!tryAcquireHotPathLock()) {
      // The pool lock is wedged. Degrade to a pending call instead of blocking the caller forever;
      // PendingVRpc.start() will re-attempt the bounded acquisition and fast-fail if still wedged.
      return new PendingVRpc<>(desc);
    }
    try {
      Optional<SessionHandle> handle = picker.pickSession();
      if (handle.isPresent()) {
        return newRealCall(desc, handle.get());
      }
      if (logger.isLoggable(Level.FINE)) {
        logger.fine(
            String.format(
                "%s Creating new rpc as pending, numPending: %d, %s",
                info.getLogName(), pendingRpcs.size(), sessions.getStats()));
      }
      return new PendingVRpc<>(desc);
    } finally {
      poolLock.unlock();
    }
  }

  // Acquire the pool lock with a bounded timeout for the request-serving hot path. Returns false if
  // the lock could not be acquired within HOT_PATH_LOCK_TIMEOUT_MILLIS (i.e. the pool is wedged) or
  // the caller was interrupted. Callers that get false MUST degrade instead of accessing guarded
  // state, and MUST NOT call poolLock.unlock().
  private boolean tryAcquireHotPathLock() {
    // Fast path: the uncontended lock is acquired immediately and, unlike the timed tryLock below,
    // WITHOUT throwing if the calling thread already has its interrupt flag set. This preserves the
    // old `synchronized` behavior for the common healthy case — a pre-existing interrupt (e.g. on a
    // reused worker thread) must not be mistaken for a wedged pool, which would spuriously shed
    // traffic and, via the interrupt re-assertion below, poison every later call on that thread.
    if (poolLock.tryLock()) {
      return true;
    }
    boolean locked = false;
    try {
      locked = poolLock.tryLock(HOT_PATH_LOCK_TIMEOUT_MILLIS, TimeUnit.MILLISECONDS);
    } catch (InterruptedException e) {
      // Preserve interrupt status for the caller; treat as a failed (degraded) acquisition.
      Thread.currentThread().interrupt();
    }
    if (!locked) {
      debugTagTracer.record(TelemetryConfiguration.Level.ERROR, "session_pool_lock_timeout");
    }
    return locked;
  }

  private <ReqT extends Message, RespT extends Message> VRpc<ReqT, RespT> newRealCall(
      VRpcDescriptor<?, ReqT, RespT> desc, SessionHandle handle) {

    return new ForwardingVRpc<ReqT, RespT>(handle.getSession().newCall(desc)) {
      @Override
      public void start(ReqT req, VRpcCallContext ctx, VRpcListener<RespT> listener) {
        final Stopwatch stopwatch = Stopwatch.createStarted();
        super.start(
            req,
            ctx,
            new ForwardListener<RespT>(listener) {
              @Override
              public void onClose(VRpcResult result) {
                SessionPoolImpl.this.onVRpcComplete(handle, stopwatch.elapsed(), result);
                super.onClose(result);
              }
            });
      }
    };
  }

  // Used in the shim layer for fallback decisions. Called on every RPC and we're ok with seeing
  // slightly outdated value.
  @Override
  public int getConsecutiveUnimplementedFailures() {
    return consecutiveUnimplementedFailures;
  }

  // Used in the shim layer for fallback decisions. Called on every RPC.
  @Override
  // @SuppressWarnings("GuardedBy"): sessions is only read inside the tryLock()-guarded region.
  @SuppressWarnings("GuardedBy")
  public boolean hasSession() {
    if (!tryAcquireHotPathLock()) {
      // Treat a wedged pool as "no session available" rather than blocking on the pool lock
      // forever.
      // Note: the shim's routing OR (unimplementedFailures < MAX || hasSession()) means returning
      // false here does not by itself force the classic path; the wedge protection that matters is
      // newCall()/PendingVRpc.start() fast-failing with a retriable UNAVAILABLE.
      return false;
    }
    try {
      return hasEstablishedSession();
    } finally {
      poolLock.unlock();
    }
  }

  class PendingVRpc<ReqT extends Message, RespT extends Message> implements VRpc<ReqT, RespT> {
    private final VRpcDescriptor<?, ReqT, RespT> desc;

    private ReqT req;
    private VRpcCallContext ctx;
    private VRpcListener<RespT> listener;

    private boolean isCancelled = false;
    private VRpc<ReqT, RespT> realCall;

    private BigtableTimer.Timeout deadlineTimeout;

    public PendingVRpc(VRpcDescriptor<?, ReqT, RespT> desc) {
      this.desc = desc;
    }

    @Override
    // @SuppressWarnings("GuardedBy"): guarded state is only touched inside the tryLock()-guarded
    // region. Bounded acquisition on the request hot path; see poolLock.
    @SuppressWarnings("GuardedBy")
    public void start(ReqT req, VRpcCallContext ctx, VRpcListener<RespT> listener) {
      Preconditions.checkState(this.req == null, "request is already started");
      Preconditions.checkNotNull(req, "request can't be null");
      Preconditions.checkNotNull(ctx, "ctx can't be null");
      Preconditions.checkNotNull(listener, "listener can't be null");

      this.req = req;
      this.ctx = ctx;
      this.listener = listener;

      if (!tryAcquireHotPathLock()) {
        // The pool lock is wedged. Fast-fail this call with UNAVAILABLE (uncommitted, so it stays
        // retriable) instead of blocking the caller thread forever. Mark it terminal inside the
        // op-executor (which owns isCancelled) so a subsequent cancel() is a no-op rather than
        // delivering a second onClose.
        VRpcResult result =
            VRpcResult.createUncommitedError(
                Status.UNAVAILABLE.withCause(
                    new IllegalStateException("SessionPool lock unavailable (pool wedged)")));
        ctx.getExecutor()
            .execute(
                () -> {
                  if (isCancelled) return;
                  isCancelled = true;
                  listener.onClose(result);
                });
        return;
      }
      try {
        if (SessionPoolImpl.this.poolState != PoolState.STARTED) {
          VRpcResult result =
              VRpcResult.createUncommitedError(
                  Status.UNAVAILABLE.withCause(new IllegalStateException("SessionPool is closed")));
          ctx.getExecutor().execute(() -> listener.onClose(result));
          return;
        }
        if (poolSizer.isDisabled()) {
          VRpcResult result =
              VRpcResult.createRejectedError(
                  Status.UNAVAILABLE.withDescription("SessionPool configuration disabled"));
          ctx.getExecutor()
              .execute(
                  () -> {
                    if (isCancelled) return;
                    isCancelled = true;
                    listener.onClose(result);
                  });
          return;
        }
        if (isFailingWithNoEstablishedSessions()) {
          cancelWithResult(lastFailureResult);
          return;
        }
        // Only arm the deadline monitor after we've committed to queueing; otherwise the
        // fast-fail early return above would leak a timer that fires later and emits a phantom
        // tracer.onAttemptFinish on the Active state's stale listener.
        this.deadlineTimeout = monitorDeadline(ctx.getOperationInfo().getDeadline());
        pendingRpcs.add(this);

        if (logger.isLoggable(Level.FINE)) {
          logger.fine(
              String.format(
                  "starting pending call, numPending: %d, %s",
                  pendingRpcs.size(), sessions.getStats()));
        }

        if (poolSizer.handleNewCall()) {
          logger.fine(
              String.format("Adding session to handle incoming vrpc %s", info.getLogName()));
          createSession(openParams);
        }

        tryDrainPendingRpcs();
      } finally {
        poolLock.unlock();
      }
    }

    @Override
    public void cancel(@Nullable String message, @Nullable Throwable cause) {
      Status status = Status.CANCELLED;
      if (message != null) {
        status = status.withDescription(message);
      }
      if (cause != null) {
        status = status.withCause(cause);
      }
      cancel(status, false);
    }

    // cancel() and drainTo() are sequenced via ctx.getExecutor() (a per-op SerializingExecutor),
    // so isCancelled and realCall are owned exclusively by that executor — no pool lock needed.
    // @SuppressWarnings("GuardedBy"): pendingRpcs is only touched inside the tryLock()-guarded
    // region below.
    @SuppressWarnings("GuardedBy")
    private void cancel(Status status, boolean onlyCancelPendingCall) {
      if (deadlineTimeout != null) {
        deadlineTimeout.cancel();
      }
      // The eager removal is only an optimization to skip a wasted session pick in
      // tryDrainPendingRpcs.
      // Use the bounded hot-path acquisition instead of a blocking lock(): this runs on a callback
      // (op-executor) thread, and an orphaned/wedged poolLock would otherwise park that thread
      // forever
      // — the exact thread pile-up that wedged pods in production. If we can't get the lock, skip
      // the
      // removal; drainTo()'s isCancelled guard is the correctness backstop (it releases the session
      // via onPendingVRpcCancelled instead of starting the real call). See poolLock.
      if (tryAcquireHotPathLock()) {
        try {
          pendingRpcs.remove(this); // eager removal; no-op if already drained
        } finally {
          poolLock.unlock();
        }
      }
      ctx.getExecutor()
          .execute(
              () -> {
                if (isCancelled) return;
                isCancelled = true;
                if (realCall != null) {
                  if (!onlyCancelPendingCall) {
                    realCall.cancel(status.getDescription(), status.getCause());
                  }
                } else {
                  listener.onClose(VRpcResult.createRejectedError(status));
                }
              });
    }

    void cancelWithResult(VRpcResult result) {
      if (deadlineTimeout != null) {
        deadlineTimeout.cancel();
      }
      ctx.getExecutor()
          .execute(
              () -> {
                if (isCancelled) return;
                isCancelled = true;
                listener.onClose(result);
              });
    }

    @Override
    public boolean isDone() {
      // realCall set in drainTo's lambda; once we hand off, it's the source of truth.
      // Pre-handoff, isCancelled tracks our own terminal state.
      return realCall != null ? realCall.isDone() : isCancelled;
    }

    @Override
    public void requestNext() {
      if (realCall != null) {
        realCall.requestNext();
        return;
      }
      throw new IllegalStateException("requestNext can't be called until data has been received");
    }

    private void drainTo(SessionHandle handle) {
      if (deadlineTimeout != null) {
        deadlineTimeout.cancel();
      }
      ctx.getExecutor()
          .execute(
              () -> {
                if (isCancelled) {
                  SessionPoolImpl.this.onPendingVRpcCancelled(handle);
                  return;
                }
                realCall = newRealCall(desc, handle);
                realCall.start(req, ctx, listener);
              });
    }

    private VRpcListener<RespT> getListener() {
      return listener;
    }

    private BigtableTimer.Timeout monitorDeadline(Deadline deadline) {
      // Body runs on backgroundExecutor (off the tick thread). onlyCancelPendingCall=true avoids
      // racing with a user cancel that already attached a real call.
      return timer.newTimeout(
          () ->
              cancel(
                  Status.DEADLINE_EXCEEDED.withDescription("Deadline exceeded waiting for session"),
                  true),
          backgroundExecutor,
          deadline.timeRemaining(TimeUnit.NANOSECONDS),
          TimeUnit.NANOSECONDS);
    }
  }
}

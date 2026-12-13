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

package com.google.cloud.grpc.fallback;

import static com.google.common.base.Preconditions.checkNotNull;
import static java.util.concurrent.TimeUnit.MILLISECONDS;
import static java.util.concurrent.TimeUnit.NANOSECONDS;

import com.google.common.annotations.VisibleForTesting;
import io.grpc.CallOptions;
import io.grpc.Channel;
import io.grpc.ClientCall;
import io.grpc.ClientInterceptor;
import io.grpc.ClientInterceptors;
import io.grpc.ConnectivityState;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import io.grpc.MethodDescriptor;
import io.grpc.Status;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.LongSupplier;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.annotation.Nullable;

/**
 * A {@link ManagedChannel} that fails over from a primary channel to a fallback channel based on
 * observed error rates and optionally recovers per channel after successful primary probes.
 *
 * <p>Lock order: {@code GcpFallbackState} -&gt; {@code GcpFallbackChannel}. Never acquire {@code
 * fallbackState}'s monitor while holding {@code this} monitor.
 */
public class GcpFallbackChannel extends ManagedChannel {
  private static final Logger logger = Logger.getLogger(GcpFallbackChannel.class.getName());
  static final String INIT_FAILURE_REASON = "init failure";
  private final GcpFallbackChannelOptions options;
  // Primary channel that was provided in constructor.
  @Nullable private final ManagedChannel primaryDelegateChannel;
  // Fallback channel that was provided in constructor. Kept warm while routing on primary so
  // failover can happen immediately without connection setup latency.
  @Nullable private final ManagedChannel fallbackDelegateChannel;
  // Wrapped fallback channel to be used for RPCs.
  private final Channel fallbackChannel;
  private final GcpFallbackState fallbackState;
  private final boolean ownsFallbackState;
  private final GcpFallbackOpenTelemetry openTelemetry;
  private LongSupplier nanoTimeSupplier = System::nanoTime;

  private volatile boolean channelInFallback = false;
  private volatile long channelFallbackEpoch = 0;
  private long primaryProbeSuccesses = 0;
  private long firstPrimaryProbeSuccessNanos = 0;
  private long currentPrimaryProbeDelayMillis = 0;
  private long primaryProbeScheduleSeq = 0;
  private String lastPrimaryProbeFailureReason = "";
  private final Set<Runnable> stateChangeCallbacks = new HashSet<>();
  private volatile boolean isShutdown = false;

  private volatile ScheduledFuture<?> primaryProbeFuture = null;
  private volatile ScheduledFuture<?> fallbackProbeFuture = null;

  public GcpFallbackChannel(
      GcpFallbackChannelOptions options,
      ManagedChannel primaryChannel,
      ManagedChannel fallbackChannel) {
    this(options, primaryChannel, fallbackChannel, null);
  }

  public GcpFallbackChannel(
      GcpFallbackChannelOptions options,
      ManagedChannelBuilder<?> primaryChannelBuilder,
      ManagedChannelBuilder<?> fallbackChannelBuilder) {
    this(options, primaryChannelBuilder, fallbackChannelBuilder, null);
  }

  @VisibleForTesting
  GcpFallbackChannel(
      GcpFallbackChannelOptions options,
      ManagedChannelBuilder<?> primaryChannelBuilder,
      ManagedChannelBuilder<?> fallbackChannelBuilder,
      ScheduledExecutorService execService) {
    checkNotNull(options);
    checkNotNull(primaryChannelBuilder);
    checkNotNull(fallbackChannelBuilder);
    this.options = options;
    if (options.getSharedState() != null) {
      this.fallbackState = options.getSharedState();
      this.ownsFallbackState = false;
    } else {
      this.fallbackState =
          execService != null ? new GcpFallbackState(execService) : new GcpFallbackState();
      this.ownsFallbackState = true;
    }
    if (options.getGcpOpenTelemetry() != null) {
      this.openTelemetry = options.getGcpOpenTelemetry();
    } else {
      this.openTelemetry = GcpFallbackOpenTelemetry.newBuilder().build();
    }
    ManagedChannel primaryChannel = null;
    try {
      primaryChannel = primaryChannelBuilder.build();
    } catch (Exception e) {
      logger.warning(
          String.format(
              "Primary channel initialization failed: %s. Will use fallback channel.",
              e.getMessage()));
    }
    primaryDelegateChannel = primaryChannel;

    ManagedChannel fallbackChannel = null;
    try {
      fallbackChannel = fallbackChannelBuilder.build();
    } catch (Exception e) {
      if (primaryChannel == null) {
        throw new RuntimeException(
            "Both primary and fallback channels initialization failed: " + e.getMessage(), e);
      }

      logger.warning(
          String.format(
              "Fallback channel initialization failed: %s. Will use only the primary channel.",
              e.getMessage()));
    }
    fallbackDelegateChannel = fallbackChannel;

    if (fallbackDelegateChannel != null) {
      this.fallbackChannel =
          ClientInterceptors.intercept(
              fallbackDelegateChannel, new MonitoringInterceptor(this::processFallbackStatusCode));
    } else {
      this.fallbackChannel = null;
    }

    fallbackState.getOrCreateExecutorService(options, execService);
    init();
  }

  @VisibleForTesting
  GcpFallbackChannel(
      GcpFallbackChannelOptions options,
      ManagedChannel primaryChannel,
      ManagedChannel fallbackChannel,
      ScheduledExecutorService execService) {
    checkNotNull(options);
    checkNotNull(primaryChannel);
    checkNotNull(fallbackChannel);
    this.options = options;
    if (options.getSharedState() != null) {
      this.fallbackState = options.getSharedState();
      this.ownsFallbackState = false;
    } else {
      this.fallbackState =
          execService != null ? new GcpFallbackState(execService) : new GcpFallbackState();
      this.ownsFallbackState = true;
    }
    fallbackState.getOrCreateExecutorService(options, execService);
    if (options.getGcpOpenTelemetry() != null) {
      this.openTelemetry = options.getGcpOpenTelemetry();
    } else {
      this.openTelemetry = GcpFallbackOpenTelemetry.newBuilder().build();
    }
    primaryDelegateChannel = primaryChannel;
    fallbackDelegateChannel = fallbackChannel;
    ClientInterceptor fallbackMonitorInterceptor =
        new MonitoringInterceptor(this::processFallbackStatusCode);
    this.fallbackChannel =
        ClientInterceptors.intercept(fallbackDelegateChannel, fallbackMonitorInterceptor);
    init();
  }

  public boolean isInFallbackMode() {
    return (channelInFallback && fallbackChannel != null) || primaryDelegateChannel == null;
  }

  @VisibleForTesting
  GcpFallbackState getFallbackState() {
    return fallbackState;
  }

  @VisibleForTesting
  synchronized long getPrimaryProbeSuccesses() {
    return primaryProbeSuccesses;
  }

  @VisibleForTesting
  synchronized void setNanoTimeSupplier(LongSupplier nanoTimeSupplier) {
    this.nanoTimeSupplier = checkNotNull(nanoTimeSupplier);
  }

  private synchronized void registerStateChangeCallback(Runnable callback) {
    if (!isShutdown) {
      stateChangeCallbacks.add(callback);
    }
  }

  private synchronized void unregisterStateChangeCallback(Runnable callback) {
    stateChangeCallbacks.remove(callback);
  }

  /** Caller must hold {@code synchronized (this)}. */
  private List<Runnable> snapshotAndClearCallbacks() {
    List<Runnable> callbacks = new ArrayList<>(stateChangeCallbacks);
    stateChangeCallbacks.clear();
    return callbacks;
  }

  static void runStateChangeCallbacks(@Nullable List<Runnable> callbacks) {
    if (callbacks == null) {
      return;
    }
    for (Runnable callback : callbacks) {
      try {
        callback.run();
      } catch (Throwable e) {
        logger.log(Level.WARNING, "State change callback failed unexpectedly", e);
      }
    }
  }

  /**
   * Transitions this channel into fallback mode for the given {@code epoch} and returns any pending
   * state-change callbacks to be invoked by the caller outside locks. Returns {@code null} if this
   * channel did not transition (already in fallback mode, shut down, or has no fallback channel).
   */
  @Nullable
  List<Runnable> markFallbackMode(long epoch) {
    if (fallbackChannel == null) {
      return null;
    }
    synchronized (this) {
      if (isShutdown) {
        return null;
      }
      boolean wasInFallback = channelInFallback;
      // Write channelInFallback before channelFallbackEpoch so newCall() (which reads
      // channelFallbackEpoch before checking isInFallbackMode()) cannot tag a pre-fallback primary
      // RPC with the new epoch.
      channelInFallback = true;
      channelFallbackEpoch = epoch;
      primaryProbeSuccesses = 0;
      firstPrimaryProbeSuccessNanos = 0;
      lastPrimaryProbeFailureReason = "";
      if (isPrimaryProbeBackoffEnabled()) {
        currentPrimaryProbeDelayMillis = options.getPrimaryProbingInterval().toMillis();
      }
      return wasInFallback ? null : snapshotAndClearCallbacks();
    }
  }

  /**
   * Atomically commits recovery for {@code probeEpoch} and returns pending state-change callbacks
   * to run outside locks, or {@code null} if this channel cannot recover (shut down, not in
   * fallback, or epoch mismatch).
   *
   * <p>Lock order: callers must hold {@code synchronized (fallbackState)} before invoking this
   * method, which acquires {@code synchronized (this)}.
   */
  @Nullable
  synchronized List<Runnable> completeRecovery(long probeEpoch) {
    if (isShutdown || !channelInFallback || channelFallbackEpoch != probeEpoch) {
      return null;
    }
    primaryProbeSuccesses = 0;
    firstPrimaryProbeSuccessNanos = 0;
    channelInFallback = false;
    if (isPrimaryProbeBackoffEnabled()) {
      currentPrimaryProbeDelayMillis = options.getPrimaryProbingInterval().toMillis();
    }
    return snapshotAndClearCallbacks();
  }

  @VisibleForTesting
  void recordPrimaryProbeResult(boolean success) {
    long currentEpoch;
    long probeStartNanos;
    synchronized (this) {
      currentEpoch = channelFallbackEpoch;
      probeStartNanos = nanoTimeSupplier.getAsLong();
    }
    recordPrimaryProbeResult(success, /* failureReason= */ null, currentEpoch, probeStartNanos);
  }

  /**
   * Records the result of a primary probe that started in fallback episode {@code probeEpoch}.
   * Returns {@code true} if the probe result belonged to the active fallback episode, or {@code
   * false} if it was ignored due to shutdown, already having exited fallback, or a newer pool-wide
   * fallback episode having begun while the probe was in flight.
   */
  private boolean recordPrimaryProbeResult(
      boolean success, @Nullable String failureReason, long probeEpoch, long probeStartNanos) {
    boolean readyToRecover = false;
    String failureReasonToLog = null;
    synchronized (this) {
      if (isShutdown || !channelInFallback || probeEpoch != channelFallbackEpoch) {
        return false;
      }
      if (!options.isEnableRecovery()
          || fallbackChannel == null
          || primaryDelegateChannel == null) {
        return true;
      }
      if (!success) {
        primaryProbeSuccesses = 0;
        firstPrimaryProbeSuccessNanos = 0;
        if (failureReason != null && !failureReason.equals(lastPrimaryProbeFailureReason)) {
          lastPrimaryProbeFailureReason = failureReason;
          failureReasonToLog = failureReason;
        }
      } else {
        lastPrimaryProbeFailureReason = "";
        primaryProbeSuccesses++;
        if (primaryProbeSuccesses == 1) {
          firstPrimaryProbeSuccessNanos = probeStartNanos;
        }

        Duration minDuration = options.getMinPrimaryProbeSuccessDuration();
        boolean durationSatisfied =
            minDuration == null
                || minDuration.isZero()
                || minDuration.isNegative()
                || Duration.ofNanos(Math.max(0L, probeStartNanos - firstPrimaryProbeSuccessNanos))
                        .compareTo(minDuration)
                    >= 0;
        int minSuccessCount = Math.max(1, options.getMinPrimaryProbeSuccessCount());

        if (primaryProbeSuccesses >= minSuccessCount && durationSatisfied) {
          readyToRecover = true;
        }
      }
    }
    if (failureReasonToLog != null) {
      logger.log(
          Level.WARNING,
          "Primary channel recovery probe failed ({0}); staying on fallback channel",
          failureReasonToLog);
    }
    if (readyToRecover) {
      boolean poolRecovered = fallbackState.tryRecoverChannel(this, probeEpoch);
      if (poolRecovered) {
        openTelemetry
            .getModule()
            .reportFallback(options.getFallbackChannelName(), options.getPrimaryChannelName());
      }
    }
    return true;
  }

  private boolean isPrimaryProbeBackoffEnabled() {
    Duration base = options.getPrimaryProbingInterval();
    Duration max = options.getMaxPrimaryProbingInterval();
    return base != null && max != null && base.toMillis() > 0 && max.toMillis() > base.toMillis();
  }

  private long computeNextPrimaryProbeDelayMillis(boolean success, long probeEpoch) {
    long baseMillis = options.getPrimaryProbingInterval().toMillis();
    long maxMillis = options.getMaxPrimaryProbingInterval().toMillis();
    synchronized (this) {
      if (success || !isInFallbackMode()) {
        currentPrimaryProbeDelayMillis = baseMillis;
        return baseMillis;
      }
      if (probeEpoch != channelFallbackEpoch) {
        // A new fallback episode already reset currentPrimaryProbeDelayMillis.
        return currentPrimaryProbeDelayMillis;
      }
      long nextBase =
          currentPrimaryProbeDelayMillis > maxMillis / 2
              ? maxMillis
              : Math.min(maxMillis, currentPrimaryProbeDelayMillis * 2);
      currentPrimaryProbeDelayMillis = nextBase;
      return jitteredInitialDelayMillis(nextBase);
    }
  }

  private void scheduleNextPrimaryProbe(long delayMillis) {
    final long scheduleSeq;
    synchronized (this) {
      if (isShutdown) {
        return;
      }
      scheduleSeq = ++primaryProbeScheduleSeq;
    }
    ScheduledFuture<?> future =
        fallbackState.scheduleProbeOnce(this::probePrimary, delayMillis, MILLISECONDS);
    boolean shouldCancel = false;
    synchronized (this) {
      if (isShutdown) {
        shouldCancel = true;
      } else if (scheduleSeq == primaryProbeScheduleSeq) {
        this.primaryProbeFuture = future;
      }
    }
    if (shouldCancel && future != null) {
      future.cancel(false);
    }
  }

  @VisibleForTesting
  static long jitteredInitialDelayMillis(long intervalMillis) {
    if (intervalMillis < 2) {
      return intervalMillis;
    }
    long half = intervalMillis / 2;
    long range = intervalMillis - half;
    return half + ThreadLocalRandom.current().nextLong(range + 1);
  }

  private void init() {
    boolean registered = false;
    if (this.fallbackChannel != null && this.primaryDelegateChannel != null) {
      fallbackState.registerChannel(this);
      registered = true;
    }

    try {
      fallbackState.startPeriodicEvaluation(options);

      Duration primaryInterval = options.getPrimaryProbingInterval();
      if (options.getPrimaryProbingFunction() != null
          && primaryInterval != null
          && primaryInterval.toMillis() > 0) {
        long intervalMillis = primaryInterval.toMillis();
        if (isPrimaryProbeBackoffEnabled()) {
          synchronized (this) {
            currentPrimaryProbeDelayMillis = intervalMillis;
          }
          scheduleNextPrimaryProbe(jitteredInitialDelayMillis(intervalMillis));
        } else {
          this.primaryProbeFuture =
              fallbackState.scheduleProbeTask(
                  this::probePrimary,
                  jitteredInitialDelayMillis(intervalMillis),
                  intervalMillis,
                  MILLISECONDS);
        }
      }

      Duration fallbackInterval = options.getFallbackProbingInterval();
      if (options.getFallbackProbingFunction() != null
          && fallbackInterval != null
          && fallbackInterval.toMillis() > 0) {
        long intervalMillis = fallbackInterval.toMillis();
        this.fallbackProbeFuture =
            fallbackState.scheduleProbeTask(
                this::probeFallback, intervalMillis, intervalMillis, MILLISECONDS);
      }
    } catch (RuntimeException e) {
      synchronized (this) {
        isShutdown = true;
      }
      if (this.primaryProbeFuture != null) {
        this.primaryProbeFuture.cancel(false);
        this.primaryProbeFuture = null;
      }
      if (this.fallbackProbeFuture != null) {
        this.fallbackProbeFuture.cancel(false);
        this.fallbackProbeFuture = null;
      }
      if (registered) {
        fallbackState.unregisterChannel(this);
      }
      if (ownsFallbackState) {
        fallbackState.shutdown();
      }
      throw e;
    }
  }

  private void processPrimaryStatusCode(Status.Code statusCode, long callEpoch) {
    if (!isShutdown && !isInFallbackMode() && callEpoch == channelFallbackEpoch) {
      if (options.getErroneousStates().contains(statusCode)) {
        fallbackState.getPrimaryFailures().increment();
      } else {
        fallbackState.getPrimarySuccesses().increment();
      }
      if (statusCode == Status.Code.OK) {
        fallbackState.onPrimaryCallSucceeded(callEpoch);
      }
    }
    openTelemetry.getModule().reportStatus(options.getPrimaryChannelName(), statusCode);
  }

  private void processFallbackStatusCode(Status.Code statusCode) {
    if (options.getErroneousStates().contains(statusCode)) {
      fallbackState.getFallbackFailures().increment();
    } else {
      fallbackState.getFallbackSuccesses().increment();
    }
    openTelemetry.getModule().reportStatus(options.getFallbackChannelName(), statusCode);
  }

  private static String exceptionReason(Exception e) {
    String simpleName = e.getClass().getSimpleName();
    return simpleName.isEmpty() ? e.getClass().getName() : simpleName;
  }

  private void probePrimary() {
    boolean backoffEnabled = isPrimaryProbeBackoffEnabled();
    long nextDelayMillis = backoffEnabled ? options.getPrimaryProbingInterval().toMillis() : 0L;
    try {
      long probeEpoch;
      long probeStartNanos;
      synchronized (this) {
        if (isShutdown) {
          return;
        }
        if (!isInFallbackMode()) {
          if (backoffEnabled) {
            currentPrimaryProbeDelayMillis = options.getPrimaryProbingInterval().toMillis();
            nextDelayMillis = currentPrimaryProbeDelayMillis;
          }
          return;
        }
        probeEpoch = channelFallbackEpoch;
        probeStartNanos = nanoTimeSupplier.getAsLong();
      }
      String result = "";
      if (primaryDelegateChannel == null) {
        result = INIT_FAILURE_REASON;
      } else {
        try {
          result = options.getPrimaryProbingFunction().apply(primaryDelegateChannel);
        } catch (Exception e) {
          result = exceptionReason(e);
        }
      }
      boolean success = "".equals(result);
      boolean shouldReportMetric;
      if (primaryDelegateChannel == null) {
        shouldReportMetric = !isShutdown;
      } else {
        shouldReportMetric = recordPrimaryProbeResult(success, result, probeEpoch, probeStartNanos);
      }
      if (shouldReportMetric) {
        // Report metric based on result.
        openTelemetry.getModule().reportProbeResult(options.getPrimaryChannelName(), result);
      }
      if (backoffEnabled) {
        nextDelayMillis = computeNextPrimaryProbeDelayMillis(success, probeEpoch);
      }
    } finally {
      if (backoffEnabled && !isShutdown) {
        scheduleNextPrimaryProbe(nextDelayMillis);
      }
    }
  }

  private void probeFallback() {
    if (isShutdown) {
      return;
    }
    String result = "";
    if (fallbackDelegateChannel == null) {
      result = INIT_FAILURE_REASON;
    } else {
      try {
        result = options.getFallbackProbingFunction().apply(fallbackDelegateChannel);
      } catch (Exception e) {
        result = exceptionReason(e);
      }
    }
    if (!isShutdown) {
      // Report metric based on result.
      openTelemetry.getModule().reportProbeResult(options.getFallbackChannelName(), result);
    }
  }

  @Override
  public <RequestT, ResponseT> ClientCall<RequestT, ResponseT> newCall(
      MethodDescriptor<RequestT, ResponseT> methodDescriptor, CallOptions callOptions) {
    final long callEpoch = channelFallbackEpoch;
    if (isInFallbackMode()) {
      return fallbackChannel.newCall(methodDescriptor, callOptions);
    }

    return new MonitoringInterceptor.MonitoredClientCall<>(
        code -> processPrimaryStatusCode(code, callEpoch),
        primaryDelegateChannel,
        methodDescriptor,
        callOptions);
  }

  @Override
  public String authority() {
    if (isInFallbackMode()) {
      return fallbackChannel.authority();
    }

    return primaryDelegateChannel.authority();
  }

  @Override
  public ConnectivityState getState(boolean requestConnection) {
    if (isInFallbackMode()) {
      if (fallbackDelegateChannel != null) {
        return fallbackDelegateChannel.getState(requestConnection);
      }
      return ConnectivityState.SHUTDOWN;
    }

    if (primaryDelegateChannel != null) {
      return primaryDelegateChannel.getState(requestConnection);
    }
    return ConnectivityState.SHUTDOWN;
  }

  @Override
  public void notifyWhenStateChanged(ConnectivityState source, Runnable callback) {
    boolean initialFallbackMode = isInFallbackMode();
    ManagedChannel delegate =
        initialFallbackMode ? fallbackDelegateChannel : primaryDelegateChannel;
    AtomicReference<Runnable> callbackRef = new AtomicReference<>(callback);
    Runnable once =
        () -> {
          Runnable cb = callbackRef.getAndSet(null);
          if (cb != null) {
            cb.run();
          }
        };
    if (delegate != null) {
      if (source != ConnectivityState.SHUTDOWN) {
        registerStateChangeCallback(once);
        if (isInFallbackMode() != initialFallbackMode) {
          unregisterStateChangeCallback(once);
          once.run();
          return;
        }
      }
      delegate.notifyWhenStateChanged(
          source,
          () -> {
            unregisterStateChangeCallback(once);
            once.run();
          });
    } else if (source != ConnectivityState.SHUTDOWN) {
      once.run();
    }
  }

  @Override
  public ManagedChannel shutdown() {
    synchronized (this) {
      isShutdown = true;
      stateChangeCallbacks.clear();
    }
    if (primaryProbeFuture != null) {
      primaryProbeFuture.cancel(false);
    }
    if (fallbackProbeFuture != null) {
      fallbackProbeFuture.cancel(false);
    }
    fallbackState.unregisterChannel(this);
    if (primaryDelegateChannel != null) {
      primaryDelegateChannel.shutdown();
    }
    if (fallbackDelegateChannel != null) {
      fallbackDelegateChannel.shutdown();
    }
    if (ownsFallbackState) {
      fallbackState.shutdown();
    }
    return this;
  }

  @Override
  public ManagedChannel shutdownNow() {
    synchronized (this) {
      isShutdown = true;
      stateChangeCallbacks.clear();
    }
    if (primaryProbeFuture != null) {
      primaryProbeFuture.cancel(true);
    }
    if (fallbackProbeFuture != null) {
      fallbackProbeFuture.cancel(true);
    }
    fallbackState.unregisterChannel(this);
    if (primaryDelegateChannel != null) {
      primaryDelegateChannel.shutdownNow();
    }
    if (fallbackDelegateChannel != null) {
      fallbackDelegateChannel.shutdownNow();
    }
    if (ownsFallbackState) {
      fallbackState.shutdownNow();
    }
    return this;
  }

  @Override
  public boolean isShutdown() {
    if (primaryDelegateChannel != null && !primaryDelegateChannel.isShutdown()) {
      return false;
    }

    if (fallbackDelegateChannel != null && !fallbackDelegateChannel.isShutdown()) {
      return false;
    }

    if (ownsFallbackState) {
      return fallbackState.areOwnedExecutorsShutdown();
    }
    return true;
  }

  @Override
  public boolean isTerminated() {
    if (primaryDelegateChannel != null && !primaryDelegateChannel.isTerminated()) {
      return false;
    }

    if (fallbackDelegateChannel != null && !fallbackDelegateChannel.isTerminated()) {
      return false;
    }

    if (ownsFallbackState) {
      return fallbackState.areOwnedExecutorsTerminated();
    }
    return true;
  }

  @Override
  public boolean awaitTermination(long timeout, TimeUnit unit) throws InterruptedException {
    long endTimeNanos = System.nanoTime() + unit.toNanos(timeout);
    if (primaryDelegateChannel != null) {
      boolean terminated = primaryDelegateChannel.awaitTermination(timeout, unit);
      if (!terminated) {
        return false;
      }
    }

    long awaitTimeNanos = endTimeNanos - System.nanoTime();
    if (fallbackDelegateChannel != null) {
      boolean terminated = fallbackDelegateChannel.awaitTermination(awaitTimeNanos, NANOSECONDS);
      if (!terminated) {
        return false;
      }
      awaitTimeNanos = endTimeNanos - System.nanoTime();
    }

    if (ownsFallbackState) {
      return fallbackState.awaitOwnedExecutorsTermination(awaitTimeNanos);
    }
    return true;
  }
}

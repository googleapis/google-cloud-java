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
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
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
  // Wrapped primary channel to be used for RPCs.
  private final Channel primaryChannel;
  // Wrapped fallback channel to be used for RPCs.
  private final Channel fallbackChannel;
  private final GcpFallbackState fallbackState;
  private final boolean ownsFallbackState;
  private final GcpFallbackOpenTelemetry openTelemetry;
  private LongSupplier nanoTimeSupplier = System::nanoTime;

  private volatile boolean channelInFallback = false;
  private long channelFallbackEpoch = 0;
  private long primaryProbeSuccesses = 0;
  private long firstPrimaryProbeSuccessNanos = 0;
  private String lastPrimaryProbeFailureReason = "";
  private final Set<Runnable> stateChangeCallbacks = new HashSet<>();
  private final DelegateStateWatcher primaryStateWatcher = new DelegateStateWatcher();
  private final DelegateStateWatcher fallbackStateWatcher = new DelegateStateWatcher();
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

    if (primaryDelegateChannel != null) {
      this.primaryChannel =
          ClientInterceptors.intercept(
              primaryDelegateChannel, new MonitoringInterceptor(this::processPrimaryStatusCode));
    } else {
      this.primaryChannel = null;
    }

    if (fallbackDelegateChannel != null) {
      this.fallbackChannel =
          ClientInterceptors.intercept(
              fallbackDelegateChannel, new MonitoringInterceptor(this::processFallbackStatusCode));
    } else {
      this.fallbackChannel = null;
    }

    try {
      fallbackState.getOrCreateExecutorService(options, execService);
      init();
    } catch (RuntimeException e) {
      if (primaryDelegateChannel != null) {
        primaryDelegateChannel.shutdownNow();
      }
      if (fallbackDelegateChannel != null) {
        fallbackDelegateChannel.shutdownNow();
      }
      throw e;
    }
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
    ClientInterceptor primaryMonitorInterceptor =
        new MonitoringInterceptor(this::processPrimaryStatusCode);
    this.primaryChannel =
        ClientInterceptors.intercept(primaryDelegateChannel, primaryMonitorInterceptor);
    ClientInterceptor fallbackMonitorInterceptor =
        new MonitoringInterceptor(this::processFallbackStatusCode);
    this.fallbackChannel =
        ClientInterceptors.intercept(fallbackDelegateChannel, fallbackMonitorInterceptor);
    init();
  }

  public boolean isInFallbackMode() {
    return (channelInFallback && fallbackChannel != null) || primaryChannel == null;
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
      channelInFallback = true;
      channelFallbackEpoch = epoch;
      primaryProbeSuccesses = 0;
      firstPrimaryProbeSuccessNanos = 0;
      lastPrimaryProbeFailureReason = "";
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

  void cancelProbes(boolean mayInterruptIfRunning) {
    ScheduledFuture<?> primaryFuture = this.primaryProbeFuture;
    if (primaryFuture != null) {
      primaryFuture.cancel(mayInterruptIfRunning);
    }
    ScheduledFuture<?> fallbackFuture = this.fallbackProbeFuture;
    if (fallbackFuture != null) {
      fallbackFuture.cancel(mayInterruptIfRunning);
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
    try {
      fallbackState.startPeriodicEvaluation(options);

      Duration primaryInterval = options.getPrimaryProbingInterval();
      if (options.getPrimaryProbingFunction() != null
          && primaryInterval != null
          && primaryInterval.toMillis() > 0) {
        long intervalMillis = primaryInterval.toMillis();
        this.primaryProbeFuture =
            fallbackState.scheduleProbeTask(
                this::probePrimary,
                jitteredInitialDelayMillis(intervalMillis),
                intervalMillis,
                MILLISECONDS);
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

      // Register last so this channel is not published to fallbackState until scheduling succeeds.
      if (this.fallbackChannel != null && this.primaryChannel != null) {
        if (!fallbackState.registerChannel(this)) {
          cancelProbes(false);
        }
      }
    } catch (RuntimeException e) {
      synchronized (this) {
        isShutdown = true;
      }
      cancelProbes(false);
      this.primaryProbeFuture = null;
      this.fallbackProbeFuture = null;
      if (ownsFallbackState) {
        fallbackState.shutdown();
      }
      throw e;
    }
  }

  private void processPrimaryStatusCode(Status.Code statusCode) {
    if (!isShutdown
        && !isInFallbackMode()
        && (fallbackChannel != null || !fallbackState.isInFallbackMode())) {
      if (options.getErroneousStates().contains(statusCode)) {
        fallbackState.getPrimaryFailures().increment();
      } else {
        fallbackState.getPrimarySuccesses().increment();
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
    long probeEpoch;
    long probeStartNanos;
    synchronized (this) {
      if (isShutdown || !isInFallbackMode()) {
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
    boolean shouldReportMetric;
    if (primaryDelegateChannel == null) {
      shouldReportMetric = !isShutdown;
    } else {
      shouldReportMetric =
          recordPrimaryProbeResult("".equals(result), result, probeEpoch, probeStartNanos);
    }
    if (shouldReportMetric) {
      // Report metric based on result.
      openTelemetry.getModule().reportProbeResult(options.getPrimaryChannelName(), result);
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
    if (isInFallbackMode()) {
      return fallbackChannel.newCall(methodDescriptor, callOptions);
    }

    return primaryChannel.newCall(methodDescriptor, callOptions);
  }

  @Override
  public String authority() {
    if (isInFallbackMode()) {
      return fallbackChannel.authority();
    }

    return primaryChannel.authority();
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

  /**
   * Multiplexes delegate {@link ManagedChannel#notifyWhenStateChanged} subscriptions so at most one
   * listener per {@link ConnectivityState} is registered on each delegate even across repeated
   * fallback/recovery flaps while the delegate stays in the same state.
   */
  private static final class DelegateStateWatcher {
    private final Map<ConnectivityState, List<Runnable>> listenersBySource =
        new EnumMap<>(ConnectivityState.class);

    synchronized boolean addListener(ConnectivityState source, Runnable listener) {
      List<Runnable> listeners = listenersBySource.get(source);
      if (listeners != null) {
        listeners.add(listener);
        return false;
      }
      listeners = new ArrayList<>();
      listeners.add(listener);
      listenersBySource.put(source, listeners);
      return true;
    }

    synchronized void removeListener(ConnectivityState source, Runnable listener) {
      List<Runnable> listeners = listenersBySource.get(source);
      if (listeners != null) {
        listeners.remove(listener);
      }
    }

    @Nullable
    synchronized List<Runnable> drain(ConnectivityState source) {
      return listenersBySource.remove(source);
    }
  }

  @Override
  public void notifyWhenStateChanged(ConnectivityState source, Runnable callback) {
    boolean initialFallbackMode = isInFallbackMode();
    ManagedChannel delegate =
        initialFallbackMode ? fallbackDelegateChannel : primaryDelegateChannel;
    DelegateStateWatcher watcher = initialFallbackMode ? fallbackStateWatcher : primaryStateWatcher;
    AtomicReference<Runnable> callbackRef = new AtomicReference<>(callback);
    Runnable[] delegateListenerRef = new Runnable[1];
    Runnable once =
        () -> {
          Runnable cb = callbackRef.getAndSet(null);
          if (cb != null) {
            Runnable dl = delegateListenerRef[0];
            if (dl != null) {
              watcher.removeListener(source, dl);
            }
            cb.run();
          }
        };
    if (delegate != null) {
      Runnable onDelegateChange =
          () -> {
            unregisterStateChangeCallback(once);
            once.run();
          };
      delegateListenerRef[0] = onDelegateChange;
      if (source != ConnectivityState.SHUTDOWN) {
        registerStateChangeCallback(once);
        if (isInFallbackMode() != initialFallbackMode) {
          unregisterStateChangeCallback(once);
          once.run();
          return;
        }
      }
      boolean shouldRegisterDelegate = watcher.addListener(source, onDelegateChange);
      if (callbackRef.get() == null) {
        watcher.removeListener(source, onDelegateChange);
      }
      if (shouldRegisterDelegate) {
        try {
          delegate.notifyWhenStateChanged(
              source, () -> runStateChangeCallbacks(watcher.drain(source)));
        } catch (RuntimeException e) {
          watcher.drain(source);
          unregisterStateChangeCallback(once);
          throw e;
        }
      }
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
    cancelProbes(false);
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
    cancelProbes(true);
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

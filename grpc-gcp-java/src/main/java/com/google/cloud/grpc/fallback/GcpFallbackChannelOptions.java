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

import static io.grpc.Status.Code.DEADLINE_EXCEEDED;
import static io.grpc.Status.Code.UNAUTHENTICATED;
import static io.grpc.Status.Code.UNAVAILABLE;

import io.grpc.Channel;
import io.grpc.Status;
import java.time.Duration;
import java.util.EnumSet;
import java.util.Set;
import java.util.concurrent.ScheduledExecutorService;
import java.util.function.Function;
import javax.annotation.Nullable;

public class GcpFallbackChannelOptions {
  private final boolean enableFallback;
  private final float errorRateThreshold;
  private final Set<Status.Code> erroneousStates;
  private final Duration period;
  private final int minFailedCalls;
  private final Function<Channel, String> primaryProbingFunction;
  private final Function<Channel, String> fallbackProbingFunction;
  private final Duration primaryProbingInterval;
  @Nullable private final Duration maxPrimaryProbingInterval;
  private final Duration fallbackProbingInterval;
  private final int minPrimaryProbeSuccessCount;
  private final Duration minPrimaryProbeSuccessDuration;
  private final boolean enableRecovery;
  private final String primaryChannelName;
  private final String fallbackChannelName;
  private final GcpFallbackOpenTelemetry openTelemetry;
  private final ScheduledExecutorService sharedExecutorService;
  private final GcpFallbackState sharedState;

  public GcpFallbackChannelOptions(Builder builder) {
    this.enableFallback = builder.enableFallback;
    this.errorRateThreshold = builder.errorRateThreshold;
    this.erroneousStates = builder.erroneousStates;
    this.period = builder.period;
    this.minFailedCalls = builder.minFailedCalls;
    this.primaryProbingFunction = builder.primaryProbingFunction;
    this.fallbackProbingFunction = builder.fallbackProbingFunction;
    this.primaryProbingInterval = builder.primaryProbingInterval;
    this.maxPrimaryProbingInterval = builder.maxPrimaryProbingInterval;
    this.fallbackProbingInterval = builder.fallbackProbingInterval;
    this.minPrimaryProbeSuccessCount = builder.minPrimaryProbeSuccessCount;
    this.minPrimaryProbeSuccessDuration = builder.minPrimaryProbeSuccessDuration;
    this.enableRecovery = builder.enableRecovery;
    this.primaryChannelName = builder.primaryChannelName;
    this.fallbackChannelName = builder.fallbackChannelName;
    this.openTelemetry = builder.openTelemetry;
    this.sharedExecutorService = builder.sharedExecutorService;
    this.sharedState = builder.sharedState;
  }

  public static Builder newBuilder() {
    return new Builder();
  }

  public boolean isEnableFallback() {
    return enableFallback;
  }

  public float getErrorRateThreshold() {
    return errorRateThreshold;
  }

  public Set<Status.Code> getErroneousStates() {
    return erroneousStates;
  }

  public Duration getPeriod() {
    return period;
  }

  public int getMinFailedCalls() {
    return minFailedCalls;
  }

  public Function<Channel, String> getPrimaryProbingFunction() {
    return primaryProbingFunction;
  }

  public Function<Channel, String> getFallbackProbingFunction() {
    return fallbackProbingFunction;
  }

  public Duration getPrimaryProbingInterval() {
    return primaryProbingInterval;
  }

  @Nullable
  public Duration getMaxPrimaryProbingInterval() {
    return maxPrimaryProbingInterval;
  }

  public Duration getFallbackProbingInterval() {
    return fallbackProbingInterval;
  }

  public int getMinPrimaryProbeSuccessCount() {
    return minPrimaryProbeSuccessCount;
  }

  public Duration getMinPrimaryProbeSuccessDuration() {
    return minPrimaryProbeSuccessDuration;
  }

  public boolean isEnableRecovery() {
    return enableRecovery;
  }

  public String getPrimaryChannelName() {
    return primaryChannelName;
  }

  public String getFallbackChannelName() {
    return fallbackChannelName;
  }

  public GcpFallbackOpenTelemetry getGcpOpenTelemetry() {
    return openTelemetry;
  }

  public ScheduledExecutorService getSharedExecutorService() {
    return sharedExecutorService;
  }

  public GcpFallbackState getSharedState() {
    return sharedState;
  }

  public static class Builder {
    private boolean enableFallback = true;
    private float errorRateThreshold = 1f;
    private Set<Status.Code> erroneousStates =
        EnumSet.of(UNAVAILABLE, DEADLINE_EXCEEDED, UNAUTHENTICATED);
    private Duration period = Duration.ofMinutes(1);
    private int minFailedCalls = 3;

    private Function<Channel, String> primaryProbingFunction = null;
    private Function<Channel, String> fallbackProbingFunction = null;

    private Duration primaryProbingInterval = Duration.ofMinutes(1);
    @Nullable private Duration maxPrimaryProbingInterval = null;
    private Duration fallbackProbingInterval = Duration.ofMinutes(15);

    private int minPrimaryProbeSuccessCount = 10;
    private Duration minPrimaryProbeSuccessDuration = Duration.ofMinutes(3);
    private boolean enableRecovery = false;

    private String primaryChannelName = "primary";
    private String fallbackChannelName = "fallback";

    private GcpFallbackOpenTelemetry openTelemetry = null;
    private ScheduledExecutorService sharedExecutorService = null;
    private GcpFallbackState sharedState = null;

    public Builder() {}

    public static Builder newBuilder() {
      return new Builder();
    }

    public Builder setEnableFallback(boolean enableFallback) {
      this.enableFallback = enableFallback;
      return this;
    }

    public Builder setErrorRateThreshold(float errorRateThreshold) {
      this.errorRateThreshold = errorRateThreshold;
      return this;
    }

    public Builder setErroneousStates(Set<Status.Code> erroneousStates) {
      this.erroneousStates = erroneousStates;
      return this;
    }

    public Builder setPeriod(Duration period) {
      this.period = period;
      return this;
    }

    public Builder setMinFailedCalls(int minFailedCalls) {
      this.minFailedCalls = minFailedCalls;
      return this;
    }

    public Builder setProbingFunction(Function<Channel, String> probingFunction) {
      this.primaryProbingFunction = probingFunction;
      this.fallbackProbingFunction = probingFunction;
      return this;
    }

    public Builder setPrimaryProbingFunction(Function<Channel, String> primaryProbingFunction) {
      this.primaryProbingFunction = primaryProbingFunction;
      return this;
    }

    public Builder setFallbackProbingFunction(Function<Channel, String> fallbackProbingFunction) {
      this.fallbackProbingFunction = fallbackProbingFunction;
      return this;
    }

    public Builder setPrimaryProbingInterval(Duration primaryProbingInterval) {
      this.primaryProbingInterval = primaryProbingInterval;
      return this;
    }

    /**
     * Sets an optional upper bound for exponential backoff with jitter between failed primary
     * probes. When {@code null} or less than or equal to {@link #setPrimaryProbingInterval},
     * primary probes run at a fixed delay of {@code primaryProbingInterval}. When greater than
     * {@code primaryProbingInterval}, each failed primary probe doubles the delay up to this cap
     * with jitter; backoff resets to {@code primaryProbingInterval} on probe success and for
     * subsequent probes on a new fallback episode (without cancelling an already-scheduled timer).
     */
    public Builder setMaxPrimaryProbingInterval(@Nullable Duration maxPrimaryProbingInterval) {
      this.maxPrimaryProbingInterval = maxPrimaryProbingInterval;
      return this;
    }

    public Builder setFallbackProbingInterval(Duration fallbackProbingInterval) {
      this.fallbackProbingInterval = fallbackProbingInterval;
      return this;
    }

    /**
     * Sets the minimum number of consecutive successful primary probes required per channel before
     * that channel is eligible to exit fallback mode. Values {@code <= 0} are clamped to {@code 1}.
     *
     * <p>Combined with {@link #setMinPrimaryProbeSuccessDuration}: elapsed duration is measured
     * between the start of the first and the {@code N}-th consecutive successful probe, so {@code
     * N} probes spaced by {@code primaryProbingInterval} span approximately {@code (N - 1) *
     * primaryProbingInterval}. When {@link #setSharedState} is used, the first channel to pass
     * probing is promoted as a single canary and remaining channels stay in fallback until a
     * primary RPC completes with {@code Status.Code.OK}.
     */
    public Builder setMinPrimaryProbeSuccessCount(int minPrimaryProbeSuccessCount) {
      this.minPrimaryProbeSuccessCount = minPrimaryProbeSuccessCount;
      return this;
    }

    /**
     * Sets the minimum elapsed duration required per channel between the start of the first
     * consecutive successful primary probe and the start of the qualifying successful probe before
     * that channel is eligible to exit fallback mode.
     *
     * <p>Because elapsed time is measured from probe 1 to probe {@code N}, {@code N} consecutive
     * probes spaced by {@code primaryProbingInterval} span approximately {@code (N - 1) *
     * primaryProbingInterval}.
     */
    public Builder setMinPrimaryProbeSuccessDuration(Duration minPrimaryProbeSuccessDuration) {
      this.minPrimaryProbeSuccessDuration = minPrimaryProbeSuccessDuration;
      return this;
    }

    public Builder setEnableRecovery(boolean enableRecovery) {
      this.enableRecovery = enableRecovery;
      return this;
    }

    public Builder setPrimaryChannelName(String primaryChannelName) {
      this.primaryChannelName = primaryChannelName;
      return this;
    }

    public Builder setFallbackChannelName(String fallbackChannelName) {
      this.fallbackChannelName = fallbackChannelName;
      return this;
    }

    public Builder setGcpFallbackOpenTelemetry(GcpFallbackOpenTelemetry openTelemetry) {
      this.openTelemetry = openTelemetry;
      return this;
    }

    public Builder setSharedExecutorService(ScheduledExecutorService sharedExecutorService) {
      this.sharedExecutorService = sharedExecutorService;
      return this;
    }

    /**
     * Sets the shared fallback state across channels in a pool. Channels sharing this state should
     * use consistent fallback evaluation options.
     */
    public Builder setSharedState(GcpFallbackState sharedState) {
      this.sharedState = sharedState;
      return this;
    }

    public GcpFallbackChannelOptions build() {
      return new GcpFallbackChannelOptions(this);
    }
  }
}

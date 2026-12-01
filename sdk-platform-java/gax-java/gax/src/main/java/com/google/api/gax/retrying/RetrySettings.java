/*
 * Copyright 2016 Google LLC
 *
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions are
 * met:
 *
 *     * Redistributions of source code must retain the above copyright
 * notice, this list of conditions and the following disclaimer.
 *     * Redistributions in binary form must reproduce the above
 * copyright notice, this list of conditions and the following disclaimer
 * in the documentation and/or other materials provided with the
 * distribution.
 *     * Neither the name of Google LLC nor the names of its
 * contributors may be used to endorse or promote products derived from
 * this software without specific prior written permission.
 *
 * THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS
 * "AS IS" AND ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT
 * LIMITED TO, THE IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR
 * A PARTICULAR PURPOSE ARE DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT
 * OWNER OR CONTRIBUTORS BE LIABLE FOR ANY DIRECT, INDIRECT, INCIDENTAL,
 * SPECIAL, EXEMPLARY, OR CONSEQUENTIAL DAMAGES (INCLUDING, BUT NOT
 * LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR SERVICES; LOSS OF USE,
 * DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER CAUSED AND ON ANY
 * THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY, OR TORT
 * (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE
 * OF THIS SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
 */
package com.google.api.gax.retrying;

import static com.google.api.gax.util.TimeConversionUtils.toJavaTimeDuration;
import static com.google.api.gax.util.TimeConversionUtils.toThreetenDuration;

import com.google.api.core.BetaApi;
import com.google.api.core.ObsoleteApi;
import com.google.auto.value.AutoValue;
import com.google.common.annotations.VisibleForTesting;
import java.io.Serializable;
import org.jspecify.annotations.NullMarked;

/**
 * Holds immutable, thread-safe parameters for <b>retry</b> or <b>poll</b> logic with jitter,
 * timeout, and exponential backoff. Actual implementation of the logic is elsewhere.
 *
 * <p>These settings apply to remote server calls that may fail with a retryable error code or time
 * out without responding. When a retryable failure or timeout occurs, the client retries until
 * either the total timeout or maximum attempt limit is reached.
 *
 * <p>The total timeout and max attempts settings control when retrying stops. The call is retried
 * until one of those limits is crossed. To avoid unbounded RPC calls, configure at least one of
 * these limits. If both are zero, retries are disabled. The remaining settings are more advanced.
 *
 * <p>Retry delay and per-attempt RPC timeout start at their initial values and are tracked
 * separately. The first call executes immediately using {@code initialRpcTimeoutDuration} (capped
 * at {@code totalTimeoutDuration} when positive). After any retryable failure, whether a timeout or
 * another retryable error, the client waits for a jittered retry delay and scales the per-attempt
 * RPC timeout before the next attempt. The first retry uses {@code initialRetryDelayDuration}, and
 * subsequent retries multiply the previous delay by {@code retryDelayMultiplier} up to {@code
 * maxRetryDelayDuration}. On every retry, the previous RPC timeout is multiplied by {@code
 * rpcTimeoutMultiplier} up to {@code maxRpcTimeoutDuration}. When {@code totalTimeoutDuration} is
 * positive, each attempt's RPC timeout is also capped to the remaining total timeout budget.
 *
 * <p>For server-streaming RPCs, the per-attempt RPC timeout acts as a hard deadline for each stream
 * attempt. Stream wait and idle timeouts are configured separately on {@link
 * com.google.api.gax.rpc.ServerStreamingCallSettings}.
 *
 * <p>In Cloud Client Libraries, retry and long-running operation polling settings can be configured
 * per RPC by service teams and appear in each library's {@code {Service}StubSettings.java} (see <a
 * href="https://docs.cloud.google.com/java/docs/client-retries#default_rpc_retry_configuration_location">Default
 * RPC Retry configuration location</a> and <a
 * href="https://docs.cloud.google.com/java/docs/long-running-operations#default_lro_values">Default
 * LRO values</a>). The defaults documented on individual methods below apply to {@link
 * #newBuilder()}, which initializes all durations to zero, multipliers to {@code 1.0}, and {@code
 * maxAttempts} to {@code 0} (retries disabled). When customizing existing service defaults, prefer
 * modifying an existing instance with {@link #toBuilder()} rather than starting from {@code
 * newBuilder()}.
 *
 * @see ExponentialRetryAlgorithm
 * @see com.google.api.gax.longrunning.OperationTimedPollAlgorithm
 * @see <a href="https://docs.cloud.google.com/java/docs/client-retries">Configure client-side
 *     retries</a>
 * @see <a href="https://google.aip.dev/194">AIP-194: Automatic retry configuration</a>
 */
@NullMarked
@AutoValue
public abstract class RetrySettings implements Serializable {

  private static final long serialVersionUID = 8258475264439710899L;

  /** This method is obsolete. Use {@link #getTotalTimeoutDuration()} instead */
  @ObsoleteApi("Use getTotalTimeoutDuration() instead")
  public org.threeten.bp.Duration getTotalTimeout() {
    return toThreetenDuration(getTotalTimeoutDuration());
  }
  ;

  /**
   * TotalTimeout has ultimate control over how long the logic should keep trying the remote call
   * until it gives up completely. The higher the total timeout, the more retries and polls can be
   * attempted. If this value is {@code Duration.ZERO}, then the logic will instead use the number
   * of attempts to determine retries. In the event that both maxAttempts and totalTimeout values
   * are both 0, the logic will not retry. If this value is non-{@code Duration.ZERO}, and the retry
   * duration reaches the timeout value, the logic will give up retrying even if the number of
   * attempts is lower than the maxAttempts value.
   *
   * <p>If there are no configurations, Retries have the default timeout value of {@code
   * Duration.ZERO} and LROs have a default total timeout value of {@code Duration.ofMillis(300000)}
   * (5 minutes).
   */
  public abstract java.time.Duration getTotalTimeoutDuration();

  /** This method is obsolete. Use {@link #getInitialRetryDelayDuration()} instead */
  @ObsoleteApi("Use getInitialRetryDelayDuration() instead")
  public org.threeten.bp.Duration getInitialRetryDelay() {
    return toThreetenDuration(getInitialRetryDelayDuration());
  }

  /**
   * InitialRetryDelay controls the delay before the first retry/ poll. Subsequent retries and polls
   * will use this value adjusted according to the RetryDelayMultiplier.
   *
   * <p>If there are no configurations, Retries have the default initial retry delay value of {@code
   * Duration.ZERO} and LROs have a default initial poll delay value of {@code
   * Duration.ofMillis(5000)} (5 seconds).
   */
  public abstract java.time.Duration getInitialRetryDelayDuration();

  /**
   * RetryDelayMultiplier controls the change in delay before the next retry or poll. The retry
   * delay of the previous call is multiplied by the RetryDelayMultiplier to calculate the retry
   * delay for the next call.
   *
   * <p>If there are no configurations, Retries have the default retry delay multiplier value of
   * {@code 1.0} and LROs have a default retry delay multiplier of {@code 1.5}.
   */
  public abstract double getRetryDelayMultiplier();

  /** This method is obsolete. Use {@link #getMaxRetryDelayDuration()} instead */
  @ObsoleteApi("Use getMaxRetryDelayDuration()")
  public org.threeten.bp.Duration getMaxRetryDelay() {
    return toThreetenDuration(getMaxRetryDelayDuration());
  }

  /**
   * MaxRetryDelay puts a limit on the value of the retry delay, so that the RetryDelayMultiplier
   * can't increase the retry delay higher than this amount.
   *
   * <p>If there are no configurations, Retries have the default max retry delay value of {@code
   * Duration.ZERO} and LROs have a default max poll retry delay value of {@code
   * Duration.ofMillis(45000)} (45 seconds).
   */
  public abstract java.time.Duration getMaxRetryDelayDuration();

  /**
   * Returns the maximum number of total attempts to perform, including the initial call.
   *
   * <p>A value of {@code 1} disables retries (initial attempt only). A value of {@code 0} allows
   * unlimited attempts bounded by {@code totalTimeoutDuration} when total timeout is positive, or
   * disables retries when total timeout is {@link java.time.Duration#ZERO}. Values greater than
   * {@code 1} cap total attempts (for example, {@code 3} allows 1 initial call plus up to 2
   * retries), stopping earlier if {@code totalTimeoutDuration} is reached first.
   *
   * <p>Defaults to {@code 0} on {@link #newBuilder()}. LRO polling uses {@code 0} by default.
   *
   * @see <a href="https://docs.cloud.google.com/java/docs/client-retries#no_retry">Configure
   *     client-side retries: No retry</a>
   */
  public abstract int getMaxAttempts();

  /**
   * Jitter determines if the delay time should be randomized. In most cases, if jitter is set to
   * {@code true} the actual delay time is calculated in the following way:
   *
   * <pre>{@code actualDelay = rand_between(0, min(maxRetryDelay, delay))}</pre>
   *
   * The default value is {@code true}.
   *
   * @deprecated Retries always jitter.
   */
  @Deprecated
  @VisibleForTesting
  public abstract boolean isJittered();

  /** This method is obsolete. Use {@link #getInitialRpcTimeoutDuration()} instead */
  @ObsoleteApi("Use getInitialRpcTimeoutDuration() instead")
  public final org.threeten.bp.Duration getInitialRpcTimeout() {
    return toThreetenDuration(getInitialRpcTimeoutDuration());
  }

  /**
   * Returns the RPC timeout applied to the first attempt. Subsequent attempts scale this value by
   * {@code rpcTimeoutMultiplier}, capped at {@code maxRpcTimeoutDuration} and the remaining {@code
   * totalTimeoutDuration}. When {@code totalTimeoutDuration} is positive, the first attempt is also
   * capped to {@code min(initialRpcTimeoutDuration, totalTimeoutDuration)}.
   *
   * <p>When retries are enabled and this value is {@link java.time.Duration#ZERO}, no per-RPC
   * deadline is sent on the wire for any attempt even if {@code totalTimeoutDuration} is positive
   * (when retries are disabled, GAX uses {@code totalTimeoutDuration} for the single attempt).
   *
   * <p>Defaults to {@code Duration.ZERO} on {@link #newBuilder()}. For LRO polling with {@link
   * com.google.api.gax.longrunning.OperationTimedPollAlgorithm}, {@code Duration.ZERO} defers
   * per-poll timeouts to the underlying polling stub settings, while a positive value sets the
   * per-poll RPC timeout.
   */
  public abstract java.time.Duration getInitialRpcTimeoutDuration();

  /**
   * Returns the multiplier applied to the previous attempt's RPC timeout on each retryable failure.
   * The resulting timeout is capped at {@code maxRpcTimeoutDuration} and the remaining {@code
   * totalTimeoutDuration}.
   *
   * <p>Defaults to {@code 1.0} on {@link #newBuilder()}. For LRO polling with {@link
   * com.google.api.gax.longrunning.OperationTimedPollAlgorithm}, this applies only when {@code
   * initialRpcTimeoutDuration} is positive.
   */
  public abstract double getRpcTimeoutMultiplier();

  /** This method is obsolete. Use {@link #getMaxRpcTimeoutDuration()} instead */
  @ObsoleteApi("Use getMaxRpcTimeoutDuration() instead")
  public final org.threeten.bp.Duration getMaxRpcTimeout() {
    return toThreetenDuration(getMaxRpcTimeoutDuration());
  }

  /**
   * Returns the upper bound on per-attempt RPC timeouts computed with {@code rpcTimeoutMultiplier}.
   *
   * <p>Defaults to {@link java.time.Duration#ZERO} on {@link #newBuilder()}. For LRO polling with
   * {@link com.google.api.gax.longrunning.OperationTimedPollAlgorithm}, this applies only when
   * {@code initialRpcTimeoutDuration} is positive.
   */
  public abstract java.time.Duration getMaxRpcTimeoutDuration();

  /**
   * Returns a new builder initialized with all durations set to {@link java.time.Duration#ZERO},
   * multipliers set to {@code 1.0}, {@code maxAttempts} set to {@code 0} (retries disabled), and
   * {@code jittered} set to {@code true}.
   *
   * <p>When modifying generated service defaults, prefer calling {@link #toBuilder()} on the
   * existing settings rather than starting from {@code newBuilder()}.
   */
  public static Builder newBuilder() {
    return new AutoValue_RetrySettings.Builder()
        .setTotalTimeoutDuration(java.time.Duration.ZERO)
        .setInitialRetryDelayDuration(java.time.Duration.ZERO)
        .setRetryDelayMultiplier(1.0)
        .setMaxRetryDelayDuration(java.time.Duration.ZERO)
        .setMaxAttempts(0)
        .setJittered(true)
        .setInitialRpcTimeoutDuration(java.time.Duration.ZERO)
        .setRpcTimeoutMultiplier(1.0)
        .setMaxRpcTimeoutDuration(java.time.Duration.ZERO);
  }

  public abstract Builder toBuilder();

  /**
   * A base builder class for {@link RetrySettings}. See the class documentation of {@link
   * RetrySettings} for a description of the different values that can be set.
   */
  @AutoValue.Builder
  public abstract static class Builder {

    /** This method is obsolete. Use {@link #setTotalTimeoutDuration(java.time.Duration)} instead */
    @ObsoleteApi("Use setTotalTimeoutDuration(java.time.Duration) instead")
    public final Builder setTotalTimeout(org.threeten.bp.Duration totalTimeout) {
      return setTotalTimeoutDuration(toJavaTimeDuration(totalTimeout));
    }

    /**
     * TotalTimeout has ultimate control over how long the logic should keep trying the remote call
     * until it gives up completely. The higher the total timeout, the more retries and polls can be
     * attempted. If this value is {@code Duration.ZERO}, then the logic will instead use the number
     * of attempts to determine retries. In the event that both maxAttempts and totalTimeout values
     * are both 0, the logic will not retry. If this value is non-{@code Duration.ZERO}, and the
     * retry duration reaches the timeout value, the logic will give up retrying even if the number
     * of attempts is lower than the maxAttempts value.
     *
     * <p>If there are no configurations, Retries have the default timeout value of {@code
     * Duration.ZERO} and LROs have a default total timeout value of {@code
     * Duration.ofMillis(300000)} (5 minutes).
     */
    public abstract Builder setTotalTimeoutDuration(java.time.Duration totalTimeout);

    /**
     * This method is obsolete. Use {@link #setInitialRetryDelayDuration(java.time.Duration)}
     * instead
     */
    @ObsoleteApi("Use setInitialRetryDelayDuration(java.time.Duration) instead")
    public final Builder setInitialRetryDelay(org.threeten.bp.Duration initialDelay) {
      return setInitialRetryDelayDuration(toJavaTimeDuration(initialDelay));
    }

    /**
     * InitialRetryDelay controls the delay before the first retry/ poll. Subsequent retries and
     * polls will use this value adjusted according to the RetryDelayMultiplier.
     *
     * <p>If there are no configurations, Retries have the default initial retry delay value of
     * {@code Duration.ZERO} and LROs have a default initial poll delay value of {@code
     * Duration.ofMillis(5000)} (5 seconds).
     */
    public abstract Builder setInitialRetryDelayDuration(java.time.Duration initialDelay);

    /**
     * RetryDelayMultiplier controls the change in delay before the next retry or poll. The retry
     * delay of the previous call is multiplied by the RetryDelayMultiplier to calculate the retry
     * delay for the next call.
     *
     * <p>If there are no configurations, Retries have the default retry delay multiplier value of
     * {@code 1.0} and LROs have a default retry delay multiplier of {@code 1.5}.
     */
    public abstract Builder setRetryDelayMultiplier(double multiplier);

    /**
     * This method is obsolete. Use {@link #setMaxRetryDelayDuration(java.time.Duration)} instead
     */
    @ObsoleteApi("Use setMaxRetryDelayDuration(java.time.Duration) instead")
    public final Builder setMaxRetryDelay(org.threeten.bp.Duration maxDelay) {
      return setMaxRetryDelayDuration(toJavaTimeDuration(maxDelay));
    }

    /**
     * MaxRetryDelay puts a limit on the value of the retry delay, so that the RetryDelayMultiplier
     * can't increase the retry delay higher than this amount.
     *
     * <p>If there are no configurations, Retries have the default max retry delay value of {@code
     * Duration.ZERO} and LROs have a default max poll retry delay value of {@code
     * Duration.ofMillis(45000)} (45 seconds).
     */
    public abstract Builder setMaxRetryDelayDuration(java.time.Duration maxDelay);

    /**
     * Sets the maximum number of total attempts to perform, including the initial call.
     *
     * <p>A value of {@code 1} disables retries (initial attempt only). A value of {@code 0} allows
     * unlimited attempts bounded by {@code totalTimeoutDuration} when total timeout is positive, or
     * disables retries when total timeout is {@link java.time.Duration#ZERO}. Values greater than
     * {@code 1} cap total attempts (for example, {@code 3} allows 1 initial call plus up to 2
     * retries), stopping earlier if {@code totalTimeoutDuration} is reached first.
     *
     * <p>Defaults to {@code 0}. LRO polling uses {@code 0} by default.
     *
     * @see <a href="https://docs.cloud.google.com/java/docs/client-retries#no_retry">Configure
     *     client-side retries: No retry</a>
     */
    public abstract Builder setMaxAttempts(int maxAttempts);

    /**
     * Jitter determines if the delay time should be randomized. If jitter is set to {@code true}
     * the actual delay time is calculated in the following way:
     *
     * <pre>{@code actualDelay = rand_between(0, min(maxRetryDelay, exponentialDelay))}</pre>
     *
     * The default value is {@code true}, and this method will be a no-op soon.
     *
     * @deprecated Retries always jitter.
     */
    @Deprecated
    @VisibleForTesting
    public abstract Builder setJittered(boolean jittered);

    /**
     * This method is obsolete. Use {@link #setInitialRpcTimeoutDuration(java.time.Duration)}
     * instead
     */
    @ObsoleteApi("Use setInitialRpcTimeoutDuration(java.time.Duration) instead")
    public final Builder setInitialRpcTimeout(org.threeten.bp.Duration initialTimeout) {
      return setInitialRpcTimeoutDuration(toJavaTimeDuration(initialTimeout));
    }

    /**
     * Sets the RPC timeout applied to the first attempt. Subsequent attempts scale this value by
     * {@code rpcTimeoutMultiplier}, capped at {@code maxRpcTimeoutDuration} and the remaining
     * {@code totalTimeoutDuration}. When {@code totalTimeoutDuration} is positive, the first
     * attempt is also capped to {@code min(initialRpcTimeoutDuration, totalTimeoutDuration)}.
     *
     * <p>When retries are enabled and this value is {@link java.time.Duration#ZERO}, no per-RPC
     * deadline is sent on the wire for any attempt even if {@code totalTimeoutDuration} is positive
     * (when retries are disabled, GAX uses {@code totalTimeoutDuration} for the single attempt).
     * Call {@link #setLogicalTimeout(java.time.Duration)} to bound every attempt by the remaining
     * total timeout, and ensure {@link #setMaxRpcTimeoutDuration(java.time.Duration)} is at least
     * as large as this value before calling {@link #build()}.
     *
     * <p>Defaults to {@code Duration.ZERO}. For LRO polling with {@link
     * com.google.api.gax.longrunning.OperationTimedPollAlgorithm}, {@code Duration.ZERO} defers
     * per-poll timeouts to the underlying polling stub settings, while a positive value sets the
     * per-poll RPC timeout.
     */
    public abstract Builder setInitialRpcTimeoutDuration(java.time.Duration initialTimeout);

    /**
     * Sets the multiplier applied to the previous attempt's RPC timeout on each retryable failure
     * (must be at least {@code 1.0}). The resulting timeout is capped at {@code
     * maxRpcTimeoutDuration} and the remaining {@code totalTimeoutDuration}.
     *
     * <p>Defaults to {@code 1.0}. For LRO polling with {@link
     * com.google.api.gax.longrunning.OperationTimedPollAlgorithm}, this applies only when {@code
     * initialRpcTimeoutDuration} is positive.
     */
    public abstract Builder setRpcTimeoutMultiplier(double multiplier);

    /**
     * This method is obsolete. Use {@link #setMaxRpcTimeoutDuration(java.time.Duration)} instead
     */
    @ObsoleteApi("Use setMaxRpcTimeoutDuration(java.time.Duration) instead")
    public final Builder setMaxRpcTimeout(org.threeten.bp.Duration maxTimeout) {
      return setMaxRpcTimeoutDuration(toJavaTimeDuration(maxTimeout));
    }

    /**
     * Sets the upper bound on per-attempt RPC timeouts computed with {@code rpcTimeoutMultiplier}.
     * Must not be shorter than {@code initialRpcTimeoutDuration} when {@link #build()} is called.
     *
     * <p>Defaults to {@link java.time.Duration#ZERO}. For LRO polling with {@link
     * com.google.api.gax.longrunning.OperationTimedPollAlgorithm}, this applies only when {@code
     * initialRpcTimeoutDuration} is positive.
     */
    public abstract Builder setMaxRpcTimeoutDuration(java.time.Duration maxTimeout);

    /** This method is obsolete. Use {@link #getTotalTimeoutDuration()} instead */
    @ObsoleteApi("Use getTotalTimeoutDuration() instead")
    public final org.threeten.bp.Duration getTotalTimeout() {
      return toThreetenDuration(getTotalTimeoutDuration());
    }

    /**
     * TotalTimeout has ultimate control over how long the logic should keep trying the remote call
     * until it gives up completely. The higher the total timeout, the more retries and polls can be
     * attempted. If this value is {@code Duration.ZERO}, then the logic will instead use the number
     * of attempts to determine retries. In the event that both maxAttempts and totalTimeout values
     * are both 0, the logic will not retry. If this value is non-{@code Duration.ZERO}, and the
     * retry duration reaches the timeout value, the logic will give up retrying even if the number
     * of attempts is lower than the maxAttempts value.
     *
     * <p>If there are no configurations, Retries have the default timeout value of {@code
     * Duration.ZERO} and LROs have a default total timeout value of {@code
     * Duration.ofMillis(300000)} (5 minutes).
     */
    public abstract java.time.Duration getTotalTimeoutDuration();

    /** This method is obsolete. Use {@link #getInitialRetryDelayDuration()} instead */
    @ObsoleteApi("Use getInitialRetryDelayDuration() instead")
    public final org.threeten.bp.Duration getInitialRetryDelay() {
      return toThreetenDuration(getInitialRetryDelayDuration());
    }

    /**
     * InitialRetryDelay controls the delay before the first retry/ poll. Subsequent retries and
     * polls will use this value adjusted according to the RetryDelayMultiplier.
     *
     * <p>If there are no configurations, Retries have the default initial retry delay value of
     * {@code Duration.ZERO} and LROs have a default initial poll delay value of {@code
     * Duration.ofMillis(5000)} (5 seconds).
     */
    public abstract java.time.Duration getInitialRetryDelayDuration();

    /**
     * RetryDelayMultiplier controls the change in delay before the next retry or poll. The retry
     * delay of the previous call is multiplied by the RetryDelayMultiplier to calculate the retry
     * delay for the next call.
     *
     * <p>If there are no configurations, Retries have the default retry delay multiplier value of
     * {@code 1.0} and LROs have a default retry delay multiplier of {@code 1.5}.
     */
    public abstract double getRetryDelayMultiplier();

    /**
     * Returns the maximum number of total attempts, including the initial call. See {@link
     * #setMaxAttempts(int)}.
     */
    public abstract int getMaxAttempts();

    /**
     * Jitter determines if the delay time should be randomized. In most cases, if jitter is set to
     * {@code true} the actual delay time is calculated in the following way:
     *
     * <pre>{@code actualDelay = rand_between(0, min(maxRetryDelay, exponentialDelay))}</pre>
     *
     * The default value is {@code true}.
     */
    public abstract boolean isJittered();

    /** This method is obsolete. Use {@link #getMaxRetryDelayDuration()} instead */
    @ObsoleteApi("Use getMaxRetryDelayDuration() instead")
    public final org.threeten.bp.Duration getMaxRetryDelay() {
      return toThreetenDuration(getMaxRetryDelayDuration());
    }

    /**
     * MaxRetryDelay puts a limit on the value of the retry delay, so that the RetryDelayMultiplier
     * can't increase the retry delay higher than this amount.
     *
     * <p>If there are no configurations, Retries have the default max retry delay value of {@code
     * Duration.ZERO} and LROs have a default max poll retry delay value of {@code
     * Duration.ofMillis(45000)} (45 seconds).
     */
    public abstract java.time.Duration getMaxRetryDelayDuration();

    /** This method is obsolete. Use {@link #getInitialRpcTimeoutDuration()} instead */
    @ObsoleteApi("Use getInitialRpcTimeoutDuration() instead")
    public final org.threeten.bp.Duration getInitialRpcTimeout() {
      return toThreetenDuration(getInitialRpcTimeoutDuration());
    }

    /**
     * Returns the RPC timeout applied to the first attempt. See {@link
     * #setInitialRpcTimeoutDuration(java.time.Duration)}.
     */
    public abstract java.time.Duration getInitialRpcTimeoutDuration();

    /**
     * Returns the RPC timeout multiplier applied on each retryable failure. See {@link
     * #setRpcTimeoutMultiplier(double)}.
     */
    public abstract double getRpcTimeoutMultiplier();

    /** This method is obsolete. Use {@link #getMaxRpcTimeoutDuration()} instead */
    @ObsoleteApi("Use getMaxRpcTimeoutDuration() instead")
    public final org.threeten.bp.Duration getMaxRpcTimeout() {
      return toThreetenDuration(getMaxRpcTimeoutDuration());
    }

    /**
     * Returns the upper bound on per-attempt RPC timeouts. See {@link
     * #setMaxRpcTimeoutDuration(java.time.Duration)}.
     */
    public abstract java.time.Duration getMaxRpcTimeoutDuration();

    /** This method is obsolete. Use {@link #setLogicalTimeout(java.time.Duration)} instead. */
    @BetaApi
    @ObsoleteApi("Use setLogicalTimeout(java.time.Duration) instead")
    public Builder setLogicalTimeout(org.threeten.bp.Duration timeout) {
      return setLogicalTimeout(toJavaTimeDuration(timeout));
    }

    /**
     * Configures the timeout settings with the given timeout such that the logical call will take
     * no longer than the given timeout and each RPC attempt will use only the time remaining in the
     * logical call as a timeout.
     *
     * <p>Sets {@code rpcTimeoutMultiplier} to {@code 1.0} and sets {@code
     * initialRpcTimeoutDuration}, {@code maxRpcTimeoutDuration}, and {@code totalTimeoutDuration}
     * to {@code timeout}. Using this method in conjunction with individual {@link RetrySettings}
     * timeout field setters is not advised, because only the order in which they are invoked
     * determines which setter is respected.
     */
    @BetaApi
    public Builder setLogicalTimeout(java.time.Duration timeout) {
      return setRpcTimeoutMultiplier(1)
          .setInitialRpcTimeoutDuration(timeout)
          .setMaxRpcTimeoutDuration(timeout)
          .setTotalTimeoutDuration(timeout);
    }

    abstract RetrySettings autoBuild();

    /**
     * Validates and builds an immutable {@link RetrySettings} instance.
     *
     * @throws IllegalStateException if any duration or {@code maxAttempts} is negative, either
     *     multiplier is less than {@code 1.0}, {@code maxRetryDelayDuration} is shorter than {@code
     *     initialRetryDelayDuration}, or {@code maxRpcTimeoutDuration} is shorter than {@code
     *     initialRpcTimeoutDuration}
     */
    public RetrySettings build() {
      RetrySettings params = autoBuild();
      if (params.getTotalTimeoutDuration().toMillis() < 0) {
        throw new IllegalStateException("total timeout must not be negative");
      }
      if (params.getInitialRetryDelayDuration().toMillis() < 0) {
        throw new IllegalStateException("initial retry delay must not be negative");
      }
      if (params.getRetryDelayMultiplier() < 1.0) {
        throw new IllegalStateException("retry delay multiplier must be at least 1");
      }
      if (params.getMaxRetryDelayDuration().compareTo(params.getInitialRetryDelayDuration()) < 0) {
        throw new IllegalStateException("max retry delay must not be shorter than initial delay");
      }
      if (params.getMaxAttempts() < 0) {
        throw new IllegalStateException("max attempts must be non-negative");
      }
      if (params.getInitialRpcTimeoutDuration().toMillis() < 0) {
        throw new IllegalStateException("initial rpc timeout must not be negative");
      }
      if (params.getMaxRpcTimeoutDuration().compareTo(params.getInitialRpcTimeoutDuration()) < 0) {
        throw new IllegalStateException("max rpc timeout must not be shorter than initial timeout");
      }
      if (params.getRpcTimeoutMultiplier() < 1.0) {
        throw new IllegalStateException("rpc timeout multiplier must be at least 1");
      }
      return params;
    }

    /**
     * Copies non-null duration fields, multipliers {@code >= 1.0}, {@code maxAttempts}, and {@code
     * jittered} from {@code newSettings} onto this builder.
     *
     * <p>Because {@link RetrySettings#newBuilder()} initializes all durations to {@link
     * java.time.Duration#ZERO}, multipliers to {@code 1.0}, and {@code maxAttempts} to {@code 0},
     * merging a fresh builder resets unset fields to those defaults. Mutate {@link
     * RetrySettings#toBuilder()} directly when changing a subset of fields.
     */
    public RetrySettings.Builder merge(RetrySettings.Builder newSettings) {
      if (newSettings.getTotalTimeoutDuration() != null) {
        setTotalTimeoutDuration(newSettings.getTotalTimeoutDuration());
      }
      if (newSettings.getInitialRetryDelayDuration() != null) {
        setInitialRetryDelayDuration(newSettings.getInitialRetryDelayDuration());
      }
      if (newSettings.getRetryDelayMultiplier() >= 1) {
        setRetryDelayMultiplier(newSettings.getRetryDelayMultiplier());
      }
      if (newSettings.getMaxRetryDelayDuration() != null) {
        setMaxRetryDelayDuration(newSettings.getMaxRetryDelayDuration());
      }
      setMaxAttempts(newSettings.getMaxAttempts());
      setJittered(newSettings.isJittered());
      if (newSettings.getInitialRpcTimeoutDuration() != null) {
        setInitialRpcTimeoutDuration(newSettings.getInitialRpcTimeoutDuration());
      }
      if (newSettings.getRpcTimeoutMultiplier() >= 1) {
        setRpcTimeoutMultiplier(newSettings.getRpcTimeoutMultiplier());
      }
      if (newSettings.getMaxRpcTimeoutDuration() != null) {
        setMaxRpcTimeoutDuration(newSettings.getMaxRpcTimeoutDuration());
      }
      return this;
    }
  }
}

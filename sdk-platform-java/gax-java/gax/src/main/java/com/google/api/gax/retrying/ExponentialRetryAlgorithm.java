/*
 * Copyright 2017 Google LLC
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

import static com.google.common.base.Preconditions.checkNotNull;

import com.google.api.core.ApiClock;
import com.google.api.core.InternalApi;
import java.util.concurrent.ThreadLocalRandom;
import org.jspecify.annotations.NullMarked;

/**
 * Timed retry algorithm that computes jittered exponential backoff delays and scaled per-attempt
 * RPC timeouts from a {@link RetrySettings} configuration.
 *
 * <ul>
 *   <li><b>Initial attempt:</b> Executes immediately. When {@code totalTimeout} is positive, its
 *       RPC timeout is {@code min(initialRpcTimeout, totalTimeout)}. Otherwise it uses {@code
 *       initialRpcTimeout}.
 *   <li><b>Retry attempts:</b> On every retryable failure, scales both the retry delay (randomly
 *       jittered between {@code 0} and the computed delay) and the previous RPC timeout. When
 *       {@code totalTimeout} is positive, each attempt's RPC timeout is also capped to the
 *       remaining total timeout minus the jittered delay.
 *   <li><b>Termination:</b> Stops when both {@code totalTimeout} and {@code maxAttempts} are zero,
 *       when the remaining {@code totalTimeout} (including the next retry delay) is exhausted, or
 *       when {@code maxAttempts > 0} and total attempts reach {@code maxAttempts}.
 * </ul>
 *
 * <p>This class is thread-safe.
 *
 * @see RetrySettings
 * @see <a href="https://docs.cloud.google.com/java/docs/client-retries">Configure client-side
 *     retries</a>
 */
@NullMarked
public class ExponentialRetryAlgorithm implements TimedRetryAlgorithmWithContext {

  private final RetrySettings globalSettings;
  private final ApiClock clock;

  /**
   * Creates a new exponential retry algorithm instance.
   *
   * @param globalSettings global retry settings (attempt independent)
   * @param clock clock to use for time-specific calculations
   * @throws NullPointerException if either {@code globalSettings} or {@code clock} is null
   */
  public ExponentialRetryAlgorithm(RetrySettings globalSettings, ApiClock clock) {
    this.globalSettings = checkNotNull(globalSettings);
    this.clock = checkNotNull(clock);
  }

  /**
   * Creates a first attempt {@link TimedAttemptSettings}. The first attempt is configured to be
   * executed immediately.
   *
   * @return first attempt settings
   */
  @Override
  public TimedAttemptSettings createFirstAttempt() {
    return TimedAttemptSettings.newBuilder()
        .setGlobalSettings(globalSettings)
        .setRetryDelayDuration(java.time.Duration.ZERO)
        .setRpcTimeoutDuration(getInitialTimeout(globalSettings))
        .setRandomizedRetryDelayDuration(java.time.Duration.ZERO)
        .setAttemptCount(0)
        .setOverallAttemptCount(0)
        .setFirstAttemptStartTimeNanos(clock.nanoTime())
        .build();
  }

  /**
   * Creates a first attempt {@link TimedAttemptSettings}. The first attempt is configured to be
   * executed immediately.
   *
   * @param context a {@link RetryingContext} that can contain custom {@link RetrySettings} and
   *     retryable codes
   * @return first attempt settings
   */
  @Override
  public TimedAttemptSettings createFirstAttempt(RetryingContext context) {
    if (context.getRetrySettings() == null) {
      return createFirstAttempt();
    }

    RetrySettings retrySettings = context.getRetrySettings();

    return TimedAttemptSettings.newBuilder()
        // Use the given retrySettings rather than the settings this was created with.
        // Attempts created using the TimedAttemptSettings built here will use these
        // retrySettings, but a new call will not (unless overridden again).
        .setGlobalSettings(retrySettings)
        .setRpcTimeoutDuration(getInitialTimeout(retrySettings))
        .setRetryDelayDuration(java.time.Duration.ZERO)
        .setRandomizedRetryDelayDuration(java.time.Duration.ZERO)
        .setAttemptCount(0)
        .setOverallAttemptCount(0)
        .setFirstAttemptStartTimeNanos(clock.nanoTime())
        .build();
  }

  /**
   * Creates a next attempt {@link TimedAttemptSettings}. Increments the attempt count, computes the
   * jittered exponential retry delay, and scales the per-attempt RPC timeout by {@link
   * RetrySettings#getRpcTimeoutMultiplier()} (capped at {@link
   * RetrySettings#getMaxRpcTimeoutDuration()} and the remaining {@link
   * RetrySettings#getTotalTimeoutDuration()} minus the jittered delay).
   *
   * @param previousSettings previous attempt settings
   * @return next attempt settings
   */
  @Override
  public TimedAttemptSettings createNextAttempt(TimedAttemptSettings previousSettings) {
    RetrySettings settings = previousSettings.getGlobalSettings();

    // The retry delay is determined as follows:
    //     attempt #0  - not used (initial attempt is always made immediately);
    //     attempt #1  - use initialRetryDelay;
    //     attempt #2+ - use the calculated value (i.e. the following if statement is true only
    //                   if we are about to calculate the value for the upcoming 2nd+ attempt).
    long newRetryDelay = settings.getInitialRetryDelayDuration().toMillis();
    if (previousSettings.getAttemptCount() > 0) {
      newRetryDelay =
          (long)
              (settings.getRetryDelayMultiplier()
                  * previousSettings.getRetryDelayDuration().toMillis());
      newRetryDelay = Math.min(newRetryDelay, settings.getMaxRetryDelayDuration().toMillis());
    }
    java.time.Duration randomDelay = java.time.Duration.ofMillis(nextRandomLong(newRetryDelay));

    // The rpc timeout is determined as follows:
    //     attempt #0  - use the initialRpcTimeout;
    //     attempt #1+ - use the calculated value, or the time remaining in totalTimeout if the
    //                   calculated value would exceed the totalTimeout.
    long newRpcTimeout =
        (long)
            (settings.getRpcTimeoutMultiplier()
                * previousSettings.getRpcTimeoutDuration().toMillis());
    newRpcTimeout = Math.min(newRpcTimeout, settings.getMaxRpcTimeoutDuration().toMillis());

    // The totalTimeout could be zero if a callable is only using maxAttempts to limit retries.
    // If set, calculate time remaining in the totalTimeout since the start, taking into account the
    // next attempt's delay, in order to truncate the RPC timeout should it exceed the totalTimeout.
    if (!settings.getTotalTimeoutDuration().isZero()) {
      java.time.Duration timeElapsed =
          java.time.Duration.ofNanos(clock.nanoTime())
              .minus(java.time.Duration.ofNanos(previousSettings.getFirstAttemptStartTimeNanos()));
      java.time.Duration timeLeft =
          settings.getTotalTimeoutDuration().minus(timeElapsed).minus(randomDelay);

      // If timeLeft at this point is < 0, the shouldRetry logic will prevent
      // the attempt from being made as it would exceed the totalTimeout. A negative RPC timeout
      // will result in a deadline in the past, which will always fail prior to making a
      // network call.
      newRpcTimeout = Math.min(newRpcTimeout, timeLeft.toMillis());
    }

    return TimedAttemptSettings.newBuilder()
        .setGlobalSettings(previousSettings.getGlobalSettings())
        .setRetryDelayDuration(java.time.Duration.ofMillis(newRetryDelay))
        .setRpcTimeoutDuration(java.time.Duration.ofMillis(newRpcTimeout))
        .setRandomizedRetryDelayDuration(randomDelay)
        .setAttemptCount(previousSettings.getAttemptCount() + 1)
        .setOverallAttemptCount(previousSettings.getOverallAttemptCount() + 1)
        .setFirstAttemptStartTimeNanos(previousSettings.getFirstAttemptStartTimeNanos())
        .build();
  }

  /**
   * Creates a next attempt {@link TimedAttemptSettings}. The implementation increments the current
   * attempt count and uses randomized exponential backoff factor for calculating next attempt
   * execution time.
   *
   * @param context a {@link RetryingContext} that can contain custom {@link RetrySettings} and
   *     retryable codes
   * @param previousSettings previous attempt settings
   * @return next attempt settings
   */
  @Override
  public TimedAttemptSettings createNextAttempt(
      RetryingContext context, TimedAttemptSettings previousSettings) {
    // The RetrySettings from the context are not used here, as they have already been set as the
    // global settings during the creation of the initial attempt.
    return createNextAttempt(previousSettings);
  }

  /**
   * Returns {@code true} if another attempt should be made, or {@code false} otherwise.
   *
   * <p>Returns {@code false} when both {@code totalTimeout} is {@link java.time.Duration#ZERO} and
   * {@code maxAttempts} is {@code 0}, when a positive {@code totalTimeout} has no time remaining
   * after accounting for the scheduled retry delay, or when {@code maxAttempts > 0} and {@code
   * nextAttemptSettings.getAttemptCount() >= maxAttempts} (since {@code maxAttempts} counts total
   * attempts including the initial call).
   *
   * @param nextAttemptSettings attempt settings, which will be used for the next attempt, if
   *     accepted
   * @return {@code true} if {@code nextAttemptSettings} does not exceed either {@code maxAttempts}
   *     or {@code totalTimeout}, or {@code false} otherwise
   */
  @Override
  public boolean shouldRetry(TimedAttemptSettings nextAttemptSettings) {
    RetrySettings globalSettings = nextAttemptSettings.getGlobalSettings();

    int maxAttempts = globalSettings.getMaxAttempts();
    java.time.Duration totalTimeout = globalSettings.getTotalTimeoutDuration();

    // If total timeout and maxAttempts is not set then do not attempt retry.
    if (totalTimeout.isZero() && maxAttempts == 0) {
      return false;
    }

    long totalTimeSpentNanos =
        clock.nanoTime()
            - nextAttemptSettings.getFirstAttemptStartTimeNanos()
            + nextAttemptSettings.getRandomizedRetryDelayDuration().toNanos();

    java.time.Duration timeLeft =
        totalTimeout.minus(java.time.Duration.ofNanos(totalTimeSpentNanos));
    // Convert time spent to milliseconds to standardize the units being used for
    // retries. Otherwise, we would be using nanoseconds to determine if retries
    // should be attempted and milliseconds for retry delays and rpc timeouts
    long timeLeftMs = timeLeft.toMillis();
    // If totalTimeout limit is defined, check that it hasn't been crossed.
    if (!totalTimeout.isZero() && shouldRPCTerminate(timeLeftMs)) {
      return false;
    }

    // If maxAttempts limit is defined, check that it hasn't been crossed
    if (maxAttempts > 0 && nextAttemptSettings.getAttemptCount() >= maxAttempts) {
      return false;
    }

    // No limits crossed
    return true;
  }

  // For non-LRO RPCs, do not attempt to retry if the totalTime spend is over
  // the totalTimeout (timeout is in the past) or at the totalTimeout (timeout
  // will occur immediately). For any other value, the deadlineScheduler will
  // terminate in the future (even if the timeout is small).
  @InternalApi
  protected boolean shouldRPCTerminate(long timeLeftMs) {
    return timeLeftMs <= 0;
  }

  /**
   * Returns {@code true} if another attempt should be made, or {@code false} otherwise.
   *
   * @param context a {@link RetryingContext} that can contain custom {@link RetrySettings} and
   *     retryable codes. Ignored by this implementation.
   * @param nextAttemptSettings attempt settings, which will be used for the next attempt, if
   *     accepted
   * @return {@code true} if {@code nextAttemptSettings} does not exceed either maxAttempts limit or
   *     totalTimeout limit, or {@code false} otherwise
   */
  @Override
  public boolean shouldRetry(RetryingContext context, TimedAttemptSettings nextAttemptSettings) {
    // The RetrySettings from the context are not used here, as they have already been set as the
    // global settings during the creation of the initial attempt.
    return shouldRetry(nextAttemptSettings);
  }

  // Injecting Random is not possible here, as Random does not provide nextLong(long bound) method
  protected long nextRandomLong(long bound) {
    return bound > 0 && globalSettings.isJittered() // Jitter check needed for testing purposes.
        ? ThreadLocalRandom.current().nextLong(bound)
        : bound;
  }

  /**
   * Returns the timeout of the first attempt. The initial timeout will be min(initialRpcTimeout,
   * totalTimeout) if totalTimeout is set.
   */
  private java.time.Duration getInitialTimeout(RetrySettings retrySettings) {
    // If the totalTimeout is zero (not set), then retries are capped by the max attempt
    // number. The first attempt will use the initialRpcTimeout value for RPC timeout.
    long totalTimeout = retrySettings.getTotalTimeout().toMillis();
    return totalTimeout == 0
        ? retrySettings.getInitialRpcTimeoutDuration()
        : java.time.Duration.ofMillis(
            Math.min(retrySettings.getInitialRpcTimeout().toMillis(), totalTimeout));
  }
}

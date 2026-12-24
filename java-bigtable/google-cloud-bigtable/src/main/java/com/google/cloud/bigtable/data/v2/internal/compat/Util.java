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
package com.google.cloud.bigtable.data.v2.internal.compat;

import com.google.api.gax.grpc.GrpcCallContext;
import com.google.api.gax.retrying.RetrySettings;
import com.google.common.annotations.VisibleForTesting;
import com.google.common.base.Preconditions;
import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.google.common.cache.RemovalListener;
import io.grpc.Context;
import io.grpc.Deadline;
import java.io.Closeable;
import java.time.Duration;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public class Util {
  @VisibleForTesting static final Duration MAX_SAFE_DURATION = Duration.ofDays(365);
  private static final long MAX_SAFE_NANOS = MAX_SAFE_DURATION.toNanos();

  public static <K, V extends Closeable> LoadingCache<K, V> createSessionMap(
      Function<K, V> factory) {
    return CacheBuilder.newBuilder()
        .expireAfterAccess(Duration.ofMinutes(5))
        .removalListener(
            (RemovalListener<K, V>)
                notification -> {
                  try {
                    @SuppressWarnings("DataFlowIssue")
                    @Nonnull
                    V value = notification.getValue();
                    //noinspection DataFlowIssue
                    value.close();
                  } catch (Exception e) {
                    // TODO log
                  }
                })
        .build(
            new CacheLoader<K, V>() {
              @Override
              @Nonnull
              public V load(@Nonnull K key) {
                return factory.apply(key);
              }
            });
  }

  /**
   * Derives a total timeout from {@code retrySettings}, returning {@code null} if no timeout can be
   * derived. Derived and configured positive values are clamped to {@link #MAX_SAFE_DURATION}.
   */
  @Nullable
  public static Duration extractTimeout(@Nullable RetrySettings retrySettings) {
    if (retrySettings == null) {
      return null;
    }
    Duration totalTimeout = retrySettings.getTotalTimeoutDuration();
    if (!totalTimeout.isZero() && !totalTimeout.isNegative()) {
      return clampDuration(totalTimeout);
    }

    Duration initialRpcTimeout = retrySettings.getInitialRpcTimeoutDuration();
    if (initialRpcTimeout.isZero() || initialRpcTimeout.isNegative()) {
      return null;
    }

    int maxAttempts = retrySettings.getMaxAttempts();
    if (maxAttempts <= 1) {
      return clampDuration(initialRpcTimeout);
    }

    long attemptTimeoutNanos = toClampedNanos(initialRpcTimeout);
    long totalNanos = attemptTimeoutNanos;

    Duration initialRetryDelay = retrySettings.getInitialRetryDelayDuration();
    Duration maxRetryDelay = retrySettings.getMaxRetryDelayDuration();
    long retryDelayNanos =
        (initialRetryDelay.isZero() || initialRetryDelay.isNegative())
            ? 0L
            : toClampedNanos(initialRetryDelay);
    long maxRetryDelayNanos =
        (maxRetryDelay.isZero() || maxRetryDelay.isNegative()) ? 0L : toClampedNanos(maxRetryDelay);
    long maxRpcTimeoutNanos = toClampedNanos(retrySettings.getMaxRpcTimeoutDuration());
    double retryDelayMultiplier = retrySettings.getRetryDelayMultiplier();
    double rpcTimeoutMultiplier = retrySettings.getRpcTimeoutMultiplier();

    for (int attempt = 1; attempt < maxAttempts; attempt++) {
      long prevAttemptTimeout = attemptTimeoutNanos;
      long prevRetryDelay = retryDelayNanos;
      if (attempt >= 2) {
        retryDelayNanos = scaleCapped(retryDelayNanos, retryDelayMultiplier, maxRetryDelayNanos);
      }
      attemptTimeoutNanos =
          scaleCapped(attemptTimeoutNanos, rpcTimeoutMultiplier, maxRpcTimeoutNanos);
      totalNanos = addCapped(totalNanos, retryDelayNanos, MAX_SAFE_NANOS);
      totalNanos = addCapped(totalNanos, attemptTimeoutNanos, MAX_SAFE_NANOS);
      if (totalNanos >= MAX_SAFE_NANOS) {
        break;
      }
      if (attempt >= 2
          && attemptTimeoutNanos == prevAttemptTimeout
          && retryDelayNanos == prevRetryDelay) {
        long perAttemptNanos = addCapped(retryDelayNanos, attemptTimeoutNanos, MAX_SAFE_NANOS);
        long remainingAttempts = (long) maxAttempts - 1L - attempt;
        if (remainingAttempts > 0 && perAttemptNanos > 0) {
          long remainingBudget = MAX_SAFE_NANOS - totalNanos;
          if (remainingAttempts > remainingBudget / perAttemptNanos) {
            totalNanos = MAX_SAFE_NANOS;
          } else {
            totalNanos += remainingAttempts * perAttemptNanos;
          }
        }
        break;
      }
    }

    return Duration.ofNanos(totalNanos);
  }

  /**
   * Computes the effective gRPC {@link Deadline} for a virtual RPC from the ambient {@link
   * Context}, {@code CallOptions}, per-call or stub {@link RetrySettings}, or {@code
   * defaultTimeout}.
   *
   * <p>Nanosecond precision is preserved so sub-millisecond fractional durations (for example
   * {@code 1.5 ms} or {@code 0.5 ms}) are not truncated by {@code toMillis()}; note that downstream
   * virtual RPC execution in {@code VRpcImpl} still rejects deadlines with less than {@code 1 ms}
   * remaining and {@code RetryingVRpc} disables retries at {@code <= 1 ms}.
   */
  @Nonnull
  public static Deadline extractDeadline(
      @Nullable GrpcCallContext callContext,
      @Nullable Duration stubTimeout,
      @Nonnull Duration defaultTimeout) {
    return extractDeadline(callContext, stubTimeout, defaultTimeout, Deadline.getSystemTicker());
  }

  @VisibleForTesting
  @Nonnull
  static Deadline extractDeadline(
      @Nullable GrpcCallContext callContext,
      @Nullable Duration stubTimeout,
      @Nonnull Duration defaultTimeout,
      @Nonnull Deadline.Ticker ticker) {
    if (stubTimeout != null) {
      Preconditions.checkArgument(
          !stubTimeout.isZero() && !stubTimeout.isNegative(),
          "stubTimeout must be positive if non-null: %s",
          stubTimeout);
    }
    Preconditions.checkNotNull(defaultTimeout, "defaultTimeout can't be null");
    Preconditions.checkArgument(
        !defaultTimeout.isZero() && !defaultTimeout.isNegative(),
        "defaultTimeout must be positive: %s",
        defaultTimeout);
    Preconditions.checkNotNull(ticker, "ticker can't be null");

    // NOTE: ignoring callContext.timeout because its an attempt timeout
    @Nullable
    Duration retryTimeout =
        (callContext != null && callContext.getRetrySettings() != null)
            ? extractTimeout(callContext.getRetrySettings())
            : stubTimeout;

    Deadline effectiveDeadline = Context.current().getDeadline();
    Deadline grpcCallDeadline =
        (callContext != null && callContext.getCallOptions() != null)
            ? callContext.getCallOptions().getDeadline()
            : null;
    if (grpcCallDeadline != null
        && (effectiveDeadline == null || grpcCallDeadline.isBefore(effectiveDeadline))) {
      effectiveDeadline = grpcCallDeadline;
    }

    if (retryTimeout != null) {
      Deadline retryDeadline =
          Deadline.after(toClampedNanos(retryTimeout), TimeUnit.NANOSECONDS, ticker);
      if (effectiveDeadline == null || retryDeadline.isBefore(effectiveDeadline)) {
        effectiveDeadline = retryDeadline;
      }
    }

    if (effectiveDeadline == null) {
      return Deadline.after(toClampedNanos(defaultTimeout), TimeUnit.NANOSECONDS, ticker);
    }
    return effectiveDeadline;
  }

  private static Duration clampDuration(Duration duration) {
    return duration.compareTo(MAX_SAFE_DURATION) >= 0 ? MAX_SAFE_DURATION : duration;
  }

  private static long toClampedNanos(Duration duration) {
    if (duration.isZero() || duration.isNegative()) {
      return 0L;
    }
    if (duration.compareTo(MAX_SAFE_DURATION) >= 0) {
      return MAX_SAFE_NANOS;
    }
    return duration.toNanos();
  }

  private static double sanitizeMultiplier(double multiplier) {
    if (Double.isNaN(multiplier) || multiplier < 1.0) {
      return 1.0;
    }
    return multiplier;
  }

  private static long scaleCapped(long value, double multiplier, long max) {
    if (value <= 0 || max <= 0) {
      return 0L;
    }
    double sanitized = sanitizeMultiplier(multiplier);
    if (sanitized == 1.0) {
      return Math.min(value, max);
    }
    double scaled = value * sanitized;
    if (Double.isNaN(scaled) || scaled >= max) {
      return max;
    }
    return (long) scaled;
  }

  private static long addCapped(long a, long b, long cap) {
    if (a >= cap) {
      return cap;
    }
    if (b >= cap - a) {
      return cap;
    }
    return a + b;
  }
}

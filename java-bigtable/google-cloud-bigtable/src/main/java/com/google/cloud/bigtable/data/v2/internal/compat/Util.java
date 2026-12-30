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

    // Sum the maxAttempts RPC timeouts and the (maxAttempts - 1) unjittered retry delays between
    // them (matching GAX ExponentialRetryAlgorithm's upper bound). Computed in double nanos to
    // avoid long overflow; 53-bit precision stays within a few nanoseconds even at 365 days.
    double totalNanos =
        sumCappedGeometric(
                toClampedNanos(initialRpcTimeout),
                retrySettings.getRpcTimeoutMultiplier(),
                toClampedNanos(retrySettings.getMaxRpcTimeoutDuration()),
                maxAttempts)
            + sumCappedGeometric(
                toClampedNanos(retrySettings.getInitialRetryDelayDuration()),
                retrySettings.getRetryDelayMultiplier(),
                toClampedNanos(retrySettings.getMaxRetryDelayDuration()),
                maxAttempts - 1);
    return totalNanos >= MAX_SAFE_NANOS
        ? MAX_SAFE_DURATION
        : Duration.ofNanos(Math.round(totalNanos));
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

  /**
   * Computes the O(1) closed-form sum of {@code count} terms of a capped geometric series: {@code
   * initial, min(initial * r, cap), min(initial * r^2, cap), ...}, where {@code r = multiplier} and
   * {@code cap = max(initialNanos, maxNanos)}.
   *
   * <p>When {@code 1 < r < +Infinity} and {@code initial < cap}, the series splits into two parts
   * at the point where exponential growth reaches {@code cap}:
   *
   * <ul>
   *   <li><b>Uncapped prefix:</b> terms {@code 0 .. uncapped - 1} satisfy {@code initial * r^k <=
   *       cap}, so solving {@code initial * r^k = cap} for {@code k} gives {@code uncapped =
   *       min(count, floor(log(cap / initial) / log(r)) + 1)}. Their sum uses the geometric series
   *       formula {@code initial * (r^uncapped - 1) / (r - 1)}, computed via {@code
   *       Math.expm1(uncapped * Math.log(r))} to avoid cancellation error when {@code r} is very
   *       close to {@code 1.0}. (When {@code uncapped == 1}, the prefix is just {@code initial},
   *       avoiding {@code expm1} overflow for huge finite multipliers like {@link
   *       Double#MAX_VALUE}.)
   *   <li><b>Capped tail:</b> the remaining {@code count - uncapped} terms all hit {@code cap},
   *       contributing {@code cap * (count - uncapped)}.
   * </ul>
   */
  private static double sumCappedGeometric(
      long initialNanos, double multiplier, long maxNanos, int count) {
    if (initialNanos <= 0 || count <= 0) {
      return 0.0;
    }
    long capNanos = Math.max(initialNanos, maxNanos);
    double initial = (double) initialNanos;
    double cap = (double) capNanos;
    if (Double.isNaN(multiplier) || multiplier <= 1.0 || initial >= cap) {
      return initial * count;
    }
    if (Double.isInfinite(multiplier)) {
      return initial + cap * (count - 1);
    }
    double logMultiplier = Math.log(multiplier);
    int uncapped =
        (int) Math.min((double) count, Math.floor(Math.log(cap / initial) / logMultiplier) + 1.0);
    double uncappedSum =
        uncapped == 1
            ? initial
            : initial * Math.expm1(uncapped * logMultiplier) / (multiplier - 1.0);
    return uncappedSum + cap * (count - uncapped);
  }
}

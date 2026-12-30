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

import static com.google.common.truth.Truth.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.google.api.gax.grpc.GrpcCallContext;
import com.google.api.gax.retrying.RetrySettings;
import io.grpc.CallOptions;
import io.grpc.Context;
import io.grpc.Deadline;
import java.time.Duration;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;

class UtilTest {

  private static final Duration READ_ROW_DEFAULT = Duration.ofMinutes(10);
  private static final Duration READ_ROWS_DEFAULT = Duration.ofHours(12);
  private static final Duration MUTATE_ROW_DEFAULT = Duration.ofSeconds(60);
  private static final Duration BULK_MUTATE_ROWS_DEFAULT = Duration.ofMinutes(10);
  private static final Duration CHECK_AND_MUTATE_ROW_DEFAULT = Duration.ofSeconds(20);
  private static final Duration READ_MODIFY_WRITE_ROW_DEFAULT = Duration.ofSeconds(20);

  private static class FakeTicker extends Deadline.Ticker {
    private long nowNanos;

    FakeTicker(long nowNanos) {
      this.nowNanos = nowNanos;
    }

    @Override
    public long nanoTime() {
      return nowNanos;
    }
  }

  @Test
  void extractTimeout_nullRetrySettings_returnsNull() {
    assertThat(Util.extractTimeout(null)).isNull();
  }

  @Test
  void extractTimeout_zeroTotalTimeout_maxAttemptsZero_usesInitialRpcTimeout() {
    RetrySettings settings =
        RetrySettings.newBuilder()
            .setTotalTimeoutDuration(Duration.ZERO)
            .setMaxAttempts(0)
            .setInitialRpcTimeoutDuration(Duration.ofMillis(500))
            .setMaxRpcTimeoutDuration(Duration.ofSeconds(5))
            .setInitialRetryDelayDuration(Duration.ofMillis(100))
            .setMaxRetryDelayDuration(Duration.ofSeconds(1))
            .build();

    assertThat(Util.extractTimeout(settings)).isEqualTo(Duration.ofMillis(500));

    FakeTicker ticker = new FakeTicker(1_000_000L);
    Deadline deadline =
        Util.extractDeadline(
            GrpcCallContext.createDefault(),
            Util.extractTimeout(settings),
            READ_ROW_DEFAULT,
            ticker);
    assertThat(deadline.timeRemaining(TimeUnit.MILLISECONDS)).isEqualTo(500);
  }

  @Test
  void extractTimeout_zeroTotalTimeout_maxAttemptsOne_usesInitialRpcTimeoutWithoutDelay() {
    RetrySettings settings =
        RetrySettings.newBuilder()
            .setTotalTimeoutDuration(Duration.ZERO)
            .setMaxAttempts(1)
            .setInitialRpcTimeoutDuration(Duration.ofMillis(500))
            .setMaxRpcTimeoutDuration(Duration.ofSeconds(5))
            .setInitialRetryDelayDuration(Duration.ofSeconds(10))
            .setMaxRetryDelayDuration(Duration.ofSeconds(10))
            .build();

    assertThat(Util.extractTimeout(settings)).isEqualTo(Duration.ofMillis(500));
  }

  @Test
  void extractTimeout_zeroTotalTimeout_maxAttemptsOne_initialExceedsDefault_notShrunk() {
    RetrySettings settings =
        RetrySettings.newBuilder()
            .setTotalTimeoutDuration(Duration.ZERO)
            .setMaxAttempts(1)
            .setInitialRpcTimeoutDuration(Duration.ofSeconds(120))
            .setMaxRpcTimeoutDuration(Duration.ofSeconds(120))
            .build();

    Duration timeout = Util.extractTimeout(settings);
    assertThat(timeout).isEqualTo(Duration.ofSeconds(120));

    FakeTicker ticker = new FakeTicker(1_000_000L);
    Deadline deadline = Util.extractDeadline(null, timeout, MUTATE_ROW_DEFAULT, ticker);
    assertThat(deadline.timeRemaining(TimeUnit.SECONDS)).isEqualTo(120);
  }

  @Test
  void extractTimeout_zeroTotalTimeout_multiAttemptExceedingOpDefault_notShrunk() {
    RetrySettings settings =
        RetrySettings.newBuilder()
            .setTotalTimeoutDuration(Duration.ZERO)
            .setMaxAttempts(5)
            .setInitialRpcTimeoutDuration(Duration.ofSeconds(20))
            .setRpcTimeoutMultiplier(1.0)
            .setMaxRpcTimeoutDuration(Duration.ofSeconds(20))
            .setInitialRetryDelayDuration(Duration.ofMillis(10))
            .setRetryDelayMultiplier(2.0)
            .setMaxRetryDelayDuration(Duration.ofSeconds(60))
            .build();

    // 5 * 20s + (10 + 20 + 40 + 80)ms = 100_150ms (not shrunk to mutateRow's 60s default)
    Duration timeout = Util.extractTimeout(settings);
    assertThat(timeout).isEqualTo(Duration.ofMillis(100_150));

    FakeTicker ticker = new FakeTicker(1_000_000L);
    Deadline deadline = Util.extractDeadline(null, timeout, MUTATE_ROW_DEFAULT, ticker);
    assertThat(deadline.timeRemaining(TimeUnit.MILLISECONDS)).isEqualTo(100_150);
  }

  @Test
  void extractTimeout_zeroTotalTimeout_maxAttemptsThree_computesExponentialSum() {
    RetrySettings settings =
        RetrySettings.newBuilder()
            .setTotalTimeoutDuration(Duration.ZERO)
            .setMaxAttempts(3)
            .setInitialRpcTimeoutDuration(Duration.ofMillis(500))
            .setRpcTimeoutMultiplier(2.0)
            .setMaxRpcTimeoutDuration(Duration.ofMillis(1000))
            .setInitialRetryDelayDuration(Duration.ofMillis(10))
            .setRetryDelayMultiplier(2.0)
            .setMaxRetryDelayDuration(Duration.ofMillis(100))
            .build();

    // 500 + (10 + 1000) + (20 + 1000) = 2530ms
    assertThat(Util.extractTimeout(settings)).isEqualTo(Duration.ofMillis(2530));
  }

  @Test
  void extractTimeout_positiveTotalTimeout_staysAuthoritativeOverMaxAttempts() {
    RetrySettings settings =
        RetrySettings.newBuilder()
            .setTotalTimeoutDuration(Duration.ofMinutes(10))
            .setMaxAttempts(1)
            .setInitialRpcTimeoutDuration(Duration.ofMillis(500))
            .setMaxRpcTimeoutDuration(Duration.ofMillis(500))
            .build();

    assertThat(Util.extractTimeout(settings)).isEqualTo(Duration.ofMinutes(10));
  }

  @Test
  void extractTimeout_maxValueAttempts_capsAtMaxSafeDuration() {
    RetrySettings settings =
        RetrySettings.newBuilder()
            .setTotalTimeoutDuration(Duration.ZERO)
            .setMaxAttempts(Integer.MAX_VALUE)
            .setInitialRpcTimeoutDuration(Duration.ofSeconds(1))
            .setRpcTimeoutMultiplier(1.5)
            .setMaxRpcTimeoutDuration(Duration.ofSeconds(10))
            .setInitialRetryDelayDuration(Duration.ofMillis(10))
            .setRetryDelayMultiplier(2.0)
            .setMaxRetryDelayDuration(Duration.ofSeconds(1))
            .build();

    assertThat(Util.extractTimeout(settings)).isEqualTo(Util.MAX_SAFE_DURATION);
  }

  @Test
  void extractTimeout_maxValueAttempts_tinyRpcTimeout_computesInO1() {
    RetrySettings settings =
        RetrySettings.newBuilder()
            .setTotalTimeoutDuration(Duration.ZERO)
            .setMaxAttempts(Integer.MAX_VALUE)
            .setInitialRpcTimeoutDuration(Duration.ofNanos(1))
            .setRpcTimeoutMultiplier(1.0)
            .setMaxRpcTimeoutDuration(Duration.ofNanos(1))
            .build();

    assertThat(Util.extractTimeout(settings)).isEqualTo(Duration.ofNanos(Integer.MAX_VALUE));

    // Near-1 multiplier also completes in O(1) without iterating or losing precision.
    RetrySettings nearOneMultiplier =
        RetrySettings.newBuilder()
            .setTotalTimeoutDuration(Duration.ZERO)
            .setMaxAttempts(Integer.MAX_VALUE)
            .setInitialRpcTimeoutDuration(Duration.ofNanos(1))
            .setRpcTimeoutMultiplier(1.0 + 1e-7)
            .setMaxRpcTimeoutDuration(Util.MAX_SAFE_DURATION)
            .build();

    assertThat(Util.extractTimeout(nearOneMultiplier)).isEqualTo(Util.MAX_SAFE_DURATION);
  }

  @Test
  void extractTimeout_zeroTotalTimeout_zeroInitialRpcTimeout_returnsNullDespiteRetryDelay() {
    RetrySettings settings =
        RetrySettings.newBuilder()
            .setTotalTimeoutDuration(Duration.ZERO)
            .setMaxAttempts(3)
            .setInitialRpcTimeoutDuration(Duration.ZERO)
            .setMaxRpcTimeoutDuration(Duration.ZERO)
            .setInitialRetryDelayDuration(Duration.ofMillis(100))
            .setMaxRetryDelayDuration(Duration.ofMillis(100))
            .build();

    assertThat(Util.extractTimeout(settings)).isNull();
  }

  @Test
  void extractDeadline_zeroTimeouts_noAmbientOrCallOptions_usesOpFallback() {
    FakeTicker ticker = new FakeTicker(5_000_000L);
    RetrySettings zeroSettings =
        RetrySettings.newBuilder()
            .setTotalTimeoutDuration(Duration.ZERO)
            .setInitialRpcTimeoutDuration(Duration.ZERO)
            .setMaxRpcTimeoutDuration(Duration.ZERO)
            .build();

    Duration extracted = Util.extractTimeout(zeroSettings);
    assertThat(extracted).isNull();

    assertThat(
            Util.extractDeadline(null, extracted, MUTATE_ROW_DEFAULT, ticker)
                .timeRemaining(TimeUnit.SECONDS))
        .isEqualTo(60);
    assertThat(
            Util.extractDeadline(null, extracted, READ_ROW_DEFAULT, ticker)
                .timeRemaining(TimeUnit.MINUTES))
        .isEqualTo(10);
    assertThat(
            Util.extractDeadline(null, extracted, READ_ROWS_DEFAULT, ticker)
                .timeRemaining(TimeUnit.HOURS))
        .isEqualTo(12);
    assertThat(
            Util.extractDeadline(null, extracted, BULK_MUTATE_ROWS_DEFAULT, ticker)
                .timeRemaining(TimeUnit.MINUTES))
        .isEqualTo(10);
    assertThat(
            Util.extractDeadline(null, extracted, CHECK_AND_MUTATE_ROW_DEFAULT, ticker)
                .timeRemaining(TimeUnit.SECONDS))
        .isEqualTo(20);
    assertThat(
            Util.extractDeadline(null, extracted, READ_MODIFY_WRITE_ROW_DEFAULT, ticker)
                .timeRemaining(TimeUnit.SECONDS))
        .isEqualTo(20);
  }

  @Test
  void extractDeadline_zeroTimeouts_usesAmbientContextDeadline() {
    FakeTicker ticker = new FakeTicker(1_000_000L);
    ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
    try (Context.CancellableContext ctx5s =
        Context.current().withDeadline(Deadline.after(5, TimeUnit.SECONDS, ticker), scheduler)) {
      Deadline result =
          ctx5s.call(() -> Util.extractDeadline(null, null, READ_ROW_DEFAULT, ticker));
      assertThat(result.timeRemaining(TimeUnit.SECONDS)).isEqualTo(5);
    } catch (Exception e) {
      throw new RuntimeException(e);
    } finally {
      scheduler.shutdownNow();
    }

    ScheduledExecutorService scheduler2 = Executors.newSingleThreadScheduledExecutor();
    try (Context.CancellableContext ctx60s =
        Context.current().withDeadline(Deadline.after(60, TimeUnit.SECONDS, ticker), scheduler2)) {
      // Ambient deadline longer than defaultTimeout (20s) is not clamped
      Deadline result =
          ctx60s.call(() -> Util.extractDeadline(null, null, CHECK_AND_MUTATE_ROW_DEFAULT, ticker));
      assertThat(result.timeRemaining(TimeUnit.SECONDS)).isEqualTo(60);
    } catch (Exception e) {
      throw new RuntimeException(e);
    } finally {
      scheduler2.shutdownNow();
    }
  }

  @Test
  void extractDeadline_zeroTimeouts_usesCallOptionsDeadline() {
    FakeTicker ticker = new FakeTicker(1_000_000L);
    GrpcCallContext callContext =
        GrpcCallContext.createDefault()
            .withCallOptions(
                CallOptions.DEFAULT.withDeadline(Deadline.after(3, TimeUnit.SECONDS, ticker)));

    Deadline result = Util.extractDeadline(callContext, null, READ_ROW_DEFAULT, ticker);
    assertThat(result.timeRemaining(TimeUnit.SECONDS)).isEqualTo(3);
  }

  @Test
  void extractDeadline_totalTimeoutShorterThanAmbient_usesTotalTimeout() {
    FakeTicker ticker = new FakeTicker(1_000_000L);
    ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
    try (Context.CancellableContext ctx =
        Context.current().withDeadline(Deadline.after(10, TimeUnit.SECONDS, ticker), scheduler)) {
      Deadline result =
          ctx.call(
              () -> Util.extractDeadline(null, Duration.ofMillis(500), READ_ROW_DEFAULT, ticker));
      assertThat(result.timeRemaining(TimeUnit.MILLISECONDS)).isEqualTo(500);
    } catch (Exception e) {
      throw new RuntimeException(e);
    } finally {
      scheduler.shutdownNow();
    }
  }

  @Test
  void extractDeadline_ambientShorterThanTotalTimeout_usesAmbient() {
    FakeTicker ticker = new FakeTicker(1_000_000L);
    ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
    try (Context.CancellableContext ctx =
        Context.current()
            .withDeadline(Deadline.after(500, TimeUnit.MILLISECONDS, ticker), scheduler)) {
      Deadline result =
          ctx.call(
              () -> Util.extractDeadline(null, Duration.ofSeconds(10), READ_ROW_DEFAULT, ticker));
      assertThat(result.timeRemaining(TimeUnit.MILLISECONDS)).isEqualTo(500);
    } catch (Exception e) {
      throw new RuntimeException(e);
    } finally {
      scheduler.shutdownNow();
    }
  }

  @Test
  void extractDeadline_perCallRetrySettings_overridesStubDefaultCompletely() {
    FakeTicker ticker = new FakeTicker(1_000_000L);
    Duration stubDefault = Duration.ofMinutes(10);

    // Case 1: per-call sets totalTimeout = 0, maxAttempts = 0, initialRpcTimeout = 500ms -> 500ms
    RetrySettings perCall500ms =
        RetrySettings.newBuilder()
            .setTotalTimeoutDuration(Duration.ZERO)
            .setMaxAttempts(0)
            .setInitialRpcTimeoutDuration(Duration.ofMillis(500))
            .setMaxRpcTimeoutDuration(Duration.ofMillis(500))
            .build();
    Deadline deadline1 =
        Util.extractDeadline(
            GrpcCallContext.createDefault().withRetrySettings(perCall500ms),
            stubDefault,
            READ_ROW_DEFAULT,
            ticker);
    assertThat(deadline1.timeRemaining(TimeUnit.MILLISECONDS)).isEqualTo(500);

    // Case 2: per-call sets totalTimeout = 0, initialRpcTimeout = 0, ambient = 20m -> 20m (clears
    // 10m stub)
    RetrySettings perCallUnset =
        RetrySettings.newBuilder()
            .setTotalTimeoutDuration(Duration.ZERO)
            .setInitialRpcTimeoutDuration(Duration.ZERO)
            .setMaxRpcTimeoutDuration(Duration.ZERO)
            .build();
    ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
    try (Context.CancellableContext ctx =
        Context.current().withDeadline(Deadline.after(20, TimeUnit.MINUTES, ticker), scheduler)) {
      Deadline deadline2 =
          ctx.call(
              () ->
                  Util.extractDeadline(
                      GrpcCallContext.createDefault().withRetrySettings(perCallUnset),
                      stubDefault,
                      READ_ROW_DEFAULT,
                      ticker));
      assertThat(deadline2.timeRemaining(TimeUnit.MINUTES)).isEqualTo(20);
    } catch (Exception e) {
      throw new RuntimeException(e);
    } finally {
      scheduler.shutdownNow();
    }

    // Case 3: per-call unset and no ambient/CallOptions -> uses defaultTimeout (60s), not 10m
    Deadline deadline3 =
        Util.extractDeadline(
            GrpcCallContext.createDefault().withRetrySettings(perCallUnset),
            stubDefault,
            MUTATE_ROW_DEFAULT,
            ticker);
    assertThat(deadline3.timeRemaining(TimeUnit.SECONDS)).isEqualTo(60);
  }

  @Test
  void extractDeadline_perCallRetrySettings_longerMultiAttemptThanStubAndFallback_notShrunk() {
    FakeTicker ticker = new FakeTicker(1_000_000L);
    Duration shortStubDefault = Duration.ofMillis(500);
    RetrySettings perCallMultiAttempt =
        RetrySettings.newBuilder()
            .setTotalTimeoutDuration(Duration.ZERO)
            .setMaxAttempts(5)
            .setInitialRpcTimeoutDuration(Duration.ofSeconds(20))
            .setRpcTimeoutMultiplier(1.0)
            .setMaxRpcTimeoutDuration(Duration.ofSeconds(20))
            .setInitialRetryDelayDuration(Duration.ofMillis(10))
            .setRetryDelayMultiplier(2.0)
            .setMaxRetryDelayDuration(Duration.ofSeconds(60))
            .build();

    Deadline deadline =
        Util.extractDeadline(
            GrpcCallContext.createDefault().withRetrySettings(perCallMultiAttempt),
            shortStubDefault,
            MUTATE_ROW_DEFAULT,
            ticker);
    assertThat(deadline.timeRemaining(TimeUnit.MILLISECONDS)).isEqualTo(100_150);
  }

  @Test
  void
      extractDeadline_perCallRetrySettings_longerPositiveTotalTimeoutOverridesShorterStubDefault() {
    FakeTicker ticker = new FakeTicker(1_000_000L);
    Duration shortStubDefault = Duration.ofMillis(500);
    RetrySettings perCall10s =
        RetrySettings.newBuilder()
            .setTotalTimeoutDuration(Duration.ofSeconds(10))
            .setInitialRpcTimeoutDuration(Duration.ofSeconds(10))
            .setMaxRpcTimeoutDuration(Duration.ofSeconds(10))
            .build();

    Deadline deadline =
        Util.extractDeadline(
            GrpcCallContext.createDefault().withRetrySettings(perCall10s),
            shortStubDefault,
            MUTATE_ROW_DEFAULT,
            ticker);
    assertThat(deadline.timeRemaining(TimeUnit.SECONDS)).isEqualTo(10);
  }

  @Test
  void extractDeadline_subMillisecondTimeout_preservesMicrosecondPrecision() {
    FakeTicker ticker = new FakeTicker(1_000_000L);
    Deadline deadline =
        Util.extractDeadline(null, Duration.ofNanos(500_000), READ_ROW_DEFAULT, ticker);
    assertThat(deadline.timeRemaining(TimeUnit.MICROSECONDS)).isEqualTo(500);
    assertThat(deadline.isExpired()).isFalse();
  }

  @Test
  void extractDeadline_systemTickerOverload_returnsNonExpiredDeadline() {
    Deadline realDeadline = Util.extractDeadline(null, Duration.ofSeconds(10), READ_ROW_DEFAULT);
    assertThat(realDeadline.isExpired()).isFalse();
    assertThat(realDeadline.timeRemaining(TimeUnit.MILLISECONDS)).isGreaterThan(0L);
    assertThat(realDeadline.timeRemaining(TimeUnit.SECONDS)).isAtMost(10L);
  }

  @Test
  void extractTimeoutAndDeadline_nanInfiniteMultipliersAndHugeOrNegativeDurations_clampCleanly() {
    FakeTicker ticker = new FakeTicker(1_000_000L);

    // NaN and +Infinity multipliers slip past RetrySettings.build() (< 1.0 check)
    RetrySettings nanMultiplier =
        RetrySettings.newBuilder()
            .setTotalTimeoutDuration(Duration.ZERO)
            .setMaxAttempts(3)
            .setInitialRpcTimeoutDuration(Duration.ofMillis(100))
            .setRpcTimeoutMultiplier(Double.NaN)
            .setMaxRpcTimeoutDuration(Duration.ofMillis(500))
            .setInitialRetryDelayDuration(Duration.ofMillis(10))
            .setRetryDelayMultiplier(Double.NaN)
            .setMaxRetryDelayDuration(Duration.ofMillis(50))
            .build();
    assertThat(Util.extractTimeout(nanMultiplier)).isEqualTo(Duration.ofMillis(320));

    RetrySettings infMultiplier =
        RetrySettings.newBuilder()
            .setTotalTimeoutDuration(Duration.ZERO)
            .setMaxAttempts(3)
            .setInitialRpcTimeoutDuration(Duration.ofMillis(100))
            .setRpcTimeoutMultiplier(Double.POSITIVE_INFINITY)
            .setMaxRpcTimeoutDuration(Duration.ofMillis(500))
            .setInitialRetryDelayDuration(Duration.ofMillis(10))
            .setRetryDelayMultiplier(Double.POSITIVE_INFINITY)
            .setMaxRetryDelayDuration(Duration.ofMillis(50))
            .build();
    assertThat(Util.extractTimeout(infMultiplier))
        .isEqualTo(Duration.ofMillis(100 + 10 + 500 + 50 + 500));

    RetrySettings maxFiniteMultiplier =
        RetrySettings.newBuilder()
            .setTotalTimeoutDuration(Duration.ZERO)
            .setMaxAttempts(3)
            .setInitialRpcTimeoutDuration(Duration.ofMillis(100))
            .setRpcTimeoutMultiplier(Double.MAX_VALUE)
            .setMaxRpcTimeoutDuration(Duration.ofMillis(500))
            .setInitialRetryDelayDuration(Duration.ofMillis(10))
            .setRetryDelayMultiplier(Double.MAX_VALUE)
            .setMaxRetryDelayDuration(Duration.ofMillis(50))
            .build();
    assertThat(Util.extractTimeout(maxFiniteMultiplier))
        .isEqualTo(Duration.ofMillis(100 + 10 + 500 + 50 + 500));

    // Negative sub-millisecond durations slip past RetrySettings.build() on Java 9+
    // (Duration.ofNanos(-1).toMillis() == 0 on Java 9+, -1 on Java 8 due to JDK-8054978).
    if (Duration.ofNanos(-1).toMillis() == 0) {
      RetrySettings negativeSubMs =
          RetrySettings.newBuilder()
              .setTotalTimeoutDuration(Duration.ofNanos(-1))
              .setInitialRpcTimeoutDuration(Duration.ofNanos(-1))
              .setMaxRpcTimeoutDuration(Duration.ZERO)
              .build();
      assertThat(Util.extractTimeout(negativeSubMs)).isNull();
    }

    // Huge raw totalTimeout (> 292 years, where Duration.toNanos() would throw ArithmeticException)
    RetrySettings hugeTotal =
        RetrySettings.newBuilder()
            .setTotalTimeoutDuration(Duration.ofDays(100_000))
            .setInitialRpcTimeoutDuration(Duration.ofSeconds(10))
            .setMaxRpcTimeoutDuration(Duration.ofSeconds(10))
            .build();
    Duration extractedHuge = Util.extractTimeout(hugeTotal);
    assertThat(extractedHuge).isEqualTo(Util.MAX_SAFE_DURATION);

    // Huge single-attempt initialRpcTimeout also clamps consistently to MAX_SAFE_DURATION
    RetrySettings hugeSingleAttempt =
        RetrySettings.newBuilder()
            .setTotalTimeoutDuration(Duration.ZERO)
            .setMaxAttempts(1)
            .setInitialRpcTimeoutDuration(Duration.ofDays(100_000))
            .setMaxRpcTimeoutDuration(Duration.ofDays(100_000))
            .build();
    assertThat(Util.extractTimeout(hugeSingleAttempt)).isEqualTo(Util.MAX_SAFE_DURATION);

    // Passing a huge Duration directly to extractDeadline also clamps to 365 days safely
    Deadline hugeDeadline =
        Util.extractDeadline(null, Duration.ofDays(100_000), READ_ROW_DEFAULT, ticker);
    assertThat(hugeDeadline.isExpired()).isFalse();
    assertThat(hugeDeadline.timeRemaining(TimeUnit.DAYS)).isEqualTo(365);
  }

  @Test
  void extractDeadline_invalidArguments_throwException() {
    FakeTicker ticker = new FakeTicker(1_000_000L);

    assertThrows(NullPointerException.class, () -> Util.extractDeadline(null, null, null, ticker));
    assertThrows(
        IllegalArgumentException.class,
        () -> Util.extractDeadline(null, null, Duration.ZERO, ticker));
    assertThrows(
        IllegalArgumentException.class,
        () -> Util.extractDeadline(null, null, Duration.ofNanos(-1), ticker));
    assertThrows(
        IllegalArgumentException.class,
        () -> Util.extractDeadline(null, Duration.ZERO, READ_ROW_DEFAULT, ticker));
    assertThrows(
        IllegalArgumentException.class,
        () -> Util.extractDeadline(null, Duration.ofNanos(-1), READ_ROW_DEFAULT, ticker));
    assertThrows(
        NullPointerException.class, () -> Util.extractDeadline(null, null, READ_ROW_DEFAULT, null));
  }
}

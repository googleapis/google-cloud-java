/*
 * Copyright 2026 Google LLC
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

package com.google.cloud.pubsub.v1;

import static com.google.common.truth.Truth.assertThat;
import static org.junit.Assert.assertThrows;

import com.google.api.core.AbstractApiFuture;
import com.google.api.gax.core.FixedExecutorProvider;
import com.google.api.gax.core.NoCredentialsProvider;
import com.google.api.gax.grpc.GrpcTransportChannel;
import com.google.api.gax.rpc.FixedTransportChannelProvider;
import com.google.common.util.concurrent.ThreadFactoryBuilder;
import com.google.pubsub.v1.ProjectTopicName;
import com.google.pubsub.v1.PublishResponse;
import io.grpc.ManagedChannel;
import io.grpc.inprocess.InProcessChannelBuilder;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.JUnit4;

/**
 * Tests that {@link CancellationSharer} cannot deadlock with the futures of its attempts.
 *
 * <p>The future GAX returns for an attempt holds its own lock while it runs the coordinator's
 * callbacks and while it is being cancelled. The tests put one thread inside an attempt's lock and
 * only let it complete the attempt once another thread has started to cancel that same attempt. If
 * the coordinator cancelled attempts while holding its own lock, the two threads would block each
 * other forever.
 */
@RunWith(JUnit4.class)
public class CancellationSharerTest {

  private static final ProjectTopicName TEST_TOPIC =
      ProjectTopicName.of("test-project", "test-topic");
  private static final long TIMEOUT_SECONDS = 10;
  private static final float REFILL_RATIO = 0.2f;
  private static final PublishResponse ORIGINAL_RESPONSE =
      PublishResponse.newBuilder().addMessageIds("original").build();
  private static final PublishResponse HEDGE_RESPONSE =
      PublishResponse.newBuilder().addMessageIds("hedge").build();

  // Daemon threads, so that threads left deadlocked by a regression cannot keep the JVM alive.
  private ExecutorService executor;
  private ManagedChannel channel;
  private Publisher publisher;
  private Publisher.OutstandingBatch batch;
  private CancellationSharer coordinator;

  @Before
  public void setUp() throws Exception {
    executor =
        Executors.newCachedThreadPool(
            new ThreadFactoryBuilder()
                .setDaemon(true)
                .setNameFormat("cancellation-sharer-test-%d")
                .build());
    // No RPC is sent in these tests, so the channel never connects.
    channel = InProcessChannelBuilder.forName("cancellation-sharer-test").build();
    publisher =
        Publisher.newBuilder(TEST_TOPIC)
            .setExecutorProvider(FixedExecutorProvider.create(new FakeScheduledExecutorService()))
            .setChannelProvider(
                FixedTransportChannelProvider.create(GrpcTransportChannel.create(channel)))
            .setCredentialsProvider(NoCredentialsProvider.create())
            .setHedgingSettings(
                HedgingSettings.newBuilder()
                    .setHedgeDelay(Duration.ofMillis(100))
                    .setRefillRatio(REFILL_RATIO)
                    .setMaxTokens(20)
                    .build())
            .build();
    batch = publisher.new OutstandingBatch(new ArrayList<>(), 0, null);
    coordinator = new CancellationSharer(batch, publisher, Long.MAX_VALUE);
  }

  @After
  public void tearDown() throws Exception {
    publisher.shutdown();
    channel.shutdownNow();
    executor.shutdownNow();
  }

  @Test
  public void testOriginalSucceedsWhileHedgeFails() throws Exception {
    FakeAttemptFuture original = new FakeAttemptFuture();
    FakeAttemptFuture hedge = new FakeAttemptFuture();
    coordinator.addAttempt(0, original);
    coordinator.addAttempt(1, hedge);

    Future<?> hedgeThread =
        executor.submit(
            () -> {
              hedge.failOnceBeingCancelled(new IllegalStateException("hedge failed"));
              return null;
            });
    hedge.awaitAttemptLockHeld();
    Future<?> originalThread = executor.submit(() -> original.succeed(ORIGINAL_RESPONSE));

    assertThat(coordinator.get(TIMEOUT_SECONDS, TimeUnit.SECONDS)).isEqualTo(ORIGINAL_RESPONSE);
    originalThread.get(TIMEOUT_SECONDS, TimeUnit.SECONDS);
    hedgeThread.get(TIMEOUT_SECONDS, TimeUnit.SECONDS);
    assertThat(original.cancelArguments).isEmpty();
    assertThat(hedge.cancelArguments).containsExactly(true);
    assertThat(batch.successfulAttempt).isEqualTo(0);
    assertThat(publisher.getHedgeTokenBalance()).isEqualTo(REFILL_RATIO);
  }

  @Test
  public void testHedgeSucceedsWhileOriginalSucceeds() throws Exception {
    FakeAttemptFuture original = new FakeAttemptFuture();
    FakeAttemptFuture hedge = new FakeAttemptFuture();
    coordinator.addAttempt(0, original);
    coordinator.addAttempt(1, hedge);

    Future<?> originalThread =
        executor.submit(
            () -> {
              original.succeedOnceBeingCancelled(ORIGINAL_RESPONSE);
              return null;
            });
    original.awaitAttemptLockHeld();
    Future<?> hedgeThread = executor.submit(() -> hedge.succeed(HEDGE_RESPONSE));

    assertThat(coordinator.get(TIMEOUT_SECONDS, TimeUnit.SECONDS)).isEqualTo(HEDGE_RESPONSE);
    hedgeThread.get(TIMEOUT_SECONDS, TimeUnit.SECONDS);
    originalThread.get(TIMEOUT_SECONDS, TimeUnit.SECONDS);
    assertThat(original.cancelArguments).containsExactly(true);
    assertThat(hedge.cancelArguments).isEmpty();
    assertThat(batch.successfulAttempt).isEqualTo(1);
    // Only the winning attempt refills the token bucket.
    assertThat(publisher.getHedgeTokenBalance()).isEqualTo(REFILL_RATIO);
  }

  @Test
  public void testOriginalFailsWhileHedgeSucceeds() throws Exception {
    FakeAttemptFuture original = new FakeAttemptFuture();
    FakeAttemptFuture hedge = new FakeAttemptFuture();
    coordinator.addAttempt(0, original);
    coordinator.addAttempt(1, hedge);
    IllegalStateException originalError = new IllegalStateException("original failed");

    Future<?> hedgeThread =
        executor.submit(
            () -> {
              hedge.succeedOnceBeingCancelled(HEDGE_RESPONSE);
              return null;
            });
    hedge.awaitAttemptLockHeld();
    Future<?> originalThread = executor.submit(() -> original.fail(originalError));

    ExecutionException thrown =
        assertThrows(
            ExecutionException.class, () -> coordinator.get(TIMEOUT_SECONDS, TimeUnit.SECONDS));
    assertThat(thrown).hasCauseThat().isSameInstanceAs(originalError);
    originalThread.get(TIMEOUT_SECONDS, TimeUnit.SECONDS);
    hedgeThread.get(TIMEOUT_SECONDS, TimeUnit.SECONDS);
    assertThat(hedge.cancelArguments).containsExactly(true);
    assertThat(publisher.getHedgeTokenBalance()).isEqualTo(0f);
  }

  @Test
  public void testCancelWhileOriginalSucceeds() throws Exception {
    FakeAttemptFuture original = new FakeAttemptFuture();
    coordinator.addAttempt(0, original);

    Future<?> originalThread =
        executor.submit(
            () -> {
              original.succeedOnceBeingCancelled(ORIGINAL_RESPONSE);
              return null;
            });
    original.awaitAttemptLockHeld();
    // Not on the test thread: if this deadlocks, the test should fail rather than hang.
    Future<Boolean> cancelThread = executor.submit(() -> coordinator.cancel(true));

    assertThat(cancelThread.get(TIMEOUT_SECONDS, TimeUnit.SECONDS)).isTrue();
    originalThread.get(TIMEOUT_SECONDS, TimeUnit.SECONDS);
    assertThat(coordinator.isCancelled()).isTrue();
    assertThat(coordinator.getBatchIfActive()).isNull();
    assertThat(original.cancelArguments).containsExactly(true);
    // The response arrived after the cancellation, so it must not refill the token bucket.
    assertThat(publisher.getHedgeTokenBalance()).isEqualTo(0f);
  }

  @Test
  public void testAddAttemptAfterDoneCancelsWithoutHoldingLock() throws Exception {
    assertThat(coordinator.cancel(true)).isTrue();
    FakeAttemptFuture late =
        new FakeAttemptFuture() {
          @Override
          void onCancel() {
            // getBatchIfActive takes the coordinator's lock, so this times out if the thread that
            // is cancelling this attempt holds it.
            try {
              executor
                  .submit(() -> coordinator.getBatchIfActive())
                  .get(TIMEOUT_SECONDS, TimeUnit.SECONDS);
            } catch (Exception e) {
              throw new AssertionError("Coordinator lock was held while cancelling an attempt", e);
            }
          }
        };

    coordinator.addAttempt(1, late);

    assertThat(late.cancelArguments).containsExactly(true);
    assertThat(late.isCancelled()).isTrue();
  }

  @Test
  public void testCancelReachesEveryAttemptWhenCancellingOneThrows() throws Exception {
    FakeAttemptFuture original = newAttemptThatThrowsOnCancel();
    FakeAttemptFuture hedge = newAttemptThatThrowsOnCancel();
    coordinator.addAttempt(0, original);
    coordinator.addAttempt(1, hedge);

    IllegalStateException thrown =
        assertThrows(IllegalStateException.class, () -> coordinator.cancel(true));

    assertThat(thrown.getSuppressed()).hasLength(1);
    assertThat(original.cancelArguments).containsExactly(true);
    assertThat(hedge.cancelArguments).containsExactly(true);
    assertThat(coordinator.isCancelled()).isTrue();
  }

  private static FakeAttemptFuture newAttemptThatThrowsOnCancel() {
    return new FakeAttemptFuture() {
      @Override
      void onCancel() {
        throw new IllegalStateException("cancel failed");
      }
    };
  }

  /**
   * Stands in for the future GAX returns for an attempt. Like that future, it holds its own lock
   * while it completes, and so while it runs the coordinator's callbacks, and while it is being
   * cancelled.
   */
  private static class FakeAttemptFuture extends AbstractApiFuture<PublishResponse> {
    final List<Boolean> cancelArguments = new CopyOnWriteArrayList<>();

    private final Object attemptLock = new Object();
    private final CountDownLatch attemptLockHeld = new CountDownLatch(1);
    private final CountDownLatch cancelEntered = new CountDownLatch(1);

    void succeed(PublishResponse response) {
      synchronized (attemptLock) {
        set(response);
      }
    }

    void fail(Throwable throwable) {
      synchronized (attemptLock) {
        setException(throwable);
      }
    }

    /**
     * Takes this attempt's lock, waits for another thread to start cancelling this attempt, and
     * then succeeds. The cancelling thread is blocked on this attempt's lock from then on.
     */
    void succeedOnceBeingCancelled(PublishResponse response) throws InterruptedException {
      synchronized (attemptLock) {
        attemptLockHeld.countDown();
        await(cancelEntered);
        set(response);
      }
    }

    /** Same as {@link #succeedOnceBeingCancelled}, but fails this attempt. */
    void failOnceBeingCancelled(Throwable throwable) throws InterruptedException {
      synchronized (attemptLock) {
        attemptLockHeld.countDown();
        await(cancelEntered);
        setException(throwable);
      }
    }

    /** Returns once another thread is inside this attempt's lock, waiting for a cancellation. */
    void awaitAttemptLockHeld() throws InterruptedException {
      await(attemptLockHeld);
    }

    /** Called at the start of {@link #cancel}, before this attempt's lock is taken. */
    void onCancel() {}

    @Override
    public boolean cancel(boolean mayInterruptIfRunning) {
      cancelArguments.add(mayInterruptIfRunning);
      onCancel();
      cancelEntered.countDown();
      synchronized (attemptLock) {
        return super.cancel(mayInterruptIfRunning);
      }
    }

    private static void await(CountDownLatch latch) throws InterruptedException {
      if (!latch.await(TIMEOUT_SECONDS, TimeUnit.SECONDS)) {
        throw new AssertionError("Timed out waiting for the other thread");
      }
    }
  }
}

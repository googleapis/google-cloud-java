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

package com.google.cloud.spanner;

import static org.awaitility.Awaitility.await;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import com.google.cloud.spanner.MockSpannerServiceImpl.SimulatedExecutionTime;
import com.google.common.util.concurrent.ListenableFuture;
import com.google.spanner.v1.CreateSessionRequest;
import com.google.spanner.v1.SpannerGrpc;
import io.grpc.Context;
import io.grpc.ManagedChannel;
import io.grpc.Server;
import io.grpc.Status;
import io.grpc.StatusRuntimeException;
import io.grpc.inprocess.InProcessChannelBuilder;
import io.grpc.inprocess.InProcessServerBuilder;
import java.time.Duration;
import java.util.Collections;
import java.util.LinkedList;
import java.util.Queue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.JUnit4;

@RunWith(JUnit4.class)
public class MockSpannerServiceImplTest {

  private static void waitForThreadState(Thread thread, Thread.State expectedState) {
    await()
        .atMost(Duration.ofSeconds(5))
        .pollDelay(Duration.ZERO)
        .pollInterval(Duration.ofMillis(1))
        .until(() -> thread.getState() == expectedState);
  }

  private static void shutdownExecutor(ExecutorService executor) {
    executor.shutdownNow();
    try {
      executor.awaitTermination(5, TimeUnit.SECONDS);
    } catch (InterruptedException interruptedException) {
      Thread.currentThread().interrupt();
    }
  }

  @Test
  public void simulatedExecutionTimeUnblocksOnContextCancellation() throws Exception {
    SimulatedExecutionTime executionTime =
        SimulatedExecutionTime.ofMinimumAndRandomTimeAndExceptions(
            30_000, 0, Collections.singletonList(Status.ABORTED.asRuntimeException()));
    Context.CancellableContext cancellableContext = Context.current().withCancellation();
    Queue<Exception> globalExceptions =
        new LinkedList<>(Collections.singletonList(Status.UNAVAILABLE.asRuntimeException()));
    ExecutorService executor = Executors.newSingleThreadExecutor();
    try {
      CountDownLatch started = new CountDownLatch(1);
      AtomicReference<Thread> workerThread = new AtomicReference<>();
      Future<StatusRuntimeException> future =
          executor.submit(
              () ->
                  cancellableContext.call(
                      () -> {
                        workerThread.set(Thread.currentThread());
                        started.countDown();
                        return assertThrows(
                            StatusRuntimeException.class,
                            () ->
                                executionTime.simulateExecutionTime(
                                    globalExceptions, false, new CountDownLatch(0)));
                      }));
      assertTrue(started.await(5, TimeUnit.SECONDS));
      waitForThreadState(workerThread.get(), Thread.State.TIMED_WAITING);
      cancellableContext.cancel(null);
      StatusRuntimeException exception = future.get(5, TimeUnit.SECONDS);
      assertEquals(Status.Code.CANCELLED, exception.getStatus().getCode());
      assertEquals(1, globalExceptions.size());
      assertEquals(1, executionTime.pendingExceptionCount());
    } finally {
      cancellableContext.close();
      shutdownExecutor(executor);
    }
  }

  @Test
  public void simulatedExecutionTimeUnblocksWithDeadlineExceededOnTimeoutCancellation()
      throws Exception {
    SimulatedExecutionTime executionTime = SimulatedExecutionTime.ofMinimumAndRandomTime(30_000, 0);
    Context.CancellableContext cancellableContext = Context.current().withCancellation();
    ExecutorService executor = Executors.newSingleThreadExecutor();
    try {
      CountDownLatch started = new CountDownLatch(1);
      AtomicReference<Thread> workerThread = new AtomicReference<>();
      Future<StatusRuntimeException> future =
          executor.submit(
              () ->
                  cancellableContext.call(
                      () -> {
                        workerThread.set(Thread.currentThread());
                        started.countDown();
                        return assertThrows(
                            StatusRuntimeException.class,
                            () ->
                                executionTime.simulateExecutionTime(
                                    new LinkedList<>(), false, new CountDownLatch(0)));
                      }));
      assertTrue(started.await(5, TimeUnit.SECONDS));
      waitForThreadState(workerThread.get(), Thread.State.TIMED_WAITING);
      cancellableContext.cancel(new TimeoutException("deadline exceeded"));
      StatusRuntimeException exception = future.get(5, TimeUnit.SECONDS);
      assertEquals(Status.Code.DEADLINE_EXCEEDED, exception.getStatus().getCode());
    } finally {
      cancellableContext.close();
      shutdownExecutor(executor);
    }
  }

  @Test
  public void simulatedExecutionTimeThrowsImmediatelyWhenAlreadyCancelled() throws Exception {
    SimulatedExecutionTime zeroDelayWithException =
        SimulatedExecutionTime.ofException(Status.ABORTED.asRuntimeException());
    SimulatedExecutionTime longDelay = SimulatedExecutionTime.ofMinimumAndRandomTime(30_000, 0);
    Queue<Exception> globalExceptions =
        new LinkedList<>(Collections.singletonList(Status.UNAVAILABLE.asRuntimeException()));

    Context.CancellableContext cancelledContext = Context.current().withCancellation();
    cancelledContext.cancel(null);
    try {
      cancelledContext.call(
          () -> {
            StatusRuntimeException zeroDelayException =
                assertThrows(
                    StatusRuntimeException.class,
                    () ->
                        zeroDelayWithException.simulateExecutionTime(
                            globalExceptions, false, new CountDownLatch(0)));
            assertEquals(Status.Code.CANCELLED, zeroDelayException.getStatus().getCode());

            StatusRuntimeException longDelayException =
                assertThrows(
                    StatusRuntimeException.class,
                    () ->
                        longDelay.simulateExecutionTime(
                            globalExceptions, false, new CountDownLatch(0)));
            assertEquals(Status.Code.CANCELLED, longDelayException.getStatus().getCode());
            return null;
          });
    } finally {
      cancelledContext.close();
    }

    assertEquals(1, globalExceptions.size());
    StatusRuntimeException queuedMethodException =
        assertThrows(
            StatusRuntimeException.class,
            () ->
                zeroDelayWithException.simulateExecutionTime(
                    new LinkedList<>(), false, new CountDownLatch(0)));
    assertEquals(Status.Code.ABORTED, queuedMethodException.getStatus().getCode());
  }

  @Test
  public void simulatedExecutionTimeUnblocksOnInterruptDuringSleep() throws Exception {
    SimulatedExecutionTime executionTime = SimulatedExecutionTime.ofMinimumAndRandomTime(30_000, 0);
    ExecutorService executor = Executors.newSingleThreadExecutor();
    try {
      CountDownLatch started = new CountDownLatch(1);
      AtomicReference<Thread> workerThread = new AtomicReference<>();
      AtomicBoolean interruptFlagPreserved = new AtomicBoolean();
      Future<StatusRuntimeException> future =
          executor.submit(
              () -> {
                workerThread.set(Thread.currentThread());
                started.countDown();
                StatusRuntimeException exception =
                    assertThrows(
                        StatusRuntimeException.class,
                        () ->
                            executionTime.simulateExecutionTime(
                                new LinkedList<>(), false, new CountDownLatch(0)));
                interruptFlagPreserved.set(Thread.interrupted());
                return exception;
              });
      assertTrue(started.await(5, TimeUnit.SECONDS));
      waitForThreadState(workerThread.get(), Thread.State.TIMED_WAITING);
      workerThread.get().interrupt();
      StatusRuntimeException exception = future.get(5, TimeUnit.SECONDS);
      assertEquals(Status.Code.CANCELLED, exception.getStatus().getCode());
      assertTrue(interruptFlagPreserved.get());
    } finally {
      shutdownExecutor(executor);
    }
  }

  @Test
  public void simulatedExecutionTimeUnblocksOnInterruptWhileFrozen() throws Exception {
    SimulatedExecutionTime executionTime = SimulatedExecutionTime.none();
    CountDownLatch freezeLock = new CountDownLatch(1);
    ExecutorService executor = Executors.newSingleThreadExecutor();
    try {
      CountDownLatch started = new CountDownLatch(1);
      AtomicReference<Thread> workerThread = new AtomicReference<>();
      AtomicBoolean interruptFlagPreserved = new AtomicBoolean();
      Future<StatusRuntimeException> future =
          executor.submit(
              () -> {
                workerThread.set(Thread.currentThread());
                started.countDown();
                StatusRuntimeException exception =
                    assertThrows(
                        StatusRuntimeException.class,
                        () ->
                            executionTime.simulateExecutionTime(
                                new LinkedList<>(), false, freezeLock));
                interruptFlagPreserved.set(Thread.interrupted());
                return exception;
              });
      assertTrue(started.await(5, TimeUnit.SECONDS));
      waitForThreadState(workerThread.get(), Thread.State.WAITING);
      workerThread.get().interrupt();
      StatusRuntimeException exception = future.get(5, TimeUnit.SECONDS);
      assertEquals(Status.Code.CANCELLED, exception.getStatus().getCode());
      assertTrue(interruptFlagPreserved.get());
    } finally {
      freezeLock.countDown();
      shutdownExecutor(executor);
    }
  }

  @Test
  public void simulatedExecutionTimeCompletesAndThrowsQueuedExceptionsWhenNotCancelled()
      throws Exception {
    SimulatedExecutionTime executionTime =
        SimulatedExecutionTime.ofMinimumAndRandomTimeAndExceptions(
            1, 0, Collections.singletonList(Status.ABORTED.asRuntimeException()));
    Context.CancellableContext cancellableContext = Context.current().withCancellation();
    try {
      cancellableContext.call(
          () -> {
            StatusRuntimeException exception =
                assertThrows(
                    StatusRuntimeException.class,
                    () ->
                        executionTime.simulateExecutionTime(
                            new LinkedList<>(), false, new CountDownLatch(0)));
            assertEquals(Status.Code.ABORTED, exception.getStatus().getCode());

            // Subsequent call with empty exception queue completes normally.
            executionTime.simulateExecutionTime(new LinkedList<>(), false, new CountDownLatch(0));
            return null;
          });
    } finally {
      cancellableContext.close();
    }
  }

  @Test
  public void inProcessServerTerminatesPromptlyAfterRpcCancellation() throws Exception {
    MockSpannerServiceImpl mockSpanner = new MockSpannerServiceImpl();
    mockSpanner.setCreateSessionExecutionTime(
        SimulatedExecutionTime.ofMinimumAndRandomTime(30_000, 0));

    String serverName = InProcessServerBuilder.generateName();
    Server server = InProcessServerBuilder.forName(serverName).addService(mockSpanner).build();
    server.start();
    ManagedChannel channel = InProcessChannelBuilder.forName(serverName).build();
    try {
      SpannerGrpc.SpannerFutureStub stub = SpannerGrpc.newFutureStub(channel);
      ListenableFuture<?> future =
          stub.createSession(
              CreateSessionRequest.newBuilder()
                  .setDatabase("projects/p/instances/i/databases/d")
                  .build());
      mockSpanner.waitForRequestsToContain(CreateSessionRequest.class, 5_000);
      assertTrue(future.cancel(true));

      server.shutdown();
      assertTrue(server.awaitTermination(5, TimeUnit.SECONDS));
    } finally {
      channel.shutdownNow();
      try {
        channel.awaitTermination(5, TimeUnit.SECONDS);
      } catch (InterruptedException interruptedException) {
        Thread.currentThread().interrupt();
      }
      if (!server.isTerminated()) {
        server.shutdownNow();
        try {
          server.awaitTermination(5, TimeUnit.SECONDS);
        } catch (InterruptedException interruptedException) {
          Thread.currentThread().interrupt();
        }
      }
    }
  }
}

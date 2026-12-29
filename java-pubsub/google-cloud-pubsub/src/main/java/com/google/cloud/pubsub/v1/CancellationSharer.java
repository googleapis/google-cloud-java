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

import com.google.api.core.AbstractApiFuture;
import com.google.api.core.ApiFuture;
import com.google.api.core.ApiFutureCallback;
import com.google.api.core.ApiFutures;
import com.google.common.util.concurrent.MoreExecutors;
import com.google.pubsub.v1.PublishResponse;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Coordinates multiple publish attempts for a single batch of messages.
 *
 * <p>Implements {@link ApiFuture} to act as the single future returned to the publisher's client.
 * It manages the lifecycle of the original attempt and any subsequent hedged attempts.
 */
class CancellationSharer extends AbstractApiFuture<PublishResponse> {
  private Publisher.OutstandingBatch batch;
  private final Publisher publisher;
  private final long absoluteDeadlineMs;

  // Guarded by lock
  private final Map<Integer, ApiFuture<PublishResponse>> runningAttempts = new HashMap<>();
  private boolean done = false;

  // Never cancel an attempt or complete this future while holding this lock. An attempt's future
  // holds its own lock while it runs our callbacks and while it is being cancelled, so calling
  // into one from under this lock can deadlock with a callback that is waiting for this lock.
  private final Lock lock = new ReentrantLock();

  CancellationSharer(
      final Publisher.OutstandingBatch batch,
      final Publisher publisher,
      final long absoluteDeadlineMs) {
    this.batch = batch;
    this.publisher = publisher;
    this.absoluteDeadlineMs = absoluteDeadlineMs;
  }

  void addAttempt(final int attemptNumber, final ApiFuture<PublishResponse> future) {
    boolean shouldCancel = false;
    lock.lock();
    try {
      if (done) {
        shouldCancel = true;
      } else {
        runningAttempts.put(attemptNumber, future);
      }
    } finally {
      lock.unlock();
    }
    if (shouldCancel) {
      future.cancel(true);
      return;
    }

    ApiFutures.addCallback(
        future,
        new ApiFutureCallback<PublishResponse>() {
          @Override
          public void onSuccess(final PublishResponse result) {
            handleAttemptSuccess(attemptNumber, result);
          }

          @Override
          public void onFailure(final Throwable t) {
            handleAttemptFailure(attemptNumber, t);
          }
        },
        MoreExecutors.directExecutor());
  }

  private void handleAttemptSuccess(final int attemptNumber, final PublishResponse response) {
    List<ApiFuture<PublishResponse>> futuresToCancel;
    lock.lock();
    try {
      if (done) {
        return;
      }
      done = true;
      batch.successfulAttempt = attemptNumber;
      publisher.refillTokenBucket();
      runningAttempts.remove(attemptNumber);
      futuresToCancel = drainAndCleanupLocked();
    } finally {
      lock.unlock();
    }
    try {
      cancelFutures(futuresToCancel);
    } finally {
      set(response);
    }
  }

  private void handleAttemptFailure(final int attemptNumber, final Throwable t) {
    List<ApiFuture<PublishResponse>> futuresToCancel;
    lock.lock();
    try {
      if (done) {
        return;
      }
      runningAttempts.remove(attemptNumber);
      if (attemptNumber != 0 && !runningAttempts.isEmpty()) {
        return;
      }
      done = true;
      futuresToCancel = drainAndCleanupLocked();
    } finally {
      lock.unlock();
    }
    try {
      cancelFutures(futuresToCancel);
    } finally {
      setException(t);
    }
  }

  @Override
  public boolean cancel(final boolean mayInterruptIfRunning) {
    List<ApiFuture<PublishResponse>> futuresToCancel;
    lock.lock();
    try {
      if (done) {
        return false;
      }
      // Set before this future is cancelled, so that an attempt that succeeds in the meantime
      // does not refill the token bucket for a cancelled batch.
      done = true;
      futuresToCancel = drainAndCleanupLocked();
    } finally {
      lock.unlock();
    }
    boolean cancelled;
    try {
      cancelFutures(futuresToCancel);
    } finally {
      cancelled = super.cancel(mayInterruptIfRunning);
    }
    return cancelled;
  }

  /** Removes and returns the attempts that are still running, for the caller to cancel. */
  private List<ApiFuture<PublishResponse>> drainAndCleanupLocked() {
    List<ApiFuture<PublishResponse>> toCancel =
        runningAttempts.isEmpty()
            ? Collections.emptyList()
            : new ArrayList<>(runningAttempts.values());
    runningAttempts.clear();
    this.batch = null;
    return toCancel;
  }

  /** Cancels every given attempt. Must be called without holding {@link #lock}. */
  private static void cancelFutures(final List<ApiFuture<PublishResponse>> futures) {
    RuntimeException failure = null;
    for (ApiFuture<PublishResponse> future : futures) {
      try {
        // Must be true, or the underlying gRPC call is not cancelled.
        future.cancel(true);
      } catch (RuntimeException e) {
        if (failure == null) {
          failure = e;
        } else {
          failure.addSuppressed(e);
        }
      }
    }
    if (failure != null) {
      throw failure;
    }
  }

  Publisher.OutstandingBatch getBatchIfActive() {
    lock.lock();
    try {
      return done ? null : batch;
    } finally {
      lock.unlock();
    }
  }

  long getAbsoluteDeadlineMs() {
    return absoluteDeadlineMs;
  }
}

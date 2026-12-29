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

import static com.google.common.base.Preconditions.checkNotNull;
import static com.google.common.base.Preconditions.checkState;

import com.google.api.gax.core.ExecutorProvider;
import java.util.concurrent.ScheduledExecutorService;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

/**
 * Holds a {@link ScheduledExecutorService} obtained from an {@link ExecutorProvider} and shuts it
 * down on {@link #release()} when {@link ExecutorProvider#shouldAutoClose()} is {@code true}.
 */
@NullMarked
final class ScheduledExecutorLease {
  private static final Logger logger = Logger.getLogger(ScheduledExecutorLease.class.getName());

  final ScheduledExecutorService scheduler;
  private final boolean shouldAutoClose;

  private ScheduledExecutorLease(ScheduledExecutorService scheduler, boolean shouldAutoClose) {
    this.scheduler = scheduler;
    this.shouldAutoClose = shouldAutoClose;
  }

  static ScheduledExecutorLease acquire(@Nullable ExecutorProvider executorProvider) {
    checkState(
        executorProvider != null,
        "ExecutorProvider must be set when awaiting a pending transaction ID");
    boolean shouldAutoClose = executorProvider.shouldAutoClose();
    return new ScheduledExecutorLease(
        checkNotNull(executorProvider.getExecutor()), shouldAutoClose);
  }

  void release() {
    release(/* activeFailure= */ null);
  }

  void release(@Nullable Throwable activeFailure) {
    if (!shouldAutoClose) {
      return;
    }
    try {
      scheduler.shutdown();
    } catch (Throwable unexpected) {
      logger.log(
          Level.WARNING, "Unexpected error while shutting down auto-close scheduler", unexpected);
      if (unexpected instanceof Error) {
        if (activeFailure == null) {
          throw (Error) unexpected;
        }
        if (unexpected != activeFailure) {
          activeFailure.addSuppressed(unexpected);
        }
      }
    }
  }
}

/*
 * Copyright 2026 Google LLC
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.google.cloud.grpc;

import static com.google.common.truth.Truth.assertThat;

import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.JUnit4;

/** Tests for the background executor shared by all {@link GcpManagedChannel} instances. */
@RunWith(JUnit4.class)
public final class GcpManagedChannelBackgroundServiceTest {

  @Test
  public void idleThreadsExitOnceNoTaskIsLeft() throws InterruptedException {
    ScheduledThreadPoolExecutor executor = GcpManagedChannel.createSharedBackgroundService();
    try {
      executor.setKeepAliveTime(50, TimeUnit.MILLISECONDS);
      ScheduledFuture<?> task = executor.scheduleAtFixedRate(() -> {}, 1, 1, TimeUnit.HOURS);
      assertThat(executor.getPoolSize()).isGreaterThan(0);

      task.cancel(false);
      long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(5);
      while (executor.getPoolSize() > 0 && System.nanoTime() < deadline) {
        Thread.sleep(10);
      }

      assertThat(executor.getPoolSize()).isEqualTo(0);
    } finally {
      executor.shutdownNow();
    }
  }
}

/*
 * Copyright 2023 Google LLC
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

package com.google.cloud.firestore.it;

import com.google.api.core.ApiFuture;
import com.google.cloud.firestore.Firestore;
import com.google.common.util.concurrent.MoreExecutors;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

public final class TestHelper {
  private static final long AWAIT_TIMEOUT_SECONDS = 60;

  /** Make constructor private to prevent creating instances. */
  private TestHelper() {}

  /** Returns whether the tests are running against the Firestore emulator. */
  static boolean isRunningAgainstFirestoreEmulator(Firestore firestore) {
    return firestore.getOptions().getEmulatorHost() != null;
  }

  /**
   * Blocks the calling thread until the given future completes (up to 60 seconds). Note that this
   * method does not check the success or failure of the future; it returns regardless of its
   * success or failure.
   */
  public static void await(ApiFuture<?> future) throws InterruptedException {
    CountDownLatch done = new CountDownLatch(1);
    future.addListener(done::countDown, MoreExecutors.directExecutor());
    if (!done.await(AWAIT_TIMEOUT_SECONDS, TimeUnit.SECONDS)) {
      throw new AssertionError(
          "Timed out after "
              + AWAIT_TIMEOUT_SECONDS
              + " seconds waiting for ApiFuture to complete");
    }
  }
}

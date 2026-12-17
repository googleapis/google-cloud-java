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

package com.google.cloud.spanner;

import com.google.api.gax.longrunning.OperationTimedPollAlgorithm;
import com.google.api.gax.retrying.RetrySettings;
import com.google.api.gax.rpc.OperationCallSettings;
import java.time.Duration;
import org.jspecify.annotations.NullMarked;

/** Shared helpers for configuring GAX {@link OperationCallSettings} in tests. */
@NullMarked
public final class OperationCallSettingsTestHelper {
  private OperationCallSettingsTestHelper() {}

  /**
   * Updates only the initial-call {@link RetrySettings} on the given {@link
   * OperationCallSettings.Builder}, preserving its existing retryable status codes.
   */
  static <RequestT, ResponseT, MetadataT>
      OperationCallSettings.Builder<RequestT, ResponseT, MetadataT> setInitialCallRetrySettings(
          OperationCallSettings.Builder<RequestT, ResponseT, MetadataT> operationSettings,
          RetrySettings retrySettings) {
    return operationSettings.setInitialCallSettings(
        operationSettings.getInitialCallSettings().toBuilder()
            .setRetrySettings(retrySettings)
            .build());
  }

  /**
   * Creates a fixed-delay {@link OperationTimedPollAlgorithm} for mock-server tests that want LRO
   * polling to complete quickly without exponential backoff delays.
   */
  public static OperationTimedPollAlgorithm createFixedDelayPollAlgorithm(Duration pollDelay) {
    return OperationTimedPollAlgorithm.create(
        RetrySettings.newBuilder()
            .setInitialRetryDelayDuration(pollDelay)
            .setMaxRetryDelayDuration(pollDelay)
            .setRetryDelayMultiplier(1.0)
            .setTotalTimeoutDuration(Duration.ofMinutes(10L))
            .build());
  }
}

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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import io.grpc.CallOptions;
import io.grpc.Channel;
import io.grpc.ClientCall;
import io.grpc.ClientInterceptor;
import io.grpc.Deadline;
import io.grpc.MethodDescriptor;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

/**
 * Records every RPC method and gRPC {@link Deadline} attached by GAX on a test channel so retry and
 * timeout tests can verify exact attempt counts and configured timeout propagation without sleeps.
 */
@NullMarked
final class DeadlineRecordingInterceptor implements ClientInterceptor {
  private static final class RecordedCall {
    private final String fullMethodName;
    private final @Nullable Long remainingDeadlineMillis;

    private RecordedCall(String fullMethodName, @Nullable Long remainingDeadlineMillis) {
      this.fullMethodName = fullMethodName;
      this.remainingDeadlineMillis = remainingDeadlineMillis;
    }
  }

  private final List<RecordedCall> recordedCalls = Collections.synchronizedList(new ArrayList<>());

  void reset() {
    recordedCalls.clear();
  }

  void assertRecordedCalls(
      MethodDescriptor<?, ?> expectedMethod, int expectedCount, Duration maxRemainingDeadline) {
    List<RecordedCall> calls;
    synchronized (recordedCalls) {
      calls = new ArrayList<>(recordedCalls);
    }
    String expectedMethodName = expectedMethod.getFullMethodName();
    assertEquals(
        "Unexpected RPC count for "
            + expectedMethodName
            + "; recorded calls: "
            + calls.stream().map(call -> call.fullMethodName).collect(Collectors.toList()),
        expectedCount,
        calls.size());
    long maxRemainingMillis = maxRemainingDeadline.toMillis();
    for (int index = 0; index < calls.size(); index++) {
      RecordedCall call = calls.get(index);
      assertEquals(
          "Unexpected RPC method at attempt " + index, expectedMethodName, call.fullMethodName);
      Long remainingDeadlineMillis = call.remainingDeadlineMillis;
      assertNotNull(
          "Expected GAX to attach a gRPC Deadline at attempt " + index, remainingDeadlineMillis);
      assertTrue(
          "Expected remaining deadline in (0, "
              + maxRemainingMillis
              + "ms] at attempt "
              + index
              + ", got "
              + remainingDeadlineMillis
              + "ms",
          remainingDeadlineMillis > 0 && remainingDeadlineMillis <= maxRemainingMillis);
    }
  }

  @Override
  public <ReqT, RespT> ClientCall<ReqT, RespT> interceptCall(
      MethodDescriptor<ReqT, RespT> method, CallOptions callOptions, Channel next) {
    Deadline deadline = callOptions.getDeadline();
    Long remainingMillis = deadline == null ? null : deadline.timeRemaining(TimeUnit.MILLISECONDS);
    recordedCalls.add(new RecordedCall(method.getFullMethodName(), remainingMillis));
    return next.newCall(method, callOptions);
  }
}

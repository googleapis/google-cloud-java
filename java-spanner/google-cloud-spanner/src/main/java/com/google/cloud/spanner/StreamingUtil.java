/*
 * Copyright 2024 Google LLC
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

import com.google.api.core.ApiFuture;
import com.google.api.core.ApiFutures;
import com.google.common.base.Preconditions;
import java.util.concurrent.ScheduledExecutorService;
import org.jspecify.annotations.Nullable;

final class StreamingUtil {

  private StreamingUtil() {}

  @Nullable
  static GrpcResultSet unwrapGrpcResultSet(ResultSet resultSet) {
    ResultSet current = resultSet;
    while (current instanceof ForwardingResultSet) {
      current = ((ForwardingResultSet) current).getDelegate();
    }
    return current instanceof GrpcResultSet ? (GrpcResultSet) current : null;
  }

  static boolean initiateStreaming(
      ResultSet resultSet, AsyncResultSet.StreamMessageListener streamMessageListener) {
    if (resultSet instanceof StreamingResultSet) {
      return ((StreamingResultSet) resultSet).initiateStreaming(streamMessageListener);
    }
    return false;
  }

  /**
   * Initiates streaming asynchronously when {@code resultSet} is (or wraps) a {@link
   * GrpcResultSet}, intentionally unwrapping {@link ForwardingResultSet} layers directly to it
   * (bypassing any {@code initiateStreaming} override on wrappers around a {@link GrpcResultSet}).
   * Otherwise falls back to {@link #initiateStreaming(ResultSet,
   * AsyncResultSet.StreamMessageListener)} on {@code resultSet}.
   */
  static ApiFuture<Boolean> initiateStreamingAsync(
      ResultSet resultSet,
      AsyncResultSet.StreamMessageListener streamMessageListener,
      ScheduledExecutorService scheduler) {
    Preconditions.checkNotNull(resultSet);
    Preconditions.checkNotNull(streamMessageListener);
    Preconditions.checkNotNull(scheduler);
    GrpcResultSet grpcResultSet = unwrapGrpcResultSet(resultSet);
    if (grpcResultSet != null) {
      return grpcResultSet.initiateStreamingAsync(streamMessageListener, scheduler);
    }
    return ApiFutures.immediateFuture(initiateStreaming(resultSet, streamMessageListener));
  }

  static boolean isDataAvailable(ResultSet resultSet) {
    Preconditions.checkNotNull(resultSet);
    if (resultSet instanceof StreamingResultSet) {
      return ((StreamingResultSet) resultSet).isDataAvailable();
    }
    return true;
  }
}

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

import com.google.api.core.InternalApi;

/** Streaming implementation of ResultSet that supports streaming of chunks */
interface StreamingResultSet extends ResultSet {

  /**
   * Returns the {@link boolean} for this {@link ResultSet}. This method will be used by
   * AsyncResultSet internally to initiate gRPC streaming. This method should not be called by the
   * users.
   */
  @InternalApi
  boolean initiateStreaming(AsyncResultSet.StreamMessageListener streamMessageListener);

  /**
   * Returns true if data (a chunk, row, EOF, or error) is available to read immediately without
   * blocking the calling thread on network I/O.
   *
   * <p>The default implementation returns {@code true} to maintain backward compatibility with
   * synchronous implementations, conservatively indicating that data may be available rather than
   * causing the calling thread to wait indefinitely. If the result set has already been closed,
   * this also returns {@code true} because subsequent read operations will complete or fail fast
   * without blocking.
   *
   * @return true if data (a chunk, row, EOF, or error) is available without blocking on network
   *     I/O; false otherwise.
   */
  @InternalApi
  default boolean isDataAvailable() {
    return true;
  }

  /**
   * Returns {@code true} if this result set started a stream with an inlined {@code
   * BeginTransaction} and has not yet consumed the response that carries the transaction ID.
   */
  @InternalApi
  default boolean isAwaitingInlinedBeginTransaction() {
    return false;
  }
}

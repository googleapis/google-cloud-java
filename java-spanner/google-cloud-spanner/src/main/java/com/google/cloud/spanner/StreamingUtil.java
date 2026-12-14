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

import com.google.common.base.Preconditions;

final class StreamingUtil {

  private StreamingUtil() {}

  static boolean initiateStreaming(
      ResultSet resultSet, AsyncResultSet.StreamMessageListener streamMessageListener) {
    if (resultSet instanceof StreamingResultSet) {
      return ((StreamingResultSet) resultSet).initiateStreaming(streamMessageListener);
    }
    return false;
  }

  static boolean isDataAvailable(ResultSet resultSet) {
    Preconditions.checkNotNull(resultSet);
    if (resultSet instanceof StreamingResultSet) {
      return ((StreamingResultSet) resultSet).isDataAvailable();
    }
    return true;
  }

  static boolean isAwaitingInlinedBeginTransaction(ResultSet resultSet) {
    Preconditions.checkNotNull(resultSet);
    return resultSet instanceof StreamingResultSet
        && ((StreamingResultSet) resultSet).isAwaitingInlinedBeginTransaction();
  }
}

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

package com.google.cloud.firestore;

import com.google.firestore.v1.RequestOptions;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

/** Builds the {@link RequestOptions} that are attached to outbound Firestore requests. */
@NullMarked
final class RequestOptionsHelper {

  private RequestOptionsHelper() {}

  /**
   * Returns the request options holding the client-level request tags configured on {@code
   * firestoreOptions}.
   *
   * <p>If there are no tags, {@link RequestOptions#getDefaultInstance()} is returned so that
   * callers can leave the {@code request_options} field of the outbound request unset.
   *
   * @param firestoreOptions the client options holding client-level request tags, if any
   * @return the request options to attach to the request
   */
  static RequestOptions createRequestOptions(@Nullable FirestoreOptions firestoreOptions) {
    List<String> clientTags =
        firestoreOptions != null ? firestoreOptions.getRequestTags() : Collections.emptyList();
    if (clientTags.isEmpty()) {
      return RequestOptions.getDefaultInstance();
    }
    return RequestOptions.newBuilder().addAllRequestTags(clientTags).build();
  }

  /**
   * Builds the request options like {@link #createRequestOptions} and passes them to {@code
   * setter}, typically the {@code setRequestOptions} method of an outbound request builder.
   *
   * <p>If there are no request options to send, {@code setter} is not called, so the {@code
   * request_options} field of the outbound request stays unset.
   *
   * @param firestoreOptions the client options holding client-level request tags, if any
   * @param setter receives the request options when there are any to send
   */
  static void setRequestOptions(
      @Nullable FirestoreOptions firestoreOptions, Consumer<RequestOptions> setter) {
    RequestOptions requestOptions = createRequestOptions(firestoreOptions);
    if (!requestOptions.equals(RequestOptions.getDefaultInstance())) {
      setter.accept(requestOptions);
    }
  }
}

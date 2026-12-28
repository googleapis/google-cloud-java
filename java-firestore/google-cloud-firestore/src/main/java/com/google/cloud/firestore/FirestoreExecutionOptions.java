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

import com.google.api.core.BetaApi;
import com.google.cloud.firestore.models.RequestOptions;
import com.google.common.base.Preconditions;
import java.util.Objects;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

/**
 * Per-request options that can be passed to Firestore operations, such as {@link
 * DocumentReference#get(FirestoreExecutionOptions)} or {@link
 * Query#get(FirestoreExecutionOptions)}.
 *
 * <p>Currently this holds the {@link RequestOptions} (for example, request tags) to attach to the
 * outbound request. Request tags set here are sent in addition to any client-level tags configured
 * with {@link FirestoreOptions.Builder#setRequestTags}.
 *
 * <pre>{@code
 * FirestoreExecutionOptions executionOptions =
 *     FirestoreExecutionOptions.newBuilder()
 *         .setRequestOptions(
 *             RequestOptions.newBuilder()
 *                 .setRequestTags(Arrays.asList("feature=checkout", "team=payments"))
 *                 .build())
 *         .build();
 * DocumentSnapshot snapshot = firestore.document("users/alice").get(executionOptions).get();
 * }</pre>
 */
@BetaApi
@NullMarked
public final class FirestoreExecutionOptions {

  private static final FirestoreExecutionOptions DEFAULT_INSTANCE = newBuilder().build();

  private final RequestOptions requestOptions;

  private FirestoreExecutionOptions(Builder builder) {
    this.requestOptions = builder.requestOptions;
  }

  /** Returns the {@link RequestOptions} to attach to the request. */
  public RequestOptions getRequestOptions() {
    return requestOptions;
  }

  /** Returns a builder initialized with the values of this instance. */
  public Builder toBuilder() {
    return new Builder(this);
  }

  /** Returns a new, empty builder. */
  public static Builder newBuilder() {
    return new Builder();
  }

  /** Returns a {@code FirestoreExecutionOptions} instance with no options set. */
  public static FirestoreExecutionOptions getDefaultInstance() {
    return DEFAULT_INSTANCE;
  }

  @Override
  public boolean equals(@Nullable Object o) {
    if (this == o) {
      return true;
    }
    if (!(o instanceof FirestoreExecutionOptions)) {
      return false;
    }
    FirestoreExecutionOptions that = (FirestoreExecutionOptions) o;
    return requestOptions.equals(that.requestOptions);
  }

  @Override
  public int hashCode() {
    return Objects.hash(requestOptions);
  }

  @Override
  public String toString() {
    return "FirestoreExecutionOptions{requestOptions=" + requestOptions + "}";
  }

  /** Builder for {@link FirestoreExecutionOptions}. */
  public static final class Builder {
    private RequestOptions requestOptions = RequestOptions.getDefaultInstance();

    private Builder() {}

    private Builder(FirestoreExecutionOptions options) {
      this.requestOptions = options.requestOptions;
    }

    /**
     * Sets the {@link RequestOptions}, such as request tags, to attach to the request.
     *
     * @param requestOptions the request options to set
     * @return this builder
     */
    public Builder setRequestOptions(RequestOptions requestOptions) {
      this.requestOptions = Preconditions.checkNotNull(requestOptions, "requestOptions");
      return this;
    }

    /** Builds the {@link FirestoreExecutionOptions} instance. */
    public FirestoreExecutionOptions build() {
      return new FirestoreExecutionOptions(this);
    }
  }
}

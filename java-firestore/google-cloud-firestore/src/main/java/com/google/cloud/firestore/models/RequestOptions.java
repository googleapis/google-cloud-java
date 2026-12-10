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

package com.google.cloud.firestore.models;

import com.google.api.core.BetaApi;
import com.google.api.core.InternalApi;
import com.google.common.base.Preconditions;
import com.google.common.collect.ImmutableList;
import java.util.List;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

/**
 * Options to attach to a Firestore request, such as request tags.
 *
 * <p>Request tags are free-form strings (for example, {@code "feature=checkout"}) that are attached
 * to a request and can be used to break down usage in Firestore Usage Insights.
 */
@BetaApi
@NullMarked
public final class RequestOptions {

  private static final RequestOptions DEFAULT_INSTANCE =
      new RequestOptions(com.google.firestore.v1.RequestOptions.getDefaultInstance());

  private final com.google.firestore.v1.RequestOptions proto;

  private RequestOptions(com.google.firestore.v1.RequestOptions proto) {
    this.proto = proto;
  }

  /** Returns a new, empty builder. */
  public static Builder newBuilder() {
    return new Builder(com.google.firestore.v1.RequestOptions.newBuilder());
  }

  /** Returns a {@code RequestOptions} instance with no options set. */
  public static RequestOptions getDefaultInstance() {
    return DEFAULT_INSTANCE;
  }

  /** Returns the request tags. */
  public List<String> getRequestTags() {
    return proto.getRequestTagsList();
  }

  /** Returns a builder initialized with the values of this instance. */
  public Builder toBuilder() {
    return new Builder(proto.toBuilder());
  }

  /** Returns the protobuf representation of these options. */
  @InternalApi
  public com.google.firestore.v1.RequestOptions toPb() {
    return proto;
  }

  @Override
  public boolean equals(@Nullable Object o) {
    if (this == o) {
      return true;
    }
    if (!(o instanceof RequestOptions)) {
      return false;
    }
    RequestOptions that = (RequestOptions) o;
    return proto.equals(that.proto);
  }

  @Override
  public int hashCode() {
    return proto.hashCode();
  }

  @Override
  public String toString() {
    return "RequestOptions{requestTags=" + getRequestTags() + "}";
  }

  /** Builder for {@link RequestOptions}. */
  public static final class Builder {

    private final com.google.firestore.v1.RequestOptions.Builder protoBuilder;

    private Builder(com.google.firestore.v1.RequestOptions.Builder protoBuilder) {
      this.protoBuilder = protoBuilder;
    }

    /**
     * Sets the request tags, replacing any previously set tags.
     *
     * @param requestTags the request tags to set
     * @return this builder
     * @throws NullPointerException if {@code requestTags} or any of its elements is null, in which
     *     case the previously set tags are left unchanged
     */
    public Builder setRequestTags(List<String> requestTags) {
      Preconditions.checkNotNull(requestTags, "requestTags");
      // Copy first so that a null element fails before the existing tags are cleared.
      List<String> tags = ImmutableList.copyOf(requestTags);
      protoBuilder.clearRequestTags();
      protoBuilder.addAllRequestTags(tags);
      return this;
    }

    /**
     * Adds a request tag.
     *
     * @param requestTag the request tag to add
     * @return this builder
     */
    public Builder addRequestTag(String requestTag) {
      Preconditions.checkNotNull(requestTag, "requestTag");
      protoBuilder.addRequestTags(requestTag);
      return this;
    }

    /** Builds the {@link RequestOptions} instance. */
    public RequestOptions build() {
      return new RequestOptions(protoBuilder.build());
    }
  }
}

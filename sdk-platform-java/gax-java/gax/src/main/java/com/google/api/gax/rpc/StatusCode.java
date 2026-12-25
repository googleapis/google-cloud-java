/*
 * Copyright 2017 Google LLC
 *
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions are
 * met:
 *
 *     * Redistributions of source code must retain the above copyright
 * notice, this list of conditions and the following disclaimer.
 *     * Redistributions in binary form must reproduce the above
 * copyright notice, this list of conditions and the following disclaimer
 * in the documentation and/or other materials provided with the
 * distribution.
 *     * Neither the name of Google LLC nor the names of its
 * contributors may be used to endorse or promote products derived from
 * this software without specific prior written permission.
 *
 * THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS
 * "AS IS" AND ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT
 * LIMITED TO, THE IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR
 * A PARTICULAR PURPOSE ARE DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT
 * OWNER OR CONTRIBUTORS BE LIABLE FOR ANY DIRECT, INDIRECT, INCIDENTAL,
 * SPECIAL, EXEMPLARY, OR CONSEQUENTIAL DAMAGES (INCLUDING, BUT NOT
 * LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR SERVICES; LOSS OF USE,
 * DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER CAUSED AND ON ANY
 * THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY, OR TORT
 * (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE
 * OF THIS SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
 */
package com.google.api.gax.rpc;

import com.google.api.core.InternalExtensionOnly;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

/**
 * Status code of an API call, pairing a canonical {@link StatusCode.Code} with the underlying
 * transport status.
 *
 * <p>Use {@link #getCode()} for the standard, transport-independent {@link StatusCode.Code} value
 * and {@link #getTransportCode()} for the raw transport status ({@code io.grpc.Status.Code} over
 * gRPC, a numeric HTTP status {@code Integer} over HTTP/JSON, or {@code null} for local client-side
 * failures).
 *
 * <p>gRPC status codes map 1:1 to {@link StatusCode.Code}, whereas HTTP/JSON derives {@link
 * StatusCode.Code} from numeric HTTP status codes, where multiple canonical codes share the same
 * HTTP status (such as 400, 409, and 500). For transport-specific behavior, see <a
 * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.grpc.GrpcStatusCode">GrpcStatusCode</a>
 * and <a
 * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.httpjson.HttpJsonStatusCode">HttpJsonStatusCode</a>.
 *
 * <p>The canonical status codes are modeled after gRPC status codes. For more information, see <a
 * href="https://grpc.io/docs/guides/status-codes/">gRPC status codes</a>.
 */
@NullMarked
@InternalExtensionOnly
public interface StatusCode {

  /**
   * Canonical transport-independent status codes matching <a
   * href="https://docs.cloud.google.com/java/docs/reference/proto-google-common-protos/latest/com.google.rpc.Code">google.rpc.Code</a>.
   *
   * <p>Multiple canonical codes share the same default HTTP status code (for example, {@link
   * #ALREADY_EXISTS} and {@link #ABORTED} both map to HTTP 409, and HTTP 400 and 500 are also
   * shared), so mapping from a numeric HTTP status code cannot distinguish between codes that share
   * the same HTTP status. See <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.httpjson.HttpJsonStatusCode">HttpJsonStatusCode</a>
   * for the HTTP/JSON mapping rules.
   */
  enum Code {
    OK(200),
    CANCELLED(499),
    UNKNOWN(500),
    INVALID_ARGUMENT(400),
    DEADLINE_EXCEEDED(504),
    NOT_FOUND(404),
    ALREADY_EXISTS(409),
    PERMISSION_DENIED(403),
    RESOURCE_EXHAUSTED(429),
    FAILED_PRECONDITION(400),
    ABORTED(409),
    OUT_OF_RANGE(400),
    UNIMPLEMENTED(501),
    INTERNAL(500),
    UNAVAILABLE(503),
    DATA_LOSS(500),
    UNAUTHENTICATED(401);

    Code(int httpStatusCode) {
      this.httpStatusCode = httpStatusCode;
    }

    private int httpStatusCode;

    /** Returns the canonical HTTP status code associated with this {@code Code}. */
    public int getHttpStatusCode() {
      return httpStatusCode;
    }
  }

  /** Returns the canonical transport-independent {@link StatusCode.Code} enum value. */
  Code getCode();

  /**
   * Returns the transport-specific status code value (such as {@code io.grpc.Status.Code} for gRPC
   * or an HTTP status {@code Integer} for HTTP/JSON), or {@code null} for local client-side
   * failures that did not come from a transport response (such as {@link
   * WatchdogTimeoutException}).
   */
  @Nullable Object getTransportCode();
}

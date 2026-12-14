/*
 * Copyright 2016 Google LLC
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

import com.google.common.base.Preconditions;
import java.util.Map;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

/**
 * Represents an exception thrown when a Google Cloud API call fails.
 *
 * <p>Client libraries typically throw a status-specific subclass (such as {@link NotFoundException}
 * or {@link UnavailableException}), so you can catch either a specific subclass or {@code
 * ApiException}. Call {@link #getStatusCode()} for the error's status code, and call {@link
 * #getReason()}, {@link #getDomain()}, {@link #getMetadata()}, or {@link #getErrorDetails()} for
 * structured error details when provided by the server.
 *
 * <pre>{@code
 * try {
 *   client.getResource(request);
 * } catch (NotFoundException e) {
 *   // Handle a specific status subclass directly.
 * } catch (ApiException e) {
 *   StatusCode.Code code = e.getStatusCode().getCode();
 *   String reason = e.getReason(); // May be null if ErrorInfo is absent.
 *   ErrorDetails details = e.getErrorDetails(); // May be null or empty.
 * }
 * }</pre>
 */
@NullMarked
public class ApiException extends RuntimeException {

  private static final long serialVersionUID = -4375114339928877996L;

  private final @Nullable ErrorDetails errorDetails;
  private final StatusCode statusCode;
  private final boolean retryable;

  public ApiException(@Nullable Throwable cause, StatusCode statusCode, boolean retryable) {
    this(cause, statusCode, retryable, null);
  }

  public ApiException(
      @Nullable String message,
      @Nullable Throwable cause,
      StatusCode statusCode,
      boolean retryable) {
    super(message, cause);
    this.statusCode = Preconditions.checkNotNull(statusCode);
    this.retryable = retryable;
    this.errorDetails = null;
  }

  public ApiException(
      @Nullable Throwable cause,
      StatusCode statusCode,
      boolean retryable,
      @Nullable ErrorDetails errorDetails) {
    super(cause);
    this.statusCode = Preconditions.checkNotNull(statusCode);
    this.retryable = retryable;
    this.errorDetails = errorDetails;
  }

  public ApiException(
      @Nullable String message,
      @Nullable Throwable cause,
      StatusCode statusCode,
      boolean retryable,
      @Nullable ErrorDetails errorDetails) {
    super(message, cause);
    this.statusCode = Preconditions.checkNotNull(statusCode);
    this.retryable = retryable;
    this.errorDetails = errorDetails;
  }

  /**
   * Returns whether this method's default retry configuration classified this exception's status
   * code as retryable.
   *
   * <p>Do not rely on this flag in a catch block to decide whether to retry again. GAX sets this
   * flag internally when translating a transport error so its own retry loop knows whether the
   * status code is eligible for retry, and then rethrows the same exception once retries stop. As a
   * result, this flag reflects client settings rather than server retryability or remaining retry
   * budget:
   *
   * <ul>
   *   <li>It remains {@code true} even after GAX has exhausted all retry attempts or when automatic
   *       retries are disabled (for example, {@code maxAttempts = 1}).
   *   <li>It is {@code false} for failures without a gRPC or HTTP error status (such as a network
   *       {@code IOException}), for HTTP redirects and local cancellations, and for transient
   *       errors on methods whose configured retryable codes omit that status.
   *   <li>Some client-side exceptions set this flag directly rather than from method retryable
   *       codes (for example, streaming wait timeouts in {@link WatchdogTimeoutException}).
   * </ul>
   *
   * <p>For details on configuring automatic retries, see <a
   * href="https://docs.cloud.google.com/java/docs/client-retries#when_an_rpc_is_retried">When an
   * RPC is retried</a>.
   */
  public boolean isRetryable() {
    return retryable;
  }

  /**
   * Returns the status code of the underlying error. Use {@link StatusCode#getCode()} for the
   * standard {@link StatusCode.Code} shared across gRPC and HTTP/JSON, and {@link
   * StatusCode#getTransportCode()} for the underlying transport status (if any).
   */
  public StatusCode getStatusCode() {
    return statusCode;
  }

  /**
   * Returns the machine-readable error reason, or {@code null} if {@link
   * ErrorDetails#getErrorInfo()} is absent. This is a constant value that identifies the cause of
   * the error, such as {@code SERVICE_DISABLED}. See <a
   * href="https://docs.cloud.google.com/java/docs/reference/proto-google-common-protos/latest/com.google.rpc.ErrorInfo#com_google_rpc_ErrorInfo_getReason__">ErrorInfo.getReason()</a>
   * and <a href="https://google.aip.dev/193#errorinfo">AIP-193: ErrorInfo</a>.
   */
  public @Nullable String getReason() {
    if (isErrorInfoEmpty()) {
      return null;
    }
    return errorDetails.getErrorInfo().getReason();
  }

  /**
   * Returns the logical grouping to which the reason belongs, or {@code null} if {@link
   * ErrorDetails#getErrorInfo()} is absent. The error domain is typically the registered service
   * name of the tool or product that generates the error, such as {@code googleapis.com}. See <a
   * href="https://docs.cloud.google.com/java/docs/reference/proto-google-common-protos/latest/com.google.rpc.ErrorInfo#com_google_rpc_ErrorInfo_getDomain__">ErrorInfo.getDomain()</a>.
   */
  public @Nullable String getDomain() {
    if (isErrorInfoEmpty()) {
      return null;
    }
    return errorDetails.getErrorInfo().getDomain();
  }

  /**
   * Returns key-value metadata from {@link ErrorDetails#getErrorInfo()} providing extra context
   * about the error, or {@code null} if {@code ErrorInfo} is absent. See <a
   * href="https://docs.cloud.google.com/java/docs/reference/proto-google-common-protos/latest/com.google.rpc.ErrorInfo#com_google_rpc_ErrorInfo_getMetadataMap__">ErrorInfo.getMetadataMap()</a>.
   */
  public @Nullable Map<String, String> getMetadata() {
    if (isErrorInfoEmpty()) {
      return null;
    }
    return errorDetails.getErrorInfo().getMetadataMap();
  }

  /**
   * Returns structured error details attached to this error, or {@code null} if none were attached.
   *
   * <p>This returns {@code null} for client-side and network failures and for gRPC errors that do
   * not include parseable trailing error metadata ({@code grpc-status-details-bin}, as described in
   * the <a href="https://grpc.io/docs/guides/error/#richer-error-model">gRPC richer error
   * model</a>). For HTTP/JSON error responses with no recognized standard details, this returns an
   * empty {@link ErrorDetails} whose accessors return {@code null}. Always check both the returned
   * {@code ErrorDetails} and the specific detail getter (or use {@link #getReason()}, {@link
   * #getDomain()}, and {@link #getMetadata()}).
   *
   * <p>Over gRPC, both standard {@code com.google.rpc} detail types and custom protobuf details are
   * preserved. Over HTTP/JSON, only standard {@code com.google.rpc} detail types are parsed and
   * custom detail types are dropped. See {@link ErrorDetails} for all supported detail types and
   * parsing rules.
   */
  public @Nullable ErrorDetails getErrorDetails() {
    return errorDetails;
  }

  private boolean isErrorInfoEmpty() {
    return errorDetails == null || errorDetails.getErrorInfo() == null;
  }
}

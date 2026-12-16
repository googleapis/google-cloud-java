/*
 * Copyright 2026 Google LLC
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
package com.google.api.gax.tracing;

import com.google.api.gax.rpc.ApiException;
import com.google.api.gax.rpc.DeadlineExceededException;
import com.google.api.gax.rpc.WatchdogTimeoutException;
import com.google.common.base.Strings;
import com.google.common.collect.ImmutableSet;
import com.google.common.util.concurrent.UncheckedExecutionException;
import java.net.BindException;
import java.net.ConnectException;
import java.net.NoRouteToHostException;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;
import java.nio.channels.UnresolvedAddressException;
import java.security.GeneralSecurityException;
import java.util.Set;
import javax.net.ssl.SSLHandshakeException;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
public class ErrorTypeUtil {

  enum ErrorType {
    CLIENT_TIMEOUT,
    CLIENT_CONNECTION_ERROR,
    CLIENT_REQUEST_ERROR,
    /** Placeholder for potential future request body errors. */
    CLIENT_REQUEST_BODY_ERROR,
    /** Placeholder for potential future response decode errors. */
    CLIENT_RESPONSE_DECODE_ERROR,
    /** Placeholder for potential future redirect errors. */
    CLIENT_REDIRECT_ERROR,
    CLIENT_AUTHENTICATION_ERROR,
    /** Placeholder for potential future unknown errors. */
    CLIENT_UNKNOWN_ERROR,
    INTERNAL;
  }

  // Upper bound on ApiException cause-chain traversal to prevent infinite loops on cyclic causes
  // and bound inspection depth.
  private static final int MAX_CAUSE_DEPTH = 16;

  private static final Set<Class<? extends Throwable>> AUTHENTICATION_EXCEPTION_CLASSES =
      ImmutableSet.of(GeneralSecurityException.class);

  private static final Set<Class<? extends Throwable>> CLIENT_TIMEOUT_EXCEPTION_CLASSES =
      ImmutableSet.of(
          SocketTimeoutException.class,
          WatchdogTimeoutException.class,
          DeadlineExceededException.class);

  private static final Set<Class<? extends Throwable>> CLIENT_CONNECTION_EXCEPTIONS =
      ImmutableSet.of(
          ConnectException.class,
          UnknownHostException.class,
          SSLHandshakeException.class,
          UnresolvedAddressException.class,
          NoRouteToHostException.class,
          BindException.class);

  /**
   * Extracts a low-cardinality string representing the specific classification of the error to be
   * used in the {@link ObservabilityAttributes#ERROR_TYPE_ATTRIBUTE} attribute.
   *
   * <p>This value is determined based on the following priority:
   *
   * <ol>
   *   <li><b>{@code google.rpc.ErrorInfo.reason}:</b> If the error response from the service
   *       includes {@code google.rpc.ErrorInfo} details, the reason field (e.g.,
   *       "RATE_LIMIT_EXCEEDED", "SERVICE_DISABLED") will be used. This offers the most precise
   *       error cause.
   *   <li><b>Specific Server Error Code:</b> If no {@code ErrorInfo.reason} is available and it is
   *       not a client-side failure, but a server error code was received:
   *       <ul>
   *         <li>For HTTP: The HTTP status code (e.g., "403", "503").
   *         <li>For gRPC: The gRPC status code name (e.g., "PERMISSION_DENIED", "UNAVAILABLE").
   *       </ul>
   *   <li><b>Client-Side Network/Operational Errors:</b> For errors occurring within the client
   *       library or network stack, mapping to specific enum representations from {@link
   *       ErrorType}. This includes checking the exception for diagnostic markers (e.g., {@code
   *       ConnectException} or {@code SocketTimeoutException}).
   *   <li><b>Language-specific error type:</b> The class or struct name of the exception or error
   *       if available. This must be low-cardinality, meaning it returns the short name of the
   *       exception class (e.g. {@code "IllegalStateException"}) rather than its message.
   *   <li><b>Internal Fallback:</b> If the error doesn't fit any of the above categories, {@code
   *       "INTERNAL"} will be used, indicating an unexpected issue within the client library's own
   *       logic.
   * </ol>
   *
   * @param error the Throwable from which to extract the error type string.
   * @return a low-cardinality string representing the specific error type
   */
  // Requirement source: go/clo:product-requirements-v1
  public static String extractErrorType(Throwable error) {

    // 1. Unwrap standard wrapper exceptions if present
    Throwable realError = getRealCause(error);

    // 2. Attempt to extract specific error type from the main exception
    String specificError = extractKnownErrorType(realError);
    if (specificError != null) {
      return specificError;
    }

    // 3. Language-specific error type fallback
    String exceptionName = realError.getClass().getSimpleName();
    if (!Strings.isNullOrEmpty(exceptionName)) {
      return exceptionName;
    }

    // 4. Internal Fallback
    return ErrorType.INTERNAL.toString();
  }

  /**
   * Unwraps standard execution wrappers to find the real cause of the failure.
   *
   * <p>This method specifically unwraps:
   *
   * <ul>
   *   <li>{@link com.google.common.util.concurrent.UncheckedExecutionException}: This is an
   *       unchecked exception often thrown by {@code ApiExceptions.callAndTranslateApiException} or
   *       {@code ServerStreamIterator} when a checked exception or error occurs.
   * </ul>
   *
   * @param t the Throwable to unwrap.
   * @return the cause of the exception if it is an instance of {@link UncheckedExecutionException}
   *     and has a cause; otherwise, the throwable itself.
   */
  private static Throwable getRealCause(Throwable t) {
    if (t.getCause() == null || !(t instanceof UncheckedExecutionException)) {
      return t;
    }
    return t.getCause();
  }

  /**
   * Attempts to extract a specific error type (reason, code, or client error) but returns null if
   * it cannot be specifically classified.
   */
  private static @Nullable String extractKnownErrorType(Throwable error) {
    // 1. Extract error info reason
    if (error instanceof ApiException) {
      String reason = ((ApiException) error).getReason();
      if (!Strings.isNullOrEmpty(reason)) {
        return reason;
      }
    }

    // 2. Attempt client side error before server status code so client-side exceptions that carry
    // a synthetic transport status code (such as DeadlineExceededException) classify as client
    // errors (e.g., CLIENT_TIMEOUT).
    String clientError = getClientSideError(error);
    if (clientError != null) {
      return clientError;
    }

    // 3. Extract server status code
    if (error instanceof ApiException) {
      String errorCode = extractServerErrorCode((ApiException) error);
      if (errorCode != null) {
        return errorCode;
      }
    }

    return null;
  }

  /**
   * Extracts the server error code from an ApiException.
   *
   * @param apiException The ApiException to extract the error code from.
   * @return A string representing the error code, or null if no specific code can be determined.
   */
  private static @Nullable String extractServerErrorCode(ApiException apiException) {
    if (apiException.getStatusCode() != null) {
      Object transportCode = apiException.getStatusCode().getTransportCode();
      if (transportCode != null) {
        return String.valueOf(transportCode);
      }
    }
    return null;
  }

  /**
   * Determines the client-side error type based on the provided Throwable. This method checks for
   * various network and client-specific exceptions.
   *
   * @param error The Throwable to analyze.
   * @return A string representing the client-side error type, or null if not matched.
   */
  private static @Nullable String getClientSideError(Throwable error) {
    if (isClientTimeout(error)) {
      return ErrorType.CLIENT_TIMEOUT.toString();
    }
    if (isClientConnectionError(error)) {
      return ErrorType.CLIENT_CONNECTION_ERROR.toString();
    }
    if (isClientAuthenticationError(error)) {
      return ErrorType.CLIENT_AUTHENTICATION_ERROR.toString();
    }
    // This covers CLIENT_REQUEST_ERROR for general illegal arguments in client requests.
    if (error instanceof IllegalArgumentException) {
      return ErrorType.CLIENT_REQUEST_ERROR.toString();
    }
    return null;
  }

  /**
   * Checks whether the given Throwable represents a client-side transport failure (timeout,
   * connection, or authentication error) where no HTTP response was received from the server.
   *
   * @param e The Throwable to check.
   * @return true if the error is a client-side transport error, false otherwise.
   */
  static boolean isClientTransportError(Throwable e) {
    // Unwrap standard execution wrappers before checking client transport error categories.
    Throwable realError = getRealCause(e);
    return isClientTimeout(realError)
        || isClientConnectionError(realError)
        || isClientAuthenticationError(realError);
  }

  /**
   * Checks if the given Throwable represents a client-side timeout error. This includes socket
   * timeouts, GAX-specific watchdog timeouts, and deadline exceeded exceptions.
   *
   * @param e The Throwable to check.
   * @return true if the error is a client timeout, false otherwise.
   */
  private static boolean isClientTimeout(Throwable e) {
    return matchesClientErrorClass(e, CLIENT_TIMEOUT_EXCEPTION_CLASSES);
  }

  /**
   * Checks if the given Throwable represents a client-side connection error. This includes issues
   * with establishing connections, unknown hosts, SSL handshakes, and unresolved addresses.
   *
   * @param e The Throwable to check.
   * @return true if the error is a client connection error, false otherwise.
   */
  private static boolean isClientConnectionError(Throwable e) {
    return matchesClientErrorClass(e, CLIENT_CONNECTION_EXCEPTIONS);
  }

  /**
   * Checks if the given Throwable represents a client-side authentication error.
   *
   * @param e The Throwable to check.
   * @return true if the error is a client authentication error, false otherwise.
   */
  private static boolean isClientAuthenticationError(Throwable e) {
    return matchesClientErrorClass(e, AUTHENTICATION_EXCEPTION_CLASSES);
  }

  /**
   * Checks whether {@code t} matches any class in {@code errorClasses}. When {@code t} is an {@link
   * ApiException}, walks its cause chain (bounded by {@link #MAX_CAUSE_DEPTH}) because GAX
   * transport exception factories wrap client-side network and security failures in {@link
   * ApiException}. Non-{@link ApiException} throwables are checked directly without cause-chain
   * traversal.
   *
   * @param t The Throwable to check.
   * @param errorClasses A set of class objects to check against.
   * @return true if a matching error class is found, false otherwise.
   */
  private static boolean matchesClientErrorClass(
      Throwable t, Set<Class<? extends Throwable>> errorClasses) {
    if (!(t instanceof ApiException)) {
      return hasErrorClass(t, errorClasses);
    }
    // Walk GAX ApiException cause chains (e.g. UnknownException -> UnknownHostException in
    // HTTP/JSON, or UnavailableException -> StatusRuntimeException -> UnknownHostException in gRPC)
    // with a depth cap to guard against cyclic cause chains.
    Throwable current = t;
    for (int depth = 0; current != null && depth < MAX_CAUSE_DEPTH; depth++) {
      if (hasErrorClass(current, errorClasses)) {
        return true;
      }
      Throwable cause = current.getCause();
      if (cause == current) {
        break;
      }
      current = cause;
    }
    return false;
  }

  /**
   * Checks if the throwable is an instance of any of the specified error classes.
   *
   * @param t The Throwable to check.
   * @param errorClasses A set of class objects to check against.
   * @return true if the error is an instance of a class from the set, false otherwise.
   */
  private static boolean hasErrorClass(Throwable t, Set<Class<? extends Throwable>> errorClasses) {
    for (Class<? extends Throwable> errorClass : errorClasses) {
      if (errorClass.isInstance(t)) {
        return true;
      }
    }
    return false;
  }
}

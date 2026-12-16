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

package com.google.cloud.storage;

import com.google.api.client.http.HttpResponseException;
import com.google.api.gax.rpc.ApiException;
import com.google.api.gax.rpc.StatusCode;
import com.google.api.gax.rpc.WatchdogTimeoutException;
import com.google.common.base.Ascii;
import com.google.common.collect.ImmutableSet;
import io.grpc.Status;
import io.grpc.StatusException;
import io.grpc.StatusRuntimeException;
import java.io.IOException;
import java.io.InterruptedIOException;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;
import java.util.concurrent.CancellationException;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeoutException;
import javax.net.ssl.SSLException;
import org.checkerframework.checker.nullness.qual.Nullable;

/**
 * Centralized package-private utility that maps exceptions and status codes to canonical uppercase
 * error type strings for client metrics.
 */
final class StorageErrorTypeMapper {

  private static final int MAX_CAUSE_DEPTH = 20;

  static final String STATUS_OK = "OK";
  static final String STATUS_CANCELLED = "CANCELLED";
  static final String STATUS_UNKNOWN = "UNKNOWN";
  static final String STATUS_NOT_FOUND = "NOT_FOUND";
  static final String STATUS_UNAVAILABLE = "UNAVAILABLE";
  static final String STATUS_DEADLINE_EXCEEDED = "DEADLINE_EXCEEDED";

  private static final String STATUS_INVALID_ARGUMENT = "INVALID_ARGUMENT";
  private static final String STATUS_ABORTED = "ABORTED";
  private static final String STATUS_PERMISSION_DENIED = "PERMISSION_DENIED";
  private static final String STATUS_RESOURCE_EXHAUSTED = "RESOURCE_EXHAUSTED";
  private static final String STATUS_FAILED_PRECONDITION = "FAILED_PRECONDITION";
  private static final String STATUS_OUT_OF_RANGE = "OUT_OF_RANGE";
  private static final String STATUS_UNIMPLEMENTED = "UNIMPLEMENTED";
  private static final String STATUS_INTERNAL = "INTERNAL";
  private static final String STATUS_UNAUTHENTICATED = "UNAUTHENTICATED";

  static final String STATUS_TIMEOUT = "TIMEOUT";
  static final String STATUS_DNS_FAILURE = "DNS_FAILURE";
  static final String STATUS_TLS_FAILURE = "TLS_FAILURE";
  static final String STATUS_CONNECTION_ERROR = "CONNECTION_ERROR";
  static final String STATUS_AUTHENTICATION_ERROR = "AUTHENTICATION_ERROR";
  static final String STATUS_CHECKSUM_MISMATCH = "CHECKSUM_MISMATCH";

  // Descriptions grpc-auth's GoogleAuthLibraryCallCredentials uses when credentials fail.
  private static final ImmutableSet<String> CREDENTIAL_METADATA_DESCRIPTIONS =
      ImmutableSet.of(
          "Credentials failed to obtain metadata",
          "Failed computing credential metadata",
          "Failed to convert credential metadata");

  /**
   * Returns {@code true} if {@code errorType} represents a pre-server client/network failure (auth,
   * TLS, DNS, or connection error).
   */
  static boolean isPreServerErrorType(String errorType) {
    return STATUS_AUTHENTICATION_ERROR.equals(errorType)
        || STATUS_TLS_FAILURE.equals(errorType)
        || STATUS_DNS_FAILURE.equals(errorType)
        || STATUS_CONNECTION_ERROR.equals(errorType);
  }

  static String mapGrpcStatus(@Nullable Status status) {
    return mapGrpcStatus(status, 0);
  }

  private static String mapGrpcStatus(@Nullable Status status, int depth) {
    if (status == null || depth >= MAX_CAUSE_DEPTH) {
      return STATUS_UNKNOWN;
    }
    if (isCredentialMetadataStatus(status)) {
      return mapAuthErrorType(status.getCause(), depth + 1);
    }
    Throwable cause = status.getCause();
    if (cause != null && hasSpecificClientCause(cause, depth + 1)) {
      String mappedCause = mapKnownCause(null, cause, depth + 1);
      if (mappedCause != null) {
        return mappedCause;
      }
    }
    if (isServerChecksumGrpcStatus(status)) {
      return STATUS_CHECKSUM_MISMATCH;
    }
    if (status.getCode() == Status.Code.UNKNOWN) {
      return STATUS_UNKNOWN;
    }
    return status.getCode().name();
  }

  static String mapHttpResponseCode(int statusCode) {
    if (statusCode >= 200 && statusCode < 300) {
      return STATUS_OK;
    }
    switch (statusCode) {
      case 400:
        return STATUS_INVALID_ARGUMENT;
      case 401:
        return STATUS_UNAUTHENTICATED;
      case 403:
        return STATUS_PERMISSION_DENIED;
      case 404:
        return STATUS_NOT_FOUND;
      case 408:
        return STATUS_DEADLINE_EXCEEDED;
      case 409:
        return STATUS_ABORTED;
      case 412:
        return STATUS_FAILED_PRECONDITION;
      case 416:
        return STATUS_OUT_OF_RANGE;
      case 429:
        return STATUS_RESOURCE_EXHAUSTED;
      case 499:
        return STATUS_CANCELLED;
      case 500:
        return STATUS_INTERNAL;
      case 501:
        return STATUS_UNIMPLEMENTED;
      case 502:
      case 503:
        return STATUS_UNAVAILABLE;
      case 504:
        return STATUS_DEADLINE_EXCEEDED;
      default:
        return STATUS_UNKNOWN;
    }
  }

  static String mapThrowable(@Nullable Throwable t) {
    return mapThrowable(t, 0);
  }

  static String mapAuthErrorType(@Nullable Throwable t) {
    return mapAuthErrorType(t, 0);
  }

  private static String mapAuthErrorType(@Nullable Throwable t, int depth) {
    Throwable current = t;
    while (current != null && depth < MAX_CAUSE_DEPTH) {
      // SocketTimeoutException is an InterruptedIOException, so check it first. Connect timeouts to
      // the token endpoint stay AUTHENTICATION_ERROR rather than TIMEOUT.
      if (current instanceof SocketTimeoutException) {
        if (!isConnectTimeout((SocketTimeoutException) current)) {
          return STATUS_TIMEOUT;
        }
      } else if (current instanceof TimeoutException) {
        return STATUS_TIMEOUT;
      } else if (current instanceof CancellationException
          || current instanceof InterruptedException
          || current instanceof InterruptedIOException) {
        return STATUS_CANCELLED;
      }
      Throwable next = current.getCause();
      if (next == current) {
        break;
      }
      current = next;
      depth++;
    }
    return STATUS_AUTHENTICATION_ERROR;
  }

  /**
   * Returns {@code true} if {@code t} or a cause in its chain (bounded by {@link #MAX_CAUSE_DEPTH})
   * is a non-connect {@link SocketTimeoutException}, stopping before an authentication exception so
   * credential refresh and connect timeouts are not reported as GCS data stalls.
   */
  static boolean hasSocketTimeoutCause(@Nullable Throwable t) {
    Throwable current = t;
    int depth = 0;
    while (current != null && depth < MAX_CAUSE_DEPTH) {
      if (isAuthException(current)) {
        return false;
      }
      if (current instanceof SocketTimeoutException) {
        return !isConnectTimeout((SocketTimeoutException) current);
      }
      Throwable next = current.getCause();
      if (next == current) {
        break;
      }
      current = next;
      depth++;
    }
    return false;
  }

  static @Nullable String extractRpcStatusCode(@Nullable Throwable t) {
    Throwable curr = t;
    int depth = 0;
    while (curr != null && depth < MAX_CAUSE_DEPTH) {
      if (curr instanceof WatchdogTimeoutException) {
        return STATUS_CANCELLED;
      }
      if (curr instanceof StatusRuntimeException) {
        Status status = ((StatusRuntimeException) curr).getStatus();
        if (status != null && status.getCode() != null) {
          return status.getCode().name();
        }
      }
      if (curr instanceof StatusException) {
        Status status = ((StatusException) curr).getStatus();
        if (status != null && status.getCode() != null) {
          return status.getCode().name();
        }
      }
      if (curr instanceof ApiException) {
        StatusCode statusCode = ((ApiException) curr).getStatusCode();
        if (statusCode != null && statusCode.getCode() != null) {
          return statusCode.getCode().name();
        }
      }
      Throwable next = curr.getCause();
      if (next == curr) {
        break;
      }
      curr = next;
      depth++;
    }
    return null;
  }

  /**
   * Extracts a positive HTTP response status code as a {@link Long} from the causal chain of {@code
   * t} (inspecting {@link StorageException} and {@link HttpResponseException}), bounded by {@link
   * #MAX_CAUSE_DEPTH}, or returns {@code null} if no positive HTTP status code is found or if an
   * authentication exception appears in the causal chain (so token-endpoint HTTP errors are not
   * treated as GCS responses).
   */
  static @Nullable Long extractHttpStatusCode(@Nullable Throwable t) {
    Long statusCode = null;
    Throwable curr = t;
    int depth = 0;
    while (curr != null && depth < MAX_CAUSE_DEPTH) {
      if (isAuthException(curr)) {
        return null;
      }
      if (statusCode == null) {
        if (curr instanceof StorageException) {
          int code = ((StorageException) curr).getCode();
          if (code > 0) {
            statusCode = (long) code;
          }
        } else if (curr instanceof HttpResponseException) {
          int code = ((HttpResponseException) curr).getStatusCode();
          if (code > 0) {
            statusCode = (long) code;
          }
        }
      }
      Throwable next = curr.getCause();
      if (next == curr) {
        break;
      }
      curr = next;
      depth++;
    }
    return statusCode;
  }

  private static String mapThrowable(@Nullable Throwable t, int depth) {
    if (t == null) {
      return STATUS_OK;
    }
    if (depth >= MAX_CAUSE_DEPTH) {
      return STATUS_UNKNOWN;
    }

    while ((t instanceof ExecutionException || t instanceof CompletionException)
        && t.getCause() != null
        && t.getCause() != t) {
      t = t.getCause();
      depth++;
      if (depth >= MAX_CAUSE_DEPTH) {
        return STATUS_UNKNOWN;
      }
    }

    if (isChecksumMismatch(t)) {
      return STATUS_CHECKSUM_MISMATCH;
    }

    if (t instanceof CancellationException || t instanceof InterruptedException) {
      return STATUS_CANCELLED;
    }

    if (t instanceof StatusRuntimeException) {
      return mapGrpcStatus(((StatusRuntimeException) t).getStatus(), depth + 1);
    }

    if (t instanceof StatusException) {
      return mapGrpcStatus(((StatusException) t).getStatus(), depth + 1);
    }

    if (t instanceof SocketTimeoutException && isConnectTimeout((SocketTimeoutException) t)) {
      return STATUS_CONNECTION_ERROR;
    }

    if (t instanceof WatchdogTimeoutException
        || t instanceof SocketTimeoutException
        || t instanceof TimeoutException) {
      return STATUS_TIMEOUT;
    }

    if (t instanceof InterruptedIOException) {
      return STATUS_CANCELLED;
    }

    if (t instanceof ApiException) {
      String mappedCause = mapSpecificClientCause(t, depth + 1);
      if (mappedCause != null) {
        return mappedCause;
      }
      ApiException apiException = (ApiException) t;
      StatusCode statusCode = apiException.getStatusCode();
      String mapped = mapGaxStatusCode(statusCode != null ? statusCode.getCode() : null);
      if (!STATUS_UNKNOWN.equals(mapped)) {
        return mapped;
      }
    }

    // Auth exceptions that are also HttpResponseExceptions (e.g., TokenResponseException) are token
    // endpoint failures, not GCS responses.
    if (isAuthException(t)) {
      return mapAuthErrorType(t, depth);
    }

    if (t instanceof HttpResponseException) {
      String mappedCause = mapSpecificClientCause(t, depth + 1);
      if (mappedCause != null) {
        return mappedCause;
      }
      return mapHttpResponseCode(((HttpResponseException) t).getStatusCode());
    }

    if (t instanceof StorageException) {
      StorageException se = (StorageException) t;
      String mappedCause = mapKnownCause(se, se.getCause(), depth + 1);
      if (mappedCause != null) {
        return mappedCause;
      }
      if (se.getCode() > 0) {
        return mapHttpResponseCode(se.getCode());
      }
    }

    if (t instanceof UnknownHostException) {
      return STATUS_DNS_FAILURE;
    }

    if (t instanceof SSLException) {
      return STATUS_TLS_FAILURE;
    }

    if (t instanceof IOException) {
      String mappedCause = mapSpecificClientCause(t, depth + 1);
      if (mappedCause != null) {
        return mappedCause;
      }
      return STATUS_CONNECTION_ERROR;
    }

    String causeMapping = mapKnownCause(t, t.getCause(), depth + 1);
    if (causeMapping != null) {
      return causeMapping;
    }

    return STATUS_UNKNOWN;
  }

  private static String mapGaxStatusCode(StatusCode.@Nullable Code code) {
    if (code == null || code == StatusCode.Code.UNKNOWN) {
      return STATUS_UNKNOWN;
    }
    return code.name();
  }

  private static @Nullable String mapSpecificClientCause(Throwable t, int depth) {
    if (depth >= MAX_CAUSE_DEPTH) {
      return null;
    }
    Throwable cause = t.getCause();
    if (cause != null && cause != t && hasSpecificClientCause(cause, depth)) {
      return mapKnownCause(t, cause, depth);
    }
    return null;
  }

  private static @Nullable String mapKnownCause(
      @Nullable Throwable parent, @Nullable Throwable cause, int depth) {
    if (depth >= MAX_CAUSE_DEPTH) {
      return null;
    }
    if (cause != null && cause != parent) {
      String mappedCause = mapThrowable(cause, depth);
      if (!STATUS_UNKNOWN.equals(mappedCause)) {
        return mappedCause;
      }
    }
    return null;
  }

  private static boolean hasSpecificClientCause(@Nullable Throwable t, int depth) {
    Throwable current = t;
    int currentDepth = depth;
    while (current != null && currentDepth < MAX_CAUSE_DEPTH) {
      if (current instanceof WatchdogTimeoutException
          || current instanceof TimeoutException
          || current instanceof CancellationException
          || current instanceof InterruptedException
          || isChecksumMismatch(current)
          || isAuthException(current)
          || (current instanceof IOException && !(current instanceof HttpResponseException))
          || (current instanceof StatusRuntimeException
              && isCredentialMetadataStatus(((StatusRuntimeException) current).getStatus()))
          || (current instanceof StatusException
              && isCredentialMetadataStatus(((StatusException) current).getStatus()))) {
        return true;
      }
      Throwable next = current.getCause();
      if (next == current) {
        break;
      }
      current = next;
      currentDepth++;
    }
    return false;
  }

  private static boolean isChecksumMismatch(Throwable t) {
    if (t instanceof Hasher.ChecksumMismatchException
        || t instanceof Hasher.UncheckedChecksumMismatchException) {
      return true;
    }
    String message = t.getMessage();
    if (message != null) {
      String lower = Ascii.toLowerCase(message);
      if (lower.contains("mismatch checksum") || lower.contains("checksum mismatch")) {
        return true;
      }
    }
    return isServerChecksumError(t);
  }

  private static boolean isServerChecksumError(Throwable t) {
    if (t instanceof StatusRuntimeException) {
      return isServerChecksumGrpcStatus(((StatusRuntimeException) t).getStatus());
    }
    if (t instanceof StatusException) {
      return isServerChecksumGrpcStatus(((StatusException) t).getStatus());
    }
    if (t instanceof ApiException) {
      StatusCode statusCode = ((ApiException) t).getStatusCode();
      StatusCode.Code code = statusCode != null ? statusCode.getCode() : null;
      return (code == StatusCode.Code.INVALID_ARGUMENT || code == StatusCode.Code.DATA_LOSS)
          && hasServerChecksumMismatchMessage(t.getMessage());
    }
    if (t instanceof HttpResponseException) {
      return ((HttpResponseException) t).getStatusCode() == 400
          && hasServerChecksumMismatchMessage(t.getMessage());
    }
    if (t instanceof StorageException) {
      StorageException se = (StorageException) t;
      Throwable cause = se.getCause();
      if (cause instanceof ApiException
          || cause instanceof StatusRuntimeException
          || cause instanceof StatusException) {
        return isServerChecksumError(cause);
      }
      return se.getCode() == 400 && hasServerChecksumMismatchMessage(se.getMessage());
    }
    return false;
  }

  private static boolean isServerChecksumGrpcStatus(@Nullable Status status) {
    if (status == null) {
      return false;
    }
    Status.Code code = status.getCode();
    return (code == Status.Code.INVALID_ARGUMENT || code == Status.Code.DATA_LOSS)
        && hasServerChecksumMismatchMessage(status.getDescription());
  }

  private static boolean hasServerChecksumMismatchMessage(@Nullable String message) {
    if (message == null) {
      return false;
    }
    String lower = Ascii.toLowerCase(message);
    return (lower.contains("crc32c") || lower.contains("md5")) && lower.contains("match");
  }

  private static boolean isAuthException(Throwable t) {
    for (Class<?> cls = t.getClass();
        cls != null && cls != Throwable.class;
        cls = cls.getSuperclass()) {
      String className = cls.getName();
      String simpleName = cls.getSimpleName();
      if (className.startsWith("com.google.auth.")
          || className.startsWith("com.google.api.client.auth.")
          || className.contains("GoogleAuthException")
          || simpleName.equals("OAuth2Exception")
          || simpleName.equals("AuthenticationException")) {
        return true;
      }
    }
    return false;
  }

  private static boolean isCredentialMetadataStatus(@Nullable Status status) {
    return status != null
        && (status.getCode() == Status.Code.UNAUTHENTICATED
            || status.getCode() == Status.Code.UNAVAILABLE)
        && CREDENTIAL_METADATA_DESCRIPTIONS.contains(status.getDescription());
  }

  private static boolean isConnectTimeout(SocketTimeoutException e) {
    String message = e.getMessage();
    return message != null && Ascii.toLowerCase(message).contains("connect timed out");
  }

  private StorageErrorTypeMapper() {}
}

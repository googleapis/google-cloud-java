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

import static com.google.common.truth.Truth.assertThat;
import static com.google.common.truth.Truth.assertWithMessage;

import com.google.api.client.googleapis.json.GoogleJsonError;
import com.google.api.client.googleapis.json.GoogleJsonResponseException;
import com.google.api.client.http.HttpHeaders;
import com.google.api.client.http.HttpResponseException;
import com.google.api.gax.grpc.GrpcStatusCode;
import com.google.api.gax.rpc.ApiException;
import com.google.api.gax.rpc.DeadlineExceededException;
import com.google.api.gax.rpc.StatusCode;
import com.google.api.gax.rpc.WatchdogTimeoutException;
import com.google.auth.ServiceAccountSigner.SigningException;
import com.google.common.collect.ImmutableList;
import io.grpc.Status;
import io.grpc.StatusException;
import io.grpc.StatusRuntimeException;
import java.io.EOFException;
import java.io.IOException;
import java.io.InterruptedIOException;
import java.lang.reflect.Constructor;
import java.net.ConnectException;
import java.net.SocketException;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;
import java.util.concurrent.CancellationException;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeoutException;
import javax.net.ssl.SSLException;
import javax.net.ssl.SSLHandshakeException;
import org.junit.Test;

public final class StorageErrorTypeMapperTest {

  private static final Crc32cValue<?> EXPECTED_CRC32C = Crc32cValue.of(12345, 100);
  private static final Crc32cValue.Crc32cLengthKnown ACTUAL_CRC32C = Crc32cValue.of(54321, 100);

  @Test
  public void mapGrpcStatus_allStatusesMappedCorrectly() {
    assertThat(StorageErrorTypeMapper.mapGrpcStatus(Status.OK)).isEqualTo("OK");
    assertThat(StorageErrorTypeMapper.mapGrpcStatus(Status.CANCELLED)).isEqualTo("CANCELLED");
    assertThat(StorageErrorTypeMapper.mapGrpcStatus(Status.UNKNOWN)).isEqualTo("UNKNOWN");
    assertThat(StorageErrorTypeMapper.mapGrpcStatus(Status.INVALID_ARGUMENT))
        .isEqualTo("INVALID_ARGUMENT");
    assertThat(StorageErrorTypeMapper.mapGrpcStatus(Status.DEADLINE_EXCEEDED))
        .isEqualTo("DEADLINE_EXCEEDED");
    assertThat(StorageErrorTypeMapper.mapGrpcStatus(Status.NOT_FOUND)).isEqualTo("NOT_FOUND");
    assertThat(StorageErrorTypeMapper.mapGrpcStatus(Status.ALREADY_EXISTS))
        .isEqualTo("ALREADY_EXISTS");
    assertThat(StorageErrorTypeMapper.mapGrpcStatus(Status.PERMISSION_DENIED))
        .isEqualTo("PERMISSION_DENIED");
    assertThat(StorageErrorTypeMapper.mapGrpcStatus(Status.RESOURCE_EXHAUSTED))
        .isEqualTo("RESOURCE_EXHAUSTED");
    assertThat(StorageErrorTypeMapper.mapGrpcStatus(Status.FAILED_PRECONDITION))
        .isEqualTo("FAILED_PRECONDITION");
    assertThat(StorageErrorTypeMapper.mapGrpcStatus(Status.ABORTED)).isEqualTo("ABORTED");
    assertThat(StorageErrorTypeMapper.mapGrpcStatus(Status.OUT_OF_RANGE)).isEqualTo("OUT_OF_RANGE");
    assertThat(StorageErrorTypeMapper.mapGrpcStatus(Status.UNIMPLEMENTED))
        .isEqualTo("UNIMPLEMENTED");
    assertThat(StorageErrorTypeMapper.mapGrpcStatus(Status.INTERNAL)).isEqualTo("INTERNAL");
    assertThat(StorageErrorTypeMapper.mapGrpcStatus(Status.UNAVAILABLE)).isEqualTo("UNAVAILABLE");
    assertThat(StorageErrorTypeMapper.mapGrpcStatus(Status.DATA_LOSS)).isEqualTo("DATA_LOSS");
    assertThat(StorageErrorTypeMapper.mapGrpcStatus(Status.UNAUTHENTICATED))
        .isEqualTo("UNAUTHENTICATED");
    assertThat(StorageErrorTypeMapper.mapGrpcStatus(null)).isEqualTo("UNKNOWN");
  }

  @Test
  public void mapGrpcStatus_withCausesAndServerChecksumDescriptions() {
    assertThat(
            StorageErrorTypeMapper.mapGrpcStatus(
                Status.UNAVAILABLE.withCause(new UnknownHostException("storage.googleapis.com"))))
        .isEqualTo("DNS_FAILURE");
    assertThat(
            StorageErrorTypeMapper.mapGrpcStatus(
                Status.UNAVAILABLE.withCause(new SSLHandshakeException("TLS failed"))))
        .isEqualTo("TLS_FAILURE");
    assertThat(
            StorageErrorTypeMapper.mapGrpcStatus(
                Status.UNAVAILABLE.withCause(new ConnectException("Connection refused"))))
        .isEqualTo("CONNECTION_ERROR");
    assertThat(
            StorageErrorTypeMapper.mapGrpcStatus(
                Status.DEADLINE_EXCEEDED.withCause(new SocketTimeoutException("Read timed out"))))
        .isEqualTo("TIMEOUT");
    assertThat(
            StorageErrorTypeMapper.mapGrpcStatus(
                Status.UNAUTHENTICATED.withCause(new GoogleAuthException("Token refresh failed"))))
        .isEqualTo("AUTHENTICATION_ERROR");

    assertThat(
            StorageErrorTypeMapper.mapGrpcStatus(
                Status.INVALID_ARGUMENT.withDescription(
                    "Object crc32c mismatch: expected 123, got 456")))
        .isEqualTo("CHECKSUM_MISMATCH");
    assertThat(
            StorageErrorTypeMapper.mapGrpcStatus(
                Status.DATA_LOSS.withDescription("Uploaded md5 does not match expected value")))
        .isEqualTo("CHECKSUM_MISMATCH");
    assertThat(
            StorageErrorTypeMapper.mapGrpcStatus(
                Status.INVALID_ARGUMENT.withDescription("Invalid crc32c header format")))
        .isEqualTo("INVALID_ARGUMENT");
    assertThat(
            StorageErrorTypeMapper.mapGrpcStatus(
                Status.NOT_FOUND.withDescription(
                    "Provided CRC32C \"abc=\" doesn't match calculated CRC32C \"def=\"")))
        .isEqualTo("NOT_FOUND");
  }

  @Test
  public void mapHttpResponseCode_standardCodesMappedCorrectly() {
    assertThat(StorageErrorTypeMapper.mapHttpResponseCode(200)).isEqualTo("OK");
    assertThat(StorageErrorTypeMapper.mapHttpResponseCode(201)).isEqualTo("OK");
    assertThat(StorageErrorTypeMapper.mapHttpResponseCode(204)).isEqualTo("OK");
    assertThat(StorageErrorTypeMapper.mapHttpResponseCode(299)).isEqualTo("OK");

    assertThat(StorageErrorTypeMapper.mapHttpResponseCode(400)).isEqualTo("INVALID_ARGUMENT");
    assertThat(StorageErrorTypeMapper.mapHttpResponseCode(401)).isEqualTo("UNAUTHENTICATED");
    assertThat(StorageErrorTypeMapper.mapHttpResponseCode(403)).isEqualTo("PERMISSION_DENIED");
    assertThat(StorageErrorTypeMapper.mapHttpResponseCode(404)).isEqualTo("NOT_FOUND");
    assertThat(StorageErrorTypeMapper.mapHttpResponseCode(408)).isEqualTo("DEADLINE_EXCEEDED");
    assertThat(StorageErrorTypeMapper.mapHttpResponseCode(409)).isEqualTo("ABORTED");
    assertThat(StorageErrorTypeMapper.mapHttpResponseCode(412)).isEqualTo("FAILED_PRECONDITION");
    assertThat(StorageErrorTypeMapper.mapHttpResponseCode(416)).isEqualTo("OUT_OF_RANGE");
    assertThat(StorageErrorTypeMapper.mapHttpResponseCode(429)).isEqualTo("RESOURCE_EXHAUSTED");
    assertThat(StorageErrorTypeMapper.mapHttpResponseCode(499)).isEqualTo("CANCELLED");

    assertThat(StorageErrorTypeMapper.mapHttpResponseCode(500)).isEqualTo("INTERNAL");
    assertThat(StorageErrorTypeMapper.mapHttpResponseCode(501)).isEqualTo("UNIMPLEMENTED");
    assertThat(StorageErrorTypeMapper.mapHttpResponseCode(502)).isEqualTo("UNAVAILABLE");
    assertThat(StorageErrorTypeMapper.mapHttpResponseCode(503)).isEqualTo("UNAVAILABLE");
    assertThat(StorageErrorTypeMapper.mapHttpResponseCode(504)).isEqualTo("DEADLINE_EXCEEDED");
    assertThat(StorageErrorTypeMapper.mapHttpResponseCode(505)).isEqualTo("UNKNOWN");

    assertThat(StorageErrorTypeMapper.mapHttpResponseCode(418)).isEqualTo("UNKNOWN");
    assertThat(StorageErrorTypeMapper.mapHttpResponseCode(0)).isEqualTo("UNKNOWN");
    assertThat(StorageErrorTypeMapper.mapHttpResponseCode(-1)).isEqualTo("UNKNOWN");
  }

  @Test
  public void mapThrowable_nullReturnsOk() {
    assertThat(StorageErrorTypeMapper.mapThrowable(null)).isEqualTo("OK");
  }

  @Test
  public void mapThrowable_grpcExceptions() {
    StatusRuntimeException sre = new StatusRuntimeException(Status.DEADLINE_EXCEEDED);
    assertThat(StorageErrorTypeMapper.mapThrowable(sre)).isEqualTo("DEADLINE_EXCEEDED");

    StatusException se = new StatusException(Status.PERMISSION_DENIED);
    assertThat(StorageErrorTypeMapper.mapThrowable(se)).isEqualTo("PERMISSION_DENIED");

    ApiException apiEx =
        new ApiException(
            new StatusRuntimeException(Status.NOT_FOUND),
            GrpcStatusCode.of(Status.Code.NOT_FOUND),
            /* retryable= */ false);
    assertThat(StorageErrorTypeMapper.mapThrowable(apiEx)).isEqualTo("NOT_FOUND");
  }

  @Test
  public void mapThrowable_apiExceptionWithNullStatusCode() {
    ApiException apiExNullStatusCode =
        new ApiException(
            "Null status code",
            /* cause= */ null,
            GrpcStatusCode.of(Status.Code.UNKNOWN),
            /* retryable= */ false) {
          @Override
          public StatusCode getStatusCode() {
            return null;
          }
        };
    assertThat(StorageErrorTypeMapper.mapThrowable(apiExNullStatusCode)).isEqualTo("UNKNOWN");

    ApiException apiExNullStatusCodeWithTimeoutCause =
        new ApiException(
            "Null status code with timeout",
            new SocketTimeoutException("Read timed out"),
            GrpcStatusCode.of(Status.Code.UNKNOWN),
            /* retryable= */ false) {
          @Override
          public StatusCode getStatusCode() {
            return null;
          }
        };
    assertThat(StorageErrorTypeMapper.mapThrowable(apiExNullStatusCodeWithTimeoutCause))
        .isEqualTo("TIMEOUT");
  }

  @Test
  public void mapThrowable_gaxTimeoutAndDeadlineExceededExceptions() throws Exception {
    DeadlineExceededException dee =
        new DeadlineExceededException(
            new StatusRuntimeException(Status.DEADLINE_EXCEEDED),
            GrpcStatusCode.of(Status.Code.DEADLINE_EXCEEDED),
            /* retryable= */ false);
    assertThat(StorageErrorTypeMapper.mapThrowable(dee)).isEqualTo("DEADLINE_EXCEEDED");

    DeadlineExceededException deeWithSocketTimeout =
        new DeadlineExceededException(
            new SocketTimeoutException("Read timed out"),
            GrpcStatusCode.of(Status.Code.DEADLINE_EXCEEDED),
            /* retryable= */ false);
    assertThat(StorageErrorTypeMapper.mapThrowable(deeWithSocketTimeout)).isEqualTo("TIMEOUT");

    WatchdogTimeoutException wte = createWatchdogTimeoutException();
    assertThat(StorageErrorTypeMapper.mapThrowable(wte)).isEqualTo("TIMEOUT");
  }

  @Test
  public void mapThrowable_httpExceptions() {
    HttpResponseException hre =
        new HttpResponseException.Builder(503, "Service Unavailable", new HttpHeaders()).build();
    assertThat(StorageErrorTypeMapper.mapThrowable(hre)).isEqualTo("UNAVAILABLE");

    GoogleJsonError error = new GoogleJsonError();
    error.setCode(404);
    error.setMessage("Not Found");
    GoogleJsonResponseException gjre =
        new GoogleJsonResponseException(
            new HttpResponseException.Builder(404, "Not Found", new HttpHeaders()), error);
    assertThat(StorageErrorTypeMapper.mapThrowable(gjre)).isEqualTo("NOT_FOUND");

    StorageException se404 = new StorageException(404, "Not found");
    assertThat(StorageErrorTypeMapper.mapThrowable(se404)).isEqualTo("NOT_FOUND");

    StorageException se401 = new StorageException(401, "Unauthorized");
    assertThat(StorageErrorTypeMapper.mapThrowable(se401)).isEqualTo("UNAUTHENTICATED");
  }

  @Test
  public void mapThrowable_httpResponseExceptionWithSpecificClientCause() {
    HttpResponseException hreWithTimeout =
        new HttpResponseException.Builder(500, "Server Error", new HttpHeaders()).build();
    hreWithTimeout.initCause(new SocketTimeoutException("Read timed out"));
    assertThat(StorageErrorTypeMapper.mapThrowable(hreWithTimeout)).isEqualTo("TIMEOUT");

    HttpResponseException hre400WithTimeout =
        new HttpResponseException.Builder(400, "Bad Request", new HttpHeaders()).build();
    hre400WithTimeout.initCause(new SocketTimeoutException("Read timed out"));
    GoogleAuthException authWrappingHttpWrappingTimeout =
        new GoogleAuthException("Token refresh failed", hre400WithTimeout);
    assertThat(StorageErrorTypeMapper.mapThrowable(authWrappingHttpWrappingTimeout))
        .isEqualTo("TIMEOUT");
  }

  @Test
  public void mapThrowable_networkAndTlsExceptions() {
    assertThat(StorageErrorTypeMapper.mapThrowable(new SocketTimeoutException("Read timed out")))
        .isEqualTo("TIMEOUT");
    assertThat(StorageErrorTypeMapper.mapThrowable(new SocketTimeoutException()))
        .isEqualTo("TIMEOUT");
    assertThat(StorageErrorTypeMapper.mapThrowable(new InterruptedIOException()))
        .isEqualTo("CANCELLED");
    assertThat(StorageErrorTypeMapper.mapThrowable(new TimeoutException("Operation timed out")))
        .isEqualTo("TIMEOUT");
    assertThat(
            StorageErrorTypeMapper.mapThrowable(new UnknownHostException("storage.googleapis.com")))
        .isEqualTo("DNS_FAILURE");
    assertThat(StorageErrorTypeMapper.mapThrowable(new ConnectException("Connection refused")))
        .isEqualTo("CONNECTION_ERROR");
    assertThat(StorageErrorTypeMapper.mapThrowable(new SocketException("Connection reset")))
        .isEqualTo("CONNECTION_ERROR");
    assertThat(StorageErrorTypeMapper.mapThrowable(new SocketException("Broken pipe")))
        .isEqualTo("CONNECTION_ERROR");
    assertThat(StorageErrorTypeMapper.mapThrowable(new EOFException("Unexpected EOF")))
        .isEqualTo("CONNECTION_ERROR");
    assertThat(StorageErrorTypeMapper.mapThrowable(new SSLHandshakeException("Handshake failed")))
        .isEqualTo("TLS_FAILURE");
    assertThat(StorageErrorTypeMapper.mapThrowable(new SSLException("SSL error")))
        .isEqualTo("TLS_FAILURE");
    assertThat(StorageErrorTypeMapper.mapThrowable(new IOException("Broken pipe")))
        .isEqualTo("CONNECTION_ERROR");
    assertThat(StorageErrorTypeMapper.mapThrowable(new CancellationException("Cancelled")))
        .isEqualTo("CANCELLED");
  }

  @Test
  public void mapThrowable_socketConnectTimeoutMapsToConnectionError() {
    assertThat(StorageErrorTypeMapper.mapThrowable(new SocketTimeoutException("connect timed out")))
        .isEqualTo("CONNECTION_ERROR");
    assertThat(StorageErrorTypeMapper.mapThrowable(new SocketTimeoutException("Connect timed out")))
        .isEqualTo("CONNECTION_ERROR");
    assertThat(
            StorageErrorTypeMapper.mapThrowable(
                new StorageException(
                    0, "Connect timeout", new SocketTimeoutException("connect timed out"))))
        .isEqualTo("CONNECTION_ERROR");
  }

  @Test
  public void mapThrowable_authExceptions() {
    Throwable signingEx = new SigningException("Signing error", new RuntimeException());
    assertThat(StorageErrorTypeMapper.mapThrowable(signingEx)).isEqualTo("AUTHENTICATION_ERROR");

    assertThat(StorageErrorTypeMapper.mapThrowable(new GoogleAuthException("Auth failed")))
        .isEqualTo("AUTHENTICATION_ERROR");
    assertThat(StorageErrorTypeMapper.mapThrowable(new OAuth2Exception("Token invalid")))
        .isEqualTo("AUTHENTICATION_ERROR");
    assertThat(StorageErrorTypeMapper.mapThrowable(new AuthenticationException("Auth failed")))
        .isEqualTo("AUTHENTICATION_ERROR");
    assertThat(StorageErrorTypeMapper.mapThrowable(new AuthorNotFoundException("Not found")))
        .isEqualTo("UNKNOWN");
  }

  @Test
  public void mapThrowable_anonymousAndSubclassAuthExceptions() {
    Throwable anonymousOAuth2 = new OAuth2Exception("Anonymous token invalid") {};
    assertThat(StorageErrorTypeMapper.mapThrowable(anonymousOAuth2))
        .isEqualTo("AUTHENTICATION_ERROR");

    Throwable anonymousAuth = new AuthenticationException("Anonymous auth failed") {};
    assertThat(StorageErrorTypeMapper.mapThrowable(anonymousAuth))
        .isEqualTo("AUTHENTICATION_ERROR");

    Throwable customSubclass = new CustomTokenException("Subclass of GoogleAuthException");
    assertThat(StorageErrorTypeMapper.mapThrowable(customSubclass))
        .isEqualTo("AUTHENTICATION_ERROR");
  }

  @Test
  public void mapThrowable_checksumMismatchExceptions() {
    Hasher.ChecksumMismatchException cme =
        new Hasher.ChecksumMismatchException(EXPECTED_CRC32C, ACTUAL_CRC32C);
    assertThat(StorageErrorTypeMapper.mapThrowable(cme)).isEqualTo("CHECKSUM_MISMATCH");

    Hasher.UncheckedChecksumMismatchException ucme =
        new Hasher.UncheckedChecksumMismatchException(EXPECTED_CRC32C, ACTUAL_CRC32C);
    assertThat(StorageErrorTypeMapper.mapThrowable(ucme)).isEqualTo("CHECKSUM_MISMATCH");

    IOException messageMismatch = new IOException("Checksum mismatch for downloaded object");
    assertThat(StorageErrorTypeMapper.mapThrowable(messageMismatch)).isEqualTo("CHECKSUM_MISMATCH");
  }

  @Test
  public void mapThrowable_serverChecksumMismatchMessages() {
    StorageException seHttp400Crc32c =
        new StorageException(
            400, "Provided CRC32C \"abc=\" doesn't match calculated CRC32C \"def=\"");
    assertThat(StorageErrorTypeMapper.mapThrowable(seHttp400Crc32c)).isEqualTo("CHECKSUM_MISMATCH");

    HttpResponseException hreHttp400Md5 =
        new HttpResponseException.Builder(400, "Bad Request", new HttpHeaders())
            .setMessage("Provided MD5 hash \"abc=\" doesn't match calculated MD5 hash \"def=\"")
            .build();
    assertThat(StorageErrorTypeMapper.mapThrowable(hreHttp400Md5)).isEqualTo("CHECKSUM_MISMATCH");

    StatusRuntimeException sreInvalidArgCrc32c =
        new StatusRuntimeException(
            Status.INVALID_ARGUMENT.withDescription(
                "Object crc32c mismatch: expected 123, got 456"));
    assertThat(StorageErrorTypeMapper.mapThrowable(sreInvalidArgCrc32c))
        .isEqualTo("CHECKSUM_MISMATCH");

    StatusRuntimeException sreDataLossMd5 =
        new StatusRuntimeException(
            Status.DATA_LOSS.withDescription("Uploaded md5 does not match expected value"));
    assertThat(StorageErrorTypeMapper.mapThrowable(sreDataLossMd5)).isEqualTo("CHECKSUM_MISMATCH");

    ApiException apiExCrc32c =
        new ApiException(
            sreInvalidArgCrc32c,
            GrpcStatusCode.of(Status.Code.INVALID_ARGUMENT),
            /* retryable= */ false);
    assertThat(StorageErrorTypeMapper.mapThrowable(apiExCrc32c)).isEqualTo("CHECKSUM_MISMATCH");

    StorageException seHttp400UnrelatedCrc32c =
        new StorageException(400, "Invalid crc32c header format");
    assertThat(StorageErrorTypeMapper.mapThrowable(seHttp400UnrelatedCrc32c))
        .isEqualTo("INVALID_ARGUMENT");

    StorageException seHttp404WithCrc32cMatchWords =
        new StorageException(
            404, "Object with crc32c that doesn't match expected pattern was not found");
    assertThat(StorageErrorTypeMapper.mapThrowable(seHttp404WithCrc32cMatchWords))
        .isEqualTo("NOT_FOUND");

    HttpResponseException hreHttp404WithMd5MatchWords =
        new HttpResponseException.Builder(404, "Not Found", new HttpHeaders())
            .setMessage("Object with md5 match metadata not found")
            .build();
    assertThat(StorageErrorTypeMapper.mapThrowable(hreHttp404WithMd5MatchWords))
        .isEqualTo("NOT_FOUND");

    StorageException seHttp412WithCrc32cMatchWords =
        new StorageException(412, "Precondition failed: crc32c match condition not met");
    assertThat(StorageErrorTypeMapper.mapThrowable(seHttp412WithCrc32cMatchWords))
        .isEqualTo("FAILED_PRECONDITION");

    StatusRuntimeException sreNotFoundWithCrc32cMatchWords =
        new StatusRuntimeException(
            Status.NOT_FOUND.withDescription("Object crc32c mismatch not found"));
    assertThat(StorageErrorTypeMapper.mapThrowable(sreNotFoundWithCrc32cMatchWords))
        .isEqualTo("NOT_FOUND");
  }

  @Test
  public void mapThrowable_unwrapsWrapperExceptions() {
    SocketTimeoutException root = new SocketTimeoutException("timeout");
    ExecutionException ee = new ExecutionException(root);
    assertThat(StorageErrorTypeMapper.mapThrowable(ee)).isEqualTo("TIMEOUT");

    CompletionException ce = new CompletionException(new UnknownHostException("host"));
    assertThat(StorageErrorTypeMapper.mapThrowable(ce)).isEqualTo("DNS_FAILURE");

    StorageException seWithCause = new StorageException(0, "Wrapped IO", root);
    assertThat(StorageErrorTypeMapper.mapThrowable(seWithCause)).isEqualTo("TIMEOUT");
  }

  @Test
  public void mapThrowable_storageExceptionWithSpecificClientCauseUnwrapped() throws Exception {
    WatchdogTimeoutException wte = createWatchdogTimeoutException();
    StorageException se500WithTimeout = new StorageException(500, "Internal error", wte);
    assertThat(StorageErrorTypeMapper.mapThrowable(se500WithTimeout)).isEqualTo("TIMEOUT");

    Hasher.ChecksumMismatchException cme =
        new Hasher.ChecksumMismatchException(EXPECTED_CRC32C, ACTUAL_CRC32C);
    StorageException se400WithChecksum = new StorageException(400, "Bad Request", cme);
    assertThat(StorageErrorTypeMapper.mapThrowable(se400WithChecksum))
        .isEqualTo("CHECKSUM_MISMATCH");

    SSLHandshakeException tlsEx = new SSLHandshakeException("Handshake failed");
    StorageException se500WithTls = new StorageException(500, "Internal error", tlsEx);
    assertThat(StorageErrorTypeMapper.mapThrowable(se500WithTls)).isEqualTo("TLS_FAILURE");

    SocketTimeoutException ste = new SocketTimeoutException("Read timed out");
    StorageException se504WithSocketTimeout = new StorageException(504, "Gateway timeout", ste);
    assertThat(StorageErrorTypeMapper.mapThrowable(se504WithSocketTimeout)).isEqualTo("TIMEOUT");
  }

  @Test
  public void mapThrowable_storageExceptionWrappingApiExceptions() {
    ApiException apiExAborted =
        new ApiException(
            new StatusRuntimeException(Status.ABORTED),
            GrpcStatusCode.of(Status.Code.ABORTED),
            /* retryable= */ false);
    StorageException seAborted = new StorageException(409, "Aborted", apiExAborted);
    assertThat(StorageErrorTypeMapper.mapThrowable(seAborted)).isEqualTo("ABORTED");

    ApiException apiExPrecondition =
        new ApiException(
            new StatusRuntimeException(Status.FAILED_PRECONDITION),
            GrpcStatusCode.of(Status.Code.FAILED_PRECONDITION),
            /* retryable= */ false);
    StorageException sePrecondition =
        new StorageException(400, "Failed Precondition", apiExPrecondition);
    assertThat(StorageErrorTypeMapper.mapThrowable(sePrecondition))
        .isEqualTo("FAILED_PRECONDITION");

    ApiException apiExOutOfRange =
        new ApiException(
            new StatusRuntimeException(Status.OUT_OF_RANGE),
            GrpcStatusCode.of(Status.Code.OUT_OF_RANGE),
            /* retryable= */ false);
    StorageException seOutOfRange = new StorageException(400, "Out of Range", apiExOutOfRange);
    assertThat(StorageErrorTypeMapper.mapThrowable(seOutOfRange)).isEqualTo("OUT_OF_RANGE");

    ApiException apiExUnauthenticated =
        new ApiException(
            new StatusRuntimeException(Status.UNAUTHENTICATED),
            GrpcStatusCode.of(Status.Code.UNAUTHENTICATED),
            /* retryable= */ false);
    StorageException seUnauthenticated =
        new StorageException(401, "Unauthenticated", apiExUnauthenticated);
    assertThat(StorageErrorTypeMapper.mapThrowable(seUnauthenticated)).isEqualTo("UNAUTHENTICATED");
  }

  @Test
  public void mapThrowable_storageExceptionCoalescedFromApiExceptions() {
    ApiException apiExAborted =
        new ApiException(
            new StatusRuntimeException(Status.ABORTED),
            GrpcStatusCode.of(Status.Code.ABORTED),
            /* retryable= */ false);
    ApiException apiExPrecondition =
        new ApiException(
            new StatusRuntimeException(Status.FAILED_PRECONDITION),
            GrpcStatusCode.of(Status.Code.FAILED_PRECONDITION),
            /* retryable= */ false);
    ApiException apiExOutOfRange =
        new ApiException(
            new StatusRuntimeException(Status.OUT_OF_RANGE),
            GrpcStatusCode.of(Status.Code.OUT_OF_RANGE),
            /* retryable= */ false);

    assertThat(StorageErrorTypeMapper.mapThrowable(StorageException.coalesce(apiExAborted)))
        .isEqualTo("ABORTED");
    assertThat(StorageErrorTypeMapper.mapThrowable(StorageException.coalesce(apiExPrecondition)))
        .isEqualTo("FAILED_PRECONDITION");
    assertThat(StorageErrorTypeMapper.mapThrowable(StorageException.coalesce(apiExOutOfRange)))
        .isEqualTo("OUT_OF_RANGE");
  }

  @Test
  public void mapThrowable_storageExceptionWrappingDirectGrpcStatusExceptions() {
    StorageException seFromStatusRuntime =
        new StorageException(
            500, "gRPC Status Runtime", new StatusRuntimeException(Status.ABORTED));
    assertThat(StorageErrorTypeMapper.mapThrowable(seFromStatusRuntime)).isEqualTo("ABORTED");

    StorageException seFromStatus =
        new StorageException(500, "gRPC Status", new StatusException(Status.FAILED_PRECONDITION));
    assertThat(StorageErrorTypeMapper.mapThrowable(seFromStatus)).isEqualTo("FAILED_PRECONDITION");
  }

  @Test
  public void mapThrowable_storageExceptionWrappingConnectionErrors() {
    StorageException seFromSocketReset =
        new StorageException(0, "Socket Reset", new SocketException("Connection reset"));
    assertThat(StorageErrorTypeMapper.mapThrowable(seFromSocketReset))
        .isEqualTo("CONNECTION_ERROR");

    StorageException seFromEof =
        new StorageException(0, "Unexpected EOF", new EOFException("Unexpected end of stream"));
    assertThat(StorageErrorTypeMapper.mapThrowable(seFromEof)).isEqualTo("CONNECTION_ERROR");

    StorageException seFromIo =
        new StorageException(503, "Service Unavailable", new IOException("Broken pipe"));
    assertThat(StorageErrorTypeMapper.mapThrowable(seFromIo)).isEqualTo("CONNECTION_ERROR");
  }

  @Test
  public void mapThrowable_authExceptionWrappingNetworkCauses_mapsToAuthenticationError() {
    for (Throwable networkCause :
        ImmutableList.of(
            new SocketTimeoutException("connect timed out"),
            new UnknownHostException("oauth2.googleapis.com"),
            new ConnectException("Connection refused"),
            new EOFException("Unexpected EOF"),
            new SSLHandshakeException("TLS handshake failed"))) {
      assertWithMessage(networkCause.toString())
          .that(
              StorageErrorTypeMapper.mapThrowable(
                  new GoogleAuthException("Token refresh failed", networkCause)))
          .isEqualTo("AUTHENTICATION_ERROR");
    }
    assertThat(
            StorageErrorTypeMapper.mapThrowable(
                new IOException(
                    "wrapped",
                    new GoogleAuthException("Token refresh failed", new ConnectException("r")))))
        .isEqualTo("AUTHENTICATION_ERROR");
    assertThat(
            StorageErrorTypeMapper.mapThrowable(
                new GoogleAuthException("Auth cancelled", new InterruptedIOException("c"))))
        .isEqualTo("CANCELLED");
  }

  @Test
  public void mapThrowable_authHttpResponseException_mapsToAuthenticationError() {
    assertThat(StorageErrorTypeMapper.mapThrowable(new TokenEndpointGoogleAuthException()))
        .isEqualTo("AUTHENTICATION_ERROR");
  }

  @Test
  public void mapGrpcStatus_credentialMetadataFailures_mapThroughAuthErrorType() {
    Status obtainFailed =
        Status.UNAVAILABLE.withDescription("Credentials failed to obtain metadata");
    Status computeFailed =
        Status.UNAUTHENTICATED.withDescription("Failed computing credential metadata");
    assertThat(
            StorageErrorTypeMapper.mapGrpcStatus(
                obtainFailed.withCause(new ConnectException("Connection refused"))))
        .isEqualTo("AUTHENTICATION_ERROR");
    assertThat(StorageErrorTypeMapper.mapGrpcStatus(computeFailed))
        .isEqualTo("AUTHENTICATION_ERROR");
    assertThat(
            StorageErrorTypeMapper.mapGrpcStatus(
                obtainFailed.withCause(new SocketTimeoutException("Read timed out"))))
        .isEqualTo("TIMEOUT");
    assertThat(
            StorageErrorTypeMapper.mapGrpcStatus(
                obtainFailed.withCause(new InterruptedIOException("cancelled"))))
        .isEqualTo("CANCELLED");
    assertThat(
            StorageErrorTypeMapper.mapThrowable(
                new ApiException(
                    new StatusRuntimeException(computeFailed),
                    GrpcStatusCode.of(Status.Code.UNAUTHENTICATED),
                    /* retryable= */ false)))
        .isEqualTo("AUTHENTICATION_ERROR");
    assertThat(
            StorageErrorTypeMapper.mapThrowable(
                new ApiException(
                    new StatusException(
                        Status.UNAUTHENTICATED.withDescription(
                            "Failed to convert credential metadata")),
                    GrpcStatusCode.of(Status.Code.UNAUTHENTICATED),
                    /* retryable= */ false)))
        .isEqualTo("AUTHENTICATION_ERROR");
    // Server-side UNAUTHENTICATED and channel security mismatches are not refresh failures.
    assertThat(
            StorageErrorTypeMapper.mapGrpcStatus(
                Status.UNAUTHENTICATED.withDescription("Request had invalid credentials")))
        .isEqualTo("UNAUTHENTICATED");
    assertThat(
            StorageErrorTypeMapper.mapGrpcStatus(
                Status.UNAUTHENTICATED.withDescription(
                    "Credentials require channel with PRIVACY_AND_INTEGRITY security level. "
                        + "Observed security level: NONE")))
        .isEqualTo("UNAUTHENTICATED");
  }

  @Test
  public void mapThrowable_authExceptionWrappingNestedTimeoutCause() {
    GoogleAuthException nestedAuthTimeout =
        new GoogleAuthException(
            "Nested timeout", new IOException("IO failed", new SocketTimeoutException("timeout")));
    assertThat(StorageErrorTypeMapper.mapThrowable(nestedAuthTimeout)).isEqualTo("TIMEOUT");

    GoogleAuthException authTimeout =
        new GoogleAuthException("Auth timeout", new SocketTimeoutException("Read timed out"));
    StorageException se401WithTimeout = new StorageException(401, "Unauthorized", authTimeout);
    assertThat(StorageErrorTypeMapper.mapThrowable(se401WithTimeout)).isEqualTo("TIMEOUT");
  }

  @Test
  public void mapThrowable_authExceptionWithoutSpecificNetworkCauseMapsToAuthError() {
    GoogleAuthException simpleAuth = new GoogleAuthException("Invalid credentials");
    assertThat(StorageErrorTypeMapper.mapThrowable(simpleAuth)).isEqualTo("AUTHENTICATION_ERROR");

    GoogleAuthException authWithRuntimeCause =
        new GoogleAuthException("Grant error", new IllegalArgumentException("Invalid grant"));
    assertThat(StorageErrorTypeMapper.mapThrowable(authWithRuntimeCause))
        .isEqualTo("AUTHENTICATION_ERROR");

    HttpResponseException hre400 =
        new HttpResponseException.Builder(400, "invalid_grant", new HttpHeaders()).build();
    GoogleAuthException authWithHttp400 = new GoogleAuthException("Token refresh failed", hre400);
    assertThat(StorageErrorTypeMapper.mapThrowable(authWithHttp400))
        .isEqualTo("AUTHENTICATION_ERROR");
  }

  @Test
  public void mapThrowable_statusRuntimeExceptionWithNetworkCauses() {
    StatusRuntimeException sreDns =
        new StatusRuntimeException(
            Status.UNAVAILABLE.withCause(new UnknownHostException("storage.googleapis.com")));
    assertThat(StorageErrorTypeMapper.mapThrowable(sreDns)).isEqualTo("DNS_FAILURE");

    StatusRuntimeException sreTls =
        new StatusRuntimeException(
            Status.UNAVAILABLE.withCause(new SSLHandshakeException("TLS failed")));
    assertThat(StorageErrorTypeMapper.mapThrowable(sreTls)).isEqualTo("TLS_FAILURE");

    StatusRuntimeException sreRefused =
        new StatusRuntimeException(
            Status.UNAVAILABLE.withCause(new ConnectException("Connection refused")));
    assertThat(StorageErrorTypeMapper.mapThrowable(sreRefused)).isEqualTo("CONNECTION_ERROR");

    StatusRuntimeException sreReset =
        new StatusRuntimeException(
            Status.UNAVAILABLE.withCause(new SocketException("Connection reset")));
    assertThat(StorageErrorTypeMapper.mapThrowable(sreReset)).isEqualTo("CONNECTION_ERROR");

    StatusRuntimeException srePipe =
        new StatusRuntimeException(
            Status.UNAVAILABLE.withCause(new SocketException("Broken pipe")));
    assertThat(StorageErrorTypeMapper.mapThrowable(srePipe)).isEqualTo("CONNECTION_ERROR");

    StatusRuntimeException sreEof =
        new StatusRuntimeException(
            Status.UNAVAILABLE.withCause(new EOFException("Unexpected EOF")));
    assertThat(StorageErrorTypeMapper.mapThrowable(sreEof)).isEqualTo("CONNECTION_ERROR");
  }

  @Test
  public void mapThrowable_statusExceptionWithNetworkCauses() {
    StatusException seDns =
        new StatusException(
            Status.UNAVAILABLE.withCause(new UnknownHostException("storage.googleapis.com")));
    assertThat(StorageErrorTypeMapper.mapThrowable(seDns)).isEqualTo("DNS_FAILURE");

    StatusException seTls =
        new StatusException(Status.UNAVAILABLE.withCause(new SSLHandshakeException("TLS failed")));
    assertThat(StorageErrorTypeMapper.mapThrowable(seTls)).isEqualTo("TLS_FAILURE");
  }

  @Test
  public void mapThrowable_apiExceptionWithNetworkCauses() {
    StatusRuntimeException sreDns =
        new StatusRuntimeException(
            Status.UNAVAILABLE.withCause(new UnknownHostException("storage.googleapis.com")));
    ApiException apiExDns =
        new ApiException(
            sreDns, GrpcStatusCode.of(Status.Code.UNAVAILABLE), /* retryable= */ false);
    assertThat(StorageErrorTypeMapper.mapThrowable(apiExDns)).isEqualTo("DNS_FAILURE");

    ApiException apiExRefused =
        new ApiException(
            new ConnectException("Refused"),
            GrpcStatusCode.of(Status.Code.UNAVAILABLE),
            /* retryable= */ false);
    assertThat(StorageErrorTypeMapper.mapThrowable(apiExRefused)).isEqualTo("CONNECTION_ERROR");

    ApiException apiExEof =
        new ApiException(
            new EOFException("Unexpected EOF"),
            GrpcStatusCode.of(Status.Code.UNAVAILABLE),
            /* retryable= */ false);
    assertThat(StorageErrorTypeMapper.mapThrowable(apiExEof)).isEqualTo("CONNECTION_ERROR");
  }

  @Test
  public void mapThrowable_selfReferencingExceptionTerminates() {
    class SelfCausedExecutionException extends ExecutionException {
      @Override
      public synchronized Throwable getCause() {
        return this;
      }
    }
    assertThat(StorageErrorTypeMapper.mapThrowable(new SelfCausedExecutionException()))
        .isEqualTo("UNKNOWN");

    class SelfCausedCompletionException extends CompletionException {
      @Override
      public synchronized Throwable getCause() {
        return this;
      }
    }
    assertThat(StorageErrorTypeMapper.mapThrowable(new SelfCausedCompletionException()))
        .isEqualTo("UNKNOWN");
  }

  @Test(timeout = 5000L)
  public void mapThrowable_andMapGrpcStatus_cyclicCauseChainTerminates() {
    RuntimeException exA = new RuntimeException("A");
    RuntimeException exB = new RuntimeException("B", exA);
    exA.initCause(exB);

    assertThat(StorageErrorTypeMapper.mapThrowable(exA)).isEqualTo("UNKNOWN");
    assertThat(StorageErrorTypeMapper.mapGrpcStatus(Status.UNKNOWN.withCause(exA)))
        .isEqualTo("UNKNOWN");

    ExecutionException eeA = new ExecutionException("A") {};
    CompletionException ceB = new CompletionException("B", eeA);
    eeA.initCause(ceB);

    assertThat(StorageErrorTypeMapper.mapThrowable(eeA)).isEqualTo("UNKNOWN");
    assertThat(StorageErrorTypeMapper.mapGrpcStatus(Status.UNKNOWN.withCause(eeA)))
        .isEqualTo("UNKNOWN");
  }

  @Test
  public void mapThrowable_unknownFallback() {
    assertThat(StorageErrorTypeMapper.mapThrowable(new IllegalStateException("unexpected state")))
        .isEqualTo("UNKNOWN");
  }

  @Test
  public void extractRpcStatusCode_extractsAndBoundsDepth() {
    assertThat(StorageErrorTypeMapper.extractRpcStatusCode(null)).isNull();
    assertThat(StorageErrorTypeMapper.extractRpcStatusCode(new RuntimeException("no rpc")))
        .isNull();
    assertThat(StorageErrorTypeMapper.extractRpcStatusCode(Status.NOT_FOUND.asRuntimeException()))
        .isEqualTo("NOT_FOUND");
    assertThat(StorageErrorTypeMapper.extractRpcStatusCode(Status.PERMISSION_DENIED.asException()))
        .isEqualTo("PERMISSION_DENIED");

    ApiException apiEx =
        new ApiException(
            new StatusRuntimeException(Status.ALREADY_EXISTS),
            GrpcStatusCode.of(Status.Code.ALREADY_EXISTS),
            /* retryable= */ false);
    assertThat(StorageErrorTypeMapper.extractRpcStatusCode(new RuntimeException(apiEx)))
        .isEqualTo("ALREADY_EXISTS");

    Throwable deep = Status.UNAVAILABLE.asRuntimeException();
    for (int i = 0; i < 25; i++) {
      deep = new RuntimeException("wrap " + i, deep);
    }
    assertThat(StorageErrorTypeMapper.extractRpcStatusCode(deep)).isNull();
  }

  @Test
  public void extractRpcStatusCode_watchdogTimeoutReturnsCancelled() throws Exception {
    WatchdogTimeoutException wte = createWatchdogTimeoutException();
    assertThat(StorageErrorTypeMapper.extractRpcStatusCode(wte)).isEqualTo("CANCELLED");
    assertThat(
            StorageErrorTypeMapper.extractRpcStatusCode(
                new StorageException(0, "Watchdog timeout", wte)))
        .isEqualTo("CANCELLED");
  }

  @Test
  public void extractHttpStatusCode_extractsAndBoundsDepth() {
    assertThat(StorageErrorTypeMapper.extractHttpStatusCode(null)).isNull();
    assertThat(StorageErrorTypeMapper.extractHttpStatusCode(new RuntimeException("no http")))
        .isNull();
    assertThat(StorageErrorTypeMapper.extractHttpStatusCode(new StorageException(0, "No status")))
        .isNull();
    assertThat(StorageErrorTypeMapper.extractHttpStatusCode(new StorageException(404, "Not Found")))
        .isEqualTo(404L);

    HttpResponseException hre =
        new HttpResponseException.Builder(429, "Too Many Requests", new HttpHeaders()).build();
    assertThat(StorageErrorTypeMapper.extractHttpStatusCode(new RuntimeException(hre)))
        .isEqualTo(429L);

    Throwable deep = new StorageException(503, "Service Unavailable");
    for (int i = 0; i < 25; i++) {
      deep = new RuntimeException("wrap " + i, deep);
    }
    assertThat(StorageErrorTypeMapper.extractHttpStatusCode(deep)).isNull();
  }

  @Test
  public void hasSocketTimeoutCause_detectsAndBoundsDepth() {
    assertThat(StorageErrorTypeMapper.hasSocketTimeoutCause(null)).isFalse();
    assertThat(StorageErrorTypeMapper.hasSocketTimeoutCause(new SocketTimeoutException("read")))
        .isTrue();
    assertThat(
            StorageErrorTypeMapper.hasSocketTimeoutCause(
                new StorageException(new IOException(new SocketTimeoutException("nested")))))
        .isTrue();
    assertThat(StorageErrorTypeMapper.hasSocketTimeoutCause(new ConnectException("refused")))
        .isFalse();
    assertThat(
            StorageErrorTypeMapper.hasSocketTimeoutCause(
                new SocketTimeoutException("connect timed out")))
        .isFalse();

    Throwable deep = new SocketTimeoutException("too deep");
    for (int i = 0; i < 25; i++) {
      deep = new RuntimeException("wrap " + i, deep);
    }
    assertThat(StorageErrorTypeMapper.hasSocketTimeoutCause(deep)).isFalse();

    RuntimeException cycleA = new RuntimeException("cycleA");
    RuntimeException cycleB = new RuntimeException("cycleB", cycleA);
    cycleA.initCause(cycleB);
    assertThat(StorageErrorTypeMapper.hasSocketTimeoutCause(cycleA)).isFalse();
  }

  @Test
  public void mapAuthErrorType_mapsTimeoutsCancellationsAndGuardsCauseChain() {
    assertThat(StorageErrorTypeMapper.mapAuthErrorType(new SocketTimeoutException("t")))
        .isEqualTo(StorageErrorTypeMapper.STATUS_TIMEOUT);
    assertThat(StorageErrorTypeMapper.mapAuthErrorType(new TimeoutException("t")))
        .isEqualTo(StorageErrorTypeMapper.STATUS_TIMEOUT);
    assertThat(StorageErrorTypeMapper.mapAuthErrorType(new InterruptedIOException("c")))
        .isEqualTo(StorageErrorTypeMapper.STATUS_CANCELLED);
    assertThat(StorageErrorTypeMapper.mapAuthErrorType(new CancellationException("c")))
        .isEqualTo(StorageErrorTypeMapper.STATUS_CANCELLED);
    assertThat(
            StorageErrorTypeMapper.mapAuthErrorType(
                new IOException("interrupted", new InterruptedException())))
        .isEqualTo(StorageErrorTypeMapper.STATUS_CANCELLED);
    assertThat(StorageErrorTypeMapper.mapAuthErrorType(new IOException("invalid_grant")))
        .isEqualTo(StorageErrorTypeMapper.STATUS_AUTHENTICATION_ERROR);
    assertThat(
            StorageErrorTypeMapper.mapAuthErrorType(
                new SocketTimeoutException("connect timed out")))
        .isEqualTo(StorageErrorTypeMapper.STATUS_AUTHENTICATION_ERROR);
    assertThat(StorageErrorTypeMapper.mapAuthErrorType(null))
        .isEqualTo(StorageErrorTypeMapper.STATUS_AUTHENTICATION_ERROR);

    Throwable deep = new SocketTimeoutException("deep");
    for (int i = 0; i < 25; i++) {
      deep = new IOException("wrap " + i, deep);
    }
    assertThat(StorageErrorTypeMapper.mapAuthErrorType(deep))
        .isEqualTo(StorageErrorTypeMapper.STATUS_AUTHENTICATION_ERROR);

    RuntimeException cycleA = new RuntimeException("a");
    RuntimeException cycleB = new RuntimeException("b", cycleA);
    cycleA.initCause(cycleB);
    assertThat(StorageErrorTypeMapper.mapAuthErrorType(cycleA))
        .isEqualTo(StorageErrorTypeMapper.STATUS_AUTHENTICATION_ERROR);
  }

  @Test
  public void hasSocketTimeoutCause_stopsAtAuthExceptions() {
    SocketTimeoutException tokenTimeout = new SocketTimeoutException("token refresh timed out");
    assertThat(
            StorageErrorTypeMapper.hasSocketTimeoutCause(
                new GoogleAuthException("Token refresh failed", tokenTimeout)))
        .isFalse();
    assertThat(
            StorageErrorTypeMapper.hasSocketTimeoutCause(
                new StorageException(
                    0, "Auth failed", new SigningException("Token endpoint failed", tokenTimeout))))
        .isFalse();
  }

  @Test
  public void mapThrowable_interruptedExceptionAndWrappedIoException_mapsToCancelled() {
    assertThat(StorageErrorTypeMapper.mapThrowable(new InterruptedException("interrupted")))
        .isEqualTo("CANCELLED");
    IOException wrappedInterrupt =
        new IOException("Refresh interrupted", new InterruptedException("interrupted"));
    assertThat(StorageErrorTypeMapper.mapThrowable(wrappedInterrupt)).isEqualTo("CANCELLED");
    assertThat(StorageErrorTypeMapper.mapThrowable(StorageException.translate(wrappedInterrupt)))
        .isEqualTo("CANCELLED");
    assertThat(
            StorageErrorTypeMapper.mapGrpcStatus(
                Status.UNAVAILABLE.withCause(new InterruptedException("interrupted"))))
        .isEqualTo("CANCELLED");
    assertThat(
            StorageErrorTypeMapper.isPreServerErrorType(
                StorageErrorTypeMapper.mapThrowable(wrappedInterrupt)))
        .isFalse();
  }

  @Test
  public void extractHttpStatusCode_stopsAtAuthExceptions() {
    HttpResponseException tokenEndpointError =
        new HttpResponseException.Builder(503, "Token Unavailable", new HttpHeaders()).build();
    assertThat(
            StorageErrorTypeMapper.extractHttpStatusCode(
                new GoogleAuthException("Token refresh failed", tokenEndpointError)))
        .isNull();
    assertThat(
            StorageErrorTypeMapper.extractHttpStatusCode(
                new StorageException(
                    0,
                    "Auth failed",
                    new SigningException("Token endpoint failed", tokenEndpointError))))
        .isNull();
    StorageException translatedTokenError =
        StorageException.translate(new TokenEndpointGoogleAuthException());
    assertThat(translatedTokenError.getCode()).isEqualTo(400);
    assertThat(StorageErrorTypeMapper.extractHttpStatusCode(translatedTokenError)).isNull();
    assertThat(StorageErrorTypeMapper.mapThrowable(translatedTokenError))
        .isEqualTo("AUTHENTICATION_ERROR");
    assertThat(
            StorageErrorTypeMapper.extractHttpStatusCode(
                new StorageException(
                    401,
                    "Unauthorized",
                    new GoogleAuthException("Token refresh failed", tokenEndpointError))))
        .isNull();
    // Non-auth StorageException wrapping an HttpResponseException still keeps the outermost code.
    assertThat(
            StorageErrorTypeMapper.extractHttpStatusCode(
                new StorageException(500, "GCS error", tokenEndpointError)))
        .isEqualTo(500L);
  }

  private static WatchdogTimeoutException createWatchdogTimeoutException() throws Exception {
    Constructor<WatchdogTimeoutException> ctor =
        WatchdogTimeoutException.class.getDeclaredConstructor(String.class, boolean.class);
    ctor.setAccessible(true);
    return ctor.newInstance("Watchdog timeout", /* retryable= */ true);
  }

  private static class GoogleAuthException extends RuntimeException {
    GoogleAuthException(String msg) {
      super(msg);
    }

    GoogleAuthException(String msg, Throwable cause) {
      super(msg, cause);
    }
  }

  private static final class CustomTokenException extends GoogleAuthException {
    CustomTokenException(String msg) {
      super(msg);
    }
  }

  private static class OAuth2Exception extends RuntimeException {
    OAuth2Exception(String msg) {
      super(msg);
    }
  }

  private static class AuthenticationException extends RuntimeException {
    AuthenticationException(String msg) {
      super(msg);
    }
  }

  // Mirrors TokenResponseException: an HttpResponseException raised by the token endpoint.
  private static final class TokenEndpointGoogleAuthException extends HttpResponseException {
    TokenEndpointGoogleAuthException() {
      super(new HttpResponseException.Builder(400, "invalid_grant", new HttpHeaders()));
    }
  }

  private static final class AuthorNotFoundException extends RuntimeException {
    AuthorNotFoundException(String msg) {
      super(msg);
    }
  }
}

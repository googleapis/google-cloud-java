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
package com.google.api.gax.httpjson;

import com.google.api.core.InternalExtensionOnly;
import com.google.api.gax.rpc.StatusCode;
import java.util.Objects;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

/**
 * {@link StatusCode} implementation for HTTP/JSON calls.
 *
 * <p>For HTTP error responses, GAX derives {@link #getCode()} from the numeric HTTP status code via
 * {@link #of(int)} rather than from the JSON error body's {@code status} string. Because multiple
 * canonical codes share the same HTTP status, mapping from an HTTP status code always picks one
 * canonical code:
 *
 * <table>
 *   <caption>HTTP status code to {@link StatusCode.Code} mapping</caption>
 *   <thead>
 *     <tr>
 *       <th>HTTP status code</th>
 *       <th>Mapped {@link StatusCode.Code}</th>
 *       <th>Notes</th>
 *     </tr>
 *   </thead>
 *   <tbody>
 *     <tr>
 *       <td>200-299</td>
 *       <td>{@link StatusCode.Code#OK}</td>
 *       <td>Success responses</td>
 *     </tr>
 *     <tr>
 *       <td>400</td>
 *       <td>{@link StatusCode.Code#INVALID_ARGUMENT}</td>
 *       <td>Also used by {@link StatusCode.Code#FAILED_PRECONDITION} and {@link
 *           StatusCode.Code#OUT_OF_RANGE}.</td>
 *     </tr>
 *     <tr>
 *       <td>401</td>
 *       <td>{@link StatusCode.Code#UNAUTHENTICATED}</td>
 *       <td></td>
 *     </tr>
 *     <tr>
 *       <td>403</td>
 *       <td>{@link StatusCode.Code#PERMISSION_DENIED}</td>
 *       <td></td>
 *     </tr>
 *     <tr>
 *       <td>404</td>
 *       <td>{@link StatusCode.Code#NOT_FOUND}</td>
 *       <td></td>
 *     </tr>
 *     <tr>
 *       <td>409</td>
 *       <td>{@link StatusCode.Code#ABORTED}</td>
 *       <td>Also used by {@link StatusCode.Code#ALREADY_EXISTS}.</td>
 *     </tr>
 *     <tr>
 *       <td>416</td>
 *       <td>{@link StatusCode.Code#OUT_OF_RANGE}</td>
 *       <td></td>
 *     </tr>
 *     <tr>
 *       <td>429</td>
 *       <td>{@link StatusCode.Code#RESOURCE_EXHAUSTED}</td>
 *       <td></td>
 *     </tr>
 *     <tr>
 *       <td>499</td>
 *       <td>{@link StatusCode.Code#CANCELLED}</td>
 *       <td></td>
 *     </tr>
 *     <tr>
 *       <td>Other 4xx (such as 405 or 412)</td>
 *       <td>{@link StatusCode.Code#FAILED_PRECONDITION}</td>
 *       <td>All other 400-499 codes</td>
 *     </tr>
 *     <tr>
 *       <td>501</td>
 *       <td>{@link StatusCode.Code#UNIMPLEMENTED}</td>
 *       <td></td>
 *     </tr>
 *     <tr>
 *       <td>503</td>
 *       <td>{@link StatusCode.Code#UNAVAILABLE}</td>
 *       <td></td>
 *     </tr>
 *     <tr>
 *       <td>504</td>
 *       <td>{@link StatusCode.Code#DEADLINE_EXCEEDED}</td>
 *       <td></td>
 *     </tr>
 *     <tr>
 *       <td>500, 502, and other 5xx</td>
 *       <td>{@link StatusCode.Code#INTERNAL}</td>
 *       <td>Also used by {@link StatusCode.Code#UNKNOWN} and {@link
 *           StatusCode.Code#DATA_LOSS}. HTTP 502 maps to {@code INTERNAL} rather than {@link
 *           StatusCode.Code#UNAVAILABLE}, so it is typically not retried by default.</td>
 *     </tr>
 *     <tr>
 *       <td>All other codes (such as 3xx redirects)</td>
 *       <td>{@link StatusCode.Code#UNKNOWN}</td>
 *       <td>Codes outside 2xx, 4xx, and 5xx</td>
 *     </tr>
 *   </tbody>
 * </table>
 *
 * <p>For HTTP error responses, call {@link #getTransportCode()} to inspect the raw numeric HTTP
 * status returned by the server, and inspect {@link
 * com.google.api.gax.rpc.ApiException#getErrorDetails() ApiException.getErrorDetails()} or {@code
 * ApiException.getMessage()} to distinguish errors that share an HTTP status.
 *
 * <p>For failures without an HTTP response (such as a network {@code IOException} or local
 * cancellation), GAX creates {@code HttpJsonStatusCode} from a canonical {@link StatusCode.Code}
 * (for example, non-retryable {@link StatusCode.Code#UNKNOWN} for {@code IOException}), so {@link
 * #getTransportCode()} returns that code's default HTTP status (such as {@code 500}) rather than a
 * server response. Check {@code ApiException.getCause()} to tell network errors apart from server
 * HTTP 500 responses.
 *
 * <p>For the JSON error response format and canonical HTTP status mappings, see <a
 * href="https://google.aip.dev/193#http11json-representation">AIP-193: HTTP/1.1+JSON
 * representation</a> and <a
 * href="https://docs.cloud.google.com/java/docs/reference/proto-google-common-protos/latest/com.google.rpc.Code">google.rpc.Code</a>.
 */
@NullMarked
@InternalExtensionOnly
public class HttpJsonStatusCode implements StatusCode {
  private final int httpStatus;
  private final Code statusCode;

  /**
   * Creates a new instance from a numeric HTTP status code, mapping it to the corresponding {@link
   * StatusCode.Code} using the rules described in the class documentation.
   */
  public static HttpJsonStatusCode of(int httpStatus) {
    return new HttpJsonStatusCode(httpStatus, httpStatusToStatusCode(httpStatus));
  }

  /**
   * Creates a new instance from a canonical {@link StatusCode.Code} using its default HTTP status
   * code from {@link StatusCode.Code#getHttpStatusCode()}.
   */
  public static HttpJsonStatusCode of(Code statusCode) {
    return new HttpJsonStatusCode(statusCode.getHttpStatusCode(), statusCode);
  }

  /**
   * Creates a new instance from a {@code com.google.rpc.Code} value using its canonical {@link
   * StatusCode.Code} and default HTTP status code.
   *
   * @throws IllegalArgumentException if {@code rpcCode} is unrecognized (such as {@code
   *     Code.UNRECOGNIZED})
   */
  public static HttpJsonStatusCode of(com.google.rpc.Code rpcCode) {
    return HttpJsonStatusCode.of(rpcCodeToStatusCode(rpcCode));
  }

  static Code rpcCodeToStatusCode(com.google.rpc.Code rpcCode) {
    switch (rpcCode) {
      case OK:
        return Code.OK;
      case CANCELLED:
        return Code.CANCELLED;
      case UNKNOWN:
        return Code.UNKNOWN;
      case INVALID_ARGUMENT:
        return Code.INVALID_ARGUMENT;
      case DEADLINE_EXCEEDED:
        return Code.DEADLINE_EXCEEDED;
      case NOT_FOUND:
        return Code.NOT_FOUND;
      case ALREADY_EXISTS:
        return Code.ALREADY_EXISTS;
      case PERMISSION_DENIED:
        return Code.PERMISSION_DENIED;
      case RESOURCE_EXHAUSTED:
        return Code.RESOURCE_EXHAUSTED;
      case FAILED_PRECONDITION:
        return Code.FAILED_PRECONDITION;
      case ABORTED:
        return Code.ABORTED;
      case OUT_OF_RANGE:
        return Code.OUT_OF_RANGE;
      case UNIMPLEMENTED:
        return Code.UNIMPLEMENTED;
      case INTERNAL:
        return Code.INTERNAL;
      case UNAVAILABLE:
        return Code.UNAVAILABLE;
      case DATA_LOSS:
        return Code.DATA_LOSS;
      case UNAUTHENTICATED:
        return Code.UNAUTHENTICATED;
      default:
        throw new IllegalArgumentException("Unrecognized rpc code: " + rpcCode);
    }
  }

  static Code httpStatusToStatusCode(int httpStatus) {
    if (200 <= httpStatus && httpStatus < 300) {
      return Code.OK;
    } else if (400 <= httpStatus && httpStatus < 500) {
      switch (httpStatus) {
        case 400:
          return Code.INVALID_ARGUMENT;
        case 401:
          return Code.UNAUTHENTICATED;
        case 403:
          return Code.PERMISSION_DENIED;
        case 404:
          return Code.NOT_FOUND;
        case 409:
          return Code.ABORTED;
        case 416:
          return Code.OUT_OF_RANGE;
        case 429:
          return Code.RESOURCE_EXHAUSTED;
        case 499:
          return Code.CANCELLED;
        default:
          return Code.FAILED_PRECONDITION;
      }
    } else if (500 <= httpStatus && httpStatus < 600) {
      switch (httpStatus) {
        case 501:
          return Code.UNIMPLEMENTED;
        case 503:
          return Code.UNAVAILABLE;
        case 504:
          return Code.DEADLINE_EXCEEDED;
        default:
          return Code.INTERNAL;
      }
    }
    return Code.UNKNOWN;
  }

  @Override
  public Code getCode() {
    return statusCode;
  }

  /**
   * Returns the numeric HTTP status code from the HTTP response, or the default HTTP status for the
   * canonical {@link StatusCode.Code} when created without an HTTP response.
   */
  @Override
  public Integer getTransportCode() {
    return httpStatus;
  }

  private HttpJsonStatusCode(int httpStatus, Code statusCode) {
    this.httpStatus = httpStatus;
    this.statusCode = statusCode;
  }

  @Override
  public boolean equals(@Nullable Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }

    HttpJsonStatusCode that = (HttpJsonStatusCode) o;

    return Objects.equals(statusCode, that.statusCode);
  }

  @Override
  public int hashCode() {
    return Objects.hash(statusCode);
  }

  @Override
  public String toString() {
    return "HttpJsonStatusCode{" + "statusCode=" + statusCode + "}";
  }
}

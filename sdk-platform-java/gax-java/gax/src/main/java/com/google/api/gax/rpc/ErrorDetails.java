/*
 * Copyright 2022 Google LLC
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

import com.google.auto.value.AutoValue;
import com.google.common.annotations.VisibleForTesting;
import com.google.protobuf.Any;
import com.google.protobuf.InvalidProtocolBufferException;
import com.google.protobuf.Message;
import com.google.rpc.BadRequest;
import com.google.rpc.DebugInfo;
import com.google.rpc.ErrorInfo;
import com.google.rpc.Help;
import com.google.rpc.LocalizedMessage;
import com.google.rpc.PreconditionFailure;
import com.google.rpc.QuotaFailure;
import com.google.rpc.RequestInfo;
import com.google.rpc.ResourceInfo;
import com.google.rpc.RetryInfo;
import java.util.List;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

/**
 * Structured error details returned by a Google Cloud API server following <a
 * href="https://google.aip.dev/193#statusdetails">AIP-193: Errors</a>.
 *
 * <p>Obtain an instance from {@link ApiException#getErrorDetails()}. Start with {@link
 * #getErrorInfo()} for stable, machine-readable error identifiers ({@code reason}, {@code domain},
 * and {@code metadata}). Each typed accessor returns the matching standard {@code com.google.rpc}
 * detail message, or {@code null} if that detail type is not present.
 *
 * <p>Over gRPC, both standard {@code com.google.rpc} details and custom protobuf details (unpacked
 * via {@link #getMessage(java.lang.Class) getMessage(Class)}) are available. Over HTTP/JSON, only
 * the standard {@code com.google.rpc} detail types exposed by the typed accessors below are parsed
 * from error responses, and unrecognized custom detail types are dropped.
 */
@NullMarked
@AutoValue
public abstract class ErrorDetails {

  /**
   * This is the most important and special error message. It describes the cause of the error with
   * structured details that both humans and applications can depend on.
   */
  public @Nullable ErrorInfo getErrorInfo() {
    return unpack(ErrorInfo.class);
  }

  /**
   * Returns the <a
   * href="https://docs.cloud.google.com/java/docs/reference/proto-google-common-protos/latest/com.google.rpc.RetryInfo">RetryInfo</a>
   * detail specifying how long the server suggests waiting before retrying a failed request, or
   * {@code null} if absent.
   *
   * <p>For details on GAX automatic retries, see <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">Configure client-side
   * retries</a>.
   */
  public @Nullable RetryInfo getRetryInfo() {
    return unpack(RetryInfo.class);
  }

  /** Describes additional debugging info. */
  public @Nullable DebugInfo getDebugInfo() {
    return unpack(DebugInfo.class);
  }

  /** Describes how a quota check failed. */
  public @Nullable QuotaFailure getQuotaFailure() {
    return unpack(QuotaFailure.class);
  }

  /** Describes what preconditions have failed. */
  public @Nullable PreconditionFailure getPreconditionFailure() {
    return unpack(PreconditionFailure.class);
  }

  /**
   * Describes violations in a client request. This error type focuses on the syntactic aspects of
   * the request.
   */
  public @Nullable BadRequest getBadRequest() {
    return unpack(BadRequest.class);
  }

  /**
   * Contains metadata about the request that clients can attach when filing a bug or providing
   * other forms of feedback.
   */
  public @Nullable RequestInfo getRequestInfo() {
    return unpack(RequestInfo.class);
  }

  /** Describes the resource that is being accessed. */
  public @Nullable ResourceInfo getResourceInfo() {
    return unpack(ResourceInfo.class);
  }

  /** Provides links to documentation or for performing an out-of-band action. */
  public @Nullable Help getHelp() {
    return unpack(Help.class);
  }

  /**
   * Provides a localized error message that is safe to return to the user which can be attached to
   * an RPC error
   */
  public @Nullable LocalizedMessage getLocalizedMessage() {
    return unpack(LocalizedMessage.class);
  }

  /**
   * Unpacks an error detail matching {@code messageClass}, or returns {@code null} if no matching
   * detail is present.
   *
   * <p>Over gRPC, this can unpack both standard {@code com.google.rpc} messages and custom protobuf
   * detail types defined by a service. Over HTTP/JSON, custom detail types (types outside the
   * standard {@code com.google.rpc} error details) are dropped during error parsing, so this
   * returns {@code null} for them.
   *
   * @throws ProtocolBufferParsingException if a matching detail is found but its protobuf payload
   *     cannot be unpacked
   */
  public <T extends Message> @Nullable T getMessage(Class<T> messageClass) {
    return unpack(messageClass);
  }

  /** This is a list of raw/unparsed error messages that returns from server. */
  abstract @Nullable List<Any> getRawErrorMessages();

  public static Builder builder() {
    return new AutoValue_ErrorDetails.Builder();
  }

  @AutoValue.Builder
  public abstract static class Builder {

    public abstract Builder setRawErrorMessages(List<Any> rawErrorMessages);

    public abstract ErrorDetails build();
  }

  @VisibleForTesting
  <T extends Message> @Nullable T unpack(Class<T> errorTypeClazz) {
    List<Any> rawErrorMessages = getRawErrorMessages();
    if (rawErrorMessages == null) {
      return null;
    }
    for (Any detail : rawErrorMessages) {
      if (!detail.is(errorTypeClazz)) {
        continue;
      }
      try {
        return detail.unpack(errorTypeClazz);
      } catch (InvalidProtocolBufferException e) {
        throw new ProtocolBufferParsingException(
            String.format(
                "Failed to unpack %s from raw error messages", errorTypeClazz.getSimpleName()),
            e);
      }
    }
    return null;
  }
}

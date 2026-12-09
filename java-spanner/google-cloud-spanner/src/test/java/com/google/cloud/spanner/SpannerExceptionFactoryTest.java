/*
 * Copyright 2017 Google LLC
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

package com.google.cloud.spanner;

import static com.google.common.truth.Truth.assertThat;

import com.google.api.gax.grpc.GrpcStatusCode;
import com.google.api.gax.rpc.ApiExceptionFactory;
import com.google.cloud.spanner.SpannerException.ResourceNotFoundException;
import com.google.protobuf.Any;
import com.google.protobuf.Duration;
import com.google.rpc.ErrorInfo;
import com.google.rpc.ResourceInfo;
import com.google.rpc.RetryInfo;
import io.grpc.Context;
import io.grpc.Metadata;
import io.grpc.Status;
import io.grpc.Status.Code;
import io.grpc.StatusRuntimeException;
import io.grpc.protobuf.ProtoUtils;
import io.grpc.protobuf.lite.ProtoLiteUtils;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.JUnit4;
import org.mockito.Mockito;

/** Unit tests for {@link SpannerExceptionFactory}. */
@RunWith(JUnit4.class)
public class SpannerExceptionFactoryTest {

  static SessionNotFoundException newSessionNotFoundException(String name) {
    return (SessionNotFoundException)
        newResourceNotFoundException(
            "Session", SpannerExceptionFactory.SESSION_RESOURCE_TYPE, name);
  }

  static DatabaseNotFoundException newDatabaseNotFoundException(String name) {
    return (DatabaseNotFoundException)
        newResourceNotFoundException(
            "Database", SpannerExceptionFactory.DATABASE_RESOURCE_TYPE, name);
  }

  static StatusRuntimeException newStatusDatabaseNotFoundException(String name) {
    return newStatusResourceNotFoundException(
        "Database", SpannerExceptionFactory.DATABASE_RESOURCE_TYPE, name);
  }

  static InstanceNotFoundException newInstanceNotFoundException(String name) {
    return (InstanceNotFoundException)
        newResourceNotFoundException(
            "Instance", SpannerExceptionFactory.INSTANCE_RESOURCE_TYPE, name);
  }

  static StatusRuntimeException newStatusResourceNotFoundException(
      String shortName, String resourceType, String resourceName) {
    ResourceInfo resourceInfo =
        ResourceInfo.newBuilder()
            .setResourceType(resourceType)
            .setResourceName(resourceName)
            .build();
    Metadata.Key<ResourceInfo> key =
        Metadata.Key.of(
            resourceInfo.getDescriptorForType().getFullName() + Metadata.BINARY_HEADER_SUFFIX,
            ProtoLiteUtils.metadataMarshaller(resourceInfo));
    Metadata trailers = new Metadata();
    trailers.put(key, resourceInfo);
    String message =
        String.format("%s not found: %s with id %s not found", shortName, shortName, resourceName);
    return Status.NOT_FOUND.withDescription(message).asRuntimeException(trailers);
  }

  private static ResourceNotFoundException newResourceNotFoundException(
      String shortName, String resourceType, String resourceName) {
    return (ResourceNotFoundException)
        SpannerExceptionFactory.newSpannerException(
            newStatusResourceNotFoundException(shortName, resourceType, resourceName));
  }

  @Test
  public void http2InternalErrorIsRetryable() {
    Status status =
        Status.fromCodeValue(Status.Code.INTERNAL.value())
            .withDescription("HTTP/2 error code: INTERNAL_ERROR");
    SpannerException e =
        SpannerExceptionFactory.newSpannerException(new StatusRuntimeException(status));
    assertThat(e.isRetryable()).isTrue();
  }

  @Test
  public void connectionClosedIsRetryable() {
    Status status =
        Status.fromCodeValue(Status.Code.INTERNAL.value())
            .withDescription("Connection closed with unknown cause");
    SpannerException e =
        SpannerExceptionFactory.newSpannerException(new StatusRuntimeException(status));
    assertThat(e.isRetryable()).isTrue();
  }

  @Test
  public void resourceExhausted() {
    Status status =
        Status.fromCodeValue(Status.Code.RESOURCE_EXHAUSTED.value())
            .withDescription("Memory pushback");
    SpannerException e =
        SpannerExceptionFactory.newSpannerException(new StatusRuntimeException(status));
    assertThat(e.isRetryable()).isFalse();
  }

  @Test
  public void resourceExhaustedWithBackoff() {
    Status status =
        Status.fromCodeValue(Status.Code.RESOURCE_EXHAUSTED.value())
            .withDescription("Memory pushback");
    Metadata trailers = new Metadata();
    Metadata.Key<RetryInfo> key = ProtoUtils.keyForProto(RetryInfo.getDefaultInstance());
    RetryInfo retryInfo =
        RetryInfo.newBuilder()
            .setRetryDelay(Duration.newBuilder().setNanos(1000000).setSeconds(1L))
            .build();
    trailers.put(key, retryInfo);
    SpannerException e =
        SpannerExceptionFactory.newSpannerException(new StatusRuntimeException(status, trailers));
    assertThat(e.isRetryable()).isTrue();
    assertThat(e.getRetryDelayInMillis()).isEqualTo(1001);
  }

  @Test
  public void abortWithRetryInfo() {
    Metadata.Key<RetryInfo> key = ProtoUtils.keyForProto(RetryInfo.getDefaultInstance());
    Status status = Status.fromCodeValue(Status.Code.ABORTED.value());
    Metadata trailers = new Metadata();
    RetryInfo retryInfo =
        RetryInfo.newBuilder()
            .setRetryDelay(Duration.newBuilder().setNanos(1000000).setSeconds(1L))
            .build();
    trailers.put(key, retryInfo);
    SpannerException e =
        SpannerExceptionFactory.newSpannerException(new StatusRuntimeException(status, trailers));
    assertThat(e).isInstanceOf(AbortedException.class);
    assertThat(e.getRetryDelayInMillis()).isEqualTo(1001L);
  }

  @Test
  public void abortWithoutRetryInfo() {
    Status status = Status.fromCodeValue(Status.Code.ABORTED.value());
    SpannerException e =
        SpannerExceptionFactory.newSpannerException(new StatusRuntimeException(status));
    assertThat(e).isInstanceOf(AbortedException.class);
    assertThat(e.getRetryDelayInMillis()).isEqualTo(-1L);
  }

  @Test
  public void abortWithoutDuration() {
    Metadata.Key<RetryInfo> key = ProtoUtils.keyForProto(RetryInfo.getDefaultInstance());
    Status status = Status.fromCodeValue(Status.Code.ABORTED.value());
    Metadata trailers = new Metadata();
    trailers.put(key, RetryInfo.getDefaultInstance());
    SpannerException e =
        SpannerExceptionFactory.newSpannerException(new StatusRuntimeException(status, trailers));
    assertThat(e).isInstanceOf(AbortedException.class);
    assertThat(e.getRetryDelayInMillis()).isEqualTo(-1L);
  }

  @Test
  public void nullCancel() {
    Context context = Mockito.mock(Context.class);
    Mockito.when(context.isCancelled()).thenReturn(true);
    Mockito.when(context.cancellationCause()).thenReturn(null);
    SpannerException spannerException =
        SpannerExceptionFactory.newSpannerExceptionForCancellation(context, null);
    assertThat(spannerException.getMessage()).isEqualTo("CANCELLED: Current context was cancelled");
  }

  @Test
  public void sessionNotFound() {
    SessionNotFoundException e =
        newSessionNotFoundException("projects/p/instances/i/databases/d/sessions/s");
    assertThat(e.getResourceName()).isEqualTo("projects/p/instances/i/databases/d/sessions/s");
  }

  @Test
  public void databaseNotFound() {
    DatabaseNotFoundException e =
        newDatabaseNotFoundException("projects/p/instances/i/databases/d");
    assertThat(e.getResourceName()).isEqualTo("projects/p/instances/i/databases/d");
  }

  @Test
  public void instanceNotFound() {
    InstanceNotFoundException e = newInstanceNotFoundException("projects/p/instances/i");
    assertThat(e.getResourceName()).isEqualTo("projects/p/instances/i");
  }

  @Test
  public void statusRuntimeExceptionSessionNotFound() {
    SpannerException spannerException =
        SpannerExceptionFactory.newSpannerException(
            Status.NOT_FOUND
                .withDescription(
                    "NOT_FOUND: Session not found: projects/p/instances/i/databases/d/sessions/s")
                .asRuntimeException(
                    createResourceTypeMetadata(
                        SpannerExceptionFactory.SESSION_RESOURCE_TYPE,
                        "projects/p/instances/i/databases/d/sessions/s")));
    assertThat(spannerException).isInstanceOf(SessionNotFoundException.class);
  }

  @Test
  public void apiExceptionSessionNotFound() {
    SpannerException spannerException =
        SpannerExceptionFactory.newSpannerException(
            ApiExceptionFactory.createException(
                "NOT_FOUND: Session not found: projects/p/instances/i/databases/d/sessions/s",
                Status.NOT_FOUND
                    .withDescription(
                        "NOT_FOUND: Session not found:"
                            + " projects/p/instances/i/databases/d/sessions/s")
                    .asRuntimeException(
                        createResourceTypeMetadata(
                            SpannerExceptionFactory.SESSION_RESOURCE_TYPE,
                            "projects/p/instances/i/databases/d/sessions/s")),
                GrpcStatusCode.of(Code.NOT_FOUND),
                false));
    assertThat(spannerException).isInstanceOf(SessionNotFoundException.class);
  }

  private Metadata createResourceTypeMetadata(String resourceType, String resourceName) {
    ResourceInfo resourceInfo =
        ResourceInfo.newBuilder()
            .setResourceType(resourceType)
            .setResourceName(resourceName)
            .build();
    Metadata.Key<ResourceInfo> key =
        Metadata.Key.of(
            resourceInfo.getDescriptorForType().getFullName() + Metadata.BINARY_HEADER_SUFFIX,
            ProtoLiteUtils.metadataMarshaller(resourceInfo));
    Metadata trailers = new Metadata();
    trailers.put(key, resourceInfo);

    return trailers;
  }

  @Test
  public void resourceExhaustedWithGrpcStatusDetails() {
    Status status =
        Status.fromCodeValue(Status.Code.RESOURCE_EXHAUSTED.value())
            .withDescription("Memory pushback");
    Metadata trailers = new Metadata();
    Metadata.Key<byte[]> key =
        Metadata.Key.of("grpc-status-details-bin", Metadata.BINARY_BYTE_MARSHALLER);
    RetryInfo retryInfo =
        RetryInfo.newBuilder()
            .setRetryDelay(Duration.newBuilder().setNanos(1000000).setSeconds(1L))
            .build();
    com.google.rpc.Status rpcStatus =
        com.google.rpc.Status.newBuilder()
            .setCode(com.google.rpc.Code.RESOURCE_EXHAUSTED_VALUE)
            .setMessage("Memory pushback")
            .addDetails(com.google.protobuf.Any.pack(retryInfo))
            .build();
    trailers.put(key, rpcStatus.toByteArray());
    SpannerException e =
        SpannerExceptionFactory.newSpannerException(new StatusRuntimeException(status, trailers));
    assertThat(e.isRetryable()).isTrue();
    assertThat(e.getRetryDelayInMillis()).isEqualTo(1001);
  }

  @Test
  public void resourceExhaustedWithCorruptRetryInfoDoesNotThrow() {
    Status status =
        Status.fromCodeValue(Status.Code.RESOURCE_EXHAUSTED.value())
            .withDescription("Memory pushback");
    Metadata badRetryInfoTrailers = new Metadata();
    badRetryInfoTrailers.put(
        Metadata.Key.of("google.rpc.retryinfo-bin", Metadata.BINARY_BYTE_MARSHALLER),
        new byte[] {(byte) 0xFF, (byte) 0xFF, (byte) 0xFF});
    SpannerException corruptTrailerEx =
        SpannerExceptionFactory.newSpannerException(
            new StatusRuntimeException(status, badRetryInfoTrailers));
    assertThat(corruptTrailerEx.getErrorCode()).isEqualTo(ErrorCode.RESOURCE_EXHAUSTED);
    assertThat(corruptTrailerEx.isRetryable()).isFalse();
    assertThat(corruptTrailerEx.getRetryDelayInMillis()).isEqualTo(-1L);

    Metadata corruptAnyTrailers = new Metadata();
    com.google.protobuf.Any corruptAny =
        com.google.protobuf.Any.newBuilder()
            .setTypeUrl("type.googleapis.com/google.rpc.RetryInfo")
            .setValue(
                com.google.protobuf.ByteString.copyFrom(
                    new byte[] {(byte) 0xFF, (byte) 0xFF, (byte) 0xFF}))
            .build();
    com.google.rpc.Status rpcStatus =
        com.google.rpc.Status.newBuilder()
            .setCode(com.google.rpc.Code.RESOURCE_EXHAUSTED_VALUE)
            .setMessage("Memory pushback")
            .addDetails(corruptAny)
            .build();
    corruptAnyTrailers.put(
        Metadata.Key.of("grpc-status-details-bin", Metadata.BINARY_BYTE_MARSHALLER),
        rpcStatus.toByteArray());
    SpannerException corruptAnyEx =
        SpannerExceptionFactory.newSpannerException(
            new StatusRuntimeException(status, corruptAnyTrailers));
    assertThat(corruptAnyEx.getErrorCode()).isEqualTo(ErrorCode.RESOURCE_EXHAUSTED);
    assertThat(corruptAnyEx.isRetryable()).isFalse();
    assertThat(corruptAnyEx.getRetryDelayInMillis()).isEqualTo(-1L);
  }

  @Test
  public void resourceExhaustedWithResourceInfoDoesNotReturnNotFound() {
    String[][] resourceCases =
        new String[][] {
          {
            SpannerExceptionFactory.SESSION_RESOURCE_TYPE,
            "projects/p/instances/i/databases/d/sessions/s"
          },
          {SpannerExceptionFactory.DATABASE_RESOURCE_TYPE, "projects/p/instances/i/databases/d"},
          {SpannerExceptionFactory.INSTANCE_RESOURCE_TYPE, "projects/p/instances/i"},
        };

    for (String[] resourceCase : resourceCases) {
      Metadata trailers = createResourceTypeMetadata(resourceCase[0], resourceCase[1]);
      SpannerException e =
          SpannerExceptionFactory.newSpannerException(
              Status.RESOURCE_EXHAUSTED
                  .withDescription("Quota exceeded")
                  .asRuntimeException(trailers));
      assertThat(e).isNotInstanceOf(ResourceNotFoundException.class);
      assertThat(e.getErrorCode()).isEqualTo(ErrorCode.RESOURCE_EXHAUSTED);
      assertThat(e.isRetryable()).isFalse();
      assertThat(e.getRetryDelayInMillis()).isEqualTo(-1L);
    }
  }

  @Test
  public void resourceExhaustedWithResourceInfoAndRetryInfoPreservesRetryability() {
    ResourceInfo resourceInfo =
        ResourceInfo.newBuilder()
            .setResourceType(SpannerExceptionFactory.DATABASE_RESOURCE_TYPE)
            .setResourceName("projects/p/instances/i/databases/d")
            .build();
    RetryInfo retryInfo =
        RetryInfo.newBuilder()
            .setRetryDelay(Duration.newBuilder().setSeconds(1L).setNanos(1_000_000))
            .build();

    // Carrier 1: grpc-status-details-bin containing both ResourceInfo and RetryInfo.
    com.google.rpc.Status rpcStatus =
        com.google.rpc.Status.newBuilder()
            .setCode(com.google.rpc.Code.RESOURCE_EXHAUSTED_VALUE)
            .setMessage("Memory pushback")
            .addDetails(Any.pack(resourceInfo))
            .addDetails(Any.pack(retryInfo))
            .build();
    Metadata detailsTrailers = new Metadata();
    detailsTrailers.put(
        Metadata.Key.of("grpc-status-details-bin", Metadata.BINARY_BYTE_MARSHALLER),
        rpcStatus.toByteArray());
    SpannerException detailsException =
        SpannerExceptionFactory.newSpannerException(
            Status.RESOURCE_EXHAUSTED
                .withDescription("Memory pushback")
                .asRuntimeException(detailsTrailers));
    assertThat(detailsException).isNotInstanceOf(ResourceNotFoundException.class);
    assertThat(detailsException.getErrorCode()).isEqualTo(ErrorCode.RESOURCE_EXHAUSTED);
    assertThat(detailsException.isRetryable()).isTrue();
    assertThat(detailsException.getRetryDelayInMillis()).isEqualTo(1001L);

    // Carrier 2: GAX ApiException wrapping a StatusRuntimeException with both trailers.
    Metadata metadataTrailers =
        createResourceTypeMetadata(
            SpannerExceptionFactory.DATABASE_RESOURCE_TYPE, "projects/p/instances/i/databases/d");
    metadataTrailers.put(ProtoUtils.keyForProto(RetryInfo.getDefaultInstance()), retryInfo);
    String message = "RESOURCE_EXHAUSTED: Memory pushback";
    SpannerException apiException =
        SpannerExceptionFactory.newSpannerException(
            ApiExceptionFactory.createException(
                message,
                Status.RESOURCE_EXHAUSTED
                    .withDescription(message)
                    .asRuntimeException(metadataTrailers),
                GrpcStatusCode.of(Code.RESOURCE_EXHAUSTED),
                false));
    assertThat(apiException).isNotInstanceOf(ResourceNotFoundException.class);
    assertThat(apiException.getErrorCode()).isEqualTo(ErrorCode.RESOURCE_EXHAUSTED);
    assertThat(apiException.isRetryable()).isTrue();
    assertThat(apiException.getRetryDelayInMillis()).isEqualTo(1001L);
  }

  @Test
  public void resourceExhaustedWithAdminQuotaErrorInfoReturnsAdminException() {
    Metadata.Key<ErrorInfo> errorInfoKey = ProtoUtils.keyForProto(ErrorInfo.getDefaultInstance());

    // Matching admin quota ErrorInfo (even when ResourceInfo is also attached) returns
    // AdminRequestsPerMinuteExceededException.
    Metadata matchingTrailers =
        createResourceTypeMetadata(
            SpannerExceptionFactory.DATABASE_RESOURCE_TYPE, "projects/p/instances/i/databases/d");
    matchingTrailers.put(
        errorInfoKey,
        ErrorInfo.newBuilder()
            .putMetadata(
                AdminRequestsPerMinuteExceededException.ADMIN_REQUESTS_LIMIT_KEY,
                AdminRequestsPerMinuteExceededException.ADMIN_REQUESTS_LIMIT_VALUE)
            .build());
    SpannerException adminException =
        SpannerExceptionFactory.newSpannerException(
            Status.RESOURCE_EXHAUSTED
                .withDescription("Admin requests per minute exceeded")
                .asRuntimeException(matchingTrailers));
    assertThat(adminException).isInstanceOf(AdminRequestsPerMinuteExceededException.class);
    assertThat(adminException.getErrorCode()).isEqualTo(ErrorCode.RESOURCE_EXHAUSTED);
    assertThat(adminException.isRetryable()).isTrue();

    // Non-matching ErrorInfo with ResourceInfo must return plain RESOURCE_EXHAUSTED, not NOT_FOUND.
    Metadata nonMatchingTrailers =
        createResourceTypeMetadata(
            SpannerExceptionFactory.DATABASE_RESOURCE_TYPE, "projects/p/instances/i/databases/d");
    nonMatchingTrailers.put(
        errorInfoKey,
        ErrorInfo.newBuilder()
            .putMetadata(
                AdminRequestsPerMinuteExceededException.ADMIN_REQUESTS_LIMIT_KEY, "OtherQuota")
            .build());
    SpannerException nonMatchingException =
        SpannerExceptionFactory.newSpannerException(
            Status.RESOURCE_EXHAUSTED
                .withDescription("Other quota exceeded")
                .asRuntimeException(nonMatchingTrailers));
    assertThat(nonMatchingException).isNotInstanceOf(AdminRequestsPerMinuteExceededException.class);
    assertThat(nonMatchingException).isNotInstanceOf(ResourceNotFoundException.class);
    assertThat(nonMatchingException.getErrorCode()).isEqualTo(ErrorCode.RESOURCE_EXHAUSTED);
  }

  @Test
  public void resourceExhaustedDoesNotFallThroughToInvalidArgument() {
    Metadata retryTrailers = new Metadata();
    retryTrailers.put(
        ProtoUtils.keyForProto(RetryInfo.getDefaultInstance()),
        RetryInfo.newBuilder()
            .setRetryDelay(Duration.newBuilder().setSeconds(1L).setNanos(1_000_000))
            .build());
    SpannerException mutationLimitMsgException =
        SpannerExceptionFactory.newSpannerException(
            Status.RESOURCE_EXHAUSTED
                .withDescription("Transaction resource limits exceeded")
                .asRuntimeException(retryTrailers));
    assertThat(mutationLimitMsgException)
        .isNotInstanceOf(TransactionMutationLimitExceededException.class);
    assertThat(mutationLimitMsgException.getErrorCode()).isEqualTo(ErrorCode.RESOURCE_EXHAUSTED);
    assertThat(mutationLimitMsgException.isRetryable()).isTrue();
    assertThat(mutationLimitMsgException.getRetryDelayInMillis()).isEqualTo(1001L);

    String sequenceKindMessage =
        "Please specify the sequence kind explicitly or set the database option"
            + " `default_sequence_kind`.";
    SpannerException sequenceKindException =
        SpannerExceptionFactory.newSpannerException(
            ApiExceptionFactory.createException(
                sequenceKindMessage,
                Status.RESOURCE_EXHAUSTED.withDescription(sequenceKindMessage).asRuntimeException(),
                GrpcStatusCode.of(Code.RESOURCE_EXHAUSTED),
                false));
    assertThat(sequenceKindException).isNotInstanceOf(MissingDefaultSequenceKindException.class);
    assertThat(sequenceKindException.getErrorCode()).isEqualTo(ErrorCode.RESOURCE_EXHAUSTED);
  }

  @Test
  public void notFoundDoesNotFallThroughToInvalidArgument() {
    // NOT_FOUND with no ResourceInfo and a mutation-limit message.
    SpannerException noResourceInfoMutationLimit =
        SpannerExceptionFactory.newSpannerException(
            Status.NOT_FOUND
                .withDescription("Transaction resource limits exceeded")
                .asRuntimeException());
    assertThat(noResourceInfoMutationLimit)
        .isNotInstanceOf(TransactionMutationLimitExceededException.class);
    assertThat(noResourceInfoMutationLimit.getErrorCode()).isEqualTo(ErrorCode.NOT_FOUND);

    // NOT_FOUND with an unrecognized ResourceInfo type and a mutation-limit message.
    Metadata unknownResourceTrailers =
        createResourceTypeMetadata(
            "type.googleapis.com/google.spanner.v1.Table",
            "projects/p/instances/i/databases/d/tables/t");
    SpannerException unknownResourceMutationLimit =
        SpannerExceptionFactory.newSpannerException(
            Status.NOT_FOUND
                .withDescription("Transaction resource limits exceeded")
                .asRuntimeException(unknownResourceTrailers));
    assertThat(unknownResourceMutationLimit)
        .isNotInstanceOf(TransactionMutationLimitExceededException.class);
    assertThat(unknownResourceMutationLimit).isNotInstanceOf(ResourceNotFoundException.class);
    assertThat(unknownResourceMutationLimit.getErrorCode()).isEqualTo(ErrorCode.NOT_FOUND);

    // NOT_FOUND ApiException carrying the missing-default-sequence-kind message.
    String sequenceKindMessage =
        "Please specify the sequence kind explicitly or set the database option"
            + " `default_sequence_kind`.";
    SpannerException sequenceKindNotFound =
        SpannerExceptionFactory.newSpannerException(
            ApiExceptionFactory.createException(
                sequenceKindMessage,
                Status.NOT_FOUND.withDescription(sequenceKindMessage).asRuntimeException(),
                GrpcStatusCode.of(Code.NOT_FOUND),
                false));
    assertThat(sequenceKindNotFound).isNotInstanceOf(MissingDefaultSequenceKindException.class);
    assertThat(sequenceKindNotFound.getErrorCode()).isEqualTo(ErrorCode.NOT_FOUND);
  }

  @Test
  public void invalidArgumentSubclassesAndFallback() {
    SpannerException mutationLimitException =
        SpannerExceptionFactory.newSpannerException(
            Status.INVALID_ARGUMENT
                .withDescription("Transaction resource limits exceeded")
                .asRuntimeException());
    assertThat(mutationLimitException)
        .isInstanceOf(TransactionMutationLimitExceededException.class);
    assertThat(mutationLimitException.getErrorCode()).isEqualTo(ErrorCode.INVALID_ARGUMENT);

    String sequenceKindMessage =
        "Please specify the sequence kind explicitly or set the database option"
            + " `default_sequence_kind`.";
    SpannerException sequenceKindException =
        SpannerExceptionFactory.newSpannerException(
            ApiExceptionFactory.createException(
                sequenceKindMessage,
                Status.INVALID_ARGUMENT.withDescription(sequenceKindMessage).asRuntimeException(),
                GrpcStatusCode.of(Code.INVALID_ARGUMENT),
                false));
    assertThat(sequenceKindException).isInstanceOf(MissingDefaultSequenceKindException.class);
    assertThat(sequenceKindException.getErrorCode()).isEqualTo(ErrorCode.INVALID_ARGUMENT);

    SpannerException genericInvalidArgument =
        SpannerExceptionFactory.newSpannerException(
            Status.INVALID_ARGUMENT.withDescription("Bad query syntax").asRuntimeException());
    assertThat(genericInvalidArgument)
        .isNotInstanceOf(TransactionMutationLimitExceededException.class);
    assertThat(genericInvalidArgument).isNotInstanceOf(MissingDefaultSequenceKindException.class);
    assertThat(genericInvalidArgument.getErrorCode()).isEqualTo(ErrorCode.INVALID_ARGUMENT);
  }
}

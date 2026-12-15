/*
 * Copyright 2023 Google LLC
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.google.showcase.v1beta1.it;

import static com.google.common.truth.Truth.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.google.api.gax.longrunning.OperationFuture;
import com.google.api.gax.retrying.RetrySettings;
import com.google.api.gax.rpc.ApiException;
import com.google.protobuf.Any;
import com.google.protobuf.Timestamp;
import com.google.rpc.Code;
import com.google.rpc.ErrorInfo;
import com.google.rpc.Status;
import com.google.showcase.v1beta1.EchoClient;
import com.google.showcase.v1beta1.WaitMetadata;
import com.google.showcase.v1beta1.WaitRequest;
import com.google.showcase.v1beta1.WaitResponse;
import com.google.showcase.v1beta1.it.util.TestClientInitializer;
import java.util.Base64;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.threeten.bp.Duration;
import org.threeten.bp.Instant;
import org.threeten.bp.temporal.ChronoUnit;

/**
 * For this test, we test a combination of various LRO RetrySettings and try to ensure that the
 * calls are polling correctly. Each test attempts to test the number of attempts done in each call.
 */
class ITLongRunningOperation {

  @Test
  void testGRPC_LROSuccessfulResponse_doesNotExceedTotalTimeout() throws Exception {
    RetrySettings initialUnaryRetrySettings =
        RetrySettings.newBuilder()
            .setInitialRpcTimeout(Duration.ofMillis(3000L))
            .setRpcTimeoutMultiplier(1.0)
            .setMaxRpcTimeout(Duration.ofMillis(3000L))
            .setTotalTimeout(Duration.ofMillis(3000L))
            .build();
    RetrySettings pollingRetrySettings =
        RetrySettings.newBuilder()
            .setInitialRetryDelay(Duration.ofMillis(3000L))
            .setRetryDelayMultiplier(2.0)
            .setMaxRetryDelay(Duration.ofMillis(5000L))
            .setTotalTimeout(Duration.ofMillis(10000L))
            .build();
    EchoClient grpcClient =
        TestClientInitializer.createGrpcEchoClientCustomWaitSettings(
            initialUnaryRetrySettings, pollingRetrySettings);
    try {
      long epochSecondsInFuture = Instant.now().plus(5, ChronoUnit.SECONDS).getEpochSecond();
      WaitRequest waitRequest =
          WaitRequest.newBuilder()
              .setSuccess(WaitResponse.newBuilder().setContent("gRPCWaitContent_5sDelay_noRetry"))
              .setEndTime(Timestamp.newBuilder().setSeconds(epochSecondsInFuture).build())
              .build();
      OperationFuture<WaitResponse, WaitMetadata> operationFuture =
          grpcClient.waitOperationCallable().futureCall(waitRequest);
      WaitResponse waitResponse = operationFuture.get();
      assertThat(waitResponse.getContent()).isEqualTo("gRPCWaitContent_5sDelay_noRetry");
      int attemptCount = operationFuture.getPollingFuture().getAttemptSettings().getAttemptCount();
      assertThat(attemptCount).isAtLeast(2);
    } finally {
      grpcClient.close();
      grpcClient.awaitTermination(
          TestClientInitializer.AWAIT_TERMINATION_SECONDS, TimeUnit.SECONDS);
    }
  }

  @Test
  void testHttpJson_LROSuccessfulResponse_doesNotExceedTotalTimeout() throws Exception {
    RetrySettings initialUnaryRetrySettings =
        RetrySettings.newBuilder()
            .setInitialRpcTimeout(Duration.ofMillis(3000L))
            .setRpcTimeoutMultiplier(1.0)
            .setMaxRpcTimeout(Duration.ofMillis(3000L))
            .setTotalTimeout(Duration.ofMillis(3000L))
            .build();
    RetrySettings pollingRetrySettings =
        RetrySettings.newBuilder()
            .setInitialRetryDelay(Duration.ofMillis(3000L))
            .setRetryDelayMultiplier(2.0)
            .setMaxRetryDelay(Duration.ofMillis(5000L))
            .setTotalTimeout(Duration.ofMillis(10000L))
            .build();
    EchoClient httpjsonClient =
        TestClientInitializer.createHttpJsonEchoClientCustomWaitSettings(
            initialUnaryRetrySettings, pollingRetrySettings);
    try {
      long epochSecondsInFuture = Instant.now().plus(5, ChronoUnit.SECONDS).getEpochSecond();
      WaitRequest waitRequest =
          buildHttpJsonWaitRequest(epochSecondsInFuture, "httpjsonWaitContent_5sDelay_noRetry", 2);
      OperationFuture<WaitResponse, WaitMetadata> operationFuture =
          httpjsonClient.waitOperationCallable().futureCall(waitRequest);
      WaitResponse waitResponse = operationFuture.get();
      assertThat(waitResponse.getContent()).isEqualTo("httpjsonWaitContent_5sDelay_noRetry");
      int attemptCount = operationFuture.getPollingFuture().getAttemptSettings().getAttemptCount();
      assertThat(attemptCount).isAtLeast(2);
    } finally {
      httpjsonClient.close();
      httpjsonClient.awaitTermination(
          TestClientInitializer.AWAIT_TERMINATION_SECONDS, TimeUnit.SECONDS);
    }
  }

  @Test
  void testGRPC_LROUnsuccessfulResponse_exceedsTotalTimeout_throwsDeadlineExceededException()
      throws Exception {
    RetrySettings initialUnaryRetrySettings =
        RetrySettings.newBuilder()
            .setInitialRpcTimeout(Duration.ofMillis(5000L))
            .setRpcTimeoutMultiplier(1.0)
            .setMaxRpcTimeout(Duration.ofMillis(5000L))
            .setTotalTimeout(Duration.ofMillis(5000L))
            .build();
    RetrySettings pollingRetrySettings =
        RetrySettings.newBuilder()
            .setInitialRetryDelay(Duration.ofMillis(1000L))
            .setRetryDelayMultiplier(2.0)
            .setMaxRetryDelay(Duration.ofMillis(3000L))
            .setTotalTimeout(Duration.ofMillis(5000L))
            .build();
    EchoClient grpcClient =
        TestClientInitializer.createGrpcEchoClientCustomWaitSettings(
            initialUnaryRetrySettings, pollingRetrySettings);
    try {
      WaitRequest waitRequest =
          WaitRequest.newBuilder()
              .setSuccess(WaitResponse.newBuilder().setContent("httpjsonWaitContent_10sDelay"))
              .setTtl(com.google.protobuf.Duration.newBuilder().setSeconds(10))
              .build();
      OperationFuture<WaitResponse, WaitMetadata> operationFuture =
          grpcClient.waitOperationCallable().futureCall(waitRequest);
      assertThrows(CancellationException.class, operationFuture::get);
      int attemptCount = operationFuture.getPollingFuture().getAttemptSettings().getAttemptCount();
      assertThat(attemptCount).isGreaterThan(1);
    } finally {
      grpcClient.close();
      grpcClient.awaitTermination(
          TestClientInitializer.AWAIT_TERMINATION_SECONDS, TimeUnit.SECONDS);
    }
  }

  @Test
  void testHttpJson_LROUnsuccessfulResponse_exceedsTotalTimeout_throwsDeadlineExceededException()
      throws Exception {
    RetrySettings initialUnaryRetrySettings =
        RetrySettings.newBuilder()
            .setInitialRpcTimeout(Duration.ofMillis(500L))
            .setRpcTimeoutMultiplier(1.0)
            .setMaxRpcTimeout(Duration.ofMillis(500L))
            .setTotalTimeout(Duration.ofMillis(500L))
            .build();
    RetrySettings pollingRetrySettings =
        RetrySettings.newBuilder()
            .setInitialRetryDelay(Duration.ofMillis(100L))
            .setRetryDelayMultiplier(2.0)
            .setMaxRetryDelay(Duration.ofMillis(500L))
            .setTotalTimeout(Duration.ofMillis(1000L))
            .build();
    EchoClient httpjsonClient =
        TestClientInitializer.createHttpJsonEchoClientCustomWaitSettings(
            initialUnaryRetrySettings, pollingRetrySettings);
    try {
      // Use a fixed far-future endTime (2099-01-01T00:00:00Z) instead of relative TTL so the
      // gapic-showcase server does not stamp wall-clock nanoseconds into the standard-Base64
      // operation name (which can produce "//" and cause HTTP/JSON URL path normalization to
      // return 404 Not Found).
      long farFutureEpochSeconds = 4_070_908_800L;
      WaitRequest waitRequest =
          buildHttpJsonWaitRequest(farFutureEpochSeconds, "httpjsonWaitContent_10sDelay", 0);
      OperationFuture<WaitResponse, WaitMetadata> operationFuture =
          httpjsonClient.waitOperationCallable().futureCall(waitRequest);
      assertThrows(CancellationException.class, operationFuture::get);
      int attemptCount = operationFuture.getPollingFuture().getAttemptSettings().getAttemptCount();
      assertThat(attemptCount).isGreaterThan(1);
    } finally {
      httpjsonClient.close();
      httpjsonClient.awaitTermination(
          TestClientInitializer.AWAIT_TERMINATION_SECONDS, TimeUnit.SECONDS);
    }
  }

  @Test
  void testGRPC_LROErrorResponse_propagatesErrorDetails() throws Exception {
    EchoClient grpcClient = TestClientInitializer.createGrpcEchoClient();
    try {
      ErrorInfo errorInfo =
          ErrorInfo.newBuilder().setReason("TEST_REASON").setDomain("googleapis.com").build();
      Status status =
          Status.newBuilder()
              .setCode(Code.ALREADY_EXISTS_VALUE)
              .setMessage("The resource already exists")
              .addDetails(Any.pack(errorInfo))
              .build();
      WaitRequest waitRequest = WaitRequest.newBuilder().setError(status).build();
      OperationFuture<WaitResponse, WaitMetadata> operationFuture =
          grpcClient.waitOperationCallable().futureCall(waitRequest);
      ExecutionException exception = assertThrows(ExecutionException.class, operationFuture::get);
      assertThat(exception.getCause()).isInstanceOf(ApiException.class);
      ApiException apiException = (ApiException) exception.getCause();

      // Verify that error details are successfully propagated
      assertThat(apiException.getErrorDetails()).isNotNull();
      assertThat(apiException.getErrorDetails().getErrorInfo()).isEqualTo(errorInfo);
    } finally {
      grpcClient.close();
      grpcClient.awaitTermination(
          TestClientInitializer.AWAIT_TERMINATION_SECONDS, TimeUnit.SECONDS);
    }
  }

  /**
   * Builds a {@link WaitRequest} with a zero-nanosecond {@code endTime}, advancing by up to {@code
   * maxOffsetSeconds} seconds if needed to avoid {@code "//"} in the standard Base64 encoding used
   * by gapic-showcase for LRO operation names.
   */
  private static WaitRequest buildHttpJsonWaitRequest(
      long baseEpochSeconds, String content, int maxOffsetSeconds) {
    WaitRequest request = null;
    for (int offset = 0; offset <= maxOffsetSeconds; offset++) {
      request =
          WaitRequest.newBuilder()
              .setSuccess(WaitResponse.newBuilder().setContent(content))
              .setEndTime(Timestamp.newBuilder().setSeconds(baseEpochSeconds + offset).build())
              .build();
      if (!Base64.getEncoder().encodeToString(request.toByteArray()).contains("//")) {
        return request;
      }
    }
    return request;
  }
}

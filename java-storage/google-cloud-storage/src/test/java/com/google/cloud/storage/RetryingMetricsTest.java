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

import static com.google.cloud.storage.StorageClientMetrics.KEY_ERROR_TYPE;
import static com.google.cloud.storage.StorageClientMetrics.KEY_GCP_CLIENT_METHOD;
import static com.google.cloud.storage.StorageClientMetrics.KEY_GCP_CLIENT_SERVICE;
import static com.google.cloud.storage.StorageClientMetrics.KEY_GCP_STORAGE_OPERATION;
import static com.google.cloud.storage.StorageClientMetrics.KEY_HTTP_RESPONSE_STATUS_CODE;
import static com.google.cloud.storage.StorageClientMetrics.KEY_RPC_METHOD;
import static com.google.cloud.storage.StorageClientMetrics.METRIC_GCP_CLIENT_REQUEST_DURATION;
import static com.google.cloud.storage.StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_ATTEMPTS;
import static com.google.cloud.storage.StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_ERRORS;
import static com.google.cloud.storage.StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_OPERATIONS;
import static com.google.cloud.storage.StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_RETRIES;
import static com.google.cloud.storage.StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_SERVER_UNREACHED;
import static com.google.cloud.storage.StorageErrorTypeMapper.STATUS_AUTHENTICATION_ERROR;
import static com.google.cloud.storage.StorageErrorTypeMapper.STATUS_CONNECTION_ERROR;
import static com.google.cloud.storage.StorageErrorTypeMapper.STATUS_DEADLINE_EXCEEDED;
import static com.google.cloud.storage.StorageErrorTypeMapper.STATUS_DNS_FAILURE;
import static com.google.cloud.storage.StorageErrorTypeMapper.STATUS_NOT_FOUND;
import static com.google.cloud.storage.StorageErrorTypeMapper.STATUS_OK;
import static com.google.cloud.storage.StorageErrorTypeMapper.STATUS_TIMEOUT;
import static com.google.cloud.storage.StorageErrorTypeMapper.STATUS_TLS_FAILURE;
import static com.google.cloud.storage.StorageErrorTypeMapper.STATUS_UNAVAILABLE;
import static com.google.cloud.storage.StorageErrorTypeMapper.STATUS_UNKNOWN;
import static com.google.common.truth.Truth.assertThat;
import static com.google.common.truth.Truth.assertWithMessage;
import static org.junit.Assert.assertThrows;

import com.google.api.client.http.HttpHeaders;
import com.google.api.client.http.HttpResponseException;
import com.google.api.client.http.HttpTransport;
import com.google.api.client.http.LowLevelHttpRequest;
import com.google.api.client.http.LowLevelHttpResponse;
import com.google.api.client.testing.http.MockHttpTransport;
import com.google.api.client.testing.http.MockLowLevelHttpRequest;
import com.google.api.client.testing.http.MockLowLevelHttpResponse;
import com.google.api.core.NanoClock;
import com.google.api.gax.grpc.GrpcCallContext;
import com.google.api.gax.retrying.RetrySettings;
import com.google.auth.ServiceAccountSigner.SigningException;
import com.google.cloud.NoCredentials;
import com.google.cloud.http.HttpTransportOptions;
import com.google.cloud.storage.Conversions.Decoder;
import com.google.cloud.storage.Retrying.DefaultRetrier;
import com.google.cloud.storage.Retrying.HttpRetrier;
import com.google.cloud.storage.Retrying.Retrier;
import com.google.cloud.storage.Retrying.RetrierWithAlg;
import com.google.cloud.storage.Retrying.RetryingDependencies;
import com.google.common.collect.ImmutableList;
import io.grpc.Status;
import io.grpc.StatusRuntimeException;
import io.opentelemetry.api.common.AttributeKey;
import io.opentelemetry.api.common.Attributes;
import io.opentelemetry.context.Context;
import io.opentelemetry.sdk.metrics.SdkMeterProvider;
import io.opentelemetry.sdk.metrics.data.HistogramPointData;
import io.opentelemetry.sdk.metrics.data.LongPointData;
import io.opentelemetry.sdk.metrics.data.MetricData;
import io.opentelemetry.sdk.testing.exporter.InMemoryMetricReader;
import java.io.IOException;
import java.net.ConnectException;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;
import java.time.Duration;
import java.util.Collection;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.UnaryOperator;
import javax.net.ssl.SSLException;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.junit.Before;
import org.junit.Test;

public final class RetryingMetricsTest {

  private static final RetrySettings RETRY_SETTINGS =
      RetrySettings.newBuilder()
          .setMaxAttempts(3)
          .setInitialRetryDelayDuration(Duration.ofMillis(10))
          .setMaxRetryDelayDuration(Duration.ofMillis(50))
          .setRetryDelayMultiplier(1.0)
          .build();

  private InMemoryMetricReader reader;
  private SdkMeterProvider provider;
  private StorageClientMetrics metrics;
  private RetryingDependencies deps;
  private Retrier baseRetrier;
  private RetrierWithAlg alwaysRetrier;
  private RetrierWithAlg neverRetrier;
  @Nullable private Collection<MetricData> collected;

  @Before
  public void setUp() {
    reader = InMemoryMetricReader.create();
    provider = SdkMeterProvider.builder().registerMetricReader(reader).build();
    metrics = StorageClientMetrics.create(provider, true, false);
    deps = RetryingDependencies.simple(NanoClock.getDefaultClock(), RETRY_SETTINGS);
    baseRetrier = new DefaultRetrier(UnaryOperator.identity(), deps, metrics);
    alwaysRetrier = baseRetrier.withAlg(Retrying.alwaysRetry());
    neverRetrier = baseRetrier.withAlg(Retrying.neverRetry());
    collected = null;
  }

  @Test
  public void successfulCallOnFirstAttempt_recordsExpectedMetrics() {
    String result =
        alwaysRetrier.run(
            () -> "success", Decoder.identity(), StorageMetricsContext.create("GetObject"));
    assertThat(result).isEqualTo("success");
    assertOutcomeMetrics(STATUS_OK, 1L, 0L);
    assertThat(getCounterValue(collect(), METRIC_GCP_STORAGE_CLIENT_RETRIES)).isEqualTo(0L);
    assertThat(assertDuration(STATUS_OK).getAttributes().get(KEY_GCP_CLIENT_SERVICE))
        .isEqualTo("storage");
  }

  @Test
  public void retriedCallSuccessOnThirdAttempt_recordsAttemptsAndErrors() {
    AtomicInteger attemptCounter = new AtomicInteger(0);
    String result =
        alwaysRetrier.run(
            () -> {
              int count = attemptCounter.incrementAndGet();
              if (count < 3) {
                throw new StorageException(503, "Service Unavailable attempt " + count);
              }
              return "recovered";
            },
            Decoder.identity(),
            StorageMetricsContext.create("GetObject"));

    assertThat(result).isEqualTo("recovered");
    assertThat(attemptCounter.get()).isEqualTo(3);
    assertOutcomeMetrics(STATUS_OK, 3L, 2L);
    assertAttr(METRIC_GCP_STORAGE_CLIENT_ERRORS, KEY_ERROR_TYPE, STATUS_UNAVAILABLE, 2L);
    assertAttr(METRIC_GCP_STORAGE_CLIENT_RETRIES, KEY_ERROR_TYPE, STATUS_UNAVAILABLE, 2L);
    assertDuration(STATUS_OK);
  }

  @Test
  public void decoderThrowsException_recordsOnlyAttemptFailureNotSuccess() {
    StorageException se =
        assertThrows(
            StorageException.class,
            () ->
                neverRetrier.run(
                    () -> "raw-response",
                    raw -> {
                      throw new IllegalArgumentException("decode failed: " + raw);
                    },
                    StorageMetricsContext.create("GetObject")));

    assertThat(se.getCause()).isInstanceOf(IllegalArgumentException.class);
    assertOutcomeMetrics(STATUS_UNKNOWN, 1L, 1L);
    assertAttr(METRIC_GCP_STORAGE_CLIENT_ATTEMPTS, KEY_ERROR_TYPE, STATUS_OK, 0L);
    assertAttr(METRIC_GCP_STORAGE_CLIENT_ATTEMPTS, KEY_ERROR_TYPE, STATUS_UNKNOWN, 1L);
    assertAttr(METRIC_GCP_STORAGE_CLIENT_ERRORS, KEY_ERROR_TYPE, STATUS_UNKNOWN, 1L);
    assertDuration(STATUS_UNKNOWN);
  }

  @Test
  public void terminalFailureAllAttemptsFail_recordsExhaustedRetries() {
    AtomicInteger attemptCounter = new AtomicInteger(0);
    StorageException se =
        assertThrows(
            StorageException.class,
            () ->
                alwaysRetrier.run(
                    () -> {
                      int count = attemptCounter.incrementAndGet();
                      throw new StorageException(503, "Permanent failure attempt " + count);
                    },
                    Decoder.identity(),
                    StorageMetricsContext.create("GetObject")));

    assertThat(attemptCounter.get()).isEqualTo(3);
    assertThat(se.getCode()).isEqualTo(503);
    assertOutcomeMetrics(STATUS_UNAVAILABLE, 3L, 3L);
    assertAttr(METRIC_GCP_STORAGE_CLIENT_ERRORS, KEY_ERROR_TYPE, STATUS_UNAVAILABLE, 3L);
    assertAttr(METRIC_GCP_STORAGE_CLIENT_RETRIES, KEY_ERROR_TYPE, STATUS_UNAVAILABLE, 2L);
    assertDuration(STATUS_UNAVAILABLE);
  }

  @Test
  public void metricsDisabled_recordsNoMetrics() {
    assertRetriedCallRecordsNoMetrics(
        new DefaultRetrier(
                UnaryOperator.identity(), deps, StorageClientMetrics.create(provider, false, false))
            .withAlg(Retrying.alwaysRetry(), StorageMetricsContext.create("GetObject")),
        "no-op metrics");
  }

  @Test
  public void nullMetrics_executesWithoutRecording() {
    assertRetriedCallRecordsNoMetrics(
        new DefaultRetrier(UnaryOperator.identity(), deps, null)
            .withAlg(Retrying.alwaysRetry(), StorageMetricsContext.create("GetObject")),
        "null-metrics");
  }

  @Test
  public void callingRunWithoutMetricsContext_whenMetricsEnabled_recordsNoMetrics() {
    assertRetriedCallRecordsNoMetrics(alwaysRetrier, "no-context");
  }

  @Test
  public void httpStorageOptions_createRetrier_wiresMetricsWhenEnabled() {
    assertCreateRetrierWiresMetricsWhenEnabled(
        HttpStorageOptions.newBuilder()
            .setMeterProvider(provider)
            .setEnableOtelMetrics(true)
            .build());
  }

  @Test
  public void httpStorageOptions_createRetrier_noMetricsWhenDisabled() {
    assertCreateRetrierNoMetricsWhenDisabled(
        HttpStorageOptions.newBuilder()
            .setMeterProvider(provider)
            .setEnableOtelMetrics(false)
            .build());
  }

  @Test
  public void grpcStorageOptions_createRetrier_wiresMetricsWhenEnabled() {
    assertCreateRetrierWiresMetricsWhenEnabled(
        GrpcStorageOptions.newBuilder()
            .setMeterProvider(provider)
            .setEnableOtelMetrics(true)
            .build());
  }

  @Test
  public void grpcStorageOptions_createRetrier_noMetricsWhenDisabled() {
    assertCreateRetrierNoMetricsWhenDisabled(
        GrpcStorageOptions.newBuilder()
            .setMeterProvider(provider)
            .setEnableOtelMetrics(false)
            .build());
  }

  @Test
  public void nonRetryableError_singleAttemptTerminalFailure_recordsErrorAndTerminalOperation() {
    StorageException se =
        assertThrows(
            StorageException.class,
            () ->
                neverRetrier.run(
                    () -> {
                      throw new StorageException(404, "Not Found");
                    },
                    Decoder.identity(),
                    StorageMetricsContext.create("GetObject")));

    assertThat(se.getCode()).isEqualTo(404);
    assertOutcomeMetrics(STATUS_NOT_FOUND, 1L, 1L);
    assertAttr(METRIC_GCP_STORAGE_CLIENT_ERRORS, KEY_ERROR_TYPE, STATUS_NOT_FOUND, 1L);
    assertThat(getCounterValue(collect(), METRIC_GCP_STORAGE_CLIENT_RETRIES)).isEqualTo(0L);
    assertDuration(STATUS_NOT_FOUND);
  }

  @Test
  public void recordAttemptError_specificExceptions_mappedToCanonicalTypes() {
    AtomicInteger attemptCounter = new AtomicInteger(0);
    StorageException se =
        assertThrows(
            StorageException.class,
            () ->
                alwaysRetrier.run(
                    () -> {
                      int count = attemptCounter.incrementAndGet();
                      if (count == 1) {
                        throw new StatusRuntimeException(Status.DEADLINE_EXCEEDED);
                      } else if (count == 2) {
                        throw new SocketTimeoutException("Read timed out");
                      } else {
                        throw new UnknownHostException("storage.googleapis.com");
                      }
                    },
                    Decoder.identity(),
                    StorageMetricsContext.create("GetObject")));

    assertThat(attemptCounter.get()).isEqualTo(3);
    assertThat(se).isNotNull();
    assertOutcomeMetrics(STATUS_DNS_FAILURE, 3L, 3L);
    assertAttr(METRIC_GCP_STORAGE_CLIENT_ERRORS, KEY_ERROR_TYPE, STATUS_DEADLINE_EXCEEDED, 1L);
    assertAttr(METRIC_GCP_STORAGE_CLIENT_ERRORS, KEY_ERROR_TYPE, STATUS_TIMEOUT, 1L);
    assertAttr(METRIC_GCP_STORAGE_CLIENT_ERRORS, KEY_ERROR_TYPE, STATUS_DNS_FAILURE, 1L);
    assertAttr(METRIC_GCP_STORAGE_CLIENT_RETRIES, KEY_ERROR_TYPE, STATUS_DEADLINE_EXCEEDED, 1L);
    assertAttr(METRIC_GCP_STORAGE_CLIENT_RETRIES, KEY_ERROR_TYPE, STATUS_TIMEOUT, 1L);
    assertAttr(METRIC_GCP_STORAGE_CLIENT_RETRIES, KEY_ERROR_TYPE, STATUS_DNS_FAILURE, 0L);
  }

  @Test
  public void illegalArgumentException_parsingFailure_recordedAndRethrown() {
    StorageException se =
        assertThrows(
            StorageException.class,
            () ->
                neverRetrier.run(
                    () -> {
                      throw new IllegalArgumentException("malformed json response");
                    },
                    Decoder.identity(),
                    StorageMetricsContext.create("GetObject")));

    assertThat(se.getCause()).isInstanceOf(IllegalArgumentException.class);
    assertThat(se.getCause()).hasMessageThat().contains("malformed json response");
    assertOutcomeMetrics(STATUS_UNKNOWN, 1L, 1L);
    assertAttr(METRIC_GCP_STORAGE_CLIENT_ERRORS, KEY_ERROR_TYPE, STATUS_UNKNOWN, 1L);
  }

  @Test
  public void run_withCustomMetricsContext_recordsSpecificOperationAttribute() {
    StorageMetricsContext customContext = StorageMetricsContext.create("GetObject");
    String result =
        baseRetrier.run(
            Retrying.neverRetry(), () -> "custom-op-result", Decoder.identity(), customContext);
    assertThat(result).isEqualTo("custom-op-result");

    assertAttr(METRIC_GCP_STORAGE_CLIENT_OPERATIONS, KEY_GCP_STORAGE_OPERATION, "GetObject", 1L);
    assertAttr(METRIC_GCP_STORAGE_CLIENT_OPERATIONS, KEY_GCP_CLIENT_METHOD, "GetObject", 1L);
    assertAttr(METRIC_GCP_STORAGE_CLIENT_OPERATIONS, KEY_RPC_METHOD, "GetObject", 0L);

    HistogramPointData durationPoint = assertDuration(STATUS_OK);
    assertThat(durationPoint.getAttributes().get(KEY_GCP_STORAGE_OPERATION)).isEqualTo("GetObject");
    assertThat(durationPoint.getAttributes().get(KEY_GCP_CLIENT_METHOD)).isEqualTo("GetObject");
    assertThat(durationPoint.getAttributes().get(KEY_RPC_METHOD))
        .isEqualTo("google.storage.v2.Storage/GetObject");

    assertAttr(METRIC_GCP_STORAGE_CLIENT_ATTEMPTS, KEY_GCP_STORAGE_OPERATION, "GetObject", 1L);
    assertAttr(METRIC_GCP_STORAGE_CLIENT_ATTEMPTS, KEY_RPC_METHOD, "GetObject", 0L);
  }

  @Test
  public void withAlg_withCustomMetricsContext_propagatesContext() {
    StorageMetricsContext customContext = StorageMetricsContext.create("GetObject");
    String result = neverRetrier.run(() -> "custom-op-result", Decoder.identity(), customContext);
    assertThat(result).isEqualTo("custom-op-result");

    assertAttr(METRIC_GCP_STORAGE_CLIENT_OPERATIONS, KEY_GCP_STORAGE_OPERATION, "GetObject", 1L);
    assertAttr(METRIC_GCP_STORAGE_CLIENT_ATTEMPTS, KEY_GCP_STORAGE_OPERATION, "GetObject", 1L);
  }

  @Test
  public void newCallContext_attachesMetricsContext() {
    StorageMetricsContext customContext = StorageMetricsContext.create("GetObject");
    GrpcCallContext callContext = Retrying.newCallContext(customContext);
    assertThat(StorageMetricsContext.from(callContext)).isSameInstanceAs(customContext);
    assertThat(StorageMetricsContext.from(Retrying.newCallContext(null))).isNull();
  }

  @Test
  public void run_withCustomMetricsContext_recordsOperationOnRetriesAndErrors() {
    StorageMetricsContext customContext = StorageMetricsContext.create("GetObject");
    AtomicInteger attempts = new AtomicInteger(0);
    String result =
        baseRetrier.run(
            Retrying.alwaysRetry(),
            () -> {
              if (attempts.incrementAndGet() < 2) {
                throw new StorageException(503, "Unavailable");
              }
              return "recovered";
            },
            Decoder.identity(),
            customContext);
    assertThat(result).isEqualTo("recovered");

    assertAttr(METRIC_GCP_STORAGE_CLIENT_ATTEMPTS, KEY_GCP_STORAGE_OPERATION, "GetObject", 2L);
    assertAttr(METRIC_GCP_STORAGE_CLIENT_ATTEMPTS, KEY_RPC_METHOD, "GetObject", 0L);
    assertAttr(METRIC_GCP_STORAGE_CLIENT_ERRORS, KEY_GCP_STORAGE_OPERATION, "GetObject", 1L);
    assertAttr(METRIC_GCP_STORAGE_CLIENT_ERRORS, KEY_RPC_METHOD, "GetObject", 0L);
  }

  @Test
  public void run_withCustomMetricsContext_propagatesOtelContextScope() {
    Context initialContext = Context.current();

    for (Retrier retrier : ImmutableList.of(baseRetrier, Retrier.attemptOnce())) {
      StorageMetricsContext customContext = StorageMetricsContext.create("GetObject");
      AtomicReference<Context> observedContext = new AtomicReference<>();

      retrier.run(
          Retrying.neverRetry(),
          () -> {
            observedContext.set(Context.current());
            return "ok";
          },
          Decoder.identity(),
          customContext);

      assertRanInScope(retrier, observedContext.get(), customContext, initialContext);
    }
  }

  @Test
  public void run_withCustomMetricsContextOnFailure_restoresOtelContextScope() {
    Context initialContext = Context.current();

    for (Retrier retrier : ImmutableList.of(baseRetrier, Retrier.attemptOnce())) {
      StorageMetricsContext customContext = StorageMetricsContext.create("GetObject");
      AtomicReference<Context> observedOnFailure = new AtomicReference<>();

      assertThrows(
          StorageException.class,
          () ->
              retrier.run(
                  Retrying.neverRetry(),
                  () -> {
                    observedOnFailure.set(Context.current());
                    throw new StorageException(503, "Unavailable");
                  },
                  Decoder.identity(),
                  customContext));

      assertRanInScope(retrier, observedOnFailure.get(), customContext, initialContext);
    }
  }

  @Test
  public void withAlg_withMultiStepMetricsContext_runTwoArgs_recordsAttemptsAndErrors() {
    StorageMetricsContext multiContext = StorageMetricsContext.createForMultiStep("MultiStepOp");
    RetrierWithAlg retrier = baseRetrier.withAlg(Retrying.alwaysRetry(), multiContext);
    AtomicInteger attempts = new AtomicInteger(0);

    String result =
        retrier.run(
            () -> {
              if (attempts.incrementAndGet() < 2) {
                throw new StorageException(503, "Unavailable");
              }
              return "recovered";
            },
            Decoder.identity());

    assertThat(result).isEqualTo("recovered");
    assertThat(attempts.get()).isEqualTo(2);
    assertThat(getCounterValue(collect(), METRIC_GCP_STORAGE_CLIENT_OPERATIONS)).isEqualTo(0L);
    assertThat(getCounterValue(collect(), METRIC_GCP_STORAGE_CLIENT_ATTEMPTS)).isEqualTo(2L);
    assertThat(getCounterValue(collect(), METRIC_GCP_STORAGE_CLIENT_ERRORS)).isEqualTo(1L);
    assertAttr(METRIC_GCP_STORAGE_CLIENT_ATTEMPTS, KEY_GCP_STORAGE_OPERATION, "MultiStepOp", 2L);
    assertAttr(METRIC_GCP_STORAGE_CLIENT_ERRORS, KEY_GCP_STORAGE_OPERATION, "MultiStepOp", 1L);

    multiContext.recordOperation(metrics, null);
    collected = null;
    assertOutcomeMetrics(STATUS_OK, 2L, 1L);
    assertDuration(STATUS_OK);
  }

  @Test
  public void withAlg_withMultiStepMetricsContext_runThreeArgs_recordsAttemptsAndErrors() {
    StorageMetricsContext multiContext = StorageMetricsContext.createForMultiStep("MultiStepOp");
    RetrierWithAlg retrier = baseRetrier.withAlg(Retrying.neverRetry(), multiContext);
    AtomicInteger attempts = new AtomicInteger(0);

    String result =
        retrier.run(
            Retrying.alwaysRetry(),
            () -> {
              if (attempts.incrementAndGet() < 2) {
                throw new StorageException(503, "Unavailable");
              }
              return "recovered";
            },
            Decoder.identity());

    assertThat(result).isEqualTo("recovered");
    assertThat(attempts.get()).isEqualTo(2);
    assertThat(getCounterValue(collect(), METRIC_GCP_STORAGE_CLIENT_OPERATIONS)).isEqualTo(0L);
    assertThat(getCounterValue(collect(), METRIC_GCP_STORAGE_CLIENT_ATTEMPTS)).isEqualTo(2L);
    assertThat(getCounterValue(collect(), METRIC_GCP_STORAGE_CLIENT_ERRORS)).isEqualTo(1L);
    assertAttr(METRIC_GCP_STORAGE_CLIENT_ATTEMPTS, KEY_GCP_STORAGE_OPERATION, "MultiStepOp", 2L);
    assertAttr(METRIC_GCP_STORAGE_CLIENT_ERRORS, KEY_GCP_STORAGE_OPERATION, "MultiStepOp", 1L);

    multiContext.recordOperation(metrics, null);
    collected = null;
    assertOutcomeMetrics(STATUS_OK, 2L, 1L);
    assertDuration(STATUS_OK);
  }

  @Test
  public void withMetricsContext_runThreeArgs_recordsAttemptsAndErrors() {
    StorageMetricsContext multiContext = StorageMetricsContext.createForMultiStep("MultiStepOp");
    Retrier contextBoundRetrier = baseRetrier.withMetricsContext(multiContext);
    AtomicInteger attempts = new AtomicInteger(0);

    String result =
        contextBoundRetrier.run(
            Retrying.alwaysRetry(),
            () -> {
              if (attempts.incrementAndGet() < 2) {
                throw new StorageException(503, "Unavailable");
              }
              return "recovered";
            },
            Decoder.identity());

    assertThat(result).isEqualTo("recovered");
    assertThat(attempts.get()).isEqualTo(2);
    assertThat(getCounterValue(collect(), METRIC_GCP_STORAGE_CLIENT_OPERATIONS)).isEqualTo(0L);
    assertThat(getCounterValue(collect(), METRIC_GCP_STORAGE_CLIENT_ATTEMPTS)).isEqualTo(2L);
    assertThat(getCounterValue(collect(), METRIC_GCP_STORAGE_CLIENT_ERRORS)).isEqualTo(1L);
    assertAttr(METRIC_GCP_STORAGE_CLIENT_ATTEMPTS, KEY_GCP_STORAGE_OPERATION, "MultiStepOp", 2L);
    assertAttr(METRIC_GCP_STORAGE_CLIENT_ERRORS, KEY_GCP_STORAGE_OPERATION, "MultiStepOp", 1L);

    multiContext.recordOperation(metrics, null);
    collected = null;
    assertOutcomeMetrics(STATUS_OK, 2L, 1L);
    assertDuration(STATUS_OK);
  }

  @Test
  public void withMetricsContext_withAlg_runTwoArgs_recordsAttemptsAndErrors() {
    StorageMetricsContext multiContext = StorageMetricsContext.createForMultiStep("MultiStepOp");
    Retrier contextBoundRetrier = baseRetrier.withMetricsContext(multiContext);
    RetrierWithAlg retrierWithAlg = contextBoundRetrier.withAlg(Retrying.alwaysRetry());
    AtomicInteger attempts = new AtomicInteger(0);

    String result =
        retrierWithAlg.run(
            () -> {
              if (attempts.incrementAndGet() < 2) {
                throw new StorageException(503, "Unavailable");
              }
              return "recovered";
            },
            Decoder.identity());

    assertThat(result).isEqualTo("recovered");
    assertThat(attempts.get()).isEqualTo(2);
    assertThat(getCounterValue(collect(), METRIC_GCP_STORAGE_CLIENT_OPERATIONS)).isEqualTo(0L);
    assertThat(getCounterValue(collect(), METRIC_GCP_STORAGE_CLIENT_ATTEMPTS)).isEqualTo(2L);
    assertThat(getCounterValue(collect(), METRIC_GCP_STORAGE_CLIENT_ERRORS)).isEqualTo(1L);
    assertAttr(METRIC_GCP_STORAGE_CLIENT_ATTEMPTS, KEY_GCP_STORAGE_OPERATION, "MultiStepOp", 2L);
    assertAttr(METRIC_GCP_STORAGE_CLIENT_ERRORS, KEY_GCP_STORAGE_OPERATION, "MultiStepOp", 1L);

    multiContext.recordOperation(metrics, null);
    collected = null;
    assertOutcomeMetrics(STATUS_OK, 2L, 1L);
    assertDuration(STATUS_OK);
  }

  @Test
  public void getMetricsContext_delegatesThroughWrappedRetriers() {
    StorageMetricsContext ctx = metrics.createContext("GetObject");
    Retrier bound = baseRetrier.withMetricsContext(ctx);
    assertThat(bound.getMetricsContext()).isSameInstanceAs(ctx);
    assertThat(bound.withAlg(Retrying.alwaysRetry()).getMetricsContext()).isSameInstanceAs(ctx);
    assertThat(new HttpRetrier(bound).getMetricsContext()).isSameInstanceAs(ctx);
    assertThat(new HttpRetrier(bound).withAlg(Retrying.alwaysRetry()).getMetricsContext())
        .isSameInstanceAs(ctx);
    assertThat(Retrier.attemptOnce().getMetricsContext()).isNull();
  }

  @Test
  public void runDeferredAttemptSuccess_recordsFailedAttemptsButNotOkAttempt() {
    AtomicInteger attemptCounter = new AtomicInteger(0);
    Retrier retrier =
        new HttpRetrier(baseRetrier)
            .withMetricsContext(metrics.createMultiStepContext("ReadObject"))
            .withAlg(Retrying.alwaysRetry());
    String result =
        retrier.runDeferredAttemptSuccess(
            Retrying.alwaysRetry(),
            () -> {
              if (attemptCounter.incrementAndGet() == 1) {
                throw new StorageException(503, "Unavailable");
              }
              return "opened";
            },
            Decoder.identity());

    assertThat(result).isEqualTo("opened");
    assertAttr(METRIC_GCP_STORAGE_CLIENT_ATTEMPTS, KEY_ERROR_TYPE, STATUS_UNAVAILABLE, 1L);
    assertAttr(METRIC_GCP_STORAGE_CLIENT_ATTEMPTS, KEY_ERROR_TYPE, STATUS_OK, 0L);
    assertAttr(METRIC_GCP_STORAGE_CLIENT_ERRORS, KEY_ERROR_TYPE, STATUS_UNAVAILABLE, 1L);
    assertAttr(METRIC_GCP_STORAGE_CLIENT_RETRIES, KEY_ERROR_TYPE, STATUS_UNAVAILABLE, 1L);
    assertAttr(METRIC_GCP_STORAGE_CLIENT_OPERATIONS, KEY_GCP_STORAGE_OPERATION, "ReadObject", 0L);
  }

  @Test
  public void grpcRetry_withDirectPath_recordsExactRetryAttributes() {
    assertRetryRecordsExactAttributes(
        createGrpcOptionsBuilder().build(),
        StorageClientMetrics.NETWORK_PATH_DIRECTPATH,
        "grpc",
        StorageClientMetrics.NETWORK_PATH_DIRECTPATH);
  }

  @Test
  public void grpcRetry_withoutNetworkPath_recordsUnknownNetworkPath() {
    assertRetryRecordsExactAttributes(
        createGrpcOptionsBuilder().build(),
        null,
        "grpc",
        StorageClientMetrics.NETWORK_PATH_UNKNOWN);
  }

  @Test
  public void httpRetry_withoutNetworkPath_recordsCloudPath() {
    assertRetryRecordsExactAttributes(
        createHttpOptionsBuilder().build(),
        null,
        "http",
        StorageClientMetrics.NETWORK_PATH_CLOUDPATH);
  }

  @Test
  public void grpcRetrier_preServerIoException_doesNotRecordServerUnreached() {
    GrpcStorageOptions options = createGrpcOptionsBuilder().build();
    StorageMetricsContext ctx = options.getStorageClientMetrics().createContext("GetObject");
    assertThrows(
        StorageException.class,
        () ->
            options
                .createRetrier()
                .run(
                    Retrying.neverRetry(),
                    () -> {
                      throw StorageException.translate(new ConnectException("connection refused"));
                    },
                    Decoder.identity(),
                    ctx));

    assertAttr(METRIC_GCP_STORAGE_CLIENT_ERRORS, KEY_ERROR_TYPE, STATUS_CONNECTION_ERROR, 1L);
    assertThat(findMetric(collect(), METRIC_GCP_STORAGE_CLIENT_SERVER_UNREACHED)).isNull();
  }

  @Test
  public void httpRetrier_preServerIoExceptions_recordsServerUnreachedWithSpecificErrorTypes() {
    HttpStorageOptions httpOptions = createHttpOptionsBuilder().build();
    Retrier httpRetrier = httpOptions.createRetrier();
    StorageMetricsContext ctx = httpOptions.getStorageClientMetrics().createContext("GetObject");

    AtomicInteger attempts = new AtomicInteger(0);
    String result =
        httpRetrier.run(
            Retrying.alwaysRetry(),
            () -> {
              int attempt = attempts.incrementAndGet();
              if (attempt == 1) {
                throw StorageException.translate(
                    new UnknownHostException("storage.googleapis.com"));
              } else if (attempt == 2) {
                throw StorageException.translate(new SSLException("handshake failed"));
              }
              return "recovered";
            },
            Decoder.identity(),
            ctx);
    assertThat(result).isEqualTo("recovered");

    StorageMetricsContext connCtx =
        httpOptions.getStorageClientMetrics().createContext("GetObject");
    assertThrows(
        StorageException.class,
        () ->
            httpRetrier.run(
                Retrying.neverRetry(),
                () -> {
                  throw StorageException.translate(new ConnectException("connection refused"));
                },
                Decoder.identity(),
                connCtx));

    assertThat(getCounterValue(collect(), METRIC_GCP_STORAGE_CLIENT_SERVER_UNREACHED))
        .isEqualTo(3L);
    assertAttr(METRIC_GCP_STORAGE_CLIENT_SERVER_UNREACHED, KEY_ERROR_TYPE, STATUS_DNS_FAILURE, 1L);
    assertAttr(METRIC_GCP_STORAGE_CLIENT_SERVER_UNREACHED, KEY_ERROR_TYPE, STATUS_TLS_FAILURE, 1L);
    assertAttr(
        METRIC_GCP_STORAGE_CLIENT_SERVER_UNREACHED, KEY_ERROR_TYPE, STATUS_CONNECTION_ERROR, 1L);
  }

  @Test
  public void httpRetrier_socketTimeoutException_doesNotRecordServerUnreached() {
    HttpStorageOptions httpOptions = createHttpOptionsBuilder().build();
    StorageMetricsContext ctx = httpOptions.getStorageClientMetrics().createContext("GetObject");

    assertThrows(
        StorageException.class,
        () ->
            httpOptions
                .createRetrier()
                .run(
                    Retrying.neverRetry(),
                    () -> {
                      throw StorageException.translate(
                          new SocketTimeoutException("Read timed out"));
                    },
                    Decoder.identity(),
                    ctx));

    assertAttr(METRIC_GCP_STORAGE_CLIENT_ERRORS, KEY_ERROR_TYPE, STATUS_TIMEOUT, 1L);
    assertThat(findMetric(collect(), METRIC_GCP_STORAGE_CLIENT_SERVER_UNREACHED)).isNull();
  }

  @Test
  public void httpRetrier_ioExceptionAfterHttpResponseReceived_doesNotRecordServerUnreached() {
    HttpStorageOptions httpOptions = createHttpOptionsBuilder().build();
    StorageMetricsContext ctx = httpOptions.getStorageClientMetrics().createContext("GetObject");

    assertThrows(
        StorageException.class,
        () ->
            httpOptions
                .createRetrier()
                .run(
                    Retrying.neverRetry(),
                    () -> {
                      ctx.markHttpResponseReceived();
                      throw StorageException.translate(new IOException("Premature EOF"));
                    },
                    Decoder.identity(),
                    ctx));

    assertAttr(METRIC_GCP_STORAGE_CLIENT_ERRORS, KEY_ERROR_TYPE, STATUS_CONNECTION_ERROR, 1L);
    assertThat(findMetric(collect(), METRIC_GCP_STORAGE_CLIENT_SERVER_UNREACHED)).isNull();
  }

  @Test
  public void httpRetrier_authExceptionWrappingHttpResponseException_recordsServerUnreached() {
    HttpStorageOptions httpOptions = createHttpOptionsBuilder().build();
    StorageMetricsContext ctx = httpOptions.getStorageClientMetrics().createContext("GetObject");
    HttpResponseException tokenEndpointError =
        new HttpResponseException.Builder(503, "Token Unavailable", new HttpHeaders()).build();

    assertThrows(
        StorageException.class,
        () ->
            httpOptions
                .createRetrier()
                .run(
                    Retrying.neverRetry(),
                    () -> {
                      throw new StorageException(
                          0,
                          "Token refresh failed",
                          new SigningException("Token endpoint failed", tokenEndpointError));
                    },
                    Decoder.identity(),
                    ctx));

    assertAttr(
        METRIC_GCP_STORAGE_CLIENT_SERVER_UNREACHED,
        KEY_ERROR_TYPE,
        STATUS_AUTHENTICATION_ERROR,
        1L);
    MetricData attemptsMetric = findMetric(collect(), METRIC_GCP_STORAGE_CLIENT_ATTEMPTS);
    assertThat(attemptsMetric).isNotNull();
    assertThat(attemptsMetric.getLongSumData().getPoints()).hasSize(1);
    LongPointData attemptPoint = attemptsMetric.getLongSumData().getPoints().iterator().next();
    assertThat(attemptPoint.getAttributes().get(KEY_ERROR_TYPE))
        .isEqualTo(STATUS_AUTHENTICATION_ERROR);
    assertThat(attemptPoint.getAttributes().get(KEY_HTTP_RESPONSE_STATUS_CODE)).isEqualTo(0L);
  }

  @Test
  public void
      httpRetrier_attempt1ResponseFollowedByAttempt2PreConnectFailure_recordsServerUnreached()
          throws Exception {
    AtomicInteger attempt = new AtomicInteger(0);
    HttpTransport transport =
        new MockHttpTransport() {
          @Override
          public LowLevelHttpRequest buildRequest(String method, String url) {
            return new MockLowLevelHttpRequest() {
              @Override
              public LowLevelHttpResponse execute() throws IOException {
                int current = attempt.incrementAndGet();
                if (current == 1) {
                  MockLowLevelHttpResponse resp = new MockLowLevelHttpResponse().setStatusCode(503);
                  resp.addHeader(StorageHttpMetricsInterceptor.HEADER_GFE_SERVICE_TIME, "2.0");
                  return resp;
                }
                if (current == 2) {
                  throw new ConnectException("connection refused");
                }
                MockLowLevelHttpResponse resp = new MockLowLevelHttpResponse().setStatusCode(200);
                resp.addHeader(StorageHttpMetricsInterceptor.HEADER_GFE_SERVICE_TIME, "2.0");
                resp.setContentType("application/json; charset=UTF-8");
                resp.setContent("{\"bucket\":\"my-b\",\"name\":\"my-obj\"}");
                return resp;
              }
            };
          }
        };

    try (Storage storage =
        createHttpOptionsBuilder()
            .setTransportOptions(
                HttpTransportOptions.newBuilder().setHttpTransportFactory(() -> transport).build())
            .build()
            .getService()) {
      Blob blob = storage.get(BlobId.of("my-b", "my-obj"));
      assertThat(blob.getName()).isEqualTo("my-obj");
    }

    assertThat(attempt.get()).isEqualTo(3);
    assertThat(getCounterValue(collect(), METRIC_GCP_STORAGE_CLIENT_SERVER_UNREACHED))
        .isEqualTo(1L);
    assertAttr(
        METRIC_GCP_STORAGE_CLIENT_SERVER_UNREACHED, KEY_ERROR_TYPE, STATUS_CONNECTION_ERROR, 1L);
  }

  @Test
  public void httpRetrier_directRun_resetsHttpResponseReceivedAcrossAttempts() {
    HttpStorageOptions httpOptions = createHttpOptionsBuilder().build();
    StorageMetricsContext ctx = httpOptions.getStorageClientMetrics().createContext("GetObject");
    AtomicInteger attempt = new AtomicInteger(0);

    String result =
        httpOptions
            .createRetrier()
            .run(
                Retrying.alwaysRetry(),
                () -> {
                  int current = attempt.incrementAndGet();
                  if (current == 1) {
                    ctx.markHttpResponseReceived();
                    throw new StorageException(503, "Unavailable");
                  }
                  if (current == 2) {
                    throw StorageException.translate(new ConnectException("connection refused"));
                  }
                  return "ok";
                },
                Decoder.identity(),
                ctx);

    assertThat(result).isEqualTo("ok");
    assertThat(attempt.get()).isEqualTo(3);
    assertThat(getCounterValue(collect(), METRIC_GCP_STORAGE_CLIENT_SERVER_UNREACHED))
        .isEqualTo(1L);
    assertAttr(
        METRIC_GCP_STORAGE_CLIENT_SERVER_UNREACHED, KEY_ERROR_TYPE, STATUS_CONNECTION_ERROR, 1L);
  }

  @Test
  public void httpRetrier_httpStatusWrappingPreServerCause_doesNotRecordServerUnreached() {
    HttpStorageOptions httpOptions = createHttpOptionsBuilder().build();
    StorageMetricsContext ctx = httpOptions.getStorageClientMetrics().createContext("GetObject");

    assertThrows(
        StorageException.class,
        () ->
            httpOptions
                .createRetrier()
                .run(
                    Retrying.neverRetry(),
                    () -> {
                      throw new StorageException(
                          503, "Service Unavailable", new ConnectException("connection refused"));
                    },
                    Decoder.identity(),
                    ctx));

    assertAttr(METRIC_GCP_STORAGE_CLIENT_ERRORS, KEY_ERROR_TYPE, STATUS_CONNECTION_ERROR, 1L);
    assertThat(findMetric(collect(), METRIC_GCP_STORAGE_CLIENT_SERVER_UNREACHED)).isNull();
  }

  private void assertCreateRetrierWiresMetricsWhenEnabled(StorageOptions options) {
    assertThat(options.getStorageClientMetrics()).isNotNull();
    Retrier retrier = options.createRetrier();
    assertThat(retrier).isNotNull();

    StorageMetricsContext ctx = options.getStorageClientMetrics().createContext("GetObject");
    assertThat(retrier.run(Retrying.neverRetry(), () -> "options-success", Decoder.identity(), ctx))
        .isEqualTo("options-success");
    assertAttr(METRIC_GCP_STORAGE_CLIENT_OPERATIONS, KEY_ERROR_TYPE, STATUS_OK, 1L);
  }

  private void assertCreateRetrierNoMetricsWhenDisabled(StorageOptions options) {
    assertThat(options.getStorageClientMetrics()).isNull();
    Retrier retrier = options.createRetrier();
    assertThat(retrier.run(Retrying.neverRetry(), () -> "options-disabled", Decoder.identity()))
        .isEqualTo("options-disabled");
    assertThat(collect()).isEmpty();
  }

  private void assertRetriedCallRecordsNoMetrics(RetrierWithAlg retrier, String expectedResult) {
    AtomicInteger attempts = new AtomicInteger(0);
    String result =
        retrier.run(
            () -> {
              if (attempts.incrementAndGet() == 1) {
                throw new StorageException(503, "Unavailable");
              }
              return expectedResult;
            },
            Decoder.identity());
    assertThat(result).isEqualTo(expectedResult);
    assertThat(attempts.get()).isEqualTo(2);
    assertThat(collect()).isEmpty();
  }

  private GrpcStorageOptions.Builder createGrpcOptionsBuilder() {
    return StorageOptions.grpc()
        .setProjectId("test-project")
        .setCredentials(NoCredentials.getInstance())
        .setRetrySettings(RETRY_SETTINGS)
        .setEnableOtelMetrics(true)
        .setEnableGrpcClientMetrics(false)
        .setMeterProvider(provider);
  }

  private HttpStorageOptions.Builder createHttpOptionsBuilder() {
    return StorageOptions.http()
        .setProjectId("test-project")
        .setCredentials(NoCredentials.getInstance())
        .setRetrySettings(RETRY_SETTINGS)
        .setEnableOtelMetrics(true)
        .setMeterProvider(provider);
  }

  private void assertRetryRecordsExactAttributes(
      StorageOptions options,
      @Nullable String networkPath,
      String expectedRpcSystem,
      String expectedNetworkPath) {
    StorageMetricsContext ctx = options.getStorageClientMetrics().createContext("GetObject");
    if (networkPath != null) {
      ctx.setNetworkPath(networkPath);
    }
    Retrier bound = options.createRetrier().withMetricsContext(ctx);

    AtomicInteger attempts = new AtomicInteger(0);
    String result =
        bound.run(
            Retrying.alwaysRetry(),
            () -> {
              if (attempts.incrementAndGet() == 1) {
                throw new StorageException(503, "Unavailable");
              }
              return "ok";
            },
            Decoder.identity());
    assertThat(result).isEqualTo("ok");

    MetricData retriesMetric = findMetric(collect(), METRIC_GCP_STORAGE_CLIENT_RETRIES);
    assertThat(retriesMetric).isNotNull();
    assertThat(retriesMetric.getUnit()).isEqualTo("{retry}");
    assertThat(retriesMetric.getLongSumData().getPoints()).hasSize(1);
    LongPointData point = retriesMetric.getLongSumData().getPoints().iterator().next();
    assertThat(point.getValue()).isEqualTo(1L);
    assertThat(point.getAttributes())
        .isEqualTo(
            Attributes.builder()
                .put(
                    StorageClientMetrics.KEY_GCP_CLIENT_SERVICE,
                    StorageClientMetrics.SERVICE_STORAGE)
                .put(StorageClientMetrics.KEY_GCP_CLIENT_VERSION, StorageOptions.version())
                .put(
                    StorageClientMetrics.KEY_GCP_CLIENT_ARTIFACT,
                    StorageClientMetrics.ARTIFACT_STORAGE)
                .put(StorageClientMetrics.KEY_RPC_SYSTEM_NAME, expectedRpcSystem)
                .put(StorageClientMetrics.KEY_SERVER_ADDRESS, "storage.googleapis.com")
                .put(StorageClientMetrics.KEY_GCP_STORAGE_OPERATION, "GetObject")
                .put(StorageClientMetrics.KEY_NETWORK_PATH, expectedNetworkPath)
                .put(StorageClientMetrics.KEY_ERROR_TYPE, STATUS_UNAVAILABLE)
                .build());
    assertThat(findMetric(collect(), METRIC_GCP_STORAGE_CLIENT_SERVER_UNREACHED)).isNull();
  }

  private Collection<MetricData> collect() {
    if (collected == null) {
      collected = reader.collectAllMetrics();
    }
    return collected;
  }

  private void assertOutcomeMetrics(
      String terminalStatus, long expectedAttempts, long expectedErrors) {
    assertAttr(METRIC_GCP_STORAGE_CLIENT_OPERATIONS, KEY_ERROR_TYPE, terminalStatus, 1L);
    assertThat(getCounterValue(collect(), METRIC_GCP_STORAGE_CLIENT_ATTEMPTS))
        .isEqualTo(expectedAttempts);
    assertThat(getCounterValue(collect(), METRIC_GCP_STORAGE_CLIENT_ERRORS))
        .isEqualTo(expectedErrors);
  }

  private void assertAttr(
      String metricName, AttributeKey<String> key, String expectedValue, long expectedCount) {
    assertThat(getCounterValueWithAttribute(collect(), metricName, key, expectedValue))
        .isEqualTo(expectedCount);
  }

  private HistogramPointData assertDuration(String expectedTerminalStatus) {
    HistogramPointData point = getHistogramPoint(collect(), METRIC_GCP_CLIENT_REQUEST_DURATION);
    assertThat(point).isNotNull();
    assertThat(point.getCount()).isEqualTo(1L);
    assertThat(point.getAttributes().get(KEY_ERROR_TYPE)).isEqualTo(expectedTerminalStatus);
    return point;
  }

  private static void assertRanInScope(
      Retrier retrier, Context observed, StorageMetricsContext ctx, Context initial) {
    String label = retrier.getClass().getSimpleName();
    assertWithMessage(label).that(observed).isSameInstanceAs(ctx.getOtelContext());
    assertWithMessage(label)
        .that(StorageMetricsContext.fromContext(observed))
        .isSameInstanceAs(ctx);
    assertWithMessage(label).that(Context.current()).isSameInstanceAs(initial);
  }

  private static @Nullable MetricData findMetric(
      Collection<MetricData> metrics, String metricName) {
    for (MetricData md : metrics) {
      if (md.getName().equals(metricName) || md.getName().equals(metricName.replace(".", "/"))) {
        return md;
      }
    }
    return null;
  }

  private static long getCounterValue(Collection<MetricData> metrics, String metricName) {
    MetricData md = findMetric(metrics, metricName);
    return md == null
        ? 0L
        : md.getLongSumData().getPoints().stream().mapToLong(LongPointData::getValue).sum();
  }

  private static long getCounterValueWithAttribute(
      Collection<MetricData> metrics,
      String metricName,
      AttributeKey<String> key,
      String expectedValue) {
    MetricData md = findMetric(metrics, metricName);
    if (md == null) {
      return 0L;
    }
    return md.getLongSumData().getPoints().stream()
        .filter(p -> expectedValue.equals(p.getAttributes().get(key)))
        .mapToLong(LongPointData::getValue)
        .sum();
  }

  private static @Nullable HistogramPointData getHistogramPoint(
      Collection<MetricData> metrics, String metricName) {
    MetricData md = findMetric(metrics, metricName);
    if (md == null || !md.getHistogramData().getPoints().iterator().hasNext()) {
      return null;
    }
    return md.getHistogramData().getPoints().iterator().next();
  }
}

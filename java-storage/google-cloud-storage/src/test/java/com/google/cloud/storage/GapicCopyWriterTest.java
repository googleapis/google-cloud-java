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
import static com.google.cloud.storage.StorageClientMetrics.KEY_GCP_STORAGE_OPERATION;
import static com.google.cloud.storage.StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_ATTEMPTS;
import static com.google.cloud.storage.StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_OPERATIONS;
import static com.google.cloud.storage.StorageErrorTypeMapper.STATUS_OK;
import static com.google.cloud.storage.StorageErrorTypeMapper.STATUS_UNAVAILABLE;
import static com.google.common.truth.Truth.assertThat;
import static org.junit.Assert.assertThrows;

import com.google.cloud.storage.Storage.CopyRequest;
import com.google.storage.v2.Object;
import com.google.storage.v2.RewriteObjectRequest;
import com.google.storage.v2.RewriteResponse;
import com.google.storage.v2.StorageGrpc.StorageImplBase;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import io.opentelemetry.api.common.Attributes;
import io.opentelemetry.sdk.metrics.SdkMeterProvider;
import io.opentelemetry.sdk.metrics.data.LongPointData;
import io.opentelemetry.sdk.metrics.data.MetricData;
import io.opentelemetry.sdk.testing.exporter.InMemoryMetricReader;
import java.util.function.Predicate;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

public final class GapicCopyWriterTest {

  private static final String BUCKET = "test-bucket";
  private static final String OBJECT = "test-object";
  private static final Object RESOURCE =
      Object.newBuilder()
          .setBucket("projects/_/buckets/" + BUCKET)
          .setName("test-dest")
          .setGeneration(1L)
          .build();
  private static final RewriteResponse NOT_DONE_RESPONSE =
      RewriteResponse.newBuilder()
          .setDone(false)
          .setObjectSize(100L)
          .setTotalBytesRewritten(50L)
          .setRewriteToken("token-1")
          .build();
  private static final RewriteResponse DONE_RESPONSE =
      RewriteResponse.newBuilder()
          .setDone(true)
          .setObjectSize(100L)
          .setTotalBytesRewritten(100L)
          .setResource(RESOURCE)
          .build();

  private InMemoryMetricReader reader;
  private SdkMeterProvider provider;

  @Before
  public void setUp() {
    reader = InMemoryMetricReader.create();
    provider = SdkMeterProvider.builder().registerMetricReader(reader).build();
  }

  @After
  public void tearDown() {
    provider.close();
  }

  @Test
  public void getResult_whenInitialResponseIsAlreadyDone_recordsSingleOperation() throws Exception {
    StorageImplBase service =
        new StorageImplBase() {
          @Override
          public void rewriteObject(
              RewriteObjectRequest request, StreamObserver<RewriteResponse> responseObserver) {
            responseObserver.onNext(DONE_RESPONSE);
            responseObserver.onCompleted();
          }
        };

    try (FakeServer server = FakeServer.of(service);
        Storage storage = newStorage(server)) {
      CopyWriter writer = storage.copy(newCopyRequest());

      assertThat(writer.isDone()).isTrue();
      assertThat(writer.getResult()).isNotNull();
      assertOperationCount(STATUS_OK, 1L);
    }
  }

  @Test
  public void copyChunk_whenRewriteCompletes_recordsSingleOperation() throws Exception {
    StorageImplBase service =
        new StorageImplBase() {
          @Override
          public void rewriteObject(
              RewriteObjectRequest request, StreamObserver<RewriteResponse> responseObserver) {
            if (request.getRewriteToken().isEmpty()) {
              responseObserver.onNext(NOT_DONE_RESPONSE);
            } else {
              responseObserver.onNext(DONE_RESPONSE);
            }
            responseObserver.onCompleted();
          }
        };

    try (FakeServer server = FakeServer.of(service);
        Storage storage = newStorage(server)) {
      CopyWriter writer = storage.copy(newCopyRequest());

      // Initial step returned done=false, so top-level operation is not recorded yet.
      assertThat(writer.isDone()).isFalse();
      assertOperationCount(STATUS_OK, 0L);

      // Copying the remaining chunk completes the rewrite and records the operation once.
      writer.copyChunk();
      assertThat(writer.isDone()).isTrue();
      assertOperationCount(STATUS_OK, 1L);

      // Calling getResult returns the blob without double-recording.
      assertThat(writer.getResult()).isNotNull();
      assertOperationCount(STATUS_OK, 1L);
      assertAttemptCount(2L);
    }
  }

  @Test
  public void errorsInCopyChunk_recordFailureOnMetricsContext() throws Exception {
    StorageImplBase service =
        new StorageImplBase() {
          @Override
          public void rewriteObject(
              RewriteObjectRequest request, StreamObserver<RewriteResponse> responseObserver) {
            if (request.getRewriteToken().isEmpty()) {
              responseObserver.onNext(NOT_DONE_RESPONSE);
              responseObserver.onCompleted();
            } else {
              responseObserver.onError(
                  Status.UNAVAILABLE.withDescription("Service Unavailable").asRuntimeException());
            }
          }
        };

    try (FakeServer server = FakeServer.of(service);
        Storage storage = newStorage(server)) {
      CopyWriter writer = storage.copy(newCopyRequest());
      assertThat(writer.isDone()).isFalse();

      assertThrows(StorageException.class, writer::copyChunk);
      assertOperationCount(STATUS_UNAVAILABLE, 1L);
      assertOperationCount(STATUS_OK, 0L);
    }
  }

  private Storage newStorage(FakeServer server) {
    return server.getGrpcStorageOptions().toBuilder()
        .setMeterProvider(provider)
        .setEnableOtelMetrics(true)
        .setEnableGrpcClientMetrics(false)
        .setRetrySettings(
            server.getGrpcStorageOptions().getRetrySettings().toBuilder().setMaxAttempts(1).build())
        .build()
        .getService();
  }

  private static CopyRequest newCopyRequest() {
    return CopyRequest.newBuilder()
        .setSource(BUCKET, OBJECT)
        .setTarget(BlobId.of(BUCKET, "test-dest"))
        .build();
  }

  private void assertOperationCount(String errorType, long expectedCount) {
    long count =
        sumMetricPoints(
            METRIC_GCP_STORAGE_CLIENT_OPERATIONS,
            attrs ->
                "RewriteObject".equals(attrs.get(KEY_GCP_STORAGE_OPERATION))
                    && errorType.equals(attrs.get(KEY_ERROR_TYPE)));
    assertThat(count).isEqualTo(expectedCount);
  }

  private void assertAttemptCount(long expectedCount) {
    long count =
        sumMetricPoints(
            METRIC_GCP_STORAGE_CLIENT_ATTEMPTS,
            attrs -> "RewriteObject".equals(attrs.get(KEY_GCP_STORAGE_OPERATION)));
    assertThat(count).isEqualTo(expectedCount);
  }

  private long sumMetricPoints(String metricName, Predicate<Attributes> filter) {
    long count = 0;
    for (MetricData md : reader.collectAllMetrics()) {
      if (md.getName().equals(metricName)) {
        for (LongPointData point : md.getLongSumData().getPoints()) {
          if (filter.test(point.getAttributes())) {
            count += point.getValue();
          }
        }
      }
    }
    return count;
  }
}

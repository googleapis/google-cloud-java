/*
 * Copyright 2024 Google LLC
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
import static com.google.cloud.storage.StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_ERRORS;
import static com.google.cloud.storage.StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_OPERATIONS;
import static com.google.cloud.storage.StorageErrorTypeMapper.STATUS_OK;
import static com.google.cloud.storage.StorageErrorTypeMapper.STATUS_UNAVAILABLE;
import static com.google.common.truth.Truth.assertThat;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.google.cloud.RestorableState;
import com.google.cloud.ServiceOptions;
import com.google.cloud.storage.Retrying.Retrier;
import com.google.cloud.storage.Storage.CopyRequest;
import com.google.cloud.storage.spi.StorageRpcFactory;
import com.google.cloud.storage.spi.v1.StorageRpc;
import com.google.cloud.storage.spi.v1.StorageRpc.RewriteRequest;
import com.google.cloud.storage.spi.v1.StorageRpc.RewriteResponse;
import com.google.common.collect.ImmutableMap;
import com.google.storage.v2.Object;
import com.google.storage.v2.RewriteObjectRequest;
import com.google.storage.v2.StorageGrpc.StorageImplBase;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import io.opentelemetry.api.common.AttributeKey;
import io.opentelemetry.sdk.metrics.SdkMeterProvider;
import io.opentelemetry.sdk.metrics.data.LongPointData;
import io.opentelemetry.sdk.metrics.data.MetricData;
import io.opentelemetry.sdk.testing.exporter.InMemoryMetricReader;
import java.util.Collection;
import java.util.Map;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

public class CopyWriterTest {

  private static final String SOURCE_BUCKET_NAME = "b";
  private static final String SOURCE_BLOB_NAME = "n";
  private static final String DESTINATION_BUCKET_NAME = "b1";
  private static final String DESTINATION_BLOB_NAME = "n1";
  private static final BlobId BLOB_ID = BlobId.of(SOURCE_BUCKET_NAME, SOURCE_BLOB_NAME);
  private static final BlobInfo BLOB_INFO =
      BlobInfo.newBuilder(DESTINATION_BUCKET_NAME, DESTINATION_BLOB_NAME).build();
  private static final BlobInfo RESULT_INFO =
      BlobInfo.newBuilder(DESTINATION_BUCKET_NAME, DESTINATION_BLOB_NAME)
          .setContentType("type")
          .build();
  private static final Map<StorageRpc.Option, ?> EMPTY_OPTIONS = ImmutableMap.of();
  private static final RewriteRequest REQUEST_WITH_OBJECT =
      new StorageRpc.RewriteRequest(
          Conversions.json().blobId().encode(BLOB_ID),
          EMPTY_OPTIONS,
          true,
          Conversions.json().blobInfo().encode(BLOB_INFO),
          EMPTY_OPTIONS,
          null);
  private static final RewriteRequest REQUEST_WITHOUT_OBJECT =
      new StorageRpc.RewriteRequest(
          Conversions.json().blobId().encode(BLOB_ID),
          EMPTY_OPTIONS,
          false,
          Conversions.json().blobInfo().encode(BLOB_INFO),
          EMPTY_OPTIONS,
          null);
  private static final RewriteResponse RESPONSE_WITH_OBJECT =
      new RewriteResponse(REQUEST_WITH_OBJECT, null, 42L, false, "token", 21L);
  private static final RewriteResponse RESPONSE_WITHOUT_OBJECT =
      new RewriteResponse(REQUEST_WITHOUT_OBJECT, null, 42L, false, "token", 21L);
  private static final RewriteResponse RESPONSE_WITH_OBJECT_DONE =
      new RewriteResponse(
          REQUEST_WITH_OBJECT,
          Conversions.json().blobInfo().encode(RESULT_INFO),
          42L,
          true,
          "token",
          42L);
  private static final RewriteResponse RESPONSE_WITHOUT_OBJECT_DONE =
      new RewriteResponse(
          REQUEST_WITHOUT_OBJECT,
          Conversions.json().blobInfo().encode(RESULT_INFO),
          42L,
          true,
          "token",
          42L);
  private static final String GRPC_BUCKET = "test-bucket";
  private static final String GRPC_OBJECT = "test-object";
  private static final Object GRPC_RESOURCE =
      Object.newBuilder()
          .setBucket("projects/_/buckets/" + GRPC_BUCKET)
          .setName("test-dest")
          .setGeneration(1L)
          .build();
  private static final com.google.storage.v2.RewriteResponse GRPC_NOT_DONE_RESPONSE =
      com.google.storage.v2.RewriteResponse.newBuilder()
          .setDone(false)
          .setObjectSize(100L)
          .setTotalBytesRewritten(50L)
          .setRewriteToken("token-1")
          .build();
  private static final com.google.storage.v2.RewriteResponse GRPC_DONE_RESPONSE =
      com.google.storage.v2.RewriteResponse.newBuilder()
          .setDone(true)
          .setObjectSize(100L)
          .setTotalBytesRewritten(100L)
          .setResource(GRPC_RESOURCE)
          .build();

  private HttpStorageOptions options;
  private StorageRpcFactory rpcFactoryMock;
  private StorageRpc storageRpcMock;
  private CopyWriter copyWriter;
  private Blob result;
  private InMemoryMetricReader grpcMetricReader;
  private SdkMeterProvider grpcMeterProvider;

  @Before
  public void setUp() {
    rpcFactoryMock = Mockito.mock(StorageRpcFactory.class);
    storageRpcMock = Mockito.mock(StorageRpc.class);
    when(rpcFactoryMock.create(any(StorageOptions.class))).thenReturn(storageRpcMock);
    options =
        HttpStorageOptions.newBuilder()
            .setProjectId("projectid")
            .setServiceRpcFactory(rpcFactoryMock)
            .setRetrySettings(ServiceOptions.getNoRetrySettings())
            .build();
    result = new Blob(options.getService(), new BlobInfo.BuilderImpl(RESULT_INFO));
    verify(rpcFactoryMock).create(any(StorageOptions.class));
    grpcMetricReader = InMemoryMetricReader.create();
    grpcMeterProvider = SdkMeterProvider.builder().registerMetricReader(grpcMetricReader).build();
  }

  @After
  public void tearDown() {
    grpcMeterProvider.close();
  }

  @Test
  public void testRewriteWithObject() {
    when(storageRpcMock.continueRewrite(RESPONSE_WITH_OBJECT))
        .thenReturn(RESPONSE_WITH_OBJECT_DONE);
    copyWriter = new HttpCopyWriter(options, RESPONSE_WITH_OBJECT, Retrier.attemptOnce());
    assertEquals(result, copyWriter.getResult());
    assertTrue(copyWriter.isDone());
    assertEquals(42L, copyWriter.getTotalBytesCopied());
    assertEquals(42L, copyWriter.getBlobSize());
    verify(storageRpcMock).continueRewrite(RESPONSE_WITH_OBJECT);
  }

  @Test
  public void testRewriteWithoutObject() {
    when(storageRpcMock.continueRewrite(RESPONSE_WITHOUT_OBJECT))
        .thenReturn(RESPONSE_WITHOUT_OBJECT_DONE);
    copyWriter = new HttpCopyWriter(options, RESPONSE_WITHOUT_OBJECT, Retrier.attemptOnce());
    assertEquals(result, copyWriter.getResult());
    assertTrue(copyWriter.isDone());
    assertEquals(42L, copyWriter.getTotalBytesCopied());
    assertEquals(42L, copyWriter.getBlobSize());
    verify(storageRpcMock).continueRewrite(RESPONSE_WITHOUT_OBJECT);
  }

  @Test
  public void testRewriteWithObjectMultipleRequests() {
    when(storageRpcMock.continueRewrite(RESPONSE_WITH_OBJECT))
        .thenReturn(RESPONSE_WITH_OBJECT, RESPONSE_WITHOUT_OBJECT_DONE);
    copyWriter = new HttpCopyWriter(options, RESPONSE_WITH_OBJECT, Retrier.attemptOnce());
    assertEquals(result, copyWriter.getResult());
    assertTrue(copyWriter.isDone());
    assertEquals(42L, copyWriter.getTotalBytesCopied());
    assertEquals(42L, copyWriter.getBlobSize());
    verify(storageRpcMock, times(2)).continueRewrite(RESPONSE_WITH_OBJECT);
  }

  @Test
  public void testRewriteWithoutObjectMultipleRequests() {
    when(storageRpcMock.continueRewrite(RESPONSE_WITHOUT_OBJECT))
        .thenReturn(RESPONSE_WITHOUT_OBJECT, RESPONSE_WITHOUT_OBJECT_DONE);
    copyWriter = new HttpCopyWriter(options, RESPONSE_WITHOUT_OBJECT, Retrier.attemptOnce());
    assertEquals(result, copyWriter.getResult());
    assertTrue(copyWriter.isDone());
    assertEquals(42L, copyWriter.getTotalBytesCopied());
    assertEquals(42L, copyWriter.getBlobSize());
    verify(storageRpcMock, times(2)).continueRewrite(RESPONSE_WITHOUT_OBJECT);
  }

  @Test
  public void testSaveAndRestoreWithObject() {
    when(storageRpcMock.continueRewrite(RESPONSE_WITH_OBJECT))
        .thenReturn(RESPONSE_WITH_OBJECT, RESPONSE_WITH_OBJECT_DONE);
    copyWriter = new HttpCopyWriter(options, RESPONSE_WITH_OBJECT, Retrier.attemptOnce());
    copyWriter.copyChunk();
    assertTrue(!copyWriter.isDone());
    assertEquals(21L, copyWriter.getTotalBytesCopied());
    assertEquals(42L, copyWriter.getBlobSize());
    RestorableState<CopyWriter> rewriterState = copyWriter.capture();
    CopyWriter restoredRewriter = rewriterState.restore();
    assertEquals(result, restoredRewriter.getResult());
    assertTrue(restoredRewriter.isDone());
    assertEquals(42L, restoredRewriter.getTotalBytesCopied());
    assertEquals(42L, restoredRewriter.getBlobSize());
    verify(storageRpcMock, times(2)).continueRewrite(RESPONSE_WITH_OBJECT);
  }

  @Test
  public void testSaveAndRestoreWithoutObject() {
    when(storageRpcMock.continueRewrite(RESPONSE_WITHOUT_OBJECT))
        .thenReturn(RESPONSE_WITHOUT_OBJECT, RESPONSE_WITHOUT_OBJECT_DONE);
    copyWriter = new HttpCopyWriter(options, RESPONSE_WITHOUT_OBJECT, Retrier.attemptOnce());
    copyWriter.copyChunk();
    assertTrue(!copyWriter.isDone());
    assertEquals(21L, copyWriter.getTotalBytesCopied());
    assertEquals(42L, copyWriter.getBlobSize());
    RestorableState<CopyWriter> rewriterState = copyWriter.capture();
    CopyWriter restoredRewriter = rewriterState.restore();
    assertEquals(result, restoredRewriter.getResult());
    assertTrue(restoredRewriter.isDone());
    assertEquals(42L, restoredRewriter.getTotalBytesCopied());
    assertEquals(42L, restoredRewriter.getBlobSize());
    verify(storageRpcMock, times(2)).continueRewrite(RESPONSE_WITHOUT_OBJECT);
  }

  @Test
  public void testSaveAndRestoreWithResult() {
    when(storageRpcMock.continueRewrite(RESPONSE_WITH_OBJECT))
        .thenReturn(RESPONSE_WITH_OBJECT_DONE);
    copyWriter = new HttpCopyWriter(options, RESPONSE_WITH_OBJECT, Retrier.attemptOnce());
    copyWriter.copyChunk();
    assertEquals(result, copyWriter.getResult());
    assertTrue(copyWriter.isDone());
    assertEquals(42L, copyWriter.getTotalBytesCopied());
    assertEquals(42L, copyWriter.getBlobSize());
    RestorableState<CopyWriter> rewriterState = copyWriter.capture();
    CopyWriter restoredRewriter = rewriterState.restore();
    assertEquals(result, restoredRewriter.getResult());
    assertTrue(restoredRewriter.isDone());
    assertEquals(42L, restoredRewriter.getTotalBytesCopied());
    assertEquals(42L, restoredRewriter.getBlobSize());
    verify(storageRpcMock).continueRewrite(RESPONSE_WITH_OBJECT);
  }

  @Test
  public void testCopyChunkPassesMetricsContext() {
    HttpStorageOptions metricsOptions =
        options.toBuilder()
            .setEnableOtelMetrics(true)
            .setMeterProvider(SdkMeterProvider.builder().build())
            .build();
    Retrier retrierMock = Mockito.mock(Retrier.class);
    copyWriter = new HttpCopyWriter(metricsOptions, RESPONSE_WITH_OBJECT, retrierMock);
    copyWriter.copyChunk();
    ArgumentCaptor<StorageMetricsContext> captor =
        ArgumentCaptor.forClass(StorageMetricsContext.class);
    verify(retrierMock).run(any(), any(), any(), captor.capture());
    StorageMetricsContext context = captor.getValue();
    assertThat(context).isNotNull();
    assertThat(context.getOperationName()).isEqualTo("RewriteObject");
    assertThat(context.shouldRecordOperationOnRetrierExit()).isFalse();
  }

  @Test
  public void testMultiChunkCopyRecordsSingleOperationAndMultipleAttempts() {
    InMemoryMetricReader metricReader = InMemoryMetricReader.create();
    SdkMeterProvider meterProvider =
        SdkMeterProvider.builder().registerMetricReader(metricReader).build();
    HttpStorageOptions metricsOptions =
        options.toBuilder().setEnableOtelMetrics(true).setMeterProvider(meterProvider).build();
    when(storageRpcMock.continueRewrite(RESPONSE_WITH_OBJECT))
        .thenReturn(RESPONSE_WITH_OBJECT, RESPONSE_WITH_OBJECT_DONE);

    copyWriter =
        new HttpCopyWriter(metricsOptions, RESPONSE_WITH_OBJECT, metricsOptions.createRetrier());
    Blob copied = copyWriter.getResult();
    assertThat(copied.asBlobInfo()).isEqualTo(RESULT_INFO);

    Collection<MetricData> metrics = metricReader.collectAllMetrics();
    assertThat(
            getCounterValueWithAttr(
                metrics,
                METRIC_GCP_STORAGE_CLIENT_OPERATIONS,
                KEY_GCP_STORAGE_OPERATION,
                "RewriteObject"))
        .isEqualTo(1L);
    assertThat(
            getCounterValueWithAttr(
                metrics, METRIC_GCP_STORAGE_CLIENT_OPERATIONS, KEY_ERROR_TYPE, STATUS_OK))
        .isEqualTo(1L);
    assertThat(
            getCounterValueWithAttr(
                metrics,
                METRIC_GCP_STORAGE_CLIENT_ATTEMPTS,
                KEY_GCP_STORAGE_OPERATION,
                "RewriteObject"))
        .isEqualTo(2L);
  }

  @Test
  public void testRestoredCopyWriterRecordsMultiStepMetrics() {
    InMemoryMetricReader metricReader = InMemoryMetricReader.create();
    SdkMeterProvider meterProvider =
        SdkMeterProvider.builder().registerMetricReader(metricReader).build();
    HttpStorageOptions metricsOptions =
        options.toBuilder().setEnableOtelMetrics(true).setMeterProvider(meterProvider).build();
    when(storageRpcMock.continueRewrite(RESPONSE_WITH_OBJECT))
        .thenReturn(RESPONSE_WITH_OBJECT, RESPONSE_WITH_OBJECT_DONE);

    copyWriter =
        new HttpCopyWriter(metricsOptions, RESPONSE_WITH_OBJECT, metricsOptions.createRetrier());
    RestorableState<CopyWriter> captured = copyWriter.capture();
    CopyWriter restored = captured.restore();
    Blob copied = restored.getResult();
    assertThat(copied.asBlobInfo()).isEqualTo(RESULT_INFO);

    Collection<MetricData> metrics = metricReader.collectAllMetrics();
    assertThat(
            getCounterValueWithAttr(
                metrics,
                METRIC_GCP_STORAGE_CLIENT_OPERATIONS,
                KEY_GCP_STORAGE_OPERATION,
                "RewriteObject"))
        .isEqualTo(1L);
    assertThat(
            getCounterValueWithAttr(
                metrics,
                METRIC_GCP_STORAGE_CLIENT_ATTEMPTS,
                KEY_GCP_STORAGE_OPERATION,
                "RewriteObject"))
        .isEqualTo(2L);
  }

  @Test
  public void testCopyChunkFailureRecordsErrorOperation() {
    InMemoryMetricReader metricReader = InMemoryMetricReader.create();
    SdkMeterProvider meterProvider =
        SdkMeterProvider.builder().registerMetricReader(metricReader).build();
    HttpStorageOptions metricsOptions =
        options.toBuilder().setEnableOtelMetrics(true).setMeterProvider(meterProvider).build();
    when(storageRpcMock.continueRewrite(RESPONSE_WITH_OBJECT))
        .thenThrow(new StorageException(503, "Service Unavailable"));

    copyWriter =
        new HttpCopyWriter(metricsOptions, RESPONSE_WITH_OBJECT, metricsOptions.createRetrier());
    assertThrows(StorageException.class, () -> copyWriter.copyChunk());

    Collection<MetricData> metrics = metricReader.collectAllMetrics();
    assertThat(
            getCounterValueWithAttr(
                metrics, METRIC_GCP_STORAGE_CLIENT_OPERATIONS, KEY_ERROR_TYPE, STATUS_UNAVAILABLE))
        .isEqualTo(1L);
    assertThat(
            getCounterValueWithAttr(
                metrics, METRIC_GCP_STORAGE_CLIENT_ERRORS, KEY_ERROR_TYPE, STATUS_UNAVAILABLE))
        .isEqualTo(1L);
  }

  // --- gRPC veneer metrics tests (FakeServer) ---

  @Test
  public void grpc_getResult_whenInitialResponseIsAlreadyDone_recordsSingleOperation()
      throws Exception {
    StorageImplBase service =
        new StorageImplBase() {
          @Override
          public void rewriteObject(
              RewriteObjectRequest request,
              StreamObserver<com.google.storage.v2.RewriteResponse> responseObserver) {
            responseObserver.onNext(GRPC_DONE_RESPONSE);
            responseObserver.onCompleted();
          }
        };

    try (FakeServer server = FakeServer.of(service);
        Storage storage = newGrpcStorage(server)) {
      CopyWriter writer = storage.copy(newGrpcCopyRequest());

      assertThat(writer.isDone()).isTrue();
      assertThat(writer.getResult()).isNotNull();
      assertGrpcOperationCount(STATUS_OK, 1L);
    }
  }

  @Test
  public void grpc_copyChunk_whenRewriteCompletes_recordsSingleOperation() throws Exception {
    StorageImplBase service =
        new StorageImplBase() {
          @Override
          public void rewriteObject(
              RewriteObjectRequest request,
              StreamObserver<com.google.storage.v2.RewriteResponse> responseObserver) {
            if (request.getRewriteToken().isEmpty()) {
              responseObserver.onNext(GRPC_NOT_DONE_RESPONSE);
            } else {
              responseObserver.onNext(GRPC_DONE_RESPONSE);
            }
            responseObserver.onCompleted();
          }
        };

    try (FakeServer server = FakeServer.of(service);
        Storage storage = newGrpcStorage(server)) {
      CopyWriter writer = storage.copy(newGrpcCopyRequest());

      // Initial step returned done=false, so top-level operation is not recorded yet.
      assertThat(writer.isDone()).isFalse();
      assertGrpcOperationCount(STATUS_OK, 0L);

      // Copying the remaining chunk completes the rewrite and records the operation once.
      writer.copyChunk();
      assertThat(writer.isDone()).isTrue();
      assertGrpcOperationCount(STATUS_OK, 1L);

      // Calling getResult returns the blob without double-recording.
      assertThat(writer.getResult()).isNotNull();
      assertGrpcOperationCount(STATUS_OK, 1L);
      assertGrpcAttemptCount(2L);
    }
  }

  @Test
  public void grpc_errorsInCopyChunk_recordFailureOnMetricsContext() throws Exception {
    StorageImplBase service =
        new StorageImplBase() {
          @Override
          public void rewriteObject(
              RewriteObjectRequest request,
              StreamObserver<com.google.storage.v2.RewriteResponse> responseObserver) {
            if (request.getRewriteToken().isEmpty()) {
              responseObserver.onNext(GRPC_NOT_DONE_RESPONSE);
              responseObserver.onCompleted();
            } else {
              responseObserver.onError(
                  Status.UNAVAILABLE.withDescription("Service Unavailable").asRuntimeException());
            }
          }
        };

    try (FakeServer server = FakeServer.of(service);
        Storage storage = newGrpcStorage(server)) {
      CopyWriter writer = storage.copy(newGrpcCopyRequest());
      assertThat(writer.isDone()).isFalse();

      assertThrows(StorageException.class, writer::copyChunk);
      assertGrpcOperationCount(STATUS_UNAVAILABLE, 1L);
      assertGrpcOperationCount(STATUS_OK, 0L);
    }
  }

  @Test
  public void grpc_copy_initialRewriteFailure_recordsFailedOperation() throws Exception {
    StorageImplBase service =
        new StorageImplBase() {
          @Override
          public void rewriteObject(
              RewriteObjectRequest request,
              StreamObserver<com.google.storage.v2.RewriteResponse> responseObserver) {
            responseObserver.onError(
                Status.UNAVAILABLE.withDescription("Service Unavailable").asRuntimeException());
          }
        };

    try (FakeServer server = FakeServer.of(service);
        Storage storage = newGrpcStorage(server)) {
      assertThrows(StorageException.class, () -> storage.copy(newGrpcCopyRequest()));
      assertGrpcOperationCount(STATUS_UNAVAILABLE, 1L);
      assertGrpcOperationCount(STATUS_OK, 0L);
      assertGrpcAttemptCount(1L);
    }
  }

  private static long getCounterValueWithAttr(
      Collection<MetricData> metrics,
      String metricName,
      AttributeKey<String> key,
      String expectedValue) {
    for (MetricData md : metrics) {
      if (md.getName().equals(metricName) || md.getName().equals(metricName.replace(".", "/"))) {
        return md.getLongSumData().getPoints().stream()
            .filter(p -> expectedValue.equals(p.getAttributes().get(key)))
            .mapToLong(LongPointData::getValue)
            .sum();
      }
    }
    return 0L;
  }

  // --- gRPC FakeServer test helpers ---

  private Storage newGrpcStorage(FakeServer server) {
    return server.getGrpcStorageOptions().toBuilder()
        .setMeterProvider(grpcMeterProvider)
        .setEnableOtelMetrics(true)
        .setEnableGrpcClientMetrics(false)
        .setRetrySettings(
            server.getGrpcStorageOptions().getRetrySettings().toBuilder().setMaxAttempts(1).build())
        .build()
        .getService();
  }

  private static CopyRequest newGrpcCopyRequest() {
    return CopyRequest.newBuilder()
        .setSource(GRPC_BUCKET, GRPC_OBJECT)
        .setTarget(BlobId.of(GRPC_BUCKET, "test-dest"))
        .build();
  }

  private void assertGrpcOperationCount(String errorType, long expectedCount) {
    StorageImplMetricsTest.assertMetricErrorType(
        grpcMetricReader.collectAllMetrics(),
        METRIC_GCP_STORAGE_CLIENT_OPERATIONS,
        "RewriteObject",
        errorType,
        expectedCount);
  }

  private void assertGrpcAttemptCount(long expectedCount) {
    assertThat(
            getCounterValueWithAttr(
                grpcMetricReader.collectAllMetrics(),
                METRIC_GCP_STORAGE_CLIENT_ATTEMPTS,
                KEY_GCP_STORAGE_OPERATION,
                "RewriteObject"))
        .isEqualTo(expectedCount);
  }
}

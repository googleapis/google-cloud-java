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
import static com.google.cloud.storage.StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_OPERATIONS;
import static com.google.cloud.storage.StorageErrorTypeMapper.STATUS_OK;
import static com.google.cloud.storage.StorageErrorTypeMapper.STATUS_UNAVAILABLE;
import static com.google.common.truth.Truth.assertThat;
import static org.junit.Assert.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.google.api.gax.grpc.GrpcCallContext;
import com.google.api.gax.rpc.UnaryCallable;
import com.google.cloud.NoCredentials;
import com.google.cloud.storage.Retrying.Retrier;
import com.google.cloud.storage.Retrying.RetrierWithAlg;
import com.google.cloud.storage.Storage.CopyRequest;
import com.google.cloud.storage.UnifiedOpts.Opts;
import com.google.storage.v2.Object;
import com.google.storage.v2.RewriteObjectRequest;
import com.google.storage.v2.RewriteResponse;
import com.google.storage.v2.StorageClient;
import io.opentelemetry.sdk.metrics.SdkMeterProvider;
import io.opentelemetry.sdk.metrics.data.LongPointData;
import io.opentelemetry.sdk.metrics.data.MetricData;
import io.opentelemetry.sdk.testing.exporter.InMemoryMetricReader;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

public final class GapicCopyWriterTest {

  private static final String BUCKET = "test-bucket";
  private static final String OBJECT = "test-object";
  private static final RewriteObjectRequest REQUEST =
      RewriteObjectRequest.newBuilder()
          .setSourceBucket("projects/_/buckets/" + BUCKET)
          .setSourceObject(OBJECT)
          .setDestinationBucket("projects/_/buckets/" + BUCKET)
          .setDestinationName("test-dest")
          .build();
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
  private StorageClientMetrics metrics;
  private TestStorageStub storageStub;
  private GrpcStorageImpl storage;
  private UnaryCallable<RewriteObjectRequest, RewriteResponse> callable;
  private RetrierWithAlg retrier;

  @Before
  public void setUp() {
    reader = InMemoryMetricReader.create();
    provider = SdkMeterProvider.builder().registerMetricReader(reader).build();
    GrpcStorageOptions options =
        GrpcStorageOptions.newBuilder()
            .setMeterProvider(provider)
            .setEnableOtelMetrics(true)
            .setEnableGrpcClientMetrics(false)
            .setProjectId("test-project")
            .setCredentials(NoCredentials.getInstance())
            .build();
    metrics = options.getStorageClientMetrics();

    storageStub = new TestStorageStub();
    StorageClient storageClient = StorageClient.create(storageStub);
    storage =
        new GrpcStorageImpl(
            options,
            storageClient,
            null,
            ResponseContentLifecycleManager.noop(),
            null,
            options.createRetrier(),
            Opts.empty());

    callable = TestStorageStub.mockCallable();
    retrier = Retrier.attemptOnce().withAlg(Retrying.neverRetry());
  }

  @After
  public void tearDown() {
    provider.close();
  }

  @Test
  public void getResult_whenInitialResponseIsAlreadyDone_recordsSingleOperation() {
    when(callable.withDefaultCallContext(any(GrpcCallContext.class))).thenReturn(callable);
    when(callable.call(any(RewriteObjectRequest.class), any(GrpcCallContext.class)))
        .thenReturn(DONE_RESPONSE);
    storageStub.rewriteObjectCallable = callable;

    CopyWriter writer =
        storage.copy(
            CopyRequest.newBuilder()
                .setSource(BUCKET, OBJECT)
                .setTarget(BlobId.of(BUCKET, "test-dest"))
                .build());

    assertThat(writer.isDone()).isTrue();
    Blob blob = writer.getResult();
    assertThat(blob).isNotNull();
    assertOperationCount(STATUS_OK, 1L);
  }

  @Test
  public void errorsInCopyChunk_recordFailureOnMetricsContext() {
    StorageMetricsContext metricsContext =
        StorageClientMetrics.createMultiStepContext(metrics, "RewriteObject");
    when(callable.call(any(RewriteObjectRequest.class), any(GrpcCallContext.class)))
        .thenThrow(new StorageException(503, "Service Unavailable"));

    GapicCopyWriter writer =
        new GapicCopyWriter(storage, callable, retrier, REQUEST, NOT_DONE_RESPONSE, metricsContext);

    assertThrows(StorageException.class, writer::copyChunk);
    assertOperationCount(STATUS_UNAVAILABLE, 1L);
  }

  private void assertOperationCount(String errorType, long expectedCount) {
    long count = 0;
    for (MetricData md : reader.collectAllMetrics()) {
      if (md.getName().equals(METRIC_GCP_STORAGE_CLIENT_OPERATIONS)) {
        for (LongPointData point : md.getLongSumData().getPoints()) {
          if ("RewriteObject".equals(point.getAttributes().get(KEY_GCP_STORAGE_OPERATION))
              && errorType.equals(point.getAttributes().get(KEY_ERROR_TYPE))) {
            count += point.getValue();
          }
        }
      }
    }
    assertThat(count).isEqualTo(expectedCount);
  }
}

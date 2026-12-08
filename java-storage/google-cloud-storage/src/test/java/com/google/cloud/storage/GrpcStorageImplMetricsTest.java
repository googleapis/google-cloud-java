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
import static com.google.cloud.storage.StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_REQUEST_BODY_SIZE;
import static com.google.cloud.storage.StorageErrorTypeMapper.STATUS_CONNECTION_ERROR;
import static com.google.cloud.storage.StorageErrorTypeMapper.STATUS_NOT_FOUND;
import static com.google.cloud.storage.StorageErrorTypeMapper.STATUS_OK;
import static com.google.cloud.storage.StorageErrorTypeMapper.STATUS_UNKNOWN;
import static com.google.common.truth.Truth.assertThat;
import static org.junit.Assert.assertThrows;

import com.google.api.gax.paging.Page;
import com.google.cloud.ReadChannel;
import com.google.cloud.WriteChannel;
import com.google.cloud.storage.Acl.User;
import com.google.cloud.storage.Storage.BucketListOption;
import com.google.cloud.storage.Storage.MoveBlobRequest;
import com.google.cloud.storage.UnifiedOpts.Opts;
import com.google.common.collect.ImmutableList;
import com.google.protobuf.ByteString;
import com.google.protobuf.Empty;
import com.google.storage.v2.ChecksummedData;
import com.google.storage.v2.CreateBucketRequest;
import com.google.storage.v2.DeleteBucketRequest;
import com.google.storage.v2.DeleteObjectRequest;
import com.google.storage.v2.GetBucketRequest;
import com.google.storage.v2.GetObjectRequest;
import com.google.storage.v2.ListBucketsRequest;
import com.google.storage.v2.ListBucketsResponse;
import com.google.storage.v2.ListObjectsRequest;
import com.google.storage.v2.ListObjectsResponse;
import com.google.storage.v2.MoveObjectRequest;
import com.google.storage.v2.Object;
import com.google.storage.v2.QueryWriteStatusRequest;
import com.google.storage.v2.QueryWriteStatusResponse;
import com.google.storage.v2.ReadObjectRequest;
import com.google.storage.v2.ReadObjectResponse;
import com.google.storage.v2.RestoreObjectRequest;
import com.google.storage.v2.StartResumableWriteRequest;
import com.google.storage.v2.StartResumableWriteResponse;
import com.google.storage.v2.StorageGrpc.StorageImplBase;
import com.google.storage.v2.UpdateObjectRequest;
import com.google.storage.v2.WriteObjectRequest;
import com.google.storage.v2.WriteObjectResponse;
import io.grpc.CallOptions;
import io.grpc.Channel;
import io.grpc.ClientCall;
import io.grpc.ClientInterceptor;
import io.grpc.MethodDescriptor;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import io.opentelemetry.api.common.Attributes;
import io.opentelemetry.sdk.metrics.SdkMeterProvider;
import io.opentelemetry.sdk.metrics.data.HistogramPointData;
import io.opentelemetry.sdk.metrics.data.LongPointData;
import io.opentelemetry.sdk.metrics.data.MetricData;
import io.opentelemetry.sdk.testing.exporter.InMemoryMetricReader;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.SequenceInputStream;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

public final class GrpcStorageImplMetricsTest {

  private static final String BUCKET_NAME = "test-bucket";
  private static final String BLOB_NAME = "test-blob";
  private static final String BUCKET_RESOURCE = "projects/_/buckets/" + BUCKET_NAME;

  @Rule public final TemporaryFolder tmpDir = new TemporaryFolder();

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
  public void createBucket_recordsCreateBucketOperationMetric() throws Exception {
    StorageImplBase service =
        new StorageImplBase() {
          @Override
          public void createBucket(
              CreateBucketRequest request,
              StreamObserver<com.google.storage.v2.Bucket> responseObserver) {
            respondUnary(responseObserver, bucketProto(BUCKET_NAME));
          }
        };

    try (FakeServer server = FakeServer.of(service);
        GrpcStorageImpl storage = newStorage(server)) {
      assertThat(storage.create(BucketInfo.of(BUCKET_NAME))).isNotNull();
      assertOperationCount("CreateBucket", STATUS_OK, 1L);
    }
  }

  @Test
  public void getBlob_recordsGetObjectOperationMetric() throws Exception {
    StorageImplBase service = getObjectService(obs -> respondUnary(obs, objectProto(BLOB_NAME)));

    try (FakeServer server = FakeServer.of(service);
        GrpcStorageImpl storage = newStorage(server)) {
      assertThat(storage.get(BlobId.of(BUCKET_NAME, BLOB_NAME))).isNotNull();
      assertOperationCount("GetObject", STATUS_OK, 1L);
    }
  }

  @Test
  public void deleteBlob_recordsDeleteObjectOperationMetric() throws Exception {
    StorageImplBase service =
        deleteObjectService(obs -> respondUnary(obs, Empty.getDefaultInstance()));

    try (FakeServer server = FakeServer.of(service);
        GrpcStorageImpl storage = newStorage(server)) {
      assertThat(storage.delete(BlobId.of(BUCKET_NAME, BLOB_NAME))).isTrue();
      assertOperationCount("DeleteObject", STATUS_OK, 1L);
    }
  }

  @Test
  public void updateBlob_recordsUpdateObjectOperationMetric() throws Exception {
    StorageImplBase service =
        new StorageImplBase() {
          @Override
          public void updateObject(
              UpdateObjectRequest request, StreamObserver<Object> responseObserver) {
            respondUnary(
                responseObserver,
                objectProto(BLOB_NAME).toBuilder().setContentType("text/plain").build());
          }
        };

    try (FakeServer server = FakeServer.of(service);
        GrpcStorageImpl storage = newStorage(server)) {
      Blob updatedBlob =
          storage.update(
              BlobInfo.newBuilder(BUCKET_NAME, BLOB_NAME).setContentType("text/plain").build());
      assertThat(updatedBlob).isNotNull();
      assertOperationCount("UpdateObject", STATUS_OK, 1L);
    }
  }

  @Test
  public void restoreBlob_recordsRestoreObjectOperationMetric() throws Exception {
    StorageImplBase service =
        new StorageImplBase() {
          @Override
          public void restoreObject(
              RestoreObjectRequest request, StreamObserver<Object> responseObserver) {
            respondUnary(
                responseObserver, objectProto(BLOB_NAME).toBuilder().setGeneration(1L).build());
          }
        };

    try (FakeServer server = FakeServer.of(service);
        GrpcStorageImpl storage = newStorage(server)) {
      assertThat(storage.restore(BlobId.of(BUCKET_NAME, BLOB_NAME, 1L))).isNotNull();
      assertOperationCount("RestoreObject", STATUS_OK, 1L);
    }
  }

  @Test
  public void moveBlob_recordsMoveObjectOperationMetric() throws Exception {
    try (FakeServer server = FakeServer.of(moveObjectService());
        GrpcStorageImpl storage = newStorage(server)) {
      Blob movedBlob =
          storage.moveBlob(
              MoveBlobRequest.newBuilder()
                  .setSource(BlobId.of(BUCKET_NAME, BLOB_NAME))
                  .setTarget(BlobId.of(BUCKET_NAME, "dst-blob"))
                  .build());
      assertThat(movedBlob).isNotNull();
      assertOperationCount("MoveObject", STATUS_OK, 1L);
    }
  }

  @Test
  public void moveBlob_metricsDisabled_callsMoveObjectWithoutMetricsContext() throws Exception {
    CapturingMetricsContextInterceptor interceptor =
        new CapturingMetricsContextInterceptor("/MoveObject");

    try (FakeServer server = FakeServer.of(moveObjectService());
        GrpcStorageImpl disabledStorage = newStorage(server, false, interceptor)) {
      Blob movedBlob =
          disabledStorage.moveBlob(
              MoveBlobRequest.newBuilder()
                  .setSource(BlobId.of(BUCKET_NAME, BLOB_NAME))
                  .setTarget(BlobId.of(BUCKET_NAME, "dst-blob"))
                  .build());
      assertThat(movedBlob).isNotNull();
      assertThat(interceptor.getInterceptedCallCount()).isEqualTo(1);
      assertThat(interceptor.getCapturedContext()).isNull();
      assertThat(reader.collectAllMetrics()).isEmpty();
    }
  }

  @Test
  public void deleteBlob_onNonExistentObject_returnsFalseWithErrorTypeNotFound() throws Exception {
    StorageImplBase service = deleteObjectService(GrpcStorageImplMetricsTest::respondNotFound);

    try (FakeServer server = FakeServer.of(service);
        GrpcStorageImpl storage = newStorage(server)) {
      assertThat(storage.delete(BlobId.of(BUCKET_NAME, "non-existent"))).isFalse();
      assertOperationNotFoundRecorded("DeleteObject");
    }
  }

  @Test
  public void deleteBucket_onNonExistentBucket_returnsFalseWithErrorTypeNotFound()
      throws Exception {
    StorageImplBase service =
        new StorageImplBase() {
          @Override
          public void deleteBucket(
              DeleteBucketRequest request, StreamObserver<Empty> responseObserver) {
            respondNotFound(responseObserver);
          }
        };

    try (FakeServer server = FakeServer.of(service);
        GrpcStorageImpl storage = newStorage(server)) {
      assertThat(storage.delete(BUCKET_NAME)).isFalse();
      assertOperationNotFoundRecorded("DeleteBucket");
    }
  }

  @Test
  public void getBucket_onNonExistent_returnsNullWithErrorTypeNotFound() throws Exception {
    StorageImplBase service = getBucketService(GrpcStorageImplMetricsTest::respondNotFound);

    try (FakeServer server = FakeServer.of(service);
        GrpcStorageImpl storage = newStorage(server)) {
      assertThat(storage.get(BUCKET_NAME)).isNull();
      assertOperationNotFoundRecorded("GetBucket");
    }
  }

  @Test
  public void getBlob_onNonExistent_returnsNullWithErrorTypeNotFound() throws Exception {
    StorageImplBase service = getObjectService(GrpcStorageImplMetricsTest::respondNotFound);

    try (FakeServer server = FakeServer.of(service);
        GrpcStorageImpl storage = newStorage(server)) {
      assertThat(storage.get(BlobId.of(BUCKET_NAME, "non-existent"))).isNull();
      assertOperationNotFoundRecorded("GetObject");
    }
  }

  @Test
  public void deleteBucketAcl_onNonExistent_returnsFalseWithErrorTypeNotFound() throws Exception {
    StorageImplBase service = getBucketService(GrpcStorageImplMetricsTest::respondNotFound);

    try (FakeServer server = FakeServer.of(service);
        GrpcStorageImpl storage = newStorage(server)) {
      assertThat(storage.deleteAcl(BUCKET_NAME, User.ofAllAuthenticatedUsers())).isFalse();
      assertOperationNotFoundRecorded("DeleteBucketACL");
    }
  }

  @Test
  public void deleteDefaultObjectAcl_onNonExistent_returnsFalseWithErrorTypeNotFound()
      throws Exception {
    StorageImplBase service = getBucketService(GrpcStorageImplMetricsTest::respondNotFound);

    try (FakeServer server = FakeServer.of(service);
        GrpcStorageImpl storage = newStorage(server)) {
      assertThat(storage.deleteDefaultAcl(BUCKET_NAME, User.ofAllAuthenticatedUsers())).isFalse();
      assertOperationNotFoundRecorded("DeleteDefaultObjectACL");
    }
  }

  @Test
  public void deleteObjectAcl_onNonExistent_returnsFalseWithErrorTypeNotFound() throws Exception {
    StorageImplBase service = getObjectService(GrpcStorageImplMetricsTest::respondNotFound);

    try (FakeServer server = FakeServer.of(service);
        GrpcStorageImpl storage = newStorage(server)) {
      assertThat(
              storage.deleteAcl(BlobId.of(BUCKET_NAME, BLOB_NAME), User.ofAllAuthenticatedUsers()))
          .isFalse();
      assertOperationNotFoundRecorded("DeleteObjectACL");
    }
  }

  @Test
  public void internalDirectUpload_doesNotEmitTopLevelOperation() throws Exception {
    CapturingMetricsContextInterceptor interceptor =
        new CapturingMetricsContextInterceptor("/WriteObject");

    try (FakeServer server = FakeServer.of(uploadService());
        GrpcStorageImpl storage = newStorage(server, true, interceptor)) {
      assertThat(
              storage.internalDirectUpload(
                  BlobInfo.newBuilder(BUCKET_NAME, BLOB_NAME).build(),
                  Opts.empty(),
                  ByteBuffer.wrap("hello".getBytes(StandardCharsets.UTF_8))))
          .isNotNull();
      assertThat(interceptor.getInterceptedCallCount()).isEqualTo(1);
      assertThat(interceptor.getCapturedContext()).isNull();
      assertNoOperationRecorded("WriteObject");
    }
  }

  @Test
  public void internalObjectGet_doesNotEmitTopLevelOperation() throws Exception {
    StorageImplBase service = getObjectService(obs -> respondUnary(obs, objectProto(BLOB_NAME)));

    try (FakeServer server = FakeServer.of(service);
        GrpcStorageImpl storage = newStorage(server)) {
      assertThat(storage.internalObjectGet(BlobId.of(BUCKET_NAME, BLOB_NAME), Opts.empty()))
          .isNotNull();
      assertNoOperationRecorded("GetObject");
    }
  }

  @Test
  public void internalObjectDelete_doesNotEmitTopLevelOperation() throws Exception {
    StorageImplBase service =
        deleteObjectService(obs -> respondUnary(obs, Empty.getDefaultInstance()));

    try (FakeServer server = FakeServer.of(service);
        GrpcStorageImpl storage = newStorage(server)) {
      storage.internalObjectDelete(BlobId.of(BUCKET_NAME, BLOB_NAME), Opts.empty());
      assertNoOperationRecorded("DeleteObject");
    }
  }

  @Test
  public void internalObjectGet_onNotFound_throwsWithoutTopLevelOperation() throws Exception {
    StorageImplBase service = getObjectService(GrpcStorageImplMetricsTest::respondNotFound);

    try (FakeServer server = FakeServer.of(service);
        GrpcStorageImpl storage = newStorage(server)) {
      assertThrows(
          StorageException.class,
          () -> storage.internalObjectGet(BlobId.of(BUCKET_NAME, BLOB_NAME), Opts.empty()));
      assertNoOperationRecorded("GetObject");
    }
  }

  @Test
  public void listBuckets_getNextPage_recordsSingleOperationAndMultipleAttempts() throws Exception {
    try (FakeServer server = FakeServer.of(listBucketsService());
        GrpcStorageImpl storage = newStorage(server)) {
      Page<Bucket> firstBucketPage = storage.list();
      assertThat(firstBucketPage.getNextPage()).isNotNull();
      assertOperationCount("ListBuckets", STATUS_OK, 1L);
      assertAttemptCount("ListBuckets", 2L);
    }
  }

  @Test
  public void listBuckets_iterateAll_recordsSingleOperationAndMultipleAttempts() throws Exception {
    try (FakeServer server = FakeServer.of(listBucketsService());
        GrpcStorageImpl storage = newStorage(server)) {
      ImmutableList<Bucket> allBuckets = ImmutableList.copyOf(storage.list().iterateAll());
      assertThat(allBuckets).hasSize(2);
      assertOperationCount("ListBuckets", STATUS_OK, 1L);
      assertAttemptCount("ListBuckets", 2L);
    }
  }

  @Test
  public void listBuckets_partialSuccessPagination_recordsSingleOperationAndMultipleAttempts()
      throws Exception {
    try (FakeServer server = FakeServer.of(listBucketsService());
        GrpcStorageImpl storage = newStorage(server)) {
      Page<Bucket> partialPage1 = storage.list(BucketListOption.returnPartialSuccess(true));
      assertThat(partialPage1.getNextPage()).isNotNull();
      assertOperationCount("ListBuckets", STATUS_OK, 1L);
      assertAttemptCount("ListBuckets", 2L);
    }
  }

  @Test
  public void listObjects_pagination_recordsSingleOperationAndMultipleAttempts() throws Exception {
    StorageImplBase service =
        new StorageImplBase() {
          @Override
          public void listObjects(
              ListObjectsRequest request, StreamObserver<ListObjectsResponse> responseObserver) {
            if (request.getPageToken().isEmpty()) {
              respondUnary(
                  responseObserver,
                  ListObjectsResponse.newBuilder()
                      .addObjects(objectProto("o1"))
                      .setNextPageToken("obj-token-2")
                      .build());
            } else {
              respondUnary(
                  responseObserver,
                  ListObjectsResponse.newBuilder().addObjects(objectProto("o2")).build());
            }
          }
        };

    try (FakeServer server = FakeServer.of(service);
        GrpcStorageImpl storage = newStorage(server)) {
      Page<Blob> firstObjectPage = storage.list(BUCKET_NAME);
      assertThat(firstObjectPage.getNextPage()).isNotNull();
      assertOperationCount("ListObjects", STATUS_OK, 1L);
      assertAttemptCount("ListObjects", 2L);
    }
  }

  @Test
  public void updateBucket_withNoModifiedFields_recordsUpdateBucketOperationMetric()
      throws Exception {
    StorageImplBase service = getBucketService(obs -> respondUnary(obs, bucketProto(BUCKET_NAME)));

    try (FakeServer server = FakeServer.of(service);
        GrpcStorageImpl storage = newStorage(server)) {
      BucketInfo unmodifiedBucket = BucketInfo.of(BUCKET_NAME);
      assertThat(unmodifiedBucket.getModifiedFields()).isEmpty();
      assertThat(storage.update(unmodifiedBucket)).isNotNull();
      assertOperationCount("UpdateBucket", STATUS_OK, 1L);
      assertNoOperationRecorded("GetBucket");
    }
  }

  @Test
  public void updateBlob_withNoModifiedFields_recordsUpdateObjectOperationMetric()
      throws Exception {
    StorageImplBase service = getObjectService(obs -> respondUnary(obs, objectProto(BLOB_NAME)));

    try (FakeServer server = FakeServer.of(service);
        GrpcStorageImpl storage = newStorage(server)) {
      BlobInfo unmodifiedBlob = BlobInfo.newBuilder(BUCKET_NAME, BLOB_NAME).build();
      assertThat(unmodifiedBlob.getModifiedFields()).isEmpty();
      assertThat(storage.update(unmodifiedBlob)).isNotNull();
      assertOperationCount("UpdateObject", STATUS_OK, 1L);
      assertNoOperationRecorded("GetObject");
    }
  }

  @Test
  public void readAllBytes_ioExceptionWrappedStorageException_recordsUnwrappedErrorType()
      throws Exception {
    assertReadNotFoundRecorded(storage -> storage.readAllBytes(BlobId.of(BUCKET_NAME, BLOB_NAME)));
  }

  @Test
  public void downloadToOutputStream_ioExceptionWrappedStorageException_recordsUnwrappedErrorType()
      throws Exception {
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    assertReadNotFoundRecorded(
        storage -> storage.downloadTo(BlobId.of(BUCKET_NAME, BLOB_NAME), out));
  }

  @Test
  public void downloadToPath_errorThrown_recordsNonOkOperation() throws Exception {
    ClientInterceptor failingInterceptor =
        new ClientInterceptor() {
          @Override
          public <ReqT, RespT> ClientCall<ReqT, RespT> interceptCall(
              MethodDescriptor<ReqT, RespT> method, CallOptions callOptions, Channel next) {
            if (method.getFullMethodName().endsWith("/ReadObject")) {
              throw new AssertionError("simulated fatal error");
            }
            return next.newCall(method, callOptions);
          }
        };
    Path target = tmpDir.newFile("download.bin").toPath();

    try (FakeServer server = FakeServer.of(new StorageImplBase() {});
        GrpcStorageImpl storage = newStorage(server, true, failingInterceptor)) {
      assertThrows(
          AssertionError.class,
          () -> storage.downloadTo(BlobId.of(BUCKET_NAME, BLOB_NAME), target));
      assertOperationCount("ReadObject", STATUS_OK, 0L);
      assertOperationCount("ReadObject", STATUS_UNKNOWN, 1L);
    }
  }

  @Test
  public void reader_recordsReadObjectOperationMetric() throws Exception {
    StorageImplBase service =
        new StorageImplBase() {
          @Override
          public void readObject(
              ReadObjectRequest request, StreamObserver<ReadObjectResponse> responseObserver) {
            responseObserver.onNext(
                ReadObjectResponse.newBuilder()
                    .setChecksummedData(
                        ChecksummedData.newBuilder()
                            .setContent(ByteString.copyFromUtf8("hello"))
                            .build())
                    .setMetadata(objectProto(BLOB_NAME))
                    .build());
            responseObserver.onCompleted();
          }
        };

    try (FakeServer server = FakeServer.of(service);
        GrpcStorageImpl storage = newStorage(server)) {
      ByteBuffer dst = ByteBuffer.allocate(16);
      try (ReadChannel channel = storage.reader(BlobId.of(BUCKET_NAME, BLOB_NAME))) {
        assertThat(channel.read(dst)).isEqualTo(5);
      }
      assertOperationCount("ReadObject", STATUS_OK, 1L);
      assertAttemptCount("ReadObject", 1L);
    }
  }

  @Test
  public void createInputStream_preservesMetricsContextAcrossCallContextMerge() throws Exception {
    CapturingMetricsContextInterceptor interceptor =
        new CapturingMetricsContextInterceptor("/WriteObject");

    try (FakeServer server = FakeServer.of(uploadService());
        GrpcStorageImpl storage = newStorage(server, true, interceptor)) {
      Blob blob =
          storage.create(
              BlobInfo.newBuilder(BUCKET_NAME, BLOB_NAME).build(),
              new ByteArrayInputStream("hello".getBytes(StandardCharsets.UTF_8)));

      assertThat(blob).isNotNull();
      assertWriteObjectMetricsRecorded(interceptor);
    }
  }

  @Test
  public void createBytes_preservesMetricsContextAcrossCallContextMerge() throws Exception {
    CapturingMetricsContextInterceptor interceptor =
        new CapturingMetricsContextInterceptor("/WriteObject");

    try (FakeServer server = FakeServer.of(uploadService());
        GrpcStorageImpl storage = newStorage(server, true, interceptor)) {
      Blob blob =
          storage.create(
              BlobInfo.newBuilder(BUCKET_NAME, BLOB_NAME).build(),
              "hello".getBytes(StandardCharsets.UTF_8));

      assertThat(blob).isNotNull();
      assertWriteObjectMetricsRecorded(interceptor);
    }
  }

  @Test
  public void writer_preservesMetricsContextAcrossCallContextMerge() throws Exception {
    CapturingMetricsContextInterceptor interceptor =
        new CapturingMetricsContextInterceptor("/WriteObject");

    try (FakeServer server = FakeServer.of(uploadService());
        GrpcStorageImpl storage = newStorage(server, true, interceptor)) {
      try (WriteChannel writer =
          storage.writer(BlobInfo.newBuilder(BUCKET_NAME, BLOB_NAME).build())) {
        writer.write(ByteBuffer.wrap("hello".getBytes(StandardCharsets.UTF_8)));
      }

      assertWriteObjectMetricsRecorded(interceptor);
      // Two attempts under one multi-step context: StartResumableWrite and WriteObject.
      assertAttemptCount("WriteObject", 2L);
    }
  }

  @Test
  public void createFromPath_resumableSession_preservesMetricsContextAcrossCallContextMerge()
      throws Exception {
    CapturingMetricsContextInterceptor interceptor =
        new CapturingMetricsContextInterceptor("/WriteObject");
    Path src = tmpDir.newFile("upload.bin").toPath();
    Files.write(src, "hello".getBytes(StandardCharsets.UTF_8));

    try (FakeServer server = FakeServer.of(uploadService());
        GrpcStorageImpl storage = newStorage(server, true, interceptor)) {
      Blob blob = storage.createFrom(BlobInfo.newBuilder(BUCKET_NAME, BLOB_NAME).build(), src);

      assertThat(blob).isNotNull();
      assertWriteObjectMetricsRecorded(interceptor);
    }
  }

  @Test
  public void createFromInputStream_resumable_preservesMetricsContextAcrossCallContextMerge()
      throws Exception {
    CapturingMetricsContextInterceptor interceptor =
        new CapturingMetricsContextInterceptor("/WriteObject");

    try (FakeServer server = FakeServer.of(uploadService());
        GrpcStorageImpl storage = newStorage(server, true, interceptor)) {
      Blob blob =
          storage.createFrom(
              BlobInfo.newBuilder(BUCKET_NAME, BLOB_NAME).build(),
              new ByteArrayInputStream("hello".getBytes(StandardCharsets.UTF_8)));

      assertThat(blob).isNotNull();
      assertWriteObjectMetricsRecorded(interceptor);
    }
  }

  @Test
  public void createBytes_recordsRequestBodySize() throws Exception {
    try (FakeServer server = FakeServer.of(uploadService());
        GrpcStorageImpl storage = newStorage(server)) {
      storage.create(BlobInfo.newBuilder(BUCKET_NAME, BLOB_NAME).build(), new byte[120]);

      assertSingleRequestBodySize(120L);
    }
  }

  @Test
  public void createEmptyBlob_recordsZeroRequestBodySize() throws Exception {
    try (FakeServer server = FakeServer.of(uploadService());
        GrpcStorageImpl storage = newStorage(server)) {
      storage.create(BlobInfo.newBuilder(BUCKET_NAME, BLOB_NAME).build());

      assertSingleRequestBodySize(0L);
    }
  }

  @Test
  public void createInputStream_recordsRequestBodySize() throws Exception {
    try (FakeServer server = FakeServer.of(uploadService());
        GrpcStorageImpl storage = newStorage(server)) {
      storage.create(
          BlobInfo.newBuilder(BUCKET_NAME, BLOB_NAME).build(),
          new ByteArrayInputStream(new byte[230]));

      assertSingleRequestBodySize(230L);
    }
  }

  @Test
  public void createFromInputStream_recordsRequestBodySize() throws Exception {
    try (FakeServer server = FakeServer.of(uploadService());
        GrpcStorageImpl storage = newStorage(server)) {
      storage.createFrom(
          BlobInfo.newBuilder(BUCKET_NAME, BLOB_NAME).build(),
          new ByteArrayInputStream(new byte[340]));

      assertSingleRequestBodySize(340L);
    }
  }

  @Test
  public void createFromInputStream_whenStreamThrowsMidCopy_recordsPartialRequestBodySize()
      throws Exception {
    // Cross both ByteStreams.copy's 8 KiB buffer and gRPC resumable 256 KiB chunk alignment.
    int bytesBeforeFailure = 256 * 1024 + 17;
    InputStream failingStream =
        new SequenceInputStream(
            new ByteArrayInputStream(new byte[bytesBeforeFailure]),
            new InputStream() {
              @Override
              public int read() throws IOException {
                throw new IOException("simulated stream failure");
              }
            });

    try (FakeServer server = FakeServer.of(uploadService());
        GrpcStorageImpl storage = newStorage(server)) {
      assertThrows(
          StorageException.class,
          () ->
              storage.createFrom(
                  BlobInfo.newBuilder(BUCKET_NAME, BLOB_NAME).build(), failingStream, 256 * 1024));

      assertSingleRequestBodySize(bytesBeforeFailure);
      assertOperationCount("WriteObject", STATUS_OK, 0L);
      assertThat(
              sumMetricPoints(
                  METRIC_GCP_STORAGE_CLIENT_OPERATIONS,
                  attrs -> "WriteObject".equals(attrs.get(KEY_GCP_STORAGE_OPERATION))))
          .isEqualTo(1L);
    }
  }

  @Test
  public void createFromPath_recordsRequestBodySize() throws Exception {
    Path file = tmpDir.newFile("grpc-size.bin").toPath();
    Files.write(file, new byte[410]);

    try (FakeServer server = FakeServer.of(uploadService());
        GrpcStorageImpl storage = newStorage(server)) {
      storage.createFrom(BlobInfo.newBuilder(BUCKET_NAME, BLOB_NAME).build(), file);

      assertSingleRequestBodySize(410L);
    }
  }

  @Test
  public void writer_recordsRequestBodySize() throws Exception {
    try (FakeServer server = FakeServer.of(uploadService());
        GrpcStorageImpl storage = newStorage(server)) {
      try (WriteChannel writer =
          storage.writer(BlobInfo.newBuilder(BUCKET_NAME, BLOB_NAME).build())) {
        writer.write(ByteBuffer.wrap(new byte[500]));
      }

      assertSingleRequestBodySize(500L);
    }
  }

  @Test
  public void internalDirectUpload_doesNotRecordRequestBodySize() throws Exception {
    CapturingMetricsContextInterceptor interceptor =
        new CapturingMetricsContextInterceptor("/WriteObject");

    try (FakeServer server = FakeServer.of(uploadService());
        GrpcStorageImpl storage = newStorage(server, true, interceptor)) {
      // 3-arg internalDirectUpload is the PCU hook and must not emit operation metrics.
      storage.internalDirectUpload(
          BlobInfo.newBuilder(BUCKET_NAME, BLOB_NAME).build(),
          Opts.empty(),
          ByteBuffer.wrap(new byte[777]));

      assertThat(interceptor.getInterceptedCallCount()).isEqualTo(1);
      assertThat(interceptor.getCapturedContext()).isNull();
      assertThat(
              reader.collectAllMetrics().stream()
                  .map(MetricData::getName)
                  .collect(Collectors.toList()))
          .doesNotContain(METRIC_GCP_STORAGE_CLIENT_REQUEST_BODY_SIZE);
      assertNoOperationRecorded("WriteObject");
    }
  }

  @Test
  public void createInputStream_whenMetricsDisabled_doesNotEmitMetrics() throws Exception {
    CapturingMetricsContextInterceptor interceptor =
        new CapturingMetricsContextInterceptor("/WriteObject");

    try (FakeServer server = FakeServer.of(uploadService());
        GrpcStorageImpl disabledStorage = newStorage(server, false, interceptor)) {
      disabledStorage.create(
          BlobInfo.newBuilder(BUCKET_NAME, BLOB_NAME).build(),
          new ByteArrayInputStream(new byte[64]));

      assertThat(interceptor.getInterceptedCallCount()).isEqualTo(1);
      assertThat(interceptor.getCapturedContext()).isNull();
      assertThat(reader.collectAllMetrics()).isEmpty();
    }
  }

  @Test
  public void createFromInputStream_whenMetricsDisabled_doesNotEmitMetrics() throws Exception {
    CapturingMetricsContextInterceptor interceptor =
        new CapturingMetricsContextInterceptor("/WriteObject");

    try (FakeServer server = FakeServer.of(uploadService());
        GrpcStorageImpl disabledStorage = newStorage(server, false, interceptor)) {
      disabledStorage.createFrom(
          BlobInfo.newBuilder(BUCKET_NAME, BLOB_NAME).build(),
          new ByteArrayInputStream(new byte[64]));

      assertThat(interceptor.getInterceptedCallCount()).isEqualTo(1);
      assertThat(interceptor.getCapturedContext()).isNull();
      assertThat(reader.collectAllMetrics()).isEmpty();
    }
  }

  @Test
  public void createFromPath_nonExistentFile_throwsWithoutRecordingZeroRequestBodySize()
      throws Exception {
    Path missing = tmpDir.getRoot().toPath().resolve("missing.bin");

    try (FakeServer server = FakeServer.of(new StorageImplBase() {});
        GrpcStorageImpl storage = newStorage(server)) {
      assertThrows(
          NoSuchFileException.class,
          () -> storage.createFrom(BlobInfo.newBuilder(BUCKET_NAME, BLOB_NAME).build(), missing));

      assertThat(
              reader.collectAllMetrics().stream()
                  .map(MetricData::getName)
                  .collect(Collectors.toList()))
          .doesNotContain(METRIC_GCP_STORAGE_CLIENT_REQUEST_BODY_SIZE);
      assertNoOperationRecorded("WriteObject");
    }
  }

  private GrpcStorageImpl newStorage(FakeServer server) {
    return newStorage(server, true, null);
  }

  private GrpcStorageImpl newStorage(
      FakeServer server, boolean enableOtelMetrics, ClientInterceptor extraInterceptor) {
    GrpcStorageOptions.Builder builder =
        server.getGrpcStorageOptions().toBuilder()
            .setMeterProvider(provider)
            .setEnableOtelMetrics(enableOtelMetrics)
            .setEnableGrpcClientMetrics(false);
    if (extraInterceptor != null) {
      builder.setGrpcInterceptorProvider(() -> ImmutableList.of(extraInterceptor));
    }
    return (GrpcStorageImpl) builder.build().getService();
  }

  private static <T> void respondUnary(StreamObserver<T> responseObserver, T response) {
    responseObserver.onNext(response);
    responseObserver.onCompleted();
  }

  private static void respondNotFound(StreamObserver<?> responseObserver) {
    responseObserver.onError(Status.NOT_FOUND.withDescription("Not Found").asRuntimeException());
  }

  private static com.google.storage.v2.Bucket bucketProto(String name) {
    return com.google.storage.v2.Bucket.newBuilder().setName("projects/_/buckets/" + name).build();
  }

  private static Object objectProto(String name) {
    return Object.newBuilder().setBucket(BUCKET_RESOURCE).setName(name).build();
  }

  private static StorageImplBase getBucketService(
      Consumer<StreamObserver<com.google.storage.v2.Bucket>> responder) {
    return new StorageImplBase() {
      @Override
      public void getBucket(
          GetBucketRequest request, StreamObserver<com.google.storage.v2.Bucket> responseObserver) {
        responder.accept(responseObserver);
      }
    };
  }

  private static StorageImplBase getObjectService(Consumer<StreamObserver<Object>> responder) {
    return new StorageImplBase() {
      @Override
      public void getObject(GetObjectRequest request, StreamObserver<Object> responseObserver) {
        responder.accept(responseObserver);
      }
    };
  }

  private static StorageImplBase deleteObjectService(Consumer<StreamObserver<Empty>> responder) {
    return new StorageImplBase() {
      @Override
      public void deleteObject(
          DeleteObjectRequest request, StreamObserver<Empty> responseObserver) {
        responder.accept(responseObserver);
      }
    };
  }

  private static StorageImplBase moveObjectService() {
    return new StorageImplBase() {
      @Override
      public void moveObject(MoveObjectRequest request, StreamObserver<Object> responseObserver) {
        respondUnary(responseObserver, objectProto("dst-blob"));
      }
    };
  }

  private static StorageImplBase listBucketsService() {
    return new StorageImplBase() {
      @Override
      public void listBuckets(
          ListBucketsRequest request, StreamObserver<ListBucketsResponse> responseObserver) {
        if (request.getPageToken().isEmpty()) {
          respondUnary(
              responseObserver,
              ListBucketsResponse.newBuilder()
                  .addBuckets(bucketProto("b1"))
                  .setNextPageToken("token-2")
                  .build());
        } else {
          respondUnary(
              responseObserver,
              ListBucketsResponse.newBuilder().addBuckets(bucketProto("b2")).build());
        }
      }
    };
  }

  private static StorageImplBase uploadService() {
    return new StorageImplBase() {
      @Override
      public void startResumableWrite(
          StartResumableWriteRequest request,
          StreamObserver<StartResumableWriteResponse> responseObserver) {
        respondUnary(
            responseObserver,
            StartResumableWriteResponse.newBuilder().setUploadId("upload-1").build());
      }

      @Override
      public void queryWriteStatus(
          QueryWriteStatusRequest request,
          StreamObserver<QueryWriteStatusResponse> responseObserver) {
        respondUnary(responseObserver, QueryWriteStatusResponse.getDefaultInstance());
      }

      @Override
      public StreamObserver<WriteObjectRequest> writeObject(
          StreamObserver<WriteObjectResponse> responseObserver) {
        return new StreamObserver<WriteObjectRequest>() {
          private long firstOffset = 0L;
          private boolean offsetCaptured = false;
          private long streamBytes = 0L;
          private boolean finishWrite = false;

          @Override
          public void onNext(WriteObjectRequest value) {
            if (!offsetCaptured) {
              firstOffset = value.getWriteOffset();
              offsetCaptured = true;
            }
            if (value.hasChecksummedData()) {
              streamBytes += value.getChecksummedData().getContent().size();
            }
            if (value.getFinishWrite()) {
              finishWrite = true;
            }
          }

          @Override
          public void onError(Throwable t) {
            responseObserver.onError(t);
          }

          @Override
          public void onCompleted() {
            long endOffset = firstOffset + streamBytes;
            WriteObjectResponse.Builder resp = WriteObjectResponse.newBuilder();
            if (finishWrite) {
              resp.setResource(objectProto(BLOB_NAME).toBuilder().setSize(endOffset).build());
            } else {
              resp.setPersistedSize(endOffset);
            }
            respondUnary(responseObserver, resp.build());
          }
        };
      }
    };
  }

  private void assertReadNotFoundRecorded(Consumer<GrpcStorageImpl> readCall) throws Exception {
    StorageImplBase service =
        new StorageImplBase() {
          @Override
          public void readObject(
              ReadObjectRequest request, StreamObserver<ReadObjectResponse> responseObserver) {
            responseObserver.onNext(
                ReadObjectResponse.newBuilder()
                    .setChecksummedData(
                        ChecksummedData.newBuilder()
                            .setContent(ByteString.copyFromUtf8("a"))
                            .build())
                    .build());
            respondNotFound(responseObserver);
          }
        };

    try (FakeServer server = FakeServer.of(service);
        GrpcStorageImpl storage = newStorage(server)) {
      StorageException thrown =
          assertThrows(StorageException.class, () -> readCall.accept(storage));
      assertThat(thrown.getCode()).isEqualTo(404);
      assertOperationNotFoundRecorded("ReadObject");
      assertOperationCount("ReadObject", STATUS_CONNECTION_ERROR, 0L);
    }
  }

  private void assertOperationNotFoundRecorded(String operation) {
    assertOperationCount(operation, STATUS_NOT_FOUND, 1L);
    assertOperationCount(operation, STATUS_OK, 0L);
  }

  private void assertNoOperationRecorded(String operation) {
    long count =
        sumMetricPoints(
            METRIC_GCP_STORAGE_CLIENT_OPERATIONS,
            attrs -> operation.equals(attrs.get(KEY_GCP_STORAGE_OPERATION)));
    assertThat(count).isEqualTo(0L);
  }

  private void assertWriteObjectMetricsRecorded(CapturingMetricsContextInterceptor interceptor) {
    assertThat(interceptor.getInterceptedCallCount()).isEqualTo(1);
    assertThat(interceptor.getCapturedContext()).isNotNull();
    assertOperationCount("WriteObject", STATUS_OK, 1L);
  }

  private void assertSingleRequestBodySize(long expectedBytes) {
    HistogramPointData found = null;
    for (MetricData md : reader.collectAllMetrics()) {
      if (md.getName().equals(METRIC_GCP_STORAGE_CLIENT_REQUEST_BODY_SIZE)) {
        assertThat(md.getHistogramData().getPoints()).hasSize(1);
        found = md.getHistogramData().getPoints().iterator().next();
        break;
      }
    }
    assertThat(found).isNotNull();
    assertThat(found.getCount()).isEqualTo(1L);
    assertThat(found.getSum()).isEqualTo((double) expectedBytes);
    Attributes attrs = found.getAttributes();
    assertThat(attrs.asMap().keySet())
        .containsExactly(
            StorageClientMetrics.KEY_GCP_CLIENT_SERVICE,
            StorageClientMetrics.KEY_GCP_CLIENT_VERSION,
            StorageClientMetrics.KEY_GCP_CLIENT_ARTIFACT,
            StorageClientMetrics.KEY_RPC_SYSTEM_NAME,
            StorageClientMetrics.KEY_SERVER_ADDRESS,
            KEY_GCP_STORAGE_OPERATION,
            StorageClientMetrics.KEY_GCP_CLIENT_METHOD);
    assertThat(attrs.get(StorageClientMetrics.KEY_RPC_SYSTEM_NAME)).isEqualTo("grpc");
    assertThat(attrs.get(StorageClientMetrics.KEY_SERVER_ADDRESS)).isEqualTo("127.0.0.1");
    assertThat(attrs.get(KEY_GCP_STORAGE_OPERATION)).isEqualTo("WriteObject");
    assertThat(attrs.get(StorageClientMetrics.KEY_GCP_CLIENT_METHOD)).isEqualTo("WriteObject");
  }

  private void assertOperationCount(String operation, String errorType, long expectedCount) {
    long count =
        sumMetricPoints(
            METRIC_GCP_STORAGE_CLIENT_OPERATIONS,
            attrs ->
                operation.equals(attrs.get(KEY_GCP_STORAGE_OPERATION))
                    && errorType.equals(attrs.get(KEY_ERROR_TYPE)));
    assertThat(count).isEqualTo(expectedCount);
  }

  private void assertAttemptCount(String operation, long expectedCount) {
    long count =
        sumMetricPoints(
            METRIC_GCP_STORAGE_CLIENT_ATTEMPTS,
            attrs -> operation.equals(attrs.get(KEY_GCP_STORAGE_OPERATION)));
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

  private static final class CapturingMetricsContextInterceptor implements ClientInterceptor {
    private final String methodSuffix;
    private final AtomicInteger interceptedCallCount = new AtomicInteger(0);
    private final AtomicReference<StorageMetricsContext> capturedContext = new AtomicReference<>();

    private CapturingMetricsContextInterceptor(String methodSuffix) {
      this.methodSuffix = methodSuffix;
    }

    @Override
    public <ReqT, RespT> ClientCall<ReqT, RespT> interceptCall(
        MethodDescriptor<ReqT, RespT> method, CallOptions callOptions, Channel next) {
      if (method.getFullMethodName().endsWith(methodSuffix)) {
        interceptedCallCount.incrementAndGet();
        capturedContext.set(StorageMetricsContext.from(callOptions));
      }
      return next.newCall(method, callOptions);
    }

    int getInterceptedCallCount() {
      return interceptedCallCount.get();
    }

    StorageMetricsContext getCapturedContext() {
      return capturedContext.get();
    }
  }
}

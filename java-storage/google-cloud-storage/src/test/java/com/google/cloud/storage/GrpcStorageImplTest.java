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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.google.api.gax.grpc.GrpcCallContext;
import com.google.api.gax.grpc.GrpcStatusCode;
import com.google.api.gax.paging.Page;
import com.google.api.gax.rpc.ApiCallContext;
import com.google.api.gax.rpc.ApiStreamObserver;
import com.google.api.gax.rpc.ClientStreamingCallable;
import com.google.api.gax.rpc.NotFoundException;
import com.google.api.gax.rpc.ResponseObserver;
import com.google.api.gax.rpc.ServerStreamingCallable;
import com.google.api.gax.rpc.UnaryCallable;
import com.google.cloud.NoCredentials;
import com.google.cloud.ReadChannel;
import com.google.cloud.WriteChannel;
import com.google.cloud.storage.Acl.User;
import com.google.cloud.storage.Storage.BucketListOption;
import com.google.cloud.storage.Storage.CopyRequest;
import com.google.cloud.storage.Storage.MoveBlobRequest;
import com.google.cloud.storage.UnifiedOpts.Opts;
import com.google.common.collect.ImmutableList;
import com.google.protobuf.ByteString;
import com.google.protobuf.Empty;
import com.google.storage.v2.ChecksummedData;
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
import com.google.storage.v2.RewriteObjectRequest;
import com.google.storage.v2.RewriteResponse;
import com.google.storage.v2.StartResumableWriteRequest;
import com.google.storage.v2.StartResumableWriteResponse;
import com.google.storage.v2.StorageClient;
import com.google.storage.v2.StorageClient.ListBucketsPage;
import com.google.storage.v2.StorageClient.ListBucketsPagedResponse;
import com.google.storage.v2.WriteObjectRequest;
import com.google.storage.v2.WriteObjectResponse;
import io.grpc.Status;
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
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import org.mockito.Mockito;

public final class GrpcStorageImplTest {

  private static final String BUCKET_NAME = "test-bucket";
  private static final String BLOB_NAME = "test-blob";
  private static final String BUCKET_RESOURCE = "projects/_/buckets/" + BUCKET_NAME;

  @Rule public final TemporaryFolder tmpDir = new TemporaryFolder();

  private InMemoryMetricReader reader;
  private SdkMeterProvider provider;
  private TestStorageStub storageStub;
  private GrpcStorageImpl grpcStorage;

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

    storageStub = new TestStorageStub();
    grpcStorage = newStorage(options, storageStub);
  }

  @After
  public void tearDown() {
    provider.close();
  }

  @Test
  public void createBucket_recordsCreateBucketOperationMetric() {
    storageStub.createBucketCallable = stubUnary(bucketProto(BUCKET_NAME));

    assertThat(grpcStorage.create(BucketInfo.of(BUCKET_NAME))).isNotNull();
    assertOperationCount("CreateBucket", STATUS_OK, 1L);
  }

  @Test
  public void getBlob_recordsGetObjectOperationMetric() {
    storageStub.getObjectCallable = stubUnary(objectProto(BLOB_NAME));

    assertThat(grpcStorage.get(BlobId.of(BUCKET_NAME, BLOB_NAME))).isNotNull();
    assertOperationCount("GetObject", STATUS_OK, 1L);
  }

  @Test
  public void deleteBlob_recordsDeleteObjectOperationMetric() {
    storageStub.deleteObjectCallable = stubUnary(Empty.getDefaultInstance());

    assertThat(grpcStorage.delete(BlobId.of(BUCKET_NAME, BLOB_NAME))).isTrue();
    assertOperationCount("DeleteObject", STATUS_OK, 1L);
  }

  @Test
  public void updateBlob_recordsUpdateObjectOperationMetric() {
    storageStub.updateObjectCallable =
        stubUnary(objectProto(BLOB_NAME).toBuilder().setContentType("text/plain").build());

    Blob updatedBlob =
        grpcStorage.update(
            BlobInfo.newBuilder(BUCKET_NAME, BLOB_NAME).setContentType("text/plain").build());
    assertThat(updatedBlob).isNotNull();
    assertOperationCount("UpdateObject", STATUS_OK, 1L);
  }

  @Test
  public void restoreBlob_recordsRestoreObjectOperationMetric() {
    storageStub.restoreObjectCallable =
        stubUnary(objectProto(BLOB_NAME).toBuilder().setGeneration(1L).build());

    assertThat(grpcStorage.restore(BlobId.of(BUCKET_NAME, BLOB_NAME, 1L))).isNotNull();
    assertOperationCount("RestoreObject", STATUS_OK, 1L);
  }

  @Test
  public void moveBlob_recordsMoveObjectOperationMetric() {
    storageStub.moveObjectCallable = stubUnary(objectProto("dst-blob"));

    Blob movedBlob =
        grpcStorage.moveBlob(
            MoveBlobRequest.newBuilder()
                .setSource(BlobId.of(BUCKET_NAME, BLOB_NAME))
                .setTarget(BlobId.of(BUCKET_NAME, "dst-blob"))
                .build());
    assertThat(movedBlob).isNotNull();
    assertOperationCount("MoveObject", STATUS_OK, 1L);
  }

  @Test
  public void moveBlob_metricsDisabled_callsMoveObjectWithoutCallContext() {
    TestStorageStub disabledStub = new TestStorageStub();
    UnaryCallable<MoveObjectRequest, Object> moveCallable = TestStorageStub.mockCallable();
    when(moveCallable.call(any(MoveObjectRequest.class))).thenReturn(objectProto("dst-blob"));
    disabledStub.moveObjectCallable = moveCallable;
    GrpcStorageImpl disabledStorage = newDisabledStorage(disabledStub);

    Blob movedBlob =
        disabledStorage.moveBlob(
            MoveBlobRequest.newBuilder()
                .setSource(BlobId.of(BUCKET_NAME, BLOB_NAME))
                .setTarget(BlobId.of(BUCKET_NAME, "dst-blob"))
                .build());
    assertThat(movedBlob).isNotNull();
    verify(moveCallable).call(any(MoveObjectRequest.class));
    verify(moveCallable, never()).call(any(MoveObjectRequest.class), any(GrpcCallContext.class));
  }

  @Test
  public void deleteBlob_onNonExistentObject_returnsFalseWithErrorTypeNotFound() {
    storageStub.deleteObjectCallable = stubUnaryError(notFound());

    assertThat(grpcStorage.delete(BlobId.of(BUCKET_NAME, "non-existent"))).isFalse();
    assertOperationNotFoundRecorded("DeleteObject");
  }

  @Test
  public void deleteBucket_onNonExistentBucket_returnsFalseWithErrorTypeNotFound() {
    storageStub.deleteBucketCallable = stubUnaryError(notFound());

    assertThat(grpcStorage.delete(BUCKET_NAME)).isFalse();
    assertOperationNotFoundRecorded("DeleteBucket");
  }

  @Test
  public void getBucket_onNonExistent_returnsNullWithErrorTypeNotFound() {
    storageStub.getBucketCallable = stubUnaryError(notFound());

    assertThat(grpcStorage.get(BUCKET_NAME)).isNull();
    assertOperationNotFoundRecorded("GetBucket");
  }

  @Test
  public void getBlob_onNonExistent_returnsNullWithErrorTypeNotFound() {
    storageStub.getObjectCallable = stubUnaryError(notFound());

    assertThat(grpcStorage.get(BlobId.of(BUCKET_NAME, "non-existent"))).isNull();
    assertOperationNotFoundRecorded("GetObject");
  }

  @Test
  public void deleteBucketAcl_onNonExistent_returnsFalseWithErrorTypeNotFound() {
    storageStub.getBucketCallable = stubUnaryError(notFound());

    assertThat(grpcStorage.deleteAcl(BUCKET_NAME, User.ofAllAuthenticatedUsers())).isFalse();
    assertOperationNotFoundRecorded("DeleteBucketACL");
  }

  @Test
  public void deleteDefaultObjectAcl_onNonExistent_returnsFalseWithErrorTypeNotFound() {
    storageStub.getBucketCallable = stubUnaryError(notFound());

    assertThat(grpcStorage.deleteDefaultAcl(BUCKET_NAME, User.ofAllAuthenticatedUsers())).isFalse();
    assertOperationNotFoundRecorded("DeleteDefaultObjectACL");
  }

  @Test
  public void deleteObjectAcl_onNonExistent_returnsFalseWithErrorTypeNotFound() {
    storageStub.getObjectCallable = stubUnaryError(notFound());

    assertThat(
            grpcStorage.deleteAcl(
                BlobId.of(BUCKET_NAME, BLOB_NAME), User.ofAllAuthenticatedUsers()))
        .isFalse();
    assertOperationNotFoundRecorded("DeleteObjectACL");
  }

  @Test
  public void internalObjectGet_doesNotEmitTopLevelOperation() {
    storageStub.getObjectCallable = stubUnary(objectProto(BLOB_NAME));

    assertThat(grpcStorage.internalObjectGet(BlobId.of(BUCKET_NAME, BLOB_NAME), Opts.empty()))
        .isNotNull();
    assertOperationCount("GetObject", STATUS_OK, 0L);
  }

  @Test
  public void internalObjectDelete_doesNotEmitTopLevelOperation() {
    storageStub.deleteObjectCallable = stubUnary(Empty.getDefaultInstance());

    grpcStorage.internalObjectDelete(BlobId.of(BUCKET_NAME, BLOB_NAME), Opts.empty());
    assertOperationCount("DeleteObject", STATUS_OK, 0L);
  }

  @Test
  public void internalObjectGet_onNotFound_throwsWithoutTopLevelOperation() {
    storageStub.getObjectCallable = stubUnaryError(notFound());

    assertThrows(
        StorageException.class,
        () -> grpcStorage.internalObjectGet(BlobId.of(BUCKET_NAME, BLOB_NAME), Opts.empty()));
    assertOperationCount("GetObject", STATUS_NOT_FOUND, 0L);
  }

  @Test
  public void listBuckets_getNextPage_recordsSingleOperationAndMultipleAttempts() {
    ListBucketsPage page1 = stubPagedListBuckets(storageStub, true);

    Page<Bucket> firstBucketPage = grpcStorage.list();
    assertThat(firstBucketPage.getNextPage()).isNotNull();
    assertOperationCount("ListBuckets", STATUS_OK, 1L);
    assertAttemptCount("ListBuckets", 2L);
    verify(page1).getNextPage();
  }

  @Test
  public void listBuckets_iterateAll_recordsSingleOperationAndMultipleAttempts() {
    stubPagedListBuckets(storageStub, true);

    ImmutableList<Bucket> allBuckets = ImmutableList.copyOf(grpcStorage.list().iterateAll());
    assertThat(allBuckets).hasSize(2);
    assertOperationCount("ListBuckets", STATUS_OK, 1L);
    assertAttemptCount("ListBuckets", 2L);
  }

  @Test
  public void
      listBuckets_transformingPageDecorator_lastPageGetNextPageReturnsNull_metricsEnabled() {
    ListBucketsPage lastPage = stubPagedListBuckets(storageStub, false);

    Page<Bucket> page = grpcStorage.list();
    assertThat(page.hasNextPage()).isFalse();
    assertThat(page.getNextPage()).isNull();
    verify(lastPage, never()).getNextPage();
    assertOperationCount("ListBuckets", STATUS_OK, 1L);
    assertAttemptCount("ListBuckets", 1L);
  }

  @Test
  public void
      listBuckets_transformingPageDecorator_lastPageGetNextPageReturnsNull_metricsDisabled() {
    TestStorageStub disabledStub = new TestStorageStub();
    GrpcStorageImpl disabledStorage = newDisabledStorage(disabledStub);

    ListBucketsPage lastPage = stubPagedListBuckets(disabledStub, false);

    Page<Bucket> page = disabledStorage.list();
    assertThat(page.hasNextPage()).isFalse();
    assertThat(page.getNextPage()).isNull();
    verify(lastPage, never()).getNextPage();
  }

  @Test
  public void listBuckets_partialSuccessPagination_recordsSingleOperationAndMultipleAttempts() {
    UnaryCallable<ListBucketsRequest, ListBucketsResponse> listBucketsCallable =
        TestStorageStub.mockCallable();
    storageStub.listBucketsCallable = listBucketsCallable;
    when(listBucketsCallable.call(any(ListBucketsRequest.class), any(GrpcCallContext.class)))
        .thenReturn(
            ListBucketsResponse.newBuilder()
                .addBuckets(bucketProto("b1"))
                .setNextPageToken("token-2")
                .build(),
            ListBucketsResponse.newBuilder().addBuckets(bucketProto("b2")).build());

    Page<Bucket> partialPage1 = grpcStorage.list(BucketListOption.returnPartialSuccess(true));
    assertThat(partialPage1.getNextPage()).isNotNull();
    assertOperationCount("ListBuckets", STATUS_OK, 1L);
    assertAttemptCount("ListBuckets", 2L);
  }

  @Test
  public void listObjects_pagination_recordsSingleOperationAndMultipleAttempts() {
    UnaryCallable<ListObjectsRequest, ListObjectsResponse> listObjectsCallable =
        TestStorageStub.mockCallable();
    storageStub.listObjectsCallable = listObjectsCallable;
    when(listObjectsCallable.call(any(ListObjectsRequest.class), any(GrpcCallContext.class)))
        .thenReturn(
            ListObjectsResponse.newBuilder()
                .addObjects(objectProto("o1"))
                .setNextPageToken("obj-token-2")
                .build(),
            ListObjectsResponse.newBuilder().addObjects(objectProto("o2")).build());

    Page<Blob> firstObjectPage = grpcStorage.list(BUCKET_NAME);
    assertThat(firstObjectPage.getNextPage()).isNotNull();
    assertOperationCount("ListObjects", STATUS_OK, 1L);
    assertAttemptCount("ListObjects", 2L);
  }

  @Test
  public void updateBucket_withNoModifiedFields_recordsUpdateBucketOperationMetric() {
    storageStub.getBucketCallable = stubUnary(bucketProto(BUCKET_NAME));

    BucketInfo unmodifiedBucket = BucketInfo.of(BUCKET_NAME);
    assertThat(unmodifiedBucket.getModifiedFields()).isEmpty();
    assertThat(grpcStorage.update(unmodifiedBucket)).isNotNull();
    assertOperationCount("UpdateBucket", STATUS_OK, 1L);
    assertOperationCount("GetBucket", STATUS_OK, 0L);
  }

  @Test
  public void updateBlob_withNoModifiedFields_recordsUpdateObjectOperationMetric() {
    storageStub.getObjectCallable = stubUnary(objectProto(BLOB_NAME));

    BlobInfo unmodifiedBlob = BlobInfo.newBuilder(BUCKET_NAME, BLOB_NAME).build();
    assertThat(unmodifiedBlob.getModifiedFields()).isEmpty();
    assertThat(grpcStorage.update(unmodifiedBlob)).isNotNull();
    assertOperationCount("UpdateObject", STATUS_OK, 1L);
    assertOperationCount("GetObject", STATUS_OK, 0L);
  }

  @Test
  public void copy_propagatesMultiContextToRetrierWithAlg() {
    UnaryCallable<RewriteObjectRequest, RewriteResponse> rewriteObjectCallable =
        TestStorageStub.mockCallable();
    storageStub.rewriteObjectCallable = rewriteObjectCallable;
    when(rewriteObjectCallable.withDefaultCallContext(any(GrpcCallContext.class)))
        .thenReturn(rewriteObjectCallable);

    RewriteResponse initialResp =
        RewriteResponse.newBuilder()
            .setDone(false)
            .setRewriteToken("token-step-1")
            .setTotalBytesRewritten(50L)
            .setObjectSize(100L)
            .build();
    RewriteResponse doneResp =
        RewriteResponse.newBuilder()
            .setDone(true)
            .setTotalBytesRewritten(100L)
            .setObjectSize(100L)
            .setResource(objectProto("dst-blob"))
            .build();

    when(rewriteObjectCallable.call(any(RewriteObjectRequest.class), any(GrpcCallContext.class)))
        .thenReturn(initialResp, doneResp);

    CopyWriter writer =
        grpcStorage.copy(
            CopyRequest.newBuilder()
                .setSource(BUCKET_NAME, BLOB_NAME)
                .setTarget(BlobId.of(BUCKET_NAME, "dst-blob"))
                .build());

    // Initial step returned done=false, so top-level operation is not recorded yet.
    assertThat(writer.isDone()).isFalse();
    assertOperationCount("RewriteObject", STATUS_OK, 0L);

    // Copying chunk completes rewrite using bound multiContext.
    writer.copyChunk();
    assertThat(writer.isDone()).isTrue();
    assertOperationCount("RewriteObject", STATUS_OK, 1L);

    // Calling getResult returns blob without double-recording.
    assertThat(writer.getResult()).isNotNull();
    assertOperationCount("RewriteObject", STATUS_OK, 1L);
    assertAttemptCount("RewriteObject", 2L);
  }

  @Test
  public void readAllBytes_ioExceptionWrappedStorageException_recordsUnwrappedErrorType() {
    assertReadNotFoundRecorded(() -> grpcStorage.readAllBytes(BlobId.of(BUCKET_NAME, BLOB_NAME)));
  }

  @Test
  public void
      downloadToOutputStream_ioExceptionWrappedStorageException_recordsUnwrappedErrorType() {
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    assertReadNotFoundRecorded(
        () -> grpcStorage.downloadTo(BlobId.of(BUCKET_NAME, BLOB_NAME), out));
  }

  @Test
  public void downloadToPath_errorThrown_recordsNonOkOperation() throws IOException {
    storageStub.readObjectCallable =
        new ServerStreamingCallable<ReadObjectRequest, ReadObjectResponse>() {
          @Override
          public void call(
              ReadObjectRequest request,
              ResponseObserver<ReadObjectResponse> responseObserver,
              ApiCallContext context) {
            throw new AssertionError("simulated fatal error");
          }
        };

    Path target = tmpDir.newFile("download.bin").toPath();
    assertThrows(
        AssertionError.class,
        () -> grpcStorage.downloadTo(BlobId.of(BUCKET_NAME, BLOB_NAME), target));
    assertOperationCount("ReadObject", STATUS_OK, 0L);
    assertOperationCount("ReadObject", STATUS_UNKNOWN, 1L);
  }

  @Test
  public void reader_recordsReadObjectOperationMetric() throws IOException {
    stubReadObjectSuccess("hello");

    ByteBuffer dst = ByteBuffer.allocate(16);
    try (ReadChannel channel = grpcStorage.reader(BlobId.of(BUCKET_NAME, BLOB_NAME))) {
      assertThat(channel.read(dst)).isEqualTo(5);
    }
    assertOperationCount("ReadObject", STATUS_OK, 1L);
    assertAttemptCount("ReadObject", 1L);
  }

  @Test
  public void createInputStream_preservesMetricsContextAcrossCallContextMerge() {
    AtomicReference<GrpcCallContext> capturedCtx = captureWriteObjectContext();

    Blob blob =
        grpcStorage.create(
            BlobInfo.newBuilder(BUCKET_NAME, BLOB_NAME).build(),
            new ByteArrayInputStream("hello".getBytes(StandardCharsets.UTF_8)));

    assertThat(blob).isNotNull();
    assertWriteObjectMetricsRecorded(capturedCtx);
  }

  @Test
  public void createBytes_preservesMetricsContextAcrossCallContextMerge() {
    AtomicReference<GrpcCallContext> capturedCtx = captureWriteObjectContext();

    Blob blob =
        grpcStorage.create(
            BlobInfo.newBuilder(BUCKET_NAME, BLOB_NAME).build(),
            "hello".getBytes(StandardCharsets.UTF_8));

    assertThat(blob).isNotNull();
    assertWriteObjectMetricsRecorded(capturedCtx);
  }

  @Test
  public void writer_preservesMetricsContextAcrossCallContextMerge() throws IOException {
    stubStartResumableWrite();
    AtomicReference<GrpcCallContext> capturedCtx = captureWriteObjectContext();

    try (WriteChannel writer =
        grpcStorage.writer(BlobInfo.newBuilder(BUCKET_NAME, BLOB_NAME).build())) {
      writer.write(ByteBuffer.wrap("hello".getBytes(StandardCharsets.UTF_8)));
    }

    assertWriteObjectMetricsRecorded(capturedCtx);
    assertAttemptCount("WriteObject", 2L);
  }

  @Test
  public void createFromPath_resumableSession_preservesMetricsContextAcrossCallContextMerge()
      throws IOException {
    stubStartResumableWrite();
    AtomicReference<GrpcCallContext> capturedCtx = captureWriteObjectContext();
    Path src = tmpDir.newFile("upload.bin").toPath();
    Files.write(src, "hello".getBytes(StandardCharsets.UTF_8));

    Blob blob = grpcStorage.createFrom(BlobInfo.newBuilder(BUCKET_NAME, BLOB_NAME).build(), src);

    assertThat(blob).isNotNull();
    assertWriteObjectMetricsRecorded(capturedCtx);
  }

  @Test
  public void createFromInputStream_resumable_preservesMetricsContextAcrossCallContextMerge()
      throws IOException {
    stubStartResumableWrite();
    AtomicReference<GrpcCallContext> capturedCtx = captureWriteObjectContext();

    Blob blob =
        grpcStorage.createFrom(
            BlobInfo.newBuilder(BUCKET_NAME, BLOB_NAME).build(),
            new ByteArrayInputStream("hello".getBytes(StandardCharsets.UTF_8)));

    assertThat(blob).isNotNull();
    assertWriteObjectMetricsRecorded(capturedCtx);
  }

  @Test
  public void createBytes_recordsRequestBodySize() {
    captureWriteObjectContext();

    grpcStorage.create(BlobInfo.newBuilder(BUCKET_NAME, BLOB_NAME).build(), new byte[120]);

    assertSingleRequestBodySize(120L);
  }

  @Test
  public void createEmptyBlob_recordsZeroRequestBodySize() {
    captureWriteObjectContext();

    grpcStorage.create(BlobInfo.newBuilder(BUCKET_NAME, BLOB_NAME).build());

    assertSingleRequestBodySize(0L);
  }

  @Test
  public void createInputStream_recordsRequestBodySize() {
    captureWriteObjectContext();

    grpcStorage.create(
        BlobInfo.newBuilder(BUCKET_NAME, BLOB_NAME).build(),
        new ByteArrayInputStream(new byte[230]));

    assertSingleRequestBodySize(230L);
  }

  @Test
  public void createFromInputStream_recordsRequestBodySize() throws IOException {
    stubStartResumableWrite();
    captureWriteObjectContext();

    grpcStorage.createFrom(
        BlobInfo.newBuilder(BUCKET_NAME, BLOB_NAME).build(),
        new ByteArrayInputStream(new byte[340]));

    assertSingleRequestBodySize(340L);
  }

  @Test
  public void createFromInputStream_whenStreamThrowsMidCopy_recordsPartialRequestBodySize() {
    stubStartResumableWrite();
    captureWriteObjectContext();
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

    assertThrows(
        StorageException.class,
        () ->
            grpcStorage.createFrom(
                BlobInfo.newBuilder(BUCKET_NAME, BLOB_NAME).build(), failingStream, 256 * 1024));

    assertSingleRequestBodySize(bytesBeforeFailure);
    assertOperationCount("WriteObject", STATUS_OK, 0L);
    assertThat(
            sumMetricPoints(
                METRIC_GCP_STORAGE_CLIENT_OPERATIONS,
                attrs -> "WriteObject".equals(attrs.get(KEY_GCP_STORAGE_OPERATION))))
        .isEqualTo(1L);
  }

  @Test
  public void createFromPath_recordsRequestBodySize() throws IOException {
    stubStartResumableWrite();
    captureWriteObjectContext();
    Path file = tmpDir.newFile("grpc-size.bin").toPath();
    Files.write(file, new byte[410]);

    grpcStorage.createFrom(BlobInfo.newBuilder(BUCKET_NAME, BLOB_NAME).build(), file);

    assertSingleRequestBodySize(410L);
  }

  @Test
  public void writer_recordsRequestBodySize() throws IOException {
    stubStartResumableWrite();
    captureWriteObjectContext();

    try (WriteChannel writer =
        grpcStorage.writer(BlobInfo.newBuilder(BUCKET_NAME, BLOB_NAME).build())) {
      writer.write(ByteBuffer.wrap(new byte[500]));
    }

    assertSingleRequestBodySize(500L);
  }

  @Test
  public void internalDirectUpload_doesNotRecordRequestBodySize() {
    AtomicReference<GrpcCallContext> capturedCtx = captureWriteObjectContext();

    // 3-arg internalDirectUpload is the PCU hook and must not emit operation metrics.
    grpcStorage.internalDirectUpload(
        BlobInfo.newBuilder(BUCKET_NAME, BLOB_NAME).build(),
        Opts.empty(),
        ByteBuffer.wrap(new byte[777]));

    assertThat(capturedCtx.get()).isNotNull();
    assertThat(
            reader.collectAllMetrics().stream()
                .map(MetricData::getName)
                .collect(Collectors.toList()))
        .doesNotContain(METRIC_GCP_STORAGE_CLIENT_REQUEST_BODY_SIZE);
    assertThat(
            sumMetricPoints(
                METRIC_GCP_STORAGE_CLIENT_OPERATIONS,
                attrs -> "WriteObject".equals(attrs.get(KEY_GCP_STORAGE_OPERATION))))
        .isEqualTo(0L);
  }

  @Test
  public void createInputStream_whenMetricsDisabled_doesNotEmitMetrics() throws Exception {
    AtomicReference<GrpcCallContext> capturedCtx = captureWriteObjectContext();
    try (GrpcStorageImpl disabledStorage = newStorage(disabledMetricsOptions(), storageStub)) {
      disabledStorage.create(
          BlobInfo.newBuilder(BUCKET_NAME, BLOB_NAME).build(),
          new ByteArrayInputStream(new byte[64]));

      assertThat(capturedCtx.get()).isNotNull();
      assertThat(reader.collectAllMetrics()).isEmpty();
    }
  }

  @Test
  public void createFromInputStream_whenMetricsDisabled_doesNotEmitMetrics() throws Exception {
    stubStartResumableWrite();
    AtomicReference<GrpcCallContext> capturedCtx = captureWriteObjectContext();
    try (GrpcStorageImpl disabledStorage = newStorage(disabledMetricsOptions(), storageStub)) {
      disabledStorage.createFrom(
          BlobInfo.newBuilder(BUCKET_NAME, BLOB_NAME).build(),
          new ByteArrayInputStream(new byte[64]));

      assertThat(capturedCtx.get()).isNotNull();
      assertThat(reader.collectAllMetrics()).isEmpty();
    }
  }

  @Test
  public void createFromPath_nonExistentFile_throwsWithoutRecordingZeroRequestBodySize() {
    Path missing = tmpDir.getRoot().toPath().resolve("missing.bin");
    assertThrows(
        NoSuchFileException.class,
        () -> grpcStorage.createFrom(BlobInfo.newBuilder(BUCKET_NAME, BLOB_NAME).build(), missing));

    assertThat(
            reader.collectAllMetrics().stream()
                .map(MetricData::getName)
                .collect(Collectors.toList()))
        .doesNotContain(METRIC_GCP_STORAGE_CLIENT_REQUEST_BODY_SIZE);
    assertThat(
            sumMetricPoints(
                METRIC_GCP_STORAGE_CLIENT_OPERATIONS,
                attrs -> "WriteObject".equals(attrs.get(KEY_GCP_STORAGE_OPERATION))))
        .isEqualTo(0L);
  }

  private GrpcStorageOptions disabledMetricsOptions() {
    return GrpcStorageOptions.newBuilder()
        .setMeterProvider(provider)
        .setEnableOtelMetrics(false)
        .setEnableGrpcClientMetrics(false)
        .setProjectId("test-project")
        .setCredentials(NoCredentials.getInstance())
        .build();
  }

  private static GrpcStorageImpl newDisabledStorage(TestStorageStub stub) {
    GrpcStorageOptions disabledOptions =
        GrpcStorageOptions.newBuilder()
            .setEnableOtelMetrics(false)
            .setEnableGrpcClientMetrics(false)
            .setProjectId("test-project")
            .setCredentials(NoCredentials.getInstance())
            .build();
    return newStorage(disabledOptions, stub);
  }

  private static GrpcStorageImpl newStorage(GrpcStorageOptions options, TestStorageStub stub) {
    return new GrpcStorageImpl(
        options,
        StorageClient.create(stub),
        null,
        ResponseContentLifecycleManager.noop(),
        null,
        options.createRetrier(),
        Opts.empty());
  }

  private static NotFoundException notFound() {
    return new NotFoundException(
        "Not Found", null, GrpcStatusCode.of(Status.Code.NOT_FOUND), false);
  }

  private static com.google.storage.v2.Bucket bucketProto(String name) {
    return com.google.storage.v2.Bucket.newBuilder().setName("projects/_/buckets/" + name).build();
  }

  private static Object objectProto(String name) {
    return Object.newBuilder().setBucket(BUCKET_RESOURCE).setName(name).build();
  }

  private static <ReqT, RespT> UnaryCallable<ReqT, RespT> stubUnary(RespT response) {
    UnaryCallable<ReqT, RespT> callable = TestStorageStub.mockCallable();
    when(callable.call(any(), any(GrpcCallContext.class))).thenReturn(response);
    return callable;
  }

  private static <ReqT, RespT> UnaryCallable<ReqT, RespT> stubUnaryError(Throwable error) {
    UnaryCallable<ReqT, RespT> callable = TestStorageStub.mockCallable();
    when(callable.call(any(), any(GrpcCallContext.class))).thenThrow(error);
    return callable;
  }

  private ListBucketsPage stubPagedListBuckets(TestStorageStub stub, boolean twoPages) {
    UnaryCallable<ListBucketsRequest, ListBucketsPagedResponse> listBucketsPagedCallable =
        TestStorageStub.mockCallable();
    stub.listBucketsPagedCallable = listBucketsPagedCallable;

    ListBucketsPagedResponse pagedResp =
        Mockito.mock(ListBucketsPagedResponse.class, Mockito.withSettings().withoutAnnotations());
    ListBucketsPage page1 =
        Mockito.mock(ListBucketsPage.class, Mockito.withSettings().withoutAnnotations());
    when(pagedResp.getPage()).thenReturn(page1);
    when(page1.hasNextPage()).thenReturn(twoPages);
    when(page1.getValues()).thenReturn(ImmutableList.of(bucketProto("b1")));

    if (twoPages) {
      ListBucketsPage page2 =
          Mockito.mock(ListBucketsPage.class, Mockito.withSettings().withoutAnnotations());
      when(page1.getNextPage()).thenReturn(page2);
      when(page2.hasNextPage()).thenReturn(false);
      when(page2.getValues()).thenReturn(ImmutableList.of(bucketProto("b2")));
    }

    when(listBucketsPagedCallable.call(any(ListBucketsRequest.class), any(GrpcCallContext.class)))
        .thenReturn(pagedResp);
    return page1;
  }

  private void stubMidStreamReadFailure(Throwable streamError) {
    storageStub.readObjectCallable =
        new ServerStreamingCallable<ReadObjectRequest, ReadObjectResponse>() {
          @Override
          public void call(
              ReadObjectRequest request,
              ResponseObserver<ReadObjectResponse> responseObserver,
              ApiCallContext context) {
            responseObserver.onStart(TestUtils.nullStreamController());
            responseObserver.onResponse(
                ReadObjectResponse.newBuilder()
                    .setChecksummedData(
                        ChecksummedData.newBuilder()
                            .setContent(ByteString.copyFromUtf8("a"))
                            .build())
                    .build());
            responseObserver.onError(streamError);
          }
        };
  }

  private void stubReadObjectSuccess(String content) {
    storageStub.readObjectCallable =
        new ServerStreamingCallable<ReadObjectRequest, ReadObjectResponse>() {
          @Override
          public void call(
              ReadObjectRequest request,
              ResponseObserver<ReadObjectResponse> responseObserver,
              ApiCallContext context) {
            responseObserver.onStart(TestUtils.nullStreamController());
            responseObserver.onResponse(
                ReadObjectResponse.newBuilder()
                    .setChecksummedData(
                        ChecksummedData.newBuilder()
                            .setContent(ByteString.copyFromUtf8(content))
                            .build())
                    .setMetadata(objectProto(BLOB_NAME))
                    .build());
            responseObserver.onComplete();
          }
        };
  }

  private AtomicReference<GrpcCallContext> captureWriteObjectContext() {
    AtomicReference<GrpcCallContext> capturedCtx = new AtomicReference<>();
    storageStub.writeObjectCallable =
        new ClientStreamingCallable<WriteObjectRequest, WriteObjectResponse>() {
          @Override
          public ApiStreamObserver<WriteObjectRequest> clientStreamingCall(
              ApiStreamObserver<WriteObjectResponse> responseObserver, ApiCallContext context) {
            if (context instanceof GrpcCallContext) {
              capturedCtx.set((GrpcCallContext) context);
            }
            return new ApiStreamObserver<WriteObjectRequest>() {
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
                responseObserver.onNext(resp.build());
                responseObserver.onCompleted();
              }
            };
          }
        };
    return capturedCtx;
  }

  private void stubStartResumableWrite() {
    UnaryCallable<StartResumableWriteRequest, StartResumableWriteResponse> startCallable =
        TestStorageStub.mockCallable();
    storageStub.startResumableWriteCallable = startCallable;
    when(startCallable.withDefaultCallContext(any(GrpcCallContext.class)))
        .thenReturn(startCallable);
    StartResumableWriteResponse startResp =
        StartResumableWriteResponse.newBuilder().setUploadId("upload-1").build();
    when(startCallable.call(any(StartResumableWriteRequest.class))).thenReturn(startResp);
    when(startCallable.call(any(StartResumableWriteRequest.class), any(GrpcCallContext.class)))
        .thenReturn(startResp);

    UnaryCallable<QueryWriteStatusRequest, QueryWriteStatusResponse> queryCallable =
        TestStorageStub.mockCallable();
    storageStub.queryWriteStatusCallable = queryCallable;
    when(queryCallable.withDefaultCallContext(any(GrpcCallContext.class)))
        .thenReturn(queryCallable);
  }

  private void assertReadNotFoundRecorded(Runnable readCall) {
    stubMidStreamReadFailure(notFound());
    StorageException thrown = assertThrows(StorageException.class, readCall::run);
    assertThat(thrown.getCode()).isEqualTo(404);
    assertOperationNotFoundRecorded("ReadObject");
    assertOperationCount("ReadObject", STATUS_CONNECTION_ERROR, 0L);
  }

  private void assertOperationNotFoundRecorded(String operation) {
    assertOperationCount(operation, STATUS_NOT_FOUND, 1L);
    assertOperationCount(operation, STATUS_OK, 0L);
  }

  private void assertWriteObjectMetricsRecorded(AtomicReference<GrpcCallContext> capturedCtx) {
    assertThat(capturedCtx.get()).isNotNull();
    assertThat(
            capturedCtx
                .get()
                .getCallOptions()
                .getOption(StorageMetricsContext.GRPC_CALL_OPTIONS_KEY))
        .isNotNull();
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
    assertThat(attrs.get(StorageClientMetrics.KEY_SERVER_ADDRESS))
        .isEqualTo("storage.googleapis.com");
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
}

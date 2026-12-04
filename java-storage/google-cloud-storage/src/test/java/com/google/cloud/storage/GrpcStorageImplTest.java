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
import com.google.api.gax.rpc.StreamController;
import com.google.api.gax.rpc.UnaryCallable;
import com.google.cloud.NoCredentials;
import com.google.cloud.WriteChannel;
import com.google.cloud.storage.Acl.User;
import com.google.cloud.storage.Retrying.Retrier;
import com.google.cloud.storage.Storage.BucketListOption;
import com.google.cloud.storage.Storage.CopyRequest;
import com.google.cloud.storage.Storage.MoveBlobRequest;
import com.google.cloud.storage.UnifiedOpts.Opts;
import com.google.common.collect.ImmutableList;
import com.google.protobuf.ByteString;
import com.google.protobuf.Empty;
import com.google.storage.v2.Bucket;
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
import com.google.storage.v2.RewriteObjectRequest;
import com.google.storage.v2.RewriteResponse;
import com.google.storage.v2.StartResumableWriteRequest;
import com.google.storage.v2.StartResumableWriteResponse;
import com.google.storage.v2.StorageClient;
import com.google.storage.v2.StorageClient.ListBucketsPage;
import com.google.storage.v2.StorageClient.ListBucketsPagedResponse;
import com.google.storage.v2.UpdateObjectRequest;
import com.google.storage.v2.WriteObjectRequest;
import com.google.storage.v2.WriteObjectResponse;
import io.grpc.Status;
import io.opentelemetry.sdk.metrics.SdkMeterProvider;
import io.opentelemetry.sdk.metrics.data.LongPointData;
import io.opentelemetry.sdk.metrics.data.MetricData;
import io.opentelemetry.sdk.testing.exporter.InMemoryMetricReader;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.Collection;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import org.mockito.Mockito;

public final class GrpcStorageImplTest {

  private static final String BUCKET_NAME = "test-bucket";
  private static final String BLOB_NAME = "test-blob";

  @Rule public final TemporaryFolder tmpDir = new TemporaryFolder();

  private InMemoryMetricReader reader;
  private GrpcStorageOptions options;
  private TestStorageStub storageStub;
  private GrpcStorageImpl grpcStorage;

  @Before
  public void setUp() {
    reader = InMemoryMetricReader.create();
    SdkMeterProvider provider = SdkMeterProvider.builder().registerMetricReader(reader).build();
    options =
        GrpcStorageOptions.newBuilder()
            .setMeterProvider(provider)
            .setEnableOtelMetrics(true)
            .setProjectId("test-project")
            .setCredentials(NoCredentials.getInstance())
            .build();

    storageStub = new TestStorageStub();
    StorageClient storageClient = StorageClient.create(storageStub);
    Retrier retrier = options.createRetrier();

    grpcStorage =
        new GrpcStorageImpl(
            options,
            storageClient,
            null,
            ResponseContentLifecycleManager.noop(),
            null,
            retrier,
            Opts.empty());
  }

  @Test
  public void createBucket_recordsCreateBucketOperationMetric() {
    UnaryCallable<CreateBucketRequest, Bucket> createBucketCallable =
        TestStorageStub.mockCallable();
    storageStub.createBucketCallable = createBucketCallable;
    when(createBucketCallable.call(any(CreateBucketRequest.class), any(GrpcCallContext.class)))
        .thenReturn(Bucket.newBuilder().setName("projects/_/buckets/" + BUCKET_NAME).build());

    com.google.cloud.storage.Bucket createdBucket = grpcStorage.create(BucketInfo.of(BUCKET_NAME));
    assertThat(createdBucket).isNotNull();
    assertOperationCount("CreateBucket", STATUS_OK, 1L);
  }

  @Test
  public void getBlob_recordsGetObjectOperationMetric() {
    UnaryCallable<GetObjectRequest, Object> getObjectCallable = TestStorageStub.mockCallable();
    storageStub.getObjectCallable = getObjectCallable;
    when(getObjectCallable.call(any(GetObjectRequest.class), any(GrpcCallContext.class)))
        .thenReturn(
            Object.newBuilder()
                .setBucket("projects/_/buckets/" + BUCKET_NAME)
                .setName(BLOB_NAME)
                .build());

    Blob retrievedBlob = grpcStorage.get(BlobId.of(BUCKET_NAME, BLOB_NAME));
    assertThat(retrievedBlob).isNotNull();
    assertOperationCount("GetObject", STATUS_OK, 1L);
  }

  @Test
  public void deleteBlob_recordsDeleteObjectOperationMetric() {
    UnaryCallable<DeleteObjectRequest, Empty> deleteObjectCallable = TestStorageStub.mockCallable();
    storageStub.deleteObjectCallable = deleteObjectCallable;
    when(deleteObjectCallable.call(any(DeleteObjectRequest.class), any(GrpcCallContext.class)))
        .thenReturn(Empty.getDefaultInstance());

    boolean deleted = grpcStorage.delete(BlobId.of(BUCKET_NAME, BLOB_NAME));
    assertThat(deleted).isTrue();
    assertOperationCount("DeleteObject", STATUS_OK, 1L);
  }

  @Test
  public void updateBlob_recordsUpdateObjectOperationMetric() {
    UnaryCallable<UpdateObjectRequest, Object> updateObjectCallable =
        TestStorageStub.mockCallable();
    storageStub.updateObjectCallable = updateObjectCallable;
    when(updateObjectCallable.call(any(UpdateObjectRequest.class), any(GrpcCallContext.class)))
        .thenReturn(
            Object.newBuilder()
                .setBucket("projects/_/buckets/" + BUCKET_NAME)
                .setName(BLOB_NAME)
                .setContentType("text/plain")
                .build());

    Blob updatedBlob =
        grpcStorage.update(
            BlobInfo.newBuilder(BUCKET_NAME, BLOB_NAME).setContentType("text/plain").build());
    assertThat(updatedBlob).isNotNull();
    assertOperationCount("UpdateObject", STATUS_OK, 1L);
  }

  @Test
  public void restoreBlob_recordsRestoreObjectOperationMetric() {
    UnaryCallable<RestoreObjectRequest, Object> restoreObjectCallable =
        TestStorageStub.mockCallable();
    storageStub.restoreObjectCallable = restoreObjectCallable;
    when(restoreObjectCallable.call(any(RestoreObjectRequest.class), any(GrpcCallContext.class)))
        .thenReturn(
            Object.newBuilder()
                .setBucket("projects/_/buckets/" + BUCKET_NAME)
                .setName(BLOB_NAME)
                .setGeneration(1L)
                .build());

    Blob restoredBlob = grpcStorage.restore(BlobId.of(BUCKET_NAME, BLOB_NAME, 1L));
    assertThat(restoredBlob).isNotNull();
    assertOperationCount("RestoreObject", STATUS_OK, 1L);
  }

  @Test
  public void moveBlob_recordsMoveObjectOperationMetric() {
    UnaryCallable<MoveObjectRequest, Object> moveObjectCallable = TestStorageStub.mockCallable();
    storageStub.moveObjectCallable = moveObjectCallable;
    when(moveObjectCallable.call(any(MoveObjectRequest.class), any(GrpcCallContext.class)))
        .thenReturn(
            Object.newBuilder()
                .setBucket("projects/_/buckets/" + BUCKET_NAME)
                .setName("dst-blob")
                .build());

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
  @SuppressWarnings("unchecked")
  public void deleteBlob_onNonExistentObject_returnsFalseWithErrorTypeNotFound() {
    UnaryCallable<DeleteObjectRequest, Empty> deleteObjectCallable = TestStorageStub.mockCallable();
    storageStub.deleteObjectCallable = deleteObjectCallable;
    when(deleteObjectCallable.call(any(DeleteObjectRequest.class), any(GrpcCallContext.class)))
        .thenThrow(
            new NotFoundException(
                "Not Found", null, GrpcStatusCode.of(Status.Code.NOT_FOUND), false));

    boolean deleted = grpcStorage.delete(BlobId.of(BUCKET_NAME, "non-existent"));
    assertThat(deleted).isFalse();

    // Verify operations metric records STATUS_NOT_FOUND and not STATUS_OK
    assertOperationCount("DeleteObject", STATUS_NOT_FOUND, 1L);
    assertOperationCount("DeleteObject", STATUS_OK, 0L);
  }

  @Test
  public void deleteBucket_onNonExistentBucket_returnsFalseWithErrorTypeNotFound() {
    UnaryCallable<DeleteBucketRequest, Empty> deleteBucketCallable = TestStorageStub.mockCallable();
    storageStub.deleteBucketCallable = deleteBucketCallable;
    when(deleteBucketCallable.call(any(DeleteBucketRequest.class), any(GrpcCallContext.class)))
        .thenThrow(
            new NotFoundException(
                "Not Found", null, GrpcStatusCode.of(Status.Code.NOT_FOUND), false));

    boolean deleted = grpcStorage.delete(BUCKET_NAME);
    assertThat(deleted).isFalse();

    assertOperationCount("DeleteBucket", STATUS_NOT_FOUND, 1L);
    assertOperationCount("DeleteBucket", STATUS_OK, 0L);
  }

  @Test
  public void getBucketAndBlob_onNonExistent_returnsNullWithErrorTypeNotFound() {
    UnaryCallable<GetBucketRequest, Bucket> getBucketCallable = TestStorageStub.mockCallable();
    storageStub.getBucketCallable = getBucketCallable;
    when(getBucketCallable.call(any(GetBucketRequest.class), any(GrpcCallContext.class)))
        .thenThrow(
            new NotFoundException(
                "Not Found", null, GrpcStatusCode.of(Status.Code.NOT_FOUND), false));

    assertThat(grpcStorage.get(BUCKET_NAME)).isNull();
    assertOperationCount("GetBucket", STATUS_NOT_FOUND, 1L);
    assertOperationCount("GetBucket", STATUS_OK, 0L);

    UnaryCallable<GetObjectRequest, Object> getObjectCallable = TestStorageStub.mockCallable();
    storageStub.getObjectCallable = getObjectCallable;
    when(getObjectCallable.call(any(GetObjectRequest.class), any(GrpcCallContext.class)))
        .thenThrow(
            new NotFoundException(
                "Not Found", null, GrpcStatusCode.of(Status.Code.NOT_FOUND), false));

    assertThat(grpcStorage.get(BlobId.of(BUCKET_NAME, "non-existent"))).isNull();
    assertOperationCount("GetObject", STATUS_NOT_FOUND, 1L);
    assertOperationCount("GetObject", STATUS_OK, 0L);
  }

  @Test
  public void deleteAclAndDefaultAcl_onNonExistent_returnsFalseWithErrorTypeNotFound() {
    UnaryCallable<GetBucketRequest, Bucket> getBucketCallable = TestStorageStub.mockCallable();
    storageStub.getBucketCallable = getBucketCallable;
    when(getBucketCallable.call(any(GetBucketRequest.class), any(GrpcCallContext.class)))
        .thenThrow(
            new NotFoundException(
                "Not Found", null, GrpcStatusCode.of(Status.Code.NOT_FOUND), false));

    UnaryCallable<GetObjectRequest, Object> getObjectCallable = TestStorageStub.mockCallable();
    storageStub.getObjectCallable = getObjectCallable;
    when(getObjectCallable.call(any(GetObjectRequest.class), any(GrpcCallContext.class)))
        .thenThrow(
            new NotFoundException(
                "Not Found", null, GrpcStatusCode.of(Status.Code.NOT_FOUND), false));

    User entity = User.ofAllAuthenticatedUsers();
    assertThat(grpcStorage.deleteAcl(BUCKET_NAME, entity)).isFalse();
    assertOperationCount("DeleteBucketACL", STATUS_NOT_FOUND, 1L);
    assertOperationCount("DeleteBucketACL", STATUS_OK, 0L);

    assertThat(grpcStorage.deleteDefaultAcl(BUCKET_NAME, entity)).isFalse();
    assertOperationCount("DeleteDefaultObjectACL", STATUS_NOT_FOUND, 1L);
    assertOperationCount("DeleteDefaultObjectACL", STATUS_OK, 0L);

    assertThat(grpcStorage.deleteAcl(BlobId.of(BUCKET_NAME, BLOB_NAME), entity)).isFalse();
    assertOperationCount("DeleteObjectACL", STATUS_NOT_FOUND, 1L);
    assertOperationCount("DeleteObjectACL", STATUS_OK, 0L);
  }

  @Test
  public void pcuSubOperations_doNotEmitTopLevelOperations_andInternalObjectGetThrowsOn404() {
    UnaryCallable<GetObjectRequest, Object> getObjectCallable = TestStorageStub.mockCallable();
    storageStub.getObjectCallable = getObjectCallable;
    when(getObjectCallable.call(any(GetObjectRequest.class), any(GrpcCallContext.class)))
        .thenReturn(
            Object.newBuilder()
                .setBucket("projects/_/buckets/" + BUCKET_NAME)
                .setName(BLOB_NAME)
                .build())
        .thenThrow(
            new NotFoundException(
                "Not Found", null, GrpcStatusCode.of(Status.Code.NOT_FOUND), false));

    UnaryCallable<DeleteObjectRequest, Empty> deleteObjectCallable = TestStorageStub.mockCallable();
    storageStub.deleteObjectCallable = deleteObjectCallable;
    when(deleteObjectCallable.call(any(DeleteObjectRequest.class), any(GrpcCallContext.class)))
        .thenReturn(Empty.getDefaultInstance());

    BlobId blobId = BlobId.of(BUCKET_NAME, BLOB_NAME);
    BlobInfo info = grpcStorage.internalObjectGet(blobId, Opts.empty());
    assertThat(info).isNotNull();
    grpcStorage.internalObjectDelete(blobId, Opts.empty());

    assertOperationCount("GetObject", STATUS_OK, 0L);
    assertOperationCount("DeleteObject", STATUS_OK, 0L);

    // Verify internalObjectGet throws on 404 rather than returning null
    assertThrows(StorageException.class, () -> grpcStorage.internalObjectGet(blobId, Opts.empty()));
    assertOperationCount("GetObject", STATUS_NOT_FOUND, 0L);
  }

  @Test
  public void listBuckets_getNextPage_recordsSingleOperationAndMultipleAttempts() {
    ListBucketsPage page1 = stubTwoPageListBuckets();

    Page<com.google.cloud.storage.Bucket> firstBucketPage = grpcStorage.list();
    Page<com.google.cloud.storage.Bucket> secondBucketPage = firstBucketPage.getNextPage();
    assertThat(secondBucketPage).isNotNull();
    assertOperationCount("ListBuckets", STATUS_OK, 1L);
    assertAttemptCount("ListBuckets", 2L);
    verify(page1).getNextPage();
  }

  @Test
  public void listBuckets_iterateAll_recordsSingleOperationAndMultipleAttempts() {
    stubTwoPageListBuckets();

    Page<com.google.cloud.storage.Bucket> firstBucketPage = grpcStorage.list();
    ImmutableList<com.google.cloud.storage.Bucket> allBuckets =
        ImmutableList.copyOf(firstBucketPage.iterateAll());
    assertThat(allBuckets).hasSize(2);
    assertOperationCount("ListBuckets", STATUS_OK, 1L);
    assertAttemptCount("ListBuckets", 2L);
  }

  @Test
  public void
      listBuckets_transformingPageDecorator_lastPageGetNextPageReturnsNull_metricsEnabled() {
    ListBucketsPage lastPage = stubSinglePageListBuckets(storageStub);

    Page<com.google.cloud.storage.Bucket> page = grpcStorage.list();
    assertThat(page.hasNextPage()).isFalse();
    assertThat(page.getNextPage()).isNull();
    verify(lastPage, never()).getNextPage();
    assertOperationCount("ListBuckets", STATUS_OK, 1L);
    assertAttemptCount("ListBuckets", 1L);
  }

  @Test
  public void
      listBuckets_transformingPageDecorator_lastPageGetNextPageReturnsNull_metricsDisabled() {
    GrpcStorageOptions disabledOptions =
        GrpcStorageOptions.newBuilder()
            .setEnableOtelMetrics(false)
            .setProjectId("test-project")
            .setCredentials(NoCredentials.getInstance())
            .build();
    TestStorageStub disabledStub = new TestStorageStub();
    GrpcStorageImpl disabledStorage =
        new GrpcStorageImpl(
            disabledOptions,
            StorageClient.create(disabledStub),
            null,
            ResponseContentLifecycleManager.noop(),
            null,
            disabledOptions.createRetrier(),
            Opts.empty());

    ListBucketsPage lastPage = stubSinglePageListBuckets(disabledStub);

    Page<com.google.cloud.storage.Bucket> page = disabledStorage.list();
    assertThat(page.hasNextPage()).isFalse();
    assertThat(page.getNextPage()).isNull();
    verify(lastPage, never()).getNextPage();
  }

  @Test
  public void listBuckets_partialSuccessPagination_recordsSingleOperationAndMultipleAttempts() {
    Bucket bucketProto1 = Bucket.newBuilder().setName("projects/_/buckets/b1").build();
    Bucket bucketProto2 = Bucket.newBuilder().setName("projects/_/buckets/b2").build();
    UnaryCallable<ListBucketsRequest, ListBucketsResponse> listBucketsCallable =
        TestStorageStub.mockCallable();
    storageStub.listBucketsCallable = listBucketsCallable;
    when(listBucketsCallable.call(any(ListBucketsRequest.class), any(GrpcCallContext.class)))
        .thenReturn(
            ListBucketsResponse.newBuilder()
                .addBuckets(bucketProto1)
                .setNextPageToken("token-2")
                .build(),
            ListBucketsResponse.newBuilder().addBuckets(bucketProto2).build());

    Page<com.google.cloud.storage.Bucket> partialPage1 =
        grpcStorage.list(BucketListOption.returnPartialSuccess(true));
    Page<com.google.cloud.storage.Bucket> partialPage2 = partialPage1.getNextPage();
    assertThat(partialPage2).isNotNull();
    assertOperationCount("ListBuckets", STATUS_OK, 1L);
    assertAttemptCount("ListBuckets", 2L);
  }

  @Test
  public void listObjects_pagination_recordsSingleOperationAndMultipleAttempts() {
    UnaryCallable<ListObjectsRequest, ListObjectsResponse> listObjectsCallable =
        TestStorageStub.mockCallable();
    storageStub.listObjectsCallable = listObjectsCallable;
    Object obj1 =
        Object.newBuilder().setBucket("projects/_/buckets/" + BUCKET_NAME).setName("o1").build();
    Object obj2 =
        Object.newBuilder().setBucket("projects/_/buckets/" + BUCKET_NAME).setName("o2").build();
    when(listObjectsCallable.call(any(ListObjectsRequest.class), any(GrpcCallContext.class)))
        .thenReturn(
            ListObjectsResponse.newBuilder()
                .addObjects(obj1)
                .setNextPageToken("obj-token-2")
                .build(),
            ListObjectsResponse.newBuilder().addObjects(obj2).build());

    Page<Blob> firstObjectPage = grpcStorage.list(BUCKET_NAME);
    Page<Blob> secondObjectPage = firstObjectPage.getNextPage();
    assertThat(secondObjectPage).isNotNull();
    assertOperationCount("ListObjects", STATUS_OK, 1L);
    assertAttemptCount("ListObjects", 2L);
  }

  private ListBucketsPage stubTwoPageListBuckets() {
    UnaryCallable<ListBucketsRequest, ListBucketsPagedResponse> listBucketsPagedCallable =
        TestStorageStub.mockCallable();
    storageStub.listBucketsPagedCallable = listBucketsPagedCallable;

    ListBucketsPagedResponse pagedResp =
        Mockito.mock(ListBucketsPagedResponse.class, Mockito.withSettings().withoutAnnotations());
    ListBucketsPage page1 =
        Mockito.mock(ListBucketsPage.class, Mockito.withSettings().withoutAnnotations());
    ListBucketsPage page2 =
        Mockito.mock(ListBucketsPage.class, Mockito.withSettings().withoutAnnotations());
    Bucket bucketProto1 = Bucket.newBuilder().setName("projects/_/buckets/b1").build();
    Bucket bucketProto2 = Bucket.newBuilder().setName("projects/_/buckets/b2").build();

    when(pagedResp.getPage()).thenReturn(page1);
    when(page1.hasNextPage()).thenReturn(true);
    when(page1.getNextPage()).thenReturn(page2);
    when(page1.getValues()).thenReturn(ImmutableList.of(bucketProto1));
    when(page2.hasNextPage()).thenReturn(false);
    when(page2.getValues()).thenReturn(ImmutableList.of(bucketProto2));
    when(listBucketsPagedCallable.call(any(ListBucketsRequest.class), any(GrpcCallContext.class)))
        .thenReturn(pagedResp);
    return page1;
  }

  private ListBucketsPage stubSinglePageListBuckets(TestStorageStub stub) {
    UnaryCallable<ListBucketsRequest, ListBucketsPagedResponse> listBucketsPagedCallable =
        TestStorageStub.mockCallable();
    stub.listBucketsPagedCallable = listBucketsPagedCallable;

    ListBucketsPagedResponse pagedResp =
        Mockito.mock(ListBucketsPagedResponse.class, Mockito.withSettings().withoutAnnotations());
    ListBucketsPage lastPage =
        Mockito.mock(ListBucketsPage.class, Mockito.withSettings().withoutAnnotations());
    Bucket bucketProto1 = Bucket.newBuilder().setName("projects/_/buckets/b1").build();

    when(pagedResp.getPage()).thenReturn(lastPage);
    when(lastPage.hasNextPage()).thenReturn(false);
    when(lastPage.getValues()).thenReturn(ImmutableList.of(bucketProto1));
    when(listBucketsPagedCallable.call(any(ListBucketsRequest.class), any(GrpcCallContext.class)))
        .thenReturn(pagedResp);
    return lastPage;
  }

  @Test
  public void updateBucketAndBlob_withNoModifiedFields_recordsUpdateOperationMetrics() {
    UnaryCallable<GetBucketRequest, Bucket> getBucketCallable = TestStorageStub.mockCallable();
    storageStub.getBucketCallable = getBucketCallable;
    when(getBucketCallable.call(any(GetBucketRequest.class), any(GrpcCallContext.class)))
        .thenReturn(Bucket.newBuilder().setName("projects/_/buckets/" + BUCKET_NAME).build());

    UnaryCallable<GetObjectRequest, Object> getObjectCallable = TestStorageStub.mockCallable();
    storageStub.getObjectCallable = getObjectCallable;
    when(getObjectCallable.call(any(GetObjectRequest.class), any(GrpcCallContext.class)))
        .thenReturn(
            Object.newBuilder()
                .setBucket("projects/_/buckets/" + BUCKET_NAME)
                .setName(BLOB_NAME)
                .build());

    BucketInfo unmodifiedBucket = BucketInfo.of(BUCKET_NAME);
    assertThat(unmodifiedBucket.getModifiedFields()).isEmpty();
    com.google.cloud.storage.Bucket updatedBucket = grpcStorage.update(unmodifiedBucket);
    assertThat(updatedBucket).isNotNull();
    assertOperationCount("UpdateBucket", STATUS_OK, 1L);
    assertOperationCount("GetBucket", STATUS_OK, 0L);

    BlobInfo unmodifiedBlob = BlobInfo.newBuilder(BUCKET_NAME, BLOB_NAME).build();
    assertThat(unmodifiedBlob.getModifiedFields()).isEmpty();
    Blob updatedBlob = grpcStorage.update(unmodifiedBlob);
    assertThat(updatedBlob).isNotNull();
    assertOperationCount("UpdateObject", STATUS_OK, 1L);
    assertOperationCount("GetObject", STATUS_OK, 0L);
  }

  @Test
  @SuppressWarnings("unchecked")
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
            .setResource(
                Object.newBuilder()
                    .setBucket("projects/_/buckets/" + BUCKET_NAME)
                    .setName("dst-blob")
                    .build())
            .build();

    when(rewriteObjectCallable.call(any(RewriteObjectRequest.class), any(GrpcCallContext.class)))
        .thenReturn(initialResp, doneResp);

    CopyWriter writer =
        grpcStorage.copy(
            CopyRequest.newBuilder()
                .setSource(BUCKET_NAME, BLOB_NAME)
                .setTarget(BlobId.of(BUCKET_NAME, "dst-blob"))
                .build());

    // Initial step returned done=false, so top-level operation is not recorded yet
    assertThat(writer.isDone()).isFalse();
    assertOperationCount("RewriteObject", STATUS_OK, 0L);

    // Copying chunk completes rewrite using bound multiContext
    writer.copyChunk();
    assertThat(writer.isDone()).isTrue();

    // Multi-step operation is completed once
    assertOperationCount("RewriteObject", STATUS_OK, 1L);

    // Calling getResult returns blob without double-recording
    Blob result = writer.getResult();
    assertThat(result).isNotNull();
    assertOperationCount("RewriteObject", STATUS_OK, 1L);

    // Verify 2 attempts were recorded under RewriteObject
    assertAttemptCount("RewriteObject", 2L);
  }

  @Test
  public void readAllBytes_ioExceptionWrappedStorageException_recordsUnwrappedErrorType() {
    stubMidStreamReadFailure(
        new NotFoundException("Not Found", null, GrpcStatusCode.of(Status.Code.NOT_FOUND), false));

    StorageException thrown =
        assertThrows(
            StorageException.class,
            () -> grpcStorage.readAllBytes(BlobId.of(BUCKET_NAME, BLOB_NAME)));
    assertThat(thrown.getCode()).isEqualTo(404);
    assertOperationCount("ReadObject", STATUS_NOT_FOUND, 1L);
    assertOperationCount("ReadObject", STATUS_CONNECTION_ERROR, 0L);
    assertOperationCount("ReadObject", STATUS_OK, 0L);
  }

  @Test
  public void
      downloadToOutputStream_ioExceptionWrappedStorageException_recordsUnwrappedErrorType() {
    stubMidStreamReadFailure(
        new NotFoundException("Not Found", null, GrpcStatusCode.of(Status.Code.NOT_FOUND), false));

    ByteArrayOutputStream out = new ByteArrayOutputStream();
    StorageException thrown =
        assertThrows(
            StorageException.class,
            () -> grpcStorage.downloadTo(BlobId.of(BUCKET_NAME, BLOB_NAME), out));
    assertThat(thrown.getCode()).isEqualTo(404);
    assertOperationCount("ReadObject", STATUS_NOT_FOUND, 1L);
    assertOperationCount("ReadObject", STATUS_CONNECTION_ERROR, 0L);
    assertOperationCount("ReadObject", STATUS_OK, 0L);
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
  public void createFromInputStream_preservesMetricsContextAcrossCallContextMerge() {
    AtomicReference<GrpcCallContext> capturedCtx = captureWriteObjectContext();

    Blob blob =
        grpcStorage.create(
            BlobInfo.newBuilder(BUCKET_NAME, BLOB_NAME).build(),
            new ByteArrayInputStream("hello".getBytes(StandardCharsets.UTF_8)));

    assertThat(blob).isNotNull();
    assertThat(capturedCtx.get()).isNotNull();
    assertThat(
            capturedCtx
                .get()
                .getCallOptions()
                .getOption(StorageMetricsContext.GRPC_CALL_OPTIONS_KEY))
        .isNotNull();
    assertOperationCount("WriteObject", STATUS_OK, 1L);
  }

  @Test
  public void internalDirectUpload_preservesMetricsContextAcrossCallContextMerge() {
    AtomicReference<GrpcCallContext> capturedCtx = captureWriteObjectContext();

    Blob blob =
        grpcStorage.create(
            BlobInfo.newBuilder(BUCKET_NAME, BLOB_NAME).build(),
            "hello".getBytes(StandardCharsets.UTF_8));

    assertThat(blob).isNotNull();
    assertThat(capturedCtx.get()).isNotNull();
    assertThat(
            capturedCtx
                .get()
                .getCallOptions()
                .getOption(StorageMetricsContext.GRPC_CALL_OPTIONS_KEY))
        .isNotNull();
    assertOperationCount("WriteObject", STATUS_OK, 1L);
  }

  @Test
  public void writer_preservesMetricsContextAcrossCallContextMerge() throws IOException {
    stubStartResumableWrite();
    AtomicReference<GrpcCallContext> capturedCtx = captureWriteObjectContext();

    try (WriteChannel writer =
        grpcStorage.writer(BlobInfo.newBuilder(BUCKET_NAME, BLOB_NAME).build())) {
      writer.write(ByteBuffer.wrap("hello".getBytes(StandardCharsets.UTF_8)));
    }

    assertThat(capturedCtx.get()).isNotNull();
    assertThat(
            capturedCtx
                .get()
                .getCallOptions()
                .getOption(StorageMetricsContext.GRPC_CALL_OPTIONS_KEY))
        .isNotNull();
    assertOperationCount("WriteObject", STATUS_OK, 1L);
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
    assertThat(capturedCtx.get()).isNotNull();
    assertThat(
            capturedCtx
                .get()
                .getCallOptions()
                .getOption(StorageMetricsContext.GRPC_CALL_OPTIONS_KEY))
        .isNotNull();
    assertOperationCount("WriteObject", STATUS_OK, 1L);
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
    assertThat(capturedCtx.get()).isNotNull();
    assertThat(
            capturedCtx
                .get()
                .getCallOptions()
                .getOption(StorageMetricsContext.GRPC_CALL_OPTIONS_KEY))
        .isNotNull();
    assertOperationCount("WriteObject", STATUS_OK, 1L);
  }

  @Test
  public void createFromPath_nonExistentFile_throwsWithoutRecordingZeroRequestBodySize() {
    Path missing = tmpDir.getRoot().toPath().resolve("missing.bin");
    assertThrows(
        NoSuchFileException.class,
        () -> grpcStorage.createFrom(BlobInfo.newBuilder(BUCKET_NAME, BLOB_NAME).build(), missing));

    Collection<MetricData> collected = reader.collectAllMetrics();
    assertThat(
            collected.stream()
                .anyMatch(
                    md ->
                        md.getName()
                            .equals(
                                StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_REQUEST_BODY_SIZE)))
        .isFalse();
  }

  private void stubMidStreamReadFailure(Throwable streamError) {
    storageStub.readObjectCallable =
        new ServerStreamingCallable<ReadObjectRequest, ReadObjectResponse>() {
          @Override
          public void call(
              ReadObjectRequest request,
              ResponseObserver<ReadObjectResponse> responseObserver,
              ApiCallContext context) {
            StreamController controller = Mockito.mock(StreamController.class);
            responseObserver.onStart(controller);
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
              private long totalSize = 0L;

              @Override
              public void onNext(WriteObjectRequest value) {
                if (value.hasChecksummedData()) {
                  totalSize += value.getChecksummedData().getContent().size();
                }
              }

              @Override
              public void onError(Throwable t) {
                responseObserver.onError(t);
              }

              @Override
              public void onCompleted() {
                responseObserver.onNext(
                    WriteObjectResponse.newBuilder()
                        .setResource(
                            Object.newBuilder()
                                .setBucket("projects/_/buckets/" + BUCKET_NAME)
                                .setName(BLOB_NAME)
                                .setSize(totalSize)
                                .build())
                        .build());
                responseObserver.onCompleted();
              }
            };
          }
        };
    return capturedCtx;
  }

  @SuppressWarnings("unchecked")
  private void stubStartResumableWrite() {
    UnaryCallable<StartResumableWriteRequest, StartResumableWriteResponse> startCallable =
        TestStorageStub.mockCallable();
    storageStub.startResumableWriteCallable = startCallable;
    when(startCallable.withDefaultCallContext(any(GrpcCallContext.class)))
        .thenReturn(startCallable);
    when(startCallable.call(any(StartResumableWriteRequest.class)))
        .thenReturn(StartResumableWriteResponse.newBuilder().setUploadId("upload-1").build());
    when(startCallable.call(any(StartResumableWriteRequest.class), any(GrpcCallContext.class)))
        .thenReturn(StartResumableWriteResponse.newBuilder().setUploadId("upload-1").build());

    UnaryCallable<QueryWriteStatusRequest, QueryWriteStatusResponse> queryCallable =
        TestStorageStub.mockCallable();
    storageStub.queryWriteStatusCallable = queryCallable;
    when(queryCallable.withDefaultCallContext(any(GrpcCallContext.class)))
        .thenReturn(queryCallable);
  }

  private void assertOperationCount(String operation, String errorType, long expectedCount) {
    Collection<MetricData> collected = reader.collectAllMetrics();
    long count = 0;
    for (MetricData md : collected) {
      if (md.getName().equals(METRIC_GCP_STORAGE_CLIENT_OPERATIONS)) {
        for (LongPointData point : md.getLongSumData().getPoints()) {
          String op = point.getAttributes().get(KEY_GCP_STORAGE_OPERATION);
          String err = point.getAttributes().get(KEY_ERROR_TYPE);
          if (operation.equals(op) && errorType.equals(err)) {
            count += point.getValue();
          }
        }
      }
    }
    assertThat(count).isEqualTo(expectedCount);
  }

  private void assertAttemptCount(String operation, long expectedCount) {
    Collection<MetricData> collected = reader.collectAllMetrics();
    long count = 0;
    for (MetricData md : collected) {
      if (md.getName().equals(METRIC_GCP_STORAGE_CLIENT_ATTEMPTS)) {
        for (LongPointData point : md.getLongSumData().getPoints()) {
          String op = point.getAttributes().get(KEY_GCP_STORAGE_OPERATION);
          if (operation.equals(op)) {
            count += point.getValue();
          }
        }
      }
    }
    assertThat(count).isEqualTo(expectedCount);
  }
}

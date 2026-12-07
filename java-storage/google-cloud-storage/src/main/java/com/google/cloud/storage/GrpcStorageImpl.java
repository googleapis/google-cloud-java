/*
 * Copyright 2022 Google LLC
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

import static com.google.cloud.storage.ByteSizeConstants._16MiB;
import static com.google.cloud.storage.ByteSizeConstants._1MiB;
import static com.google.cloud.storage.ByteSizeConstants._256KiB;
import static com.google.cloud.storage.CrossTransportUtils.fmtMethodName;
import static com.google.cloud.storage.CrossTransportUtils.throwHttpJsonOnly;
import static com.google.cloud.storage.StorageV2ProtoUtils.bucketAclEntityOrAltEq;
import static com.google.cloud.storage.StorageV2ProtoUtils.objectAclEntityOrAltEq;
import static com.google.cloud.storage.Utils.bucketNameCodec;
import static com.google.cloud.storage.Utils.ifNonNull;
import static com.google.cloud.storage.Utils.projectNameCodec;
import static com.google.common.base.MoreObjects.firstNonNull;
import static java.util.Objects.requireNonNull;

import com.google.api.core.ApiFuture;
import com.google.api.core.ApiFutures;
import com.google.api.core.BetaApi;
import com.google.api.core.SettableApiFuture;
import com.google.api.gax.grpc.GrpcCallContext;
import com.google.api.gax.paging.AbstractPage;
import com.google.api.gax.paging.Page;
import com.google.api.gax.retrying.ResultRetryAlgorithm;
import com.google.api.gax.rpc.ApiCallContext;
import com.google.api.gax.rpc.ApiException;
import com.google.api.gax.rpc.ApiExceptions;
import com.google.api.gax.rpc.ApiStreamObserver;
import com.google.api.gax.rpc.ClientStreamingCallable;
import com.google.api.gax.rpc.NotFoundException;
import com.google.api.gax.rpc.UnaryCallable;
import com.google.cloud.BaseService;
import com.google.cloud.BaseServiceException;
import com.google.cloud.Policy;
import com.google.cloud.WriteChannel;
import com.google.cloud.storage.Acl.Entity;
import com.google.cloud.storage.BidiUploadState.AppendableUploadState;
import com.google.cloud.storage.BlobWriteSessionConfig.WriterFactory;
import com.google.cloud.storage.BufferedWritableByteChannelSession.BufferedWritableByteChannel;
import com.google.cloud.storage.Conversions.Decoder;
import com.google.cloud.storage.GrpcUtils.ZeroCopyServerStreamingCallable;
import com.google.cloud.storage.HmacKey.HmacKeyMetadata;
import com.google.cloud.storage.HmacKey.HmacKeyState;
import com.google.cloud.storage.PostPolicyV4.PostConditionsV4;
import com.google.cloud.storage.PostPolicyV4.PostFieldsV4;
import com.google.cloud.storage.Retrying.Retrier;
import com.google.cloud.storage.Retrying.RetrierWithAlg;
import com.google.cloud.storage.Storage.ComposeRequest.SourceBlob;
import com.google.cloud.storage.UnbufferedReadableByteChannelSession.UnbufferedReadableByteChannel;
import com.google.cloud.storage.UnbufferedWritableByteChannelSession.UnbufferedWritableByteChannel;
import com.google.cloud.storage.UnifiedOpts.BucketListOpt;
import com.google.cloud.storage.UnifiedOpts.BucketSourceOpt;
import com.google.cloud.storage.UnifiedOpts.BucketTargetOpt;
import com.google.cloud.storage.UnifiedOpts.Fields;
import com.google.cloud.storage.UnifiedOpts.Mapper;
import com.google.cloud.storage.UnifiedOpts.NamedField;
import com.google.cloud.storage.UnifiedOpts.ObjectListOpt;
import com.google.cloud.storage.UnifiedOpts.ObjectSourceOpt;
import com.google.cloud.storage.UnifiedOpts.ObjectTargetOpt;
import com.google.cloud.storage.UnifiedOpts.Opts;
import com.google.cloud.storage.UnifiedOpts.ProjectId;
import com.google.cloud.storage.UnifiedOpts.UserProject;
import com.google.common.annotations.VisibleForTesting;
import com.google.common.base.Suppliers;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Streams;
import com.google.common.io.ByteStreams;
import com.google.common.io.CountingInputStream;
import com.google.common.util.concurrent.MoreExecutors;
import com.google.iam.v1.GetIamPolicyRequest;
import com.google.iam.v1.SetIamPolicyRequest;
import com.google.iam.v1.TestIamPermissionsRequest;
import com.google.storage.v2.AppendObjectSpec;
import com.google.storage.v2.BidiReadObjectRequest;
import com.google.storage.v2.BidiReadObjectSpec;
import com.google.storage.v2.BidiWriteObjectRequest;
import com.google.storage.v2.BucketAccessControl;
import com.google.storage.v2.ComposeObjectRequest;
import com.google.storage.v2.ComposeObjectRequest.SourceObject;
import com.google.storage.v2.CreateBucketRequest;
import com.google.storage.v2.DeleteBucketRequest;
import com.google.storage.v2.DeleteObjectRequest;
import com.google.storage.v2.GetBucketRequest;
import com.google.storage.v2.GetObjectRequest;
import com.google.storage.v2.ListBucketsRequest;
import com.google.storage.v2.ListObjectsRequest;
import com.google.storage.v2.ListObjectsResponse;
import com.google.storage.v2.LockBucketRetentionPolicyRequest;
import com.google.storage.v2.MoveObjectRequest;
import com.google.storage.v2.Object;
import com.google.storage.v2.ObjectAccessControl;
import com.google.storage.v2.ReadObjectRequest;
import com.google.storage.v2.ReadObjectResponse;
import com.google.storage.v2.RestoreObjectRequest;
import com.google.storage.v2.RewriteObjectRequest;
import com.google.storage.v2.RewriteResponse;
import com.google.storage.v2.StorageClient;
import com.google.storage.v2.UpdateBucketRequest;
import com.google.storage.v2.UpdateObjectRequest;
import com.google.storage.v2.WriteObjectRequest;
import com.google.storage.v2.WriteObjectResponse;
import com.google.storage.v2.WriteObjectSpec;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URL;
import java.nio.ByteBuffer;
import java.nio.channels.Channels;
import java.nio.channels.ReadableByteChannel;
import java.nio.channels.WritableByteChannel;
import java.nio.file.Files;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.Spliterator;
import java.util.Spliterators.AbstractSpliterator;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.jspecify.annotations.Nullable;

final class GrpcStorageImpl extends BaseService<StorageOptions>
    implements Storage, StorageInternal {

  private static final byte[] ZERO_BYTES = new byte[0];
  private static final Set<OpenOption> READ_OPS = ImmutableSet.of(StandardOpenOption.READ);
  private static final Set<OpenOption> WRITE_OPS =
      ImmutableSet.of(
          StandardOpenOption.WRITE,
          StandardOpenOption.CREATE,
          StandardOpenOption.TRUNCATE_EXISTING);
  private static final BucketSourceOption[] EMPTY_BUCKET_SOURCE_OPTIONS = new BucketSourceOption[0];

  private static final Opts<Fields> ALL_BLOB_FIELDS =
      Opts.from(UnifiedOpts.fields(ImmutableSet.copyOf(BlobField.values())));
  private static final Opts<Fields> ALL_BUCKET_FIELDS =
      // todo: b/308194853
      Opts.from(
          UnifiedOpts.fields(
              Arrays.stream(BucketField.values())
                  .filter(f -> !f.equals(BucketField.OBJECT_RETENTION))
                  .collect(ImmutableSet.toImmutableSet())));

  final StorageClient storageClient;
  final StorageDataClient storageDataClient;
  final ResponseContentLifecycleManager<ReadObjectResponse> responseContentLifecycleManager;
  final WriterFactory writerFactory;
  final GrpcConversions codecs;
  final GrpcRetryAlgorithmManager retryAlgorithmManager;
  final SyntaxDecoders syntaxDecoders;
  final Retrier retrier;

  // workaround for https://github.com/googleapis/java-storage/issues/1736
  private final Opts<UserProject> defaultOpts;
  @Deprecated private final Supplier<ProjectId> defaultProjectId;

  GrpcStorageImpl(
      GrpcStorageOptions options,
      StorageClient storageClient,
      StorageDataClient storageDataClient,
      ResponseContentLifecycleManager<ReadObjectResponse> responseContentLifecycleManager,
      WriterFactory writerFactory,
      Retrier retrier,
      Opts<UserProject> defaultOpts) {
    super(options);
    this.storageClient = storageClient;
    this.storageDataClient = storageDataClient;
    this.responseContentLifecycleManager = responseContentLifecycleManager;
    this.writerFactory = writerFactory;
    this.retrier = retrier;
    this.defaultOpts = defaultOpts;
    this.codecs = Conversions.grpc();
    this.retryAlgorithmManager = options.getRetryAlgorithmManager();
    this.syntaxDecoders = new SyntaxDecoders();
    this.defaultProjectId = Suppliers.memoize(() -> UnifiedOpts.projectId(options.getProjectId()));
  }

  @Override
  public void close() throws Exception {
    try (StorageClient s = storageClient;
        StorageDataClient ignore = storageDataClient) {
      s.shutdownNow();
      java.time.Duration terminationAwaitDuration = getOptions().getTerminationAwaitDuration();
      s.awaitTermination(terminationAwaitDuration.toMillis(), TimeUnit.MILLISECONDS);
    } finally {
      getOptions().closeStorageClientMetrics();
    }
  }

  @Override
  public Bucket create(BucketInfo bucketInfo, BucketTargetOption... options) {
    Opts<BucketTargetOpt> opts = Opts.unwrap(options).resolveFrom(bucketInfo).prepend(defaultOpts);
    GrpcCallContext grpcCallContext =
        opts.grpcMetadataMapper().apply(GrpcCallContext.createDefault());
    com.google.storage.v2.Bucket bucket = codecs.bucketInfo().encode(bucketInfo);
    CreateBucketRequest.Builder builder =
        CreateBucketRequest.newBuilder()
            .setBucket(bucket)
            .setBucketId(bucketInfo.getName())
            .setParent("projects/_");
    if (bucketInfo.getProject() == null) {
      builder.getBucketBuilder().setProject(projectNameCodec.encode(getOptions().getProjectId()));
    }
    CreateBucketRequest req = opts.createBucketsRequest().apply(builder).build();
    StorageMetricsContext metricsContext =
        StorageClientMetrics.createContext(getOptions().getStorageClientMetrics(), "CreateBucket");
    GrpcCallContext merge = Utils.merge(grpcCallContext, Retrying.newCallContext(metricsContext));
    return retrier.run(
        retryAlgorithmManager.getFor(req),
        () -> storageClient.createBucketCallable().call(req, merge),
        syntaxDecoders.bucket,
        metricsContext);
  }

  @Override
  public Blob create(BlobInfo blobInfo, BlobTargetOption... options) {
    return create(blobInfo, null, options);
  }

  @Override
  public Blob create(BlobInfo blobInfo, byte[] content, BlobTargetOption... options) {
    content = firstNonNull(content, ZERO_BYTES);
    return create(blobInfo, content, 0, content.length, options);
  }

  @Override
  public Blob create(
      BlobInfo blobInfo, byte[] content, int offset, int length, BlobTargetOption... options) {
    Opts<ObjectTargetOpt> opts = Opts.unwrap(options).resolveFrom(blobInfo);
    return internalDirectUpload(
            blobInfo,
            opts,
            ByteBuffer.wrap(content, offset, length),
            StorageClientMetrics.createContext(
                getOptions().getStorageClientMetrics(), "WriteObject"))
        .asBlob(this);
  }

  @Override
  public Blob create(BlobInfo blobInfo, InputStream content, BlobWriteOption... options) {
    requireNonNull(blobInfo, "blobInfo must be non null");
    InputStream inputStreamParam = firstNonNull(content, new ByteArrayInputStream(ZERO_BYTES));

    Opts<ObjectTargetOpt> optsWithDefaults = Opts.unwrap(options).prepend(defaultOpts);
    GrpcCallContext grpcCallContext =
        optsWithDefaults.grpcMetadataMapper().apply(GrpcCallContext.createDefault());
    WriteObjectRequest req = getWriteObjectRequest(blobInfo, optsWithDefaults);
    Hasher hasher = optsWithDefaults.getHasher();
    StorageMetricsContext metricsContext =
        StorageClientMetrics.createContext(getOptions().getStorageClientMetrics(), "WriteObject");
    GrpcCallContext merge = Utils.merge(grpcCallContext, Retrying.newCallContext(metricsContext));
    return retrier.run(
        Retrying.neverRetry(),
        () -> {
          UnbufferedWritableByteChannelSession<WriteObjectResponse> session =
              ResumableMedia.gapic()
                  .write()
                  .byteChannel(writeObjectCallable(merge, metricsContext))
                  .setByteStringStrategy(ByteStringStrategy.noCopy())
                  .setHasher(hasher)
                  .direct()
                  .unbuffered()
                  .setRequest(req)
                  .build();

          CountingInputStream countingStream =
              metricsContext != null ? new CountingInputStream(inputStreamParam) : null;
          try (UnbufferedWritableByteChannel c = session.open()) {
            ByteStreams.copy(
                Channels.newChannel(countingStream != null ? countingStream : inputStreamParam), c);
          } finally {
            if (countingStream != null) {
              metricsContext.setRequestBytes(countingStream.getCount());
            }
          }
          ApiFuture<WriteObjectResponse> responseApiFuture = session.getResult();
          return this.getBlob(responseApiFuture);
        },
        Decoder.identity(),
        metricsContext);
  }

  @Override
  public Blob createFrom(BlobInfo blobInfo, Path path, BlobWriteOption... options)
      throws IOException {
    return createFrom(blobInfo, path, _16MiB, options);
  }

  @Override
  public Blob createFrom(BlobInfo blobInfo, Path path, int bufferSize, BlobWriteOption... options)
      throws IOException {
    Opts<ObjectTargetOpt> opts = Opts.unwrap(options).resolveFrom(blobInfo).prepend(defaultOpts);
    return internalCreateFrom(path, blobInfo, opts);
  }

  @Override
  public Blob internalCreateFrom(Path path, BlobInfo info, Opts<ObjectTargetOpt> opts)
      throws IOException {
    requireNonNull(path, "path must be non null");
    if (Files.isDirectory(path)) {
      throw new StorageException(0, path + " is a directory");
    }
    long size = Files.size(path);

    StorageMetricsContext multiContext =
        StorageClientMetrics.createMultiStepContext(
            getOptions().getStorageClientMetrics(), "WriteObject");
    Throwable error = null;
    try {
      if (multiContext != null) {
        multiContext.setRequestBytes(size);
      }
      GrpcCallContext grpcCallContext =
          opts.grpcMetadataMapper().apply(GrpcCallContext.createDefault());
      GrpcCallContext callContextWithMetrics =
          multiContext != null ? multiContext.attach(grpcCallContext) : grpcCallContext;
      WriteObjectRequest req = getWriteObjectRequest(info, opts);

      ClientStreamingCallable<WriteObjectRequest, WriteObjectResponse> write =
          writeObjectCallable(grpcCallContext, multiContext);

      ApiFuture<ResumableWrite> start =
          startResumableWrite(grpcCallContext, req, opts, multiContext);
      ApiFuture<GrpcResumableSession> session2 =
          ApiFutures.transform(
              start,
              rw ->
                  ResumableSession.grpc(
                      retrier.withAlg(retryAlgorithmManager.idempotent(), multiContext),
                      write,
                      storageClient
                          .queryWriteStatusCallable()
                          .withDefaultCallContext(callContextWithMetrics),
                      rw,
                      opts.getHasher()),
              MoreExecutors.directExecutor());
      try {
        GrpcResumableSession got = session2.get();
        ResumableOperationResult<@Nullable Object> put = got.put(RewindableContent.of(path));
        Object object = put.getObject();
        if (object == null) {
          // if by some odd chance the put didn't get the Object, query for it.
          ResumableOperationResult<@Nullable Object> query = got.query();
          object = query.getObject();
        }
        return codecs.blobInfo().decode(object).asBlob(this);
      } catch (InterruptedException | ExecutionException e) {
        throw StorageException.coalesce(e);
      }
    } catch (Throwable t) {
      error = t;
      throw t;
    } finally {
      if (multiContext != null) {
        multiContext.recordOperation(getOptions().getStorageClientMetrics(), error);
      }
    }
  }

  @Override
  public Blob createFrom(BlobInfo blobInfo, InputStream content, BlobWriteOption... options)
      throws IOException {
    return createFrom(blobInfo, content, _16MiB, options);
  }

  @Override
  public Blob createFrom(
      BlobInfo blobInfo, InputStream in, int bufferSize, BlobWriteOption... options)
      throws IOException {
    requireNonNull(blobInfo, "blobInfo must be non null");

    StorageMetricsContext multiContext =
        StorageClientMetrics.createMultiStepContext(
            getOptions().getStorageClientMetrics(), "WriteObject");
    Throwable error = null;
    try {
      Opts<ObjectTargetOpt> opts = Opts.unwrap(options).resolveFrom(blobInfo).prepend(defaultOpts);
      GrpcCallContext grpcCallContext =
          opts.grpcMetadataMapper().apply(GrpcCallContext.createDefault());
      WriteObjectRequest req = getWriteObjectRequest(blobInfo, opts);

      ApiFuture<ResumableWrite> start =
          startResumableWrite(grpcCallContext, req, opts, multiContext);

      BufferedWritableByteChannelSession<WriteObjectResponse> session =
          ResumableMedia.gapic()
              .write()
              .byteChannel(writeObjectCallable(grpcCallContext, multiContext))
              .setHasher(opts.getHasher())
              .setByteStringStrategy(ByteStringStrategy.noCopy())
              .resumable()
              .withRetryConfig(retrier.withAlg(retryAlgorithmManager.idempotent(), multiContext))
              .buffered(Buffers.allocateAligned(bufferSize, _256KiB))
              .setStartAsync(start)
              .build();

      // Specifically not in the try-with, so we don't close the provided stream.
      InputStream inputStreamParam = firstNonNull(in, new ByteArrayInputStream(ZERO_BYTES));
      CountingInputStream countingStream =
          multiContext != null ? new CountingInputStream(inputStreamParam) : null;
      ReadableByteChannel src =
          Channels.newChannel(countingStream != null ? countingStream : inputStreamParam);
      try (BufferedWritableByteChannel dst = session.open()) {
        ByteStreams.copy(src, dst);
      } catch (Exception e) {
        throw StorageException.coalesce(e);
      } finally {
        if (countingStream != null) {
          multiContext.setRequestBytes(countingStream.getCount());
        }
      }
      return getBlob(session.getResult());
    } catch (Throwable t) {
      error = t;
      throw t;
    } finally {
      if (multiContext != null) {
        multiContext.recordOperation(getOptions().getStorageClientMetrics(), error);
      }
    }
  }

  @Override
  public Bucket get(String bucket, BucketGetOption... options) {
    Opts<BucketSourceOpt> unwrap = Opts.unwrap(options);
    return internalBucketGet(bucket, unwrap);
  }

  @Override
  public Bucket lockRetentionPolicy(BucketInfo bucket, BucketTargetOption... options) {
    Opts<BucketTargetOpt> opts = Opts.unwrap(options).resolveFrom(bucket).prepend(defaultOpts);
    GrpcCallContext grpcCallContext =
        opts.grpcMetadataMapper().apply(GrpcCallContext.createDefault());
    LockBucketRetentionPolicyRequest.Builder builder =
        LockBucketRetentionPolicyRequest.newBuilder()
            .setBucket(bucketNameCodec.encode(bucket.getName()));
    LockBucketRetentionPolicyRequest req =
        opts.lockBucketRetentionPolicyRequest().apply(builder).build();
    StorageMetricsContext metricsContext =
        StorageClientMetrics.createContext(
            getOptions().getStorageClientMetrics(), "LockBucketRetentionPolicy");
    GrpcCallContext merge = Utils.merge(grpcCallContext, Retrying.newCallContext(metricsContext));
    return retrier.run(
        retryAlgorithmManager.getFor(req),
        () -> storageClient.lockBucketRetentionPolicyCallable().call(req, merge),
        syntaxDecoders.bucket,
        metricsContext);
  }

  @Override
  public Blob get(String bucket, String blob, BlobGetOption... options) {
    return get(BlobId.of(bucket, blob), options);
  }

  @Override
  public Blob get(BlobId blob, BlobGetOption... options) {
    Opts<ObjectSourceOpt> unwrap = Opts.unwrap(options);
    return internalBlobGet(blob, unwrap);
  }

  @Override
  public Blob get(BlobId blob) {
    return get(blob, new BlobGetOption[0]);
  }

  @Override
  public Blob restore(BlobId blob, BlobRestoreOption... options) {
    Opts<ObjectSourceOpt> unwrap = Opts.unwrap(options);
    return internalObjectRestore(blob, unwrap);
  }

  private Blob internalObjectRestore(BlobId blobId, Opts<ObjectSourceOpt> opts) {
    Opts<ObjectSourceOpt> finalOpts = opts.prepend(defaultOpts).prepend(ALL_BLOB_FIELDS);
    GrpcCallContext grpcCallContext =
        finalOpts.grpcMetadataMapper().apply(GrpcCallContext.createDefault());
    RestoreObjectRequest.Builder builder =
        RestoreObjectRequest.newBuilder()
            .setBucket(bucketNameCodec.encode(blobId.getBucket()))
            .setObject(blobId.getName());
    ifNonNull(blobId.getGeneration(), builder::setGeneration);
    RestoreObjectRequest req = finalOpts.restoreObjectRequest().apply(builder).build();
    StorageMetricsContext metricsContext =
        StorageClientMetrics.createContext(getOptions().getStorageClientMetrics(), "RestoreObject");
    GrpcCallContext merge = Utils.merge(grpcCallContext, Retrying.newCallContext(metricsContext));
    return retrier.run(
        retryAlgorithmManager.getFor(req),
        () -> storageClient.restoreObjectCallable().call(req, merge),
        resp -> {
          BlobInfo tmp = codecs.blobInfo().decode(resp);
          return finalOpts.clearBlobFields().decode(tmp).asBlob(this);
        },
        metricsContext);
  }

  @Override
  public Page<Bucket> list(BucketListOption... options) {
    Opts<BucketListOpt> opts = Opts.unwrap(options).prepend(defaultOpts).prepend(ALL_BUCKET_FIELDS);
    GrpcCallContext grpcCallContext =
        opts.grpcMetadataMapper().apply(GrpcCallContext.createDefault());

    ListBucketsRequest request =
        defaultProjectId
            .get()
            .listBuckets()
            .andThen(opts.listBucketsRequest())
            .apply(ListBucketsRequest.newBuilder())
            .build();

    if (!request.getReturnPartialSuccess()) {
      try {
        StorageMetricsContext metricsContext =
            StorageClientMetrics.createContext(
                getOptions().getStorageClientMetrics(), "ListBuckets");
        GrpcCallContext merge =
            Utils.merge(grpcCallContext, Retrying.newCallContext(metricsContext));
        return retrier.run(
            retryAlgorithmManager.getFor(request),
            () -> storageClient.listBucketsPagedCallable().call(request, merge),
            resp ->
                new TransformingPageDecorator<>(
                    resp.getPage(),
                    syntaxDecoders.bucket.andThen(opts.clearBucketFields()),
                    retrier,
                    retryAlgorithmManager.getFor(request),
                    getOptions().getStorageClientMetrics()),
            metricsContext);
      } catch (Exception e) {
        throw StorageException.coalesce(e);
      }
    } else {
      try {
        com.google.storage.v2.ListBucketsResponse response =
            listBuckets(
                grpcCallContext,
                request,
                StorageClientMetrics.createContext(
                    getOptions().getStorageClientMetrics(), "ListBuckets"));
        return new ListBucketsWithPartialSuccessPage(grpcCallContext, request, response, opts);
      } catch (Exception e) {
        throw StorageException.coalesce(e);
      }
    }
  }

  @Override
  public Page<Blob> list(String bucket, BlobListOption... options) {
    Opts<ObjectListOpt> opts = Opts.unwrap(options).prepend(defaultOpts).prepend(ALL_BLOB_FIELDS);
    GrpcCallContext grpcCallContext =
        opts.grpcMetadataMapper().apply(GrpcCallContext.createDefault());
    ListObjectsRequest.Builder builder =
        ListObjectsRequest.newBuilder().setParent(bucketNameCodec.encode(bucket));
    ListObjectsRequest req = opts.listObjectsRequest().apply(builder).build();
    try {
      StorageMetricsContext metricsContext =
          StorageClientMetrics.createContext(getOptions().getStorageClientMetrics(), "ListObjects");
      GrpcCallContext merge = Utils.merge(grpcCallContext, Retrying.newCallContext(metricsContext));
      return retrier.run(
          retryAlgorithmManager.getFor(req),
          () -> storageClient.listObjectsCallable().call(req, merge),
          resp -> new ListObjectsWithSyntheticDirectoriesPage(grpcCallContext, req, resp),
          metricsContext);
    } catch (Exception e) {
      throw StorageException.coalesce(e);
    }
  }

  @Override
  public Bucket update(BucketInfo bucketInfo, BucketTargetOption... options) {
    Opts<BucketTargetOpt> unwrap = Opts.unwrap(options);
    if (bucketInfo.getModifiedFields().isEmpty()) {
      return internalBucketGet(
          "UpdateBucket", bucketInfo.getName(), unwrap.constrainTo(BucketSourceOpt.class));
    }
    Opts<BucketTargetOpt> opts = unwrap.resolveFrom(bucketInfo).prepend(defaultOpts);
    GrpcCallContext grpcCallContext =
        opts.grpcMetadataMapper().apply(GrpcCallContext.createDefault());
    com.google.storage.v2.Bucket bucket = codecs.bucketInfo().encode(bucketInfo);
    UpdateBucketRequest.Builder builder =
        opts.updateBucketsRequest().apply(UpdateBucketRequest.newBuilder().setBucket(bucket));
    builder
        .getUpdateMaskBuilder()
        .addAllPaths(
            bucketInfo.getModifiedFields().stream()
                .map(NamedField::getGrpcName)
                .collect(ImmutableList.toImmutableList()));
    UpdateBucketRequest req = builder.build();
    StorageMetricsContext metricsContext =
        StorageClientMetrics.createContext(getOptions().getStorageClientMetrics(), "UpdateBucket");
    GrpcCallContext merge = Utils.merge(grpcCallContext, Retrying.newCallContext(metricsContext));
    return retrier.run(
        retryAlgorithmManager.getFor(req),
        () -> storageClient.updateBucketCallable().call(req, merge),
        syntaxDecoders.bucket,
        metricsContext);
  }

  @Override
  public Blob update(BlobInfo blobInfo, BlobTargetOption... options) {
    Opts<ObjectTargetOpt> unwrap = Opts.unwrap(options);
    if (blobInfo.getModifiedFields().isEmpty()) {
      return internalBlobGet(
          "UpdateObject", blobInfo.getBlobId(), unwrap.constrainTo(ObjectSourceOpt.class));
    }
    Opts<ObjectTargetOpt> opts = unwrap.resolveFrom(blobInfo).prepend(defaultOpts);
    GrpcCallContext grpcCallContext =
        opts.grpcMetadataMapper().apply(GrpcCallContext.createDefault());
    Object object = codecs.blobInfo().encode(blobInfo);
    UpdateObjectRequest.Builder builder =
        opts.updateObjectsRequest().apply(UpdateObjectRequest.newBuilder().setObject(object));
    builder
        .getUpdateMaskBuilder()
        .addAllPaths(
            blobInfo.getModifiedFields().stream()
                .map(NamedField::getGrpcName)
                .collect(ImmutableList.toImmutableList()));
    UpdateObjectRequest req = builder.build();
    StorageMetricsContext metricsContext =
        StorageClientMetrics.createContext(getOptions().getStorageClientMetrics(), "UpdateObject");
    GrpcCallContext merge = Utils.merge(grpcCallContext, Retrying.newCallContext(metricsContext));
    return retrier.run(
        retryAlgorithmManager.getFor(req),
        () -> storageClient.updateObjectCallable().call(req, merge),
        syntaxDecoders.blob,
        metricsContext);
  }

  @Override
  public Blob update(BlobInfo blobInfo) {
    return update(blobInfo, new BlobTargetOption[0]);
  }

  @Override
  public boolean delete(String bucket, BucketSourceOption... options) {
    Opts<BucketSourceOpt> opts = Opts.unwrap(options).prepend(defaultOpts);
    GrpcCallContext grpcCallContext =
        opts.grpcMetadataMapper().apply(GrpcCallContext.createDefault());
    DeleteBucketRequest.Builder builder =
        DeleteBucketRequest.newBuilder().setName(bucketNameCodec.encode(bucket));
    DeleteBucketRequest req = opts.deleteBucketsRequest().apply(builder).build();
    StorageMetricsContext metricsContext =
        StorageClientMetrics.createContext(getOptions().getStorageClientMetrics(), "DeleteBucket");
    GrpcCallContext merge = Utils.merge(grpcCallContext, Retrying.newCallContext(metricsContext));
    try {
      return Boolean.TRUE.equals(
          retrier.run(
              retryAlgorithmManager.getFor(req),
              () -> {
                storageClient.deleteBucketCallable().call(req, merge);
                return true;
              },
              Decoder.identity(),
              metricsContext));
    } catch (StorageException e) {
      if (e.getCode() == 404) {
        return false;
      }
      throw e;
    }
  }

  @Override
  public boolean delete(String bucket, String blob, BlobSourceOption... options) {
    return delete(BlobId.of(bucket, blob), options);
  }

  @Override
  public boolean delete(BlobId blob, BlobSourceOption... options) {
    Opts<ObjectSourceOpt> opts = Opts.unwrap(options);
    try {
      internalObjectDelete(
          blob,
          opts,
          StorageClientMetrics.createContext(
              getOptions().getStorageClientMetrics(), "DeleteObject"));
      return true;
    } catch (NotFoundException e) {
      return false;
    } catch (StorageException e) {
      if (e.getCode() == 404) {
        return false;
      }
      throw e;
    }
  }

  @Override
  public boolean delete(BlobId blob) {
    return delete(blob, new BlobSourceOption[0]);
  }

  @Override
  public Void internalObjectDelete(BlobId id, Opts<ObjectSourceOpt> opts) {
    return internalObjectDelete(id, opts, null);
  }

  private Void internalObjectDelete(
      BlobId id, Opts<ObjectSourceOpt> opts, @Nullable StorageMetricsContext metricsContext) {
    Opts<ObjectSourceOpt> finalOpts = opts.resolveFrom(id).prepend(defaultOpts);
    GrpcCallContext grpcCallContext =
        finalOpts.grpcMetadataMapper().apply(GrpcCallContext.createDefault());
    DeleteObjectRequest.Builder builder =
        DeleteObjectRequest.newBuilder()
            .setBucket(bucketNameCodec.encode(id.getBucket()))
            .setObject(id.getName());
    ifNonNull(id.getGeneration(), builder::setGeneration);
    DeleteObjectRequest req = finalOpts.deleteObjectsRequest().apply(builder).build();
    GrpcCallContext merge = Utils.merge(grpcCallContext, Retrying.newCallContext(metricsContext));
    return retrier.run(
        retryAlgorithmManager.getFor(req),
        () -> {
          storageClient.deleteObjectCallable().call(req, merge);
          return null;
        },
        Decoder.identity(),
        metricsContext);
  }

  @Override
  public Blob compose(ComposeRequest composeRequest) {
    Opts<ObjectTargetOpt> opts = composeRequest.getTargetOpts().prepend(defaultOpts);
    GrpcCallContext grpcCallContext =
        opts.grpcMetadataMapper().apply(GrpcCallContext.createDefault());
    ComposeObjectRequest.Builder builder = ComposeObjectRequest.newBuilder();
    composeRequest.getSourceBlobs().stream()
        .map(src -> sourceObjectEncode(src))
        .forEach(builder::addSourceObjects);
    final Object target = codecs.blobInfo().encode(composeRequest.getTarget());
    builder.setDestination(target);
    builder.setDeleteSourceObjects(composeRequest.isDeleteSourceObjects());
    ComposeObjectRequest req = opts.composeObjectsRequest().apply(builder).build();
    StorageMetricsContext metricsContext =
        StorageClientMetrics.createContext(getOptions().getStorageClientMetrics(), "ComposeObject");
    GrpcCallContext merge = Utils.merge(grpcCallContext, Retrying.newCallContext(metricsContext));
    return retrier.run(
        retryAlgorithmManager.getFor(req),
        () -> storageClient.composeObjectCallable().call(req, merge),
        syntaxDecoders.blob,
        metricsContext);
  }

  @Override
  public CopyWriter copy(CopyRequest copyRequest) {
    BlobId src = copyRequest.getSource();
    BlobInfo dst = copyRequest.getTarget();
    Opts<ObjectSourceOpt> srcOpts =
        Opts.unwrap(copyRequest.getSourceOptions())
            .projectAsSource()
            .resolveFrom(src)
            .prepend(defaultOpts);
    Opts<ObjectTargetOpt> dstOpts =
        Opts.unwrap(copyRequest.getTargetOptions()).resolveFrom(dst).prepend(defaultOpts);

    Mapper<RewriteObjectRequest.Builder> requestBuilderMapper =
        srcOpts.rewriteObjectsRequest().andThen(dstOpts.rewriteObjectsRequest());
    Mapper<GrpcCallContext> grpcCallContextMapper =
        srcOpts.grpcMetadataMapper().andThen(dstOpts.grpcMetadataMapper());

    Object srcProto = codecs.blobId().encode(src);
    Object dstProto = codecs.blobInfo().encode(dst);

    RewriteObjectRequest.Builder b =
        RewriteObjectRequest.newBuilder()
            .setDestinationName(dstProto.getName())
            .setDestinationBucket(dstProto.getBucket())
            .setSourceBucket(srcProto.getBucket())
            .setSourceObject(srcProto.getName());

    // according to the docs in the protos, it is illegal to populate the following fields,
    // clear them out if they are set
    // * destination_kms_key comes from dstOpts
    // * destination_predefined_acl comes from dstOpts
    // * if_*_match come from srcOpts and dstOpts
    // * copy_source_encryption_* come from srcOpts
    // * common_object_request_params come from dstOpts
    Object cleanedDst = dstProto.toBuilder().clearName().clearBucket().clearKmsKey().build();
    // only set the destination if it is not equal to the default instance
    // otherwise we will clobber default values populated in the gcs server side for the object
    // metadata
    // If the caller provided a BlobInfo target (overrideInfo), always send the destination so the
    // server does not fall back to copying the source object's metadata.
    if (copyRequest.overrideInfo() || !cleanedDst.equals(Object.getDefaultInstance())) {
      b.setDestination(cleanedDst);
    }

    if (src.getGeneration() != null) {
      b.setSourceGeneration(src.getGeneration());
    }

    if (copyRequest.getMegabytesCopiedPerChunk() != null) {
      b.setMaxBytesRewrittenPerCall(copyRequest.getMegabytesCopiedPerChunk() * _1MiB);
    }

    RewriteObjectRequest req = requestBuilderMapper.apply(b).build();
    GrpcCallContext grpcCallContext = grpcCallContextMapper.apply(GrpcCallContext.createDefault());
    UnaryCallable<RewriteObjectRequest, RewriteResponse> callable =
        storageClient.rewriteObjectCallable().withDefaultCallContext(grpcCallContext);
    StorageMetricsContext multiContext =
        StorageClientMetrics.createMultiStepContext(
            getOptions().getStorageClientMetrics(), "RewriteObject");
    GrpcCallContext retryContext = Retrying.newCallContext(multiContext);
    RetrierWithAlg retrierWithAlg =
        retrier.withAlg(retryAlgorithmManager.idempotent(), multiContext);
    try {
      return retrier.run(
          retryAlgorithmManager.getFor(req),
          () -> callable.call(req, retryContext),
          (resp) -> {
            GapicCopyWriter writer =
                new GapicCopyWriter(this, callable, retrierWithAlg, req, resp, multiContext);
            if (resp.getDone() && multiContext != null) {
              multiContext.recordOperation(getOptions().getStorageClientMetrics(), null);
            }
            return writer;
          },
          multiContext);
    } catch (Throwable t) {
      if (multiContext != null) {
        multiContext.recordOperation(getOptions().getStorageClientMetrics(), t);
      }
      throw t;
    }
  }

  @Override
  public byte[] readAllBytes(String bucket, String blob, BlobSourceOption... options) {
    return readAllBytes(BlobId.of(bucket, blob), options);
  }

  @Override
  public byte[] readAllBytes(BlobId blob, BlobSourceOption... options) {
    ByteArrayOutputStream baos = new ByteArrayOutputStream();
    readToChannel(blob, () -> Channels.newChannel(baos), false, options);
    return baos.toByteArray();
  }

  @Override
  public StorageBatch batch() {
    return throwHttpJsonOnly("batch()");
  }

  @Override
  public GrpcBlobReadChannel reader(String bucket, String blob, BlobSourceOption... options) {
    return reader(BlobId.of(bucket, blob), options);
  }

  @Override
  public GrpcBlobReadChannel reader(BlobId blob, BlobSourceOption... options) {
    Opts<ObjectSourceOpt> opts = Opts.unwrap(options).resolveFrom(blob).prepend(defaultOpts);
    ReadObjectRequest request = getReadObjectRequest(blob, opts);
    StorageMetricsContext metricsContext =
        StorageClientMetrics.createMultiStepContext(
            getOptions().getStorageClientMetrics(), "ReadObject");
    GrpcCallContext callContext = Retrying.newCallContext(metricsContext);
    GrpcCallContext grpcCallContext = opts.grpcMetadataMapper().apply(callContext);

    return new GrpcBlobReadChannel(
        readObjectCallable(grpcCallContext),
        retrier,
        retryAlgorithmManager.getFor(request),
        request,
        !opts.autoGzipDecompression(),
        metricsContext,
        getOptions().getStorageClientMetrics());
  }

  @Override
  public void downloadTo(BlobId blob, Path path, BlobSourceOption... options) {
    readToChannel(blob, () -> Files.newByteChannel(path, WRITE_OPS), true, options);
  }

  @Override
  public void downloadTo(BlobId blob, OutputStream outputStream, BlobSourceOption... options) {
    readToChannel(blob, () -> Channels.newChannel(outputStream), true, options);
  }

  private void readToChannel(
      BlobId blob,
      WritableChannelSupplier targetSupplier,
      boolean recordPartialBytesOnError,
      BlobSourceOption... options) {
    StorageMetricsContext metricsContext =
        StorageClientMetrics.createMultiStepContext(
            getOptions().getStorageClientMetrics(), "ReadObject");
    Throwable error = null;
    try {
      UnbufferedReadableByteChannelSession<Object> session =
          unbufferedReadSession(blob, options, metricsContext);
      long copied;
      try (UnbufferedReadableByteChannel r = session.open();
          WritableByteChannel w =
              recordPartialBytesOnError
                  ? countBytes(targetSupplier.get(), metricsContext)
                  : targetSupplier.get()) {
        copied = ByteStreams.copy(r, w);
      }
      if (!recordPartialBytesOnError && metricsContext != null) {
        metricsContext.setResponseBytes(copied);
      }
    } catch (ApiException | IOException e) {
      BaseServiceException se = StorageException.coalesce(e);
      error = se;
      throw se;
    } catch (Throwable t) {
      error = t;
      throw t;
    } finally {
      if (metricsContext != null) {
        metricsContext.recordOperation(getOptions().getStorageClientMetrics(), error);
      }
    }
  }

  @FunctionalInterface
  private interface WritableChannelSupplier {
    WritableByteChannel get() throws IOException;
  }

  @Override
  public GrpcBlobWriteChannel writer(BlobInfo blobInfo, BlobWriteOption... options) {
    Opts<ObjectTargetOpt> opts = Opts.unwrap(options).resolveFrom(blobInfo).prepend(defaultOpts);
    GrpcCallContext grpcCallContext =
        opts.grpcMetadataMapper().apply(GrpcCallContext.createDefault());
    WriteObjectRequest req = getWriteObjectRequest(blobInfo, opts);
    Hasher hasher = opts.getHasher();
    StorageMetricsContext multiContext =
        StorageClientMetrics.createMultiStepContext(
            getOptions().getStorageClientMetrics(), "WriteObject");
    ResumableWrite resumableWrite;
    try {
      // in JSON, the starting of the resumable session happens before the invocation of write can
      // happen. Emulate the same thing here.
      //  1. create the future
      ApiFuture<ResumableWrite> startResumableWrite =
          startResumableWrite(grpcCallContext, req, opts, multiContext);
      //  2. await the result of the future
      resumableWrite = ApiFutureUtils.await(startResumableWrite);
    } catch (Throwable t) {
      if (multiContext != null) {
        multiContext.recordOperation(getOptions().getStorageClientMetrics(), t);
      }
      throw t;
    }
    //  3. wrap the result in another future container before constructing the BlobWriteChannel
    ApiFuture<ResumableWrite> wrapped = ApiFutures.immediateFuture(resumableWrite);
    return new GrpcBlobWriteChannel(
        writeObjectCallable(grpcCallContext, multiContext),
        retrier.withAlg(retryAlgorithmManager.idempotent(), multiContext),
        () -> wrapped,
        hasher,
        multiContext,
        getOptions().getStorageClientMetrics());
  }

  @Override
  public BlobInfo internalDirectUpload(
      BlobInfo blobInfo, Opts<ObjectTargetOpt> opts, ByteBuffer buf) {
    return internalDirectUpload(blobInfo, opts, buf, null);
  }

  private BlobInfo internalDirectUpload(
      BlobInfo blobInfo,
      Opts<ObjectTargetOpt> opts,
      ByteBuffer buf,
      @Nullable StorageMetricsContext metricsContext) {
    requireNonNull(blobInfo, "blobInfo must be non null");
    requireNonNull(buf, "content must be non null");
    Opts<ObjectTargetOpt> optsWithDefaults = opts.prepend(defaultOpts);
    GrpcCallContext grpcCallContext =
        optsWithDefaults.grpcMetadataMapper().apply(GrpcCallContext.createDefault());
    WriteObjectRequest req = getWriteObjectRequest(blobInfo, optsWithDefaults);
    Hasher hasher = opts.getHasher();
    if (metricsContext != null) {
      metricsContext.setRequestBytes(buf.remaining());
    }
    GrpcCallContext merge = Utils.merge(grpcCallContext, Retrying.newCallContext(metricsContext));
    RewindableContent content = RewindableContent.of(buf);
    return retrier.run(
        retryAlgorithmManager.getFor(req),
        () -> {
          content.rewindTo(0);
          UnbufferedWritableByteChannelSession<WriteObjectResponse> session =
              ResumableMedia.gapic()
                  .write()
                  .byteChannel(writeObjectCallable(merge, metricsContext))
                  .setByteStringStrategy(ByteStringStrategy.noCopy())
                  .setHasher(hasher)
                  .direct()
                  .unbuffered()
                  .setRequest(req)
                  .build();

          try (UnbufferedWritableByteChannel c = session.open()) {
            content.writeTo(c);
          }
          return session.getResult();
        },
        this::getBlob,
        metricsContext);
  }

  @Override
  public WriteChannel writer(URL signedURL) {
    return throwHttpJsonOnly(fmtMethodName("writer", URL.class));
  }

  @Override
  public URL signUrl(BlobInfo blobInfo, long duration, TimeUnit unit, SignUrlOption... options) {
    return throwHttpJsonOnly(
        fmtMethodName("signUrl", BlobInfo.class, long.class, TimeUnit.class, SignUrlOption.class));
  }

  @Override
  public PostPolicyV4 generateSignedPostPolicyV4(
      BlobInfo blobInfo,
      long duration,
      TimeUnit unit,
      PostFieldsV4 fields,
      PostConditionsV4 conditions,
      PostPolicyV4Option... options) {
    return throwHttpJsonOnly(
        fmtMethodName(
            "generateSignedPostPolicyV4",
            BlobInfo.class,
            long.class,
            TimeUnit.class,
            PostFieldsV4.class,
            PostConditionsV4.class,
            PostPolicyV4Option.class));
  }

  @Override
  public PostPolicyV4 generateSignedPostPolicyV4(
      BlobInfo blobInfo,
      long duration,
      TimeUnit unit,
      PostFieldsV4 fields,
      PostPolicyV4Option... options) {
    return throwHttpJsonOnly(
        fmtMethodName(
            "generateSignedPostPolicyV4",
            BlobInfo.class,
            long.class,
            TimeUnit.class,
            PostFieldsV4.class,
            PostPolicyV4Option.class));
  }

  @Override
  public PostPolicyV4 generateSignedPostPolicyV4(
      BlobInfo blobInfo,
      long duration,
      TimeUnit unit,
      PostConditionsV4 conditions,
      PostPolicyV4Option... options) {
    return throwHttpJsonOnly(
        fmtMethodName(
            "generateSignedPostPolicyV4",
            BlobInfo.class,
            long.class,
            TimeUnit.class,
            PostConditionsV4.class,
            PostPolicyV4Option.class));
  }

  @Override
  public PostPolicyV4 generateSignedPostPolicyV4(
      BlobInfo blobInfo, long duration, TimeUnit unit, PostPolicyV4Option... options) {
    return throwHttpJsonOnly(
        fmtMethodName(
            "generateSignedPostPolicyV4",
            BlobInfo.class,
            long.class,
            TimeUnit.class,
            PostPolicyV4Option.class));
  }

  @Override
  public List<Blob> get(BlobId... blobIds) {
    return throwHttpJsonOnly(fmtMethodName("get", BlobId[].class));
  }

  @Override
  public List<Blob> get(Iterable<BlobId> blobIds) {
    return throwHttpJsonOnly(fmtMethodName("get", Iterable.class));
  }

  @Override
  public List<Blob> update(BlobInfo... blobInfos) {
    return throwHttpJsonOnly(fmtMethodName("update", BlobInfo[].class));
  }

  @Override
  public List<Blob> update(Iterable<BlobInfo> blobInfos) {
    return throwHttpJsonOnly(fmtMethodName("update", Iterable.class));
  }

  @Override
  public List<Boolean> delete(BlobId... blobIds) {
    return throwHttpJsonOnly(fmtMethodName("delete", BlobId[].class));
  }

  @Override
  public List<Boolean> delete(Iterable<BlobId> blobIds) {
    return throwHttpJsonOnly(fmtMethodName("delete", Iterable.class));
  }

  @Override
  public Acl getAcl(String bucket, Entity entity, BucketSourceOption... options) {
    StorageMetricsContext metricsContext =
        StorageClientMetrics.createContext(getOptions().getStorageClientMetrics(), "GetBucketACL");
    try {
      Opts<BucketSourceOpt> opts = Opts.unwrap(options).prepend(defaultOpts);
      com.google.storage.v2.Bucket resp = getBucketWithAcls(bucket, opts, metricsContext);

      Predicate<BucketAccessControl> entityPredicate =
          bucketAclEntityOrAltEq(codecs.entity().encode(entity));

      Optional<BucketAccessControl> first =
          resp.getAclList().stream().filter(entityPredicate).findFirst();

      // HttpStorageRpc defaults to null if Not Found
      return first.map(codecs.bucketAcl()::decode).orElse(null);
    } catch (NotFoundException e) {
      return null;
    } catch (StorageException se) {
      if (se.getCode() == 404) {
        return null;
      } else {
        throw se;
      }
    }
  }

  @Override
  public Acl getAcl(String bucket, Entity entity) {
    return getAcl(bucket, entity, EMPTY_BUCKET_SOURCE_OPTIONS);
  }

  @Override
  public boolean deleteAcl(String bucket, Entity entity, BucketSourceOption... options) {
    StorageMetricsContext multiContext =
        StorageClientMetrics.createMultiStepContext(
            getOptions().getStorageClientMetrics(), "DeleteBucketACL");
    Throwable error = null;
    try {
      Opts<BucketSourceOpt> opts = Opts.unwrap(options).prepend(defaultOpts);
      com.google.storage.v2.Bucket resp = getBucketWithAcls(bucket, opts, multiContext);
      String encode = codecs.entity().encode(entity);

      Predicate<BucketAccessControl> entityPredicate = bucketAclEntityOrAltEq(encode);

      List<BucketAccessControl> currentAcls = resp.getAclList();
      ImmutableList<BucketAccessControl> newAcls =
          currentAcls.stream()
              .filter(entityPredicate.negate())
              .collect(ImmutableList.toImmutableList());
      if (newAcls.equals(currentAcls)) {
        // we didn't actually filter anything out, no need to send an RPC, simply return false
        return false;
      }
      long metageneration = resp.getMetageneration();

      UpdateBucketRequest req = createUpdateBucketAclRequest(bucket, newAcls, metageneration);

      com.google.storage.v2.Bucket updateResult = updateBucket(req, multiContext);
      // read the response to ensure there is no longer an acl for the specified entity
      Optional<BucketAccessControl> first =
          updateResult.getAclList().stream().filter(entityPredicate).findFirst();
      return !first.isPresent();
    } catch (NotFoundException e) {
      // HttpStorageRpc returns false if the bucket doesn't exist :(
      error = e;
      return false;
    } catch (StorageException se) {
      error = se;
      if (se.getCode() == 404) {
        return false;
      } else {
        throw se;
      }
    } catch (Throwable t) {
      error = t;
      throw t;
    } finally {
      if (multiContext != null) {
        multiContext.recordOperation(getOptions().getStorageClientMetrics(), error);
      }
    }
  }

  @Override
  public boolean deleteAcl(String bucket, Entity entity) {
    return deleteAcl(bucket, entity, EMPTY_BUCKET_SOURCE_OPTIONS);
  }

  @Override
  public Acl createAcl(String bucket, Acl acl, BucketSourceOption... options) {
    return internalUpdateAcl("CreateBucketACL", bucket, acl, options);
  }

  @Override
  public Acl createAcl(String bucket, Acl acl) {
    return createAcl(bucket, acl, EMPTY_BUCKET_SOURCE_OPTIONS);
  }

  @Override
  public Acl updateAcl(String bucket, Acl acl, BucketSourceOption... options) {
    return internalUpdateAcl("UpdateBucketACL", bucket, acl, options);
  }

  @Override
  public Acl updateAcl(String bucket, Acl acl) {
    return updateAcl(bucket, acl, EMPTY_BUCKET_SOURCE_OPTIONS);
  }

  @Override
  public List<Acl> listAcls(String bucket, BucketSourceOption... options) {
    StorageMetricsContext metricsContext =
        StorageClientMetrics.createContext(
            getOptions().getStorageClientMetrics(), "ListBucketACLs");
    try {
      Opts<BucketSourceOpt> opts = Opts.unwrap(options).prepend(defaultOpts);
      com.google.storage.v2.Bucket resp = getBucketWithAcls(bucket, opts, metricsContext);
      return resp.getAclList().stream()
          .map(codecs.bucketAcl()::decode)
          .collect(ImmutableList.toImmutableList());
    } catch (NotFoundException e) {
      throw StorageException.coalesce(e);
    }
  }

  @Override
  public List<Acl> listAcls(String bucket) {
    return listAcls(bucket, EMPTY_BUCKET_SOURCE_OPTIONS);
  }

  @Override
  public Acl getDefaultAcl(String bucket, Entity entity) {
    StorageMetricsContext metricsContext =
        StorageClientMetrics.createContext(
            getOptions().getStorageClientMetrics(), "GetDefaultObjectACL");
    try {
      com.google.storage.v2.Bucket resp = getBucketWithDefaultAcls(bucket, metricsContext);

      Predicate<ObjectAccessControl> entityPredicate =
          objectAclEntityOrAltEq(codecs.entity().encode(entity));

      Optional<ObjectAccessControl> first =
          resp.getDefaultObjectAclList().stream().filter(entityPredicate).findFirst();

      // HttpStorageRpc defaults to null if Not Found
      return first.map(codecs.objectAcl()::decode).orElse(null);
    } catch (NotFoundException e) {
      return null;
    } catch (StorageException se) {
      if (se.getCode() == 404) {
        return null;
      } else {
        throw se;
      }
    }
  }

  @Override
  public boolean deleteDefaultAcl(String bucket, Entity entity) {
    StorageMetricsContext multiContext =
        StorageClientMetrics.createMultiStepContext(
            getOptions().getStorageClientMetrics(), "DeleteDefaultObjectACL");
    Throwable error = null;
    try {
      com.google.storage.v2.Bucket resp = getBucketWithDefaultAcls(bucket, multiContext);
      String encode = codecs.entity().encode(entity);

      Predicate<ObjectAccessControl> entityPredicate = objectAclEntityOrAltEq(encode);

      List<ObjectAccessControl> currentDefaultAcls = resp.getDefaultObjectAclList();
      ImmutableList<ObjectAccessControl> newDefaultAcls =
          currentDefaultAcls.stream()
              .filter(entityPredicate.negate())
              .collect(ImmutableList.toImmutableList());
      if (newDefaultAcls.equals(currentDefaultAcls)) {
        // we didn't actually filter anything out, no need to send an RPC, simply return false
        return false;
      }
      long metageneration = resp.getMetageneration();

      UpdateBucketRequest req =
          createUpdateDefaultAclRequest(bucket, newDefaultAcls, metageneration);

      com.google.storage.v2.Bucket updateResult = updateBucket(req, multiContext);
      // read the response to ensure there is no longer an acl for the specified entity
      Optional<ObjectAccessControl> first =
          updateResult.getDefaultObjectAclList().stream().filter(entityPredicate).findFirst();
      return !first.isPresent();
    } catch (NotFoundException e) {
      // HttpStorageRpc returns false if the bucket doesn't exist :(
      error = e;
      return false;
    } catch (StorageException se) {
      error = se;
      if (se.getCode() == 404) {
        return false;
      } else {
        throw se;
      }
    } catch (Throwable t) {
      error = t;
      throw t;
    } finally {
      if (multiContext != null) {
        multiContext.recordOperation(getOptions().getStorageClientMetrics(), error);
      }
    }
  }

  @Override
  public Acl createDefaultAcl(String bucket, Acl acl) {
    return internalUpdateDefaultAcl("CreateDefaultObjectACL", bucket, acl);
  }

  @Override
  public Acl updateDefaultAcl(String bucket, Acl acl) {
    return internalUpdateDefaultAcl("UpdateDefaultObjectACL", bucket, acl);
  }

  @Override
  public List<Acl> listDefaultAcls(String bucket) {
    StorageMetricsContext metricsContext =
        StorageClientMetrics.createContext(
            getOptions().getStorageClientMetrics(), "ListDefaultObjectACLs");
    try {
      com.google.storage.v2.Bucket resp = getBucketWithDefaultAcls(bucket, metricsContext);
      return resp.getDefaultObjectAclList().stream()
          .map(codecs.objectAcl()::decode)
          .collect(ImmutableList.toImmutableList());
    } catch (NotFoundException e) {
      throw StorageException.coalesce(e);
    }
  }

  @Override
  public Acl getAcl(BlobId blob, Entity entity) {
    StorageMetricsContext metricsContext =
        StorageClientMetrics.createContext(getOptions().getStorageClientMetrics(), "GetObjectACL");
    try {
      Object req = codecs.blobId().encode(blob);
      Object resp = getObjectWithAcls(req, metricsContext);

      Predicate<ObjectAccessControl> entityPredicate =
          objectAclEntityOrAltEq(codecs.entity().encode(entity));

      Optional<ObjectAccessControl> first =
          resp.getAclList().stream().filter(entityPredicate).findFirst();

      // HttpStorageRpc defaults to null if Not Found
      return first.map(codecs.objectAcl()::decode).orElse(null);
    } catch (NotFoundException e) {
      return null;
    } catch (StorageException se) {
      if (se.getCode() == 404) {
        return null;
      } else {
        throw se;
      }
    }
  }

  @Override
  public boolean deleteAcl(BlobId blob, Entity entity) {
    StorageMetricsContext multiContext =
        StorageClientMetrics.createMultiStepContext(
            getOptions().getStorageClientMetrics(), "DeleteObjectACL");
    Throwable error = null;
    try {
      Object obj = codecs.blobId().encode(blob);
      Object resp = getObjectWithAcls(obj, multiContext);
      String encode = codecs.entity().encode(entity);

      Predicate<ObjectAccessControl> entityPredicate = objectAclEntityOrAltEq(encode);

      List<ObjectAccessControl> currentDefaultAcls = resp.getAclList();
      ImmutableList<ObjectAccessControl> newDefaultAcls =
          currentDefaultAcls.stream()
              .filter(entityPredicate.negate())
              .collect(ImmutableList.toImmutableList());
      if (newDefaultAcls.equals(currentDefaultAcls)) {
        // we didn't actually filter anything out, no need to send an RPC, simply return false
        return false;
      }
      long metageneration = resp.getMetageneration();

      UpdateObjectRequest req = createUpdateObjectAclRequest(obj, newDefaultAcls, metageneration);

      Object updateResult = updateObject(req, multiContext);
      // read the response to ensure there is no longer an acl for the specified entity
      Optional<ObjectAccessControl> first =
          updateResult.getAclList().stream().filter(entityPredicate).findFirst();
      return !first.isPresent();
    } catch (NotFoundException e) {
      // HttpStorageRpc returns false if the bucket doesn't exist :(
      error = e;
      return false;
    } catch (StorageException se) {
      error = se;
      if (se.getCode() == 404) {
        return false;
      } else {
        throw se;
      }
    } catch (Throwable t) {
      error = t;
      throw t;
    } finally {
      if (multiContext != null) {
        multiContext.recordOperation(getOptions().getStorageClientMetrics(), error);
      }
    }
  }

  @Override
  public Acl createAcl(BlobId blob, Acl acl) {
    return internalUpdateObjectAcl("CreateObjectACL", blob, acl);
  }

  @Override
  public Acl updateAcl(BlobId blob, Acl acl) {
    return internalUpdateObjectAcl("UpdateObjectACL", blob, acl);
  }

  @Override
  public List<Acl> listAcls(BlobId blob) {
    StorageMetricsContext metricsContext =
        StorageClientMetrics.createContext(
            getOptions().getStorageClientMetrics(), "ListObjectACLs");
    try {
      Object req = codecs.blobId().encode(blob);
      Object resp = getObjectWithAcls(req, metricsContext);
      return resp.getAclList().stream()
          .map(codecs.objectAcl()::decode)
          .collect(ImmutableList.toImmutableList());
    } catch (NotFoundException e) {
      throw StorageException.coalesce(e);
    }
  }

  @Override
  public HmacKey createHmacKey(ServiceAccount serviceAccount, CreateHmacKeyOption... options) {
    return CrossTransportUtils.throwHttpJsonOnly(Storage.class, "createHmacKey");
  }

  @Override
  public Page<HmacKeyMetadata> listHmacKeys(ListHmacKeysOption... options) {
    return CrossTransportUtils.throwHttpJsonOnly(Storage.class, "listHmacKey");
  }

  @Override
  public HmacKeyMetadata getHmacKey(String accessId, GetHmacKeyOption... options) {
    return CrossTransportUtils.throwHttpJsonOnly(Storage.class, "getHmacKey");
  }

  @Override
  public void deleteHmacKey(HmacKeyMetadata hmacKeyMetadata, DeleteHmacKeyOption... options) {
    CrossTransportUtils.throwHttpJsonOnly(Storage.class, "deleteHmacKey");
  }

  @Override
  public HmacKeyMetadata updateHmacKeyState(
      HmacKeyMetadata hmacKeyMetadata, HmacKeyState state, UpdateHmacKeyOption... options) {
    return CrossTransportUtils.throwHttpJsonOnly(Storage.class, "updateHmacKeyState");
  }

  @Override
  public Policy getIamPolicy(String bucket, BucketSourceOption... options) {
    Opts<BucketSourceOpt> opts = Opts.unwrap(options).prepend(defaultOpts);
    GrpcCallContext grpcCallContext =
        opts.grpcMetadataMapper().apply(GrpcCallContext.createDefault());
    GetIamPolicyRequest.Builder builder =
        GetIamPolicyRequest.newBuilder().setResource(bucketNameCodec.encode(bucket));
    GetIamPolicyRequest req = opts.getIamPolicyRequest().apply(builder).build();
    StorageMetricsContext metricsContext =
        StorageClientMetrics.createContext(getOptions().getStorageClientMetrics(), "GetIamPolicy");
    GrpcCallContext merge = Utils.merge(grpcCallContext, Retrying.newCallContext(metricsContext));
    return retrier.run(
        retryAlgorithmManager.getFor(req),
        () -> storageClient.getIamPolicyCallable().call(req, merge),
        codecs.policyCodec(),
        metricsContext);
  }

  @Override
  public Policy setIamPolicy(String bucket, Policy policy, BucketSourceOption... options) {
    Opts<BucketSourceOpt> opts = Opts.unwrap(options).prepend(defaultOpts);
    GrpcCallContext grpcCallContext =
        opts.grpcMetadataMapper().apply(GrpcCallContext.createDefault());
    SetIamPolicyRequest req =
        SetIamPolicyRequest.newBuilder()
            .setResource(bucketNameCodec.encode(bucket))
            .setPolicy(codecs.policyCodec().encode(policy))
            .build();
    StorageMetricsContext metricsContext =
        StorageClientMetrics.createContext(getOptions().getStorageClientMetrics(), "SetIamPolicy");
    GrpcCallContext merge = Utils.merge(grpcCallContext, Retrying.newCallContext(metricsContext));
    return retrier.run(
        retryAlgorithmManager.getFor(req),
        () -> storageClient.setIamPolicyCallable().call(req, merge),
        codecs.policyCodec(),
        metricsContext);
  }

  @Override
  public List<Boolean> testIamPermissions(
      String bucket, List<String> permissions, BucketSourceOption... options) {
    Opts<BucketSourceOpt> opts = Opts.unwrap(options).prepend(defaultOpts);
    GrpcCallContext grpcCallContext =
        opts.grpcMetadataMapper().apply(GrpcCallContext.createDefault());
    TestIamPermissionsRequest req =
        TestIamPermissionsRequest.newBuilder()
            .setResource(bucketNameCodec.encode(bucket))
            .addAllPermissions(permissions)
            .build();
    StorageMetricsContext metricsContext =
        StorageClientMetrics.createContext(
            getOptions().getStorageClientMetrics(), "TestIamPermissions");
    GrpcCallContext merge = Utils.merge(grpcCallContext, Retrying.newCallContext(metricsContext));
    return retrier.run(
        retryAlgorithmManager.getFor(req),
        () -> storageClient.testIamPermissionsCallable().call(req, merge),
        resp -> {
          Set<String> heldPermissions = ImmutableSet.copyOf(resp.getPermissionsList());
          return permissions.stream()
              .map(heldPermissions::contains)
              .collect(ImmutableList.toImmutableList());
        },
        metricsContext);
  }

  @Override
  public ServiceAccount getServiceAccount(String projectId) {
    return CrossTransportUtils.throwHttpJsonOnly(Storage.class, "getServiceAccount");
  }

  @Override
  public Notification createNotification(String bucket, NotificationInfo notificationInfo) {
    return throwHttpJsonOnly(
        fmtMethodName("createNotification", String.class, NotificationInfo.class));
  }

  @Override
  public Notification getNotification(String bucket, String notificationId) {
    return throwHttpJsonOnly(fmtMethodName("getNotification", String.class, String.class));
  }

  @Override
  public List<Notification> listNotifications(String bucket) {
    return throwHttpJsonOnly(fmtMethodName("listNotifications", String.class));
  }

  @Override
  public boolean deleteNotification(String bucket, String notificationId) {
    return throwHttpJsonOnly(fmtMethodName("deleteNotification", String.class, String.class));
  }

  @BetaApi
  @Override
  public BlobWriteSession blobWriteSession(BlobInfo info, BlobWriteOption... options) {
    Opts<ObjectTargetOpt> opts = Opts.unwrap(options).resolveFrom(info);
    WritableByteChannelSession<?, BlobInfo> writableByteChannelSession =
        writerFactory.writeSession(this, info, opts);
    return BlobWriteSessions.of(writableByteChannelSession);
  }

  @BetaApi
  @Override
  public BlobAppendableUpload blobAppendableUpload(
      BlobInfo blobInfo, BlobAppendableUploadConfig uploadConfig, BlobWriteOption... options) {
    Opts<ObjectTargetOpt> opts = Opts.unwrap(options).resolveFrom(blobInfo);
    return uploadConfig.create(this, blobInfo, opts);
  }

  @Override
  public Blob moveBlob(MoveBlobRequest request) {
    Object srcObj = codecs.blobId().encode(request.getSource());
    Object dstObj = codecs.blobId().encode(request.getTarget());
    Opts<ObjectSourceOpt> srcOpts =
        Opts.unwrap(request.getSourceOptions()).resolveFrom(request.getSource()).projectAsSource();
    Opts<ObjectTargetOpt> dstOpts =
        Opts.unwrap(request.getTargetOptions()).resolveFrom(request.getTarget());
    MoveObjectRequest.Builder b =
        MoveObjectRequest.newBuilder()
            .setBucket(srcObj.getBucket())
            .setSourceObject(srcObj.getName())
            .setDestinationObject(dstObj.getName());

    srcOpts.moveObjectsRequest().apply(b);
    dstOpts.moveObjectsRequest().apply(b);

    MoveObjectRequest req = b.build();
    GrpcCallContext grpcCallContext =
        srcOpts
            .grpcMetadataMapper()
            .andThen(dstOpts.grpcMetadataMapper())
            .apply(GrpcCallContext.createDefault());
    StorageMetricsContext metricsContext =
        StorageClientMetrics.createContext(getOptions().getStorageClientMetrics(), "MoveObject");
    GrpcCallContext merge = Utils.merge(grpcCallContext, Retrying.newCallContext(metricsContext));
    return retrier.run(
        retryAlgorithmManager.getFor(req),
        () -> storageClient.moveObjectCallable().call(req, merge),
        syntaxDecoders.blob,
        metricsContext);
  }

  @Override
  public ApiFuture<BlobReadSession> blobReadSession(BlobId id, BlobSourceOption... options) {
    Opts<ObjectSourceOpt> opts = Opts.unwrap(options);
    Object object = codecs.blobId().encode(id);

    BidiReadObjectSpec.Builder spec =
        BidiReadObjectSpec.newBuilder().setBucket(object.getBucket()).setObject(object.getName());

    long generation = object.getGeneration();
    if (generation > 0) {
      spec.setGeneration(generation);
    }
    BidiReadObjectRequest.Builder b = BidiReadObjectRequest.newBuilder();
    b.setReadObjectSpec(spec);
    opts.bidiReadObjectRequest().apply(b);
    BidiReadObjectRequest req = b.build();

    StorageMetricsContext metricsContext =
        StorageClientMetrics.createMultiStepContext(
            getOptions().getStorageClientMetrics(), "ReadObject");
    GrpcCallContext baseContext =
        metricsContext != null
            ? metricsContext.attach(GrpcCallContext.createDefault())
            : GrpcCallContext.createDefault();
    GrpcCallContext context = opts.grpcMetadataMapper().apply(baseContext);
    try {
      ApiFuture<ObjectReadSession> session = storageDataClient.readSession(req, context);
      return BlobReadSessionAdapter.wrap(
          session, metricsContext, getOptions().getStorageClientMetrics());
    } catch (Throwable t) {
      if (metricsContext != null) {
        metricsContext.recordOperation(getOptions().getStorageClientMetrics(), t);
      }
      throw t;
    }
  }

  @Override
  public GrpcStorageOptions getOptions() {
    return (GrpcStorageOptions) super.getOptions();
  }

  boolean isClosed() {
    return storageClient.isShutdown();
  }

  private Blob getBlob(ApiFuture<WriteObjectResponse> result) {
    try {
      WriteObjectResponse response = ApiExceptions.callAndTranslateApiException(result);
      return syntaxDecoders.blob.decode(response.getResource());
    } catch (Exception e) {
      throw StorageException.coalesce(e);
    }
  }

  public AppendableUploadState getAppendableState(
      BlobInfo info, Opts<ObjectTargetOpt> opts, long maxPendingBytes) {
    boolean takeOver = info.getGeneration() != null;
    BidiWriteObjectRequest req =
        takeOver
            ? getBidiWriteObjectRequestForTakeover(info, opts)
            : getBidiWriteObjectRequest(info, opts, /* appendable= */ true);
    AppendableUploadState state;
    if (takeOver) {
      state =
          BidiUploadState.appendableTakeover(
              req,
              Retrying::newCallContext,
              maxPendingBytes,
              SettableApiFuture.create(),
              /* initialCrc32c= */ null);
    } else {
      state =
          BidiUploadState.appendableNew(
              req,
              Retrying::newCallContext,
              maxPendingBytes,
              SettableApiFuture.create(),
              opts.getHasher().initialValue());
    }
    return state;
  }

  /** Bind some decoders for our "Syntax" classes to this instance of GrpcStorageImpl */
  private final class SyntaxDecoders {

    final Decoder<Object, Blob> blob =
        o -> codecs.blobInfo().decode(o).asBlob(GrpcStorageImpl.this);
    final Decoder<com.google.storage.v2.Bucket, Bucket> bucket =
        b -> codecs.bucketInfo().decode(b).asBucket(GrpcStorageImpl.this);
  }

  /**
   * Today {@link com.google.cloud.storage.spi.v1.HttpStorageRpc#list(String, Map)} creates
   * synthetic objects to represent {@code prefixes} ("directories") returned as part of a list
   * objects response. Specifically, a StorageObject with an `isDirectory` attribute added.
   *
   * <p>This approach is not sound, and presents an otherwise ephemeral piece of metadata as an
   * actual piece of data. (A {@code prefix} is not actually an object, and therefor can't be
   * queried for other object metadata.)
   *
   * <p>In an effort to preserve compatibility with the current public API, this class attempts to
   * encapsulate the process of producing these Synthetic Directory Objects and lifting them into
   * the Page.
   *
   * <p>This behavior should NOT be carried forward to any possible new API for the storage client.
   */
  private final class ListObjectsWithSyntheticDirectoriesPage implements Page<Blob> {

    private final GrpcCallContext ctx;
    private final ListObjectsRequest req;
    private final ListObjectsResponse resp;

    private ListObjectsWithSyntheticDirectoriesPage(
        GrpcCallContext ctx, ListObjectsRequest req, ListObjectsResponse resp) {
      this.ctx = ctx;
      this.req = req;
      this.resp = resp;
    }

    @Override
    public boolean hasNextPage() {
      return !resp.getNextPageToken().isEmpty();
    }

    @Override
    public String getNextPageToken() {
      return resp.getNextPageToken();
    }

    @Override
    public Page<Blob> getNextPage() {
      ListObjectsRequest nextPageReq =
          req.toBuilder().setPageToken(resp.getNextPageToken()).build();
      try {
        StorageMetricsContext metricsContext =
            StorageClientMetrics.createMultiStepContext(
                getOptions().getStorageClientMetrics(), "ListObjects");
        GrpcCallContext merge = Utils.merge(ctx, Retrying.newCallContext(metricsContext));
        ListObjectsResponse nextPageResp =
            retrier.run(
                retryAlgorithmManager.getFor(nextPageReq),
                () -> storageClient.listObjectsCallable().call(nextPageReq, merge),
                Decoder.identity(),
                metricsContext);
        return new ListObjectsWithSyntheticDirectoriesPage(ctx, nextPageReq, nextPageResp);
      } catch (Exception e) {
        throw StorageException.coalesce(e);
      }
    }

    @Override
    public Iterable<Blob> iterateAll() {
      // drop to our interface type to help type inference below with the stream.
      Page<Blob> curr = this;
      Predicate<Page<Blob>> exhausted = p -> p != null && p.hasNextPage();
      // Create a stream which will attempt to call getNextPage repeatedly until we meet our
      // condition of exhaustion. By doing this we are able to rely on the retry logic in
      // getNextPage
      return () ->
          streamIterate(curr, exhausted, Page::getNextPage)
              .filter(Objects::nonNull)
              .flatMap(p -> StreamSupport.stream(p.getValues().spliterator(), false))
              .iterator();
    }

    @Override
    public Iterable<Blob> getValues() {
      return () -> {
        String bucketName = bucketNameCodec.decode(req.getParent());
        return Streams.concat(
                resp.getObjectsList().stream().map(syntaxDecoders.blob::decode),
                resp.getPrefixesList().stream()
                    .map(
                        prefix ->
                            BlobInfo.newBuilder(bucketName, prefix)
                                .setSize(0L)
                                .setIsDirectory(true)
                                .build())
                    .map(info -> info.asBlob(GrpcStorageImpl.this)))
            .iterator();
      };
    }
  }

  private final class ListBucketsWithPartialSuccessPage implements Page<Bucket> {

    private final GrpcCallContext ctx;
    private final ListBucketsRequest req;
    private final com.google.storage.v2.ListBucketsResponse resp;
    private final Opts<BucketListOpt> opts;

    private ListBucketsWithPartialSuccessPage(
        GrpcCallContext ctx,
        ListBucketsRequest req,
        com.google.storage.v2.ListBucketsResponse resp,
        Opts<BucketListOpt> opts) {
      this.ctx = ctx;
      this.req = req;
      this.resp = resp;
      this.opts = opts;
    }

    @Override
    public boolean hasNextPage() {
      return !resp.getNextPageToken().isEmpty();
    }

    @Override
    public String getNextPageToken() {
      return resp.getNextPageToken();
    }

    @Override
    public Page<Bucket> getNextPage() {
      if (!hasNextPage()) {
        return null;
      }
      ListBucketsRequest nextPageReq =
          req.toBuilder().setPageToken(resp.getNextPageToken()).build();
      try {
        com.google.storage.v2.ListBucketsResponse nextPageResp =
            listBuckets(
                ctx,
                nextPageReq,
                StorageClientMetrics.createMultiStepContext(
                    getOptions().getStorageClientMetrics(), "ListBuckets"));
        return new ListBucketsWithPartialSuccessPage(ctx, nextPageReq, nextPageResp, opts);
      } catch (Exception e) {
        throw StorageException.coalesce(e);
      }
    }

    @Override
    public Iterable<Bucket> getValues() {
      Decoder<com.google.storage.v2.Bucket, Bucket> bucketDecoder =
          syntaxDecoders.bucket.andThen(opts.clearBucketFields());
      Stream<Bucket> reachable = resp.getBucketsList().stream().map(bucketDecoder::decode);
      Stream<Bucket> unreachable =
          resp.getUnreachableList().stream()
              .map(
                  name -> {
                    String decoded = bucketNameCodec.decode(name);
                    return BucketInfo.newBuilder(decoded)
                        .setIsUnreachable(true)
                        .build()
                        .asBucket(GrpcStorageImpl.this);
                  });
      return Streams.concat(reachable, unreachable).collect(ImmutableList.toImmutableList());
    }

    @Override
    public Iterable<Bucket> iterateAll() {
      Page<Bucket> curr = this;
      return () ->
          streamIterate(curr, p -> p != null && p.hasNextPage(), Page::getNextPage)
              .filter(Objects::nonNull)
              .flatMap(p -> StreamSupport.stream(p.getValues().spliterator(), false))
              .iterator();
    }
  }

  static final class TransformingPageDecorator<
          RequestT,
          ResponseT,
          ResourceT,
          PageT extends AbstractPage<RequestT, ResponseT, ResourceT, PageT>,
          ModelT>
      implements Page<ModelT> {

    private final PageT page;
    private final Decoder<ResourceT, ModelT> translator;
    private final Retrier retrier;
    private final ResultRetryAlgorithm<?> resultRetryAlgorithm;
    @Nullable private final StorageClientMetrics metrics;

    TransformingPageDecorator(
        PageT page,
        Decoder<ResourceT, ModelT> translator,
        Retrier retrier,
        ResultRetryAlgorithm<?> resultRetryAlgorithm) {
      this(page, translator, retrier, resultRetryAlgorithm, null);
    }

    TransformingPageDecorator(
        PageT page,
        Decoder<ResourceT, ModelT> translator,
        Retrier retrier,
        ResultRetryAlgorithm<?> resultRetryAlgorithm,
        @Nullable StorageClientMetrics metrics) {
      this.page = page;
      this.translator = translator;
      this.retrier = retrier;
      this.resultRetryAlgorithm = resultRetryAlgorithm;
      this.metrics = metrics;
    }

    @Override
    public boolean hasNextPage() {
      return page.hasNextPage();
    }

    @Override
    public String getNextPageToken() {
      return page.getNextPageToken();
    }

    @SuppressWarnings({"Convert2MethodRef"})
    @Override
    public Page<ModelT> getNextPage() {
      if (!hasNextPage()) {
        return null;
      }
      Callable<PageT> c = () -> page.getNextPage();
      PageT nextPage =
          retrier.run(
              resultRetryAlgorithm,
              c,
              Decoder.identity(),
              StorageClientMetrics.createMultiStepContext(metrics, "ListBuckets"));
      return new TransformingPageDecorator<>(
          nextPage, translator, retrier, resultRetryAlgorithm, metrics);
    }

    @SuppressWarnings({"Convert2MethodRef"})
    @Override
    public Iterable<ModelT> iterateAll() {
      // iterateAll on AbstractPage isn't very friendly to decoration, as getNextPage isn't actually
      // ever called. This means we aren't able to apply our retry wrapping there.
      // Instead, what we do is create a stream which will attempt to call getNextPage repeatedly
      // until we meet some condition of exhaustion. At that point we can apply our retry logic.
      return () ->
          streamIterate(
                  page,
                  p -> p != null && p.hasNextPage(),
                  prev -> {
                    // TODO: retry token header
                    // explicitly define this callable rather than using the method reference to
                    // prevent a javac 1.8 exception
                    // https://bugs.java.com/bugdatabase/view_bug.do?bug_id=8056984
                    Callable<PageT> c = () -> prev.getNextPage();
                    return retrier.run(
                        resultRetryAlgorithm,
                        c,
                        Decoder.identity(),
                        StorageClientMetrics.createMultiStepContext(metrics, "ListBuckets"));
                  })
              .filter(Objects::nonNull)
              .flatMap(p -> StreamSupport.stream(p.getValues().spliterator(), false))
              .map(translator::decode)
              .iterator();
    }

    @Override
    public Iterable<ModelT> getValues() {
      return () ->
          StreamSupport.stream(page.getValues().spliterator(), false)
              .map(translator::decode)
              .iterator();
    }
  }

  private static <T> Stream<T> streamIterate(
      T seed, Predicate<? super T> shouldComputeNext, UnaryOperator<T> computeNext) {
    requireNonNull(seed, "seed must be non null");
    requireNonNull(shouldComputeNext, "shouldComputeNext must be non null");
    requireNonNull(computeNext, "computeNext must be non null");
    Spliterator<T> spliterator =
        new AbstractSpliterator<T>(Long.MAX_VALUE, 0) {
          T prev;
          boolean started = false;
          boolean done = false;

          @Override
          public boolean tryAdvance(Consumer<? super T> action) {
            // if we haven't started, emit our seed and return
            if (!started) {
              started = true;
              action.accept(seed);
              prev = seed;
              return true;
            }
            // if we've previously finished quickly return
            if (done) {
              return false;
            }
            // test whether we should try and compute the next value
            if (shouldComputeNext.test(prev)) {
              // compute the next value and figure out if we can use it
              T next = computeNext.apply(prev);
              if (next != null) {
                action.accept(next);
                prev = next;
                return true;
              }
            }

            // fallthrough, if we haven't taken an action by now consider the stream done and
            // return
            done = true;
            return false;
          }
        };
    return StreamSupport.stream(spliterator, false);
  }

  ReadObjectRequest getReadObjectRequest(BlobId blob, Opts<ObjectSourceOpt> opts) {
    Object object = codecs.blobId().encode(blob);

    ReadObjectRequest.Builder builder =
        ReadObjectRequest.newBuilder().setBucket(object.getBucket()).setObject(object.getName());

    long generation = object.getGeneration();
    if (generation > 0) {
      builder.setGeneration(generation);
    }
    return opts.readObjectRequest().apply(builder).build();
  }

  WriteObjectRequest getWriteObjectRequest(BlobInfo info, Opts<ObjectTargetOpt> opts) {
    Object object = codecs.blobInfo().encode(info);
    Object.Builder objectBuilder =
        object.toBuilder()
            // required if the data is changing
            .clearChecksums()
            // trimmed to shave payload size
            .clearGeneration()
            .clearMetageneration()
            .clearSize()
            .clearCreateTime()
            .clearUpdateTime();
    WriteObjectSpec.Builder specBuilder = WriteObjectSpec.newBuilder().setResource(objectBuilder);

    WriteObjectRequest.Builder requestBuilder =
        WriteObjectRequest.newBuilder().setWriteObjectSpec(specBuilder);

    return opts.writeObjectRequest().apply(requestBuilder).build();
  }

  BidiWriteObjectRequest getBidiWriteObjectRequest(
      BlobInfo info, Opts<ObjectTargetOpt> opts, boolean appendable) {
    Object object = codecs.blobInfo().encode(info);
    Object.Builder objectBuilder =
        object.toBuilder()
            // clear out the checksums, if a crc32cMatch is specified it'll come back via opts
            .clearChecksums()
            .clearGeneration()
            .clearMetageneration()
            .clearSize()
            .clearCreateTime()
            .clearUpdateTime();
    WriteObjectSpec.Builder specBuilder = WriteObjectSpec.newBuilder().setResource(objectBuilder);
    if (appendable) {
      specBuilder.setAppendable(true);
    }

    BidiWriteObjectRequest.Builder requestBuilder =
        BidiWriteObjectRequest.newBuilder().setWriteObjectSpec(specBuilder);

    return opts.bidiWriteObjectRequest().apply(requestBuilder).build();
  }

  BidiWriteObjectRequest getBidiWriteObjectRequestForTakeover(
      BlobInfo info, Opts<ObjectTargetOpt> opts) {
    Object object = codecs.blobInfo().encode(info);
    AppendObjectSpec.Builder specBuilder =
        AppendObjectSpec.newBuilder()
            .setObject(object.getName())
            .setBucket(object.getBucket())
            .setGeneration(object.getGeneration());

    BidiWriteObjectRequest.Builder requestBuilder =
        BidiWriteObjectRequest.newBuilder().setAppendObjectSpec(specBuilder.build());

    return opts.bidiWriteObjectRequest().apply(requestBuilder).build();
  }

  @FunctionalInterface
  private interface WritableChannelSupplier {
    WritableByteChannel get() throws IOException;
  }

  private void readToChannel(
      BlobId blob, WritableChannelSupplier targetSupplier, BlobSourceOption... options) {
    StorageMetricsContext metricsContext =
        StorageClientMetrics.createMultiStepContext(
            getOptions().getStorageClientMetrics(), "ReadObject");
    Throwable error = null;
    try {
      UnbufferedReadableByteChannelSession<Object> session =
          unbufferedReadSession(blob, options, metricsContext);
      try (UnbufferedReadableByteChannel r = session.open();
          WritableByteChannel w = targetSupplier.get()) {
        ByteStreams.copy(r, w);
      }
    } catch (ApiException | IOException e) {
      BaseServiceException se = StorageException.coalesce(e);
      error = se;
      throw se;
    } catch (Throwable t) {
      error = t;
      throw t;
    } finally {
      if (metricsContext != null) {
        metricsContext.recordOperation(getOptions().getStorageClientMetrics(), error);
      }
    }
  }

  private UnbufferedReadableByteChannelSession<Object> unbufferedReadSession(
      BlobId blob, BlobSourceOption[] options, @Nullable StorageMetricsContext metricsContext) {

    Opts<ObjectSourceOpt> opts = Opts.unwrap(options).resolveFrom(blob).prepend(defaultOpts);
    ReadObjectRequest readObjectRequest = getReadObjectRequest(blob, opts);
    GrpcCallContext callContext = Retrying.newCallContext(metricsContext);
    GrpcCallContext grpcCallContext = opts.grpcMetadataMapper().apply(callContext);
    return ResumableMedia.gapic()
        .read()
        .byteChannel(
            readObjectCallable(grpcCallContext),
            retrier.withMetricsContext(metricsContext),
            retryAlgorithmManager.getFor(readObjectRequest))
        .setAutoGzipDecompression(!opts.autoGzipDecompression())
        .unbuffered()
        .setReadObjectRequest(readObjectRequest)
        .build();
  }

  @VisibleForTesting
  ApiFuture<ResumableWrite> startResumableWrite(
      GrpcCallContext grpcCallContext, WriteObjectRequest req, Opts<ObjectTargetOpt> opts) {
    return startResumableWrite(grpcCallContext, req, opts, null);
  }

  ApiFuture<ResumableWrite> startResumableWrite(
      GrpcCallContext grpcCallContext,
      WriteObjectRequest req,
      Opts<ObjectTargetOpt> opts,
      @Nullable StorageMetricsContext metricsContext) {
    GrpcCallContext merge = Utils.merge(grpcCallContext, Retrying.newCallContext(metricsContext));
    return ResumableMedia.gapic()
        .write()
        .resumableWrite(
            storageClient.startResumableWriteCallable().withDefaultCallContext(merge),
            req,
            opts,
            retrier.withAlg(retryAlgorithmManager.getFor(req), metricsContext));
  }

  ApiFuture<BidiResumableWrite> startResumableWrite(
      GrpcCallContext grpcCallContext, BidiWriteObjectRequest req, Opts<ObjectTargetOpt> opts) {
    GrpcCallContext merge = Utils.merge(grpcCallContext, Retrying.newCallContext());
    return ResumableMedia.gapic()
        .write()
        .bidiResumableWrite(
            storageClient.startResumableWriteCallable().withDefaultCallContext(merge),
            req,
            opts,
            retrier.withAlg(retryAlgorithmManager.getFor(req)));
  }

  private SourceObject sourceObjectEncode(SourceBlob from) {
    SourceObject.Builder to = SourceObject.newBuilder();
    to.setName(from.getName());
    ifNonNull(from.getGeneration(), to::setGeneration);
    return to.build();
  }

  private com.google.storage.v2.ListBucketsResponse listBuckets(
      GrpcCallContext grpcCallContext,
      ListBucketsRequest request,
      @Nullable StorageMetricsContext metricsContext) {
    GrpcCallContext merge = Utils.merge(grpcCallContext, Retrying.newCallContext(metricsContext));
    return retrier.run(
        retryAlgorithmManager.getFor(request),
        () -> storageClient.listBucketsCallable().call(request, merge),
        Decoder.identity(),
        metricsContext);
  }

  private com.google.storage.v2.Bucket getBucketWithDefaultAcls(
      String bucketName, @Nullable StorageMetricsContext metricsContext) {
    Fields fields =
        UnifiedOpts.fields(
            ImmutableSet.of(
                BucketField.ACL, // workaround for b/261771961
                BucketField.DEFAULT_OBJECT_ACL,
                BucketField.METAGENERATION));
    GrpcCallContext grpcCallContext = GrpcCallContext.createDefault();
    GetBucketRequest req =
        fields
            .getBucket()
            .apply(GetBucketRequest.newBuilder())
            .setName(bucketNameCodec.encode(bucketName))
            .build();

    GrpcCallContext merge = Utils.merge(grpcCallContext, Retrying.newCallContext(metricsContext));
    return retrier.run(
        retryAlgorithmManager.getFor(req),
        () -> storageClient.getBucketCallable().call(req, merge),
        Decoder.identity(),
        metricsContext);
  }

  private com.google.storage.v2.Bucket getBucketWithAcls(
      String bucketName,
      Opts<BucketSourceOpt> opts,
      @Nullable StorageMetricsContext metricsContext) {
    Fields fields =
        UnifiedOpts.fields(ImmutableSet.of(BucketField.ACL, BucketField.METAGENERATION));
    GrpcCallContext grpcCallContext = GrpcCallContext.createDefault();
    Mapper<GetBucketRequest.Builder> mapper = opts.getBucketsRequest().andThen(fields.getBucket());
    GetBucketRequest req =
        mapper
            .apply(GetBucketRequest.newBuilder())
            .setName(bucketNameCodec.encode(bucketName))
            .build();

    GrpcCallContext merge = Utils.merge(grpcCallContext, Retrying.newCallContext(metricsContext));
    return retrier.run(
        retryAlgorithmManager.getFor(req),
        () -> storageClient.getBucketCallable().call(req, merge),
        Decoder.identity(),
        metricsContext);
  }

  private com.google.storage.v2.Bucket updateBucket(
      UpdateBucketRequest req, @Nullable StorageMetricsContext metricsContext) {
    GrpcCallContext grpcCallContext = GrpcCallContext.createDefault();
    GrpcCallContext merge = Utils.merge(grpcCallContext, Retrying.newCallContext(metricsContext));
    return retrier.run(
        retryAlgorithmManager.getFor(req),
        () -> storageClient.updateBucketCallable().call(req, merge),
        Decoder.identity(),
        metricsContext);
  }

  private static UpdateBucketRequest createUpdateDefaultAclRequest(
      String bucket, ImmutableList<ObjectAccessControl> newDefaultAcls, long metageneration) {
    com.google.storage.v2.Bucket update =
        com.google.storage.v2.Bucket.newBuilder()
            .setName(bucketNameCodec.encode(bucket))
            .addAllDefaultObjectAcl(newDefaultAcls)
            .build();
    Opts<BucketTargetOpt> opts =
        Opts.from(
            UnifiedOpts.fields(ImmutableSet.of(BucketField.DEFAULT_OBJECT_ACL)),
            UnifiedOpts.metagenerationMatch(metageneration));
    return opts.updateBucketsRequest()
        .apply(UpdateBucketRequest.newBuilder())
        .setBucket(update)
        .build();
  }

  private static UpdateBucketRequest createUpdateBucketAclRequest(
      String bucket, ImmutableList<BucketAccessControl> newDefaultAcls, long metageneration) {
    com.google.storage.v2.Bucket update =
        com.google.storage.v2.Bucket.newBuilder()
            .setName(bucketNameCodec.encode(bucket))
            .addAllAcl(newDefaultAcls)
            .build();
    Opts<BucketTargetOpt> opts =
        Opts.from(
            UnifiedOpts.fields(ImmutableSet.of(BucketField.ACL)),
            UnifiedOpts.metagenerationMatch(metageneration));
    return opts.updateBucketsRequest()
        .apply(UpdateBucketRequest.newBuilder())
        .setBucket(update)
        .build();
  }

  private Object getObjectWithAcls(Object obj, @Nullable StorageMetricsContext metricsContext) {
    Fields fields =
        UnifiedOpts.fields(ImmutableSet.of(BucketField.ACL, BucketField.METAGENERATION));
    GrpcCallContext grpcCallContext = GrpcCallContext.createDefault();
    GetObjectRequest req =
        fields
            .getObject()
            .apply(GetObjectRequest.newBuilder())
            .setBucket(obj.getBucket())
            .setObject(obj.getName())
            .build();

    GrpcCallContext merge = Utils.merge(grpcCallContext, Retrying.newCallContext(metricsContext));
    return retrier.run(
        retryAlgorithmManager.getFor(req),
        () -> storageClient.getObjectCallable().call(req, merge),
        Decoder.identity(),
        metricsContext);
  }

  private static UpdateObjectRequest createUpdateObjectAclRequest(
      Object obj, ImmutableList<ObjectAccessControl> newAcls, long metageneration) {
    Object update =
        Object.newBuilder()
            .setBucket(obj.getBucket())
            .setName(obj.getName())
            .addAllAcl(newAcls)
            .build();
    Opts<BucketTargetOpt> opts =
        Opts.from(
            UnifiedOpts.fields(ImmutableSet.of(BlobField.ACL)),
            UnifiedOpts.metagenerationMatch(metageneration));
    return opts.updateObjectsRequest()
        .apply(UpdateObjectRequest.newBuilder())
        .setObject(update)
        .build();
  }

  private Acl internalUpdateAcl(
      String operationName, String bucket, Acl acl, BucketSourceOption... options) {
    StorageMetricsContext multiContext =
        StorageClientMetrics.createMultiStepContext(
            getOptions().getStorageClientMetrics(), operationName);
    Throwable error = null;
    try {
      Opts<BucketSourceOpt> opts = Opts.unwrap(options).prepend(defaultOpts);
      com.google.storage.v2.Bucket resp = getBucketWithAcls(bucket, opts, multiContext);
      BucketAccessControl encode = codecs.bucketAcl().encode(acl);
      String entity = encode.getEntity();

      Predicate<BucketAccessControl> entityPredicate = bucketAclEntityOrAltEq(entity);

      ImmutableList<BucketAccessControl> newDefaultAcls =
          Streams.concat(
                  resp.getAclList().stream().filter(entityPredicate.negate()), Stream.of(encode))
              .collect(ImmutableList.toImmutableList());

      UpdateBucketRequest req =
          createUpdateBucketAclRequest(bucket, newDefaultAcls, resp.getMetageneration());

      com.google.storage.v2.Bucket updateResult = updateBucket(req, multiContext);

      Optional<Acl> first =
          updateResult.getAclList().stream()
              .filter(entityPredicate)
              .findFirst()
              .map(codecs.bucketAcl()::decode);

      return first.orElseThrow(
          () -> new StorageException(0, "Acl update call success, but not in response"));
    } catch (NotFoundException e) {
      error = e;
      throw StorageException.coalesce(e);
    } catch (Throwable t) {
      error = t;
      throw t;
    } finally {
      if (multiContext != null) {
        multiContext.recordOperation(getOptions().getStorageClientMetrics(), error);
      }
    }
  }

  private Acl internalUpdateDefaultAcl(String operationName, String bucket, Acl acl) {
    StorageMetricsContext multiContext =
        StorageClientMetrics.createMultiStepContext(
            getOptions().getStorageClientMetrics(), operationName);
    Throwable error = null;
    try {
      com.google.storage.v2.Bucket resp = getBucketWithDefaultAcls(bucket, multiContext);
      ObjectAccessControl encode = codecs.objectAcl().encode(acl);
      String entity = encode.getEntity();

      Predicate<ObjectAccessControl> entityPredicate = objectAclEntityOrAltEq(entity);

      ImmutableList<ObjectAccessControl> newDefaultAcls =
          Streams.concat(
                  resp.getDefaultObjectAclList().stream().filter(entityPredicate.negate()),
                  Stream.of(encode))
              .collect(ImmutableList.toImmutableList());

      UpdateBucketRequest req =
          createUpdateDefaultAclRequest(bucket, newDefaultAcls, resp.getMetageneration());

      com.google.storage.v2.Bucket updateResult = updateBucket(req, multiContext);

      Optional<Acl> first =
          updateResult.getDefaultObjectAclList().stream()
              .filter(entityPredicate)
              .findFirst()
              .map(codecs.objectAcl()::decode);

      return first.orElseThrow(
          () -> new StorageException(0, "Acl update call success, but not in response"));
    } catch (NotFoundException e) {
      error = e;
      throw StorageException.coalesce(e);
    } catch (Throwable t) {
      error = t;
      throw t;
    } finally {
      if (multiContext != null) {
        multiContext.recordOperation(getOptions().getStorageClientMetrics(), error);
      }
    }
  }

  private Acl internalUpdateObjectAcl(String operationName, BlobId blob, Acl acl) {
    StorageMetricsContext multiContext =
        StorageClientMetrics.createMultiStepContext(
            getOptions().getStorageClientMetrics(), operationName);
    Throwable error = null;
    try {
      Object obj = codecs.blobId().encode(blob);
      Object resp = getObjectWithAcls(obj, multiContext);
      ObjectAccessControl encode = codecs.objectAcl().encode(acl);
      String entity = encode.getEntity();

      Predicate<ObjectAccessControl> entityPredicate = objectAclEntityOrAltEq(entity);

      ImmutableList<ObjectAccessControl> newDefaultAcls =
          Streams.concat(
                  resp.getAclList().stream().filter(entityPredicate.negate()), Stream.of(encode))
              .collect(ImmutableList.toImmutableList());

      UpdateObjectRequest req =
          createUpdateObjectAclRequest(obj, newDefaultAcls, resp.getMetageneration());

      Object updateResult = updateObject(req, multiContext);

      Optional<Acl> first =
          updateResult.getAclList().stream()
              .filter(entityPredicate)
              .findFirst()
              .map(codecs.objectAcl()::decode);

      return first.orElseThrow(
          () -> new StorageException(0, "Acl update call success, but not in response"));
    } catch (NotFoundException e) {
      error = e;
      throw StorageException.coalesce(e);
    } catch (Throwable t) {
      error = t;
      throw t;
    } finally {
      if (multiContext != null) {
        multiContext.recordOperation(getOptions().getStorageClientMetrics(), error);
      }
    }
  }

  private Object updateObject(
      UpdateObjectRequest req, @Nullable StorageMetricsContext metricsContext) {
    GrpcCallContext grpcCallContext = GrpcCallContext.createDefault();
    GrpcCallContext merge = Utils.merge(grpcCallContext, Retrying.newCallContext(metricsContext));
    return retrier.run(
        retryAlgorithmManager.getFor(req),
        () -> storageClient.updateObjectCallable().call(req, merge),
        Decoder.identity(),
        metricsContext);
  }

  @NonNull
  @Override
  public BlobInfo internalObjectGet(BlobId blobId, Opts<ObjectSourceOpt> opts) {
    return internalObjectGet(blobId, opts, null);
  }

  @NonNull
  private BlobInfo internalObjectGet(
      BlobId blobId, Opts<ObjectSourceOpt> opts, @Nullable StorageMetricsContext metricsContext) {
    Opts<ObjectSourceOpt> finalOpts = opts.prepend(defaultOpts).prepend(ALL_BLOB_FIELDS);
    GrpcCallContext grpcCallContext =
        finalOpts.grpcMetadataMapper().apply(GrpcCallContext.createDefault());
    GetObjectRequest.Builder builder =
        GetObjectRequest.newBuilder()
            .setBucket(bucketNameCodec.encode(blobId.getBucket()))
            .setObject(blobId.getName());
    ifNonNull(blobId.getGeneration(), builder::setGeneration);
    GetObjectRequest req = finalOpts.getObjectsRequest().apply(builder).build();
    GrpcCallContext merge = Utils.merge(grpcCallContext, Retrying.newCallContext(metricsContext));
    //noinspection DataFlowIssue
    return retrier.run(
        retryAlgorithmManager.getFor(req),
        () -> storageClient.getObjectCallable().call(req, merge),
        resp -> {
          BlobInfo tmp = codecs.blobInfo().decode(resp);
          return finalOpts.clearBlobFields().decode(tmp);
        },
        metricsContext);
  }

  @Nullable
  private Blob internalBlobGet(BlobId blob, Opts<ObjectSourceOpt> unwrap) {
    return internalBlobGet("GetObject", blob, unwrap);
  }

  @Nullable
  private Blob internalBlobGet(String operationName, BlobId blob, Opts<ObjectSourceOpt> unwrap) {
    Opts<ObjectSourceOpt> opts = unwrap.resolveFrom(blob);
    try {
      return internalObjectGet(
              blob,
              opts,
              StorageClientMetrics.createContext(
                  getOptions().getStorageClientMetrics(), operationName))
          .asBlob(this);
    } catch (StorageException e) {
      if (e.getCode() == 404 || e.getCause() instanceof NotFoundException) {
        return null;
      } else {
        throw e;
      }
    } catch (NotFoundException nfe) {
      return null;
    }
  }

  @Nullable
  private Bucket internalBucketGet(String bucket, Opts<BucketSourceOpt> unwrap) {
    return internalBucketGet("GetBucket", bucket, unwrap);
  }

  @Nullable
  private Bucket internalBucketGet(
      String operationName, String bucket, Opts<BucketSourceOpt> unwrap) {
    Opts<BucketSourceOpt> opts = unwrap.prepend(defaultOpts).prepend(ALL_BUCKET_FIELDS);
    GrpcCallContext grpcCallContext =
        opts.grpcMetadataMapper().apply(GrpcCallContext.createDefault());
    GetBucketRequest.Builder builder =
        GetBucketRequest.newBuilder().setName(bucketNameCodec.encode(bucket));
    GetBucketRequest req = opts.getBucketsRequest().apply(builder).build();
    StorageMetricsContext metricsContext =
        StorageClientMetrics.createContext(getOptions().getStorageClientMetrics(), operationName);
    GrpcCallContext merge = Utils.merge(grpcCallContext, Retrying.newCallContext(metricsContext));
    try {
      return retrier.run(
          retryAlgorithmManager.getFor(req),
          () -> storageClient.getBucketCallable().call(req, merge),
          syntaxDecoders.bucket.andThen(opts.clearBucketFields()),
          metricsContext);
    } catch (StorageException e) {
      if (e.getCode() == 404) {
        return null;
      }
      throw e;
    }
  }

  private ClientStreamingCallable<WriteObjectRequest, WriteObjectResponse> writeObjectCallable(
      GrpcCallContext baseContext, @Nullable StorageMetricsContext metricsContext) {
    ClientStreamingCallable<WriteObjectRequest, WriteObjectResponse> baseCallable =
        storageClient.writeObjectCallable();
    if (metricsContext == null) {
      return baseCallable.withDefaultCallContext(baseContext);
    }
    // Re-attach StorageMetricsContext inside clientStreamingCall because downstream channels and
    // GrpcResumableSession call withDefaultCallContext(...), and GrpcCallContext.merge drops custom
    // CallOptions.Key values from the left-hand context.
    ClientStreamingCallable<WriteObjectRequest, WriteObjectResponse> withMetrics =
        new ClientStreamingCallable<WriteObjectRequest, WriteObjectResponse>() {
          @Override
          public ApiStreamObserver<WriteObjectRequest> clientStreamingCall(
              ApiStreamObserver<WriteObjectResponse> responseObserver, ApiCallContext context) {
            GrpcCallContext grpcContext =
                context instanceof GrpcCallContext
                    ? (GrpcCallContext) context
                    : GrpcCallContext.createDefault();
            return baseCallable.clientStreamingCall(
                responseObserver, metricsContext.attach(grpcContext));
          }
        };
    return withMetrics.withDefaultCallContext(baseContext);
  }

  private ZeroCopyServerStreamingCallable<ReadObjectRequest, ReadObjectResponse> readObjectCallable(
      GrpcCallContext grpcCallContext) {
    return new ZeroCopyServerStreamingCallable<>(
        storageClient.readObjectCallable().withDefaultCallContext(grpcCallContext),
        responseContentLifecycleManager);
  }

  private static WritableByteChannel countBytes(
      WritableByteChannel delegate, @Nullable StorageMetricsContext metricsContext) {
    if (metricsContext == null) {
      return delegate;
    }
    return new WritableByteChannel() {
      @Override
      public int write(ByteBuffer src) throws IOException {
        int written = delegate.write(src);
        if (written > 0) {
          metricsContext.addResponseBytes(written);
        }
        return written;
      }

      @Override
      public boolean isOpen() {
        return delegate.isOpen();
      }

      @Override
      public void close() throws IOException {
        delegate.close();
      }
    };
  }
}

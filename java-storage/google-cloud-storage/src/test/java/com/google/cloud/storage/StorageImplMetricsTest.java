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
import static com.google.cloud.storage.StorageClientMetrics.METRIC_GCP_CLIENT_REQUEST_DURATION;
import static com.google.cloud.storage.StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_ATTEMPTS;
import static com.google.cloud.storage.StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_ERRORS;
import static com.google.cloud.storage.StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_OPERATIONS;
import static com.google.cloud.storage.StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_REQUEST_BODY_SIZE;
import static com.google.cloud.storage.StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_RESPONSE_BODY_SIZE;
import static com.google.cloud.storage.StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_RETRIES;
import static com.google.cloud.storage.StorageErrorTypeMapper.STATUS_CHECKSUM_MISMATCH;
import static com.google.cloud.storage.StorageErrorTypeMapper.STATUS_CONNECTION_ERROR;
import static com.google.cloud.storage.StorageErrorTypeMapper.STATUS_NOT_FOUND;
import static com.google.cloud.storage.StorageErrorTypeMapper.STATUS_OK;
import static com.google.cloud.storage.StorageErrorTypeMapper.STATUS_UNAVAILABLE;
import static com.google.cloud.storage.StorageErrorTypeMapper.STATUS_UNKNOWN;
import static com.google.common.collect.ImmutableMap.toImmutableMap;
import static com.google.common.truth.Truth.assertThat;
import static com.google.common.truth.Truth.assertWithMessage;
import static org.junit.Assert.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.nullable;
import static org.mockito.ArgumentMatchers.same;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.google.api.client.http.LowLevelHttpRequest;
import com.google.api.client.http.LowLevelHttpResponse;
import com.google.api.client.json.gson.GsonFactory;
import com.google.api.client.testing.http.MockHttpTransport;
import com.google.api.client.testing.http.MockLowLevelHttpRequest;
import com.google.api.client.testing.http.MockLowLevelHttpResponse;
import com.google.api.core.SettableApiFuture;
import com.google.api.gax.paging.Page;
import com.google.api.gax.retrying.ResultRetryAlgorithm;
import com.google.api.gax.retrying.RetrySettings;
import com.google.api.gax.rpc.UnavailableException;
import com.google.api.services.storage.model.BucketAccessControl;
import com.google.api.services.storage.model.ObjectAccessControl;
import com.google.api.services.storage.model.StorageObject;
import com.google.cloud.NoCredentials;
import com.google.cloud.Policy;
import com.google.cloud.ReadChannel;
import com.google.cloud.RestorableState;
import com.google.cloud.ServiceOptions;
import com.google.cloud.Tuple;
import com.google.cloud.WriteChannel;
import com.google.cloud.http.HttpTransportOptions;
import com.google.cloud.storage.Acl.Role;
import com.google.cloud.storage.Acl.User;
import com.google.cloud.storage.BufferedWritableByteChannelSession.BufferedWritableByteChannel;
import com.google.cloud.storage.Hasher.ChecksumMismatchException;
import com.google.cloud.storage.Storage.BucketListOption;
import com.google.cloud.storage.Storage.ComposeRequest;
import com.google.cloud.storage.Storage.MoveBlobRequest;
import com.google.cloud.storage.UnifiedOpts.Opts;
import com.google.cloud.storage.it.ChecksummedTestContent;
import com.google.cloud.storage.spi.StorageRpcFactory;
import com.google.cloud.storage.spi.v1.StorageRpc;
import com.google.common.collect.ImmutableList;
import com.google.common.io.ByteStreams;
import com.google.iam.v1.GetIamPolicyRequest;
import com.google.iam.v1.SetIamPolicyRequest;
import com.google.iam.v1.TestIamPermissionsRequest;
import com.google.iam.v1.TestIamPermissionsResponse;
import com.google.protobuf.ByteString;
import com.google.protobuf.Empty;
import com.google.storage.v2.BidiReadObjectRequest;
import com.google.storage.v2.BidiReadObjectResponse;
import com.google.storage.v2.BucketName;
import com.google.storage.v2.ChecksummedData;
import com.google.storage.v2.ComposeObjectRequest;
import com.google.storage.v2.CreateBucketRequest;
import com.google.storage.v2.DeleteBucketRequest;
import com.google.storage.v2.DeleteObjectRequest;
import com.google.storage.v2.GetBucketRequest;
import com.google.storage.v2.GetObjectRequest;
import com.google.storage.v2.ListBucketsRequest;
import com.google.storage.v2.ListBucketsResponse;
import com.google.storage.v2.ListObjectsRequest;
import com.google.storage.v2.ListObjectsResponse;
import com.google.storage.v2.LockBucketRetentionPolicyRequest;
import com.google.storage.v2.MoveObjectRequest;
import com.google.storage.v2.Object;
import com.google.storage.v2.ObjectRangeData;
import com.google.storage.v2.QueryWriteStatusRequest;
import com.google.storage.v2.QueryWriteStatusResponse;
import com.google.storage.v2.ReadObjectRequest;
import com.google.storage.v2.ReadObjectResponse;
import com.google.storage.v2.ReadRange;
import com.google.storage.v2.RestoreObjectRequest;
import com.google.storage.v2.StartResumableWriteRequest;
import com.google.storage.v2.StartResumableWriteResponse;
import com.google.storage.v2.StorageGrpc.StorageImplBase;
import com.google.storage.v2.UpdateBucketRequest;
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
import io.opentelemetry.api.common.AttributeKey;
import io.opentelemetry.api.common.Attributes;
import io.opentelemetry.sdk.OpenTelemetrySdk;
import io.opentelemetry.sdk.metrics.SdkMeterProvider;
import io.opentelemetry.sdk.metrics.data.HistogramPointData;
import io.opentelemetry.sdk.metrics.data.LongPointData;
import io.opentelemetry.sdk.metrics.data.MetricData;
import io.opentelemetry.sdk.testing.exporter.InMemoryMetricReader;
import io.opentelemetry.sdk.testing.exporter.InMemorySpanExporter;
import io.opentelemetry.sdk.trace.SdkTracerProvider;
import io.opentelemetry.sdk.trace.data.SpanData;
import io.opentelemetry.sdk.trace.export.SimpleSpanProcessor;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.SequenceInputStream;
import java.net.SocketException;
import java.net.SocketTimeoutException;
import java.net.URL;
import java.nio.ByteBuffer;
import java.nio.channels.Channels;
import java.nio.channels.ReadableByteChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;
import java.util.stream.Collectors;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import org.mockito.Mockito;

public class StorageImplMetricsTest {

  private static final String BUCKET_NAME = "b1";
  private static final String BLOB_NAME = "n1";
  private static final BlobId BLOB_ID = BlobId.of(BUCKET_NAME, BLOB_NAME, 123L);
  private static final BlobInfo BLOB_INFO = BlobInfo.newBuilder(BUCKET_NAME, BLOB_NAME).build();
  private static final BlobInfo RESULT_INFO =
      BlobInfo.newBuilder(BUCKET_NAME, BLOB_NAME).setContentType("type").build();
  private static final Acl.Entity ACL_ENTITY = new User("user@example.com");
  private static final String GRPC_BUCKET_NAME = "test-bucket";
  private static final String GRPC_BLOB_NAME = "test-blob";
  private static final BlobId GRPC_BLOB_ID = BlobId.of(GRPC_BUCKET_NAME, GRPC_BLOB_NAME);
  private static final BlobInfo GRPC_BLOB_INFO =
      BlobInfo.newBuilder(GRPC_BUCKET_NAME, GRPC_BLOB_NAME).build();
  private static final Acl ACL_READER = Acl.of(ACL_ENTITY, Role.READER);
  private static final String GRPC_BUCKET_RESOURCE = "projects/_/buckets/" + GRPC_BUCKET_NAME;
  private static final String STATUS_PERMISSION_DENIED = "PERMISSION_DENIED";

  @Rule public final TemporaryFolder tmpDir = new TemporaryFolder();

  private HttpStorageOptions options;
  private StorageRpcFactory rpcFactoryMock;
  private StorageRpc storageRpcMock;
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
    grpcMetricReader = InMemoryMetricReader.create();
    grpcMeterProvider = SdkMeterProvider.builder().registerMetricReader(grpcMetricReader).build();
  }

  @After
  public void tearDown() {
    grpcMeterProvider.close();
  }

  @Test
  public void testReadChannelPreservesReadFailureOnClose() throws Exception {
    InMemoryMetricReader metricReader = InMemoryMetricReader.create();
    SdkMeterProvider meterProvider =
        SdkMeterProvider.builder().registerMetricReader(metricReader).build();
    StorageClientMetrics clientMetrics = StorageClientMetrics.create(meterProvider, true, false);
    StorageMetricsContext metricsContext =
        StorageClientMetrics.createMultiStepContext(clientMetrics, "ReadObject");

    @SuppressWarnings("unchecked")
    ReadableByteChannelSession<ReadableByteChannel, StorageObject> sessionMock =
        Mockito.mock(ReadableByteChannelSession.class);
    ReadableByteChannel channelMock = Mockito.mock(ReadableByteChannel.class);
    when(sessionMock.open()).thenReturn(channelMock);
    when(sessionMock.getResult()).thenReturn(SettableApiFuture.create());
    when(channelMock.isOpen()).thenReturn(true);
    when(channelMock.read(any(ByteBuffer.class))).thenThrow(new StorageException(404, "Not Found"));

    BaseStorageReadChannel<StorageObject> readChannel =
        new BaseStorageReadChannel<StorageObject>(
            Conversions.json().blobInfo(), metricsContext, clientMetrics) {
          @Override
          public RestorableState<ReadChannel> capture() {
            return null;
          }

          @Override
          protected LazyReadChannel<?, StorageObject> newLazyReadChannel() {
            return new LazyReadChannel<>(() -> sessionMock);
          }
        };

    assertThrows(IOException.class, () -> readChannel.read(ByteBuffer.allocate(16)));
    readChannel.close();

    Collection<MetricData> metrics = metricReader.collectAllMetrics();
    assertThat(
            getCounterValueWithAttr(
                metrics, METRIC_GCP_STORAGE_CLIENT_OPERATIONS, KEY_ERROR_TYPE, STATUS_NOT_FOUND))
        .isEqualTo(1L);
    assertThat(
            getCounterValueWithAttr(
                metrics, METRIC_GCP_STORAGE_CLIENT_OPERATIONS, KEY_ERROR_TYPE, STATUS_OK))
        .isEqualTo(0L);
  }

  @Test
  public void testReadChannel416TreatedAsNormalEofOnClose() throws Exception {
    InMemoryMetricReader metricReader = InMemoryMetricReader.create();
    SdkMeterProvider meterProvider =
        SdkMeterProvider.builder().registerMetricReader(metricReader).build();
    StorageClientMetrics clientMetrics = StorageClientMetrics.create(meterProvider, true, false);
    StorageMetricsContext metricsContext =
        StorageClientMetrics.createMultiStepContext(clientMetrics, "ReadObject");

    @SuppressWarnings("unchecked")
    ReadableByteChannelSession<ReadableByteChannel, StorageObject> sessionMock =
        Mockito.mock(ReadableByteChannelSession.class);
    ReadableByteChannel channelMock = Mockito.mock(ReadableByteChannel.class);
    when(sessionMock.open()).thenReturn(channelMock);
    when(sessionMock.getResult()).thenReturn(SettableApiFuture.create());
    when(channelMock.isOpen()).thenReturn(true);
    when(channelMock.read(any(ByteBuffer.class)))
        .thenThrow(new StorageException(416, "Range Not Satisfiable"));

    BaseStorageReadChannel<StorageObject> readChannel =
        new BaseStorageReadChannel<StorageObject>(
            Conversions.json().blobInfo(), metricsContext, clientMetrics) {
          @Override
          public RestorableState<ReadChannel> capture() {
            return null;
          }

          @Override
          protected LazyReadChannel<?, StorageObject> newLazyReadChannel() {
            return new LazyReadChannel<>(() -> sessionMock);
          }
        };

    assertThat(readChannel.read(ByteBuffer.allocate(16))).isEqualTo(-1);
    readChannel.close();

    Collection<MetricData> metrics = metricReader.collectAllMetrics();
    assertThat(
            getCounterValueWithAttr(
                metrics, METRIC_GCP_STORAGE_CLIENT_OPERATIONS, KEY_ERROR_TYPE, STATUS_OK))
        .isEqualTo(1L);
  }

  @Test
  public void testWriteChannelPreservesWriteFailureOnClose() throws Exception {
    InMemoryMetricReader metricReader = InMemoryMetricReader.create();
    SdkMeterProvider meterProvider =
        SdkMeterProvider.builder().registerMetricReader(metricReader).build();
    StorageClientMetrics clientMetrics = StorageClientMetrics.create(meterProvider, true, false);
    StorageMetricsContext metricsContext =
        StorageClientMetrics.createMultiStepContext(clientMetrics, "WriteObject");

    @SuppressWarnings("unchecked")
    BufferedWritableByteChannelSession<StorageObject> sessionMock =
        Mockito.mock(BufferedWritableByteChannelSession.class);
    BufferedWritableByteChannel channelMock = Mockito.mock(BufferedWritableByteChannel.class);
    when(sessionMock.open()).thenReturn(channelMock);
    when(sessionMock.getResult()).thenReturn(SettableApiFuture.create());
    when(channelMock.isOpen()).thenReturn(true);
    when(channelMock.write(any(ByteBuffer.class)))
        .thenThrow(new StorageException(503, "Service Unavailable"));

    BaseStorageWriteChannel<StorageObject> writeChannel =
        new BaseStorageWriteChannel<StorageObject>(
            Conversions.json().blobInfo(), metricsContext, clientMetrics) {
          @Override
          public RestorableState<WriteChannel> capture() {
            return null;
          }

          @Override
          protected LazyWriteChannel<StorageObject> newLazyWriteChannel() {
            return new LazyWriteChannel<>(() -> sessionMock);
          }
        };

    assertThrows(IOException.class, () -> writeChannel.write(ByteBuffer.wrap(new byte[] {1, 2})));
    writeChannel.close();

    Collection<MetricData> metrics = metricReader.collectAllMetrics();
    assertThat(
            getCounterValueWithAttr(
                metrics, METRIC_GCP_STORAGE_CLIENT_OPERATIONS, KEY_ERROR_TYPE, STATUS_UNAVAILABLE))
        .isEqualTo(1L);
    assertThat(
            getCounterValueWithAttr(
                metrics, METRIC_GCP_STORAGE_CLIENT_OPERATIONS, KEY_ERROR_TYPE, STATUS_OK))
        .isEqualTo(0L);
  }

  @Test
  public void testChannelsUnwrapIOExceptionCausingStorageException() throws Exception {
    InMemoryMetricReader metricReader = InMemoryMetricReader.create();
    SdkMeterProvider meterProvider =
        SdkMeterProvider.builder().registerMetricReader(metricReader).build();
    StorageClientMetrics clientMetrics = StorageClientMetrics.create(meterProvider, true, false);

    // 1. WriteChannel: IOException(new StorageException(503, ...)) during write
    StorageMetricsContext writeMetricsContext =
        StorageClientMetrics.createMultiStepContext(clientMetrics, "WriteObject");
    @SuppressWarnings("unchecked")
    BufferedWritableByteChannelSession<StorageObject> writeSessionMock =
        Mockito.mock(BufferedWritableByteChannelSession.class);
    BufferedWritableByteChannel writeChannelMock = Mockito.mock(BufferedWritableByteChannel.class);
    when(writeSessionMock.open()).thenReturn(writeChannelMock);
    when(writeSessionMock.getResult()).thenReturn(SettableApiFuture.create());
    when(writeChannelMock.isOpen()).thenReturn(true);
    when(writeChannelMock.write(any(ByteBuffer.class)))
        .thenThrow(new IOException(new StorageException(503, "Service Unavailable")));

    BaseStorageWriteChannel<StorageObject> writeChannel =
        new BaseStorageWriteChannel<StorageObject>(
            Conversions.json().blobInfo(), writeMetricsContext, clientMetrics) {
          @Override
          public RestorableState<WriteChannel> capture() {
            return null;
          }

          @Override
          protected LazyWriteChannel<StorageObject> newLazyWriteChannel() {
            return new LazyWriteChannel<>(() -> writeSessionMock);
          }
        };

    assertThrows(IOException.class, () -> writeChannel.write(ByteBuffer.wrap(new byte[] {1, 2})));
    writeChannel.close();

    // 2. ReadChannel: IOException(new StorageException(404, ...)) during read
    StorageMetricsContext readMetricsContext =
        StorageClientMetrics.createMultiStepContext(clientMetrics, "ReadObject");
    @SuppressWarnings("unchecked")
    ReadableByteChannelSession<ReadableByteChannel, StorageObject> readSessionMock =
        Mockito.mock(ReadableByteChannelSession.class);
    ReadableByteChannel readChannelMock = Mockito.mock(ReadableByteChannel.class);
    when(readSessionMock.open()).thenReturn(readChannelMock);
    when(readSessionMock.getResult()).thenReturn(SettableApiFuture.create());
    when(readChannelMock.isOpen()).thenReturn(true);
    when(readChannelMock.read(any(ByteBuffer.class)))
        .thenThrow(new IOException(new StorageException(404, "Not Found")));

    BaseStorageReadChannel<StorageObject> readChannel =
        new BaseStorageReadChannel<StorageObject>(
            Conversions.json().blobInfo(), readMetricsContext, clientMetrics) {
          @Override
          public RestorableState<ReadChannel> capture() {
            return null;
          }

          @Override
          protected LazyReadChannel<?, StorageObject> newLazyReadChannel() {
            return new LazyReadChannel<>(() -> readSessionMock);
          }
        };

    assertThrows(IOException.class, () -> readChannel.read(ByteBuffer.allocate(16)));
    readChannel.close();

    Collection<MetricData> metrics = metricReader.collectAllMetrics();
    assertThat(
            getCounterValueWithAttr(
                metrics, METRIC_GCP_STORAGE_CLIENT_OPERATIONS, KEY_ERROR_TYPE, STATUS_UNAVAILABLE))
        .isEqualTo(1L);
    assertThat(
            getCounterValueWithAttr(
                metrics, METRIC_GCP_STORAGE_CLIENT_OPERATIONS, KEY_ERROR_TYPE, STATUS_NOT_FOUND))
        .isEqualTo(1L);
  }

  @Test
  public void testStorageImplPaginationRecordsSingleOperationAcrossPages() {
    InMemoryMetricReader metricReader = InMemoryMetricReader.create();
    SdkMeterProvider meterProvider =
        SdkMeterProvider.builder().registerMetricReader(metricReader).build();
    HttpStorageOptions metricsOptions =
        options.toBuilder().setEnableOtelMetrics(true).setMeterProvider(meterProvider).build();
    Storage storage = metricsOptions.getService();

    StorageObject obj1 = Conversions.json().blobInfo().encode(BLOB_INFO);
    StorageObject obj2 = Conversions.json().blobInfo().encode(RESULT_INFO);
    when(storageRpcMock.list(eq(BUCKET_NAME), anyMap()))
        .thenReturn(Tuple.of("page-2", ImmutableList.of(obj1)))
        .thenReturn(Tuple.of(null, ImmutableList.of(obj2)));

    Page<Blob> firstPage = storage.list(BUCKET_NAME);
    Page<Blob> secondPage = firstPage.getNextPage();
    assertThat(secondPage).isNotNull();

    Collection<MetricData> metrics = metricReader.collectAllMetrics();
    assertThat(
            getCounterValueWithAttr(
                metrics,
                METRIC_GCP_STORAGE_CLIENT_OPERATIONS,
                KEY_GCP_STORAGE_OPERATION,
                "ListObjects"))
        .isEqualTo(1L);
    assertThat(
            getCounterValueWithAttr(
                metrics,
                METRIC_GCP_STORAGE_CLIENT_ATTEMPTS,
                KEY_GCP_STORAGE_OPERATION,
                "ListObjects"))
        .isEqualTo(2L);
  }

  @Test
  public void testStorageImplPcuSubOperationsDoNotEmitTopLevelOperations() {
    InMemoryMetricReader metricReader = InMemoryMetricReader.create();
    SdkMeterProvider meterProvider =
        SdkMeterProvider.builder().registerMetricReader(metricReader).build();
    HttpStorageOptions metricsOptions =
        options.toBuilder().setEnableOtelMetrics(true).setMeterProvider(meterProvider).build();
    StorageImpl storage = (StorageImpl) metricsOptions.getService();

    StorageObject encodedResult = Conversions.json().blobInfo().encode(RESULT_INFO);
    when(storageRpcMock.create(any(StorageObject.class), any(InputStream.class), anyMap()))
        .thenReturn(encodedResult);
    when(storageRpcMock.get(any(StorageObject.class), anyMap())).thenReturn(encodedResult);
    when(storageRpcMock.delete(any(StorageObject.class), anyMap())).thenReturn(true);

    storage.create(BLOB_INFO, new byte[] {1, 2, 3});
    storage.internalDirectUpload(BLOB_INFO, Opts.empty(), ByteBuffer.wrap(new byte[] {4, 5}));
    storage.internalObjectGet(BLOB_ID, Opts.empty());
    storage.internalObjectDelete(BLOB_ID, Opts.empty());

    Collection<MetricData> metrics = metricReader.collectAllMetrics();
    assertThat(
            getCounterValueWithAttr(
                metrics,
                METRIC_GCP_STORAGE_CLIENT_OPERATIONS,
                KEY_GCP_STORAGE_OPERATION,
                "WriteObject"))
        .isEqualTo(1L);
    assertThat(
            getCounterValueWithAttr(
                metrics,
                METRIC_GCP_STORAGE_CLIENT_OPERATIONS,
                KEY_GCP_STORAGE_OPERATION,
                "GetObject"))
        .isEqualTo(0L);
    assertThat(
            getCounterValueWithAttr(
                metrics,
                METRIC_GCP_STORAGE_CLIENT_OPERATIONS,
                KEY_GCP_STORAGE_OPERATION,
                "DeleteObject"))
        .isEqualTo(0L);
    // Only top-level create(byte[]) recorded 3 B; internalDirectUpload added no point.
    assertHttpRequestBodySize(metrics, 3L);
  }

  @Test
  public void testNullableGettersAndRestoreRecordNotFoundWhenRpcReturnsNull() {
    InMemoryMetricReader metricReader = InMemoryMetricReader.create();
    SdkMeterProvider meterProvider =
        SdkMeterProvider.builder().registerMetricReader(metricReader).build();
    HttpStorageOptions metricsOptions =
        options.toBuilder()
            .setEnableOtelMetrics(true)
            .setMeterProvider(meterProvider)
            .setRetrySettings(RetrySettings.newBuilder().setMaxAttempts(3).build())
            .build();
    Storage storage = metricsOptions.getService();

    when(storageRpcMock.get(any(com.google.api.services.storage.model.Bucket.class), anyMap()))
        .thenReturn(null);
    when(storageRpcMock.get(any(StorageObject.class), anyMap())).thenReturn(null);
    when(storageRpcMock.restore(any(StorageObject.class), anyMap())).thenReturn(null);
    when(storageRpcMock.getAcl(anyString(), anyString(), anyMap())).thenReturn(null);
    when(storageRpcMock.getDefaultAcl(anyString(), anyString())).thenReturn(null);
    when(storageRpcMock.getAcl(anyString(), anyString(), nullable(Long.class), anyString()))
        .thenReturn(null);
    when(storageRpcMock.getNotification(anyString(), anyString())).thenReturn(null);

    assertThat(storage.get(BUCKET_NAME)).isNull();
    assertThat(storage.get(BLOB_ID)).isNull();
    assertThat(storage.restore(BLOB_ID)).isNull();
    assertThat(storage.getAcl(BUCKET_NAME, ACL_ENTITY)).isNull();
    assertThat(storage.getDefaultAcl(BUCKET_NAME, ACL_ENTITY)).isNull();
    assertThat(storage.getAcl(BLOB_ID, ACL_ENTITY)).isNull();
    assertThat(storage.getNotification(BUCKET_NAME, "notif-1")).isNull();

    verify(storageRpcMock, times(1))
        .get(any(com.google.api.services.storage.model.Bucket.class), anyMap());
    verify(storageRpcMock, times(1)).get(any(StorageObject.class), anyMap());
    verify(storageRpcMock, times(1)).restore(any(StorageObject.class), anyMap());
    verify(storageRpcMock, times(1)).getAcl(anyString(), anyString(), anyMap());
    verify(storageRpcMock, times(1)).getDefaultAcl(anyString(), anyString());
    verify(storageRpcMock, times(1))
        .getAcl(anyString(), anyString(), nullable(Long.class), anyString());
    verify(storageRpcMock, times(1)).getNotification(anyString(), anyString());

    Collection<MetricData> metrics = metricReader.collectAllMetrics();
    for (String op :
        ImmutableList.of(
            "GetBucket",
            "GetObject",
            "RestoreObject",
            "GetBucketACL",
            "GetDefaultObjectACL",
            "GetObjectACL",
            "GetNotification")) {
      assertMetricErrorType(
          metrics, METRIC_GCP_STORAGE_CLIENT_OPERATIONS, op, STATUS_NOT_FOUND, 1L);
      assertMetricErrorType(metrics, METRIC_GCP_STORAGE_CLIENT_ATTEMPTS, op, STATUS_NOT_FOUND, 1L);
      assertMetricErrorType(metrics, METRIC_GCP_STORAGE_CLIENT_ERRORS, op, STATUS_NOT_FOUND, 1L);
    }
    assertThat(
            getCounterValueWithAttr(
                metrics, METRIC_GCP_STORAGE_CLIENT_OPERATIONS, KEY_ERROR_TYPE, STATUS_OK))
        .isEqualTo(0L);
    assertThat(
            getCounterValueWithAttr(
                metrics, METRIC_GCP_STORAGE_CLIENT_ATTEMPTS, KEY_ERROR_TYPE, STATUS_OK))
        .isEqualTo(0L);
  }

  @Test
  public void testBooleanDeletesRecordNotFoundWhenRpcReturnsFalse() {
    InMemoryMetricReader metricReader = InMemoryMetricReader.create();
    SdkMeterProvider meterProvider =
        SdkMeterProvider.builder().registerMetricReader(metricReader).build();
    HttpStorageOptions metricsOptions =
        options.toBuilder()
            .setEnableOtelMetrics(true)
            .setMeterProvider(meterProvider)
            .setRetrySettings(RetrySettings.newBuilder().setMaxAttempts(3).build())
            .build();
    Storage storage = metricsOptions.getService();

    when(storageRpcMock.delete(any(com.google.api.services.storage.model.Bucket.class), anyMap()))
        .thenReturn(false);
    when(storageRpcMock.delete(any(StorageObject.class), anyMap())).thenReturn(false);
    when(storageRpcMock.deleteAcl(anyString(), anyString(), anyMap())).thenReturn(false);
    when(storageRpcMock.deleteDefaultAcl(anyString(), anyString())).thenReturn(false);
    when(storageRpcMock.deleteAcl(anyString(), anyString(), nullable(Long.class), anyString()))
        .thenReturn(false);
    when(storageRpcMock.deleteNotification(anyString(), anyString())).thenReturn(false);

    assertThat(storage.delete(BUCKET_NAME)).isFalse();
    assertThat(storage.delete(BLOB_ID)).isFalse();
    assertThat(storage.deleteAcl(BUCKET_NAME, ACL_ENTITY)).isFalse();
    assertThat(storage.deleteDefaultAcl(BUCKET_NAME, ACL_ENTITY)).isFalse();
    assertThat(storage.deleteAcl(BLOB_ID, ACL_ENTITY)).isFalse();
    assertThat(storage.deleteNotification(BUCKET_NAME, "notif-1")).isFalse();

    verify(storageRpcMock, times(1))
        .delete(any(com.google.api.services.storage.model.Bucket.class), anyMap());
    verify(storageRpcMock, times(1)).delete(any(StorageObject.class), anyMap());
    verify(storageRpcMock, times(1)).deleteAcl(anyString(), anyString(), anyMap());
    verify(storageRpcMock, times(1)).deleteDefaultAcl(anyString(), anyString());
    verify(storageRpcMock, times(1))
        .deleteAcl(anyString(), anyString(), nullable(Long.class), anyString());
    verify(storageRpcMock, times(1)).deleteNotification(anyString(), anyString());

    Collection<MetricData> metrics = metricReader.collectAllMetrics();
    for (String op :
        ImmutableList.of(
            "DeleteBucket",
            "DeleteObject",
            "DeleteBucketACL",
            "DeleteDefaultObjectACL",
            "DeleteObjectACL",
            "DeleteNotification")) {
      assertMetricErrorType(
          metrics, METRIC_GCP_STORAGE_CLIENT_OPERATIONS, op, STATUS_NOT_FOUND, 1L);
      assertMetricErrorType(metrics, METRIC_GCP_STORAGE_CLIENT_ATTEMPTS, op, STATUS_NOT_FOUND, 1L);
      assertMetricErrorType(metrics, METRIC_GCP_STORAGE_CLIENT_ERRORS, op, STATUS_NOT_FOUND, 1L);
    }
    assertThat(
            getCounterValueWithAttr(
                metrics, METRIC_GCP_STORAGE_CLIENT_OPERATIONS, KEY_ERROR_TYPE, STATUS_OK))
        .isEqualTo(0L);
    assertThat(
            getCounterValueWithAttr(
                metrics, METRIC_GCP_STORAGE_CLIENT_ATTEMPTS, KEY_ERROR_TYPE, STATUS_OK))
        .isEqualTo(0L);
  }

  @Test
  public void testNullableGettersAndBooleanDeletesRecordOkOnFoundAndRecordExceptionOnThrow() {
    InMemoryMetricReader metricReader = InMemoryMetricReader.create();
    SdkMeterProvider meterProvider =
        SdkMeterProvider.builder().registerMetricReader(metricReader).build();
    HttpStorageOptions metricsOptions =
        options.toBuilder().setEnableOtelMetrics(true).setMeterProvider(meterProvider).build();
    Storage storage = metricsOptions.getService();

    StorageObject encodedResult = Conversions.json().blobInfo().encode(RESULT_INFO);
    BucketAccessControl bucketAclPb =
        new BucketAccessControl().setEntity("user-user@example.com").setRole("READER");
    ObjectAccessControl objectAclPb =
        new ObjectAccessControl().setEntity("user-user@example.com").setRole("READER");

    when(storageRpcMock.get(any(StorageObject.class), anyMap()))
        .thenReturn(encodedResult)
        .thenThrow(new StorageException(503, "Service Unavailable"));
    when(storageRpcMock.delete(any(StorageObject.class), anyMap()))
        .thenReturn(true)
        .thenThrow(new StorageException(503, "Service Unavailable"));
    when(storageRpcMock.getAcl(anyString(), anyString(), anyMap())).thenReturn(bucketAclPb);
    when(storageRpcMock.getAcl(anyString(), anyString(), nullable(Long.class), anyString()))
        .thenReturn(objectAclPb);

    assertThat(storage.get(BLOB_ID)).isNotNull();
    assertThat(storage.delete(BLOB_ID)).isTrue();
    assertThat(storage.getAcl(BUCKET_NAME, ACL_ENTITY)).isNotNull();
    assertThat(storage.getAcl(BLOB_ID, ACL_ENTITY)).isNotNull();
    assertThrows(StorageException.class, () -> storage.get(BLOB_ID));
    assertThrows(StorageException.class, () -> storage.delete(BLOB_ID));

    Collection<MetricData> metrics = metricReader.collectAllMetrics();
    assertMetricErrorType(
        metrics, METRIC_GCP_STORAGE_CLIENT_OPERATIONS, "GetObject", STATUS_OK, 1L);
    assertMetricErrorType(
        metrics, METRIC_GCP_STORAGE_CLIENT_OPERATIONS, "GetObject", STATUS_UNAVAILABLE, 1L);
    assertMetricErrorType(
        metrics, METRIC_GCP_STORAGE_CLIENT_OPERATIONS, "DeleteObject", STATUS_OK, 1L);
    assertMetricErrorType(
        metrics, METRIC_GCP_STORAGE_CLIENT_OPERATIONS, "DeleteObject", STATUS_UNAVAILABLE, 1L);
    assertMetricErrorType(
        metrics, METRIC_GCP_STORAGE_CLIENT_OPERATIONS, "GetBucketACL", STATUS_OK, 1L);
    assertMetricErrorType(
        metrics, METRIC_GCP_STORAGE_CLIENT_OPERATIONS, "GetObjectACL", STATUS_OK, 1L);
  }

  @Test
  public void testWriterSignedUrlInvalidUrlRecordsFailedOperation() throws Exception {
    InMemoryMetricReader metricReader = InMemoryMetricReader.create();
    SdkMeterProvider meterProvider =
        SdkMeterProvider.builder().registerMetricReader(metricReader).build();
    HttpStorageOptions metricsOptions =
        options.toBuilder().setEnableOtelMetrics(true).setMeterProvider(meterProvider).build();
    Storage storage = metricsOptions.getService();

    URL invalidSignedUrl = new URL("http://localhost:8080/not-a-valid-signed-url?invalid=query");
    assertThrows(StorageException.class, () -> storage.writer(invalidSignedUrl));

    Collection<MetricData> metrics = metricReader.collectAllMetrics();
    assertMetricErrorType(
        metrics, METRIC_GCP_STORAGE_CLIENT_OPERATIONS, "WriteObject", STATUS_UNKNOWN, 1L);
  }

  @Test
  public void testCreateFromPathDelegatesToInternalCreateFromAndRecordsOperation()
      throws Exception {
    InMemoryMetricReader metricReader = InMemoryMetricReader.create();
    SdkMeterProvider meterProvider =
        SdkMeterProvider.builder().registerMetricReader(metricReader).build();
    HttpStorageOptions metricsOptions =
        options.toBuilder().setEnableOtelMetrics(true).setMeterProvider(meterProvider).build();
    Storage storage = metricsOptions.getService();

    StorageObject encodedResult = Conversions.json().blobInfo().encode(RESULT_INFO);
    when(storageRpcMock.create(any(StorageObject.class), any(InputStream.class), anyMap()))
        .thenReturn(encodedResult);

    Path emptyTempFile = Files.createTempFile("storage-metrics-empty-", ".tmp");
    try {
      Blob created = storage.createFrom(BLOB_INFO, emptyTempFile);
      assertThat(created).isNotNull();
    } finally {
      Files.deleteIfExists(emptyTempFile);
    }

    Collection<MetricData> metrics = metricReader.collectAllMetrics();
    assertMetricErrorType(
        metrics, METRIC_GCP_STORAGE_CLIENT_OPERATIONS, "WriteObject", STATUS_OK, 1L);
    assertMetricErrorType(
        metrics, METRIC_GCP_STORAGE_CLIENT_ATTEMPTS, "WriteObject", STATUS_OK, 1L);
    assertHttpRequestBodySize(metrics, 0L);
  }

  @Test
  public void testUpdateUnmodifiedBucketAndBlobRecordsUpdateOperationName() {
    InMemoryMetricReader metricReader = InMemoryMetricReader.create();
    SdkMeterProvider meterProvider =
        SdkMeterProvider.builder().registerMetricReader(metricReader).build();
    HttpStorageOptions metricsOptions =
        options.toBuilder().setEnableOtelMetrics(true).setMeterProvider(meterProvider).build();
    Storage storage = metricsOptions.getService();

    com.google.api.services.storage.model.Bucket bucketPb =
        Conversions.json().bucketInfo().encode(BucketInfo.of(BUCKET_NAME));
    StorageObject encodedBlob = Conversions.json().blobInfo().encode(RESULT_INFO);
    when(storageRpcMock.get(any(com.google.api.services.storage.model.Bucket.class), anyMap()))
        .thenReturn(bucketPb);
    when(storageRpcMock.get(any(StorageObject.class), anyMap())).thenReturn(encodedBlob);

    Bucket updatedBucket = storage.update(BucketInfo.of(BUCKET_NAME));
    Blob updatedBlob = storage.update(BLOB_INFO);
    assertThat(updatedBucket).isNotNull();
    assertThat(updatedBlob).isNotNull();

    Collection<MetricData> metrics = metricReader.collectAllMetrics();
    assertMetricErrorType(
        metrics, METRIC_GCP_STORAGE_CLIENT_OPERATIONS, "UpdateBucket", STATUS_OK, 1L);
    assertMetricErrorType(
        metrics, METRIC_GCP_STORAGE_CLIENT_ATTEMPTS, "UpdateBucket", STATUS_OK, 1L);
    assertMetricErrorType(
        metrics, METRIC_GCP_STORAGE_CLIENT_OPERATIONS, "GetBucket", STATUS_OK, 0L);
    assertMetricErrorType(metrics, METRIC_GCP_STORAGE_CLIENT_ATTEMPTS, "GetBucket", STATUS_OK, 0L);

    assertMetricErrorType(
        metrics, METRIC_GCP_STORAGE_CLIENT_OPERATIONS, "UpdateObject", STATUS_OK, 1L);
    assertMetricErrorType(
        metrics, METRIC_GCP_STORAGE_CLIENT_ATTEMPTS, "UpdateObject", STATUS_OK, 1L);
    assertMetricErrorType(
        metrics, METRIC_GCP_STORAGE_CLIENT_OPERATIONS, "GetObject", STATUS_OK, 0L);
    assertMetricErrorType(metrics, METRIC_GCP_STORAGE_CLIENT_ATTEMPTS, "GetObject", STATUS_OK, 0L);
  }

  @Test
  public void testGetAndDelete404WithMetricsDisabledDoesNotRecordExceptionOnTracingSpan() {
    InMemorySpanExporter spanExporter = InMemorySpanExporter.create();
    SdkTracerProvider tracerProvider =
        SdkTracerProvider.builder()
            .addSpanProcessor(SimpleSpanProcessor.create(spanExporter))
            .build();
    OpenTelemetrySdk otel = OpenTelemetrySdk.builder().setTracerProvider(tracerProvider).build();
    HttpStorageOptions tracingOptions =
        options.toBuilder().setEnableOtelMetrics(false).setOpenTelemetry(otel).build();
    Storage storage = tracingOptions.getService();

    when(storageRpcMock.get(any(StorageObject.class), anyMap())).thenReturn(null);
    when(storageRpcMock.delete(any(StorageObject.class), anyMap())).thenReturn(false);

    assertThat(storage.get(BLOB_ID)).isNull();
    assertThat(storage.delete(BLOB_ID)).isFalse();

    List<SpanData> spans = spanExporter.getFinishedSpanItems();
    assertThat(spans).isNotEmpty();
    for (SpanData span : spans) {
      assertThat(span.getEvents()).isEmpty();
    }
  }

  @Test
  public void downloadTo_midStreamSocketTimeout_excludesPriorTransferTimeFromStallDuration() {
    assertStreamingMidStreamStallDuration(
        storage -> storage.downloadTo(BLOB_ID, new ByteArrayOutputStream()));
  }

  @Test
  public void readAllBytes_midStreamSocketTimeout_excludesPriorTransferTimeFromStallDuration() {
    assertStreamingMidStreamStallDuration(storage -> storage.readAllBytes(BLOB_ID));
  }

  @Test
  public void readAllBytes_withDebugMetricsAndMismatchedCrc32c_failsChecksumValidation() {
    withDebugHttpStorage(
        () ->
            new MockLowLevelHttpResponse()
                .setStatusCode(200)
                .setContent("hello")
                .addHeader("Content-Type", "application/octet-stream")
                .addHeader("x-goog-hash", "crc32c=AAAAAA=="),
        new AtomicLong(1_000_000_000L),
        (storage, metricReader) -> {
          StorageException thrown =
              assertThrows(StorageException.class, () -> storage.readAllBytes(BLOB_ID));
          assertThat(thrown.getCause()).isInstanceOf(ChecksumMismatchException.class);
          assertMetricErrorType(
              metricReader.collectAllMetrics(),
              METRIC_GCP_STORAGE_CLIENT_ERRORS,
              "ReadObject",
              STATUS_CHECKSUM_MISMATCH,
              1L);
        });
  }

  @Test
  @SuppressWarnings("deprecation")
  public void testCreateInputStreamRecordsRequestBodySize() {
    stubHttpUploadTransport();
    StorageImpl storage = newHttpStorage(true);

    storage.create(BLOB_INFO, new ByteArrayInputStream(new byte[200]));

    assertHttpRequestBodySize(200L);
  }

  @Test
  @SuppressWarnings("deprecation")
  public void testCreateInputStreamWhenStreamThrowsMidCopyRecordsPartialRequestBodySize() {
    stubHttpUploadTransport();
    StorageImpl storage = newHttpStorage(true);
    // Cross the stub's 8 KiB ByteStreams.exhaust buffer before failing.
    int bytesBeforeFailure = 3 * 8192 + 17;

    assertThrows(
        StorageException.class,
        () -> storage.create(BLOB_INFO, failingInputStreamAfter(bytesBeforeFailure)));

    Collection<MetricData> metrics = grpcMetricReader.collectAllMetrics();
    assertHttpRequestBodySize(metrics, bytesBeforeFailure);
    assertMetricErrorType(
        metrics, METRIC_GCP_STORAGE_CLIENT_OPERATIONS, "WriteObject", STATUS_CONNECTION_ERROR, 1L);
  }

  @Test
  @SuppressWarnings("deprecation")
  public void testCreateInputStreamWhenMetricsDisabledDoesNotWrapStream() {
    stubHttpUploadTransport();
    StorageImpl storage = newHttpStorage(false);
    ByteArrayInputStream rawStream = new ByteArrayInputStream(new byte[64]);

    storage.create(BLOB_INFO, rawStream);

    verify(storageRpcMock).create(any(StorageObject.class), same(rawStream), anyMap());
    assertThat(grpcMetricReader.collectAllMetrics()).isEmpty();
  }

  @Test
  public void testCreateFromInputStreamRecordsRequestBodySize() throws IOException {
    stubHttpUploadTransport();
    StorageImpl storage = newHttpStorage(true);

    storage.createFrom(BLOB_INFO, new ByteArrayInputStream(new byte[250]));

    assertHttpRequestBodySize(250L);
  }

  @Test
  public void testCreateFromPathNonEmptyRecordsRequestBodySize() throws IOException {
    stubHttpUploadTransport();
    StorageImpl storage = newHttpStorage(true);
    Path file1 = tmpDir.newFile("http-size.bin").toPath();
    Files.write(file1, new byte[300]);

    storage.createFrom(BLOB_INFO, file1);

    assertHttpRequestBodySize(300L);
  }

  @Test
  public void testCreateEmptyBlobRecordsZeroRequestBodySize() {
    stubHttpUploadTransport();
    StorageImpl storage = newHttpStorage(true);

    storage.create(BLOB_INFO);

    assertHttpRequestBodySize(0L);
  }

  @Test
  public void testWriterRecordsRequestBodySize() throws IOException {
    stubHttpUploadTransport();
    StorageImpl storage = newHttpStorage(true);

    try (WriteChannel writer = storage.writer(BLOB_INFO)) {
      writer.write(ByteBuffer.wrap(new byte[350]));
    }

    assertHttpRequestBodySize(350L);
  }

  @Test
  public void testBlobWriteChannelV2RestoreRecordsRestoredAndSubsequentRequestBodySize()
      throws IOException {
    stubHttpUploadTransport();
    StorageImpl storage = newHttpStorage(true);
    int chunkSize = 256 * 1024;
    WriteChannel initial = storage.writer(BLOB_INFO);
    initial.setChunkSize(chunkSize);
    initial.write(ByteBuffer.wrap(new byte[chunkSize + 500]));
    assertThat(((BaseStorageWriteChannel<?>) initial).getCommittedPosition()).isEqualTo(chunkSize);
    RestorableState<WriteChannel> capturedState = initial.capture();

    try (WriteChannel restored = capturedState.restore()) {
      restored.write(ByteBuffer.wrap(new byte[200]));
    }

    assertHttpRequestBodySize(chunkSize + 500L + 200L);
  }

  @Test
  public void testReadAllBytesRecordsResponseBodySize() {
    byte[] payload = "response-body-bytes".getBytes(StandardCharsets.UTF_8);
    when(storageRpcMock.load(any(StorageObject.class), anyMap())).thenReturn(payload);
    Storage storage = newHttpStorage(true);

    byte[] actual = storage.readAllBytes(BLOB_ID);
    assertThat(actual).isEqualTo(payload);

    assertHttpResponseBodySize(payload.length, STATUS_OK);
  }

  @Test
  public void testReadAllBytesWhenEmptyBlobRecordsZeroResponseBodySize() {
    when(storageRpcMock.load(any(StorageObject.class), anyMap())).thenReturn(new byte[0]);
    Storage storage = newHttpStorage(true);

    assertThat(storage.readAllBytes(BLOB_ID)).isEmpty();

    assertHttpResponseBodySize(0L, STATUS_OK);
  }

  @Test
  public void testReadAllBytesWhenFailedRecordsZeroResponseBodySizeAndError() {
    when(storageRpcMock.load(any(StorageObject.class), anyMap()))
        .thenThrow(new StorageException(403, "Forbidden"));
    Storage storage = newHttpStorage(true);

    assertThrows(StorageException.class, () -> storage.readAllBytes(BLOB_ID));

    assertHttpResponseBodySize(0L, STATUS_PERMISSION_DENIED);
  }

  @Test
  public void testReadAllBytesWhenMetricsDisabledDoesNotEmitMetrics() {
    byte[] payload = "response-body-bytes".getBytes(StandardCharsets.UTF_8);
    when(storageRpcMock.load(any(StorageObject.class), anyMap())).thenReturn(payload);
    Storage storage = newHttpStorage(false);

    assertThat(storage.readAllBytes(BLOB_ID)).isEqualTo(payload);
    assertThat(grpcMetricReader.collectAllMetrics()).isEmpty();
  }

  @Test
  public void testDownloadToRecordsResponseBodySizeAcrossRetriesWithoutDoubleCounting() {
    byte[] payload =
        "0123456789abcdefghij0123456789abcdefghij0123456789".getBytes(StandardCharsets.UTF_8);
    AtomicInteger callCount = new AtomicInteger(0);
    doAnswer(
            invocation -> {
              long position = invocation.getArgument(2);
              OutputStream out = invocation.getArgument(3);
              int attempt = callCount.incrementAndGet();
              if (attempt == 1) {
                out.write(payload, 0, 20);
                throw new StorageException(503, "Transient failure after 20 bytes");
              }
              out.write(payload, (int) position, payload.length - (int) position);
              return (long) (payload.length - (int) position);
            })
        .when(storageRpcMock)
        .read(any(StorageObject.class), anyMap(), anyLong(), any(OutputStream.class));

    Storage storage =
        options.toBuilder()
            .setRetrySettings(
                RetrySettings.newBuilder()
                    .setMaxAttempts(3)
                    .setInitialRetryDelayDuration(Duration.ofMillis(1))
                    .setMaxRetryDelayDuration(Duration.ofMillis(5))
                    .setRetryDelayMultiplier(1.0)
                    .build())
            .setMeterProvider(grpcMeterProvider)
            .setEnableOtelMetrics(true)
            .build()
            .getService();

    ByteArrayOutputStream out = new ByteArrayOutputStream();
    storage.downloadTo(BLOB_ID, out);
    assertThat(out.toByteArray()).isEqualTo(payload);
    assertThat(callCount.get()).isEqualTo(2);

    assertHttpResponseBodySize(payload.length, STATUS_OK);
  }

  @Test
  public void testDownloadToRecordsPartialResponseBodySizeWhenTerminalFailureOccurs() {
    byte[] partial = new byte[24];
    doAnswer(
            invocation -> {
              OutputStream out = invocation.getArgument(3);
              out.write(partial);
              throw new StorageException(403, "Forbidden after partial download");
            })
        .when(storageRpcMock)
        .read(any(StorageObject.class), anyMap(), anyLong(), any(OutputStream.class));
    Storage storage = newHttpStorage(true);

    ByteArrayOutputStream out = new ByteArrayOutputStream();
    assertThrows(StorageException.class, () -> storage.downloadTo(BLOB_ID, out));
    assertThat(out.size()).isEqualTo(partial.length);

    assertHttpResponseBodySize(partial.length, STATUS_PERMISSION_DENIED);
  }

  @Test
  public void testReaderRecordsResponseBodySize() throws IOException {
    byte[] payload = "http-reader-payload".getBytes(StandardCharsets.UTF_8);
    MockHttpTransport readTransport =
        new MockHttpTransport() {
          @Override
          public LowLevelHttpRequest buildRequest(String method, String url) {
            return new MockLowLevelHttpRequest(url) {
              @Override
              public LowLevelHttpResponse execute() {
                return new MockLowLevelHttpResponse()
                    .setStatusCode(200)
                    .addHeader("Content-Length", Integer.toString(payload.length))
                    .setContent(payload);
              }
            };
          }
        };
    com.google.api.services.storage.Storage apiary =
        new com.google.api.services.storage.Storage(
            readTransport, GsonFactory.getDefaultInstance(), null);
    when(storageRpcMock.getStorage()).thenReturn(apiary);
    Storage storage = newHttpStorage(true);

    try (ReadChannel channel = storage.reader(BLOB_ID)) {
      ByteArrayOutputStream actual = new ByteArrayOutputStream();
      ByteStreams.copy(channel, Channels.newChannel(actual));
      assertThat(actual.toByteArray()).isEqualTo(payload);
    }

    assertHttpResponseBodySize(payload.length, STATUS_OK);
  }

  @Test
  public void testReaderMidStreamRetryRecordsFailedAndOkAttempts() throws IOException {
    // The first body exceeds ByteStreams.copy's 8 KiB buffer, so it fails mid-read.
    when(storageRpcMock.getStorage())
        .thenReturn(
            ApiaryUnbufferedReadableByteChannelTest.mockStorageClient(
                call ->
                    ApiaryUnbufferedReadableByteChannelTest.okResponse(
                        call == 1
                            ? new SequenceInputStream(
                                new ByteArrayInputStream(new byte[16 * 1024]),
                                new InputStream() {
                                  @Override
                                  public int read() throws IOException {
                                    throw new SocketException("Connection reset");
                                  }
                                })
                            : new ByteArrayInputStream(new byte[1024]))));
    Storage storage =
        options.toBuilder()
            .setRetrySettings(RetrySettings.newBuilder().setMaxAttempts(2).build())
            .setEnableOtelMetrics(true)
            .setMeterProvider(grpcMeterProvider)
            .build()
            .getService();

    try (ReadChannel channel = storage.reader(BLOB_ID)) {
      assertThat(ByteStreams.copy(channel, Channels.newChannel(ByteStreams.nullOutputStream())))
          .isEqualTo(17 * 1024);
    }

    assertMidStreamRetryAttempts(
        StorageClientMetrics.KEY_HTTP_RESPONSE_STATUS_CODE, STATUS_CONNECTION_ERROR, 0L, 200L);
  }

  // --- gRPC veneer metrics tests (FakeServer) ---

  @Test
  public void grpc_createBucket_recordsCreateBucketOperationMetric() throws Exception {
    StorageImplBase service =
        new StorageImplBase() {
          @Override
          public void createBucket(
              CreateBucketRequest request,
              StreamObserver<com.google.storage.v2.Bucket> responseObserver) {
            respondUnary(responseObserver, grpcBucketProto(GRPC_BUCKET_NAME));
          }
        };
    assertGrpcOperationAndAttempt(
        service,
        "CreateBucket",
        1L,
        s -> assertThat(s.create(BucketInfo.of(GRPC_BUCKET_NAME))).isNotNull());
  }

  @Test
  public void grpc_getBlob_recordsGetObjectOperationMetric() throws Exception {
    StorageImplBase service =
        getObjectService(obs -> respondUnary(obs, grpcObjectProto(GRPC_BLOB_NAME)));
    assertGrpcOperationAndAttempt(
        service, "GetObject", 1L, s -> assertThat(s.get(GRPC_BLOB_ID)).isNotNull());
  }

  @Test
  public void grpc_deleteBlob_recordsDeleteObjectOperationMetric() throws Exception {
    StorageImplBase service =
        deleteObjectService(obs -> respondUnary(obs, Empty.getDefaultInstance()));
    assertGrpcOperationAndAttempt(
        service, "DeleteObject", 1L, s -> assertThat(s.delete(GRPC_BLOB_ID)).isTrue());
  }

  @Test
  public void grpc_updateBlob_recordsUpdateObjectOperationMetric() throws Exception {
    StorageImplBase service =
        new StorageImplBase() {
          @Override
          public void updateObject(
              UpdateObjectRequest request, StreamObserver<Object> responseObserver) {
            respondUnary(
                responseObserver,
                grpcObjectProto(GRPC_BLOB_NAME).toBuilder().setContentType("text/plain").build());
          }
        };
    assertGrpcOperationAndAttempt(
        service,
        "UpdateObject",
        1L,
        s ->
            assertThat(
                    s.update(
                        BlobInfo.newBuilder(GRPC_BUCKET_NAME, GRPC_BLOB_NAME)
                            .setContentType("text/plain")
                            .build()))
                .isNotNull());
  }

  @Test
  public void grpc_restoreBlob_recordsRestoreObjectOperationMetric() throws Exception {
    StorageImplBase service =
        new StorageImplBase() {
          @Override
          public void restoreObject(
              RestoreObjectRequest request, StreamObserver<Object> responseObserver) {
            respondUnary(
                responseObserver,
                grpcObjectProto(GRPC_BLOB_NAME).toBuilder().setGeneration(1L).build());
          }
        };
    assertGrpcOperationAndAttempt(
        service,
        "RestoreObject",
        1L,
        s -> assertThat(s.restore(BlobId.of(GRPC_BUCKET_NAME, GRPC_BLOB_NAME, 1L))).isNotNull());
  }

  @Test
  public void grpc_moveBlob_recordsMoveObjectOperationMetric() throws Exception {
    StorageImplBase service =
        new StorageImplBase() {
          @Override
          public void moveObject(
              MoveObjectRequest request, StreamObserver<Object> responseObserver) {
            respondUnary(responseObserver, grpcObjectProto("dst-blob"));
          }
        };
    assertGrpcOperationAndAttempt(
        service,
        "MoveObject",
        1L,
        s ->
            assertThat(
                    s.moveBlob(
                        MoveBlobRequest.newBuilder()
                            .setSource(GRPC_BLOB_ID)
                            .setTarget(BlobId.of(GRPC_BUCKET_NAME, "dst-blob"))
                            .build()))
                .isNotNull());
  }

  @Test
  public void grpc_deleteBlob_onNonExistentObject_returnsFalseWithErrorTypeNotFound()
      throws Exception {
    StorageImplBase service = deleteObjectService(StorageImplMetricsTest::respondNotFound);

    try (FakeServer server = FakeServer.of(service);
        GrpcStorageImpl storage = newGrpcStorage(server)) {
      assertThat(storage.delete(BlobId.of(GRPC_BUCKET_NAME, "non-existent"))).isFalse();
      assertGrpcUnaryNotFoundRecorded("DeleteObject");
    }
  }

  @Test
  public void grpc_getBlob_onNonExistent_returnsNullWithErrorTypeNotFound() throws Exception {
    StorageImplBase service = getObjectService(StorageImplMetricsTest::respondNotFound);

    try (FakeServer server = FakeServer.of(service);
        GrpcStorageImpl storage = newGrpcStorage(server)) {
      assertThat(storage.get(BlobId.of(GRPC_BUCKET_NAME, "non-existent"))).isNull();
      assertGrpcUnaryNotFoundRecorded("GetObject");
    }
  }

  @Test
  public void grpc_deleteBucketAcl_onNonExistent_returnsFalseWithErrorTypeNotFound()
      throws Exception {
    StorageImplBase service = getBucketService(StorageImplMetricsTest::respondNotFound);

    try (FakeServer server = FakeServer.of(service);
        GrpcStorageImpl storage = newGrpcStorage(server)) {
      assertThat(storage.deleteAcl(GRPC_BUCKET_NAME, User.ofAllAuthenticatedUsers())).isFalse();
      assertGrpcUnaryNotFoundRecorded("DeleteBucketACL");
    }
  }

  @Test
  public void grpc_deleteDefaultObjectAcl_onNonExistent_returnsFalseWithErrorTypeNotFound()
      throws Exception {
    StorageImplBase service = getBucketService(StorageImplMetricsTest::respondNotFound);

    try (FakeServer server = FakeServer.of(service);
        GrpcStorageImpl storage = newGrpcStorage(server)) {
      assertThat(storage.deleteDefaultAcl(GRPC_BUCKET_NAME, User.ofAllAuthenticatedUsers()))
          .isFalse();
      assertGrpcUnaryNotFoundRecorded("DeleteDefaultObjectACL");
    }
  }

  @Test
  public void grpc_deleteObjectAcl_onNonExistent_returnsFalseWithErrorTypeNotFound()
      throws Exception {
    StorageImplBase service = getObjectService(StorageImplMetricsTest::respondNotFound);

    try (FakeServer server = FakeServer.of(service);
        GrpcStorageImpl storage = newGrpcStorage(server)) {
      assertThat(storage.deleteAcl(GRPC_BLOB_ID, User.ofAllAuthenticatedUsers())).isFalse();
      assertGrpcUnaryNotFoundRecorded("DeleteObjectACL");
    }
  }

  @Test
  public void grpc_internalDirectUpload_doesNotEmitTopLevelOperation() throws Exception {
    CapturingMetricsContextInterceptor interceptor =
        new CapturingMetricsContextInterceptor("/WriteObject");

    try (FakeServer server = FakeServer.of(uploadService());
        GrpcStorageImpl storage = newGrpcStorage(server, true, interceptor)) {
      assertThat(
              storage.internalDirectUpload(
                  GRPC_BLOB_INFO,
                  Opts.empty(),
                  ByteBuffer.wrap("hello".getBytes(StandardCharsets.UTF_8))))
          .isNotNull();
      assertThat(interceptor.getInterceptedCallCount()).isEqualTo(1);
      assertThat(interceptor.getCapturedContext()).isNull();
      assertNoGrpcOperationMetrics();
    }
  }

  @Test
  public void grpc_internalObjectGet_doesNotEmitTopLevelOperation() throws Exception {
    StorageImplBase service =
        getObjectService(obs -> respondUnary(obs, grpcObjectProto(GRPC_BLOB_NAME)));

    try (FakeServer server = FakeServer.of(service);
        GrpcStorageImpl storage = newGrpcStorage(server)) {
      assertThat(storage.internalObjectGet(GRPC_BLOB_ID, Opts.empty())).isNotNull();
      assertNoGrpcOperationMetrics();
    }
  }

  @Test
  public void grpc_internalObjectDelete_doesNotEmitTopLevelOperation() throws Exception {
    StorageImplBase service =
        deleteObjectService(obs -> respondUnary(obs, Empty.getDefaultInstance()));

    try (FakeServer server = FakeServer.of(service);
        GrpcStorageImpl storage = newGrpcStorage(server)) {
      storage.internalObjectDelete(GRPC_BLOB_ID, Opts.empty());
      assertNoGrpcOperationMetrics();
    }
  }

  @Test
  public void grpc_internalObjectGet_onNotFound_throwsWithoutTopLevelOperation() throws Exception {
    StorageImplBase service = getObjectService(StorageImplMetricsTest::respondNotFound);

    try (FakeServer server = FakeServer.of(service);
        GrpcStorageImpl storage = newGrpcStorage(server)) {
      assertThrows(
          StorageException.class, () -> storage.internalObjectGet(GRPC_BLOB_ID, Opts.empty()));
      assertNoGrpcOperationMetrics();
    }
  }

  @Test
  public void grpc_listBuckets_metricsDisabled_getNextPage_preservesPagination() throws Exception {
    CapturingMetricsContextInterceptor interceptor =
        new CapturingMetricsContextInterceptor("/ListBuckets");
    List<ListBucketsRequest> capturedRequests = Collections.synchronizedList(new ArrayList<>());

    try (FakeServer server = FakeServer.of(listBucketsService(capturedRequests));
        GrpcStorageImpl storage = newGrpcStorage(server, false, interceptor)) {
      Page<Bucket> firstBucketPage = storage.list();
      Page<Bucket> secondBucketPage = firstBucketPage.getNextPage();
      assertThat(secondBucketPage).isNotNull();
      assertThat(bucketNames(secondBucketPage.getValues())).containsExactly("b2");
      assertThat(secondBucketPage.hasNextPage()).isFalse();
      // Existing behavior returns a decorator wrapping a null page here.
      assertThat(secondBucketPage.getNextPage()).isNotNull();
      assertListBucketsPageTokens(capturedRequests);
      assertThat(interceptor.getCapturedContexts()).containsExactly(null, null);
      assertThat(grpcMetricReader.collectAllMetrics()).isEmpty();
    }
  }

  @Test
  public void grpc_listBuckets_metricsDisabled_iterateAll_preservesPagination() throws Exception {
    CapturingMetricsContextInterceptor interceptor =
        new CapturingMetricsContextInterceptor("/ListBuckets");
    List<ListBucketsRequest> capturedRequests = Collections.synchronizedList(new ArrayList<>());

    try (FakeServer server = FakeServer.of(listBucketsService(capturedRequests));
        GrpcStorageImpl storage = newGrpcStorage(server, false, interceptor)) {
      assertThat(bucketNames(storage.list().iterateAll())).containsExactly("b1", "b2").inOrder();
      assertListBucketsPageTokens(capturedRequests);
      assertThat(interceptor.getCapturedContexts()).containsExactly(null, null);
      assertThat(grpcMetricReader.collectAllMetrics()).isEmpty();
    }
  }

  @Test
  public void grpc_listBuckets_getNextPage_recordsSingleOperationAndMultipleAttempts()
      throws Exception {
    CapturingMetricsContextInterceptor interceptor =
        new CapturingMetricsContextInterceptor("/ListBuckets");
    List<ListBucketsRequest> capturedRequests = Collections.synchronizedList(new ArrayList<>());

    try (FakeServer server = FakeServer.of(listBucketsService(capturedRequests));
        GrpcStorageImpl storage = newGrpcStorage(server, true, interceptor)) {
      Page<Bucket> firstBucketPage = storage.list();
      Page<Bucket> secondBucketPage = firstBucketPage.getNextPage();
      assertThat(secondBucketPage).isNotNull();
      assertThat(bucketNames(secondBucketPage.getValues())).containsExactly("b2");
      assertThat(secondBucketPage.hasNextPage()).isFalse();
      assertThat(secondBucketPage.getNextPage()).isNotNull();
      assertListBucketsPageTokens(capturedRequests);
      assertThat(interceptor.getCapturedContexts()).containsExactly(null, null);
      assertGrpcOperationCount("ListBuckets", STATUS_OK, 1L);
      assertGrpcAttemptCount("ListBuckets", 2L);
    }
  }

  @Test
  public void grpc_listBuckets_iterateAll_recordsSingleOperationAndMultipleAttempts()
      throws Exception {
    CapturingMetricsContextInterceptor interceptor =
        new CapturingMetricsContextInterceptor("/ListBuckets");
    List<ListBucketsRequest> capturedRequests = Collections.synchronizedList(new ArrayList<>());

    try (FakeServer server = FakeServer.of(listBucketsService(capturedRequests));
        GrpcStorageImpl storage = newGrpcStorage(server, true, interceptor)) {
      assertThat(bucketNames(storage.list().iterateAll())).containsExactly("b1", "b2").inOrder();
      assertListBucketsPageTokens(capturedRequests);
      assertThat(interceptor.getCapturedContexts()).containsExactly(null, null);
      assertGrpcOperationCount("ListBuckets", STATUS_OK, 1L);
      assertGrpcAttemptCount("ListBuckets", 2L);
    }
  }

  @Test
  public void grpc_listBuckets_iterateAll_retriesPage2FailureAndRecordsAttempts() throws Exception {
    CapturingMetricsContextInterceptor interceptor =
        new CapturingMetricsContextInterceptor("/ListBuckets");
    AtomicInteger page2Calls = new AtomicInteger(0);
    StorageImplBase service =
        new StorageImplBase() {
          @Override
          public void listBuckets(
              ListBucketsRequest request, StreamObserver<ListBucketsResponse> responseObserver) {
            if (request.getPageToken().isEmpty()) {
              respondUnary(
                  responseObserver,
                  ListBucketsResponse.newBuilder()
                      .addBuckets(grpcBucketProto("b1"))
                      .setNextPageToken("token-2")
                      .build());
            } else if (page2Calls.getAndIncrement() == 0) {
              responseObserver.onError(
                  Status.UNAVAILABLE.withDescription("transient").asRuntimeException());
            } else {
              respondUnary(
                  responseObserver,
                  ListBucketsResponse.newBuilder().addBuckets(grpcBucketProto("b2")).build());
            }
          }
        };

    try (FakeServer server = FakeServer.of(service);
        GrpcStorageImpl storage = newGrpcStorage(server, true, interceptor)) {
      assertThat(bucketNames(storage.list().iterateAll())).containsExactly("b1", "b2").inOrder();
      assertThat(interceptor.getCapturedContexts()).containsExactly(null, null, null);
      assertGrpcOperationCount("ListBuckets", STATUS_OK, 1L);
      assertGrpcAttemptCount("ListBuckets", 3L);
      assertMetricErrorType(
          grpcMetricReader.collectAllMetrics(),
          METRIC_GCP_STORAGE_CLIENT_ERRORS,
          "ListBuckets",
          STATUS_UNAVAILABLE,
          1L);
    }
  }

  @Test
  public void grpc_listBuckets_metricsEnabled_getNextPage_propagatesFailureWithoutRetrying()
      throws Exception {
    CapturingMetricsContextInterceptor interceptor =
        new CapturingMetricsContextInterceptor("/ListBuckets");
    try (FakeServer server = FakeServer.of(listBucketsPage2FailingService());
        GrpcStorageImpl storage = newGrpcStorage(server, true, interceptor)) {
      Page<Bucket> firstPage = storage.list();
      assertThrows(UnavailableException.class, firstPage::getNextPage);
      assertThat(interceptor.getInterceptedCallCount()).isEqualTo(2);
      assertGrpcOperationCount("ListBuckets", STATUS_OK, 1L);
      assertGrpcAttemptCount("ListBuckets", 2L);
      assertMetricErrorType(
          grpcMetricReader.collectAllMetrics(),
          METRIC_GCP_STORAGE_CLIENT_ERRORS,
          "ListBuckets",
          STATUS_UNAVAILABLE,
          1L);
    }
  }

  @Test
  public void grpc_listBuckets_metricsDisabled_getNextPage_propagatesFailureWithoutRetrying()
      throws Exception {
    CapturingMetricsContextInterceptor interceptor =
        new CapturingMetricsContextInterceptor("/ListBuckets");
    try (FakeServer server = FakeServer.of(listBucketsPage2FailingService());
        GrpcStorageImpl storage = newGrpcStorage(server, false, interceptor)) {
      Page<Bucket> firstPage = storage.list();
      assertThrows(UnavailableException.class, firstPage::getNextPage);
      assertThat(interceptor.getInterceptedCallCount()).isEqualTo(2);
      assertThat(grpcMetricReader.collectAllMetrics()).isEmpty();
    }
  }

  @Test
  public void grpc_listBuckets_partialSuccessPagination_recordsSingleOperationAndMultipleAttempts()
      throws Exception {
    CapturingMetricsContextInterceptor interceptor =
        new CapturingMetricsContextInterceptor("/ListBuckets");

    try (FakeServer server = FakeServer.of(listBucketsService());
        GrpcStorageImpl storage = newGrpcStorage(server, true, interceptor)) {
      Page<Bucket> partialPage1 = storage.list(BucketListOption.returnPartialSuccess(true));
      assertThat(partialPage1.getNextPage()).isNotNull();
      assertFreshContextPerPage(interceptor);
      assertGrpcOperationCount("ListBuckets", STATUS_OK, 1L);
      assertGrpcAttemptCount("ListBuckets", 2L);
    }
  }

  @Test
  public void grpc_listObjects_pagination_recordsSingleOperationAndMultipleAttempts()
      throws Exception {
    CapturingMetricsContextInterceptor interceptor =
        new CapturingMetricsContextInterceptor("/ListObjects");

    try (FakeServer server = FakeServer.of(listObjectsService());
        GrpcStorageImpl storage = newGrpcStorage(server, true, interceptor)) {
      Page<Blob> firstObjectPage = storage.list(GRPC_BUCKET_NAME);
      assertThat(firstObjectPage.getNextPage()).isNotNull();
      assertFreshContextPerPage(interceptor);
      assertGrpcOperationCount("ListObjects", STATUS_OK, 1L);
      assertGrpcAttemptCount("ListObjects", 2L);
    }
  }

  @Test
  public void grpc_updateBucket_withNoModifiedFields_recordsUpdateBucketOperationMetric()
      throws Exception {
    StorageImplBase service =
        getBucketService(obs -> respondUnary(obs, grpcBucketProto(GRPC_BUCKET_NAME)));

    try (FakeServer server = FakeServer.of(service);
        GrpcStorageImpl storage = newGrpcStorage(server)) {
      BucketInfo unmodifiedBucket = BucketInfo.of(GRPC_BUCKET_NAME);
      assertThat(unmodifiedBucket.getModifiedFields()).isEmpty();
      assertThat(storage.update(unmodifiedBucket)).isNotNull();
      assertGrpcOperationCount("UpdateBucket", STATUS_OK, 1L);
      assertGrpcNoOperationRecorded("GetBucket");
    }
  }

  @Test
  public void grpc_updateBlob_withNoModifiedFields_recordsUpdateObjectOperationMetric()
      throws Exception {
    StorageImplBase service =
        getObjectService(obs -> respondUnary(obs, grpcObjectProto(GRPC_BLOB_NAME)));

    try (FakeServer server = FakeServer.of(service);
        GrpcStorageImpl storage = newGrpcStorage(server)) {
      assertThat(GRPC_BLOB_INFO.getModifiedFields()).isEmpty();
      assertThat(storage.update(GRPC_BLOB_INFO)).isNotNull();
      assertGrpcOperationCount("UpdateObject", STATUS_OK, 1L);
      assertGrpcNoOperationRecorded("GetObject");
    }
  }

  @Test
  public void grpc_readAllBytes_ioExceptionWrappedStorageException_recordsUnwrappedErrorType()
      throws Exception {
    assertGrpcReadNotFoundRecorded(storage -> storage.readAllBytes(GRPC_BLOB_ID));
  }

  @Test
  public void
      grpc_downloadToOutputStream_ioExceptionWrappedStorageException_recordsUnwrappedErrorType()
          throws Exception {
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    assertGrpcReadNotFoundRecorded(storage -> storage.downloadTo(GRPC_BLOB_ID, out));
  }

  @Test
  public void grpc_downloadToPath_errorThrown_recordsNonOkOperation() throws Exception {
    ClientInterceptor failingInterceptor =
        failingInterceptor(
            "/ReadObject",
            () -> {
              throw new AssertionError("simulated fatal error");
            });
    Path target = tmpDir.newFile("download.bin").toPath();

    try (FakeServer server = FakeServer.of(new StorageImplBase() {});
        GrpcStorageImpl storage = newGrpcStorage(server, true, failingInterceptor)) {
      assertThrows(AssertionError.class, () -> storage.downloadTo(GRPC_BLOB_ID, target));
      assertGrpcOperationCount("ReadObject", STATUS_OK, 0L);
      assertGrpcOperationCount("ReadObject", STATUS_UNKNOWN, 1L);
    }
  }

  @Test
  public void grpc_reader_recordsReadObjectOperationMetric() throws Exception {
    try (FakeServer server = FakeServer.of(readObjectService("hello"));
        GrpcStorageImpl storage = newGrpcStorage(server)) {
      ByteBuffer dst = ByteBuffer.allocate(16);
      try (ReadChannel channel = storage.reader(GRPC_BLOB_ID)) {
        assertThat(channel.read(dst)).isEqualTo(5);
      }
      assertGrpcOperationCount("ReadObject", STATUS_OK, 1L);
      assertGrpcAttemptCount("ReadObject", 1L);
      assertGrpcResponseBodySize(5L, STATUS_OK);
    }
  }

  @Test
  public void grpc_createInputStream_recordsWriteObjectOperationAndAttemptMetrics()
      throws Exception {
    try (FakeServer server = FakeServer.of(uploadService());
        GrpcStorageImpl storage = newGrpcStorage(server)) {
      Blob blob =
          storage.create(
              GRPC_BLOB_INFO, new ByteArrayInputStream("hello".getBytes(StandardCharsets.UTF_8)));

      assertThat(blob).isNotNull();
      assertGrpcOperationCount("WriteObject", STATUS_OK, 1L);
      assertGrpcAttemptCount("WriteObject", 1L);
      assertGrpcRequestBodySize(5L);
    }
  }

  @Test
  public void grpc_createInputStream_nullBlobInfo_throwsNpeWithoutRecordingMetrics()
      throws Exception {
    try (FakeServer server = FakeServer.of(new StorageImplBase() {});
        GrpcStorageImpl storage = newGrpcStorage(server)) {
      assertThrows(
          NullPointerException.class,
          () ->
              storage.create(
                  null, new ByteArrayInputStream("hello".getBytes(StandardCharsets.UTF_8))));
      assertThat(grpcMetricReader.collectAllMetrics()).isEmpty();
    }
  }

  @Test
  public void grpc_createInputStream_ioException_recordsConnectionErrorOnAttemptAndOperation()
      throws Exception {
    // Cross ByteStreams.copy's 8 KiB buffer before failing.
    int bytesBeforeFailure = 3 * 8192 + 17;

    try (FakeServer server = FakeServer.of(uploadService());
        GrpcStorageImpl storage = newGrpcStorage(server)) {
      assertThrows(
          StorageException.class,
          () -> storage.create(GRPC_BLOB_INFO, failingInputStreamAfter(bytesBeforeFailure)));
      Collection<MetricData> metrics = grpcMetricReader.collectAllMetrics();
      assertMetricErrorType(
          metrics,
          METRIC_GCP_STORAGE_CLIENT_OPERATIONS,
          "WriteObject",
          STATUS_CONNECTION_ERROR,
          1L);
      assertMetricErrorType(
          metrics, METRIC_GCP_STORAGE_CLIENT_ATTEMPTS, "WriteObject", STATUS_CONNECTION_ERROR, 1L);
      assertMetricErrorType(
          metrics, METRIC_GCP_STORAGE_CLIENT_ERRORS, "WriteObject", STATUS_CONNECTION_ERROR, 1L);
      assertGrpcOperationCount("WriteObject", STATUS_OK, 0L);
      assertGrpcRequestBodySize(bytesBeforeFailure);
    }
  }

  @Test
  public void grpc_createBytes_recordsSingleWriteObjectOperation() throws Exception {
    byte[] bytes = "hello".getBytes(StandardCharsets.UTF_8);
    assertWriteObjectEntryPoint(s -> assertThat(s.create(GRPC_BLOB_INFO, bytes)).isNotNull(), 1L);
  }

  @Test
  public void grpc_createFromPath_recordsSingleWriteObjectOperation() throws Exception {
    Path src = tmpDir.newFile("upload.bin").toPath();
    Files.write(src, "hello".getBytes(StandardCharsets.UTF_8));
    assertWriteObjectEntryPoint(s -> assertThat(s.createFrom(GRPC_BLOB_INFO, src)).isNotNull(), 2L);
  }

  @Test
  public void grpc_createFromInputStream_recordsSingleWriteObjectOperation() throws Exception {
    byte[] bytes = "hello".getBytes(StandardCharsets.UTF_8);
    assertWriteObjectEntryPoint(
        s -> assertThat(s.createFrom(GRPC_BLOB_INFO, new ByteArrayInputStream(bytes))).isNotNull(),
        2L);
  }

  @Test
  public void grpc_createFromPath_writeFailure_recordsFailedWriteObjectOperation()
      throws Exception {
    Path src = tmpDir.newFile("upload-fail.bin").toPath();
    Files.write(src, "hello".getBytes(StandardCharsets.UTF_8));

    try (FakeServer server = FakeServer.of(failingWriteObjectUploadService());
        GrpcStorageImpl storage = newGrpcStorage(server)) {
      assertThrows(StorageException.class, () -> storage.createFrom(GRPC_BLOB_INFO, src));
      assertGrpcOperationCount("WriteObject", STATUS_PERMISSION_DENIED, 1L);
      assertGrpcOperationCount("WriteObject", STATUS_OK, 0L);
      assertGrpcAttemptCount("WriteObject", 2L);
      assertGrpcRequestBodySize(5L);
    }
  }

  @Test
  public void grpc_writer_recordsStartAndWriteAttemptsUnderSingleOperation() throws Exception {
    try (FakeServer server = FakeServer.of(uploadService());
        GrpcStorageImpl storage = newGrpcStorage(server)) {
      try (WriteChannel writer = storage.writer(GRPC_BLOB_INFO)) {
        writer.write(ByteBuffer.wrap("hello".getBytes(StandardCharsets.UTF_8)));
      }
      assertGrpcOperationCount("WriteObject", STATUS_OK, 1L);
      assertGrpcAttemptCount("WriteObject", 2L);
      assertGrpcRequestBodySize(5L);
    }
  }

  @Test
  public void grpc_writer_startResumableWriteFailure_recordsFailedOperation() throws Exception {
    StorageImplBase service =
        new StorageImplBase() {
          @Override
          public void startResumableWrite(
              StartResumableWriteRequest request,
              StreamObserver<StartResumableWriteResponse> responseObserver) {
            responseObserver.onError(
                Status.PERMISSION_DENIED.withDescription("start failed").asRuntimeException());
          }
        };

    try (FakeServer server = FakeServer.of(service);
        GrpcStorageImpl storage = newGrpcStorage(server)) {
      assertThrows(StorageException.class, () -> storage.writer(GRPC_BLOB_INFO));
      assertGrpcOperationCount("WriteObject", STATUS_PERMISSION_DENIED, 1L);
      assertGrpcOperationCount("WriteObject", STATUS_OK, 0L);
      assertGrpcAttemptCount("WriteObject", 1L);
    }
  }

  @Test
  public void grpc_createBucketAcl_recordsOperationMetrics() throws Exception {
    assertAclOperation(
        "CreateBucketACL",
        2L,
        s -> assertThat(s.createAcl(GRPC_BUCKET_NAME, ACL_READER)).isNotNull());
  }

  @Test
  public void grpc_updateBucketAcl_recordsOperationMetrics() throws Exception {
    assertAclOperation(
        "UpdateBucketACL",
        2L,
        s -> assertThat(s.updateAcl(GRPC_BUCKET_NAME, ACL_READER)).isNotNull());
  }

  @Test
  public void grpc_createDefaultObjectAcl_recordsOperationMetrics() throws Exception {
    assertAclOperation(
        "CreateDefaultObjectACL",
        2L,
        s -> assertThat(s.createDefaultAcl(GRPC_BUCKET_NAME, ACL_READER)).isNotNull());
  }

  @Test
  public void grpc_updateDefaultObjectAcl_recordsOperationMetrics() throws Exception {
    assertAclOperation(
        "UpdateDefaultObjectACL",
        2L,
        s -> assertThat(s.updateDefaultAcl(GRPC_BUCKET_NAME, ACL_READER)).isNotNull());
  }

  @Test
  public void grpc_createObjectAcl_recordsOperationMetrics() throws Exception {
    assertAclOperation(
        "CreateObjectACL", 2L, s -> assertThat(s.createAcl(GRPC_BLOB_ID, ACL_READER)).isNotNull());
  }

  @Test
  public void grpc_updateObjectAcl_recordsOperationMetrics() throws Exception {
    assertAclOperation(
        "UpdateObjectACL", 2L, s -> assertThat(s.updateAcl(GRPC_BLOB_ID, ACL_READER)).isNotNull());
  }

  @Test
  public void grpc_getBucketAcl_recordsOperationMetrics() throws Exception {
    assertAclOperation(
        "GetBucketACL", 1L, s -> assertThat(s.getAcl(GRPC_BUCKET_NAME, ACL_ENTITY)).isNotNull());
  }

  @Test
  public void grpc_listBucketAcls_recordsOperationMetrics() throws Exception {
    assertAclOperation(
        "ListBucketACLs", 1L, s -> assertThat(s.listAcls(GRPC_BUCKET_NAME)).hasSize(1));
  }

  @Test
  public void grpc_getDefaultObjectAcl_recordsOperationMetrics() throws Exception {
    assertAclOperation(
        "GetDefaultObjectACL",
        1L,
        s -> assertThat(s.getDefaultAcl(GRPC_BUCKET_NAME, ACL_ENTITY)).isNotNull());
  }

  @Test
  public void grpc_listDefaultObjectAcls_recordsOperationMetrics() throws Exception {
    assertAclOperation(
        "ListDefaultObjectACLs",
        1L,
        s -> assertThat(s.listDefaultAcls(GRPC_BUCKET_NAME)).hasSize(1));
  }

  @Test
  public void grpc_getObjectAcl_recordsOperationMetrics() throws Exception {
    assertAclOperation(
        "GetObjectACL", 1L, s -> assertThat(s.getAcl(GRPC_BLOB_ID, ACL_ENTITY)).isNotNull());
  }

  @Test
  public void grpc_listObjectAcls_recordsOperationMetrics() throws Exception {
    assertAclOperation("ListObjectACLs", 1L, s -> assertThat(s.listAcls(GRPC_BLOB_ID)).hasSize(1));
  }

  @Test
  public void grpc_deleteBucketAcl_recordsOperationMetrics() throws Exception {
    assertAclOperation(
        "DeleteBucketACL", 2L, s -> assertThat(s.deleteAcl(GRPC_BUCKET_NAME, ACL_ENTITY)).isTrue());
  }

  @Test
  public void grpc_deleteDefaultObjectAcl_recordsOperationMetrics() throws Exception {
    assertAclOperation(
        "DeleteDefaultObjectACL",
        2L,
        s -> assertThat(s.deleteDefaultAcl(GRPC_BUCKET_NAME, ACL_ENTITY)).isTrue());
  }

  @Test
  public void grpc_deleteObjectAcl_recordsOperationMetrics() throws Exception {
    assertAclOperation(
        "DeleteObjectACL", 2L, s -> assertThat(s.deleteAcl(GRPC_BLOB_ID, ACL_ENTITY)).isTrue());
  }

  @Test
  public void grpc_getBucket_recordsOperationMetrics() throws Exception {
    StorageImplBase service =
        getBucketService(obs -> respondUnary(obs, grpcBucketProto(GRPC_BUCKET_NAME)));
    assertGrpcOperationAndAttempt(
        service, "GetBucket", 1L, s -> assertThat(s.get(GRPC_BUCKET_NAME)).isNotNull());
  }

  @Test
  public void grpc_updateBucket_recordsOperationMetrics() throws Exception {
    StorageImplBase service =
        new StorageImplBase() {
          @Override
          public void updateBucket(
              UpdateBucketRequest request,
              StreamObserver<com.google.storage.v2.Bucket> responseObserver) {
            respondUnary(responseObserver, request.getBucket());
          }
        };
    assertGrpcOperationAndAttempt(
        service,
        "UpdateBucket",
        1L,
        s ->
            assertThat(
                    s.update(BucketInfo.newBuilder(GRPC_BUCKET_NAME).setLocation("US").build())
                        .getLocation())
                .isEqualTo("US"));
  }

  @Test
  public void grpc_composeObject_recordsOperationMetrics() throws Exception {
    assertSingleStepOp(
        "ComposeObject",
        s ->
            assertThat(
                    s.compose(
                        ComposeRequest.of(
                            GRPC_BUCKET_NAME, ImmutableList.of("s1", "s2"), GRPC_BLOB_NAME)))
                .isNotNull());
  }

  @Test
  public void grpc_lockRetentionPolicy_recordsOperationMetrics() throws Exception {
    assertSingleStepOp(
        "LockBucketRetentionPolicy",
        s ->
            assertThat(
                    s.lockRetentionPolicy(
                        BucketInfo.newBuilder(GRPC_BUCKET_NAME).setMetageneration(1L).build()))
                .isNotNull());
  }

  @Test
  public void grpc_getIamPolicy_recordsOperationMetrics() throws Exception {
    assertSingleStepOp(
        "GetIamPolicy", s -> assertThat(s.getIamPolicy(GRPC_BUCKET_NAME)).isNotNull());
  }

  @Test
  public void grpc_setIamPolicy_recordsOperationMetrics() throws Exception {
    assertSingleStepOp(
        "SetIamPolicy",
        s -> assertThat(s.setIamPolicy(GRPC_BUCKET_NAME, Policy.newBuilder().build())).isNotNull());
  }

  @Test
  public void grpc_testIamPermissions_recordsOperationMetrics() throws Exception {
    assertSingleStepOp(
        "TestIamPermissions",
        s ->
            assertThat(
                    s.testIamPermissions(GRPC_BUCKET_NAME, ImmutableList.of("storage.objects.get")))
                .containsExactly(true));
  }

  @Test
  public void grpc_updateAcl_onNon404Failure_recordsOperationError() throws Exception {
    StorageImplBase service =
        getBucketService(
            obs ->
                obs.onError(
                    Status.PERMISSION_DENIED.withDescription("forbidden").asRuntimeException()));

    try (FakeServer server = FakeServer.of(service);
        GrpcStorageImpl storage = newGrpcStorage(server)) {
      assertThrows(StorageException.class, () -> storage.updateAcl(GRPC_BUCKET_NAME, ACL_READER));
      assertGrpcOperationCount("UpdateBucketACL", STATUS_PERMISSION_DENIED, 1L);
      assertGrpcOperationCount("UpdateBucketACL", STATUS_OK, 0L);
    }
  }

  @Test
  public void grpc_readAllBytes_metricsDisabled_returnsBytes() throws Exception {
    try (FakeServer server = FakeServer.of(readObjectService("hello"));
        GrpcStorageImpl storage = newGrpcStorage(server, false, null)) {
      byte[] bytes = storage.readAllBytes(GRPC_BLOB_ID);
      assertThat(new String(bytes, StandardCharsets.UTF_8)).isEqualTo("hello");
      assertThat(grpcMetricReader.collectAllMetrics()).isEmpty();
    }
  }

  @Test
  public void grpc_createInputStream_metricsDisabled_doesNotCoalesceRuntimeException()
      throws Exception {
    ClientInterceptor failingInterceptor =
        failingInterceptor(
            "/WriteObject",
            () -> {
              throw new IllegalArgumentException("simulated illegal arg");
            });

    try (FakeServer server = FakeServer.of(uploadService());
        GrpcStorageImpl storage = newGrpcStorage(server, false, failingInterceptor)) {
      assertThrows(
          IllegalArgumentException.class,
          () ->
              storage.create(
                  GRPC_BLOB_INFO,
                  new ByteArrayInputStream("hello".getBytes(StandardCharsets.UTF_8))));
      assertThat(grpcMetricReader.collectAllMetrics()).isEmpty();
    }
  }

  @Test
  public void grpc_createInputStream_metricsEnabled_recordsNonCoalescedRuntimeException()
      throws Exception {
    ClientInterceptor failingInterceptor =
        failingInterceptor(
            "/WriteObject",
            () -> {
              throw new IllegalArgumentException("simulated illegal arg");
            });

    try (FakeServer server = FakeServer.of(uploadService());
        GrpcStorageImpl storage = newGrpcStorage(server, true, failingInterceptor)) {
      assertThrows(
          IllegalArgumentException.class,
          () ->
              storage.create(
                  GRPC_BLOB_INFO,
                  new ByteArrayInputStream("hello".getBytes(StandardCharsets.UTF_8))));
      Collection<MetricData> metrics = grpcMetricReader.collectAllMetrics();
      assertMetricErrorType(
          metrics, METRIC_GCP_STORAGE_CLIENT_OPERATIONS, "WriteObject", STATUS_UNKNOWN, 1L);
      assertMetricErrorType(
          metrics, METRIC_GCP_STORAGE_CLIENT_ATTEMPTS, "WriteObject", STATUS_UNKNOWN, 1L);
      assertMetricErrorType(
          metrics, METRIC_GCP_STORAGE_CLIENT_ERRORS, "WriteObject", STATUS_UNKNOWN, 1L);
    }
  }

  @Test
  public void grpc_deleteBucket_metricsEnabled_onNotFound_returnsFalseAndDoesNotRetry()
      throws Exception {
    AtomicInteger calls = new AtomicInteger(0);
    try (FakeServer server = FakeServer.of(deleteBucketNotFoundService(calls));
        GrpcStorageImpl storage =
            newGrpcStorage(server, true, null, StorageImplMetricsTest::withAlwaysRetry)) {
      assertThat(storage.delete(GRPC_BUCKET_NAME)).isFalse();
      assertThat(calls.get()).isEqualTo(1);
      assertGrpcUnaryNotFoundRecorded("DeleteBucket");
    }
  }

  @Test
  public void grpc_deleteBucket_metricsDisabled_onNotFound_returnsFalseAndDoesNotRetry()
      throws Exception {
    AtomicInteger calls = new AtomicInteger(0);
    try (FakeServer server = FakeServer.of(deleteBucketNotFoundService(calls));
        GrpcStorageImpl storage =
            newGrpcStorage(server, false, null, StorageImplMetricsTest::withAlwaysRetry)) {
      assertThat(storage.delete(GRPC_BUCKET_NAME)).isFalse();
      assertThat(calls.get()).isEqualTo(1);
      assertThat(grpcMetricReader.collectAllMetrics()).isEmpty();
    }
  }

  @Test
  public void grpc_getBucket_metricsEnabled_onNotFound_returnsNullAndDoesNotRetry()
      throws Exception {
    AtomicInteger calls = new AtomicInteger(0);
    try (FakeServer server = FakeServer.of(getBucketNotFoundService(calls));
        GrpcStorageImpl storage =
            newGrpcStorage(server, true, null, StorageImplMetricsTest::withAlwaysRetry)) {
      assertThat(storage.get(GRPC_BUCKET_NAME)).isNull();
      assertThat(calls.get()).isEqualTo(1);
      assertGrpcUnaryNotFoundRecorded("GetBucket");
    }
  }

  @Test
  public void grpc_getBucket_metricsDisabled_onNotFound_returnsNullAndDoesNotRetry()
      throws Exception {
    AtomicInteger calls = new AtomicInteger(0);
    try (FakeServer server = FakeServer.of(getBucketNotFoundService(calls));
        GrpcStorageImpl storage =
            newGrpcStorage(server, false, null, StorageImplMetricsTest::withAlwaysRetry)) {
      assertThat(storage.get(GRPC_BUCKET_NAME)).isNull();
      assertThat(calls.get()).isEqualTo(1);
      assertThat(grpcMetricReader.collectAllMetrics()).isEmpty();
    }
  }

  @Test
  public void grpc_deleteBucket_onTransientUnavailable_retriesAndSucceeds() throws Exception {
    AtomicInteger calls = new AtomicInteger(0);
    StorageImplBase service =
        new StorageImplBase() {
          @Override
          public void deleteBucket(
              DeleteBucketRequest request, StreamObserver<Empty> responseObserver) {
            if (calls.getAndIncrement() == 0) {
              responseObserver.onError(
                  Status.UNAVAILABLE.withDescription("transient").asRuntimeException());
            } else {
              respondUnary(responseObserver, Empty.getDefaultInstance());
            }
          }
        };

    try (FakeServer server = FakeServer.of(service);
        GrpcStorageImpl storage =
            newGrpcStorage(
                server,
                true,
                null,
                b -> b.setRetrySettings(RetrySettings.newBuilder().setMaxAttempts(3).build()))) {
      assertThat(storage.delete(GRPC_BUCKET_NAME)).isTrue();
      assertThat(calls.get()).isEqualTo(2);
      assertGrpcOperationCount("DeleteBucket", STATUS_OK, 1L);
      assertGrpcAttemptCount("DeleteBucket", 2L);
    }
  }

  @Test
  public void grpc_getAndDeleteBucket404_metricsDisabled_doesNotRecordExceptionOnTracingSpan()
      throws Exception {
    InMemorySpanExporter spanExporter = InMemorySpanExporter.create();
    try (SdkTracerProvider tracerProvider =
        SdkTracerProvider.builder()
            .addSpanProcessor(SimpleSpanProcessor.create(spanExporter))
            .build()) {
      OpenTelemetrySdk otel = OpenTelemetrySdk.builder().setTracerProvider(tracerProvider).build();
      StorageImplBase service =
          new StorageImplBase() {
            @Override
            public void getBucket(
                GetBucketRequest request,
                StreamObserver<com.google.storage.v2.Bucket> responseObserver) {
              respondNotFound(responseObserver);
            }

            @Override
            public void deleteBucket(
                DeleteBucketRequest request, StreamObserver<Empty> responseObserver) {
              respondNotFound(responseObserver);
            }
          };

      try (FakeServer server = FakeServer.of(service);
          Storage storage =
              server.getGrpcStorageOptions().toBuilder()
                  .setEnableOtelMetrics(false)
                  .setEnableGrpcClientMetrics(false)
                  .setOpenTelemetry(otel)
                  .build()
                  .getService()) {
        assertThat(storage.get(GRPC_BUCKET_NAME)).isNull();
        assertThat(storage.delete(GRPC_BUCKET_NAME)).isFalse();
      }

      List<SpanData> spans = spanExporter.getFinishedSpanItems();
      assertThat(spans).isNotEmpty();
      for (SpanData span : spans) {
        assertThat(span.getEvents()).isEmpty();
      }
    }
  }

  @Test
  public void grpc_createEmptyBlob_recordsZeroRequestBodySize() throws Exception {
    try (FakeServer server = FakeServer.of(uploadService());
        GrpcStorageImpl storage = newGrpcStorage(server)) {
      storage.create(GRPC_BLOB_INFO);

      assertGrpcRequestBodySize(0L);
    }
  }

  @Test
  public void grpc_createFromInputStream_whenStreamThrowsMidCopy_recordsPartialRequestBodySize()
      throws Exception {
    // Cross both ByteStreams.copy's 8 KiB buffer and gRPC resumable 256 KiB chunk alignment.
    int bytesBeforeFailure = 256 * 1024 + 17;

    try (FakeServer server = FakeServer.of(uploadService());
        GrpcStorageImpl storage = newGrpcStorage(server)) {
      assertThrows(
          StorageException.class,
          () ->
              storage.createFrom(
                  GRPC_BLOB_INFO, failingInputStreamAfter(bytesBeforeFailure), 256 * 1024));

      assertGrpcRequestBodySize(bytesBeforeFailure);
      assertGrpcOperationCount("WriteObject", STATUS_OK, 0L);
      assertGrpcOperationCount("WriteObject", STATUS_CONNECTION_ERROR, 1L);
    }
  }

  @Test
  public void grpc_createInputStream_whenMetricsDisabled_doesNotEmitMetrics() throws Exception {
    assertGrpcWriteMetricsDisabled(
        disabledStorage ->
            disabledStorage.create(GRPC_BLOB_INFO, new ByteArrayInputStream(new byte[64])));
  }

  @Test
  public void grpc_createFromInputStream_whenMetricsDisabled_doesNotEmitMetrics() throws Exception {
    assertGrpcWriteMetricsDisabled(
        disabledStorage ->
            disabledStorage.createFrom(GRPC_BLOB_INFO, new ByteArrayInputStream(new byte[64])));
  }

  @Test
  public void grpc_readAllBytes_recordsResponseBodySize() throws Exception {
    // Payload (20 KiB) exceeds ByteStreams.copy's 8 KiB buffer across multiple chunks.
    int chunk1Len = 16 * 1024;
    int chunk2Len = 4 * 1024;
    byte[] payload = new byte[chunk1Len + chunk2Len];
    for (int i = 0; i < payload.length; i++) {
      payload[i] = (byte) (i & 0x7f);
    }
    ChecksummedTestContent chunk1 = ChecksummedTestContent.of(payload, 0, chunk1Len);
    ChecksummedTestContent chunk2 = ChecksummedTestContent.of(payload, chunk1Len, chunk2Len);

    withFakeGrpcReadStorage(
        payload,
        chunk1,
        chunk2,
        true,
        /* extraInterceptor= */ null,
        storage -> {
          byte[] actual = storage.readAllBytes(GRPC_BLOB_ID);
          assertThat(actual).isEqualTo(payload);

          assertGrpcResponseBodySize(payload.length, STATUS_OK);
        });
  }

  @Test
  public void grpc_readAllBytes_recordsZeroResponseBodySize_whenMidStreamErrorOccurs()
      throws Exception {
    // chunk1 (16 KiB) exceeds ByteStreams.copy's 8 KiB buffer so partial bytes are flushed before
    // the stream fails; readAllBytes still records 0 B because nothing was returned to caller.
    int chunk1Len = 16 * 1024;
    byte[] partialBytes = new byte[chunk1Len];
    ChecksummedTestContent chunk1 = ChecksummedTestContent.of(partialBytes);

    withFakeGrpcReadStorage(
        partialBytes,
        chunk1,
        null,
        true,
        /* extraInterceptor= */ null,
        storage -> {
          assertThrows(
              StorageException.class,
              () -> storage.readAllBytes(BlobId.of(GRPC_BUCKET_NAME, "fail")));

          assertGrpcResponseBodySize(0L, STATUS_PERMISSION_DENIED);
        });
  }

  @Test
  public void grpc_readAllBytes_midStreamRetry_recordsFailedAndOkAttempts() throws Exception {
    // The first chunk exceeds ByteStreams.copy's 8 KiB buffer, so the stream fails mid-read.
    byte[] payload = new byte[17 * 1024];
    int firstLen = 16 * 1024;
    StorageImplBase service =
        new StorageImplBase() {
          @Override
          public void readObject(
              ReadObjectRequest request, StreamObserver<ReadObjectResponse> responseObserver) {
            int offset = (int) request.getReadOffset();
            int length = offset == 0 ? firstLen : payload.length - offset;
            responseObserver.onNext(
                ReadObjectResponse.newBuilder()
                    .setMetadata(
                        grpcObjectProto(GRPC_BLOB_NAME).toBuilder().setSize(payload.length))
                    .setChecksummedData(
                        ChecksummedTestContent.of(payload, offset, length).asChecksummedData())
                    .build());
            if (offset == 0) {
              responseObserver.onError(Status.UNAVAILABLE.asRuntimeException());
            } else {
              responseObserver.onCompleted();
            }
          }
        };
    try (FakeServer server = FakeServer.of(service);
        GrpcStorageImpl storage =
            newGrpcStorage(server, true, null, StorageImplMetricsTest::withAlwaysRetry)) {
      assertThat(storage.readAllBytes(GRPC_BLOB_ID)).isEqualTo(payload);
    }

    assertMidStreamRetryAttempts(
        StorageClientMetrics.KEY_RPC_RESPONSE_STATUS_CODE, STATUS_UNAVAILABLE, "UNAVAILABLE", "OK");
    // rpc.client.call.duration agrees with attempts: one failed and one OK stream.
    assertThat(
            grpcMetricReader.collectAllMetrics().stream()
                .filter(
                    m -> m.getName().equals(StorageClientMetrics.METRIC_RPC_CLIENT_CALL_DURATION))
                .flatMap(m -> m.getHistogramData().getPoints().stream())
                .collect(
                    toImmutableMap(p -> p.getAttributes().get(KEY_ERROR_TYPE), p -> p.getCount())))
        .containsExactly(STATUS_UNAVAILABLE, 1L, STATUS_OK, 1L);
  }

  @Test
  public void grpc_downloadTo_recordsResponseBodySize() throws Exception {
    byte[] payload = "0123456789abcdefghij0123456789".getBytes(StandardCharsets.UTF_8);
    withFakeGrpcReadStorage(
        payload,
        true,
        storage -> {
          ByteArrayOutputStream baos = new ByteArrayOutputStream();
          storage.downloadTo(GRPC_BLOB_ID, baos);
          assertThat(baos.toByteArray()).isEqualTo(payload);

          assertGrpcResponseBodySize(payload.length, STATUS_OK);
        });
  }

  @Test
  public void grpc_downloadTo_recordsPartialResponseBodySize_whenMidStreamErrorOccurs()
      throws Exception {
    byte[] partialChunkBytes = new byte[16 * 1024];
    ChecksummedTestContent partialChunk = ChecksummedTestContent.of(partialChunkBytes);

    withFakeGrpcReadStorage(
        partialChunkBytes,
        partialChunk,
        null,
        true,
        /* extraInterceptor= */ null,
        storage -> {
          ByteArrayOutputStream partialOut = new ByteArrayOutputStream();
          assertThrows(
              StorageException.class,
              () -> storage.downloadTo(BlobId.of(GRPC_BUCKET_NAME, "fail"), partialOut));
          assertThat(partialOut.size()).isEqualTo(partialChunkBytes.length);

          assertGrpcResponseBodySize(partialChunkBytes.length, STATUS_PERMISSION_DENIED);
        });
  }

  @Test
  public void grpc_downloadTo_whenMetricsDisabled_doesNotEmitMetrics() throws Exception {
    byte[] payload = "0123456789abcdefghij0123456789".getBytes(StandardCharsets.UTF_8);
    withFakeGrpcReadStorage(
        payload,
        false,
        storage -> {
          ByteArrayOutputStream baos = new ByteArrayOutputStream();
          storage.downloadTo(GRPC_BLOB_ID, baos);
          assertThat(baos.toByteArray()).isEqualTo(payload);

          assertThat(grpcMetricReader.collectAllMetrics()).isEmpty();
        });
  }

  @Test
  public void grpc_blobReadSession_recordsResponseBodySize() throws Exception {
    byte[] payload = "0123456789abcdefghij0123456789".getBytes(StandardCharsets.UTF_8);
    withFakeGrpcReadStorage(
        payload,
        true,
        storage -> {
          try (BlobReadSession session =
              storage.blobReadSession(GRPC_BLOB_ID).get(5, TimeUnit.SECONDS)) {
            byte[] sessionBytes =
                session.readAs(ReadProjectionConfigs.asFutureBytes()).get(5, TimeUnit.SECONDS);
            assertThat(sessionBytes).isEqualTo(payload);
          }

          assertGrpcResponseBodySize(payload.length, STATUS_OK);
        });
  }

  @Test
  public void grpc_blobReadSession_whenMetricsDisabled_doesNotEmitMetrics() throws Exception {
    byte[] payload = "0123456789abcdefghij0123456789".getBytes(StandardCharsets.UTF_8);
    CapturingMetricsContextInterceptor interceptor =
        new CapturingMetricsContextInterceptor("/BidiReadObject");
    withFakeGrpcReadStorage(
        payload,
        ChecksummedTestContent.of(payload),
        null,
        false,
        interceptor,
        storage -> {
          try (BlobReadSession session =
              storage.blobReadSession(GRPC_BLOB_ID).get(5, TimeUnit.SECONDS)) {
            byte[] sessionBytes =
                session.readAs(ReadProjectionConfigs.asFutureBytes()).get(5, TimeUnit.SECONDS);
            assertThat(sessionBytes).isEqualTo(payload);
          }

          assertThat(interceptor.getInterceptedCallCount()).isEqualTo(1);
          assertThat(interceptor.getCapturedContext()).isNull();
          assertThat(grpcMetricReader.collectAllMetrics()).isEmpty();
        });
  }

  private static void assertStreamingMidStreamStallDuration(Consumer<Storage> operation) {
    AtomicLong nanos = new AtomicLong(1_000_000_000L);
    withDebugHttpStorage(
        () -> {
          AtomicBoolean firstChunkServed = new AtomicBoolean(false);
          InputStream body =
              new InputStream() {
                @Override
                public int read() throws IOException {
                  byte[] single = new byte[1];
                  int n = read(single, 0, 1);
                  return n == -1 ? -1 : (single[0] & 0xFF);
                }

                @Override
                public int read(byte[] b, int off, int len) throws IOException {
                  if (firstChunkServed.compareAndSet(false, true)) {
                    // Simulate 5.0s of streaming data before the mid-stream stall.
                    nanos.addAndGet(5_000_000_000L);
                    byte[] chunk = "hello".getBytes(StandardCharsets.UTF_8);
                    int copy = Math.min(len, chunk.length);
                    System.arraycopy(chunk, 0, b, off, copy);
                    return copy;
                  }
                  // Simulate a 0.6s stall after the last byte was written.
                  nanos.addAndGet(600_000_000L);
                  throw new SocketTimeoutException("mid-stream socket timeout");
                }
              };
          return new MockLowLevelHttpResponse()
              .setStatusCode(200)
              .setContent(body)
              .addHeader("Content-Type", "application/octet-stream");
        },
        nanos,
        (storage, metricReader) -> {
          StorageException thrown =
              assertThrows(StorageException.class, () -> operation.accept(storage));
          assertThat(thrown.getCause()).isInstanceOf(SocketTimeoutException.class);

          StorageMetricsContextTest.assertStallDuration(metricReader.collectAllMetrics(), 1L, 0.6);
        });
  }

  private static void withDebugHttpStorage(
      Supplier<LowLevelHttpResponse> responseSupplier,
      AtomicLong nanos,
      BiConsumer<Storage, InMemoryMetricReader> test) {
    MockHttpTransport transport =
        new MockHttpTransport() {
          @Override
          public LowLevelHttpRequest buildRequest(String method, String url) {
            return new MockLowLevelHttpRequest() {
              @Override
              public LowLevelHttpResponse execute() {
                return responseSupplier.get();
              }
            };
          }
        };

    InMemoryMetricReader metricReader = InMemoryMetricReader.create();
    try (SdkMeterProvider meterProvider =
        SdkMeterProvider.builder().registerMetricReader(metricReader).build()) {
      Storage storage =
          StorageOptions.http()
              .setProjectId("test-project")
              .setCredentials(NoCredentials.getInstance())
              .setClock(StorageMetricsContextTest.fakeClock(nanos))
              .setRetrySettings(ServiceOptions.getNoRetrySettings())
              .setTransportOptions(
                  HttpTransportOptions.newBuilder()
                      .setHttpTransportFactory(() -> transport)
                      .build())
              .setEnableOtelMetrics(true)
              .setEnableOtelDebugMetrics(true)
              .setMeterProvider(meterProvider)
              .build()
              .getService();
      test.accept(storage, metricReader);
    }
  }

  static void assertMetricErrorType(
      Collection<MetricData> metrics,
      String metricName,
      String operationName,
      String expectedErrorType,
      long expectedCount) {
    long actual = 0L;
    for (MetricData md : metrics) {
      if (md.getName().equals(metricName) || md.getName().equals(metricName.replace(".", "/"))) {
        actual +=
            md.getLongSumData().getPoints().stream()
                .filter(
                    p ->
                        operationName.equals(p.getAttributes().get(KEY_GCP_STORAGE_OPERATION))
                            && expectedErrorType.equals(p.getAttributes().get(KEY_ERROR_TYPE)))
                .mapToLong(LongPointData::getValue)
                .sum();
      }
    }
    assertWithMessage(
            "%s (operation=%s, error.type=%s)", metricName, operationName, expectedErrorType)
        .that(actual)
        .isEqualTo(expectedCount);
  }

  private static long getCounterValueWithAttr(
      Collection<MetricData> metrics,
      String metricName,
      AttributeKey<String> key,
      String expectedValue) {
    long total = 0L;
    for (MetricData md : metrics) {
      if (md.getName().equals(metricName) || md.getName().equals(metricName.replace(".", "/"))) {
        total +=
            md.getLongSumData().getPoints().stream()
                .filter(p -> expectedValue.equals(p.getAttributes().get(key)))
                .mapToLong(LongPointData::getValue)
                .sum();
      }
    }
    return total;
  }

  // --- gRPC FakeServer test helpers ---

  @FunctionalInterface
  private interface ThrowingStorageAction {
    void run(GrpcStorageImpl storage) throws Exception;
  }

  private static String encodeEntity(Acl.Entity entity) {
    return Conversions.grpc().entity().encode(entity);
  }

  private GrpcStorageImpl newGrpcStorage(FakeServer server) {
    return newGrpcStorage(server, true, null);
  }

  private GrpcStorageImpl newGrpcStorage(
      FakeServer server, boolean enableOtelMetrics, @Nullable ClientInterceptor extraInterceptor) {
    return newGrpcStorage(server, enableOtelMetrics, extraInterceptor, UnaryOperator.identity());
  }

  private GrpcStorageImpl newGrpcStorage(
      FakeServer server,
      boolean enableOtelMetrics,
      @Nullable ClientInterceptor extraInterceptor,
      UnaryOperator<GrpcStorageOptions.Builder> customizer) {
    GrpcStorageOptions.Builder builder =
        server.getGrpcStorageOptions().toBuilder()
            .setMeterProvider(grpcMeterProvider)
            .setEnableOtelMetrics(enableOtelMetrics)
            .setEnableGrpcClientMetrics(false);
    if (extraInterceptor != null) {
      builder.setGrpcInterceptorProvider(() -> ImmutableList.of(extraInterceptor));
    }
    return (GrpcStorageImpl) customizer.apply(builder).build().getService();
  }

  private static GrpcStorageOptions.Builder withAlwaysRetry(GrpcStorageOptions.Builder builder) {
    StorageRetryStrategy alwaysRetryStrategy =
        new StorageRetryStrategy() {
          @Override
          public ResultRetryAlgorithm<?> getIdempotentHandler() {
            return Retrying.alwaysRetry();
          }

          @Override
          public ResultRetryAlgorithm<?> getNonidempotentHandler() {
            return Retrying.alwaysRetry();
          }
        };
    return builder
        .setStorageRetryStrategy(alwaysRetryStrategy)
        .setRetrySettings(RetrySettings.newBuilder().setMaxAttempts(3).build());
  }

  private static <T> void respondUnary(StreamObserver<T> responseObserver, T response) {
    responseObserver.onNext(response);
    responseObserver.onCompleted();
  }

  private static void respondNotFound(StreamObserver<?> responseObserver) {
    responseObserver.onError(Status.NOT_FOUND.withDescription("Not Found").asRuntimeException());
  }

  private static ClientInterceptor failingInterceptor(String methodSuffix, Runnable failure) {
    return new ClientInterceptor() {
      @Override
      public <ReqT, RespT> ClientCall<ReqT, RespT> interceptCall(
          MethodDescriptor<ReqT, RespT> method, CallOptions callOptions, Channel next) {
        if (method.getFullMethodName().endsWith(methodSuffix)) {
          failure.run();
        }
        return next.newCall(method, callOptions);
      }
    };
  }

  private static com.google.storage.v2.Bucket grpcBucketProto(String name) {
    return com.google.storage.v2.Bucket.newBuilder().setName("projects/_/buckets/" + name).build();
  }

  private static Object grpcObjectProto(String name) {
    return Object.newBuilder().setBucket(GRPC_BUCKET_RESOURCE).setName(name).build();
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

  private static StorageImplBase readObjectService(String content) {
    return new StorageImplBase() {
      @Override
      public void readObject(
          ReadObjectRequest request, StreamObserver<ReadObjectResponse> responseObserver) {
        responseObserver.onNext(
            ReadObjectResponse.newBuilder()
                .setChecksummedData(
                    ChecksummedData.newBuilder()
                        .setContent(ByteString.copyFromUtf8(content))
                        .build())
                .setMetadata(grpcObjectProto(GRPC_BLOB_NAME))
                .build());
        responseObserver.onCompleted();
      }
    };
  }

  private static StorageImplBase listObjectsService() {
    return new StorageImplBase() {
      @Override
      public void listObjects(
          ListObjectsRequest request, StreamObserver<ListObjectsResponse> responseObserver) {
        if (request.getPageToken().isEmpty()) {
          respondUnary(
              responseObserver,
              ListObjectsResponse.newBuilder()
                  .addObjects(grpcObjectProto("o1"))
                  .setNextPageToken("obj-token-2")
                  .build());
        } else {
          respondUnary(
              responseObserver,
              ListObjectsResponse.newBuilder().addObjects(grpcObjectProto("o2")).build());
        }
      }
    };
  }

  private static StorageImplBase listBucketsService() {
    return listBucketsService(null);
  }

  private static StorageImplBase listBucketsService(
      @Nullable List<ListBucketsRequest> capturedRequests) {
    return new StorageImplBase() {
      @Override
      public void listBuckets(
          ListBucketsRequest request, StreamObserver<ListBucketsResponse> responseObserver) {
        if (capturedRequests != null) {
          capturedRequests.add(request);
        }
        if (request.getPageToken().isEmpty()) {
          respondUnary(
              responseObserver,
              ListBucketsResponse.newBuilder()
                  .addBuckets(grpcBucketProto("b1"))
                  .setNextPageToken("token-2")
                  .build());
        } else {
          respondUnary(
              responseObserver,
              ListBucketsResponse.newBuilder().addBuckets(grpcBucketProto("b2")).build());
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
              resp.setResource(
                  grpcObjectProto(GRPC_BLOB_NAME).toBuilder().setSize(endOffset).build());
            } else {
              resp.setPersistedSize(endOffset);
            }
            respondUnary(responseObserver, resp.build());
          }
        };
      }
    };
  }

  private void assertGrpcReadNotFoundRecorded(Consumer<GrpcStorageImpl> readCall) throws Exception {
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
        GrpcStorageImpl storage = newGrpcStorage(server)) {
      StorageException thrown =
          assertThrows(StorageException.class, () -> readCall.accept(storage));
      assertThat(thrown.getCode()).isEqualTo(404);
      assertGrpcOperationNotFoundRecorded("ReadObject");
      assertGrpcOperationCount("ReadObject", STATUS_CONNECTION_ERROR, 0L);
    }
  }

  private static StorageImplBase aclService() {
    String entity = encodeEntity(ACL_ENTITY);
    com.google.storage.v2.BucketAccessControl bucketAcl =
        com.google.storage.v2.BucketAccessControl.newBuilder()
            .setEntity(entity)
            .setRole("READER")
            .build();
    com.google.storage.v2.ObjectAccessControl objectAcl =
        com.google.storage.v2.ObjectAccessControl.newBuilder()
            .setEntity(entity)
            .setRole("READER")
            .build();
    com.google.storage.v2.Bucket bucketWithAcls =
        grpcBucketProto(GRPC_BUCKET_NAME).toBuilder()
            .addAcl(bucketAcl)
            .addDefaultObjectAcl(objectAcl)
            .build();
    Object objectWithAcls = grpcObjectProto(GRPC_BLOB_NAME).toBuilder().addAcl(objectAcl).build();
    return new StorageImplBase() {
      @Override
      public void getBucket(
          GetBucketRequest request, StreamObserver<com.google.storage.v2.Bucket> responseObserver) {
        respondUnary(responseObserver, bucketWithAcls);
      }

      @Override
      public void updateBucket(
          UpdateBucketRequest request,
          StreamObserver<com.google.storage.v2.Bucket> responseObserver) {
        respondUnary(responseObserver, request.getBucket());
      }

      @Override
      public void getObject(GetObjectRequest request, StreamObserver<Object> responseObserver) {
        respondUnary(responseObserver, objectWithAcls);
      }

      @Override
      public void updateObject(
          UpdateObjectRequest request, StreamObserver<Object> responseObserver) {
        respondUnary(responseObserver, request.getObject());
      }
    };
  }

  private static StorageImplBase singleStepOpsService() {
    com.google.iam.v1.Policy iamPolicy = com.google.iam.v1.Policy.getDefaultInstance();
    return new StorageImplBase() {
      @Override
      public void composeObject(
          ComposeObjectRequest request, StreamObserver<Object> responseObserver) {
        respondUnary(responseObserver, grpcObjectProto(GRPC_BLOB_NAME));
      }

      @Override
      public void lockBucketRetentionPolicy(
          LockBucketRetentionPolicyRequest request,
          StreamObserver<com.google.storage.v2.Bucket> responseObserver) {
        respondUnary(responseObserver, grpcBucketProto(GRPC_BUCKET_NAME));
      }

      @Override
      public void getIamPolicy(
          GetIamPolicyRequest request, StreamObserver<com.google.iam.v1.Policy> responseObserver) {
        respondUnary(responseObserver, iamPolicy);
      }

      @Override
      public void setIamPolicy(
          SetIamPolicyRequest request, StreamObserver<com.google.iam.v1.Policy> responseObserver) {
        respondUnary(responseObserver, iamPolicy);
      }

      @Override
      public void testIamPermissions(
          TestIamPermissionsRequest request,
          StreamObserver<TestIamPermissionsResponse> responseObserver) {
        respondUnary(
            responseObserver,
            TestIamPermissionsResponse.newBuilder().addPermissions("storage.objects.get").build());
      }
    };
  }

  private void assertAclOperation(
      String operation, long expectedAttempts, ThrowingStorageAction action) throws Exception {
    assertGrpcOperationAndAttempt(aclService(), operation, expectedAttempts, action);
  }

  private void assertSingleStepOp(String operation, ThrowingStorageAction action) throws Exception {
    assertGrpcOperationAndAttempt(singleStepOpsService(), operation, 1L, action);
  }

  private void assertWriteObjectEntryPoint(ThrowingStorageAction action, long expectedAttempts)
      throws Exception {
    assertGrpcOperationAndAttempt(uploadService(), "WriteObject", expectedAttempts, action);
    assertGrpcRequestBodySize(5L);
  }

  private void assertGrpcOperationAndAttempt(
      StorageImplBase service,
      String operation,
      long expectedAttempts,
      ThrowingStorageAction action)
      throws Exception {
    try (FakeServer server = FakeServer.of(service);
        GrpcStorageImpl storage = newGrpcStorage(server)) {
      action.run(storage);
      assertGrpcOperationCount(operation, STATUS_OK, 1L);
      assertGrpcAttemptCount(operation, expectedAttempts);
    }
  }

  private static StorageImplBase listBucketsPage2FailingService() {
    return new StorageImplBase() {
      @Override
      public void listBuckets(
          ListBucketsRequest request, StreamObserver<ListBucketsResponse> responseObserver) {
        if (request.getPageToken().isEmpty()) {
          respondUnary(
              responseObserver,
              ListBucketsResponse.newBuilder()
                  .addBuckets(grpcBucketProto("b1"))
                  .setNextPageToken("token-2")
                  .build());
        } else {
          responseObserver.onError(
              Status.UNAVAILABLE.withDescription("page2-fail").asRuntimeException());
        }
      }
    };
  }

  private static StorageImplBase deleteBucketNotFoundService(AtomicInteger calls) {
    return new StorageImplBase() {
      @Override
      public void deleteBucket(
          DeleteBucketRequest request, StreamObserver<Empty> responseObserver) {
        calls.incrementAndGet();
        respondNotFound(responseObserver);
      }
    };
  }

  private static StorageImplBase getBucketNotFoundService(AtomicInteger calls) {
    return getBucketService(
        obs -> {
          calls.incrementAndGet();
          respondNotFound(obs);
        });
  }

  private static StorageImplBase failingWriteObjectUploadService() {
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
      public StreamObserver<WriteObjectRequest> writeObject(
          StreamObserver<WriteObjectResponse> responseObserver) {
        return new StreamObserver<WriteObjectRequest>() {
          @Override
          public void onNext(WriteObjectRequest value) {}

          @Override
          public void onError(Throwable t) {
            responseObserver.onError(t);
          }

          @Override
          public void onCompleted() {
            responseObserver.onError(
                Status.PERMISSION_DENIED.withDescription("write failed").asRuntimeException());
          }
        };
      }
    };
  }

  private void assertGrpcUnaryNotFoundRecorded(String operation) {
    Collection<MetricData> metrics = grpcMetricReader.collectAllMetrics();
    assertMetricErrorType(
        metrics, METRIC_GCP_STORAGE_CLIENT_OPERATIONS, operation, STATUS_NOT_FOUND, 1L);
    assertMetricErrorType(metrics, METRIC_GCP_STORAGE_CLIENT_OPERATIONS, operation, STATUS_OK, 0L);
    assertMetricErrorType(
        metrics, METRIC_GCP_STORAGE_CLIENT_ATTEMPTS, operation, STATUS_NOT_FOUND, 1L);
    assertMetricErrorType(metrics, METRIC_GCP_STORAGE_CLIENT_ATTEMPTS, operation, STATUS_OK, 0L);
    assertMetricErrorType(
        metrics, METRIC_GCP_STORAGE_CLIENT_ERRORS, operation, STATUS_NOT_FOUND, 1L);
  }

  private void assertGrpcOperationNotFoundRecorded(String operation) {
    assertGrpcOperationCount(operation, STATUS_NOT_FOUND, 1L);
    assertGrpcOperationCount(operation, STATUS_OK, 0L);
  }

  private void assertNoGrpcOperationMetrics() {
    assertThat(
            grpcMetricReader.collectAllMetrics().stream()
                .map(md -> md.getName().replace('/', '.'))
                .collect(Collectors.toList()))
        .containsNoneOf(
            METRIC_GCP_STORAGE_CLIENT_OPERATIONS,
            METRIC_GCP_STORAGE_CLIENT_ATTEMPTS,
            METRIC_GCP_STORAGE_CLIENT_ERRORS,
            METRIC_GCP_CLIENT_REQUEST_DURATION,
            METRIC_GCP_STORAGE_CLIENT_REQUEST_BODY_SIZE,
            METRIC_GCP_STORAGE_CLIENT_RESPONSE_BODY_SIZE);
  }

  private void assertGrpcNoOperationRecorded(String operation) {
    assertThat(
            getCounterValueWithAttr(
                grpcMetricReader.collectAllMetrics(),
                METRIC_GCP_STORAGE_CLIENT_OPERATIONS,
                KEY_GCP_STORAGE_OPERATION,
                operation))
        .isEqualTo(0L);
  }

  private static void assertListBucketsPageTokens(List<ListBucketsRequest> capturedRequests) {
    assertThat(capturedRequests).hasSize(2);
    assertThat(capturedRequests.get(0).getPageToken()).isEmpty();
    assertThat(capturedRequests.get(1).getPageToken()).isEqualTo("token-2");
  }

  private static ImmutableList<String> bucketNames(Iterable<Bucket> buckets) {
    return ImmutableList.copyOf(buckets).stream()
        .map(BucketInfo::getName)
        .collect(ImmutableList.toImmutableList());
  }

  private static void assertFreshContextPerPage(CapturingMetricsContextInterceptor interceptor) {
    List<StorageMetricsContext> contexts = interceptor.getCapturedContexts();
    assertThat(contexts).hasSize(2);
    StorageMetricsContext page1 = contexts.get(0);
    StorageMetricsContext page2 = contexts.get(1);
    assertThat(page1).isNotNull();
    assertThat(page2).isNotNull();
    assertThat(page2).isNotSameInstanceAs(page1);
    assertThat(page1.shouldRecordOperationOnRetrierExit()).isTrue();
    assertThat(page2.shouldRecordOperationOnRetrierExit()).isFalse();
    assertThat(page1.getAttemptCount()).isEqualTo(1);
    assertThat(page2.getAttemptCount()).isEqualTo(1);
  }

  private void assertGrpcOperationCount(String operation, String errorType, long expectedCount) {
    assertMetricErrorType(
        grpcMetricReader.collectAllMetrics(),
        METRIC_GCP_STORAGE_CLIENT_OPERATIONS,
        operation,
        errorType,
        expectedCount);
  }

  private void assertGrpcAttemptCount(String operation, long expectedCount) {
    assertWithMessage("%s (operation=%s)", METRIC_GCP_STORAGE_CLIENT_ATTEMPTS, operation)
        .that(
            getCounterValueWithAttr(
                grpcMetricReader.collectAllMetrics(),
                METRIC_GCP_STORAGE_CLIENT_ATTEMPTS,
                KEY_GCP_STORAGE_OPERATION,
                operation))
        .isEqualTo(expectedCount);
  }

  private <T> void assertMidStreamRetryAttempts(
      AttributeKey<T> statusKey, String errorType, T failedStatus, T okStatus) {
    Collection<MetricData> metrics = grpcMetricReader.collectAllMetrics();
    assertThat(StorageMetricsContextTest.attemptStatusByErrorType(metrics, statusKey))
        .containsExactly(errorType, failedStatus, STATUS_OK, okStatus);
    assertMetricErrorType(metrics, METRIC_GCP_STORAGE_CLIENT_ERRORS, "ReadObject", errorType, 1L);
    assertMetricErrorType(metrics, METRIC_GCP_STORAGE_CLIENT_RETRIES, "ReadObject", errorType, 1L);
    assertMetricErrorType(
        metrics, METRIC_GCP_STORAGE_CLIENT_OPERATIONS, "ReadObject", STATUS_OK, 1L);
  }

  private StorageImpl newHttpStorage(boolean enableOtelMetrics) {
    return (StorageImpl)
        options.toBuilder()
            .setEnableOtelMetrics(enableOtelMetrics)
            .setMeterProvider(grpcMeterProvider)
            .build()
            .getService();
  }

  private void stubHttpUploadTransport() {
    when(storageRpcMock.create(any(StorageObject.class), any(InputStream.class), anyMap()))
        .thenAnswer(
            inv -> {
              InputStream in = inv.getArgument(1);
              ByteStreams.exhaust(in);
              return Conversions.json().blobInfo().encode(RESULT_INFO);
            });
    when(storageRpcMock.open(any(StorageObject.class), anyMap()))
        .thenReturn("http://localhost/upload-session-1");
    MockHttpTransport mockTransport =
        new MockHttpTransport() {
          @Override
          public LowLevelHttpRequest buildRequest(String method, String url) {
            return new MockLowLevelHttpRequest(url) {
              @Override
              public LowLevelHttpResponse execute() {
                String contentRange = getFirstHeaderValue("content-range");
                if (contentRange != null && contentRange.endsWith("/*")) {
                  String[] rangeParts = contentRange.substring("bytes ".length()).split("/");
                  return new MockLowLevelHttpResponse()
                      .setStatusCode(308)
                      .addHeader("Range", "bytes=" + rangeParts[0]);
                }
                long totalSize = getContentLength();
                if (contentRange != null && contentRange.contains("/")) {
                  totalSize = Long.parseLong(contentRange.substring(contentRange.indexOf('/') + 1));
                }
                String json =
                    String.format(
                        Locale.US,
                        "{\"bucket\":\"%s\",\"name\":\"%s\",\"size\":\"%d\"}",
                        BUCKET_NAME,
                        BLOB_NAME,
                        totalSize);
                return new MockLowLevelHttpResponse()
                    .setStatusCode(200)
                    .setContentType("application/json; charset=UTF-8")
                    .addHeader("content-type", "application/json; charset=UTF-8")
                    .setContent(json);
              }
            };
          }
        };
    com.google.api.services.storage.Storage apiary =
        new com.google.api.services.storage.Storage(
            mockTransport, GsonFactory.getDefaultInstance(), null);
    when(storageRpcMock.getStorage()).thenReturn(apiary);
  }

  private void assertHttpRequestBodySize(long expectedBytes) {
    assertHttpRequestBodySize(grpcMetricReader.collectAllMetrics(), expectedBytes);
  }

  private static void assertHttpRequestBodySize(
      Collection<MetricData> metrics, long expectedBytes) {
    assertBodySize(
        metrics,
        METRIC_GCP_STORAGE_CLIENT_REQUEST_BODY_SIZE,
        "WriteObject",
        "http",
        "storage.googleapis.com",
        expectedBytes);
  }

  private void assertGrpcRequestBodySize(long expectedBytes) {
    assertBodySize(
        grpcMetricReader.collectAllMetrics(),
        METRIC_GCP_STORAGE_CLIENT_REQUEST_BODY_SIZE,
        "WriteObject",
        "grpc",
        "127.0.0.1",
        expectedBytes);
  }

  private void assertHttpResponseBodySize(long expectedBytes, String expectedErrorType) {
    assertResponseBodySize("http", "storage.googleapis.com", expectedBytes, expectedErrorType);
  }

  private void assertGrpcResponseBodySize(long expectedBytes, String expectedErrorType) {
    assertResponseBodySize("grpc", "127.0.0.1", expectedBytes, expectedErrorType);
  }

  private void assertResponseBodySize(
      String expectedRpcSystem,
      String expectedServerAddress,
      long expectedBytes,
      String expectedErrorType) {
    Collection<MetricData> metrics = grpcMetricReader.collectAllMetrics();
    assertBodySize(
        metrics,
        METRIC_GCP_STORAGE_CLIENT_RESPONSE_BODY_SIZE,
        "ReadObject",
        expectedRpcSystem,
        expectedServerAddress,
        expectedBytes);
    assertMetricErrorType(
        metrics, METRIC_GCP_STORAGE_CLIENT_OPERATIONS, "ReadObject", expectedErrorType, 1L);
  }

  private static void assertBodySize(
      Collection<MetricData> metrics,
      String metricName,
      String expectedOperation,
      String expectedRpcSystem,
      String expectedServerAddress,
      long expectedBytes) {
    HistogramPointData found = null;
    for (MetricData md : metrics) {
      if (md.getName().equals(metricName)) {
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
    assertThat(attrs.get(StorageClientMetrics.KEY_RPC_SYSTEM_NAME)).isEqualTo(expectedRpcSystem);
    assertThat(attrs.get(StorageClientMetrics.KEY_SERVER_ADDRESS)).isEqualTo(expectedServerAddress);
    assertThat(attrs.get(KEY_GCP_STORAGE_OPERATION)).isEqualTo(expectedOperation);
    assertThat(attrs.get(StorageClientMetrics.KEY_GCP_CLIENT_METHOD)).isEqualTo(expectedOperation);
  }

  private void withFakeGrpcReadStorage(
      byte[] payload, boolean enableOtelMetrics, ThrowingStorageAction consumer) throws Exception {
    withFakeGrpcReadStorage(
        payload,
        ChecksummedTestContent.of(payload),
        null,
        enableOtelMetrics,
        /* extraInterceptor= */ null,
        consumer);
  }

  private void withFakeGrpcReadStorage(
      byte[] payload,
      ChecksummedTestContent chunk1,
      @Nullable ChecksummedTestContent chunk2,
      boolean enableOtelMetrics,
      @Nullable ClientInterceptor extraInterceptor,
      ThrowingStorageAction consumer)
      throws Exception {
    Object meta =
        Object.newBuilder()
            .setBucket(BucketName.format("_", GRPC_BUCKET_NAME))
            .setName(GRPC_BLOB_NAME)
            .setGeneration(1L)
            .setSize(payload.length)
            .build();

    StorageImplBase fakeService =
        new StorageImplBase() {
          @Override
          public void readObject(
              ReadObjectRequest request, StreamObserver<ReadObjectResponse> responseObserver) {
            if ("fail".equals(request.getObject())) {
              responseObserver.onNext(
                  ReadObjectResponse.newBuilder()
                      .setMetadata(
                          meta.toBuilder().setName("fail").setSize(payload.length + 4096L).build())
                      .setChecksummedData(chunk1.asChecksummedData())
                      .build());
              responseObserver.onError(Status.PERMISSION_DENIED.asRuntimeException());
              return;
            }
            responseObserver.onNext(
                ReadObjectResponse.newBuilder()
                    .setMetadata(meta)
                    .setChecksummedData(chunk1.asChecksummedData())
                    .build());
            if (chunk2 != null) {
              responseObserver.onNext(
                  ReadObjectResponse.newBuilder()
                      .setChecksummedData(chunk2.asChecksummedData())
                      .build());
            }
            responseObserver.onCompleted();
          }

          @Override
          public StreamObserver<BidiReadObjectRequest> bidiReadObject(
              StreamObserver<BidiReadObjectResponse> responseObserver) {
            return new StreamObserver<BidiReadObjectRequest>() {
              @Override
              public void onNext(BidiReadObjectRequest req) {
                if (req.getReadRangesList().isEmpty()) {
                  responseObserver.onNext(
                      BidiReadObjectResponse.newBuilder().setMetadata(meta).build());
                } else {
                  ReadRange rr = req.getReadRangesList().get(0);
                  responseObserver.onNext(
                      BidiReadObjectResponse.newBuilder()
                          .addObjectDataRanges(
                              ObjectRangeData.newBuilder()
                                  .setReadRange(
                                      ReadRange.newBuilder()
                                          .setReadId(rr.getReadId())
                                          .setReadOffset(0)
                                          .setReadLength(payload.length)
                                          .build())
                                  .setRangeEnd(true)
                                  .setChecksummedData(chunk1.asChecksummedData())
                                  .build())
                          .build());
                }
              }

              @Override
              public void onError(Throwable t) {
                responseObserver.onError(t);
              }

              @Override
              public void onCompleted() {
                responseObserver.onCompleted();
              }
            };
          }
        };

    try (FakeServer fakeServer = FakeServer.of(fakeService);
        GrpcStorageImpl storage =
            newGrpcStorage(
                fakeServer,
                enableOtelMetrics,
                extraInterceptor,
                b -> b.setRetrySettings(RetrySettings.newBuilder().setMaxAttempts(1).build()))) {
      consumer.run(storage);
    }
  }

  private static InputStream failingInputStreamAfter(int bytesBeforeFailure) {
    return new SequenceInputStream(
        new ByteArrayInputStream(new byte[bytesBeforeFailure]),
        new InputStream() {
          @Override
          public int read() throws IOException {
            throw new IOException("simulated stream failure");
          }
        });
  }

  private void assertGrpcWriteMetricsDisabled(ThrowingStorageAction action) throws Exception {
    CapturingMetricsContextInterceptor interceptor =
        new CapturingMetricsContextInterceptor("/WriteObject");
    try (FakeServer server = FakeServer.of(uploadService());
        GrpcStorageImpl disabledStorage = newGrpcStorage(server, false, interceptor)) {
      action.run(disabledStorage);
      assertThat(interceptor.getInterceptedCallCount()).isEqualTo(1);
      assertThat(interceptor.getCapturedContext()).isNull();
      assertThat(grpcMetricReader.collectAllMetrics()).isEmpty();
    }
  }

  private static final class CapturingMetricsContextInterceptor implements ClientInterceptor {
    private final String methodSuffix;
    private final AtomicInteger interceptedCallCount = new AtomicInteger(0);
    private final List<StorageMetricsContext> capturedContexts =
        Collections.synchronizedList(new ArrayList<>());

    private CapturingMetricsContextInterceptor(String methodSuffix) {
      this.methodSuffix = methodSuffix;
    }

    @Override
    public <ReqT, RespT> ClientCall<ReqT, RespT> interceptCall(
        MethodDescriptor<ReqT, RespT> method, CallOptions callOptions, Channel next) {
      if (method.getFullMethodName().endsWith(methodSuffix)) {
        interceptedCallCount.incrementAndGet();
        capturedContexts.add(StorageMetricsContext.from(callOptions));
      }
      return next.newCall(method, callOptions);
    }

    int getInterceptedCallCount() {
      return interceptedCallCount.get();
    }

    @Nullable StorageMetricsContext getCapturedContext() {
      synchronized (capturedContexts) {
        return capturedContexts.isEmpty()
            ? null
            : capturedContexts.get(capturedContexts.size() - 1);
      }
    }

    List<StorageMetricsContext> getCapturedContexts() {
      synchronized (capturedContexts) {
        return new ArrayList<>(capturedContexts);
      }
    }
  }
}

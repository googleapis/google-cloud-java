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
import static com.google.cloud.storage.StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_ERRORS;
import static com.google.cloud.storage.StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_OPERATIONS;
import static com.google.cloud.storage.StorageErrorTypeMapper.STATUS_NOT_FOUND;
import static com.google.cloud.storage.StorageErrorTypeMapper.STATUS_OK;
import static com.google.cloud.storage.StorageErrorTypeMapper.STATUS_UNAVAILABLE;
import static com.google.cloud.storage.StorageErrorTypeMapper.STATUS_UNKNOWN;
import static com.google.common.truth.Truth.assertThat;
import static org.junit.Assert.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.nullable;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.google.api.client.http.LowLevelHttpRequest;
import com.google.api.client.http.LowLevelHttpResponse;
import com.google.api.client.testing.http.MockHttpTransport;
import com.google.api.client.testing.http.MockLowLevelHttpRequest;
import com.google.api.client.testing.http.MockLowLevelHttpResponse;
import com.google.api.core.ApiClock;
import com.google.api.core.SettableApiFuture;
import com.google.api.gax.paging.Page;
import com.google.api.gax.retrying.RetrySettings;
import com.google.api.services.storage.model.BucketAccessControl;
import com.google.api.services.storage.model.ObjectAccessControl;
import com.google.api.services.storage.model.StorageObject;
import com.google.cloud.NoCredentials;
import com.google.cloud.ReadChannel;
import com.google.cloud.RestorableState;
import com.google.cloud.ServiceOptions;
import com.google.cloud.Tuple;
import com.google.cloud.WriteChannel;
import com.google.cloud.http.HttpTransportOptions;
import com.google.cloud.storage.Acl.User;
import com.google.cloud.storage.BufferedWritableByteChannelSession.BufferedWritableByteChannel;
import com.google.cloud.storage.UnifiedOpts.Opts;
import com.google.cloud.storage.spi.StorageRpcFactory;
import com.google.cloud.storage.spi.v1.StorageRpc;
import com.google.common.collect.ImmutableList;
import io.opentelemetry.api.common.AttributeKey;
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
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.SocketTimeoutException;
import java.net.URL;
import java.nio.ByteBuffer;
import java.nio.channels.ReadableByteChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

public class StorageImplMetricsTest {

  private static final String BUCKET_NAME = "b1";
  private static final String BLOB_NAME = "n1";
  private static final BlobId BLOB_ID = BlobId.of(BUCKET_NAME, BLOB_NAME, 123L);
  private static final BlobInfo BLOB_INFO = BlobInfo.newBuilder(BUCKET_NAME, BLOB_NAME).build();
  private static final BlobInfo RESULT_INFO =
      BlobInfo.newBuilder(BUCKET_NAME, BLOB_NAME).setContentType("type").build();
  private static final Acl.Entity ACL_ENTITY = new User("user@example.com");

  private HttpStorageOptions options;
  private StorageRpcFactory rpcFactoryMock;
  private StorageRpc storageRpcMock;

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

  private static void assertStreamingMidStreamStallDuration(
      java.util.function.Consumer<Storage> operation) {
    AtomicLong nanos = new AtomicLong(1_000_000_000L);
    ApiClock fakeClock =
        new ApiClock() {
          @Override
          public long nanoTime() {
            return nanos.get();
          }

          @Override
          public long millisTime() {
            return nanos.get() / 1_000_000L;
          }
        };
    MockHttpTransport transport =
        new MockHttpTransport() {
          @Override
          public LowLevelHttpRequest buildRequest(String method, String url) {
            return new MockLowLevelHttpRequest() {
              @Override
              public LowLevelHttpResponse execute() {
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
              }
            };
          }
        };

    InMemoryMetricReader metricReader = InMemoryMetricReader.create();
    SdkMeterProvider meterProvider =
        SdkMeterProvider.builder().registerMetricReader(metricReader).build();
    Storage storage =
        StorageOptions.http()
            .setProjectId("test-project")
            .setCredentials(NoCredentials.getInstance())
            .setClock(fakeClock)
            .setRetrySettings(ServiceOptions.getNoRetrySettings())
            .setTransportOptions(
                HttpTransportOptions.newBuilder().setHttpTransportFactory(() -> transport).build())
            .setEnableOtelMetrics(true)
            .setEnableOtelDebugMetrics(true)
            .setMeterProvider(meterProvider)
            .build()
            .getService();

    StorageException thrown = assertThrows(StorageException.class, () -> operation.accept(storage));
    assertThat(thrown.getCause()).isInstanceOf(SocketTimeoutException.class);

    MetricData stallMetric =
        metricReader.collectAllMetrics().stream()
            .filter(
                m ->
                    m.getName()
                        .equals(StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_STALL_DURATION))
            .findFirst()
            .orElse(null);
    assertThat(stallMetric).isNotNull();
    HistogramPointData point = stallMetric.getHistogramData().getPoints().iterator().next();
    assertThat(point.getCount()).isEqualTo(1L);
    assertThat(point.getSum()).isWithin(0.0001).of(0.6);
  }

  private static void assertMetricErrorType(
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
    assertThat(actual).isEqualTo(expectedCount);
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
}

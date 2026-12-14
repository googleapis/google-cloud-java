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

import static com.google.common.truth.Truth.assertThat;
import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import com.google.api.client.http.HttpTransport;
import com.google.api.client.http.LowLevelHttpRequest;
import com.google.api.client.http.LowLevelHttpResponse;
import com.google.api.client.json.gson.GsonFactory;
import com.google.api.client.testing.http.MockLowLevelHttpRequest;
import com.google.api.client.testing.http.MockLowLevelHttpResponse;
import com.google.api.core.SettableApiFuture;
import com.google.api.gax.retrying.BasicResultRetryAlgorithm;
import com.google.api.gax.retrying.RetrySettings;
import com.google.api.services.storage.Storage;
import com.google.api.services.storage.model.StorageObject;
import com.google.cloud.NoCredentials;
import com.google.cloud.storage.ApiaryUnbufferedReadableByteChannel.ApiaryReadRequest;
import com.google.cloud.storage.Retrying.Retrier;
import com.google.cloud.storage.Retrying.RetrierWithAlg;
import com.google.cloud.storage.UnbufferedReadableByteChannelSession.UnbufferedReadableByteChannel;
import com.google.cloud.storage.spi.v1.AuditingHttpTransport;
import com.google.common.collect.ImmutableMap;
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
import java.net.SocketTimeoutException;
import java.nio.ByteBuffer;
import java.nio.channels.Channels;
import java.nio.channels.WritableByteChannel;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Predicate;
import java.util.logging.Handler;
import java.util.logging.LogRecord;
import java.util.logging.Logger;
import org.junit.Test;

public final class ApiaryUnbufferedReadableByteChannelTest {

  private static final byte[] CONTENT_BYTES = "Hello, World!".getBytes();
  private static final String CORRECT_CRC32C_BASE64 = "TVUQaA==";
  private static final String WRONG_CRC32C_BASE64 = "AAAAAA==";

  private Storage createMockStorageClient(String googHashHeader) {
    return createMockStorageClient(200, googHashHeader, null);
  }

  private Storage createMockStorageClient(
      int statusCode, String googHashHeader, Map<String, String> extraHeaders) {
    HttpTransport transport =
        new HttpTransport() {
          @Override
          protected com.google.api.client.http.LowLevelHttpRequest buildRequest(
              String method, String url) throws IOException {
            return new com.google.api.client.testing.http.MockLowLevelHttpRequest() {
              @Override
              public com.google.api.client.http.LowLevelHttpResponse execute() throws IOException {
                MockLowLevelHttpResponse lowLevelResponse =
                    new MockLowLevelHttpResponse()
                        .setStatusCode(statusCode)
                        .setContent(CONTENT_BYTES)
                        .setContentLength(CONTENT_BYTES.length)
                        .addHeader("Content-Length", String.valueOf(CONTENT_BYTES.length))
                        .addHeader("x-goog-generation", "12345");
                if (googHashHeader != null) {
                  lowLevelResponse.addHeader("x-goog-hash", googHashHeader);
                }
                if (extraHeaders != null) {
                  for (Map.Entry<String, String> entry : extraHeaders.entrySet()) {
                    lowLevelResponse.addHeader(entry.getKey(), entry.getValue());
                  }
                }
                return lowLevelResponse;
              }
            };
          }
        };
    return new Storage.Builder(transport, GsonFactory.getDefaultInstance(), null)
        .setApplicationName("test")
        .build();
  }

  @Test
  public void testRead_successfulCrc32cValidation() throws IOException {
    Storage storageClient = createMockStorageClient("crc32c=" + CORRECT_CRC32C_BASE64);

    StorageObject from = new StorageObject().setBucket("bucket").setName("blob");
    ApiaryReadRequest apiaryReadRequest =
        new ApiaryReadRequest(from, ImmutableMap.of(), ByteRangeSpec.nullRange());

    SettableApiFuture<StorageObject> resultFuture = SettableApiFuture.create();
    try (ApiaryUnbufferedReadableByteChannel channel =
        new ApiaryUnbufferedReadableByteChannel(
            apiaryReadRequest,
            storageClient,
            resultFuture,
            RetrierWithAlg.attemptOnce(),
            Retrying.neverRetry(),
            Hasher.defaultHasher()); ) {

      ByteArrayOutputStream out = new ByteArrayOutputStream();
      try (WritableByteChannel w = Channels.newChannel(out)) {
        ByteBuffer buf = ByteBuffer.allocate(4096);
        while (channel.read(new ByteBuffer[] {buf}, 0, 1) != -1) {
          buf.flip();
          w.write(buf);
          buf.clear();
        }
      }

      assertArrayEquals(CONTENT_BYTES, out.toByteArray());
    }
  }

  @Test
  public void testRead_mismatchedCrc32cValidation_throwsChecksumMismatch() throws IOException {
    Storage storageClient = createMockStorageClient("crc32c=" + WRONG_CRC32C_BASE64);

    StorageObject from = new StorageObject().setBucket("bucket").setName("blob");
    ApiaryReadRequest apiaryReadRequest =
        new ApiaryReadRequest(from, ImmutableMap.of(), ByteRangeSpec.nullRange());

    SettableApiFuture<StorageObject> resultFuture = SettableApiFuture.create();
    try (ApiaryUnbufferedReadableByteChannel channel =
        new ApiaryUnbufferedReadableByteChannel(
            apiaryReadRequest,
            storageClient,
            resultFuture,
            RetrierWithAlg.attemptOnce(),
            Retrying.neverRetry(),
            Hasher.defaultHasher()); ) {

      ByteBuffer buf = ByteBuffer.allocate(4096);
      Hasher.ChecksumMismatchException expected =
          assertThrows(
              Hasher.ChecksumMismatchException.class,
              () -> {
                while (channel.read(new ByteBuffer[] {buf}, 0, 1) != -1) {
                  buf.clear();
                }
              });

      assertTrue(expected.getMessage().contains("Mismatch checksum value"));
    }
  }

  @Test
  public void testRead_suffixRangeFullObjectCrc32cValidation() throws IOException {
    // Suffix range request resulting in content-range: bytes 0-12/13
    Map<String, String> extraHeaders = ImmutableMap.of("Content-Range", "bytes 0-12/13");
    Storage storageClient =
        createMockStorageClient(206, "crc32c=" + CORRECT_CRC32C_BASE64, extraHeaders);

    StorageObject from = new StorageObject().setBucket("bucket").setName("blob");
    ApiaryReadRequest apiaryReadRequest =
        new ApiaryReadRequest(from, ImmutableMap.of(), ByteRangeSpec.nullRange());

    SettableApiFuture<StorageObject> resultFuture = SettableApiFuture.create();
    try (ApiaryUnbufferedReadableByteChannel channel =
        new ApiaryUnbufferedReadableByteChannel(
            apiaryReadRequest,
            storageClient,
            resultFuture,
            RetrierWithAlg.attemptOnce(),
            Retrying.neverRetry(),
            Hasher.defaultHasher()); ) {

      ByteArrayOutputStream out = new ByteArrayOutputStream();
      try (WritableByteChannel w = Channels.newChannel(out)) {
        ByteBuffer buf = ByteBuffer.allocate(4096);
        while (channel.read(new ByteBuffer[] {buf}, 0, 1) != -1) {
          buf.flip();
          w.write(buf);
          buf.clear();
        }
      }

      assertArrayEquals(CONTENT_BYTES, out.toByteArray());
    }
  }

  @Test
  public void testRead_partialRangeNoCrc32cValidation() throws IOException {
    // Partial range request resulting in content-range: bytes 1-12/13
    Map<String, String> extraHeaders = ImmutableMap.of("Content-Range", "bytes 1-12/13");
    // Even if checksum is wrong, it shouldn't throw ChecksumMismatchException because validation is
    // skipped for partial downloads.
    Storage storageClient =
        createMockStorageClient(206, "crc32c=" + WRONG_CRC32C_BASE64, extraHeaders);

    StorageObject from = new StorageObject().setBucket("bucket").setName("blob");
    ApiaryReadRequest apiaryReadRequest =
        new ApiaryReadRequest(from, ImmutableMap.of(), ByteRangeSpec.nullRange());

    SettableApiFuture<StorageObject> resultFuture = SettableApiFuture.create();
    try (ApiaryUnbufferedReadableByteChannel channel =
        new ApiaryUnbufferedReadableByteChannel(
            apiaryReadRequest,
            storageClient,
            resultFuture,
            RetrierWithAlg.attemptOnce(),
            Retrying.neverRetry(),
            Hasher.defaultHasher()); ) {

      ByteArrayOutputStream out = new ByteArrayOutputStream();
      try (WritableByteChannel w = Channels.newChannel(out)) {
        ByteBuffer buf = ByteBuffer.allocate(4096);
        while (channel.read(new ByteBuffer[] {buf}, 0, 1) != -1) {
          buf.flip();
          w.write(buf);
          buf.clear();
        }
      }

      // We read the entire response content successfully (no exception thrown)
      assertArrayEquals(CONTENT_BYTES, out.toByteArray());
    }
  }

  @Test
  public void testRead_gcsHeaders_mismatchedCrc32c_throwsChecksumMismatch() throws IOException {
    // GCS returns x-goog-stored-content-* on every download, not only for transcoded objects.
    Map<String, String> extraHeaders =
        ImmutableMap.of(
            "x-goog-stored-content-encoding",
            "identity",
            "x-goog-stored-content-length",
            String.valueOf(CONTENT_BYTES.length));
    Storage storageClient =
        createMockStorageClient(200, "crc32c=" + WRONG_CRC32C_BASE64, extraHeaders);

    StorageObject from = new StorageObject().setBucket("bucket").setName("blob");
    ApiaryReadRequest apiaryReadRequest =
        new ApiaryReadRequest(from, ImmutableMap.of(), ByteRangeSpec.nullRange());

    SettableApiFuture<StorageObject> resultFuture = SettableApiFuture.create();
    try (ApiaryUnbufferedReadableByteChannel channel =
        new ApiaryUnbufferedReadableByteChannel(
            apiaryReadRequest,
            storageClient,
            resultFuture,
            RetrierWithAlg.attemptOnce(),
            Retrying.neverRetry(),
            Hasher.defaultHasher()); ) {

      ByteBuffer buf = ByteBuffer.allocate(4096);
      Hasher.ChecksumMismatchException expected =
          assertThrows(
              Hasher.ChecksumMismatchException.class,
              () -> {
                while (channel.read(new ByteBuffer[] {buf}, 0, 1) != -1) {
                  buf.clear();
                }
              });

      assertTrue(expected.getMessage().contains("Mismatch checksum value"));
    }
  }

  @Test
  public void testRead_resumedAfterBrokenStream_doesNotReportFalseChecksumMismatch()
      throws IOException {
    int splitAt = 6;
    int length = CONTENT_BYTES.length;
    AtomicInteger requestCount = new AtomicInteger();
    HttpTransport transport =
        new HttpTransport() {
          @Override
          protected LowLevelHttpRequest buildRequest(String method, String url) {
            return new MockLowLevelHttpRequest() {
              @Override
              public LowLevelHttpResponse execute() {
                MockLowLevelHttpResponse response =
                    new MockLowLevelHttpResponse()
                        .addHeader("x-goog-hash", "crc32c=" + CORRECT_CRC32C_BASE64)
                        .addHeader("x-goog-stored-content-encoding", "identity")
                        .addHeader("x-goog-stored-content-length", String.valueOf(length))
                        .addHeader("x-goog-generation", "12345");
                if (requestCount.getAndIncrement() == 0) {
                  // Full object response whose stream breaks part way through.
                  InputStream broken =
                      new SequenceInputStream(
                          new ByteArrayInputStream(Arrays.copyOf(CONTENT_BYTES, splitAt)),
                          new InputStream() {
                            @Override
                            public int read() throws IOException {
                              throw new BrokenStreamException();
                            }
                          });
                  return response.setStatusCode(200).setContent(broken);
                }
                // Resumed read of the rest of the object.
                return response
                    .setStatusCode(206)
                    .addHeader(
                        "Content-Range",
                        String.format(Locale.US, "bytes %d-%d/%d", splitAt, length - 1, length))
                    .setContent(Arrays.copyOfRange(CONTENT_BYTES, splitAt, length));
              }
            };
          }
        };
    Storage storageClient =
        new Storage.Builder(transport, GsonFactory.getDefaultInstance(), null)
            .setApplicationName("test")
            .build();
    BasicResultRetryAlgorithm<Object> retryBrokenStream =
        new BasicResultRetryAlgorithm<Object>() {
          @Override
          public boolean shouldRetry(Throwable previousThrowable, Object previousResponse) {
            return previousThrowable instanceof BrokenStreamException;
          }
        };

    StorageObject from = new StorageObject().setBucket("bucket").setName("blob");
    ApiaryReadRequest apiaryReadRequest =
        new ApiaryReadRequest(from, ImmutableMap.of(), ByteRangeSpec.nullRange());
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    try (ApiaryUnbufferedReadableByteChannel channel =
        new ApiaryUnbufferedReadableByteChannel(
            apiaryReadRequest,
            storageClient,
            SettableApiFuture.create(),
            RetrierWithAlg.attemptOnce(),
            retryBrokenStream,
            Hasher.defaultHasher())) {
      ByteBuffer buf = ByteBuffer.allocate(4096);
      while (channel.read(new ByteBuffer[] {buf}, 0, 1) != -1) {
        buf.flip();
        out.write(buf.array(), 0, buf.limit());
        buf.clear();
      }
    }

    assertThat(requestCount.get()).isEqualTo(2);
    assertArrayEquals(CONTENT_BYTES, out.toByteArray());
  }

  private static final class BrokenStreamException extends IOException {}

  @Test
  public void logsWarning_whenReceivingMoreBytesThanRequested() throws IOException {
    byte[] content = "0123456789extra_bytes".getBytes();
    MockLowLevelHttpResponse response =
        new MockLowLevelHttpResponse()
            .setContentType("application/octet-stream")
            .setContent(content)
            .setStatusCode(200);

    AuditingHttpTransport transport = new AuditingHttpTransport(response);
    Storage storage =
        new Storage.Builder(transport, GsonFactory.getDefaultInstance(), null).build();

    StorageObject storageObject = new StorageObject().setBucket("bucket").setName("object");
    // Explicit range request for 10 bytes
    ByteRangeSpec byteRangeSpec = ByteRangeSpec.relativeLength(0L, 10L);
    ApiaryReadRequest apiaryReadRequest =
        new ApiaryReadRequest(storageObject, ImmutableMap.of(), byteRangeSpec);

    Logger logger = Logger.getLogger(ApiaryUnbufferedReadableByteChannel.class.getName());
    List<LogRecord> records = new ArrayList<>();
    Handler handler =
        new Handler() {
          @Override
          public void publish(LogRecord record) {
            records.add(record);
          }

          @Override
          public void flush() {}

          @Override
          public void close() throws SecurityException {}
        };
    logger.addHandler(handler);

    try {
      try (UnbufferedReadableByteChannel c =
          new ApiaryUnbufferedReadableByteChannel(
              apiaryReadRequest,
              storage,
              SettableApiFuture.<StorageObject>create(),
              Retrier.attemptOnce(),
              Retrying.neverRetry(),
              Hasher.defaultHasher())) {
        ByteBuffer dst = ByteBuffer.allocate(25);
        c.read(dst);
      }

      boolean warningLogged =
          records.stream().anyMatch(r -> r.getMessage().contains("more bytes than requested"));
      assertThat(warningLogged).isTrue();
    } finally {
      logger.removeHandler(handler);
    }
  }

  @Test
  public void midStreamIoException_retried_recordsRetryAndErrorMetrics() throws IOException {
    // Not retryable as-is; retried once translated to a StorageException.
    assertMidStreamRetryRecorded(
        readWithMidStreamIoException(retryIf(t -> t instanceof StorageException), true));
  }

  @Test
  public void midStreamIoException_directlyRetryable_recordsRetryAndErrorMetrics()
      throws IOException {
    assertMidStreamRetryRecorded(readWithMidStreamIoException(retryIf(t -> true), true));
  }

  @Test
  public void midStreamIoException_notRetryable_recordsErrorWithoutRetry() throws IOException {
    Collection<MetricData> collected = readWithMidStreamIoException(retryIf(t -> false), false);
    LongPointData errorPoint =
        StorageMetricsContextTest.getSinglePoint(
            collected, StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_ERRORS);
    assertThat(errorPoint.getValue()).isEqualTo(1L);
    assertThat(errorPoint.getAttributes().get(StorageClientMetrics.KEY_ERROR_TYPE))
        .isEqualTo(StorageErrorTypeMapper.STATUS_CONNECTION_ERROR);
    assertThat(collected.stream().map(MetricData::getName))
        .doesNotContain(StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_RETRIES);
  }

  @Test
  public void eofChecksumMismatch_recordsErrorWithoutRetry() throws IOException {
    InMemoryMetricReader reader = InMemoryMetricReader.create();
    try (SdkMeterProvider provider =
        SdkMeterProvider.builder().registerMetricReader(reader).build()) {
      HttpStorageOptions options = createMetricsOptions(provider);
      StorageMetricsContext ctx =
          options.getStorageClientMetrics().createMultiStepContext("ReadObject");
      Storage storageClient = createMockStorageClient("crc32c=" + WRONG_CRC32C_BASE64);
      ApiaryReadRequest req =
          new ApiaryReadRequest(
              new StorageObject().setBucket("bucket").setName("blob"),
              ImmutableMap.of(),
              ByteRangeSpec.nullRange());

      try (ApiaryUnbufferedReadableByteChannel channel =
          new ApiaryUnbufferedReadableByteChannel(
              req,
              storageClient,
              SettableApiFuture.create(),
              options.createRetrier().withMetricsContext(ctx),
              Retrying.neverRetry(),
              Hasher.defaultHasher())) {
        ByteBuffer buf = ByteBuffer.allocate(4096);
        assertThrows(
            Hasher.ChecksumMismatchException.class,
            () -> {
              while (channel.read(new ByteBuffer[] {buf}, 0, 1) != -1) {
                buf.clear();
              }
            });
      }
      Collection<MetricData> collected = reader.collectAllMetrics();
      LongPointData errorPoint =
          StorageMetricsContextTest.getSinglePoint(
              collected, StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_ERRORS);
      assertThat(errorPoint.getValue()).isEqualTo(1L);
      assertThat(errorPoint.getAttributes().get(StorageClientMetrics.KEY_ERROR_TYPE))
          .isEqualTo(StorageErrorTypeMapper.STATUS_CHECKSUM_MISMATCH);
      assertThat(errorPoint.getAttributes().get(StorageClientMetrics.KEY_GCP_STORAGE_OPERATION))
          .isEqualTo("ReadObject");
      assertThat(collected.stream().map(MetricData::getName))
          .doesNotContain(StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_RETRIES);
    }
  }

  private static Collection<MetricData> readWithMidStreamIoException(
      BasicResultRetryAlgorithm<Object> alg, boolean expectSuccess) throws IOException {
    InMemoryMetricReader reader = InMemoryMetricReader.create();
    AtomicInteger calls = new AtomicInteger(0);
    try (SdkMeterProvider provider =
        SdkMeterProvider.builder().registerMetricReader(reader).build()) {
      HttpStorageOptions options = createMetricsOptions(provider);
      StorageMetricsContext ctx =
          options.getStorageClientMetrics().createMultiStepContext("ReadObject");

      HttpTransport transport =
          new HttpTransport() {
            @Override
            protected LowLevelHttpRequest buildRequest(String method, String url) {
              return new MockLowLevelHttpRequest() {
                @Override
                public LowLevelHttpResponse execute() {
                  InputStream body =
                      calls.incrementAndGet() == 1
                          ? new InputStream() {
                            @Override
                            public int read() throws IOException {
                              throw new IOException("connection reset mid-stream");
                            }
                          }
                          : new ByteArrayInputStream(CONTENT_BYTES);
                  return new MockLowLevelHttpResponse()
                      .setStatusCode(200)
                      .setContent(body)
                      .addHeader("x-goog-generation", "12345");
                }
              };
            }
          };
      Storage storageClient =
          new Storage.Builder(transport, GsonFactory.getDefaultInstance(), null)
              .setApplicationName("test")
              .build();
      ApiaryReadRequest req =
          new ApiaryReadRequest(
              new StorageObject().setBucket("bucket").setName("blob"),
              ImmutableMap.of(),
              ByteRangeSpec.nullRange());

      try (ApiaryUnbufferedReadableByteChannel channel =
          new ApiaryUnbufferedReadableByteChannel(
              req,
              storageClient,
              SettableApiFuture.create(),
              options.createRetrier().withMetricsContext(ctx),
              alg,
              Hasher.noop())) {
        ByteBuffer[] bufs = {ByteBuffer.allocate(CONTENT_BYTES.length)};
        if (expectSuccess) {
          assertThat(channel.read(bufs, 0, 1)).isEqualTo(CONTENT_BYTES.length);
        } else {
          assertThrows(IOException.class, () -> channel.read(bufs, 0, 1));
        }
      }
      assertThat(calls.get()).isEqualTo(expectSuccess ? 2 : 1);
      return reader.collectAllMetrics();
    }
  }

  private static void assertMidStreamRetryRecorded(Collection<MetricData> collected) {
    LongPointData retryPoint =
        StorageMetricsContextTest.getSinglePoint(
            collected, StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_RETRIES);
    assertThat(retryPoint.getValue()).isEqualTo(1L);
    assertThat(retryPoint.getAttributes())
        .isEqualTo(
            Attributes.builder()
                .put(
                    StorageClientMetrics.KEY_GCP_CLIENT_SERVICE,
                    StorageClientMetrics.SERVICE_STORAGE)
                .put(StorageClientMetrics.KEY_GCP_CLIENT_VERSION, StorageOptions.version())
                .put(
                    StorageClientMetrics.KEY_GCP_CLIENT_ARTIFACT,
                    StorageClientMetrics.ARTIFACT_STORAGE)
                .put(StorageClientMetrics.KEY_RPC_SYSTEM_NAME, "http")
                .put(StorageClientMetrics.KEY_SERVER_ADDRESS, "storage.googleapis.com")
                .put(StorageClientMetrics.KEY_GCP_STORAGE_OPERATION, "ReadObject")
                .put(
                    StorageClientMetrics.KEY_NETWORK_PATH,
                    StorageClientMetrics.NETWORK_PATH_CLOUDPATH)
                .put(
                    StorageClientMetrics.KEY_ERROR_TYPE,
                    StorageErrorTypeMapper.STATUS_CONNECTION_ERROR)
                .build());

    LongPointData errorPoint =
        StorageMetricsContextTest.getSinglePoint(
            collected, StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_ERRORS);
    assertThat(errorPoint.getValue()).isEqualTo(1L);
    assertThat(errorPoint.getAttributes().get(StorageClientMetrics.KEY_ERROR_TYPE))
        .isEqualTo(StorageErrorTypeMapper.STATUS_CONNECTION_ERROR);
    assertThat(errorPoint.getAttributes().get(StorageClientMetrics.KEY_GCP_STORAGE_OPERATION))
        .isEqualTo("ReadObject");

    long attemptsTotal =
        collected.stream()
            .filter(
                m -> m.getName().equals(StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_ATTEMPTS))
            .flatMap(m -> m.getLongSumData().getPoints().stream())
            .mapToLong(LongPointData::getValue)
            .sum();
    assertThat(attemptsTotal).isEqualTo(2L);
  }

  @Test
  public void read_openSocketTimeout_recordsStallViaRetrier() throws IOException {
    InMemoryMetricReader reader = InMemoryMetricReader.create();
    AtomicLong nanos = new AtomicLong(1_000_000_000L);
    AtomicInteger openCalls = new AtomicInteger(0);
    try (SdkMeterProvider provider =
        SdkMeterProvider.builder().registerMetricReader(reader).build()) {
      HttpStorageOptions options = createStallOptions(provider, nanos, 2);
      HttpTransport transport =
          mockTransport(
              () -> {
                if (openCalls.incrementAndGet() == 1) {
                  nanos.addAndGet(1_200_000_000L);
                  throw new SocketTimeoutException("open read timed out");
                }
                return new MockLowLevelHttpResponse()
                    .setStatusCode(200)
                    .setContent(new ByteArrayInputStream(CONTENT_BYTES))
                    .addHeader("x-goog-generation", "12345");
              });
      try (ApiaryUnbufferedReadableByteChannel channel =
          createStallChannel(options, transport, retryIf(t -> true))) {
        assertThat(channel.read(new ByteBuffer[] {ByteBuffer.allocate(5)}, 0, 1)).isEqualTo(5L);
      }

      HistogramPointData point =
          StorageMetricsContextTest.getSingleHistogramPoint(
              reader.collectAllMetrics(),
              StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_STALL_DURATION);
      assertThat(point.getCount()).isEqualTo(1L);
      assertThat(point.getSum()).isWithin(0.0001).of(1.2);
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
                  .put(StorageClientMetrics.KEY_RPC_SYSTEM_NAME, "http")
                  .put(StorageClientMetrics.KEY_SERVER_ADDRESS, "storage.googleapis.com")
                  .put(StorageClientMetrics.KEY_GCP_STORAGE_OPERATION, "ReadObject")
                  .put(StorageClientMetrics.KEY_RPC_METHOD, "google.storage.v2.Storage/ReadObject")
                  .put(
                      StorageClientMetrics.KEY_NETWORK_PATH,
                      StorageClientMetrics.NETWORK_PATH_CLOUDPATH)
                  .build());
    }
  }

  @Test
  public void read_retryableMidStreamSocketTimeout_recordsStallOnceAndRetries() throws IOException {
    InMemoryMetricReader reader = InMemoryMetricReader.create();
    AtomicLong nanos = new AtomicLong(1_000_000_000L);
    AtomicInteger openCalls = new AtomicInteger(0);
    try (SdkMeterProvider provider =
        SdkMeterProvider.builder().registerMetricReader(reader).build()) {
      HttpStorageOptions options = createStallOptions(provider, nanos, 2);
      HttpTransport transport =
          mockTransport(
              () -> {
                if (openCalls.incrementAndGet() == 1) {
                  InputStream partialThenTimeout =
                      new SequenceInputStream(
                          new ByteArrayInputStream(Arrays.copyOf(CONTENT_BYTES, 5)),
                          new InputStream() {
                            @Override
                            public int read() throws IOException {
                              nanos.addAndGet(800_000_000L);
                              throw new SocketTimeoutException("retryable mid-stream timeout");
                            }
                          });
                  return new MockLowLevelHttpResponse()
                      .setStatusCode(200)
                      .setContent(partialThenTimeout)
                      .addHeader("x-goog-generation", "12345");
                }
                return new MockLowLevelHttpResponse()
                    .setStatusCode(200)
                    .setContent(
                        new ByteArrayInputStream(
                            Arrays.copyOfRange(CONTENT_BYTES, 5, CONTENT_BYTES.length)))
                    .addHeader("x-goog-generation", "12345");
              });
      try (ApiaryUnbufferedReadableByteChannel channel =
          createStallChannel(options, transport, retryIf(t -> true))) {
        assertThat(channel.read(new ByteBuffer[] {ByteBuffer.allocate(5)}, 0, 1)).isEqualTo(5L);
        // Simulate 10s of application processing between read() calls; must not inflate stall.
        nanos.addAndGet(10_000_000_000L);
        assertThat(channel.read(new ByteBuffer[] {ByteBuffer.allocate(16)}, 0, 1))
            .isEqualTo(CONTENT_BYTES.length - 5L);
      }

      Collection<MetricData> collected = reader.collectAllMetrics();
      HistogramPointData point =
          StorageMetricsContextTest.getSingleHistogramPoint(
              collected, StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_STALL_DURATION);
      assertThat(point.getCount()).isEqualTo(1L);
      assertThat(point.getSum()).isWithin(0.0001).of(0.8);
      LongPointData retryPoint =
          StorageMetricsContextTest.getSinglePoint(
              collected, StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_RETRIES);
      assertThat(retryPoint.getValue()).isEqualTo(1L);
      assertThat(retryPoint.getAttributes().get(StorageClientMetrics.KEY_ERROR_TYPE))
          .isEqualTo(StorageErrorTypeMapper.STATUS_TIMEOUT);
    }
  }

  @Test
  public void read_terminalMidStreamSocketTimeout_recordsStallAndError() throws IOException {
    InMemoryMetricReader reader = InMemoryMetricReader.create();
    AtomicLong nanos = new AtomicLong(1_000_000_000L);
    try (SdkMeterProvider provider =
        SdkMeterProvider.builder().registerMetricReader(reader).build()) {
      HttpStorageOptions options = createStallOptions(provider, nanos, 1);
      HttpTransport transport =
          mockTransport(
              () -> {
                InputStream terminalTimeout =
                    new InputStream() {
                      @Override
                      public int read() throws IOException {
                        nanos.addAndGet(500_000_000L);
                        throw new TerminalSocketTimeout("terminal mid-stream timeout");
                      }
                    };
                return new MockLowLevelHttpResponse()
                    .setStatusCode(200)
                    .setContent(terminalTimeout)
                    .addHeader("x-goog-generation", "12345");
              });
      try (ApiaryUnbufferedReadableByteChannel channel =
          createStallChannel(
              options,
              transport,
              retryIf(
                  t ->
                      !(t instanceof TerminalSocketTimeout)
                          && !(t.getCause() instanceof TerminalSocketTimeout)))) {
        assertThrows(
            TerminalSocketTimeout.class,
            () -> channel.read(new ByteBuffer[] {ByteBuffer.allocate(16)}, 0, 1));
      }

      Collection<MetricData> collected = reader.collectAllMetrics();
      HistogramPointData point =
          StorageMetricsContextTest.getSingleHistogramPoint(
              collected, StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_STALL_DURATION);
      assertThat(point.getCount()).isEqualTo(1L);
      assertThat(point.getSum()).isWithin(0.0001).of(0.5);
      LongPointData errorPoint =
          StorageMetricsContextTest.getSinglePoint(
              collected, StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_ERRORS);
      assertThat(errorPoint.getValue()).isEqualTo(1L);
      assertThat(errorPoint.getAttributes().get(StorageClientMetrics.KEY_ERROR_TYPE))
          .isEqualTo(StorageErrorTypeMapper.STATUS_TIMEOUT);
    }
  }

  @Test
  public void read_scatterReadAcrossMultipleSocketReads_refreshesActivityPerRead()
      throws IOException {
    InMemoryMetricReader reader = InMemoryMetricReader.create();
    AtomicLong nanos = new AtomicLong(1_000_000_000L);
    try (SdkMeterProvider provider =
        SdkMeterProvider.builder().registerMetricReader(reader).build()) {
      HttpStorageOptions options = createStallOptions(provider, nanos, 1);
      HttpTransport transport =
          mockTransport(
              () -> {
                AtomicInteger readCall = new AtomicInteger(0);
                InputStream multiChunkThenTimeout =
                    new InputStream() {
                      @Override
                      public int read() throws IOException {
                        byte[] single = new byte[1];
                        int n = read(single, 0, 1);
                        return n == -1 ? -1 : (single[0] & 0xFF);
                      }

                      @Override
                      public int read(byte[] b, int off, int len) throws IOException {
                        int call = readCall.incrementAndGet();
                        if (call == 1) {
                          nanos.addAndGet(5_000_000_000L);
                          int copy = Math.min(len, 4);
                          System.arraycopy(CONTENT_BYTES, 0, b, off, copy);
                          return copy;
                        }
                        if (call == 2) {
                          nanos.addAndGet(1_000_000_000L);
                          int copy = Math.min(len, 4);
                          System.arraycopy(CONTENT_BYTES, 4, b, off, copy);
                          return copy;
                        }
                        nanos.addAndGet(400_000_000L);
                        throw new SocketTimeoutException("scatter mid-read timeout");
                      }
                    };
                return new MockLowLevelHttpResponse()
                    .setStatusCode(200)
                    .setContent(multiChunkThenTimeout)
                    .addHeader("x-goog-generation", "12345");
              });
      try (ApiaryUnbufferedReadableByteChannel channel =
          createStallChannel(options, transport, retryIf(t -> false))) {
        // One scatter read spanning two 4-byte buffers issues multiple underlying InputStream
        // reads.
        ByteBuffer[] dsts = {
          ByteBuffer.allocate(4), ByteBuffer.allocate(4), ByteBuffer.allocate(8)
        };
        assertThrows(SocketTimeoutException.class, () -> channel.read(dsts, 0, dsts.length));
      }

      HistogramPointData point =
          StorageMetricsContextTest.getSingleHistogramPoint(
              reader.collectAllMetrics(),
              StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_STALL_DURATION);
      assertThat(point.getCount()).isEqualTo(1L);
      assertThat(point.getSum()).isWithin(0.0001).of(0.4);
    }
  }

  private static final class TerminalSocketTimeout extends SocketTimeoutException {
    TerminalSocketTimeout(String message) {
      super(message);
    }
  }

  @FunctionalInterface
  private interface ThrowingResponseSupplier {
    LowLevelHttpResponse execute() throws IOException;
  }

  private static HttpTransport mockTransport(ThrowingResponseSupplier executor) {
    return new HttpTransport() {
      @Override
      protected LowLevelHttpRequest buildRequest(String method, String url) {
        return new MockLowLevelHttpRequest() {
          @Override
          public LowLevelHttpResponse execute() throws IOException {
            return executor.execute();
          }
        };
      }
    };
  }

  private static HttpStorageOptions createStallOptions(
      SdkMeterProvider provider, AtomicLong nanos, int maxAttempts) {
    return StorageOptions.http()
        .setProjectId("test-project")
        .setCredentials(NoCredentials.getInstance())
        .setClock(StorageMetricsContextTest.fakeClock(nanos))
        .setRetrySettings(
            RetrySettings.newBuilder()
                .setInitialRetryDelayDuration(Duration.ZERO)
                .setMaxRetryDelayDuration(Duration.ZERO)
                .setMaxAttempts(maxAttempts)
                .build())
        .setEnableOtelMetrics(true)
        .setEnableOtelDebugMetrics(true)
        .setMeterProvider(provider)
        .build();
  }

  private static ApiaryUnbufferedReadableByteChannel createStallChannel(
      HttpStorageOptions options,
      HttpTransport transport,
      BasicResultRetryAlgorithm<Object> retryAlg) {
    Storage storageClient =
        new Storage.Builder(
                transport, GsonFactory.getDefaultInstance(), options.decorateWithMetrics(null))
            .setApplicationName("test")
            .build();
    ApiaryReadRequest req =
        new ApiaryReadRequest(
            new StorageObject().setBucket("bucket").setName("blob"),
            ImmutableMap.of(),
            ByteRangeSpec.nullRange());
    StorageMetricsContext ctx =
        options.getStorageClientMetrics().createMultiStepContext("ReadObject");
    return new ApiaryUnbufferedReadableByteChannel(
        req,
        storageClient,
        SettableApiFuture.create(),
        options.createRetrier().withMetricsContext(ctx),
        retryAlg,
        Hasher.noop());
  }

  private static HttpStorageOptions createMetricsOptions(SdkMeterProvider provider) {
    return StorageOptions.http()
        .setProjectId("test-project")
        .setCredentials(NoCredentials.getInstance())
        .setEnableOtelMetrics(true)
        .setMeterProvider(provider)
        .build();
  }

  private static BasicResultRetryAlgorithm<Object> retryIf(Predicate<Throwable> shouldRetry) {
    return new BasicResultRetryAlgorithm<Object>() {
      @Override
      public boolean shouldRetry(Throwable previousThrowable, Object previousResponse) {
        return shouldRetry.test(previousThrowable);
      }
    };
  }
}

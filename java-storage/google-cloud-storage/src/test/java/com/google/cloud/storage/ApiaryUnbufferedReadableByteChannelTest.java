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
import com.google.api.gax.retrying.ResultRetryAlgorithm;
import com.google.api.gax.retrying.RetrySettings;
import com.google.api.services.storage.Storage;
import com.google.api.services.storage.model.StorageObject;
import com.google.cloud.NoCredentials;
import com.google.cloud.storage.ApiaryUnbufferedReadableByteChannel.ApiaryReadRequest;
import com.google.cloud.storage.Retrying.Retrier;
import com.google.cloud.storage.Retrying.RetrierWithAlg;
import com.google.cloud.storage.UnbufferedReadableByteChannelSession.UnbufferedReadableByteChannel;
import com.google.cloud.storage.spi.v1.AuditingHttpTransport;
import com.google.cloud.storage.spi.v1.StorageRpc;
import com.google.common.base.Throwables;
import com.google.common.collect.ImmutableMap;
import io.opentelemetry.sdk.metrics.SdkMeterProvider;
import io.opentelemetry.sdk.metrics.data.MetricData;
import io.opentelemetry.sdk.testing.exporter.InMemoryMetricReader;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.SequenceInputStream;
import java.nio.ByteBuffer;
import java.nio.channels.Channels;
import java.nio.channels.WritableByteChannel;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.IntFunction;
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
  public void apiaryReadRequestToStringFormatsOptions() {
    StorageObject object =
        new StorageObject().setBucket("example-bucket").setName("example-object");
    Map<StorageRpc.Option, Object> options =
        ImmutableMap.of(
            StorageRpc.Option.CUSTOMER_SUPPLIED_KEY, "example-option-value",
            StorageRpc.Option.USER_PROJECT, "example-project");
    ApiaryReadRequest request = new ApiaryReadRequest(object, options, ByteRangeSpec.nullRange());

    String formatted = request.toString();

    assertThat(formatted).doesNotContain("example-option-value");
    assertThat(formatted)
        .contains("options={CUSTOMER_SUPPLIED_KEY=<omitted>, USER_PROJECT=example-project}");
    assertThat(request.getOptions())
        .containsEntry(StorageRpc.Option.CUSTOMER_SUPPLIED_KEY, "example-option-value");
  }

  @Test
  public void midStreamIoException_retried_recordsRetryAndErrorMetrics() throws IOException {
    // Not retryable as-is; retried once translated to a StorageException.
    assertRetriedThenOkAttempts(
        readWithMidStreamException(
            new IOException("connection reset"),
            retryIf(t -> t instanceof StorageException),
            /* expectSuccess= */ true),
        StorageErrorTypeMapper.STATUS_CONNECTION_ERROR,
        0L);
  }

  @Test
  public void midStreamIoException_directlyRetryable_recordsRetryAndErrorMetrics()
      throws IOException {
    assertRetriedThenOkAttempts(
        readWithMidStreamException(
            new IOException("connection reset"), retryIf(t -> true), /* expectSuccess= */ true),
        StorageErrorTypeMapper.STATUS_CONNECTION_ERROR,
        0L);
  }

  @Test
  public void streamOpenError_retried_recordsFailedAndOkAttempts() throws IOException {
    Collection<MetricData> collected =
        readWithMetrics(
            mockStorageClient(
                call ->
                    call == 1
                        ? new MockLowLevelHttpResponse().setStatusCode(503)
                        : okResponse(new ByteArrayInputStream(CONTENT_BYTES))),
            retryIf(t -> t instanceof StorageException),
            Hasher.noop(),
            (c, reader) ->
                assertThat(c.read(new ByteBuffer[] {ByteBuffer.allocate(5)}, 0, 1)).isEqualTo(5));
    assertRetriedThenOkAttempts(collected, StorageErrorTypeMapper.STATUS_UNAVAILABLE, 503L);
  }

  @Test
  public void streamOpenError_notRetried_recordsNoOkAttemptOnClose() throws IOException {
    Collection<MetricData> collected =
        readWithMetrics(
            mockStorageClient(call -> new MockLowLevelHttpResponse().setStatusCode(503)),
            Retrying.neverRetry(),
            Hasher.noop(),
            (c, reader) -> {
              StorageException e =
                  assertThrows(
                      StorageException.class,
                      () -> c.read(new ByteBuffer[] {ByteBuffer.allocate(5)}, 0, 1));
              assertThat(e.getCode()).isEqualTo(503);
            });
    assertMidStreamTerminalErrorRecorded(
        collected, StorageErrorTypeMapper.STATUS_UNAVAILABLE, 503L);
  }

  @Test
  public void readToEof_recordsOkAttemptAtEofOnce() throws IOException {
    Collection<MetricData> collected =
        readWithMetrics(
            mockStorageClient(call -> okResponse(new ByteArrayInputStream(CONTENT_BYTES))),
            Retrying.neverRetry(),
            Hasher.noop(),
            (c, reader) -> {
              ByteBuffer[] bufs = {ByteBuffer.allocate(CONTENT_BYTES.length)};
              assertThat(c.read(bufs, 0, 1)).isEqualTo(CONTENT_BYTES.length);
              bufs[0].clear();
              assertThat(c.read(bufs, 0, 1)).isEqualTo(0); // EOF
              assertSingleOkAttempt(reader.collectAllMetrics());
              assertThat(c.read(bufs, 0, 1)).isEqualTo(-1);
            });
    assertSingleOkAttempt(collected);
  }

  @Test
  public void partialReadCloseThrows_recordsFailedAttempt() throws IOException {
    IOException closeError = new IOException("close failed");
    InputStream body =
        new ByteArrayInputStream(CONTENT_BYTES) {
          // Throw only on the explicit close(); try-with-resources closes again.
          private boolean closed;

          @Override
          public void close() throws IOException {
            if (!closed) {
              closed = true;
              throw closeError;
            }
          }
        };
    Collection<MetricData> collected =
        readWithMetrics(
            mockStorageClient(call -> okResponse(body)),
            Retrying.neverRetry(),
            Hasher.noop(),
            (c, reader) -> {
              assertThat(c.read(new ByteBuffer[] {ByteBuffer.allocate(5)}, 0, 1)).isEqualTo(5);
              assertThat(assertThrows(IOException.class, c::close)).isSameInstanceAs(closeError);
            });
    assertMidStreamTerminalErrorRecorded(
        collected, StorageErrorTypeMapper.STATUS_CONNECTION_ERROR, 0L);
  }

  @Test
  public void partialReadClosedBeforeEof_recordsSingleOkAttempt() throws IOException {
    Collection<MetricData> collected =
        readWithMetrics(
            mockStorageClient(call -> okResponse(new ByteArrayInputStream(CONTENT_BYTES))),
            Retrying.neverRetry(),
            Hasher.noop(),
            (c, reader) ->
                assertThat(c.read(new ByteBuffer[] {ByteBuffer.allocate(5)}, 0, 1)).isEqualTo(5));
    assertSingleOkAttempt(collected);
  }

  @Test
  public void midStreamIoException_notRetryable_recordsErrorWithoutRetry() throws IOException {
    assertMidStreamTerminalErrorRecorded(
        readWithMidStreamException(
            new IOException("connection reset"), retryIf(t -> false), /* expectSuccess= */ false),
        StorageErrorTypeMapper.STATUS_CONNECTION_ERROR,
        0L);
  }

  @Test
  public void midStreamRuntimeException_notRetryable_recordsErrorWithoutRetry() throws IOException {
    assertMidStreamTerminalErrorRecorded(
        readWithMidStreamException(
            new IllegalStateException("unexpected"),
            retryIf(t -> false),
            /* expectSuccess= */ false),
        StorageErrorTypeMapper.STATUS_UNKNOWN,
        0L);
  }

  @Test
  public void eofChecksumMismatch_recordsErrorWithoutRetry() throws IOException {
    Collection<MetricData> collected =
        readWithMetrics(
            createMockStorageClient("crc32c=" + WRONG_CRC32C_BASE64),
            Retrying.neverRetry(),
            Hasher.defaultHasher(),
            (c, reader) -> {
              ByteBuffer[] bufs = {ByteBuffer.allocate(4096)};
              assertThat(c.read(bufs, 0, 1)).isEqualTo(CONTENT_BYTES.length);
              assertThrows(Hasher.ChecksumMismatchException.class, () -> c.read(bufs, 0, 1));
            });
    assertMidStreamTerminalErrorRecorded(
        collected, StorageErrorTypeMapper.STATUS_CHECKSUM_MISMATCH, 0L);
  }

  /** Reads from a stream whose first body throws {@code firstError} and second succeeds. */
  private static Collection<MetricData> readWithMidStreamException(
      Exception firstError, BasicResultRetryAlgorithm<Object> alg, boolean expectSuccess)
      throws IOException {
    InputStream failing =
        new InputStream() {
          @Override
          public int read() throws IOException {
            Throwables.throwIfInstanceOf(firstError, IOException.class);
            Throwables.throwIfUnchecked(firstError);
            throw new AssertionError(firstError);
          }
        };
    return readWithMetrics(
        mockStorageClient(
            call -> okResponse(call == 1 ? failing : new ByteArrayInputStream(CONTENT_BYTES))),
        alg,
        Hasher.noop(),
        (c, reader) -> {
          ByteBuffer[] bufs = {ByteBuffer.allocate(CONTENT_BYTES.length)};
          if (expectSuccess) {
            assertThat(c.read(bufs, 0, 1)).isEqualTo(CONTENT_BYTES.length);
            bufs[0].clear();
            assertThat(c.read(bufs, 0, 1)).isEqualTo(0); // EOF
          } else {
            IOException e = assertThrows(IOException.class, () -> c.read(bufs, 0, 1));
            assertThat(Throwables.getCausalChain(e)).contains(firstError);
          }
        });
  }

  private static Collection<MetricData> readWithMetrics(
      Storage storageClient, ResultRetryAlgorithm<?> alg, Hasher hasher, ChannelRead read)
      throws IOException {
    InMemoryMetricReader reader = InMemoryMetricReader.create();
    try (SdkMeterProvider provider =
        SdkMeterProvider.builder().registerMetricReader(reader).build()) {
      HttpStorageOptions options =
          StorageOptions.http()
              .setProjectId("test-project")
              .setCredentials(NoCredentials.getInstance())
              .setEnableOtelMetrics(true)
              .setMeterProvider(provider)
              .setRetrySettings(RetrySettings.newBuilder().setMaxAttempts(3).build())
              .build();
      StorageMetricsContext ctx =
          options.getStorageClientMetrics().createMultiStepContext("ReadObject");
      try (ApiaryUnbufferedReadableByteChannel channel =
          new ApiaryUnbufferedReadableByteChannel(
              new ApiaryReadRequest(
                  new StorageObject().setBucket("bucket").setName("blob"),
                  ImmutableMap.of(),
                  ByteRangeSpec.nullRange()),
              storageClient,
              SettableApiFuture.create(),
              options.createRetrier().withMetricsContext(ctx),
              alg,
              hasher)) {
        read.accept(channel, reader);
      }
      return reader.collectAllMetrics();
    }
  }

  /** Returns a client whose n-th (1-based) HTTP request receives {@code responseForCall}. */
  static Storage mockStorageClient(IntFunction<MockLowLevelHttpResponse> responseForCall) {
    AtomicInteger calls = new AtomicInteger(0);
    HttpTransport transport =
        new HttpTransport() {
          @Override
          protected LowLevelHttpRequest buildRequest(String method, String url) {
            return new MockLowLevelHttpRequest() {
              @Override
              public LowLevelHttpResponse execute() {
                return responseForCall.apply(calls.incrementAndGet());
              }
            };
          }
        };
    return new Storage.Builder(transport, GsonFactory.getDefaultInstance(), null)
        .setApplicationName("test")
        .build();
  }

  static MockLowLevelHttpResponse okResponse(InputStream body) {
    return new MockLowLevelHttpResponse()
        .setStatusCode(200)
        .setContent(body)
        .addHeader("x-goog-generation", "12345");
  }

  private static void assertRetriedThenOkAttempts(
      Collection<MetricData> collected, String errorType, long httpStatus) {
    StorageMetricsContextTest.assertRetriedThenOkAttempts(
        collected,
        StorageMetricsContextTest.expectedRetryAttributes(
            "http", StorageClientMetrics.NETWORK_PATH_CLOUDPATH, "ReadObject", errorType),
        StorageClientMetrics.KEY_HTTP_RESPONSE_STATUS_CODE,
        httpStatus,
        200L);
  }

  private static void assertSingleOkAttempt(Collection<MetricData> collected) {
    StorageMetricsContextTest.assertSingleOkAttempt(
        collected, StorageClientMetrics.KEY_HTTP_RESPONSE_STATUS_CODE, 200L);
  }

  private static void assertMidStreamTerminalErrorRecorded(
      Collection<MetricData> collected, String errorType, long httpStatus) {
    StorageMetricsContextTest.assertMidStreamTerminalErrorRecorded(
        collected, StorageClientMetrics.KEY_HTTP_RESPONSE_STATUS_CODE, errorType, httpStatus);
  }

  private static BasicResultRetryAlgorithm<Object> retryIf(Predicate<Throwable> shouldRetry) {
    return new BasicResultRetryAlgorithm<Object>() {
      @Override
      public boolean shouldRetry(Throwable previousThrowable, Object previousResponse) {
        return shouldRetry.test(previousThrowable);
      }
    };
  }

  private interface ChannelRead {
    void accept(ApiaryUnbufferedReadableByteChannel c, InMemoryMetricReader reader)
        throws IOException;
  }
}

/*
 * Copyright 2025 Google LLC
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

import static com.google.cloud.storage.TestUtils.xxd;
import static com.google.common.truth.Truth.assertThat;
import static org.junit.Assert.assertThrows;

import com.google.api.core.SettableApiFuture;
import com.google.api.gax.retrying.ResultRetryAlgorithm;
import com.google.api.gax.rpc.ApiCallContext;
import com.google.api.gax.rpc.ResponseObserver;
import com.google.api.gax.rpc.ServerStreamingCallable;
import com.google.cloud.NoCredentials;
import com.google.cloud.storage.GrpcUtils.ZeroCopyServerStreamingCallable;
import com.google.cloud.storage.Retrying.Retrier;
import com.google.cloud.storage.it.ChecksummedTestContent;
import com.google.storage.v2.Object;
import com.google.storage.v2.ObjectChecksums;
import com.google.storage.v2.ReadObjectRequest;
import com.google.storage.v2.ReadObjectResponse;
import io.grpc.Status;
import io.opentelemetry.sdk.metrics.SdkMeterProvider;
import io.opentelemetry.sdk.metrics.data.MetricData;
import io.opentelemetry.sdk.testing.exporter.InMemoryMetricReader;
import java.io.IOException;
import java.io.InterruptedIOException;
import java.nio.ByteBuffer;
import java.util.Collection;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.ObjIntConsumer;
import org.junit.Test;

public final class GapicUnbufferedReadableByteChannelTest {

  @Test
  public void ensureResponseAreClosed() throws IOException {
    ChecksummedTestContent testContent =
        ChecksummedTestContent.of(DataGenerator.base64Characters().genBytes(10));

    AtomicBoolean close = new AtomicBoolean(false);

    ResponseContentLifecycleManager<ReadObjectResponse> manager =
        resp -> ResponseContentLifecycleHandle.create(resp, () -> close.compareAndSet(false, true));

    try (GapicUnbufferedReadableByteChannel c =
        new GapicUnbufferedReadableByteChannel(
            SettableApiFuture.create(),
            new ZeroCopyServerStreamingCallable<>(
                new ServerStreamingCallable<ReadObjectRequest, ReadObjectResponse>() {
                  @Override
                  public void call(
                      ReadObjectRequest request,
                      ResponseObserver<ReadObjectResponse> respond,
                      ApiCallContext context) {
                    respond.onStart(TestUtils.nullStreamController());
                    respond.onResponse(
                        ReadObjectResponse.newBuilder()
                            .setChecksummedData(testContent.asChecksummedData())
                            .build());
                    respond.onComplete();
                  }
                },
                manager),
            ReadObjectRequest.getDefaultInstance(),
            Hasher.noop(),
            Retrier.attemptOnce(),
            Retrying.neverRetry())) {

      ByteBuffer buffer = ByteBuffer.allocate(15);
      c.read(buffer);
      assertThat(xxd(buffer)).isEqualTo(xxd(testContent.getBytes()));
      assertThat(close.get()).isTrue();
    }
  }

  @Test
  public void validateCumulativeChecksum_success() throws IOException {
    ChecksummedTestContent testContent =
        ChecksummedTestContent.of(DataGenerator.base64Characters().genBytes(10));

    Object metadata =
        Object.newBuilder()
            .setSize(testContent.length())
            .setChecksums(ObjectChecksums.newBuilder().setCrc32C(testContent.getCrc32c()).build())
            .build();

    ResponseContentLifecycleManager<ReadObjectResponse> manager =
        ResponseContentLifecycleManager.noop();

    try (GapicUnbufferedReadableByteChannel c =
        new GapicUnbufferedReadableByteChannel(
            SettableApiFuture.create(),
            new ZeroCopyServerStreamingCallable<>(
                new ServerStreamingCallable<ReadObjectRequest, ReadObjectResponse>() {
                  @Override
                  public void call(
                      ReadObjectRequest request,
                      ResponseObserver<ReadObjectResponse> respond,
                      ApiCallContext context) {
                    respond.onStart(TestUtils.nullStreamController());
                    respond.onResponse(
                        ReadObjectResponse.newBuilder()
                            .setChecksummedData(testContent.asChecksummedData())
                            .setMetadata(metadata)
                            .build());
                    respond.onComplete();
                  }
                },
                manager),
            ReadObjectRequest.getDefaultInstance(),
            Hasher.defaultHasher(),
            Retrier.attemptOnce(),
            Retrying.neverRetry())) {

      ByteBuffer buffer = ByteBuffer.allocate(15);
      int read = (int) c.read(new ByteBuffer[] {buffer}, 0, 1);
      assertThat(read).isEqualTo(testContent.length());
      assertThat(xxd(buffer)).isEqualTo(xxd(testContent.getBytes()));
    }
  }

  @Test
  public void validateCumulativeChecksum_failure() throws IOException {
    ChecksummedTestContent testContent =
        ChecksummedTestContent.of(DataGenerator.base64Characters().genBytes(10));

    Object metadata =
        Object.newBuilder()
            .setSize(testContent.length())
            .setChecksums(
                ObjectChecksums.newBuilder().setCrc32C(testContent.getCrc32c() + 1).build())
            .build();

    ResponseContentLifecycleManager<ReadObjectResponse> manager =
        ResponseContentLifecycleManager.noop();

    try (GapicUnbufferedReadableByteChannel c =
        new GapicUnbufferedReadableByteChannel(
            SettableApiFuture.create(),
            new ZeroCopyServerStreamingCallable<>(
                new ServerStreamingCallable<ReadObjectRequest, ReadObjectResponse>() {
                  @Override
                  public void call(
                      ReadObjectRequest request,
                      ResponseObserver<ReadObjectResponse> respond,
                      ApiCallContext context) {
                    respond.onStart(TestUtils.nullStreamController());
                    respond.onResponse(
                        ReadObjectResponse.newBuilder()
                            .setChecksummedData(testContent.asChecksummedData())
                            .setMetadata(metadata)
                            .build());
                    respond.onComplete();
                  }
                },
                manager),
            ReadObjectRequest.getDefaultInstance(),
            Hasher.defaultHasher(),
            Retrier.attemptOnce(),
            Retrying.neverRetry())) {

      ByteBuffer buffer = ByteBuffer.allocate(15);
      IOException exception = assertThrows(IOException.class, () -> c.read(buffer));
      assertThat(exception.getCause()).isInstanceOf(StorageException.class);
      assertThat(exception.getCause().getCause())
          .isInstanceOf(UncheckedCumulativeChecksumMismatchException.class);
    }
  }

  @Test
  public void validateCumulativeChecksum_disabled_noFailureOnMismatch() throws IOException {
    ChecksummedTestContent testContent =
        ChecksummedTestContent.of(DataGenerator.base64Characters().genBytes(10));

    Object metadata =
        Object.newBuilder()
            .setSize(testContent.length())
            .setChecksums(
                ObjectChecksums.newBuilder().setCrc32C(testContent.getCrc32c() + 1).build())
            .build();

    ResponseContentLifecycleManager<ReadObjectResponse> manager =
        ResponseContentLifecycleManager.noop();

    try (GapicUnbufferedReadableByteChannel c =
        new GapicUnbufferedReadableByteChannel(
            SettableApiFuture.create(),
            new ZeroCopyServerStreamingCallable<>(
                new ServerStreamingCallable<ReadObjectRequest, ReadObjectResponse>() {
                  @Override
                  public void call(
                      ReadObjectRequest request,
                      ResponseObserver<ReadObjectResponse> respond,
                      ApiCallContext context) {
                    respond.onStart(TestUtils.nullStreamController());
                    respond.onResponse(
                        ReadObjectResponse.newBuilder()
                            .setChecksummedData(testContent.asChecksummedData())
                            .setMetadata(metadata)
                            .build());
                    respond.onComplete();
                  }
                },
                manager),
            ReadObjectRequest.getDefaultInstance(),
            Hasher.noop(),
            Retrier.attemptOnce(),
            Retrying.neverRetry())) {

      ByteBuffer buffer = ByteBuffer.allocate(15);
      int read = (int) c.read(new ByteBuffer[] {buffer}, 0, 1);
      assertThat(read).isEqualTo(testContent.length());
      assertThat(xxd(buffer)).isEqualTo(xxd(testContent.getBytes()));
    }
  }

  public void validateCumulativeChecksum_skippedForRangedRead() throws IOException {
    ChecksummedTestContent testContent =
        ChecksummedTestContent.of(DataGenerator.base64Characters().genBytes(10));

    Object metadata =
        Object.newBuilder()
            .setSize(testContent.length())
            .setChecksums(
                ObjectChecksums.newBuilder().setCrc32C(testContent.getCrc32c() + 1).build())
            .build();

    ResponseContentLifecycleManager<ReadObjectResponse> manager =
        ResponseContentLifecycleManager.noop();

    ReadObjectRequest req = ReadObjectRequest.newBuilder().setReadLimit(5).build();

    try (GapicUnbufferedReadableByteChannel c =
        new GapicUnbufferedReadableByteChannel(
            SettableApiFuture.create(),
            new ZeroCopyServerStreamingCallable<>(
                new ServerStreamingCallable<ReadObjectRequest, ReadObjectResponse>() {
                  @Override
                  public void call(
                      ReadObjectRequest request,
                      ResponseObserver<ReadObjectResponse> respond,
                      ApiCallContext context) {
                    respond.onStart(TestUtils.nullStreamController());
                    respond.onResponse(
                        ReadObjectResponse.newBuilder()
                            .setChecksummedData(testContent.slice(0, 5).asChecksummedData())
                            .setMetadata(metadata)
                            .build());
                    respond.onComplete();
                  }
                },
                manager),
            req,
            Hasher.defaultHasher(),
            Retrier.attemptOnce(),
            Retrying.neverRetry())) {

      ByteBuffer buffer = ByteBuffer.allocate(15);
      int read = (int) c.read(buffer);
      assertThat(read).isEqualTo(5);
      assertThat(xxd(buffer)).isEqualTo(xxd(testContent.slice(0, 5).getBytes()));
    }
  }

  @Test
  public void validateCumulativeChecksum_multipleChunks_success() throws IOException {
    ChecksummedTestContent chunk1 = ChecksummedTestContent.of("abcde".getBytes());
    ChecksummedTestContent chunk2 = ChecksummedTestContent.of("fghij".getBytes());
    ChecksummedTestContent chunk3 = ChecksummedTestContent.of("klmno".getBytes());
    byte[] fullBytes = "abcdefghijklmno".getBytes();
    ChecksummedTestContent fullContent = ChecksummedTestContent.of(fullBytes);

    Object metadata =
        Object.newBuilder()
            .setSize(fullContent.length())
            .setChecksums(ObjectChecksums.newBuilder().setCrc32C(fullContent.getCrc32c()).build())
            .build();

    ResponseContentLifecycleManager<ReadObjectResponse> manager =
        ResponseContentLifecycleManager.noop();

    try (GapicUnbufferedReadableByteChannel c =
        new GapicUnbufferedReadableByteChannel(
            SettableApiFuture.create(),
            new ZeroCopyServerStreamingCallable<>(
                new ServerStreamingCallable<ReadObjectRequest, ReadObjectResponse>() {
                  @Override
                  public void call(
                      ReadObjectRequest request,
                      ResponseObserver<ReadObjectResponse> respond,
                      ApiCallContext context) {
                    respond.onStart(TestUtils.nullStreamController());
                    new Thread(
                            () -> {
                              try {
                                respond.onResponse(
                                    ReadObjectResponse.newBuilder()
                                        .setChecksummedData(chunk1.asChecksummedData())
                                        .build());
                                respond.onResponse(
                                    ReadObjectResponse.newBuilder()
                                        .setChecksummedData(chunk2.asChecksummedData())
                                        .build());
                                respond.onResponse(
                                    ReadObjectResponse.newBuilder()
                                        .setChecksummedData(chunk3.asChecksummedData())
                                        .setMetadata(metadata)
                                        .build());
                                respond.onComplete();
                              } catch (Throwable t) {
                                respond.onError(t);
                              }
                            })
                        .start();
                  }
                },
                manager),
            ReadObjectRequest.getDefaultInstance(),
            Hasher.defaultHasher(),
            Retrier.attemptOnce(),
            Retrying.neverRetry())) {

      ByteBuffer buffer = ByteBuffer.allocate(20);
      int read = (int) c.read(new ByteBuffer[] {buffer}, 0, 1);
      assertThat(read).isEqualTo(15);
      assertThat(xxd(buffer)).isEqualTo(xxd(fullContent.getBytes()));
    }
  }

  @Test
  public void validateCumulativeChecksum_multipleChunks_failure() throws IOException {
    ChecksummedTestContent chunk1 = ChecksummedTestContent.of("abcde".getBytes());
    ChecksummedTestContent chunk2 = ChecksummedTestContent.of("fghij".getBytes());
    ChecksummedTestContent chunk3 = ChecksummedTestContent.of("klmno".getBytes());
    byte[] fullBytes = "abcdefghijklmno".getBytes();
    ChecksummedTestContent fullContent = ChecksummedTestContent.of(fullBytes);

    Object metadata =
        Object.newBuilder()
            .setSize(fullContent.length())
            .setChecksums(
                ObjectChecksums.newBuilder().setCrc32C(fullContent.getCrc32c() + 1).build())
            .build();

    ResponseContentLifecycleManager<ReadObjectResponse> manager =
        ResponseContentLifecycleManager.noop();

    try (GapicUnbufferedReadableByteChannel c =
        new GapicUnbufferedReadableByteChannel(
            SettableApiFuture.create(),
            new ZeroCopyServerStreamingCallable<>(
                new ServerStreamingCallable<ReadObjectRequest, ReadObjectResponse>() {
                  @Override
                  public void call(
                      ReadObjectRequest request,
                      ResponseObserver<ReadObjectResponse> respond,
                      ApiCallContext context) {
                    respond.onStart(TestUtils.nullStreamController());
                    new Thread(
                            () -> {
                              try {
                                respond.onResponse(
                                    ReadObjectResponse.newBuilder()
                                        .setChecksummedData(chunk1.asChecksummedData())
                                        .build());
                                respond.onResponse(
                                    ReadObjectResponse.newBuilder()
                                        .setChecksummedData(chunk2.asChecksummedData())
                                        .build());
                                respond.onResponse(
                                    ReadObjectResponse.newBuilder()
                                        .setChecksummedData(chunk3.asChecksummedData())
                                        .setMetadata(metadata)
                                        .build());
                                respond.onComplete();
                              } catch (Throwable t) {
                                respond.onError(t);
                              }
                            })
                        .start();
                  }
                },
                manager),
            ReadObjectRequest.getDefaultInstance(),
            Hasher.defaultHasher(),
            Retrier.attemptOnce(),
            Retrying.neverRetry())) {

      ByteBuffer buffer = ByteBuffer.allocate(20);
      IOException exception =
          assertThrows(
              IOException.class,
              () -> {
                c.read(new ByteBuffer[] {buffer}, 0, 1);
              });
      assertThat(exception.getCause()).isInstanceOf(StorageException.class);
      assertThat(exception.getCause().getCause())
          .isInstanceOf(UncheckedCumulativeChecksumMismatchException.class);
    }
  }

  @Test
  public void validateCumulativeChecksum_metadataMissingCrc32c_skipped() throws IOException {
    ChecksummedTestContent testContent =
        ChecksummedTestContent.of(DataGenerator.base64Characters().genBytes(10));

    Object metadata =
        Object.newBuilder()
            .setSize(testContent.length())
            .setChecksums(ObjectChecksums.newBuilder().build())
            .build();

    ResponseContentLifecycleManager<ReadObjectResponse> manager =
        ResponseContentLifecycleManager.noop();

    try (GapicUnbufferedReadableByteChannel c =
        new GapicUnbufferedReadableByteChannel(
            SettableApiFuture.create(),
            new ZeroCopyServerStreamingCallable<>(
                new ServerStreamingCallable<ReadObjectRequest, ReadObjectResponse>() {
                  @Override
                  public void call(
                      ReadObjectRequest request,
                      ResponseObserver<ReadObjectResponse> respond,
                      ApiCallContext context) {
                    respond.onStart(TestUtils.nullStreamController());
                    respond.onResponse(
                        ReadObjectResponse.newBuilder()
                            .setChecksummedData(testContent.asChecksummedData())
                            .setMetadata(metadata)
                            .build());
                    respond.onComplete();
                  }
                },
                manager),
            ReadObjectRequest.getDefaultInstance(),
            Hasher.defaultHasher(),
            Retrier.attemptOnce(),
            Retrying.neverRetry())) {

      ByteBuffer buffer = ByteBuffer.allocate(15);
      int read = (int) c.read(buffer);
      assertThat(read).isEqualTo(10);
    }
  }

  @Test
  public void validateCumulativeChecksum_nonZeroOffset_skipped() throws IOException {
    ChecksummedTestContent testContent =
        ChecksummedTestContent.of(DataGenerator.base64Characters().genBytes(10));

    Object metadata =
        Object.newBuilder()
            .setSize(testContent.length())
            .setChecksums(
                ObjectChecksums.newBuilder().setCrc32C(testContent.getCrc32c() + 1).build())
            .build();

    ResponseContentLifecycleManager<ReadObjectResponse> manager =
        ResponseContentLifecycleManager.noop();

    ReadObjectRequest req = ReadObjectRequest.newBuilder().setReadOffset(5).build();

    try (GapicUnbufferedReadableByteChannel c =
        new GapicUnbufferedReadableByteChannel(
            SettableApiFuture.create(),
            new ZeroCopyServerStreamingCallable<>(
                new ServerStreamingCallable<ReadObjectRequest, ReadObjectResponse>() {
                  @Override
                  public void call(
                      ReadObjectRequest request,
                      ResponseObserver<ReadObjectResponse> respond,
                      ApiCallContext context) {
                    respond.onStart(TestUtils.nullStreamController());
                    respond.onResponse(
                        ReadObjectResponse.newBuilder()
                            .setChecksummedData(testContent.slice(5, 5).asChecksummedData())
                            .setMetadata(metadata)
                            .build());
                    respond.onComplete();
                  }
                },
                manager),
            req,
            Hasher.defaultHasher(),
            Retrier.attemptOnce(),
            Retrying.neverRetry())) {

      ByteBuffer buffer = ByteBuffer.allocate(15);
      int read = (int) c.read(buffer);
      assertThat(read).isEqualTo(5);
    }
  }

  @Test
  public void validateCumulativeChecksum_zeroByteObject_success() throws IOException {
    Object metadata =
        Object.newBuilder()
            .setSize(0)
            .setChecksums(ObjectChecksums.newBuilder().setCrc32C(0).build())
            .build();

    ResponseContentLifecycleManager<ReadObjectResponse> manager =
        ResponseContentLifecycleManager.noop();

    try (GapicUnbufferedReadableByteChannel c =
        new GapicUnbufferedReadableByteChannel(
            SettableApiFuture.create(),
            new ZeroCopyServerStreamingCallable<>(
                new ServerStreamingCallable<ReadObjectRequest, ReadObjectResponse>() {
                  @Override
                  public void call(
                      ReadObjectRequest request,
                      ResponseObserver<ReadObjectResponse> respond,
                      ApiCallContext context) {
                    respond.onStart(TestUtils.nullStreamController());
                    respond.onResponse(
                        ReadObjectResponse.newBuilder().setMetadata(metadata).build());
                    respond.onComplete();
                  }
                },
                manager),
            ReadObjectRequest.getDefaultInstance(),
            Hasher.defaultHasher(),
            Retrier.attemptOnce(),
            Retrying.neverRetry())) {

      ByteBuffer buffer = ByteBuffer.allocate(15);
      int read = (int) c.read(buffer);
      assertThat(read).isEqualTo(0);
      assertThat(c.read(buffer)).isEqualTo(-1);
    }
  }

  @Test
  public void midStreamError_retried_recordsRetryAndErrorMetrics() throws IOException {
    assertRetriedThenOkAttempts(
        readWithMidStreamError(
            Status.UNAVAILABLE.asRuntimeException(), Retrying.alwaysRetry(), true),
        StorageErrorTypeMapper.STATUS_UNAVAILABLE,
        "UNAVAILABLE");
  }

  @Test
  public void midStreamIoException_retried_recordsRetryAndErrorMetrics() throws IOException {
    assertRetriedThenOkAttempts(
        readWithMidStreamError(new IOException("connection reset"), Retrying.alwaysRetry(), true),
        StorageErrorTypeMapper.STATUS_CONNECTION_ERROR,
        "UNKNOWN");
  }

  @Test
  public void streamOpenError_retried_recordsFailedAndOkAttempts() throws IOException {
    ChecksummedTestContent content = ChecksummedTestContent.of(new byte[10]);
    Collection<MetricData> collected =
        readWithMetrics(
            Hasher.noop(),
            Retrying.alwaysRetry(),
            (respond, call) -> {
              if (call == 1) {
                respond.onError(Status.UNAVAILABLE.asRuntimeException());
              } else {
                respond.onResponse(response(content));
                respond.onComplete();
              }
            },
            c -> assertThat(c.read(ByteBuffer.allocate(20))).isEqualTo(10));
    assertRetriedThenOkAttempts(
        collected, StorageErrorTypeMapper.STATUS_UNAVAILABLE, "UNAVAILABLE");
  }

  @Test
  public void partialReadClosedBeforeEof_recordsSingleOkAttempt() throws IOException {
    ChecksummedTestContent content = ChecksummedTestContent.of(new byte[10]);
    Collection<MetricData> collected =
        readWithMetrics(
            Hasher.noop(),
            Retrying.neverRetry(),
            (respond, call) -> respond.onResponse(response(content)),
            c -> assertThat(c.read(ByteBuffer.allocate(5))).isEqualTo(5));
    StorageMetricsContextTest.assertSingleOkAttempt(
        collected, StorageClientMetrics.KEY_RPC_RESPONSE_STATUS_CODE, "OK");
  }

  @Test
  public void midStreamInterrupt_recordsErrorWithoutRetry() throws IOException {
    ChecksummedTestContent content = ChecksummedTestContent.of(new byte[10]);
    Collection<MetricData> collected =
        readWithMetrics(
            Hasher.noop(),
            Retrying.neverRetry(),
            (respond, call) -> respond.onResponse(response(content)),
            c -> {
              assertThat(c.read(ByteBuffer.allocate(10))).isEqualTo(10);
              Thread.currentThread().interrupt();
              try {
                assertThrows(InterruptedIOException.class, () -> c.read(ByteBuffer.allocate(10)));
              } finally {
                Thread.interrupted();
              }
            });
    assertMidStreamTerminalErrorRecorded(
        collected, StorageErrorTypeMapper.STATUS_CONNECTION_ERROR, "UNKNOWN");
  }

  @Test
  public void midStreamError_notRetryable_recordsErrorWithoutRetry() throws IOException {
    assertMidStreamTerminalErrorRecorded(
        readWithMidStreamError(
            Status.PERMISSION_DENIED.asRuntimeException(), Retrying.neverRetry(), false),
        "PERMISSION_DENIED",
        "PERMISSION_DENIED");
  }

  @Test
  public void midStreamGenerationMismatch_notRetryable_recordsFailedPreconditionError()
      throws IOException {
    ChecksummedTestContent content = ChecksummedTestContent.of(new byte[5]);
    Collection<MetricData> collected =
        readWithMetrics(
            Hasher.noop(),
            Retrying.neverRetry(),
            (respond, call) -> {
              respond.onResponse(
                  response(content).toBuilder()
                      .setMetadata(Object.newBuilder().setGeneration(1L))
                      .build());
              respond.onResponse(
                  response(content).toBuilder()
                      .setMetadata(Object.newBuilder().setGeneration(2L))
                      .build());
            },
            c -> assertThrows(IOException.class, () -> c.read(ByteBuffer.allocate(10))));
    assertMidStreamTerminalErrorRecorded(collected, "FAILED_PRECONDITION", "UNKNOWN");
  }

  @Test
  public void validateCumulativeChecksum_eofMismatch_recordsErrorWithoutRetry() throws IOException {
    ChecksummedTestContent content =
        ChecksummedTestContent.of(DataGenerator.base64Characters().genBytes(10));
    Object metadata =
        Object.newBuilder()
            .setSize(content.length())
            .setChecksums(ObjectChecksums.newBuilder().setCrc32C(content.getCrc32c() + 1).build())
            .build();
    Collection<MetricData> collected =
        readWithMetrics(
            Hasher.defaultHasher(),
            Retrying.neverRetry(),
            (respond, call) -> {
              respond.onResponse(response(content).toBuilder().setMetadata(metadata).build());
              respond.onComplete();
            },
            c -> {
              IOException e =
                  assertThrows(IOException.class, () -> c.read(ByteBuffer.allocate(20)));
              assertThat(e.getCause().getCause())
                  .isInstanceOf(UncheckedCumulativeChecksumMismatchException.class);
            });
    assertMidStreamTerminalErrorRecorded(
        collected, StorageErrorTypeMapper.STATUS_CHECKSUM_MISMATCH, "DATA_LOSS");
  }

  private static Collection<MetricData> readWithMidStreamError(
      Throwable firstError, ResultRetryAlgorithm<?> alg, boolean expectSuccess) throws IOException {
    ChecksummedTestContent content = ChecksummedTestContent.of(new byte[5]);
    return readWithMetrics(
        Hasher.noop(),
        alg,
        (respond, call) -> {
          respond.onResponse(response(content));
          if (call == 1) {
            respond.onError(firstError);
          } else {
            respond.onComplete();
          }
        },
        c -> {
          ByteBuffer buffer = ByteBuffer.allocate(20);
          if (expectSuccess) {
            assertThat(c.read(buffer)).isEqualTo(10);
          } else {
            assertThrows(IOException.class, () -> c.read(buffer));
          }
        });
  }

  /** Reads from a channel whose {@code server} handles the n-th (1-based) {@code ReadObject}. */
  private static Collection<MetricData> readWithMetrics(
      Hasher hasher,
      ResultRetryAlgorithm<?> alg,
      ObjIntConsumer<ResponseObserver<ReadObjectResponse>> server,
      ChannelRead read)
      throws IOException {
    InMemoryMetricReader reader = InMemoryMetricReader.create();
    AtomicInteger calls = new AtomicInteger(0);
    try (SdkMeterProvider provider =
        SdkMeterProvider.builder().registerMetricReader(reader).build()) {
      GrpcStorageOptions options =
          StorageOptions.grpc()
              .setProjectId("test-project")
              .setCredentials(NoCredentials.getInstance())
              .setEnableOtelMetrics(true)
              .setEnableGrpcClientMetrics(false)
              .setMeterProvider(provider)
              .build();
      StorageMetricsContext ctx =
          options.getStorageClientMetrics().createMultiStepContext("ReadObject");
      ctx.setNetworkPath(StorageClientMetrics.NETWORK_PATH_DIRECTPATH);
      try (GapicUnbufferedReadableByteChannel c =
          new GapicUnbufferedReadableByteChannel(
              SettableApiFuture.create(),
              new ZeroCopyServerStreamingCallable<>(
                  new ServerStreamingCallable<ReadObjectRequest, ReadObjectResponse>() {
                    @Override
                    public void call(
                        ReadObjectRequest request,
                        ResponseObserver<ReadObjectResponse> respond,
                        ApiCallContext context) {
                      respond.onStart(TestUtils.nullStreamController());
                      server.accept(respond, calls.incrementAndGet());
                    }
                  },
                  ResponseContentLifecycleManager.noop()),
              ReadObjectRequest.getDefaultInstance(),
              hasher,
              options.createRetrier().withMetricsContext(ctx),
              alg)) {
        read.accept(c);
      }
      return reader.collectAllMetrics();
    }
  }

  private static ReadObjectResponse response(ChecksummedTestContent content) {
    return ReadObjectResponse.newBuilder().setChecksummedData(content.asChecksummedData()).build();
  }

  private static void assertRetriedThenOkAttempts(
      Collection<MetricData> collected, String errorType, String rpcStatus) {
    StorageMetricsContextTest.assertRetriedThenOkAttempts(
        collected,
        StorageMetricsContextTest.expectedRetryAttributes(
            "grpc", StorageClientMetrics.NETWORK_PATH_DIRECTPATH, "ReadObject", errorType),
        StorageClientMetrics.KEY_RPC_RESPONSE_STATUS_CODE,
        rpcStatus,
        "OK");
  }

  private static void assertMidStreamTerminalErrorRecorded(
      Collection<MetricData> collected, String errorType, String rpcStatus) {
    StorageMetricsContextTest.assertMidStreamTerminalErrorRecorded(
        collected, StorageClientMetrics.KEY_RPC_RESPONSE_STATUS_CODE, errorType, rpcStatus);
  }

  private interface ChannelRead {
    void accept(GapicUnbufferedReadableByteChannel c) throws IOException;
  }
}

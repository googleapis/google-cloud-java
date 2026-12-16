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
import com.google.api.gax.grpc.GrpcStatusCode;
import com.google.api.gax.retrying.ResultRetryAlgorithm;
import com.google.api.gax.retrying.RetrySettings;
import com.google.api.gax.rpc.ApiCallContext;
import com.google.api.gax.rpc.ApiExceptionFactory;
import com.google.api.gax.rpc.ResponseObserver;
import com.google.api.gax.rpc.ServerStreamingCallable;
import com.google.api.gax.rpc.StreamController;
import com.google.api.gax.rpc.Watchdog;
import com.google.api.gax.rpc.WatchdogTimeoutException;
import com.google.cloud.NoCredentials;
import com.google.cloud.storage.GrpcUtils.ZeroCopyServerStreamingCallable;
import com.google.cloud.storage.Retrying.Retrier;
import com.google.cloud.storage.it.ChecksummedTestContent;
import com.google.common.base.Throwables;
import com.google.storage.v2.Object;
import com.google.storage.v2.ObjectChecksums;
import com.google.storage.v2.ReadObjectRequest;
import com.google.storage.v2.ReadObjectResponse;
import io.grpc.Status;
import io.opentelemetry.context.Scope;
import io.opentelemetry.sdk.metrics.SdkMeterProvider;
import io.opentelemetry.sdk.metrics.data.MetricData;
import io.opentelemetry.sdk.testing.exporter.InMemoryMetricReader;
import java.io.IOException;
import java.io.InterruptedIOException;
import java.nio.ByteBuffer;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.CancellationException;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;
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
            Status.UNAVAILABLE.asRuntimeException(),
            Retrying.alwaysRetry(),
            /* expectSuccess= */ true),
        StorageErrorTypeMapper.STATUS_UNAVAILABLE,
        "UNAVAILABLE");
  }

  @Test
  public void midStreamIoException_retried_recordsRetryAndErrorMetrics() throws IOException {
    assertRetriedThenOkAttempts(
        readWithMidStreamError(
            new IOException("connection reset"), Retrying.alwaysRetry(), /* expectSuccess= */ true),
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
            (c, reader) -> assertThat(c.read(ByteBuffer.allocate(20))).isEqualTo(10));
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
            (c, reader) -> assertThat(c.read(ByteBuffer.allocate(5))).isEqualTo(5));
    assertSingleOkAttempt(collected);
  }

  @Test
  public void readToEof_recordsOkAttemptAtEofOnce() throws IOException {
    ChecksummedTestContent content = ChecksummedTestContent.of(new byte[10]);
    Collection<MetricData> collected =
        readWithMetrics(
            Hasher.noop(),
            Retrying.neverRetry(),
            (respond, call) -> {
              respond.onResponse(response(content));
              respond.onComplete();
            },
            (c, reader) -> {
              assertThat(c.read(ByteBuffer.allocate(20))).isEqualTo(10);
              assertSingleOkAttempt(reader.collectAllMetrics());
              assertThat(c.read(ByteBuffer.allocate(20))).isEqualTo(-1);
            });
    assertSingleOkAttempt(collected);
  }

  @Test
  public void streamOpenError_notRetried_recordsNoOkAttemptOnClose() throws IOException {
    Collection<MetricData> collected =
        readWithMetrics(
            Hasher.noop(),
            Retrying.neverRetry(),
            (respond, call) -> respond.onError(Status.PERMISSION_DENIED.asRuntimeException()),
            (c, reader) ->
                assertThrows(StorageException.class, () -> c.read(ByteBuffer.allocate(5))));
    assertMidStreamTerminalErrorRecorded(collected, "PERMISSION_DENIED", "PERMISSION_DENIED");
  }

  @Test
  public void partialReadClosedWithQueuedError_recordsFailedAttempt() throws IOException {
    ChecksummedTestContent content = ChecksummedTestContent.of(new byte[10]);
    Collection<MetricData> collected =
        readWithMetrics(
            Hasher.noop(),
            Retrying.neverRetry(),
            (respond, call) -> {
              respond.onResponse(response(content));
              respond.onError(Status.PERMISSION_DENIED.asRuntimeException());
            },
            (c, reader) -> assertThat(c.read(ByteBuffer.allocate(5))).isEqualTo(5));
    assertMidStreamTerminalErrorRecorded(collected, "PERMISSION_DENIED", "PERMISSION_DENIED");
  }

  @Test
  public void partialReadClosedWithQueuedEofThenOutOfRange_recordsSingleOkAttempt()
      throws IOException {
    ChecksummedTestContent content = ChecksummedTestContent.of(new byte[10]);
    AtomicReference<ResponseObserver<ReadObjectResponse>> server = new AtomicReference<>();
    Collection<MetricData> collected =
        readWithMetrics(
            Hasher.noop(),
            Retrying.neverRetry(),
            (respond, call) -> {
              respond.onResponse(response(content));
              server.set(respond);
            },
            (c, reader) -> {
              assertThat(c.read(ByteBuffer.allocate(5))).isEqualTo(5);
              // Queues EOF followed by the OutOfRangeException while the reader holds leftovers.
              server
                  .get()
                  .onError(
                      ApiExceptionFactory.createException(
                          Status.OUT_OF_RANGE.asRuntimeException(),
                          GrpcStatusCode.of(Status.Code.OUT_OF_RANGE),
                          /* retryable= */ false));
            });
    assertSingleOkAttempt(collected);
  }

  @Test
  public void partialReadCloseInterrupted_recordsCancelledAttempt() throws IOException {
    ChecksummedTestContent content = ChecksummedTestContent.of(new byte[10]);
    Collection<MetricData> collected =
        readWithMetrics(
            Hasher.noop(),
            Retrying.neverRetry(),
            (respond, call) -> respond.onResponse(response(content)),
            (c, reader) -> {
              assertThat(c.read(ByteBuffer.allocate(5))).isEqualTo(5);
              Thread.currentThread().interrupt();
              try {
                InterruptedIOException e = assertThrows(InterruptedIOException.class, c::close);
                assertThat(e).hasCauseThat().isInstanceOf(InterruptedException.class);
              } finally {
                Thread.interrupted();
              }
            });
    assertMidStreamTerminalErrorRecorded(
        collected, StorageErrorTypeMapper.STATUS_CANCELLED, "UNKNOWN");
  }

  @Test
  public void midStreamInterrupt_recordsErrorWithoutRetry() throws IOException {
    ChecksummedTestContent content = ChecksummedTestContent.of(new byte[10]);
    Collection<MetricData> collected =
        readWithMetrics(
            Hasher.noop(),
            Retrying.neverRetry(),
            (respond, call) -> respond.onResponse(response(content)),
            (c, reader) -> {
              assertThat(c.read(ByteBuffer.allocate(10))).isEqualTo(10);
              Thread.currentThread().interrupt();
              try {
                assertThrows(InterruptedIOException.class, () -> c.read(ByteBuffer.allocate(10)));
              } finally {
                Thread.interrupted();
              }
            });
    assertMidStreamTerminalErrorRecorded(
        collected, StorageErrorTypeMapper.STATUS_CANCELLED, "UNKNOWN");
  }

  @Test
  public void midStreamError_notRetryable_recordsErrorWithoutRetry() throws IOException {
    assertMidStreamTerminalErrorRecorded(
        readWithMidStreamError(
            Status.PERMISSION_DENIED.asRuntimeException(),
            Retrying.neverRetry(),
            /* expectSuccess= */ false),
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
            (c, reader) -> {
              IOException e =
                  assertThrows(IOException.class, () -> c.read(ByteBuffer.allocate(10)));
              assertThat(e).hasMessageThat().contains("Mismatch Generation");
              assertThat(e).hasCauseThat().isInstanceOf(StorageException.class);
            });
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
            (c, reader) -> {
              IOException e =
                  assertThrows(IOException.class, () -> c.read(ByteBuffer.allocate(20)));
              assertThat(e).hasCauseThat().isInstanceOf(StorageException.class);
              assertThat(e.getCause())
                  .hasCauseThat()
                  .isInstanceOf(UncheckedCumulativeChecksumMismatchException.class);
            });
    assertMidStreamTerminalErrorRecorded(
        collected, StorageErrorTypeMapper.STATUS_CHECKSUM_MISMATCH, "DATA_LOSS");
  }

  @Test
  public void read_watchdogTimeout_notifiesWatchdogScopeSynchronously() throws IOException {
    TestApiClock fakeClock = TestApiClock.of(1_000_000_000L, ns -> ns);
    ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
    List<Boolean> watchdogResults = new ArrayList<>();
    try (Watchdog watchdog = Watchdog.createDuration(fakeClock, Duration.ofHours(1), scheduler);
        GapicUnbufferedReadableByteChannel c =
            newReadChannel(
                respond -> {
                  ResponseObserver<ReadObjectResponse> watched =
                      watchdog.watchDuration(respond, Duration.ofSeconds(1), Duration.ofSeconds(2));
                  watched.onStart(
                      onCancelStreamController(
                          () -> {
                            try (Scope ignore =
                                StorageMetricsContext.enterWatchdogScope(watchdogResults::add)) {
                              watched.onError(new CancellationException("cancelled by watchdog"));
                            }
                          }));
                  fakeClock.advance(Duration.ofMillis(1500));
                  watchdog.run();
                })) {
      StorageException se =
          assertThrows(StorageException.class, () -> c.read(ByteBuffer.allocate(16)));
      assertThat(se.getCause()).isInstanceOf(WatchdogTimeoutException.class);
      assertThat(watchdogResults).containsExactly(true);
    } finally {
      scheduler.shutdownNow();
    }
  }

  @Test
  public void read_midStreamWatchdogTimeout_notifiesWatchdogScopeBeforeQueueOffer()
      throws Exception {
    ReadObjectResponse response =
        response(ChecksummedTestContent.of(DataGenerator.base64Characters().genBytes(10)));
    TestApiClock fakeClock = TestApiClock.of(1_000_000_000L, ns -> ns);
    ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
    List<Boolean> watchdogResults = new ArrayList<>();
    CountDownLatch notified = new CountDownLatch(1);
    AtomicReference<ResponseObserver<ReadObjectResponse>> watchedRef = new AtomicReference<>();
    AtomicInteger calls = new AtomicInteger(0);
    try (Watchdog watchdog = Watchdog.createDuration(fakeClock, Duration.ofHours(1), scheduler);
        GapicUnbufferedReadableByteChannel c =
            newReadChannel(
                respond -> {
                  if (calls.incrementAndGet() > 1) {
                    respond.onStart(TestUtils.nullStreamController());
                    respond.onResponse(response);
                    respond.onComplete();
                    return;
                  }
                  AtomicBoolean cancelled = new AtomicBoolean(false);
                  ResponseObserver<ReadObjectResponse> watched =
                      watchdog.watchDuration(respond, Duration.ofSeconds(1), Duration.ofSeconds(2));
                  watchedRef.set(watched);
                  watched.onStart(
                      onCancelStreamController(
                          () -> {
                            // The retry cancels the stream again; real gRPC ignores repeat cancels.
                            if (cancelled.compareAndSet(false, true)) {
                              try (Scope ignore =
                                  StorageMetricsContext.enterWatchdogScope(
                                      result -> {
                                        watchdogResults.add(result);
                                        notified.countDown();
                                      })) {
                                watched.onError(new CancellationException("cancelled by watchdog"));
                              }
                            }
                          }));
                  watched.onResponse(response);
                })) {
      // Consume the initial response so the observer's open future is resolved.
      assertThat(c.read(ByteBuffer.allocate(10))).isEqualTo(10);

      // Fill the 2-slot queue so onErrorImpl's queue.offer(t) blocks until drained.
      ResponseObserver<ReadObjectResponse> watched = watchedRef.get();
      watched.onResponse(response);
      watched.onResponse(response);

      fakeClock.advance(Duration.ofMillis(1500));
      Future<?> watchdogRun = scheduler.submit(watchdog);
      try {
        // notifyWatchdogResult(true) must fire while queue.offer(t) is still blocked.
        assertThat(notified.await(5, TimeUnit.SECONDS)).isTrue();
        assertThat(watchdogRun.isDone()).isFalse();

        // Drain the 2 queued responses so queue.offer(t) completes.
        assertThat(c.read(ByteBuffer.allocate(20))).isEqualTo(20);
        watchdogRun.get(5, TimeUnit.SECONDS);
      } finally {
        watchdogRun.cancel(true);
      }

      // Reading the queued WatchdogTimeoutException triggers a mid-stream retry.
      assertThat(c.read(ByteBuffer.allocate(10))).isEqualTo(10);
      assertThat(calls.get()).isEqualTo(2);
      assertThat(watchdogResults).containsExactly(true);
    } finally {
      scheduler.shutdownNow();
    }
  }

  @Test
  public void read_nonWatchdogCancellation_notifiesWatchdogScopeWithFalse() throws IOException {
    List<Boolean> watchdogResults = new ArrayList<>();
    try (GapicUnbufferedReadableByteChannel c =
        newReadChannel(
            respond -> {
              respond.onStart(TestUtils.nullStreamController());
              try (Scope ignore = StorageMetricsContext.enterWatchdogScope(watchdogResults::add)) {
                respond.onError(new CancellationException("user cancelled"));
              }
            })) {
      StorageException se =
          assertThrows(StorageException.class, () -> c.read(ByteBuffer.allocate(16)));
      assertThat(se.getCause()).isInstanceOf(CancellationException.class);
      assertThat(watchdogResults).containsExactly(false);
    }
  }

  @Test
  public void close_openChannel_notifiesWatchdogScopeWithFalse() throws IOException {
    ChecksummedTestContent testContent =
        ChecksummedTestContent.of(DataGenerator.base64Characters().genBytes(10));
    List<Boolean> watchdogResults = new ArrayList<>();
    try (GapicUnbufferedReadableByteChannel c =
        newReadChannel(
            respond -> {
              respond.onStart(
                  onCancelStreamController(
                      () -> {
                        try (Scope ignore =
                            StorageMetricsContext.enterWatchdogScope(watchdogResults::add)) {
                          respond.onError(new CancellationException("User cancelled stream"));
                        }
                      }));
              respond.onResponse(response(testContent));
            })) {
      assertThat(c.read(ByteBuffer.allocate(10))).isEqualTo(10);
      c.close();
      assertThat(watchdogResults).containsExactly(false);
    }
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
        (c, reader) -> {
          ByteBuffer buffer = ByteBuffer.allocate(20);
          if (expectSuccess) {
            assertThat(c.read(buffer)).isEqualTo(10);
          } else {
            IOException e = assertThrows(IOException.class, () -> c.read(buffer));
            assertThat(Throwables.getCausalChain(e)).contains(firstError);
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
              .setRetrySettings(RetrySettings.newBuilder().setMaxAttempts(3).build())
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
        read.accept(c, reader);
      }
      return reader.collectAllMetrics();
    }
  }

  private static ReadObjectResponse response(ChecksummedTestContent content) {
    return ReadObjectResponse.newBuilder().setChecksummedData(content.asChecksummedData()).build();
  }

  private static GapicUnbufferedReadableByteChannel newReadChannel(
      Consumer<ResponseObserver<ReadObjectResponse>> server) {
    return new GapicUnbufferedReadableByteChannel(
        SettableApiFuture.create(),
        new ZeroCopyServerStreamingCallable<>(
            new ServerStreamingCallable<ReadObjectRequest, ReadObjectResponse>() {
              @Override
              public void call(
                  ReadObjectRequest request,
                  ResponseObserver<ReadObjectResponse> respond,
                  ApiCallContext context) {
                server.accept(respond);
              }
            },
            ResponseContentLifecycleManager.noop()),
        ReadObjectRequest.getDefaultInstance(),
        Hasher.noop(),
        Retrier.attemptOnce(),
        Retrying.neverRetry());
  }

  private static StreamController onCancelStreamController(Runnable onCancel) {
    return new TestUtils.NullStreamController() {
      @Override
      public void cancel() {
        onCancel.run();
      }
    };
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

  private static void assertSingleOkAttempt(Collection<MetricData> collected) {
    StorageMetricsContextTest.assertSingleOkAttempt(
        collected, StorageClientMetrics.KEY_RPC_RESPONSE_STATUS_CODE, "OK");
  }

  private static void assertMidStreamTerminalErrorRecorded(
      Collection<MetricData> collected, String errorType, String rpcStatus) {
    StorageMetricsContextTest.assertMidStreamTerminalErrorRecorded(
        collected, StorageClientMetrics.KEY_RPC_RESPONSE_STATUS_CODE, errorType, rpcStatus);
  }

  private interface ChannelRead {
    void accept(GapicUnbufferedReadableByteChannel c, InMemoryMetricReader reader)
        throws IOException;
  }
}

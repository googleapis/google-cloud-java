/*
 * Copyright 2019 Google LLC
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.google.cloud.spanner;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import com.google.api.gax.grpc.GrpcTransportChannel;
import com.google.api.gax.grpc.testing.LocalChannelProvider;
import com.google.api.gax.retrying.RetrySettings;
import com.google.api.gax.rpc.FixedTransportChannelProvider;
import com.google.cloud.NoCredentials;
import com.google.cloud.spanner.MockSpannerServiceImpl.SimulatedExecutionTime;
import com.google.cloud.spanner.MockSpannerServiceImpl.StatementResult;
import com.google.protobuf.ListValue;
import com.google.rpc.RetryInfo;
import com.google.spanner.v1.BeginTransactionRequest;
import com.google.spanner.v1.CommitRequest;
import com.google.spanner.v1.ExecuteSqlRequest;
import com.google.spanner.v1.ResultSetMetadata;
import com.google.spanner.v1.RollbackRequest;
import com.google.spanner.v1.SpannerGrpc;
import com.google.spanner.v1.StructType;
import com.google.spanner.v1.StructType.Field;
import com.google.spanner.v1.TypeCode;
import io.grpc.CallOptions;
import io.grpc.Channel;
import io.grpc.ClientCall;
import io.grpc.ClientInterceptor;
import io.grpc.Deadline;
import io.grpc.ManagedChannel;
import io.grpc.Metadata;
import io.grpc.MethodDescriptor;
import io.grpc.Server;
import io.grpc.Status;
import io.grpc.StatusRuntimeException;
import io.grpc.inprocess.InProcessChannelBuilder;
import io.grpc.inprocess.InProcessServerBuilder;
import io.grpc.protobuf.ProtoUtils;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import org.jspecify.annotations.Nullable;
import org.junit.AfterClass;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.JUnit4;

@RunWith(JUnit4.class)
public class SpannerGaxRetryTest {
  private static final DatabaseId DATABASE_ID =
      DatabaseId.of("[PROJECT]", "[INSTANCE]", "[DATABASE]");
  private static final Statement SELECT1AND2 =
      Statement.of("SELECT 1 AS COL1 UNION ALL SELECT 2 AS COL1");
  private static final ResultSetMetadata SELECT1AND2_METADATA =
      ResultSetMetadata.newBuilder()
          .setRowType(
              StructType.newBuilder()
                  .addFields(
                      Field.newBuilder()
                          .setName("COL1")
                          .setType(
                              com.google.spanner.v1.Type.newBuilder()
                                  .setCode(TypeCode.INT64)
                                  .build())
                          .build())
                  .build())
          .build();
  private static final com.google.spanner.v1.ResultSet SELECT1AND2_RESULTSET =
      com.google.spanner.v1.ResultSet.newBuilder()
          .addRows(
              ListValue.newBuilder()
                  .addValues(com.google.protobuf.Value.newBuilder().setStringValue("1").build())
                  .build())
          .addRows(
              ListValue.newBuilder()
                  .addValues(com.google.protobuf.Value.newBuilder().setStringValue("2").build())
                  .build())
          .setMetadata(SELECT1AND2_METADATA)
          .build();
  private static final Statement UPDATE_STATEMENT =
      Statement.of("UPDATE FOO SET BAR=1 WHERE BAZ=2");
  private static final long UPDATE_COUNT = 1L;
  // Distinctly shorter than SpannerStubSettings defaults (30s unary / 3600s streaming) so tests
  // can verify custom timeout settings are applied to gRPC CallOptions without sleeping.
  private static final Duration CONFIGURED_RPC_TIMEOUT = Duration.ofSeconds(10L);
  private static final StatusRuntimeException UNAVAILABLE =
      Status.UNAVAILABLE.withDescription("Retryable test exception.").asRuntimeException();
  private static final StatusRuntimeException DEADLINE_EXCEEDED =
      Status.DEADLINE_EXCEEDED
          .withDescription("Non-retryable deadline test exception.")
          .asRuntimeException();
  private static final StatusRuntimeException RESOURCE_EXHAUSTED_NON_RETRYABLE =
      Status.RESOURCE_EXHAUSTED
          .withDescription("Non-retryable test exception.")
          .asRuntimeException();
  private static final StatusRuntimeException RESOURCE_EXHAUSTED_RETRYABLE =
      Status.RESOURCE_EXHAUSTED
          .withDescription("Retryable test exception.")
          .asRuntimeException(createRetryInfo());
  private static final StatusRuntimeException FAILED_PRECONDITION =
      Status.FAILED_PRECONDITION
          .withDescription("Non-retryable test exception.")
          .asRuntimeException();

  private static MockSpannerServiceImpl mockSpanner;
  private static Server server;
  private static Spanner spanner;
  private static DatabaseClient client;

  private static CallRecordingInterceptor callRecordingInterceptor;
  private static ManagedChannel timeoutChannel;
  private static Spanner spannerWithTimeout;
  private static DatabaseClient clientWithTimeout;

  private static final class RecordedCall {
    private final String fullMethodName;
    private final @Nullable Long remainingDeadlineMillis;

    private RecordedCall(String fullMethodName, @Nullable Long remainingDeadlineMillis) {
      this.fullMethodName = fullMethodName;
      this.remainingDeadlineMillis = remainingDeadlineMillis;
    }
  }

  /**
   * Records every RPC method and gRPC {@link Deadline} attached by GAX on the timeout client's
   * channel so tests can verify exact attempt counts and configured timeout propagation without
   * sleeps.
   */
  private static final class CallRecordingInterceptor implements ClientInterceptor {
    private final List<RecordedCall> recordedCalls =
        Collections.synchronizedList(new ArrayList<>());

    void reset() {
      recordedCalls.clear();
    }

    List<RecordedCall> getRecordedCalls() {
      synchronized (recordedCalls) {
        return new ArrayList<>(recordedCalls);
      }
    }

    @Override
    public <ReqT, RespT> ClientCall<ReqT, RespT> interceptCall(
        MethodDescriptor<ReqT, RespT> method, CallOptions callOptions, Channel next) {
      Deadline deadline = callOptions.getDeadline();
      Long remainingMillis =
          deadline == null ? null : deadline.timeRemaining(TimeUnit.MILLISECONDS);
      recordedCalls.add(new RecordedCall(method.getFullMethodName(), remainingMillis));
      return next.newCall(method, callOptions);
    }
  }

  @BeforeClass
  public static void startStaticServer() throws Exception {
    mockSpanner = new MockSpannerServiceImpl();
    mockSpanner.setAbortProbability(0.0D); // We don't want any unpredictable aborted transactions.
    mockSpanner.putStatementResult(StatementResult.query(SELECT1AND2, SELECT1AND2_RESULTSET));
    mockSpanner.putStatementResult(StatementResult.update(UPDATE_STATEMENT, UPDATE_COUNT));

    String serverName = InProcessServerBuilder.generateName();
    server = InProcessServerBuilder.forName(serverName).addService(mockSpanner).build().start();

    // Keep default retryable codes and timeouts on the main client, removing only unary backoff
    // delays so tests execute without unary retry backoff sleeps.
    SpannerOptions.Builder defaultClientBuilder =
        SpannerOptions.newBuilder()
            .setProjectId("[PROJECT]")
            .setChannelProvider(LocalChannelProvider.create(serverName))
            .setCredentials(NoCredentials.getInstance());
    defaultClientBuilder
        .getSpannerStubSettingsBuilder()
        .applyToAllUnaryMethods(
            input -> {
              input.setRetrySettings(
                  input.getRetrySettings().toBuilder()
                      .setInitialRetryDelayDuration(Duration.ZERO)
                      .setMaxRetryDelayDuration(Duration.ZERO)
                      .build());
              return null;
            });
    spanner = defaultClientBuilder.build().getService();
    client = spanner.getDatabaseClient(DATABASE_ID);
    waitForMultiplexedSession(client);

    // Create a second client with explicit RPC timeouts and a read-only interceptor that records
    // every RPC and attached gRPC Deadline for DEADLINE_EXCEEDED test cases.
    callRecordingInterceptor = new CallRecordingInterceptor();
    timeoutChannel =
        InProcessChannelBuilder.forName(serverName).intercept(callRecordingInterceptor).build();
    // Server-streaming calls derive their gRPC Deadline from totalTimeoutDuration, while unary
    // calls use initialRpcTimeoutDuration.
    RetrySettings timeoutRetrySettings =
        RetrySettings.newBuilder()
            .setInitialRetryDelayDuration(Duration.ZERO)
            .setMaxRetryDelayDuration(Duration.ZERO)
            .setInitialRpcTimeoutDuration(CONFIGURED_RPC_TIMEOUT)
            .setMaxRpcTimeoutDuration(CONFIGURED_RPC_TIMEOUT)
            .setMaxAttempts(3)
            .setTotalTimeoutDuration(CONFIGURED_RPC_TIMEOUT)
            .build();
    SpannerOptions.Builder timeoutBuilder =
        SpannerOptions.newBuilder()
            .setProjectId("[PROJECT]")
            .setChannelProvider(
                FixedTransportChannelProvider.create(GrpcTransportChannel.create(timeoutChannel)))
            .setCredentials(NoCredentials.getInstance());
    timeoutBuilder
        .getSpannerStubSettingsBuilder()
        .beginTransactionSettings()
        .setRetrySettings(timeoutRetrySettings);
    timeoutBuilder
        .getSpannerStubSettingsBuilder()
        .executeSqlSettings()
        .setRetrySettings(timeoutRetrySettings);
    timeoutBuilder
        .getSpannerStubSettingsBuilder()
        .executeStreamingSqlSettings()
        .setRetrySettings(timeoutRetrySettings);
    spannerWithTimeout = timeoutBuilder.build().getService();
    clientWithTimeout = spannerWithTimeout.getDatabaseClient(DATABASE_ID);
    waitForMultiplexedSession(clientWithTimeout);
  }

  @AfterClass
  public static void stopServer() {
    try {
      if (spannerWithTimeout != null) {
        spannerWithTimeout.close();
      }
    } finally {
      try {
        if (spanner != null) {
          spanner.close();
        }
      } finally {
        if (timeoutChannel != null) {
          timeoutChannel.shutdownNow();
        }
        if (server != null) {
          server.shutdownNow();
        }
        try {
          if (timeoutChannel != null) {
            timeoutChannel.awaitTermination(5, TimeUnit.SECONDS);
          }
          if (server != null) {
            server.awaitTermination(5, TimeUnit.SECONDS);
          }
        } catch (InterruptedException interruptedException) {
          Thread.currentThread().interrupt();
        }
      }
    }
  }

  @Before
  public void setUp() {
    mockSpanner.clearRequests();
    mockSpanner.clearExceptions();
    mockSpanner.removeAllExecutionTimes();
    callRecordingInterceptor.reset();
  }

  private static void waitForMultiplexedSession(DatabaseClient databaseClient) throws Exception {
    ((MultiplexedSessionDatabaseClient)
            ((DatabaseClientImpl) databaseClient).getMultiplexedSession())
        .getMultiplexedSessionFuture()
        .get(30, TimeUnit.SECONDS);
  }

  private static Metadata createRetryInfo() {
    Metadata trailers = new Metadata();
    RetryInfo retryInfo =
        RetryInfo.newBuilder()
            .setRetryDelay(
                com.google.protobuf.Duration.newBuilder()
                    .setNanos((int) TimeUnit.MILLISECONDS.toNanos(1L))
                    .setSeconds(0L))
            .build();
    trailers.put(ProtoUtils.keyForProto(RetryInfo.getDefaultInstance()), retryInfo);
    return trailers;
  }

  private static void assertSelect1And2Result(ResultSet resultSet) {
    assertTrue(resultSet.next());
    assertEquals(1L, resultSet.getLong(0));
    assertTrue(resultSet.next());
    assertEquals(2L, resultSet.getLong(0));
    assertFalse(resultSet.next());
  }

  private static void assertRecordedCalls(
      MethodDescriptor<?, ?> expectedMethod, int expectedCount) {
    List<RecordedCall> calls = callRecordingInterceptor.getRecordedCalls();
    assertEquals(expectedCount, calls.size());
    String expectedMethodName = expectedMethod.getFullMethodName();
    long maxRemainingMillis = CONFIGURED_RPC_TIMEOUT.toMillis();
    for (int index = 0; index < calls.size(); index++) {
      RecordedCall call = calls.get(index);
      assertEquals(
          "Unexpected RPC method at attempt " + index, expectedMethodName, call.fullMethodName);
      assertNotNull(
          "Expected GAX to attach a gRPC Deadline at attempt " + index,
          call.remainingDeadlineMillis);
      assertTrue(
          "Expected remaining deadline in (0, "
              + maxRemainingMillis
              + "ms] at attempt "
              + index
              + ", got "
              + call.remainingDeadlineMillis
              + "ms",
          call.remainingDeadlineMillis > 0 && call.remainingDeadlineMillis <= maxRemainingMillis);
    }
  }

  @Test
  public void singleUseTimeout() {
    mockSpanner.setExecuteStreamingSqlExecutionTime(
        SimulatedExecutionTime.ofException(DEADLINE_EXCEEDED));
    try (ResultSet resultSet = clientWithTimeout.singleUse().executeQuery(SELECT1AND2)) {
      SpannerException exception = assertThrows(SpannerException.class, resultSet::next);
      assertEquals(ErrorCode.DEADLINE_EXCEEDED, exception.getErrorCode());
    }
    assertRecordedCalls(SpannerGrpc.getExecuteStreamingSqlMethod(), 1);
    assertEquals(1, mockSpanner.countRequestsOfType(ExecuteSqlRequest.class));
  }

  @Test
  public void singleUseUnavailable() {
    mockSpanner.setExecuteStreamingSqlExecutionTime(
        SimulatedExecutionTime.ofException(UNAVAILABLE));
    try (ResultSet resultSet = client.singleUse().executeQuery(SELECT1AND2)) {
      assertSelect1And2Result(resultSet);
    }
    assertEquals(2, mockSpanner.countRequestsOfType(ExecuteSqlRequest.class));
  }

  @Test
  public void singleUseResourceExhausted_nonRetryable() {
    mockSpanner.setExecuteStreamingSqlExecutionTime(
        SimulatedExecutionTime.ofException(RESOURCE_EXHAUSTED_NON_RETRYABLE));
    try (ResultSet resultSet = client.singleUse().executeQuery(SELECT1AND2)) {
      SpannerException exception = assertThrows(SpannerException.class, resultSet::next);
      assertEquals(ErrorCode.RESOURCE_EXHAUSTED, exception.getErrorCode());
    }
    assertEquals(1, mockSpanner.countRequestsOfType(ExecuteSqlRequest.class));
  }

  @Test
  public void singleUseResourceExhausted_retryable() {
    mockSpanner.setExecuteStreamingSqlExecutionTime(
        SimulatedExecutionTime.ofException(RESOURCE_EXHAUSTED_RETRYABLE));
    try (ResultSet resultSet = client.singleUse().executeQuery(SELECT1AND2)) {
      assertSelect1And2Result(resultSet);
    }
    assertEquals(2, mockSpanner.countRequestsOfType(ExecuteSqlRequest.class));
  }

  @Test
  public void singleUseNonRetryableError() {
    mockSpanner.setExecuteStreamingSqlExecutionTime(
        SimulatedExecutionTime.ofException(FAILED_PRECONDITION));
    try (ResultSet resultSet = client.singleUse().executeQuery(SELECT1AND2)) {
      SpannerException exception = assertThrows(SpannerException.class, resultSet::next);
      assertEquals(ErrorCode.FAILED_PRECONDITION, exception.getErrorCode());
    }
    assertEquals(1, mockSpanner.countRequestsOfType(ExecuteSqlRequest.class));
  }

  @Test
  public void singleUseNonRetryableErrorOnNext() {
    try (ResultSet resultSet = client.singleUse().executeQuery(SELECT1AND2)) {
      assertEquals(0, mockSpanner.countRequestsOfType(ExecuteSqlRequest.class));
      mockSpanner.setExecuteStreamingSqlExecutionTime(
          SimulatedExecutionTime.ofException(FAILED_PRECONDITION));
      SpannerException exception = assertThrows(SpannerException.class, resultSet::next);
      assertEquals(ErrorCode.FAILED_PRECONDITION, exception.getErrorCode());
    }
    assertEquals(1, mockSpanner.countRequestsOfType(ExecuteSqlRequest.class));
  }

  @Test
  public void singleUseInternal() {
    mockSpanner.setExecuteStreamingSqlExecutionTime(
        SimulatedExecutionTime.ofException(new IllegalArgumentException()));
    try (ResultSet resultSet = client.singleUse().executeQuery(SELECT1AND2)) {
      SpannerException exception = assertThrows(SpannerException.class, resultSet::next);
      assertEquals(ErrorCode.INTERNAL, exception.getErrorCode());
    }
    assertEquals(1, mockSpanner.countRequestsOfType(ExecuteSqlRequest.class));
  }

  @Test
  public void singleUseReadOnlyTransactionTimeout() {
    mockSpanner.addException(DEADLINE_EXCEEDED);
    try (ResultSet resultSet =
        clientWithTimeout.singleUseReadOnlyTransaction().executeQuery(SELECT1AND2)) {
      SpannerException exception = assertThrows(SpannerException.class, resultSet::next);
      assertEquals(ErrorCode.DEADLINE_EXCEEDED, exception.getErrorCode());
    }
    assertRecordedCalls(SpannerGrpc.getExecuteStreamingSqlMethod(), 1);
    assertEquals(1, mockSpanner.countRequestsOfType(ExecuteSqlRequest.class));
  }

  @Test
  public void singleUseReadOnlyTransactionUnavailable() {
    mockSpanner.addException(UNAVAILABLE);
    try (ResultSet resultSet = client.singleUseReadOnlyTransaction().executeQuery(SELECT1AND2)) {
      assertSelect1And2Result(resultSet);
    }
    assertEquals(2, mockSpanner.countRequestsOfType(ExecuteSqlRequest.class));
  }

  @Test
  public void singleUseExecuteStreamingSqlTimeout() {
    try (ResultSet resultSet = clientWithTimeout.singleUse().executeQuery(SELECT1AND2)) {
      assertEquals(0, mockSpanner.countRequestsOfType(ExecuteSqlRequest.class));
      mockSpanner.addException(DEADLINE_EXCEEDED);
      SpannerException exception = assertThrows(SpannerException.class, resultSet::next);
      assertEquals(ErrorCode.DEADLINE_EXCEEDED, exception.getErrorCode());
    }
    assertRecordedCalls(SpannerGrpc.getExecuteStreamingSqlMethod(), 1);
    assertEquals(1, mockSpanner.countRequestsOfType(ExecuteSqlRequest.class));
  }

  @Test
  public void singleUseExecuteStreamingSqlUnavailable() {
    try (ResultSet resultSet = client.singleUse().executeQuery(SELECT1AND2)) {
      assertEquals(0, mockSpanner.countRequestsOfType(ExecuteSqlRequest.class));
      mockSpanner.addException(UNAVAILABLE);
      assertSelect1And2Result(resultSet);
    }
    assertEquals(2, mockSpanner.countRequestsOfType(ExecuteSqlRequest.class));
  }

  @Test
  public void readWriteTransactionTimeout() {
    mockSpanner.addException(DEADLINE_EXCEEDED);
    SpannerException exception =
        assertThrows(
            SpannerException.class,
            () -> clientWithTimeout.readWriteTransaction().run(transaction -> null));
    assertEquals(ErrorCode.DEADLINE_EXCEEDED, exception.getErrorCode());
    assertRecordedCalls(SpannerGrpc.getBeginTransactionMethod(), 1);
    assertEquals(1, mockSpanner.countRequestsOfType(BeginTransactionRequest.class));
  }

  @Test
  public void readWriteTransactionUnavailable() {
    mockSpanner.addException(UNAVAILABLE);
    TransactionRunner runner = client.readWriteTransaction();
    long updateCount = runner.run(transaction -> transaction.executeUpdate(UPDATE_STATEMENT));
    assertEquals(UPDATE_COUNT, updateCount);
    assertEquals(2, mockSpanner.countRequestsOfType(ExecuteSqlRequest.class));
    assertEquals(1, mockSpanner.countRequestsOfType(CommitRequest.class));
  }

  @Test
  public void readWriteTransactionStatementAborted() {
    TransactionRunner runner = client.readWriteTransaction();
    final AtomicInteger attempts = new AtomicInteger();
    long updateCount =
        runner.run(
            transaction -> {
              if (attempts.getAndIncrement() == 0) {
                mockSpanner.abortNextStatement();
              }
              return transaction.executeUpdate(UPDATE_STATEMENT);
            });
    assertEquals(UPDATE_COUNT, updateCount);
    assertEquals(2, attempts.get());
  }

  @Test
  public void readWriteTransactionCommitAborted() {
    TransactionRunner runner = client.readWriteTransaction();
    final AtomicInteger attempts = new AtomicInteger();
    long updateCount =
        runner.run(
            transaction -> {
              long updateResult = transaction.executeUpdate(UPDATE_STATEMENT);
              if (attempts.getAndIncrement() == 0) {
                mockSpanner.abortTransaction(transaction);
              }
              return updateResult;
            });
    assertEquals(UPDATE_COUNT, updateCount);
    assertEquals(2, attempts.get());
  }

  @Test
  public void readWriteTransactionCheckedException() {
    TransactionRunner runner = client.readWriteTransaction();
    Exception checkedException = new Exception("test");
    SpannerException exception =
        assertThrows(
            SpannerException.class,
            () ->
                runner.run(
                    transaction -> {
                      transaction.executeUpdate(UPDATE_STATEMENT);
                      throw checkedException;
                    }));
    assertEquals(ErrorCode.UNKNOWN, exception.getErrorCode());
    assertSame(checkedException, exception.getCause());
    assertEquals(1, mockSpanner.countRequestsOfType(ExecuteSqlRequest.class));
    assertEquals(1, mockSpanner.countRequestsOfType(RollbackRequest.class));
  }

  @Test
  public void readWriteTransactionUncheckedException() {
    TransactionRunner runner = client.readWriteTransaction();
    SpannerException exception =
        assertThrows(
            SpannerException.class,
            () ->
                runner.run(
                    transaction -> {
                      transaction.executeUpdate(UPDATE_STATEMENT);
                      throw SpannerExceptionFactory.newSpannerException(
                          ErrorCode.INVALID_ARGUMENT, "test");
                    }));
    assertEquals(ErrorCode.INVALID_ARGUMENT, exception.getErrorCode());
    assertTrue(exception.getMessage().contains("test"));
    assertEquals(1, mockSpanner.countRequestsOfType(ExecuteSqlRequest.class));
    assertEquals(1, mockSpanner.countRequestsOfType(RollbackRequest.class));
  }

  @Test
  public void transactionManagerTimeout() {
    mockSpanner.addException(DEADLINE_EXCEEDED);
    try (TransactionManager transactionManager = clientWithTimeout.transactionManager()) {
      TransactionContext transaction = transactionManager.begin();
      SpannerException exception =
          assertThrows(SpannerException.class, () -> transaction.executeUpdate(UPDATE_STATEMENT));
      assertEquals(ErrorCode.DEADLINE_EXCEEDED, exception.getErrorCode());
    }
    assertRecordedCalls(SpannerGrpc.getExecuteSqlMethod(), 1);
    assertEquals(1, mockSpanner.countRequestsOfType(ExecuteSqlRequest.class));
  }

  @Test
  public void transactionManagerUnavailable() {
    mockSpanner.addException(UNAVAILABLE);
    try (TransactionManager transactionManager = client.transactionManager()) {
      TransactionContext transaction = transactionManager.begin();
      assertEquals(UPDATE_COUNT, transaction.executeUpdate(UPDATE_STATEMENT));
      transactionManager.commit();
    }
    assertEquals(2, mockSpanner.countRequestsOfType(ExecuteSqlRequest.class));
    assertEquals(1, mockSpanner.countRequestsOfType(CommitRequest.class));
  }
}

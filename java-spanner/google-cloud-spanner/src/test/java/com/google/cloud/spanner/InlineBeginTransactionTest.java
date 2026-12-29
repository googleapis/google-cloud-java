/*
 * Copyright 2020 Google LLC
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

package com.google.cloud.spanner;

import static com.google.cloud.spanner.SpannerApiFutures.get;
import static com.google.common.truth.Truth.assertThat;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import com.google.api.core.ApiFuture;
import com.google.api.core.ApiFutures;
import com.google.api.core.SettableApiFuture;
import com.google.api.gax.grpc.testing.LocalChannelProvider;
import com.google.cloud.NoCredentials;
import com.google.cloud.spanner.AsyncResultSet.CallbackResponse;
import com.google.cloud.spanner.AsyncResultSet.CursorState;
import com.google.cloud.spanner.AsyncTransactionManager.AsyncTransactionStep;
import com.google.cloud.spanner.AsyncTransactionManager.CommitTimestampFuture;
import com.google.cloud.spanner.AsyncTransactionManager.TransactionContextFuture;
import com.google.cloud.spanner.MockSpannerServiceImpl.SimulatedExecutionTime;
import com.google.cloud.spanner.MockSpannerServiceImpl.StatementResult;
import com.google.cloud.spanner.TransactionRunner.TransactionCallable;
import com.google.cloud.spanner.TransactionRunnerImpl.TransactionContextImpl;
import com.google.cloud.spanner.connection.RandomResultSetGenerator;
import com.google.common.collect.ImmutableList;
import com.google.common.util.concurrent.MoreExecutors;
import com.google.protobuf.AbstractMessage;
import com.google.protobuf.ByteString;
import com.google.protobuf.ListValue;
import com.google.spanner.v1.BeginTransactionRequest;
import com.google.spanner.v1.CommitRequest;
import com.google.spanner.v1.ExecuteBatchDmlRequest;
import com.google.spanner.v1.ExecuteSqlRequest;
import com.google.spanner.v1.ReadRequest;
import com.google.spanner.v1.ResultSetMetadata;
import com.google.spanner.v1.RollbackRequest;
import com.google.spanner.v1.StructType;
import com.google.spanner.v1.StructType.Field;
import com.google.spanner.v1.TypeCode;
import io.grpc.Server;
import io.grpc.Status;
import io.grpc.inprocess.InProcessServerBuilder;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.After;
import org.junit.AfterClass;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Rule;
import org.junit.Test;
import org.junit.experimental.runners.Enclosed;
import org.junit.rules.Timeout;
import org.junit.runner.RunWith;
import org.junit.runners.JUnit4;
import org.junit.runners.Parameterized;
import org.junit.runners.Parameterized.Parameter;
import org.junit.runners.Parameterized.Parameters;

@RunWith(Enclosed.class)
public class InlineBeginTransactionTest {
  private static MockSpannerServiceImpl mockSpanner;
  private static Server server;
  private static LocalChannelProvider channelProvider;
  private static final Statement UPDATE_STATEMENT =
      Statement.of("UPDATE FOO SET BAR=1 WHERE BAZ=2");
  private static final Statement INVALID_UPDATE_STATEMENT =
      Statement.of("UPDATE NON_EXISTENT_TABLE SET BAR=1 WHERE BAZ=2");
  private static final long UPDATE_COUNT = 1L;
  private static final Statement SELECT1 = Statement.of("SELECT 1 AS COL1");
  private static final ResultSetMetadata SELECT1_METADATA =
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
  private static final com.google.spanner.v1.ResultSet SELECT1_RESULTSET =
      com.google.spanner.v1.ResultSet.newBuilder()
          .addRows(
              ListValue.newBuilder()
                  .addValues(com.google.protobuf.Value.newBuilder().setStringValue("1").build())
                  .build())
          .setMetadata(SELECT1_METADATA)
          .build();
  private static final com.google.spanner.v1.ResultSet EMPTY_RESULTSET =
      com.google.spanner.v1.ResultSet.newBuilder().setMetadata(SELECT1_METADATA).build();
  private static final Statement SELECT1_UNION_ALL_SELECT2 =
      Statement.of("SELECT 1 AS COL1 UNION ALL SELECT 2 AS COL1");
  private static final com.google.spanner.v1.ResultSet SELECT1_UNION_ALL_SELECT2_RESULTSET =
      com.google.spanner.v1.ResultSet.newBuilder()
          .addRows(
              ListValue.newBuilder()
                  .addValues(com.google.protobuf.Value.newBuilder().setStringValue("1").build())
                  .build())
          .addRows(
              ListValue.newBuilder()
                  .addValues(com.google.protobuf.Value.newBuilder().setStringValue("2").build())
                  .build())
          .setMetadata(SELECT1_METADATA)
          .build();
  private static final Statement INVALID_SELECT = Statement.of("SELECT * FROM NON_EXISTING_TABLE");
  private static final Statement READ_STATEMENT = Statement.of("SELECT ID FROM FOO WHERE 1=1");
  private static final Statement READ_ROW_STATEMENT =
      Statement.of("SELECT BAR FROM FOO WHERE ID=1");

  @Rule public Timeout globalTimeout = Timeout.seconds(60);

  protected Spanner spanner;

  @BeforeClass
  public static void startStaticServer() throws Exception {
    mockSpanner = new MockSpannerServiceImpl();
    mockSpanner.setAbortProbability(0.0D); // We don't want any unpredictable aborted transactions.
    mockSpanner.putStatementResult(StatementResult.update(UPDATE_STATEMENT, UPDATE_COUNT));
    mockSpanner.putStatementResult(StatementResult.query(SELECT1, SELECT1_RESULTSET));
    mockSpanner.putStatementResult(
        StatementResult.query(SELECT1_UNION_ALL_SELECT2, SELECT1_UNION_ALL_SELECT2_RESULTSET));
    mockSpanner.putStatementResult(StatementResult.query(READ_STATEMENT, SELECT1_RESULTSET));
    mockSpanner.putStatementResult(StatementResult.query(READ_ROW_STATEMENT, SELECT1_RESULTSET));
    mockSpanner.putStatementResult(
        StatementResult.exception(
            INVALID_UPDATE_STATEMENT,
            Status.INVALID_ARGUMENT
                .withDescription("invalid update statement")
                .asRuntimeException()));
    mockSpanner.putStatementResult(
        StatementResult.exception(
            INVALID_SELECT,
            Status.INVALID_ARGUMENT
                .withDescription("invalid select statement")
                .asRuntimeException()));

    String uniqueName = InProcessServerBuilder.generateName();
    server =
        InProcessServerBuilder.forName(uniqueName)
            // We need to use a real executor for timeouts to occur.
            .scheduledExecutorService(new ScheduledThreadPoolExecutor(1))
            .addService(mockSpanner)
            .build()
            .start();
    channelProvider = LocalChannelProvider.create(uniqueName);
  }

  @AfterClass
  public static void stopServer() throws InterruptedException {
    server.shutdown();
    server.awaitTermination();
  }

  @Before
  public void setUp() {
    mockSpanner.reset();
    mockSpanner.removeAllExecutionTimes();
    // Create a Spanner instance that will inline BeginTransaction calls. It also has no prepared
    // sessions in the pool to prevent session preparing from interfering with test cases.
    spanner =
        SpannerOptions.newBuilder()
            .setProjectId("[PROJECT]")
            .setChannelProvider(channelProvider)
            .setCredentials(NoCredentials.getInstance())
            .setTrackTransactionStarter()
            // The extra BeginTransaction RPC for multiplexed session read-write is causing
            // unexpected behavior in tests having a mock on the BeginTransaction RPC. Therefore,
            // this is being skipped.
            .setSessionPoolOption(
                SessionPoolOptions.newBuilder()
                    .setSkipVerifyingBeginTransactionForMuxRW(true)
                    .build())
            .build()
            .getService();
  }

  @After
  public void tearDown() {
    spanner.close();
    mockSpanner.reset();
    mockSpanner.clearRequests();
  }

  @RunWith(Parameterized.class)
  public static class InlineBeginTransactionWithExecutorTest extends InlineBeginTransactionTest {
    @Parameter public Executor executor;

    @Parameters(name = "executor = {0}")
    public static Collection<Object[]> data() {
      return Arrays.asList(
          new Object[][] {
            {MoreExecutors.directExecutor()},
            {Executors.newSingleThreadExecutor()},
            {Executors.newFixedThreadPool(4)}
          });
    }

    @Test
    public void testInlinedBeginAsyncTx() throws InterruptedException, ExecutionException {
      DatabaseClient client =
          spanner.getDatabaseClient(DatabaseId.of("[PROJECT]", "[INSTANCE]", "[DATABASE]"));
      ApiFuture<Long> updateCount =
          client.runAsync().runAsync(txn -> txn.executeUpdateAsync(UPDATE_STATEMENT), executor);
      assertThat(updateCount.get()).isEqualTo(UPDATE_COUNT);
      assertThat(countRequests(BeginTransactionRequest.class)).isEqualTo(0);
      assertThat(countTransactionsStarted()).isEqualTo(1);
    }

    @Test
    public void testInlinedBeginAsyncTxAborted() throws InterruptedException, ExecutionException {
      DatabaseClient client =
          spanner.getDatabaseClient(DatabaseId.of("[PROJECT]", "[INSTANCE]", "[DATABASE]"));
      final AtomicBoolean firstAttempt = new AtomicBoolean(true);
      ApiFuture<Long> updateCount =
          client
              .runAsync()
              .runAsync(
                  txn -> {
                    ApiFuture<Long> res = txn.executeUpdateAsync(UPDATE_STATEMENT);
                    if (firstAttempt.getAndSet(false)) {
                      mockSpanner.abortTransaction(txn);
                    }
                    return res;
                  },
                  executor);
      assertThat(updateCount.get()).isEqualTo(UPDATE_COUNT);
      assertThat(countRequests(BeginTransactionRequest.class)).isEqualTo(0);
      // We have started 2 transactions, because the first transaction aborted.
      assertThat(countTransactionsStarted()).isEqualTo(2);
    }

    @Test
    public void testInlinedBeginAsyncTxWithQuery() throws InterruptedException, ExecutionException {
      DatabaseClient client =
          spanner.getDatabaseClient(DatabaseId.of("[PROJECT]", "[INSTANCE]", "[DATABASE]"));
      final ExecutorService queryExecutor = Executors.newSingleThreadExecutor();
      ApiFuture<Long> updateCount =
          client
              .runAsync()
              .runAsync(
                  txn -> {
                    final SettableApiFuture<Long> res = SettableApiFuture.create();
                    try (AsyncResultSet rs = txn.executeQueryAsync(SELECT1)) {
                      rs.setCallback(
                          executor,
                          resultSet -> {
                            switch (resultSet.tryNext()) {
                              case DONE:
                                return CallbackResponse.DONE;
                              case NOT_READY:
                                return CallbackResponse.CONTINUE;
                              case OK:
                                res.set(resultSet.getLong(0));
                              default:
                                throw new IllegalStateException();
                            }
                          });
                    }
                    return res;
                  },
                  queryExecutor);
      assertThat(updateCount.get()).isEqualTo(1L);
      assertThat(countRequests(BeginTransactionRequest.class)).isEqualTo(0);
      assertThat(countTransactionsStarted()).isEqualTo(1);
      queryExecutor.shutdown();
    }

    @Test
    public void testInlinedBeginAsyncTxWithBatchDml()
        throws InterruptedException, ExecutionException {
      DatabaseClient client =
          spanner.getDatabaseClient(DatabaseId.of("[PROJECT]", "[INSTANCE]", "[DATABASE]"));
      ApiFuture<long[]> updateCounts =
          client
              .runAsync()
              .runAsync(
                  transaction ->
                      transaction.batchUpdateAsync(
                          Arrays.asList(UPDATE_STATEMENT, UPDATE_STATEMENT)),
                  executor);
      assertThat(updateCounts.get()).asList().containsExactly(UPDATE_COUNT, UPDATE_COUNT);
      assertThat(countRequests(BeginTransactionRequest.class)).isEqualTo(0);
      assertThat(countTransactionsStarted()).isEqualTo(1);
    }

    @Test
    public void testInlinedBeginAsyncTxWithError() throws InterruptedException, ExecutionException {
      DatabaseClient client =
          spanner.getDatabaseClient(DatabaseId.of("[PROJECT]", "[INSTANCE]", "[DATABASE]"));
      ApiFuture<Long> updateCount =
          client
              .runAsync()
              .runAsync(
                  transaction -> {
                    transaction.executeUpdateAsync(INVALID_UPDATE_STATEMENT);
                    return transaction.executeUpdateAsync(UPDATE_STATEMENT);
                  },
                  executor);
      assertThat(updateCount.get()).isEqualTo(UPDATE_COUNT);
      // The first statement will fail and not return a transaction id. This will trigger a retry of
      // the entire transaction, and the retry will do an explicit BeginTransaction RPC.
      assertThat(countRequests(BeginTransactionRequest.class)).isEqualTo(1);
      // The first update will start a transaction, but then fail the update statement. This will
      // start a transaction on the mock server, but that transaction will never be returned to the
      // client.
      assertThat(countTransactionsStarted()).isEqualTo(2);
    }

    @Test
    public void testInlinedBeginAsyncTxWithOnlyMutations()
        throws InterruptedException, ExecutionException {
      DatabaseClient client =
          spanner.getDatabaseClient(DatabaseId.of("[PROJECT]", "[INSTANCE]", "[DATABASE]"));
      client
          .runAsync()
          .runAsync(
              transaction -> {
                transaction.buffer(Mutation.newInsertBuilder("FOO").set("ID").to(1L).build());
                return ApiFutures.immediateFuture(null);
              },
              executor)
          .get();
      assertThat(countRequests(BeginTransactionRequest.class)).isEqualTo(1);
      assertThat(countRequests(CommitRequest.class)).isEqualTo(1);
      assertThat(countTransactionsStarted()).isEqualTo(1);
    }

    @Test
    public void testAsyncTransactionManagerInlinedBeginTx()
        throws InterruptedException, ExecutionException {
      DatabaseClient client =
          spanner.getDatabaseClient(DatabaseId.of("[PROJECT]", "[INSTANCE]", "[DATABASE]"));
      try (AsyncTransactionManager txMgr = client.transactionManagerAsync()) {
        TransactionContextFuture txn = txMgr.beginAsync();
        while (true) {
          AsyncTransactionStep<Void, Long> updateCount =
              txn.then(
                  (transaction, ignored) -> transaction.executeUpdateAsync(UPDATE_STATEMENT),
                  executor);
          CommitTimestampFuture commitTimestamp = updateCount.commitAsync();
          try {
            assertThat(updateCount.get()).isEqualTo(UPDATE_COUNT);
            assertThat(commitTimestamp.get()).isNotNull();
            break;
          } catch (AbortedException e) {
            txn = txMgr.resetForRetryAsync();
          }
        }
      }
      assertThat(countRequests(BeginTransactionRequest.class)).isEqualTo(0);
      assertThat(countTransactionsStarted()).isEqualTo(1);
    }

    @Test
    public void testAsyncTransactionManagerInlinedBeginTxAborted()
        throws InterruptedException, ExecutionException {
      DatabaseClient client =
          spanner.getDatabaseClient(DatabaseId.of("[PROJECT]", "[INSTANCE]", "[DATABASE]"));
      try (AsyncTransactionManager txMgr = client.transactionManagerAsync()) {
        TransactionContextFuture txn = txMgr.beginAsync();
        boolean first = true;
        while (true) {
          try {
            AsyncTransactionStep<Void, Long> updateCount =
                txn.then(
                    (transaction, ignored) -> transaction.executeUpdateAsync(UPDATE_STATEMENT),
                    executor);
            if (first) {
              // Abort the transaction after the statement has been executed to ensure that the
              // transaction has actually been started before the test tries to abort it.
              updateCount.then(
                  (ignored1, ignored2) -> {
                    mockSpanner.abortAllTransactions();
                    return ApiFutures.immediateFuture(null);
                  },
                  MoreExecutors.directExecutor());
              first = false;
            }
            assertThat(updateCount.commitAsync().get()).isNotNull();
            assertThat(updateCount.get()).isEqualTo(UPDATE_COUNT);
            break;
          } catch (AbortedException e) {
            txn = txMgr.resetForRetryAsync();
          }
        }
      }
      // The retry will use a BeginTransaction RPC.
      assertThat(countRequests(BeginTransactionRequest.class)).isEqualTo(1);
      assertThat(countTransactionsStarted()).isEqualTo(2);
    }

    @Test
    public void testAsyncTransactionManagerInlinedBeginTxWithOnlyMutations()
        throws InterruptedException, ExecutionException {
      DatabaseClient client =
          spanner.getDatabaseClient(DatabaseId.of("[PROJECT]", "[INSTANCE]", "[DATABASE]"));
      try (AsyncTransactionManager txMgr = client.transactionManagerAsync()) {
        TransactionContextFuture txn = txMgr.beginAsync();
        while (true) {
          try {
            txn.then(
                    (transaction, ignored) -> {
                      transaction.buffer(Mutation.newInsertBuilder("FOO").set("ID").to(1L).build());
                      return ApiFutures.immediateFuture(null);
                    },
                    executor)
                .commitAsync()
                .get();
            break;
          } catch (AbortedException e) {
            txn = txMgr.resetForRetryAsync();
          }
        }
      }
      assertThat(countRequests(BeginTransactionRequest.class)).isEqualTo(1);
      assertThat(countRequests(CommitRequest.class)).isEqualTo(1);
      assertThat(countTransactionsStarted()).isEqualTo(1);
    }

    @Test
    public void testAsyncTransactionManagerInlinedBeginTxWithError() throws InterruptedException {
      DatabaseClient client =
          spanner.getDatabaseClient(DatabaseId.of("[PROJECT]", "[INSTANCE]", "[DATABASE]"));
      try (AsyncTransactionManager txMgr = client.transactionManagerAsync()) {
        TransactionContextFuture txn = txMgr.beginAsync();
        while (true) {
          try {
            AsyncTransactionStep<Long, Long> updateCount =
                txn.then(
                        (transaction, ignored) ->
                            transaction.executeUpdateAsync(INVALID_UPDATE_STATEMENT),
                        executor)
                    .then(
                        (transaction, ignored) -> transaction.executeUpdateAsync(UPDATE_STATEMENT),
                        executor);
            SpannerException e =
                assertThrows(SpannerException.class, () -> get(updateCount.commitAsync()));
            assertEquals(ErrorCode.INVALID_ARGUMENT, e.getErrorCode());
            break;
          } catch (AbortedException e) {
            txn = txMgr.resetForRetryAsync();
          }
        }
      }
      assertThat(countRequests(BeginTransactionRequest.class)).isEqualTo(0);
      assertThat(countTransactionsStarted()).isEqualTo(1);
    }
  }

  @RunWith(JUnit4.class)
  public static class InlineBeginTransactionWithoutExecutorTest extends InlineBeginTransactionTest {
    @Test
    public void testInlinedBeginTx() {
      DatabaseClient client =
          spanner.getDatabaseClient(DatabaseId.of("[PROJECT]", "[INSTANCE]", "[DATABASE]"));
      long updateCount =
          client
              .readWriteTransaction()
              .run(transaction -> transaction.executeUpdate(UPDATE_STATEMENT));
      assertThat(updateCount).isEqualTo(UPDATE_COUNT);
      assertThat(countRequests(BeginTransactionRequest.class)).isEqualTo(0);
      assertThat(countRequests(ExecuteSqlRequest.class)).isEqualTo(1);
      assertThat(countRequests(CommitRequest.class)).isEqualTo(1);
      assertThat(countTransactionsStarted()).isEqualTo(1);
    }

    @Test
    public void testInlinedBeginTxAborted() {
      DatabaseClient client =
          spanner.getDatabaseClient(DatabaseId.of("[PROJECT]", "[INSTANCE]", "[DATABASE]"));
      final AtomicBoolean firstAttempt = new AtomicBoolean(true);
      long updateCount =
          client
              .readWriteTransaction()
              .run(
                  transaction -> {
                    long res = transaction.executeUpdate(UPDATE_STATEMENT);
                    if (firstAttempt.getAndSet(false)) {
                      mockSpanner.abortTransaction(transaction);
                    }
                    return res;
                  });
      assertThat(updateCount).isEqualTo(UPDATE_COUNT);
      assertThat(countRequests(BeginTransactionRequest.class)).isEqualTo(0);
      assertThat(countRequests(ExecuteSqlRequest.class)).isEqualTo(2);
      // We have started 2 transactions, because the first transaction aborted during the commit.
      assertThat(countRequests(CommitRequest.class)).isEqualTo(2);
      assertThat(countTransactionsStarted()).isEqualTo(2);
    }

    @Test
    public void testInlinedBeginFirstUpdateAborts() {
      DatabaseClient client = spanner.getDatabaseClient(DatabaseId.of("p", "i", "d"));
      long updateCount =
          client
              .readWriteTransaction()
              .run(
                  new TransactionCallable<Long>() {
                    boolean firstAttempt = true;

                    @Override
                    public Long run(TransactionContext transaction) {
                      if (firstAttempt) {
                        firstAttempt = false;
                        mockSpanner.putStatementResult(
                            StatementResult.exception(
                                UPDATE_STATEMENT,
                                mockSpanner.createAbortedException(
                                    ByteString.copyFromUtf8("some-tx"))));
                      } else {
                        mockSpanner.putStatementResult(
                            StatementResult.update(UPDATE_STATEMENT, UPDATE_COUNT));
                      }
                      return transaction.executeUpdate(UPDATE_STATEMENT);
                    }
                  });
      assertThat(updateCount).isEqualTo(UPDATE_COUNT);
      assertThat(countRequests(BeginTransactionRequest.class)).isEqualTo(1);
      assertThat(countRequests(ExecuteSqlRequest.class)).isEqualTo(2);
      assertThat(countRequests(CommitRequest.class)).isEqualTo(1);
    }

    @Test
    public void testInlinedBeginFirstQueryAborts() {
      DatabaseClient client = spanner.getDatabaseClient(DatabaseId.of("p", "i", "d"));
      long updateCount =
          client
              .readWriteTransaction()
              .run(
                  new TransactionCallable<Long>() {
                    boolean firstAttempt = true;

                    @Override
                    public Long run(TransactionContext transaction) {
                      if (firstAttempt) {
                        firstAttempt = false;
                        mockSpanner.putStatementResult(
                            StatementResult.exception(
                                SELECT1,
                                mockSpanner.createAbortedException(
                                    ByteString.copyFromUtf8("some-tx"))));
                      } else {
                        mockSpanner.putStatementResult(
                            StatementResult.query(SELECT1, SELECT1_RESULTSET));
                      }
                      try (ResultSet rs = transaction.executeQuery(SELECT1)) {
                        while (rs.next()) {
                          return rs.getLong(0);
                        }
                      }
                      return 0L;
                    }
                  });
      assertThat(updateCount).isEqualTo(1L);
      assertThat(countRequests(BeginTransactionRequest.class)).isEqualTo(1);
      assertThat(countRequests(ExecuteSqlRequest.class)).isEqualTo(2);
      assertThat(countRequests(CommitRequest.class)).isEqualTo(1);
    }

    @Test
    public void testInlinedBeginFirstQueryReturnsUnavailable() {
      DatabaseClient client = spanner.getDatabaseClient(DatabaseId.of("p", "i", "d"));
      mockSpanner.setExecuteStreamingSqlExecutionTime(
          SimulatedExecutionTime.ofStreamException(Status.UNAVAILABLE.asRuntimeException(), 0));
      long value = MockSpannerTestActions.executeSelect1(client);
      assertThat(value).isEqualTo(1L);
      assertThat(countRequests(BeginTransactionRequest.class)).isEqualTo(0);
      assertThat(countRequests(ExecuteSqlRequest.class)).isEqualTo(2);
      assertThat(countRequests(CommitRequest.class)).isEqualTo(1);
    }

    @Test
    public void testInlinedBeginFirstReadReturnsUnavailable() {
      DatabaseClient client = spanner.getDatabaseClient(DatabaseId.of("p", "i", "d"));
      mockSpanner.setStreamingReadExecutionTime(
          SimulatedExecutionTime.ofStreamException(Status.UNAVAILABLE.asRuntimeException(), 0));
      Long value = MockSpannerTestActions.executeReadFoo(client);
      assertThat(value).isEqualTo(1L);
      assertThat(countRequests(BeginTransactionRequest.class)).isEqualTo(0);
      assertThat(countRequests(ReadRequest.class)).isEqualTo(2);
      assertThat(countRequests(CommitRequest.class)).isEqualTo(1);
    }

    @Test
    public void testInlinedBeginFirstReadReturnsUnavailableRetryReturnsAborted() {
      DatabaseClient client = spanner.getDatabaseClient(DatabaseId.of("p", "i", "d"));
      mockSpanner.setStreamingReadExecutionTime(
          SimulatedExecutionTime.ofExceptions(
              Arrays.asList(
                  Status.UNAVAILABLE.asRuntimeException(), Status.ABORTED.asRuntimeException())));
      Long value = MockSpannerTestActions.executeReadFoo(client);
      assertThat(value).isEqualTo(1L);
      assertThat(countRequests(BeginTransactionRequest.class)).isEqualTo(1);
      assertThat(countRequests(ReadRequest.class)).isEqualTo(3);
      assertThat(countRequests(CommitRequest.class)).isEqualTo(1);
    }

    @Test
    public void testInlinedBeginFirstQueryReturnsUnavailableRetryReturnsAborted() {
      DatabaseClient client = spanner.getDatabaseClient(DatabaseId.of("p", "i", "d"));
      mockSpanner.setExecuteStreamingSqlExecutionTime(
          SimulatedExecutionTime.ofExceptions(
              Arrays.asList(
                  Status.UNAVAILABLE.asRuntimeException(), Status.ABORTED.asRuntimeException())));
      Long value = MockSpannerTestActions.executeSelect1(client);
      assertThat(value).isEqualTo(1L);
      assertThat(countRequests(BeginTransactionRequest.class)).isEqualTo(1);
      assertThat(countRequests(ExecuteSqlRequest.class)).isEqualTo(3);
      assertThat(countRequests(CommitRequest.class)).isEqualTo(1);
    }

    @Test
    public void testInlinedBeginFirstDmlReturnsUnavailableRetryReturnsAborted() {
      DatabaseClient client = spanner.getDatabaseClient(DatabaseId.of("p", "i", "d"));
      mockSpanner.setExecuteSqlExecutionTime(
          SimulatedExecutionTime.ofExceptions(
              Arrays.asList(
                  Status.UNAVAILABLE.asRuntimeException(), Status.ABORTED.asRuntimeException())));
      Long value =
          client
              .readWriteTransaction()
              .run(
                  transaction -> {
                    // The first attempt will return UNAVAILABLE and retry internally.
                    // The second attempt will return ABORTED and should cause the transaction to
                    // retry.
                    return transaction.executeUpdate(UPDATE_STATEMENT);
                  });
      assertThat(value).isEqualTo(UPDATE_COUNT);
      assertThat(countRequests(BeginTransactionRequest.class)).isEqualTo(1);
      assertThat(countRequests(ExecuteSqlRequest.class)).isEqualTo(3);
      assertThat(countRequests(CommitRequest.class)).isEqualTo(1);
    }

    @Test
    public void testInlinedBeginFirstReadReturnsUnavailableRetryReturnsAborted_WithCatchAll() {
      DatabaseClient client = spanner.getDatabaseClient(DatabaseId.of("p", "i", "d"));
      mockSpanner.setStreamingReadExecutionTime(
          SimulatedExecutionTime.ofExceptions(
              Arrays.asList(
                  Status.UNAVAILABLE.asRuntimeException(), Status.ABORTED.asRuntimeException())));
      Long value = MockSpannerTestActions.executeReadFoo(client);
      assertThat(value).isEqualTo(1L);
      assertThat(countRequests(BeginTransactionRequest.class)).isEqualTo(1);
      assertThat(countRequests(ReadRequest.class)).isEqualTo(3);
      assertThat(countRequests(CommitRequest.class)).isEqualTo(1);
    }

    @Test
    public void testInlinedBeginFirstQueryReturnsUnavailableRetryReturnsAborted_WithCatchAll() {
      DatabaseClient client = spanner.getDatabaseClient(DatabaseId.of("p", "i", "d"));
      mockSpanner.setExecuteSqlExecutionTime(
          SimulatedExecutionTime.ofExceptions(
              Arrays.asList(
                  Status.UNAVAILABLE.asRuntimeException(), Status.ABORTED.asRuntimeException())));
      Long value =
          client
              .readWriteTransaction()
              .run(
                  transaction -> {
                    // The first attempt will return UNAVAILABLE and retry internally.
                    // The second attempt will return ABORTED and should cause the transaction to
                    // retry.
                    try {
                      return transaction.executeUpdate(UPDATE_STATEMENT);
                    } catch (AbortedException e) {
                      // Ignore the AbortedException and let the commit handle it.
                    }
                    return 0L;
                  });
      assertThat(value).isEqualTo(UPDATE_COUNT);
      assertThat(countRequests(BeginTransactionRequest.class)).isEqualTo(1);
      assertThat(countRequests(ExecuteSqlRequest.class)).isEqualTo(3);
      assertThat(countRequests(CommitRequest.class)).isEqualTo(1);
    }

    @Test
    public void testInlinedBeginFirstDmlReturnsUnavailableRetryReturnsAborted_WithCatchAll() {
      DatabaseClient client = spanner.getDatabaseClient(DatabaseId.of("p", "i", "d"));
      mockSpanner.setExecuteStreamingSqlExecutionTime(
          SimulatedExecutionTime.ofExceptions(
              Arrays.asList(
                  Status.UNAVAILABLE.asRuntimeException(), Status.ABORTED.asRuntimeException())));
      Long value = MockSpannerTestActions.executeSelect1(client);
      assertThat(value).isEqualTo(1L);
      assertThat(countRequests(BeginTransactionRequest.class)).isEqualTo(1);
      assertThat(countRequests(ExecuteSqlRequest.class)).isEqualTo(3);
      assertThat(countRequests(CommitRequest.class)).isEqualTo(1);
    }

    @Test
    public void testInlinedBeginFirstReadCancelledSecondReadAborted_WithCatch() {
      DatabaseClient client = spanner.getDatabaseClient(DatabaseId.of("p", "i", "d"));
      mockSpanner.setStreamingReadExecutionTime(
          SimulatedExecutionTime.ofException(Status.CANCELLED.asRuntimeException()));
      Long value =
          client
              .readWriteTransaction()
              .run(
                  transaction -> {
                    try (ResultSet rs =
                        transaction.read("FOO", KeySet.all(), Collections.singletonList("ID"))) {
                      if (rs.next()) {
                        return rs.getLong(0);
                      }
                    } catch (SpannerException e) {
                      if (e.getErrorCode() == ErrorCode.CANCELLED) {
                        // Ignore and let the transaction continue.
                        // Also make sure that the next read operation will return Aborted.
                        mockSpanner.abortNextTransaction();
                      } else if (e.getErrorCode() == ErrorCode.ABORTED) {
                        // Ignore Aborted errors. This will cause the transaction to try to commit.
                      } else {
                        // Propagate any other errors (there should not be any in this test case).
                        throw e;
                      }
                    }
                    return 0L;
                  });

      assertThat(value).isEqualTo(1L);
      // 1. The initial attempt will inline the BeginTransaction option.
      // 2. The CANCELLED error during the first attempt will cause a retry with a BeginTransaction
      // RPC.
      // 3. The ABORTED error during the second attempt will NOT cause the next retry to use an
      // explicit BeginTransaction RPC, because the previous attempt did return a transaction ID
      // (the ID that was returned by the BeginTransaction RPC of that attempt).
      assertThat(countRequests(BeginTransactionRequest.class)).isEqualTo(1);
      // There will be 3 attempts to read:
      // 1. The first will return CANCELLED.
      // 2. The second will return ABORTED.
      // 3. The third will return the results.
      assertThat(countRequests(ReadRequest.class)).isEqualTo(3);
      // There are two attempts to commit:
      // 1. The initial attempt will NOT try to commit, because the initial Read operation did not
      // return a transaction ID.
      // 2. The second attempt will try to commit, because the BeginTransaction RPC did return a
      // transaction ID, and the Aborted error that was returned by the Read operation was caught
      // by the application. This means that the TransactionRunner does not know that the
      // transaction was aborted. The Commit RPC will return an Aborted error.
      // 3. The third attempt will commit, as the Read operation succeeded and returned a
      // transaction ID.
      assertThat(countRequests(CommitRequest.class)).isEqualTo(2);
    }

    @Test
    public void testInlinedBeginFirstReadCancelledSecondReadAborted_WithoutCatch()
        throws InterruptedException, ExecutionException {
      DatabaseClient client = spanner.getDatabaseClient(DatabaseId.of("p", "i", "d"));
      mockSpanner.setStreamingReadExecutionTime(
          SimulatedExecutionTime.ofException(Status.CANCELLED.asRuntimeException()));
      // The CANCELLED error is not caught by the application, so it will bubble up and cause the
      // transaction to fail.
      assertThrows(
          SpannerException.class,
          () ->
              client
                  .readWriteTransaction()
                  .run(
                      transaction -> {
                        try (ResultSet rs =
                            transaction.read(
                                "FOO", KeySet.all(), Collections.singletonList("ID"))) {
                          if (rs.next()) {
                            return rs.getLong(0);
                          }
                        } catch (SpannerException e) {
                          if (e.getErrorCode() == ErrorCode.CANCELLED) {
                            // Make sure that the next read operation will return Aborted.
                            mockSpanner.abortNextTransaction();
                          }
                          // Always propagate the error to the TransactionRunner.
                          throw e;
                        }
                        return 0L;
                      }));

      // The initial attempt will inline the BeginTransaction option.
      // There is no second attempt as the CANCELLED error is not caught.
      assertThat(countRequests(BeginTransactionRequest.class)).isEqualTo(0);
      assertThat(countRequests(ReadRequest.class)).isEqualTo(1);
      assertThat(countRequests(CommitRequest.class)).isEqualTo(0);
      // The CANCELLED error means that there is no transaction ID returned by the Read operation.
      // So there is also no transaction to rollback.
      assertThat(countRequests(RollbackRequest.class)).isEqualTo(0);
    }

    @Test
    public void testInlinedBeginFirstReadCancelledSecondReadAborted_WithCatchForCancelled()
        throws InterruptedException, ExecutionException {
      DatabaseClient client = spanner.getDatabaseClient(DatabaseId.of("p", "i", "d"));
      mockSpanner.setStreamingReadExecutionTime(
          SimulatedExecutionTime.ofException(Status.CANCELLED.asRuntimeException()));
      Long value =
          client
              .readWriteTransaction()
              .run(
                  transaction -> {
                    try (ResultSet rs =
                        transaction.read("FOO", KeySet.all(), Collections.singletonList("ID"))) {
                      if (rs.next()) {
                        return rs.getLong(0);
                      }
                    } catch (SpannerException e) {
                      if (e.getErrorCode() == ErrorCode.CANCELLED) {
                        // Do not propagate the CANCELLED error.
                        // Make sure that the next read operation will return Aborted.
                        mockSpanner.abortNextTransaction();
                      } else {
                        // Propagate all other errors to the TransactionRunner.
                        throw e;
                      }
                    }
                    return 0L;
                  });

      assertThat(value).isEqualTo(1L);
      // 1. The initial attempt will inline the BeginTransaction option.
      // 2. The CANCELLED error during the first attempt will cause a retry with a BeginTransaction
      // RPC, because the error was returned by the first statement in the transaction.
      // 3. The ABORTED error during the second attempt will NOT cause the next retry to use an
      // explicit BeginTransaction RPC, because the previous attempt did return a transaction ID
      // (the ID that was returned by the BeginTransaction RPC of that attempt).
      assertThat(countRequests(BeginTransactionRequest.class)).isEqualTo(1);
      // There will be 3 attempts to read:
      // 1. The first will return CANCELLED.
      // 2. The second will return ABORTED.
      // 3. The third will return the results.
      assertThat(countRequests(ReadRequest.class)).isEqualTo(3);
      // There is only one attempt to commit:
      // 1. The initial attempt will NOT try to commit, because the initial Read operation did not
      // return a transaction ID.
      // 2. The second attempt will NOT try to commit, because the Aborted error from the Read
      // operation is propagated to the TransactionRunner. This means that the TransactionRunner
      // knows that the transaction was aborted, and will automatically initiate a retry without
      // first trying to commit the transaction.
      // 3. The third attempt will commit, as the Read operation succeeded and returned a
      // transaction ID.
      assertThat(countRequests(CommitRequest.class)).isEqualTo(1);
    }

    @Test
    public void testInlinedBeginCommitAfterReadReturnsUnavailable() {
      DatabaseClient client = spanner.getDatabaseClient(DatabaseId.of("p", "i", "d"));
      mockSpanner.setCommitExecutionTime(
          SimulatedExecutionTime.ofException(Status.UNAVAILABLE.asRuntimeException()));
      Long value = MockSpannerTestActions.executeReadFoo(client);
      assertThat(value).isEqualTo(1L);
      assertThat(countRequests(BeginTransactionRequest.class)).isEqualTo(0);
      assertThat(countRequests(ReadRequest.class)).isEqualTo(1);
      assertThat(countRequests(CommitRequest.class)).isEqualTo(2);
    }

    @Test
    public void testInlinedBeginFirstReadReturnsUnavailableAndCommitAborts() {
      DatabaseClient client = spanner.getDatabaseClient(DatabaseId.of("p", "i", "d"));
      mockSpanner.setStreamingReadExecutionTime(
          SimulatedExecutionTime.ofStreamException(Status.UNAVAILABLE.asRuntimeException(), 0));
      final AtomicBoolean firstAttempt = new AtomicBoolean(true);
      Long value =
          client
              .readWriteTransaction()
              .run(
                  transaction -> {
                    long res = 0L;
                    // The first attempt will return UNAVAILABLE and retry internally.
                    try (ResultSet rs =
                        transaction.read("FOO", KeySet.all(), Collections.singletonList("ID"))) {
                      if (rs.next()) {
                        res = rs.getLong(0);
                      }
                    }
                    if (firstAttempt.compareAndSet(true, false)) {
                      mockSpanner.abortTransaction(transaction);
                    }
                    return res;
                  });
      assertThat(value).isEqualTo(1L);
      assertThat(countRequests(BeginTransactionRequest.class)).isEqualTo(0);
      assertThat(countRequests(ReadRequest.class)).isEqualTo(3);
      assertThat(countRequests(CommitRequest.class)).isEqualTo(2);
    }

    @Test
    public void testInlinedBeginTxWithQuery() {
      DatabaseClient client =
          spanner.getDatabaseClient(DatabaseId.of("[PROJECT]", "[INSTANCE]", "[DATABASE]"));
      long updateCount = MockSpannerTestActions.executeSelect1(client);
      assertThat(updateCount).isEqualTo(1L);
      assertThat(countRequests(BeginTransactionRequest.class)).isEqualTo(0);
      assertThat(countRequests(ExecuteSqlRequest.class)).isEqualTo(1);
      assertThat(countRequests(CommitRequest.class)).isEqualTo(1);
      assertThat(countTransactionsStarted()).isEqualTo(1);
    }

    @Test
    public void testInlinedBeginTxWithRead() {
      DatabaseClient client = spanner.getDatabaseClient(DatabaseId.of("p", "i", "d"));
      long updateCount = MockSpannerTestActions.executeReadFoo(client);
      assertThat(updateCount).isEqualTo(1L);
      assertThat(countRequests(BeginTransactionRequest.class)).isEqualTo(0);
      assertThat(countRequests(ReadRequest.class)).isEqualTo(1);
      assertThat(countRequests(CommitRequest.class)).isEqualTo(1);
      assertThat(countTransactionsStarted()).isEqualTo(1);
    }

    @Test
    public void testInlinedBeginTxWithBatchDml() {
      DatabaseClient client =
          spanner.getDatabaseClient(DatabaseId.of("[PROJECT]", "[INSTANCE]", "[DATABASE]"));
      long[] updateCounts =
          client
              .readWriteTransaction()
              .run(
                  transaction ->
                      transaction.batchUpdate(Arrays.asList(UPDATE_STATEMENT, UPDATE_STATEMENT)));
      assertThat(updateCounts).asList().containsExactly(UPDATE_COUNT, UPDATE_COUNT);
      assertThat(countRequests(BeginTransactionRequest.class)).isEqualTo(0);
      assertThat(countRequests(ExecuteBatchDmlRequest.class)).isEqualTo(1);
      assertThat(countRequests(CommitRequest.class)).isEqualTo(1);
      assertThat(countTransactionsStarted()).isEqualTo(1);
    }

    @Test
    public void testInlinedBeginTxWithError() {
      DatabaseClient client =
          spanner.getDatabaseClient(DatabaseId.of("[PROJECT]", "[INSTANCE]", "[DATABASE]"));
      long updateCount =
          client
              .readWriteTransaction()
              .run(
                  transaction -> {
                    SpannerException e =
                        assertThrows(
                            SpannerException.class,
                            () -> transaction.executeUpdate(INVALID_UPDATE_STATEMENT));
                    assertEquals(ErrorCode.INVALID_ARGUMENT, e.getErrorCode());
                    return transaction.executeUpdate(UPDATE_STATEMENT);
                  });
      assertThat(updateCount).isEqualTo(UPDATE_COUNT);
      // The transaction will be retried because the first statement that also tried to include the
      // BeginTransaction statement failed and did not return a transaction. That forces a retry of
      // the entire transaction with an explicit BeginTransaction RPC.
      assertThat(countRequests(BeginTransactionRequest.class)).isEqualTo(1);
      // The update statement will be executed 3 times:
      // 1. The invalid update statement will be executed during the first attempt and fail. The
      // second update statement will not be executed, as the transaction runner sees that the
      // initial
      // statement failed and did not return a valid transaction id.
      // 2. The invalid update statement is executed again during the retry.
      // 3. The valid update statement is only executed after the first statement succeeded.
      assertThat(countRequests(ExecuteSqlRequest.class)).isEqualTo(3);
      assertThat(countRequests(CommitRequest.class)).isEqualTo(1);
      // The first update will start a transaction, but then fail the update statement. This will
      // start a transaction on the mock server, but that transaction will never be returned to the
      // client.
      assertThat(countTransactionsStarted()).isEqualTo(2);
    }

    @Test
    public void testInlinedBeginTxWithErrorOnFirstStatement_andThenErrorOnBeginTransaction() {
      mockSpanner.setBeginTransactionExecutionTime(
          SimulatedExecutionTime.ofException(
              Status.INTERNAL
                  .withDescription("Begin transaction failed due to an internal error")
                  .asRuntimeException()));
      DatabaseClient client =
          spanner.getDatabaseClient(DatabaseId.of("[PROJECT]", "[INSTANCE]", "[DATABASE]"));
      SpannerException outerException =
          assertThrows(
              SpannerException.class,
              () -> {
                client
                    .readWriteTransaction()
                    .run(
                        transaction -> {
                          SpannerException innerException =
                              assertThrows(
                                  SpannerException.class,
                                  () -> transaction.executeUpdate(INVALID_UPDATE_STATEMENT));
                          assertEquals(ErrorCode.INVALID_ARGUMENT, innerException.getErrorCode());
                          return null;
                        });
              });
      assertEquals(ErrorCode.INTERNAL, outerException.getErrorCode());
      assertThat(outerException.getMessage())
          .contains("Begin transaction failed due to an internal error");
      // The transaction will be retried because the first statement that also tried to include the
      // BeginTransaction statement failed and did not return a transaction. That forces a retry of
      // the entire transaction with an explicit BeginTransaction RPC.
      assertThat(countRequests(BeginTransactionRequest.class)).isEqualTo(1);
      assertThat(countRequests(ExecuteSqlRequest.class)).isEqualTo(1);
      assertThat(countRequests(CommitRequest.class)).isEqualTo(0);
      // The explicit BeginTransaction RPC failed, so only one transaction was started.
      assertThat(countTransactionsStarted()).isEqualTo(1);
    }

    @Test
    public void testInlinedBeginTxWithUncaughtError() {
      DatabaseClient client =
          spanner.getDatabaseClient(DatabaseId.of("[PROJECT]", "[INSTANCE]", "[DATABASE]"));
      SpannerException e =
          assertThrows(
              SpannerException.class,
              () ->
                  client
                      .readWriteTransaction()
                      .run(transaction -> transaction.executeUpdate(INVALID_UPDATE_STATEMENT)));
      assertEquals(ErrorCode.INVALID_ARGUMENT, e.getErrorCode());
      // The first update will start a transaction, but then fail the update statement. This will
      // start a transaction on the mock server, but that transaction will never be returned to the
      // client.
      assertThat(countRequests(BeginTransactionRequest.class)).isEqualTo(0);
      assertThat(countRequests(CommitRequest.class)).isEqualTo(0);
      assertThat(countRequests(ExecuteSqlRequest.class)).isEqualTo(1);
      // No rollback request will be initiated because the client does not receive any transaction
      // id.
      assertThat(countRequests(RollbackRequest.class)).isEqualTo(0);
      assertThat(countTransactionsStarted()).isEqualTo(1);
    }

    @Test
    public void testInlinedBeginTxWithUncaughtErrorAfterSuccessfulBegin() {
      DatabaseClient client =
          spanner.getDatabaseClient(DatabaseId.of("[PROJECT]", "[INSTANCE]", "[DATABASE]"));
      SpannerException e =
          assertThrows(
              SpannerException.class,
              () ->
                  client
                      .readWriteTransaction()
                      .run(
                          transaction -> {
                            // This statement will start a transaction.
                            transaction.executeUpdate(UPDATE_STATEMENT);
                            // This statement will fail and cause a rollback as the exception is not
                            // caught.
                            return transaction.executeUpdate(INVALID_UPDATE_STATEMENT);
                          }));
      assertEquals(ErrorCode.INVALID_ARGUMENT, e.getErrorCode());
      assertThat(countRequests(BeginTransactionRequest.class)).isEqualTo(0);
      assertThat(countRequests(CommitRequest.class)).isEqualTo(0);
      assertThat(countRequests(ExecuteSqlRequest.class)).isEqualTo(2);
      assertThat(countRequests(RollbackRequest.class)).isEqualTo(1);
      assertThat(countTransactionsStarted()).isEqualTo(1);
    }

    @Test
    public void testInlinedBeginTxBatchDmlWithErrorOnFirstStatement() {
      DatabaseClient client =
          spanner.getDatabaseClient(DatabaseId.of("[PROJECT]", "[INSTANCE]", "[DATABASE]"));
      Void res =
          client
              .readWriteTransaction()
              .run(
                  transaction -> {
                    SpannerBatchUpdateException e =
                        assertThrows(
                            SpannerBatchUpdateException.class,
                            () ->
                                transaction.batchUpdate(
                                    ImmutableList.of(INVALID_UPDATE_STATEMENT, UPDATE_STATEMENT)));
                    assertEquals(ErrorCode.INVALID_ARGUMENT, e.getErrorCode());
                    assertEquals(0, e.getUpdateCounts().length);
                    return null;
                  });
      assertThat(res).isNull();
      // The first statement failed and could not return a transaction. The entire transaction is
      // therefore retried with an explicit BeginTransaction RPC.
      assertThat(countRequests(BeginTransactionRequest.class)).isEqualTo(1);
      assertThat(countRequests(ExecuteBatchDmlRequest.class)).isEqualTo(2);
      assertThat(countRequests(CommitRequest.class)).isEqualTo(1);
      assertThat(countTransactionsStarted()).isEqualTo(2);
    }

    @Test
    public void testInlinedBeginTxBatchDmlWithErrorOnSecondStatement() {
      DatabaseClient client =
          spanner.getDatabaseClient(DatabaseId.of("[PROJECT]", "[INSTANCE]", "[DATABASE]"));
      long updateCount =
          client
              .readWriteTransaction()
              .run(
                  transaction -> {
                    SpannerBatchUpdateException e =
                        assertThrows(
                            SpannerBatchUpdateException.class,
                            () ->
                                transaction.batchUpdate(
                                    ImmutableList.of(UPDATE_STATEMENT, INVALID_UPDATE_STATEMENT)));
                    assertEquals(ErrorCode.INVALID_ARGUMENT, e.getErrorCode());
                    assertEquals(1, e.getUpdateCounts().length);
                    return e.getUpdateCounts()[0];
                  });
      assertThat(updateCount).isEqualTo(UPDATE_COUNT);
      // Although the batch DML returned an error, that error was for the second statement. That
      // means that the transaction was started by the first statement.
      assertThat(countRequests(BeginTransactionRequest.class)).isEqualTo(0);
      assertThat(countRequests(ExecuteBatchDmlRequest.class)).isEqualTo(1);
      assertThat(countRequests(CommitRequest.class)).isEqualTo(1);
      assertThat(countTransactionsStarted()).isEqualTo(1);
    }

    @Test
    public void testInlinedBeginTxWithErrorOnStreamingSql() {
      DatabaseClient client =
          spanner.getDatabaseClient(DatabaseId.of("[PROJECT]", "[INSTANCE]", "[DATABASE]"));
      Void res =
          client
              .readWriteTransaction()
              .run(
                  transaction -> {
                    try (ResultSet rs = transaction.executeQuery(INVALID_SELECT)) {
                      SpannerException e = assertThrows(SpannerException.class, () -> rs.next());
                      assertEquals(ErrorCode.INVALID_ARGUMENT, e.getErrorCode());
                    }
                    return null;
                  });
      assertThat(res).isNull();
      // The transaction will be retried because the first statement that also tried to include the
      // BeginTransaction statement failed and did not return a transaction. That forces a retry of
      // the entire transaction with an explicit BeginTransaction RPC.
      assertThat(countRequests(BeginTransactionRequest.class)).isEqualTo(1);
      assertThat(countRequests(ExecuteSqlRequest.class)).isEqualTo(2);
      assertThat(countRequests(CommitRequest.class)).isEqualTo(1);
      // The first update will start a transaction, but then fail the update statement. This will
      // start a transaction on the mock server, but that transaction will never be returned to the
      // client.
      assertThat(countTransactionsStarted()).isEqualTo(2);
    }

    @Test
    public void testInlinedBeginTxWithErrorOnSecondPartialResultSet() {
      final Statement statement = Statement.of("SELECT * FROM BROKEN_TABLE");
      RandomResultSetGenerator generator = new RandomResultSetGenerator(2);
      mockSpanner.putStatementResult(StatementResult.query(statement, generator.generate()));
      // The first PartialResultSet will be returned successfully, and then a DATA_LOSS exception
      // will be returned.
      mockSpanner.setExecuteStreamingSqlExecutionTime(
          SimulatedExecutionTime.ofStreamException(Status.DATA_LOSS.asRuntimeException(), 1));
      DatabaseClient client =
          spanner.getDatabaseClient(DatabaseId.of("[PROJECT]", "[INSTANCE]", "[DATABASE]"));
      Void res =
          client
              .readWriteTransaction()
              .run(
                  transaction -> {
                    try (ResultSet rs = transaction.executeQuery(statement)) {
                      assertTrue(rs.next());
                      SpannerException e = assertThrows(SpannerException.class, () -> rs.next());
                      assertEquals(ErrorCode.DATA_LOSS, e.getErrorCode());
                    }
                    return null;
                  });
      assertThat(res).isNull();
      // The transaction will not be retried, as the first PartialResultSet returns the transaction
      // ID, and the second fails with an error code.
      assertThat(countRequests(BeginTransactionRequest.class)).isEqualTo(0);
      assertThat(countRequests(ExecuteSqlRequest.class)).isEqualTo(1);
      assertThat(countRequests(CommitRequest.class)).isEqualTo(1);
      assertThat(countTransactionsStarted()).isEqualTo(1);
    }

    @Test
    public void testInlinedBeginTxWithParallelQueries() {
      final int numQueries = 100;
      final ScheduledExecutorService executor = Executors.newScheduledThreadPool(16);
      try {
        DatabaseClient client =
            spanner.getDatabaseClient(DatabaseId.of("[PROJECT]", "[INSTANCE]", "[DATABASE]"));
        long updateCount =
            client
                .readWriteTransaction()
                .run(
                    transaction -> {
                      List<Future<Long>> futures = new ArrayList<>(numQueries);
                      for (int i = 0; i < numQueries; i++) {
                        futures.add(
                            executor.submit(
                                () -> {
                                  try (ResultSet rs = transaction.executeQuery(SELECT1)) {
                                    while (rs.next()) {
                                      return rs.getLong(0);
                                    }
                                  }
                                  return 0L;
                                }));
                      }
                      Long res = 0L;
                      for (Future<Long> f : futures) {
                        res += f.get();
                      }
                      return res;
                    });
        assertThat(updateCount).isEqualTo((long) numQueries);
        assertThat(countRequests(BeginTransactionRequest.class)).isEqualTo(0);
        assertThat(countTransactionsStarted()).isEqualTo(1);
      } finally {
        executor.shutdownNow();
      }
    }

    @Test
    public void testInlinedBeginTxWithOnlyMutations() {
      DatabaseClient client =
          spanner.getDatabaseClient(DatabaseId.of("[PROJECT]", "[INSTANCE]", "[DATABASE]"));
      client
          .readWriteTransaction()
          .run(
              transaction -> {
                transaction.buffer(
                    Arrays.asList(
                        Mutation.newInsertBuilder("FOO").set("ID").to(1L).build(),
                        Mutation.delete("FOO", Key.of(1L))));
                return null;
              });
      // There should be 1 call to BeginTransaction because there is no statement that we can use to
      // inline the BeginTransaction call with.
      assertThat(countRequests(BeginTransactionRequest.class)).isEqualTo(1);
      assertThat(countRequests(CommitRequest.class)).isEqualTo(1);
      assertThat(countTransactionsStarted()).isEqualTo(1);
    }

    @Test
    public void testInlinedBeginTxWithMutationsBeforeFailedSqlStatement() {
      Statement insert = Statement.of("insert into foo (id) values (1)");
      Statement update = Statement.of("update foo set value='Two' where id=2");
      mockSpanner.putStatementResult(StatementResult.update(insert, 1L));
      mockSpanner.putStatementResult(StatementResult.update(update, 1L));
      // This error will be returned the first time the ExecuteSql method is called. The error is
      // cleared after the first call, meaning that the second attempt will succeed.
      mockSpanner.setExecuteSqlExecutionTime(
          SimulatedExecutionTime.ofException(Status.ALREADY_EXISTS.asRuntimeException()));

      DatabaseClient client =
          spanner.getDatabaseClient(DatabaseId.of("[PROJECT]", "[INSTANCE]", "[DATABASE]"));
      AtomicInteger attempts = new AtomicInteger();
      client
          .readWriteTransaction()
          .run(
              transaction -> {
                attempts.incrementAndGet();
                // Buffer a blind write before executing a SQL statement.
                transaction.buffer(
                    Collections.singletonList(
                        Mutation.newInsertBuilder("FOO").set("ID").to(1L).build()));
                try {
                  transaction.executeUpdate(insert);
                } catch (SpannerException exception) {
                  assertEquals(ErrorCode.ALREADY_EXISTS, exception.getErrorCode());
                  // The error should only occur during the initial attempt.
                  assertEquals(1, attempts.get());
                }
                // We need to execute one more statement in the transaction in order to force a
                // retry.
                assertEquals(1L, transaction.executeUpdate(update));
                return null;
              });
      // The transaction should be retried once.
      assertEquals(2, attempts.get());
      assertEquals(1, mockSpanner.countRequestsOfType(BeginTransactionRequest.class));
      // We get 3 ExecuteSql requests:
      // 1. The initial attempt that carries a BeginTransaction option.
      // 2. The retry attempt that does not use a BeginTransaction option.
      // 3. The second UPDATE statement in the transaction that is only executed during the retry.
      assertEquals(3, mockSpanner.countRequestsOfType(ExecuteSqlRequest.class));
      assertEquals(1, mockSpanner.countRequestsOfType(CommitRequest.class));
      CommitRequest commit = mockSpanner.getRequestsOfType(CommitRequest.class).get(0);
      // The mutations should only be applied once.
      assertEquals(1, commit.getMutationsCount());
    }

    @SuppressWarnings("resource")
    @Test
    public void testTransactionManagerInlinedBeginTx() {
      DatabaseClient client =
          spanner.getDatabaseClient(DatabaseId.of("[PROJECT]", "[INSTANCE]", "[DATABASE]"));
      try (TransactionManager txMgr = client.transactionManager()) {
        TransactionContext txn = txMgr.begin();
        while (true) {
          try {
            assertThat(txn.executeUpdate(UPDATE_STATEMENT)).isEqualTo(UPDATE_COUNT);
            txMgr.commit();
            break;
          } catch (AbortedException e) {
            txn = txMgr.resetForRetry();
          }
        }
      }
      assertThat(countRequests(BeginTransactionRequest.class)).isEqualTo(0);
      assertThat(countTransactionsStarted()).isEqualTo(1);
    }

    @SuppressWarnings("resource")
    @Test
    public void testTransactionManagerInlinedBeginTxAborted() {
      DatabaseClient client =
          spanner.getDatabaseClient(DatabaseId.of("[PROJECT]", "[INSTANCE]", "[DATABASE]"));
      try (TransactionManager txMgr = client.transactionManager()) {
        TransactionContext txn = txMgr.begin();
        boolean first = true;
        while (true) {
          try {
            assertThat(txn.executeUpdate(UPDATE_STATEMENT)).isEqualTo(UPDATE_COUNT);
            if (first) {
              mockSpanner.abortAllTransactions();
              first = false;
            }
            txMgr.commit();
            break;
          } catch (AbortedException e) {
            txn = txMgr.resetForRetry();
          }
        }
      }
      assertThat(countRequests(BeginTransactionRequest.class)).isEqualTo(0);
      assertThat(countTransactionsStarted()).isEqualTo(2);
    }

    @SuppressWarnings("resource")
    @Test
    public void testTransactionManagerInlinedBeginTxWithOnlyMutations() {
      DatabaseClient client =
          spanner.getDatabaseClient(DatabaseId.of("[PROJECT]", "[INSTANCE]", "[DATABASE]"));
      try (TransactionManager txMgr = client.transactionManager()) {
        TransactionContext txn = txMgr.begin();
        while (true) {
          try {
            txn.buffer(Mutation.newInsertBuilder("FOO").set("ID").to(1L).build());
            txMgr.commit();
            break;
          } catch (AbortedException e) {
            txn = txMgr.resetForRetry();
          }
        }
      }
      assertThat(countRequests(BeginTransactionRequest.class)).isEqualTo(1);
      assertThat(countRequests(CommitRequest.class)).isEqualTo(1);
      assertThat(countTransactionsStarted()).isEqualTo(1);
    }

    @Test
    public void testTransactionManagerInlinedBeginTxWithError() {
      DatabaseClient client =
          spanner.getDatabaseClient(DatabaseId.of("[PROJECT]", "[INSTANCE]", "[DATABASE]"));
      try (TransactionManager txMgr = client.transactionManager()) {
        TransactionContext txn = txMgr.begin();
        while (true) {
          final TransactionContext txnToUse = txn;
          try {
            SpannerException e =
                assertThrows(
                    SpannerException.class, () -> txnToUse.executeUpdate(INVALID_UPDATE_STATEMENT));
            assertEquals(ErrorCode.INVALID_ARGUMENT, e.getErrorCode());
            assertEquals(UPDATE_COUNT, txnToUse.executeUpdate(UPDATE_STATEMENT));
            txMgr.commit();
            break;
          } catch (AbortedException e) {
            txn = txMgr.resetForRetry();
          }
        }
      }
      // The first statement will fail and not return a transaction id. This will trigger a retry of
      // the entire transaction, and the retry will do an explicit BeginTransaction RPC.
      assertThat(countRequests(BeginTransactionRequest.class)).isEqualTo(1);
      // The first statement will start a transaction, but it will never be returned to the client
      // as the update statement fails.
      assertThat(countTransactionsStarted()).isEqualTo(2);
    }

    @Test
    public void testTransactionManagerInlinedBeginTxWithUncaughtError() {
      DatabaseClient client =
          spanner.getDatabaseClient(DatabaseId.of("[PROJECT]", "[INSTANCE]", "[DATABASE]"));
      try (TransactionManager txMgr = client.transactionManager()) {
        TransactionContext txn = txMgr.begin();
        SpannerException e =
            assertThrows(SpannerException.class, () -> txn.executeUpdate(INVALID_UPDATE_STATEMENT));
        assertEquals(ErrorCode.INVALID_ARGUMENT, e.getErrorCode());
      }
      assertThat(countRequests(BeginTransactionRequest.class)).isEqualTo(0);
      assertThat(countTransactionsStarted()).isEqualTo(1);
    }

    @Test
    public void testInlinedBeginAsyncTxWithParallelQueries()
        throws InterruptedException, ExecutionException {
      final int numQueries = 100;
      final ScheduledExecutorService executor = Executors.newScheduledThreadPool(16);
      try {
        DatabaseClient client =
            spanner.getDatabaseClient(DatabaseId.of("[PROJECT]", "[INSTANCE]", "[DATABASE]"));
        ApiFuture<Long> updateCount =
            client
                .runAsync()
                .runAsync(
                    txn -> {
                      List<ApiFuture<Long>> futures = new ArrayList<>(numQueries);
                      List<ApiFuture<Void>> callbackFutures = new ArrayList<>(numQueries);
                      for (int i = 0; i < numQueries; i++) {
                        final SettableApiFuture<Long> res = SettableApiFuture.create();
                        try (AsyncResultSet rs = txn.executeQueryAsync(SELECT1)) {
                          callbackFutures.add(
                              rs.setCallback(
                                  executor,
                                  resultSet -> {
                                    try {
                                      while (true) {
                                        switch (resultSet.tryNext()) {
                                          case DONE:
                                            return CallbackResponse.DONE;
                                          case NOT_READY:
                                            return CallbackResponse.CONTINUE;
                                          case OK:
                                            res.set(resultSet.getLong(0));
                                            break;
                                        }
                                      }
                                    } catch (Throwable throwable) {
                                      res.setException(throwable);
                                      return CallbackResponse.DONE;
                                    }
                                  }));
                        }
                        futures.add(res);
                      }
                      return ApiFutures.transformAsync(
                          ApiFutures.allAsList(callbackFutures),
                          ignored ->
                              ApiFutures.transform(
                                  ApiFutures.allAsList(futures),
                                  input -> {
                                    long sum = 0L;
                                    for (Long value : input) {
                                      sum += value;
                                    }
                                    return sum;
                                  },
                                  MoreExecutors.directExecutor()),
                          MoreExecutors.directExecutor());
                    },
                    executor);
        assertThat(updateCount.get()).isEqualTo((long) numQueries);
        assertThat(countRequests(BeginTransactionRequest.class)).isEqualTo(0);
        assertThat(countTransactionsStarted()).isEqualTo(1);
      } finally {
        executor.shutdownNow();
      }
    }

    private Spanner createWarmedSingleThreadAsyncSpanner(
        SpannerOptions.CloseableExecutorProvider singleThreadAsyncProvider) {
      Spanner singleThreadSpanner =
          SpannerOptions.newBuilder()
              .setProjectId("[PROJECT]")
              .setChannelProvider(channelProvider)
              .setCredentials(NoCredentials.getInstance())
              .setTrackTransactionStarter()
              .setAsyncExecutorProvider(singleThreadAsyncProvider)
              .setSessionPoolOption(
                  SessionPoolOptions.newBuilder()
                      .setSkipVerifyingBeginTransactionForMuxRW(true)
                      .build())
              .build()
              .getService();
      DatabaseClient client =
          singleThreadSpanner.getDatabaseClient(
              DatabaseId.of("[PROJECT]", "[INSTANCE]", "[DATABASE]"));
      // Warm up the session before freezing the mock server.
      try (ResultSet warmupResultSet = client.singleUse().executeQuery(SELECT1)) {
        while (warmupResultSet.next()) {}
      }
      mockSpanner.clearRequests();
      return singleThreadSpanner;
    }

    private static AsyncResultSet.ReadyCallback drainIgnoringSpannerExceptionCallback() {
      return cursor -> {
        try {
          while (true) {
            switch (cursor.tryNext()) {
              case OK:
                break;
              case NOT_READY:
                return CallbackResponse.CONTINUE;
              case DONE:
                return CallbackResponse.DONE;
            }
          }
        } catch (SpannerException ignored) {
          return CallbackResponse.DONE;
        }
      };
    }

    @Test(timeout = 10_000L)
    public void testInlinedBeginAsyncQueriesAndReadsDoNotDeadlockOnSingleThreadAsyncPool()
        throws Exception {
      final int queryCount = 8;
      final int readCount = 8;
      ExecutorService runnerExecutor = Executors.newSingleThreadExecutor();
      ExecutorService callbackExecutor = Executors.newSingleThreadExecutor();
      try (SpannerOptions.CloseableExecutorProvider singleThreadAsyncProvider =
              SpannerOptions.createAsyncExecutorProvider(1, 60L, TimeUnit.SECONDS);
          Spanner singleThreadSpanner =
              createWarmedSingleThreadAsyncSpanner(singleThreadAsyncProvider)) {
        DatabaseClient client =
            singleThreadSpanner.getDatabaseClient(
                DatabaseId.of("[PROJECT]", "[INSTANCE]", "[DATABASE]"));

        CountDownLatch allOperationsSubmittedLatch = new CountDownLatch(1);
        mockSpanner.freeze();
        try {
          ApiFuture<Long> totalFuture =
              client
                  .runAsync()
                  .runAsync(
                      transaction -> {
                        List<ApiFuture<List<Long>>> operationFutures =
                            new ArrayList<>(queryCount + readCount);
                        for (int index = 0; index < queryCount; index++) {
                          try (AsyncResultSet resultSet = transaction.executeQueryAsync(SELECT1)) {
                            operationFutures.add(
                                resultSet.toListAsync(
                                    reader -> reader.getLong(0), callbackExecutor));
                          }
                        }
                        for (int index = 0; index < readCount; index++) {
                          try (AsyncResultSet resultSet =
                              transaction.readAsync(
                                  "FOO", KeySet.all(), Collections.singletonList("ID"))) {
                            operationFutures.add(
                                resultSet.toListAsync(
                                    reader -> reader.getLong(0), callbackExecutor));
                          }
                        }
                        allOperationsSubmittedLatch.countDown();
                        return ApiFutures.transform(
                            ApiFutures.allAsList(operationFutures),
                            results -> {
                              long sum = 0L;
                              for (List<Long> rows : results) {
                                for (Long value : rows) {
                                  sum += value;
                                }
                              }
                              return sum;
                            },
                            MoreExecutors.directExecutor());
                      },
                      runnerExecutor);

          assertTrue(allOperationsSubmittedLatch.await(5, TimeUnit.SECONDS));
          mockSpanner.waitForRequestsToContain(ExecuteSqlRequest.class, 5000);
          // All 15 sibling operations must suspend without blocking the 1-thread async executor.
          assertTrue(
              singleThreadAsyncProvider.getExecutor().submit(() -> true).get(5, TimeUnit.SECONDS));
          assertEquals(1, countRequests(ExecuteSqlRequest.class));
          assertEquals(0, countRequests(ReadRequest.class));

          mockSpanner.unfreeze();

          assertEquals(Long.valueOf(queryCount + readCount), totalFuture.get(10, TimeUnit.SECONDS));
          assertEquals(0, countRequests(BeginTransactionRequest.class));
          assertEquals(queryCount, countRequests(ExecuteSqlRequest.class));
          assertEquals(readCount, countRequests(ReadRequest.class));
          assertEquals(1, countRequests(CommitRequest.class));
          assertEquals(1, countTransactionsStarted());
        } finally {
          mockSpanner.unfreeze();
        }
      } finally {
        callbackExecutor.shutdownNow();
        runnerExecutor.shutdownNow();
      }
    }

    @Test(timeout = 10_000L)
    public void testInlinedBeginAsyncReadRowCallsDoNotDeadlockOnSingleThreadAsyncPool()
        throws Exception {
      final int readRowCount = 8;
      final int queryCount = 8;
      ExecutorService runnerExecutor = Executors.newSingleThreadExecutor();
      ExecutorService callbackExecutor = Executors.newSingleThreadExecutor();
      try (SpannerOptions.CloseableExecutorProvider singleThreadAsyncProvider =
              SpannerOptions.createAsyncExecutorProvider(1, 60L, TimeUnit.SECONDS);
          Spanner singleThreadSpanner =
              createWarmedSingleThreadAsyncSpanner(singleThreadAsyncProvider)) {
        DatabaseClient client =
            singleThreadSpanner.getDatabaseClient(
                DatabaseId.of("[PROJECT]", "[INSTANCE]", "[DATABASE]"));

        CountDownLatch submittedLatch = new CountDownLatch(1);
        mockSpanner.freeze();
        try {
          ApiFuture<Long> totalFuture =
              client
                  .runAsync()
                  .runAsync(
                      transaction -> {
                        // readRowAsync uses MoreExecutors.directExecutor() for its callback.
                        List<ApiFuture<Long>> operationFutures =
                            new ArrayList<>(readRowCount + queryCount);
                        for (int index = 0; index < readRowCount; index++) {
                          operationFutures.add(
                              ApiFutures.transform(
                                  transaction.readRowAsync(
                                      "FOO", Key.of(1L), Collections.singletonList("BAR")),
                                  row -> row.getLong(0),
                                  MoreExecutors.directExecutor()));
                        }
                        for (int index = 0; index < queryCount; index++) {
                          try (AsyncResultSet resultSet = transaction.executeQueryAsync(SELECT1)) {
                            operationFutures.add(
                                ApiFutures.transform(
                                    resultSet.toListAsync(
                                        reader -> reader.getLong(0), callbackExecutor),
                                    rows -> rows.get(0),
                                    MoreExecutors.directExecutor()));
                          }
                        }
                        submittedLatch.countDown();
                        return ApiFutures.transform(
                            ApiFutures.allAsList(operationFutures),
                            values -> {
                              long sum = 0L;
                              for (Long value : values) {
                                sum += value;
                              }
                              return sum;
                            },
                            MoreExecutors.directExecutor());
                      },
                      runnerExecutor);

          assertTrue(submittedLatch.await(5, TimeUnit.SECONDS));
          mockSpanner.waitForRequestsToContain(ReadRequest.class, 5000);
          assertTrue(
              singleThreadAsyncProvider.getExecutor().submit(() -> true).get(5, TimeUnit.SECONDS));
          assertEquals(1, countRequests(ReadRequest.class));
          assertEquals(0, countRequests(ExecuteSqlRequest.class));

          mockSpanner.unfreeze();

          assertEquals(
              Long.valueOf(readRowCount + queryCount), totalFuture.get(10, TimeUnit.SECONDS));
          assertEquals(0, countRequests(BeginTransactionRequest.class));
          assertEquals(readRowCount, countRequests(ReadRequest.class));
          assertEquals(queryCount, countRequests(ExecuteSqlRequest.class));
          assertEquals(1, countRequests(CommitRequest.class));
        } finally {
          mockSpanner.unfreeze();
        }
      } finally {
        callbackExecutor.shutdownNow();
        runnerExecutor.shutdownNow();
      }
    }

    @Test(timeout = 10_000L)
    public void testInlinedBeginAsyncSiblingCancelWhileClaimantFrozenDoesNotFailTransaction()
        throws Exception {
      ExecutorService runnerExecutor = Executors.newSingleThreadExecutor();
      ExecutorService callbackExecutor = Executors.newSingleThreadExecutor();
      try (SpannerOptions.CloseableExecutorProvider singleThreadAsyncProvider =
              SpannerOptions.createAsyncExecutorProvider(1, 60L, TimeUnit.SECONDS);
          Spanner singleThreadSpanner =
              createWarmedSingleThreadAsyncSpanner(singleThreadAsyncProvider)) {
        DatabaseClient client =
            singleThreadSpanner.getDatabaseClient(
                DatabaseId.of("[PROJECT]", "[INSTANCE]", "[DATABASE]"));

        CountDownLatch submittedLatch = new CountDownLatch(1);
        AtomicReference<AsyncResultSet> cancelledSiblingReference = new AtomicReference<>();
        AtomicReference<ApiFuture<Void>> cancelledSiblingFutureReference = new AtomicReference<>();
        mockSpanner.freeze();
        try {
          ApiFuture<Long> totalFuture =
              client
                  .runAsync()
                  .runAsync(
                      transaction -> {
                        ApiFuture<List<Long>> claimantFuture;
                        try (AsyncResultSet claimantResultSet =
                            transaction.executeQueryAsync(SELECT1)) {
                          claimantFuture =
                              claimantResultSet.toListAsync(
                                  reader -> reader.getLong(0), callbackExecutor);
                        }
                        try (AsyncResultSet cancelledSibling =
                            transaction.executeQueryAsync(SELECT1)) {
                          cancelledSiblingReference.set(cancelledSibling);
                          cancelledSiblingFutureReference.set(
                              cancelledSibling.setCallback(
                                  callbackExecutor, drainIgnoringSpannerExceptionCallback()));
                        }
                        ApiFuture<List<Long>> remainingSiblingFuture;
                        try (AsyncResultSet remainingSibling =
                            transaction.executeQueryAsync(SELECT1)) {
                          remainingSiblingFuture =
                              remainingSibling.toListAsync(
                                  reader -> reader.getLong(0), callbackExecutor);
                        }
                        submittedLatch.countDown();
                        return ApiFutures.transform(
                            ApiFutures.allAsList(
                                Arrays.asList(claimantFuture, remainingSiblingFuture)),
                            lists -> lists.get(0).get(0) + lists.get(1).get(0),
                            MoreExecutors.directExecutor());
                      },
                      runnerExecutor);

          assertTrue(submittedLatch.await(5, TimeUnit.SECONDS));
          mockSpanner.waitForRequestsToContain(ExecuteSqlRequest.class, 5000);
          ScheduledThreadPoolExecutor asyncScheduler =
              (ScheduledThreadPoolExecutor) singleThreadAsyncProvider.getExecutor();
          assertTrue(asyncScheduler.submit(() -> true).get(5, TimeUnit.SECONDS));
          assertEquals(2, asyncScheduler.getQueue().size());

          cancelledSiblingReference.get().cancel();
          ExecutionException cancelException =
              assertThrows(
                  ExecutionException.class,
                  () -> cancelledSiblingFutureReference.get().get(5, TimeUnit.SECONDS));
          assertEquals(
              ErrorCode.CANCELLED, ((SpannerException) cancelException.getCause()).getErrorCode());
          assertEquals(1, asyncScheduler.getQueue().size());

          mockSpanner.unfreeze();

          assertEquals(Long.valueOf(2L), totalFuture.get(10, TimeUnit.SECONDS));
          assertEquals(0, countRequests(BeginTransactionRequest.class));
          assertEquals(2, countRequests(ExecuteSqlRequest.class));
          assertEquals(1, countRequests(CommitRequest.class));
        } finally {
          mockSpanner.unfreeze();
        }
      } finally {
        callbackExecutor.shutdownNow();
        runnerExecutor.shutdownNow();
      }
    }

    @Test(timeout = 10_000L)
    public void testInlinedBeginAsyncClaimantCancelUnblocksSuspendedSiblingWithFailedPrecondition()
        throws Exception {
      ExecutorService runnerExecutor = Executors.newSingleThreadExecutor();
      ExecutorService callbackExecutor = Executors.newSingleThreadExecutor();
      try (SpannerOptions.CloseableExecutorProvider singleThreadAsyncProvider =
              SpannerOptions.createAsyncExecutorProvider(1, 60L, TimeUnit.SECONDS);
          Spanner singleThreadSpanner =
              createWarmedSingleThreadAsyncSpanner(singleThreadAsyncProvider)) {
        DatabaseClient client =
            singleThreadSpanner.getDatabaseClient(
                DatabaseId.of("[PROJECT]", "[INSTANCE]", "[DATABASE]"));

        CountDownLatch submittedLatch = new CountDownLatch(1);
        AtomicReference<AsyncResultSet> claimantReference = new AtomicReference<>();
        AtomicReference<ApiFuture<Void>> claimantFutureReference = new AtomicReference<>();
        AtomicReference<ApiFuture<List<Long>>> siblingFutureReference = new AtomicReference<>();
        mockSpanner.freeze();
        try {
          ApiFuture<Void> transactionFuture =
              client
                  .runAsync()
                  .runAsync(
                      transaction -> {
                        try (AsyncResultSet claimantResultSet =
                            transaction.executeQueryAsync(SELECT1)) {
                          claimantReference.set(claimantResultSet);
                          claimantFutureReference.set(
                              claimantResultSet.setCallback(
                                  callbackExecutor, drainIgnoringSpannerExceptionCallback()));
                        }
                        ApiFuture<List<Long>> siblingFuture;
                        try (AsyncResultSet siblingResultSet =
                            transaction.executeQueryAsync(SELECT1)) {
                          siblingFuture =
                              siblingResultSet.toListAsync(
                                  reader -> reader.getLong(0), callbackExecutor);
                        }
                        siblingFutureReference.set(siblingFuture);
                        submittedLatch.countDown();
                        return ApiFutures.transform(
                            siblingFuture, ignored -> null, MoreExecutors.directExecutor());
                      },
                      runnerExecutor);

          assertTrue(submittedLatch.await(5, TimeUnit.SECONDS));
          mockSpanner.waitForRequestsToContain(ExecuteSqlRequest.class, 5000);
          assertTrue(
              singleThreadAsyncProvider.getExecutor().submit(() -> true).get(5, TimeUnit.SECONDS));

          // Cancelling the claimant while the server is still frozen must immediately unblock the
          // suspended sibling with FAILED_PRECONDITION rather than waiting for the 60s timeout.
          claimantReference.get().cancel();

          ExecutionException claimantException =
              assertThrows(
                  ExecutionException.class,
                  () -> claimantFutureReference.get().get(5, TimeUnit.SECONDS));
          assertEquals(
              ErrorCode.CANCELLED,
              ((SpannerException) claimantException.getCause()).getErrorCode());

          ExecutionException siblingException =
              assertThrows(
                  ExecutionException.class,
                  () -> siblingFutureReference.get().get(5, TimeUnit.SECONDS));
          assertEquals(
              ErrorCode.FAILED_PRECONDITION,
              ((SpannerException) siblingException.getCause()).getErrorCode());

          ExecutionException transactionException =
              assertThrows(
                  ExecutionException.class, () -> transactionFuture.get(5, TimeUnit.SECONDS));
          assertEquals(
              ErrorCode.FAILED_PRECONDITION,
              ((SpannerException) transactionException.getCause()).getErrorCode());
          assertEquals(1, countRequests(ExecuteSqlRequest.class));
        } finally {
          mockSpanner.unfreeze();
        }
      } finally {
        callbackExecutor.shutdownNow();
        runnerExecutor.shutdownNow();
      }
    }

    @Test(timeout = 10_000L)
    public void testInlinedBeginAsyncClaimantFailureRetriesSuspendedSiblingOnSingleThreadPool()
        throws Exception {
      ExecutorService runnerExecutor = Executors.newSingleThreadExecutor();
      ExecutorService callbackExecutor = Executors.newSingleThreadExecutor();
      try (SpannerOptions.CloseableExecutorProvider singleThreadAsyncProvider =
              SpannerOptions.createAsyncExecutorProvider(1, 60L, TimeUnit.SECONDS);
          Spanner singleThreadSpanner =
              createWarmedSingleThreadAsyncSpanner(singleThreadAsyncProvider)) {
        DatabaseClient client =
            singleThreadSpanner.getDatabaseClient(
                DatabaseId.of("[PROJECT]", "[INSTANCE]", "[DATABASE]"));

        AtomicInteger attempts = new AtomicInteger();
        CountDownLatch attemptOneSubmittedLatch = new CountDownLatch(1);
        mockSpanner.freeze();
        try {
          ApiFuture<Long> resultFuture =
              client
                  .runAsync()
                  .runAsync(
                      transaction -> {
                        if (attempts.incrementAndGet() == 1) {
                          ApiFuture<List<Long>> failingClaimantFuture;
                          try (AsyncResultSet claimantResultSet =
                              transaction.executeQueryAsync(INVALID_SELECT)) {
                            failingClaimantFuture =
                                claimantResultSet.toListAsync(
                                    reader -> reader.getLong(0), callbackExecutor);
                          }
                          ApiFuture<List<Long>> siblingFuture;
                          try (AsyncResultSet siblingResultSet =
                              transaction.executeQueryAsync(SELECT1)) {
                            siblingFuture =
                                siblingResultSet.toListAsync(
                                    reader -> reader.getLong(0), callbackExecutor);
                          }
                          attemptOneSubmittedLatch.countDown();
                          // Swallow the claimant's INVALID_ARGUMENT so the suspended sibling's
                          // AbortedException triggers a transaction retry with explicit begin.
                          ApiFuture<List<Long>> ignoredClaimant =
                              ApiFutures.catching(
                                  failingClaimantFuture,
                                  SpannerException.class,
                                  ignored -> Collections.emptyList(),
                                  MoreExecutors.directExecutor());
                          return ApiFutures.transformAsync(
                              ignoredClaimant,
                              ignored ->
                                  ApiFutures.transform(
                                      siblingFuture,
                                      rows -> rows.get(0),
                                      MoreExecutors.directExecutor()),
                              MoreExecutors.directExecutor());
                        }
                        try (AsyncResultSet retryResultSet =
                            transaction.executeQueryAsync(SELECT1)) {
                          return ApiFutures.transform(
                              retryResultSet.toListAsync(
                                  reader -> reader.getLong(0), callbackExecutor),
                              rows -> rows.get(0),
                              MoreExecutors.directExecutor());
                        }
                      },
                      runnerExecutor);

          assertTrue(attemptOneSubmittedLatch.await(5, TimeUnit.SECONDS));
          mockSpanner.waitForRequestsToContain(ExecuteSqlRequest.class, 5000);
          assertTrue(
              singleThreadAsyncProvider.getExecutor().submit(() -> true).get(5, TimeUnit.SECONDS));
          assertFalse(resultFuture.isDone());

          mockSpanner.unfreeze();

          assertEquals(Long.valueOf(1L), resultFuture.get(10, TimeUnit.SECONDS));
          assertEquals(2, attempts.get());
          assertEquals(1, countRequests(BeginTransactionRequest.class));
          assertEquals(1, countRequests(CommitRequest.class));
        } finally {
          mockSpanner.unfreeze();
        }
      } finally {
        callbackExecutor.shutdownNow();
        runnerExecutor.shutdownNow();
      }
    }

    @Test(timeout = 10_000L)
    public void testInlinedBeginAsyncUpdateClaimantWithSuspendedQuerySiblingOnSingleThreadPool()
        throws Exception {
      ExecutorService runnerExecutor = Executors.newSingleThreadExecutor();
      ExecutorService callbackExecutor = Executors.newSingleThreadExecutor();
      try (SpannerOptions.CloseableExecutorProvider singleThreadAsyncProvider =
              SpannerOptions.createAsyncExecutorProvider(1, 60L, TimeUnit.SECONDS);
          Spanner singleThreadSpanner =
              createWarmedSingleThreadAsyncSpanner(singleThreadAsyncProvider)) {
        DatabaseClient client =
            singleThreadSpanner.getDatabaseClient(
                DatabaseId.of("[PROJECT]", "[INSTANCE]", "[DATABASE]"));

        CountDownLatch submittedLatch = new CountDownLatch(1);
        mockSpanner.freeze();
        try {
          ApiFuture<Long> totalFuture =
              client
                  .runAsync()
                  .runAsync(
                      transaction -> {
                        ApiFuture<Long> updateFuture =
                            transaction.executeUpdateAsync(UPDATE_STATEMENT);
                        ApiFuture<List<Long>> queryFuture;
                        try (AsyncResultSet queryResultSet =
                            transaction.executeQueryAsync(SELECT1)) {
                          queryFuture =
                              queryResultSet.toListAsync(
                                  reader -> reader.getLong(0), callbackExecutor);
                        }
                        submittedLatch.countDown();
                        return ApiFutures.transformAsync(
                            updateFuture,
                            updateCount ->
                                ApiFutures.transform(
                                    queryFuture,
                                    rows -> updateCount + rows.get(0),
                                    MoreExecutors.directExecutor()),
                            MoreExecutors.directExecutor());
                      },
                      runnerExecutor);

          assertTrue(submittedLatch.await(5, TimeUnit.SECONDS));
          mockSpanner.waitForRequestsToContain(ExecuteSqlRequest.class, 5000);
          assertTrue(
              singleThreadAsyncProvider.getExecutor().submit(() -> true).get(5, TimeUnit.SECONDS));
          assertEquals(1, countRequests(ExecuteSqlRequest.class));

          mockSpanner.unfreeze();

          assertEquals(Long.valueOf(UPDATE_COUNT + 1L), totalFuture.get(5, TimeUnit.SECONDS));
          assertEquals(0, countRequests(BeginTransactionRequest.class));
          assertEquals(2, countRequests(ExecuteSqlRequest.class));
          assertEquals(1, countRequests(CommitRequest.class));
        } finally {
          mockSpanner.unfreeze();
        }
      } finally {
        callbackExecutor.shutdownNow();
        runnerExecutor.shutdownNow();
      }
    }

    private static void waitForExecuteSqlRequest() {
      try {
        mockSpanner.waitForRequestsToContain(ExecuteSqlRequest.class, 5000);
      } catch (InterruptedException interruptedException) {
        Thread.currentThread().interrupt();
        throw new AssertionError(interruptedException);
      } catch (Exception exception) {
        throw new AssertionError(exception);
      }
    }

    @Test(timeout = 10_000L)
    public void testInlinedBeginMixedAsyncQueryAndDmlSiblingsDoNotDeadlockOnSingleThreadPool()
        throws Exception {
      ExecutorService runnerExecutor = Executors.newSingleThreadExecutor();
      ExecutorService callbackExecutor = Executors.newSingleThreadExecutor();
      try (SpannerOptions.CloseableExecutorProvider singleThreadAsyncProvider =
              SpannerOptions.createAsyncExecutorProvider(1, 60L, TimeUnit.SECONDS);
          Spanner singleThreadSpanner =
              createWarmedSingleThreadAsyncSpanner(singleThreadAsyncProvider)) {
        DatabaseClient client =
            singleThreadSpanner.getDatabaseClient(
                DatabaseId.of("[PROJECT]", "[INSTANCE]", "[DATABASE]"));

        CountDownLatch submittedLatch = new CountDownLatch(1);
        mockSpanner.freeze();
        try {
          ApiFuture<Long> totalFuture =
              client
                  .runAsync()
                  .runAsync(
                      transaction -> {
                        ApiFuture<List<Long>> claimantQueryFuture;
                        try (AsyncResultSet claimantResultSet =
                            transaction.executeQueryAsync(SELECT1)) {
                          claimantQueryFuture =
                              claimantResultSet.toListAsync(
                                  reader -> reader.getLong(0), callbackExecutor);
                        }
                        waitForExecuteSqlRequest();
                        ApiFuture<List<Long>> siblingQueryFuture;
                        try (AsyncResultSet siblingResultSet =
                            transaction.executeQueryAsync(SELECT1)) {
                          siblingQueryFuture =
                              siblingResultSet.toListAsync(
                                  reader -> reader.getLong(0), callbackExecutor);
                        }
                        // Both executeUpdateAsync and batchUpdateAsync must return immediately
                        // without blocking while the claimant query is still frozen on the server.
                        ApiFuture<Long> updateFuture =
                            transaction.executeUpdateAsync(UPDATE_STATEMENT);
                        ApiFuture<long[]> batchUpdateFuture =
                            transaction.batchUpdateAsync(
                                Arrays.asList(UPDATE_STATEMENT, UPDATE_STATEMENT));
                        submittedLatch.countDown();
                        return ApiFutures.transformAsync(
                            ApiFutures.allAsList(
                                Arrays.asList(claimantQueryFuture, siblingQueryFuture)),
                            queryResults ->
                                ApiFutures.transformAsync(
                                    updateFuture,
                                    updateCount ->
                                        ApiFutures.transform(
                                            batchUpdateFuture,
                                            batchCounts ->
                                                queryResults.get(0).get(0)
                                                    + queryResults.get(1).get(0)
                                                    + updateCount
                                                    + batchCounts[0]
                                                    + batchCounts[1],
                                            MoreExecutors.directExecutor()),
                                    MoreExecutors.directExecutor()),
                            MoreExecutors.directExecutor());
                      },
                      runnerExecutor);

          assertTrue(submittedLatch.await(5, TimeUnit.SECONDS));
          assertTrue(
              singleThreadAsyncProvider.getExecutor().submit(() -> true).get(5, TimeUnit.SECONDS));
          assertEquals(1, countRequests(ExecuteSqlRequest.class));
          assertEquals(0, countRequests(ExecuteBatchDmlRequest.class));

          mockSpanner.unfreeze();

          assertEquals(Long.valueOf(2L + 3L * UPDATE_COUNT), totalFuture.get(10, TimeUnit.SECONDS));
          assertEquals(0, countRequests(BeginTransactionRequest.class));
          assertEquals(3, countRequests(ExecuteSqlRequest.class));
          assertEquals(1, countRequests(ExecuteBatchDmlRequest.class));
          assertEquals(1, countRequests(CommitRequest.class));
          assertEquals(1, countTransactionsStarted());
        } finally {
          mockSpanner.unfreeze();
        }
      } finally {
        callbackExecutor.shutdownNow();
        runnerExecutor.shutdownNow();
      }
    }

    @Test(timeout = 10_000L)
    public void testInlinedBeginFireAndForgetSuspendedDmlSiblingsFinishBeforeCommit()
        throws Exception {
      ExecutorService runnerExecutor = Executors.newSingleThreadExecutor();
      try (SpannerOptions.CloseableExecutorProvider singleThreadAsyncProvider =
              SpannerOptions.createAsyncExecutorProvider(1, 60L, TimeUnit.SECONDS);
          Spanner singleThreadSpanner =
              createWarmedSingleThreadAsyncSpanner(singleThreadAsyncProvider)) {
        DatabaseClient client =
            singleThreadSpanner.getDatabaseClient(
                DatabaseId.of("[PROJECT]", "[INSTANCE]", "[DATABASE]"));

        CountDownLatch submittedLatch = new CountDownLatch(1);
        mockSpanner.freeze();
        try {
          ApiFuture<Long> resultFuture =
              client
                  .runAsync()
                  .runAsync(
                      transaction -> {
                        ApiFuture<Long> claimantFuture =
                            transaction.executeUpdateAsync(UPDATE_STATEMENT);
                        transaction.executeUpdateAsync(UPDATE_STATEMENT);
                        transaction.batchUpdateAsync(Collections.singletonList(UPDATE_STATEMENT));
                        submittedLatch.countDown();
                        return claimantFuture;
                      },
                      runnerExecutor);

          assertTrue(submittedLatch.await(5, TimeUnit.SECONDS));
          mockSpanner.waitForRequestsToContain(ExecuteSqlRequest.class, 5000);
          assertTrue(
              singleThreadAsyncProvider.getExecutor().submit(() -> true).get(5, TimeUnit.SECONDS));
          assertEquals(1, countRequests(ExecuteSqlRequest.class));
          assertEquals(0, countRequests(ExecuteBatchDmlRequest.class));

          mockSpanner.unfreeze();

          assertEquals(Long.valueOf(UPDATE_COUNT), resultFuture.get(10, TimeUnit.SECONDS));
          assertEquals(0, countRequests(BeginTransactionRequest.class));
          assertEquals(2, countRequests(ExecuteSqlRequest.class));
          assertEquals(1, countRequests(ExecuteBatchDmlRequest.class));
          assertEquals(1, countRequests(CommitRequest.class));
          List<AbstractMessage> requests = mockSpanner.getRequests();
          assertTrue(requests.get(requests.size() - 1) instanceof CommitRequest);
        } finally {
          mockSpanner.unfreeze();
        }
      } finally {
        runnerExecutor.shutdownNow();
      }
    }

    @Test(timeout = 10_000L)
    public void testInlinedBeginAsyncDmlSiblingClaimantFailureRetriesOnSingleThreadPool()
        throws Exception {
      ExecutorService runnerExecutor = Executors.newSingleThreadExecutor();
      ExecutorService callbackExecutor = Executors.newSingleThreadExecutor();
      try (SpannerOptions.CloseableExecutorProvider singleThreadAsyncProvider =
              SpannerOptions.createAsyncExecutorProvider(1, 60L, TimeUnit.SECONDS);
          Spanner singleThreadSpanner =
              createWarmedSingleThreadAsyncSpanner(singleThreadAsyncProvider)) {
        DatabaseClient client =
            singleThreadSpanner.getDatabaseClient(
                DatabaseId.of("[PROJECT]", "[INSTANCE]", "[DATABASE]"));

        AtomicInteger attempts = new AtomicInteger();
        CountDownLatch attemptOneSubmittedLatch = new CountDownLatch(1);
        mockSpanner.freeze();
        try {
          ApiFuture<Long> resultFuture =
              client
                  .runAsync()
                  .runAsync(
                      transaction -> {
                        if (attempts.incrementAndGet() == 1) {
                          ApiFuture<List<Long>> claimantFuture;
                          try (AsyncResultSet claimantResultSet =
                              transaction.executeQueryAsync(INVALID_SELECT)) {
                            claimantFuture =
                                claimantResultSet.toListAsync(
                                    reader -> reader.getLong(0), callbackExecutor);
                          }
                          waitForExecuteSqlRequest();
                          ApiFuture<Long> siblingUpdateFuture =
                              transaction.executeUpdateAsync(UPDATE_STATEMENT);
                          attemptOneSubmittedLatch.countDown();
                          ApiFuture<List<Long>> ignoredClaimant =
                              ApiFutures.catching(
                                  claimantFuture,
                                  SpannerException.class,
                                  ignored -> Collections.emptyList(),
                                  MoreExecutors.directExecutor());
                          return ApiFutures.transformAsync(
                              ignoredClaimant,
                              ignored -> siblingUpdateFuture,
                              MoreExecutors.directExecutor());
                        }
                        return transaction.executeUpdateAsync(UPDATE_STATEMENT);
                      },
                      runnerExecutor);

          assertTrue(attemptOneSubmittedLatch.await(5, TimeUnit.SECONDS));
          assertTrue(
              singleThreadAsyncProvider.getExecutor().submit(() -> true).get(5, TimeUnit.SECONDS));
          assertEquals(1, countRequests(ExecuteSqlRequest.class));
          assertFalse(resultFuture.isDone());

          mockSpanner.unfreeze();

          assertEquals(Long.valueOf(UPDATE_COUNT), resultFuture.get(10, TimeUnit.SECONDS));
          assertEquals(2, attempts.get());
          assertEquals(1, countRequests(BeginTransactionRequest.class));
          assertEquals(2, countRequests(ExecuteSqlRequest.class));
          assertEquals(1, countRequests(CommitRequest.class));
        } finally {
          mockSpanner.unfreeze();
        }
      } finally {
        callbackExecutor.shutdownNow();
        runnerExecutor.shutdownNow();
      }
    }

    @Test(timeout = 10_000L)
    public void testInlinedBeginAsyncDmlSiblingCancelWhileClaimantFrozenDoesNotFailTransaction()
        throws Exception {
      ExecutorService runnerExecutor = Executors.newSingleThreadExecutor();
      ExecutorService callbackExecutor = Executors.newSingleThreadExecutor();
      try (SpannerOptions.CloseableExecutorProvider singleThreadAsyncProvider =
              SpannerOptions.createAsyncExecutorProvider(1, 60L, TimeUnit.SECONDS);
          Spanner singleThreadSpanner =
              createWarmedSingleThreadAsyncSpanner(singleThreadAsyncProvider)) {
        DatabaseClient client =
            singleThreadSpanner.getDatabaseClient(
                DatabaseId.of("[PROJECT]", "[INSTANCE]", "[DATABASE]"));

        CountDownLatch submittedLatch = new CountDownLatch(1);
        AtomicReference<ApiFuture<Long>> cancelledUpdateReference = new AtomicReference<>();
        mockSpanner.freeze();
        try {
          ApiFuture<Long> totalFuture =
              client
                  .runAsync()
                  .runAsync(
                      transaction -> {
                        ApiFuture<List<Long>> claimantFuture;
                        try (AsyncResultSet claimantResultSet =
                            transaction.executeQueryAsync(SELECT1)) {
                          claimantFuture =
                              claimantResultSet.toListAsync(
                                  reader -> reader.getLong(0), callbackExecutor);
                        }
                        waitForExecuteSqlRequest();
                        cancelledUpdateReference.set(
                            transaction.executeUpdateAsync(UPDATE_STATEMENT));
                        ApiFuture<Long> remainingUpdateFuture =
                            transaction.executeUpdateAsync(UPDATE_STATEMENT);
                        submittedLatch.countDown();
                        return ApiFutures.transformAsync(
                            claimantFuture,
                            rows ->
                                ApiFutures.transform(
                                    remainingUpdateFuture,
                                    updateCount -> rows.get(0) + updateCount,
                                    MoreExecutors.directExecutor()),
                            MoreExecutors.directExecutor());
                      },
                      runnerExecutor);

          assertTrue(submittedLatch.await(5, TimeUnit.SECONDS));
          ScheduledThreadPoolExecutor asyncScheduler =
              (ScheduledThreadPoolExecutor) singleThreadAsyncProvider.getExecutor();
          assertTrue(asyncScheduler.submit(() -> true).get(5, TimeUnit.SECONDS));
          assertEquals(1, asyncScheduler.getQueue().size());

          assertTrue(cancelledUpdateReference.get().cancel(true));
          assertEquals(1, asyncScheduler.getQueue().size());

          mockSpanner.unfreeze();

          assertEquals(Long.valueOf(1L + UPDATE_COUNT), totalFuture.get(10, TimeUnit.SECONDS));
          assertEquals(0, countRequests(BeginTransactionRequest.class));
          assertEquals(2, countRequests(ExecuteSqlRequest.class));
          assertEquals(1, countRequests(CommitRequest.class));
        } finally {
          mockSpanner.unfreeze();
        }
      } finally {
        callbackExecutor.shutdownNow();
        runnerExecutor.shutdownNow();
      }
    }

    @Test(timeout = 10_000L)
    public void testInlinedBeginAsyncDmlSubmittedOnSingleThreadAsyncPoolDoesNotDeadlock()
        throws Exception {
      ExecutorService runnerExecutor = Executors.newSingleThreadExecutor();
      ExecutorService callbackExecutor = Executors.newSingleThreadExecutor();
      try (SpannerOptions.CloseableExecutorProvider singleThreadAsyncProvider =
              SpannerOptions.createAsyncExecutorProvider(1, 60L, TimeUnit.SECONDS);
          Spanner singleThreadSpanner =
              createWarmedSingleThreadAsyncSpanner(singleThreadAsyncProvider)) {
        DatabaseClient client =
            singleThreadSpanner.getDatabaseClient(
                DatabaseId.of("[PROJECT]", "[INSTANCE]", "[DATABASE]"));

        CountDownLatch submittedLatch = new CountDownLatch(1);
        mockSpanner.freeze();
        try {
          ApiFuture<Long> totalFuture =
              client
                  .runAsync()
                  .runAsync(
                      transaction -> {
                        ApiFuture<List<Long>> claimantFuture;
                        try (AsyncResultSet claimantResultSet =
                            transaction.executeQueryAsync(SELECT1)) {
                          claimantFuture =
                              claimantResultSet.toListAsync(
                                  reader -> reader.getLong(0), callbackExecutor);
                        }
                        waitForExecuteSqlRequest();
                        // Submit executeUpdateAsync directly onto the sole async executor thread
                        // while the claimant query is frozen; it must return without blocking that
                        // thread so the claimant's row producer can run once unfrozen.
                        ApiFuture<Long> updateFuture;
                        try {
                          updateFuture =
                              singleThreadAsyncProvider
                                  .getExecutor()
                                  .submit(() -> transaction.executeUpdateAsync(UPDATE_STATEMENT))
                                  .get(5, TimeUnit.SECONDS);
                        } catch (InterruptedException interruptedException) {
                          Thread.currentThread().interrupt();
                          throw new AssertionError(interruptedException);
                        } catch (Exception exception) {
                          throw new AssertionError(exception);
                        }
                        submittedLatch.countDown();
                        return ApiFutures.transformAsync(
                            claimantFuture,
                            rows ->
                                ApiFutures.transform(
                                    updateFuture,
                                    updateCount -> rows.get(0) + updateCount,
                                    MoreExecutors.directExecutor()),
                            MoreExecutors.directExecutor());
                      },
                      runnerExecutor);

          assertTrue(submittedLatch.await(5, TimeUnit.SECONDS));
          assertTrue(
              singleThreadAsyncProvider.getExecutor().submit(() -> true).get(5, TimeUnit.SECONDS));
          assertEquals(1, countRequests(ExecuteSqlRequest.class));

          mockSpanner.unfreeze();

          assertEquals(Long.valueOf(1L + UPDATE_COUNT), totalFuture.get(10, TimeUnit.SECONDS));
          assertEquals(0, countRequests(BeginTransactionRequest.class));
          assertEquals(2, countRequests(ExecuteSqlRequest.class));
          assertEquals(1, countRequests(CommitRequest.class));
        } finally {
          mockSpanner.unfreeze();
        }
      } finally {
        callbackExecutor.shutdownNow();
        runnerExecutor.shutdownNow();
      }
    }

    @Test(timeout = 10_000L)
    public void testInlinedBeginAsyncTransactionManagerCommitSuspendsUntilTransactionIdResolves()
        throws Exception {
      ExecutorService queryExecutor = Executors.newSingleThreadExecutor();
      try (SpannerOptions.CloseableExecutorProvider singleThreadAsyncProvider =
              SpannerOptions.createAsyncExecutorProvider(1, 60L, TimeUnit.SECONDS);
          Spanner singleThreadSpanner =
              createWarmedSingleThreadAsyncSpanner(singleThreadAsyncProvider);
          AsyncTransactionManager manager =
              singleThreadSpanner
                  .getDatabaseClient(DatabaseId.of("[PROJECT]", "[INSTANCE]", "[DATABASE]"))
                  .transactionManagerAsync()) {
        TransactionContextFuture transactionFuture = manager.beginAsync();
        transactionFuture.get(5, TimeUnit.SECONDS);
        mockSpanner.freeze();
        AtomicReference<ResultSet> resultSetReference = new AtomicReference<>();
        AtomicReference<Future<Boolean>> nextFutureReference = new AtomicReference<>();
        try {
          // Run a synchronous query on a separate thread so transactionIdFuture is pending while
          // no tracked async operations are running when commitAsync() is invoked.
          AsyncTransactionStep<Void, Void> step =
              transactionFuture.then(
                  (transaction, ignored) -> {
                    ResultSet resultSet = transaction.executeQuery(SELECT1);
                    resultSetReference.set(resultSet);
                    nextFutureReference.set(queryExecutor.submit(resultSet::next));
                    waitForExecuteSqlRequest();
                    return ApiFutures.immediateFuture(null);
                  },
                  MoreExecutors.directExecutor());
          CommitTimestampFuture commitFuture = step.commitAsync();
          assertFalse(commitFuture.isDone());
          ScheduledThreadPoolExecutor asyncScheduler =
              (ScheduledThreadPoolExecutor) singleThreadAsyncProvider.getExecutor();
          assertTrue(asyncScheduler.submit(() -> true).get(5, TimeUnit.SECONDS));
          assertEquals(1, asyncScheduler.getQueue().size());
          assertEquals(0, countRequests(CommitRequest.class));

          mockSpanner.unfreeze();

          assertNotNull(commitFuture.get(10, TimeUnit.SECONDS));
          assertTrue(nextFutureReference.get().get(5, TimeUnit.SECONDS));
          assertEquals(0, countRequests(BeginTransactionRequest.class));
          assertEquals(1, countRequests(ExecuteSqlRequest.class));
          assertEquals(1, countRequests(CommitRequest.class));
        } finally {
          mockSpanner.unfreeze();
          ResultSet resultSet = resultSetReference.get();
          if (resultSet != null) {
            resultSet.close();
          }
        }
      } finally {
        queryExecutor.shutdownNow();
      }
    }

    @Test(timeout = 10_000L)
    public void
        testInlinedBeginAsyncDmlClaimantCancelUnblocksSuspendedSiblingWithFailedPrecondition()
            throws Exception {
      ExecutorService runnerExecutor = Executors.newSingleThreadExecutor();
      try (SpannerOptions.CloseableExecutorProvider singleThreadAsyncProvider =
              SpannerOptions.createAsyncExecutorProvider(1, 60L, TimeUnit.SECONDS);
          Spanner singleThreadSpanner =
              createWarmedSingleThreadAsyncSpanner(singleThreadAsyncProvider)) {
        DatabaseClient client =
            singleThreadSpanner.getDatabaseClient(
                DatabaseId.of("[PROJECT]", "[INSTANCE]", "[DATABASE]"));

        AtomicInteger attempts = new AtomicInteger();
        AtomicReference<ApiFuture<Long>> claimantUpdateReference = new AtomicReference<>();
        AtomicReference<ApiFuture<Long>> siblingUpdateReference = new AtomicReference<>();
        CountDownLatch submittedLatch = new CountDownLatch(1);
        mockSpanner.freeze();
        try {
          ApiFuture<Long> resultFuture =
              client
                  .runAsync()
                  .runAsync(
                      transaction -> {
                        attempts.incrementAndGet();
                        ApiFuture<Long> claimantUpdate =
                            transaction.executeUpdateAsync(UPDATE_STATEMENT);
                        waitForExecuteSqlRequest();
                        ApiFuture<Long> siblingUpdate =
                            transaction.executeUpdateAsync(UPDATE_STATEMENT);
                        claimantUpdateReference.set(claimantUpdate);
                        siblingUpdateReference.set(siblingUpdate);
                        submittedLatch.countDown();
                        return siblingUpdate;
                      },
                      runnerExecutor);

          assertTrue(submittedLatch.await(5, TimeUnit.SECONDS));
          assertTrue(
              singleThreadAsyncProvider.getExecutor().submit(() -> true).get(5, TimeUnit.SECONDS));
          assertEquals(1, countRequests(ExecuteSqlRequest.class));

          assertTrue(claimantUpdateReference.get().cancel(true));

          ExecutionException siblingException =
              assertThrows(
                  ExecutionException.class,
                  () -> siblingUpdateReference.get().get(5, TimeUnit.SECONDS));
          assertEquals(
              ErrorCode.FAILED_PRECONDITION,
              ((SpannerException) siblingException.getCause()).getErrorCode());

          ExecutionException resultException =
              assertThrows(ExecutionException.class, () -> resultFuture.get(5, TimeUnit.SECONDS));
          assertEquals(
              ErrorCode.FAILED_PRECONDITION,
              ((SpannerException) resultException.getCause()).getErrorCode());
          assertEquals(1, attempts.get());
          assertEquals(1, countRequests(ExecuteSqlRequest.class));
          assertEquals(0, countRequests(CommitRequest.class));
          assertEquals(0, countRequests(RollbackRequest.class));
        } finally {
          mockSpanner.unfreeze();
        }
      } finally {
        runnerExecutor.shutdownNow();
      }
    }

    @Test(timeout = 10_000L)
    public void testInlinedBeginDirectExecutorCallbackBlockingOnAsyncUpdateDoesNotDeadlock()
        throws Exception {
      ExecutorService runnerExecutor = Executors.newSingleThreadExecutor();
      try (SpannerOptions.CloseableExecutorProvider singleThreadAsyncProvider =
              SpannerOptions.createAsyncExecutorProvider(1, 60L, TimeUnit.SECONDS);
          Spanner singleThreadSpanner =
              createWarmedSingleThreadAsyncSpanner(singleThreadAsyncProvider)) {
        DatabaseClient client =
            singleThreadSpanner.getDatabaseClient(
                DatabaseId.of("[PROJECT]", "[INSTANCE]", "[DATABASE]"));

        CountDownLatch submittedLatch = new CountDownLatch(1);
        mockSpanner.freeze();
        try {
          ApiFuture<Long> totalFuture =
              client
                  .runAsync()
                  .runAsync(
                      transaction -> {
                        SettableApiFuture<Long> callbackUpdateFuture = SettableApiFuture.create();
                        AtomicBoolean callbackSubmitted = new AtomicBoolean();
                        try (AsyncResultSet claimantResultSet =
                            transaction.executeQueryAsync(SELECT1)) {
                          claimantResultSet.setCallback(
                              MoreExecutors.directExecutor(),
                              resultSet -> {
                                try {
                                  while (true) {
                                    CursorState state = resultSet.tryNext();
                                    if (state == CursorState.OK) {
                                      if (callbackSubmitted.compareAndSet(false, true)) {
                                        callbackUpdateFuture.set(
                                            transaction
                                                .executeUpdateAsync(UPDATE_STATEMENT)
                                                .get(5, TimeUnit.SECONDS));
                                      }
                                    } else if (state == CursorState.DONE) {
                                      return CallbackResponse.DONE;
                                    } else {
                                      return CallbackResponse.CONTINUE;
                                    }
                                  }
                                } catch (Throwable throwable) {
                                  callbackUpdateFuture.setException(throwable);
                                  return CallbackResponse.DONE;
                                }
                              });
                        }
                        waitForExecuteSqlRequest();
                        ApiFuture<Long> earlierUpdateFuture =
                            transaction.executeUpdateAsync(UPDATE_STATEMENT);
                        submittedLatch.countDown();
                        return ApiFutures.transformAsync(
                            earlierUpdateFuture,
                            earlierCount ->
                                ApiFutures.transform(
                                    callbackUpdateFuture,
                                    callbackCount -> earlierCount + callbackCount,
                                    MoreExecutors.directExecutor()),
                            MoreExecutors.directExecutor());
                      },
                      runnerExecutor);

          assertTrue(submittedLatch.await(5, TimeUnit.SECONDS));
          ScheduledThreadPoolExecutor asyncScheduler =
              (ScheduledThreadPoolExecutor) singleThreadAsyncProvider.getExecutor();
          assertTrue(asyncScheduler.submit(() -> true).get(5, TimeUnit.SECONDS));
          assertEquals(1, asyncScheduler.getQueue().size());

          mockSpanner.unfreeze();

          assertEquals(Long.valueOf(2L * UPDATE_COUNT), totalFuture.get(10, TimeUnit.SECONDS));
          assertEquals(0, countRequests(BeginTransactionRequest.class));
          assertEquals(3, countRequests(ExecuteSqlRequest.class));
          assertEquals(1, countRequests(CommitRequest.class));
        } finally {
          mockSpanner.unfreeze();
        }
      } finally {
        runnerExecutor.shutdownNow();
      }
    }

    @Test(timeout = 10_000L)
    public void testInlinedBeginSyncUpdateAfterQueuedAsyncUpdateSendsInSeqnoOrder()
        throws Exception {
      Statement syncUpdateStatement = Statement.of("UPDATE FOO SET BAR=2 WHERE BAZ=2");
      mockSpanner.putStatementResult(StatementResult.update(syncUpdateStatement, UPDATE_COUNT));
      ExecutorService callbackExecutor = Executors.newSingleThreadExecutor();
      AtomicReference<Throwable> transactionFailureReference = new AtomicReference<>();
      CountDownLatch queuedLatch = new CountDownLatch(1);
      try (SpannerOptions.CloseableExecutorProvider singleThreadAsyncProvider =
              SpannerOptions.createAsyncExecutorProvider(1, 60L, TimeUnit.SECONDS);
          Spanner singleThreadSpanner =
              createWarmedSingleThreadAsyncSpanner(singleThreadAsyncProvider)) {
        DatabaseClient client =
            singleThreadSpanner.getDatabaseClient(
                DatabaseId.of("[PROJECT]", "[INSTANCE]", "[DATABASE]"));
        Thread transactionThread =
            new Thread(
                () -> {
                  try {
                    client
                        .readWriteTransaction()
                        .run(
                            transaction -> {
                              mockSpanner.freeze();
                              ApiFuture<List<Long>> claimantFuture;
                              try (AsyncResultSet claimantResultSet =
                                  transaction.executeQueryAsync(SELECT1)) {
                                claimantFuture =
                                    claimantResultSet.toListAsync(
                                        reader -> reader.getLong(0), callbackExecutor);
                              }
                              waitForExecuteSqlRequest();
                              ApiFuture<Long> asyncUpdateFuture =
                                  transaction.executeUpdateAsync(UPDATE_STATEMENT);
                              queuedLatch.countDown();
                              assertEquals(
                                  UPDATE_COUNT, transaction.executeUpdate(syncUpdateStatement));
                              assertEquals(
                                  Long.valueOf(UPDATE_COUNT),
                                  asyncUpdateFuture.get(5, TimeUnit.SECONDS));
                              assertEquals(
                                  Collections.singletonList(1L),
                                  claimantFuture.get(5, TimeUnit.SECONDS));
                              return null;
                            });
                  } catch (Throwable throwable) {
                    transactionFailureReference.set(throwable);
                  }
                });
        try {
          transactionThread.start();
          assertTrue(queuedLatch.await(5, TimeUnit.SECONDS));
          while (transactionThread.isAlive()
              && transactionThread.getState() != Thread.State.TIMED_WAITING) {
            Thread.yield();
          }
          mockSpanner.unfreeze();
          transactionThread.join(10_000L);
          assertFalse(transactionThread.isAlive());
          assertNull(transactionFailureReference.get());

          long asyncSeqno = -1L;
          long syncSeqno = -1L;
          for (AbstractMessage message : mockSpanner.getRequests()) {
            if (message instanceof ExecuteSqlRequest) {
              ExecuteSqlRequest request = (ExecuteSqlRequest) message;
              if (UPDATE_STATEMENT.getSql().equals(request.getSql())) {
                asyncSeqno = request.getSeqno();
              } else if (syncUpdateStatement.getSql().equals(request.getSql())) {
                syncSeqno = request.getSeqno();
              }
            }
          }
          assertTrue(asyncSeqno > 0L);
          assertTrue(syncSeqno > asyncSeqno);
          assertEquals(0, countRequests(BeginTransactionRequest.class));
          assertEquals(1, countRequests(CommitRequest.class));
        } finally {
          mockSpanner.unfreeze();
          transactionThread.interrupt();
        }
      } finally {
        callbackExecutor.shutdownNow();
      }
    }

    @Test
    public void queryWithoutNext() {
      DatabaseClient client = spanner.getDatabaseClient(DatabaseId.of("p", "i", "d"));
      assertThat(
              client
                  .readWriteTransaction()
                  .<Long>run(
                      transaction -> {
                        // This will not actually send an RPC, so it will also not request a
                        // transaction.
                        transaction.executeQuery(SELECT1);
                        return transaction.executeUpdate(UPDATE_STATEMENT);
                      }))
          .isEqualTo(UPDATE_COUNT);
      assertThat(mockSpanner.countRequestsOfType(BeginTransactionRequest.class)).isEqualTo(0L);
      assertThat(mockSpanner.countRequestsOfType(ExecuteSqlRequest.class)).isEqualTo(1L);
      assertThat(countTransactionsStarted()).isEqualTo(1);
    }

    @Test
    public void queryAsyncWithoutCallback() {
      DatabaseClient client = spanner.getDatabaseClient(DatabaseId.of("p", "i", "d"));
      assertThat(
              client
                  .readWriteTransaction()
                  .<Long>run(
                      transaction -> {
                        transaction.executeQueryAsync(SELECT1);
                        return transaction.executeUpdate(UPDATE_STATEMENT);
                      }))
          .isEqualTo(UPDATE_COUNT);
      assertThat(mockSpanner.countRequestsOfType(BeginTransactionRequest.class)).isEqualTo(0L);
      assertThat(mockSpanner.countRequestsOfType(ExecuteSqlRequest.class)).isEqualTo(1L);
      assertThat(countTransactionsStarted()).isEqualTo(1);
    }

    @Test
    public void readWithoutNext() {
      DatabaseClient client = spanner.getDatabaseClient(DatabaseId.of("p", "i", "d"));
      assertThat(
              client
                  .readWriteTransaction()
                  .<Long>run(
                      transaction -> {
                        transaction.read("FOO", KeySet.all(), Collections.singletonList("ID"));
                        return transaction.executeUpdate(UPDATE_STATEMENT);
                      }))
          .isEqualTo(UPDATE_COUNT);
      assertThat(mockSpanner.countRequestsOfType(BeginTransactionRequest.class)).isEqualTo(0L);
      assertThat(mockSpanner.countRequestsOfType(ReadRequest.class)).isEqualTo(0L);
      assertThat(mockSpanner.countRequestsOfType(ExecuteSqlRequest.class)).isEqualTo(1L);
      assertThat(countTransactionsStarted()).isEqualTo(1);
    }

    @Test
    public void readAsyncWithoutCallback() {
      DatabaseClient client = spanner.getDatabaseClient(DatabaseId.of("p", "i", "d"));
      assertThat(
              client
                  .readWriteTransaction()
                  .<Long>run(
                      transaction -> {
                        transaction.readAsync("FOO", KeySet.all(), Collections.singletonList("ID"));
                        return transaction.executeUpdate(UPDATE_STATEMENT);
                      }))
          .isEqualTo(UPDATE_COUNT);
      assertThat(mockSpanner.countRequestsOfType(BeginTransactionRequest.class)).isEqualTo(0L);
      assertThat(mockSpanner.countRequestsOfType(ReadRequest.class)).isEqualTo(0L);
      assertThat(mockSpanner.countRequestsOfType(ExecuteSqlRequest.class)).isEqualTo(1L);
      assertThat(countTransactionsStarted()).isEqualTo(1);
    }

    @Test
    public void query_ThenUpdate_ThenConsumeResultSet() {
      DatabaseClient client = spanner.getDatabaseClient(DatabaseId.of("p", "i", "d"));
      assertThat(
              client
                  .readWriteTransaction()
                  .<Long>run(
                      transaction -> {
                        ResultSet rs = transaction.executeQuery(SELECT1);
                        long updateCount = transaction.executeUpdate(UPDATE_STATEMENT);
                        // Consume the result set.
                        while (rs.next()) {}
                        return updateCount;
                      }))
          .isEqualTo(UPDATE_COUNT);
      // The update statement should start the transaction, and the query should use the transaction
      // id returned by the update.
      assertThat(mockSpanner.countRequestsOfType(BeginTransactionRequest.class)).isEqualTo(0L);
      assertThat(mockSpanner.countRequestsOfType(ExecuteSqlRequest.class)).isEqualTo(2L);
      assertThat(mockSpanner.countRequestsOfType(CommitRequest.class)).isEqualTo(1L);
      assertThat(countTransactionsStarted()).isEqualTo(1);
      List<ExecuteSqlRequest> requests = mockSpanner.getRequestsOfType(ExecuteSqlRequest.class);
      assertThat(requests.get(0)).isInstanceOf(ExecuteSqlRequest.class);
      assertThat(requests.get(0).getSql()).isEqualTo(UPDATE_STATEMENT.getSql());
      assertThat(requests.get(1)).isInstanceOf(ExecuteSqlRequest.class);
      assertThat(requests.get(1).getSql()).isEqualTo(SELECT1.getSql());
    }

    @Test
    public void testInlinedBeginTxWithStreamRetry() {
      mockSpanner.setExecuteStreamingSqlExecutionTime(
          SimulatedExecutionTime.ofStreamException(Status.UNAVAILABLE.asRuntimeException(), 1));

      DatabaseClient client = spanner.getDatabaseClient(DatabaseId.of("p", "i", "d"));
      client
          .readWriteTransaction()
          .run(
              transaction -> {
                try (ResultSet rs = transaction.executeQuery(SELECT1_UNION_ALL_SELECT2)) {
                  while (rs.next()) {}
                }
                return null;
              });
      assertThat(countRequests(BeginTransactionRequest.class)).isEqualTo(0);
      assertThat(countRequests(ExecuteSqlRequest.class)).isEqualTo(2);
      assertThat(countRequests(CommitRequest.class)).isEqualTo(1);
      assertThat(countTransactionsStarted()).isEqualTo(1);

      List<ExecuteSqlRequest> requests = mockSpanner.getRequestsOfType(ExecuteSqlRequest.class);
      assertThat(requests.get(0)).isInstanceOf(ExecuteSqlRequest.class);
      ExecuteSqlRequest request1 = requests.get(0);
      assertThat(request1.getSql()).isEqualTo(SELECT1_UNION_ALL_SELECT2.getSql());
      assertThat(request1.getTransaction().getBegin().hasReadWrite()).isTrue();
      assertThat(request1.getTransaction().getId()).isEqualTo(ByteString.EMPTY);
      assertThat(request1.getResumeToken()).isEqualTo(ByteString.EMPTY);

      assertThat(requests.get(1)).isInstanceOf(ExecuteSqlRequest.class);
      ExecuteSqlRequest request2 = requests.get(1);
      assertThat(request2.getSql()).isEqualTo(SELECT1_UNION_ALL_SELECT2.getSql());
      assertThat(request2.getTransaction().hasBegin()).isFalse();
      assertThat(request2.getTransaction().getId()).isNotEqualTo(ByteString.EMPTY);
      assertThat(request2.getResumeToken()).isNotEqualTo(ByteString.EMPTY);
    }

    @Test
    public void testWaitForTransactionTimeout() {
      DatabaseClient client = spanner.getDatabaseClient(DatabaseId.of("p", "i", "d"));
      client
          .readWriteTransaction()
          .run(
              new TransactionCallable<Void>() {
                int attempt = 0;

                @Override
                public Void run(TransactionContext transaction) {
                  attempt++;
                  TransactionContextImpl impl = (TransactionContextImpl) transaction;
                  if (attempt == 1) {
                    impl.waitForTransactionTimeoutMillis = 1L;
                    // Freeze the mock server to prevent the first (async) statement from returning
                    // a transaction.
                    mockSpanner.freeze();
                  } else {
                    impl.waitForTransactionTimeoutMillis = 60_000L;
                  }
                  try {
                    ApiFuture<Long> updateCount = transaction.executeUpdateAsync(UPDATE_STATEMENT);

                    // Try to execute a query. This will timeout during the first attempt while
                    // waiting for the first statement to return a transaction, and then force a
                    // retry of the transaction.
                    try (ResultSet rs = transaction.executeQuery(SELECT1)) {
                      while (rs.next()) {}
                    } catch (Throwable t) {
                      mockSpanner.unfreeze();
                      // Wait until the update actually finishes so it has returned a transaction.
                      // This ensures that the retry does not issue a BeginTransaction RPC.
                      SpannerApiFutures.get(updateCount);
                      throw t;
                    }
                    return null;
                  } finally {
                    mockSpanner.unfreeze();
                  }
                }
              });
      assertThat(countRequests(BeginTransactionRequest.class)).isEqualTo(0);
      assertThat(countRequests(ExecuteSqlRequest.class)).isEqualTo(3);
      assertThat(countRequests(CommitRequest.class)).isEqualTo(1);
    }

    @Test
    public void testWaitForTransactionTimeoutForCommit() {
      DatabaseClient client = spanner.getDatabaseClient(DatabaseId.of("p", "i", "d"));
      AtomicBoolean firstAttempt = new AtomicBoolean(true);
      SpannerException exception =
          assertThrows(
              SpannerException.class,
              () ->
                  client
                      .readWriteTransaction()
                      .run(
                          transaction -> {
                            TransactionContextImpl impl = (TransactionContextImpl) transaction;
                            Struct res =
                                transaction.readRow(
                                    "FOO", Key.of(1L), Collections.singletonList("BAR"));
                            if (firstAttempt.compareAndSet(true, false)) {
                              impl.waitForTransactionTimeoutMillis = 1L;
                              // Simulate that the transaction id got lost.
                              impl.transactionIdFuture = SettableApiFuture.create();
                              impl.transactionId = null;
                            } else {
                              impl.waitForTransactionTimeoutMillis = 60_000L;
                            }
                            return res;
                          }));
      assertEquals(ErrorCode.DEADLINE_EXCEEDED, exception.getErrorCode());
      assertEquals(0, countRequests(BeginTransactionRequest.class));
      assertEquals(1, countRequests(ReadRequest.class));
      assertEquals(0, countRequests(CommitRequest.class));
    }

    static void runWithIgnoreInlineBegin(Runnable runnable) {
      // This will cause statements that requests a transaction to not return a transaction id.
      mockSpanner.setIgnoreInlineBeginRequest(true);
      try {
        runnable.run();
      } finally {
        mockSpanner.setIgnoreInlineBeginRequest(false);
      }
    }

    static void useShortTransactionWait(TransactionContext transaction) {
      ((TransactionContextImpl) transaction).waitForTransactionTimeoutMillis = 1L;
    }

    @Test
    public void testQueryWithInlineBeginDidNotReturnTransaction() {
      runWithIgnoreInlineBegin(
          () -> {
            DatabaseClient client = spanner.getDatabaseClient(DatabaseId.of("p", "i", "d"));
            SpannerException e =
                assertThrows(
                    SpannerException.class,
                    () ->
                        client
                            .readWriteTransaction()
                            .run(
                                transaction -> {
                                  try (ResultSet rs =
                                      transaction.executeQuery(SELECT1_UNION_ALL_SELECT2)) {
                                    while (rs.next()) {}
                                  }
                                  return null;
                                }));
            assertEquals(ErrorCode.FAILED_PRECONDITION, e.getErrorCode());
            assertThat(e.getMessage()).contains(AbstractReadContext.NO_TRANSACTION_RETURNED_MSG);
            assertThat(countRequests(BeginTransactionRequest.class)).isEqualTo(0);
            assertThat(countRequests(ExecuteSqlRequest.class)).isEqualTo(1);
            assertThat(countRequests(CommitRequest.class)).isEqualTo(0);
          });
    }

    @Test
    public void testQueryWithInlineBeginClosedBeforeTransactionIdReturned() {
      DatabaseClient client =
          spanner.getDatabaseClient(DatabaseId.of("[PROJECT]", "[INSTANCE]", "[DATABASE]"));
      ExecutorService executor = Executors.newFixedThreadPool(2);
      try {
        SpannerException e =
            assertThrows(
                SpannerException.class,
                () ->
                    client
                        .readWriteTransaction()
                        .run(
                            transaction -> {
                              mockSpanner.freeze();
                              ResultSet resultSet = transaction.executeQuery(SELECT1);
                              Future<?> nextFuture = executor.submit(resultSet::next);
                              try {
                                mockSpanner.waitForRequestsToContain(ExecuteSqlRequest.class, 5000);
                              } catch (Exception ex) {
                                throw new RuntimeException(ex);
                              }
                              resultSet.close();
                              mockSpanner.unfreeze();
                              try {
                                nextFuture.get(5, TimeUnit.SECONDS);
                              } catch (Exception ignored) {
                              }
                              return transaction.executeUpdate(UPDATE_STATEMENT);
                            }));
        assertEquals(ErrorCode.FAILED_PRECONDITION, e.getErrorCode());
        assertTrue(
            e.getMessage().contains("ResultSet was closed before a transaction id was returned"));
      } finally {
        mockSpanner.unfreeze();
        executor.shutdownNow();
      }
    }

    @Test
    public void testQueryWithInlineBeginClosedBeforeTransactionIdReturnedUnblocksWaitingThread()
        throws Exception {
      DatabaseClient client =
          spanner.getDatabaseClient(DatabaseId.of("[PROJECT]", "[INSTANCE]", "[DATABASE]"));
      ExecutorService executor = Executors.newFixedThreadPool(2);
      try {
        client
            .readWriteTransaction()
            .run(
                transaction -> {
                  mockSpanner.freeze();
                  ResultSet resultSet = transaction.executeQuery(SELECT1);
                  Future<?> nextFuture = executor.submit(resultSet::next);
                  try {
                    mockSpanner.waitForRequestsToContain(ExecuteSqlRequest.class, 5000);
                  } catch (Exception ex) {
                    throw new RuntimeException(ex);
                  }
                  // Start a concurrent statement that waits for the transaction id to be returned.
                  Future<Long> updateFuture =
                      executor.submit(() -> transaction.executeUpdate(UPDATE_STATEMENT));

                  // Give the update statement thread a moment to reach getTransactionSelector().
                  // Even if resultSet.close() happens first, updateFuture will immediately see the
                  // exception.
                  resultSet.close();
                  mockSpanner.unfreeze();

                  // The waiting thread must be unblocked immediately (within 5 seconds, not 60s
                  // timeout).
                  ExecutionException updateException =
                      assertThrows(
                          ExecutionException.class, () -> updateFuture.get(5, TimeUnit.SECONDS));
                  assertTrue(updateException.getCause() instanceof SpannerException);
                  SpannerException spannerException = (SpannerException) updateException.getCause();
                  assertEquals(ErrorCode.FAILED_PRECONDITION, spannerException.getErrorCode());
                  assertTrue(
                      spannerException
                          .getMessage()
                          .contains("ResultSet was closed before a transaction id was returned"));

                  try {
                    nextFuture.get(5, TimeUnit.SECONDS);
                  } catch (Exception ignored) {
                  }
                  throw spannerException;
                });
      } catch (SpannerException e) {
        assertEquals(ErrorCode.FAILED_PRECONDITION, e.getErrorCode());
        assertTrue(
            e.getMessage().contains("ResultSet was closed before a transaction id was returned"));
      } finally {
        mockSpanner.unfreeze();
        executor.shutdownNow();
      }
    }

    @Test
    public void testQueryWithInlineBeginClosedImmediatelyWithoutNextFollowedByUpdate() {
      DatabaseClient client =
          spanner.getDatabaseClient(DatabaseId.of("[PROJECT]", "[INSTANCE]", "[DATABASE]"));
      Long updateCount =
          client
              .readWriteTransaction()
              .run(
                  transaction -> {
                    ResultSet resultSet = transaction.executeQuery(SELECT1);
                    resultSet.close();
                    return transaction.executeUpdate(UPDATE_STATEMENT);
                  });
      assertEquals(Long.valueOf(UPDATE_COUNT), updateCount);
      assertEquals(0, countRequests(BeginTransactionRequest.class));
      assertEquals(1, countRequests(ExecuteSqlRequest.class));
      ExecuteSqlRequest executeSqlRequest =
          (ExecuteSqlRequest) mockSpanner.getRequestsOfType(ExecuteSqlRequest.class).get(0);
      assertTrue(executeSqlRequest.getTransaction().hasBegin());
      assertEquals(1, countRequests(CommitRequest.class));
    }

    @Test
    public void testQueryWithInlineBeginClosedImmediatelyWithoutNextFollowedByCommit() {
      DatabaseClient client =
          spanner.getDatabaseClient(DatabaseId.of("[PROJECT]", "[INSTANCE]", "[DATABASE]"));
      client
          .readWriteTransaction()
          .run(
              transaction -> {
                ResultSet resultSet = transaction.executeQuery(SELECT1);
                resultSet.close();
                return null;
              });
      assertEquals(1, countRequests(BeginTransactionRequest.class));
      assertEquals(0, countRequests(ExecuteSqlRequest.class));
      assertEquals(1, countRequests(CommitRequest.class));
    }

    @Test
    public void testQueryWithInlineBeginClosedImmediatelyWithoutNextConcurrentUpdate()
        throws Exception {
      DatabaseClient client =
          spanner.getDatabaseClient(DatabaseId.of("[PROJECT]", "[INSTANCE]", "[DATABASE]"));
      ExecutorService executor = Executors.newFixedThreadPool(2);
      try {
        Long updateCount =
            client
                .readWriteTransaction()
                .run(
                    transaction -> {
                      ResultSet resultSet = transaction.executeQuery(SELECT1);
                      Future<Long> updateFuture =
                          executor.submit(() -> transaction.executeUpdate(UPDATE_STATEMENT));
                      resultSet.close();
                      try {
                        return updateFuture.get(5, TimeUnit.SECONDS);
                      } catch (Exception e) {
                        throw SpannerExceptionFactory.asSpannerException(e);
                      }
                    });
        assertEquals(Long.valueOf(UPDATE_COUNT), updateCount);
        assertEquals(0, countRequests(BeginTransactionRequest.class));
        assertEquals(1, countRequests(ExecuteSqlRequest.class));
        assertEquals(1, countRequests(CommitRequest.class));
      } finally {
        executor.shutdownNow();
      }
    }

    @Test
    public void testReadWithInlineBeginDidNotReturnTransaction() {
      runWithIgnoreInlineBegin(
          () -> {
            DatabaseClient client = spanner.getDatabaseClient(DatabaseId.of("p", "i", "d"));
            SpannerException e =
                assertThrows(
                    SpannerException.class,
                    () ->
                        client
                            .readWriteTransaction()
                            .run(
                                transaction ->
                                    transaction.readRow(
                                        "FOO", Key.of(1L), Collections.singletonList("BAR"))));
            assertEquals(ErrorCode.FAILED_PRECONDITION, e.getErrorCode());
            assertThat(e.getMessage()).contains(AbstractReadContext.NO_TRANSACTION_RETURNED_MSG);
            assertThat(countRequests(BeginTransactionRequest.class)).isEqualTo(0);
            assertThat(countRequests(ReadRequest.class)).isEqualTo(1);
            assertThat(countRequests(CommitRequest.class)).isEqualTo(0);
          });
    }

    @Test
    public void testUpdateWithInlineBeginDidNotReturnTransaction() {
      runWithIgnoreInlineBegin(
          () -> {
            DatabaseClient client = spanner.getDatabaseClient(DatabaseId.of("p", "i", "d"));
            SpannerException e =
                assertThrows(
                    SpannerException.class,
                    () ->
                        client
                            .readWriteTransaction()
                            .run(
                                transaction -> {
                                  useShortTransactionWait(transaction);
                                  return transaction.executeUpdate(UPDATE_STATEMENT);
                                }));
            assertEquals(ErrorCode.FAILED_PRECONDITION, e.getErrorCode());
            assertThat(e.getMessage()).contains(AbstractReadContext.NO_TRANSACTION_RETURNED_MSG);
            assertThat(countRequests(BeginTransactionRequest.class)).isEqualTo(0);
            assertThat(countRequests(ExecuteSqlRequest.class)).isEqualTo(1);
            assertThat(countRequests(CommitRequest.class)).isEqualTo(0);
          });
    }

    @Test
    public void testBatchUpdateWithInlineBeginDidNotReturnTransaction() {
      runWithIgnoreInlineBegin(
          () -> {
            DatabaseClient client = spanner.getDatabaseClient(DatabaseId.of("p", "i", "d"));
            SpannerException e =
                assertThrows(
                    SpannerException.class,
                    () ->
                        client
                            .readWriteTransaction()
                            .run(
                                transaction -> {
                                  useShortTransactionWait(transaction);
                                  transaction.batchUpdate(
                                      Collections.singletonList(UPDATE_STATEMENT));
                                  return null;
                                }));
            assertEquals(ErrorCode.FAILED_PRECONDITION, e.getErrorCode());
            assertThat(e.getMessage()).contains(AbstractReadContext.NO_TRANSACTION_RETURNED_MSG);
            assertThat(countRequests(BeginTransactionRequest.class)).isEqualTo(0);
            assertThat(countRequests(ExecuteBatchDmlRequest.class)).isEqualTo(1);
            assertThat(countRequests(CommitRequest.class)).isEqualTo(0);
          });
    }

    @Test
    public void testQueryAsyncWithInlineBeginDidNotReturnTransaction() {
      runWithIgnoreInlineBegin(
          () -> {
            DatabaseClient client = spanner.getDatabaseClient(DatabaseId.of("p", "i", "d"));
            final ExecutorService executor = Executors.newSingleThreadExecutor();
            SpannerException outerException =
                assertThrows(
                    SpannerException.class,
                    () ->
                        client
                            .readWriteTransaction()
                            .run(
                                transaction -> {
                                  try (AsyncResultSet rs =
                                      transaction.executeQueryAsync(SELECT1_UNION_ALL_SELECT2)) {
                                    return SpannerApiFutures.get(
                                        rs.setCallback(
                                            executor,
                                            resultSet -> {
                                              try {
                                                while (true) {
                                                  switch (resultSet.tryNext()) {
                                                    case OK:
                                                      break;
                                                    case DONE:
                                                      return CallbackResponse.DONE;
                                                    case NOT_READY:
                                                      return CallbackResponse.CONTINUE;
                                                  }
                                                }
                                              } catch (SpannerException e) {
                                                return CallbackResponse.DONE;
                                              }
                                            }));
                                  }
                                }));
            assertEquals(ErrorCode.FAILED_PRECONDITION, outerException.getErrorCode());
            assertThat(outerException.getMessage())
                .contains(AbstractReadContext.NO_TRANSACTION_RETURNED_MSG);

            assertThat(countRequests(BeginTransactionRequest.class)).isEqualTo(0);
            assertThat(countRequests(ExecuteSqlRequest.class)).isEqualTo(1);
            assertThat(countRequests(CommitRequest.class)).isEqualTo(0);
          });
    }

    @Test
    public void testUpdateAsyncWithInlineBeginDidNotReturnTransaction() {
      runWithIgnoreInlineBegin(
          () -> {
            DatabaseClient client = spanner.getDatabaseClient(DatabaseId.of("p", "i", "d"));
            SpannerException e =
                assertThrows(
                    SpannerException.class,
                    () ->
                        client
                            .readWriteTransaction()
                            .run(
                                transaction -> {
                                  useShortTransactionWait(transaction);
                                  return SpannerApiFutures.get(
                                      transaction.executeUpdateAsync(UPDATE_STATEMENT));
                                }));
            assertEquals(ErrorCode.FAILED_PRECONDITION, e.getErrorCode());
            assertThat(e.getMessage()).contains(AbstractReadContext.NO_TRANSACTION_RETURNED_MSG);
            assertThat(countRequests(BeginTransactionRequest.class)).isEqualTo(0);
            assertThat(countRequests(ExecuteSqlRequest.class)).isEqualTo(1);
            assertThat(countRequests(CommitRequest.class)).isEqualTo(0);
          });
    }

    @Test
    public void testBatchUpdateAsyncWithInlineBeginDidNotReturnTransaction() {
      runWithIgnoreInlineBegin(
          () -> {
            DatabaseClient client = spanner.getDatabaseClient(DatabaseId.of("p", "i", "d"));
            SpannerException e =
                assertThrows(
                    SpannerException.class,
                    () ->
                        client
                            .readWriteTransaction()
                            .run(
                                transaction -> {
                                  useShortTransactionWait(transaction);
                                  return SpannerApiFutures.get(
                                      transaction.batchUpdateAsync(
                                          Collections.singletonList(UPDATE_STATEMENT)));
                                }));
            assertEquals(ErrorCode.FAILED_PRECONDITION, e.getErrorCode());
            assertThat(e.getMessage()).contains(AbstractReadContext.NO_TRANSACTION_RETURNED_MSG);
            assertThat(countRequests(BeginTransactionRequest.class)).isEqualTo(0);
            assertThat(countRequests(ExecuteBatchDmlRequest.class)).isEqualTo(1);
            assertThat(countRequests(CommitRequest.class)).isEqualTo(0);
          });
    }

    @Test
    public void testInlinedBeginTx_withCancelledOnFirstStatement() {
      final Statement statement = Statement.of("INSERT INTO FOO (Id) VALUES (1)");
      mockSpanner.putStatementResult(
          StatementResult.exception(
              statement,
              Status.CANCELLED
                  .withDescription(
                      "Read/query was cancelled due to the enclosing transaction being invalidated"
                          + " by a later transaction in the same session.")
                  .asRuntimeException()));

      DatabaseClient client =
          spanner.getDatabaseClient(DatabaseId.of("[PROJECT]", "[INSTANCE]", "[DATABASE]"));
      long updateCount =
          client
              .readWriteTransaction()
              .run(
                  new TransactionCallable<Long>() {
                    int attempt = 0;

                    @Override
                    public Long run(TransactionContext transaction) {
                      if (attempt > 0) {
                        mockSpanner.putStatementResult(StatementResult.update(statement, 1L));
                      }
                      attempt++;
                      return transaction.executeUpdate(statement);
                    }
                  });
      assertEquals(1L, updateCount);
      // The transaction will be retried because the first statement that also tried to include the
      // BeginTransaction statement failed with the specific CANCELLED error and did not return a
      // transaction. That forces a retry of the entire transaction with an explicit
      // BeginTransaction RPC.
      assertEquals(1, countRequests(BeginTransactionRequest.class));
      // The update statement will be executed 2 times:
      assertEquals(2, countRequests(ExecuteSqlRequest.class));
      // The transaction will attempt to commit once.
      assertEquals(1, countRequests(CommitRequest.class));
      // The first update will start a transaction, but then fail the update statement. This will
      // start a transaction on the mock server, but that transaction will never be returned to the
      // client.
      assertEquals(2, countTransactionsStarted());
    }

    @Test
    public void testInlinedBeginTx_withStickyCancelledOnFirstStatement() {
      final Statement statement = Statement.of("INSERT INTO FOO (Id) VALUES (1)");
      mockSpanner.putStatementResult(
          StatementResult.exception(
              statement,
              Status.CANCELLED
                  .withDescription(
                      "Read/query was cancelled due to the enclosing transaction being invalidated"
                          + " by a later transaction in the same session.")
                  .asRuntimeException()));

      DatabaseClient client =
          spanner.getDatabaseClient(DatabaseId.of("[PROJECT]", "[INSTANCE]", "[DATABASE]"));
      // The CANCELLED error is thrown both on the first and second attempt. The second attempt will
      // not be retried, as it did not include a BeginTransaction option.
      SpannerException e =
          assertThrows(
              SpannerException.class,
              () ->
                  client
                      .readWriteTransaction()
                      .run(transaction -> transaction.executeUpdate(statement)));
      assertEquals(ErrorCode.CANCELLED, e.getErrorCode());
      assertEquals(1, countRequests(BeginTransactionRequest.class));
      // The update statement will be executed 2 times:
      assertEquals(2, countRequests(ExecuteSqlRequest.class));
      // The transaction will never attempt to commit.
      assertEquals(0, countRequests(CommitRequest.class));
      assertEquals(2, countTransactionsStarted());
    }

    @Test
    public void testReadRowAborted() {
      DatabaseClient client = spanner.getDatabaseClient(DatabaseId.of("p", "i", "d"));
      // The retry behavior should be equal regardless whether the readRow operation returns a row
      // or not.
      for (boolean emptyResult : new boolean[] {true, false}) {
        AtomicBoolean firstAttempt = new AtomicBoolean(true);
        Struct row =
            client
                .readWriteTransaction()
                .run(
                    transaction -> {
                      if (firstAttempt.compareAndSet(true, false)) {
                        mockSpanner.putStatementResult(
                            StatementResult.exception(
                                READ_ROW_STATEMENT,
                                mockSpanner.createAbortedException(ByteString.copyFromUtf8("tx"))));
                      } else {
                        mockSpanner.putStatementResult(
                            StatementResult.query(
                                READ_ROW_STATEMENT,
                                emptyResult ? EMPTY_RESULTSET : SELECT1_RESULTSET));
                      }
                      return transaction.readRow(
                          "FOO", Key.of(1L), Collections.singletonList("BAR"));
                    });
        if (emptyResult) {
          assertNull(row);
        } else {
          assertNotNull(row);
          assertEquals(1L, row.getLong(0));
        }
        // The transaction is retried once, and the retry will use an explicit BeginTransaction RPC
        // as the first attempt did not return a transaction id.
        assertThat(countRequests(BeginTransactionRequest.class)).isEqualTo(1);
        assertThat(countRequests(ReadRequest.class)).isEqualTo(2);
        assertThat(countRequests(CommitRequest.class)).isEqualTo(1);
        mockSpanner.clearRequests();
      }
    }

    @Test
    public void testReadRowCommitAborted() {
      DatabaseClient client = spanner.getDatabaseClient(DatabaseId.of("p", "i", "d"));
      // The retry behavior should be equal regardless whether the readRow operation returns a row
      // or not.
      for (boolean emptyResult : new boolean[] {true, false}) {
        mockSpanner.putStatementResult(
            StatementResult.query(
                READ_ROW_STATEMENT, emptyResult ? EMPTY_RESULTSET : SELECT1_RESULTSET));
        AtomicBoolean firstAttempt = new AtomicBoolean(true);
        Struct row =
            client
                .readWriteTransaction()
                .run(
                    transaction -> {
                      Struct res =
                          transaction.readRow("FOO", Key.of(1L), Collections.singletonList("BAR"));
                      // This will cause the commit request to return Aborted.
                      if (firstAttempt.compareAndSet(true, false)) {
                        mockSpanner.abortTransaction(transaction);
                      }
                      return res;
                    });
        if (emptyResult) {
          assertNull(row);
        } else {
          assertNotNull(row);
          assertEquals(1L, row.getLong(0));
        }
        // The transaction is retried once, and will inline the BeginTransaction option with the
        // read operation during the retry again, as the initial attempt did return a transaction
        // id.
        assertThat(countRequests(BeginTransactionRequest.class)).isEqualTo(0);
        assertThat(countRequests(ReadRequest.class)).isEqualTo(2);
        assertThat(countRequests(CommitRequest.class)).isEqualTo(2);
        mockSpanner.clearRequests();
      }
    }
  }

  private static int countRequests(Class<? extends AbstractMessage> requestType) {
    int count = 0;
    for (AbstractMessage msg : mockSpanner.getRequests()) {
      if (msg.getClass().equals(requestType)) {
        count++;
      }
    }
    return count;
  }

  private static int countTransactionsStarted() {
    return mockSpanner.getTransactionsStarted().size();
  }
}

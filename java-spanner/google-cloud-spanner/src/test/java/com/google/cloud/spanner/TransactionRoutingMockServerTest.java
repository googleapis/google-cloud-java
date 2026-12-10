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

package com.google.cloud.spanner;

import static com.google.cloud.spanner.MockSpannerTestUtil.READ_COLUMN_NAMES;
import static com.google.cloud.spanner.MockSpannerTestUtil.READ_ONE_KEY_VALUE_RESULTSET;
import static com.google.cloud.spanner.MockSpannerTestUtil.READ_TABLE_NAME;
import static com.google.cloud.spanner.MockSpannerTestUtil.SELECT1;
import static com.google.cloud.spanner.MockSpannerTestUtil.SELECT1_RESULTSET;
import static com.google.cloud.spanner.MockSpannerTestUtil.UPDATE_COUNT;
import static com.google.cloud.spanner.MockSpannerTestUtil.UPDATE_STATEMENT;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assume.assumeFalse;

import com.google.api.gax.grpc.testing.LocalChannelProvider;
import com.google.cloud.NoCredentials;
import com.google.cloud.spanner.MockSpannerServiceImpl.StatementResult;
import com.google.cloud.spanner.Options.TransactionOption;
import com.google.common.base.Stopwatch;
import com.google.common.collect.ImmutableList;
import com.google.spanner.v1.RollbackRequest;
import com.google.spanner.v1.SpannerGrpc;
import com.google.spanner.v1.TransactionOptions.IsolationLevel;
import com.google.spanner.v1.TransactionOptions.ReadWrite.ReadLockMode;
import io.grpc.Metadata;
import io.grpc.MethodDescriptor;
import io.grpc.Server;
import io.grpc.ServerCall;
import io.grpc.ServerCallHandler;
import io.grpc.ServerInterceptor;
import io.grpc.inprocess.InProcessServerBuilder;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.After;
import org.junit.AfterClass;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.JUnit4;

/**
 * Verifies which requests of a read/write transaction are sent with the {@code
 * x-goog-spanner-route-to-leader} header. The header is recorded by a server interceptor, so these
 * tests see what the client actually sends for each RPC.
 */
@RunWith(JUnit4.class)
public class TransactionRoutingMockServerTest {
  private static final Metadata.Key<String> ROUTE_TO_LEADER_HEADER =
      Metadata.Key.of("x-goog-spanner-route-to-leader", Metadata.ASCII_STRING_MARSHALLER);

  /**
   * The RPCs of a read/write transaction that follow the routing decision of the transaction. These
   * are sent without the header if the transaction uses optimistic locking.
   */
  private static final ImmutableList<MethodDescriptor<?, ?>> METHODS_FOLLOWING_TRANSACTION_ROUTING =
      ImmutableList.of(
          SpannerGrpc.getBeginTransactionMethod(),
          SpannerGrpc.getExecuteSqlMethod(),
          SpannerGrpc.getExecuteStreamingSqlMethod(),
          SpannerGrpc.getStreamingReadMethod());

  /**
   * The RPCs of a read/write transaction that are always routed to the leader.
   *
   * <p>ExecuteBatchDml is intentionally left on the leader for now, also for optimistic
   * transactions. This test pins the current behavior.
   */
  private static final ImmutableList<MethodDescriptor<?, ?>> METHODS_ALWAYS_ROUTED_TO_LEADER =
      ImmutableList.of(
          SpannerGrpc.getExecuteBatchDmlMethod(),
          SpannerGrpc.getCommitMethod(),
          SpannerGrpc.getRollbackMethod());

  private static MockSpannerServiceImpl mockSpanner;
  private static Server server;
  private static LocalChannelProvider channelProvider;

  /** Whether the route-to-leader header was set, for each call that the server received. */
  private static final Map<String, List<Boolean>> routeToLeaderHeaders = new ConcurrentHashMap<>();

  private Spanner spanner;

  @BeforeClass
  public static void startServer() throws Exception {
    assumeFalse(TestHelper.isMultiplexSessionDisabled());

    mockSpanner = new MockSpannerServiceImpl();
    mockSpanner.setAbortProbability(0.0D); // We don't want any unpredictable aborted transactions.
    mockSpanner.putStatementResult(StatementResult.query(SELECT1, SELECT1_RESULTSET));
    mockSpanner.putStatementResult(StatementResult.update(UPDATE_STATEMENT, UPDATE_COUNT));
    mockSpanner.putStatementResult(
        StatementResult.read(
            READ_TABLE_NAME, KeySet.all(), READ_COLUMN_NAMES, READ_ONE_KEY_VALUE_RESULTSET));

    String uniqueName = InProcessServerBuilder.generateName();
    server =
        InProcessServerBuilder.forName(uniqueName)
            .addService(mockSpanner)
            .intercept(
                new ServerInterceptor() {
                  @Override
                  public <ReqT, RespT> ServerCall.Listener<ReqT> interceptCall(
                      ServerCall<ReqT, RespT> call,
                      Metadata headers,
                      ServerCallHandler<ReqT, RespT> next) {
                    routeToLeaderHeaders
                        .computeIfAbsent(
                            call.getMethodDescriptor().getFullMethodName(),
                            method -> new CopyOnWriteArrayList<>())
                        .add("true".equals(headers.get(ROUTE_TO_LEADER_HEADER)));
                    return next.startCall(call, headers);
                  }
                })
            .build()
            .start();
    channelProvider = LocalChannelProvider.create(uniqueName);
  }

  @AfterClass
  public static void stopServer() throws InterruptedException {
    if (server != null) {
      server.shutdown();
      server.awaitTermination();
    }
  }

  @Before
  public void createSpanner() {
    spanner =
        SpannerOptions.newBuilder()
            .setProjectId("test-project")
            .setChannelProvider(channelProvider)
            .setCredentials(NoCredentials.getInstance())
            .enableLeaderAwareRouting()
            .setSessionPoolOption(
                SessionPoolOptions.newBuilder()
                    .setUseMultiplexedSession(true)
                    .setUseMultiplexedSessionForRW(true)
                    .setSkipVerifyingBeginTransactionForMuxRW(true)
                    .setFailOnSessionLeak()
                    .build())
            .build()
            .getService();
  }

  @After
  public void cleanup() {
    spanner.close();
    mockSpanner.reset();
    mockSpanner.putStatementResult(
        StatementResult.detectDialectResult(Dialect.GOOGLE_STANDARD_SQL));
    routeToLeaderHeaders.clear();
  }

  @Test
  public void testDatabaseDefaultOptimistic_omitsHeader() {
    mockSpanner.putStatementResult(
        StatementResult.detectDialectResult(
            Dialect.GOOGLE_STANDARD_SQL,
            /* defaultIsolationLevelValue= */ null,
            DatabaseMetadata.OPTIMISTIC_VALUE));
    runTransactions(createClient());
    assertRouteToLeaderHeaders(/* transactionRoutesToLeader= */ false);
  }

  @Test
  public void testDatabaseDefaultRepeatableRead_omitsHeader() {
    mockSpanner.putStatementResult(
        StatementResult.detectDialectResult(
            Dialect.GOOGLE_STANDARD_SQL,
            DatabaseMetadata.REPEATABLE_READ_VALUE,
            /* defaultReadLockModeValue= */ null));
    runTransactions(createClient());
    assertRouteToLeaderHeaders(/* transactionRoutesToLeader= */ false);
  }

  @Test
  public void testOptimisticTransactionOption_omitsHeader() {
    runTransactions(createClient(), Options.readLockMode(ReadLockMode.OPTIMISTIC));
    assertRouteToLeaderHeaders(/* transactionRoutesToLeader= */ false);
  }

  @Test
  public void testRepeatableReadTransactionOption_omitsHeader() {
    runTransactions(createClient(), Options.isolationLevel(IsolationLevel.REPEATABLE_READ));
    assertRouteToLeaderHeaders(/* transactionRoutesToLeader= */ false);
  }

  @Test
  public void testSpannerDefaults_setsHeader() {
    runTransactions(createClient());
    assertRouteToLeaderHeaders(/* transactionRoutesToLeader= */ true);
  }

  @Test
  public void testDatabaseDefaultPessimistic_setsHeader() {
    mockSpanner.putStatementResult(
        StatementResult.detectDialectResult(
            Dialect.GOOGLE_STANDARD_SQL,
            DatabaseMetadata.REPEATABLE_READ_VALUE,
            DatabaseMetadata.PESSIMISTIC_VALUE));
    runTransactions(createClient());
    assertRouteToLeaderHeaders(/* transactionRoutesToLeader= */ true);
  }

  @Test
  public void testPessimisticTransactionOption_setsHeader() {
    // The transaction option takes precedence over the database default.
    mockSpanner.putStatementResult(
        StatementResult.detectDialectResult(
            Dialect.GOOGLE_STANDARD_SQL,
            /* defaultIsolationLevelValue= */ null,
            DatabaseMetadata.OPTIMISTIC_VALUE));
    runTransactions(createClient(), Options.readLockMode(ReadLockMode.PESSIMISTIC));
    assertRouteToLeaderHeaders(/* transactionRoutesToLeader= */ true);
  }

  /**
   * Creates a client and waits until the database metadata has been attached to its multiplexed
   * session, so the transactions in the test use the database defaults. The requests that the
   * client sends during startup are removed from the recorded headers.
   */
  private DatabaseClient createClient() {
    DatabaseClientImpl client =
        (DatabaseClientImpl) spanner.getDatabaseClient(DatabaseId.of("p", "i", "d"));
    assertNotNull(client.multiplexedSessionDatabaseClient);
    SessionReference sessionReference =
        client.multiplexedSessionDatabaseClient.getCurrentSessionReference();
    Stopwatch stopwatch = Stopwatch.createStarted();
    while (sessionReference.getDatabaseMetadata() == null
        && stopwatch.elapsed(TimeUnit.SECONDS) < 10L) {
      Thread.yield();
    }
    assertNotNull(sessionReference.getDatabaseMetadata());
    routeToLeaderHeaders.clear();
    return client;
  }

  /**
   * Runs read/write transactions that together use all the RPCs of a read/write transaction:
   *
   * <ol>
   *   <li>A transaction with a query, a read, an update and a batch of updates. The first attempt
   *       is aborted, so this also covers a retry.
   *   <li>A transaction that only buffers a mutation, which starts with BeginTransaction.
   *   <li>A transaction that fails and is rolled back.
   * </ol>
   */
  private void runTransactions(DatabaseClient client, TransactionOption... options) {
    AtomicInteger attempts = new AtomicInteger();
    mockSpanner.abortNextStatement();
    client
        .readWriteTransaction(options)
        .run(
            transaction -> {
              attempts.incrementAndGet();
              try (ResultSet resultSet = transaction.executeQuery(SELECT1)) {
                while (resultSet.next()) {}
              }
              try (ResultSet resultSet =
                  transaction.read(READ_TABLE_NAME, KeySet.all(), READ_COLUMN_NAMES)) {
                while (resultSet.next()) {}
              }
              transaction.executeUpdate(UPDATE_STATEMENT);
              transaction.batchUpdate(ImmutableList.of(UPDATE_STATEMENT, UPDATE_STATEMENT));
              return null;
            });
    assertEquals(2, attempts.get());

    client
        .readWriteTransaction(options)
        .run(
            transaction -> {
              transaction.buffer(Mutation.newInsertBuilder("FOO").set("ID").to(1L).build());
              return null;
            });

    // The transaction runner wraps the exception of the transaction function.
    assertThrows(
        SpannerException.class,
        () ->
            client
                .readWriteTransaction(options)
                .run(
                    transaction -> {
                      transaction.executeUpdate(UPDATE_STATEMENT);
                      throw new IllegalStateException("rollback");
                    }));
    // The rollback is sent in the background.
    try {
      mockSpanner.waitForRequestsToContain(RollbackRequest.class, 10_000L);
    } catch (Exception exception) {
      throw new AssertionError("No Rollback request received", exception);
    }
  }

  private static void assertRouteToLeaderHeaders(boolean transactionRoutesToLeader) {
    for (MethodDescriptor<?, ?> method : METHODS_FOLLOWING_TRANSACTION_ROUTING) {
      assertRouteToLeaderHeader(method, transactionRoutesToLeader);
    }
    for (MethodDescriptor<?, ?> method : METHODS_ALWAYS_ROUTED_TO_LEADER) {
      assertRouteToLeaderHeader(method, true);
    }
  }

  private static void assertRouteToLeaderHeader(MethodDescriptor<?, ?> method, boolean expected) {
    List<Boolean> headers =
        routeToLeaderHeaders.getOrDefault(method.getFullMethodName(), new ArrayList<>());
    assertFalse("No requests received for " + method.getFullMethodName(), headers.isEmpty());
    for (boolean header : headers) {
      assertEquals(
          "Route-to-leader header of " + method.getFullMethodName() + ": " + headers,
          expected,
          header);
    }
  }
}

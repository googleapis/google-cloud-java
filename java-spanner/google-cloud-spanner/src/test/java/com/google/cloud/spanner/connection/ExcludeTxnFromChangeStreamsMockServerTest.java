/*
 * Copyright 2024 Google LLC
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

package com.google.cloud.spanner.connection;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import com.google.cloud.spanner.Dialect;
import com.google.cloud.spanner.ErrorCode;
import com.google.cloud.spanner.MockSpannerServiceImpl;
import com.google.cloud.spanner.ResultSet;
import com.google.cloud.spanner.SpannerException;
import com.google.cloud.spanner.Statement;
import com.google.cloud.spanner.connection.StatementResult.ClientSideStatementType;
import com.google.common.collect.ImmutableList;
import com.google.spanner.v1.BeginTransactionRequest;
import com.google.spanner.v1.CommitRequest;
import com.google.spanner.v1.ExecuteBatchDmlRequest;
import com.google.spanner.v1.ExecuteSqlRequest;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;
import org.junit.runners.Parameterized.Parameter;
import org.junit.runners.Parameterized.Parameters;

@RunWith(Parameterized.class)
public class ExcludeTxnFromChangeStreamsMockServerTest extends AbstractMockServerTest {

  @Parameters(name = "dialect = {0}")
  public static Object[] data() {
    return Dialect.values();
  }

  @Parameter public Dialect dialect;

  @Before
  public void setupDialect() {
    mockSpanner.putStatementResult(
        MockSpannerServiceImpl.StatementResult.detectDialectResult(dialect));
  }

  @After
  public void clearRequests() {
    mockSpanner.clearRequests();
    SpannerPool.closeSpannerPool();
  }

  private String getDialectPrefix() {
    return dialect == Dialect.POSTGRESQL ? "spanner." : "";
  }

  private Statement getInsertReturningStatement() {
    return dialect == Dialect.POSTGRESQL
        ? PG_INSERT_RETURNING_STATEMENT
        : INSERT_RETURNING_STATEMENT;
  }

  @Test
  public void testAutoCommit_includedByDefault() {
    try (Connection connection = createConnection()) {
      connection.setAutocommit(true);
      connection.executeUpdate(INSERT_STATEMENT);
    }

    assertEquals(1, mockSpanner.countRequestsOfType(ExecuteSqlRequest.class));
    ExecuteSqlRequest request = mockSpanner.getRequestsOfType(ExecuteSqlRequest.class).get(0);
    assertTrue(request.hasTransaction());
    assertTrue(request.getTransaction().hasBegin());
    assertTrue(request.getTransaction().getBegin().hasReadWrite());
    assertFalse(request.getTransaction().getBegin().getExcludeTxnFromChangeStreams());
  }

  @Test
  public void testAutoCommitUpdate() {
    try (Connection connection = createConnection()) {
      connection.setAutocommit(true);
      connection.setExcludeTxnFromChangeStreams(true);
      connection.executeUpdate(INSERT_STATEMENT);

      // Verify that the setting is reset after executing a transaction.
      assertFalse(connection.isExcludeTxnFromChangeStreams());
    }

    assertEquals(1, mockSpanner.countRequestsOfType(ExecuteSqlRequest.class));
    ExecuteSqlRequest request = mockSpanner.getRequestsOfType(ExecuteSqlRequest.class).get(0);
    assertTrue(request.hasTransaction());
    assertTrue(request.getTransaction().hasBegin());
    assertTrue(request.getTransaction().getBegin().hasReadWrite());
    assertTrue(request.getTransaction().getBegin().getExcludeTxnFromChangeStreams());
  }

  @Test
  public void testAutoCommitBatchDml() {
    try (Connection connection = createConnection()) {
      connection.setAutocommit(true);
      connection.setExcludeTxnFromChangeStreams(true);
      connection.executeBatchUpdate(ImmutableList.of(INSERT_STATEMENT, INSERT_STATEMENT));

      assertFalse(connection.isExcludeTxnFromChangeStreams());
    }

    assertEquals(1, mockSpanner.countRequestsOfType(ExecuteBatchDmlRequest.class));
    ExecuteBatchDmlRequest request =
        mockSpanner.getRequestsOfType(ExecuteBatchDmlRequest.class).get(0);
    assertTrue(request.hasTransaction());
    assertTrue(request.getTransaction().hasBegin());
    assertTrue(request.getTransaction().getBegin().hasReadWrite());
    assertTrue(request.getTransaction().getBegin().getExcludeTxnFromChangeStreams());
  }

  @Test
  public void testAutoCommitUpdateReturning() {
    try (Connection connection = createConnection()) {
      connection.setAutocommit(true);
      connection.setExcludeTxnFromChangeStreams(true);
      connection.executeQuery(getInsertReturningStatement());

      assertFalse(connection.isExcludeTxnFromChangeStreams());
    }

    assertEquals(1, mockSpanner.countRequestsOfType(ExecuteSqlRequest.class));
    ExecuteSqlRequest request = mockSpanner.getRequestsOfType(ExecuteSqlRequest.class).get(0);
    assertTrue(request.hasTransaction());
    assertTrue(request.getTransaction().hasBegin());
    assertTrue(request.getTransaction().getBegin().hasReadWrite());
    assertTrue(request.getTransaction().getBegin().getExcludeTxnFromChangeStreams());
  }

  @Test
  public void testPartitionedDml() {
    try (Connection connection = createConnection()) {
      connection.setAutocommit(true);
      connection.setAutocommitDmlMode(AutocommitDmlMode.PARTITIONED_NON_ATOMIC);
      connection.setExcludeTxnFromChangeStreams(true);
      connection.executeUpdate(INSERT_STATEMENT);

      // Verify that the setting is reset after executing a transaction.
      assertFalse(connection.isExcludeTxnFromChangeStreams());
    }

    assertEquals(1, mockSpanner.countRequestsOfType(BeginTransactionRequest.class));
    BeginTransactionRequest request =
        mockSpanner.getRequestsOfType(BeginTransactionRequest.class).get(0);
    assertTrue(request.hasOptions());
    assertTrue(request.getOptions().hasPartitionedDml());
    assertTrue(request.getOptions().getExcludeTxnFromChangeStreams());
  }

  @Test
  public void testTransaction_includedByDefault() {
    try (Connection connection = createConnection()) {
      connection.setAutocommit(false);
      connection.executeUpdate(INSERT_STATEMENT);
      connection.commit();
    }

    assertEquals(1, mockSpanner.countRequestsOfType(ExecuteSqlRequest.class));
    ExecuteSqlRequest request = mockSpanner.getRequestsOfType(ExecuteSqlRequest.class).get(0);
    assertTrue(request.hasTransaction());
    assertTrue(request.getTransaction().hasBegin());
    assertTrue(request.getTransaction().getBegin().hasReadWrite());
    assertFalse(request.getTransaction().getBegin().getExcludeTxnFromChangeStreams());
  }

  @Test
  public void testTransactionUpdate() {
    try (Connection connection = createConnection()) {
      connection.setAutocommit(false);
      connection.setExcludeTxnFromChangeStreams(true);
      connection.executeUpdate(INSERT_STATEMENT);
      connection.commit();

      // Verify that the setting is reset after executing a transaction.
      assertFalse(connection.isExcludeTxnFromChangeStreams());
    }

    assertEquals(1, mockSpanner.countRequestsOfType(ExecuteSqlRequest.class));
    ExecuteSqlRequest request = mockSpanner.getRequestsOfType(ExecuteSqlRequest.class).get(0);
    assertTrue(request.hasTransaction());
    assertTrue(request.getTransaction().hasBegin());
    assertTrue(request.getTransaction().getBegin().hasReadWrite());
    assertTrue(request.getTransaction().getBegin().getExcludeTxnFromChangeStreams());
  }

  @Test
  public void testTransactionBatchDml() {
    try (Connection connection = createConnection()) {
      connection.setAutocommit(false);
      connection.setExcludeTxnFromChangeStreams(true);
      connection.executeBatchUpdate(ImmutableList.of(INSERT_STATEMENT, INSERT_STATEMENT));
      connection.commit();

      assertFalse(connection.isExcludeTxnFromChangeStreams());
    }

    assertEquals(1, mockSpanner.countRequestsOfType(ExecuteBatchDmlRequest.class));
    ExecuteBatchDmlRequest request =
        mockSpanner.getRequestsOfType(ExecuteBatchDmlRequest.class).get(0);
    assertTrue(request.hasTransaction());
    assertTrue(request.getTransaction().hasBegin());
    assertTrue(request.getTransaction().getBegin().hasReadWrite());
    assertTrue(request.getTransaction().getBegin().getExcludeTxnFromChangeStreams());
  }

  @Test
  public void testTransactionUpdateReturning() {
    try (Connection connection = createConnection()) {
      connection.setAutocommit(false);
      connection.setExcludeTxnFromChangeStreams(true);
      connection.executeQuery(getInsertReturningStatement());
      connection.commit();

      assertFalse(connection.isExcludeTxnFromChangeStreams());
    }

    assertEquals(1, mockSpanner.countRequestsOfType(ExecuteSqlRequest.class));
    ExecuteSqlRequest request = mockSpanner.getRequestsOfType(ExecuteSqlRequest.class).get(0);
    assertTrue(request.hasTransaction());
    assertTrue(request.getTransaction().hasBegin());
    assertTrue(request.getTransaction().getBegin().hasReadWrite());
    assertTrue(request.getTransaction().getBegin().getExcludeTxnFromChangeStreams());
  }

  @Test
  public void testSqlStatements() {
    String prefix = getDialectPrefix();
    String columnName = prefix.toUpperCase() + "EXCLUDE_TXN_FROM_CHANGE_STREAMS";
    try (Connection connection = createConnection()) {
      connection.setAutocommit(true);

      StatementResult setResult =
          connection.execute(
              Statement.of(String.format("set %sexclude_txn_from_change_streams = true", prefix)));
      assertEquals(
          ClientSideStatementType.SET_EXCLUDE_TXN_FROM_CHANGE_STREAMS,
          setResult.getClientSideStatementType());
      assertTrue(connection.isExcludeTxnFromChangeStreams());
      assertFalse(connection.isReturnCommitStats());

      try (ResultSet resultSet =
          connection
              .execute(
                  Statement.of(
                      String.format("show variable %sexclude_txn_from_change_streams", prefix)))
              .getResultSet()) {
        assertTrue(resultSet.next());
        assertTrue(resultSet.getBoolean(columnName));
        assertFalse(resultSet.next());
      }
      if (dialect == Dialect.POSTGRESQL) {
        try (ResultSet resultSet =
            connection
                .execute(Statement.of("show spanner.exclude_txn_from_change_streams"))
                .getResultSet()) {
          assertTrue(resultSet.next());
          assertTrue(resultSet.getBoolean(columnName));
          assertFalse(resultSet.next());
        }
      }

      connection.executeUpdate(INSERT_STATEMENT);
      assertFalse(connection.isExcludeTxnFromChangeStreams());
      assertFalse(connection.isReturnCommitStats());
      assertEquals(1, mockSpanner.countRequestsOfType(ExecuteSqlRequest.class));
      assertTrue(
          mockSpanner
              .getRequestsOfType(ExecuteSqlRequest.class)
              .get(0)
              .getTransaction()
              .getBegin()
              .getExcludeTxnFromChangeStreams());
      assertEquals(1, mockSpanner.countRequestsOfType(CommitRequest.class));
      assertFalse(mockSpanner.getRequestsOfType(CommitRequest.class).get(0).getReturnCommitStats());
      mockSpanner.clearRequests();

      connection.setAutocommit(false);
      String setTrueSql =
          dialect == Dialect.POSTGRESQL
              ? "set spanner.exclude_txn_from_change_streams to true"
              : "set exclude_txn_from_change_streams = true";
      StatementResult txnSetResult = connection.execute(Statement.of(setTrueSql));
      assertEquals(
          ClientSideStatementType.SET_EXCLUDE_TXN_FROM_CHANGE_STREAMS,
          txnSetResult.getClientSideStatementType());
      assertTrue(connection.isExcludeTxnFromChangeStreams());
      assertFalse(connection.isReturnCommitStats());

      connection.execute(INSERT_STATEMENT);
      SpannerException midTxnException =
          assertThrows(
              SpannerException.class,
              () ->
                  connection.execute(
                      Statement.of(
                          String.format("set %sexclude_txn_from_change_streams=false", prefix))));
      assertEquals(ErrorCode.FAILED_PRECONDITION, midTxnException.getErrorCode());
      assertFalse(connection.isReturnCommitStats());

      connection.commit();
      assertFalse(connection.isExcludeTxnFromChangeStreams());
      assertFalse(connection.isReturnCommitStats());
      assertEquals(1, mockSpanner.countRequestsOfType(ExecuteSqlRequest.class));
      assertTrue(
          mockSpanner
              .getRequestsOfType(ExecuteSqlRequest.class)
              .get(0)
              .getTransaction()
              .getBegin()
              .getExcludeTxnFromChangeStreams());
      assertEquals(1, mockSpanner.countRequestsOfType(CommitRequest.class));
      assertFalse(mockSpanner.getRequestsOfType(CommitRequest.class).get(0).getReturnCommitStats());
    }
  }

  @Test
  public void testSqlStatementAsync() {
    String prefix = getDialectPrefix();
    try (Connection connection = createConnection()) {
      connection.setAutocommit(true);
      AsyncStatementResult result =
          connection.executeAsync(
              Statement.of(String.format("set %sexclude_txn_from_change_streams = true", prefix)));
      assertEquals(
          ClientSideStatementType.SET_EXCLUDE_TXN_FROM_CHANGE_STREAMS,
          result.getClientSideStatementType());
      assertTrue(connection.isExcludeTxnFromChangeStreams());
      assertFalse(connection.isReturnCommitStats());
    }
  }

  @Test
  public void testSqlStatementToggleTrueFalse() {
    String prefix = getDialectPrefix();
    try (Connection connection = createConnection()) {
      connection.setAutocommit(true);
      connection.execute(
          Statement.of(String.format("set %sexclude_txn_from_change_streams = true", prefix)));
      assertTrue(connection.isExcludeTxnFromChangeStreams());
      assertFalse(connection.isReturnCommitStats());

      String setFalseSql =
          dialect == Dialect.POSTGRESQL
              ? "set spanner.exclude_txn_from_change_streams to false"
              : "set exclude_txn_from_change_streams = false";
      StatementResult resetResult = connection.execute(Statement.of(setFalseSql));
      assertEquals(
          ClientSideStatementType.SET_EXCLUDE_TXN_FROM_CHANGE_STREAMS,
          resetResult.getClientSideStatementType());
      assertFalse(connection.isExcludeTxnFromChangeStreams());
      assertFalse(connection.isReturnCommitStats());

      connection.executeUpdate(INSERT_STATEMENT);
    }

    assertEquals(1, mockSpanner.countRequestsOfType(ExecuteSqlRequest.class));
    ExecuteSqlRequest request = mockSpanner.getRequestsOfType(ExecuteSqlRequest.class).get(0);
    assertFalse(request.getTransaction().getBegin().getExcludeTxnFromChangeStreams());
    assertEquals(1, mockSpanner.countRequestsOfType(CommitRequest.class));
    assertFalse(mockSpanner.getRequestsOfType(CommitRequest.class).get(0).getReturnCommitStats());
  }

  @Test
  public void testSqlStatementInBatchFails() {
    String prefix = getDialectPrefix();
    String setSql = String.format("set %sexclude_txn_from_change_streams = true", prefix);
    try (Connection connection = createConnection()) {
      connection.startBatchDdl();
      SpannerException ddlException =
          assertThrows(SpannerException.class, () -> connection.execute(Statement.of(setSql)));
      assertEquals(ErrorCode.FAILED_PRECONDITION, ddlException.getErrorCode());
      assertFalse(connection.isReturnCommitStats());
      // ConnectionImpl#isExcludeTxnFromChangeStreams throws while a DDL batch is active.
      connection.abortBatch();
      assertFalse(connection.isExcludeTxnFromChangeStreams());

      connection.startBatchDml();
      SpannerException dmlException =
          assertThrows(SpannerException.class, () -> connection.execute(Statement.of(setSql)));
      assertEquals(ErrorCode.FAILED_PRECONDITION, dmlException.getErrorCode());
      assertFalse(connection.isReturnCommitStats());
      assertFalse(connection.isExcludeTxnFromChangeStreams());
      connection.abortBatch();
    }
  }

  @Test
  public void testSqlStatementInvalidValue() {
    String prefix = getDialectPrefix();
    try (Connection connection = createConnection()) {
      SpannerException exception =
          assertThrows(
              SpannerException.class,
              () ->
                  connection.execute(
                      Statement.of(
                          String.format(
                              "set %sexclude_txn_from_change_streams = invalid", prefix))));
      assertEquals(ErrorCode.INVALID_ARGUMENT, exception.getErrorCode());
      assertFalse(connection.isExcludeTxnFromChangeStreams());
      assertFalse(connection.isReturnCommitStats());
    }
  }

  @Test
  public void testReturnCommitStatsSqlDoesNotSetExclude() {
    String prefix = getDialectPrefix();
    try (Connection connection = createConnection()) {
      StatementResult result =
          connection.execute(
              Statement.of(String.format("set %sreturn_commit_stats = true", prefix)));
      assertEquals(
          ClientSideStatementType.SET_RETURN_COMMIT_STATS, result.getClientSideStatementType());
      assertTrue(connection.isReturnCommitStats());
      assertFalse(connection.isExcludeTxnFromChangeStreams());
    }
  }
}

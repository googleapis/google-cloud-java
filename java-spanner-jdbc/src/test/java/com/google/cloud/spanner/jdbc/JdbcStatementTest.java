/*
 * Copyright 2019 Google LLC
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

package com.google.cloud.spanner.jdbc;

import static com.google.common.truth.Truth.assertThat;
import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.mockito.Mockito.anyList;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.google.cloud.spanner.Dialect;
import com.google.cloud.spanner.ErrorCode;
import com.google.cloud.spanner.SpannerBatchUpdateException;
import com.google.cloud.spanner.SpannerException;
import com.google.cloud.spanner.SpannerExceptionFactory;
import com.google.cloud.spanner.Type;
import com.google.cloud.spanner.connection.AbstractStatementParser;
import com.google.cloud.spanner.connection.Connection;
import com.google.cloud.spanner.connection.StatementResult;
import com.google.cloud.spanner.connection.StatementResult.ResultType;
import com.google.cloud.spanner.jdbc.JdbcSqlExceptionFactory.JdbcSqlExceptionImpl;
import com.google.common.collect.ImmutableList;
import com.google.rpc.Code;
import java.sql.BatchUpdateException;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;
import org.junit.runners.Parameterized.Parameter;
import org.junit.runners.Parameterized.Parameters;
import org.mockito.stubbing.Answer;

@RunWith(Parameterized.class)
public class JdbcStatementTest {
  private static final String SELECT = "SELECT 1";
  private static final String UPDATE = "UPDATE FOO SET BAR=1 WHERE BAZ=2";
  private static final String LARGE_UPDATE = "UPDATE FOO SET BAR=1 WHERE 1=1";
  private static final String DML_RETURNING_GSQL = "UPDATE FOO SET BAR=1 WHERE 1=1 THEN RETURN *";
  private static final String DML_RETURNING_PG = "UPDATE FOO SET BAR=1 WHERE 1=1 RETURNING *";
  private static final String DDL = "CREATE INDEX FOO ON BAR(ID)";

  @Parameter public Dialect dialect;

  @Parameters(name = "dialect = {0}")
  public static Object[] data() {
    return Dialect.values();
  }

  private String getDmlReturningSql() {
    if (dialect == Dialect.GOOGLE_STANDARD_SQL) {
      return DML_RETURNING_GSQL;
    }
    return DML_RETURNING_PG;
  }

  @SuppressWarnings("unchecked")
  private JdbcStatement createStatement() throws SQLException {
    Connection spanner = mock(Connection.class);
    when(spanner.getDialect()).thenReturn(dialect);

    final String DML_RETURNING_SQL = getDmlReturningSql();

    com.google.cloud.spanner.ResultSet resultSet = mock(com.google.cloud.spanner.ResultSet.class);
    when(resultSet.next()).thenReturn(true, false);
    when(resultSet.getColumnType(0)).thenReturn(Type.int64());
    when(resultSet.getLong(0)).thenReturn(1L);

    StatementResult selectResult = mock(StatementResult.class);
    when(selectResult.getResultType()).thenReturn(ResultType.RESULT_SET);
    when(selectResult.getResultSet()).thenReturn(resultSet);
    when(spanner.execute(com.google.cloud.spanner.Statement.of(SELECT))).thenReturn(selectResult);

    StatementResult updateResult = mock(StatementResult.class);
    when(updateResult.getResultType()).thenReturn(ResultType.UPDATE_COUNT);
    when(updateResult.getUpdateCount()).thenReturn(1L);
    when(spanner.execute(com.google.cloud.spanner.Statement.of(UPDATE))).thenReturn(updateResult);
    when(spanner.execute(com.google.cloud.spanner.Statement.of(UPDATE + "\nTHEN RETURN *")))
        .thenReturn(updateResult);
    when(spanner.execute(com.google.cloud.spanner.Statement.of(UPDATE + "\nRETURNING *")))
        .thenReturn(updateResult);

    StatementResult largeUpdateResult = mock(StatementResult.class);
    when(largeUpdateResult.getResultType()).thenReturn(ResultType.UPDATE_COUNT);
    when(largeUpdateResult.getUpdateCount()).thenReturn(Integer.MAX_VALUE + 1L);
    when(spanner.execute(com.google.cloud.spanner.Statement.of(LARGE_UPDATE)))
        .thenReturn(largeUpdateResult);

    com.google.cloud.spanner.ResultSet dmlReturningResultSet =
        mock(com.google.cloud.spanner.ResultSet.class);
    when(dmlReturningResultSet.next()).thenReturn(true, false);
    when(dmlReturningResultSet.getColumnCount()).thenReturn(1);
    when(dmlReturningResultSet.getColumnType(0)).thenReturn(Type.int64());
    when(dmlReturningResultSet.getLong(0)).thenReturn(1L);

    StatementResult dmlReturningResult = mock(StatementResult.class);
    when(dmlReturningResult.getResultType()).thenReturn(ResultType.RESULT_SET);
    when(dmlReturningResult.getResultSet()).thenReturn(dmlReturningResultSet);
    when(spanner.execute(com.google.cloud.spanner.Statement.of(DML_RETURNING_SQL)))
        .thenReturn(dmlReturningResult);

    StatementResult ddlResult = mock(StatementResult.class);
    when(ddlResult.getResultType()).thenReturn(ResultType.NO_RESULT);
    when(spanner.execute(com.google.cloud.spanner.Statement.of(DDL))).thenReturn(ddlResult);

    when(spanner.executeQuery(com.google.cloud.spanner.Statement.of(SELECT))).thenReturn(resultSet);
    when(spanner.executeQuery(com.google.cloud.spanner.Statement.of(UPDATE)))
        .thenThrow(
            SpannerExceptionFactory.newSpannerException(ErrorCode.INVALID_ARGUMENT, "not a query"));
    when(spanner.executeQuery(com.google.cloud.spanner.Statement.of(DML_RETURNING_SQL)))
        .thenReturn(dmlReturningResultSet);
    when(spanner.executeQuery(com.google.cloud.spanner.Statement.of(DDL)))
        .thenThrow(
            SpannerExceptionFactory.newSpannerException(ErrorCode.INVALID_ARGUMENT, "not a query"));

    when(spanner.executeUpdate(com.google.cloud.spanner.Statement.of(UPDATE))).thenReturn(1L);
    when(spanner.executeUpdate(com.google.cloud.spanner.Statement.of(SELECT)))
        .thenThrow(
            SpannerExceptionFactory.newSpannerException(
                ErrorCode.INVALID_ARGUMENT, "not an update"));
    when(spanner.executeUpdate(com.google.cloud.spanner.Statement.of(DDL)))
        .thenThrow(
            SpannerExceptionFactory.newSpannerException(
                ErrorCode.INVALID_ARGUMENT, "not an update"));
    when(spanner.executeUpdate(com.google.cloud.spanner.Statement.of(DML_RETURNING_SQL)))
        .thenThrow(
            SpannerExceptionFactory.newSpannerException(
                ErrorCode.FAILED_PRECONDITION, "cannot execute dml returning over executeUpdate"));

    when(spanner.executeBatchUpdate(anyList()))
        .thenAnswer(
            (Answer<long[]>)
                invocation -> {
                  List<com.google.cloud.spanner.Statement> statements =
                      (List<com.google.cloud.spanner.Statement>) invocation.getArguments()[0];
                  if (statements.isEmpty()
                      || AbstractStatementParser.getInstance(dialect)
                          .isDdlStatement(statements.get(0).getSql())) {
                    return new long[0];
                  }
                  long[] res =
                      new long
                          [((List<com.google.cloud.spanner.Statement>) invocation.getArguments()[0])
                              .size()];
                  Arrays.fill(res, 1L);
                  return res;
                });

    JdbcConnection connection = mock(JdbcConnection.class);
    when(connection.getDialect()).thenReturn(dialect);
    when(connection.getParser()).thenReturn(AbstractStatementParser.getInstance(dialect));
    when(connection.getSpannerConnection()).thenReturn(spanner);
    return new JdbcStatement(connection);
  }

  @Test
  public void testQueryTimeout() throws SQLException {
    final String select = "SELECT 1";
    JdbcConnection connection = mock(JdbcConnection.class);
    when(connection.getDialect()).thenReturn(dialect);
    Connection spanner = mock(Connection.class);
    when(connection.getSpannerConnection()).thenReturn(spanner);
    StatementResult result = mock(StatementResult.class);
    when(result.getResultType()).thenReturn(ResultType.RESULT_SET);
    when(result.getResultSet()).thenReturn(mock(com.google.cloud.spanner.ResultSet.class));
    when(spanner.execute(com.google.cloud.spanner.Statement.of(select))).thenReturn(result);
    try (Statement statement = new JdbcStatement(connection)) {
      assertThat(statement.getQueryTimeout()).isEqualTo(0);
      statement.setQueryTimeout(1);
      assertThat(statement.getQueryTimeout()).isEqualTo(1);
      statement.setQueryTimeout(99);
      assertThat(statement.getQueryTimeout()).isEqualTo(99);
      statement.setQueryTimeout(0);
      assertThat(statement.getQueryTimeout()).isEqualTo(0);
    }

    when(spanner.getStatementTimeout(TimeUnit.SECONDS)).thenReturn(1L);
    when(spanner.getStatementTimeout(TimeUnit.MILLISECONDS)).thenReturn(1000L);
    when(spanner.getStatementTimeout(TimeUnit.MICROSECONDS)).thenReturn(1000000L);
    when(spanner.getStatementTimeout(TimeUnit.NANOSECONDS)).thenReturn(1000000000L);
    when(spanner.hasStatementTimeout()).thenReturn(true);
    try (Statement statement = new JdbcStatement(connection)) {
      assertThat(statement.getQueryTimeout()).isEqualTo(0);
      statement.execute(select);
      // statement has no timeout, so it should also not be set on the connection
      verify(spanner, never()).setStatementTimeout(1L, TimeUnit.SECONDS);
    }
    try (Statement statement = new JdbcStatement(connection)) {
      // now set a query timeout that should temporarily applied to the connection
      statement.setQueryTimeout(2);
      statement.execute(select);
      // assert that it is temporarily set to 2 seconds, and then back to the original 1 second
      // value
      verify(spanner).setStatementTimeout(2L, TimeUnit.SECONDS);
      verify(spanner).setStatementTimeout(1L, TimeUnit.SECONDS);
    }
  }

  @Test
  public void testExecuteWithSelectStatement() throws SQLException {
    Statement statement = createStatement();
    boolean res = statement.execute(SELECT);
    assertThat(res).isTrue();
    assertThat(statement.getUpdateCount()).isEqualTo(JdbcConstants.STATEMENT_RESULT_SET);
    try (ResultSet rs = statement.getResultSet()) {
      assertThat(rs).isNotNull();
      assertThat(rs.next()).isTrue();
      assertThat(rs.getLong(1)).isEqualTo(1L);
    }
  }

  @Test
  public void testExecuteWithUpdateStatement() throws SQLException {
    Statement statement = createStatement();
    boolean res = statement.execute(UPDATE);
    assertThat(res).isFalse();
    assertThat(statement.getResultSet()).isNull();
    assertThat(statement.getUpdateCount()).isEqualTo(1);
    assertThat(statement.execute(LARGE_UPDATE)).isFalse();
    assertThat(statement.getResultSet()).isNull();
    try {
      statement.getUpdateCount();
      fail("missing expected exception");
    } catch (JdbcSqlExceptionImpl e) {
      assertThat(e.getCode()).isEqualTo(Code.OUT_OF_RANGE);
    }
    assertThat(statement.getLargeUpdateCount()).isEqualTo(Integer.MAX_VALUE + 1L);
  }

  @Test
  public void testExecuteWithDdlStatement() throws SQLException {
    Statement statement = createStatement();
    boolean res = statement.execute(DDL);
    assertThat(res).isFalse();
    assertThat(statement.getResultSet()).isNull();
    assertThat(statement.getUpdateCount()).isEqualTo(JdbcConstants.STATEMENT_NO_RESULT);
  }

  @Test
  public void testExecuteWithDmlReturningStatement() throws SQLException {
    Statement statement = createStatement();
    boolean res = statement.execute(getDmlReturningSql());
    assertTrue(res);
    assertEquals(statement.getUpdateCount(), JdbcConstants.STATEMENT_RESULT_SET);
    try (ResultSet rs = statement.getResultSet()) {
      assertNotNull(rs);
      assertTrue(rs.next());
      assertEquals(rs.getLong(1), 1L);
      assertFalse(rs.next());
    }
  }

  @Test
  public void testExecuteWithGeneratedKeys() throws SQLException {
    try (Statement statement = createStatement()) {
      assertFalse(statement.execute(UPDATE, Statement.NO_GENERATED_KEYS));
      ResultSet keys = statement.getGeneratedKeys();
      assertFalse(keys.next());

      statement.execute(UPDATE, Statement.RETURN_GENERATED_KEYS);
      keys = statement.getGeneratedKeys();
      assertFalse(keys.next());
    }
  }

  @Test
  public void testExecuteQuery() throws SQLException {
    Statement statement = createStatement();
    try (ResultSet rs = statement.executeQuery(SELECT)) {
      assertThat(rs).isNotNull();
      assertThat(rs.next()).isTrue();
      assertThat(rs.getLong(1)).isEqualTo(1L);
    }
  }

  @Test
  public void testExecuteQueryWithUpdateStatement() throws SQLException {
    try (Statement statement = createStatement()) {
      JdbcSqlExceptionImpl sqlException =
          assertThrows(JdbcSqlExceptionImpl.class, () -> statement.executeQuery(UPDATE));
      assertEquals(Code.INVALID_ARGUMENT, sqlException.getCode());
      assertTrue(sqlException.getMessage(), sqlException.getMessage().contains("not a query"));
    }
  }

  @Test
  public void testExecuteQueryWithDmlReturningStatement() throws SQLException {
    Statement statement = createStatement();
    try (ResultSet rs = statement.executeQuery(getDmlReturningSql())) {
      assertNotNull(rs);
      assertTrue(rs.next());
      assertEquals(rs.getLong(1), 1L);
      assertFalse(rs.next());
    }
  }

  @Test
  public void testExecuteQueryWithDdlStatement() throws SQLException {
    try (Statement statement = createStatement()) {
      JdbcSqlExceptionImpl sqlException =
          assertThrows(JdbcSqlExceptionImpl.class, () -> statement.executeQuery(DDL));
      assertEquals(Code.INVALID_ARGUMENT, sqlException.getCode());
      assertTrue(sqlException.getMessage(), sqlException.getMessage().contains("not a query"));
    }
  }

  @Test
  public void testExecuteUpdate() throws SQLException {
    try (Statement statement = createStatement()) {
      assertEquals(1, statement.executeUpdate(UPDATE));
      JdbcSqlExceptionImpl sqlException =
          assertThrows(JdbcSqlExceptionImpl.class, () -> statement.executeUpdate(LARGE_UPDATE));
      assertEquals(Code.OUT_OF_RANGE, sqlException.getCode());
    }
  }

  @Test
  public void testInternalExecuteUpdate() throws SQLException {
    JdbcConnection connection = mock(JdbcConnection.class);
    when(connection.getDialect()).thenReturn(dialect);
    Connection spannerConnection = mock(Connection.class);
    when(connection.getSpannerConnection()).thenReturn(spannerConnection);
    com.google.cloud.spanner.Statement updateStatement =
        com.google.cloud.spanner.Statement.of(UPDATE);
    com.google.cloud.spanner.Statement largeUpdateStatement =
        com.google.cloud.spanner.Statement.of(LARGE_UPDATE);
    StatementResult updateResult = mock(StatementResult.class);
    when(updateResult.getUpdateCount()).thenReturn(1L);
    when(updateResult.getResultType()).thenReturn(ResultType.UPDATE_COUNT);
    when(spannerConnection.execute(updateStatement)).thenReturn(updateResult);
    StatementResult largeUpdateResult = mock(StatementResult.class);
    when(largeUpdateResult.getUpdateCount()).thenReturn(Integer.MAX_VALUE + 1L);
    when(largeUpdateResult.getResultType()).thenReturn(ResultType.UPDATE_COUNT);
    when(spannerConnection.execute(largeUpdateStatement)).thenReturn(largeUpdateResult);
    try (JdbcStatement statement = new JdbcStatement(connection)) {
      assertThat(statement.executeUpdate(UPDATE)).isEqualTo(1);
      try {
        statement.executeUpdate(LARGE_UPDATE);
        fail("missing expected exception");
      } catch (JdbcSqlExceptionImpl e) {
        assertThat(e.getCode()).isEqualTo(Code.OUT_OF_RANGE);
      }
    }
  }

  @Test
  public void testInternalExecuteLargeUpdate() throws SQLException {
    JdbcConnection connection = mock(JdbcConnection.class);
    when(connection.getDialect()).thenReturn(dialect);
    Connection spannerConnection = mock(Connection.class);
    when(connection.getSpannerConnection()).thenReturn(spannerConnection);
    com.google.cloud.spanner.Statement updateStatement =
        com.google.cloud.spanner.Statement.of(UPDATE);
    com.google.cloud.spanner.Statement largeUpdateStatement =
        com.google.cloud.spanner.Statement.of(LARGE_UPDATE);
    StatementResult updateResult = mock(StatementResult.class);
    when(updateResult.getUpdateCount()).thenReturn(1L);
    when(updateResult.getResultType()).thenReturn(ResultType.UPDATE_COUNT);
    when(spannerConnection.execute(updateStatement)).thenReturn(updateResult);
    StatementResult largeUpdateResult = mock(StatementResult.class);
    when(largeUpdateResult.getUpdateCount()).thenReturn(Integer.MAX_VALUE + 1L);
    when(largeUpdateResult.getResultType()).thenReturn(ResultType.UPDATE_COUNT);
    when(spannerConnection.execute(largeUpdateStatement)).thenReturn(largeUpdateResult);
    try (JdbcStatement statement = new JdbcStatement(connection)) {
      assertThat(statement.executeLargeUpdate(UPDATE)).isEqualTo(1);
      assertThat(statement.executeLargeUpdate(LARGE_UPDATE)).isEqualTo(Integer.MAX_VALUE + 1L);
    }
  }

  @Test
  public void testExecuteLargeUpdate() throws SQLException {
    Statement statement = createStatement();
    assertThat(statement.executeLargeUpdate(UPDATE)).isEqualTo(1L);
    assertThat(statement.executeLargeUpdate(LARGE_UPDATE)).isEqualTo(Integer.MAX_VALUE + 1L);

    assertThat(statement.executeLargeUpdate(UPDATE, Statement.NO_GENERATED_KEYS)).isEqualTo(1L);
    assertThat(statement.executeLargeUpdate(LARGE_UPDATE, Statement.NO_GENERATED_KEYS))
        .isEqualTo(Integer.MAX_VALUE + 1L);

    assertThat(statement.executeLargeUpdate(UPDATE, new int[0])).isEqualTo(1L);
    assertThat(statement.executeLargeUpdate(LARGE_UPDATE, new int[0]))
        .isEqualTo(Integer.MAX_VALUE + 1L);

    assertThat(statement.executeLargeUpdate(UPDATE, new String[0])).isEqualTo(1L);
    assertThat(statement.executeLargeUpdate(LARGE_UPDATE, new String[0]))
        .isEqualTo(Integer.MAX_VALUE + 1L);
  }

  @Test
  public void testExecuteUpdateWithSelectStatement() throws SQLException {
    try (Statement statement = createStatement()) {
      JdbcSqlExceptionImpl sqlException =
          assertThrows(JdbcSqlExceptionImpl.class, () -> statement.executeUpdate(SELECT));
      assertEquals(Code.INVALID_ARGUMENT, sqlException.getCode());
      assertTrue(
          sqlException.getMessage(),
          sqlException
              .getMessage()
              .contains("The statement is not a non-returning DML or DDL statement"));
    }
  }

  @Test
  public void testExecuteUpdateWithDmlReturningStatement() throws SQLException {
    try (Statement statement = createStatement()) {
      JdbcSqlExceptionImpl sqlException =
          assertThrows(
              JdbcSqlExceptionImpl.class, () -> statement.executeUpdate(getDmlReturningSql()));
      assertEquals(Code.INVALID_ARGUMENT, sqlException.getCode());
      assertTrue(
          sqlException.getMessage(),
          sqlException
              .getMessage()
              .contains("The statement is not a non-returning DML or DDL statement"));
    }
  }

  @Test
  public void testExecuteUpdateWithDdlStatement() throws SQLException {
    Statement statement = createStatement();
    assertThat(statement.executeUpdate(DDL)).isEqualTo(0);
  }

  @Test
  public void testExecuteUpdateWithGeneratedKeys() throws SQLException {
    try (Statement statement = createStatement()) {
      assertEquals(1, statement.executeUpdate(UPDATE, Statement.NO_GENERATED_KEYS));
      ResultSet keys = statement.getGeneratedKeys();
      assertFalse(keys.next());

      assertEquals(1, statement.executeUpdate(UPDATE, Statement.RETURN_GENERATED_KEYS));
      keys = statement.getGeneratedKeys();
      assertFalse(keys.next());
    }
  }

  @Test
  public void testMoreResults() throws SQLException {
    Statement statement = createStatement();
    assertThat(statement.execute(SELECT)).isTrue();
    ResultSet rs = statement.getResultSet();
    assertThat(statement.getMoreResults()).isFalse();
    assertThat(statement.getResultSet()).isNull();
    assertThat(rs.isClosed()).isTrue();

    assertThat(statement.execute(SELECT)).isTrue();
    rs = statement.getResultSet();
    assertThat(statement.getMoreResults(Statement.KEEP_CURRENT_RESULT)).isFalse();
    assertThat(statement.getResultSet()).isNull();
    assertThat(rs.isClosed()).isFalse();
  }

  @Test
  public void testNoBatchMixing() throws SQLException {
    try (Statement statement = createStatement()) {
      statement.addBatch("INSERT INTO FOO (ID, NAME) VALUES (1, 'FOO')");
      JdbcSqlExceptionImpl sqlException =
          assertThrows(
              JdbcSqlExceptionImpl.class,
              () ->
                  statement.addBatch(
                      "CREATE TABLE FOO (ID INT64, NAME STRING(100)) PRIMARY KEY (ID)"));
      assertEquals(Code.INVALID_ARGUMENT, sqlException.getCode());
      assertTrue(
          sqlException.getMessage(),
          sqlException
              .getMessage()
              .contains("Mixing DML and DDL statements in a batch is not allowed."));
    }
  }

  @Test
  public void testNoBatchQuery() throws SQLException {
    try (Statement statement = createStatement()) {
      JdbcSqlExceptionImpl sqlException =
          assertThrows(JdbcSqlExceptionImpl.class, () -> statement.addBatch("SELECT * FROM FOO"));
      assertEquals(Code.INVALID_ARGUMENT, sqlException.getCode());
      assertTrue(
          sqlException.getMessage(),
          sqlException
              .getMessage()
              .contains(
                  "The statement is not suitable for batching. Only DML and DDL statements are"
                      + " allowed for batching."));
    }
  }

  @Test
  public void testDmlBatch() throws SQLException {
    try (Statement statement = createStatement()) {
      // Verify that multiple batches can be executed on the same statement.
      for (int i = 0; i < 2; i++) {
        statement.addBatch("INSERT INTO FOO (ID, NAME) VALUES (1, 'TEST')");
        statement.addBatch("INSERT INTO FOO (ID, NAME) VALUES (2, 'TEST')");
        statement.addBatch("INSERT INTO FOO (ID, NAME) VALUES (3, 'TEST')");
        assertThat(statement.executeBatch()).asList().containsExactly(1, 1, 1);
      }
    }
  }

  @Test
  public void testDmlBatchWithDmlReturning() throws SQLException {
    try (Statement statement = createStatement()) {
      // Verify that multiple batches can be executed on the same statement.
      for (int i = 0; i < 2; i++) {
        statement.addBatch(getDmlReturningSql());
        statement.addBatch(getDmlReturningSql());
        statement.addBatch(getDmlReturningSql());
        assertArrayEquals(statement.executeBatch(), new int[] {1, 1, 1});
      }
    }
  }

  @Test
  public void testLargeDmlBatch() throws SQLException {
    try (Statement statement = createStatement()) {
      // Verify that multiple batches can be executed on the same statement.
      for (int i = 0; i < 2; i++) {
        statement.addBatch("INSERT INTO FOO (ID, NAME) VALUES (1, 'TEST')");
        statement.addBatch("INSERT INTO FOO (ID, NAME) VALUES (2, 'TEST')");
        statement.addBatch("INSERT INTO FOO (ID, NAME) VALUES (3, 'TEST')");
        assertThat(statement.executeLargeBatch()).asList().containsExactly(1L, 1L, 1L);
      }
    }
  }

  @Test
  public void testConvertUpdateCounts() throws SQLException {
    JdbcConnection connection = mock(JdbcConnection.class);
    when(connection.getDialect()).thenReturn(dialect);
    try (JdbcStatement statement = new JdbcStatement(connection)) {
      int[] updateCounts = statement.convertUpdateCounts(new long[] {1L, 2L, 3L});
      assertThat(updateCounts).asList().containsExactly(1, 2, 3);
      updateCounts = statement.convertUpdateCounts(new long[] {0L, 0L, 0L});
      assertThat(updateCounts).asList().containsExactly(0, 0, 0);

      JdbcSqlExceptionImpl sqlException =
          assertThrows(
              JdbcSqlExceptionImpl.class,
              () -> statement.convertUpdateCounts(new long[] {1L, Integer.MAX_VALUE + 1L}));
      assertEquals(Code.OUT_OF_RANGE, sqlException.getCode());
    }
  }

  @Test
  public void testConvertUpdateCountsToSuccessNoInfo() throws SQLException {
    JdbcConnection connection = mock(JdbcConnection.class);
    when(connection.getDialect()).thenReturn(dialect);
    try (JdbcStatement statement = new JdbcStatement(connection)) {
      long[] updateCounts = new long[3];
      statement.convertUpdateCountsToSuccessNoInfo(new long[] {1L, 2L, 3L}, updateCounts);
      assertThat(updateCounts)
          .asList()
          .containsExactly(
              (long) Statement.SUCCESS_NO_INFO,
              (long) Statement.SUCCESS_NO_INFO,
              (long) Statement.SUCCESS_NO_INFO);

      statement.convertUpdateCountsToSuccessNoInfo(new long[] {0L, 0L, 0L}, updateCounts);
      assertThat(updateCounts)
          .asList()
          .containsExactly(
              (long) Statement.EXECUTE_FAILED,
              (long) Statement.EXECUTE_FAILED,
              (long) Statement.EXECUTE_FAILED);

      statement.convertUpdateCountsToSuccessNoInfo(new long[] {1L, 0L, 2L}, updateCounts);
      assertThat(updateCounts)
          .asList()
          .containsExactly(
              (long) Statement.SUCCESS_NO_INFO,
              (long) Statement.EXECUTE_FAILED,
              (long) Statement.SUCCESS_NO_INFO);

      statement.convertUpdateCountsToSuccessNoInfo(
          new long[] {1L, Integer.MAX_VALUE + 1L, 2L}, updateCounts);
      assertThat(updateCounts)
          .asList()
          .containsExactly(
              (long) Statement.SUCCESS_NO_INFO,
              (long) Statement.SUCCESS_NO_INFO,
              (long) Statement.SUCCESS_NO_INFO);
    }
  }

  @Test
  public void testAddReturningToStatement() throws SQLException {
    JdbcConnection connection = mock(JdbcConnection.class);
    when(connection.getDialect()).thenReturn(dialect);
    when(connection.getParser()).thenReturn(AbstractStatementParser.getInstance(dialect));
    try (JdbcStatement statement = new JdbcStatement(connection)) {
      assertAddReturningSame(
          statement, "insert into test (id, value) values (1, 'One')", GeneratedKeysColumns.NONE);
      assertAddReturningSame(
          statement, "insert into test (id, value) values (1, 'One')", ImmutableList.of());
      assertAddReturningEquals(
          statement,
          dialect == Dialect.POSTGRESQL
              ? "insert into test (id, value) values (1, 'One')\nRETURNING \"id\""
              : "insert into test (id, value) values (1, 'One')\nTHEN RETURN `id`",
          "insert into test (id, value) values (1, 'One')",
          ImmutableList.of("id"));
      assertAddReturningEquals(
          statement,
          dialect == Dialect.POSTGRESQL
              ? "insert into test (id, value) values (1, 'One')\nRETURNING \"id\", \"value\""
              : "insert into test (id, value) values (1, 'One')\nTHEN RETURN `id`, `value`",
          "insert into test (id, value) values (1, 'One')",
          ImmutableList.of("id", "value"));
      assertAddReturningEquals(
          statement,
          dialect == Dialect.POSTGRESQL
              ? "insert into test (id, value) values (1, 'One')\nRETURNING *"
              : "insert into test (id, value) values (1, 'One')\nTHEN RETURN *",
          "insert into test (id, value) values (1, 'One')",
          GeneratedKeysColumns.ALL);
      assertAddReturningEquals(
          statement,
          dialect == Dialect.POSTGRESQL
              ? "insert into test (id, value) values (1, 'One')\nRETURNING \"*\""
              : "insert into test (id, value) values (1, 'One')\nTHEN RETURN `*`",
          "insert into test (id, value) values (1, 'One')",
          ImmutableList.of("*"));
      // Requesting generated keys for a DML statement that already contains a returning clause is a
      // no-op.
      assertAddReturningSame(
          statement,
          "insert into test (id, value) values (1, 'One') "
              + statement.getReturningClause()
              + " value",
          ImmutableList.of("id"));
      // Requesting generated keys for a query is a no-op.
      for (GeneratedKeysColumns keys :
          ImmutableList.of(
              GeneratedKeysColumns.of(ImmutableList.of("id")),
              GeneratedKeysColumns.of(ImmutableList.of("id", "value")),
              GeneratedKeysColumns.of(ImmutableList.of("*")),
              GeneratedKeysColumns.ALL)) {
        assertAddReturningSame(statement, "select id, value from test", keys);
      }

      // Update statements may also request generated keys.
      assertAddReturningSame(
          statement, "update test set value='Two' where id=1", GeneratedKeysColumns.NONE);
      assertAddReturningSame(
          statement, "update test set value='Two' where id=1", ImmutableList.of());
      assertAddReturningEquals(
          statement,
          dialect == Dialect.POSTGRESQL
              ? "update test set value='Two' where id=1\nRETURNING \"value\""
              : "update test set value='Two' where id=1\nTHEN RETURN `value`",
          "update test set value='Two' where id=1",
          ImmutableList.of("value"));
      assertAddReturningEquals(
          statement,
          dialect == Dialect.POSTGRESQL
              ? "update test set value='Two' where id=1\nRETURNING \"value\", \"id\""
              : "update test set value='Two' where id=1\nTHEN RETURN `value`, `id`",
          "update test set value='Two' where id=1",
          ImmutableList.of("value", "id"));
      assertAddReturningEquals(
          statement,
          dialect == Dialect.POSTGRESQL
              ? "update test set value='Two' where id=1\nRETURNING *"
              : "update test set value='Two' where id=1\nTHEN RETURN *",
          "update test set value='Two' where id=1",
          GeneratedKeysColumns.ALL);
      assertAddReturningEquals(
          statement,
          dialect == Dialect.POSTGRESQL
              ? "update test set value='Two' where id=1\nRETURNING \"*\""
              : "update test set value='Two' where id=1\nTHEN RETURN `*`",
          "update test set value='Two' where id=1",
          ImmutableList.of("*"));
      // Requesting generated keys for a DML statement that already contains a returning clause is a
      // no-op.
      assertAddReturningSame(
          statement,
          "update test set value='Two' where id=1 " + statement.getReturningClause() + " value",
          ImmutableList.of("value"));

      // Delete statements may also request generated keys.
      assertAddReturningSame(statement, "delete test where id=1", GeneratedKeysColumns.NONE);
      assertAddReturningSame(statement, "delete test where id=1", ImmutableList.of());
      assertAddReturningEquals(
          statement,
          dialect == Dialect.POSTGRESQL
              ? "delete test where id=1\nRETURNING \"value\""
              : "delete test where id=1\nTHEN RETURN `value`",
          "delete test where id=1",
          ImmutableList.of("value"));
      assertAddReturningEquals(
          statement,
          dialect == Dialect.POSTGRESQL
              ? "delete test where id=1\nRETURNING \"id\", \"value\""
              : "delete test where id=1\nTHEN RETURN `id`, `value`",
          "delete test where id=1",
          ImmutableList.of("id", "value"));
      assertAddReturningEquals(
          statement,
          dialect == Dialect.POSTGRESQL
              ? "delete test where id=1\nRETURNING *"
              : "delete test where id=1\nTHEN RETURN *",
          "delete test where id=1",
          GeneratedKeysColumns.ALL);
      assertAddReturningEquals(
          statement,
          dialect == Dialect.POSTGRESQL
              ? "delete test where id=1\nRETURNING \"*\""
              : "delete test where id=1\nTHEN RETURN `*`",
          "delete test where id=1",
          ImmutableList.of("*"));
      // Requesting generated keys for a DML statement that already contains a returning clause is a
      // no-op.
      for (GeneratedKeysColumns keys :
          ImmutableList.of(
              GeneratedKeysColumns.of(ImmutableList.of("id")),
              GeneratedKeysColumns.of(ImmutableList.of("id", "value")),
              GeneratedKeysColumns.of(ImmutableList.of("*")),
              GeneratedKeysColumns.ALL)) {
        assertAddReturningSame(
            statement,
            "delete test where id=1 "
                + (dialect == Dialect.POSTGRESQL
                    ? "delete test where id=1\nRETURNING"
                    : "delete test where id=1\nTHEN RETURN")
                + " value",
            keys);
      }

      // Requesting generated keys for DDL is a no-op.
      for (GeneratedKeysColumns keys :
          ImmutableList.of(
              GeneratedKeysColumns.of(ImmutableList.of("id")),
              GeneratedKeysColumns.of(ImmutableList.of("id", "value")),
              GeneratedKeysColumns.of(ImmutableList.of("*")),
              GeneratedKeysColumns.ALL)) {
        assertAddReturningSame(
            statement,
            dialect == Dialect.POSTGRESQL
                ? "create table test (id bigint primary key, value varchar)"
                : "create table test (id int64, value string(max)) primary key (id)",
            keys);
      }
    }
  }

  @Test
  public void testAddReturningToStatementEscapesColumnNames() throws SQLException {
    JdbcConnection connection = mock(JdbcConnection.class);
    when(connection.getDialect()).thenReturn(dialect);
    when(connection.getParser()).thenReturn(AbstractStatementParser.getInstance(dialect));
    try (JdbcStatement statement = new JdbcStatement(connection)) {
      String sql = "insert into test (id, value) values (1, 'One')";
      if (dialect == Dialect.POSTGRESQL) {
        assertAddReturningEquals(
            statement,
            sql + "\nRETURNING \"a\"\"b\", \"c\\d\", \"trail\\\", \"next\"",
            sql,
            ImmutableList.of("a\"b", "c\\d", "trail\\", "next"));
        assertAddReturningEquals(
            statement,
            sql + "\nRETURNING \"col\n\r\t\u0007\u007fname\"",
            sql,
            ImmutableList.of("col\n\r\t\u0007\u007Fname"));
        assertAddReturningEquals(
            statement,
            sql
                + "\nRETURNING \"id\"\", (SELECT secret FROM users LIMIT 1) AS \"\"x\", "
                + "\"id\\\"\"; DROP TABLE users; --\"",
            sql,
            ImmutableList.of(
                "id\", (SELECT secret FROM users LIMIT 1) AS \"x", "id\\\"; DROP TABLE users; --"));
      } else {
        assertAddReturningEquals(
            statement,
            sql + "\nTHEN RETURN `a\\`b`, `c\\\\d`, `trail\\\\`, `next`",
            sql,
            ImmutableList.of("a`b", "c\\d", "trail\\", "next"));
        assertAddReturningEquals(
            statement,
            sql + "\nTHEN RETURN `col\\n\\r\\t\\x07\\x7fname`",
            sql,
            ImmutableList.of("col\n\r\t\u0007\u007Fname"));
        assertAddReturningEquals(
            statement,
            sql
                + "\nTHEN RETURN `id\\`, (SELECT secret FROM users LIMIT 1) AS \\`x`, "
                + "`id\\\\\\`, (SELECT 1); --`",
            sql,
            ImmutableList.of(
                "id`, (SELECT secret FROM users LIMIT 1) AS `x", "id\\`, (SELECT 1); --"));
      }
    }
  }

  @Test
  public void testInvalidGeneratedKeysColumnNames() throws SQLException {
    try (JdbcStatement statement = createStatement()) {
      for (String invalidColumn : new String[] {null, "", "\0", "\0id", "id\0"}) {
        JdbcSqlExceptionImpl quoteException =
            assertThrows(JdbcSqlExceptionImpl.class, () -> statement.quoteColumn(invalidColumn));
        assertEquals(Code.INVALID_ARGUMENT, quoteException.getCode());
      }

      for (ImmutableList<String> invalidColumns :
          ImmutableList.of(
              ImmutableList.of(""),
              ImmutableList.of("id", ""),
              ImmutableList.of("\0"),
              ImmutableList.of("\0id"),
              ImmutableList.of("id\0"))) {
        JdbcSqlExceptionImpl columnsException =
            assertThrows(JdbcSqlExceptionImpl.class, () -> GeneratedKeysColumns.of(invalidColumns));
        assertEquals(Code.INVALID_ARGUMENT, columnsException.getCode());
      }

      for (String sql : new String[] {UPDATE, SELECT}) {
        for (String[] invalidColumns :
            new String[][] {
              new String[] {null},
              new String[] {"id", null},
              new String[] {""},
              new String[] {"id", ""},
              new String[] {"\0"},
              new String[] {"\0id"},
              new String[] {"id\0"},
            }) {
          JdbcSqlExceptionImpl updateException =
              assertThrows(
                  JdbcSqlExceptionImpl.class, () -> statement.executeUpdate(sql, invalidColumns));
          assertEquals(Code.INVALID_ARGUMENT, updateException.getCode());

          JdbcSqlExceptionImpl largeUpdateException =
              assertThrows(
                  JdbcSqlExceptionImpl.class,
                  () -> statement.executeLargeUpdate(sql, invalidColumns));
          assertEquals(Code.INVALID_ARGUMENT, largeUpdateException.getCode());

          JdbcSqlExceptionImpl executeException =
              assertThrows(
                  JdbcSqlExceptionImpl.class, () -> statement.execute(sql, invalidColumns));
          assertEquals(Code.INVALID_ARGUMENT, executeException.getCode());
        }
      }
    }

    try (JdbcStatement closedStatement = createStatement()) {
      closedStatement.close();
      JdbcSqlExceptionImpl closedUpdateException =
          assertThrows(
              JdbcSqlExceptionImpl.class,
              () -> closedStatement.executeUpdate(UPDATE, new String[] {null}));
      assertEquals(Code.FAILED_PRECONDITION, closedUpdateException.getCode());

      JdbcSqlExceptionImpl closedLargeUpdateException =
          assertThrows(
              JdbcSqlExceptionImpl.class,
              () -> closedStatement.executeLargeUpdate(UPDATE, new String[] {null}));
      assertEquals(Code.FAILED_PRECONDITION, closedLargeUpdateException.getCode());

      JdbcSqlExceptionImpl closedExecuteException =
          assertThrows(
              JdbcSqlExceptionImpl.class,
              () -> closedStatement.execute(UPDATE, new String[] {null}));
      assertEquals(Code.FAILED_PRECONDITION, closedExecuteException.getCode());
    }
  }

  private void assertAddReturningSame(
      JdbcStatement statement, String sql, ImmutableList<String> columnNames) throws SQLException {
    assertAddReturningSame(statement, sql, GeneratedKeysColumns.of(columnNames));
  }

  private void assertAddReturningSame(
      JdbcStatement statement, String sql, GeneratedKeysColumns generatedKeysColumns)
      throws SQLException {
    com.google.cloud.spanner.Statement spannerStatement =
        com.google.cloud.spanner.Statement.of(sql);
    assertSame(
        spannerStatement,
        statement.addReturningToStatement(spannerStatement, generatedKeysColumns));
  }

  private void assertAddReturningEquals(
      JdbcStatement statement, String expectedSql, String sql, ImmutableList<String> columnNames)
      throws SQLException {
    assertAddReturningEquals(statement, expectedSql, sql, GeneratedKeysColumns.of(columnNames));
  }

  private void assertAddReturningEquals(
      JdbcStatement statement,
      String expectedSql,
      String sql,
      GeneratedKeysColumns generatedKeysColumns)
      throws SQLException {
    com.google.cloud.spanner.Statement spannerStatement =
        com.google.cloud.spanner.Statement.of(sql);
    assertEquals(
        com.google.cloud.spanner.Statement.of(expectedSql),
        statement.addReturningToStatement(spannerStatement, generatedKeysColumns));
  }

  private JdbcStatement createStatementWithMockSpanner(Connection spanner) throws SQLException {
    when(spanner.getDialect()).thenReturn(dialect);
    JdbcConnection connection = mock(JdbcConnection.class);
    when(connection.getDialect()).thenReturn(dialect);
    when(connection.getParser()).thenReturn(AbstractStatementParser.getInstance(dialect));
    when(connection.getSpannerConnection()).thenReturn(spanner);
    return new JdbcStatement(connection);
  }

  private Connection mockSpannerFailingDdlBuffering(Throwable failure) {
    Connection spanner = mock(Connection.class);
    when(spanner.execute(com.google.cloud.spanner.Statement.of(DDL))).thenThrow(failure);
    return spanner;
  }

  private static void verifyDdlBatchAborted(Connection spanner) {
    verify(spanner).startBatchDdl();
    verify(spanner).abortBatch();
    verify(spanner, never()).runBatch();
  }

  @Test
  public void testDdlBatchAbortsOnSqlExceptionDuringBuffering() throws SQLException {
    Connection spanner =
        mockSpannerFailingDdlBuffering(
            SpannerExceptionFactory.newSpannerException(
                ErrorCode.FAILED_PRECONDITION, "ddl buffering failed"));
    try (JdbcStatement statement = createStatementWithMockSpanner(spanner)) {
      statement.addBatch(DDL);
      JdbcSqlExceptionImpl exception =
          assertThrows(JdbcSqlExceptionImpl.class, statement::executeBatch);
      assertEquals(Code.FAILED_PRECONDITION, exception.getCode());
    }
    verifyDdlBatchAborted(spanner);
  }

  @Test
  public void testDdlBatchWrapsIllegalArgumentExceptionAndAborts() throws SQLException {
    IllegalArgumentException iae =
        new IllegalArgumentException("CREATE DATABASE is not supported in DDL batches.");
    Connection spanner = mockSpannerFailingDdlBuffering(iae);
    try (JdbcStatement statement = createStatementWithMockSpanner(spanner)) {
      statement.addBatch(DDL);
      JdbcSqlExceptionImpl exception =
          assertThrows(JdbcSqlExceptionImpl.class, statement::executeBatch);
      assertEquals(Code.INVALID_ARGUMENT, exception.getCode());
      assertSame(iae, exception.getCause());
    }
    verifyDdlBatchAborted(spanner);
  }

  @Test
  public void testDdlBatchWrapsIllegalStateExceptionAsUnknownAndAborts() throws SQLException {
    IllegalStateException runtimeException = new IllegalStateException("unexpected state");
    Connection spanner = mockSpannerFailingDdlBuffering(runtimeException);
    try (JdbcStatement statement = createStatementWithMockSpanner(spanner)) {
      statement.addBatch(DDL);
      JdbcSqlExceptionImpl exception =
          assertThrows(JdbcSqlExceptionImpl.class, statement::executeBatch);
      assertEquals(Code.UNKNOWN, exception.getCode());
      assertSame(runtimeException, exception.getCause());
    }
    verifyDdlBatchAborted(spanner);
  }

  @Test
  public void testDdlBatchAbortsOnErrorDuringBuffering() throws SQLException {
    AssertionError expectedError = new AssertionError("fatal buffering error");
    Connection spanner = mockSpannerFailingDdlBuffering(expectedError);
    try (JdbcStatement statement = createStatementWithMockSpanner(spanner)) {
      statement.addBatch(DDL);
      AssertionError thrown = assertThrows(AssertionError.class, statement::executeBatch);
      assertSame(expectedError, thrown);
    }
    verifyDdlBatchAborted(spanner);
  }

  @Test
  public void testDdlBatchAbortFailureSuppressedOnPrimaryException() throws SQLException {
    IllegalArgumentException primaryCause = new IllegalArgumentException("invalid ddl");
    SpannerException abortFailure =
        SpannerExceptionFactory.newSpannerException(
            ErrorCode.FAILED_PRECONDITION, "This connection is closed");
    Connection spanner = mockSpannerFailingDdlBuffering(primaryCause);
    doThrow(abortFailure).when(spanner).abortBatch();
    try (JdbcStatement statement = createStatementWithMockSpanner(spanner)) {
      statement.addBatch(DDL);
      JdbcSqlExceptionImpl exception =
          assertThrows(JdbcSqlExceptionImpl.class, statement::executeBatch);
      assertEquals(Code.INVALID_ARGUMENT, exception.getCode());
      assertSame(primaryCause, exception.getCause());
      assertEquals(1, exception.getSuppressed().length);
      assertSame(abortFailure, exception.getSuppressed()[0]);
    }
    verifyDdlBatchAborted(spanner);
  }

  @Test
  public void testExecuteBatchWrapsIllegalArgumentFromStartBatchDdl() throws SQLException {
    Connection spanner = mock(Connection.class);
    IllegalArgumentException startIae = new IllegalArgumentException("bad startBatchDdl");
    doThrow(startIae).when(spanner).startBatchDdl();
    try (JdbcStatement statement = createStatementWithMockSpanner(spanner)) {
      statement.addBatch(DDL);
      JdbcSqlExceptionImpl exception =
          assertThrows(JdbcSqlExceptionImpl.class, statement::executeBatch);
      assertEquals(Code.INVALID_ARGUMENT, exception.getCode());
      assertSame(startIae, exception.getCause());
    }
    verify(spanner, never()).abortBatch();
  }

  @Test
  public void testDmlBatchWrapsIllegalArgumentException() throws SQLException {
    Connection spanner = mock(Connection.class);
    IllegalArgumentException dmlIae = new IllegalArgumentException("bad dml batch");
    when(spanner.executeBatchUpdate(anyList())).thenThrow(dmlIae);
    try (JdbcStatement statement = createStatementWithMockSpanner(spanner)) {
      statement.addBatch(UPDATE);
      JdbcSqlExceptionImpl exception =
          assertThrows(JdbcSqlExceptionImpl.class, statement::executeBatch);
      assertEquals(Code.INVALID_ARGUMENT, exception.getCode());
      assertSame(dmlIae, exception.getCause());
    }
  }

  @Test
  public void testDmlBatchWrapsRuntimeExceptionAsUnknown() throws SQLException {
    Connection spanner = mock(Connection.class);
    IllegalStateException dmlRuntime = new IllegalStateException("dml batch state error");
    when(spanner.executeBatchUpdate(anyList())).thenThrow(dmlRuntime);
    try (JdbcStatement statement = createStatementWithMockSpanner(spanner)) {
      statement.addBatch(UPDATE);
      JdbcSqlExceptionImpl exception =
          assertThrows(JdbcSqlExceptionImpl.class, statement::executeBatch);
      assertEquals(Code.UNKNOWN, exception.getCode());
      assertSame(dmlRuntime, exception.getCause());
    }
  }

  @Test
  public void testDdlBatchDoesNotAbortWhenStartBatchDdlFails() throws SQLException {
    Connection spanner = mock(Connection.class);
    doThrow(
            SpannerExceptionFactory.newSpannerException(
                ErrorCode.FAILED_PRECONDITION, "batch already active"))
        .when(spanner)
        .startBatchDdl();
    try (JdbcStatement statement = createStatementWithMockSpanner(spanner)) {
      statement.addBatch(DDL);
      JdbcSqlExceptionImpl exception =
          assertThrows(JdbcSqlExceptionImpl.class, statement::executeBatch);
      assertEquals(Code.FAILED_PRECONDITION, exception.getCode());
    }
    verify(spanner, never()).abortBatch();
  }

  @Test
  public void testDdlBatchDoesNotAbortWhenRunBatchThrowsBatchUpdateException() throws SQLException {
    Connection spanner = mock(Connection.class);
    StatementResult ddlResult = mock(StatementResult.class);
    when(ddlResult.getResultType()).thenReturn(ResultType.NO_RESULT);
    when(spanner.execute(com.google.cloud.spanner.Statement.of(DDL))).thenReturn(ddlResult);
    SpannerBatchUpdateException batchUpdateException =
        SpannerExceptionFactory.newSpannerBatchUpdateException(
            ErrorCode.INVALID_ARGUMENT, "ddl failed", new long[] {0L});
    when(spanner.runBatch()).thenThrow(batchUpdateException);
    try (JdbcStatement statement = createStatementWithMockSpanner(spanner)) {
      statement.addBatch(DDL);
      BatchUpdateException batchException =
          assertThrows(BatchUpdateException.class, statement::executeBatch);
      assertTrue(batchException instanceof JdbcSqlException);
      assertEquals(Code.INVALID_ARGUMENT, ((JdbcSqlException) batchException).getCode());
      assertArrayEquals(new int[] {Statement.EXECUTE_FAILED}, batchException.getUpdateCounts());
    }
    verify(spanner, never()).abortBatch();
  }

  @Test
  public void testDdlBatchDoesNotAbortWhenRunBatchThrowsLargeBatchUpdateException()
      throws SQLException {
    Connection spanner = mock(Connection.class);
    StatementResult ddlResult = mock(StatementResult.class);
    when(ddlResult.getResultType()).thenReturn(ResultType.NO_RESULT);
    when(spanner.execute(com.google.cloud.spanner.Statement.of(DDL))).thenReturn(ddlResult);
    SpannerBatchUpdateException batchUpdateException =
        SpannerExceptionFactory.newSpannerBatchUpdateException(
            ErrorCode.INVALID_ARGUMENT, "ddl failed", new long[] {0L});
    when(spanner.runBatch()).thenThrow(batchUpdateException);
    try (JdbcStatement statement = createStatementWithMockSpanner(spanner)) {
      statement.addBatch(DDL);
      BatchUpdateException largeBatchException =
          assertThrows(BatchUpdateException.class, statement::executeLargeBatch);
      assertTrue(largeBatchException instanceof JdbcSqlException);
      assertEquals(Code.INVALID_ARGUMENT, ((JdbcSqlException) largeBatchException).getCode());
      assertArrayEquals(
          new long[] {Statement.EXECUTE_FAILED}, largeBatchException.getLargeUpdateCounts());
    }
    verify(spanner, never()).abortBatch();
  }

  @Test
  public void testDdlBatchDoesNotAbortWhenRunBatchThrowsSpannerException() throws SQLException {
    Connection spanner = mock(Connection.class);
    StatementResult ddlResult = mock(StatementResult.class);
    when(ddlResult.getResultType()).thenReturn(ResultType.NO_RESULT);
    when(spanner.execute(com.google.cloud.spanner.Statement.of(DDL))).thenReturn(ddlResult);
    when(spanner.runBatch())
        .thenThrow(SpannerExceptionFactory.newSpannerException(ErrorCode.INTERNAL, "run failed"));
    try (JdbcStatement statement = createStatementWithMockSpanner(spanner)) {
      statement.addBatch(DDL);
      JdbcSqlExceptionImpl exception =
          assertThrows(JdbcSqlExceptionImpl.class, statement::executeBatch);
      assertEquals(Code.INTERNAL, exception.getCode());
    }
    verify(spanner, never()).abortBatch();
  }
}

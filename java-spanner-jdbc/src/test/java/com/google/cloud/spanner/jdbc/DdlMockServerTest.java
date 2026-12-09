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

package com.google.cloud.spanner.jdbc;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import com.google.cloud.spanner.Dialect;
import com.google.cloud.spanner.MockSpannerServiceImpl.StatementResult;
import com.google.cloud.spanner.Statement;
import com.google.cloud.spanner.connection.AbstractMockServerTest;
import com.google.cloud.spanner.connection.SpannerPool;
import com.google.common.collect.ImmutableList;
import com.google.longrunning.Operation;
import com.google.protobuf.Any;
import com.google.protobuf.Empty;
import com.google.rpc.Code;
import com.google.spanner.admin.database.v1.GetDatabaseDdlResponse;
import com.google.spanner.admin.database.v1.UpdateDatabaseDdlMetadata;
import com.google.spanner.admin.database.v1.UpdateDatabaseDdlRequest;
import io.grpc.Status;
import java.sql.BatchUpdateException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.JUnit4;

@RunWith(JUnit4.class)
public class DdlMockServerTest extends AbstractMockServerTest {

  private String createUrl(boolean autoCommit) {
    return String.format(
        "jdbc:cloudspanner://localhost:%d/projects/%s/instances/%s/databases/%s?usePlainText=true;autoCommit=%s",
        getPort(), "proj", "inst", "db", autoCommit);
  }

  private Connection createConnection(boolean autoCommit) throws SQLException {
    return DriverManager.getConnection(createUrl(autoCommit));
  }

  @Test
  public void testGetDatabaseDdl() throws SQLException {
    List<String> expectedDdl =
        ImmutableList.of(
            "create table foo (id int64) primary key (id)",
            "create table bar (id int64) primary key (id)");
    mockDatabaseAdmin.addResponse(
        GetDatabaseDdlResponse.newBuilder().addAllStatements(expectedDdl).build());

    try (Connection connection = createConnection(/* autoCommit= */ true)) {
      CloudSpannerJdbcConnection spannerJdbcConnection =
          connection.unwrap(CloudSpannerJdbcConnection.class);
      List<String> ddl =
          spannerJdbcConnection
              .getSpanner()
              .getDatabaseAdminClient()
              .getDatabaseDdl(
                  spannerJdbcConnection.getDatabaseId().getInstanceId().getInstance(),
                  spannerJdbcConnection.getDatabaseId().getDatabase());
      assertEquals(expectedDdl, ddl);
    }
  }

  @Test
  public void testDdlInAutoCommitIsTrue_succeeds() throws SQLException {
    mockDatabaseAdmin.addResponse(
        Operation.newBuilder()
            .setDone(true)
            .setResponse(Any.pack(Empty.getDefaultInstance()))
            .setMetadata(Any.pack(UpdateDatabaseDdlMetadata.getDefaultInstance()))
            .build());

    try (Connection connection = createConnection(/* autoCommit= */ true)) {
      assertFalse(
          connection.createStatement().execute("create table foo (id int64) primary key (id)"));
    }
  }

  @Test
  public void testDdlInAutoCommitIsFalse_succeedsWithNoActiveTransaction() throws SQLException {
    mockDatabaseAdmin.addResponse(
        Operation.newBuilder()
            .setDone(true)
            .setResponse(Any.pack(Empty.getDefaultInstance()))
            .setMetadata(Any.pack(UpdateDatabaseDdlMetadata.getDefaultInstance()))
            .build());

    try (Connection connection = createConnection(/* autoCommit= */ false)) {
      assertFalse(
          connection.createStatement().execute("create table foo (id int64) primary key (id)"));
    }
  }

  @Test
  public void testDdlInAutoCommitIsFalse_failsWithActiveTransaction() throws SQLException {
    mockSpanner.putStatementResult(
        StatementResult.update(Statement.of("update foo set bar=1 where true"), 1L));

    try (Connection connection = createConnection(/* autoCommit= */ false)) {
      assertFalse(connection.createStatement().execute("update foo set bar=1 where true"));
      SQLException exception =
          assertThrows(
              SQLException.class,
              () ->
                  connection
                      .createStatement()
                      .execute("create table foo (id int64) primary key (id)"));
      assertTrue(exception instanceof JdbcSqlException);
      JdbcSqlException jdbcSqlException = (JdbcSqlException) exception;
      assertEquals(Code.FAILED_PRECONDITION, jdbcSqlException.getCode());
    }
  }

  @Test
  public void testDdlUsingStatementAndExecuteUpdate() throws SQLException {
    for (boolean autoCommit : new boolean[] {true, false}) {
      mockDatabaseAdmin.addResponse(
          Operation.newBuilder()
              .setDone(true)
              .setResponse(Any.pack(Empty.getDefaultInstance()))
              .setMetadata(Any.pack(UpdateDatabaseDdlMetadata.getDefaultInstance()))
              .build());

      try (Connection connection = createConnection(autoCommit)) {
        try (java.sql.Statement statement = connection.createStatement()) {
          assertEquals(0, statement.executeUpdate("create table foo (id int64) primary key (id)"));
        }
      }
      assertEquals(1, mockDatabaseAdmin.getRequests().size());
      mockDatabaseAdmin.getRequests().clear();
    }
  }

  @Test
  public void testDdlUsingPreparedStatementAndExecuteUpdate() throws SQLException {
    for (boolean autoCommit : new boolean[] {true, false}) {
      mockDatabaseAdmin.addResponse(
          Operation.newBuilder()
              .setDone(true)
              .setResponse(Any.pack(Empty.getDefaultInstance()))
              .setMetadata(Any.pack(UpdateDatabaseDdlMetadata.getDefaultInstance()))
              .build());

      try (Connection connection = createConnection(autoCommit)) {
        try (PreparedStatement preparedStatement =
            connection.prepareStatement("create table foo (id int64) primary key (id)")) {
          assertEquals(0, preparedStatement.executeUpdate());
        }
      }
      assertEquals(1, mockDatabaseAdmin.getRequests().size());
      mockDatabaseAdmin.getRequests().clear();
    }
  }

  private static Operation createDdlOperation() {
    return Operation.newBuilder()
        .setDone(true)
        .setResponse(Any.pack(Empty.getDefaultInstance()))
        .setMetadata(Any.pack(UpdateDatabaseDdlMetadata.getDefaultInstance()))
        .build();
  }

  private static void assertInvalidArgumentFromIllegalArgument(SQLException exception) {
    assertTrue(exception instanceof JdbcSqlException);
    assertEquals(Code.INVALID_ARGUMENT, ((JdbcSqlException) exception).getCode());
    assertTrue(exception.getCause() instanceof IllegalArgumentException);
    assertTrue(exception.getMessage().contains("CREATE DATABASE is not supported in DDL batches."));
  }

  private static boolean isDdlBatchActive(Connection connection) throws SQLException {
    return connection.unwrap(JdbcConnection.class).getSpannerConnection().isDdlBatchActive();
  }

  private void assertSelectOneSucceeds(Connection connection) throws SQLException {
    try (java.sql.Statement statement = connection.createStatement();
        ResultSet rs = statement.executeQuery("SELECT 1")) {
      assertTrue(rs.next());
      assertEquals(1L, rs.getLong(1));
    }
  }

  private void assertStandaloneDdlExecutesOnlyGivenStatement(Connection connection, String ddl)
      throws SQLException {
    mockDatabaseAdmin.getRequests().clear();
    mockDatabaseAdmin.addResponse(createDdlOperation());
    try (java.sql.Statement statement = connection.createStatement()) {
      assertFalse(statement.execute(ddl));
    }
    assertEquals(1, mockDatabaseAdmin.getRequests().size());
    UpdateDatabaseDdlRequest request =
        (UpdateDatabaseDdlRequest) mockDatabaseAdmin.getRequests().get(0);
    assertEquals(ImmutableList.of(ddl), request.getStatementsList());
  }

  @Test
  public void testDdlBatchWithCreateDatabaseAbortsBatchAndKeepsConnectionReusable()
      throws SQLException {
    String updateSql = "update foo set bar=1 where true";
    mockSpanner.putStatementResult(StatementResult.update(Statement.of(updateSql), 1L));

    try (Connection connection = createConnection(/* autoCommit= */ true)) {
      try (java.sql.Statement statement = connection.createStatement()) {
        statement.addBatch("create table foo (id int64) primary key (id)");
        statement.addBatch("create database other_db");

        SQLException exception = assertThrows(SQLException.class, statement::executeBatch);
        assertInvalidArgumentFromIllegalArgument(exception);
      }

      assertFalse(isDdlBatchActive(connection));
      assertEquals(0, mockDatabaseAdmin.getRequests().size());

      assertSelectOneSucceeds(connection);
      try (java.sql.Statement statement = connection.createStatement()) {
        assertEquals(1, statement.executeUpdate(updateSql));
      }
      assertStandaloneDdlExecutesOnlyGivenStatement(
          connection, "create table bar (id int64) primary key (id)");

      mockDatabaseAdmin.getRequests().clear();
      mockDatabaseAdmin.addResponse(createDdlOperation());
      try (java.sql.Statement statement = connection.createStatement()) {
        statement.addBatch("create table baz (id int64) primary key (id)");
        assertArrayEquals(new int[] {java.sql.Statement.SUCCESS_NO_INFO}, statement.executeBatch());
      }
      assertFalse(isDdlBatchActive(connection));
      assertEquals(1, mockDatabaseAdmin.getRequests().size());
      UpdateDatabaseDdlRequest secondBatchRequest =
          (UpdateDatabaseDdlRequest) mockDatabaseAdmin.getRequests().get(0);
      assertEquals(
          ImmutableList.of("create table baz (id int64) primary key (id)"),
          secondBatchRequest.getStatementsList());
    }
  }

  @Test
  public void testLargeDdlBatchWithCreateDatabaseAbortsBatch() throws SQLException {
    try (Connection connection = createConnection(/* autoCommit= */ true)) {
      try (java.sql.Statement statement = connection.createStatement()) {
        statement.addBatch("create table foo (id int64) primary key (id)");
        statement.addBatch("create database other_db");

        SQLException exception = assertThrows(SQLException.class, statement::executeLargeBatch);
        assertInvalidArgumentFromIllegalArgument(exception);
      }

      assertFalse(isDdlBatchActive(connection));
      assertEquals(0, mockDatabaseAdmin.getRequests().size());
      assertSelectOneSucceeds(connection);
      assertStandaloneDdlExecutesOnlyGivenStatement(
          connection, "create table bar (id int64) primary key (id)");
    }
  }

  @Test
  public void testPreparedStatementDdlBatchWithCreateDatabaseAbortsBatch() throws SQLException {
    try (Connection connection = createConnection(/* autoCommit= */ true)) {
      try (PreparedStatement preparedStatement =
          connection.prepareStatement("create database other_db")) {
        preparedStatement.addBatch();

        SQLException exception = assertThrows(SQLException.class, preparedStatement::executeBatch);
        assertInvalidArgumentFromIllegalArgument(exception);
      }

      assertFalse(isDdlBatchActive(connection));
      assertEquals(0, mockDatabaseAdmin.getRequests().size());
      assertSelectOneSucceeds(connection);
      assertStandaloneDdlExecutesOnlyGivenStatement(
          connection, "create table bar (id int64) primary key (id)");
    }
  }

  @Test
  public void testPostgresDdlBatchWithCreateDatabaseAbortsBatch() throws SQLException {
    SpannerPool.closeSpannerPool();
    mockSpanner.putStatementResult(StatementResult.detectDialectResult(Dialect.POSTGRESQL));
    try (Connection connection = createConnection(/* autoCommit= */ true)) {
      assertEquals(
          Dialect.POSTGRESQL, connection.unwrap(CloudSpannerJdbcConnection.class).getDialect());
      try (java.sql.Statement statement = connection.createStatement()) {
        statement.addBatch("create table foo (id bigint primary key)");
        statement.addBatch("create database other_db");

        SQLException exception = assertThrows(SQLException.class, statement::executeBatch);
        assertInvalidArgumentFromIllegalArgument(exception);
      }

      assertFalse(isDdlBatchActive(connection));
      assertEquals(0, mockDatabaseAdmin.getRequests().size());
      assertSelectOneSucceeds(connection);
      assertStandaloneDdlExecutesOnlyGivenStatement(
          connection, "create table bar (id bigint primary key)");
    } finally {
      SpannerPool.closeSpannerPool();
      mockSpanner.putStatementResult(
          StatementResult.detectDialectResult(Dialect.GOOGLE_STANDARD_SQL));
    }
  }

  @Test
  public void testExplicitStartBatchDdlWithCreateDatabaseThrowsSqlException() throws SQLException {
    try (Connection connection = createConnection(/* autoCommit= */ true)) {
      try (java.sql.Statement statement = connection.createStatement()) {
        assertFalse(statement.execute("START BATCH DDL"));
        assertFalse(statement.execute("create table foo (id int64) primary key (id)"));

        SQLException exception =
            assertThrows(SQLException.class, () -> statement.execute("create database other_db"));
        assertInvalidArgumentFromIllegalArgument(exception);
        assertTrue(isDdlBatchActive(connection));

        mockDatabaseAdmin.addResponse(createDdlOperation());
        assertTrue(statement.execute("RUN BATCH"));
        try (ResultSet rs = statement.getResultSet()) {
          assertTrue(rs.next());
          assertArrayEquals(new Long[] {1L}, (Long[]) rs.getArray(1).getArray());
        }
        assertFalse(isDdlBatchActive(connection));
      }
      assertEquals(1, mockDatabaseAdmin.getRequests().size());
      UpdateDatabaseDdlRequest request =
          (UpdateDatabaseDdlRequest) mockDatabaseAdmin.getRequests().get(0);
      assertEquals(
          ImmutableList.of("create table foo (id int64) primary key (id)"),
          request.getStatementsList());
    }
  }

  @Test
  public void testDdlBatchFailurePreservesPreExistingUserDdlBatch() throws SQLException {
    try (Connection connection = createConnection(/* autoCommit= */ true)) {
      try (java.sql.Statement statement = connection.createStatement()) {
        assertFalse(statement.execute("START BATCH DDL"));
        assertFalse(statement.execute("create table user_table (id int64) primary key (id)"));

        statement.addBatch("create table batch_table (id int64) primary key (id)");
        SQLException exception = assertThrows(SQLException.class, statement::executeBatch);
        assertTrue(exception instanceof JdbcSqlException);
        assertEquals(Code.FAILED_PRECONDITION, ((JdbcSqlException) exception).getCode());
        assertTrue(isDdlBatchActive(connection));

        mockDatabaseAdmin.addResponse(createDdlOperation());
        assertTrue(statement.execute("RUN BATCH"));
        try (ResultSet rs = statement.getResultSet()) {
          assertTrue(rs.next());
          assertArrayEquals(new Long[] {1L}, (Long[]) rs.getArray(1).getArray());
        }
        assertFalse(isDdlBatchActive(connection));
      }
      assertEquals(1, mockDatabaseAdmin.getRequests().size());
      UpdateDatabaseDdlRequest request =
          (UpdateDatabaseDdlRequest) mockDatabaseAdmin.getRequests().get(0);
      assertEquals(
          ImmutableList.of("create table user_table (id int64) primary key (id)"),
          request.getStatementsList());
    }
  }

  @Test
  public void testDdlBatchRunBatchServerFailureKeepsConnectionReusable() throws SQLException {
    mockDatabaseAdmin.addException(
        Status.INVALID_ARGUMENT.withDescription("invalid ddl").asRuntimeException());

    try (Connection connection = createConnection(/* autoCommit= */ true)) {
      try (java.sql.Statement statement = connection.createStatement()) {
        statement.addBatch("create table foo (id int64) primary key (id)");
        BatchUpdateException batchException =
            assertThrows(BatchUpdateException.class, statement::executeBatch);
        assertTrue(batchException instanceof JdbcSqlException);
        assertEquals(Code.INVALID_ARGUMENT, ((JdbcSqlException) batchException).getCode());
        assertArrayEquals(
            new int[] {java.sql.Statement.EXECUTE_FAILED}, batchException.getUpdateCounts());
      }

      assertFalse(isDdlBatchActive(connection));
      assertSelectOneSucceeds(connection);
    }
  }

  @Test
  public void testDdlBatchSuccessAndLargeBatchSuccess() throws SQLException {
    try (Connection connection = createConnection(/* autoCommit= */ true)) {
      mockDatabaseAdmin.addResponse(createDdlOperation());
      try (java.sql.Statement statement = connection.createStatement()) {
        statement.addBatch("create table foo (id int64) primary key (id)");
        statement.addBatch("create table bar (id int64) primary key (id)");
        assertArrayEquals(
            new int[] {java.sql.Statement.SUCCESS_NO_INFO, java.sql.Statement.SUCCESS_NO_INFO},
            statement.executeBatch());
      }
      assertEquals(1, mockDatabaseAdmin.getRequests().size());
      UpdateDatabaseDdlRequest firstRequest =
          (UpdateDatabaseDdlRequest) mockDatabaseAdmin.getRequests().get(0);
      assertEquals(
          ImmutableList.of(
              "create table foo (id int64) primary key (id)",
              "create table bar (id int64) primary key (id)"),
          firstRequest.getStatementsList());

      mockDatabaseAdmin.getRequests().clear();
      mockDatabaseAdmin.addResponse(createDdlOperation());
      try (java.sql.Statement statement = connection.createStatement()) {
        statement.addBatch("create table baz (id int64) primary key (id)");
        statement.addBatch("create table qux (id int64) primary key (id)");
        assertArrayEquals(
            new long[] {java.sql.Statement.SUCCESS_NO_INFO, java.sql.Statement.SUCCESS_NO_INFO},
            statement.executeLargeBatch());
      }
      assertEquals(1, mockDatabaseAdmin.getRequests().size());
      UpdateDatabaseDdlRequest secondRequest =
          (UpdateDatabaseDdlRequest) mockDatabaseAdmin.getRequests().get(0);
      assertEquals(
          ImmutableList.of(
              "create table baz (id int64) primary key (id)",
              "create table qux (id int64) primary key (id)"),
          secondRequest.getStatementsList());
      assertFalse(isDdlBatchActive(connection));
    }
  }
}

/*
 * Copyright 2022 Google LLC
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
import static org.junit.Assert.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import com.google.cloud.spanner.Dialect;
import com.google.cloud.spanner.ErrorCode;
import com.google.cloud.spanner.SpannerException;
import com.google.cloud.spanner.Statement;
import com.google.cloud.spanner.connection.AbstractStatementParser.ParsedStatement;
import com.google.cloud.spanner.connection.AbstractStatementParser.StatementType;
import com.google.cloud.spanner.connection.StatementResult.ClientSideStatementType;
import com.google.common.collect.ImmutableList;
import com.google.spanner.v1.TransactionOptions.IsolationLevel;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.JUnit4;

@RunWith(JUnit4.class)
public class BeginPgTransactionTest {
  private final AbstractStatementParser parser =
      AbstractStatementParser.getInstance(Dialect.POSTGRESQL);

  @Test
  public void testBeginWithNoOption() {
    ConnectionImpl connection = mock(ConnectionImpl.class);
    ConnectionStatementExecutorImpl executor = new ConnectionStatementExecutorImpl(connection);

    int index = 1;
    int withIsolationLevel = 0;
    int withoutIsolationLevel = 0;
    for (String sql :
        ImmutableList.of(
            "begin",
            "begin transaction",
            "begin work",
            "start",
            "start transaction",
            "start work",
            "begin isolation level default",
            "begin transaction isolation level default",
            "begin work isolation level default",
            "start isolation level default",
            "start transaction isolation level default",
            "start work isolation level default",
            "begin isolation level serializable",
            "begin transaction isolation level serializable",
            "begin work isolation level serializable",
            "start isolation level serializable",
            "start transaction isolation level serializable",
            "start work isolation level serializable")) {
      ParsedStatement statement = parser.parse(Statement.of(sql));
      assertEquals(sql, StatementType.CLIENT_SIDE, statement.getType());
      statement.getClientSideStatement().execute(executor, statement);

      if (sql.contains("isolation") && !sql.contains("default")) {
        withIsolationLevel++;
        verify(connection, times(withIsolationLevel)).beginTransaction(any(IsolationLevel.class));
      } else {
        withoutIsolationLevel++;
        verify(connection, times(withoutIsolationLevel)).beginTransaction();
      }
      verify(connection, never()).setTransactionMode(any());
      index++;
    }
  }

  @Test
  public void testBeginReadOnly() {
    ConnectionImpl connection = mock(ConnectionImpl.class);
    ConnectionStatementExecutorImpl executor = new ConnectionStatementExecutorImpl(connection);

    int index = 1;
    for (String sql :
        ImmutableList.of(
            "begin read only",
            "begin transaction read only",
            "begin work read only",
            "start read only",
            "start transaction read only",
            "start work read only")) {
      ParsedStatement statement = parser.parse(Statement.of(sql));
      assertEquals(sql, StatementType.CLIENT_SIDE, statement.getType());
      statement.getClientSideStatement().execute(executor, statement);

      verify(connection, times(index)).beginTransaction();
      verify(connection, times(index)).setTransactionMode(TransactionMode.READ_ONLY_TRANSACTION);
      verify(connection, never()).setTransactionMode(TransactionMode.READ_WRITE_TRANSACTION);
      index++;
    }
  }

  @Test
  public void testBeginReadWrite() {
    ConnectionImpl connection = mock(ConnectionImpl.class);
    ConnectionStatementExecutorImpl executor = new ConnectionStatementExecutorImpl(connection);

    int index = 1;
    int withIsolationLevel = 0;
    int withoutIsolationLevel = 0;
    for (String sql :
        ImmutableList.of(
            "begin read write",
            "begin transaction read write",
            "begin work read write",
            "start read write",
            "start transaction read write",
            "start work read write")) {
      ParsedStatement statement = parser.parse(Statement.of(sql));
      assertEquals(sql, StatementType.CLIENT_SIDE, statement.getType());
      statement.getClientSideStatement().execute(executor, statement);

      if (sql.contains("isolation") && !sql.contains("default")) {
        withIsolationLevel++;
        verify(connection, times(withIsolationLevel)).beginTransaction(any(IsolationLevel.class));
      } else {
        withoutIsolationLevel++;
        verify(connection, times(withoutIsolationLevel)).beginTransaction();
      }
      verify(connection, times(index)).setTransactionMode(TransactionMode.READ_WRITE_TRANSACTION);
      verify(connection, never()).setTransactionMode(TransactionMode.READ_ONLY_TRANSACTION);
      index++;
    }
  }

  @Test
  public void testBeginReadOnlyWithIsolationLevel() {
    ConnectionImpl connection = mock(ConnectionImpl.class);
    ConnectionStatementExecutorImpl executor = new ConnectionStatementExecutorImpl(connection);

    int index = 1;
    int withIsolationLevel = 0;
    int withoutIsolationLevel = 0;
    for (String sql :
        ImmutableList.of(
            "begin read only isolation level serializable",
            "begin read only isolation level default",
            "begin isolation level serializable read only",
            "begin isolation level default read only",
            "begin read write isolation level default read only",
            "begin read write, isolation level default, read only",
            "begin read write  ,   \nisolation level default\n\t,read only")) {
      ParsedStatement statement = parser.parse(Statement.of(sql));
      assertEquals(sql, StatementType.CLIENT_SIDE, statement.getType());
      statement.getClientSideStatement().execute(executor, statement);

      if (sql.contains("isolation") && !sql.contains("default")) {
        withIsolationLevel++;
        verify(connection, times(withIsolationLevel)).beginTransaction(any(IsolationLevel.class));
      } else {
        withoutIsolationLevel++;
        verify(connection, times(withoutIsolationLevel)).beginTransaction();
      }
      verify(connection, times(index)).setTransactionMode(TransactionMode.READ_ONLY_TRANSACTION);
      verify(connection, never()).setTransactionMode(TransactionMode.READ_WRITE_TRANSACTION);
      index++;
    }
  }

  @Test
  public void testBeginWithNotDeferrable() {
    ConnectionImpl connection = mock(ConnectionImpl.class);
    ConnectionStatementExecutorImpl executor = new ConnectionStatementExecutorImpl(connection);

    int index = 1;
    int withIsolationLevel = 0;
    int withoutIsolationLevel = 0;
    for (String sql :
        ImmutableList.of(
            "begin read only isolation level serializable not deferrable",
            "begin read only isolation level default not deferrable",
            "begin isolation level serializable read only not deferrable",
            "begin isolation level default read only not deferrable",
            "begin read write isolation level default read only not deferrable",
            "begin read write, isolation level default, read only not deferrable",
            "begin read write  ,   \nisolation level default\n\t,read only \n\n not \t deferrable",
            "begin not deferrable read only isolation level serializable",
            "begin not deferrable read only isolation level default",
            "begin not deferrable isolation level serializable read only",
            "begin not deferrable isolation level default read only",
            "begin not deferrable read write isolation level default read only",
            "begin not deferrable read write, isolation level default, read only",
            "begin not deferrable read write  ,   \nisolation level default\n\t,read only")) {
      ParsedStatement statement = parser.parse(Statement.of(sql));
      assertEquals(sql, StatementType.CLIENT_SIDE, statement.getType());
      statement.getClientSideStatement().execute(executor, statement);

      if (sql.contains("isolation") && !sql.contains("default")) {
        withIsolationLevel++;
        verify(connection, times(withIsolationLevel)).beginTransaction(any(IsolationLevel.class));
      } else {
        withoutIsolationLevel++;
        verify(connection, times(withoutIsolationLevel)).beginTransaction();
      }
      verify(connection, times(index)).setTransactionMode(TransactionMode.READ_ONLY_TRANSACTION);
      verify(connection, never()).setTransactionMode(TransactionMode.READ_WRITE_TRANSACTION);

      index++;
    }
  }

  @Test
  public void testBeginWithLeadingComments() {
    ConnectionImpl readOnlyConnection = mock(ConnectionImpl.class);
    ConnectionStatementExecutorImpl readOnlyExecutor =
        new ConnectionStatementExecutorImpl(readOnlyConnection);
    int readOnlyCount = 0;
    for (String sql :
        ImmutableList.of(
            "/* comment */ begin read only",
            // Execute the same commented statement twice to verify statementCache preserves the
            // leading-whitespace offset on cache hits.
            "/* comment */ begin read only",
            "/* comment */ begin transaction read only",
            "-- single line comment\nbegin transaction read only",
            "/* outer /* nested */ */ start work read only",
            "/* c1 */ -- c2\n /* c3 */ begin read only not deferrable")) {
      ParsedStatement statement = parser.parse(Statement.of(sql));
      assertEquals(sql, StatementType.CLIENT_SIDE, statement.getType());
      statement.getClientSideStatement().execute(readOnlyExecutor, statement);

      readOnlyCount++;
      verify(readOnlyConnection, times(readOnlyCount)).beginTransaction();
      verify(readOnlyConnection, times(readOnlyCount))
          .setTransactionMode(TransactionMode.READ_ONLY_TRANSACTION);
      verify(readOnlyConnection, never())
          .setTransactionMode(TransactionMode.READ_WRITE_TRANSACTION);
    }

    ConnectionImpl isolationConnection = mock(ConnectionImpl.class);
    ConnectionStatementExecutorImpl isolationExecutor =
        new ConnectionStatementExecutorImpl(isolationConnection);
    int serializableCount = 0;
    int readOnlySerializableCount = 0;
    for (String sql :
        ImmutableList.of(
            "/* comment */ begin isolation level serializable",
            "-- comment\nbegin transaction read only, isolation level serializable",
            "/* outer /* nested */ */ start transaction isolation level serializable read only",
            "/* comment */ /*@ statement_tag=my_tag */ begin read only isolation level"
                + " serializable")) {
      ParsedStatement statement = parser.parse(Statement.of(sql));
      assertEquals(sql, StatementType.CLIENT_SIDE, statement.getType());
      statement.getClientSideStatement().execute(isolationExecutor, statement);

      serializableCount++;
      verify(isolationConnection, times(serializableCount))
          .beginTransaction(IsolationLevel.SERIALIZABLE);
      if (sql.contains("read only")) {
        readOnlySerializableCount++;
        verify(isolationConnection, times(readOnlySerializableCount))
            .setTransactionMode(TransactionMode.READ_ONLY_TRANSACTION);
      }
    }

    ConnectionImpl repeatableReadConnection = mock(ConnectionImpl.class);
    ConnectionStatementExecutorImpl repeatableReadExecutor =
        new ConnectionStatementExecutorImpl(repeatableReadConnection);
    int repeatableReadCount = 0;
    for (String sql :
        ImmutableList.of(
            "/* comment */ begin isolation level repeatable read",
            "-- comment\nstart work read write, isolation level repeatable read")) {
      ParsedStatement statement = parser.parse(Statement.of(sql));
      assertEquals(sql, StatementType.CLIENT_SIDE, statement.getType());
      statement.getClientSideStatement().execute(repeatableReadExecutor, statement);

      repeatableReadCount++;
      verify(repeatableReadConnection, times(repeatableReadCount))
          .beginTransaction(IsolationLevel.REPEATABLE_READ);
    }
    verify(repeatableReadConnection, times(1))
        .setTransactionMode(TransactionMode.READ_WRITE_TRANSACTION);

    ConnectionImpl bareBeginConnection = mock(ConnectionImpl.class);
    ConnectionStatementExecutorImpl bareBeginExecutor =
        new ConnectionStatementExecutorImpl(bareBeginConnection);
    int bareBeginCount = 0;
    for (String sql :
        ImmutableList.of("/* comment */ begin", "-- comment\nbegin transaction", "/* c */ start")) {
      ParsedStatement statement = parser.parse(Statement.of(sql));
      assertEquals(sql, StatementType.CLIENT_SIDE, statement.getType());
      statement.getClientSideStatement().execute(bareBeginExecutor, statement);

      bareBeginCount++;
      verify(bareBeginConnection, times(bareBeginCount)).beginTransaction();
      verify(bareBeginConnection, never()).setTransactionMode(any());
    }
  }

  @Test
  public void testGetParameterValueFailsClosedOnNonMatchingSql() throws Exception {
    ClientSideStatementImpl beginStatement =
        parser.getClientSideStatements().stream()
            .filter(s -> s.getStatementType() == ClientSideStatementType.BEGIN)
            .findFirst()
            .orElseThrow(AssertionError::new);
    ClientSideStatementPgBeginExecutor executor =
        new ClientSideStatementPgBeginExecutor(beginStatement);

    for (String invalidSql :
        ImmutableList.of(
            "SELECT 1",
            "/* unterminated comment",
            "# hash comments are invalid in PG\nBEGIN READ ONLY")) {
      ParsedStatement invalidStatement = parser.parse(Statement.of(invalidSql));
      SpannerException exception =
          assertThrows(
              invalidSql,
              SpannerException.class,
              () -> executor.getParameterValue(invalidStatement));
      assertEquals(invalidSql, ErrorCode.INVALID_ARGUMENT, exception.getErrorCode());
    }
  }
}

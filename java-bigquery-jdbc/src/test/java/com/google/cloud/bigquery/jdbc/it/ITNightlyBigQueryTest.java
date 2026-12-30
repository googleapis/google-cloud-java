/*
 * Copyright 2024 Google LLC
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.google.cloud.bigquery.jdbc.it;

import static com.google.common.truth.Truth.assertThat;
import static java.util.Arrays.asList;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.cloud.ServiceOptions;
import com.google.cloud.bigquery.Job;
import com.google.cloud.bigquery.JobInfo;
import com.google.cloud.bigquery.QueryJobConfiguration;
import com.google.cloud.bigquery.exception.BigQueryJdbcException;
import com.google.cloud.bigquery.exception.BigQueryJdbcSqlSyntaxErrorException;
import com.google.cloud.bigquery.jdbc.BigQueryConnection;
import com.google.cloud.bigquery.jdbc.BigQueryDriver;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.Date;
import java.sql.Driver;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Struct;
import java.sql.Time;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Properties;
import java.util.Random;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

public class ITNightlyBigQueryTest extends ITBase {
  static final String PROJECT_ID = ServiceOptions.getDefaultProjectId();
  static Connection bigQueryConnection;
  static Statement bigQueryStatement;
  private static final Random random = new Random();
  private static final int randomNumber = random.nextInt(9999);
  private static final String CONSTRAINTS_DATASET = "JDBC_CONSTRAINTS_TEST_DATASET";
  private static final String CONSTRAINTS_TABLE_NAME = "JDBC_CONSTRAINTS_TEST_TABLE";
  private static final String CONSTRAINTS_TABLE_NAME2 = "JDBC_CONSTRAINTS_TEST_TABLE2";
  private static final String CALLABLE_STMT_PROC_NAME = "IT_CALLABLE_STMT_PROC_TEST";
  private static final String CALLABLE_STMT_TABLE_NAME = "IT_CALLABLE_STMT_PROC_TABLE";
  private static final String CALLABLE_STMT_PARAM_KEY = "CALL_STMT_PARAM_KEY";
  private static final String CALLABLE_STMT_DML_INSERT_PROC_NAME =
      "IT_CALLABLE_STMT_PROC_DML_INSERT_TEST";
  private static final String CALLABLE_STMT_DML_UPDATE_PROC_NAME =
      "IT_CALLABLE_STMT_PROC_DML_UPDATE_TEST";
  private static final String CALLABLE_STMT_DML_DELETE_PROC_NAME =
      "IT_CALLABLE_STMT_PROC_DML_DELETE_TEST";
  private static final String CALLABLE_STMT_DML_TABLE_NAME = "IT_CALLABLE_STMT_PROC_DML_TABLE";
  private static String DATASET;
  private static String DATASET2;
  static final String session_enabled_connection_uri = ITBase.connectionUrl + "EnableSession=1;";

  static final String connection_uri = ITBase.connectionUrl;

  @BeforeAll
  public static void beforeClass() throws SQLException {
    DATASET = ITBase.getSharedDataset();
    DATASET2 = ITBase.getSharedDataset2();
    bigQueryConnection = DriverManager.getConnection(connection_uri, new Properties());
    bigQueryStatement = bigQueryConnection.createStatement();
  }

  @AfterAll
  public static void afterClass() throws SQLException {
    bigQueryStatement.close();
    bigQueryConnection.close();
  }

  @Test
  public void testMergeInExecuteBatch() throws SQLException {
    Random random = new Random();
    String TABLE_NAME1 = "Inventory" + random.nextInt(9999);
    String TABLE_NAME2 = "DetailedInventory" + random.nextInt(9999);

    String createQuery =
        String.format(
            "CREATE OR REPLACE TABLE %s.%s (`product` STRING, `quantity` INTEGER);",
            DATASET, TABLE_NAME1);

    String createQuery2 =
        String.format(
            "CREATE OR REPLACE TABLE %s.%s (`product` STRING, `quantity` INTEGER,"
                + " `supply_constrained` BOOLEAN, `comment` STRING);",
            DATASET, TABLE_NAME2);

    String insertQuery2 =
        String.format(
            "INSERT INTO %s.%s (product, quantity, supply_constrained, comment) "
                + "VALUES ('countertop microwave', 20, NULL,'[]' ),"
                + " ('front load washer', 20, false,'[]' ), "
                + " ('microwave', 20, false,'[]' ), "
                + " ('refrigerator', 10, false,'[]' );",
            DATASET, TABLE_NAME2);

    bigQueryStatement.execute(createQuery);
    bigQueryStatement.execute(createQuery2);
    bigQueryStatement.execute(insertQuery2);

    String insertQuery =
        String.format(
            "INSERT INTO %s.%s (product, quantity) "
                + "VALUES (?,? ), (?,? ), (?,? ), (?,? ), (?,? ), (?,? );",
            DATASET, TABLE_NAME1);
    PreparedStatement insertPs = bigQueryConnection.prepareStatement(insertQuery);
    insertPs.setString(1, "dishwasher");
    insertPs.setInt(2, 30);
    insertPs.setString(3, "dryer");
    insertPs.setInt(4, 30);
    insertPs.setString(5, "front load washer");
    insertPs.setInt(6, 20);
    insertPs.setString(7, "microwave");
    insertPs.setInt(8, 20);
    insertPs.setString(9, "oven");
    insertPs.setInt(10, 5);
    insertPs.setString(11, "top load washer");
    insertPs.setInt(12, 10);

    int insertStatus = insertPs.executeUpdate();
    assertEquals(6, insertStatus);

    String updateQuery =
        String.format("UPDATE %s.%s SET quantity=? WHERE product=?", DATASET, TABLE_NAME1);
    PreparedStatement updatePs = bigQueryConnection.prepareStatement(updateQuery);
    updatePs.setString(2, "dryer");
    updatePs.setInt(1, 35);

    int updateStatus = updatePs.executeUpdate();
    assertEquals(1, updateStatus);

    String deleteQuery = String.format("DELETE FROM %s.%s WHERE product=?", DATASET, TABLE_NAME1);
    PreparedStatement deletePs = bigQueryConnection.prepareStatement(deleteQuery);
    deletePs.setString(1, "dishwasher");

    int deleteStatus = deletePs.executeUpdate();
    assertEquals(1, deleteStatus);

    Statement statement = bigQueryConnection.createStatement();
    String mergeQuery =
        String.format(
            "MERGE %s.%s T\n"
                + "USING %s.%s S\n"
                + "ON T.product = S.product\n"
                + "WHEN NOT MATCHED AND quantity < 100 THEN\n"
                + "  INSERT(product, quantity, supply_constrained, comment)\n"
                + "  VALUES(product, quantity, true, '[]')\n",
            DATASET, TABLE_NAME2, DATASET, TABLE_NAME1);
    statement.addBatch(mergeQuery);
    int[] result = statement.executeBatch();

    assertEquals(1, result.length);
    assertEquals(3, result[0]);
    bigQueryStatement.execute(String.format("DROP TABLE %s.%s", DATASET, TABLE_NAME1));
    bigQueryStatement.execute(String.format("DROP TABLE %s.%s", DATASET, TABLE_NAME2));
  }

  @Test
  @Tag("disable_universe_domain")
  public void testValidLongRunningQuery() throws SQLException {
    // setup
    String selectQuery =
        "SELECT * FROM `bigquery-public-data.deepmind_alphafold.metadata` LIMIT 50000";

    // Read data via JDBC
    ResultSet resultSet = bigQueryStatement.executeQuery(selectQuery);
    assertNotNull(resultSet);

    for (int i = 0; i < 50000; i++) {
      resultSet.next();
      assertFalse(resultSet.wasNull());
      assertNotNull(resultSet.getString(5));
    }

    // clean up
    resultSet.close();
  }

  @Test
  public void testQueryInterruptGracefullyStopsExplicitJob()
      throws SQLException, InterruptedException {
    AtomicBoolean threadException = new AtomicBoolean(true);
    Connection bigQueryConnection =
        DriverManager.getConnection(connection_uri + ";JobCreationMode=1", new Properties());
    Statement bigQueryStatement = bigQueryConnection.createStatement();

    // Query will be started in the background thread & we will call cancel from current thread.
    Thread t =
        new Thread(
            () -> {
              SQLException e =
                  assertThrows(
                      SQLException.class, () -> bigQueryStatement.execute(ITBase.query300seconds));
              assertTrue(e.getMessage().contains("User requested cancellation"));
              threadException.set(false);
            });
    t.start();
    // Allow thread to actually initiate the query
    // Even when job is created, we might be using `query` API which means if we cancle within first
    // 10 seconds,
    // it is similar to Optional job cancellation. Need to wait until after we're in "Wait for job
    // completion" mode.
    Thread.sleep(15000);
    bigQueryStatement.cancel();
    // Wait until background thread is finished
    t.join();
    assertFalse(threadException.get());
    // Ensure statement can be used again
    assertFalse(bigQueryStatement.isClosed());
    bigQueryStatement.executeQuery("SELECT 1");
  }

  @Test
  public void testQueryInterruptGracefullyStopsOptionalJob()
      throws SQLException, InterruptedException {
    AtomicBoolean threadException = new AtomicBoolean(true);
    Connection bigQueryConnection =
        DriverManager.getConnection(connection_uri + ";JobCreationMode=2", new Properties());
    Statement bigQueryStatement = bigQueryConnection.createStatement();

    // Query will be started in the background thread & we will call cancel from current thread.
    Thread t =
        new Thread(
            () -> {
              SQLException e =
                  assertThrows(
                      SQLException.class, () -> bigQueryStatement.execute(ITBase.query300seconds));
              assertTrue(e.getMessage().contains("Query was cancelled."));
              threadException.set(false);
            });
    t.start();
    // Allow thread to actually initiate the query
    Thread.sleep(3000);
    bigQueryStatement.cancel();
    // Wait until background thread is finished
    t.join();
    assertFalse(threadException.get());
    // Ensure statement can be used again
    assertFalse(bigQueryStatement.isClosed());
    bigQueryStatement.executeQuery("SELECT 1");
  }

  @Test
  @Tag("disable_universe_domain")
  public void testWideColumnQueries() throws SQLException {
    String selectQuery =
        "SELECT * FROM `bigquery-public-data.covid19_open_data_eu.covid19_open_data` LIMIT 50000";

    // Read data via JDBC
    ResultSet resultSet = bigQueryStatement.executeQuery(selectQuery);
    assertNotNull(resultSet);

    for (int i = 0; i < 50000; i++) {
      resultSet.next();
      assertFalse(resultSet.wasNull());
    }

    // clean up
    resultSet.close();
  }

  @Test
  @Tag("disable_universe_domain")
  public void testExecuteLargeUpdate() throws SQLException {
    String tableName = "JDBC_LARGE_UPDATE_TABLE_" + randomNumber;
    String createQuery =
        String.format(
            "CREATE TABLE %s.%s ("
                + "  gbifid STRING, scientificname STRING, "
                + "  individualcount INTEGER, isReviewed BOOLEAN)",
            DATASET, tableName);

    String insertQuery =
        String.format(
            "INSERT INTO %s.%s (gbifid, scientificname, individualcount) "
                + "SELECT gbifid, scientificname, individualcount  FROM "
                + "bigquery-public-data.gbif.occurrences;",
            DATASET, tableName);
    String updateQuery =
        String.format(
            "UPDATE %s.%s SET isReviewed = false WHERE individualcount >= 0 OR individualcount IS"
                + " NULL",
            DATASET, tableName);

    String selectQuery = String.format("SELECT * FROM %s.%s LIMIT 10", DATASET, tableName);

    bigQueryStatement.execute(createQuery);

    long insertCount = bigQueryStatement.executeLargeUpdate(insertQuery);
    assertTrue(insertCount > Integer.MAX_VALUE);

    long updateCount = bigQueryStatement.executeLargeUpdate(updateQuery);
    assertTrue(updateCount > Integer.MAX_VALUE);

    ResultSet selectResult = bigQueryStatement.executeQuery(selectQuery);
    assertTrue(selectResult.next());
    assertFalse(selectResult.getBoolean("isReviewed"));
    bigQueryStatement.execute(String.format("DROP TABLE IF EXISTS %S.%s", DATASET, tableName));
  }

  @Test
  public void testHTAPIWithValidDestinationTableSavesQueriesWithStandardSQL() throws SQLException {
    // setup
    String connection_uri =
        ITNightlyBigQueryTest.connection_uri
            + "QueryDialect=SQL;"
            + "LargeResultTable=destination_table_test;"
            + "LargeResultDataset=INTEGRATION_TESTS;"
            + "EnableHighThroughputAPI=1;";
    String selectLegacyQuery = "SELECT * FROM UNNEST(GENERATE_ARRAY(1, 200000))";
    Driver driver = BigQueryDriver.getRegisteredDriver();
    Connection connection = driver.connect(connection_uri, new Properties());
    Statement statement = connection.createStatement();

    // act
    ResultSet resultSet = statement.executeQuery(selectLegacyQuery);

    // assertion
    assertNotNull(resultSet);
    assertArrowResultSet(resultSet);
    resultSet.close();
    connection.close();
    String selectQuery = "SELECT * FROM INTEGRATION_TESTS.destination_table_test;";
    ResultSet actualResultSet = bigQueryStatement.executeQuery(selectQuery);
    assertEquals(200000, resultSetRowCount(actualResultSet));

    // clean up
    String deleteRows = "DELETE FROM `INTEGRATION_TESTS.destination_table_test` WHERE 1=1;";
    bigQueryStatement.execute(deleteRows);
  }

  @Test
  public void testBigQueryConcurrentLimitWithExecuteBatch() throws SQLException {
    // setup
    String BATCH_TABLE = "JDBC_EXECUTE_BATCH_TABLE_CONCURRENT_LIMIT_" + random.nextInt(99);
    String createBatchTable =
        String.format(
            "CREATE OR REPLACE TABLE %s.%s (`id` INTEGER, `name` STRING, `age` INTEGER);",
            DATASET, BATCH_TABLE);
    bigQueryStatement.execute(createBatchTable);
    Driver driver = BigQueryDriver.getRegisteredDriver();
    Connection connection = driver.connect(connection_uri, new Properties());
    Statement statement = connection.createStatement();

    // act
    // batch bypasses the 16 concurrent limit
    int[] results;
    for (int i = 0; i < 30; i++) {
      String insertQuery =
          "INSERT INTO "
              + DATASET
              + "."
              + BATCH_TABLE
              + " (id, name, age) "
              + "VALUES (12, 'Farhan', "
              + randomNumber
              + i
              + "); ";
      statement.addBatch(insertQuery);
    }
    results = statement.executeBatch();

    for (int updateCount : results) {
      assertEquals(1, updateCount);
    }
    bigQueryStatement.execute(String.format("DROP TABLE IF EXISTS %S.%s", DATASET, BATCH_TABLE));
  }

  @Test
  public void testValidExecuteBatch() throws SQLException {
    // setup
    String BATCH_TABLE = "JDBC_EXECUTE_BATCH_TABLE_" + random.nextInt(99);
    String createBatchTable =
        String.format(
            "CREATE OR REPLACE TABLE %s.%s (`id` INTEGER, `name` STRING, `age` INTEGER);",
            DATASET, BATCH_TABLE);
    bigQueryStatement.execute(createBatchTable);
    Driver driver = BigQueryDriver.getRegisteredDriver();
    Connection connection = driver.connect(connection_uri, new Properties());
    Statement statement = connection.createStatement();

    // act
    // batch bypasses the 16 concurrent limit
    int[] results;
    for (int i = 0; i < 30; i++) {
      String insertQuery =
          "INSERT INTO "
              + DATASET
              + "."
              + BATCH_TABLE
              + " (id, name, age) "
              + "VALUES (12, 'Farhan', "
              + randomNumber
              + i
              + "); ";
      statement.addBatch(insertQuery);
    }
    results = statement.executeBatch();

    // assertions
    assertEquals(30, results.length);
    for (int updateCount : results) {
      assertEquals(1, updateCount);
    }
    bigQueryStatement.execute(String.format("DROP TABLE IF EXISTS %S.%s", DATASET, BATCH_TABLE));
  }

  @Test
  public void testValidExecuteBatchWithMultipleDatasets() throws SQLException {
    // setup
    String BATCH_TABLE = "JDBC_EXECUTE_BATCH_TABLE_MULTIPLE_DATASET_" + random.nextInt(99);
    String createBatchTable =
        String.format(
            "CREATE OR REPLACE TABLE %s.%s (`id` INTEGER, `name` STRING, `age` INTEGER);",
            DATASET, BATCH_TABLE);
    String createBatchTable2 =
        String.format(
            "CREATE OR REPLACE TABLE %s.%s (`id` INTEGER, `name` STRING, `age` INTEGER);",
            DATASET2, BATCH_TABLE);
    bigQueryStatement.execute(createBatchTable);
    bigQueryStatement.execute(createBatchTable2);
    Driver driver = BigQueryDriver.getRegisteredDriver();
    Connection connection = driver.connect(connection_uri, new Properties());
    Statement statement = connection.createStatement();

    // act
    int[] results;
    for (int i = 0; i < 15; i++) {
      String insertQuery =
          "INSERT INTO "
              + DATASET
              + "."
              + BATCH_TABLE
              + " (id, name, age) "
              + "VALUES (12, 'Farhan', "
              + randomNumber
              + i
              + "); ";
      statement.addBatch(insertQuery);
    }
    for (int i = 0; i < 15; i++) {
      String insertQuery =
          "INSERT INTO "
              + DATASET2
              + "."
              + BATCH_TABLE
              + " (id, name, age) "
              + "VALUES (12, 'Farhan', "
              + randomNumber
              + i
              + "); ";
      statement.addBatch(insertQuery);
    }
    results = statement.executeBatch();

    // assertions
    for (int updateCount : results) {
      assertEquals(1, updateCount);
    }

    // do a select to validate row count on each
    String selectQuery = String.format("SELECT id, name, age FROM %s.%s ;", DATASET, BATCH_TABLE);
    ResultSet resultSet = bigQueryStatement.executeQuery(selectQuery);
    assertEquals(15, resultSetRowCount(resultSet));
    selectQuery = String.format("SELECT id, name, age FROM %s.%s ;", DATASET2, BATCH_TABLE);
    resultSet = bigQueryStatement.executeQuery(selectQuery);
    assertEquals(15, resultSetRowCount(resultSet));
    bigQueryStatement.execute(String.format("DROP TABLE IF EXISTS %S.%s", DATASET, BATCH_TABLE));
  }

  @Test
  public void testValidExecuteBatchWithMultipleTables() throws SQLException {
    // setup
    String BATCH_TABLE = "JDBC_EXECUTE_BATCH_TABLE_MULTI_TABLES_" + random.nextInt(99);
    String BATCH_TABLE_2 = "JDBC_EXECUTE_BATCH_TABLE_MULTI_TABLES_" + random.nextInt(99);
    String createBatchTable =
        String.format(
            "CREATE OR REPLACE TABLE %s.%s (`id` INTEGER, `name` STRING, `age` INTEGER);",
            DATASET, BATCH_TABLE);
    String createBatchTable2 =
        String.format(
            "CREATE OR REPLACE TABLE %s.%s (`id` INTEGER, `name` STRING, `age` INTEGER);",
            DATASET, BATCH_TABLE_2);
    bigQueryStatement.execute(createBatchTable);
    bigQueryStatement.execute(createBatchTable2);
    Driver driver = BigQueryDriver.getRegisteredDriver();
    Connection connection = driver.connect(connection_uri, new Properties());
    Statement statement = connection.createStatement();

    // act
    int[] results;
    for (int i = 0; i < 5; i++) {
      String insertQuery =
          "INSERT INTO "
              + DATASET
              + "."
              + BATCH_TABLE
              + " (id, name, age) "
              + "VALUES (12, 'Farhan', "
              + randomNumber
              + i
              + "); ";
      statement.addBatch(insertQuery);
    }
    for (int i = 0; i < 5; i++) {
      String insertQuery =
          "INSERT INTO "
              + DATASET
              + "."
              + BATCH_TABLE_2
              + " (id, name, age) "
              + "VALUES (12, 'Farhan', "
              + randomNumber
              + i
              + "); ";
      statement.addBatch(insertQuery);
    }
    results = statement.executeBatch();

    // assertions
    for (int updateCount : results) {
      assertEquals(1, updateCount);
    }

    // do a select to test row count on each
    String selectQuery = String.format("SELECT id, name, age FROM %s.%s ;", DATASET, BATCH_TABLE);
    ResultSet resultSet = bigQueryStatement.executeQuery(selectQuery);
    assertEquals(5, resultSetRowCount(resultSet));
    selectQuery = String.format("SELECT id, name, age FROM %s.%s ;", DATASET, BATCH_TABLE_2);
    resultSet = bigQueryStatement.executeQuery(selectQuery);
    assertEquals(5, resultSetRowCount(resultSet));
    bigQueryStatement.execute(String.format("DROP TABLE IF EXISTS %S.%s", DATASET, BATCH_TABLE));
    bigQueryStatement.execute(String.format("DROP TABLE IF EXISTS %S.%s", DATASET, BATCH_TABLE_2));
  }

  @Test
  public void testPreparedStatementExecuteUpdate() throws SQLException {
    Random random = new Random();
    String TABLE_NAME1 = "Inventory" + random.nextInt(9999);
    String TABLE_NAME2 = "DetailedInventory" + random.nextInt(9999);

    String createQuery =
        String.format(
            "CREATE OR REPLACE TABLE %s.%s (`product` STRING, `quantity` INTEGER);",
            DATASET, TABLE_NAME1);

    String createQuery2 =
        String.format(
            "CREATE OR REPLACE TABLE %s.%s (`product` STRING, `quantity` INTEGER,"
                + " `supply_constrained` BOOLEAN, `comment` STRING);",
            DATASET, TABLE_NAME2);

    String insertQuery2 =
        String.format(
            "INSERT INTO %s.%s (product, quantity, supply_constrained, comment) "
                + "VALUES ('countertop microwave', 20, NULL,'[]' ),"
                + " ('front load washer', 20, false,'[]' ), "
                + " ('microwave', 20, false,'[]' ), "
                + " ('refrigerator', 10, false,'[]' );",
            DATASET, TABLE_NAME2);

    bigQueryStatement.execute(createQuery);
    bigQueryStatement.execute(createQuery2);
    bigQueryStatement.execute(insertQuery2);

    String insertQuery =
        String.format(
            "INSERT INTO %s.%s (product, quantity) "
                + "VALUES (?,? ), (?,? ), (?,? ), (?,? ), (?,? ), (?,? );",
            DATASET, TABLE_NAME1);
    PreparedStatement insertPs = bigQueryConnection.prepareStatement(insertQuery);
    insertPs.setString(1, "dishwasher");
    insertPs.setInt(2, 30);
    insertPs.setString(3, "dryer");
    insertPs.setInt(4, 30);
    insertPs.setString(5, "front load washer");
    insertPs.setInt(6, 20);
    insertPs.setString(7, "microwave");
    insertPs.setInt(8, 20);
    insertPs.setString(9, "oven");
    insertPs.setInt(10, 5);
    insertPs.setString(11, "top load washer");
    insertPs.setInt(12, 10);

    int insertStatus = insertPs.executeUpdate();
    assertEquals(6, insertStatus);

    String updateQuery =
        String.format("UPDATE %s.%s SET quantity=? WHERE product=?", DATASET, TABLE_NAME1);
    PreparedStatement updatePs = bigQueryConnection.prepareStatement(updateQuery);
    updatePs.setString(2, "dryer");
    updatePs.setInt(1, 35);

    int updateStatus = updatePs.executeUpdate();
    assertEquals(1, updateStatus);

    String deleteQuery = String.format("DELETE FROM %s.%s WHERE product=?", DATASET, TABLE_NAME1);
    PreparedStatement deletePs = bigQueryConnection.prepareStatement(deleteQuery);
    deletePs.setString(1, "dishwasher");

    int deleteStatus = deletePs.executeUpdate();
    assertEquals(1, deleteStatus);

    String mergeQuery =
        String.format(
            "MERGE %s.%s T\n"
                + "USING %s.%s S\n"
                + "ON T.product = S.product\n"
                + "WHEN NOT MATCHED AND quantity < ? THEN\n"
                + "  INSERT(product, quantity, supply_constrained, comment)\n"
                + "  VALUES(product, quantity, true, ?)\n"
                + "WHEN NOT MATCHED THEN\n"
                + "  INSERT(product, quantity, supply_constrained)\n"
                + "  VALUES(product, quantity, false)",
            DATASET, TABLE_NAME2, DATASET, TABLE_NAME1);
    PreparedStatement mergePs = bigQueryConnection.prepareStatement(mergeQuery);
    mergePs.setInt(1, 20);
    mergePs.setString(2, "comment" + random.nextInt(999));

    int mergeStatus = mergePs.executeUpdate();
    assertEquals(3, mergeStatus);

    ResultSet rs =
        bigQueryStatement.executeQuery(
            String.format("SELECT COUNT(*) AS row_count\n" + "FROM %s.%s", DATASET, TABLE_NAME2));
    rs.next();
    assertEquals(7, rs.getInt(1));

    String dropQuery = String.format("DROP TABLE %s.%s", DATASET, TABLE_NAME1);
    int dropStatus = bigQueryStatement.executeUpdate(dropQuery);
    assertEquals(0, dropStatus);
    bigQueryStatement.execute(String.format("DROP TABLE %s.%s", DATASET, TABLE_NAME2));
  }

  @Test
  public void testFailedStatementInTheMiddleOfExecuteBatchStopsExecuting() throws SQLException {
    // setup
    String BATCH_TABLE = "JDBC_EXECUTE_BATCH_TABLE_ERROR_IN_MIDDLE_" + random.nextInt(99);
    String createBatchTable =
        String.format(
            "CREATE OR REPLACE TABLE %s.%s (`id` INTEGER, `name` STRING, `age` INTEGER);",
            DATASET, BATCH_TABLE);
    String createBatchTable2 =
        String.format(
            "CREATE OR REPLACE TABLE %s.%s (`id` INTEGER, `name` STRING, `age` INTEGER);",
            DATASET2, BATCH_TABLE);
    bigQueryStatement.execute(createBatchTable);
    bigQueryStatement.execute(createBatchTable2);
    Driver driver = BigQueryDriver.getRegisteredDriver();
    Connection connection = driver.connect(connection_uri, new Properties());
    Statement statement = connection.createStatement();
    String dropQuery = String.format("DROP TABLE %s.%s", DATASET2, BATCH_TABLE);

    // act
    for (int i = 0; i < 20; i++) {
      if (i == 10) {
        statement.addBatch(
            "INSERT INTO "
                + DATASET2
                + "."
                + BATCH_TABLE
                + " (id, name, age) "
                + "VALUES (12, 'Farhan', "
                + randomNumber
                + i
                + "); ");
      } else {
        statement.addBatch(
            "INSERT INTO "
                + DATASET
                + "."
                + BATCH_TABLE
                + " (id, name, age) "
                + "VALUES (12, 'Farhan', "
                + randomNumber
                + i
                + "); ");
      }
    }
    bigQueryStatement.execute(dropQuery);

    // assertions
    assertThrows(BigQueryJdbcException.class, statement::executeBatch);
    String selectQuery = String.format("SELECT id, name, age FROM %s.%s ;", DATASET, BATCH_TABLE);
    ResultSet resultSet = bigQueryStatement.executeQuery(selectQuery);
    assertEquals(10, resultSetRowCount(resultSet));
    bigQueryStatement.execute(String.format("DROP TABLE %s.%s", DATASET, BATCH_TABLE));
  }

  @Test
  @Tag("disable_universe_domain")
  public void testHTAPIWithValidDestinationTableSavesQueriesWithLegacy() throws SQLException {
    // setup
    String connection_uri =
        ITNightlyBigQueryTest.connection_uri
            + "QueryDialect=BIG_QUERY;"
            + "LargeResultTable=destination_table_test;"
            + "LargeResultDataset=INTEGRATION_TESTS;"
            + "EnableHighThroughputAPI=1;";
    String selectLegacyQuery =
        "SELECT * FROM [bigquery-public-data.deepmind_alphafold.metadata] LIMIT 200000;";
    Driver driver = BigQueryDriver.getRegisteredDriver();
    Connection connection = driver.connect(connection_uri, new Properties());
    Statement statement = connection.createStatement();

    // act
    ResultSet resultSet = statement.executeQuery(selectLegacyQuery);

    // assertion
    assertNotNull(resultSet);
    String selectQuery = "SELECT * FROM INTEGRATION_TESTS.destination_table_test;";
    ResultSet actualResultSet = bigQueryStatement.executeQuery(selectQuery);
    assertTrue(0 < resultSetRowCount(actualResultSet));

    // clean up
    String deleteRows = "DELETE FROM `INTEGRATION_TESTS.destination_table_test` WHERE 1=1;";
    bigQueryStatement.execute(deleteRows);
  }

  @Test
  public void testMultiStatementTransactionRollbackByUser() throws SQLException {
    String TRANSACTION_TABLE = "JDBC_TRANSACTION_TABLE" + random.nextInt(99);
    String createTransactionTable =
        String.format(
            "CREATE OR REPLACE TABLE %s.%s (`id` INTEGER, `name` STRING, `age` INTEGER);",
            DATASET, TRANSACTION_TABLE);
    String insertQuery =
        String.format(
            "INSERT INTO %s.%s (id, name, age) VALUES (12, 'Farhan', %s);",
            DATASET, TRANSACTION_TABLE, randomNumber);
    String updateQuery =
        String.format(
            "UPDATE %s.%s SET age = 14 WHERE age = %s;", DATASET, TRANSACTION_TABLE, randomNumber);
    String selectQuery =
        String.format("SELECT id, name, age FROM %s.%s WHERE id = 12;", DATASET, TRANSACTION_TABLE);

    bigQueryStatement.execute(createTransactionTable);

    BigQueryConnection connection =
        DriverManager.getConnection(session_enabled_connection_uri)
            .unwrap(BigQueryConnection.class);
    connection.setAutoCommit(false);
    Statement statement = connection.createStatement();
    assertTrue(connection.isTransactionStarted());

    boolean status = statement.execute(insertQuery);
    assertFalse(status);
    int rows = statement.executeUpdate(updateQuery);
    assertEquals(1, rows);
    status = statement.execute(selectQuery);
    assertTrue(status);
    connection.rollback();
    assertTrue(
        connection.isTransactionStarted(),
        "After rollback() in manual commit mode, a new transaction should be started.");

    // Separate query to check if transaction rollback worked
    ResultSet resultSet = bigQueryStatement.executeQuery(selectQuery);
    assertFalse(resultSet.next());

    bigQueryStatement.execute(
        String.format("DROP TABLE IF EXISTS %S.%s", DATASET, TRANSACTION_TABLE));
    connection.close();
  }

  @Test
  public void testMultiStatementTransactionDoesNotCommitWithoutCommit() throws SQLException {
    String TRANSACTION_TABLE = "JDBC_TRANSACTION_TABLE" + random.nextInt(99);
    String createTransactionTable =
        String.format(
            "CREATE OR REPLACE TABLE %s.%s (`id` INTEGER, `name` STRING, `age` INTEGER);",
            DATASET, TRANSACTION_TABLE);
    String insertQuery =
        String.format(
            "INSERT INTO %s.%s (id, name, age) VALUES (12, 'Farhan', %s);",
            DATASET, TRANSACTION_TABLE, randomNumber);
    String updateQuery =
        String.format(
            "UPDATE %s.%s SET age = 14 WHERE age = %s;", DATASET, TRANSACTION_TABLE, randomNumber);
    String selectQuery =
        String.format("SELECT id, name, age FROM %s.%s WHERE id = 12;", DATASET, TRANSACTION_TABLE);

    bigQueryStatement.execute(createTransactionTable);
    BigQueryConnection connection =
        DriverManager.getConnection(session_enabled_connection_uri)
            .unwrap(BigQueryConnection.class);
    connection.setAutoCommit(false);
    Statement statement = connection.createStatement();
    assertTrue(connection.isTransactionStarted());

    boolean status = statement.execute(insertQuery);
    assertFalse(status);
    int rows = statement.executeUpdate(updateQuery);
    assertEquals(1, rows);
    status = statement.execute(selectQuery);
    assertTrue(status);

    // Separate query to check nothing committed
    ResultSet resultSet = bigQueryStatement.executeQuery(selectQuery);
    assertFalse(resultSet.next());

    bigQueryStatement.execute(
        String.format("DROP TABLE IF EXISTS %S.%s", DATASET, TRANSACTION_TABLE));
    statement.close();
    connection.close();
  }

  @Test
  public void testValidMultiStatementTransactionCommits() throws SQLException {
    String TRANSACTION_TABLE = "JDBC_TRANSACTION_TABLE" + random.nextInt(99);
    String createTransactionTable =
        String.format(
            "CREATE OR REPLACE TABLE %s.%s (`id` INTEGER, `name` STRING, `age` INTEGER);",
            DATASET, TRANSACTION_TABLE);
    String insertQuery =
        String.format(
            "INSERT INTO %s.%s (id, name, age) VALUES (12, 'Farhan', %s);",
            DATASET, TRANSACTION_TABLE, randomNumber);
    String updateQuery =
        String.format(
            "UPDATE %s.%s SET age = 14 WHERE age = %s;", DATASET, TRANSACTION_TABLE, randomNumber);
    String selectQuery =
        String.format("SELECT id, name, age FROM %s.%s WHERE id = 12;", DATASET, TRANSACTION_TABLE);

    bigQueryStatement.execute(createTransactionTable);
    BigQueryConnection connection =
        DriverManager.getConnection(session_enabled_connection_uri)
            .unwrap(BigQueryConnection.class);
    connection.setAutoCommit(false);
    Statement statement = connection.createStatement();
    assertTrue(connection.isTransactionStarted());

    boolean status = statement.execute(insertQuery);
    assertFalse(status);
    status = statement.execute(updateQuery);
    assertFalse(status);
    status = statement.execute(selectQuery);
    assertTrue(status);
    connection.commit();

    // Separate query to check inserted and updated data committed
    ResultSet resultSet = bigQueryStatement.executeQuery(selectQuery);
    assertTrue(resultSet.next());
    assertEquals(14, resultSet.getInt(3));

    bigQueryStatement.execute(
        String.format("DROP TABLE IF EXISTS %S.%s", DATASET, TRANSACTION_TABLE));
    statement.close();
    connection.close();
  }

  @Test
  public void testConnectionWithMultipleTransactionCommits() throws SQLException {
    String TRANSACTION_TABLE = "JDBC_TRANSACTION_TABLE" + random.nextInt(99);
    String createTransactionTable =
        String.format(
            "CREATE OR REPLACE TABLE %s.%s (`id` INTEGER, `name` STRING, `age` INTEGER);",
            DATASET, TRANSACTION_TABLE);
    String insertQuery =
        String.format(
            "INSERT INTO %s.%s (id, name, age) VALUES (12, 'Farhan', %s);",
            DATASET, TRANSACTION_TABLE, randomNumber);
    String updateQuery =
        String.format(
            "UPDATE %s.%s SET age = 14 WHERE age = %s;", DATASET, TRANSACTION_TABLE, randomNumber);
    String selectQuery =
        String.format("SELECT id, name, age FROM %s.%s WHERE id = 12;", DATASET, TRANSACTION_TABLE);

    bigQueryStatement.execute(createTransactionTable);
    BigQueryConnection connection =
        DriverManager.getConnection(session_enabled_connection_uri)
            .unwrap(BigQueryConnection.class);
    connection.setAutoCommit(false);

    Statement statement = connection.createStatement();
    assertTrue(connection.isTransactionStarted());
    boolean status = statement.execute(insertQuery);
    assertFalse(status);
    status = statement.execute(updateQuery);
    assertFalse(status);
    status = statement.execute(selectQuery);
    assertTrue(status);
    connection.commit();

    connection.setAutoCommit(false);
    assertTrue(connection.isTransactionStarted());
    statement.execute(insertQuery);
    connection.rollback();

    ResultSet resultSet = bigQueryStatement.executeQuery(selectQuery);
    int count = 0;
    while (resultSet.next()) {
      count++;
    }
    assertEquals(1, count);

    bigQueryStatement.execute(
        String.format("DROP TABLE IF EXISTS %S.%s", DATASET, TRANSACTION_TABLE));
    connection.close();
  }

  @Test
  public void testTransactionRollbackOnError() throws SQLException {
    String TRANSACTION_TABLE = "JDBC_TRANSACTION_TABLE" + random.nextInt(99);
    String createTransactionTable =
        String.format(
            "CREATE OR REPLACE TABLE %s.%s (`id` INTEGER, `name` STRING, `age` INTEGER);",
            DATASET, TRANSACTION_TABLE);
    String selectQuery =
        String.format("SELECT id, name, age FROM %s.%s ;", DATASET, TRANSACTION_TABLE);

    bigQueryStatement.execute(createTransactionTable);
    String transactionOnError =
        "BEGIN\n"
            + "\n"
            + "  BEGIN TRANSACTION;\n"
            + "  INSERT INTO "
            + DATASET
            + "."
            + TRANSACTION_TABLE
            + "\n"
            + "    VALUES (39, 'Drake', 123);\n"
            + "  SELECT 1/0;\n"
            + "  COMMIT TRANSACTION;\n"
            + "\n"
            + "EXCEPTION WHEN ERROR THEN\n"
            + "  SELECT @@error.message;\n"
            + "  ROLLBACK TRANSACTION;\n"
            + "END;";
    BigQueryConnection connection =
        DriverManager.getConnection(session_enabled_connection_uri)
            .unwrap(BigQueryConnection.class);
    Statement statement = connection.createStatement();
    statement.execute(transactionOnError);

    // do a check to see if no vals inserted
    ResultSet resultSet = bigQueryStatement.executeQuery(selectQuery);
    assertFalse(resultSet.next());

    bigQueryStatement.execute(
        String.format("DROP TABLE IF EXISTS %S.%s", DATASET, TRANSACTION_TABLE));
    connection.close();
  }

  @Test
  public void testClearBatchClears() throws SQLException {
    // setup
    String BATCH_TABLE = "JDBC_EXECUTE_BATCH_TABLE_CLEAR_BATCH_" + random.nextInt(99);
    String createBatchTable =
        String.format(
            "CREATE OR REPLACE TABLE %s.%s (`id` INTEGER, `name` STRING, `age` INTEGER);",
            DATASET, BATCH_TABLE);
    bigQueryStatement.execute(createBatchTable);
    String updateQuery =
        String.format(
            "UPDATE %s.%s SET age = 13 WHERE age = %s;", DATASET, BATCH_TABLE, randomNumber);
    Driver driver = BigQueryDriver.getRegisteredDriver();
    Connection connection = driver.connect(connection_uri, new Properties());
    Statement statement = connection.createStatement();

    // act
    statement.addBatch(updateQuery);
    statement.clearBatch();
    int[] results = statement.executeBatch();

    // assertion
    assertEquals(0, results.length);
    bigQueryStatement.execute(String.format("DROP TABLE IF EXISTS %S.%s", DATASET, BATCH_TABLE));
    connection.close();
  }

  @Test
  public void testMultipleExecuteBatches() throws SQLException {
    // setup
    String BATCH_TABLE = "JDBC_EXECUTE_BATCH_TABLE_MULTI_BATCHES_" + random.nextInt(99);
    String createBatchTable =
        String.format(
            "CREATE OR REPLACE TABLE %s.%s (`id` INTEGER, `name` STRING, `age` INTEGER);",
            DATASET, BATCH_TABLE);
    String insertQuery =
        "INSERT INTO "
            + DATASET
            + "."
            + BATCH_TABLE
            + " (id, name, age) "
            + "VALUES (12, 'Farhan', "
            + randomNumber
            + "); ";
    String insertQuery2 =
        "INSERT INTO "
            + DATASET
            + "."
            + BATCH_TABLE
            + " (id, name, age) "
            + "VALUES (12, 'Farhan', 123), "
            + " (12, 'Farhan', 123); ";
    bigQueryStatement.execute(createBatchTable);
    Driver driver = BigQueryDriver.getRegisteredDriver();
    Connection connection = driver.connect(connection_uri, new Properties());
    Statement statement = connection.createStatement();

    // act
    // batch bypasses the 16 concurrent limit
    statement.addBatch(insertQuery);
    int[] firstResults = statement.executeBatch();
    statement.addBatch(insertQuery2);
    int[] secondResults = statement.executeBatch();

    // assertions
    assertEquals(1, firstResults.length);
    assertEquals(1, secondResults.length);
    assertEquals(1, firstResults[0]);
    assertEquals(2, secondResults[0]);
    bigQueryStatement.execute(String.format("DROP TABLE IF EXISTS %S.%s", DATASET, BATCH_TABLE));
    connection.close();
  }

  @Test
  @Tag("disable_universe_domain")
  public void testValidAllDataTypesSerializationFromSelectQuery() throws SQLException {
    String DATASET = "JDBC_INTEGRATION_DATASET";
    String TABLE_NAME = "JDBC_DATATYPES_INTEGRATION_TEST_TABLE";
    String selectQuery = "select * from " + DATASET + "." + TABLE_NAME;

    ResultSet resultSet = bigQueryStatement.executeQuery(selectQuery);
    assertNotNull(resultSet);
    ResultSetMetaData resultSetMetaData = resultSet.getMetaData();
    resultSet.next();
    assertEquals(16, resultSetMetaData.getColumnCount());
    assertTrue(resultSet.getBoolean(1));
    assertEquals(33, resultSet.getInt(2));
    assertEquals(50.05f, resultSet.getFloat(3), 0.0);
    assertEquals(123.456, resultSet.getDouble(4), 0.0);
    assertEquals(123.456789, resultSet.getDouble(5), 0.0);
    assertEquals("testString", resultSet.getString(6));
    assertEquals("Test String", new String(resultSet.getBytes(7), StandardCharsets.UTF_8));
    Struct expectedStruct = (Struct) resultSet.getObject(8);
    assertThat(expectedStruct.getAttributes()).isEqualTo(asList("Eric", 10L).toArray());
    assertArrayEquals(
        new String[] {"one", "two", "three"}, (String[]) resultSet.getArray(9).getArray());

    Timestamp expectedTimestamp = Timestamp.from(Instant.parse("2020-04-27T18:07:25.356456Z"));
    assertEquals(expectedTimestamp, resultSet.getObject(10));
    assertEquals(Date.valueOf("2019-1-12"), resultSet.getObject(11));
    assertEquals(Time.valueOf("14:00:00"), resultSet.getObject(12));
    assertEquals(Timestamp.valueOf("2019-02-17 11:24:00"), resultSet.getObject(13));
    assertEquals("POINT(1 2)", resultSet.getString(14));
    assertEquals("{\"class\":{\"students\":[{\"name\":\"Jane\"}]}}", resultSet.getString(15));
    assertEquals("123-7 -19 0:24:12.000006", resultSet.getString(16));
  }

  @Test
  @Tag("disable_universe_domain")
  public void testRepeatedStructFromSelectQuery() throws SQLException {
    String DATASET = "JDBC_INTEGRATION_DATASET";
    String TABLE_NAME = "JDBC_REPEATED_STRUCT_INTEGRATION_TEST";
    String selectQuery = "select * from " + DATASET + "." + TABLE_NAME;

    ResultSet resultSet = bigQueryStatement.executeQuery(selectQuery);
    assertNotNull(resultSet);
    resultSet.next();

    Struct[] repeatedStruct = (Struct[]) resultSet.getArray(1).getArray();
    assertEquals(3, Arrays.stream(repeatedStruct).count());

    Object[] alice = repeatedStruct[0].getAttributes();
    Object[] bob = repeatedStruct[1].getAttributes();
    Object[] charlie = repeatedStruct[2].getAttributes();
    assertEquals("Alice", alice[0]);
    assertEquals("30", alice[1]);
    assertEquals("Bob", bob[0]);
    assertEquals("25", bob[1]);
    assertEquals("Charlie", charlie[0]);
    assertEquals("35", charlie[1]);
  }

  @Test
  @Tag("disable_universe_domain")
  public void testValidAllDataTypesSerializationFromSelectQueryArrowDataset() throws SQLException {
    String DATASET = "JDBC_INTEGRATION_DATASET";
    String TABLE_NAME = "JDBC_INTEGRATION_ARROW_TEST_TABLE";
    String selectQuery = "select * from " + DATASET + "." + TABLE_NAME + " LIMIT 5000;";
    String connection_uri =
        ITNightlyBigQueryTest.connection_uri
            + "EnableHighThroughputAPI=1;"
            + "HighThroughputActivationRatio=2;"
            + "HighThroughputMinTableSize=1000;";

    // Read data via JDBC
    Connection connection = DriverManager.getConnection(connection_uri);
    Statement statement = connection.createStatement();
    ResultSet resultSet = statement.executeQuery(selectQuery);
    assertNotNull(resultSet);

    ResultSetMetaData resultSetMetaData = resultSet.getMetaData();
    resultSet.next();
    assertEquals(15, resultSetMetaData.getColumnCount());
    assertTrue(resultSet.getBoolean(1));
    assertEquals(33, resultSet.getInt(2));
    assertEquals(50.05f, resultSet.getFloat(3), 0.0);
    assertEquals(123.456, resultSet.getDouble(4), 0.0);
    assertEquals(123.456789, resultSet.getDouble(5), 0.0);
    assertEquals("testString", resultSet.getString(6));
    assertEquals("Test String", new String(resultSet.getBytes(7), StandardCharsets.UTF_8));
    Struct expectedStruct = (Struct) resultSet.getObject(8);
    assertThat(expectedStruct.getAttributes()).isEqualTo(asList("Eric", 10L).toArray());
    assertEquals("{\"name\":\"Eric\",\"age\":10}", expectedStruct.toString());
    assertArrayEquals(
        new String[] {"one", "two", "three"}, (String[]) resultSet.getArray(9).getArray());
    Timestamp expectedTimestamp = Timestamp.from(Instant.parse("2020-04-27T18:07:25.356Z"));
    assertEquals(expectedTimestamp, resultSet.getObject(10));
    assertEquals(expectedTimestamp, resultSet.getTimestamp(10));
    assertEquals(Date.valueOf("2019-1-12"), resultSet.getObject(11));
    assertEquals(Date.valueOf("2019-1-12"), resultSet.getDate(11));
    assertEquals(Time.valueOf("14:00:00"), resultSet.getObject(12));
    assertEquals(Time.valueOf("14:00:00"), resultSet.getTime(12));
    assertEquals(Timestamp.valueOf("2022-01-22 22:22:12.142265"), resultSet.getObject(13));
    assertEquals("POINT(1 2)", resultSet.getString(14));
    assertEquals("{\"class\":{\"students\":[{\"name\":\"Jane\"}]}}", resultSet.getString(15));
    connection.close();
  }

  /////////////// MARKER
  ///

  @Test
  public void testBulkInsertOperation() throws SQLException {
    String TABLE_NAME = "JDBC_BULK_INSERT_TABLE_" + randomNumber;
    String createQuery =
        String.format(
            "CREATE OR REPLACE TABLE %s.%s (`StringField` STRING,\n"
                + "    `IntegerField` INTEGER,"
                + "    `FloatField` FLOAT64,"
                + "    `NumericField` NUMERIC,"
                + "    `BigNumericField` BIGNUMERIC,"
                + "    `BooleanField` BOOLEAN"
                + "    );",
            DATASET, TABLE_NAME);
    String insertQuery =
        String.format("INSERT INTO %s.%s  VALUES(?, ?, ?,?, ?, ?);", DATASET, TABLE_NAME);
    String dropQuery = String.format("DROP TABLE %s.%s", DATASET, TABLE_NAME);
    String selectQuery = String.format("SELECT * FROM %s.%s", DATASET, TABLE_NAME);

    String connection_uri =
        ITNightlyBigQueryTest.connection_uri
            + "EnableWriteAPI=1;"
            + "SWA_ActivationRowCount=5;"
            + "SWA_AppendRowCount=500";

    try (Connection connection = DriverManager.getConnection(connection_uri)) {
      bigQueryStatement.execute(createQuery);
      PreparedStatement statement = connection.prepareStatement(insertQuery);
      for (int i = 0; i < 20; ++i) {
        statement.setString(1, i + "StringField");
        statement.setInt(2, i);
        statement.setFloat(3, (float) (i + .6));
        statement.setInt(4, random.nextInt());
        statement.setInt(5, random.nextInt());
        statement.setBoolean(6, true);

        statement.addBatch();
      }
      int[] result = statement.executeBatch();

      ResultSet resultSet = bigQueryStatement.executeQuery(selectQuery);
      assertEquals(result.length, resultSetRowCount(resultSet));

      bigQueryStatement.execute(dropQuery);

    } catch (SQLException e) {
      throw new BigQueryJdbcException(e);
    }
  }

  @Test
  public void testBulkInsert_consecutiveBatchesReuseWriteClient() throws SQLException {
    String qualifiedTable =
        String.format("%s.JDBC_BULK_INSERT_CONSECUTIVE_TABLE_%d", DATASET, randomNumber);
    String createQuery =
        String.format("CREATE OR REPLACE TABLE %s (c_id STRING, c_val INT64);", qualifiedTable);
    String insertQuery =
        String.format("INSERT INTO %s (c_id, c_val) VALUES (?, ?);", qualifiedTable);
    String url =
        ITNightlyBigQueryTest.connection_uri
            + "EnableWriteAPI=1;SWA_ActivationRowCount=3;SWA_AppendRowCount=500;";

    bigQueryStatement.execute(createQuery);
    try (SwaLogCapture swaLogs = new SwaLogCapture();
        Connection connection = DriverManager.getConnection(url);
        PreparedStatement statement = connection.prepareStatement(insertQuery);
        Statement verifyStmt = connection.createStatement()) {
      for (int batch = 0; batch < 2; batch++) {
        for (int i = 0; i < 3; i++) {
          int rowId = batch * 3 + i;
          statement.setString(1, "row" + rowId);
          statement.setInt(2, (rowId + 1) * 10);
          statement.addBatch();
        }
        assertArrayEquals(new int[] {1, 1, 1}, statement.executeBatch());
        assertEquals(batch + 1, swaLogs.count());
      }

      try (ResultSet rs =
          verifyStmt.executeQuery(
              String.format("SELECT c_id, c_val FROM %s ORDER BY c_val", qualifiedTable))) {
        int expectedRow = 0;
        while (rs.next()) {
          assertEquals("row" + expectedRow, rs.getString(1));
          assertEquals((expectedRow + 1) * 10L, rs.getLong(2));
          assertFalse(rs.wasNull());
          expectedRow++;
        }
        assertEquals(6, expectedRow);
      }
    } finally {
      bigQueryStatement.execute(String.format("DROP TABLE IF EXISTS %s", qualifiedTable));
    }
  }

  @Test
  public void testBulkInsert_phase1JsonAndFloatParity() throws SQLException {
    String qualifiedTable =
        String.format("%s.JDBC_BULK_INSERT_PHASE1_PARITY_%d", DATASET, randomNumber);
    String createQuery =
        String.format(
            "CREATE OR REPLACE TABLE %s (c_id INT64, c_float FLOAT64, c_num NUMERIC, c_json JSON);",
            qualifiedTable);
    String insertQuery =
        String.format(
            "INSERT INTO %s (c_id, c_float, c_num, c_json) VALUES (?, ?, ?, ?);", qualifiedTable);
    String url =
        ITNightlyBigQueryTest.connection_uri
            + "EnableWriteAPI=1;SWA_ActivationRowCount=3;SWA_AppendRowCount=500;";
    float[] floats = {0.1f, 3.14f, Float.MIN_VALUE};
    BigDecimal[] nums = {
      new BigDecimal("1.2300000000"), new BigDecimal("0E+50"), new BigDecimal("0.0000000010")
    };
    BigDecimal[] expectedNums = {
      new BigDecimal("1.23"), BigDecimal.ZERO, new BigDecimal("0.000000001")
    };

    bigQueryStatement.execute(createQuery);
    try (SwaLogCapture swaLogs = new SwaLogCapture();
        Connection connection = DriverManager.getConnection(url);
        PreparedStatement statement = connection.prepareStatement(insertQuery);
        Statement verifyStmt = connection.createStatement()) {
      for (int i = 0; i < 3; i++) {
        statement.setInt(1, i);
        statement.setFloat(2, floats[i]);
        statement.setBigDecimal(3, nums[i]);
        statement.setString(4, "{\"k\":" + i + "}");
        statement.addBatch();
      }
      assertArrayEquals(new int[] {1, 1, 1}, statement.executeBatch());
      assertEquals(1, swaLogs.count());

      try (ResultSet rs =
          verifyStmt.executeQuery(
              String.format(
                  "SELECT c_id, c_float, c_num, c_json FROM %s ORDER BY c_id", qualifiedTable))) {
        for (int i = 0; i < 3; i++) {
          assertTrue(rs.next());
          assertEquals(
              Double.doubleToLongBits((double) floats[i]),
              Double.doubleToLongBits(rs.getDouble("c_float")));
          assertEquals(0, expectedNums[i].compareTo(rs.getBigDecimal("c_num")));
          assertEquals("{\"k\":" + i + "}", rs.getString("c_json"));
        }
        assertFalse(rs.next());
      }
    } finally {
      bigQueryStatement.execute(String.format("DROP TABLE IF EXISTS %s", qualifiedTable));
    }
  }

  @Test
  public void testBulkInsert_reorderedPartialAndSessionGating() throws SQLException {
    String table = String.format("%s.JDBC_BULK_INSERT_GATING_%d", DATASET, randomNumber);
    String swaUrl =
        ITNightlyBigQueryTest.connection_uri
            + "EnableWriteAPI=1;SWA_ActivationRowCount=3;SWA_AppendRowCount=500;";
    bigQueryStatement.execute(
        String.format("CREATE OR REPLACE TABLE %s (c_a INT64, c_b STRING DEFAULT 'def');", table));
    try {
      try (Connection conn = DriverManager.getConnection(swaUrl);
          Statement verifyStmt = conn.createStatement()) {
        // Explicit reordered columns covering full schema -> SWA.
        try (SwaLogCapture swaLogs = new SwaLogCapture();
            PreparedStatement ps =
                conn.prepareStatement(
                    String.format("INSERT INTO %s (c_b, c_a) VALUES (?, ?)", table))) {
          for (int i = 0; i < 3; i++) {
            ps.setString(1, "v" + i);
            ps.setInt(2, i);
            ps.addBatch();
          }
          assertArrayEquals(new int[] {1, 1, 1}, ps.executeBatch());
          assertEquals(1, swaLogs.count());
        }
        // Partial column list -> SQL DML so DDL DEFAULT 'def' applies.
        try (SwaLogCapture swaLogs = new SwaLogCapture();
            PreparedStatement ps =
                conn.prepareStatement(String.format("INSERT INTO %s (c_a) VALUES (?)", table))) {
          for (int i = 10; i < 13; i++) {
            ps.setInt(1, i);
            ps.addBatch();
          }
          assertArrayEquals(new int[] {1, 1, 1}, ps.executeBatch());
          assertEquals(0, swaLogs.count());
        }
        try (ResultSet rs =
            verifyStmt.executeQuery(String.format("SELECT c_a, c_b FROM %s ORDER BY c_a", table))) {
          for (int i = 0; i < 3; i++) {
            assertTrue(rs.next());
            assertEquals(i, rs.getInt("c_a"));
            assertEquals("v" + i, rs.getString("c_b"));
          }
          for (int i = 10; i < 13; i++) {
            assertTrue(rs.next());
            assertEquals(i, rs.getInt("c_a"));
            assertEquals("def", rs.getString("c_b"));
          }
          assertFalse(rs.next());
        }
      }

      // EnableSession=true rollback, _SESSION temp table, and attached session_id -> SQL DML.
      String sessionUrl = swaUrl + "EnableSession=1;";
      try (Connection conn = DriverManager.getConnection(sessionUrl);
          Statement stmt = conn.createStatement()) {
        conn.setAutoCommit(false);
        try (SwaLogCapture swaLogs = new SwaLogCapture();
            PreparedStatement ps =
                conn.prepareStatement(
                    String.format("INSERT INTO %s (c_a, c_b) VALUES (?, ?)", table))) {
          for (int i = 20; i < 23; i++) {
            ps.setInt(1, i);
            ps.setString(2, "rolled-back");
            ps.addBatch();
          }
          ps.executeBatch();
          assertEquals(0, swaLogs.count());
        }
        conn.rollback();
        conn.setAutoCommit(true);

        stmt.execute("CREATE TEMP TABLE _SESSION.tmp_swa_gate (x INT64)");
        try (SwaLogCapture swaLogs = new SwaLogCapture();
            PreparedStatement ps =
                conn.prepareStatement("INSERT INTO _SESSION.tmp_swa_gate VALUES (?)")) {
          for (int i = 0; i < 3; i++) {
            ps.setInt(1, i);
            ps.addBatch();
          }
          ps.executeBatch();
          assertEquals(0, swaLogs.count());
        }

        String sessionId;
        try (ResultSet rs = stmt.executeQuery("SELECT @@session_id")) {
          assertTrue(rs.next());
          sessionId = rs.getString(1);
          assertNotNull(sessionId);
        }
        String attachedUrl =
            swaUrl + "EnableSession=0;QueryProperties=session_id=" + sessionId + ";";
        try (Connection attached = DriverManager.getConnection(attachedUrl);
            Statement attachedStmt = attached.createStatement()) {
          attachedStmt.execute("BEGIN TRANSACTION");
          try (SwaLogCapture swaLogs = new SwaLogCapture();
              PreparedStatement ps =
                  attached.prepareStatement(
                      String.format("INSERT INTO %s (c_a, c_b) VALUES (?, ?)", table))) {
            for (int i = 30; i < 33; i++) {
              ps.setInt(1, i);
              ps.setString(2, "attached-rb");
              ps.addBatch();
            }
            ps.executeBatch();
            assertEquals(0, swaLogs.count());
          }
          attachedStmt.execute("ROLLBACK TRANSACTION");
        }
      }

      try (ResultSet rs =
          bigQueryStatement.executeQuery(
              String.format("SELECT COUNT(*) FROM %s WHERE c_a >= 20", table))) {
        assertTrue(rs.next());
        assertEquals(0L, rs.getLong(1));
      }
    } finally {
      bigQueryStatement.execute(String.format("DROP TABLE IF EXISTS %s", table));
    }
  }

  @Test
  public void testBulkInsert_consecutiveSwaClearBatchAndPartialSqlFallback() throws SQLException {
    String table = DATASET + ".JDBC_BULK_INSERT_LIFECYCLE_" + randomNumber;
    String swaUrl =
        ITNightlyBigQueryTest.connection_uri
            + "EnableWriteAPI=1;SWA_ActivationRowCount=2;SWA_AppendRowCount=2;";
    bigQueryStatement.execute(
        String.format("CREATE OR REPLACE TABLE %s (id INT64 NOT NULL, val INT64);", table));
    try (Connection conn = DriverManager.getConnection(swaUrl);
        Statement verifyStmt = conn.createStatement()) {
      String insertSql = String.format("INSERT INTO %s (id, val) VALUES (?, ?)", table);
      // Two consecutive SWA executeBatch() calls on one connection + clearBatch() discard.
      try (SwaLogCapture swaLogs = new SwaLogCapture();
          PreparedStatement ps = conn.prepareStatement(insertSql)) {
        ps.setInt(1, 999);
        ps.setInt(2, 999);
        ps.addBatch();
        ps.clearBatch();
        assertArrayEquals(new int[0], ps.executeBatch());

        for (int i = 1; i <= 3; i++) {
          ps.setInt(1, i);
          ps.setInt(2, i * 10);
          ps.addBatch();
        }
        assertArrayEquals(new int[] {1, 1, 1}, ps.executeBatch());

        for (int i = 4; i <= 5; i++) {
          ps.setInt(1, i);
          ps.setInt(2, i * 10);
          ps.addBatch();
        }
        assertArrayEquals(new int[] {1, 1}, ps.executeBatch());
        assertEquals(2, swaLogs.count());
      }

      // Incompatible batch (NULL for REQUIRED id) falls back to SQL DML and fails without blocking
      // a subsequent valid SWA batch on the same statement.
      try (SwaLogCapture swaLogs = new SwaLogCapture();
          PreparedStatement ps = conn.prepareStatement(insertSql)) {
        ps.setInt(1, 6);
        ps.setInt(2, 60);
        ps.addBatch();
        ps.setNull(1, Types.BIGINT);
        ps.setInt(2, 70);
        ps.addBatch();
        assertThrows(SQLException.class, ps::executeBatch);
        assertEquals(0, swaLogs.count());

        ps.setInt(1, 8);
        ps.setInt(2, 80);
        ps.addBatch();
        ps.setInt(1, 9);
        ps.setInt(2, 90);
        ps.addBatch();
        assertArrayEquals(new int[] {1, 1}, ps.executeBatch());
        assertEquals(1, swaLogs.count());
      }

      // 3-row SQL-fallback batch failing on row 2 persists row 1 (autoCommit=true).
      try (SwaLogCapture swaLogs = new SwaLogCapture();
          PreparedStatement ps =
              conn.prepareStatement(
                  String.format(
                      "INSERT INTO %s (id, val) VALUES (?, CAST(10 / ? AS INT64))", table))) {
        int[][] rows = {{100, 1}, {101, 0}, {102, 1}};
        for (int[] row : rows) {
          ps.setInt(1, row[0]);
          ps.setInt(2, row[1]);
          ps.addBatch();
        }
        assertThrows(SQLException.class, ps::executeBatch);
        assertEquals(0, swaLogs.count());
      }

      try (ResultSet rs =
          verifyStmt.executeQuery(String.format("SELECT id FROM %s ORDER BY id", table))) {
        List<Integer> ids = new ArrayList<>();
        while (rs.next()) {
          ids.add(rs.getInt(1));
        }
        assertEquals(Arrays.asList(1, 2, 3, 4, 5, 6, 8, 9, 100), ids);
      }
    } finally {
      bigQueryStatement.execute(String.format("DROP TABLE IF EXISTS %s", table));
    }
  }

  @Test
  public void testBulkInsert_protoEncoderParityAndTimestampPicos() throws SQLException {
    String table = DATASET + ".JDBC_BULK_INSERT_PROTO_" + randomNumber;
    String picosTable = DATASET + ".JDBC_BULK_INSERT_PICOS_" + randomNumber;
    String swaUrl =
        ITNightlyBigQueryTest.connection_uri
            + "EnableWriteAPI=1;SWA_ActivationRowCount=1;SWA_AppendRowCount=10;";
    bigQueryStatement.execute(
        String.format(
            "CREATE OR REPLACE TABLE %s ("
                + "id INT64, `c-str-é` STRING, c_bytes BYTES, b BOOL, f FLOAT64, "
                + "n NUMERIC(12, 3), bn BIGNUMERIC, d DATE, t TIME, dt DATETIME, "
                + "ts TIMESTAMP, j JSON, g GEOGRAPHY, iv INTERVAL);",
            table));
    bigQueryStatement.execute(
        String.format("CREATE OR REPLACE TABLE %s (id INT64, ts12 TIMESTAMP(12));", picosTable));
    try {
      try (Connection conn = DriverManager.getConnection(swaUrl);
          Statement verifyStmt = conn.createStatement()) {
        String sql =
            String.format(
                "INSERT INTO %s (id, `c-str-é`, c_bytes, b, f, n, bn, d, t, dt, ts, j, g, iv) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
                table);
        // Strictly separated SWA-positive batch covering all supported scalar types.
        try (SwaLogCapture swaLogs = new SwaLogCapture();
            PreparedStatement ps = conn.prepareStatement(sql)) {
          ps.setInt(1, 1);
          ps.setString(2, "café");
          ps.setBytes(3, new byte[] {1, 2, 3});
          ps.setBoolean(4, true);
          ps.setFloat(5, 0.25f);
          ps.setBigDecimal(6, new BigDecimal("12345.678000"));
          ps.setBigDecimal(7, new BigDecimal("98765.4321"));
          ps.setObject(8, LocalDate.of(2024, 2, 29));
          ps.setObject(9, LocalTime.of(12, 34, 56, 123_456_789));
          ps.setObject(10, LocalDateTime.of(2024, 2, 29, 12, 34, 56, 654_321_999));
          ps.setTimestamp(11, Timestamp.from(Instant.parse("1969-12-31T23:59:59.500000Z")));
          ps.setString(12, "{\"k\":1}");
          ps.setString(13, "POINT(1 2)");
          ps.setString(14, "1-2 3 4:5:6");
          ps.addBatch();

          // Second row with NULLs across nullable columns.
          ps.setInt(1, 2);
          for (int col = 2; col <= 14; col++) {
            ps.setObject(col, null);
          }
          ps.addBatch();

          assertArrayEquals(new int[] {1, 1}, ps.executeBatch());
          assertEquals(1, swaLogs.count());
        }

        // Strictly separated fallback-negative batch (Double.NaN -> SQL DML).
        try (SwaLogCapture swaLogs = new SwaLogCapture();
            PreparedStatement ps = conn.prepareStatement(sql)) {
          ps.setInt(1, 3);
          for (int col = 2; col <= 14; col++) {
            ps.setObject(col, null);
          }
          ps.setDouble(5, Double.NaN);
          ps.addBatch();
          assertArrayEquals(new int[] {1}, ps.executeBatch());
          assertEquals(0, swaLogs.count());
        }

        try (ResultSet rs =
            verifyStmt.executeQuery(
                String.format(
                    "SELECT id, `c-str-é`, c_bytes, b, f, n, bn, d, t, dt, ts, "
                        + "CASE WHEN j IS NULL THEN NULL ELSE TO_JSON_STRING(j) END, "
                        + "ST_ASTEXT(g), CAST(iv AS STRING) "
                        + "FROM %s ORDER BY id",
                    table))) {
          assertTrue(rs.next());
          assertEquals(1, rs.getInt(1));
          assertEquals("café", rs.getString(2));
          assertArrayEquals(new byte[] {1, 2, 3}, rs.getBytes(3));
          assertTrue(rs.getBoolean(4));
          assertEquals(0.25d, rs.getDouble(5));
          assertEquals(0, new BigDecimal("12345.678").compareTo(rs.getBigDecimal(6)));
          assertEquals(0, new BigDecimal("98765.4321").compareTo(rs.getBigDecimal(7)));
          assertEquals(Date.valueOf("2024-02-29"), rs.getDate(8));
          assertEquals("12:34:56.123456", rs.getString(9));
          assertEquals("2024-02-29 12:34:56.654321", rs.getString(10).replace('T', ' '));
          assertEquals(
              Instant.parse("1969-12-31T23:59:59.500000Z"), rs.getTimestamp(11).toInstant());
          assertEquals("{\"k\":1}", rs.getString(12));
          assertEquals("POINT(1 2)", rs.getString(13));
          assertEquals("1-2 3 4:5:6", rs.getString(14));

          assertTrue(rs.next());
          assertEquals(2, rs.getInt(1));
          for (int col = 2; col <= 14; col++) {
            assertNull(rs.getObject(col));
          }

          assertTrue(rs.next());
          assertEquals(3, rs.getInt(1));
          assertTrue(Double.isNaN(rs.getDouble(5)));
          assertFalse(rs.next());
        }
      }

      // Live SWA-only TIMESTAMP(12) round-trip with EnableTimestampPicos=1 readback.
      try (Connection picosConn = DriverManager.getConnection(swaUrl + "EnableTimestampPicos=1;");
          SwaLogCapture swaLogs = new SwaLogCapture();
          PreparedStatement ps =
              picosConn.prepareStatement(
                  String.format("INSERT INTO %s (id, ts12) VALUES (?, ?)", picosTable));
          Statement verifyStmt = picosConn.createStatement()) {
        ps.setInt(1, 1);
        ps.setTimestamp(2, Timestamp.from(Instant.parse("2024-06-15T12:34:56.123456789Z")));
        ps.addBatch();
        assertArrayEquals(new int[] {1}, ps.executeBatch());
        assertEquals(1, swaLogs.count());
        try (ResultSet rs =
            verifyStmt.executeQuery(String.format("SELECT ts12 FROM %s ORDER BY id", picosTable))) {
          assertTrue(rs.next());
          assertEquals(
              Instant.parse("2024-06-15T12:34:56.123456Z"), rs.getTimestamp(1).toInstant());
          assertFalse(rs.next());
        }
      }
    } finally {
      bigQueryStatement.execute(String.format("DROP TABLE IF EXISTS %s", table));
      bigQueryStatement.execute(String.format("DROP TABLE IF EXISTS %s", picosTable));
    }
  }

  // Verifies batch inserts via BigQuery Storage Write API succeed when parameters are bound to
  // null.
  @Test
  public void testBulkInsertOperationWithSetObjectNull() throws SQLException {
    String TABLE_NAME = "JDBC_BULK_INSERT_NULL_TABLE_" + randomNumber;
    String createQuery =
        String.format(
            "CREATE OR REPLACE TABLE %s.%s (`StringField` STRING,\n"
                + "    `IntegerField` INTEGER,"
                + "    `FloatField` FLOAT64,"
                + "    `NumericField` NUMERIC,"
                + "    `BigNumericField` BIGNUMERIC,"
                + "    `BooleanField` BOOLEAN"
                + "    );",
            DATASET, TABLE_NAME);
    String insertQuery =
        String.format("INSERT INTO %s.%s VALUES(?, ?, ?, ?, ?, ?);", DATASET, TABLE_NAME);
    String dropQuery = String.format("DROP TABLE %s.%s", DATASET, TABLE_NAME);
    String selectQuery = String.format("SELECT * FROM %s.%s", DATASET, TABLE_NAME);

    String connection_uri =
        ITNightlyBigQueryTest.connection_uri
            + "EnableWriteAPI=1;"
            + "SWA_ActivationRowCount=5;"
            + "SWA_AppendRowCount=500";

    try (Connection connection = DriverManager.getConnection(connection_uri)) {
      bigQueryStatement.execute(createQuery);
      PreparedStatement statement = connection.prepareStatement(insertQuery);
      for (int i = 0; i < 20; ++i) {
        statement.setObject(1, null);
        statement.setInt(2, i);
        statement.setFloat(3, (float) (i + .6));
        statement.setInt(4, random.nextInt());
        statement.setInt(5, random.nextInt());
        statement.setBoolean(6, true);

        statement.addBatch();
      }
      int[] result = statement.executeBatch();

      ResultSet resultSet = bigQueryStatement.executeQuery(selectQuery);
      assertEquals(result.length, resultSetRowCount(resultSet));

      bigQueryStatement.execute(dropQuery);

    } catch (SQLException e) {
      throw new BigQueryJdbcException(e);
    }
  }

  @Test
  public void testBulkInsertOperationStandard() throws SQLException {
    String TABLE_NAME = "JDBC_BULK_INSERT_STANDARD_TABLE_" + randomNumber;
    String createQuery =
        String.format(
            "CREATE OR REPLACE TABLE %s.%s (`StringField` STRING,\n"
                + "    `IntegerField` INTEGER,"
                + "    `FloatField` FLOAT64,"
                + "    `NumericField` NUMERIC,"
                + "    `BigNumericField` BIGNUMERIC,"
                + "    `BooleanField` BOOLEAN"
                + "    );",
            DATASET, TABLE_NAME);
    String insertQuery =
        String.format("INSERT INTO %s.%s  VALUES(?, ?, ?,?, ?, ?);", DATASET, TABLE_NAME);
    String dropQuery = String.format("DROP TABLE %s.%s", DATASET, TABLE_NAME);
    String selectQuery = String.format("SELECT * FROM %s.%s", DATASET, TABLE_NAME);

    String connection_uri =
        ITNightlyBigQueryTest.connection_uri
            + "EnableWriteAPI=0;"
            + "SWA_ActivationRowCount=50;"
            + "SWA_AppendRowCount=500";

    try (Connection connection = DriverManager.getConnection(connection_uri)) {
      bigQueryStatement.execute(createQuery);
      PreparedStatement statement = connection.prepareStatement(insertQuery);
      for (int i = 0; i < 20; ++i) {
        statement.setString(1, i + "StringField");
        statement.setInt(2, i);
        statement.setFloat(3, (float) (i + .6));
        statement.setInt(4, random.nextInt());
        statement.setInt(5, random.nextInt());
        statement.setBoolean(6, true);

        statement.addBatch();
      }
      int[] result = statement.executeBatch();

      ResultSet resultSet = bigQueryStatement.executeQuery(selectQuery);
      assertEquals(result.length, resultSetRowCount(resultSet));

      bigQueryStatement.execute(dropQuery);

    } catch (SQLException e) {
      throw new BigQueryJdbcException(e);
    }
  }

  @Test
  public void testExecuteQueryWithSetMaxRows() throws SQLException {
    String TEST_MAX_ROWS_TABLE = "JDBC_TEST_MAX_ROWS_TABLE" + random.nextInt(99);
    int id1 = random.nextInt(99);
    int id2 = random.nextInt(99);
    String createMaxRowsTable =
        String.format(
            "CREATE OR REPLACE TABLE %s.%s (`id` INTEGER, `name` STRING);",
            DATASET, TEST_MAX_ROWS_TABLE);
    String insertQuery1 =
        String.format(
            "INSERT INTO %s.%s (id, name) VALUES (%s, 'max-rows-test-1');",
            DATASET, TEST_MAX_ROWS_TABLE, id1);
    String insertQuery2 =
        String.format(
            "INSERT INTO %s.%s (id, name) VALUES (%s, 'max-rows-test-2');",
            DATASET, TEST_MAX_ROWS_TABLE, id2);
    String selectQuery = String.format("SELECT id, name FROM %s.%s;", DATASET, TEST_MAX_ROWS_TABLE);

    boolean executeResult = bigQueryStatement.execute(createMaxRowsTable);
    assertFalse(executeResult);
    int rowsInserted = bigQueryStatement.executeUpdate(insertQuery1);
    assertEquals(1, rowsInserted);
    rowsInserted = bigQueryStatement.executeUpdate(insertQuery2);
    assertEquals(1, rowsInserted);

    bigQueryStatement.setMaxRows(1);
    ResultSet resultSet = bigQueryStatement.executeQuery(selectQuery);
    assertNotNull(resultSet);
    assertEquals(1, resultSetRowCount(resultSet));

    bigQueryStatement.execute(
        String.format("DROP TABLE IF EXISTS %S.%s", DATASET, TEST_MAX_ROWS_TABLE));
  }

  @Test
  public void testExecuteQueryWithoutSetMaxRows() throws SQLException {
    String TEST_MAX_ROWS_TABLE = "JDBC_TEST_MAX_ROWS_TABLE" + random.nextInt(99);
    int id1 = random.nextInt(99);
    int id2 = random.nextInt(99);
    String createMaxRowsTable =
        String.format(
            "CREATE OR REPLACE TABLE %s.%s (`id` INTEGER, `name` STRING);",
            DATASET, TEST_MAX_ROWS_TABLE);
    String insertQuery1 =
        String.format(
            "INSERT INTO %s.%s (id, name) VALUES (%s, 'max-rows-test-1');",
            DATASET, TEST_MAX_ROWS_TABLE, id1);
    String insertQuery2 =
        String.format(
            "INSERT INTO %s.%s (id, name) VALUES (%s, 'max-rows-test-2');",
            DATASET, TEST_MAX_ROWS_TABLE, id2);
    String selectQuery = String.format("SELECT id, name FROM %s.%s;", DATASET, TEST_MAX_ROWS_TABLE);

    boolean executeResult = bigQueryStatement.execute(createMaxRowsTable);
    assertFalse(executeResult);
    int rowsInserted = bigQueryStatement.executeUpdate(insertQuery1);
    assertEquals(1, rowsInserted);
    rowsInserted = bigQueryStatement.executeUpdate(insertQuery2);
    assertEquals(1, rowsInserted);

    ResultSet resultSet = bigQueryStatement.executeQuery(selectQuery);
    assertNotNull(resultSet);
    assertEquals(2, resultSetRowCount(resultSet));

    bigQueryStatement.execute(
        String.format("DROP TABLE IF EXISTS %S.%s", DATASET, TEST_MAX_ROWS_TABLE));
  }

  @Test
  public void testQueryPropertySessionIdIsUsedWithTransaction()
      throws SQLException, InterruptedException {
    // setup
    String sessionId = getSessionId();
    String TRANSACTION_TABLE = "JDBC_TRANSACTION_TABLE" + random.nextInt(99);
    String createTransactionTable =
        String.format(
            "CREATE OR REPLACE TABLE %s.%s (`id` INTEGER, `name` STRING, `age` INTEGER);",
            DATASET, TRANSACTION_TABLE);
    String beginTransaction = "BEGIN TRANSACTION; ";
    String insertQuery =
        String.format(
            "INSERT INTO %s.%s (id, name, age) VALUES (12, 'Farhan', %s);",
            DATASET, TRANSACTION_TABLE, randomNumber);
    String updateQuery =
        String.format(
            "UPDATE %s.%s SET age = 14 WHERE age = %s;", DATASET, TRANSACTION_TABLE, randomNumber);
    String selectQuery =
        String.format("SELECT id, name, age FROM %s.%s WHERE id = 12;", DATASET, TRANSACTION_TABLE);
    String commitTransaction = "COMMIT TRANSACTION;";

    String transactionQuery =
        beginTransaction
            + insertQuery
            + insertQuery
            + updateQuery
            + selectQuery
            + commitTransaction;

    bigQueryStatement.execute(createTransactionTable);

    // Run the transaction
    String connection_uri =
        ITNightlyBigQueryTest.connection_uri + "QueryProperties=session_id=" + sessionId + ";";
    Driver driver = BigQueryDriver.getRegisteredDriver();
    Connection connection = driver.connect(connection_uri, new Properties());
    Statement statement = connection.createStatement();
    statement.execute(transactionQuery);

    // Test each query's result with getMoreResults
    int resultsCount = 0;
    boolean hasMoreResult = statement.getMoreResults();
    while (hasMoreResult || statement.getUpdateCount() != -1) {
      if (statement.getUpdateCount() == -1) {
        ResultSet result = statement.getResultSet();
        assertTrue(result.next());
        assertEquals(-1, statement.getUpdateCount());
      } else {
        assertTrue(statement.getUpdateCount() > -1);
      }
      hasMoreResult = statement.getMoreResults();
      resultsCount++;
    }
    assertEquals(5, resultsCount);

    // Check the transaction was actually committed.
    ResultSet resultSet = bigQueryStatement.executeQuery(selectQuery);
    int rowCount = 0;
    while (resultSet.next()) {
      rowCount++;
      assertEquals(14, resultSet.getInt(3));
    }
    assertEquals(2, rowCount);

    bigQueryStatement.execute(
        String.format("DROP TABLE IF EXISTS %S.%s", DATASET, TRANSACTION_TABLE));
    connection.close();
  }

  @Test
  public void testRollbackOnConnectionClosed() throws SQLException {
    String TRANSACTION_TABLE = "JDBC_TRANSACTION_TABLE" + random.nextInt(99);
    String createTransactionTable =
        String.format(
            "CREATE OR REPLACE TABLE %s.%s (`id` INTEGER, `name` STRING, `age` INTEGER);",
            DATASET, TRANSACTION_TABLE);
    String insertQuery =
        String.format(
            "INSERT INTO %s.%s (id, name, age) VALUES (15, 'Farhan', %s);",
            DATASET, TRANSACTION_TABLE, randomNumber);
    String updateQuery =
        String.format(
            "UPDATE %s.%s SET age = 12 WHERE age = %s;", DATASET, TRANSACTION_TABLE, randomNumber);
    String selectQuery =
        String.format("SELECT id, name, age FROM %s.%s WHERE id = 12;", DATASET, TRANSACTION_TABLE);

    bigQueryStatement.execute(createTransactionTable);
    BigQueryConnection connection =
        DriverManager.getConnection(session_enabled_connection_uri)
            .unwrap(BigQueryConnection.class);
    connection.setAutoCommit(false);
    Statement statement = connection.createStatement();
    assertTrue(connection.isTransactionStarted());

    boolean status = statement.execute(insertQuery);
    assertFalse(status);
    int rows = statement.executeUpdate(updateQuery);
    assertEquals(1, rows);
    status = statement.execute(selectQuery);
    assertTrue(status);
    connection.close();

    // Separate query to check if transaction rollback worked
    ResultSet resultSet = bigQueryStatement.executeQuery(selectQuery);
    assertFalse(resultSet.next());

    bigQueryStatement.execute(
        String.format("DROP TABLE IF EXISTS %S.%s", DATASET, TRANSACTION_TABLE));
  }

  @Test
  public void testSingleStatementTransaction() throws SQLException {
    String TRANSACTION_TABLE = "JDBC_TRANSACTION_TABLE" + random.nextInt(99);
    String createTransactionTable =
        String.format(
            "CREATE OR REPLACE TABLE %s.%s (`id` INTEGER, `name` STRING, `age` INTEGER);",
            DATASET, TRANSACTION_TABLE);
    String beginTransaction = "BEGIN TRANSACTION; ";
    String insertQuery =
        String.format(
            "INSERT INTO %s.%s (id, name, age) VALUES (12, 'Farhan', %s);",
            DATASET, TRANSACTION_TABLE, randomNumber);
    String updateQuery =
        String.format(
            "UPDATE %s.%s SET age = 14 WHERE age = %s;", DATASET, TRANSACTION_TABLE, randomNumber);
    String selectQuery =
        String.format("SELECT id, name, age FROM %s.%s WHERE id = 12;", DATASET, TRANSACTION_TABLE);
    String commitTransaction = "COMMIT TRANSACTION;";

    String transactionQuery =
        beginTransaction
            + insertQuery
            + insertQuery
            + updateQuery
            + selectQuery
            + commitTransaction;

    bigQueryStatement.execute(createTransactionTable);

    // Run the transaction
    Connection connection = DriverManager.getConnection(session_enabled_connection_uri);
    Statement statement = connection.createStatement();
    statement.execute(transactionQuery);

    // Test each query's result with getMoreResults
    int resultsCount = 0;
    boolean hasMoreResult = statement.getMoreResults();
    while (hasMoreResult || statement.getUpdateCount() != -1) {
      if (statement.getUpdateCount() == -1) {
        ResultSet result = statement.getResultSet();
        assertTrue(result.next());
        assertEquals(-1, statement.getUpdateCount());
      } else {
        assertTrue(statement.getUpdateCount() > -1);
      }
      hasMoreResult = statement.getMoreResults();
      resultsCount++;
    }
    assertEquals(5, resultsCount);

    // Check the transaction was actually committed.
    ResultSet resultSet = bigQueryStatement.executeQuery(selectQuery);
    int rowCount = 0;
    while (resultSet.next()) {
      rowCount++;
      assertEquals(14, resultSet.getInt(3));
    }
    assertEquals(2, rowCount);

    bigQueryStatement.execute(
        String.format("DROP TABLE IF EXISTS %S.%s", DATASET, TRANSACTION_TABLE));
    connection.close();
  }

  @Test
  public void testConnectionClosedRollsBackStartedTransactions() throws SQLException {
    String TRANSACTION_TABLE = "JDBC_TRANSACTION_TABLE" + random.nextInt(99);
    String createTransactionTable =
        String.format(
            "CREATE OR REPLACE TABLE %s.%s (`id` INTEGER, `name` STRING, `age` INTEGER);",
            DATASET, TRANSACTION_TABLE);
    String insertQuery =
        String.format(
            "INSERT INTO %s.%s (id, name, age) VALUES (12, 'Farhan', %s);",
            DATASET, TRANSACTION_TABLE, randomNumber);
    String updateQuery =
        String.format(
            "UPDATE %s.%s SET age = 14 WHERE age = %s;", DATASET, TRANSACTION_TABLE, randomNumber);
    String selectQuery =
        String.format("SELECT id, name, age FROM %s.%s WHERE id = 12;", DATASET, TRANSACTION_TABLE);

    bigQueryStatement.execute(createTransactionTable);

    BigQueryConnection connection =
        DriverManager.getConnection(session_enabled_connection_uri)
            .unwrap(BigQueryConnection.class);
    connection.setAutoCommit(false);
    Statement statement = connection.createStatement();
    assertTrue(connection.isTransactionStarted());

    boolean status = statement.execute(insertQuery);
    assertFalse(status);
    int rows = statement.executeUpdate(updateQuery);
    assertEquals(1, rows);
    status = statement.execute(selectQuery);
    assertTrue(status);
    connection.close();

    // Separate query to check if transaction rollback worked
    ResultSet resultSet = bigQueryStatement.executeQuery(selectQuery);
    assertFalse(resultSet.next());

    bigQueryStatement.execute(
        String.format("DROP TABLE IF EXISTS %S.%s", DATASET, TRANSACTION_TABLE));
  }

  @Test
  public void testStatelessQueryPathSmall() throws SQLException {
    Properties jobCreationMode = new Properties();
    jobCreationMode.setProperty("JobCreationMode", "2");
    Connection bigQueryConnectionUseStateless =
        DriverManager.getConnection(connection_uri, jobCreationMode);

    Statement statement = bigQueryConnectionUseStateless.createStatement();

    String query = "SELECT * FROM UNNEST(GENERATE_ARRAY(1, 850))";
    ResultSet jsonResultSet = statement.executeQuery(query);
    assertTrue(jsonResultSet.getClass().getName().contains("BigQueryJsonResultSet"));
    assertEquals(850, resultSetRowCount(jsonResultSet));

    String queryEmpty = "SELECT * FROM UNNEST(GENERATE_ARRAY(1, 0))";
    ResultSet jsonResultSetEmpty = statement.executeQuery(queryEmpty);
    assertTrue(jsonResultSetEmpty.getClass().getName().contains("BigQueryJsonResultSet"));
    assertEquals(0, resultSetRowCount(jsonResultSetEmpty));
    bigQueryConnectionUseStateless.close();
  }

  @Test
  public void testFastQueryPathMedium() throws SQLException {
    String query = "SELECT * FROM UNNEST(GENERATE_ARRAY(1, 9000))";
    ResultSet jsonResultSet = bigQueryStatement.executeQuery(query);
    assertTrue(jsonResultSet.getClass().getName().contains("BigQueryJsonResultSet"));
    assertEquals(9000, resultSetRowCount(jsonResultSet));
  }

  @Test
  public void testFastQueryPathLarge() throws SQLException {
    String query = "SELECT * FROM UNNEST(GENERATE_ARRAY(1, 18000))";
    ResultSet jsonResultSet = bigQueryStatement.executeQuery(query);
    assertTrue(jsonResultSet.getClass().getName().contains("BigQueryJsonResultSet"));
    assertEquals(18000, resultSetRowCount(jsonResultSet));
  }

  @Test
  @Tag("disable_universe_domain")
  // reads using ReadAPI and makes sure that they are in order, which implies threads worked
  // correctly
  public void testIterateOrderArrowMultiThread() throws SQLException {
    int expectedCnt = 200000;
    String longQuery =
        String.format(
            "SELECT * FROM bigquery-public-data.new_york_taxi_trips.tlc_yellow_trips_2017 order by"
                + " trip_distance asc LIMIT %s",
            expectedCnt);
    ResultSet rs = bigQueryStatement.executeQuery(longQuery);
    int cnt = 0;
    double oldTriDis = 0.0d;
    while (rs.next()) {
      double tripDis = rs.getDouble("trip_distance");
      ++cnt;
      assertTrue(oldTriDis <= tripDis);
      oldTriDis = tripDis;
    }
    assertEquals(expectedCnt, cnt); // all the records were retrieved
  }

  @Test
  @Tag("disable_universe_domain")
  public void testNonEnabledUseLegacySQLThrowsSyntaxError() throws SQLException {
    // setup
    String connection_uri = ITNightlyBigQueryTest.connection_uri;
    String selectLegacyQuery =
        "SELECT * FROM [bigquery-public-data.deepmind_alphafold.metadata] LIMIT 20000000;";
    Driver driver = BigQueryDriver.getRegisteredDriver();
    Connection connection = driver.connect(connection_uri, new Properties());
    Statement statement = connection.createStatement();

    // act & assertion
    assertThrows(
        BigQueryJdbcSqlSyntaxErrorException.class, () -> statement.execute(selectLegacyQuery));
    connection.close();
  }

  @Test
  public void testFastQueryPathEmpty() throws SQLException {
    String query = "SELECT * FROM UNNEST(GENERATE_ARRAY(1, 0))";
    ResultSet jsonResultSet = bigQueryStatement.executeQuery(query);
    assertTrue(jsonResultSet.getClass().getName().contains("BigQueryJsonResultSet"));
    assertEquals(0, resultSetRowCount(jsonResultSet));
  }

  @Test
  public void testReadAPIPathLarge() throws SQLException {
    Properties withReadApi = new Properties();
    withReadApi.setProperty("EnableHighThroughputAPI", "1");
    withReadApi.setProperty("HighThroughputActivationRatio", "2");
    withReadApi.setProperty("HighThroughputMinTableSize", "1000");
    withReadApi.setProperty("MaxResults", "300");

    Connection connection = DriverManager.getConnection(connection_uri, withReadApi);
    Statement statement = connection.createStatement();
    int expectedCnt = 5000;
    String longQuery = String.format(GENERATE_ARRAY_QUERY, expectedCnt);
    ResultSet arrowResultSet = statement.executeQuery(longQuery);
    assertArrowResultSet(arrowResultSet);
    assertEquals(expectedCnt, resultSetRowCount(arrowResultSet));
    arrowResultSet.close();
    connection.close();
  }

  @Test
  public void testReadAPIPathLargeWithThresholdParameters() throws SQLException {
    String connectionUri =
        ITNightlyBigQueryTest.connection_uri
            + "MaxResults=300;"
            + "HighThroughputActivationRatio=2;"
            + "HighThroughputMinTableSize=100;"
            + "EnableHighThroughputAPI=1";

    Connection connection = DriverManager.getConnection(connectionUri);
    Statement statement = connection.createStatement();
    int expectedCnt = 1000;
    String longQuery = String.format(GENERATE_ARRAY_QUERY, expectedCnt);
    ResultSet arrowResultSet = statement.executeQuery(longQuery);
    assertArrowResultSet(arrowResultSet);
    assertEquals(expectedCnt, resultSetRowCount(arrowResultSet));
    arrowResultSet.close();
    connection.close();
  }

  @Test
  public void testReadAPIPathLargeWithThresholdNotMet() throws SQLException {
    String connectionUri =
        ITNightlyBigQueryTest.connection_uri
            + "HighThroughputActivationRatio=4;"
            + "HighThroughputMinTableSize=100;"
            + "EnableHighThroughputAPI=1";

    Connection connection = DriverManager.getConnection(connectionUri);
    Statement statement = connection.createStatement();
    int expectedCnt = 5000;
    String longQuery = String.format(GENERATE_ARRAY_QUERY, expectedCnt);
    ResultSet arrowResultSet = statement.executeQuery(longQuery);
    assertTrue(arrowResultSet.getClass().getName().contains("BigQueryJsonResultSet"));
    assertEquals(expectedCnt, resultSetRowCount(arrowResultSet));
    arrowResultSet.close();
    connection.close();
  }

  private String getSessionId() throws InterruptedException {
    QueryJobConfiguration stubJobConfig =
        QueryJobConfiguration.newBuilder("Select 1;").setCreateSession(true).build();
    Job job = bigQuery.create(JobInfo.of(stubJobConfig));
    job = job.waitFor();
    Job stubJob = bigQuery.getJob(job.getJobId());
    return stubJob.getStatistics().getSessionInfo().getSessionId();
  }
}

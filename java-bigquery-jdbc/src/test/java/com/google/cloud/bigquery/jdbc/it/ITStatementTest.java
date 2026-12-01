/*
 * Copyright 2026 Google LLC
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
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.cloud.ServiceOptions;
import com.google.cloud.bigquery.Acl;
import com.google.cloud.bigquery.BigQuery;
import com.google.cloud.bigquery.Dataset;
import com.google.cloud.bigquery.DatasetId;
import com.google.cloud.bigquery.DatasetInfo;
import com.google.cloud.bigquery.FieldValueList;
import com.google.cloud.bigquery.QueryJobConfiguration;
import com.google.cloud.bigquery.Table;
import com.google.cloud.bigquery.TableId;
import com.google.cloud.bigquery.TableResult;
import com.google.cloud.bigquery.jdbc.BigQueryBaseResultSet;
import com.google.cloud.bigquery.jdbc.BigQueryConnection;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLDataException;
import java.sql.SQLException;
import java.sql.SQLFeatureNotSupportedException;
import java.sql.Statement;
import java.util.Properties;
import java.util.Random;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

public class ITStatementTest extends ITBase {
  private static final String DEFAULT_CATALOG = ServiceOptions.getDefaultProjectId();
  private static String DATASET;
  private static Random random = new Random();
  private static int randomNumber = random.nextInt(999);
  private static final String TABLE_NAME = "JDBC_STATEMENT_TEST_TABLE" + randomNumber;

  @BeforeAll
  public static void beforeClass() throws InterruptedException {
    DATASET = ITBase.getSharedDataset();
    ITBase.setUpTable(DATASET, TABLE_NAME);
  }

  @AfterAll
  public static void afterClass() throws InterruptedException {
    // Shared dataset cleanup is handled by shutdown hook
  }

  @Disabled
  @Test
  public void testExecute() throws SQLException {
    Connection connection = DriverManager.getConnection(ITBase.connectionUrl);
    Statement statement = connection.createStatement();
    String selectQuery = "select * from " + DATASET + "." + TABLE_NAME;

    Boolean selectQueryReturn = statement.execute(selectQuery);
    assertEquals(true, selectQueryReturn);

    ResultSet resultSet = statement.getResultSet();
    while (resultSet.next()) {
      if (resultSet.getInt("IntegerField") == 111) {
        assertEquals("string1", resultSet.getString("StringField"));
        assertEquals("737472696E6731", resultSet.getString("BytesField"));
      }
    }

    assertEquals(0, statement.getQueryTimeout());
    assertEquals(ResultSet.FETCH_FORWARD, statement.getFetchDirection());
    assertNotEquals(ResultSet.FETCH_REVERSE, statement.getFetchDirection());
    assertNotEquals(ResultSet.FETCH_UNKNOWN, statement.getFetchDirection());

    assertEquals(ResultSet.CLOSE_CURSORS_AT_COMMIT, statement.getResultSetHoldability());
    assertNotEquals(ResultSet.HOLD_CURSORS_OVER_COMMIT, statement.getResultSetHoldability());

    assertEquals(ResultSet.TYPE_FORWARD_ONLY, statement.getResultSetType());
    assertNotEquals(ResultSet.TYPE_SCROLL_SENSITIVE, statement.getResultSetType());
    assertNotEquals(ResultSet.TYPE_SCROLL_INSENSITIVE, statement.getResultSetType());

    assertEquals(ResultSet.CONCUR_READ_ONLY, statement.getResultSetConcurrency());
    assertNotEquals(ResultSet.CONCUR_UPDATABLE, statement.getResultSetConcurrency());

    assertEquals(-1, statement.getUpdateCount());
    // assertEquals(-1L, statement.getLargeUpdateCount());

    statement.close();
    connection.close();
  }

  @Test
  public void testExecuteQuery() throws SQLException {
    Connection connection = DriverManager.getConnection(ITBase.connectionUrl);
    Statement statement = connection.createStatement();
    String selectQuery = "SELECT * FROM UNNEST(GENERATE_ARRAY(1, 1000))";

    ResultSet selectQueryResult = statement.executeQuery(selectQuery);
    ResultSet statementResult = statement.getResultSet();
    assertEquals(statementResult, selectQueryResult);

    assertEquals(0, statement.getFetchSize());

    // setMaxRows Test
    statement.setMaxRows(5);
    ResultSet maxRowsResultSet = statement.executeQuery(selectQuery);
    assertEquals(5, resultSetRowCount(maxRowsResultSet));

    try {
      statement.setMaxRows(0);
      maxRowsResultSet = statement.executeQuery(selectQuery);
    } catch (SQLDataException exception) {
      assertTrue(true);
      statement.close();
    }

    // TODO(note): setFetchSize not working
    /*statement.setFetchSize(1);
    ResultSet newResultSet = statement.executeQuery(selectQuery);
    assertEquals(1, getSizeOfResultSet(newResultSet));*/

    assertEquals(0, statement.getQueryTimeout());
    assertEquals(ResultSet.FETCH_FORWARD, statement.getFetchDirection());
    assertNotEquals(ResultSet.FETCH_REVERSE, statement.getFetchDirection());
    assertNotEquals(ResultSet.FETCH_UNKNOWN, statement.getFetchDirection());
    try {
      statement.setFetchDirection(ResultSet.FETCH_REVERSE);
    } catch (SQLFeatureNotSupportedException exception) {
      assertTrue(true);
    }

    assertEquals(ResultSet.CLOSE_CURSORS_AT_COMMIT, statement.getResultSetHoldability());
    assertNotEquals(ResultSet.HOLD_CURSORS_OVER_COMMIT, statement.getResultSetHoldability());

    assertEquals(ResultSet.TYPE_FORWARD_ONLY, statement.getResultSetType());
    assertNotEquals(ResultSet.TYPE_SCROLL_SENSITIVE, statement.getResultSetType());
    assertNotEquals(ResultSet.TYPE_SCROLL_INSENSITIVE, statement.getResultSetType());

    assertEquals(ResultSet.CONCUR_READ_ONLY, statement.getResultSetConcurrency());
    assertNotEquals(ResultSet.CONCUR_UPDATABLE, statement.getResultSetConcurrency());

    assertEquals(-1, statement.getUpdateCount());
    assertEquals(-1L, statement.getLargeUpdateCount());
    statement.close();
    connection.close();
  }

  @Test
  public void testExecuteUpdate() throws SQLException {
    Connection connection = DriverManager.getConnection(ITBase.connectionUrl);
    String TEMP_TABLE_NAME = "TEMP_DDL_STATEMENT_TABLE";
    String createQuery =
        "CREATE OR REPLACE TABLE "
            + DATASET
            + "."
            + TEMP_TABLE_NAME
            + " (\n"
            + "`StringField` STRING,\n"
            + "`BytesField` BYTES,\n"
            + "`IntegerField` INTEGER);";
    String alterQuery =
        "ALTER TABLE " + DATASET + "." + TEMP_TABLE_NAME + " ADD COLUMN `NewField` INTEGER;";
    String updateQuery =
        "UPDATE "
            + DATASET
            + "."
            + TEMP_TABLE_NAME
            + "  SET StringField = 'string71' "
            + "  WHERE IntegerField = 333 "
            + " ;";
    String deleteQuery = "DROP TABLE " + DATASET + "." + TEMP_TABLE_NAME;
    String multiInsertQuery =
        "INSERT INTO "
            + DATASET
            + "."
            + TEMP_TABLE_NAME
            + " (\n"
            + "  StringField, BytesField,IntegerField)\n"
            + "  VALUES ('string3',CAST ('string3' AS BYTES),333), "
            + " ('string4',CAST ('string4' AS BYTES),444), "
            + " ('string5',CAST ('string5' AS BYTES),555) "
            + " ;";
    String selectQuery = "select * from " + DATASET + "." + TEMP_TABLE_NAME;

    Statement statement = connection.createStatement();
    int createCount = statement.executeUpdate(createQuery);
    assertEquals(0, createCount);

    int insertCount = statement.executeUpdate(multiInsertQuery);
    assertEquals(3, insertCount);

    int alterCount = statement.executeUpdate(alterQuery);
    assertEquals(0, alterCount);
    ResultSet resultSet = statement.executeQuery(selectQuery);
    ResultSetMetaData resultSetMetaData = resultSet.getMetaData();
    assertEquals(4, resultSetMetaData.getColumnCount());

    int updateCount = statement.executeUpdate(updateQuery);
    assertEquals(1, updateCount);

    int deleteCount = statement.executeUpdate(deleteQuery);
    assertEquals(0, deleteCount);

    statement.close();
    connection.close();
  }

  @Test
  public void testScript() throws SQLException {
    Properties withReadApi = new Properties();
    withReadApi.setProperty("EnableHighThroughputAPI", "1");
    // Each child result must exceed the Read API activation point (>= HighThroughputMinTableSize
    // rows, default 10,000, and > HighThroughputActivationRatio pages, default 2, at the default
    // MaxResults page size of 10,000), so >= 30,000 rows per child takes the Arrow path. Keep the
    // counts modest: the presubmit suite runs all IT classes in one JVM and Arrow buffers are
    // off-heap, so multi-million-row scripts have pushed the build container past its memory
    // limit (exit 137).
    String longQuery = String.format(GENERATE_ARRAY_QUERY, 30000);
    String longerQuery = String.format(GENERATE_ARRAY_QUERY, 40000);
    String longerQuery2 = String.format(GENERATE_ARRAY_QUERY, 50000);

    try (Connection connection = DriverManager.getConnection(ITBase.connectionUrl, withReadApi);
        Statement statement = connection.createStatement()) {
      assertTrue(statement.execute(longQuery + longerQuery + longerQuery2));

      ResultSet arrowResultSet = statement.getResultSet();
      assertArrowResultSet(arrowResultSet);
      assertEquals(30000, resultSetRowCount(arrowResultSet));

      assertTrue(statement.getMoreResults());
      arrowResultSet = statement.getResultSet();
      assertArrowResultSet(arrowResultSet);
      assertEquals(40000, resultSetRowCount(arrowResultSet));

      assertTrue(statement.getMoreResults());
      arrowResultSet = statement.getResultSet();
      assertArrowResultSet(arrowResultSet);
      assertEquals(50000, resultSetRowCount(arrowResultSet));

      assertFalse(statement.getMoreResults());
    }
  }

  @Test
  public void testStringColumnLength() throws SQLException {
    String TABLE_NAME = "StringColumnLengthTable";
    int length = 10;
    String connectionUrl = ITBase.connectionUrl + "StringColumnLength=" + length + ";";
    // + "EnableSession=1";
    Connection connection1 = DriverManager.getConnection(connectionUrl);
    Statement statement = connection1.createStatement();

    String createQuery =
        "CREATE OR REPLACE TABLE "
            + DATASET
            + "."
            + TABLE_NAME
            + " (\n"
            + "`StringField1` STRING,\n"
            + "`StringField2` STRING,\n"
            + "`StringField3` STRING \n"
            + ");";
    String insertQuery =
        "INSERT INTO %s.%s (StringField1, StringField2, StringField3)  VALUES ('%s', '%s', '%s') ;";
    String selectQuery = String.format("SELECT * FROM %s.%s; ", DATASET, TABLE_NAME);
    statement.execute(createQuery);

    String s1 = generateString(1111);
    String s2 = generateString(11111);
    String s3 = generateString(111111);
    statement.execute(String.format(insertQuery, DATASET, TABLE_NAME, s1, s2, s3));
    ResultSet rs = statement.executeQuery(selectQuery);
    ResultSetMetaData metadata = rs.getMetaData();
    int i = 0;
    while (rs.next()) {
      assertNotNull(rs.getString(1));
      assertNotNull(rs.getString(2));
      assertNotNull(rs.getString(3));
    }
  }

  private String generateString(int len) {
    StringBuilder s = new StringBuilder();
    for (int i = 0; i < len; i++) {
      s = s.append("s");
    }
    return s.toString();
  }

  @Test
  public void testCloseStatement() throws SQLException {
    String selectQuery = "select * from " + DATASET + "." + TABLE_NAME;
    Connection connection = DriverManager.getConnection(ITBase.connectionUrl);
    Statement statement = connection.createStatement();

    assertFalse(statement.isClosed());
    assertFalse(statement.isCloseOnCompletion());
    statement.closeOnCompletion();
    assertTrue(statement.isCloseOnCompletion());
    ResultSet resultSet = statement.executeQuery(selectQuery);
    resultSet.close();

    assertTrue(statement.isClosed());
    statement = connection.createStatement();
    statement.close();
    assertTrue(statement.isClosed());
    connection.close();
  }

  @Test
  public void testSetTimeout() throws SQLException {
    Connection connection = DriverManager.getConnection(ITBase.connectionUrl);
    Statement statement = connection.createStatement();

    // statement.execute(selectQuery);
    assertEquals(0, statement.getQueryTimeout());
    statement.setQueryTimeout(1);
    assertEquals(1, statement.getQueryTimeout());
    SQLException e =
        assertThrows(SQLException.class, () -> statement.executeQuery(ITBase.query300seconds));
    assertThat(e.getMessage()).contains("Job execution was cancelled: Job timed out");
    statement.close();
    connection.close();
  }

  @Disabled
  @Test
  public void testSetTimeoutThrows() throws SQLException {
    Connection connection = DriverManager.getConnection(ITBase.connectionUrl);
    Statement statement = connection.createStatement();
    assertThrows(SQLException.class, () -> statement.setQueryTimeout(-1));
  }

  @Test
  public void testDefaultValues() throws SQLException {
    Connection connection = DriverManager.getConnection(ITBase.connectionUrl);
    Statement statement = connection.createStatement();
    assertEquals(0, statement.getMaxFieldSize());
    // assertEquals(0, statement.getLargeMaxRows());
    assertNull(statement.getWarnings());
    assertFalse(statement.isPoolable());
    statement.close();
    connection.close();
  }

  @Test
  public void testRangeSelectDataset() throws SQLException {
    Connection connection = DriverManager.getConnection(ITBase.connectionUrl);
    Statement statement = connection.createStatement();

    // execute
    try {
      statement.execute(
          "CREATE TABLE `"
              + DEFAULT_CATALOG
              + "."
              + DATASET
              + ".RangeTable` (x RANGE<DATE> OPTIONS (description = 'An optional RANGE<DATE>"
              + " field'), y STRUCT <a ARRAY <RANGE<DATETIME>> OPTIONS (description = 'An array of"
              + " RANGE<DATETIME> field')>);");
      ResultSet selectQueryResult =
          statement.executeQuery(
              "SELECT * FROM " + String.format("  `%s.%s.RangeTable`;", DEFAULT_CATALOG, DATASET));

      assertEquals(selectQueryResult.getMetaData().getColumnTypeName(1), "RANGE");
    } finally {
      // clean up
      statement.execute(
          String.format("DROP TABLE IF EXISTS `%s.%s.RangeTable`;", DEFAULT_CATALOG, DATASET));
      statement.close();
    }
    connection.close();
  }

  @Test
  @Tag("disable_universe_domain")
  public void testTemporaryDatasetLocation() throws SQLException, InterruptedException {
    String location = "europe-west3";
    String randomSuffix = String.valueOf(100 + new Random().nextInt(900));
    String tempDatasetName = "jdbc_temp_dataset_" + System.currentTimeMillis() + "_" + randomSuffix;

    String customConnectionUrl =
        ITBase.connectionUrl
            + "Location="
            + location
            + ";AllowLargeResults=true;LargeResultDataset="
            + tempDatasetName
            + ";";

    try (Connection connection = DriverManager.getConnection(customConnectionUrl);
        Statement statement = connection.createStatement()) {
      String query = "SELECT 1 as val;";
      TableId generatedTableId;
      try (ResultSet rs = statement.executeQuery(query)) {
        assertTrue(rs.next());
        assertEquals(1, rs.getInt("val"));
        generatedTableId = destinationTableId(rs);

        Dataset dataset = bigQuery.getDataset(DatasetId.of(tempDatasetName));
        assertNotNull(dataset);
        assertEquals(location, dataset.getLocation());
        assertEquals(3_600_000L, dataset.getDefaultTableLifetime());
        assertNotNull(dataset.getAcl());
        assertTrue(dataset.getAcl().stream().anyMatch(acl -> Acl.Role.OWNER.equals(acl.getRole())));
        assertTrue(
            dataset.getAcl().stream().noneMatch(acl -> acl.getEntity() instanceof Acl.Group));

        TableResult tableData = bigQuery.listTableData(generatedTableId);
        assertNotNull(tableData);
        assertEquals(1, tableData.getTotalRows());
        for (FieldValueList row : tableData.iterateAll()) {
          assertEquals(1, row.get(0).getLongValue());
        }
      }

      // Generated temporary table is asynchronously deleted when the ResultSet closes
      awaitTableDeleted(generatedTableId);
    } finally {
      try {
        bigQuery.delete(
            DatasetId.of(tempDatasetName), BigQuery.DatasetDeleteOption.deleteContents());
      } catch (Exception e) {
        // Ignore cleanup exceptions to avoid masking the primary test failure
      }
    }
  }

  @Test
  @Tag("disable_universe_domain")
  public void testLargeResultDatasetLifecycleAndExplicitTableRetention()
      throws SQLException, InterruptedException {
    String noTtlDatasetName = getUniqueDatasetName("jdbc_no_ttl_dataset_");
    String explicitTableName = "explicit_large_result_" + Math.abs(random.nextInt(100000));
    bigQuery.create(DatasetInfo.newBuilder(noTtlDatasetName).build());

    String tempTableUrl =
        ITBase.connectionUrl
            + "AllowLargeResults=true;LargeResultDataset="
            + noTtlDatasetName
            + ";";
    String readApiTempTableUrl = tempTableUrl + "MaxResults=100" + FORCE_READ_API_PROPERTIES;
    String explicitTableUrl =
        ITBase.connectionUrl
            + "AllowLargeResults=true;LargeResultDataset="
            + DATASET
            + ";LargeResultTable="
            + explicitTableName
            + ";";

    try {
      try (Connection connection = DriverManager.getConnection(tempTableUrl);
          Statement statement = connection.createStatement()) {
        ResultSet rs1 = statement.executeQuery("SELECT 10 AS val;");
        assertTrue(rs1.next());
        assertEquals(10, rs1.getInt("val"));

        TableId firstTableId = destinationTableId(rs1);
        Table firstTempTable = bigQuery.getTable(firstTableId);
        assertNotNull(firstTempTable, "Expected first generated temporary table while open");
        assertThat(firstTableId.getTable())
            .matches("^temp_table_[0-9a-f]{8}_[0-9a-f]{4}_[0-9a-f]{4}_[0-9a-f]{4}_[0-9a-f]{12}$");
        long nowMs = System.currentTimeMillis();
        assertNotNull(firstTempTable.getExpirationTime());
        assertThat(firstTempTable.getExpirationTime()).isGreaterThan(nowMs);
        assertThat(firstTempTable.getExpirationTime()).isAtMost(nowMs + 3_600_000L + 120_000L);

        // Re-executing on the same Statement closes rs1 and asynchronously deletes its temp table
        try (ResultSet rs2 = statement.executeQuery("SELECT 20 AS val;")) {
          assertTrue(rs1.isClosed());
          assertTrue(rs2.next());
          assertEquals(20, rs2.getInt("val"));
          awaitTableDeleted(firstTableId);

          TableId secondTableId = destinationTableId(rs2);
          assertNotNull(bigQuery.getTable(secondTableId));
          rs2.close();
          awaitTableDeleted(secondTableId);
        }

        // Closing Statement while a ResultSet is still open closes the ResultSet and deletes its
        // temporary table
        ResultSet openRs = statement.executeQuery("SELECT 25 AS val;");
        TableId openRsTableId = destinationTableId(openRs);
        assertNotNull(bigQuery.getTable(openRsTableId));
        statement.close();
        assertTrue(openRs.isClosed());
        awaitTableDeleted(openRsTableId);
      }

      // Storage Read API ResultSet also deletes its generated temporary table on close()
      try (Connection readApiConn = DriverManager.getConnection(readApiTempTableUrl);
          Statement readApiStmt = readApiConn.createStatement()) {
        TableId arrowTableId;
        try (ResultSet arrowRs =
            readApiStmt.executeQuery(String.format(GENERATE_ARRAY_QUERY, 500))) {
          assertArrowResultSet(arrowRs);
          arrowTableId = destinationTableId(arrowRs);
          assertNotNull(bigQuery.getTable(arrowTableId));
          assertEquals(500, resultSetRowCount(arrowRs));
        }
        awaitTableDeleted(arrowTableId);
      }

      // Explicit LargeResultTable is preserved after ResultSet and Statement close
      try (Connection connection = DriverManager.getConnection(explicitTableUrl);
          Statement statement = connection.createStatement();
          ResultSet rs = statement.executeQuery("SELECT 30 AS val;")) {
        assertTrue(rs.next());
        assertEquals(30, rs.getInt("val"));
      }
      assertNotNull(
          bigQuery.getTable(TableId.of(DATASET, explicitTableName)),
          "Explicit LargeResultTable should be preserved after close");
    } finally {
      try {
        bigQuery.delete(
            DatasetId.of(noTtlDatasetName), BigQuery.DatasetDeleteOption.deleteContents());
      } catch (Exception ignored) {
        // Best-effort cleanup
      }
      try {
        bigQuery.delete(TableId.of(DATASET, explicitTableName));
      } catch (Exception ignored) {
        // Best-effort cleanup
      }
    }
  }

  private void awaitTableDeleted(TableId tableId) throws InterruptedException {
    long deadlineMs = System.currentTimeMillis() + 10_000L;
    while (System.currentTimeMillis() < deadlineMs) {
      if (bigQuery.getTable(tableId) == null) {
        return;
      }
      Thread.sleep(200L);
    }
    assertNull(
        bigQuery.getTable(tableId),
        "Expected generated temporary table to be asynchronously deleted: " + tableId);
  }

  private static TableId destinationTableId(ResultSet rs) throws SQLException {
    QueryJobConfiguration config =
        rs.unwrap(BigQueryBaseResultSet.class).getJob().getConfiguration();
    return config.getDestinationTable();
  }

  @Test
  public void testSessionPersistenceAcrossQueries() throws SQLException {
    Properties properties = new Properties();
    properties.setProperty("EnableSession", "1");
    try (Connection connection = DriverManager.getConnection(ITBase.connectionUrl, properties)) {
      BigQueryConnection bqConnection = connection.unwrap(BigQueryConnection.class);

      assertNull(bqConnection.getSessionInfoConnectionProperty());

      try (Statement statement = connection.createStatement()) {
        statement.execute("CREATE TEMP TABLE temp_session_test (id INT64, name STRING);");

        assertNotNull(bqConnection.getSessionInfoConnectionProperty());
        String sessionId = bqConnection.getSessionInfoConnectionProperty().getValue();
        assertNotNull(sessionId);
        assertFalse(sessionId.isEmpty());

        int rowsInserted =
            statement.executeUpdate(
                "INSERT INTO temp_session_test (id, name) VALUES (1, 'session_val');");
        assertEquals(1, rowsInserted);
        assertEquals(sessionId, bqConnection.getSessionInfoConnectionProperty().getValue());

        try (ResultSet rs = statement.executeQuery("SELECT id, name FROM temp_session_test;")) {
          assertTrue(rs.next());
          assertEquals(1, rs.getLong("id"));
          assertEquals("session_val", rs.getString("name"));
          assertFalse(rs.next());
        }
        assertEquals(sessionId, bqConnection.getSessionInfoConnectionProperty().getValue());
      }
    }
  }

  @Test
  public void testNonIdempotentCreateTableAndDrop() throws SQLException {
    String tempTableName = "NON_IDEMPOTENT_TABLE_" + Math.abs(random.nextInt(100000));
    String createTableQuery =
        String.format("CREATE TABLE %s.%s (`id` INT64, `name` STRING);", DATASET, tempTableName);
    String dropTableQuery = String.format("DROP TABLE %s.%s;", DATASET, tempTableName);

    try (Connection connection = DriverManager.getConnection(ITBase.connectionUrl);
        Statement statement = connection.createStatement()) {
      boolean hasResultSet = statement.execute(createTableQuery);
      assertFalse(hasResultSet);
      assertEquals(0, statement.getUpdateCount());

      try (ResultSet rs =
          statement.executeQuery(
              String.format("SELECT count(*) FROM %s.%s;", DATASET, tempTableName))) {
        assertTrue(rs.next());
        assertEquals(0L, rs.getLong(1));
        assertFalse(rs.next());
      }
    } finally {
      try (Connection connection = DriverManager.getConnection(ITBase.connectionUrl);
          Statement statement = connection.createStatement()) {
        statement.execute(dropTableQuery);
      } catch (SQLException ignored) {
        // Ignore cleanup exception if table was not created
      }
    }
  }

  @Test
  @Tag("advanced")
  public void testHighThroughputApiFallbackNoReadApi() throws IOException, SQLException {
    String saNoReadApi = requireEnvVar("SA_EMAIL_NO_READAPI");

    String connectionUri =
        ITBase.connectionUrl
            + ";ServiceAccountImpersonationEmail="
            + saNoReadApi
            + ";MaxResults=10;"
            + ITBase.FORCE_READ_API_PROPERTIES;

    try (Connection connection = DriverManager.getConnection(connectionUri)) {
      assertNotNull(connection);
      assertFalse(connection.isClosed());

      Statement statement = connection.createStatement();
      validateStatement(statement, 50, "BigQueryJsonResultSet");
    }
  }
}

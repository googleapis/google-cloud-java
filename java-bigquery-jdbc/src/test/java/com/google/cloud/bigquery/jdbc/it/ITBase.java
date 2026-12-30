/*
 * Copyright 2025 Google LLC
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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.cloud.ServiceOptions;
import com.google.cloud.bigquery.BigQuery;
import com.google.cloud.bigquery.QueryJobConfiguration;
import com.google.cloud.bigquery.jdbc.BigQueryJdbcBaseTest;
import com.google.cloud.bigquery.jdbc.utils.TestUtilities;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.LogRecord;
import java.util.logging.Logger;

public class ITBase extends BigQueryJdbcBaseTest {

  protected static final class SwaLogCapture implements AutoCloseable {
    private final Logger logger;
    private final Level previousLevel;
    private final Handler handler;
    private final AtomicInteger count = new AtomicInteger();

    protected SwaLogCapture() {
      this.logger = Logger.getLogger("com.google.cloud.bigquery");
      this.previousLevel = this.logger.getLevel();
      this.logger.setLevel(Level.INFO);
      final long testThreadId = Thread.currentThread().getId();
      this.handler =
          new Handler() {
            @Override
            public void publish(LogRecord record) {
              if (record.getThreadID() == testThreadId
                  && record.getMessage() != null
                  && record.getMessage().contains("Using Write API for bulk INSERT operation.")) {
                count.incrementAndGet();
              }
            }

            @Override
            public void flush() {}

            @Override
            public void close() {}
          };
      this.logger.addHandler(this.handler);
    }

    protected int count() {
      return this.count.get();
    }

    @Override
    public void close() {
      this.logger.removeHandler(this.handler);
      this.logger.setLevel(this.previousLevel);
    }
  }

  // This query takes 300 seconds to complete
  public static final String query300seconds =
      "DECLARE DELAY_TIME DATETIME; SET DELAY_TIME = DATETIME_ADD(CURRENT_DATETIME, INTERVAL 300"
          + " SECOND); WHILE CURRENT_DATETIME < DELAY_TIME DO  END WHILE;";

  public static final String PCNT_SCHEMA =
      System.getenv()
          .getOrDefault("PCNT_SCHEMA", "bq-drivers-test-warehouse.jdbc_pcnt_test_namespace");

  private static String sharedDataset;
  private static String sharedDataset2;

  private static final String DDL_IT_CALLABLE_STMT_PROC_DML_TABLE =
      "CREATE TABLE IF NOT EXISTS `%1$s.%2$s.IT_CALLABLE_STMT_PROC_DML_TABLE`\n"
          + "(\n"
          + "  name STRING,\n"
          + "  id INT64,\n"
          + "  result STRING\n"
          + ");\n";

  private static final String DDL_IT_CALLABLE_STMT_PROC_TABLE =
      "CREATE TABLE IF NOT EXISTS `%1$s.%2$s.IT_CALLABLE_STMT_PROC_TABLE`\n"
          + "(\n"
          + "  name STRING,\n"
          + "  id INT64,\n"
          + "  result STRING\n"
          + ");\n";

  private static final String DDL_IT_CALLABLE_STMT_PROC_DML_INSERT_TEST =
      "CREATE OR REPLACE PROCEDURE `%1$s.%2$s.IT_CALLABLE_STMT_PROC_DML_INSERT_TEST`(in_name"
          + " STRING, in_id INT64, in_result STRING)\n"
          + "BEGIN\n"
          + "  INSERT INTO `%1$s.%2$s.IT_CALLABLE_STMT_PROC_DML_TABLE` VALUES(in_name, in_id,"
          + " in_result);\n"
          + "END;\n";

  private static final String DDL_IT_CALLABLE_STMT_PROC_DML_UPDATE_TEST =
      "CREATE OR REPLACE PROCEDURE `%1$s.%2$s.IT_CALLABLE_STMT_PROC_DML_UPDATE_TEST`(in_name"
          + " STRING, in_id INT64, in_result STRING)\n"
          + "BEGIN\n"
          + "  UPDATE `%1$s.%2$s.IT_CALLABLE_STMT_PROC_DML_TABLE` SET name = in_name, result ="
          + " in_result WHERE id = in_id;\n"
          + "END;\n";

  private static final String DDL_IT_CALLABLE_STMT_PROC_DML_DELETE_TEST =
      "CREATE OR REPLACE PROCEDURE `%1$s.%2$s.IT_CALLABLE_STMT_PROC_DML_DELETE_TEST`(in_id INT64)\n"
          + "BEGIN\n"
          + "  DELETE FROM `%1$s.%2$s.IT_CALLABLE_STMT_PROC_DML_TABLE` WHERE id = in_id;\n"
          + "END;\n";

  private static final String DDL_IT_CALLABLE_STMT_PROC_TEST =
      "CREATE OR REPLACE PROCEDURE `%1$s.%2$s.IT_CALLABLE_STMT_PROC_TEST`(name STRING, id INT64,"
          + " OUT result STRING)\n"
          + "BEGIN\n"
          + "  SET result = CONCAT(name, '-', id);\n"
          + "  INSERT INTO `%1$s.%2$s.IT_CALLABLE_STMT_PROC_TABLE` VALUES(name, id, result);\n"
          + "END;\n";

  private static final String DDL_JDBC_CONSTRAINTS_TEST_TABLE3 =
      "CREATE TABLE IF NOT EXISTS `%1$s.%2$s.JDBC_CONSTRAINTS_TEST_TABLE3`\n"
          + "(\n"
          + "  address STRING,\n"
          + "  PRIMARY KEY (address) NOT ENFORCED\n"
          + ");\n";

  private static final String DDL_JDBC_CONSTRAINTS_TEST_TABLE2 =
      "CREATE TABLE IF NOT EXISTS `%1$s.%2$s.JDBC_CONSTRAINTS_TEST_TABLE2`\n"
          + "(\n"
          + "  first_name STRING,\n"
          + "  last_name STRING,\n"
          + "  PRIMARY KEY (first_name, last_name) NOT ENFORCED\n"
          + ");\n";

  private static final String DDL_JDBC_CONSTRAINTS_TEST_TABLE =
      "CREATE TABLE IF NOT EXISTS `%1$s.%2$s.JDBC_CONSTRAINTS_TEST_TABLE`\n"
          + "(\n"
          + "  id INT64,\n"
          + "  name STRING,\n"
          + "  second_name STRING,\n"
          + "  address STRING,\n"
          + "  PRIMARY KEY (id) NOT ENFORCED,\n"
          + "  CONSTRAINT my_fk FOREIGN KEY (name, second_name) REFERENCES"
          + " `%1$s.%2$s.JDBC_CONSTRAINTS_TEST_TABLE2`(first_name, last_name) NOT ENFORCED,\n"
          + "  CONSTRAINT my_fk2 FOREIGN KEY (address) REFERENCES"
          + " `%1$s.%2$s.JDBC_CONSTRAINTS_TEST_TABLE3`(address) NOT ENFORCED\n"
          + ");\n";

  private static final String DDL_ALL_BQ_TYPES =
      "CREATE OR REPLACE TABLE `%1$s.%2$s.all_bq_types`\n"
          + "(\n"
          + "  stringField STRING,\n"
          + "  bytesField BYTES,\n"
          + "  intField INT64,\n"
          + "  floatField FLOAT64,\n"
          + "  numericField NUMERIC,\n"
          + "  bigNumericField BIGNUMERIC,\n"
          + "  booleanField BOOLEAN,\n"
          + "  timestampFiled TIMESTAMP,\n"
          + "  dateField DATE,\n"
          + "  timeField TIME,\n"
          + "  timeMicrosField TIME,\n"
          + "  dateTimeField DATETIME,\n"
          + "  geographyField GEOGRAPHY,\n"
          + "  recordField STRUCT<name STRING, timeVal TIME, recordNested STRUCT<lastName"
          + " STRING>>,\n"
          + "  rangeField RANGE<DATE>,\n"
          + "  jsonField JSON,\n"
          + "  arrayString ARRAY<STRING>,\n"
          + "  arrayRecord ARRAY<STRUCT<value STRING>>,\n"
          + "  arrayBytes ARRAY<BYTES>,\n"
          + "  arrayInteger ARRAY<INT64>,\n"
          + "  arrayNumeric ARRAY<NUMERIC>,\n"
          + "  arrayBignumeric ARRAY<BIGNUMERIC>,\n"
          + "  arrayBoolean ARRAY<BOOLEAN>,\n"
          + "  arrayTimestamp ARRAY<TIMESTAMP>,\n"
          + "  arrayDate ARRAY<DATE>,\n"
          + "  arrayTime ARRAY<TIME>,\n"
          + "  arrayDatetime ARRAY<DATETIME>,\n"
          + "  arrayGeography ARRAY<GEOGRAPHY>,\n"
          + "  arrayRange ARRAY<RANGE<DATE>>,\n"
          + "  arrayJson ARRAY<JSON>,\n"
          + "  arrayFloat ARRAY<FLOAT64>\n"
          + ");\n";

  private static final String DML_ALL_BQ_TYPES =
      "INSERT INTO `%1$s.%2$s.all_bq_types`\n"
          + "(\n"
          + "  stringField, bytesField, intField, floatField, numericField, bigNumericField,"
          + " booleanField,\n"
          + "  timestampFiled, dateField, timeField, timeMicrosField, dateTimeField,"
          + " geographyField, recordField, rangeField, jsonField,\n"
          + "  arrayString, arrayRecord, arrayBytes, arrayInteger, arrayNumeric, arrayBignumeric,"
          + " arrayBoolean,\n"
          + "  arrayTimestamp, arrayDate, arrayTime, arrayDatetime, arrayGeography, arrayRange,"
          + " arrayJson, arrayFloat\n"
          + ")\n"
          + "VALUES\n"
          + "(\n"
          + "  'StringValue', CAST('BytesValue' AS BYTES), 123, 10.5, CAST('12345.67' AS NUMERIC),"
          + " CAST('98765432109876543210.123456789' AS BIGNUMERIC), true,\n"
          + "  TIMESTAMP '2023-07-28 12:30:00', DATE '2023-07-28', TIME '12:30:00', TIME"
          + " '12:30:00.123456', DATETIME '2023-07-28 12:30:00', ST_GEOGFROMTEXT('POINT(-74.006"
          + " 40.7128)'),\n"
          + "  STRUCT('NameValue' AS name, TIME '12:30:00.123456' AS timeVal,"
          + " STRUCT('LastNameValue' AS lastName) AS recordNested),\n"
          + "  RANGE<DATE> '[2023-01-01, 2023-12-01)', JSON '{\"key\":\"value\"}',\n"
          + "  ['abc', 'def', 'ghi'],\n"
          + "  [STRUCT('rec_val1' AS value), STRUCT('rec_val2' AS value)],\n"
          + "  [CAST('byte1' AS BYTES), CAST('byte2' AS BYTES)],\n"
          + "  [10, 20],\n"
          + "  [CAST('10.5' AS NUMERIC), CAST('20.5' AS NUMERIC)],\n"
          + "  [CAST('100.1' AS BIGNUMERIC), CAST('200.2' AS BIGNUMERIC)],\n"
          + "  [true, false],\n"
          + "  [TIMESTAMP '2023-01-01 01:00:00', TIMESTAMP '2023-01-01 02:00:00'],\n"
          + "  [DATE '2023-01-01', DATE '2023-01-02'],\n"
          + "  [TIME '01:00:00', TIME '02:00:00.123456'],\n"
          + "  [DATETIME '2023-01-01 01:00:00', DATETIME '2023-01-01 02:00:00'],\n"
          + "  [ST_GEOGFROMTEXT('POINT(1 1)'), ST_GEOGFROMTEXT('POINT(2 2)')],\n"
          + "  [RANGE<DATE> '[2023-01-01, 2023-01-03)', RANGE<DATE> '[2023-01-04, 2023-01-06)'],\n"
          + "  [JSON '{\"a\":1}', JSON '{\"b\":2}'],\n"
          + "  [1.1, 2.2]\n"
          + "),\n"
          + "(\n"
          + "  NULL, NULL, NULL, NULL, NULL, NULL, NULL,\n"
          + "  NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL,\n"
          + "  [], [], [], [], [], [], [],\n"
          + "  [], [], [], [], [], [], [], []\n"
          + ");\n";

  private static final String CREATE_RESOURCES_SCRIPT =
      DDL_IT_CALLABLE_STMT_PROC_DML_TABLE
          + DDL_IT_CALLABLE_STMT_PROC_TABLE
          + DDL_JDBC_CONSTRAINTS_TEST_TABLE3
          + DDL_JDBC_CONSTRAINTS_TEST_TABLE2
          + DDL_JDBC_CONSTRAINTS_TEST_TABLE
          + DDL_IT_CALLABLE_STMT_PROC_DML_INSERT_TEST
          + DDL_IT_CALLABLE_STMT_PROC_DML_UPDATE_TEST
          + DDL_IT_CALLABLE_STMT_PROC_DML_DELETE_TEST
          + DDL_IT_CALLABLE_STMT_PROC_TEST
          + DDL_ALL_BQ_TYPES
          + DML_ALL_BQ_TYPES;

  public static String getUniqueDatasetName(String prefix) {
    return prefix + System.currentTimeMillis() + "_" + (100 + new java.util.Random().nextInt(900));
  }

  public static synchronized String getSharedDataset() {
    if (sharedDataset == null) {
      sharedDataset =
          "JDBC_IT_SHARED_"
              + System.currentTimeMillis()
              + "_"
              + (100 + new java.util.Random().nextInt(900));
      try {
        setUpDataset(sharedDataset);
        registerShutdownHook(sharedDataset);
        createSharedResources(sharedDataset);
      } catch (InterruptedException e) {
        Thread.currentThread().interrupt();
        throw new RuntimeException(e);
      }
    }
    return sharedDataset;
  }

  public static synchronized String getSharedDataset2() {
    if (sharedDataset2 == null) {
      sharedDataset2 =
          "JDBC_IT_SHARED_2_"
              + System.currentTimeMillis()
              + "_"
              + (100 + new java.util.Random().nextInt(900));
      try {
        setUpDataset(sharedDataset2);
        registerShutdownHook(sharedDataset2);
      } catch (InterruptedException e) {
        Thread.currentThread().interrupt();
        throw new RuntimeException(e);
      }
    }
    return sharedDataset2;
  }

  private static void createSharedResources(String dataset) throws InterruptedException {
    String project = DEFAULT_CATALOG;
    String script = String.format(CREATE_RESOURCES_SCRIPT, project, dataset);
    bigQuery.query(QueryJobConfiguration.of(script));
  }

  private static void registerShutdownHook(final String dataset) {
    Runtime.getRuntime()
        .addShutdownHook(
            new Thread(
                () -> {
                  try {
                    bigQuery.query(
                        QueryJobConfiguration.of(
                            String.format(dropSchema, DEFAULT_CATALOG, dataset)));
                    System.out.println("Cleaned up shared dataset: " + dataset);
                  } catch (Exception e) {
                    System.err.println(
                        "Failed to cleanup shared dataset " + dataset + ": " + e.getMessage());
                  }
                }));
  }

  public static final String DEFAULT_CATALOG = ServiceOptions.getDefaultProjectId();

  public static String getBaseConnectionUrl() {
    return TestUtilities.getBaseConnectionUrl();
  }

  public static final String connectionUrl =
      getBaseConnectionUrl() + "ProjectId=" + DEFAULT_CATALOG + ";OAuthType=3;Timeout=3600;";
  public static final BigQuery bigQuery = BigQueryJdbcBaseTest.getBigQuery(connectionUrl);

  /**
   * Query template returning rows 1..N; use with {@code String.format(GENERATE_ARRAY_QUERY, n)}.
   */
  public static final String GENERATE_ARRAY_QUERY = "SELECT * FROM UNNEST(GENERATE_ARRAY(1, %s));";

  public static final String FORCE_READ_API_PROPERTIES =
      ";EnableHighThroughputAPI=1;HighThroughputActivationRatio=0;HighThroughputMinTableSize=0;";

  public static final String createDatasetQuery =
      "CREATE SCHEMA IF NOT EXISTS `%s.%s` OPTIONS(default_table_expiration_days = 5)";
  public static final String dropSchema = "DROP SCHEMA IF EXISTS `%s.%s` CASCADE;";
  public static final String createTableQuery =
      "CREATE OR REPLACE TABLE "
          + " `%s.%s.%s` "
          + " (\n"
          + "`StringField` STRING,\n"
          + "`BytesField` BYTES,\n"
          + "`IntegerField` INTEGER,\n"
          + "`FloatField` FLOAT64,\n"
          + "`NumericField` NUMERIC,\n"
          + "`BigNumericField` BIGNUMERIC,\n"
          + "`BooleanField` BOOLEAN,\n"
          + "`TimestampField` TIMESTAMP,\n"
          + "`DateField` DATE,\n"
          + "`TimeField` TIME,\n"
          + "`DateTimeField` DATETIME,\n"
          + "`GeographyField` GEOGRAPHY,\n"
          + "`RecordField` STRUCT<Name STRING, Age INT64>,\n"
          + "`JsonField` JSON,\n"
          + ");";
  public static final String insertQuery1 =
      "INSERT INTO  `%s.%s.%s`  (\n"
          + "StringField,"
          + " BytesField,IntegerField,FloatField,NumericField,BigNumericField,BooleanField,\n"
          + "TimestampField,DateField,TimeField,DateTimeField,GeographyField,RecordField,JsonField"
          + " )\n"
          + "VALUES('string1',CAST ('string1' AS BYTES),111,1.1, CAST('11.1E11' AS NUMERIC), \n"
          + "CAST('1.1E37' AS BIGNUMERIC), TRUE,CAST('2001-05-1 8:05:01' AS TIMESTAMP), \n"
          + "CAST('2001-05-1' AS DATE),CAST('5:1:11.041' AS TIME), CAST('2001-05-1 11:31:45' AS"
          + " DATETIME), \n"
          + "CAST(ST_GEOGFROMTEXT('POINT(1.500989010415034 -1.11471081311336843)') AS GEOGRAPHY),"
          + " \n"
          + "CAST(('name1', 1) AS STRUCT<STRING,INT64>), \n"
          + "  JSON \"\"\"{\n"
          + "        \"name\": \"Alice1\",\n"
          + "        \"items\": [\n"
          + "            {\"product\": \"book1\", \"price\": 1},\n"
          + "            {\"product\": \"food1\", \"price\": 1}\n"
          + "        ]\n"
          + "    }\"\"\"\n"
          + ");";
  public static final String insertQuery2 =
      "INSERT INTO  `%s.%s.%s`  (\n"
          + "  StringField,"
          + " BytesField,IntegerField,FloatField,NumericField,BigNumericField,BooleanField,\n"
          + "  TimestampField,DateField,TimeField,DateTimeField,GeographyField,RecordField,JsonField"
          + " )\n"
          + "  VALUES('string2',CAST ('string2' AS BYTES),222,2.2, CAST('22.2E22' AS NUMERIC),\n"
          + "  CAST('2.2E37' AS BIGNUMERIC), TRUE,CAST('2002-05-2 8:05:02' AS TIMESTAMP),\n"
          + "  CAST('2002-05-2' AS DATE),CAST('5:2:22.042' AS TIME), CAST('2002-05-2 22:32:45' AS"
          + " DATETIME),\n"
          + "  CAST(ST_GEOGFROMTEXT('POINT(2.500989020425034 -2.22472082322336843)') AS"
          + " GEOGRAPHY),\n"
          + "  CAST(('name2', 2) AS STRUCT<STRING,INT64>),\n"
          + "  JSON \"\"\"{\n"
          + "        \"name\": \"Alice2\",\n"
          + "        \"items\": [\n"
          + "            {\"product\": \"book2\", \"price\": 2},\n"
          + "            {\"product\": \"food2\", \"price\": 2}\n"
          + "        ]\n"
          + "    }\"\"\"\n"
          + "      );";

  public static final String createProcedure =
      "CREATE OR REPLACE PROCEDURE `%s.%s`.create_customer() \n"
          + "\tBEGIN\n"
          + "\t\tDECLARE id STRING;\n"
          + "\t\tSET id = GENERATE_UUID();\n"
          + "\t\tINSERT INTO `%s.%s.%s` (StringField) VALUES(id);\n"
          + "\t\tSELECT FORMAT(\"Created customer.\");\n"
          + "\tEND";

  public static void setUpProcedure(String dataset, String table) throws InterruptedException {
    {
      bigQuery.query(
          QueryJobConfiguration.of(
              String.format(
                  createProcedure, DEFAULT_CATALOG, dataset, DEFAULT_CATALOG, dataset, table)));
    }
  }

  public static void setUpDataset(String dataset) throws InterruptedException {
    bigQuery.query(
        QueryJobConfiguration.of(String.format(createDatasetQuery, DEFAULT_CATALOG, dataset)));
  }

  public static void setUpTable(String dataset, String table) throws InterruptedException {
    bigQuery.query(
        QueryJobConfiguration.of(String.format(createTableQuery, DEFAULT_CATALOG, dataset, table)));
    bigQuery.query(
        QueryJobConfiguration.of(String.format(insertQuery1, DEFAULT_CATALOG, dataset, table)));
    bigQuery.query(
        QueryJobConfiguration.of(String.format(insertQuery2, DEFAULT_CATALOG, dataset, table)));
  }

  public static final String createPcntTableQuery =
      "CREATE OR REPLACE TABLE `%s.%s.%s` (id INT64, name STRING);";
  public static final String insertPcntTableQuery =
      "INSERT INTO `%s.%s.%s` (id, name) VALUES (1, 'Alice'), (2, 'Bob');";
  public static final String dropPcntTableQuery = "DROP TABLE IF EXISTS `%s.%s.%s`;";

  public static void setUpPcntTable(String schema, String table) throws InterruptedException {
    bigQuery.query(
        QueryJobConfiguration.of(
            String.format(createPcntTableQuery, DEFAULT_CATALOG, schema, table)));
    bigQuery.query(
        QueryJobConfiguration.of(
            String.format(insertPcntTableQuery, DEFAULT_CATALOG, schema, table)));
  }

  public static void cleanUpPcntTable(String schema, String table) throws InterruptedException {
    bigQuery.query(
        QueryJobConfiguration.of(
            String.format(dropPcntTableQuery, DEFAULT_CATALOG, schema, table)));
  }

  public static void cleanUp(String dataset) throws InterruptedException {
    bigQuery.query(QueryJobConfiguration.of(String.format(dropSchema, DEFAULT_CATALOG, dataset)));
  }

  protected static String requireEnvVar(String varName) {
    String value = System.getenv(varName);
    assertNotNull(
        System.getenv(varName),
        "Environment variable " + varName + " is required to perform these tests.");
    return value;
  }

  protected static JsonObject getAuthJson() throws IOException {
    final String secret = requireEnvVar("SA_SECRET");
    JsonObject authJson;
    // Supporting both formats of SA_SECRET:
    // - Local runs can point to a json file
    // - Cloud Build has JSON value
    try {
      InputStream stream = Files.newInputStream(Paths.get(secret));
      InputStreamReader reader = new InputStreamReader(stream);
      authJson = JsonParser.parseReader(reader).getAsJsonObject();
    } catch (IOException e) {
      authJson = JsonParser.parseString(secret).getAsJsonObject();
    }
    assertTrue(authJson.has("client_email"));
    assertTrue(authJson.has("private_key"));
    assertTrue(authJson.has("project_id"));
    return authJson;
  }

  protected static GoogleCredentials getCredentials() throws IOException {
    JsonObject authJson = getAuthJson();
    return GoogleCredentials.fromStream(
        new ByteArrayInputStream(authJson.toString().getBytes(StandardCharsets.UTF_8)));
  }

  /** Asserts that the result set was served by the Storage Read (High-Throughput) API. */
  protected static void assertArrowResultSet(ResultSet resultSet) {
    assertTrue(resultSet.getClass().getName().contains("BigQueryArrowResultSet"));
  }

  protected int resultSetRowCount(ResultSet resultSet) throws SQLException {
    int rowCount = 0;
    while (resultSet.next()) {
      rowCount++;
    }
    return rowCount;
  }

  public static List<String> getInfoBySQL(Connection connection, String sqlCmd)
      throws SQLException {
    List<String> result = new ArrayList<>();
    try (Statement st = connection.createStatement();
        ResultSet rs = st.executeQuery(sqlCmd)) {
      while (rs.next()) {
        result.add(rs.getString(1));
      }
    } catch (SQLException e) {
      throw e;
    }
    return result;
  }

  public static void validateStatement(Statement stmt, int expectedRows) throws SQLException {
    validateStatement(stmt, expectedRows, "ResultSet");
  }

  public static <T> void validateStatement(Statement stmt, int expectedRows, String clazz)
      throws SQLException {
    String query = "SELECT * FROM UNNEST(GENERATE_ARRAY(1, " + expectedRows + "))";
    assertTrue(stmt.execute(query));
    int count = 0;
    try (ResultSet rs = stmt.getResultSet()) {
      assertTrue(rs.getClass().getName().contains(clazz));
      while (rs.next()) {
        count++;
      }
    }
    assertEquals(expectedRows, count);
  }
}
